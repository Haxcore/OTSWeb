package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/*
 * 学习项目下的培训环节
 * */

@Entity
@Table
public class StudyGroupsRound extends TrainClass implements Cloneable {
	
	
	public StudyGroupsRound() {
		setStudyGRTasks(new ArrayList<StudyGRTask>());
		setCurrentWF(new HashSet<StudyGroupWorkFlowInstance>());
 	}
	
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	/*
	 * 环节名称
	 * */
	@Column
	private String name;
	
	
	/*
	 * 环节绑定的培训内容
	 * 
	 * */
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name="round_id")
	private List<StudyGRTask> studyGRTasks;
	
	
	/*
	 * 学习项目
	 * */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "StudyGroupid")
	private StudyGroup studyGroup;
	
	
	//当前环节的培训流程
	@OneToMany( fetch = FetchType.LAZY)
	@JoinColumn(name="sgr_id")
	private Set<StudyGroupWorkFlowInstance> currentWF;
	
	
	@Column(name="qIndex")
	private Integer qIndex;
	
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	
	public List<StudyGRTask> getStudyGRTasks() {
		return studyGRTasks;
	}
	public void setStudyGRTasks(List<StudyGRTask> studyGRTasks) {
		this.studyGRTasks = studyGRTasks;
	}
	
	public StudyGroup getStudyGroup() {
		return studyGroup;
	}
	public void setStudyGroup(StudyGroup studyGroup) {
		this.studyGroup = studyGroup;
	}	
	
	public Set<StudyGroupWorkFlowInstance> getCurrentWF() {
		return currentWF;
	}
	public void setCurrentWF(Set<StudyGroupWorkFlowInstance> currentWF) {
		this.currentWF = currentWF;
	}	
	public Integer getqIndex() {
		return qIndex;
	}
	public void setqIndex(Integer qIndex) {
		this.qIndex = qIndex;
	}
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果  
		return id.hashCode();
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		StudyGroupsRound other = (StudyGroupsRound) obj;
		return (id.equals(other.getId())); 
	}
	
	public StudyGroupsRound clone(Session session, BaseDaoNoGenerics dao) throws CloneNotSupportedException {
		StudyGroupsRound studyGroupsRound = (StudyGroupsRound) super.clone();
		studyGroupsRound.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );

		studyGroupsRound.setId(UUID.randomUUID().toString());
		studyGroupsRound.setStudyGroup(null);
		studyGroupsRound.setStudyGRTasks(new ArrayList<StudyGRTask>());
		studyGroupsRound.setCurrentWF(new HashSet<StudyGroupWorkFlowInstance>());
		studyGroupsRound.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		studyGroupsRound.setCourseMemberList(new ArrayList<MemberBasic>());
		studyGroupsRound.setHandlers(new HashSet<Employee>());
		studyGroupsRound.setAdminSet(new HashSet<>());
		studyGroupsRound.setClassOverallCommentSet(new HashSet<TrainClassOverallComment>());
		studyGroupsRound.setCourseList(new ArrayList<>());
		studyGroupsRound.setExamList(new ArrayList<>());
		studyGroupsRound.setTrainClassTaskList(new ArrayList<>());
		studyGroupsRound.setStudyGRTasks(new ArrayList<StudyGRTask>());
		studyGroupsRound.setIspart(true);
		studyGroupsRound.setMedalSet(new HashSet<TrainingMedal>());
		studyGroupsRound.setCertSet(new HashSet<TrainingCert>());

		//复制证书和勋章
		if(this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				studyGroupsRound.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				studyGroupsRound.getMedalSet().add(medal);
			}
		}

		
		return studyGroupsRound;
	}
	
	// 环节是否完成
	public boolean isComplete(BaseDaoNoGenerics dao, Employee employee) {
		return isComplete(dao.getSession(),dao,employee);
 
	}
	
	// 环节是否完成
	public boolean isComplete(Session session , BaseDaoNoGenerics dao, Employee employee) {
		for (StudyGRTask task : studyGRTasks) {
			if (task == null) {
				continue;
			}
			if (!task.isComplete(dao, employee)) { 
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * 获取环节进入和完成人数
	 * @param employeeList
	 * @return
	 */
	public Map<String, Integer> getNumber(BaseDaoNoGenerics dao, List<Employee> employeeList) {
		Map<String, Integer> map = new HashMap<String, Integer>();
		int enterNum = 0;
		int completeNum = 0;
		for (Employee employee : employeeList) {
			boolean enterFlag = false;
			boolean completeFlag = true;
			for (StudyGRTask task : studyGRTasks) {
				if (task == null) {
					continue;
				}

				double taksProcess = task.getProcess(employee);
				if (taksProcess > 0) {
					enterFlag = true;
				}

				if(completeFlag){
					if (task.getRequired()) {    // 必做
						if (task.getFinish().equals("1")) {    // 完成或者及格
							if (task.getTaskType() == 1 ? !task.getExamination().isPass_Employee(employee) : task.getProcess(employee) < 100) {
								completeFlag = false;
							}
						} else if (task.getFinish().equals("2")) {    // 任意分数
							if(taksProcess  ==  0){
								completeFlag = false;
							}
						} 
					}else{
						if(!task.hasJoinStudyGroup(employee)){
							completeFlag = false;
						}
					}
				}
			}
			if (enterFlag) {
				enterNum++;
			}
			if (completeFlag) {
				completeNum++;
			}
		}
		map.put("enterNum", enterNum);
		map.put("completeNum", completeNum);
		
		return map;
	}
	
	@Override
	public boolean hasMember(Employee employee2) {
		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().hasMember(employee2);
		}

		return super.hasMember(employee2);
	}
	
	// 判断参数id的任务是否为最后一个未完成的任务
	public boolean isLastCompletedTask(BaseDaoNoGenerics dao, String targetId, Employee emp) {
		for(StudyGRTask task : this.getStudyGRTasksInOrder()) {
			// 是否必做、合格
			// 课程0~100
			// 考试合格
			if(!task.taskIsTargetId(targetId) && task.getRequired()) {
				if (! task.isComplete(dao, emp)) { 
					return false;
				}
			}
		}
		return true;	
	}
	
	@Override
	public Boolean getIsClose() {
		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().getIsClose();
		}

		return null;
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(BaseDaoNoGenerics dao ,Boolean onlyWork){
		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().getEmployeeMemberList(dao,onlyWork);
		}
		return null;
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(Session session,BaseDaoNoGenerics dao,Boolean onlyWork){
		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().getEmployeeMemberList(session,dao,onlyWork);
		}
		return null;
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(Session session, BaseDaoNoGenerics dao, Boolean onlyWork,	String strFilter) {

		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().getEmployeeMemberList(session,dao,onlyWork,strFilter);
		}
		return null;
	}
 
	//获取环节进度
	public Double completeProcess(Session session , BaseDaoNoGenerics dao, Employee employee) {
		if(studyGRTasks == null || studyGRTasks.size() == 0) {
			return 100d;
		}

		int total = studyGRTasks.size();
		int completeNum =0;

		for (StudyGRTask task : studyGRTasks) {
			if (task.isComplete(dao, employee)) { 
				completeNum++;
			}
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return Double.parseDouble(df.format((double) completeNum / total * 100));
	}


	public List<StudyGRTask> getStudyGRTasksInOrder() {
		List<StudyGRTask> studyGRTaskList = studyGRTasks != null ? studyGRTasks.stream().collect(Collectors.toList()) : new ArrayList<StudyGRTask>();
		studyGRTaskList.sort(Comparator.comparing(StudyGRTask::getQIndex));//默认从小到大进行排序
		return studyGRTaskList;
	}
	
	@Override
	public JSONObject getSourceJSON(){
		
		if(this.getStudyGroup() != null) {
			return this.getStudyGroup().getSourceJSON();
		}
		 
		return null;
	}

}
