package com.supcon.commonResource.Entity;

import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import org.hibernate.Session;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class GlobleCodeMsg {

	private static int maxCode=0;//最大题目编号
	private static int maxApplyTableCount=0;
	private static int maxTeacherCount=0;//讲师数量
	private static int maxTrainPlanCount=0;//培训计划数量


	private RedisStringUtil redisStringUtil;
	
	private static ReentrantLock lock=new ReentrantLock();//保护cacheMap的锁
	private static GlobleCodeMsg cm = new GlobleCodeMsg();//懒汉模式
	
	public static GlobleCodeMsg getInstance(){
		return cm;
	}
	public   int getMaxApplyTableCount(BaseDaoNoGenerics dao, Session session) {
		
		 return  (int)(
				 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxApplyTableCount))));
		 
	}

	 
	public void initMaxTeacherCount()
	{
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTeacherCount),
					(dao)->{
										
						int nTeacherCount =  Integer.valueOf(	dao.findCountByHQL("select count(*) from Lecturer").toString());
						
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(nTeacherCount));
 						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from Lecturer as L where L.workCode=\'"+   CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TeacherCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
						{
							nTeacherCount++;
							map.put("no",String.valueOf(nTeacherCount));
						}	
				return String.valueOf( nTeacherCount);
			}) ;
	}
	public  void initMaxApplyTableCount( ){
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxApplyTableCount),
					(dao)->{
				
						int nCountTable =  Integer.valueOf(	dao.findCountByHQL("select count(*) from TableBasic").toString());
						
				return String.valueOf( nCountTable);
			}) ;
		
	}
	//初始化maxCode
	public  void initMaxCode( ){
		 
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionCode),
					(dao)->{
				
					//	int t =dao.getMaxColumnCode(dao.getSession(), "select code from Question") +1;//最大编号自加1 //自定义编码后，获取自大编码方法有问题
						int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from Question",null).toString() )+1;//最大编号自加1	
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(t));
						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from Question as Q where Q.code=\'"+     CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.QuestionCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
						{
							t++;
							map.put("no",String.valueOf(t));
							
						} 
				return String.valueOf( t);
			}) ;
		
	}
	//初始化maxCode
	
	public  void initMaxExaminationCode( ){
		 
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.ExaminationCode),
					(dao)->{
				
						int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from Examination",null).toString() )+1;//最大编号自加1	
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(t));
  						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from Examination as Q where Q.code=\'"+    CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.ExaminationCode,map,dao,dao.getSession())+"\'"  ,null).toString()) > 0)
						{
							t++;
							map.put("no",String.valueOf(t));
						} 
				return String.valueOf( t);
			}) ;
		
	}
	
	public  void initMaxQuestionnaireCode( ){
		 
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionnaireCode),
					(dao)->{
				
						int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from Questionnaire",null).toString() )+1;//最大编号自加1	
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(t));
  						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from Questionnaire as Q where Q.code=\'"+    CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.QuestionnaireCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
						{
							t++;
							map.put("no",String.valueOf(t));
						} 
				return String.valueOf( t);
			}) ;
		
	}
	public  void initMaxTrainClassCode( ){
		 
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.TrainClassCode),
					(dao)->{
				
						int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from TrainClass",null).toString() )+1;//最大编号自加1		
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(t));
  						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from TrainClass as Q where Q.code=\'"+    CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TrainClassCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
						{
							t++;
							map.put("no",String.valueOf(t));
						} 
				return String.valueOf( t);
			}) ;
		
	}
	
		public  void initMaxCourseCode( ){
			 
			 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.CourseCode),
						(dao)->{
					
							int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from Course",null).toString() )+1;//最大编号自加1
							Map<String,String> map=new HashMap<String,String> ();
	  						map.put("no",String.valueOf(t));
							while( Integer.valueOf(dao.findCountByHQL("select count(*) from Course as Q where Q.code=\'"+  CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.CourseCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
							{
								t++;
								map.put("no",String.valueOf(t));
							} 
					return String.valueOf( t);
				}) ;
			
		}
		public   String getMaxCourseStr(BaseDaoNoGenerics dao, Session session){
			
			/*
			 *  return "C"+String.valueOf(
					 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.CourseCode))));
			 * */
			 
			Map<String,String> map=new HashMap<String,String> ();
			map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.CourseCode))));
			return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.CourseCode,map,dao,session);
				
			
			 
		}
		public   String getMaxExaminationStr(BaseDaoNoGenerics dao, Session session){
			 
			
			 /*return "E"+String.valueOf(
					 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.ExaminationCode))));*/
			Map<String,String> map=new HashMap<String,String> ();
			map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.ExaminationCode))));
			return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.ExaminationCode,map,dao,session);
			 
		}
		public   String getMaxQuestionnaireStr(BaseDaoNoGenerics dao, Session session){
			 
			
			 /*return "Q"+String.valueOf(
					 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionnaireCode))));*/
			Map<String,String> map=new HashMap<String,String> ();
			map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionnaireCode))));
			return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.QuestionnaireCode,map,dao,session);
			 
		}
		public   String getMaxTrainClassStr(BaseDaoNoGenerics dao, Session session){
			 
			
			/* return "T"+String.valueOf(
					 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.TrainClassCode))));*/
			Map<String,String> map=new HashMap<String,String> ();
			map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.TrainClassCode))));
			return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TrainClassCode,map,dao,session);
			 
		}
   //获取maxCode，maxCode自加1
	public   String getMaxCodeStr(BaseDaoNoGenerics dao, Session session){
		 
		
		/* return "Q"+String.valueOf(
				 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionCode))));*/
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.QuestionCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.QuestionCode,map,dao,session);
		
		
		
 
	}
	
 

	//获取maxTeacherCount，maxTeacherCount自加1
	public   String getMaxTeacherCount(BaseDaoNoGenerics dao, Session session){
		
		/* return   "T"+String.valueOf(
				 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTeacherCount))));*/
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTeacherCount))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TeacherCode,map,dao,session);
		 
		 
	 

	}

	//获取maxTrainPlanCount，maxTrainPlanCount自加1
	public   String getMaxTrainPlanCount(BaseDaoNoGenerics dao, Session session){
		/* return   "P"+String.valueOf(
				 (this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTrainPlanCount))));*/
		 
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTrainPlanCount))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TrainPlanCode,map,dao,session);
		 
		 
 
	}

	//初始化maxTrainPlanCount
	public   void initMaxTrainPlanCount( ){
		 
		
		 this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MaxTrainPlanCount),
					(dao)->{
				
						int nTrainPlanCount =  Integer.valueOf( dao.findCountByHQL("select count(*) from TrainPlan as T where T.class= TrainPlan ").toString());
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(nTrainPlanCount));
  						
						while( Integer.valueOf(dao.findCountByHQL("select count(*) from TrainPlan as T where T.class= TrainPlan and T.code=\'"+   CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.TrainPlanCode,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
						{
							nTrainPlanCount++;
							map.put("no",String.valueOf(nTrainPlanCount));
						}
				return String.valueOf( nTrainPlanCount);
			}) ;
		 
		 
	}
	
	public  void initMaxPaperCode( ){

		this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.PaperCode),
				(dao)->{

					int t =Integer.valueOf( dao.findCountByHQL(  "select count(*) from ExaminationPaper",null).toString() )+1;//最大编号自加1
					Map<String,String> map=new HashMap<String,String> ();
					map.put("no",String.valueOf(t));
					while( Integer.valueOf(dao.findCountByHQL("select count(*) from ExaminationPaper as Q where Q.code=\'"+  CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.Examination_paper_Code,map,dao,dao.getSession()) +"\'"  ,null).toString()) > 0)
					{
						t++;
						map.put("no",String.valueOf(t));
					} 
					return String.valueOf( t);
				}) ;

	}
	public   String getMaxPaperCodeStr(BaseDaoNoGenerics dao, Session session){
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.PaperCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.Examination_paper_Code,map,dao,session);
	}
	
	public   String getMaxPanoTrainStr(BaseDaoNoGenerics dao, Session session){
		 
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.PanoTrainCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.Pano_train_Code,map,dao,session);
		 
	}
	
	public String getMaxStudyGroupStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.StudyGroupCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.StudyGroupCode, map, dao, session);
	}
	
	//人才培训计划编号
	public String getMaxTalentPlanStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.TalentPlanCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.Talent_Plan_Code, map, dao, session);
	}
	
	// 技能证书编号
	public String getMaxSkillTrainingCertStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.SkillTrainCertCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.Skill_Training_Cert_Code, map, dao, session);
	}

	// 积分编码
	public String getMaxCreditPointStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.CreditPointCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.CreditPointCode, map, dao, session);
	}

	// 积分商品编号
	public String getMaxCreditGoodsStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<String, String>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.CreditGoodsCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.CreditGoodsCode, map, dao, session);
	}
	
	// 竞赛编码
	public String getMaxCompetitionStr(BaseDaoNoGenerics dao, Session session) {
		Map<String, String> map = new HashMap<>();
		map.put("no", String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, RedisKeyFactory.CompetitionCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.CompetitionCode, map, dao, session);
	}

	//pk房间号
	public   String getMaxMatchQuesRoomStr(BaseDaoNoGenerics dao, Session session){
		Map<String,String> map=new HashMap<String,String> ();
		map.put("no",String.valueOf(this.redisStringUtil.incrementAndGet(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,RedisKeyFactory.MatchRoomCode))));
		return CommonHelper.getCodeFormat(this.redisStringUtil, SystemCodeType_Enum.MatchRoomCode,map,dao,session);
	}
	
	
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

}
