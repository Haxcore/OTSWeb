package com.supcon.trainWeb.Entity;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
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
import javax.persistence.Table;
import javax.persistence.Transient;

import com.supcon.organizeEntity.Employee;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.trainWeb.Entity.enumClass.PanoramicTrainAnswer_enum;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;

/**
 * 节点对象
 * @author lijiaxin
 * @date 2023年1月4日
 *
 */
@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class PanoNode  implements Cloneable  {

	// 创建Logger实例
    private static final Logger logger = LoggerFactory.getLogger(PanoNode.class);
	
	// 信息点id
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	// 坐标
	@Column
	private double positionX;
	
	@Column
	private double positionY;
	
	@Column
	private double positionZ;
	
	// 指向坐标
	@Column
	private Double directPositionX;
	
	@Column
	private Double directPositionY;
	
	@Column
	private Double directPositionZ;
	
	// 文字坐标
	@Column
	private Double textPositionX;
	
	@Column
	private Double textPositionY;
	
	@Column
	private Double textPositionZ;
	
	// 标题
	@Column
	private String title;
	
	// 步骤提示
	@Column
	private String tip;
	
	// 步骤序号
	@Column
	private String step;
	
	// 视频地址
	@Column
	private String videoSrc;
	
	// 要删除的视频
	@Transient
	private String deleteVideoSrc;
	
	// 视频完成浏览时间
	@Column
	private Double videoBrowseTime;
	
	// 图片
	@Column
	@Lob
	private String imgArray;
	
	// 要删除的文档
	@Transient
	private String deleteImgArray;
	
	// 文档完成浏览时间
	@Column
	private Double imgBrowseTime;
	
	// 创建时间
	@Column
	private Date createTime;
	
	// 试题
	@Column
	@Lob
	private String examination;
	
	// 合格率
	@Column
	private Double passRate;
	
	// 是否补考
	@Column
	private Boolean retakeExam;
	
	// 补考次数
	@Column
	private Integer examNum;
	
	// 是否允许查看答案
	@Column
	private Boolean checkPermission;
	
	// 阀门
	@Column
	private String valve;
	
	// 开关阀状态
	@Column
	private Boolean valveState;
	
	// 控制阀流量
	@Column
	private Double flowRate;
	
	// 入口类型
	@Column
	private String entryType;
	
	// 依赖的场景
	@ManyToOne(fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
	@JoinColumn(name = "dependSceneId")
	private PanoScene panoScene;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public double getPositionX() {
		return positionX;
	}

	public void setPositionX(double positionX) {
		this.positionX = positionX;
	}

	public double getPositionY() {
		return positionY;
	}

	public void setPositionY(double positionY) {
		this.positionY = positionY;
	}

	public double getPositionZ() {
		return positionZ;
	}

	public void setPositionZ(double positionZ) {
		this.positionZ = positionZ;
	}

	public Double getDirectPositionX() {
		return directPositionX;
	}

	public void setDirectPositionX(Double directPositionX) {
		this.directPositionX = directPositionX;
	}

	public Double getDirectPositionY() {
		return directPositionY;
	}

	public void setDirectPositionY(Double directPositionY) {
		this.directPositionY = directPositionY;
	}

	public Double getDirectPositionZ() {
		return directPositionZ;
	}

	public void setDirectPositionZ(Double directPositionZ) {
		this.directPositionZ = directPositionZ;
	}

	public Double getTextPositionX() {
		return textPositionX;
	}

	public void setTextPositionX(Double textPositionX) {
		this.textPositionX = textPositionX;
	}

	public Double getTextPositionY() {
		return textPositionY;
	}

	public void setTextPositionY(Double textPositionY) {
		this.textPositionY = textPositionY;
	}

	public Double getTextPositionZ() {
		return textPositionZ;
	}

	public void setTextPositionZ(Double textPositionZ) {
		this.textPositionZ = textPositionZ;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getTip() {
		return tip;
	}

	public void setTip(String tip) {
		this.tip = tip;
	}

	public String getStep() {
		return step;
	}

	public void setStep(String step) {
		this.step = step;
	}
	
	public String getVideoSrc() {
		return videoSrc;
	}

	public void setVideoSrc(String videoSrc) {
		this.videoSrc = videoSrc;
	}

	public String getDeleteVideoSrc() {
		return deleteVideoSrc;
	}

	public void setDeleteVideoSrc(String deleteVideoSrc) {
		this.deleteVideoSrc = deleteVideoSrc;
	}

	public Double getVideoBrowseTime() {
		return videoBrowseTime != null ? videoBrowseTime : 0;
	}

	public void setVideoBrowseTime(Double videoBrowseTime) {
		this.videoBrowseTime = videoBrowseTime;
	}

	public String getImgArray() {		
		return imgArray;
	}
	
	public void setImgArray(String imgArray) {
		this.imgArray = imgArray;
	}

	public Double getImgBrowseTime() {
		return imgBrowseTime != null ? imgBrowseTime : 0 ;
	}

	public String getDeleteImgArray() {
		return deleteImgArray;
	}

	public void setDeleteImgArray(String deleteImgArray) {
		this.deleteImgArray = deleteImgArray;
	}

	public void setImgBrowseTime(Double imgBrowseTime) {
		this.imgBrowseTime = imgBrowseTime;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getExamination() {
		return examination;
	}

	public void setExamination(String examination) {
		this.examination = examination;
	}

	public Double getPassRate() {
		return passRate;
	}

	public void setPassRate(Double passRate) {
		this.passRate = passRate;
	}

	public Boolean getRetakeExam() {
		return retakeExam;
	}

	public void setRetakeExam(Boolean retakeExam) {
		this.retakeExam = retakeExam;
	}

	public Integer getExamNum() {
		return examNum != null ? examNum : 0;
	}

	public void setExamNum(Integer examNum) {
		this.examNum = examNum;
	}

	public Boolean getCheckPermission() {
		return checkPermission;
	}

	public void setCheckPermission(Boolean checkPermission) {
		this.checkPermission = checkPermission;
	}

	public String getValve() {
		return valve;
	}

	public void setValve(String valve) {
		this.valve = valve;
	}

	public Boolean getValveState() {
		return valveState;
	}

	public void setValveState(Boolean valveState) {
		this.valveState = valveState;
	}

	public Double getFlowRate() {
		return flowRate;
	}

	public void setFlowRate(Double flowRate) {
		this.flowRate = flowRate;
	}
	
	public String getEntryType() {
		return entryType;
	}

	public void setEntryType(String entryType) {
		this.entryType = entryType;
	}

	public PanoScene getPanoScene() {
		return panoScene;
	}

	public void setPanoScene(PanoScene panoScene) {
		this.panoScene = panoScene;
	}

	public PanoNode clone(Session session, BaseDaoNoGenerics dao) throws Exception {
		
		PanoNode node =(PanoNode) super.clone();
		node.setId(UUID.randomUUID().toString());
		
		node.setPanoScene(null);
		//视频路径
//		if(node.getVideoSrc() != null && !node.getVideoSrc().trim().isEmpty()){
//			//复制图像文件，防止两个对象共用一个文件
//			String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(node.getVideoSrc()));
//			if(!newPath.isEmpty()){
//				node.setVideoSrc(newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/"));
//				
//				File file = new File(newPath);
//				DistributionBaseMgr.upload(file, node.getVideoSrc());
//			}else{
//				node.setVideoSrc(null);
//			}
//		}
		
		/*JSONArray docArr= new JSONArray();
		
		if( node.getImgArray() != null) {
			docArr =  node.getImgArrList();
		}
		
		JSONArray copyDocArr= new JSONArray();
		for(int index =0 ;index < docArr.size() ;index ++ ) {
			String filePath =docArr.get(index).toString();

			//图片路径
			if(StringUtils.isNotBlank(filePath)){
				//复制图像文件，防止两个对象共用一个文件
				
				int lastNameIndex =filePath.lastIndexOf("\\") != -1 ? filePath.lastIndexOf("\\") : filePath.lastIndexOf("/");
				
				String fileName = "";
				String fileSuffix = "";
				
				if( lastNameIndex != -1) {
					fileName = filePath.substring(lastNameIndex+1);
					String fileNameTemp = fileName;
					fileSuffix ="";
					int  flasSuffixIndex =fileNameTemp.lastIndexOf(".");
					if ( flasSuffixIndex != -1) {
						fileName = fileNameTemp.substring(0 , flasSuffixIndex);
						fileSuffix= fileNameTemp.substring(flasSuffixIndex);
					}
					
				}
				
				// 重新设置文件名为 UUID，以确保唯一
				String uuidFileName=fileName + UUID.randomUUID() + fileSuffix;			
 				
				try {
					String newPath=CommonHelper.copyFileInSameDir(DistributionBaseMgr.download(filePath),uuidFileName);
					if(!newPath.isEmpty()){
						String docPath=newPath.replace(DistributionBaseMgr.download("").getPath(), "").replaceAll("\\\\", "/");
						
						node.setImgArray(docPath);
						File file = new File(newPath);
						
						JSONArray imgArr=node.getImgArrList();
						for(int i =0 ;i<imgArr.size();i++) {
							String strImg= imgArr.getString(i);
							if(StringUtils.isNotBlank(strImg)) {
								DistributionBaseMgr.upload(file, strImg);
							}
						}
						copyDocArr.add(docPath);
					} 
				} catch (Exception e) {
					
					logger.error("PanoNode Clone path："+filePath+"||"+uuidFileName);
				}
				
			}
		}
		
		node.setImgArray(copyDocArr.toString());*/
		
//		node.setCreateTime(CommonHelper.getDate( new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss"));
		
 		//复制题目
		JSONArray questionArr= !StringUtils.isBlank(node.getExamination()) ? JSONArray.parseArray(node.getExamination()) : new JSONArray() ;
		
		JSONArray newQuestionArr = new JSONArray();
		
		for(int index= 0 ; index< questionArr.size() ; index ++ ) {

			JSONObject jsonObject = questionArr.getJSONObject(index);
			String id = jsonObject.getString("id");

			if(StringUtils.isBlank(id)) {
				continue;
			}
			Question question= dao.findById(session, id, Question.class);
			if(question  != null) {
				Question copyQuestion =question.cloneQuestion(session, dao, true);
				copyQuestion.setQuestionType_Enum(QuestionType_Enum.general);
				if(question.getCloneSourceId() != null && !question.getCloneSourceId().isEmpty()) {
					copyQuestion.setCloneSourceId(question.getCloneSourceId());
				}
				dao.save(session,copyQuestion);

				JSONObject questionObj =new JSONObject();
				questionObj=copyQuestion.getJsonData();
 				newQuestionArr.add(questionObj);
			}			
		}
		node.setExamination(newQuestionArr.toJSONString());
		
		dao.save(session, node);
		
 		return node;
	}

	public void deleteAllRef(BaseDaoNoGenericsImp dao, Session oSession) {
		//删除节点所有关联的回答
		List<PanoramicTrainAnswer>  pList= dao.findByHQL(oSession,"Select distinct E from PanoramicTrainAnswer as E  where E.panoNode.id = \'"+this.getId()+"\' ", PanoramicTrainAnswer.class);
		if(pList != null) {
			for(PanoramicTrainAnswer answer : pList) {
				answer.setPanoNode(null);
				answer.setEmployee(null);
				answer.setPanoramicTrain(null);
				dao.delete(oSession,answer);
			}
		}

		//删除题目
		JSONArray questionArr= !StringUtils.isBlank(this.getExamination()) ? JSONArray.parseArray(this.getExamination()) : new JSONArray() ;
		for(int index= 0 ; index< questionArr.size() ; index ++ ) {

			JSONObject jsonObject = questionArr.getJSONObject(index);
			String id = jsonObject.getString("id");

			if(StringUtils.isBlank(id)) {
				continue;
			}
			Question question= dao.findById(oSession, id, Question.class);
			if(question  != null) {
// 				question.forceDelete(oSession,dao);
 				dao.delete(oSession,question);
			}			
		}
		
		
		this.getPanoScene().getPanoNodes().remove(this);
		dao.update(oSession,this.getPanoScene());
		dao.delete(oSession,this);
	}
	
	
	public JSONArray getImgArrList(){
		if (StringUtils.isBlank(this.getImgArray())) {
			return new JSONArray();
		}
//        String strip = org.apache.commons.lang3.StringUtils.strip(this.getImgArray(), "[]");
//        if(strip.isEmpty()) {
//        	return new JSONArray();
//        }
        JSONArray newList = CommonHelper.isJsonArray(this.getImgArray())? JSONArray.parseArray(this.getImgArray()) : new JSONArray()  ;
        return newList;
	}

	// 该节点某人是否完成
	public boolean isComplete(BaseDaoNoGenerics dao, Employee employee) {
		int taskNum = 0;
		if (StringUtils.isNotBlank(this.getVideoSrc())) {
			taskNum++;
		}
		JSONArray imgAry = JSONArray.parseArray(this.getImgArray());
		if (!imgAry.isEmpty()) {
			taskNum++;
		}
		JSONArray examinationAry = JSONArray.parseArray(this.getExamination());
		if (!examinationAry.isEmpty()) {
			taskNum++;
		}
		List<PanoramicTrainAnswer> panoramicTrainAnswerList = dao.findByHQL(
				"from PanoramicTrainAnswer as E where E.panoNode.id = \'" + this.getId() + "\' and E.employee.id = \'" + employee.getId() + "\'", PanoramicTrainAnswer.class);
		if (panoramicTrainAnswerList.size() < taskNum) {
			return false;
		}
		// 答案记录与培训方式数量相等只需判断考试是否通过
		for (PanoramicTrainAnswer panoramicTrainAnswer : panoramicTrainAnswerList) {
			if (panoramicTrainAnswer.getAnswerType().equals("ExamAnswer") && !this.isOverExam(panoramicTrainAnswer.getHistory())) {
				return false;
			}
		}

		return true;
	}
	
	public boolean isCompleted(List<PanoramicTrainAnswer> panoramicTrainAnswerList) {
//		boolean completed = true;
		// 当前节点答案的集合
		List<PanoramicTrainAnswer> answers = panoramicTrainAnswerList.stream().filter(c -> c.getPanoNode() != null && c.getPanoNode().getId().equals(this.getId())).collect(Collectors.toList());
		
		boolean hasVideoTask = StringUtils.isNotBlank(this.getVideoSrc());
		boolean hasDocTask = false;
		JSONArray nodeImgArr = this.getImgArrList();
		for(int i = 0; i < nodeImgArr.size(); i++) {
			String imgStr = nodeImgArr.getString(i);
			if(StringUtils.isNotBlank(imgStr)) {
				hasDocTask = true;
				break;
			}
		}
		boolean hasExamTask = StringUtils.isNotBlank(this.getExamination()) && JSONArray.parseArray(this.getExamination()).size() > 0;
		
		List<PanoramicTrainAnswer> videoAnswers = answers.stream().filter(c -> c.getAnswerType().equals(PanoramicTrainAnswer_enum.VideoAnswer.toString())).
				collect(Collectors.toList());
		if (hasVideoTask && videoAnswers.size() == 0) {
			return false;
		}
		
		List<PanoramicTrainAnswer> docAnswers = answers.stream().filter(c -> c.getAnswerType().equals(PanoramicTrainAnswer_enum.DocumentAnswer.toString())).
				collect(Collectors.toList());
		if (hasDocTask && docAnswers.size() == 0) {
			return false;
		}
		
		List<PanoramicTrainAnswer> examAnswers = answers.stream().filter(c -> c.getAnswerType().equals(PanoramicTrainAnswer_enum.ExamAnswer.toString())).
				collect(Collectors.toList());
		if (hasExamTask) {
			if (examAnswers.size() == 0) {
				return false;
			}
		}
		
		return true;
	}
	
	/**
	 * 节点考试通过情况
	 * @param history
	 * @return
	 */
	public Boolean isOverExam(String history) {
		if (StringUtils.isBlank(history)) {
			return null;
		}
		boolean flag = false;
		JSONArray answers = JSONArray.parseArray(history);
		if (answers.size() > 0) {
			for (int i = 0; i < answers.size(); i++) {
				JSONArray answer = answers.getJSONArray(i);
				double myScore = 0d;    // 得分
				double totalScore = 0d;    // 总分
				double passScore = 0d;    // 及格分
				for (int j = 0; j < answer.size(); j++) {
					JSONObject jsonObject = answer.getJSONObject(j);
					myScore += jsonObject.get("myscore") != null && StringUtils.isNotBlank(jsonObject.get("myscore").toString()) ? jsonObject.getDouble("myscore") : 0d;
					totalScore += jsonObject.get("score") != null && StringUtils.isNotBlank(jsonObject.get("score").toString()) ? jsonObject.getDouble("score") : 0d;
				}
				passScore = this.getPassRate() != null ? totalScore * (this.getPassRate() / 100) : 0d;
				if (myScore >= passScore) {
					flag = true;
					break;
				}
			}
		}
		
		return flag;
	}
	
	public JSONObject toJSONObjectString(BaseDaoNoGenericsImp dao, String employeeId) {
		JSONObject paJsonObject =new JSONObject();
		
		paJsonObject.put("examination", this.getExamination());
		paJsonObject.put("passRate", this.getPassRate());
		paJsonObject.put("retakeExam", this.getRetakeExam());
		paJsonObject.put("examNum", this.getExamNum());
		paJsonObject.put("checkPermission", this.getCheckPermission() != null ? this.getCheckPermission() : false);
		paJsonObject.put("id", this.getId());
		paJsonObject.put("imgArray", this.getImgArray());
		paJsonObject.put("imgBrowseTime", this.getImgBrowseTime());
		paJsonObject.put("step", this.getStep());
		paJsonObject.put("tip", this.getTip());
		paJsonObject.put("title", this.getTitle());		
		paJsonObject.put("valve", this.getValve());
		paJsonObject.put("valveState", this.getValveState());
		paJsonObject.put("flowRate", this.getFlowRate());
		paJsonObject.put("entryType", this.getEntryType());
		paJsonObject.put("videoBrowseTime", this.getVideoBrowseTime());
		paJsonObject.put("videoSrc", this.getVideoSrc());
		paJsonObject.put("createTime", this.getCreateTime());
		paJsonObject.put("positionX", this.getPositionX());
		paJsonObject.put("positionY", this.getPositionY());
		paJsonObject.put("positionZ", this.getPositionZ());
		paJsonObject.put("directPositionX", this.getDirectPositionX());
		paJsonObject.put("directPositionY", this.getDirectPositionY());
		paJsonObject.put("directPositionZ", this.getDirectPositionZ());
		paJsonObject.put("textPositionX", this.getTextPositionX());
		paJsonObject.put("textPositionY", this.getTextPositionY());
		paJsonObject.put("textPositionZ", this.getTextPositionZ());
		List<String> filterList = new ArrayList<String>();
		if (StringUtils.isNotBlank(employeeId)) {
			filterList.add("E.employee.id = \'" + employeeId + "\'");
		} else {
			filterList.add("E.employee.id = \'" + GlobalInfo.getUserInfo() + "\'");
		}
		filterList.add("E.panoNode.id = \'" + this.getId() + "\'");
		List<PanoramicTrainAnswer> panoramicTrainAnswerList = dao.findByHQL("from PanoramicTrainAnswer as E" + TableHelper.buildfilter(filterList, true), PanoramicTrainAnswer.class);
		paJsonObject.put("state", this.isCompleted(panoramicTrainAnswerList));
		paJsonObject.put("isOverExam", true);
		String history = "";
		for (PanoramicTrainAnswer answer : panoramicTrainAnswerList) {
			if (answer.getAnswerType().equals(PanoramicTrainAnswer_enum.ExamAnswer.toString())) {
				history = answer.getHistory();
				paJsonObject.put("isOverExam", this.isOverExam(history) == null ? false : this.isOverExam(history));
			}
		}

		return paJsonObject;
	}

	
	public void update(PanoNode panoNode) {
		
		return;
	}
	
	//判断是否为场景入口
	public boolean isEntry() {
		if(StringUtils.isNotBlank( this.getEntryType()) && StringUtils.isNotBlank( this.getValve())) {
			return true;
		}
		return false;
	}
	
	
}
