package com.supcon.organizeEntity;

import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.Date;

/**
 * 人才鉴定证书
 * @author lijiaxin
 * @date 2023年9月25日
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class TrainingCert {

    @Id
    @Column(name = "id")
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid")
    private String id;

    // 证书名称
    @Column
    private String name;

    // 编码
    @Column
    private String code;

    // 类别
    @Column
    private String type;

    // 类别字典项
    @ManyToOne
    @JoinColumn(name = "typeDicItem")
    private DataDictionaryItem typeDicItem;

    // 人才库类别
    @ManyToOne
    @JoinColumn
    private CommTree talentType;

    // 颁发机构
    @Column
    private String certOrg;

    // 有效期类型，0：不限，1：限定有效截止时间
    @Column
    private String effectType;

    // 有效期期限
    @Column
    private Date effectEndTime;

    // 说明
    @Column
    @Lob
    private String profile;

    // 创建人
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "createBy")
    private Employee createBy;

    // 创建时间
    @Column
    private Date createTime;

    // 更新人
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updateBy")
    private Employee updateBy;

    // 更新时间
    @Column
    private Date updateTime;

    // 删除标志位
    @Column(nullable = true)
    private Boolean isDelete;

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public DataDictionaryItem getTypeDicItem() {
        return typeDicItem;
    }

    public void setTypeDicItem(DataDictionaryItem typeDicItem) {
        this.typeDicItem = typeDicItem;
    }

    public CommTree getTalentType() {
        return talentType;
    }

    public void setTalentType(CommTree talentType) {
        this.talentType = talentType;
    }

    public String getCertOrg() {
        return certOrg;
    }

    public void setCertOrg(String certOrg) {
        this.certOrg = certOrg;
    }

    public String getEffectType() {
        return effectType;
    }

    public void setEffectType(String effectType) {
        this.effectType = effectType;
    }

    public Date getEffectEndTime() {
        return effectEndTime;
    }

    public void setEffectEndTime(Date effectEndTime) {
        this.effectEndTime = effectEndTime;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public Employee getCreateBy() {
        return createBy;
    }

    public void setCreateBy(Employee createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Employee getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(Employee updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Boolean getDelete() {
        return isDelete == null ? false : isDelete ;
    }

    public void setDelete(Boolean delete) {
        isDelete = delete;
    }

    public boolean valid() {
		
		if(this.getEffectType()!=null) {
			
			if(this.getEffectEndTime()!=null) {
				
				if(this.getEffectEndTime().after(new Date())) {
					return true;
				}
				
			}else {
				
				return true;
			}
		}
		if(this.getTalentType() != null) {//可能为旧数据的人才库
			return true;
		}
		return false;
	}
}
