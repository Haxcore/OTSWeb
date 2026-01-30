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
import com.supcon.organizeEntity.enumClass.ProQualityGrade_Enum;

/**
 * 职业资格
 * @author lijiaxin
 * @date 2023年7月20日
 *
 */
@Entity
@Table
public class ProfessionalQualification {

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;
	
	// 人员
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee")
	private Employee employee;
	
	// 名称
	@Column
	private String name;
	
	// 名称字典项
	@ManyToOne
	@JoinColumn(name = "nameDicItem")
	private DataDictionaryItem nameDicItem;
	
	// 类别
	@Column
	private String category;
	
	// 类别字典项
	@ManyToOne
	@JoinColumn(name = "categoryDicItem")
	private DataDictionaryClass categoryDicItem;
	
	// 证书名称
	@Column
	private String certificateName;
	
	// 级别
	@Column
	private ProQualityGrade_Enum grade;
	
	// 理论成绩
	@Column
	private String theoryScore;
	
	// 操作成绩
	@Column
	private String operationScore;
	
	// 最高等级
	@Column
	private Boolean highestLevel;
	
	// 填写说明
	@Column
	private String description;
	
	// 发证时间
	@Column
	private Date issuanceDate;
	
	// 评定成绩
	@Column
	private String evaluationScore;
	
	// 发证机关
	@Column
	private String issuanceUnit;
	
	// 证书编号
	@Column
	private String certificateNumber;
	
	// 有效期截止
	@Column
	private Date expirationDate;
	
	// 备注
	@Column
	private String remark;
	
	// 附件
	@ManyToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)    //删除时撤销所有的外键关联，fetch = FetchType.LAZY
	@JoinColumn(name = "professionalQualifyCef", nullable = true)
	private EmployeeCef professionalQualifyCef;
	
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

	public String getCertificateName() {
		return certificateName;
	}

	public void setCertificateName(String certificateName) {
		this.certificateName = certificateName;
	}

	public ProQualityGrade_Enum getGrade() {
		return grade;
	}

	public void setGrade(ProQualityGrade_Enum grade) {
		this.grade = grade;
	}

	public String getTheoryScore() {
		return theoryScore;
	}

	public void setTheoryScore(String theoryScore) {
		this.theoryScore = theoryScore;
	}

	public String getOperationScore() {
		return operationScore;
	}

	public void setOperationScore(String operationScore) {
		this.operationScore = operationScore;
	}

	public Boolean getHighestLevel() {
		return highestLevel == null ? false : highestLevel;
	}

	public void setHighestLevel(Boolean highestLevel) {
		this.highestLevel = highestLevel;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Date getIssuanceDate() {
		return issuanceDate;
	}

	public void setIssuanceDate(Date issuanceDate) {
		this.issuanceDate = issuanceDate;
	}

	public String getEvaluationScore() {
		return evaluationScore;
	}

	public void setEvaluationScore(String evaluationScore) {
		this.evaluationScore = evaluationScore;
	}

	public String getIssuanceUnit() {
		return issuanceUnit;
	}

	public void setIssuanceUnit(String issuanceUnit) {
		this.issuanceUnit = issuanceUnit;
	}

	public String getCertificateNumber() {
		return certificateNumber;
	}

	public void setCertificateNumber(String certificateNumber) {
		this.certificateNumber = certificateNumber;
	}

	public Date getExpirationDate() {
		return expirationDate;
	}

	public void setExpirationDate(Date expirationDate) {
		this.expirationDate = expirationDate;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public EmployeeCef getProfessionalQualifyCef() {
		return professionalQualifyCef;
	}

	public void setProfessionalQualifyCef(EmployeeCef professionalQualifyCef) {
		this.professionalQualifyCef = professionalQualifyCef;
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
