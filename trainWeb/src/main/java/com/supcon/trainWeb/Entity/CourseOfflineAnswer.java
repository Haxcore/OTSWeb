package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.servlet.http.HttpServletRequest;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Server.CourseServer;
import org.apache.commons.lang3.StringUtils;


/**课程考试任务答案类，聚合考试答卷
 *
 */
@Entity
public class CourseOfflineAnswer extends CourseTaskAnswerBase{

	public CourseOfflineAnswer(){
		
		currentScore=0;
		setAttachmentPathSet(new HashSet<CourseOfflineAnswerAttach>());
	}
	@Column
	private double currentScore;
	
	@Column
	private String attachmentPath;
	
	@Column
	private String attachmentName;
	
	@Column
	private String offlineScore;//记录线下线下任务的成绩，计分成绩为double，等级成绩A、B、C、D，合格制0（合格）、1（不合格）
	
	@Column(nullable=true)
	private Double learningTime;//学习时长
	
	//线下任务附件集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="offlineid")
	@OrderColumn(name="offlineindex")  
	private Set<CourseOfflineAnswerAttach> attachmentPathSet;
	
	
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


	public Set<CourseOfflineAnswerAttach> getAttachmentPathSet() {
		return attachmentPathSet;
	}

	public void setAttachmentPathSet(Set<CourseOfflineAnswerAttach> attachmentPathSet) {
		this.attachmentPathSet = attachmentPathSet;
	}

	public double getCurrentScore() {
		return currentScore;
	}

	public void setCurrentScore(double currentScore) {
		this.currentScore = currentScore;
	}
	
	public Double getLearningTime() {
		return learningTime;
	}

	public void setLearningTime(Double learningTime) {
		this.learningTime = learningTime;
	}
	@Override
	public int getUseTime() {
		
		return learningTime!=null?(int)(learningTime*60):0;
	}
	
	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		temp.put("currentScore", this.getOfflineScore());
		temp.put("isPass", this.isPass());
		temp.put("learningTime", this.getLearningTime());
		
	}
 
	 

	public String getOfflineScore() {

		CourseTaskOffline parent=((CourseTaskOffline)(this.getCourseTask()));
		String score="";
		if(parent != null){
			
			if(parent.getRateMethodType() != null){

				switch(parent.getRateMethodType()){
				case 0:{//计分制
					try {
						score=Double.parseDouble(this.offlineScore)+"";
					} catch (Exception e) {
						score="0";
					}
					break;
				}
				case 1:{//等级制ABCD
					score=this.offlineScore;
					break;
				}
				case 2:{//合格制
					if(this.offlineScore!= null){
						if(this.offlineScore.equals("0")){//合格
							score=LangHelper.getMessage("auto_1773");
						}else{//不合格
							score=LangHelper.getMessage("auto_1774");
						}
					}
					break;
				}

				}
			}else{//为了兼容历史数据
				score=String.valueOf(this.currentScore);
			}
		}	
		return score;
	}
	

	public void setOfflineScore(String offlineScore) {
		this.offlineScore = offlineScore;
	}
	public String getRecord() {
		
		CourseTaskOffline parent=((CourseTaskOffline)(this.getCourseTask()));
		String score="";
		if(parent != null){
			if(parent.getRateMethodType() != null){
				score=this.offlineScore;
				switch(parent.getRateMethodType()){
					case 0:{//计分制
						score=this.offlineScore;
						break;
					}
					case 1:{//等级制ABCD
						score=this.offlineScore;
						break;
					}
					case 2:{//合格制
						if(this.offlineScore != null){
							if(this.offlineScore.equals("0")){//合格
								score="YES";
							}else{//不合格
								score="NO";
							}
						}
						break;
					}
				}
			}else{//为了兼容历史数据
				score=String.valueOf(this.currentScore);
			}
		}
		return score;
	}

	public JSONObject update(HttpServletRequest request, CourseServer courseServer) throws Exception {
		
		request.getParameter("");
		return new JSONObject();
	}
	@Override
	public boolean isPass() {
		
		CourseTaskOffline parent=((CourseTaskOffline)(this.getCourseTask()));

		boolean bpass=true;
		if(parent.getRateMethodType() !=null){
		switch (parent.getRateMethodType()) {
		case 0://计分制

			bpass = StringUtils.isNotBlank(this.offlineScore) && StringUtils.isNotBlank(StringUtils.getDigits(this.offlineScore)) ? Double.parseDouble(this.offlineScore)*100/parent.getAllScore()>=((CourseTaskOffline)(this.getCourseTask())).getPassRate() : false;
			break;
		case 1://等级制，目前认为合格
			break;
		case 2://合格制，根据是否合格来判断
			bpass=this.offlineScore !=null && this.offlineScore.equals("0") ? true : false;
			break;
		}
		}else{//为了兼容历史数据
			bpass=this.currentScore*100/parent.getAllScore()>=((CourseTaskOffline)(this.getCourseTask())).getPassRate() ;
 		}
		
		return bpass;	
		
	}
	//获取分数
	@Override
	public String getTaskScore() {
		
		return this.getOfflineScore();
	}
	//考核分数换算
	public Double getMemberTaskScore() {
		
		CourseTaskOffline parent=((CourseTaskOffline)(this.getCourseTask()));
		
		Map<String,Integer> config=this.getConfig();

		Double score=0d;
		boolean bpass=true;
		if(parent.getRateMethodType() !=null){
		switch (parent.getRateMethodType()) {
		case 0://计分制
			if(this.offlineScore != null &&  !this.offlineScore.isEmpty()) {
				bpass=Double.parseDouble(this.offlineScore)*100/parent.getAllScore()>=((CourseTaskOffline)(this.getCourseTask())).getPassRate();
				score=Double.parseDouble(this.offlineScore);
			}else {
				bpass=false;
			}		
			break;
		case 1://等级制，目前认为合格
			if(this.offlineScore!=null) {
				score=config.get(this.getOfflineScore().toLowerCase())+0d;
			}
			break;
		case 2://合格制，根据是否合格来判断
			if(this.offlineScore!=null&&this.offlineScore.equals("0")) {
				bpass=true;
				score=config.get("pass")+0d;
			}else {
				bpass=false;
				score=config.get("unPass")+0d;
			}
			bpass=this.offlineScore !=null && this.offlineScore.equals("0") ? true : false;
			break;
		}
		}else{//为了兼容历史数据
			bpass=this.currentScore*100/parent.getAllScore()>=((CourseTaskOffline)(this.getCourseTask())).getPassRate() ;
			score=this.currentScore;
 		}
		if(!bpass) {
			return 0d;
		}
		return score;	
	}

	private Map<String, Integer> getConfig() {
		
		Map<String, Integer> config=GlobalInfo.getOfflineConfiguration();
		
		if(config==null) {
			//若配置为空则为默认值
			config=new HashMap<String, Integer>();
			config.put("pass", 100);
			config.put("unPass", 100);
			config.put("a", 100);
			config.put("b", 80);
			config.put("c", 60);
			config.put("d", 40);
		}
		return config;
	}

 
}
