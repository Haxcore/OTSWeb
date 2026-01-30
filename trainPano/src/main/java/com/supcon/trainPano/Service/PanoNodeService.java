package com.supcon.trainPano.Service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Dao.PanoNodeDao;
import com.supcon.trainWeb.Dao.PanoSceneDao;
import com.supcon.trainWeb.Dao.PanoramicTrainAnswerDao;
import com.supcon.trainWeb.Dao.PanoramicTrainDao;
import com.supcon.trainWeb.Dao.QuestionDao;
import com.supcon.trainWeb.Entity.PanoNode;
import com.supcon.trainWeb.Entity.PanoScene;
import com.supcon.trainWeb.Entity.PanoramicTrain;
import com.supcon.trainWeb.Entity.PanoramicTrainAnswer;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.enumClass.PanoramicTrainAnswer_enum;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Server.TrainWebServer;
import org.apache.maven.shared.utils.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 步骤信息service
 * @author lijiaxin
 * @date 2023年2月14日
 *
 */
@Service
public class PanoNodeService {

	@Autowired
	private PanoramicTrainDao panoramicTrainDao;
	@Autowired
	private PanoSceneDao panoSceneDao;
	@Autowired
	private PanoNodeDao panoNodeDao;
	@Autowired
	private PanoramicTrainAnswerDao panoramicTrainAnswerDao;
	@Autowired
	private QuestionDao questionDao;
	@Autowired
	private TrainWebServer trainWebServer;
	@Autowired
	private BaseDaoNoGenericsImp dao;
	@Autowired
	private DistributionBase distribute;
	
	private final Logger logger = LoggerFactory.getLogger(PanoNodeService.class);
	
	/**
	 * 新增节点
	 * @param panoNode
	 * @param id  场景id
	 * @param fromFile
	 * @param video
	 * @return
	 * @throws ParseException 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addNodeInfo(PanoNode panoNode, String id, MultipartFile[] fromFile, MultipartFile video) throws ParseException {
		if(StringUtils.isNotBlank(id) && panoSceneDao.findById(id) != null) {
			PanoScene panoScene = panoSceneDao.findById(id);
			panoNode.setPanoScene(panoScene);
		}
		panoNode.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
		if(fromFile != null && fromFile.length > 0) {
			JSONArray imageArray = new JSONArray();
			for(MultipartFile file : fromFile) {
				// 原始文件名
				String fileName = file.getOriginalFilename();
				// 文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String uuid = UUID.randomUUID().toString();
				String filePath = "/" + FileDirectory_Enum.panoramicNodePath + "/" + uuid + "__" + fileName.substring(0, fileName.lastIndexOf(".")) + fileSuffix;  // 相对路径
				try {
					// 写入到文件
					DistributionBaseMgr.upload(file, filePath);
					logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
					if (fileSuffix.equals(".pdf")) {
						imageArray.add(filePath);
					} else {
						int endIndex = fileName.length() - fileSuffix.length();
						String path = "/" + FileDirectory_Enum.panoramicNodePath + "/" + uuid + "/" + fileName.substring(0, endIndex) + ".pdf";
						distribute.wordToPdf(filePath, path);
						imageArray.add(path);
						logger.info(LangHelper.getMessage("x_0165") + "->" + path);
					}
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			panoNode.setImgArray(imageArray.toString());
		}
		if(video != null) {
			// 原始文件名
			String fileName = video.getOriginalFilename();
			// 文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			// 设置文件上传路径
			String filePath = "/" + FileDirectory_Enum.panoramicVideoPath + "/" + UUID.randomUUID().toString() + fileSuffix;  // 相对路径
			try {
				// 写入到文件
				DistributionBaseMgr.upload(video, filePath);
				logger.info(LangHelper.getMessage("x_0166") + "->" + filePath);
				panoNode.setVideoSrc(filePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		if (StringUtils.isBlank(String.valueOf(panoNode.getExamNum()))) {
			panoNode.setExamNum(0);
		}
		panoNodeDao.save(panoNode);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 查询节点信息
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getNodeInfo(String id) {
		JSONObject resultObj = new JSONObject();
		
		Map<String, Object> map = new HashMap<>();
		PanoNode panoNode = new PanoNode();
		if(StringUtils.isNotBlank(id) && panoNodeDao.findById(id) != null) {
			panoNode = panoNodeDao.findById(id);
			logger.info(LangHelper.getMessage("x_0167") + "->" + panoNode.toString());
		}
		map.put("id", panoNode.getId());
		map.put("positionX", panoNode.getPositionX());
		map.put("positionY", panoNode.getPositionY());
		map.put("positionZ", panoNode.getPositionZ());
		map.put("directPositionX", panoNode.getDirectPositionX());
		map.put("directPositionY", panoNode.getDirectPositionY());
		map.put("directPositionZ", panoNode.getDirectPositionZ());
		map.put("textPositionX", panoNode.getTextPositionX());
		map.put("textPositionY", panoNode.getTextPositionY());
		map.put("textPositionZ", panoNode.getTextPositionZ());
		map.put("title", panoNode.getTitle());
		map.put("tip", panoNode.getTip());
		map.put("videoSrc", panoNode.getVideoSrc());
		map.put("videoBrowseTime", panoNode.getVideoBrowseTime());
		map.put("imageArray", panoNode.getImgArray());
		map.put("imgBrowseTime", panoNode.getImgBrowseTime());
		map.put("createTime", panoNode.getCreateTime());
		map.put("examination", panoNode.getExamination());
		map.put("passRate", panoNode.getPassRate());
		map.put("retakeExam", panoNode.getRetakeExam());
		map.put("examNum", panoNode.getExamNum());
		map.put("checkPermission", panoNode.getCheckPermission());
		map.put("valve", panoNode.getValve());
		map.put("valveState", panoNode.getValveState());
		map.put("flowRate", panoNode.getFlowRate());
		map.put("entryType", panoNode.getEntryType());
		
		resultObj.put("data", map);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}
	
	/**
	 * 修改节点信息
	 * @param panoNode
	 * @param video
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateNodeInfo(PanoNode panoNode, MultipartFile video, MultipartFile[] fromFile) {
		PanoNode oldPanoNode = new PanoNode();
		if(StringUtils.isNotBlank(panoNode.getId()) && panoNodeDao.findById(panoNode.getId()) != null) {
			// 先查询再修改
			oldPanoNode = panoNodeDao.findById(panoNode.getId());
			if(StringUtils.isNotBlank(panoNode.getTitle())) {
				oldPanoNode.setTitle(panoNode.getTitle());
			}
			oldPanoNode.setTip(panoNode.getTip());
			if (StringUtils.isNotBlank(panoNode.getDeleteVideoSrc())) {
				String deleteVideoSrc = panoNode.getDeleteVideoSrc();
				// 删除源文件
				DistributionBaseMgr.deleteFile(deleteVideoSrc);
				oldPanoNode.setVideoSrc("");
			}
			if (video != null) {
				// 原始文件名
				String fileName = video.getOriginalFilename();
				// 文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String filePath = "/" + FileDirectory_Enum.panoramicVideoPath + "/" + UUID.randomUUID().toString() + fileSuffix;  // 相对路径
				try {
					// 写入到文件
					DistributionBaseMgr.upload(video, filePath);
					logger.info(LangHelper.getMessage("x_0166") + "->" + filePath);
					oldPanoNode.setVideoSrc(filePath);
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			if (panoNode.getVideoBrowseTime() != null) {
				oldPanoNode.setVideoBrowseTime(panoNode.getVideoBrowseTime());
			}
			JSONArray oldImageArray = JSONArray.parseArray(oldPanoNode.getImgArray());
			if (StringUtils.isNotBlank(panoNode.getDeleteImgArray())) {
				JSONArray deleteImgArray = JSONArray.parseArray(panoNode.getDeleteImgArray());
				for (Object deleteImg : deleteImgArray) {
					String path = deleteImg.toString();
					oldImageArray.remove(path);
					// 原文件存在即删除
					DistributionBaseMgr.deleteFile(path);
				}
				oldPanoNode.setImgArray(oldImageArray.toString());
			}
			// 新上传的文档
			if(fromFile != null && fromFile.length > 0) {
				for(MultipartFile file : fromFile) {
					// 原始文件名
					String fileName = file.getOriginalFilename();
					// 文件后缀
					String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
					// 设置文件上传路径
					String uuid = UUID.randomUUID().toString();
					String filePath = "/" + FileDirectory_Enum.panoramicNodePath + "/" + uuid + "__" + fileName.substring(0, fileName.lastIndexOf(".")) + fileSuffix;  // 相对路径
					try {
						// 写入到文件
						DistributionBaseMgr.upload(file, filePath);
						logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
						if (fileSuffix.equals(".pdf")) {
							oldImageArray.add(filePath);
						} else {
							int endIndex = fileName.length() - fileSuffix.length();
							String path = "/" + FileDirectory_Enum.panoramicNodePath + "/" + uuid + "/" + fileName.substring(0, endIndex) + ".pdf";
							distribute.wordToPdf(filePath, path);
							oldImageArray.add(path);
							logger.info(LangHelper.getMessage("x_0165") + "->" + path);
						}
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
				oldPanoNode.setImgArray(oldImageArray.toString());
			}
			if (panoNode.getImgBrowseTime() != null) {
				oldPanoNode.setImgBrowseTime(panoNode.getImgBrowseTime());
			}
			if (StringUtils.isNotBlank(panoNode.getExamination())) {
				
				//删除的题目也要删除
				JSONArray oldQuestionArr= !StringUtils.isBlank(oldPanoNode.getExamination()) ? JSONArray.parseArray(oldPanoNode.getExamination()) : new JSONArray() ;
				JSONArray newQuestionArr= !StringUtils.isBlank(panoNode.getExamination()) ? JSONArray.parseArray(panoNode.getExamination()) : new JSONArray() ;
				Set<String> oldQuestionSet=new HashSet<String>();
				Set<String> newQuestionSet=new HashSet<String>();

				for(int index= 0 ; index< oldQuestionArr.size() ; index ++ ) {
					JSONObject jsonObject = oldQuestionArr.getJSONObject(index);
					String id = jsonObject.getString("id");

					if(StringUtils.isBlank(id)) {
						continue;
					}
					oldQuestionSet.add(id);
				}
				for(int index= 0 ; index< newQuestionArr.size() ; index ++ ) {
					JSONObject jsonObject = newQuestionArr.getJSONObject(index);
					String id = jsonObject.getString("id");

					if(StringUtils.isBlank(id)) {
						continue;
					}
					newQuestionSet.add(id);
				}
				for(String old : oldQuestionSet) {
					if(!newQuestionSet.contains(old)) {//新题目中不包含旧题目，则进行删除
						Question question = dao.findById( old, Question.class);
//						question.forceDelete(dao.getSession(),dao);
						dao.delete(dao.getSession(),question);
					}					
				}				
				
				oldPanoNode.setExamination(panoNode.getExamination());
			}
			if (panoNode.getVideoSrc() != null) {
				oldPanoNode.setVideoSrc(panoNode.getVideoSrc());
			}
			if (panoNode.getImgArray() != null) {
				oldPanoNode.setImgArray(panoNode.getImgArray());
			}
			if (panoNode.getPassRate() != null) {
				oldPanoNode.setPassRate(panoNode.getPassRate());
			}
			if (StringUtils.isNotBlank(String.valueOf(panoNode.getRetakeExam()))) {
				oldPanoNode.setRetakeExam(panoNode.getRetakeExam());
			}
			String examNum = String.valueOf(panoNode.getExamNum());
			if (StringUtils.isNotBlank(examNum)) {
				oldPanoNode.setExamNum(panoNode.getExamNum());
			}
			if (StringUtils.isNotBlank(String.valueOf(panoNode.getCheckPermission()))) {
				oldPanoNode.setCheckPermission(panoNode.getCheckPermission());
			}
			if (panoNode.getValveState() != null) {
				oldPanoNode.setValveState(panoNode.getValveState());
			}
			if (panoNode.getFlowRate() != null) {
				oldPanoNode.setFlowRate(panoNode.getFlowRate());
			}
			oldPanoNode.update(panoNode);

			panoNodeDao.update(oldPanoNode);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 删除节点
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteNodeInfo(String id) {
		PanoNode panoNode = new PanoNode();
		if(StringUtils.isNotBlank(id) && panoNodeDao.findById(id) != null) {
			panoNode = panoNodeDao.findById(id);
			panoNode.deleteAllRef(dao,dao.getSession());
			logger.info(LangHelper.getMessage("x_0168") + "->" + panoNode.toString());
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 查询题目信息
	 * @param ids
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExaminationInfo(String ids) {
		JSONObject resultObj = new JSONObject();
		JSONArray jsonArray = new JSONArray();
		if(StringUtils.isNotBlank(ids)) {
			String[] examinationIds = ids.split(",");
			for(String examinationId : examinationIds) {
				Question question = dao.findById(dao.getSession(),examinationId,Question.class);
				if(question != null) {
					jsonArray.add(question.getJsonData());					
				}
			}
		}
		
		resultObj.put("data", jsonArray);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}
	
	/**
	 * 克隆题目
	 * @param ids
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyExaminationQuestions(String ids) {
		JSONObject resultObj = new JSONObject();
		JSONArray jsonArray = new JSONArray();
		if(StringUtils.isNotBlank(ids)) {
			String[] examinationIds = ids.split(",");
			for(String examinationId : examinationIds) {
				Question question = dao.findById(dao.getSession(),examinationId,Question.class);
				if(question != null) {
					try {
						Question copyQuestion = question.cloneQuestion(dao.getSession(), dao, true);
						copyQuestion.setQuestionType_Enum(QuestionType_Enum.general);
						if(question.getCloneSourceId() != null && !question.getCloneSourceId().isEmpty()) {
							copyQuestion.setCloneSourceId(question.getCloneSourceId());
						}
						
						dao.save(dao.getSession(),copyQuestion);
						jsonArray.add(copyQuestion.getJsonData());
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
		}
		resultObj.put("data", jsonArray);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}
	
	
	/**
	 * 提交答案
	 * @param panoramicTrainAnswer
	 * @param panoramicTrainId
	 * @param panoNodeId
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject submitAnswers(HttpServletRequest request, PanoramicTrainAnswer panoramicTrainAnswer, String panoramicTrainId, String panoNodeId, String taskId) {
		JSONObject resultObj = new JSONObject();

		PanoramicTrain panoramicTrain = panoramicTrainDao.findById(panoramicTrainId);
		Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		String answerType = panoramicTrainAnswer.getAnswerType();
		if (answerType.equals(PanoramicTrainAnswer_enum.VideoAnswer.toString()) || answerType.equals(PanoramicTrainAnswer_enum.DocumentAnswer.toString())) {
			// 视频文档直接提交
			panoramicTrainAnswer.setEmployee(employee);
			panoramicTrainAnswer.setCreateTime(new Date());
			panoramicTrainAnswer.setPanoramicTrain(panoramicTrain);
			panoramicTrainAnswer.setPanoNode(panoNodeDao.findById(panoNodeId));
			panoramicTrainAnswer.setHistory("1");
			panoramicTrainAnswerDao.save(panoramicTrainAnswer);
		} else {
			// 考试要查出历史记录，同一个人对同一步骤提交的更新
			List<String> filterList = new ArrayList<>();
			filterList.add("E.employee = \'" + employee.getId() + "\'");
			filterList.add("E.panoNode = \'" + panoNodeId + "\'");
			filterList.add("E.answerType = \'"+answerType +"\' ");
			List<PanoramicTrainAnswer> answers = dao.findByHQL("from PanoramicTrainAnswer as E" + TableHelper.buildfilter(filterList, true), PanoramicTrainAnswer.class);
			if (answers != null && answers.size() > 0) {
				PanoramicTrainAnswer answer = answers.get(0);
				JSONArray oldAnswer = JSONArray.parseArray(answer.getHistory());
				JSONArray newAnswer = JSONArray.parseArray(panoramicTrainAnswer.getHistory());
				oldAnswer.add(newAnswer);
				answer.setHistory(oldAnswer.toString());
				answer.setUpdateTime(new Date());
				panoramicTrainAnswerDao.update(answer);
			} else {
				// 没有考试记录
				panoramicTrainAnswer.setEmployee(employee);
				panoramicTrainAnswer.setCreateTime(new Date());
				panoramicTrainAnswer.setPanoramicTrain(panoramicTrain);
				panoramicTrainAnswer.setPanoNode(panoNodeDao.findById(panoNodeId));
				JSONArray jsonArray = new JSONArray();
				JSONArray newAnswer = JSONArray.parseArray(panoramicTrainAnswer.getHistory());
				jsonArray.add(newAnswer);
				panoramicTrainAnswer.setHistory(jsonArray.toString());
				panoramicTrainAnswerDao.save(panoramicTrainAnswer);
			}
		}

		// 判断全景是否全部完成，若完成则提交全景任务
		if(StringUtils.isNotBlank(taskId) && panoramicTrain.panoTrainCompleted(dao, GlobalInfo.getUserInfo())){
			Map<String, Object> planRequestMap = new HashMap<>();
			planRequestMap.put("taskid", taskId);
			this.trainWebServer.getMediator().submitPanoTask(new ParameterRequestWrapper(request, planRequestMap));
		}

		resultObj.put("data", panoramicTrainAnswer.getHistory());
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}
	
	/**
	 * 获取答题记录
	 * @param eid
	 * @param panoNodeId
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getAnswerRecord(String eid, String panoNodeId) {
		JSONObject resultObj = new JSONObject();
		
		String history = "";
		boolean canVideoSubmit = true;
		boolean canDocSubmit = true;
		boolean canSubmit = true;
		
		PanoNode panoNode = panoNodeDao.findById(panoNodeId);
		List<String> filterList = new ArrayList<>();
		filterList.add("E.employee = \'" + GlobalInfo.getUserInfo() + "\'");
		filterList.add("E.panoNode = \'" + panoNodeId + "\'");
		List<PanoramicTrainAnswer> answers = dao.findByHQL("from PanoramicTrainAnswer as E" + TableHelper.buildfilter(filterList, true), PanoramicTrainAnswer.class);
		for (PanoramicTrainAnswer answer : answers) {
			if (answer.getAnswerType().equals(PanoramicTrainAnswer_enum.ExamAnswer.toString())) {
				// 只返回最后一次提交记录
				JSONArray jsonArray = JSONArray.parseArray(answer.getHistory());
				JSONArray lastJSON = jsonArray.getJSONArray(jsonArray.size() - 1);
				history = lastJSON.toString();
				
				// 是否合格
//				if(lastJSON.size() > 0 && panoNode.isOverExam(lastJSON)) {
//					canSubmit=false;
//					continue;
//				}
				
				// 判断能否提交
				if (panoNode.getRetakeExam()) {
					// 需要补考
					int examNum = panoNode.getExamNum();
					if (jsonArray.size() - 1 >= examNum) {    // 去掉第一次学习的记录
						canSubmit = false;
					}
				} else if (jsonArray.size() > 0) {
					// 不能补考且已经学习过
					canSubmit = false;
				}
			} else if (answer.getAnswerType().equals(PanoramicTrainAnswer_enum.VideoAnswer.toString())) {
				canVideoSubmit = false;
			} else if (answer.getAnswerType().equals(PanoramicTrainAnswer_enum.DocumentAnswer.toString())) {
				canDocSubmit = false;
			}
		}
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("history", history);
		jsonObject.put("canSubmit", canSubmit);//考试是否能提交
		jsonObject.put("videoSubmit", canVideoSubmit);    // 视频是否能提交
		jsonObject.put("docSubmit", canDocSubmit);    // 文档是否能提交
		
		resultObj.put("data", jsonObject);
		resultObj.put("message", OperResult.Success);
		
		return resultObj;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadPanoFile(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			String isDoc= request.getParameter("isDoc");
			

			// 获取文件后缀
			String fileSuffix ="";
			if(fileName.lastIndexOf(".") != -1){//没有后缀
				fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			}
			
			// 重新设置文件名为 UUID，以确保唯一
			String uuidFileName=fileName +"_SUPCON_OTS_"+ UUID.randomUUID() + fileSuffix;			
			// 设置文件上传路径
			String  filePath ="/"+FileDirectory_Enum.panoramicNodePath+"/"+uuidFileName;//相对路径

			try { 
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件
				
				if(StringUtils.isNotBlank(isDoc) && isDoc.equals("1") && !filePath.endsWith(".pdf")) {//需要转化为PDF格式的文件
					String oldPath= filePath;
					filePath +=".pdf";
					DistributionBaseMgr.wordToPdf(oldPath,filePath);
				}
				
		
				return  OperResult.CreateResult(OperResult.Success, filePath);
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed);
			}
		}
		return OperResult.CreateResult(OperResult.Failed);
	}
	
}
