package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.TrainWebServer;

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class CourseTaskBase implements Cloneable {

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,mappedBy = "courseTaskBase")
 	@OrderColumn(name = "CourseTaskBaseIndex")
	private Set<CourseTaskQuestion> courseTaskQuestionList;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY,mappedBy = "courseTaskBase")
 	@OrderColumn(name = "CourseTaskBaseIndex")
	private Set<CourseTaskMark> courseTaskMarkList;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="ownercourse")
	@OrderColumn(name="CourseTaskBaseIndex")  
	private List<CourseLectureComment>  courseLectureCommentList;

	@Autowired
	@Transient
	public BaseDaoNoGenericsImp dao;

	public CourseTaskBase() {
		setFinishtype(1);
		setCourseTaskQuestionList(new HashSet<CourseTaskQuestion>());
		setCourseTaskMarkList((new HashSet<CourseTaskMark>()));
		setCourseLectureCommentList(new ArrayList<CourseLectureComment>());
		
	}

 
	public Boolean isWithinTimeFrame() throws ParseException {
		if(getFinishtype() == 1)
		{
			return true;
		}
			
		if (this.getStartTime() != null
				&& this.getStartTime().getTime() > CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {
			
			return false;
		}
		if (this.getEndTime() != null
				&& this.getEndTime().getTime() < CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {

			return false;
		}
		return true;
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

	public double getAllScore() {
		return 0;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public String getType() {
		return "";
	}

	@ManyToOne( fetch = FetchType.LAZY,cascade = CascadeType.DETACH) // 删除时撤销所有的外键关联
	@JoinColumn(name = "Course_ID", nullable = true)
	private Course owner;

	@Id
	@Column(name = "id")

	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")

	private String id;

	@Version
	private int version;

	@Column
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "CourseTaskBase")
	@OrderColumn(name = "CourseTaskBaseIndex")
	private List<CourseTaskBase> CourseTaskBases;

	@Column(name = "createTime", nullable = true)
	private Timestamp createTime;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "creator", nullable = true)
	private Employee creator;

	@Override
	public int hashCode() {// 注意，这里重写与否决定于结果

		return id.hashCode();
	}
	@Column(nullable = true)
	private CourseTaskType_enum courseTaskType;
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;

		CourseTaskBase other = (CourseTaskBase) obj;
		return (id.equals(other.getId()));

	}
	@Column(nullable = true)
	private String filePath;//相对路径
	
	
	public CourseTaskType_enum getCourseTaskType() {
		return courseTaskType;
	}

	public void setCourseTaskType(CourseTaskType_enum courseTaskType) {
		this.courseTaskType = courseTaskType;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Course getOwner() {
		return owner;
	}

	public void setOwner(Course owner) {
		this.owner = owner;
	}

	@Column
	private String title;

	public String getTypeText() {
		return "";
	}

	@Lob
	private String profile; 
	
	@Column(name = "needSign", nullable = true)
	private Boolean needSign;//是否需要电子签名
	
	@Column(name = "trainReuirements", nullable = true)
	private String trainReuirements;//培训要求
	
	public String getProfile() {
		return profile;
	}
	public void setProfile(String profile) {
		this.profile = profile;
	}
	@OneToOne(cascade = CascadeType.PERSIST)
	private CourseTaskBase refTask;//关联任务项、当前为一对一
	@Column
	private Float weight=0f;
	
	public Float getWeight() {
		return weight==null||weight.isNaN()?0:weight;
	}

	public void setWeight(Float weight) {
		if(weight.isNaN()) {
			weight=0f;
		}
		this.weight = weight;
	}
	public Boolean getNeedSign() {
		if(needSign == null)
		{
			return false;
		}
		return needSign;
	}

	public void setNeedSign(Boolean needSign) {
		this.needSign = needSign;
	}
//	/**
//	 * 课时
//	 */
//	@Column(nullable=true)
//	private Float classHour;
//	
//	public Float getClassHour() {
//		if(classHour == null)
//		{
//			return (float) 0.0;
//		}
//		return classHour;
//	}
//
//	public void setClassHour(Float classHour) {
//		this.classHour = classHour;
//	}
	//
	public Float getClassHour() {
		
		return 0f;
	}
	public void getJsonData(JSONObject temp, HttpServletRequest request) {
		// TODO Auto-generated method stub

		temp.put("minviewtime",0);
		JSONArray ary = new JSONArray();
		String readField = temp.getString("readField");
		
		//问题按时间降序排序
		Comparator<CourseTaskQuestion> qComparator=null;
		Function<CourseTaskQuestion, Timestamp> function=CourseTaskQuestion::getCreatetime;
		qComparator=Comparator.comparing(function);
		List<CourseTaskQuestion>	CourseTaskQuestionList= getCourseTaskQuestionList().stream().collect(Collectors.toList());
		CourseTaskQuestionList.sort(qComparator.reversed());
				
		for (int i = 0; i < CourseTaskQuestionList.size(); ++i) {
			JSONObject temp1 = new JSONObject();
			CourseTaskQuestionList.get(i).getJsonData(temp1);

			
			if (!temp1.getString("createrId").equals(GlobalInfo.getUserInfo())) {
				if (readField != null) {
					continue;
				}
			} else {
				temp1.put("editable", true);
			}
			ary.add(temp1);
		}

		temp.put("questions", ary);

		ary = new JSONArray();

		
		
		//笔记按时间降序排序
		Comparator<CourseTaskMark> mComparator=null;
		Function<CourseTaskMark, Timestamp> mfunction=CourseTaskMark::getCreatetime;
		mComparator=Comparator.comparing(mfunction);
		List<CourseTaskMark>	 CourseTaskMarkList= getCourseTaskMarkList().stream().collect(Collectors.toList());
		CourseTaskMarkList.sort(mComparator.reversed());
		
		for (int i = 0; i < CourseTaskMarkList.size(); ++i) {
			JSONObject temp1 = new JSONObject();
			CourseTaskMarkList.get(i).getJsonData(temp1);

			if (!(temp1.getString("createrId").equals(GlobalInfo.getUserInfo()))) {

				if (readField != null) {
					continue;
				}
			} else {
				temp1.put("editable", true);
			}
			ary.add(temp1);
		}

		temp.put("marks", ary);

		temp.put("type", getType());
		temp.put("typeText", getTypeText());
		

		if (this.getFinishtype() == 2) {
			try {
				if(this.getStartTime() != null)
				{
				temp.put("startTime", CommonHelper.formatTimestampToDate(this.getStartTime(), "yyyy-MM-dd HH:mm"));
				temp.put("start", temp.getString("startTime"));
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			try {
				if(this.getEndTime() != null)
				{
				temp.put("endTime", CommonHelper.formatTimestampToDate(this.getEndTime(), "yyyy-MM-dd HH:mm"));
				temp.put("end", temp.getString("endTime"));
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		temp.put("finishType", this.getFinishtype());
		temp.put("finishtype", temp.getString("finishType"));
		temp.put("mustDone",this.getMustDone());
		temp.put("profile",this.getProfile());
		
		temp.put("needsign",this.getNeedSign() != null  ?  (this.getNeedSign() ? "1": "0") : "0");
		temp.put("trainRequirements",this.getTrainReuirements());


		JSONObject refTask=new JSONObject();
		if(this.getRefTask()!=null) {
			refTask.put("id", this.getRefTask().getId());
			refTask.put("name", this.getRefTask().getTitle());
		}else{
			refTask.put("id","");
			refTask.put("name","");
		}
		
		temp.put("weight",this.getWeight());
		temp.put("refTask",refTask);

		temp.put("tTime",this.getClassHour()!=null?this.getClassHour():0);
		
		temp.put("signTitle", this.getTitle());
	}
	
	public CourseTaskBase getRefTask() {
		return refTask;
	}

	public void setRefTask(CourseTaskBase refTask) {
		this.refTask = refTask;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	@Column
	private Timestamp startTime;
	@Column
	private Timestamp endTime;

	public Timestamp getStartTime() {
		return startTime;
	}

	public void setStartTime(Timestamp date) {
		this.startTime = date;
	}

	public Timestamp getEndTime() {
		return endTime;
	}

	public void setEndTime(Timestamp date) {
		this.endTime = date;
	}
	@Column
	private int finishtype;
	public int getFinishtype() {
		return finishtype;
	}

	public void setFinishtype(int finishtype) {
		this.finishtype = finishtype;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public Employee getCreator() {
		return creator;
	}

	public void setCreator(Employee creator) {
		this.creator = creator;
	}

	public List<CourseTaskBase> getCourseTaskBases() {
		return CourseTaskBases;
	}

	public void setCourseTaskBases(List<CourseTaskBase> courseTaskBases) {
		CourseTaskBases = courseTaskBases;
	}

	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, BaseDaoNoGenericsImp baseDao, Session session) {
		// TODO Auto-generated method stub
		return null;
	}

	public Set<CourseTaskMark> getCourseTaskMarkList() {
		return courseTaskMarkList;
	}

	public void setCourseTaskMarkList(Set<CourseTaskMark> courseTaskMarkList) {
		this.courseTaskMarkList = courseTaskMarkList;
	}

	public Set<CourseTaskQuestion> getCourseTaskQuestionList() {
		return courseTaskQuestionList;
	}

	public void setCourseTaskQuestionList(Set<CourseTaskQuestion> courseTaskQuestionList) {
		this.courseTaskQuestionList = courseTaskQuestionList;
	}

	@Override
	public CourseTaskBase clone() throws CloneNotSupportedException {
		CourseTaskBase e = (CourseTaskBase) super.clone();
		e.setId(null);
		e.setCourseTaskMarkList(new HashSet<>());
		e.setCourseTaskQuestionList(new HashSet<>());
		e.setCourseTaskBases(new ArrayList<>());
		e.setOwner(null);
		e.setRefTask(null);
		e.setCourseLectureCommentList(new ArrayList<>());
		return e;
	}

	public CourseTaskAnswerBase createAnswer(Map<String, String[] > request, CourseServer courseServer, JSONObject temp, Session session)
			throws Exception {
		return null;
	}

	public CourseTaskAnswerBase createAnswer(  CourseServer courseServer, JSONObject temp ) throws Exception {
		return null;
	}
		
	public JSONObject getUpdateParam() {

		return null;
	}

	public boolean canDo(Timestamp cur) {
		// TODO Auto-generated method stub
		if (this.getFinishtype() == 1||
				this.getStartTime()== null ||
						getEndTime() == null
				) {
			return true;
		}

		try {
			if (cur.getTime() >= this.getStartTime().getTime() && cur.getTime() <= CommonHelper.addDayforDate(CommonHelper.getDate(getEndTime()), 1).getTime()) {
				return true;
			} else {
				return false;
			}
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return true;
	}

	 

	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub
		this.setTitle(request.getParameter("title"));
		this.setMustDone(Boolean.parseBoolean(request.getParameter("mustDone")));
		 this.setFinishtype(Integer.valueOf(request.getParameter("finishtype")!=null?request.getParameter("finishtype"):request.getParameter("finishType")));
		 this.setProfile(request.getParameter("profile"));
		 this.setNeedSign(request.getParameter("needsign") != null  ? request.getParameter("needsign").equals("1")  : false);
		 this.setTrainReuirements(request.getParameter("trainRequirements"));
		 if(this.getCreator()==null) {
			 this.setCreator(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		 }
		 if(request.getParameter("weight")!=null&&!request.getParameter("weight").isEmpty()) {
			 this.setWeight(Float.parseFloat(request.getParameter("weight")));
		 }
		 if(this.getFinishtype() == 2)
		 {
			 try {
				this.setStartTime(CommonHelper.PaserToTimestammp(request.getParameter("starttime")!=null?request.getParameter("starttime"):request.getParameter("startTime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			 
			 try {
					this.setEndTime(CommonHelper.PaserToTimestammp(request.getParameter("endtime")!=null?request.getParameter("endtime"):request.getParameter("endTime"), "yyyy-MM-dd HH:mm"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
		 }
	}

	public boolean deleteBefore() {
		
		return true;
	}

	public void deleteRef() {
		// TODO Auto-generated method stub
		
	}

	public boolean startupTask(JSONObject inParam) {
		//验证时间与进度等条件
		try {
			if(!this.getOwner().isWithinTimeFrame()) {
				inParam.put("result", OperResult.Failed);
				inParam.put("param", ""+LangHelper.getMessage("auto_1675")+"");
				return false;
			}
		} catch (ParseException e) {
			inParam.put("result", OperResult.Failed);
			inParam.put("param", ""+LangHelper.getMessage("auto_1676")+"");
			return false;
		}
		 if(this.getFinishtype() == 2)
		 {
			if(this.startTime.getTime()>System.currentTimeMillis()) {
				
				inParam.put("result", OperResult.Failed);
				inParam.put("param", ""+LangHelper.getMessage("auto_1677")+"");
				return false;
			}
			if(this.endTime.getTime()+24*60*60*1000<=System.currentTimeMillis()) {
				
				inParam.put("result", OperResult.Failed);
				inParam.put("param", ""+LangHelper.getMessage("auto_1678")+"");
				return false;
			}
		 }
		return true;
	}


	 
	public boolean isPass(Employee employee) {
	 
		return true;
	}
	@Column
	private Boolean mustDone;

	public Boolean getMustDone() {
		return mustDone!=null?mustDone:false;
	}

	public void setMustDone(Boolean mustDone) {
		this.mustDone = mustDone;
	}

	

	public String getTrainReuirements() {
		return trainReuirements;
	}


	public void setTrainReuirements(String trainReuirements) {
		this.trainReuirements = trainReuirements;
	}

	

	public List<CourseLectureComment> getCourseLectureCommentList() {
		return courseLectureCommentList;
	}


	public void setCourseLectureCommentList(List<CourseLectureComment> courseLectureCommentList) {
		this.courseLectureCommentList = courseLectureCommentList;
	}


	public boolean deleteBefore(BaseDaoNoGenericsImp dao) {
		
		return true;
	}


	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao) {
		// TODO Auto-generated method stub
		this.setRefTask(null);
	}

	
	public Double getMemberTaskScore(CourseMemberAnswer courseMemberAnswer) {
		
		return null;
	}


	public Integer getMarkMode() {
		//被关联任务评价方式为关联任务的评价方式
		if(this.getCourseTaskType().equals(CourseTaskType_enum.offlinetask)) {
			return this.getMarkMode();
		}else if(this.getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {
			return 3;
		}
		if(this.getRefTask()!=null) {
			if(this.getRefTask().getCourseTaskType().equals(CourseTaskType_enum.offlinetask)) {
				return this.getRefTask().getMarkMode();
			}else if(this.getRefTask().getCourseTaskType().equals(CourseTaskType_enum.examinationtask)) {
				return 3;
			}
		}
		return -1;
	}
	
	
	//判断文档任务是否有学员参与学习，且修改了任务时间
	public boolean needConfirmCourseScore(Course course,HttpServletRequest request,String finishtypeFlag,String startTimeFlg,String endTimeFlg) {
		boolean need=false;


		//判断当前任务是否有学员参与学习
		boolean hasLearners=course.courseTaskHasLearner(this);
		
		if(!hasLearners) {//无学员参与学习
 			return need;
		}
		
		
		Integer finishtype= Integer.valueOf(request.getParameter(finishtypeFlag));
		if(this.getFinishtype() != finishtype) {//时间类型改变
			need=true;
			return need;
		}
		
		
		Timestamp startTimeStr=null;
		if (request.getParameter(startTimeFlg) != null) {
			try { 
				startTimeStr =CommonHelper.PaserToTimestammp((String) request.getParameter(startTimeFlg), "yyyy-MM-dd HH:mm");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
			}
		}else {
			startTimeStr=null;
		}
		
		if(this.getFinishtype() == 2 && (this.getStartTime() == null && startTimeStr != null || this.getStartTime() != null && startTimeStr == null ||  !this.getStartTime().equals(startTimeStr))) {
			need=true;
			return need;
		}
		
		
		Timestamp endTimeStr=null;
		if (request.getParameter(endTimeFlg) != null) {
			try { 
				endTimeStr =CommonHelper.PaserToTimestammp((String) request.getParameter(endTimeFlg), "yyyy-MM-dd HH:mm");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
			}
		}else {
			endTimeStr=null;
		}
		
		if(this.getFinishtype() == 2 && (this.getEndTime() == null && endTimeStr != null || this.getEndTime() != null && endTimeStr == null ||  !this.getEndTime().equals(endTimeStr))) {
			need=true;
			return need;
		}
		
		
		
		return need;
		
	}
	

	public String getLectrueString() {

		return "";
	}


	public void clearCache(RedisStringUtil redisStringUtil) {
		
	}


	public void sendWSMsg(BaseDaoNoGenericsImp dao, Session session, TrainWebServer trainWebServer, JSONObject obj) {
		
	}


	public void clearMemberAllCfg(BaseDaoNoGenericsImp dao2, Session session, String id2, boolean clearIP,boolean initExamState) {
	
	}
	

	
}
