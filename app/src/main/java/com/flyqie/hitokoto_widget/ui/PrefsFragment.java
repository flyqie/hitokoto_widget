package com.flyqie.hitokoto_widget.ui;

import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import androidx.preference.CheckBoxPreference;
import androidx.preference.EditTextPreference;
import androidx.preference.MultiSelectListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import android.text.Html;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.github.danielnilsson9.colorpickerview.view.ColorPickerView;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.ApiBean;
import com.flyqie.hitokoto_widget.crash.CrashHandler;
import com.flyqie.hitokoto_widget.manager.APIConfig;
import com.flyqie.hitokoto_widget.manager.CustomHitokotoManager;
import com.flyqie.hitokoto_widget.manager.HitokotoConfigManager;
import com.flyqie.hitokoto_widget.manager.HitokotoRefreshScheduler;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import com.flyqie.hitokoto_widget.util.FileProviderUtils;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;

public class PrefsFragment extends PreferenceFragmentCompat implements SharedPreferences.OnSharedPreferenceChangeListener {

    private static final String[] KAOMOJI_TOAST_MESSAGES = {
            "(｡･ω･｡)ﾉ♡ 今天也要元气满满哦～",
            "(ノ≧∇≦)ノ 捕捉到一只正在戳版本号的小伙伴！",
            "(´･ω･`) 再戳就要坏掉啦……",
            "٩(ˊᗜˋ*)و 一言不合就卖萌～",
            "(づ｡◕‿‿◕｡)づ 给你一个爱的抱抱！",
            "(≧▽≦) 恭喜发现隐藏彩蛋！"
    };
    private final Random kaomojiRandom = new Random();

    private CheckBoxPreference autoRefreshCheckBox;
    private Preference colorPreference;
    private EditTextPreference hitokotoTextSizePreference;
    private EditTextPreference sourceTextSizePreference;
    private EditTextPreference refreshIntervalPreference;
    private EditTextPreference verticalColumnPreference;
    private EditText colorEditText;
    private MultiSelectListPreference hitokotoFromPreference;
    private Preference versionPreference;
    private int versionClickCount = 0;
    private long lastVersionClickTime = 0;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        getPreferenceManager().setSharedPreferencesName("com.flyqie.hitokoto_widget_preferences");
        setPreferencesFromResource(R.xml.preferences, rootKey);
        initPreferences();
    }

    @Override
    public void onResume() {
        super.onResume();
        Logx.debug("PrefsFragment onResume");
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        if (this.hitokotoFromPreference == null) {
            this.hitokotoFromPreference = (MultiSelectListPreference) findPreference("set_hitokoto_from");
        }
        if (this.versionPreference == null) {
            this.versionPreference = findPreference("tv_version");
        }
        APIConfig.initDefaultConfig(getActivity());
        List<JSONObject> apiList = APIConfig.toJsonObjects(APIConfig.loadApiConfigArray(getActivity()));
        if (apiList.size() == 0) {
            try {
                for (ApiBean api : APIConfig.getDefaultApis(getActivity())) {
                    apiList.add(new JSONObject(api.toString()));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        String[] apiIds = APIConfig.extractStringArray(apiList, "apiId");
        this.hitokotoFromPreference.setEntries(APIConfig.extractStringArray(apiList, "apiName"));
        this.hitokotoFromPreference.setEntryValues(apiIds);
        this.hitokotoFromPreference.setDefaultValue(new String[]{"0"});
        Set<String> validApiIds = new HashSet<>();
        for (String apiId : apiIds) {
            validApiIds.add(apiId);
        }
        Set<String> selectedSources = HitokotoConfigManager.getInstance().getHitokotoSources();
        Set<String> filteredSources = new HashSet<>();
        boolean sourceChanged = false;
        for (String source : selectedSources) {
            if (validApiIds.contains(source)) {
                filteredSources.add(source);
            } else {
                sourceChanged = true;
            }
        }
        if (filteredSources.isEmpty()) {
            filteredSources.add("0");
            sourceChanged = true;
        }
        if (sourceChanged) {
            HitokotoConfigManager.getInstance().setHitokotoSources(new HashSet<>(filteredSources));
            if (this.hitokotoFromPreference != null) {
                this.hitokotoFromPreference.setValues(filteredSources);
            }
        }
        updateVersionPreferenceTitle();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Logx.debug("PrefsFragment onDestroy");
        if (getPreferenceManager() != null && getPreferenceManager().getSharedPreferences() != null) {
            getPreferenceManager().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
        }
    }

    private void initPreferences() {
        Logx.debug("PrefsFragment initPreferences");
        this.hitokotoTextSizePreference = (EditTextPreference) findPreference("edt_hitokoto_text_size");
        this.sourceTextSizePreference = (EditTextPreference) findPreference("edt_source_text_size");
        this.refreshIntervalPreference = (EditTextPreference) findPreference("list_time_interval");
        this.verticalColumnPreference = (EditTextPreference) findPreference("edt_vertical_column_adapter");
        this.autoRefreshCheckBox = (CheckBoxPreference) findPreference("checkbox_auto_refresh");
        this.colorPreference = findPreference("tv_custom_font_color");
        updateColorPreferenceSummary(HitokotoConfigManager.getInstance().getTextColor());
        this.hitokotoFromPreference = (MultiSelectListPreference) findPreference("set_hitokoto_from");
        this.versionPreference = findPreference("tv_version");
        updateVersionPreferenceTitle();
    }

    private void updateVersionPreferenceTitle() {
        if (this.versionPreference == null || getActivity() == null) {
            return;
        }
        String versionName = CommonUtils.getAppVersion((Context) getActivity(), 2);
        if (versionName != null) {
            this.versionPreference.setTitle(getString(R.string.pref_version_format, versionName));
        }
    }

    @Override
    public boolean onPreferenceTreeClick(Preference preference) {
        Logx.debug("onPreferenceTreeClick");
        Intent intent = new Intent();
        switch (preference.getKey()) {
            case "test_speed":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) TestSpeedActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "show_statistics":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) StatisticsActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "history_record":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) HistoryActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "tv_thanks_list":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) ThanksActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "tv_version":
                long now = System.currentTimeMillis();
                if (this.lastVersionClickTime != 0 && now - this.lastVersionClickTime <= 500) {
                    this.versionClickCount++;
                } else {
                    this.versionClickCount = 1;
                }
                this.lastVersionClickTime = now;
                if (this.versionClickCount == 3 && isSimplifiedChineseUser()) {
                    String message = KAOMOJI_TOAST_MESSAGES[this.kaomojiRandom.nextInt(KAOMOJI_TOAST_MESSAGES.length)];
                    Toast.makeText(getActivity(), message, Toast.LENGTH_LONG).show();
                }
                if (this.versionClickCount == 5) {
                    Toast.makeText(getActivity(), getString(R.string.msg_click_hehe), Toast.LENGTH_SHORT).show();
                }
                if (this.versionClickCount == 10) {
                    this.versionClickCount = 0;
                    Toast.makeText(getActivity(), getString(R.string.msg_click_fast), Toast.LENGTH_SHORT).show();
                }
                return false;
            case "share_current_hitokoto":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) ShareActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "edt_custom_font_color":
                showCustomColorDialog();
                return false;
            case "tv_question":
                showQuestionDialog();
                return false;
            case "tv_crash_path":
                openLatestCrashLog();
                return false;
            case "refresh_hitokoto":
                HitokotoRefreshScheduler.start(getActivity(), true, true);
                return false;
            case "tv_reset_api_config":
                File configFile = new File(APIConfig.getConfigFilePath(getActivity()));
                if (configFile.exists()) {
                    configFile.delete();
                }
                if (APIConfig.initDefaultConfig(getActivity())) {
                    Toast.makeText(getActivity(), getString(R.string.msg_reset_success), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), getString(R.string.msg_reset_failed), Toast.LENGTH_SHORT).show();
                }
                return false;
            case "tv_open_api_config":
                CustomHitokotoManager.openFile(getActivity(), APIConfig.getConfigFilePath(getActivity()));
                return false;
            case "tv_manage_hitokoto":
                intent.setComponent(new ComponentName(getActivity(), (Class<?>) DataManageActivity.class));
                getActivity().startActivity(intent);
                return false;
            case "tv_custom_font_color":
                showColorPickerDialog();
                return false;
            case "checkbox_not_show_source":
                broadcastWidgetRefresh();
                return false;
            case "checkbox_text_bold":
                broadcastWidgetRefresh();
                return false;
            case "checkbox_convert_traditional":
                broadcastWidgetRefresh();
                return false;
            default:
                return true;
        }
    }

    private void openLatestCrashLog() {
        File latestCrashFile = CrashHandler.getLatestCrashFile(getActivity());
        if (latestCrashFile == null || !latestCrashFile.exists()) {
            Toast.makeText(getActivity(), getString(R.string.msg_no_crash_log), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.addCategory("android.intent.category.DEFAULT");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        FileProviderUtils.attachFileToIntent(getActivity(), intent, "text/plain", latestCrashFile, false);
        startActivity(Intent.createChooser(intent, getString(R.string.title_open_with)));
    }

    private void showCustomColorDialog() {
        View dialogView;
        final AlertDialog dialog = new AlertDialog.Builder(getActivity()).create();
        LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        if (inflater == null) {
            return;
        }
        dialogView = inflater.inflate(R.layout.dialog_custom_color_design, (ViewGroup) new LinearLayout(getActivity()), false);
        dialog.show();
        dialog.setCancelable(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setContentView(dialogView, new ViewGroup.LayoutParams(-1, -2));
        } else {
            dialog.setContentView(dialogView, new ViewGroup.LayoutParams(-1, -2));
        }
        ((TextView) dialogView.findViewById(R.id.dialog_title)).setText(getString(R.string.title_color_dialog));
        this.colorEditText = (EditText) dialogView.findViewById(R.id.dialog_edt);
        this.colorEditText.setText(colorToHexString(SPUtils.getInt(getActivity(), "com.flyqie.hitokoto_widget_preferences", "tv_custom_font_color", 16777215)));
        dialogView.findViewById(R.id.dialog_confirm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                try {
                    String colorString = PrefsFragment.this.colorEditText.getText().toString();
                    if (!TextUtils.isEmpty(colorString) && colorString.length() == 4 && colorString.charAt(0) == '#') {
                        String redHex = colorString.substring(1, 2);
                        String greenHex = colorString.substring(2, 3);
                        String blueHex = colorString.substring(3, 4);
                        colorString = "#" + (redHex + redHex) + (greenHex + greenHex) + (blueHex + blueHex);
                    }
                    Logx.debug("PrefsFragment colorStr:" + colorString);
                    PrefsFragment.this.saveColorPreference(Color.parseColor(colorString));
                } catch (Exception unused) {
                    PrefsFragment.this.saveColorPreference(Color.parseColor("#FFFFFF"));
                    Toast.makeText(PrefsFragment.this.getActivity(), PrefsFragment.this.getString(R.string.msg_color_format_invalid), Toast.LENGTH_SHORT).show();
                }
            }
        });
        dialogView.findViewById(R.id.dialog_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    private void showQuestionDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getActivity());
        builder.setTitle(Html.fromHtml(getString(R.string.title_question_dialog)));
        builder.setMessage(Html.fromHtml(getString(R.string.question_message)));
        builder.setCancelable(false);
        builder.setPositiveButton(R.string.action_ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
            }
        });
        builder.create().show();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        Logx.debug("sharedPreferenceChanged");
        switch (key) {
            case "set_hitokoto_from":
                HitokotoRefreshScheduler.start(getActivity(), true);
                break;
            case "checkbox_auto_refresh":
                Boolean autoRefresh = Boolean.valueOf(sharedPreferences.getBoolean("checkbox_auto_refresh", false));
                Logx.debug("自动刷新：" + autoRefresh);
                this.autoRefreshCheckBox.setChecked(autoRefresh.booleanValue());
                if (autoRefresh.booleanValue()) {
                    HitokotoRefreshScheduler.start(getActivity(), true, false);
                    break;
                } else {
                    HitokotoRefreshScheduler.stop(getActivity());
                    break;
                }
            case "checkbox_right_top_click":
                broadcastWidgetRefresh();
                break;
            case "tv_custom_font_color":
                Logx.debug("拖动选择颜色 色值变了");
                broadcastWidgetRefresh();
                break;
            case "edt_hitokoto_text_size":
                try {
                    float textSize = HitokotoConfigManager.getInstance().getHitokotoTextSize();
                    if (textSize > 25.0f || textSize < 12.0f) {
                        throw new Exception();
                    }
                } catch (Exception unused) {
                    Toast.makeText(getActivity(), getString(R.string.msg_font_size_out_of_range), Toast.LENGTH_SHORT).show();
                    this.hitokotoTextSizePreference.setText("18");
                }
                broadcastWidgetRefresh();
                break;
            case "edt_vertical_column_adapter":
                try {
                    if (HitokotoConfigManager.getInstance().getVerticalColumnLimit() <= 0) {
                        throw new Exception();
                    }
                } catch (Exception unused2) {
                    Toast.makeText(getActivity(), getString(R.string.msg_vertical_column_min), Toast.LENGTH_SHORT).show();
                    this.verticalColumnPreference.setText("1");
                }
                broadcastWidgetRefresh();
                break;
            case "edt_source_text_size":
                try {
                    float textSize = HitokotoConfigManager.getInstance().getSourceTextSize();
                    if (textSize > 25.0f || textSize < 12.0f) {
                        throw new Exception();
                    }
                } catch (Exception unused3) {
                    Toast.makeText(getActivity(), getString(R.string.msg_font_size_out_of_range), Toast.LENGTH_SHORT).show();
                    this.sourceTextSizePreference.setText("18");
                }
                broadcastWidgetRefresh();
                break;
            case "list_gravity_option":
                broadcastWidgetRefresh();
                break;
            case "list_source_position_option":
                broadcastWidgetRefresh();
                break;
            case "list_shadow_option":
                broadcastWidgetRefresh();
                break;
            case "list_time_interval":
                try {
                    String interval = sharedPreferences.getString("list_time_interval", "1");
                    if ((TextUtils.isEmpty(interval) || Float.parseFloat(interval) > 1440.0f || Float.parseFloat(interval) < 1.0f) && !"1994".equals(interval)) {
                        Toast.makeText(getActivity(), getString(R.string.msg_interval_invalid_debug, interval), Toast.LENGTH_SHORT).show();
                        throw new Exception();
                    }
                } catch (Exception e) {
                    Toast.makeText(getActivity(), e.getMessage() != null ? e.getMessage() : getString(R.string.msg_refresh_interval_fallback), Toast.LENGTH_SHORT).show();
                    this.refreshIntervalPreference.setText("1");
                    return;
                }
                HitokotoRefreshScheduler.restart(getActivity(), false);
                break;
        }
    }

    private void broadcastWidgetRefresh() {
        Intent intent = new Intent(getActivity(), (Class<?>) HitokotoWidgetProvider.class);
        intent.setAction("com.flyqie.hitokoto_widget.widget");
        int[] appWidgetIds = AppWidgetManager.getInstance(getActivity()).getAppWidgetIds(new ComponentName(getActivity(), (Class<?>) HitokotoWidgetProvider.class));
        for (int i = appWidgetIds.length - 1; i >= 0; i += -1) {
            Logx.debug("改变布局发送广播:,ids[" + i + "]=" + appWidgetIds[i]);
        }
        intent.putExtra("appWidgetIds", appWidgetIds);
        getActivity().sendBroadcast(intent);
    }

    private void saveColorPreference(int color) {
        if (getActivity() == null) {
            return;
        }
        SPUtils.putInt(getActivity(), "com.flyqie.hitokoto_widget_preferences", "tv_custom_font_color", color);
        updateColorPreferenceSummary(color);
    }

    private void updateColorPreferenceSummary(int color) {
        if (this.colorPreference != null) {
            this.colorPreference.setSummary(String.format("#%08X", color));
        }
    }

    private void showColorPickerDialog() {
        if (getActivity() == null) {
            return;
        }
        ColorPickerView pickerView = new ColorPickerView(getActivity());
        pickerView.setAlphaSliderVisible(false);
        pickerView.setColor(HitokotoConfigManager.getInstance().getTextColor());
        int padding = CommonUtils.dpToPx(getActivity(), 16.0f);
        pickerView.setPadding(padding, padding / 2, padding, 0);
        new androidx.appcompat.app.AlertDialog.Builder(getActivity())
                .setTitle(R.string.title_color_dialog)
                .setView(pickerView)
                .setPositiveButton(R.string.action_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        saveColorPreference(pickerView.getColor());
                    }
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private boolean isSimplifiedChineseUser() {
        Locale locale = getResources().getConfiguration().getLocales().get(0);
        if (!"zh".equalsIgnoreCase(locale.getLanguage())) {
            return false;
        }
        String script = locale.getScript();
        if (!TextUtils.isEmpty(script)) {
            return !"Hant".equalsIgnoreCase(script);
        }
        String country = locale.getCountry();
        return !"TW".equalsIgnoreCase(country) && !"HK".equalsIgnoreCase(country) && !"MO".equalsIgnoreCase(country);
    }

    public String colorToHexString(int color) {
        int red = (16711680 & color) >> 16;
        int green = (65280 & color) >> 8;
        int blue = color & 255;
        String redHex = Integer.toHexString(red);
        if (redHex.length() == 1) {
            redHex = redHex + redHex;
        }
        String greenHex = Integer.toHexString(green);
        if (greenHex.length() == 1) {
            greenHex = greenHex + greenHex;
        }
        String blueHex = Integer.toHexString(blue);
        if (blueHex.length() == 1) {
            blueHex = blueHex + blueHex;
        }
        return "#" + redHex + greenHex + blueHex;
    }
}
