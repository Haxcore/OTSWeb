package com.supcon.trainWeb.Entity;

import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.trainWeb.Server.CourseServer;

@Entity 
@Table
public class CouserVideoAnswer extends CourseTaskAnswerBase  {
	
	//记录学习的视频项id
	@Column
	private String videoItem;
	
	public String getVideoItem() {
		return videoItem;
	}

	public void setVideoItem(String videoItem) {
		this.videoItem = videoItem;
	}

	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		temp.put("itemId", this.getVideoItem());
		
	}
	@Override
	public JSONObject update(Map<String, String[]> request, CourseServer courseServer, Session session) throws Exception {
		JSONObject workflowre=new JSONObject();
		this.setVideoItem( CommonHelper.getParam(request,"itemId"));
		
		return workflowre;
	}

}
