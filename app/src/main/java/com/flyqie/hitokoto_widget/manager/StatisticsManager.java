package com.flyqie.hitokoto_widget.manager;

import com.flyqie.hitokoto_widget.HitokotoApplication;
import com.flyqie.hitokoto_widget.util.Constants;
import com.flyqie.hitokoto_widget.util.SPUtils;

public class StatisticsManager {

    private static StatisticsManager instance;

    private StatisticsManager() {
    }

    public static StatisticsManager getInstance() {
        if (instance == null) {
            synchronized (StatisticsManager.class) {
                if (instance == null) {
                    instance = new StatisticsManager();
                }
            }
        }
        return instance;
    }

    private String getClickCountKey(String clickType) {
        return "双击".equals(clickType) ? Constants.KEY_DOUBLE_CLICK_COUNT : Constants.KEY_SINGLE_CLICK_COUNT;
    }

    public int getClickCount(String clickType) {
        return SPUtils.getInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, getClickCountKey(clickType), 0);
    }

    public void setClickCount(String clickType, int count) {
        SPUtils.putInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, getClickCountKey(clickType), count);
    }

    public void incrementClickCount(String clickType) {
        setClickCount(getClickCountKey(clickType), getClickCount(clickType) + 1);
    }

    public int getDoubleClickInterval() {
        return SPUtils.getInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, Constants.KEY_DOUBLE_CLICK_INTERVAL, 300);
    }

    public void setDoubleClickInterval(int interval) {
        SPUtils.putInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, Constants.KEY_DOUBLE_CLICK_INTERVAL, interval);
    }

    public void updateMinDoubleClickInterval(int interval) {
        if (getDoubleClickInterval() > interval) {
            setDoubleClickInterval(interval);
        }
    }

    public int getRefreshCount() {
        return SPUtils.getInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, Constants.KEY_REFRESH_COUNT, 0);
    }

    public void setRefreshCount(int count) {
        SPUtils.putInt(HitokotoApplication.getInstance(), Constants.PREFS_STATISTICS, Constants.KEY_REFRESH_COUNT, count);
    }

    public void incrementRefreshCount() {
        setRefreshCount(getRefreshCount() + 1);
    }
}
