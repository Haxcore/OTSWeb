package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table
public class TechTalentPlanMember extends MemberBasic {

	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="TechTalentPlan_ID",nullable=true)
	private TechTalentPlan owner;
	
	public TechTalentPlan getOwner() {
		return owner;
	}

	public void setOwner(TechTalentPlan owner) {
		this.owner = owner;
	}

	@Override
	public MemberBasic getCopy() {
		TechTalentPlanMember mem = new TechTalentPlanMember();
		mem.copyBasic(this);

		return mem;
	}

	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setOwner((TechTalentPlan)trainbasic);
	}
}
