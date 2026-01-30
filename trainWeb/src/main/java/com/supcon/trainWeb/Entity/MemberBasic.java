package com.supcon.trainWeb.Entity;

import com.supcon.organizeEntity.RoleGroup;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.Visitor;
import com.supcon.organizeEntity.VisitorCompany;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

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
import javax.persistence.Version;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class MemberBasic implements Cloneable{
	 
	
	@Column 
	private Timestamp createtime;

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	
	public boolean hasMember(Employee employee2) {
		// TODO Auto-generated method stub
		if (employee2 == null) {
			return false;
		}
		MemberBasic courseMember =this;
		if(courseMember.getEmployee()!=null && !courseMember.getEmployee().getDeleted()) {
			if(employee2.getId().equals(courseMember.getEmployee().getId())) {
				return true;
			}
		}else if(courseMember.getDepartment() != null && !courseMember.getDepartment().getDeleted()){
			Department department=courseMember.getDepartment();
			for (Employee employee : department.getEmployeeListEx()) {
				if(employee.getId().equals(employee2.getId())) {
					return true;
				}
			}
		}
		else if(courseMember.getQuarters() != null && !courseMember.getQuarters().getIsDel()){
			if(courseMember.getQuarters().getEmployeeMapEx().contains(employee2))
			{
				return true;
			}
		}else if(courseMember.getVisitor()!=null && !courseMember.getVisitor().getDeleted()) {
			if(employee2.getId().equals(courseMember.getVisitor().getId())) {
				return true;
			}
		}else if(courseMember.getCompany() != null && !courseMember.getCompany().getDeleted()){
			VisitorCompany department=courseMember.getCompany();
			for (Employee employee : department.getEmployeeListEx()) {
				if(employee.getId().equals(employee2.getId())) {
					return true;
				}
			}
		}
		 
		return false;
	}
	
	
	@Version
	private int version; 
	  
	@Id
	@Column(name="id") 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	 
	
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="employee",nullable=true)
	private Employee employee;

	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
	public MemberBasic()
	{
	 
		 
		
		createtime = new Timestamp(System.currentTimeMillis());
		 
	}
//	@Override
//	public CourseMember clone() throws CloneNotSupportedException {
		
	//	CourseMember courseMember=(CourseMember)super.clone();
		
	//	return courseMember;
//	}
 
	public MemberBasic getCopy() {
		
		return null;
	}

	public List<Employee> getEmployeeList() {
		// TODO Auto-generated method stub
		
		List<Employee> list = new ArrayList<Employee>();
		
		if(this.getEmployee()!=null && !this.getEmployee().getDeleted())
		{
			if(this.getEmployee().getnState().equals(EmployeeState.WORK)){
				list.add(this.getEmployee());
			}
		}
		else if(this.getDepartment() != null && !this.getDepartment().getDeleted())
		{
			for(Employee iter : this.getDepartment().getEmployeeList(true))
			{
				list.add(iter);
			}
		}
		else if (this.getQuarters() != null && !this.getQuarters().getIsDel())
		{
			for(Employee iter : this.getQuarters().getEmployeeMapEx())
			{
				if(iter.getnState().equals(EmployeeState.WORK)){
					list.add(iter);
				}
			}
		}
		else if(this.getVisitor()!=null && !this.getVisitor().getDeleted())
		{
			list.add(this.getVisitor());
		}
		else if(this.getCompany() != null && !this.getCompany().getDeleted())
		{
			for(Employee iter : this.getCompany().getEmployeeList(true))
			{
				list.add(iter);
			}
		}
		return list;
	}
	
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="quarters",nullable=true)
	private Quarters quarters;
	
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="department",nullable=true)
	private Department department;
	
	
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="visitor",nullable=true)
	private Visitor visitor;
	
	@ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="visitorCompany",nullable=true)
	private VisitorCompany company;

	@ManyToOne(fetch = FetchType.LAZY)//删除时撤销所有的外键关联
	@JoinColumn(name="roleGroup",nullable=true)
	private RoleGroup roleGroup;

	public RoleGroup getRoleGroup() {
		return roleGroup;
	}

	public void setRoleGroup(RoleGroup roleGroup) {
		this.roleGroup = roleGroup;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		MemberBasic other = (MemberBasic) obj;
		 return	 (getId().equals(other.getId())); 
	}
	public String getTypeText() {
		 
		if( employee != null)
		{
		return ""+LangHelper.getMessage("2001_11")+"";
		
		}
	
		if(this.getDepartment() != null)
		{
			return ""+LangHelper.getMessage("2001_10")+"";
		}
		
		if(this.getQuarters() != null)
		{
			return  ""+LangHelper.getMessage("auto_1694")+"";
		}
		
		if( this.getVisitor() != null)
		{
			return ""+LangHelper.getMessage("auto_1695")+"";
	
		}
	
		if(this.getCompany() != null)
		{
			return ""+LangHelper.getMessage("1000_2")+"";
		}
		
		return "";
	}
	/* @ManyToOne(fetch = FetchType.LAZY,cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="course_ID",nullable=true)
	private TrainBasic ownerTrainBasic;

	public TrainBasic getOwnerTrainBasic() {
		return ownerTrainBasic;
	}

	public void setOwnerTrainBasic(TrainBasic ownerTrainBasic) {
		this.ownerTrainBasic = ownerTrainBasic;
	}
	*/
	
 
	public String getName() {
		// TODO Auto-generated method stub
		if( employee != null)
		{
			return employee.getName();
		
		}
	
		if(this.getDepartment() != null)
		{
			return this.getDepartment().getName();
		}
		
		if(this.getQuarters() != null)
		{
			return this.getQuarters().getName();
		}
		
		if( this.getVisitor() != null)
		{
			return this.getVisitor().getName();
		
		}
	
		if(this.getCompany() != null)
		{
			return this.getCompany().getName();
		}
		return "";	
	}
	
	
	//返回成员在系统中的id
	public String getMemberIdInSystem() {

		if( employee != null)
		{
			return employee.getId();

		}

		if(this.getDepartment() != null)
		{
			return this.getDepartment().getId();
		}

		if(this.getQuarters() != null)
		{
			return this.getQuarters().getId();
		}

		if( this.getVisitor() != null)
		{
			return this.getVisitor().getId();

		}

		if(this.getCompany() != null)
		{
			return this.getCompany().getId();
		}
		return "";	
	}
	
	
	public String getId() {
		return id;
	}

	public void setDepartment(Department department) {
		this.department = department;
	}
	public Timestamp getCreatetime() {
		return createtime;
	}


	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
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

	 
	public Quarters getQuarters() {
		return quarters;
	}

	public void setQuarters(Quarters quarters) {
		this.quarters = quarters;
	}
	
	
	
	
	public Visitor getVisitor() {
		return visitor;
	}

	public void setVisitor(Visitor visitor) {
		this.visitor = visitor;
	}

	public VisitorCompany getCompany() {
		return company;
	}

	public void setCompany(VisitorCompany company) {
		this.company = company;
	}

	public void copyBasic(MemberBasic temp) {
		// TODO Auto-generated method stub
	
		this.setEmployee(temp.getEmployee());
		this.setDepartment(temp.getDepartment());
		this.setQuarters(temp.getQuarters());
		this.setVisitor(temp.getVisitor());
		this.setCompany(temp.getCompany());
	}

	public void setTrainBasic(TrainBasic trainbasic) {
		
		
	}


    /**换岗或部门变更时间与培训成员创建时间比较判断
     * @param em
     * @return
     */
    public boolean withinDate(Employee em) {
        //获取人员是否显示全部培训，如果部分显示则根据member成员的加入时间和对象的时间进行判断
        if(em.getCalcDateConstraints()) {
            
            return true;
        }
        if(this.getEmployee()!=null) {
            return true;
        }
        long gt=0;
        if(this.getQuarters()!=null) {
            
            gt=em.getGuardChangeTime();
        }else if(this.getDepartment()!=null) {
            
            gt=em.getDepartChangeTime();
        }
        return this.getCreatetime().after(new Timestamp(gt));
    }

    public  QuestionnaireMemAsetsObj getQuestionnaireMemberAnswerSetObj(BaseDaoNoGenericsImp dao,Session session) {

    	List<QuestionnaireMemAsetsObj> ePendingSet=null;
    	if(session == null){
    		ePendingSet=dao.findByHQL("from QuestionnaireMemAsetsObj as E where E.questionnaireMember.id='" +this.getId() +"'",QuestionnaireMemAsetsObj.class);
    	}else{
    		ePendingSet=dao.findByHQL(session,"from QuestionnaireMemAsetsObj as E where E.questionnaireMember.id='" +this.getId() +"'",QuestionnaireMemAsetsObj.class);
    	}
    	return ePendingSet !=null && ePendingSet.size() >0 ? ePendingSet.get(0) : new QuestionnaireMemAsetsObj();
    } 

    public void saveOrUpdateQuestionnaireMemberAnswerSet(QuestionnaireMemAsetsObj qMemberAnswer,BaseDaoNoGenericsImp dao,Session session) {
    	if(session == null){
    		dao.saveOrUpdate(qMemberAnswer);
    	}else{
    		dao.saveOrUpdate(session,qMemberAnswer);
    	}
    }

    public void addQuestionnaireMemberAnswerSet(QuestionnaireMemberAnswer oItem,BaseDaoNoGenericsImp dao,Session session) {
    	QuestionnaireMemAsetsObj ePendingSet=getQuestionnaireMemberAnswerSetObj(dao,session);
    	ePendingSet.setQuestionnaireMember(this);
    	ePendingSet.getQuestionnaireMemberAnswerSet().add(oItem);
    	saveOrUpdateQuestionnaireMemberAnswerSet(ePendingSet,dao,session);
    }

	public boolean isValidMember() {
		return (this.getDepartment() != null && !this.getDepartment().getDeleted()) ||
				(this.getQuarters() != null && !this.getQuarters().getIsDel()) ||
				(this.getVisitor() != null && !this.getVisitor().getDeleted()) ||
				(this.getCompany() != null && !this.getCompany().getDeleted()) ||
				(this.getEmployee() != null && !this.getEmployee().getDeleted())||
				(this.getRoleGroup() != null);
	}
}
