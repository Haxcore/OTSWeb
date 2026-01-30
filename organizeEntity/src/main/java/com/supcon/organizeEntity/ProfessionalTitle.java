package com.supcon.organizeEntity;

import java.util.Date;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.organizeEntity.enumClass.ProTitleGrade_Enum;
import com.supcon.organizeEntity.enumClass.ProTitleReviewMethod_Enum;

/**
 * 职称信息
 * @author lijiaxin
 * @date 2023年7月19日
 *
 */
@Entity
@Table
public class ProfessionalTitle {

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;
	
	// 人员
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee")
	private Employee employee;
	
	// 职称名称
	@Column
	private String name;
	
	// 职称名称字典项
	@ManyToOne
	@JoinColumn(name = "nameDicItem")
	private DataDictionaryItem nameDicItem;
	
	// 职称级别
	@Column
	private ProTitleGrade_Enum grade;
	
	// 职称类别
	@Column
	private String category;
	
	// 职称类别字典项
	@ManyToOne
	@JoinColumn(name = "categoryDicItem")
	private DataDictionaryClass categoryDicItem;
	
	// 专业
	@Column
	private String major;
	
	// 是否本人最高等级
	@Column
	private Boolean highestLevel;
	
	// 评审方式
	@Column
	private ProTitleReviewMethod_Enum reviewMethod;
	
	// 发证时间
	@Column
	private Date issuanceDate;
	
	// 发证单位
	@Column
	private String issuanceUnit;
	
	// 生效年月
	@Column
	private Date effectiveDate;
	
	// 评定日期
	@Column
	private Date evaluationDate;
	
	// 评定单位
	@Column
	private String evaluationUnit;
	
	// 填写说明
	@Column
	private String description;
	
	// 证书编号
	@Column
	private String certificateNumber;
	
	// 备注
	@Column
	private String remark;
	
	// 附件
	@ManyToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)    //删除时撤销所有的外键关联，fetch = FetchType.LAZY
	@JoinColumn(name = "professionalCef", nullable = true)
	private EmployeeCef professionalCef;
	
	// 创建时间
	@Column
	private Date createTime;
	
	// 更新时间
	@Column
	private Date updateTime;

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public DataDictionaryItem getNameDicItem() {
		return nameDicItem;
	}

	public void setNameDicItem(DataDictionaryItem nameDicItem) {
		this.nameDicItem = nameDicItem;
	}

	public ProTitleGrade_Enum getGrade() {
		return grade;
	}

	public void setGrade(ProTitleGrade_Enum grade) {
		this.grade = grade;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public DataDictionaryClass getCategoryDicItem() {
		return categoryDicItem;
	}

	public void setCategoryDicItem(DataDictionaryClass categoryDicItem) {
		this.categoryDicItem = categoryDicItem;
	}

	public String getMajor() {
		return major;
	}

	public void setMajor(String major) {
		this.major = major;
	}

	public Boolean getHighestLevel() {
		return highestLevel;
	}

	public void setHighestLevel(Boolean highestLevel) {
		this.highestLevel = highestLevel;
	}

	public ProTitleReviewMethod_Enum getReviewMethod() {
		return reviewMethod;
	}

	public void setReviewMethod(ProTitleReviewMethod_Enum reviewMethod) {
		this.reviewMethod = reviewMethod;
	}

	public Date getIssuanceDate() {
		return issuanceDate;
	}

	public void setIssuanceDate(Date issuanceDate) {
		this.issuanceDate = issuanceDate;
	}

	public String getIssuanceUnit() {
		return issuanceUnit;
	}

	public void setIssuanceUnit(String issuanceUnit) {
		this.issuanceUnit = issuanceUnit;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Date getEvaluationDate() {
		return evaluationDate;
	}

	public void setEvaluationDate(Date evaluationDate) {
		this.evaluationDate = evaluationDate;
	}

	public String getEvaluationUnit() {
		return evaluationUnit;
	}

	public void setEvaluationUnit(String evaluationUnit) {
		this.evaluationUnit = evaluationUnit;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getCertificateNumber() {
		return certificateNumber;
	}

	public void setCertificateNumber(String certificateNumber) {
		this.certificateNumber = certificateNumber;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public EmployeeCef getProfessionalCef() {
		return professionalCef;
	}

	public void setProfessionalCef(EmployeeCef professionalCef) {
		this.professionalCef = professionalCef;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}
	
}
