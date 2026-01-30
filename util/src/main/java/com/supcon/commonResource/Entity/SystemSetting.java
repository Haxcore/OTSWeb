package com.supcon.commonResource.Entity;


import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.persistence.Version;


/*
 * 系统设置类
 * */
@Entity 
@Table(name="SystemSetting")
public class SystemSetting {
	 
	public SystemSetting()
	{
		id="OTSWebSystemSetting";
		this.setSystemName("SUPCON OTSWeb");
		this.setTrainType("Online");
		this.setWorkType("Chemical Industry");
		this.setScreenConfig("trainingOverview,usage,depHourSummaryStatistics,courseLearningReport,examinationScoreReport,learningRank,trainCommentReport,questionTagDistribution,talentDistribution");
	}
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	
	public String getId() {
		return id; 
	}

	public void setId(String id) {
		this.id = id;
	}
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		SystemSetting other = (SystemSetting) obj;
		return (id.equals(other.getId()));
	}
	
	@Column
	private String workType;
	@Column
	private String trainType;
	@Column
	private String systemName;
	
	//公司名称
	@Column(nullable = true)
	private String comanyName;
	
	//社会信用代码
	@Column(nullable = true)
	private String socyCode;
	
	//教师站缓存服务器IP
	@Column(nullable = true)
	private String trainServerIP;

	@Column(nullable = true)
	private String isuseInterDog;

	@Column(nullable = true)
	private String internetDogIP;

	@Column(nullable = true)
	private	String imgServerPath1;//保存在服务器的相对路径
	
	@Column(nullable = true)
	private	String imgServerPath2;//保存在服务器的相对路径
	
	@Column(nullable = true)
	private	String imgServerPath3;//保存在服务器的相对路径
	
	@Column(nullable = true)
	private Boolean initial;
	
	@Column(nullable = true)
	private Boolean questionTitleInit;
	
     //更新学习项目中环节的索引
	@Column(nullable = true)
	private Boolean updateSGRInit;

	//更新学习项目中环节任务的索引
	@Column(nullable = true)
	private Boolean updateSGRTaskInit;
	
	//学员端与管理端分离更新菜单缓存
	@Column(nullable = true)
	private Boolean updateMenuInit;

	// 大屏数据配置
	@Column
	private String screenConfig;

	// Elasticsearch数据同步
	@Column
	private Boolean elasticsearchInit;	
	
	//学员端首页配置
	@Column(name="studentHomePageJsonEx")
	@Lob
	private String studentHomePageJson;
	
	//管理员端首页配置
	@Column(name="systemHomePageJsonEx")
	@Lob
	private String systemHomePageJson;
	
    //更新竞赛中考试的类型
	@Column(nullable = true)
	private Boolean updaExamInComp;
	
	//更新考试报表中的培训来源字符串
	@Column(nullable = true)
	private Boolean updateTrainHistorySource;
	
    //更新考试报表中的培训来源字符串
	@Column(nullable = true)
	private Boolean updateExamReportSource;

	//更新考试报表中的培训
	@Column(nullable = true)
	private Boolean updateAnswerQuestion;

	// 更新旧权限组
	@Column(nullable = true)
	private Boolean updateAuthorityGroup;
	
	public String getWorkType() {
		return workType;
	}

	public void setWorkType(String workType) {
		this.workType = workType;
	}

	public String getTrainType() {
		return trainType;
	}

	public void setTrainType(String trainType) {
		this.trainType = trainType;
	}

	public String getSystemName() {
		return systemName;
	}

	public void setSystemName(String systemName) {
		this.systemName = systemName;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public String getComanyName() {
		return comanyName;
	}

	public void setComanyName(String comanyName) {
		this.comanyName = comanyName;
	}

	public String getSocyCode() {
		return socyCode;
	}

	public void setSocyCode(String socyCode) {
		this.socyCode = socyCode;
	}

	public String getTrainServerIP() {
		return trainServerIP;
	}

	public void setTrainServerIP(String trainServerIP) {
		this.trainServerIP = trainServerIP;
	}

	public String getIsuseInterDog() {
		return isuseInterDog;
	}
	public void setIsuseInterDog(String isuseInterDog) {
		this.isuseInterDog = isuseInterDog;
	}

	public String getInternetDogIP() {
		return internetDogIP;
	}
	public void setInternetDogIP(String internetDogIP) {
		this.internetDogIP = internetDogIP;
	}

	public String getImgServerPath1() {
		return imgServerPath1;
	}

	public void setImgServerPath1(String imgServerPath1) {
		this.imgServerPath1 = imgServerPath1;
	}

	public String getImgServerPath2() {
		return imgServerPath2;
	}

	public void setImgServerPath2(String imgServerPath2) {
		this.imgServerPath2 = imgServerPath2;
	}

	public String getImgServerPath3() {
		return imgServerPath3;
	}

	public void setImgServerPath3(String imgServerPath3) {
		this.imgServerPath3 = imgServerPath3;
	}

	public Boolean getInitial() {
		return initial == null ? false : initial;
	}

	public void setInitial(Boolean initial) {
		this.initial = initial;
	}

	public Boolean getQuestionTitleInit() {
		return questionTitleInit;
	}

	public void setQuestionTitleInit(Boolean questionTitleInit) {
		this.questionTitleInit = questionTitleInit;
	}

	public Boolean getUpdateSGRInit() {
		return updateSGRInit;
	}

	public void setUpdateSGRInit(Boolean updateSGRInit) {
		this.updateSGRInit = updateSGRInit;
	}

	public Boolean getUpdateSGRTaskInit() {
		return updateSGRTaskInit;
	}

	public void setUpdateSGRTaskInit(Boolean updateSGRTaskInit) {
		this.updateSGRTaskInit = updateSGRTaskInit;
	}

	public String getScreenConfig() {
		return screenConfig;
	}

	public void setScreenConfig(String screenConfig) {
		this.screenConfig = screenConfig;
	}

	public Boolean getElasticsearchInit() {
		return elasticsearchInit;
	}

	public void setElasticsearchInit(Boolean elasticsearchInit) {
		this.elasticsearchInit = elasticsearchInit;
	}

	public String getStudentHomePageJson() {
		if (StringUtils.isNotBlank(studentHomePageJson)) {
			return studentHomePageJson;
		} else {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("courseUpcoming", true);
			jsonObject.put("questionaire", false);
			jsonObject.put("studyGroupEnter", false);
			jsonObject.put("trainClass", true);
			jsonObject.put("certificate", false);
			jsonObject.put("examnaition", true);
			jsonObject.put("questionnaireUpcoming", false);
			jsonObject.put("myquestionaire", false);
			jsonObject.put("myexam", true);
			jsonObject.put("publicExam", false);
			jsonObject.put("skill", false);
			jsonObject.put("medal", false);
			jsonObject.put("course", true);
			jsonObject.put("techTalentPlanUpcoming", false);
			jsonObject.put("trainClassUpcoming", true);
			jsonObject.put("examinationUpcoming", true);
			jsonObject.put("studygroup", false);
			jsonObject.put("publicCourse", false);
			jsonObject.put("mycompetition", false);
			jsonObject.put("skillEnter", false);
			jsonObject.put("myclass", true);
			jsonObject.put("cloudtrain", false);
			jsonObject.put("mypractice", true);
			jsonObject.put("mycourse", true);
			jsonObject.put("studyGroupUpcoming", false);
			return jsonObject.toJSONString();
		}
	}

	public void setStudentHomePageJson(String studentHomePageJson) {
		this.studentHomePageJson = studentHomePageJson;
	}

	public String getSystemHomePageJson() {
		return systemHomePageJson;
	}

	public void setSystemHomePageJson(String systemHomePageJson) {
		this.systemHomePageJson = systemHomePageJson;
	}

	public Boolean getUpdaExamInComp() {
		return updaExamInComp;
	}

	public void setUpdaExamInComp(Boolean updaExamInComp) {
		this.updaExamInComp = updaExamInComp;
	}

	public Boolean getUpdateMenuInit() {
		return updateMenuInit;
	}

	public void setUpdateMenuInit(Boolean updateMenuInit) {
		this.updateMenuInit = updateMenuInit;
	}
	

	public Boolean getUpdateTrainHistorySource() {
		return updateTrainHistorySource;
	}

	public void setUpdateTrainHistorySource(Boolean updateTrainHistorySource) {
		this.updateTrainHistorySource = updateTrainHistorySource;
	}

	public Boolean getUpdateExamReportSource() {
		return updateExamReportSource;
	}

	public void setUpdateExamReportSource(Boolean updateExamReportSource) {
		this.updateExamReportSource = updateExamReportSource;
	}

	public Boolean getUpdateAnswerQuestion() {
		return updateAnswerQuestion;
	}

	public void setUpdateAnswerQuestion(Boolean updateAnswerQuestion) {
		this.updateAnswerQuestion = updateAnswerQuestion;
	}

	public Boolean getUpdateAuthorityGroup() {
		return updateAuthorityGroup != null ? updateAuthorityGroup : false;
	}

	public void setUpdateAuthorityGroup(Boolean updateAuthorityGroup) {
		this.updateAuthorityGroup = updateAuthorityGroup;
	}
}
