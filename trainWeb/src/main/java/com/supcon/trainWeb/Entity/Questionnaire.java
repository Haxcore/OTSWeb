package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.TrainTypePublicDesc_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainBasicType_Enum;
import org.hibernate.Session;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
 
@Table
@Entity
public class Questionnaire extends TrainBasic {
	public enum State
	{
		nopublish(0),
		publish(1);
		
		
		private final int value;

		State(int value) {
	        this.value = value;
	    }

	    public int getValue() {
	        return value;
	    }
	}

	private Boolean isAnonymous;//匿名
	public String getStateText()
	{
		 if(state == State.nopublish)
		 {
			 return ""+LangHelper.getMessage("4000_10")+"";
		 }
		 return ""+LangHelper.getMessage("4000_09")+"";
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
					this.getQuestionList().remove(iter);
					dao.delete(iter);
					break;
				}else{//不覆盖
					return 0;
				}
			}
		}
		question.setQIndex(this.getQuestionList().size());
		this.getQuestionList().add(question);
		return 0;
	}
 
	 
	
	public Questionnaire()
	{
		setIsAnonymous(false);
		fixEmployee=true;
		fixEmpAdmin=true;
		fixAdmin=true;
		setPart(false);
		setCourseMemberList(new ArrayList<>());
		setQuestionList(new ArrayList<Question>());
		state = State.nopublish;
		setId(UUID.randomUUID().toString());
//		java.util.Date   oNewDate = new java.util.Date ();
//		createTime = new Date(oNewDate.getYear(), oNewDate.getMonth(), oNewDate.getDate());	
		setCreateTimeEx(CommonHelper.getNew());  		
		setStudyGroupsRound(null);
		
	}
	@Column
	private boolean isPart ; //标记是否为问卷等项目的一部分
	
	private String name;

	@ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree type;
	
	@ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name="CourseID")
	private Course course;
	@ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name="uploaderID")
	Employee employee;

	@Column
	private	Timestamp startTime;
	@Column
	private	State state;

	@Column
	private	String remark;
	
	@Column
	private	Timestamp endTime;
	
	@Column
	private	String imgServerPath;//班级图片保存在服务器的相对路径
	
	@Column( nullable = true)
	private	Boolean fixEmployee; //邮件通知学员
	
	@Column( nullable = true)
	private	Boolean fixEmpAdmin; //邮件通知学员上级负责人
	
	@Column( nullable = true)
	private	Boolean fixAdmin; //邮件通知管理员
	
	@Column(name="createTime",nullable = true )
	private	Date createTime;
	
	@Column(name="createTimeEx"  )
	private	Timestamp createTimeEx;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ownerStudyGroupsRound")
	private StudyGroupsRound studyGroupsRound;    // 所属环节
	
	@Override
	public String getName() {
		return name;
	}
	public void setName(String name) {
		super.setCommonName(name);
		this.name = name;
	}
	 
	public Employee getEmployee() {

		if(this.getStudyGRTask() != null) {
			return  this.getStudyGRTask().getStudyGroupsRound().getStudyGroup().getCreateBy();
		}else {
			return employee;
		}

	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}
	public Date getCreateTime() {
		return createTime;
	}
//	public void setCreateTime(Date createTime) {
//		this.createTime = createTime;
//	}
	public CommTree getType() {
		return type;
	}
	public void setType(CommTree type) {
		this.type = type;
	}

	public String getImgServerPath() {
		return imgServerPath;
	}
	public void setImgServerPath(String imgServerPath) {
		this.imgServerPath = imgServerPath;
	}

	public State getState() {
		return state;
	}

	public void setState(State state) {
		this.state = state;
	}
	
	public List<Question> getQuestionList() {
		return questionList;
	}
	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}

	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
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
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="Questionnaire_ID")
	@OrderColumn(name="QuestionnaireIndex")
	private List<Question> questionList;
	
	
	public int getUserNumber(BaseDaoNoGenerics dao) {
		
		return this.getEmployeeMemberList(dao,true).size();
		/*
		// TODO Auto-generated method stub
		
		int nTotal = 0;
		
		for(int i=0; i<this.getQuestionnaireMemberList().size(); ++i)
		{
			QuestionnaireMember temp =	this.getQuestionnaireMemberList().get(i);
			nTotal += temp.getDepartment() == null ? 0 :	temp.getDepartment().getEmployeeList().size(); 
			nTotal+= (temp.getEmployee() == null ? 0 : 1);					 
		}
		
		return nTotal;
	*/

		 
	}

	public   String hasAnswer(Employee e ) {
		
		
		for(QuestionnaireMemberAnswer iter :  this.getQuestionnaireMemberAnswerList() )
		{
			if(iter.getEmployee().getId().equals(e.getId()))
					  {
				return iter.getId();
			}
				
		}
		// TODO Auto-generated method stub
		return null;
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
	public boolean isPart() {
		return isPart;
	}
	public void setPart(boolean isPart) {
		this.isPart = isPart;
	}
	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}
	public Questionnaire cloneQuestionnaire(Session session,BaseDaoNoGenerics dao) {	

		Questionnaire temp = new Questionnaire();

		temp.setPart(this.isPart());
		temp.setName(name);
		temp.setType(type);
		temp.setStartTime(startTime); ;
		temp.setState(state);
		temp.setRemark(remark);
		temp.setEndTime(endTime);
		temp.setEmployee(getEmployee());
		temp.setIsAnonymous(getIsAnonymous());
		temp.setStudyGroupsRound(getStudyGroupsRound());
		temp.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		temp.setStudyGRTask(null);
		temp.setMedalSet(new HashSet<TrainingMedal>());
		temp.setCertSet(new HashSet<TrainingCert>());
		for(Question question : getQuestionList())
		{
			try {
				Question temp1 = question.cloneQuestion(session,dao,true);
				temp.getQuestionList().add(temp1 );
				dao.save(session,temp1);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		//复制证书和勋章
		if(this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				temp.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				temp.getMedalSet().add(medal);
			}
		}
		return temp;
	}

	public Boolean getIsAnonymous() {
		if(isAnonymous == null)
		{
			return false;
		}
		return isAnonymous;
	}

	public void setIsAnonymous(Boolean isAnonymous) {
		this.isAnonymous = isAnonymous;
	}
	
	

	public Timestamp getCreateTimeEx() {
		
		if(this.getCreateTime() != null) {
			Date dsd=	this.getCreateTime();
			return new Timestamp(dsd.getTime());
		}
		return createTimeEx;
	}

	public void setCreateTimeEx(Timestamp createTimeEx) {
		this.createTimeEx = createTimeEx;
	}

	public QuestionnaireMemberAnswer getAnswer(Employee emp) {
		
		for(QuestionnaireMemberAnswer qm : this.getQuestionnaireMemberAnswerList() )
		{
			if(qm.getEmployee() != null && qm.getEmployee().getId().equals(emp.getId()))
			{
				return qm;
			}
		}
		return null;
		/*for(int i=0; i<this.getQuestionnaireMemberAnswerList().size(); ++i)
		{
			QuestionnaireMemberAnswer qm=this.getQuestionnaireMemberAnswerList().get(i);
			if(qm.getEmployee() != null && qm.getEmployee().getId().equals(emp.getId()))
			{
				return qm;
			}
		}
		return null;*/
	}

	public StudyGroupsRound getStudyGroupsRound() {
		return studyGroupsRound;
	}

	public void setStudyGroupsRound(StudyGroupsRound studyGroupsRound) {
		this.studyGroupsRound = studyGroupsRound;
	}

	@Override
	public boolean updateTrainHistory(TrainHistoryReportItem tt,Employee e) {
		

		QuestionnaireMemberAnswer qm = this.getAnswer(e);

		if(qm==null) {
			return false;
		}
		
		tt.setEndtime(qm.getAnswerTime());
		tt.setType(2);
		tt.setTargetId(qm.getId());
		
		JSONObject obj =this.getSourceJSON();
		if(obj != null){
			tt.setSourceFromJSONStr(obj.toJSONString());
		}
		
		return true;
	}
	@Override
	public void forceDelete(Session oSession,BaseDaoNoGenericsImp dao, IMediator iMediator) {
		super.forceDelete(oSession, dao, iMediator);
		if(this.getCourse() != null)
		{
			this.getCourse().getCourseQuestionnaireList().remove(this);
		}
		//删除答案与目标用户等数据
		List<QuestionnaireMember> qms=dao.findByHQL(oSession,"from QuestionnaireMember where owner.id=?0",QuestionnaireMember.class,this.getId());
		
		for (QuestionnaireMember q : qms) {
			
			QuestionnaireMemAsetsObj qs=q.getQuestionnaireMemberAnswerSetObj(dao, oSession);
			
			dao.delete(oSession, qs);
		}
		dao.delete(oSession, this);
	}

	public void publishReminder(BaseDaoNoGenerics dao, Session oSession) {

		JSONObject courseDescObj=new JSONObject();
		courseDescObj.put("code", this.getCode());
		courseDescObj.put("name", this.getName());
		courseDescObj.put("createTime",this.getCreateTimeEx()!=null ?this.getCreateTimeEx().toString():"");
		
		courseDescObj.put("startTime", this.getStartTime()!=null?CommonHelper.formatData(this.getStartTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("endTime", this.getEndTime()!=null?CommonHelper.formatData(this.getEndTime(), "yyyy-MM-dd HH:mm"):"");
		courseDescObj.put("publisher",GlobalInfo.getUserName());
		courseDescObj.put("publishTime",CommonHelper.getNew().toString());
		courseDescObj.put("remark", this.getRemark());


		//问卷内的所有学员邮箱
		//部门人数+人员，去除重复人员
		List<Employee> courseMemberList=this.getEmployeeMemberList(oSession,dao,true);
		Set<Employee> employeeSet=new HashSet<Employee>(courseMemberList);//记录所有成员的ID		    

		//发送邮件到问卷的管理员（包括问卷创建人）
		Set<Employee> courseAdmin=new HashSet<Employee>();
		courseAdmin.add(this.getEmployee());//问卷创建人
		/*for(Employee emp:this.getAdminSet()){//问卷管理员
			courseAdmin.add(emp);
		}*/
		Set<String> sCourseAdminAddress=new HashSet<String>();
		for(Employee employee: courseAdmin){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sCourseAdminAddress.add(employee.getEmail());
			}
		}

		//问卷管理员
		if(sCourseAdminAddress.size() >0 && this.getFixAdmin()!=null  && this.getFixAdmin() ){			
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sCourseAdminAddress, LangHelper.getMessage("z_0422"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_questionnaire));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		Map<Department,Set<Employee>> depEmpMap = new HashMap<Department,Set<Employee>>();//问卷下不同部门对应的学员集合

		//向所有学员发送邮件
		Set<String> sAddress=new HashSet<String>();
		for(Employee employee: employeeSet){
			if(employee.getEmail() != null  && CommonHelper.isEmail(employee.getEmail())){
				sAddress.add(employee.getEmail());
			}
			//发送邮件到问卷的学员的上级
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

		//问卷学员
		if(sAddress.size() >0 && this.getFixEmployee()!=null  && this.getFixEmployee()){

			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sAddress, LangHelper.getMessage("z_0423"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_questionnaire));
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

			//问卷上级部门
		if(sDepAdminAddress.size() >0  && this.getFixEmpAdmin()!=null && this.getFixEmpAdmin()){
			try {
				//发布人 发布时间
				CommonHelper.sendMsg2Email(sDepAdminAddress, LangHelper.getMessage("z_0424"), CommonHelper.setRemidStudentPubishHtmlContent(courseDescObj,TrainTypePublicDesc_Enum.public_questionnaire));
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

	}

	public JSONArray initReport() {
		JSONArray respon=new JSONArray();
		
		for (Question question : questionList) {
			
			question.report(respon);
		}
		return respon;
	}
	
	//获取实体类型
	@Override
	public TrainBasicType_Enum getTrainBasicType() {
		return TrainBasicType_Enum.Questionnaire;
	}

	@Override
	public Questionnaire copy(Session session,BaseDaoNoGenerics dao,Boolean copyMember) throws IOException {

		Questionnaire c_questionnaire = cloneQuestionnaire(session, dao);
		
		c_questionnaire.setSourceId( this.getSourceId() != null ? this.getSourceId()  : this.getId() );

		if(c_questionnaire.getImgServerPath() != null && !c_questionnaire.getImgServerPath().trim().isEmpty()){
			//复制图像文件，防止两个对象共用一个文件
			String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(c_questionnaire.getImgServerPath()));
			if(!newPath.isEmpty()){
				c_questionnaire.setImgServerPath(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));

				File file = new File(newPath);
				DistributionBaseMgr.upload(file, c_questionnaire.getImgServerPath());
			}else{
				c_questionnaire.setImgServerPath(null);
			}
		}
		//复制人员
		if(copyMember) {
			for (MemberBasic courseMember : this.getCourseMemberAllList()) {
				if(courseMember == null)
				{
					continue;
				}
				QuestionnaireMember member = (QuestionnaireMember)   courseMember.getCopy();
				member.setOwner(c_questionnaire);
				member.setCreatetime(new Timestamp(System.currentTimeMillis()));
				c_questionnaire.getCourseMemberAllList().add(member);
				dao.save(session,member);
			}
		}
		return c_questionnaire;
	}
	
	
	@Override
	public void Update(HttpServletRequest request,MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		Questionnaire questionnaire = this;

		questionnaire.setName(request.getParameter("name"));

		questionnaire.setRemark(request.getParameter("remark"));

		questionnaire.setIsAnonymous(request.getParameter("isAnonymous").equals("1" ));
		questionnaire.setEmployee(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
		CommTree type = dao.findById( request.getParameter("typeid"), CommTree.class);
		questionnaire.setType(type );
		questionnaire.setEndTime(null);
		questionnaire.setStartTime(null);
		questionnaire.setStudyGroupsRound(null);
		
		String fromType=request.getParameter("type");
		if(fromType != null && fromType.equals("fromCourse")) {
			questionnaire.setPart(true);
 		}
		
 		if (request.getParameter("starttime") != null) {
			try {
				questionnaire.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
			}
		}
		if (request.getParameter("endtime") != null) {
			try {
				questionnaire.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {}

		}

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
				if(questionnaire.getImgServerPath() != null && !questionnaire.getImgServerPath().isEmpty()){
					DistributionBaseMgr.deleteFile(questionnaire.getImgServerPath());

				}	
				questionnaire.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		if(request.getParameter("fixEmployee") != null){
			questionnaire.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if(request.getParameter("fixEmpAdmin") != null){
			questionnaire.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if(request.getParameter("fixAdmin") != null){
			questionnaire.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}
	}
	
	public double getProcess(Employee employee) {
		return 	this.hasAnswer(employee) != null  ?100:0;
	}
	
	@Override
	public List<MemberBasic> getCourseMemberListEx() {
		
		if(this.getStudyGRTask() != null) {
			return this.getStudyGRTask().getStudyGroupsRound().getStudyGroup().getCourseMemberListEx();
		}else {
			return super.getCourseMemberListEx();
		}	
		
	}
	
	@Override
	public InductionSystemTraining getInductionSystemTrain() {
		
		if(this.getStudyGRTask() != null) {
			return null;
		}else {
			return super.getInductionSystemTrain();
		}
	}
	
	@Override
	public Boolean getIsClose() {
		
		if(this.getStudyGRTask() != null) {
			return this.getStudyGRTask().getStudyGroupsRound().getStudyGroup().getIsClose();
		}else {
			return super.getIsClose();
		}	
		
	}
	
	@Override
	public JSONObject getSourceJSON(){
		if(this.getStudyGRTask() != null && 
				this.getStudyGRTask().getStudyGroupsRound() != null &&
				this.getStudyGRTask().getStudyGroupsRound().getStudyGroup() != null ) {
			return this.getStudyGRTask().getStudyGroupsRound().getStudyGroup().getSourceJSON();
		}else{
			JSONObject ret = new JSONObject();
			ret.put("sourceType", "2");
			ret.put("sourceId", this.getId());
			ret.put("sourceName", this.getName());
			ret.put("sourceCode", this.getCode());
			return ret;
		}
	}
	
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
		return getProcess(emp) == 100;
	}
	
	
}
