package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/*
 * 学习项目申请单
 * */
@Entity
@Table
public class ApplyAddSGroupTable extends TableBasic {
	public static String tableName = "ApplyAddSGroupTable";
	public TableBasic copyInner() {
		return new ApplyAddSGroupTable();
	}
	
	@ManyToOne(fetch= FetchType.LAZY)
	@JoinColumn(name = "sgtable_id", nullable = true)
	private StudyGroup studyGroup;
	
	
	@ManyToOne(fetch= FetchType.LAZY)
	@JoinColumn(name = "employee", nullable = true)
	private Employee employee;
	
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret = new JSONArray();

		JSONObject temp = new JSONObject();
		temp.put("role", TableFieldRole.role_employee.toString());
		temp.put("ctrlid", "ApplyAddSG_ApplyEmployee");
		temp.put("name", "auto_1518");
		temp.put("systemrequired", "true");
		temp.put("required", "0000_required");

		JSONObject param = new JSONObject();
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		temp.put("param", param);
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applySGroup.toString());
		temp.put("ctrlid", "ApplyAddSG_ApplySGroup");
		temp.put("name", "z_0572");
		temp.put("systemrequired", "true");
		temp.put("required", "0000_required");
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "ApplyAddSG_TextBox_Reason");
		temp.put("name", "4000_44");
		temp.put("systemrequired", "false");
		temp.put("required", "auto_1433");
		ret.add(temp);

		return ret.toString();
	}
	
	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {

		if(getStudyGroup() != null && getEmployee() != null)
		{
			if(!getStudyGroup().hasMember(getEmployee() )) 
			{

				StudyGroupMember courseMember = new StudyGroupMember(); 
				courseMember.setEmployee( getEmployee() );
				getStudyGroup().getCourseMemberAllList().add(courseMember);
				courseMember.setOwner(getStudyGroup());

//				JSONObject param = new JSONObject();
//				param.put("id", getStudyGroup().getId());
//
//				TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
				
				JSONObject param = new JSONObject();
				param.put("id", getStudyGroup().getId());
				TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.STUDYGROUP_UPDATE_USERS, param);
				
				dao.save(session,courseMember);

			}
		}
	}
	
	@Override
	public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {

		List<String> oList = new ArrayList<String>();
		return oList;
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplySgroupEmployeeid"), Employee.class ));
		
		setStudyGroup(dao.findById(session, CommonHelper.getParam(param, "ApplySgroupid"), StudyGroup.class ));
		
		setRemark(CommonHelper.getParam(param, "remark"));
	}
	
	public JSONObject getTableDetail( IMediator mediator,BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		
		JSONObject ret = new JSONObject();
				  
		 ret.put("ApplySgroupEmployee",   getEmployee() == null?"":getEmployee().getName() );
		 ret.put("ApplySgroupEmployeeid",  getEmployee() == null?"":getEmployee().getId() );
		 ret.put("ApplySgroup",  getStudyGroup() == null? "":getStudyGroup().getName()  );
		 ret.put("ApplySgroupid",  getStudyGroup() == null? "":getStudyGroup().getId()   ); 
         ret.put("remark",  getRemark()); 

         getTableCommParam(  mediator,dao, ret);
		
		return ret;
	}
	

	public StudyGroup getStudyGroup() {
		return studyGroup;
	}

	public void setStudyGroup(StudyGroup studyGroup) {
		this.studyGroup = studyGroup;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.SG_application_Code;
	}
}
