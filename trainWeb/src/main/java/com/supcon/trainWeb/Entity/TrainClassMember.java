package com.supcon.trainWeb.Entity;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


@Entity 
@Table
public class TrainClassMember extends MemberBasic  {
	 
	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="TrainClass_ID",nullable=true)
	private TrainClass owner;
 
 
	public TrainClass getOwner() {
		return owner;
	}


	public void setOwner(TrainClass owner) {
		this.owner = owner;
	}

   
	@Override
	public MemberBasic getCopy() {
		TrainClassMember mem = new TrainClassMember();
		mem.copyBasic(this);

		return mem;
	}

	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setOwner((TrainClass)trainbasic);
	}
	
	
}
