package com.supcon.authorityObj.Entity;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinColumns;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
 

 
/**
 * @author liyiwei
 *   权限类，维护权限项manyToOne，权限参数oneToOne，角色（RoleGroup）manyToOne
 * 2019-07-29
 */
@Entity 
@Table
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class Authority{
	
	public Authority() {
		// TODO Auto-generated constructor stub
	}
    @Id
    @Column(name = "id", nullable = false)
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy="uuid")
    private String id;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	  @ManyToOne(fetch=FetchType.LAZY)
	  @JoinColumn(name="AuthorityItem_ID") 
	  private AuthorityItem oAuthorityItem;
	 
	 public static String isaddmin="isadmin";
	 public static String userDpe="userDpe";
	 public static String userDpeAndChild="userDpeAndChild";
	 public static String onlyuser="onlyuser";
	 public static String customDep="customDep";
	 public static String company="company";
		
	public void parseParmeAndGetEmployeeRange(    JSONObject ob)
	{
		//老版本，dataRange为null 这里做兼容，返回全部
		if(this.dataRange == null)
		{
			ob.put("isadmin", "true");
			return ;
		}
		//end
		if(this.dataRange == 0) //全部
		{
			ob.put("isadmin", "true");
			return;
		}
		else  if(this.dataRange == 1) //本部门
		{
			ob.put("userDpe", "true");
		}
		else  if(this.dataRange == 2) //本部门及子部门
		{
			ob.put("userDpeAndChild", "true");
		}
		else  if(this.dataRange == 3) //仅本人
		{
			ob.put("onlyuser", "true");
		}
		else  if(this.dataRange == -1) //仅公司
		{
			ob.put(Authority.company, "true");
		}
		else  if(this.dataRange == 4) //自定义部门范围
		{
			
		
			JSONArray ary = (JSONArray) JSONArray.parse(oAuthorityParam.getOriginalParam());
			//[{"id":"402880067d890b2e017d89346af80075","name":"a:a"},{"id":"402880067d89bd1c017d89bd7bcf0000","name":"D4:c"}]
			if(!ob.containsKey(customDep))
			{
				ob.put(customDep, new JSONArray());
			}
			for(int i=0; i<ary.size(); ++i)
			{
				ob.getJSONArray(customDep).add(ary.getJSONObject(i).get("id")) ;
				
			}
					
		}else  if(this.dataRange > 4) //自定义部门范围
		{
			if(oAuthorityParam != null)
			{
				oAuthorityParam.parseParmeAndGetEmployeeRange( dataRange, ob);
			}
			
		}
		
	}
	
	public AuthorityItem getoAuthorityItem() {
		return oAuthorityItem;
	}
	public void setoAuthorityItem(AuthorityItem oAuthorityItem) {
		this.oAuthorityItem = oAuthorityItem;
	}
	@OneToOne(cascade = CascadeType.ALL,fetch=FetchType.LAZY)
    @JoinColumn(name="AuthorityParam_ID") 
    private AuthorityParam oAuthorityParam;
	
	public AuthorityParam getoAuthorityParam() {
		return oAuthorityParam;
	}
	public void setoAuthorityParam(AuthorityParam oAuthorityParam) {
		this.oAuthorityParam = oAuthorityParam;
	}
	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name="AuthorityRangeParam_ID")
	private  AuthorityParam authRangeParam;
	
	public AuthorityParam getAuthRangeParam() {
		return authRangeParam;
	}
	public void setAuthRangeParam(AuthorityParam authRangeParam) {
		this.authRangeParam = authRangeParam;
	}
	public Integer getDataRange() {
		return dataRange;
	}
	public void setDataRange(Integer dataRange) {
		this.dataRange = dataRange;
	}
 
	@Column
	private Integer dataRange; //当前选择的数据权限项
 
	
}
