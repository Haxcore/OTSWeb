package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Employee;
@Entity
@Table
public class ApplyAddCourseTable extends TableBasic {
	public static String tableName ="ApplyAddCourseTable" ;
	public TableBasic copyInner() {
		return new ApplyAddCourseTable();
	}
	
	@ManyToOne(fetch= FetchType.LAZY)
	@JoinColumn(name = "course", nullable = true)
	private Course course;
	
	
	@ManyToOne(fetch= FetchType.LAZY)
	@JoinColumn(name = "employee", nullable = true)
	private Employee employee;
	
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();		

		JSONObject temp = new JSONObject();

		temp.put("role", TableFieldRole.role_employee.toString());


		temp.put("ctrlid", "ApplyAddCourse_ApplyCourseEmployee");
		temp.put("name",  "auto_1518") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;

		JSONObject param = new JSONObject();

		param.put("curemployee", "true");
		param.put("multiselect", "false");

		temp.put("param", param);

		ret.add(temp);




		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_applyCourse.toString());


		temp.put("ctrlid", "ApplyAddCourse_ApplyCourse");
		temp.put("name",  "4000_30") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;



		ret.add(temp);






		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_mulinput.toString());


		temp.put("ctrlid", "ApplyAddCourse_TextBox_Reason");
		temp.put("name",  "4000_44") ;
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433" );


		ret.add(temp);



		return ret.toString();
	}
	
	@Override
	public void doCompile(Session session,BaseDaoNoGenericsImp dao) {
	
		if(getCourse() != null && getEmployee() != null)
		{
				if(!getCourse().hasMember(getEmployee() )) 
				{
				
				CourseMember courseMember = new CourseMember(); 
				
				courseMember.setEmployee(   getEmployee() );
				getCourse().getCourseMemberAllList().add(courseMember);
				
				courseMember.setOwner(getCourse());
				
				
				JSONObject param = new JSONObject();
				param.put("id",  getCourse().getId());
			
			
			 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
			 
			 
			 
				dao.save(session,courseMember);
				
			}
		}
	}
	@Override
	public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
		// TODO Auto-generated method stub

		List<String> oList = new ArrayList<String>();

		for(String iter : oFieldList)
		{
			
			if(iter.equals("tearcher"))
			{
				 
				{
					List<Lecturer> list=  getCourse().getLecturerList();
					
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
				
				 
			 
				{
					if(getCourse().getOwnerTrainClass() == null) //是课程
					{
						employeeSet =  getCourse().getAdminSet();
						
						oList.add(  getCourse().getEmployee().getId());
						
						
						
					}
					 
				}
				
				 
				 
			}
		}
		
		
		 
		
		 
		return oList;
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
		
		JSONObject ret = new JSONObject();
		ret.put("data", ary);
		return ret;
	}
	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyCourseEmployeeid"), Employee.class ));
		
		setCourse(dao.findById(session, CommonHelper.getParam(param, "ApplyCourseid"), Course.class ));
		
		setRemark(CommonHelper.getParam(param, "remark"));
	}
	
	public JSONObject getTableDetail( IMediator mediator,BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		
		JSONObject ret = new JSONObject();
		
		
		  
		 ret.put("ApplyCourseEmployee",   getEmployee() == null?"":getEmployee().getName() );
		 ret.put("ApplyCourseEmployeeid",  getEmployee() == null?"":getEmployee().getId() );
		 ret.put("ApplyCourse",  getCourse() == null? "":getCourse().getName()  );
		 ret.put("ApplyCourseid",  getCourse() == null? "":getCourse().getId()   );
		 
		 
		 
         
         ret.put("remark",  getRemark()); 

         getTableCommParam(  mediator,dao, ret);
        
         
         
		
		return ret;
	}

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Course_application_Code;
	}
}
