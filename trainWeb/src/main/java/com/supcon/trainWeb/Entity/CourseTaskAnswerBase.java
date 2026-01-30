package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.Currency;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Server.CourseServer;

@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class CourseTaskAnswerBase {
	
	@Column
	private int process;

	public boolean isPass()
	{
		return (process == 100);
		
		
	}
	 
	@Column
	private int useTime;

	
	@ManyToOne(cascade=CascadeType.ALL)//删除时撤销所有的外键关联
    @JoinColumn(name="courseTask_ID",nullable=true)
	private CourseTaskBase courseTask;
	
	
	@Column
	private Timestamp overTime;
	
	
	@Column
	private	String signImgServerPath;//保存电子签章图片在服务器的相对路径
	
	
	public Timestamp getOverTime() {
		return overTime;
	}

	public void setOverTime(Timestamp overTime) {
		this.overTime = overTime;
	}

	public CourseTaskAnswerBase()
	{
		useTime = 0;
		setId(UUID.randomUUID().toString());
		setOverTime(new Timestamp(System.currentTimeMillis()));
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
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	
	private String id;
	@Version
	private int version;
	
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
	 
		CourseTaskAnswerBase other = (CourseTaskAnswerBase) obj;
		 return	 (id.equals(other.getId()));
		 
	}
	
	public int getProcess() {
		return process;
	}

	public void setProcess(int process) {
		this.process = process;
	}
	public CourseTaskBase getCourseTask() {
		return courseTask;
	}

	public void setCourseTask(CourseTaskBase courseTask) {
		this.courseTask = courseTask;
	}
	@ManyToOne(cascade=CascadeType.DETACH)//删除时撤销所有的外键关联
    @JoinColumn(name="CourseMemberAnswer",nullable=true) 
	public CourseMemberAnswer courseMemberAnswer;


	public CourseMemberAnswer getCourseMemberAnswer() {
		return courseMemberAnswer;
	}

	public void setCourseMemberAnswer(CourseMemberAnswer courseMemberAnswer) {
		this.courseMemberAnswer = courseMemberAnswer;
	}

	public void update(Map<String, String[] > request, BaseDaoNoGenericsImp baseDaoNoGenerics, Session session) {
		
	}

	public JSONObject update(Map<String, String[] >  request, CourseServer courseServer, Session session) throws Exception {
		// TODO Auto-generated method stub
		return new JSONObject();
	}

	public int getUseTime() {
		return useTime;
	}

	public void setUseTime(int useTime) {
		this.useTime = useTime;
	}

	public void setJsonData(JSONObject temp) {
		
		temp.put("overTime", this.getOverTime()!=null?this.getOverTime().toString():"");
		temp.put("needSignPic", (this.getCourseTask().getNeedSign() != null  && this.getCourseTask().getNeedSign()) ?
				((this.getSignImgServerPath() ==null ||  this.getSignImgServerPath().isEmpty()) ?  true:false) :false);
	    temp.put("answerid", this.getId());

		
	}

	public String getSignImgServerPath() {
		return signImgServerPath;
	}

	public void setSignImgServerPath(String signImgServerPath) {
		this.signImgServerPath = signImgServerPath;
	}
	

	//判断当前answer对象的关联对象是否通过，关联对象为空则返回false
	public boolean getRefAnswerPassed() {
		CourseTaskBase ct=this.getCourseTask().getRefTask();
		if(ct!=null) {
			Optional<CourseTaskAnswerBase> cbase=getCourseMemberAnswer().getCourseTaskAnswerBaseList().stream().filter(x->x.getCourseTask().equals(ct)).findFirst();
			if(cbase.isPresent()) {
				return cbase.get().isPass();
			}
		}
		return false;
	}

	public float getRefAnswerScore() {
		
		return 0f;
	}
	public String getAssessScoreToString() {
		//找出关联项
		CourseTaskBase ct=this.getCourseTask().getRefTask();
		if(ct!=null) {
			Optional<CourseTaskAnswerBase> cbase=getCourseMemberAnswer().getCourseTaskAnswerBaseList().stream().filter(x->x.getCourseTask().equals(ct)).findFirst();
			if(cbase.isPresent()) {
				//获取关联项答案分数
				return cbase.get().getTaskScore();
			}
		}
		return this.getTaskScore();
	}

	public String getTaskScore() {
		
		return "";
	}

	public JSONObject getJSONData() {
		
		JSONObject obj=new JSONObject();
		
		return obj;
	}

	
}
