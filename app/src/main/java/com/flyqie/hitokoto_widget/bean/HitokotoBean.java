package com.flyqie.hitokoto_widget.bean;

import android.content.Context;
import android.widget.Toast;
import com.flyqie.hitokoto_widget.R;
import org.json.JSONException;
import org.json.JSONObject;

public class HitokotoBean {

    private String hitokoto;
    private String source;

    public HitokotoBean() {
        this.hitokoto = "";
        this.source = "";
    }

    public HitokotoBean(String json, Context context) {
        this.hitokoto = "";
        this.source = "";
        try {
            JSONObject jsonObject = new JSONObject(json);
            this.hitokoto = jsonObject.getString("hitokoto");
            this.source = jsonObject.getString("source");
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(context, context.getString(R.string.msg_data_format_error), Toast.LENGTH_SHORT).show();
        }
    }

    public HitokotoBean(String hitokoto, String source) {
        this.hitokoto = "";
        this.source = "";
        this.hitokoto = hitokoto;
        this.source = source;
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

    @Override
    public String toString() {
        return "{\"hitokoto\":\"" + this.hitokoto + "\", \"source\": \"" + this.source + "\"}";
    }
}
