package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;


@Entity 
@Table
public class CompMember extends MemberBasic{
	   

	@ManyToOne( fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name = "CompProcess_ID", nullable = true)
	private CompProcess owner;
 
	
	public CompProcess getOwner() {
		return owner;
	}

	public void setOwner(CompProcess owner) {
		this.owner = owner;
	}

	@Override
	public MemberBasic getCopy() {
		CompMember mem = new CompMember();
		
		mem.copyBasic(this);

		return mem;
	}

	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setOwner((CompProcess)trainbasic);
	}

}
