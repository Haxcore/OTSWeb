package com.supcon.organizeEntity;

 
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.LangHelper;
@Entity 
@Table(name="Organize")
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class Organize {
    
	public Organize() {
       
	    setCreateTime(System.currentTimeMillis());
	    setCalcDateConstraints(true);
    }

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
	
	public String getName() {
		return  LangHelper.getMessage(name);
	}

	public void setName(String name) {
		this.name = name;
	}
	@Column(name="name")
	protected String name;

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
	 
		Organize other = (Organize) obj;
		 return	 (id.equals(other.getId())); 
		 
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}	
	
	@Column
	private Long createTime;

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }
    /**
     * 换岗时间与培训成员（部门、职位类型）约束
     */
    @Column
    private Boolean calcDateConstraints;

    public Boolean getCalcDateConstraints() {
        return calcDateConstraints!=null?calcDateConstraints:false;
    }

    public void setCalcDateConstraints(Boolean calcDateConstraints) {
        this.calcDateConstraints = calcDateConstraints;
    }
	@Column
	private Boolean deleted;
	
	public Boolean getDeleted() {
		return deleted==null?false:deleted;
	}
	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}
}
