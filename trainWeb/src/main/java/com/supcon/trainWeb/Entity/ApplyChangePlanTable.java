package com.supcon.trainWeb.Entity;

import java.text.ParseException;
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
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;

@Entity
@Table
public class ApplyChangePlanTable extends TableBasic {
	public static String tableName = "ApplyChangePlanTable";

	public TableBasic copyInner() {
		return new ApplyChangePlanTable();
	}

	public ApplyChangePlanTable() {
	}

	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;

	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainPlanIndex", nullable = true)
	private TrainPlan projectPlan;//培训计划

	@Lob
	private	String  storageJSON; //存储json数据
	
	public String getStorageJSON() {
		return storageJSON;
	}

	public void setStorageJSON(String storageJSON) {
		this.storageJSON = storageJSON;
	}
	
	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();
		
		
		
		JSONObject temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_employee.toString());
		
		
		temp.put("ctrlid", "ApplyChangePlan_ApplyEmployee");
		temp.put("name",  "auto_1518" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		
		JSONObject param = new JSONObject();
		
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		
		temp.put("param", param);
		
		ret.add(temp);
					
		temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_applyProjectPlan.toString());
		
		temp.put("ctrlid", "ApplyChangePlan_ProjectName");
		temp.put("name",  "auto_2354") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;
		
		ret.add(temp);
			
		temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_listbutton.toString());
		
		temp.put("ctrlid", "ApplyChangePlan_NeedReview");
		temp.put("name",  "z_0103") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;
		
		ret.add(temp);
					
		
		
		 temp = new JSONObject();
			
			temp.put("role", TableFieldRole.role_mulinput.toString());
			
			
			temp.put("ctrlid", "ApplyChangePlan_TextBox_Reason");
			temp.put("name",  "4000_44" );
			temp.put("systemrequired","false");
			temp.put("required", "auto_1433") ;
			
			 
			ret.add(temp);
			
			

			temp = new JSONObject();

			temp.put("role", TableFieldRole.role_jqgrid.toString());


			temp.put("ctrlid", "ApplyChangePlan_listtable");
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
				TrainPlan pTrainPlan=null;				
								
				//培训计划名称
				if(object.get("projectid")  != null && !object.getString("projectid").isEmpty())
				{
					pTrainPlan=dao.findById(session, object.getString("projectid"), TrainPlan.class);
				}
				
				setProjectPlan(pTrainPlan);			
				
				if(storageJSON != null && !storageJSON.isEmpty()){


					if(object.get("items")  != null && !object.getString("items").isEmpty()){

						JSONArray ary = JSONArray.parseArray(object.getString("items"));

						for (int i = 0; i < ary.size(); ++i) {
							JSONObject item = ary.getJSONObject(i);

							boolean exist=false;

							//判断培训计划是否已实施，或关联培训拆解计划项目
							TrainPlan plan = dao.findById(session,item.getString("id"), TrainPlan.class);
							
							boolean needDel = item.get("delete") != null && !item.getString("delete").isEmpty() && item.getString("delete").equals("Yes") ;
							if(plan == null && needDel) {//新建的培训计划项目，还选择了删除该培训计划项目，则不添加新建的培训计划项目
								continue;
							}
							
							if(plan != null && plan.getParent() != null && plan.getParent().getId().equals(pTrainPlan.getId())){//培训项目存在且所属的计划为当前计划
								exist=true;

								if(plan.getEffectCourseSet().size() > 0 || plan.getAllTrainClassSet().size() > 0){//判断培训项目是否已实施
									throw new Exception(  LangHelper.getMessage("auto_2353")+":"+plan.getCode()+","+ LangHelper.getMessage("auto_2354")+":"+plan.getName()+","+ LangHelper.getMessage("z_0190")+"");	
								}
								
								if(needDel){//判断培训项目是否关联培训拆解计划的项目
									if( plan.getImplmenPlanSet().size() > 0){
										throw new Exception(  LangHelper.getMessage("auto_2353")+":"+plan.getCode()+","+ LangHelper.getMessage("auto_2354")+":"+plan.getName()+","+ LangHelper.getMessage("z_0191")+"");	
									}else{//删除培训项目
										
										 //解除培训计划关联的课程模板
										List<Course> tempCourseList =  dao.findByHQL(session,"from Course as E  where  E.isTemplate is not null and  E.isTemplate = 1 and E.trainPlan.id =\'"+plan.getId()+"\'  " ,Course.class);
										
										if(tempCourseList != null){
											for(Course course : tempCourseList){
												course.setTrainPlan(null);
												plan.getCourseSet().remove(course);
											}
										}	
										
										
										//解除培训计划关联的申请中的班级
										List<TrainClass> tempClassList =  dao.findByHQL(session,"from TrainClass as E  where  E.isApply is not null and  E.isApply = 1 and E.trainPlan.id =\'"+plan+"\'  " ,TrainClass.class);
										
										if(tempClassList != null){
											for(TrainClass course : tempClassList){
												course.setTrainPlan(null);
												plan.getTrainClassSet().remove(course);
											}
										}
								
										
										//判断是否关联培训计划实施实施单
										List<ApplyTrainPlanActiveTable> list=dao.findByHQL(session, "from ApplyTrainPlanActiveTable as A where A.trainPlan.id=\'"+plan.getId()+"\' ", ApplyTrainPlanActiveTable.class);
										
										if(list != null && list.size() > 0){
											throw new Exception(  LangHelper.getMessage("auto_2353")+":"+plan.getCode()+","+ LangHelper.getMessage("auto_2354")+":"+plan.getName()+","+ LangHelper.getMessage("z_0194")+"");	
										}
										
										pTrainPlan.getChildrenList().remove(plan);
										dao.delete(session,plan);
										continue;
									}
								}

							} 

							if(!exist){//培训项目在培训计划中不存在则当作新添加的培训项目	 
								plan = new TrainPlan();
							}

							plan.setTable(this);						

							if(item.get("code") != null && !item.getString("code").isEmpty()){//编码
								plan.setCode(item.getString("code"));
							}else{//自动生成编码
								plan.setCode(GlobleCodeMsg.getInstance().getMaxTrainPlanCount(dao,session));
							}

							plan.setName(item.getString("name"));//名称

							if(item.get("trainCategory") != null && !item.getString("trainCategory").isEmpty()){//计划类型
								plan.setProjectType(item.getString("trainCategory"));
							}

							if(item.get("trainGoalid") != null && !item.getString("trainGoalid").isEmpty()){//计划目标
								TrainGoal goal=dao.findById(session, item.getString("trainGoalid"), TrainGoal.class);
								plan.setTrainGoal(goal);
							}

							if(item.get("classificationid") != null && !item.getString("classificationid").isEmpty()){//计划分类
								CommTree classTree=dao.findById(session, item.getString("classificationid"), CommTree.class);
								plan.setClassification(classTree);
							}

							//培训对象 trainFlock
							plan.setTrainFlock(item.getString("trainFlock"));

							//效果评估 evaluation
							if(item.get("evaluation") != null && !item.getString("evaluation").isEmpty()){
								plan.setEvaluation(item.getIntValue("evaluation"));
							}
							//主办单位 organizer
							plan.setOrganizer(item.getString("organizer"));

							if(item.get("traintype") != null && !item.getString("traintype").isEmpty()){//培训方式
								plan.setTraintype(item.getString("traintype"));
							}

							plan.setLecturerSet(new HashSet<Lecturer>());
							if(item.get("trainTearcherid") != null && !item.getString("trainTearcherid").isEmpty()){//讲师
								String[] trainTeacherIds=item.getString("trainTearcherid").split("##");
								for(String tid:trainTeacherIds){
									if(!tid.isEmpty()){
										Lecturer lec=dao.findById(session, tid, Lecturer.class);
										if(lec != null){
											plan.getLecturerSet().add(lec);
										}	
									}
								}
							}

							//教案准备 lessonPre
							plan.setLessonPre(item.getString("lessonPre"));

							if(item.get("start") != null && !item.getString("start").isEmpty()){//开始时间
								try {
									plan.setStart(CommonHelper.PaserToTimestammp(item.getString("start"), "yyyy-MM"));
								} catch (ParseException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
							if(item.get("end") != null && !item.getString("end").isEmpty()){//结束时间
								try {
									plan.setEnd(CommonHelper.PaserToTimestammp(item.getString("end"), "yyyy-MM"));
								} catch (ParseException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}

							if(item.get("studentnumber") != null && !item.getString("studentnumber").isEmpty()){//培训人数
								plan.setNumber(item.getIntValue("studentnumber"));
							}

							//时数 hours
							if(item.get("hours") != null && !item.getString("hours").isEmpty()){
								plan.setHours(item.getDoubleValue("hours"));
							}
							//内外训 interOrExterTrain
							plan.setInterOrExterTrain(item.getString("interOrExterTrain"));	

							if(item.get("cost") != null && !item.getString("cost").isEmpty()){//培训费用
								plan.setCost(item.getDoubleValue("cost"));
							}

							plan.setAddress(item.getString("address"));//场地

							plan.setSupervisorSet(new HashSet<Employee>());
							if(item.get("supervisorid") != null && !item.getString("supervisorid").isEmpty()){//计划负责人
								String[] ids=item.getString("supervisorid").split(";");
								for(int j=0;j<ids.length;j++){
									String id=ids[j];
									if(!id.isEmpty()){
										Employee emp = dao.findById(session,id, Employee.class);
										if(emp != null){
											plan.getSupervisorSet().add(emp);
										}
									}
								}
							}

							if(item.get("parentCode") != null && !item.getString("parentCode").isEmpty()){//上级部门编码
								plan.setParentCode(item.getString("parentCode"));
							}

							if(item.get("newTrainGoal") != null && !item.getString("newTrainGoal").isEmpty()){//培训目标
								plan.setNewTrainGoal(item.getString("newTrainGoal"));
							}


							plan.setGoal(item.getString("goal"));//目标（该列已隐藏）
							plan.setRemark(item.getString("remark"));//备注				

							plan.setParent(projectPlan);

							dao.saveOrUpdate(session, plan);

							if(!exist){
								projectPlan.getChildrenList().add(plan);

							}							 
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
		requestParams.put("projectid", CommonHelper.getParam(param, "projectid"));
		requestParams.put("needReview", CommonHelper.getParam(param, "needReview"));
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
		
		TrainPlan project=dao.findById(object.getString("projectid"), TrainPlan.class);
		ret.put("projectName", project.getName());
		ret.put("projectid", object.getString("projectid"));
		ret.put("needReview", object.get("needReview"));

		ret.put("remark", getRemark());
		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}

	public TrainPlan getProjectPlan() {
		return projectPlan;
	}

	public void setProjectPlan(TrainPlan projectPlan) {
		this.projectPlan = projectPlan;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Change_of_training_plan_Code;
	}
	
	
}
