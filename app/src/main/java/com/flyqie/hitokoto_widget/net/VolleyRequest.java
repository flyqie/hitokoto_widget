package com.flyqie.hitokoto_widget.net;

import android.content.Context;
import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.StringRequest;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class VolleyRequest {

    private Object tag = "VolleyRequest";
    private SingletonRequestQueue requestQueue;

    public VolleyRequest(Context context) {
        this.requestQueue = SingletonRequestQueue.getInstance(context);
    }

    public void get(final Context context, String url, Response.Listener<String> listener, Response.ErrorListener errorListener) {
        StringRequest request = new StringRequest(Request.Method.GET, url, listener, errorListener) {
            @Override
            protected Response<String> parseNetworkResponse(NetworkResponse response) {
                String decoded;
                try {
                    String charset = HttpHeaderParser.parseCharset(response.headers, "utf-8");
                    decoded = new String(response.data, charset);
                } catch (UnsupportedEncodingException e) {
                    decoded = new String(response.data, StandardCharsets.UTF_8);
                }
                return Response.success(decoded, HttpHeaderParser.parseCacheHeaders(response));
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = super.getHeaders();
                if (headers == null || headers.equals(Collections.emptyMap())) {
                    headers = new HashMap<>();
                }
                if (context != null) {
                    headers.put("User-Agent", "com.flyqie.hitokoto_widget/" + CommonUtils.getAppVersion(context, 2) + " " + System.getProperty("http.agent"));
                }
                return headers;
            }
        };
        request.setRetryPolicy((RetryPolicy) new DefaultRetryPolicy(5000, 0, 1.0f));
        request.setTag(this.tag);
        if (this.requestQueue != null) {
            this.requestQueue.add(request);
        }
    }
}
