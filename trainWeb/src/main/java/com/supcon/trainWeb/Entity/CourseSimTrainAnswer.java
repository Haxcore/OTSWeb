package com.supcon.trainWeb.Entity;

import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.servlet.http.HttpServletRequest;


import com.alibaba.fastjson.JSONObject;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

import com.supcon.trainWeb.Server.CourseServer;

/**课程仿真实训任务答案类
 *
 */
@Entity
public class CourseSimTrainAnswer extends CourseTaskAnswerBase{

	public CourseSimTrainAnswer(){
		
	}
	@Column
	private double passmark;
	@Column
	private boolean isPass;
	@Column
	private double currentScore;
	@Column
	@Lob
	private String detailOperation;
	
	@Override
	public boolean isPass() {
		return isPass;
	}
	public void setPass(boolean isPass) {
		this.isPass = isPass;
	}
	public double getCurrentScore() {
		return currentScore;
	}
	public void setCurrentScore(double currentScore) {
		this.currentScore = currentScore;
	}
	public double getPassmark() {
		return passmark;
	}
	public void setPassmark(double passmark) {
		this.passmark = passmark;
	}
	@Column(nullable=true)
	private Integer type=0;//0为练习1为考试
	
	public int getType() {
		return type;
	}
	public void setType(int type) {
		this.type = type;
	}
	public String getDetailOperation() {
		return detailOperation;
	}
	public void setDetailOperation(String detailOperation) {
		this.detailOperation = detailOperation;
	}
	public JSONObject update(HttpServletRequest request, CourseServer courseServer) throws Exception {
		
		JSONObject workflowre=new JSONObject();
		
		this.setProcess(100);
		
		return  workflowre;
	}	
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		temp.put("currentScore", this.getCurrentScore() );
		temp.put("detailOperation",this.getDetailOperation());
	}
}
