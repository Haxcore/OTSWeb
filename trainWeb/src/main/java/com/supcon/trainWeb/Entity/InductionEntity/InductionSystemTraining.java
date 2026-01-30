package com.supcon.trainWeb.Entity.InductionEntity;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import org.hibernate.annotations.GenericGenerator;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;
import com.supcon.trainWeb.Entity.TrainSystemNode;

import net.bytebuddy.asm.Advice.This;

/**培训体系内容类
 * @author liyiwei
 *
 */
@Entity 
@Table
public class InductionSystemTraining {

	public InductionSystemTraining() {
		super();
		historyTrainBasics=new HashSet<TrainBasic>();
	}
	@Id
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@ManyToOne(fetch=FetchType.LAZY )
    @JoinColumn(name="InductSystemNode_id" )
	private InductSystemNode owner;
	
	@Column
	private String name;
	//培训内容
	@OneToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name="trainid")
	private TrainBasic train;
	
	//培训内容类型
	@Column
	private Train_type type;

	//绑定的部门--若职位集合属性不为空则绑定职位三级培训
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name="inductionSystem_departs",joinColumns={@JoinColumn(name="inductionId")},inverseJoinColumns ={@JoinColumn(name="departsId")})
	private Set<Department> departments;
	
	//职位详情类workItem 组合职位
	@ManyToMany(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinTable(name="inductionSystem_quarters",joinColumns={@JoinColumn(name="inductionId")},inverseJoinColumns ={@JoinColumn(name="quartersId")})
	private Set<Quarters> workouts;
	
	//通过人员
	@OneToMany(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name="inductSystemId")
	private Set<InductionCredit> credits;
	
	@Column
	private Timestamp createDate;
	
	//有效期，过期需要重新培训 0为永久
	@Column 
	private int liveDate;
	
	@Column
	@Lob
	private String profile;
	
	@Column
	private Boolean publicState;
	
	@Column
	private Boolean extentFul;
	
	@ManyToOne
	private Employee creater;
	
	@Column
	private boolean deleteState;
	
	//设置是否转岗、转部门后失效
	@Column
	private Boolean expired;
	
	//复制或者新建
	@Column
	private Boolean copyOrCreate;
	
	//结案或激活
	@Column
	private Boolean deprecated;
	
	public Boolean getDeprecated() {
		return deprecated!=null?deprecated:false;
	}

	public void setDeprecated(Boolean deprecated) {
		this.deprecated = deprecated;
	}
	@OneToMany
	@JoinColumn(name="inductSystemId")
	private Set<TrainBasic> historyTrainBasics;
	
	public Set<TrainBasic> getHistoryTrainBasics() {
		return historyTrainBasics;
	}

	public void setHistoryTrainBasics(Set<TrainBasic> historyTrainBasics) {
		this.historyTrainBasics = historyTrainBasics;
	}

	public boolean getExpired() {
		return Optional.ofNullable(expired).map(x->x).orElse(false);
	}

	public void setExpired(boolean expired) {
		this.expired = expired;
	}

	public boolean getDeleteState() {
		return deleteState;
	}

	public void setDeleteState(boolean deleteState) {
		this.deleteState = deleteState;
	}

	public Employee getCreater() {
		return Optional.ofNullable(creater).map(u -> u).orElse(null);
	}

	public void setCreater(Employee creater) {
		this.creater = creater;
	}

	public Boolean getExtentFul() {
		return Optional.ofNullable(extentFul).map(u -> u).orElse(false);
	}

	public void setExtentFul(Boolean extentFul) {
		this.extentFul = extentFul;
	}

	public InductSystemNode getOwner() {
		return owner;
	}

	public void setOwner(InductSystemNode owner) {
		this.owner = owner;
	}

	public Boolean getPublicState() {
		return publicState!=null?publicState:false;
	}

	public void setPublicState(Boolean publicState) {
		this.publicState = publicState;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}


	public TrainBasic getTrain() {
		return train;
	}

	public void setTrain(TrainBasic train) {
		this.train = train;
	}

	public Train_type getType() {
		return type;
	}

	public void setType(Train_type type) {
		this.type = type;
	}

	public Set<Department> getDepartments() {
		return departments;
	}

	public void setDepartments(Set<Department> departments) {
		this.departments = departments;
	}

	public Set<Quarters> getWorkouts() {
		return workouts;
	}

	public void setWorkouts(Set<Quarters> workouts) {
		this.workouts = workouts;
	}

	public Set<InductionCredit> getCredits() {
		return credits;
	}

	public void setCredits(Set<InductionCredit> credits) {
		this.credits = credits;
	}

	public Timestamp getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}

	public int getLiveDate() {
		return liveDate;
	}

	public void setLiveDate(int liveDate) {
		this.liveDate = liveDate;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}
	
	public Boolean getCopyOrCreate() {
		return copyOrCreate;
	}

	public void setCopyOrCreate(Boolean copyOrCreate) {
		this.copyOrCreate = copyOrCreate;
	}

	public JSONObject getJSONData() {
		JSONObject e=new JSONObject();
		e.put("id", id);
		e.put("createTime",Instant.ofEpochMilli(createDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
		e.put("creater",getCreater().getName());
		e.put("liveDate",liveDate);
		e.put("name",name);
		e.put("profile",profile);
		e.put("public",this.getPublicState());
		e.put("type", this.getType());
		e.put("isExtend", this.getExtentFul());
		e.put("copyOrCreat",this.getCopyOrCreate()!=null?this.getCopyOrCreate():false);
		e.put("expired", this.getExpired());
		e.put("parent",this.getOwner()!=null?this.getOwner().getName():"");
		e.put("active",this.getDeprecated());
		JSONObject content=new JSONObject();
		if(this.getTrain()!=null) {
			content.put("contentValue", this.getTrain().getName());
			content.put("contentID", this.getTrain().getId());
			content.put("id", this.getTrain().getId());
			content.put("name", this.getTrain().getName());
			content.put("type", this.getTrain().getType().getName());
			content.put("typeid", this.getTrain().getType().getId());
			e.put("content", content);
		}
		if(getDepartments().size()>0) {
			JSONObject dj=new JSONObject();
			JSONArray ids=new JSONArray();
			JSONArray names=new JSONArray();
			for (Department depart : getDepartments()) {
				ids.add(depart.getId());
				names.add(depart.getName());
			}
			dj.put("ids", ids);
			dj.put("name", names);
			e.put("currentDepart",dj);
		}
		JSONObject qj=new JSONObject();
		JSONArray ids=new JSONArray();
		JSONArray names=new JSONArray();
		if(getWorkouts().size()>0) {
			for (Quarters qs : getWorkouts()) {
				ids.add(qs.getId());
				names.add(qs.getName());
			}
		}
		qj.put("ids", ids);
		qj.put("name", names);
		e.put("currentWork",qj);
		return e;
	}

	public void removeCredit(Employee emp) {
			for (InductionCredit ic : credits) {
				if(ic.getEmployee().equals(emp)&&!ic.getAbandoned()) {
					ic.setAbandoned(true);
				}
			}
	}

	public boolean contain(Employee emp) {
		Set<Department> departs=this.getDepartments();
		Set<Quarters> quarts=this.getWorkouts();
		//需要判断当前用户是否存在于以上集合中
		Department depart=emp.getDepartment();
		Quarters qts=emp.getQuarters();
		//向上递归是否包含在当前部门或当前部门子部门中
		Boolean isExtend=this.getExtentFul();//是否集继承父部门任务
		Boolean qContained=true;
		Boolean containted=departs.contains(depart);
		if(isExtend) {
			//会导致级联保存导致错误
			Set<Department> parents=depart.getParents(new HashSet<Department>());
			containted=departs.stream().anyMatch(x->parents.contains(x));
		}
		if(quarts.size()>0) {
			qContained=quarts.contains(qts);
		}
		return containted&&qContained;
	}
	public InductionCredit creatInductionCredit(Employee emp) {
	
		InductionCredit ic=new InductionCredit();
		TrainBasic trainbasic=this.getTrain();
		 //获取有效且最新的成绩记录
		 if(trainbasic.getRealType().equals(Train_type.course))
		 {
			 Course course =(Course) trainbasic;
			 CourseMemberAnswer answer =course.getAnswer(emp); 
			 
			ic.setScore( course.getAssessScore(answer));
			ic.setAnswerId(answer.getId());
			ic.setCourseHour(Float.valueOf(course.getCourseHour()));
		 }
		 if(trainbasic.getRealType().equals(Train_type.exam))
		 {
			 Examination exam = (Examination)trainbasic;
			 
			 ExaminationReport report = exam.lastExaminateReport(emp);
			 
			 if(report != null)
			 {
				 ic.setScore((float)report.getCurrentScore());
				 ic.setAnswerId(report.getId());
			 }
		 }
		 ic.setTrainName(trainbasic.getName());
		 
		 ic.setEmployee(emp);
		 ic.setOwner(this);
		 ic.setOverTime(new Timestamp(System.currentTimeMillis())); 
		 ic.setDepart(emp.getDepartment());
		 ic.setQuarter(emp.getQuarters());
		 ic.setTrainbasic(trainbasic);
		 ic.setLiveDate(this.getLiveDate());
		 ic.setExpired(this.getExpired());
		return ic;
	}

}
