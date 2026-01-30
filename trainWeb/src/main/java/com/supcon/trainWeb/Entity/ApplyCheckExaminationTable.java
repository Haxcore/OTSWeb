package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;

import sun.reflect.generics.reflectiveObjects.NotImplementedException;

@Entity
@Table
public class ApplyCheckExaminationTable extends TableBasic {

	@ManyToOne(fetch= FetchType.LAZY)
	@JoinColumn(name = "examinationReport", nullable = true)
	private ExaminationReport examinationReport;

	
	public static String tableName ="ApplyCheckExaminationTable" ;
	public TableBasic copyInner() {
		return new ApplyCheckExaminationTable();
	}

	@Override
	public void doCompile(Session session,BaseDaoNoGenericsImp dao) {
		getExaminationReport().setMarkingState(true);
		 	
		if(getExaminationReport().getExamination() != null)
		{
			JSONObject param = new JSONObject();
			param.put("id", getExaminationReport().getExamination().getId());
			param.put("eId", getExaminationReport().getEmployee().getId());
		
			TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
			
			//判断是否合格或不需要合格
			if(getExaminationReport().isCompletion()) {
				Employee emp=getExaminationReport().getEmployee();
				if(getExaminationReport().getInductionSystemTrain()!=null) {
					InductionSystemTraining train=getExaminationReport().getInductionSystemTrain();
					if(train.getCredits().stream().filter(x->x.getEmployee().equals(emp)&&!x.getAbandoned()).count()!=0){
						return;
					}
					InductionCredit ic=train.creatInductionCredit(emp);
					ic.setAnswerId(getExaminationReport().getCourseExaminationAnswer().getCourseMemberAnswer().getId());
					dao.save(session, ic);
				}
				 //发送培训完成事件
				 JSONObject param1=new JSONObject();
				 param1.put("id", emp.getId());
				 param1.put("tid", getExaminationReport().getExamination().getId());
				 param1.put("type","complete");
				 TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO, param1); 
			}else if(!getExaminationReport().needExamPass()) {
				Employee emp=getExaminationReport().getEmployee();
				 //发送培训完成事件
				 JSONObject param1=new JSONObject();
				 param1.put("id", emp.getId());
				 param1.put("tid", getExaminationReport().getExamination().getId());
				 param1.put("type","complete");
				 TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.STUDYGROUP_EMPLOYEE_CONPLETEINFO, param1); 
			}
			
			
			dao.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					Examination.class.getSimpleName() +"_ExaminationReportList", getExaminationReport().getExamination().getId()  ) );
			dao.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					Examination.class.getSimpleName() +"_ExaminationReportList", getExaminationReport().getExamination().getId()+  getExaminationReport().getEmployee().getId()) );
		
			 
		}
		if(getExaminationReport().getCourse() != null)
		{
			JSONObject param = new JSONObject();
			param.put("id", getExaminationReport().getCourse().getId());
			param.put("eId", getExaminationReport().getEmployee().getId());
			param.put("answerid", getExaminationReport().getCourseExaminationAnswer().getCourseMemberAnswer().getId());
		
			TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
		 
		 	//培训通过添加培训体系事件
			if(getExaminationReport().getInductionSystemTrain()!=null || getExaminationReport().getCourse().getStudyGRTask() !=null)
			{
				//判断是否合格
				if(getExaminationReport().isCompletion()) {
					Employee emp=getExaminationReport().getEmployee();
					if(getExaminationReport().getInductionSystemTrain()!=null) {
						InductionSystemTraining train=getExaminationReport().getInductionSystemTrain();
						if(train.getCredits().stream().filter(x->x.getEmployee().equals(emp)&&!x.getAbandoned()).count()!=0){
							return;
						}
						InductionCredit ic=train.creatInductionCredit(emp);
						ic.setAnswerId(getExaminationReport().getCourseExaminationAnswer().getCourseMemberAnswer().getId());
						dao.save(session, ic);
					}
					 //发送培训完成事件
					 JSONObject param1=new JSONObject();
					 param1.put("id", emp.getId());
					 param1.put("tid", getExaminationReport().getCourse().getId());
					 param1.put("type","complete");
					 TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO, param1); 
				}else if( getExaminationReport().getCourse() !=null &&  getExaminationReport().getEmployee() != null &&
						getExaminationReport().getCourse().getProcess( getExaminationReport().getEmployee()) == 100 ) {//学习进度100%
					 //发送培训完成事件
					 JSONObject param1=new JSONObject();
					 param1.put("id", getExaminationReport().getEmployee().getId());
					 param1.put("tid", getExaminationReport().getCourse().getId());
					 param1.put("type","complete");
					 TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.STUDYGROUP_EMPLOYEE_CONPLETEINFO, param1); 
				 }
			}
			
		}
		
		dao.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationReport.class.getSimpleName()  , getExaminationReport().getId()  ) );
		
		
		
	}
	
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
		oRow.setValue("fromtype", this.getExaminationReport().getFromTypeText());
		oRow.setValue("from", this.getExaminationReport().getFromName());
	}

	 
	
	
	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		if(this.getExaminationReport() == null )
		{
		setExaminationReport(dao.findById(session, CommonHelper.getParam(param, "examinationReportid"),
				ExaminationReport.class));

		getExaminationReport().setApplyCheckExaminationTable(this);
		}
		else
		{
			String reportData = CommonHelper.getParam(param, "data");

			JSONArray jsonArray = JSONArray.parseArray(reportData);
			// 选择题直接判分，非选择题进行手动批阅
			for (Object object : jsonArray) {
				JSONObject json = (JSONObject) object;

				if (json.getString("questiontype").equals("questionGroup")) {
					continue;
				}

				Answer answer = dao.findById(session, json.getString("answerid"), Answer.class);

				answer.setScore(json.getDoubleValue("getscore"));
				answer.setComment(json.getString("comment"));

				examinationReport.setNowScore(examinationReport.getCurrentScore());

			}
		}

	}

	@Override
	public JSONObject getTableFieldForNextEmployeeJsonData() {
		// TODO Auto-generated method stub

		JSONArray ary = new JSONArray();

		JSONObject temp = new JSONObject();

		temp.put("id", "tearcher");
		temp.put("name", "auto_1655");

		ary.add(temp);

		temp = new JSONObject();

		temp.put("id", "Mgr");
		temp.put("name", "auto_1656");

		ary.add(temp);

		//添加表单字段--培训项目指定批阅人
		temp = new JSONObject();

		temp.put("id", "handler");
		temp.put("name", "子项目批阅人(若为空则自动返回指定人员窗口)");
		
		JSONObject ret = new JSONObject();
		ret.put("data", ary);
		return ret;
	}
	@Override
	public List<String> getEmployeeDirectDeal(Session session, BaseDaoNoGenericsImp dao, JSONObject jsonObject) {
		
		List<String> oList = new ArrayList<String>();
		
		TrainBasic train=this.getExaminationReport().getTrainBase();
		
		if(train!=null) {
			
			Set<Employee> handlers=train.getHandlers();
			for (Employee emp : handlers) {
				
				oList.add(emp.getId());
			}
		}
		if(oList.size()==0) {
			oList.add(train.getCreater().getId());
		}
		return oList;

	}
	@Override
	public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
		// TODO Auto-generated method stub

		List<String> oList = new ArrayList<String>();

		for(String iter : oFieldList)
		{
			
			if(iter.equals("tearcher"))
			{
				if(this.getExaminationReport().getCourse() != null)
				{
					List<Lecturer> list=  this.getExaminationReport().getCourse().getLecturerList();
					
					for(Lecturer Liter : list)
					{
						if(Liter.getInnerLecturer() != null)
						{
							 oList.add(Liter.getInnerLecturer().getId());
						}
					}
				}
				 
			}
			if(iter.equals("Mgr"))
			{
		
				
				Set<Employee> employeeSet = null;
				
				if(this.getExaminationReport().getExamination() != null) 
				{ 
					if(this.getExaminationReport().getExamination().getOwnerTrainClass() == null) //是考试 
					{
						employeeSet = this.getExaminationReport().getExamination().getAdminSet();
						oList.add( this.getExaminationReport().getExamination().getCreator().getId());
					}
					else if(this.getExaminationReport().getExamination().getOwnerTrainClass() != null) //是班级 
					{
						employeeSet = 	this.getExaminationReport().getExamination().getOwnerTrainClass().getAdminSet();
						
						oList.add( this.getExaminationReport().getExamination().getOwnerTrainClass().getEmployee().getId());
						
		 
					}
				}
				if(this.getExaminationReport().getCourse() != null)
				{
					if(this.getExaminationReport().getCourse().getOwnerTrainClass() == null) //是课程
					{
						employeeSet = this.getExaminationReport().getCourse().getAdminSet();
						
						oList.add( this.getExaminationReport().getCourse().getEmployee().getId());
						
						
						
					}
					else if(this.getExaminationReport().getCourse().getOwnerTrainClass() != null) //是班级 
					{
						employeeSet = 	this.getExaminationReport().getCourse().getOwnerTrainClass().getAdminSet();
						oList.add( this.getExaminationReport().getCourse().getOwnerTrainClass().getEmployee().getId());
						
						 
					}
				}
				
				if(employeeSet != null)
				{
					 for(Employee  Eiter : employeeSet)
					 {
						 oList.add(Eiter.getId());
					 }
				}
				 
			}
		}
		return oList;
	}
	public JSONObject getTableDetail( IMediator mediator,BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		
		JSONObject ret = new JSONObject();
		
		
		  
		 ret.put("examinationReportid",   this.getExaminationReport().getId() );
		 
		 
		 ret.put("ExamName",  	  this.getExaminationReport().getFromTypeText() +":"+ this.getExaminationReport().getFromName());
		 

 
         getTableCommParam(  mediator,dao, ret);
        
         //判断是否设置了匿名

    	 ExaminationPaper paper=getExaminationReport().getExaminationPaper();
    	 if(paper!=null) {
    		 //判断是否需要匿名判分
    		 if(paper.getHandleHiddenName()) {
    			 ret.put("creater", "***" );
    		 }
    	 }
		return ret;
	}
 
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();		
		
		JSONObject temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_singleinput.toString());
		
		
		temp.put("ctrlid", "ApplyCheckExaminationTable_ApplyTrainClassEmployee");
		temp.put("name", "auto_1657");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		
		JSONObject param = new JSONObject();
		
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		
		temp.put("param", param);
		
		ret.add(temp);
		
		 
		
				
			
		return ret.toString();
	}
	
	
	
	


	public ExaminationReport getExaminationReport() {
		return examinationReport;
	}

	public void setExaminationReport(ExaminationReport examinationReport) {
		this.examinationReport = examinationReport;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Examination_approval_application_Code;
	}
}
