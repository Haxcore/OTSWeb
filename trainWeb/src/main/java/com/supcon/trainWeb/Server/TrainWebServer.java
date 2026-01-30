package com.supcon.trainWeb.Server;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableState;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.CommonCode;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.CommTreeRoot_Enum;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisMapUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.CommTreeDao;
import com.supcon.trainWeb.Dao.CourseMemberDao;
import com.supcon.trainWeb.Dao.ExaminationDao;
import com.supcon.trainWeb.Dao.QuestionnaireDao;
import com.supcon.trainWeb.Dao.QuestionnaireMemberDao;
import com.supcon.trainWeb.Entity.ApplyAddCompetitionTable;
import com.supcon.trainWeb.Entity.ApplyAddCourseTable;
import com.supcon.trainWeb.Entity.ApplyAddSGroupTable;
import com.supcon.trainWeb.Entity.ApplyAddTalentTrainTable;
import com.supcon.trainWeb.Entity.ApplyAddTrainClass;
import com.supcon.trainWeb.Entity.ApplyChangeImpPlanTable;
import com.supcon.trainWeb.Entity.ApplyChangePlanTable;
import com.supcon.trainWeb.Entity.ApplyCheckExaminationTable;
import com.supcon.trainWeb.Entity.ApplyImplementPlanTable;
import com.supcon.trainWeb.Entity.ApplyLECTable;
import com.supcon.trainWeb.Entity.ApplyLecturerLevelPromoteTable;
import com.supcon.trainWeb.Entity.ApplyTalentTrainCertTable;
import com.supcon.trainWeb.Entity.ApplyTrainPlanActiveTable;
import com.supcon.trainWeb.Entity.ApplyTrainPlanTable;
import com.supcon.trainWeb.Entity.ApplyTrainRequestTable;
import com.supcon.trainWeb.Entity.ApplyVideoTable;
import com.supcon.trainWeb.Entity.AuthorityMember;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.CompProcessNode;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CreditGoods;
import com.supcon.trainWeb.Entity.CreditGoodsNode;
import com.supcon.trainWeb.Entity.CreditPoint;
import com.supcon.trainWeb.Entity.ESQuestionnaire;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.FillQuestion;
import com.supcon.trainWeb.Entity.InductionEntity.InductSystemNode;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.InductionEntity.InductionEmpChangeItem;
import com.supcon.trainWeb.Entity.InductionEntity.InductionObserverTask;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTimeIntevalTask;
import com.supcon.trainWeb.Entity.InductionEntity.InductionSystemTraining;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.PersonalSuggestionNode;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.ResourceItem;
import com.supcon.trainWeb.Entity.ResourceNode;
import com.supcon.trainWeb.Entity.ShowRefItem;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupNode;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanNode;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainSystemExecuteBase;
import com.supcon.trainWeb.Entity.TrainSystemExecuteEnd;
import com.supcon.trainWeb.Entity.TrainSystemExecuteLine;
import com.supcon.trainWeb.Entity.TrainSystemExecuteNode;
import com.supcon.trainWeb.Entity.TrainSystemExecuteStart;
import com.supcon.trainWeb.Entity.TrainSystemItem;
import com.supcon.trainWeb.Entity.TrainSystemNode;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityFromCode;
import com.supcon.trainWeb.Entity.enumClass.TrainMgrDic_enum;
import com.supcon.trainWeb.JobTask.Impl.DeleteEasyExamJobTask;
import com.supcon.trainWeb.JobTask.Impl.EmailJobTask;
import com.supcon.trainWeb.JobTask.Impl.ExpireEmailJobTask;
import com.supcon.trainWeb.JobTask.Impl.LoginQRcodeJobTask;
import com.supcon.trainWeb.JobTask.Impl.RemoveRoomJobTask;
import com.supcon.trainWeb.JobTask.Impl.SynQuestionsFromYYTask;
import com.supcon.trainWeb.JobTask.Impl.TrainImplementPlanTask;
import com.supcon.trainWeb.JobTask.Impl.TrainPlanWarnJobTask;
import com.supcon.trainWeb.JobTaskReceiver.ExternalSystemCallbackReceiver;
import com.supcon.trainWeb.JobTaskReceiver.ReportJobTaskReceiver;
import com.supcon.trainWeb.JobTaskReceiver.SystemUpdateMessageReceiver;
import com.supcon.trainWeb.Websocket.JJSHWebSocketClient;
import com.supcon.trainWeb.Websocket.WsSessionManager;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.Query;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Synchronization;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URI;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class TrainWebServer implements IWebServer {
	
	private final Logger logger = LogManager.getLogger(ExternalSystemCallbackReceiver.class);

	private static String commonTree_ClassID = "1";// 班级
	private static String commonTree_CourseID = "2";// 课程
	private static String commonTree_ExamID = "3";// 考试
	private static String commonTree_QuestionID = "4";// 问卷
	private static String commonTree_ExamQuestionID = "5";// 题目
	private static String commonTree_CourseFileID = "6";// 课件


	private static String commonTree_KG_Resorce_ID = "7";// 资源
	private static String commonTree_KG_CourseID = "8";// 课件
	private static String commonTree_KG_VideoID = "9";// 视频
	private static String commonTree_KG_IMGID = "10";// 图片
	
	 

	public static String ExamQuestionTypeGID = "800";// 计分题目类别
	 

	public static String QuestionnaireTypeID = "801";// 调查题目类别
	
	public static String PaperTypeID = "802";// 试卷类别
	private static String Train_SystemType_IMGID = "803";// 培训体系
	public static String InductionTrainID = "804";// 等级培训
	private static String StudyGroupID = "sgCommonTree";    // 学习项目
	public static String LevelBankID = "levelBankTree";    // 等级认定题库
	public static String TechTalentPlanID = "techTalentPlanCommonTree";    // 人才培训计划
	public static String PersonalSuggestionId = "personalSuggestionTree";    // 个人需求申请
	public static String CreditGoodsId = "creditGoodsTree";    // 积分商品
	public static String CompetitionId = "competitionTree";    // 竞赛
	
	public static String TrainPlanTypeID = "trainPlanClassificationRoot";// 培训计划分类
	 

	private IMediator mediator;

	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}
	@Autowired
	private QuestionnaireDao questionnaireDao;
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	private CommTreeDao commTreeDao;
	@Autowired
	private CourseMemberDao courseMemberDao;
	@Autowired
	private ExaminationDao examinationDao;
	@Autowired
	private QuestionnaireMemberDao questionnaireMemberDao;
	@Autowired
	private CourseServer courseServer;
	@Autowired
	private ExaminationServer examinationServer;
	@Autowired
	private TrainClassServer trainClassServer;
	@Autowired
	private ReportServer reportServer;
	@Autowired
	private QuestionnaireServer questionnaireServer;
	@Autowired
	private BaseDaoNoGenericsImp baseDaoNoGenerics;
	@Autowired
	private TrainResourceServer trainResourceServer;
	@Autowired
	private QuestionServer questionServer;
	@Autowired
	private StudyGroupServer studyGroupServer;
	@Autowired
	private TalentTrainServer talentTrainServer;
	@Autowired
	private CreditMallServer creditMallServer;
	@Autowired
	private CreditPointServer creditPointServer;
	@Autowired
	private CompetitionServer competitionServer;
	@Autowired
	private RestHighLevelClient restHighLevelClient;
	
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {

		// 培训学习根节点
		JSONObject _trainLeaning = new JSONObject();
		_trainLeaning.put("id", "trainWeb");
		_trainLeaning.put("name", (  "4000_40"));
		_trainLeaning.put("icon", "fa fa-users");

		// 创建子节点
		// 学习中心
		JSONObject _leaningCenter = new JSONObject();
		_leaningCenter.put("id", "leaningCenter");
		_leaningCenter.put("name", ""+ ("3000_75")+"");
		_leaningCenter.put("icon", "fa fa-users");
		JSONObject _myWait = new JSONObject();
		_myWait.put("id", "myWait");
		_myWait.put("name", ""+ ("3000_76")+"");
		_myWait.put("icon", "fa fa-users");
		_myWait.put("url",  "trainWeb/class/myExamination.jsp");
		JSONObject _myLeaning = new JSONObject();
		_myLeaning.put("id", "myLeaning");
		_myLeaning.put("name", ""+ ("3000_77")+"");
		_myLeaning.put("icon", "fa fa-users");



		JSONArray myLeaningChild = new JSONArray();

		_myLeaning.put("children", myLeaningChild);
		{
			if (mediator.hasAuthority("2001_OTSmgr_22")) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_myLeaning_class");
				_myLeaning_class.put("name", ""+ ("3000_78")+"");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/TrainClass/myclass.jsp");
				myLeaningChild.add(_myLeaning_class);
			}
		}
		{
			if (mediator.hasAuthority("2001_OTSmgr_23")) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_myLeaning_course");
				_myLeaning_class.put("name", ""+ ("4000_30")+"");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/course/mycourse.jsp");
				myLeaningChild.add(_myLeaning_class);
			}
		}
		{
			if (mediator.hasAuthority("2001_OTSmgr_24")) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_myLeaning_wj");
				_myLeaning_class.put("name", ""+ ("4000_00")+"");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/class/myquestionnaire.jsp");
				myLeaningChild.add(_myLeaning_class);
			}
		}
		{
			if (mediator.hasAuthority("2001_OTSmgr_25")) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_myLeaning_ks");
				_myLeaning_class.put("name", ""+ ("c_0007")+"");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/class/myExamination.jsp");
				myLeaningChild.add(_myLeaning_class);
			}
		}		
		//历史学习查看
		{
			if (mediator.hasAuthority("2001_OTSmgr_HistoricalInfor")) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_myLeaning_history");
				_myLeaning_class.put("name", ""+ ("3000_207")+"");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/report/trainHistory.jsp?self=true");
				myLeaningChild.add(_myLeaning_class);
			}
		}
		//错题反馈
		{
			if (mediator.hasAuthority(TrainAuthorityCode._Train_mistakeFeedback_nomal_MGR.toString())) {
				JSONObject _myLeaning_class = new JSONObject();
				_myLeaning_class.put("id", "_mistakeFeedback");
				_myLeaning_class.put("name", "mistakeFeedback");
				_myLeaning_class.put("icon", "fa fa-users");
				_myLeaning_class.put("url", "trainWeb/report/mistakeFeedback.jsp?self=true");
				myLeaningChild.add(_myLeaning_class);
			}
		}

		JSONObject _courseCenter = new JSONObject();
		_courseCenter.put("id", "courseCenter");
		_courseCenter.put("name", ""+ ("3000_80")+"");
		_courseCenter.put("icon", "fa fa-users");
		_courseCenter.put("url", "trainWeb/courseCenterPage.jsp");
		JSONObject _classCenter = new JSONObject();
		_classCenter.put("id", "classCenter");
		_classCenter.put("name", ""+ ("3000_81")+"");
		_classCenter.put("icon", "fa fa-users");
		_classCenter.put("url", "trainWeb/TrainClass/TrainClassCenterPage.jsp");
		JSONObject _examCenter = new JSONObject();
		_examCenter.put("id", "examCenter");
		_examCenter.put("name", "z_0512");
		_examCenter.put("icon", "fa fa-users");
		_examCenter.put("url", "trainWeb/examCenterPage.jsp");

		JSONObject _myAccess = new JSONObject();
		_myAccess.put("id", "myAccess");
		_myAccess.put("name", ""+ ("3000_82")+"");
		_myAccess.put("url", "trainWeb/myApplyCenterPage.jsp");
		_myAccess.put("icon", "fa fa-users");
		
		// 技能人才培训中心
		JSONObject _skillTalentTrainingCenter = new JSONObject();
		_skillTalentTrainingCenter.put("id", "skillTalentTrainingCenter");
		_skillTalentTrainingCenter.put("name", "z_0610");
		_skillTalentTrainingCenter.put("url", "trainWeb/skillTalent/skillTrainingCenter.jsp");

		// 竞赛中心
		JSONObject _competitionCenter = new JSONObject();
		_competitionCenter.put("id", "competitionCenter");
		_competitionCenter.put("name", "x_0148");
		_competitionCenter.put("icon", "fa fa-users");
		_competitionCenter.put("url", "trainPractice/index.html#/student/trainCenter?type=competition");
		
		// 我的技能人才培训
		JSONObject _skillTalentTraining = new JSONObject();
		_skillTalentTraining.put("id", "skillTalentTraining");
		_skillTalentTraining.put("name", "z_0611");
		_skillTalentTraining.put("url", "trainWeb/skillTalent/mySkillTraining.jsp");

		JSONObject _myCompetition = new JSONObject();
		_myCompetition.put("id", "myCompetition");
		_myCompetition.put("name", "x_0149");
		_myCompetition.put("icon", "fa fa-users");
		_myCompetition.put("url", "trainPractice/index.html#/student/competition");

		// 技能人才培训管理
//		JSONObject _skillTalentTrainingMGR = new JSONObject();
//		_skillTalentTrainingMGR.put("id", "skillTalentTrainingMGR");
//		_skillTalentTrainingMGR.put("name", "x_0071");
//		_skillTalentTrainingMGR.put("url", "trainWeb/skillTalent/TalentMgr.jsp");

		// 菜单栏报表节点
		JSONObject _reportManagement = new JSONObject();
		_reportManagement.put("id", "_reportManagement");
		_reportManagement.put("name", "auto_1967");
		_reportManagement.put("icon", "fa fa-users");
		JSONArray reportNode = new JSONArray();
		_reportManagement.put("children", reportNode);

		// Tab页权限
		JSONArray statisticsReportNode = new JSONArray();
		if (mediator.hasAuthority("4000_49")) {
			statisticsReportNode.add("examReportMgr");
		}
		if (mediator.hasAuthority("4000_50")) {
			statisticsReportNode.add("courseReportMgr");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Study_History_REPORT_MGR.toString())) {
			statisticsReportNode.add("trainHistory");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_SummaryStatistic_REPORT_MGR.toString())) {
			statisticsReportNode.add("summaryStatistic");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_SummaryClassTimeStatistic_REPORT_MGR.toString())) {
			statisticsReportNode.add("summaryTeacherClassTime");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_TrainSystem_REPORT_MGR.toString())) {
			statisticsReportNode.add("trainSystemReport");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_TrainRecords_REPORT_MGR.toString())) {
			statisticsReportNode.add("trainRecordsReport");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._OTS_Training_Statistics_Report_MGR.toString())) {
			statisticsReportNode.add("otsTrainingStatisticsReport");
		}
		// 统计报表
		if (!statisticsReportNode.isEmpty()) {
			JSONObject trainStatisticReport = new JSONObject();
			trainStatisticReport.put("id", "trainStatisticReport");
			trainStatisticReport.put("name", "trainStatisticReport");
			trainStatisticReport.put("icon", "fa fa-users");
			String typeNodes = "";
			for (int j = 0; j < statisticsReportNode.size(); j++) {
				if (j > 0) {
					typeNodes += "_" + statisticsReportNode.getString(j);
				} else {
					typeNodes = statisticsReportNode.getString(j);
				}
			}
			trainStatisticReport.put("url", "trainWeb/report/staticReports.jsp?type=" + typeNodes);
			reportNode.add(trainStatisticReport);
		}

		// Tab页权限
		JSONArray planReportNode = new JSONArray();
		if (mediator.hasAuthority(TrainAuthorityCode._IMP_PLAN_REPORT_MGR.toString())) {
			planReportNode.add("trainImpPlanReportMgr");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PLAN_REPORT_MGR.toString())) {
			planReportNode.add("trainPlanReportMgr");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PLAN_WARN_REPORT_MGR.toString())) {
			planReportNode.add("trainPlanWarningReportMgr");
		}
		// 计划报表
		if (!planReportNode.isEmpty()) {
			JSONObject trainPlanReport = new JSONObject();
			trainPlanReport.put("id", "trainPlanReport");
			trainPlanReport.put("name", "trainPlanReport");
			trainPlanReport.put("icon", "fa fa-users");
			String typeNodes = "";
			for (int j = 0; j < planReportNode.size(); j++) {
				if (j > 0) {
					typeNodes += "_" + planReportNode.getString(j);
				} else  {
					typeNodes = planReportNode.getString(j);
				}
			}
			trainPlanReport.put("url", "trainWeb/report/planReports.jsp?type=" + typeNodes);
			reportNode.add(trainPlanReport);
		}

		// Tab页权限
		JSONArray analyzeReportNode = new JSONArray();
		if (mediator.hasAuthority(TrainAuthorityCode._SCOREANALYZE.toString())) {
			analyzeReportNode.add("ExamAnalyzeReport");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._SCOREANALYZE2.toString())) {
			analyzeReportNode.add("trainScore2Report");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_ComparaStatistic_REPORT_MGR.toString())) {
			analyzeReportNode.add("comparaStatisticReport");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PaperAnalyze_REPORT_MGR.toString())) {
			analyzeReportNode.add("paperAnalyzeReport");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_mistakeFeedback_admin_MGR.toString())) {
			analyzeReportNode.add("mistakeFeedback");
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_Comment_REPORT_MGR.toString())) {
			analyzeReportNode.add("trainCommentReport");
		}
		// 分析报表
		if (!analyzeReportNode.isEmpty()) {
			JSONObject trainAnalyzeReport = new JSONObject();
			trainAnalyzeReport.put("id", "trainAnalyzeReport");
			trainAnalyzeReport.put("name", "trainAnalyzeReport");
			trainAnalyzeReport.put("icon", "fa fa-users");
			String typeNodes = "";
			for (int j = 0; j < analyzeReportNode.size(); j++) {
				if (j > 0) {
					typeNodes += "_" + analyzeReportNode.getString(j);
				} else {
					typeNodes = analyzeReportNode.getString(j);
				}
			}
			trainAnalyzeReport.put("url", "trainWeb/report/analyzeReports.jsp?type=" + typeNodes);
			reportNode.add(trainAnalyzeReport);
		}
		
		// 安全资质管理
		JSONObject _safetyQualificationManagement = new JSONObject();
		_safetyQualificationManagement.put("id", "safetyQualificationManagement");
		_safetyQualificationManagement.put("name", "" + ("x_0012") + "");
		JSONArray _safetyQualificationChild = new JSONArray();
		_safetyQualificationManagement.put("children", _safetyQualificationChild);
		
		// 安全人员管理
		if (mediator.hasAuthority(TrainAuthorityCode._Safety_Personnel_MGR.toString())) {
			JSONObject _safetyPersonnelMgr = new JSONObject();
			_safetyPersonnelMgr.put("id", "safetyPersonnelManagement");
			_safetyPersonnelMgr.put("name", "" + "x_0013" + "");
			_safetyPersonnelMgr.put("icon", "fa fa-users");
			_safetyPersonnelMgr.put("url", "trainWeb/safety/safetyPersonMng.jsp");
			_safetyQualificationChild.add(_safetyPersonnelMgr);
		}
		// 安全资质管理
		if (mediator.hasAuthority(TrainAuthorityCode._Safety_Qualification_MGR.toString())) {
			JSONObject _safetyQualificationMgr = new JSONObject();
			_safetyQualificationMgr.put("id", "safetyQualificationManage");
			_safetyQualificationMgr.put("name", "" + "x_0012" + "");
			_safetyQualificationMgr.put("icon", "fa fa-users");
			_safetyQualificationMgr.put("url", "trainWeb/safety/safetyQualityMng.jsp");
			_safetyQualificationChild.add(_safetyQualificationMgr);
		}
		// 安全资质统计报表
		if (mediator.hasAuthority(TrainAuthorityCode._Safety_Qualification_Report_MGR.toString())) {
			JSONObject _safetyQualificationReportMgr = new JSONObject();
			_safetyQualificationReportMgr.put("id", "safetyQualificationReportManagement");
			_safetyQualificationReportMgr.put("name", "" + "x_0014" + "");
			_safetyQualificationReportMgr.put("icon", "fa fa-users");
			_safetyQualificationReportMgr.put("url", "trainWeb/safety/safetyReportMng.jsp");
			_safetyQualificationChild.add(_safetyQualificationReportMgr);
		}

		// 积分管理
		JSONObject _creditPointManagement = new JSONObject();
		_creditPointManagement.put("id", "_creditPointManagement");
		_creditPointManagement.put("name", "x_0117");
		_creditPointManagement.put("icon", "fa fa-users");
		JSONArray creditPointChild = new JSONArray();
		_creditPointManagement.put("children", creditPointChild);
		// 积分管理
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_CreditPoint_MGR.toString())) {
			JSONObject creditPointManagement = new JSONObject();
			creditPointManagement.put("id", "creditPointManagement");
			creditPointManagement.put("name", "x_0117");
			creditPointManagement.put("icon", "fa fa-users");
			creditPointManagement.put("url", "trainWeb/points/pointsMgr.jsp");
			creditPointChild.add(creditPointManagement);
		}
		// 积分商城
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_CreditMall_MGR.toString())) {
			JSONObject creditMall = new JSONObject();
			creditMall.put("id", "creditMall");
			creditMall.put("name", "x_0123");
			creditMall.put("icon", "fa fa-users");
			creditMall.put("url", "trainWeb/points/pointStore.jsp");
			creditPointChild.add(creditMall);
		}

		//###############
		JSONObject _knowledgeManagement = new JSONObject();
		_knowledgeManagement.put("id", "trainManagement");
		_knowledgeManagement.put("name", ""+ ("auto_1976")+"");
		_knowledgeManagement.put("icon", "fa fa-users");


		JSONArray knowledgeNode = new JSONArray();
//		_knowledgeManagement.put("children", knowledgeNode);
		
		
//		JSONObject _docResourceManagement = new JSONObject();
//		_docResourceManagement = new JSONObject();
//		_docResourceManagement.put("id", "docMgr");
//		_docResourceManagement.put("name", ""+ ("4000_46_page")+"");
//		_docResourceManagement.put("icon", "fa fa-users");
//		_docResourceManagement.put("url", "trainWeb/resource/KnowledgePage.jsp?type=8");
		
		if (mediator.hasAuthority("4000_46")) {
			knowledgeNode.add("8");
		}

//		_docResourceManagement = new JSONObject();
//		_docResourceManagement.put("id", "docMgr");
//		_docResourceManagement.put("name", ""+ ("4000_47_page")+"");
//		_docResourceManagement.put("icon", "fa fa-users");
//		_docResourceManagement.put("url", "trainWeb/resource/KnowledgePage.jsp?type=9");
//		
		
		
		
		if (mediator.hasAuthority("4000_47")) {
			knowledgeNode.add("9");

		}
//		_docResourceManagement = new JSONObject();
//		_docResourceManagement.put("id", "docMgr");
//		_docResourceManagement.put("name", ""+ ("4000_45_page")+"");
//		_docResourceManagement.put("icon", "fa fa-users");
//		_docResourceManagement.put("url", "trainWeb/resource/KnowledgePage.jsp?type=7");

		if (mediator.hasAuthority("4000_45")) {
			knowledgeNode.add("7");
		}
		
//		_docResourceManagement = new JSONObject();
//		_docResourceManagement.put("id", "docMgr");
//		_docResourceManagement.put("name", ""+ ("4000_48_page")+"");
//		_docResourceManagement.put("icon", "fa fa-users");
//		_docResourceManagement.put("url", "trainWeb/resource/KnowledgePage.jsp?type=10");
		if (mediator.hasAuthority("4000_48")) {
			knowledgeNode.add("10");
		}
		
		
//		_docResourceManagement = new JSONObject();
//		_docResourceManagement.put("id", "docMgr");
//		_docResourceManagement.put("name", ""+ ("4000_51_page")+"");
//		_docResourceManagement.put("icon", "fa fa-users");
//		_docResourceManagement.put("url", "trainWeb/resource/KnowledgeAnalyzePage.jsp");
		if (mediator.hasAuthority("4000_51")) {
			knowledgeNode.add("Analyze");
		}


		// #################################################
		// 培训管理
		JSONObject _trainManagement = new JSONObject();
		_trainManagement.put("id", "trainManagement");
		_trainManagement.put("name", ""+ ("1000_Trainmgr")+"");
		_trainManagement.put("icon", "fa fa-users");

		//_trainManagement.put("url", "trainWeb/uploder.jsp");

		JSONObject _examinationManagement = new JSONObject();
		_examinationManagement.put("id", "examinationManagement");
		_examinationManagement.put("name", ""+ ("3000_83")+"");
		_examinationManagement.put("icon", "fa fa-users");
		_examinationManagement.put("url", "trainWeb/ExaminationPageFolder/examinationHomePage.jsp");
		JSONObject  _courseManagement= new JSONObject();
		_courseManagement.put("id", "courseManagement");
		_courseManagement.put("name", ""+ ("3000_88")+"");
		_courseManagement.put("icon", "fa fa-users");
		_courseManagement.put("url", "trainWeb/course/courseMgr.jsp");


		JSONObject _classManagement = new JSONObject();
		_classManagement.put("id", "classManagement");
		_classManagement.put("name", ""+ ("3000_93")+"");
		_classManagement.put("icon", "fa fa-users");
		_classManagement.put("url", "trainWeb/TrainClass/classMgr.jsp");

		JSONObject _trainResourse = new JSONObject();
		_trainResourse.put("id", "trainResourse");
		_trainResourse.put("name", ""+ ("3000_97")+"");
		_trainResourse.put("icon", "fa fa-users");
		_trainResourse.put("url", "trainWeb/trainResoursePage.jsp");
		JSONObject _typeManagement = new JSONObject();
		_typeManagement.put("id", "typeManagement");
		_typeManagement.put("name", ""+ ("3000_118")+"");
		_typeManagement.put("icon", "fa fa-users");
		_typeManagement.put("url", "trainWeb/TrainTypeMgr.jsp");

		JSONObject _questionnaireManagement = new JSONObject();
		_questionnaireManagement.put("id", "questionnaireMgr");
		_questionnaireManagement.put("name", ""+ ("3000_119")+"");
		_questionnaireManagement.put("icon", "fa fa-users");
		_questionnaireManagement.put("url", "trainWeb/questionnaireManagement.jsp");
		
		JSONObject _courseTemplateManagement = new JSONObject();
		_courseTemplateManagement.put("id", "courseTemplateManagementNode");
		_courseTemplateManagement.put("name", ""+ ("auto_1977")+"");
		_courseTemplateManagement.put("icon", "fa fa-users");
		_courseTemplateManagement.put("url", "trainWeb/courseTemplateManagement.jsp");

		JSONObject _paperManagement = new JSONObject();
		_paperManagement.put("id", "paperManagementNode");
		_paperManagement.put("name", ""+ ("auto_2094")+"");
		_paperManagement.put("icon", "fa fa-users");
		_paperManagement.put("url", "trainWeb/paper/paperManagement.jsp");

		JSONObject _practiceManagement = new JSONObject();
		_practiceManagement.put("id", "practiceManagementNode");
		_practiceManagement.put("name", "l_0012");
		_practiceManagement.put("icon", "fa fa-users");
		_practiceManagement.put("url", "trainPractice/index.html#/practice");
		
		JSONObject _myPracticeManagement = new JSONObject();
		_myPracticeManagement.put("id", "myPracticeManagementNode");
		_myPracticeManagement.put("name", "l_0013");
		_myPracticeManagement.put("icon", "fa fa-users");
		_myPracticeManagement.put("url", "trainPractice/index.html#/myPractice");
		
		JSONObject _panoPracticeManagement = new JSONObject();
		_panoPracticeManagement.put("id", "panoPracticeManagementNode");
		_panoPracticeManagement.put("name", "x_0008");
		_panoPracticeManagement.put("icon", "fa fa-users");
		_panoPracticeManagement.put("url", "trainPractice/index.html#/panoSet/trainCenter");
		
		JSONObject _myPanoPracticeManagement = new JSONObject();
		_myPanoPracticeManagement.put("id", "myPanoPracticeManagementNode");
		_myPanoPracticeManagement.put("name", "x_0009");
		_myPanoPracticeManagement.put("icon", "fa fa-users");
		_myPanoPracticeManagement.put("url", "trainPractice/index.html#/panoSet/myTrain");
		
		JSONObject _studyProjectCenterMGR = new JSONObject();
		_studyProjectCenterMGR.put("id", "studyProjectCenterMGRNode");
		_studyProjectCenterMGR.put("name", "z_0561");
		_studyProjectCenterMGR.put("icon", "fa fa-users");
		_studyProjectCenterMGR.put("url", "trainWeb/studyProjectPage.jsp");//学习项目
		
		JSONObject _myStudyProjectMGR = new JSONObject();
		_myStudyProjectMGR.put("id", "myStudyProjectMGRNode");
		_myStudyProjectMGR.put("name", "z_0562");
		_myStudyProjectMGR.put("icon", "fa fa-users");
		_myStudyProjectMGR.put("url", "trainWeb/myStudyProjectPage.jsp");//我的学习项目
		
		//个人需求上报
		JSONObject _personRequestSubmit = new JSONObject();
		_personRequestSubmit.put("id", "_Train_reuqest_submit");
		_personRequestSubmit.put("name", "_Train_reuqest_submit");
		_personRequestSubmit.put("icon", "fa fa-users");
		_personRequestSubmit.put("url", "trainWeb/applyForm/Apply_TrainRequest.jsp");
		if (mediator.hasAuthority(TrainAuthorityCode._Train_reuqest_submit.toString())) {
			myLeaningChild.add(_personRequestSubmit);
		}
		
		JSONObject _simPractice = new JSONObject();
		_simPractice.put("id", "simPracticeNode");
		_simPractice.put("name", "simtraintask");
		_simPractice.put("icon", "fa fa-users");
		_simPractice.put("url", "trainPractice/index.html#/simPractice");
		
		JSONObject _panoPractice = new JSONObject();
		_panoPractice.put("id", "panoPracticeNode");
		_panoPractice.put("name", "panoTrainTask");
		_panoPractice.put("icon", "fa fa-users");
		_panoPractice.put("url", "trainPractice/index.html#/panoSet/panoTrain");

		JSONObject _studyProjectMGR = new JSONObject();
		_studyProjectMGR.put("id", "studyProjectMGRnode");
		_studyProjectMGR.put("name", "z_0563");
		_studyProjectMGR.put("icon", "fa fa-users");
		_studyProjectMGR.put("url", "trainWeb/studyProject/studyProjectMgr.jsp");
		
		JSONObject _studyProjectTempMGR = new JSONObject();
		_studyProjectTempMGR.put("id", "studyProjectTempMGRnode");
		_studyProjectTempMGR.put("name", "z_0564");
		_studyProjectTempMGR.put("icon", "fa fa-users");
		_studyProjectTempMGR.put("url", "trainWeb/studyProject/studyProjectTempMgr.jsp");

		JSONObject _competitionManagement = new JSONObject();
		_competitionManagement.put("id", "competitionManagementNode");
		_competitionManagement.put("name", "x_0147");
		_competitionManagement.put("icon", "fa fa-users");
		_competitionManagement.put("url", "trainWeb/competition/competitionManagement.jsp");
			
		// 创建数组集合
		JSONArray _trainLeaningChild = new JSONArray();
		JSONArray _leaningCenterChild = new JSONArray();
		
		if (mediator.hasAuthority("2001_OTSmgr_26")) {
			_leaningCenterChild.add(_courseCenter);
		}
		if (mediator.hasAuthority("2001_OTSmgr_27")) {
			_leaningCenterChild.add(_classCenter);
		}
		
		if (mediator.hasAuthority("2001_OTSmgr_Exam_Center")) {
			_leaningCenterChild.add(_examCenter);
		}
		
		
		
		if (mediator.hasAuthority("2001_OTSmgr_28")) {
			_leaningCenterChild.add(_myAccess);
		}
	
		
		
		JSONArray _trainManagementChild = new JSONArray();
		if (mediator.hasAuthority("2001_OTSmgr_30")) {
			_trainManagementChild.add(_examinationManagement);
		}
		if (mediator.hasAuthority("2001_OTSmgr_35")) {
			_trainManagementChild.add(_courseManagement);
		}
		
		
		
		
		if (mediator.hasAuthority("2001_OTSmgr_40")) {
			_trainManagementChild.add(_classManagement);
		}
		if (mediator.hasAuthority("2001_OTSmgr_44")) {
			_trainManagementChild.add(_trainResourse);
		}
		if (mediator.hasAuthority("2001_OTSmgr_65")) {
			_trainManagementChild.add(_typeManagement);
		}
		if (mediator.hasAuthority("2001_OTSmgr_66")) {
			_trainManagementChild.add(_questionnaireManagement);
		}
		if (mediator.hasAuthority("3001_001_look")) {
			_trainManagementChild.add(_courseTemplateManagement);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PAPER_MGR.toString())) {
			_trainManagementChild.add(_paperManagement);
		}		
		
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PRACTICE_MGR.toString())) {
			_leaningCenterChild.add(_practiceManagement);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_MYPRACTICE_MGR.toString())) {
			myLeaningChild.add(_myPracticeManagement);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PANORAMICPRACTICE_MGR.toString())) {
			_leaningCenterChild.add(_panoPracticeManagement);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_StudyProjectCenter.toString())) {
			_leaningCenterChild.add(_studyProjectCenterMGR);
		}
	
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_skill_talent_training_Center.toString())) {
			_leaningCenterChild.add(_skillTalentTrainingCenter);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_Competition_Center.toString())) {
			_leaningCenterChild.add(_competitionCenter);
		}
		
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_MYPANORAMICPRACTICE_MGR.toString())) {
			myLeaningChild.add(_myPanoPracticeManagement);
		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_MyStudyProject.toString())) {
			myLeaningChild.add(_myStudyProjectMGR);
		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_my_skill_talent_training.toString())) {
			myLeaningChild.add(_skillTalentTraining);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_MyCompetition_MGR.toString())) {
			myLeaningChild.add(_myCompetition);
		}

		// 我的积分
//		if (mediator.hasAuthority(TrainAuthorityCode._Train_MyCreditPoint_MGR.toString())) {
//			JSONObject _myCreditPoint = new JSONObject();
//			_myCreditPoint.put("id", "myCreditPoint");
//			_myCreditPoint.put("name", "x_0116");
//			_myCreditPoint.put("icon", "fa fa-users");
//			_myCreditPoint.put("url", "trainWeb");
//			myLeaningChild.add(_myCreditPoint);
//		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_SIMPRACTICE_MGR.toString())) {
			_trainManagementChild.add(_simPractice);
		}	
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PANOPRACTICE_MGR.toString())) {
			_trainManagementChild.add(_panoPractice);
		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_StudyProject_MGR.toString())) {
			_trainManagementChild.add(_studyProjectMGR);
		}
		
		
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_StudyProject_Temp_MGR.toString())) {
			_trainManagementChild.add(_studyProjectTempMGR);
		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_TalentPool_Manage.toString())) {//人才库
			JSONObject oAPINode = new JSONObject();
			oAPINode.put("id", "oTalentMgrNode");
			oAPINode.put("name",  "z_0638");
			oAPINode.put("url", "organizeWeb/TalentMgr.jsp");
			oAPINode.put("icon", "fa fa-user-circle-o");
			_trainManagementChild.add(oAPINode);
		}

		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_Competition_MGR.toString())) {
			_trainManagementChild.add(_competitionManagement);
		}

//		if (mediator.hasAuthority(TrainAuthorityCode._OTSmgr_TalentTrain_Detail_MGR.toString())) {
//			_trainManagementChild.add(_skillTalentTrainingMGR);
//		}
//		
		// 数组添加到JSON对象中
		_leaningCenter.put("children", _leaningCenterChild);
		_trainManagement.put("children", _trainManagementChild);

		// if (mediator.hasAuthority("2001_OTSmgr_19")) {
		if(GlobalInfo.getUseOneAuth()  &&  _leaningCenterChild.size() > 0)//有子节点才添加学习中心节点
		{	
			_trainLeaningChild.add(_leaningCenter);
		}
		// 有子节点添加积分管理节点
		if (creditPointChild.size() > 0) {
			_trainLeaningChild.add(_creditPointManagement);
		}
		if(GlobalInfo.getUseOneAuth()  && myLeaningChild.size()>0)
		{
			//if (mediator.hasAuthority("2001_OTSmgr_21")) {
			_trainLeaningChild.add(_myLeaning);
			//}
		}
		
		//}
		// if (mediator.hasAuthority("2001_OTSmgr_29")) {
		if(_trainManagementChild.size() > 0)//有子节点才添加培训管理节点
		{
			_trainLeaningChild.add(_trainManagement);
		}
		if (_safetyQualificationChild.size() > 0) {    // 有子节点才添加安全资质管理节点
			_trainLeaningChild.add(_safetyQualificationManagement);
		}
		if(knowledgeNode.size() > 0)
		{ 
			JSONArray knowledgePageNode = new JSONArray();
			JSONObject _docResourceManagement = new JSONObject();
			_docResourceManagement = new JSONObject();
			_docResourceManagement.put("id", "knwbaseMgr");
			_docResourceManagement.put("name", "auto_1976");
			_docResourceManagement.put("icon", "fa fa-users");

			String typeNodes= "";
			for(int j = 0 ; j < knowledgeNode.size();j++) {
				if(j > 0) {
					typeNodes += "_" + knowledgeNode.getString(j);
				}else {
					typeNodes = knowledgeNode.getString(j);
				}
			}

			_docResourceManagement.put("url", "trainWeb/resource/KnowledgePage.jsp?type="+ typeNodes );
			knowledgePageNode.add(_docResourceManagement);
			_knowledgeManagement.put("children", knowledgePageNode);
			_trainLeaningChild.add(_knowledgeManagement); 
		}


		//}

		//if (mediator.hasAuthority("2001_OTSmgr_18")) {
		_trainLeaning.put("children", _trainLeaningChild);	
	
		//新增培训体系#########################
		JSONObject _trainSystemManagement = new JSONObject();
		_trainSystemManagement.put("id", "trainSystemManagement");
		_trainSystemManagement.put("name", ""+ ("trainsystemtaskmgr")+"");
		JSONArray __trainSystemManagementChild = new JSONArray();
		//培训流程
		JSONObject _trainSystemMgr = new JSONObject();
		_trainSystemMgr.put("id", "trainsystemtask");
		_trainSystemMgr.put("name", "trainsystemtask");
		_trainSystemMgr.put("icon", "fa fa-users");
		_trainSystemMgr.put("url", "trainWeb/trainsystemtask.jsp");
		//培训内容
		JSONObject _induction = new JSONObject();
		_induction.put("id", "_inductionNode");
		_induction.put("name", "l_0014");
		_induction.put("icon", "fa fa-users");
		_induction.put("url", "trainWeb/inductionTrain/inductManagement.jsp");
		if (mediator.hasAuthority(TrainAuthorityCode._Train_INDUCTION_MGR.toString())) {
			__trainSystemManagementChild.add(_induction);
		}
		if (mediator.hasAuthority(TrainAuthorityCode._Train_SYSTEM_MGR.toString())) {
			__trainSystemManagementChild.add(_trainSystemMgr);
		}
		_trainSystemManagement.put("children", __trainSystemManagementChild);
		if(__trainSystemManagementChild.size()>0) {
			_trainLeaningChild.add(_trainSystemManagement);
		}

		JSONObject _trainPalnManagement = new JSONObject();
		_trainPalnManagement.put("id", "trainPlanManagement");
		_trainPalnManagement.put("name", ""+ ("auto_652")+"");

		JSONArray 	_trainPalnChild = new JSONArray();

		_trainPalnManagement.put("children", _trainPalnChild);
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_Goal.toString())) {



			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "trainGoalMgr");
			_trainGoalMgr.put("name", ""+ ("3000_135")+"");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainGoalMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		if (mediator.hasAuthority(TrainAuthorityCode._Train_APPLY_PLAN.toString())) {



			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainPlanApplyMgr");
			_trainGoalMgr.put("name", ""+ ("3000_139")+"");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainPlanApplyMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		if (mediator.hasAuthority(TrainAuthorityCode._Train_PLANList.toString())) {



			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainPlanList");
			_trainGoalMgr.put("name", ""+ ("auto_1978")+"");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainPlanList.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_APPLY_IMPLEMENT_PLAN.toString())) {

			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainImplementPlanApplyMgr");
			_trainGoalMgr.put("name", ""+ ("z_0116")+"");

			_trainGoalMgr.put("url", "trainWeb/plan/ImplementPlanApplyMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_IMPLEMENT_PLANList.toString())) {

			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainImplementPlanList");
			_trainGoalMgr.put("name", "z_0179");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainImplementPlanList.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_APPLY_PLAN_ACTIVE.toString())) {

			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainPlanApplyActiveMgr");
			_trainGoalMgr.put("name", ""+ ("3000_181")+"");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainPlanActiveApplyMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_APPLY_CHANGE_PLAN.toString())) {

			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "TrainPlanChangeApplyMgr");
			_trainGoalMgr.put("name", "z_0185");

			_trainGoalMgr.put("url", "trainWeb/plan/TrainPlanChangeApplyMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		
		if (mediator.hasAuthority(TrainAuthorityCode._Train_APPLY_CHANGE_IMP_PLAN.toString())) {

			JSONObject _trainGoalMgr = new JSONObject();
			_trainGoalMgr.put("id", "ImpPlanChangeApplyMgr");
			_trainGoalMgr.put("name", "z_0192");

			_trainGoalMgr.put("url", "trainWeb/plan/ImpPlanChangeApplyMgr.jsp");
			_trainPalnChild.add(_trainGoalMgr);
		}	
		
		//培训项目管理
		JSONObject _trainProjectManagement = new JSONObject();
		_trainProjectManagement.put("id", "trainProjectManagement");
		_trainProjectManagement.put("name", ""+ ("z_0468")+"");
		JSONArray _trainProjectChild = new JSONArray();
		_trainProjectManagement.put("children", _trainProjectChild);
		if (mediator.hasAuthority(TrainAuthorityCode._Train_project_MGR.toString())) {

			JSONObject _trainProjectMgr = new JSONObject();
			_trainProjectMgr.put("id", "trainProjectMgr");
			_trainProjectMgr.put("name", "trainProjectManage");
			_trainProjectMgr.put("url", "trainPractice/index.html#/trainProject");
			_trainProjectChild.add(_trainProjectMgr);
		}	
		
		if(_trainProjectChild.size() > 0)//有子节点才添加培训管理节点
		{
			_trainLeaningChild.add(_trainProjectManagement);
		}

		if(_trainPalnChild.size() > 0)//有子节点才添加培训管理节点
		{
			_trainLeaningChild.add(_trainPalnManagement);
		}

		if(reportNode.size() > 0)
		{
			_trainLeaningChild.add(_reportManagement);
		}

		//申请表单管理
		JSONObject _trainFromPalnManagement = new JSONObject();
		_trainFromPalnManagement.put("id", "trainPlanManagement");
		_trainFromPalnManagement.put("name", ""+ ("auto_1979")+"");

		JSONArray _trainFromPalnChild = new JSONArray();

		_trainFromPalnManagement.put("children",_trainFromPalnChild);

		//班级申请
		if (mediator.hasAuthority(TrainAuthorityFromCode._Apply_Class.toString())) {

			JSONObject _trainFromGoalMgr = new JSONObject();
			_trainFromGoalMgr.put("id", "trainFromClassMgr");
			_trainFromGoalMgr.put("name", ""+ ("auto_1980")+"");

			_trainFromGoalMgr.put("url", "trainWeb/applyForm/Apply_ClassMgr.jsp");
			_trainFromPalnChild.add(_trainFromGoalMgr);
		}
		//课程	申请
		if (mediator.hasAuthority(TrainAuthorityFromCode._Apply_Course.toString())) {

			JSONObject _trainFromGoalMgr = new JSONObject();
			_trainFromGoalMgr.put("id", "trainFromCourseMgr");
			_trainFromGoalMgr.put("name", ""+ ("auto_1981")+"");

			_trainFromGoalMgr.put("url", "trainWeb/applyForm/Apply_CourseMgr.jsp");
			_trainFromPalnChild.add(_trainFromGoalMgr);
		}
		// 竞赛申请
		if (mediator.hasAuthority("_OTSmgr_Competition_List")) {
			JSONObject _OTSmgrCompetitionFormListQuery = new JSONObject();
			_OTSmgrCompetitionFormListQuery.put("id", "_OTSmgr_Competition_Form_List_node");
			_OTSmgrCompetitionFormListQuery.put("name", "" + ("x_0161") + "");
			_OTSmgrCompetitionFormListQuery.put("icon", "fa fa-users");
			_OTSmgrCompetitionFormListQuery.put("url", "trainWeb/applyForm/Apply_CompetitionForm.jsp");
			_trainFromPalnChild.add(_OTSmgrCompetitionFormListQuery);
		}
		//考试申请
		if (mediator.hasAuthority(TrainAuthorityFromCode._Apply_Exam.toString())) {

			JSONObject _trainFromGoalMgr = new JSONObject();
			_trainFromGoalMgr.put("id", "trainFromExamMgr");
			_trainFromGoalMgr.put("name", ""+ ("auto_1982")+"");

			_trainFromGoalMgr.put("url", "trainWeb/applyForm/Apply_ExamMgr.jsp");
			_trainFromPalnChild.add(_trainFromGoalMgr);
		}
		//学习项目申请
		if (mediator.hasAuthority(TrainAuthorityFromCode._Apply_Sgroup.toString())) {

			JSONObject _trainFromGoalMgr = new JSONObject();
			_trainFromGoalMgr.put("id", "trainFromSgroupMgr");
			_trainFromGoalMgr.put("name", "z_0603");

			_trainFromGoalMgr.put("url", "trainWeb/applyForm/Apply_SgroupMgr.jsp");
			_trainFromPalnChild.add(_trainFromGoalMgr);
		}
		

		JSONObject _trainRequestMgr = new JSONObject();
		_trainRequestMgr.put("id", "_Train_reuqest_MGR");
		_trainRequestMgr.put("name", "_Train_reuqest_MGR");
		_trainRequestMgr.put("url", "trainWeb/applyForm/Apply_TrainRequestList.jsp");
		
		JSONObject _lectureRecordQuery = new JSONObject();
		_lectureRecordQuery.put("id", "lectureRecordQuery");
		_lectureRecordQuery.put("name", ""+ ("3000_160")+"");
		_lectureRecordQuery.put("icon", "fa fa-users");
		_lectureRecordQuery.put("url", "trainWeb/lectureRecordPage.jsp");

		JSONObject _lectureCourseApplyQuery = new JSONObject();
		_lectureCourseApplyQuery.put("id", "lectureCourseApply");
		_lectureCourseApplyQuery.put("name", ""+ ("3000_161")+"");
		_lectureCourseApplyQuery.put("icon", "fa fa-users");
		_lectureCourseApplyQuery.put("url", "trainWeb/lectureCourseApplyMgr.jsp");

		JSONObject _lectureCourseActiveListQuery = new JSONObject();
		_lectureCourseActiveListQuery.put("id", "lectureCourseActive");
		_lectureCourseActiveListQuery.put("name", ""+ ("3000_162")+"");
		_lectureCourseActiveListQuery.put("icon", "fa fa-users");
		_lectureCourseActiveListQuery.put("url", "trainWeb/lectureCourseActiveList.jsp");
		
		JSONObject _caseVideoApplyQuery = new JSONObject();
		_caseVideoApplyQuery.put("id", "caseVideoApply");
		_caseVideoApplyQuery.put("name", ""+ ("3000_163")+"");
		_caseVideoApplyQuery.put("icon", "fa fa-users");
		_caseVideoApplyQuery.put("url", "trainWeb/caseVideoApplyMgr.jsp");
		
		JSONObject _caseVideoActiveListQuery = new JSONObject();
		_caseVideoActiveListQuery.put("id", "caseVideoActive");
		_caseVideoActiveListQuery.put("name", ""+ ("3000_164")+"");
		_caseVideoActiveListQuery.put("icon", "fa fa-users");
		_caseVideoActiveListQuery.put("url", "trainWeb/caseVideoActiveList.jsp");
		
		
		JSONObject _OTSmgrTalentTrainFormListQuery = new JSONObject();
		_OTSmgrTalentTrainFormListQuery.put("id", "_OTSmgr_TalentTrain_Form_List_node");
		_OTSmgrTalentTrainFormListQuery.put("name", ""+ ("z_0628")+"");
		_OTSmgrTalentTrainFormListQuery.put("icon", "fa fa-users");
		_OTSmgrTalentTrainFormListQuery.put("url", "trainWeb/applyForm/Apply_TalentTrainForm.jsp");
		
		JSONObject _OTSmgrTalentTrainCertFormListQuery = new JSONObject();
		_OTSmgrTalentTrainCertFormListQuery.put("id", "_OTSmgr_TalentTrainCert_Form_List_node");
		_OTSmgrTalentTrainCertFormListQuery.put("name", ""+ ("z_0629")+"");
		_OTSmgrTalentTrainCertFormListQuery.put("icon", "fa fa-users");
		_OTSmgrTalentTrainCertFormListQuery.put("url", "trainWeb/applyForm/Apply_TalentTrainCertForm.jsp");

		JSONObject _OTSmgrLecturerPromoteFormListQuery = new JSONObject();
		_OTSmgrLecturerPromoteFormListQuery.put("id", "_OTSmgr_LecturerPromote_Form_List_node");
		_OTSmgrLecturerPromoteFormListQuery.put("name", "" + ("x_0099") + "");
		_OTSmgrLecturerPromoteFormListQuery.put("icon", "fa fa-users");
		_OTSmgrLecturerPromoteFormListQuery.put("url", "trainWeb/applyForm/Apply_LecturerLevelPromoteForm.jsp");
		
		
		
		if (mediator.hasAuthority("2001_OTSmgr_lecture_record")) {
			_trainFromPalnChild.add(_lectureRecordQuery);
		}
		if (mediator.hasAuthority("2001_OTSmgr_lecture_course_apply")) {
			_trainFromPalnChild.add(_lectureCourseApplyQuery);
		}
		if (mediator.hasAuthority("2001_OTSmgr_lecture_course_activelist")) {
			_trainFromPalnChild.add(_lectureCourseActiveListQuery);
		}
		if (mediator.hasAuthority("2001_OTSmgr_case_video_apply")) {
			_trainFromPalnChild.add(_caseVideoApplyQuery);
		}
		if (mediator.hasAuthority("2001_OTSmgr_case_video_activelist")) {
			_trainFromPalnChild.add(_caseVideoActiveListQuery);
		}
		
		if (mediator.hasAuthority("_OTSmgr_TalentTrain_Form_List")) {
			_trainFromPalnChild.add(_OTSmgrTalentTrainFormListQuery);
		}
		
		if (mediator.hasAuthority("_OTSmgr_TalentTrainCert_Form_List")) {
			_trainFromPalnChild.add(_OTSmgrTalentTrainCertFormListQuery);
		}

		if (mediator.hasAuthority("_OTSmgr_LecturerLevelPromote_List")) {
			_trainFromPalnChild.add(_OTSmgrLecturerPromoteFormListQuery);
		}
		
		
		
		
		//需求上报列表
		if (mediator.hasAuthority(TrainAuthorityCode._Train_reuqest_MGR.toString())) {

			_trainFromPalnChild.add(_trainRequestMgr);
		}	
		
		
		//授课申请
		/*if (mediator.hasAuthority(TrainAuthorityFromCode._Apply_Lecture.toString())) {

			JSONObject _trainFromGoalMgr = new JSONObject();
			_trainFromGoalMgr.put("id", "trainFromLectureMgr");
			_trainFromGoalMgr.put("name", ""+LangHelper.getMessage("auto_1983")+"");

			_trainFromGoalMgr.put("url", "trainWeb/applyForm/Apply_LectureMgr.jsp");
			_trainFromPalnChild.add(_trainFromGoalMgr);
		}	*/

		if(_trainFromPalnChild.size() > 0)//有子节点才添加培训管理节点
		{
			_trainLeaningChild.add(_trainFromPalnManagement);
		}
		
		//放在最后判断子节点的大小
		if(_trainLeaningChild.size() > 0)//有子节点才添加培训学习节点
		{		
			// 根节点添加到页面导航栏集合中
			oJSONArray.add(_trainLeaning);
		}

		JSONObject taskNavigationNode = new JSONObject();
		taskNavigationNode.put("id", "taskNavigation");
		taskNavigationNode.put("name", "x_0835");
		taskNavigationNode.put("icon", "fa fa-users");

		JSONArray taskNavChildren = new JSONArray();
		// 任务管理
		if (mediator.hasAuthority("Task_Management_Code")) {
			JSONObject taskManagement = new JSONObject();
			taskManagement.put("id", "taskManagement");
			taskManagement.put("name", "x_0836");
			taskManagement.put("url",GlobalInfo.getJJOtsTaskMangerUrl());
			taskManagement.put("icon", "fa fa-cloud");
			taskNavChildren.add(taskManagement);
		}
		// 操作导航
		if (mediator.hasAuthority("Operation_Nav_Code")) {
			JSONObject operationNav = new JSONObject();
			operationNav.put("id", "operationNav");
			operationNav.put("name", "x_0837");
			operationNav.put("url", GlobalInfo.getJJOtsOpersGuardUrl());
			operationNav.put("icon", "fa fa-cloud");
			taskNavChildren.add(operationNav);
		}
		// 桌面助手
		if (mediator.hasAuthority("Desktop_Assistant_Code")) {
			JSONObject desktopAssistant = new JSONObject();
			desktopAssistant.put("id", "desktopAssistant");
			desktopAssistant.put("name", "x_0838");
			desktopAssistant.put("url", "");
			desktopAssistant.put("icon", "fa fa-cloud");
			taskNavChildren.add(desktopAssistant);
		}
		taskNavigationNode.put("children", taskNavChildren);
		if (taskNavChildren.size() > 0) {
			oJSONArray.add(taskNavigationNode);
		}

		JSONObject OTSSimTaskNode = new JSONObject();
		OTSSimTaskNode.put("id", "OTSSimTaskNode");
		OTSSimTaskNode.put("name", "x_0870");
		OTSSimTaskNode.put("icon", "fa fa-users");
		JSONArray OTSSimTaskChildren = new JSONArray();

		// 仿真软件管理
		if (mediator.hasAuthority("Sim_Software_Management_Code")) {
			JSONObject simSoftwareManagement = new JSONObject();
			simSoftwareManagement.put("id", "simSoftwareManagement");
			simSoftwareManagement.put("name", "x_0874");
			simSoftwareManagement.put("url",
					"trainPractice/index.html#/uploadSoftware");
			simSoftwareManagement.put("icon", "fa fa-cloud");
			OTSSimTaskChildren.add(simSoftwareManagement);
		}

		// OTS工程配置
		if (mediator.hasAuthority("OTS_Project_Configuration")) {
			JSONObject otsProjectConfiguration = new JSONObject();
			otsProjectConfiguration.put("id", "otsProjectConfiguration");
			otsProjectConfiguration.put("name", "x_0872");
			otsProjectConfiguration.put("url",
					"trainPractice/index.html#/cloudOtsProject");
			otsProjectConfiguration.put("icon", "fa fa-cloud");
			OTSSimTaskChildren.add(otsProjectConfiguration);
		}
		// 仿真任务模板
		if (mediator.hasAuthority("Sim_Task_Template")) {
			JSONObject simTaskTemplate = new JSONObject();
			simTaskTemplate.put("id", "simTaskTemplate");
			simTaskTemplate.put("name", "x_0873");
			simTaskTemplate.put("url",
					"trainPractice/index.html#/projectTemplate");
			simTaskTemplate.put("icon", "fa fa-cloud");
			OTSSimTaskChildren.add(simTaskTemplate);
		}
		// 仿真任务管理
		if (mediator.hasAuthority("Sim_Task_Management_Code")) {
			JSONObject simTaskManagement = new JSONObject();
			simTaskManagement.put("id", "simTaskManagement");
			simTaskManagement.put("name", "x_0871");
			simTaskManagement.put("url",
					"trainPractice/index.html#/similarTrainMgr");
			simTaskManagement.put("icon", "fa fa-cloud");
			OTSSimTaskChildren.add(simTaskManagement);
		}



		OTSSimTaskNode.put("children", OTSSimTaskChildren);
		if (!OTSSimTaskChildren.isEmpty()) {
			oJSONArray.add(OTSSimTaskNode);
		}
		
	}
	
	
	//系统编码
	public  void initSystemCode() {
		
		List<CommonCode> oCourseList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.CourseCode.ordinal() , CommonCode.class);	//课程编码
		if(oCourseList == null || oCourseList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.CourseCode);
			courseCode.setFomartExpress("C");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oExaminationList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.ExaminationCode.ordinal(), CommonCode.class);	//考试编码
		if(oExaminationList == null || oExaminationList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.ExaminationCode);
			courseCode.setFomartExpress("E");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oQuestionnaireList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.QuestionnaireCode.ordinal(), CommonCode.class);	//问卷编码
		if(oQuestionnaireList == null || oQuestionnaireList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.QuestionnaireCode);
			courseCode.setFomartExpress("Q");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oTrainClassList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.TrainClassCode.ordinal(), CommonCode.class);	//班级编码
		if(oTrainClassList == null || oTrainClassList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.TrainClassCode);
			courseCode.setFomartExpress("T");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oQuestionList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.QuestionCode.ordinal(), CommonCode.class);	//题目编码
		if(oQuestionList == null || oQuestionList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.QuestionCode);
			courseCode.setFomartExpress("Q");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oTeacherList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.TeacherCode.ordinal(), CommonCode.class);	//讲师编码
		if(oTeacherList == null || oTeacherList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.TeacherCode);
			courseCode.setFomartExpress("T");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oTrainPlanList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.TrainPlanCode.ordinal(), CommonCode.class);	//培训计划编码
		if(oTrainPlanList == null || oTrainPlanList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.TrainPlanCode);
			courseCode.setFomartExpress("P");		
			dao.save(courseCode);
		}
		
		List<CommonCode> coursewareLibList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Courseware_library_Code.ordinal(), CommonCode.class);	//课件库编号
		if(coursewareLibList == null || coursewareLibList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Courseware_library_Code);
			courseCode.setFomartExpress("R");		
			dao.save(courseCode);
		}
	
		List<CommonCode> videoLibList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Video_library_Code.ordinal(), CommonCode.class);	//视频库编号
		if(videoLibList == null || videoLibList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Video_library_Code);
			courseCode.setFomartExpress("R");		
			dao.save(courseCode);
		}
		
		List<CommonCode>  resourceLibList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Resource_library_Code.ordinal(), CommonCode.class);	//资源库编号
		if(resourceLibList == null || resourceLibList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Resource_library_Code);
			courseCode.setFomartExpress("R");		
			dao.save(courseCode);
		}
		
		List<CommonCode> bookLibList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Book_library_Code.ordinal(), CommonCode.class);	//图书库编号
		if(bookLibList == null || bookLibList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Book_library_Code);
			courseCode.setFomartExpress("R");		
			dao.save(courseCode);
		}
		
		List<CommonCode> levTrainingList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Level_training_Code.ordinal(), CommonCode.class);	//等级培训编号
		if(levTrainingList == null || levTrainingList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Level_training_Code);
			courseCode.setFomartExpress("I");		
			dao.save(courseCode);
		}
		
		List<CommonCode> trainImpPlanList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Training_implementation_plan_Code.ordinal(), CommonCode.class);	//培训拆解计划编号
		if(trainImpPlanList == null || trainImpPlanList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Training_implementation_plan_Code);
			courseCode.setFomartExpress("AIP_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> trainPlanImpList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Implementation_of_training_plan_Code.ordinal(), CommonCode.class);	//培训计划实施编号
		if(trainPlanImpList == null || trainPlanImpList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Implementation_of_training_plan_Code);
			courseCode.setFomartExpress("ATP_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
			
		List<CommonCode> trainPlanChangeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Change_of_training_plan_Code.ordinal(), CommonCode.class);	//培训计划变更编号
		if(trainPlanChangeList == null || trainPlanChangeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Change_of_training_plan_Code);
			courseCode.setFomartExpress("ACTP_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> trainImpPlanChangeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Change_of_training_implementation_plan_Code.ordinal(), CommonCode.class);	//培训拆解计划变更编号
		if(trainImpPlanChangeList == null || trainImpPlanChangeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Change_of_training_implementation_plan_Code);
			courseCode.setFomartExpress("ACIP_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> classApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Class_application_Code.ordinal(), CommonCode.class);	//班级申请编号
		if(classApplyList == null || classApplyList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Class_application_Code);
			courseCode.setFomartExpress("ATC_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> courseApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Course_application_Code.ordinal(), CommonCode.class);	//课程申请编号
		if(courseApplyList == null || courseApplyList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Course_application_Code);
			courseCode.setFomartExpress("AAC_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> examApprovalList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Examination_approval_application_Code.ordinal(), CommonCode.class);	//考试批阅申请编号
		if(examApprovalList == null || examApprovalList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Examination_approval_application_Code);
			courseCode.setFomartExpress("ACE_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> teacherApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Teaching_application_Code.ordinal(), CommonCode.class);	//讲师授课申请编号
		if(teacherApplyList == null || teacherApplyList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Teaching_application_Code);
			courseCode.setFomartExpress("LEC_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> videoApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Video_application_Code.ordinal(), CommonCode.class);	//案例视频申请编号
		if(videoApplyList == null || videoApplyList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Video_application_Code);
			courseCode.setFomartExpress("Video_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> trainSystemList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Train_system_Code.ordinal(), CommonCode.class);	//培训体系编号
		if(trainSystemList == null || trainSystemList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Train_system_Code);
			courseCode.setFomartExpress("S");
			dao.save(courseCode);
		}
		
		List<CommonCode> courseTypeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Course_type_Code.ordinal(), CommonCode.class);	//课程类别编号
		if(courseTypeList == null || courseTypeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Course_type_Code);
			courseCode.setFomartExpress("CT");
			dao.save(courseCode);
		}
	 
		
		List<CommonCode> scoreQuestionTypeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Score_question_type_Code.ordinal(), CommonCode.class);	//计分题目类别编号
		if(scoreQuestionTypeList == null || scoreQuestionTypeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Score_question_type_Code);
			courseCode.setFomartExpress("E");
			dao.save(courseCode);
		}
	 
		
		List<CommonCode> surveyQuestionTypeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Survey_question_type_Code.ordinal(), CommonCode.class);	//调查题目类别编号
		if(surveyQuestionTypeList == null || surveyQuestionTypeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Survey_question_type_Code);
			courseCode.setFomartExpress("Q");
			dao.save(courseCode);
		}
		
		List<CommonCode> paperCodeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Examination_paper_Code.ordinal(), CommonCode.class);	//试卷编号
		if(paperCodeList == null || paperCodeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Examination_paper_Code);
			courseCode.setFomartExpress("P");
			dao.save(courseCode);
		}
		
		List<CommonCode> studyGroupList = dao.findByHQL(" from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.StudyGroupCode.ordinal(), CommonCode.class);    // 学习项目编号
		if (studyGroupList == null || studyGroupList.size() == 0) {
			CommonCode studyGroupCode = new CommonCode();
			studyGroupCode.setCodeType(SystemCodeType_Enum.StudyGroupCode);
			studyGroupCode.setFomartExpress("T");
			dao.save(studyGroupCode);
		}
		
		List<CommonCode> sgroupApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.SG_application_Code.ordinal(), CommonCode.class);	//学习项目申请单编号
		if(sgroupApplyList == null || sgroupApplyList.size() == 0) {
			CommonCode  sgroupCode = new CommonCode();
			sgroupCode.setCodeType(SystemCodeType_Enum.SG_application_Code);
			sgroupCode.setFomartExpress("ASG_%tY-%tm-%td%dno%no");		
			dao.save(sgroupCode);
		}
		
		
		List<CommonCode> levelBankList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.LevelBankCode.ordinal(), CommonCode.class);	//等级认定编号
		if(levelBankList == null || levelBankList.size() == 0) {
			CommonCode  levelBankCode = new CommonCode();
			levelBankCode.setCodeType(SystemCodeType_Enum.LevelBankCode);
			levelBankCode.setFomartExpress("LVB_%tY-%tm-%td%dno%no");		
			dao.save(levelBankCode);
		}
		
		List<CommonCode> techTalentPlanList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Talent_Plan_Code.ordinal(), CommonCode.class);	//人才培训计划类别编号
		if(techTalentPlanList == null || techTalentPlanList.size() == 0) {
			CommonCode  techTalentPlanCode = new CommonCode();
			techTalentPlanCode.setCodeType(SystemCodeType_Enum.Talent_Plan_Code);
			techTalentPlanCode.setFomartExpress("ETP");		
			dao.save(techTalentPlanCode);
		}
		
		List<CommonCode> talentTrainApplicationList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.TalentTrain_application_Code.ordinal(), CommonCode.class);	//人才培训计划申请单编号
		if(talentTrainApplicationList == null || talentTrainApplicationList.size() == 0) {
			CommonCode  tapplicationCode = new CommonCode();
			tapplicationCode.setCodeType(SystemCodeType_Enum.TalentTrain_application_Code);
			tapplicationCode.setFomartExpress("TTPA_%tY-%tm-%td%dno%no");		
			dao.save(tapplicationCode);
		}
		
		List<CommonCode> applyTalentTrainCertTableList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.ApplyTalentTrainCertTable_Code.ordinal(), CommonCode.class);	//人才库证书申请单编号
		if(applyTalentTrainCertTableList == null || applyTalentTrainCertTableList.size() == 0) {
			CommonCode  ATTCode = new CommonCode();
			ATTCode.setCodeType(SystemCodeType_Enum.ApplyTalentTrainCertTable_Code);
			ATTCode.setFomartExpress("ATTC_%tY-%tm-%td%dno%no");		
			dao.save(ATTCode);
		}

		// 个人需求申请编码
		List<CommonCode> trainApplicationList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.Train_application_Code.ordinal(), CommonCode.class);
		if(trainApplicationList == null || trainApplicationList.size() == 0) {
			CommonCode trainApplicationCode = new CommonCode();
			trainApplicationCode.setCodeType(SystemCodeType_Enum.Train_application_Code);
			trainApplicationCode.setFomartExpress("PS");
			dao.save(trainApplicationCode);
		}

		// 讲师级别晋升申请编码
		List<CommonCode> applyLecturerLevelPromoteList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.ApplyLecturerLevelPromote_Code.ordinal(), CommonCode.class);
		if (applyLecturerLevelPromoteList == null || applyLecturerLevelPromoteList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.ApplyLecturerLevelPromote_Code);
			applyLecturerLevelPromoteCode.setFomartExpress("ALLP_%tY-%tm-%td%dno%no");
			dao.save(applyLecturerLevelPromoteCode);
		}
		
		  /*讲师专业类型编号*/
		List<CommonCode> LecturerProfessionalTypeList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.Lecturer_Professional_Type_Code.ordinal(), CommonCode.class);
		if (LecturerProfessionalTypeList == null || LecturerProfessionalTypeList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.Lecturer_Professional_Type_Code);
			applyLecturerLevelPromoteCode.setFomartExpress("LP");
			dao.save(applyLecturerLevelPromoteCode);
		}
		
		/*讲师级别编号*/
		List<CommonCode> LecturerLevelList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.Lecturer_Level_Code.ordinal(), CommonCode.class);
		if (LecturerLevelList == null || LecturerLevelList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.Lecturer_Level_Code);
			applyLecturerLevelPromoteCode.setFomartExpress("LL");
			dao.save(applyLecturerLevelPromoteCode);
		}

		/*积分编码*/
		List<CommonCode> creditPointCodeList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.CreditPointCode.ordinal(), CommonCode.class);
		if (creditPointCodeList == null || creditPointCodeList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.CreditPointCode);
			applyLecturerLevelPromoteCode.setFomartExpress("CP");
			dao.save(applyLecturerLevelPromoteCode);
		}

		/*积分商品编码*/
		List<CommonCode> creditGoodsCodeList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.CreditGoodsCode.ordinal(), CommonCode.class);
		if (creditGoodsCodeList == null || creditGoodsCodeList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.CreditGoodsCode);
			applyLecturerLevelPromoteCode.setFomartExpress("CG");
			dao.save(applyLecturerLevelPromoteCode);
		}
		
		/*PK练习房间编码*/
		List<CommonCode> matchRoomCodeList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.MatchRoomCode.ordinal(), CommonCode.class);
		if (matchRoomCodeList == null || matchRoomCodeList.size() == 0) {
			CommonCode applyLecturerLevelPromoteCode = new CommonCode();
			applyLecturerLevelPromoteCode.setCodeType(SystemCodeType_Enum.MatchRoomCode);
			applyLecturerLevelPromoteCode.setFomartExpress("R");
			dao.save(applyLecturerLevelPromoteCode);
		}

		
		/*竞赛编码*/
		List<CommonCode> competitionCodeList = dao.findByHQL(" from CommonCode as Q where Q.codeType = " + SystemCodeType_Enum.CompetitionCode.ordinal(), CommonCode.class);
		if (competitionCodeList == null || competitionCodeList.size() == 0) {
			CommonCode competitionCode = new CommonCode();
			competitionCode.setCodeType(SystemCodeType_Enum.CompetitionCode);
			competitionCode.setFomartExpress("CPS");
			dao.save(competitionCode);
		}

	}
	

	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public AuthorityGroup init() {
		// TODO Auto-generated method stub
		initSystemCode();
		
		//在消息队列中处理数据升级的问题
		dao.getMqSend().send(SystemUpdateMessageReceiver.systemUpdateMessageReceiver, "systemUpdateMessageReceiver", new HashMap<>());
		
		List<Course> oCourseList = dao.findByHQL(  "  from Course as Q where Q.code is null", Course.class);//最大编号自加1		
		 int i=0;
		for(Course iter : oCourseList)
		{
			iter.setCode("C"  + String.valueOf(++i));
		}
		
		List<Course> oAllCourseList = dao.findByHQL(  "  from Course as E ", Course.class);		
		for(Course iter : oAllCourseList)
		{
			List<CourseTaskBase> takBases	 = iter.getCourseTaskBaseList();
			 for(int k = takBases.size() -1 ; k>= 0 ; k-- ) {
				 CourseTaskBase base = takBases.get(k);
				 if(base == null) {
					 takBases.remove(base);
				 }
			 }
			 dao.update(iter);
		}
		
		
		List<Examination> oExaminationList = dao.findByHQL(  "  from Examination as Q where Q.code is null", Examination.class);//最大编号自加1		
		 i=0;
		for(Examination iter : oExaminationList)
		{
			iter.setCode("E"  + String.valueOf(++i));
		}
		
		List<Questionnaire> oQuestionnaireList = dao.findByHQL(  "  from Questionnaire as Q where Q.code is null", Questionnaire.class);//最大编号自加1		
		 i=0;
		for(Questionnaire iter : oQuestionnaireList)
		{
			iter.setCode("Q"  + String.valueOf(++i));
		}
		
		List<TrainClass> oTrainClassList = dao.findByHQL(  "  from TrainClass as Q where Q.code is null", TrainClass.class);//最大编号自加1		
		 i=0;
		for(TrainClass iter : oTrainClassList)
		{
			iter.setCode("T"  + String.valueOf(++i));
		}
		
		List<ExaminationPaper> oPaperList = dao.findByHQL(  "  from ExaminationPaper as Q where Q.code is null", ExaminationPaper.class);//最大编号自加1		
		i=0;
		for(ExaminationPaper iter : oPaperList)
		{
			iter.setCode("P"  + String.valueOf(++i));
		}
		
		List<FillQuestion> oList =	dao.findByHQL("from FillQuestion as F where F.showRefCode is not null and F.showRefCode != \'\'", FillQuestion.class);

		for(FillQuestion iter : oList)
		{
			if(!iter.getShowRefCode().isEmpty())
			{
				ShowRefItem item = new ShowRefItem();
				item.setShowRefCode(iter.getShowRefCode());
				item.setShowRefValue(iter.getShowRefValue());
				iter.getShowRefItemList().add(item);
				iter.setShowRefCode(null);
				iter.setShowRefValue(null);

				dao.save(item);
				dao.update(iter);
			}
		}
		
		initType();

		initTableWF();

		//获取题目最大编号
		GlobleCodeMsg.getInstance().setRedisStringUtil(this.redisStringUtil);

		List<TrainBasic> oTrainBasicList =	 dao.findByHQL("from TrainBasic as T where T.commonName is null", TrainBasic.class);

		for(TrainBasic iter : oTrainBasicList)
		{
			 iter.setCommonName( iter.getName());
		}
		GlobleCodeMsg.getInstance().initMaxCode();
		GlobleCodeMsg.getInstance().initMaxCourseCode();
		GlobleCodeMsg.getInstance().initMaxExaminationCode();
		GlobleCodeMsg.getInstance().initMaxQuestionnaireCode();
		GlobleCodeMsg.getInstance().initMaxTrainClassCode();
		GlobleCodeMsg.getInstance().initMaxApplyTableCount();
		GlobleCodeMsg.getInstance().initMaxTeacherCount();
		GlobleCodeMsg.getInstance().initMaxTrainPlanCount( );
		GlobleCodeMsg.getInstance().initMaxPaperCode();

		AuthorityGroup oGroup = new AuthorityGroup();
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_40");//培训学习
			oItem1.setCode("2001_OTSmgr_18");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("4000_40");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_75");//学习中心
			oItem1.setCode("2001_OTSmgr_19");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("3000_75");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			/*		AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_76");//我的待办
			oItem1.setCode("2001_OTSmgr_20");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("3000_76");
			oGroup.getChildAuthorityItemList().add(oItem1);*/
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_77");//我的学习
			oItem1.setCode("2001_OTSmgr_21");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("3000_77");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_80");//课程中心
			oItem1.setCode("2001_OTSmgr_26");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_80");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_81");//班级中心
			oItem1.setCode("2001_OTSmgr_27");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_81");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0512");//考试中心
			oItem1.setCode("2001_OTSmgr_Exam_Center");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0512");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_82");//我的申请
			oItem1.setCode("2001_OTSmgr_28");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_82");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_78");//班级
			oItem1.setCode("2001_OTSmgr_22");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_78");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_30");//课程
			oItem1.setCode("2001_OTSmgr_23");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_30");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_00");//问卷
			oItem1.setCode("2001_OTSmgr_24");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_00");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_79");//考试
			oItem1.setCode("2001_OTSmgr_25");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_79");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_207");//历史信息统计
			oItem1.setCode("2001_OTSmgr_HistoricalInfor");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_207");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("_Train_reuqest_submit");//个人需求上报
			oItem1.setCode("_Train_reuqest_submit");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("_Train_reuqest_submit");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_45");//资源库
			oItem1.setCode("4000_45");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_45_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_46");//课件库
			oItem1.setCode("4000_46");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_46_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}



		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_47");//视频库
			oItem1.setCode("4000_47");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_47_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_48");//图书库
			oItem1.setCode("4000_48");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_48_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}


		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_49");//考试成绩报表查看
			oItem1.setCode("4000_49");
			oItem1.setHasBasicDataRange(true);
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_49_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_50");//课程学习报表
			oItem1.setCode("4000_50");
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setPageName("4000_50_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_51");//考试
			oItem1.setCode("4000_51");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_51_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_3");//培训管理
			oItem1.setCode("2001_OTSmgr_29");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_3");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_83");//考试管理
			oItem1.setCode("2001_OTSmgr_30");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_83_1");//设置考试权限
			oItem1.setCode("2001_OTSmgr_30_1");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("3000_83_1");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_84");//创建考试
			oItem1.setCode("2001_OTSmgr_31");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_85");//管理考试
			oItem1.setCode("2001_OTSmgr_32");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0232");//结案考试
			oItem1.setCode("Examination_closed");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0233");//取消结案考试
			oItem1.setCode("Examination_open");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		 
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_87");//删除考试
			oItem1.setCode("2001_OTSmgr_34");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
	/*	{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_156");//复制考试
			oItem1.setCode("2001_OTSmgr_copy_exam");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_83");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_88");//课程管理
			oItem1.setCode("2001_OTSmgr_35");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_89");//创建课程
			oItem1.setCode("2001_OTSmgr_36");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_90");//管理课程
			oItem1.setCode("2001_OTSmgr_37");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0234");//结案课程
			oItem1.setCode("Course_closed");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0235");//取消结案课程
			oItem1.setCode("Course_open");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_90_1");//设置课程管理员
			oItem1.setCode("2001_OTSmgr_37_1");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_91");//发布课程
			oItem1.setCode("2001_OTSmgr_38");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_92");//删除课程
			oItem1.setCode("2001_OTSmgr_39");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_157");//复制课程
			oItem1.setCode("2001_OTSmgr_copy_course");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_88");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_93");//班级管理
			oItem1.setCode("2001_OTSmgr_40");
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_94");//创建班级
			oItem1.setCode("2001_OTSmgr_41");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_95");//管理班级
			oItem1.setCode("2001_OTSmgr_42");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0236");//结案班级
			oItem1.setCode("Class_closed");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0237");//取消结案班级
			oItem1.setCode("Class_open");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
	/*	{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_159");//发布班级
			oItem1.setCode("2001_OTSmgr_PublishCourse");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_96");//删除班级
			oItem1.setCode("2001_OTSmgr_43");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_93");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_97");//培训资源
			oItem1.setCode("2001_OTSmgr_44");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_98");//添加计分题目
			oItem1.setCode("2001_OTSmgr_45");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_99");//修改计分题目
			oItem1.setCode("2001_OTSmgr_46");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_100");//删除计分题目
			oItem1.setCode("2001_OTSmgr_47");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_183");//添加调查题目
			oItem1.setCode("2001_OTSmgr_AddSurveyQuestion");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_184");//修改调查题目
			oItem1.setCode("2001_OTSmgr_EditSurveyQuestion");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_185");//删除调查题目
			oItem1.setCode("2001_OTSmgr_DelSurveyQuestion");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
		/*	AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_101");//添加课件
			oItem1.setCode("2001_OTSmgr_48");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);*/
		}
		{
		/*	AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_102");//修改课件
			oItem1.setCode("2001_OTSmgr_49");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);*/
		}
		{
			/*AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_103");//删除课件
			oItem1.setCode("2001_OTSmgr_50");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);*/
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_104");//添加讲师
			oItem1.setCode("2001_OTSmgr_51");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_105");//修改讲师
			oItem1.setCode("2001_OTSmgr_52");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_106");//	删除讲师
			oItem1.setCode("2001_OTSmgr_53");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_186");//导入讲师
			oItem1.setCode("2001_OTSmgr_Import_teacher");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_187");//	导出讲师
			oItem1.setCode("2001_OTSmgr_Export_teacher");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_107");//添加培训机构
			oItem1.setCode("2001_OTSmgr_54");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_108");//	修改培训机构
			oItem1.setCode("2001_OTSmgr_55");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_109");//	删除培训机构
			oItem1.setCode("2001_OTSmgr_56");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_110");//	添加培训场地
			oItem1.setCode("2001_OTSmgr_57");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_111");//	修改培训场地
			oItem1.setCode("2001_OTSmgr_58");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_112");//	删除培训场地
			oItem1.setCode("2001_OTSmgr_59");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}	
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_118");//	类别管理
			oItem1.setCode("2001_OTSmgr_65");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_118");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_127");//	添加类别
			oItem1.setCode("2001_OTSmgr_67");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_118");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_128");//	编辑类别
			oItem1.setCode("2001_OTSmgr_68");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_118");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_129");//	删除类别
			oItem1.setCode("2001_OTSmgr_69");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_118");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_119");//	问卷管理
			oItem1.setCode("2001_OTSmgr_66");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}




		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_130");//	创建问卷
			oItem1.setCode("2001_OTSmgr_70");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_131");//	管理问卷
			oItem1.setCode("2001_OTSmgr_71");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0238");//	结案问卷
			oItem1.setCode("Questionnaire_closed");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0239");//	取消结案问卷
			oItem1.setCode("Questionnaire_open");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_132");//	预览问卷
			oItem1.setCode("2001_OTSmgr_72");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_133");//	发布问卷
			oItem1.setCode("2001_OTSmgr_73");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_134");//	删除问卷
			oItem1.setCode("2001_OTSmgr_74");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_160");//	授课记录查询
			oItem1.setCode("2001_OTSmgr_lecture_record");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_160");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_161");//	讲师授课申请
			oItem1.setCode("2001_OTSmgr_lecture_course_apply");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_161");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_166");//	制定讲师授课申请单
			oItem1.setCode("2001_OTSmgr_lecture_course_apply_form");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_161");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_162");//	讲师授课列表
			oItem1.setCode("2001_OTSmgr_lecture_course_activelist");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_162");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_163");//	案例视频申请
			oItem1.setCode("2001_OTSmgr_case_video_apply");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_163");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_167");//	制定案例视频申请单
			oItem1.setCode("2001_OTSmgr_case_video_apply_form");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_163");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_164");//	案例视频申请生效列表
			oItem1.setCode("2001_OTSmgr_case_video_activelist");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_164");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		
		
		
		
		
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3001_001_look");//	类别管理
			oItem1.setCode("3001_001_look");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3001_001");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3001_001_add");//	添加类别
			oItem1.setCode("3001_001_add");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3001_001");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3001_001_edit");//	编辑类别
			oItem1.setCode("3001_001_edit");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3001_001");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3001_001_dell");//	删除类别
			oItem1.setCode("3001_001_dell");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3001_001");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		
		
		
		
		
		
		
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_135");//	培训目标
			oItem1.setCode(TrainAuthorityCode._Train_Goal.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_135");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_136");//	培训目标
			oItem1.setCode(TrainAuthorityCode._Train_Goal_ADD.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_135");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_137");//	培训目标
			oItem1.setCode(TrainAuthorityCode._Train_Goal_EDIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_135");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_138");//	培训目标
			oItem1.setCode(TrainAuthorityCode._Train_Goal_DEL.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_135");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_173");//	培训资源计分题库导入
			oItem1.setCode(TrainAuthorityCode._Train_Resource_SOCRE_IMPORT_QUESITON.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_174");//	培训资源计分题库导出
			oItem1.setCode(TrainAuthorityCode._Train_Resource_SOCRE_EXPORT_QUESITON.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_175");//	培训资源调查题库导入
			oItem1.setCode(TrainAuthorityCode._Train_Resource_INQUIRE_IMPORT_QUESITON.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_176");//	培训资源调查题库导出
			oItem1.setCode(TrainAuthorityCode._Train_Resource_INQUIRE_EXPORT_QUESITON.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_97");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_45_1");//资源库添加类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Resource_ADD_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_45_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_45_2");//资源库编辑类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Resource_EDIT_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_45_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_45_3");//资源库删除类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Resource_DEL_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_45_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_45_4");//资源库设置管理员
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Resource_SET_ADMINISTRATOR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_45_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_46_1");//课件库添加类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Courseware_ADD_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_46_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_46_2");//课件库编辑类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Courseware_EDIT_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_46_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_46_3");//课件库删除类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Courseware_DEL_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_46_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_46_4");//课件库设置管理员
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Courseware_SET_ADMINISTRATOR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_46_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_47_1");//视频库添加类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Video_ADD_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_47_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_47_2");//视频库编辑类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Video_EDIT_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_47_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_47_3");//视频库删除类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Video_DEL_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_47_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_47_4");//视频库设置管理员
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_Video_SET_ADMINISTRATOR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_47_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_48_1");//图书库添加类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_LIB_ADD_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_48_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_48_2");//图书库编辑类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_LIB_EDIT_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_48_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_48_3");//图书库删除类别
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_LIB_DEL_TYPE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_48_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("4000_48_4");//图书库设置管理员
			oItem1.setCode(TrainAuthorityCode._Train_Knowledge_LIB_SET_ADMINISTRATOR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("4000_48_page");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		

		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_139");//	
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_PLAN.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_139");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_140");//	制定培训计划申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_PLAN_INIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_139");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("auto_1978");//	
			oItem1.setCode(TrainAuthorityCode._Train_PLANList.toString());
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setPageName("auto_1978");
			oItem1.setRemark(LangHelper.getMessage("x_0261"));
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("z_0179");//	
			oItem1.setCode(TrainAuthorityCode._Train_IMPLEMENT_PLANList.toString());
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setPageName("z_0179");
			oItem1.setRemark(LangHelper.getMessage("x_0262"));
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //培训实施计划申请单
			oItem1.setDesc("");
			oItem1.setName("z_0116");//	
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_IMPLEMENT_PLAN.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0116");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0117");//	制定培训实施计划申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_IMPLEMENT_PLAN_INIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0116");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1971");//	
			oItem1.setCode(TrainAuthorityCode._SCOREANALYZE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1971");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1972");//	
			oItem1.setCode(TrainAuthorityCode._SCOREANALYZE2.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1972");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1968");//	
			oItem1.setCode(TrainAuthorityCode._Train_PLAN_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1968");
			oItem1.setHasBasicDataRange(true);
			
			oItem1.setRemark(LangHelper.getMessage("x_0261"));

			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //计划实施报表
			oItem1.setDesc("");
			oItem1.setName("z_0184");//	
			oItem1.setCode(TrainAuthorityCode._IMP_PLAN_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0184");
			oItem1.setHasBasicDataRange(true);
			oItem1.setRemark(LangHelper.getMessage("x_0262"));
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //培训计划变更申请单
			oItem1.setDesc("");
			oItem1.setName("z_0185");//	
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_CHANGE_PLAN.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0185");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0186");//	制定培训计划变更申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_CHANGE_PLAN_INIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0185");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //培训实施计划变更申请单
			oItem1.setDesc("");
			oItem1.setName("z_0192");//	
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_CHANGE_IMP_PLAN.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0192");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0193");//	制定培训实施计划变更申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_CHANGE_IMP_PLAN_INIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0192");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1969");//	
			oItem1.setCode(TrainAuthorityCode._Train_PLAN_WARN_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1969");
			oItem1.setHasBasicDataRange(true);
			oItem1.setRemark(LangHelper.getMessage("x_0261"));
			
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1970");//	
			oItem1.setCode(TrainAuthorityCode._Study_History_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setPageName("auto_1970");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1973");//	
			oItem1.setCode(TrainAuthorityCode._Train_ComparaStatistic_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1973");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1984");//	
			oItem1.setCode(TrainAuthorityCode._Train_PaperAnalyze_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1984");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1985");//	
			oItem1.setCode(TrainAuthorityCode._Train_SummaryStatistic_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1985");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_2770");//	
			oItem1.setCode(TrainAuthorityCode._Train_SummaryClassTimeStatistic_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_2770");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_181");//培训计划实施申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_PLAN_ACTIVE.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_181");
			
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_182");//	制定培训计划实施申请单
			oItem1.setCode(TrainAuthorityCode._Train_APPLY_PLAN_ACTIVE_INIT.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_181");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}	
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1980");//	
			oItem1.setCode(TrainAuthorityFromCode._Apply_Class.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1980");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1981");//	
			oItem1.setCode(TrainAuthorityFromCode._Apply_Course.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1981");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1986");//	
			oItem1.setCode(TrainAuthorityFromCode._Apply_Exam.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1986");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		/*{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_1983");//	
			oItem1.setCode(TrainAuthorityFromCode._Apply_Lecture.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_1983");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("auto_2094");
			oItem1.setCode(TrainAuthorityCode._Train_PAPER_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("auto_2094");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0012");
			oItem1.setCode(TrainAuthorityCode._Train_PRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0012");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0013");
			oItem1.setCode(TrainAuthorityCode._Train_MYPRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0013");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0008");
			oItem1.setCode(TrainAuthorityCode._Train_PANORAMICPRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0008");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0009");
			oItem1.setCode(TrainAuthorityCode._Train_MYPANORAMICPRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0009");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0012");
			oItem1.setCode(TrainAuthorityCode._Safety_Qualification_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0012");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0013");
			oItem1.setCode(TrainAuthorityCode._Safety_Personnel_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0013");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0014");
			oItem1.setCode(TrainAuthorityCode._Safety_Qualification_Report_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("simtraintask");
			oItem1.setCode(TrainAuthorityCode._Train_SIMPRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("simtraintask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("panoTrainTask");
			oItem1.setCode(TrainAuthorityCode._Train_PANOPRACTICE_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("panoTrainTask");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask");
			oItem1.setCode(TrainAuthorityCode._Train_SYSTEM_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setHasBasicDataRange(true);
			oItem1.setRemark(LangHelper.getMessage("x_0263"));
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_1");
			oItem1.setCode("_Train_SYSTEM_MGR_1");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_2");
			oItem1.setCode("_Train_SYSTEM_MGR_2");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_3");
			oItem1.setCode("_Train_SYSTEM_MGR_3");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_4");
			oItem1.setCode("_Train_SYSTEM_MGR_4");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_5");
			oItem1.setCode("_Train_SYSTEM_MGR_5");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainsystemtask_6");
			oItem1.setCode("_Train_SYSTEM_MGR_6");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainsystemtask");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014");
			oItem1.setCode(TrainAuthorityCode._Train_INDUCTION_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oItem1.setHasBasicDataRange(true);
			oItem1.setRemark(LangHelper.getMessage("x_0264"));
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_1");
			oItem1.setCode("l_0014_1");
			oItem1.setOwner(oGroup);
	
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_2");
			oItem1.setCode("l_0014_2");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_3");
			oItem1.setCode("l_0014_3");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_4");
			oItem1.setCode("l_0014_4");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_5");
			oItem1.setCode("l_0014_5");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0014_6");
			oItem1.setCode("l_0014_6");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0014");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("l_0017");
			oItem1.setCode(TrainAuthorityCode._Train_TrainSystem_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("l_0017");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("trainRecordsReport");
			oItem1.setCode(TrainAuthorityCode._Train_TrainRecords_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainRecordsReport");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("mistakeFeedback");
			oItem1.setCode(TrainAuthorityCode._Train_mistakeFeedback_nomal_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("mistakeFeedback");
			oItem1.setHasBasicDataRange(false);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			//错题分析总览
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("mistakeFeedbackAdmin");
			oItem1.setCode(TrainAuthorityCode._Train_mistakeFeedback_admin_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("mistakeFeedbackAdmin");
			oItem1.setHasBasicDataRange(false);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();//培训需求报表
			oItem1.setDesc("");
			oItem1.setName("_Train_reuqest_MGR");
			oItem1.setCode(TrainAuthorityCode._Train_reuqest_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("_Train_reuqest_MGR");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//培训评估报表
			oItem1.setDesc("");
			oItem1.setName("z_0504");
			oItem1.setCode(TrainAuthorityCode._Train_Comment_REPORT_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0504");
//			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//OTS培训统计报表
			oItem1.setDesc("");
			oItem1.setName("z_0520");
			oItem1.setCode(TrainAuthorityCode._OTS_Training_Statistics_Report_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0520");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //培训项目管理
			oItem1.setDesc("");
			oItem1.setName("trainProjectManage");//	
			oItem1.setCode(TrainAuthorityCode._Train_project_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("trainProjectManage");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目中心
			oItem1.setDesc("");
			oItem1.setName("z_0561");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProjectCenter.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0561");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//我的学习项目
			oItem1.setDesc("");
			oItem1.setName("z_0562");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_MyStudyProject.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0562");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目管理
			oItem1.setDesc("");
			oItem1.setName("z_0563");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板管理
			oItem1.setDesc("");
			oItem1.setName("z_0564");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Temp_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0564");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板-创建学习项目
			oItem1.setDesc("");
			oItem1.setName("z_0565");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Create_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板-管理学习项目
			oItem1.setDesc("");
			oItem1.setName("z_0566");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Detail_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板-学习项目结案
			oItem1.setDesc("");
			oItem1.setName("z_0567");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Close_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板-学习项目取消结案
			oItem1.setDesc("");
			oItem1.setName("z_0568");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Open_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();//学习项目模板-学习项目删除
			oItem1.setDesc("");
			oItem1.setName("z_0569");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_StudyProject_Delete_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0563");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_0603");//	
			oItem1.setCode(TrainAuthorityFromCode._Apply_Sgroup.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0603");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才技能培训中心
			oItem1.setDesc("");
			oItem1.setName("z_0610");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_skill_talent_training_Center.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0610");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();    // 申请人才技能培训
			oItem1.setDesc("");
			oItem1.setName("z_0626");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Apply_talent_training_Center.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0610");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 我的人才技能培训
			oItem1.setDesc("");
			oItem1.setName("z_0611");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_my_skill_talent_training.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0611");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem34 = new AuthorityItem();//人才库
			oItem34.setName("3000_177");
			oItem34.setDesc("TalentMgr");
			oItem34.setCode(TrainAuthorityCode._OTSmgr_TalentPool_Manage.toString());
			oItem34.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem34);
		}
		{
			AuthorityItem oItem35 = new AuthorityItem();//添加人才库
			oItem35.setName("3000_178");
			oItem35.setDesc("AddTalent");
			oItem35.setCode(TrainAuthorityCode._OTSmgr_TalentPool_Add.toString());
			oItem35.setPageName("3000_177");	
			oGroup.getChildAuthorityItemList().add(oItem35);
		}
		{
			AuthorityItem oItem36 = new AuthorityItem();//编辑人才库
			oItem36.setName("3000_179");
			oItem36.setDesc("EditTalent");
			oItem36.setCode(TrainAuthorityCode._OTSmgr_TalentPool_Edit.toString());
			oItem36.setPageName("3000_177");	
			oGroup.getChildAuthorityItemList().add(oItem36);	
		}
		{
			AuthorityItem oItem37 = new AuthorityItem();//删除人才库
			oItem37.setName("3000_180");
			oItem37.setDesc("DeleteTalent");
			oItem37.setCode(TrainAuthorityCode._OTSmgr_TalentPool_Delete.toString());
			oItem37.setPageName("3000_177");	
			oGroup.getChildAuthorityItemList().add(oItem37);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才规划列表
			oItem1.setDesc("");
			oItem1.setName("z_0633");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_View_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oItem1.setHasBasicDataRange(true);
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 创建人才培训计划
			oItem1.setDesc("");
			oItem1.setName("x_0070");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Create_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才培训计划管理
			oItem1.setDesc("");
			oItem1.setName("x_0071");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Detail_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才培训计划结案
			oItem1.setDesc("");
			oItem1.setName("x_0072");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Close_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才培训计划取消结案
			oItem1.setDesc("");
			oItem1.setName("x_0073");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Open_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 人才培训计划删除
			oItem1.setDesc("");
			oItem1.setName("x_0074");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Delete_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_177");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
//			AuthorityItem oItem1 = new AuthorityItem();		//添加等级认定题目
//			oItem1.setDesc("");
//			oItem1.setName("z_0616");
//			oItem1.setCode(TrainAuthorityCode._levelBank_add_question.toString());
//			oItem1.setOwner(oGroup);
//			oItem1.setPageName("3000_97");
//			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
//			AuthorityItem oItem1 = new AuthorityItem();		//编辑等级认定题目
//			oItem1.setDesc("");
//			oItem1.setName("z_0617");
//			oItem1.setCode(TrainAuthorityCode._levelBank_edit_question.toString());
//			oItem1.setOwner(oGroup);
//			oItem1.setPageName("3000_97");
//			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
//			AuthorityItem oItem1 = new AuthorityItem();		//删除等级认定题目
//			oItem1.setDesc("");
//			oItem1.setName("z_0618");
//			oItem1.setCode(TrainAuthorityCode._levelBank_delete_question.toString());
//			oItem1.setOwner(oGroup);
//			oItem1.setPageName("3000_97");
//			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
//			AuthorityItem oItem1 = new AuthorityItem();		//等级认定题库题目导入
//			oItem1.setDesc("");
//			oItem1.setName("z_0619");
//			oItem1.setCode(TrainAuthorityCode._levelBank_import_question.toString());
//			oItem1.setOwner(oGroup);
//			oItem1.setPageName("3000_97");
//			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
//			AuthorityItem oItem1 = new AuthorityItem();		//等级认定题库题目导出
//			oItem1.setDesc("");
//			oItem1.setName("z_0620");
//			oItem1.setCode(TrainAuthorityCode._levelBank_export_question.toString());
//			oItem1.setOwner(oGroup);
//			oItem1.setPageName("3000_97");
//			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		

		{
			AuthorityItem oItem1 = new AuthorityItem();//人才培训计划申请
			oItem1.setDesc("");
			oItem1.setName("z_0628");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrain_Form_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0628");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();//人才库证书申请表
			oItem1.setDesc("");
			oItem1.setName("z_0629");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_TalentTrainCert_Form_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0629");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();    // 讲师级别晋升申请列表
			oItem1.setDesc("");
			oItem1.setName("x_0099");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_LecturerLevelPromote_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0099");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 讲师级别晋升申请单
			oItem1.setDesc("");
			oItem1.setName("x_0102");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_LecturerLevelPromote_Form_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("ApplyLecturerLevelPromoteTable");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛申请单
			oItem1.setDesc("");
			oItem1.setName("x_0160");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Form_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("ApplyAddCompetitionTable");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛申请列表
			oItem1.setDesc("");
			oItem1.setName("x_0161");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_List.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0161");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();    // 我的积分
			oItem1.setDesc("");
			oItem1.setName("x_0116");
			oItem1.setCode(TrainAuthorityCode._Train_MyCreditPoint_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0116");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分管理(菜单栏)
			oItem1.setDesc("");
			oItem1.setName("x_0117");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0117");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 创建积分
			oItem1.setDesc("");
			oItem1.setName("x_0118");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_Create_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0118");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分管理(操作列)
			oItem1.setDesc("");
			oItem1.setName("x_0119");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_Detail_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0119");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分结案
			oItem1.setDesc("");
			oItem1.setName("x_0120");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_Close_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0120");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分取消结案
			oItem1.setDesc("");
			oItem1.setName("x_0121");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_Open_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0121");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分删除
			oItem1.setDesc("");
			oItem1.setName("x_0122");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditPoint_Delete_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0122");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分商城
			oItem1.setDesc("");
			oItem1.setName("x_0123");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditMall_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0123");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 积分商品管理
			oItem1.setDesc("");
			oItem1.setName("x_0128");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditGoods_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0128");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 添加积分商品
			oItem1.setDesc("");
			oItem1.setName("x_0129");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditGoods_Create_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0129");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 编辑积分商品
			oItem1.setDesc("");
			oItem1.setName("x_0130");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditGoods_Edit_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0130");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 删除积分商品
			oItem1.setDesc("");
			oItem1.setName("x_0131");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_CreditGoods_Delete_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0131");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛管理(菜单栏)
			oItem1.setDesc("");
			oItem1.setName("x_0147");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0147");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛中心
			oItem1.setDesc("");
			oItem1.setName("x_0148");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Center.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0148");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 我的竞赛
			oItem1.setDesc("");
			oItem1.setName("x_0149");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_MyCompetition_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0149");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 创建竞赛
			oItem1.setDesc("");
			oItem1.setName("x_0150");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Create_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0150");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛管理(操作列)
			oItem1.setDesc("");
			oItem1.setName("x_0151");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Detail_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0151");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛结案
			oItem1.setDesc("");
			oItem1.setName("x_0152");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Close_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0152");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 竞赛取消结案
			oItem1.setDesc("");
			oItem1.setName("x_0153");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Open_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0153");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 删除竞赛
			oItem1.setDesc("");
			oItem1.setName("x_0154");
			oItem1.setCode(TrainAuthorityCode._OTSmgr_Competition_Delete_MGR.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0154");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();    // 仿真任务管理
			oItem1.setDesc("");
			oItem1.setName("x_0871");
			oItem1.setCode("Sim_Task_Management_Code");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0871");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // OTS工程配置
			oItem1.setDesc("");
			oItem1.setName("x_0872");
			oItem1.setCode("OTS_Project_Configuration");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0872");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 仿真任务模板
			oItem1.setDesc("");
			oItem1.setName("x_0873");
			oItem1.setCode("Sim_Task_Template");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0873");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();    // 仿真软件管理
			oItem1.setDesc("");
			oItem1.setName("x_0874");
			oItem1.setCode("Sim_Software_Management_Code");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0874");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		oGroup.setName("3000_TrainLeaningmgr");//培训学习权限
		oGroup.setDes("");
		oGroup.setId("TrainLeaningmgrNode");

		return oGroup;
	}
	/**
	 * 初始化缓存
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void initCache() {
		
		reportServer.selQuestionFeedbackChartData(null);
		//initReport();
		if (!CommonHelper.getSystemInitial(dao, dao.getSession())) {
			this.getMediator().updateAllReports(dao.getSession());
			CommonHelper.updateSystemInitial(dao, dao.getSession());
		}
		
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void initReport(){
	    
	    List<TrainBasic> oList = dao.findByHQL(dao.getSession(), "from TrainBasic as E ", TrainBasic.class);
        
        for (TrainBasic trainBasic : oList) {
            JSONObject param = new JSONObject();
            param.put("id", trainBasic.getId());
            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(),WebReportEvent.UPDATREPORT, param);
        }
	}
	public static String TrainWFID ="TrainWFID";

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	private void initTableWF()
	{
		List<Object> tableList = new ArrayList<Object>();

		TableBasic applyCheckExaminationTable = new ApplyCheckExaminationTable();

		applyCheckExaminationTable.setPrexname("ACE");
		applyCheckExaminationTable.setShowname(ApplyCheckExaminationTable.tableName);
		applyCheckExaminationTable.setId(ApplyCheckExaminationTable.tableName);

		tableList.add(applyCheckExaminationTable); 


		TableBasic applyAddCourseTable = new ApplyAddCourseTable();

		applyAddCourseTable.setPrexname("AAC");
		applyAddCourseTable.setShowname(ApplyAddCourseTable.tableName);
		applyAddCourseTable.setId(ApplyAddCourseTable.tableName);

		tableList.add(applyAddCourseTable); 



		TableBasic applyAddTrainClass = new ApplyAddTrainClass();

		applyAddTrainClass.setPrexname("ATC");
		applyAddTrainClass.setShowname(ApplyAddTrainClass.tableName);
		applyAddTrainClass.setId(ApplyAddTrainClass.tableName);

		tableList.add(applyAddTrainClass); 



		TableBasic applyTrainPlanTable = new ApplyTrainPlanTable();

		applyTrainPlanTable.setPrexname("ATP");
		applyTrainPlanTable.setShowname(ApplyTrainPlanTable.tableName);
		applyTrainPlanTable.setId(ApplyTrainPlanTable.tableName);

		tableList.add(applyTrainPlanTable); 
		
		//培训计划更改申请单
		TableBasic applyChangePlanTable = new ApplyChangePlanTable();

		applyChangePlanTable.setPrexname("ACTP");
		applyChangePlanTable.setShowname(ApplyChangePlanTable.tableName);
		applyChangePlanTable.setId(ApplyChangePlanTable.tableName);

		tableList.add(applyChangePlanTable); 
		
		
		TableBasic applyTrainPlanActiveTable = new ApplyTrainPlanActiveTable();

		applyTrainPlanActiveTable.setPrexname("ATPA");
		applyTrainPlanActiveTable.setShowname(ApplyTrainPlanActiveTable.tableName);
		applyTrainPlanActiveTable.setId(ApplyTrainPlanActiveTable.tableName);

		tableList.add(applyTrainPlanActiveTable); 
		

		/*
	 	TableBasic applyAddClassTable = new ApplyAddClassTable();

		applyAddClassTable.prexname = "AAL";
		applyAddClassTable.setShowname(ApplyAddClassTable.tableName);
		applyAddClassTable.setId(ApplyAddClassTable.tableName);

		tableList.add(applyAddClassTable); 
*/

		TableBasic applyLECTable = new ApplyLECTable();

		applyLECTable.setPrexname("LEC");
		applyLECTable.setShowname(ApplyLECTable.tableName);
		applyLECTable.setId(ApplyLECTable.tableName);

		tableList.add(applyLECTable); 
		
		TableBasic applyVideoTable = new ApplyVideoTable();

		applyVideoTable.setPrexname("Video");
		applyVideoTable.setShowname(ApplyVideoTable.tableName);
		applyVideoTable.setId(ApplyVideoTable.tableName);

		tableList.add(applyVideoTable); 
		
		//培训实施计划申请单
		TableBasic applyImplementPlanTable = new ApplyImplementPlanTable();

		applyImplementPlanTable.setPrexname("AIP");
		applyImplementPlanTable.setShowname(ApplyImplementPlanTable.tableName);
		applyImplementPlanTable.setId(ApplyImplementPlanTable.tableName);

		tableList.add(applyImplementPlanTable); 

		//培训实施计划变更申请单
		TableBasic applyChangeImpPlanTable = new ApplyChangeImpPlanTable();

		applyChangeImpPlanTable.setPrexname("ACIP");
		applyChangeImpPlanTable.setShowname(ApplyChangeImpPlanTable.tableName);
		applyChangeImpPlanTable.setId(ApplyChangeImpPlanTable.tableName);

		tableList.add(applyChangeImpPlanTable); 
		
		//个人培训需求申请
		TableBasic applyTrainRequestTable = new ApplyTrainRequestTable();

		applyTrainRequestTable.setPrexname("ATRT");
		applyTrainRequestTable.setShowname(ApplyTrainRequestTable.tableName);
		applyTrainRequestTable.setId(ApplyTrainRequestTable.tableName);

		tableList.add(applyTrainRequestTable); 

		
		// 学习项目申请
		TableBasic applySGTable = new ApplyAddSGroupTable();
		applySGTable.setPrexname("ASG");
		applySGTable.setShowname(ApplyAddSGroupTable.tableName);
		applySGTable.setId(ApplyAddSGroupTable.tableName);
		tableList.add(applySGTable);

		// 人才培训计划申请
		TableBasic applyTalentTrainTable = new ApplyAddTalentTrainTable();
		applyTalentTrainTable.setPrexname("ATT");
		applyTalentTrainTable.setShowname(ApplyAddTalentTrainTable.tableName);
		applyTalentTrainTable.setId(ApplyAddTalentTrainTable.tableName);
		tableList.add(applyTalentTrainTable);
		

		// 人才库证书申请
		TableBasic applyTalentTrainCertTable = new ApplyTalentTrainCertTable();
		applyTalentTrainCertTable.setPrexname("ATTC");
		applyTalentTrainCertTable.setShowname(ApplyTalentTrainCertTable.tableName);
		applyTalentTrainCertTable.setId(ApplyTalentTrainCertTable.tableName);
		tableList.add(applyTalentTrainCertTable);

		// 讲师级别晋升申请
		TableBasic applyLecturerLevelPromoteTable = new ApplyLecturerLevelPromoteTable();
		applyLecturerLevelPromoteTable.setPrexname("ALLP");
		applyLecturerLevelPromoteTable.setShowname(ApplyLecturerLevelPromoteTable.tableName);
		applyLecturerLevelPromoteTable.setId(ApplyLecturerLevelPromoteTable.tableName);
		tableList.add(applyLecturerLevelPromoteTable);

		// 竞赛申请
		TableBasic applyAddCompetitionTable = new ApplyAddCompetitionTable();
		applyAddCompetitionTable.setPrexname("ACP");
		applyAddCompetitionTable.setShowname(ApplyAddCompetitionTable.tableName);
		applyAddCompetitionTable.setId(ApplyAddCompetitionTable.tableName);
		tableList.add(applyAddCompetitionTable);
		
		this.mediator.initWF(TrainWFID, "auto_1987", tableList);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	private void initType() {
		ArrayList<String> oList = new ArrayList<String>();
		oList.add(commonTree_ClassID);
		oList.add(commonTree_CourseID);
		oList.add(commonTree_ExamID);
		oList.add(commonTree_QuestionID);
		oList.add(commonTree_ExamQuestionID);
		oList.add(commonTree_CourseFileID);

		oList.add(commonTree_KG_Resorce_ID);
		oList.add(commonTree_KG_CourseID);
		oList.add(commonTree_KG_VideoID);
		oList.add(commonTree_KG_IMGID);

		oList.add(ExamQuestionTypeGID);
		oList.add(QuestionnaireTypeID);
		oList.add(PaperTypeID);
		oList.add(TrainPlanTypeID);
        oList.add(Train_SystemType_IMGID);
 	    oList.add(InductionTrainID);
 	    oList.add(StudyGroupID);
		oList.add(LevelBankID);
		oList.add(TechTalentPlanID);
		oList.add(PersonalSuggestionId);
		oList.add(CreditGoodsId);
		oList.add(CompetitionId);
		
 	    HttpServletRequest request = TokenUtil.getRequest();
		for (int i = 0; i < oList.size(); ++i) {
			if (null == commTreeDao.findById(oList.get(i))) {
				CommTree oTree =  new CommTree();

				if(oList.get(i).equals(commonTree_KG_Resorce_ID)||
						oList.get(i).equals(commonTree_KG_CourseID)||
						oList.get(i).equals(commonTree_KG_VideoID)||
						oList.get(i).equals(commonTree_KG_IMGID))
				{
					oTree = new ResourceNode();
				}
				if(oList.get(i).equals(Train_SystemType_IMGID) )
				{
					oTree = new TrainSystemNode();
				}else if(oList.get(i).equals(InductionTrainID) ) {
					oTree = new InductSystemNode();
				} else if (oList.get(i).equals(StudyGroupID)) {
					oTree = new StudyGroupNode();
				} else if (oList.get(i).equals(TechTalentPlanID)) {
					oTree = new TechTalentPlanNode();
				} else if (oList.get(i).equals(PersonalSuggestionId)) {
					oTree = new PersonalSuggestionNode();
				} else if (oList.get(i).equals(CreditGoodsId)) {
					oTree = new CreditGoodsNode();
				} else if (oList.get(i).equals(CompetitionId)) {
					oTree = new CompProcessNode();
				}
				oTree.setCode("Root");
				oTree.setId(oList.get(i));
				oTree.setName("Root");
				// oTree.setName( LangHelper.getMessage(request, "0000_root"));
				commTreeDao.save(oTree);

			}
		}
	}

	@SuppressWarnings("deprecation")
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addQuestionnaire(HttpServletRequest request, MultipartFile fromFile) {
		// TODO Auto-generated method stub
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from Questionnaire as E where E.name = \'" + request.getParameter("name") + "\' and E.isPart = 0").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0741"));
			}
		}
		Questionnaire questionnaire = new Questionnaire();
		questionnaire.setId(UUID.randomUUID().toString());
		questionnaire.setCode(GlobleCodeMsg.getInstance().getMaxQuestionnaireStr(dao,dao.getSession()));
		
		questionnaire.setName(request.getParameter("name"));

		questionnaire.setRemark(request.getParameter("remark"));

		if(request.getParameter("isAnonymous") != null)
		{
			questionnaire.setIsAnonymous(request.getParameter("isAnonymous").equals("1"));
		}
		if (GlobalInfo.getUserInfo() == null) {
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1727")+"");
		}
		questionnaire.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));
		questionnaire.setType(commTreeDao.findById((String) request.getParameter("typeid")));

		if (request.getParameter("starttime") != null) {
			try {
				questionnaire.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
				
			} catch (ParseException e1) {
				// TODO Auto-generated catch block

			}
		}
		if (request.getParameter("endtime") != null) {
			try {
				questionnaire.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block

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
				if(questionnaire.getImgServerPath() != null && !questionnaire.getImgServerPath().isEmpty()){
					//File sourceFile=new File(DistributionBaseMgr.download("").getPath(),questionnaire.getImgServerPath());
					//if(sourceFile.exists()){
						//sourceFile.delete();
					//}	
					DistributionBaseMgr.deleteFile(questionnaire.getImgServerPath());
				}	
				questionnaire.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		// questionnaire.setType(Questionnaire_enum.视频);

		// questionnaire.setSavePath(request.getParameter("url"));
		questionnaireDao.save(questionnaire);

		if(request.getParameter("type") != null && request.getParameter("type").equals("forCourse"))
		{
			Course course = dao.findById(request.getParameter("ownerid"), Course.class);
			course.getCourseQuestionnaireList().add(questionnaire);
			questionnaire.setPart(true);
			questionnaire.setCourse(course);
		}
		this.mediator.addLog(GlobalInfo.getUserInfo(), "3000_130");

		// 存入ES
		ESQuestionnaire esQuestionnaire = new ESQuestionnaire();
		esQuestionnaire.setId(questionnaire.getId());
		esQuestionnaire.setCode(questionnaire.getCode());
		esQuestionnaire.setName(questionnaire.getName());
		esQuestionnaire.setType(questionnaire.getType() != null ? questionnaire.getType().getName() : "");
		esQuestionnaire.setCreateBy(questionnaire.getEmployee() != null ? (questionnaire.getEmployee().getName() != null ? questionnaire.getEmployee().getName() : "") : "");
		esQuestionnaire.setCreateTime(questionnaire.getCreateTime());
		try {
			IndexRequest indexRequest = new IndexRequest("questionnaire_index", "_doc");
			indexRequest.source(JSON.toJSONString(esQuestionnaire), XContentType.JSON);
			IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
			System.out.println("indexResponse = " + indexResponse);
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	public JSONObject deleteQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub
		questionnaireDao.delete(request.getParameter("id"));
		return OperResult.CreateResult(OperResult.Success);
	}

	public JSONObject updateQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Questionnaire questionnaire = questionnaireDao
				.findByHQL("from questionnaire where id=" + request.getParameter("id")).get(0);
		questionnaireDao.update(questionnaire);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject selectQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<Questionnaire> questionnaireList = null;

		List<String> oFitlerList = new ArrayList<String>();
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").toString().isEmpty()) {
			oFitlerList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
		}

		
		if (request.getParameter("selecttype") != null && !request.getParameter("selecttype").toString().isEmpty()) {

			if(request.getParameter("selecttype").equals("forTemplate"))
			{				
				oFitlerList.add("E.state= 1 ");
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
		
		
		if (request.getParameter("state") != null && !request.getParameter("state").toString().isEmpty()) {

			if(!request.getParameter("state").equals( "-1"))
			{
				oFitlerList.add("E.state=" + request.getParameter("state"));
			}
		}
		oFitlerList.add("E.isPart=0" );


		String order = "";

//		if (request.getParameter("sidx").toString().equals("creatertime")) {
//			order = " order by E.createTime " + request.getParameter("sord").toString();
//		}
	 
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by E.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("state")) {
			order = " order by E.state " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.type.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("creater")) {
			order = " order by E.employee.name " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("IsAnonymous")) {
			order = " order by E.isAnonymous " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("isClose")) {
			order = " order by E.isClose " + request.getParameter("sord").toString();
		}
		
		questionnaireList = questionnaireDao.findByHQL(
				"from Questionnaire as E " + TableHelper.buildfilter(oFitlerList, true) + order);
		List<Questionnaire> filterQuestionnaireList=questionnaireList.stream().collect(Collectors.toList());
		
		Comparator<Questionnaire> qComparator=null;
		if (request.getParameter("sidx").toString().equals("creatertime")) {
			 
				qComparator=new Comparator<Questionnaire>() {
					@Override
					public int compare(Questionnaire o1, Questionnaire o2) {
						// TODO Auto-generated method stub
						Timestamp t1=o1.getCreateTimeEx();
						Timestamp t2=o2.getCreateTimeEx();
						return t1.compareTo(t2);
					}
				};
			 
		}
		String sortType=request.getParameter("sord");
		if(qComparator != null){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}
			filterQuestionnaireList.sort(qComparator);// 按照标题升序
		}
		
		nTotalCount = Integer.parseInt(questionnaireDao
				.findCountByHQL(
						"select count(*) from Questionnaire  as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		for (int i = nStartIndex; i < filterQuestionnaireList.size()&&i<(nStartIndex+nRowsCount); i++) {
			Questionnaire questionnaire =filterQuestionnaireList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", questionnaire.getId());
			oRow.setValue("name", questionnaire.getName());
			oRow.setValue("type", questionnaire.getType().showCompleteContractor());
			oRow.setValue("code", questionnaire.getCode());

			//耗时操作
			//oRow.setValue("usernumber", questionnaire.getUserNumber(dao));

			oRow.setValue("IsAnonymous", questionnaire.getIsAnonymous() ?"1":"0" );

			oRow.setValue("isClose", questionnaire.getIsClose()?"1":"0");
			oRow.setValue("state", questionnaire.getStateText());
			oRow.setValue("creater", questionnaire.getEmployee() == null ? "" : questionnaire.getEmployee().getName());
			oRow.setValue("remark", questionnaire.getRemark());
			oRow.setValue("creatertime",
					questionnaire.getCreateTimeEx() == null ? "" : questionnaire.getCreateTimeEx().toString());

			if (questionnaire.getImgServerPath() != null) {

				String requestUrl = request.getScheme() //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+questionnaire.getImgServerPath(); 
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), questionnaire.getImgServerPath());

				oRow.setValue("fileUrl", str);//文件URL地址
				oRow.setValue("filePath", questionnaire.getImgServerPath());//文件相对路径		
			}else{
				oRow.setValue("fileUrl", "");//文件URL地址
				oRow.setValue("filePath", "");//文件相对路径		
			}

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	public CommTreeDao getCommTreeDao() {
		return commTreeDao;
	}

	public void setCommTreeDao(CommTreeDao commTreeDao) {
		this.commTreeDao = commTreeDao;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTypeTree(HttpServletRequest request) {
		String rootId=request.getParameter("rootid");
		CommTree oRoot = commTreeDao.findById(rootId);
		boolean needCode=rootId != null && (rootId.equals(ExamQuestionTypeGID)
				|| rootId.equals(QuestionnaireTypeID)
				|| rootId.equals(Train_SystemType_IMGID)
				|| rootId.equals(InductionTrainID)
				|| rootId.equals(commonTree_CourseID)
				|| rootId.equals(StudyGroupID)
				|| rootId.equals(LevelBankID)
				|| rootId.equals(TechTalentPlanID)
				|| rootId.equals(CommTreeRoot_Enum.TalentTreeRoot.name())
				|| rootId.equals(PersonalSuggestionId)
				|| rootId.equals(CreditGoodsId)
				|| rootId.equals(CompetitionId)
				)?true:false ;
		
		return oRoot.getTree(needCode,null,dao);
	}
	

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querytrainSystemWffield(HttpServletRequest request) {
		
		JSONObject ret = new JSONObject();
		
		JSONArray item = new JSONArray();
		
		JSONObject group = new JSONObject();
		
		group.put("group", LangHelper.getMessage("x_0265"));
		
		JSONArray fields = new JSONArray();
		
		fields.add(TrainSystemExecuteLine.Employee_CREATE_EVENT);
		fields.add(TrainSystemExecuteLine.Employee_CHANGEDEP_EVENT);
		fields.add(TrainSystemExecuteLine.Employee_CHANGEQUARTER_EVENT);
		fields.add(TrainSystemExecuteLine.TrainSystem_PUBLIC);
		fields.add(TrainSystemExecuteLine.TrainSystem_LIVETIME);
		fields.add(TrainSystemExecuteLine.TrainSystem_VALICONTENT);
		fields.add(TrainSystemExecuteLine.TrainSystem_ABNORMAL);
		
		fields.add(TrainSystemExecuteLine.TrainSystem_CHANGEDEP_LEVEL2);
		fields.add(TrainSystemExecuteLine.TrainSystem_CHANGEDEP_LEVEL3);
		fields.add(TrainSystemExecuteLine.TrainSystem_CHANGEDEP_LEVEL4);
		fields.add(TrainSystemExecuteLine.TrainSystem_CHANGEDEP_LEVEL5);
		
		
		group.put("data", fields);
		item.add(group);
		{
			JSONObject group2=new JSONObject();
			group2.put("group", LangHelper.getMessage("x_0266"));
			JSONArray fields2 = new JSONArray();
			//间隔时间
			fields2.add(TrainSystemExecuteLine.TrainSystem_TIMEOUT);
			//培训完成事件
			fields2.add(TrainSystemExecuteLine.TrainSystem_COMPLETE);
			group2.put("data", fields2);
			item.add(group2);
		}
		ret.put("data", item);
		return ret;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject saveTrainSystemWF(HttpServletRequest request) {
		// TODO Auto-generated method stub

		String strDatga = request.getParameter("flowdata");

		JSONObject ret = new JSONObject();

		JSONArray data = JSONArray.parseArray(strDatga);
		String strStartID = null;

		for (int i = 0; i < data.size(); ++i) {
			if (data.getJSONObject(i).getString("type").equals("start")) {
				strStartID = data.getJSONObject(i).getString("id");
			}
		}

		Map<String, String> oOldToNewID = new HashMap<String, String>();

		try { 
		    // 选判断是否在流程在执行
			TrainSystemExecuteStart oStart = dao.findById(strStartID, TrainSystemExecuteStart.class);

			if (oStart == null) {
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2636")+"");
			}
			TrainSystemExecuteStart oTempStart = oStart;

			oStart.setBdelete(true);

			TrainSystemItem item = oStart.getOwner();
			
			List<TrainSystemExecuteBase> oListAction = new ArrayList<TrainSystemExecuteBase>();

			//Map<String, String> RequestFieldList = new HashMap<String, String>();

			for (int i = 0; i < data.size(); ++i) {
				TrainSystemExecuteBase oTemp = null;
				if (data.getJSONObject(i).getString("type").equals(TrainSystemExecuteBase.Start)) {
					
					item.setoStart(new TrainSystemExecuteStart());
					oTemp = oStart = item.getoStart();  
					oStart.setOwner(item);
					oStart.setWfVersion(oTempStart.getWfVersion() + 1);
					
				} else if (data.getJSONObject(i).getString("type").equals(TrainSystemExecuteBase.End)) {
					
					oTemp = new TrainSystemExecuteEnd();
					dao.save(oTemp);
					
				}else if (data.getJSONObject(i).getString("type").equals(TrainSystemExecuteBase.Action)) {
					
					oTemp = new TrainSystemExecuteNode();
					dao.save(oTemp);
					if(data.getJSONObject(i).get("contentID")==null) {
						return OperResult.CreateResult(OperResult.Failed, "588");
					}
					InductSystemNode isn=dao.findById(data.getJSONObject(i).getString("contentID"), InductSystemNode.class);
					((TrainSystemExecuteNode)oTemp).setContentNode(isn);
					((TrainSystemExecuteNode)oTemp).setReTrain(data.getJSONObject(i).getBoolean("reTrain"));

				} else {
				    
					continue;
				}
				oOldToNewID.put(oTemp.getId(), data.getJSONObject(i).getString("id"));

				// oTemp.ID = data[i].id;
				oTemp.setLeft(data.getJSONObject(i).getInteger("left"));
				oTemp.setTop(data.getJSONObject(i).getInteger("top"));
				oTemp.setWidth(data.getJSONObject(i).getInteger("width"));
				oTemp.setHeight(data.getJSONObject(i).getInteger("height"));
				oTemp.setTitle(data.getJSONObject(i).getString("title"));
				oListAction.add(oTemp);
			}
			for (int i = 0; i < data.size(); ++i) {
				TrainSystemExecuteLine oTemp = null;

				if (!data.getJSONObject(i).getString("type").equals(TrainSystemExecuteBase.Line)) {
					continue;
				}

				oTemp = new TrainSystemExecuteLine();
				//折线信息
				JSONArray pointArray=data.getJSONObject(i).getJSONArray("linkpoint");
				oTemp.setLinkPoint(pointArray.toJSONString());
				dao.save(oTemp);
				// oTemp.ID = data[i].id;
				String oldLineID = data.getJSONObject(i).getString("id");
				((TrainSystemExecuteLine)oTemp).setTitle(data.getJSONObject(i).getString(("title")));
				TrainSystemExecuteBase oStartRef = null;
				TrainSystemExecuteBase oEndRef = null;

				for (int j = 0; j < oListAction.size(); ++j) {

					if (oOldToNewID.get(oListAction.get(j).getId())
							.equals(data.getJSONObject(i).getString("startrefid"))) {
						oStartRef = oListAction.get(j);
					}

					if (oOldToNewID.get(oListAction.get(j).getId())
							.equals(data.getJSONObject(i).getString("endrefid")))

					{
						oEndRef = oListAction.get(j);
					}
				}

				 
				oTemp.setStartrefshape(oStartRef);
				oTemp.setEndrefshape(oEndRef);

				if (oStartRef instanceof TrainSystemExecuteStart) {
					((TrainSystemExecuteStart) (oStartRef)).getRefOutShapeSet().add(oTemp);
				}
				if (oStartRef instanceof TrainSystemExecuteNode) {
					((TrainSystemExecuteNode) (oStartRef)).getRefOutShapeSet().add(oTemp);
				}
				if (oStartRef instanceof TrainSystemExecuteEnd) {
					((TrainSystemExecuteEnd) (oStartRef)).getRefOutShapeSet().add(oTemp);
				}
				if (oEndRef instanceof TrainSystemExecuteEnd) {
					((TrainSystemExecuteEnd) (oEndRef)).getRefInShapeSet().add(oTemp);
				}
				  
				if (oEndRef instanceof TrainSystemExecuteNode) {
					((TrainSystemExecuteNode) (oEndRef)).getRefInShapeSet().add(oTemp);
				}
				 

				oListAction.add(oTemp);
				oOldToNewID.put(oTemp.getId(), oldLineID);

			}

			// 判断是所有节点的引入与引出是否正确
			dao.save(oStart);

			ret = OperResult.CreateResult(OperResult.Success, oStart.getId());
		}

		catch (Exception ex) {

			ret = OperResult.CreateResult(OperResult.Failed, ex.getMessage());
			throw ex;
		}

		return ret;

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainSystemWFInfo(HttpServletRequest request) {
		// TODO Auto-generated method stub

		TrainSystemExecuteStart oStart = dao.findById(request.getParameter("id"), TrainSystemItem.class).getoStart();

		if (oStart == null) {
			return null;
		}

		 
		JSONObject ret = new JSONObject();
		ret.put("startid", oStart.getId());
		ret.put("data", oStart.getJSON());

		return ret;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addTrainSystemItem(HttpServletRequest request) {
		
		TrainSystemNode node = dao.findById(request.getParameter("parentid"), TrainSystemNode.class);
		TrainSystemItem item = new TrainSystemItem();
		
		item.setCreater(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		{
			List<String> ids =  	CommonHelper.splitToArry(  request.getParameter("employeeids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getEmployeSet().add(  dao.findById(id, Employee.class));
			}
		}
		{
			List<String> ids =  	CommonHelper.splitToArry(  request.getParameter("depids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getDepartmentSet().add(  dao.findById(id, Department.class));
			}
		}
		{
			List<String> ids =  	CommonHelper.splitToArry( request.getParameter("quartersids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getQuartersSet().add(  dao.findById(id, Quarters.class));
			}
		}
		item.createWF(dao);
		item.setName(request.getParameter("name"));
		item.setRemark(request.getParameter("remark"));
		node.getChildItemList().add(item);
		dao.save(item);
		return OperResult.CreateResult(OperResult.Success );
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editTrainSystemItem(HttpServletRequest request) {
		
		TrainSystemItem item = dao.findById(request.getParameter("id"), TrainSystemItem.class);
		 
		item.setName(request.getParameter("name"));
		item.setRemark(request.getParameter("remark"));
		item.getEmployeSet().clear();
		item.getQuartersSet().clear();
		item.getDepartmentSet().clear();
		
		{
			List<String> ids =  	CommonHelper.splitToArry( request.getParameter("employeeids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getEmployeSet().add(  dao.findById(id, Employee.class));
			}
		}
		{
			List<String> ids =  	CommonHelper.splitToArry( request.getParameter("depids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getDepartmentSet().add(  dao.findById(id, Department.class));
			}
		}
		{
			List<String> ids =  	CommonHelper.splitToArry(request.getParameter("quartersids"),",");
		 
		
			for(String id : ids)
			{
			
				item.getQuartersSet().add(  dao.findById(id, Quarters.class));
			}
		}
		
		
		return OperResult.CreateResult(OperResult.Success );
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject delTrainSystemItem(HttpServletRequest request) {
		
		TrainSystemItem item = dao.findById(request.getParameter("id"), TrainSystemItem.class);
		 
		if(item.getOwner()!=null){
			item.getOwner().getChildItemList().remove(item);
		}
		item.setOwner(null);
		item.getoStart().setOwner(null);
		item.getDepartmentSet().clear();
		item.getEmployeSet().clear();
		item.getQuartersSet().clear();
		dao.delete(item);
		  
		return OperResult.CreateResult(OperResult.Success );
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainSystemItem(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		 
		
		  String strDepID = request.getParameter("id");
		
		
		  if (strDepID != null && !strDepID.isEmpty())
	      {
			  CommTree oDepartment = dao.findById(strDepID, CommTree.class);

	        List<CommTree> list = new ArrayList<CommTree>();
	          oDepartment.getAllChildrenList(list);

	          String strtemp = "";

	          for  (CommTree iter : list)
	          {
	              if (strtemp == "")
	              {


	                  strtemp = String.format(" \'%s\'", iter.getId());

	              }
	              else
	              {
	                  strtemp += String.format(",\'%s\'", iter.getId());
	              }
	          }

	          if (strtemp != "")
	          {
	        	  oFitlerList.add("E.owner.id in (" + strtemp + ")");
	          }

	      }

		  if(request.getParameter("auth_range")!=null){ 
				JSONObject ret =	CommonHelper.createAuthorityFilterByCode(request.getParameter("auth_range"),
						mediator, "E.creater");
				  
				 if(!ret.containsKey(Authority.isaddmin))
				 {  
						 oFitlerList.add(  (ret.getString("cmd")) );
				 }
			}
		
		String order = "";
		 
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("Name")) {
			order = " order by E.name " + request.getParameter("sord");
		}
		 
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("Desc")) {
			order = " order by E.remark " + request.getParameter("sord");
		}
		 
		
		List<TrainSystemItem> oEmployeeList = dao.findByHQL(
				"from TrainSystemItem as E " + TableHelper.buildfilter(oFitlerList, true) + order,  TrainSystemItem.class,nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from TrainSystemItem  as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		for (TrainSystemItem iter : oEmployeeList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("Name", iter.getName() );
 
			if(iter.getoStart() != null)
			{
				oRow.setValue("version", iter.getoStart().getWfVersion());
			}
			oRow.setValue("Remark", iter.getRemark());
			{
			String str = "";
			String strid = "";
			for(Employee Eiter : iter.getEmployeSet())
			{
				 if(str == "")
				 {
					 str = Eiter.getName();
					 strid = Eiter.getId();
				 }
				 else
				 {
					 str = str +","+ Eiter.getName();
					 strid = strid +","+ Eiter.getId();
				 }

			}
			oRow.setValue("employeeid", strid);
			oRow.setValue("employee", str);
			}
			{
				String str = "";
				String strid = "";
				for(Department Eiter : iter.getDepartmentSet())
				{
					 if(str == "")
					 {
						 str = Eiter.getName();
						 strid = Eiter.getId();
					 }
					 else
					 {
						 str = str +","+ Eiter.getName();
						 strid = strid +","+ Eiter.getId();
					 }

				}
				oRow.setValue("departmentid", strid);
				oRow.setValue("department", str);
			}
			{
				String str = "";
				String strid = "";
				for(Quarters Eiter : iter.getQuartersSet())
				{
					 if(str == "")
					 {
						 str = Eiter.getName();
						 strid = Eiter.getId();
					 }
					 else
					 {
						 str = str +","+ Eiter.getName();
						 strid = strid +","+ Eiter.getId();
					 }

				}
				oRow.setValue("Quartersid", strid);
				oRow.setValue("Quarters", str);
			}
			{
				//oper参数
				JSONObject operParam=new JSONObject();
				operParam.put("publicState", iter.getOpenState());
				oRow.setValue("oper",operParam);
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainSystemItemInfo(HttpServletRequest request) {
		// TODO Auto-generated method stub

		 
		JSONObject ret = new JSONObject();
		ret.put("startid", "");
		ret.put("data","");

		return ret;

	}
	
	/**
	 * 合盛硅业添加类别节点
	 * @param paramObj
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addCommonTree(JSONObject paramObj) {
		JSONObject resultObj = new JSONObject();
		
		String parentId = paramObj.getString("parentId");
		String rootId = paramObj.getString("rootId");
		String code = paramObj.getString("code");
		CommTree newNode = new CommTree();
		if (StringUtils.isNotBlank(parentId)) {
			CommTree parentNode = commTreeDao.findById(parentId);
			if (StringUtils.isNotBlank(rootId)) {
				CommTree root = commTreeDao.findById(rootId);
				List<CommTree> childList = new ArrayList<CommTree>();
				root.getAllChildrenList(childList);
				List<String> childCodeList = new ArrayList<String>();
				for (CommTree child : childList) {
					childCodeList.add(child.getCode());
				}
				SystemCodeType_Enum systemCodeType = SystemCodeType_Enum.Score_question_type_Code;
				// 编码不为空判断是否重复，为空自动添加
				if (StringUtils.isBlank(code)) {
					String newCode = "";
					int lenth = childCodeList.size();
					while (true) {
						if (systemCodeType != null) {
							Map<String, String> map = new HashMap<String, String>();
							map.put("no", String.valueOf(lenth++));
							newCode = CommonHelper.getCodeFormat(redisStringUtil, systemCodeType, map, dao, dao.getSession());
						}
						if (!childCodeList.contains(newCode)) {
							break;
						}
					}
					newNode.setCode(newCode);
				} else {
					if (childCodeList.contains(code)) {
						return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_2771") + "");
					} else {
						newNode.setCode(code);
					}
				}
				resultObj.put("code", newNode.getCode());
			}
			newNode.setName(paramObj.getString("name"));
			newNode.setParent(parentNode);
			parentNode.getChildrenList().add(newNode);
			commTreeDao.save(newNode);
			resultObj.put("id", newNode.getId());
			
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CommTree.class.getName(), newNode.getRootId()));
		}
		
		return resultObj;
	}

	/**
	 * 同名识别
	 * @param CommTree 选中节点
	 * @param name 节点名称
	 * @return
	 */
	public boolean nameDumplicate(CommTree CommTree, String name) {
		List<CommTree> childrenList = new ArrayList<>();
		CommTree.getAllChildrenList(childrenList);
		childrenList.remove(CommTree);    // 不包含选中节点
		Set<String> nameSet = new HashSet<>();
		for (CommTree commTree : childrenList) {
			nameSet.add(commTree.getName());
		}
		if (nameSet.contains(name)) {
			return true;
		}

		return false;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addCommtree(HttpServletRequest request) {
		// TODO Auto-generated method stub

		CommTree parentNode = commTreeDao.findById(request.getParameter("parentid"));
		if (StringUtils.isNotBlank(request.getParameter("Name")) && nameDumplicate(parentNode, request.getParameter("Name"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0732"));
		}

		JSONObject ret = new JSONObject();
		CommTree oNewNode = new CommTree();
		if(request.getParameter("rootid") != null &&
				(request.getParameter("rootid").equals(commonTree_KG_Resorce_ID)
						||				
						request.getParameter("rootid").equals(commonTree_KG_CourseID)
						||				
						request.getParameter("rootid").equals(commonTree_KG_VideoID)
						||				
						request.getParameter("rootid").equals(commonTree_KG_IMGID)
						||
						request.getParameter("rootid").equals(CommTreeRoot_Enum.TalentTreeRoot.name())
						)
				)
		{
			oNewNode = new ResourceNode();
		}
		if(request.getParameter("rootid") != null &&request.getParameter("rootid").equals(Train_SystemType_IMGID))
		{
			oNewNode = new TrainSystemNode();
		}
		if(request.getParameter("rootid") != null &&request.getParameter("rootid").equals(InductionTrainID))
		{
			oNewNode = new InductSystemNode();
		}
		if(request.getParameter("rootid") != null && request.getParameter("rootid").equals(StudyGroupID)) {
			oNewNode = new StudyGroupNode();
		}
		if (request.getParameter("rootid") != null && request.getParameter("rootid").equals(TechTalentPlanID)) {
			oNewNode = new TechTalentPlanNode();
		}
		if (request.getParameter("rootid") != null && request.getParameter("rootid").equals(PersonalSuggestionId)) {
			oNewNode = new PersonalSuggestionNode();
		}
		if (request.getParameter("rootid") != null && request.getParameter("rootid").equals(CreditGoodsId)) {
			oNewNode = new CreditGoodsNode();
		}
		if (request.getParameter("rootid") != null && request.getParameter("rootid").equals(CompetitionId)) {
			oNewNode = new CompProcessNode();
		}
		if(request.getParameter("rootid") != null &&
				(request.getParameter("rootid").equals(ExamQuestionTypeGID)||		
						request.getParameter("rootid").equals(Train_SystemType_IMGID)|| 
						request.getParameter("rootid").equals(QuestionnaireTypeID)||
						request.getParameter("rootid").equals(InductionTrainID)||
						request.getParameter("rootid").equals(commonTree_CourseID) || 
						request.getParameter("rootid").equals(StudyGroupID) ||
						request.getParameter("rootid").equals(LevelBankID) ||
						request.getParameter("rootid").equals(TechTalentPlanID)||
						request.getParameter("rootid").equals(CommTreeRoot_Enum.TalentTreeRoot.name()) ||
						request.getParameter("rootid").equals(PersonalSuggestionId) ||
						request.getParameter("rootid").equals(CreditGoodsId) ||
						request.getParameter("rootid").equals(CompetitionId)
						)){
			
			
			CommTree oRoot = commTreeDao.findById(request.getParameter("rootid"));
			
			List<CommTree>	childList=new ArrayList<CommTree>(); 
			oRoot.getAllChildrenList(childList);
			List<String>	childCodeList=new ArrayList<String>(); 
			for(CommTree node : childList ){
				childCodeList.add(node.getCode());
			}
			String codeTile= ""; 
			
			SystemCodeType_Enum  systemtEnum=null;
			
			
			if(request.getParameter("rootid").equals(ExamQuestionTypeGID))//计分题目类别
			{
				//codeTile = "E";
				systemtEnum=SystemCodeType_Enum.Score_question_type_Code;
			}
			if(request.getParameter("rootid").equals(Train_SystemType_IMGID))//培训体系
			{
				//codeTile = "S";
				systemtEnum=SystemCodeType_Enum.Train_system_Code;
			}
			if(request.getParameter("rootid").equals(InductionTrainID))// 等级培训
			{
				//codeTile = "I";
				systemtEnum=SystemCodeType_Enum.Level_training_Code;
			}
			if(request.getParameter("rootid").equals(StudyGroupID))// 学习项目
			{
				systemtEnum=SystemCodeType_Enum.StudyGroupCode;
			}
			if (request.getParameter("rootid").equals(LevelBankID))    // 等级认定
			{
				systemtEnum = SystemCodeType_Enum.LevelBankCode;
			}
			if (request.getParameter("rootid").equals(TechTalentPlanID))    // 人才培训计划
			{
				systemtEnum = SystemCodeType_Enum.Talent_Plan_Code;
			}
			if(request.getParameter("rootid").equals(QuestionnaireTypeID))//调查题目类别
			{
				//codeTile = "Q";
				systemtEnum=SystemCodeType_Enum.Survey_question_type_Code;
			}
			if (request.getParameter("rootid").equals(PersonalSuggestionId))    // 个人需求申请
			{
				systemtEnum = SystemCodeType_Enum.Train_application_Code;
			}
			if (request.getParameter("rootid").equals(CreditGoodsId)) {    // 积分商品
				systemtEnum = SystemCodeType_Enum.CreditGoodsCode;
			}
			if (request.getParameter("rootid").equals(CompetitionId)) {    // 竞赛
				systemtEnum = SystemCodeType_Enum.CompetitionCode;
			}
			//判断课程类型是否为与外部共享节点
			if(request.getParameter("rootid").equals(commonTree_CourseID)) {//课程类别
				
				if(parentNode.getShareInfo()!=null&&parentNode.getShareInfo()) {
					
					return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0267"));
				}
				boolean isOpen=request.getParameter("isOpen")!=null?Boolean.parseBoolean(request.getParameter("isOpen")):false;

				oNewNode.setShareInfo(isOpen);
				
				//codeTile = "CT";
				systemtEnum=SystemCodeType_Enum.Course_type_Code;
			}
			if(request.getParameter("rootid").equals(CommTreeRoot_Enum.TalentTreeRoot.name()))//调查题目类别
			{
				//codeTile = "Q";
				systemtEnum=SystemCodeType_Enum.Talent_Pool_Code;
			}
			String code=	request.getParameter("Code");
			//编码为空则自动添加，不为空要判断编码的重复性
			if(code == null  || code.isEmpty()){
				String newStr="";
				int len=childCodeList.size();
				while(true){
				 
					if(systemtEnum != null) {
						Map<String,String> map=new HashMap<String,String> ();
						map.put("no",String.valueOf(len++));
						newStr =CommonHelper.getCodeFormat(redisStringUtil, systemtEnum,map,dao,dao.getSession());
					}else {
						newStr=codeTile+len++;
					}

					
					if(!childCodeList.contains(newStr)){
						break;
					}
				}
				oNewNode.setCode(newStr);
			}else{
				if(childCodeList.contains(code)){
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2771")+"");
				}else{
					oNewNode.setCode(code);
				}
			}
			
			ret.put("Code", oNewNode.getCode());
		}
		oNewNode.setName(request.getParameter("Name"));

		oNewNode.setParent(parentNode);

		parentNode.getChildrenList().add(oNewNode);
		
		commTreeDao.save(oNewNode);
		
		commTreeDao.update(parentNode);

		ret.put("id", oNewNode.getId());
		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, 
				CommTree.class.getName(), 
				oNewNode.getRootId()));
		
		
		return OperResult.CreateResult(OperResult.Success, ret.toString());
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editCommtree(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String rootId=request.getParameter("rootid");
		String id=request.getParameter("id");
		CommTree Node = commTreeDao.findById(id);
		if (StringUtils.isNotBlank(request.getParameter("Name")) && !Node.getName().equals(request.getParameter("Name")) && nameDumplicate(Node, request.getParameter("Name"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0732"));
		}

		JSONObject ret = new JSONObject();
		Node.setName(request.getParameter("Name"));
		
		
		if(rootId != null &&
				(rootId.equals(ExamQuestionTypeGID)||
						rootId.equals(InductionTrainID)||
						rootId.equals(Train_SystemType_IMGID)||		
						rootId.equals(QuestionnaireTypeID)||
						rootId.equals(commonTree_CourseID) || 
						rootId.equals(StudyGroupID) ||
						rootId.equals(LevelBankID) ||
						rootId.equals(TechTalentPlanID) ||
			         	rootId.equals(CommTreeRoot_Enum.TalentTreeRoot.name()) ||
						rootId.equals(PersonalSuggestionId) ||
						rootId.equals(CreditGoodsId) ||
						rootId.equals(CompetitionId)
				)) {
			
			CommTree oRoot = commTreeDao.findById(rootId);
			List<CommTree>	childList=new ArrayList<CommTree>(); 
			oRoot.getAllChildrenList(childList);
			List<String>	childCodeList=new ArrayList<String>(); 
			for(CommTree node : childList ){
				childCodeList.add(node.getCode());
			}
			String codeTile= ""; 
			SystemCodeType_Enum  systemtEnum=null;
			
			if(request.getParameter("rootid").equals(ExamQuestionTypeGID))
			{
//				codeTile = "E";
				systemtEnum=SystemCodeType_Enum.Score_question_type_Code;
			}
			if(request.getParameter("rootid").equals(Train_SystemType_IMGID))
			{
//				codeTile = "S";
				systemtEnum=SystemCodeType_Enum.Train_system_Code;
			}
			if(request.getParameter("rootid").equals(InductionTrainID))
			{
//				codeTile = "I";
				systemtEnum=SystemCodeType_Enum.Level_training_Code;
			}
			if(request.getParameter("rootid").equals(StudyGroupID))
			{
				systemtEnum = SystemCodeType_Enum.StudyGroupCode;
			}
			if (request.getParameter("rootid").equals(LevelBankID)) {
				systemtEnum = SystemCodeType_Enum.LevelBankCode;
			}
			if (request.getParameter("rootid").equals(TechTalentPlanID)) {
				systemtEnum = SystemCodeType_Enum.Talent_Plan_Code;
			}
			if (request.getParameter("rootid").equals(PersonalSuggestionId)) {
				systemtEnum = SystemCodeType_Enum.Train_application_Code;
			}
			if(request.getParameter("rootid").equals(QuestionnaireTypeID))
			{
//				codeTile = "Q";
				systemtEnum=SystemCodeType_Enum.Survey_question_type_Code;
			}
			if (request.getParameter("rootid").equals(CreditGoodsId)) {
				systemtEnum = SystemCodeType_Enum.CreditGoodsCode;
			}
			if (request.getParameter("rootid").equals(CompetitionId)) {
				systemtEnum = SystemCodeType_Enum.CompetitionCode;
			}
			if(request.getParameter("rootid").equals(commonTree_CourseID)) {
				
				boolean isOpen=request.getParameter("isOpen")!=null?Boolean.parseBoolean(request.getParameter("isOpen")):false;
				if(isOpen) {
					//只有叶子节点可以设为开放状态
					if(!Node.isLeafNode()) {
						return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0268"));
					}
				}
				Node.setShareInfo(isOpen);
//				codeTile = "CT";
				systemtEnum=SystemCodeType_Enum.Course_type_Code;
			}
			if (request.getParameter("rootid").equals(CommTreeRoot_Enum.TalentTreeRoot.name())) {
				systemtEnum = SystemCodeType_Enum.Talent_Pool_Code;
			}
			
			String code= request.getParameter("Code");
			//编码为空则自动添加，不为空要判断编码的重复性
			if(code == null  || code.isEmpty()){
				String newStr="";
				int len=childCodeList.size();
				while(true){
					if(systemtEnum != null) {
						Map<String,String> map=new HashMap<String,String> ();
						map.put("no",String.valueOf(len++));
						newStr =CommonHelper.getCodeFormat(redisStringUtil, systemtEnum,map,dao,dao.getSession());
					}else {
						newStr=codeTile+len++;
					}
					
					
					if(!childCodeList.contains(newStr)){
						break;
					}
				}
				Node.setCode(newStr);
			}else{
				for(CommTree node : childList ){
					if(!node.getId().equals(id) && node.getCode() != null &&node.getCode().equals(code) ){
						return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2771")+"");
					}
				}
				Node.setCode(code);		
			}
			ret.put("Code", Node.getCode());
		}
		
		

		commTreeDao.update(Node);

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, 
				CommTree.class.getName(), 
				 Node.getRootId()));
		
		return OperResult.CreateResult(OperResult.Success, ret.toString());
	}

	 
	public JSONObject delCommtree(HttpServletRequest request) {
		// TODO Auto-generated method stub

        try (Session oSession = dao.openSession()) {

            Transaction transaction = oSession.beginTransaction();

            CommTree commonTree = dao.findById(oSession, request.getParameter("id"), CommTree.class);

            if (null == commonTree) {
                return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1469") + "");
            }
            if (commonTree.getParent() == null) {
                return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1988") + "");
            }

            if (commonTree.getChildrenList().size() > 0) {
            	//判断子节点是否都添加了删除标记
            	if (commonTree.getChildrenList().stream().anyMatch(x -> x.getDeleted() == null || !x.getDeleted())) {
            	    return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1443") + "");
            	}
            }

            if (!commonTree.preDelValidCheck()) {
                return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("l_0008"));
            }
			if (StringUtils.isNotBlank(request.getParameter("rootid")) && request.getParameter("rootid").equals("TalentTreeRoot")) {
				// 人才库下存在未被删除的人才规划
				List<TechTalentPlan> techTalentPlanList = dao.findByHQL("from TechTalentPlan as E where E.type.id = \'" + commonTree.getId() + "\'" + " and (E.isDeleted is null or E.isDeleted = 0)", TechTalentPlan.class);
				if (!techTalentPlanList.isEmpty()) {
					return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("3000_177") + LangHelper.getMessage("auto_1262") + LangHelper.getMessage("y_0030"));
				}
			}

			List<ResourceItem> resourceItemList = dao.findByHQL(
					"from ResourceItem as E where (E.isDel is null or E.isDel = 0) and E.owner.id = \'" + commonTree.getId() + "\'", ResourceItem.class);
			if (!resourceItemList.isEmpty()) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0564"));
			}

            this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
                    CommTree.class.getName(),
                    commonTree.getRootId()));
            //删除时进行逻辑删除，添加删除标记
            commonTree.setDeleted(true);
            commonTree.setCode(commonTree.getName()+UUID.randomUUID().toString());
//            commonTree.getParent().getChildrenList().remove(commonTree);
//            commonTree.setParent(null);
//            dao.delete(oSession, commonTree);
            dao.update(oSession, commonTree);
            try {

                transaction.commit();
            } catch (Exception ep) {
                transaction.rollback();

                return OperResult.onlyCreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_681") + "");
            }

        }

		return OperResult.CreateResult(OperResult.Success);
	}
	// ################################################################ 课件

	public JSONObject addOrEditQuestionnaire(HttpServletRequest request) {

		if (request.getParameter("id") == null) {

		}
		// TODO Auto-generated method stub
		return null;
	}

	public EmployeeDao getEmployeeDao() {
		return employeeDao;
	}

	public void setEmployeeDao(EmployeeDao employeeDao) {
		this.employeeDao = employeeDao;
	}
	/** 难度列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectDifficult(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Difficult[] difficults=Difficult.values();
		JSONObject json = new JSONObject();
		json.put("child", difficults);
		return json;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryStudyWaitingData() {
		int nClassTotlaCount=0;
		int nCourseTotalCount = Integer.parseInt( courseMemberDao.findCountByHQL("Select count(*)  from  CourseMember as Q where Q.owner.state=1 and   Q.employee.id=\'"
				+ GlobalInfo.getUserInfo() + "\'").toString());
		Employee employee=employeeDao.findById(GlobalInfo.getUserInfo());
		int nQuestionaireTotlaCount= Integer.parseInt(questionnaireMemberDao.findCountByHQL("Select count(*)   from  QuestionnaireMember as Q where Q.owner.state=1 and  Q.employee.id=\'"+GlobalInfo.getUserInfo()+"\'").toString());
		int nExamTotlaCount=examinationDao.queryUserExaminations(employee.getId(),
				employee.getDepartment()!=null?employee.getDepartment().getId():null,
						employee.getQuarters().getId() !=null?employee.getQuarters().getId():null
						).size();		

		JSONObject requestObj = new JSONObject();
		requestObj.put("classUpcoming", nClassTotlaCount);
		requestObj.put("courseUpcoming", nCourseTotalCount);
		requestObj.put("questionaireUpcoming", nQuestionaireTotlaCount);
		requestObj.put("examUpcoming", nExamTotlaCount);

		return requestObj;
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public  List<Object> initDictionary() {
		
		List<Object > resultList=new ArrayList<Object>();
		
		//培训管理相关标签
		DataDictionaryClass dictionaryTrain=new DataDictionaryClass();
		dictionaryTrain.setId(TrainMgrDic_enum.TrainMgrID.toString());
		dictionaryTrain.setName("1000_Trainmgr");

		DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//标签
		dictionaryPoliticsClass.setId(TrainMgrDic_enum.TrainTagID.toString());
		dictionaryPoliticsClass.setName("1000_TrainTag");
		this.mediator.addConfigItem(dictionaryPoliticsClass, "trainTag");//添加配置文件中的子数据到父类节点中
		dictionaryPoliticsClass.setoParentClass(dictionaryTrain);//设置父节点
		dictionaryTrain.getChildClassSet().add(dictionaryPoliticsClass);

		dictionaryTrain.setoParentClass(dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class));//添加到根节点下
		
		resultList.add(dictionaryTrain);
		
		return  resultList;
	}
	//根据传入的节点名查询节点后的所有子项
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTags(HttpServletRequest request) {

		JSONObject requestObj = new JSONObject();
		String brandNodeID=TrainMgrDic_enum.TrainTagID.toString();

		List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
		DataDictionaryClass start = dao.findById(brandNodeID, DataDictionaryClass.class);
		if(start == null){
			requestObj.put("data", null);
			return requestObj;
		}
		start.getAllChild(oList);	
		oList.sort(Comparator.comparing(DataDictionaryItem::getId));//排序
		JSONArray as= new JSONArray();
		JSONObject obj;
		for(DataDictionaryItem item: oList){
			obj=new JSONObject();
			obj.put("value", item.getId());
			obj.put("label",CommonHelper.getDictionItemNameByID(request, dao, item.getId()));

			as.add(obj);
		}

		requestObj.put("options",as); 
		requestObj.put("values",new JSONArray()); 
		return requestObj;
	}
	@Override
	public Object initJobTask() {
		List<JobTaskBase> oList=new ArrayList<JobTaskBase>();
		oList.add(new EmailJobTask(dao));
		oList.add(new TrainPlanWarnJobTask(dao));
		oList.add(new TrainWebReportJobTask(dao, this.redisStringUtil));
		oList.add(new TrainImplementPlanTask(dao));
		oList.add(new ExpireEmailJobTask(dao));
		oList.add(new RemoveRoomJobTask(dao));
		if(StringUtils.isNotBlank(GlobalInfo.getHsgySynQuestionsAddress())) {
			oList.add(new SynQuestionsFromYYTask(dao, this.questionServer));
		}
		oList.add(new DeleteEasyExamJobTask(dao));
		oList.add(new LoginQRcodeJobTask());
//		oList.add(iOb);
		oList.add(itt);
		
	 	updateVersion();
	 	updateStudyGroupRound();
		updateStudyGroupRoundTask();
		synElasticsearchData();

		return oList;
	}
	
	private void updateStudyGroupRound() {
		try(Session session = dao.openSession())
		{
			Transaction tr = session.beginTransaction();

			SystemSetting setting = dao.findById(session, "OTSWebSystemSetting",SystemSetting.class);

			if(setting != null && (setting.getUpdateSGRInit() == null  || !setting.getUpdateSGRInit())){

				List<StudyGroup> list =  dao.findByHQL(session,"from StudyGroup", StudyGroup.class) ;

				for(StudyGroup sg :  list){

					if(sg == null){
						continue;
					}

					List<StudyGroupsRound>  sgrList  = sg.getStudyGroupsRoundList();
					for(int i = 0 ; i < sgrList.size() ;i++)	{
						StudyGroupsRound round = sgrList.get(i);
						if(round != null){
							round.setqIndex(i);
						}
					}
				}
				setting.setUpdateSGRInit(true);

			}

			try
			{
				tr.commit();
			}
			catch(Exception ep)
			{
				tr.rollback();
			}
		}
	}

	private void updateStudyGroupRoundTask() {
		try(Session session = dao.openSession())
		{
			Transaction tr = session.beginTransaction();

			SystemSetting setting = dao.findById(session, "OTSWebSystemSetting",SystemSetting.class);

			if(setting != null && (setting.getUpdateSGRTaskInit() == null  || !setting.getUpdateSGRTaskInit())){

				List<StudyGroup> list =  dao.findByHQL(session,"from StudyGroup", StudyGroup.class) ;

				for(StudyGroup sg :  list){

					if(sg == null){
						continue;
					}

					List<StudyGroupsRound>  sgrList  = sg.getStudyGroupsRoundList();
					for(int i = 0 ; i < sgrList.size() ;i++)	{
						StudyGroupsRound round = sgrList.get(i);
						if(round != null){
							for(int j = 0 ; j < round.getStudyGRTasks().size();j++){
								StudyGRTask task = round.getStudyGRTasks().get(j);
								task.setQIndex(j);
							}
						}
					}
				}
				setting.setUpdateSGRTaskInit(true);
			}

			try
			{
				tr.commit();
			}
			catch(Exception ep)
			{
				tr.rollback();
			}
		}
	}

	/**
	 * 同步Elasticsearch数据
	 */
	private void synElasticsearchData() {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			SystemSetting systemSetting = dao.findById(session, "OTSWebSystemSetting", SystemSetting.class);
			if (systemSetting != null && (systemSetting.getElasticsearchInit() == null || !systemSetting.getElasticsearchInit())) {
				// 发消息
				session.getTransaction().registerSynchronization(new Synchronization() {
					@Override
					public void beforeCompletion() {
						// TODO
					}

					@Override
					public void afterCompletion(int status) {
						dao.getMqSend().send("synElasticsearchDataExchange", "", new HashMap<>());
					}
				});
			}
			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				e.printStackTrace();
			}
		}
	}

	private void updateVersion() {
		_20201118();
	}
	private void _20201118() {
		File file = new File(	GlobalInfo.getUpdateCmdPath()+"20201118.txt");
		 //重建报表缓存 
			 if(file.exists())
			 {
				 try(Session session = dao.openSession())
				 {
					 Transaction tr = session.beginTransaction();
					 
				 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.INIT, null);
				 
				 
				List<Course> list =  dao.findByHQL(session,"from Course", Course.class) ;
				
				for(Course iter : list)
				{
					for(int i=0; i<iter.getCourseQuestionnaireList().size(); ++i)
					{
						for(int j=0; j<iter.getCourseQuestionnaireList().size(); ++j)
						{
							for(int t=0; t<iter.getCourseQuestionnaireList().get(j).getQuestionList().size(); ++t)
							{
								iter.getCourseQuestionnaireList().get(j).getQuestionList().get(t).setQIndex(t);
							}
						}
					}
				}
				
                List<Questionnaire> questionnaireList = dao.findByHQL(session,"from Questionnaire", Questionnaire.class) ;
				
			 
				{
				 
					{
						for(int j=0; j< questionnaireList.size(); ++j)
						{
							for(int t=0; t<questionnaireList.get(j).getQuestionList().size(); ++t)
							{
								questionnaireList.get(j).getQuestionList().get(t).setQIndex(t);
							}
						}
					}
				}
				//修复人员职位异常
				List<Employee> nullQuarters=dao.findByHQL(session, "from Employee where quarters is null", Employee.class);
				List<Quarters> creer=dao.findByHQL(session, "from Quarters where code=?0", Quarters.class,"Q14");
				if(creer.size()>0) {
					for (Employee employee : nullQuarters) {
						
						employee.setQuarters(creer.get(0));
						employee.getQuarters().getEmployeeMapAll().add( employee);
					}
				}
				//更新人员中职位map外键
				
				
				
				 try
				 {
					 tr.commit();
				 }
				 catch(Exception ep)
				 {
					 tr.rollback();
				 }
				 }
				 try(Session session = dao.openSession())
				 {
					 Transaction tr = session.beginTransaction();
					 
					 int nullKeyEmps=dao.executeSQL(session, "UPDATE Employee SET EMPLOYEEMAP_KEY=ID where Quarters is not null");
					 try
					 {
						 tr.commit();
					 }
					 catch(Exception ep)
					 {
						 tr.rollback();
					 }
				 }
				 file.delete();
			 }
			 //重建问卷索引
			 
			 
			 
	}
	/**保存仿真实训成绩
	 * @param param
	 * @return
	 */
	public boolean subExamScore(JSONObject param) {

		return courseServer.subExamScore(param);
	}
	/**保存半实物仿真成绩
	 * @param param
	 * @return
	 */
	public boolean subSimVirtualScore(JSONObject param) {

		return courseServer.subSimVirtualScore(param);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryActiveLectureCourseList(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<Course> courseList = null;

		List<String> oFitlerList = new ArrayList<String>();

		oFitlerList.add("E.table.state  =" +  String.valueOf( TableState.OK.value ));
		oFitlerList.add(" E.isPart=0 ");
		/*
		 * 
		 * 			"code" : $("#filter_code").val(),
				"applyname" : $("#filter_applyname").val(),
				'lectureId' : $("#filter_letureId").val(),
				'coursename' : $("#filter_courseName").val()	
		 * */
		
		
	   if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.table.id like \'%" + request.getParameter("code") + "%\'");
		}
	   if (request.getParameter("coursename") != null && !request.getParameter("coursename").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("coursename") + "%\'");
		}
		if (request.getParameter("applyname") != null && !request.getParameter("applyname").toString().isEmpty()) {
			oFitlerList.add("E.employee.name like \'%" + request.getParameter("applyname") + "%\'");
		}
		/*Set<Course> querySet = null;
		if (request.getParameter("lectureId") != null && !request.getParameter("lectureId").toString().isEmpty()) {
			//oFitlerList.add("E.lecturerList  ");
			String hqlString="from Course as e left join e.lecturerList as em where e.table.state  =" +  String.valueOf( TableState.OK.value ) +" and em.id= '"+request.getParameter("lectureId")+"'";
			List<Course>queryList = dao.findByHQL(hqlString,Course.class);	
			if(queryList != null){
				querySet=new HashSet<>(queryList);
			}
		}*/
			
		String order = "";

		if (request.getParameter("sidx").toString().equals("id")) {
			order = " order by E.table.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("applytime")) {
			order = " order by E.table.initTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("state")) {
			order = " order by E.state " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.type.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("isopentext")) {
			order = " order by E.isOpen " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("score")) {
			order = " order by E.score " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("creater")) {
			order = " order by E.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("creatertime")) {
			order = " order by E.createTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("goal")) {
			order = " order by E.goal " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("start")) {
			order = " order by E.startTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("end")) {
			order = " order by E.endTime " + request.getParameter("sord").toString();
		}
		/*if (request.getParameter("sidx").toString().equals("planName")) {
			order = " order by E.trainPlan.name " + request.getParameter("sord").toString();
		}*/
		
		
		courseList = dao.findByHQL("from Course as E " + TableHelper.buildfilter(oFitlerList, true) + order,Course.class,
				nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from Course  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());
       int total=0;
       
       Set<String> idsSet=new HashSet<String>();
       if(request.getParameter("lectureId") != null && !request.getParameter("lectureId").toString().isEmpty()){	
    	   String[] ids=request.getParameter("lectureId").toString().split("##");
    	   for(String str :ids){
    		   if(!str.isEmpty()){
    			   idsSet.add(str);
    		   }
    	   }
       }
       
		for (Course course : courseList) {
			
			if(request.getParameter("lectureId") != null && !request.getParameter("lectureId").toString().isEmpty()){		
			     List<Lecturer> lecList=course.getLecturerList();			     
			     if(lecList == null){
			    	 continue;
			     }else{
			    	 boolean exit=false;
			    	
			    	 
			    	 for(Lecturer lec: lecList){
				    	 if(idsSet.contains(lec.getId())){//包含查询的讲师ID
				    		 exit=true;
				    		 total++;
				    		 break;
				    	 }
				     }
			    	 if(!exit){//讲师不存在
			    		 continue;
			    	 }	    	 
			     }
			}
			
			
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", course.getTable().getId());
			oRow.setValue("applyname",dao.findById(course.getTable().getCreateTableEmployeeID(),Employee.class).getName());
			oRow.setValue("applytime", course.getTable().getInitTime().toString());
			
			oRow.setValue("courseId", course.getId());			
			oRow.setValue("name", course.getName());
			
			oRow.setValue("start", course.getStartTime() == null?"":course.getStartTime().toString() );
			oRow.setValue("end", course.getEndTime() == null?"": course.getEndTime().toString());
			
			if(course.getType() != null)
			{
				oRow.setValue("type", course.getType().getName());
				oRow.setValue("typeid", course.getType().getId());
			}
			
			oRow.setValue("wf", (course.getWfid() == null || course.getWfid().isEmpty())?"":  LangHelper.getMessage(  this.getMediator().getWorkFlowNameById(course.getWfid()) ));
			oRow.setValue("wfid",  course.getWfid() );
			String lecturerids="";
			String lecturer="";
			
			for(Lecturer Liter : course.getLecturerList())
			{
				if(lecturer.equals(""))
				{
					lecturer = Liter.getAlias();// 根据存储的资源文件key获取

					lecturerids = Liter.getId();
				}
				else
				{
					lecturerids+="##"+  Liter.getId();
					lecturer +=","+ Liter.getAlias();// 根据存储的资源文件key获取
				}
			}
			
			oRow.setValue("lecturer", lecturer);
			oRow.setValue("lecturerids", lecturerids);
			
			oRow.setValue("isopentext", course.isOpen?LangHelper.getMessage("auto_676"):LangHelper.getMessage("auto_677"));
			oRow.setValue("isopen", course.isOpen?"1":"0");
			oRow.setValue("score", course.getScore()== 0 ? "" : course.getScore());
			oRow.setValue("goal", course.getGoal());
			oRow.setValue("state", course.getStateText());
			oRow.setValue("creater", course.getEmployee() == null ? "" : course.getEmployee().getName());
			oRow.setValue("remark", course.getRemark());
			oRow.setValue("creatertime", course.getCreateTime() == null ? "" : course.getCreateTime().toString());
				//操作列返回值json数组，构造src参数
				JSONObject operParam=new JSONObject();
				operParam.put("public", course.getState().ordinal());
			oRow.setValue("oper", operParam.toJSONString());
			
			if (course.getImgServerPath() != null) {
				
				String requestUrl = request.getScheme() //当前链接使用的协议
		        	    +"://" + request.getServerName()//服务器地址 
		        	    + ":" + CommonHelper.getServerPort(request) //端口号 
		        	    + request.getContextPath() //应用名称，如果应用名称为
		        	  ; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());

		       oRow.setValue("fileUrl", str);//文件URL地址
		       oRow.setValue("filePath", course.getImgServerPath());//文件相对路径		
			}else{
				oRow.setValue("fileUrl", "");//文件URL地址
			    oRow.setValue("filePath", "");//文件相对路径		
			}
			
			if (course.getTrainPlan() != null) {
				oRow.setValue("planName", course.getTrainPlan().getName());
				oRow.setValue("planId", course.getTrainPlan().getId());
			}
			oTable.addRow(oRow);
		}
		nTotalCount=(request.getParameter("lectureId") != null && !request.getParameter("lectureId").toString().isEmpty()) ? total : nTotalCount;	
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryActiveApplyVideoList(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<ResourceItem> itemList = null;

		List<String> oFitlerList = new ArrayList<String>();

		oFitlerList.add("E.table.state  =" +  String.valueOf( TableState.OK.value ));

		CommTree oRoot = commTreeDao.findById("9");//查询视频库的根节点
		
		List<CommTree> oChildList = new ArrayList<CommTree>();
		oRoot.getAllChildrenList(oChildList);
		String strid = "";
		for (CommTree iter : oChildList) {
			if (strid.isEmpty()) {
				strid = " \'" + iter.getId() + "\'";
			} else {
				strid += ", \'" + iter.getId() + "\'";
			}
		}
		oFitlerList.add("E.owner.id  in (" + strid + ")");
		
		
	   if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.table.id like \'%" + request.getParameter("code") + "%\'");
		}
	   if (request.getParameter("videoname") != null && !request.getParameter("videoname").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("videoname") + "%\'");
		}
		if (request.getParameter("applyname") != null && !request.getParameter("applyname").toString().isEmpty()) {
			oFitlerList.add("E.employee.name like \'%" + request.getParameter("applyname") + "%\'");
		}
		
			
		String order = "";
		if (request.getParameter("sidx").toString().equals("id")) {
			order = " order by E.table.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by E.table.initTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("ApplyName")) {
			order = " order by E.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("itemName")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.resourceType " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("style")) {
			order = " order by E.owner.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord").toString();
		}
		
		itemList = dao.findByHQL(
				"from ResourceItem as E " + TableHelper.buildfilter(oFitlerList, true) + order, ResourceItem.class,
				nStartIndex, nRowsCount);

		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from ResourceItem  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());
		

		for (ResourceItem iter : itemList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getTable().getId());
			Employee creater=employeeDao.findById(iter.getTable().getCreateTableEmployeeID());
			oRow.setValue("creater", creater.getName());
			oRow.setValue("createrId", creater.getId());
			oRow.setValue("createTime", iter.getTable().getInitTime().toString());
			oRow.setValue("itemId", iter.getId());
			ApplyVideoTable vTable =dao.findById(iter.getTable().getId(),ApplyVideoTable.class);
			oRow.setValue("ApplyName",vTable.getApplyEmployee().getName());
			oRow.setValue("ApplyId", vTable.getApplyEmployee().getId());
			oRow.setValue("itemName", iter.getName());
			oRow.setValue("style", iter.getOwner().getName());
			oRow.setValue("styleId", iter.getOwner().getId());
			oRow.setValue("typeId", iter.getResourceType());
			oRow.setValue("type", iter.getResourceTypeText());
			oRow.setValue("remark", iter.getRemark());	
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
	
	/**培训需求申请生效列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryActiveApplyTrainRequestList(HttpServletRequest request) {
		
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * Integer.parseInt(request.getParameter("rows"));
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		List<ResourceItem> itemList = null;

		List<String> oFitlerList = new ArrayList<String>();

		oFitlerList.add("E.table.state  =" +  String.valueOf( TableState.OK.value ));

		CommTree oRoot = commTreeDao.findById("9");//查询视频库的根节点
		
		List<CommTree> oChildList = new ArrayList<CommTree>();
		oRoot.getAllChildrenList(oChildList);
		String strid = "";
		for (CommTree iter : oChildList) {
			if (strid.isEmpty()) {
				strid = " \'" + iter.getId() + "\'";
			} else {
				strid += ", \'" + iter.getId() + "\'";
			}
		}
		oFitlerList.add("E.owner.id  in (" + strid + ")");
		
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.table.id like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("applyname") != null && !request.getParameter("applyname").toString().isEmpty()) {
			oFitlerList.add("E.employee.name like \'%" + request.getParameter("applyname") + "%\'");
		}
		
			
		String order = "";
		if (request.getParameter("sidx").toString().equals("id")) {
			order = " order by E.table.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by E.table.initTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("ApplyName")) {
			order = " order by E.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("itemName")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.resourceType " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("style")) {
			order = " order by E.owner.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord").toString();
		}
		
		itemList = dao.findByHQL(
				"from ResourceItem as E " + TableHelper.buildfilter(oFitlerList, true) + order, ResourceItem.class,
				nStartIndex, nRowsCount);

		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from ResourceItem  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());
		

		for (ResourceItem iter : itemList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getTable().getId());
			Employee creater=employeeDao.findById(iter.getTable().getCreateTableEmployeeID());
			oRow.setValue("creater", creater.getName());
			oRow.setValue("createrId", creater.getId());
			oRow.setValue("createTime", iter.getTable().getInitTime().toString());
			oRow.setValue("itemId", iter.getId());
			ApplyVideoTable vTable =dao.findById(iter.getTable().getId(),ApplyVideoTable.class);
			oRow.setValue("ApplyName",vTable.getApplyEmployee().getName());
			oRow.setValue("ApplyId", vTable.getApplyEmployee().getId());
			oRow.setValue("itemName", iter.getName());
			oRow.setValue("style", iter.getOwner().getName());
			oRow.setValue("styleId", iter.getOwner().getId());
			oRow.setValue("typeId", iter.getResourceType());
			oRow.setValue("type", iter.getResourceTypeText());
			oRow.setValue("remark", iter.getRemark());	
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getAllUser() {
		JSONObject backJson=new JSONObject();
		JSONArray backArray=new JSONArray();
		List<Employee> employees=employeeDao.findByHQL("from Employee");
		for (Employee employee : employees) {
			JSONObject userJson=new JSONObject();
			if(employee.getCode().equals("0")) {
				continue;
			}
			userJson.put("user_id", employee.getId());
			userJson.put("name", employee.getName());
			backArray.add(userJson);
		}
		backJson.put("data", backArray);
		return backJson;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getAllTask() {
		return courseServer.getAllTask();
	}
	public JSONObject putTaskScore(JSONObject params) {
		
		return courseServer.putTaskScore(params);
	}
	public void updateDepart(Session session, String  id) {
		// TODO Auto-generated method stub 
			JSONObject param = new JSONObject();
			param.put("id", id);
			
			TrainWebReportJobTask.getInstance().addEvent(session , WebReportEvent.UPDATEDEP, param); 
	}
	public void sendEvent(Session session, JSONObject param)
	{
		TrainWebReportJobTask.getInstance().addEvent(session , WebReportEvent.UPDATE_EMPLOYEE_INFO, param); 
	}
	public void sendPublicEvent(Session session, JSONObject param)
	{
		param.put("type","publish");
		TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.TRAINSYSTEM_PUBLIC, param); 
	}
	public void sendInductPublicEvent(Session session, JSONObject param)
	{
		TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.TRAININDUCTIONSYSTEM_PUBLIC, param); 
	}
	public void sendCompleteEvent(Session session, JSONObject param)
	{
		param.put("type","complete");
		TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.UPDATE_EMPLOYEE_CONPLETEINFO, param); 
	}
	//学习项目任务完成
	public void sendSGCompleteEvent(Session session, JSONObject param)
	{
		param.put("type","complete");
		TrainWebReportJobTask.getInstance().addEvent(session ,WebReportEvent.STUDYGROUP_EMPLOYEE_CONPLETEINFO, param); 
	}
	
	public void updateQuarters(Session session, String  id) {
		// TODO Auto-generated method stub 
			JSONObject param = new JSONObject();
			param.put("id", id);
			
			 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATEQUARTERS, param); 
	}
	
	public void updateAllReports(Session session) {
		// TODO Auto-generated method stub 
			JSONObject param = new JSONObject();

			 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.INIT, param); 
	}
	
	public void updateTrainBasicReport(Session session, String  id) {
		
		JSONObject param = new JSONObject();
		param.put("id", id);
		TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param); 
	}
	public void updateTrainBasicReport(Session session, String id, String eId) {
		JSONObject param = new JSONObject();
		param.put("id", id);
		param.put("eId", eId);
		TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param); 
		
	}
	@Autowired
	private  RedisStringUtil redisStringUtil;

	@Autowired
	private  RedisMapUtil redisMapUtil;
	
	public void addBulkRequest(String indexName, String id, BulkRequest bulkRequest) {
		try {
			// 删除ES中数据
			SearchRequest searchRequest = new SearchRequest(indexName);
			SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
			QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", id);
			sourceBuilder.query(queryBuilder);
			searchRequest.source(sourceBuilder);
			SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
			for (SearchHit hit : searchResponse.getHits().getHits()) {
				String documentId = hit.getId();
				bulkRequest.add(new DeleteRequest(indexName).id(documentId));
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
	}
 
	public JSONObject forceDeleteTrainObject(HttpServletRequest request) {
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();
			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
			BulkRequest bulkRequest = new BulkRequest();
			for (int i = 0; i < ary.size(); ++i) {
				//courseDao.delete(ary.getString(i));
				String trainId=ary.getString(i);
				TrainBasic trainBasic=dao.findById( oSession,trainId,TrainBasic.class);
				if(trainBasic != null){
					//手动解除关联关系
					trainBasic.forceDelete(oSession,dao,this.getMediator());
					dao.delete(oSession,trainBasic);
					if (trainBasic instanceof Course) {
						addBulkRequest("course_index", ary.getString(i), bulkRequest);
					} else if (trainBasic instanceof Examination) {
						addBulkRequest("examination_index", ary.getString(i), bulkRequest);
					} else if (trainBasic instanceof Questionnaire) {
						addBulkRequest("questionnaire_index", ary.getString(i), bulkRequest);
					} else if (trainBasic instanceof TrainClass) {
						addBulkRequest("trainclass_index", ary.getString(i), bulkRequest);
					}
//					else if (trainBasic instanceof StudyGroup) {
//						this.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0569");
//					}
				}
			}
			try {
				if (bulkRequest.numberOfActions() > 0) {
					BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
					logger.info("bulkResponse = " + bulkResponse);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			redisStringUtil.delete("DataCenter_trainingOverview");

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				ep.printStackTrace();
				StringWriter wr=new StringWriter();
				ep.printStackTrace(new PrintWriter(wr,true));
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
			}
		}catch (Exception ep) {
			ep.printStackTrace();
			StringWriter wr=new StringWriter();
			ep.printStackTrace(new PrintWriter(wr,true));
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	/**返回所有培训记录--信息化定制
	 * @param param
	 * @return
	 */
	//	请求参数
	//	JSON字符串 
	//	参数	描述	类型	默认值	备注
	//	start	记录的开始时间	date		格式2020-10-10
	//	end	记录的结束时间	date		格式2020-10-10
	//
	//	返回参数
	//	data：JSON数组
	//	参数	描述	类型	默认值	备注
	//	user_code	人员编码	string		
	//	c_id	课程id	string		与考试id只有一项有值
	//	e_id	考试id	string		与课程id只有一项有值
	//	e_times	考试次数	int	0	
	//	e_result	考试成绩	float	0	保留一位小数
	//	train_data	培训日期	date		格式2020-10-10
	//	train_time	培训时长	long	0	单位为秒
	//	train_type	培训类型	int		0为考试 1为课程
	//	train_state	是否合格	Boolean	false	
	//	remark	备注			
	//
	//	data_compare:JSON数组 当前全部的课程与考试对象
	//	参数	描述	类型	默认值	备注
	//	id	课程或考试id	string		
	//	type	判断课程还是考试	int		0为考试 1为课程
	public JSONObject getAllRecordInfo(String param) {
		
		return reportServer.getAllRecordInfo(param);
	}
	/**预警培训信息
	 * @param start
	 * @param end
	 * @return
	 */
	public JSONObject getIndicatorRecords(String start,String end,String code) {
		
		JSONObject data=new JSONObject();
		JSONObject dataResponse=new JSONObject();
		List<CourseMemberAnswer> objs=new ArrayList<CourseMemberAnswer>();
		List<Course> courses=new ArrayList<Course>();
		try {
			
			Date startTamp=start==null?TypeUtils.castToDate(0):TypeUtils.castToDate(start);
			
			Date endTamp=end==null?TypeUtils.castToDate("2999-12-29"):TypeUtils.castToDate(end);
			if(code!=null) {
				objs=dao.findByHQL(dao.getSession(),"from CourseMemberAnswer as Q where Q.lastupdateTime>=?0 and Q.lastupdateTime<=?1 and employee.department.code=?2", CourseMemberAnswer.class,startTamp,endTamp,code);
			}else {
				objs=dao.findByHQL(dao.getSession(),"from CourseMemberAnswer as Q where Q.lastupdateTime>=?0 and Q.lastupdateTime<=?1", CourseMemberAnswer.class,startTamp,endTamp);
			}
			courses=dao.findByHQL(dao.getSession(),"from Course as Q where Q.type.shareInfo=1 and Q.createTime>=?0 and Q.createTime<=?1 and (Q.isTemplate = 0 or Q.isTemplate is null) and Q.isPart=0", Course.class,startTamp,endTamp);
		} catch (Exception e) {
			dataResponse.put("error", "Date Trainsform Faild"+e.getMessage());
			return dataResponse;
		}
		
		Map<Integer,Double> trainTime=new HashMap<Integer,Double>();
		Map<Integer,Double> trainCount=new HashMap<Integer,Double>();
		Double totalCount=0d;
		Double totalTime=0d;
		for (CourseMemberAnswer cw : objs) {
			Course course=cw.getCourse();
			CommTree type=course.getType();
			if(type.getShareInfo()!=null&&type.getShareInfo()) {
				
				int defaultIndex=type.getParent().getChildrenList().indexOf(type);
				
				if(trainTime.get(defaultIndex)==null) {
					trainTime.put(defaultIndex,0d);
				}
				trainTime.put(defaultIndex, trainTime.get(defaultIndex)+cw.getUseTime());
				totalTime+=cw.getUseTime();
			}
			
		}
		for (Course course : courses) {
			
			CommTree type=course.getType();
			
			int defaultIndex=type.getParent().getChildrenList().indexOf(type);
			
			if(trainCount.get(defaultIndex)==null) {
				trainCount.put(defaultIndex,0d);
			}
			trainCount.put(defaultIndex, trainCount.get(defaultIndex)+1);
			totalCount++;
		}
		data.put("E1", 0d);//公司培训教育时间比
		data.put("E2", 0d);//车间（部门、分厂）级教育培训时间比
		data.put("E3", 0d);//班组级教育培训时间比
		data.put("D1", 0d);//公司级教育培训数量
		data.put("D2", 0d);//车间（部门、分厂）级教育培训数量
		data.put("D3", 0d);//班组级教育培训数量
		if(trainTime.size()>0&&totalTime>0) {
			Set<Integer> timeSet=trainTime.keySet();
			for (Integer integer : timeSet) {
				data.put("E"+(integer+1), trainTime.get(integer)!=null?trainTime.get(integer)/totalTime:0);//公司培训教育时间比
			}
		}
		if(trainCount.size()>0&&totalCount>0) {
			Set<Integer> countSet=trainCount.keySet();
			for (Integer integer : countSet) {
				data.put("D"+(integer+1), trainCount.get(integer));//培训教育数量
			}
		}
		dataResponse.put("code", 0);
		dataResponse.put("data", data);
		
		return dataResponse;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteRepositoryPaper(HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));

		for (int i = 0; i < ary.size(); ++i) {
			
			String id=ary.getString(i);
			
			ExaminationPaper examinationPaper=dao.findById(id,ExaminationPaper.class);
			
			if (examinationPaper.getCourseTaskExaminationList().size()!=0) {
				
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1738")+"");
			}
			try {
				dao.delete(examinationPaper);
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	
	public void updateEmployeeNsate(Session session, String id) {
		JSONObject param = new JSONObject();
		param.put("id", id);
		TrainWebReportJobTask.getInstance().addEvent(session , WebReportEvent.UPDATEEMPLOYESTATE, param); 
	}
	@Autowired
	InductionObserverTask iOb;
	@Autowired
	InductionSystemTimeIntevalTask itt;
	public void addInductionEvent(String id) {
		iOb.addStack(id);
	}
	public void addInductionEvent(String id, String did, String qid) {
		
		if(did==null&&qid==null) {
			addInductionEvent(id);
		}else {
			iOb.addChangeStacks(new InductionEmpChangeItem(id, did, qid));
		}
	}
	public void sendDateValidateEvent(Session oSession, JSONObject param) {
		
		TrainWebReportJobTask.getInstance().addEvent(oSession , WebReportEvent.TRAININDUCTIONSYSTEM_Validate, param); 
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void createCompleteCredit(Session session,InductionSystemTraining train,Employee emp,TrainBasic trainbasic) {
			 //发送培训完成事件
			 JSONObject param=new JSONObject();
			 param.put("id", emp.getId());
			 param.put("tid", trainbasic.getId());
			 if(train != null) {
				 Optional<InductionCredit> oc= train.getCredits().stream().filter(x->x.getTrainbasic().equals(trainbasic)&&x.getEmployee().equals(emp)&&x.validate()&&!x.getAbandoned()).findFirst();
				 if(oc.isPresent()) {
					 oc.get().setOverTime(new Timestamp(System.currentTimeMillis()));
					 //每次完成任务、满足完成条件都发送完成事件、无论是否已经获得认证
					 this.sendCompleteEvent(session,param);
					 return;
				 }
				 InductionCredit ic=train.creatInductionCredit(emp);
				 dao.save(session, ic);
			 }			 
			 this.sendCompleteEvent(session,param);
	}
	//学习项目任务完成
	public void createSGTaskComplete(Session session,Employee emp,TrainBasic trainbasic) {
		//发送培训完成事件
		JSONObject param=new JSONObject();
		param.put("id", emp.getId());
		param.put("tid", trainbasic.getId());
 		this.sendSGCompleteEvent(session,param);
	}
	
	public List<Employee> authorityRangeFilter(String authCode){
		List<String> filterList = new ArrayList<String>();
		
		JSONObject ret = CommonHelper.createAuthorityFilterByCode(authCode,this.mediator, "E");	 
		 	
		List<Employee> employeeFilters=new ArrayList<Employee>();
		if(!ret.containsKey(Authority.isaddmin)){ 		
			 filterList.add(ret.getString("cmd"));
			 employeeFilters=dao.findByHQL("from Employee as E " + TableHelper.buildfilter(filterList, true) , Employee.class);
		}
		return employeeFilters;
	}
	
	public ResponseEntity<byte[]> downloadStuModule(HttpServletRequest request) throws IOException {

		ServletContext servletContext = request.getServletContext();
		String realPath = servletContext.getRealPath("/trainWeb/template/student_import_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", "students_information_import_model.xlsx");    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
	}
	public ResponseEntity<byte[]> downloadTrainReocrdModule(HttpServletRequest request) throws IOException {

		String realPath = "/trainWeb/template/json/trainHistory_import"+CommonHelper.getModuleFileLanguageType(request)+".json";//得到文件所在位置
		
		return downloadModule(request.getServletContext(),realPath,"trainHistory_import.json");
	}
	public ResponseEntity<byte[]> downloadModule(ServletContext servletContext,String path,String responseName) throws IOException {

		HttpHeaders headers = new HttpHeaders();    
		
		String realPath = servletContext.getRealPath(path);//得到文件所在位置
		
		File file = new File(realPath);
		
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		
		headers.setContentDispositionFormData("attachment", responseName);    
		
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
	}
 
		
	//导入学员数据文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile(MultipartFile fromFile, HttpServletRequest request) {

		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();
		// 设置文件上传路径
		String filePath =GlobalInfo.getImportEmployeesFilePath();//获取文件的上传目录
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		if(!fileSuffix.equals(".xls") && !fileSuffix.equals(".xlsx")){
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1447")+"xls"+LangHelper.getMessage("auto_1448")+"xlsx"+LangHelper.getMessage("auto_684")+"");
		}
		// 判断并创建上传用的文件夹
		File file = new File(filePath);
		if (!file.exists()) {
			file.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		fileName=UUID.randomUUID() + fileSuffix;//重新设置文件名
		file = new File(filePath, fileName);
		try {
			// 写入文件
			fromFile.transferTo(file);

			//读取Excel文件
			FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
			List<List<Object>> list;
			list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);

			if(list.size() == 0){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1449")+"");
			}

			//读取完后删除文件
			try{
				File destFile =new File(filePath, fileName);
				destFile.delete();
			}catch(Exception e){
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1450")+"");
			}			

			//提前获取人员Map
			Map<String,Employee> emplyoeesMap=new HashMap<String, Employee>();
			//人员名称、编码的集合
			Map<String,List<String>> empNameCodeMap=new HashMap<String, List<String>>();

			List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee and (E.deleted is null or E.deleted = 0) ",Employee.class);
			for(Employee emp : oEmployeetList){
				emplyoeesMap.put(emp.getCode(), emp);

				if(empNameCodeMap.containsKey(emp.getName())) {
					empNameCodeMap.get(emp.getName()).add(emp.getCode());
				}else {
					List<String> codeList=new ArrayList<String>();
					codeList.add(emp.getCode());
					empNameCodeMap.put(emp.getName(), codeList);
				}

			}

			//记录每行对应的人员
			Set<Employee> rowEmpSet = new HashSet<Employee>();

			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			for(int i = 0; i< list.size();i++) {		
				rowErrorMsg="";
				//获取每行数据
				String lname="";//人员名称
				String lcode="";//人员编号
				try{

					lname=list.get(i).size() >0 ? list.get(i).get(0).toString().trim() : "";
					//判断必填项是否有效，若无效则退出流程
					if( lname.isEmpty()){
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_16")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}
				}catch(Exception e){
					e.printStackTrace();
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}

				lcode=list.get(i).size() >1 ? list.get(i).get(1).toString().trim() : "";
				if(!lname.isEmpty()){
					if(empNameCodeMap.containsKey(lname) ) {
						if( empNameCodeMap.get(lname).size() >1) {//有重名

							if(lcode == null || lcode.isEmpty()){//编码未填写
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("3000_35")+"("+lname+")"+
										LangHelper.getMessage("z_0288")+empNameCodeMap.get(lname).toString()+";&nbsp;&nbsp;";
							}else {
								//编码是否正确
								if( !empNameCodeMap.get(lname).contains(lcode)) {
									rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+	LangHelper.getMessage("z_0289")+
											empNameCodeMap.get(lname).toString()+";&nbsp;&nbsp;";
								}else {
									rowEmpSet.add( emplyoeesMap.get(lcode));
								}
							}
						}else {
							// 编码是否正确
							if(!empNameCodeMap.get(lname).contains(lcode)) {
								rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+ LangHelper.getMessage("x_0075")+
										empNameCodeMap.get(lname).toString()+";&nbsp;&nbsp;";
							} else {
								rowEmpSet.add(emplyoeesMap.get(empNameCodeMap.get(lname).get(0)));
							}
						}
					}else {
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("4000_16")+"(<span style='color:#FF0000;font-weight:bold;'>"+lname+"</span>)"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}
				}
		 


				if(!rowErrorMsg.isEmpty()){//行信息不为空则将信息添加到段落
					errorMsg+="<p>"+rowErrorMsg+"</p>";
				}
			}
			if(!errorMsg.isEmpty()){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}

			String importType= request.getParameter("importType");

			switch (importType) {
			case "fromExam":
				return examinationServer.importStudentsDataFile(request, rowEmpSet);

			case "fromCourse":
				return courseServer.importStudentsDataFile(request, rowEmpSet);

			case "fromTrainClass":
				return trainClassServer.importStudentsDataFile(request, rowEmpSet);
				
			case "fromStudyGroup" :
				return studyGroupServer.importStudentsDataFile(request, rowEmpSet);

			case "fromTalentTrain":
				return talentTrainServer.importStudentsDataFile(request, rowEmpSet);

			case "fromCreditPoint":
				return creditPointServer.importStudentsDataFile(request, rowEmpSet);

			case "fromCompetition":
				return competitionServer.importStudentsDataFile(request, rowEmpSet);

			case "fromAuthority":
				return this.importStudentsDataFile(request, rowEmpSet);

			default:
				break;
			}		  

		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}
		return 	 OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1745")+"");		
	}
	public JSONObject importTrainRecordsDetails(String param) throws IOException {
		
		return reportServer.importTrainRecordsDetails(param); 
	}
	public void sendExternalSyncEvent(Session session, JSONObject param) {
		
		session.getTransaction().registerSynchronization(new Synchronization() {
			@Override
			public void beforeCompletion() {
				
			}
			@Override
			public void afterCompletion(int status) {
				
				dao.getMqSend().send(ExternalSystemCallbackReceiver.exchangeName,"", param);
			}

		});
	}
	public void sendExternalSyncEvent(Session session, JSONObject param, MQEvent exam) {
		param.put("event", exam);
		sendExternalSyncEvent(session,param);
	}
	public JSONObject mqArk(HttpServletRequest request) {
		if(request.getParameter("param")!=null) {
			JSONObject param=JSONObject.parseObject(request.getParameter("param"));
			MQEvent event=MQEvent.valueOf(param.getString("event"));
			String id=param.getString("tid");
			redisStringUtil.delete(event.toString()+id);
		}
		return 	OperResult.CreateResult(OperResult.Success);		
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject openOrClose(HttpServletRequest request) {

		JSONArray ids =  JSONArray.parseArray(request.getParameter("ids").toString());		
		if(ids != null){
			
			String errorMsg="";
			
			for (int i = 0; i < ids.size(); ++i) {
			
				String rowErrorMsg="";
				
				TrainBasic course = dao.findById(ids.getString(i), TrainBasic.class);
				
				if(request.getParameter("state").toString().equals("0"))//结案
				{
					course.setIsClose(true);
					
			        Map<String, Object> map=new HashMap<>();
					map.put("id", course.getId());
					
					JSONObject resultObj= null;
					if(course instanceof Course) {
						resultObj=this.courseServer.publishOrStop(new ParameterRequestWrapper(request, map));
					}else if(course instanceof Examination) {
						resultObj=this.examinationServer.publishOrStopExamination(new ParameterRequestWrapper(request, map),course.getId());
					}else if(course instanceof TrainClass) {
						resultObj=this.trainClassServer.publishOrStop(new ParameterRequestWrapper(request, map));
					}else if(course instanceof Questionnaire) {
						resultObj=this.questionnaireServer.publishOrSteopQuestionnaire(new ParameterRequestWrapper(request, map));
					} else if (course instanceof StudyGroup) {
						resultObj = this.studyGroupServer.publishOrStop(new ParameterRequestWrapper(request, map));
					} else if (course instanceof TechTalentPlan) {
						resultObj = this.talentTrainServer.publishOrStop(new ParameterRequestWrapper(request, map));
					} else if (course instanceof CreditGoods) {
						resultObj = this.creditMallServer.publishOrStop(new ParameterRequestWrapper(request, map));
					} else if (course instanceof CreditPoint) {
						resultObj = this.creditPointServer.publishOrStop(new ParameterRequestWrapper(request, map));
					} else if (course instanceof CompProcess) {
						resultObj = this.competitionServer.publishOrStop(new ParameterRequestWrapper(request, map));
					}

					if(resultObj != null && resultObj.getString("result").equals(OperResult.Failed)) {//操作失败
						String name = course.getName() != null ? course.getName() : course.getCommonName();
						rowErrorMsg += name + "(" + LangHelper.getMessage("auto_638") + "："+course.getCode()+ ")，" + LangHelper.getMessage("x_0269") + ":<span style='color:#FF0000;font-weight:bold;'>"+resultObj.getString("param")+"</span>"+";&nbsp;&nbsp;";
 					}
				}
				else
				{
					course.setIsClose(false);
				}
				
				this.redisStringUtil.deleteRefKey (RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						TrainBasic.class.getSimpleName(), course.getId() ) );
				
				if(!rowErrorMsg.equals("")){
					errorMsg+="<p>"+rowErrorMsg+"</p>";
				}
				
			}
			
			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>" + LangHelper.getMessage("x_0270") + ":</span></p>"+errorMsg);//all  line
			}
			
		}
		return OperResult.CreateResult(OperResult.Success,ids.toString());
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyQuestionnaire(HttpServletRequest request, MultipartFile fromFile) throws Exception {

		String id=request.getParameter("id");
		
		Questionnaire questionnaire=questionnaireDao.findById(id);

		Questionnaire c_questionnaire=questionnaire.copy(dao.getSession(),dao, false );
		
 		c_questionnaire.Update(request,fromFile, baseDaoNoGenerics);

 		c_questionnaire.setState(Questionnaire.State.nopublish);
 		 		
 		questionnaireDao.save(c_questionnaire);
 		
		if(request.getParameter("type") != null && request.getParameter("type").equals("forCourse"))
		{
			Course course = dao.findById(request.getParameter("ownerid"), Course.class);
			course.getCourseQuestionnaireList().add(c_questionnaire);
			c_questionnaire.setPart(true);
			c_questionnaire.setCourse(course);
		}
		this.mediator.addLog(GlobalInfo.getUserInfo(), "z_0517");

		return OperResult.CreateResult(OperResult.Success);
	}
	public void sendWSMsg(Session session, JSONObject obj) {

		session.getTransaction().registerSynchronization(new Synchronization() {
			@Override
			public void beforeCompletion() {

			}
			@Override
			public void afterCompletion(int status) {

				try {

					JSONObject oobj=new JSONObject();
					oobj.put("host", "localClient");
					oobj.put("type", obj.getString("type"));
					oobj.put("taskId", obj.getString("taskId"));	
					oobj.put("content", obj.toJSONString());	
					oobj.put("subProcess", obj.get("subProcess") != null ? obj.getString("subProcess") : "");	
					
					WsSessionManager.sendInfo(obj.getString("remoteIP"), oobj.toJSONString());
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

		});


	}
	
	public boolean checkInnerLecturer(String eid) {
		return  this.trainResourceServer.checkInnerLecturer(eid);
	}
	
	
	public void updateCourseReport(Session session, String id, String eId, String answerid) {
		this.courseServer.updateCourseReport(session, id, eId, answerid);
	}


	public void submitPanoTask(HttpServletRequest request) {
		this.courseServer.synCoursePanoTask(request);
	}
	
	public void sendLoginEvent(Session oSession, JSONObject param) {
		oSession.getTransaction().registerSynchronization(new Synchronization() {
			@Override
			public void beforeCompletion() {
			}

			@Override
			public void afterCompletion(int status) {
				param.put("event", WebReportEvent.LOGIN);
				dao.getMqSend().send(ReportJobTaskReceiver.exchangeName, "", param);
			}
		});
	}

	/**
	 * 添加管理员成员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addAuthorityMember(HttpServletRequest request) {
		Set<String> existEmployeeIds = new HashSet<String>();
		List<AuthorityMember> existAuthorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		for (AuthorityMember authorityMember : existAuthorityMemberList) {
			if (authorityMember.getEmployee() != null) {
				existEmployeeIds.add(authorityMember.getEmployee().getId());
			}
		}
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			if (existEmployeeIds.contains(data.getString("id"))) {
				continue;
			}
			AuthorityMember authorityMember = new AuthorityMember();
			authorityMember.setEmployee(dao.findById(data.getString("id"), Employee.class));
			dao.save(authorityMember);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 添加管理员成员——部门
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addAuthorityMember_Department(HttpServletRequest request) {
		List<AuthorityMember> existAuthorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			// 过滤已经添加的成员
			boolean flag = false;
			for (AuthorityMember authorityMember : existAuthorityMemberList) {
				if (authorityMember.getDepartment() != null && authorityMember.getDepartment().getId().equals(data.getString("id"))) {
					flag = true;
					break;
				}
			}
			if (flag) {
				continue;
			}
			AuthorityMember authorityMember = new AuthorityMember();
			Department department = dao.findById(data.getString("id"), Department.class);
			authorityMember.setDepartment(department);
			dao.save(authorityMember);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 添加管理员成员——职位
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addAuthorityMember_Quarters(HttpServletRequest request) {
		List<AuthorityMember> existAuthorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			// 过滤已经添加的成员
			boolean flag = false;
			for (AuthorityMember authorityMember : existAuthorityMemberList) {
				if (authorityMember.getQuarters() != null && authorityMember.getQuarters().getId().equals(data.getString("id"))) {
					flag = true;
					break;
				}
			}
			if (flag) {
				continue;
			}
			AuthorityMember authorityMember = new AuthorityMember();
			Quarters quarters = dao.findById(data.getString("id"), Quarters.class);
			authorityMember.setQuarters(quarters);
			dao.save(authorityMember);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
		Set<String> existEmployeeIds = new HashSet<String>();
		List<AuthorityMember> existAuthorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		for (AuthorityMember authorityMember : existAuthorityMemberList) {
			if (authorityMember.getEmployee() != null) {
				existEmployeeIds.add(authorityMember.getEmployee().getId());
			}
		}
		for (Employee employee : employeeSet) {
			if (existEmployeeIds.contains(employee.getId())) {
				continue;
			}
			AuthorityMember authorityMember = new AuthorityMember();
			authorityMember.setEmployee(employee);
			dao.save(authorityMember);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 查询管理员成员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryAuthorityMember(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;

		List<AuthorityMember> authorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		String name = request.getParameter("filter_name") != null ? request.getParameter("filter_name") : "";
		authorityMemberList = authorityMemberList.stream().filter(
				q -> (name.isEmpty() || q.getName().contains(name))).collect(Collectors.toList());
		total = authorityMemberList.size();
		List<DataRow> dataRowList = new ArrayList<>();
		for (AuthorityMember authorityMember : authorityMemberList) {
			DataRow dataRow = dataTable.newRow();
			dataRow.setValue("id", authorityMember.getId());
			dataRow.setValue("eid", authorityMember.getMemberIdInSystem());
			dataRow.setValue("name", authorityMember.getName());
			dataRow.setValue("type", authorityMember.getTypeText());
			dataRow.setValue("createTime", authorityMember.getCreatetime() != null ? CommonHelper.formatData(authorityMember.getCreatetime(), "yyyy-MM-dd HH:mm:ss") : "");
			dataRowList.add(dataRow);
		}
		String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
		String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
		Comparator<DataRow> comparator = null;
		if (sidx.equals("name")) {
			comparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					return o1.getValue("name").toString().compareTo(o2.getValue("name").toString());
				}
			};
		}
		if (sidx.equals("type")) {
			comparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					return o1.getValue("type").toString().compareTo(o2.getValue("type").toString());
				}
			};
		}
		if (sidx.equals("createTime")) {
			comparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					return o1.getValue("createTime").toString().compareTo(o2.getValue("createTime").toString());
				}
			};
		}
		if (comparator != null) {
			if (sord.equals("desc")) {
				comparator = comparator.reversed();
			}
			dataRowList.sort(comparator);
		}
		for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
			dataTable.addRow(dataRowList.get(i));
		}

		return TableHelper.createJsonFromTable(request, dataTable, total);
	}

	/**
	 * 删除管理员成员
	 * @param request
	 * @return
	 */
	public JSONObject deleteAuthorityMember(HttpServletRequest request) {
		try(Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				AuthorityMember authorityMember = dao.findById(session, id, AuthorityMember.class);
				if (authorityMember == null) {
					authorityMember = dao.findByPrimaryParamater(session, "from AuthorityMember where employee.id=?0", AuthorityMember.class, id);
				}
				dao.delete(session, authorityMember);
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
			return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 当前登录人员是否有管理端权限
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject hasAdminAuthority() {
		Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		
		if(employee.isAdmin()){
			return OperResult.CreateResult(OperResult.Success, "true");
		}
		
		List<AuthorityMember> authorityMemberList = dao.findByHQL("from AuthorityMember", AuthorityMember.class);
		for (AuthorityMember authorityMember : authorityMemberList) {
			if (authorityMember.hasMember(employee)) {
				return OperResult.CreateResult(OperResult.Success, "true");
			}
		}

		return OperResult.CreateResult(OperResult.Success, "false");
	}
	public boolean hasRefMember(Session session, String roleId) {   
	
		if (StringUtils.isBlank(roleId)){
			return false;
		}
		
		String roleCondition =  " Q.roleGroup.id in ('" + roleId + "')";

		String cmd = "from MemberBasic as Q where "+roleCondition;

		// 设置参数，以防止SQL注入
		Query ems=session.createQuery(cmd);
		 
		List<MemberBasic> list=ems.getResultList();

		return list != null && list.size() > 0;
	}
	
	
	public JSONObject getOperDataTree(HttpServletRequest request) {
		
		if(StringUtils.isNotBlank(GlobalInfo.getJJOtsOpersAddreess())){
			// 创建 WebSocket 客户端并连接
			JJSHWebSocketClient client = new JJSHWebSocketClient(URI.create(GlobalInfo.getJJOtsOpersAddreess()));
			
			if(client == null || client.getSession() == null ){
				return OperResult.onlyCreateResult(OperResult.Failed,"result is null");
			}
			
			String plugxFx=  System.currentTimeMillis() + "_" + UUID.randomUUID();
			
			String flag0 = "connect_" +plugxFx;
			String lang = "zh-CN"; 
			String messageToSend0 = String.format("{\"cmd\":\"connect\",\"flag\":\"%s\",\"lang\":\"%s\"}", flag0, lang);
			client.sendMessageAndWait(messageToSend0); // 发送消息并等待响应
			
			String flag = "openProject_" + plugxFx;
			String projectName = "OperDB"; 
			String messageToSend1 = String.format("{\"cmd\":\"openProject\",\"flag\":\"%s\",\"projectName\":\"%s\",\"type\":\"1\"}", flag, projectName);
			client.sendMessageAndWait(messageToSend1); // 发送消息并等待响应
			
			String flag2 = "queryMalfunctionTree_" + plugxFx;
 			String messageToSend2 = String.format("{\"cmd\":\"queryCfg\",\"flag\":\"%s\",\"subCmd\":\"queryMalfunctionTree\"}", flag2);
			String queryMalfunctionTree = client.sendMessageAndWait(messageToSend2); // 发送消息并等待响应
			 			
			client.closeConnection();
			
			if(StringUtils.isNotBlank(queryMalfunctionTree)){
				return OperResult.onlyCreateResult(OperResult.Success, queryMalfunctionTree);
			}
		}
		return OperResult.onlyCreateResult(OperResult.Failed,"result is null");
	}
}
