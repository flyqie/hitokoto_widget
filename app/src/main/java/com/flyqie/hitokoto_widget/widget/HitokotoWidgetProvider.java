package com.flyqie.hitokoto_widget.widget;

import android.graphics.Typeface;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.manager.HitokotoConfigManager;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.manager.HitokotoRefreshScheduler;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import com.flyqie.hitokoto_widget.util.HitokotoTextUtil;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;
import java.util.ArrayList;

public class HitokotoWidgetProvider extends AppWidgetProvider {
    @Override
    public void onEnabled(Context context) {
        for (int widgetId : getAllWidgetIds(context)) {
            Logx.debug("onEnabled:第一个Widget被添加," + widgetId);
        }
        Toast.makeText(context, context.getString(R.string.msg_long_press_resize), Toast.LENGTH_SHORT).show();
        HitokotoRefreshScheduler.start(context, true);
        super.onEnabled(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager appWidgetManager, int appWidgetId, Bundle newOptions) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions);
        Logx.debug("onAppWidgetOptionsChanged getWidgetHeight:" + HitokotoConfigManager.getInstance().getWidgetMinHeight(appWidgetId));
    }

    @Override
    public void onDisabled(Context context) {
        Logx.debug("onDisabled:最后一个Widget被删除");
        HitokotoRefreshScheduler.stop(context);
        super.onDisabled(context);
    }

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        Logx.debug("onUpdate:Widget更新");
        super.onUpdate(context, appWidgetManager, appWidgetIds);
        Logx.debug("HitokotoWidgetProvider appWidgetIds.length:" + appWidgetIds.length);
        if (appWidgetIds.length > 0) {
            for (int appWidgetId : appWidgetIds) {
                SPUtils.putInt(context, "appWidgetId", appWidgetId);
                Logx.debug("onUpdate:appWidgetId:" + appWidgetId);
            }
            HitokotoRefreshScheduler.restart(context, true);
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        int[] widgetIds;
        super.onReceive(context, intent);
        String action = intent.getAction();
        Logx.debug("onReceive:接收到广播 " + action);
        if (TextUtils.isEmpty(action)) {
            return;
        }
        if (action.contentEquals("com.sec.android.widgetapp.APPWIDGET_RESIZE")) {
            handleWidgetResizeBroadcast(context, intent);
        }
        String hitokotoJson = intent.getStringExtra("hitokoto");
        int appWidgetId = intent.getIntExtra("appWidgetId", -1);
        ArrayList<Integer> targetWidgetIds = new ArrayList();
        if (appWidgetId == -1) {
            Bundle extras = intent.getExtras();
            if (extras != null && (widgetIds = extras.getIntArray("appWidgetIds")) != null) {
                for (int widgetId : widgetIds) {
                    Logx.debug("onReceive:遍历ids,id=" + widgetId);
                    targetWidgetIds.add(Integer.valueOf(widgetId));
                }
            }
        } else {
            targetWidgetIds.add(Integer.valueOf(appWidgetId));
        }
        for (Integer widgetId : targetWidgetIds) {
            Logx.debug("onReceive:appWidgetId:" + widgetId);
            switch (action) {
                case "com.flyqie.hitokoto_widget.widget":
                case "com.flyqie.hitokoto_widget.custom":
                    updateWidget(context, hitokotoJson, widgetId.intValue());
                    break;
                case "com.flyqie.hitokoto_widget.refresh":
                case "android.intent.action.BOOT_COMPLETED":
                    Logx.debug("HitokotoWidgetProvider 开机广播");
                    HitokotoRefreshScheduler.startForWidget(context, widgetId.intValue(), true, false, intent.getBooleanExtra("isFromClickEvent", false));
                    break;
                case "android.intent.action.USER_PRESENT":
                    Logx.debug("HitokotoWidgetProvider 解锁广播");
                    break;
                case "android.appwidget.action.APPWIDGET_ENABLED":
                case "android.appwidget.action.APPWIDGET_DISABLED":
                    break;
                default:
                    updateWidget(context, hitokotoJson, widgetId.intValue());
                    break;
            }
        }
    }

    private void handleWidgetResizeBroadcast(Context context, Intent intent) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        int widgetId = intent.getIntExtra("widgetId", 0);
        int spanX = intent.getIntExtra("widgetspanx", 0);
        int spanY = intent.getIntExtra("widgetspany", 0);
        if (widgetId <= 0 || spanX <= 0 || spanY <= 0) {
            return;
        }
        Bundle options = new Bundle();
        options.putInt("appWidgetMinHeight", spanY * 74);
        options.putInt("appWidgetMinWidth", spanX * 74);
        onAppWidgetOptionsChanged(context, appWidgetManager, widgetId, options);
    }

    public void updateWidget(Context context, String hitokotoJson, int appWidgetId) {
        Logx.debug("updateWidget hitokotoJson:" + hitokotoJson + ",appWidgetId:" + appWidgetId);
        if (RefreshTool.isHitokotoEmpty(hitokotoJson)) {
            hitokotoJson = RefreshTool.getCurrentHitokoto(context).toString();
            Logx.debug("HitokotoWidgetProvider hitokoto为空,取出保存的当前的hitokoto:" + hitokotoJson);
        }
        if (RefreshTool.isHitokotoEmpty(hitokotoJson)) {
            Logx.debug("HitokotoWidgetProvider 没有hitokoto数据 请求刷新");
            HitokotoRefreshScheduler.start(context, true);
            return;
        }
        if (HitokotoConfigManager.getInstance().isConvertTraditional()) {
            hitokotoJson = HitokotoTextUtil.toTraditionalChinese(hitokotoJson);
        }
        HitokotoBean hitokotoBean = new HitokotoBean(hitokotoJson, context);
        String hitokoto = hitokotoBean.getHitokoto();
        String source = hitokotoBean.getSource();
        if (HitokotoConfigManager.getInstance().isVibrateEnabled()) {
            CommonUtils.vibrate(context);
        }
        RefreshTool.cacheHitokoto(hitokotoBean.toString());
        RemoteViews remoteViews = new RemoteViews(context.getPackageName(), HitokotoConfigManager.getInstance().getWidgetLayoutResId());
        if (!TextUtils.isEmpty(source) && HitokotoConfigManager.getInstance().isShowSource()) {
            remoteViews.setViewVisibility(R.id.widget_source, View.VISIBLE);
        } else {
            remoteViews.setViewVisibility(R.id.widget_source, View.GONE);
        }
        int widgetHeight = HitokotoConfigManager.getInstance().getWidgetMinHeight(appWidgetId);
        String displayedHitokoto = HitokotoTextUtil.getDisplayTextForWidget(context, hitokoto, false, widgetHeight);
        String displayedSource = HitokotoTextUtil.getDisplayTextForWidget(context, source, true, widgetHeight);
        Logx.debug("widget hitokoto text:\n" + displayedHitokoto);
        if (HitokotoConfigManager.getInstance().isVerticalLayout()) {
            String[] lines = displayedHitokoto.split("\n");
            int maxLineLength = (HitokotoConfigManager.getInstance().getVerticalColumnLimit() * 2) - 1;
            if (lines.length > 1 && lines[0].length() > maxLineLength) {
                HitokotoRefreshScheduler.startForWidget(context, appWidgetId, true, false, false);
                return;
            }
        }
        if (HitokotoConfigManager.getInstance().isTextBold()) {
            SpannableString boldHitokoto = new SpannableString(displayedHitokoto);
            boldHitokoto.setSpan(new StyleSpan(Typeface.BOLD), 0, displayedHitokoto.length(), 0);
            remoteViews.setTextViewText(R.id.widget_content, boldHitokoto);
            if (!TextUtils.isEmpty(displayedSource)) {
                SpannableString boldSource = new SpannableString(displayedSource);
                boldSource.setSpan(new StyleSpan(Typeface.BOLD), 0, boldSource.length(), 0);
                remoteViews.setTextViewText(R.id.widget_source, boldSource);
            }
        } else {
            remoteViews.setTextViewText(R.id.widget_content, displayedHitokoto);
            if (!TextUtils.isEmpty(displayedSource)) {
                remoteViews.setTextViewText(R.id.widget_source, displayedSource);
            }
        }
        int textColor = HitokotoConfigManager.getInstance().getTextColor();
        float hitokotoTextSize = HitokotoConfigManager.getInstance().getHitokotoTextSize();
        float sourceTextSize = HitokotoConfigManager.getInstance().getSourceTextSize();
        remoteViews.setTextColor(R.id.widget_content, textColor);
        remoteViews.setTextColor(R.id.widget_source, textColor);
        remoteViews.setTextViewTextSize(R.id.widget_content, TypedValue.COMPLEX_UNIT_SP, hitokotoTextSize);
        remoteViews.setTextViewTextSize(R.id.widget_source, TypedValue.COMPLEX_UNIT_SP, sourceTextSize);
        Intent intent = new Intent(context, (Class<?>) WidgetClickReceiver.class);
        intent.putExtra("appWidgetId", appWidgetId);
        intent.putExtra("Random", Math.random() * 1000.0d);
        remoteViews.setOnClickPendingIntent(R.id.widget_root_layout, PendingIntent.getBroadcast(context, appWidgetId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(context);
        if (appWidgetId == -1) {
            appWidgetManager.updateAppWidget(new ComponentName(context.getPackageName(), HitokotoWidgetProvider.class.getName()), remoteViews);
        } else {
            appWidgetManager.updateAppWidget(appWidgetId, remoteViews);
        }
    }

    public static int[] getAllWidgetIds(Context context) {
        int[] appWidgetIds = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, (Class<?>) HitokotoWidgetProvider.class));
        StringBuilder builder = new StringBuilder();
        builder.append("getAllWidgetIds size:");
        builder.append(appWidgetIds.length);
        Logx.debug(builder.toString());
        for (int appWidgetId : appWidgetIds) {
            Logx.debug("getAllWidgetIds :" + appWidgetId);
        }
        return appWidgetIds;
    }
}
