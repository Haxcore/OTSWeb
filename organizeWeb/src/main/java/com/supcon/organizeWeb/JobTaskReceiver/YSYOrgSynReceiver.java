package com.supcon.organizeWeb.JobTaskReceiver;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.HttpsRequestUtils;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.CompanyOrg;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeePendingSet;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PositionItem;
import com.supcon.organizeEntity.PositionType;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.SaasApplication;
import com.supcon.organizeEntity.VisitorCompany;
import com.supcon.organizeEntity.WorkOutItem;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYOrgnize;
import com.supcon.organizeEntity.mainDataSync.SAAS.WsSaasCompany;
import com.supcon.organizeEntity.mainDataSync.SAAS.WsSaasEntity;
import com.supcon.organizeEntity.mainDataSync.SINOPEC.WsSinopecDepart;
import com.supcon.organizeEntity.mainDataSync.SINOPEC.WsSinopecEntity;
import com.supcon.organizeEntity.mainDataSync.YSY.WsYSYDepart;
import com.supcon.organizeEntity.mainDataSync.YSY.WsYSYEntity;
import com.supcon.organizeWeb.JobTask.Impl.YSYSynOrgTask;
import com.supcon.organizeWeb.server.OrganizeServer;

/**
 * RabbitMQ易思云人员、公司同步消息处理
 * 
 * @author chenzhuo
 * @version 20250224
 *
 */
@Component
public class YSYOrgSynReceiver {

	private final Logger logger = LogManager.getLogger(YSYOrgSynReceiver.class);

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private OrganizeServer organizeServer;

	public static String exchangeName = "ysyOrgSynExchange";
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	
	public static String determined_position_item_id ="OS_PSI_ID";//待定职务ID
	public static String determined_position_item_code ="OS_PSI";//待定职务编码
	
	public static String determined_quarter_id ="OS_QUA_ID";//待定职位ID
	public static String determined_quarter_code ="OS_QUA";//待定职位编码
	
	 
	/**
	 * 消费者接口--循环发送回调信息直到获取消息确认
	 * 
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
			bindings = @QueueBinding(value = @Queue(name = "ysyOrgSynExchange", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "ysyOrgSynExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void process(org.springframework.messaging.Message<Map<String, Object>> paramMap,
			Message message, Channel channel) throws Exception {

		try (Session oSession = dao.openSession()) {
			
			Transaction transaction = oSession.beginTransaction();
			
			JSONObject p = (JSONObject) paramMap.getPayload();
			
			EventType e = (EventType)p.get("event");
			
			//传递过来的需要同步的数据
			String paramArr = p.get("param") != null ? p.getString("param") : "";
			
			if(e.getValue().equals(EventType.ORGUNIT_MODIFIED.toString())) {//同步部门

				JSONArray orgArr = JSONArray.parseArray(paramArr);
				if(orgArr == null){
					return ;
				}

				//根节点
				Department rootDep=dao.findByHQL(oSession,"from Department as D where  D.class=Department and  D.parent is null and (D.deleted = 0 or D.deleted is null)",Department.class).get(0);
				Quarters defaultQuarterItem = dao.findById(oSession,organizeServer.determined_quarter_id, Quarters.class);
				
				for(int i = 0 ; i < orgArr.size() ; i++){

					JSONObject org = orgArr.getJSONObject(i);

					WsYSYDepart param=JSONObject.parseObject(org.toJSONString(),WsYSYDepart.class);					

					Department dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getCode());

					//构造部门的基本属性
					dp=param.createDepartment(dp);

					//原父级目录
					Department oldParent=dp.getParent();
					//获取上级部门
					Department parent= null;

					if(param.getFatherCode() != null){
						parent = dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getFatherCode());

						if(parent == null) {//未找到父节点，则添加到根节点目录下
							parent =rootDep;
						}

						dp.setParent(parent);
						//更新部门排序关系
						if(dp.getId()==null || !parent.getChildrenList().contains(dp)) {

							if(oldParent  !=null  &&  !oldParent.equals(parent)) {
								oldParent.getChildrenList().remove(dp);
								dao.update(oSession, oldParent);
							}
							parent.getChildrenList().add(dp);
						}

						dao.saveOrUpdate(oSession, dp);
						dao.update(oSession, parent);
						
						//部门不存在该职位，则新增该职位
						if(!dp.getWorkOutItemMap().containsKey(defaultQuarterItem.getId())) {

							WorkOutItem oItem = new WorkOutItem();

							oItem.setoQuarters(defaultQuarterItem);

							oItem.setNumber(100);

							oItem.setPrimary(false);

							oItem.setParent(dp);

							dao.save(oSession,oItem);

							dp.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
						}

					}else{//父节点为空，说明当前节点为根节点
						dp=param.createDepartment(rootDep);
						dao.saveOrUpdate(oSession, dp);
					}				
					
				}		 
				
			}else if(e.getValue().equals(EventType.ACCOUNT_MODIFIED.toString())) {//同步人员
				
				JSONArray userArr = JSONArray.parseArray(paramArr);
				if(userArr == null){
					return ;
				}
				//根节点
				Department rootDep=dao.findByHQL(oSession,"from Department as D where  D.class=Department and  D.parent is null and (D.deleted = 0 or D.deleted is null)",Department.class).get(0);
				Quarters defaultQuarterItem = dao.findById(oSession,organizeServer.determined_quarter_id, Quarters.class);
				JSONArray employeesToUpdate = new JSONArray();
				
				for(int i = 0 ; i < userArr.size() ; i++){
					


					JSONObject userObj = userArr.getJSONObject(i);
					WsYSYEntity param=JSONObject.parseObject(userObj.toJSONString(),WsYSYEntity.class);				

					//查询用户对应的部门
					Department dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getDepartCode());
					if(dp == null) {
						dp = rootDep;
					}

//					Employee employee=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.clerkcode =?0) and (E.deleted = 0 or E.deleted is null)",Employee.class,param.getUserId());
//					if(employee == null){
//						//旧数据用户编码和参数中的账号名匹配
//						employee=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.code =?0) and (E.deleted = 0 or E.deleted is null)",Employee.class,param.getUsername());
//					}
					
					Employee employee = dao.findByPrimaryParamater(oSession,
						    "from Employee as E where (E.clerkcode = ?0 OR E.code = ?1) and (E.deleted = 0 or E.deleted is null)",
						    Employee.class, param.getUserId(), param.getUsername());

					boolean add  = employee == null;

					employee=param.createEmployee(employee);

//					dao.saveOrUpdate(oSession, employee);

					if (add){
						employee.setQuarters(defaultQuarterItem);
					}

					employeesToUpdate.add(employee);

					employee.setDepartment(dp);

				}
				
				 // 提交最后一批数据
	            for (int j=0; j< employeesToUpdate.size();j++) {
	            	Employee emp =(Employee) employeesToUpdate.get(j);
	                dao.saveOrUpdate(oSession, emp);
	                
	                //做用户名重复性检测
	                boolean needCheckUsername = true;

	                String hqlStr="select count(*) from Employee as E where  E.class= Employee and  (E.userName=\'"+emp.getUserName()+"\' ) and E.id !=\'" + emp.getId()+"\'";
	                if( Integer.parseInt (dao.findCountByHQL(oSession,hqlStr).toString() ) ==  0) {
	                	needCheckUsername =false;
	                }

	                if(needCheckUsername) {
	                	int strIndex = 1;
	                	String hqlEMPStr="";
	                	String orgNewName = emp.getUserName();
	                	String strNewName = "";
	                	while(true)
	                	{
	                		strNewName = orgNewName + (strIndex++);
	                		hqlEMPStr="select count(*) from Employee as E where  E.class= Employee and  (E.userName=\'"+strNewName	+"\' ) and E.id !=\'" + emp.getId()+"\'";
	                		if( Integer.parseInt (dao.findCountByHQL(oSession,hqlEMPStr).toString() )==0) {
	                			break;
	                		}
	                	}

	                	emp.setUserName(strNewName);
	                }   
	            }
				
			}
			
			try{
				transaction.commit();
			}catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
				logger.error("YSYOrgSynReceiver error :"+ep.getMessage());
			}
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

 		}catch (Exception e) {
			e.printStackTrace();
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			logger.error("YSYOrgSynReceiver error :"+e.getMessage());
		}		
	}
	
}
