package com.flyqie.hitokoto_widget.manager;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.text.TextUtils;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.HitokotoApplication;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;
import java.util.HashSet;
import java.util.Set;

public class HitokotoConfigManager {

    private static volatile HitokotoConfigManager instance;

    private HitokotoConfigManager() {
    }

    public static HitokotoConfigManager getInstance() {
        if (instance == null) {
            synchronized (HitokotoConfigManager.class) {
                if (instance == null) {
                    instance = new HitokotoConfigManager();
                }
            }
        }
        return instance;
    }

    public Set<String> getHitokotoSources() {
        return SPUtils.getStringSet(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "set_hitokoto_from", (HashSet<String>) new HashSet());
    }

    public void setHitokotoSources(HashSet<String> sources) {
        SPUtils.putStringSet(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "set_hitokoto_from", sources);
    }

    public int getWidgetMinHeight(int appWidgetId) {
        return AppWidgetManager.getInstance(HitokotoApplication.getInstance()).getAppWidgetOptions(appWidgetId).getInt("appWidgetMinHeight");
    }

    public void setRefreshInterval(String interval) {
        SPUtils.putString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_time_interval", interval);
    }

    public long getRefreshIntervalMillis() {
        float intervalMinutes;
        try {
            String intervalValue = getInstance().getRefreshInterval();
            if ("1994".equals(intervalValue)) {
                intervalMinutes = 0.03f;
            } else {
                intervalMinutes = Float.parseFloat(intervalValue);
                if (intervalMinutes > 1440.0f || intervalMinutes < 1.0f) {
                    throw new Exception();
                }
            }
            return (long) (intervalMinutes * 60.0f * 1000.0f);
        } catch (Exception unused) {
            Toast.makeText(HitokotoApplication.getInstance(), HitokotoApplication.getInstance().getString(R.string.msg_refresh_interval_invalid), Toast.LENGTH_SHORT).show();
            getInstance().resetRefreshInterval();
            return (long) (getRefreshIntervalMillis() * 1000.0f * 60.0f);
        }
    }

    public void resetRefreshInterval() {
        setRefreshInterval("10");
    }

    public String getRefreshInterval() {
        return SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_time_interval", "10");
    }

    public boolean isOnlyWifiEnabled() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_only_wifi", false);
    }

    public boolean isAutoRefreshEnabled() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_auto_refresh", true);
    }

    public boolean hasLocalSourceEnabled() {
        for (String source : SPUtils.getStringSet(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "set_hitokoto_from", (HashSet<String>) new HashSet())) {
            Logx.debug("刷新列表：" + source);
            if (source.equals("1")) {
                return true;
            }
        }
        return false;
    }

    public String getClickOption() {
        return SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_click_option", "0");
    }

    public String getDoubleClickOption() {
        return SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_double_click_option", "0");
    }

    public boolean isDoubleClickEnabled() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_double_click", false);
    }

    public boolean isVibrateEnabled() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_interesting_shake", false);
    }

    public boolean isTextBold() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_text_bold", true);
    }

    public int getTextColor() {
        return SPUtils.getInt(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "tv_custom_font_color", -1);
    }

    public float getHitokotoTextSize() {
        String sizeValue = SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "edt_hitokoto_text_size", "18");
        if (TextUtils.isEmpty(sizeValue)) {
            sizeValue = "18";
        }
        return Float.parseFloat(sizeValue);
    }

    public int getVerticalColumnLimit() {
        String columnValue = SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "edt_vertical_column_adapter", "9");
        if (TextUtils.isEmpty(columnValue)) {
            columnValue = "9";
        }
        return Integer.parseInt(columnValue);
    }

    public float getSourceTextSize() {
        String sizeValue = SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "edt_source_text_size", "18");
        if (TextUtils.isEmpty(sizeValue)) {
            sizeValue = "18";
        }
        return Float.parseFloat(sizeValue);
    }

    public boolean isShowSource() {
        return !SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_not_show_source", false);
    }

    public String getGravityOption() {
        return SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_gravity_option", "0");
    }

    public boolean isVerticalLayout() {
        return "3".equals(getGravityOption());
    }

    public String getShadowOption() {
        return SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_shadow_option", "0");
    }

    public int getWidgetLayoutResId() {
        String gravityOption = getGravityOption();
        String shadowOption = getShadowOption();
        boolean sourceOnRight = "0".equals(SPUtils.getString(HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "list_source_position_option", "0"));
        Logx.debug("对齐方向：" + gravityOption);
        switch (gravityOption) {
            case "0":
            default:
                switch (shadowOption) {
                    case "0":
                        return R.layout.widget_horizontal_center_shadow_none;
                    case "1":
                        return R.layout.widget_horizontal_center_shadow_normal;
                    case "2":
                        return R.layout.widget_horizontal_center_shadow_bold;
                    case "3":
                        return R.layout.widget_horizontal_center_shadow_bold_light;
                    default:
                        return R.layout.widget_horizontal_center_shadow_none;
                }
            case "1":
                switch (shadowOption) {
                    case "0":
                        return R.layout.widget_horizontal_left_shadow_none;
                    case "1":
                        return R.layout.widget_horizontal_left_shadow_normal;
                    case "2":
                        return R.layout.widget_horizontal_left_shadow_bold;
                    case "3":
                        return R.layout.widget_horizontal_left_shadow_bold_light;
                    default:
                        return R.layout.widget_horizontal_left_shadow_none;
                }
            case "2":
                switch (shadowOption) {
                    case "0":
                        return R.layout.widget_horizontal_right_shadow_none;
                    case "1":
                        return R.layout.widget_horizontal_right_shadow_normal;
                    case "2":
                        return R.layout.widget_horizontal_right_shadow_bold;
                    case "3":
                        return R.layout.widget_horizontal_right_shadow_bold_light;
                    default:
                        return R.layout.widget_horizontal_right_shadow_none;
                }
            case "3":
                switch (shadowOption) {
                    case "0":
                        return sourceOnRight ? R.layout.widget_vertical_shadow_none_to_right : R.layout.widget_vertical_shadow_none_to_left;
                    case "1":
                        return sourceOnRight ? R.layout.widget_vertical_shadow_normal_to_right : R.layout.widget_vertical_shadow_normal_to_left;
                    case "2":
                        return sourceOnRight ? R.layout.widget_vertical_shadow_bold_to_right : R.layout.widget_vertical_shadow_bold_to_left;
                    case "3":
                        return sourceOnRight ? R.layout.widget_vertical_shadow_bold_light_to_right : R.layout.widget_vertical_shadow_bold_light_to_left;
                    default:
                        return R.layout.widget_vertical_shadow_none_to_left;
                }
        }
    }

    public boolean isConvertTraditional() {
        return SPUtils.getBoolean((Context) HitokotoApplication.getInstance(), "com.flyqie.hitokoto_widget_preferences", "checkbox_convert_traditional", false);
    }
}
