package com.supcon.trainWeb.Entity.trainProjectEntity;

import java.util.Set;

import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.TrainSpace;

/**
 * 培训实施通知
 */
public class TrainProject_Execute {
	
	//关联培训项目
	private TrainProject trainProject;
	
	//培训场地
	private TrainSpace trainSpace;
	
	//培训讲师
	private Lecturer lecturer;
	
	//开始时间
	private long startTime;
	
	//结束时间
	private long endTime;
	
	//课时记录（后续修改不变化）
	private float classTime;
	
	//培训通知成员
	Set<Employee> emps;

	public TrainProject getTrainProject() {
		return trainProject;
	}

	public void setTrainProject(TrainProject trainProject) {
		this.trainProject = trainProject;
	}

	public TrainSpace getTrainSpace() {
		return trainSpace;
	}

	public void setTrainSpace(TrainSpace trainSpace) {
		this.trainSpace = trainSpace;
	}

	public Lecturer getLecturer() {
		return lecturer;
	}

	public void setLecturer(Lecturer lecturer) {
		this.lecturer = lecturer;
	}
}
