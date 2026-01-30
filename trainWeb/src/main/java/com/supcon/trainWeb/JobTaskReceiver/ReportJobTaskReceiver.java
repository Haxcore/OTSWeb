package com.supcon.trainWeb.JobTaskReceiver;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseReportItem;
import com.supcon.trainWeb.Entity.ExamReportItem;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.InductionEntity.InductSystemNode;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.MemberReportItem;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainClassTask;
import com.supcon.trainWeb.Entity.TrainHistoryReportItem;
import com.supcon.trainWeb.Entity.TrainSystemExecuteNode;
import com.supcon.trainWeb.Entity.TrainSystemItem;
import com.supcon.trainWeb.Entity.TrainSystemWorkFlowInstance;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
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

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**RabbitMQ 报表、成员变更、等级培训 更新消息服务
 * @author liyiwei
 *
 */
@Component
public class ReportJobTaskReceiver{
	
	private final Logger logger = LoggerFactory.getLogger(ReportJobTaskReceiver.class);
	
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
	
	/**学习履历历史记录更新监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener
	(containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" ,  
	bindings = @QueueBinding
				(
					value = @Queue(name="TrainHistoryJobTaskReceiver" , durable = "true", autoDelete = "false",arguments = {}), 
					exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
				)
	)
	@RabbitHandler
	public void TrainHistoryJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		 
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			
			if (e == WebReportEvent.INIT) {
	
					List<TrainBasic> trains = dao.findByHQL(session, "from TrainBasic", TrainBasic.class);
					for (TrainBasic trainBasic : trains) {
	
						List<Employee> emps = trainBasic.getEmployeeMemberList(session, dao,null);
						for (int i = 0; i < emps.size(); i++) {
							
							
							Double score = 0d;
							Timestamp endTime = null;
							Long useTime = 0l;
							TrainHistoryReportItem tt = new TrainHistoryReportItem();
							Employee emp = emps.get(i);
							Object obj = dao.findCountByHQL(session, "from TrainHistoryReportItem where trainBasic.id=\'"+trainBasic.getId()+"\' and employee.id=\'"+emp.getId()+"\'");
							if(obj!=null) {
								tt=(TrainHistoryReportItem)obj;
								session.saveOrUpdate(tt);
								tt.update(session, dao);
								continue;
							}
							tt.setEmployee(emp);
							tt.setTrainBasic(trainBasic);
							tt.setScore(score);
							tt.setEndtime(endTime);
							tt.setUseTime(useTime);
							tt.setCompleteCheck(false);
							
							//成员未完成则不进行生成
							if(!trainBasic.updateTrainHistory(tt,emp)) {
								
								continue;
							}
							session.saveOrUpdate(tt);
							session.save(tt);
							tt.update(session, dao);

							
						}
					}
					
				
			} else if (e == WebReportEvent.UPDATREPORT) {
				
				TrainBasic trainBasic = dao.findById(session, p.getString("id"), TrainBasic.class);
				
				Employee emp = p.get("eId") != null ? dao.findById(session, p.getString("eId"), Employee.class): null;
				
				if(trainBasic.getIsClose()) {
					
					return;
				}
				
				String answerid=p.get("answerid")!=null?p.getString("answerid"):null;
				
				List<TrainHistoryReportItem> obj = new ArrayList<TrainHistoryReportItem>();
				if(emp==null) {
					
					obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0",TrainHistoryReportItem.class,trainBasic.getId());
				
				}else {
					if(answerid==null) {
						obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0 and employee.id=?1",TrainHistoryReportItem.class,trainBasic.getId(),emp.getId());
					}else {
						obj=dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=?0 and employee.id=?1 and answerid=?2",TrainHistoryReportItem.class,trainBasic.getId(),emp.getId(),answerid);
					}
					//提交任务
					if (obj == null||obj.size()==0) {
						
						obj=new ArrayList<TrainHistoryReportItem>();
						
						TrainHistoryReportItem tt=new TrainHistoryReportItem();
						
						tt.setDep_code(emp.getDepartment().getCode_path());
						
						tt.setDep_path(emp.getDepartment().getPath());
						
						tt.setEmployee(emp);
						
						tt.setTrainBasic(trainBasic);
						
						if(answerid!=null) {
							
							tt.setAnswerid(answerid);
						}
						obj.add(tt);
					}
				}
				//更新所有记录，入参传出子记录
				for (TrainHistoryReportItem th : obj) {
					
					th.update(session, dao);
	
				}	
			}
			try {
				transaction.commit();
				
			} catch (Exception ep) {
				
				transaction.rollback();
				logger.error(ep.getMessage());
				//塞回消息队列中
				//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
				return;
			}
			
		} catch (Exception ex) {
			//塞回消息队列中
			//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
			logger.error(ex.getMessage());
			return;
		} 
	}
	
	/**课程学习记录更新监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , 
			bindings = @QueueBinding(value = @Queue(name="CourseReportJobTaskReceiver"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",
			type = ExchangeTypes.FANOUT)))
 
	@RabbitHandler
	public void CourseReportJobTask(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		 
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
		
			if (e == WebReportEvent.INIT) {
	
				List<Course> oList = dao.findByHQL(session, "from Course as E ", Course.class);
	
				for (int i = 0; i < oList.size(); i++) {
					Course iter = oList.get(i);
					if (iter.getCourseReportItem() != null) {
						session.delete(iter.getCourseReportItem());
					}
					iter.setCourseReportItem(null);
					CourseReportItem item = new CourseReportItem();
					iter.setCourseReportItem(item);
					item.setCourse(iter);
					session.saveOrUpdate(item);
					session.save(iter);
					item.update(session, dao);
				}
				
			} else if (e == WebReportEvent.UPDATREPORT) {
				
				Course iter = dao.findById(session, p.getString("id"), Course.class);

				if (iter == null) {
					
					return;
				}
				
				if (iter.getCourseReportItem() == null) {
					
					CourseReportItem item = new CourseReportItem();
					
					iter.setCourseReportItem(item);
					
					item.setCourse(iter);

				}
				session.saveOrUpdate(iter.getCourseReportItem());
				
				iter.getCourseReportItem().update(session, dao);
			}
			try {
				transaction.commit();
				
			} catch (Exception ep) {
				
				transaction.rollback();
				//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error(ep.toString());
			}
		} catch (Exception ep) {
			
			//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			logger.error(ep.toString());
		}
	}
	
	/**汇总统计成员记录更新监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener
	(
		containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" ,
		bindings = @QueueBinding
		(
			value = @Queue(name="MemberReportJobTaskReceiver" , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
		)
	)
	@RabbitHandler
	public void MemberReportJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		 
		JSONObject p  = (JSONObject)paramMap.getPayload();
		WebReportEvent e = (WebReportEvent)p.get("event");
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
		
			if (e == WebReportEvent.INIT) {
	
				List<Course> courses=dao.findByHQL(session, "from Course where (isPart=false or ownerTrainClass!=null) and isTemplate=false", Course.class);
				for (int i = 0; i < courses.size(); i++) {
					Course iter = courses.get(i);
					
					List<Employee> oList = iter.getEmployeeMemberList(session,dao,null);//更新所有人员的报表信息，包括离职
					for (Employee c : oList) {
						List<MemberReportItem> items =dao.findByHQL(session, "from MemberReportItem where employee.id=\'"+c.getId()+"\' and course.id=\'"+iter.getId()+"\'", MemberReportItem.class);
						MemberReportItem item=new MemberReportItem();
						if (items.size()>0) {
							item=items.get(0);
						}else {
							item.setEmployee(c);
							item.setCourse(iter);
						}
						session.saveOrUpdate(item);
						item.update(session, dao);
					}
				}
			} else if (e == WebReportEvent.UPDATREPORT) {
				
				TrainBasic trainBasic=dao.findById(session,p.getString("id"), TrainBasic.class);
				
				TrainClass trainClass=null;
				
				Course course=null;
				
				if(trainBasic!=null) {
					
					if(trainBasic.getClass().equals(Course.class)){
						
						course=(Course)trainBasic;
						
						if(course.getIsTemplate()||(course.isPart()&&course.getOwnerTrainClass()==null&&course.getInductionSystemTrain()==null)) {
							return;
						}
						
					}else if(trainBasic.getClass().equals(TrainClass.class)){
						
						trainClass=(TrainClass)trainBasic;
					}
				}

				Employee emp=p.get("eid")!=null?dao.findById(session,p.getString("eid"), Employee.class):null;
				
				List<MemberReportItem> items =new ArrayList<MemberReportItem>();
				if(trainBasic==null || (course!=null && course.getIsClose()) || (trainClass!=null && trainClass.getIsClose())) {
					return;
				}
				//单人更新和全部更新
				if(emp!=null) {
					MemberReportItem item=new MemberReportItem();
					items=dao.findByHQL(session, "from MemberReportItem where employee.id=\'"+emp.getId()+"\' and course.id=\'"+course.getId()+"\'", MemberReportItem.class);
					if(items.size()>0) {
						item=items.get(0);
					}else {
						item.setCourse(course);
						item.setEmployee(emp);
					}
					item.update(session, dao);
				}else if(course!=null) {
				
					updateMemberReport(session,course);
						
				}else if(trainClass!=null) {
					
						List<TrainClassTask> cs=trainClass.getTrainClassTaskList();
						for (TrainClassTask c : cs) {
							if(c.getCourse()!=null) {
								updateMemberReport(session,c.getCourse());
							}
							
						}
				}
			}
			try {
				transaction.commit();
				
			} catch (Exception ep) {
				
				transaction.rollback();
				//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error(ep.toString());
			}
		} catch (Exception ep) {
			
			//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			logger.error(ep.toString());
		}
	}
	
	/**考试学习记录更新监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener
	(bindings = @QueueBinding
				(
					value = @Queue(name="ExamReportJobTaskReceiver" , durable = "true", autoDelete = "false"), 
					exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
				),
	 containerFactory="moreConsumerSimpleRabbitListenerContainerFactory"
	)
	@RabbitHandler
	public void ExamReportJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
		
			if (e == WebReportEvent.INIT) {
	
				List<Examination> oList = dao.findByHQL(session, "from Examination as E ", Examination.class);

				for (int i = 0; i < oList.size(); i++) {
					Examination iter = oList.get(i);
					if (iter.getExamReportItem() != null) {
						session.delete(iter.getExamReportItem());
					}
					iter.setExamReportItem(null);
					ExamReportItem item = new ExamReportItem();
					iter.setExamReportItem(item);
					item.setExamination(iter);
					session.saveOrUpdate(item);
					session.save(iter);
					item.update(session, dao);
				}
				
			} else if (e == WebReportEvent.UPDATREPORT) {
				
				Examination iter = dao.findById(session, p.getString("id"), Examination.class);

				if (iter == null) {
					return;
				}
				if(iter.getIsClose())
				{
					return;
				}
				if (iter.getExamReportItem() == null) {
					ExamReportItem item = new ExamReportItem();
					iter.setExamReportItem(item);
					item.setExamination(iter);

				}
				session.saveOrUpdate(iter.getExamReportItem());
				iter.getExamReportItem().update(session, dao);
			}
			try {
				transaction.commit();
				
				
			} catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error(ep.toString());
			}
		} catch (Exception ep) {
			
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			logger.error(ep.toString());
		}
	}
	
	/**成员修改监听
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener
	(bindings = @QueueBinding
				(
					value = @Queue(name="TrainMemChangeJobTaskReceiver" , durable = "true", autoDelete = "false"), 
					exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
				),
	 containerFactory="moreConsumerSimpleRabbitListenerContainerFactory"
	)
	@RabbitHandler
	public void TrainMemChangeJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			if (e == WebReportEvent.UPDATEDEP||
				e == WebReportEvent.UPDATEQUARTERS ||
				e == WebReportEvent.UPDATEEMPLOYESTATE) {

				Transaction transaction = session.beginTransaction();
	
				boolean beneedupdate = false;
				List<TrainBasic> oList = dao.findByHQL(session, "from TrainBasic as E ", TrainBasic.class);
				 
				String strid = p.getString("id");
				
				for (int i = 0;  i < oList.size(); i++) {
					
					if(oList.get(i).getIsClose())
					{
						continue;
					}
					for(MemberBasic Miter :oList.get(i).getCourseMemberListEx())
					{  
						if(Miter == null)
						{
							continue;
						}		
						if((Miter.getCompany()  != null && Miter.getCompany().getId().equals(strid))||
								(Miter.getQuarters()   != null && Miter.getQuarters().getId().equals(strid))||
								(Miter.getDepartment()    != null && Miter.getDepartment().getId().equals(strid))||
								(Miter.getEmployee()    != null && Miter.getEmployee().getId().equals(strid))
								)
						{
							JSONObject param = new JSONObject();
							param.put("id", oList.get(i).getId());
							
							TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
							beneedupdate = true;
						}
	
					}
				}
				try{
					
					if(beneedupdate){
						transaction.commit(); //不能去掉，不是废代码
					}
					
				}catch (Exception ep) {
					
					transaction.rollback();
					//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
					logger.error(ep.toString());
					return;
				}
				
			}	
		} catch (Exception ep) {
			
			//channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			logger.error(ep.toString());
			return;
		}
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
					value = @Queue(name="TrainSystemJobTaskReceiver" , durable = "true", autoDelete = "false"), 
					exchange = @Exchange(value = "ReportExchange", durable = "true", autoDelete = "false",type = ExchangeTypes.FANOUT)
				),
	 containerFactory="moreConsumerSimpleRabbitListenerContainerFactory"
	)
	@RabbitHandler
	public void TrainSystemJobTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {
		
		JSONObject p  = (JSONObject)paramMap.getPayload();
		
		WebReportEvent e = (WebReportEvent)p.get("event");
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
		
		try (Session session = dao.openSession()) {
			
			Transaction transaction = session.beginTransaction();
			//任务完成
			if(e==WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO) {
				//任务完成进入状态机
				logger.warn(LangHelper.getMessage("x_0220"));
				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				//传入间隔时间参数--完成时间
				List<TrainSystemWorkFlowInstance> oInstanceList =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
				//判断是否完成培训
				for (TrainSystemWorkFlowInstance Titer : oInstanceList) {
					if(Titer.isCompletion(session,dao,oEmployee.getId())) {
						Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
						if (Titer.getCurNode() == null) {
							session.delete(Titer);
						} else {
							dao.saveOrUpdate(session, Titer);
						}
					}	
				}	
			}
			//人员更新
			else if (e == WebReportEvent.UPDATE_EMPLOYEE_INFO) {

				logger.warn(LangHelper.getMessage("x_0221"));
				if(p.get("type")==null) {
					return;
				}
				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				List<TrainSystemItem> oList = session.createQuery("from TrainSystemItem as T where openState=1").list();
				List<TrainSystemWorkFlowInstance> tfis=session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
				//入职、换岗、任务完成
				for (TrainSystemItem iter : oList) {
					
					System.out.println(iter.getName() + "   " + iter.getoStart().getWfVersion());
					
					if (p.getString("type").equals("addEmployee")) {

						if (iter.contains(oEmployee)){
							 
							{
								TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
								instance.initState(oEmployee,session,dao);
								instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
								if (instance.getCurNode() != null) {
									dao.saveOrUpdate(session, instance);
								}else {
									dao.delete(session,instance);
								}
							}
						}
					} else if (p.getString("type").equals("updateEmployee")) {
						//更换部门--考虑无状态机存在情况
						//进行内部操作-清空记录、当前节点记录无效化、根据设计切换培训状态等
						List<TrainSystemWorkFlowInstance> oInstanceList=tfis.stream().filter(x->x.getStartNode().equals(iter.getoStart())).collect(Collectors.toList());
						if(oInstanceList.size()==0) {
						 
							{
								TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
								instance.initState(oEmployee,session,dao);
								instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
								if (instance.getCurNode() != null) {
									dao.saveOrUpdate(session, instance);
								}else {
									dao.delete(session,instance);
								}
							}
						}else {
							for (TrainSystemWorkFlowInstance Titer : oInstanceList) {

								Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
								if (Titer.getCurNode() == null) {
									session.delete(Titer);
								} else {
									dao.saveOrUpdate(session, Titer);
								}
							}
						}
					} 
				}
				//同时遍历旧状态机
				if (p.getString("type").equals("updateEmployee")) {
					//获取未关联的状态机
					tfis.removeIf(x->oList.stream().anyMatch(q->q.getoStart().equals(x.getStartNode())));
					for (TrainSystemWorkFlowInstance Titer : tfis) {

						Titer.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
						if (Titer.getCurNode() == null) {
							session.delete(Titer);
						} else {
							dao.saveOrUpdate(session, Titer);
						}
					}
				}
					
			}
			//体系发布
			else if(e == WebReportEvent.TRAINSYSTEM_PUBLIC) {
				
				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				logger.warn(LangHelper.getMessage("x_0222") + "、" + LangHelper.getMessage("x_0223"));
				TrainSystemItem iter= session.find(TrainSystemItem.class, p.getString("tid"));
				//学员已经在此流程,且流程版本未变动,则不进行新建操作
				List<TrainSystemWorkFlowInstance> exsits=session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0 and startNode=?1").setParameter(0, oEmployee).setParameter(1, iter.getoStart()).list();
				//后续绑定start不需要获取根节点
				TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance();
				if(exsits.size()>0) {
					for (TrainSystemWorkFlowInstance ti : exsits) {
						instance=ti;
						break;
					}
				}else {
					instance=new TrainSystemWorkFlowInstance(iter.getoStart(),oEmployee);
					instance.initState(oEmployee,session,dao);
				}
				instance.setoEmployee(oEmployee);
				instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);

				if (instance.getCurNode() != null) {
					dao.saveOrUpdate(session, instance);
				}else {
					dao.delete(session,instance);
				}
			}
			//任务发布事件
			else if(e == WebReportEvent.TRAININDUCTIONSYSTEM_PUBLIC) {
				
				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				System.out.println(LangHelper.getMessage("x_0224") + oEmployee.getName());
				InductSystemNode iter= session.find(InductSystemNode.class, p.getString("tid"));
				//任务发布事件
				List<TrainSystemWorkFlowInstance> tfi =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
				List<TrainSystemExecuteNode> ten =session.createQuery("from TrainSystemExecuteNode where contentNode=?0").setParameter(0, iter).list();
				
				//执行动作向上递归出该执行任务
				for (TrainSystemWorkFlowInstance it : tfi) {
					
					for (TrainSystemExecuteNode tn : ten) {
						//若状态机当前节点为tn则进行执行动作
						if(it.getCurNode().equals(tn)) {
							//当前节点更新，不进行状态切换
							System.out.println(LangHelper.getMessage("x_0225"));
							it.update(redisStringUtil,session, dao, p, oEmployee.getId());
						}
					}
					dao.saveOrUpdate(session, it);
				}
			}//任务过期事件
			else if(e == WebReportEvent.TRAININDUCTIONSYSTEM_Validate) {

				Employee oEmployee = session.find(Employee.class, p.getString("id"));
				logger.error(LangHelper.getMessage("x_0227"));
				List<TrainSystemItem> tis = session.createQuery("from TrainSystemItem").list();
				List<TrainSystemWorkFlowInstance> tfi =session.createQuery("from TrainSystemWorkFlowInstance where oEmployee=?0").setParameter(0, oEmployee).list();
				for (TrainSystemItem ti : tis) {
					//当前培训体系成员状态机不存在且在分配范围内--新建状态机
					if(tfi.stream().filter(x->x.getStartNode().equals(ti.getoStart())).count()==0) {
						if (ti.contains(oEmployee)) {
							
							TrainSystemWorkFlowInstance instance = new TrainSystemWorkFlowInstance(ti.getoStart(),oEmployee);
							instance.initState(oEmployee,session,dao);
							instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
							
							if (instance.getCurNode() != null) {
								dao.saveOrUpdate(session, instance);
							}else {
								dao.delete(session,instance);
							}
						}
					}
				}
				//执行已存在的状态机
				for (TrainSystemWorkFlowInstance instance : tfi) {
					instance.execute(redisStringUtil,session, dao, p, oEmployee.getId(), null);
					if (instance.getCurNode() != null) {
						dao.saveOrUpdate(session, instance);
					}else {
						dao.delete(session,instance);
					}
				}
			}
			try{

				transaction.commit();
				
			}catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error("trainSystemCommitError："+ep.toString());
			}
		} catch (Exception ep) {
			logger.error("trainSystemError："+ep.toString());
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
			ep.printStackTrace();
			logger.error(ep.toString());
		}
	}
	
	//更新汇总报表成员记录数据
	private void updateMemberReport(Session session,Course course) {
		List<MemberReportItem> items =new ArrayList<MemberReportItem>();
		List<Employee> em=course.getEmployeeMemberList(session, dao,null);//更新所有人员的报表信息，包括离职
		items=dao.findByHQL(session, "from MemberReportItem where course.id=\'"+course.getId()+"\'", MemberReportItem.class);
		for (Employee employee : em) {
			List<MemberReportItem> its=new ArrayList<MemberReportItem>();
			for (MemberReportItem mt : items) {
				if(mt.getEmployee().equals(employee)) {
					its.add(mt);
					mt.update(session, dao);
					break;
				}
			}
			if(its.size()==0) {
				MemberReportItem it=new MemberReportItem();
				it.setEmployee(employee);
				it.setCourse(course);
				session.saveOrUpdate(it);
				session.save(it);
				it.update(session, dao);
			}
		}
	    for (int i = items.size()-1; i >=0;i--) {
	    	
			if(!em.contains(items.get(i).getEmployee())) {
				dao.delete(session, items.get(i));
			}
		}
	}
}
