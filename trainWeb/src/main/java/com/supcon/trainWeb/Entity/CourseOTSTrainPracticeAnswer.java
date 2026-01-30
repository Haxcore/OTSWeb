package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.servlet.http.HttpServletRequest;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CourseServer;

/**
 *OTS培训任务答案类
 * */
@Entity
public class CourseOTSTrainPracticeAnswer extends CourseOTSTrainAnswer{

	public CourseOTSTrainPracticeAnswer(){
		
	}
	
	public JSONObject update(HttpServletRequest request, CourseServer courseServer) throws Exception {
		
		JSONObject workflowre=new JSONObject();	
		this.setProcess(100);
		return  workflowre;
	}	
	
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
	}
}
