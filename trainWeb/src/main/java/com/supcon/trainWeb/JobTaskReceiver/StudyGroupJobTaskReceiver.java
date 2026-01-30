package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupWorkFlowInstance;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.WebReportEvent;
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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**RabbitMQ 学习项目更新消息服务
 * @author chenzhuo
 *
 */
@Component
public class StudyGroupJobTaskReceiver{
	
	private final Logger logger = LoggerFactory.getLogger(StudyGroupJobTaskReceiver.class);
	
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
	
	//交换器名称--更新统一使用该交换器
	public static String exchangeName = "ReportExchange";
	
	public enum exchangs{
		ReportExchange,
		templateChangeExchange
	}
	public enum routeKey{
		templateKey
	}
	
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
					value = @Queue(name="StudyGroupJobTaskReceiver" , durable = "true", autoDelete = "false"), 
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
			//人员参与学习项目
			if(e==WebReportEvent.STUDYGROUP_ENTER) {
				 
 				Employee oEmployee = session.find(Employee.class, p.getString("eid"));
 				StudyGroup sg = session.find(StudyGroup.class, p.getString("id"));
				
 				new StudyGroupWorkFlowInstance().initWF(session, dao, oEmployee, sg);
 				
			}else if(e==WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO || e==WebReportEvent.STUDYGROUP_EMPLOYEE_CONPLETEINFO) {//任务完成(课程任务完成、考试提交、问卷)
				//任务完成进入状态机
 				Employee oEmployee = session.find(Employee.class, p.getString("id"));
 				TrainBasic trainBasic = session.find(TrainBasic.class, p.getString("tid"));
				
 				new StudyGroupWorkFlowInstance().updateWF(session, dao, oEmployee, trainBasic);
 				
			}
			//全局人员更新
			else if (e == WebReportEvent.UPDATE_EMPLOYEE_INFO) {

				if(p.get("type")==null) {
					return;
				}
				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				//查询所有发布状态的学习项目
				List<StudyGroup> oList = session.createQuery("from StudyGroup as T where state=1").list();
				
				//查询学员的所有培训流程
				List<StudyGroupWorkFlowInstance> tfis=session.createQuery("from StudyGroupWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
				
				for (StudyGroup iter : oList) {
										
					if (p.getString("type").equals("addEmployee")) {

						if (iter.hasMember(oEmployee)){//包含新增的学员
							StudyGroupWorkFlowInstance stuWf = new StudyGroupWorkFlowInstance(iter,oEmployee);
 							dao.save(session, stuWf);
 							iter.getSgWfFlowInstances().add(stuWf);
 							if(stuWf.getCurNode() != null) {
 								stuWf.getCurNode().getCurrentWF().add(stuWf);
 								dao.update(session, stuWf.getCurNode());
 							}
							
						}
					} else if (p.getString("type").equals("updateEmployee")) {
						//更换部门
						List<StudyGroupWorkFlowInstance> oInstanceList=tfis.stream().filter(x->x.getOwner().equals(iter)).collect(Collectors.toList());
						if(iter.hasMember(oEmployee) && oInstanceList.size()==0) {
						 
							StudyGroupWorkFlowInstance stuWf = new StudyGroupWorkFlowInstance(iter,oEmployee);
 							dao.save(session, stuWf);
 							iter.getSgWfFlowInstances().add(stuWf);
 							if(stuWf.getCurNode() != null) {
 								stuWf.getCurNode().getCurrentWF().add(stuWf);
 								dao.update(session, stuWf.getCurNode());
 							}
						}
					} 
				}					
			}
			//体系发布
			else if(e == WebReportEvent.STUDYGROUP_PUBLIC) {
				
				String sgid =p.getString("id");
				StudyGroup sGroup =  session.find(StudyGroup.class,sgid); 
				if(sGroup == null || sGroup.getStudyGroupsRoundListInOrder().size() == 0) {
					return;
				}
				List<Employee>  allEmployeeData = sGroup.getEmployeeMemberList(session, dao, true);
				
				for(Employee employee: allEmployeeData ) {
					//查询人员是否有对应的流程
					List<StudyGroupWorkFlowInstance>  resultList= dao.findByHQL(session, "from StudyGroupWorkFlowInstance as S where S.oEmployee.id = '"+employee.getId()+"' and S.owner.id = '"+sgid+"' ", StudyGroupWorkFlowInstance.class);
					//人员流程不存在则新建学员流程
					if(resultList.isEmpty()) {
						StudyGroupWorkFlowInstance stuWf= new StudyGroupWorkFlowInstance(sGroup, employee);
						dao.save(session, stuWf);
						sGroup.getSgWfFlowInstances().add(stuWf);
						if(stuWf.getCurNode() != null) {
							stuWf.getCurNode().getCurrentWF().add(stuWf);
							dao.update(session, stuWf.getCurNode());
						}
					}
 				}
				
			}else if(e == WebReportEvent.UPDATEDEP ||
					e == WebReportEvent.UPDATEQUARTERS ||
					e == WebReportEvent.UPDATEQUARTERS
					) {//全局更新部门或职位
				//查询所有发布状态的学习项目
				List<StudyGroup> oList = session.createQuery("from StudyGroup as T where state=1 and (isClose is null or isClose = 0) and (isTemplate is null or isTemplate =0)").list();
								 
				String strid = p.getString("id");
				
				for (int i = 0;  i < oList.size(); i++) {
					StudyGroup sg =oList.get(i);
					
					if(sg.getIsClose())
						{
							continue;
						}
					for(MemberBasic Miter :sg.getCourseMemberListEx())
					{  
						if(Miter == null)
						{
							continue;
						}		
						if((Miter.getCompany()  != null && Miter.getCompany().getId().equals(strid))||
								(Miter.getDepartment()    != null && Miter.getDepartment().getId().equals(strid))||
								Miter.getQuarters()   != null && Miter.getQuarters().getId().equals(strid)

								){
							for(Employee employee : Miter.getEmployeeList()) {
								
								//查询学员的所有培训流程
								List<StudyGroupWorkFlowInstance> tfis=session.createQuery("from StudyGroupWorkFlowInstance where oEmployee=?0").setParameter(0, employee).list();
								List<StudyGroupWorkFlowInstance> oInstanceList=tfis.stream().filter(x->x.getOwner().equals(sg)).collect(Collectors.toList());

								
								if (oInstanceList == null || oInstanceList.size() == 0 ){//包含新增的学员
									StudyGroupWorkFlowInstance stuWf = new StudyGroupWorkFlowInstance(sg,employee);
									if(stuWf.getCurNode() != null) {
										dao.save(session, stuWf);
										sg.getSgWfFlowInstances().add(stuWf);
										stuWf.getCurNode().getCurrentWF().add(stuWf);	
										dao.update(session, stuWf.getCurNode());
									}
								}
 							}
							
						}

					}
				}
				
			}//学习项目学员更新
			else if (e == WebReportEvent.STUDYGROUP_UPDATE_USERS) {

				StudyGroup iter = session.find(StudyGroup.class, p.getString("id"));
	
				for(Employee  oEmployee : iter.getEmployeeMemberListex()) {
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
			}else if(e == WebReportEvent.STUDYGROUP_DELETE_MEMBER) {//删除成员

				String sid =p.getString("sid");
 				String eids =p.getString("eids");

				StudyGroup sGroup =  session.find(StudyGroup.class,sid);
				if(sGroup == null || eids == null) {
					return;
				}

				List<Employee> employeeList = new ArrayList<Employee>();
				JSONArray eidArr= JSONArray.parseArray(eids);
				for(int i= 0 ;i<eidArr.size() ; i++) {
					Employee user =  session.find(Employee.class,eidArr.get(i));
					employeeList.add(user);
				}				

				if (employeeList.size() > 0) {
					for (Employee employee : employeeList) {

						// 删除workflowInstance
						List<StudyGroupWorkFlowInstance> workflowInstanceList = dao.findByHQL(session,
								"from StudyGroupWorkFlowInstance as E where E.owner.id = \'" + sGroup.getId() + "\' and E.oEmployee.id = \'" + employee.getId() + "\'", StudyGroupWorkFlowInstance.class);
						if (workflowInstanceList.size() > 0) {
							Set<StudyGroupWorkFlowInstance> workflowInstanceSet = new HashSet<StudyGroupWorkFlowInstance>(workflowInstanceList);
							Iterator<StudyGroupWorkFlowInstance> workflowIter = workflowInstanceSet.iterator();
							while (workflowIter.hasNext()) {
								StudyGroupWorkFlowInstance workflowInstance = workflowIter.next();
								sGroup.getSgWfFlowInstances().remove(workflowInstance);
								//										dao.update(session, sGroup);

								if(workflowInstance.getCurNode() != null && workflowInstance.getCurNode().getCurrentWF() != null) {
									StudyGroupsRound round  =workflowInstance.getCurNode();
									round.getCurrentWF().remove(workflowInstance);
									dao.update(session, round);
								}

								workflowInstance.setOwner(null);
								workflowInstance.setCurNode(null);
								dao.delete(session, workflowInstance);
							}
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
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
			ep.printStackTrace();
			logger.error(ep.toString());
		}
	}

	/**异步转化模板消息队列
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener
	(bindings = @QueueBinding
				(
					value = @Queue(name="templateReceiver" , durable = "false", autoDelete = "false"), 
					exchange = @Exchange(value = "templateChangeExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.DIRECT),
					key = "templateKey"
				 ),
	 containerFactory="moreConsumerSimpleRabbitListenerContainerFactory"
	)
	@RabbitHandler
	public void changeTemplate(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ){
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		//WebReportEvent e = (WebReportEvent)p.get("event");
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
			
			JSONObject param = JSONObject.parseObject(this.redisStringUtil.get(p.getString("token")));
			
			GlobalInfo.updateThreadLocal(param);
			
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			
			JSONArray ids = JSONArray.parseArray(p.getString("ids"));
			if (ids != null && ids.size() > 0) {
				for (int i = 0; i < ids.size(); i++) {
					StudyGroup studyGroup = dao.findById(session,ids.getString(i), StudyGroup.class);
					StudyGroup c_studyGroup = studyGroup.copy(session, dao, false);
					c_studyGroup.setIsTemplate(true);
					c_studyGroup.setIsClose(false);
					c_studyGroup.setStartTimeTamp(null);
					c_studyGroup.setEndTimeTamp(null);
					c_studyGroup.setState(TrainState.nopublish);
					dao.save(session,c_studyGroup);
				}
			}
			
			try{
				
				transaction.commit();
			}catch (Exception ep) {
				
				transaction.rollback();
				logger.error("changeTemplate："+ep.toString());
			}
		} catch (Exception ep) {
			logger.error("changeTemplate："+ep.toString());
		}
	}

}
