package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;


/*
 * 
 * 环节对应的学习任务：课程、问卷、考试
 * */
@Entity 
@Table
public class StudyGRTask implements Cloneable {
	 
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	
	/*
	 * 关联的培训环节
	 * */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "round_id", nullable = true) 
	private StudyGroupsRound studyGroupsRound;
	
	/*
	 * 关联的考试
	 * */
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "examination", nullable = true)
	private Examination examination;
	
	/*
	 * 关联的课程
	 * */
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "course", nullable = true) 
	private Course course;

	/*
	 * 关联的问卷
	 * */
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "questionnaire", nullable = true) 
	private Questionnaire questionnaire;
	
	
	/*
	 * 复制时关联的id
	 * */
	@Column(nullable = true)
	private String  cloneId;
	
	
    /*
     * 
     *学习项目中的环节下使用，是否必学
     * */
    @Column( nullable = true)
	private Boolean required;


	@Column(name="qIndex")
	private Integer qIndex;
	
	/*
	 * 成绩权重
	 * */
	@Column
	private Double weight;
	

	public Integer getqIndex() {
		return qIndex;
	}

	public void setqIndex(Integer qIndex) {
		this.qIndex = qIndex;
	}

	public Double getWeight() {
		return weight;
	}

	public void setWeight(Double weight) {
		this.weight = weight;
	}

	public Integer getQIndex() {
		return qIndex;
	}

	public void setQIndex(Integer qIndex) {
		this.qIndex = qIndex;
	}


	/**
     * 完成条件,1:及格/完成，2：任意分数
     */
    @Column
    private String finish;
    
    // 是否需要电子签名
    @Column
    private Boolean needSign;
	
	public Boolean getRequired() {
		return required;
	}
	public void setRequired(Boolean required) {
		this.required = required;
	}
	
	public String getFinish() {
		return finish;
	}
	public void setFinish(String finish) {
		this.finish = finish;
	}
	
	public Boolean getNeedSign() {
		return needSign != null ? needSign : false;
	}

	public void setNeedSign(Boolean needSign) {
		this.needSign = needSign;
	}


	@Version
	private int version; 

	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}
	
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
  		this.id = id;
	}
	public Examination getExamination() {
		return examination;
	}
	public void setExamination(Examination examination) {
		this.examination = examination;
	}
	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}	
	
	public Questionnaire getQuestionnaire() {
		return questionnaire;
	}

	public void setQuestionnaire(Questionnaire questionnaire) {
		this.questionnaire = questionnaire;
	}
	
	public String getCloneId() {
		return cloneId;
	}
	public void setCloneId(String cloneId) {
		this.cloneId = cloneId;
	}
	
	
	public StudyGroupsRound getStudyGroupsRound() {
		return studyGroupsRound;
	}

	public void setStudyGroupsRound(StudyGroupsRound studyGroupsRound) {
		this.studyGroupsRound = studyGroupsRound;
	}

	public Integer getTaskType() {

		if(this.getCourse() != null)
		{
			return 0;
		}else if(this.getExamination() != null) {
			return 1;
		}else if(this.getQuestionnaire() != null ) {
			return 2;
		}
		return null;
	}
	
	public String getTrainSourceId() {

		if(this.getCourse() != null)
		{
			return this.getCourse().getSourceId();
		}else if(this.getExamination() != null) {
			return this.getExamination().getSourceId();
		}else if(this.getQuestionnaire() != null ) {
			return this.getQuestionnaire().getSourceId();
		}
		return null;
	}
	
	public String getTrainBasicId() {

		if(this.getCourse() != null)
		{
			return this.getCourse().getId();
		}else if(this.getExamination() != null) {
			return this.getExamination().getId();
		}else if(this.getQuestionnaire() != null ) {
			return this.getQuestionnaire().getId();
		}
		return null;
	}
	
	
	public Long getUseTime(Session session,BaseDaoNoGenerics dao,Employee iter) {
		if(this.getCourse() != null)
		{
			return this.getCourse().getUseTime(session, dao, iter);
		}

		if(this.getExamination() != null)
		{
			return this.getExamination().getUseTime(session, dao, iter);
		}
		
		if(this.getQuestionnaire() != null)
		{
			return this.getQuestionnaire().getUseTime(session, dao, iter);
		}
			
		return null;

	}
	
	
	public double getProcess(Employee iter) {

		if(this.getCourse() != null)
		{
			return this.getCourse().getProcess(iter);
		}
		
		if(this.getExamination() != null)
		{
			return this.getExamination().getProcess(iter);
		}
		
		if(this.getQuestionnaire() != null)
		{
			return this.getQuestionnaire().getProcess(iter);
		}
		
		return 0;

	}
	
	public boolean taskIsTargetId(String id) {
		return getTrainBasicObject() != null && getTrainBasicObject().getId().equals(id);
	}

	public boolean isComplete(BaseDaoNoGenerics dao, Employee employee) {
		if (this.getRequired()) {    // 必做
			if (this.getFinish().equals("1")) {
				if (this.getTaskType() == 1 ? this.getExamination().isPass_Employee(employee) : this.getProcess(employee) == 100) {
					return true;
				}
			} else if (this.getFinish().equals("2") && this.getProcess(employee) > 0) {
				return true;
			}
		} else {    // 非必做
			//添加是否参与该学习项目的判断
			return hasJoinStudyGroup(employee);
		}

		return false;
	}
	
	
	public int completeNum(BaseDaoNoGenerics dao, List<Employee> employeeList) {
		int count = 0;
		for (Employee employee : employeeList) {
			if (this.getRequired()) {    // 必做
				if (this.getFinish().equals("1")) {
					if (this.getTaskType() == 1 ? this.getExamination().isPass_Employee(employee) : this.getProcess(employee) == 100) {
						count++;
					}
				} else if (this.getFinish().equals("2") && this.getProcess(employee) > 0) {
					count++;
				}
			} else {    // 非必做
				
				//添加是否参与该学习项目的判断
				if( hasJoinStudyGroup(employee)){
					count++;
				}
			
			}
		}
		
		return count;
	}
	
	public String getName() {

		if(this.getCourse() != null)
		{
			return this.getCourse().getName();
		}

		if(this.getExamination() != null)
		{
			return this.getExamination().getName();
		}

		if(this.getQuestionnaire()!= null)
		{
			return this.getQuestionnaire().getName();
		}
		return "";
	}
	
	public String getTypeText() {
		if(this.getCourse() != null)
		{
			return LangHelper.getMessage("4000_30");
		}

		else if(this.getExamination() != null)
		{
			return  LangHelper.getMessage("examinationtask");
		}
		else if(this.getQuestionnaire() != null)
		{
			return  LangHelper.getMessage("Questionnairetask");
		}
		return "";
	}
	
	/*
	 * 获取学员最近一次的考试报告
	 * 
	 * */
	public String getEmployeeReport(Employee employee) {
		
 		if( getExamination() != null)
		{
			List<ExaminationReport> list = getExamination().getEmployeeReportList(employee.getId(),true);
			
			if(list.size() > 0)
			{
				return list.get(list.size()  - 1 ).getId();
			}		
			 
		}
		return "";
	}
	
	public TrainBasic getTrainBasicObject() {
		TrainBasic train=null;
		if(course !=null) {
			train=course;
		}else if(examination != null ) {
			train=examination;
		}else if(questionnaire != null ) {
			train=questionnaire;
		}
		return train;
	}
	
	
	public void deleteReference(Session oSession,BaseDaoNoGenericsImp dao,IMediator iMediator) {
		// 删除taskRecord
		List<SGRTaskRecord> taskRecordList = dao.findByHQL(oSession, "from SGRTaskRecord as E where E.studyGRTask.id = \'" + this.getId() + "\'", SGRTaskRecord.class);
		if (taskRecordList.size() > 0) {
			for (SGRTaskRecord taskRecord : taskRecordList) {
				taskRecord.setStudyGRTask(null);
				dao.delete(oSession, taskRecord);
			}
		}
		if(course!=null) {
			course.forceDelete(oSession, dao,iMediator);
			dao.delete(oSession, course);
			this.setCourse(null);
		}else if(examination != null ){
			examination.forceDelete(oSession, dao,iMediator);
			dao.delete(oSession, examination);
			this.setExamination(null);
		}else if(questionnaire != null ){
			//删除答案与目标用户等数据
			List<StudyGroupMember> qms=dao.findByHQL(oSession,"from StudyGroupMember where owner.id=?0",StudyGroupMember.class,this.getStudyGroupsRound().getStudyGroup().getId());
			for (StudyGroupMember q : qms) {
				QuestionnaireMemAsetsObj qs=q.getQuestionnaireMemberAnswerSetObj(dao, oSession);
				
				if(qs.getQuestionnaireMemberAnswerSet() != null) {
					for(QuestionnaireMemberAnswer qanswer : qs.getQuestionnaireMemberAnswerSet() ) {
						if(qanswer.getAnswerList() != null) {
							for(Answer answer : qanswer.getAnswerList()) {
								answer.forceDelete();
								answer.setQuestion(null);
								answer.setQuestionnaireMember(null);
								dao.delete(oSession, answer);
							}
							qanswer.getAnswerList().clear();
						}
					}
					qs.getQuestionnaireMemberAnswerSet().clear();
				}
				
				dao.delete(oSession, qs);
				q.setOwner(null);
				dao.delete(oSession, q);
			}
			
			questionnaire.forceDelete(oSession, dao,iMediator);
			dao.delete(oSession, questionnaire);
			this.setQuestionnaire(null);
		}
	}
	
	public StudyGRTask clone(Session session, BaseDaoNoGenerics dao) throws CloneNotSupportedException {
		StudyGRTask task = (StudyGRTask) super.clone();
		//task.setId(UUID.randomUUID().toString());
//		try {
//			task.setExamination(examination != null ? examination.getClone(session, dao) : null);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		task.setCourse(course != null ? course.getClone(session, dao) : null);
//		task.setQuestionnaire(questionnaire != null ? questionnaire.cloneQuestionnaire(session, dao) : null);
		
		task.setExamination(null);
		task.setCourse(null);
		task.setQuestionnaire(null);
		task.setStudyGroupsRound(null);
		task.setCloneId(this.getId());
 		return task;
	}
	
	//判断是否参与了学习项目的学习
	public boolean hasJoinStudyGroup(Employee emp){
 		Set<Employee> patSet = this.getStudyGroupsRound().getStudyGroup().getParticipantSet();		
		return patSet != null &&  patSet.contains(emp);
	}
	public Set<TrainBasic> getAllTrainBasic() {
		Set<TrainBasic> trainBasics =new HashSet<TrainBasic>();
		trainBasics.add(this.getTrainBasicObject());
		return trainBasics;
	}

	//对于考试任务是否需要考试及格才发送考试已完成的消息
	public boolean needExamPass() {
		if (this.getRequired()) {// 必做
			if (this.getFinish().equals("1")) {//考试及格或者完成
				
				if(this.getTaskType() == 1) {//考试需要及格
					return true;
				}else {//课程和问卷完成即可
					return false;
				}				
				
			} else if (this.getFinish().equals("2")) {//任意分数
				return false;
			}
		} else {// 非必做
			return false;//选择
		}
		return true;
	}

	public boolean hasStudyRecords() {
		
		if(this.getCourse()!=null) {
			if(this.getCourse().getCourseMemberAnswerList() != null && this.getCourse().getCourseMemberAnswerList().size() > 0) {
				return true;
			}
			
		}else if(this.getExamination() != null ){
			if(this.getExamination().getAllReportList(true).size() > 0) {
				return true;
			}
			 
		}else if(this.getQuestionnaire() != null ){
			if(this.getQuestionnaire().getQuestionnaireMemberAnswerList() != null && this.getQuestionnaire().getQuestionnaireMemberAnswerList().size() > 0) {
				return true;
			}
		}
		return false;
	}

	public boolean hasStudyRecords(Employee employee) {
		if(this.getCourse()!=null) {
			if(this.getCourse().getProcess(employee) > 0) {
				return true;
			}

		}else if(this.getExamination() != null ){
			if(this.getExamination().getProcess(employee) > 0) {
				return true;
			}

		}else if(this.getQuestionnaire() != null ){
			if(this.getQuestionnaire().getProcess(employee) > 0) {
				return true;
			}
		}
		return false;
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		StudyGRTask other = (StudyGRTask) obj;
		 return	 (id.equals(other.getId()));  
	}

}
