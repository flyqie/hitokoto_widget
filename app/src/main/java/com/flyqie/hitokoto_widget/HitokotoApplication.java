package com.flyqie.hitokoto_widget;

import android.app.Application;
import com.flyqie.hitokoto_widget.crash.CrashHandler;

public class HitokotoApplication extends Application {

    public static HitokotoApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        CrashHandler.getInstance().init(getApplicationContext());
    }

    public static synchronized HitokotoApplication getInstance() {
        if (instance == null) {
            instance = new HitokotoApplication();
        }
        return instance;
    }
}
