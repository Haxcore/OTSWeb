package com.supcon.authorityObj.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
/**
 * @author liyiwei
 * 权限管理模块权限项基类（strategy = InheritanceType.SINGLE_TABLE） 单一表，用DTyle列获取类型信息
 * Liyiwei--2019-7-29
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class AuthorityItem {
	    @Version
		private int version; 

		public int getVersion() {
			return version;
		} 

		/*
		public static boolean hasBasicDataRange(String code)
		{
			if(code.equals("4000_49")||
					code.equals("2001_OTSmgr_35")||
				 
					
					code.equals("_Train_PRACTICE_MGR")||	
					code.equals("2000ApplyADIForm-v1")) //为兼容老版本，对旧权限控制做硬编码过滤
			{
				return true;
			}
			return false;
		}
		*/
		public void setVersion(int version) {
			this.version = version;
		}
		
		public JSONArray getDataRangeList()
		{
			JSONArray ret = new JSONArray();
			
			if(this.getCode().equals("_Train_PLANList")||
					this.getCode().equals("_Train_PLAN_REPORT_MGR")||
					this.getCode().equals("_Train_PLAN_WARN_REPORT_MGR"))
			{
				JSONObject item = new JSONObject();
				item.put("value", "0");
				item.put("name",  "x_0004");
				ret.add(item);
				
				item = new JSONObject();
				item.put("value", "1");
				item.put("name", "z_0649");
				ret.add(item);
				item = new JSONObject();
				item.put("value", "2");
				item.put("name", "z_0650");
				ret.add(item);
				
				item = new JSONObject();
				item.put("value", "-1");
				item.put("name", "z_0651");
				 
				ret.add(item);
				item = new JSONObject();
				item.put("value", "4");
				item.put("name", "z_0652");
				item.put("url", "/mainFrame/organizeWeb/userControl/degreeParamRange.jsp");
				ret.add(item);
				
				
				
				
			}
			else if( this.getHasBasicDataRange() != null && this.getHasBasicDataRange()  )
			{
			
				insertBasicDepRange(ret);
			}

			return ret;
		}
		public void insertBasicDepRange(JSONArray ary)
		{
			JSONObject ret = new JSONObject();
			ret.put("value", "0");
			ret.put("name", "x_0004");
			ary.add(ret);
			  ret = new JSONObject();
			ret.put("value", "1");
			ret.put("name", "z_0649");
			ary.add(ret);
			ret = new JSONObject();
			ret.put("value", "2");
			ret.put("name", "z_0650");
			ary.add(ret);
			
			ret = new JSONObject();
			ret.put("value", "3");
			ret.put("name", "z_0653");
			if(!this.getCode().equals("_Train_PRACTICE_MGR")) {
				ary.add(ret);
			}
			ret = new JSONObject();
			ret.put("value", "4");
			ret.put("name", "z_0652");
			ret.put("url", "/mainFrame/organizeWeb/userControl/degreeParamRange.jsp");
			ary.add(ret);
		}
    /**
     * 	主键code，主键生成策略：手动指定ID
     */
    @Id
	@Column(name="code")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy="assigned")
	private String code;
	
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return code.hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		AuthorityItem other = (AuthorityItem) obj;
		 return	 (code.equals(other.getCode()));
		 
	}
	
	
	@Column(name="itemDescription")
	private String des;//关键字冲突导致建表失败
	
	private Boolean autoRange;//是否需要进行权限范围配置
	
	@Column
	private Boolean hasBasicDataRange;
	
	@Column
	private String remark;
	@Column
	private String name;
	
	 @ManyToOne(fetch = FetchType.LAZY) //多对一   懒加载，json解析出错  ，浏览器报错net erro incomplete 
	 @JoinColumn(name="OwnerAuthorityGroup_id" )
	private AuthorityGroup owner;
	
	public String getDes() {
		return des;
	}

	public void setDes(String des) {
		this.des = des;
	}
	@Column
	private String paramurl;
	
	@Column
	private String pageName;//所属页面
	
	public String getPageName() {
		return pageName;
	}

	public void setPageName(String pageName) {
		this.pageName = pageName;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDesc() {
		return des;
	}

	public void setDesc(String desc) {
		this.des = desc;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public AuthorityGroup getOwner() {
		return owner;
	}

	public void setOwner(AuthorityGroup owner) {
		this.owner = owner;
	}

	public String getParamurl() {
		return paramurl;
	}

	public void setParamurl(String paramurl) {
		this.paramurl = paramurl;
	}
	public Boolean getAutoRange() {
		return autoRange;
	}

	public void setAutoRange(Boolean autoRange) {
		this.autoRange = autoRange;
	}

	/**
	 * @param json--前端传参
	 * @return 构造出权限实例在AuthorityMgrService进行业务操作
	 * Liyiwei--2019-7-29
	 */
	public Authority createAuthority(JSONObject json) 
	{

		Authority oAuthority= new Authority();
		oAuthority.setoAuthorityItem(this);
		if(this.getHasBasicDataRange() != null && this.getHasBasicDataRange())
		{
			BasicDataRangeAuthorityParam aParam=new BasicDataRangeAuthorityParam();
			if(json!=null)
			{
				aParam.parseJSONObject(json);
			}
			
			oAuthority.setoAuthorityParam(aParam);
			oAuthority.getoAuthorityParam().setoAuthority(oAuthority);
		}
		if(AuthorityParamCloneParam(json)!=null)
		{
			oAuthority.setoAuthorityParam(AuthorityParamCloneParam(json));
			oAuthority.getoAuthorityParam().setoAuthority(oAuthority);
		}
		return oAuthority;
	}
	public int hasParam() 
	{
		return 0;
	}
	/**
	 * @return 权限项实例
	 * 待子类重写
	 * Liyiwei--2019-7-29
	 */
	public AuthorityItem CloneItemObject()  //待子类重写
	{
		return this;
	}
	
    /**
     * @return 返回子类权限参数对象
     * 待子类重写
     * Liyiwei--2019-7-29
     */
	public AuthorityParam AuthorityParamCloneParam(JSONObject json) //待子类重写
	{
    	return null;
	}
	/*
	 * 注解 解释
	 * 
	 * @Entity 声明类为实体或表。
	 * 
	 * @Table 声明表名。
	 * 
	 * @Basic 指定非约束明确的各个字段。
	 * 
	 * @Embedded 指定类或它的值是一个可嵌入的类的实例的实体的属性。
	 * 
	 * @Id 指定的类的属性，用于识别（一个表中的主键）。
	 * 
	 * @GeneratedValue 指定如何标识属性可以被初始化，例如自动、手动、或从序列表中获得的值。
	 * 
	 * @Transient 指定的属性，它是不持久的，即：该值永远不会存储在数据库中。
	 * 
	 * @Column 指定持久属性栏属性。
	 * 
	 * @SequenceGenerator 指定在@GeneratedValue注解中指定的属性的值。它创建了一个序列。
	 * 
	 * @TableGenerator 指定在@GeneratedValue批注指定属性的值发生器。它创造了的值生成的表。
	 * 
	 * @AccessType
	 * 这种类型的注释用于设置访问类型。如果设置@AccessType（FIELD），则可以直接访问变量并且不需要getter和setter，但必须为public
	 * 。如果设置@AccessType（PROPERTY），通过getter和setter方法访问Entity的变量。
	 * 
	 * @JoinColumn 指定一个实体组织或实体的集合。这是用在多对一和一对多关联。
	 * 
	 * @UniqueConstraint 指定的字段和用于主要或辅助表的唯一约束。
	 * 
	 * @ColumnResult 参考使用select子句的SQL查询中的列名。
	 * 
	 * @ManyToMany 定义了连接表之间的多对多一对多的关系。
	 * 
	 * @ManyToOne 定义了连接表之间的多对一的关系。
	 * 
	 * @OneToMany 定义了连接表之间存在一个一对多的关系。
	 * 
	 * @OneToOne 定义了连接表之间有一个一对一的关系。
	 * 
	 * @NamedQueries 指定命名查询的列表。
	 * 
	 * @NamedQuery 指定使用静态名称的查询。
	 */

	public Boolean getHasBasicDataRange() {
		return hasBasicDataRange;
	}

	public void setHasBasicDataRange(Boolean hasBasicDataRange) {
		this.hasBasicDataRange = hasBasicDataRange;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
}
