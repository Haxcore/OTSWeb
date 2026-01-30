package com.supcon.authorityObj.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.id.GUIDGenerator;

 


/**
 * @author liyiwei
 * 2019-07-29
 * 权限管理权限组，与权限项AuthorityItem一对多关系
 */
@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class AuthorityGroup {
	
	 @Version
		private int version; 

		public int getVersion() {
			return version;
		} 

		public void setVersion(int version) {
			this.version = version;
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
	 
		AuthorityGroup other = (AuthorityGroup) obj;
		 return	 (id.equals(other.getId()));
		 
	}

	
	
	public  AuthorityGroup()
	{
		// childAuthorityList=new ArrayList<>();
		setChildAuthorityItemList(new ArrayList<AuthorityItem>());
	}
	
	/**
	 * 双向关联需要设置mappedBy被映射属性,；懒加载报错failed to lazily initialize a collection of role:当需要多方时session关闭，Eager浪费内存
	 */
 
	 
	
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name="AuthorityGroup_id")
	@OrderColumn(name="AuthorityGroupIndex") 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private List<AuthorityItem> childAuthorityItemList;//一对多关联关系映射，不生成中间爱你表，在多方生成一个外键字段，通过外键字段级联操作
	
	private String des;
	
	
    /**
     * 主键生成策略为数据库UUid自增长，采用手动指定时引发 乐观锁错误
     */
    @Id
	@Column(name="id",nullable = false)
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy="assigned")//采用assign作为主键生成策略，导致乐观锁错误
    private String id;
	
	private String name;

	/**
	 * 表版本控制，乐观锁vesion实现
	 */
	/*
	 * @Version private int version; public int getVersion() { return version; }
	 * public void setVersion(int version) { this.version = version; }
	 */
	public List<AuthorityItem> getChildAuthorityItemList() {
		return childAuthorityItemList;
	}

	public void setChildAuthorityItemList(List<AuthorityItem> childAuthorityItemList) {
		this.childAuthorityItemList = childAuthorityItemList;
	}



	public String getDes() {
		return des;
	}

	public void setDes(String des) {
		this.des = des;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	



}
