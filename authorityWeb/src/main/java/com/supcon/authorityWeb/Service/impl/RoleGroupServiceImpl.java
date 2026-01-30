package com.supcon.authorityWeb.Service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.authorityWeb.Dao.AuthorityDao;
import com.supcon.authorityWeb.Dao.AuthorityItemDao;
import com.supcon.authorityWeb.Dao.RoleGroupDao;
import com.supcon.organizeEntity.RoleGroup;
import com.supcon.authorityWeb.Server.AuthorityServer;
import com.supcon.authorityWeb.Service.RoleGroupService;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.BaseDao;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisMapUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.Visitor;
import com.supcon.organizeEntity.VisitorCompany;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;

@Service(value = "roleGroupService")
public class RoleGroupServiceImpl extends BaseServiceImpl<RoleGroup> implements RoleGroupService {

	@Autowired
	private RoleGroupDao roleGroupDao;
	
	@Autowired
	private RedisMapUtil redisMapUtil;

	@Resource(name = "roleGroupDao")
	public void setDao(BaseDao<RoleGroup> dao) {
		super.setDao(dao);
	}

	@Autowired
	private EmployeeDao employeeDao;

	@Autowired
	private DepartmentDao departmentDao;

	@Autowired
	private AuthorityDao authorityDao;

	@Autowired
	private AuthorityItemDao authorityItemDao;
	@Autowired
	AuthorityServer authorityServer;

	@Autowired

	public RoleGroupDao getRoleGroupDao() {
		return roleGroupDao;
	}

	@Autowired
	public void setRoleGroupDao(RoleGroupDao roleGroupDao) {
		this.roleGroupDao = roleGroupDao;
	}

	@Autowired
	public BaseDaoNoGenericsImp dao;

	/**
	 * 根据角色ID返回权限--顶部搜索栏进入此函数，将搜索关键字附在postData之后
	 */
	@Override
	public JSONObject queryAuthorityByRoleID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		List<AuthorityGroup> authorityGroup = authorityServer.getAllAuthorityCfg();// 从中介者取得权限组对象
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		// int nTotalCount = authorityItemDao.findByHQL("from AuthorityItem",
		// nStartIndex, nRowsCount, null).size();
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		String roleIdString = request.getParameter("nodeId");
		String groupName = request.getParameter("groupName");
		String itemName = request.getParameter("itemName");
		String pageName = request.getParameter("pageName");
		
		String userId = StringUtils.isNotEmpty(request.getParameter("userId")) ? request.getParameter("userId") : GlobalInfo.getUserInfo();
//		Employee user = employeeDao.findById(userId);
		
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		if (roleGroup == null) {
			return null;
		}
		// 返回当前角色的权限id集合
		List<Authority> authList = authorityDao.getAuthorityIdList(roleIdString);
		int nTotalCount = 0;
		
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() + "_Employee_", userId);

			Map<Object, Object> aset = this.redisMapUtil.getHashMap(strKey);
		if (aset == null) {
			aset = new HashMap<Object, Object>();
		}
		//获取全部权限项的数据,避免重复查询影响性能
		Map<String, RoleGroup>  rgDataMap = new HashMap<String, RoleGroup>();
		List<RoleGroup> role = roleGroupDao.findByHQL("from RoleGroup where id='" + roleGroupDao.RootId + "'");// 根节点角色
		RoleGroup roleRoot = role.get(0);
		List<RoleGroup> allRgList = new ArrayList<RoleGroup>();
		roleRoot.getAllChildrenList(allRgList);
		for(RoleGroup rg : allRgList){
			rgDataMap.put(rg.getId(), rg);
		}
		
		
		
		for (AuthorityGroup iter : authorityGroup) {
			// AuthorityGroup ag=iter;
			if (iter == null) {
				continue;
			}
			if (groupName != null) {
				if (!LangHelper.getMessage(request, iter.getName()).contains(groupName)) {
					continue;
				}
			}
			// 按照所属页面名称排序
			// 排序
			Comparator<AuthorityItem> qComparator = null;
			if (request.getParameter("sidx").toString().contains("AuthorityItem")) {
				qComparator = new Comparator<AuthorityItem>() {
					@Override
					public int compare(AuthorityItem o1, AuthorityItem o2) {
						return LangHelper.getMessage(request, o1.getName())
								.compareTo(LangHelper.getMessage(request, o2.getName()));
					}
				};
			}

			if (request.getParameter("sidx").toString().contains("PageName")) {
				qComparator = new Comparator<AuthorityItem>() {
					@Override
					public int compare(AuthorityItem o1, AuthorityItem o2) {
						return LangHelper.getMessage(request, o1.getPageName())
								.compareTo(LangHelper.getMessage(request, o2.getPageName()));
					}
				};
			}

			List<AuthorityItem> authorityList = iter.getChildAuthorityItemList();
			if (qComparator != null) {
				String sortType = request.getParameter("sord");
				if (sortType.equals("desc")) {
					qComparator = qComparator.reversed();// 降序
				}
				authorityList.sort(qComparator);// 按照标题升序
			}	
			
		 	
			for (AuthorityItem authorityItem : authorityList) {

				if (itemName != null) {
					if (!LangHelper.getMessage(request, authorityItem.getName()).contains(itemName)) {
						continue;
					}
				}
				if (pageName != null) {
					if (!LangHelper.getMessage(request, authorityItem.getPageName()).contains(pageName)) {
						continue;
					}
				}
				if (nTotalCount >= nStartIndex && nTotalCount < nStartIndex + nRowsCount) {
					boolean isSelected = false;
					DataRow oRow = oTable.newRow();
					oRow.setValue("id", authorityItem.getCode());
					oRow.setValue("AuthorityItem", LangHelper.getMessage(request, authorityItem.getName()));
					oRow.setValue("parameter", authorityItem.getParamurl());
					oRow.setValue("GroupName", LangHelper.getMessage(request, iter.getName()));

					oRow.setValue("remark", authorityItem.getRemark());
										
					oRow.setValue("DataAuthorityRange", LangHelper.getMessageFromJSONArray( authorityItem.getDataRangeList(), new HashSet<String>(){{add("name");}}));
					
					if (authorityItem.getPageName() != null && !authorityItem.getPageName().isEmpty()) {

						oRow.setValue("PageName", LangHelper.getMessage(request, authorityItem.getPageName()));
					}
					// 将authority中的item与item匹配，有则为true
					JSONObject range = new JSONObject();
					for (Authority auth : authList) {
						if (auth.getoAuthorityItem().getCode().equals(authorityItem.getCode())) {
							isSelected = true;
							// 获取权限范围参数
							range = Optional.ofNullable(auth.getAuthRangeParam()).map(x -> x.getJSONObject())
									.orElse(new JSONObject());

							if (auth.getDataRange() != null) {
								oRow.setValue("DataAuthority", auth.getDataRange());
							}
							break;// 找到匹配项之后就退出当前循环
						}
					}
					Integer authResult = authorityServer.userHasAuthority(userId, authorityItem.getCode());
					oRow.setValue("HasRight", authResult > 0 ?  1 :0 );
					String  authoritySource = "";
					switch (authResult) {
					case 0:
						break;
					case 1:
						String code = authorityItem.getCode();
						Set<String> maps= aset.get(code) == null  ?  new HashSet<String>() :  new HashSet<String>(Arrays.asList(aset.get(code).toString().split(",")));
						for(String rgId :  maps){
							RoleGroup elem = rgDataMap.get(rgId);
							if(elem == null){
								continue;
							}
							String elemDesc = elem.getCode()+":"+LangHelper.getMessage(elem.getName());
							if(authoritySource.isEmpty()){
								authoritySource = elemDesc;
							}else{
								authoritySource += ";"+elemDesc;
							}
						}
						break;
					case 2:
						authoritySource=LangHelper.getMessage("z_0639");
						break;
					case 3:
						authoritySource=LangHelper.getMessage("z_0640");
						break;
					default:
						break;
					}
					oRow.setValue("AuthoritySource", authoritySource );
					
					range.put("ranged", authorityItem.getAutoRange() != null ? authorityItem.getAutoRange() : false);
					oRow.setValue("AuthorityRange", range);
					oRow.setValue("authoritySet", isSelected);
					if (request.getParameter("AuthorityItem") != null && request.getParameter("AuthorityItem") != "") { // 若权限项ID不为空则进行筛选操作
						if (!LangHelper.getMessage(request, authorityItem.getName())
								.contains(request.getParameter("AuthorityItem"))) {
							continue;
						}
					}
					if (itemName != null) {
						if (!LangHelper.getMessage(request, authorityItem.getName()).contains(itemName)) {
							continue;
						}
					}
					oTable.addRow(oRow);
				}
				nTotalCount++;
			}
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	/**
	 * 根据角色组ID查询人员
	 */
	@Override
	public JSONObject queryEmployeeByRoleID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String roleIdString = request.getParameter("nodeId");
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		List<Employee> agList = roleGroup.getEmployeeList();
		nTotalCount = agList.size();

		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < agList.size(); i++) {
			Employee iter = agList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("userName", iter.getUserName());
			oRow.setValue("postion", iter.getQuarters() != null ? iter.getQuarters().getName() : "");
			if (iter.getDepartment() != null) {
				oRow.setValue("dep", iter.getDepartment().getName());
				oRow.setValue("depid", iter.getDepartment().getId());
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	/**
	 * 添加人员到组中
	 * 
	 * @return
	 */
	@Override
	public JSONObject addEmployeeToRole(HttpServletRequest request, String nodeId, String data) {
		List<RoleGroup> rgList = new ArrayList<RoleGroup>();
		return addEmployeeToRoleInner(roleGroupDao.getSession(),request,nodeId,data,rgList,false);
	}

	
	
	/**
	 * 添加人员到组中
	 * 
	 * @return
	 */
	public JSONObject addEmployeeToRoleInner(Session oSession, HttpServletRequest request, String nodeId, String data, List<RoleGroup> rgList, boolean rebuild) {
		// 解析data，取出id。
		JSONArray jsonArray = JSONArray.parseArray(data);
		RoleGroup roleGroup = roleGroupDao.findById(oSession,nodeId);
		List<Employee> employeeList = roleGroup.getEmployeeList();
		
		if(rebuild) {
			roleGroup.getEmployeeList().clear();
 			employeeList = roleGroup.getEmployeeList();
		}
		
		
		int arrayLen = jsonArray.size();

		Set<String> repleat = new HashSet<String>();
		for (Employee ee : employeeList) { // 过滤重复人员
			repleat.add(ee.getId());
		}
		 
		for (int i = 0; i < arrayLen; i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			String id = obj.getString("id");

			if (repleat.contains(id)) {
				continue;
			}
			Employee employee = employeeDao.findById(oSession,id);
			employeeList.add(employee);// 对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
		}
		roleGroupDao.update(oSession,roleGroup);
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
		authorityServer.getMediator().addLog(oSession,GlobalInfo.getUserInfo(), "auto_602");
		
		rgList.add(roleGroup);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	@Override
	public void addEmployeeToRoleInner(Session oSession, String nodeId, String id) {

		RoleGroup roleGroup = roleGroupDao.findById(oSession,nodeId);

		List<Employee> employeeList = roleGroup.getEmployeeList();

		Set<String> repleat = new HashSet<String>();

		for (Employee ee : employeeList) { // 过滤重复人员
			repleat.add(ee.getId());
		}

		if (repleat.contains(id)) {
			return;
		}
		Employee employee = employeeDao.findById(oSession,id);
		employeeList.add(employee);// 对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库

		roleGroupDao.update(oSession,roleGroup);
		authorityServer.getMediator().addLog(oSession,GlobalInfo.getUserInfo(), "auto_602");
	}
	
	/**
	 * 添加部门到角色组中
	 * 
	 * @return
	 */
	@Override
	public JSONObject addDepartmentToRole(HttpServletRequest request, String nodeId, String data) {
		// TODO Auto-generated method stub
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		List<Department> departments = roleGroup.getDepartmentList();
		JSONArray dyAry = JSONArray.parseArray(data);
		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);
			Department department = departmentDao.findById(temp.getString("id"));
			boolean brepeat = false;
			for (Department dp : departments) {
				if (dp.getId().toString().equals(temp.getString("id"))) {
					brepeat = true;
					continue;
					// return
					// OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage(request,
					// "3000_50"));
				}
			}
			if (!brepeat) {
				departments.add(department);// 更改了属性，事务结束后自动持久化
			}
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_603");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 根据角色组ID查询部门
	 */
	@Override
	public JSONObject queryDepartmentByRoleID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String roleIdString = request.getParameter("nodeId");
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		List<Department> agList = roleGroup.getDepartmentList();
		nTotalCount = agList.size();
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < agList.size(); i++) {
			Department iter = agList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("ownerDep", iter.getParent() == null ? "" : iter.getParent().getName());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Override
	public void delEmployeeInRoleGroup(HttpServletRequest request, String nodeId,String emId) {
		delEmployeeInRoleGroupInner(dao.getSession(),request,emId,nodeId);
	}
	@Override
	public void delEmployeeInRoleGroupInner(Session session,HttpServletRequest request, String emId,String nodeId) {
		if (emId == null) {
			return;
		}
		JSONArray ary = new JSONArray();
		if(CommonHelper.isJsonArray(emId)){
			 ary = JSONArray.parseArray(emId);
		}else{
			ary.add(emId);
		}

		RoleGroup roleGroup = roleGroupDao.findById(session,nodeId);

		for (int i = 0; i < ary.size(); ++i) {

			Employee employee = employeeDao.findById(session,ary.getString(i));

			roleGroup.getEmployeeList().remove(employee);
		}
		authorityServer.getMediator().addLog(session,GlobalInfo.getUserInfo(), "auto_604");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
	}

	@Override
	public void delDepartmentInRoleGroup(HttpServletRequest request, String nodeId, String depId) {
		// TODO Auto-generated method stub
		if (depId == null) {
			return;
		}
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		// List<Department> dList=roleGroup.getDepartmentList();

		/*
		 * for (Department department : dList) { if(department.getId().equals(depId)) {
		 * dList.remove(department); return; } }
		 */
		JSONArray ary = JSONArray.parseArray(depId);
		for (int i = 0; i < ary.size(); ++i) { // 支持批量删除
			Department department = departmentDao.findById(ary.getString(i));
			roleGroup.getDepartmentList().remove(department);
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_605");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
	}

	@Override
	public JSONObject addVisitorToRole(HttpServletRequest request, String nodeId, String data) {
		// TODO Auto-generated method stub
		// 解析data，取出id。
		JSONArray jsonArray = JSONArray.parseArray(data);
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		List<Visitor> visitorList = roleGroup.getVisitorList();
		int arrayLen = jsonArray.size();

		for (int i = 0; i < arrayLen; i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			String id = obj.getString("id");
			for (Visitor ee : visitorList) { // 过滤重复人员
				if (ee.getId().toString().equals(id)) {
					return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_606") + "");
				}
			}
		}

		for (int i = 0; i < arrayLen; i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			String id = obj.getString("id");
			/*
			 * for (Employee ee : employeeList) { //过滤重复人员
			 * if(ee.getId().toString().equals(id)) { return
			 * OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage(request,
			 * "3000_51")); } }
			 */
			Visitor v = dao.findById(id, Visitor.class);
			// employeeDao.getSession().evict(employee);
			visitorList.add(v);// 对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
		}
		// roleGroupDao.getSession().evict(roleGroup);//清除了保留区缓存，事务结束后不会主动持久化
		roleGroupDao.update(roleGroup);
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_607");
		return OperResult.CreateResult(OperResult.Success);
	}

	@Override
	public JSONObject queryVisitorByRoleID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String roleIdString = request.getParameter("nodeId");
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		List<Visitor> agList = roleGroup.getVisitorList();
		nTotalCount = agList.size();
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < agList.size(); i++) {
			Visitor iter = agList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("userName", iter.getUserName());
			if (iter.getDepartment() != null) {
				oRow.setValue("company", iter.getDepartment().getName());
				oRow.setValue("companyid", iter.getDepartment().getId());
			}
			oTable.addRow(oRow);

		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Override
	public void delVisitorInRoleGroup(HttpServletRequest request, String nodeId, String emId) {
		// TODO Auto-generated method stub
		if (emId == null) {
			return;
		}
		JSONArray ary = JSONArray.parseArray(emId);

		RoleGroup roleGroup = roleGroupDao.findById(nodeId);

		for (int i = 0; i < ary.size(); ++i) {

			Visitor v = dao.findById(ary.getString(i), Visitor.class);

			roleGroup.getVisitorList().remove(v);
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_608");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
	}

	@Override
	public JSONObject addVisitorCompanyToRole(HttpServletRequest request, String nodeId, String depId) {

		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		List<VisitorCompany> departments = roleGroup.getVisitorCompanyList();
		JSONArray dyAry = JSONArray.parseArray(depId);
		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);
			VisitorCompany department = dao.findById(temp.getString("id"), VisitorCompany.class);
			for (VisitorCompany dp : departments) {
				if (dp.getId().toString().equals(temp.getString("id"))) {
					return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_609") + "");
				}
			}
			departments.add(department);// 更改了属性，事务结束后自动持久化
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_610");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
		return OperResult.CreateResult(OperResult.Success);
	}

	@Override
	public JSONObject queryVisitorCompanyByRoleID(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		String roleIdString = request.getParameter("nodeId");
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		List<VisitorCompany> agList = roleGroup.getVisitorCompanyList();
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		nTotalCount = agList.size();
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < agList.size(); i++) {
			VisitorCompany iter = agList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Override
	public void delVisitorCompanyInRoleGroup(HttpServletRequest request, String nodeId, String depId) {
		// TODO Auto-generated method stub
		if (depId == null) {
			return;
		}
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		// List<Department> dList=roleGroup.getDepartmentList();

		/*
		 * for (Department department : dList) { if(department.getId().equals(depId)) {
		 * dList.remove(department); return; } }
		 */
		JSONArray ary = JSONArray.parseArray(depId);
		for (int i = 0; i < ary.size(); ++i) { // 支持批量删除
			VisitorCompany department = dao.findById(ary.getString(i), VisitorCompany.class);
			roleGroup.getVisitorCompanyList().remove(department);
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_611");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
	}

	@Override
	public JSONObject addQuartersToRole(HttpServletRequest request, String nodeId, String data) {
		// TODO Auto-generated method stub
		// 解析data，取出id。
		JSONArray jsonArray = JSONArray.parseArray(data);
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);
		List<Quarters> quarterList = roleGroup.getQuarterList();
		int arrayLen = jsonArray.size();

		Set<String> repeatSet = new HashSet<String>();
		for (int i = 0; i < arrayLen; i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			String id = obj.getString("id");
			for (Quarters ee : quarterList) { // 过滤重复职位
				if (ee.getId().toString().equals(id)) {
					repeatSet.add(ee.getId());

				}
			}
		}

		for (int i = 0; i < arrayLen; i++) {
			JSONObject obj = jsonArray.getJSONObject(i);
			String id = obj.getString("id");

			if (repeatSet.contains(id)) {
				continue;
			}
			Quarters v = dao.findById(id, Quarters.class);
			quarterList.add(v);// 对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
		}
		roleGroupDao.update(roleGroup);
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_613");
		return OperResult.CreateResult(OperResult.Success);
	}

	@Override
	public JSONObject queryQuartersByRoleID(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request); // 需要特定格式string数组，并不是标准json
		String roleIdString = request.getParameter("nodeId");
		RoleGroup roleGroup = roleGroupDao.findById(roleIdString);
		List<Quarters> agList = roleGroup.getQuarterList();
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		nTotalCount = agList.size();
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < agList.size(); i++) {
			Quarters iter = agList.get(i);
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("quartersname", iter.getName());
			oRow.setValue("name", iter.getName());
			oRow.setValue("quarterscode", iter.getCode());
			oRow.setValue("Des", iter.getStrDesc());

			oRow.setValue("rzyqDesc", iter.getRzyqDesc());
			oRow.setValue("gzyq", iter.getGzyq());

			if (iter.getoPosition() != null) {
				oRow.setValue("position", iter.getoPosition().getName());
				oRow.setValue("positionid", iter.getoPosition().getId());
				if (iter.getoPosition().getOwnerType() != null) {

					oRow.setValue("positiontypeid", iter.getoPosition().getOwnerType().getId());
					oRow.setValue("positiontype", iter.getoPosition().getOwnerType().getName());
				}
			}
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Override
	public void delQuartersInRoleGroup(HttpServletRequest request, String nodeId, String qId) {
		// TODO Auto-generated method stub
		if (qId == null) {
			return;
		}
		RoleGroup roleGroup = roleGroupDao.findById(nodeId);

		JSONArray ary = JSONArray.parseArray(qId);
		for (int i = 0; i < ary.size(); ++i) { // 支持批量删除
			Quarters quarters = dao.findById(ary.getString(i), Quarters.class);
			roleGroup.getQuarterList().remove(quarters);
		}
		authorityServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_614");
		authorityServer.reBuildAllAuthorityCache();// 重新构造缓存
	}

	@Override
	public RoleGroup saasAddEmployeeToRole(Session oSession, String userId, RoleGroup userRoleGroup,boolean rebuild) {
 		List<RoleGroup> rgList = new ArrayList<RoleGroup>();
		Map<String, Object> requestMap=new HashMap<String, Object>();
 		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);
 		
 		String[] usersArr =userId.split(",");
 		
 		JSONArray data =new JSONArray();
 		for(String user : usersArr ) {
 			if(StringUtils.isNotBlank(user)) {
 				JSONObject obj =new JSONObject();
 				obj.put("id", user);
 				data.add(obj);
 			}
 		}
 		
		JSONObject resultObj = addEmployeeToRoleInner(oSession, request, userRoleGroup.getId(), data.toJSONString(), rgList,rebuild);
		
		RoleGroup rGroup = null;
		if(resultObj.getString("result").equals(OperResult.Success.toString()) && rgList.size() > 0 ){//执行成功
			rGroup = rgList.get(0);
 		}
		
		return rGroup;
	}

	@Override
	public void saasDeleteEmployeeInRole(Session oSession, String userId, RoleGroup userRoleGroup) {
		Map<String, Object> requestMap=new HashMap<String, Object>();
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), requestMap);

		String[] usersArr =userId.split(",");

		JSONArray data =new JSONArray();
		for(String user : usersArr ) {
			if(StringUtils.isNotBlank(user)) {
 				data.add(user);
			}
		}

		delEmployeeInRoleGroupInner(oSession, request, userRoleGroup.getId(), data.toJSONString());
	}

 

}
