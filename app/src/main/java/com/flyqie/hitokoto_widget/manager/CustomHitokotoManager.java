package com.flyqie.hitokoto_widget.manager;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.util.Constants;
import com.flyqie.hitokoto_widget.util.FileProviderUtils;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.SPUtils;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class CustomHitokotoManager {

    public static boolean importHitokotos(Context context, String rawText, boolean showToast) throws JSONException, IOException {
        int importedCount = 0;
        Logx.debug("multiHitokotos:" + rawText);
        long startTime = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Logx.debug("自定义hitokoto的开始时间:" + dateFormat.format(Long.valueOf(System.currentTimeMillis())));
        File dataFile = new File(Constants.CUSTOM_HITOKOTO_FILE);
        JSONArray hitokotos = loadHitokotos(context);
        JSONArray parsedArray = null;
        try {
            parsedArray = new JSONArray(rawText);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (parsedArray == null) {
            parsedArray = new JSONArray();
            for (String line : rawText.split("\\n")) {
                if (line != null && !"".equals(line)) {
                    String[] parts = line.split("——");
                    if (parts.length > 0) {
                        JSONObject item = new JSONObject();
                        if (parts.length < 2) {
                            item.put("hitokoto", parts[0]);
                            item.put("source", "");
                        } else {
                            item.put("hitokoto", parts[0]);
                            item.put("source", parts[1]);
                        }
                        parsedArray.put(item);
                    }
                }
            }
        }
        for (int i = 0; i < parsedArray.length(); i++) {
            JSONObject item = parsedArray.optJSONObject(i);
            if (item != null) {
                String hitokoto = item.optString("hitokoto");
                if (!"".equals(hitokoto)) {
                    if (findIndexByField(hitokoto, "hitokoto", hitokotos) == -1) {
                        importedCount++;
                        hitokotos.put(item);
                    }
                }
            }
        }
        writeJsonArray(dataFile, hitokotos);
        if (showToast) {
            Toast.makeText(context, context.getString(R.string.msg_import_success, importedCount), Toast.LENGTH_SHORT).show();
        }
        long endTime = System.currentTimeMillis();
        Logx.debug("自定义hitokoto的结束时间:" + dateFormat.format(Long.valueOf(System.currentTimeMillis())));
        Logx.debug("自定义hitokoto的总数量：" + importedCount + ",总耗时:" + ((endTime - startTime) / 1000.0d) + "s");
        return true;
    }

    public static boolean saveJsonArray(JSONArray hitokotos) throws IOException {
        Logx.debug("multiHitokotos:" + hitokotos);
        long startTime = System.currentTimeMillis();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        Logx.debug("自定义hitokoto的开始时间:" + dateFormat.format(Long.valueOf(System.currentTimeMillis())));
        writeJsonArray(new File(Constants.CUSTOM_HITOKOTO_FILE), hitokotos);
        long endTime = System.currentTimeMillis();
        Logx.debug("自定义hitokoto的结束时间:" + dateFormat.format(Long.valueOf(System.currentTimeMillis())));
        Logx.debug("自定义hitokoto的总数量：0,总耗时:" + ((endTime - startTime) / 1000.0d) + "s");
        return true;
    }

    public static boolean saveHitokoto(Context context, String hitokoto, String source) throws JSONException, IOException {
        return saveHitokoto(context, hitokoto, source, true, -1);
    }

    public static boolean saveHitokoto(Context context, String hitokoto, String source, boolean showToast) throws JSONException, IOException {
        return saveHitokoto(context, hitokoto, source, showToast, -1);
    }

    public static boolean updateHitokoto(Context context, String oldHitokoto, String newHitokoto, String oldSource, String newSource) throws JSONException, IOException {
        if (TextUtils.isEmpty(newHitokoto)) {
            Toast.makeText(context, context.getString(R.string.msg_hitokoto_empty), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (oldHitokoto.equals(newHitokoto) && oldSource.equals(newSource)) {
            return true;
        }
        int index = findIndexByField(oldHitokoto, "hitokoto", loadHitokotos(context));
        if (index == -1) {
            return false;
        }
        return saveHitokoto(context, newHitokoto, newSource, true, index);
    }

    public static boolean saveHitokoto(Context context, String hitokoto, String source, boolean showToast, int index) throws JSONException, IOException {
        JSONObject item = new JSONObject();
        item.put("hitokoto", hitokoto);
        item.put("source", source);
        File dataFile = new File(Constants.CUSTOM_HITOKOTO_FILE);
        JSONArray hitokotos = loadHitokotos(context);
        if (findIndexByField(hitokoto, "hitokoto", hitokotos) != -1) {
            if (showToast) {
                Toast.makeText(context, context.getString(R.string.msg_hitokoto_exists), Toast.LENGTH_SHORT).show();
            }
            return false;
        }
        if (index != -1) {
            hitokotos.put(index, item);
        } else {
            hitokotos.put(item);
        }
        writeJsonArray(dataFile, hitokotos);
        if (!showToast) {
            return true;
        }
        Toast.makeText(context, context.getString(R.string.msg_hitokoto_saved), Toast.LENGTH_SHORT).show();
        return true;
    }

    public static JSONArray loadHitokotos(Context context) {
        try {
            migrateOldHitokotoFile();
            File dataFile = new File(Constants.CUSTOM_HITOKOTO_FILE);
            if (!dataFile.exists()) {
                return new JSONArray();
            }
            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(dataFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
            }
            if (TextUtils.isEmpty(builder)) {
                return new JSONArray();
            }
            String content = builder.toString();
            if (content.startsWith("\uFEFF")) {
                content = content.substring(1);
            }
            return new JSONArray(content);
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    private static void migrateOldHitokotoFile() {
        try {
            File oldFile = new File(Constants.OLD_CUSTOM_HITOKOTO_FILE);
            File dataFile = new File(Constants.CUSTOM_HITOKOTO_FILE);
            if (!oldFile.exists() || oldFile.length() <= 0) {
                return;
            }
            StringBuilder builder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(oldFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
            }
            Logx.debug("读取已保存的旧版hitikoto文件内容：" + builder);
            JSONArray migrated = new JSONArray();
            if (!TextUtils.isEmpty(builder.toString())) {
                JSONArray oldArray = new JSONArray(builder.toString());
                for (int i = 0; i < oldArray.length(); i++) {
                    String hitokoto = oldArray.getString(i);
                    JSONObject item = new JSONObject();
                    item.put("hitokoto", hitokoto);
                    item.put("source", "");
                    migrated.put(item);
                }
            }
            if (!dataFile.exists() || dataFile.length() == 0) {
                Logx.debug("将自定义hitokoto保存至文件:" + migrated);
                writeJsonArray(dataFile, migrated);
                oldFile.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Logx.debug("CustomHitokotoActivity 老版数据转换失败:" + e.getMessage());
        }
    }

    private static void writeJsonArray(File dataFile, JSONArray hitokotos) throws IOException {
        File parentFile = dataFile.getParentFile();
        if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
            throw new IOException("Unable to create directory");
        }
        try (FileOutputStream outputStream = new FileOutputStream(dataFile)) {
            outputStream.write(hitokotos.toString().getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        }
    }

    public static void deleteHitokoto(Context context, String hitokoto) throws IOException, JSONException {
        deleteHitokoto(context, hitokoto, true);
    }

    public static void deleteHitokoto(Context context, String hitokoto, boolean showToast) throws IOException, JSONException {
        JSONArray hitokotos = loadHitokotos(context);
        int index = findIndexByField(hitokoto, "hitokoto", hitokotos);
        int originalLength = hitokotos.length();
        if (index == -1) {
            if (showToast) {
                Toast.makeText(context, context.getString(R.string.msg_hitokoto_not_found), Toast.LENGTH_SHORT).show();
            }
        } else {
            JSONArray remaining = SPUtils.removeItem(hitokotos, index);
            saveJsonArray(remaining);
            if (originalLength <= remaining.length() || !showToast) {
                return;
            }
            Toast.makeText(context, context.getString(R.string.msg_deleted), Toast.LENGTH_SHORT).show();
        }
    }

    public static int findIndexByField(String value, String fieldName, JSONArray array) {
        JSONObject item;
        String trimmedValue = value.trim();
        for (int i = 0; i < array.length() && (item = array.optJSONObject(i)) != null; i++) {
            String fieldValue = item.optString(fieldName);
            if (!TextUtils.isEmpty(fieldValue) && trimmedValue.equals(fieldValue.trim())) {
                return i;
            }
        }
        return -1;
    }

    public static void openFile(Context context, String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            Toast.makeText(context, context.getString(R.string.msg_file_not_found, filePath), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent("android.intent.action.VIEW");
        intent.addCategory("android.intent.category.DEFAULT");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        FileProviderUtils.attachFileToIntent(context, intent, "text/plain", file, false);
        context.startActivity(intent);
    }

    public static void openCustomDataFile(Context context) {
        openFile(context, Constants.CUSTOM_HITOKOTO_FILE);
    }
}
