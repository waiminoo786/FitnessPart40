package com.brightcove.player.network;

import org.json.JSONObject;

/* loaded from: classes2.dex */
public class HttpResponse {
    private String responseBody;
    private JSONObject responseBodyJSON;
    private int responseCode;

    public int getResponseCode() {
        return this.responseCode;
    }

    public void setResponseCode(int i) {
        this.responseCode = i;
    }

    public String getResponseBody() {
        return this.responseBody;
    }

    public void setResponseBody(String str) {
        this.responseBody = str;
    }

    public JSONObject getResponseBodyJSON() {
        return this.responseBodyJSON;
    }

    public void setResponseBodyJSON(JSONObject jSONObject) {
        this.responseBodyJSON = jSONObject;
    }

    public String toString() {
        return "{ code: " + this.responseCode + " } { body: " + this.responseBody + " } ";
    }
}
