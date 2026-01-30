package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.List;
import java.util.Map;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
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
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;

@Entity
@Table
public class ApplyChangeImpPlanTable extends TableBasic {
	public static String tableName = "ApplyChangeImpPlanTable";

	public TableBasic copyInner() {
		return new ApplyChangeImpPlanTable();
	}

	public ApplyChangeImpPlanTable() {

	}

	@Lob
	private	String  storageJSON; //存储json数据
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;
	
	public String getStorageJSON() {
		return storageJSON;
	}

	public void setStorageJSON(String storageJSON) {
		this.storageJSON = storageJSON;
	}
	
	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();



		JSONObject temp = new JSONObject();

		temp.put("role", TableFieldRole.role_employee.toString());


		temp.put("ctrlid", "ApplyChangeImpPlan_ApplyEmployee");
		temp.put("name",  "auto_1518" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );

		JSONObject param = new JSONObject();

		param.put("curemployee", "true");
		param.put("multiselect", "false");

		temp.put("param", param);

		ret.add(temp);


		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_mulinput.toString());


		temp.put("ctrlid", "ApplyChangeImpPlan_TextBox_Reason");
		temp.put("name",  "4000_44" );
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433") ;


		ret.add(temp);



		temp = new JSONObject();

		temp.put("role", TableFieldRole.role_jqgrid.toString());


		temp.put("ctrlid", "ApplyChangeImpPlan_listtable");
		temp.put("name",  "auto_1666") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );


		ret.add(temp);


		return ret.toString();
	}
	
	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		
	}
	
	
	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) throws Exception {
					
			try {
				JSONObject object=  JSONArray.parseObject(storageJSON);
					
				if(storageJSON != null && !storageJSON.isEmpty()){

					if(object.get("items")  != null && !object.getString("items").isEmpty()){

						JSONArray ary = JSONArray.parseArray(object.getString("items"));

						for (int i = 0; i < ary.size(); ++i) {
							JSONObject item = ary.getJSONObject(i);							
							
							ImplementPlan implementPlan = dao.findById(session, item.getString("id"), ImplementPlan.class);//待修改的培训实施计划项目
							
							if(implementPlan.getEffectCourseSet().size() > 0 || implementPlan.getEffectTrainClassSet().size() > 0){//判断是否已实施
								throw new Exception( LangHelper.getMessage("z_0120")+":"+implementPlan.getName()+"("+ LangHelper.getMessage("auto_2353")+":"+implementPlan.getPlan().getCode()+","+  LangHelper.getMessage("z_0118")+":"+implementPlan.getPlan().getName()+")"+ LangHelper.getMessage("z_0190"));

							}

							if(item.get("delete") != null && !item.getString("delete").isEmpty() && item.getString("delete").equals("Yes") ){//判断培训项目是否关联培训拆解计划的项目	
								
								//解除培训计划关联的课程模板
								List<Course> tempCourseList =  dao.findByHQL(session,"from Course as E  where  E.isTemplate is not null and  E.isTemplate = 1 and E.trainPlan.id =\'"+implementPlan+"\'  " ,Course.class);
								
								if(tempCourseList != null){
									for(Course course : tempCourseList){
										course.setTrainPlan(null);
										implementPlan.getCourseSet().remove(course);
									}
								}
								
								//解除培训计划关联的申请中的班级
								List<TrainClass> tempClassList =  dao.findByHQL(session,"from TrainClass as E  where  E.isApply is not null and  E.isApply = 1 and E.trainPlan.id =\'"+implementPlan+"\'  " ,TrainClass.class);
								
								if(tempClassList != null){
									for(TrainClass course : tempClassList){
										course.setTrainPlan(null);
										implementPlan.getTrainClassSet().remove(course);
									}
								}
								
								//判断是否关联培训计划实施单
								List<ApplyTrainPlanActiveTable> list=dao.findByHQL(session, "from ApplyTrainPlanActiveTable as A where A.trainPlan.id=\'"+implementPlan.getId()+"\' ", ApplyTrainPlanActiveTable.class);
								
								if(list != null && list.size() > 0){
									throw new Exception( LangHelper.getMessage("z_0120")+":"+implementPlan.getName()+"("+ LangHelper.getMessage("auto_2353")+":"+implementPlan.getPlan().getCode()+","+  LangHelper.getMessage("z_0118")+":"+implementPlan.getPlan().getName()+")"+ LangHelper.getMessage("z_0194"));
								}
								
								implementPlan.getPlan().getImplmenPlanSet().remove(implementPlan);
 								dao.delete(session,implementPlan);
								continue;
							}
							
							
							
							implementPlan.setApplyImplementPlanTable(this);
							
							if(item.get("projectid") != null && !item.getString("projectid").isEmpty()){//计划
								TrainPlan project=dao.findById(session, item.getString("projectid"), TrainPlan.class);
								if(project != null){
									implementPlan.setProjectPlan(project);
								}	
							}
							
							if(item.get("planid") != null && !item.getString("planid").isEmpty()){//计划项目
								TrainPlan plan=dao.findById(session, item.getString("planid"), TrainPlan.class);
								if(plan != null){
									implementPlan.setPlan(plan);
									plan.getImplmenPlanSet().add(implementPlan);
								}	
							}
							
							implementPlan.setName(item.getString("item"));//子项目
							
							implementPlan.setImplementersSet(new HashSet<Employee>());
							if(item.get("implementerids") != null && !item.getString("implementerids").isEmpty()){//实施人
								String[] eids=item.getString("implementerids").split(";");
								for(String tid:eids){
									if(!tid.isEmpty()){
										Employee employee=dao.findById(session, tid, Employee.class);
										if(employee != null){
											implementPlan.getImplementersSet().add(employee);
										}	
									}
								}
							}
							
							implementPlan.setTraineesSet(new HashSet<Employee>());
							if(item.get("traineeids") != null && !item.getString("traineeids").isEmpty()){//受训人
								String[] eids=item.getString("traineeids").split(";");
								for(String tid:eids){
									if(!tid.isEmpty()){
										Employee employee=dao.findById(session, tid, Employee.class);
										if(employee != null){
											implementPlan.getTraineesSet().add(employee);
										}	
									}
								}
							}
							
							if(item.get("traineedepids") != null && !item.getString("traineedepids").isEmpty()){//受训部门
								String[] eids=item.getString("traineedepids").split(";");
								for(String tid:eids){
									if(!tid.isEmpty()){
										Department dep=dao.findById(session, tid, Department.class);
										if(dep != null){
											implementPlan.getTraineesDepSet().add(dep);
										}	
									}
								}
							}	
 
							implementPlan.setScheduleExpression(item.getString("schedule"));//调度表达式

							implementPlan.setRemark(item.getString("remark"));//备注

							dao.update(session, implementPlan);
						}
					}
				}	 
				
			} catch (Exception e) {
				e.printStackTrace();	
				throw e;
			}
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		
		if (CommonHelper.getParam(param, "ApplyEmployeeid") != null) {
			setApplyEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyEmployeeid"), Employee.class));
		}
		
		JSONObject requestParams=new JSONObject();
		requestParams.put("items", CommonHelper.getParam(param, "items"));
		setStorageJSON(requestParams.toJSONString());	
	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();
		if (getApplyEmployee() != null) {
			ret.put("ApplyEmployee", getApplyEmployee().getName());
			ret.put("ApplyEmployeeid", getApplyEmployee().getId());
		}
	 
		JSONObject object= JSONObject.parseObject(storageJSON);
		ret.put("items", object.get("items"));

		ret.put("remark", getRemark());
		
		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Change_of_training_implementation_plan_Code;
	}
	
}
