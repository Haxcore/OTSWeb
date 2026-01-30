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

//班级申请表
@Entity
@Table
public class ApplyAddTrainClass extends TableBasic {
	public static String tableName = "ApplyAddTrainClass";

	public TableBasic copyInner() {
		return new ApplyAddTrainClass();
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainClass", nullable = true)
	private TrainClass trainClass;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee", nullable = true)
	private Employee employee;
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();		
		
		JSONObject temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_employee.toString());
		
		
		temp.put("ctrlid", "ApplyAddTrainClass_ApplyTrainClassEmployee");
		temp.put("name", "auto_1518");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		
		JSONObject param = new JSONObject();
		
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		
		temp.put("param", param);
		
		ret.add(temp);
		
		
		
		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_trainClass.toString());


		temp.put("ctrlid", "ApplyAddTrainClass_ApplyTrainClass");
		temp.put("name",  "3000_78") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;



		ret.add(temp);
	 
			
			
			
			
		
		
		 temp = new JSONObject();
			
			temp.put("role", TableFieldRole.role_mulinput.toString());
			
			
			temp.put("ctrlid", "ApplyAddTrainClass_TextBox_Reason");
			temp.put("name", "4000_44") ;
			temp.put("systemrequired","false");
			temp.put("required", "auto_1433") ;
			
			 
			ret.add(temp);
		
				
			
		return ret.toString();
	}
	

	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {

		if (getTrainClass() != null && getEmployee() != null) {
			if (!getTrainClass().hasMember(getEmployee())) {

				TrainClassMember courseMember = new TrainClassMember();

				courseMember.setEmployee(getEmployee());
				getTrainClass().getCourseMemberAllList().add(courseMember);

				courseMember.setOwner(getTrainClass());

				dao.save(session, courseMember);
			}
		}
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyClassEmployeeid"), Employee.class));

		setTrainClass(dao.findById(session, CommonHelper.getParam(param, "ApplyClassid"), TrainClass.class));

		this.setRemark(CommonHelper.getParam(param, "remark")) ;
	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();

		ret.put("ApplyClassEmployee", getEmployee() == null ? "" : getEmployee().getName());
		ret.put("ApplyClassEmployeeid", getEmployee() == null ? "" : getEmployee().getId());
		ret.put("ApplyClass", getTrainClass() == null ? "" : getTrainClass().getName());
		ret.put("ApplyClassid", getTrainClass() == null ? "" : getTrainClass().getId());

		ret.put("remark", getRemark());

		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	@Override
	public JSONObject getTableFieldForNextEmployeeJsonData() {
		// TODO Auto-generated method stub

		JSONArray ary = new JSONArray();

		 

		JSONObject temp = new JSONObject();

		temp.put("id", "Mgr");
		temp.put("name", "auto_1656");

		ary.add(temp);
		
		JSONObject ret = new JSONObject();
		ret.put("data", ary);
		return ret;
	}
	
	@Override
	public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
		// TODO Auto-generated method stub

		List<String> oList = new ArrayList<String>();

		for(String iter : oFieldList)
		{
		 
			if(iter.equals("Mgr"))
			{
		
				
				Set<Employee> employeeSet = null;
				
		 
						employeeSet = 	getTrainClass().getAdminSet();
						
						oList.add( getTrainClass().getEmployee().getId());
						
		 
			 
				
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
	public Employee getEmployee() {
		return employee;
	}


	public void setEmployee(Employee employee) {
		this.employee = employee;
	}


	public TrainClass getTrainClass() {
		return trainClass;
	}


	public void setTrainClass(TrainClass trainClass) {
		this.trainClass = trainClass;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Class_application_Code;
	}
}
