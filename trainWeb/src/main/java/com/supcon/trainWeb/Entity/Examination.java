package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.TrainTypePublicDesc_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.ExaminationState_enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;
import java.io.File;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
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
public class Examination extends TrainBasic{
	
	public Examination(){
		 
		questionList=new ArrayList<>();
		setExaminationReportList(new HashSet<>());
		setExerciseReportList(new HashSet<>());
		fixPermission=false;
		passmark=60;
		checkPermission =true;
		this.setCanlookscore(true);
		setPart(false);
		fixEmployee=true;
		fixEmpAdmin=true;
		fixAdmin=true;
		setBackChackPermission(true);
		setForbidOper(false);
		setPaperRandom(false);
		setOpenAI(false);
	}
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
	
	
	
	@Column
	private	boolean isPart; //是否是其它项目的一部分
	@Column
	private	Boolean canlookscore; //成员是否可以查看成绩排行
	
	@Column
	private	Timestamp canlookscoreDate; //成绩发布时间
	
	public Timestamp getCanlookscoreDate() {
		return canlookscoreDate;
	}
	public void setCanlookscoreDate(Timestamp canlookscoreDate) {
		this.canlookscoreDate = canlookscoreDate;
	}
	@Column( nullable = true)
	private	Boolean fixEmployee; //邮件通知学员
	
	@Column( nullable = true)
	private	Boolean fixEmpAdmin; //邮件通知学员上级负责人
	
	@Column( nullable = true)
	private	Boolean fixAdmin; //邮件通知管理员
	
	
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="ownerTrainClass")
	private TrainClass ownerTrainClass;//所属考级
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="ownerTrainClassTask")
	private TrainClassTask ownerTrainClassTask;//所属考级任务
	
	 
	@Column
	private String name;//考试名称
	@Column(name="profileex")
	@Lob
	private String profile;//简介
	@Column
	private Timestamp createDate;//创建时间
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="typeid")
	private CommTree type;//考试类型
	
 
	
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinColumn(name="examination_id")
	@OrderColumn(name="ExaminationQuestionIndex") 
	
	private List<Question> questionList;
	
	
	 
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="examination_id")
	private ExamReportItem examReportItem;//考试成绩报表
	
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="uploader_id")
	private Employee creator;//创建人
	
	@OneToOne(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="examinationPaper_id")
	private ExaminationPaper paper;//试卷
	
	@OneToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)//mappedBy与JoinColumn冲突
	@JoinColumn(name="exercise_id")
	private ExaminationPaper exercise;//试卷
	
	@Column
	private long examinationTime=0;//考试时间
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private Date startTime;//考试开始期限
	
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private Date deadline;//考试结束期限
	
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="examination_id")
	private Set<ExaminationReport> examinationReportList;
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="examination_exercise_id")
	private Set<ExaminationReport> exerciseReportList;
	
	
	@Column( nullable = true)
	private	Boolean openAI; //是否开启AI评分
	
	

	public Set<ExaminationReport> getExerciseReportList() {
		return exerciseReportList;
	}
	public void setExerciseReportList(Set<ExaminationReport> exerciseReportList) {
		this.exerciseReportList = exerciseReportList;
	}

	@Column
	private AnswerState_enum answerState=AnswerState_enum.all;
	
	@Lob
	private String preExercise;
	
	@Column
	private boolean fixPermission;
	/**
	 * 工况
	 */
	@Column
	private String workSituation;
	
	@Column(nullable = true)
	private Integer fixTime=0;
	
	@Column(nullable = true)
	private Boolean checkPermission;
	@Column
	private Integer vessionTag;
	
	/**
	 * 是否允许回头查看
	 */
	@Column
	private Boolean backChackPermission;
	
	public Boolean getBackChackPermission() {
		return backChackPermission!=null?backChackPermission:false;
	}
	public void setBackChackPermission(Boolean backChackPermission) {
		this.backChackPermission = backChackPermission;
	}
	
	/**
	 * 禁止复制、粘贴、剪切
	 */
	private Boolean forbidOper;
	
	/**
	 * 试卷乱序
	 */
	private Boolean paperRandom;
	
	/*
	 * 是否开放
	 * */
	@Column( nullable = true)
	private	Boolean isOpen; 
	
	
	public Boolean getForbidOper() {
		return forbidOper!=null?forbidOper:false;
	}
	public void setForbidOper(Boolean forbidOper) {
		this.forbidOper = forbidOper;
	}
	public Boolean getPaperRandom() {
		return paperRandom!=null?paperRandom:false;
	}
	public void setPaperRandom(Boolean paperRandom) {
		this.paperRandom = paperRandom;
	}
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
	public Boolean getCheckPermission() {
		return checkPermission != null ? checkPermission : false;
	}

	public void setCheckPermission(Boolean checkPermission) {
		this.checkPermission = checkPermission;
	}

	public Integer getFixTime() {
		if(fixTime == null)
		{
			return 0;
		}
		return fixTime;
	}

	public void setFixTime(int fixTime) {
		this.fixTime = fixTime;
	}

	public String getWorkSituation() {
		return workSituation;
	}
	public void setWorkSituation(String workSituation) {
		this.workSituation = workSituation;
	}
	@Column
	private	String imgServerPath;//考试图片保存在服务器的相对路径
	
	public String getImgServerPath() {
		return imgServerPath;
	}
	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}
	public String getPreExercise() {
		return preExercise;
	}
	public void setPreExercise(String preExercise) {
		this.preExercise = preExercise;
	}
	public AnswerState_enum getAnswerState() {
		return answerState;
	}
	public void setAnswerState(AnswerState_enum answerState) {
		this.answerState = answerState;
	}
	public Date getStartTime() {
		if(super.getStartTimeTamp()!=null) {
			return super.getStartTimeTamp();
		}
		return startTime;
	}
	public void setStartTime(Date startTime) {
		this.setStartTimeTamp(startTime);
		this.startTime = startTime ;
	}
	public Date getDeadline() {
		if(super.getEndTimeTamp()!=null) {
			return super.getEndTimeTamp();
		}
		return deadline;
	}
 
	public void setDeadline(Date startTime) {
		this.setEndTimeTamp(startTime);
		this.deadline = startTime ;
	}
	
	public long getExaminationTime() {
		return examinationTime;
	}
	public void setExaminationTime(long examinationTime) {
		this.examinationTime = examinationTime;
	}
	@Column
	private	TrainState state;

	@Column
	private double passmark;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="hExamination_id")
	@OrderColumn(name = "historyVessionIndex")
	private List<Examination> historyVession;
	
	@ManyToOne(fetch = FetchType.LAZY )
	private Examination parent;
	
	
    public List<Examination> getHistoryVession() {
		return historyVession;
	}

	public void setHistoryVession(List<Examination> historyVession) {
		this.historyVession = historyVession;
	}

	public Examination getParent() {
		return parent;
	}

	public void setParent(Examination parent) {
		this.parent = parent;
	}

	public void setFixTime(Integer fixTime) {
		this.fixTime = fixTime;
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

	//抓拍次数
	@Column(nullable = true)
	private Integer snapTime=0;
	
	//是否抓拍
	@Column(nullable = true)
	private Boolean snapPermission;
	
	//切换次数
	@Column(nullable = true)
	private Integer switchTime=0;
	
	//是否限制切换
	@Column(nullable = true)
	private Boolean switchPermission;
	
	//在线验证次数
	@Column(nullable = true)
	private Integer checkOnlineTime=0;
	
	//是否允许在线验证
	@Column(nullable = true)
	private Boolean checkOnlinePermission;

	// 是否为等级认定考试
	@Column(nullable = true)
	private Boolean isLevelBank;

	public Boolean getLevelBank() {
		return isLevelBank == null ? false : isLevelBank;
	}

	public void setLevelBank(Boolean levelBank) {
		isLevelBank = levelBank;
	}

	public Integer getSnapTime() {
		if(snapTime == null)
		{
			return 0;
		}
		return snapTime;
 	}
	
	public void setSnapTime(Integer snapTime) {
		this.snapTime = snapTime;
	}
	public Boolean getSnapPermission() {
		return snapPermission != null ? snapPermission : false;
	}
	public void setSnapPermission(Boolean snapPermission) {
		this.snapPermission = snapPermission;
	}


	public Integer getSwitchTime() {
		return switchTime;
	}
	public void setSwitchTime(Integer switchTime) {
		this.switchTime = switchTime;
	}
	public Boolean getSwitchPermission() {
		return switchPermission != null ?switchPermission : false;
	}
	public void setSwitchPermission(Boolean switchPermission) {
		this.switchPermission = switchPermission;
	}

	public Integer getCheckOnlineTime() {
		return checkOnlineTime;
	}
	public void setCheckOnlineTime(Integer checkOnlineTime) {
		this.checkOnlineTime = checkOnlineTime;
	}
	public Boolean getCheckOnlinePermission() {
		return checkOnlinePermission != null ? checkOnlinePermission : false;
	}
	public void setCheckOnlinePermission(Boolean checkOnlinePermission) {
		this.checkOnlinePermission = checkOnlinePermission;
	}



	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="Examination_Employee",joinColumns={@JoinColumn(name="Examination_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;

	public TrainClassTask getOwnerTrainClassTask() {
		return ownerTrainClassTask;
	}
	public void setOwnerTrainClassTask(TrainClassTask ownerTrainClassTask) {
		this.ownerTrainClassTask = ownerTrainClassTask;
	}
	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}
	
	public String getStateText()
	{
		 if(state == TrainState.nopublish)
		 {
			 return ""+LangHelper.getMessage("4000_10")+"";
		 }
		 return ""+LangHelper.getMessage("auto_1670")+"";
	}
	 
	public TrainState getState() {
		return state;
	}
	public void setState(TrainState state) {
		this.state = state;
	}
	public ExaminationPaper getPaper() {
		return paper;
	}
	public void setPaper(ExaminationPaper paper) {
		this.paper = paper;
	}
	public Timestamp getCreateDate() {
		return createDate;
	}
	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}
	public Employee getCreator() {
		return creator;
	}
	public void setCreator(Employee creator) {
		this.creator = creator;
	}
	/**
	 * 返回创建人
	 */
	@Override
	public Employee getCreater() {
		
		return this.creator;
	}
	
	@Override
	public List<Question> getQuestionList() {
		return questionList;
	}
	public List<Question> getQuestionList(BaseDaoNoGenerics dao) {
		 return dao.findByHQL("from Question  where ownerExamination.id=\'"+this.getId()+"\'", Question.class);
			
	}
	
	@Transient
	public DataDictionaryItem tempTag;
	public List<Question> getQuestionTempList(RedisListUtil redisListUtil) {
		List<String> strQuestionList =	 getQuestionList(redisListUtil);
		List<Question> questionList = new ArrayList<Question>();
		for(String iter : strQuestionList)
		{
			JSONObject temp = JSON.parseObject(iter);
			questionList.add(  Question.createFromJsonData(temp) );
		}
		return questionList;

	}

	public List<String> getQuestionList(RedisListUtil redisListUtil) {
	 
		String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
					,  this.getId()+ "_querygetQuestionList" );
		
		redisListUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
				,  this.getId()+ "_getQuestionList" ),  key);
		
		
		
		return	redisListUtil.get(key 
				,  (dao)->{
					
					List<String> list = new ArrayList<String>();
					
					for(Question iter : questionList)
					{
						
						 
						list.add(iter.getJsonData().toJSONString());
						
					}
					
					 
					return list;
					
				});
			
		
 
	}
	
	
	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}
	public String getProfile() {
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}
	@Override
	public CommTree getType() {
		return type != null ? type : new CommTree();
	}
	public void setType(CommTree type) {
		this.type = type;
	}
	 
	@Override
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.setCommonName(name);
		this.name = name;
	}
	/*@ElementCollection
	@CollectionTable(name="runtimeState")
	@MapKeyColumn(name="employee_Id")
	@Column(name="examRuntime_State")
	private Map<Employee,ExamError_enum> exam_runtime_State;*/
	
	/*public Map<Employee, ExamError_enum> getExam_runtime_State() {
		return exam_runtime_State;
	}
	public void setExam_runtime_State(Map<Employee, ExamError_enum> exam_runtime_State) {
		this.exam_runtime_State = exam_runtime_State;
	}*/
	
	public Set<ExaminationReport> getExaminationReportList() {
		return examinationReportList;
	}
	public Boolean getIsOpen() {
		return isOpen;
	}
	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}
	
	public Boolean getOpenAI() {
		return openAI != null ? openAI : false;
	}
	
	public void setOpenAI(Boolean openAI) {
		this.openAI = openAI;
	}
	
	public void setExaminationReportList(Set<ExaminationReport> examinationReportList) {
		this.examinationReportList = examinationReportList;
	}
	public List<ExaminationReport> getEmployeeReportList(String id) {
		// TODO Auto-generated method stub
		
		return getEmployeeReportList(id, false);
		
	}
	public List<ExaminationReport> getEmployeeReportList(List<Employee> es) {
		// TODO Auto-generated method stub
		List<ExaminationReport> eReport=new ArrayList<>();
		for (Employee e : es) {
			eReport.add(lastExaminateReport(e));
		}
		return eReport;
	}
	public List<ExaminationReport> getEmployeeReportList(String id, boolean onlyExam/*仅考试*/) {
		// TODO Auto-generated method stub
		List<ExaminationReport> examinationReports=new ArrayList<ExaminationReport>();
		
		for (ExaminationReport examinationReport : this.getExaminationReportList()) {
			
		
			if(examinationReport.getEmployee().getId().equals(id)) {
		
				if(!examinationReport.getValidate()) {
					continue;
				}
				if(onlyExam )
				{
					if(  examinationReport.getReportType().equals(Report_type.EXAMINATION))
					{
						examinationReports.add(examinationReport);		
					}
					
				}
				else
				{
					examinationReports.add(examinationReport);
				}
				
				
				
				
			}
		}
		Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
			@Override
			public int compare(ExaminationReport o1, ExaminationReport o2) {
				// TODO Auto-generated method stub
				return o1.getEndTime().compareTo(o2.getEndTime());
			}
		};
		//按完成时间排序
		examinationReports.sort(reportComparator);
		return examinationReports;
	}
	
	 
	public double getPassmark() {
		return passmark;
	}
	public void setPassmark(double passmark) {
		this.passmark = passmark;
	}
	public ExaminationPaper getExercise() {
		return exercise;
	}
	public void setExercise(ExaminationPaper exercise) {
		this.exercise = exercise;
	}
	public boolean getFixPermission() {
		return fixPermission;
	}
	public void setFixPermission(boolean fixPermission) {
		this.fixPermission = fixPermission;
	}
	
	//获取指定员工是否参与考试
	public boolean hasExaminate(Employee employee)
	{
		List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId());
		if(e_Report.size()>0) {
			return true;
		/*	for (ExaminationReport e_report : e_Report) {
				
				if(e_report.getReportType()== Report_type.EXAMINATION) { 
					  return true;
				}
			}*/
			
		}
		return false;
	}
	//获取指定员工最后一次考试的成绩
	public double lastExaminateScore(Employee employee)
	{
		List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId());
		if(e_Report.size()>0) {
			 
		 
			for (int i=e_Report.size()-1; i>=0; i--) {
				
				if(e_Report.get(i).getReportType()== Report_type.EXAMINATION) { 
					  
					if(e_Report.get(i).isMarkingState()) {
						
						return e_Report.get(i).getNowScore();	
					}
				}
			}
			
		}
		return 0;
	}
	//获取指定员工最后一次已批阅考试的报告
	public ExaminationReport lastExaminateReport(Employee employee)
	{
		List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId());
		if(e_Report.size()>0) {
			
			e_Report=e_Report.stream().filter(x->x.isMarkingState()).collect(Collectors.toList());
			
			if(e_Report.size()>0) {
				
				return e_Report.stream().max(Comparator.comparing(ExaminationReport::getNowScore)).get();
			}
		}
		return null;
	}
	//获取指定员工最后一次考试的报告
	public ExaminationReport lastExaminateReport_unlimitMark(Employee employee)
	{
		List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId());
		if(e_Report.size()>0) {
			 
			for (int i=e_Report.size()-1; i>=0; i--) {
				
				if(e_Report.get(i).getReportType()== Report_type.EXAMINATION) { 
					  
					return e_Report.get(i);	
				}
			}
			
		}
		return null;
	}
	@Override
	public List<Employee> getEmployeeMemberList(   BaseDaoNoGenerics dao,Boolean bSate  )
	{
		if(this.getOwnerTrainClass() != null)
		{
		return	this.getOwnerTrainClass().getEmployeeMemberList(dao,bSate);
		}
		
		return super.getEmployeeMemberList(dao,bSate);
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(Session  session, BaseDaoNoGenerics dao,Boolean bSate )
	{
		if(this.getOwnerTrainClass() != null)
		{
		return	this.getOwnerTrainClass().getEmployeeMemberList(session,dao,bSate);
		}
		
		return super.getEmployeeMemberList(session,dao,bSate);
	}
	 
	
	//是否允许考试,ignoreFix表示是否忽略补考，ture:忽略补考，考试完后不可再次考试;false:不忽略补考
	public boolean canExaminate(Employee employee,boolean ignoreFix)
	{
		
		 
	 
			if( getStartTime()!=null&& getStartTime().getTime()> (CommonHelper.getNew()).getTime()) {
				//temp.put("overTime",true);
				return false;
			}
			
			if( getDeadline()!=null&& getDeadline().getTime() <= ( CommonHelper.getNew()).getTime() ){
			 
					return false;
			 }
	 
		 
		List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId(),true);
		if(e_Report.size()>0) {
			
			 
			int nCount = e_Report.size(); 
			//加入所有报告都无效
			if(e_Report.stream().allMatch(x->!x.getValidate())){
				
				return true;
			}
		 
			{
				if( getFixPermission() && !ignoreFix) //能够补考，同时不忽略补考
				{
					if( getFixTime() > nCount - 1 )
						
						
					{
						return true;
					}
					else
					{
						return false;
					}
				}
				else
				{
					return  nCount == 0; 
				}
			}
		}
		 
		return true;
		 
		 
	}
	//是否允许考试,ignoreFix表示是否忽略补考，ture:忽略补考，考试完后不可再次考试;false:不忽略补考
		public boolean canExaminate(RedisStringUtil redisStringUtil, Employee employee,boolean ignoreFix)
		{
			
			 
		 
				if( getStartTime()!=null&& getStartTime().getTime()> (CommonHelper.getNew()).getTime()) {
					//temp.put("overTime",true);
					return false;
				}
				
				if( getDeadline()!=null&& getDeadline().getTime() <= ( CommonHelper.getNew()).getTime() ){
				 
						return false;
				 }
		 
				String strKey =  RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,ExaminationPaper.class.getSimpleName()
						,  this.getId()+ignoreFix+"_"+ employee.getId() + "canExaminate" );
				
				redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName() +"_ExaminationReportList", this.getId() + employee.getId()  ), strKey);
				
				
				redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName()  , this.getId()   ), strKey);
				
				
				return	redisStringUtil.get(
						strKey
						 
						 
						,  (dao)->{
							
							List<ExaminationReport> e_Report=getEmployeeReportList(employee.getId(),true);
							if(e_Report.size()>0) {
								
								
								 
								int nCount = e_Report.size(); 
								//加入所有报告都无效
								if(e_Report.stream().allMatch(x->!x.getValidate())){
									
									return "1";
								}
							 
								{
									if( getFixPermission() && !ignoreFix) //能够补考，同时不忽略补考
									{
										if( getFixTime() > nCount - 1 )
											
											
										{
											return "1";
										}
										else
										{
											return "0";
										}
									}
									else
									{
										return  nCount == 0 ? "1":"0"; 
									}
								}
							}
							 
							return "1";
							
							
						}).equals("1");
				
				
	
			 
			 
		}
	public Examination getClone(Session session,BaseDaoNoGenerics baseDaoNoGenerics, Map<String, String> paperIdMap) throws Exception {
		Examination e=(Examination)super.clone();
		e.setId(UUID.randomUUID().toString());
		e.setExaminationReportList(new HashSet<>());
		e.setQuestionList(new ArrayList<>());
		e.setAdminSet(new HashSet<>());
//		e.setExam_runtime_State(new HashMap<>());
		e.setHistoryVession(new ArrayList<>());
		e.setExerciseReportList(new HashSet<>());
		e.setParent(null);
		e.setExamReportItem(null);
		e.setIsClose(false);
		e.setCourseMemberList(new ArrayList<>());
		e.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		e.setHandlers(new HashSet<Employee>());
		e.setStudyGRTask(null);
		e.setMedalSet(new HashSet<TrainingMedal>());
		e.setCertSet(new HashSet<TrainingCert>());
		Map<String,String> questionIdsMap=new HashMap<String,String>();//map记录原始题目id,和当前题目id的集合
		//复制题目
		List<Question> questions=this.getQuestionList();//复制前的题目
		List<Question> copyQuestions=e.getQuestionList();	
		for (Question question : questions) {
			Question copyQuestion=question.cloneQuestion(session,baseDaoNoGenerics,true);
			questionIdsMap.put(question.getId(), copyQuestion.getId());
			baseDaoNoGenerics.save(session,copyQuestion);	
			copyQuestions.add(copyQuestion);
		}
		//复制前操作
		super.preCopyOper(e);
		baseDaoNoGenerics.save(session, e);
		//复制试卷
		if(this.getPaper()!=null) {
			//复制试卷配置和试卷题目
			ExaminationPaper copyExaminationPaper = null;
			if (paperIdMap == null) {
				copyExaminationPaper = this.paper.getClone(session, baseDaoNoGenerics);
			} else {
				copyExaminationPaper = this.paper.getCloneForCompetition(session, baseDaoNoGenerics, paperIdMap);
			}
			copyExaminationPaper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(baseDaoNoGenerics, session));			

			copyExaminationPaper.setExamination(e);
			
			e.setPaper(copyExaminationPaper);

			for (Question question :this.getPaper().getQuestions()) {
				
				Question copyPaperQuestion;
				try {
					copyPaperQuestion = question.cloneQuestion(session,baseDaoNoGenerics,true);
					copyPaperQuestion.setCloneSourceId(questionIdsMap.get(question.getCloneSourceId()));
					baseDaoNoGenerics.save(session,copyPaperQuestion);
					
					e.getPaper().getQuestions().add(copyPaperQuestion);
				} catch (Exception e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
			}
		}
		//复制考试练习
		if(e.getExercise()!=null){
			ExaminationPaper copyExaminationExercise=this.getExercise().getClone(session,  baseDaoNoGenerics);
			copyExaminationExercise.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(baseDaoNoGenerics, session));
			e.setExercise(copyExaminationExercise);//考试管理练习，需要考试这边更新关系	
		}

		//复制权限管理员
		for (Employee employee : adminSet) {
			e.getAdminSet().add(employee);
		}
		ExamEmployeeRunState ers=new ExamEmployeeRunState();
		ers.setExamination(e);
		baseDaoNoGenerics.save(session, ers);
		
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
	public Examination copy(Session session,BaseDaoNoGenerics baseDaoNoGenerics,Boolean copyMember) throws Exception {
		Examination copyExamination=this.getClone(session,baseDaoNoGenerics, null);
		
		copyExamination.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );
		copyExamination.setPubState(false);
		copyExamination.setIsClose(false);
		copyExamination.setCreateDate(new Timestamp(System.currentTimeMillis()));//替换为现在时间
		copyExamination.setCreator(baseDaoNoGenerics.findById(session,GlobalInfo.getUserInfo(), Employee.class));
		
		if(copyExamination.getImgServerPath() != null && !copyExamination.getImgServerPath().trim().isEmpty() ){
			//复制图像文件，防止两个对象共用一个文件
			String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(copyExamination.getImgServerPath()));
			if(!newPath.isEmpty()){
				copyExamination.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, copyExamination.getImgServerPath());
			}else{
				copyExamination.setImgServerPath(null);
			}
		}

		copyExamination.setCourseMemberList(new ArrayList<>());
		
		baseDaoNoGenerics.save(session,copyExamination);
		
		//复制保存人员
		if(copyMember) {
			for ( MemberBasic examinationMember : this.getCourseMemberListEx() ) {
				ExaminationMember member = (ExaminationMember)   examinationMember.getCopy();
				member.setExaminationReport(new ArrayList<ExaminationReport>());
				member.setExminationState(ExaminationState_enum.NotStarted);
				member.setExamination(copyExamination);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				member.setAddTime(new Timestamp(System.currentTimeMillis()));
				baseDaoNoGenerics.save(session,member);
				copyExamination.getCourseMemberAllList().add(member);

			}
		} 
		//复制题目
	/*	List<Question> questions=this.getQuestionList();
		List<Question> copyQuestions=copyExamination.getQuestionList();
		
		for (Question question : questions) {
			Question copyQuestion=question.cloneQuestion(session,baseDaoNoGenerics);
			
			baseDaoNoGenerics.save(session,copyQuestion);
			
			copyQuestions.add(copyQuestion);
		}*/
		//复制试卷
		if(getPaper()!=null) {
			//复制试卷配置和试卷题目
		/*	baseDaoNoGenerics.save(session,copyExamination.getPaper());
			
			copyExamination.getPaper().setExaminationPaperSettingNodes(new ArrayList<>());
			for (ExaminationPaperSettingNode examinationPaperSettingNode :  getPaper().getExaminationPaperSettingNodes()) {
				
				//examinationPaperSettingNode.setId(null);
				
				ExaminationPaperSettingNode node =  examinationPaperSettingNode.clone(); 
				baseDaoNoGenerics.save(session,node);
				copyExamination.getPaper().getExaminationPaperSettingNodes().add(node);
				
			}
			//复制试卷题目
			for (Question question :this.getPaper().getQuestions()) {
				
				Question copyPaperQuestion=question.cloneQuestion(session,baseDaoNoGenerics);
				
				baseDaoNoGenerics.save(session,copyPaperQuestion);
				
				copyExamination.getPaper().getQuestions().add(copyPaperQuestion);
			}
			baseDaoNoGenerics.save(session,copyExamination.getPaper());*/
		}
		//复制考试练习
		
		copyExamination.setCode(GlobleCodeMsg.getInstance().getMaxExaminationStr(baseDaoNoGenerics,session));

		
		return copyExamination;
	}

	public Examination copyForCompetition(Session session, BaseDaoNoGenerics baseDaoNoGenerics, Boolean copyMember, Map<String, String> paperIdMap) throws Exception {
		Examination copyExamination = this.getClone(session, baseDaoNoGenerics, paperIdMap);

		copyExamination.setSourceId(this.getSourceId() != null ? this.getSourceId() : this.getId());
		copyExamination.setPubState(false);
		copyExamination.setIsClose(false);
		copyExamination.setCreateDate(new Timestamp(System.currentTimeMillis()));    // 替换为现在时间
		copyExamination.setCreator(baseDaoNoGenerics.findById(session, GlobalInfo.getUserInfo(), Employee.class));
		if (StringUtils.isNotBlank(copyExamination.getImgServerPath())) {
			//复制图像文件，防止两个对象共用一个文件
			String newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(copyExamination.getImgServerPath()));
			if (!newPath.isEmpty()) {
				copyExamination.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, copyExamination.getImgServerPath());
			} else {
				copyExamination.setImgServerPath(null);
			}
		}
		copyExamination.setCourseMemberList(new ArrayList<>());
		baseDaoNoGenerics.save(session, copyExamination);
		//复制保存人员
		if (copyMember) {
			for (MemberBasic examinationMember : this.getCourseMemberListEx()) {
				ExaminationMember member = (ExaminationMember) examinationMember.getCopy();
				member.setExaminationReport(new ArrayList<ExaminationReport>());
				member.setExminationState(ExaminationState_enum.NotStarted);
				member.setExamination(copyExamination);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				member.setAddTime(new Timestamp(System.currentTimeMillis()));
				baseDaoNoGenerics.save(session,member);
				copyExamination.getCourseMemberAllList().add(member);
			}
		}
		copyExamination.setCode(GlobleCodeMsg.getInstance().getMaxExaminationStr(baseDaoNoGenerics,session));

		return copyExamination;
	}

	public boolean isPart() {
		return isPart;
	}
	public void setPart(boolean isPart) {
		this.isPart = isPart;
	}
	public TrainClass getOwnerTrainClass() {
		return ownerTrainClass;
	}
	public void setOwnerTrainClass(TrainClass ownerTrainClass) {
		this.ownerTrainClass = ownerTrainClass;
	}
	public double getProcess(Employee employee) {
		// TODO Auto-generated method stub
		
	 
	return 	this.hasExaminate(employee) ?100:0;
		
		
	}
	public Boolean isWithinTimeFrame() throws ParseException {
		if (this.getStartTime() != null
				&& this.getStartTime().getTime() > CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {
			
			return false;
		}
		if (this.getDeadline() != null
				&& this.getDeadline().getTime() < CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {

			return false;
		}
		return true;
		
	}
	
	 
	
	public int getPassNumber(BaseDaoNoGenerics dao  ) {
		// TODO Auto-generated method stub
		int total = 0;
		 
		for(Employee iter : this.getEmployeeMemberList(dao,true))
		{
			 
			{
				
				if(this.getPaper() != null)
				{
					if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
					{
						if(this.lastExaminateScore(iter) >= 
								(this.lastExaminateReport(iter)!=null?this.lastExaminateReport(iter).getAllScore()* this.getPassmark() / 100:0))
						{
							total++;
						}

					}
				}
				
			}
			 
		}
		return total;
	}
	public int getPassNumber(Session session,BaseDaoNoGenerics dao  ) {
		return getPassNumber(session,dao,null);
	}
	public int getPassNumber(Session session,BaseDaoNoGenerics dao,List<Employee> emps) {

		int total = 0;
		List<Employee> es=emps!=null?emps:this.getEmployeeMemberList(session, dao, true);
		for(Employee iter : es)
		{
			{
				if(this.getPaper() != null)
				{
					if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
					{
						if(this.lastExaminateScore(iter) >= 
								(this.lastExaminateReport(iter)!=null?this.lastExaminateReport(iter).getAllScore()* this.getPassmark() / 100:0))
						{
							total++;
						}

					}
				}
				
			}
			 
		}
		return total;
	}
	public double getPassAigo(BaseDaoNoGenerics dao) {
		// TODO Auto-generated method stub
	 double examNumber =	getExaminationNumber(dao);
	 if(examNumber > 0)
	 {
		 return  (getPassNumber(dao) / examNumber) * 100;
	 }
	 
		return 0;
	}
	
	public double getAvgScore(BaseDaoNoGenericsImp dao, Session session) {
		return getAvgScore(dao,session,null);
	}
	public double getAvgScore(BaseDaoNoGenericsImp dao, Session session,List<Employee> emps) {
		
		int total = 0;
		double totalScore=0;
		List<Employee> es=emps!=null?emps:this.getEmployeeMemberList(session, dao, true);
		for(Employee iter : es)
		{
			{
				
				if(this.getPaper() != null)
				{
					if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
					{
						totalScore +=  this.lastExaminateScore(iter); 
						total++; 
					}
				}
				
			}
		}
		if(total == 0)
		{
			return 0;
		}
		return totalScore/total;
	}
	
	public double getAvgScore(BaseDaoNoGenerics dao) {
		// TODO Auto-generated method stub
		int total = 0;
		double totalScore=0;
		 
		for(Employee iter : this.getEmployeeMemberList(dao,true))
		{
			 
			{
				
				if(this.getPaper() != null)
				{
					if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
					{
						totalScore +=  this.lastExaminateReport(iter).getNowScore()/this.lastExaminateReport(iter).getAllScore(); ; 
						total++; 
					}
				}
				
			}
			 
		}
		if(total == 0)
		{
			return 0;
		}
		return 100*totalScore/total;
	}
	public double getAvgScore_Employee(List<Employee> employees) {
		int total =0;// employees.size();
		double totalScore=0;
		for(Employee iter : employees)
		{
				if(this.getPaper() != null)
				{
					if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
					{
						totalScore +=  this.lastExaminateReport(iter).getNowScore()/this.lastExaminateReport(iter).getAllScore(); ; 
						total++; 
					}
				}
		}
		if(total == 0)
		{
			return 0;
		}
		return  Double.parseDouble( CommonHelper.roundNoOf( 100*totalScore/total,2));
	}	
	/**获取部门平均分
	 * @return
	 */
	public double getAvgScore_Department(Department department,Boolean isLeave) {
		
		return getAvgScore_Employee(department.getEmployeeList(isLeave));
	}
	public List<Department> getDepartmentsMember(BaseDaoNoGenericsImp dao){

			return this.getOutDepartment(dao);
	}
	public int getExaminationNumber(BaseDaoNoGenerics dao) {
		// TODO Auto-generated method stub
		int total = 0;
	    for(Employee iter : this.getEmployeeMemberList(dao,true))
		{
			 
			 
			
			if(this.getPaper() != null)
			{
				if(this.hasExaminate(iter ))
				{
					 
					{
						total++;
					}
				}
			}
				
			 
			 
		}
		return total;
	}
	
	public int getExaminationNumber(Session session, BaseDaoNoGenerics dao) {

		return getExaminationNumber(session,dao,null);
	}
	/**外部传入筛选过的emps
	 * @param session
	 * @param dao
	 * @param emps
	 * @return
	 */
	public int getExaminationNumber(Session session, BaseDaoNoGenerics dao,List<Employee> emps) {

		int total = 0;
		
		List<Employee> es=emps!=null?emps:this.getEmployeeMemberList(session, dao, true);
		
		for (Employee iter : es) {
			
			if (this.getPaper() != null) {
				if (this.hasExaminate(iter)) {

					total++;
				}
			}
		}
		return total;
	}
	

	public Boolean getCanlookscore() {
		if(canlookscore == null)
		{
			return true;
		}
		return canlookscore;
	}

	public void setCanlookscore(Boolean canlookscore) {
		this.canlookscore = canlookscore;
	}

	public double lastExaminatePassRate(Employee employee) {
		
		return this.lastExaminateReport(employee)!=null?
				this.lastExaminateReport(employee).getAllScore()!=0
				?this.lastExaminateReport(employee).getNowScore()/this.lastExaminateReport(employee).getAllScore():100
				:0;
		//this.lastExaminateScore(employee)/this.getpa;
	}
	public boolean isPass_Employee(Employee employee) {
		
		return this.lastExaminateReport(employee)!=null?this.lastExaminateReport(employee).isPass():false;
		//this.lastExaminateScore(employee)/this.getpa;
	}
	public double getPassRate_Department(Department department) {
		List<Employee> es=department.getEmployeeList(true);
		
		return getPssRate_Employee(es);
	}
	public double getPssRate_Employee(List<Employee> employees) {
		int total = 0;
		int totalMember=0;
		for(Employee e : employees)
		{		
			if(hasExaminate(e)) {
				totalMember++;
				if(isPass_Employee(e)) {
					total++; 
				}
			}
		}
		if(totalMember == 0)
		{
			return 0;
		}
		return Double.parseDouble(CommonHelper.roundNoOf( (double)(total*100/totalMember) ,2));
	}	
	public void reportScoreDistribution(BaseDaoNoGenericsImp dao, JSONObject dyInfo, JSONArray distances) {
		// TODO Auto-generated method stub
		
		 
		  
		if(getExaminationReportList().size() == 0)
		{
			return;
		}
			
		int _1=0;
		int _2=0;
		int _3=0;
		int _4=0;
		int nCount = 0;
		int examCount=0;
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
	 for(Employee employee: getEmployeeMemberList(dao,true))
	 {
		 if(!hasExaminate(employee)) {
			 continue;
		 }
		 ExaminationReport iter=lastExaminateReport(employee);
		 examCount++;
		 if(iter==null)
		 {
			 continue;
		 }
		 nCount++;
		double aigo =iter.getAllScore()!=0?iter.getNowScore() / iter.getAllScore() * 100:100;
		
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

	 	dyInfo.put("number", examCount);

		if(nCount == 0)
		{
			return;
		}
	 dyInfo.put("_1", String.format("%.1f", _1*100.0/nCount));
	 dyInfo.put("_2", String.format("%.1f", _2*100.0/nCount));
	 dyInfo.put("_3", String.format("%.1f", _3*100.0/nCount));
	 dyInfo.put("_4", String.format("%.1f", _4*100.0/nCount));
	}

	public Double getExamedRate_Employee(List<Employee> employeeList) {
		int total=0;
		for (Employee e : employeeList) {
			
			if(this.lastExaminateReport(e)!=null) {
				total++;
			}
		}
		
		return employeeList.size()>0?Double.parseDouble(CommonHelper.roundNoOf((double)(total*100/employeeList.size()), 2)):0;
	}	
	public Double getExamedWrongRate_Employee(List<Employee> employeeList) {
		int total=0;
		double wrongTotal=0;
		//统计错题率
		Set<ExaminationReport> eps=this.getExaminationReportList().stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
	
		for (ExaminationReport ep : eps) {
			if(ep.getAnswerList().size()>0) {
				long count=ep.getAnswerList().stream().filter(x->x.getIsRight()==null||!x.getIsRight()).count();
				wrongTotal+=100*count/ep.getAnswerList().size();
				total++;
			}
		}
		return employeeList.size()>0&&total>0?new BigDecimal(wrongTotal/total).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue():0;
	}	
	//最高分
	public Double getExamedHighScore_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getExaminationReportList().stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());

		Optional<ExaminationReport> oeps=eps.stream().max(Comparator.comparing(ExaminationReport::getScoreRate));
		if(oeps.isPresent()) {
			
			return oeps.get().getScoreRate();
		}
		return 0d;
	}	
	//最低分
	public Double getExamedLowerScore_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getExaminationReportList().stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
		if(eps.size()==0) {
			return 0d;
		}
		Double lower=eps.stream().min(Comparator.comparing(ExaminationReport::getScoreRate)).get().getScoreRate();
		return lower;
	}	
	//难度系数
	public Double getExamedDiffRate_Employee(List<Employee> employeeList) {
		
		double diffRate=this.getAvgScore_Employee(employeeList)/100;
		
		return Double.parseDouble(CommonHelper.roundNoOf(1-diffRate, 2)) ;
	}	
	//标准差
	public Double getExamedStandardX_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getExaminationReportList().stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
		if(eps.size()==0) {
			return 0d;
		}
		//平均分
		double average=this.getAvgScore_Employee(employeeList);
		//方差
		double fx=0d;
		for(ExaminationReport ep:eps){
			fx+=(ep.getScoreRate()-average)*(ep.getScoreRate()-average);
		}
		//标准差
		return Double.parseDouble(CommonHelper.roundNoOf(Math.sqrt(fx/eps.size()), 2)) ;
	}	
	//区分度
	public Double getExamedpartRate_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getExaminationReportList().stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
		
		if(eps.size()==0) {
			return 0d;
		}
		//区分度 默认高分组前25%在该考试的通过率 低分组后25%在该考试的通过率
		double ph=0;
		double pd=0;
		int lsize=(int) (eps.size()*0.25);
		
		if(eps.size()*0.25>lsize) {
			lsize++;
		}
		//按分数排序
		List<ExaminationReport> le=eps.stream().sorted(Comparator.comparing(ExaminationReport::getScoreRate).reversed()).collect(Collectors.toList());

		List<ExaminationReport> pe=le.subList(0,lsize);

		List<ExaminationReport> de=le.subList(eps.size()-lsize,eps.size());

		ph=pe.stream().filter(x->x.isPass()).count()/eps.size();

		pd=de.stream().filter(x->x.isPass()).count()/eps.size();
		
		return Double.parseDouble(CommonHelper.roundNoOf( ph-pd ,2));
	}	
	public List<ExaminationReport> getEmployeeReportList(Employee employee) {
		// TODO Auto-generated method stub
		List<ExaminationReport> examinationReports=new ArrayList<ExaminationReport>();
		
		for (ExaminationReport examinationReport : this.getExaminationReportList()) {
			
			if(examinationReport.getEmployee().equals(employee)) {
				
				examinationReports.add(examinationReport);
			}
		}
		Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
			@Override
			public int compare(ExaminationReport o1, ExaminationReport o2) {
				
				return o1.getEndTime().compareTo(o2.getEndTime());
			}
		};
		//按完成时间排序
		examinationReports.sort(reportComparator);
		return examinationReports;
	}
	public List<Department> getDepartment(BaseDaoNoGenericsImp dao) {

		return this.getOutDepartment(dao);
}
 
	public HashMap<Department, List<Employee>> getDepartmentMemberMap(BaseDaoNoGenerics dao,Boolean isLeave){
		//返回该考试相同部门的人员集合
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

	public void reportScoreDistribution2(JSONArray dyAry,BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub

		List<ExaminationReport> reports=new ArrayList<>();
		List<Employee> emps=this.getOwnerTrainClass() !=null ? this.getOwnerTrainClass().getEmployeeMemberList(dao,true) : this.getEmployeeMemberList(dao,true); 
		for (Employee e : emps) {
			if(lastExaminateReport(e)!=null) {
				reports.add(lastExaminateReport(e));
			}
		}
		for(int i= reports.size()-1; i>=0; i--)
		{
			 
			for(int j=0; j<reports.get(i).getAnswerList().size(); ++j)
			{
			
				for( DataDictionaryItem Diter :  reports.get(i).getAnswerList().get(j).getQuestion().getTags())
				{
					
					 JSONObject item = new JSONObject();
					 item.put("dep", reports.get(i).getEmployee().getDepartment().getName());
					 item.put("depid", reports.get(i).getEmployee().getDepartment().getId() );
					 item.put("title", Diter.getName());
					 item.put("titleid", Diter.getId() );
					 item.put("score",   reports.get(i).getAnswerList().get(j).getScore() );
					 item.put("employeid",   reports.get(i).getEmployee().getId());
					 dyAry.add(item);
				}
			}			
		}
	 
	}

	public boolean hasExecute(ExaminationMember examinationMember) {
		// TODO Auto-generated method stub
		
		if(examinationMember.getEmployee() != null && !examinationMember.getEmployee().getDeleted())
		{
			if(this.hasExaminate(examinationMember.getEmployee()))
			{
				return true;
			}
		}
		if(examinationMember.getDepartment() != null && !examinationMember.getDepartment().getDeleted())
		{
			for(Employee iter : examinationMember.getDepartment().getEmployeeListEx())
			{
				if(this.hasExaminate(iter))
				{
					return true;
				}
			}
		}
		if(examinationMember.getQuarters()!= null && !examinationMember.getQuarters().getIsDel())
		{
			Set<Employee> memberMap =examinationMember.getQuarters().getEmployeeMapEx();
			for(Employee iter : memberMap)
			{
				if( this.hasExaminate(iter))
				{
					return true;
				}
			}
		}
		 
		return false;
	}
	public ExamReportItem getExamReportItem() {
		return examReportItem;
	}
	public void setExamReportItem(ExamReportItem examReportItem) {
		this.examReportItem = examReportItem;
	}
	@Override
	public boolean updateTrainHistory(TrainHistoryReportItem tt,Employee e) {
		
		ExaminationReport ep = this.lastExaminateReport(e);

		if(tt.getAnswerid()!=null&&!tt.getAnswerid().isEmpty()) {
			for (ExaminationReport er : this.getExaminationReportList()) {
				if(er.getId().equals(tt.getAnswerid())) {
					ep=er;
					break;
				}
			}
		}
		
		tt.setType(1);
		
		if(ep==null||!ep.getValidate()) {
			
			return false;
		}
		
		tt.setProcess(ep.getScorePecent());
		
		tt.setTargetId(ep.getId());
		
		tt.setUseTime(ep.getUseTime() / 1000);

		tt.setEndtime(ep.getEndTime());
		
		tt.setAssessScore(Float.parseFloat(ep.getNowScore().toString()));
		
		tt.setHourTime(0f);
		
		tt.setE_times(this.getEmployeeReportList(e).size());
		
		tt.setTrain_state(ep.isPass());
		
		tt.setE_result(ep.getScorePecent());
		
		tt.setRemark(this.getProfile());
		
		JSONObject obj =this.getSourceJSON();
		if(obj != null){
			tt.setSourceFromJSONStr(obj.toJSONString());
		}
		
		return true;
		
	}
	public boolean checkPaperState() {
		
		return checkPaperState(this.getExercise())&&checkPaperState(this.getPaper());
	}
 
	@Override
	public void forceDelete(Session oSession,BaseDaoNoGenericsImp dao,IMediator iMediator) {
		
		super.forceDelete(oSession, dao, iMediator);
		if(this.getExamReportItem() != null)
		{
			this.getExamReportItem().setExamination(null);
			dao.delete(oSession,this.getExamReportItem());
			this.setExamReportItem(null);
			
		}
		//逻辑删除考试报告
		Iterator<ExaminationReport> examRepo=this.getExaminationReportList().iterator();
		while(examRepo.hasNext()) {
			
			      ExaminationReport ep =examRepo.next();
				  
				  ep.forceDelete(oSession,dao,iMediator);
				  
				  dao.delete(oSession,ep); 
			
				  examRepo.remove();

		}
 
		Iterator<ExaminationReport> exerciseRepo=this.getExerciseReportList().iterator();
		while(exerciseRepo.hasNext()) {
			
		      ExaminationReport ep =exerciseRepo.next();
			  
			  ep.forceDelete(oSession,dao,iMediator);
			  
			  dao.delete(oSession,ep); 
			  			  
			  exerciseRepo.remove();

		}
		 
		List<ExamEmployeeRunState> eEmployeeRunStateList=null;
		eEmployeeRunStateList=dao.findByHQL(oSession,"from ExamEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamEmployeeRunState.class);
		if(eEmployeeRunStateList != null && eEmployeeRunStateList.size() >0){
			for(ExamEmployeeRunState examRun :eEmployeeRunStateList){
				examRun.setExamination(null);
				dao.delete(oSession, examRun);
			}
		}

		if(this.getPaper()!=null) {
			ExaminationPaper examinationPaper = this.getPaper();
			this.setPaper(null);
			dao.update(oSession, this);
			examinationPaper.setExamination(null);
			dao.delete(oSession, examinationPaper);
		}
		if(this.getExercise()!=null) {
			ExaminationPaper exercise = this.getExercise();
			this.setExercise(null);
			dao.update(oSession, this);
			exercise.setExamination(null);
			dao.delete(oSession, exercise);
		}

	}
	public ExamEmployeeRunState getExamEmpRuntimeState(BaseDaoNoGenericsImp dao,Session session) {

		try {
			List<ExamEmployeeRunState> eEmployeeRunStateList=null;
			if(session == null){
				eEmployeeRunStateList=dao.findByHQL("from ExamEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamEmployeeRunState.class);
			}else{
				eEmployeeRunStateList=dao.findByHQL(session,"from ExamEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamEmployeeRunState.class);
			}
			return eEmployeeRunStateList !=null && eEmployeeRunStateList.size() >0 ? eEmployeeRunStateList.get(0): new ExamEmployeeRunState();
		} catch (Exception e) {
			e.printStackTrace();	
			return new ExamEmployeeRunState();
		}
	}

	public ExamEmployeeRunState getExamEmpRuntimeStateForCompetition (BaseDaoNoGenericsImp dao, Session session) {
		try {
			List<ExamEmployeeRunState> eEmployeeRunStateList = null;
			if (session == null) {
				eEmployeeRunStateList = dao.findByHQL("from ExamEmployeeRunState as E where E.examination.id='" + this.getId() + "'", ExamEmployeeRunState.class);
			} else {
				eEmployeeRunStateList = dao.findByHQL(session, "from ExamEmployeeRunState as E where E.examination.id='" + this.getId() + "'", ExamEmployeeRunState.class);
			}
			if (eEmployeeRunStateList != null && !eEmployeeRunStateList.isEmpty()) {
				return eEmployeeRunStateList.get(0);
			} else {
				ExamEmployeeRunState examEmployeeRunState = new ExamEmployeeRunState();
				if (session == null) {
					dao.save(examEmployeeRunState);
				} else {
					dao.save(session, examEmployeeRunState);
				}
				
				return examEmployeeRunState;
			}
		} catch (Exception e) {
			e.printStackTrace();
			ExamEmployeeRunState examEmployeeRunState = new ExamEmployeeRunState();
			if (session == null) {
				dao.save(examEmployeeRunState);
			} else {
				dao.save(session, examEmployeeRunState);
			}
			
			return examEmployeeRunState;
		}
	}
	
	//克隆试卷到考试中（试卷中的题目也要添加题目列表下）
	public String clonePager2Examination(Session session,BaseDaoNoGenerics baseDaoNoGenerics,ExaminationPaper examinationPaper,RedisStringUtil redisStringUtil) throws Exception {
	 
		String paperId="";
		//复制试卷
		if(this.getPaper() ==null &&  examinationPaper != null) {

			//复制试卷配置和试卷题目
			ExaminationPaper copyExaminationPaper=examinationPaper.getClone(session,  baseDaoNoGenerics);
			copyExaminationPaper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(baseDaoNoGenerics, session));
			copyExaminationPaper.setExamination(this);
			copyExaminationPaper.setTemplateFlag(false);
			copyExaminationPaper.setPaperCommType(null);
			this.setPaper(copyExaminationPaper);
			paperId=copyExaminationPaper.getId();
			List<Question> copyQuestions=this.getQuestionList();	//题目列表
			List<Question> copyPaperQuestions=this.getPaper().getQuestions();	//试卷题目列表

			for (Question question :examinationPaper.getQuestions()) {

				Question copyQuestion;
				Question copyPaperQuestion;
				try{
					String ncode=GlobleCodeMsg.getInstance().getMaxCodeStr(baseDaoNoGenerics,session);
					 //将试卷中的题目复制到题目列表中
					copyQuestion=question.cloneQuestion(session,baseDaoNoGenerics,true);
					copyQuestion.setCode(ncode);//重新设置编码
					baseDaoNoGenerics.save(session,copyQuestion);	
					copyQuestions.add(copyQuestion);
					
					 //将试卷中的题目复制到试卷题目列表中
					copyPaperQuestion = question.cloneQuestion(session,baseDaoNoGenerics,true);
					copyPaperQuestion.setCode(ncode);
					copyPaperQuestion.setCloneSourceId(copyQuestion.getId());//试卷中题目的sourceid指向新增题目的ip
					baseDaoNoGenerics.save(session,copyPaperQuestion);
					copyPaperQuestions.add(copyPaperQuestion);					
				} catch (Exception e1) {
					e1.printStackTrace();
					return "";
				}
			}
			if( this.getPaper() != null ) {
				redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						ExaminationPaper.class.getSimpleName() , this.getPaper().getId()  ));
			}
			
			 
			return paperId;
		}else{//考试对象已包含试卷,或试卷对象为空
 			return "";
		}
		 
	}
	@Override
	public void update(Session session, BaseDaoNoGenericsImp dao, JSONObject obj) {
		
		super.update(session, dao, obj);
		
		Examination exam=this;
		
		this.setName(obj.getString("name"));
		String typeid=obj.get("typeid")!=null?obj.getString("typeid"):obj.getString("typeId");
		this.setType(dao.findById(session,typeid,CommTree.class));
		
		exam.setCreateDate(new Timestamp(System.currentTimeMillis()));

		exam.setCreator(dao.findById(GlobalInfo.getUserInfo(),Employee.class));

		exam.setProfile(obj.getString("profile"));
		if (obj.get("hidden") != null  && obj.getString("hidden").equals("1")) {//是否隐藏该考试
			this.setPart(true);
			this.setState(TrainState.nopublish);
		}
		
		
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
	@Override
	public void adandonRecord(RedisStringUtil redisStringUtil, Employee employee) {
		
		List<ExaminationReport> reports=getEmployeeReportList(employee.getId());
		
		for (ExaminationReport report : reports) {
			
			report.setValidate(false);
			
			redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					Examination.class.getSimpleName() +"_ExaminationReportList", this.getId() + employee.getId()  ) );
			
			
		}
		
	}
	@Override
	public Train_type getRealType() {
		return Train_type.exam;
	}
	@Override
	public double getMemberAssessScore(Employee emp) {
		
		return this.lastExaminateScore(emp);
	}
	@Override
	public double getMemberAssessScore(String answerid) {
		
		if(answerid!=null) {
			for (ExaminationReport report : this.getExaminationReportList()) {
				if(report.getId().equals(answerid)) {
					return report.getNowScore();
				}
			}
		}
		return 0;
	}
	public JSONObject getJSONData() {
		
		JSONObject examJSON=new JSONObject();
		examJSON.put("id", this.getId());
		examJSON.put("code", this.getCode());
		examJSON.put("name", this.getName());
		examJSON.put("type", this.getType().getName());
		examJSON.put("typeid", this.getType().getId());
		examJSON.put("startTime", this.getStartTimeTamp());
		examJSON.put("endTime", this.getEndTimeTamp());
		examJSON.put("asyName", this.getCommonName());
		examJSON.put("ownerClass", this.getOwnerTrainClass()!=null?this.getOwnerTrainClass().getName():"");
		return examJSON;
	}
	public void publishReminder(BaseDaoNoGenericsImp dao, Session oSession) {

		JSONObject courseDescObj=new JSONObject();
		courseDescObj.put("code", this.getCode());
		courseDescObj.put("name", this.getName());
		courseDescObj.put("createTime",this.getCreateDate()!=null ?this.getCreateDate().toString():"");
		courseDescObj.put("startTime", this.getStartTime()!=null?CommonHelper.formatData(this.getStartTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("endTime", this.getDeadline()!=null?CommonHelper.formatData(this.getDeadline(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("publisher",GlobalInfo.getUserName());
		courseDescObj.put("publishTime",CommonHelper.getNew().toString());
		courseDescObj.put("remark", this.getProfile());


		//考试内的所有学员邮箱
		//部门人数+人员，去除重复人员
		List<Employee> courseMemberList=this.getEmployeeMemberList(oSession,dao,true);
		Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		    

		//发送邮件到考试的管理员（包括考试创建人）
		Set<Employee> courseAdmin=new HashSet<Employee>();
		courseAdmin.add(this.getCreator());//考试创建人
		for(Employee emp:this.getAdminSet()){//考试管理员
			courseAdmin.add(emp);
		}
		Set<String> sCourseAdminAddress=new HashSet<String>();
		for(Employee employee: courseAdmin){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sCourseAdminAddress.add(employee.getEmail());
			}
		}

		//考试管理员
		if(sCourseAdminAddress.size() >0 && this.getFixAdmin()!=null  && this.getFixAdmin() ){			
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sCourseAdminAddress, LangHelper.getMessage("z_0425"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_examination));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		Map<Department,Set<Employee>> depEmpMap = new HashMap<Department,Set<Employee>>();//考试下不同部门对应的学员集合

		//向所有学员发送邮件
		Set<String> sAddress=new HashSet<String>();
		for(Employee employee: employeeSet){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sAddress.add(employee.getEmail());
			}
			//发送邮件到考试的学员的上级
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

		//考试学员
		if(sAddress.size() >0 && this.getFixEmployee()!=null  && this.getFixEmployee()){

			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sAddress, LangHelper.getMessage("z_0426"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_examination));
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

			//考试上级部门
		if(sDepAdminAddress.size() >0  && this.getFixEmpAdmin()!=null && this.getFixEmpAdmin()){
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sDepAdminAddress, LangHelper.getMessage("z_0427"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_examination));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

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
	public boolean checkScorePubStrategy() {
 		
		boolean result = this.getCanlookscore();
		
		if(this.getCanlookscore()) {
			//判断当前发布策略
			if(this.getCanlookscoreDate()!=null) {
				
				result=this.getCanlookscoreDate().getTime()<=System.currentTimeMillis();
			}
			
		}
		return result;
	}
	
	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.Examination;
	}
	
	//判断当前人员是否为为考试内的学员
	public boolean hasJoined(Session  session, BaseDaoNoGenerics dao,Boolean bSate,	String userId) {

		List<Employee> employeeList=getEmployeeMemberList(session,dao,bSate);

		boolean hasJoined= false;

		if(employeeList != null) {

			for(Employee emp : employeeList) {

				if( emp != null && emp.getId().equals(userId)) {					
					hasJoined=true;
					break;		 
				}
			}
		}
		return hasJoined;
	}
	
	public boolean needExamPass() {
		if(this.getStudyGRTask() != null) {
			return this.getStudyGRTask().needExamPass();		
		}
		return true;
	}
	
	//获取考试所有的考试报告
	public List<ExaminationReport> getAllReportList(boolean onlyExam/*仅考试*/) {

		List<ExaminationReport> examinationReports=new ArrayList<ExaminationReport>();

		for (ExaminationReport examinationReport : this.getExaminationReportList()) {
			if(!examinationReport.getValidate()) {
				continue;
			}
			if(onlyExam )
			{
				if(  examinationReport.getReportType().equals(Report_type.EXAMINATION))
				{
					examinationReports.add(examinationReport);		
				}

			}
			else
			{
				examinationReports.add(examinationReport);
			}			 
		}

		Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
			@Override
			public int compare(ExaminationReport o1, ExaminationReport o2) {
				return o1.getEndTime().compareTo(o2.getEndTime());
			}
		};
		//按完成时间排序
		examinationReports.sort(reportComparator);

		return examinationReports;
	}
	
	@Override
	public JSONObject getSourceJSON(){
		if(this.isPart()){
			if(this.getOwnerTrainClass() != null)
			{
				return this.getOwnerTrainClass().getSourceJSON();
			}
		}
		JSONObject ret = new JSONObject();
		ret.put("sourceType", "1");
		ret.put("sourceId", this.getId());
		ret.put("sourceName", this.getName());
		ret.put("sourceCode", this.getCode());
		return ret;
	}
	
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
		return isPass_Employee(emp);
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

		if (this.getDeadline() != null) {
			oRow.put("endtime",CommonHelper.formatData(this.getDeadline(), "yyyy-MM-dd HH:mm"));
		}

		oRow.put("trainType", "Examination");

		JSONObject sourceObj= this.getSourceJSON();
		if(sourceObj != null){			
			//来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训,5:班级
			oRow.put("sourceId", sourceObj.getString("sourceId"));
			oRow.put("sourceType", sourceObj.getString("sourceType"));
			oRow.put("sourceCode", sourceObj.getString("sourceCode"));
			oRow.put("sourceName", sourceObj.getString("sourceName"));
		}

	}
	
	
}
