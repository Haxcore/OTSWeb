package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Entity.enumClass.SecurityMemberType_Enum;

/**
 * 安全资质人员
 * @author lijiaxin
 * @date 2023年7月18日
 *
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class SecurityMember {
	
	public SecurityMember() {
		setCreateTime(new Date((new Timestamp(System.currentTimeMillis()).getTime())));
	}

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;
	
	// 人员
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)    // 删除时撤销所有的外键关联
	@JoinColumn(name = "employee", nullable = true)
	private Employee employee;
	
	// 部门
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)    // 删除时撤销所有的外键关联
	@JoinColumn(name = "department", nullable = true)
	private Department department;
	
	// 职位
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH)    // 删除时撤销所有的外键关联
	@JoinColumn(name = "quarters", nullable = true)
	private Quarters quarters;
	
	// 类型
	@Column(name = "memberType")
	private SecurityMemberType_Enum memberType;
	
	// 创建时间
	@Column
	private Date createTime;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Department getDepartment() {
		return department;
	}

	public void setDepartment(Department department) {
		this.department = department;
	}

	public Quarters getQuarters() {
		return quarters;
	}

	public void setQuarters(Quarters quarters) {
		this.quarters = quarters;
	}

	public SecurityMemberType_Enum getMemberType() {
		return memberType;
	}

	public void setMemberType(SecurityMemberType_Enum memberType) {
		this.memberType = memberType;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}
	
	public String getTypeText() {
		if (this.getEmployee() != null) {
			return "" + LangHelper.getMessage("2001_11") + "";
		}
		if (this.getDepartment() != null) {
			return "" + LangHelper.getMessage("2001_10") + "";
		}
		if (this.getQuarters() != null) {
			return "" + LangHelper.getMessage("auto_1694") + "";
		}
		
		return "";
	}
	
	public int getType() {
		if (this.getEmployee() != null) {
			return 0;
		}
		if (this.getDepartment() != null) {
			return 1;
		}
		if (this.getQuarters() != null) {
			return 2;
		}
		return 0;
	}
	
	public String getName() {
		if (this.getEmployee() != null) {
			return this.getEmployee().getName();
		}
		if (this.getDepartment() != null) {
			return this.getDepartment().getName();
		}
		if (this.getQuarters() != null) {
			return this.getQuarters().getName();
		}
		
		return "";
	}
	
	
	public String getEmployeeMemberHQLStr(BaseDaoNoGenerics dao,Session session,String  memberFilterCmd){

		String employeeidCmd = "";
		String quartersidCmd = "";
		String depidCmd = "";
		String visitoridCmd = "";
		String companyidCmd = "";
		
		String memberCmd = StringUtils.isNotEmpty(memberFilterCmd) ? " and  "+memberFilterCmd : "";
		
		//注意这里的order排序createTime asc不能变，涉及到不同的人员根据不同的添加顺序，最终决定人员的类型
		List<SecurityMember> securityMemberList = dao.findByHQL(session,"from SecurityMember where id != '' and id is not null "+memberCmd+" order by createTime asc",SecurityMember.class);


		for (SecurityMember iter : securityMemberList) {
			if (iter == null) {
				continue;

			}
			if (iter.getEmployee() != null && !iter.getEmployee().getDeleted()) {
				if (employeeidCmd.isEmpty()) {
					employeeidCmd = "\'" + iter.getEmployee().getCode() + "\'";
				} else {
					employeeidCmd += ",\'" + iter.getEmployee().getCode() + "\'";
				}

			}
			if (iter.getDepartment() != null && !iter.getDepartment().getDeleted()) {
				if (depidCmd.isEmpty()) {
					depidCmd = "\'" + iter.getDepartment().getId() + "\'";
				} else {
					depidCmd += ",\'" + iter.getDepartment().getId() + "\'";
				}

			}
			if (iter.getQuarters() != null && !iter.getQuarters().getIsDel()) {
				if (quartersidCmd.isEmpty()) {
					quartersidCmd = "\'" + iter.getQuarters().getId() + "\'";
				} else {
					quartersidCmd += ",\'" + iter.getQuarters().getId() + "\'";
				}

			}

			/*if (iter.getVisitor() != null) {
				if (visitoridCmd.isEmpty()) {
					visitoridCmd = "\'" + iter.getVisitor().getId() + "\'";
				} else {
					visitoridCmd += ",\'" + iter.getVisitor().getId() + "\'";
				}

			}
			if (iter.getCompany() != null) {
				if (companyidCmd.isEmpty()) {
					companyidCmd = "\'" + iter.getCompany().getId() + "\'";
				} else {
					companyidCmd += ",\'" + iter.getCompany().getId() + "\'";
				}

			}*/

		}

		String strCmd = "";

		if (!employeeidCmd.isEmpty()) {
			List<String> list = Arrays.asList(employeeidCmd.split(","));

			List<List<String>> lids = CommonHelper.sliceList(list);

			for (List<String> lt : lids) {

				String strOper = "";
				if (strCmd.isEmpty()) {
					strOper = "  ";
				} else {
					strOper = " or ";
				}
				strCmd += strOper + ("   e.code in (" + StringUtils.join(lt, ",") + ")");
			}
		}
		if (!depidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + depidCmd + ")");
		}
		if (!quartersidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}

			strCmd += strOper + ("  e.quarters.id in (" + quartersidCmd + ")");
		}

		if (!visitoridCmd.isEmpty()) {

			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("  e.id in (" + visitoridCmd + ")");

		}
		if (!companyidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + companyidCmd + ")");
		}
		if (!strCmd.isEmpty()) {
			strCmd = " and (" + strCmd + ")";
		}
		return strCmd;
	}
	
	/*
	 * 获取安全资质所有人员的集合
	 * */
	public  List<Employee> getEmployeeMemberList(HttpServletRequest request,BaseDaoNoGenerics dao,Session session)
	{

		String type = request.getParameter("type") != null  ? request.getParameter("type") : "";
		String ftype= "";
		
		if(StringUtils.isNotEmpty(type)) {
			if(type.equals(SecurityMemberType_Enum.security_management_member.getState())) {
				ftype=" memberType= 0";
			}
			else if(type.equals(SecurityMemberType_Enum.special_operation_member.getState())) {
				ftype=" memberType= 1";
			}
			else if(type.equals(SecurityMemberType_Enum.high_risk_operation_member.getState())) {
				ftype=" memberType= 2";
			}
		}
	
		
		// 筛选人员的条件
		String strCmd=getEmployeeMemberHQLStr(dao,session,ftype);
		
		String name = request.getParameter("name") != null  ? request.getParameter("name") : "";
		String reviewStatus = request.getParameter("reviewStatus") != null  ? request.getParameter("reviewStatus") : "";
		String compliant = request.getParameter("compliant") != null ? request.getParameter("compliant") : "";
		
 
		if (StringUtils.isNotEmpty(name)) {
			strCmd += " and e.name like \'%"+name+"%\' ";
		}
		 
		if (reviewStatus.equals(LangHelper.getMessage("x_0046"))){//已审核			
			strCmd += " and e.reviewRecord is not null and e.reviewRecord != '' "; 
		}else if (reviewStatus.equals(LangHelper.getMessage("x_0047"))){//待审核			
			strCmd += " and (e.reviewRecord is  null or e.reviewRecord = '') "; 
		}
		
		if (compliant.equals(LangHelper.getMessage("x_0048"))){//已达标
			strCmd += " and e.compliant is not null and e.compliant = 1 "; 
		}else if (compliant.equals(LangHelper.getMessage("x_0049"))){//未达标			
			strCmd += " and (e.compliant is  null or e.compliant = 0 ) "; 
		}
		
		if(strCmd.isEmpty())
		{
			return new ArrayList<Employee>();
		}
		
		String order = "";
		//编码
		 if (request.getParameter("sidx").toString().equals("code")) {
			 order = " order by e.code " + request.getParameter("sord").toString();
		 }
		 //姓名
		 if (request.getParameter("sidx").toString().equals("name")) {
			 order = " order by e.name " + request.getParameter("sord").toString();
		 }
		 //身份证号
		 if (request.getParameter("sidx").toString().equals("certificateNumber")) {
			 order = " order by e.certificateNumber " + request.getParameter("sord").toString();
		 }
		 //审核状态
		 if (request.getParameter("sidx").toString().equals("reviewStatus")) {
			 order = " order by e.reviewRecord " + request.getParameter("sord").toString();
		 }
		 //安全资质达标情况
		 if (request.getParameter("sidx").toString().equals("compliant")) {
			 order = " order by e.compliant " + request.getParameter("sord").toString();
		 }
		 // 达标整改措施
		 if (request.getParameter("sidx").toString().equals("improveMethod")) {
			 order = " order by e.improveMethod " + request.getParameter("sord").toString();
		 }
		// 计划达标时间
		 if (request.getParameter("sidx").toString().equals("planCompliantTime")) {
			 order = " order by e.planCompliantTime " + request.getParameter("sord").toString();
		 }
		
 
		return	dao.findByHQL(session,"from Employee as e  where e.department is not null  and e.nState=0 " + strCmd +order, Employee.class);
	}

}
