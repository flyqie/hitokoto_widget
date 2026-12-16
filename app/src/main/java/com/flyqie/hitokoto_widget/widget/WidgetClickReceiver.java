package com.flyqie.hitokoto_widget.widget;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.manager.HitokotoConfigManager;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.service.ClickTypeCheckThread;
import com.flyqie.hitokoto_widget.ui.MainActivity;
import com.flyqie.hitokoto_widget.ui.ShareActivity;
import com.flyqie.hitokoto_widget.util.Logx;

public class WidgetClickReceiver extends BroadcastReceiver {

    private static final Handler CLICK_HANDLER = new Handler(Looper.getMainLooper());
    private static Context appContext;
    private static int appWidgetId = -1;

    private static class ClickHandler extends Handler {
        @Override
        public void handleMessage(Message message) {
            switch (message.what) {
                case 0:
                    Logx.debug("WidgetClickReceiver ClickCountThread-----RESULT:响应单击事件");
                    performClickAction(HitokotoConfigManager.getInstance().getClickOption());
                    break;
                case 1:
                    Logx.debug("WidgetClickReceiver ClickCountThread-----RESULT:响应双击事件");
                    performClickAction(HitokotoConfigManager.getInstance().getDoubleClickOption());
                    break;
            }
        }
    }

    private static final ClickHandler clickHandler = new ClickHandler();

    @Override
    public void onReceive(Context context, Intent intent) {
        Logx.debug("WidgetClickReceiver onReceive");
        appContext = context.getApplicationContext();
        appWidgetId = intent.getIntExtra("appWidgetId", -1);
        ClickTypeCheckThread clickThread = ClickTypeCheckThread.getInstance(clickHandler);
        clickThread.recordClick();
        if (HitokotoConfigManager.getInstance().isDoubleClickEnabled()) {
            if (1 == clickThread.getClickCount()) {
                clickHandler.postDelayed(clickThread, 300L);
            }
        } else {
            clickThread.start();
        }
    }

    private static void performClickAction(String clickOption) {
        if (appContext == null) {
            return;
        }
        Intent intent = new Intent();
        switch (clickOption) {
            case "0":
                RefreshTool.refreshWidget(appWidgetId, true);
                break;
            case "1":
                intent.setComponent(new ComponentName(appContext, (Class<?>) ShareActivity.class));
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                appContext.startActivity(intent);
                break;
            case "2":
                intent.setComponent(new ComponentName(appContext, (Class<?>) MainActivity.class));
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                appContext.startActivity(intent);
                break;
            case "3":
                ClipboardManager clipboardManager = (ClipboardManager) appContext.getSystemService(Context.CLIPBOARD_SERVICE);
                if (clipboardManager != null) {
                    HitokotoBean currentHitokoto = RefreshTool.getCurrentHitokoto(appContext);
                    String hitokoto = currentHitokoto.getHitokoto();
                    String source = currentHitokoto.getSource();
                    if (!TextUtils.isEmpty(source)) {
                        source = "——" + source;
                    }
                    clipboardManager.setPrimaryClip(ClipData.newPlainText(null, hitokoto + source));
                    Toast.makeText(appContext, appContext.getString(R.string.msg_copied), Toast.LENGTH_SHORT).show();
                    break;
                }
                break;
        }
    }
}
