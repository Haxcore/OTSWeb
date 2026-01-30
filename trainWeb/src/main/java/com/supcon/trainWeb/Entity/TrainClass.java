package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.TrainTypePublicDesc_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table
public class TrainClass extends TrainBasic {
	 
 
 
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="TrainClass_ID")
	@OrderColumn(name="TrainClassIndex")
	private List<TrainClassTask> trainClassTaskList;
	
	public TrainClass()
	{
		fixEmployee=true;
		fixEmpAdmin=true;
		fixAdmin=true;
		setCreatertime(CommonHelper.getNew());
		setState(TrainState.nopublish);
	
		setTrainClassTaskList(new ArrayList<TrainClassTask>());
		setClassOverallCommentSet(new HashSet<TrainClassOverallComment>());
 				
	}
	 
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="ownerclass_comment")
	@OrderColumn(name="ownerclass_comment_index")  
	private Set<TrainClassOverallComment> classOverallCommentSet;
	 
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree type;
	
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="uploaderID")
	private Employee employee;
	public String getStateText()
	{
		 if(getState() == TrainState.nopublish)
		 {
			 return ""+LangHelper.getMessage("4000_10")+"";
		 }
		 return ""+LangHelper.getMessage("auto_1670")+"";
	}
	@Column
	private Timestamp  creatertime;
	
	@Column
	private String name;
	@Column
	private	boolean isOpen; //是否开放加入
	@Column
	private	Timestamp startTime;
	@Column
	private	TrainState state;
	@Column
	private String wfid;
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="planid")
	private TrainPlan trainPlan;
	
	@Column
	private	String remark;
	
	@Column
	private	Timestamp endTime;
	
	@Column
	private	String goal;
	
	@Column
	private	String imgServerPath;//班级图片保存在服务器的相对路径
	
	@Column
	private	Boolean isApply; //是否正在申请中
	

	@OneToMany(fetch=FetchType.LAZY)
	@JoinColumn(name = "Examination_id")
	private List<Examination> examList;
	
	@OneToMany(fetch=FetchType.LAZY)
	@JoinColumn(name = "Course_id")
	private List<Course> courseList;
	
    @ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name = "TrainClass_Employee", joinColumns = {@JoinColumn(name = "TrainClass_id")}, inverseJoinColumns = {@JoinColumn(name = "Employee_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
	private Set<Employee> adminSet;

	@Column( nullable = true)
	private	Boolean fixEmployee; //邮件通知学员
	
	@Column( nullable = true)
	private	Boolean fixEmpAdmin; //邮件通知学员上级负责人
	
	@Column( nullable = true)
	private	Boolean fixAdmin; //邮件通知管理员
	
	@Column
	private	Boolean ispart; //是否为培训内容的部分
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyTPATableClass", nullable = true)
	private ApplyTrainPlanActiveTable trainPlanActiveTable;
    
	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}
	
	@Override
	public String getName() {
		return name;
	}
	public void setName(String name) {
		super.setCommonName(name);
		this.name = name;
	}
	public List<Examination> getExamList() {
		return examList;
	}
	public void setExamList(List<Examination> examList) {
		this.examList = examList;
	}
	public List<Course> getCourseList() {
		return courseList;
	}
	public void setCourseList(List<Course> courseList) {
		this.courseList = courseList;
	}

	public String getRemark() {
		return remark;
	}
	public String getImgServerPath() {
		return imgServerPath;
	}
	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}
	
	
	
	public Boolean getFixEmployee() {
		return fixEmployee;
	}
	public void setFixEmployee(Boolean fixEmployee) {
		this.fixEmployee = fixEmployee;
	}
	public Boolean getFixEmpAdmin() {
		return fixEmpAdmin;
	}
	public void setFixEmpAdmin(Boolean fixEmpAdmin) {
		this.fixEmpAdmin = fixEmpAdmin;
	}
	public Boolean getFixAdmin() {
		return fixAdmin;
	}
	public void setFixAdmin(Boolean fixAdmin) {
		this.fixAdmin = fixAdmin;
	}
	
	
	public Boolean getIspart() {
		return ispart;
	}

	public void setIspart(Boolean ispart) {
		this.ispart = ispart;
	}

	public double getProcess(Employee employee) {
		
		if( this.getTrainClassTaskList().size() == 0)
		{
			return 100;
		}
		double count = 0;
		for(TrainClassTask iter : this.getTrainClassTaskList())
		{
			
			if(iter.getExamination() != null)
			{
				count += iter.getExamination().getProcess(employee);
			}
			if(iter.getCourse() != null)
			{
				count += iter.getCourse().getProcess(employee);
						
			}
			
		}
		
		return (int)(count / this.getTrainClassTaskList().size()) ;
	}
	
	
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getGoal() {
		return goal;
	}
	public void setGoal(String goal) {
		this.goal = goal;
	}
	public String getWfid() {
		return wfid;
	}
	public void setWfid(String wfid) {
		this.wfid = wfid;
	}
	public CommTree getType() {
		return type;
	}
	public void setType(CommTree type) {
		this.type = type;
	}
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public Timestamp getStartTime() {
		return startTime;
	}
	public void setStartTime(Timestamp startTime) {
		this.startTime = startTime;
	}
	public Timestamp getEndTime() {
		return endTime;
	}
	public void setEndTime(Timestamp endTime) {
		this.endTime = endTime;
	}
	public Timestamp getCreatertime() {
		return creatertime;
	}
	public void setCreatertime(Timestamp creatertime) {
		this.creatertime = creatertime;
	}
	public TrainState getState() {
		return state;
	}
	public void setState(TrainState state) {
		this.state = state;
	}
	
	
	public TrainPlan getTrainPlan() {
		return trainPlan;
	}
	public void setTrainPlan(TrainPlan trainPlan) {
		this.trainPlan = trainPlan;
	}
	
	public ApplyTrainPlanActiveTable getTrainPlanActiveTable() {
		return trainPlanActiveTable;
	}

	public void setTrainPlanActiveTable(ApplyTrainPlanActiveTable trainPlanActiveTable) {
		this.trainPlanActiveTable = trainPlanActiveTable;
	}

	/**获取有效的班级任务，过滤废弃任务
	 * @return
	 */
	public List<TrainClassTask> getTrainClassTaskList() {
		if(getTrainClassTasks()!=null&&getTrainClassTasks().size()>0) {
			
			return getTrainClassTasks().stream().filter(x->x.getDeprecated()==null||!x.getDeprecated()).collect(Collectors.toList());
		}
		return trainClassTaskList;
	}
	/**获取所有课程任务
	 * @return
	 */
	public List<TrainClassTask> getTrainClassTasks() {
		return trainClassTaskList;
	}
	public void setTrainClassTaskList(List<TrainClassTask> trainClassTaskList) {
		this.trainClassTaskList = trainClassTaskList;
	}
	public Object getCourseTaskNumber() {
		// TODO Auto-generated method stub
		int nCount = 0;
		
		for(int i=0; i<this.getTrainClassTaskList().size(); i++)
		{
			if(this.getTrainClassTaskList().get(i).getCourse() != null)
			{
				nCount++;
			}
		}
		
		return nCount;
	}
	public Object getExamTaskNumber() {
		// TODO Auto-generated method stub
		int nCount = 0;
		
		for(int i=0; i<this.getTrainClassTaskList().size(); i++)
		{
			if(this.getTrainClassTaskList().get(i).getExamination() != null)
			{
				nCount++;
			}
		}
		
		return nCount;
	}
 
	
	public int getEmpCount(BaseDaoNoGenerics dao) {
		
	/*	List<TrainClassMember> eCourseMembers=this.getTrainClassMemberList().stream().filter(q->q.getEmployee()!=null).collect(Collectors.toList());
		
		int eCount=eCourseMembers.size();
		
		List<TrainClassMember> dCourseMembers=this.getTrainClassMemberList().stream().filter(q->q.getDepartment()!=null).collect(Collectors.toList());
		
		for (TrainClassMember courseMember : dCourseMembers) {
			
			Department department=courseMember.getDepartment();
			
			for (Employee employee : department.getEmployeeList()) {
				//判断部门员工是否与成员重复
				boolean isDumplicate=false;
				for (TrainClassMember e : eCourseMembers) {
					if(employee.getId().equals(e.getEmployee().getId())) {
						isDumplicate=true;
						break;
					}
				}
				if(!isDumplicate) {
					
					eCount++;
				}
			}
		}*/
		return getEmployeeMemberList(dao,true).size();
	}
	public Boolean isWithinTimeFrame() throws ParseException {
		if (this.getStartTime() != null
				&& this.getStartTime().getTime() > CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {
			
			return false;
		}
		if (this.getEndTime() != null
				&& this.getEndTime().getTime() < CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {

			return false;
		}
		return true;
		
	}
	 
	public HashMap<Department, List<Employee>> getDepartmentMemberMap(BaseDaoNoGenerics dao,Boolean isLeave){
		//返回该考试相同部门的人员集合
		try
		{
			
		
			List<Department> outDepartments=new ArrayList<>();
			HashMap<Department, List<Employee>> deMap=new HashMap<Department, List<Employee>>();
			for (Employee employee : getEmployeeMemberList(dao,isLeave)) {
				//if(!getDepartment().contains(employee.getDepartment())) {
					if(outDepartments.contains(employee.getDepartment())){
						deMap.get(employee.getDepartment()).add(employee);
					}else {
						List<Employee> emp=new ArrayList<Employee>();
						emp.add(employee);
						deMap.put(employee.getDepartment(),emp);
						outDepartments.add(employee.getDepartment());
					}
					
				//}
			}
			return deMap;
		}
		catch(Exception e)
		{
			 int a;
			 a = 0;
			 return null;
					 
			
		}
		
		
	}

	public boolean isOpen() {
		return isOpen;
	}

	public void setOpen(boolean isOpen) {
		this.isOpen = isOpen;
	}

	public boolean isPublish() {
		// TODO Auto-generated method stub
		return  this.getState() == TrainState.publish;
	}
	
	public Boolean getIsApply() {
		return isApply;
	}

	public void setIsApply(Boolean isApply) {
		this.isApply = isApply;
	}
	

	public Set<TrainClassOverallComment> getClassOverallCommentSet() {
		return classOverallCommentSet;
	}

	public void setClassOverallCommentSet(Set<TrainClassOverallComment> classOverallCommentSet) {
		this.classOverallCommentSet = classOverallCommentSet;
	}

	/**查询是否该成员对象是否已经参与班级任务
	 * @param member
	 * @return
	 */
	public boolean hasAnswers(TrainClassMember member) {
		boolean hasAnswer=false;
		List<Employee> employees=member.getEmployeeList();
		for (TrainClassTask trainClassTask : this.getTrainClassTaskList()) {
			
			if(trainClassTask.getCourse()!=null) {
				for (Employee employee : employees) {
					if(trainClassTask.getCourse().getAnswer(employee)!=null) {
						hasAnswer=true;
						break;
					}
				}
				
			}else {
				for (Employee employee : employees) {
					if(trainClassTask.getExamination().hasExaminate(employee)) {
						hasAnswer=true;
						break;
					}
				}
			}
		}
		return hasAnswer;
	}
	@Override
	public boolean updateTrainHistory(TrainHistoryReportItem tt,Employee e) {
		return false;
	}
	@Override
	public void forceDelete(Session oSession,BaseDaoNoGenericsImp dao, IMediator iMediator) {
		
		TrainPlan tp=this.getTrainPlan();
		if(tp!= null){
			tp.getTrainClassSet().remove(this);
			dao.update(oSession,tp);
		}
		
		if(this.getTrainPlanActiveTable() != null){//关联 培训计划申请实施表
			//删除实施表
			this.getTrainPlanActiveTable().getTrainClassList().remove(this);
			this.setTrainPlanActiveTable(null);
		}
		
		for (TrainClassTask task : this.trainClassTaskList) {
			
			task.deleteReference(oSession,dao,iMediator);
		}
		List<ApplyAddTrainClass> applys=dao.findByHQL(oSession,"from ApplyAddTrainClass where trainClass.id=?0", ApplyAddTrainClass.class, this.getId());
		for (ApplyAddTrainClass apply : applys) {
			
			iMediator.deleteWorkFlow(oSession,apply.getId());
			apply.setTrainClass(null);
			dao.delete(oSession, apply);
		}
		dao.delete(oSession,this);	
	}
	
	@Override
	public void setPubState(boolean _publiState) {
		
		super.setPubState(_publiState);
		setState(_publiState?TrainState.publish:TrainState.nopublish);
	}
	@Override
	public boolean getPubState() {
		
		return getState().equals(TrainState.publish);
	}
	
	public TrainClass getClone(Session session,BaseDaoNoGenerics baseDaoNoGenerics) throws CloneNotSupportedException {
		
		TrainClass e=(TrainClass)super.clone();
		e.setCreatertime(new Timestamp(System.currentTimeMillis()));
		e.setId(UUID.randomUUID().toString());

		e.setCourseList(new ArrayList<>());
		e.setExamList(new ArrayList<>());
 		e.setAdminSet(new HashSet<>());
 		
		//班级人员
		e.setCourseMemberList(new ArrayList<>());
		 
		//班级任务
		e.setTrainClassTaskList(new ArrayList<>());
		
		e.setHandlers(new HashSet<Employee>());
		
		e.setClassOverallCommentSet(new HashSet<TrainClassOverallComment>());
		
		e.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		
		e.setMedalSet(new HashSet<TrainingMedal>());
		e.setCertSet(new HashSet<TrainingCert>());

		baseDaoNoGenerics.save(session, e);
		
 		//复制考试任务
		for (TrainClassTask courseTaskBase : getTrainClassTaskList()) {
			
			TrainClassTask c_courseTaskBase=courseTaskBase.clone();//复制班级任务		 
			
			c_courseTaskBase.setTrainClass(e);
			
			baseDaoNoGenerics.save(session, c_courseTaskBase);
			
			e.getTrainClassTasks().add(c_courseTaskBase);
			
		}
		
		//复制证书和勋章
		if(this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				e.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				e.getMedalSet().add(medal);
			}
		}

		return e;
	}

	@Override
	public TrainClass copy(Session session,BaseDaoNoGenerics dao,Boolean copyMember) throws Exception {
		
		TrainClass c_course=getClone(session,  dao);
		c_course.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );
 		c_course.setIsClose(false);
 		c_course.setPubState(false);
		c_course.setCreatertime( new Timestamp(System.currentTimeMillis()));
		
		c_course.setEmployee(dao.findById(session,GlobalInfo.getUserInfo(),Employee.class));
		
		c_course.setTrainPlanActiveTable(null);		
		dao.save(session,c_course);

		
		
		if(c_course.getImgServerPath() != null && !c_course.getImgServerPath().trim().isEmpty()){
			//复制图像文件，防止两个对象共用一个文件
			String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_course.getImgServerPath()));
			if(!newPath.isEmpty()){
				c_course.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, c_course.getImgServerPath());
			}else{
				c_course.setImgServerPath(null);
			}
		}
		
		c_course.setCourseMemberList(new ArrayList<>());
		
		//复制人员
		if(copyMember) {

			for (MemberBasic courseMember : this.getCourseMemberAllList()) {
				 if(courseMember == null)
				 {
					 continue;
				 }
				TrainClassMember member = (TrainClassMember)   courseMember.getCopy();
				member.setOwner(c_course);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				c_course.getCourseMemberAllList().add(member);
				dao.save(session,member);
			}
		}
		
		//复制权限管理员
		for (Employee employee : getAdminSet()) {
			
			c_course.getAdminSet().add(employee);
		}
		 		 
		//复制班级任务--不复制废弃任务
		for(TrainClassTask courseTaskbase : this.getTrainClassTaskList())
		{
			
			for(TrainClassTask c_task : c_course.getTrainClassTaskList())
			{
				if(c_task.getCloneId() != null && c_task.getCloneId().equals(courseTaskbase.getId())) {
					
					if(courseTaskbase.getTaskType() == 0)//班级任务
					{
						Course c_copy = courseTaskbase.getCourse().copy(session, dao, copyMember);
						c_copy.setOwnerTrainClass(c_course);
						c_task.setCourse(c_copy);	
						
					}
					if(courseTaskbase.getTaskType() == 1)//考试任务
					{
						Examination c_copy = courseTaskbase.getExamination().copy(session, dao, copyMember);
						c_copy.setOwnerTrainClass(c_course);
						c_task.setExamination(c_copy);	
					}
					
					break;
				}
			}
			
		}
		
		c_course.setCode(   GlobleCodeMsg.getInstance().getMaxTrainClassStr(dao,session) );
		
		return c_course;
	}
	
	
	public void Update(HttpServletRequest request,MultipartFile fromFile, BaseDaoNoGenericsImp dao)
	{
		TrainClass trainclass = this;
	
		if (request.getParameter("hidden") != null  && request.getParameter("hidden").equals("1")) {//是否隐藏该班级
			trainclass.setIsApply(true);
			trainclass.setState(TrainState.nopublish);
		}
		
		trainclass.setName(request.getParameter("name"));
		trainclass.setRemark(request.getParameter("remark"));
		trainclass.setGoal(request.getParameter("goal"));
		trainclass.setOpen(request.getParameter("isopen").toString().equals("1"));
		trainclass.setWfid(request.getParameter("wfid"));
		trainclass.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		trainclass.setType(dao.findById((String) request.getParameter("typeid"), CommTree.class));

		if (request.getParameter("starttime") != null &&!request.getParameter("starttime").isEmpty()) {
			try {
				trainclass.setStartTime(
						CommonHelper.PaserToTimestammp((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block
			}
		}else {
			trainclass.setStartTime(null);
		}
		if (request.getParameter("endtime") != null&&!request.getParameter("endtime").isEmpty()) {
			try {
				trainclass.setEndTime(
						CommonHelper.PaserToTimestammp((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
			}
		}else {
			trainclass.setEndTime(null);
		}
		
 		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(trainclass.getImgServerPath() != null && !trainclass.getImgServerPath().isEmpty()){
					DistributionBaseMgr.deleteFile(trainclass.getImgServerPath());
				}	
				trainclass.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		if(request.getParameter("planid") != null && !request.getParameter("planid").isEmpty())
		{
			if(request.getParameter("id") == null || request.getParameter("id").isEmpty())//添加班级
			{
				dao.save(trainclass);
				TrainPlan tp=dao.findById(request.getParameter("planid"), TrainPlan.class);
				trainclass.setTrainPlan(tp);
				tp.getTrainClassSet().add(trainclass);
				dao.update(tp);
			}else{//编辑班级
				if(trainclass.getTrainPlan() == null){
					TrainPlan tp=dao.findById(request.getParameter("planid"), TrainPlan.class);
					trainclass.setTrainPlan(tp);
					
					tp.getTrainClassSet().add(trainclass);
					dao.update(tp);
				}else{
					TrainPlan tp=trainclass.getTrainPlan();
					tp.getTrainClassSet().remove(trainclass);	
					dao.update(tp);
					TrainPlan tp2=dao.findById(request.getParameter("planid"), TrainPlan.class);
					trainclass.setTrainPlan(tp2);
					dao.update(trainclass);
					tp2.getTrainClassSet().add(trainclass);
					dao.update(tp2);
				}
			}
		}

		if(request.getParameter("fixEmployee") != null){
			trainclass.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if(request.getParameter("fixEmpAdmin") != null){
			trainclass.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if(request.getParameter("fixAdmin") != null){
			trainclass.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}   
	 
	}
	
	
	

	public JSONObject getJSONData() {
		JSONObject cJSON=new JSONObject();
		cJSON.put("code", this.getCode());
		cJSON.put("name", this.getName());
		cJSON.put("isOpen", this.isOpen());
		cJSON.put("commonName",this.getCommonName());
		cJSON.put("typeid",this.getType().getId());
		cJSON.put("type",this.getType().getName());
		cJSON.put("startTime", this.getStartTimeTamp()!=null?this.getStartTimeTamp():(this.getStartTime() != null ? this.getStartTime()  : ""));
		cJSON.put("endTime",this.getEndTimeTamp()!=null?this.getEndTimeTamp():(this.getEndTime() != null ? this.getEndTime() : ""));
		cJSON.put("trainPlanid",this.getTrainPlan()!=null?this.getTrainPlan().getId():"");
		cJSON.put("trainPlan",this.getTrainPlan()!=null?this.getTrainPlan().getName():"");
		return cJSON;
	}

	public void publishReminder(BaseDaoNoGenericsImp dao, Session oSession) {


		JSONObject courseDescObj=new JSONObject();
		courseDescObj.put("code", this.getCode());
		courseDescObj.put("name", this.getName());
		courseDescObj.put("createTime",this.getCreatertime()!=null ?this.getCreatertime().toString():"");

		courseDescObj.put("startTime", this.getStartTime()!=null?CommonHelper.formatData(this.getStartTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("endTime", this.getEndTime()!=null?CommonHelper.formatData(this.getEndTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("publisher",GlobalInfo.getUserName());
		courseDescObj.put("publishTime",CommonHelper.getNew().toString());
		courseDescObj.put("remark", this.getRemark());


		//班级内的所有学员邮箱
		//部门人数+人员，去除重复人员
		List<Employee> courseMemberList=this.getEmployeeMemberList(oSession,dao,true);
		Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		    

		//发送邮件到班级的管理员（包括班级创建人）
		Set<Employee> courseAdmin=new HashSet<Employee>();
		courseAdmin.add(this.getEmployee());//班级创建人
		for(Employee emp:this.getAdminSet()){//班级管理员
			courseAdmin.add(emp);
		}
		Set<String> sCourseAdminAddress=new HashSet<String>();
		for(Employee employee: courseAdmin){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sCourseAdminAddress.add(employee.getEmail());
			}
		}

		//班级管理员
		if(sCourseAdminAddress.size() >0 && this.getFixAdmin()!=null  && this.getFixAdmin() ){			
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sCourseAdminAddress, LangHelper.getMessage("z_0419"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_trainClass));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		Map<Department,Set<Employee>> depEmpMap = new HashMap<Department,Set<Employee>>();//班级下不同部门对应的学员集合

		//向所有学员发送邮件
		Set<String> sAddress=new HashSet<String>();
		for(Employee employee: employeeSet){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sAddress.add(employee.getEmail());
			}
			//发送邮件到班级的学员的上级
			if(depEmpMap.containsKey(employee.getDepartment())){
				Set<Employee> empSet=(Set<Employee>) depEmpMap.get(employee.getDepartment());
				empSet.add(employee);
				depEmpMap.put(employee.getDepartment(), empSet);
			}else{
				Set<Employee> eSet =new HashSet<Employee>();
				eSet.add(employee);
				depEmpMap.put(employee.getDepartment(),eSet);
			}
		}

		//班级学员
		if(sAddress.size() >0 && this.getFixEmployee()!=null  && this.getFixEmployee()){

			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sAddress, LangHelper.getMessage("z_0420"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_trainClass));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

		//遍历部门学员学员map
		Set<String> sDepAdminAddress=new HashSet<String>();//部门管理员邮箱地址
		for(Department dep : (Set<Department>)depEmpMap.keySet()){
			sDepAdminAddress=new HashSet<String>();
			List<Employee> depAdmin=dep.getPrimaryEmployee(oSession,(BaseDaoNoGenericsImp)dao); 
			for(Employee employee: depAdmin){
				if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
					sDepAdminAddress.add(employee.getEmail());
				}
			}
		}

			//班级上级部门
		if(sDepAdminAddress.size() >0  && this.getFixEmpAdmin()!=null && this.getFixEmpAdmin()){
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sDepAdminAddress, LangHelper.getMessage("z_0421"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_trainClass));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		
	}
	
	@Override
	public JSONObject getSourceJSON(){

		JSONObject ret = new JSONObject();
		ret.put("sourceType", "5");
		ret.put("sourceId", this.getId());
		ret.put("sourceName", this.getName());
		ret.put("sourceCode", this.getCode());
		return ret;
	}
	
	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.TrainClass;
	}
	
	public boolean isCompleted(Employee employee) {

		if( this.getTrainClassTaskList().size() == 0)
		{
			return false;
		}

		for(TrainClassTask iter : this.getTrainClassTaskList())
		{

			if(iter.getExamination() != null)
			{
				if(!iter.getExamination().isPass_Employee(employee)){
					return false;
				}
			}
			if(iter.getCourse() != null)
			{
				if(!iter.getCourse().isCompleteCredit(employee)){
					return false;
				}

			}

		}

		return true;
	}

	@Override
	public Boolean hasCompleted(Session session, BaseDaoNoGenerics dao, Employee emp){
		return isCompleted(emp);
	}
	
}
