package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Employee;


/**个人需求、建议上报类
 * @author liyiwei
 *
 */
@Entity 
@Table
public class PersonalSuggestion {
	
	//自增主键id
	@Id
	@Column
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@Lob
	private String applyContent;
	/**
	 * 建议类型--绑定需求类型
	 */
	@ManyToOne
	@JoinColumn(name="typeid")
	private CommTree type;
	
	@ManyToOne
	@JoinColumn(name="empid")
	private Employee emoloyee;
	
	@Column
	private String imgPath;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyTrainRequestTable", nullable = true)
	private TableBasic table;
	/**
	 * 是否匿名
	 */
	@Column
	private Boolean hidenName;
	
	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}

	public CommTree getType() {
		return type;
	}

	public void setType(CommTree type) {
		this.type = type;
	}

	
	public Employee getEmoloyee() {
		return emoloyee;
	}

	public void setEmoloyee(Employee emoloyee) {
		this.emoloyee = emoloyee;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Boolean getHidenName() {
		return hidenName;
	}

	public void setHidenName(Boolean hidenName) {
		this.hidenName = hidenName;
	}

	public String getImgPath() {
		return imgPath;
	}

	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}

	public String getApplyContent() {
		return applyContent;
	}

	public void setApplyContent(String applyContent) {
		this.applyContent = applyContent;
	}
	
	
}
