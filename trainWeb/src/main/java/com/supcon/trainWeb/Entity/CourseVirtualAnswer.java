package com.supcon.trainWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.servlet.http.HttpServletRequest;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CourseServer;

import net.bytebuddy.asm.Advice.This;


/**课程考试任务答案类，聚合考试答卷
 *
 */
@Entity
public class CourseVirtualAnswer extends CourseTaskAnswerBase{

	public CourseVirtualAnswer(){
		
		currentScore=0;
	}
	@Column
	private double currentScore;
	
	@Column
	private String attachmentPath;
	
	@Column
	private String attachmentName;
	
	public String getAttachmentName() {
		return attachmentName;
	}

	public void setAttachmentName(String attachmentName) {
		this.attachmentName = attachmentName;
	}

	public String getAttachmentPath() {
		return attachmentPath;
	}

	public void setAttachmentPath(String attachmentPath) {
		this.attachmentPath = attachmentPath;
	}

	public double getCurrentScore() {
		return currentScore;
	}

	public void setCurrentScore(double currentScore) {
		this.currentScore = currentScore;
	}

	public JSONObject update(HttpServletRequest request, CourseServer courseServer) throws Exception {
		
		request.getParameter("");
		return new JSONObject();
	}
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		temp.put("currentScore", this.getCurrentScore() );
		
	}
	

	
}
