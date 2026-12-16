package com.flyqie.hitokoto_widget.manager;

import android.content.Context;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.flyqie.hitokoto_widget.service.HitokotoRefreshWorker;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.util.concurrent.TimeUnit;

/**
 * Schedules widget refreshes through WorkManager. WorkManager is used instead of a
 * background Service because Android 8+ blocks background apps from starting Services.
 */
public class HitokotoRefreshScheduler {

    private static final String WORK_NAME_PREFIX = "hitokoto-refresh-";
    private static final String WORK_TAG = "hitokoto-refresh";

    public static void start(Context context, boolean startRefresh) {
        start(context, startRefresh, false);
    }

    public static void start(Context context, boolean startRefresh, boolean showSuccess) {
        startForWidget(context, -1, startRefresh, showSuccess, false);
    }

    public static void startForWidget(Context context, int appWidgetId, boolean startRefresh, boolean showSuccess, boolean fromClick) {
        if (appWidgetId == -1) {
            for (int widgetId : HitokotoWidgetProvider.getAllWidgetIds(context)) {
                enqueueRefresh(context, widgetId, startRefresh, showSuccess, fromClick, 0);
            }
            return;
        }
        enqueueRefresh(context, appWidgetId, startRefresh, showSuccess, fromClick, 0);
    }

    public static void stop(Context context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG);
    }

    public static void restart(Context context) {
        restart(context, false);
    }

    public static void restart(Context context, boolean startRefresh) {
        stop(context);
        start(context, startRefresh);
    }

    public static void scheduleNext(Context context, int appWidgetId) {
        long refreshInterval = HitokotoConfigManager.getInstance().getRefreshIntervalMillis();
        Logx.debug("HitokotoRefreshScheduler 下次刷新间隔:" + refreshInterval);
        enqueueRefresh(context, appWidgetId, true, false, false, refreshInterval, ExistingWorkPolicy.APPEND_OR_REPLACE);
    }

    private static void enqueueRefresh(Context context, int appWidgetId, boolean startRefresh, boolean showSuccess, boolean fromClick, long delayMillis) {
        enqueueRefresh(context, appWidgetId, startRefresh, showSuccess, fromClick, delayMillis, ExistingWorkPolicy.REPLACE);
    }

    private static void enqueueRefresh(Context context, int appWidgetId, boolean startRefresh, boolean showSuccess, boolean fromClick, long delayMillis, ExistingWorkPolicy policy) {
        Data inputData = new Data.Builder()
                .putInt("appWidgetId", appWidgetId)
                .putBoolean("startRefreshFlag", startRefresh)
                .putBoolean("showSuccessInfo", showSuccess)
                .putBoolean("isFromClickEvent", fromClick)
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(HitokotoRefreshWorker.class)
                .setInputData(inputData)
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .addTag(WORK_TAG)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME_PREFIX + appWidgetId, policy, request);
    }
}
