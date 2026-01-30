package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.TableHelper;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CreditPoint;
import com.supcon.trainWeb.Entity.CreditPointTask;
import com.supcon.trainWeb.Entity.CreditPointTaskAnswer;
import com.supcon.trainWeb.Entity.CreditPointTaskMember;
import com.supcon.trainWeb.Entity.CreditTaskMemberAnswer;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.CreditFinishType_enum;
import com.supcon.trainWeb.Entity.enumClass.CreditPointType_enum;
import com.supcon.trainWeb.Entity.enumClass.CreditRecordState_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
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
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 积分消息服务
 */
@Component
public class CreditPointMessageReceiver {
    private final Logger logger = LoggerFactory.getLogger(CreditPointMessageReceiver.class);

    @Autowired
    private BaseDaoNoGenericsImp dao;
    
    @Autowired
	private RedisStringUtil redisStringUtil;
       

    public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
            bindings = @QueueBinding(
                    value = @Queue(name = "achieveCreditPointTask", durable = "true", autoDelete = "false"),
                    exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)
            )
    )
    @RabbitHandler
    public void processCreditPointTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) throws Exception {
  
        JSONObject param = (JSONObject) paramMap.getPayload();
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();

            WebReportEvent event = (WebReportEvent) param.get("event");
            String eid =  param.getString("id") != null ? param.getString("id") : "" ;
            String eeid =  param.getString("eId") != null ? param.getString("eId") : "";
    		Employee employee=dao.findById(session,eid, Employee.class);
    		if(employee == null){
    			employee=dao.findById(session,eeid, Employee.class);
    		}
    		if(employee == null){
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//总体提交有误，可能是传输参数的问题，取消投递
    			return;
    		}
         
            if (event.equals(WebReportEvent.LOGIN)) {
            	
            	updateCreditRecord(dao,session,employee,CreditPointType_enum.user_login_task,null,true);
            	
			}else if(  event.equals( WebReportEvent.UPDATREPORT)|| 
					event.equals( WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO)|| 
					event.equals( WebReportEvent.STUDYGROUP_EMPLOYEE_CONPLETEINFO)) {//任务完成(课程任务完成、考试提交、问卷)
            	
				//任务完成进入状态机
				TrainBasic trainBasic = session.find(TrainBasic.class, param.getString("id"));  	
				if(trainBasic == null){
	  				 trainBasic = session.find(TrainBasic.class, param.getString("tid"));  				
				}
				if(trainBasic == null){
		            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//总体提交有误，可能是传输参数的问题，取消投递
					return;
				}
  				
				if(trainBasic.getTrainBasicType() != null){

					JSONObject sourceObj= trainBasic.getSourceJSON();
					if(sourceObj != null){
						String sourceType= sourceObj.getString("sourceType");//来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训,5:班级
						String sourceId= sourceObj.getString("sourceId");  	//来源id					
						TrainBasic sourceTrainBasic = session.find(TrainBasic.class, sourceId);  	
								
						if(sourceType != null){

							TrainBasicType_Enum targetType = trainBasic.getTrainBasicType();
							Boolean isCompleted = trainBasic.hasCompleted(session, dao, employee);

							if(TrainBasicType_Enum.Course.equals(targetType)){//课程任务

 								updateCreditRecord(dao,session,employee,CreditPointType_enum.learning_course_task,trainBasic,isCompleted);  	

							}else if(TrainBasicType_Enum.Examination.equals(targetType)){//考试任务

 								updateCreditRecord(dao,session,employee,CreditPointType_enum.learning_exam_task,trainBasic,isCompleted);

							}else if(TrainBasicType_Enum.Questionnaire.equals(targetType)){//问卷任务

								isCompleted = true;
								updateCreditRecord(dao,session,employee,CreditPointType_enum.participle_questionnaire_task,trainBasic,isCompleted);
							}

							if(sourceType.equals("5")){//班级任务					
							
 								updateCreditRecord(dao,session,employee,CreditPointType_enum.learning_trainClass_task,trainBasic,isCompleted ? sourceTrainBasic.hasCompleted(session, dao, employee) : false);
							}

							//专题专项任务
							if( sourceTrainBasic == null){
								return;
							}
							updateCreditRecord(dao,session,employee,CreditPointType_enum.special_trainning_task,sourceTrainBasic, false);

						}
					}


				}
            
			}
            try {
                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                e.printStackTrace();
                logger.error(e.getMessage());
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);  // 事务提交有误，重新投递
            }
        } catch (Exception e) {
            e.printStackTrace();
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);//总体提交有误，可能是传输参数的问题，取消投递
            logger.error(e.getMessage());
        }
        
        // 确认接收并处理消息
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
	
	//更新积分任务记录相关的逻辑，统一放在这里
	public void updateCreditRecord(BaseDaoNoGenericsImp dao, Session session,Employee employee,CreditPointType_enum event,TrainBasic  trainBasic,Boolean  targetCompleted) throws ParseException{
		//查询积分规则
  		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add(" (E.owner.isClose is null  or E.owner.isClose=0 )");
		oFitlerList.add("E.owner.state= 1");
		String currentDate =CommonHelper.formatTimestamp(CommonHelper.getNew(), null); 
		oFitlerList.add("( E.owner.startTimeTamp is null or E.owner.startTimeTamp <= \'" +currentDate +"\') " );
		oFitlerList.add("( E.owner.endTimeTamp is null or E.owner.endTimeTamp >= \'" +currentDate +"\') " );
		Integer projectType = CommonHelper.findEnumIndex(event,CreditPointType_enum.class);		
    	oFitlerList.add(" E.owner.projectType = \'"+projectType+"\' ");
    	
    	List<CreditPointTask> creditPointTaskList = dao.findByHQL(session, "from CreditPointTask as E "+ TableHelper.buildfilter(oFitlerList, true), CreditPointTask.class);
    	
    	if(projectType == 6){//专题专项，判断是否包含指定的培训内容
    		creditPointTaskList = creditPointTaskList.stream().filter(u-> u.getRefTrainSet() != null && u.getRefTrainSet().contains(trainBasic)).collect(Collectors.toList());
    	}
    	
    	for (CreditPointTask creditPointTask : creditPointTaskList) {
    		
			CreditPoint creditPoint = creditPointTask.getOwner();
			boolean hasMember = creditPointTask.hasMember(employee);
			
			if(creditPoint.getIsPublic()){//公开状态
				if (! hasMember) {// 在规则中不包含学员，则自动添加学员
					
				    CreditPointTaskMember creditPointTaskMember = new CreditPointTaskMember();
		            creditPointTaskMember.setEmployee(employee);
		            dao.save(session,creditPointTaskMember);
		            creditPointTask.getTaskMemberList().add(creditPointTaskMember);
		            creditPointTaskMember.setOwner(creditPointTask);
		            dao.update(session,creditPointTask);       
		            hasMember = true;
				}     			
			}
			if(creditPointTask.getOwner() != null && creditPointTask.getOwner().getProjectType().equals(CreditPointType_enum.special_trainning_task)){
				boolean hasCompleted = true;
				for(TrainBasic tb : creditPointTask.getRefTrainSet()){
					if(!tb.hasCompleted(session, dao, employee)){
						hasCompleted =false;
						break;
					}
				}
				targetCompleted = hasCompleted;
			}
			 
			
    		if (hasMember) {    // 在规则包含学员
    			
    			//判断当前规则是否达到最大积分，如未达到最大积分，则新增积分记录，若已经达到则不作修改
    			List<CreditPointTaskAnswer> filterCreditAnswers =new ArrayList<CreditPointTaskAnswer>();
    			Double  acquirePoint = creditPointTask.getAcquireCredit(dao, session, employee,filterCreditAnswers);//获取当前规则下本轮已经获取到的积分总数
    			
    			//记录是否找到上次未完成，这次完成的对象   			
    			Double lastUnCompletedScore = 0d;//上次未完成获取的积分
    			for(CreditPointTaskAnswer answer:  filterCreditAnswers){

    				//若找到和本次相同记录的培训对象（上次未完成，这次完成的对象）
    				if(trainBasic != null && answer.getRefTrainId() != null && answer.getRefTrainId().equals(trainBasic.getId())){
    					CreditRecordState_Enum lastState = answer.getCreditRecordState_Enum();//上次记录的安装状态
        				Boolean lastIsCompleted =  lastState == null ? true : lastState.equals(CreditRecordState_Enum.Complete_Task_PartCredit) ||  lastState.equals(CreditRecordState_Enum.Complete_Task_AllCredit);

        				if((lastIsCompleted || !targetCompleted)){//上次完成，或者上次未完成这次也未完成，不做积分记录
        					return;
        				}
        				lastUnCompletedScore = answer.getAcquireScore();
        				
    				}
    			}
    			    			
    			if( acquirePoint < creditPointTask.getMaxCredit()){//当前轮次获取的积分小于最大上限
    				
    				CreditPointTaskAnswer creditPointTaskAnswer = new CreditPointTaskAnswer();
    				creditPointTaskAnswer.setCreditPointTask(creditPointTask);
    				creditPointTaskAnswer.setOverTime(CommonHelper.getNew());
    				creditPointTaskAnswer.setProcess(1d);
    				creditPointTaskAnswer.setRefTrainId(trainBasic != null ? trainBasic.getId() : null);
    				
    				Double currentScore = targetCompleted ? creditPointTask.getOvercomeCredit() : creditPointTask.getParticleCredit();
    				currentScore -= lastUnCompletedScore;//减去可能是上一次未完成，这一次完成的剩余积分
    				
    				if(currentScore + acquirePoint > creditPointTask.getMaxCredit()){//如果加上当前积分累计后超过了最大积分，则修改当前的积分为剩余能获取的积分
    					currentScore =  creditPointTask.getMaxCredit() -acquirePoint;
    					if(targetCompleted){
    						creditPointTaskAnswer.setCreditRecordState_Enum(CreditRecordState_Enum.Complete_Task_PartCredit);
    					}else{
    						creditPointTaskAnswer.setCreditRecordState_Enum(CreditRecordState_Enum.Partical_Task_PartCredit);
    					}
    				}else{
    					if(targetCompleted){
    						creditPointTaskAnswer.setCreditRecordState_Enum(CreditRecordState_Enum.Complete_Task_AllCredit);
    					}else{
    						creditPointTaskAnswer.setCreditRecordState_Enum(CreditRecordState_Enum.Partical_Task_AllCredit);
    					}
    				}
    				creditPointTaskAnswer.setAcquireScore(currentScore);
    				dao.save(session, creditPointTaskAnswer);
    				
    				// 保存积分学习记录
    				CreditTaskMemberAnswer creditTaskMemberAnswer = creditPoint.getMemberAnswer(dao, session, employee);
    				if (creditTaskMemberAnswer == null ) {
    					creditTaskMemberAnswer = new CreditTaskMemberAnswer();
    					creditTaskMemberAnswer.setCreditPoint(creditPoint);
    					creditTaskMemberAnswer.setEmployee(employee);
        				dao.save(session, creditTaskMemberAnswer);
    				}
					creditTaskMemberAnswer.getCreditPointTaskAnswerSet().add(creditPointTaskAnswer);
    				creditPointTaskAnswer.setCreditTaskMemberAnswer(creditTaskMemberAnswer);
    				
    				// 累计积分和点券
     				employee.setTotalCreditScore(  employee.getTotalCreditScore() + creditPointTaskAnswer.getAcquireScore());
     				employee.setTickets(employee.getTickets()  + creditPointTaskAnswer.getAcquireScore() * GlobalInfo.getCreditPointRate());
    				dao.update(session, employee);				
    			}
    		}
    	}
	}
	
}
