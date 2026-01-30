package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.Set;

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
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class TrainHistoryReportItem {
	
	public TrainHistoryReportItem() {
		setHourTime(0f);
		setAssessScore(0f);
	}
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "employee_id")
	private Employee employee;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "trainBasic_id")
	private TrainBasic trainBasic;

	@Column
	private Double score;

	@Column
	private Long useTime;

	@Column
	private Timestamp endtime;

	// 课程：courseId，考试、问卷：answerId
	// 作用：报表中快速查看详情
	@Column
	private String targetId;
	
	@Column
	private String parentId;
	
	@Column 
	private String process;
	
	@Column 
	private int type;
	
	@Column
	private Boolean completeCheck;
	
	//考核分数
	@Column(nullable = true)
	private Float assessScore;
	
	//课时
	@Column(nullable = true)
	private Float hourTime; 
	
	//关联的Answerid
	private String answerid;
	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "historyid")
	private Set<TrainRecordSync> childs;
	
	/**
	 * 部门路径--部门可能被删除或者改名，保留原始记录
	 */
	@Lob
	@Column
	private String dep_path;
	
 
	/*来源对象信息，JSON格式
	 * {
	 * sourceType:来源类型,0:课程,1:考试,2:问卷,3:学习项目,4:技能培训
	 * sourceId:来源id,来源对象,可能是课程，考试，问卷，学习项目，技能培训的id
	 * sourceName:来源对象名称
	 * sourceCode:来源对象编码
	 * }
	 */
	@Column
	private String sourceFromJSONStr;
	
	
	public String getDep_path() {
		return dep_path;
	}

	public void setDep_path(String dep_path) {
		this.dep_path = dep_path;
	}
	/**
	 * 部门编码--部门可能被删除或者改名，保留原始记录
	 */
	@Lob
	@Column
	private String dep_code;
	
	public String getDep_code() {
		return dep_code;
	}

	public void setDep_code(String dep_code) {
		this.dep_code = dep_code;
	}
	/**
	 * 培训状态
	 */
	@Column
	private Boolean train_state;
	
	public Boolean getTrain_state() {
		return train_state!=null?train_state:true;
	}

	public void setTrain_state(Boolean train_state) {
		this.train_state = train_state;
	}
	
	/**
	 * 考试次数
	 */
	@Column
	private Integer e_times;
	
	/**
	 * 成绩--指代考试成绩、取最后一次考试成绩
	 */
	@Column
	private String e_result;
	
	/**
	 * 备注
	 */
	@Column
	private String remark;
	
	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}
	
	public String getE_result() {
		return e_result;
	}

	public void setE_result(String e_result) {
		this.e_result = e_result;
	}
	
	public Integer getE_times() {
		return e_times!=null?e_times:0;
	}

	public void setE_times(Integer e_times) {
		this.e_times = e_times;
	}
	
	public Set<TrainRecordSync> getChilds() {
		return childs;
	}

	public void setChilds(Set<TrainRecordSync> childs) {
		this.childs = childs;
	}

	public String getAnswerid() {
		return answerid;
	}

	public void setAnswerid(String answerid) {
		this.answerid = answerid;
	}

	public Boolean getCompleteCheck() {
		return completeCheck == null ? false : completeCheck;
	}

	public Float getAssessScore() {
		return assessScore!=null?assessScore:0f;
	}

	public void setAssessScore(Float assessScore) {
		this.assessScore = assessScore;
	}

	public Float getHourTime() {
		return hourTime!=null?hourTime:0f;
	}

	public void setHourTime(Float hourTime) {
		this.hourTime = hourTime;
	}

	public void setCompleteCheck(Boolean completeCheck) {
		this.completeCheck = completeCheck;
	}


	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}


	public Employee getEmployee() {
		return employee;
	}


	public void setEmployee(Employee employee) {
		this.employee = employee;
	}


	public TrainBasic getTrainBasic() {
		return trainBasic;
	}


	public void setTrainBasic(TrainBasic trainBasic) {
		this.trainBasic = trainBasic;
	}


	public Double getScore() {
		return score;
	}


	public void setScore(Double score) {
		this.score = score;
	}


	public Long getUseTime() {
		return useTime;
	}


	public void setUseTime(Long useTime) {
		this.useTime = useTime;
	}


	public Timestamp getEndtime() {
		return endtime;
	}


	public void setEndtime(Timestamp endtime) {
		this.endtime = endtime;
	}


	public String getTargetId() {
		return targetId;
	}


	public void setTargetId(String targetId) {
		this.targetId = targetId;
	}


	public String getParentId() {
		return parentId;
	}


	public void setParentId(String parentId) {
		this.parentId = parentId;
	}

	public int getType() {
		return type;
	}


	public void setType(int type) {
		this.type = type;
	}

	public String getProcess() {
		return process;
	}


	public void setProcess(String process) {
		this.process = process;
	}
	

	public String getSourceFromJSONStr() {
		return sourceFromJSONStr;
	}

	public void setSourceFromJSONStr(String sourceFromJSONStr) {
		this.sourceFromJSONStr = sourceFromJSONStr;
	}

	public boolean update(Session session, BaseDaoNoGenericsImp dao) {
		
		boolean res=trainBasic.updateTrainHistory(this, employee);
		
		if(res) {
			Set<TrainRecordSync> syncs=trainBasic.updateChilds(this, employee);
			for (TrainRecordSync trainRecordSync : syncs) {
				dao.saveOrUpdate(session,trainRecordSync);
			}
			this.setChilds(syncs);
		}
		dao.saveOrUpdate(session,this);
		return res;
	}

	public Set<TrainRecordSync> updateChilds() {
		
		return trainBasic.updateChilds(this, employee);
	}
}