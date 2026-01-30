package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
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
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;

import org.hibernate.annotations.GenericGenerator;

import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Organize;
import com.supcon.trainWeb.Entity.enumClass.ExaminationState_enum;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainMemberType_Enum;

@Entity
public class ExaminationMember extends MemberBasic {
	  
	@Override
	public MemberBasic getCopy() {
		ExaminationMember mem = new ExaminationMember();
		
		mem.copyBasic(this);
		
		
		 
		return mem;
	}
	
	
	@ManyToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY )
	@JoinColumn(name="examination_id")
	private Examination examination;
	
	 
	
	private Timestamp addTime;
	
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name="examinationMember_id")
	@OrderColumn(name = "examinationReportIndex")
	private List<ExaminationReport> examinationReport;
	
	@Column
	ExaminationState_enum exminationState;
	
	@Column
	TrainMemberType_Enum memberType;
	
	 
	
	public List<ExaminationReport> getExaminationReport() {
		return examinationReport;
	}
	public void setExaminationReport(List<ExaminationReport> examinationReport) {
		this.examinationReport = examinationReport;
	}
	public TrainMemberType_Enum getMemberType() {
		return memberType;
	}
	public void setMemberType(TrainMemberType_Enum memberType) {
		this.memberType = memberType;
	}
	public ExaminationState_enum getExminationState() {
		return exminationState;
	}
	public void setExminationState(ExaminationState_enum exminationState) {
		this.exminationState = exminationState;
	}
	/*public List<ExaminationReport> getExaminationReport() {
		return examinationReport;
	}
	public void setExaminationReport(List<ExaminationReport> examinationReport) {
		this.examinationReport = examinationReport;
	}*/
	public Timestamp getAddTime() {
		return addTime;
	}

	public void setAddTime(Timestamp addTime) {
		this.addTime = addTime;
	}
	 
	public Examination getExamination() {
		return examination;
	}
	public void setExamination(Examination examination) {
		this.examination = examination;
	}
	 
	@Override
	public ExaminationMember clone() throws CloneNotSupportedException {
		ExaminationMember e=(ExaminationMember)super.clone();
		return e;
	}
	public Double getCurrentScore() {
		if(this.getEmployee()!=null) {
			List<ExaminationReport> e_Report=new ArrayList<>();//examination.getExaminationReportList().stream().filter(e->e.getEmployee()!=null&&e.getEmployee().equals(employee)).collect(Collectors.toList());
			for (ExaminationReport e:examination.getExaminationReportList()) {
				if(e.getEmployee()!=null&&e.getEmployee().equals(getEmployee())&& !e.getExaminationPaper().getTaskEnum().equals(Task_Enum.EXERCISE) && e.isMarkingState()){
					e_Report.add(e);
				}
			}
			if(e_Report.size()!=0) {
				return e_Report.get(e_Report.size() -1).getNowScore();
			}
		}
		return 0d;
	}
	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setExamination((Examination)trainbasic);
	}
}
