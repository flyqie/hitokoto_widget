package com.flyqie.hitokoto_widget.manager;

import android.text.TextUtils;
import com.flyqie.hitokoto_widget.HitokotoApplication;
import com.flyqie.hitokoto_widget.bean.HistoryBean;
import com.flyqie.hitokoto_widget.util.MyCompatTool;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

public class HistoryManager {

    private static File getHistoryFile() {
        try {
            File dir = HitokotoApplication.getInstance().getExternalFilesDir(null);
            if (dir == null) {
                dir = HitokotoApplication.getInstance().getFilesDir();
            }
            File file = new File(dir, "historyRecord.json");
            File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists() && !parentFile.mkdirs()) {
                return null;
            }
            if (file.exists() || file.createNewFile()) {
                return file;
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static JSONArray loadHistory() {
        try {
            File historyFile = getHistoryFile();
            if (historyFile != null) {
                StringBuilder builder = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(historyFile), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        builder.append(line);
                    }
                }
                String content = builder.toString();
                if (content.startsWith("\uFEFF")) {
                    content = content.substring(1);
                }
                if (TextUtils.isEmpty(content)) {
                    return new JSONArray();
                }
                return new JSONArray(content);
            }
            return new JSONArray();
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    public static void addHistory(HistoryBean historyBean) {
        File historyFile;
        try {
            JSONObject beanJson = historyBean.toJsonObject();
            if (beanJson == null || (historyFile = getHistoryFile()) == null) {
                return;
            }
            JSONArray history = loadHistory();
            if (findHistoryIndex(historyBean, history) == -1) {
                int removeCount = history.length() - 100;
                if (removeCount >= 0) {
                    JSONArray tempHistory = history;
                    for (int i = 0; i <= removeCount; i++) {
                        tempHistory = MyCompatTool.removeAt(tempHistory, 0);
                    }
                    history = tempHistory;
                }
                history.put(beanJson);
                try (FileOutputStream outputStream = new FileOutputStream(historyFile)) {
                    outputStream.write(history.toString().getBytes(StandardCharsets.UTF_8));
                    outputStream.flush();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int findHistoryIndex(HistoryBean historyBean, JSONArray history) {
        JSONObject item;
        for (int i = 0; i < history.length() && (item = history.optJSONObject(i)) != null; i++) {
            String hitokoto = item.optString("hitokoto");
            String from = item.optString("from");
            if (!TextUtils.isEmpty(hitokoto) && hitokoto.equals(historyBean.getHitokoto()) && from.equals(historyBean.getFrom())) {
                return i;
            }
        }
        return -1;
    }

    public static boolean clearHistory() {
        File historyFile = getHistoryFile();
        return historyFile != null && historyFile.exists() && historyFile.delete();
    }
}
