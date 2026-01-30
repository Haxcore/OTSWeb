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
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;

//Saas应用类
@Entity 
@Table
public class SaasApplication {
	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;//ID
	
	
	@Column(name="code")
	private String code;
	
	//绑定的公司
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="company_id") 
    private CompanyOrg companyOrg;//公司
	
	@Column
	private Timestamp validTime;//失效日期
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}	
  
	public CompanyOrg getCompanyOrg() {
		return companyOrg;
	}

	public void setCompanyOrg(CompanyOrg companyOrg) {
		this.companyOrg = companyOrg;
	}

	public Timestamp getValidTime() {
		return validTime;
	}

	public void setValidTime(Timestamp validTime) {
		this.validTime = validTime;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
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
	 
		SaasApplication other = (SaasApplication) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	public boolean valid() {
		Timestamp current = CommonHelper.getNew();
 		return this.getValidTime() == null ? true : current.before(this.getValidTime()) ;
	}


}
