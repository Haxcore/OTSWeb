package com.supcon.trainWeb.Entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;

@Entity 
@Table 
 
public class ResourceUserRight {
	@Id
	@Column(name="id")
	 
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	@Column(name="code")
	private String code;
	
	public void setVersion(int version) {
		this.version = version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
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
	 
		ResourceUserRight other = (ResourceUserRight) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	
	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public Department getDepart() {
		return depart;
	}

	public void setDepart(Department depart) {
		this.depart = depart;
	}
	public int getItemRight() {
		return itemRight;
	}

	public void setItemRight(int itemRight) {
		this.itemRight = itemRight;
	}
	 

 
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="employee_ID",nullable=true)
	private Employee employee;
	
	@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="depart_ID",nullable=true)
	private Department depart;
	
	 @Column
		private String remark; //0 全部 1查看 2 下载
		
	
	 @Column
	private int itemRight; //0 全部 1查看 2 下载
	

		@ManyToOne(fetch=FetchType.LAZY)//删除时撤销所有的外键关联
	    @JoinColumn(name="ResourceNode_ID",nullable=true)
		private ResourceNode owner;

		public String getName() {
			// TODO Auto-generated method stub
			
			if(this.getEmployee() != null)
			{
				return this.getEmployee().getName();
			}
			
			if(this.getDepart() != null)
			{
				return this.getDepart().getName();
			}
			
			return null;
		}
		public String getType() {
			// TODO Auto-generated method stub
			
			if(this.getEmployee() != null)
			{
				return ""+LangHelper.getMessage("2001_11")+"";
			}
			
			if(this.getDepart() != null)
			{
				return  ""+LangHelper.getMessage("2001_10")+"";
			}
			
			return null;
		}
		
		public String getRight() {
			// TODO Auto-generated method stub
			
			if(this.getItemRight() == 0)
			{
				return ""+LangHelper.getMessage("auto_1697")+"/"+LangHelper.getMessage("auto_1540")+"";
			}
			
			if(this.getItemRight() == 1)
			{
				return ""+LangHelper.getMessage("auto_1697")+"";
			}
			if(this.getItemRight() == 2)
			{
				return ""+LangHelper.getMessage("auto_1540")+"";
			}	
			return null;
		}

		public String getRemark() {
			return remark;
		}

		public void setRemark(String remark) {
			this.remark = remark;
		}

		public ResourceNode getOwner() {
			return owner;
		}

		public void setOwner(ResourceNode owner) {
			this.owner = owner;
		}
		public String getMemberId() {
			if(this.getEmployee() != null)
			{
				return this.getEmployee().getId();
			}
			else
			{
				return this.getDepart().getId();
			}
		}
		
}
