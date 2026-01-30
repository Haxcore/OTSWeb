package com.supcon.trainPano.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;

import javax.persistence.Entity;
import javax.persistence.Lob;

@Entity
public class OperationNavAuthorityParam extends AuthorityParam {

    public OperationNavAuthorityParam() {
        // TODO
    }

    @Lob
    private String param;

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }

    @Override
    public void parseJSONObject(JSONObject jsonObject) {
        param = (String) jsonObject.get("data");
    }

    @Override
    public JSONObject getJSONObject() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", param);

        return jsonObject;
    }
}
