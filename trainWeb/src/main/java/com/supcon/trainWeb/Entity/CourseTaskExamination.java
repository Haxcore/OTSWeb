package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.PassCondition_enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;
import com.supcon.trainWeb.Server.CourseServer;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
public class CourseTaskExamination extends CourseTaskBase{
	
	public CourseTaskExamination() {
		
		examinationTime=0;
		passCondition=PassCondition_enum.SUBMITED;
		passRate=60;
		setOpenAI(false);
	}
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employee")
	private Employee employee;
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="courseExamination_id")
	private ExaminationPaper examinationPaper;
	@Column
	private long examinationTime=0;//考试时间
	@Column
	private PassCondition_enum passCondition;
	@Column(nullable = true)
	private double passRate;
	
	@Column
	private Boolean canlookscore;
	/**
	 * 成绩发布时间
	 */
	@Column
	private Timestamp canlookscoreDate;
	
	
	public Timestamp getCanlookscoreDate() {
		return canlookscoreDate;
	}

	public void setCanlookscoreDate(Timestamp canlookscoreDate) {
		this.canlookscoreDate = canlookscoreDate;
	}
	/**
	 * 禁止复制、粘贴、剪切
	 */
	private Boolean forbidOper;
	
	/**
	 * 试卷乱序
	 */
	private Boolean paperRandom;
	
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
	
	@Column
	private Boolean canlookanswer;
	@Column
	private Boolean canReCheck;
	@Column
	private Integer fixTime;
	
	//抓拍次数
	@Column(nullable = true)
	private Integer snapTime=0;
	
	//是否抓拍
	@Column(nullable = true)
	private Boolean snapPermission;
	
	//限制切换次数
	@Column(nullable = true)
	private Integer switchTime=0;
	
	//是否允许考试切换
	@Column(nullable = true)
	private Boolean switchPermission;
	
	//考生在线验证次数
	@Column(nullable = true)
	private Integer checkOnlineTime=0;
	
	//是否允许考生在线验证
	@Column(nullable = true)
	private Boolean checkOnlinePermission;
	
	
	@Column
	private AnswerState_enum answerState=AnswerState_enum.all;
	
	/**
	 * 是否允许回头查看
	 */
	@Column
	private Boolean backChackPermission;
	
	
	public Boolean getBackChackPermission() {
		return backChackPermission!=null?backChackPermission:true;
	}

	public void setBackChackPermission(Boolean backChackPermission) {
		this.backChackPermission = backChackPermission;
	}

	// AI阅卷
	@Column
	private Boolean openAI;

	public Boolean getOpenAI() {
		return openAI != null ? openAI : false;
	}

	public void setOpenAI(Boolean openAI) {
		this.openAI = openAI;
	}

//@Column
	//private Deadline_enum deadline;
	/**
	 * 工况
	 */
	@Column
	private String workSituation;
	@Override
	public void deleteRef() {
		// TODO Auto-generated method stub
		examinationPaper.getCourseTaskExaminationList().remove(this);
	}
	
	public String getWorkSituation() {
		return workSituation;
	}
	public void setWorkSituation(String workSituation) {
		this.workSituation = workSituation;
	}
    
	@Override
	public double getAllScore()
	{
		return examinationPaper.getFixedAllScore();
	}
	public double getPassScore()
	{
		return passRate!=0?examinationPaper.getFixedAllScore()*passRate/100d:0;
	}
	
	public double getPassRate() {
		return passRate;
	}
	
	public void setPassRate(double passRate) {
		this.passRate = passRate;
	}
	/*@ElementCollection
	@CollectionTable(name="runtimeState_Course")
	@MapKeyColumn(name="Exam_Id_Course")
	@Column(name="examRuntime_State_Course")
	private Map<Employee,ExamError_enum> exam_runtime_State;
	
	public Map<Employee, ExamError_enum> getExam_runtime_State() {
		return exam_runtime_State;
	}
	public void setExam_runtime_State(Map<Employee, ExamError_enum> exam_runtime_State) {
		this.exam_runtime_State = exam_runtime_State;
	}*/
	
	
	

	@Override
	public void getJsonData(JSONObject temp,HttpServletRequest request)
	{
		super.getJsonData(temp, request);
		ExaminationPaper examinationPaper= getExaminationPaper();
		
		long time= getExaminationTime();
		
		temp.put("examinationTime", time);
		
		temp.put("passRate",this.passRate);
		
		temp.put("caninto", "1");
		
		//判断是否可以查看成绩,结合发布时间策略
		boolean cls=this.getCanlookscore();
		temp.put("canlookscoreSet",cls?"1":"0");
		if(cls) {
						
			//判断当前发布策略
			if(this.getCanlookscoreDate()!=null) {
				
				cls=this.getCanlookscoreDate().getTime()<=System.currentTimeMillis();
			}
		}
		
		temp.put("canlookscore",cls?"1":"0");
		temp.put("canlookanswer",cls && this.getCanlookanswer()?"1":"0");
		
		if(this.getCanlookscore()) {
			if(this.getCanlookscoreDate()!=null) {
				temp.put("canlookscoreDate",this.getCanlookscoreDate().toString());
			}
		}
		temp.put("openAI", this.getOpenAI()?"1":"0");		
		temp.put("state",this.getAnswerState() == null?"":this.getAnswerState().ordinal());
		temp.put("canReCheck", this.getCanReCheck()?"1":"0");
		temp.put("fixTime", this.getFixTime());

		temp.put("canSnap", this.getSnapPermission() ?"1":"0");
		temp.put("snapTime", this.getSnapTime());
		 
		temp.put("canSwitch", this.getSwitchPermission() ?"1":"0");
		temp.put("switchTime", this.getSwitchTime());
		 
		temp.put("canCheckOnline", this.getCheckOnlinePermission());
		temp.put("checkOnlineTime", this.getCheckOnlineTime() != null ? this.getCheckOnlineTime() : 0);
		
		temp.put("paperName",examinationPaper.getName());
		
		temp.put("paperId",examinationPaper.getId());
		
		temp.put("passType", getPassCondition().toString());
		
		temp.put("situation", workSituation);
		
		temp.put("backCheck",this.getBackChackPermission());
		
		temp.put("paperRandom",this.getPaperRandom());
		
		temp.put("forbidOper",this.getForbidOper());
			
		//获取当前课程试卷集合
		List<ExaminationPaper> papers=this.getOwner().getExaminationPapers();
		
		JSONArray paperArray=new JSONArray();
		
		for (ExaminationPaper paper : papers) {
			
			JSONObject paperJson=new JSONObject();
			
			paperJson.put("id", paper.getId());
			
			paperJson.put("name", paper.getName());
			
			paperArray.add(paperJson);
			
		}
		temp.put("paperList", paperArray);
		
		
		
		String paperId=this.getExaminationPaper().getId();
		String backUrl="/mainFrame/trainWeb/course/CourseDetail";//截取?号后面的字符
		String url="/mainFrame/trainWeb/class/examinationExam.jsp?paperId="+paperId
				+"&taskId="+this.getId()
				+"&courseId="+this.getOwner().getId()
				+"&parentId="+this.getId()
				+"&rootId="+this.getOwner().getId()
				+"&back="+backUrl
				+"&type="+"forCourse";
		temp.put("minviewtime",0);
		temp.put("url", url);
		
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

	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao)
	{
		super.update(request, dao);
	 
		
		String paperId=request.getParameter("paperId");
		ExaminationPaper examinationPaper=dao.findById(paperId,ExaminationPaper.class);

		if(examinationPaper == null){ 
			
			Examination exam = dao.findById(paperId,Examination.class);
			examinationPaper = exam.getPaper();
			if(examinationPaper == null){
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0036")+this.getTitle()+LangHelper.getMessage("z_0037"));
			}
			
		}
		
		//canlookscore: 1
		//canlookanswer: 0
		//canReCheck: 1
		//fixTime: 0
		//temp.put("canlookscore",this.getCanlookscore());
		//temp.put("checkPermission",this.getCanlookanswer());
		// temp.put("canReCheck", this.getCanReCheck());
		
		 if(request.getParameter("fixTime")  != null)
		  {
			 this.setFixTime( Integer.valueOf( request.getParameter("fixTime") ) );
		  }
		  if(request.getParameter("canReCheck")  != null)
		  {
			  this.setCanReCheck((request.getParameter("canReCheck").equals("1")));
		  }
		  if(request.getParameter("canlookanswer")  != null)
		  {
			  this.setCanlookanswer( (request.getParameter("canlookanswer").equals("1")));
		  }
		  if(request.getParameter("canlookscore")  != null)
		  {
			  this.setCanlookscore( (request.getParameter("canlookscore").equals("1")));
		  }
		  if(request.getParameter("canlookscoreDate")  != null)
		  {
			try {
				
				this.setCanlookscoreDate(CommonHelper.PaserToTimestammp(request.getParameter("canlookscoreDate"), "yyyy-MM-dd HH:mm"));
				
			} catch (ParseException e) {
				
				this.setCanlookscoreDate(null);
			}
		  }
		  if(request.getParameter("snapTime")  != null)
		  {
		     this.setSnapTime( Integer.valueOf( request.getParameter("snapTime") ) );
		  }
		  if(request.getParameter("canSnap")  != null)
		  {
			 this.setSnapPermission(request.getParameter("canSnap").equals("1"));
		  }
		  
		  if(request.getParameter("switchTime")  != null)
		  {
		     this.setSwitchTime( Integer.valueOf( request.getParameter("switchTime") ) );
		  }
		  if(request.getParameter("canSwitch")  != null)
		  {
			  this.setSwitchPermission(request.getParameter("canSwitch").equals("1"));
		  }
		  
		  if(request.getParameter("checkOnlineTime")  != null)
		  {
		     this.setCheckOnlineTime( Integer.valueOf( request.getParameter("checkOnlineTime") ) );
		  }
		  if(request.getParameter("canCheckOnline")  != null)
		  {
			  this.setCheckOnlinePermission(request.getParameter("canCheckOnline").equals("1"));
		  }
		  
		  if(request.getParameter("paperRandom")!=null) {
			  this.setPaperRandom(Boolean.parseBoolean(request.getParameter("paperRandom")));
		  }
		  if(request.getParameter("forbidOper")!=null) {
			  this.setForbidOper(Boolean.parseBoolean(request.getParameter("forbidOper")));
		  }
		
		CourseTaskExamination courseTaskExamination = this;
		
		if(request.getParameter("state")  != null && !request.getParameter("state").isEmpty())
		{
			AnswerState_enum st=AnswerState_enum.values()[Integer.parseInt(request.getParameter("state"))];
			courseTaskExamination.setAnswerState(st);
			if(st.equals(AnswerState_enum.single)){
				
				this.setBackChackPermission(Boolean.parseBoolean(request.getParameter("backCheck")));
			}
			
		}
		if (StringUtils.isNotBlank(request.getParameter("openAI"))) {
			  this.setOpenAI(request.getParameter("openAI").equals("1"));
		} else {
			this.setOpenAI(false);
		}
		//重复添加导致索引异常
		
		courseTaskExamination.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		
		courseTaskExamination.setWorkSituation(request.getParameter("situation"));
		
		//与基类重复
		/*
		 * if(courseTaskExamination.getFinishtype() ==2) {
		 * 
		 * try {
		 * courseTaskExamination.setStartTime(CommonHelper.PaserToTimestammp((String)
		 * request.getParameter("starttime"), "yyyy-MM-dd HH:mm")); } catch
		 * (ParseException e) { // TODO Auto-generated catch block e.printStackTrace();
		 * }
		 * 
		 * try {
		 * courseTaskExamination.setEndTime(CommonHelper.PaserToTimestammp((String)
		 * request.getParameter("endtime"), "yyyy-MM-dd")); } catch (ParseException e) {
		 * // TODO Auto-generated catch block e.printStackTrace(); } }
		 */
		courseTaskExamination.setExaminationPaper(examinationPaper);
		if(this.getType()==CourseTaskType_enum.examinationtask.toString()) {
			
	
			Long examinationTime=Long.parseLong(request.getParameter("examinationTime"))*60*1000;
			
			courseTaskExamination.setExaminationTime(examinationTime);
			
			courseTaskExamination.setPassCondition(PassCondition_enum.valueOf(request.getParameter("passType")));
			
			courseTaskExamination.setPassRate(request.getParameter("passRate")!=null&&!request.getParameter("passRate").isEmpty()?
					Double.parseDouble(request.getParameter("passRate")):0);
		}
		//更新关联任务
	    if(request.getParameter("refTask")!=null) {
	    	JSONObject refTask=JSON.parseObject(request.getParameter("refTask"));
	    	if(refTask.get("id")!=null && !refTask.getString("id").isEmpty() ) {
	    		CourseTaskBase ref=dao.findById(refTask.getString("id"),CourseTaskBase.class);
	    		if(ref.getRefTask()!=null) {
	    			ref.getRefTask().setRefTask(null);
	    		}
	    		ref.setRefTask(this);
	    		this.setRefTask(ref);
	    		dao.update(ref);
	    	}else {
	    		//清空关联任务
		    	if(this.getRefTask()!=null) {
		    		this.getRefTask().setRefTask(null);
		    		this.setRefTask(null);
		    	}
	    	}
	    }else {
	    	//清空关联任务
	    	if(this.getRefTask()!=null) {
	    		this.getRefTask().setRefTask(null);
	    		this.setRefTask(null);
	    	}
	    }
	}
	
	
	@Override
	public String getTypeText()
	{
		return this.getCourseTaskType().equals(CourseTaskType_enum.examinationtask)?""+LangHelper.getMessage("examinationtask")+"":""+LangHelper.getMessage("execisetask")+"";
	}
	@Override
	public String getType()
	{
		return this.getCourseTaskType()!=null?this.getCourseTaskType().toString():CourseTaskType_enum.examinationtask.toString();
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request,BaseDaoNoGenericsImp baseDaoNoGenerics, Session session) {
		// TODO Auto-generated method stub
		CourseExaminationAnswer courseExaminationAnswer = new CourseExaminationAnswer();
		//构造report设置进度
		//为试卷报表赋值
			ExaminationReport examinationReport=new ExaminationReport();
			examinationReport.setExaminationPaper(examinationPaper);
		
			//examinationReport.setExaminationMember(examinationMember);
			
			examinationReport.setId(UUID.randomUUID().toString());
			
			String dataString=CommonHelper.getParam(request,"data");
			
			JSONArray ary = JSONArray.parseArray(dataString);
			
			List<Answer> answerList=examinationReport.getAnswerList();
			
			if(answerList!=null) {
				
				examinationReport.getAnswerList().clear();
				
			}	
			List<Answer> answers=new ArrayList<Answer>();
			
			double scoreGet=0;
			
			for(int i=0; i<ary.size(); ++i)
			{
				JSONObject temp = ary.getJSONObject(i);
				if(temp.getString("id")==null||temp.getString("id").isEmpty()) {
					continue;
				}
				Question question = baseDaoNoGenerics.findById(session,temp.getString("id"),Question.class);

				Answer answer = question.createAnswer(session, temp,baseDaoNoGenerics);
				//temp在answer中取得每个回答的分值
				scoreGet+=temp.getDoubleValue("score");

				baseDaoNoGenerics.save(session,answer);	
				
				answers.add(answer);
			}
			String courseId=CommonHelper.getParam(request,"courseid");
			
			Course oCourse = baseDaoNoGenerics.findById(session,courseId, Course.class);
			
			examinationReport.setCourse(oCourse);
			
			JSONObject obj =oCourse.getSourceJSON();
			if(obj != null){
				examinationReport.setSourceFromJSONStr(obj.toJSONString());
			}
			
			examinationReport.setAnswerList(answers);
			
			examinationReport.updateHasWrong(dao,session);
			
			examinationReport.setStartTime(new Timestamp(System.currentTimeMillis()));
			
			examinationReport.setEndTime(new Timestamp(System.currentTimeMillis()));
			
			examinationReport.setEmployee(baseDaoNoGenerics.findById(session,GlobalInfo.getUserInfo(),Employee.class));
			
			examinationReport.setNowScore(session,scoreGet);
			//判断是否存在需要批阅的题目，设置批阅状态
			List<Question> needCheckQuestions=examinationPaper.getQuestions().stream().filter(
					x->
					x.getQuestionType().equals(Question_Enum.MeterialQuestion.toString())||
					x.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())).collect(Collectors.toList());
			
			if(needCheckQuestions==null||needCheckQuestions.size()==0) {
				
				examinationReport.setMarkingState(true);
				
			}
			baseDaoNoGenerics.save(session,examinationReport);
			//this.getExam_runtime_State().put(examinationReport.getEmployee(), ExamError_enum.submit);
			putExamEmpRuntimeState(examinationReport.getEmployee(), ExamError_enum.submit,baseDaoNoGenerics, session);
			
			
			courseExaminationAnswer.getExaminationReportList().add(examinationReport);
		courseExaminationAnswer.setCourseTask(this);
		courseExaminationAnswer.setProcess(100);
		courseExaminationAnswer.setPassmark(this.passRate);
		 if(CommonHelper.getParam(request,"fihishTime") != null && !CommonHelper.getParam(request,"fihishTime").isEmpty())
		 {
			 courseExaminationAnswer.setUseTime ( (int) (getExaminationTime() -   Integer.parseInt( CommonHelper.getParam(request,"fihishTime"))) /1000);
		 }
		return courseExaminationAnswer;
	}
	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp ,Session session ) throws Exception {
		
		CourseExaminationAnswer courseExaminationAnswer = new CourseExaminationAnswer();
		
		ExaminationReport examinationReport=new ExaminationReport();
		
		examinationReport.setExaminationPaper(examinationPaper);
		courseExaminationAnswer.setCourseTask(this);
		examinationReport.setCourseExaminationAnswer(courseExaminationAnswer);
		courseServer.getDao().save(session, courseExaminationAnswer);
		
		String courseId=CommonHelper.getParam(request,  "courseid");
		
		Course oCourse = courseServer.getDao().findById(session, courseId, Course.class);		
		
		examinationReport.setCourse(oCourse);
		
		JSONObject obj =oCourse.getSourceJSON();
		if(obj != null){
			examinationReport.setSourceFromJSONStr(obj.toJSONString());
		}
		
		
		try {
			JSONObject ret=courseServer.getExaminationServer().submitReport(request , session, examinationPaper, examinationReport,temp);
			if(ret !=null) {
				temp.putAll(ret);
			}
		} catch (Exception e) {
			
			throw e;
		}	
	
		if(this.getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {
			courseExaminationAnswer.getExaminationReportList().add(examinationReport);
		}else {
			courseExaminationAnswer.getExercisReportList().add(examinationReport);
		}
		
		//this.getExam_runtime_State().put(examinationReport.getEmployee(), ExamError_enum.submit);
		putExamEmpRuntimeState(examinationReport.getEmployee(), ExamError_enum.submit,courseServer.getDao(), session);
	
		courseExaminationAnswer.setProcess(100);
		if(CommonHelper.getParam(request,"fihishTime") != null && !CommonHelper.getParam(request,"fihishTime").isEmpty())
		 {
			 courseExaminationAnswer.setUseTime ( (int) (getExaminationTime() -   Integer.parseInt( CommonHelper.getParam(request,"fihishTime"))) /1000);
		 }
		temp.put("id",examinationReport.getId());
		
		
		return courseExaminationAnswer;
	}
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public ExaminationPaper getExaminationPaper() {
		return examinationPaper;
	}
	public void setExaminationPaper(ExaminationPaper examinationPaper) {
		this.examinationPaper = examinationPaper;
	}
	public long getExaminationTime() {
		return examinationTime;
	}
	public void setExaminationTime(long examinationTime) {
		this.examinationTime = examinationTime;
	}
	public PassCondition_enum getPassCondition() {
		return passCondition;
	}
	public void setPassCondition(PassCondition_enum passCondition) {
		this.passCondition = passCondition;
	}
 
	
	public Integer getSnapTime() {
		return snapTime;
	}

	public void setSnapTime(Integer snapTime) {
		this.snapTime = snapTime;
	}

	public Boolean getSnapPermission() {
		return snapPermission!=null?snapPermission:false;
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
		return switchPermission != null ? switchPermission : false;
	}

	public void setSwitchPermission(Boolean switchPermission) {
		this.switchPermission = switchPermission;
	}

	//public Deadline_enum getDeadline() {
		//return deadline;
	//}
	//public void setDeadline(Deadline_enum deadline) {
		//this.deadline = deadline;
	//}
	@Override
	public CourseTaskExamination clone() throws CloneNotSupportedException {
		CourseTaskExamination e=(CourseTaskExamination)super.clone();
		//e.setExam_runtime_State(new HashMap<Employee, ExamError_enum>());//克隆时新产生的考试任务对象未关联ExamTaskEmployeeRunState，不用设置ExamTaskEmployeeRunState的setExam_runtime_State
		
		return e;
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

	public Boolean getCanlookanswer() {
		if(canReCheck == null)
		{
			return true;
		}
		return canlookanswer;
	}

	public void setCanlookanswer(Boolean canlookanswer) {
		this.canlookanswer = canlookanswer;
	}

	public Boolean getCanReCheck() {
		if(canReCheck == null)
		{
			return false;
		}
		
		return canReCheck;
	}

	public void setCanReCheck(Boolean canReCheck) {
		this.canReCheck = canReCheck;
	}

	public Integer getFixTime() {
		if(fixTime == null)
		{
			return 0;
		}
		return fixTime;
	}

	public void setFixTime(Integer fixTime) {
		this.fixTime = fixTime;
	}
	public double getAvgScore_Employee(List<Employee> employees) {
		int total = 0;
		double totalScore=0;
		for(Employee iter : employees)
		{
			if(this.getExaminationPaper() != null)
			{
				if(this.hasExaminate(iter)&&this.lastExaminateReport(iter)!=null)
				{
					totalScore +=  this.lastExaminateReport(iter).getNowScore()/this.lastExaminateReport(iter).getAllScore(); 
					total++; 
				}
			}
		}
		if(total == 0)
		{
			return 0;
		}
		return Double.parseDouble(CommonHelper.roundNoOf(100*totalScore/total, 2)) ;
	}	
	public boolean hasExaminate(Employee iter) {
		List<ExaminationReport> e_Reports=getEmployeeReportList(iter);
		if(e_Reports.size()>0) {
			 
		 
			for (ExaminationReport e_report : e_Reports) {
				
				if(e_report.getReportType()== Report_type.EXAMINATION) { 
					  return true;
				}
			}
			
		}
		return false;
	}

	private double lastExaminateScore(Employee iter) {

		List<ExaminationReport> e_Report=getEmployeeReportList(iter);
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

	/**获取部门平均分
	 * @return
	 */
	public double getAvgScore_Department(Department department,Boolean isLeave) {
		
		return getAvgScore_Employee(department.getEmployeeList(isLeave));
	}
	public CourseExaminationAnswer getCourseExaminationAnswer_Employee(Employee employee) {
		CourseMemberAnswer courseMemberAnswer=this.getOwner().getAnswer(employee);
		
		if(courseMemberAnswer==null) {
			return null;
		}
		Set<CourseTaskAnswerBase>	courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
		
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
			
			if(courseTaskAnswerBase.getCourseTask().equals(this)) {
				
				return (CourseExaminationAnswer)courseTaskAnswerBase;
			}
		}
		return null;
	}
	public List<ExaminationReport> getEmployeeReportList(Employee employee) {
		// TODO Auto-generated method stub
		List<ExaminationReport> examinationReports=new ArrayList<ExaminationReport>();
		if(getCourseExaminationAnswer_Employee(employee)==null) {
			return examinationReports;
		}
		for (ExaminationReport examinationReport : getCourseExaminationAnswer_Employee(employee).getExaminationReportList()) {
			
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
	//获取指定员工最后一次已批阅考试的报告
	public ExaminationReport lastExaminateReport(Employee employee)
	{
		List<ExaminationReport> e_Report=getEmployeeReportList(employee);
		if(e_Report.size()>0) {
			
			e_Report=e_Report.stream().filter(x->x.isMarkingState()).collect(Collectors.toList());
			
			if(e_Report.size()>0) {
				
				//e_Report.sort(Comparator.comparing(ExaminationReport::getNowScore).reversed());
				
				return e_Report.stream().max(Comparator.comparing(ExaminationReport::getNowScore)).get();
			}
		}
		return null;
	}
	public boolean isPass_Employee(Employee employee) {
		
		return lastExaminateReport(employee)!=null?lastExaminateReport(employee).isPass():false;
		//this.lastExaminateScore(employee)/this.getpa;
	}
	public double getPassRate_Department(Department department) {
		
		List<Employee> es=department.getEmployeeList(true);

		return getPssRate_Employee(es);
	}
	public double lastExaminateScore_Employee(Employee iter) {
		
		return lastExaminateReport(employee)!=null?lastExaminateReport(employee).getNowScore():0;
	}
	public double lastExaminatePassRate(Employee employee) {
		
		return this.lastExaminateReport(employee)!=null?
				this.lastExaminateReport(employee).getAllScore()!=0
				?this.lastExaminateReport(employee).getNowScore()/this.lastExaminateReport(employee).getAllScore():100
				:0;
		//this.lastExaminateScore(employee)/this.getpa;
	}
	public double getPssRate_Employee(List<Employee> employees) {
		int total = 0;
		int totalMember=0;
		for(Employee e : employees)
		{		
			if(hasExaminate(e)) {
				totalMember++;
				if(lastExaminateReport(e)!=null?lastExaminateReport(e).isPass():false) {
					total++; 
				}
			}
		}
		if(totalMember == 0)
		{
			return 0;
		}
		
		return Double.parseDouble(CommonHelper.roundNoOf((double)(total*100/totalMember), 2)) ;
	}

	public Double getExamedRate_Employee(List<Employee> employeeList) {
		int total=0;
		for (Employee e : employeeList) {
			
			if(this.lastExaminateReport(e)!=null) {
				total++;
			}
		}
		
		return employeeList.size()>0 ? Double.parseDouble(CommonHelper.roundNoOf( (double)(total*100/employeeList.size()), 2)) :0;
	}	
	public Double getExamedWrongRate_Employee(List<Employee> employeeList) {
		int total=0;
		double wrongTotal=0;
		//统计错题率
		for (Employee e : employeeList) {
			List<ExaminationReport> eps=this.getEmployeeReportList(e);
			for (ExaminationReport ep : eps) {
				if(ep.getAnswerList().size()>0) {
					long count=ep.getAnswerList().stream().filter(x->x.getIsRight()==null||!x.getIsRight()).count();
					wrongTotal+=100*count/ep.getAnswerList().size();
					total++;
				}
			}
		}
		//保留一位小数
		return employeeList.size()>0&&total>0?new BigDecimal(wrongTotal/total).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue():0;
	}	
	public List<ExaminationReport> getAllExaminationReport(List<Employee> employeeList){
		List<ExaminationReport> aeps=new ArrayList<>();
		
		for (Employee e : employeeList) {
			List<ExaminationReport> eps=this.getEmployeeReportList(e);
			aeps.addAll(eps);
		}
		return aeps;
	}
	//最高分
	public Double getExamedHighScore_Employee(List<Employee> employeeList) {

		Set<ExaminationReport> eps=this.getAllExaminationReport(employeeList).stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
		if(eps.size()==0) {
			return 0d;
		}
		Double high=eps.stream().max(Comparator.comparing(ExaminationReport::getScoreRate)).get().getScoreRate();
		return high;
	}	
	//最低分
	public Double getExamedLowerScore_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getAllExaminationReport(employeeList).stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
		if(eps.size()==0) {
			return 0d;
		}
		Double lower=eps.stream().min(Comparator.comparing(ExaminationReport::getScoreRate)).get().getScoreRate();
		return lower;
	}	
	//难度系数
	public Double getExamedDiffRate_Employee(List<Employee> employeeList) {
		
		double diffRate=this.getAvgScore_Employee(employeeList)/this.getAllScore();
		return Double.parseDouble(CommonHelper.roundNoOf(diffRate, 2));
	}	
	//标准差
	public Double getExamedStandardX_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getAllExaminationReport(employeeList).stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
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
		return 		Double.parseDouble(CommonHelper.roundNoOf(Math.sqrt(fx/eps.size()), 2));
	}	
	//区分度
	public Double getExamedpartRate_Employee(List<Employee> employeeList) {
		Set<ExaminationReport> eps=this.getAllExaminationReport(employeeList).stream().filter(x->employeeList.contains(x.getEmployee())).collect(Collectors.toSet());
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
		
		return 	Double.parseDouble(CommonHelper.roundNoOf(ph-pd, 2));
	}	
	@Override
	public boolean isPass(Employee employee) {
		//判断该任务中该人员的完成情况
	 
		return this.isPass_Employee(employee);
	}

	public String checkPaperState(String str) {
		
		List<ExaminationPaperSettingNode> nodes=this.examinationPaper.getExaminationPaperSettingNodes();
		List<Question> questions=this.getOwner().getQuestionList();
		for (ExaminationPaperSettingNode node : nodes) {
				
				boolean failed=node.getNumber()>questions.stream().filter(x->x.getQuestionType().equals(node.getQuestionType())).count();
				if(failed) {
					str+=LangHelper.getMessage("auto_1769")+":"+examinationPaper.getName() +LangHelper.getMessage("l_0003")+":"+LangHelper.getMessage("l_0004");
				}
		}
		return str;
	}

	public AnswerState_enum getAnswerState() {
		return answerState;
	}

	public void setAnswerState(AnswerState_enum answerState) {
		this.answerState = answerState;
	}
	
	public ExamTaskEmployeeRunState getExamEmpRuntimeState(BaseDaoNoGenericsImp dao,Session session) {
		try {
			List<ExamTaskEmployeeRunState> eEmployeeRunStateList=null;
			if(session == null){
				eEmployeeRunStateList=dao.findByHQL("from ExamTaskEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamTaskEmployeeRunState.class);
			}else{
				eEmployeeRunStateList=dao.findByHQL(session,"from ExamTaskEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamTaskEmployeeRunState.class);
			}
			return eEmployeeRunStateList !=null && eEmployeeRunStateList.size() >0 ? eEmployeeRunStateList.get(0) : new ExamTaskEmployeeRunState();
		} catch (Exception e) {
			e.printStackTrace();
			return new ExamTaskEmployeeRunState();
		}
	} 
		
	public void putExamEmpRuntimeState(Employee emp,ExamError_enum enumx,BaseDaoNoGenericsImp dao,Session session){
		ExamTaskEmployeeRunState eTaskEmployeeRunState=getExamEmpRuntimeState(dao, session);
		eTaskEmployeeRunState.setExamination(this);
		eTaskEmployeeRunState.getExam_runtime_State().put(emp, enumx);
		if(session == null){
			dao.saveOrUpdate(eTaskEmployeeRunState);
		}else{
			dao.saveOrUpdate(session,eTaskEmployeeRunState);
		}
		
	}
	@Override
	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao) {
		
		super.forceDelete(oSession, dao);
		List<ExamTaskEmployeeRunState> eEmployeeRunStateList=dao.findByHQL(oSession,"from ExamTaskEmployeeRunState as E where E.examination.id='" +this.getId() +"'",ExamTaskEmployeeRunState.class);
	
		//ExamTaskEmployeeRunState est=this.getExamEmpRuntimeState(dao, oSession);
		for (ExamTaskEmployeeRunState est : eEmployeeRunStateList) {
			
			dao.delete(oSession,est);
		}
		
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
				
				
				CourseExaminationAnswer courseExaminationAnswer	 = ((CourseExaminationAnswer)courseTaskAnswerBase);
				
				JSONObject ret = courseExaminationAnswer.getScore();
				
				if(ret != null)
				{
					sc = ret.getDouble("score");
					break;
				}
				/*
				List<ExaminationReport> e_Report=((CourseExaminationAnswer)courseTaskAnswerBase).getExaminationReportList();
				
				for (int i=e_Report.size()-1; i>=0; i--) {
					
					if(e_Report.get(i).getReportType()== Report_type.EXAMINATION) { 
						  
						if(e_Report.get(i).isMarkingState()) {
							
							sc=e_Report.get(i).getNowScore();	
							break;
						}
					}
				}*/
			}
		}
		return sc;
	}
	@Override
	public Float getClassHour() {
		
		return getExaminationTime()/(1000*60f);
	}
	@Override
	public void clearCache(RedisStringUtil redisStringUtil) {
		
		super.clearCache(redisStringUtil);
		if( this.getExaminationPaper()!= null) {
			redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName() ,this.getExaminationPaper().getId()));
		}
	}
}
