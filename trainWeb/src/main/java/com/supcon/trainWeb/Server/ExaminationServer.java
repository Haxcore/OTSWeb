package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableOperResult;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.AIUtil;
import com.supcon.commonResource.BatchDownloadFileUtil;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.RoleGroup;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.AnswerDao;
import com.supcon.trainWeb.Dao.CommTreeDao;
import com.supcon.trainWeb.Dao.CourseDao;
import com.supcon.trainWeb.Dao.CourseTaskBaseDao;
import com.supcon.trainWeb.Dao.ExaminationDao;
import com.supcon.trainWeb.Dao.ExaminationMemberDao;
import com.supcon.trainWeb.Dao.ExaminationPaperDao;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Dao.FillQuestionItemDao;
import com.supcon.trainWeb.Dao.PaperDao;
import com.supcon.trainWeb.Dao.QuestionDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.AnswerScoreChangeLogItem;
import com.supcon.trainWeb.Entity.ApplyCheckExaminationTable;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.ESExamination;
import com.supcon.trainWeb.Entity.ExamEmployeeRunState;
import com.supcon.trainWeb.Entity.ExamTaskEmployeeRunState;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationMember;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.ExaminationPaperSettingNode;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.FillQuestion;
import com.supcon.trainWeb.Entity.FillQuestionAnswerItem;
import com.supcon.trainWeb.Entity.FillQuestionItem;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.SingleSelectQuestion;
import com.supcon.trainWeb.Entity.SnapExamination;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.ExamError_enum;
import com.supcon.trainWeb.Entity.enumClass.ExaminationState_enum;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;
import com.supcon.trainWeb.Entity.enumClass.TrainMemberType_Enum;
import com.supcon.trainWeb.JobTaskReceiver.ExaminationMessageReceiver;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 考试业务逻辑层 服务类
 * 
 * @author liyiwei 2019-12-6
 */
@Component
public class ExaminationServer {

	private final Logger logger = LoggerFactory.getLogger(ExaminationServer.class);//当前无效不知为啥

	 
	@Autowired
	private MQSender mQSender;
	 
	@Autowired
	public BaseDaoNoGenericsImp dao;
	@Autowired
	public TrainWebServer trainWebServer;
	@Autowired
	public FillQuestionItemDao fillQuestionItemDao;

	@Autowired
	public EmployeeDao employeeDao;
	@Autowired
	public DepartmentDao departmentDao;
	@Autowired
	private CommTreeDao commTreeDao;
	@Autowired
	private ExaminationMemberDao examinationMemberDao;
	@Autowired
	private QuestionDao questionDao;
	@Autowired
	private ExaminationPaperDao examinationPaperDao;
	@Autowired
	private AnswerDao answerDao;
	@Autowired
	private ExaminationReportDao examinationReportDao;
	@Autowired
	private BaseDaoNoGenericsImp baseDaoNoGenerics;
	@Autowired
	private CourseDao courseDao;
	@Autowired
	private CourseTaskBaseDao courseTaskBaseDao;
	@Resource(name = "examinationHibernateDao")
	private ExaminationDao examinationDao;
	@Autowired
	private QuestionServer questionServer;
	@Autowired
	private RestHighLevelClient restHighLevelClient;
	@Autowired
	private RestTemplate restTemplate;

	private static final int MAX_ATTEMPTS = 15;    // 最大尝试次数
	private static final int WAIT_TIME = 2;    // 请求时间间隔

	// ################################################################ 考试管理
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addExamination(HttpServletRequest request, MultipartFile fromFile) {
		Examination exam = new Examination();
		if (examinationDao.dumplicate(exam.getName())) {

			//return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1759")+"");
		}
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from Examination as E where E.name = \'" + request.getParameter("name") + "\' and E.parent = null and E.isPart = 0 and " +
							"(E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1)").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1759"));
			}
		}

		exam.setId(UUID.randomUUID().toString());
		exam.setCode( GlobleCodeMsg.getInstance().getMaxExaminationStr(dao, dao.getSession()));
		CommTree commonTree = commTreeDao.findById(request.getParameter("typeId"));
		exam.setType(commonTree);
		exam.setCreateDate(new Timestamp(System.currentTimeMillis()));
		exam.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
		exam.setProfile(request.getParameter("profile"));
		exam.setState(TrainState.nopublish);
		exam.setLevelBank(Boolean.parseBoolean(request.getParameter("isLevelBank")));
		if (StringUtils.isNotBlank(request.getParameter("isEasyExam"))) {
			exam.setEasyTrainBasic(false);    // 第一步创建考试完成
		}
		// 基本信息
		exam.setName(request.getParameter("name"));
		if (StringUtils.isNotBlank(request.getParameter("fixEmployee"))) {
			exam.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if (StringUtils.isNotBlank(request.getParameter("fixEmpAdmin"))) {
			exam.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if (StringUtils.isNotBlank(request.getParameter("fixAdmin"))) {
			exam.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}
		if (StringUtils.isNotBlank(request.getParameter("isOpen"))) {
			exam.setIsOpen(request.getParameter("isOpen").equals("1"));
		}
		// 考试设置
		java.util.Date startTime = null;
		if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
			try {
				startTime = CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm");
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}
		exam.setStartTimeTamp(startTime);
		java.util.Date endTime = null;
		if (StringUtils.isNotBlank(request.getParameter("deadline"))) {
			try {
				endTime = CommonHelper.Paser(request.getParameter("deadline"), "yyyy-MM-dd HH:mm");
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}
		exam.setEndTimeTamp(endTime);
		if (StringUtils.isNotBlank(request.getParameter("examinationTime"))) {
			long examinationTime = Long.parseLong(request.getParameter("examinationTime")) * 60 * 1000;
			exam.setExaminationTime(examinationTime);
		}
		if (StringUtils.isNotBlank(request.getParameter("passmark"))) {
			exam.setPassmark(Double.parseDouble(request.getParameter("passmark")));
		}

		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(exam.getImgServerPath() != null && !exam.getImgServerPath().isEmpty()){
					//File sourceFile=new File(DistributionBaseMgr.download("").getPath(),exam.getImgServerPath());
					//if(sourceFile.exists()){
					//	sourceFile.delete();
					//}	
					//DistributionBaseMgr.deleteFile(exam.getImgServerPath());
					//course.getImgServerPath()
					
				}	
				exam.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		examinationDao.save(exam);
		redisStringUtil.delete("DataCenter_trainingOverview");

		// 简易考试添加成员
		if (StringUtils.isNotBlank(request.getParameter("employee_ids")) || StringUtils.isNotBlank(request.getParameter("department_ids")) || StringUtils.isNotBlank(request.getParameter("quarters_ids"))) {
			if (StringUtils.isNotBlank(request.getParameter("employee_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("employee_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addEmployeeMember(exam, ary.getString(i));
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("department_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("department_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addDepartmentMember(exam, ary.getString(i));
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("quarters_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("quarters_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addQuartersMember(exam, ary.getString(i));
				}
			}
		}

		//创建异常类
		ExamEmployeeRunState ers=new ExamEmployeeRunState();
		ers.setExamination(exam);
		dao.save(ers);
		this.updateExamReport(exam.getId());

		// 存入ES
		ESExamination esExamination = new ESExamination();
		esExamination.setId(exam.getId());
		esExamination.setCode(exam.getCode());
		esExamination.setName(exam.getName());
		esExamination.setType(exam.getType() != null ? exam.getType().getName() : "");
		esExamination.setCreateBy(exam.getCreator().getName());
		esExamination.setCreateTime(exam.getCreateDate());
		try {
			IndexRequest indexRequest = new IndexRequest("examination_index", "_doc");
			indexRequest.source(JSON.toJSONString(esExamination), XContentType.JSON);
			IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
			logger.info("indexResponse = " + indexResponse);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}

		//操作日志
		//操作日志--国际国际化转换，auto_2515=编辑课程 3000_89=创建课程
		JSONArray logParams=new JSONArray();
		String logDesc="3000_84";
		logParams.add("4000_43"+":"+exam.getCode());
		logParams.add("4000_01"+":"+exam.getName());
		logParams.add("auto_1667"+":"+exam.getType().getName());
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc,logParams.toJSONString());

		return OperResult.CreateResult(OperResult.Success, exam.getId());
	}

	/**
	 * 添加成员——人员公共方法
	 * @param examination
	 * @param employeeId
	 */
	public void addEmployeeMember(Examination examination, String employeeId) {
		ExaminationMember examinationMember = new ExaminationMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Employee employee = employeeDao.findById(employeeId);
		examinationMember.setEmployee(employee);
		examinationMember.setExamination(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setExminationState(ExaminationState_enum.NotStarted);
		examinationMember.setMemberType(TrainMemberType_Enum.employee);
		examinationMemberDao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}

	/**
	 * 添加成员——部门公共方法
	 * @param examination
	 * @param departmentId
	 */
	public void addDepartmentMember(Examination examination, String departmentId) {
		ExaminationMember examinationMember = new ExaminationMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Department department = departmentDao.findById(departmentId);
		examinationMember.setDepartment(department);
		examinationMember.setExamination(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setExminationState(ExaminationState_enum.NotStarted);
		examinationMember.setMemberType(TrainMemberType_Enum.departMent);
		examinationMemberDao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}

	/**
	 * 添加成员——职位公共方法
	 * @param examination
	 * @param quartersId
	 */
	public void addQuartersMember(Examination examination, String quartersId) {
		ExaminationMember examinationMember = new ExaminationMember();
		examinationMember.setId(UUID.randomUUID().toString());
		Quarters quarters = dao.findById(quartersId, Quarters.class);
		examinationMember.setQuarters(quarters);
		examinationMember.setExamination(examination);
		examinationMember.setAddTime(new Timestamp(System.currentTimeMillis()));
		examinationMember.setExminationState(ExaminationState_enum.NotStarted);
		examinationMemberDao.save(examinationMember);
		examination.getCourseMemberAllList().add(examinationMember);
	}

	/**
	 * 获取各类型题目数量
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getQuestionNumber(HttpServletRequest request) throws Exception {
		JSONObject resultObj = new JSONObject();

		JSONObject singleSelectObj = new JSONObject();
		JSONObject multiSelectObj = new JSONObject();
		JSONObject judgeObj = new JSONObject();
		JSONObject fillObj = new JSONObject();
		JSONObject essayObj = new JSONObject();
		JSONArray questionTypeArray = JSONArray.parseArray(request.getParameter("questionTypeIds"));
		String str = "";
		for (int i = 0; i < questionTypeArray.size(); i++) {
			String questionTypeId = questionTypeArray.getString(i);
			if (str.isEmpty()) {
				str += "\'" + questionTypeId + "\'";
			} else {
				str += ",\'" + questionTypeId + "\'";
			}
		}
		List<Question> questionList = dao.findByHQL("from Question as Q where Q.questionCommType.id in (" + str + ") and Q.questionType_Enum = 1", Question.class);
		// 对题目进行分类
		Map<String, List<Question>> questionMap = questionList.stream().collect(Collectors.groupingBy(Question::getQuestionType));
		List<Question> singleSelectQuestionList = questionMap.get("selectquestionexam") != null ? questionMap.get("selectquestionexam") : new ArrayList<>();
		List<Question> multiSelectQuestionList = questionMap.get("mulselectquestionexam") != null ? questionMap.get("mulselectquestionexam") : new ArrayList<>();
		List<Question> judgeQuestionList = questionMap.get("judgequestionexam") != null ? questionMap.get("judgequestionexam") : new ArrayList<>();
		List<Question> fillQuestionList = questionMap.get("fillquestionexam") != null ? questionMap.get("fillquestionexam") : new ArrayList<>();
		List<Question> essayQuestionList = questionMap.get("essayquestionexam") != null ? questionMap.get("essayquestionexam") : new ArrayList<>();

		singleSelectObj.put("total", singleSelectQuestionList.size());
		multiSelectObj.put("total", multiSelectQuestionList.size());
		judgeObj.put("total", judgeQuestionList.size());
		fillObj.put("total", fillQuestionList.size());
		essayObj.put("total", essayQuestionList.size());
		singleSelectObj.put("questionList", getTagAndQuestionArray(singleSelectQuestionList).getJSONArray("questionArray"));
		multiSelectObj.put("questionList", getTagAndQuestionArray(multiSelectQuestionList).getJSONArray("questionArray"));
		judgeObj.put("questionList", getTagAndQuestionArray(judgeQuestionList).getJSONArray("questionArray"));
		fillObj.put("questionList", getTagAndQuestionArray(fillQuestionList).getJSONArray("questionArray"));
		essayObj.put("questionList", getTagAndQuestionArray(essayQuestionList).getJSONArray("questionArray"));
		singleSelectObj.put("tags", getTagAndQuestionArray(singleSelectQuestionList).getJSONArray("tagArray"));
		multiSelectObj.put("tags", getTagAndQuestionArray(multiSelectQuestionList).getJSONArray("tagArray"));
		judgeObj.put("tags", getTagAndQuestionArray(judgeQuestionList).getJSONArray("tagArray"));
		fillObj.put("tags", getTagAndQuestionArray(fillQuestionList).getJSONArray("tagArray"));
		essayObj.put("tags", getTagAndQuestionArray(essayQuestionList).getJSONArray("tagArray"));
		resultObj.put("singleSelectObj", singleSelectObj);
		resultObj.put("multiSelectObj", multiSelectObj);
		resultObj.put("judgeObj", judgeObj);
		resultObj.put("fillObj", fillObj);
		resultObj.put("essayObj", essayObj);

		return resultObj;
	}

	// 获取各题型题目集合和标签集合
	public JSONObject getTagAndQuestionArray(List<Question> questionList) {
		JSONObject jsonObject = new JSONObject();
		JSONArray tagArray = new JSONArray();
		JSONArray questionArray = new JSONArray();
		Map<DataDictionaryItem, Integer> tagsMap = new HashMap<>();
		for (Question question : questionList) {
			JSONObject questionObj = new JSONObject();
			questionObj.put("id", question.getId());
			questionObj.put("code", question.getCode() != null ? question.getCode() : "");
			questionObj.put("questionDesc", question.getQuestionDesc() != null ? question.getQuestionDesc() : "");    // 标题
			questionObj.put("title", question.getTitle() != null ? question.getTitle() : "");    // 题干
			questionObj.put("typeid", question.getQuestionCommType() != null ? question.getQuestionCommType().getId() : "");
			questionObj.put("type", question.getQuestionCommType() != null ? question.getQuestionCommType().getName() : "");
			questionObj.put("difficult", question.getQuestionText());
			questionObj.put("score", question.getScore());
			questionObj.put("tag", question.getTagsText() != null ? question.getTagsText() : "");
			questionArray.add(questionObj);

			for (DataDictionaryItem tag : question.getTags()) {
				if (tagsMap.containsKey(tag)) {    // 已存在该标签
					tagsMap.put(tag, tagsMap.get(tag) + 1);
				} else {    // 不存在该标签
					tagsMap.put(tag, 1);
				}
			}
		}
		for (DataDictionaryItem tag : tagsMap.keySet()) {
			JSONObject tagObj = new JSONObject();
			tagObj.put("tagId", tag.getId());
			tagObj.put("tagName", tag.getName());
			tagObj.put("number", tagsMap.get(tag));
			tagArray.add(tagObj);
		}
		jsonObject.put("questionArray", questionArray);
		jsonObject.put("tagArray", tagArray);

		return jsonObject;
	}

	/**
	 * 添加考试题目
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addExamQuestion(HttpServletRequest request) throws Exception {
		JSONArray questionTypeArray = JSONArray.parseArray(request.getParameter("questionTypeIds"));
		String str = "";
		for (int i = 0; i < questionTypeArray.size(); i++) {
			String questionTypeId = questionTypeArray.getString(i);
			if (str.isEmpty()) {
				str += "\'" + questionTypeId + "\'";
			} else {
				str += ",\'" + questionTypeId + "\'";
			}
		}
		List<Question> questionList = dao.findByHQL("from Question as Q where Q.questionCommType.id in (" + str + ") and Q.questionType_Enum = 1", Question.class);
		// 对题目进行分类
		Map<String, List<Question>> questionMap = questionList.stream().collect(Collectors.groupingBy(Question::getQuestionType));
		List<Question> singleSelectQuestionList = questionMap.get("selectquestionexam") != null ? questionMap.get("selectquestionexam") : new ArrayList<>();
		List<Question> multiSelectQuestionList = questionMap.get("mulselectquestionexam") != null ? questionMap.get("mulselectquestionexam") : new ArrayList<>();
		List<Question> judgeQuestionList = questionMap.get("judgequestionexam") != null ? questionMap.get("judgequestionexam") : new ArrayList<>();
		List<Question> fillQuestionList = questionMap.get("fillquestionexam") != null ? questionMap.get("fillquestionexam") : new ArrayList<>();
		List<Question> essayQuestionList = questionMap.get("essayquestionexam") != null ? questionMap.get("essayquestionexam") : new ArrayList<>();
		// 将题目集合保存到考试中
		Examination exam = examinationDao.findById(request.getParameter("id"));
		// 新建的考试应该没有answer
//		String questionIdStr = "";
//		for (int i = 0; i < exam.getQuestionList().size(); i++) {
//			if (questionIdStr.isEmpty()) {
//				questionIdStr = "\'" + exam.getQuestionList().get(i).getId() + "\'";
//			} else {
//				questionIdStr += ",\'" + exam.getQuestionList().get(i).getId() + "\'";
//			}
//		}
//		if (!questionIdStr.isEmpty()) {
//			List<Answer> answerList = dao.findByHQL("from Answer as Q where Q.question.id in (" + questionIdStr + ")", Answer.class);
//			for (Answer answer : answerList) {
//				answer.forceDelete();
//				answer.setQuestion(null);
//				dao.delete(answer);
//			}
//		}
		try {
			for (int i = exam.getQuestionList().size() - 1; i >= 0; i--) {
				exam.getQuestionList().get(i).setOwnerExamination(null);
				exam.getQuestionList().get(i).setQuestionCommType(null);
				exam.getQuestionList().remove(i);
				dao.delete(dao.getSession(), exam.getQuestionList().get(i));
			}
//			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName(), exam.getId() + "_getQuestionList"));
			// 拷贝题目
			for (Question singleSelectQuestion : singleSelectQuestionList) {
				Question cloneObj = singleSelectQuestion.cloneQuestion(dao.getSession(), dao, true);
				cloneObj.setQuestionType_Enum(QuestionType_Enum.general);    // 否则会复制到培训资源计分题目中
				cloneObj.setOwnerExamination(exam);
//				questionDao.save(cloneObj);
				exam.getQuestionList().add(cloneObj);
			}
			for (Question multiSelectQuestion : multiSelectQuestionList) {
				Question cloneObj = multiSelectQuestion.cloneQuestion(dao.getSession(), dao, true);
				cloneObj.setQuestionType_Enum(QuestionType_Enum.general);
				cloneObj.setOwnerExamination(exam);
//				questionDao.save(cloneObj);
				exam.getQuestionList().add(cloneObj);
			}
			for (Question judgeQuestion : judgeQuestionList) {
				Question cloneObj = judgeQuestion.cloneQuestion(dao.getSession(), dao, true);
				cloneObj.setQuestionType_Enum(QuestionType_Enum.general);
				cloneObj.setOwnerExamination(exam);
//				questionDao.save(cloneObj);
				exam.getQuestionList().add(cloneObj);
			}
			for (Question fillQuestion : fillQuestionList) {
				Question cloneObj = fillQuestion.cloneQuestion(dao.getSession(), dao, true);
				cloneObj.setQuestionType_Enum(QuestionType_Enum.general);
				cloneObj.setOwnerExamination(exam);
//				questionDao.save(cloneObj);
				exam.getQuestionList().add(cloneObj);
			}
			for (Question essayQuestion : essayQuestionList) {
				Question cloneObj = essayQuestion.cloneQuestion(dao.getSession(), dao, true);
				cloneObj.setQuestionType_Enum(QuestionType_Enum.general);
				cloneObj.setOwnerExamination(exam);
//				questionDao.save(cloneObj);
				exam.getQuestionList().add(cloneObj);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Success);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 简易考试固定试卷题目管理
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject easyExamQuestion(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);

		ExaminationPaper examinationPaper = examinationPaperDao.findById(request.getParameter("id"));
		List<Question> questionList = examinationPaper.getQuestions();
		examinationPaper.getQuestions().remove(null);
		dao.update(examinationPaper);
		if (StringUtils.isNotBlank(request.getParameter("questionType"))) {    // 题型
			questionList = questionList.stream().filter(q -> q.getQuestionType().equals(request.getParameter("questionType"))).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("title"))) {    // 标题
			questionList = questionList.stream().filter(q -> q.getTitle() != null && q.getTitle().contains(request.getParameter("title"))).collect(Collectors.toList());
		}
		resultObj.put("total", questionList.size());
		JSONArray questionArray = new JSONArray();
		for (int i = startIndex; i < startIndex + rows && i < questionList.size(); i++) {
			Question question = questionList.get(i);
			JSONObject questionObj = new JSONObject();
			questionObj.put("id", question.getId());
			questionObj.put("code", question.getCode() != null ? question.getCode() : "");
			questionObj.put("questionDesc", question.getQuestionDesc() != null ? question.getQuestionDesc() : "");    // 标题
			questionObj.put("title", question.getTitleforseach() != null ? question.getTitleforseach() : "");    // 题干
			questionObj.put("typeid", question.getQuestionCommType() != null ? question.getQuestionCommType().getId() : "");
			questionObj.put("type", question.getQuestionCommType() != null ? question.getQuestionCommType().getName() : "");
			questionObj.put("difficult", question.getQuestionText());
			questionObj.put("score", question.getScore());
			questionObj.put("tag", question.getTagsText() != null ? question.getTagsText() : "");
			questionArray.add(questionObj);
		}
		resultObj.put("questionArray", questionArray);

		return resultObj;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteExamination(HttpServletRequest request, String id) {
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();
			JSONArray ary = JSONArray.parseArray(id);
			BulkRequest bulkRequest = new BulkRequest();
			for (int i = 0; i < ary.size(); ++i) {
				//由于有其他外键关联，这里需要逻辑删除关联属性
				Examination examination=dao.findById(oSession,ary.getString(i),Examination.class);

				if(examination.getState() == TrainState.publish)
				{
					return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1760"));
				}
				//dao.delete(examination.getExercise());
				if(examination.getExamReportItem() != null)
				{
					examination.getExamReportItem().setExamination(null);
					dao.delete(oSession,examination.getExamReportItem());
				}
				dao.delete(oSession,examination);

				// 删除ES数据
				SearchRequest searchRequest = new SearchRequest("examination_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", ary.getString(i));
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				for (SearchHit hit : searchResponse.getHits().getHits()) {
					String documentId = hit.getId();
					bulkRequest.add(new DeleteRequest("examination_index", "_doc", documentId));
				}
			}
			if (bulkRequest.numberOfActions() > 0) {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
				logger.info("bulkResponse = " + bulkResponse);
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_87");

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateExamination(HttpServletRequest request, String id, MultipartFile fromFile) {
		// TODO Auto-generated method stub
		Examination examination = examinationDao.findById(id);
		JSONObject logJSON=examination.getJSONData();
		if(examination.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		boolean flag = false;
		if (!examination.getName().equals(request.getParameter("name")) || !examination.getType().getId().equals(request.getParameter("typeId"))) {
			flag = true;
		}
		CommTree commonTree = commTreeDao.findById(request.getParameter("typeId"));

		examination.setProfile(request.getParameter("profile"));

		examination.setName(request.getParameter("name"));
		
		examination.setType(commonTree);
		
		if(request.getParameter("fixEmployee") != null){
			examination.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if(request.getParameter("fixEmpAdmin") != null){
			examination.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if(request.getParameter("fixAdmin") != null){
			examination.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}
		
		if(request.getParameter("isOpen") != null){
			examination.setIsOpen(request.getParameter("isOpen").equals("1"));
		}
		
		if(StringUtils.isNotBlank(request.getParameter("isLevelBank"))){
			examination.setLevelBank(Boolean.parseBoolean(request.getParameter("isLevelBank")));
		}
		try {
			if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
				examination.setStartTime(CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm"));
			} else {
				examination.setStartTime(null);
			}
			if (StringUtils.isNotBlank(request.getParameter("deadline"))) {
				examination.setDeadline(CommonHelper.Paser(request.getParameter("deadline"), "yyyy-MM-dd HH:mm"));
			} else {
				examination.setDeadline(null);
			}
			if (StringUtils.isNotBlank(request.getParameter("examinationTime"))) {
				long examinationTime = Long.parseLong(request.getParameter("examinationTime")) * 60 * 1000;
				examination.setExaminationTime(examinationTime);
			}
			if (StringUtils.isNotBlank(request.getParameter("passmark"))) {
				examination.setPassmark(Double.parseDouble(request.getParameter("passmark")));
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		// 简易考试学员
		if (StringUtils.isNotBlank(request.getParameter("employee_ids")) || StringUtils.isNotBlank(request.getParameter("department_ids")) || StringUtils.isNotBlank(request.getParameter("quarters_ids"))) {
			// 先清空
			for (int i = examination.getCourseMemberAllList().size() - 1; i >= 0; i--) {
				ExaminationMember examinationMember = (ExaminationMember) examination.getCourseMemberAllList().get(i);
				examination.getCourseMemberAllList().remove(examinationMember);
				examinationMember.setExamination(null);
				examinationMemberDao.delete(examinationMember);
			}
			// 再重新添加
			if (StringUtils.isNotBlank(request.getParameter("employee_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("employee_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addEmployeeMember(examination, ary.getString(i));
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("department_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("department_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addDepartmentMember(examination, ary.getString(i));
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("quarters_ids"))) {
				JSONArray ary = JSONArray.parseArray(request.getParameter("quarters_ids"));
				for (int i = 0; i < ary.size(); i++) {
					addQuartersMember(examination, ary.getString(i));
				}
			}
		}
		
		if(fromFile!=null) {

			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(examination.getImgServerPath() != null && !examination.getImgServerPath().isEmpty()){
				//	File sourceFile=new File(DistributionBaseMgr.download("").getPath(),examination.getImgServerPath());
					//if(sourceFile.exists()){
						//sourceFile.delete();
				//	}	
					DistributionBaseMgr.deleteFile(examination.getImgServerPath());
					
				}	
				examination.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		

		examinationDao.update(examination);
		//级联更新、删除缓存数据
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				TrainBasic.class.getSimpleName() , examination.getId()  ));
		//暂无调用、不需要操作日志
		if (flag) {
			ESExamination esExamination = new ESExamination();
			esExamination.setId(examination.getId());
			esExamination.setCode(examination.getCode());
			esExamination.setName(examination.getName());
			esExamination.setType(examination.getType() != null ? examination.getType().getName() : "");
			esExamination.setCreateBy(examination.getCreator().getName());
			esExamination.setCreateTime(examination.getCreateDate());
			try {
				SearchRequest searchRequest = new SearchRequest("examination_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", examination.getId());
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				for (SearchHit hit : searchResponse.getHits().getHits()) {
					String documentId = hit.getId();
					UpdateRequest updateRequest = new UpdateRequest().index("examination_index").id(documentId);
					updateRequest.doc(JSON.toJSONString(esExamination), XContentType.JSON);
					UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
					logger.info("updateResponse = " + updateResponse);
				}
			} catch (Exception e) {
				e.printStackTrace();
				logger.error(e.getMessage());
			}
		}

		return OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1761")+"");
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateFillQuestionScore(HttpServletRequest request) {
		
		 Answer answer = dao.findById(request.getParameter("answerid"),  Answer.class);
		 
		 AnswerScoreChangeLogItem item = new AnswerScoreChangeLogItem();
		 
		 item.setAnswerItemid(request.getParameter("itemid"));
		 item.setRemark(request.getParameter("remark"));
		 
		 if(request.getParameter("score") != null)
		 {
			 item.setScore(Double.valueOf(request.getParameter("score")));
			 FillQuestionAnswerItem fillQuestionItem = dao.findById(request.getParameter("itemid"), FillQuestionAnswerItem.class);
			 
			 fillQuestionItem.setScore(item.getScore());
		 }
		 else
		 {
			 return OperResult.CreateResult(OperResult.Failed);
		 }
		

		 answer.updateScore();
		
		 answer.getAnswerScoreChangeLogItemList().add(item);
		 dao.save(item);
		 ExaminationReport report = dao.findById(request.getParameter("reportid"), ExaminationReport.class );
		 
		 report.setNowScore(dao.getSession(),report.getCurrentScore());
		 
		 updateExamReport(report.getExamination()!=null?report.getExamination().getId():report.getCourse().getId(),report.getEmployee().getId());
		
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationReport.class.getSimpleName() , report.getId()  ) );
			
		 return OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1761")+"");
			
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationforanalyze(HttpServletRequest request) {
	
		DataTable oTable = TableHelper.CreateTable(request);

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		List<String> filterList = new ArrayList<String>();
		{ 
			filterList.add(" E.taskEnum != 2");
		}
		
		if(request.getParameter("name") != null && !request.getParameter("name").isEmpty())
		{ 
			filterList.add(" E.name like \'%" + request.getParameter("name") +"%\' ");
		}
		
		List<ExaminationPaper> oTemp = dao.findByHQL(
				"from ExaminationPaper as E " + TableHelper.buildfilter(filterList, true)  , ExaminationPaper.class );
		
		
		List<ExaminationPaper> oList  = new ArrayList<ExaminationPaper>();
		//权限范围过滤
		String authcode=request.getParameter("authcode");
		List<Employee> employeeFilters=this.trainWebServer.authorityRangeFilter(authcode);
		for(ExaminationPaper iter : oTemp)
		{
			if(iter==null||iter.parentIsTemplate()) {
				continue;
			}
			if(iter.getExamination()!=null) {
				if(employeeFilters.size()>0&&!employeeFilters.contains(iter.getExamination().getCreator())) {
					continue;
				}
			}else if(iter.getCourse()!=null) {
				if(employeeFilters.size()>0&&!employeeFilters.contains(iter.getCourse().getEmployee())) {
					continue;
				}
			} else if (iter.getCompProcess() != null) {
				if (employeeFilters.size() > 0 && !employeeFilters.contains(iter.getCompProcess().getCreateBy())) {
					continue;
				}
			} else {
				continue;
			}
			if(request.getParameter("fromtype") != null && !request.getParameter("fromtype").isEmpty())
			{
				if(iter.getCourse() != null)
				{
					if(iter.getCourseTaskExaminationList().size()==0) {
						continue;
					}
				}	
				if(request.getParameter("fromtype").equals("-1"))
				{
					oList.add(iter);
				}
				else if(request.getParameter("fromtype").equals("0"))
				{
				  if(iter.getExamination() != null)
					{
						if(iter.getExamination().getOwnerTrainClass() == null)
						{
							oList.add(iter);
						}
					}
				}
				else if(request.getParameter("fromtype").equals("1"))
				{
					if(iter.getCourse() != null)
					{
						if(iter.getCourse().getOwnerTrainClass() == null)
						{
							oList.add(iter);
						}
					}
				}
				else if(request.getParameter("fromtype").equals("2"))
				{
					if(iter.getCourse() != null&&iter.getCourse().getOwnerTrainClass()!=null)
					{
						oList.add(iter);
					}else if(iter.getExamination() != null&&iter.getExamination().getOwnerTrainClass()!=null){

						oList.add(iter);
					}
				} else if (request.getParameter("fromtype").equals("3")) {
					if (iter.getCompProcess() != null) {
						oList.add(iter);
					}
				}
			}
			else if(iter.getExamination() != null || iter.getCourse() != null || iter.getCompProcess() != null)
			{
				oList.add(iter);
			}
		}
		
		List<JSONObject > dyArray = new ArrayList<JSONObject>();
		
		for(int i=0; i<oList.size(); ++i)
		{
			JSONObject dyTemp = new JSONObject();
			
		 
			dyTemp.put("id", oList.get(i).getId());
			dyTemp.put("name", oList.get(i).getName() != null ? oList.get(i).getName() : "");
			dyTemp.put("profile", oList.get(i).getProfile() != null ? oList.get(i).getProfile() : "");
			
			oList.get(i).getFrom(dyTemp);
			
			if(request.getParameter("code") != null && !request.getParameter("code").isEmpty())
			{ 
				if(dyTemp.getString("code").indexOf(request.getParameter("code") ) >=0)
				{
					dyArray.add(dyTemp);
				}
			}
			else
			{
				dyArray.add(dyTemp);
			}
			 
		}
		String order = "";
		Comparator<JSONObject> qComparator=null;
		
		if (request.getParameter("sidx").toString().equals("name")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("name").compareTo(o2.getString("name"));
				}
			};
		}	if (request.getParameter("sidx").toString().equals("code")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("code").compareTo(o2.getString("code"));
				}
			};
		}
		if (request.getParameter("sidx").toString().equals("profile")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("profile").compareTo(o2.getString("profile"));
				}
			};
		}
		if (request.getParameter("sidx").toString().equals("from")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("from").compareTo(o2.getString("from"));
				}
			};
		}
		
		if (request.getParameter("sidx").toString().equals("fromName")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("fromName").compareTo(o2.getString("fromName"));
				}
			};
		}
		
		if (request.getParameter("sidx").toString().equals("version")) {
			 
			  qComparator=new Comparator<JSONObject>() {
				@Override
				public int compare(JSONObject o1, JSONObject o2) {
					return o1.getString("version").compareTo(o2.getString("version"));
				}
			};
		}
		
		if(qComparator != null){
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			dyArray.sort(qComparator);// 按照名称
		}
		
		for (int i = 0; i < dyArray.size(); i++) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", dyArray.get(i).getString("id") );
			oRow.setValue("code", dyArray.get(i).getString("code"));
			oRow.setValue("name", dyArray.get(i).getString("name"));
			oRow.setValue("profile", dyArray.get(i).getString("profile") );
			oRow.setValue("from", dyArray.get(i).getString("from"));
			oRow.setValue("fromName", dyArray.get(i).getString("fromName"));
			oRow.setValue("version", dyArray.get(i).getString("version"));
			oTable.addRow(oRow);
		}
			
		return TableHelper.createJsonFromTable(request, oTable, oList.size());
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExamination(HttpServletRequest request) {
		// TODO 查找考试
		
		Employee currentEmp=dao.findById(GlobalInfo.getUserInfo(), Employee.class);

		List<String> oFitlerList = new ArrayList<String>();
		Boolean isVerssion=request.getParameter("verssionId")!= null && !request.getParameter("verssionId").isEmpty();
		oFitlerList.add(" E.parent=null ");
		oFitlerList.add("(E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1)");
		if(isVerssion) {
			Examination examination=dao.findById(request.getParameter("verssionId"), Examination.class);
			if(examination.getParent()!=null) {
				
				oFitlerList.add(" E.id=\'" +  examination.getParent().getId() +"\' or "+"E.parent.id=\'" + examination.getParent().getId() +"\'");
			}else {
				oFitlerList.add(" E.id=\'" +  examination.getId() +"\'");
			}
			//oFitlerList.add(" E.id=\'" + request.getParameter("vessionId") +"\'");
		}
		
		String etype = request.getParameter("etype");
		if (StringUtils.isNotBlank(etype)) {
			if(etype.equals("1")) {//等级认定考试
				oFitlerList.add("(E.isLevelBank is not null and  E.isLevelBank is 1)");

			}else if(etype.equals("0")) {//常规考试
				oFitlerList.add(" (E.isLevelBank is  null or  E.isLevelBank is 0 ) ");
			} 
		}
		
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			oFitlerList.add(" E.name like \'%" + request.getParameter("name") + "%\' ");
		}
		if (request.getParameter("code") != null && !request.getParameter("code").isEmpty()) {
			oFitlerList.add(" E.code like \'%" + request.getParameter("code") + "%\' ");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").isEmpty()) {
			oFitlerList.add(" E.type.name like \'%" + request.getParameter("type") + "%\' ");
		}
		
		if (request.getParameter("typeid") != null && !request.getParameter("typeid").toString().isEmpty()) {
			CommTree otree = dao.findById(request.getParameter("typeid"), CommTree.class);
			
			List<CommTree> childTree  = new ArrayList<CommTree>();
			otree.getAllChildrenList(childTree);
			
			String str = "";
			for(CommTree Citer : childTree)
			{
				
				if(str.isEmpty())
				{
					str = "\'" + Citer.getId()+"\'";
				}
				else
				{
					str += ",\'" + Citer.getId()+"\'";
				}
			}
			if(!str.isEmpty())
			{
				oFitlerList.add("E.type.id in (" + str + ")");
			}
		}
		
		if (request.getParameter("closestate") != null && !request.getParameter("closestate").toString().isEmpty()) {

			if (request.getParameter("closestate").equals("0")) {
				oFitlerList.add("(E.isClose is null  or E.isClose=0 )");
			}
			if (request.getParameter("closestate").equals("1")) {
				oFitlerList.add(" E.isClose=1" );
			}
		}
		oFitlerList.add(" E.isPart=0 ");
		
		if (request.getParameter("state") != null && !request.getParameter("state").isEmpty()) {
			if (!request.getParameter("state").equals("-1")) {
				oFitlerList.add(" E.state=" + request.getParameter("state"));
			}
		}
		
	if (request.getParameter("selecttype") != null && !request.getParameter("selecttype").toString().isEmpty()) {
			
			if(request.getParameter("selecttype").equals("forcenter"))
			{				
				oFitlerList.add("E.isOpen is not null and E.isOpen = 1 ");
				
				oFitlerList.add("E.state = 1");	
				oFitlerList.add("(E.isClose = 0 or E.isClose is null)");	
 			} 
			
			
		}
		 
		String strFilterAdminCourse = "";
		if(request.getParameter("authcode") != null  )
		{			
			JSONObject ret = 	CommonHelper.createAuthorityFilterByCode(request.getParameter("authcode"),
					this.trainWebServer.getMediator(), "E.creator");		 
			 	
			if(!ret.containsKey(Authority.isaddmin))
			{
				 @SuppressWarnings("unchecked")
				List<String> examinationIdList =dao.getSession().createSQLQuery( "select  id   from Examination    where \'"+GlobalInfo.getUserInfo()+"\' in  (select  Employee_id from Examination_Employee adminset1_ where Examination.id= Examination_id) ").list();
				List<String> fitlerOrLister = new ArrayList<String>();
				for(String iter : examinationIdList){

					  if(strFilterAdminCourse.isEmpty())
					  {
						  strFilterAdminCourse = "\'"+ iter +"\'";
					  }
					  else
					  {
						  strFilterAdminCourse += ",\'"+ iter +"\'";
					  }
				}
				if(!strFilterAdminCourse.isEmpty()){

					strFilterAdminCourse = " E.id in ("+ strFilterAdminCourse+")";
				}
				fitlerOrLister.add(strFilterAdminCourse);
				fitlerOrLister.add(ret.getString("cmd"));
				oFitlerList.add( TableHelper.buildOrfilter(fitlerOrLister) );
			}
		}
		oFitlerList.add("E.type is not null ");

		int nTotalCount = 0;



		DataTable oTable = TableHelper.CreateTable(request);

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		if (request.getParameter("fromType") != null && !request.getParameter("fromType").isEmpty() && request.getParameter("fromType").equals("forPublishExam") ) {
			nRowsCount = 10;//只显示十条数据
		}
		
		List<Examination> examinationDaoList = null;

		String strOrder = "";

		if (request.getParameter("sidx").toString().equals("name")) {
			strOrder = " order by E.name " + request.getParameter("sord");
		}if (request.getParameter("sidx").toString().equals("code")) {
			strOrder = " order by E.code " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			strOrder = " order by E.type.name " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").toString().equals("createtime")) {
			strOrder = " order by E.createDate " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").toString().equals("creatertime")) {
			strOrder = " order by E.createDate " + request.getParameter("sord");
		}

		
		examinationDaoList = examinationDao.findByHQL(
				"from Examination as E " + TableHelper.buildfilter(oFitlerList, true) + strOrder,nStartIndex,nRowsCount);
		nTotalCount = Integer.parseInt(examinationDao
		.findCountByHQL("select count(*) from Examination as E " + TableHelper.buildfilter(oFitlerList, true))
		.toString());
		
		for (Examination examination : examinationDaoList) {

			if(examination.getHistoryVession().size()>0&&!isVerssion) {
				examination=examination.getHistoryVession().get(examination.getHistoryVession().size()-1);
			}

		
			{
				DataRow oRow = oTable.newRow();
				oRow.setValue("id", examination.getId());

				oRow.setValue("isLevelBank", examination.getLevelBank());
				oRow.setValue("name", examination.getName());// 根据存储的资源文件key获取
				oRow.setValue("code", examination.getCode());// 根据存储的资源文件key获取


				oRow.setValue("isClose", examination.getIsClose()? LangHelper.getMessage("auto_676")   :LangHelper.getMessage("auto_677")   );
				oRow.setValue("createtime", examination.getCreateDate().toString());
				oRow.setValue("type", examination.getType().showCompleteContractor());
				oRow.setValue("typeId", examination.getType().getId());
				oRow.setValue("number", (examination.getExamReportItem()   == null) ? examination.getEmployeeMemberSize(dao)
						: examination.getExamReportItem().getMemberNumber());

				if(examination.getCreator() != null)
				{
					oRow.setValue("creator", examination.getCreator().getName());
				}
				// oRow.setValue("cteateTime", examination.getStateText());
				oRow.setValue("profile", examination.getProfile());

				oRow.setValue("remark", examination.getProfile());

				oRow.setValue("state", examination.getStateText());
				oRow.setValue("isLevelBank", examination.getLevelBank());

				oRow.setValue("paperId", examination.getPaper() != null ? examination.getPaper().getId() : "");
				oRow.setValue("fixPemission", examination);


				if (request.getParameter("selecttype") != null && !request.getParameter("selecttype").toString().isEmpty() && request.getParameter("selecttype").equals("forcenter")) {

					oRow.setValue("hasin", examination.hasMember(currentEmp));

					oRow.setValue("start", examination.getStartTime()!=null?CommonHelper.formatData(examination.getStartTime(), "yyyy-MM-dd HH:mm"):null);

					oRow.setValue("end",examination.getDeadline()!=null?CommonHelper.formatData(examination.getDeadline(), "yyyy-MM-dd HH:mm"):null);

					oRow.setValue("memid", currentEmp.getId());

					oRow.setValue("paperId", examination.getPaper() != null ? examination.getPaper().getId():"");

					oRow.setValue("passscore", (!examination.getPaper().hasHidenQuestion(this.redisStringUtil) && examination.getPaper().getFixedAllScore(this.redisStringUtil)>=0)? (String.format("%.1f",examination.getPaper().getFixedAllScore(this.redisStringUtil)* examination.getPassmark() / 100d)):"--");

					oRow.setValue("totalscore", (!examination.getPaper().hasHidenQuestion(this.redisStringUtil) && examination.getPaper().getFixedAllScore(this.redisStringUtil)>=0)?examination.getPaper().getFixedAllScore(this.redisStringUtil):"--");


				}

				JSONObject operParam=new JSONObject();

				String  str ="";
				if (examination.getImgServerPath() != null) {

					String requestUrl = CommonHelper.getServerScheme(request)//当前链接使用的协议
							+"://" + request.getServerName()//服务器地址
							+ ":" + CommonHelper.getServerPort(request) //端口号
							+ request.getContextPath() //应用名称，如果应用名称为
							; //请求参数
					str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
					if(str == null || str.isEmpty()) {
						str="/mainFrame/trainWeb/img/default.jpg";
					}

					oRow.setValue("fileUrl", str);//文件URL地址
					oRow.setValue("filePath", examination.getImgServerPath());//文件相对路径
				}else{
					str= "/mainFrame/trainWeb/img/default.jpg";
					oRow.setValue("fileUrl", str);//文件URL地址
					oRow.setValue("filePath", "");//文件相对路径
				}

				operParam.put("imgUrl", str);
				oRow.setValue("oper", operParam.toJSONString());
				oRow.setValue("verssion", examination.getParent()!=null?examination.getParent().getHistoryVession().lastIndexOf(examination)+1:0);
				oTable.addRow(oRow);
			}
//			nTotalCount++;
		}
		// oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationById(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		Examination examination = examinationDao.findById(id);
		
		JSONObject jsonObject = new JSONObject();
		
		if(examination==null) {
			jsonObject.put("noExam", true);
			return jsonObject;
		}
		
		jsonObject.put("name", examination.getName());

		jsonObject.put("profile", examination.getProfile());

		jsonObject.put("type", examination.getType().showCompleteContractor());

		jsonObject.put("typeId", examination.getType().getId());
		
		if (examination.getImgServerPath() != null) {

			String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
					+"://" + request.getServerName()//服务器地址 
					+ ":" + CommonHelper.getServerPort(request) //端口号 
					+ request.getContextPath() //应用名称，如果应用名称为
					; //请求参数	       
		//	String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+examination.getImgServerPath(); 

			String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
			
			
			jsonObject.put("fileUrl", str);//文件URL地址
			jsonObject.put("filePath", examination.getImgServerPath());//文件相对路径

		}
		//用于查询考试对应的试卷
		jsonObject.put("paperId", examination.getPaper() != null ? examination.getPaper().getId() :"");	 
		
		jsonObject.put("fixEmployee", examination.getFixEmployee());
		jsonObject.put("fixEmpAdmin", examination.getFixEmpAdmin());
		jsonObject.put("fixAdmin", examination.getFixAdmin());
		jsonObject.put("state", examination.getState() == TrainState.publish ? "1"  : "0");
		jsonObject.put("isLevelBank", examination.getLevelBank());
		jsonObject.put("isOpen", examination.getIsOpen());
		return jsonObject;
	}

	
	public void updateExamReport(String id)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		
		 TrainWebReportJobTask.getInstance().addEvent(dao.getSession(),WebReportEvent.UPDATREPORT, param);
	}
	public void updateExamReport(String id,String eId)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		param.put("eId", eId);
		 TrainWebReportJobTask.getInstance().addEvent(dao.getSession(),WebReportEvent.UPDATREPORT, param);
	}
	// ################################################################ TODO 考试-人员管理
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addEmployeeExaminationMember(HttpServletRequest request, String id) {
		// TODO 添加人员
		try {
			Examination examination = examinationDao.findById(id);
			
			if(examination.getIsClose())
			{
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
			}
			List<MemberBasic> emList = examination.getCourseMemberAllList() ;
			
			
			Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
			for(MemberBasic member :  emList) {
				if(member.getEmployee() != null) {
					existEmpIds.add(member.getEmployee().getId());
				}
			}
			
			JSONArray ary = JSONArray.parseArray(request.getParameter("employee_ids"));
			
			if( request.getParameter("type") != null && request.getParameter("type").equals("apply")) {//申请加入考试
				ary=new JSONArray();
				JSONObject obj =new JSONObject();
				obj.put("id", GlobalInfo.getUserInfo());
				ary.add(obj);
			}

			for (int i = 0; i < ary.size(); ++i) {
				JSONObject eId =ary.getJSONObject(i);		
				
				if (existEmpIds.contains(eId.getString("id"))) {
					continue;
				}
				addEmployeeMember(examination, eId.getString("id"));
			}
			updateExamReport(examination.getId());
			return OperResult.CreateResult(OperResult.Success);

		} catch (Exception e) {

			return OperResult.CreateResult(OperResult.Failed, e.getMessage());
		}

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addquartersMember(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		Examination course = examinationDao.findById(request.getParameter("id"));
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}

		List<MemberBasic> e_Members = course.getCourseMemberAllList();

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getQuarters()  != null && oCur.getQuarters().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}
			addQuartersMember(course, temp.getString("id"));
		}
		this.updateExamReport(course.getId());
		return OperResult.CreateResult(OperResult.Success);
	}

	// TODO 添加部门
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addDepartmentExaminationMember(HttpServletRequest request, String id) {
		Examination examination = examinationDao.findById(id);
		
		if(examination.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		List<MemberBasic> e_Members = examination.getCourseMemberAllList() ;

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("department_ids"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getDepartment() != null && oCur.getDepartment().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}
			addDepartmentMember(examination, temp.getString("id"));
		}
		updateExamReport(examination.getId());
		return OperResult.CreateResult(OperResult.Success);
	}

	// TODO 查询学员
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationMember(HttpServletRequest request, String id) {

		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add("   E.examination.id=\'" + id + "\'");
		// 分页
		int nTotalCount = 0;
	/*	nTotalCount = Integer.parseInt(examinationMemberDao
				.findCountByHQL(
						"select count(*) from ExaminationMember as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());*/

		// nTotalCount = Integer.parseInt(examinationMemberDao.findCountByHQL("select
		// count(*) from ExaminationMember where
		// examination.id=\'"+id+"\'").toString());

		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = Integer.parseInt(request.getParameter("rows"));

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRow;
		// 排序
		Comparator<ExaminationMember> qComparator=null;
		String order = "";
		if (request.getParameter("sidx").toString().equals("name")) {
			//order = " order by E.employee.name " + request.getParameter("sord").toString();
			Function<ExaminationMember, String> function=ExaminationMember::getName;
			qComparator=Comparator.comparing(function);
			
		} else if (request.getParameter("sidx").toString().equals("addtime")) {
			order = " order by E.addTime " + request.getParameter("sord").toString();
		} else if (request.getParameter("sidx").toString().equals("score")) {
			//order = " order by E.score " + request.getParameter("sord").toString();
			Function<ExaminationMember, Double> function=ExaminationMember::getCurrentScore;
			qComparator=Comparator.comparing(function);
		} else if (request.getParameter("sidx").toString().equals("state")) {
			order = " order by E.exminationState " + request.getParameter("sord").toString();
		} else if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.memberType " + request.getParameter("sord").toString();
		}
		// 分页
		List<ExaminationMember> examinationMemberDaoList = examinationMemberDao.findByHQL(
				"from ExaminationMember as E " + TableHelper.buildfilter(oFitlerList, true) + order);

		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {

			examinationMemberDaoList=examinationMemberDaoList.stream().filter(x->x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
			//nTotalCount=examinationMemberDaoList.size();
		}
		
		examinationMemberDaoList=examinationMemberDaoList.stream().filter(x->(
				x.getEmployee() != null && !x.getEmployee().getDeleted() && x.getEmployee().getnState().equals(EmployeeState.WORK) ||
				x.getDepartment() != null && !x.getDepartment().getDeleted() ||
				x.getQuarters() != null && !x.getQuarters().getIsDel() || x.getRoleGroup()!=null
				)).collect(Collectors.toList());
		nTotalCount=examinationMemberDaoList.size();
		
		if(qComparator != null){
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			examinationMemberDaoList.sort(qComparator);// 按照名称
		}
	    int	nRowsCount =examinationMemberDaoList.size();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)&& i < nTotalCount; ++i) {
			DataRow oRow = oTable.newRow();
			ExaminationMember examinationMember=examinationMemberDaoList.get(i);
			Employee em = examinationMember.getEmployee();

			String sName = "";

			String type = "";

			if (em != null) {

				sName = em.getName();

				type = ""+LangHelper.getMessage("auto_1763")+"";
				List<ExaminationReport> examinationReportListFilter = examinationDao.findById(id)
						.getEmployeeReportList(examinationMember.getEmployee().getId(), true);// getExaminationReportList();

				if (examinationReportListFilter != null) {

					ExaminationReport examinationReport = (examinationReportListFilter.size() != 0)
							? examinationReportListFilter.get(examinationReportListFilter.size() - 1)
							: null;

							if(examinationReport != null)
							{
								if(   examinationReport.getMarkingState())
								{
									oRow.setValue("state", ""+LangHelper.getMessage("z_0056")+"");
								    oRow.setValue("score",  examinationReport != null ?  String.format("%.1f", examinationReport.getNowScore() ): 0);
								}
								else
								{
									oRow.setValue("state", ""+LangHelper.getMessage("auto_1765")+"");
								}
							}
							else
							{
								oRow.setValue("state", ""+LangHelper.getMessage("4000_39")+"");
							}
				}
				 
					

			} 
			
			else if(examinationMember.getQuarters() != null){
				sName = examinationMember.getQuarters().getName();

				type = ""+LangHelper.getMessage("3000_38")+"";
			}
			else if(examinationMember.getDepartment() != null){
				sName = examinationMember.getDepartment().getName();

				type = ""+LangHelper.getMessage("2001_10")+"";
			}else if(examinationMember.getRoleGroup() != null){

				sName = examinationMember.getRoleGroup().getName();
				type = "角色组";
			}
			oRow.setValue("id", examinationMember.getId());

			oRow.setValue("name", sName);// 根据存储的资源文件key获取

			oRow.setValue("type", type);

			oRow.setValue("addtime", examinationMember.getAddTime().toString());

			if (em != null) {

			 
			} else {
				// 判断部门员工完成状态
				int doneCount = 0;
				
				List<Employee> employees = new ArrayList<Employee>();
				
				if(examinationMember.getDepartment() != null && !examinationMember.getDepartment().getDeleted())
				{
					employees = examinationMember.getDepartment().getEmployeeList(true);
				}
				else if (examinationMember.getQuarters() != null && !examinationMember.getQuarters().getIsDel())
				{
					for(Employee iter :examinationMember.getQuarters().getEmployeeMapEx())
					{
						if(iter.getnState().equals(EmployeeState.WORK)){
							employees.add(iter);
						}
					}
				}else if(examinationMember.getRoleGroup() != null){
					employees.addAll(examinationMember.getEmployeeList());
				}
				
				List<String> idList  = new ArrayList<String>();
				for (Employee emp : employees) {

					idList.add(emp.getId());
				}
				Map<String, List<ExaminationReport>> examinationReports = new HashMap<String, List<ExaminationReport>>();
				//分开查询
				List<List<String>> lids=CommonHelper.sliceList(idList);
				for (List<String> list : lids) {
					
					examinationReports.putAll(examinationReportDao.getReportByEmployee_Examination(list, id));
				}
				
				
				for (Employee emp : employees) {

				 
				 

					if (examinationReports.containsKey(emp.getId())) {
						
						if(examinationReports.get(emp.getId()).size() > 0)
						{
						doneCount++;
						}
					}
				}
				oRow.setValue("state", doneCount + "/" + employees.size());

			}

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteExaminationMember(HttpServletRequest request, String id) {
		// TODO 删除考试成员--判断状态
		JSONArray ary = JSONArray.parseArray(id);

		String strid = "";
		
		for (int i = 0; i < ary.size(); ++i) {
			ExaminationMember examinationMember = examinationMemberDao.findById(ary.getString(i));
			
			if(examinationMember.getExamination().hasExecute(examinationMember))
			{
			return	OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1766")+"");
			}
			if(examinationMember.getExamination().getIsClose())
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
			}
			
			examinationMember.getExamination().getCourseMemberAllList().remove(examinationMember);
			strid = examinationMember.getExamination().getId();
			
			
			examinationMember.setExamination(null);
			examinationMemberDao.delete(examinationMember);
		}
		updateExamReport(strid);
		return OperResult.CreateResult(OperResult.Success);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationMemberReport(HttpServletRequest request, String id) {
		// 分页
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		// 未存report对象,防止member对象删除
		MemberBasic examinationMember = dao.findById(id,MemberBasic.class);
		List<ExaminationReport> examinationReports = null;
		Employee employee=null;
		Department department=null;
		Quarters quarters=null;
		
		Examination exam=examinationDao.findById(request.getParameter("parentId"));
		
		if(examinationMember!=null) {
			
			  employee = examinationMember.getEmployee();
			department = examinationMember.getDepartment();
			quarters = examinationMember.getQuarters();
			
		}else if(employeeDao.findById(id) != null){//id也可能是部门下对应的成员
			 employee = employeeDao.findById(id);
		} /*
			 * else { //若该考试为班级子对象则获取班级成员 TrainClassMember trainClassMember=dao.findById(id,
			 * TrainClassMember.class); employee = trainClassMember.getEmployee();
			 * department = trainClassMember.getDepartment(); }
			 */
		
		
		if (employee!= null) {
			// 根据员工id
			examinationReports = examinationReportDao.getReportByEmployee_Examination(
					employee.getId(), exam.getId(), nStartIndex,
					nRowsCount);
		} else if(department != null){
			// 根据部门
			examinationReports = examinationReportDao.getReportByDepartment_Examination(department.getId(),
					exam.getId(), nStartIndex, nRowsCount);
		}else if(quarters != null){
			// 根据部门
			examinationReports = examinationReportDao.getReportByQuarters_Examination(quarters.getId(),
					exam.getId(), nStartIndex, nRowsCount);
		}
		examinationReports=examinationReports.stream().filter(x->!x.getExaminationPaper().getTaskEnum().equals(Task_Enum.EXERCISE)).collect(Collectors.toList());
		examinationReports=examinationReports.stream().filter(x->x.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());

		// 获取成员报告
		int i = 0;
		for (ExaminationReport examinationReport : examinationReports) {

		 
			if (i >= nStartIndex && i < nStartIndex + nRowsCount) {
				DataRow row = oTable.newRow();
				row.setValue("id", examinationReport.getId());
				row.setValue("name", examinationReport.getEmployee().getName());
				row.setValue("state", examinationReport.isMarkingState());

				row.setValue("time", examinationReport.getEndTime().toString());
				oTable.addRow(row);
			}
			i++;
		}
		nTotalCount = i;
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	// ################################################################ TODO 考试-题库管理
	// TODO 查询题库
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectQuestion(HttpServletRequest request, String id) {

		int nTotalCount = 0;

		DataTable oTable = TableHelper.CreateTable(request);

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)

				* Integer.parseInt(request.getParameter("rows"));

		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		Examination examination = examinationDao.findById(id);
		List<Question> questionList = examination.getQuestionList();

		nTotalCount = questionList.size();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < questionList.size(); ++i) {
			DataRow oRow = oTable.newRow();

			Question question = questionList.get(i);

			if (question == null) {
				continue;
			}
			oRow.setValue("id", question.getId());

			oRow.setValue("no", i + 1);

			oRow.setValue("type", question.getTypeText());

			oRow.setValue("name", question.getTitle());

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	// ################################################################ TODO 考试-试卷管理

	/**
	 * TODO 考试管理-查询试卷
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectPaperByExaminationId(HttpServletRequest request, String id) {

		String type = request.getParameter("type");

		ExaminationPaper examinationPaper = getPaperByParentId(id, type);

		if (examinationPaper == null) {

			JSONObject jsonObj = new JSONObject();
			// 取出试卷中的试卷设定属性添加入json中
			
			if (getQuestionNumberByParentId(id, type) == 0) {

				jsonObj.put("needMoreQuestion", true);
			}
			if (type.equals("forexam")) {//如果父对象为考试，则默认返回考试名称

				Examination examination = examinationDao.findById(id);

				jsonObj.put("default_name", examination.getName());
			} 
			jsonObj.put("result", "Failed");
			return jsonObj;

		}
		return getPaperInner(examinationPaper,type,request);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectPaperById(HttpServletRequest request) {

		String type = request.getParameter("type");

		String id = request.getParameter("id");
		
		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);
		
		if(examinationPaper == null)
		{
			return new JSONObject();
		}
		return getPaperInner(examinationPaper,type,request);
	}
	private JSONObject getPaperInner(ExaminationPaper examinationPaper,String type,HttpServletRequest request) {
		
		// JSONObject jsonObj=JSONObject.parseObject(paperSetting);
		JSONObject jsonObj = new JSONObject();
		JSONArray jsonArray = new JSONArray();
		// 从settingNode集合中生成返回json
		List<ExaminationPaperSettingNode> e_nodes = examinationPaper.getExaminationPaperSettingNodes();
		for (int i = 0; i < e_nodes.size(); i++) {

			JSONObject s_Array = new JSONObject();
			ExaminationPaperSettingNode e_node = e_nodes.get(i);
			e_node.getJsonData(s_Array);
			s_Array.put("id", e_node.getQuestionType());
			s_Array.put("index", i);
			s_Array.put("title", e_node.getQuestionText());
			//examinationPaper.getQuestions().remove(null);
			int ep_size = examinationPaper.getQuestions().stream()
					.filter(q -> q.getQuestionType().equals(e_node.getQuestionType())).collect(Collectors.toList())
					.size();
			s_Array.put("setNumber", examinationPaper.getTaskEnum().equals(Task_Enum.FIXED)?ep_size:e_nodes.get(i).getNumber());
			// 过滤存在
			int q_size = 0;
			if (type.equals("forexam")) {

			//	q_size = Integer.valueOf( dao.findCountByHQL("select count (*) from Question as Q where Q.questionType=\'" 
			//	+e_node.getQuestionType()+ "\' and   Q.ownerExamination.id=\'"
					//	+examinationPaper.getExamination().getId()+"\'").toString());
				
				
				
						q_size = examinationPaper.getExamination().getQuestionTempList(this.redisListUtil ).stream()
				 		.filter(q -> q.getQuestionType().equals(e_node.getQuestionType())).collect(Collectors.toList())
					 	.size();
			} else if (type.equals("forCourse")) {

				q_size = examinationPaper.getCourse().getQuestionList().stream()
						.filter(q -> q.getQuestionType().equals(e_node.getQuestionType())).collect(Collectors.toList())
						.size();
				
			} else if (type.equals("forCompetition")) {
				q_size = examinationPaper.getCompProcess().getQuestionList().stream().filter(
						q -> q.getQuestionType().equals(e_node.getQuestionType())
				).collect(Collectors.toList()).size();
			}

			s_Array.put("number", q_size);
			s_Array.put("score", e_node.getScore());
			JSONObject tagObject=new JSONObject();
			JSONArray tagArray=new JSONArray();
			for (String tagId : e_nodes.get(i).getTag().keySet()) {
				
				JSONObject tagChild=new JSONObject();
				
				tagChild.put("name",CommonHelper.getDictionItemNameByID(request, dao, tagId));
				tagChild.put("id",tagId);
				
				tagChild.put("number",0);
				tagChild.put("value",e_nodes.get(i).getTag().get(tagId));
				tagArray.add(tagChild);
			}
			tagObject.put("tags", tagArray);
			s_Array.put("tag", tagObject);
			//tagObject.put("", )
			jsonArray.add(s_Array);
		}
		jsonObj.put("marker",
				examinationPaper.getApplyworkFlowID() == null || examinationPaper.getApplyworkFlowID().isEmpty() ? ""
						: trainWebServer.getMediator().getWorkFlowNameById(examinationPaper.getApplyworkFlowID()));
		jsonObj.put("markerid", examinationPaper.getApplyworkFlowID());
		jsonObj.put("name", examinationPaper.getName());
		jsonObj.put("items", jsonArray);
		jsonObj.put("paperId", examinationPaper.getId());
		jsonObj.put("type", examinationPaper.getTaskEnum().ordinal());
		jsonObj.put("difficult", examinationPaper.getDifficult().ordinal());
		jsonObj.put("situation", examinationPaper.getWorkSituation());
		jsonObj.put("profile", examinationPaper.getProfile());
		jsonObj.put("autoGroup", examinationPaper.getAutoGroup()!=null?examinationPaper.getAutoGroup():false);
		jsonObj.put("openStrategy", examinationPaper.getOpenStrategy());
		jsonObj.put("scoreStrategy", examinationPaper.getScoreStrategy());
		jsonObj.put("strategyScore", examinationPaper.getStrategyScore());
		jsonObj.put("hiddenName", examinationPaper.getHandleHiddenName());
		return jsonObj;
	}
	/**
	 * TODO 考试管理-保存试卷
	 * 
	 * @param request
	 * @param id      考试ID或者试卷ID
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addPaperByExaminationId(HttpServletRequest request, String id) {
		// 获取试卷生成参数json字符串
		String paperSetting = request.getParameter("data");

		String parentId = request.getParameter("parentId");

		JSONObject paperSettingJson = JSONObject.parseObject(paperSetting);

		JSONArray paperItems = paperSettingJson.getJSONArray("items");

		int typeIndex = paperSettingJson.getIntValue("type");

		String type = request.getParameter("type");

		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

		if (examinationPaper == null) {

			examinationPaper = new ExaminationPaper();
			examinationPaper.setCreater(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
			dao.save(examinationPaper);
			//examinationPaper.setId(UUID.randomUUID().toString());
			examinationPaper.setCode(GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, dao.getSession()));

			Task_Enum paperType = Task_Enum.values()[typeIndex];

			examinationPaper.setTaskEnum(paperType);

			examinationPaper.setCreateTime(new Timestamp(System.currentTimeMillis()));
			
			// 生成题目item配置集合
			List<ExaminationPaperSettingNode> es_Nodes = new ArrayList<>();
			for (Object object : paperItems) {
				JSONObject s_json = (JSONObject) object;//题目设置属性列

				ExaminationPaperSettingNode es_Node = new ExaminationPaperSettingNode();

				es_Node.setOverrideful(Optional.ofNullable(s_json.get("override")).map(u -> s_json.getBoolean("override")).orElse(false));
				es_Node.setExaminationPaper(examinationPaper);
				es_Node.setNumber(s_json.get("setNumber") != null ? s_json.getIntValue("setNumber") : 0);
				es_Node.setQuestionType(s_json.getString("id"));
				es_Node.setQuestionText(s_json.getString("title"));
				if (s_json.getString("score") != null && !s_json.getString("score").isEmpty()) {
					es_Node.setScore(s_json.getDouble("score"));
				}
				//非固定考试则添加标签
				//if(paperType!=Task_Enum.FIXED) {
					JSONObject tagJson=s_json.getJSONObject("tag");
					if(tagJson!=null&&tagJson.size()>0) {
						Map<String, Integer> tagMap=new HashMap<>();
						JSONArray  tagArray=tagJson.getJSONArray("tags");
						for (Object tag : tagArray) {
							
							JSONObject tagObj=(JSONObject)tag;
							tagMap.put(tagObj.getString("id"), tagObj.getInteger("value"));

						}
						es_Node.setTag(tagMap);
					}
				//}
				es_Nodes.add(es_Node);
				dao.save(es_Node);
			}
			examinationPaper.setExaminationPaperSettingNodes(es_Nodes);
			if (type.equals("forexam")) {

				Examination examination = examinationDao.findById(parentId);

				if(examination.isPublish())
				{
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
				}
				// 试卷没有名称默认为考试名称
				if ((StringUtils.isBlank(examinationPaper.getName()) || examinationPaper.getName().equals("preExercise")) && StringUtils.isNotBlank(examination.getName())) {
					examinationPaper.setName(examination.getName());
				}
				examination.setPaper(examinationPaper);

				examinationPaper.setExamination(examination);

			} else if (type.equals("forCourse")) {

				Course course = courseDao.findById(parentId);
				if(course.isPublish())
				{
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
				}
				course.getExaminationPapers().add(examinationPaper);

				examinationPaper.setCourse(course);
			} else if (type.equals("forCompetition")) {
				CompProcess compProcess = dao.findById(parentId, CompProcess.class);
				if (compProcess.isPublish()) {
					return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1728"));
				}
				examinationPaper.setCompProcess(compProcess);
				compProcess.getExaminationPapers().add(examinationPaper);
				// 删除竞赛题目列表缓存
				redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), compProcess.getId() + "_getQuestionList"));
				String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(),
						compProcess.getId() + "_querygetQuestionList");
				redisListUtil.delete(key);
				redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),
						"QuestionRepository" + "forCompetition" + compProcess.getId()));
				redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),
						"QuestionRepository" + "forCompetition"));
			} else if(type.equals("forPaper")) {
				
				examinationPaper.setTemplateFlag(true);
				examinationPaper.setCreater(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
				CommTree common=dao.findById("802", CommTree.class);
				if(request.getParameter("typeId")!=null&&!request.getParameter("typeId").isEmpty()) {
					
					common=dao.findById(request.getParameter("typeId"), CommTree.class);
				}else {

					common=dao.findById("802", CommTree.class);
				}
				examinationPaper.setPaperCommType(common);
			}
			examinationPaperDao.save(examinationPaper);
		} else {
			
			if(examinationPaper.getTemplateFlag()==null||!examinationPaper.getTemplateFlag()) {
				
				if(examinationPaper.isPublish())
				{
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
				}
				if (examinationReportDao.findReport_Paper(id).size()>0){
					
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1767")+"");
				}
			}
			List<ExaminationPaperSettingNode> es_Nodes = examinationPaper.getExaminationPaperSettingNodes();
			for (int i = 0; i < paperItems.size(); i++) {

				JSONObject e_json = (JSONObject) paperItems.get(i);
				String q_Type = e_json.getString("id");
				// 更新题目设置
				for (int j = 0; j < es_Nodes.size(); j++) {

					ExaminationPaperSettingNode e_node = es_Nodes.get(j);

					if (q_Type.equals(e_node.getQuestionType())) {

						// e_node.setId(UUID.randomUUID().toString());
						e_node.setOverrideful(Optional.ofNullable(e_json.get("override")).map(u -> e_json.getBoolean("override")).orElse(false));
						e_node.setExaminationPaper(examinationPaper);
						e_node.setNumber(e_json.getIntValue("setNumber"));
						e_node.setQuestionType(e_json.getString("id"));
						e_node.setQuestionText(e_json.getString("title"));
						if (e_json.getString("score") != null && !e_json.getString("score").isEmpty()) {
							e_node.setScore(e_json.getDouble("score"));
						}
						//非固定考试则添加标签
						if(Task_Enum.values()[typeIndex]!=Task_Enum.FIXED) {
							JSONObject tagJson=e_json.getJSONObject("tag");
							if(tagJson!=null) {
								Map<String, Integer> tagMap=new HashMap<>();
								JSONArray  tagArray=tagJson.getJSONArray("tags");
								if(tagArray!=null) {
									for (Object tag : tagArray) {
										
										JSONObject tagObj=(JSONObject)tag;
										tagMap.put(tagObj.getString("id"), tagObj.getInteger("value"));

									}
								}
								e_node.setTag(tagMap);
							}
						}
					}
				}
			}
			// 更新批阅人，先移除后 添加

		}
		examinationPaper.setApplyworkFlowID(paperSettingJson.getString("markerid"));
		examinationPaper.setDifficult(Difficult.values()[paperSettingJson.getIntValue("difficult")]);
		if (StringUtils.isNotBlank(paperSettingJson.getString("name"))) {
			examinationPaper.setName(paperSettingJson.getString("name"));
		}
		examinationPaper.setWorkSituation(paperSettingJson.getString("situation"));
		examinationPaper.setProfile(paperSettingJson.getString("profile"));
		examinationPaper.setAutoGroup(paperSettingJson.getBoolean("autoGroup"));
		examinationPaper.setOpenStrategy(paperSettingJson.getBoolean("openStrategy"));
		examinationPaper.setScoreStrategy(paperSettingJson.getInteger("scoreStrategy"));
		examinationPaper.setStrategyScore(paperSettingJson.getDouble("strategyScore"));
		examinationPaper.setHandleHiddenName(paperSettingJson.getBoolean("hiddenName"));
		
		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ) );
		
		
		// 设定试卷参数属性，这里题目数量为动态变量，需要修改
		// examinationPaper.setPaperSetting(paperSetting);
		// 保存题目设置，生成settingNodes集合或者更新settingNodes集合

		return OperResult.CreateResult(OperResult.Success, examinationPaper.getId());
	}

	/**
	 * TODO 考试管理-试卷管理-删除试卷
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deletePaperByExaminationId(HttpServletRequest request, String id) {

		String type = request.getParameter("type");

		List<ExaminationReport> examinationReports = examinationReportDao
				.findByHQL("from ExaminationReport where examinationPaper.id=\'" + id + "\'");
		if (examinationReports.size() != 0) {

			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1768")+"");
		}
		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);
		if(examinationPaper.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if (examinationPaper != null) {
			// 需要手动将关联接触或者置空
			if (type.equals("forexam") || type.equals("forSimpleExam")) {
				examinationPaper.getExamination().setPaper(null);
				if (type.equals("forSimpleExam")) {
					// 简易考试切换试卷，删除试卷添加到考试中的题目
					for (int i = examinationPaper.getExamination().getQuestionList().size() - 1; i >= 0; i--) {
						Question question = examinationPaper.getExamination().getQuestionList().get(i);
						question.setQuestionCommType(null);
						question.setOwnerExamination(null);
						examinationPaper.getExamination().getQuestionList().remove(question);
						dao.delete(question);
					}
					redisListUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName(), examinationPaper.getExamination().getId() + "_getQuestionList"));
				}
			} else if (type.equals("forCourse")) {

				examinationPaper.getCourse().getExaminationPapers().remove(examinationPaper);
			} else if (type.equals("forCompetition")) {
				examinationPaper.getCompProcess().getExaminationPapers().remove(examinationPaper);
			}

			examinationPaperDao.delete(examinationPaper);

		}
		return OperResult.CreateResult(OperResult.Success, "success");
	}
	/**
	 * TODO 考试管理-试卷管理-更新试卷
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updatePaperByExaminationId(HttpServletRequest request, String id) {

		if (id == null) {
			OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1769")+"id"+LangHelper.getMessage("auto_1770")+"null");
		}
		Examination examination = examinationDao.findById(id);

		ExaminationPaper examinationPaper = examination.getPaper();

		// 取出试卷中的属性添加入json中
		JSONObject paperJson = (JSONObject) JSONObject.toJSON(examinationPaper);

		return paperJson;
	}

	/**
	 * TODO 考试管理-试卷管理-保存试卷生成参数
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject saveExaminationPaperSetting(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		String paperSetting = request.getParameter("data");

		Examination examination = examinationDao.findById(id);

		ExaminationPaper examinationPaper = new ExaminationPaper();

		examinationPaper.setId(UUID.randomUUID().toString());

		// examinationPaper.setPaperSetting(paperSetting);

		examination.setPaper(examinationPaper);

		return OperResult.CreateResult(OperResult.Success, "success");
	}

	/**
	 * TODO 考试管理-试卷管理-查询试卷生成参数
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectPaperSetting(HttpServletRequest request, String id) {

		Examination examination = examinationDao.findById(id);

		ExaminationPaper examinationPaper = examination.getPaper();

		// 取出试卷中的试卷设定属性添加入json中
		/*
		 * String paperSetting=examinationPaper.getPaperSetting();
		 * 
		 * if(paperSetting!=null) {
		 * 
		 * OperResult.CreateResult(OperResult.Failed);
		 * 
		 * }
		 */
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * TODO 考试管理-试卷管理-查询试卷题库数量
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationQuestionNumberJsonData(HttpServletRequest request, String id) {
		// 遍历题库，返回各类型题目数量
		String type = request.getParameter("type");

		String ptype= request.getParameter("ptype");//试卷类型，随机还是固定
		
		List<Question> questionList = getQuestionByParentId(this.redisListUtil, id, type);
		
		JSONObject jsonObject = new JSONObject();

		// 3为默认值不限
		String difficultString = request.getParameter("difficult") != null ? request.getParameter("difficult") : "3";
		int difficultOdinar = Integer.parseInt(difficultString);
		Difficult difficult = Difficult.values()[difficultOdinar];
		
		//表达式拼接过滤条件
		Predicate<Question> filterDicate=x->(difficult == Difficult.UNLIMIT || x.getDifficult() == difficult);//全局过滤
		if(ptype!=null&&ptype.equals("0")) {
			
			filterDicate=filterDicate.and(x->!x.getHasRefOtherQuestion());
		}
		// int questionNumber=questionDao.findCountBySQL("select * from
		// singleselectquestion where examination_id=\'"+id+"\'");
		// q0单选，q1多选，q2判断
		// 查找题目数量
		
		Map<String, Integer> numberMap = new HashMap<String, Integer>();
		for (Question_Enum qe : Question_Enum.values()) {
		 
			{
				numberMap.put(qe.toString(), 0);
			}
		}
		for(Question  iter  : questionList)
		{
			if(ptype!=null&&ptype.equals("0")) {
				
				//filterDicate=filterDicate.and(x->!x.getHasRefOtherQuestion());
				
				if(iter.getHasRefOtherQuestion()) {
					continue;
				}
			}
			
			if(difficult != Difficult.UNLIMIT)
			{
				if(iter.getDifficult() != difficult)
				{
					continue;
				}
			}
			
			if(!numberMap.containsKey(iter.getQuestionType()))
			{
				numberMap.put(iter.getQuestionType(), 0);
			}
			numberMap.put(iter.getQuestionType(), numberMap.get(iter.getQuestionType() )+ 1);
		}
		
		for(Entry<String, Integer> iter : numberMap.entrySet())
		{
			jsonObject.put(iter.getKey(), iter.getValue());
		}
		
		logger.info("selectExaminationQuestionNumberJsonData 2-" + CommonHelper.getNew().toGMTString());
		

		return jsonObject;
	}

	/**
	 * TODO 考试管理-试卷管理-添加试卷题目 @param request @param id @return @throws
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addExaminationPaperQuestion(HttpServletRequest request, String id) {

		String type = request.getParameter("type");

		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

		String dataString = request.getParameter("data");

		JSONArray questionsAry = JSONArray.parseArray(dataString);

		for (int j = 0; j < questionsAry.size(); ++j) {
			JSONObject dataJson = questionsAry.getJSONObject(j);

			Question question = questionDao.findById(dataJson.getString("id"));

			Question newQuestion = null;
			try {
				newQuestion = question.cloneQuestion(null,this.baseDaoNoGenerics,true);

				questionDao.save(newQuestion);

				examinationPaper.getQuestions().add(newQuestion);

			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();

				return OperResult.CreateResult(OperResult.Failed, e.getMessage());

			}
			// Question向下转型为SelectQuestion，selectItem保存失败 manyToOne不合理
		}
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ));
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * TODO 考试管理-试卷管理-创建试卷题目
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject createExaminationPaperQuestion(HttpServletRequest request, String id) {

	 
		SingleSelectQuestion oSingleSelectQuestion = new SingleSelectQuestion();

		oSingleSelectQuestion.parse(request,dao);
		questionDao.save(oSingleSelectQuestion);

		examinationDao.findById(id).getPaper().getQuestions().add(oSingleSelectQuestion);

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationDao.findById(id).getPaper().getId()  ));
		
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * TODO 考试管理-试卷管理-删除试卷题目
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteExaminationPaperQuestion(HttpServletRequest request, String id) {

		
		questionDao.delete(id);

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * TODO 考试管理-试卷管理-查询试卷题目
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationPaperQuestion(HttpServletRequest request, String id) {

		String type = request.getParameter("parentType");
		String qcode = request.getParameter("code");
		String filterDesc = request.getParameter("filter_desc");

		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

		// 分页
		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = Integer.parseInt(request.getParameter("rows"));

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRow;

		int nTotalCount = 0;
		
		

		List<Question> questionFilterList = examinationPaper.getQuestions();
		
 
				examinationPaper.getQuestions().remove(null);
		 
		dao.update(examinationPaper);
		// 根据题目类型选择返回题目

		//排序
		Comparator<Question> qComparator=null;
		if(request.getParameter("sidx").toString().equals("title"))
		{
			//qComparator=Comparator.comparing(Question::getTitle);
			Function<Question, String> function=Question::getTitle;
			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("score"))
		{
			Function<Question, Double> function=Question::getScore;
			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("type"))
		{
			Function<Question, String> function=Question::getTypeText;
			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("difficult"))
		{
			Function<Question, Difficult> function=Question::getDifficult;
			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("code"))
		{
			Function<Question, String> function=Question::getCode;
			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("remark"))
		{
			Function<Question, String> function=Question::getQuestionDesc;
			qComparator=Comparator.comparing(function);
		}

		String sortType=request.getParameter("sord");
		if(qComparator!=null) {
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}
			questionFilterList.sort(qComparator);// 按照标题升序
		}
		// 将Question属性放入json对象中
		int i=0;
		for (Question question : questionFilterList) 
		
		{
			if (!request.getParameter("type").isEmpty() && !request.getParameter("type").equals("q0")) {
				if (!question.getClass().getSimpleName().equals(request.getParameter("type"))) {
					continue;
				}
			}
			if (qcode!= null && !qcode.isEmpty() && (question.getCode() == null || !question.getCode().contains(qcode))) {
					continue;
			}
			
			if (filterDesc!= null && !filterDesc.isEmpty() && ( question.getQuestionDesc() == null || !question.getQuestionDesc().contains(filterDesc))) {
				continue;
		    }

			if(i < nStartIndex)
			{
				i++;
				continue;
			}
			
			if(i>= nStartIndex + nRow)
			{
				i++;
				continue;
				
			}
			i++;
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", question.getId());

			oRow.setValue("title", question.getTitle());
			oRow.setValue("code", question.getCode());

			oRow.setValue("type", question.getQuestionType());

			oRow.setValue("difficult", question.getDifficult().toString());

			oRow.setValue("score", question.getScore());
			oRow.setValue("code", question.getCode());
			oRow.setValue("remark", question.getQuestionDesc());
			oRow.setValue("tag", question.getTagsText());
			oRow.setValue("qtype", question.getQuestionType());
			oRow.setValue("topic", question.getTopic());
			
			oTable.addRow(oRow);
		}

		nTotalCount = i;

	 

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject publishOrStopExamination(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		Examination examination = examinationDao.findById(id);

		if (examination.getPaper() == null) {

			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1771")+"");
		}
		
		String canReview=request.getParameter("canReview") != null ? request.getParameter("canReview") : "";// -1不做改变，0关闭，1发布
		if(!canReview.isEmpty()) {
			//发布状态不做改变则不处理
			if(canReview.equals("-1") || 
					( canReview.equals("0") && examination.getState() == TrainState.nopublish ) || 
					( canReview.equals("1") && examination.getState() == TrainState.publish )) {
				return OperResult.CreateResult(OperResult.Success,examination.getState().toString());
			}			
		}
		
		
		
		JSONObject logJSON=new JSONObject();
		logJSON.put("code", examination.getCode());
		logJSON.put("name", examination.getName());
		logJSON.put("state", examination.getState() == TrainState.publish?TrainState.nopublish:TrainState.publish);
		if (examination.getState() == TrainState.publish) {
			examination.setState(TrainState.nopublish);
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_74",logJSON.toJSONString());
		} else {
			if(!examination.checkPaperState()) {
				
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0005"));
			}
			if(examination.getPaper().getTaskEnum() == Task_Enum.FIXED)
			{
			String str = examination.getPaper().checkPaper(dao);
			
			if(!str.isEmpty())
			{
				return OperResult.CreateResult(OperResult.Failed, str);
				 
			}
			}
			examination.setState(TrainState.publish);
			
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_86",logJSON.toJSONString());
			
			if(canReview.isEmpty()) {//来自于结案时不提醒用户
				examination.publishReminder(dao,dao.getSession());//考试发布提醒		
			}

		}
		examinationDao.update(examination);

		return OperResult.CreateResult(OperResult.Success,examination.getState().toString());
	}

	/**
	 * TODO 我的学习-查询发布考试
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMyExamination(HttpServletRequest request) throws ParseException {
	//	this.mQSender.send(ExaminationMessageReceiver.subExaminationTopic, "sim",  "hello");
		
		
		// 获取考试集合
		// List<ExaminationMember> list = this.examinationMemberDao.findByHQL("from
		// ExaminationMember where examination.state=1 and
		// employee.id=\'"+GlobalInfo.getUserInfo()+"\' order by addTime desc");
		logger.info("1-" + CommonHelper.getNew().toGMTString());
		Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
		// 获取人员employee对象,与考试中人员进行遍历配对
		List<Examination> examinations = new ArrayList<Examination>();

		List<String> roles=this.trainWebServer.getMediator().findRoleIDSByUserID(dao.getSession(),employee.getId());

		examinations = examinationDao.queryUserExaminations(employee.getId(),
				employee.getDepartment() != null ? employee.getDepartment().getId() : null,
				employee.getQuarters() != null ? employee.getQuarters().getId() : null,roles
                 );	
	
		
		// App 中添加名称查找过滤
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			examinations = examinations.stream()
					.filter(r -> r.getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}

		JSONObject resultObj = new JSONObject();
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = (Integer.parseInt(request.getParameter("page")) - 1)* nRowsCount;
		JSONObject studyObj = new JSONObject();
		JSONObject studyWorkingObj = new JSONObject();
		JSONArray studyArray = new JSONArray();    // 待办列表：forStudy
		JSONArray studyWorkingArray = new JSONArray();    // 待办数量：queryStudyWorking

		
//		String requestType=request.getParameter("type");//请求的类型
		String firstRequest=request.getParameter("firstRequest");//页面首次请求的标志
		String[] array=request.getParameterValues("array[]");	 //获取上次的参数数组
		JSONArray nowArray = new JSONArray();
		Set<String> set= array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();
		logger.info("2-" + CommonHelper.getNew().toGMTString());
		int index = 0;
		for (Examination examination : examinations) {

//			Set<Employee> validEmpSet =examination.getAllValidEmployeeSet();
//			if(!validEmpSet.contains(employee)) {
//				continue;
//			}
			// 根据时间、是否有考试和是否允许补考来判断待办类型,忽略是否允许补考
			if (examination.getIsClose()) {
				continue;
			}
			
			index++;
			JSONObject temp = new JSONObject();
			 
			ExaminationPaper examinationPaper=examination.getPaper();
			
			temp.put("id", examination.getId());

			temp.put("name", examination.getName());

			temp.put("passscore", (!examination.getPaper().hasHidenQuestion(this.redisStringUtil) && examination.getPaper().getFixedAllScore(this.redisStringUtil)>=0)? (String.format("%.1f",examination.getPaper().getFixedAllScore(this.redisStringUtil)* examination.getPassmark() / 100d)):"--");

			temp.put("totalscore", (!examination.getPaper().hasHidenQuestion(this.redisStringUtil) && examination.getPaper().getFixedAllScore(this.redisStringUtil)>=0)?examination.getPaper().getFixedAllScore(this.redisStringUtil):"--");

			temp.put("profile", examination.getProfile());

			SimpleDateFormat format = new SimpleDateFormat("yyyy");
			String date = format.format(examination.getCreateDate());

			temp.put("year", date);

			
			format = new SimpleDateFormat("MM-dd");
			date = format.format(examination.getCreateDate());

			temp.put("month", date);

			temp.put("canlookscore", examination.checkScorePubStrategy()?"1":"0");
			
			temp.put("memberId", employee.getId());
			if(examination.getPaper()==null) {
				continue;
			}
			temp.put("paperId", examination.getPaper().getId());

			// ###############原先是代码块#################
			boolean state = examination.hasExaminate(employee);
			temp.put("hasExaminate", state ? "1" : "0");

			if (!state) {
				temp.put("ExaminateState", ""+LangHelper.getMessage("auto_1772")+"");
				temp.put("lastExaminateScore", 0);
			} else {
				String queryEmployeeLastReport =
						RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
								Examination.class.getSimpleName() +"_ExaminationReportList_queryEmployeeLastReport", examination.getId() + employee.getId() ) ;



				this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId() + employee.getId() ) ,queryEmployeeLastReport);

				this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						Examination.class.getSimpleName(), examination.getId()), queryEmployeeLastReport);


				JSONObject tt = JSONObject.parseObject( this.redisStringUtil.get(queryEmployeeLastReport,RedisStringUtil.ONEDAY,(dao)->{
					ExaminationReport examinationReport=examination.lastExaminateReport(employee);

					JSONObject t = new JSONObject();
					if (examinationReport != null) {

						double aigo = examinationReport.getAllScore() > 0
								? examinationReport.getNowScore() / examinationReport.getAllScore() * 100
								: 0;
						t.put("lastExaminateScore", examinationReport.getNowScore());

						if (aigo >= examination.getPassmark()) {
							t.put("ExaminateState",  LangHelper.getMessage("auto_1773"));
							t.put("pass", "1");
						} else {
							t.put("pass", "0");
							t.put("ExaminateState", LangHelper.getMessage("auto_1774"));
						}
						t.put("lastExaminateScoreaigo", aigo);
					} else {
						t.put("ExaminateState",  LangHelper.getMessage("auto_1775"));
						t.put("lastExaminateScore", 0);
					}

					return t.toJSONString();

				}));

				String  passState = tt.getString("pass");
				if(StringUtils.isEmpty(passState)){
					tt.put("ExaminateState",  LangHelper.getMessage("auto_1775"));
				}else if(passState.equals("0")){
					tt.put("ExaminateState", LangHelper.getMessage("auto_1774"));
				}else{
					tt.put("ExaminateState",  LangHelper.getMessage("auto_1773"));
				}


				CommonHelper.combineJson(temp, tt);

				if (!examination.checkScorePubStrategy()) {
					//考试已进行，且未评卷，则设置考试状态为成绩待公布
					if(tt.get("ExaminateState") != null &&  !tt.get("ExaminateState").toString().equals( LangHelper.getMessage("auto_1772")) && !tt.get("ExaminateState").toString().equals( LangHelper.getMessage("auto_1775")) &&
					!tt.get("ExaminateState").toString().equals("未考") && !tt.get("ExaminateState").toString().equals("Not taken") && !tt.get("ExaminateState").toString().equals("待批阅") && !tt.get("ExaminateState").toString().equals("Pending review")) {
						temp.put("ExaminateState",LangHelper.getMessage("z_0507"));
						temp.put("lastExaminateScore", 0);
					}

				}
			}
			// ###############代码块结束#################
			
			temp.put("start", examination.getStartTime() != null ? examination.getStartTime().toString() : "");
			temp.put("end", examination.getDeadline() != null ? examination.getDeadline().toString() : "");
			// 日期过滤
			if (examination.getStartTime() != null
					&& examination.getStartTime().getTime() > CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {
				temp.put("overTime",true);
				temp.put("disabled", true);
			}
			if (examination.getDeadline() != null)
			{
			    Calendar calendar = new GregorianCalendar();
			    calendar.setTime(examination.getDeadline());
				calendar.add(calendar.DATE, 1);
			    if(calendar.getTime().getTime()  <  CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()) {

					temp.put("overTime", true);
					temp.put("disabled", true);
				}
			}
			temp.put("examinated", examination.canExaminate( employee,false));
			
			// 课程图像
			if (examination.getImgServerPath() != null) {

				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+examination.getImgServerPath(); 		
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
				
				temp.put("imgUrl", str);//文件URL地址	
			}else{
				temp.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");//默认图像地址	
			}

			//判断当前课程是否为新增的课程，通过传递过来的参数比较是否为新增
			//判断当前距离课程的开始时间是否只有一天
			if(examination.getStartTime() != null){
				long diff=examination.getStartTime().getTime() - System.currentTimeMillis();
				temp.put("onlyoneDay",(24*3600*1000 -600*1000)< diff  && diff < (24*3600*1000 + 600*1000));//定时时间600秒
			} else {
				temp.put("onlyoneDay",false);
			}

			temp.put("isAdd",false);
			nowArray.add(examination.getId());
			// 页面首次请求不比较是否为新增发布考试
			if(firstRequest != null  && Boolean.parseBoolean(firstRequest) == false){
				if(!set.contains(examination.getId()) && temp.get("useful") !=null && (boolean)temp.get("useful").equals(true) ){
					temp.put("isAdd",true);

					String innerHtml= "<b> <a  href='#' onclick=enterStudyWaiting({memid:'"+ employee.getId()+ "',paperId:'"+ examination.getPaper().getId()+ "',parentId:'"+ examination.getId()+ "',title:'"+ examination.getName()+ "',style:'"+ 3+ "'})>"+examination.getName()+ "</a></b>"+LangHelper.getMessage("auto_1776")+"";
					temp.put("content", innerHtml);

				}
			}
			
			studyArray.add(temp);
		}
		for (int i = 0; i < studyArray.size(); i++) {
			JSONObject temp = studyArray.getJSONObject(i);
			// 合格、待批阅、已过期、不允许考试的考试，不显示到待办中
			if ((temp.get("pass") != null && temp.getString("pass").equals("1")) ||
					temp.getString("ExaminateState").equals(LangHelper.getMessage("auto_1775")) ||
					temp.getString("ExaminateState").equals("待批阅") ||
					temp.getString("ExaminateState").equals("Pending review") ||
					(temp.getBoolean("overTime") != null && temp.getBoolean("overTime")) ||
					!temp.getBoolean("examinated")) {
				continue;
			}
			studyWorkingArray.add(temp);
		}
		
		//分页过滤
		logger.info("3-" + CommonHelper.getNew().toGMTString());
		JSONArray studyTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyArray.size(); ++i) {
			studyTempArray.add(studyArray.get(i));
		}
		JSONArray queryWorkingTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyWorkingArray.size(); ++i) {
			JSONObject item = studyWorkingArray.getJSONObject(i);

			JSONObject temp = new JSONObject();
			temp.put("id", item.getString("id"));
			temp.put("memberid", item.getString("memberId"));
			temp.put("title", item.getString("name"));
			temp.put("createtime", item.getString("year") + "-" + item.getString("month"));
			temp.put("paperId", item.getString("paperId"));
			temp.put("start", item.getString("start"));
			temp.put("end", item.getString("end"));
			temp.put("disabled", item.getString("disabled"));
			temp.put("examinated", item.getString("examinated"));

			queryWorkingTempArray.add(temp);
		}
		studyWorkingObj.put("total", Math.ceil(studyWorkingArray.size() * 1.0 / nRowsCount));
		studyWorkingObj.put("page", request.getParameter("page"));
		studyWorkingObj.put("records", studyWorkingArray.size());
		studyWorkingObj.put("rows", queryWorkingTempArray);

		studyObj.put("array", nowArray);
		studyObj.put("data", studyTempArray);
		studyObj.put("records", studyArray.size());
		studyObj.put("total", Math.ceil(studyArray.size() * 1.0 / nRowsCount)); // 一页显示的数量倍数
//		studyObj.put("totalNum", studyArray.size());

		logger.info("4-" + CommonHelper.getNew().toGMTString());
		resultObj.put("forStudy", studyObj);
		resultObj.put("queryStudyWorking", studyWorkingObj);

		return resultObj;
	}

	/**
	 * TODO 我的学习-查询考试内容
	 * 
	 * @param request
	 * @param id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExaminationPaperInner(HttpServletRequest request, String id) {
		 
		String type = request.getParameter("type");

		String parentId = request.getParameter("parentId");// courseExamination或者exmaination
		
		//查询是否存在缓存记录
		String datas=this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
				, RedisKeyEnum.tempExaminationResult+parentId+id+GlobalInfo.getUserInfo()));
		if(datas!=null) {
			JSONObject data=JSONObject.parseObject(datas);
			data.put("data", JSONArray.parse(data.getString("data")));
			data.put("isCache", true);
			return data;
		}
		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);
		
 

		if (examinationPaper.getTaskEnum() == Task_Enum.RANDOM) {
			// 随机考试
			try {
				return  getExaminationPaperInnerRandom(request, id);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1777")+"");
			}
		}

		String getExaminationPaperInnerKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,ExaminationPaper.class.getSimpleName() + id
				,"getExaminationPaperInnerKey" ); 
		
		//考卷题目变更
		//考卷基本信息变更
		
	
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName(), id  ),  getExaminationPaperInnerKey);
		
		//若存在题目乱序，则清空试卷缓存重新加载该试卷
		if(examinationPaper.getPaperRandom(parentId)) {
			
			this.redisStringUtil.delete(getExaminationPaperInnerKey);
		}
		
	
		JSONObject tempary =  JSONObject.parseObject( this.redisStringUtil.get(getExaminationPaperInnerKey,  RedisUtilBase.TEN_ONEDAY,  (dao)->{
			
			List<Question> questionList = examinationPaper.getQuestions();

			JSONObject ret = new JSONObject();

			JSONArray ary = new JSONArray();

			JSONObject questiongroup = null;

			int nGroupCount = 0;

			String[] numbers = { ""+LangHelper.getMessage("auto_1778")+"", ""+LangHelper.getMessage("auto_1779")+"", ""+LangHelper.getMessage("auto_1780")+"", ""+LangHelper.getMessage("auto_1781")+"", ""+LangHelper.getMessage("auto_1782")+"", ""+LangHelper.getMessage("auto_1783")+"", ""+LangHelper.getMessage("auto_1784")+"", ""+LangHelper.getMessage("auto_1785")+"", ""+LangHelper.getMessage("auto_1786")+"" };

			int nIndex = 0;
			
			//是否乱序
			try {
				if(examinationPaper.getPaperRandom(parentId)) {
					
					Collections.shuffle(questionList);
				}
			} catch (Exception e) {
				
				logger.error("paperRandom error");
			}

			double totalScore = 0;
			if(examinationPaper.getAutoGroup()!=null&&examinationPaper.getAutoGroup())
			{
				List<ExaminationPaperSettingNode> e_nodes = examinationPaper.getExaminationPaperSettingNodes();
		
				for (ExaminationPaperSettingNode examinationPaperSettingNode : e_nodes) {
		
					int typeNumber = 0;
					double typeTotalScore = 0;
					questiongroup = new JSONObject();
					JSONArray childidAry = new JSONArray();
					
					for (Question question : questionList) {
		
						if (examinationPaperSettingNode.getQuestionType().equals(question.getQuestionType())) {
							// 按题目计算总分
							totalScore += question.getScore();
							typeTotalScore += question.getScore();
		
							childidAry.add(question.getId());
							
							if (typeNumber == 0) {
								questiongroup.put("title", numbers[nGroupCount++] + question.getTypeText());
								ary.add(questiongroup);
							}
							typeNumber++;
							JSONObject temp = question.getJsonData();
							temp.put("no", ++nIndex);
							temp.put("fortype", "Examination");
		
							ary.add(temp);
						}
		
					}
					if (questiongroup != null) {
						questiongroup.put("questionnumber", typeNumber);
						questiongroup.put("no", "0");
						questiongroup.put("questiontype", "questionGroup");
						questiongroup.put("groupQuestiontype",examinationPaperSettingNode.getQuestionType());
						questiongroup.put("totalscore", typeTotalScore);
						questiongroup.put("childids", childidAry);
		
					}
		
				}

			}
			else
			{
				for(Question question : questionList)
				{
					totalScore += question.getScore();
					JSONObject temp = question.getJsonData();
					temp.put("no", ++nIndex);
					temp.put("score", question.getScore());
					temp.put("fortype", "Examination");
					
					ary.add(temp);
				}
			}
			ret.put("nIndex", nIndex);
			ret.put("totalScore", totalScore);
			ret.put("data", ary);
			return ret.toJSONString();
			
			
		}));
		 
		
		JSONObject ret = new JSONObject();
		long examinationTime=0;
		double passmark=0;
		ret.put("data", tempary.getJSONArray("data"));

		int nIndex =  tempary.getIntValue("nIndex");

		
		double totalScore =  tempary.getIntValue("totalScore");
		
		ret.put("state",examinationPaper.getAnswerState()!=null ?String.valueOf( examinationPaper.getAnswerState().ordinal()) : "");
				
		ret.put("autoGroup", examinationPaper.getAutoGroup());
		
		ret.put("openStrategy", examinationPaper.getOpenStrategy());
		
		ret.put("scoreStrategy", examinationPaper.getScoreStrategy());
	 
		ret.put("strategyScore", examinationPaper.getStrategyScore());
		
		ret.put("examinationProfile", examinationPaper.getProfile());
		
		//返回头像封面路径
		ret.put("emheader", dao.findById(GlobalInfo.getUserInfo(), Employee.class).getHeadportraitUrlServerPath());
		
		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(parentId);

			ret.put("examinationTime", examination.getExaminationTime());

			ret.put("examinationTitle", examination.getName());
			
			examinationTime=examination.getExaminationTime();	
			
			ret.put("_totalquestion", nIndex);
			ret.put("_totalScore", totalScore);
			ret.put("_passmark", examination.getPassmark());
			ret.put("_time", examinationTime == 0?"":examinationTime / 60 / 1000);
			
			ret.put("canCheckBack",examination.getBackChackPermission());
			ret.put("forbidOper",examination.getForbidOper());
			ret.put("openAI", examination.getOpenAI());

			passmark=examination.getPassmark();
			
			

		} else if (type.equals("forCourse")) {

			CourseTaskExamination courseTaskExamination = (CourseTaskExamination) courseTaskBaseDao.findById(parentId);
			long eTime = 0;

			String title = "";
			if (courseTaskExamination != null) {

				eTime = courseTaskExamination.getExaminationTime();

				title = courseTaskExamination.getTitle();
				examinationTime=eTime;
				ret.put("examinationTime", eTime);

				ret.put("examinationTitle", title);
				ret.put("needsign", courseTaskExamination.getNeedSign() != null ? (courseTaskExamination.getNeedSign() ? "1" : "0") : "0");
				
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("_passmark", courseTaskExamination.getPassRate());
				ret.put("_time", examinationTime == 0?"":examinationTime / 60 / 1000);
				 
				ret.put("state",courseTaskExamination.getAnswerState() !=null ? String.valueOf( courseTaskExamination.getAnswerState().ordinal()) : "");
				ret.put("canCheckBack",courseTaskExamination.getBackChackPermission());
				ret.put("forbidOper",courseTaskExamination.getForbidOper());
			}
			else
			{
				ret.put("examinationTime", "");

				ret.put("examinationTitle", examinationPaper.getName());
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				
				ret.put("examinationQuestionDesc",
						String.format(""+LangHelper.getMessage("auto_1787")+"%d"+LangHelper.getMessage("auto_1788")+"%.1f"+LangHelper.getMessage("auto_1790")+"", nIndex, totalScore));
							 
				
				
			}
			
		} else if (type.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(parentId, CompProcess.class);
			Examination examination = null;
			for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
				if (examination != null) {
					break;
				}
				for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
					if (task.getExamination().getPaper().getId().equals(examinationPaper.getId())) {
						examination = task.getExamination();
						break;
					}
				}
			}
			if (examination != null) {
				examinationTime = examination.getExaminationTime();
				ret.put("examinationTime", examinationTime);
				ret.put("examinationTitle", examination.getName());
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("_passmark", examination.getPassmark());
				ret.put("_time", examinationTime == 0 ? "" : examinationTime / 60 / 1000);
				ret.put("canCheckBack", examination.getBackChackPermission());
				ret.put("forbidOper", examination.getForbidOper());
				passmark = examination.getPassmark();
			} else {
				ret.put("examinationTime", "");
				ret.put("examinationTitle", examinationPaper.getName());
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("examinationQuestionDesc",
						String.format(LangHelper.getMessage("auto_1787") + "%d" + LangHelper.getMessage("auto_1788") + "%.1f" + LangHelper.getMessage("auto_1790"), nIndex, totalScore));
			}
		} else {
			
			ret.put("examinationTime", "");
			ret.put("examinationTitle", examinationPaper.getName());
			ret.put("_totalquestion", nIndex);
			ret.put("_totalScore", totalScore);
			ret.put("examinationQuestionDesc",
			String.format(""+LangHelper.getMessage("auto_1787")+"%d"+LangHelper.getMessage("auto_1788")+"%.1f"+LangHelper.getMessage("auto_1790")+"", nIndex, totalScore));
		}
	
		//String.format("%.2f",(passmark / 100d * totalScore))
		
		return ret;
	}

	/**
	 * TODO 我的学习-查询随机考试内容
	 * 
	 * @param request
	 * @param id
	 * @return
	 * @throws Exception
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExaminationPaperInnerRandom(HttpServletRequest request, String id) throws Exception {
		// TODO Auto-generated method stub
		// Examination examination = examinationDao.findById(id);
		String rootId = request.getParameter("rootId");// 根父类id course或者examination

		String parentId = request.getParameter("parentId");// 试卷父类 courseExamination或者examination

		String type = request.getParameter("type");
		
		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);
		

		// 根据试卷配置随机生成题目
		// String paper=examinationPaper.getPaperSetting();

		
		logger.info("1-" + CommonHelper.getNew().toGMTString());
		List<Question> questionList = getQuestionByParentId(this.redisListUtil, rootId, type);
		logger.info("2-" + CommonHelper.getNew().toGMTString());
		List<Question> questionBackList = new ArrayList<>();

		List<ExaminationPaperSettingNode> es_nodes = examinationPaper.getExaminationPaperSettingNodes();

		JSONObject ret = new JSONObject();

		JSONArray ary = new JSONArray();

		Difficult paperDifficult = examinationPaper.getDifficult();// 随机试卷难度

		for (ExaminationPaperSettingNode object : es_nodes) {

			int questionNumber = object.getNumber();

			if (questionNumber == 0) {
				continue;
			}
			List<Question> qList = new ArrayList<>();

			String questionType = object.getQuestionType();

			// 多态判断,难度过滤,随机试卷生成外部引用过滤
			qList = questionList.stream()
					.filter((Question x) -> x.getQuestionType().equals(questionType)
							&& (x.getDifficult() == paperDifficult || paperDifficult == Difficult.UNLIMIT)
							&& (!x.getHasRefOtherQuestion()))
					.collect(Collectors.toList());
			
			//按标签过滤 问题标签包含set中的id
			Map<String, Integer> tagMap=object.getTag();
			List<Question> tagList = new ArrayList<>();
			Set<String> tag_Set=tagMap.keySet();
			//随机数过滤题目，若存在标签则根据标签过滤
			List<Question> backList = new ArrayList<Question>();
			Random random = new Random();
			if(tag_Set.size()!=0) {
					//过滤出该行所有标签题目
					for (Question q : qList) {
						
						for (DataDictionaryItem d : q.getTags()) {
							
							boolean isDump=false;
							for (String tagid : tag_Set) {
								
								if(d.getId().equals(tagid)) {
									
									tagList.add(q);
									isDump=true;
									break;
								}
							}
							if(isDump) {
								break;
							}
						}
					}
					//qList=tagList;
					//根据所选key随机获取指定数量题目
					int tagQuestNumber=0;
					for (String tagid : tag_Set) {
						int tagNumber=tagMap.get(tagid);
						
						List<Question> tagQuestions=new ArrayList<>();
						//过滤出某一标签题目
						for (Question q : tagList) {
							
							if(q.getTags().contains(dao.findById(tagid, DataDictionaryItem.class))) {
								tagQuestions.add(q);
							};
						}
						if(tagQuestions.size()<tagNumber) {
							
							tagNumber=tagQuestions.size();
						}
						for (int i = 0; i < tagNumber; i++) {
							//随机数的范围为0-list.size()-1
							//标签选择题目数量大于题目数量跳出
							tagQuestNumber++;
							if(tagQuestNumber>questionNumber) {
								break;
							}
							int target = random.nextInt(tagQuestions.size());
	
							backList.add(tagQuestions.get(target));
							
							qList.remove(tagQuestions.get(target));
							
							tagQuestions.remove(target);
							
							tagList.remove(target);
						}	
					}
					//返回题目数量少于设置数量，则随机添加
					if(backList.size()<questionNumber) {
						int lackCount=questionNumber-backList.size();
						for (int i = 0; i < lackCount; i++) {
							if(qList.size() == 0)
							{
								continue;
							}
							int target = random.nextInt(qList.size());
							backList.add(qList.get(target));
							qList.remove(target);
						}
					}
				}else {//无标签过滤

					if (questionNumber > qList.size()) {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage(questionType) + ":"+LangHelper.getMessage("auto_1793")+"");
					}
					int backSum = 0;
	
					if (qList.size() >= questionNumber) {
	
						backSum = questionNumber;
	
					} else {
	
						backSum = qList.size();
					}
					for (int i = 0; i < backSum; i++) {
						//随机数的范围为0-list.size()-1
						if(qList.size() == 0)
						{
							continue;
						}
						
						int target = random.nextInt(qList.size());
	
						backList.add(qList.get(target));
	
						qList.remove(target);
					}
			}
		
			for(int t=0; t<backList.size(); ++t)
			{
				Question qClone=backList.get(t).cloneQuestion(null, dao,false);
				
				if (qClone.getQuestionType().equals(Question_Enum.SingleQuestion.toString())
						|| qClone.getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
						|| qClone.getQuestionType().equals(Question_Enum.TrueOrFalseQuestion.toString())

				) {
					//和固定试卷统一分数设置为0则使用题库本身设置分数
					if(object.getScore()>0) {
						qClone.setScore(object.getScore());
					}
				}
				
			//	dao.save(qClone);
				
				
				this.redisStringUtil.set(
						RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "randomExam" +qClone.getId() ),
						
						
						qClone.getJsonData().toJSONString(), 
						RedisUtilBase.ONEWEEK);
				
				questionBackList.add(qClone);
				
				
			}
			//questionBackList.addAll(backList);
		}
		logger.info("3-" + CommonHelper.getNew().toGMTString());
		
		String[] numbers = { ""+LangHelper.getMessage("auto_1778")+"", ""+LangHelper.getMessage("auto_1779")+"", ""+LangHelper.getMessage("auto_1780")+"", ""+LangHelper.getMessage("auto_1781")+"", ""+LangHelper.getMessage("auto_1782")+"", ""+LangHelper.getMessage("auto_1783")+"", ""+LangHelper.getMessage("auto_1784")+"", ""+LangHelper.getMessage("auto_1785")+"", ""+LangHelper.getMessage("auto_1786")+"" };

		JSONObject questiongroup = new JSONObject();

		int nGroupCount = 0;
		

		double totalScore = 0;
		//int typeTotalScore = 0;
		int nIndex = 0;
		if(examinationPaper.getAutoGroup()!=null&&examinationPaper.getAutoGroup())
		{
			List<ExaminationPaperSettingNode> e_nodes = examinationPaper.getExaminationPaperSettingNodes();
	
			for (ExaminationPaperSettingNode examinationPaperSettingNode : e_nodes) {
	
				int typeNumber = 0;
				double typeTotalScore = 0;
				questiongroup = new JSONObject();
				for (Question question : questionBackList) {
	
					if (examinationPaperSettingNode.getQuestionType().equals(question.getQuestionType())) {
						// 按题目计算总分
						totalScore += question.getScore();
						typeTotalScore += question.getScore();
	
						if (typeNumber == 0) {
							questiongroup.put("title", numbers[nGroupCount++] + question.getTypeText());
							ary.add(questiongroup);
						}
						typeNumber++;
						JSONObject temp = question.getJsonData();
						temp.put("no", ++nIndex);
						temp.put("fortype", "Examination");
	
						ary.add(temp);
					}
	
				}
				if (questiongroup != null) {
					questiongroup.put("questionnumber", typeNumber);
					questiongroup.put("no", "0");
					questiongroup.put("questiontype", "questionGroup");
					questiongroup.put("groupQuestiontype",examinationPaperSettingNode.getQuestionType());
					questiongroup.put("totalscore", typeTotalScore);
	
				}
	
			}

		}
		else
		{
			for(Question question :questionBackList)
			{
				totalScore += question.getScore();
				JSONObject temp = question.getJsonData();
				temp.put("no", ++nIndex);
				temp.put("score", question.getScore());
				temp.put("fortype", "Examination");
				
				ary.add(temp);
			}
		}
		logger.info("4-" + CommonHelper.getNew().toGMTString());
		/*
		 * String strPerQuestionType = ""; int nIndex = 0; int typeNumber = 0; for
		 * (Question question : questionBackList) {
		 * 
		 * Question clone_question = question.cloneQuestion(dao);
		 * 
		 * 
		 * if(!strPerQuestionType.equals(question.getQuestionType())) {
		 * 
		 * if(!strPerQuestionType.isEmpty()) { questiongroup.put("questionnumber",
		 * typeNumber); questiongroup.put("no", "0"); questiongroup.put("questiontype",
		 * "questionGroup"); questiongroup.put("totalscore", typeTotalScore);
		 * 
		 * }
		 * 
		 * strPerQuestionType = question.getQuestionType(); typeNumber = 0;
		 * typeTotalScore = 0; questiongroup.put("title", numbers[nGroupCount++] +
		 * question.getTypeText()); ary.add(questiongroup);
		 * 
		 * } //else
		 * 
		 * totalScore += question.getScore(); typeTotalScore += question.getScore();
		 * 
		 * typeNumber++; JSONObject temp = question.getJsonData(); temp.put("no",
		 * ++nIndex); temp.put("fortype", "Examination");
		 * 
		 * // 题目复制 分数赋值
		 * 
		 * dao.save(clone_question);
		 * 
		 * ary.add(temp); }
		 */
		
		/*
		 * questiongroup.put("questionnumber", typeNumber); questiongroup.put("no",
		 * "0"); questiongroup.put("questiontype", "questionGroup");
		 * questiongroup.put("totalscore", typeTotalScore);
		 */
		ret.put("examinationProfile", examinationPaper.getProfile());
		ret.put("autoGroup", examinationPaper.getAutoGroup());
		ret.put("data", ary);
		ret.put("state",examinationPaper.getAnswerState()!=null ? String.valueOf( examinationPaper.getAnswerState().ordinal()) :"");		
		ret.put("emheader", dao.findById(GlobalInfo.getUserInfo(), Employee.class).getHeadportraitUrlServerPath());

		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(parentId);

			ret.put("examinationTime", examination.getExaminationTime());

			ret.put("examinationTitle", examination.getName());
			
			
			ret.put("_totalquestion", nIndex);
			ret.put("_totalScore", totalScore);
			ret.put("_passmark", examination.getPassmark());
			ret.put("_time", examination.getExaminationTime()  == 0?"":examination.getExaminationTime()  / 60 / 1000);
			
			
		/*	ret.put("examinationQuestionDesc",
					String.format(""+LangHelper.getMessage("auto_1787")+"%d"+LangHelper.getMessage("auto_1788")+"%.1f"+LangHelper.getMessage("auto_1789")+"%.1f"+LangHelper.getMessage("auto_1790")+", %s", nIndex, totalScore,
							totalScore > 0 ?(examination.getPassmark() / 100d * totalScore):0,
									examination.getExaminationTime() == 0 ? ""
									: (String.format(""+LangHelper.getMessage("auto_1791")+"%s"+LangHelper.getMessage("auto_1792")+"",
											examination.getExaminationTime() / 60 / 1000))));
			
*/
		} else if (type.equals("forCourse")) {

			CourseTaskExamination courseTaskExamination = (CourseTaskExamination) courseTaskBaseDao.findById(parentId);

			if(courseTaskExamination != null)
			{
				ret.put("examinationTime", courseTaskExamination.getExaminationTime());

				ret.put("examinationTitle", courseTaskExamination.getTitle());

				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("_passmark", courseTaskExamination.getPassRate());
				ret.put("_time", courseTaskExamination.getExaminationTime()  == 0?"":courseTaskExamination.getExaminationTime()  / 60 / 1000);

				ret.put("state",courseTaskExamination.getAnswerState()!=null ? String.valueOf( courseTaskExamination.getAnswerState().ordinal()) :"");
				ret.put("needsign", courseTaskExamination.getNeedSign() != null ? (courseTaskExamination.getNeedSign() ? "1" : "0") : "0");

				/*ret.put("examinationQuestionDesc",
						String.format(""+LangHelper.getMessage("auto_1787")+"%d"+LangHelper.getMessage("auto_1788")+"%.1f"+LangHelper.getMessage("auto_1789")+"%.1f"+LangHelper.getMessage("auto_1790")+", %s", nIndex, totalScore,
								totalScore > 0 ?(courseTaskExamination.getPassRate() / 100d * totalScore):0,
										courseTaskExamination.getExaminationTime() == 0 ? ""
										: (String.format(""+LangHelper.getMessage("auto_1791")+"%s"+LangHelper.getMessage("auto_1792")+"",
												courseTaskExamination.getExaminationTime() / 60 / 1000))));
				*/
			}
			else
			{
				ret.put("examinationTime", "");

				ret.put("examinationTitle", examinationPaper.getName()  );
			//	ret.put("examinationQuestionDesc",
				//		String.format(""+LangHelper.getMessage("auto_1787")+"%d"+LangHelper.getMessage("auto_1788")+"%.1f"+LangHelper.getMessage("auto_1790")+"", nIndex, totalScore));
				
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
			//	ret.put("_passmark", courseTaskExamination.getPassRate());
			//	ret.put("_time", courseTaskExamination.getExaminationTime()  == 0?"":courseTaskExamination.getExaminationTime()  / 60 / 1000);
			}
		} else if (type.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(parentId, CompProcess.class);
			Examination examination = null;
			for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
				if (examination != null) {
					break;
				}
				for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
					if (task.getExamination().getPaper().getId().equals(examinationPaper.getId())) {
						examination = task.getExamination();
						break;
					}
				}
			}
			if (examination != null) {
				ret.put("examinationTime", examination.getExaminationTime());
				ret.put("examinationTitle", examination.getName());
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("_passmark", examination.getPassmark());
				ret.put("_time", examination.getExaminationTime() == 0 ? "" : examination.getExaminationTime() / 60 / 1000);
				ret.put("canCheckBack", examination.getBackChackPermission());
				ret.put("forbidOper", examination.getForbidOper());
				ret.put("openAI", examination.getOpenAI());

			} else {
				ret.put("examinationTime", "");
				ret.put("examinationTitle", examinationPaper.getName());
				ret.put("_totalquestion", nIndex);
				ret.put("_totalScore", totalScore);
				ret.put("examinationQuestionDesc",
						String.format(LangHelper.getMessage("auto_1787") + "%d" + LangHelper.getMessage("auto_1788") + "%.1f" + LangHelper.getMessage("auto_1790"), nIndex, totalScore));
			}
		}
		logger.info("5-" + CommonHelper.getNew().toGMTString());

		return ret;
	}
	public List<Question> randomList(){
		
		return null;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateExaminationPaperQuestionScore(HttpServletRequest request, String id) {
		// TODO Auto-	rated method stub
		//Question question = questionDao.findById(id);
		JSONArray ary = JSONArray.parseArray(id);
		String doubleString = request.getParameter("score");

		double score = (doubleString == null) ? 0 : Double.parseDouble(doubleString);

		for (Object object : ary) {
			String qid=object.toString();
			Question question = questionDao.findById(qid);
			question.setScore(score);
		}
		
		if(request.getParameter("parentId") != null)
		{
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName() ,request.getParameter("parentId")));
		}
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationQuestion(HttpServletRequest request, String id) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));

		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		// List<Question> questionList = questionDao.findByHQL("from Question where
		// questionRepositoryType=?0",0,1000,"0");
		// List<Question> questionList = questionDao.findByHQL("from Question where
		// questionRepositoryType="+QuestionRepositoryType_Enum.考试.ordinal());
		List<Question> questionList = examinationDao.findById(id).getQuestionList();

		nTotalCount = questionList.size();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < questionList.size(); ++i) {

			DataRow oRow = oTable.newRow();

			Question question = questionList.get(i);

			if (question == null) {
				continue;
			}
			oRow.setValue("id", question.getId());

			oRow.setValue("no", i + 1);

			oRow.setValue("type", question.getTypeText());

			oRow.setValue("name", question.getTitle());

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addExaminationQuestion(HttpServletRequest request) {

		Examination examination = examinationDao.findById(request.getParameter("id"));

	 
		SingleSelectQuestion oSingleSelectQuestion = new SingleSelectQuestion();

	 
		oSingleSelectQuestion.parse(request,dao);
		questionDao.save(oSingleSelectQuestion);

		examination.getQuestionList().add(oSingleSelectQuestion);

		examinationDao.save(examination);

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteExaminationQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id = request.getParameter("id");

		Question question = questionDao.findById(id);

		questionDao.delete(question);

		return OperResult.CreateResult(OperResult.Success);
	}
	// ########################################################################################
	// 答卷、成绩报告、详细信息

	@Autowired
	private AIUtil aiUtil;
	/**
	 * 考试-提交试卷
	 * 
	 * @param request
	 * @param id
	 * @return
	 * @throws Exception
	 */
	public JSONObject submitExamination(HttpServletRequest request, String id) throws Exception {

        String taskid = UUID.randomUUID().toString();

        Map<String, Object> data = new HashMap<String, Object>();
        Map<String, String[]> examData = request.getParameterMap();

        data.put("taskid", taskid);
        data.put("data", examData);
        this.mQSender.send(ExaminationMessageReceiver.subExaminationTopic,
                "sim",
                data);

        String exminationId = CommonHelper.getParam(examData, "parentId");

        String refKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName(),
                exminationId + taskid + GlobalInfo.getUserInfo() + "_submitExamination_over");
        String examKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName(),
                exminationId + GlobalInfo.getUserInfo() + "_submitExamination");

        this.redisStringUtil.createRefKey(refKey, examKey);
        this.redisStringUtil.set(examKey, examKey, RedisUtilBase.ONEDAY);
        // 考试提交操作日志
        Examination examination = dao.findById(exminationId, Examination.class);
        JSONArray logArray = new JSONArray();
        logArray.add(LangHelper.getMessage("4000_43") + ":" + examination.getCode());
        logArray.add(LangHelper.getMessage("auto_1808") + ":" + examination.getName());
        logArray.add(LangHelper.getMessage("auto_1409") + ":"
                + CommonHelper.formatTimestampToDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
        this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1794",
                logArray.toJSONString());

        JSONObject resultObj =new JSONObject();
		resultObj.put("taskid", taskid);
		resultObj.put("desc", logArray.toJSONString());
		
        return OperResult.onlyCreateResult(OperResult.Success, resultObj);

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void updateCompleteCredit(ExaminationReport report) {
		 if(report.getExamination()!=null&& (report.getExamination().getInductionSystemTrain()!=null  || report.getExamination().getStudyGRTask()!=null )) {
			 if(report.isPass()) {
				trainWebServer.createCompleteCredit(dao.getSession(), report.getExamination().getInductionSystemTrain(), report.getEmployee(), report.getExamination());
			 }
		 }
	}
	public JSONObject submitReport(Map<String, String[]> request, Session session, ExaminationPaper examinationPaper,
			ExaminationReport examinationReport,JSONObject inputPara) throws Exception{
		
		JSONObject workflowret = new JSONObject();
		if(inputPara!=null) {
			workflowret=inputPara;
		}
		examinationReport.setExaminationPaper(examinationPaper);
		// examinationReport.setExaminationMember(exafminationMember);

		examinationReport.setId(UUID.randomUUID().toString());

		String dataString = CommonHelper.getParam( request,"data");

		JSONArray ary = dataString == null ? new JSONArray() :JSONArray.parseArray(dataString);

		List<Answer> answerList = examinationReport.getAnswerList();

		if (answerList != null) {

			examinationReport.getAnswerList().clear();

		}
		List<Answer> answers = new ArrayList<Answer>();

		double scoreGet = 0;
		boolean hasNeedCheQues=false;

		for (int i = 0; i < ary.size(); ++i) {
			JSONObject temp = ary.getJSONObject(i);

			if (temp.getString("questiontype").equals("questionGroup")) {
				continue;
			}
			String strQuestionData = this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "randomExam" + temp.getString("id")));

			Question question = null;

			if (strQuestionData == null) {

				question = dao.findById(session, temp.getString("id"), Question.class);
			} else {

				question = Question.createFromJsonData(JSON.parseObject(strQuestionData));
			}

			Answer answer = question.createAnswer(session, temp, baseDaoNoGenerics);

			answer.setExaminationReport(examinationReport);

			if (strQuestionData != null) {

				answer.setQuestion(null);

				answer.setQuestionJsonData(strQuestionData);
			}
			dao.save(session, answer);

			answers.add(answer);

			if (question.getQuestionType().equals(Question_Enum.MeterialQuestion.toString()) ||
					question.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())) {

				hasNeedCheQues=true;
			}
		}
		//加入AI阅卷功能
		try {
			
			if( hasNeedCheQues  && ( aiUtil.isAi_open()   ||  examinationReport.isOpenAI() )){

				JSONArray questAndAnswers=new JSONArray();

				List<Answer> m_Answers=new ArrayList<>();

                for (Answer as : answers) {

                    Question qt = as.getQuestion();

                    if (qt.getQuestionType().equals(Question_Enum.MeterialQuestion.toString()) ||
                            qt.getQuestionType().equals(Question_Enum.QuestAndAnswer.toString())) {

                        JSONObject requestData = new JSONObject();

                        requestData.put("total_mark", qt.getScore());

						//正则表达式去除网页标签，后续前端优化
                        requestData.put("question", qt.getTitle().replaceAll("<[^>]*>", ""));

                        //去掉字符串两端的空白字符和换行符被移除
                        requestData.put("answer", qt.getAnalyze()!=null?qt.getAnalyze().replaceAll("^[\\s\\n]+|[\\s\\n]+$", ""):"");
                      //去掉字符串两端的空白字符和换行符被移除
                        requestData.put("user_answer", as.getAnswerText() != null ? as.getAnswerText().replaceAll("^[\\s\\n]+|[\\s\\n]+$", "") :"");

                        questAndAnswers.add(requestData);

						m_Answers.add(as);
                    }
                }
				String ai_Task_id=aiUtil.ai_Marks(questAndAnswers);
				//获取AI判断评分
				JSONArray ai_Scores=aiUtil.waitForMark(ai_Task_id);
				for (int i = 0; i < ai_Scores.size(); ++i) {

					JSONObject marks=ai_Scores.getJSONObject(i);

					Double ai_Score=marks.getDouble("mark");

					if (i < m_Answers.size()) {
						Answer answerToUpdate = m_Answers.get(i);
						if(ai_Score>answerToUpdate.getQuestion().getScore()){
							ai_Score=answerToUpdate.getQuestion().getScore();
						}
						
						answerToUpdate.setAiScore(ai_Score);  //AI评分
						//是否需要手动评分
						if( !aiUtil.isAi_exam_manual_review()){
							answerToUpdate.setScore(ai_Score);  // 设置AI给出的分数
						}
						
						dao.update(session, answerToUpdate);
						// 可选：可以在这里记录或打印结果
						logger.info("Answer ID: " + answerToUpdate.getId() + " 被赋予了AI评分: " + ai_Score);
					}
				}
				
				if(!aiUtil.isAi_exam_manual_review()){
					hasNeedCheQues=false;
				}				
				
				
			}
		}catch (Exception e){
			logger.error("AI mark error:"+e.getMessage());
		}
		long startTime=CommonHelper.getParam( request,"startTime")!=null?Long.parseLong(CommonHelper.getParam( request,"startTime")):0;
		long endTime=CommonHelper.getParam( request,"endTime")!=null?Long.parseLong(CommonHelper.getParam( request,"endTime")):0;
		
		examinationReport.setAnswerList(answers);
		
		examinationReport.updateHasWrong(dao,session);
		
		scoreGet  =   examinationReport.calcScore(session,dao);

		examinationReport.setStartTime(new Timestamp(startTime));

		examinationReport.setEndTime(new Timestamp(endTime));

		examinationReport.setEmployee(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));

		examinationReport.setNowScore(session,scoreGet);
		// 判断是否存在需要批阅的题目，设置批阅状态
		if (CommonHelper.getParam( request,"isExercise") != null) {
			hasNeedCheQues=false;//练习不需要批改
			examinationReport.setReportType(Report_type.PRECISE);
		}else {
			examinationReport.setReportType(Report_type.EXAMINATION);
		}
		/*
		 * List<Question> needCheckQuestions =
		 * examinationPaper.getQuestions().stream().filter(x -> //
		 * x.getInnerType()==Question_Enum.FillQuestion|| x.getQuestionType() ==
		 * Question_Enum.MeterialQuestion.toString() || x.getQuestionType() ==
		 * Question_Enum.QuestAndAnswer.toString()).collect(Collectors.toList());
		 * 
		 * if (needCheckQuestions == null || needCheckQuestions.size() == 0) {
		 */
		if(!hasNeedCheQues) {
			examinationReport.setMarkingState(true);

		} else {

			Map<String, String[]> param = new HashMap<String, String[]>();

			param.put("wfid", new String[1]);
			param.put("TableType", new String[1]);

			param.get("TableType")[0] = ApplyCheckExaminationTable.tableName;

		//	param.put("actionStartId", new String[1]);
			//param.get("actionStartId")[0] = examinationReport.getExaminationPaper().getApplyworkFlowID();

			param.put("oper", new String[1]);
			param.get("oper")[0] = TableOperResult.sub;

			param.put("typeid", new String[1]);
			param.get("typeid")[0] = "ffff";

			param.put("_creater", new String[1]);
			param.get("_creater")[0] = "";

			param.put("examinationReportid", new String[1]);
			param.get("examinationReportid")[0] = examinationReport.getId();

			param.put("nextdeal", new String[1]);
			param.get("nextdeal")[0] = CommonHelper.getParam( request,"nextdeal");
 			
			param.put("signUrl", new String[1]);
			param.get("signUrl")[0] = CommonHelper.getParam( request,"signUrl");
			
			dao.save(session, examinationReport);//先保存，不然工作流初始化报空指针
			try {
				workflowret = trainWebServer.getMediator().dealWorkFlow(session, param);
				
			} catch (Exception ep) {
					//返回工作流是否需要下一步
				ep.printStackTrace();
				throw ep;
			}
			
		}
		workflowret.put("examinationReportid", examinationReport.getId());
		return workflowret;
	}
	/**
	 * TODO 获取成员详细报告
	 * 
	 * @param request
	 * @param id      考试或者报告id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExaminationReport(HttpServletRequest request, String id, String memberId) {

		Examination examination = examinationDao.findById(id);

		ExaminationReport examinationReport = new ExaminationReport();

		ExaminationPaper examinationPaper = new ExaminationPaper();
		
		if (examination == null) {

			examinationReport = examinationReportDao.findById(id); 
			examinationPaper = examinationReport.getExaminationPaper(); 
		} else {
		 
			examinationPaper = examination.getPaper();

			ExaminationMember examinationMember = examinationMemberDao.findById(memberId);

			String emID = "";

			if (examinationMember == null) {

				emID = memberId;

			} else {

				emID = examinationMember.getEmployee().getId();

			}
			List<ExaminationReport> examinationReportListFilter = examination.getEmployeeReportList(emID,true);// getExaminationReportList();

			if (examinationReportListFilter != null) {

				examinationReport = (examinationReportListFilter.size() != 0)
						? examinationReportListFilter.get(examinationReportListFilter.size() - 1)
						: null;

			}
		}

		if (examinationReport == null) {
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1795")+"");
		}
		
		String querygetExaminationReportKey = RedisKeyFactory.createKey(
				RedisKeyFactory.TRAINWEB,ExaminationReport.class.getSimpleName()   ,
				examinationReport.getId()+	"getExaminationReport" ); 
		
		//关联试卷变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationReport.class.getSimpleName() , examinationReport.getId()  ),  querygetExaminationReportKey);
	
		//关联考生姓名变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, Employee.class.getName() , examinationReport.getEmployee().getId()  ),  querygetExaminationReportKey);
		
		//关联考卷变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ),  querygetExaminationReportKey);
			
		String examinationId=  "";
		if(examination != null) {
			examinationId =examination.getId();
		}else if(examinationReport != null && examinationReport.getExamination() != null){
			examinationId = examinationReport.getExamination().getId();
		}
		//关联考试变更
		if(!examinationId.isEmpty()) {
			this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					Examination.class.getSimpleName() ,  examinationId ),  querygetExaminationReportKey);
		}
 
		 final ExaminationReport examinationReportTemp =    examinationReport ; 
		 final ExaminationPaper examinationPaperTemp =    examinationPaper ; 
		 
		 JSONObject ret = JSONObject.parseObject( this.redisStringUtil.get(querygetExaminationReportKey,  RedisUtilBase.ONEWEEK,  (dao)->{
			 
			 JSONObject examinationReportJson = new JSONObject();
			 
			 List<Answer> answerList = examinationReportTemp.getAnswerList();

				examinationReportJson.put("examinationTitle", examinationPaperTemp.getName());

				examinationReportJson.put("number", examinationReportTemp.getQuestionNumber());

				examinationReportJson.put("startTime", examinationReportTemp.getStartTime().toString());

				examinationReportJson.put("submitTime", examinationReportTemp.getEndTime().toString());
				
				examinationReportJson.put("autoGroup", examinationPaperTemp.getAutoGroup() != null ? examinationPaperTemp.getAutoGroup() : false);
				
				int nGroupCount = 0;
				
				String[] numbers = { ""+LangHelper.getMessage("auto_1778")+"", ""+LangHelper.getMessage("auto_1779")+"", ""+LangHelper.getMessage("auto_1780")+"", ""+LangHelper.getMessage("auto_1781")+"", ""+LangHelper.getMessage("auto_1782")+"", ""+LangHelper.getMessage("auto_1783")+"", ""+LangHelper.getMessage("auto_1784")+"", ""+LangHelper.getMessage("auto_1785")+"", ""+LangHelper.getMessage("auto_1786")+"" };

				int nIndex = 0;
				double totalScore = 0;
				JSONObject questiongroup = null;
				String lastQuestionType = "";
				JSONArray ary = new JSONArray();
				if(examinationPaperTemp.getAutoGroup()!=null&&examinationPaperTemp.getAutoGroup())
				{
					// 根据题目拿到回答
					List<ExaminationPaperSettingNode> e_nodes = examinationPaperTemp.getExaminationPaperSettingNodes();

					for (ExaminationPaperSettingNode examinationPaperSettingNode : e_nodes) {
			
						int typeNumber = 0;
						double typeTotalScore = 0d;
						questiongroup = new JSONObject();
						JSONArray childidAry = new JSONArray();
						
						for (Answer answer : answerList) {
							Question question=answer.getQuestion();
							if (examinationPaperSettingNode.getQuestionType().equals(question.getQuestionType())) { 
								JSONObject temp = question.getJsonData();
								// 通过setAnswer添加正确状态
								answer.setAnswer(temp);
								
								if(answer.isIshiden())
								{
									continue;
								}
								
								// 按题目计算总分
								totalScore += question.getScore();
								typeTotalScore += question.getScore();
			
								childidAry.add(question.getId());
								if (typeNumber == 0) {
									questiongroup.put("title", numbers[nGroupCount++] + question.getTypeText());
									ary.add(questiongroup);
									
								}
								typeNumber++;
								
								// 题目是否显示答案
								temp.put("score", question.getScore());
								
								temp.put("hasAnswer", true);
			
								temp.put("model", examinationReportTemp.isMarkingState()?"resultview":"markingview");// 已批阅设置为结果查看模式
			
								temp.put("no", ++nIndex);
								
								temp.put("fortype", "Examination");
			
								ary.add(temp);
							}
			
						}
						if (questiongroup != null) {
							questiongroup.put("questionnumber", typeNumber);
							questiongroup.put("no", "0");
							questiongroup.put("questiontype", "questionGroup");
							questiongroup.put("groupQuestiontype",examinationPaperSettingNode.getQuestionType());
							questiongroup.put("totalscore", typeTotalScore);
							questiongroup.put("childids", childidAry);
			
						}
			
					}
				}else {
					for (Answer answer : answerList) {
							Question question=answer.getQuestion();
							
							JSONObject temp = question.getJsonData();
							// 通过setAnswer添加正确状态
							answer.setAnswer(temp);
							
							if(answer.isIshiden())
							{
								continue;
							}
							
							// 按题目计算总分
							totalScore += question.getScore();

						
							// 题目是否显示答案
							temp.put("score", question.getScore());
							
							temp.put("hasAnswer", true);

							temp.put("model", examinationReportTemp.isMarkingState()?"resultview":"markingview");// 已批阅设置为结果查看模式


							temp.put("no", ++nIndex);
							temp.put("fortype", "Examination");

							ary.add(temp);
					}
				}
				examinationReportJson.put("data", ary);

				examinationReportJson.put("allScore", String.format("%.1f", totalScore));

				examinationReportJson.put("getScore",  String.format("%.1f", examinationReportTemp.getNowScore()));

				examinationReportJson.put("state", examinationReportTemp.isPass() ? LangHelper.getMessage("auto_1773") : LangHelper.getMessage("auto_1774"));
				
				examinationReportJson.put("isPass", examinationReportTemp.isPass() ? "1" : "0");
				
				examinationReportJson.put("overLineScore", String.format("%.1f", examinationReportTemp.getOverLineScore()));
				
				examinationReportJson.put("examinationProfile", examinationPaperTemp.getProfile());
				
				return 	examinationReportJson.toJSONString();
		 }));
		ret.put("isMarking",examinationReportTemp.isMarkingState());
		ret.put("answer", !examinationPaperTemp.getHandleHiddenName()||examinationReportTemp.isMarkingState()?examinationReportTemp.getEmployee().getName():"***");
		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationSetting(HttpServletRequest request, String id) {
		Examination examination = examinationDao.findById(id);

		long examinationTime = examination.getExaminationTime();

		JSONObject settingJson = new JSONObject();

		settingJson.put("startTime", examination.getStartTime() == null ? "" : examination.getStartTime().toString());

		settingJson.put("deadline", examination.getDeadline() == null ? "" : examination.getDeadline().toString());

		settingJson.put("passmark", examination.getPassmark());

		settingJson.put("examinationTime", examinationTime / (60 * 1000));

		settingJson.put("state", String.valueOf( examination.getAnswerState().ordinal() ));
		
		settingJson.put("canCheckBack", examination.getBackChackPermission());

		settingJson.put("fixPemission", examination.getFixPermission());
		
		settingJson.put("profile", examination.getProfile());
		
		settingJson.put("situation", examination.getWorkSituation());
		
		settingJson.put("checkPermission", examination.getCheckPermission()!=null?examination.getCheckPermission():false);
		
		settingJson.put("canlookscore",  examination.getCanlookscore());
		
		settingJson.put("fixTime", examination.getFixTime()!=null?examination.getFixTime():0);
		
		settingJson.put("snapPemission", examination.getSnapPermission()!=null?examination.getSnapPermission():false);
		
		settingJson.put("snapTime", examination.getSnapTime()!=null?examination.getSnapTime():0);
		
		settingJson.put("switchPemission", examination.getSwitchPermission()!=null?examination.getSwitchPermission():false);
		
		settingJson.put("switchTime", examination.getSwitchTime()!=null?examination.getSwitchTime():0);
		
		settingJson.put("checkOnlinePemission", examination.getCheckOnlinePermission()!=null?examination.getCheckOnlinePermission():false);
		
		settingJson.put("checkOnlineTime", examination.getCheckOnlineTime()!=null?examination.getCheckOnlineTime():0); 		
		
		settingJson.put("directDeal",examination.getHandlersArray());
		
		settingJson.put("openAI", examination.getOpenAI());
		
		try {
			settingJson.put("canlookscoreDate",examination.getCanlookscoreDate()!=null?CommonHelper.formatTimestamp(examination.getCanlookscoreDate(), "yyyy-MM-dd HH:mm"):"");
			//禁止复制、粘贴、剪切
			settingJson.put("forbidOper", examination.getForbidOper());
			//试卷乱序
			settingJson.put("paperRandom", examination.getPaperRandom());
		} catch (ParseException e) {
			logger.error("selectExaminationSetting:canlookscoreDate error");
		}

		return settingJson;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateExaminationSetting(HttpServletRequest request, String id) throws ParseException {
		Examination examination = examinationDao.findById(id);
		if(examination.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		// 有学习记录禁止修改合格率
		if (request.getParameter("passmark") != null && examination.getPassmark() != Double.parseDouble(request.getParameter("passmark")) && examination.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0244"));
		}
		//数据库存储类型为sql.date只存储日期未存储时间，此时更新字段类型不会自动更新到数据。当前方案为time与date分离
		java.util.Date startTime = null;
		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
			startTime = CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm");
			examination.setStartTime(startTime);
		}else {
			examination.setStartTime(null);
		}

		java.util.Date deadline = null;

		if (request.getParameter("deadline") != null && !request.getParameter("deadline").isEmpty()) {

			deadline = CommonHelper.Paser(request.getParameter("deadline"), "yyyy-MM-dd HH:mm");
			examination.setDeadline(deadline);
		}else {
			examination.setDeadline(null);
		}

		String stateString = request.getParameter("answerState");

		AnswerState_enum state = AnswerState_enum.values()[Integer.parseInt(stateString)];
		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()
				&& request.getParameter("deadline") != null && !request.getParameter("deadline").isEmpty()) {
			if (startTime.getTime() > deadline.getTime()) {
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1798")+"");
			}
		}

		if (request.getParameter("examinationTime") != null) {
			long examinationTime = Long.parseLong(request.getParameter("examinationTime")) * 60 * 1000;// 以毫秒储存
			examination.setExaminationTime(examinationTime);
		}

		if (request.getParameter("passmark") != null) {
			examination.setPassmark(Double.parseDouble(request.getParameter("passmark")));
		}

		examination.setAnswerState(state);
		
		if(state.equals(AnswerState_enum.single)) {
			
			examination.setBackChackPermission(Boolean.parseBoolean(request.getParameter("canCheckBack")));
		}
		
		if (request.getParameter("situation") != null) {
			examination.setWorkSituation(request.getParameter("situation"));
		}
		
		examination.setFixPermission(Boolean.parseBoolean(request.getParameter("fixPemission")));
		
		examination.setFixTime(Integer.parseInt(request.getParameter("fixTime")));
		
		if (request.getParameter("snapPemission") != null) {
			examination.setSnapPermission(Boolean.parseBoolean(request.getParameter("snapPemission")));
		}
		
		if (request.getParameter("snapTime") != null) {
			examination.setSnapTime(Integer.parseInt(request.getParameter("snapTime")));
		}
		
		if (request.getParameter("openAI") != null) {
			examination.setOpenAI(Boolean.parseBoolean(request.getParameter("openAI")));
		}
		
		examination.setSwitchPermission(Boolean.parseBoolean(request.getParameter("switchPemission")));

		examination.setSwitchTime(Integer.parseInt(request.getParameter("switchTime")));
		
		examination.setCheckOnlinePermission(Boolean.parseBoolean(request.getParameter("checkOnlinePemission")));

		examination.setCheckOnlineTime(Integer.parseInt(request.getParameter("checkOnlineTime")));
		
		examination.setProfile(request.getParameter("profile"));
		
		examination.setCheckPermission(Boolean.parseBoolean(request.getParameter("checkPermission")));
		
		examination.setPaperRandom(Boolean.parseBoolean(request.getParameter("paperRandom")));
		
		examination.setForbidOper(Boolean.parseBoolean(request.getParameter("forbidOper")));
		
		boolean canlook=Boolean.parseBoolean(request.getParameter("canlookscore"));
		
		examination.setCanlookscore(canlook);
		if(canlook) {
			if (request.getParameter("canlookscoreDate") != null && !request.getParameter("canlookscoreDate").isEmpty()) {

				examination.setCanlookscoreDate(CommonHelper.PaserToTimestammp(request.getParameter("canlookscoreDate"), "yyyy-MM-dd HH:mm"));
			}else {
				
				examination.setCanlookscoreDate(null);
			}
		}

		if (StringUtils.isNotBlank(request.getParameter("isEasyExam"))) {
			examination.setEasyTrainBasic(true);
		}

		if (request.getParameter("directDeal") != null) {			
			JSONArray jsonArray=JSONArray.parseArray(request.getParameter("directDeal"));//取出id
			Set<Employee> deals=examination.getHandlers();			
			deals.clear();//删除课程下原来的讲师
			for (int i = 0; i < jsonArray.size(); i++) {
				JSONObject dealid=jsonArray.getJSONObject(i);
				Employee emp=dao.findById(dealid.getString("id"),Employee.class);

				deals.add(emp);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
			}
			dao.update(examination);
		}
		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				TrainBasic.class.getSimpleName() , examination.getId()  ));

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				Examination.class.getSimpleName() , examination.getId()  ));		
		
		if( examination.getPaper() != null) {
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName() , examination.getPaper().getId()));
		}
		
		 
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationReport(HttpServletRequest request, String id) {

		//Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

		List<ExaminationReport> unMarkReports = new ArrayList<ExaminationReport>();

		String parentType=request.getParameter("pType");
		

		if(parentType.equals("forTrainClass"))
		{
			
			TrainClass trainClass = dao.findById(id,TrainClass.class);
			
			for(int i=0; i<trainClass.getTrainClassTaskList().size(); ++i)
			{
				if(trainClass.getTrainClassTaskList().get(i).getExamination() != null)
				{
					List<ExaminationReport> tempReportsList = examinationReportDao.selectExaminationReportByMakeState(trainClass.getTrainClassTaskList().get(i).getExamination().getId(), false   );
					
					for(ExaminationReport iter : tempReportsList)
					{
						unMarkReports.add(iter);
					}
				}
				if(trainClass.getTrainClassTaskList().get(i).getCourse() != null)
				{ 
					List<ExaminationReport> tempReportsList =  dao.findByHQL("from ExaminationReport as E where E.markingState = 0 and E.course.id=\'"+trainClass.getTrainClassTaskList().get(i).getCourse().getId()+"\'", ExaminationReport.class);
					
					for(ExaminationReport iter : tempReportsList)
					{
						unMarkReports.add(iter);
					}
				}
			}
		} else if (parentType.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
			for (StudyGRTask task : compProcess.getTaskSet()) {
				List<ExaminationReport> tempReportsList = examinationReportDao.selectExaminationReportByMakeState(task.getExamination().getId(), false);
				for (ExaminationReport iter : tempReportsList) {
					unMarkReports.add(iter);
				}
			}
		} else
		{
		   unMarkReports=examinationReportDao.selectExaminationReportByMakeState(id, false,parentType);

		  
		}


		 

		// 分页
		int nTotalCount = 0;

		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = Integer.parseInt(request.getParameter("rows"));

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRow;
		
		//排序
		Comparator<ExaminationReport> qComparator=null;

		if(request.getParameter("sidx").toString().equals("tableid"))
		{
			qComparator=new Comparator<ExaminationReport>() {

				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					
					//return o1.getApplyCheckExaminationTable().getoWFInstaneID().compareTo(o2.getApplyCheckExaminationTable().getoWFInstaneID());
					return 0;
				}
				
			};
		}
		else if(request.getParameter("sidx").toString().equals("name"))
		{
			qComparator=new Comparator<ExaminationReport>() {

				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					// TODO Auto-generated method stub
					return o1.getExaminationPaper().getName().compareTo(o2.getExaminationPaper().getName());
				}
				
			};
		}
		else if(request.getParameter("sidx").toString().equals("examinationName"))
		{
			
			qComparator=new Comparator<ExaminationReport>() {

				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
				
			};
		}else if(request.getParameter("sidx").toString().equals("submitTime")){
			
			Function<ExaminationReport, Timestamp> function=ExaminationReport::getEndTime;

			qComparator=Comparator.comparing(function);
		}
		String sortType=request.getParameter("sord");
		if(sortType.equals("desc")) {
			
			qComparator=qComparator.reversed();//降序
		}

		unMarkReports.sort(qComparator);// 按照标题升序
		
		// 名称查找过滤
		if (request.getParameter("name") != null) {

			unMarkReports = unMarkReports.stream()
					.filter(r -> r.getEmployee().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		nTotalCount = unMarkReports.size();

		//for (ExaminationReport e : unMarkReports) {
		
		for(int i=nStartIndex ; (i<nStartIndex + nRow ) && i<unMarkReports.size(); ++i)
				{
			ExaminationReport e = unMarkReports.get(i);
			DataRow oRow = oTable.newRow();

			oRow.setValue("id", e.getId());
			oRow.setValue("wfid", e.getApplyCheckExaminationTable().getoWFInstaneID());
			oRow.setValue("tableid", e.getApplyCheckExaminationTable().getId());
			oRow.setValue("submitTime", e.getEndTime().toString());
			oRow.setValue("state", LangHelper.getMessage(e.getApplyCheckExaminationTable().getState().toString()));
			oRow.setValue("name",e.getEmployee().getName());
			if(e.getExaminationPaper()!=null&&e.getExaminationPaper().getHandleHiddenName()) {
				oRow.setValue("name","***");
			}
			oRow.setValue("examinationName", e.getExaminationPaper().getName());
			//抓拍照片信息
			oRow.setValue("snapArr", e.getSnapPictureJSON(distribute).toJSONString());
			
			oTable.addRow(oRow);
		}
		
	//	oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationQuestionByType(HttpServletRequest request, String id, String type) {
		// TODO Auto-generated method stub
		// 分页
		int nTotalCount = 0;

		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = Integer.parseInt(request.getParameter("rows"));

		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRow;
		// 分页
		List<Question> questionList = getQuestionByParentId(id, type);
		
		for (int i=nStartIndex ;i< nStartIndex+nRow && i<questionList.size() ;i++) {  
		    Question question =questionList.get(i);

			DataRow oRow = oTable.newRow();

			oRow.setValue("id", question.getId());

			oRow.setValue("title", question.getTitle());

			oRow.setValue("type", question.getTypeText());

			oRow.setValue("difficult", question.getDifficult());

			oRow.setValue("score", question.getScore());

			oTable.addRow(oRow);
		}
		nTotalCount = questionList.size();


		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationReportMarked(HttpServletRequest request, String id) {

		List<DataRow> oDataRow = new ArrayList<DataRow>();
		Integer nTotalCount = selectExaminationReportMarkedInner(request ,id , oDataRow);

		DataTable oTable = TableHelper.CreateTable(request);
		for(DataRow row : oDataRow){
			oTable.addRow(row);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	public Integer selectExaminationReportMarkedInner(HttpServletRequest request, String id  ,List<DataRow> oDataRowList) {
		// TODO Auto-generated method stub
		String parentType = request.getParameter("pType");
		List<ExaminationReport> examinationReports = new ArrayList<ExaminationReport>();
		if(parentType.equals("forTrainClass"))
		{
			
			TrainClass trainClass = dao.findById(id,TrainClass.class);
			
			for(int i=0; i<trainClass.getTrainClassTaskList().size(); ++i)
			{
				if(trainClass.getTrainClassTaskList().get(i).getExamination() != null)
				{
					List<ExaminationReport> tempReportsList = examinationReportDao.selectExaminationReportByMakeState(trainClass.getTrainClassTaskList().get(i).getExamination().getId(), true   );
					
					for(ExaminationReport iter : tempReportsList)
					{
						examinationReports.add(iter);
					}
				}
				if(trainClass.getTrainClassTaskList().get(i).getCourse() != null)
				{


					 
					List<ExaminationReport> tempReportsList =  dao.findByHQL("from ExaminationReport as E where E.markingState = 1 and E.course.id=\'"+trainClass.getTrainClassTaskList().get(i).getCourse().getId()+"\'", ExaminationReport.class);
					
					for(ExaminationReport iter : tempReportsList)
					{
						examinationReports.add(iter);
					}
				}
			}
		} else if (parentType.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
			for (StudyGRTask task : compProcess.getTaskSet()) {
				List<ExaminationReport> tempReportsList = examinationReportDao.selectExaminationReportByMakeState(task.getExamination().getId(), true);
				for (ExaminationReport iter : tempReportsList) {
					examinationReports.add(iter);
				}
			}
		}
		else
		{
		   examinationReports = examinationReportDao.selectExaminationReportByMakeState(id, true,
				parentType);
		}
		// List<ExaminationReport>
		// unMarkReports=examinationReports.stream().filter((ExaminationReport
		// e)->e.isMarkingState()==true).collect(Collectors.toList());
		if (request.getParameter("name") != null) {

			examinationReports = examinationReports.stream()
					.filter(r -> r.getEmployee().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		
		if (request.getParameter("ids") != null && !request.getParameter("ids").toString().isEmpty()) {
			 JSONArray idsArray=JSONArray.parseArray(request.getParameter("ids"));		 
 				
			 examinationReports = examinationReports.stream()
						.filter(r -> idsArray.contains(r.getId()))
						.collect(Collectors.toList());

		}
		
		// 分页
		int nTotalCount = 0;

		DataTable oTable = TableHelper.CreateTable(request);

		int nRow = TableHelper.parseRows(request);

		int nStartIndex = TableHelper.parseStartIndex(request) ;
		// 分页

		//排序
		Comparator<ExaminationReport> qComparator=null;

		if(request.getParameter("sidx").toString().equals("score"))
		{
			Function<ExaminationReport, Double> function=ExaminationReport::getNowScore;

			qComparator=Comparator.comparing(function);
		}
		else if(request.getParameter("sidx").toString().equals("name"))
		{
			qComparator=new Comparator<ExaminationReport>() {

				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					// TODO Auto-generated method stub
					return o1.getExaminationPaper().getName().compareTo(o2.getExaminationPaper().getName());
				}
				
			};
		}
		else if(request.getParameter("sidx").toString().equals("examinationName"))
		{
			
			qComparator=new Comparator<ExaminationReport>() {

				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
				
			};
		}else if(request.getParameter("sidx").toString().equals("submitTime")){
			
			Function<ExaminationReport, Timestamp> function=ExaminationReport::getEndTime;

			qComparator=Comparator.comparing(function);
		}
		String sortType=request.getParameter("sord");
		if(sortType.equals("desc")) {
			
			qComparator=qComparator.reversed();//降序
		}

		examinationReports.sort(qComparator);// 按照标题升序
		nTotalCount = examinationReports.size();

		for (int i=nStartIndex; i<  examinationReports.size() && i <( nStartIndex + nRow); ++i)
		{
			ExaminationReport e = examinationReports.get(i);
			DataRow oRow = oTable.newRow();

		 
			oRow.setValue("id", e.getId());

			oRow.setValue("tableid", e.getApplyCheckExaminationTable() == null?"":e.getApplyCheckExaminationTable().getId());
			
			oRow.setValue("submitTime", e.getEndTime().toString());

			oRow.setValue("name", e.getEmployee().getName());
			
			oRow.setValue("state", e.getApplyCheckExaminationTable()==null?"":LangHelper.getMessage(e.getApplyCheckExaminationTable().getState().toString()));

			oRow.setValue("statecode", e.getApplyCheckExaminationTable()==null?"": e.getApplyCheckExaminationTable().getState().getValue()  );

			oRow.setValue("score", e.getNowScore()>0 ?String.format("%.1f",e.getNowScore()): "0");

			oRow.setValue("examinationName", e.getExaminationPaper().getName());
			
			//抓拍照片信息
			oRow.setValue("snapArr", e.getSnapPictureJSON(distribute).toJSONString());

			// oRow.setValue("marker",
			// e.getExaminationPaper()()!=null?e.getExaminationPaper().getEmployee().getName():"");

			oDataRowList.add(oRow);
		}
		
		return nTotalCount;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationReportJsonById(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		ExaminationReport examinationReport = examinationReportDao.findById(id);

		ExaminationPaper examinationPaper = examinationReport.getExaminationPaper();

		List<Answer> answerList = examinationReport.getAnswerList();

		JSONObject ret = new JSONObject();

		JSONArray questionArray = new JSONArray();

		JSONObject questiongroup = null;
		String lastQuestionType = "";
		int nIndex = 0;
		int nGroupCount = 0;

		String[] numbers = { ""+LangHelper.getMessage("auto_1778")+"", ""+LangHelper.getMessage("auto_1779")+"", ""+LangHelper.getMessage("auto_1780")+"", ""+LangHelper.getMessage("auto_1781")+"", ""+LangHelper.getMessage("auto_1782")+"", ""+LangHelper.getMessage("auto_1783")+"", ""+LangHelper.getMessage("auto_1784")+"", ""+LangHelper.getMessage("auto_1785")+"", ""+LangHelper.getMessage("auto_1786")+"" };

		for (Answer answer : answerList) {

			Question question = answer.getQuestion();

			String qType = question.getQuestionType();

			if (qType == Question_Enum.MeterialQuestion.toString()
					|| qType == Question_Enum.QuestAndAnswer.toString()) {

				if (!lastQuestionType.equals(answer.getQuestion().getQuestionType())) {
					questiongroup = new JSONObject();

					lastQuestionType = answer.getQuestion().getQuestionType();
					questiongroup.put("title", numbers[nGroupCount++] + answer.getQuestion().getTypeText());

					questiongroup.put("questionnumber", 1);
					questiongroup.put("totalscore", answer.getQuestion().getScore());
					questiongroup.put("no", "0");
					questiongroup.put("questiontype", "questionGroup");
					questiongroup.put("comment",answer.getComment());
					questiongroup.put("getscore", answer.getScore());
					questionArray.add(questiongroup);
				} else {
					questiongroup.put("questionnumber", questiongroup.getInteger("questionnumber") + 1);
					questiongroup.put("totalscore",
							questiongroup.getDouble("totalscore") + answer.getQuestion().getScore());

				}

				JSONObject temp = answer.getQuestion().getJsonData();
				// 通过setAnswer添加正确状态
				answer.setAnswer(temp);
				// 题目是否显示答案
				temp.put("hasAnswer", true);
				temp.put("readonly", false);
				temp.put("no", ++nIndex);
				temp.put("fortype", "Examination");
				temp.put("getAiScore", answer.getAiScore());

				questionArray.add(temp);
			}
		}
		ret.put("data", questionArray);
		ret.put("openAI", examinationReport.isOpenAI());
		
		ret.put("examinationTitle", examinationPaper.getName());
		return ret;
	}

	/**
	 * 提交批阅
	 * 
	 * @param request
	 * @param id
	 * @return
	 */

	public JSONObject submitMarkingReport(HttpServletRequest request, String id) {

		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			JSONObject workflowret = new JSONObject();
			// TODO Auto-generated method stub
			ExaminationReport examinationReport = dao.findById(session, id, ExaminationReport.class);

			String reportData = request.getParameter("data");

			JSONArray jsonArray = JSONArray.parseArray(reportData);
			// 选择题直接判分，非选择题进行手动批阅
			for (Object object : jsonArray) {
				JSONObject json = (JSONObject) object;

				if (json.getString("questiontype").equals("questionGroup")) {
					continue;
				}

				Answer answer = dao.findById(session, json.getString("answerid"), Answer.class);

				answer.setScore(json.getDoubleValue("getscore"));
				answer.setComment(json.getString("comment"));

				examinationReport.setNowScore(session,examinationReport.getCurrentScore());

			}

			Map<String, String[]> param = new HashMap<String, String[]>();

			List<ApplyCheckExaminationTable> oList = dao.findByHQL(session,
					"from ApplyCheckExaminationTable as A where A.ownerTableType is null",
					ApplyCheckExaminationTable.class);

			param.put("wfid", new String[1]);
			param.get("wfid")[0] = request.getParameter("wfid");

			param.put("TableType", new String[1]);
			param.get("TableType")[0] = oList.get(0).getId();

			param.put("oper", new String[1]);
			param.get("oper")[0] = TableOperResult.agree;

			param.put("typeid", new String[1]);
			param.get("typeid")[0] = request.getParameter("tableid");

			param.put("_creater", new String[1]);
			param.get("_creater")[0] = "";

			param.put("examinationReportid", new String[1]);
			param.get("examinationReportid")[0] = examinationReport.getId();

			param.put("nextdeal", new String[1]);
			param.get("nextdeal")[0] = request.getParameter("nextdeal");

			dao.save(session, examinationReport);
			try {
				workflowret = trainWebServer.getMediator().dealWorkFlow(session, param);
			} catch (Exception ep) {

				return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
			}
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1799");
			return OperResult.CreateResult(OperResult.Success);
		}

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryExaminationDetail(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		

		//查询考试基本信息
		String queryexaminationBasicInfoKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName() + id+LangHelper.isChineseLanguageEvn(request) ,"queryExaminationDetail"); 
		
		//关联考试变化
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				TrainBasic.class.getSimpleName() , id  ),  queryexaminationBasicInfoKey);
	
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				Examination.class.getSimpleName() , id  ),  queryexaminationBasicInfoKey);
		
		Examination examination = examinationDao.findById(id);
		
		if(examination != null && examination.isPart())
		{
			if(examination.getOwnerTrainClass() != null)
			{
				//关联考试对应的班级变化
 				this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						TrainBasic.class.getSimpleName() ,  examination.getOwnerTrainClass().getId()  ),  queryexaminationBasicInfoKey);
			}
		}
	 
		 JSONObject ret = JSONObject.parseObject( this.redisStringUtil.get(queryexaminationBasicInfoKey,  RedisUtilBase.ONEWEEK,  (dao)->{
			
			  JSONObject examinationDetailJson = new JSONObject();
			
 			String profile = examination.getProfile();// 考试简介
			long examinationTime = examination.getExaminationTime();// 答题时间
			java.util.Date startDate = examination.getStartTime();
			java.util.Date endDate = examination.getDeadline();
			
			if (startDate != null && endDate != null) {
				String examinationDeadline = String.format("%1$s %2$s %3$s", startDate.toString(), "-", endDate.toString());
				examinationDetailJson.put("deadline", examinationDeadline);
			} else {
				examinationDetailJson.put("deadline", "");
			}
			
			examinationDetailJson.put("profile", profile);
			if(examinationTime > 0)
			{
				examinationDetailJson.put("examinationTime", String.valueOf (  (int)( (examinationTime / (60 * 1000)  * 10)/10)  )+" "+LangHelper.getMessage("auto_1792")+""  );
			}
			else
			{
				examinationDetailJson.put("examinationTime", ""+LangHelper.getMessage("auto_1801")+"");
			}
			examinationDetailJson.put("isMakeUp", examination.getFixPermission());
			
			examinationDetailJson.put("canSnap", examination.getSnapPermission());
			examinationDetailJson.put("snapTime", examination.getSnapTime());
			
			examinationDetailJson.put("canSwitch", examination.getSwitchPermission());
			examinationDetailJson.put("switchTime", examination.getSwitchTime());
			
			examinationDetailJson.put("canCheckOnline", examination.getCheckOnlinePermission());
			examinationDetailJson.put("checkOnlineTime", examination.getCheckOnlineTime());
			
			examinationDetailJson.put("title", examination.getName());
			
			examinationDetailJson.put("endTime",
					examination.getDeadline() != null
							? new SimpleDateFormat("yyyy-MM-dd").format(examination.getDeadline()).toString()
							: "");
			
			if (examination.getImgServerPath() != null) {
				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+examination.getImgServerPath(); 	
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
				
				
				examinationDetailJson.put("imgUrl", str);//文件URL地址	
			}else{
				examinationDetailJson.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");//默认图像地址	
			}
			
			return examinationDetailJson.toJSONString();
		}));		
		 
		 
		 

	 

		String queryexaminationquestionKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName() + id+LangHelper.isChineseLanguageEvn(request)
				,"queryexaminationquestionKey" ); 
		
		//关联试卷变化
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examination.getPaper().getId()  ),  queryexaminationquestionKey);
		
		
		 JSONObject temp = JSONObject.parseObject( this.redisStringUtil.get(queryexaminationquestionKey,  RedisUtilBase.ONEWEEK,  (dao)->{
			 
			 JSONObject jsonPaper = new JSONObject();
			 
			 
			 int questionNumber = examination.getPaper().getQuestionNumber(this.redisListUtil);
			 
			 jsonPaper.put("paperId", examination.getPaper().getId());
			 jsonPaper.put("questionNumber", questionNumber);
				
			 jsonPaper.put("passScore", (!examination.getPaper().hasHidenQuestion() &&  examination.getPaper().getFixedAllScore()>=0)? (String.format("%.1f",examination.getPaper().getFixedAllScore()* examination.getPassmark() / 100d)):"--");

			 jsonPaper.put("allScore",(!examination.getPaper().hasHidenQuestion() &&examination.getPaper().getFixedAllScore()>=0)? examination.getPaper().getFixedAllScore():"--");
				
			 return jsonPaper.toJSONString();
		 }));
		 
		CommonHelper.combineJson(ret, temp);
		 
		ret.put("isclose", examination.getIsClose());


		ret.put("isChecking",this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	Examination.class.getSimpleName() , 
				examination.getId()+GlobalInfo.getUserInfo()+"_submitExamination" )));//标识考试是否在审批中
		


	//	examinationDetailJson.put("", value)


		ret.put("canExaminate",
				examination.canExaminate(this.redisStringUtil,employeeDao.findById(GlobalInfo.getUserInfo()),false));

		
	
		//适配app返回考试图片
		
		
		{
			
			
			String querymyexaminationListquestionKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName() + id + GlobalInfo.getUserInfo()+LangHelper.isChineseLanguageEvn(request)
					,"querymyexaminationListquestionKey" ); 
		
			//关联试卷变化
			this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId()  ),  querymyexaminationListquestionKey);
			
			this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					TrainBasic.class.getSimpleName() , examination.getId() ),  querymyexaminationListquestionKey);
			
			
			
			 temp = JSONObject.parseObject( this.redisStringUtil.get(querymyexaminationListquestionKey,  RedisUtilBase.ONEWEEK,  (dao)->{
				 
				 JSONObject jsonPaper = new JSONObject();  
				 
				 
				    JSONArray reportArray = new JSONArray();
					JSONArray theChartsArray = new JSONArray();

					List<ExaminationReport> examinationReports = examination.getExaminationReportList().stream()
							.filter(x -> x.getReportType().equals(Report_type.EXAMINATION)&&x.getValidate()).collect(Collectors.toList());
					
					// 发布考试后，不允许修改
					
					// 获取当前用户考试，不能查看其他人考试报告
					List<ExaminationReport> recentReports = examinationReports.stream()
							.filter(x -> (x.getEmployee().getId().equals(GlobalInfo.getUserInfo())
									&& x.getReportType().equals(Report_type.EXAMINATION)))
							.collect(Collectors.toList()) ;

					Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
						@Override
						public int compare(ExaminationReport o1, ExaminationReport o2) {
							// TODO Auto-generated method stub
							return o2.getNowScore().compareTo(o1.getNowScore());
						}
					};
					
					recentReports.sort(new Comparator<ExaminationReport>() {
						@Override
						public int compare(ExaminationReport o1, ExaminationReport o2) {
							// TODO Auto-generated method stub
							return o1.getEndTime().compareTo(o2.getEndTime());
						}
					} );
					
					List<ExaminationReport> markingReports = recentReports.stream().filter(x -> x.isMarkingState())
							.collect(Collectors.toList());
					if (markingReports.size() > 0) {
						boolean passful=markingReports.stream().max(Comparator.comparing(ExaminationReport::getScoreRate)).get().isPass();
						jsonPaper.put("examState", passful? ""+LangHelper.getMessage("auto_1773")+"" : ""+LangHelper.getMessage("auto_1774")+"");
						jsonPaper.put("isPass", passful);
					} else {
						if (recentReports.size() == 0) {
							jsonPaper.put("examState", ""+LangHelper.getMessage("auto_1802")+"");
						} else {
							jsonPaper.put("examState", ""+LangHelper.getMessage("auto_1803")+"");
						}
						jsonPaper.put("isPass", false);
					} 
					 
									
					for(int j= recentReports.size() -1;j>=0 ;j--) {

						ExaminationReport examinationReport = recentReports.get(j);

						JSONObject json = new JSONObject();

						json.put("getScore", examinationReport.getNowScore());

						json.put("id", examinationReport.getId());

						json.put("isPass", examinationReport.isPass());

						json.put("isMarked", examinationReport.getMarkingState());

						json.put("endTime", examinationReport.getEndTime().toString());

						reportArray.add(json);
					}
					//成绩排行
				 
					jsonPaper.put("record", reportArray);
				 
				 return jsonPaper.toJSONString();
				 
			 }));
			
			 CommonHelper.combineJson(ret, temp);
			 
			 
			 
		}
		
		

		String queryexaminationSortListquestionKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName() + id+LangHelper.isChineseLanguageEvn(request)
				,"queryexaminationSortListquestionKey" ); 
	
		//关联试卷变化
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				Examination.class.getSimpleName() +"_ExaminationReportList", examination.getId()  ),  queryexaminationSortListquestionKey);
		
		
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				TrainBasic.class.getSimpleName() , examination.getId()  ),  queryexaminationSortListquestionKey);
		
		
		
	    temp = JSONObject.parseObject( this.redisStringUtil.get(queryexaminationSortListquestionKey,  RedisUtilBase.ONEWEEK,  (dao)->{
			 
			 JSONObject jsonPaper = new JSONObject();
			 
			 
			// examination.getExaminationReportList() isMarkingState
			 
			 
			    JSONArray reportArray = new JSONArray();
				JSONArray theChartsArray = new JSONArray();

		 
				// 发布考试后，不允许修改
				
				// 获取当前用户考试，不能查看其他人考试报告
		 

				Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
					@Override
					public int compare(ExaminationReport o1, ExaminationReport o2) {
						// TODO Auto-generated method stub
						return o2.getNowScore().compareTo(o1.getNowScore());
					}
				}; 
				 
				 
				
		 
				//成绩排行
				List<ExaminationReport> examinationReposts_marked=new ArrayList<>();//examinationReports.stream().filter(e->e.getMarkingState()).collect(Collectors.toList());
				
				for (Employee e : examination.getEmployeeMemberList(dao,true)) {
					ExaminationReport eReport=examination.lastExaminateReport(e);
					if(eReport!=null) {
						examinationReposts_marked.add(eReport);
					}
				}
				// 集合进行排序直接排序类内部实现比较方法
				examinationReposts_marked.sort(reportComparator);
				for (int i = 0; i < examinationReposts_marked.size() && i < 5; i++) {

					ExaminationReport examinationReport = examinationReposts_marked.get(i);

					JSONObject chartItem = new JSONObject();

					chartItem.put("no", i + 1);

					chartItem.put("name", examinationReport.getEmployee().getName());

					chartItem.put("score", examinationReport.getScorePecent());

					chartItem.put("departmentName", examinationReport.getEmployee().getDepartment().getName());

					chartItem.put("id", examinationReport.getId());

					theChartsArray.add(chartItem);
				}
			 

			 

				jsonPaper.put("theCharts", theChartsArray);
				
				jsonPaper.put("checkPermission", examination.getCheckPermission()!=null ? (examination.getCheckPermission()?"1":"0"):"0");
				
				jsonPaper.put("canlookscore", examination.checkScorePubStrategy()?"1":"0");
			 
			 return jsonPaper.toJSONString();
			 
		 }));
	    //判断发布时间
		if (!examination.checkScorePubStrategy()) {
			//考试已进行，且未评卷，则设置考试状态为成绩待公布
			if(ret.get("examState") != null &&  !ret.get("examState").toString().equals( LangHelper.getMessage("auto_1802")) && !ret.get("examState").toString().equals( LangHelper.getMessage("auto_1803"))) {
				temp.put("examState", LangHelper.getMessage("z_0507"));
				temp.put("isPass", false);
			}
			
		}
		temp.put("canlookscore", examination.checkScorePubStrategy() ? "1" : "0");
		temp.put("hasin", examination.hasMember(employeeDao.findById(GlobalInfo.getUserInfo())));
		CommonHelper.combineJson(ret, temp);
		
		//查看考试详情操作日志
		try {
				
			JSONArray logArray=new JSONArray();
			logArray.add("4000_43"+":"+examination.getCode());
			logArray.add("auto_1808"+":"+examination.getName());
			logArray.add("auto_1409"+":"+CommonHelper.formatTimestampToDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1996",logArray.toJSONString());
		
		} catch (Exception e) {
			
		}
		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectExaminationByKey(HttpServletRequest request, String key) {
		// TODO Auto-generated method stub
		List<Examination> examination = examinationDao.queryExaminationByKey(key);
		return null;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectPreExerciseSetting(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		Examination examination = examinationDao.findById(id);

		String preSetting = examination.getPreExercise();

		if (preSetting == null) {

			return OperResult.CreateResult(OperResult.Failed);
		}
		JSONObject preJson = JSONObject.parseObject(preSetting);

		return preJson;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject saveOrUpdatePreExerciseSetting(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		Examination examination = examinationDao.findById(id);
		
		ExaminationPaper examinationPaper=null;

		String paperSetting = request.getParameter("data");
		JSONObject paperSettingJson = JSONObject.parseObject(paperSetting);

		JSONArray paperItems = paperSettingJson.getJSONArray("selectItems");
		// 判断是否已进行练习

		if (examination.getExercise() == null) {
			examinationPaper = new ExaminationPaper();

			examinationPaper.setName(examination.getName() + ""+LangHelper.getMessage("execisetask")+"");

			examinationPaper.setExamination(examination);
			examinationPaperDao.save(examinationPaper);
			examination.setExercise(examinationPaper);
			// 生成题目item配置集合
			List<ExaminationPaperSettingNode> es_Nodes = new ArrayList<>();
			for (Object object : paperItems) {
				JSONObject s_json = (JSONObject) object;
				
				
				ExaminationPaperSettingNode es_Node = new ExaminationPaperSettingNode();

			 
				es_Node.setExaminationPaper(examinationPaper);
				es_Node.setNumber(s_json.getIntValue("setNumber"));
				es_Node.setQuestionType(s_json.getString("id"));
				es_Node.setQuestionText(s_json.getString("title"));
				if (s_json.getString("score") != null && !s_json.getString("score").isEmpty()) {
					es_Node.setScore(s_json.getDouble("score"));
				}
				es_Node.setToggle(s_json.getBooleanValue("toggle"));
				es_Nodes.add(es_Node);
				dao.save(es_Node);
			}
			examinationPaper.setExaminationPaperSettingNodes(es_Nodes);
			
		} else {
			long erCount = (long) examinationReportDao
					.findCountByHQL("select count(*) from ExaminationReport where examinationPaper.id=\'"
							+ examination.getExercise().getId() + "\'");

			if (erCount > 0) {

				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1804")+"");
			} else {
				examinationPaper = examination.getExercise();

				List<ExaminationPaperSettingNode> es_Nodes = examinationPaper.getExaminationPaperSettingNodes();
				for (int i = 0; i < paperItems.size(); i++) {

					JSONObject e_json = (JSONObject) paperItems.get(i);
					// 更新题目设置
					for (int j = 0; j < es_Nodes.size(); j++) {

						String q_Type = e_json.getString("id");
						ExaminationPaperSettingNode e_node = es_Nodes.get(i);

						if (q_Type.equals(e_node.getQuestionType())) {

							// e_node.setId(UUID.randomUUID().toString());
							e_node.setExaminationPaper(examinationPaper);
							e_node.setNumber(e_json.getIntValue("number"));
							e_node.setQuestionType(e_json.getString("id"));
							e_node.setQuestionText(e_json.getString("title"));
							if (e_json.getString("score") != null && !e_json.getString("score").isEmpty()) {
								e_node.setScore(e_json.getDouble("score"));
							}
							e_node.setToggle(e_json.getBooleanValue("toggle"));
						}

					}
				}
			/*	List<Question> o_Question = examinationPaper.getQuestions();
				if (o_Question.size() > 0) { // 清空练习题目集合
					for (int i = o_Question.size() - 1; i > 0; i--) {

						questionDao.delete(o_Question.get(i));
						examinationPaper.getQuestions().remove(i);

					}
				}

				examination.getExercise().setExamination(null);

				examination.setExercise(null);

				examinationDao.update(examination);*/

				// examinationPaperDao.delete(examinationPaper);//删除时还处于关联对象

				//return saveOrUpdatePreExerciseSetting(request, id);

			}
		}

		// JSONObject preObject=JSONObject.parseObject(paperSetting);
		examinationPaper.setDifficult(Difficult.values()[paperSettingJson.getIntValue("difficult")]);

		examinationPaper.setCustomCount(paperSettingJson.getIntValue("number"));
		
		examination.setPreExercise(paperSetting);

		examinationDao.update(examination);

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ));
		
		this.redisStringUtil.deleteRefKey(examinationPaper.getId());
		
		return OperResult.CreateResult(OperResult.Success);
	}
	public JSONObject getExaminationhasPreExercise(HttpServletRequest request, String id) {
		// TODO Auto-generated method stub
		String parentId = request.getParameter("parentId");

		Examination examination = examinationDao.findById(parentId);

		ExaminationPaper examinationPaper=examination.getExercise();
		if (examinationPaper == null) {

			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1805")+"");
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**获取随机生成考前练习
	 * @param request
	 * @param id
	 * @return
	 * @throws Exception
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExaminationPaperPreExercise(HttpServletRequest request, String id) throws Exception {

		
		String parentId = request.getParameter("parentId");

		Examination examination = examinationDao.findById(parentId);

		ExaminationPaper examinationPaper=examination.getExercise();
		if (examinationPaper == null) {

			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1805")+"");
		}
		//查询是否存在缓存记录
		String datas=this.redisStringUtil.get(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
				, RedisKeyEnum.tempExaminationResult+parentId+examinationPaper.getId()+GlobalInfo.getUserInfo()));
		if(datas!=null) {
			JSONObject data=JSONObject.parseObject(datas);
			data.put("data", JSONArray.parse(data.getString("data")));
			data.put("isCache", true);
			return data;
		}

		//生成随机练习
		List<Question> questionList = examination.getQuestionTempList(redisListUtil);

		List<Question> qList = new ArrayList<Question>();// 满足条件的题目集合

		List<ExaminationPaperSettingNode> es_nodes=examinationPaper.getExaminationPaperSettingNodes();
		
		int questionNumber =examinationPaper.getQuestionNumber(redisListUtil);

		int diffIndex =examinationPaper.getDifficult().ordinal();

		for (ExaminationPaperSettingNode examinationPaperSettingNode : es_nodes) {

			String qTypeIndex = examinationPaperSettingNode.getQuestionType();
			if(!examinationPaperSettingNode.isToggle()) {
				continue;
			}
			List<Question> pickedQuestionList = questionList.stream()
					.filter(x -> x.getQuestionType().equals(qTypeIndex)
							&& (Difficult.values()[diffIndex] == Difficult.UNLIMIT
									|| x.getDifficult() == Difficult.values()[diffIndex])
										&&!x.getHasRefOtherQuestion())
					.collect(Collectors.toList());
			qList.addAll(pickedQuestionList);
		}
		if (qList.size() < questionNumber) {

			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1806")+"");
		}
		List<Question> backList = new ArrayList<Question>();// 最终返回的题目集合

		Random random = new Random();

		int backSum = 0;

		if (qList.size() >= questionNumber) {

			backSum = questionNumber;

		} else {

			backSum = qList.size();
		}
		for (int i = 0; i < backSum; i++) {
//			随机数的范围为0-list.size()-1
			int target = random.nextInt(qList.size());

			backList.add(qList.get(target));

			qList.remove(target);
		}
		try {

			for (Question question : backList) {

				Question q = question.cloneQuestion(null,baseDaoNoGenerics,true);

				 
				this.redisStringUtil.set(
						RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(), "randomExam" +q.getId() ),
						
						
						q.getJsonData().toJSONString(), 
						RedisUtilBase.ONEDAY);
				
				//examinationPaper.getQuestions().add(q);
			}
		} catch (Exception e) {
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
			return OperResult.CreateResult(OperResult.Failed, "");
		}
		JSONObject ret = new JSONObject();

		JSONArray ary = new JSONArray();

		int nGroupCount = 0;

		String[] numbers = { ""+LangHelper.getMessage("auto_1778")+"", ""+LangHelper.getMessage("auto_1779")+"", ""+LangHelper.getMessage("auto_1780")+"", ""+LangHelper.getMessage("auto_1781")+"", ""+LangHelper.getMessage("auto_1782")+"", ""+LangHelper.getMessage("auto_1783")+"", ""+LangHelper.getMessage("auto_1784")+"", ""+LangHelper.getMessage("auto_1785")+"", ""+LangHelper.getMessage("auto_1786")+"" };

		int nIndex = 0;
		double totalScore = 0;

		JSONObject questiongroup = null;
		String lastQuestionType = "";
		
	 
		/*
		 * for (Question question : backList) {
		 * 
		 * if (!lastQuestionType.equals(question.getQuestionType())) { questiongroup =
		 * new JSONObject(); lastQuestionType = question.getQuestionType();
		 * questiongroup.put("title", numbers[nGroupCount++] + question.getTypeText());
		 * 
		 * questiongroup.put("questionnumber", 1); questiongroup.put("totalscore",
		 * question.getScore()); questiongroup.put("no", "0");
		 * questiongroup.put("questiontype", "questionGroup"); ary.add(questiongroup); }
		 * else { questiongroup.put("questionnumber",
		 * questiongroup.getInteger("questionnumber") + 1);
		 * questiongroup.put("totalscore", questiongroup.getDouble("totalscore") +
		 * question.getScore()); }
		 * 
		 * JSONObject temp = question.getJsonData();
		 * 
		 * temp.put("no", ++nIndex); temp.put("fortype", "Examination");
		 * 
		 * 
		 * ary.add(temp); }
		 */
		List<ExaminationPaperSettingNode> e_nodes = examinationPaper.getExaminationPaperSettingNodes();

		for (ExaminationPaperSettingNode examinationPaperSettingNode : e_nodes) {

			int typeNumber = 0;
			double typeTotalScore = 0;
			questiongroup = new JSONObject();
			for (Question question : backList) {

				if (examinationPaperSettingNode.getQuestionType().equals(question.getQuestionType())) {
					// 按题目计算总分
					totalScore += question.getScore();
					typeTotalScore += question.getScore();

					if (typeNumber == 0) {
						questiongroup.put("title", numbers[nGroupCount++] + question.getTypeText());
						ary.add(questiongroup);
					}
					typeNumber++;
					JSONObject temp = question.getJsonData();
					temp.put("no", ++nIndex);
					temp.put("fortype", "Examination");

					ary.add(temp);
				}

			}
			if (questiongroup != null) {
				questiongroup.put("questionnumber", typeNumber);
				questiongroup.put("no", "0");
				questiongroup.put("questiontype", "questionGroup");
				questiongroup.put("totalscore", typeTotalScore);

			}

		}
		ret.put("data", ary);

		ret.put("examinationTitle", examination.getName() + ""+LangHelper.getMessage("execisetask")+"");
		ret.put("execiseId", examination.getExercise().getId());
		ret.put("_totalquestion", nIndex);
		ret.put("_totalScore", totalScore);
		ret.put("_passmark", examination.getPassmark());
		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addPaperFillQuestion(HttpServletRequest request) {

		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

		FillQuestion fillQuestion = new FillQuestion();

		fillQuestion.setTitle(questionJson.getString("title"));

		fillQuestion.setAnalyze(questionJson.getString("analyze"));

		fillQuestion.setDifficult(Difficult.values()[(questionJson.getInteger("difficult"))]);

		fillQuestion.setQuestionDesc(questionJson.getString("questiondesc"));

		JSONArray dyItems = questionJson.getJSONArray("answer");

		for (int i = 0; i < dyItems.size(); ++i) {

			FillQuestionItem oItem = new FillQuestionItem();

			JSONObject obj = dyItems.getJSONObject(i);

			oItem.setId(obj.getString("id"));
			oItem.setAnswerItemId(obj.getString("id"));

			oItem.setAnswer(obj.getString("value"));

			oItem.setScore(obj.getDouble("score"));

			fillQuestionItemDao.save(oItem);

			fillQuestion.getFillQuestionItemList().add(oItem);
		}

		questionDao.save(fillQuestion);

		if (request.getParameter("type") != null && request.getParameter("type").equals("forexam")) {
			Examination examination = examinationDao.findById(request.getParameter("id"));

			examination.getQuestionList().add(fillQuestion);

			examination.getPaper().getQuestions().add(fillQuestion);

			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName() , examination.getPaper().getId()  ));
			
			examinationDao.save(examination);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**自动生成题目
	 * @param request
	 * @param id 试卷id
	 * @return 问题json集合
	 * @throws Exception
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject generatingPaperQuestion(HttpServletRequest request, String id) throws Exception {
		// TODO Auto-generated method stub
		String type = request.getParameter("type");

		String parentId = request.getParameter("parentId");

		List<Question> examQuestions = getQuestionByParentId(parentId, type);// 题库题目

		ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

		List<Question> paperQuestions = examinationPaper.getQuestions();// 试卷题目——所有题型
		// 题目参数列结合
		List<ExaminationPaperSettingNode> es_nodes = examinationPaper.getExaminationPaperSettingNodes();

		for (ExaminationPaperSettingNode eNode : es_nodes) {

			int qNumber = eNode.getNumber();

			String qIndex = eNode.getQuestionType();
			
			// 通过json传回的id作为枚举索引标志位判断，减少代码量
			// 试卷单独题型
			List<Question> pFilterQuestions = paperQuestions.stream()
					.filter(x -> x.getQuestionType().equals(qIndex)).collect(Collectors.toList());
			
			if(eNode.isOverrideful()) {
				for (Question question : pFilterQuestions) {
					question.setScore(eNode.getScore());
				}
			}
			
			if (qNumber == 0) {

				continue;

			} else {
				//如果为随机类型试卷，则用设置分数代替题目分数
				if(!examinationPaper.getTaskEnum().equals(Task_Enum.FIXED)) {
					
					for (Question question : pFilterQuestions) {
						
						question.setScore(eNode.getScore());
					}
				}
				// 试卷中原先的题目 == 新设置的题目
				if (pFilterQuestions.size() == qNumber) {
					continue;
				} else if (pFilterQuestions.size() > qNumber) {
					// 删除题目
					for (int i = pFilterQuestions.size(); i > qNumber; i--) {
						Question question = pFilterQuestions.get(i - 1);
						pFilterQuestions.remove(i - 1);
						paperQuestions.remove(question);
						question.setQuestionCommType(null);
						question.setOwnerExamination(null);
						questionDao.delete(question);
					}
				} else {
					//按标签过滤 问题标签包含set中的id
					if(eNode.getTag().size()>0) {
						
						List<Question> backList = eNode.getBackList(examQuestions,qNumber);
						
						for (Question question : backList) {
							// 复制题目到试卷中 由于question中有item集合，深拷贝
							Question cloneObj = question.cloneQuestion(baseDaoNoGenerics.getSession(),baseDaoNoGenerics,true);

							if (eNode.getScore() != 0) {
								if (cloneObj.getQuestionType().equals(Question_Enum.SingleQuestion.toString())
										|| cloneObj.getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
										|| cloneObj.getQuestionType()
												.equals(Question_Enum.TrueOrFalseQuestion.toString())) {
									cloneObj.setScore(eNode.getScore());
								}
							}
							paperQuestions.add(cloneObj);
							questionDao.save(cloneObj);
						}
						
					}else {
						
						// 过滤试卷题目
						List<Question> eFilterQuestions = examQuestions.stream()
								.filter(x -> x.getQuestionType().equals(qIndex)).collect(Collectors.toList());

						for (Question eQuestion : eFilterQuestions) {
							//试卷中的题目是否与当前题目克隆源
							long dumplicateCount=pFilterQuestions.stream().filter(q->q.getCloneSourceId()!=null&&q.getCloneSourceId().equals(eQuestion.getId())).count();
							
							if(dumplicateCount>0) {
								
								continue;
							}
							// 复制题目到试卷中 由于question中有item集合，深拷贝
							Question cloneObj = eQuestion.cloneQuestion(baseDaoNoGenerics.getSession(),baseDaoNoGenerics,true);

							if (eNode.getScore() != 0) {
								if (cloneObj.getQuestionType().equals(Question_Enum.SingleQuestion.toString())
										|| cloneObj.getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
										|| cloneObj.getQuestionType()
												.equals(Question_Enum.TrueOrFalseQuestion.toString())) {
									cloneObj.setScore(eNode.getScore());
								}
							}
							questionDao.save(cloneObj);

							pFilterQuestions.add(cloneObj);

							paperQuestions.add(cloneObj);

							if (pFilterQuestions.size() == qNumber) {

								break;
							}
						} /* for */
					}

				} /* else */
				
			} /* else */

		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * @param id   考试或者课程id
	 * @param type 父类型 课程或者考试或者竞赛
	 * @return
	 */
	private List<Question> getQuestionByParentId( String id, String type) {

		List<Question> questionList = new ArrayList<Question>();

		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(id);

			
			questionList = examination.getQuestionList(  dao);

		} else if (type.equals("forCourse")) {

			Course course = courseDao.findById(id);

			questionList = course.getQuestionList();
		} else if (type.equals("forPaper")) {

			ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

			questionList = examinationPaper.getQuestions();
		} else if (type.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(id, CompProcess.class);
			questionList = compProcess.getQuestionList();
		}
		return questionList;
	}
	
	private List<Question> getQuestionByParentId(RedisListUtil redisListUtil, String id, String type)  {

		
		List<Question> questionList = new ArrayList<Question>();

		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(id);

			
			questionList = examination.getQuestionTempList(redisListUtil) ;
		} else if (type.equals("forCourse")) {

			Course course = courseDao.findById(id);

			questionList = course.getQuestionTempList(redisListUtil);
		} else if (type.equals("forPaper")) {

			ExaminationPaper examinationPaper = examinationPaperDao.findById(id);

			questionList = examinationPaper.getQuestionTempList(redisListUtil);
		} else if (type.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(id, CompProcess.class);
			questionList = compProcess.getQuestionTempList(redisListUtil);
		}
		return questionList;
	}
	/**
	 * @param id   考试id或者试卷id
	 * @param type 试卷父类型 课程或者考试或者竞赛
	 * @return
	 */
	private ExaminationPaper getPaperByParentId(String id, String type) {

		ExaminationPaper examinationPaper = null;

		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(id);

			examinationPaper = examination.getPaper();
		} else if (type.equals("forCourse")) {

			examinationPaper = examinationPaperDao.findById(id);
		} else if (type.equals("forPaper")) {
			
			examinationPaper=examinationPaperDao.findById(id);
		} else if (type.equals("forCompetition")) {
			examinationPaper = examinationPaperDao.findById(id);
		}
		return examinationPaper;
	}

	private int getQuestionNumberByParentId(String id, String type) {

		int count = 0;

		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(id);

			count = examination.getQuestionList().size();
		} else if (type.equals("forCourse")) {

			count = courseDao.findById(id).getQuestionList().size();
		} else if (type.equals("forCompetition")) {
			count = dao.findById(id, CompProcess.class).getQuestionList().size();
		}

		return count;
	}

	/**
	 * 获取考试概括（考生人数，待批阅试卷，合格人数，题目数量）
	 * 
	 * @param request
	 * @param id      考试
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getExamGeneral(HttpServletRequest request, String id) {
		
		Examination examination = examinationDao.findById(id);
		JSONObject generalJson = new JSONObject();

		generalJson.put("studentNumber", examination.getEmployeeMemberSize(dao));
		generalJson.put("unMarked", examinationReportDao.selectExaminationReportByMakeState(id, false).size());
		generalJson.put("unMake", examination.getPaper()==null);
		generalJson.put("passNumber", "");
		//generalJson.put("questionNumber", examination.getPaper()== null?"": examination.getPaper().getQuestionNumber());// examination.getQuestionList().size());
		generalJson.put("questionNumber", examination.getQuestionList().size());
		//返回未完成的考生人数--redis进行缓存
		List<Employee> trainMembers = new ArrayList<Employee>();
		if(examination.isPart()&&examination.getOwnerTrainClass()!=null) {
			
			trainMembers=examination.getOwnerTrainClass().getEmployeeMemberList(baseDaoNoGenerics, true);
		}else {
			trainMembers=examination.getEmployeeMemberList(baseDaoNoGenerics, true);
		}
		//统计未完成人员数量
		long undoCount=trainMembers.size()-trainMembers.stream().filter(x->examination.hasExaminate(x)).count();
		generalJson.put("undo", undoCount);
		return generalJson;
	}
	//考试学员统计、导出内容
	public JSONObject getStudentStatisticInner(HttpServletRequest request,String id,JSONObject param) {
		
		int nRowsCount = TableHelper.parseRows(request);
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		
		Examination examination = examinationDao.findById(id);
		
		List<Employee> trainMembers = new ArrayList<Employee>();
		
		if(examination.isPart()&&examination.getOwnerTrainClass()!=null) {
			
			trainMembers=examination.getOwnerTrainClass().getEmployeeMemberList(baseDaoNoGenerics, true);
		}else {
			trainMembers=examination.getEmployeeMemberList(baseDaoNoGenerics, true);
		}
		if(param!=null) {
			String name=param.getString("name");
			String type=param.getString("type");
			int state=param.getInteger("state");
			//名称过滤
			if(!name.isEmpty()) {
				if(type.equals("-1")) {
					trainMembers=trainMembers.stream().filter(
							e->e.getName().contains(name)||e.getDepartment().getName().contains(name)).collect(Collectors.toList());
//					System.out.println("过滤全部类型");
				}else if(type.equals("emp")) {//查询用户名
					trainMembers=trainMembers.stream().filter(
							e->e.getName().contains(name)).collect(Collectors.toList());
				}else if(type.equals("dep")) {
					trainMembers=trainMembers.stream().filter(
							e->e.getDepartment().getName().contains(name)).collect(Collectors.toList());
				}else if(type.equals("quarters")) {
					trainMembers=trainMembers.stream().filter(
							e->e.getQuarters().getName().contains(name)).collect(Collectors.toList());
				}
			}
			if(state!=-1) {
				//过滤完成与未完成成员
				trainMembers=trainMembers.stream().filter(
						e->state==0?examination.hasExaminate(e):!examination.hasExaminate(e)).collect(Collectors.toList());
			}
		}
		//TODO排序
		
		//返回JSON对象
		JSONObject res=new JSONObject();
		JSONArray resArray=new JSONArray();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < trainMembers.size(); i++) {

			Employee emp=trainMembers.get(i);
			JSONObject data=new JSONObject();
			data.put("name",  emp.getName());
			data.put("depart",  emp.getDepartment().getName());
			data.put("id", emp.getId());
			double score = 0;
			int state=0;
			ExaminationReport examinationReport=examination.lastExaminateReport(emp);
			if(examinationReport!=null) {
				score=examinationReport.getNowScore();
				if(examinationReport.isMarkingState())
				{
					state = 1;
				}
				else
				{
					state = -1;
				}
			}
			List<ExaminationReport> reports=examination.getEmployeeReportList(emp.getId(), true);
			data.put("score", score>0?String.format("%.1f",score):"0");
			data.put("state", state);
			data.put("examTime",reports.size());
			resArray.add(data);
		}
		res.put("total", trainMembers.size());
		res.put("data",resArray);
		return res;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportStudentStatistic(HttpServletRequest request) {
		
		JSONObject res=getStudentStatisticInner(request, request.getParameter("id"), JSONObject.parseObject(request.getParameter("param")));
		JSONArray resArray=res.getJSONArray("data");
		List<List<Object>> list = new ArrayList<List<Object>>();
		for (Object row:resArray) {
			JSONObject data=(JSONObject)row;
			
			List<Object> oRow=new ArrayList<Object>();
			oRow.add(data.get("name"));
			oRow.add(data.get("depart"));
			oRow.add(data.get("score"));
			String state="";
			int _state=data.getInteger("state");
			if(_state==0){
				state=LangHelper.getMessage("auto_1202");
			}else if(_state==1){
				state=LangHelper.getMessage("4000_38");
			}else if(_state==-1){
				state=LangHelper.getMessage("auto_1765");
			}
			oRow.add(state);
			oRow.add(data.get("examTime"));
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/studentStatistic_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "studentStatistic.xlsx");
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		return response;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getStudentStatistic(HttpServletRequest request, String id) {
		// 分页
		DataTable oTable = TableHelper.CreateTable(request);
		JSONObject json=getStudentStatisticInner(request, id, JSONObject.parseObject(request.getParameter("param")));
		JSONArray datas=json.getJSONArray("data");
		for (Object data : datas) {
			JSONObject _data=(JSONObject)data;
		
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", _data.get("id"));
			oRow.setValue("name", _data.get("name"));
			oRow.setValue("depart", _data.get("depart"));
			oRow.setValue("score",  _data.get("score"));//部门不显示成绩
			oRow.setValue("state", _data.get("state"));
			oRow.setValue("examTime", _data.get("examTime"));
			oTable.addRow(oRow);
		}	
		return TableHelper.createJsonFromTable(request, oTable, json.getIntValue("total"));
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getQuestionStatistic(HttpServletRequest request, String id) {
		
		
		String strKey = CommonHelper.createParamStr(request);
		
		Examination examination=dao.findById(id, Examination.class);
		
		
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				Examination.class.getSimpleName() +"_ExaminationReportList", id  ),  strKey);
		
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				Examination.class.getSimpleName() ,id),  strKey);
		
		if(examination.getPaper()!=null) {
			this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName() ,examination.getPaper().getId()),  strKey);
		}
		
	   return JSONObject.parseObject( this.redisStringUtil.get(strKey,  RedisUtilBase.TEN_ONEDAY,  (dao)->{
	    	
	    	
	    	// 分页
			int nTotalCount = 0;
			DataTable oTable = TableHelper.CreateTable(request);
			int nRowsCount = Integer.parseInt(request.getParameter("rows"));
			int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;

			// 排序

			Set<ExaminationReport> examinationReports = examination.getExaminationReportList();

		
			List<Question> questions = new ArrayList<Question>();

			if(examination.getPaper() != null)
			{
				//如果试卷为随机考试则过滤题库题目
				questions =examination.getPaper().getTaskEnum().equals(Task_Enum.FIXED)?examination.getPaper().getQuestions():examination.getQuestionList(dao);
			}
			
			nTotalCount = questions.size();
			
			for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < questions.size(); i++) {

				Question question = questions.get(i);
				DataRow oRow = oTable.newRow();
				oRow.setValue("id", question.getId());
				oRow.setValue("main", question.getQuestionDesc());
				oRow.setValue("type", question.getTypeText());
				Double tNumber = 0d;
				Double aNumber = 0d;
				// 计算题目答题人数与人数
				for (ExaminationReport eReport : examinationReports) {
					List<Answer> answers = eReport.getAnswerList();

					for (Answer answer : answers) {

						Question aQuestion = answer.getQuestion();

						if (question.getId().equals(aQuestion.getId())||question.getId().equals(aQuestion.getCloneSourceId())) {

							aNumber++;
							if (answer.getRightState()) {

								tNumber++;
							}
						}
					}
				}
				oRow.setValue("answerNumber",  aNumber);// 答题人数
				oRow.setValue("trueNumber",tNumber);// 正确人数
				oRow.setValue("correctRate", tNumber!=0?String.format("%.2f",(tNumber / aNumber)*100d):0);
				oTable.addRow(oRow);
				
			}
			return TableHelper.createJsonFromTable(request, oTable, nTotalCount).toJSONString(); 
	   }
	   ));
	}

	public JSONObject vessionUpExamination(HttpServletRequest request) {
		// 复制考试对象
		String e_id = request.getParameter("id");

		Examination examination = examinationDao.findById(e_id);

		return null; 
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectApplyTable_id(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id=request.getParameter("tableid");
		
		JSONObject json=new JSONObject();
		
		ApplyCheckExaminationTable applyCheckExaminationTable=dao.findById(id, ApplyCheckExaminationTable.class);
		
		json.put("referid",applyCheckExaminationTable.getExaminationReport().getId());
		
		json.put("wfid", applyCheckExaminationTable.getoWFInstaneID());
		
		json.put("tableid", id);
		
		return json;
	}

	/**复制考试 
	 * @param request [考试名称、考试类型id、备注、是否复制人员标志位]
	 * @param fromFile 
	 * @return JSON
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyExamination(HttpServletRequest request, MultipartFile fromFile) throws Exception {
		
		String id=request.getParameter("id");
		String profile=request.getParameter("profile");
		String name=request.getParameter("name");
		String typeId=request.getParameter("typeId");
		Boolean vessionUp=request.getParameter("vessionCheck")!=null;
		Boolean copyMember=request.getParameter("copyMember")!=null;
		Boolean isLevelBank = Boolean.parseBoolean(request.getParameter("isLevelBank"));
		
		
		Examination examination=baseDaoNoGenerics.findById(id, Examination.class);
		
		Examination copyExamination=examination.copy(baseDaoNoGenerics.getSession(),baseDaoNoGenerics,copyMember);
		
		this.updateExamReport(copyExamination.getId());
		//设置考试设置
 
		CommTree type=commTreeDao.findById(typeId);
		copyExamination.setState(TrainState.nopublish);
		copyExamination.setLevelBank(isLevelBank);
		copyExamination.setName(name);
		copyExamination.setProfile(profile);
		copyExamination.setType(type);
		
		if(fromFile!=null) {

			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				/*if(copyExamination.getImgServerPath() != null && !copyExamination.getImgServerPath().isEmpty()){
					File sourceFile=new File(DistributionBaseMgr.download("").getPath(),copyExamination.getImgServerPath());
					if(sourceFile.exists()){
						sourceFile.delete();
					}	
				}*/	
				copyExamination.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		if(vessionUp) {
			if(examination.getParent()!=null) {
				copyExamination.setVessionTag(examination.getParent().getHistoryVession().size()+1);
				copyExamination.setParent(examination.getParent());
				examination.getParent().getHistoryVession().add(copyExamination);
			}else {
				examination.getHistoryVession().add(copyExamination);
				copyExamination.setParent(examination);
			}
		}
		baseDaoNoGenerics.save(copyExamination);
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_156");
		return OperResult.CreateResult(OperResult.Success);
	}
	
	public Integer selectScoreRankInner(HttpServletRequest request,List<DataRow> rowArr) {
		String type=request.getParameter("type");
		List<ExaminationReport> examinationReports=new ArrayList<>();
		//新增补考功能，不能获取全部试卷，需要获取每个成员最后一次考试成绩
		if(type.equals("forExam")) {
			Examination examination=dao.findById(request.getParameter("id"),Examination.class);
			for (Employee e : examination.getEmployeeMemberList(dao,true)) {
				ExaminationReport eReport=examination.lastExaminateReport(e);
				if(eReport!=null) {
					examinationReports.add(eReport);
				}
			}
		}else if(type.equals("forCourse")) {
			Course course=dao.findById(request.getParameter("id"),Course.class);
			
			CourseTaskExamination courseTaskExamination=dao.findById(request.getParameter("taskId"), CourseTaskExamination.class);
			//获取所有report
			for (Employee e : course.getEmployeeMemberList(dao,true)) {
				ExaminationReport eReport=courseTaskExamination.lastExaminateReport(e);
				if(eReport!=null) {
					examinationReports.add(eReport);
				}
			}
		}else if(type.equals("forClass")) {
			

		}
		//过滤
		String name=request.getParameter("name");
		
		Predicate<ExaminationReport> filterDicate=e->e.getMarkingState()
				&&(name==null||e.getEmployee().getName().contains(name))
				&&!e.getExaminationPaper().getTaskEnum().equals(Task_Enum.EXERCISE);
		
		//过滤
		String depName=request.getParameter("depName");

		Predicate<ExaminationReport> filter2Dicate=e->e.getMarkingState()
				&&(depName==null||e.getEmployee().getDepartment().getName().contains(depName))
				&&!e.getExaminationPaper().getTaskEnum().equals(Task_Enum.EXERCISE);
		
		//成绩排行不统计练习
		examinationReports=examinationReports.stream().filter(filterDicate).collect(Collectors.toList());
		examinationReports=examinationReports.stream().filter(filter2Dicate).collect(Collectors.toList());
		
		Comparator<ExaminationReport> reportComparator = new Comparator<ExaminationReport>() {
			@Override
			public int compare(ExaminationReport o1, ExaminationReport o2) {
				// TODO Auto-generated method stub
				return o2.getScoreRate().compareTo(o1.getScoreRate());
			}
		};
		
		
		String sortType=request.getParameter("sord");
		if(sortType!=null&&sortType.equals("desc")) {
			
			reportComparator=reportComparator.reversed();//降序
		}
		
		
		Comparator<ExaminationReport> qComparator=null;
		if (request.getParameter("sidx").toString().equals("stuID")) {
			 
			  qComparator=new Comparator<ExaminationReport>() {
				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					return o1.getEmployee().getCode().compareTo(o2.getEmployee().getCode());
				}
			};
		}
		
		if (request.getParameter("sidx").toString().equals("name")) {
			 
			  qComparator=new Comparator<ExaminationReport>() {
				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
			};
		}
		
		if (request.getParameter("sidx").toString().equals("depName")) {
			 
			  qComparator=new Comparator<ExaminationReport>() {
				@Override
				public int compare(ExaminationReport o1, ExaminationReport o2) {
					return o1.getEmployee().getDepartment().getName().compareTo(o2.getEmployee().getDepartment().getName());
				}
			};
		}
		
		if(qComparator != null){
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			examinationReports.sort(qComparator);// 按照名称
		}else{
			examinationReports.sort(reportComparator);
		}
		
		//分页
		//分页
		int nTotalCount = examinationReports.size();
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);//需要的数量
		nStartIndex = TableHelper.parseStartIndex(request );
		DataTable oTable = TableHelper.CreateTable(request);
		/*
		 * int nRowsCount = Integer.parseInt(request.getParameter("rows")); int
		 * nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) *
		 * nRowsCount;
		 */
		
		for (int i =nStartIndex; i < nStartIndex + nRowsCount && i < examinationReports.size(); i++) {

			ExaminationReport examinationReport = examinationReports.get(i);

			DataRow chartItem = oTable.newRow();
			
			//chartItem.setValue("no", i + 1);

			chartItem.setValue("id", examinationReport.getId());
			chartItem.setValue("ename", examinationReport.getParentName());
			String startTime=examinationReport.getExamintionStartTime()!=null?CommonHelper.formatData( examinationReport.getExamintionStartTime(), "yyyy-MM-dd HH:mm:ss"):"";
			String endTime= examinationReport.getExamintionEndTime()!=null?CommonHelper.formatData( examinationReport.getExamintionEndTime(), "yyyy-MM-dd HH:mm:ss"):"";
			chartItem.setValue("estart", startTime);
			chartItem.setValue("eend", endTime);
			chartItem.setValue("eover",   examinationReport.getEndTime().toString() );
			chartItem.setValue("stuID", examinationReport.getEmployee().getCode());
			chartItem.setValue("name", examinationReport.getEmployee().getName());
			chartItem.setValue("depName", examinationReport.getEmployee().getDepartment().getName());
			String score=examinationReport.getScorePecent();
			chartItem.setValue("isPass", examinationReport.isPass() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677"));
			chartItem.setValue("score", score);

			//oTable.addRow(chartItem);
			rowArr.add(chartItem);
		}
		
		return nTotalCount;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectScoreRank(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> rowArr=new ArrayList<DataRow>();
		int total=selectScoreRankInner(request, rowArr);
		for (DataRow oRow:rowArr) {
			oTable.addRow(oRow);	
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	
	public Integer queryExamReportInner(List<Examination> list,    HttpServletRequest request)
	{
		List<String> oFitlerList = new ArrayList<String>();

		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			oFitlerList.add(" E.name like \'%" + request.getParameter("name") + "%\' ");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").isEmpty()) {
			oFitlerList.add(" E.type.name like \'%" + request.getParameter("type") + "%\' ");
		}

		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
			oFitlerList.add(" E.startTime >= \'" + request.getParameter("startTime") +"\'" );
		}
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {
			oFitlerList.add(" E.deadline <= \'" + request.getParameter("endTime") +"\'" );
		}
		if (request.getParameter("exams") != null && !request.getParameter("exams").isEmpty()) {
			JSONArray e_Arrays=JSONArray.parseArray(request.getParameter("exams"));
			String eids="";
			if(e_Arrays.size()>0) {
				for (Object object : e_Arrays) {
					if(eids.isEmpty()) {
						eids+="\'" + object.toString() + "\'";//" employee.id=\'"+userId+"\'";
					}else {
						eids+=",\'" + object.toString() + "\'";
					}	
				}
				oFitlerList.add(" E.id in(" + eids +")" );
			}
		}
		
		//oFitlerList.add("((Q!=null and Q.state=1) or (E.state=1 and E.isPart=0))");
		oFitlerList.add("( (E.state=1 and E.isPart=0))");
		 
		
		if(request.getParameter("filters") != null &&!request.getParameter("filters").isEmpty() )
		{
			JSONObject filter = JSONObject.parseObject(request.getParameter("filters"));
			
			List<String> cmdList = new ArrayList<String>();
			
		    JSONArray rules = 	filter.getJSONArray("rules") != null ? 	filter.getJSONArray("rules") : new JSONArray();
		    for(int i=0; i<rules.size(); ++i)
		    {
		    	JSONObject rule = rules.getJSONObject(i);
		    	
		    	String field=rule.getString("field");
		    	String op=rule.getString("op");
		    	String data=rule.getString("data");
		    	
		    	if(field.equals("code"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.code =\'" + data + "\'");
		    			
		    		}
		    		if(op.equals("cn"))
		    		{
		    			cmdList.add(" E.code like \'%" + data + "%\'");
		    			
		    		}
		    		 
		    	}
		    	
		    	if(field.equals("name"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.name =\'" + data + "\'");
		    			
		    		}
		    		if(op.equals("cn"))
		    		{
		    			cmdList.add(" E.name like \'%" + data + "%\'");
		    			
		    		}
		    		 
		    	}
		    	
		    	if(field.equals("startTime"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.startTime = \'" + data +"\'");    			
		    		}
		    		
		    		if(op.equals("ne"))
		    		{
		    			cmdList.add(" (E.startTime is null or E.startTime != \'" + data +"\')");    		
		    		}
		    		
		    		
		    		if(op.equals("lt"))
		    		{
		    			cmdList.add(" E.startTime < \'" + data +"\'");
		    		}
		    		if(op.equals("le"))
		    		{
		    			cmdList.add(" E.startTime <= \'" + data +"\'");
		    		}
		    		if(op.equals("ge"))
		    		{
		    			cmdList.add(" E.startTime > \'" + data +"\'");
		    		}
		    		if(op.equals("gt"))
		    		{
		    			cmdList.add(" E.startTime >= \'" + data +"\'");
		    		}
		    		
		    	}
		    	
		    	if(field.equals("endTime"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.deadline = \'" + data +"\'");
		    		}
		    		
		    		if(op.equals("ne"))
		    		{
		    			cmdList.add(" (E.deadline is null or E.deadline != \'" + data +"\')");   			
		    		}
		    				    		
		    		
		    		if(op.equals("lt"))
		    		{
		    			cmdList.add(" E.deadline < \'" + data +"\'");
		    		}
		    		if(op.equals("le"))
		    		{
		    			cmdList.add(" E.deadline <= \'" + data +"\'");
		    		}
		    		if(op.equals("ge"))
		    		{
		    			cmdList.add(" E.deadline > \'" + data +"\'");
		    		}
		    		if(op.equals("gt"))
		    		{
		    			cmdList.add(" E.deadline >= \'" + data +"\'");
		    		}
		    		
		    	}
		  
		    }
		    
		    String groupOp=filter.getString("groupOp");
		    
		    if(groupOp.equals("AND"))
		    {
		    
		    	for(String iter : cmdList)
		    	{
		    		oFitlerList.add(iter);
		    	}
		    }
		    if(groupOp.equals("OR"))
		    {
		    		oFitlerList.add(TableHelper.buildOrfilter(cmdList));
		    	 
		    }
			
		}
		
		
		String strFilterAdminCourse = "";
		
		if(request.getParameter("authcode") != null  )
		{			
			JSONObject ret = 	CommonHelper.createAuthorityFilterByCode(request.getParameter("authcode"),
					this.trainWebServer.getMediator(), "E.creator");		 
			 	
			 if(!ret.containsKey(Authority.isaddmin))
			 { 		
				 @SuppressWarnings("unchecked")
				 List<String> examinationIdList =dao.getSession().createSQLQuery( "select  id   from Examination    where \'"+GlobalInfo.getUserInfo()+"\' in  (select  Employee_id from Examination_Employee adminset1_ where Examination.id= Examination_id) ").list();
				 List<String> fitlerOrLister = new ArrayList<String>();
				 for(String iter : examinationIdList){
					 
					  if(strFilterAdminCourse.isEmpty())
					  {
						  strFilterAdminCourse = "\'"+ iter +"\'";
					  }
					  else
					  {
						  strFilterAdminCourse += ",\'"+ iter +"\'";
					  }
				 }
				 if(!strFilterAdminCourse.isEmpty()){
					 
					  strFilterAdminCourse = " E.id in ("+ strFilterAdminCourse+")";
				 }
				 fitlerOrLister.add(strFilterAdminCourse);
				 fitlerOrLister.add(ret.getString("cmd"));
				 oFitlerList.add( TableHelper.buildOrfilter(fitlerOrLister) );
			 }
		}
		int		nTotalCount = Integer.parseInt(examinationDao
				.findCountByHQL("select count(*) from Examination as E " + TableHelper.buildfilter(oFitlerList, true)  ) 
				.toString());

		//((Integer.parseInt(request.getParameter("page"))) - 1) 				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request );

		String strOrder = "";
		if(request.getParameter("sidx")!=null) {
			if (request.getParameter("sidx").toString().equals("code")) {
				strOrder = " order by E.code " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("name")) {
				strOrder = " order by E.name " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("type")) {
				strOrder = " order by E.type.name " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("createtime")) {
				strOrder = " order by E.createDate " + request.getParameter("sord");
			}
		} else {
			strOrder = " order by E.createDate desc";
		}

		List<Examination> listTemp =   dao.findByHQL(
				"from Examination as E " + TableHelper.buildfilter(oFitlerList, true)  + strOrder, Examination.class, nStartIndex,
				nRowsCount);
		
		for (Examination iter : listTemp) {
			list.add(iter);
		}
		return nTotalCount;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ,readOnly = true)
	public JSONObject queryExamReport(HttpServletRequest request) {

		List<Examination> examinationDaoList = new ArrayList<Examination>();
		
		int nTotalCount  = queryExamReportInner(examinationDaoList, request  );
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		JSONObject param=JSONObject.parseObject(request.getParameter("param"));
		
		for (int i = 0; i < examinationDaoList.size() ; i++) {

			Examination examination = examinationDaoList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", examination.getId());
			oRow.setValue("code", examination.getCode());
			oRow.setValue("name", examination.getName());// 根据存储的资源文件key获取

			if (examination.getType() == null || examination.getType().getName() == null ) {
				continue;
			}

			oRow.setValue("createtime", examination.getCreateDate().toString());
			oRow.setValue("type", examination.getType().getName());
			oRow.setValue("typeId", examination.getType().getId());
			
			if (examination.getExamReportItem() != null) {
				//根据过滤条件进行条件过滤
				if(param!=null) {
					examination.getExamReportItem().update(dao.getSession(), dao , param);
				}
				oRow.setValue("memberNumber", examination.getExamReportItem().getMemberNumber());

				int number = examination.getExamReportItem().getNumber();
				
				oRow.setValue("number", number);

				oRow.setValue("avg",0);
				
				if (examination.getExamReportItem() != null && examination.getExamReportItem().getMemberNumber() > 0) {
					
					int mebn=examination.getExamReportItem().getMemberNumber();
					
					oRow.setValue("avg",mebn!=0?String.format("%.1f", number * 100.0 / examination.getExamReportItem().getMemberNumber()):0);
				}

				oRow.setValue("passnumber", examination.getExamReportItem() == null ? "??"
						: examination.getExamReportItem().getPassnumber());
				if (number > 0) {
					oRow.setValue("passaigo", String.format("%.1f", examination.getExamReportItem().getPassaigo()));

				} else {
					oRow.setValue("passaigo", "0");
				}

				oRow.setValue("avgscore", String.format("%.1f", examination.getExamReportItem().getAvgscore()));
			}
			
			if(examination.getCreator() != null)
			{
				oRow.setValue("creator", examination.getCreator().getName());
			}
			// oRow.setValue("cteateTime", examination.getStateText());
			oRow.setValue("profile", examination.getProfile());

			oRow.setValue("state", examination.getStateText());

			oRow.setValue("paperId", examination.getPaper() != null ? examination.getPaper().getId() : "");
			oRow.setValue("fixPemission", examination);
		
			if (examination.getImgServerPath() != null) {

				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+examination.getImgServerPath(); 
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
				
				oRow.setValue("fileUrl", str);//文件URL地址
				oRow.setValue("filePath", examination.getImgServerPath());//文件相对路径		
			}else{
				oRow.setValue("fileUrl", "");//文件URL地址
				oRow.setValue("filePath", "");//文件相对路径		
			}
			
			oRow.setValue("startTime", examination.getStartTime() == null?"":CommonHelper.formatData(examination.getStartTime(), "yyyy-MM-dd HH:mm"));
			oRow.setValue("endTime", examination.getDeadline() == null?"":CommonHelper.formatData(examination.getDeadline(), "yyyy-MM-dd HH:mm"));
			
			Set<ExaminationReport> eps=examination.getExaminationReportList();
			
			if(eps.size()!=0) {
				Long useTime=eps.stream().mapToLong(x->x.getUseTime()).sum()/eps.size();
				int number=eps.stream().mapToInt(x->x.getExaminationPaper().getQuestionNumber(redisListUtil)).sum();
				oRow.setValue("avgUseTime", useTime/1000);
				oRow.setValue("avgQuesTime", number == 0 ? 0 : useTime/(1000*number));
			}
			
			oTable.addRow(oRow);
		}
		// oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ,readOnly = true)
	public JSONObject queryAIExamReport(JSONObject jsonObject) {
		JSONObject resultObj = new JSONObject();
		Map<String, Object> map = new HashMap<>();
		for (String key : jsonObject.keySet()) {
			map.put(key, jsonObject.get(key));
		}
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), map);
		JSONObject dataObj = new JSONObject();
		JSONArray code = new JSONArray();
		JSONArray name = new JSONArray();
		JSONArray memberNumber = new JSONArray();
		JSONArray number = new JSONArray();
		JSONArray passNumber = new JSONArray();
		JSONArray avg = new JSONArray();
		JSONArray passaigo = new JSONArray();
		JSONArray avgscore = new JSONArray();
		JSONArray startTime = new JSONArray();
		JSONArray endTime = new JSONArray();
		JSONArray avgUseTime = new JSONArray();
		JSONArray avgQuesTime = new JSONArray();
		List<Examination> examinationList = new ArrayList<>();
		try {
			int total = queryExamReportInner(examinationList, request);
			for (int i = 0; i < examinationList.size(); i++) {
				Examination exam = examinationList.get(i);
				code.add(exam.getCode());
				name.add(exam.getName());
				memberNumber.add(exam.getExamReportItem() != null ? exam.getExamReportItem().getMemberNumber() : 0);
				number.add(exam.getExamReportItem() != null ? exam.getExamReportItem().getNumber() : 0);
				passNumber.add(exam.getExamReportItem() != null ? exam.getExamReportItem().getPassnumber() : 0);
				avg.add(exam.getExamReportItem() != null && exam.getExamReportItem().getMemberNumber() > 0 ?
						String.format("%.1f", exam.getExamReportItem().getNumber() * 100.0 / exam.getExamReportItem().getMemberNumber()) : 0);
				passaigo.add(exam.getExamReportItem() != null && exam.getExamReportItem().getNumber() > 0 ?
						String.format("%.1f", exam.getExamReportItem().getPassaigo()) : 0);
				avgscore.add(exam.getExamReportItem() != null ? String.format("%.1f", exam.getExamReportItem().getAvgscore()) : 0);
				startTime.add(exam.getStartTime() != null ? CommonHelper.formatData(exam.getStartTime(), "yyyy-MM-dd HH:mm:ss") : "");
				endTime.add(exam.getDeadline() != null ? CommonHelper.formatData(exam.getDeadline(), "yyyy-MM-dd HH:mm:ss") : "");
				if (!exam.getExaminationReportList().isEmpty()) {
					Long useTime = exam.getExaminationReportList().stream().mapToLong(x -> x.getUseTime()).sum() / exam.getExaminationReportList().size();
					int num = exam.getExaminationReportList().stream().mapToInt(x -> x.getExaminationPaper().getQuestionNumber(redisListUtil)).sum();
					avgUseTime.add(useTime / 1000);
					avgQuesTime.add(num != 0 ? useTime / (1000L * num) : 0);
				} else {
					avgUseTime.add(0);
					avgQuesTime.add(0);
				}
			}
			dataObj.put(LangHelper.getMessage("auto_638"), code);
			dataObj.put(LangHelper.getMessage("auto_1808"), name);
			dataObj.put(LangHelper.getMessage("auto_2197"), memberNumber);
			dataObj.put(LangHelper.getMessage("auto_2396"), number);
			dataObj.put(LangHelper.getMessage("auto_2397"), passNumber);
			dataObj.put(LangHelper.getMessage("auto_2390") + "%", avg);
			dataObj.put(LangHelper.getMessage("auto_2046") + "%", passaigo);
			dataObj.put(LangHelper.getMessage("auto_1913"), avgscore);
			dataObj.put(LangHelper.getMessage("0000_starttime"), startTime);
			dataObj.put(LangHelper.getMessage("0000_endtime"), endTime);
			dataObj.put(LangHelper.getMessage("x_0545") + "(" + LangHelper.getMessage("auto_2074") + ")", avgUseTime);
			dataObj.put(LangHelper.getMessage("x_0546") + "(" + LangHelper.getMessage("auto_2074") + ")", avgQuesTime);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			resultObj.put("code", 503);
			resultObj.put("message", LangHelper.getMessage("s_error_0001"));
			resultObj.put("data", new JSONObject());
			return resultObj;
		}

		resultObj.put("code", 200);
		resultObj.put("message", "success");
		resultObj.put("data", dataObj);
		return resultObj;
	}

	/* 判断试卷当前状态，已发布或者已被引用考试，则无法编辑，可下一步查看题目列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject checkPaperState(HttpServletRequest request) {
		String type = request.getParameter("type");

		String parentId = request.getParameter("parentId");
		
		String id = request.getParameter("id");
		
		if (examinationReportDao.findReport_Paper(id).size()>0){
			
		 	return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1767")+"");
		}
		if(checkPublicState(type,parentId)) {
			
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1807")+"");
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	public boolean checkPublicState(String type,String parentId) {
		TrainState state=TrainState.nopublish;
		if (type.equals("forexam")) {

			Examination examination = examinationDao.findById(parentId);

			state=examination.getState();

		} else if (type.equals("forCourse")) {

			Course course = courseDao.findById(parentId);

			state=course.getState();
		} else if (type.equals("forCompetition")) {
			CompProcess compProcess = dao.findById(parentId, CompProcess.class);
			state = compProcess.getState();
		}
		return state.equals(TrainState.publish);
	}
	/**导出线下任务模板
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportExamSituationForm(HttpServletRequest request)throws IOException{
		
		//列表过滤查询


		List<Examination> examinationDaoList = new ArrayList<Examination>();

		int nTotalCount  = queryExamReportInner(examinationDaoList, request  );
		
		
		List<List<Object>> list = new ArrayList<List<Object>>();
		//1.读取考试成绩情况
		for (int i = 0; i < examinationDaoList.size() && i < (nTotalCount); i++) {

			Examination examination = examinationDaoList.get(i);
			List<Object> oRow = new ArrayList<Object>();
			oRow.add(examination.getCode());// 根据存储的资源文件key获取

			oRow.add(examination.getName());// 根据存储的资源文件key获取

			 

			if (examination.getType() == null || examination.getType().getName() == null) {
				continue;
			}

		 if(examination.getExamReportItem() != null)
		 {
			int nmemnumber = examination.getExamReportItem().getMemberNumber();//    (examination.getCourseMemberList()  == null) ? 0
					//: examination.getEmployeeMemberList(dao).size();
			oRow.add( nmemnumber);

			int number =examination.getExamReportItem().getNumber();//  examination.getExaminationNumber(dao);
			oRow.add(  number );
			
			oRow.add(examination.getExamReportItem().getPassnumber());//  examination.getPassNumber(dao));

			
			if(nmemnumber > 0 )
			{
				oRow.add(   String.format("%.1f",number*100.0/nmemnumber));
				
			}else
			{
				oRow.add(   "0");	
			}
	
			if(number > 0)
			{
				oRow.add(   String.format("%.1f",examination.getExamReportItem().getPassnumber()*100.0/number));
				
			}
			else
			{
				oRow.add(   "0");	
			}
			
			oRow.add(    String.format("%.1f", examination.getExamReportItem().getAvgscore() ));
			
		 }
		 
			
			 
			oRow.add(  examination.getStartTime() == null?"":examination.getStartTime().toString()  );
			oRow.add(  examination.getDeadline() == null?"":examination.getDeadline().toString()  );
			
			
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/score_exam_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "score.xlsx");
		
		return response;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportScoreRankForm(HttpServletRequest request) {
		
		List<DataRow> rowArr=new ArrayList<DataRow>();
		selectScoreRankInner(request, rowArr);
		List<List<Object>> list = new ArrayList<List<Object>>();
		for (DataRow row:rowArr) {
			List<Object> oRow=new ArrayList<Object>();

			/*
			 * ""+LangHelper.getMessage("auto_1808")+"",""+LangHelper.getMessage("0000_starttime")+"",""+LangHelper.getMessage("0000_endtime")+"",""+LangHelper.getMessage("auto_1809")+"",""+LangHelper.getMessage("auto_1810")+"",""+LangHelper.getMessage("auto_1811")+"",""+LangHelper.getMessage("2001_10")+"",""+LangHelper.getMessage("auto_1812")+"",""+LangHelper.getMessage("auto_1743")+""
		     'id',"ename","estart","eend","eover",'stuID',"name",'depName','isPass',"score"
			 * */

			oRow.add(row.getValue("ename")!= null ? row.getValue("ename").toString() : "");//考试名称
			oRow.add(row.getValue("estart")!= null ? row.getValue("estart").toString() : "");//开始时间
			oRow.add(row.getValue("eend")!= null ? row.getValue("eend").toString() : "");//结束时间
			oRow.add(row.getValue("eover")!= null ? row.getValue("eover").toString() : "");//完成时间
			oRow.add(row.getValue("stuID")!= null ? row.getValue("stuID").toString() : "");//学员编号
			oRow.add(row.getValue("name")!= null ? row.getValue("name").toString() : "");//学员名称
			oRow.add(row.getValue("depName")!= null ? row.getValue("depName").toString() : "");//部门
			oRow.add(row.getValue("isPass")!= null ? row.getValue("isPass").toString().equals("1")? ""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"" : "");//是否及格
			oRow.add(row.getValue("score")!= null ? row.getValue("score").toString() : "");//分数
			list.add(oRow);
		}

		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/score_rank_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "scoreRank.xlsx");
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		return response;
	}

	public JSONObject deletePreExercise(HttpServletRequest request) {
		
		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();
			Examination exam=dao.findById(oSession,request.getParameter("id"),Examination.class);
			ExaminationPaper pre=exam.getExercise();
			if(pre!=null) {
				//解除对象关联
				exam.setPreExercise(null);
				exam.setExercise(null);
				pre.setExamination(null);
				dao.update(oSession,pre);
				dao.update(oSession,exam);
			}else {
				return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1813")+"");
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1814")+"");
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject startupBeforExamination(HttpServletRequest request) {
		String type=request.getParameter("type");
		Map<Employee,ExamError_enum> runtimeState=new HashMap<>();
		ExamEmployeeRunState examEmployeeRunState=null;
		ExamTaskEmployeeRunState eTaskEmployeeRunState=null;
		String name="";
		String pagerId = "";
		
		if (type.equals("forexam")) {
			
			Examination examination=dao.findById(request.getParameter("parentId"), Examination.class);
			if(examination.getFixPermission()) {
				return OperResult.onlyCreateResult(OperResult.Success,"");
			}
			//runtimeState=examination.getExamEmpRuntimeState(dao);
			examEmployeeRunState=examination.getExamEmpRuntimeState(dao,null);
			runtimeState=examEmployeeRunState.getExam_runtime_State();
			dao.update(examination);
			if(examEmployeeRunState.getExamination() == null){
				examEmployeeRunState.setExamination(examination);
			}
			name= examination.getName();
			pagerId = examination.getPaper() != null ?  examination.getPaper().getId() : "" ;
		} else if (type.equals("forCourse")) {
			
			JSONObject backJson=new JSONObject();
			CourseTaskExamination courseTaskExamination=dao.findById(request.getParameter("parentId"), CourseTaskExamination.class);
			if(courseTaskExamination.getCanReCheck()) {
				return OperResult.onlyCreateResult(OperResult.Success,"");
			}
			if(!courseTaskExamination.startupTask(backJson)) {
				return backJson;
			}
			/*runtimeState=courseTaskExamination.getExam_runtime_State();*/
			eTaskEmployeeRunState=courseTaskExamination.getExamEmpRuntimeState(dao, null);
			runtimeState=eTaskEmployeeRunState.getExam_runtime_State();
			dao.update(courseTaskExamination);
			
			pagerId = courseTaskExamination.getExaminationPaper() != null ?  courseTaskExamination.getExaminationPaper().getId() : "" ;
			name=courseTaskExamination.getTitle();
		} else if (type.equals("forCompetition")) {
			Examination examination = dao.findById(request.getParameter("parentId"), Examination.class);
			if (examination.getFixPermission()) {
				return OperResult.onlyCreateResult(OperResult.Success,"");
			}
			//runtimeState=examination.getExamEmpRuntimeState(dao);
			examEmployeeRunState = examination.getExamEmpRuntimeState(dao, null);
			runtimeState = examEmployeeRunState.getExam_runtime_State();
			dao.update(examination);
			if (examEmployeeRunState.getExamination() == null){
				examEmployeeRunState.setExamination(examination);
			}
			
			pagerId = examination.getPaper() != null ?  examination.getPaper().getId() : "" ;
		}
		Employee currentUser=dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		if (runtimeState.containsKey(currentUser)) {
			
			if(runtimeState.get(currentUser).equals(ExamError_enum.unSubmit)){
				//未提交退出
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1815")+"");
				
			}else if(runtimeState.get(currentUser).equals(ExamError_enum.refreshBrowser)) {
				//刷新浏览器
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1816")+"");
			}
			runtimeState.put(currentUser, ExamError_enum.unSubmit);
		}else {
			//保存当前状态，若提交后则改为提交
			runtimeState.put(currentUser, ExamError_enum.unSubmit);
		}
		if(examEmployeeRunState != null){
			dao.saveOrUpdate(examEmployeeRunState);
		}
		if(eTaskEmployeeRunState != null){
			dao.saveOrUpdate(eTaskEmployeeRunState);
		}
		
		if(StringUtils.isNotEmpty(pagerId)) {
			Map<String, Object> planRequestMap=new HashMap<>();
			planRequestMap.put("id",  pagerId); 
			checkPaperSetState(new ParameterRequestWrapper(request, planRequestMap));
		}
		//开始考试操作日志
		try {
				
			JSONArray logArray=new JSONArray();
			logArray.add("auto_1808"+":"+name);
			logArray.add("auto_1409"+":"+CommonHelper.formatTimestampToDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_629",logArray.toJSONString());
		
		} catch (Exception e) {
			
		}
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject operationMistakeApply(HttpServletRequest request) {
		
		String type=request.getParameter("type");
		Employee employee=dao.findById(request.getParameter("id"), Employee.class);
		if (type.equals("forExam")) {
			
			Examination examination=dao.findById(request.getParameter("parentId"), Examination.class);
			//examination.getExam_runtime_State().put(employee, ExamError_enum.allowed);
			ExamEmployeeRunState  eEmployeeRunState=examination.getExamEmpRuntimeState(dao, null);
			if(eEmployeeRunState.getExamination() == null){
				eEmployeeRunState.setExamination(examination);
			}
			eEmployeeRunState.getExam_runtime_State().put(employee, ExamError_enum.allowed);
			dao.saveOrUpdate(eEmployeeRunState);
			
		} else if (type.equals("forCourse")) {

			CourseTaskExamination courseTask=dao.findById(request.getParameter("parentId"), CourseTaskExamination.class);
			//courseTask.getExam_runtime_State().put(employee, ExamError_enum.allowed);
			courseTask.putExamEmpRuntimeState(employee, ExamError_enum.allowed, dao, null);
		} else if (type.equals("forCompetition")) {
			Examination examination = dao.findById(request.getParameter("parentId"), Examination.class);
			//examination.getExam_runtime_State().put(employee, ExamError_enum.allowed);
			if (examination != null) {
				ExamEmployeeRunState eEmployeeRunState = examination.getExamEmpRuntimeStateForCompetition(dao, null);
				if (eEmployeeRunState.getExamination() == null) {
					eEmployeeRunState.setExamination(examination);
				}
				eEmployeeRunState.getExam_runtime_State().put(employee, ExamError_enum.allowed);
				dao.update(eEmployeeRunState);
			}
		}
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryExamMistake(HttpServletRequest request) {
		//分页
	
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		int total=0;
		//排序
		//过滤
		String id=request.getParameter("id");
		String type=request.getParameter("type");
		String name=request.getParameter("name");
		Map<Employee, ExamError_enum> errorCode=new HashMap<Employee, ExamError_enum>();
		if (type.equals("forExam")) {
			
			Examination examination=dao.findById(id, Examination.class);
			
			//errorCode=examination.getExam_runtime_State();
			ExamEmployeeRunState  eEmployeeRunState=examination.getExamEmpRuntimeState(dao, null);
			errorCode=eEmployeeRunState.getExam_runtime_State();
			
		} else if (type.equals("forCourse")) {

			CourseTaskExamination courseTaskExamination=dao.findById(id, CourseTaskExamination.class);
			
//			errorCode=courseTaskExamination.getExam_runtime_State();
			ExamTaskEmployeeRunState  eEmployeeRunState=courseTaskExamination.getExamEmpRuntimeState(dao, null);
			errorCode=eEmployeeRunState.getExam_runtime_State();
		} else if (type.equals("forCompetition")) {
			Map<Examination, Map<Employee, ExamError_enum>> allErrorCode = new HashMap<>();
			CompProcess compProcess = dao.findById(id, CompProcess.class);
			for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
				for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
					if (task == null || task.getExamination() == null) {
						continue;
					}
					allErrorCode.put(task.getExamination(), task.getExamination().getExamEmpRuntimeState(dao, null).getExam_runtime_State());
//					ExamEmployeeRunState eEmployeeRunState = task.getExamination().getExamEmpRuntimeState(dao, null);
//					errorCode.putAll(eEmployeeRunState.getExam_runtime_State());
				}
			}
			for (Examination examination : allErrorCode.keySet()) {
				Map<Employee, ExamError_enum> exam_runtime_State = allErrorCode.get(examination);
				for (Employee employee : exam_runtime_State.keySet()) {
					if (employee.getDeleted()) {
						continue;
					}
					if (exam_runtime_State.get(employee).equals(ExamError_enum.submit)) {
						continue;
					}
					if (StringUtils.isNotBlank(name)) {
						if (!employee.getName().contains(name)) {
							continue;
						}
					}
					if (total >= nStartIndex && total < nStartIndex + nRowsCount) {
						DataRow dataRow = oTable.newRow();
						dataRow.setValue("id", employee.getId());
						dataRow.setValue("name", employee.getName());
						dataRow.setValue("examId", examination.getId());
						dataRow.setValue("examName", examination.getName());
						dataRow.setValue("dep", employee.getDepartment().getName());
						dataRow.setValue("errorCode", LangHelper.getMessage(exam_runtime_State.get(employee).toString()));
						dataRow.setValue("operation", exam_runtime_State.get(employee).ordinal());
						oTable.addRow(dataRow);
					}
					total++;
				}
			}

			return TableHelper.createJsonFromTable(request, oTable, total);
		}
		//int nTotalCount =  errorCode.size();
		Set<Employee> empSet=errorCode.keySet();
        Iterator<Employee> item=empSet.iterator();
        LinkedHashMap<Employee, ExamError_enum> linkedMap=new LinkedHashMap<>(errorCode);
    	while(item.hasNext()){

			Employee employee = item.next();
			if (employee.getDeleted()) {
				continue;
			}
    		if(errorCode.get(employee).equals(ExamError_enum.submit)) {
    			continue;
    		}
    		if(name!=null&&!name.isEmpty()) {
    			if(!employee.getName().contains(name)) {
    				continue;
    			}
    		}
    		if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				DataRow oRow = oTable.newRow();
				oRow.setValue("id", employee.getId());
				oRow.setValue("name",employee.getName());
				oRow.setValue("dep",employee.getDepartment().getName());
				oRow.setValue("errorCode", LangHelper.getMessage(errorCode.get(employee).toString()));
				oRow.setValue("operation", errorCode.get(employee).ordinal());
				oTable.addRow(oRow);
    		}
    		total++;
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public int queryExamScoreAnalyzeInner(HttpServletRequest request, List<JSONObject> resultList)
	{
		int nRowsCount = TableHelper.parseRows(request );
	 	
		int nStartIndex =   TableHelper.parseStartIndex(request );
		
		List<String> oList =   CommonHelper.splitToArry(request.getParameter("examid"), ",");
		
		String strtemp = "";
		for (String iter : oList) {
			if (strtemp.isEmpty()) {
				strtemp = "\'" + iter + "\'";
			} else {
				strtemp += ",\'" + iter + "\'";
			}
		}
		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add("E.id in (" + strtemp + ")");
		
		List<Employee> employeeFilters=this.trainWebServer.authorityRangeFilter(TrainAuthorityCode._SCOREANALYZE.toString());
		String strAuth = "";
		if(employeeFilters.size()>0) {
			
			for (Employee iter : employeeFilters) {
				if (strAuth.isEmpty()) {
					strAuth = "\'" + iter.getId() + "\'";
				} else {
					strAuth += ",\'" + iter.getId() + "\'";
				}
			}
			oFitlerList.add("(E.creater.id in (" + strAuth + ") or E.creater=null)");
		}
		List<ExaminationPaper> papers=dao.findByHQL("from ExaminationPaper E"+TableHelper.buildfilter(oFitlerList,true), ExaminationPaper.class,nStartIndex,nRowsCount);
		
		int totalCount=Integer.parseInt (dao.findCountByHQL("select Count(*) from ExaminationPaper E"+TableHelper.buildfilter(oFitlerList,true)).toString());
		
		//List<JSONObject> resultList = new ArrayList<JSONObject>();
		
		JSONArray distances=JSONArray.parseArray(request.getParameter("distances"));
		//for(String iter : oList)
		for(int i=0;i< papers.size(); ++i)
		{
			//String iter = oList.get(i);
			
			ExaminationPaper paper =papers.get(i);	//dao.findById(iter,  ExaminationPaper.class);
			
			JSONObject dyInfo = new JSONObject();
			 
			paper.getFrom(dyInfo);
			
			if(paper.getExamination() != null)
			{
			  //if(paper.getExamination().getOwnerTrainClass() == null)
				{
					 
					paper.getExamination().reportScoreDistribution(dao,dyInfo,distances);
					dyInfo.put("name", paper.getName());
					dyInfo.put("id", String.valueOf(i));
				}
				 
			}
			else if(paper.getCourse() != null)
			{
				paper.getCourse().reportScoreDistribution(dao,dyInfo, paper.getId(),distances);
				dyInfo.put("name", paper.getName());
				dyInfo.put("id", String.valueOf(i));
				
			} else if (paper.getCompProcess() != null) {
				paper.getCompProcess().reportScoreDistribution(dao, dyInfo, paper.getId(), distances);
				dyInfo.put("id", String.valueOf(i));
				dyInfo.put("name", paper.getName());
			} else	
			{
				continue;
			}
			resultList.add(dyInfo);
		}
		return totalCount;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryExamScoreAnalyze(HttpServletRequest request) {
		
	 	
		// ((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
		 
		DataTable oTable = TableHelper.CreateTable(request);
	
		List<JSONObject> resultList = new ArrayList<JSONObject>();
		
		Integer totalCount=queryExamScoreAnalyzeInner(request,resultList);
		
		for(int i=0 ;i< resultList.size(); ++i)
		{
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", resultList.get(i).getString("id"));
			oRow.setValue("name",   resultList.get(i).getString("name") );
			oRow.setValue("number",   resultList.get(i).getString("number") );
			oRow.setValue("version",   resultList.get(i).getString("version") );
			oRow.setValue("from",   resultList.get(i).getString("from") );
			oRow.setValue("fromName",   resultList.get(i).getString("fromName") );
			oRow.setValue("_1",  resultList.get(i).getString("_1")  );
			oRow.setValue("_2",  resultList.get(i).getString("_2")  );
			oRow.setValue("_3",  resultList.get(i).getString("_3")  );
			oRow.setValue("_4",  resultList.get(i).getString("_4")  );
			
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, totalCount);
	}
	
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public ResponseEntity<byte[]> exportExamScoreAnalyze(HttpServletRequest request) throws IOException {
		// TODO Auto-generated method stub
		
		List<JSONObject> resultList =new ArrayList<JSONObject>();
		Integer totalCount=queryExamScoreAnalyzeInner( request,resultList);
		
		List<List<Object>> list = new ArrayList<List<Object>>();
		//获取动态配置的列表head
		JSONArray heads=JSONArray.parseArray(request.getParameter("headNames"));
		List<Object> HeadInit=new ArrayList<Object>();
		for (int i = 0; i < heads.size(); i++) {
			String headName=heads.getString(i);
			if(headName.equals("id") || headName.equals(LangHelper.getMessage("auto_2085")) ) {
				continue;
			}
			HeadInit.add(headName);
		}
		list.add(HeadInit);
		//1.读取考试成绩情况
		for (int i = 0; i < resultList.size(); i++) {

		 
			List<Object> oRow = new ArrayList<Object>();
			 
			oRow.add(   resultList.get(i).getString("name"));			
			oRow.add(   resultList.get(i).getString("number"));
			/*oRow.add(   resultList.get(i).getString("version"));*/
			oRow.add(   resultList.get(i).getString("from"));
			oRow.add(   resultList.get(i).getString("fromName"));
			oRow.add(   resultList.get(i).getString("_1"));
			oRow.add(   resultList.get(i).getString("_2"));
			oRow.add(   resultList.get(i).getString("_3"));
			oRow.add(   resultList.get(i).getString("_4"));
			

			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/score_analyze_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "score.xlsx",1);
		
		return response;
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryexamanalye2(HttpServletRequest request) {
		// TODO Auto-generated method stub
		ExaminationPaper paper =	dao.findById(request.getParameter("examid"),  ExaminationPaper.class);
		
		JSONArray dyAry = new JSONArray();
		//权限范围过滤
		List<Employee> employeeFilters=this.trainWebServer.authorityRangeFilter(TrainAuthorityCode._SCOREANALYZE2.toString());

		if(paper.getExamination() != null)
		{
			if(employeeFilters.size()==0||employeeFilters.contains(paper.getExamination().getCreator())) {
				paper.getExamination().reportScoreDistribution2(dyAry,dao);
			}
		}
		else if(paper.getCourse() != null)
		{
			if(employeeFilters.size()==0||employeeFilters.contains(paper.getCourse().getEmployee())) {
				paper.getCourse().reportScoreDistribution2(dao,dyAry, request.getParameter("examid"));
			}
		} else if (paper.getCompProcess() != null) {
			if (!employeeFilters.isEmpty() || employeeFilters.contains(paper.getCompProcess().getCreateBy())) {
				paper.getCompProcess().reportScoreDistribution2(dao, dyAry, request.getParameter("examid"));
			}
		}


		List<String> depIDList =  	CommonHelper.splitToArry(request.getParameter("depid"),",");
	List<String> titleIDList =  	CommonHelper.splitToArry(request.getParameter("questiontitleid"),",");
	List<String> companyIDList =  	CommonHelper.splitToArry(request.getParameter("companyid"),",");
		
	Set<String> depIDSet = null; 
	
	if(depIDList.size() > 0)
	{
		depIDSet =
				new HashSet<String>();
		
		for(String iter : depIDList)
		{
			depIDSet.add(iter);
		}
	}
	
	if(companyIDList.size() > 0)
	{
		if(depIDSet ==null ){
			depIDSet =  new HashSet<String>();
		}
	
		
		for(String iter : companyIDList)
		{
			depIDSet.add(iter);
		}
	}
	
	
	Set<String> titleIDSet = null;  
	
	if(titleIDList.size() > 0)
	{
		titleIDSet =
				new HashSet<String>();
		
		for(String iter : titleIDList)
		{
			titleIDSet.add(iter);
		}
	}
	

	
		
		HashMap<String, HashMap<String, List<Double> > > map = new HashMap<String, HashMap<String,  List<Double> > >();
		
		HashMap<String, HashMap<String,HashSet<String> > > empMap = new HashMap<String, HashMap<String,HashSet<String>>>();//deip对应 titileid和对应的考生Id
		for(int i=0; i<dyAry.size(); ++i)
		{
			
			JSONObject curItem = dyAry.getJSONObject(i);
					
			if(titleIDSet != null)
			{
				if(!titleIDSet.contains(curItem.getString("titleid")   ))
				{
					continue;
				}
			}
			
			if(depIDSet != null)
			{
				if(!depIDSet.contains(curItem.getString("depid")   ))
				{
					continue;
				}
			}
			
			if(!map.containsKey(curItem.get("depid")))
			{
				map.put(curItem.getString("depid"), new HashMap<String, List<Double>>());
			}
			

			if(!map.get(curItem.get("depid")).containsKey(curItem.getString("titleid")))
			{
				map.get(curItem.get("depid")).put(curItem.getString("titleid"), new  ArrayList<Double>());
			}
			
			map.get(curItem.get("depid")).get(curItem.getString("titleid")).add(   curItem.getDouble("score"));
			
			
			if(!empMap.containsKey(curItem.get("depid")))
			{
				empMap.put(curItem.getString("depid"), new HashMap<String, HashSet<String>>());
			}
			
			if(!empMap.get(curItem.get("depid")).containsKey(curItem.getString("titleid")))
			{
				empMap.get(curItem.get("depid")).put(curItem.getString("titleid"), new  HashSet<String>());
				
			}
			empMap.get(curItem.get("depid")).get(curItem.getString("titleid")).add(curItem.getString("employeid"));
			 

		}
		
		HashMap<String, HashMap<String,  Double  > > resultMap = new HashMap<String, HashMap<String,   Double  > >();
		
		
		HashMap<String, HashMap<String,  Double  > > mapTemp = new HashMap<String, HashMap<String,   Double  > >();
		
		
		for(  Entry<String, HashMap<String, List<Double>>> iter : map.entrySet())
		{
			
			if(!mapTemp.containsKey(iter.getKey()))
			{
				 mapTemp.put(iter.getKey(), new   HashMap<String,  Double  > ());
			}
			
			
			for(  Entry<String, List<Double>>  Eiter :  iter.getValue().entrySet())
			{
				double d = 0;
				for(Double Diter: Eiter.getValue())
				{
					d+= Diter;
				}
				
				if(!mapTemp.get(iter.getKey()).containsKey(Eiter.getKey()))
				{
					if(Eiter.getValue().size() > 0)
					{
						/*mapTemp.get(iter.getKey()).put(Eiter.getKey(), d/Eiter.getValue().size());*/
					
						
						
						int empNum= 	empMap.get(iter.getKey()) != null && empMap.get(iter.getKey()).get(Eiter.getKey()) != null &&	empMap.get(iter.getKey()).get(Eiter.getKey()).size() >0 ? 	empMap.get(iter.getKey()).get(Eiter.getKey()).size(): 0;//考生个数
						mapTemp.get(iter.getKey()).put(Eiter.getKey(),   empNum > 0 ? d/empNum : 0);
					}
					else
					{
						mapTemp.get(iter.getKey()).put(Eiter.getKey(), 0.0);	
					}
				}
				
			}
		
		}
		
		
		
		
		for(  Entry<String, HashMap<String,  Double >> iter : mapTemp.entrySet())
		{
			for(  Entry<String,  Double >  Eiter :  iter.getValue().entrySet())
			{
				if(!resultMap.containsKey(Eiter.getKey()))
				{
					resultMap.put(Eiter.getKey(), new   HashMap<String,  Double  > ());
				}
				
				resultMap.get(Eiter.getKey()).put(iter.getKey(), Eiter.getValue());
			}
		}
		 
		JSONArray dyResult = new JSONArray();
		
		for(  Entry<String, HashMap<String,  Double >> iter : resultMap.entrySet())
		{
			JSONObject dyInfo = new JSONObject();
			
			dyInfo.put("title", LangHelper.getMessage( dao.findById(iter.getKey(), DataDictionaryItem.class).getName()));
			
			
			JSONArray dydeps =  new JSONArray();
			JSONArray dyscore =  new JSONArray();
			for(  Entry<String,  Double > Eiter : iter.getValue().entrySet())
			{
				dydeps.add(dao.findById(Eiter.getKey(), Department.class).getName());
				
				dyscore.add(Eiter.getValue());
			}
			
			dyInfo.put("dep", dydeps);
			dyInfo.put("score", dyscore);
			dyResult.add(dyInfo);
			
		}
		
		JSONObject dy = new JSONObject();
		dy.put("data", dyResult);
		
		return dy;
		
	}

	public JSONObject checkPaperSetState(HttpServletRequest request) {
		
		String paperId=request.getParameter("id");
		
		JSONObject respon=new JSONObject();
		
		ExaminationPaper paper=dao.findById(paperId, ExaminationPaper.class);
		
		boolean checkState=false;
		
		if(paper.getExamination()!=null) {
			
			checkState=paper.getExamination().checkPaperState(paper);
		}else if(paper.getCourse()!=null){
			checkState=paper.getCourse().checkPaperState(paper);
		} else if (paper.getCompProcess() != null) {
			checkState = paper.getCompProcess().checkPaperState(paper);
		} else {
			checkState=true;
		}
		if(!checkState) {
			if (paper.getCompProcess() != null) {
				throw new BizException("-1", LangHelper.getMessage("x_0728"));
			} else {
				throw new BizException("-1", LangHelper.getMessage("l_0005"));
			}
		}
		
		return respon;
	}

	
	/**
	 * TODO 考试管理-添加试卷对象
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addExaminationPager(HttpServletRequest request) {
		String type = request.getParameter("type");//forexam 或者 forCourse 或者 forCompetition
		String parentId = request.getParameter("parentId");//父类id,可能为考试或课程
		String paperId = request.getParameter("paperId");//试卷对象id

		ExaminationPaper examinationPaper = examinationPaperDao.findById(paperId);
		String newPaperId="";

		JSONObject jsonObj=new JSONObject();
		
		try {
			if (type.equals("forexam")) {
				Examination examination = examinationDao.findById(parentId);
				newPaperId=examination.clonePager2Examination(baseDaoNoGenerics.getSession(), baseDaoNoGenerics, examinationPaper,redisStringUtil);
			}else if (type.equals("forCourse")) {
				Course course = courseDao.findById(parentId);
				newPaperId=course.clonePager2Course(baseDaoNoGenerics.getSession(), baseDaoNoGenerics, examinationPaper);
			} else if (type.equals("forCompetition")) {
				CompProcess compProcess = dao.findById(parentId, CompProcess.class);
				newPaperId = compProcess.clonePager2Competition(baseDaoNoGenerics.getSession(), baseDaoNoGenerics, examinationPaper);
			}
			if(newPaperId.isEmpty()){
				jsonObj.put("result", "Failed");
				return jsonObj;
			}
		} catch (Exception e) {
			e.printStackTrace();
			jsonObj.put("result", "Failed");
			return jsonObj;
		}

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ));
		
		jsonObj.put("paperId", newPaperId);
		return jsonObj;
	}

	@Autowired
	private PaperDao paperDao;
	/**查询试卷库列表
	 * @param request
	 * @return
	 */
	public JSONObject queryPapersRepository(HttpServletRequest request) {
		
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
		
		String typeId=request.getParameter("typeId");
		
		List<ExaminationPaper> papers=new ArrayList<ExaminationPaper>();
		
		try {
			
			nTotalCount=paperDao.queryPapersRepository(nRowsCount,nStartIndex,papers,request);
		
		} catch (Exception e) {
			
			e.printStackTrace();
		}
		for (int i =0; i < papers.size(); i++) {
			
			DataRow oRow = oTable.newRow();
			
			ExaminationPaper examinationPaper = papers.get(i);
			
			oRow.setValue("id", examinationPaper.getId());
			
			oRow.setValue("name", examinationPaper.getName());

			oRow.setValue("score", examinationPaper.getFixedAllScore()>=0? (examinationPaper.getFixedAllScore() >0? String.format("%.1f",examinationPaper.getFixedAllScore()):"0"):"--");
			
			oRow.setValue("type", examinationPaper.getTaskEnum().ordinal());
			
			oRow.setValue("create", examinationPaper.getCreater()==null?"":examinationPaper.getCreater().getName());
			
			oRow.setValue("createtime", examinationPaper.getCreateTime()!=null?examinationPaper.getCreateTime().toString():"" );
			
			int number=examinationPaper.getQuestions().size();
				
			oRow.setValue("number",number);
			
			oRow.setValue("code",examinationPaper.getCode());
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Autowired
	private RedisListUtil redisListUtil;
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void resultReport(HttpServletRequest request) {

		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Examination.class.getSimpleName()+ "_Employee_" , GlobalInfo.getUserInfo()+
				"_ExanimationPaper_"+request.getParameter("pagerid"));

		JSONObject records=JSONObject.parseObject(request.getParameter("data"));//题目+答题记录

		redisStringUtil.set(strKey, records.toJSONString() , RedisUtilBase.ONEWEEK*7);//7天有效
		/*
		JSONObject responseResult=new JSONObject();

		Set<Answer> userAnserRecords=new HashSet<Answer>();

 		//获取已存在的answer
		Examination exam = dao.findById(request.getParameter("eid"), Examination.class);

		ExamEmployeeRecords examEmployeeRecords=exam.getExamEmpRecords(dao,null);
		Employee currentUser=dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		if(examEmployeeRecords != null){

			Map<Employee, RecordAnswers> empAnswerMap=examEmployeeRecords.getExam_record();		
			if(empAnswerMap != null && empAnswerMap.containsKey(currentUser) ){
				userAnserRecords=empAnswerMap.get(currentUser).getRecordSet();
			}
		}
		userAnserRecords = userAnserRecords != null ? userAnserRecords : new HashSet<Answer>();
		Answer answer=null;
		JSONObject param=JSONObject.parseObject(request.getParameter("data"));
		String id=request.getParameter("qid");
		Question qs=dao.findById(request.getParameter("qid"), Question.class);
		if(param !=null){

			for (Answer aw : userAnserRecords) {
				if(aw.getQuestion().getId().equals(id)) {
					answer=aw;
					break;
				}
			}

			if(answer==null) {
				answer=qs.createAnswer(param, dao);
			}else {
				answer.createAnswer(null, param, dao);
			}
 			dao.saveOrUpdate(answer);


 			//保存答案集合
 			if(examEmployeeRecords == null){
 				examEmployeeRecords= new ExamEmployeeRecords();
 				Map<Employee , RecordAnswers> eAnswerMap= new HashMap<Employee , RecordAnswers>();

 				RecordAnswers ansRecords=new RecordAnswers();
 				ansRecords.getRecordSet().add(answer);
 				dao.save(ansRecords);

 				eAnswerMap.put(currentUser,ansRecords);
 				examEmployeeRecords.setExam_record(eAnswerMap);
 			}else{
 				Map<Employee, RecordAnswers> empAnswerMap=examEmployeeRecords.getExam_record();		

 				if(empAnswerMap == null ){
 					empAnswerMap= new HashMap<Employee , RecordAnswers>();
 					RecordAnswers ansRecords=new RecordAnswers();
 	 				ansRecords.getRecordSet().add(answer);
 	 				empAnswerMap.put(currentUser,ansRecords);
 	 				dao.save(ansRecords);

 	 				examEmployeeRecords.setExam_record(empAnswerMap);
 				}else if( !empAnswerMap.containsKey(currentUser)){
 					RecordAnswers ansRecords=new RecordAnswers();
 	 				ansRecords.getRecordSet().add(answer);
 	 				dao.save(ansRecords);
 	 				empAnswerMap.put(currentUser,ansRecords);
 				}else{
 					empAnswerMap.get(currentUser).getRecordSet().add(answer);
  				}		 
 			}

 			dao.saveOrUpdate(examEmployeeRecords);

		}
		responseResult.put("code", 200);
		return responseResult;
		 */
 	}

	public RedisListUtil getRedisListUtil() {
		return redisListUtil;
	}

	public void setRedisListUtil(RedisListUtil redisListUtil) {
		this.redisListUtil = redisListUtil;
	}

	public MQSender getmQSender() {
		return mQSender;
	}

	public void setmQSender(MQSender mQSender) {
		this.mQSender = mQSender;
	}

 
	//导入学员数据文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile( HttpServletRequest request,Set<Employee> empSet) {
		
		//添加考试学员
		String examinationId= request.getParameter("id");
 
		try {
			Examination examination = examinationDao.findById(examinationId);
			
			if(examination.getIsClose())
			{
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
			}
			
			List<MemberBasic> allMemberList =examination.getCourseMemberAllList();
			
 			Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
			for(MemberBasic member :  allMemberList) {
				if(member.getEmployee() != null) {
					existEmpIds.add(member.getEmployee().getId());
				}
			}
			
			Timestamp  currentTime =new Timestamp(System.currentTimeMillis());
			for (Employee employee : empSet) {
							 				
				if (existEmpIds.contains(employee.getId())) {
					continue;
				}
				
				ExaminationMember examinationMember = new ExaminationMember();

				examinationMember.setId(UUID.randomUUID().toString());

				examinationMember.setEmployee(employee);
				examinationMember.setExamination(examination);
				examinationMember.setAddTime(currentTime);

				examinationMember.setExminationState(ExaminationState_enum.NotStarted);

				examinationMember.setMemberType(TrainMemberType_Enum.employee);

				examinationMemberDao.save(examinationMember);

				allMemberList.add(examinationMember);
			}
			
			updateExamReport(examination.getId());
			return OperResult.CreateResult(OperResult.Success);

		} catch (Exception e) {

			return OperResult.CreateResult(OperResult.Failed, e.getMessage());
		}
	}
	@Autowired
	private DistributionBase distribute;
	/**导出学员成绩报告（word)
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportExaminationReport(HttpServletRequest request) throws Exception{
				
		ResponseEntity<byte[]> response = exportExaminationReportInner(request, false, null);
		return response;
	}
	
	public ResponseEntity<byte[]> exportExaminationReportInner(HttpServletRequest request , boolean needFilePath ,JSONObject filePathObj) throws Exception{
				
		JSONObject obj=this.getExaminationReport(request,request.getParameter("id"),null);
		
		//获取填空题对象，标题格式化未纯文本,格式化答案
		JSONArray ary=obj.getJSONArray("data");
		
		for (int i = 0; i < ary.size(); i++) {
			JSONObject json=ary.getJSONObject(i);
			String formatAnswer="";
			if(json.get("questiontype")!=null){		
				if(json.getString("questiontype").equals(Question_Enum.FillQuestion.toString())) {
					
					json.put("title",CommonHelper.changeFillQuestionContent2Text(json.getString("title"),"___ "));
					JSONArray answers=json.getJSONArray("answer");
					for (int j = 0; j < answers.size(); j++) {
						JSONObject ans=answers.getJSONObject(j);
						formatAnswer+=ans.getString("value")+";";
					}					
					
				}else if(json.getString("questiontype").equals(Question_Enum.SingleQuestion.toString())) {
					
					JSONArray items=json.getJSONArray("items");
					String answers=json.getString("state");
					for (int j = 0; j < items.size(); j++) {
						JSONObject ans=items.getJSONObject(j);
						if(answers.equals(ans.getString("id"))) {
							formatAnswer+=ans.getString("no")+";";
						}
					}
				}else if(json.getString("questiontype").equals(Question_Enum.MutipleQuestion.toString())) {
					
					JSONArray items=json.getJSONArray("items");
					JSONArray answers=json.getJSONArray("state");
					for (int j = 0; j < items.size(); j++) {
						JSONObject ans=items.getJSONObject(j);
						for (Object object : answers) {
							if(object.toString().equals(ans.getString("id"))) {
								formatAnswer+=ans.getString("no")+";";
							}
						}
					}
				}else if(json.getString("questiontype").equals(Question_Enum.TrueOrFalseQuestion.toString())) {
					
					String isRight = json.getString("isright");
					String standardAnswer = json.getString("standardAnswer");
					String state = json.getString("state");
					
					if(StringUtils.isNotBlank(isRight)){
						json.put("isright",  isRight.equals("1")  ? LangHelper.getMessage("4000_true") : LangHelper.getMessage("4000_false"));
					}
					
					if(StringUtils.isNotBlank(standardAnswer)){
						json.put("standardAnswer",  standardAnswer.equals("1")  ? LangHelper.getMessage("4000_true") : LangHelper.getMessage("4000_false"));
					}
					
					if(StringUtils.isNotBlank(state)){
						json.put("state",  state.equals("1")  ? LangHelper.getMessage("4000_true") : LangHelper.getMessage("4000_false"));
					}		

					formatAnswer=json.getString("state");
					
				}else if(json.getString("questiontype").equals(Question_Enum.QuestAndAnswer.toString())) {
					
					formatAnswer=json.getString("state");
				}
			}
			json.put("formatAnswer",formatAnswer);
		}
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("examination_report_export"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 

			String xmlName="examination_report_export"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			
			String docxName="examination_report_export"+CommonHelper.getModuleFileLanguageType(request)+".doc";
			
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
			String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
			String customName= obj.getString("answer") + "_"+LangHelper.getMessage("4000_49_page")+"_" + exportExaminationReportTime + ".doc";
			
 			response = CommonHelper.exportFile(obj ,templateFileDes ,xmlName, docxName,customName,false,null, distribute,false,needFilePath,filePathObj); 
 			if(filePathObj != null) {
 	 			filePathObj.put("name", customName);
 			}
			
		} catch (IOException e) {

			e.printStackTrace();
		}
		return response;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadSnapPicture(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			
			if(!fileSuffix.equalsIgnoreCase(".jpg")&&!fileSuffix.equalsIgnoreCase(".jpeg")&& !fileSuffix.equalsIgnoreCase(".jpe")   && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1754")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684")+"");
			}
			// 设置文件上传路径
			String filePath =File.separator+FileDirectory_Enum.examinationSnapPath+File.separator+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	
				
				String rid=request.getParameter("rid");
				
				SnapExamination snap=new SnapExamination();
				snap.setUploadFileName(fileName);
				snap.setFilePath(filePath);
				dao.save(snap);
				return OperResult.CreateResult(OperResult.Success, snap.getId());

			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1755")+"");
			}
		}else{
			return OperResult.CreateResult(OperResult.Success, "");
		}
	}
	public JSONObject getLackEmoloyee(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		Examination exam=dao.findById(request.getParameter("id"),Examination.class);
		
		List<Employee> emps=exam.getEmployeeMemberList(dao.getSession(), dao, true);
		
		JSONObject param=JSONObject.parseObject(request.getParameter("param"));
		//根据过滤条件查询
		if(param!=null) {
			
			String cree=param.getString("cree");
			
			String creeP=param.getString("creep");
			
			String age=param.getString("age");
			
			if(param.get("sex")!=null&&param.getInteger("sex")!=-1) {
				emps=emps.stream().filter(x->x.getnSex().ordinal()==param.getInteger("sex")).collect(Collectors.toList());
			}
			if(cree!=null&&!cree.isEmpty()) {
				emps=emps.stream().filter(x->x.getQuarters().getName().contains(cree)).collect(Collectors.toList());
			}
			if(creeP!=null&&!creeP.isEmpty()) {
				emps=emps.stream().filter(x->x.getQuarters().getoPosition().getName().contains(creeP)).collect(Collectors.toList());
			}
			if(age!=null&&!age.isEmpty()) {
				//生日逆推
				String[] ageSplit=age.split("-");
				
				Calendar cf=Calendar.getInstance();
				
				cf.setTime(new Date());
				
				Calendar cl=Calendar.getInstance();
				
				cl.setTime(new Date());
				
				cl.add(Calendar.YEAR, -(Integer.parseInt(ageSplit[0])));
				
				if(ageSplit!=null&&ageSplit.length>1) {
					
					
					cf.add(Calendar.YEAR, -(Integer.parseInt(ageSplit[1])));
					emps=emps.stream().filter(x->
						x.getSmBirthDate()!=null&&x.getSmBirthDate().after(cf.getTime())&&x.getSmBirthDate().before(cl.getTime())).collect(Collectors.toList());
				}else {
					emps=emps.stream().filter(x->
						x.getSmBirthDate()!=null&&x.getSmBirthDate().before(cl.getTime())).collect(Collectors.toList());
				}
				
			}
		}
		List<Employee> esl=emps.stream().filter(x->!exam.hasExaminate(x)).collect(Collectors.toList());
		
		for (Employee em : esl) {
			
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id", em.getId());
			oRow.setValue("name", em.getName());
			oRow.setValue("depart", em.getDepartment().getName());
			oRow.setValue("sex", em.getnSex());
			oRow.setValue("quarts", em.getQuarters().getName());
			oRow.setValue("postionType", em.getQuarters().getoPosition().getName());
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, esl.size());
	}
	@Transactional(readOnly = true)
	public JSONObject getExamReportChart(HttpServletRequest request) {
		
		List<Examination> ems=new ArrayList<>();
		
		queryExamReportInner(ems, request);
		
		JSONObject data=new JSONObject();
		
		//考试人数
		JSONArray dataNumber=new JSONArray();
		//平均分
		JSONArray dataAVG=new JSONArray();
		//合格率
		JSONArray dataPass=new JSONArray();
		
		JSONArray labels=new JSONArray();
		
		JSONObject param=JSONObject.parseObject(request.getParameter("param"));
		
		for (Examination examination : ems) {
			
			labels.add(examination.getName());
			
			if (examination.getExamReportItem() != null) {
				//根据过滤条件进行条件过滤
				if(param!=null) {
					examination.getExamReportItem().update(dao.getSession(), dao , param);
				}
				dataNumber.add(examination.getExamReportItem().getMemberNumber());

				int number = examination.getExamReportItem().getNumber();
				
				if (examination.getExamReportItem().getMemberNumber() > 0) {
					
					int mebn=examination.getExamReportItem().getMemberNumber();
					
					dataAVG.add(mebn!=0?String.format("%.1f", examination.getExamReportItem().getAvgscore()):0);
				}else {
					
					dataAVG.add(0);
				}

				if (number > 0) {
					dataPass.add(String.format("%.1f", examination.getExamReportItem().getPassaigo()));

				} else {
					dataPass.add(0);
				}
			}else {
				dataNumber.add(0);
				dataAVG.add(0);
				dataPass.add(0);
			}
			
		}
		data.put("labels", labels);
		data.put("number",dataNumber);
		data.put("pass",dataPass);
		data.put("avg",dataAVG);
		return data;
	}
	
	
	/**批量导出学员成绩报告（word)
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void batchExportExaminationReport(HttpServletRequest request , HttpServletResponse response) throws Exception{
		
		String id = request.getParameter("id");
		
		List<DataRow> oDataRow = new ArrayList<DataRow>();
		selectExaminationReportMarkedInner(request ,id, oDataRow);
		
		JSONArray filePathList= new JSONArray();
		//获取所有需要导出的考试报表
		for(DataRow row : oDataRow ) {
			String rid =row.getValue(0).toString();

			Map<String, Object> requestMap=new HashMap<>();
			requestMap.put("id",  rid);

			JSONObject ofileObj=new JSONObject();
			exportExaminationReportInner(new ParameterRequestWrapper(request, requestMap),true,ofileObj);	
			if(ofileObj != null) {
				filePathList.add(ofileObj);
			}
		}		 
				
	  BatchDownloadFileUtil.zipBatchFile(response,filePathList,LangHelper.getMessage("x_0245"));
			
      for(int i= 0;  i< filePathList.size(); i++) {
    		File destFile = new File(filePathList.getJSONObject(i).getString("path"));
    		if(destFile.exists()) {
    			destFile.delete();
    		}
      }
	}

	/**
	 * 获取题目设置id
	 * @param type TPT题目类型
	 * @return
	 */
	public String getEsNodeId(String type) {
		String id = "";
		if (StringUtils.isNotBlank(type)) {
			switch (type) {
				case "single_choice": {
					id = "selectquestionexam";
					break;
				}
				case "multiple_choice": {
					id = "mulselectquestionexam";
					break;
				}
				case "true_false": {
					id = "judgequestionexam";
					break;
				}
				case "blank_filling": {
					id = "fillquestionexam";
					break;
				}
				case "subjective": {
					id = "essayquestionexam";
					break;
				}
			}
		}

		return id;
	}

	/**
	 * 获取题型类别
	 * @param type TPT题目类型
	 * @return
	 */
	public String getEsNodeText(String type) {
		String text = "";
		if (StringUtils.isNotBlank(type)) {
			switch (type) {
				case "single_choice": {
					text = "4000_22";
					break;
				}
				case "multiple_choice": {
					text = "4000_23";
					break;
				}
				case "true_false": {
					text = "4000_judgeQuetion";
					break;
				}
				case "blank_filling": {
					text = "4000_35";
					break;
				}
				case "subjective": {
					text = "4000_essayquestion";
					break;
				}
			}
		}

		return text;
	}

	/**
	 * 转化为本地考试 && 同步删除考试
	 * @param jsonObject 考试对象和人员id
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject changeToMyExam(JSONObject jsonObject) {

		try{
			String type = jsonObject.getString("type");

			//转化为OTS考试
			if(StringUtils.isBlank(type) || type.equals("changeToOTSExam")){

				Employee employee = dao.findById(jsonObject.getString("employeeId"), Employee.class);
				JSONObject examObj = jsonObject.getJSONObject("examObj");

				String otsExamId = examObj.getString("otsExamId");
				//关闭原先的考试
				if(StringUtils.isNotBlank(otsExamId)){
					Examination preExamination = dao.findById(otsExamId, Examination.class);
					if(preExamination != null){
						preExamination.setPubState(false);
					}
				}


				Examination examination = new Examination();
				examination.setId(UUID.randomUUID().toString());
				examination.setCode("TPT" + GlobleCodeMsg.getInstance().getMaxExaminationStr(dao, dao.getSession()));
				examination.setName(examObj.getString("examName"));
				examination.setType(dao.findById("3", CommTree.class));
				examination.setPassmark(Double.parseDouble(examObj.getString("passMark")));
				examination.setExaminationTime(Long.parseLong(examObj.getString("timeLimit")) * 60 * 1000);
				examination.setState(TrainState.publish);
				examination.setFixPermission(true);
				examination.setAnswerState(AnswerState_enum.single);
				examination.setFixTime(10);
				examination.setCreateDate(CommonHelper.getNew());
				examination.setCreator(employee);
				dao.save(examination);
				ExaminationPaper paper = new ExaminationPaper();
				paper.setExamination(examination);
				dao.save(paper);
				paper.setCode("TPT" + GlobleCodeMsg.getInstance().getMaxPaperCodeStr(dao, dao.getSession()));
				paper.setName(examObj.getString("examName"));
				// 考试试卷不需要设置类别
				//		paper.setPaperCommType(dao.findById(TrainWebServer.PaperTypeID, CommTree.class));
				paper.setTaskEnum(Task_Enum.FIXED);
				paper.setOpenStrategy(false);
				paper.setScoreStrategy(0);
				paper.setStrategyScore(0d);
				paper.setDifficult(Difficult.UNLIMIT);
				paper.setCreateTime(CommonHelper.getNew());
				paper.setCreater(employee);
				JSONArray questionTypes = JSONArray.parseArray(examObj.getString("questionTypes"));
				JSONArray newQuestionTypes = new JSONArray();
				// 多塞一个单选题
				JSONObject singleQuestionType = new JSONObject();
				JSONObject multipleQuestionType = questionTypes.getJSONObject(0);
				singleQuestionType.put("type", "single_choice");
				singleQuestionType.put("num", multipleQuestionType.getInteger("num"));
				singleQuestionType.put("score", multipleQuestionType.getDouble("score"));
				newQuestionTypes.add(singleQuestionType);
				for (int i = 0; i < questionTypes.size(); i++) {
					newQuestionTypes.add(questionTypes.getJSONObject(i));
				}
				questionTypes = newQuestionTypes;
				List<ExaminationPaperSettingNode> esNodes = new ArrayList<>();
				for (int i = 0; i < questionTypes.size(); i++) {
					JSONObject questionType = questionTypes.getJSONObject(i);
					ExaminationPaperSettingNode esNode = new ExaminationPaperSettingNode();
					esNode.setExaminationPaper(paper);
					esNode.setOverrideful(false);
					esNode.setNumber(questionType.getInteger("num") != null ? questionType.getInteger("num") : 0);
					esNode.setQuestionType(getEsNodeId(questionType.getString("type")));
					esNode.setQuestionText(getEsNodeText(questionType.getString("type")));
					esNode.setScore(questionType.getDouble("score") != null ? questionType.getDouble("score") : 0);
					esNode.setTag(new HashMap<>());
					dao.save(esNode);
					esNodes.add(esNode);
				}
				paper.setExaminationPaperSettingNodes(esNodes);
				paper.setApplyworkFlowID("");
				paper.setWorkSituation("");
				paper.setProfile("");
				paper.setAutoGroup(false);
				paper.setHandleHiddenName(false);
				examination.setPaper(paper);
				if (examObj.containsKey("algResult") && examObj.get("algResult") != null) {
					Map<String, Object> map = new HashMap<>();
					map.put("parentType", "forexam");
					map.put("parentId", examination.getId());
					map.put("fromTPT", true);
					HttpServletRequestWrapper request = new ParameterRequestWrapper(new CustomRequest(), map);
					questionServer.generateFromTPT(dao, dao.getSession(),examObj, request);
				}
				ExaminationMember member = new ExaminationMember();
				member.setId(UUID.randomUUID().toString());
				member.setExamination(examination);
				member.setMemberType(TrainMemberType_Enum.employee);
				member.setExminationState(ExaminationState_enum.NotStarted);
				member.setAddTime(CommonHelper.getNew());

				JSONObject role=jsonObject.getJSONObject("role");
				RoleGroup group=dao.findById(role.getString("id"), RoleGroup.class);
				member.setRoleGroup(group);
				dao.save(member);
				examination.getCourseMemberAllList().add(member);

				return OperResult.CreateResult(OperResult.Success, examination.getId());

			}else if(type.equals("syncDeleteOTSExam")){
				
				//TPT考试删除考试，OTS考试停止考试
				String otsExamId = jsonObject.getString("otsExamId");
				if(StringUtils.isNotBlank(otsExamId)){
					Examination preExamination = dao.findById(otsExamId, Examination.class);
					if(preExamination != null){
						preExamination.setPubState(false);
					}
				}				

				return OperResult.CreateResult(OperResult.Success);

			}else{
				return OperResult.CreateResult(OperResult.Failed);
			}
		}catch(Exception e){
			return OperResult.CreateResult(OperResult.Failed,e.getMessage());
		}
 
	}

	private static String convertToJson(String str) {
		// 转换为合法的 JSON 字符串
		return str
				.replace("=", "\":\"") // 将 "=" 替换为 ":"
//				.replace("[{", "[{\"")
//				.replace("}]", "\"}]")
				.replace("{", "{\"")
				.replace("}", "\"}")
				.replace(",", "\",\"")
//				.replace(", question", "\", \"question")
//				.replace(", answer_optional", "\", \"answer_optional")
//				.replace(", answer", "\", \"answer")
//				.replace(", explain", "\", \"explain")
				.replace("answer_optional", "answerOptional")
				.replace("[", "[\"")
				.replace("]", "\"]")
				.replace("\" ", "\"")
				.replace("\"{", "{")
				.replace("}\"", "}")
				.replace("\"[", "[")
				.replace("]\"", "]");
	}

	/**
	 * AI创建题目
	 * @param request
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject createAIQuestion(HttpServletRequest request, MultipartFile[] fromFile) {
		int selectQuestionNum = StringUtils.isNotBlank(request.getParameter("selectQuestionNum")) ? Integer.parseInt(request.getParameter("selectQuestionNum")) : 0;
		int judgeQuestionNum = StringUtils.isNotBlank(request.getParameter("judgeQuestionNum")) ? Integer.parseInt(request.getParameter("judgeQuestionNum")) : 0;
		int fillQuestionNum = StringUtils.isNotBlank(request.getParameter("fillQuestionNum")) ? Integer.parseInt(request.getParameter("fillQuestionNum")) : 0;
		int essayQuestionNum = StringUtils.isNotBlank(request.getParameter("essayQuestionNum")) ? Integer.parseInt(request.getParameter("essayQuestionNum")) : 0;
		int totalNum = selectQuestionNum + judgeQuestionNum + fillQuestionNum + essayQuestionNum;
		if (totalNum < 1 || totalNum > 100) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0867"));
		}
		// 试卷名称可以重复
		// 文件限制5个小于100MB
		List<String> fileNameList = new ArrayList<>();
		List<File> fileList = new ArrayList<>();
		try {
			File dir = new File(GlobalInfo.getUploadPath() + "/" + FileDirectory_Enum.uploadTrainHeadPathTEMP);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			for (MultipartFile multipartFile : fromFile) {
				fileNameList.add(multipartFile.getOriginalFilename());
				// 不指定默认会上传到tomcat/bin目录下
				File file = new File(GlobalInfo.getUploadPath() + "/" + FileDirectory_Enum.uploadTrainHeadPathTEMP + "/" + multipartFile.getOriginalFilename());
				multipartFile.transferTo(file);
				fileList.add(file);
				// 无效不知道为啥
//				file.deleteOnExit();
			}
		} catch (Exception e) {
			logger.error(e.getMessage());
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_914") + LangHelper.getMessage("z_0945"));
		}
		String lang = request.getHeader("Accept-Language");
		// 上传文件
		// 设置请求头
		HttpHeaders uploadFileHeaders = new HttpHeaders();
		uploadFileHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
		uploadFileHeaders.add("accept-language", lang);
		logger.warn("当前语言：{},httpRequest.headers:{}", lang, uploadFileHeaders);
		// 创建Multipart请求体
		MultiValueMap<String, Object> uploadFileParam = new LinkedMultiValueMap<>();
		for (File file : fileList) {
			uploadFileParam.add("files", new FileSystemResource(file));
		}
		uploadFileParam.add("user_id", "admin");
		HttpEntity<MultiValueMap<String, Object>> uploadFileRequestEntity = new HttpEntity<>(uploadFileParam, uploadFileHeaders);
		try {
			// 发起POST请求
			ResponseEntity<String> uploadFileResponseEntity = restTemplate.exchange(GlobalInfo.getUploadFileUrl(), HttpMethod.POST, uploadFileRequestEntity, String.class);
			logger.info("uploadFileResponseEntity-->" + uploadFileResponseEntity.getBody());
			// 解析返回结果
			if (uploadFileResponseEntity.getStatusCodeValue() != 200) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0832") + ": " + uploadFileResponseEntity.getBody());
			}
		} catch (Exception e) {
			logger.error(LangHelper.getMessage("x_0832") + ": " + e.getMessage());
		}

		// 请求算法数据
		HttpHeaders examPaperHeaders = new HttpHeaders();
		// 上传后文件名的中文变成了问号，导致找不到文件，使用URLEncoder指定UTF-8编码
		examPaperHeaders.setContentType(MediaType.APPLICATION_JSON_UTF8);
		examPaperHeaders.add("accept-language", lang);
		Map<String, Object> examPaperParam = new HashMap<>();
		examPaperParam.put("user_id", "admin");
		examPaperParam.put("multiple_choice_num", selectQuestionNum);
		examPaperParam.put("true_false_num", judgeQuestionNum);
		examPaperParam.put("blank_filling_num", fillQuestionNum);
		examPaperParam.put("subjective_num", essayQuestionNum);
		examPaperParam.put("file_list", fileNameList.toArray(new String[0]));
		HttpEntity<String> examPaperRequestEntity = new HttpEntity<>(JSON.toJSONString(examPaperParam), examPaperHeaders);
		JSONArray taskIdArray = new JSONArray();
		try {
			ResponseEntity<JSONObject> examPaperResponseEntity = restTemplate.exchange(GlobalInfo.getExamPaperUrl(), HttpMethod.POST, examPaperRequestEntity, JSONObject.class);
			logger.info("examPaperResponseEntity-->" + examPaperResponseEntity);
			if (examPaperResponseEntity.getStatusCodeValue() != 200 || examPaperResponseEntity.getBody() == null || StringUtils.isBlank(examPaperResponseEntity.getBody().getString("task_id"))) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0833") + ": " + examPaperResponseEntity.getBody().getString("msg"));
			}
			taskIdArray.add(examPaperResponseEntity.getBody().getString("task_id"));
		} catch (Exception e) {
			logger.error(LangHelper.getMessage("x_0833") + ": " + e.getMessage());
		}
		// 为了复用generateFromTPT方法构造数据结构
		JSONObject examObj = new JSONObject();
		// 算法生成状态
		HttpHeaders taskStatusHeaders = new HttpHeaders();
		taskStatusHeaders.setContentType(MediaType.APPLICATION_JSON);
		taskStatusHeaders.add("accept-language", lang);
		JSONObject taskStatusParam = new JSONObject();
		taskStatusParam.put("task_ids", taskIdArray);
		HttpEntity<JSONObject> taskStatusRequestEntity = new HttpEntity<>(taskStatusParam, taskStatusHeaders);
		try {
			ResponseEntity<JSONObject> taskStatusResponseEntity = restTemplate.exchange(GlobalInfo.getTaskStatusUrl(), HttpMethod.POST, taskStatusRequestEntity, JSONObject.class);
			logger.info(String.valueOf(taskStatusResponseEntity.getBody()));
			// 状态可能还在生成中，需要持续请求
			int count = 0;
			while (taskStatusResponseEntity.getBody() != null && taskStatusResponseEntity.getBody().getString("codes").contains("2001") && count < MAX_ATTEMPTS) {
				try {
					TimeUnit.SECONDS.sleep(WAIT_TIME);
				} catch (InterruptedException e) {
//					Thread.currentThread().interrupt();    // 恢复中断状态
					logger.error(e.getMessage());
					break;
				}
				taskStatusResponseEntity = restTemplate.exchange(GlobalInfo.getTaskStatusUrl(), HttpMethod.POST, taskStatusRequestEntity, JSONObject.class);
				count++;
			}
			if (count >= MAX_ATTEMPTS ||
					taskStatusResponseEntity.getStatusCodeValue() != 200 ||
					taskStatusResponseEntity.getBody().getString("codes").contains("2002") ||
					taskStatusResponseEntity.getBody().getJSONArray("data").isEmpty()) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0834") + ": " + taskStatusResponseEntity.getBody().getString("msg"));
			}
			JSONArray data = taskStatusResponseEntity.getBody().getJSONArray("data").getJSONArray(0);
			logger.info(data.toString());
			if (data.isEmpty()) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1806"));
			}
			JSONObject algResult = new JSONObject();
			algResult.put("data", data);
			examObj.put("algResult", algResult);
		} catch (Exception e) {
			logger.error(LangHelper.getMessage("x_0834") + ": " + e.getMessage());
		}

		JSONArray questionTypes = new JSONArray();
		JSONObject singleQuestionType = new JSONObject();
		singleQuestionType.put("type", "single_choice");
		singleQuestionType.put("num", selectQuestionNum);
		singleQuestionType.put("score", StringUtils.isNotBlank(request.getParameter("selectQuestionScore")) ? request.getParameter("selectQuestionScore") : 0);
		questionTypes.add(singleQuestionType);
		// 大模型不支持多选题，选择题默认均为单选题
		JSONObject multipleQuestionType = new JSONObject();
		multipleQuestionType.put("type", "multiple_choice");
		multipleQuestionType.put("num", 0);
		multipleQuestionType.put("score", 0);
		questionTypes.add(multipleQuestionType);
		JSONObject judgeQuestionType = new JSONObject();
		judgeQuestionType.put("type", "true_false");
		judgeQuestionType.put("num", judgeQuestionNum);
		judgeQuestionType.put("score", StringUtils.isNotBlank(request.getParameter("judgeQuestionScore")) ? request.getParameter("judgeQuestionScore") : 0);
		questionTypes.add(judgeQuestionType);
		JSONObject fillQuestionType = new JSONObject();
		fillQuestionType.put("type", "blank_filling");
		fillQuestionType.put("num", fillQuestionNum);
		fillQuestionType.put("score", StringUtils.isNotBlank(request.getParameter("fillQuestionScore")) ? request.getParameter("fillQuestionScore") : 0);
		questionTypes.add(fillQuestionType);
		JSONObject essayQuestionType = new JSONObject();
		essayQuestionType.put("type", "subjective");
		essayQuestionType.put("num", essayQuestionNum);
		essayQuestionType.put("score", StringUtils.isNotBlank(request.getParameter("essayQuestionScore")) ? request.getParameter("essayQuestionScore") : 0);
		questionTypes.add(essayQuestionType);
		examObj.put("questionTypes", questionTypes.toJSONString());
		questionServer.generateFromTPT(dao,dao.getSession(), examObj, request);
		// 删除临时文件
		for (File file : fileList) {
			if (file.exists()) {
				file.delete();
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	/**
	 * 异步创建本人试卷
	 * @param request
	 * @param fromFile
	 * @return
	 */
	public JSONObject fecthCreateAIQuestion(HttpServletRequest request,HttpServletResponse repsonse) {
		
		//1.向AI接口请求创建考试
		int selectQuestionNum = 0;
		try{
			if(StringUtils.isNotBlank(request.getParameter("selectQuestionNum"))){
				selectQuestionNum = Integer.parseInt(request.getParameter("selectQuestionNum")) ;
			} 
		}catch(Exception ex){
			ex.printStackTrace();
		}
		int judgeQuestionNum = 0;
		try{
			if(StringUtils.isNotBlank(request.getParameter("judgeQuestionNum"))){
				judgeQuestionNum = Integer.parseInt(request.getParameter("judgeQuestionNum")) ;
			} 
		}catch(Exception ex){
			ex.printStackTrace();
		}
		int fillQuestionNum = 0;
		try{
			if(StringUtils.isNotBlank(request.getParameter("fillQuestionNum"))){
				fillQuestionNum = Integer.parseInt(request.getParameter("fillQuestionNum")) ;
			} 
		}catch(Exception ex){
			ex.printStackTrace();
		}
		int essayQuestionNum = 0;
		try{
			if(StringUtils.isNotBlank(request.getParameter("essayQuestionNum"))){
				essayQuestionNum = Integer.parseInt(request.getParameter("essayQuestionNum")) ;
			} 
		}catch(Exception ex){
			ex.printStackTrace();
		}
		int totalNum = selectQuestionNum + judgeQuestionNum + fillQuestionNum + essayQuestionNum;
		//判断题目数目是否正确1~100
		if (totalNum < 1 || totalNum > 100) {
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0867"));
		}
		
		//获取文件名数组
		String fromFileUrls = request.getParameter("fromFileUrls");
		if(StringUtils.isEmpty(fromFileUrls)){
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1500"));
		}
		String [] filesArray = fromFileUrls.split(";");
 		JSONArray fileNameList = new JSONArray();
		for (int i = 0 ; i< filesArray.length ; i++) {
			String url = filesArray[i];
            if(StringUtils.isBlank(url)){
               continue;
            }
            String fileName = Paths.get(url).getFileName().toString();			
			fileNameList.add(fileName);
		}

        String taskid = UUID.randomUUID().toString();
        Map<String, Object> data = new HashMap<String, Object>();
        Map<String, String[]> examData = new  HashMap<String, String[]>();
        data.put("taskid", taskid);
        String lang = request.getHeader("Accept-Language");
		// 请求算法数据
 		// 上传后文件名的中文变成了问号，导致找不到文件，使用URLEncoder指定UTF-8编码
        examData.put("accept-language", new String []{lang});
		String userID = request.getParameter("user_id") ;
        examData.put("user_id", new String []{userID});
        examData.put("multiple_choice_num", new String []{""+ selectQuestionNum});
        examData.put("true_false_num", new String []{""+judgeQuestionNum});
        examData.put("blank_filling_num", new String []{""+fillQuestionNum});
		examData.put("subjective_num", new String []{""+essayQuestionNum});
		examData.put("file_list",  new String []{fileNameList.toJSONString()});
		examData.put("token", new String []{request.getParameter("token")});
		
		//AI算法接口需要这两个参数field_id、user_host
		String fieldID = request.getParameter("field_id") ;
		String userHost = request.getParameter("user_host") ;
		String kbId = request.getParameter("kb_id") ;
		examData.put("field_id", new String []{fieldID});
		examData.put("user_host", new String []{userHost});
		examData.put("kb_id", new String []{kbId});
		if(request.getParameter("tenant_id")!=null){
			examData.put("tenant_id", new String []{request.getParameter("tenant_id")});
		}
		data.put("data", examData);
        
        this.mQSender.send(ExaminationMessageReceiver.subAICreateExam, "sim", data);
        
        JSONObject responseJSON =new JSONObject(); 
		responseJSON.put("state", "generating");
        this.redisStringUtil.set(taskid,OperResult.onlyCreateResult(OperResult.Failed,responseJSON).toJSONString(), RedisUtilBase.ONEWEEK);
     
		//2.返回创建任务的标识（通过这个标识可以判断题目是否成功）
        JSONObject resultObj = new JSONObject();
		resultObj.put("taskid", taskid);
		resultObj.put("field_id", fieldID);
		resultObj.put("user_host", userHost);
		resultObj.put("kb_id", kbId);

		
		logger.info("--fecthCreateAIQuestion -request body  field_id is"+ fieldID+",user_host is:"+userHost);
		
        return OperResult.onlyCreateResult(OperResult.Success, resultObj);		
 
	}
	
	
	/**导出学员成绩报告（word)
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportExamPager(HttpServletRequest request) throws Exception{
				
		ResponseEntity<byte[]> response = exportExamPagerInner(request, false, null);
		return response;
	}
	
	public ResponseEntity<byte[]> exportExamPagerInner(HttpServletRequest request , boolean needFilePath ,JSONObject filePathObj) throws Exception{
				
		Map<String, Object> map = new HashMap<>();
		map.put("type", "forexam");
		String examID=  request.getParameter("id");
		Examination exam = examinationDao.findById(examID);
		String pagerId = "";
		ExaminationPaper pager = exam.getPaper();
		if(pager != null){
			pagerId = pager.getId();
		}else{
			//试卷不存在
			return null;
		}
		map.put("parentId",examID);
		map.put("id", pagerId);		 
		HttpServletRequest requestInner = new ParameterRequestWrapper(new CustomRequest(), map);
		JSONObject obj=this.getExaminationPaperInner(requestInner, pagerId);
		
		//获取填空题对象，标题格式化未纯文本,格式化答案
		JSONArray ary=obj.getJSONArray("data");
		//重新构建data的顺序，data可能不是按照题目类别排列
		JSONArray singleOrderAry = new JSONArray();
		JSONArray multiOrderAry = new JSONArray();
		JSONArray judgeOrderAry = new JSONArray();
		JSONArray fillOrderAry = new JSONArray();
		JSONArray subOrderAry = new JSONArray();
		
		int totalNum =  ary != null ? ary.size() : 0;
		double totalScore = 0d;
		
		int single_question_num  = 0;//单选题数目
		double single_question_total_score  = 0d;//单选题总分
		
		int muti_question_num  = 0;//多选题数目
		double muti_question_total_score  = 0d;//多选题总分
		
		int  judge_question_num  = 0;//判断题数目
		double judge_question_total_score  = 0d;//判断题总分
		
		int blank_question_num  = 0;//填空题数目
		double blank_question_total_score  = 0d;//填空题总分
		
		int sub_question_num  = 0;//问答题数目
		double sub_question_total_score  = 0d;//问答题题总分
		
		
		for (int i = 0; i < ary.size(); i++) {
			JSONObject json=ary.getJSONObject(i);
			double currentScore = 0d;
			try{
				currentScore = Double.parseDouble( json.getString("score"));
			}catch(Exception ex){
				ex.printStackTrace();
			}

			if(json.get("questiontype")!=null){		

				if(json.getString("questiontype").equals(Question_Enum.FillQuestion.toString())) {

					String title = CommonHelper.changeFillQuestionContent2Text(json.getString("title"),"__________________ ");
					json.put("title",	CommonHelper.Html2Text(title));

					String anwstr =  json.getString("anwstr");
					if(StringUtils.isNotEmpty(anwstr)){
						String[]  anwstrArr= anwstr.split(";");
						if(anwstrArr.length  == 1){
							anwstr = anwstrArr[0];
						}						
					}
					json.put("standanswer", anwstr);
					blank_question_total_score += currentScore;
					blank_question_num++;
					
					JSONObject newObj = new JSONObject();
					newObj.putAll(json);
					fillOrderAry.add(newObj);

				}else if(json.getString("questiontype").equals(Question_Enum.SingleQuestion.toString())) {
					json.put("title",	CommonHelper.Html2Text(json.getString("title")));
					single_question_total_score += currentScore;
					single_question_num++;
					
					JSONObject newObj = new JSONObject();
					newObj.putAll(json);
					singleOrderAry.add(newObj);

				}else if(json.getString("questiontype").equals(Question_Enum.MutipleQuestion.toString())) {
					json.put("title",	CommonHelper.Html2Text(json.getString("title")));

					JSONArray anwerArr = JSONArray.parseArray(json.getString("standardAnswer"));
					String  answerStr = "";
					for(int j = 0; j< anwerArr.size();j++){
						if(StringUtils.isEmpty(answerStr)){
							answerStr = anwerArr.getString(j);
						}else{
							answerStr +=","+ anwerArr.getString(j);
						}
					}
					json.put("standardAnswer", answerStr);
					muti_question_total_score += currentScore;
					muti_question_num++;
					
					JSONObject newObj = new JSONObject();
					newObj.putAll(json);
					multiOrderAry.add(newObj);

				}else if(json.getString("questiontype").equals(Question_Enum.TrueOrFalseQuestion.toString())) {
					json.put("title",	CommonHelper.Html2Text(json.getString("title")));
					String standardAnswer = json.getString("standardAnswer");					
					if(StringUtils.isNotBlank(standardAnswer)){
						json.put("standardAnswer",  standardAnswer.equals("1")  ? LangHelper.getMessage("4000_true") : LangHelper.getMessage("4000_false"));
					}
					judge_question_total_score += currentScore;
					judge_question_num++;
					
					JSONObject newObj = new JSONObject();
					newObj.putAll(json);
					judgeOrderAry.add(newObj);

				}else if(json.getString("questiontype").equals(Question_Enum.QuestAndAnswer.toString())) {
					json.put("title",	CommonHelper.Html2Text(json.getString("title")));
					sub_question_total_score += currentScore;
					sub_question_num++;
					
					JSONObject newObj = new JSONObject();
					newObj.putAll(json);
					subOrderAry.add(newObj);
				}
			}
			totalScore += currentScore;
		}
		
		obj.put("selectquestions", singleOrderAry);
		obj.put("mulselectquestions", multiOrderAry);
		obj.put("judgequestions", judgeOrderAry);
		obj.put("fillquestions", fillOrderAry);
		obj.put("essayquestions", subOrderAry);
		
		obj.put("number", totalNum);
		obj.put("allScore",  String.format("%.1f", totalScore));
		obj.put("overLineScore",  String.format("%.1f", (totalScore* exam.getPassmark())/100 ));
		if(single_question_num > 0){
			obj.put("single_question_num", single_question_num);
//			obj.put("single_question_per_score", single_question_per_score);
			obj.put("single_question_total_score",   String.format("%.1f",single_question_total_score));
		}
		
		if(muti_question_num > 0){
		obj.put("muti_question_num", muti_question_num);
//		obj.put("muti_question_per_score", muti_question_per_score);
		obj.put("muti_question_total_score",  String.format("%.1f", muti_question_total_score));
		}
		
		if(judge_question_num > 0){
		obj.put("judge_question_num", judge_question_num);
//		obj.put("judge_question_per_score", judge_question_per_score);
		obj.put("judge_question_total_score",  String.format("%.1f", judge_question_total_score));
		}
		
		if(blank_question_num > 0){
		obj.put("blank_question_num", blank_question_num);
//		obj.put("blank_question_per_score", blank_question_per_score);
		obj.put("blank_question_total_score",   String.format("%.1f",blank_question_total_score));
		}
		
		if(sub_question_num > 0){
		obj.put("sub_question_num", sub_question_num);
//		obj.put("sub_question_per_score", sub_question_per_score);
		obj.put("sub_question_total_score",  String.format("%.1f", sub_question_total_score));
		}
 		
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("examination_paper_export"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 
		
			logger.info("-exportExamPagerInner templateFileDes is "+templateFileDes);

			String xmlName="examination_paper_export"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			
			String docxName="examination_paper_export"+CommonHelper.getModuleFileLanguageType(request)+".docx";
			
			String customName=LangHelper.getMessage("3000_79")+"_"+exam.getName()+"("+exam.getCode() + ").doc";
			
 			response = CommonHelper.exportFile(obj ,templateFileDes ,xmlName, docxName,new String(customName.getBytes("UTF-8"), "UTF-8"),false,null, distribute,true,needFilePath,filePathObj); 
 			if(filePathObj != null) {
 	 			filePathObj.put("name", customName);
 			}
			
		} catch (Exception e) {

			e.printStackTrace();
			logger.error("-exportExamPagerInner exception "+e.toString());
		}
		return response;
	}
	
}
