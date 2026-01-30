package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainPState_enum;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.TrainWebServer;

/*
 * 
 * OTS云应用任务类
 * 
 * */
@Entity
public class CourseTaskOTSTrain extends CourseTaskBase{
	
	public CourseTaskOTSTrain() {
		setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
		setOtsTrainCfgSet(new HashSet<OTSTrainCfg>());
	}
	
	 /*
	  * ots工程名称
	  * */
	@Column
	private String  project;
	
	 /*
	  * 科目
	  * */
	@Column
	private String  km;
	
	 /*
	  * hmi
	  * */
	@Column
	private String  hmi;
 
	/*
	 *考试时间，单位分钟
	 * */
	@Column
	private Long examinationTime=0L;
	
	/*
	 *距离考试结束前提醒的时间，单位分钟
	 * */
	@Column
	private Long reminderTime=0L;
	
	 /*
	  * 场次
	  * */
	@Column
	private String  scene;
	
	 /*
	  * 是否补考
	  * */
	@Column( nullable = true)
	private	Boolean canFix; 
	
	
	/*
	 *补考次数
	 * */
	@Column( nullable = true)
	private Long fixTime;
	
	/*
	 * 合格率/
	 * */
	@Column(nullable = true)
	private Double passRate;
	
	
	 /*
	  * 考试过程中允许查看评分
	  * */
	@Column( nullable = true)
	private	Boolean reviewShow; 
	
	// 加载工况
	@Column(nullable = true)
	private Boolean canLoadSnapshot;
	
	// 切换科目
	@Column(nullable = true)
	private Boolean canChangeKM;
	
	// 重演
	@Column(nullable = true)
	private Boolean canReplay;

	// 3D工程配置
	@Column(nullable = true)
	private String subProcess;

	// 对点组态文件
	@Column(nullable = true)
	private String dataConmmu;
	
	/*
	 *学员站最大调速
	 * */
	@Column(nullable = true)
	private String  maxSpeed;

	/**
	 * 工程模板id
	 * */
	@Column(nullable = true)
	private String templateId;

	@Column(nullable = true)
	private String templateVal;

	//工程名称
	@Column(nullable = true)
	private String projectName;
	//工厂名称
	@Column(nullable = true)
	private String factory;
	/*
	 * 关联的培训管理对象
	 * */
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseTaskOTSTrain_id")
	@OrderColumn(name = "courseTaskOTSTrainIndex")
	private Set<CourseOTSTrainMemberCfg>  courseOTSTrainMemberCfgSet;
	
	/*
	 * 关联的OTS培训配置集合
	 * */
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseTaskOTSTrain_id")
	@OrderColumn(name = "courseTaskOTSTrainIndex")
	private Set<OTSTrainCfg>  otsTrainCfgSet;
  	 
	public String getProject() {
		return project;
	}
	public void setProject(String project) {
		this.project = project;
	}
	public String getKm() {
		return km;
	}
	public void setKm(String km) {
		this.km = km;
	}
	public Long getExaminationTime() {
		return examinationTime;
	}
	public void setExaminationTime(Long examinationTime) {
		this.examinationTime = examinationTime;
	}
	public Long getReminderTime() {
		return reminderTime;
	}
	public void setReminderTime(Long reminderTime) {
		this.reminderTime = reminderTime;
	}
	public String getScene() {
		return scene;
	}
	public void setScene(String scene) {
		this.scene = scene;
	}

	public String getHmi() {
		return hmi;
	}
	public void setHmi(String hmi) {
		this.hmi = hmi;
	}
	
	public Set<CourseOTSTrainMemberCfg> getCourseOTSTrainMemberCfgSet() {
		return courseOTSTrainMemberCfgSet;
	}
	public void setCourseOTSTrainMemberCfgSet(Set<CourseOTSTrainMemberCfg> courseOTSTrainMemberCfgSet) {
		this.courseOTSTrainMemberCfgSet = courseOTSTrainMemberCfgSet;
	} 
		
	public Set<OTSTrainCfg> getOtsTrainCfgSet() {
		return otsTrainCfgSet;
	}
	public void setOtsTrainCfgSet(Set<OTSTrainCfg> otsTrainCfgSet) {
		this.otsTrainCfgSet = otsTrainCfgSet;
	}
	
	public Boolean getCanFix() {
		return canFix != null ? canFix : false;
	}
	public void setCanFix(Boolean canFix) {
		this.canFix = canFix;
	}
	public Long getFixTime() {
		return fixTime != null ? fixTime : 0l;
	}
	public void setFixTime(Long fixTime) {
		this.fixTime = fixTime;
	}
	
	public Double getPassRate() {
		return passRate != null ? passRate : 0d;
	}
	public void setPassRate(Double passRate) {
		this.passRate = passRate;
	}	
	public Boolean getReviewShow() {
		return reviewShow != null ? reviewShow : false;
	}
	public void setReviewShow(Boolean reviewShow) {
		this.reviewShow = reviewShow;
	}
	
	public Boolean getCanLoadSnapshot() {
		return canLoadSnapshot != null ? canLoadSnapshot : false;
	}
	public void setCanLoadSnapshot(Boolean canLoadSnapshot) {
		this.canLoadSnapshot = canLoadSnapshot;
	}
	public Boolean getCanChangeKM() {
		return canChangeKM != null ? canChangeKM : false;
	}
	public void setCanChangeKM(Boolean canChangeKM) {
		this.canChangeKM = canChangeKM;
	}
	public Boolean getCanReplay() {
		return canReplay != null ? canReplay : false;
	}
	public void setCanReplay(Boolean canReplay) {
		this.canReplay = canReplay;
	}

	public String getSubProcess() {
		return subProcess;
	}

	public void setSubProcess(String subProcess) {
		this.subProcess = subProcess;
	}

	public String getDataConmmu() {
		return dataConmmu;
	}

	public void setDataConmmu(String dataConmmu) {
		this.dataConmmu = dataConmmu;
	}
	
	public String getMaxSpeed() {
		return maxSpeed;
	}
	public void setMaxSpeed(String maxSpeed) {
		this.maxSpeed = maxSpeed;
	}

	public String getTemplateId() {
		return templateId;
	}
	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getTemplateVal() {
		return templateVal;
	}
	public void setTemplateVal(String templateVal) {
		this.templateVal = templateVal;
	}
	public String getFactory() {
		return factory;
	}
	public void setFactory(String factory) {
		this.factory = factory;
	}
	public String getProjectName() {
		return projectName;
	}
	public void setProjectName(String projectName) {
		this.projectName = projectName;
	}
	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
 		temp.put("project", this.getProject());
		temp.put("km", this.getKm());
		temp.put("hmi", this.getHmi());
		temp.put("minviewTime", this.getExaminationTime());		
		temp.put("remindertime", this.getReminderTime());
		temp.put("scene", this.getScene());
		temp.put("canFix", this.getCanFix());
		temp.put("fixTime", this.getFixTime());
		temp.put("passRate", this.getPassRate());
		temp.put("reviewShow", this.getReviewShow());
		temp.put("canLoadSnapshot", this.getCanLoadSnapshot());
		temp.put("canChangeKM", this.getCanChangeKM());
		temp.put("canReplay", this.getCanReplay());
		temp.put("subProcess", this.getSubProcess());
		temp.put("dataConmmu", this.getDataConmmu());
		temp.put("maxSpeed", this.getMaxSpeed());
		temp.put("templateId", this.getTemplateId());
		temp.put("templateVal", this.getTemplateVal());
		temp.put("factory", this.getFactory());
		temp.put("projectName", this.getProjectName());
	}
	
	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
		this.setTitle(request.getParameter("name"));
		this.setCourseTaskType(CourseTaskType_enum.otstraintask);
		this.setProject(request.getParameter("project"));
		this.setKm(request.getParameter("km"));
		this.setExaminationTime(request.getParameter("minviewTime") != null && !request.getParameter("minviewTime").isEmpty() ? Long.valueOf(request.getParameter("minviewTime")): 0);	
		this.setReminderTime(request.getParameter("remindertime") != null && !request.getParameter("remindertime").isEmpty() ? Long.valueOf(request.getParameter("remindertime")): 0);
		this.setScene(request.getParameter("scene"));
		this.setHmi(request.getParameter("hmi"));
		this.setCanFix(StringUtils.isNotBlank(request.getParameter("canFix")) ? Boolean.parseBoolean(request.getParameter("canFix")) : false);
		this.setFixTime(StringUtils.isNotBlank(request.getParameter("fixTime")) ? Long.parseLong(request.getParameter("fixTime")) : 0l);
		this.setPassRate(StringUtils.isNotBlank(request.getParameter("passRate")) ? Double.parseDouble(request.getParameter("passRate")) : 0d);
		this.setReviewShow(StringUtils.isNotBlank(request.getParameter("reviewShow")) ? Boolean.parseBoolean(request.getParameter("reviewShow")) : false);
		this.setCanLoadSnapshot(StringUtils.isNotBlank(request.getParameter("canLoadSnapshot")) ? Boolean.parseBoolean(request.getParameter("canLoadSnapshot")) : false);
		this.setCanChangeKM(StringUtils.isNotBlank(request.getParameter("canChangeKM")) ? Boolean.parseBoolean(request.getParameter("canChangeKM")) : false);
		this.setCanReplay(StringUtils.isNotBlank(request.getParameter("canReplay")) ? Boolean.parseBoolean(request.getParameter("canReplay")) : false);
		this.setSubProcess(request.getParameter("subProcess") != null ? request.getParameter("subProcess") : "");
		this.setDataConmmu(request.getParameter("dataConmmu") != null ? request.getParameter("dataConmmu") : "");
		this.setMaxSpeed(request.getParameter("maxSpeed") != null ? request.getParameter("maxSpeed") : "");
		this.setTemplateId(request.getParameter("templateId") != null ? request.getParameter("templateId") : "");
		this.setTemplateVal(request.getParameter("templateVal") != null ? request.getParameter("templateVal") : "");
		this.setProjectName(request.getParameter("projectName") != null ? request.getParameter("projectName") : "");
		this.setFactory(request.getParameter("factory") != null ? request.getParameter("factory") : "");
	}

	
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics,Session session,RedisStringUtil redisStringUtil) {
		
		CourseOTSTrainAnswer cAnswer=new CourseOTSTrainAnswer();
		
		OTSTrainAnswerReport report =new OTSTrainAnswerReport();
 		String  scoreRecord=CommonHelper.getParam(request, "scoreRecord");

 		report.setScoreRecord(scoreRecord);
 		report.setDetailOperation(CommonHelper.getParam(request, "detailOperation"));
 		report.setOtsTrain(this);

		JSONObject scoreRecordObj=JSONObject.parseObject(scoreRecord);
		
		String  start=scoreRecordObj.getString("start");
		String  end=scoreRecordObj.getString("end");
		
		if(start != null && !start.isEmpty() && end != null && !end.isEmpty()) {
			cAnswer.setUseTime((int) ((Long.parseLong(end) - Long.parseLong(start))/1000));//单位秒
		}else {
			cAnswer.setUseTime(0);
		}
		baseDaoNoGenerics.save(session,report);
		
		cAnswer.getAnswerReports().add(report);
		//提交完成进度为100
		cAnswer.setProcess(100);
		cAnswer.setCourseTask(this);

		
		return cAnswer;
	}
	
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[] > request, CourseServer courseServer, JSONObject temp, Session session)
			throws Exception {
		return createAnswer(request,courseServer.getDao(),session,courseServer.getRedisStringUtil());
	}
	
	 @Override
	public CourseOTSTrainAnswer createAnswer(CourseServer courseServer, JSONObject courseVitual) {
 		 CourseOTSTrainAnswer cAnswer=new CourseOTSTrainAnswer();
		//提交完成进度为100
		cAnswer.setProcess(0);
		cAnswer.setCourseTask(this);
 		cAnswer.setUseTime(0);		
 		return cAnswer;
	}
	 
	 //获取人员为单位的配置信息
	 public  Map<String,JSONObject> getCourseAllTrainCfgByUser(){
		 Set<CourseOTSTrainMemberCfg> courseOTSTrainMemberCfgSet =this.getCourseOTSTrainMemberCfgSet() != null ? 
				 this.getCourseOTSTrainMemberCfgSet() : new HashSet<CourseOTSTrainMemberCfg>();
		 Map<String,JSONObject> jsonMap=new HashMap<String,JSONObject>();
		 for(CourseOTSTrainMemberCfg cfg : courseOTSTrainMemberCfgSet ) {
			 JSONObject obj = new JSONObject();
			 cfg.getJsonData(obj);
			 jsonMap.put(obj.getString("eid"), obj);
		 }
		return jsonMap;
	 }
	 
	 //获取指定人员的配置信息
	 public  JSONObject  getCourseTrainCfgByUser(String eid){
		 JSONObject result= new JSONObject();
		 Set<CourseOTSTrainMemberCfg> courseOTSTrainMemberCfgSet =this.getCourseOTSTrainMemberCfgSet() != null ? 
				 this.getCourseOTSTrainMemberCfgSet() : new HashSet<CourseOTSTrainMemberCfg>();
		 for(CourseOTSTrainMemberCfg cfg : courseOTSTrainMemberCfgSet ) {
			 if(cfg.getEmployee() != null  && cfg.getEmployee().getId().equals(eid)) {
 				 cfg.getJsonData(result);
				 break;
			 }
 		 }
		return result;
	 }
	 
   /**
    * 查询指定工况/故障下的人员信息
    * return Map<String,HashSet<String>>  工况、故障为单位的人员信息集合
    */
	 public  Map<String,HashSet<String>> getCourseAllTrainCfgByCfg(OTSTrainBase_enum type){
		 Set<OTSTrainCfg> otsTrainCfgSet =this.getOtsTrainCfgSet() != null ?  this.getOtsTrainCfgSet() : new HashSet<OTSTrainCfg>();
		 
		 Map<String,HashSet<String>> jsonMap=new HashMap<String,HashSet<String>>();
		 for(OTSTrainCfg cfg : otsTrainCfgSet ) {
			 
			 if(cfg.getTrainType() == null) {
					continue;
				}
			 if(cfg.getTrainType().equals(type)) {

				 Employee employee= cfg.getOtsTrainMemberCfg().getEmployee();

				 String empInfo  = employee.getName()+"("+employee.getCode()+")"  ;

				 String cfgid =cfg.getOtsTrainBase().getSid();

				 if(!jsonMap.containsKey(cfgid)) {
					 jsonMap.put(cfgid, new HashSet<String>());
				 } 
				 jsonMap.get(cfgid).add(empInfo);

			 }

		 }
		 return jsonMap;	
	 }
 
	 	
	@Override
	public String getTypeText()
	{
		return LangHelper.getMessage("otstraintask");
	}
	@Override
	public String getType()
	{
		return this.getCourseTaskType()!=null?this.getCourseTaskType().toString():CourseTaskType_enum.otstraintask.toString();
	}

	@Override
	public CourseTaskOTSTrain clone() throws CloneNotSupportedException {
		
		CourseTaskOTSTrain c_courseTaskWord=(CourseTaskOTSTrain)(super.clone());
		c_courseTaskWord.setOwner(null);
		c_courseTaskWord.setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
		c_courseTaskWord.setOtsTrainCfgSet(new HashSet<OTSTrainCfg>());
		return c_courseTaskWord;
	}
	
	/*
	 *获取是否包含特定的工况或故障
	 * */
	public OTSTrainCfg  hasOTSTrainBase(OTSTrainBase base,CourseOTSTrainMemberCfg memCfg) {
		OTSTrainCfg otsCfg=null;
		Set<OTSTrainCfg> cfgSet = this.getOtsTrainCfgSet();
		if(cfgSet == null) {
			return null;
		}
		for(OTSTrainCfg cfg : cfgSet) {
			if(cfg.getOtsTrainBase() != null && cfg.getOtsTrainBase().equals(base) && cfg.getOtsTrainMemberCfg() != null && cfg.getOtsTrainMemberCfg().equals(memCfg)) {
				otsCfg=cfg;
				break;
			}
		}
		return otsCfg;
	}
	
	/*
	 *判断获取以人员为单位的人员配置类型
	 * */
	public Map<String, CourseOTSTrainMemberCfg> getAllMemberCfgMap() {
		Map<String, CourseOTSTrainMemberCfg> memberCfgMap =new HashMap<String, CourseOTSTrainMemberCfg>();
		Set<CourseOTSTrainMemberCfg>  memberCfgSet= this.getCourseOTSTrainMemberCfgSet();
		if(memberCfgSet != null) {
			for(CourseOTSTrainMemberCfg cfg : memberCfgSet) {
				memberCfgMap.put(cfg.getEmployee().getId(), cfg);
			}
		}
		return memberCfgMap;
	}
	
	
	/**
	 * 查询以故障为单位的人员信息
	 * return Map<String,HashSet<String>>  工况、故障为单位的人员信息集合
	 */
	public  Map<OTSTrainBase,HashSet<Employee>> getAllFaultsInTask(){
		Set<OTSTrainCfg> otsTrainCfgSet =this.getOtsTrainCfgSet() != null ?  this.getOtsTrainCfgSet() : new HashSet<OTSTrainCfg>();
		List<OTSTrainCfg> otsTrainCfgList =otsTrainCfgSet.stream().filter(r ->  r.getOtsTrainBase() != null && r.getOtsTrainBase().getTrainType() != null && !( r.getOtsTrainBase().getTrainType()).equals(OTSTrainBase_enum.condition)).collect(Collectors.toList());

		Comparator<OTSTrainCfg> qDataComparator=new Comparator<OTSTrainCfg>() {
			@Override
			public int compare(OTSTrainCfg o1, OTSTrainCfg o2) {

				String t1=o1.getOtsTrainBase().getTrainType().toString();
				String t2=o2.getOtsTrainBase().getTrainType().toString();
				return t1.compareTo(t2);
			}
		};
		otsTrainCfgList.sort(qDataComparator);

		Map<OTSTrainBase,HashSet<Employee>> jsonMap=new HashMap<OTSTrainBase,HashSet<Employee>>();

		for(OTSTrainCfg cfg : otsTrainCfgSet ) {

			Employee employee= cfg.getOtsTrainMemberCfg().getEmployee();

//			String empInfo  = employee.getName()+"("+employee.getCode()+")";

			OTSTrainBase otsTrainBase=cfg.getOtsTrainBase();
			
			if(otsTrainBase == null) {
				continue;
			}

			if(!jsonMap.containsKey(otsTrainBase)) {
				jsonMap.put(otsTrainBase, new HashSet<Employee>());
			} 
			jsonMap.get(otsTrainBase).add(employee);
		}
		return jsonMap;	
	}
	
	/**
	 * 查询指定人员的故障信息
	 * return Set<OTSTrainBase> 故障信息集合
	 */
	public  Set<OTSTrainBase> getAllFaultsInTask(String eid){
		Set<OTSTrainCfg> otsTrainCfgSet =this.getOtsTrainCfgSet() != null ?  this.getOtsTrainCfgSet() : new HashSet<OTSTrainCfg>();
		List<OTSTrainCfg> otsTrainCfgList =otsTrainCfgSet.stream().filter(r ->  r.getOtsTrainBase() != null && r.getOtsTrainBase().getTrainType() != null &&
				!( r.getOtsTrainBase().getTrainType()).equals(OTSTrainBase_enum.condition) &&
				r.getOtsTrainMemberCfg() != null && r.getOtsTrainMemberCfg().getEmployee().getId().equals(eid)
				).collect(Collectors.toList());

		Comparator<OTSTrainCfg> qDataComparator=new Comparator<OTSTrainCfg>() {
			@Override
			public int compare(OTSTrainCfg o1, OTSTrainCfg o2) {

				String t1=o1.getOtsTrainBase().getTrainType().toString();
				String t2=o2.getOtsTrainBase().getTrainType().toString();
				return t1.compareTo(t2);
			}
		};
		otsTrainCfgList.sort(qDataComparator);

		Set<OTSTrainBase> OTSTrainBaseList=new HashSet<OTSTrainBase>();

		for(OTSTrainCfg cfg : otsTrainCfgList ) {
			OTSTrainBaseList.add(cfg.getOtsTrainBase());
		}
		return OTSTrainBaseList;	
	}
	
	@Override
	public Double getMemberTaskScore(CourseMemberAnswer courseMemberAnswer) {
		
		Double sc=0d;
		if(courseMemberAnswer==null) {
			return 0d;
		}
		Set<CourseTaskAnswerBase>	courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
		
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {

			if(courseTaskAnswerBase.getCourseTask().equals(this)) {

				CourseOTSTrainAnswer courseExaminationAnswer	 = ((CourseOTSTrainAnswer)courseTaskAnswerBase);

				sc=  Double.parseDouble( CommonHelper.roundNoOf( courseExaminationAnswer.getCurrentScore() , 2));

				break;

			}
		}
		return sc;
	}
	
	//判断人员是否完成考试
	public boolean isMemberFinished(String eid) {
		
		boolean finished= false;
		Set<CourseOTSTrainMemberCfg> sets=this.getCourseOTSTrainMemberCfgSet();
		if(sets != null) {
			for(CourseOTSTrainMemberCfg cfg : sets) {
				if(cfg.getEmployee() != null && cfg.getEmployee().getId().equals(eid)) {
					
					if(cfg.getExamState().equals(OTSTrainLearningState_enum.overcome)) {
						finished =true;
					}
					
					break;
				}
			}
		}
		
		
		return finished;
	}
	
	 //获取任务下指定故障的人员配置集合
	public List<CourseOTSTrainMemberCfg> getAllMemberCfgByFault(OTSTrainBase  base) {
		 
		Set<CourseOTSTrainMemberCfg> otsTrainCfgSet =this.getCourseOTSTrainMemberCfgSet() != null ?  this.getCourseOTSTrainMemberCfgSet() : new HashSet<CourseOTSTrainMemberCfg>();	 
 		
		List<CourseOTSTrainMemberCfg> filterMemberCfgSet =otsTrainCfgSet.stream().filter(r ->  r.hasOTSTrainBase(base) != null ).collect(Collectors.toList());
		
		return filterMemberCfgSet;
	}
	
	
	//返回任务的答案状态
	public String getTaskAnswerStatus() {

		return "";
	}
	
	@Override
	public void sendWSMsg(BaseDaoNoGenericsImp dao, Session session,TrainWebServer trainWebServer,JSONObject obj ) {
		
		   Map<String,JSONObject> taskCourseTrainCfgSet= this.getCourseAllTrainCfgByUser();
		    
		   if(taskCourseTrainCfgSet.containsKey(obj.getString("userId"))) {
			   String IP=taskCourseTrainCfgSet.get(obj.getString("userId")).getString("ip");//用户IP
			   obj.put("remoteIP", IP);
			   
			   trainWebServer.getMediator().sendWSMsg( session, obj);
		   }		
	}
	
	//判断学员是否考试中
	public boolean isMemberExaming(CourseServer courseServer,String eid) {
		Map<String,JSONObject> taskCourseTrainCfgSet= this.getCourseAllTrainCfgByUser();

		if(taskCourseTrainCfgSet.containsKey(eid)) {
			String remoteIP=taskCourseTrainCfgSet.get(eid).getString("ip");//用户IP
			 if(StringUtils.isNotBlank(remoteIP) && courseServer.isStudentOnline(remoteIP)) {
				 return true;
			 }
		}
		return false;
	}
	
	@Override
	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao) {
		
		super.forceDelete(oSession, dao);
		List<OTSTrainAnswerReport> otsTrainAnswerReports=dao.findByHQL(oSession,"from OTSTrainAnswerReport as E where E.otsTrain.id='" +this.getId() +"'",OTSTrainAnswerReport.class);
	
		for (OTSTrainAnswerReport est : otsTrainAnswerReports) {
			est.setOtsTrain(null);
			dao.update(oSession,est);
		}
		
	}
	
	//清空人员下所有的配置信息（ip、故障）
	@Override
	public void clearMemberAllCfg(BaseDaoNoGenericsImp dao, Session session, String eid ,boolean clearIP ,boolean initExamState) {
		//判断人员配置类中是否包含指定的人员id
		Map<String, CourseOTSTrainMemberCfg>  memberCfgMap = this.getAllMemberCfgMap();
		{

			CourseOTSTrainMemberCfg newMemberCfg =memberCfgMap.get(eid);
			if(newMemberCfg != null) {
				Set<OTSTrainCfg> memberTrainCfgSet=newMemberCfg.getOtsTrainCfgSet();
				
				List<OTSTrainCfg> memberTrainCfgList =  memberTrainCfgSet != null ? (memberTrainCfgSet.stream().collect(Collectors.toList())) : new ArrayList<OTSTrainCfg>();
				
				Set<OTSTrainCfg> otsTrainCfgSet =this.getOtsTrainCfgSet();
				
				for(OTSTrainCfg otsTrainCfg : memberTrainCfgList ) {
					
					otsTrainCfg.setCourseTaskBase(null);
					otsTrainCfgSet.remove(otsTrainCfg);

					otsTrainCfg.setOtsTrainMemberCfg(null);
					memberTrainCfgSet.remove(otsTrainCfg);
					
					dao.delete(session,otsTrainCfg);						
				}
				if(clearIP) {
					newMemberCfg.setIp("");
				}
				
				if(initExamState) {
					//当前的考试状态或上一次的考试状态不是已完成，则初始化为未完成的考试状态
					if( (newMemberCfg.getExamState() != null && newMemberCfg.getExamState().equals(OTSTrainLearningState_enum.overcome)) || 
							( newMemberCfg.getLastExamState() != null && newMemberCfg.getLastExamState().equals(OTSTrainLearningState_enum.overcome))) {
						newMemberCfg.setExamState(OTSTrainLearningState_enum.overcome);
					}else {
						newMemberCfg.setExamState(OTSTrainLearningState_enum.nostart);
					}
				}
				
				dao.update(session,newMemberCfg);
				dao.update(session,this);
				
			} 

		}
    }
	
	
	public String getLastOTSRecordId(Employee employee) {
		//判断获取的成绩是否重复
		Course course =this.getOwner();
		String lastOTSExamID=null  ;//上一次的考试记录id
		CourseTaskAnswerBase perCourseTaskAnswerBase = null;
		List<CourseTaskAnswerBase>courseTaskAnsList=new ArrayList<CourseTaskAnswerBase>();
		
		CourseMemberAnswer courseMemberAnswer =	course.getAnswer(employee);
		if(courseMemberAnswer != null) {
			courseTaskAnsList.addAll(courseMemberAnswer.getCourseTaskAnswerBaseList());
			for(int i=courseTaskAnsList.size() -1 ; i >= 0; --i)
			{
				if( courseTaskAnsList.get(i).getCourseTask() != null && courseTaskAnsList.get(i).getCourseTask().getId().equals(this.getId()))
				{
					perCourseTaskAnswerBase = courseTaskAnsList.get(i);
					break;
				}
			}
			if(perCourseTaskAnswerBase != null) {
				CourseOTSTrainAnswer courseTaskAnswerBase =(CourseOTSTrainAnswer) perCourseTaskAnswerBase;				
				 JSONObject oTemp=  JSONObject.parseObject(courseTaskAnswerBase.getScoreRecord());//获取成绩记录
				 if(oTemp != null && !oTemp.isEmpty()) {
					 lastOTSExamID=oTemp.get("id") != null ? oTemp.getString("id") : null;
 				 }
			}
		}
		return lastOTSExamID;
	}
		
	
}
