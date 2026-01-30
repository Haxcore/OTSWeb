package com.supcon.trainWeb.Dao;

import java.util.List;

import com.supcon.commonResource.Dao.BaseDao;
import com.supcon.trainWeb.Entity.Examination;

public interface ExaminationDao extends BaseDao<Examination>{

	public List<Examination> queryUserExaminations(String empId,String depId, String quartersID);

	List<Examination> queryUserExaminations(String empId, String depId, String quartersID, List<String> roles);

	public List<Examination> queryUserExaminations(String empId, String depId, String quartersID, int start, int rows);
	
	public List<Examination> queryExaminationByKey(String key);

	boolean dumplicate(String name);

	public Long queryUserExaminationsCount(String id, String depId, String quartersID);

}
