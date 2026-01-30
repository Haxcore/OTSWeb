package com.supcon.organizeWeb.JobTaskReceiver;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeePendingSet;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.PositionItem;
import com.supcon.organizeEntity.PositionType;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.WorkOutItem;
import com.supcon.organizeEntity.mainDataSync.HSGY.WsHSGYOrgnize;
import com.supcon.organizeEntity.mainDataSync.SINOPEC.WsSinopecDepart;
import com.supcon.organizeEntity.mainDataSync.SINOPEC.WsSinopecEntity;
import com.supcon.organizeWeb.server.OrganizeServer;

/**
 * RabbitMQ 海南炼化现场人员、组织同步消息处理
 * 
 * @author chenzhuo
 * @version 20230907
 *
 */
@Component
public class SinopecOrgSynReceiver {

	private final Logger logger = LogManager.getLogger(SinopecOrgSynReceiver.class);

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private OrganizeServer organizeServer;

	public static String exchangeName = "sinpecORGSynExchange";
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	public static String sinopec_position_item_manage_id ="OS_MGN_PSI_ID";//管理职务ID
	public static String sinopec_position_item_manage_code ="OS_MGN_PSI";//管理职务编码
	
	public static String sinopec_position_item_profession_id ="OS_PRO_PSI_ID";//专业技术职务ID
	public static String sinopec_position_item_profession_code ="OS_PRO_PSI";//专业技术职务编码
	
	public static String sinopec_position_item_operator_id ="OS_OPR_PSI_ID";//技能操作ID
	public static String sinopec_position_item_operator_code ="OS_OPR_PSI";//技能操作编码
	/**
	 * 消费者接口--循环发送回调信息直到获取消息确认
	 * 
	 * @param paramMap
	 * @param message
	 * @param channel
	 * @throws Exception
	 */
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
			bindings = @QueueBinding(value = @Queue(name = "sinpecORGSynExchange", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "sinpecORGSynExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void process(org.springframework.messaging.Message<Map<String, Object>> paramMap,
			Message message, Channel channel) throws Exception {

		try (Session oSession = dao.openSession()) {
			
			Transaction transaction = oSession.beginTransaction();
			
			JSONObject p = (JSONObject) paramMap.getPayload();
			
			EventType e = (EventType)p.get("event");
			
			String msg = p.get("param") != null ? p.getString("param") : "";
			
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

			
			if(e.getValue().equals(EventType.ACCOUNT_CREATED.toString()) 
					|| e.getValue().equals(EventType.ACCOUNT_MODIFIED.toString())) {//应用账号创建、修改，可能涉及到传递过来的是用户编号，要对所有编号的应用账户进行处理
				WsSinopecEntity param=JSONObject.parseObject(msg,WsSinopecEntity.class);				

				//判定职务是否存在
				PositionType rootType =dao.findById(oSession,PositionType.RootId,PositionType.class);
				PositionItem positionItem =null;//职务
				String  spLevel = param.getSpemployeelevel();
				if(StringUtils.isEmpty(spLevel)) {
					spLevel="1";
				}
				if(spLevel.equals("1")) {//管理序列
					positionItem = dao.findById(oSession,sinopec_position_item_manage_id,PositionItem.class);
					if(positionItem == null) {
						positionItem =new PositionItem();
						positionItem.setCode(sinopec_position_item_manage_code);
						positionItem.setName(LangHelper.getMessage("z_0760"));
						positionItem.setId(sinopec_position_item_manage_id);
						dao.save(oSession,positionItem);
						rootType.getItemSet().add(positionItem);
						positionItem.setOwnerType(rootType);
					}

				}else if(spLevel.equals("2")) {//专业技术序列 
					positionItem = dao.findById(oSession,sinopec_position_item_profession_id,PositionItem.class);
					if(positionItem == null) {
						positionItem =new PositionItem();
						positionItem.setCode(sinopec_position_item_profession_code);
						positionItem.setName(LangHelper.getMessage("z_0761"));
						positionItem.setId(sinopec_position_item_profession_id);
						dao.save(oSession,positionItem);
						rootType.getItemSet().add(positionItem);
						positionItem.setOwnerType(rootType);
					}

				}else if(spLevel.equals("3")) {//技能操作序列
					positionItem = dao.findById(oSession,sinopec_position_item_operator_id,PositionItem.class);
					if(positionItem == null) {
						positionItem =new PositionItem();
						positionItem.setCode(sinopec_position_item_operator_code);
						positionItem.setName(LangHelper.getMessage("z_0762"));
						positionItem.setId(sinopec_position_item_operator_id);
						dao.save(oSession,positionItem);
						rootType.getItemSet().add(positionItem);
						positionItem.setOwnerType(rootType);
					}
				}
				
				//判定部门是否存在				
				//根节点
				Department rootDep=dao.findByHQL(oSession,"from Department as D where  D.class=Department and  D.parent is null and (D.deleted = 0 or D.deleted is null)",Department.class).get(0);
				
				//增量同步判断是否存在，进行转岗等关联操作
				Department dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getDepartCode());
 	
				if(dp == null) {
					//构造部门的基本属性
					dp=new Department();
					dp.setCode(param.getDepartCode());
					dp.setName(param.getDepartmentnumber());
				}
				Department oldParent=dp.getParent();
				
				//获取上级部门全路径，部门不存在则新增
				JSONArray  allDepArr = param.geAllParentDepArr();
				//获取上级部门
				Department parent= null;
				if(allDepArr.size() == 0) {//没有父节点，则直接在根节点下添加该部门
					parent=rootDep;
				}else {
					Department lastParent = rootDep;
					for(int j= 0 ;j<allDepArr.size();j++) {
						JSONObject obj = allDepArr.getJSONObject(j);
						//获取上级部门
						Department current=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,obj.getString("code"));
						if(current == null) {
							current =new Department();
							current.setCode(obj.getString("code"));
							current.setName(obj.getString("name"));
							current.setParent(lastParent);
							lastParent.getChildrenList().add(current);
							dao.save(oSession, current);
							dao.update(oSession, lastParent);
							
						}
						lastParent=current;
					}
					//获取上级部门
					parent=lastParent;
				}
				if(parent == null) {
					return;
				}
						
				dp.setParent(parent);
				//更新部门排序关系
				if(dp.getId()==null||!parent.getChildrenList().contains(dp)) {

					if(oldParent!=null&&!oldParent.equals(parent)) {
						oldParent.getChildrenList().remove(dp);
						dao.update(oSession, oldParent);
					}
					parent.getChildrenList().add(dp);
				}
				dao.saveOrUpdate(oSession, dp);
				dao.update(oSession, parent);
			 	 


				Quarters quarterItem=null;

				if(param.getPostCode()!=null) {

					quarterItem = dao.findByPrimaryParamater(oSession, "from Quarters where code=?0 and (isDel = 0 or isDel is null)",Quarters.class,param.getPostCode());
				}
				
				if(quarterItem==null) {
					//加入到默认岗位中
					if(StringUtils.isEmpty(param.getSppositionnumber())) {//未给出岗位名称或编号
						quarterItem = dao.findById(oSession,organizeServer.determined_quarter_id, Quarters.class);

					}else {
						quarterItem=new Quarters();
						quarterItem.setCode(param.getSppositionnumber());
						quarterItem.setName(param.getSppositionname());
						dao.save(oSession, quarterItem);
					}

				}		
				
				
				if(!quarterItem.getId().equals(organizeServer.determined_quarter_id) && 
						!positionItem.getQuartersSet().contains(quarterItem)) {
					quarterItem.setoPosition(positionItem);
				}
				
				if(!dp.getWorkOutItemMap().containsKey(quarterItem.getId())) {

					WorkOutItem oItem = new WorkOutItem();

					oItem.setoQuarters(quarterItem);

					oItem.setNumber(100);

					oItem.setPrimary(false);

					oItem.setParent(dp);

					dp.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);

					dao.save(oSession,oItem);
				}
				

				Employee employee=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.clerkcode =?0) and (E.deleted = 0 or E.deleted is null)",Employee.class,param.getCode());

				employee=param.createEmployee(employee);
				
				dao.saveOrUpdate(oSession, employee);

				Quarters old= employee.getQuarters();

				
				employee.setQuarters(quarterItem);
				
				employee.getQuarters().getEmployeeMapAll().add(employee);
				

				if(old != null && !old.getId().equals(employee.getQuarters().getId()))
				{
					this.organizeServer.getMediator().updateQuarters(oSession,old.getId() );
					this.organizeServer.getMediator().updateQuarters(oSession,employee.getQuarters().getId());
					
					old.getEmployeeMapAll().remove(employee);
					employee.getQuarters().getEmployeeMapAll().add(employee);
					dao.update(oSession, old);
 					
				}

				employee.setDepartment(dp);
				
				//可能会有统一用户会多个主账号，导致人员code系统，这里进行code的检测和赋值
				boolean needCheckCode = true;
				if(StringUtils.isNotBlank( employee.getCode() )) {
					String hqlStr="select count(*) from Employee as E where  E.class= Employee and  (E.code=\'"+employee.getCode()	+"\' ) and E.id !=\'" + employee.getId()+"\'";
					if( Integer.parseInt (dao.findCountByHQL(oSession,hqlStr).toString() ) ==  0) {
						needCheckCode =false;
					}
				}
				
				if(needCheckCode)
				{
		  			int nCount   =Integer.parseInt ( dao.findCountByHQL(oSession,"select count(*) from Employee as E ").toString());

					String strNewCode = "";
					String hqlStr="";
					while(true)
					{ 
						Map<String,String> map=new HashMap<String,String> ();
						map.put("no",String.valueOf(nCount));
						strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.EmployeeCode,map,dao,oSession);
						hqlStr="select count(*) from Employee as E where  E.class= Employee and  (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + employee.getId()+"\'";

						if( Integer.parseInt (dao.findCountByHQL(oSession,hqlStr).toString() )==0) {

							break;
						}
						else
						{
							nCount++;
						}
					}

					employee.setCode(strNewCode);
				}
				

				if (e.getValue().equals(EventType.ACCOUNT_CREATED.toString())){
					//关联人员与EmployeePendingSet类
					EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();

					newEmpPendingSet.setEmployee(employee);

					dao.save(oSession,newEmpPendingSet);
				}

				synLogDesc(e,msg,true,"");
			}else if (e.getValue().equals(EventType.ACCOUNT_DISABLED.toString()) 
					|| e.getValue().equals(EventType.ACCOUNT_ENABLED.toString())) {//应用账号启用、禁用,可能涉及到传递过来的是用户编号，要对所有编号的应用账户进行处理
				
				WsSinopecEntity param=JSONObject.parseObject(msg,WsSinopecEntity.class);

				Employee oEmployee = dao.findByPrimaryParamater(oSession, "from Employee where clerkcode=?0 and (deleted = 0 or deleted is null)",Employee.class,param.getAccount_uid());
					
				if(oEmployee == null) {
					return;
				}
				this.organizeServer.getMediator().updateDepart(oSession,oEmployee.getDepartment().getId());
				if(oEmployee.getQuarters() != null)
				{
					this.organizeServer.getMediator().updateQuarters(oSession,oEmployee.getQuarters().getId());
				}

				this.organizeServer.getMediator().updateEmployeeNsate(oSession, oEmployee.getId());
				
				oEmployee.setnState(e.getValue().equals(EventType.ACCOUNT_DISABLED.toString()) ? EmployeeState.LEAVE: EmployeeState.WORK);
				dao.update(oSession, oEmployee);
				synLogDesc(e,msg,true,"");
				
			}else if (e.getValue().equals(EventType.ACCOUNT_DELETED.toString())) {//应用账号删除
				WsSinopecEntity param=JSONObject.parseObject(msg,WsSinopecEntity.class);

				Employee oEmployee = dao.findByPrimaryParamater(oSession, "from Employee where clerkcode=?0 and (deleted = 0 or deleted is null)",Employee.class,param.getAccount_uid());
					
				if(oEmployee == null) {
					return;
				}
				
				this.organizeServer.getMediator().updateDepart(oSession,oEmployee.getDepartment().getId());
				if(oEmployee.getQuarters() != null)
				{
					this.organizeServer.getMediator().updateQuarters(oSession,oEmployee.getQuarters().getId());
				}
				this.organizeServer.getMediator().deleteLogItem(oSession,oEmployee.getId());

				this.organizeServer.getMediator().updateEmployeeNsate(oSession, oEmployee.getId());
				
				if (oEmployee.getQuarters() != null ){
					oEmployee.getQuarters().getEmployeeMapAll().remove(oEmployee);
					dao.update(oSession, oEmployee.getQuarters());
				}
				
				if (oEmployee.getDepartment() != null) {
					oEmployee.getDepartment().getEmployeeAllList().remove(oEmployee);
					dao.update(oSession, oEmployee.getDepartment());
				}
				oEmployee.setDepartment(null);
				oEmployee.setQuarters(null);
				oEmployee.setUserName("");
				oEmployee.setCode("");
				oEmployee.setClerkcode("");
				oEmployee.setClerkNumber("");
				oEmployee.setDeleted(true);
				dao.update(oSession, oEmployee);
				//删除人员待办单据
				dao.delete(oSession,oEmployee.getEmployeePendingSet(dao, oSession));
				synLogDesc(e,msg,true,"");
			}else if (e.getValue().equals(EventType.ORGUNIT_CREATED.toString()) || e.getValue().equals(EventType.ORGUNIT_MODIFIED.toString())) {//组织机构创建或者修改
				
				//根节点
				Department rootDep=dao.findByHQL(oSession,"from Department as D where  D.class=Department and  D.parent is null and (D.deleted = 0 or D.deleted is null)",Department.class).get(0);
				
				WsSinopecDepart param=JSONObject.parseObject(msg,WsSinopecDepart.class);

				Department dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getCode());
	
				//构造部门的基本属性
				dp=param.createDepartment(dp);

				Department oldParent=dp.getParent();
				
				//获取上级部门全路径，部门不存在则新增
				JSONArray  allDepArr = param.geAllParentDepArr();
				//获取上级部门
				Department parent= null;
				if(allDepArr.size() == 0) {//没有父节点，则直接在根节点下添加该部门
					parent=rootDep;
				}else {
					Department lastParent = rootDep;
					for(int j= 0 ;j<allDepArr.size();j++) {
						JSONObject obj = allDepArr.getJSONObject(j);
						//获取上级部门
						Department current=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,obj.getString("code"));
						if(current == null) {
							current =new Department();
							current.setCode(obj.getString("code"));
							current.setName(obj.getString("name"));
							current.setParent(lastParent);
							lastParent.getChildrenList().add(current);
							dao.save(oSession, current);
							dao.update(oSession, lastParent);
							
						}
						lastParent=current;
					}
					//获取上级部门
					parent=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getFatherCode());
				}
				if(parent == null) {
					return;
				}
						
				dp.setParent(parent);
				//更新部门排序关系
				if(dp.getId()==null||!parent.getChildrenList().contains(dp)) {

					if(oldParent!=null&&!oldParent.equals(parent)) {
						oldParent.getChildrenList().remove(dp);
						dao.update(oSession, oldParent);
					}
					parent.getChildrenList().add(dp);
				}
				dao.saveOrUpdate(oSession, dp);
				dao.update(oSession, parent);
				synLogDesc(e,msg,true,"");
			}else if (e.getValue().equals(EventType.ORGUNIT_DELETED.toString())) {//组织机构删除
				WsSinopecDepart param=JSONObject.parseObject(msg,WsSinopecDepart.class);

				Department oDepartment=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getCode());
	
				if(oDepartment == null) {
					return;
				}
				
				if(oDepartment !=null ) {
					if(oDepartment.getParent() != null) {
						oDepartment.getParent().getChildrenList().remove(oDepartment);
					}
					oDepartment.setParent(null);
					oDepartment.setCode("");
					oDepartment.setDeleted(true);
				}
				synLogDesc(e,msg,true,"");
			}
			
			try{

				transaction.commit();
			}catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				synLogDesc(e,msg,false,ep.toString());
			}
 		}catch (Exception e) {
			e.printStackTrace();
			channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
			logger.error("SinopecOrgSynReceiver error :"+e.getMessage());
		}		
	}
	
	//记录同步的操作日志
	public void synLogDesc(EventType e,String msg,boolean successful,String error) {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
		String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
		String text=LangHelper.getMessage("z_0763")+exportExaminationReportTime+",";
		if(e.getValue().toString().equals(EventType.ACCOUNT_CREATED.toString())) {
			text +=LangHelper.getMessage("z_0764")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ACCOUNT_MODIFIED.toString())) {
			text +=LangHelper.getMessage("z_0765")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ACCOUNT_DISABLED.toString())) {
			text +=LangHelper.getMessage("z_0766")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ACCOUNT_ENABLED.toString())) {
			text +=LangHelper.getMessage("z_0767")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ACCOUNT_DELETED.toString())) {
			text +=LangHelper.getMessage("z_0768")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ORGUNIT_CREATED.toString())) {
			text +=LangHelper.getMessage("z_0769")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ORGUNIT_MODIFIED.toString())) {
			text +=LangHelper.getMessage("z_0770")+msg+",";
		}else if(e.getValue().toString().equals(EventType.ORGUNIT_DELETED.toString())) {
			text +=LangHelper.getMessage("z_0771")+msg+",";
		}
		if(successful) {
			text+=LangHelper.getMessage("z_0772");
			logger.info(text);
		}else {
			text+=LangHelper.getMessage("z_0773")+error;
			logger.error(text);
		}

	}
}
