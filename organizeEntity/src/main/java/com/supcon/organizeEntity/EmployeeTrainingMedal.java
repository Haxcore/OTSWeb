package com.supcon.organizeEntity;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
 
/**
 * 人员获得的勋章
 * @author chenzhuo
 * @date 2023年10月08日
 */
@Entity
@Table
public class EmployeeTrainingMedal  extends EmployeeTrainingCert{
	
	public EmployeeTrainingMedal(){
		
	}

	// 关联的勋章
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="medalID")
	private TrainingMedal trainingMedal;

	public TrainingMedal getTrainingMedal() {
		return trainingMedal;
	}

	public void setTrainingMedal(TrainingMedal trainingMedal) {
		this.trainingMedal = trainingMedal;
	}
}
