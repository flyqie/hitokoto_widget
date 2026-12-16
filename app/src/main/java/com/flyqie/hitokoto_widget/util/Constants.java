package com.flyqie.hitokoto_widget.util;

import android.graphics.Color;
import com.flyqie.hitokoto_widget.HitokotoApplication;
import java.io.File;

public class Constants {

    private static File externalFilesDir() {
        File dir = HitokotoApplication.getInstance().getExternalFilesDir(null);
        return dir != null ? dir : HitokotoApplication.getInstance().getFilesDir();
    }

    private static final String EXTERNAL_FILES_DIR = externalFilesDir().getAbsolutePath();
    public static final String CUSTOM_HITOKOTO_FILE = EXTERNAL_FILES_DIR + "/hitokoto/customHitokotoB.json";
    public static final String OLD_CUSTOM_HITOKOTO_FILE = EXTERNAL_FILES_DIR + "/hitokoto/customHitokoto.json";
    public static final int COLOR_SLOW = Color.parseColor("#ff0000");
    public static final int COLOR_MEDIUM = Color.parseColor("#FDAB02");
    public static final int COLOR_FAST = Color.parseColor("#008000");
    public static String PREFS_STATISTICS = "statistics";
    public static String KEY_SINGLE_CLICK_COUNT = "singleClickCount";
    public static String KEY_DOUBLE_CLICK_COUNT = "doubleClickCount";
    public static String KEY_DOUBLE_CLICK_INTERVAL = "doubleClickInterval";
    public static String KEY_REFRESH_COUNT = "refreshCount";
}
