package com.flyqie.hitokoto_widget.bean;

import android.content.Context;
import com.flyqie.hitokoto_widget.R;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONException;
import org.json.JSONObject;

public class HistoryBean {

    private String hitokoto;
    private String source;
    private String from;
    private long timestamp;

    public HistoryBean() {
    }

    public HistoryBean(JSONObject json) {
        setHitokoto(json.optString("hitokoto"));
        setSource(json.optString("source"));
        setFrom(json.optString("from"));
        setTimestamp(json.optLong("timestamp"));
    }

    public String getHitokoto() {
        return this.hitokoto;
    }

    public void setHitokoto(String hitokoto) {
        this.hitokoto = hitokoto;
    }

    public String getSource() {
        return this.source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getFrom() {
        return this.from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTimestampString() {
        return String.valueOf(this.timestamp);
    }

    public String getRelativeTime(Context context) {
        return getFormattedTime(context, false);
    }

    public String getFormattedTime(Context context, boolean showFullDate) {
        long elapsedMillis = System.currentTimeMillis() - this.timestamp;
        long millisInDay = elapsedMillis - ((elapsedMillis / 86400000) * 86400000);
        long hours = millisInDay / 3600000;
        long millisInHour = millisInDay - (3600000 * hours);
        long minutes = millisInHour / 60000;
        long seconds = (millisInHour - (60000 * minutes)) / 1000;
        if (hours > 3 || showFullDate) {
            return new SimpleDateFormat("MM/dd HH:mm:ss", Locale.getDefault()).format(new Date(this.timestamp));
        }
        if (hours > 0) {
            if (minutes > 0) {
                return context.getString(R.string.time_hours_minutes_ago, hours, minutes);
            }
            return context.getString(R.string.time_hours_ago, hours);
        }
        if (minutes <= 0) {
            if (seconds <= 0) {
                return context.getString(R.string.time_one_second_ago);
            }
            return context.getString(R.string.time_seconds_ago, seconds);
        }
        if (seconds > 0) {
            return context.getString(R.string.time_minutes_seconds_ago, minutes, seconds);
        }
        return context.getString(R.string.time_minutes_ago, minutes);
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public JSONObject toJsonObject() {
        try {
            return new JSONObject(toString());
        } catch (Exception unused) {
            try {
                JSONObject json = new JSONObject();
                json.put("hitokoto", getHitokoto());
                json.put("source", getSource());
                json.put("from", getFrom());
                json.put("timestamp", getTimestampString());
                return json;
            } catch (JSONException e) {
                e.printStackTrace();
                return null;
            }
        }
    }

    @Override
    public String toString() {
        return CommonUtils.buildJsonString(new String[]{"hitokoto", "source", "from", "timestamp"}, new String[]{getHitokoto(), getSource(), getFrom(), getTimestampString()});
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return this.hitokoto.equals(((HistoryBean) obj).getHitokoto());
    }

    @Override
    public int hashCode() {
        return this.hitokoto.hashCode();
    }
}
