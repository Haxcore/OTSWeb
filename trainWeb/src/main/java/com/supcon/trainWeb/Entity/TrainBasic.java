package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @author liyiwei
 *
 */
@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class TrainBasic  implements Cloneable ,TrainBasicInterface{
	
	public List<Department> getOutDepartment(BaseDaoNoGenerics dao) {
		
		List<Department> outDepartments=new ArrayList<>();
		Set<String> depSet = new HashSet<String>();
		
		
		for (Employee employee : this.getEmployeeMemberList(dao,true )) {


			if(depSet.contains(employee.getDepartment().getId()))
			{
				continue;
			}
			
			depSet.add(employee.getDepartment().getId());
			outDepartments.add(employee.getDepartment());
			
			
		}
		return outDepartments;
	}


	private String commonName;
	
	private String code;
		
	//记录原始的来源id
	private String sourceId;
	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="course_ID")
	@OrderColumn(name="courseIndex")
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL) 
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE) 
	private List<MemberBasic> courseMemberList;
	
	
	@OneToMany( fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	@JoinColumn(name="Questionnaires")
	@OrderColumn(name="QuestionnairesIndex")  
	private Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerList;
	
	// 技能证书
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="trainBasic_certSet",joinColumns={@JoinColumn(name="trainBasic_id")},inverseJoinColumns ={@JoinColumn(name="cert_id")})
	private Set<TrainingCert> certSet;
	
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="trainBasic_medalSet",joinColumns={@JoinColumn(name="trainBasic_id")},inverseJoinColumns ={@JoinColumn(name="medal_id")})
	private Set<TrainingMedal> medalSet;

	// 是否为简易考试，零点调度删除冗余数据使用
	@Column
	private Boolean isEasyTrainBasic;
	
	public Set<QuestionnaireMemberAnswer> getQuestionnaireMemberAnswerList() {
		if(questionnaireMemberAnswerList == null) {
			questionnaireMemberAnswerList=new HashSet<QuestionnaireMemberAnswer>();
		}
		return questionnaireMemberAnswerList;
	}

	public void setQuestionnaireMemberAnswerList(Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerList) {
		this.questionnaireMemberAnswerList = questionnaireMemberAnswerList;
	}	

	public Set<TrainingCert> getCertSet() {
		if (certSet == null) {
			certSet= new HashSet<TrainingCert>();
		}
		return certSet;
	}
	

	public TrainingCert  getFirstCertSet() {
		return certSet != null && certSet.size() > 0 ? certSet.stream().collect(Collectors.toList()).get(0) : null;
	}

	public void setCertSet(Set<TrainingCert> certSet) {
		this.certSet = certSet;
	}

	public Set<TrainingMedal> getMedalSet() {
		return medalSet;
	}

	public void setMedalSet(Set<TrainingMedal> medalSet) {
		this.medalSet = medalSet;
	}

	public Boolean getEasyTrainBasic() {
		return isEasyTrainBasic;
	}

	public void setEasyTrainBasic(Boolean easyTrainBasic) {
		isEasyTrainBasic = easyTrainBasic;
	}

	public List<MemberBasic> getCourseMemberAllList() {
		return courseMemberList;
	}
	
	public List<MemberBasic> getCourseMemberListEx() {
		return courseMemberList != null ? courseMemberList.stream().filter(MemberBasic::isValidMember).collect(Collectors.toList()) : new ArrayList<MemberBasic>();
	}
	public List<MemberBasic> getCourseMemberList(BaseDaoNoGenerics dao) {

		List<MemberBasic> memberList=  dao.findByHQL("select elements(T.courseMemberList) from TrainBasic as T where T.id=\'"+this.getId()+"\' ", MemberBasic.class);

		return memberList != null ? memberList.stream().
				filter(MemberBasic::isValidMember).
				collect(Collectors.toList()) : new ArrayList<MemberBasic>();
	}
	
	public  Timestamp getMemberInTime(Employee temp)
	{
		for(MemberBasic iter: this.getCourseMemberListEx())
		{
			if(iter == null)
			{
				continue;
			}
			if(iter.getEmployee() != null)
			{
				if(iter.getEmployee().getId().equals(temp.getId()))
				{
					return iter.getCreatetime();
				}
			}
			if(iter.getDepartment() != null)
			{
				if(iter.getDepartment().getId().equals(temp.getDepartment().getId()))
				{
					return iter.getCreatetime();
				}
			}
			if(iter.getQuarters() != null && temp.getQuarters() != null)
			{
				if(iter.getQuarters().getId().equals(temp.getQuarters().getId()))
				{
					return iter.getCreatetime();
				}
			}
		}
		return null;
	}
	
	
	public boolean hasMember(Employee employee2) {
		// TODO Auto-generated method stub
		for (MemberBasic courseMember : courseMemberList) {
			
			if(courseMember != null && courseMember.hasMember(employee2)) {
				return true;
			}
			 
		}
		return false;
	}
	
	
	public void setCourseMemberList(List<MemberBasic> courseMemberList) {
		this.courseMemberList = courseMemberList;
	}
	 
	public int getEmployeeMemberSize(BaseDaoNoGenerics dao){
		
		String employeeidCmd = "";
		String quartersidCmd = "";
		String depidCmd = "";
		String visitoridCmd = "";
		String companyidCmd = "";

		List<MemberBasic> memelist = getCourseMemberList(dao);
		// 数据库 SQL单行长度限制为65535，in value限制为1500
		for (MemberBasic iter : memelist) {
			if (iter.getEmployee() != null && !iter.getEmployee().getDeleted()) {
				if (employeeidCmd.isEmpty()) {
					employeeidCmd = "\'" + iter.getEmployee().getCode() + "\'";
				} else {
					employeeidCmd += ",\'" + iter.getEmployee().getCode() + "\'";
				}

			}
			if (iter.getDepartment() != null && !iter.getDepartment().getDeleted()) {
				if (depidCmd.isEmpty()) {
					depidCmd = "\'" + iter.getDepartment().getId() + "\'";
				} else {
					depidCmd += ",\'" + iter.getDepartment().getId() + "\'";
				}

			}
			if (iter.getQuarters() != null && !iter.getQuarters().getIsDel()) {
				if (quartersidCmd.isEmpty()) {
					quartersidCmd = "\'" + iter.getQuarters().getId() + "\'";
				} else {
					quartersidCmd += ",\'" + iter.getQuarters().getId() + "\'";
				}

			}

			if (iter.getVisitor() != null && !iter.getVisitor().getDeleted()) {
				if (visitoridCmd.isEmpty()) {
					visitoridCmd = "\'" + iter.getVisitor().getId() + "\'";
				} else {
					visitoridCmd += ",\'" + iter.getVisitor().getId() + "\'";
				}

			}
			if (iter.getCompany() != null && !iter.getCompany().getDeleted()) {
				if (companyidCmd.isEmpty()) {
					companyidCmd = "\'" + iter.getCompany().getId() + "\'";
				} else {
					companyidCmd += ",\'" + iter.getCompany().getId() + "\'";
				}

			}
		}

		String strCmd = "";

		if (!employeeidCmd.isEmpty()) {

			List<String> list = Arrays.asList(employeeidCmd.split(","));

			List<List<String>> lids = CommonHelper.sliceList(list);

			for (List<String> lt : lids) {

				String strOper = "";
				if (strCmd.isEmpty()) {
					strOper = "  ";
				} else {
					strOper = " or ";
				}
				strCmd += strOper + ("   e.code in (" + StringUtils.join(lt, ",") + ")");
			}
		}
		if (!depidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + depidCmd + ")");
		}
		if (!quartersidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}

			strCmd += strOper + ("   e.quarters.id in (" + quartersidCmd + ")");
		}

		if (!visitoridCmd.isEmpty()) {

			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("  e.id in (" + visitoridCmd + ")");

		}
		if (!companyidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + companyidCmd + ")");
		}

		if (strCmd.isEmpty()) {
			return 0;
		} else {
			strCmd = " and (" + strCmd + ")";
		}

		return Integer.valueOf(dao.findCountByHQL(
				"select count(*) from Employee as e  where  e.department is not null  and e.nState=0 " + strCmd, null)
				.toString());
		
	}
	
	public String getEmployeeMemberHQLStr(){

		String employeeidCmd = "";
		String quartersidCmd = "";
		String depidCmd = "";
		String visitoridCmd = "";
		String companyidCmd = "";

		for (MemberBasic iter : this.getCourseMemberListEx()) {
			if (iter == null) {
				continue;

			}
			if (iter.getEmployee() != null && !iter.getEmployee().getDeleted()) {
				if (employeeidCmd.isEmpty()) {
					employeeidCmd = "\'" + iter.getEmployee().getCode() + "\'";
				} else {
					employeeidCmd += ",\'" + iter.getEmployee().getCode() + "\'";
				}

			}
			if (iter.getDepartment() != null && !iter.getDepartment().getDeleted()) {
				if (depidCmd.isEmpty()) {
					depidCmd = "\'" + iter.getDepartment().getId() + "\'";
				} else {
					depidCmd += ",\'" + iter.getDepartment().getId() + "\'";
				}

			}
			if (iter.getQuarters() != null && !iter.getQuarters().getIsDel()) {
				if (quartersidCmd.isEmpty()) {
					quartersidCmd = "\'" + iter.getQuarters().getId() + "\'";
				} else {
					quartersidCmd += ",\'" + iter.getQuarters().getId() + "\'";
				}

			}

			if (iter.getVisitor() != null && !iter.getVisitor().getDeleted()) {
				if (visitoridCmd.isEmpty()) {
					visitoridCmd = "\'" + iter.getVisitor().getId() + "\'";
				} else {
					visitoridCmd += ",\'" + iter.getVisitor().getId() + "\'";
				}

			}
			if (iter.getCompany() != null && !iter.getCompany().getDeleted()) {
				if (companyidCmd.isEmpty()) {
					companyidCmd = "\'" + iter.getCompany().getId() + "\'";
				} else {
					companyidCmd += ",\'" + iter.getCompany().getId() + "\'";
				}

			}

		}

		String strCmd = "";

		if (!employeeidCmd.isEmpty()) {
			List<String> list = Arrays.asList(employeeidCmd.split(","));

			List<List<String>> lids = CommonHelper.sliceList(list);

			for (List<String> lt : lids) {

				String strOper = "";
				if (strCmd.isEmpty()) {
					strOper = "  ";
				} else {
					strOper = " or ";
				}
				strCmd += strOper + ("   e.code in (" + StringUtils.join(lt, ",") + ")");
			}
		}
		if (!depidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + depidCmd + ")");
		}
		if (!quartersidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}

			strCmd += strOper + ("  e.quarters.id in (" + quartersidCmd + ")");
		}

		if (!visitoridCmd.isEmpty()) {

			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("  e.id in (" + visitoridCmd + ")");

		}
		if (!companyidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   e.department.id in (" + companyidCmd + ")");
		}
		if (!strCmd.isEmpty()) {
			strCmd = " and (" + strCmd + ")";
		}
		return strCmd;
	}
	
	public List<Employee> getEmployeeMemberList(   BaseDaoNoGenerics dao ,Boolean onlyWork )
	{

		String strCmd=getEmployeeMemberHQLStr();

		if(strCmd.isEmpty())
		{
			return new ArrayList<Employee>();
		}

		String empState="";
		if(onlyWork != null){
			if(onlyWork){
				empState=" and e.nState=0 ";
			}else{
				empState=" and e.nState=1 ";
			}
		}
		return	dao.findByHQL("from Employee as e  where e.department is not null "+empState+" " + strCmd, Employee.class);
	}

	
	/**
	 * @param session
	 * @param dao
	 * @param onlyWork ,过滤人员的状态，null查询所有状态，true在职，false离职
	 * @return
	 */
	public List<Employee> getEmployeeMemberList( Session session,  BaseDaoNoGenerics dao ,Boolean onlyWork)
	{
		String strCmd=getEmployeeMemberHQLStr();

		if(strCmd.isEmpty())
		{
			return new ArrayList<Employee>();
		}
		
		String empState="";
		if(onlyWork != null){
			if(onlyWork){
				empState=" and e.nState=0 ";
			}else{
				empState=" and e.nState=1 ";
			}
		}
		return	dao.findByHQL(session,"from Employee as e  where e.department is not null "+empState+" " + strCmd, Employee.class);	 

	}
	
	public List<Employee> getEmployeeMemberListex( )
	{

		Set<String> tempSet = new HashSet<String>();

		List<Employee> oResult = new ArrayList<Employee>();

		List<Employee> oList = new ArrayList<Employee>();
		for(MemberBasic iter : this.getCourseMemberListEx())
		{
			if(iter == null)
			{
				continue;
			}
			if(iter.getEmployee() != null && !iter.getEmployee().getDeleted())
			{
				oResult.add(iter.getEmployee());
			}
			if(iter.getDepartment() != null && !iter.getDepartment().getDeleted())
			{
				for(Employee Eiter : iter.getDepartment().getEmployeeList(true))
				{
					oResult.add(Eiter);
				}
			}
			if(iter.getQuarters() != null && !iter.getQuarters().getIsDel())
			{
				for(Employee Eiter : iter.getQuarters().getEmployeeMapEx())
				{
					if(Eiter.getnState().equals(EmployeeState.WORK)){
						oResult.add(Eiter);
					}
				}
			}
		}

		for(Employee iter : oResult)
		{
			if(tempSet.contains(iter.getId()))
			{
				continue;
			}
			tempSet.add(iter.getId());

			oList.add(iter);
		}

		return oList;
	}
	
	public TrainBasic()
	{
		setId(UUID.randomUUID().toString());
		setCourseMemberList(new ArrayList<MemberBasic>());
		setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		setHandlers(new HashSet<Employee>());
		setCertSet(new HashSet<TrainingCert>());
		setMedalSet(new HashSet<TrainingMedal>());
	}

	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	 
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	 
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}
	@Version
	private int version;
	
	
	@Column(name="isCloseex")
	private Boolean isClose; //是否结案 
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		TrainBasic other = (TrainBasic) obj;
		 return	 (id.equals(other.getId())); 
	}
	public Boolean getIsClose() {
		
		
		if(isClose == null)
		{
			return false;
		}
		return isClose;
	}
	public void setIsClose(Boolean isClose) {
		this.isClose = isClose;
	}
	public boolean updateTrainHistory(TrainHistoryReportItem tt, Employee emp) {
		
		return false;
	}

	public void forceDelete(Session oSession,BaseDaoNoGenericsImp dao,IMediator iMediator) {
		
		//逻辑删除历史成绩报表项
		List<TrainHistoryReportItem> historyItem=dao.findByHQL(oSession,"from TrainHistoryReportItem where trainBasic.id=?0",TrainHistoryReportItem.class,this.getId());
		
		for (TrainHistoryReportItem trainHistoryReportItem : historyItem) {
			
			dao.delete(oSession, trainHistoryReportItem);
		}
	}
	@ManyToOne
	@JoinColumn(name="inductSystemId")
	private InductionSystemTraining inductionSystemTrain;
	
	@ManyToOne
	@JoinColumn(name="studyGRTaskId")
	private StudyGRTask studyGRTask;
	
	public InductionSystemTraining getInductionSystemTrain() {
		return inductionSystemTrain;
	}

	public void setInductionSystemTrain(InductionSystemTraining inductionSystemTrain) {
		this.inductionSystemTrain = inductionSystemTrain;
	}
	
	public StudyGRTask getStudyGRTask() {
		return studyGRTask;
	}

	public void setStudyGRTask(StudyGRTask studyGRTask) {
		this.studyGRTask = studyGRTask;
	}

	@Deprecated
	public void Update(HttpServletRequest request, MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		
		
	}
	public void update(Session session,BaseDaoNoGenericsImp dao,JSONObject obj) {
		
			
	}
	public String getName() {
		
		
		return null;
	}
	public CommTree getType() {
		
		return null;
	}
	public void setPubState(boolean _publiState) {
		
		
	}
	public boolean getPubState() {
		
		return false;
	}
	
	//获取学员的时长
	public Long getUseTime(Session session,BaseDaoNoGenerics dao,Employee emp){
		//当前改为同课程可以有多条记录
		TrainHistoryReportItem tt =new TrainHistoryReportItem();
		
		List<TrainHistoryReportItem> obj = dao.findByHQL(session, "from TrainHistoryReportItem where trainBasic.id=\'"+this.getId()+"\' and employee.id=\'"+emp.getId()+"\'",TrainHistoryReportItem.class);
		
		if (obj != null && obj.size()>0) {
			
			for (TrainHistoryReportItem ti : obj) {
				if(ti.getTrainBasic().getId().equals(this.getId())) {
					tt = ti;
					break;
				}
			}
			return tt.getUseTime();
		}
		return null;
	}

	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private Date startTimeTamp;
	@Column
	@Temporal(TemporalType.TIMESTAMP)
	private Date endTimeTamp;

	public Date getStartTimeTamp() {
		return startTimeTamp;
	}
	public void setStartTimeTamp(Date startTimeTamp) {
		this.startTimeTamp = startTimeTamp;
	}
	public Date getEndTimeTamp() {
		return endTimeTamp;
	}
	public void setEndTimeTamp(Date endTimeTamp) {
		this.endTimeTamp = endTimeTamp;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	
	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public String getCommonName() {
		return commonName;
	}
	public void setCommonName(String commonName) {
		this.commonName = commonName;
	}
	public double getMemberAssessScore(Employee emp) {
		
		return 0;
	}
	public double getMemberAssessScore(String answerId) {

		return 0;
	}
	
	/**
	 * 培训方式
	 */
	@Column
	public Integer trainType=0;

	public Integer getTrainType() {
		return trainType==null?0:trainType;
	}
	public void setTrainType(Integer trainType) {
		this.trainType = trainType;
	}
	public Set<TrainRecordSync> updateChilds(TrainHistoryReportItem trainHistoryReportItem, Employee employee) {
		
		return new HashSet<TrainRecordSync>();
	}
	
	/**
	 * 启用处理人
	 */
	private Boolean enableHandler;
	
    public Boolean getEnableHandler() {
		return enableHandler;
	}
	public void setEnableHandler(Boolean enableHandler) {
		this.enableHandler = enableHandler;
	}

	/**
     * 指定处理人--试卷批阅者
     */
    @ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="trainBasic_handlers",joinColumns={@JoinColumn(name="trainBasic_id")},inverseJoinColumns ={@JoinColumn(name="handler_id")})
	private Set<Employee> handlers;
    

	public Set<Employee> getHandlers() {
		return handlers;
	}
	public void setHandlers(Set<Employee> handlers) {
		this.handlers = handlers;
	}
	
    
	public JSONArray getHandlersArray() {
		JSONArray deals=new JSONArray();
		Set<Employee> eset=this.getHandlers();
		
		for (Employee employee : eset) {
			JSONObject deal=new JSONObject();
			deal.put("id", employee.getId());
			deal.put("name", employee.getName());
			deals.add(deal);
		}
		return deals;
	}
	public void preCopyOper(TrainBasic train) {
		//复制批阅人
		Set<Employee> empsCopy=new HashSet<Employee>();
		
		Set<Employee> emps=this.getHandlers();
		
		if(emps.size()>0) {
			for (Employee employee : emps) {
				empsCopy.add(employee);
			}
		}
		train.setHandlers(empsCopy);
	}
    
	//获取实体类型
	public TrainBasicType_Enum getTrainBasicType() {
		return null;
	}
	
	//获取所有需要提示换岗待办的人员
	public Set<Employee> getAllValidEmployeeSet(){

		//获取所有人员
		Set<Employee> validEmployeeSet=new HashSet<Employee>();
		for(MemberBasic member : this.getCourseMemberListEx()) {//遍历所有成员

			for(Employee emp: member.getEmployeeList()) {//遍历所有成员下的学员是否需要提示换岗待办
				if(member.withinDate(emp)) {
					validEmployeeSet.add(emp);
				}
			}
		}

		return validEmployeeSet;		
	}
	public List<Employee> getEmployeeMemberList(Session session, BaseDaoNoGenerics dao, Boolean onlyWork,	String strFilter) {
		String strCmd=getEmployeeMemberHQLStr();

		if(strCmd.isEmpty())
		{
			return new ArrayList<Employee>();
		}
		
		String empState="";
		if(onlyWork != null){
			if(onlyWork){
				empState=" and e.nState=0 ";
			}else{
				empState=" and e.nState=1 ";
			}
		}
		
		String nStrFilter = StringUtils.isNotBlank(strFilter) ? " and ("+strFilter+") " : "";
		
		return	dao.findByHQL(session,"from Employee as e  where e.department is not null "+empState+" "+nStrFilter+" " + strCmd, Employee.class);	 
	}

	public boolean refStudyGroupHasRecords() {
		if(this.getStudyGRTask() != null && this.getStudyGRTask().getStudyGroupsRound() != null) {
			if(this.getStudyGRTask().getStudyGroupsRound().getStudyGroup().refHasRecords()) {
				return true;
			}
		}
		return false;
	}
	
	/*获取来源的JSON格式
	 * {
	 * sourceType:来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训,5:班级,6:竞赛
	 * sourceId:来源id,来源对象,可能是课程，考试，问卷，学习项目，技能培训，班级的id
	 * sourceName:来源对象名称
	 * sourceCode:来源对象编码
	 * }
	 */
	public JSONObject getSourceJSON(){
		return null;
	}

	public TrainBasic copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
		return null;
	}
	
	public Boolean hasCompleted(Session session, BaseDaoNoGenerics dao, Employee emp){
		return false;
	}
	
	
	public List<Question> getQuestionList() {
		return new ArrayList<Question>();
	}
	
	public boolean checkPaperState(ExaminationPaper ePaper) {
		
		if(ePaper!=null&&!ePaper.getTaskEnum().equals(Task_Enum.FIXED)) {
			
			List<ExaminationPaperSettingNode> nodes=ePaper.getExaminationPaperSettingNodes();
			
			if (ePaper.getTaskEnum() == Task_Enum.RANDOM) {
				Difficult paperDifficult = ePaper.getDifficult();// 随机试卷难度
				for (ExaminationPaperSettingNode node : nodes) {
					
					boolean check=node.getNumber()>this.getQuestionList().stream().filter(x->x.getQuestionType().equals(node.getQuestionType()) && ( Difficult.UNLIMIT == paperDifficult || x.getDifficult() == paperDifficult ) 
							).count();
					if(check) {
						return false;
					}
				}
			}else {
				
				for (ExaminationPaperSettingNode node : nodes) {
					
					boolean check=node.getNumber()>this.getQuestionList().stream().filter(x->x.getQuestionType().equals(node.getQuestionType())).count();
					if(check) {
						return false;
					}
				}
			}
			
			
		}
		return true;
	}

	public void getJSONRowStr(JSONObject oRow) {
		
	}
	
}
