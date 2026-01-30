package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CreditFinishType_enum;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 积分规则类 
 * */
@Entity
@Table
public class CreditPointTask implements Cloneable {


//	@Autowired
//	@Transient
//	public BaseDaoNoGenericsImp dao;
	
	
	/*
	 * 规则名称
	 * */
	@Column
	private String name;
	
	
	/**
	 * 完成周期
	 * */
	@Column
	private CreditFinishType_enum finishType;
	

	/**
	 * 关联任务集合
	 * */
	@ManyToMany( fetch = FetchType.LAZY)
    @JoinTable(name="CreditPointTask_TrainBasic" )
	private Set<TrainBasic> refTrainSet;
	
 
	/**
	 *指派学员集合
	 * */
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn
	private List<CreditPointTaskMember> taskMemberList;
	
	/*
	 *参与积分
	 * */
	@Column
	private Double particleCredit;

	
	/*
	 *完成积分
	 * */
	@Column
	private Double overcomeCredit;
	
	
	/*
	 *积分上限
	 * */
	@Column
	private Double maxCredit;
	
	
	/*
	 * 开始时间
	 * */
	@Column
	private Date startTime;
	
	/*
	 * 结束时间
	 * */
	@Column
	private Date endTime;
	
	/**
	 * 所属积分
	 * */
	@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.DETACH) // 删除时撤销所有的外键关联
	@JoinColumn(name = "creadit_id", nullable = true)
	private CreditPoint owner;

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@Version
	private int version;
	

	/*
	 * 创建时间
	 * */
	@Column(name = "createTime", nullable = true)
	private Date createTime;
	
	// 记录原始来源id
	private String sourceId;
	
	/*
	 * 备注
	 * */
	@Lob
	private String profile;
	
	
//	public BaseDaoNoGenericsImp getDao() {
//		return dao;
//	}
//
//
//	public void setDao(BaseDaoNoGenericsImp dao) {
//		this.dao = dao;
//	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}

	public Double getMaxCredit() {
		return maxCredit;
	}


	public void setMaxCredit(Double maxCredit) {
		this.maxCredit = maxCredit;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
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

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}

	public String getProfile() {
		return profile;
	}


	public void setProfile(String profile) {
		this.profile = profile;
	}


	public void setOwner(CreditPoint owner) {
		this.owner = owner;
	}
	
	
	public CreditFinishType_enum getFinishType() {
		return finishType;
	}


	public void setFinishType(CreditFinishType_enum finishType) {
		this.finishType = finishType;
	}


	public Set<TrainBasic> getRefTrainSet() {
		return refTrainSet;
	}


	public void setRefTrainSet(Set<TrainBasic> refTrainSet) {
		this.refTrainSet = refTrainSet;
	}

	public List<CreditPointTaskMember> getTaskMemberList() {
		return taskMemberList;
	}

	public void setTaskMemberList(List<CreditPointTaskMember> taskMemberList) {
		this.taskMemberList = taskMemberList;
	}

	public Double getParticleCredit() {
		return particleCredit;
	}


	public void setParticleCredit(Double particleCredit) {
		this.particleCredit = particleCredit;
	}


	public Double getOvercomeCredit() {
		return overcomeCredit;
	}


	public void setOvercomeCredit(Double overcomeCredit) {
		this.overcomeCredit = overcomeCredit;
	}


	public CreditPoint getOwner() {
		return owner;
	}


	public CreditPointTask() {
		 setRefTrainSet(new HashSet<TrainBasic>());
		 setTaskMemberList(new ArrayList<>());
	}

	/**
	 * 学员是否拥有该规则
	 * @param employee
	 * @return
	 */
	public boolean hasMember(Employee employee) {
		for (CreditPointTaskMember taskMember : this.getTaskMemberList()) {
			if (taskMember.hasMember(employee)) {
				return true;
			}
		}

		return false;
	}

	//判断当前时间是否位于任务生效的时间内
	public Boolean isWithinTimeFrame() throws ParseException {
		return false;
	}

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果
		return id.hashCode();
	}
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		CreditPointTask other = (CreditPointTask) obj;
		return (id.equals(other.getId()));

	}

	public String getTypeText() {
		return "";
	}

	public CreditPointTask clone(Session session, BaseDaoNoGenerics dao, Boolean copyMember) throws CloneNotSupportedException {
		CreditPointTask e = (CreditPointTask) super.clone();
		e.setSourceId(this.getSourceId() != null ? this.getSourceId() : this.getId());
		e.setId(UUID.randomUUID().toString());
		e.setTaskMemberList(new ArrayList<>());
		dao.save(session, e);
		try {
			e.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
		} catch (ParseException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

		e.setRefTrainSet(new HashSet<TrainBasic>());
		for (TrainBasic taskMember : this.getRefTrainSet()) {
			e.getRefTrainSet().add(taskMember);
		}
		
		if (copyMember) {
			// 复制成员
			for (CreditPointTaskMember taskMember : this.getTaskMemberList()) {
				if (taskMember == null) {
					continue;
				}
				CreditPointTaskMember member = taskMember.getCopy();
				member.setOwner(e);
				member.setCreatetime(CommonHelper.getNew());
				e.getTaskMemberList().add(member);
				dao.save(session, member);
			}
		}

		return e;
	}

	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, BaseDaoNoGenericsImp baseDao, Session session) {
 		return null;
	}

	//当前时间是否有效
	public boolean canDo(Timestamp cur) {
		return false;
	}


	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao) {
 		this.setName(request.getParameter("name"));
		// 剩余补充。。。
 		
	}

	//是否完成当前规则定义的积分任务
	public boolean isPass(Employee employee) {
		return false;
	}

	public void forceDelete(Session session, BaseDaoNoGenericsImp dao, IMediator iMediator) {
		this.getOwner().getCreditTaskList().remove(this);
		this.setRefTrainSet(null);
		// 删除成员
		List<CreditPointTaskMember> taskMemberList = this.getTaskMemberList();
		for (int j = taskMemberList.size() - 1; j >= 0; j--) {
			CreditPointTaskMember taskMember = taskMemberList.get(j);
			taskMemberList.remove(taskMember);
			dao.delete(session, taskMember);
		}
		this.setTaskMemberList(null);
		this.setOwner(null);
		dao.delete(session, this);
	}

	public JSONObject getJsonData() {
		JSONObject jsonObject = new JSONObject();
		getJsonData(jsonObject,true);
		return jsonObject;
	}
	
	public void getJsonData(JSONObject jsonObject,Boolean showAllMember) {
		jsonObject.put("id", this.getId());
		jsonObject.put("name", this.getName());
		jsonObject.put("finishTypeIndex", CommonHelper.findEnumIndex(this.getFinishType(),CreditFinishType_enum.class));
		jsonObject.put("finishType", this.getFinishType().getState());
		JSONArray trainBasicArray = new JSONArray();
		for (TrainBasic trainBasic : this.getRefTrainSet()) {
			JSONObject obj = new JSONObject();
			obj.put("id", trainBasic.getId());
			obj.put("code", trainBasic.getCode() != null ? trainBasic.getCode() : "");
			obj.put("name", trainBasic.getName() != null ? trainBasic.getName() : "");
			obj.put("startTime", trainBasic.getStartTimeTamp() != null ? trainBasic.getStartTimeTamp() : "");
			obj.put("endTime", trainBasic.getEndTimeTamp() != null ? trainBasic.getEndTimeTamp() : "");
			obj.put("type", trainBasic.getTrainBasicType().getpaperType());
			trainBasicArray.add(obj);
		}
		jsonObject.put("refTrainBasic", trainBasicArray);
		if(showAllMember) {
			JSONArray memberArray = new JSONArray();
			for (CreditPointTaskMember taskMember : this.getTaskMemberList()) {
				JSONObject obj = new JSONObject();
				obj.put("id", taskMember.getId());
				obj.put("name", taskMember.getName());
				obj.put("createTime", taskMember.getCreatetime());
				memberArray.add(obj);
			}
			jsonObject.put("memberList", memberArray);
		}
		jsonObject.put("particleCredit", this.getParticleCredit() != null ? this.getParticleCredit() : 0);
		jsonObject.put("overcomeCredit", this.getOvercomeCredit() != null ? this.getOvercomeCredit() : 0);
		jsonObject.put("maxCredit", this.getMaxCredit() != null ? this.getMaxCredit() : 0);
		jsonObject.put("startTime", this.getStartTime() != null ? CommonHelper.formatData(this.getStartTime(), "yyyy-MM-dd HH:mm:ss") : "");
		jsonObject.put("endTime", this.getEndTime() != null ? CommonHelper.formatData(this.getEndTime(), "yyyy-MM-dd HH:mm:ss") : "");
		jsonObject.put("owner", this.getOwner().getCommonName());
		jsonObject.put("createTime", CommonHelper.formatData(this.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
		jsonObject.put("profile", this.getProfile() != null ? this.getProfile() : "");
	}

	//判断指定时间是否在积分规则周期内完成任务
	public boolean finishInTaskTime(Timestamp overTime){

		boolean flag = false;

		if(this.getFinishType().equals(CreditFinishType_enum.one_day)){
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			String currentDate = sdf.format(new Date());
			String overTimeDate = sdf.format(overTime);
			if (currentDate.equals(overTimeDate)) {
				// 每日且完成时间在当天，无法再次获得积分
				flag = true;
			}

		}else if(this.getFinishType().equals(CreditFinishType_enum.one_week)){

			Calendar currentCalendar = Calendar.getInstance();
			currentCalendar.setFirstDayOfWeek(Calendar.MONDAY);    // 设置一周的第一天为星期一
			int currentWeek = currentCalendar.get(Calendar.WEEK_OF_YEAR);    // 当前日期周数
			Calendar overTimeCalendar = Calendar.getInstance();
			overTimeCalendar.setTime(overTime);
			int overTimeWeek = overTimeCalendar.get(Calendar.WEEK_OF_YEAR);
			if (currentWeek == overTimeWeek) {
				// 每周且完成时间在本周，无法再次获得积分
				flag = true;
			}

		}else if(this.getFinishType().equals(CreditFinishType_enum.one_month)){

			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
			String currentDate = sdf.format(new Date());
			String overTimeDate = sdf.format(overTime);
			if (currentDate.equals(overTimeDate)) {
				// 每月且完成时间在本月，无法再次获得积分
				flag = true;
			}

		}else if(this.getFinishType().equals(CreditFinishType_enum.specified_time)){

			Date startTime = this.getStartTime() != null ? this.getStartTime() : TypeUtils.castToDate(0);
			Date endTime = this.getEndTime() != null ? this.getEndTime() : TypeUtils.castToDate("2999-12-31");
			if (overTime.after(startTime) && overTime.before(endTime)) {
				// 限定时间内已完成，无法再次获得积分
				flag = true;
			}

		} 

		return flag;
	}
	
	
	//获取指定学员当前积分规则周期内的积分
	public Double getAcquireCredit(BaseDaoNoGenerics dao,Session session,Employee employee,List<CreditPointTaskAnswer> filterCreditAnswers) {
		Double credit = 0d;

		List<CreditPointTaskAnswer> creditPointTaskAnswerList = dao.findByHQL(session,
				"from CreditPointTaskAnswer as E where E.creditPointTask.id = \'" + this.getId() + "\' and E.creditTaskMemberAnswer.employee.id = \'" + employee.getId() + "\' order by E.overTime desc",
				CreditPointTaskAnswer.class);
		if (!creditPointTaskAnswerList.isEmpty()) {// 存在积分学习记录
			
			for (CreditPointTaskAnswer creditPointTaskAnswer : creditPointTaskAnswerList) {

				// 判断积分规则是否在当前周期
				Timestamp overTime = creditPointTaskAnswer.getOverTime();
				boolean over = finishInTaskTime(overTime);

				if(over) {
					credit += creditPointTaskAnswer.getAcquireScore();
					if(filterCreditAnswers != null){
						filterCreditAnswers.add(creditPointTaskAnswer);
					}
				}

			}

		}
		return credit;
	}


	public boolean hasCompleted(Session session, BaseDaoNoGenerics dao, Employee emp) {

 		Double result = getAcquireCredit(dao,session,emp,null);		
		return this.getMaxCredit()  <= result;
	}


}
