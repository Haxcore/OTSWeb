package com.supcon.organizeEntity;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;

//学位信息类
@Entity 
@Table
public class Degree {
	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;//ID
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ApplyEmployee_ID") 
    private Employee applyEmployee;//申请人
	

	@Column
	private Timestamp adminssionTime;//入学日期
	
	@Column
	private Timestamp graduationTime;//毕业日期
	
	@Column
	private String graduationSchool;//毕业院校
	
	@Column
	private String professionalType;//专业类型
	
	@Column
	private String major;//专业
	
	@Column
	private String education;//学历
	
	@Column
	private Boolean_Enum isHigestEDU;//是否最高学历
	

	@Column
	private String educationCNumber;//学历证书号
	
	@Column
	private String degree;//学位
	
	@Column
	private Boolean_Enum isHighestACA;//是否最高学位
	
	@Column
	private String acaCNumber;//学位证书号
	
	@Column
	private String learningStyle;//学习方式
	
	
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="employeeEDUCef")
	private EmployeeCef employeeEDUCef;//学位证书附件
	
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employeeACACef") 
    private EmployeeCef employeeACACef;//学历证书附件
	
	@Column(name="code")
	private String code;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="educationDicItem") 
    private DataDictionaryItem educationDicItem;//学历类型字典项
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="degreeDicItem") 
    private DataDictionaryItem degreeDicItem;//学位类型字典项
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="professionalTypeDicItem") 
    private DataDictionaryItem professionalTypeDicItem;//专业类型字典项
	
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}

	public Timestamp getAdminssionTime() {
		return adminssionTime;
	}

	public void setAdminssionTime(Timestamp adminssionTime) {
		this.adminssionTime = adminssionTime;
	}

	public Timestamp getGraduationTime() {
		return graduationTime;
	}

	public void setGraduationTime(Timestamp graduationTime) {
		this.graduationTime = graduationTime;
	}

	public String getGraduationSchool() {
		return graduationSchool;
	}

	public void setGraduationSchool(String graduationSchool) {
		this.graduationSchool = graduationSchool;
	}

	public String getProfessionalType() {
		return professionalType;
	}

	public void setProfessionalType(String professionalType) {
		this.professionalType = professionalType;
	}

	public String getMajor() {
		return major;
	}

	public void setMajor(String major) {
		this.major = major;
	}

	public String getEducation() {
		return education;
	}

	public void setEducation(String education) {
		this.education = education;
	}


	public String getEducationCNumber() {
		return educationCNumber;
	}

	public void setEducationCNumber(String educationCNumber) {
		this.educationCNumber = educationCNumber;
	}

	public String getDegree() {
		return degree;
	}

	public void setDegree(String degree) {
		this.degree = degree;
	}

	public String getAcaCNumber() {
		return acaCNumber;
	}

	public void setAcaCNumber(String acaCNumber) {
		this.acaCNumber = acaCNumber;
	}

	public String getLearningStyle() {
		return learningStyle;
	}

	public void setLearningStyle(String learningStyle) {
		this.learningStyle = learningStyle;
	}

	public EmployeeCef getEmployeeEDUCef() {
		return employeeEDUCef;
	}

	public void setEmployeeEDUCef(EmployeeCef employeeEDUCef) {
		this.employeeEDUCef = employeeEDUCef;
	}

	public EmployeeCef getEmployeeACACef() {
		return employeeACACef;
	}

	public void setEmployeeACACef(EmployeeCef employeeACACef) {
		this.employeeACACef = employeeACACef;
	}

	
	public Boolean_Enum getIsHigestEDU() {
		return isHigestEDU;
	}

	public void setIsHigestEDU(Boolean_Enum isHigestEDU) {
		this.isHigestEDU = isHigestEDU;
	}

	public Boolean_Enum getIsHighestACA() {
		return isHighestACA;
	}

	public void setIsHighestACA(Boolean_Enum isHighestACA) {
		this.isHighestACA = isHighestACA;
	}
	
	public DataDictionaryItem getEducationDicItem() {
		return educationDicItem;
	}

	public void setEducationDicItem(DataDictionaryItem educationDicItem) {
		this.educationDicItem = educationDicItem;
	}

	public DataDictionaryItem getDegreeDicItem() {
		return degreeDicItem;
	}

	public void setDegreeDicItem(DataDictionaryItem degreeDicItem) {
		this.degreeDicItem = degreeDicItem;
	}

	public DataDictionaryItem getProfessionalTypeDicItem() {
		return professionalTypeDicItem;
	}

	public void setProfessionalTypeDicItem(DataDictionaryItem professionalTypeDicItem) {
		this.professionalTypeDicItem = professionalTypeDicItem;
	}

	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return this.getId().hashCode();
	}
  
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		Degree other = (Degree) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}
	
	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyADITable", nullable = true)
	private TableBasic table;
		
	
}
