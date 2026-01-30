package com.supcon.remoteLogin.entity;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Transient;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;
import com.supcon.remoteLogin.dao.RemoteNodeDao;
import com.supcon.remoteLogin.server.RemoteLoginServer;
 
 


@Entity 
public class CloudTrainAuthorityParam extends AuthorityParam {
	
	public CloudTrainAuthorityParam()
	{

	}
	@Lob
	private String param;
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		param = (String) paramObject.get("data");
	}
	@Override
	public JSONObject getJSONObject() {
		// TODO Auto-generated method stub
	
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("data", param);
		return jsonObject;
	}
	public String getParam() {
		return param;
	}
	public void setParam(String param) {
		this.param = param;
	}
}
