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
import com.supcon.organizeWeb.server.OrganizeServer;

/**
 * RabbitMQ saas人员、公司同步消息处理
 * 
 * @author chenzhuo
 * @version 20230907
 *
 */
@Component
public class SaasOrgSynReceiver {

	private final Logger logger = LogManager.getLogger(SaasOrgSynReceiver.class);

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private OrganizeServer organizeServer;

	public static String exchangeName = "saasOrgSynExchange";
	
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
			bindings = @QueueBinding(value = @Queue(name = "saasOrgSynExchange", durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "saasOrgSynExchange", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void process(org.springframework.messaging.Message<Map<String, Object>> paramMap,
			Message message, Channel channel) throws Exception {

		try (Session oSession = dao.openSession()) {
			
			Transaction transaction = oSession.beginTransaction();
			
			JSONObject p = (JSONObject) paramMap.getPayload();
			
			EventType e = (EventType)p.get("event");
			
			String msg = p.get("param") != null ? p.getString("param") : "";
			
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);

			
			if(e.getValue().equals(EventType.ACCOUNT_CREATED.toString())) {//应用账号创建、修改

				Set<String> appCodeSet = GlobalInfo.getSaasApplicationSet();//获取云培训应用的编码集合
				
				if(appCodeSet == null){
					return ;
				}
				
				for(String  appCode : appCodeSet){
					//查询公司组织
					JSONArray orgData=saasVerifyGetAppByAppCode("org",appCode);

					if( orgData != null) {
						for(int i= 0 ; i<orgData.size() ; i++) {
							JSONObject org = orgData.getJSONObject(i);
							org.put("appCode",appCode);
							
							WsSaasCompany param=JSONObject.parseObject(org.toJSONString(),WsSaasCompany.class);

							Department orgcom = dao.findByPrimaryParamater(oSession,"from Department as D where D.class = CompanyOrg  and (D.deleted = 0 or D.deleted is null) and  D.companyCertCode =?0",Department.class,param.getEntCode());

							boolean add = orgcom == null;

							CompanyOrg department=  (CompanyOrg) param.createDepartment(orgcom);
							
							if(StringUtils.isBlank(department.getCode())) {

								int nCount = Integer.parseInt ( dao.findCountByHQL(oSession,"select count(*) from Department as E where E.class=CompanyOrg").toString()); 


								String strNewCode = "";
								String hqlStr="";
								while(true)
								{

									Map<String,String> map=new HashMap<String,String> ();
									map.put("no",String.valueOf(nCount));
									strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.CompanyORGCode,map,dao,oSession);

									hqlStr="select count(*) from Department as E where E.class=CompanyOrg  and  E.code=\'"+strNewCode+"\' and E.companyCertCode !=\'" + department.getCompanyCertCode()+"\'";

									if( Integer.parseInt (dao.findCountByHQL(oSession,hqlStr).toString() )==0) {

										break;
									}
									else
									{
										nCount++;
									}

								}

								department.setCode(strNewCode);

							}
							if (add) {    // 新增
								String hqlStr="";
								hqlStr="from Department as D where  D.class=CompanyOrg and  D.parent is null and (D.deleted = 0 or D.deleted is null)";

								Department parentDepartment=dao.findByHQL(oSession,hqlStr,Department.class).get(0);;
								parentDepartment.getChildrenList().add(department);
								department.setParent(parentDepartment);
								department.setDeleted(false);

							}					
							dao.saveOrUpdate(oSession, department);
							
							Set<SaasApplication> appSets = department.getSaasApplications();
					 		SaasApplication saasApplication = null;
							for(SaasApplication app: appSets) {
								if(app.getCode().equals(appCode)) {
									saasApplication = app;
									break;
								}
							}
							
							if(saasApplication == null) {
								saasApplication =new SaasApplication();
								saasApplication.setCode(appCode);
								saasApplication.setCompanyOrg(department);
								dao.save(oSession,saasApplication);
								department.getSaasApplications().add(saasApplication);

							}
							
							saasApplication.setValidTime(CommonHelper.converDateStr2TimeStamp(param.getValidTime(), "yyyy-MM-dd HH:mm:ss"));


						}
					}
				}

				Set<Employee> employees =new HashSet<Employee>();

				for(String  appCode : appCodeSet){
					//查询公司组织
					JSONArray userData=saasVerifyGetAppByAppCode("user",appCode);

					if( userData != null) {

						//创建待定职务
						PositionItem positionItem = dao.findById(oSession,determined_position_item_id,PositionItem.class);
						if (positionItem == null) {

							positionItem =new PositionItem();
							positionItem.setCode(determined_position_item_code);
							positionItem.setName(LangHelper.getMessage("z_0513"));
							positionItem.setId(determined_position_item_id);
							dao.save(oSession,positionItem);

							PositionType rootType =dao.findById(oSession,PositionType.RootId,PositionType.class);
							rootType.getItemSet().add(positionItem);
							positionItem.setOwnerType(rootType);
						}

						//创建待定职位
						Quarters quarterItem = dao.findById(oSession,determined_quarter_id,Quarters.class);
						if (quarterItem == null) {
							quarterItem =new Quarters();
							quarterItem.setId(determined_quarter_id);
							quarterItem.setCode(determined_quarter_code);
							quarterItem.setName(LangHelper.getMessage("z_0514"));
							dao.save(oSession,quarterItem); 

							quarterItem.setoPosition(positionItem);
						}

						//判断公司是否绑定了待定职务
						List<Department> rootDepList =dao.findByHQL(oSession,"from Department as D where D.class=Department  and D.parent is null ", Department.class);
						Department rootDep=null; 
						if(rootDepList != null && rootDepList.size() > 0) {

							rootDep=rootDepList.get(0);

							Map<String, WorkOutItem> workMap = rootDep.getWorkOutItemMap();
							if(workMap == null ) {
								rootDep.setWorkOutItemMap(new HashMap<String, WorkOutItem>());
							}

							if(!workMap.containsKey(determined_quarter_id)) {

								WorkOutItem  oItem = new WorkOutItem();
								oItem.setoQuarters(dao.findById(determined_quarter_id,Quarters.class));
								oItem.setNumber(1000);
								oItem.setPrimary(false);
								oItem.setParent(rootDep);
								dao.save(oSession,oItem);
								rootDep.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
							}			
						}

						for(int i= 0 ; i<userData.size() ; i++) {
							JSONObject user = userData.getJSONObject(i);

							WsSaasEntity param=JSONObject.parseObject(user.toJSONString(),WsSaasEntity.class);						 

							Employee employee=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.clerkcode =?0)",Employee.class,param.getUserId());

							boolean add = employee == null ;

							employee=param.createEmployee(employee);

							dao.saveOrUpdate(oSession, employee);

							if(add) {
								//关联人员与EmployeePendingSet类
								EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();

								newEmpPendingSet.setEmployee(employee);

								dao.save(oSession,newEmpPendingSet);
							}

							if(StringUtils.isBlank(employee.getCode()))
							{
								int nCount   =Integer.parseInt ( dao.findCountByHQL(oSession,"select count(*) from Employee as E ").toString());

								String strNewCode = "";
								String hqlStr="";
								while(true)
								{ 

									{
										Map<String,String> map=new HashMap<String,String> ();
										map.put("no",String.valueOf(nCount));
										strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.EmployeeCode,map,dao,oSession);
										hqlStr="select count(*) from Employee as E where  E.class= Employee and  (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + employee.getId()+"\'";
									}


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

							Quarters old = employee.getQuarters();
							employee.setQuarters(quarterItem);
							try {
								
								if(old  == null ) {
									employee.getQuarters().getEmployeeMapAll().add(employee);
									this.organizeServer.getMediator().updateQuarters(oSession,employee.getQuarters().getId());

								}else if (!employee.getQuarters().getId().equals(old.getId())){
									
									this.organizeServer.getMediator().updateQuarters(oSession,old.getId() );
									this.organizeServer.getMediator().updateQuarters(oSession,employee.getQuarters().getId());
									
									old.getEmployeeMapAll().remove(employee);
									employee.getQuarters().getEmployeeMapAll().add(employee);
								}
								

							}catch(Exception ep) {
								ep.printStackTrace();
							}

							employee.setDepartment(rootDep);

							rootDep.getEmployeeAllList().add(employee);

							List<String> allCompany = param.getAllCompanyCode();
							employee.setCompanys(new ArrayList<Department>());

							for(String code : allCompany) {
								Department company=dao.findByPrimaryParamater(oSession,"from Department as D where D.class=CompanyOrg and (D.deleted = 0 or D.deleted is null) and  D.companyCertCode =?0",Department.class,code);

								if(company != null) {
									employee.getCompanys().add(company);
								}
							}	
							
 							employees.add(employee);
							
						}
					} 
				}
			
				
//				Map<String,Set<Employee>> codeEmpMaps = new HashMap<String,Set<Employee>>();
 				for(Employee emp : employees) {
					Set<String>  codes= emp.getValidSaasAppCode();//更新人员拥有的有效权限
					emp.setSaasAppCodeSet(new HashSet<String>());
					
					for(String saasCode: codes) {
						if(appCodeSet.contains(saasCode)) {
							emp.getSaasAppCodeSet().add(saasCode);
							dao.update(oSession, emp);
						}	
					}
					
					
					
					
					
					/*for(String code : codes) {
						if(codeEmpMaps.containsKey(code)) {
							codeEmpMaps.get(code).add(emp);
						}else {
							Set<Employee> userSet = new HashSet<Employee>();
							userSet.add(emp);
							codeEmpMaps.put(code, userSet);
						}
					}*/
					
					
				}
				
				
				

				//遍历云培训编码的下的人员，同步云培训的权限
				/*for(String saasCode : codeEmpMaps.keySet()) {

					if(!GlobalInfo.getSaasOTSCloudCodeMaps().containsKey(saasCode)){
						continue;
					}
					Set<String> userCloudSet = new HashSet<String>();
					userCloudSet.add(GlobalInfo.getSaasOTSCloudCodeMaps().getString(saasCode));
					String userIds = "";
					for(Employee user : codeEmpMaps.get(saasCode)) {
						userIds += user.getId()+",";
					}

					organizeServer.getMediator().updateUserSaasAuthorities(oSession,saasCode,userCloudSet,userIds);

				}*/
					
				
			}else if(e.getValue().equals(EventType.ACCOUNT_MODIFIED.toString())) {//更新人员的云培训权限
				/*
				Set<String> appCodeSet = GlobalInfo.getSaasApplicationSet();//获取云培训应用的编码集合
				
				if(appCodeSet == null){
					return ;
				}
				
				JSONObject msgObj = JSONObject.parseObject(msg);
				String eid = msgObj.getString("eid");				
				if(StringUtils.isNotBlank(eid)){
					
					String appList = msgObj.getString("appList");
					JSONArray codesArr = StringUtils.isBlank(appList) ? new JSONArray() : JSONArray.parseArray(appList) ;
					

					Set<String> addCodeSet = new HashSet<String>();
					Set<String> delCodeSet = new HashSet<String>();
					
					for(Object object : codesArr ) {
						if(appCodeSet.contains((String)object)) {
							addCodeSet.add((String)object);
						}
					}
					
					for(String code : appCodeSet ) {
						if(!codesArr.contains(code)) {
							delCodeSet.add(code);
						}
					}
					
					
					for(String saasCode : addCodeSet) {
						Set<String> userCloudSet = new HashSet<String>();
						userCloudSet.add(saasCode);
						organizeServer.getMediator().saasAddEmployeeToRole(oSession, saasCode, userCloudSet, eid);
					}
					
					for(String saasCode : delCodeSet) {
						Set<String> userCloudSet = new HashSet<String>();
						userCloudSet.add(saasCode);
						organizeServer.getMediator().saasDeleteEmployeeInRole(oSession, saasCode, userCloudSet, eid);
					}

				}
				*/
			}
			
			try{
				transaction.commit();
			}catch (Exception ep) {
				
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
				logger.error("SinopecOrgSynReceiver error :"+ep.getMessage());
			}
 		}catch (Exception e) {
			e.printStackTrace();
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
			logger.error("SinopecOrgSynReceiver error :"+e.getMessage());
		}		
	}
	
	//查询saas服务接口，获取全部数据
	public JSONArray  saasVerifyGetAppByAppCode(String type,String appCode) {
		
		String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/verify/getAppEntByAppCode";
		if(type.equals("user")) {
			postURL=GlobalInfo.getSaasServivePre()+"/inter-api/verify/getAppUserByAppCode";
		}
 		Integer page=1;
		Integer limit=Integer.MAX_VALUE;
		JSONObject resultObj = null;
 		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			JSONObject param =new JSONObject();
			param.put("appCode", appCode);
			param.put("page", page);
			param.put("limit", limit);
			if( postURL.startsWith("https")) {
				String result = HttpsRequestUtils.doIgnoreVerifySSLPost(postURL, param);
				logger.info("saasVerifyGetAppByAppCode https result is:"+result);
				resultObj = StringUtils.isNotBlank(result)? JSONObject.parseObject(result) : 
					new JSONObject();
			}else if(postURL.startsWith("http")) {
				resultObj =HttpRequestUtil.httpPost(postURL, param, false);
				String result =resultObj != null ? resultObj.toJSONString() : null;
				logger.info("saasVerifyGetAppByAppCode http result is:"+result);
			}
			if(resultObj != null && resultObj.getBoolean("success") &&  resultObj.get("data") != null ) {
				
				JSONArray listArr=resultObj.getJSONObject("data").getJSONArray("list"); 
				
				if(listArr != null && listArr.size() > 0) {
					return listArr;
				}			
			}
		}
		return null;	
	}
	
}
