package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeTrainingCert;
import com.supcon.organizeEntity.EmployeeTrainingMedal;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;

 
/*
 * 记录学习项目中学员的培训流程
 * 
 * */
@Entity 
@Table
public class StudyGroupWorkFlowInstance {

	//状态初始化构造函数
	public StudyGroupWorkFlowInstance(StudyGroup group, Employee employee) {
		setCurNode(group != null && group.getStudyGroupsRoundListInOrder().size() > 0 ? group.getStudyGroupsRoundListInOrder().get(0) : null);
		setoEmployee(employee);
	}
	
	//状态初始化构造函数
	public StudyGroupWorkFlowInstance() {
		
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;

	//当前环节
	@ManyToOne(fetch = FetchType.LAZY) 
	@JoinColumn(name = "sgr_id", nullable = true)
	private StudyGroupsRound curNode;

	//学员
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employeeID", nullable = true)
	private Employee oEmployee;
	
	//所有培训环节	
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="sgwf_sgr" )
	private List<StudyGroupsRound> allStudyGroupsRounds;
	
	// 学习项目
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "studyGroupid", nullable = true)
	private StudyGroup owner;
	
	@Version
	private int version;
	
	
	public List<StudyGroupsRound> getAllStudyGroupsRounds() {
		return allStudyGroupsRounds;
	}

	public void setAllStudyGroupsRounds(List<StudyGroupsRound> allStudyGroupsRounds) {
		this.allStudyGroupsRounds = allStudyGroupsRounds;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		StudyGroupWorkFlowInstance other = (StudyGroupWorkFlowInstance) obj;
		return (id.equals(other.getId()));

	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

 

	public Employee getoEmployee() {
		return oEmployee;
	}

	public void setoEmployee(Employee oEmployee) {
		this.oEmployee = oEmployee;
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果
		return id.hashCode();
	}

	
	public void setCurNode(StudyGroupsRound curNode) {
		this.curNode = curNode;
	}
	
	public StudyGroupsRound getCurNode() {
		return curNode;
	}

	public StudyGroup getOwner() {
		return owner;
	}

	public void setOwner(StudyGroup owner) {
		this.owner = owner;
	}
	
	//更新学员节点
	public void  updateWF(Session session, BaseDaoNoGenericsImp dao, Employee emp ,TrainBasic trainBasic) {

		//查询发布状态的学习项目
		List<StudyGroup> studyTaskList=dao.findByHQL(session, "from StudyGroup where state = 1  and ( isClose is null or isClose = 0)", StudyGroup.class);
		for( StudyGroup  sg : studyTaskList) {
			
			TrainBasicType_Enum trainType = sg.getTrainBasicType();
		    
			for(int index= 0; index < sg.getStudyGroupsRoundListInOrder().size() ; index++) {
				
				StudyGroupsRound round = sg.getStudyGroupsRoundListInOrder().get(index);
				
 				for( int  i = 0; i<  round.getStudyGRTasksInOrder().size(); i++) {
					StudyGRTask task = round.getStudyGRTasksInOrder().get(i);
					if (task == null) {
						continue;
					}
					
					if(task.getTrainBasicObject().getId().equals(trainBasic.getId())){
											
						//记录学习培训记录
						SGRTaskRecord ic=new SGRTaskRecord();
						ic.setEmployee(emp);
						ic.setStudyGRTask(task);
						ic.setOverTime(new Timestamp(System.currentTimeMillis()));
						dao.save(session, ic);
						
						//记录竞赛流程学员学习记录
						if(trainType != null && trainType.equals(TrainBasicType_Enum.Competition)){
							CompProcess process  = (CompProcess)sg;
							CompProcessMemberAnswer cmpAnswer =	process.getAnswer(emp);
							if(cmpAnswer == null)
							{
								cmpAnswer = new CompProcessMemberAnswer();
								cmpAnswer.setEmployee(emp);
								cmpAnswer.setCompProcess(process); 
								process.getCompMemberAnswerList().add(cmpAnswer);
								dao.save(session,cmpAnswer);
							}
							cmpAnswer.getAnswerSet().add(ic);
							
						}
						
						{

							boolean isPass =true;
							if(task.getTaskType() != null ) {
								if(task.getTaskType() == 0) {//判断课程是否完成学分
									if(!task.getCourse().isCompleteCredit(emp)) {//课程未完成学分
										isPass=false;
									}
								}else if(task.getTaskType() == 1) {//判断考试是否及格
									if(!task.getExamination().isPass_Employee(emp)) {//考试未通过
										isPass=false;
									}
								}

							}
							
							if(isPass && !emp.hasAcquireTargetMedal(session, trainBasic.getId())){

								Date currentData = null;
								try {
									currentData = CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss");
								} catch (ParseException e1) {
									// TODO Auto-generated catch block
									e1.printStackTrace();
								}
								TrainingMedal trainingCert = new TrainingMedal();
								{
									trainingCert.setTalentType(null);
									trainingCert.setName(trainBasic.getName());
									// 系统参数——工作单位
									SystemSetting setting = dao.findById(session,CommonHelper.systemSettingId, SystemSetting.class);
									trainingCert.setCertOrg(setting.getComanyName());
									trainingCert.setCreateTime(currentData);
									trainingCert.setDelete(false);
									trainingCert.setEffectType("0");
									dao.save(session, trainingCert);
								}
								
								//颁发勋章
								EmployeeTrainingMedal etc = new EmployeeTrainingMedal();
								etc.setTrainingMedal(trainingCert);
 								etc.setBasicId(trainBasic.getId());
								etc.setOwner(emp);
								etc.setAcquireTime(currentData);
								dao.save(session, etc);
								emp.getMedalSet().add(etc);

							}	
						}
			
						
						// 判断其他任务是否完成
						if(round.isLastCompletedTask(dao, trainBasic.getId(), emp)) {    // 其他任务都已完成
							
							//更新StudyGroupWorkFlowInstance(学员培训流程)
							List<StudyGroupWorkFlowInstance> studyWFList = dao.findByHQL(session, "from StudyGroupWorkFlowInstance where oEmployee.id = '"+emp.getId()+"'  and  owner.id = '"+sg.getId()+"' ", StudyGroupWorkFlowInstance.class);
							if(studyWFList != null && studyWFList.size() > 0) {
								StudyGroupWorkFlowInstance currentWF=  studyWFList.get(0);
								StudyGroupsRound curentRound =	currentWF.getCurNode();

								if(curentRound == null) {
									return;
								}
								
								//接触当前绑定环节的绑定
								curentRound.getCurrentWF().remove(currentWF);
								dao.update(session, curentRound);

								//指定下一个环节

								if( index  !=sg.getStudyGroupsRoundListInOrder().size() -1) {    // 不是最后一个环节

									StudyGroupsRound  nextRound = sg.getStudyGroupsRoundListInOrder().get(index + 1);
									currentWF.setCurNode(nextRound);
									nextRound.getCurrentWF().add(currentWF);
									dao.update(session, nextRound);
									dao.update(session, currentWF);
									
									initWF(session,dao,emp,sg);//递归遍历
								
								}else {//已经是最后一个环节

									currentWF.setCurNode(null);
									dao.update(session, currentWF);

									//发布证书
									pushCertInner(sg,emp,session,dao);
								}
 
							}
							
							//记录培训环节任务记录
							SGRoundRecord sgRoundRecord=new SGRoundRecord();
							sgRoundRecord.setEmployee(emp);
							sgRoundRecord.setRound(round);
							sgRoundRecord.setOverTime(new Timestamp(System.currentTimeMillis()));
							dao.save(session, sgRoundRecord);
							
						}
						
						return ;//已经找到匹配的学习培训内容，return所有循环
					}
					
				}
			}
		}
	}
	
	//递归遍历初始化学员节点
	public void  initWF(Session session, BaseDaoNoGenericsImp dao, Employee emp ,StudyGroup studyGroup) {
		
		//获取人员的工作流
		List<StudyGroupWorkFlowInstance> studyWFList = dao.findByHQL(session, "from StudyGroupWorkFlowInstance where oEmployee.id = '"+emp.getId()+"'  and  owner.id = '"+studyGroup.getId()+"' ", StudyGroupWorkFlowInstance.class);
		if(studyWFList != null && studyWFList.size() > 0) {
			StudyGroupWorkFlowInstance currentWF=  studyWFList.get(0);
			StudyGroupsRound curentRound =	currentWF.getCurNode();
			if(curentRound == null){
				return;
			}
			
			//判断当前节点是否学习完成
			if(curentRound.isComplete(session, dao, emp)){
				//接触当前绑定环节的绑定
				curentRound.getCurrentWF().remove(currentWF);
				dao.update(session, curentRound);

				for(int index= 0; index < studyGroup.getStudyGroupsRoundListInOrder().size() ; index++) {

					StudyGroupsRound round = studyGroup.getStudyGroupsRoundListInOrder().get(index);
					if(round.equals(curentRound)){

						if( index  !=  studyGroup.getStudyGroupsRoundListInOrder().size() -1) {    // 不是最后一个环节

							StudyGroupsRound  nextRound = studyGroup.getStudyGroupsRoundListInOrder().get(index + 1);
							currentWF.setCurNode(nextRound);
							nextRound.getCurrentWF().add(currentWF);
							dao.update(session, nextRound);
//							dao.update(session, currentWF);

							initWF(session,dao,emp,studyGroup);//递归遍历

						}else {//已经是最后一个环节

							currentWF.setCurNode(null);
//							dao.update(session, currentWF);	
							
							//发布证书
							pushCertInner(studyGroup,emp,session,dao);
							
							return;
						}
						return;
					}
				}
			}
			
			
		}

	}
	
	//发布证书
	public void pushCertInner(StudyGroup sg, Employee emp , Session session,BaseDaoNoGenerics dao) {
		TrainingCert cert = sg.getFirstCertSet();
		//绑定学习项目证书
		if(sg.getNeedCert() !=null && sg.getNeedCert() && cert != null){
			if(!emp.hasAcquireTargetCert(session, cert)){

				Date currentData = null;
				try {
					currentData = CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss");
				} catch (ParseException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
				//颁发证书
				EmployeeTrainingCert etc = new EmployeeTrainingCert();
				etc.setTrainingCert(cert);
				etc.setBasicId(sg.getId());
				etc.setOwner(emp);
				etc.setAcquireTime(currentData);
				etc.setCertNumber(GlobleCodeMsg.getInstance().getMaxSkillTrainingCertStr(dao, session));

				dao.save(session, etc);
				emp.getCertSet().add(etc);   

			}	
		}
		//发送项目项目完成的消息
		if(sg.getTrainPlanTask() != null && sg.getTrainPlanTask().getOwner() != null){
			JSONObject param = new JSONObject();
			param.put("id",  sg.getTrainPlanTask().getOwner().getId() );
			param.put("eid", emp.getId() );
			param.put("type", "publish");
			TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.UPDATE_STUDYGRUOP_CONPLETEINFO, param);
		}
	}
	
}
