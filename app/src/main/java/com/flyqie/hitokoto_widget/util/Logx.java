package com.flyqie.hitokoto_widget.util;

import android.util.Log;

public class Logx {

    private static final int MAX_LOG_LENGTH = 2048;

    private static String getSimpleClassName() {
        String className = new Exception().getStackTrace()[2].getClassName();
        return className.substring(className.lastIndexOf(".") + 1, className.length());
    }

    private static String getCallSite() {
        StackTraceElement stackTraceElement = new Exception().getStackTrace()[2];
        return ((("-----at " + stackTraceElement.getClassName() + ".") + stackTraceElement.getMethodName()) + "(" + stackTraceElement.getFileName()) + ":" + stackTraceElement.getLineNumber() + ")  ";
    }

    public static void debug(String message) {
        long length = message.length();
        long maxLength = MAX_LOG_LENGTH;
        if (length < maxLength || length == maxLength) {
            Log.d(getSimpleClassName(), message + getCallSite());
            return;
        }
        while (message.length() > MAX_LOG_LENGTH) {
            String chunk = message.substring(0, MAX_LOG_LENGTH);
            message = message.replace(chunk, "");
            Log.d(getSimpleClassName(), chunk + getCallSite());
        }
        Log.d(getSimpleClassName(), message + getCallSite());
    }
}
