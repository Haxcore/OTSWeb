package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.supcon.trainWeb.Entity.enumClass.TrainMemberType_Enum;

@Entity
@Table
public class CreditGoodsMember extends MemberBasic {

    @ManyToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)    // 删除时撤销所有的外键关联
    @JoinColumn(name = "CreditGoods_ID", nullable = true)
    private CreditGoods owner;

    @Column
    private Timestamp addTime;
    
    @Column
	TrainMemberType_Enum memberType;
    
    public CreditGoods getOwner() {
        return owner;
    }

    public void setOwner(CreditGoods owner) {
        this.owner = owner;
    }

    
    
    public Timestamp getAddTime() {
		return addTime;
	}

	public void setAddTime(Timestamp addTime) {
		this.addTime = addTime;
	}
	

	public TrainMemberType_Enum getMemberType() {
		return memberType;
	}

	public void setMemberType(TrainMemberType_Enum memberType) {
		this.memberType = memberType;
	}

	@Override
    public MemberBasic getCopy() {
        CreditGoodsMember member = new CreditGoodsMember();
        member.copyBasic(this);

        return member;
    }

    @Override
    public void setTrainBasic(TrainBasic trainbasic) {
        super.setTrainBasic(trainbasic);
        setOwner((CreditGoods) trainbasic);
    }
}
