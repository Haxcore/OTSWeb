package com.supcon.trainWeb.Server;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Dao.InductiontSystemTrainDao;
import com.supcon.trainWeb.Dao.InductiontTrainDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainSystemItem;
import com.supcon.trainWeb.Entity.TrainSystemNode;
import com.supcon.trainWeb.Entity.TrainSystemWorkFlowInstance;
import com.supcon.trainWeb.Entity.InductionEntity.InductSystemNode;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.InductionEntity.InductionTraining;

@Component
@Transactional
public class InductionServer {
	
	@Autowired
	private BaseDaoNoGenericsImp commonDao;

	@Autowired 
	private InductiontTrainDao inductionDao;
	
	@Autowired 
	private InductiontSystemTrainDao inductionSystemDao;
	
	@Autowired
	public TrainWebServer trainWebServer;

	//创建上岗培训
	@Transactional
	public void updateInduction(HttpServletRequest request) {
		
		InductionTraining it=new InductionTraining();
		if(request.getParameter("id")!=null) {
			it=commonDao.findById(request.getParameter("id"),InductionTraining.class);
		}
		it.setCreateDate(new Timestamp(System.currentTimeMillis()));
		it.setLevel(Integer.parseInt(request.getParameter("level")));
		it.setDepartment(commonDao.findById(request.getParameter("dId"), Department.class));
		it.setName(request.getParameter("name"));
		it.setLiveDate(Integer.parseInt(request.getParameter("liveDate")));
		it.setProfile(request.getParameter("profile"));
		if(request.getParameter("workids")!=null) {
			JSONArray workouts=JSONArray.parseArray(request.getParameter("workids"));
			Set<Quarters> ws=it.getWorkouts()!=null?it.getWorkouts():new HashSet<Quarters>();
			ws.clear();
			for (Object id : workouts) {
				
				ws.add(commonDao.findById(id.toString(), Quarters.class));
			}
			it.setWorkouts(ws);
		}
		
		commonDao.saveOrUpdate(it);
	}
	//删
	@Transactional
	public Boolean delInduction(HttpServletRequest request) {
		
		InductionTraining it=commonDao.findById(request.getParameter("id"), InductionTraining.class);
		
		commonDao.delete(it);
		
		return true;
	}
	//查
	public JSONObject selInductions(HttpServletRequest request) {
		
		JSONObject responseObj=new JSONObject();
		JSONArray data=new JSONArray();
		
		JSONObject filters=(JSONObject) JSONObject.parse(request.getParameter("filters"));
		List<InductionTraining> inductions=inductionDao.findInductions(request.getParameter("id"),null,filters);
		for (InductionTraining item : inductions) {
			JSONObject i=item.getJSONData();
			data.add(i);
		}
		responseObj.put("data", data);
		responseObj.put("total",inductions.size());
		return responseObj;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	//TODO 添加内容 模板中复制或者新建 不可重复读，无事务创建事务，有事务则沿用当前事务
	public JSONObject addInductionContent(HttpServletRequest request) throws Exception {
		
		InductionTraining it=commonDao.findById(request.getParameter("inductId"),InductionTraining.class);
		Course course=new Course();
		String id=request.getParameter("id");
		if(id!=null) {
			//从模板中复制
			Course t_course=commonDao.findById(id, Course.class);
			
			course = t_course.copy(commonDao.getSession(),commonDao, false);

			course.setIsTemplate(false);
			
			if (request.getParameter("hidden") != null  && request.getParameter("hidden").equals("1")) {//是否隐藏该课程,来自于培训实施计划申请所以不复制培训计划
				course.setTrainPlan(null);
			}
			course.setState(!it.getPublicState()?TrainState.publish:TrainState.nopublish);
			
		}else {
			//新建课程
			course=new Course();
			course.setCode(   GlobleCodeMsg.getInstance().getMaxCourseStr(commonDao,commonDao.getSession()) );
			
		}
		course.Update(request,null, commonDao);
		it.setCourse(course);
		//course.setInductionTrain(it);
		commonDao.save(course);
		JSONObject responseJSON=new JSONObject();
		responseJSON.put("cid",course.getId());
		responseJSON.put("code",200);
		return responseJSON;
	}
	/**发布-同时进行分配任务
	 * @param request
	 * @return
	 */
	@Transactional
	public Boolean publicInduction(HttpServletRequest request) {
		
		InductionTraining it=commonDao.findById(request.getParameter("id"), InductionTraining.class);
		
		if(it.getCourse()==null) {
			
			return false;
		}
		boolean _publiState=!it.getPublicState();
		
		it.getCourse().setState(_publiState?TrainState.publish:TrainState.nopublish);
		
		it.setPublicState(_publiState);
		
		if(_publiState) {
			Set<Quarters> qs=it.getWorkouts();
			Set<Employee> emps=it.getDepartment().getAllChildEmployeeList((true));
			//！可能不同步存在未分配问题
			for (Employee employee : emps) {
				if(qs.size()>0&&!qs.contains(employee.getQuarters())) {
					continue;
				}
				this.trainWebServer.addInductionEvent(employee.getId());
			}
		}
		return true;
	}
	/**查询等级培训通过 
	 * @param request
	 * @return
	 */
	@Transactional
	public JSONObject selInductionCredits(HttpServletRequest request) {
		
		JSONObject responseObj=new JSONObject();
		JSONArray data=new JSONArray();
		List<InductionCredit> ics=inductionDao.findEmpCredits(request.getParameter("id"));
		
		for (InductionCredit credit : ics) {
			JSONObject i=credit.getJSONData();
			data.add(i);
		}
		responseObj.put("data", data);
		responseObj.put("total",ics.size());
		return responseObj;
	}
	//TODO 培训体系内容###########################################################################################
	
	//创建培训体系内容
	@Transactional
	public JSONObject updateInductionSystem(HttpServletRequest request) throws Exception {
		
		JSONObject response=new JSONObject();
		JSONObject itParam=JSONObject.parseObject(request.getParameter("param"));
		InductionSystemTraining it=new InductionSystemTraining();
		InductSystemNode node=commonDao.findById(request.getParameter("id"), InductSystemNode.class);
		if(request.getParameter("sid")!=null&&!request.getParameter("sid").isEmpty()) {
			it=commonDao.findById(request.getParameter("sid"),InductionSystemTraining.class);
			node=it.getOwner();
		}else {
			it.setCreater(commonDao.findById(GlobalInfo.getUserInfo(), Employee.class));
			it.setCreateDate(new Timestamp(System.currentTimeMillis()));
		}
		it.setExpired(itParam.getBooleanValue("expired"));
		it.setCreateDate(new Timestamp(System.currentTimeMillis()));
		it.setName(itParam.getString("name"));
		it.setLiveDate(itParam.getInteger("liveDate"));
		it.setProfile(itParam.getString("profile"));
		it.setExtentFul(itParam.getBoolean("isExtend"));
		it.setCopyOrCreate(itParam.getBoolean("copyOrCreat"));
		it.setOwner(node);
		it.setType(Train_type.valueOf(itParam.getString("type")));
		
		JSONArray departs=itParam.getJSONObject("currentDepart").getJSONArray("ids");
		Set<Department> ds=it.getDepartments()!=null?it.getDepartments():new HashSet<Department>();
		ds.clear();
		for (Object id : departs) {
			
			ds.add(commonDao.findById(id.toString(), Department.class));
		}
		it.setDepartments(ds);

		JSONArray workouts=itParam.getJSONObject("currentWork").getJSONArray("ids");
		Set<Quarters> ws=it.getWorkouts()!=null?it.getWorkouts():new HashSet<Quarters>();
		ws.clear();
		for (Object id : workouts) {
			
			ws.add(commonDao.findById(id.toString(), Quarters.class));
		}
		it.setWorkouts(ws);
		//添加培训内容 课程、考试等
		if(itParam.get("content")!=null) {
			JSONObject content=itParam.getJSONObject("content");
			//内容增量
			TrainBasic train=it.getTrain();
			if(train==null||!it.getTrain().getId().equals(content.get("id"))) {
				train=addInductionSystemContent(request,content,itParam.getString("type"));
			}
			train.setInductionSystemTrain(it);
			if(train.getRealType().equals(Train_type.course)) {
				
				Course course=commonDao.findById(train.getId(),Course.class);
				course.setName(content.getString("name"));
				course.setType(commonDao.findById(content.getString("typeid"), CommTree.class));
				//((Course)train).setType(commonDao.findById(id, entity));(content.getString("name"));
			}else if(train.getRealType().equals(Train_type.exam)) {
				Examination exam=commonDao.findById(train.getId(),Examination.class);
				exam.setName(content.getString("name"));
				exam.setType(commonDao.findById(content.getString("typeid"), CommTree.class));
			}
			it.getHistoryTrainBasics().add(train);
			it.setTrain(train);
		}
		commonDao.saveOrUpdate(it);
		return response;
	}
	//删除培训体系内容--逻辑删除，不进行物理删除
	@Transactional
	public Boolean delInductionSystem(HttpServletRequest request) {
		
		JSONArray ids=JSONArray.parseArray(request.getParameter("ids"));
		for (Object object : ids) {
			String id=object.toString();
			InductionSystemTraining it=commonDao.findById(id, InductionSystemTraining.class);
			it.setDeleteState(true);
			it.setPublicState(false);
			if(it.getTrain()!=null) {
				it.getTrain().setPubState(false);
			}
			//commonDao.delete(it);
		}
		return true;
	}
	//查询培训体系内容
	public JSONObject selInductionSystems(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		JSONObject filters=(JSONObject) JSONObject.parse(request.getParameter("filters"));
		List<InductionSystemTraining> inductions=inductionSystemDao.findInductions(request.getParameter("id"),null,filters, this.trainWebServer.getMediator());
		for (InductionSystemTraining item : inductions) {
			DataRow oRow = oTable.newRow();
			
			JSONObject i=item.getJSONData();
			
			oRow.setValue("id", i.get("id"));
			oRow.setValue("createtime", i.get("createTime"));
			oRow.setValue("create", i.get("creater"));
			oRow.setValue("name", i.get("name"));
			oRow.setValue("profile", i.get("profile"));
			oRow.setValue("type", i.get("type"));
			oRow.setValue("contentID", i.get("contentID"));
			oRow.setValue("content", i.get("content"));
			oRow.setValue("parent", i.get("parent"));
			oRow.setValue("operation", i);
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, inductions.size());
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	//TODO 添加培训内容
	public JSONObject addInductionSystemContent(HttpServletRequest request) throws Exception {
		
		InductionSystemTraining it=commonDao.findById(request.getParameter("id"),InductionSystemTraining.class);
		
		JSONObject param=JSONObject.parseObject(request.getParameter("content"));
		
		TrainBasic train=addInductionSystemContent(request,param,request.getParameter("type"));;
		
		it.setTrain(train);

		JSONObject responseJSON=new JSONObject();
		responseJSON.put("cid",train.getId());
		responseJSON.put("code",200);
		return responseJSON;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public TrainBasic addInductionSystemContent(HttpServletRequest request,JSONObject param,String type) throws Exception {
		TrainBasic train=null;
		String id=param.getString("id");
		if(id!=null&&!id.isEmpty()) {
			//从模板中复制
			if(Train_type.course.toString().equals(type)) {
				Course t_course=commonDao.findById(id, Course.class);
				
				train = t_course.copy(commonDao.getSession(),commonDao, false);
				((Course)train).setIsTemplate(false);
			}else {
				Examination t_exam=commonDao.findById(id, Examination.class);
				
				train = t_exam.copy(commonDao.getSession(),commonDao, false);
			}
		}else {
			//新建课程
			if(Train_type.course.toString().equals(type)) {
				train=new Course();
				train.setCode(   GlobleCodeMsg.getInstance().getMaxCourseStr(commonDao,commonDao.getSession()) );
				
			}else {
				train=new Examination();
				train.setCode(GlobleCodeMsg.getInstance().getMaxExaminationStr(commonDao,commonDao.getSession()));
			}
		}
		param.put("hidden", "1");
		train.update(commonDao.getSession(),commonDao,param);
		commonDao.save(train);
		
		
	
		return train;
	}
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	public JSONArray selTrainSystemContent(String id) {
		
		TrainSystemNode node=commonDao.findById(id, TrainSystemNode.class);
		//向上递归出培训内容
		Set<InductionSystemTraining> contents=null;//node.getRecursiveContent(commonDao,commonDao.getSession());
		JSONArray r=new JSONArray();
		for (InductionSystemTraining i : contents) {
			r.add(i.getJSONData());
		}
		return r;
	}
	public JSONObject selInductTreeNodes() {
		
		String hqlStr="from InductSystemNode where parent is null";

		return commonDao.findByHQL(hqlStr, InductSystemNode.class).get(0).getTree(true,null,commonDao);
	}	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public boolean publicTrainSystem(String id) {
		
		TrainSystemItem item=commonDao.findById(id, TrainSystemItem.class);
		item.setOpenState(!item.getOpenState());
		commonDao.update(item);
		return true;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public boolean executeTrainSystem(String id) {
		
		TrainSystemItem item=commonDao.findById(id, TrainSystemItem.class);
		item.setOpenState(true);
		//发布--将所有部门人员加入培训中
		Set<Employee> members=item.getMembers(commonDao.getSession(),commonDao);
		//发布、执行 事件
		for (Employee employee : members) {
			JSONObject o=new JSONObject();
			o.put("id", employee.getId());
			o.put("tid", item.getId());
			o.put("publish",item.getOpenState());
			trainWebServer.sendPublicEvent(commonDao.getSession(),o);
		}
		commonDao.update(item);
		return true;
	}
	public JSONObject publicInductionSystem(String id) {
		
		InductionSystemTraining it=commonDao.findById(id, InductionSystemTraining.class);
		
		if(it.getTrain()==null) {
			
			return OperResult.CreateResult(OperResult.Failed,"inductNullError");
		}
		boolean _publiState=!it.getPublicState();
		
		if(_publiState) {
			//添加归一提示
			String checkString=it.getTrain().checkTask(commonDao,this.trainWebServer.getMediator());
			
			if(checkString!=null&&!checkString.isEmpty()) {
				return OperResult.CreateResult(OperResult.Failed,checkString);
			}
		}
		
		it.getTrain().setPubState(_publiState);
		
		it.setPublicState(_publiState);
		
		return OperResult.CreateResult(OperResult.Success);
	};
	public JSONObject selInductionSystemItemInfo(String id) {
		
		InductionSystemTraining it=commonDao.findById(id, InductionSystemTraining.class);
		
		return it.getJSONData();
	}	
	//查询当前节点存在的状态机
	public JSONObject selStateMachines(HttpServletRequest request) {
		
		TrainSystemItem item=commonDao.findById(request.getParameter("id"), TrainSystemItem.class);
		String str="";
		if(request.getParameter("name")!=null) {
			str=" and oEmployee.name like \'%" + request.getParameter("name") + "%\'";
		}
		List<TrainSystemWorkFlowInstance> exsits=commonDao.findByHQL(commonDao.getSession(),"from TrainSystemWorkFlowInstance where startNode.owner.id=?0"+str, TrainSystemWorkFlowInstance.class,item.getId() );
		
		DataTable oTable = TableHelper.CreateTable(request);
		for (TrainSystemWorkFlowInstance instance : exsits) {
			DataRow oRow = oTable.newRow();
			
			JSONObject i=instance.getJSONData();
			
			oRow.setValue("id", instance.getId());
			oRow.setValue("name", instance.getoEmployee().getName());
			oRow.setValue("type", i.get("type"));
			oRow.setValue("curNode", i.get("contentValue"));
			oRow.setValue("version", i.get("version"));
			oRow.setValue("operation", i);
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, exsits.size());
	}
	@Transactional
	public JSONObject selInductionSystemCredits(HttpServletRequest request) {
		
		JSONArray data=new JSONArray();
		List<InductionCredit> ics=inductionDao.findEmpCredits(request.getParameter("id"));
		Employee emp=commonDao.findById(request.getParameter("id"), Employee.class);
		DataTable oTable = TableHelper.CreateTable(request);
		for (InductionCredit credit : ics) {
			JSONObject i=credit.getJSONData();
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id", i.get("id"));
			oRow.setValue("name", i.get("name"));
			oRow.setValue("liveDate", i.get("liveDate"));
			oRow.setValue("overDue", i.get("overDue"));
			oRow.setValue("overTime", i.get("overTime"));
			//培训时长
			oRow.setValue("time", credit.getTrainbasic().getUseTime(commonDao.getSession(), commonDao,emp ));
			//成绩
			oRow.setValue("score", credit.getScore());
			oRow.setValue("operation", i);
			
			oTable.addRow(oRow);
			data.add(i);
		}
		return TableHelper.createJsonFromTable(request, oTable, ics.size());
	}
	@Transactional
	public JSONObject selContentPublicInfo(HttpServletRequest request) {
		TrainBasic content=commonDao.findById(request.getParameter("id"), TrainBasic.class);
		JSONObject rep=new JSONObject();
		rep.put("public", content.getPubState());
		return rep;
	}
	@Transactional
	public JSONObject forceOverEmpTrainSystem(HttpServletRequest request) {
		
		JSONObject rep=OperResult.CreateResult(OperResult.Success);
		JSONArray ids=JSONArray.parseArray(request.getParameter("ids"));
		for (Object object : ids) {
			String id=object.toString();
			TrainSystemWorkFlowInstance content=commonDao.findById(id, TrainSystemWorkFlowInstance.class);
			//强制结束当前成员流程
			if(!content.forceOverWF()) {
				rep=OperResult.CreateResult(OperResult.Failed);
				break;
			}
			commonDao.delete(content);
		}
		return rep;
	}
	public boolean activeInductTrainSystem(String id) {
		
		InductionSystemTraining it=commonDao.findById(id, InductionSystemTraining.class);
		
		if(it.getTrain()==null) {
			
			return false;
		}
		Boolean active=it.getDeprecated();
		//结案与激活
		if(active) {
			it.getTrain().setIsClose(false);
			it.setDeprecated(false);
		}else {
			it.setDeprecated(true);
			it.getTrain().setIsClose(true);
		}
		return true;
	}
	public JSONObject autoConfiguration(HttpServletRequest request) {
		
		InductionSystemTraining it=commonDao.findById(request.getParameter("id"), InductionSystemTraining.class);
		it.getTrain().autoNormalization();
		return OperResult.CreateResult(OperResult.Success);
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
}
