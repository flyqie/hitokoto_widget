package com.flyqie.hitokoto_widget.manager;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.widget.Toast;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.flyqie.hitokoto_widget.HitokotoApplication;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.bean.ApiBean;
import com.flyqie.hitokoto_widget.bean.HistoryBean;
import com.flyqie.hitokoto_widget.bean.HitokotoBean;
import com.flyqie.hitokoto_widget.net.VolleyRequest;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import com.flyqie.hitokoto_widget.util.Logx;
import com.flyqie.hitokoto_widget.util.RandomUtils;
import com.flyqie.hitokoto_widget.util.SPUtils;
import com.flyqie.hitokoto_widget.widget.HitokotoWidgetProvider;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class RefreshTool {

    private static boolean isRefreshing = false;

    public interface RefreshCallback {
        void onSuccess(String responseJson);

        void onError(String errorMessage);
    }

    public static void refreshWidget(int appWidgetId) {
        refreshWidget(appWidgetId, false);
    }

    public static void refreshWidget(int appWidgetId, boolean fromClick) {
        Intent intent = new Intent(HitokotoApplication.getInstance(), (Class<?>) HitokotoWidgetProvider.class);
        intent.setAction("com.flyqie.hitokoto_widget.refresh");
        intent.putExtra("appWidgetId", appWidgetId);
        intent.putExtra("isFromClickEvent", fromClick);
        HitokotoApplication.getInstance().sendBroadcast(intent);
    }

    public static void refreshWidget(int appWidgetId, boolean showSuccess, boolean fromClick) {
        refreshWidget(appWidgetId, showSuccess, fromClick, null);
    }

    public static void refreshWidget(int appWidgetId, boolean showSuccess, boolean fromClick, Runnable onComplete) {
        if (CommonUtils.isNetworkAvailable(HitokotoApplication.getInstance())) {
            refreshData(appWidgetId, getSelectedSourceId(), showSuccess, fromClick, onComplete);
        } else if (HitokotoConfigManager.getInstance().hasLocalSourceEnabled()) {
            refreshFromCustom(appWidgetId, APIConfig.getLocalApi(HitokotoApplication.getInstance()), showSuccess, onComplete);
        } else if (onComplete != null) {
            onComplete.run();
        }
    }

    private static void refreshData(int appWidgetId, String sourceId, boolean showSuccess, boolean fromClick, Runnable onComplete) {
        Logx.debug("refreshData 本次刷新使用的源:" + sourceId);
        StatisticsManager.getInstance().incrementRefreshCount();
        if (TextUtils.isEmpty(sourceId)) {
            sourceId = getSelectedSourceId();
        }
        if ("1".equals(sourceId)) {
            refreshFromCustom(appWidgetId, APIConfig.getLocalApi(HitokotoApplication.getInstance()), showSuccess, onComplete);
            return;
        }
        ApiBean api = APIConfig.findApiById(HitokotoApplication.getInstance(), sourceId);
        Logx.debug("refreshData 本次刷新使用的appWidgetId:" + appWidgetId + ",url:" + (api != null ? api.getApiAddress() : APIConfig.getOfficialApi(HitokotoApplication.getInstance()).getApiAddress()));
        refreshFromNetwork(appWidgetId, api != null ? api : APIConfig.getOfficialApi(HitokotoApplication.getInstance()), showSuccess, fromClick, onComplete);
    }

    private static void refreshFromNetwork(final int appWidgetId, final ApiBean api, final boolean showSuccess, boolean fromClick, final Runnable onComplete) {
        Logx.debug("刷新:refreshNet");
        boolean wifiAvailable = CommonUtils.isWifiAvailable(HitokotoApplication.getInstance());
        if (!HitokotoConfigManager.getInstance().isOnlyWifiEnabled() || wifiAvailable || fromClick) {
            final HitokotoApplication application = HitokotoApplication.getInstance();
            requestHitokoto(api, new RefreshCallback() {
                @Override
                public void onSuccess(String responseJson) {
                    try {
                        Logx.debug("refreshNet refresh success:" + responseJson);
                        RefreshTool.updateWidget(appWidgetId, application, responseJson, api.getApiName(), showSuccess ? application.getString(R.string.action_refresh_success) : "");
                    } finally {
                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }
                }

                @Override
                public void onError(String errorMessage) {
                    try {
                        Logx.debug("refreshNet  error:" + errorMessage);
                        if (showSuccess) {
                            Toast.makeText(application, application.getString(R.string.msg_refresh_failed, errorMessage), Toast.LENGTH_SHORT).show();
                        }
                    } finally {
                        if (onComplete != null) {
                            onComplete.run();
                        }
                    }
                }
            });
        } else if (onComplete != null) {
            onComplete.run();
        }
    }

    private static void refreshFromCustom(int appWidgetId, ApiBean api, boolean showSuccess, Runnable onComplete) {
        Logx.debug("刷新:refreshCustom");
        HitokotoApplication application = HitokotoApplication.getInstance();
        try {
            Logx.debug("允许写入文件");
            JSONArray allHitokotos = CustomHitokotoManager.loadHitokotos(application);
            JSONArray remainingHitokotos = new JSONArray();
            if (allHitokotos.length() > 0) {
                String currentHitokoto = getCurrentHitokoto(application).getHitokoto();
                Logx.debug("refreshCustom 当前显示的hitokoto:" + currentHitokoto);
                for (int i = 0; i < allHitokotos.length(); i++) {
                    JSONObject item = allHitokotos.getJSONObject(i);
                    if (!item.getString("hitokoto").equals(currentHitokoto)) {
                        remainingHitokotos.put(item);
                    }
                }
                int remainingCount = remainingHitokotos.length();
                Logx.debug("剩余的自定义hitokoto数量：" + remainingCount);
                if (remainingCount > 0) {
                    int randomIndex = new Random().nextInt(remainingCount);
                    Logx.debug("refreshCustom 刷新自定义hitokoto randomIndex:" + randomIndex);
                    JSONObject selectedItem = remainingHitokotos.getJSONObject(randomIndex);
                    if (selectedItem != null && !isHitokotoEmpty(selectedItem.toString())) {
                        updateWidget(appWidgetId, application, selectedItem.toString(), api.getApiName(), showSuccess ? application.getString(R.string.action_refresh_success) : "");
                        return;
                    }
                    throw new JSONException(application.getString(R.string.custom_refresh_exception));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(HitokotoApplication.getInstance(), HitokotoApplication.getInstance().getString(R.string.msg_custom_refresh_invalid), Toast.LENGTH_SHORT).show();
        } finally {
            if (onComplete != null) {
                onComplete.run();
            }
        }
    }

    private static String getSelectedSourceId() {
        Set<String> sources = HitokotoConfigManager.getInstance().getHitokotoSources();
        HashSet<String> validIds = new HashSet<>();
        for (ApiBean api : APIConfig.parseApiBeans(APIConfig.loadApiConfigArray(HitokotoApplication.getInstance()))) {
            validIds.add(api.getApiId());
        }
        validIds.add(APIConfig.LOCAL_API_ID);
        HashSet<String> normalizedSources = new HashSet<>();
        boolean hasInvalidSource = false;
        for (String source : sources) {
            try {
                String normalized = Integer.valueOf(source).intValue() + "";
                if (!normalized.equals(source) || (!validIds.isEmpty() && !validIds.contains(normalized))) {
                    hasInvalidSource = true;
                } else {
                    normalizedSources.add(normalized);
                }
            } catch (Exception unused) {
                hasInvalidSource = true;
            }
        }
        if (normalizedSources.isEmpty()) {
            normalizedSources.add("0");
            hasInvalidSource = true;
        }
        if (hasInvalidSource) {
            HitokotoConfigManager.getInstance().setHitokotoSources(normalizedSources);
        }
        return (String) RandomUtils.randomElement(normalizedSources, "0");
    }

    private static void requestHitokoto(final ApiBean api, final RefreshCallback callback) {
        if (isRefreshing) {
            if (callback != null) {
                callback.onError(HitokotoApplication.getInstance().getString(R.string.msg_refreshing));
            }
            return;
        }
        isRefreshing = true;
        String url = api.getApiAddress();
        final HitokotoApplication application = HitokotoApplication.getInstance();
        new VolleyRequest(application).get(application, url, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                Logx.debug("onSuccess");
                RefreshTool.isRefreshing = false;
                if (callback != null) {
                    callback.onSuccess(parseResponse(response, api));
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Logx.debug("onError:" + error.getMessage());
                RefreshTool.isRefreshing = false;
                if (callback != null) {
                    String message = error.getMessage();
                    callback.onError(message != null ? message : HitokotoApplication.getInstance().getString(R.string.msg_network_request_failed));
                }
            }
        });
    }

    private static String parseResponse(String response, ApiBean api) {
        if (response == null) {
            response = "";
        }
        if ("text".equals(api.getResultType())) {
            try {
                response = URLDecoder.decode(response.replaceAll("%(?![0-9a-fA-F]{2})", "%25"), "UTF-8").trim();
            } catch (UnsupportedEncodingException e) {
                response = response.trim();
            }
        } else {
            response = response.trim();
        }
        Logx.debug("dealWithResponse response:" + response);
        Logx.debug("dealWithResponse api.getResultType():" + api.getResultType());
        JSONObject result = new JSONObject();
        try {
            if ("text".equals(api.getResultType())) {
                if ("".equals(api.getHitokotoKey())) {
                    result.put("hitokoto", response);
                    result.put("source", "");
                } else {
                    String[] parts = response.split(Pattern.quote(api.getHitokotoKey()));
                    if (parts.length != 0) {
                        String hitokotoText = parts[0];
                        result.put("hitokoto", hitokotoText);
                        if (parts.length > 1) {
                            result.put("source", parts[1]);
                        } else {
                            result.put("source", "");
                        }
                    } else {
                        result.put("hitokoto", response);
                        result.put("source", "");
                    }
                }
            } else {
                JSONObject responseJson = new JSONObject(response);
                String hitokotoKey = api.getHitokotoKey();
                String[] keys = hitokotoKey.split("&&");
                StringBuilder hitokotoBuilder = new StringBuilder();
                Logx.debug("dealWithResponse-------keies.length:" + keys.length);
                if (keys.length > 1) {
                    for (int i = 0; i < keys.length; i++) {
                        Logx.debug("dealWithResponse-------hitokotoKey:" + keys[i]);
                        hitokotoBuilder.append(responseJson.optString(keys[i], ""));
                        if (i < keys.length - 1) {
                            hitokotoBuilder.append("\n");
                        }
                    }
                } else {
                    hitokotoBuilder.append(responseJson.optString(hitokotoKey, ""));
                }
                result.put("hitokoto", hitokotoBuilder.toString());
                if ("##NONE##".equals(api.getSourceKey())) {
                    result.put("source", "");
                } else {
                    result.put("source", responseJson.optString(api.getSourceKey(), ""));
                }
            }
        } catch (JSONException e3) {
            e3.printStackTrace();
            try {
                result.put("hitokoto", "");
                result.put("source", "");
            } catch (JSONException e4) {
                e4.printStackTrace();
            }
        }
        return result.toString();
    }

    public static HitokotoBean getCurrentHitokoto(Context context) {
        HitokotoBean hitokotoBean = new HitokotoBean();
        try {
            loadCachedHitokoto(context, hitokotoBean);
        } catch (JSONException e) {
            e.printStackTrace();
            Logx.debug("RefreshTool getCurrentHitokoto exception:" + e.getMessage());
        }
        return hitokotoBean;
    }

    public static void cacheHitokoto(String hitokotoJson) {
        Logx.debug("RefreshTool cachingHitokoto ：" + hitokotoJson);
        HitokotoApplication application = HitokotoApplication.getInstance();
        String previousHitokoto = SPUtils.getString(application, "currentHitokoto", "");
        if (!isHitokotoEmpty(previousHitokoto)) {
            SPUtils.putString(application, "hitokotoHistory1", previousHitokoto);
        }
        if (isHitokotoEmpty(hitokotoJson)) {
            return;
        }
        SPUtils.putString(application, "currentHitokoto", hitokotoJson);
    }

    public static boolean isHitokotoEmpty(String hitokotoJson) {
        try {
            if (!"null".equals(hitokotoJson) && !TextUtils.isEmpty(hitokotoJson)) {
                JSONObject json = new JSONObject(hitokotoJson);
                return json.isNull("hitokoto") || TextUtils.isEmpty(json.getString("hitokoto"));
            }
            Logx.debug("RefreshTool hitokotoIsEmpty,hitokoto:" + hitokotoJson);
            return true;
        } catch (JSONException e) {
            e.printStackTrace();
            return true;
        }
    }

    private static void loadCachedHitokoto(Context context, HitokotoBean hitokotoBean) throws JSONException {
        String cachedJson = SPUtils.getString(context, "currentHitokoto", "");
        Logx.debug("RefreshTool resumeCurrentHitokoto currentHitokotoJson:" + cachedJson);
        JSONObject json = new JSONObject(cachedJson);
        String hitokoto = json.getString("hitokoto");
        String source = json.getString("source");
        if (TextUtils.isEmpty(hitokoto)) {
            hitokoto = "";
        }
        hitokotoBean.setHitokoto(hitokoto);
        if (TextUtils.isEmpty(source)) {
            source = "";
        }
        hitokotoBean.setSource(source);
    }

    public static void updateAllWidgets(Context context, String hitokotoJson, String sourceName, String toastMessage) {
        int[] appWidgetIds = HitokotoWidgetProvider.getAllWidgetIds(context);
        for (int length = appWidgetIds.length - 1; length >= 0; length += -1) {
            Logx.debug("updateWidgetHitokoto  未指定小部件，刷新全部:,ids[" + length + "]=" + appWidgetIds[length]);
            updateWidget(appWidgetIds[length], context, hitokotoJson, sourceName, toastMessage);
        }
    }

    public static void updateWidget(int appWidgetId, Context context, String hitokotoJson, String sourceName, String toastMessage) {
        Intent intent = new Intent(context, (Class<?>) HitokotoWidgetProvider.class);
        intent.setAction("com.flyqie.hitokoto_widget.widget");
        intent.putExtra("hitokoto", hitokotoJson);
        intent.putExtra("appWidgetId", appWidgetId);
        context.sendBroadcast(intent);
        if (!TextUtils.isEmpty(toastMessage)) {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show();
        }
        try {
            JSONObject json = new JSONObject(hitokotoJson);
            String hitokoto = json.optString("hitokoto");
            String source = json.optString("source");
            if (TextUtils.isEmpty(hitokoto)) {
                return;
            }
            HistoryBean historyBean = new HistoryBean();
            historyBean.setTimestamp(System.currentTimeMillis());
            historyBean.setFrom(sourceName);
            historyBean.setHitokoto(hitokoto);
            historyBean.setSource(source);
            HistoryManager.addHistory(historyBean);
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(context, context.getString(R.string.msg_success_exception, e.getMessage()), Toast.LENGTH_SHORT).show();
        }
    }
}
