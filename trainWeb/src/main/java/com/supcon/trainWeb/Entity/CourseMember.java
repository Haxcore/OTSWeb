package com.supcon.trainWeb.Entity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;

@Entity 
@Table
public class CourseMember extends MemberBasic{
	   

	@ManyToOne( fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="Course_ID",nullable=true)
	private Course owner;
 
 
	public Course getOwner() {
		return owner;
	}


	public void setOwner(Course owner) {
		this.owner = owner;
	}  
	
	@Override
	public MemberBasic getCopy() {
		CourseMember mem = new CourseMember();
		
		mem.copyBasic(this);

		return mem;
	}

	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setOwner((Course)trainbasic);
	}

}
