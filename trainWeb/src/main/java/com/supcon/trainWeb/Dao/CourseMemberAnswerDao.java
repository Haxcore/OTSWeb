package com.supcon.trainWeb.Dao;

import java.util.List;

import org.springframework.stereotype.Component;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;

 
@Component
public class CourseMemberAnswerDao  extends BaseDaoImpl<CourseMemberAnswer>{

	public List<CourseMemberAnswer>  findAnswerByEmployee(String courseId, List<String> ids) {
		
		String strtemp = "";
		String stremployeeFilter="";

		for (String iter : ids) {
			if (strtemp.isEmpty()) {
				strtemp = "\'" + iter + "\'";
			} else {
				strtemp += ",\'" + iter + "\'";
			}
			stremployeeFilter = " and   employee.id in (" + strtemp + ")"  ;
		}

		String hql="from CourseMemberAnswer where course.id=\'"+courseId+"\' "+ stremployeeFilter +" order by createtime desc ";
		return findByHQL(hql);
	}
}
