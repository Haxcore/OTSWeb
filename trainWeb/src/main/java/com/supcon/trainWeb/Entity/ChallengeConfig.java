package com.supcon.trainWeb.Entity;

import com.supcon.commonResource.CommonHelper;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.sql.Timestamp;
import java.util.UUID;

/**
 * 题库闯关配置
 * @author lijiaxin
 * @date 2024年4月17日
 */
@Entity
@Table
public class ChallengeConfig {

    public ChallengeConfig() {
        super();
        setId(UUID.randomUUID().toString());
        setLimitTime(0d);
        setChallengeTime(0);//默认为0，挑战次数不限
        setCreateTime(CommonHelper.getNew());
    }

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	
    // 名称
    @Column
    private String name;
    
    // 限时时间(分钟)
    @Column(name="limitTimeEx")
    private Double limitTime;

    // 答对题目数
    @Column(name="correctNumberEx")
    private Integer  correctNumber;

    // 挑战次数
    @Column(name="challengeTimeEx")
    private Integer challengeTime;

    // 备注
    @Column
    private String remark;
    
    //所属父类
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ChallengeBankId")
	private ChallengeBank owner;

	//创建时间
    @Column
    private Timestamp createTime;//创建时间
    
    //是否删除
    @Column
    private Boolean isDeleted;
    
 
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

    public Double getLimitTime() {
        return limitTime;
    }

    public void setLimitTime(Double limitTime) {
        this.limitTime = limitTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

	public ChallengeBank getOwner() {
		return owner;
	}

	public void setOwner(ChallengeBank owner) {
		this.owner = owner;
	}

	public void setCorrectNumber(Integer correctNumber) {
		this.correctNumber = correctNumber;
	}

	public void setChallengeTime(Integer challengeTime) {
		this.challengeTime = challengeTime;
	}

	public Integer getCorrectNumber() {
		return correctNumber;
	}

	public Integer getChallengeTime() {
		return challengeTime;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public Boolean getIsDeleted() {
		return isDeleted != null ? isDeleted : false;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
	} 
	
	
	

}
