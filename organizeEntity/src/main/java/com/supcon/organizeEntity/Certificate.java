package com.supcon.organizeEntity;

import java.util.Date;
import java.util.Set;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

/**资质证书类--大金定制信息化同步
 * @author liyiwei
 */
@Entity 
@Table
public class Certificate {
		
//	@ManyToOne
//	@JoinColumn(name="staffid") 
//	private Employee staffCode;
//	{
//	            "staffCode": "wy",						人员编码
//	            "certClassName": "人员资质",				资质分类名称
//	            "reviewDate": "2022-07-01",				复审日期
//	            "reviewRemindDate": "2022-07-01",			复审提醒日期
//	            "certName": "test",						资质名称
//	            "validDate": "2022-07-02",					有效日期
//	            "staffName": "王颖",						人员名称
//	            "certLvName": "test1",					资质等级名称
//	            "remindDate": "2022-07-02",				提醒日期
//	            "issueDate": "2022-06-29",					发证日期
//	            "certFileNo": "1111",						证书编号
//	            "docIds": [								附件id列表
//	                2507316572610992            
//				]
//}
	
	@Id
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	private String staffCode;
	@Column
	private String certName;
	@Column
	private String certClassName;
	@Column
	private Date reviewDate;
	@Column
	private Date reviewRemindDate;
	@Column
	private Date validDate;
	@Column
	private String certLvName;
	@Column
	private Date remindDate;
	@Column
	private Date issueDate;
	@Column(name = "certno")
	private String certFileNo;

	@ElementCollection
	private Set<String> docIds;
	
	@ElementCollection
	private Set<String> docPaths;

	public String getStaffCode() {
		return staffCode;
	}

	public void setStaffCode(String staffCode) {
		this.staffCode = staffCode;
	}

	public String getCertName() {
		return certName;
	}

	public void setCertName(String certName) {
		this.certName = certName;
	}

	public String getCertClassName() {
		return certClassName;
	}

	public void setCertClassName(String certClassName) {
		this.certClassName = certClassName;
	}

	public Date getReviewDate() {
		return reviewDate;
	}

	public void setReviewDate(Date reviewDate) {
		this.reviewDate = reviewDate;
	}

	public Date getReviewRemindDate() {
		return reviewRemindDate;
	}

	public void setReviewRemindDate(Date reviewRemindDate) {
		this.reviewRemindDate = reviewRemindDate;
	}

	public Date getValidDate() {
		return validDate;
	}

	public void setValidDate(Date validDate) {
		this.validDate = validDate;
	}

	public String getCertLvName() {
		return certLvName;
	}

	public void setCertLvName(String certLvName) {
		this.certLvName = certLvName;
	}

	public Date getRemindDate() {
		return remindDate;
	}

	public void setRemindDate(Date remindDate) {
		this.remindDate = remindDate;
	}

	public Date getIssueDate() {
		return issueDate;
	}

	public void setIssueDate(Date issueDate) {
		this.issueDate = issueDate;
	}

	public String getCertFileNo() {
		return certFileNo;
	}

	public void setCertFileNo(String certFileNo) {
		this.certFileNo = certFileNo;
	}

	public Set<String> getDocIds() {
		return docIds;
	}

	public void setDocIds(Set<String> docIds) {
		this.docIds = docIds;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Set<String> getDocPaths() {
		return docPaths;
	}

	public void setDocPaths(Set<String> docPaths) {
		this.docPaths = docPaths;
	}
}
