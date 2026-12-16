package com.flyqie.hitokoto_widget.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.ClipData;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Vibrator;
import com.flyqie.hitokoto_widget.R;
import java.io.File;

public class CommonUtils {

    public static void share(Context context, String subject, String text, String imagePath) {
        Intent intent = new Intent("android.intent.action.SEND");
        if (imagePath == null || imagePath.equals("")) {
            intent.setType("text/plain");
        } else {
            File imageFile = new File(imagePath);
            if (imageFile.exists() && imageFile.isFile()) {
                try {
                    Uri uri = FileProviderUtils.getFileProviderUri(context, imageFile);
                    intent.setType("image/*");
                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                    intent.setClipData(ClipData.newRawUri("", uri));
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (IllegalArgumentException e) {
                    e.printStackTrace();
                    intent.setType("text/plain");
                }
            }
        }
        intent.putExtra("android.intent.extra.SUBJECT", subject);
        intent.putExtra("android.intent.extra.TEXT", text);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Intent chooser = Intent.createChooser(intent, context.getString(R.string.title_share_chooser));
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(chooser);
    }

    public static boolean isNetworkAvailable(Context context) {
        NetworkCapabilities capabilities = getActiveNetworkCapabilities(context);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    public static boolean isWifiAvailable(Context context) {
        NetworkCapabilities capabilities = getActiveNetworkCapabilities(context);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    private static NetworkCapabilities getActiveNetworkCapabilities(Context context) {
        ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager == null) {
            return null;
        }
        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return null;
        }
        return connectivityManager.getNetworkCapabilities(activeNetwork);
    }

    public static String getAppVersion(Context context, int type) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            if (type == 1) {
                return String.valueOf(packageInfo.versionCode);
            }
            return packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void vibrate(Context context) {
        ((Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE)).vibrate(500L);
    }

    public static int dpToPx(Context context, float dp) {
        return (int) ((dp * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static int spToDp(Context context, float sp) {
        return pxToDp(context, spToPx(context, sp));
    }

    public static int pxToDp(Context context, float px) {
        return (int) ((px / context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static int spToPx(Context context, float sp) {
        return (int) ((sp * context.getResources().getDisplayMetrics().scaledDensity) + 0.5f);
    }

    public static String toFullWidth(String text) {
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (chars[i] == ' ') {
                chars[i] = 12288;
            } else if (chars[i] > ' ' && chars[i] <= 127) {
                chars[i] = (char) (chars[i] + 65248);
            }
        }
        return new String(chars);
    }

    public static String buildJsonString(String[] keys, String[] values) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        for (int i = 0; i < keys.length; i++) {
            builder.append("\"" + keys[i] + "\"");
            builder.append(":");
            builder.append("\"" + values[i] + "\"");
            if (i != keys.length - 1) {
                builder.append(",");
            }
        }
        builder.append("}");
        return builder.toString();
    }
}
