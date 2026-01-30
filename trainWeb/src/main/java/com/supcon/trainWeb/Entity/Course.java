package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.TrainTypePublicDesc_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.JavaOpenfireUtil;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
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
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
 

@Entity
@Table
public class Course extends TrainBasic{
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="Course_id")
	private CourseReportItem courseReportItem;//考试成绩报表
	
	@Column
	private Boolean isflowTaskOrder;
	@Override	
	public Boolean getIsClose() { 
		if(this.isPart())
		{
			if(this.getOwnerTrainClass() != null)
			{
				return this.getOwnerTrainClass().getIsClose();
			}
		}
		
		return super.getIsClose();
	}

	/*
	 * canCovered：
	 * null :重复的编码给出提示。
	 * 1：重复的编码覆盖。return 0
	 * 0：重复的编码不覆盖。return 0
	 * */
	public int addQuestionForQuestionList(Question question, Boolean canCovered, BaseDaoNoGenericsImp dao)
	{
		for(Question iter : this.getQuestionList())
		{
			if(iter.getCode().equals(question.getCode()))
			{
				if(canCovered == null) {
					return 1;
				}else if(canCovered) {//覆盖
					iter.forceDelete(null,dao);
					this.getQuestionList().remove(iter);
					dao.delete(iter);
					break;
				}else{//不覆盖
					return 0;
				}
			}
		}
		this.getQuestionList().add(question);
		return 0;
	}
	
	/*
	 * canCovered：
	 * null :重复的编码给出提示。
	 * 1：重复的编码覆盖。return 0
	 * 0：重复的编码不覆盖。return 0
	 * */
	public int addQuestionForQuestionnaireQuestionList(Question question, Boolean canCovered, BaseDaoNoGenericsImp dao)
	{
		for(Question iter : this.getQuestionnaireQuestionList())
		{
			if(iter.getQuestionType().equals(Question_Enum.QuestionBlock.toString()))
			{
				continue;
			}
			if(iter.getCode().equals(question.getCode()))
			{
				if(canCovered == null) {
					return 1;
				}else if(canCovered) {//覆盖
					iter.forceDelete(null,dao);
					this.getQuestionnaireQuestionList().remove(iter);
					dao.delete(iter);
					break;
				}else{//不覆盖
					return 0;
				}
			}
		}
		question.setQIndex(this.getQuestionnaireQuestionList().size());
		this.getQuestionnaireQuestionList().add(question);
		return 0;
	}
	@Override
	public void Update(HttpServletRequest request,MultipartFile fromFile, BaseDaoNoGenericsImp dao)
	{
		Course	course = this;
		
		if (request.getParameter("hidden") != null  && request.getParameter("hidden").equals("1")) {//是否隐藏该课程
			course.setPart(true);
			course.setState(TrainState.nopublish);
		}
		
		course.setName(request.getParameter("name"));

		
		course.setRemark(request.getParameter("remark"));
		course.setGoal(request.getParameter("goal"));
		course.isOpen = request.getParameter("isopen").toString().equals("1");
		course.setIsCommon(request.getParameter("isCommon") != null &&  request.getParameter("isCommon").toString().equals("1"));
		course.setWfid(request.getParameter("wfid"));
		course.setIsflowTaskOrder(request.getParameter("isflowTaskOrder") != null && request.getParameter("isflowTaskOrder").equals("1"));
		course.setCoursePerHour(request.getParameter("coursePerHour") != null ? Integer.valueOf(request.getParameter("coursePerHour").toString()) : Integer.valueOf(45));
		if (StringUtils.isNotBlank(request.getParameter("directDeal"))) {
			Set<Employee> handlerSet = new HashSet<>();
			JSONArray handlerArray = JSONArray.parseArray(request.getParameter("directDeal"));
			if (!handlerArray.isEmpty()) {
				for (int i = 0; i < handlerArray.size(); i++) {
					JSONObject handler = handlerArray.getJSONObject(i);
					Employee employee = dao.findById(handler.getString("id"), Employee.class);
					handlerSet.add(employee);
				}
			}
			course.setHandlers(handlerSet);
		}
		if (request.getParameter("score") != null  && !request.getParameter("score").trim().isEmpty()) {
			try {
				course.setScore(Double.parseDouble(request.getParameter("score")));
			} catch (Exception e) {

			}
		}else{
			course.setScore(0);//赋值为0
		}

		 
		course.setEmployee(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
		course.setType(dao.findById(  request.getParameter("typeid") , CommTree.class));

		if (request.getParameter("starttime") != null && !request.getParameter("starttime").trim().isEmpty()) {
			try {
				course.setStartTime(CommonHelper.Paser((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block

			}
		}else{
			course.setStartTime(null);
		}
		
		if (request.getParameter("endtime") != null &&!request.getParameter("endtime").trim().isEmpty()){
			try {
				course.setEndTime(CommonHelper.Paser((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
			}

		}else{
			course.setEndTime(null);
		}
		// questionnaire.setType(Questionnaire_enum.视频);

		// questionnaire.setSavePath(request.getParameter("url"));
		
		
		/*if (request.getParameter("headpath") != null && !request.getParameter("headpath").toString().trim().isEmpty()) {
			//将图像文件复制到指定目录下
			String temp=request.getParameter("headpath").toString().trim();
			File source=DistributionBaseMgr.download(temp);//源文件在临时目录的路径
			File destDir=DistributionBaseMgr.download(FileDirectory_Enum.uploadTrainHeadPath.toString());//目标文件目录
			String filePath="";
			try {
					filePath=CommonHelper.copyFile(source,destDir.getPath());	
                    course.setImgServerPath(filePath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));			
			} catch (IOException e) {
			}		 			 
		}*/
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
				if(course.getImgServerPath() != null && !course.getImgServerPath().isEmpty()){
				  	File sourceFile=new File(DistributionBaseMgr.download("").getPath(),course.getImgServerPath());
					if(sourceFile.exists()){
						sourceFile.delete();
					}
				}
				course.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		if(request.getParameter("planid") != null && !request.getParameter("planid").isEmpty())
		{
			dao.save(course);
			TrainPlan tp=dao.findById(request.getParameter("planid"), TrainPlan.class);
			course.setTrainPlan(tp);
			tp.getCourseSet().add(course);
			dao.update(tp);
		}
		
		if (request.getParameter("lecturerids") != null) {
			String[] jsonArray=request.getParameter("lecturerids").split("##");
			course.setLecturerList(new ArrayList<Lecturer>());
			List<Lecturer> lecturerList=course.getLecturerList();
			for (int i = 0; i < jsonArray.length; i++) {
				if(jsonArray[i].isEmpty())
				{
					continue;
				}
				String id=jsonArray[i];
				Lecturer lecturer=dao.findById(id,Lecturer.class);
				if(lecturer==null) {
					continue;
				}
				lecturerList.add(lecturer);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
				dao.save(course);
				lecturer.getCourseList().add(course);
				dao.update(lecturer);
			}
		}
	}
	
	public String getStateText()
	{
		 if(state == TrainState.nopublish)
		 {
			 return "0";
		 }
		 return "1";
	}
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CourseID")
	private List<CourseMemberAnswer>  courseMemberAnswerList;
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY,mappedBy = "course")
	@OrderColumn(name="CourseIndex")  
	private Set<CourseTaskQuestion>  courseTaskQuestionList;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY,mappedBy = "course")
 	@OrderColumn(name="CourseIndex")  
	private Set<CourseTaskMark>  courseTaskMarkList;
	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="Course_Lecturer" )
	private List<Lecturer> lecturerList;
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CourseID")
	@OrderColumn(name="CourseIndex")  
	private List<Questionnaire>  courseQuestionnaireList;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="ownercourse")
	@OrderColumn(name="CourseIndex")  
	private List<CourseTaskComment>  courseTaskCommentList;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="ownercourse_comment")
	@OrderColumn(name="ownercourse_comment_index")  
	private Set<CourseOverallComment>  courseOverallCommentSet;
	
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "panocourseid")
	@OrderColumn(name = "panocourseindex")  
	private Set<PanoramicTrain> panoramicTrainSet;
	
	private Boolean isTemplate;
	
	@Column
	private	Boolean isCommon; //是否公开显示，是（不管有无课程管理权限都显示），否（有课程管理权限才显示）
	
	public Course()
	{
		this.setCoursePerHour(45);
		setIsflowTaskOrder(false);
		isTemplate = false;
		isPart = false;
		fixEmployee=true;
		fixEmpAdmin=true;
		fixAdmin=true;
		state = TrainState.nopublish;
		setId(UUID.randomUUID().toString());
		createTime = new Timestamp(System.currentTimeMillis());
		 
		setCourseMemberAnswerList(new ArrayList<CourseMemberAnswer>());  
		courseTaskQuestionList = new HashSet<CourseTaskQuestion>();
		setCourseTaskMarkList(new HashSet<CourseTaskMark>());
		setQuestionList(new ArrayList<Question>());
		setLecturerList(new ArrayList<Lecturer>());
		questionnaireQuestionList = new ArrayList<Question>() ;
		setCourseQuestionnaireList(new ArrayList<Questionnaire>()) ;
		setCourseTaskCommentList(new ArrayList<CourseTaskComment>());
		setCourseOverallCommentSet(new HashSet<CourseOverallComment>());
		setHistoryVession(new ArrayList<Course>());
		setPanoramicTrainSet(new HashSet<PanoramicTrain>());
 	}
	 
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="course_ID")
	@OrderColumn(name="courseIndex")
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	private List<CourseTaskBase> courseTaskBaseList;
	
	private String name;
 

	@Version
	private int version;
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree type;
	
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="uploaderID")
	private Employee employee;
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private	java.util.Date startTime;

	@Column
	private	boolean isPart; //是否是其它项目的一部分
	
	@Column( nullable = true)
	private	Boolean fixEmployee; //邮件通知学员
	
	@Column( nullable = true)
	private	Boolean fixEmpAdmin; //邮件通知学员上级负责人
	
	@Column( nullable = true)
	private	Boolean fixAdmin; //邮件通知管理员
	
	
	@Column
	
	private	double score;
	@Column
	private String wfid;
	
	@Column
	private	String remark;
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private	java.util.Date endTime;
	
	@Column
	private	String goal;
	
	
	@Column
	public	boolean isOpen; //是否开放加入
	
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ownerTrainClass")
	private TrainClass ownerTrainClass;//所属考级
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="ownerTrainClassTask")
	private TrainClassTask ownerTrainClassTask;//所属考级任务
	
	public TrainClassTask getOwnerTrainClassTask() {
		return ownerTrainClassTask;
	}

	public void setOwnerTrainClassTask(TrainClassTask ownerTrainClassTask) {
		this.ownerTrainClassTask = ownerTrainClassTask;
	}

	public TrainClass getOwnerTrainClass() {
		return ownerTrainClass;
	}

	public void setOwnerTrainClass(TrainClass ownerTrainClass) {
		this.ownerTrainClass = ownerTrainClass;
	}

	public boolean isPublish()
	{
		if(this.isPart())
		{
			if(this.getOwnerTrainClass() != null)
			{
				return   this.getOwnerTrainClass().isPublish();
			}
		}
		return this.getState() == TrainState.publish;
	}
	public boolean isOpen() {
	
		return isOpen;
	}

	public void setOpen(boolean isOpen) {
		this.isOpen = isOpen;
	}
	@Column
	private	String imgServerPath;//课程图片保存在服务器的相对路径
	
	@Column(name="createTime"  )
	private	Timestamp createTime;
	 
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="planid")
	private TrainPlan trainPlan;
	
	/*@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="impPlanid")
	private ImplementPlan trainImplementPlan;*/
	
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="Course_id")
	@OrderColumn(name="CourseIndex") 
	private List<Question> questionList;
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CourseQuestionnaire_ID")
	@OrderColumn(name="CourseQuestionnaireIndex")
	private List<Question> questionnaireQuestionList;
	
	
	
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="course_id")
	@OrderColumn(name="CourseexaminationPapersIndex")
	private List<ExaminationPaper> examinationPapers;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyLECTable", nullable = true)
	private TableBasic table;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ApplyTrainPlanActiveTable", nullable = true)
	private ApplyTrainPlanActiveTable trainPlanActiveTable;

	public ApplyTrainPlanActiveTable getTrainPlanActiveTable() {
		return trainPlanActiveTable;
	}
	public void setTrainPlanActiveTable(ApplyTrainPlanActiveTable trainPlanActiveTable) {
		this.trainPlanActiveTable = trainPlanActiveTable;
	}
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="historyVessionIndexcourse_id")
	@OrderColumn(name="historyVessionIndex")
	private List<Course> historyVession;
	
	@ManyToOne(fetch = FetchType.LAZY)
	private Course parent;
	
	@Column
	private Integer vessionTag;
	
	@Column
	private Integer coursePerHour; //课时分钟数
	
	public Integer getVessionTag() {
		if(vessionTag==null)
		{
			return 0;
		}
		return vessionTag;
	}
	public void setVessionTag(Integer vessionTag) {
		this.vessionTag = vessionTag;
	}
	public List<Course> getHistoryVession() {
		return historyVession;
	}
	public void setHistoryVession(List<Course> historyVession) {
		this.historyVession = historyVession;
	}
	public Course getParent() {
		return parent;
	}
	public void setParent(Course parent) {
		this.parent = parent;
	}
	public TableBasic getTable() {
		return table;
	}

	public void setTable(TableBasic table) {
		this.table = table;
	}

	public List<ExaminationPaper> getExaminationPapers() {
		return examinationPapers;
	}
	public void setExaminationPapers(List<ExaminationPaper> examinationPapers) {
		this.examinationPapers = examinationPapers;
	}
	
	@Override
	public List<Question> getQuestionList() {
		return questionList;
	}

	public List<Question> getQuestionTempList(RedisListUtil redisListUtil) {

		List<String> strQuestionList = getQuestionList(redisListUtil);
		List<Question> questionList = new ArrayList<Question>();
		for (String iter : strQuestionList) {
			JSONObject temp = JSON.parseObject(iter);

			questionList.add(Question.createFromJsonData(temp));

		}
		return questionList;

	}

	public List<String> getQuestionList(RedisListUtil redisListUtil) {

		String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Course.class.getSimpleName(),
				this.getId() + "_querygetQuestionList");

		redisListUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Course.class.getSimpleName(),
				this.getId() + "_getQuestionList"), key);

		return redisListUtil.get(key, (dao) -> {

			List<String> list = new ArrayList<String>();

			for (Question iter : questionList) {

				list.add(iter.getJsonData().toJSONString());

			}

			return list;

		});

	}
	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}
	@Override
	public String getName() {
		return name;
	}
	public void setName(String name) {
		super.setCommonName(name);
		this.name = name;
	}
	 
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public Timestamp getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}
	@Override
	public CommTree getType() {
		return type;
	}
	public void setType(CommTree type) {
		this.type = type;
	}


	public java.util.Date getStartTime() {
		if(super.getStartTimeTamp()!=null) {
			return super.getStartTimeTamp();
		}
		return startTime;
	}
	
    @ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="Course_Employee",joinColumns={@JoinColumn(name="Course_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;

	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}

	public java.util.Date getEndTime() {
		if(super.getEndTimeTamp()!=null) {
			return super.getEndTimeTamp();
		}
		return endTime;
	}
	public void setEndTime(java.util.Date date) {
		this.setEndTimeTamp(date);
		this.endTime =  date;
	}
	public void setStartTime(java.util.Date date) {
		this.setStartTimeTamp(date);
		this.startTime =  date;
	}


	public TrainState getState() {
		return state;
	}


	public void setState(TrainState state) {
		this.state = state;
	}
	@Column
	private	TrainState state;
	
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

 

	
	 

	
	public List<CourseTaskBase> getCourseTaskBaseList() {
		return courseTaskBaseList;
	}
	public int getCourseTaskBaseNoBlockSize() {
		int nCount = 0;
		for(CourseTaskBase iter : courseTaskBaseList)
		{
			if(iter!=null&&!iter.getType().equals("taskblock"))
			{
				nCount++;
			}
		}
		return nCount;
	}
	public int getCourseTaskBaseMustDoneSize() {
		int nCount = 0;
		for(CourseTaskBase iter : courseTaskBaseList)
		{
			if(iter!=null&&iter.getMustDone())
			{
				nCount++;
			}
		}
		return nCount;
	}

	public void setCourseTaskBaseList(List<CourseTaskBase> courseTaskBaseList) {
		this.courseTaskBaseList = courseTaskBaseList;
	}

	public String getGoal() {
		return goal;
	}

	public void setGoal(String goal) {
		this.goal = goal;
	}
	
	public CourseMemberAnswer getAnswer(Employee oEmployee) {
		return getAnswer(oEmployee,true);
	}
	public CourseMemberAnswer getAnswer(Employee oEmployee,boolean isLimit) {
		// TODO Auto-generated method stub
		for(int i=0; i<this.getCourseMemberAnswerList().size(); ++i)
		{
			if(this.getCourseMemberAnswerList().get(i).getEmployee() != null 
					&& this.getCourseMemberAnswerList().get(i).getEmployee().getId().equals(oEmployee.getId()))
			{
				if(isLimit&&!this.getCourseMemberAnswerList().get(i).getValidate()) {
					continue;
				}
				return this.getCourseMemberAnswerList().get(i);
			}
		}
		return null;
	}
	public CourseMemberAnswer getAnswerNoLimit(Employee oEmployee) {
		
		return getAnswer(oEmployee,false);
	}
	public List<CourseMemberAnswer> getCourseMemberAnswerList() {
		return courseMemberAnswerList;
	}
	public void setCourseMemberAnswerList(List<CourseMemberAnswer> courseMemberAnswerList) {
		this.courseMemberAnswerList = courseMemberAnswerList;
	}
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}
	public Set<CourseTaskQuestion> getCourseTaskQuestionList() {
		return courseTaskQuestionList;
	}
	public void setCourseTaskQuestionList(Set<CourseTaskQuestion> courseTaskQuestionList) {
		this.courseTaskQuestionList = courseTaskQuestionList;
	}
	public Set<CourseTaskMark> getCourseTaskMarkList() {
		return courseTaskMarkList;
	}
	public void setCourseTaskMarkList(Set<CourseTaskMark> courseTaskMarkList) {
		this.courseTaskMarkList = courseTaskMarkList;
	}
	public List<CourseTaskComment> getCourseTaskCommentList() {
		return courseTaskCommentList;
	}
	public void setCourseTaskCommentList(List<CourseTaskComment> courseTaskCommentList) {
		this.courseTaskCommentList = courseTaskCommentList;
	}
	
	public Set<CourseOverallComment> getCourseOverallCommentSet() {
		return courseOverallCommentSet;
	}

	public void setCourseOverallCommentSet(Set<CourseOverallComment> courseOverallCommentSet) {
		this.courseOverallCommentSet = courseOverallCommentSet;
	}

	public String getWfid() {
		return wfid;
	}
	public void setWfid(String wfid) {
		this.wfid = wfid;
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
	 
	public Boolean getIsCommon() {
		return isCommon;
	}

	public void setIsCommon(Boolean isCommon) {
		this.isCommon = isCommon;
	}	
	
	public Set<PanoramicTrain> getPanoramicTrainSet() {
		return panoramicTrainSet;
	}

	public void setPanoramicTrainSet(Set<PanoramicTrain> panoramicTrainSet) {
		this.panoramicTrainSet = panoramicTrainSet;
	}

	public Course getClone(Session session,BaseDaoNoGenerics baseDaoNoGenerics) throws CloneNotSupportedException {
		Course e=(Course)super.clone();
		e.setCreateTime(new Timestamp(System.currentTimeMillis()));
		e.setId(UUID.randomUUID().toString());
		//复制试卷
		e.setExaminationPapers(new ArrayList<>());
		for (ExaminationPaper ePaper : examinationPapers) {

			ExaminationPaper c_paper=ePaper.getClone(session,  baseDaoNoGenerics);
			c_paper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(baseDaoNoGenerics, session));			
			e.getExaminationPapers().add(c_paper);
		}

		e.setQuestionList(new ArrayList<>());
		e.setCourseMemberAnswerList(new ArrayList<>());
		e.setAdminSet(new HashSet<>());
		//课程人员
		e.setCourseMemberList(new ArrayList<>());
		 		
		e.setCourseOverallCommentSet(new HashSet<CourseOverallComment>());
		
		e.setCourseQuestionnaireList(new ArrayList<Questionnaire>());
		
		e.setCourseTaskQuestionList(new HashSet<CourseTaskQuestion>());	
 		e.setCourseTaskMarkList(new HashSet<CourseTaskMark>());
 		e.setQuestionList(new ArrayList<Question>());
 		e.setLecturerList(new ArrayList<Lecturer>());
 		e.setQuestionnaireQuestionList( new ArrayList<Question>() );		
 		e.setCourseTaskCommentList(new ArrayList<CourseTaskComment>());
 		e.setHistoryVession(new ArrayList<Course>());
  		
		e.setCourseTaskBaseList(new ArrayList<>());
		e.setPanoramicTrainSet(new HashSet<PanoramicTrain>());
		e.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		e.setHandlers(new HashSet<Employee>());
        e.setStudyGRTask(null);
    	e.setMedalSet(new HashSet<TrainingMedal>());
		e.setCertSet(new HashSet<TrainingCert>());

		baseDaoNoGenerics.save(session, e);
		Map<CourseTaskBase,CourseTaskBase> ctMap=new HashMap<CourseTaskBase, CourseTaskBase>();
		//复制课程任务
		for (CourseTaskBase courseTaskBase :courseTaskBaseList) {
			CourseTaskBase c_courseTaskBase=courseTaskBase.clone();//考试课件等任务
			
			c_courseTaskBase.setOwner(e);
			baseDaoNoGenerics.save(session, c_courseTaskBase);
			if(courseTaskBase.getType().equals("examinationtask")||courseTaskBase.getType().equals(CourseTaskType_enum.execisetask.toString())) {//考试任务
				CourseTaskExamination c_courseTaskExamination=(CourseTaskExamination)c_courseTaskBase;
				//复制考试
				for (ExaminationPaper examinationPaper : e.getExaminationPapers()) {
					if(examinationPaper.getCloneId().equals(((CourseTaskExamination)courseTaskBase).getExaminationPaper().getId())) {
						
						examinationPaper.getCourseTaskExaminationList().add(c_courseTaskExamination);
						c_courseTaskExamination.setExaminationPaper(examinationPaper);
					}
				}
				//创建异常类
				ExamTaskEmployeeRunState ers=new ExamTaskEmployeeRunState();
				ers.setExamination((CourseTaskExamination)c_courseTaskBase);
				baseDaoNoGenerics.save(session, ers);
			}
			
			e.getCourseTaskBaseList().add(c_courseTaskBase);
			if(courseTaskBase.getRefTask()!=null) {
				//被克隆，克隆键值对
				ctMap.put(courseTaskBase,c_courseTaskBase);
			}
		}
		//关联任务赋值
		for (CourseTaskBase ct : ctMap.keySet()) {
			//获取关联对象的复制
			CourseTaskBase val=ctMap.get(ct.getRefTask());
			
			ctMap.get(ct).setRefTask(val);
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
	};

	@Override
	public Course copy(Session session,BaseDaoNoGenerics dao,Boolean copyMember) throws Exception {
		
		Course c_course=getClone(session,  dao);
		
		c_course.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );
		
		c_course.setTrainPlanActiveTable(null);
		c_course.setCourseReportItem(null);
		c_course.setIsClose(false);
		c_course.setPubState(false);
		c_course.setCreateTime( new Timestamp(System.currentTimeMillis()));
		c_course.setEmployee(dao.findById(session,GlobalInfo.getUserInfo(),Employee.class));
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
		//复制前操作
		super.preCopyOper(c_course);
		//复制人员
		if(copyMember) {

			for (MemberBasic courseMember : this.getCourseMemberListEx()) {
				 if(courseMember == null)
				 {
					 continue;
				 }
				CourseMember member = (CourseMember)   courseMember.getCopy();
				member.setOwner(c_course);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				c_course.getCourseMemberAllList().add(member);
				dao.save(session,member);
			}
		} 
		//不复制笔记
		c_course.setCourseTaskMarkList(new HashSet<>());
		//不复制问答
		c_course.setCourseTaskQuestionList(new HashSet<>());
		//不复制评价
		c_course.setCourseTaskCommentList(new ArrayList<>());
		c_course.setCourseOverallCommentSet(new HashSet<>());
		//不复制课程对应的授课申请表
		c_course.setTable(null);
		//不复制课程对应的培训计划实施申请表
		c_course.setTrainPlanActiveTable(null);
		c_course.setLecturerList(new ArrayList<>());
		c_course.setHistoryVession(new ArrayList<>());
		//不复制课程对应的培训实施计划的项目
//		c_course.setTrainImplementPlan(null);
		
		//复制权限管理员
		for (Employee employee : adminSet) {
			
			c_course.getAdminSet().add(employee);
		}
		
		for(Lecturer iter : this.getLecturerList())
		{
		
			
			c_course.getLecturerList().add(iter);
		
		}
		
		c_course.setQuestionnaireQuestionList(new ArrayList<>());
		
		List<Question> questionnaireQuestions=this.getQuestionnaireQuestionList();
		for (Question question : questionnaireQuestions) {
			Question c_quesQuestion=question.cloneQuestion(session,dao,true);
			
			dao.save(session,c_quesQuestion);
			c_course.getQuestionnaireQuestionList().add(c_quesQuestion);
		}
		
		 
		List<Questionnaire> QuestionnaireList = new ArrayList<>();
		for (CourseTaskBase courseTaskBase : this.getCourseTaskBaseList()) {
			if (courseTaskBase.getType().equals(CourseTaskType_enum.Questionnairetask.toString())) {
				CourseTaskQuestionnaire courseTaskQuestionnaire = (CourseTaskQuestionnaire) courseTaskBase;
				QuestionnaireList.add(courseTaskQuestionnaire.getQuestionnaire());
			}
		}
		
		Map<String, String> QuestionnaireDic= new HashMap<String, String> ();//待审批的单据
		 
		c_course.setCourseQuestionnaireList(new ArrayList<>());
		for (Questionnaire questionnaire : QuestionnaireList) {
			Questionnaire c_quesQuestion=questionnaire.cloneQuestionnaire(session,dao);
			String newId = UUID.randomUUID().toString();
			QuestionnaireDic.put( questionnaire.getId(), newId);
			
			c_quesQuestion.setId(newId);
			dao.save(session,c_quesQuestion);
			c_course.getCourseQuestionnaireList().add(c_quesQuestion);
		}
		
		//复制360全景培训
		Set<PanoramicTrain> panoramicTrainSet= this.getPanoramicTrainSet() ;
		Map<String, String> panoramicTrainSetDic= new HashMap<String, String> ();//记录复制出来的全景培训任务
		c_course.setPanoramicTrainSet(new HashSet<PanoramicTrain>());
		for (PanoramicTrain panoramicTrain : panoramicTrainSet) {
			
			PanoramicTrain c_paPanoramicTrain=panoramicTrain.clone(session,dao);
			String newId = UUID.randomUUID().toString();
			panoramicTrainSetDic.put( panoramicTrain.getId(), newId);
			c_paPanoramicTrain.setIsPart(true);
			c_paPanoramicTrain.setId(newId);
			dao.save(session,c_paPanoramicTrain);
			c_course.getPanoramicTrainSet().add(c_paPanoramicTrain);
		}

		
		for(CourseTaskBase courseTaskbase : c_course.getCourseTaskBaseList())
		{
			if(courseTaskbase.getType().equals(CourseTaskType_enum.offlinetask.toString()))
			{
				CourseTaskOffline courseTaskOffline =(CourseTaskOffline)courseTaskbase;
				courseTaskOffline.setCourseTeacherNodes(new HashSet<CourseTeacherNode>());

				CourseTaskOffline sourceTaskOffline=dao.findById(session,courseTaskOffline.getSourceId(), CourseTaskOffline.class);
				if(sourceTaskOffline != null && sourceTaskOffline.getCourseOffineTaskResourceSet() != null && sourceTaskOffline.getCourseOffineTaskResourceSet().size() > 0) {

					for(CourseOffineTaskResource sourceOfflineResource: sourceTaskOffline.getCourseOffineTaskResourceSet()) {
						CourseOffineTaskResource c_item = sourceOfflineResource.getClone();
						c_item.setOwner(courseTaskOffline);
						dao.save(session,c_item);
						courseTaskOffline.getCourseOffineTaskResourceSet().add(c_item);
					}
					

				}		
			}
		 
			if(courseTaskbase.getType().equals(CourseTaskType_enum.Questionnairetask.toString()))
			{
				CourseTaskQuestionnaire courseTaskQuestionnaire =(CourseTaskQuestionnaire)courseTaskbase;
				courseTaskQuestionnaire.setQuestionnaire(dao.findById(session,QuestionnaireDic.get(courseTaskQuestionnaire.getQuestionnaire().getId()), Questionnaire.class));
			}
			
			if(courseTaskbase.getType().equals(CourseTaskType_enum.trainPanoTask.toString()))
			{
				CourseTaskPano courseTaskQuestionnaire =(CourseTaskPano)courseTaskbase;
				PanoramicTrain pt=courseTaskQuestionnaire.getPanoramicTrain() != null ? dao.findById(session,courseTaskQuestionnaire.getPanoramicTrain().getId(), PanoramicTrain.class).clone(session, dao) : null;
				if(pt != null) {
					pt.setCourse(c_course);
					dao.save(session,pt);
					courseTaskQuestionnaire.setPanoramicTrain(pt);
				}
				courseTaskQuestionnaire.setOwner(c_course);
			}
		}
		
		Map<String,String> questionIdsMap=new HashMap<String,String>();//map记录原始题目id,和当前题目id的集合
		
		//复制题目
		List<Question> questions=this.getQuestionList();
		for (Question question : questions) {
			Question c_quesQuestion=question.cloneQuestion(session,dao,true);
			
			questionIdsMap.put(question.getId(), c_quesQuestion.getId());
			
			dao.save(session,c_quesQuestion);
			c_course.getQuestionList().add(c_quesQuestion);
		}
		//复制考试任务
		
		//复制试卷		
		int i=0;
		for (ExaminationPaper examinationPaper : c_course.getExaminationPapers()) {
			//复制试卷设置
			List<ExaminationPaperSettingNode> examinationPaperSettingNodes=examinationPaper.getExaminationPaperSettingNodes();
			for (ExaminationPaperSettingNode e : examinationPaperSettingNodes) {
				e.setId(null);
				Map<String, Integer> cloneMap=new HashMap<>();
				for (String key : e.getTag().keySet()) {
					
					cloneMap.put(key, e.getTag().get(key));
				}
				e.setTag(cloneMap);
			}
			//复制试卷题目
			List<Question> copyPaperQuestions=this.getExaminationPapers().get(i).getQuestions();
			
			for (Question question : copyPaperQuestions) {
				
				Question copyPaperQuestion=question.cloneQuestion(session,dao,true);
				
				copyPaperQuestion.setCloneSourceId(questionIdsMap.get(question.getCloneSourceId()));
				
				dao.save(session,copyPaperQuestion);
				
				examinationPaper.getQuestions().add(copyPaperQuestion);
			}
			dao.save(session,examinationPaper);
			i++;
		}		
		
		c_course.setCode(   GlobleCodeMsg.getInstance().getMaxCourseStr(dao,session) );
		
		return c_course;
	}
	public int getEmpCount(BaseDaoNoGenericsImp dao) {
		
		return this.getEmployeeMemberList(dao,true).size();
		 
	}
	public boolean isPart() {
		return isPart;
	}
	public void setPart(boolean isPart) {
		this.isPart = isPart;
	}
	
	
	
	public TrainPlan getTrainPlan() {
		return trainPlan;
	}

	public void setTrainPlan(TrainPlan trainPlan) {
		this.trainPlan = trainPlan;
	}

	public List<Lecturer> getLecturerList() {
		return lecturerList;
	}
	public void setLecturerList(List<Lecturer> lecturerList) {
		this.lecturerList = lecturerList;
	}
	public List<Question> getQuestionnaireQuestionList() {
		return questionnaireQuestionList;
	}
	public void setQuestionnaireQuestionList(List<Question> questionnaireQuestionList) {
		this.questionnaireQuestionList = questionnaireQuestionList;
	}
	public List<Questionnaire> getCourseQuestionnaireList() {
		return courseQuestionnaireList;
	}
	public void setCourseQuestionnaireList(List<Questionnaire> courseQuestionnaireList) {
		this.courseQuestionnaireList = courseQuestionnaireList;
	}

	public double getProcess(Employee employee2) {
		// TODO Auto-generated method stub
		if(getCourseTaskBaseNoBlockSize() == 0)
		{
			return 100;
		}
		List<CourseMemberAnswer> courseMemberAnswerLists=null;
		double process=0;
		courseMemberAnswerLists= getCourseMemberAnswerList().stream().filter(c->c.getEmployee().getId().equals(employee2.getId())).collect(Collectors.toList());
		
		if(courseMemberAnswerLists  != null)
		{
			for (CourseMemberAnswer cMmAnswer : courseMemberAnswerLists) {
				if(!cMmAnswer.getValidate()) {
					continue;
				}
				Set<CourseTaskAnswerBase> courseTaskAnswerBases=cMmAnswer.getCourseTaskAnswerBaseList();

				Set<String>  tempSet = new HashSet<String>();
				
				for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
					//非必修不进入总体进度统计
					if(!courseTaskAnswerBase.getCourseTask().getMustDone()) {
						continue;
					}
					if(tempSet.contains(courseTaskAnswerBase.getCourseTask().getId()))
					{
						continue;
					}
					process+=courseTaskAnswerBase.getProcess();
					tempSet.add(courseTaskAnswerBase.getCourseTask().getId());
				}
			}
		}
		
		return getCourseTaskBaseMustDoneSize()>0?(int)(process / getCourseTaskBaseMustDoneSize() * 100)/100:100;
	}
	public double getTaskProcess(String taskId,Employee employee) {
		CourseMemberAnswer c=this.getAnswer(employee);
		int pr=0;
		if(c!=null) {
			for (CourseTaskAnswerBase e : c.getCourseTaskAnswerBaseList()) {
				if(e.getCourseTask().getId().equals(taskId))
				{
					pr=e.getProcess();

					break;
				}
			}
		}
		return pr;
	}
	/**成员是否进行过课程任务
	 * @param courseMember
	 * @return
	 */
	public boolean hasTaskAnswer(CourseMember courseMember) {
		CourseMemberAnswer courseMemberAnswer=null;
		if(courseMember.getEmployee()!=null) {
			
			courseMemberAnswer=this.getAnswer(courseMember.getEmployee());
			
		}else if(courseMember.getDepartment() != null){
			List<Employee> e=courseMember.getDepartment().getEmployeeListEx();
			
			for (Employee employee : e) {
				
				courseMemberAnswer=this.getAnswer(employee);
				
				if(courseMemberAnswer!=null) {
					
					break;
				}
			}
		}else if(courseMember.getQuarters()  != null){
		 	
			for (Employee employee : courseMember.getQuarters().getEmployeeMapEx()) {
				
				courseMemberAnswer=this.getAnswer(employee);
				
				if(courseMemberAnswer!=null) {
					
					break;
				}
			}
		}else if(courseMember.getVisitor()!=null) {
			
			courseMemberAnswer=this.getAnswer(courseMember.getVisitor());
			
		}else if(courseMember.getCompany() != null){
			List<Employee> e=courseMember.getCompany().getEmployeeListEx();
			
			for (Employee employee : e) {
				
				courseMemberAnswer=this.getAnswer(employee);
				
				if(courseMemberAnswer!=null) {
					
					break;
				}
			}
		}else if(courseMember.getRoleGroup()!=null){
			List<Employee> e=courseMember.getRoleGroup().getEmployeeList();

			for (Employee employee : e) {

				courseMemberAnswer=this.getAnswer(employee);

				if(courseMemberAnswer!=null) {

					break;
				}
			}
		}
		if(courseMemberAnswer!=null) {
			
			return true;
		}
		return false;
	}

	public Boolean isWithinTimeFrame() throws ParseException {
		if (this.getStartTime() != null
				&& this.getStartTime().getTime() > CommonHelper.getNew().getTime()) {
			
			return false;
		}
		if (this.getEndTime() != null
				&&  this.getEndTime().getTime() <=CommonHelper.getNew().getTime()) {

			return false;
		}
		return true;
	}
	
	 
	public JSONObject getEmpLearnInfo(Session session, BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub
		
		JSONObject ret = new JSONObject();
		 
		List<Employee> employeeList = getEmployeeMemberList(session,dao,true);
		ret.put("innumber", employeeList.size());
		
		
		int learnNumber = 0;
		int finishNumber = 0;
		int useTime = 0;
		double totalProcess = 0;
		for(Employee employee : employeeList)
		{
			CourseMemberAnswer answer = this.getAnswer(employee);
			
			if(answer == null)
			{
				continue;
			}
			
			learnNumber++;
			
			double process = this.getProcess(employee);
			totalProcess+= process;
			if(process  == 100)
			{
				finishNumber++;
			}
			
			useTime += answer.getUseTime();
		}
		ret.put("learnNumber", learnNumber);
		ret.put("finishNumber", finishNumber);
		ret.put("useTime", useTime);
		ret.put("totalProcess", totalProcess);
		
		return ret;
	}

	public boolean isAdmin(BaseDaoNoGenericsImp dao, Employee findById) {
		// TODO Auto-generated method stub
		return false;
	}
	public List<ExaminationReport> getAllReports(String taskId){
		//获取所有report
		List<ExaminationReport> reports=new ArrayList<>();
		for (CourseMemberAnswer courseMemberAnswer :this.getCourseMemberAnswerList()) {
			//向下转型
			CourseExaminationAnswer answerBase=(CourseExaminationAnswer)courseMemberAnswer.getAnswerBase(taskId);
			
			if(answerBase!=null) {
				reports.addAll(answerBase.getExaminationReportList());
			}

		}
		return reports;
	}

	@Override
	public String checkTask(BaseDaoNoGenericsImp dao, IMediator iMediator) {

		String strError="";
		for(int i=0; i<this.getCourseTaskBaseList().size(); ++i)
		{
			CourseTaskBase cbase=this.getCourseTaskBaseList().get(i);
			if(cbase==null){
				
				continue;
			}
			if(cbase.getFinishtype() == 2) {
				if(cbase.getStartTime() == null)
				{
					strError += "<p>"+LangHelper.getMessage("auto_1671")+":" + cbase.getTitle() + " "+LangHelper.getMessage("auto_1672")+"" + ""+LangHelper.getMessage("auto_1673")+"</p>"; 
				}
				else if(this.getStartTime() != null)
				{
					if(this.getStartTime().getTime()>  cbase.getStartTime().getTime())
					{
						strError += "<p>" + LangHelper.getMessage("auto_1671") + ":" + cbase.getTitle() + " " + LangHelper.getMessage("4000_false") + "：" + LangHelper.getMessage("x_0187") + "</p>";
					}
				}
				if(cbase.getEndTime()  == null)
				{
					strError += "<p>"+LangHelper.getMessage("auto_1671")+":" + cbase.getTitle() + " "+LangHelper.getMessage("auto_1672")+"" + ""+LangHelper.getMessage("auto_1674")+"</p>"; 
				}
				else if(this.getEndTime() != null)
				{
					  if(this.getEndTime().getTime() <  cbase.getEndTime().getTime())
					{
						strError += "<p>" + LangHelper.getMessage("auto_1671") + ":" + cbase.getTitle() + " " + LangHelper.getMessage("4000_false") + "：" + LangHelper.getMessage("x_0188") + "</p>";
					}
				}
			}
			if(cbase.getCourseTaskType() ==  CourseTaskType_enum.examinationtask||
					cbase.getCourseTaskType() ==  CourseTaskType_enum.execisetask
					)
			{
				//检查试卷完整性
				CourseTaskExamination courseTaskExamination  = dao.findById(cbase.getId(), CourseTaskExamination.class );
				
				String str =  courseTaskExamination.getExaminationPaper().checkPaper( dao);
				
				if(!courseTaskExamination.getExaminationPaper().getTaskEnum().equals(Task_Enum.FIXED)) {
					
					str=courseTaskExamination.checkPaperState(str);
				}
				
				if(!str.isEmpty())
				{
					strError += "<p>"+LangHelper.getMessage("auto_1671")+":" + courseTaskExamination.getTitle() + " "+LangHelper.getMessage("auto_1672")+"" + str +"</p>"; 
				}    
			}
		}
		if(strError.isEmpty()) {
			Float result =this.getTotalTaskAssessScore();
			Set<CourseTaskBase> courseTaskBases=this.getShouldAssessTask();
			if( (result == 0 &&  courseTaskBases != null && courseTaskBases.size() >0  )  || (result !=100 && result != 0 && !result.isNaN())) {
				strError="weightError";
			}
		}
		return strError;
		
	}
	 


	public HashMap<Department, List<Employee>> getDepartmentMemberMap(BaseDaoNoGenericsImp dao,Boolean isLeave){
		//返回该考试相同部门的人员集合
		List<Department> outDepartments=new ArrayList<>();
		HashMap<Department, List<Employee>> deMap=new HashMap<Department, List<Employee>>();
		for (Employee employee :this.getEmployeeMemberList(dao,isLeave)) {
			//if(!this.getDepartment().contains(employee.getDepartment())) {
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
	public void reportScoreDistribution(BaseDaoNoGenericsImp dao, JSONObject dyInfo, String examid, JSONArray distances) {
		// TODO Auto-generated method stub
		
		int nSize = 0;
		int nCount= 0;
		int _1=0;
		int _2=0;
		int _3=0;
		int _4=0;
		int _5=0;
		
		//解析分数区间
		List<Integer[]> distanceList=new ArrayList<>();
		for (Object e : distances) {
			String obj=(String)e;
			String[] sp=obj.split("-");
			Integer[] dis=new Integer[2];
 			for (int i = 0; i < sp.length; i++) {
 				dis[i]=Integer.parseInt(sp[i].replace("%", ""));
			}
			distanceList.add(dis);
		}
		 for(CourseTaskBase iter : this.getCourseTaskBaseList())
		 {
			 if(iter==null) {
				 continue;
			 }
			 if(iter.getType()== CourseTaskType_enum.examinationtask.toString()) {
				 CourseTaskExamination taskExamination=dao.findById(iter.getId(), CourseTaskExamination.class);
				  if(taskExamination.getExaminationPaper().getId().equals(examid))
				  {
					
					  //List<ExaminationReport> report = getAllReports(iter.getId());
					  for (Employee employee : getEmployeeMemberList(dao,true)) {
						  	if(!taskExamination.hasExaminate(employee)) {
						  		continue;
						  	}
						  	nCount++;
						    ExaminationReport Eiter=taskExamination.lastExaminateReport(employee);
						    if(Eiter==null) {
							  
						    	continue;
							}
							nSize++;
							double aigo = Eiter.getAllScore()  != 0 ?Eiter.getNowScore() / Eiter.getAllScore() * 100 : 100;
							
							if(aigo >=distanceList.get(0)[0] && aigo <= distanceList.get(0)[1] )
							{
								_1++;
							}
							if(aigo > distanceList.get(1)[0] && aigo <= distanceList.get(1)[1] )
							{
								_2++;
							}
							if(aigo > distanceList.get(2)[0] && aigo <= distanceList.get(2)[1] )
							{
								_3++;
							}
							if(aigo > distanceList.get(3)[0] && aigo <= distanceList.get(3)[1] )
							{
								_4++;
							}
					  }
				  }
				  
			 }
		 }

		dyInfo.put("number", nCount );

		if(nSize > 0)
		{
		
		 dyInfo.put("_1", String.format("%.1f", _1*100.0/nSize  ));
		 dyInfo.put("_2", String.format("%.1f", _2*100.0/nSize ));
		 dyInfo.put("_3", String.format("%.1f", _3*100.0/nSize));
		 dyInfo.put("_4", String.format("%.1f", _4*100.0/nSize ));
		 dyInfo.put("_5", String.format("%.1f", _5*100.0/nSize ));
		}
		
	}
	public void reportScoreDistribution2(BaseDaoNoGenericsImp dao, JSONArray dyAry, String examid) {
		// TODO Auto-generated method stub
		 for(CourseTaskBase iter : this.getCourseTaskBaseList())
		 {
			 if(iter.getType()== CourseTaskType_enum.examinationtask.toString()) {
				 
				  CourseTaskExamination taskExamination=dao.findById(iter.getId(), CourseTaskExamination.class);
				  if(taskExamination.getExaminationPaper().getId().equals(examid))
				  {
					  List<ExaminationReport> report = new ArrayList<>();//getAllReports(iter.getId()); 
						
						Set<String> employeeSet = new HashSet<String>();

                        List<Employee> emps=this.getOwnerTrainClass() != null ? this.getOwnerTrainClass().getEmployeeMemberList(dao,true):getEmployeeMemberList(dao,true);
						
						for (Employee e : emps) {
							if(taskExamination.lastExaminateReport(e)!=null) {
								
								report.add(taskExamination.lastExaminateReport(e));
							}
						}
						
						
						for(int i= report.size()-1; i>=0; i--)
						{
							Employee  employee = report.get(i).getEmployee();
							if(employeeSet.contains(employee.getId()))
							{
								continue;
							}else{
								employeeSet.add(employee.getId());
							}
							
							for(int j=0; j<report.get(i).getAnswerList().size(); ++j)
							{
							
							
							 
								for( DataDictionaryItem Diter :  report.get(i).getAnswerList().get(j).getQuestion().getTags())
								{
									

									 JSONObject item = new JSONObject();
									 item.put("dep", employee.getDepartment().getName());
									 item.put("depid", employee.getDepartment().getId() );
									 item.put("title", Diter.getName());
									 item.put("titleid", Diter.getId() );
									 
									 item.put("score",   report.get(i).getAnswerList().get(j).getScore() );
									 item.put("employeid",  employee.getId());
									 
									 dyAry.add(item);
								}
							 
							 
							}
							
							
							
						}
				  }
			 }
		 }
	}
	public double getStuCurrentScore(Employee employee) {
		if(this.getAnswer(employee)==null) {
			return 0;
		}
		return this.getAnswer(employee).isCompleteCredit()?this.getScore():0;
	}
	@Override
	public List<Employee> getEmployeeMemberList(BaseDaoNoGenerics dao,Boolean state)
	{
		if(this.getOwnerTrainClass() != null)
		{
			return	this.getOwnerTrainClass().getEmployeeMemberList(dao,state);
		}
		
		return super.getEmployeeMemberList(dao,state);
	}
	@Override
	public List<Employee> getEmployeeMemberList(Session session,BaseDaoNoGenerics dao,Boolean empState)
	{
		if(this.getOwnerTrainClass() != null)
		{
			return	this.getOwnerTrainClass().getEmployeeMemberList(session,dao,empState);
		}
		
		return super.getEmployeeMemberList(session,dao,empState);
	}

	public Boolean getIsTemplate() {
		return isTemplate;
	}

	public void setIsTemplate(Boolean isTemplate) {
		this.isTemplate = isTemplate;
	}

	public CourseReportItem getCourseReportItem() {
		return courseReportItem;
	}

	public void setCourseReportItem(CourseReportItem courseReportItem) {
		this.courseReportItem = courseReportItem;
	}
	
	
	
/*	public ImplementPlan getTrainImplementPlan() {
		return trainImplementPlan;
	}

	public void setTrainImplementPlan(ImplementPlan trainImplementPlan) {
		this.trainImplementPlan = trainImplementPlan;
	}*/
	@Override
	public void update(Session session, BaseDaoNoGenericsImp dao, JSONObject obj) {
		
		super.update(session, dao, obj);
		this.setName(obj.getString("name"));
		this.setType(dao.findById(session,obj.getString("typeid"),CommTree.class));
		if (obj.get("hidden") != null  && obj.getString("hidden").equals("1")) {//是否隐藏该课程
			this.setPart(true);
			this.setState(TrainState.nopublish);
		}
		this.setRemark(obj.getString("remark"));
		this.setGoal(obj.getString("goal"));
		this.isOpen = obj.getString("isopen")!=null?obj.getString("isopen").equals("1"):false;
		this.setIsCommon(obj.get("isCommon") != null && obj.toString().equals("1"));
		this.setWfid(obj.getString("wfid"));
		if (obj.get("score") != null  && !obj.getString("score").trim().isEmpty()) {

			this.setScore(obj.getDouble("score"));

		}else{
			this.setScore(0);//赋值为0
		}
		this.setEmployee(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
		this.setType(dao.findById(obj.getString("typeid"),CommTree.class));

		if (obj.get("starttime") != null && !obj.getString("starttime").trim().isEmpty()) {

			this.setStartTime(obj.getDate("starttime"));
		}else{
			
			this.setStartTime(null);
		}
		if (obj.get("endtime") != null &&!obj.getString("endtime").trim().isEmpty()){

			this.setEndTime(obj.getDate("endtime"));
		}else{
			
			this.setEndTime(null);
		}
		if(obj.get("planid") != null && !obj.getString("planid").isEmpty())
		{
			TrainPlan tp=dao.findById(obj.getString("planid"), TrainPlan.class);
			this.setTrainPlan(tp);
			tp.getCourseSet().add(this);
			dao.update(tp);
		}
		
		if (obj.get("lecturerids") != null) {
			String[] jsonArray=obj.getString("lecturerids").split("##");
			this.setLecturerList(new ArrayList<Lecturer>());
			List<Lecturer> lecturerList=this.getLecturerList();
			for (int i = 0; i < jsonArray.length; i++) {
				if(jsonArray[i].isEmpty())
				{
					continue;
				}
				String id=jsonArray[i];
				Lecturer lecturer=dao.findById(id,Lecturer.class);
				if(lecturer==null) {
					continue;
				}
				lecturerList.add(lecturer);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
				dao.save(this);
				lecturer.getCourseList().add(this);
				dao.update(lecturer);
			}
		}
		
	}
	/**更新学历履历表
	 *
	 */
	@Override
	public boolean updateTrainHistory(TrainHistoryReportItem tt,Employee e) {
		
		CourseMemberAnswer cm = this.getAnswer(e);
		
		if(tt.getAnswerid()!=null&&!tt.getAnswerid().isEmpty()) {
			for (CourseMemberAnswer answer : this.getCourseMemberAnswerList()) {
				if(answer.getId().equals(tt.getAnswerid())) {
					cm=answer;
				}
			}
		}
		
		tt.setType(0);
		
		if(cm==null||!cm.getValidate()) {
			
			return false;
		}
		Double ee=this.getProcess(e);
		if(Double.isNaN(ee)||Double.isInfinite(ee)) {
			ee=100d;
		}
		tt.setProcess(String.format("%.1f",ee));
		
		tt.setScore(cm.isCompleteCredit() ? this.getScore() : 0);

		tt.setCompleteCheck(cm.isCompleteCredit());
		
		tt.setUseTime(cm.subUseTime());

		tt.setEndtime(cm.getLastupdateTime());

		tt.setTargetId(this.getId());
		
		tt.setHourTime(Float.isNaN(this.getMemberTotalHourTime(cm))?0:this.getMemberTotalHourTime(cm));
		
		tt.setAssessScore(this.getAssessScore(cm));
				
		tt.setRemark(this.getRemark());
		
		JSONObject obj =this.getSourceJSON();
		if(obj != null){
			tt.setSourceFromJSONStr(obj.toJSONString());
		}
		
 
		
		return true;
	}
	/**更新学习履历子表、培训记录同步表,增量更新
	 *
	 */
	@Override
	public Set<TrainRecordSync> updateChilds(TrainHistoryReportItem tt, Employee em) {
		
		Set<TrainRecordSync> childs=tt.getChilds()!=null?tt.getChilds():new HashSet<TrainRecordSync>();
		Set<TrainRecordSync> respon=new HashSet<TrainRecordSync>();
		
		CourseMemberAnswer cm = this.getAnswer(em);
		
		int totalExams=0;
		
		boolean ispass=true;
		
		String result="100";
		
		if(tt.getAnswerid()!=null&&!tt.getAnswerid().isEmpty()) {
			for (CourseMemberAnswer answer : this.getCourseMemberAnswerList()) {
				if(answer.getId().equals(tt.getAnswerid())) {
					cm=answer;
				}
			}
		}
		
		if(cm==null||!cm.getValidate()) {
			
			return childs;
		}
		//只考虑增量，删除会在考试等删除时进行级联删除
		Set<CourseTaskAnswerBase> ctks=cm.getCourseTaskAnswerBaseList();
		for (CourseTaskAnswerBase e : ctks) {
			TrainRecordSync trainRecordSync=new TrainRecordSync();
			if(childs.stream().filter(x->x.getAnswerid().equals(e.getId())).count()>0) {
				for (TrainRecordSync child : childs) {
					if(child.getAnswerid().equals(e.getId())) {
						trainRecordSync=child;
						break;
					}
				}
			}
			trainRecordSync.setAnswerid(e.getId());
			//todo 获取课程所有任务完成情况
			int itemTimes=0;
			String itemResult="0";
			boolean state=true;
			if(e.getCourseTask().getType().equals("taskblock")) {
				continue;
			}else if(e.getCourseTask().getType().equals(CourseTaskType_enum.offlinetask.toString())) {
				itemTimes=0;
				itemResult=((CourseOfflineAnswer)e).getRecord();
				state=((CourseOfflineAnswer)e).isPass();
			}else if(e.getCourseTask().getType().equals(CourseTaskType_enum.examinationtask.toString())) {
				itemTimes=((CourseExaminationAnswer)e).getExaminationReportList().size();
				totalExams+=itemTimes;
				itemResult=String.format("%.1f",((CourseTaskExamination)(e.getCourseTask())).lastExaminateScore_Employee(cm.getEmployee()));
				ExaminationReport report=((CourseTaskExamination)(e.getCourseTask())).lastExaminateReport(em);
				
				if(report!=null){
					ispass=((CourseTaskExamination)(e.getCourseTask())).lastExaminateReport(em).isPass();
					result=String.format("%.1f",((CourseTaskExamination)(e.getCourseTask())).lastExaminateReport(em).getNowScore());
				}
			}

			trainRecordSync.setDep_path(cm.getEmployee().getDepartment().getPath());
			trainRecordSync.setDep_code(cm.getEmployee().getDepartment().getCode());
			trainRecordSync.setName(e.getCourseTask().getTitle());//名称
			trainRecordSync.setE_times(itemTimes);//考试次数
			trainRecordSync.setE_result(itemResult);//考试成绩
			trainRecordSync.setEndtime(e.getOverTime());
			trainRecordSync.setUseTime(0l+e.getUseTime());
			trainRecordSync.setTrain_type(CourseTaskType_enum.valueOf(e.getCourseTask().getType()));
			trainRecordSync.setTrain_state(state);
			trainRecordSync.setRemark(e.getCourseTask().getProfile());
			respon.add(trainRecordSync);
		}
		tt.setE_times(totalExams);
		tt.setTrain_state(ispass);
		tt.setE_result(result);
		return respon;
	}
	public List<MemberReportItem> getMemberReportList(Session oSession, BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub
		List<MemberReportItem> mList=dao.findByHQL(oSession,"from MemberReportItem where course.id=\'"+this.getId()+"\'", MemberReportItem.class);
		
		return mList;
	}
	@Override
	public void forceDelete(Session oSession,BaseDaoNoGenericsImp dao, IMediator iMediator) {
		
		super.forceDelete(oSession, dao,iMediator);
		if(this.getTrainPlanActiveTable() != null){//关联 培训计划申请实施表
			//删除实施表
			this.getTrainPlanActiveTable().getCourseList().remove(this);
			this.setTrainPlanActiveTable(null);
			
		}
		for (CourseTaskBase task : getCourseTaskBaseList()) {
			
			task.forceDelete(oSession,dao);

		}
		/*
		 * TrainPlan tp=this.getTrainPlan(); if(tp!= null){
		 * tp.getCourseSet().remove(this); }
		 */
		for(Lecturer lec :this.getLecturerList()){
			
			lec.getCourseList().remove(this);
		}
		
		if(this.getCourseReportItem() != null)
		{
			this.getCourseReportItem().setCourse(null);
			
			dao.delete(oSession,this.getCourseReportItem());
			 
			this.setCourseReportItem(null);
			
		}
		List<MemberReportItem> mList=this.getMemberReportList(oSession,dao);
		for (MemberReportItem memberReportItem : mList) {
			
			dao.delete(oSession,memberReportItem);
		}
		
		List <CourseOverallComment>  commentArray =this.getCourseOverallCommentSet() != null ? this.getCourseOverallCommentSet().stream().collect(Collectors.toList()) : 
			new ArrayList<CourseOverallComment>();
 		
		for(int j= commentArray.size()-1 ; j> 0; j--) {
			
			CourseOverallComment comment = commentArray.get(j);
			  
			Iterator<TaskContentComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
			
			while(itemTaskContentCommentIter.hasNext()){
				TaskContentComment item = itemTaskContentCommentIter.next();
				itemTaskContentCommentIter.remove();
				dao.delete(oSession,item);
			}
			
			Iterator<CourseTeachingComment> itemCourseTeachingCommentIter=comment.getCourseTeachingCommentSet().iterator();
			while(itemCourseTeachingCommentIter.hasNext()){
				CourseTeachingComment item = itemCourseTeachingCommentIter.next();
				itemCourseTeachingCommentIter.remove();
				dao.delete(oSession,item);
			}
			
			comment.getCourse().getCourseOverallCommentSet().remove(comment);
			dao.delete(oSession,comment);
			
		}
		
		//逻辑删除考试报告
		for (ExaminationReport ep : getAllReport(oSession,dao)) {
			
			ep.forceDelete(oSession,dao,iMediator);
			dao.delete(oSession, ep);
		}
		for (CourseMemberAnswer cm : this.getCourseMemberAnswerList()) {
			
			for (CourseTaskAnswerBase ct : cm.getCourseTaskAnswerBaseList()) {
				
				ct.setCourseTask(null);
			}
		}
		List<ApplyAddCourseTable> apply=dao.findByHQL(oSession,"from ApplyAddCourseTable where course.id=?0", ApplyAddCourseTable.class, this.getId());
		for (ApplyAddCourseTable applyAddCourseTable : apply) {
			
			iMediator.deleteWorkFlow(oSession,applyAddCourseTable.getId());
			applyAddCourseTable.setCourse(null);
			
			dao.delete(oSession, applyAddCourseTable);
		}
		if(this.getTable()!=null) {
			iMediator.deleteWorkFlow(oSession,this.getTable().getId());
			dao.delete(oSession,this.getTable());
			this.setTable(null);
			
		}
	}
	public List<ExaminationReport> getAllReport(Session oSession,BaseDaoNoGenericsImp dao){
		
		List<ExaminationReport> rs=dao.findByHQL(oSession,"from ExaminationReport where course.id=?0",ExaminationReport.class,this.getId());
		
		return rs;
	}
	
	//克隆试卷到课程中（试卷中的题目也要添加题目列表下）
	public String clonePager2Course(Session session,BaseDaoNoGenericsImp baseDaoNoGenerics,ExaminationPaper examinationPaper)  {
		String paperId="";
		if(examinationPaper !=null){

			ExaminationPaper c_paper;
			try {
				c_paper = examinationPaper.getClone(session,  baseDaoNoGenerics);
				c_paper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(baseDaoNoGenerics, session));
				c_paper.setCourse(this);
				c_paper.setTemplateFlag(false);
				c_paper.setPaperCommType(null);
				baseDaoNoGenerics.save(session,c_paper);
				paperId=c_paper.getId();
				this.getExaminationPapers().add(c_paper);//添加试卷到试卷列表				

				//复制试卷
				//复制试卷设置
				List<ExaminationPaperSettingNode> examinationPaperSettingNodes=c_paper.getExaminationPaperSettingNodes();
				for (ExaminationPaperSettingNode e : examinationPaperSettingNodes) {
					e.setId(null);
					Map<String, Integer> cloneMap=new HashMap<>();
					for (String key : e.getTag().keySet()) {
						cloneMap.put(key, e.getTag().get(key));
					}
					e.setTag(cloneMap);
				}
							
				///复制试卷题目到题目列表中,复制试卷题目
				for (Question question : examinationPaper.getQuestions()) {
					String ncode=GlobleCodeMsg.getInstance().getMaxCodeStr(baseDaoNoGenerics,session);
					Question c_quesQuestion = question.cloneQuestion(session,baseDaoNoGenerics,true);//复制题目
					c_quesQuestion.setCode(ncode);//重新设置编码
					baseDaoNoGenerics.save(session,c_quesQuestion);
					this.getQuestionList().add(c_quesQuestion);
					
					Question copyPaperQuestion=question.cloneQuestion(session,baseDaoNoGenerics,true);//复制试卷题目
					copyPaperQuestion.setCode(ncode);
					copyPaperQuestion.setCloneSourceId(c_quesQuestion.getId());
					baseDaoNoGenerics.save(session,copyPaperQuestion);
					c_paper.getQuestions().add(copyPaperQuestion);
				}
				
				baseDaoNoGenerics.getRedisStringUtil().deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),  getId()+ "_getQuestionList" ));
				
				

			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		
		return paperId;
		
	}
	@Override
	public void setPubState(boolean _publiState) {
		
		super.setPubState(_publiState);
		this.autoNormalization();
		setState(_publiState?TrainState.publish:TrainState.nopublish);
	}
	@Override
	public boolean getPubState() {
		
		return getState().equals(TrainState.publish);
	}
	@Override
	public void adandonRecord(RedisStringUtil redisStringUtil, Employee employee) {
		CourseMemberAnswer answer=getAnswer(employee);
		if(answer!=null) {
			answer.setValidate(false);
		}
	}
	@Override
	public Train_type getRealType() {
		return Train_type.course;
	}

	public Boolean getIsflowTaskOrder() {
		return isflowTaskOrder;
	}

	public void setIsflowTaskOrder(Boolean isflowTaskOrder) {
		this.isflowTaskOrder = isflowTaskOrder;
	}

	/**获取成员最近一次课程考核分数
	 * @param emp 成员对象
	 * @return	成员课程考核分数
	 */
	public float getAssessScore(Employee emp) {
		
		CourseMemberAnswer answer=getAnswer(emp);
		
		if(answer==null) {
			return 0;
		}
		Set<CourseTaskAnswerBase> answerBases=answer.getCourseTaskAnswerBaseList();
		float allScore=0;
		for (CourseTaskAnswerBase ct : answerBases) {
			CourseTaskBase cbase=ct.getCourseTask();
			if(!needAssess(cbase)) {
				continue;
			}
			//计算成员某一任务考核分数
			allScore+=getMemberTaskAssessScore(ct,emp,true);
		}
		return allScore;
	}
	/**获取成员重复课程中某一次的考核分数
	 * @param emp 成员对象
	 * @return	成员课程考核分数
	 */
	public float getAssessScore(CourseMemberAnswer answer) {
		
		if(answer==null) {
			return 0;
		}
		Set<CourseTaskAnswerBase> answerBases=answer.getCourseTaskAnswerBaseList();
		float allScore=0;
		for (CourseTaskAnswerBase ct : answerBases) {
			CourseTaskBase cbase=ct.getCourseTask();
			if(!needAssess(cbase)) {
				continue;
			}
			//计算成员某一任务考核分数
			allScore+=getMemberTaskAssessScore(ct,answer.getEmployee(),true);
		}
		return allScore;
	}
	/**获取成员某一任务考核分数--关联任务分数*权重百分比,前提是任务需要通过
	 * @param cbase	任务对象
	 * @return	当前任务实际考核分数
	 */
	public float getMemberTaskAssessScore(CourseTaskAnswerBase cAnswer,Employee emp,boolean needWeightTo) {
		
		CourseTaskBase cbase=cAnswer.getCourseTask();
		CourseMemberAnswer mAnswer=cAnswer.getCourseMemberAnswer();
		float curWeight=cbase.getWeight();
		if(!needWeightTo) {
			curWeight=100;
		}
		float curScore=0;
		if(!needAssess(cbase)) {
			return 0;
		}
		if(!cAnswer.isPass()) {
			curScore=0;
		}
		//上方已剔除视频与考试等类型，根据业务逻辑只需判断是否存在关联任务
		if(cbase.getRefTask()!=null) {
			//成员可能多次进行培训，需要判断是否为同一个answer对象中的关联对象是否pass
			if(cAnswer.getRefAnswerPassed() &&cbase.getRefTask().getMemberTaskScore(mAnswer)!= null) {
				//成绩为关联任务的成绩加权值
				curScore=(float) (curWeight*cbase.getRefTask().getMemberTaskScore(mAnswer)/100);
			}else {
				curScore=0;
			}
		}else {
			if(cbase.getMemberTaskScore(mAnswer) != null)
			{
				curScore=(float) (curWeight*cbase.getMemberTaskScore(mAnswer)/100);
			}
		}
		return curScore;
	}
	/**自动归一：所有权重除以总数
	 * 
	 */
	@Override
	public void autoNormalization() {
		Float allAssess=this.getTotalTaskAssessScore();
		
		if(allAssess  == 0){//必修任务权重和为0，这里进行归一化处理
			autoEmptyNormalization();
			return;
		}
		
		
		if(allAssess.isNaN()) {
			return;
		}
		for (CourseTaskBase cbase : this.getShouldAssessTask()) {
			
			Float curWeight=cbase.getWeight();
			int f=(int) (curWeight*100/allAssess);
			cbase.setWeight(f+0f);
		}
		Float s=this.getTotalTaskAssessScore()-100;
		if(s!=0) {
			for (CourseTaskBase cbase : this.getShouldAssessTask()) {
				
				Float curWeight=cbase.getWeight();
				if(curWeight-s>0) {
					cbase.setWeight(curWeight-s);
					break;
				}
			}
		}
		//归一后进行补数
	}
	
	//归一化权限全是0的情形
	public void autoEmptyNormalization() {
		Float allAssess=this.getTotalTaskAssessScore();
		if(allAssess.isNaN()) {
			return;
		}
		if( allAssess != 0 ){
			return;
		}

		Set<CourseTaskBase>  sets=this.getShouldAssessTask();
		if(sets.size() == 0){
			return;
		}
		Integer perWeight = (int)(100f/sets.size());
         
		for (CourseTaskBase cbase : this.getShouldAssessTask()) {
			cbase.setWeight(perWeight+0f);
		}
		
		Float s=this.getTotalTaskAssessScore()-100;
		if(s!=0) {
			for (CourseTaskBase cbase : this.getShouldAssessTask()) {
				
				Float curWeight=cbase.getWeight();
				if(curWeight-s>0) {
					cbase.setWeight(curWeight-s);
					break;
				}
			}
		}

	}
	
	/**获取需考核任务
	 * @return
	 */
	private Set<CourseTaskBase> getShouldAssessTask(){
		
		Set<CourseTaskBase> sa=this.getCourseTaskBaseList().stream().filter(
				x-> x != null &&
				( (x.getCourseTaskType() != CourseTaskType_enum.examinationtask && x.getCourseTaskType() != CourseTaskType_enum.offlinetask) || x.getRefTask()==null)
				&&x.getMustDone()).collect(Collectors.toSet());
		return sa;
	}
	/**获取任务考核总分--注意NaN 负数平方根与除0后会出现
	 * 
	 * @return
	 */
	private Float getTotalTaskAssessScore() {
		Float totalAssess=0f;
		Set<CourseTaskBase> sa=getShouldAssessTask();
		for (CourseTaskBase cbase : sa) {
			if(cbase==null){
				continue;
			}
			if( (cbase.getType()==CourseTaskType_enum.examinationtask.toString() && cbase.getRefTask() != null)
		       ||
		       (cbase.getType()==CourseTaskType_enum.offlinetask.toString() && cbase.getRefTask() != null))
			{
				continue;
			}
			//若线下任务与考试任务关联其他任务则权重降为0
			totalAssess+=cbase.getWeight();
		}
		return totalAssess;
	}
	/**判断任务是否为可被关联任务
	 * @param cbase 课程任务
	 * @return true/false
	 */
	public boolean checkAssessType(CourseTaskBase cbase) {
		//是否为视频、考试、文档类型
		return cbase.getCourseTaskType().equals(CourseTaskType_enum.scormtask)||cbase.getCourseTaskType().equals(CourseTaskType_enum.wordtask)||cbase.getCourseTaskType().equals(CourseTaskType_enum.videotask);
	}
	/**判断任务是否为关联任务
	 * @param cbase 课程任务
	 * @return true/false
	 */
	public boolean checkAssessedType(CourseTaskBase cbase) {
		//是否为线下任务、考试
		return cbase.getCourseTaskType().equals(CourseTaskType_enum.offlinetask)||cbase.getCourseTaskType().equals(CourseTaskType_enum.examinationtask);
	}
	//判断任务是否需要判断课时
	public boolean checkNeedCalcuTime(CourseTaskBase cbase) {
		if(cbase.getCourseTaskType()==null) {
			return false;
		}
		//是否为视频、考试、文档类型
				return cbase.getCourseTaskType().equals(CourseTaskType_enum.scormtask)
						||cbase.getCourseTaskType().equals(CourseTaskType_enum.wordtask)
						||cbase.getCourseTaskType().equals(CourseTaskType_enum.videotask)
						||cbase.getCourseTaskType().equals(CourseTaskType_enum.offlinetask);
	}
	/**可考核任务判断
	 * @param cbase
	 * @return
	 */
	public boolean needAssess(CourseTaskBase cbase) {
		
		if(!cbase.getMustDone()) {
			return false;
		}
		//是否为视频、考试、文档类型
		boolean enumBool=checkAssessType(cbase);
			
		if(cbase.getRefTask()!=null&&!enumBool) {
			return false;
		}
		//剩余条件判断		
		
		return true;
	}
	/**获取成员课时
	 * @param answer
	 * @return
	 */
	public float getMemberTotalHourTime(CourseMemberAnswer answer) {
		
		if(answer==null) {
			return 0;
		}
		Set<CourseTaskAnswerBase> answerBases=answer.getCourseTaskAnswerBaseList();
		float allTime=0;
		for (CourseTaskAnswerBase ct : answerBases) {
			//非文档等类型不计算课时
			if(!checkNeedCalcuTime(ct.getCourseTask())) {
				continue;
			}
			allTime+=ct.getCourseTask().getClassHour();
		}
		return allTime/this.getCoursePerHour();
	}
	public Float getCourseHour() {
		
		if(getTaskTotalHourTime() != 0)
		{
			if(coursePerHour == null || coursePerHour == 0)
			{
				coursePerHour = 45;
			}
			return Float.parseFloat(String.format("%.2f", getTaskTotalHourTime() / coursePerHour));
		}
		return 0f;
	}
	/**获取所有任务课时
	 * @return 课程总课时
	 */
	public float getTaskTotalHourTime() {
		
		float allTime=0;
		for (CourseTaskBase task : this.getCourseTaskBaseList()) {
			//非文档等类型不计算课时
			if(task.getClassHour() == null || !checkNeedCalcuTime(task))
			{
				continue;
			}
			allTime+=task.getClassHour();
		}
		return allTime;
	}
	/**获取总课时数=任务课时/每课时时间 未保留小数
	 * @return
	 */
	@Override
	public float getTotalHourTime() {
		if(getCoursePerHour()==null||getCourseHour()==0) {
			return 0;
		}
		return getTaskTotalHourTime()/getCoursePerHour();
	}
	/**获取某一任务课时
	 * @param taskid 课程任务id
	 * @return 任务课时
	 */
	public float getSomeOneTaskHourTime(String taskid) {
		float time=0;
		if(this.getCourseTaskBaseList().size()>0) {
			Optional<CourseTaskBase> t=this.getCourseTaskBaseList().stream().filter(x->x.getId().equals(taskid)).findFirst();
			if(t.isPresent()) {
				time=t.get().getClassHour();
			}
		}
		return time;
	}

	public Integer getCoursePerHour() {
		//默认为45分钟
		return coursePerHour!=null?coursePerHour:45;
	}

	public void setCoursePerHour(Integer coursePerHouer) {
		this.coursePerHour = coursePerHouer;
	}

	@Override
	public double getMemberAssessScore(Employee emp) {
		
		return (double)getAssessScore(emp);
	}
	@Override
	public double getMemberAssessScore(String answerid) {
		
		if(answerid==null) {
			return 0;
		}
		for (CourseMemberAnswer ca : this.getCourseMemberAnswerList()) {
			if(ca.getId().equals(answerid)) {
				return (double)getAssessScore(ca);
			}
		}
		return 0;
	}

	//讲师名称字符串拼接
	@Override
	public String getLectureString() {
		List<Lecturer> lecs=this.getLecturerList();
		StringBuilder build=new StringBuilder();
		if(lecs!=null&&lecs.size()>0) {
			for (int i = 0; i < lecs.size(); i++) {
				Lecturer lecturer=lecs.get(i);
				build.append(lecturer.getName());
				if(i<lecs.size()-1) {
					build.append("、");
				}
			}
		}
		return build.toString();
	}

	public String getMemberTaskAssessRealScore(CourseTaskAnswerBase canswer, Employee emp, boolean b) {
		
		return null;
	}

	public JSONObject getJsonData() {
		
		JSONObject cJSON=new JSONObject();
		cJSON.put("id",this.getId());
		//课程编号
		cJSON.put("code",this.getCode());
		//课程名称
		cJSON.put("name", this.getName());
		//类型编号
		cJSON.put("typeid", this.getType().getId());
		//类型名称
		cJSON.put("type", this.getType().getName());
		//是否开放
		cJSON.put("isOpen", this.isOpen());
		//是否公开
		cJSON.put("isCommon",this.getIsCommon());
		//开始时间
		cJSON.put("startTime", this.getStartTimeTamp());
		//结束时间
		cJSON.put("endTime", this.getEndTime());
		//学分
		cJSON.put("score", this.getScore());
		//培训计划
		//cJSON.put("trainPlan", this.getTrainPlan().getCode());
		//讲师
		cJSON.put("lectures",this.getLectureString());
		
		cJSON.put("ownerClass", this.getOwnerTrainClass()!=null?this.getOwnerTrainClass().getName():"");
		
		return cJSON;
	}
	
	//课程发布提醒
	public void publishReminder(BaseDaoNoGenerics dao,Session oSession) {

		JSONObject courseDescObj=new JSONObject();		
		courseDescObj.put("code", this.getCode());
		courseDescObj.put("name", this.getName());
		courseDescObj.put("createTime",this.getCreateTime()!=null ?this.getCreateTime().toString():"");
		
		courseDescObj.put("startTime", this.getStartTime()!=null?CommonHelper.formatData(this.getStartTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("endTime", this.getEndTime()!=null?CommonHelper.formatData(this.getEndTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("publisher",GlobalInfo.getUserName());
		courseDescObj.put("publishTime",CommonHelper.getNew().toString());
		courseDescObj.put("remark", this.getRemark());


		//课程内的所有学员邮箱
		//部门人数+人员，去除重复人员
		List<Employee> courseMemberList=this.getEmployeeMemberList(oSession,dao,true);
		Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		    

		//发送邮件到课程的管理员（包括课程创建人）
		Set<Employee> courseAdmin=new HashSet<Employee>();
		courseAdmin.add(this.getEmployee());//课程创建人
		for(Employee emp:this.getAdminSet()){//课程管理员
			courseAdmin.add(emp);
		}
		Set<String> sCourseAdminAddress=new HashSet<String>();
		for(Employee employee: courseAdmin){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sCourseAdminAddress.add(employee.getEmail());
			}
		}

		//课程管理员
		if(sCourseAdminAddress.size() >0 && this.getFixAdmin()!=null  && this.getFixAdmin() ){			
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sCourseAdminAddress, LangHelper.getMessage("z_0416"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_course));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		Map<Department,Set<Employee>> depEmpMap = new HashMap<Department,Set<Employee>>();//课程下不同部门对应的学员集合

		//向所有学员发送邮件
		Set<String> sAddress=new HashSet<String>();
		for(Employee employee: employeeSet){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sAddress.add(employee.getEmail());
			}
			//发送邮件到课程的学员的上级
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

		//课程学员
		if(sAddress.size() >0 && this.getFixEmployee()!=null  && this.getFixEmployee()){

			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sAddress, LangHelper.getMessage("z_0417"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_course));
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

			//课程上级部门
		if(sDepAdminAddress.size() >0  && this.getFixEmpAdmin()!=null && this.getFixEmpAdmin()){
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sDepAdminAddress, LangHelper.getMessage("z_0418"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_course));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

	}
	
	//判断课程任务是否有人参与学习
	public boolean courseTaskHasLearner(CourseTaskBase  courseTaskBase) {
		boolean has=false;
		
 		List<CourseMemberAnswer> courseMemberAnswers=this.getCourseMemberAnswerList();
		for (CourseMemberAnswer courseMemberAnswer  : courseMemberAnswers) {			
			Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
			
			for (CourseTaskAnswerBase a_base : courseTaskAnswerBases) {
				
				if(a_base.getCourseTask().equals(courseTaskBase)){
					has=true;
					return has;
				}
			}
		}
		
		
		return has;
		
	}
	
	@Override
	public boolean hasMember(Employee employee2) {
		
		if(this.isPart()) {
			if(this.getOwnerTrainClass() != null) {
				return this.getOwnerTrainClass().hasMember(employee2);
			}
		}
		return super.hasMember(employee2);
	}
	@Override
	public Employee getCreater() {
		// TODO Auto-generated method stub
		return this.getEmployee();
	}
	
	public String getCourseChatName() {
		return this.getCode()+":"+this.getName()+"("+LangHelper.getMessage("z_0500")+")";
	}
	
	public boolean createChatRoom() {
		
		if(GlobalInfo.getActiveOpenFireServer()) {
			try {
				//创建群聊
				JavaOpenfireUtil.createChatRoom( this.getName(),  this.getCourseChatName(),  this.getGoal());
				//创建群主账号
				Employee oEmployee=this.getCreater();
				JavaOpenfireUtil.createUser(oEmployee.getUserName(), oEmployee.getName(), oEmployee.getEmail(), oEmployee.getPassword());

				//添加群主
				boolean createSuccess=JavaOpenfireUtil.addRoomUser("owner",this.getCourseChatName(),oEmployee.getUserName());

				return createSuccess;
			}catch(Exception e) {
			}
		}
		return false;   
	}
	
	//判断当前用户是否加入了当前课程群
	public boolean hasJoinedChatRoom(RedisStringUtil redisStringUtil ) {
		
		boolean hasIn=false;
		
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Course.class.getSimpleName() , "webchat_"+GlobalInfo.getUserInfo());
		String historyData=redisStringUtil.get(strKey);
		JSONArray  historyDataJSON=historyData != null ?  JSONArray.parseArray(historyData) : new JSONArray();
		
		String courseChatName= this.getCourseChatName();
		
		for(Object obj : historyDataJSON) {
			
			String cobj=obj.toString();			
			int find=cobj.indexOf(courseChatName);
			if(find != -1) {
				return true;
			}else {
				continue;
			}	
		}
		
		return hasIn;
		
	}
	
	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.Course;
	}
	

	public boolean hasLecturers() {
		return this.getLecturerList() != null && this.getLecturerList().size() > 0;
	}
	
	//获取课程培训记录的任务列表
	public List<CourseTaskBase>  getCourseTaskRecordList(String nameFilter , String typeFilter) {
		
		List<CourseTaskBase> tasks=this.getCourseTaskBaseList().stream().filter(c->( !c.getType().equals("taskblock") )&&
				(nameFilter==null||c.getTitle().contains(nameFilter))&&					
				(
					(c.getType()!=CourseTaskType_enum.execisetask.toString()&&c.getType()!=CourseTaskType_enum.examinationtask.toString()&&c.getType()!=CourseTaskType_enum.offlinetask.toString())
					||
					(c.getType()==CourseTaskType_enum.examinationtask.toString() && c.getRefTask() == null)
					||
					(c.getType()==CourseTaskType_enum.offlinetask.toString() && c.getRefTask() == null)						
				)						
				&&(c != null) && (typeFilter==null|| typeFilter.equals("0") || c.getType().contains(typeFilter))).collect(Collectors.toList());
		
		return tasks != null ? tasks : new ArrayList<CourseTaskBase>();
		
		
	}
	
	//获取指定任务和指定人员的回答情况
	public CourseTaskAnswerBase getTargetTaskAnswer(String taskid,String empid) {

		CourseTaskAnswerBase cTaskAnswerBase=null;
		List<CourseMemberAnswer> courseMemberAnswerLists=this.getCourseMemberAnswerList().stream().filter(
				c->c.getEmployee().getId().equals(empid)).collect(Collectors.toList());

		for (CourseMemberAnswer cMmAnswer : courseMemberAnswerLists) {
			Set<CourseTaskAnswerBase> courseTaskAnswerBases=cMmAnswer.getCourseTaskAnswerBaseList();

			for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {

				if(courseTaskAnswerBase.getCourseTask().getId().equals(taskid)) {
					cTaskAnswerBase=courseTaskAnswerBase;
					break;
				}
			}
		}
		return cTaskAnswerBase;

	}
	
	
	@Override
	public List<Employee> getEmployeeMemberList(Session session,BaseDaoNoGenerics dao,Boolean empState,String strFilter)
	{
		if(this.getOwnerTrainClass() != null)
		{
			return	this.getOwnerTrainClass().getEmployeeMemberList(session,dao,empState,strFilter);
		}
		
		return super.getEmployeeMemberList(session,dao,empState,strFilter);
	}
	

	
	/*
	 *判断课程中指定任务是否已经有学员参与学习
	 * */
	public boolean targetTaskHasAnswer(String taskId) {
		
		List<CourseMemberAnswer> efMemberList =  this.getCourseMemberAnswerList() != null ? this.getCourseMemberAnswerList(): new ArrayList<CourseMemberAnswer>();
		for(CourseMemberAnswer answer :  efMemberList ) {
			if(answer.getAnswerBase(taskId) != null) {
				return true;
			}
		}
		return false;
	}
	
	// 判断学员是否完成课程学分
	public boolean isCompleteCredit(Employee employee) {
		//完成课程即获取学分条件--所有考试及格以及所有课程任务都完成
		CourseMemberAnswer courseMemberAnswer=this.getAnswer(employee);		
		return courseMemberAnswer != null ? courseMemberAnswer.isCompleteCredit() : false;
	}

	// 获取课程学员总数
	public int getEmployeeCount(BaseDaoNoGenericsImp dao) {
//		Set<Employee> set = new HashSet<>();
//		for (MemberBasic courseMember : this.getCourseMemberList(dao)) {
//			if (courseMember == null) {
//				continue;
//			}
//		}
		if (this.getOwnerTrainClass() != null) {
			return this.getOwnerTrainClass().getEmployeeMemberSize(dao);
		}

		return super.getEmployeeMemberSize(dao);

//		return set.size();
	}

	// 考核通过人数和学员完成人数
	public Map<String, Integer> passAndCompleteNum(BaseDaoNoGenericsImp dao, Boolean state) {
		Map<String, Integer> map = new HashMap<>();
		int passNum = 0;
		int completeNum = 0;

		// 一个人可能学习多次
		passNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from TrainHistoryReportItem as E where E.trainBasic.id = \'" + this.getId() + "\' and E.completeCheck = 1",
				null).toString());
		completeNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from TrainHistoryReportItem as E where E.trainBasic.id = \'" + this.getId() + "\' and E.process = 100",
				null).toString());
		map.put("passNum", passNum);
		map.put("completeNum", completeNum);

		return map;
	}
	
	/*获取来源的JSON格式
	 * {
	 * sourceType:来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训,5:班级
	 * sourceId:来源id,来源对象,可能是课程，考试，问卷，学习项目，技能培训的id
	 * sourceName:来源对象名称
	 * sourceCode:来源对象编码
	 * }
	 */
	@Override
	public JSONObject getSourceJSON(){
		if(this.isPart()){
			if(this.getOwnerTrainClass() != null)
			{
				return this.getOwnerTrainClass().getSourceJSON();
			}
		}
		JSONObject ret = new JSONObject();
		ret.put("sourceType", "0");
		ret.put("sourceId", this.getId());
		ret.put("sourceName", this.getName());
		ret.put("sourceCode", this.getCode());
		return ret;
	}
	
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
		return isCompleteCredit(emp);
	}
	
	@Override
	public void getJSONRowStr(JSONObject oRow) {		

		oRow.put("asyName", this.getName());
		oRow.put("name", this.getName());
		oRow.put("code", this.getCode());
		oRow.put("id",this.getId());

		if(this.getType() != null) {
			oRow.put("typeid",this.getType().getId());
			oRow.put("type",this.getType().getName());
		}

		if (this.getStartTime() != null) {
			oRow.put("startTime",CommonHelper.formatData(this.getStartTime(),"yyyy-MM-dd HH:mm"));
		}
		if (this.getEndTime() != null) {
			oRow.put("endTime", CommonHelper.formatData(this.getEndTime(),"yyyy-MM-dd HH:mm"));
		}

		JSONObject sourceObj= this.getSourceJSON();
		if(sourceObj != null){			
			//来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训,5:班级
			oRow.put("sourceId", sourceObj.getString("sourceId"));
			oRow.put("sourceType", sourceObj.getString("sourceType"));
			oRow.put("sourceCode", sourceObj.getString("sourceCode"));
			oRow.put("sourceName", sourceObj.getString("sourceName"));
		}
		oRow.put("trainType", "Course");

	}
	
}
