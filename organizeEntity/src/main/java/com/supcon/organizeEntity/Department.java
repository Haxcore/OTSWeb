package com.supcon.organizeEntity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.sql.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class Department  extends Organize{
	public static String RootId="root";
	public Department()
	{
		setEmployeeList(new ArrayList<Employee>());
		setChildrenList(new ArrayList<Department>());
		
		setWorkOutItemMap(new HashMap<String, WorkOutItem>());
		setCode("");
	}
	
	public JSONObject getTreeJson()
	{
		JSONObject oRoot = new JSONObject();
		JSONObject metadata = new JSONObject();
		metadata.put("id", this.getId());
		
		JSONObject attr = new JSONObject();
		
		attr.put("code",this.getCode());
		attr.put("id", this.getId());
		attr.put("dname", LangHelper.getMessage(this.getName()));
		
		oRoot.put("metadata", metadata);
		oRoot.put("attr", attr);
		
		
		JSONObject oData = new JSONObject();
		
		oData.put("title", this.getCode()+":"+LangHelper.getMessage(this.getName()));
		
		oRoot.put("data", oData);
		
		JSONArray oChildAry = new JSONArray();
		
		
		for(Department iter : this.getChildrenList())
		{
			 if(iter==null) {
				 continue;
			 }
			oChildAry.add(iter.getTreeJson( ));
			
		}
		
		oRoot.put("children", oChildAry);
		return oRoot;
	}
	
	public JSONObject getTreeWithEmployeeJson(HttpServletRequest request)
	{
		JSONObject oRoot = new JSONObject();
		JSONObject metadata = new JSONObject();
		metadata.put("id", this.getId());
		
		JSONObject attr = new JSONObject();
		
		attr.put("code",this.getCode());
		attr.put("id", this.getId());
		
		oRoot.put("metadata", metadata);
		oRoot.put("attr", attr);
		
		
		JSONObject oData = new JSONObject();
		
		oData.put("title", this.getCode()+":"+LangHelper.getMessage(this.getName()));
		
		oRoot.put("data", oData);
		
		JSONArray oChildAry = new JSONArray();
		
		
		for(Department iter : this.getChildrenList())
		{
			JSONObject oIterdata = new JSONObject();
			JSONObject oImetadata = new JSONObject();
			JSONObject oIroot = new JSONObject();
			JSONObject oIattr = new JSONObject();

			oImetadata.put("id", iter.getId());
			oIroot.put("metadata", oImetadata);

			oIattr.put("code",iter.getCode());
			oIattr.put("id", iter.getId());
			oIroot.put("attr", oIattr);
			oIterdata.put("title", iter.getCode()+":"+LangHelper.getMessage(iter.getName()));
			oIroot.put("hasChild", (iter.getChildrenList() != null && iter.getChildrenList().size() > 0) || (iter.getEmployeeListEx() != null && iter.getEmployeeListEx().size() > 0) );//是否含有子节点
			oIroot.put("data", oIterdata);
			oIroot.put("type", "Department");
			oChildAry.add(oIroot);
			
		}
		oRoot.put("children", oChildAry);
		
		oRoot.put("hasChild", (this.getChildrenList() != null && this.getChildrenList().size() > 0) || (this.getEmployeeListEx() != null && this.getEmployeeListEx().size() > 0) );//是否含有子节点\
	
		if( this.getEmployeeListEx() != null &&  this.getEmployeeListEx().size() > 0 ){
			
			 List<Employee> filterEmpList  =  new ArrayList<Employee>();
			
			if (request.getParameter("employeeName") != null && !request.getParameter("employeeName").isEmpty()) {
				filterEmpList =  this.getEmployeeListEx().stream()
						.filter(r -> LangHelper.getMessage(r.getName()).contains(request.getParameter("employeeName")))
						.collect(Collectors.toList());
			}else{
				 filterEmpList  =  this.getEmployeeListEx();
			}
			
			if (request.getParameter("fstate") != null && !request.getParameter("fstate").isEmpty()) {	
				if (request.getParameter("fstate").equals("1")) {
					filterEmpList =filterEmpList.stream()
							.filter(r ->r.getnState().getValue() ==1)
							.collect(Collectors.toList());
				}else if (request.getParameter("fstate").equals("2")) {
					filterEmpList = filterEmpList.stream()
							.filter(r ->r.getnState().getValue() ==2)
							.collect(Collectors.toList());
				}
			}
			
			for(Employee employee: filterEmpList){
				
				JSONObject oIterdata = new JSONObject();
				JSONObject oImetadata = new JSONObject();
				JSONObject oIroot = new JSONObject();
				JSONObject oIattr = new JSONObject();

				oImetadata.put("id", employee.getId());
				oIroot.put("metadata", oImetadata);

				oIattr.put("code",employee.getCode());
				oIattr.put("id", employee.getId());
				oIroot.put("attr", oIattr);
				oIterdata.put("title", LangHelper.getMessage(employee.getName()));
				oIroot.put("data", oIterdata);
				oIroot.put("type", "Employee");
				oChildAry.add(oIroot); 				
			}
		}
		return oRoot;
	}
	
	
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=WorkOutItem.class)
	@JoinColumn(name="dep") 
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Map<String, WorkOutItem> workOutItemMap;

	
	
	@OneToMany(fetch = FetchType.LAZY, cascade=CascadeType.ALL)
	@JoinColumn(name="OwnerDep_ID")
	@OrderColumn(name="DepartmentIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Employee> employeeList;

	

	//有效开始时间
	@Column(name="effectiveStartDateTime")
	private	Date effectiveStartDateTime;

	//有效结束时间
	@Column(name="effectiveEndDateTime")
	private	Date effectiveEndDateTime;
	
	public Date getEffectiveStartDateTime() {
		return effectiveStartDateTime;
	}

	public void setEffectiveStartDateTime(Date effectiveStartDateTime) {
		this.effectiveStartDateTime = effectiveStartDateTime;
	}

	public Date getEffectiveEndDateTime() {
		return effectiveEndDateTime;
	}

	public void setEffectiveEndDateTime(Date effectiveEndDateTime) {
		this.effectiveEndDateTime = effectiveEndDateTime;
	}

	public List<Employee> getEmployeeAllList() {
		return employeeList;
	}
	
	public List<Employee> getEmployeeListEx() {
		return employeeList.stream().filter(x -> ( x != null && (x.getDeleted() == null || !x.getDeleted()))).collect(Collectors.toList());
	}

	public void setEmployeeList(List<Employee> employeeList) {
		this.employeeList = employeeList;
	}
	
	
	public Department getParent() {
		return parent;
	}

	public void setParent(Department parent) {
		this.parent = parent;
	}
	public List<Department> getChildrenList() {
		return childrenList;
	}

	public void setChildrenList(List<Department> childrenList) {
		this.childrenList = childrenList;
	}

	//@ElementCollection(fetch = FetchType.LAZY)	  
	//@CollectionTable(name="DepartmentMemberRefTable")
	//@OrderColumn(name="DepartmentIndex")
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity=Department.class)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name="parent")
	@OrderColumn(name="DepartmentIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Department> childrenList;

	 
	@ManyToOne(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
    @JoinColumn(name="parent",nullable=true)
	private Department parent;
	
	
	
	public void getAllChildrenList(List<Department> list)  {
		// TODO Auto-generated method stub
		
		list.add(this);
		for(Department iter : this.getChildrenList())
		{
			
			
			iter.getAllChildrenList(list);
			
		}
		
	}

	public Map<String, WorkOutItem> getWorkOutItemMap() {
		return workOutItemMap;
	}

	public void setWorkOutItemMap(Map<String, WorkOutItem> workOutItemMap) {
		this.workOutItemMap = workOutItemMap;
	}

	
	public List<Employee> getPrimaryEmployeeInner(Session session,BaseDaoNoGenericsImp dao){

		List<String> quatersIdArr =  session ==null ? 	dao.getSession().createQuery("select W.oQuarters.id from WorkOutItem as W where W.parent.id =\'"+this.getId()+"\' and W.isPrimary = 1" ).list() : session.createQuery("select W.oQuarters.id from WorkOutItem as W where W.parent.id =\'"+this.getId()+"\' and W.isPrimary = 1" ).list();


		if(quatersIdArr.size() == 0)
		{
			return new ArrayList<Employee>();
		}
		String quartersIds="";
		for (String qId:quatersIdArr)
		{
			if(quartersIds.isEmpty()) {
				quartersIds+="\'" + qId + "\'";
			}else {
				quartersIds+=",\'" + qId + "\'";
			}	

		}

		List<Employee> employeList=session ==null ? 
				dao.findByHQL("from Employee as E  where E.department.id =\'"+this.getId()+"\' and E.quarters.id in (" + quartersIds + ")", Employee.class):dao.findByHQL(session,"from Employee as E  where E.department.id =\'"+this.getId()+"\' and E.quarters.id in (" + quartersIds + ")", Employee.class);


		return employeList;
	}
	
	public List<Employee> getPrimaryEmployee( BaseDaoNoGenericsImp dao) {
		

         return getPrimaryEmployeeInner(null,dao);
	}
	
	public List<Employee> getPrimaryEmployee(Session session,BaseDaoNoGenericsImp dao) {

		return getPrimaryEmployeeInner(session,dao);
	}

	public String getPath() {
		// TODO Auto-generated method stub
		
		if(this.getParent() != null)
		{
			return this.getParent().getPath() +"/" + this.getName();
		}
		return this.getName();
	}
	
	public String getCode_path() {
		if(this.getParent() != null)
		{
			return this.getParent().getCode() +"/" + this.getCode();
		}
		return this.getCode();
	}
	
	public List<Employee> getEmployeeList(Boolean state) {
		
		EmployeeState emState=state !=null ? state? EmployeeState.WORK : EmployeeState.LEAVE : null;
		
		if(emState != null){
			return employeeList.stream().filter(x -> ( x != null  && x.getnState().equals(emState) && (x.getDeleted() == null || !x.getDeleted()))).collect(Collectors.toList());
		}else{
			return employeeList.stream().filter(x -> ( x != null  &&  x.getDeleted() == null || !x.getDeleted())).collect(Collectors.toList());
		}	
		
	}
	public Set<Employee> getAllChildEmployeeList(Boolean state) {
		
		List<Department> list=new ArrayList<Department>();
		
		this.getAllChildrenList(list);
		
		Set<Employee> set=new HashSet<Employee>();
		
		for (Department department : list) {
			
			set.addAll(department.getEmployeeList(state));
		}
		
		return set;
		
	}

	public Set<Department> getParents(Set<Department> parents) {

		Department depart=this;
		while(depart!=null) {
			parents.add(depart);
			depart=depart.getParent();
		}
		return parents;
	}
	
	
	public List<Department > getParents() {

		List<Department > parents=new ArrayList<Department>();
		Department depart=this;
		while(depart!=null) {
			parents.add(depart);
			depart=depart.getParent();
		}
		return parents;
	}

	/**
	 * SaaS化区分公司和部门
	 */
	private Boolean isCompany;
	
	/**
	 * 公司属性
	 */
	private String companyAttr;
	/**
	 * 公司类别
	 */
	private String companyType;
	
	/**
	 * 信用代码
	 */
	private String companyCertCode;

	public Boolean getCompany() {
		return isCompany != null ? isCompany : false;
	}

	public void setCompany(Boolean company) {
		isCompany = company;
	}

	public String getCompanyAttr() {
		return companyAttr;
	}

	public void setCompanyAttr(String companyAttr) {
		this.companyAttr = companyAttr;
	}

	public String getCompanyType() {
		return companyType;
	}

	public void setCompanyType(String companyType) {
		this.companyType = companyType;
	}

	public String getCompanyCertCode() {
		return companyCertCode;
	}

	public void setCompanyCertCode(String companyCertCode) {
		this.companyCertCode = companyCertCode;
	}
	
	public Set<String> getValidSaasApplications(){
		return null;
	} 
	
	
}
