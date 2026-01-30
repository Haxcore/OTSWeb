package com.supcon.trainWeb.Entity;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;


//@Entity 
//@Table
public class CourseTaskOTSExam extends CourseTaskBase {

	public CourseTaskOTSExam(){
		
		otsNodes=new HashSet<String>();
		setCourseTaskType(CourseTaskType_enum.otsexam);
	}
	@ElementCollection
	private Set<String> otsNodes;

	public Set<String> getOtsNodes() {
		return otsNodes;
	}

	public void setOtsNodes(Set<String> otsNodes) {
		this.otsNodes = otsNodes;
	}

	public String getType()
	{
		return CourseTaskType_enum.otsexam.toString();
	}
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
		
		temp.put("passRate", 0);
		temp.put("name", this.getTitle());
		JSONArray json=new JSONArray();
		json.addAll(getOtsNodes());
		temp.put("items",json);
	}
	@Override
	public CourseTaskOTSExam clone() throws CloneNotSupportedException {
		
		CourseTaskOTSExam c_courseTaskWord=(CourseTaskOTSExam)(super.clone());
		c_courseTaskWord.setOwner(null);
		
		Set<String> cloneSet=new HashSet<String>();
		cloneSet.addAll(getOtsNodes());
		c_courseTaskWord.setOtsNodes(cloneSet);

		return c_courseTaskWord;
	}
}
