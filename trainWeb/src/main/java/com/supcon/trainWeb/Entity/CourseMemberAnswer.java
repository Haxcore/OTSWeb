package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;

import net.bytebuddy.asm.Advice.This;

@Entity
@Table
public class CourseMemberAnswer {
	public CourseMemberAnswer()
	{
		setId(UUID.randomUUID().toString());
		setCourseTaskAnswerBaseList(new HashSet<CourseTaskAnswerBase>());
		createtime = new Timestamp(System.currentTimeMillis());
		setValidate(true);
	}
	
	
	@Version
	private int version;
	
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
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseMemberAnswer other = (CourseMemberAnswer) obj;
		 return	 (id.equals(other.getId())); 
	}
	
	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public Set<CourseTaskAnswerBase> getCourseTaskAnswerBaseList() {
		return courseTaskAnswerBaseList;
	}
	public void setCourseTaskAnswerBaseList(HashSet<CourseTaskAnswerBase> courseTaskAnswerBaseList) {
		this.courseTaskAnswerBaseList = courseTaskAnswerBaseList;
	}

	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}

	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employeeID")
	private Employee employee;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CourseMemberAnswer")
	private Set<CourseTaskAnswerBase>  courseTaskAnswerBaseList;

	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="CourseID")
	private Course course;
	
	@Column 
	private Timestamp createtime;
	
	@Column 
	private Timestamp lastupdateTime;
	
	@Column
	private Boolean validate;
	
	public Boolean getValidate() {
		return validate!=null?validate:true;
	}
	public void setValidate(Boolean validate) {
		this.validate = validate;
	}
	public void updateLastUpdateTime() {
		
	 
		lastupdateTime = new Timestamp(System.currentTimeMillis());
	}
	public Timestamp getCreatetime() {
		return createtime;
	}
	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}
	public CourseTaskAnswerBase getAnswerBase(String taskId) {		
		//答案按时间降序排序
		Comparator<CourseTaskAnswerBase> qComparator=null;
		Function<CourseTaskAnswerBase, Timestamp> function=CourseTaskAnswerBase::getOverTime;
		qComparator=Comparator.comparing(function);
		List<CourseTaskAnswerBase>	csAnswerBase = 	this.getCourseTaskAnswerBaseList() != null ? this.getCourseTaskAnswerBaseList().stream().collect(Collectors.toList()) :
			new ArrayList<CourseTaskAnswerBase>();
		csAnswerBase.sort(qComparator.reversed());
		
		for (CourseTaskAnswerBase cs : csAnswerBase) {
			if(cs.getCourseTask().getId().equals(taskId)) {
				return cs;
			}
		}
		return null;
	}
	public int getUseTime() {
		// TODO Auto-generated method stub
		
		int useTime = 0;
		Set<CourseTaskAnswerBase> csAnswerBase=this.getCourseTaskAnswerBaseList();
		for (CourseTaskAnswerBase cs : csAnswerBase) {

			useTime += cs.getUseTime();
		}
		return useTime;
	}
	public Long subUseTime() {
		// TODO Auto-generated method stub
		Long useTimes=0l;
		for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBaseList) {
			
			useTimes+=courseTaskAnswerBase.getUseTime();
		}
		return useTimes;
	}
	//计算学员学分
	public boolean isCompleteCredit() {
		//完成课程即获取学分条件--所有考试及格以及所有课程任务都完成
		List<CourseTaskBase> task=this.getCourse().getCourseTaskBaseList();
		
		boolean isComplete=true;
		
		for (CourseTaskBase courseTaskBase : task) {
			
			if(courseTaskBase==null) {
				continue;
			}
			
			if(!courseTaskBase.getMustDone())
			{
				continue;
			}
			CourseTaskAnswerBase courseTaskAnswerBase=getAnswerBase(courseTaskBase.getId());
			if(!(courseTaskAnswerBase!=null?courseTaskAnswerBase.isPass():false))
			{
				return false;	
			}
			 
		}
		
		//isComplete=this.getCourse().getProcess(employee)==100;
		return true;
	}
	public Timestamp getLastupdateTime() {
		return lastupdateTime;
	}
	public void setLastupdateTime(Timestamp lastupdateTime) {
		this.lastupdateTime = lastupdateTime;
	}
	//线下任务学时查询
	public Long offTimeCalcu() {
		Long offTime=0l;
		Set<CourseTaskAnswerBase> ctb = this.getCourseTaskAnswerBaseList().stream()
				.filter(x -> x.getCourseTask().getType().equals(CourseTaskType_enum.offlinetask.toString()))
				.collect(Collectors.toSet());
		for (CourseTaskAnswerBase cb : ctb) {
			offTime+=cb.getUseTime();
		}
		return offTime;
	}
	//当前answer中所有课时
	public float getTotalHourTime() {
		
		float allTime=0;
		for (CourseTaskAnswerBase ct : courseTaskAnswerBaseList) {
			//非文档等类型不计算课时
			if(!this.getCourse().checkNeedCalcuTime(ct.getCourseTask())) {
				continue;
			}
			allTime+=ct.getCourseTask().getClassHour();
		}
		return allTime;
	}
	/**获取当前课程回答中的课时
	 * @param time
	 * @return
	 */
	public float getTaskHourTime(Timestamp begin,Timestamp end,CourseTaskType_enum type) {
		
		float allTime=0;
		for (CourseTaskAnswerBase ct : courseTaskAnswerBaseList) {
			//非文档等类型不计算课时
			if(!this.getCourse().checkNeedCalcuTime(ct.getCourseTask())) {
				continue;
			}
			if(type!=null&&ct.getCourseTask().getCourseTaskType()!=type) {
				continue;
			}
			//时间过滤
			if(begin!=null&&ct.getOverTime().before(begin)) {
				continue;
			}
			if(end!=null&&ct.getOverTime().after(end)) {
				continue;
			}
			allTime+=ct.getCourseTask().getClassHour();
		}
		return allTime;
	}
	/**获取总课时
	 * @param offlinetask 
	 * @param mtimeEnd 
	 * @param mtimeBegin 
	 * @return
	 */
	public float getTaskHourTime() {
		
		return getTaskHourTime(null,null,null);
	}
	/**根据时间获取课时
	 * @param time 时间戳
	 * @return
	 */
	public float getTaskHourTime(Timestamp begin,Timestamp end) {
		
		return getTaskHourTime(begin,end,null);
	}
	/**根据类型获取课时
	 * @param type 课程类型  CourseTaskType_enum
	 * @return
	 */
	public float getTaskHourTime(CourseTaskType_enum type) {
		
		return getTaskHourTime(null,null,type);
	}
}
