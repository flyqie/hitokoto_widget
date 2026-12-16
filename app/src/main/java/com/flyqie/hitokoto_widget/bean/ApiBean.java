package com.flyqie.hitokoto_widget.bean;

import android.text.TextUtils;
import com.flyqie.hitokoto_widget.util.CommonUtils;
import java.util.regex.Pattern;

public class ApiBean {

    private String apiId;
    private String apiName;
    private String apiAddress;
    private String apiSpeed;
    private String resultType;
    private String apiHitokotoKey;
    private String apiSourceKey;
    private boolean testing;

    public ApiBean(String apiId, String apiName, String apiAddress, String apiHitokotoKey, String apiSourceKey) {
        this.apiHitokotoKey = "hitokoto";
        this.apiSourceKey = "source";
        this.testing = false;
        this.apiId = apiId;
        this.apiName = apiName;
        this.apiAddress = sanitizeAddress(apiAddress);
        this.apiHitokotoKey = apiHitokotoKey;
        this.apiSourceKey = apiSourceKey;
        this.resultType = "json";
    }

    public ApiBean(String apiId, String apiName, String apiAddress, String apiHitokotoKey, String apiSourceKey, String resultType) {
        this.apiHitokotoKey = "hitokoto";
        this.apiSourceKey = "source";
        this.testing = false;
        this.apiId = apiId;
        this.apiName = apiName;
        this.apiAddress = sanitizeAddress(apiAddress);
        this.apiHitokotoKey = apiHitokotoKey;
        this.apiSourceKey = apiSourceKey;
        this.resultType = resultType;
    }

    public String getApiId() {
        return this.apiId;
    }

    public String getApiName() {
        return this.apiName;
    }

    public String getApiAddress() {
        return this.apiAddress;
    }

    public boolean isTesting() {
        return this.testing;
    }

    public void setTesting(boolean testing) {
        this.testing = testing;
    }

    public String getSpeed() {
        return TextUtils.isEmpty(this.apiSpeed) ? "--" : this.apiSpeed;
    }

    public void setSpeed(String speed) {
        this.apiSpeed = speed;
    }

    public String getHitokotoKey() {
        return this.apiHitokotoKey;
    }

    public String getSourceKey() {
        return this.apiSourceKey;
    }

    private static String sanitizeAddress(String address) {
        return Pattern.compile("[『』]").matcher(address.replaceAll("【", "[").replaceAll("】", "]").replaceAll("！", "!")).replaceAll("").trim();
    }

    public String getResultType() {
        return this.resultType;
    }

    @Override
    public String toString() {
        return CommonUtils.buildJsonString(new String[]{"apiId", "apiName", "apiAddress", "apiHitokotoKey", "apiSourceKey", "resultType"}, new String[]{getApiId(), getApiName(), getApiAddress(), getHitokotoKey(), getSourceKey(), getResultType()});
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return this.apiAddress.equals(((ApiBean) obj).getApiAddress());
    }

    @Override
    public int hashCode() {
        return this.apiAddress.hashCode();
    }
}
