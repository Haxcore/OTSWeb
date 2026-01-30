package com.supcon.trainWeb.Dao.Imp;

import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Entity.ExaminationReport;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Repository(value= "examinationReportHibernateDao")
public class ExaminationReportDaoImp extends BaseDaoImpl<ExaminationReport> implements ExaminationReportDao{

	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public List<ExaminationReport> selectExaminationReport(String id) {
		// TODO Auto-generated method stub
		String hql="from ExaminationReport where examination.id=\'"+id+"\'";
		
		List<ExaminationReport> reports=this.findByHQL(hql);
		
		return reports;
	}
	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public List<ExaminationReport> selectExaminationReportByMakeState(String id,boolean markState) {
		// TODO Auto-generated method stub
		String hql="from ExaminationReport where markingState="+markState+" and examination.id=\'"+id+"\'";
		
		List<ExaminationReport> reports=this.findByHQL(hql);
		
		return reports;
	}
	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public List<ExaminationReport> selectExaminationReportByMakeState(String id,boolean markState,String parentType) {
		// TODO Auto-generated method stub
		String filterString="";
		
		if(parentType.equals("forExam")) {
			
			filterString=" and examination.id=\'"+id+"\'";
			
		}else if (parentType.equals("forCourse")) {
			
			filterString=" and course.id=\'"+id+"\'";
		}
		else if (parentType.equals("forTrainClass")) {
			
			filterString=" and examination.ownerTrainClass.id=\'"+id+"\'";
		}
		String hql="from ExaminationReport where markingState="+markState+filterString;
		
		List<ExaminationReport> reports=this.findByHQL(hql);
		
		return reports;
	}
	public List<ExaminationReport> getReportByMemberId(String id) {
		// TODO Auto-generated method stub
		String hql="from ExaminationReport where employee.id=\'"+id+"\'";
		
		List<ExaminationReport> reports=this.findByHQL(hql);
		
		return reports;
	}
	@Override
	public List<ExaminationReport> getReportByEmployee_Examination(String emId, String exId) {
		
		String hql="from ExaminationReport where employee.id=\'"+emId+"\'"+"and examination.id=\'"+exId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql);
		return reports;
	}
	
	@Override
	public Map<String, List<ExaminationReport> > getReportByEmployee_Examination(List<String> emId,String exId) 
	{
		
		String strTemp = "";
		
		for(String iter : emId)
		{
			if(strTemp.isEmpty())
			{
				strTemp =   "\'"+iter +"\'";
			}
			else
			{
				strTemp +=   ",\'"+iter +"\'";
			}
		}
		Map<String, List<ExaminationReport> >  tempMap = new HashMap<String, List<ExaminationReport> >();
		
		if(!strTemp.isEmpty())
		{
			String hql="from ExaminationReport where employee.id in ("+strTemp+")"+"and examination.id=\'"+exId+"\' and (validate is null or validate=1)";
			List<ExaminationReport> reports=this.findByHQL(hql);	
			
			
			for(ExaminationReport iter : reports)
			{
				if(!tempMap.containsKey(iter.getEmployee().getId()))
				{
					tempMap.put(iter.getEmployee().getId(), new ArrayList<ExaminationReport>());
				}
				
				tempMap.get(iter.getEmployee().getId()).add(iter);
			}
		}
		
		return tempMap;
		 
	}
	@Override
	public List<ExaminationReport> getReportByDepartment_Examination(String depId, String exId) {
		
		String hql="from ExaminationReport where employee.department.id=\'"+depId+"\'"+"and examination.id=\'"+exId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql);
		return reports;
	}
	@Override
	public List<ExaminationReport> getReportByEmployee_Examination(String emId, String exId, int start, int maxCount) {
		String hql="from ExaminationReport where employee.id=\'"+emId+"\'"+"and examination.id=\'"+exId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql);
		return reports;
	}
	@Override
	public List<ExaminationReport> getReportByDepartment_Examination(String depId, String exId, int start,
			int maxCount) {
		String hql="from ExaminationReport where employee.department.id=\'"+depId+"\'"+"and examination.id=\'"+exId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql,start,maxCount);
		return reports;
	}
	@Override
	public List<ExaminationReport> findReport_Paper(String paperId) {

		String hql="from ExaminationReport where examinationPaper.id=\'"+paperId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql);
		return reports;
	}
	@Override
	public List<ExaminationReport> getReportByQuarters_Examination(String depId, String exId, int start,
			int maxCount) {
		// TODO Auto-generated method stub
		 
		String hql="from ExaminationReport where employee.quarters.id=\'"+depId+"\'"+"and examination.id=\'"+exId+"\'";
		List<ExaminationReport> reports=this.findByHQL(hql,start,maxCount);
		return reports;
	}
}
