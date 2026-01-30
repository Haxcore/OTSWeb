package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.enumClass.CreditPointType_enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
 
/*
 * 积分类
 */
@Entity
@Table
public class CreditPoint extends TrainBasic{
	
	/**
	 * 积分类型
	 * */
	@Column
	private CreditPointType_enum projectType;
	
	/**
	 * 是否公开
	 * */
	@Column
	private	Boolean isPublic; 
	
	/**
	 * 备注
	 * */
	@Column
	private	String remark;
	
	/**
	 * 创建人
     */
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="createrID")
	private Employee creater;
	
	/**
	 * 创建时间
    */
	@Column(name="createTime")
	private Date createTime;
	 	
 	/**
 	 *题库
 	 * */
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="Credit_id")
	@OrderColumn(name="CreditIndex") 
	private List<Question> questionList;

	/**
	 * 积分管理员集合
	 **/
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name="Credit_Employee",joinColumns={@JoinColumn(name="Credit_id")},inverseJoinColumns ={@JoinColumn(name="Employee_id")})
	@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
	private Set<Employee> adminSet;

    /**
	 * 发布状态
	 **/
	@Column
	private	TrainState state;
	
	
	/**
	 * 积分规则集合
	 */
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="creadit_id")
	@OrderColumn(name="creadit_index")
	@Cascade(value=org.hibernate.annotations.CascadeType.ALL)
	private List<CreditPointTask> creditTaskList;
	
	
	/**
	 * 积分任务学员记录集合
	 */
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="creadit_id")
	private Set<CreditTaskMemberAnswer> creditTaskMemberAnswers;
		
	
	@Version
	private int version;
	
	public Set<CreditTaskMemberAnswer> getCreditTaskMemberAnswers() {
		return creditTaskMemberAnswers;
	}

	public void setCreditTaskMemberAnswers(Set<CreditTaskMemberAnswer> creditTaskMemberAnswers) {
		this.creditTaskMemberAnswers = creditTaskMemberAnswers;
	}	

	public List<CreditPointTask> getCreditTaskList() {
		return creditTaskList;
	}

	public void setCreditTaskList(List<CreditPointTask> creditTaskList) {
		this.creditTaskList = creditTaskList;
	}

	public CreditPointType_enum getProjectType() {
		return projectType;
	}

	public void setProjectType(CreditPointType_enum projectType) {
		this.projectType = projectType;
	}

	public Boolean getIsPublic() {
		return isPublic;
	}

	public void setIsPublic(Boolean isPublic) {
		this.isPublic = isPublic;
	}

	public Employee getCreater() {
		return creater;
	}

	public void setCreater(Employee creater) {
		this.creater = creater;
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

	public List<Question> getQuestionList() {
		return questionList;
	}

	@Override
	public List<Employee> getEmployeeMemberList(BaseDaoNoGenerics dao ,Boolean onlyWork) {
		Set<Employee> employeeSet = new HashSet<>();
		for (CreditPointTask creditPointTask : this.getCreditTaskList()) {
			List<CreditPointTaskMember> taskMemberList = creditPointTask.getTaskMemberList();
			for (CreditPointTaskMember taskMember : taskMemberList) {
				List<Employee> employeeList = taskMember.getEmployeeList();
				employeeSet.addAll(employeeList);
			}
		}

		return new ArrayList<>(employeeSet);
	}

	public List<Question> getQuestionTempList(RedisListUtil redisListUtil) {

		List<String> strQuestionList = getQuestionList(redisListUtil);
		List<Question> questionList = new ArrayList<Question>();
		for (String iter : strQuestionList) {
			JSONObject temp = JSON.parseObject(iter);
			questionList.add(Question.createFromJsonData(temp));
		}

		return questionList;
	}

	public List<String> getQuestionList(RedisListUtil redisListUtil) {

		String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CreditPoint.class.getSimpleName(),
				this.getId() + "_querygetQuestionList");

		redisListUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CreditPoint.class.getSimpleName(),
				this.getId() + "_getQuestionList"), key);

		return redisListUtil.get(key, (dao) -> {

			List<String> list = new ArrayList<String>();

			for (Question iter : questionList) {

				list.add(iter.getJsonData().toJSONString());

			}

			return list;

		});

	}
	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}
  

	public Set<Employee> getAdminSet() {
		return adminSet;
	}

	public void setAdminSet(Set<Employee> adminSet) {
		this.adminSet = adminSet;
	}


	
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	} 
	
	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}


	public CreditPoint() {
		state = TrainState.nopublish;
		setId(UUID.randomUUID().toString());
		createTime = new Timestamp(System.currentTimeMillis());
		setAdminSet(new HashSet<>());
		setCreditTaskList(new ArrayList<CreditPointTask>());  
		setQuestionList(new ArrayList<Question>());
		setCreditTaskMemberAnswers(new HashSet<CreditTaskMemberAnswer>());
 	}
	 	
	
	public String getStateText()
	{
		if(state == TrainState.nopublish)
		{
			return "0";
		}
		return "1";
	}


	public CreditPoint getClone(Session session, BaseDaoNoGenerics dao) throws Exception {
		CreditPoint creditPoint = (CreditPoint) super.clone();
		creditPoint.setId(UUID.randomUUID().toString());
		creditPoint.setAdminSet(new HashSet<>());
		creditPoint.setQuestionList(new ArrayList<>());
		creditPoint.setCourseMemberList(new ArrayList<>());
		creditPoint.setHandlers(new HashSet<Employee>());
		creditPoint.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		creditPoint.setCreditTaskList(new ArrayList<>());
		creditPoint.setCreditTaskMemberAnswers(new HashSet<>());
		creditPoint.setMedalSet(new HashSet<TrainingMedal>());
		creditPoint.setCertSet(new HashSet<TrainingCert>());
		dao.save(session, creditPoint);

		return creditPoint;
	}

	@Override
	public CreditPoint copy(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws Exception {
		CreditPoint c_creditPoint = getClone(session, dao);
		c_creditPoint.setSourceId(this.getSourceId() != null ? this.getSourceId() : this.getId());
		c_creditPoint.setCode(GlobleCodeMsg.getInstance().getMaxCreditPointStr(dao, session));
		c_creditPoint.setIsClose(false);
		c_creditPoint.setPubState(false);
		c_creditPoint.setCreater(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));
		c_creditPoint.setCreateTime(CommonHelper.getNew());
		dao.save(session, c_creditPoint);
		// 复制题目
		List<Question> questions = this.getQuestionList();    // 原题目
//		List<Question> copyQuestions = creditPoint.getQuestionList();
		for (Question question : questions) {
			Question copyQuestion = question.cloneQuestion(session, dao, true);
			dao.save(session, copyQuestion);
			c_creditPoint.getQuestionList().add(copyQuestion);
		}
		// 复制积分规则
		for (CreditPointTask creditPointTask : this.getCreditTaskList()) {
			CreditPointTask c_creditPointTask = creditPointTask.clone(session, dao, copyMember);
			c_creditPointTask.setOwner(c_creditPoint);
//			dao.save(session, c_creditPointTask);
			c_creditPoint.getCreditTaskList().add(c_creditPointTask);
		}

		return c_creditPoint;
	}
	
	@Override
	public void Update(HttpServletRequest request, MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		CreditPoint creditPoint = this;
		creditPoint.setCommonName(request.getParameter("name"));
		creditPoint.setProjectType(CreditPointType_enum.values()[Integer.parseInt(request.getParameter("type"))]);
		creditPoint.setIsPublic(Boolean.parseBoolean(request.getParameter("isPublic")));
		creditPoint.setRemark(request.getParameter("remark"));
		creditPoint.setCreater(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		creditPoint.setState(TrainState.nopublish);
		if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
			try {
				creditPoint.setStartTimeTamp(CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			creditPoint.setStartTimeTamp(null);
		}
		if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
			try {
				creditPoint.setEndTimeTamp(CommonHelper.Paser(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		} else {
			creditPoint.setEndTimeTamp(null);
		}
	}
	
//	@Override
//	public void update(Session session, BaseDaoNoGenericsImp dao, JSONObject obj) {
//
//	}
	
	//学员总数
	public int getEmpCount(BaseDaoNoGenericsImp dao) {
		
		return 0;
		 
	}

 
	@Override
	public void setPubState(boolean _publiState) {
		super.setPubState(_publiState);
 		setState(_publiState ? TrainState.publish : TrainState.nopublish);
	}

	@Override
	public boolean getPubState() {
		return getState().equals(TrainState.publish);
	}
 
	
	//学员进度
	public double getProcess(Employee employee2) {
		return 0; 
	}
	
	//学员指定任务规则进度
	public double getTaskProcess(String taskId, Employee employee) {
		
		return 0;
		
	}
	
	/**成员是否进行积分任务
	 * @param courseMember
	 * @return
	 */
	public boolean hasTaskAnswer(CreditPointTaskMember courseMember) {
		return false;
	}

	public boolean hasStudyRecords(Employee employee) {
		Set<CreditTaskMemberAnswer> creditTaskMemberAnswerSet = this.getCreditTaskMemberAnswers();
		for (CreditTaskMemberAnswer creditTaskMemberAnswer : creditTaskMemberAnswerSet) {
			if (creditTaskMemberAnswer.getEmployee().getId().equals(employee.getId())) {
				return true;
			}
		}

		return false;
	}

 
 
	// 删除时调用
	@Override
	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao, IMediator iMediator) {
		super.forceDelete(oSession, dao, iMediator);
		// 删除题库
		List<Question> questionTempList = this.getQuestionList();
		for (int i = questionTempList.size() - 1; i >= 0; i--) {
			Question question = questionTempList.get(i);
			questionTempList.remove(question);
			dao.delete(oSession, question);
		}
		this.setQuestionList(null);
		// 删除积分规则
		List<CreditPointTask> creditTaskTempList = this.getCreditTaskList();
		for (int i = creditTaskTempList.size() - 1; i >= 0; i--) {
			CreditPointTask creditPointTask = creditTaskTempList.get(i);
			creditPointTask.forceDelete(oSession, dao, iMediator);
		}
		// 删除学员记录
		Set<CreditTaskMemberAnswer>  creditTaskMemberAnswerSet = this.getCreditTaskMemberAnswers();
		Iterator<CreditTaskMemberAnswer> iterator = creditTaskMemberAnswerSet.iterator();
		while (iterator.hasNext()) {
			CreditTaskMemberAnswer creditTaskMemberAnswer = iterator.next();
			iterator.remove();
			creditTaskMemberAnswer.setEmployee(null);
			creditTaskMemberAnswer.setCreditPointTaskAnswerSet(null);
			creditTaskMemberAnswer.setCreditPoint(null);
			dao.delete(oSession, creditTaskMemberAnswer);
		}

		dao.delete(oSession, this);
	}

	public JSONObject getJSONData() {
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("id", this.getId());
		jsonObject.put("code", this.getCode() != null ? this.getCode() : "");
		jsonObject.put("name", this.getCommonName());
		jsonObject.put("typeIndex", this.getProjectType() != null ? CommonHelper.findEnumIndex(this.getProjectType(),CreditPointType_enum.class) : "");
		jsonObject.put("type", this.getProjectType() != null ? this.getProjectType().getState() : "");
		jsonObject.put("remark", this.getRemark() != null ? this.getRemark() : "");
		jsonObject.put("startTime", this.getStartTimeTamp() != null ? this.getStartTimeTamp() : "");
		jsonObject.put("endTime", this.getEndTimeTamp() != null ? this.getEndTimeTamp() : "");
		jsonObject.put("createBy", this.getCreater().getName());
		jsonObject.put("createTime", this.getCreateTime());
		jsonObject.put("creditPointTaskNum", this.getCreditTaskList().size());
		jsonObject.put("isPublic",  this.getIsPublic());
		jsonObject.put("state", this.getPubState());
		jsonObject.put("close", this.getIsClose());

		return jsonObject;
	}
	
	//获取积分的成员积分学习记录
	public CreditTaskMemberAnswer getMemberAnswer(BaseDaoNoGenerics dao ,Session session,Employee employee){
 
		for(CreditTaskMemberAnswer memberAnswer: this.getCreditTaskMemberAnswers()){
			if(memberAnswer.getEmployee() != null 	&& memberAnswer.getEmployee().equals(employee))
			{
				return memberAnswer;
			}
		}
		
		return null;		
 	}
	
	
	//判断学员是否完成本周期内的所有积分任务
	@Override
	public Boolean hasCompleted(Session session,BaseDaoNoGenerics dao,Employee emp){
				 
		if( this.getCreditTaskList() == null){
			return false;
		}
						
		for( CreditPointTask task : this.getCreditTaskList()){

			if(!task.hasCompleted(session,dao,emp)){
				return false;
			}

		}
				
		return true;
	}

	

}
