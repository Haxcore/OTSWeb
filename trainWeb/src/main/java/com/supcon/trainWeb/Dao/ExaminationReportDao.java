package com.supcon.trainWeb.Dao;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson.JSONArray;
import com.supcon.commonResource.Dao.BaseDao;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.ExaminationReport;

public interface ExaminationReportDao extends BaseDao<ExaminationReport>{

	List<ExaminationReport> selectExaminationReport(String id);

	List<ExaminationReport> selectExaminationReportByMakeState(String id, boolean markState);

	List<ExaminationReport> selectExaminationReportByMakeState(String id, boolean markState, String parentType);

	List<ExaminationReport> getReportByMemberId(String id);
	
	List<ExaminationReport> getReportByEmployee_Examination(String emId,String exId);
	Map<String, List<ExaminationReport> >  getReportByEmployee_Examination(List<String> emId,String exId);
	
	List<ExaminationReport> getReportByDepartment_Examination(String emId,String exId);
	
	List<ExaminationReport> getReportByEmployee_Examination(String emId,String exId,int start,int maxCount);
	
	List<ExaminationReport> getReportByDepartment_Examination(String emId,String exId,int start,int maxCount);

	List<ExaminationReport> findReport_Paper(String paperId);

	List<ExaminationReport> getReportByQuarters_Examination(String id, String id2, int nStartIndex, int nRowsCount);

}
