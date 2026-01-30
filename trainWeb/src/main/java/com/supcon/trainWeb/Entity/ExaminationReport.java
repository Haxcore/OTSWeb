package com.supcon.trainWeb.Entity;

 
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;

@Entity
public class ExaminationReport {
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyCheckExaminationTable")
	private ApplyCheckExaminationTable applyCheckExaminationTable;

	public ExaminationReport() {
		super();
		setSnapExaminationSet(new HashSet<SnapExamination>());
	}

	@Id
	private String id;
	/**
	 * 考试人
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id")
	private Employee employee;
	/**
	 * 当前答题索引 不要使用关键字index
	 */
	@Column
	private int indexing;
	@Column
	private double nowScore;
	@Column
	private Timestamp startTime;
	@Column
	private Timestamp endTime;
	@Column
	private Long useTime = 0l;
	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="examPaper_id")
	private Set<SnapExamination> snapExaminationSet;
	
	public Set<SnapExamination> getSnapExaminationSet() {
		return snapExaminationSet;
	}
	public void setSnapExaminationSet(Set<SnapExamination> snapExaminationSet) {
		this.snapExaminationSet = snapExaminationSet;
	}
	public String getFromTypeText()
	{
		if( getExamination() != null) 
		{ 
			if( getExamination().getOwnerTrainClass() == null) //是考试 
			{
				return ""+LangHelper.getMessage("examinationtask")+"";
	 
			}
			else if( getExamination().getOwnerTrainClass() != null) //是班级 
			{
				return ""+LangHelper.getMessage("3000_78")+"";
 
			}
		}
		if( getCourse() != null)
		{
			if( getCourse().getOwnerTrainClass() == null) //是课程
			{
				return ""+LangHelper.getMessage("4000_30")+"";
				
			}
			else if(getCourse().getOwnerTrainClass() != null) //是班级 
			{
				return ""+LangHelper.getMessage("3000_78")+"";
				
			}
		}
		return "";
	}
	//获取考试根路径名称
	public String getFromName()
	{
		if( getExamination() != null) 
		{ 
			if( getExamination().getOwnerTrainClass() == null) //是考试 
			{
				return  getExamination().getName();
	 
			}
			else if( getExamination().getOwnerTrainClass() != null) //是班级 
			{
				return  getExamination().getOwnerTrainClass().getName();
 
			}
		}
		if( getCourse() != null)
		{
			if( getCourse().getOwnerTrainClass() == null) //是课程
			{
				return  getCourse().getName();
				
			}
			else if(getCourse().getOwnerTrainClass() != null) //是班级 
			{
				return  getCourse().getOwnerTrainClass().getName();
				
			}
		}
		return "";
	}
	//获取上一层名称
	public String getParentName(){
		String parentName="";
		if( getExamination() != null) 
		{ 

			if( getExamination().getOwnerTrainClass() == null) //是考试 
			{
				return  getExamination().getName();
	 
			}
			else if( getExamination().getOwnerTrainClass() != null) //是班级 
			{
				return  getExamination().getOwnerTrainClass().getName()+"/"+getExamination().getName();
 
			}

		}
		if( getCourse() != null)
		{
			if( getCourse().getOwnerTrainClass() == null) //是课程
			{
				
				parentName= getCourse().getName()+"/"+getCourseExaminationAnswer().getCourseTask().getTitle();
				
				
			}
			else if(getCourse().getOwnerTrainClass() != null) //是班级 
			{
				parentName= getCourse().getOwnerTrainClass().getName()+"/"+getCourseExaminationAnswer().getCourseTask().getTitle();
				
			}
		}
		return parentName;
	}
	
	public Examination getCurExamination()
	 {
	return	examination != null  ? examination:getExaminationforPrecise() ;
	}
	
	public boolean isPass() {
		
		//是否已批阅
		if(!this.isMarkingState())
		{
			return false;
		}

		
		// return getNowScore() >= examination.getPassmark();//课程中成绩报告不存在examinaion对象
		double score=0;
		score=this.getAllScore();
		if (getCurExamination() != null  ) {
			if (score == 0) {
				return true;
			}
			 
			return getNowScore() / score * 100 >= getCurExamination().getPassmark();
		}
		 
		else {
			if (score == 0) {
				return true;
			}
			return getNowScore() / score
					* 100 >=((CourseTaskExamination)(courseExaminationAnswer.getCourseTask())).getPassRate(); //courseExaminationAnswer.getPassmark();//
		}
	}
	
	public double getPassScore() {

		 
		// return getNowScore() >= examination.getPassmark();//课程中成绩报告不存在examinaion对象
		double score=0;
		score=this.getAllScore();
		if (getCurExamination() != null  ) {
			if (score == 0) {
				return 0;
			}
			 
			return  score / 100 * getCurExamination().getPassmark();
		}
		 
		else {
			if (score == 0) {
				return 0;
			}
			return  score
					/ 100  * ((CourseTaskExamination)(courseExaminationAnswer.getCourseTask())).getPassRate(); //courseExaminationAnswer.getPassmark();//
		}
	}
	
	public Date getExamintionStartTime()
	{
		if( getCurExamination() != null)
		{
			return  getCurExamination().getStartTime();
		}
		try {
			Timestamp sTime=((CourseTaskExamination)(courseExaminationAnswer.getCourseTask())).getStartTime();
			return   sTime!=null?CommonHelper.getDate(sTime):sTime;
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
		
	}
	public Date getExamintionEndTime()
	{
		if( getCurExamination() != null)
		{
			return  getCurExamination().getDeadline();
		}
		try {
			Timestamp eTime=((CourseTaskExamination)(courseExaminationAnswer.getCourseTask())).getEndTime();
			return   eTime!=null?CommonHelper.getDate(eTime):eTime;
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
		
	}
	//及格分
	public double getOverLineScore() {

		
		double score=0;
		score=this.getAllScore();
		if (getCurExamination() != null) {
			return  score >0 ? score * getCurExamination().getPassmark() / 100d :0d;
		} else {
			return  score >0 ? score*((CourseTaskExamination)(courseExaminationAnswer.getCourseTask())).getPassRate() / 100d :0d; //courseExaminationAnswer.getPassmark();//
		}
	}
	
	public double getAllScore() {
		double score=0;
		for (Answer answer : answerList) {
			
			if(answer.isIshiden())
			{
				continue;
			}
			Question question=answer.getQuestion();
			score+=question.getScore();
			
		}
		return score;
	}
	
	public double getQuestionNumber() {
		int score=0;
		for (Answer answer : answerList) {
			
			if(answer.isIshiden())
			{
				continue;
			}
			 
			score++;
			
		}
		return score;
	}
	
	
	public double getCurrentScore() {
		double score=0;
		for (Answer answer : answerList) {
			if(answer.isIshiden())
			{
				continue;
			}
			score+=answer.getScore();
			
		}
		return score;
	}
	public Double getScoreRate() {
		
		double rate=getAllScore()>0?nowScore*100/getAllScore():0;

		return Double.valueOf(CommonHelper.roundNoOf(rate,2)) ;
	}
	/**
	 * 批阅状态
	 */
	@Column
	private Boolean markingState = false;  //true 已批阅 false 未批阅

	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinColumn(name = "examinationPaper_id")
	private ExaminationPaper examinationPaper;

	// private Map<String,Integer> setting = new HashMap<String,Integer>();

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "examinationReport_id")
	@OrderColumn(name = "answerListIndex")
	private List<Answer> answerList;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "examination_id")
	Examination examination;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "examination_exercise_id")
	private Examination examinationforPrecise;//练习所属考试 
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "ownercourseExamAnswer_id")
	public CourseExaminationAnswer courseExaminationAnswer;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "course_id")
	private Course course;
	@JoinColumn
	private Report_type reportType;

	@Column
	private Boolean validate;
	
	
	/*来源对象信息，JSON格式
	 * {
	 * sourceType:来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训
	 * sourceId:来源id,来源对象,可能是课程，考试，问卷，学习项目，技能培训的id
	 * sourceName:来源对象名称
	 * sourceCode:来源对象编码
	 * }
	 */
	@Column
	private String sourceFromJSONStr;
	
	
	//标志是否有错题
	@Column(nullable= true)
	private Boolean hasWrong;
	
	public Boolean getValidate() {
		return validate!=null?validate:true;
	}
	public void setValidate(Boolean validate) {
		this.validate = validate;
	}
	
	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	public CourseExaminationAnswer getCourseExaminationAnswer() {
		return courseExaminationAnswer;
	}

	public void setCourseExaminationAnswer(CourseExaminationAnswer courseExaminationAnswer) {
		this.courseExaminationAnswer = courseExaminationAnswer;
	}

	public void setUseTime(Long useTime) {
		this.useTime = useTime;
	}

	public long getUseTime() {
		
		return endTime.getTime()-startTime.getTime();
	}

	public Boolean getMarkingState() {
		return markingState;
	}

	public void setMarkingState(Boolean markingState) {
		this.markingState = markingState;
	}

	public List<Answer> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<Answer> answerList) {
		this.answerList = answerList;
	}

	/*
	 * public ExaminationMember getExaminationMember() { return examinationMember; }
	 * public void setExaminationMember(ExaminationMember examinationMember) {
	 * this.examinationMember = examinationMember; }
	 */
	public ExaminationPaper getExaminationPaper() {
		return examinationPaper;
	}

	public void setExaminationPaper(ExaminationPaper examinationPaper) {
		this.examinationPaper = examinationPaper;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public int getIndexing() {
		return indexing;
	}

	public void setIndexing(int indexing) {
		this.indexing = indexing;
	}

	public Double getNowScore() {
		return nowScore;
	}

	public void setNowScore(Session session,double nowScore) {
		
		if( getExamination() != null)
		{
			JSONObject param = new JSONObject();
			param.put("id",  getExamination().getId());
		
		
			TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
		}
		if( getCourse() != null)
		{
			JSONObject param = new JSONObject();
			param.put("id",  getCourse().getId());
		
		
		 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
		}
		
		this.nowScore = nowScore;
	}
    public void setNowScore( double nowScore) { 
		this.nowScore = nowScore;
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

	public boolean isMarkingState() {
		return markingState;
	}

	public void setMarkingState(boolean markingState) {
		this.markingState = markingState;
	}

	public Examination getExamination() {
		return examination;
	}

	public void setExamination(Examination examination) {
		this.examination = examination;
	}

	public Report_type getReportType() {
		return reportType;
	}

	public void setReportType(Report_type reportType) {
		this.reportType = reportType;
	}

	public ApplyCheckExaminationTable getApplyCheckExaminationTable() {
		return applyCheckExaminationTable;
	}

	public void setApplyCheckExaminationTable(ApplyCheckExaminationTable applyCheckExaminationTable) {
		this.applyCheckExaminationTable = applyCheckExaminationTable;
	}
	
	public String getSourceFromJSONStr() {
		return sourceFromJSONStr;
	}
	public void setSourceFromJSONStr(String sourceFromJSONStr) {
		this.sourceFromJSONStr = sourceFromJSONStr;
	}
	
	public Boolean getHasWrong() {
		return hasWrong;
	}
	public void setHasWrong(Boolean hasWrong) {
		this.hasWrong = hasWrong;
	}
	public double calcScore( Session session, BaseDaoNoGenericsImp selectItemDao) throws Exception {
		// TODO Auto-generated method stub
		
		 
		int nCalcCount = 0;
		
		for(int i=0; i<this.getAnswerList().size(); ++i)
		{
			nCalcCount += this.getAnswerList().get(i).getQuestionNumber();
		}
		
		while(nCalcCount > 0)
		{
			nCalcCount --;
			
			boolean hasNoCalc = false;
			
			for(int i=0; i<this.getAnswerList().size(); ++i)
			{
			
				if(!this.getAnswerList().get(i).hasCalc())
				{
					try
					{
						
					 
					if(!this.getAnswerList().get(i).calcScore(this,  this.getAnswerList(), session, selectItemDao) )
					{
						hasNoCalc = true;
					}
					}
					catch   (Exception ep) 
					{
						
						
						throw new Exception(""+LangHelper.getMessage("auto_1687")+""+  ep.getStackTrace());
						
						
						//nCalcCount --;
					}
				} 
			}
			
			
			
			if(!hasNoCalc)
			{
				break  ;
			}
			
			
			
		}
		double totalScore = 0;
		
		for(int i=0; i<this.getAnswerList().size(); ++i)
		{
			totalScore += this.getAnswerList().get(i).getScore();
		}
		return totalScore;
		
	}
	public String getWorkSituation() {
		if(examinationPaper.getExamination()!=null) {
			return examinationPaper.getExamination().getWorkSituation();
		}else {
			return ((CourseTaskExamination)this.getCourseExaminationAnswer().getCourseTask()).getWorkSituation();
		}
	}
	public String getScorePecent() {
		return String.format("%.1f", getAllScore()>0?nowScore*100/getAllScore():100);
	}
	public Examination getExaminationforPrecise() {
		return examinationforPrecise;
	}
	public void setExaminationforPrecise(Examination examinationforPrecise) {
		this.examinationforPrecise = examinationforPrecise;
	}
	public void forceDelete(Session oSession, BaseDaoNoGenericsImp baseDaoNoGenericsImp, IMediator iMediator) {
		
		
		this.setExaminationPaper(null);
		this.setExamination(null);
		this.setExaminationforPrecise(null);
		this.setCourseExaminationAnswer(null);
		this.setCourse(null);
		
		//删除关联的流程
		if(this.getApplyCheckExaminationTable()!=null) {
			
			String applyId=this.getApplyCheckExaminationTable().getId();
			iMediator.deleteWorkFlow(oSession,applyId);
			baseDaoNoGenericsImp.delete(oSession, this.getApplyCheckExaminationTable());
			this.getApplyCheckExaminationTable().setExaminationReport(null);
			this.setApplyCheckExaminationTable(null);
		}
		for (Answer answer : answerList) {
			
			answer.forceDelete();
			answer.setQuestion(null);
			baseDaoNoGenericsImp.delete(oSession,answer);
		}
	}
	public InductionSystemTraining getInductionSystemTrain() {
		InductionSystemTraining chekc=null;
		if(this.getExamination()!=null) {
			chekc=this.getExamination().getInductionSystemTrain();
		}else {
			chekc=this.getCourse().getInductionSystemTrain();
		}
		return chekc;
	}
	public boolean isCompletion() {
		boolean completion=false;
		if(this.getExamination()!=null) {
			completion=this.isPass();
		}else {
			completion=this.getCourse().getAnswer(employee)!=null?this.getCourse().getAnswer(employee).isCompleteCredit():false;
		}
		return completion;
	}
	
	public JSONArray getSnapPictureJSON(DistributionBase distributionBase) {
		JSONArray arr=new JSONArray();
		if(this.getSnapExaminationSet() != null && this.getSnapExaminationSet().size() > 0) {
			
			List<SnapExamination>  snapExamList= this.getSnapExaminationSet().stream().collect(Collectors.toList());;
			Comparator<SnapExamination>  qComparator=null;
			Function<SnapExamination,Timestamp> function = SnapExamination::getCreateTime;
			qComparator=Comparator.comparing(function);
			qComparator=qComparator.reversed();//降序
			snapExamList.sort(qComparator);
			
			for(SnapExamination snap : snapExamList) {
				JSONObject obj= new JSONObject();
				obj.put("fileName", snap.getUploadFileName());
				String filePath=snap.getFilePath();
				obj.put("filePath", distributionBase.fileUrl(filePath));
				if(filePath != null && !filePath.isEmpty()) {
					String  str1=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), filePath.replace("\\", "/"));
					obj.put("preViewPath", str1);
				}
				obj.put("createtime", snap.getCreateTime().toString());
				arr.add(obj);
			}
			
		}
		return arr;
	}
	public TrainBasic getTrainBase() {
		if(this.getExamination()!=null) {
			return this.getExamination();
		}
		if(this.getCourse()!=null) {
			return this.getCourse();
		}
		return null;
	}
	
	//是否能发布消息，考试提交后，需要判断考试对应的学习项目任务已完成的消息
	public boolean needExamPass() {

		//是否已批阅
		if(!this.isMarkingState())
		{
			return true;
		}		
		
		return this.getCurExamination().needExamPass();
	}
	
	//更新考试包括是否有错题
	public void updateHasWrong(BaseDaoNoGenericsImp dao,Session session){
		 List<Answer> answers = this.getAnswerList();
		 if(answers == null || answers.size() == 0){
			 setHasWrong(false);
			 return;
		 }
		 for(Answer  an : answers){
			 Question currentQuestion  = an.getQuestion();
			 if( an != null && (currentQuestion != null) ){
				 
				 an.basicCalculate(dao,session);
				 JSONObject temp = currentQuestion.getJsonData();
				 an.setAnswer(temp);	
				 if( !currentQuestion.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString()) && !(temp.getBoolean("isRight") != null && temp.getBoolean("isRight") == true && (temp.get("isPartRight") == null ||  temp.getBoolean("isPartRight") == false))){
					 setHasWrong(true);
					 return;
				 }			
			 }
		 }
		 setHasWrong(false);
		 
	}
	
	
	//获取考试根路径名称
	public boolean isOpenAI()
	{
		if( getExamination() != null) 
		{ 
			return  getExamination().getOpenAI();
		}
		if( getCourse() != null)
		{
			CourseTaskExamination examTask = (CourseTaskExamination) this.getCourseExaminationAnswer().getCourseTask();	
			return examTask != null ? examTask.getOpenAI() : false;
		}
		return false;
	}
	
}
