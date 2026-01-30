package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;

import net.bytebuddy.asm.Advice.This;

/**题库权限项
 * @author liyiwei
 * 2021-12-03
 */
@Entity 
@Table
public class Authority_Question_Repo {

	public Authority_Question_Repo() {
		
		setCreateTime(new Timestamp(System.currentTimeMillis()));
		setWorkouts(new HashSet<Quarters>());
	}
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "uuid")
	private String id;
	
	@Version
	private int version; 
	
	@ManyToOne
	private Department department;
	
	@ManyToOne
	private CommTree questionRepo;

	//职位详情类workItem 组合职位
	@ManyToMany(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
	@JoinTable(name="repo_quarters",joinColumns={@JoinColumn(name="repoId")},inverseJoinColumns ={@JoinColumn(name="quartersId")})
	private Set<Quarters> workouts;
	
	@ManyToOne
	private Employee creator;
	
	@Column
	private String path;//封面

	@Column
	private Timestamp createTime;
	
	@Column
	private Boolean extended;//是否向下递归

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public Department getDepartment() {
		return department;
	}

	public void setDepartment(Department department) {
		this.department = department;
	}

	public CommTree getQuestionRepo() {
		return questionRepo;
	}
	public void setQuestionRepo(CommTree questionRepo) {
		this.questionRepo = questionRepo;
	}

	public Set<Quarters> getWorkouts() {
		return workouts;
	}

	public void setWorkouts(Set<Quarters> workouts) {
		this.workouts = workouts;
	}

	public Employee getCreator() {
		return creator;
	}

	public void setCreator(Employee creator) {
		this.creator = creator;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public Boolean getExtended() {
		return extended;
	}

	public void setExtended(Boolean extended) {
		this.extended = extended;
	}

	public JSONObject getJSONObject() {
		JSONObject json=new JSONObject();
		json.put("id", this.getId());
		JSONObject repo=new JSONObject();
		repo.put("id", this.getQuestionRepo().getId());
		repo.put("name", this.getQuestionRepo().getName());
		json.put("currentRepo", repo);
		json.put("name", this.getQuestionRepo().getName());
		json.put("depart",this.getDepartment().getName());
		json.put("isExtend", this.getExtended());
		json.put("creator", this.getCreator().getName());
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
		json.put("currentQuarts",qj);
		json.put("did", this.getDepartment().getId());
		return json;
	}
	
	
}
