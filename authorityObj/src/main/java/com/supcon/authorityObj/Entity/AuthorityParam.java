package com.supcon.authorityObj.Entity;

import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.mysql.cj.xdevapi.JsonString;


/**
 * @author liyiwei
 *  权限管理参数基类（strategy = InheritanceType.JOINED）生成多个表，用主键维护
 * Liyiwei--2019-7-29
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class AuthorityParam{
    //子类重写，添加属性例如 考试最大人数 int maxNumber；考试查询范围等
	public AuthorityParam() {
	}
	
	public void parseParmeAndGetEmployeeRange(int dataRange, JSONObject ob)
	{
		
	}
	public String getOriginalParam()
	{
		return "";
	}
    /**
     * assigned 手动指定ID，主键生成策略
     * Liyiwei-20190729
     */
    @Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy="uuid")
    
    private String id;
    
    /**
     * 	与权限一对一映射
     */
    @OneToOne 
    @JoinColumn(name="Authority_id") 
    private Authority oAuthority;  
    public Authority getoAuthority()
    { 
	    return oAuthority; 
    }
    public void setoAuthority(Authority oAuthority) {
	  
	    this.oAuthority =oAuthority; 
   }
	public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    /**
     * 	解析json对象为属性赋值
	 * @param paramObject--前端传入的JSON参数,
	 * @Overrite--子类必须重写
	 */
	//public abstract void parseJSONObject(JSONObject paramObject);
	public abstract void parseJSONObject(JSONObject paramObject);
	/**
	 * 返回JSONObject，组装属性为JSONObject传回前端，解析为界面赋值
	 * @return  JSONObkect
	 */
	public abstract JSONObject getJSONObject();
}






    /**
     * 子类只扩张方法，所有界面属性，赋值给paramData进行解析；
     * Liyiwei-2180729
     
    @Column(name="paramData")
    protected String paramData;
    
	public String getParamData() {
		return paramData;
	}
	public void setParamData(String paramData) {
		this.paramData = paramData;
	}**/
	
	
