package com.supcon.authorityWeb.Service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityObj.Entity.BasicDataRangeAuthorityParam;
import com.supcon.authorityWeb.Dao.AuthorityDao;
import com.supcon.authorityWeb.Dao.AuthorityGroupDao;
import com.supcon.authorityWeb.Dao.AuthorityItemDao;
import com.supcon.authorityWeb.Dao.RoleGroupDao;
import com.supcon.authorityWeb.Entity.Param.AuthorityRangeParam;
import com.supcon.authorityWeb.Server.AuthorityServer;
import com.supcon.authorityWeb.Service.AuthorityCfgService;
import com.supcon.authorityWeb.Service.AuthorityMgrService;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.BaseDao;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.RoleGroup;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service(value = "authorityMgrService")
public class AuthorityMgrServiceImpl extends BaseServiceImpl<Authority> implements AuthorityMgrService {

	@Autowired
	private AuthorityDao authoritydao;

	@Autowired
	ApplicationContext ap;
 
	
	@Resource(name = "authorityDao")
	public void setDao(BaseDao<Authority> dao) {

		super.setDao(dao);
	}

	 
	public String hasRight(HttpServletRequest request)
	{
		
		Boolean fromPage=request.getParameter("fromPage") != null ;  
		return this.authorityServer.hasAuthority(request.getParameter("code"),fromPage)?"1":"0";
		
	}
	private AuthorityItemDao authorityItemDao;

	public AuthorityItemDao getAuthorityItemDao() {
		return authorityItemDao;
	}

	@Autowired
	public void setAuthorityItemDao(AuthorityItemDao authorityItemDao) {
		this.authorityItemDao = authorityItemDao;
	}

	private AuthorityGroupDao authorityGroupDao;

	public AuthorityGroupDao getAuthorityGroupDao() {
		return authorityGroupDao;
	}

	@Autowired
	public void setAuthorityGroupDao(AuthorityGroupDao authorityGroupDao) {
		this.authorityGroupDao = authorityGroupDao;
	}

	private RoleGroupDao roleGroupDao;

	public RoleGroupDao getRoleGroupDao() {
		return roleGroupDao;
	}

	@Autowired
	public void setRoleGroupDao(RoleGroupDao roleGroupDao) {
		this.roleGroupDao = roleGroupDao;
	}

	@Autowired
	private AuthorityServer authorityServer;

	@Autowired
	private AuthorityCfgService authorityCfg;
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	/**
	 * 添加角色
	 */
	@Override
	public JSONObject addOrUpdataRoleGroup(HttpServletRequest request) { 
		List<RoleGroup> roleGroupList = new ArrayList<RoleGroup>();
		return addOrUpdataRoleGroupInner(request,roleGroupDao.getSession(),roleGroupList);
	}

	@Override
	public JSONObject updateRoleGroup(String roleId,
									  String parentid,
									  String code,
									  String name,
									  Session oSession,
									  List<RoleGroup> roleGroupList) {

		RoleGroup roleGroup= null;

		if (roleId != null) {
			authorityServer.getMediator().addLog(oSession,GlobalInfo.getUserInfo(), "auto_597");
			roleGroup = roleGroupDao.findById(oSession,roleId);
			if(roleGroup==null){
				roleGroup = getRoleGroup(parentid, oSession);
				roleGroup.setId(roleId);
				roleGroupDao.save(oSession,roleGroup);
			}else{
				roleGroupDao.update(oSession,roleGroup);
			}
		} else {
			roleGroup = getRoleGroup(parentid, oSession);
		}

		roleGroup.setCode(code);

		if(roleGroup.getCode() == null ||  roleGroup.getCode().isEmpty())
		{
			int nCount   =Integer.parseInt ( roleGroupDao.findCountBySql(oSession,"select count(*) from RoleGroup as E ").toString());

			String strNewCode = "";
			String hqlStr="";
			while(true)
			{
				strNewCode = "R"+nCount;

				hqlStr="select count(*) from RoleGroup as E where   (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + roleGroup.getId()+"\'";

				if( Integer.parseInt (roleGroupDao.findCountBySql(oSession,hqlStr).toString() )==0) {

					break;
				}
				else
				{
					nCount++;
				}

			}
			roleGroup.setCode(strNewCode);
		}

		roleGroup.setName(name);
		String countString = roleGroupDao.findCountBySql(oSession,"select count(*) from RoleGroup where code=?0 and id!=?1",
				roleGroup.getCode(), roleGroup.getId()).toString();
		int roleCount = Integer.parseInt(countString);
		String erroCodeString = ap.getMessage("3000_6", null, Locale.getDefault());
		if (roleId == null) {
			if (roleCount == 0) {
				roleGroupDao.save(oSession,roleGroup);
			} else {
				//roleGroupDao.getSession().clear();
				return OperResult.CreateResult(OperResult.Failed, erroCodeString);
			}
		} else {
			if (roleCount > 0) {
				//roleGroupDao.getSession().clear();
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("3000_6"));
			} else {
				roleGroupDao.update(oSession,roleGroup);
			}
		}
		if(roleGroupList!=null){
			roleGroupList.add(roleGroup);
		}
		return OperResult.CreateResult(OperResult.Success);
	}

	private RoleGroup getRoleGroup(String parentid, Session oSession) {
		RoleGroup roleGroup;
		authorityServer.getMediator().addLog(oSession, GlobalInfo.getUserInfo(), "auto_596");
		roleGroup = new RoleGroup();
		roleGroup.setId(UUID.randomUUID().toString());
		RoleGroup parentRoleGroup = roleGroupDao.findById(oSession,parentid);
		parentRoleGroup.getChildrenList().add(roleGroup);
		roleGroup.setParent(parentRoleGroup);
		return roleGroup;
	}

	public JSONObject addOrUpdataRoleGroupInner(HttpServletRequest request,Session oSession,List<RoleGroup> roleGroupList) {

		String roleId = request.getParameter("id");
		String parentid =request.getParameter("parentid");
		String code =request.getParameter("code");
		String name =request.getParameter("name");
		return updateRoleGroup(roleId,parentid,code,name,oSession,roleGroupList);
	}
	
	@Override
	public JSONObject addOrUpdataDepartMember() {
		// TODO Auto-generated method stub
		return null;
	}

	/**
	 * 初始化权限表格
	 */
	@Override
	public JSONObject queryAuthoritys(HttpServletRequest request) {
		// 表格初始化从中介者获取所有的AuthorityGroup

		List<AuthorityGroup> authorityGroup = authorityServer.getAllAuthorityCfg();// 从终结者取得权限组对象
		// 组装成json传递给前端
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		// List<Authority> oAuthorityList =authoritydao.findByHQL("from Employee",
		// nStartIndex, nRowsCount);

		//nTotalCount = Integer.parseInt(authoritydao.findCountByHQL("select count(*) from AuthorityItem").toString());
		for (AuthorityGroup iter : authorityGroup) {
			// AuthorityGroup ag=iter;
			if (iter == null) {
				continue;
			}
			for (AuthorityItem authorityItem : iter.getChildAuthorityItemList()) { // org.hibernate.LazyInitializationException:
																					// failed to lazily initialize a
																					// collection of role
				if(nTotalCount >= nStartIndex && nTotalCount< nStartIndex+nRowsCount ){
					DataRow oRow = oTable.newRow();
					oRow.setValue("id", authorityItem.getCode());
					oRow.setValue("AuthorityItem", LangHelper.getMessage(request, authorityItem.getName()));// 根据存储的资源文件key获取
					oRow.setValue("parameter", authorityItem.getParamurl());
					
					oRow.setValue("DataAuthorityRange", LangHelper.getMessageFromJSONArray( authorityItem.getDataRangeList(), new HashSet<String>(){{add("name");}}));

					oRow.setValue("authoritySet", "false");
					oRow.setValue("GroupName", LangHelper.getMessage(request, iter.getName()));
					oRow.setValue("AuthorityID", null);
					oRow.setValue("remark", authorityItem.getRemark());
					if(authorityItem.getPageName() != null)
					{
						oRow.setValue("PageName",  LangHelper.getMessage(request, authorityItem.getPageName()));
					}
					oTable.addRow(oRow);
				}
				nTotalCount++;
			}
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	/*
	 * @Autowired public RedisUtil redisUtil;
	 */
	/**
	 * 表格勾选添加权限
	 */
	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public String addAuthority(HttpServletRequest request, String data) {
		List<RoleGroup> rgList = new ArrayList<RoleGroup>();
		return  addAuthorityInner(roleGroupDao.getSession(),request,data,rgList);
	}

	public String addAuthorityInner(Session oSession,HttpServletRequest request, String data,List<RoleGroup> rgList) {

		JSONArray ary = JSONArray.parseArray(data);

		String roleId = request.getParameter("roleId");
		if (roleId == null) {
			return null;
		}
		RoleGroup rGroup = roleGroupDao.findById(oSession,roleId);
		for(int i=0; i<ary.size(); ++i)
		{
			String temp = ary.getString(i);
			if(temp == null){
				continue;
			}
			Authority nAuthority = authorityCfg.createAuthority(oSession,request, temp);

			if (nAuthority != null) {
				authoritydao.save(oSession,nAuthority);

				if(!rGroup.hasAuthority(nAuthority))
				{
					rGroup.getAuthorityList().add(nAuthority);
					// rGroup.getAuthorityItemList().add(nAuthority.getoAuthorityItem());
					roleGroupDao.saveOrUpdata(oSession,rGroup);
				}
				// 更新角色权限 
			} 
		}
		authorityServer.getMediator().addLog(oSession,GlobalInfo.getUserInfo(), "auto_598");
		authorityServer.reBuildAllAuthorityCache();//重新构造缓存
		
		rgList.add(rGroup);
		
		return OperResult.CreateResult(OperResult.Success).toString();
	}
	
	/**
	 * 查询角色
	 */
	@Override
	public JSONObject queryRoleGroups(HttpServletRequest request) {
		// TODO Auto-generated method stub

		return roleGroupDao.getRoot(request).getTreeJson();
	}

	/**
	 * 删除角色
	 */
	@Override
	public JSONObject delRoleGroup(HttpServletRequest request) {
		 
		return delRoleGroupInner(request,dao.getSession());
	}
	
	public JSONObject delRoleGroupInner(HttpServletRequest request,Session session) {
		// TODO Auto-generated method stub
		RoleGroup oRoleGroup = roleGroupDao.findById(session,request.getParameter("id").toString());
		if (oRoleGroup.getParent() == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage(request, "1000_4"));
		}
		if (oRoleGroup.getChildrenList().size() > 0 ) {
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_599")+"");
		}
		
		if(authorityServer.getMediator().hasRefMember(session,oRoleGroup.getId())){
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("x_0831")+"");
		}
		
		authorityServer.getMediator().addLog(session,GlobalInfo.getUserInfo(), "auto_600");
		oRoleGroup.getParent().getChildrenList().remove(oRoleGroup);
		oRoleGroup.setParent(null);
		roleGroupDao.delete(session,oRoleGroup);
		authorityServer.reBuildAllAuthorityCache();//重新构造缓存	
		return OperResult.CreateResult(OperResult.Success);
	}

	@Override
	public AuthorityGroup getAllAuthority() {
		// TODO Auto-generated method stu

		return authoritydao.findAuthoityGroupByName();
	}

	@Override
	public JSONObject saveOrUpdateAuthorityItem(AuthorityItem oItem) {
		// TODO Auto-generated method stub
		authorityItemDao.save(oItem);
		return new JSONObject();
	}

	@Override
	public JSONObject saveOrUpdateAuthorityAuthority(Authority oAuthority) {
		// TODO Auto-generated method stub
		authoritydao.save(oAuthority);
		return new JSONObject();
	}
	/*
	 * @Override
	 * 
	 * @Transactional(propagation = Propagation.REQUIRED, isolation =
	 * Isolation.REPEATABLE_READ) public AuthorityGroup
	 * getAuthorityGroupByDes(String pluginName) { // TODO Auto-generated method stu
	 * 
	 * return authorityGroupDao.findPluginAuthorityGroup(pluginName); }
	 */

	/**
	 * 权限表格初始化
	 */
	@Override
	public JSONObject selectAuthorityInit(HttpServletRequest request) {
		// TODO Auto-generated method stub
		List<AuthorityGroup> authorityGroup = authorityServer.getAllAuthorityCfg();
		JSONObject jsonObject = new JSONObject();
		JSONArray jsonArray = new JSONArray();
		jsonArray.add(authorityGroup);
		jsonObject.put("Group", jsonArray);
		return jsonObject;
	}

	/**
	 * 保存权限参数
	 */
	@Override
	public JSONObject saveAuthorityParam(HttpServletRequest request) { 
		return saveAuthorityParamInner(dao.getSession(),request);
	}
	
	
	public JSONObject saveAuthorityParamInner(Session oSession,HttpServletRequest request) {
		JSONObject jsonObject = new JSONObject();
		Enumeration paraNames = request.getParameterNames();
		while (paraNames.hasMoreElements()) {
			String paramName = (String) paraNames.nextElement();
			String[] paramValues = request.getParameterValues(paramName);
			StringBuilder stbBuilder = new StringBuilder();
			for (int i = 0; i < paramValues.length; i++) {
				if (paramValues.length > 0) {
					if (i > 0) {
						stbBuilder.append(",");
					}
					stbBuilder.append(paramValues[i]);
				}
			}
			jsonObject.put(paramName, stbBuilder.toString());
		}

		String itemId = request.getParameter("id");
		String roleId = request.getParameter("roleId");
		// AuthorityItem aItem=authorityItemDao.findById(itemId);
		// //hibernate根据ID从数据库表中获得类型信息，自动转型

		Authority authority = authoritydao.findAuthorityByRoleIDandItemID(oSession,itemId, roleId);// 子类Item中获取Authority和param,会创建新的authority实例
		if(authority.getoAuthorityItem().getHasBasicDataRange() != null && authority.getoAuthorityItem().getHasBasicDataRange()&& authority.getoAuthorityParam() == null)
		{
			authority.setoAuthorityParam(new BasicDataRangeAuthorityParam());
		}
		authority.getoAuthorityParam().parseJSONObject(jsonObject);
		
		if(request.getParameter("oper") != null && request.getParameter("value") != null)
		{
			if(request.getParameter("oper").equals("setDataAuthorityRange"))
			{
				authority.setDataRange(Integer.valueOf(request.getParameter("value")));
			}
		}
		authoritydao.saveOrUpdata(oSession,authority);
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getName() ));
		this.redisStringUtil.deleteRefKey (RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getSimpleName(), itemId ) );
		
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	@Autowired
	private RedisStringUtil redisStringUtil;

	/**
	 * 保存权限范围参数
	 */
	@Override
	public JSONObject batchUpdateAuthrityRange(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONObject data = JSON.parseObject(request.getParameter("data"));
		String itemId = request.getParameter("authoids");
		String roleId = request.getParameter("roleId");
		
		
		JSONArray aryList = JSONArray.parseArray(itemId);
		
		for(int i=0; i<aryList.size(); ++i)
		{
			 String iter = aryList.getString(i);
		 

			Authority authority = authoritydao.findAuthorityByRoleIDandItemID(iter, roleId);// 子类Item中获取Authority和param,会创建新的authority实例
			if(authority.getoAuthorityItem().getHasBasicDataRange() != null && authority.getoAuthorityItem().getHasBasicDataRange()&& authority.getoAuthorityParam() == null)
			{
				authority.setoAuthorityParam(new BasicDataRangeAuthorityParam());
			}
			if(authority.getoAuthorityItem().getHasBasicDataRange() != null && authority.getoAuthorityItem().getHasBasicDataRange())
			{ 
				if(request.getParameter("depid") != null && !request.getParameter("depid").isEmpty())
				{
					authority.getoAuthorityParam().parseJSONObject(JSONObject.parseObject(request.getParameter("depid"))); 
				}
				//题库中心无本人权限
				if((iter.equals("_Train_PRACTICE_MGR") ||
						iter.equals("_Train_PLANList") ||
						iter.equals("_Train_PLAN_REPORT_MGR") ||
						iter.equals("_Train_PLAN_WARN_REPORT_MGR"))
						&&Integer.valueOf(request.getParameter("type")).equals(3)) {
					continue;
				}
				 
				
				authority.setDataRange(Integer.valueOf(request.getParameter("type")));
		 
				authoritydao.saveOrUpdata(authority);
			}
			
		}
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getName() ));
		
		
		return OperResult.CreateResult(OperResult.Success);
	}
	/**
	 * 保存权限范围参数
	 */
	@Override
	public JSONObject updateAuthrityRange(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONObject data = JSON.parseObject(request.getParameter("data"));
		String itemId = request.getParameter("id");
		String roleId = request.getParameter("roleId");
		Authority authority = authoritydao.findAuthorityByRoleIDandItemID(itemId, roleId);// 子类Item中获取Authority和param,会创建新的authority实例
		AuthorityRangeParam ap=new AuthorityRangeParam();
		if(authority.getAuthRangeParam()!=null) {
			ap=(AuthorityRangeParam)authority.getAuthRangeParam();
			ap.getDeparts().clear();
		}else {
			ap.parseJSONObject(data);
			
		}
		
		Boolean self=data.getBooleanValue("self");
		ap.setDirectRangeSignal(self);
		ap.setJoined(data.getBoolean("join"));
		if(!self) {
			JSONObject ds=data.getJSONObject("depart");
			JSONArray ids=ds.getJSONArray("ids");
			Set<Department> departSet=new HashSet<Department>();
			for (int i = 0; i < ids.size(); i++) {
				String id=ids.getString(i);
				departSet.add(dao.findById(id, Department.class));
			}
			ap.setDeparts(departSet);
		}
		authority.setAuthRangeParam(ap);
		ap.setoAuthority(authority);
		dao.saveOrUpdate(ap);
		authoritydao.saveOrUpdata(authority);
		return OperResult.CreateResult(OperResult.Success);
	}
	@Override
	public JSONObject selAuthorityRangeInfo(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String itemId = request.getParameter("id");
		String roleId = request.getParameter("roleId");
		Authority authority = authoritydao.findAuthorityByRoleIDandItemID(itemId, roleId);// 子类Item中获取Authority和param,会创建新的authority实例
		if(authority==null) {
			return OperResult.CreateResult(OperResult.Failed);
		}
		JSONObject res=new JSONObject();
		if(authority.getAuthRangeParam()!=null) {
			res=authority.getAuthRangeParam().getJSONObject();
		}
		return res;
	}

	/**
	 * 删除权限
	 */
	@Override
	public String deleteAuthority(HttpServletRequest request) {
		return deleteAuthorityInner(dao.getSession(),request);
	}

	public String deleteAuthorityInner(Session oSession,HttpServletRequest request) {
 
		String roleID = request.getParameter("roleId");		
		String itemID = request.getParameter("id");	
		
		List<Authority> authList = authoritydao.getAuthorityIdList(oSession,roleID);
		
		
		JSONArray ary = JSONArray.parseArray(itemID);
				
		RoleGroup rGroup = roleGroupDao.findById(oSession,roleID);
		for(int i=0; i<ary.size(); ++i)
		{
			for (Authority authority : authList) {
				if (authority.getoAuthorityItem().getCode().equals(ary.getString(i))) {
					rGroup.getAuthorityList().remove(authority);//删除集合上对应权限
					try
					{
						authoritydao.delete(oSession,authority.getId());// 级联删除
					}
					catch(Exception ep)
					{
						
					}
					
					break;
				}
			}
		}
		authorityServer.getMediator().addLog(oSession,GlobalInfo.getUserInfo(), "auto_601");
		authorityServer.reBuildAllAuthorityCache();//重新构造缓存
	   return OperResult.CreateResult(OperResult.Success).toString();
	}
	
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}


	@Override
	public RoleGroup getTargetRoleGroup(Session oSession, String roleCode) {
		RoleGroup rGroup = null;
		if(StringUtils.isNotBlank(roleCode)){
			List<RoleGroup> rGroupList= roleGroupDao.findByHQL(oSession,"  from RoleGroup as Q where Q.code = \'"+roleCode+"\'");
			if(rGroupList != null && rGroupList.size() > 0){
				rGroup= rGroupList.get(0);
			}
		}
		if(rGroup == null){
			rGroup = roleGroupDao.findById(oSession,roleGroupDao.RootId);
		}		
		return rGroup;
	}


	@Override
	public RoleGroup checkTargetUserRole(Session oSession, RoleGroup sassRootRole, String userId,boolean needAdd) {
		RoleGroup rGroup = null;
		List<RoleGroup> rGroupList= roleGroupDao.findByHQL(oSession,"  from RoleGroup as Q where Q.ownerUserid =  \'"+userId+"\'");
		
		Map<String, Object> requestMap=new HashMap<String, Object>();
		
		if(rGroupList != null && rGroupList.size() > 0){
			rGroup= rGroupList.get(0);
			requestMap.put("id",  rGroup.getId());
			requestMap.put("code",  rGroup.getCode());	

		}else if( !needAdd){//目标用户的权限角色组不存在，则在根角色组下创建一个角色组	
			 return rGroup;
		}
		requestMap.put("parentid",  sassRootRole.getId());
		requestMap.put("name",  "SAAS_"+userId);
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
		List<RoleGroup>  rgList = new ArrayList<RoleGroup>();
		JSONObject resultObj= addOrUpdataRoleGroupInner(request,oSession,rgList);
		if(resultObj.getString("result").equals(OperResult.Success.toString()) && rgList.size() > 0 ){//执行成功
			rGroup = rgList.get(0);
			rGroup.setOwnerUserid(userId);
		}			
		
		return rGroup;
	}


	@Override
	public RoleGroup rebuildTargetUserRole(Session oSession, RoleGroup sassRootRole, String userId) {
		RoleGroup rGroup = null;
		List<RoleGroup> rGroupList= roleGroupDao.findByHQL(oSession,"  from RoleGroup as Q where Q.ownerUserid =  \'"+userId+"\'");

		Map<String, Object> requestMap=new HashMap<String, Object>();

		if(rGroupList != null && rGroupList.size() > 0){
			rGroup= rGroupList.get(0);
			Map<String, Object> req = new HashMap<String, Object>();
			req.put("id",  rGroup.getId());
 			HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), req);
 			delRoleGroupInner(request, oSession);

		}else {//目标用户的权限角色组不存在，则在根角色组下创建一个角色组	
			return rGroup;
		}
		requestMap.put("parentid",  sassRootRole.getId());
		requestMap.put("name",  "SAAS_"+userId);
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
		List<RoleGroup>  rgList = new ArrayList<RoleGroup>();
		JSONObject resultObj= addOrUpdataRoleGroupInner(request,oSession,rgList);
		if(resultObj.getString("result").equals(OperResult.Success.toString()) && rgList.size() > 0 ){//执行成功
			rGroup = rgList.get(0);
			rGroup.setOwnerUserid(userId);
		}			

		return rGroup;
	}

	
	@Override
	public void  addSaasCloudAuthority(Session oSession, RoleGroup userRoleGroup, Set<String> userCloudSet,IMediator mediator) {
		 
		JSONArray cloudIDArray = new JSONArray();
		mediator.getCloudIdByCode(oSession,userCloudSet,cloudIDArray);
		
		List<RoleGroup> rgList = new ArrayList<RoleGroup>();
		Map<String, Object> requestMap=new HashMap<String, Object>();
		requestMap.put("roleId",  userRoleGroup.getId());
 		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
		
 		String itemId = "Remote_200015";
 		JSONArray ary = new JSONArray();
 		ary.add(itemId);
 		//添加云培训的权限项
 		addAuthorityInner(oSession,request,ary.toJSONString(),rgList);
 		userRoleGroup = rgList.get(0);
		//设置权限项的范围，设置自定义参数
 		Map<String, Object> requestMap2=new HashMap<String, Object>();
 		requestMap2.put("id",  itemId);
		requestMap2.put("roleId",  userRoleGroup.getId());
		requestMap2.put("oper",  "setDataAuthorityRange");
		requestMap2.put("value",  "5");
		requestMap2.put("data",  cloudIDArray.toJSONString());
		
 		HttpServletRequest request2 = new ParameterRequestWrapper(new CustomRequest(), requestMap2);
 		
		saveAuthorityParamInner(oSession,request2);
	}


	@Override
	public void delSaasCloudAuthority(Session oSession, String itemId, RoleGroup userRoleGroup) {
		Map<String, Object> requestMap=new HashMap<String, Object>();
		requestMap.put("roleId",  userRoleGroup.getId());
		JSONArray array = new JSONArray();
		array.add(itemId);
		requestMap.put("id",  array);
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
		deleteAuthorityInner(oSession, request);
	}


	@Override
	public String hasCloudRight(HttpServletRequest request) {
		 
		String nodeid = request.getParameter("id");
		Employee emp =dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		Set<String> saasCodeSet = emp.getValidSaasAppCode();
		
		if(saasCodeSet != null && saasCodeSet.size() > 0) {
			JSONArray cloudIDArray = new JSONArray();
			
			Set<String> nodeCodeSet =new HashSet<String>();
			this.authorityServer.getMediator().getAuthoritySaasInfo(nodeCodeSet);//云培训
			
			this.authorityServer.getMediator().getCloudIdByCode(dao.getSession(),nodeCodeSet,cloudIDArray);
			
			for (int i = 0; i < cloudIDArray.size(); ++i) {
				JSONObject obj = cloudIDArray.getJSONObject(i);
				String nodeIds = obj.getString("nodeid");
				if(StringUtils.isNotBlank(nodeIds) && nodeIds.equals(nodeid)) {
					return "1";
				}
			}
		}
		
		
		
		return hasRight(request);
	}

	/**
	 * 查询任务导航权限以及和当前人员同一角色组下其它人员
	 * @param id 人员id
	 * @return resultObj
	 */
	@Override
	public JSONObject getTaskNavAuthority(String id) {
		if (StringUtils.isBlank(id)) {
			return OperResult.CreateResult(OperResult.Failed, "id" + LangHelper.getMessage("auto_1421"));
		}
		JSONObject resultObj = new JSONObject();
		Employee employee = dao.findById(id, Employee.class);
		if (employee == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0846"));
		}
		resultObj.put("effectOrRevokeTaskAuthority", authorityServer.hasAuthority(id, "Effect_Or_Revoke_Task_Management_Code"));
		resultObj.put("publishTaskAuthority", authorityServer.hasAuthority(id, "Publish_Task_Management_Code"));
		resultObj.put("addTaskGroup", authorityServer.hasAuthority(id, "Add_Task_Management_Group_Code"));
		resultObj.put("updateTaskGroup", authorityServer.hasAuthority(id, "Update_Task_Management_Group_Code"));
		resultObj.put("deleteTaskGroup", authorityServer.hasAuthority(id, "Delete_Task_Management_Group_Code"));
		resultObj.put("publishOperationNavAuthority", authorityServer.hasAuthority(id, "Publish_Operation_Nav_Code"));
		resultObj.put("addOperationNavGroup", authorityServer.hasAuthority(id, "Add_Operation_Nav_Group_Code"));
		resultObj.put("updateOperationNavGroup", authorityServer.hasAuthority(id, "Update_Operation_Nav_Group_Code"));
		resultObj.put("deleteOperationNavGroup", authorityServer.hasAuthority(id, "Delete_Operation_Nav_Group_Code"));
		// 当前人员所属权限组的其他人员
		JSONArray data = new JSONArray();
		List<RoleGroup> roleGroupList = dao.findByHQL("from RoleGroup", RoleGroup.class);
		for (RoleGroup roleGroup : roleGroupList) {
			if (roleGroup.getEmployeeSet().contains(employee)) {
				JSONObject jsonObject = new JSONObject();
				jsonObject.put("id", roleGroup.getId());
				roleGroup.getEmployeeSet().remove(employee);
				JSONArray employeeIdList = new JSONArray();
				for (Employee emp : roleGroup.getEmployeeSet()) {
					employeeIdList.add(emp.getId());
				}
				jsonObject.put("employeeIdList", employeeIdList);
				data.add(jsonObject);
			}
		}
		resultObj.put("data", data);
		resultObj.put("userIP", CommonHelper.getRealIp(GlobalInfo.getRequest()));

		return resultObj;
	}

	/**
	 * 打开桌面助手
	 * @return
	 */
	public JSONObject openDesktopAssistant() {
		JSONObject resultObj = new JSONObject();
		resultObj.put("userId", GlobalInfo.getUserInfo());
		resultObj.put("userName", GlobalInfo.getUserName());
		try {
			String command = "D:\\install\\taskManagement\\ruleControl-2.0.0.exe";
			ProcessBuilder processBuilder = new ProcessBuilder(command, GlobalInfo.getUserInfo(), GlobalInfo.getUserName());
			// 启动进程
			Process process = processBuilder.start();
//			int exitCode = process.waitFor();
//			resultObj.put("exitCode", exitCode);
//			System.out.println(exitCode);
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, e.getMessage());
		}

		return resultObj;
	}
}
