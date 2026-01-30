package com.supcon.trainWeb.Entity;

import javax.persistence.Entity;
import javax.persistence.Table;

import com.supcon.commonResource.LangHelper;

@Entity 
@Table
public class CourseTaskBlock extends CourseTaskBase {

	@Override
	public String getTypeText()
	{
		return ""+LangHelper.getMessage("taskblock")+"";
	}
	public String getType()
	{
		return "taskblock";
	}
	
}
