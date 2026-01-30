package com.supcon.trainWeb.Entity.InductionEntity;

import java.sql.Timestamp;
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
import com.supcon.organizeEntity.WorkOutItem;
import com.supcon.trainWeb.Entity.Course;

/**就职培训、上岗培训-自动分配与通知参加下一次培训
 * @author liyiwei
 *
 */
@Entity 
@Table
public class InductionTraining {

	public InductionTraining() {
		super();
	}
	@Id
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@Column
	private String name;
	//培训内容
	@OneToOne(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name="courseid")
	private Course course;
	
//	@OneToMany(fetch=FetchType.LAZY)
//	private Set<Course> historyCourse;
	
	//培训等级-1级 2级 3级
	@Column
	private int level;
	
	//绑定的部门--若职位集合属性不为空则绑定职位三级培训
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="depid")
	private Department department;
	
	//职位详情类workItem 组合职位
	@ManyToMany(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinTable(name="induction_quarters",joinColumns={@JoinColumn(name="inductionId")},inverseJoinColumns ={@JoinColumn(name="quartersId")})
	private Set<Quarters> workouts;
	
	//通过人员
	@OneToMany(fetch = FetchType.LAZY,cascade = CascadeType.ALL)
	@JoinColumn(name="inductId")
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

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	public int getLevel() {
		return level;
	}

	public void setLevel(int level) {
		this.level = level;
	}

	public Department getDepartment() {
		return department;
	}

	public void setDepartment(Department department) {
		this.department = department;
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
	public Set<Quarters> getWorkouts() {
		return workouts;
	}

	public void setWorkouts(Set<Quarters> workouts) {
		this.workouts = workouts;
	}

	public JSONObject getJSONData() {
		JSONObject e=new JSONObject();
		e.put("id", id);
		e.put("createTime",createDate);
		e.put("liveDate",liveDate);
		e.put("level",level);
		e.put("name",name);
		e.put("profile",profile);
		e.put("content",course!=null?course.getName():null);
		e.put("contentId",course!=null?course.getId():null);
		e.put("public",this.getPublicState());
		if(getWorkouts().size()>0) {
			JSONArray ws=new JSONArray();
			for (Quarters qs : getWorkouts()) {
				ws.add(qs.getName());
			}
			e.put("workouts",ws);
		}
		return e;
	}

	public void removeCredit(Employee emp) {
			for (InductionCredit ic : credits) {
				if(ic.getEmployee().equals(emp)&&!ic.getAbandoned()) {
					ic.setAbandoned(true);
				}
			}
	}
	
}
