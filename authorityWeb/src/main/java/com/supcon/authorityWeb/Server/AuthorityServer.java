package com.supcon.authorityWeb.Server;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import java.util.Map;

import java.util.Set;

import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityWeb.Dao.AuthorityDao;
import com.supcon.authorityWeb.Dao.AuthorityGroupDao;
import com.supcon.authorityWeb.Dao.AuthorityItemDao;
import com.supcon.authorityWeb.Dao.RoleGroupDao;
import com.supcon.authorityWeb.Entity.AuthoritySubItem;
import com.supcon.authorityWeb.Entity.MemberManageSubItem;
import com.supcon.organizeEntity.RoleGroup;

import com.supcon.authorityWeb.Entity.Param.AuthorityRangeParam;

import com.supcon.authorityWeb.Service.AuthorityMgrService;
import com.supcon.authorityWeb.Service.RoleGroupService;
import com.supcon.authorityWeb.cache.CacheMgr;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisMapUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.Visitor;
import com.supcon.organizeEntity.VisitorCompany;
import com.supcon.organizeWeb.dao.EmployeeDao;

//配置权限
/**
 * @author liyiwei
 *
 */
@Component
@Transactional
public class AuthorityServer implements IWebServer {
	
	@Autowired
	private MQSender mqsender;
	
	@Autowired
	private AuthorityMgrService authoritymgr;
	
	@Autowired
	private RoleGroupService roleGroupService;

	/**
	 * 应用上下文类
	 */

	@Autowired
	private RedisMapUtil redisMapUtil;
	@Autowired
	private RedisStringUtil redisStringUtil;

	@Autowired
	ApplicationContext ap;

	@Autowired
	public AuthorityMgrService authorityMgrService;

	@Autowired
	public AuthorityGroupDao authorityGroupDao;

	@Autowired
	private AuthorityItemDao authorityItemDao;

	@Autowired
	private AuthorityDao authorityDao;
	@Autowired
	private RoleGroupDao roleGroupDao;
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	private BaseDaoNoGenericsImp dao;
	private List<AuthorityGroup> authorityGroup;

	@Resource
	private SessionFactory sessionFactory;

	private IMediator mediator;

	public IMediator getMediator() {
		return mediator;
	}

	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}

	/**
	 * @return初始化返回权限项
	 */
	public List<AuthorityGroup> getAllAuthorityCfg() {
		// 调用中介者服务返回所有插件支持的权限
		authorityGroup = mediator.getAllAuthorityCfg();

		return authorityGroup;
		/*
		 * //更新权限项至数据库中 for (AuthorityGroup ag : authorityGroup) {
		 * authorityMgrService.saveOrUpdate(ag); }
		 */
	}

	/**
	 * 初始化菜单栏
	 * 
	 * @param oJSONArray--外部传参，内部赋值 根据登录人员ID判断权限
	 */
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		// if not authorityManage do not add it；
		// if (mediator.hasAuthority("200014")) {//人员管理，add by chenzhuo at 20200304

		JSONObject oEmployeeNode = new JSONObject();
		oEmployeeNode.put("id", "oEmployeeNode");
		oEmployeeNode.put("name", "1000_employeemgr");
		oEmployeeNode.put("icon", "fa fa-user");
		JSONArray EmployeeChildAry = new JSONArray();
		if (mediator.hasAuthority("100015")) {// modify by chenzhuo at 20200304,100011->100015
			JSONObject oRoleNode = new JSONObject();
			oRoleNode.put("id", "oRoleNode");
			oRoleNode.put("name", "2000_AuthorityMgr");
			oRoleNode.put("url", "authorityWeb/AuthorityRoleGroupManage.jsp");
			oRoleNode.put("icon", "fa fa-user-plus");
			EmployeeChildAry.add(oRoleNode);
			oEmployeeNode.put("children", EmployeeChildAry);
		}
		if (EmployeeChildAry.size() > 0)// 有子节点才添加人员管理节点
		{
			oJSONArray.add(oEmployeeNode);
		}
		// }
	}

	/**
	 * 权限模块权限组初始化
	 */
	@Override
	@Transactional
	public AuthorityGroup init() {

		AuthorityGroup oGroup = new AuthorityGroup();
		AuthorityItem oItem1 = new AuthoritySubItem();// {{ //新建权限项
		AuthorityItem oItem2 = new AuthoritySubItem();// {{ //新建权限项
		AuthorityItem oItem3 = new AuthoritySubItem();
		AuthorityItem oItem4 = new MemberManageSubItem();
		AuthorityItem oItem5 = new AuthoritySubItem();// 查看权限管理权限
		// oGroup.setName(ap.getMessage("3000_1",new String[]
		// {""+LangHelper.getMessage("3000_29")+"1"},Locale.getDefault()));
		oGroup.setName("3000_1");
		oGroup.setDes("Authority_Plugin");
		oGroup.setId("10001");
		// oItem1.setId(UUID.randomUUID().toString());
		oItem1.setDesc("Add");
		oItem1.setName("3000_2");
		oItem1.setCode("100011");
		oItem1.setPageName("3000_1");
		// oItem1.setParamurl("/mainFrame/authorityWeb/addAuthorityParam.jsp");

		// oItem2.setId(UUID.randomUUID().toString());
		oItem2.setName("3000_3");
		oItem2.setDesc("Delete");
		oItem2.setCode("100012");
		oItem2.setPageName("3000_1");
		// oItem2.setParamurl("/mainFrame/authorityWeb/deleteAuthorityParam.jsp");

		oItem3.setName("3000_4");
		oItem3.setDesc("update");
		oItem3.setCode("100013");
		oItem3.setPageName("3000_1");
		// oItem3.setParamurl("/mainFrame/authorityWeb/updateAuthorityParam.jsp");

		oItem4.setName("3000_5");
		oItem4.setDesc("Manager");
		oItem4.setCode("100014");
		oItem4.setPageName("3000_1");
		// oItem4.setParamurl("/mainFrame/authorityWeb/MemberManageParam.jsp");

		oItem5.setName("3000_1");
		oItem5.setDesc("authorityPage");
		oItem5.setCode("100015");
		oItem5.setPageName("3000_1");

		oItem1.setOwner(oGroup);
		oItem2.setOwner(oGroup);
		oItem3.setOwner(oGroup);
		oItem4.setOwner(oGroup);
		oItem5.setOwner(oGroup);

		List<AuthorityItem> itemList = oGroup.getChildAuthorityItemList();
		itemList.add(oItem5);
		itemList.add(oItem1);
		itemList.add(oItem2);
		itemList.add(oItem3);
		itemList.add(oItem4);

		findAllAuthorityItemByRoleGroup();// 设置所有用户对应的权限组缓存
		return oGroup;
		// 初始化函数获取生成各个模块的权限项和参数,
		// AuthorityGroup authrityGroup=authorityMgrService.getAllAuthority();
		/*
		 * AuthorityGroup
		 * oGroup=authorityGroupDao.findPluginAuthorityGroup("Authority_Plugin");
		 * AuthorityItem oItem1 = new AuthorityItem () ;//{{ //新建权限项 AuthorityItem
		 * oItem2 = new AuthorityItem () ;//{{ //新建权限项或从数据库中获取 List<AuthorityItem>
		 * oList=new ArrayList<>(); List<AuthorityItem> oEList; oList.add(oItem1);
		 * oList.add(oItem2); //oItem1.setId(UUID.randomUUID().toString());
		 * 
		 * oItem1.setDesc(""+LangHelper.getMessage("3000_3")+"");
		 * oItem1.setName(""+LangHelper.getMessage("3000_3")+"");
		 * oItem1.setParamurl("/mainFrame/authorityWeb/updataAuthorityParam.jsp");
		 * //oItem2.setId(UUID.randomUUID().toString());
		 * 
		 * oItem2.setName(""+LangHelper.getMessage("3000_2")+"");
		 * oItem2.setDesc(""+LangHelper.getMessage("3000_2")+"");
		 * oItem2.setParamurl("/mainFrame/authorityWeb/addAuthorityParam.jsp");
		 * if(oGroup==null) {
		 * 
		 * }};//不存在则新建权限组 save
		 * 
		 * oGroup=new AuthorityGroup(); oItem1.setCode(1); oItem2.setCode(2);
		 * oGroup.getChildAuthorityItemList().add(oItem1);
		 * oGroup.getChildAuthorityItemList().add(oItem2); } else {
		 * oEList=oGroup.getChildAuthorityItemList(); int
		 * listSize=(oList.size()>oEList.size())?oEList.size():oList.size(); for (int i
		 * = 0; i < listSize; i++) { oList.get(i).setCode(oEList.get(i).getCode());
		 * //updata } oGroup.setChildAuthorityItemList(oList); }
		 * oItem1.setOwner(oGroup); oItem2.setOwner(oGroup);
		 * oGroup.setName(""+LangHelper.getMessage("3000_1")+"");
		 * oGroup.setDes("Authority_Plugin"); return oGroup;
		 */

	}

	/**
	 * 初始化完毕后，保存或更新权限项
	 */
	public void saveOrUpdataAllAuthority() {
		// 权限项主键为手动指定
		for (AuthorityGroup ag : getAllAuthorityCfg()) {
			if (ag != null) {

				for (AuthorityItem aItem : ag.getChildAuthorityItemList()) {
					// if(aItem.getCode()==null)
					authorityItemDao.saveOrUpdata(aItem);

				}
				authorityGroupDao.saveOrUpdata(ag);

			}
		}
	}

	/**
	 * 根据权限组ID查询权限组
	 * 
	 * @param id 权限组id
	 * @return 返回权限组
	 */
	public AuthorityGroup findAuthorityGroupById(String id) {
		// TODO Auto-generated method stub
		return authorityGroupDao.findById(id);
	}

	public AuthorityItem findAuthorityItemById(String id) {
		// TODO Auto-generated method stub
		return authorityItemDao.findById(id);
	}

	public void saveGroup(AuthorityGroup ag) {
		// TODO Auto-generated method stub
		authorityGroupDao.save(ag);
	}

	public void saveItem(AuthorityItem ai) {
		// TODO Auto-generated method stub
		authorityItemDao.save(ai);
	}

	public void updataItem(AuthorityItem ai) {
		// TODO Auto-generated method stub
		authorityItemDao.update(ai);
	}

	public void updateGroup(AuthorityGroup ag) {
		// TODO Auto-generated method stub
		authorityGroupDao.update(ag);
	}

	public List<RoleGroup> findRoleByUserID(String userId) {
		// TODO Auto-generated method stub
		return roleGroupDao.findRoleByUserID(userId);
	}
	public List<RoleGroup> findRoleByUserID(Session oSession,String userId) {
		// TODO Auto-generated method stub
		return roleGroupDao.findRoleByUserID(oSession,userId);
	}
	public List<String> findRoleIDSByUserID(Session oSession,String userId) {
		// TODO Auto-generated method stub
		return roleGroupDao.findRoleIDSByUserID(oSession,userId);
	}
	public void delEmployeeInRoleGroup(Session oSession,String userId,String roleId) {

		roleGroupService.delEmployeeInRoleGroupInner(oSession,null,userId,roleId);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void saveOrUpdataAllAuthority(List<AuthorityGroup> authorityGroups) {

		for (AuthorityGroup authorityGroup : authorityGroups) {
			if (authorityGroup == null) {
				continue;
			}
			if (authorityGroup.getId() == null || authorityGroup.getId().isEmpty()) {
				continue;
			}
			try {

				AuthorityGroup ag = findAuthorityGroupById(authorityGroup.getId());
				if (ag == null) {
					saveGroup(authorityGroup);
					for (AuthorityItem authorityItem : authorityGroup.getChildAuthorityItemList()) { // 先保存成员集合

						saveItem(authorityItem);
					}

				} else {

					for (AuthorityItem authorityItem : authorityGroup.getChildAuthorityItemList()) {
						AuthorityItem ai = findAuthorityItemById(authorityItem.getCode());
						if (ai == null) {
							saveItem(authorityItem);
						} else {
							ai.setName(authorityItem.getName());
							ai.setDes(authorityItem.getDes());
							ai.setParamurl(authorityItem.getParamurl());
							ai.setAutoRange(authorityItem.getAutoRange());
							ai.setHasBasicDataRange(authorityItem.getHasBasicDataRange());
							ai.setRemark(authorityItem.getRemark());
							updataItem(ai);
						}
					}

					updateGroup(ag);
				}

			} catch (Exception e) {
			}
		}
	}

	public Boolean hasAuthority(String authorityItemName) {
 		 
		return hasAuthority(authorityItemName,false);
	}

	/*
	 * fromPage: true，前端请求过来，跳过containShowMenuCode；false:后台请求，需要判断containShowMenuCode
	 * 
	 * */
	public Boolean hasAuthority(String authorityItemName ,Boolean fromPage) {
		// TODO Auto-generated method stub
		String userId = GlobalInfo.getUserInfo();

		/**************************/
		if (CommonHelper.containDefaultShowMenuCode(authorityItemName)) {// 包含需要默认显示的菜单项id则
			return true;
		}
		
		if ( !fromPage && !CommonHelper.containShowMenuCode(authorityItemName)) {// 不包含需要显示的菜单项id则返回false
			return false;
		}

		if (this.mediator.curUserisAdmin()) {// 判断是否为管理员
			return true;
		}
		return hasAuthority(userId, authorityItemName);

	}
	
	/*判断指定用户是否包含对应的权限
	 * 返回值：
	 * 2：系统默认权限
	 * 3：管理员权限
	 * 1：普通用户拥有该权限
	 * 0：普通用户不拥有该权限
	 */
	public Integer userHasAuthority(String userId ,String authorityItemName) {
		// TODO Auto-generated method stub
 
		/**************************/
		if (CommonHelper.containDefaultShowMenuCode(authorityItemName)) {// 包含需要默认显示的菜单项id则
			return 2;
		}
		
		if (this.mediator.curUserisAdmin(userId)) {// 判断是否为管理员
			return 3;
		}
		
		return hasAuthority(userId, authorityItemName)  ? 1 : 0;

	}
	
	public boolean hasAuthority(String userId, String authorityItemName) {
		// TODO Auto-generated method stub

		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() + "_Employee_", userId);

		return this.redisMapUtil.getHashMap(strKey).containsKey(authorityItemName);
		/*
		 * 
		 * @SuppressWarnings("unchecked")
		 * 
		 * HashSet<String> set=(HashSet<String>)
		 * CacheMgr.getInstance().getValue(userId); if(set !=null ){
		 * if(set.contains(authorityItemName)){ return true; } }
		 * 
		 * 
		 * return false;
		 */
	}
	
/*	public String hasAuthority(String userId , String authorityItemName) {
	 

		*//**************************//*
		if (CommonHelper.containDefaultShowMenuCode(authorityItemName)) {// 包含需要默认显示的菜单项id则
			return 1;
		}
		
		if ( !CommonHelper.containShowMenuCode(authorityItemName)) {// 包含需要显示的菜单项id则返回false
			return false;
		}

		if (this.mediator.curUserisAdmin()) {// 判断是否为管理员
			return true;
		}
		return hasAuthority(userId, authorityItemName);

	}*/

	/* 获取所有权限信息 */
	@SuppressWarnings("unchecked")
	public Boolean getAuthorityInfo(String authorityItemCode, ArrayList<JSONObject> oParamList) {
		// TODO Auto-generated method stub
		String userId = GlobalInfo.getUserInfo();

		if(StringUtils.isBlank(userId)) {
			return true;
		}
		

		if (this.mediator.curUserisAdmin()) {
			return true;
		}

		// 获取人员对应的角色组
		Employee emp = employeeDao.findById(userId);

		List<RoleGroup> sList = roleGroupDao.queryListByHql(emp);
		

		// oParamList = new ArrayList<JSONObject>();

		for (int i = 0; i < sList.size(); i++) {
			List<Authority> authorityList = authorityDao.getAuthorityIdList(sList.get(i).getId());

			for (Authority iter : authorityList) {
				if (iter.getoAuthorityItem().getCode().equals(authorityItemCode)) {
					if(iter.getDataRange() == null || iter.getDataRange() == 0) {//全部权限，不区分参数
						oParamList.clear();
						return true;
					}
					
					if (iter.getoAuthorityParam() != null) {
						oParamList.add(iter.getoAuthorityParam().getJSONObject());
					}
				}
			}
		}
		return true;
	}

	
	//获取人员saas权限对应的云培训列表
	public void getAuthoritySaasInfo(Set<String> nodeCodeSets) {
		String userId = GlobalInfo.getUserInfo();

		if(StringUtils.isBlank(userId)) {
			return;
		}
		
		// 获取人员对应的角色组
		Employee emp = employeeDao.findById(userId);

		Set<String> saSet = emp.getSaasAppCodeSet();
		JSONObject maps = GlobalInfo.getSaasOTSCloudCodeMaps();
		if(saSet != null) {
			for(String saasCode :saSet) {
				if(maps.containsKey(saasCode)) {
					String nodeCode = maps.getString(saasCode);
					nodeCodeSets.add(nodeCode);
				}
			}
			
		}
	  

	}
	
	public JSONObject getAuthorityRangeInfo(String authorityItemCode) {
		String userId = GlobalInfo.getUserInfo();
		JSONObject ret = new JSONObject();

		if (this.mediator.curUserisAdmin()) {
			ret.put(Authority.isaddmin, "true");
			return ret;
		}

		Employee emp = employeeDao.findById(userId);

		List<RoleGroup> sList = roleGroupDao.queryListByHql(emp);

		Set<RoleGroup> set = new HashSet<RoleGroup>();

		for (RoleGroup iter : sList) {
			if (!set.contains(iter)) {
				set.add(iter);
			}
			RoleGroup Temp = iter;
			;
			while (Temp != null) {
				if (!set.contains(Temp)) {
					set.add(Temp);
				}
				Temp = Temp.getParent();
			}
		}

		for (RoleGroup Riter : set) {
			List<Authority> authorityList = authorityDao.getAuthorityIdList(Riter.getId());

			for (Authority iter : authorityList) {
				if (iter.getoAuthorityItem().getCode().equals(authorityItemCode)) {
					iter.parseParmeAndGetEmployeeRange(ret);
				}
			}
		}

		return ret;
	}

	public boolean getAuthorityRangeInfo(String authorityItemCode, Set<String> employeeIDSet, Set<String> depIDSet) {

		JSONObject dataRangeAry = getAuthorityRangeInfo(authorityItemCode);

		if (dataRangeAry.containsKey(Authority.isaddmin) && dataRangeAry.getBooleanValue(Authority.isaddmin)) {
			return true;
		} else {

			if (dataRangeAry.containsKey(Authority.onlyuser) && dataRangeAry.getBooleanValue(Authority.onlyuser)) {
				employeeIDSet.add(GlobalInfo.getUserInfo());
			}
			if (dataRangeAry.containsKey(Authority.userDpe) && dataRangeAry.getBooleanValue(Authority.userDpe)) {
				Employee temp = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

				if (temp.getDepartment() != null) {
					depIDSet.add(temp.getDepartment().getId());
				}

			}
			if (dataRangeAry.containsKey(Authority.userDpeAndChild)
					&& dataRangeAry.getBooleanValue(Authority.userDpeAndChild)) {
				Employee temp = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

				if (temp.getDepartment() != null) {
					List<Department> depList = new ArrayList<Department>();

					temp.getDepartment().getAllChildrenList(depList);
					for (Department iter : depList) {
						depIDSet.add(iter.getId());
					}

				}

			}
			if (dataRangeAry.containsKey(Authority.customDep)) {
				JSONArray ary = dataRangeAry.getJSONArray(Authority.customDep);

				for (int i = 0; i < ary.size(); ++i) {
					depIDSet.add(ary.getString(i));
				}
			}
			if (dataRangeAry.containsKey(Authority.company)) {
				depIDSet.add(Authority.company);
			}

		}
		return false;

	}

	public Boolean getAuthorityRangeInfo(String authorityItemCode, Set<String> ranges) {
		String userId = GlobalInfo.getUserInfo();
		if (this.mediator.curUserisAdmin()) {
			return true;
		}
		// 获取人员对应的角色组
		Employee emp = employeeDao.findById(userId);

		List<RoleGroup> sList = roleGroupDao.queryListByHql(emp);
		Set<AuthorityRangeParam> oParamList = new HashSet<AuthorityRangeParam>();
		for (int i = 0; i < sList.size(); i++) {
			List<Authority> authorityList = authorityDao.getAuthorityIdList(sList.get(i).getId());

			for (Authority iter : authorityList) {
				if (iter.getoAuthorityItem().getCode().equals(authorityItemCode)) {
					if (iter.getAuthRangeParam() != null) {
						oParamList.add((AuthorityRangeParam) iter.getAuthRangeParam());
					} else {
						return true;
					}
				}
			}
		}
		// 取最高范围,返回与指定部门集合
		if (oParamList.stream().anyMatch(x -> x.getDirectRangeSignal())) {
			ranges.add(emp.getDepartment().getId());
			if (oParamList.stream().anyMatch(x -> x.getJoined())) {
				List<Department> ds = new ArrayList<Department>();
				emp.getDepartment().getAllChildrenList(ds);
				ranges.addAll(ds.stream().map(x -> x.getId()).collect(Collectors.toSet()));
			}
		}
		for (AuthorityRangeParam js : oParamList) {
			// 合并权限范围

			ranges.addAll(js.getRange().stream().map(x -> x.getId()).collect(Collectors.toSet()));
		}
		return true;
	}

	public int hasRelative(String emOrDepId, int tag) {
		String sqlString = "";
		if (tag != 0) {
			sqlString = "Select count(*) from rolegroup_department where department_id=?0";
		} else {
			sqlString = "Select count(*) from rolegroup_employee where employee_id=?0";
		}
		int sNumber = roleGroupDao.findCountBySql(sqlString, emOrDepId);

		return sNumber;

	}

	// 返回所有权限项
	public List<String> findAllAuthorityItemCode() {

		String hqlString = "select code from authorityItem";
		List<String> authorityList = authorityItemDao.findAllAuthorityItemCode(hqlString);
		return authorityList;
	}

	public List<RoleGroup> findRoleByDepID(String depID) {
		return roleGroupDao.findRoleByDepID(depID);
	}

	// 递归查询所有角色组对应的权限项和所对应的用户
	public void findAllAuthorityItemByRoleGroup() {
		List<RoleGroup> role = roleGroupDao.findByHQL("from RoleGroup where id='" + roleGroupDao.RootId + "'");// 根节点角色
		
		//清楚缓存完成标记
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,Authority.class.getSimpleName() + RedisKeyEnum._completeSignal_);
		
		this.redisMapUtil.delete(strKey);
		
		if (role != null && role.size() > 0) {
			RoleGroup roleRoot = role.get(0);
			recursionRole(roleRoot, null);
		}
		this.redisStringUtil.set(strKey, "");
	}

	// 递归实现角色继承关系
	/// RoleGroup roleRoot:传递过来的角色节点
	///  HashMap<String,Set<String>> set：父节点的所有权限项集合，以及权限项对应的角色组集合
	public void recursionRole(RoleGroup roleRoot,Map<String,Set<String>> set) {
		List<Authority> authList = roleRoot.getAuthorityList();
		//记录权限项和对应的角色组集合
		Map<String,Set<String>> authItemSet = new HashMap<String,Set<String>>();
			//用户集合
		HashSet<String> empSet = new HashSet<String>();
		if (authList != null) {
			// 获取该角色下的所有权限项
			for (Authority auth : authList) {
				String aCode = auth.getoAuthorityItem().getCode();
				authItemSet.put(aCode, new HashSet<String>(Arrays.asList(roleRoot.getId())));
			}
		}
		if (set != null && !set.isEmpty()) {// 权限项集合authItemSet添加继承自父节点传过来的权限项集合set
			for (String s : set.keySet()) {
//				authItemSet.add(s);
				Set<String> parantRoleIdSet = set.get(s);		
				Set<String> currentRoleIdSet = authItemSet.containsKey(s) ? authItemSet.get(s) : new HashSet<String>();				
				if(parantRoleIdSet != null) {
					for(String elemet : parantRoleIdSet) {
						currentRoleIdSet.add(elemet);
					}
				}	
				//更新集合中的值
				authItemSet.put(s,currentRoleIdSet);
			}
		}

		// 获取该权限组下的所有用户ID
		List<Employee> empList = roleRoot.getEmployeeList();
		if (empList != null) {
			for (Employee e : empList) {
				if (e.getnState().equals(EmployeeState.WORK)) {// 只存储在职人员权限
					empSet.add(e.getId());
				}
			}
		}
		List<Department> depList = roleRoot.getDepartmentList();
		if (depList != null) {
			for (Department d : depList) {
				List<Employee> empListInDep = d.getEmployeeListEx();
				if (empListInDep != null) {
					for (Employee e : empListInDep) {
						if (e.getnState().equals(EmployeeState.WORK)) {// 只存储在职人员权限
							empSet.add(e.getId());
						}
					}
				}
			}
		}

		List<VisitorCompany> companyList = roleRoot.getVisitorCompanyList();
		if (companyList != null) {
			for (VisitorCompany d : companyList) {
				List<Employee> empListInDep = d.getEmployeeListEx();
				if (empListInDep != null) {
					for (Employee e : empListInDep) {
						if (e.getnState().equals(EmployeeState.WORK)) {// 只存储在职人员权限
							empSet.add(e.getId());
						}
					}
				}
			}
		}

		List<Visitor> visitorList = roleRoot.getVisitorList();
		if (visitorList != null) {
			for (Visitor e : visitorList) {
				if (e.getnState().equals(EmployeeState.WORK)) {// 只存储在职人员权限
					empSet.add(e.getId());
				}
			}
		}

		List<Quarters> quarterList = roleRoot.getQuarterList();
		if (quarterList != null) {
			for (Quarters q : quarterList) {

				for (Employee e : q.getEmployeeMapEx()) {// 获取职位下的所有任务
					if (e.getnState().equals(EmployeeState.WORK)) {// 只存储在职人员权限
						empSet.add(e.getId());
					}
				}
			}
		}

		if (!empSet.isEmpty() && !authItemSet.isEmpty()) {
			for (String e : empSet) {

				String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
						Authority.class.getSimpleName() + "_Employee_", e);

				Map<Object, Object> aset = this.redisMapUtil.getHashMap(strKey);
				if (aset == null) {
					aset = new HashMap<Object, Object>();
				}

				for (String str : authItemSet.keySet()) {
					//aset.put(str, str);

					Set<String> maps= aset.get(str) == null  ?  new HashSet<String>() :  new HashSet<String>(Arrays.asList(aset.get(str).toString().split(",")));
 
					Set<String> currentSet = authItemSet.get(str);
					if(currentSet != null){
						for(String elem : currentSet) {
							maps.add(elem);
						}
					}
					aset.put(str, maps.stream().collect(Collectors.joining(",")));

				}
				//只更新了父角色组，子角色组未更新，导致权限异常
				this.redisMapUtil.setKey(strKey, aset);
			}	
		}
		/*
		 * 
		 * 
		 * CacheMgr cacheMgr=CacheMgr.getInstance(); if(!empSet.isEmpty() &&
		 * !authItemSet.isEmpty()){ for(String e:empSet){ HashSet<String> aset=
		 * (HashSet<String>) cacheMgr.getValue(e); if(aset !=
		 * null){//已有该用户存值，则将新加的集合添加到原来存储的集合中，而不是替换原来的整个集合 for(String str: authItemSet){
		 * aset.add(str); } cacheMgr.addCache(e, aset); }else{ cacheMgr.addCache(e, new
		 * HashSet<String>(authItemSet)); } } }
		 */
		List<RoleGroup> childrenRgList = roleRoot.getChildrenList();
		if (childrenRgList != null) {
			for (RoleGroup crg : childrenRgList) {
				recursionRole(crg, authItemSet);// 遍历子节点
			}
		}

	}

	public void reBuildAllAuthorityCache() {

		// reBuildAllAuthorityCacheImpl();
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
			@Override
			public void afterCommit() {

				Map<String, Object> event = new HashMap<String, Object>();
				event.put("type", AuthorityEventListener.Event_reBuildAllAuthorityCache);

				getMqsender().send(AuthorityEventListener.AuthorityEventTopic, "", event);
			}

		});
		// Map<String, Object> event = new HashMap<String, Object>();
		/// event.put("type", AuthorityEventListener.Event_reBuildAllAuthorityCache);
		// event.put("transaction",
		// TransactionAspectSupport.currentTransactionStatus());

		// getMqsender().send(AuthorityEventListener.AuthorityEventTopic, "", event);

	}

	public void reBuildAllAuthorityCacheImpl() {

		String loginId = GlobalInfo.getUserInfo();

		try {
			// CommonHelper.lock.lock();
			// @SuppressWarnings("unchecked")
			// HashSet<String> setTemp=(HashSet<String>)
			// CacheMgr.getInstance().getValue(loginId);//更新前的缓存

			this.mediator.clearCache();

			// CacheMgr.getInstance().clearAll();//清空缓存

			this.redisMapUtil
					.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getName()));
			this.redisMapUtil.deleteByPrex(RedisKeyFactory.AUTHORITY, Authority.class.getSimpleName() + "*");

			findAllAuthorityItemByRoleGroup();// 重新构造缓存
			// 根据缓存重新构造该用户对应的session

			/*
			 * if(setTemp !=null && !setTemp.isEmpty()){//将更新前缓存的session值置为false for (String
			 * authorityItemCode : setTemp) {
			 * GlobalInfo.getSession().setAttribute(authorityItemCode, null); } }
			 * 
			 * //根据缓存来查询
			 * 
			 * @SuppressWarnings("unchecked") HashSet<String> set=(HashSet<String>)
			 * CacheMgr.getInstance().getValue(loginId);//当前最新的 if(set !=null &&
			 * !set.isEmpty()){ for (String authorityItemCode : set) {
			 * GlobalInfo.getSession().setAttribute(authorityItemCode, true); } }
			 */
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			// CommonHelper.lock.unlock();
		}

	}

	public void setAuthorityCacheEmptyByKey(String userId) {
		CacheMgr.getInstance().addCache(userId, null);
	}

	@Override
	public List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object initJobTask() {
		// TODO Auto-generated method stub
		return null;
	}

	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}

	public com.supcon.commonResource.util.MQSender getMqsender() {
		return mqsender;
	}

	public void setMqsender(com.supcon.commonResource.util.MQSender mqsender) {
		this.mqsender = mqsender;
	}

	//更新人员在云培训中的权限
	public void updateUserSaasAuthorities(Session oSession,String code, Set<String> userCloudSet,String userIds) {
				
		//获取目标编码的权限组
		RoleGroup sassRootRole = authoritymgr.getTargetRoleGroup(oSession,GlobalInfo.getSaasRootRoleCode());
		
		//判断用户是否存在角色组,不存在则新建该人员在角色组
		RoleGroup userRoleGroup = authoritymgr.rebuildTargetUserRole(oSession,sassRootRole,code);
		if(userRoleGroup != null ){
			//添加人员到权限角色中
			roleGroupService.saasAddEmployeeToRole(oSession,userIds, userRoleGroup,true);
			//删除原先可能存在的云培训权限
//			authoritymgr.delSaasCloudAuthority(oSession,"Remote_200015", userRoleGroup);
			//添加角色组的权限项
			authoritymgr.addSaasCloudAuthority(oSession,userRoleGroup,userCloudSet,mediator);
		}
		
	}
	
	//添加人员在云培训中的权限
	public void saasAddEmployeeToRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
		//获取目标编码的权限组
		RoleGroup sassRootRole = authoritymgr.getTargetRoleGroup(oSession,GlobalInfo.getSaasRootRoleCode());
		//判断用户是否存在角色组,不存在则新建该人员在角色组
		RoleGroup userRoleGroup = authoritymgr.checkTargetUserRole(oSession,sassRootRole,code,true);
		if(userRoleGroup != null ){
			//添加人员到权限角色中
			roleGroupService.saasAddEmployeeToRole(oSession,userIds, userRoleGroup,false);
		}

	}
	
	//添加人员在云培训中的权限
	public void saasDeleteEmployeeInRole(Session oSession,String code, Set<String> userCloudSet,String userIds) {
		//获取目标编码的权限组
		RoleGroup sassRootRole = authoritymgr.getTargetRoleGroup(oSession,GlobalInfo.getSaasRootRoleCode());
		//判断用户是否存在角色组,不存在则新建该人员在角色组
		RoleGroup userRoleGroup = authoritymgr.checkTargetUserRole(oSession,sassRootRole,code,true);
		if(userRoleGroup != null ){
			//添加人员到权限角色中
			roleGroupService.saasDeleteEmployeeInRole(oSession,userIds, userRoleGroup);
		}
	}

	//删除人员云培训中的权限
	public void delUserCloudAuthorities(Session oSession, String uid) {
		//获取目标编码的权限组
		RoleGroup sassRootRole = authoritymgr.getTargetRoleGroup(oSession,GlobalInfo.getSaasRootRoleCode());
		//判断用户是否存在角色组,不存在则新建该人员在角色组
		RoleGroup userRoleGroup = authoritymgr.checkTargetUserRole(oSession,sassRootRole,uid,false);
		if(userRoleGroup != null ){
			//删除原先可能存在的云培训权限
			authoritymgr.delSaasCloudAuthority(oSession,"Remote_200015", userRoleGroup);
		}

	}

	public void updateRoleGroup(String roleId, String parentid, String code, String name, Session oSession) {

		authoritymgr.updateRoleGroup(roleId,parentid,code,name,oSession,null);
	}

	public void addEmployeeToRoleInner(Session oSession,String nodeId, String data) {

		roleGroupService.addEmployeeToRoleInner(oSession,nodeId,data);
	}

	public RoleGroup getRoot(Session oSession, Object o) {
		return this.roleGroupDao.getRoot(oSession,null);
	}

	
	public List<String> getEmployeeAllRoleGroup(Session oSession, String emId) {
		return this.roleGroupDao.queryListByHql(oSession, emId);
	}
}
