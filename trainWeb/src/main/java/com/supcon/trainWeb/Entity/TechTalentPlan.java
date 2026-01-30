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
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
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
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


/*
 * 
 * 人才培训计划项目
 * 
 * */

@Entity
@Table
public class TechTalentPlan extends TrainBasic {
	
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

	public TechTalentPlan()
	{
		setState(TrainState.nopublish);
 		setAdminSet(new HashSet<Employee>());
 		setTaskList(new ArrayList<TrainPlanTask>());
	}
	
	/*
	 * 所属人才库
	 * */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "typeid")
	private CommTree type;
	
	/*
	 *计划任务
	 * */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "techTalentPlanId")
	private List<TrainPlanTask> taskList;
	
	/*
	 * 创建人
	 * */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "uploaderID")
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
	
	/*
	 * 发布状态
	 * */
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
	 * 封面图片路径
	 * */
	@Column
	private	String imgServerPath;
	
	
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
	@JoinTable(name="techTalentPlan_Employee",joinColumns={@JoinColumn(name="TechTalentPlan_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;
	
	
	// 证书获取方式 0：自动获取，1：管理员审核
	@Column
	private String acquireCertType;
	
	
	/*
	 * 是否删除
	 * */
	@Column
	private	Boolean isDeleted;
		
	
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

	public List<TrainPlanTask> getTaskList() {
		return taskList;
	}

	public void setTaskList(List<TrainPlanTask> taskList) {
		this.taskList = taskList;
	}

	public String getAcquireCertType() {
		return acquireCertType;
	}

	public void setAcquireCertType(String acquireCertType) {
		this.acquireCertType = acquireCertType;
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

	public Boolean getIsOpen() {
		return isOpen == null ? false : isOpen;
	}

	public void setIsOpen(Boolean isOpen) {
		this.isOpen = isOpen;
	}

	public boolean isPublish() {
		return  this.getState() == TrainState.publish;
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

	public String getImgServerPath() {
		return imgServerPath;
	}

	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}
	
	public Boolean getIsDeleted() {
		return isDeleted;
	}

	public void setIsDeleted(Boolean isDeleted) {
		this.isDeleted = isDeleted;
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
	
	//获取学员学习进度
	public double getProcess(Employee employee) {
		if(this.getTaskList().size() == 0) {
			return 0;
		}
		double process = 0;
		int total = 0;

		for (TrainPlanTask task : this.getTaskList()) {
			process += task.getProcess(employee);
			total++;
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return  total != 0 && process != 0 ?  Double.parseDouble(df.format( process / total)) : 0;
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
	
	/**查询是否该成员对象是否已经参人才计划学习
	 * @param member
	 * @return
	 */
	public boolean hasAnswers(TechTalentPlanMember member, BaseDaoNoGenericsImp dao) {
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
	
	// 指定学员是否有学习记录
	public boolean hasRecord(Employee employee, BaseDaoNoGenericsImp dao) {
		for(TrainPlanTask task : this.getTaskList()){
			boolean has = task.getStudyGroup().hasRecord(employee, dao);
			 if (has) {
				 return true;
			 }
		}
		return false;
	}
	
	//删除时调用
	@Override
	public void forceDelete(Session session,BaseDaoNoGenericsImp dao, IMediator iMediator) {
		super.forceDelete(session, dao,iMediator);
		List<TrainPlanTask> tasks=this.getTaskList();
		for(int j = tasks.size() - 1 ; j>=0 ; j--){
			TrainPlanTask task = tasks.get(j);
			task.forceDelete(session,dao,iMediator);
			tasks.remove(task);
		}
		this.setType(null);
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


	public TechTalentPlan clone(Session session, BaseDaoNoGenerics dao) throws CloneNotSupportedException, ParseException {
		TechTalentPlan talentPlan = (TechTalentPlan) super.clone();
		talentPlan.setId(UUID.randomUUID().toString());
 		talentPlan.setCourseMemberList(new ArrayList<>());
		talentPlan.setHandlers(new HashSet<Employee>());
		talentPlan.setAdminSet(new HashSet<>());
		talentPlan.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		talentPlan.setMedalSet(new HashSet<TrainingMedal>());
		talentPlan.setCertSet(new HashSet<TrainingCert>());
		talentPlan.setTaskList(new ArrayList<TrainPlanTask>());
		talentPlan.setType(null);
		dao.save(session, talentPlan);
		
		//复制证书和勋章
		if(this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				talentPlan.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				talentPlan.getMedalSet().add(medal);
			}
		}
		
		return talentPlan;
	}

	@Override
	public TechTalentPlan copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
		TechTalentPlan c_TechTalentPlan = clone(session, dao);
		c_TechTalentPlan.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );

		c_TechTalentPlan.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
		c_TechTalentPlan.setCode(GlobleCodeMsg.getInstance().getMaxTalentPlanStr(dao, session));
		c_TechTalentPlan.setIsClose(false);
		c_TechTalentPlan.setType(this.getType());
		dao.save(session, c_TechTalentPlan);
		
		if (StringUtils.isNotBlank(c_TechTalentPlan.getImgServerPath())) {
			// 复制封面文件，防止共用
			String newPath = CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_TechTalentPlan.getImgServerPath()));
			if (!newPath.isEmpty()) {
				c_TechTalentPlan.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
				File file = new File(newPath);
				DistributionBaseMgr.upload(file, c_TechTalentPlan.getImgServerPath());
			} else {
				c_TechTalentPlan.setImgServerPath(null);
			}
		}
		
		// 复制权限管理员
//		for (Employee employee : getAdminSet()) {
//			c_TechTalentPlan.getAdminSet().add(employee);
//		}
		
		// 复制成员
		if (copyMember) {
			for (MemberBasic memberBasic : this.getCourseMemberListEx()) {
				if (memberBasic == null) {
					continue;
				}
				TechTalentPlanMember member = (TechTalentPlanMember) memberBasic.getCopy();
				member.setOwner(c_TechTalentPlan);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				c_TechTalentPlan.getCourseMemberAllList().add(member);
				dao.save(session, member);
			}
		}
		
		for (TrainPlanTask task : this.getTaskList()) {
			TrainPlanTask c_task=task.copy(session, dao); 
			c_task.setOwner(c_TechTalentPlan);
			dao.save(session, c_task);
			c_TechTalentPlan.getTaskList().add(c_task);
		}
		return c_TechTalentPlan;
	}
	
	public void Update(HttpServletRequest request, MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		TechTalentPlan talentPlan = this;
		
		talentPlan.setName(request.getParameter("name"));
		talentPlan.setIsOpen(request.getParameter("isOpen").toString().equals("1"));
		talentPlan.setState(TrainState.nopublish);
		talentPlan.setWfid(request.getParameter("wfid"));
		talentPlan.setIntruction(request.getParameter("intruction"));
		talentPlan.setType(dao.findById(request.getParameter("typeid").toString(), CommTree.class));
		talentPlan.setCreateBy(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		
		if(StringUtils.isNotBlank(request.getParameter("typeid"))){    // 人才库
			CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
			talentPlan.setType(commTree);
		}
		
		
		if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
			try {
				talentPlan.setStartTimeTamp(sdf.parse(request.getParameter("startTime")));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			talentPlan.setStartTimeTamp(null);
		}
		if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
			try {
				talentPlan.setEndTimeTamp(sdf.parse(request.getParameter("endTime")));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			talentPlan.setEndTimeTamp(null);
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
				if (StringUtils.isNotBlank(talentPlan.getImgServerPath())) {
					DistributionBaseMgr.deleteFile(talentPlan.getImgServerPath());
				}
				talentPlan.setImgServerPath(filePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}
	
	public JSONObject getJSONData() {
		JSONObject cJSON=new JSONObject();
		cJSON.put("code", this.getCode());
		cJSON.put("name", this.getName());
		cJSON.put("isOpen", this.getIsOpen());
		cJSON.put("commonName",this.getCommonName());
		cJSON.put("typeid",this.getType().getId());
		cJSON.put("type",this.getType().getName());
		cJSON.put("certType",this.getAcquireCertType());
		cJSON.put("startTime", this.getStartTimeTamp() != null ? this.getStartTimeTamp() : "");
		cJSON.put("endTime", this.getEndTimeTamp() != null ? this.getEndTimeTamp() : "");
		return cJSON;
	}

	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.TrainTalent;
	}
	
	//获取人才规划中所有的学习项目集合
	public List<StudyGroup> getAllStudyGroupList(){
		List<StudyGroup> sgrList =new ArrayList<StudyGroup>();
		
		for (TrainPlanTask task : this.getTaskList()) {
			 if(task != null && task.getStudyGroup() != null){
				 sgrList.add(task.getStudyGroup());
			 }
		}
		return sgrList;
	}
	
	//查询当前人员所有审批过程中的人才培训规划申请表单
	public Set<String> getAllApplyingTrainPlanSet(BaseDaoNoGenericsImp dao,String eid){
		Set<String> applyingCourseSet = new HashSet<String>();
		List<ApplyAddTalentTrainTable>  tableList=dao.findByHQL("from ApplyAddTalentTrainTable as TB where TB.state=0 and TB.employee.id = \'"+eid+"\'", ApplyAddTalentTrainTable.class) ;//.findByHql("from ApplyAddCourseTable as C",ApplyAddCourseTable.class);
		if(tableList != null && tableList.size() > 0) {
			for(ApplyAddTalentTrainTable table : tableList) {
				if(table.getTechTalentPlan() != null) {
					applyingCourseSet.add(table.getTechTalentPlan().getId());
				}
			}
		}
		return applyingCourseSet;
	}
	
	//查询当前人员所有审核过程中的人才库证书申请表单
	public Set<String> getAllApplyingTalentTrainCertSet(BaseDaoNoGenericsImp dao,String eid){
		Set<String> applyingCourseSet = new HashSet<String>();
		List<ApplyTalentTrainCertTable>  tableList=dao.findByHQL("from ApplyTalentTrainCertTable as TB where TB.state=0 and TB.employee.id = \'"+eid+"\'", ApplyTalentTrainCertTable.class) ;//.findByHql("from ApplyAddCourseTable as C",ApplyAddCourseTable.class);
		if(tableList != null && tableList.size() > 0) {
			for(ApplyTalentTrainCertTable table : tableList) {
				if(table.getTechTalentPlan() != null) {
					applyingCourseSet.add(table.getTechTalentPlan().getId());
				}
			}
		}
		return applyingCourseSet;
	}


	public boolean isAcquireCert(Employee employee, Session session){
		if (this.getType() == null) {
			return false;
		}
		return employee.hasAcquireTargetCert(session, this.getType());
	}
	
	public Set<Employee> getParticipateMemberList() {
		Set<Employee> employees = new HashSet<Employee>() ;
		List<StudyGroup> sgList=this.getAllStudyGroupList();
		for(StudyGroup  sg : sgList){
			if(sg.getParticipantSet() != null){
				for( Employee emp : sg.getParticipantSet()){
					employees.add(emp);
				}
			}
		}
		return employees;
	}

	public int getParticipateMemberNum() {
		return getParticipateMemberList().size();
	}

	//获取学员学习进度
	public double getCompleteProcess(BaseDaoNoGenerics dao, Employee employee) {
		if(this.getTaskList().size() == 0) {
			return 0;
		}
		int process = 0;
		int total = 0;

		for (TrainPlanTask task : this.getTaskList()) {
			if(task.isComplete(dao.getSession(), dao, employee)) {
				process++;
			}
			total++;
		}

		DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
		return total != 0 ? Double.parseDouble(df.format((double)process / total* 100 )) : 0;
	}

	
	public String checkTaskWithinTime(HttpServletRequest request) {

		String error="";

		Long sgStartTime = this.getStartTimeTamp() != null ?  this.getStartTimeTamp().getTime() : null;
		Long sgEndTime = this.getEndTimeTamp() != null ?  this.getEndTimeTamp().getTime() : null;

		List<TrainPlanTask> taskList = this.getTaskList();

		if(taskList.size() == 0) {
			return "";
		}

		// 学习项目的时间范围一定要在培训计划的时间范围区间内
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			Long targetStart = studyGroup.getStartTimeTamp() != null ?  studyGroup.getStartTimeTamp().getTime() : null;
			Long targetEnd = studyGroup.getEndTimeTamp() != null ?  studyGroup.getEndTimeTamp().getTime() : null;

			String strError="";
			String taskDesc = LangHelper.getMessage(request, "z_0572")+"："+studyGroup.getName();

			if( targetStart != null && sgStartTime != null && targetStart <  sgStartTime)
			{

				strError += "<p> " + LangHelper.getMessage("x_0209") + "</p>";
			} else if (targetStart == null && sgStartTime != null) {
//				strError += "<p> 开始时间错误：开始时间必须在人才规划的开始时间范围内</p>";
			}

			if(targetEnd != null && sgEndTime != null && targetEnd >  sgEndTime)
			{
				strError += "<p> " + LangHelper.getMessage("x_0210") + "</p>";
			} else if (targetEnd == null && sgEndTime != null) {
//				strError += "<p> 结束时间错误：结束时间必须在人才规划的结束时间范围内</p>";
			}

			if(!strError.isEmpty()) {
				error +=  "<p> "+taskDesc+" " + LangHelper.getMessage("x_0211") + "：</p>"+strError;
			}
			
			String sgrError=studyGroup.checkTaskWithinTime(request);
			if(!sgrError.isEmpty()) {
				error +=  "<p> "+taskDesc+" " + LangHelper.getMessage("x_0212") + "：</p>"+sgrError;
			}

		}

		return error;
	}

	public boolean isComplete(BaseDaoNoGenerics dao,Employee employee) {
		return isComplete(dao.getSession(),dao,employee);
	}
	public boolean isComplete(Session session,BaseDaoNoGenerics dao,Employee employee) {
		boolean has =true;
		if(taskList == null || taskList.size() == 0) {
			return true;
		}
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			if(!studyGroup.isComplete(session,dao, employee)) {
				return false;
			}
		}
		return has;
	}
	
	//获取所有的有效证书
	public Set<TrainingCert> getAllValidCert() {
		return getAllValidCertExit(true);
	}	
	
	//获取所有的有效证书
	public Set<TrainingCert> getAllValidCertExit(boolean need) {

		Set<TrainingCert> trainingCerts =new HashSet<TrainingCert>();

		if(taskList == null || taskList.size() == 0) {
			return trainingCerts;
		}

		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			trainingCerts.addAll(studyGroup.getAllValidCertExit(need));
		}
		return trainingCerts;
	}	
	
	
	//获取勋章数量
	public Integer getAllValidMedalNumer() {

		int total = 0;
		if(taskList == null || taskList.size() == 0) {
			return 0;
		}
		
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			int t = studyGroup.getAllValidMedalNum();
			total += t;
		}
		
		return total;
	}

	//获取所有的培训内容
	public Set<TrainBasic> getAllTrainBasic() {
		Set<TrainBasic> trainBasics =new HashSet<TrainBasic>();
		
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			trainBasics.addAll(studyGroup.getAllTrainBasic());
		}
		
		return trainBasics;
	}
	
	//获取完成人才规划的人数
	public Set<Employee> getCompletedMemberList(BaseDaoNoGenerics dao) {
	
		List<Employee> allEmployeeList = this.getEmployeeMemberList(dao, true);
		Set<Employee> empList = allEmployeeList.stream().filter(u-> this.isComplete(dao, u)).collect(Collectors.toSet());
		empList = empList != null ? empList : new HashSet<Employee>();
		
		return empList;
	}

	//判断是否有学员参与学习
	public boolean hasStudyRecords() {
		
		int num = this.getParticipateMemberNum();
		if(num  == 0) {//参与人数为0
			return false;
		}		
		
		//判断是否有学习记录
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			if(studyGroup.hasStudyRecords()) {
				return true;
			}
 		}
		
 		return false;
	}
	
	//判断某个学员是否参与学习
	public boolean hasStudyRecords(Employee employee) {

		Set<Employee> employeesSet = this.getParticipateMemberList();
		if(employeesSet == null ||  employeesSet.size() == 0 || !employeesSet.contains(employee) ) {
			return false;
		}		

		//判断是否有学习记录
		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			if(studyGroup.hasStudyRecords(employee)) {
				return true;
			}
		}

		return false;
	}
	
	//学习项目是否有学员完成学习
	public boolean hasMemberCompleted(BaseDaoNoGenerics dao) {

		Set<Employee> parEmployees = this.getParticipateMemberList();

		if(parEmployees != null && parEmployees.size() == 0) {
			return false;
		}

		for(Employee employee : parEmployees)
		{
			if(this.isComplete(dao, employee)) {
				return true;
			}
		} 
		return false;	
	}

	
	//获取所有的学习项目的ID集合
	public Set<String> getAllStudyGroupIDsSet() {
		Set<String> trainingCerts =new HashSet<String>();

		for (TrainPlanTask trainPlanTask : taskList) {
			StudyGroup studyGroup = trainPlanTask.getStudyGroup();
			trainingCerts.add(studyGroup.getId());
		}

		return trainingCerts;	
	}
	
	//获取人才规划的统计信息，总人数、参数人数、完成人数等数据,添加缓存查询总学员数（人员变化）、参与人数（参与人数变化）、完成人数（完成人数变化）
	public JSONObject getTechPlanStatisData(RedisStringUtil redisStringUtil) {
		//总学员数
		String totalStuNoKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_totalStuNoKey_"+this.getId());
		String totalStuNoKeyRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_totalStuNoRefKey_"+this.getId());
		redisStringUtil.createRefKey(totalStuNoKeyRefKey,totalStuNoKey);

		JSONObject tempTotalArr =  JSONObject.parseObject( redisStringUtil.get(totalStuNoKey,  RedisUtilBase.TEN_ONEDAY,  (dao)->{	
			JSONObject ret = new JSONObject();
			List<Employee> employeeList = this.getEmployeeMemberList(dao, true);
			ret.put("size", employeeList.size());
			return ret.toJSONString();
		}));

		//参与人数
		String particleStuNoKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_particleStuNoKey_"+this.getId());
		String particleStuNoRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_particleStuNoRefKey_"+this.getId());
		redisStringUtil.createRefKey(particleStuNoRefKey,particleStuNoKey);

		JSONObject tempParticleArr =  JSONObject.parseObject( redisStringUtil.get(particleStuNoKey,  RedisUtilBase.TEN_ONEDAY,  (dao)->{			
			JSONObject ret = new JSONObject();
			int pemployeeListNum = this.getParticipateMemberNum();
			ret.put("size", pemployeeListNum);
			return ret.toJSONString();

		}));

		//完成人数
		String completedStuNoKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_completedStuNoKey_"+this.getId());
		String completedStuNoRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
				"getTechPlanStatisData_completedStuRefKey_"+this.getId());
		redisStringUtil.createRefKey(completedStuNoRefKey,completedStuNoKey);

		JSONObject tempCompleteArr =  JSONObject.parseObject( redisStringUtil.get(completedStuNoKey,  RedisUtilBase.TEN_ONEDAY,  (dao)->{
			
			JSONObject ret = new JSONObject();
			int completeNum = this.getCompletedMemberList(dao).size();
			ret.put("size", completeNum);
			return ret.toJSONString();

		}));


		JSONObject result = new JSONObject();
		result.put("totalNum", tempTotalArr.get("size")!= null ? tempTotalArr.getInteger("size"): 0 );
		result.put("particleNum",tempParticleArr.get("size")!= null ? tempParticleArr.getInteger("size"): 0);
		result.put("completeNum", tempCompleteArr.get("size")!= null ? tempCompleteArr.getInteger("size"): 0);

		return result;
	}
	
	@Override
	public JSONObject getSourceJSON(){
		JSONObject ret = new JSONObject();
		ret.put("sourceType", "4");
		ret.put("sourceId", this.getId());
		ret.put("sourceName", this.getName());
		ret.put("sourceCode", this.getCode());
		return ret;
	}
	
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
		return isComplete(session, dao, emp);
	}
	
}
