package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.organizeEntity.Degree;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeCef;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.ProfessionalQualification;
import com.supcon.organizeEntity.ProfessionalTitle;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.enumClass.ImproveMethod_Enum;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.SecurityMemberDao;
import com.supcon.trainWeb.Entity.SecurityMember;
import com.supcon.trainWeb.Entity.enumClass.SecurityMemberType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 安全资质service
 * @author lijiaxin
 * @date 2023年7月17日
 *
 */
@Service
public class SafetyQualityService {

	private final Logger logger = LoggerFactory.getLogger(TrainProjectService.class);
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	
	@Autowired
	private DistributionBase distributionBase;
	@Autowired
	private BaseDaoNoGenericsImp dao;
	@Autowired
	private SecurityMemberDao securityMemberDao;
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	private DepartmentDao departmentDao;

	/**
	 * 重置审核状态
	 */
	public void resetReviewStatus(Employee employee) {
		employee.setReviewRecord("");    // 审核记录
		employee.setCompliant(null);    // 达标情况
		employee.setImproveMethod(null);    // 整改措施
		employee.setPlanCompliantTime(null);    // 达标时间
	}

	/**
	 * 添加安全人员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addSecurityMember(HttpServletRequest request) {
		String memberType = request.getParameter("type");
		JSONArray datas = JSON.parseArray(request.getParameter("datas"));
		// 查询是否已经存在，批量添加时有一个人员已经存在则添加失败
		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr=new JSONArray();
		JSONObject safeMemberTypeObj= new JSONObject();
		getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj);

		JSONObject  result=judgeRepetSafeMember(request, dao ,dao.getSession(), existEmployeeIds,  safeMemberTypeObj,"employee", memberType, datas);
		if(result.get("error") != null && !result.getString("error").isEmpty()   || result.get("warn") != null && !result.getString("warn").isEmpty() ) {
			return OperResult.onlyCreateResult(OperResult.Failed,result);
		}

		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			Employee employee = employeeDao.findById(data.getString("id"));
			
			SecurityMember securityMember = new SecurityMember();
			securityMember.setEmployee(employee);
			int memberTypeInt= Integer.parseInt(memberType);
			securityMember.setMemberType(SecurityMemberType_Enum.values()[memberTypeInt]);
			securityMemberDao.save(securityMember);
			resetReviewStatus(employee);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加安全人员——部门
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addSecurityMember_department(HttpServletRequest request) {
		String memberType = request.getParameter("type");
		JSONArray departmentArr = JSON.parseArray(request.getParameter("datas"));
		// 部门中的人员存在则添加失败
		Set<String> existEmployeeIds = new HashSet<>();
		
		JSONArray securityMemberArr=new JSONArray();
		JSONObject  safeMemberTypeObj= new JSONObject();
		getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj);
		
		// 已存在的人员集合


		JSONObject  result=judgeRepetSafeMember(request, dao ,dao.getSession(), existEmployeeIds,  safeMemberTypeObj,"department", memberType,departmentArr);
		 if(result.get("error") != null && !result.getString("error").isEmpty()   || result.get("warn") != null && !result.getString("warn").isEmpty() ) {
				return OperResult.onlyCreateResult(OperResult.Failed,result);
		 }
		
		for (int i = 0; i < departmentArr.size(); i++) {
			JSONObject temp = departmentArr.getJSONObject(i);
			
			SecurityMember securityMember = new SecurityMember();
			Department department = departmentDao.findById(temp.getString("id"));
			securityMember.setDepartment(department);
			
			int memberTypeInt= Integer.parseInt(memberType);
			securityMember.setMemberType(SecurityMemberType_Enum.values()[memberTypeInt]);
			
			securityMemberDao.save(securityMember);
			for (Employee employee : department.getEmployeeList(true)) {
				resetReviewStatus(employee);
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加安全人员——职位
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addSecurityMember_quarters(HttpServletRequest request) {
		String memberType = request.getParameter("type");
		JSONArray quartersArr = JSON.parseArray(request.getParameter("datas"));
		// 职位下的人员存在则添加失败		
		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr=new JSONArray();
		JSONObject  safeMemberTypeObj= new JSONObject();
		getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj);


		JSONObject  result=judgeRepetSafeMember(request, dao ,dao.getSession(), existEmployeeIds,  safeMemberTypeObj,"quarter", memberType,quartersArr);
		 if(result.get("error") != null && !result.getString("error").isEmpty()   || result.get("warn") != null && !result.getString("warn").isEmpty()) {
				return OperResult.onlyCreateResult(OperResult.Failed,result);
		 }
		
		for (int i = 0; i < quartersArr.size(); i++) {
			JSONObject temp = quartersArr.getJSONObject(i);
			
			SecurityMember securityMember = new SecurityMember();
			Quarters quarters = dao.findById(temp.getString("id"), Quarters.class);
			securityMember.setQuarters(quarters);
			
			int memberTypeInt= Integer.parseInt(memberType);
			securityMember.setMemberType(SecurityMemberType_Enum.values()[memberTypeInt]);
			securityMemberDao.save(securityMember);
			for (Employee key : quarters.getEmployeeMapEx()) {
				resetReviewStatus(key);
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 编辑安全人员类型
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateSecurityMember(HttpServletRequest request) {
		SecurityMember securityMember = securityMemberDao.findById(request.getParameter("id"));
		String memberTypeStr = request.getParameter("type");
		
		if(StringUtils.isBlank(memberTypeStr)) {
			return OperResult.CreateResult(OperResult.Failed);
		}
		
		int memberType = Integer.parseInt(memberTypeStr);
		
		if((memberType == 0  && securityMember.getMemberType().equals(SecurityMemberType_Enum.security_management_member)) ||
				 (memberType == 1 && securityMember.getMemberType().equals(SecurityMemberType_Enum.special_operation_member)) ||
				 (memberType == 2 && securityMember.getMemberType().equals(SecurityMemberType_Enum.high_risk_operation_member))) {//相同的类型不做修改
			return OperResult.CreateResult(OperResult.Success); 
		}else {
			
			// 查询是否已经存在，批量添加时有一个人员已经存在则添加失败
			Set<String> existEmployeeIds = new HashSet<String>();
			JSONArray securityMemberArr=new JSONArray();
			JSONObject  safeMemberTypeObj= new JSONObject();
			
			List<String> oFList = new ArrayList<String>();
			oFList.add("E.id != \'"+securityMember.getId()+"\' ");
			getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj,oFList);
			
			JSONArray datas= new JSONArray();
			JSONObject obj = new JSONObject();
			
			datas.add(obj);
			
			String typeObj="";
			switch(securityMember.getType()) {
			case 0:{
				typeObj="employee";
				obj.put("id",securityMember.getEmployee().getId());
				break;
			}
			case 1:{
				typeObj="department";
				obj.put("id",securityMember.getDepartment().getId());
				break;
			}
			case 2:{
				typeObj="quarter";
				obj.put("id",securityMember.getQuarters().getId());
				break;
			}
			default:{
				typeObj="employee";
			}
			}

			JSONObject  result=judgeRepetSafeMember(request, dao ,dao.getSession(), existEmployeeIds,  safeMemberTypeObj,typeObj, memberTypeStr, datas);
			if(result.get("error") != null && !result.getString("error").isEmpty()   || result.get("warn") != null && !result.getString("warn").isEmpty()  ) {
				return OperResult.onlyCreateResult(OperResult.Failed,result);
			}
			
			securityMember.setMemberType(SecurityMemberType_Enum.values()[memberType]);
		}
		
		//还需要进行重复性检测
		
		
		securityMemberDao.update(securityMember);

		if (securityMember.getEmployee() != null) {
			resetReviewStatus(securityMember.getEmployee());
		} else if (securityMember.getDepartment() != null) {
			for (Employee employee : securityMember.getDepartment().getEmployeeList(true)) {
				resetReviewStatus(employee);
			}
		} else if (securityMember.getQuarters() != null) {
			for (Employee emp : securityMember.getQuarters().getEmployeeMapEx()) {
				resetReviewStatus(emp);
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 删除安全人员
	 * @param request
	 * @return
	 */
	public JSONObject deleteSecurityMember(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			String ids = request.getParameter("ids");
			JSONArray idArray = JSONArray.parseArray(ids);
			for (int i = 0; i < idArray.size(); i++) {
				String id = idArray.getString(i);
				SecurityMember securityMember = dao.findById(session, id, SecurityMember.class);
				if (securityMember == null) {
					securityMember = dao.findByPrimaryParamater(session, "from SecurityMember where employee.id=?0 or department.id=?1 or quarters.id=?2", SecurityMember.class, id, id, id);
				}
				dao.delete(session, securityMember);
			}
			
			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_682") + "");
			}
		} catch (Exception e) {
			return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 查询安全人员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querySecurityMember(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * Integer.parseInt(request.getParameter("rows"));
		int pageSize = Integer.parseInt(request.getParameter("rows"));
		
		String memberType = request.getParameter("type");
		String order = "order by createTime desc";
		if(request.getParameter("sidx").equals("createtime"))
		{
			order = " order by createTime " + request.getParameter("sord");
		}
		
		List<SecurityMember> securityMemberList = securityMemberDao.findByHQL("from SecurityMember where memberType = " + memberType +" "+order);
		securityMemberList = securityMemberList.stream().filter(
				q -> (q.getEmployee() != null &&  !q.getEmployee().getDeleted() && q.getEmployee().getnState().equals(EmployeeState.WORK)) || 
				(q.getDepartment() != null && !q.getDepartment().getDeleted()) || 
				(q.getQuarters() != null && !q.getQuarters().getIsDel())
		).collect(Collectors.toList());
		JSONArray ids = new JSONArray();
		Set<String> set = new HashSet<>();
		if (StringUtils.isNotBlank(request.getParameter("employeeIds"))) {
			ids = JSONArray.parseArray(request.getParameter("employeeIds"));
			for (int i = 0; i < ids.size(); i++) {
				set.add(ids.getString(i));
			}
			securityMemberList = securityMemberList.stream().filter(q -> q.getEmployee() != null && set.contains(q.getEmployee().getId())).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("depIds"))) {
			ids = JSONArray.parseArray(request.getParameter("depIds"));
			for (int i = 0; i < ids.size(); i++) {
				set.add(ids.getString(i));
			}
			securityMemberList = securityMemberList.stream().filter(q -> q.getDepartment() != null && set.contains(q.getDepartment().getId())).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("quartersIds"))) {
			ids = JSONArray.parseArray(request.getParameter("quartersIds"));
			for (int i = 0; i < ids.size(); i++) {
				set.add(ids.getString(i));
			}
			securityMemberList = securityMemberList.stream().filter(q -> q.getQuarters() != null && set.contains(q.getQuarters().getId())).collect(Collectors.toList());
		}
		
		//排序
		String sortType=request.getParameter("sord") != null ? request.getParameter("sord") : "" ;
		String sordName=request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
		Comparator<SecurityMember> qComparator=null;
		//成员类型
		if(sordName.equals("type"))
		{
			qComparator=new Comparator<SecurityMember>() {
				@Override
				public int compare(SecurityMember o1, SecurityMember o2) {
					// TODO Auto-generated method stub
					return o1.getTypeText().compareTo(o2.getTypeText());
				}
			};
		}
		//成员名称
		if(sordName.equals("name"))
		{
			qComparator=new Comparator<SecurityMember>() {
				@Override
				public int compare(SecurityMember o1, SecurityMember o2) {
					// TODO Auto-generated method stub
					return o1.getName().compareTo(o2.getName());
				}
			};
		}
	 
		if(qComparator!=null) {
			if(sortType.equals("desc")) {	
				qComparator=qComparator.reversed();//降序
			}
			securityMemberList.sort(qComparator);
		}
		
		
		int totalCount = securityMemberList.size();
		for (int i = startIndex; (i < startIndex + pageSize) && i < totalCount; i++) {
			DataRow dataRow = dataTable.newRow();
			SecurityMember securityMember = securityMemberList.get(i);
			dataRow.setValue("id", securityMember.getId());
			dataRow.setValue("type", securityMember.getTypeText() != null ? securityMember.getTypeText() : "");
			dataRow.setValue("name", securityMember.getName() != null ? securityMember.getName() : "");
			dataRow.setValue("memberType", securityMember.getMemberType() != null ? securityMember.getMemberType().getState() : "");
			if (securityMember.getCreateTime() != null) {
				dataRow.setValue("createtime",    CommonHelper.formatData(securityMember.getCreateTime(),"yyyy-MM-dd HH:mm:ss") );
			}
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, totalCount);
	}

	/**
	 * 展示部门/职位下所有人员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getEmployeeList(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;

		SecurityMember member = dao.findById(request.getParameter("id"), SecurityMember.class);
		List<Employee> employeeList = new ArrayList<>();
		if (member.getType() == 1) {
			employeeList = member.getDepartment().getEmployeeList(true);
		} else if (member.getType() == 2) {
			for (Employee emp : member.getQuarters().getEmployeeMapEx()) {
				employeeList.add(emp);
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			employeeList = employeeList.stream().filter(x -> x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
		}
		Comparator<Employee> comparator = null;
		if (StringUtils.isNotBlank(request.getParameter("sidx")) && request.getParameter("sidx").equals("name")) {
			comparator = new Comparator<Employee>() {
				@Override
				public int compare(Employee o1, Employee o2) {
					String t1 = o1.getName() != null ? o1.getName() : "";
					String t2 = o2.getName() != null ? o2.getName() : "";
					return t1.compareTo(t2);
				}
			};
		}
		if (comparator != null) {
			if (request.getParameter("sord").equals("desc")) {
				comparator = comparator.reversed();    // 降序
			}
			employeeList.sort(comparator);
		}
		total = employeeList.size();
		for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
			DataRow dataRow = dataTable.newRow();
			dataRow.setValue("id", employeeList.get(i).getId());
			dataRow.setValue("name", employeeList.get(i).getName());
			if (member.getType() == 1) {
				dataRow.setValue("organizeName", member.getDepartment().getName());
			} else if (member.getType() == 2) {
				dataRow.setValue("organizeName", member.getQuarters().getName());
			}
			dataRow.setValue("type", member.getMemberType().getState());
			dataTable.addRow(dataRow);
		}

		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	/**
	 * 证书文件转换为JSONObject
	 * @param employeeCef
	 * @return
	 */
	public JSONObject getEmployeeCefObj(EmployeeCef employeeCef) {
		JSONObject resultObj = new JSONObject();
		resultObj.put("id", employeeCef.getId());
		resultObj.put("cefType", employeeCef.getCefType());
		resultObj.put("filePath", employeeCef.getId());
		resultObj.put("uploadFileName", employeeCef.getUploadFileName());
		resultObj.put("UUIDFileName", employeeCef.getUUIDFileName());
		
		return resultObj;
	}
	
	/**
	 * 带有查询条件的公共方法
	 * @param request
	 * @param securityMemberArr
	 */
	public Map<Employee,String> safetyQualityInner(HttpServletRequest request,BaseDaoNoGenerics dao ,Session seesion , JSONArray securityMemberArr) {

		List<Employee>  allEmployeeList = new SecurityMember().getEmployeeMemberList(request, dao, seesion);

		Map<Employee,String> filterEmployeeMap= new LinkedHashMap<Employee,String>();

		Map<String,String> allEmployeeMap= new LinkedHashMap<String,String>();
		
		for(int index = 0; index < securityMemberArr.size() ; index ++) {
			JSONObject targetObj =  securityMemberArr.getJSONObject(index);
			Employee targetEmp = (Employee) targetObj.get("employee");
			String targetType = (String) targetObj.get("memberType");
			allEmployeeMap.put(targetEmp.getId(), targetType);	
		}
		
		for(Employee emp : allEmployeeList ) {
			if( allEmployeeMap.containsKey(emp.getId())) {
				filterEmployeeMap.put(emp, allEmployeeMap.get(emp.getId()));
			}
		}
		
		return filterEmployeeMap;
	}
	
	/**
	 * 安全资质管理
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject safetyQualityManagement(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);

		Session session = dao.getSession();
		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr=new JSONArray();
		JSONObject  safeMemberTypeObj= new JSONObject();
		getAllSafeData(dao, session, securityMemberArr, existEmployeeIds, safeMemberTypeObj);

		Map<Employee,String> allEmloyeeMap = safetyQualityInner(request, dao, session, securityMemberArr);
		int totalCount = allEmloyeeMap.size();
		
		int i = 0;
		for(Employee employee: allEmloyeeMap.keySet()) {
			if (i >= startIndex &&  i < startIndex + rows) {
				DataRow dataRow = dataTable.newRow();
				dataRow.setValue("id", employee.getId());
				dataRow.setValue("code", employee.getCode() != null ? employee.getCode() : "");
				dataRow.setValue("name", employee.getName() != null ? employee.getName() : "");
				dataRow.setValue("certificateNumber", employee.getCertificateNumber() != null ? employee.getCertificateNumber() : "");
				dataRow.setValue("memberType", allEmloyeeMap.get(employee));
				JSONArray reviewRecordList = new JSONArray();
				if (StringUtils.isNotBlank(employee.getReviewRecord())) {
					reviewRecordList = JSONArray.parseArray(employee.getReviewRecord());
				}
				dataRow.setValue("reviewStatus", reviewRecordList.size() > 0 ? LangHelper.getMessage("x_0046") : LangHelper.getMessage("x_0047"));
				dataRow.setValue("compliant", employee.getCompliant() != null ? (employee.getCompliant() ? LangHelper.getMessage("x_0048") : LangHelper.getMessage("x_0049")) : "");
				dataRow.setValue("improveMethod", employee.getImproveMethod() != null ? employee.getImproveMethod().getState() : "");
				dataRow.setValue("planCompliantTime", employee.getPlanCompliantTime() != null ? employee.getPlanCompliantTime() : "");
				// 过滤课程
				List<String> filterList = new ArrayList<>();
				filterList.add("Q.employee = \'" + employee.getId() + "\'");
				if (StringUtils.isNotBlank(request.getParameter("courseType"))) {
					CommTree commTree = dao.findById(request.getParameter("courseType"), CommTree.class);
					List<CommTree> children = new ArrayList<>();
					commTree.getAllChildrenList(children);
					String str = "";
					for (CommTree child : children) {
						if (str.isEmpty()) {
							str = "\'" + child.getId() + "\'";
						} else {
							str += ",\'" + child.getId() + "\'";
						}
					}
					if (!str.isEmpty()) {
						filterList.add("Q.course.type.id in (" + str + ")");
					}
				}
				// 统计课程
				List<Object[]> memberReportItemList = dao.findByHQL(
						"select sum(Q.totalTime), sum(Q.course.score), sum(Q.point), sum(Q.useTime) from MemberReportItem as Q " + TableHelper.buildfilter(filterList, true),
						Object[].class, startIndex, rows);
				for (int j = 0; j < memberReportItemList.size(); j++) {
					Object[] members = memberReportItemList.get(j);
					dataRow.setValue("totalCourseTime", members[0] != null ? members[0] : "");
					dataRow.setValue("totalScore", members[1] != null ? CommonHelper.roundNoOf((Double) members[1], 1) : "");
					dataRow.setValue("score", StringUtils.isBlank(members[2].toString()) || Double.parseDouble(members[2].toString()) == 0 ? "" : CommonHelper.roundNoOf((Double) members[2], 1));
					dataRow.setValue("useTime", (Long) members[3]);
				}
				// 安全资质材料
				JSONObject employeeCef = new JSONObject();
				Set<Degree> degreeSet = employee.getDegreeSet();
				JSONArray degreeCefArr = new JSONArray();
				if (degreeSet.size() > 0) {
					for (Degree degree : degreeSet) {
						JSONObject obj = new JSONObject();
						obj.put("id", degree.getId());
						obj.put("adminssionTime", new SimpleDateFormat("yyyy-M-d").format(degree.getAdminssionTime()));
						obj.put("graduationTime", new SimpleDateFormat("yyyy-M-d").format(degree.getGraduationTime()));
						obj.put("school", degree.getGraduationSchool());
						obj.put("professionalType", degree.getProfessionalTypeDicItem() == null ? "" : degree.getProfessionalTypeDicItem().getId());
						obj.put("professionalTypeValue", degree.getProfessionalTypeDicItem() == null ? "" : CommonHelper.getDictionItemNameByID(request, dao, degree.getProfessionalTypeDicItem().getId()));
						obj.put("major", degree.getMajor() != null ? degree.getMajor() : "");
						obj.put("education", degree.getEducationDicItem() == null ? "" : degree.getEducationDicItem().getId());
						obj.put("educationValue", degree.getEducationDicItem() == null ? "" : CommonHelper.getDictionItemNameByID(request, dao, degree.getEducationDicItem().getId()));
						obj.put("isHigestEDU", degree.getIsHigestEDU().equals(Boolean_Enum.NULL) ? "" : (degree.getIsHigestEDU().equals(Boolean_Enum.FALSE) ? "0": "1"));			
						obj.put("EDUCNumber", degree.getEducationCNumber() != null ? degree.getEducationCNumber() : "");
						obj.put("degree", degree.getDegreeDicItem() != null ? degree.getDegreeDicItem().getId() : "");
						obj.put("degreeValue", degree.getDegreeDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, degree.getDegreeDicItem().getId()) : "");
						obj.put("isHighestACA", degree.getIsHighestACA().equals(Boolean_Enum.NULL) ? "": (degree.getIsHighestACA().equals(Boolean_Enum.FALSE) ? "0" : "1"));			
						obj.put("ACACNumber", degree.getAcaCNumber() != null ? degree.getAcaCNumber() : "");
						obj.put("learningStyle", degree.getLearningStyle() != null ? degree.getLearningStyle() : "");

						EmployeeCef eduFileCef = degree.getEmployeeEDUCef();
						EmployeeCef acaFileCef = degree.getEmployeeACACef();		
						obj.put("EDUFileID", eduFileCef != null ? eduFileCef.getId() : "");
						obj.put("EDUFileName", eduFileCef != null ? eduFileCef.getUploadFileName() : "");
						obj.put("EDUFiled", "");

						obj.put("ACAFileID", acaFileCef != null ? acaFileCef.getId() : "");
						obj.put("ACAFileName", acaFileCef != null ? acaFileCef.getUploadFileName() : "");
						obj.put("ACAFiled", "");
						degreeCefArr.add(obj);
					}
				}
				employeeCef.put("degreeCef", degreeCefArr);
				Set<ProfessionalTitle> professionalTitleSet = employee.getProfessionalTitleSet();
				JSONArray professionalCefArr = new JSONArray();
				if (professionalTitleSet.size() > 0) {
					for (ProfessionalTitle professionalTitle : professionalTitleSet) {
						JSONObject obj = new JSONObject();
						obj.put("id", professionalTitle.getId());
						obj.put("nameId", professionalTitle.getNameDicItem() != null ? professionalTitle.getNameDicItem().getId() : "");
						obj.put("name", professionalTitle.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalTitle.getNameDicItem().getId()) : "");
						obj.put("grade", professionalTitle.getGrade().getState());
						obj.put("categoryId", professionalTitle.getCategoryDicItem() != null ? professionalTitle.getCategoryDicItem().getId() : "");
						obj.put("category", professionalTitle.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalTitle.getCategoryDicItem().getId()) : "");
						obj.put("major", professionalTitle.getMajor());
						obj.put("highestLevel", professionalTitle.getHighestLevel() != null ? (professionalTitle.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
						obj.put("reviewMethod", professionalTitle.getReviewMethod() != null ? professionalTitle.getReviewMethod().getState():"");
						obj.put("issuanceDate", professionalTitle.getIssuanceDate());
						obj.put("issuanceUnit", professionalTitle.getIssuanceUnit());
						obj.put("effectiveDate", professionalTitle.getEffectiveDate());
						obj.put("evaluationDate", professionalTitle.getEvaluationDate());
						obj.put("evaluationUnit", professionalTitle.getEvaluationUnit());
						obj.put("certificateNumber", professionalTitle.getCertificateNumber());
						EmployeeCef professionalCef = professionalTitle.getProfessionalCef();
						obj.put("fileId", professionalCef != null ? professionalCef.getId() : "");
						obj.put("fileName", professionalCef != null ? professionalCef.getUploadFileName() : "");
						obj.put("filed", "");
						professionalCefArr.add(obj);
					}
				}
				employeeCef.put("professionalCef", professionalCefArr);
				Set<ProfessionalQualification> professionalQualificationSet = employee.getProfessionalQualificationSet();
				JSONArray professionalQualifyCefArr = new JSONArray();
				if (professionalQualificationSet.size() > 0) {
					for (ProfessionalQualification professionalQualification : professionalQualificationSet) {
						JSONObject obj = new JSONObject();
						obj.put("id", professionalQualification.getId());
						obj.put("categoryId", professionalQualification.getCategoryDicItem() != null ? professionalQualification.getCategoryDicItem().getId() : "");
						obj.put("category", professionalQualification.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalQualification.getCategoryDicItem().getId()) : "");
						obj.put("nameId", professionalQualification.getNameDicItem() != null ? professionalQualification.getNameDicItem().getId() : "");
						obj.put("name", professionalQualification.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalQualification.getNameDicItem().getId()) : "");
						obj.put("certificateName", professionalQualification.getCertificateName());
						obj.put("grade", professionalQualification.getGrade().getState());
						obj.put("theoryScore", professionalQualification.getTheoryScore());
						obj.put("operationScore", professionalQualification.getOperationScore());
						obj.put("highestLevel", professionalQualification.getHighestLevel() != null ? (professionalQualification.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
						obj.put("description", professionalQualification.getDescription());
						obj.put("issuanceDate", professionalQualification.getIssuanceDate());
						obj.put("evaluationScore", professionalQualification.getEvaluationScore());
						obj.put("issuanceUnit", professionalQualification.getIssuanceUnit());
						obj.put("certificateNumber", professionalQualification.getCertificateNumber());
						obj.put("expirationDate", professionalQualification.getExpirationDate());
						EmployeeCef professionalQualifyCef = professionalQualification.getProfessionalQualifyCef();
						obj.put("fileId", professionalQualifyCef != null ? professionalQualifyCef.getId() : "");
						obj.put("fileName", professionalQualifyCef != null ? professionalQualifyCef.getUploadFileName() : "");
						obj.put("filed", "");
						professionalQualifyCefArr.add(obj);
					}
				}
				employeeCef.put("professionalQualifyCef", professionalQualifyCefArr);
				dataRow.setValue("safetyQualityCef", employeeCef.toJSONString());
				String reviewRecordStr = "";
				if (StringUtils.isNotBlank(employee.getReviewRecord())) {
					JSONArray reviewRecordArr = JSONArray.parseArray(employee.getReviewRecord());
					JSONArray reviewRecordTempArr =new JSONArray();
					for (int j = reviewRecordArr.size() -1; j >= 0 ; j -- ) {
						JSONObject reviewRecord = reviewRecordArr.getJSONObject(j);
						Date reviewTime = reviewRecord.getDate("reviewTime");
						reviewRecord.put("reviewTime", sdf.format(reviewTime));
						reviewRecordTempArr.add(reviewRecord);
					}
					reviewRecordStr = reviewRecordTempArr.toJSONString();
				}
				dataRow.setValue("reviewRecord", reviewRecordStr);
				dataTable.addRow(dataRow);
			} else if (i > startIndex + rows) {
				break;
			}
			i++;
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, totalCount);
	}
	
	/**
	 * 查看安全资质材料
	 * @param request
	 * @return
	 */
	public JSONObject getSafetyQualityCef(HttpServletRequest request) {
		JSONObject employeeCef = new JSONObject();
		
		Employee employee = dao.findById(request.getParameter("employeeId"), Employee.class);
		Set<Degree> degreeSet = employee.getDegreeSet();
		JSONArray degreeCefArr = new JSONArray();
		if (degreeSet.size() > 0) {
			for (Degree degree : degreeSet) {
				JSONObject obj = new JSONObject();
				obj.put("id", degree.getId());
				obj.put("adminssionTime", new SimpleDateFormat("yyyy-M-d").format(degree.getAdminssionTime()));
				obj.put("graduationTime", new SimpleDateFormat("yyyy-M-d").format(degree.getGraduationTime()));
				obj.put("school", degree.getGraduationSchool());
				obj.put("professionalType", degree.getProfessionalTypeDicItem() == null ? "" : degree.getProfessionalTypeDicItem().getId());
				obj.put("professionalTypeValue", degree.getProfessionalTypeDicItem() == null ? "" : CommonHelper.getDictionItemNameByID(request, dao, degree.getProfessionalTypeDicItem().getId()));
				obj.put("major", degree.getMajor() != null ? degree.getMajor() : "");
				obj.put("education", degree.getEducationDicItem() == null ? "" : degree.getEducationDicItem().getId());
				obj.put("educationValue", degree.getEducationDicItem() == null ? "" : CommonHelper.getDictionItemNameByID(request, dao, degree.getEducationDicItem().getId()));
				obj.put("isHigestEDU", degree.getIsHigestEDU().equals(Boolean_Enum.NULL) ? "" : (degree.getIsHigestEDU().equals(Boolean_Enum.FALSE) ? "0": "1"));			
				obj.put("EDUCNumber", degree.getEducationCNumber() != null ? degree.getEducationCNumber() : "");
				obj.put("degree", degree.getDegreeDicItem() != null ? degree.getDegreeDicItem().getId() : "");
				obj.put("degreeValue", degree.getDegreeDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, degree.getDegreeDicItem().getId()) : "");
				obj.put("isHighestACA", degree.getIsHighestACA().equals(Boolean_Enum.NULL) ? "": (degree.getIsHighestACA().equals(Boolean_Enum.FALSE) ? "0" : "1"));			
				obj.put("ACACNumber", degree.getAcaCNumber() != null ? degree.getAcaCNumber() : "");
				obj.put("learningStyle", degree.getLearningStyle() != null ? degree.getLearningStyle() : "");
				
				EmployeeCef eduFileCef = degree.getEmployeeEDUCef();
				EmployeeCef acaFileCef = degree.getEmployeeACACef();		
				obj.put("EDUFileID", eduFileCef != null ? eduFileCef.getId() : "");
				obj.put("EDUFileName", eduFileCef != null ? eduFileCef.getUploadFileName() : "");
				obj.put("EDUFiled", "");
				
				obj.put("ACAFileID", acaFileCef != null ? acaFileCef.getId() : "");
				obj.put("ACAFileName", acaFileCef != null ? acaFileCef.getUploadFileName() : "");
				obj.put("ACAFiled", "");
				degreeCefArr.add(obj);
			}
		}
		employeeCef.put("degreeCef", degreeCefArr);
		Set<ProfessionalTitle> professionalTitleSet = employee.getProfessionalTitleSet();
		JSONArray professionalCefArr = new JSONArray();
		if (professionalTitleSet.size() > 0) {
			for (ProfessionalTitle professionalTitle : professionalTitleSet) {
				JSONObject obj = new JSONObject();
				obj.put("id", professionalTitle.getId());
				obj.put("nameId", professionalTitle.getNameDicItem() != null ? professionalTitle.getNameDicItem().getId() : "");
				obj.put("name", professionalTitle.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalTitle.getNameDicItem().getId()) : "");
				obj.put("grade", professionalTitle.getGrade().getState());
				obj.put("categoryId", professionalTitle.getCategoryDicItem() != null ? professionalTitle.getCategoryDicItem().getId() : "");
				obj.put("category", professionalTitle.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalTitle.getCategoryDicItem().getId()) : "");
				obj.put("major", professionalTitle.getMajor());
				obj.put("highestLevel", professionalTitle.getHighestLevel() != null ? (professionalTitle.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
				obj.put("reviewMethod", professionalTitle.getReviewMethod().getState());
				obj.put("issuanceDate", professionalTitle.getIssuanceDate());
				obj.put("issuanceUnit", professionalTitle.getIssuanceUnit());
				obj.put("effectiveDate", professionalTitle.getEffectiveDate());
				obj.put("evaluationDate", professionalTitle.getEvaluationDate());
				obj.put("evaluationUnit", professionalTitle.getEvaluationUnit());
				obj.put("certificateNumber", professionalTitle.getCertificateNumber());
				EmployeeCef professionalCef = professionalTitle.getProfessionalCef();
				obj.put("fileId", professionalCef != null ? professionalCef.getId() : "");
				obj.put("fileName", professionalCef != null ? professionalCef.getUploadFileName() : "");
				obj.put("filed", "");
				professionalCefArr.add(obj);
			}
		}
		employeeCef.put("professionalCef", professionalCefArr);
		Set<ProfessionalQualification> professionalQualificationSet = employee.getProfessionalQualificationSet();
		JSONArray professionalQualifyCefArr = new JSONArray();
		if (professionalQualificationSet.size() > 0) {
			for (ProfessionalQualification professionalQualification : professionalQualificationSet) {
				JSONObject obj = new JSONObject();
				obj.put("id", professionalQualification.getId());
				obj.put("categoryId", professionalQualification.getCategoryDicItem() != null ? professionalQualification.getCategoryDicItem().getId() : "");
				obj.put("category", professionalQualification.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalQualification.getCategoryDicItem().getId()) : "");
				obj.put("nameId", professionalQualification.getNameDicItem() != null ? professionalQualification.getNameDicItem().getId() : "");
				obj.put("name", professionalQualification.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalQualification.getNameDicItem().getId()) : "");
				obj.put("certificateName", professionalQualification.getCertificateName());
				obj.put("grade", professionalQualification.getGrade().getState());
				obj.put("theoryScore", professionalQualification.getTheoryScore());
				obj.put("operationScore", professionalQualification.getOperationScore());
				obj.put("highestLevel", professionalQualification.getHighestLevel() != null ? (professionalQualification.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
				obj.put("description", professionalQualification.getDescription());
				obj.put("issuanceDate", professionalQualification.getIssuanceDate());
				obj.put("evaluationScore", professionalQualification.getEvaluationScore());
				obj.put("issuanceUnit", professionalQualification.getIssuanceUnit());
				obj.put("certificateNumber", professionalQualification.getCertificateNumber());
				obj.put("expirationDate", professionalQualification.getExpirationDate());
				EmployeeCef professionalQualifyCef = professionalQualification.getProfessionalQualifyCef();
				obj.put("fileId", professionalQualifyCef != null ? professionalQualifyCef.getId() : "");
				obj.put("fileName", professionalQualifyCef != null ? professionalQualifyCef.getUploadFileName() : "");
				obj.put("filed", "");
				professionalQualifyCefArr.add(obj);
			}
		}
		employeeCef.put("professionalQualifyCef", professionalQualifyCefArr);
		
		return employeeCef;
	}
	
	/**
	 * 安全资质审核
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject safetyQualityReview(HttpServletRequest request) {
		try {
			Employee employee = employeeDao.findById(request.getParameter("employeeId"));
			boolean compliant = request.getParameter("compliant").equals(LangHelper.getMessage("auto_676")) ? true : false;
			employee.setCompliant(compliant);
			if (!compliant && StringUtils.isNotBlank(request.getParameter("planCompliantTime"))) {
				Date date = new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("planCompliantTime").trim());
				employee.setPlanCompliantTime(new java.sql.Date(date.getTime()));
			}
			if (!compliant && StringUtils.isNotBlank(request.getParameter("improveMethod"))) {
				String improveMethod = request.getParameter("improveMethod");
				if (improveMethod.equals(ImproveMethod_Enum.improve_education.getState())) {
					employee.setImproveMethod(ImproveMethod_Enum.improve_education);
				} else if (improveMethod.equals(ImproveMethod_Enum.internal_adjustment.getState())) {
					employee.setImproveMethod(ImproveMethod_Enum.internal_adjustment);
				} else if (improveMethod.equals(ImproveMethod_Enum.recruit_employee.getState())) {
					employee.setImproveMethod(ImproveMethod_Enum.recruit_employee);
				}
			}
			// 本次审核记录
			JSONObject reviewRecord = new JSONObject();
			Employee reviewer = employeeDao.findById(GlobalInfo.getUserInfo());
			reviewRecord.put("reviewer", reviewer.getName());    // 审核人
			Date curentDate = CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss");
			reviewRecord.put("reviewTime", curentDate);    // 审核时间
			JSONObject reviewResult = new JSONObject();
			reviewResult.put("compliant", compliant);
			reviewResult.put("planCompliantTime", compliant ? "" : request.getParameter("planCompliantTime"));
			reviewResult.put("improveMethod", compliant ? "" : request.getParameter("improveMethod"));
			reviewResult.put("reviewer", reviewer.getName());    // 审核人
			reviewResult.put("reviewTime", CommonHelper.formatData(curentDate,  "yyyy-MM-dd HH:mm:ss"));    // 审核时间
			reviewRecord.put("reviewResult", reviewResult);    // 审核结果
			
			JSONArray reviewRecordList = new JSONArray();
			if (StringUtils.isNotBlank(employee.getReviewRecord())) {
				reviewRecordList = JSONArray.parseArray(employee.getReviewRecord());
			}
			reviewRecordList.add(reviewRecord);
			employee.setReviewRecord(reviewRecordList.toJSONString());
			employeeDao.update(employee);
			
			// 审核结果邮件通知
			try {
				Set<String> address = new HashSet<String>();
				address.add(employee.getEmail());
				String htmlContent = CommonHelper.setSafetyQualityReviewHtmlContent(compliant, reviewResult);
				CommonHelper.sendMsg2Email(address, LangHelper.getMessage("x_0050"), htmlContent);
			} catch (Exception e) {
				e.printStackTrace();
				logger.error(LangHelper.getMessage("auto_675"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 安全资质报表
	 * @param request
	 * @return
	 */
	public JSONObject safetyQualityReport(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * Integer.parseInt(request.getParameter("rows"));
		int rows = Integer.parseInt(request.getParameter("rows"));
				
		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr=new JSONArray();
		JSONObject  safeMemberTypeObj= new JSONObject();		

		getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj);
		
		Map<Employee,String> allEmloyeeMap = safetyQualityInner(request,dao,dao.getSession(),securityMemberArr);
		int totalCount = allEmloyeeMap.size();
		
		int i = 0;
		for(Employee employee: allEmloyeeMap.keySet()) {
			
			if( i >= startIndex &&  i < startIndex + rows) {

				DataRow dataRow = dataTable.newRow();
				dataRow.setValue("id", employee.getId());
				dataRow.setValue("code", employee.getCode() != null ? employee.getCode() : "");
				dataRow.setValue("name", employee.getName() != null ? employee.getName() : "");
				dataRow.setValue("certificateNumber", employee.getCertificateNumber() != null ? employee.getCertificateNumber() : "");
				dataRow.setValue("memberType",  allEmloyeeMap.get(employee));
				dataRow.setValue("compliant", employee.getCompliant() != null ? (employee.getCompliant() ? LangHelper.getMessage("x_0048") : LangHelper.getMessage("x_0049")) : "");
				dataRow.setValue("improveMethod", employee.getImproveMethod() != null ? employee.getImproveMethod().getState() : "");
				dataRow.setValue("planCompliantTime", employee.getPlanCompliantTime() != null ? employee.getPlanCompliantTime() : "");
				dataTable.addRow(dataRow);
				
			}else if( i >= startIndex + rows) {
				break;
			}
			i++;
			
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, totalCount);
	}
	
	/**
	 * 导出安全资质报表
	 * @param request
	 * @return
	 * @throws IOException
	 */
	public ResponseEntity<byte[]> exportSafetyQualityReport(HttpServletRequest request) throws IOException {
		ResponseEntity<byte[]> response = null;
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);    // 全部导出Integer.MAX_VALUE
		
		Map<String, Object> map = new HashMap<>();
		SystemSetting setting = dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		map.put("company", setting.getComanyName());
		List<Map<String, Object>> qualificationTable = new ArrayList<>();
		
		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr=new JSONArray();
		JSONObject  safeMemberTypeObj= new JSONObject();
		getAllSafeData(dao,dao.getSession(),securityMemberArr,existEmployeeIds ,safeMemberTypeObj);
		
		Map<Employee,String> allEmloyeeMap = safetyQualityInner(request,dao,dao.getSession(),securityMemberArr);
		
		int i = 0;
		for(Employee employee: allEmloyeeMap.keySet()) {
			if( i >= startIndex &&  i < startIndex + rows) {
  
				Map<String, Object> qualification = new HashMap<>();
				qualification.put("number", String.valueOf(i + 1));
				qualification.put("name", employee.getName());
				qualification.put("certificateNumber", employee.getCertificateNumber() != null ? employee.getCertificateNumber() : "");
				String memberType = allEmloyeeMap.get(employee);
				if (memberType.equals(SecurityMemberType_Enum.security_management_member.getState())) {
					memberType = "0";
				} else if (memberType.equals(SecurityMemberType_Enum.special_operation_member.getState())) {
					memberType = "1";
				} else if (memberType.equals(SecurityMemberType_Enum.high_risk_operation_member.getState())) {
					memberType = "2";
				}
				qualification.put("memberType", memberType);
				qualification.put("compliant", employee.getCompliant() != null ? (employee.getCompliant() ? "1" : "0") : "0");
				String improveMethod = "";
				if (employee.getImproveMethod() != null) {
					if (employee.getImproveMethod().equals(ImproveMethod_Enum.improve_education)) {
						improveMethod = "0";
					} else if (employee.getImproveMethod().equals(ImproveMethod_Enum.internal_adjustment)) {
						improveMethod = "1";
					} else if (employee.getImproveMethod().equals(ImproveMethod_Enum.recruit_employee)) {
						improveMethod = "2";
					}
				}
				qualification.put("improveMethod", improveMethod);
				qualification.put("planCompliantTime", employee.getPlanCompliantTime() != null ? new SimpleDateFormat("yyyy-MM-dd").format(employee.getPlanCompliantTime()) : "");
				qualificationTable.add(qualification);
			}else if( i >= startIndex + rows) {
				break;
			}
			i++;
		}
		map.put("qualificationTable", qualificationTable);
		
		ServletContext servletContext = request.getServletContext();
		String templateFile = servletContext.getRealPath("/trainWeb/template/word");    // 模板文件所在位置
		String xmlName = "safety_qualification_report.xml";
		String docxName = "safety_qualification_report.docx";
		String customName = "safety_qualification_report_export.doc";
		response = CommonHelper.exportFile(map, templateFile, xmlName, docxName, customName, false, null, distributionBase, true);
		
		return response;
	}
	
	/**
	 * 安全资质报表饼状图
	 * @return
	 */
	public JSONObject safetyQualityReportDistribution(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();

		Set<String> existEmployeeIds = new HashSet<String>();
		JSONArray securityMemberArr = new JSONArray();
		JSONObject safeMemberTypeObj = new JSONObject();
		getAllSafeData(dao, dao.getSession(), securityMemberArr, existEmployeeIds, safeMemberTypeObj);
		
		int total = securityMemberArr.size();
		JSONObject memberItems = new JSONObject();
		List<Employee> employeeList1 = new ArrayList<>();
		List<Employee> employeeList2 = new ArrayList<>();
		List<Employee> employeeList3 = new ArrayList<>();
		int[] rate1 = new int[2];
		int[] rate2 = new int[2];
		int[] rate3 = new int[2];
		JSONObject obj1 = new JSONObject();
		JSONObject obj2 = new JSONObject();
		JSONObject obj3 = new JSONObject();
		JSONObject obj4 = new JSONObject();
		for (int i = 0; i < total; i++) {
			JSONObject securityMember = securityMemberArr.getJSONObject(i);
			String memberType = securityMember.getString("memberType");
			Employee employee = (Employee) securityMember.get("employee");
			if (memberType.equals(SecurityMemberType_Enum.security_management_member.getState())) {
				employeeList1.add(employee);
			} else if (memberType.equals(SecurityMemberType_Enum.special_operation_member.getState())) {
				employeeList2.add(employee);
			} else if (memberType.equals(SecurityMemberType_Enum.high_risk_operation_member.getState())) {
				employeeList3.add(employee);
			}
		}
		// 安全管理人员
		for (int i = 0; i < employeeList1.size(); i++) {
			Employee employee = employeeList1.get(i);
			if (employee.getCompliant() != null && employee.getCompliant()) {
				rate1[0]++;
			} else {
				rate1[1]++;
			}
		}
		List<String> rateList1 = new ArrayList<>();
		List<Integer> numList1 = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			double num = employeeList1.size() != 0 ? (double) rate1[i] / employeeList1.size() : 0;
			BigDecimal bigDecimal = new BigDecimal(num * 100).setScale(2, BigDecimal.ROUND_HALF_UP);    // 不四舍五入：RoundingMode.DOWN
			rateList1.add(bigDecimal.toString());
			numList1.add(rate1[i]);
		}
		obj1.put("rateList", rateList1);
		obj1.put("numList", numList1);
		memberItems.put("memberItem1", obj1);
		// 特种作业人员
		for (int i = 0; i < employeeList2.size(); i++) {
			Employee employee = employeeList2.get(i);
			if (employee.getCompliant() != null && employee.getCompliant()) {
				rate2[0]++;
			} else {
				rate2[1]++;
			}
		}
		List<String> rateList2 = new ArrayList<>();
		List<Integer> numList2 = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			double num = employeeList2.size() != 0 ? (double) rate2[i] / employeeList2.size() : 0;
			BigDecimal bigDecimal = new BigDecimal(num * 100).setScale(2, BigDecimal.ROUND_HALF_UP);
			rateList2.add(bigDecimal.toString());
			numList2.add(rate2[i]);
		}
		obj2.put("rateList", rateList2);
		obj2.put("numList", numList2);
		memberItems.put("memberItem2", obj2);
		// 其他高风险岗位操作人员
		for (int i = 0; i < employeeList3.size(); i++) {
			Employee employee = employeeList3.get(i);
			if (employee.getCompliant() != null && employee.getCompliant()) {
				rate3[0]++;
			} else {
				rate3[1]++;
			}
		}
		List<String> rateList3 = new ArrayList<>();
		List<Integer> numList3 = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			double num = employeeList3.size() != 0 ? (double) rate3[i] / employeeList3.size() : 0;
			BigDecimal bigDecimal = new BigDecimal(num * 100).setScale(2, BigDecimal.ROUND_HALF_UP);
			rateList3.add(bigDecimal.toString());
			numList3.add(rate3[i]);
		}
		obj3.put("rateList", rateList3);
		obj3.put("numList", numList3);
		memberItems.put("memberItem3", obj3);
		// 汇总
		List<Double> numList = new ArrayList<>();
		numList.add(total != 0 ? (double) rate1[0] / total : 0);
		numList.add(total != 0 ? (double) rate2[0] / total : 0);
		numList.add(total != 0 ? (double) rate3[0] / total : 0);
		numList.add(total != 0 ? (double) (rate1[1] + rate2[1] + rate3[1]) / total : 0);
		List<BigDecimal> rateList4 = new ArrayList<>();
		rateList4.add(new BigDecimal(numList.get(0) * 100).setScale(2, BigDecimal.ROUND_HALF_UP));
		rateList4.add(new BigDecimal(numList.get(1) * 100).setScale(2, BigDecimal.ROUND_HALF_UP));
		rateList4.add(new BigDecimal(numList.get(2) * 100).setScale(2, BigDecimal.ROUND_HALF_UP));
		rateList4.add(new BigDecimal(numList.get(3) * 100).setScale(2, BigDecimal.ROUND_HALF_UP));
		List<Integer> numList4 = new ArrayList<>();
		numList4.add(rate1[0]);
		numList4.add(rate2[0]);
		numList4.add(rate3[0]);
		numList4.add(rate1[1] + rate2[1] + rate3[1]);
		obj4.put("rateList", rateList4);
		obj4.put("numList", numList4);
		memberItems.put("memberItem4", obj4);
		resultObj.put("total", total);
		resultObj.put("data", memberItems);
		
		return resultObj;
	}
	
	
	/*
	 * 获取安全资质所有人员的集合
	 * 
	 * JSONArray securityMemberArr:  记录人员集合[{"employee":employee,"memberType": type},...];
	 * Set<String> existEmployeeIds:     记录所有人员id集合
	 * JSONObject  memberRangeObj:   记录所有类别成员的id集合，（1）manager:管理人员，operator:操作工，other:其他人员，（2）人员集合:employeeIds,部门集合:departmentIds,岗位集合：quarterIds
		  *格式：
		  *{
		  *   "manager":{"employeeIds":"[]","departmentIds":"[]","quarterIds":"[]"},
		  *  "operator":{"employeeIds":"[]","departmentIds":"[]","quarterIds":"[]"},
		  *   "other":{"employeeIds":"[]","departmentIds":"[]","quarterIds":"[]"}
		  * } 
	 * */
	public  void  getAllSafeData(BaseDaoNoGenerics dao,Session session, JSONArray securityMemberArr,Set<String> existEmployeeIds, JSONObject  safeMemberTypeObj)
	{
		getAllSafeData(dao,session, securityMemberArr, existEmployeeIds,  safeMemberTypeObj, new ArrayList<String>());
	}
	
	public  void  getAllSafeData(BaseDaoNoGenerics dao,Session session, JSONArray securityMemberArr,Set<String> existEmployeeIds, JSONObject  safeMemberTypeObj, List<String> oFList )
	{

		JSONObject  empSafeTypeMapObj=new JSONObject();
		//初始化safeMemberTypeObj
		JSONObject smap=new JSONObject();
		smap.put("employeeIds", new JSONArray());
		smap.put("departmentIds", new JSONArray());
		smap.put("quarterIds", new JSONArray());
		safeMemberTypeObj.put("manager", smap); 

		JSONObject pmap=new JSONObject();
		pmap.put("employeeIds", new JSONArray());
		pmap.put("departmentIds", new JSONArray());
		pmap.put("quarterIds", new JSONArray());
		safeMemberTypeObj.put("operator", pmap); 

		JSONObject omap=new JSONObject();
		omap.put("employeeIds", new JSONArray());
		omap.put("departmentIds", new JSONArray());
		omap.put("quarterIds", new JSONArray());
		safeMemberTypeObj.put("other", omap); 

		List<String> oFitlerList = new ArrayList<String>();
//		oFitlerList.add("id != '' ");
//		oFitlerList.add(" is not null ");
		if(oFList != null && oFList.size() > 0) {
			oFitlerList.addAll(oFList);
		}	

		//按加入时间增序排列
		List<SecurityMember> securityMemberList = dao.findByHQL(session,"from SecurityMember  as E"+	TableHelper.buildfilter(oFitlerList, true)+" order by createTime asc",SecurityMember.class);

		for (SecurityMember existSecurityMember : securityMemberList) {

			String type =existSecurityMember.getMemberType().getState();
			JSONObject typeObj=new JSONObject();

			switch (existSecurityMember.getMemberType()) {
			case security_management_member:
				typeObj=safeMemberTypeObj.getJSONObject("manager");
				break;
			case special_operation_member:
				typeObj=safeMemberTypeObj.getJSONObject("operator");
				break;
			case high_risk_operation_member:
				typeObj=safeMemberTypeObj.getJSONObject("other");
				break;
			default:
				break;
			}

			// 人员对象和人员类别一起返回
			if (existSecurityMember.getEmployee() != null && !existSecurityMember.getEmployee().getDeleted()) {//人员类型
				//添加成员id
				JSONArray targetArr =typeObj.getJSONArray("employeeIds");
				targetArr.add(existSecurityMember.getEmployee().getId());

				//添加成员对应人员的id和类别
				JSONObject targetVaule=new JSONObject();
				targetVaule.put("employee", existSecurityMember.getEmployee());
				targetVaule.put("memberType", type);				
				empSafeTypeMapObj.put(existSecurityMember.getEmployee().getId(), targetVaule);

			}
			if (existSecurityMember.getDepartment() != null && !existSecurityMember.getDepartment().getDeleted()) {

				//添加成员id
				JSONArray targetArr =typeObj.getJSONArray("departmentIds");
				targetArr.add(existSecurityMember.getDepartment().getId());			

				List<Employee> employeeList = existSecurityMember.getDepartment().getEmployeeListEx();
				for (Employee employee : employeeList) {
					if (employee.getnState().equals(EmployeeState.WORK)) {
						//添加成员对应人员的id和类别
						JSONObject targetVaule=new JSONObject();
						targetVaule.put("employee", employee);
						targetVaule.put("memberType", type);				
						empSafeTypeMapObj.put(employee.getId(), targetVaule);
					}
				}
			}
			if (existSecurityMember.getQuarters() != null && !existSecurityMember.getQuarters().getIsDel()) {

				//添加成员id
				JSONArray targetArr =typeObj.getJSONArray("quarterIds");
				targetArr.add(existSecurityMember.getQuarters().getId());		

				Set<Employee> employeeMap = existSecurityMember.getQuarters().getEmployeeMapEx();
				for (Employee emp : employeeMap) {
					if (emp.getnState().equals(EmployeeState.WORK)) {
						//添加成员对应人员的id和类别
						JSONObject targetVaule=new JSONObject();
						targetVaule.put("employee", emp);
						targetVaule.put("memberType", type);				
						empSafeTypeMapObj.put(emp.getId(), targetVaule);
					}
				}
			}
		}

		Set<String> idsKeys = empSafeTypeMapObj.keySet();
		for(String eid : idsKeys) {
			existEmployeeIds.add(eid);	
			JSONObject detailObj = empSafeTypeMapObj.getJSONObject(eid);
			securityMemberArr.add(detailObj);
		}		
	}
	
	
	/*
	 * 判断添加的成员重复性检测
	 * existEmployeeIds：全部人员id的集合；
	 * safeMemberTypeObj：记录各个类别中成员的id集合
	 * memberSouceType:添加成员的类型(employee:人员,department：部门,quarter：职位)
	 * memberType:添加安全成员的类别(0:安全管理人员,1:操作工,2:其他人员)
	 * memberIdArr:添加成员的id集合
	 */
	public JSONObject judgeRepetSafeMember(HttpServletRequest request,BaseDaoNoGenerics dao ,Session session,Set<String> existEmployeeIds, JSONObject  safeMemberTypeObj,String memberSouceType,String memberType,JSONArray memberIdArr ) {
		JSONObject result= new JSONObject();
		
		String errorMsg="";//返回错误提示信息
		String warnMsg="";//返回警告提示信息

		//提前查询出人员、部门、职位
		List<Employee> oEmployeetList =dao.findByHQL(session,"from Employee as E where E.class= Employee and (E.deleted = 0 or E.deleted is null) ",Employee.class);
		List<Department> oDepartmentList = dao.findByHQL(session,"from Department as D where D.class= Department and (D.deleted = 0 or D.deleted is null) ",Department.class);
		List<Quarters> oQuartersList = dao.findByHQL(session,"from Quarters as Q where Q.isDel = 0 or Q.isDel is null",Quarters.class);
		
		Map<String,Employee> employeeDataMap= new HashMap<String,Employee>();
		for(Employee em : oEmployeetList) {
			employeeDataMap.put(em.getId(), em);
		}
		Map<String,Department> departmentDataMap= new HashMap<String,Department>();
		for(Department dep : oDepartmentList) {
			departmentDataMap.put(dep.getId(), dep);
		}
		Map<String,Quarters> quarterDataMap= new HashMap<String,Quarters>();
		for(Quarters em : oQuartersList) {
			quarterDataMap.put(em.getId(), em);
		}
		
		
		JSONObject managerObj=safeMemberTypeObj.getJSONObject("manager");
		JSONArray sEmpArr =managerObj.getJSONArray("employeeIds");
		JSONArray sDepArr =managerObj.getJSONArray("departmentIds");
		JSONArray sQuaArr =managerObj.getJSONArray("quarterIds");

		managerObj=safeMemberTypeObj.getJSONObject("operator");
		JSONArray pEmpArr =managerObj.getJSONArray("employeeIds");
		JSONArray pDepArr =managerObj.getJSONArray("departmentIds");
		JSONArray pQuaArr =managerObj.getJSONArray("quarterIds");

		managerObj=safeMemberTypeObj.getJSONObject("other");
		JSONArray oEmpArr =managerObj.getJSONArray("employeeIds");
		JSONArray oDepArr =managerObj.getJSONArray("departmentIds");
		JSONArray oQuaArr =managerObj.getJSONArray("quarterIds");

		for(int i = 0;i < memberIdArr.size() ;i++) {
			String error="";

			String targetId = memberIdArr.getJSONObject(i).getString("id");
			 
			if(memberSouceType.equals("employee")) {//人员类型
				if(sEmpArr.contains(targetId)) {
					Employee emp = employeeDataMap.get(targetId);
					//"安全管理人员类别中员工"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;"
					error +=		LangHelper.getMessage("z_0546")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(pEmpArr.contains(targetId)) {
					Employee emp = employeeDataMap.get(targetId);
					//"特种作业人员类别中员工"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0547")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(oEmpArr.contains(targetId)) {
					Employee emp = employeeDataMap.get(targetId);
					//"其他高风险岗位操作人员类别中员工"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0548")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				
			}else if(memberSouceType.equals("department")) {//部门类型
				
				if(sDepArr.contains(targetId)) {
					Department emp = departmentDataMap.get(targetId);
					//"安全管理人员类别中部门"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0549")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(pDepArr.contains(targetId)) {
					Department emp = departmentDataMap.get(targetId);
					//"特种作业人员类别中部门"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0550")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(oDepArr.contains(targetId)) {
					Department emp = departmentDataMap.get(targetId);
					//"其他高风险岗位操作人员类别中部门"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0551")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				
			}else if(memberSouceType.equals("quarter")) {//职位类型
				
				if(sQuaArr.contains(targetId)) {
					Quarters emp = quarterDataMap.get(targetId);
					//"安全管理人员类别中职位"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0552")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(pQuaArr.contains(targetId)) {
					Quarters emp = quarterDataMap.get(targetId);
					//"特种作业人员类别中职位"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0553")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				if(oQuaArr.contains(targetId)) {
					Quarters emp = quarterDataMap.get(targetId);
					//"其他高风险岗位操作人员类别中职位"+":"+emp.getName()+"("+emp.getCode()+")"+"已存在"+"!;&nbsp;&nbsp;";
					error +=		LangHelper.getMessage("z_0554")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0101")+"!;&nbsp;&nbsp;";
				}
				
			}
			
			if(!error.equals("")){
				errorMsg+="<p>"+error+"</p>";
			}
			
			String ignoreStr = request.getParameter("ignore");
			if(!errorMsg.isEmpty() ||  StringUtils.isNotEmpty(ignoreStr) &&  Boolean.parseBoolean(ignoreStr)) {//忽略重复性检测则退出当前循环
				continue;
			}
			
			String warn="";
			if(memberSouceType.equals("employee")) {//人员类型
				Employee emp = employeeDataMap.get(targetId);
				if (emp.getnState().equals(EmployeeState.WORK) && existEmployeeIds.contains(emp.getId())) {
					//"人员"+":"+emp.getName()+"("+emp.getCode()+")"+" 与已添加的人员集合重复"+"!;&nbsp;&nbsp;";		
					warn +=		LangHelper.getMessage("auto_1763")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0557")+"!;&nbsp;&nbsp;";			
				}
			}else	if(memberSouceType.equals("department")) {//部门类型
				Department emp = departmentDataMap.get(targetId);
				List<Employee> employeeList = emp.getEmployeeListEx();
				String desc="";
				for (Employee employee : employeeList) {
					if (employee.getnState().equals(EmployeeState.WORK)) {
						if(existEmployeeIds.contains(employee.getId())) {
							desc +=	employee.getName()+"("+employee.getCode()+")"+";&nbsp;&nbsp;";
						}
					}
				}
				if(StringUtils.isNotEmpty(desc)) {
					//"部门"+":"+emp.getName()+"("+emp.getCode()+")"+"中的人员"+":"+desc+" 与已添加的人员集合重复"+"!;&nbsp;&nbsp;";		
					warn +=		LangHelper.getMessage("z_0555")+":"+emp.getName()+"("+emp.getCode()+")"+LangHelper.getMessage("z_0556")+":"+desc+" "+LangHelper.getMessage("z_0557")+"!;&nbsp;&nbsp;";			
				}
			}else if(memberSouceType.equals("quarter")) {//职位类型
				Quarters quarter = quarterDataMap.get(targetId);
				Set<Employee> employeeMap = quarter.getEmployeeMapEx();
				String desc="";
				for (Employee temp : employeeMap) {
					if (temp.getnState().equals(EmployeeState.WORK)) {
						if(existEmployeeIds.contains(temp.getId())) {
							desc +=	temp.getName()+"("+temp.getCode()+")"+";&nbsp;&nbsp;";
						}
					}
				}
				if(StringUtils.isNotEmpty(desc)) {
					//"岗位"+":"+quarter.getName()+"("+quarter.getCode()+")"+"中的人员"+":"+desc+" 与已添加的人员集合重复"+"!;&nbsp;&nbsp;";
					warn +=		LangHelper.getMessage("z_0558")+":"+quarter.getName()+"("+quarter.getCode()+")"+LangHelper.getMessage("z_0556")+":"+desc+" "+LangHelper.getMessage("z_0557")+"!;&nbsp;&nbsp;";
				}
			}		 
			
			if(!warn.equals("")){
				warnMsg+="<p>"+warn+"</p>";
			}
			
       }
		
		result.put("error", errorMsg);
		result.put("warn", warnMsg);
		return result;
	}
	
	
	
}
