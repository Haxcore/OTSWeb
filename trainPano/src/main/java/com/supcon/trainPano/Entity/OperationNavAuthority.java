package com.supcon.trainPano.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.AuthorityParam;

import javax.persistence.Entity;
import javax.persistence.Table;

@Entity
@Table
public class OperationNavAuthority extends AuthorityItem {

    @Override
    public AuthorityItem CloneItemObject() {
        return new OperationNavAuthority();
    }

    @Override
    public JSONArray getDataRangeList() {
        JSONArray jsonArray = new JSONArray();

        JSONObject item = new JSONObject();
        item.put("value", "0");
        item.put("name", "x_0004");
        jsonArray.add(item);

        item = new JSONObject();
        item.put("value", "5");
        item.put("name", "z_0897");
        item.put("url", "/mainFrame/organizeWeb/userControl/tutorialRange.jsp");
        jsonArray.add(item);

        return jsonArray;
    }

    @Override
    public AuthorityParam AuthorityParamCloneParam(JSONObject jsonObject) {
        OperationNavAuthorityParam param = new OperationNavAuthorityParam();
        if (jsonObject != null) {
            param.parseJSONObject(jsonObject);
        }

        return param;
    }

}
