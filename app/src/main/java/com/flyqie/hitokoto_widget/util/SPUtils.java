package com.flyqie.hitokoto_widget.util;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONException;

public class SPUtils {

    public static boolean isFirstRun(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("share", 0);
        boolean firstRun = preferences.getBoolean("firstRun", true);
        SharedPreferences.Editor editor = preferences.edit();
        if (!firstRun) {
            return false;
        }
        editor.putBoolean("firstRun", false).apply();
        return true;
    }

    public static boolean isFirstRunInNewVersion(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("share", 0);
        String lastVersion = preferences.getString("firstRunInNewVersion", "0");
        SharedPreferences.Editor editor = preferences.edit();
        String currentVersion = CommonUtils.getAppVersion(context, 1);
        if (currentVersion == null || currentVersion.equals(lastVersion)) {
            return false;
        }
        editor.putString("firstRunInNewVersion", currentVersion).apply();
        return true;
    }

    public static JSONArray removeItem(JSONArray array, int index) {
        if (index < 0 || index > array.length()) {
            return array;
        }
        JSONArray result = new JSONArray();
        for (int i = 0; i < index; i++) {
            try {
                result.put(array.getJSONObject(i));
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        while (true) {
            index++;
            if (index >= array.length()) {
                return result;
            }
            try {
                result.put(array.getJSONObject(index));
            } catch (JSONException e2) {
                e2.printStackTrace();
            }
        }
    }

    public static boolean getBoolean(Context context, String prefsName, String key, boolean defaultValue) {
        return context.getSharedPreferences(prefsName, 0).getBoolean(key, defaultValue);
    }

    public static long getLong(Context context, String key, long defaultValue) {
        return context.getSharedPreferences("share", 0).getLong(key, defaultValue);
    }

    public static void putLong(Context context, String key, long value) {
        context.getSharedPreferences("share", 0).edit().putLong(key, value).apply();
    }

    public static String getString(Context context, String prefsName, String key, String defaultValue) {
        return context == null ? defaultValue : context.getSharedPreferences(prefsName, 0).getString(key, defaultValue);
    }

    public static void putString(Context context, String prefsName, String key, String value) {
        context.getSharedPreferences(prefsName, 0).edit().putString(key, value).apply();
    }

    public static int getInt(Context context, String prefsName, String key, int defaultValue) {
        return context.getSharedPreferences(prefsName, 0).getInt(key, defaultValue);
    }

    public static int getInt(Context context, String key, int defaultValue) {
        return getInt(context, "share", key, defaultValue);
    }

    public static Set<String> getStringSet(Context context, String prefsName, String key, HashSet<String> defaultValue) {
        return context.getSharedPreferences(prefsName, 0).getStringSet(key, defaultValue);
    }

    public static void putStringSet(Context context, String prefsName, String key, HashSet<String> value) {
        context.getSharedPreferences(prefsName, 0).edit().putStringSet(key, value).apply();
    }

    public static void putInt(Context context, String key, int value) {
        context.getSharedPreferences("share", 0).edit().putInt(key, value).apply();
    }

    public static void putInt(Context context, String prefsName, String key, int value) {
        context.getSharedPreferences(prefsName, 0).edit().putInt(key, value).apply();
    }

    public static String getString(Context context, String key, String defaultValue) {
        return context.getSharedPreferences("share", 0).getString(key, defaultValue);
    }

    public static void putString(Context context, String key, String value) {
        context.getSharedPreferences("share", 0).edit().putString(key, value).apply();
    }
}
