package com.flyqie.hitokoto_widget.net;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public class SingletonRequestQueue {

    private static SingletonRequestQueue instance;
    private static Context appContext;
    private RequestQueue requestQueue;

    private SingletonRequestQueue(Context context) {
        appContext = context;
        this.requestQueue = getRequestQueue();
    }

    public static synchronized SingletonRequestQueue getInstance(Context context) {
        if (instance == null) {
            instance = new SingletonRequestQueue(context);
        }
        return instance;
    }

    private RequestQueue getRequestQueue() {
        if (this.requestQueue == null) {
            this.requestQueue = Volley.newRequestQueue(appContext.getApplicationContext());
        }
        return this.requestQueue;
    }

    public <T> void add(Request<T> request) {
        getRequestQueue().add(request);
    }
}
