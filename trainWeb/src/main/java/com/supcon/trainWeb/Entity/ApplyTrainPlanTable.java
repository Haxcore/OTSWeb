package com.supcon.trainWeb.Entity;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;

@Entity
@Table
public class ApplyTrainPlanTable extends TableBasic {
	public static String tableName = "ApplyTrainPlanTable";

	public TableBasic copyInner() {
		return new ApplyTrainPlanTable();
	}

	public ApplyTrainPlanTable() {
//		setTrainPlanList(new ArrayList<TrainPlan>());
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainGoal", nullable = true)
	private TrainGoal trainGoal;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;

	@OneToMany(fetch = FetchType.LAZY, targetEntity = TrainPlan.class)
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ApplyTrainPlanTable")
	@OrderColumn(name = "ApplyTrainPlanTableIndex")
	private List<TrainPlan> trainPlanList;
	
	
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
		
		
		temp.put("ctrlid", "ApplyTrainPlan_ApplyEmployee");
		temp.put("name",  "auto_1518" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );
		
		JSONObject param = new JSONObject();
		
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		
		temp.put("param", param);
		
		ret.add(temp);
		
		
		
		
		 /*temp = new JSONObject();
			
			temp.put("role", TableFieldRole.role_trainGoal.toString());
			
			
			temp.put("ctrlid", "ApplyTrainPlan_trainGoal");
			temp.put("name",  "3000_135") ;
			temp.put("systemrequired","true");
			temp.put("required", "0000_required") ;
			
			 
			
			ret.add(temp);*/
			
		temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_singleinput.toString());
		
		temp.put("ctrlid", "ApplyTrainPlan_ProjectName");
		temp.put("name",  "auto_2354") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;
		
		ret.add(temp);
			
		temp = new JSONObject();
		
		temp.put("role", TableFieldRole.role_listbutton.toString());
		
		temp.put("ctrlid", "ApplyTrainPlan_NeedReview");
		temp.put("name",  "z_0103") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;
		
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "ApplyTrainPlan_DepType");
		temp.put("name", "z_0111");
		temp.put("systemrequired","false");
		temp.put("required","auto_1433");
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyDeparment.toString());
		temp.put("ctrlid", "ApplyTrainPlan_Department");
		temp.put("name", "2001_10");
		temp.put("systemrequired","true");
		temp.put("required","0000_required");
		ret.add(temp);
			
		
		
		 temp = new JSONObject();
			
			temp.put("role", TableFieldRole.role_mulinput.toString());
			
			
			temp.put("ctrlid", "ApplyTrainPlan_TextBox_Reason");
			temp.put("name",  "4000_44" );
			temp.put("systemrequired","false");
			temp.put("required", "auto_1433") ;
			
			 
			ret.add(temp);
			
			

			 temp = new JSONObject();
				
				temp.put("role", TableFieldRole.role_jqgrid.toString());
				
				
				temp.put("ctrlid", "ApplyTrainPlan_listtable");
				temp.put("name",  "auto_1666") ;
				temp.put("systemrequired","true");
				temp.put("required", "0000_required" );
				
				 
				ret.add(temp);
				
			
		return ret.toString();
	}
	
	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
		/*if(this.getTrainGoal() != null)
		{
			oRow.setValue("trainGoal", getTrainGoal().getTitle());
		}*/
	}
	
	
	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
		
	
			
			try {
				JSONObject object=  JSONArray.parseObject(storageJSON);
				TrainPlan pTrainPlan=new TrainPlan();				
								
				//培训计划名称
				if(object.get("projectName")  != null && !object.getString("projectName").isEmpty())
				{
					pTrainPlan.setName(object.getString("projectName"));
				}
				
				//是否需要审核
				if(object.get("needReview")  != null && !object.getString("needReview").isEmpty())
				{
					pTrainPlan.setNeedReview(object.getString("needReview").equals("1"));
				}
				
				//部门类型
				if(object.get("depType")  != null && !object.getString("depType").isEmpty())
				{
					pTrainPlan.setDepType(object.getString("depType"));
					
					if(object.getString("depType").equals("1") && object.get("depid")  != null && !object.getString("depid").isEmpty()){//部门
						
						Department dep=dao.findById(session,object.getString("depid") , Department.class);
						if(dep != null){
							pTrainPlan.setBelongDep(dep);
						}
					} 
					
				}
				 
				
				setProjectPlan(pTrainPlan);
				dao.save(session, pTrainPlan);
				
				
				if(storageJSON != null && !storageJSON.isEmpty()){


					if(object.get("items")  != null && !object.getString("items").isEmpty()){

						JSONArray ary = JSONArray.parseArray(object.getString("items"));

						for (int i = 0; i < ary.size(); ++i) {
							JSONObject item = ary.getJSONObject(i);

							TrainPlan plan = new TrainPlan();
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

							dao.save(session, plan);

							projectPlan.getChildrenList().add(plan);

						}
					}
				}else{//旧数据
					
						
					for (int i = 0; i < getTrainPlanList().size(); ++i) {
						
						TrainPlan plan=getTrainPlanList().get(i);
						if(plan.getCode() == null || plan.getCode().isEmpty()){
							plan.setCode(GlobleCodeMsg.getInstance().getMaxTrainPlanCount(dao,session));
						}
						plan.setTable(this);
						plan.setTrainGoal(this.getTrainGoal());
						plan.setParent(projectPlan);						
						dao.update(session,plan);
						projectPlan.getChildrenList().add(plan);
					}
					
				}
				 
				
			} catch (IllegalStateException e) {
				e.printStackTrace();	
			}		

	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		/*if (CommonHelper.getParam(param, "trainGoalid") != null) {
			setTrainGoal(dao.findById(session, CommonHelper.getParam(param, "trainGoalid"), TrainGoal.class));
		}*/

		
		if (CommonHelper.getParam(param, "ApplyEmployeeid") != null) {
			setApplyEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyEmployeeid"), Employee.class));
		}

		
		if(getProjectPlan() == null && getTrainPlanList() != null &&  getTrainPlanList().size() > 0){//删除旧数据
			for (int i = 0; i < getTrainPlanList().size(); ++i) {
				dao.delete(session, getTrainPlanList().get(i));
			}
			getTrainPlanList().clear();
		}
		
		JSONObject requestParams=new JSONObject();
		requestParams.put("items", CommonHelper.getParam(param, "items"));
		requestParams.put("projectName", CommonHelper.getParam(param, "projectName"));
		requestParams.put("needReview", CommonHelper.getParam(param, "needReview"));
		requestParams.put("depType", CommonHelper.getParam(param, "depType"));
		requestParams.put("depid", CommonHelper.getParam(param, "depid"));
		setStorageJSON(requestParams.toJSONString());	
	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();
		if (getApplyEmployee() != null) {

			ret.put("ApplyEmployee", getApplyEmployee().getName());
			ret.put("ApplyEmployeeid", getApplyEmployee().getId());
		}
		
		
		if(storageJSON == null && getProjectPlan() == null && getTrainPlanList() != null){//旧数据
			JSONArray items = new JSONArray();

			
			ret.put("needReview", "");
			ret.put("depType", "");
			ret.put("depid", "");
			ret.put("depName", "");

			for (int i = 0; i < this.getTrainPlanList().size(); ++i) {
				JSONObject item = new JSONObject();
				items.add(item);
				
				if (this.getTrainGoal() != null) {
					item.put("trainGoal", getTrainGoal().getTitle() );
					item.put("trainGoalid", getTrainGoal().getId());
				}
				
				
				item.put("id", this.getTrainPlanList().get(i).getId());
				item.put("code", this.getTrainPlanList().get(i).getCode());
				item.put("name", this.getTrainPlanList().get(i).getName());

				item.put("traintype",  this.getTrainPlanList().get(i).getTraintype());
				// item.put("name", this.trainPlanList.get(i).getName());

				/*item.put("trainTearcher",
					this.trainPlanList.get(i).getLecturer() != null ? this.trainPlanList.get(i).getLecturer().getName()
							: "");
			item.put("trainTearcherid",
					this.trainPlanList.get(i).getLecturer() != null ? this.trainPlanList.get(i).getLecturer().getId()
							: "");*/

				String teacherName="";
				String teacherId="";
				Set<Lecturer> lecSet=this.getTrainPlanList().get(i).getLecturerSet();
				if( lecSet != null){
					for(Lecturer lec:lecSet){
						teacherName += lec.getName()+",";
						teacherId += lec.getId()+"##";
					}		
				}
				item.put("trainTearcher",teacherName);
				item.put("trainTearcherid",teacherId);


				item.put("studentnumber", this.getTrainPlanList().get(i).getNumber());
				item.put("cost", this.getTrainPlanList().get(i).getCost());
				item.put("address", this.getTrainPlanList().get(i).getAddress());
				try {
					item.put("start", this.getTrainPlanList().get(i).getStart()!=null?
							CommonHelper.formatTimestamp(this.getTrainPlanList().get(i).getStart() , "yyyy-MM")

							:null);
				} catch (ParseException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				try {
					item.put("end", this.getTrainPlanList().get(i).getEnd()!=null?
							CommonHelper.formatTimestamp(this.getTrainPlanList().get(i).getEnd(), "yyyy-MM")

							:null);
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				item.put("goal", this.getTrainPlanList().get(i).getGoal());
				item.put("remark", this.getTrainPlanList().get(i).getRemark());

				//培训对象 trainFlock
				item.put("trainFlock", this.getTrainPlanList().get(i).getTrainFlock());
				//效果评估 evaluation
				item.put("evaluation", this.getTrainPlanList().get(i).getEvaluation());
				//主办单位 organizer
				item.put("organizer", this.getTrainPlanList().get(i).getOrganizer());
				//教案准备 lessonPre
				item.put("lessonPre", this.getTrainPlanList().get(i).getLessonPre());			
				//时数 hours
				item.put("hours", this.getTrainPlanList().get(i).getHours());
				//内外训 interOrExterTrain
				item.put("interOrExterTrain", this.getTrainPlanList().get(i).getInterOrExterTrain());

				if(this.getTrainPlanList().get(i).getSupervisorSet() != null){
					String names="";
					String ids="";
					for(Employee emp: this.getTrainPlanList().get(i).getSupervisorSet()){
						if(names.equals("")){
							names =emp.getName();
						}else{
							names +=";"+emp.getName();
						}
						if(ids.equals("")){
							ids =emp.getId();
						}else{
							ids +=";"+emp.getId();
						}
					}
					item.put("supervisor", names);
					item.put("supervisorid",ids);
				}

			}
			ret.put("items", items);
		}else{
			JSONObject object= JSONObject.parseObject(storageJSON);
			ret.put("items", object.get("items"));
			ret.put("projectName", object.get("projectName"));
			ret.put("needReview", object.get("needReview"));
			
			ret.put("depType", object.get("depType"));
			ret.put("depid", object.get("depid"));
			
			String depName="";
			if(object.get("depid") != null && !object.getString("depid").isEmpty()){
				Department dep=dao.findById(object.getString("depid") , Department.class);
				if(dep != null){
					depName = dep.getName();
				}
			}
			ret.put("depName", depName );
			
		}

		ret.put("remark", getRemark());
		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	public TrainGoal getTrainGoal() {
		return trainGoal;
	}

	public void setTrainGoal(TrainGoal trainGoal) {
		this.trainGoal = trainGoal;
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

	public List<TrainPlan> getTrainPlanList() {
		return trainPlanList;
	}

	public void setTrainPlanList(List<TrainPlan> trainPlanList) {
		this.trainPlanList = trainPlanList;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.TrainPlanCode;
	}
	
}
