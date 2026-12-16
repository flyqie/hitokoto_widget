package com.flyqie.hitokoto_widget.manager;

import android.content.Context;
import android.text.TextUtils;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.ApiBean;
import com.flyqie.hitokoto_widget.util.JsonTool;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class APIConfig {

    public static final String OFFICIAL_API_ID = "0";
    public static final String LOCAL_API_ID = "1";

    public static ApiBean getOfficialApi(Context context) {
        return new ApiBean(OFFICIAL_API_ID, context.getString(R.string.source_official), "https://v1.hitokoto.cn/?encode=json", "hitokoto", "from", "json");
    }

    public static ApiBean getLocalApi(Context context) {
        return new ApiBean(LOCAL_API_ID, context.getString(R.string.source_local), "", "hitokoto", "source");
    }

    public static ApiBean[] getDefaultApis(Context context) {
        return new ApiBean[]{getOfficialApi(context), getLocalApi(context)};
    }

    private static File getConfigFile(Context context) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) {
            dir = context.getFilesDir();
        }
        return new File(dir, "apiConfig.json");
    }

    private static String readConfigText(File configFile) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        String content = builder.toString();
        if (content.startsWith("\uFEFF")) {
            content = content.substring(1);
        }
        return content;
    }

    private static void writeConfigText(File configFile, String content) throws IOException {
        File parentFile = configFile.getParentFile();
        if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
            throw new IOException("Unable to create config directory");
        }
        try (FileOutputStream outputStream = new FileOutputStream(configFile)) {
            outputStream.write(content.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();
        }
    }

    public static String getConfigFilePath(Context context) {
        return getConfigFile(context).getAbsolutePath();
    }

    public static synchronized boolean initDefaultConfig(Context context) {
        try {
            File configFile = getConfigFile(context);
            JSONArray currentConfig = configFile.exists() ? loadApiConfigArray(context) : new JSONArray();
            JSONArray migratedConfig = new JSONArray();
            for (ApiBean api : getDefaultApis(context)) {
                migratedConfig.put(new JSONObject(api.toString()));
            }
            for (int i = 0; i < currentConfig.length(); i++) {
                JSONObject item = currentConfig.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                if (isDefaultApiId(item.optString("apiId", "")) || isLegacyBuiltInApi(item)) {
                    continue;
                }
                migratedConfig.put(item);
            }
            String newContent = JsonTool.format(migratedConfig.toString());
            if (configFile.exists() && newContent.equals(readConfigText(configFile))) {
                return true;
            }
            writeConfigText(configFile, newContent);
            return true;
        } catch (IOException unused) {
            return false;
        } catch (JSONException unused2) {
            return false;
        }
    }

    private static boolean isDefaultApiId(String apiId) {
        return OFFICIAL_API_ID.equals(apiId) || LOCAL_API_ID.equals(apiId);
    }

    private static boolean isLegacyBuiltInApi(JSONObject item) {
        String apiAddress = item.optString("apiAddress", "");
        return apiAddress.contains("api.lwl12.com")
                || apiAddress.contains("api.imjad.cn")
                || apiAddress.contains("hitoapi.cc")
                || apiAddress.contains("api.satori.moe")
                || apiAddress.contains("open.iciba.com")
                || apiAddress.contains("yiju.ml");
    }

    public static synchronized boolean saveApi(Context context, ApiBean api, boolean showToast) throws JSONException, IOException {
        File configFile = getConfigFile(context);
        JSONObject apiJson = new JSONObject();
        apiJson.put("apiId", api.getApiId());
        apiJson.put("apiName", api.getApiName());
        apiJson.put("apiAddress", api.getApiAddress());
        apiJson.put("apiHitokotoKey", api.getHitokotoKey());
        apiJson.put("apiSourceKey", api.getSourceKey());
        apiJson.put("resultType", api.getResultType());
        JSONArray configArray = loadApiConfigArray(context);
        int existingIndex = CustomHitokotoManager.findIndexByField(api.getApiId(), "apiId", configArray);
        if (existingIndex != -1) {
            configArray.put(existingIndex, apiJson);
            if (showToast) {
                Toast.makeText(context, context.getString(R.string.msg_api_exists), Toast.LENGTH_SHORT).show();
                return false;
            }
        } else {
            configArray.put(apiJson);
        }
        writeConfigText(configFile, JsonTool.format(configArray.toString()));
        if (!showToast) {
            return true;
        }
        Toast.makeText(context, context.getString(R.string.msg_api_saved), Toast.LENGTH_SHORT).show();
        return true;
    }

    public static synchronized JSONArray loadApiConfigArray(Context context) {
        try {
            File configFile = getConfigFile(context);
            if (!configFile.exists()) {
                return new JSONArray();
            }
            String content = readConfigText(configFile);
            if (TextUtils.isEmpty(content)) {
                return new JSONArray();
            }
            return new JSONArray(content);
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    public static List<JSONObject> toJsonObjects(JSONArray array) {
        ArrayList<JSONObject> result = new ArrayList();
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json != null) {
                result.add(json);
            }
        }
        return result;
    }

    public static List<ApiBean> parseApiBeans(JSONArray array) {
        ArrayList<ApiBean> result = new ArrayList();
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.optJSONObject(i);
            if (json != null) {
                String apiName = json.optString("apiName", "");
                String apiId = json.optString("apiId", "");
                String apiAddress = json.optString("apiAddress", "");
                String hitokotoKey = json.optString("apiHitokotoKey", "hitokoto");
                String sourceKey = json.optString("apiSourceKey", "source");
                String resultType = json.optString("resultType", "json");
                if (!TextUtils.isEmpty(apiName) && !TextUtils.isEmpty(apiId) && !TextUtils.isEmpty(apiAddress)) {
                    result.add(new ApiBean(apiId, apiName, apiAddress, hitokotoKey, sourceKey, resultType));
                }
            }
        }
        return result;
    }

    public static String[] extractStringArray(List<JSONObject> list, String key) {
        ArrayList<String> values = new ArrayList();
        for (JSONObject json : list) {
            String value = json.optString(key, "");
            if (!TextUtils.isEmpty(value)) {
                values.add(value);
            }
        }
        String[] result = new String[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }
        return result;
    }

    public static ApiBean findApiById(Context context, String apiId) {
        JSONArray configArray = loadApiConfigArray(context);
        if (configArray.length() == 0) {
            try {
                for (ApiBean api : getDefaultApis(context)) {
                    configArray.put(new JSONObject(api.toString()));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        for (int i = 0; i < configArray.length(); i++) {
            JSONObject json = configArray.optJSONObject(i);
            if (json != null && apiId.equals(json.optString("apiId"))) {
                return new ApiBean(apiId, json.optString("apiName"), json.optString("apiAddress"), json.optString("apiHitokotoKey", "hitokoto"), json.optString("apiSourceKey", "source"), json.optString("resultType", "json"));
            }
        }
        return null;
    }
}
