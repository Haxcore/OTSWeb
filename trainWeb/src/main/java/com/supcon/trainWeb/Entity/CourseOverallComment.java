package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.organizeEntity.Employee;

//课程多维度评价
@Entity
@Table
public class CourseOverallComment implements Cloneable{
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;
	 
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	 
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果 
		return id.hashCode();
	}
	
	//评价时间
	@Column 
	private Timestamp createtime;
	
	public CourseOverallComment()
	{
		 
		setId(UUID.randomUUID().toString());
	 
		setCreatetime(new Timestamp(System.currentTimeMillis()));
		
		setTaskContentCommentSet(new HashSet<TaskContentComment>());
		
		setCourseTeachingCommentSet(new HashSet<CourseTeachingComment>());
	}

	public void getJsonData(JSONObject temp)
	{
		temp.put("id",  getId());
		temp.put("creater",  getEmployee() == null ?"": getEmployee().getName());
		temp.put("createrId",  getEmployee() == null ?"": getEmployee().getId());
		temp.put("createtime", getCreatetime() == null?"":  getCreatetime().toString());
		
		temp.put("hasLecturers", this.getCourse().hasLecturers());
		
		JSONArray taskConentItems = new JSONArray();
		double sumTaskContent=0;
		double baseTaskContent =1;
		for(TaskContentComment comment: this.getTaskContentCommentSet()){
			
	        JSONObject object=new JSONObject();
	        comment.getJsonData(object);
			taskConentItems.add(object);
			sumTaskContent +=object.getDoubleValue("avgTaskContentRateSum");
			baseTaskContent =object.getDoubleValue("avgTaskContentRateBase");
		}	
		temp.put("taskConentItems", taskConentItems);
		//计算课程内容的评分
		double  avgTaskConentItems =this.getTaskContentCommentSet() != null &&  this.getTaskContentCommentSet().size()> 0? sumTaskContent/(baseTaskContent *this.getTaskContentCommentSet().size()) : 0 ;
		temp.put("avgTaskConentItems", Double.parseDouble((String.format("%.1f", avgTaskConentItems))));
		
		
		JSONArray teachConentItems = new JSONArray();
		double sumTeacherContent=0;
		double baseTeacherContent =1;
		for(CourseTeachingComment comment: this.getCourseTeachingCommentSet()){
			
	        JSONObject object=new JSONObject();
	        comment.getJsonData(object);
	        teachConentItems.add(object);
	        sumTeacherContent +=object.getDoubleValue("avgTeacherRateSum");
	        baseTeacherContent =object.getDoubleValue("avgTeacherRateBase");
	        
		}	
		temp.put("teachConentItems", teachConentItems);
		//计算讲师评价的评分
		double  avgTeachConentItems =this.getCourseTeachingCommentSet() != null &&  this.getCourseTeachingCommentSet().size()> 0? sumTeacherContent/(baseTeacherContent *this.getCourseTeachingCommentSet().size()) : 0 ;
		temp.put("avgTeachConentItems", Double.parseDouble((String.format("%.1f", avgTeachConentItems))));
		
		temp.put("arrangeRate", getArrangeRate());
		temp.put("serviceRate", getServiceRate());
		temp.put("materialsRate", getMaterialsRate());
		temp.put("siteFacilityRate", getSiteFacilityRate());
		temp.put("teachOrganizationRate", getTeachOrganizationRate());
		temp.put("helpfulnessRate", getHelpfulnessRate());
		temp.put("strictRate", getStrictRate());
		temp.put("recommendabilityRate", getRecommendabilityRate());
		
		
		//计算加权评分
		JSONObject  courseFilterEvaluateCfgMap= CommonHelper.getCourseFilterEvaluateCfgMap().getJSONObject("management");
				
		double rationality =1;
		double service =1;
		double complete =1;
		double facilities =1;
		double organization =1;
		double help =1;
		double strictness =1;
		double recommentdability =1;

		if(courseFilterEvaluateCfgMap.get("rationality") != null) {
			rationality = courseFilterEvaluateCfgMap.getDoubleValue("rationality");
		}

		if(courseFilterEvaluateCfgMap.get("service") != null) {
			service = courseFilterEvaluateCfgMap.getDoubleValue("service");
		}

		if(courseFilterEvaluateCfgMap.get("complete") != null) {
			complete = courseFilterEvaluateCfgMap.getDoubleValue("complete");
		}
		
		if(courseFilterEvaluateCfgMap.get("facilities") != null) {
			facilities = courseFilterEvaluateCfgMap.getDoubleValue("facilities");
		}

		if(courseFilterEvaluateCfgMap.get("organization") != null) {
			organization = courseFilterEvaluateCfgMap.getDoubleValue("organization");
		}
		

		if(courseFilterEvaluateCfgMap.get("help") != null) {
			help = courseFilterEvaluateCfgMap.getDoubleValue("help");
		}
		
		if(courseFilterEvaluateCfgMap.get("strictness") != null) {
			strictness = courseFilterEvaluateCfgMap.getDoubleValue("strictness");
		}

		if(courseFilterEvaluateCfgMap.get("recommentdability") != null) {
			recommentdability = courseFilterEvaluateCfgMap.getDoubleValue("recommentdability");
		}

		double sum=getArrangeRate()*rationality+getServiceRate()*service+getMaterialsRate()*complete + getSiteFacilityRate()*facilities + getTeachOrganizationRate() *organization+
				getHelpfulnessRate()*help + getStrictRate()*strictness + getRecommendabilityRate() *recommentdability;
		double base =rationality + service+ complete + facilities +organization+ help + strictness +recommentdability;
		double avgTrainItems=sum/base;
		temp.put("avgManageRateSum",  sum);
		temp.put("avgManageRateBase",  base);
  		temp.put("avgManageRate", Double.parseDouble((String.format("%.1f", avgTrainItems))));

		
		//计算综合得分	
		 
		JSONObject  courseContentMap= CommonHelper.getCourseFilterEvaluateCfgMap().getJSONObject("courseContent");
		double courseContentWeight =1;
		if(courseContentMap.get("weight") != null) {
			courseContentWeight = courseContentMap.getDoubleValue("weight");
		}
		
		JSONObject  teacherContentMap= CommonHelper.getCourseFilterEvaluateCfgMap().getJSONObject("teacher");
		double teacherContentWeight =1;
		if(teacherContentMap.get("weight") != null) {
			teacherContentWeight = teacherContentMap.getDoubleValue("weight");
		}
		
		JSONObject  managementMap= CommonHelper.getCourseFilterEvaluateCfgMap().getJSONObject("management");
		double managementWeight =1;
		if(managementMap.get("weight") != null) {
			managementWeight = managementMap.getDoubleValue("weight");
		}
		
		
		
		double sumOver=avgTaskConentItems*courseContentWeight + avgTrainItems*managementWeight ;
		
		if(this.getCourse().hasLecturers()) {
			 sumOver += avgTeachConentItems*teacherContentWeight ;
		}
		
		
		double baseOver =courseContentWeight+ managementWeight;
		
		if(this.getCourse().hasLecturers()) {
			baseOver += teacherContentWeight;
		}
		
		
		double avgOver=sumOver/baseOver;
		temp.put("avgOverSum",  sumOver);
		temp.put("avgOverBase",  baseOver);
   		temp.put("avgOverRate", Double.parseDouble((String.format("%.1f", avgOver))));

		
		temp.put("impressionContent", getImpressionContent());
		temp.put("suggestionsContent", getSuggestionsContent());
		
	}
	
	@Version
	private int version; 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		CourseOverallComment other = (CourseOverallComment) obj;
		 return	 (id.equals(other.getId())); 
	}
    
	//评价用户
	@ManyToOne(fetch = FetchType.LAZY )
    @JoinColumn(name="employee")
	private Employee employee;
	
	//所属课程
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="ownercourse_comment")
	private  Course  course;	
	
	//任务内容评价
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="task_comment_id")
	@OrderColumn(name="task_comment_index") 
	private Set<TaskContentComment> taskContentCommentSet;
	
	//任课讲师评价
	@OneToMany(cascade = CascadeType.ALL,  fetch=FetchType.LAZY )
	@JoinColumn(name="teach_comment_id")
	@OrderColumn(name="teach_comment_Index") 
	private Set<CourseTeachingComment> CourseTeachingCommentSet;
	

	//课程安排合理评分
	@Column
	private Double  arrangeRate;

	//服务热情周到评分
	@Column
	private Double serviceRate;

	//培训资料齐全评分
	@Column
	private Double materialsRate;

	//培训场地设施良好评分
	@Column
	private Double siteFacilityRate;

	//教学组织严密评分
	@Column
	private Double teachOrganizationRate;

	//培训对今后工作有帮助评分
	@Column
	private Double helpfulnessRate;

	//对学员管理严格评分
	@Column
	private Double strictRate;

	//我愿将此培训推荐给别人评分
	@Column
	private Double recommendabilityRate;
	
	//印象评价
 	@Lob
 	private String impressionContent;

 	//培训建议
 	@Lob
 	private String suggestionsContent;

	public int getVersion() {
		return version;
	}
	public void setVersion(int version) {
		this.version = version;
	}

	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}

	public Employee getEmployee() {
		return employee;
	}
	public void setEmployee(Employee employee) {
		this.employee = employee;
	}

	public String  getCreatetime() {
		try {
			return CommonHelper.formatTimestampToDate(this.createtime,"yyyy-MM-dd HH:mm:ss");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		};
		return "";
	}
	
	public void setCreatetime(Timestamp createtime) {
		this.createtime = createtime;
	}	
	
	public Set<TaskContentComment> getTaskContentCommentSet() {
		return taskContentCommentSet;
	}
	public void setTaskContentCommentSet(Set<TaskContentComment> taskContentCommentSet) {
		this.taskContentCommentSet = taskContentCommentSet;
	}
	public Set<CourseTeachingComment> getCourseTeachingCommentSet() {
		return CourseTeachingCommentSet;
	}
	public void setCourseTeachingCommentSet(Set<CourseTeachingComment> courseTeachingCommentSet) {
		CourseTeachingCommentSet = courseTeachingCommentSet;
	}
	public String getImpressionContent() {
		return impressionContent;
	}
	public void setImpressionContent(String impressionContent) {
		this.impressionContent = impressionContent;
	}
	public String getSuggestionsContent() {
		return suggestionsContent;
	}
	public void setSuggestionsContent(String suggestionsContent) {
		this.suggestionsContent = suggestionsContent;
	}	
	
	public Double getArrangeRate() {
		return arrangeRate;
	}
	public void setArrangeRate(Double arrangeRate) {
		this.arrangeRate = arrangeRate;
	}
	public Double getServiceRate() {
		return serviceRate;
	}
	public void setServiceRate(Double serviceRate) {
		this.serviceRate = serviceRate;
	}
	public Double getMaterialsRate() {
		return materialsRate;
	}
	public void setMaterialsRate(Double materialsRate) {
		this.materialsRate = materialsRate;
	}
	public Double getSiteFacilityRate() {
		return siteFacilityRate;
	}
	public void setSiteFacilityRate(Double siteFacilityRate) {
		this.siteFacilityRate = siteFacilityRate;
	}
	public Double getTeachOrganizationRate() {
		return teachOrganizationRate;
	}
	public void setTeachOrganizationRate(Double teachOrganizationRate) {
		this.teachOrganizationRate = teachOrganizationRate;
	}
	public Double getHelpfulnessRate() {
		return helpfulnessRate;
	}
	public void setHelpfulnessRate(Double helpfulnessRate) {
		this.helpfulnessRate = helpfulnessRate;
	}
	public Double getStrictRate() {
		return strictRate;
	}
	public void setStrictRate(Double strictRate) {
		this.strictRate = strictRate;
	}
	public Double getRecommendabilityRate() {
		return recommendabilityRate;
	}
	public void setRecommendabilityRate(Double recommendabilityRate) {
		this.recommendabilityRate = recommendabilityRate;
	}
	@Override
	public CourseOverallComment clone() throws CloneNotSupportedException {
		CourseOverallComment courseTaskMark=(CourseOverallComment)super.clone();
		courseTaskMark.setTaskContentCommentSet(new HashSet<TaskContentComment>());
		courseTaskMark.setCourseTeachingCommentSet(new HashSet<CourseTeachingComment>());
		return courseTaskMark;
	}
	
}
