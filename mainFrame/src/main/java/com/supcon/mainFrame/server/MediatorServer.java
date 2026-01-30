package com.supcon.mainFrame.server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityWeb.Server.AuthorityServer;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.JobTaskMsg;
import com.supcon.commonResource.server.CommonResourceServer;
import com.supcon.mainFrame.Entity.LogItem;
import com.supcon.mainFrame.webserver.WebSocketServer;
import com.supcon.organizeWeb.server.OrganizeServer;
import com.supcon.otsWeb.server.OtsServer;
import com.supcon.remoteLogin.server.RemoteLoginServer;
import com.supcon.trainPano.Server.TrainPanoServer;
import com.supcon.trainWeb.Server.TrainWebServer;
import com.supcon.workflow.Server.WorkflowServer;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

 

@Component
public class MediatorServer extends IMediator {
	
	
	public void clearCache() {
		
		mainFrameServer.getCacheManger().clear();
	}
	 
	public Boolean hasAuthority(String userId,String authorityItemName)
	{
		return this.authorityServer.hasAuthority(userId, authorityItemName);
	}
	public void updateDepart(Session session, String  idsList)
	{
	
		this.trainWebServer.updateDepart(session,idsList);
	}
	public void updateQuarters(Session session, String  idsList)
	{
	
		this.trainWebServer.updateQuarters(session,idsList);
	}
	
	public void updateAllReports(Session session)
	{
		this.trainWebServer.updateAllReports(session);
	}
	
	public void sendEvent(Session session, JSONObject param)
	{
	
		this.trainWebServer.sendEvent(  session,   param);
	}
	public void sendExternalSyncEvent(Session session, JSONObject param,MQEvent event)
	{
		this.trainWebServer.sendExternalSyncEvent(  session,   param,event);
	}
	private WorkflowServer  workflowServer;
	public JSONObject dealWorkFlow( Session session , Map<String, String[]> param) throws Exception
	{
		return workflowServer.dealWorkFlow(session,  param);
	}
	
	public boolean curUserisAdmin() {
		return this.organizeServer.curUserisAdmin();
	} 
	
	public boolean curUserisAdmin(String userId) {
		return this.organizeServer.curUserisAdmin(userId);
	}
	
	public   boolean pendingItemisReInit( String strTableID)
    {
		 return this.organizeServer.pendingItemisReInit(strTableID);
    }
	
	private MainFrameServer mainFrameServer;
	private TrainWebServer trainWebServer;
	private TrainPanoServer trainPanoServer;
	private AuthorityServer authorityServer;
	public TrainWebServer getTrainWebServer() {
		return trainWebServer;
	}
	@Autowired
	public void setTrainWebServer(TrainWebServer trainWebServer) {
		this.trainWebServer = trainWebServer;
		this.trainWebServer.setMediator(this);
	}
	
	public TrainPanoServer getTrainPanoServer() {
		return trainPanoServer;
	}
	
	@Autowired
	public void setTrainPanoServer(TrainPanoServer trainPanoServer) {
		this.trainPanoServer = trainPanoServer;
		this.trainPanoServer.setMediator(this);
	}

	private OtsServer otsServer;

	public OtsServer getOtsServer() {
		return otsServer;
	}
	
	@Override
	public void addLog(String EmployeeID, String operDesc,String...jsonStr)
	{
		this.getMainFrameServer().addLog(EmployeeID, operDesc,jsonStr);
	}
	
	@Override
	public void addLog(Session oSeesion,String EmployeeID, String operDesc,String...jsonStr)
	{
		this.getMainFrameServer().addLog(oSeesion,EmployeeID, operDesc,jsonStr);
	}
	
	@Override
	public void addLogWithIP(String realIP,String EmployeeID, String operDesc, String...jsonStr)
	{
		this.getMainFrameServer().addLog(dao.getSession(),realIP,EmployeeID, operDesc,jsonStr);
	}
	
	@Override
	public void addLogWithIP(Session session,String realIP,String EmployeeID, String operDesc, String...jsonStr)
	{
		this.getMainFrameServer().addLog(session,realIP,EmployeeID, operDesc,jsonStr);
	}
	

	@Autowired
	public void setOtsServer(OtsServer vxOtsServer) {
		this.otsServer = vxOtsServer;
		this.otsServer.setMediator(this);
	}
	
	private CommonResourceServer commonResourceServer;
	
	public CommonResourceServer getCommonResourceServer() {
		return commonResourceServer;
	}
	
	@Autowired
	public void setCommonResourceServer(CommonResourceServer commonResourceServer) {
		this.commonResourceServer = commonResourceServer;
		this.commonResourceServer.setMediator(this);
	}

	public JSONArray queryEmployeeByName(String employeeName) {
		return this.organizeServer.queryEmployeeByName(employeeName);
	}

	public JSONObject getEmployeeByID(String id) {
		return this.organizeServer.getEmployeeByID(id);
	}
	
	public JSONObject getAllEmployeeData(Session session) {
		return this.organizeServer.getAllEmployeeData(session);
	}

	public JSONArray queryEmployeeByDepName(String DepName) {
		return this.organizeServer.queryEmployeeByDepName(DepName);
	}

	public JSONArray queryEmployeeByDepIds(String Depid) {
		return this.organizeServer.queryEmployeeByDepIds(Depid);
	}
	
	public Boolean getAuthorityInfo(String authorityItemCode, ArrayList<JSONObject> oParamList) {

		return this.authorityServer.getAuthorityInfo(authorityItemCode, oParamList);
	}
	
	@Override
	public void getAuthoritySaasInfo(Set<String> nodeCodeSets) {
		this.authorityServer.getAuthoritySaasInfo(nodeCodeSets);
	}
	
	public String getOTSServerUrl(String IP) {
		return this.getOtsServer().GetOTSServerUrl(IP);		
	}
	
	public JSONObject postOTSTargetMethod(String targetIP,String method,JSONObject paramObject){ 
		return this.getOtsServer().postOTSTargetMethod(targetIP, method, paramObject);
	}	

	@Override
	public Boolean hasRelativeWithAuthority(String emOrDepID, int tag) {
		return (this.authorityServer.hasRelative(emOrDepID, tag) == 0) ? false : true;
	}

	public OrganizeServer getOrganizeServer() {
		return organizeServer;
	}

	@Autowired
	public void setOrganizeServer(OrganizeServer vxOrganizeServer) {
		this.organizeServer = vxOrganizeServer;
		this.organizeServer.setMediator(this);
	}

	@Autowired
	WebSocketServer webSocketServer;
		

	private List<IWebServer> webServerList = null;

	private List<AuthorityGroup> authorityGroups = null;
	
	private List<DataDictionaryClass> dictionaryList = null;

	private List<JobTaskBase> jobTaskList = null;
	
	public String getWorkFlowNameById(String applyworkFlowID) {
		// TODO Auto-generated method stub
	return	this.workflowServer.getWorkFlowNameById(applyworkFlowID);
	}
	
	public String getWFInstanceCurActionID(String oWFInstaneID) {
		// TODO Auto-generated method stub
		return this.workflowServer.getWFInstanceCurActionID(oWFInstaneID);
	}
	
	
	public boolean tableIsInEmployeePendingList(String userInfo, String tableid) {
		return this.organizeServer.tableIsInEmployeePendingList(userInfo, tableid);
	}
	public void initWF(String ID, String title, List<Object> tableList)
	{
		this.workflowServer.initWF(ID, title, tableList);
	}	
	
	/**
	 * 服务初始化，权限组集合初始化
	 */
	@PostConstruct // PostConstruct依赖注入完后自动调用 Construct-》AutoWired-》PostConstruct
					// AutoWired注入发生在类构造方法之后
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void Init() {

		webServerList = new ArrayList<IWebServer>();
		authorityGroups = new ArrayList<AuthorityGroup>();
		dictionaryList=new ArrayList<DataDictionaryClass>();
		jobTaskList=new ArrayList<JobTaskBase>();
		webServerList.add(getWorkflowServer());
		webServerList.add(this.getMainFrameServer());
		webServerList.add(organizeServer);
		webServerList.add(authorityServer);//更换位置在这，防止菜单中“人员管理”位置变化
		webServerList.add(remoteLoginServer);
		webServerList.add(otsServer);
		webServerList.add(trainWebServer);
		webServerList.add(trainPanoServer);
		webServerList.add(commonResourceServer);

		for (IWebServer iWebServer : webServerList) {
			AuthorityGroup ag = iWebServer.init();
			if (ag != null && ag.getId() != null) {
				authorityGroups.add(ag);
			}
			List<Object> dictionaryClassList=iWebServer.initDictionary();
			if(dictionaryClassList != null) {
				for(Object dictionaryClassObj : dictionaryClassList) {
					if(dictionaryClassObj == null) {
						continue;
					}
					DataDictionaryClass dictionaryClass= (DataDictionaryClass)dictionaryClassObj;
					if (dictionaryClass != null) {
						dictionaryList.add(dictionaryClass);
					}
				}
			}
			List<JobTaskBase> oList=(List<JobTaskBase> ) iWebServer.initJobTask();
			if (oList != null) {
				for(JobTaskBase base: oList){
					jobTaskList.add(base);
				}			
			}

		}
		// 保存/更新权限到数据库
		this.saveOrUpdataAllAuthority(authorityGroups);
		// 保存/更新数据字典到数据库
		this.saveOrUpDataAllDictionary(dictionaryList);
		
		//开始主线程
		for(JobTaskBase task : jobTaskList){
			JobTaskMsg.getInstance().addJobTask(task);
		}
		JobTaskMsg.getInstance().startTask();

		//初始化隐藏菜单项
		CommonHelper.initShowMenuCodes();
		commonResourceServer.InitSystemSetting();
		remoteLoginServer.InitSystemSetting();
		trainWebServer.initCache();
		
		
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void saveAuthorityToSessionAttribute() {
	
		 
		// 获取登录用户id
		String loginId = GlobalInfo.getUserInfo();
		
		/***********************/
		/*if(	this.organizeServer.curUserisAdmin()){//判断是否为管理员		
			//获取所有的权限项
			List<String> allAuthorityItemCode =	authorityServer.findAllAuthorityItemCode(); 
			
			for (String code : allAuthorityItemCode) {

				GlobalInfo.getSession().setAttribute(code, "AuthorityItemCode");		
			}
			return;
		}*/
		/***********************/
		/*
		// 根据id查找用户所在的角色组
		List<RoleGroup> rgsUser = this.authorityServer.findRoleByUserID(loginId);
 
		//根据用户所对应部门id查找用户所在的角色组
		List<RoleGroup>rgsDep=this.authorityServer.findRoleByDepID(this.organizeServer.queryDepIDByUserID(loginId));
 
		
	 
		HashSet<RoleGroup> rgs=new HashSet<>();
		if (rgsUser != null) {						 
			 for(RoleGroup rg : rgsUser){
				 rgs.add(rg);
			 }
		}
		if (rgsDep != null) {			
			for(RoleGroup rg : rgsDep){
				 rgs.add(rg);
			 }
		}
		
		
		Iterator<RoleGroup> it= rgs.iterator();
		while(it.hasNext()){
			List<Authority> aList =  it.next().getAuthorityList();		
			for (Authority authority : aList) {
				Hibernate.initialize(authority);
				GlobalInfo.getSession().setAttribute(authority.getoAuthorityItem().getCode(), true);			
			}
		}
		*/
		/*if (rgs == null || rgs.size() == 0) {
			return;
		}*/
		//JSONObject rJson = new JSONObject();

		/*for (int i = 0; i < rgs.size(); i++) {
			// JSONArray rArray=new JSONArray();
			List<Authority> aList = rgs.get(i).getAuthorityList();
			for (Authority authority : aList) {
				Hibernate.initialize(authority);
				//rJson.put(authority.getoAuthorityItem().getCode(), authority);
				GlobalInfo.getSession().setAttribute(authority.getoAuthorityItem().getCode(), authority);
				
			}
		}*/
		// 获取权限组权限打包成集合存入sessionMap,测试代码存入全部权限
		// String authorityChache=JSONObject.toJSONString(rJson);
		/*
		 * GlobalInfo.getSession().setAttribute("Authority",rJson); String
		 * ttString=rJson.toJSONString();
		 */	
		
		//根据缓存来查询
		/*@SuppressWarnings("unchecked")
		HashSet<String> set=(HashSet<String>) CacheMgr.getInstance().getValue(loginId);
		if(set !=null && !set.isEmpty()){
			for (String authorityItemCode : set) {
 				GlobalInfo.getSession().setAttribute(authorityItemCode, true);			
			}
		}*/
	}

	public void saveOrUpdataAllAuthority(List<AuthorityGroup> authorityGroups) {
		authorityServer.saveOrUpdataAllAuthority(authorityGroups);

	}
	
	public void saveOrUpDataAllDictionary(List<DataDictionaryClass> dictionaryList) {
		commonResourceServer.saveOrUpDataAllDictionary(dictionaryList);
	}

	/**
	 * 获取权限集合
	 */
	public List<AuthorityGroup> getAllAuthorityCfg() {

		return authorityGroups;
	}

	public RemoteLoginServer getRemoteLoginServer() {
		return remoteLoginServer;
	}

	@Autowired

	public void setRemoteLoginServer(RemoteLoginServer remoteLoginServer) {
		this.remoteLoginServer = remoteLoginServer;
		this.remoteLoginServer.setMediator(this);
	}

	private OrganizeServer organizeServer;

	private RemoteLoginServer remoteLoginServer;
	
	public JSONArray getMenu(HttpServletRequest request) {
		// TODO Auto-generated method stub

		JSONArray oJSONArray = new JSONArray();
		for (int i = 0; i < webServerList.size(); ++i) {
			webServerList.get(i).getLeftMenu(request, oJSONArray);
		}

		return oJSONArray;
	}

	public AuthorityServer getAuthorityServer() {
		return authorityServer;
	}

	@Autowired
	public void setAuthorityServer(AuthorityServer authorityServer) {
		this.authorityServer = authorityServer;
		this.authorityServer.setMediator(this);
	}

	public String CheckUser(Session oSession, HttpServletResponse response, String userName, String password) {
		// TODO Auto-generated method stub
		return this.organizeServer.CheckUser(oSession, response, userName, password);
	}

	public String CheckUser(String userName, String password) {
		// TODO Auto-generated method stub
		return this.organizeServer.CheckUser(userName, password);
	}
	
	@Override
	public String CheckCertUser(String userName, String certNumber) {
		// TODO Auto-generated method stub
		return this.organizeServer.CheckCertUser(userName, certNumber);
	}

	@Override
	public Boolean hasAuthority(String authorityItemName) {
		return authorityServer.hasAuthority(authorityItemName);

	}

	@Override
	public void setFullAccess(String userName) {
		// TODO Auto-generated method stub
		if (userName.equals("admin") || userName.equals(GlobalInfo.getAdminName())) {
			for (AuthorityGroup ag : authorityGroups) {
				for (AuthorityItem aItem : ag.getChildAuthorityItemList()) {
					if(aItem.getCode()==null) {
						continue;
					}
					GlobalInfo.setAttribute(aItem.getCode(), aItem.getName());
				}
			}
		}
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.REPEATABLE_READ)
	public Boolean updataPassword(String eId, String password) {
		// TODO Auto-generated method stub
		Boolean obj = organizeServer.updataPassword(eId, password);
		return obj;
	}
	public WorkflowServer getWorkflowServer() {
		return workflowServer;
	}
	
	@Autowired
	public void setWorkflowServer(WorkflowServer workflowServer) {
		this.workflowServer = workflowServer;
		this.workflowServer.setMediator(this);
		
	}

	public JSONObject queryWorkWaitingData(HttpServletRequest request) {
		return this.organizeServer.queryWorkWaitingData(request);
	}

	public JSONObject queryWorkWaitingList(HttpServletRequest request) {
		return this.organizeServer.queryWorkWaitingList(request);
	}

	public JSONObject queryStudyWaitingData() {
		return this.trainWebServer.queryStudyWaitingData();
	}

	/*public JSONObject queryStudyWaitingList(HttpServletRequest request) {
		return this.trainWebServer.queryStudyWaitingList(request);
	}*/
	
	//重建所有权限缓存
	@Override
	public void reBuildAllAuthorityCache(){
		this.authorityServer.reBuildAllAuthorityCache();
	}
	
	//设置对应的缓存map中value为空
	@Override
	public void setAuthorityCacheEmptyByKey(String userId){
		this.authorityServer.setAuthorityCacheEmptyByKey(userId);		
	}
		
	//添加数据字典中的项到指定的父节点
	@Override
	public void addConfigItem(Object dictionaryClass,String key){
		this.commonResourceServer.addConfigItem((DataDictionaryClass)dictionaryClass, key);
	}
	
	//根据用户名模糊查询用户所有ID
	@Override
	public List<String> getAllEmployeeIDByName(String name) {
		return this.organizeServer.getAllEmployeeIDByName(name);
	}

	@Override
	public JSONArray queryVisitorByName(String name) {
		return this.organizeServer.queryVisitorByName(name);
	}
	
	@Override
	public JSONArray queryCompanyByName(String name) {
		return this.organizeServer.queryCompanyByName(name);
	}
	
	
	public MainFrameServer getMainFrameServer() {
		return mainFrameServer;
	}

	@Autowired
	public void setMainFrameServer(MainFrameServer mainFrameServer) {
		this.mainFrameServer = mainFrameServer;
	}
	
	@Autowired
	public BaseDaoNoGenericsImp dao;
	public boolean subExamScore(JSONObject param) {
		return this.trainWebServer.subExamScore(param);
	}
	@Override
	public void deleteWorkFlow(Session oSession,String trainId) {
		
		this.workflowServer.delworkflow(oSession,trainId);
	}
	@Override
	public void deleteLogItem(Session oSession,String eId) {
		
		List<LogItem> logitems=dao.findByHQL(oSession, "from LogItem where employee.id=?0", LogItem.class, eId);
		
		for (LogItem logItem : logitems) {
			
			dao.delete(oSession, logItem);
		}
	}
	
	@Override
	public void updateEmployeeNsate(Session session, String id) {	
		this.trainWebServer.updateEmployeeNsate(session, id);
	}
	@Override
	public void addInductionEvent(String id) {	
		this.trainWebServer.addInductionEvent(id);
	}
	//@Override
	public void addInductionEvent(String id,String did,String qid) {
		
		this.trainWebServer.addInductionEvent(id,did,qid);	
	}
	//获取权限范围参数
	@Override
	public Boolean getAuthorityRangeInfo(String authorityItemCode,Set<String> ranges) {
		
		return this.authorityServer.getAuthorityRangeInfo(authorityItemCode, ranges);
	}
	@Override
	public JSONObject getAuthorityRangeInfo(String authorityItemCode ) {
		
		return this.authorityServer.getAuthorityRangeInfo(authorityItemCode );
	}
	
	//仅从数据权限里解释出人员范围
	@Override
	public Boolean getAuthorityRangeInfo(String authorityItemCode, Set<String> employeeIDSet, Set<String> depIDSet ) {
		
		return   this.authorityServer.getAuthorityRangeInfo(authorityItemCode,   employeeIDSet,  depIDSet  );
	}
	
	@Override
	public JSONObject getOpenfireServerDetails() {
		return this.commonResourceServer.GetOpenfireServerDetails(null);
	}

    
	public JSONObject checkUsers(JSONArray ob) {
        
	    return this.organizeServer.checkUsers(ob);
    }
	
	@Override
	public void getDataFromTrainNodeDetail(List<List<Object>> list,  JSONObject detailObject,String lastProName) {
		this.otsServer.getDataFromTrainNodeDetail(list, detailObject, lastProName);
 	}
	
	@Override
	public void sendWSMsg(Session session,JSONObject obj) {
		this.trainWebServer.sendWSMsg(session, obj);
		
	}

	@Override
	public String getUserWaterMarkDesc() {
		return this.organizeServer.getUserWaterMarkDesc();
	}

	@Override
	public String CheckLecturer(String userName, String password) {
		return this.organizeServer.CheckLecturer(userName,password);
	}
	
	@Override
	public boolean isInnerLecturer(String userId) {
 		return this.trainWebServer.checkInnerLecturer(userId);
	}
	
	public JSONObject queryEmployeeByCode(String ecode)
	{
		return organizeServer.queryEmployeeByCode(ecode);
	}
	
	@Override
	public JSONArray queryEmployeeByCodes(String ecode)
	{
		return organizeServer.queryEmployeeByCodes(ecode);
	}
	
	@Override
	public void updateUserSaasAuthorities( Session oSession,String uid, Set<String> userCloudSet,String userids) {
		authorityServer.updateUserSaasAuthorities(oSession,uid,userCloudSet,userids);
	}
	
	@Override
	public void saasAddEmployeeToRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
		authorityServer.saasAddEmployeeToRole( oSession, code, userCloudSet,userIds);
	}
	
	@Override
	public void saasDeleteEmployeeInRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
		authorityServer.saasDeleteEmployeeInRole(oSession,code,userCloudSet,userIds);
	}
	
	@Override
	public void getCloudIdByCode(Session oSession, Set<String> userCloudSet, JSONArray cloudIDArr) {
		remoteLoginServer.getCloudIdByCode(oSession,userCloudSet,cloudIDArr);
	}
	
	@Override
	public void delUserCloudAuthorities(Session oSession,String uid){
		authorityServer.delUserCloudAuthorities(oSession,uid);
	}
	
	@Override
	public JSONArray queryEmployeeByName(String employeeName,String type)
	{
		return organizeServer.queryEmployeeByName(employeeName, type);
	}
	
	@Override
	public void updateCourseReport(Session session, String id,String eId,String answerid){
		 trainWebServer.updateCourseReport(session, id,eId,answerid);
	}
	@Override
	public void submitPanoTask(HttpServletRequest request) {
		trainWebServer.submitPanoTask(request);
	}
	
	@Override
	public void sendLoginEvent(Session oSession , JSONObject param) {
		trainWebServer.sendLoginEvent(oSession,param);
	}

	@Override
	public String addOrEditRemoteRecord(Session session, HttpServletRequest request) {
		return organizeServer.addOrEditRemoteRecord(session, request);
	}

	@Override
	public Map<String, BigInteger> getBrowseTimeMap(Session session,String uid,String startTime,String endTime) {
		return organizeServer.getBrowseTimeMap(session,uid,startTime,endTime);
	}

	@Override
	public Map<String, Integer> getBrowseNumber(Session session, String userid,String startTime,String endTime) {
		return organizeServer.getBrowseNumber(session, userid, startTime,endTime);
	}

	@Override
	public Integer  getEmployeeBrowseList(HttpServletRequest request ,  List<JSONObject> recordList ) {
		return organizeServer.getEmployeeBrowseList(request,recordList);
	}
	
	@Override
	public void updateOTSScore() {
		 otsServer.initOTSScore();
		
	}
	@Override
	public void updateRoleGroup(String roleId, String parentid, String code, String name, Session oSession){
		this.getAuthorityServer().updateRoleGroup(roleId,parentid,code,name,oSession);
	}
	@Override
	public void addEmployeeToRoleInner(Session oSession,String nodeId, String data) {
		this.getAuthorityServer().addEmployeeToRoleInner(oSession,nodeId,data);
	}

	@Override
	public List<String> findRoleIDSByUserID(Session osession, String id) {
		return this.getAuthorityServer().findRoleIDSByUserID(osession,id);
	}

	@Override
	public void delEmployeeInRoleGroup(Session osession,String eid,String roleId){
		this.getAuthorityServer().delEmployeeInRoleGroup(osession,eid,roleId);
	}
	
	@Override
	public JSONObject queryRemoteNodeHistoryInner(HttpServletRequest request, Session session) {
		return organizeServer.queryRemoteNodeHistoryInner(request, session);
	}

	@Override
	public JSONObject getRemoteRecordJSON(Session session, HttpServletRequest request) {
		return organizeServer.getRemoteRecordJSON(session,request);
	}

	@Override
	public void sendBnlMessger(Map<String, Object> data) {
		 otsServer.sendBnlMessger(data);
	}

	@Override
	public JSONArray getRemoteNodeList(Session session) {
		return remoteLoginServer.getRemoteNodeList(session);
	}

	@Override
	public JSONObject loginCheckByCodeAndPwd(String code, String password) {
		return organizeServer.loginCheckByCodeAndPwd(code,password);
	}
	
	@Override
	public boolean hasRefMember(Session session, String id) {
		return trainWebServer.hasRefMember(session,id);
	}

	@Override
	public List<String> getEmployeeAllRoleGroup(Session oSession, String id) {
		return authorityServer.getEmployeeAllRoleGroup(oSession,id);
	}
	
	@Override
	public void queryOtsScoreDetailInner( Session oSession,HttpServletRequest request,Map<String,String> data){
		otsServer.queryOtsScoreDetailInner(null,oSession, request,data);
	}
	
	@Override
	public void addYSYBatchSysnUserTask(JSONArray batch) {
		organizeServer.addYSYBatchSysnUserTask(batch);
		
	}

	@Override
	public void updateOTSTrainTemp(String id, String type, Session session) {
		otsServer.updateOTSTrainTemp(id, type, session);
	}
	
}