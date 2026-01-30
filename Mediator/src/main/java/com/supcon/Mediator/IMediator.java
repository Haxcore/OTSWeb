package com.supcon.Mediator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import org.hibernate.Session;

import javax.servlet.http.HttpServletRequest;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

//import com.supcon.authorityWeb.Entity.AuthorityGroup;


/**
 * Hello world!
 *
 */
public abstract class IMediator
{
	public HashSet<String> getAllAuthorityByEmployeeId(String EmployeeID)
	{
		return new HashSet<String>();
	}
	
	public void addLog(String EmployeeID, String operDesc, String...jsonArrayStr)
	{
		
	}
	
	public void addLog(Session session,String EmployeeID, String operDesc, String...jsonArrayStr)
	{
		
	}
	
	public void addLogWithIP(String realIP,String EmployeeID, String operDesc, String...jsonArrayStr)
	{
		
	}	

	public void addLogWithIP(Session sessiont,String realIP,String EmployeeID, String operDesc, String...jsonArrayStr)
	{
		
	}		

	
	public void updateDepart(Session session, String id)
	{
		 
	}
	public JSONObject getAuthorityRangeInfo(String authorityItemCode )
	{
		return null;
	}
	 
	public  Boolean getAuthorityRangeInfo (String authorityItemCode , Set<String> employeeIDSet, Set<String> depIDSet )
	{
		 return false;
	}
	 
	
	public void sendEvent(Session session, JSONObject param)
	{
		
	}
	public void sendExternalSyncEvent(Session session, JSONObject param)
	{
		
	}
	public void updateQuarters(Session session, String id)
	{
		
	}
	public void updateAllReports(Session session)
	{
		
	}
	  public   boolean pendingItemisReInit( String strTableID)
      {
		  return false;
      }
	public boolean curUserisAdmin() {
		// TODO Auto-generated method stub
		return false;
	}
	public boolean curUserisAdmin(String userId) {
		// TODO Auto-generated method stub
		return false;
	}
	public JSONObject dealWorkFlow(Session session,  Map<String, String[]> param) throws Exception
	{
		return null;
	}
	
	public List<AuthorityGroup> getAllAuthorityCfg() {
		// TODO Auto-generated method stub
		return null;
	}
	public AuthorityGroup getExistPluginAuthority(String name) {
		return null;
	}
	
	public JSONObject queryEmployeeByCode(String ecode)
	{
		return null;
	}
	public JSONArray queryEmployeeByName(String employeeName)
	{
		return null;
	}
	/*
	 * type: null查询全部人员，Emoployee查询人员，Visitor查询访客
	 * */
	public JSONArray queryEmployeeByName(String employeeName,String type)
	{
		return null;
	}
	
	public JSONObject getEmployeeByID(String id)
	{
		return null;
	}
	public JSONArray queryEmployeeByDepName(String DepName)
	{
		return null;
	}
	public JSONArray queryEmployeeByDepIds(String id)
	{
		return null;
	}
	public Boolean hasAuthority(String authorityItemName) {
		return true;
	}
	public void setFullAccess(String string) {
		// TODO Auto-generated method stub
		
	}
	/*返回OTS成绩报表 服务器 工程 科目  查询范围*/
	public Boolean getAuthorityInfo(String authorityItemCode,   ArrayList<JSONObject> oParamList )
	{
		return false;
	 
	}
	
	public Boolean getAuthorityRangeInfo(String authorityItemCode, Set<String> ranges) {
		
		return true;
	}
	public Boolean hasRelativeWithAuthority(String emOrDepID, int tag) {
		// TODO Auto-generated method stub
		return null;
	};
	
	public void initWF(String ID, String title, List<Object> tableList)
	{
		
	}
	public String getWorkFlowNameById(String applyworkFlowID) {
		// TODO Auto-generated method stub
		 return null;
	}
	public boolean tableIsInEmployeePendingList(String userInfo, String tableid) {
		// TODO Auto-generated method stub
		return false;
	}
	public String getWFInstanceCurActionID(String oWFInstaneID) {
		// TODO Auto-generated method stub
		return null;
	}
	public void reBuildAllAuthorityCache(){
		
	}
	public void setAuthorityCacheEmptyByKey(String userId){
		
	}	
	public void addConfigItem(Object dictionaryNationClass,String key){
		
	}
	public List<String> getAllEmployeeIDByName(String name) {
		return null;
	}

	public void clearCache() {
		// TODO Auto-generated method stub
		
	}
	public JSONArray queryVisitorByName(String name)
	{
		return null;
	}
	 
	public JSONArray queryCompanyByName(String name)
	{
		return null;
	}


	public void deleteWorkFlow(Session oSession, String trainId) {
		
		
	}

	public void deleteLogItem(Session oSession, String id) {
		
		
	}

	public void updateEmployeeNsate(Session session, String id) {		
	}

	public void addInductionEvent(String id) {
		// TODO Auto-generated method stub
		
	}

	public void addInductionEvent(String id, String strOldDepId, String strOldQuartersId) {
		// TODO Auto-generated method stub
		
	}
	
	public JSONObject getAllEmployeeData(Session session)
	{
		return null;
	}
	
	public JSONObject getOpenfireServerDetails() {
		return null;
	}

	public String getOTSServerUrl(String IP) {
		return "";		
	}
	
	public JSONObject postOTSTargetMethod(String targetIP,String method,JSONObject paramObject){
		return null;
	}
	
	public void getDataFromTrainNodeDetail(List<List<Object>> list,  JSONObject detailObject,String lastProName) {
 	}

	public void sendWSMsg(Session session, JSONObject obj) {
		// TODO Auto-generated method stub
		
	}
	public String getUserWaterMarkDesc() {
		return "";
	}
	
	public String CheckCertUser(String userName, String certNumber) {
		return null;
	}
	
	public String CheckLecturer(String userName, String password) {
 		return null;
	}
	
	//判断是否为内部讲师
	public boolean isInnerLecturer(String userId) {
 		return false;
	}
	
	public JSONArray queryEmployeeByCodes(String ecode)
	{
		return null;
	}

	public void updateUserSaasAuthorities(Session oSession,String uid, Set<String> userCloudSet,String userids) {
	}

	public void getCloudIdByCode(Session oSession, Set<String> userCloudSet, JSONArray cloudIDSet) {
	}
	
	public void delUserCloudAuthorities(Session oSession,String uid){
		
	}
	
	public void updateCourseReport(Session session, String id,String eId,String answerid){
		
	}

    public void submitPanoTask(HttpServletRequest request) {
    }
    
	public void saasAddEmployeeToRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
 	}
	
	public void saasDeleteEmployeeInRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
 	}
	
	public void getAuthoritySaasInfo(Set<String> nodeCodeSets) {
		
	}
	
	public void sendLoginEvent(Session oSession , JSONObject param) {
		
	}

	public String addOrEditRemoteRecord(Session session, HttpServletRequest request) {
		return "";
	}

	public Map<String, BigInteger> getBrowseTimeMap(Session session,String uid,String startTime,String endTime) {
		return null;
	}

	public Map<String, Integer> getBrowseNumber(Session session, String userid,String startTime,String endTime) {
		return null;
	}

	public Integer  getEmployeeBrowseList(HttpServletRequest request ,  List<JSONObject> recordList ) {
		return null;
	}
	
	public JSONObject queryRemoteNodeHistoryInner(HttpServletRequest request, Session session) {
		return null;
	}
	
	public JSONObject getRemoteRecordJSON(Session session, HttpServletRequest request) {
		return null;
	}
	
	public void sendBnlMessger(Map<String, Object> data) {
	}

	public JSONArray getRemoteNodeList(Session session) {
		return null;
	}

	public void updateOTSScore() {
		// TODO Auto-generated method stub
		
	}

	/**
	 * 更新角色组
	 * @param roleId 角色id
	 * @param parentid 角色组父对象一般为root、
	 * @param code	角色组编码
	 * @param name	角色组名称
	 * @param oSession 事务缓存对象
	 */
	public abstract void updateRoleGroup(String roleId, String parentid, String code, String name, Session oSession);

	/**
	 * 添加成员至角色组
	 * @param oSession 事务缓存对象
	 * @param nodeId 角色组id
	 * @param data	成员id
	 */
    public abstract void addEmployeeToRoleInner(Session oSession, String nodeId, String data);

	/**
	 * 获取成员角色组id
	 * @param osession 数据库缓存对象
	 * @param id 成员id
	 */
	public abstract List<String> findRoleIDSByUserID(Session osession,String id);

	public abstract void delEmployeeInRoleGroup(Session osession,String eid,String roleId);
	
	/*
	 * 通过工号和密码登录，返回员工信息 
	 * */
	public JSONObject loginCheckByCodeAndPwd(String code, String password) {
		return null;
	}

	public boolean hasRefMember(Session session, String id) {
		return false;
	}

	public List<String> getEmployeeAllRoleGroup(Session oSession, String id) {
		// TODO Auto-generated method stub
		return null;
	}
	
	public void queryOtsScoreDetailInner( Session oSession,HttpServletRequest request,Map<String,String> data){
		
	}

	public void addYSYBatchSysnUserTask(JSONArray batch) {
		// TODO Auto-generated method stub
		
	}

	public void updateOTSTrainTemp(String id, String type, Session session) {
		// TODO
	}
	
}
