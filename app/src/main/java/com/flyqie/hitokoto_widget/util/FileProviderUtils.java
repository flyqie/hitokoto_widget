package com.flyqie.hitokoto_widget.util;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;

public class FileProviderUtils {

    public static Uri getUri(Context context, File file) {
        return getFileProviderUri(context, file);
    }

    public static Uri getFileProviderUri(Context context, File file) {
        return FileProvider.getUriForFile(context, "com.flyqie.hitokoto_widget.provider", file);
    }

    public static void attachFileToIntent(Context context, Intent intent, String mimeType, File file, boolean grantWrite) {
        Uri uri = getUri(context, file);
        intent.setDataAndType(uri, mimeType);
        intent.setClipData(ClipData.newRawUri("", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (grantWrite) {
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        }
    }
}
