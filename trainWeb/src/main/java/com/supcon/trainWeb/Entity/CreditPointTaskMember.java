package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


/*
 * 积分规则学员类
 * */
@Entity 
@Table
public class CreditPointTaskMember extends MemberBasic{
	   

	@ManyToOne(cascade = CascadeType.DETACH, fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name = "Credit_ID", nullable = true)
	private CreditPointTask owner;

	public CreditPointTask getOwner() {
		return owner;
	}

	public void setOwner(CreditPointTask owner) {
		this.owner = owner;
	}

	@Override
	public CreditPointTaskMember getCopy() {
		CreditPointTaskMember member = new CreditPointTaskMember();
		member.copyBasic(this);

		return member;
	}

//	@Override
//	public void setTrainBasic(TrainBasic trainbasic) {
//
//		super.setTrainBasic(trainbasic);
//		setOwner((CreditPoint)trainbasic);
//	}

}
