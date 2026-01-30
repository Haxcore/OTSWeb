package com.supcon.trainWeb.Entity;



import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;

@Entity
@Table
public class TrainRecordSync extends TrainHistoryReportItem{


	/**
	 * 任务名称
	 */
	@Column
	private String name;
	
	/**
	 * 培训类型
	 */
	@Column
	private CourseTaskType_enum train_type;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public CourseTaskType_enum getTrain_type() {
		return train_type;
	}

	public void setTrain_type(CourseTaskType_enum train_type) {
		this.train_type = train_type;
	}

	
}
