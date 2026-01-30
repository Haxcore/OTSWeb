package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.RoleGroup;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.CourseOTSTrainMemberCfg;
import com.supcon.trainWeb.Entity.CourseTaskAnswerBase;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.CourseTaskOTSTrain;
import com.supcon.trainWeb.Entity.CourseTaskPanoAnswer;
import com.supcon.trainWeb.Entity.ExamEmployeeRunState;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationMember;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.ExaminationPaperSettingNode;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.SnapExamination;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.ExaminationState_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainMemberType_Enum;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.ExaminationServer;
import com.supcon.trainWeb.Server.QuestionServer;
import com.supcon.trainWeb.Server.TrainWebServer;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import javax.servlet.http.HttpServletRequestWrapper;
import javax.transaction.Synchronization;

@Component
public class ExaminationMessageReceiver {
	 private final Logger logger = LoggerFactory.getLogger(ExaminationMessageReceiver.class);//当前无效不知为啥

		@Autowired
		public CourseServer courseServer;
		
		@Autowired
		private RedisStringUtil redisStringUtil;
		
		@Autowired
		private ExaminationServer examinationServer;
		
		@Autowired
		private QuestionServer questionServer;
		
		@Autowired
		private RestTemplate restTemplate;
		
		@Autowired
		private BaseDaoNoGenericsImp dao;
		public static String subExaminationTopic = "subExamination";
		public static String subCourseTaskTopic = "subCourseTaskTopic";
		public static String subUpdateCourseTaskTime = "subUpdateCourseTaskTime";
		public static String subAICreateExam = "subAICreateExam";
		public static String subOTSCreateExam = "subOTSCreateExam";
		
		private static final int MAX_ATTEMPTS = 120;    // 最大尝试次数
		private static final int WAIT_TIME = 5;    // 请求时间间隔

	/**
	 * 课程任务消费者
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="subCourseTaskTopic"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subCourseTaskTopic", durable = "true", autoDelete = "false",
			type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void processCourseTask(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		String taskId = (String)paramMap.getPayload().get("taskid");
		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");
		JSONObject param = JSONObject.parseObject(this.redisStringUtil.get(CommonHelper.getParam(data, "token")));
		GlobalInfo.updateThreadLocal(param);
		
		try (Session session = getDao().openSession()) {

			Transaction transaction = session.beginTransaction();
			
			String courseId=CommonHelper.getParam(data,"courseid");
		 	
			Course course = dao.findById(session,courseId, Course.class); 
			
			Employee employee=dao.findById(session,GlobalInfo.getUserInfo(), Employee.class);
			
			CourseMemberAnswer courseMemberAnswer =	course.getAnswer(employee);
			
			if(courseMemberAnswer == null)
			{
			
				courseMemberAnswer = new CourseMemberAnswer();
				
				courseMemberAnswer.setEmployee(employee);

				//course.getCourseMemberAnswerList().add(courseMemberAnswer);

				courseMemberAnswer.setCourse(course); 
				course.getCourseMemberAnswerList().add(courseMemberAnswer);
				dao.save(session,courseMemberAnswer);
			}
			
			CourseTaskBase CourseTask =dao.findById(session, CommonHelper.getParam(data,"taskid"), CourseTaskBase.class)  ;
			CourseTaskAnswerBase perCourseTaskAnswerBase = null;
			List<CourseTaskAnswerBase>courseTaskAnsList=new ArrayList<CourseTaskAnswerBase>();
			courseTaskAnsList.addAll(courseMemberAnswer.getCourseTaskAnswerBaseList());
			for(int i=courseTaskAnsList.size() -1 ; i >= 0; --i)
			 {
				 
				 if(
						 courseTaskAnsList.get(i).getCourseTask() != null &&
							 	 courseTaskAnsList.get(i).getCourseTask().getId().equals(CourseTask.getId()))
				 {
					
					 perCourseTaskAnswerBase = courseTaskAnsList.get(i);
				 }
			 }
			
			JSONObject temp=new JSONObject();//json入参，作为返回参数
			
			if(perCourseTaskAnswerBase!=null) {
				
				//perCourseTaskAnswerBase.update(request,baseDaoNoGenerics);
				try {
					temp=perCourseTaskAnswerBase.update(data,courseServer, session);
					perCourseTaskAnswerBase.setCourseTask(CourseTask);
									
				} catch (Exception e) {
				 
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );
					logger.error( OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
					return;
				}

				dao.update(session,perCourseTaskAnswerBase);
			}else {
				
				try {
					CourseTaskAnswerBase  courseTaskAnswer =   CourseTask.createAnswer( data,courseServer,temp,session);
					
					courseMemberAnswer.getCourseTaskAnswerBaseList().add(courseTaskAnswer);
					courseMemberAnswer.updateLastUpdateTime();
					courseTaskAnswer.setCourseTask(CourseTask);
							
					courseTaskAnswer.setCourseMemberAnswer(courseMemberAnswer);
					
					dao.save(session, courseTaskAnswer );
					perCourseTaskAnswerBase = courseTaskAnswer;
				} catch (Exception e) {
					 
					e.printStackTrace();
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );
					logger.error( OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
					this.redisStringUtil.set(taskId,OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString()); 
					return;
				}

			}
			if(temp == null)
			{
				temp = new   JSONObject();
			}
			temp.put("answerid", perCourseTaskAnswerBase.getId());
			
			 if(CommonHelper.getParam(data,"time") != null && !CommonHelper.getParam(data,"time").isEmpty())
			 {
				 try{
					 perCourseTaskAnswerBase.setUseTime(Integer.parseInt( CommonHelper.getParam(data,"time")));
				 }catch (Exception e) {
					// TODO: handle exception
				}
			 }
			
			 this.updateCourseReport(session,course.getId(),employee.getId(),courseMemberAnswer.getId());
			 this.updateCompleteCredit(session, courseMemberAnswer);
			
		
			//外部成绩回调数据--当前为考试
			if (CommonHelper.getParam(data, "callback") != null
					&& !CommonHelper.getParam(data, "callback").isEmpty()) {
				if(perCourseTaskAnswerBase!=null&&perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {
					JSONObject callbackAnswer = perCourseTaskAnswerBase.getJSONData();
					callbackAnswer.put("tid", CommonHelper.getParam(data, "tid"));
					callbackAnswer.put("callback", CommonHelper.getParam(data, "callback"));
					 callbackAnswer.put("ispass", callbackAnswer.get("ispass")!=null?callbackAnswer.getBoolean("ispass")?1:0:0);
					
					this.redisStringUtil.set(MQEvent.exam.toString()+CommonHelper.getParam(data, "tid"),"OK",RedisStringUtil.THREEDAY);
					// 发送给外部接口
					//HttpRequestUtil.httpPost(CommonHelper.getParam(data, "callback"), callbackAnswer);
					this.getTrainWebServer().sendExternalSyncEvent(session, callbackAnswer,MQEvent.exam);
				}	
			}
			
			if(perCourseTaskAnswerBase!=null &&(
					perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.otstraintask) ||
					perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.otstraintaskpractice))) {
			
				 Map<String, CourseOTSTrainMemberCfg> taskCourseTrainCfgSet= ((CourseTaskOTSTrain)perCourseTaskAnswerBase.getCourseTask()).getAllMemberCfgMap();
					 if(taskCourseTrainCfgSet.keySet().contains(employee.getId())) {//包含人员信息的配置信息
					 CourseOTSTrainMemberCfg newMemberCfg = taskCourseTrainCfgSet.get(employee.getId());
						 newMemberCfg.setExamState(OTSTrainLearningState_enum.overcome);
						dao.update(session,newMemberCfg);
				 } 
			}
			
			try {
							
				
				this.redisStringUtil.set(taskId,OperResult.onlyCreateResult(OperResult.Success,temp == null?"":temp.toString()).toJSONString()); 
				
				//课程任务的考试清空考试缓存
				if(perCourseTaskAnswerBase!=null&&perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {

				 String parentId =CommonHelper.getParam(data,"parentId");
				 String refKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
						 ,  parentId+perCourseTaskAnswerBase.getCourseTask().getId()+GlobalInfo.getUserInfo()+"_submitExamination_over" );
				 redisStringUtil.deleteRefKey(refKey);
				 
				 ExaminationPaper examinationPaper=((CourseTaskExamination)perCourseTaskAnswerBase.getCourseTask()).getExaminationPaper();

				 //清除考试缓存
				 this.redisStringUtil.deleteRefKey(examinationPaper.getId()+GlobalInfo.getUserInfo());
				
				}else if(perCourseTaskAnswerBase!=null && (
						perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.otstraintask) ||
						perCourseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.otstraintaskpractice))) { 

					JSONObject otsTrainObj = null;
					otsTrainObj=new JSONObject();
					perCourseTaskAnswerBase.getCourseTask().getJsonData(otsTrainObj,null);
					perCourseTaskAnswerBase.setJsonData(otsTrainObj);
					
					otsTrainObj.put("answerid", perCourseTaskAnswerBase.getId());
					otsTrainObj.put("userId", employee.getId());
					otsTrainObj.put("taskId", perCourseTaskAnswerBase.getCourseTask().getId());
					otsTrainObj.put("subProcess", ((CourseTaskOTSTrain)perCourseTaskAnswerBase.getCourseTask()).getSubProcess());
					otsTrainObj.put("type", "updateOTSState");
					perCourseTaskAnswerBase.getCourseTask().sendWSMsg(dao,session,getTrainWebServer(),otsTrainObj);
					
					 //关联缓存
					  String refKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CourseTaskPanoAnswer.class.getSimpleName(), "courseOTSTask_"+perCourseTaskAnswerBase.getCourseTask().getId());
					  this.redisStringUtil.deleteRefKey(refKey);
					  
					  perCourseTaskAnswerBase.getCourseTask().clearMemberAllCfg(dao,session,employee.getId(),true,true);
				}				
				
				transaction.commit();	
			} catch (Exception e) {
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,true);
				logger.error( OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
				//return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
				return;
			}
			redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Lecturer.class.getSimpleName()));
			
		}catch (Exception e) {
			channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);//requeue:false 总体有异常，说明传输的说明有问题，则丢弃这个消息
			logger.error( OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
			return;
		}
		
			
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );
		
		
	}
	public void updateCompleteCredit(Session session,CourseMemberAnswer courseMemberAnswer) {
		 if(courseMemberAnswer.getCourse().getInductionSystemTrain()!=null || courseMemberAnswer.getCourse().getStudyGRTask()!=null ) {
			 
			 //这里要先判断任务是否完成学分，如果未完成学分，但进度100%，这里的依然发送消息，然后在消息队列的判断是否合格
			 if(courseMemberAnswer.isCompleteCredit()) {//获取到学分
				 trainWebServer.createCompleteCredit(session,   courseMemberAnswer.getCourse().getInductionSystemTrain(),courseMemberAnswer.getEmployee(), courseMemberAnswer.getCourse());
			 }else if( courseMemberAnswer.getCourse() !=null &&  courseMemberAnswer.getEmployee() != null &&
					 courseMemberAnswer.getCourse().getProcess( courseMemberAnswer.getEmployee()) == 100 ) {//学习进度100%
				 trainWebServer.createSGTaskComplete(session,  courseMemberAnswer.getEmployee(), courseMemberAnswer.getCourse());

			 }
		 }
	}
	
	public void updateCourseReport(Session session, String id,String eId,String answerid)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		if(eId!=null) {
			param.put("eId", eId);
		}
		if(answerid!=null) {
			param.put("answerid", answerid);
		}
		TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
	}

	/**
	 * 提交考试消费者
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" ,  bindings = @QueueBinding(  value = @Queue(name="subExamination" , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subExamination", durable = "true", autoDelete = "false",
			type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void process(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
		logger.info("process-start-" + CommonHelper.getNew().toGMTString());
		
		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");
		
		JSONObject param = JSONObject.parseObject(this.redisStringUtil.get(CommonHelper.getParam(data, "token")));
		
		GlobalInfo.updateThreadLocal(param);
 		
		String taskId = (String)paramMap.getPayload().get("taskid");
 		// 生成试卷报表
		String parentId = CommonHelper.getParam(data ,"parentId");
		
		try (Session session = getDao().openSession()) {

			logger.info("process-2-" + CommonHelper.getNew().toGMTString());

			Transaction transaction = session.beginTransaction();

			Examination examination = StringUtils.isNotEmpty(parentId) ? getDao().findById(session, parentId, Examination.class) : null;

			ExaminationReport examinationReport = new ExaminationReport();			
			
			ExaminationPaper examinationPaper = null;
			
			// 为试卷报表赋值
			if ( CommonHelper.getParam(data,"isExercise") != null) {
				

				examinationPaper = examination.getExercise(); 
				
				examinationReport.setReportType(Report_type.PRECISE); 
				
				examinationReport.setExaminationforPrecise(examination);

			} else {

				if ( CommonHelper.getParam(data,"id") != null) {
					
					examinationPaper = getDao().findById(session,  CommonHelper.getParam(data,"id"), ExaminationPaper.class);
					if(examinationPaper != null) {
						examination=examinationPaper.getExamination();
					}
					
				}
				
				if(examination != null) {
					ExamEmployeeRunState  eEmployeeRunState=examination.getExamEmpRuntimeState(getDao(), session);	

					eEmployeeRunState.getExam_runtime_State().put(getDao().findById(session, GlobalInfo.getUserInfo(),Employee.class),ExamError_enum.submit);


					if(eEmployeeRunState.getExamination() == null){

						eEmployeeRunState.setExamination(examination);	 

					}
					getDao().saveOrUpdate(session, eEmployeeRunState);
										
					JSONObject obj =examination.getSourceJSON();
					if(obj != null){
						examinationReport.setSourceFromJSONStr(obj.toJSONString());
					}
					
				}
				examinationReport.setReportType(Report_type.EXAMINATION);

				examinationReport.setExamination(examination);
				
			}
			
			logger.info("process-3-" + CommonHelper.getNew().toGMTString());

			examinationReport.setEndTime(new Timestamp(System.currentTimeMillis()));
		
			JSONObject workflowret=new JSONObject();
			
			JSONObject ret =	null;
			
			try {
				 
				ret =	this.getExaminationServer().submitReport(data, session, examinationPaper, examinationReport,workflowret);
			
			} catch (Exception e) {
				
				logger.info("process2-return1-" + CommonHelper.getNew().toGMTString());

				
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
				
				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );
				
				String refKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
						,  parentId+taskId+GlobalInfo.getUserInfo()+"_submitExamination_over" );
				this.redisStringUtil.deleteRefKey(refKey);			
				
				
				return; 
			}

			getDao().save(session, examinationReport);
						
			//从试卷data里面去的学员的抓拍记录
			String snapFile = CommonHelper.getParam(data ,"snapFile");
			
			if(snapFile != null && !snapFile.isEmpty()) {
				
				JSONArray snapArr= JSONArray.parseArray(snapFile);
				
				for(int i =0 ; i<snapArr.size();i++) {
					
					String rid=snapArr.getJSONObject(i).getString("id");
					
					SnapExamination snap=getDao().findById(session, rid, SnapExamination.class);
					
					if(examinationReport.getSnapExaminationSet() == null) {
						
						examinationReport.setSnapExaminationSet(new HashSet<SnapExamination>());
					}
					examinationReport.getSnapExaminationSet().add(snap);	
					
					getDao().update(session, examinationReport);
				}
				
			}
			
			workflowret.put("examinationReportid", examinationReport.getId());
 
			if(ret != null) {
				workflowret.putAll(ret);
			}
			 
			getDao().update(session, examination);

			//传递报告id--考前练习不进行报告更新
			if (CommonHelper.getParam(data,"isExercise") == null) {

				this.updateExamReport(session, examination.getId(),GlobalInfo.getUserInfo(),examinationReport.getId());	
				
				this.updateCompleteCredit(session,examinationReport);
			} 
			
			try {
				transaction.commit();
				
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId()  ) );
				
				
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId() + examinationReport.getEmployee().getId() ) );
				
				
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName() , examination.getId()));
				
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						TrainBasic.class.getSimpleName() , examination.getId()));
				
				
				String refKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
						,  parentId+taskId+GlobalInfo.getUserInfo()+"_submitExamination_over" );
				this.redisStringUtil.deleteRefKey(refKey);
				
				//清楚考试答题缓存
				this.redisStringUtil.deleteRefKey(examinationReport.getExaminationPaper().getId()+examinationReport.getEmployee().getId());

				this.redisStringUtil.delete("DataCenter_trainingOverview");
				
			} catch (Exception e) {
				
				transaction.rollback();
				
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
				
				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );
				
				logger.info("process2-return2-" + CommonHelper.getNew().toGMTString());

					
				return;
			}

			logger.info("process5-" + CommonHelper.getNew().toGMTString());

			JSONObject responseJSON=OperResult.onlyCreateResult(OperResult.Success,  workflowret.toString());

			responseJSON.put("paramJSON",workflowret);

			this.redisStringUtil.set(taskId, responseJSON.toJSONString());
					
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false ); 
			
	  }catch(Exception e) {
			logger.info("process-excep-"+e.toString()+"-" + CommonHelper.getNew().toGMTString());
			this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false ); 

	  }
    }

	
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="subUpdateCourseTaskTime"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subUpdateCourseTaskTime", durable = "true", autoDelete = "false",
			type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processTaskTime(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");		
		try  {			
			String userId=CommonHelper.getParam(data,"userId");
			String itemid=CommonHelper.getParam(data,"itemid");
			String time=CommonHelper.getParam(data,"time");
			String remainTime=CommonHelper.getParam(data,"remainTime");
			String verifyCount=CommonHelper.getParam(data,"verifyCount");
		 	
			if(StringUtils.isNotBlank(time)) {
				String key=RedisKeyEnum.tempVideoCurrentTime+itemid+ userId;
				this.redisStringUtil.createRefKey(itemid,key);
				this.redisStringUtil.createRefKey(itemid+userId,key);
				this.redisStringUtil.set(key,time,RedisUtilBase.ONEWEEK);
			}
			
			if(StringUtils.isNotBlank(remainTime)) {
				String key=RedisKeyEnum.tempTaskRemainTime+itemid+ userId;
				this.redisStringUtil.createRefKey(itemid,key);
				this.redisStringUtil.createRefKey(itemid+userId,key);
				this.redisStringUtil.set(key,remainTime,RedisUtilBase.ONEWEEK);
			}
			
			
			if(StringUtils.isNotBlank(verifyCount)) {
				String vkey=RedisKeyEnum.tempVerifyCount+itemid+ userId;
				this.redisStringUtil.createRefKey(itemid,vkey);
				this.redisStringUtil.createRefKey(itemid+userId,vkey);			
				this.redisStringUtil.set(vkey,verifyCount,RedisUtilBase.ONEWEEK);
			}
			
 
			
		}catch (Exception e) {
			channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);//requeue:false 总体有异常，说明传输的说明有问题，则丢弃这个消息
			logger.error( OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
			return;
		}
		
			
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );	
	}
	
	
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" ,  bindings = @QueueBinding(  value = @Queue(name="subAICreateExam" , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subAICreateExam", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processSubAICreateExam(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {

		String taskId = (String)paramMap.getPayload().get("taskid");

		try{
			logger.info("process-start-" + CommonHelper.getNew().toGMTString());

			Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");

			JSONObject param = JSONObject.parseObject(this.redisStringUtil.get(CommonHelper.getParam(data, "token")));

			GlobalInfo.updateThreadLocal(param);

			String  fieldId = CommonHelper.getParam(data, "field_id");
			String userHost = CommonHelper.getParam(data, "user_host");
			String kbID = CommonHelper.getParam(data, "kb_id");
			String tenant_id = CommonHelper.getParam(data, "tenant_id");

			String lang = CommonHelper.getParam(data,"accept-language");
			// 请求算法数据
			HttpHeaders examPaperHeaders = new HttpHeaders();
			// 上传后文件名的中文变成了问号，导致找不到文件，使用URLEncoder指定UTF-8编码
			examPaperHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
			examPaperHeaders.add("accept-language", lang);
			//		examPaperHeaders.add("field-id", field_id);
			//		examPaperHeaders.add("user-host", user_host);		

			logger.info("--process-start getExamPaperUrl request body is accept-language :"+lang+",field-id is "+fieldId +",user_host is :"+ userHost+",kb_id is :"+kbID);


			Map<String, Object> examPaperParam = new HashMap<>();
			examPaperParam.put("user_id",  CommonHelper.getParam(data,"user_id"));
			
			logger.info("--process-start multiple_choice_num : "+CommonHelper.getParam(data,"multiple_choice_num")+",true_false_num is "+CommonHelper.getParam(data,"true_false_num") +",blank_filling_num is :"+ CommonHelper.getParam(data,"blank_filling_num")+",subjective_num  is :"+CommonHelper.getParam(data,"subjective_num"));

			int multiple_choice_num =   0;
			try{
				multiple_choice_num = StringUtils.isNotEmpty(CommonHelper.getParam(data,"multiple_choice_num")) ?  Integer.parseInt(CommonHelper.getParam(data,"multiple_choice_num")) : 0;
			}catch(Exception ex1){
				logger.info("--process-start  1  :"+ex1.toString() );
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex1.getMessage()).toJSONString());
				return;
			}
			int true_false_num =  0;

			try{
				true_false_num =   StringUtils.isNotEmpty(CommonHelper.getParam(data,"true_false_num")) ?  Integer.parseInt(CommonHelper.getParam(data,"true_false_num")) : 0;
			}catch(Exception ex1){
				logger.info("--process-start  2  :"+ex1.toString() );
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex1.getMessage()).toJSONString());
				return;
			}
			int blank_filling_num =   0;

			try{
				 blank_filling_num =   StringUtils.isNotEmpty(CommonHelper.getParam(data,"blank_filling_num")) ?  Integer.parseInt(CommonHelper.getParam(data,"blank_filling_num")) : 0;
			}catch(Exception ex1){
				logger.info("--process-start  3  :"+ex1.toString() );
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex1.getMessage()).toJSONString());
				return;
			}
			int subjective_num =  0;		

			try{
				subjective_num =   StringUtils.isNotEmpty(CommonHelper.getParam(data,"subjective_num")) ?  Integer.parseInt(CommonHelper.getParam(data,"subjective_num")) : 0;		
			}catch(Exception ex1){
				logger.info("--process-start  4  :"+ex1.toString() );
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex1.getMessage()).toJSONString());
				return;
			}			

			examPaperParam.put("multiple_choice_num",  multiple_choice_num);
			examPaperParam.put("true_false_num",  true_false_num);
			examPaperParam.put("blank_filling_num",  blank_filling_num);
			examPaperParam.put("subjective_num",  subjective_num);
			examPaperParam.put("field_id",  fieldId);
			examPaperParam.put("user_host",  userHost);
			examPaperParam.put("kb_id",  kbID);
			examPaperParam.put("tenant_id",  tenant_id);

			
			String 	fileList = CommonHelper.getParam(data,"file_list");
			logger.info("--process-start  5   fileList is :"+fileList );
			JSONArray fileNameArray = new JSONArray() ;
			try{
				fileNameArray = JSONArray.parseArray(fileList);
			}catch(Exception ex1){
				logger.info("--process-start 5 exception  :"+ex1.toString() );
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex1.getMessage()).toJSONString());
				return;
			}
			
			List<String> fileNameList = new ArrayList<String>();
			for (int i = 0 ; i< fileNameArray.size() ; i++) {
				fileNameList.add(fileNameArray.getString(i));
			}
			examPaperParam.put("file_list", fileNameList.toArray(new String[0]));
			HttpEntity<String> examPaperRequestEntity = new HttpEntity<>(JSON.toJSONString(examPaperParam), examPaperHeaders);

			logger.info("--process-start 6 examPaperParam is   :"+examPaperParam.toString() );

			String createAIQuestionTaskId = "";
			try {
				ResponseEntity<JSONObject> examPaperResponseEntity = restTemplate.exchange(GlobalInfo.getExamPaperUrl(), HttpMethod.POST, examPaperRequestEntity, JSONObject.class);
				logger.info("process-start-fecthCreateAIQuestion examPaperResponseEntity-->" + examPaperResponseEntity);
				if (examPaperResponseEntity.getStatusCodeValue() != 200 || examPaperResponseEntity.getBody() == null || StringUtils.isBlank(examPaperResponseEntity.getBody().getString("task_id"))) {

					this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0833") + ": " + examPaperResponseEntity.getBody().getString("msg")).toJSONString());
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );				
					return; 

				}
				createAIQuestionTaskId = examPaperResponseEntity.getBody().getString("task_id");
			} catch (Exception e) {
				logger.error("process-start-fecthCreateAIQuestion --"+LangHelper.getMessage("x0833") + ": " + e.getMessage());
				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0833") + ": " + e.getMessage()).toJSONString());
				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );				
				return; 
			}

			// 此方法将立即返回
			JSONObject paramObj =new JSONObject();
			paramObj.put("taskId", taskId);
			paramObj.put("createAIQuestionTaskId", createAIQuestionTaskId);
			paramObj.put("lang", lang);
			paramObj.put("userid", GlobalInfo.getUserInfo());
			paramObj.put("multiple_choice_num", multiple_choice_num);
			paramObj.put("true_false_num", true_false_num);
			paramObj.put("blank_filling_num", blank_filling_num);
			paramObj.put("subjective_num", subjective_num);
			asyncProcess(paramObj);
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );	
		}catch(Exception ex){
			ex.printStackTrace();
			this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed,  ex.getMessage()).toJSONString());
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );	
		}
	}

	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" ,  bindings = @QueueBinding(  value = @Queue(name="subOTSCreateExam" , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subOTSCreateExam", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processSubOTSCreateExam(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {

		logger.info("process-start-" + CommonHelper.getNew().toGMTString());

		String taskId = (String)paramMap.getPayload().get("taskid");
		String userId = (String)paramMap.getPayload().get("userid");

		String multiple_choice_num_str = (String)paramMap.getPayload().get("multiple_choice_num");
		String true_false_num_str =(String)paramMap.getPayload().get("true_false_num");
		String blank_filling_num_str =(String)paramMap.getPayload().get("blank_filling_num");
		String subjective_num_str =(String)paramMap.getPayload().get("subjective_num") ;

		int multiple_choice_num =   StringUtils.isNotEmpty(multiple_choice_num_str ) ?  Integer.parseInt(multiple_choice_num_str) : 0;
		int true_false_num =   StringUtils.isNotEmpty(true_false_num_str ) ?  Integer.parseInt(true_false_num_str ) : 0;
		int blank_filling_num =   StringUtils.isNotEmpty(blank_filling_num_str) ?  Integer.parseInt(blank_filling_num_str) : 0;
		int subjective_num =   StringUtils.isNotEmpty(subjective_num_str) ?  Integer.parseInt(subjective_num_str) : 0;		

		String examObj_str =(String)paramMap.getPayload().get("examObj") ;

		JSONObject  examObj =StringUtils.isNotEmpty(examObj_str) ? JSONObject.parseObject(examObj_str) : null;

		if(examObj == null || examObj.isEmpty()){
			this.redisStringUtil.set(taskId,   OperResult.onlyCreateResult(OperResult.Failed,"examObj is null").toJSONString());
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false ); 
			return;
		}

		// 生成试卷报表		
		try (Session session = getDao().openSession()) {

			logger.info("process-2- create ai exan " + CommonHelper.getNew().toGMTString());

			Transaction transaction = session.beginTransaction();

			//生成我的考试
			Employee employee = dao.findById(session,userId, Employee.class);
			Examination examination = new Examination();
			examination.setId(UUID.randomUUID().toString());
			String dfExamNum  =GlobleCodeMsg.getInstance().getMaxExaminationStr(dao, session);
			examination.setCode("TPT_EXEC" + dfExamNum );
			String examName = LangHelper.getMessage("3000_79") + dfExamNum;
			examination.setName(examName);
			examination.setType(dao.findById(session,"3", CommTree.class));
			examination.setPassmark(Double.parseDouble(GlobalInfo.getValueFromTptAIConfig("passRate")));

			int totalTime = multiple_choice_num * Integer.parseInt(GlobalInfo.getValueFromTptAIConfig("selectQuestionTime"))+ 
					true_false_num * Integer.parseInt(GlobalInfo.getValueFromTptAIConfig("judgeQuestionTime")) +
					blank_filling_num * Integer.parseInt(GlobalInfo.getValueFromTptAIConfig("blankQuestionTime")) +
					subjective_num * Integer.parseInt(GlobalInfo.getValueFromTptAIConfig("subQuestionTime")) ;
			examination.setExaminationTime(totalTime * 60 * 1000);
			examination.setState(TrainState.publish);
			examination.setFixPermission(true);
			examination.setAnswerState(AnswerState_enum.single);
			examination.setFixTime(Integer.parseInt(GlobalInfo.getValueFromTptAIConfig("fixTime")));
			examination.setCreateDate(CommonHelper.getNew());
			examination.setCreator(employee);
			dao.save(session,examination);

			logger.info("process-2- create ai ExaminationPaper");

			ExaminationPaper paper = new ExaminationPaper();
			paper.setExamination(examination);
			dao.save(session,paper);
			paper.setCode("TPT_EXEC" + GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, session));			
			paper.setName(examName);
			paper.setTaskEnum(Task_Enum.FIXED);
			paper.setOpenStrategy(false);
			paper.setScoreStrategy(0);
			paper.setStrategyScore(0d);
			paper.setDifficult(Difficult.UNLIMIT);
			paper.setCreateTime(CommonHelper.getNew());
			paper.setCreater(employee);			

			JSONArray questionTypes = new JSONArray();
			JSONObject singleConfigObj =new JSONObject();
			singleConfigObj.put("type", "selectquestionexam");
			singleConfigObj.put("desc", "4000_22");
			singleConfigObj.put("num", multiple_choice_num);
			singleConfigObj.put("score", GlobalInfo.getValueFromTptAIConfig("selectQuestionValue"));
			questionTypes.add(singleConfigObj);

			JSONObject multiChoiceConfigObj =new JSONObject();
			multiChoiceConfigObj.put("type", "mulselectquestionexam");
			multiChoiceConfigObj.put("desc", "4000_23");
			multiChoiceConfigObj.put("num", 0);
			multiChoiceConfigObj.put("score", GlobalInfo.getValueFromTptAIConfig("selectQuestionValue"));
			questionTypes.add(multiChoiceConfigObj);

			JSONObject jugdeConfigObj =new JSONObject();
			jugdeConfigObj.put("type", "judgequestionexam");
			jugdeConfigObj.put("desc", "4000_judgeQuetion");
			jugdeConfigObj.put("num", true_false_num);
			jugdeConfigObj.put("score", GlobalInfo.getValueFromTptAIConfig("judgeQuestionValue"));
			questionTypes.add(jugdeConfigObj);

			JSONObject blankConfigObj =new JSONObject();
			blankConfigObj.put("type", "fillquestionexam");
			blankConfigObj.put("desc", "4000_35");
			blankConfigObj.put("num", blank_filling_num);
			blankConfigObj.put("score", GlobalInfo.getValueFromTptAIConfig("blankQuestionValue"));
			questionTypes.add(blankConfigObj);

			JSONObject subConfigObj =new JSONObject();
			subConfigObj.put("type", "essayquestionexam");
			subConfigObj.put("desc", "4000_essayquestion");
			subConfigObj.put("num", subjective_num);
			subConfigObj.put("score", GlobalInfo.getValueFromTptAIConfig("subQuestionValue"));
			questionTypes.add(subConfigObj);

			List<ExaminationPaperSettingNode> esNodes = new ArrayList<>();
			for (int i = 0; i < questionTypes.size(); i++) {
				JSONObject questionType = questionTypes.getJSONObject(i);
				ExaminationPaperSettingNode esNode = new ExaminationPaperSettingNode();
				esNode.setExaminationPaper(paper);
				esNode.setOverrideful(false);
				esNode.setNumber(questionType.getInteger("num") != null ? questionType.getInteger("num") : 0);
				esNode.setQuestionType(questionType.getString("type"));
				esNode.setQuestionText(questionType.getString("desc"));
				esNode.setScore(questionType.getDouble("score") != null ? questionType.getDouble("score") : 0);
				esNode.setTag(new HashMap<>());
				dao.save(session,esNode);
				esNodes.add(esNode);
			}

			paper.setExaminationPaperSettingNodes(esNodes);
			paper.setApplyworkFlowID("");
			paper.setWorkSituation("");
			paper.setProfile("");
			paper.setAutoGroup(false);
			paper.setHandleHiddenName(false);
			examination.setPaper(paper);

			logger.info("process-2- create ai ExaminationPaper question");

			if (examObj.containsKey("algResult") && examObj.get("algResult") != null) {
				Map<String, Object> map = new HashMap<>();
				map.put("parentType", "forexam");
				map.put("isTPTExcercise", true);
				map.put("parentId", examination.getId());
				map.put("fromTPT", true);
				HttpServletRequestWrapper request = new ParameterRequestWrapper(new CustomRequest(), map);

				singleConfigObj.put("type", "single_choice");	
				multiChoiceConfigObj.put("type", "multiple_choice");
				jugdeConfigObj.put("type", "true_false");
				blankConfigObj.put("type", "blank_filling");
				subConfigObj.put("type", "subjective");
				examObj.put("questionTypes", questionTypes.toJSONString());
				questionServer.generateFromTPT(dao, session, examObj, request);
			}

			logger.info("process-3- add member");

			ExaminationMember member = new ExaminationMember();
			member.setId(UUID.randomUUID().toString());
			member.setExamination(examination);
			member.setMemberType(TrainMemberType_Enum.employee);
			member.setExminationState(ExaminationState_enum.NotStarted);
			member.setAddTime(CommonHelper.getNew());
			member.setEmployee(employee);
			dao.save(session,member);
			examination.getCourseMemberAllList().add(member);

			try {
				transaction.commit();
				logger.info("process 5 -success -" + CommonHelper.getNew().toGMTString());

			} catch (Exception e) {

				transaction.rollback();

				this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());

				channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );

				logger.info("process2-return2-" + CommonHelper.getNew().toGMTString());

				return;
			}			

			JSONObject responseJSON =new JSONObject(); 
			responseJSON.put("ots-exam-id", examination.getId());

			this.redisStringUtil.set(taskId,   OperResult.onlyCreateResult(OperResult.Success,responseJSON).toJSONString());

			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false ); 

		}catch(Exception e) {
			logger.info("process-exce- "+e.toString()+"-" + CommonHelper.getNew().toGMTString());
			this.redisStringUtil.set(taskId, OperResult.onlyCreateResult(OperResult.Failed, e.getMessage()).toJSONString());
			channel.basicAck(message.getMessageProperties().getDeliveryTag(),false ); 
		}
	}	
	
	
	@Autowired
	private TrainWebServer trainWebServer;
	
	public void updateExamReport(Session session, String id,String eId,String answerid)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		param.put("eId", eId);
		param.put("answerid", answerid);
		 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
	}
	
	public void updateCompleteCredit(Session session, ExaminationReport report) {
		 if(report.getExamination()!=null&&(report.getExamination().getInductionSystemTrain()!=null || report.getExamination().getStudyGRTask()!=null )) {
			 if(report.isPass()) {//考试需要及格
				getTrainWebServer().createCompleteCredit(session, report.getExamination().getInductionSystemTrain(), report.getEmployee(), report.getExamination());
			 }else if(!report.needExamPass()) {//考试对应的学习项目是否不需要考试及格
				 getTrainWebServer().createSGTaskComplete(session, report.getEmployee(), report.getExamination());
			 }
		 }
	}
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}

	public ExaminationServer getExaminationServer() {
		return examinationServer;
	}

	public void setExaminationServer(ExaminationServer examinationServer) {
		this.examinationServer = examinationServer;
	}
	public TrainWebServer getTrainWebServer() {
		return trainWebServer;
	}
	public void setTrainWebServer(TrainWebServer trainWebServer) {
		this.trainWebServer = trainWebServer;
	}
	
	
	
	/**
	 * 
	 * taskId
	 * createAIQuestionTaskId
	 * lang
	 * userid
	 * multiple_choice_num
	 * true_false_num
	 * blank_filling_num
	 * subjective_num
	 * */
	public void asyncProcess(JSONObject param1) {
	    CompletableFuture.runAsync(() -> {
	    	 JSONObject param = JSONObject.parseObject(param1.toJSONString()); 
	    	//接下来轮询查询考试的生成状态
			JSONArray taskIdArray = new JSONArray();
			taskIdArray.add(param.getString("createAIQuestionTaskId"));
			
			// 算法生成状态
			HttpHeaders taskStatusHeaders = new HttpHeaders();
			taskStatusHeaders.setContentType(MediaType.APPLICATION_JSON);
			taskStatusHeaders.add("accept-language", param.getString("lang"));
			JSONObject taskStatusParam = new JSONObject();
			taskStatusParam.put("task_ids", taskIdArray);
			HttpEntity<JSONObject> taskStatusRequestEntity = new HttpEntity<>(taskStatusParam, taskStatusHeaders);
			try {
				ResponseEntity<JSONObject> taskStatusResponseEntity = restTemplate.exchange(GlobalInfo.getTaskStatusUrl(), HttpMethod.POST, taskStatusRequestEntity, JSONObject.class);
				logger.info("process-start-getTaskStatusUrl :"+String.valueOf(taskStatusResponseEntity.getBody()));
				// 状态可能还在生成中，需要持续请求
				int count = 0;
				while (taskStatusResponseEntity.getBody() != null && taskStatusResponseEntity.getBody().getString("codes").contains("2001") && count < MAX_ATTEMPTS) {
					try {
						TimeUnit.SECONDS.sleep(WAIT_TIME);
					} catch (InterruptedException e) {
//						Thread.currentThread().interrupt();    // 恢复中断状态
						logger.error(e.getMessage());
						break;
					}
					//再次发起请求
					taskStatusResponseEntity = restTemplate.exchange(GlobalInfo.getTaskStatusUrl(), HttpMethod.POST, taskStatusRequestEntity, JSONObject.class);
					count++;
				}
				if (count >= MAX_ATTEMPTS ||
						taskStatusResponseEntity.getStatusCodeValue() != 200 ||
						taskStatusResponseEntity.getBody().getString("codes").contains("2002") ||
						taskStatusResponseEntity.getBody().getJSONArray("data").isEmpty()) {
					logger.error("process-start-getTaskStatusUrl --"+LangHelper.getMessage("x_0834") + ": " + taskStatusResponseEntity.getBody().getString("msg"));
	 				this.redisStringUtil.set(param.getString("taskId"), OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0834") + ": " + taskStatusResponseEntity.getBody().getString("msg")).toJSONString());
					return; 
				}
				
				JSONArray algResultData = taskStatusResponseEntity.getBody().getJSONArray("data").getJSONArray(0);
				logger.info("process-start-getTaskStatus result --"+algResultData.toString());
				
				if (algResultData.isEmpty()) {
	 				logger.error("process-start-algResultData is null ");
	 				this.redisStringUtil.set(param.getString("taskId"), OperResult.onlyCreateResult(OperResult.Failed, "alg result data is null").toJSONString());
					return; 
				}
				
				//发送异步消息 
				JSONObject examObj = new JSONObject();
				JSONObject algResult = new JSONObject();
				algResult.put("data", algResultData);
				examObj.put("algResult", algResult);
				
				Map<String, Object> data = new HashMap<String, Object>();
				data.put("taskid", param.getString("taskId"));
				data.put("userid",param.getString("userid") );
				data.put("multiple_choice_num", param.getString("multiple_choice_num"));
				data.put("true_false_num", param.getString("true_false_num"));
				data.put("blank_filling_num", param.getString("blank_filling_num"));
				data.put("subjective_num", param.getString("subjective_num"));
				data.put("examObj", examObj.toJSONString());
				
				dao.getMqSend().send(ExaminationMessageReceiver.subOTSCreateExam,   "sim",   data);
				
			} catch (Exception e) {			
				logger.error("process-start-exception is "+ LangHelper.getMessage("x_0834") + ": " + e.getMessage());
				this.redisStringUtil.set(param.getString("taskId"), OperResult.onlyCreateResult(OperResult.Failed, "process-start-exception").toJSONString());
				return; 
			} 	
	    	
	    });
		logger.info("asyncProcess over is "+ param1.toJSONString());
	}
		
}
