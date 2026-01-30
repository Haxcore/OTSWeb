package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.LecturerLevel;
import com.supcon.organizeEntity.LecturerProfessionalType;
import com.supcon.trainWeb.Entity.enumClass.LecturerType_Enum;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
/**讲师
 * @author liyiwei
 * 	
 */
@Entity
public class Lecturer {
	@Id
	private String id;
	private String name;
	private String specility;
	private String remarks;
	private String workCode;//工号
	@ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinTable(name = "institution_lecture", joinColumns = {@JoinColumn(name = "institution_id") }, inverseJoinColumns = { @JoinColumn(name = "lecture_id") })//指定中间表生成名称和字段名称
	private TrainInstitution inistitution;
	@OneToOne
    @JoinColumn(name="innerID")
	private Employee innerLecturer;
	private LecturerType_Enum lecturerType;
	
	@ManyToMany( fetch = FetchType.LAZY,mappedBy="lecturerList")
	private List<Course> courseList;	
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="courseTeacher_id")
	private Set<CourseTeacherNode> courseTeacherNodes;
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="lecturer")
	@OrderColumn(name="lecturer_index") 
	private Set<CourseTeachingComment> courseTeachingComment;

	// 专业类型
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lecturerProfessionalType")
	private LecturerProfessionalType lecturerProfessionalType;

	// 讲师级别
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lecturerLevel")
	private LecturerLevel lecturerLevel;
	
	
	public Set<CourseTeacherNode> getCourseTeacherNode() {
		return courseTeacherNodes;
	}
	public void setCourseTeacherNode(Set<CourseTeacherNode> courseTeacherNodes) {
		this.courseTeacherNodes = courseTeacherNodes;
	}
	public List<Course> getCourseList() {
		return courseList;
	}
	public void setCourseList(List<Course> courseList) {
		this.courseList = courseList;
	}
	public LecturerType_Enum getLecturerType() {
		return lecturerType;
	}
	public void setLecturerType(LecturerType_Enum lecturerType) {
		this.lecturerType = lecturerType;
	}
	public Employee getInnerLecturer() {
		return innerLecturer;
	}
	public void setInnerLecturer(Employee innerLecturer) {
		this.innerLecturer = innerLecturer;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		if(lecturerType ==LecturerType_Enum.InternalLecturer )
		{
			return innerLecturer.getName();
		}
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getSpecility() {
		return specility;
	}
	public void setSpecility(String specility) {
		this.specility = specility;
	}
	public String getRemarks() {
		return remarks;
	}
	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}
	public TrainInstitution getInistitution() {
		return inistitution;
	}
	public void setInistitution(TrainInstitution inistitution) {
		this.inistitution = inistitution;
	}
	public Set<CourseTeachingComment> getCourseTeachingComment() {
		return courseTeachingComment;
	}
	public void setCourseTeachingComment(Set<CourseTeachingComment> courseTeachingComment) {
		this.courseTeachingComment = courseTeachingComment;
	}

	public LecturerProfessionalType getLecturerProfessionalType() {
		return lecturerProfessionalType;
	}

	public void setLecturerProfessionalType(LecturerProfessionalType lecturerProfessionalType) {
		this.lecturerProfessionalType = lecturerProfessionalType;
	}

	public LecturerLevel getLecturerLevel() {
		return lecturerLevel;
	}

	public void setLecturerLevel(LecturerLevel lecturerLevel) {
		this.lecturerLevel = lecturerLevel;
	}

	public String getWorkCode() {
		if(lecturerType ==LecturerType_Enum.InternalLecturer )
		{
			return StringUtils.isNotBlank(innerLecturer.getCode()) ? innerLecturer.getCode() : "";
		}
		return workCode;
	}
	public void setWorkCode(String workCode) {
		this.workCode = workCode;
	}
	public  Lecturer() {
		setCourseList(new ArrayList<Course>());
	}
	public String getAlias(){
		
		return name;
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
		Lecturer other = (Lecturer) obj;
		 return	 (id.equals(other.getId())); 
	}
	
	public String lecturerInfoDetail() {

		JSONObject detail = new JSONObject();
		detail.put("name", this.getName());
		detail.put("code", this.getWorkCode());
		if(lecturerType ==LecturerType_Enum.InternalLecturer )
		{
			detail.put("clerkCode", this.getInnerLecturer().getClerkcode());
			detail.put("type", "inner");			
		}else {
			detail.put("clerkCode", "");
			detail.put("type", "outter");
		}

		return detail.toJSONString();
	}
	
}

