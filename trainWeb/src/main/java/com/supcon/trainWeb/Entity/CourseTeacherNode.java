package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

import org.hibernate.annotations.GenericGenerator;

@Entity
public class CourseTeacherNode {

	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	private Lecturer lecturer;

	private Float classTime;

	private Timestamp teacherTime;

	@ManyToOne
	private CourseTaskOffline courseTaskOffline;

	public Timestamp getTeacherTime() {
		return teacherTime;
	}

	public void setTeacherTime(Timestamp teacherTime) {
		this.teacherTime = teacherTime;
	}

	public Lecturer getLecturer() {
		return lecturer;
	}

	public void setLecturer(Lecturer lecturer) {
		this.lecturer = lecturer;
	}

	public Float getClassTime() {
		return classTime;
	}

	public void setClassTime(Float classTime) {
		this.classTime = classTime;
	}

	public CourseTaskOffline getCourseTaskOffline() {
		return courseTaskOffline;
	}

	public void setCourseTaskOffline(CourseTaskOffline courseTaskOffline) {
		this.courseTaskOffline = courseTaskOffline;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

}
