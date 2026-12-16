package com.flyqie.hitokoto_widget.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.flyqie.hitokoto_widget.manager.HitokotoConfigManager;
import com.flyqie.hitokoto_widget.manager.HitokotoRefreshScheduler;
import com.flyqie.hitokoto_widget.manager.RefreshTool;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class HitokotoRefreshWorker extends Worker {

    public HitokotoRefreshWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        int appWidgetId = getInputData().getInt("appWidgetId", -1);
        boolean startRefresh = getInputData().getBoolean("startRefreshFlag", false);
        boolean showSuccess = getInputData().getBoolean("showSuccessInfo", false);
        boolean fromClick = getInputData().getBoolean("isFromClickEvent", false);

        if (startRefresh) {
            CountDownLatch latch = new CountDownLatch(1);
            new Handler(Looper.getMainLooper()).post(() ->
                    RefreshTool.refreshWidget(appWidgetId, showSuccess, fromClick, latch::countDown));
            try {
                latch.await(20, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Logx.debug("HitokotoRefreshWorker 刷新被中断:" + e.getMessage());
            }
        }

        if (HitokotoConfigManager.getInstance().isAutoRefreshEnabled() && widgetExists(context, appWidgetId)) {
            HitokotoRefreshScheduler.scheduleNext(context, appWidgetId);
        }
        return Result.success();
    }

    private boolean widgetExists(Context context, int appWidgetId) {
        for (int widgetId : HitokotoWidgetProvider.getAllWidgetIds(context)) {
            if (widgetId == appWidgetId) {
                return true;
            }
        }
        return false;
    }
}
