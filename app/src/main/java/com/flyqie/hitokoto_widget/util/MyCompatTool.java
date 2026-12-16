package com.flyqie.hitokoto_widget.util;

import android.os.Build;
import org.json.JSONArray;
import org.json.JSONException;

public class MyCompatTool {

    public static JSONArray removeAt(JSONArray array, int index) {
        array.remove(index);
        return array;
    }
}
