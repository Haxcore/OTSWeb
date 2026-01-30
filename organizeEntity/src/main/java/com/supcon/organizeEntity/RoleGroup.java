package com.supcon.organizeEntity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.LangHelper;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;


@Entity
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class RoleGroup {
	
	
	public RoleGroup()
	{
		id=UUID.randomUUID().toString();
		setEmployeeList(new ArrayList<Employee>());
		setDepartmentList(new ArrayList<Department>());
		childrenList=new ArrayList<RoleGroup>();
		setVisitorList(new ArrayList<Visitor>());
		setVisitorCompanyList(new ArrayList<VisitorCompany>());
		setQuarterList(new ArrayList<Quarters>());
	    setAuthorityList(new ArrayList<Authority>());

	}
	
    @Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
    private String id;
    @Column
	private String code;
    @Column
	private String name;

	
    /**
     * 集合映射生成关联表-权限项多对多映射
     */
    @ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_AuthorityItem",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="authorityItem_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<AuthorityItem>  authorityItemList;
	 	
    /**
     * 成员-角色 多对多映射
     */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_employee",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="employee_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Employee> employeeList;//集合映射生成关联表
	
    /**
     * 部门-角色多对多映射
     */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_department",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="department_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Department> departmentList;
	
	
	 /**
     * 成员-访客 多对多映射
     */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_visitor",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="visitor_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Visitor> visitorList;//集合映射生成关联表
	
	/**
     * 公司-角色多对多映射
     */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_visitorCompany",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="visitorCompany_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<VisitorCompany> visitorCompanyList;
	
	 /**
     * 职位-角色 多对多映射
     */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="RoleGroup_quarter",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="quarter_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Quarters> quarterList;//集合映射生成关联表

	/**
	 * 权限-角色多对多映射
	 */
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY,targetEntity=Authority.class)
	//@JoinTable(name="RoleGroup_Authority",joinColumns={@JoinColumn(name="RoleGroup_id")},inverseJoinColumns ={@JoinColumn(name="Authority_id")})
	@JoinColumn(name="Role_ID")
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<Authority> AuthorityList;
	
	public List<Authority> getAuthorityList() {
		return AuthorityList;
	}
	public void setAuthorityList(List<Authority> authorityList) {
		AuthorityList = authorityList;
	}

	@OneToMany(fetch=FetchType.LAZY)
	@JoinColumn(name="RoleGroup_id")
	@OrderColumn(name="RoleGroupIndex")
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private List<RoleGroup> childrenList;

	 
	@ManyToOne(cascade=CascadeType.ALL,fetch=FetchType.LAZY,optional=true)
    @JoinColumn(name="parent",nullable=true)
	private RoleGroup parent;
	
	
	//saas专用的属性，一个角色组绑定一个用户
	@Column
	private String ownerUserid;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}

	public String getCode() {
		 
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}

	public List<AuthorityItem> getAuthorityItemList() {
		return authorityItemList;
	}
	public void setAuthorityItemList(List<AuthorityItem> authorityItemList) {
		this.authorityItemList = authorityItemList;
	}
	public List<Employee> getEmployeeList() {
		return employeeList;
	}
	public void setEmployeeList(List<Employee> employeeList) {
		this.employeeList = employeeList;
	}
	public List<Department> getDepartmentList() {
		return departmentList;
	}
	public void setDepartmentList(List<Department> departmentList) {
		this.departmentList = departmentList;
	}
	
	public List<Visitor> getVisitorList() {
		return visitorList;
	}
	public void setVisitorList(List<Visitor> visitorList) {
		this.visitorList = visitorList;
	}
	
	
	
	
	public List<VisitorCompany> getVisitorCompanyList() {
		return visitorCompanyList;
	}
	public void setVisitorCompanyList(List<VisitorCompany> visitorCompanyList) {
		this.visitorCompanyList = visitorCompanyList;
	}
	
	
	public List<Quarters> getQuarterList() {
		return quarterList;
	}
	public void setQuarterList(List<Quarters> quarterList) {
		this.quarterList = quarterList;
	}

	public List<RoleGroup> getChildrenList() {
		return childrenList;
	}
	public void setChildrenList(List<RoleGroup> childrenList) {
		this.childrenList = childrenList;
	}
	public RoleGroup getParent() {
		return parent;
	}
	public void setParent(RoleGroup parent) {
		this.parent = parent;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
		
	public String getOwnerUserid() {
		return ownerUserid;
	}
	public void setOwnerUserid(String ownerUserid) {
		this.ownerUserid = ownerUserid;
	}
	public JSONObject getTreeJson()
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
		
		
		for(RoleGroup iter : this.getChildrenList())
		{
			 
			oChildAry.add(iter.getTreeJson( ));
			
		}
		
		oRoot.put("children", oChildAry);
		return oRoot;
	}
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		RoleGroup other = (RoleGroup) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	public boolean hasAuthority(Authority nAuthority) {
		// TODO Auto-generated method stub
		
		for(int i=0; i<getAuthorityList().size(); ++i)
		{
			if(getAuthorityList().get(i).getoAuthorityItem().getCode().equals(nAuthority.getoAuthorityItem().getCode()))
			{
				return true;
			}
		}
		return false;
	}
	
	public void getAllChildrenList(List<RoleGroup> list)  {
		list.add(this);
		for(RoleGroup iter : this.getChildrenList())
		{
			iter.getAllChildrenList(list);
		}
	}

	// 获取角色组人员集合
	public Set<Employee> getEmployeeSet() {
		Set<Employee> employeeSet = new HashSet<>();
		if (this.getEmployeeList() != null && !this.getEmployeeList().isEmpty()) {
			for (Employee employee : this.getEmployeeList()) {
				if (!employee.getDeleted() && employee.getnState().equals(EmployeeState.WORK)) {
					employeeSet.add(employee);
				}
			}
		}
		if (this.getDepartmentList() != null && !this.getDepartmentList().isEmpty()) {
			for (Department department : this.getDepartmentList()) {
				if (!department.getDeleted() && !department.getEmployeeList(true).isEmpty()) {
					employeeSet.addAll(department.getEmployeeList(true));
				}
			}
		}
		if (this.getQuarterList() != null && !this.getQuarterList().isEmpty()) {
			for (Quarters quarters : this.getQuarterList()) {
				if (!quarters.getIsDel() && !quarters.getEmployeeMapEx().isEmpty()) {
					for (Employee employee : quarters.getEmployeeMapEx()) {
						if (employee.getnState().equals(EmployeeState.WORK)) {
							employeeSet.add(employee);
						}
					}
				}
			}
		}
		if (this.getVisitorList() != null && !this.getVisitorList().isEmpty()) {
			for (Visitor visitor : this.getVisitorList()) {
				if (!visitor.getDeleted()) {
					employeeSet.add(visitor);
				}
			}
		}
		if (this.getVisitorCompanyList() != null && !this.getVisitorCompanyList().isEmpty()) {
			for (VisitorCompany visitorCompany : this.getVisitorCompanyList()) {
				if (!visitorCompany.getDeleted() && !visitorCompany.getEmployeeList(true).isEmpty()) {
					employeeSet.addAll(visitorCompany.getEmployeeList(true));
				}
			}
		}

		return employeeSet;
	}
}
