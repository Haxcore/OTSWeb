package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


/*
 * 
 * 学习项目
 * 
 * */

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)/*会为父类和子类维护各自的数据表*/
public class StudyGroup extends TrainBasic {
	
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	public StudyGroup()
	{
		setState(TrainState.nopublish);
		setIsTemplate(false);
		setStudyGroupsRoundList(new ArrayList<StudyGroupsRound>());
		setSgWfFlowInstances(new HashSet<StudyGroupWorkFlowInstance>());
		setAdminSet(new HashSet<Employee>());
		setParticipantSet(new HashSet<Employee>());
	}
	
	/*
	 * 类别
	 * */
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="typeid")
	private CommTree type;
	
	/*
	 * 培训环节
	 * */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="StudyGroupid")
	private List<StudyGroupsRound> studyGroupsRoundList;
	
	/*
	 * 培训流程
	 * */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="studyGroupid")
	private Set<StudyGroupWorkFlowInstance> sgWfFlowInstances;
	
	/*
	 * 创建人
	 * */
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="uploaderID")
	private Employee createBy;
	
	/*创建时间*/
	@Column
	private Date createTime;

	/*
	 * 名称
	 * */
	@Column
	private String name;

	/*
	 * 是否开放加入
	 * */
	@Column
	private	Boolean isOpen;
	
	@Column
	private	TrainState state;

	/*
	 * 关联的审核流程
	 * */
	@Column
	private String wfid;
	
	/*
	 * 简介
	 * */
	@Column(name = "intructionex")
	@Lob
	private	String intruction;
	
	/*
	 * 备注
	 * */
	@Column
	private	String remark;
	
	// 可见设置，true: 全部环节，前端传参"1"，false: 仅自己触发的环节，前端传参"0"
	@Column(nullable = true)
	private Boolean visible;
	
	// 是否为模板
	@Column
	private Boolean isTemplate;

	/*
	 * 封面图片路径
	 * */
	@Column
	private	String imgServerPath;
	
	/*
	 * 是否正在申请中
	 * */
	@Column
	private	Boolean isApply;

	// 是否为人才培训计划的部分
	@Column
	private Boolean isPart;

	// 人才培训计划任务
	@ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name = "trainPlanTaskId", nullable = true)
	private TrainPlanTask trainPlanTask;
	
	// 更新人
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "updateID")
	private Employee updateBy;
	
	// 更新时间
	@Column
	private Date updateTime;

	/*
	 * 管理员
	 * */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="StudyGroup_Employee",joinColumns={@JoinColumn(name="StudyGroup_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;
	
	
	/*
	 * 参与者
	 * */
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="StudyGroup_Participant",joinColumns={@JoinColumn(name="StudyGroup_id")},inverseJoinColumns ={@JoinColumn(name="Participant_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> participantSet;
	
	
	/*
	 * 是否添加证书 
	 * */
	@Column(nullable=true)
	private	Boolean needCert;
	
	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}
	
	

	public Set<Employee> getParticipantSet() {
		return participantSet;
	}

	public void setParticipantSet(Set<Employee> participantSet) {
		this.participantSet = participantSet;
	}

	@Override
	public String getName() {
		return name;
	}

	public void setName(String name) {
		super.setCommonName(name);
		this.name = name;
	}

	// 获取学员学习进度
	public double getProcess(Employee employee) {
		if(this.getStudyGroupsRoundListInOrder().size() == 0) {
			return 0;
		}
		double process = 0;
		int total = 0;
		
		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
			List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
			for (StudyGRTask task : taskList) {
				if (task == null) {
					continue;
				}
				process += task.getProcess(employee);
				total++;
			}
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return total != 0 && process != 0  ?  Double.parseDouble(df.format( process / total)) : 0;
	}
	
	public String getWfid() {
		return wfid;
	}
	
	public void setWfid(String wfid) {
		this.wfid = wfid;
	}
	
	public String getIntruction() {
		return intruction;
	}

	public void setIntruction(String intruction) {
		this.intruction = intruction;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public Boolean getVisible() {
		return visible;
	}

	public void setVisible(Boolean visible) {
		this.visible = visible;
	}

	public Boolean getIsTemplate() {
		return isTemplate == null ? false : isTemplate;
	}

	public void setIsTemplate(Boolean isTemplate) {
		this.isTemplate = isTemplate;
	}

	public CommTree getType() {
		return type;
	}
	
	public void setType(CommTree type) {
		this.type = type;
	}

	public Employee getCreateBy() {
		return createBy;
	}

	public void setCreateBy(Employee createBy) {
		this.createBy = createBy;
	}
	
	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public TrainState getState() {
		return state;
	}
	public void setState(TrainState state) {
		this.state = state;
	}

	/*
	 * 获取发布状态
	 * */
	public String getStateText()
	{
		if(getState() == TrainState.nopublish) {
			return LangHelper.getMessage("4000_10");
		}
		return LangHelper.getMessage("auto_1670");
	}
	
	//获取学员数量
	public int getEmpCount(BaseDaoNoGenerics dao) {
		return getEmployeeMemberList(dao,true).size();
	}

	//判断是否在有效期
	public Boolean isWithinTimeFrame() throws ParseException {
		if (this.getStartTimeTamp() != null && this.getStartTimeTamp().getTime() > CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime()) {
			return false;
		}
		if (this.getEndTimeTamp() != null && this.getEndTimeTamp().getTime() < CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime()) {
			return false;
		}
		
		return true;
	}

	public Boolean getIsOpen() {
		return isOpen == null ? false : isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

	public boolean isPublish() {
		return  this.getState() == TrainState.publish;
	}

	public Boolean getIsApply() {
		return isApply == null ? false : isApply;
	}

	public void setIsApply(Boolean isApply) {
		this.isApply = isApply;
	}

	public Boolean getPart() {
		return isPart;
	}

	public void setPart(Boolean part) {
		isPart = part;
	}

	public TrainPlanTask getTrainPlanTask() {
		return trainPlanTask;
	}

	public void setTrainPlanTask(TrainPlanTask trainPlanTask) {
		this.trainPlanTask = trainPlanTask;
	}

	public Employee getUpdateBy() {
		return updateBy;
	}

	public void setUpdateBy(Employee updateBy) {
		this.updateBy = updateBy;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public List<StudyGroupsRound> getStudyGroupsRoundList() {
		return studyGroupsRoundList;
	}
	
	public List<StudyGroupsRound> getStudyGroupsRoundListInOrder() {
		
 		List<StudyGroupsRound> roundList =studyGroupsRoundList != null ? studyGroupsRoundList.stream().collect(Collectors.toList()) : new ArrayList<StudyGroupsRound>();
		roundList.sort(Comparator.comparing(StudyGroupsRound::getqIndex));//默认从小到大进行排序
		return roundList;
	}

	public void setStudyGroupsRoundList(List<StudyGroupsRound> studyGroupsRoundList) {
		this.studyGroupsRoundList = studyGroupsRoundList;
	}

	public String getImgServerPath() {
		return imgServerPath;
	}

	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}
	
	public Set<StudyGroupWorkFlowInstance> getSgWfFlowInstances() {
		return sgWfFlowInstances;
	}

	public void setSgWfFlowInstances(Set<StudyGroupWorkFlowInstance> sgWfFlowInstances) {
		this.sgWfFlowInstances = sgWfFlowInstances;
	}

	/**查询是否该成员对象是否已经参学习项目任务
	 * @param member
	 * @return
	 */
	public boolean hasAnswers(StudyGroupMember member, BaseDaoNoGenericsImp dao) {
		if (member.getEmployee() != null) {
			return this.hasRecord(member.getEmployee(), dao);
		} else if (member.getDepartment() != null) {
			List<Employee> employeeList = member.getDepartment().getEmployeeListEx();
			for (Employee employee : employeeList) {
				if (this.hasRecord(employee, dao)) {
					return true;
				}
			}
		} else if (member.getQuarters() != null) {
			for (Employee employee : member.getQuarters().getEmployeeMapEx()) {
				if (this.hasRecord(employee, dao)) {
					return true;
				}
			}
		}
		
		return false;
	}
	
	// 学员是否有学习记录
	public boolean hasRecord(Employee employee, BaseDaoNoGenericsImp dao) {
		String taskIdStr = "";
		List<String> filterList = new ArrayList<>();
		filterList.add("E.employee.id = \'" + employee.getId() + "\'");
		if (this.getStudyGroupsRoundListInOrder().size() > 0) {
			for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
				if (round == null) {
					continue;
				}
				List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
				if (taskList.size() > 0) {
					for (StudyGRTask task : taskList) {
						if (task == null) {
							continue;
						}
						if (taskIdStr.isEmpty()) {
							taskIdStr = "\'" + task.getId() + "\'";
						} else {
							taskIdStr += ",\'" + task.getId() + "\'";
						}
					}
				}
			}
		}
		if (StringUtils.isNotBlank(taskIdStr)) {
			filterList.add("E.studyGRTask in (" + taskIdStr + ")");
		}
		int count = Integer.parseInt(dao.findCountByHQL("select count(*) from SGRTaskRecord as E" + TableHelper.buildfilter(filterList, true)).toString());
//		List<SGRTaskRecord> studyGroupTaskRecordList = this.SGRTaskRecordList(session, dao);
		
		return count > 0 ? true : false;
	}
	
	// 删除时调用
	public boolean hasRecord(Session session, BaseDaoNoGenerics dao) {
		String taskIdStr = "";
		if (this.getStudyGroupsRoundListInOrder().size() > 0) {
			for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
				if (round == null) {
					continue;
				}
				List<StudyGRTask> taskList = round.getStudyGRTasks();
				if (taskList.size() > 0) {
					for (StudyGRTask task : taskList) {
						if (task == null) {
							continue;
						}
						if (taskIdStr.isEmpty()) {
							taskIdStr = "\'" + task.getId() + "\'";
						} else {
							taskIdStr += ",\'" + task.getId() + "\'";
						}
					}
				}
			}
		}
		if (taskIdStr.isEmpty()) {
			return false;
		}
		Long count = (Long) dao.findCountByHQL(session, "select count(*) from SGRTaskRecord as E where E.studyGRTask in (" + taskIdStr + ")");
//			List<SGRTaskRecord> studyGroupTaskRecordList = this.SGRTaskRecordList(session, dao);
		
		return count > 0 ? true : false;
	}
	
	// 删除时调用
	@Override
	public void forceDelete(Session session, BaseDaoNoGenericsImp dao, IMediator iMediator) {
		super.forceDelete(session, dao,iMediator);
		
		Set<StudyGroupWorkFlowInstance> sgWfFlowInstances = this.getSgWfFlowInstances();
		Iterator<StudyGroupWorkFlowInstance> workFlowIter = sgWfFlowInstances.iterator();
		while(workFlowIter.hasNext()) {
			StudyGroupWorkFlowInstance workFlowInstance = workFlowIter.next();
			workFlowIter.remove();
			StudyGroupsRound curNode = workFlowInstance.getCurNode();
			// 解除绑定
			if (curNode != null) {
				curNode.getCurrentWF().remove(workFlowInstance);
				dao.update(session, curNode);
			}
			workFlowInstance.getOwner().getSgWfFlowInstances().remove(workFlowInstance);
			dao.update(session, workFlowInstance.getOwner());
			workFlowInstance.setCurNode(null);
			workFlowInstance.setOwner(null);
			dao.delete(session, workFlowInstance);
		}
		
		List<StudyGroupsRound> studyGroupsRoundList = this.getStudyGroupsRoundList();
		for (int j = studyGroupsRoundList.size() - 1; j >= 0; j--) {
			StudyGroupsRound studyGroupsRound = studyGroupsRoundList.get(j);
			studyGroupsRoundList.remove(studyGroupsRound);
			// 删除roundRecord
			List<SGRoundRecord> roundRecordList = dao.findByHQL(session, "from SGRoundRecord as E where E.round.id = \'" + studyGroupsRound.getId() + "\'", SGRoundRecord.class);
			if (roundRecordList.size() > 0) {
				for (SGRoundRecord roundRecord : roundRecordList) {
					roundRecord.setRound(null);
					dao.delete(session, roundRecord);
				}
			}
			
			List<StudyGroupWorkFlowInstance> wfList = dao.findByHQL(session, "from StudyGroupWorkFlowInstance as E where E.curNode.id = \'" + studyGroupsRound.getId() + "\'", StudyGroupWorkFlowInstance.class);
			if(wfList != null ){
				for(StudyGroupWorkFlowInstance wf : wfList){
					wf.setCurNode(null);
					dao.update(session,wf);
				}
			}

			
			if(studyGroupsRound.getCurrentWF() != null ){
				for(StudyGroupWorkFlowInstance wf : studyGroupsRound.getCurrentWF()){
					if(wf.getAllStudyGroupsRounds() != null && wf.getAllStudyGroupsRounds().contains(wf)){
						wf.getAllStudyGroupsRounds().remove(wf);
						dao.update(session,wf);
					}
				}
				studyGroupsRound.setCurrentWF(null);
			}
			
			List<StudyGRTask> tasks = studyGroupsRound.getStudyGRTasks();
			for (int k = tasks.size() - 1; k >= 0; k--) {
				StudyGRTask task = tasks.get(k);
				if (task == null) {
					continue;
				}
				task.deleteReference(session, dao, iMediator);
				tasks.remove(task);
				dao.delete(session, task);
			}
			studyGroupsRound.setStudyGroup(null);
			dao.delete(session, studyGroupsRound);
		}
		
		// 删除封面？
		dao.delete(session, this);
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

	public Boolean getNeedCert() {
		return needCert != null ? needCert : false;
	}

	public void setNeedCert(Boolean needCert) {
		this.needCert = needCert;
	}

	public StudyGroup clone(Session session, BaseDaoNoGenerics dao) throws CloneNotSupportedException, ParseException {
		StudyGroup studyGroup = (StudyGroup) super.clone();
		studyGroup.setId(UUID.randomUUID().toString());
		studyGroup.setStudyGroupsRoundList(new ArrayList<>());
		studyGroup.setSgWfFlowInstances(new HashSet<>());
		studyGroup.setCourseMemberList(new ArrayList<>());
		studyGroup.setHandlers(new HashSet<Employee>());
		studyGroup.setAdminSet(new HashSet<>());
		studyGroup.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		studyGroup.setMedalSet(new HashSet<TrainingMedal>());
		studyGroup.setCertSet(new HashSet<TrainingCert>());
		studyGroup.setParticipantSet(new HashSet<Employee>());
		dao.save(session, studyGroup);
		
		// 复制培训环节
		for (StudyGroupsRound studyGroupsRound : getStudyGroupsRoundList()) {
			StudyGroupsRound c_studyGroupsRound = studyGroupsRound.clone(session, dao);
			dao.save(session, c_studyGroupsRound);
			
			for (StudyGRTask task : studyGroupsRound.getStudyGRTasksInOrder()) {
				if (task == null) {
					continue;
				}
				StudyGRTask c_task = task.clone(session, dao);
				c_task.setStudyGroupsRound(c_studyGroupsRound);
				c_studyGroupsRound.getStudyGRTasks().add(c_task);
				dao.save(session, c_task);
			}
			c_studyGroupsRound.setStudyGroup(studyGroup);
			studyGroup.getStudyGroupsRoundList().add(c_studyGroupsRound);
		}
		
		//复制证书和勋章
		if(this.getNeedCert() != null && this.getNeedCert() && this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				studyGroup.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				studyGroup.getMedalSet().add(medal);
			}
		}
		
		return studyGroup;
	}

	@Override
	public StudyGroup copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
		StudyGroup c_studyGroup = clone(session, dao);
		
		c_studyGroup.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );

		c_studyGroup.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
		c_studyGroup.setCode(GlobleCodeMsg.getInstance().getMaxStudyGroupStr(dao, session));
		c_studyGroup.setIsClose(false);
		dao.save(session, c_studyGroup);
		
		if (StringUtils.isNotBlank(c_studyGroup.getImgServerPath())) {
			// 复制封面文件，防止共用
			String newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_studyGroup.getImgServerPath()));
			if (!newPath.isEmpty()) {
				c_studyGroup.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, c_studyGroup.getImgServerPath());
			} else {
				c_studyGroup.setImgServerPath(null);
			}
		}
		
		// 复制权限管理员,学习项目里面管理员是创建人，复制的时候将上一份学习项目的创建人添加到当前学习项目的管理员里不合适
//		for (Employee employee : getAdminSet()) {
//			c_studyGroup.getAdminSet().add(employee);
//		}
		
		// 复制成员
		if (copyMember) {
			for (MemberBasic memberBasic : this.getCourseMemberListEx()) {
				if (memberBasic == null) {
					continue;
				}
				StudyGroupMember member = (StudyGroupMember) memberBasic.getCopy();
				member.setOwner(c_studyGroup);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				c_studyGroup.getCourseMemberAllList().add(member);
				dao.save(session, member);
			}
		}
		
		for (StudyGroupsRound studyGroupsRound : getStudyGroupsRoundList()) {
			// 复制环节下的任务
			for(StudyGRTask task : studyGroupsRound.getStudyGRTasksInOrder()) {
				if (task == null) {
					continue;
				}
				for(StudyGroupsRound c_round : c_studyGroup.getStudyGroupsRoundList()) {
					for(StudyGRTask c_task : c_round.getStudyGRTasksInOrder()) {
						if (c_task == null) {
							continue;
						}
						if(c_task.getCloneId() != null &&  c_task.getCloneId().equals(task.getId())) {
							if (task.getTaskType() == 0) {    // 课程任务
								Course c_copy = task.getCourse().copy(session, dao, copyMember);
								c_copy.setOwnerTrainClass(c_round);
								c_copy.setPart(true);
								c_copy.setStudyGRTask(c_task);
								c_task.setCourse(c_copy);
							}
							if (task.getTaskType() == 1) {    // 考试任务
								Examination c_copy = task.getExamination().copy(session, dao, copyMember);
								c_copy.setOwnerTrainClass(c_round);
								c_copy.setPart(true);
								c_copy.setStudyGRTask(c_task);
								c_task.setExamination(c_copy);
							}
							if (task.getTaskType() == 2) {    // 问卷任务
								Questionnaire c_copy = task.getQuestionnaire().copy(session, dao, copyMember);
								c_copy.setStudyGroupsRound(c_round);
								c_copy.setPart(true);
								c_copy.setStudyGRTask(c_task);
								dao.save(session, c_copy);
								c_task.setQuestionnaire(c_copy);
							}
							break;
						}
					}
				}	
			}
		}		
		return c_studyGroup;
	}
	
	public void Update(HttpServletRequest request, MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		StudyGroup studyGroup = this;
		
		studyGroup.setName(request.getParameter("name"));
		studyGroup.setIsOpen(request.getParameter("isOpen").toString().equals("1"));
		studyGroup.setState(TrainState.nopublish);
		studyGroup.setWfid(request.getParameter("wfid"));
		studyGroup.setIntruction(request.getParameter("intruction"));
		studyGroup.setVisible(request.getParameter("visible") != null && request.getParameter("visible").equals("1"));
		studyGroup.setType(dao.findById(request.getParameter("typeid").toString(), CommTree.class));
		studyGroup.setCreateBy(dao.findById(GlobalInfo.getUserInfo(), Employee.class));

		if (StringUtils.isNotBlank(request.getParameter("isNeedCert"))) {
			String isNeedCert = request.getParameter("isNeedCert");
			studyGroup.setNeedCert(isNeedCert.equals("0") ? false : true);
			
			if(studyGroup.getNeedCert())
			{
				if( StringUtils.isNotBlank(request.getParameter("certId"))){
					TrainingCert cert = dao.findById(request.getParameter("certId"), TrainingCert.class);
					studyGroup.setCertSet(new HashSet<TrainingCert>());
					if(cert != null && !cert.getDelete()){
						studyGroup.getCertSet().add(cert);
					}
				}
			}
		}
		 
		if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
			try {
				studyGroup.setStartTimeTamp(sdf.parse(request.getParameter("startTime")));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			studyGroup.setStartTimeTamp(null);
		}
		if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
			try {
				studyGroup.setEndTimeTamp(sdf.parse(request.getParameter("endTime")));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			studyGroup.setEndTimeTamp(null);
		}
		if (fromFile != null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath = "/" + FileDirectory_Enum.uploadTrainHeadPath + "/" + UUID.randomUUID().toString() + fileSuffix;    // 相对路径
			try {
				DistributionBaseMgr.upload(fromFile, filePath);    // 写入到文件
				// 删除源文件
				if (StringUtils.isNotBlank(studyGroup.getImgServerPath())) {
					DistributionBaseMgr.deleteFile(studyGroup.getImgServerPath());
				}
				studyGroup.setImgServerPath(filePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	// 学员是否完成
	public boolean isComplete(BaseDaoNoGenerics dao, Employee employee) {
		return isComplete(dao.getSession(),dao,employee);
	}
	
	// 学员是否完成
	public boolean isComplete(Session session,BaseDaoNoGenerics dao, Employee employee) {
		if (getStudyGroupsRoundListInOrder().size() > 0) {
			for (StudyGroupsRound round : getStudyGroupsRoundListInOrder()) {
				if (!round.isComplete(session,dao, employee)) {
					return false;
				}
			}
		} 
		return true;
	}
	
	
	public JSONObject getJSONData() {
		JSONObject cJSON=new JSONObject();
		cJSON.put("code", this.getCode());
		cJSON.put("name", this.getName());
		cJSON.put("isOpen", this.getIsOpen());
		cJSON.put("commonName",this.getCommonName());
		cJSON.put("typeid",this.getType().getId());
		cJSON.put("type",this.getType().getName());
		cJSON.put("startTime", this.getStartTimeTamp() != null ? this.getStartTimeTamp() : "");
		cJSON.put("endTime", this.getEndTimeTamp() != null ? this.getEndTimeTamp() : "");
		return cJSON;
	}

	public void publishReminder(BaseDaoNoGenericsImp dao, Session oSession) {}

	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.StudyGroup;
	}
	
	//判断问卷是否已回答
	public String hasAnswer(Employee e) {
		for(QuestionnaireMemberAnswer iter : this.getQuestionnaireMemberAnswerList()) {
			if(iter.getEmployee().getId().equals(e.getId())) {
				return iter.getId();
			}
		}
		return null;
	}
	
	@Override
	public boolean hasMember(Employee employee2) {
		if(this.getTrainPlanTask() != null) {
			return this.getTrainPlanTask().hasMember(employee2);
		}

		return super.hasMember(employee2);
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(BaseDaoNoGenerics dao,Boolean state)
	{
		if(this.getTrainPlanTask() != null)
		{
			return	this.getTrainPlanTask().getEmployeeMemberList(dao,state);
		}

		return super.getEmployeeMemberList(dao,state);
	}
	
	@Override
	public List<Employee> getEmployeeMemberList(Session session, BaseDaoNoGenerics dao, Boolean empState,	String strFilter){
		if(this.getTrainPlanTask() != null)
		{
			return	this.getTrainPlanTask().getEmployeeMemberList(session,dao,empState,strFilter);
		}

		return super.getEmployeeMemberList(session,dao,empState,strFilter);
	}
	
	@Override
	public List<MemberBasic> getCourseMemberListEx() {
		
		if(this.getTrainPlanTask() != null)
		{
			return	this.getTrainPlanTask().getCourseMemberListEx();
		}

		return super.getCourseMemberListEx();
	}
	
	@Override
	public List<Employee> getEmployeeMemberList( Session session,  BaseDaoNoGenerics dao ,Boolean onlyWork)
	{
		if(this.getTrainPlanTask() != null)
		{
			return	this.getTrainPlanTask().getEmployeeMemberList(session,dao,onlyWork);
		}

		return super.getEmployeeMemberList(session,dao,onlyWork);

	}
	
	@Override
	public Boolean getIsClose() {
		
		if(this.getTrainPlanTask() != null)
		{
			return	this.getTrainPlanTask().getIsClose();
		}

		return super.getIsClose();
	}
	
	//获取学员完成进度
	public double getCompleteProcess(BaseDaoNoGenerics dao , Employee employee) {
		
		if(this.getStudyGroupsRoundListInOrder().size() == 0) {
			return 0;
		}
		int completeNum = 0;
		int total = 0;

		for (StudyGroupsRound round : this.getStudyGroupsRoundListInOrder()) {
//			List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
//			for (StudyGRTask task : taskList) {
//				if (task == null) {
//					continue;
//				}
//				if(task.isComplete(dao, employee)) {
//					completeNum++;
//				}
// 				total++;
//			}
			 
			if(round.isComplete(dao, employee)) {
				completeNum++;
			}
			total++;
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return total != 0 ? Double.parseDouble(df.format((double)completeNum / total * 100)) : 0;
	}
	
	// 判断学习项目下任务是否在学习项目的时间范围内
	public String checkTaskWithinTime(HttpServletRequest request) {
		String error="";
		
		Long sgStartTime = this.getStartTimeTamp() != null ?  this.getStartTimeTamp().getTime() : null;
		Long sgEndTime = this.getEndTimeTamp() != null ?  this.getEndTimeTamp().getTime() : null;
		
		
		for(StudyGroupsRound round : this.getStudyGroupsRoundListInOrder() )
		{
			String sgrName=round.getName();//环节名称

			 String strError="";
			 for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				 if (iter == null) {
					 continue;
				 }
				 
				 Long targetStart = null;
				 Long targetEnd = null;
				 String taskDesc = "";
				 if(iter.getExamination()!= null)
				 {
					 targetStart = iter.getExamination().getStartTime() != null ? iter.getExamination().getStartTime().getTime() : null ;
					 targetEnd = iter.getExamination().getDeadline() != null ? iter.getExamination().getDeadline().getTime() : null ;
					 taskDesc =LangHelper.getMessage(request, "3000_79")+":"+iter.getExamination().getName();	

				 }else if(iter.getCourse() != null)	{ 

					 targetStart = iter.getCourse().getStartTime() != null ? iter.getCourse().getStartTime().getTime() : null ;
					 targetEnd = iter.getCourse().getEndTime() != null ? iter.getCourse().getEndTime().getTime() : null ;
					 taskDesc =LangHelper.getMessage(request, "4000_30")+":"+iter.getCourse().getName();	


				 }else if(iter.getQuestionnaire() != null) { 

					 targetStart = iter.getQuestionnaire().getStartTime() != null ? iter.getQuestionnaire().getStartTime().getTime() : null ;
					 targetEnd = iter.getQuestionnaire().getEndTime() != null ? iter.getQuestionnaire().getEndTime().getTime() : null ;
					 taskDesc =LangHelper.getMessage(request, "4000_00")+":"+iter.getQuestionnaire().getName();	


				 }

				 if( targetStart != null && sgStartTime != null && targetStart <  sgStartTime)
				 {
					 if (this.getClass().equals(CompProcess.class)) {
						 strError += "<p>"+ taskDesc + " " + LangHelper.getMessage("x_0729") + "</p>";
					 } else {
						 strError += "<p>"+ taskDesc + " " + LangHelper.getMessage("x_0207") + "</p>";
					 }
				 } else if (targetStart == null && sgStartTime != null) {
//					 strError += "<p>" + taskDesc + "开始时间错误：开始时间必须在学习项目的开始时间范围内</p>";
				 }

				 if(targetEnd != null && sgEndTime != null && targetEnd >  sgEndTime)
				 {
					 if (this.getClass().equals(CompProcess.class)) {
						 strError += "<p>" + taskDesc + " " + LangHelper.getMessage("x_0730") + "</p>";
					 } else {
						 strError += "<p>" + taskDesc + " " + LangHelper.getMessage("x_0208") + "</p>";
					 }
				 } else if (targetEnd == null && sgEndTime != null) {
//					 strError += "<p>" + taskDesc + " 结束时间错误：结束时间必须在学习项目的结束时间范围内</p>";
				 }
			 }
			 
			 if(!strError.isEmpty()) {
				 error +=  "<p>" + LangHelper.getMessage("z_0600") + "："+sgrName+"</p>"+strError;
			 }
		}
		
		return error;
	}

	public Set<TrainingCert> getAllValidCert() {

		return getAllValidCertExit(true);
	}
	
	/**获取所有有效的证书
	 * 
	 * @param need:判断是否需要检测学习项目设置了绑定证书
	 * @return
	 */
	public Set<TrainingCert> getAllValidCertExit(boolean need) {

		Set<TrainingCert>  validCerts = new HashSet<TrainingCert>();

		if( !need || this.getNeedCert() != null && this.getNeedCert()){//判断是否绑定了技能证书
			Set<TrainingCert>  certs = this.getCertSet();
			if(certs == null || certs.size() == 0) {
				return validCerts;
			}
			for(TrainingCert cert : certs) {
				if(cert.valid()) {
					validCerts.add(cert);
				}
			}
		}

		return validCerts;
	}
	
	public int getAllValidMedalNum() {
		int total = 0;

		for(StudyGroupsRound round : this.getStudyGroupsRoundListInOrder() )
		{
			for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				if (iter == null) {
					continue;
				}
				total++;
			}
		}

		return total;
	}

	 
	public Set<TrainBasic> getAllTrainBasic() {
		Set<TrainBasic> trainBasics =new HashSet<TrainBasic>();
		for(StudyGroupsRound round : this.getStudyGroupsRoundListInOrder() )
		{
			for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				if (iter == null) {
					continue;
				}
				trainBasics.addAll(iter.getAllTrainBasic());
			}
		}

		return trainBasics;
	}
	
    //获取完成学习项目的人数
	public Set<Employee> getCompletedMemberList(BaseDaoNoGenerics dao) {
		
 		List<Employee> allEmployeeList = this.getEmployeeMemberList(dao, true);
 		Set<Employee> empList = allEmployeeList.stream().filter(u-> this.isComplete(dao, u)).collect(Collectors.toSet());
		empList = empList != null ? empList : new HashSet<Employee>();

		return empList;
	}
	
	//学习项目是否有学员参与学习
	public boolean hasStudyRecords() {
		
		if(this.getParticipantSet() != null && this.getParticipantSet().size() == 0) {
			return false;
		}
			
		boolean allNoRequired = true ;//判断学习项目是否为选修
 		for(StudyGroupsRound round : this.getStudyGroupsRoundListInOrder() )
		{
			for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				if (iter == null) {
					continue;
				}
				if(iter.getRequired()) {
					allNoRequired =false;
				}
				
				 if(iter.hasStudyRecords()) {
					 return true;
				 }
			}
		}
 		if(allNoRequired) {//选修，且有参与者，也视为有人学习
 			return true;
 		}

		return false;	
	}

	public boolean hasStudyRecords(Employee employee) {

		Set<Employee> employeesSet =this.getParticipantSet();
		
		if(employeesSet == null ||  employeesSet.size() == 0 || !employeesSet.contains(employee) ) {
			return false;
		}
			
		boolean allNoRequired = true ;//判断学习项目是否为选修
 		for(StudyGroupsRound round : this.getStudyGroupsRoundListInOrder() )
		{
			for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				if (iter == null) {
					continue;
				}
				if(iter.getRequired()) {
					allNoRequired =false;
				}
				
				if(iter.hasStudyRecords(employee)) {
					return true;
				}
			}
		}
 		if(allNoRequired) {//选修，且有参与，也视为有人学习
 			return true;
 		}

		return false;	
	
	}

	//学习项目是否有学员完成学习
	public boolean hasMemberCompleted(BaseDaoNoGenerics dao) {

		if(this.getParticipantSet() != null && this.getParticipantSet().size() == 0) {
			return false;
		}

		for(Employee employee : this.getParticipantSet())
		{
			if(this.isComplete(dao, employee)) {
				return true;
			}

		} 
		return false;	
	}
	

	//判断关联的计划是否有学员学习记录
	public boolean refHasRecords() {
		if(this.getTrainPlanTask() != null) {
			if( this.getTrainPlanTask().getOwner() != null &&
					this.getTrainPlanTask().getOwner().hasStudyRecords()) {//判断培训计划是否有学习记录
				return true;
			}
		}else {
			return this.hasStudyRecords();
		}
		return false;
	}
	 
	
	@Override
	public JSONObject getSourceJSON(){
		
		if(this.getTrainPlanTask() != null && this.getTrainPlanTask().getOwner() != null) {
				return this.getTrainPlanTask().getOwner().getSourceJSON();
		}else {
			
			JSONObject ret = new JSONObject();
			ret.put("sourceType", "3");
			ret.put("sourceId", this.getId());
			ret.put("sourceName", this.getName());
			ret.put("sourceCode", this.getCode());
			return ret;
			 
		}
		 
	}
	
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
		return isComplete(session, dao, emp);
	}
	
	@Override
	public List<Question> getQuestionList() {
		return new ArrayList<Question>();
	}
	
}
