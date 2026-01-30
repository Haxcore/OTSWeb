package com.supcon.commonResource.util;

import com.supcon.commonResource.GlobalInfo;
 
 
 

public class RedisKeyFactory {

	public static String ORGANIZE = "ORGANIZE";
	public static String OTSServer = "OTSServer";
	public static String AUTHORITY = "AUTHORITY";
	public static String TRAINWEB = "TRAINWEB";
	public static String CommonHelper = "CommonHelper";
	public static String CommonResource = "CommonResource";
	
	public static String QuestionCode = "QuestionCode";//题目编码
	public static String MaxApplyTableCount = "MaxApplyTableCount";//当前最大表单数里
	public static String MaxTeacherCount="MaxTeacherCount";//最大教师数
	public static String MaxTrainPlanCount="MaxTrainPlanCount";//最大计划数
	public static String CourseCode = "CourseCode";//课程编码
	
	public static String ExaminationCode = "ExaminationCode";//考试编码
	public static String QuestionnaireCode = "QuestionnaireCode";//问卷编码
	public static String TrainClassCode = "TrainClassCode";//班级编码
	public static String PaperCode = "PaperCode";//试卷编码
	public static String PanoTrainCode = "PanoTrainCode";//360全景培训编码
	public static String StudyGroupCode = "StudyGroupCode";    // 学习项目编码
	public static String TalentPlanCode = "TalentPlanCode";    //人才培训计划编码
	public static String SkillTrainCertCode = "SkillTrainCertCode";    //技能证书编码
	public static String talentPoolCode = "talentPoolCode";    //人才库编码
	public static String CreditPointCode = "CreditPointCode";    // 积分编码
	public static String CreditGoodsCode = "CreditGoodsCode";    // 积分商品编码
	public static String MatchRoomCode = "MatchRoomCode";//PK房间编码
	public static String CompetitionCode = "CompetitionCode";    // 竞赛编码
	
	//public static String RepositoryQuestionKey = "QuestionRepositoryQuestion";
	
	//关联键
	// 说明：  考试  试卷  变化;
	// RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId());
	
	 static public String createKey(String model, String className, String param)
	 {
		 return GlobalInfo.getAppID() +"_"+ model +"_" + className +"_" + param;
	 }
	 static public String createKey(String model, String className )
	 {
		 return GlobalInfo.getAppID() +"_"+ model +"_" + className  ;
	 }
}
