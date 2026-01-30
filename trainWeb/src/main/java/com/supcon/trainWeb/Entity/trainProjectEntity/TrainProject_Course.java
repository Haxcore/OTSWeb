package com.supcon.trainWeb.Entity.trainProjectEntity;

import java.util.Set;

import com.supcon.trainWeb.Entity.Course;

/**
 * 培训项目课程类
 */
public class TrainProject_Course extends Course{

	/**
	 * 培训教材
	 */
	private Set<TrainProject_Textbook> textbooks;

	public Set<TrainProject_Textbook> getTextbooks() {
		return textbooks;
	}

	public void setTextbooks(Set<TrainProject_Textbook> textbooks) {
		this.textbooks = textbooks;
	}
}
