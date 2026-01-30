package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.persistence.Column;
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
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.LecturerType_Enum;
import com.supcon.trainWeb.Entity.enumClass.Plan_Enum;

@Entity
@Table
public class ApplyTrainPlanActiveTable extends TableBasic {
	public static String tableName = "ApplyTrainPlanActiveTable";

	public TableBasic copyInner() {
		return new ApplyTrainPlanActiveTable();
	}

	public ApplyTrainPlanActiveTable() {
		courseList = new ArrayList<Course>();
	}

	@Column
	private String planStyle;//计划类型
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainPlan", nullable = true)
	private TrainPlan trainPlan;//培训计划
	
	/*@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainImplementPlan", nullable = true)
	private ImplementPlan trainImplementPlan;//培训实施计划
*/	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;//申请人

	@OneToMany(fetch = FetchType.LAZY, targetEntity = Course.class)
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ApplyTrainPlanActiveTable")
	@OrderColumn(name = "ApplyTrainPlanTableIndex")
	private List<Course> courseList;//计划课程
	
	
	
	@OneToMany(fetch = FetchType.LAZY, targetEntity = TrainClass.class)
	@Cascade(value = org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "ApplyTPATableClass",nullable = true)
	@OrderColumn(name = "ApplyTPATableClassIndex")
	private List<TrainClass> trainClassList;//计划班级
	
	
	
	@Lob
	private	String  storageJSON; //存储json数据
	
	public String getStorageJSON() {
		return storageJSON;
	}

	public void setStorageJSON(String storageJSON) {
		this.storageJSON = storageJSON;
	}
	
	
	public List<Course> getCourseList() {
		return courseList;
	}
	
	public List<TrainClass> getTrainClassList() {
		return trainClassList;
	}

	public void setTrainClassList(List<TrainClass> trainClassList) {
		this.trainClassList = trainClassList;
	}

	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret =  new JSONArray();

		JSONObject temp = new JSONObject();

		temp.put("role", TableFieldRole.role_employee.toString());


		temp.put("ctrlid", "ApplyTrainPlanActive_ApplyEmployee");
		temp.put("name", "auto_1518" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );

		JSONObject param = new JSONObject();

		param.put("curemployee", "true");
		param.put("multiselect", "false");
		temp.put("param", param);
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_listbutton.toString());
		temp.put("ctrlid", "ApplyTrainPlanActive_planStyle");
		temp.put("name",  "z_0183" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );	
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyOnlyTrainPlan.toString());
		temp.put("ctrlid", "ApplyTrainPlanActive_trainPlan");
		temp.put("name",  "auto_652" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );	
		ret.add(temp);
		
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyImplePlan.toString());
		temp.put("ctrlid", "ApplyTrainPlanActive_trainImpPlan");
		temp.put("name",  "z_0180" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );	
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "ApplyTrainPlanActive_TextBox_Reason");
		temp.put("name", "4000_44" );
		temp.put("systemrequired","false");
		temp.put("required", "auto_1433" );	 
		ret.add(temp);



		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_jqgrid.toString());		
		temp.put("ctrlid", "ApplyTrainPlanActive_listtable");
		temp.put("name",  "auto_1665" );
		temp.put("systemrequired","true");
		temp.put("required", "0000_required" );			 
		ret.add(temp);
		
		return ret.toString();
	}
	
	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
		if(this.getTrainPlan() != null)
		{
			oRow.setValue("trainPlan", getTrainPlan().getName());			
			oRow.setValue("planType",  getTrainPlan().getPlanType().equals(Plan_Enum.TrainPlan.toString()) ? "0" : "1");
		}
	}
	
	
	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
         //申请通过后将培训实施申请单添加到培训计划中，同时修改设置课程的状态
			
		if(getTrainPlan() != null){
			getTrainPlan().getTableSet().add(this);
			dao.update(session, getTrainPlan());
		}		 
		  		 
 		 
 		 if(storageJSON != null) {
 			 
 			 JSONObject object= JSONObject.parseObject(storageJSON);
 			 
 	 		 JSONArray ary = object.get("items") == null ? new  JSONArray() :JSONArray.parseArray(object.get("items").toString());
 	 		 
 	 		Timestamp currentTime=CommonHelper.getNew();
 	 		 
 			 
 			 for (int i = 0; i < ary.size(); ++i) {
 				JSONObject row =ary.getJSONObject(i);
 				String rid=row.getString("id");
 				if(row.getString("objtype").equals("0")) {//课程
 					
 					Course course=dao.findById(session, rid, Course.class);
 					
 					if(course == null) {
 						continue;
 					}

					 course.setPart(false);
					 course.setCreateTime(currentTime);
					 course.setTrainPlanActiveTable(this);//关联培训计划实施申请表
					 dao.update(session, course);
 
					 //解除课程可能绑定的培训计划
					 TrainPlan tp=course.getTrainPlan();
					 if(tp!= null){
						 tp.getCourseSet().remove(course);
						 dao.update(session,tp);
					 } 

					 if(this.getPlanStyle() != null && getTrainPlan() != null ){

						 //课程关联培训计划，同时培训计划关联该课程
						 course.setTrainPlan(getTrainPlan());
						 getTrainPlan().getCourseSet().add(course);
						 dao.update(session, getTrainPlan());

						 Set<Lecturer> planLectuerSet  =new HashSet<Lecturer>();
						 if(getTrainPlan().getPlanType().equals(Plan_Enum.TrainPlan.toString())){
							 planLectuerSet= getTrainPlan().getLecturerSet();
						 }else{
							 planLectuerSet=  ((ImplementPlan)getTrainPlan()).getPlan().getLecturerSet();
						 }

						 if(course.getLecturerList().size() == 0 && planLectuerSet != null && planLectuerSet.size() > 0){//将培训计划对应的培训讲师添加到课程中

							 List<Lecturer> lecturerList=course.getLecturerList();
							 for (Lecturer lecturer : planLectuerSet) {
								 lecturerList.add(lecturer);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
								 lecturer.getCourseList().add(course);
							 }
						 }


					 }
				 
 					this.getCourseList().add(course);
 					
 					
 					
 				}else {//班级
 						
 					TrainClass trainClass=dao.findById(session, rid, TrainClass.class);
 					
 					if(trainClass == null) {
 						continue;
 					}

 					trainClass.setIsApply(false);
 					trainClass.setCreatertime(currentTime);
 					trainClass.setTrainPlanActiveTable(this);//关联培训计划实施申请表
					 dao.update(session, trainClass);
										 

					 //解除课程可能绑定的培训计划
					 TrainPlan tp=trainClass.getTrainPlan();
					 if(tp!= null){
						 tp.getTrainClassSet().remove(trainClass);
						 dao.update(session,tp);
					 } 

					 if(this.getPlanStyle() != null && getTrainPlan() != null ){

						 //课程关联培训计划，同时培训计划关联该课程
						 trainClass.setTrainPlan(getTrainPlan());
						 getTrainPlan().getTrainClassSet().add(trainClass);
						 dao.update(session, getTrainPlan());
					 }
					 
	 				 this.getTrainClassList().add(trainClass);
 					
 				}
 				 
 				 
 				 
 			 }
 			 
 		 }else {//兼容旧数据

 			 if(getCourseList() != null && getCourseList().size() >0){
 				 for(Course course : getCourseList()){
 					 course.setPart(false);
 					 course.setCreateTime(new Timestamp(System.currentTimeMillis()));
 					 course.setTrainPlanActiveTable(this);//关联培训计划实施申请表
 					 dao.update(session, course);


 					 //解除课程可能绑定的培训计划
 					 TrainPlan tp=course.getTrainPlan();
 					 if(tp!= null){
 						 tp.getCourseSet().remove(course);
 						 dao.update(session,tp);
 					 } 

 					 if(this.getPlanStyle() != null && getTrainPlan() != null){

 						 //课程关联培训计划，同时培训计划关联该课程
 						 course.setTrainPlan(getTrainPlan());
 						 getTrainPlan().getCourseSet().add(course);
 						 dao.update(session, getTrainPlan());


 						 Set<Lecturer> planLectuerSet  =new HashSet<Lecturer>();
 						 if(getTrainPlan().getPlanType().equals(Plan_Enum.TrainPlan.toString())){
 							 planLectuerSet= getTrainPlan().getLecturerSet();
 						 }else{
 							 planLectuerSet=  ((ImplementPlan)getTrainPlan()).getPlan().getLecturerSet();
 						 }

 						 if(course.getLecturerList().size() == 0 && planLectuerSet != null && planLectuerSet.size() > 0){//将培训计划对应的培训讲师添加到课程中

 							 List<Lecturer> lecturerList=course.getLecturerList();
 							 for (Lecturer lecturer : planLectuerSet) {
 								 lecturerList.add(lecturer);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
 								 lecturer.getCourseList().add(course);
 							 }
 						 }
 					 }
 				 }
 			 }
 		 }
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
		
		setTrainPlan(null);
		
		if (CommonHelper.getParam(param, "planStyle") != null) {
			setPlanStyle(CommonHelper.getParam(param, "planStyle"));
			
			if(CommonHelper.getParam(param, "planStyle").equals("0")){//培训计划
				if (CommonHelper.getParam(param, "trainPlanid") != null) {
					setTrainPlan(dao.findById(session, CommonHelper.getParam(param, "trainPlanid"), TrainPlan.class));
				}
			}else{//培训实施计划
				if (CommonHelper.getParam(param, "trainImpPlanid") != null) {
					setTrainPlan(dao.findById(session, CommonHelper.getParam(param, "trainImpPlanid"), ImplementPlan.class));
				}
			}
			
		}
		
		if (CommonHelper.getParam(param, "ApplyEmployeeid") != null) {
			setApplyEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyEmployeeid"), Employee.class));
		}

		//存储表格数据的字符串
		JSONObject requestParams=new JSONObject();
		requestParams.put("items", CommonHelper.getParam(param, "items"));
		setStorageJSON(requestParams.toJSONString());	
		
		
		/*
		 * JSONArray ary = CommonHelper.getParam(param, "items") == null ? new
		 * JSONArray() :JSONArray.parseArray(CommonHelper.getParam(param, "items"));
		 * List<String> saveCourseIdList=new ArrayList<String>();
		 * 
		 * List<String> saveTrainClassIdList=new ArrayList<String>();
		 * 
		 * for (int i = 0; i < ary.size(); ++i) {
		 * saveCourseIdList.add(ary.getString(i)); }
		 */
		
		/*
		 * for (int i = 0; i < getCourseList().size(); ++i) { Course
		 * course=getCourseList().get(i); if(course != null &&
		 * !saveCourseIdList.contains(course.getId()) ){//不包含的删除 TrainPlan
		 * tp=course.getTrainPlan(); if(tp!= null){ tp.getCourseSet().remove(course);
		 * dao.update(session,tp); } for(Lecturer lec :course.getLecturerList()){
		 * lec.getCourseList().remove(course); dao.update(session,lec); }
		 * dao.delete(session,course); }
		 * 
		 * }
		 */
		//courseList.clear();

		
 
		/*
		 * for (String id: saveCourseIdList) { Course cs=dao.findById(session, id,
		 * Course.class); if(cs != null && !getCourseList().contains(cs)){//不包含的id保存
		 * getCourseList().add(cs); } }
		 */

	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();
		if (getApplyEmployee() != null) {

			ret.put("ApplyEmployee", getApplyEmployee().getName());
			ret.put("ApplyEmployeeid", getApplyEmployee().getId());
		}
		
		if(this.getPlanStyle() != null && this.getPlanStyle().equals("1")){
			ret.put("planStyle", "1" );
			if (this.getTrainPlan() != null) {
				ret.put("trainImpPlan", getTrainPlan().getName() );
				ret.put("trainImpPlanid", getTrainPlan().getId());
			}
		}else{
			ret.put("planStyle", "0" );
			if (this.getTrainPlan() != null) {
				ret.put("trainPlan", getTrainPlan().getName() );
				ret.put("trainPlanid", getTrainPlan().getId());
			}
		}
		
		if(storageJSON != null) {
			JSONObject object= JSONObject.parseObject(storageJSON);
			ret.put("items", object.get("items"));
		}else {//兼容旧数据

			JSONArray items = new JSONArray();
			for (int i = 0; i < this.getCourseList().size(); ++i) {
				JSONObject item = new JSONObject();
				items.add(item);

				Course course = this.getCourseList().get(i);

				item.put("id", course.getId());
				item.put("objtype","0");
				item.put("name", course.getName());
				item.put("remark", course.getRemark());
				item.put("type", course.getType().getName());
				item.put("typeid", course.getType().getId());
				item.put("score", course.getScore() == 0 ? "" :course.getScore());
				item.put("goal", course.getGoal());
				item.put("wfid", course.getWfid());
				item.put("wf",(course.getWfid() == null || course.getWfid().isEmpty())?"":  LangHelper.getMessage( mediator.getWorkFlowNameById(course.getWfid()) ));
				item.put("isopen", course.isOpen? "1":"0");
				item.put("isCommon", course.getIsCommon() != null && course.getIsCommon() ? "1": "0");
				if (course.getStartTime() != null) {
					item.put("starttime", course.getStartTime().toString());
				}
				if (course.getEndTime() != null) {
					item.put("endtime", course.getEndTime().toString());
				}
				if (course.getLecturerList() != null) {
					String names="";
					String ids="";
					for(Lecturer le: course.getLecturerList()){
						/*names +=	le.getAlias()+(le.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",le.getInnerLecturer().getName()))+",";*/
						names +=	le.getAlias()+",";//讲师名称不添加()
						ids +=le.getId()+"##";
					}
					item.put("lecturer", names);
					item.put("lecturerids", ids);
				}

				if (course.getImgServerPath() != null) {

					String  str=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
					item.put("fileUrl", str);//文件URL地址
				}	

			}

			ret.put("items", items);
		}
		ret.put("remark", getRemark());

		getTableCommParam(mediator, dao, ret);

		return ret;
	}

	public TrainPlan getTrainPlan() {
		return trainPlan;
	}

	public void setTrainPlan(TrainPlan trainPlan) {
		this.trainPlan = trainPlan;
	}

	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}

	public String getPlanStyle() {
		return planStyle;
	}

	public void setPlanStyle(String planStyle) {
		this.planStyle = planStyle;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Implementation_of_training_plan_Code;
	}
	
	
}
