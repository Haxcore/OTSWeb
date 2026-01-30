package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.beust.jcommander.Strings;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import org.apache.maven.shared.utils.StringUtils;
import org.hibernate.Session;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 全景实训
 * @author lijiaxin
 * @date 2023年2月14日
 *
 */
@Entity
@Table
public class PanoramicTrain   extends TrainBasic implements Cloneable{
	
	// 名称
	@Column
	private String name;
	
	// 编码
	@Column
	private String code;
	
	// 备注
	@Column
	private String remark;
	
	// 类别
//	@ManyToOne(fetch = FetchType.LAZY )
//    @JoinColumn(name="typeid")
//	private CommTree type;
	
	// 创建人
//	@Column
//	private String createBy;
	
	//用户
	@ManyToOne(fetch=FetchType.LAZY)
	@JoinColumn(name="userId")
	private Employee creater;
	
	
//	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone="GMT+8")
	// 创建时间
	@Column
	private Date createTime;
	
	// 更新时间
	@Column
	private Date updateTime;
	
	// 场景集合
	@OneToMany(fetch = FetchType.LAZY, targetEntity = PanoScene.class)
	@JoinColumn(name="dependTrainId")
	private List<PanoScene> panoScenes;
	
	// 旧图片排序数组
	@Transient
	private String sceneSortArray;
	
	// 新图片排序数组
	@Transient
	private List<Integer> fileSortArray;
	
	// 关联的课程任务
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "panocourseid")
	private Course course;
	
	//发布状态
	@Column
	private	TrainState state;
	
	//是否独立模块
	@Column
	private	Boolean isPart;
	
	//开启现场站模式
	@Column( nullable = true)
	private	Boolean siteStation;
	
	//复制原始的id
	@Column
	private String  sourceId;
	
	public Boolean getSiteStation() {
		return siteStation;
	}

	public void setSiteStation(Boolean siteStation) {
		this.siteStation = siteStation;
	}

	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name="panoramicTrainid")
	private Set<CourseTaskPano> courseTaskPanoSet;  
	
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getRemark() {
		return remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

//	public CommTree getType() {
//		return type;
//	}
//
//	public void setType(CommTree type) {
//		this.type = type;
//	}

	public String getCreateBy() {
		return this.getCreater() != null  ?   this.getCreater().getName() : "";
	}
//
//	public void setCreateBy(String createBy) {
//		this.createBy = createBy;
//	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public List<PanoScene> getPanoScenes() {
		return panoScenes;
	}

	public void setPanoScenes(List<PanoScene> panoScenes) {
		this.panoScenes = panoScenes;
	}
	
	public PanoramicTrain () {
		setPanoScenes(new ArrayList<PanoScene>());
		setCourseTaskPanoSet(new HashSet<CourseTaskPano>());
	}
	
	public String getSceneSortArray() {
		return sceneSortArray;
	}

	public void setSceneSortArray(String sceneSortArray) {
		this.sceneSortArray = sceneSortArray;
	}

	public List<Integer> getFileSortArray() {
		return fileSortArray;
	}

	public void setFileSortArray(List<Integer> fileSortArray) {
		this.fileSortArray = fileSortArray;
	}

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}
	
	public TrainState getState() {
		return state;
	}

	public void setState(TrainState state) {
		this.state = state;
	}
	
	public Set<CourseTaskPano> getCourseTaskPanoSet() {
		return courseTaskPanoSet;
	}

	public void setCourseTaskPanoSet(Set<CourseTaskPano> courseTaskPanoSet) {
		this.courseTaskPanoSet = courseTaskPanoSet;
	}

	public Employee getCreater() {
		return creater;
	}

	public void setCreater(Employee creater) {
		this.creater = creater;
	}

	@Override
	public void setPubState(boolean _publiState) {
		
		super.setPubState(_publiState);
		this.autoNormalization();
		setState(_publiState?TrainState.publish:TrainState.nopublish);
	}
	@Override
	public boolean getPubState() {
		
		return getState() != null ?  getState().equals(TrainState.publish) : false ;
	}
	
	public Boolean getIsPart() {
		return isPart;
	}

	public void setIsPart(Boolean isPart) {
		this.isPart = isPart;
	}
	
	public String getSourceId() {
		return sourceId;
	}

	public void setSourceId(String sourceId) {
		this.sourceId = sourceId;
	}


	@Override
	public void Update(HttpServletRequest request,MultipartFile fromFile, BaseDaoNoGenericsImp dao) {
		PanoramicTrain	questionnaire = this;

		questionnaire.setName(request.getParameter("name"));

		questionnaire.setRemark(request.getParameter("remark"));

		String fromType=request.getParameter("type");
		if(fromType != null && fromType.equals("fromCourse")) {
			questionnaire.setIsPart(true);
		}

		if (request.getParameter("starttime") != null) {
			try {
				questionnaire.setStartTimeTamp(CommonHelper.PaserToTimestammp((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
			}
		}
		if (request.getParameter("endtime") != null) {
			try {
				questionnaire.setEndTimeTamp(CommonHelper.PaserToTimestammp((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {}

		}
	}	
	
	public PanoramicTrain clone(Session session,BaseDaoNoGenerics dao) throws Exception {

		PanoramicTrain panoramicTrain  = (PanoramicTrain) super.clone();
		
		if(this.getSourceId() != null) {
			panoramicTrain.setSourceId(this.getSourceId());
		}else {
			panoramicTrain.setSourceId(this.getId());
		}
		
		panoramicTrain.setId(UUID.randomUUID().toString());
		panoramicTrain.setCourse(null);
		panoramicTrain.setCourseMemberList(new ArrayList<MemberBasic>());
		panoramicTrain.setCreater(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));
		panoramicTrain.setPanoScenes(new ArrayList<PanoScene>());
		panoramicTrain.setHandlers(new HashSet<Employee>());

		//记录原始的PanoScene的id和对应的新PanoScene的id集合
		Map<String,String> souceEntryPanoMap= new HashMap<String,String>();

		for(PanoScene scene :this.getPanoScenes()) {			
			PanoScene cpoy_scene= scene.clone(session,dao);
			panoramicTrain.getPanoScenes().add(cpoy_scene);
			souceEntryPanoMap.put( cpoy_scene.getSourceId(),cpoy_scene.getId());

		}
		panoramicTrain.setCourseTaskPanoSet(new HashSet<CourseTaskPano>());
		panoramicTrain.setState(TrainState.nopublish);
		panoramicTrain.setCode(GlobleCodeMsg.getInstance().getMaxPanoTrainStr(dao,session));
		panoramicTrain.setCreateTime(new java.util.Date());
		panoramicTrain.setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		panoramicTrain.setCertSet(new HashSet<TrainingCert>());
		panoramicTrain.setMedalSet(new HashSet<TrainingMedal>());

		for(PanoScene scene :panoramicTrain.getPanoScenes()) {
			List<PanoNode> nPanoNodeList= scene.getPanoNodes();

			for(PanoNode nNode : nPanoNodeList) {
				Set<String>  keys=souceEntryPanoMap.keySet();
				if(nNode.isEntry() &&  keys.contains(nNode.getValve())) {
					PanoScene nPanoScene =dao.findById(session,souceEntryPanoMap.get(nNode.getValve()) , PanoScene.class);
					nNode.setValve(nPanoScene.getId());
//					dao.update(session, nNode);
				}
			}

		}
		
		//复制证书和勋章
		if(this.getCertSet() != null){
			for(TrainingCert cert : this.getCertSet()){
				panoramicTrain.getCertSet().add(cert);
			}
		}
		if(this.getMedalSet() != null){
			for(TrainingMedal medal : this.getMedalSet()){
				panoramicTrain.getMedalSet().add(medal);
			}
		}
		
		return panoramicTrain;
	}

	public void deleteAllRef(BaseDaoNoGenericsImp dao, Session oSession) {
		// 先删除实训下所有场景
		List<PanoScene> panoScenes = this.getPanoScenes();
		if(panoScenes != null) {
			for(int k= panoScenes.size() - 1 ; k>= 0; k--) {
				PanoScene panoScene = panoScenes.get(k);
				panoScene.deleteAllRef(dao,oSession);
			} 
			panoScenes.clear();
		}
		
		// 删除实训关联的PANOTRAINREPOSITORY
		String hql = "Select distinct E from PanoTrainRepository as E where  E.panoramicTrain = \'" + this.getId() + "\'";
		List<PanoTrainRepository> panoTrainRepositoryList = dao.findByHQL(oSession, hql, PanoTrainRepository.class);
		if (panoTrainRepositoryList != null) {
			for (PanoTrainRepository panoTrainRepository : panoTrainRepositoryList) {
				panoTrainRepository.setEmployee(null);
				panoTrainRepository.setPanoramicTrain(null);
				// 源文件存在即删除
				if (panoTrainRepository.getImgServerPath() != null && !panoTrainRepository.getImgServerPath().isEmpty()) {
					File sourceFile = new File(DistributionBaseMgr.download("").getPath(), panoTrainRepository.getImgServerPath());
					if (sourceFile.exists()) {
						sourceFile.delete();
					}
				}
				dao.delete(oSession, panoTrainRepository);
			}
		}
		
		if(this.getCourseTaskPanoSet() != null) {
			
			for(CourseTaskPano courseTaskPano : this.getCourseTaskPanoSet()) {
				courseTaskPano.setPanoramicTrain(null);
				dao.update(oSession,courseTaskPano);
			}
		}

		
		
		// 再删除实训
		if(this.getCourse() != null) {
			this.getCourse().getPanoramicTrainSet().remove(this);
			dao.update(oSession,this.getCourse());
		}
		
		//删除节点所有关联的回答
		List<PanoramicTrainAnswer>  pList= dao.findByHQL(oSession,"Select distinct E from PanoramicTrainAnswer as E  where E.panoramicTrain.id = \'"+this.getId()+"\' ", PanoramicTrainAnswer.class);
		if(pList != null) {
			for(PanoramicTrainAnswer answer : pList) {
				answer.setPanoNode(null);
				answer.setEmployee(null);
				answer.setPanoramicTrain(null);
				dao.delete(oSession,answer);
			}
		}
		
		dao.delete(oSession,this);
	}

	// 步骤数量
	public int totalNodes() {
		int total = 0;
		for (PanoScene panoScene : this.getPanoScenes()) {
			for (PanoNode panoNode : panoScene.getPanoNodes()) {
				if (panoNode != null) {
					total++;
				}
			}
		}

		return total;
	}
	
	public boolean panoTrainCompleted(BaseDaoNoGenericsImp dao, String eid) {
		boolean completed = true;
		
		Employee employee = dao.findById(eid, Employee.class);
//		PanoramicTrain panoramicTrain = dao.findById(this.getId(), PanoramicTrain.class);
		
		List<PanoNodeEmployeeState> pStateList = dao.findByHQL("from PanoNodeEmployeeState as E where E.employeeId = \'" + eid + "\' and E.panoTrainId = \'" + this.getId() + "\'", PanoNodeEmployeeState.class);
		
		if(pStateList != null && pStateList.size() > 0) {
			return true;
		}
		
		List<PanoScene> panoSceneList = this.getPanoScenes();
		List<PanoNode> panoNodeList = new ArrayList<>();    // 实训下所有的节点集合
		for (PanoScene panoScene : panoSceneList) {
			List<PanoNode> panoSet = panoScene.getPanoNodes();
			List<PanoNode> panoNodes = panoSet != null ? panoSet.stream().filter(c -> Strings.isStringEmpty(c.getValve())).collect(Collectors.toList()) : new ArrayList<PanoNode>();    // 过滤掉阀门
			panoNodeList.addAll(panoNodes);
		}
		
		List<String> filterList = new ArrayList<>();
		filterList.add("E.employee.id = \'" + employee.getId() + "\'");
		filterList.add("E.panoramicTrain.id = \'" + this.getId() + "\'");
		List<PanoramicTrainAnswer> panoramicTrainAnswerList = dao.findByHQL("from PanoramicTrainAnswer as E" + TableHelper.buildfilter(filterList, true), PanoramicTrainAnswer.class);
		
		for (PanoNode panoNode : panoNodeList) {
			boolean result = panoNode.isCompleted(panoramicTrainAnswerList);
			if(!result) {
				completed = false;
				break;
			}
		}
//		if (completed) {
//			PanoNodeEmployeeState panoNodeEmployeeState =new PanoNodeEmployeeState();
//			panoNodeEmployeeState.setEmployeeId(eid);
//			panoNodeEmployeeState.setPanoTrainId(this.getId());
//			dao.save(panoNodeEmployeeState);
//		}
		
		return completed;
	}
	
	//判断当前培训是否可发布
	public boolean canPublish(JSONArray temp) {
		
	    boolean can = true;
		List<PanoScene> panoSceneList = this.getPanoScenes();
		List<PanoNode> panoNodeList = new ArrayList<>();    // 实训下所有的节点集合
		
		if(panoSceneList == null || panoSceneList.size() == 0) {
			temp.add(LangHelper.getMessage("x_0200"));
			return false;
		}
		
		for (PanoScene panoScene : panoSceneList) {
			List<PanoNode> panoSet =panoScene.getPanoNodes();
			List<PanoNode> panoNodes = panoSet != null ? panoSet.stream().filter(c->Strings.isStringEmpty(c.getValve())).collect(Collectors.toList()) : new ArrayList<PanoNode>();
			panoNodeList.addAll(panoNodes);
		}
		
		if(panoNodeList == null || panoNodeList.size() == 0) {
			temp.add(LangHelper.getMessage("x_0201"));
			return false;
		}
		
		String errDesc ="";
		
		for (PanoNode panoNode : panoNodeList) {
  			
			boolean hasVideoTask = StringUtils.isNotBlank(panoNode.getVideoSrc());
			boolean hasDocTask = StringUtils.isNotBlank(panoNode.getImgArrList().toString()) && panoNode.getImgArrList().size() > 0;
			boolean hasExamTask = StringUtils.isNotBlank(panoNode.getExamination()) && JSONArray.parseArray(panoNode.getExamination()).size() > 0 ;
			
			if(!hasVideoTask && !hasDocTask && !hasExamTask ) {
				can=false;
				errDesc+= LangHelper.getMessage("x_0202") + panoNode.getPanoScene().getName() + LangHelper.getMessage("x_0203") + ":" + panoNode.getTitle()+",";
			}
	  }
		
		if(StringUtils.isNotBlank(errDesc)) {
			temp.add(LangHelper.getMessage("x_0204") + errDesc + LangHelper.getMessage("x_0205"));
		}
	
		return can;
	}
	
	public JSONObject toJSONObjectString(BaseDaoNoGenericsImp dao, String employeeId) {
		JSONObject paJsonObject = new JSONObject();
		
		paJsonObject.put("code", this.getCode());
		paJsonObject.put("createBy", this.getCreateBy());
		paJsonObject.put("isPart", this.getIsPart());
		paJsonObject.put("id", this.getId());
		paJsonObject.put("name", this.getName());
		paJsonObject.put("remark", this.getRemark());
		paJsonObject.put("sceneSortArray", this.getSceneSortArray());
		paJsonObject.put("createTime", this.getCreateTime());
		paJsonObject.put("fileSortArray", this.getFileSortArray() != null ? this.getFileSortArray().toString() :"");
		JSONArray array = new JSONArray();
		if(this.getPanoScenes() != null) {
			for(PanoScene panoScene : this.getPanoScenes()) {
				array.add(panoScene.toJSONObjectString(dao, employeeId));
			}
		}
		paJsonObject.put("panoScenes", array.toJSONString());
		paJsonObject.put("pubState", this.getPubState());
		paJsonObject.put("state", this.getState());
		paJsonObject.put("updateTime", this.getUpdateTime());
		paJsonObject.put("sourceId", this.getSourceId());
		
		return paJsonObject;
	}
	
}
