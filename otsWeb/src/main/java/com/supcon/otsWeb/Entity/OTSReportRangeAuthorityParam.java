package com.supcon.otsWeb.Entity;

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
import javax.persistence.Table;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityParam;
 
 


@Entity 
 
public class OTSReportRangeAuthorityParam extends AuthorityParam {

	public OTSReportRangeAuthorityParam()
	{
		setProjectRangeItemList(new ArrayList<ProjectRangeItem>());
	}
	
	@Lob
	private String param;
	
	@Override
	public void parseJSONObject(JSONObject paramObject) {
		// TODO Auto-generated method stub

		 
		
		
		param  = (String) paramObject.get("data")  ;
		JSONArray oAry =	 JSONArray.parseArray(param );
		 
		 getProjectRangeItemList().clear();
		for(int i=0; i<oAry.size(); ++i)
		{
			JSONObject oTemp = oAry.getJSONObject(i);
			ProjectRangeItem oProjectRangeItem = new ProjectRangeItem();
			oProjectRangeItem.setServerid((String) oTemp.get("serverid"));
			oProjectRangeItem.setServerid((String) oTemp.get("server"));

			oProjectRangeItem.setProjectid((String) oTemp.get("projectid"));
			oProjectRangeItem.setProject((String) oTemp.get("project"));

			oProjectRangeItem.setSubPojectid((String) oTemp.get("subprojectid"));
			oProjectRangeItem.setSubPoject((String) oTemp.get("subproject"));

			getProjectRangeItemList().add(oProjectRangeItem);
			
		 
		} 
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

	public List<ProjectRangeItem> getProjectRangeItemList() {
		return ProjectRangeItemList;
	}

	public void setProjectRangeItemList(List<ProjectRangeItem> projectRangeItemList) {
		ProjectRangeItemList = projectRangeItemList;
	}

	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="OwnerParam_ID")
	@OrderColumn(name="ParamIndex")
	private List<ProjectRangeItem> ProjectRangeItemList;

	

}
