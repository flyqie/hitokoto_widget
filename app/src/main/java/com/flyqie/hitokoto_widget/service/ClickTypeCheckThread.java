package com.flyqie.hitokoto_widget.service;

import android.os.Handler;
import com.flyqie.hitokoto_widget.manager.StatisticsManager;
import com.flyqie.hitokoto_widget.util.Logx;

public class ClickTypeCheckThread extends Thread {
    private static ClickTypeCheckThread instance;
    private static long firstClickTime;
    private static long latestClickTime;

    int clickCount = 0;
    private Handler clickHandler;

    private ClickTypeCheckThread() {
    }

    private void setHandler(Handler handler) {
        this.clickHandler = handler;
    }

    public static ClickTypeCheckThread getInstance(Handler handler) {
        if (instance == null) {
            firstClickTime = System.currentTimeMillis();
            instance = new ClickTypeCheckThread();
        }
        instance.setHandler(handler);
        return instance;
    }

    @Override
    public void run() {
        Logx.debug("WidgetClickReceiver ClickCountThread-----count:" + this.clickCount);
        if (this.clickCount == 1) {
            if (this.clickHandler != null) {
                this.clickHandler.sendEmptyMessage(0);
            }
            Logx.debug("WidgetClickReceiver ClickCountThread-----EVENT:单击");
            recordClickEvent("单击");
        } else {
            if (this.clickHandler != null) {
                this.clickHandler.sendEmptyMessage(1);
            }
            Logx.debug("WidgetClickReceiver ClickCountThread-----EVENT:双击");
            recordClickEvent("双击");
        }
        this.clickCount = 0;
        this.clickHandler = null;
        instance = null;
    }

    public int getClickCount() {
        return this.clickCount;
    }

    public void recordClick() {
        this.clickCount++;
        long now = System.currentTimeMillis();
        if (latestClickTime == 0) {
            latestClickTime = now;
        } else {
            firstClickTime = latestClickTime;
            latestClickTime = now;
        }
    }

    private void recordClickEvent(String clickType) {
        if ("双击".equals(clickType)) {
            int interval = (int) (latestClickTime - firstClickTime);
            Logx.debug("ClickTypeCheckThread 两次点击之间时间间隔:" + interval + "ms");
            StatisticsManager.getInstance().updateMinDoubleClickInterval(interval);
        }
        StatisticsManager.getInstance().incrementClickCount(clickType);
    }
}
