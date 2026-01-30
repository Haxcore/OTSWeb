package com.supcon.trainWeb.JobTaskReceiver;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableOperResult;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.ApplyCheckExaminationTable;
import com.supcon.trainWeb.Entity.ApplyTalentTrainCertTable;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseExaminationAnswer;
import com.supcon.trainWeb.Entity.CourseReportItem;
import com.supcon.trainWeb.Entity.ExamReportItem;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.MemberReportItem;
import com.supcon.trainWeb.Entity.QuestionnaireMemAsetsObj;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupWorkFlowInstance;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainPlanTask;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.TrainWebServer;

/**RabbitM 学习项目更新消息服务
 * 人才规划消息服务
 * @author chenzhuo
 *
 */
@Component
public class TalentTrainingPlanJobTaskReceiver{
	
	private final Logger logger = LoggerFactory.getLogger(TalentTrainingPlanJobTaskReceiver.class);
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@Autowired(required=false)
	private AmqpTemplate rabbitTemplate;

	public AmqpTemplate getRabbitTemplate() {
		return rabbitTemplate;
	}
	
	public void setRabbitTemplate(AmqpTemplate rabbitTemplate) {
		this.rabbitTemplate = rabbitTemplate;
	}
	
	@Autowired
	public TrainWebServer trainWebServer;
	
	//交换器名称--更新统一使用该交换器
	public static String exchangeName = "ReportExchange";
	
	/**培训体系、等级培训监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@SuppressWarnings("unchecked")
	@RabbitListener
	(bindings = @QueueBinding
				(
					value = @Queue(name="TalentTrainingPlanJobTaskReceiver" , durable = "true", autoDelete = "false"), 
					exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
				),
	 containerFactory="moreConsumerSimpleRabbitListenerContainerFactory"
	)
	@RabbitHandler
	public void StudyGroupJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
			
			//学习项目完成
			if(e==WebReportEvent.UPDATE_STUDYGRUOP_CONPLETEINFO) {
				
				TechTalentPlan tIter = session.find(TechTalentPlan.class, p.getString("id"));
				String  eid = p.getString("eid");
				
				List<StudyGroup> sgList = tIter.getAllStudyGroupList();
					
				for(Employee  oEmployee : tIter.getEmployeeMemberListex()) {
					
					if(!oEmployee.getId().equals(eid)) {
						continue;
					}
					
					boolean finish = true;
					for(StudyGroup iter : sgList){
						if( !iter.isComplete(session,dao,oEmployee)){
							finish = false;
							break;
						}
					}
					if(finish){//完成人才规划
						
						//更新培训计划的完成人数缓存
						this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
								"getTechPlanStatisData_completedStuRefKey_"+tIter.getId()));
						
						if(tIter.getAcquireCertType() != null){
							if(tIter.getAcquireCertType().equals("0")){//自动获取
								
								oEmployee.addTalentCert( session, dao , tIter.getType().getId() , tIter.getId());
								
							}else if(tIter.getAcquireCertType().equals("1")){//管理员审核
								
								Map<String, String[]> param = new HashMap<String, String[]>();

								param.put("wfid", new String[1]);
								param.put("TableType", new String[1]);

								param.get("TableType")[0] = ApplyTalentTrainCertTable.tableName;

								param.put("oper", new String[1]);
								param.get("oper")[0] = TableOperResult.sub;

								param.put("ApplyTalentTrainEmployee", new String[1]);
								param.get("ApplyTalentTrainEmployee")[0] = oEmployee.getName();
								
								param.put("ApplyTalentTrainEmployeeid", new String[1]);
								param.get("ApplyTalentTrainEmployeeid")[0] = oEmployee.getId();
								
								param.put("CurEmployee", new String[1]);
								param.get("CurEmployee")[0] = oEmployee.getId();
								
								
								param.put("ApplyTalentTrain", new String[1]);
								param.get("ApplyTalentTrain")[0] = tIter.getName();
								
								param.put("ApplyTalentTrainid", new String[1]);
								param.get("ApplyTalentTrainid")[0] = tIter.getId();

								
								param.put("typeid", new String[1]);
								param.get("typeid")[0] = "ffff";
								
								param.put("nextdeal", new String[1]);
								param.get("nextdeal")[0] = tIter.getCreateBy().getId();
					 			
								param.put("remark", new String[1]);
								param.get("remark")[0] = "";
								
								JSONObject ret = new JSONObject();
								ret.put("token", TokenUtil.getToken(eid));
								ret.put("userId", eid);
								String strKey =   ret.getString("token");
								redisStringUtil.set(strKey, ret.toJSONString() , RedisUtilBase.ONEDAY);
								GlobalInfo.updateThreadLocal(ret);
								
								try {
									
									trainWebServer.getMediator().dealWorkFlow(session, param);
								} catch (Exception ep) {
										//返回工作流是否需要下一步
									ep.printStackTrace();
									throw ep;
								}
								
							}
						}
						
					}
					break;
				}
 				
			}
			//人才培训计划发布
			else if(e == WebReportEvent.TALENTTRAIN_PUBLIC) {
				
			}//人才规划学员更新
			else if (e == WebReportEvent.TALENTTRAIN_UPDATE_USERS) {

				TechTalentPlan tIter = session.find(TechTalentPlan.class, p.getString("id"));
				List<StudyGroup> sgList = tIter.getAllStudyGroupList();
					
				for(Employee  oEmployee : tIter.getEmployeeMemberListex()) {
					
					for(StudyGroup iter : sgList){
						//查询学员的所有培训流程
						List<StudyGroupWorkFlowInstance> tfis=session.createQuery("from StudyGroupWorkFlowInstance where oEmployee=?0 and owner=?1").setParameter(0, oEmployee).setParameter(1, iter).list();
						if (tfis == null || tfis.size() == 0){//包含新增的学员
							StudyGroupWorkFlowInstance stuWf = new StudyGroupWorkFlowInstance(iter,oEmployee);
							if(stuWf.getCurNode() != null) {
								dao.save(session, stuWf);
								iter.getSgWfFlowInstances().add(stuWf);
								stuWf.getCurNode().getCurrentWF().add(stuWf);
								dao.update(session, stuWf.getCurNode());
							}
						} 
					}
				}
				 					
			}else if(e == WebReportEvent.TALENTTRAIN_DELETE_MEMBER) {//删除成员
				
				String tplanId =p.getString("tid");
				String eids =p.getString("eids");
				
				TechTalentPlan techTalentPlan =  session.find(TechTalentPlan.class,tplanId); 
 				
				if(techTalentPlan == null || eids == null) {
					return;
				}
				
				List<Employee> employeeList = new ArrayList<Employee>();
				JSONArray eidArr= JSONArray.parseArray(eids);
				for(int i= 0 ;i<eidArr.size() ; i++) {
					Employee user =  session.find(Employee.class,eidArr.get(i));
					employeeList.add(user);
				}	
				
				
				List<TrainPlanTask> taskList = techTalentPlan.getTaskList();
				if (taskList.size() > 0) {
					for (TrainPlanTask trainPlanTask : taskList) {
												
						StudyGroup sGroup = trainPlanTask.getStudyGroup();
						if (employeeList.size() > 0) {
							
							JSONObject param = new JSONObject();
							param.put("sid", sGroup.getId() );
							param.put("eids",eids);
							TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.STUDYGROUP_DELETE_MEMBER, param);
						
						}

					}
				}				
			}
			try{

				transaction.commit();
				
			}catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error("StudyGroupJobTask："+ep.toString());
			}
		} catch (Exception ep) {
			logger.error("StudyGroupJobTask："+ep.toString());
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			ep.printStackTrace();
			logger.error(ep.toString());
		}
	}
}
