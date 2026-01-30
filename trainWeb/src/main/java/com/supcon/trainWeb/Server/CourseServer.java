package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableOperResult;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.WordUtil;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.JavaOpenfireUtil;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.ScheduledTask;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.Visitor;
import com.supcon.organizeEntity.VisitorCompany;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.CommTreeDao;
import com.supcon.trainWeb.Dao.CourseDao;
import com.supcon.trainWeb.Dao.CourseMemberAnswerDao;
import com.supcon.trainWeb.Dao.CourseMemberDao;
import com.supcon.trainWeb.Dao.CourseTaskAnswerBaseDao;
import com.supcon.trainWeb.Dao.CourseTaskBaseDao;
import com.supcon.trainWeb.Dao.CourseTaskMarkDao;
import com.supcon.trainWeb.Dao.CourseTaskQuestionDao;
import com.supcon.trainWeb.Dao.ExaminationPaperDao;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Dao.PanoSceneDao;
import com.supcon.trainWeb.Dao.PanoramicTrainDao;
import com.supcon.trainWeb.Entity.ApplyAddCourseTable;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseExaminationAnswer;
import com.supcon.trainWeb.Entity.CourseLectureComment;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.CourseOTSTrainAnswer;
import com.supcon.trainWeb.Entity.CourseOTSTrainMemberCfg;
import com.supcon.trainWeb.Entity.CourseOffineTaskResource;
import com.supcon.trainWeb.Entity.CourseOfflineAnswer;
import com.supcon.trainWeb.Entity.CourseOfflineAnswerAttach;
import com.supcon.trainWeb.Entity.CourseOverallComment;
import com.supcon.trainWeb.Entity.CourseSimTrainAnswer;
import com.supcon.trainWeb.Entity.CourseTaskAnswerBase;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskBlock;
import com.supcon.trainWeb.Entity.CourseTaskComment;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.CourseTaskMark;
import com.supcon.trainWeb.Entity.CourseTaskOTSExam;
import com.supcon.trainWeb.Entity.CourseTaskOTSTrain;
import com.supcon.trainWeb.Entity.CourseTaskOTSTrainPractice;
import com.supcon.trainWeb.Entity.CourseTaskOffline;
import com.supcon.trainWeb.Entity.CourseTaskPano;
import com.supcon.trainWeb.Entity.CourseTaskPanoAnswer;
import com.supcon.trainWeb.Entity.CourseTaskQuestion;
import com.supcon.trainWeb.Entity.CourseTaskQuestionAnswer;
import com.supcon.trainWeb.Entity.CourseTaskQuestionnaire;
import com.supcon.trainWeb.Entity.CourseTaskQuestionnaireAnswer;
import com.supcon.trainWeb.Entity.CourseTaskScorm;
import com.supcon.trainWeb.Entity.CourseTaskSimTrain;
import com.supcon.trainWeb.Entity.CourseTaskVideo;
import com.supcon.trainWeb.Entity.CourseTaskVirtual;
import com.supcon.trainWeb.Entity.CourseTaskWord;
import com.supcon.trainWeb.Entity.CourseTeachingComment;
import com.supcon.trainWeb.Entity.CourseVideoItem;
import com.supcon.trainWeb.Entity.CourseVirtualAnswer;
import com.supcon.trainWeb.Entity.CreditGoods;
import com.supcon.trainWeb.Entity.CreditPoint;
import com.supcon.trainWeb.Entity.ESCourse;
import com.supcon.trainWeb.Entity.ExamTaskEmployeeRunState;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.MemberReportItem;
import com.supcon.trainWeb.Entity.OTSTrainAdvDegreeFault;
import com.supcon.trainWeb.Entity.OTSTrainAdvGenFault;
import com.supcon.trainWeb.Entity.OTSTrainAnswerReport;
import com.supcon.trainWeb.Entity.OTSTrainBase;
import com.supcon.trainWeb.Entity.OTSTrainCfg;
import com.supcon.trainWeb.Entity.OTSTrainCondition;
import com.supcon.trainWeb.Entity.OTSTrainStandardFault;
import com.supcon.trainWeb.Entity.PanoScene;
import com.supcon.trainWeb.Entity.PanoramicTrain;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.ResourceItem;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.TaskContentComment;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainPlan;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.AdvancedFault_Enum;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainBase_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainPState_enum;
import com.supcon.trainWeb.Entity.enumClass.Report_type;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;
import com.supcon.trainWeb.Entity.enumClass.WordType;
import com.supcon.trainWeb.JobTaskReceiver.ExaminationMessageReceiver;
import com.supcon.trainWeb.JobTaskReceiver.SystemLogMessageReceiver;
import com.supcon.trainWeb.JobTaskReceiver.VideoWmMessageReceiver;
import com.supcon.trainWeb.Websocket.WsSessionManager;
import org.apache.commons.io.FileUtils;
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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


@Component
public class CourseServer {

	@Autowired
	public TrainWebServer trainWebServer;
	@Autowired
	private ExaminationServer examinationServer;
	@Autowired
	private CourseTaskQuestionDao courseTaskQuestionDao;
	
	@Autowired
	private CourseTaskMarkDao courseTaskMarkDao;
	

	@Autowired
	private CourseDao courseDao;
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private CommTreeDao commTreeDao;
	@Autowired
	private CourseMemberDao courseMemberDao;

	@Autowired
	private CourseTaskBaseDao courseTaskBaseDao;

	@Autowired
	private CourseMemberAnswerDao courseMemberAnswerDao;

	@Autowired
	private ExaminationPaperDao examinationPaperDao;

	@Autowired
	private BaseDaoNoGenericsImp baseDaoNoGenerics;
	@Autowired
	private CourseTaskAnswerBaseDao courseTaskAnswerBaseDao;
	@Autowired
	private ExaminationReportDao examinationReportDao;
	@Autowired
	private DistributionBase distribute;
	
	@Autowired
	private PanoramicTrainDao panoramicTrainDao;
	@Autowired
	private PanoSceneDao panoSceneDao;
	@Autowired
	private RestHighLevelClient restHighLevelClient;

//	@Autowired
//	private OTSTrainTemDao otsTrainTemDao;
	private final Logger logger = LoggerFactory.getLogger(CourseServer.class);
	
	public JSONObject deleteCourse(HttpServletRequest request) {
		// TODO Auto-generated method stub

		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();
			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
			BulkRequest bulkRequest = new BulkRequest();
			for (int i = 0; i < ary.size(); ++i) {
				//courseDao.delete(ary.getString(i));
				String courseId=ary.getString(i);		
				Course course=dao.findById( oSession,courseId,Course.class);			
				if(course  != null){
					//培训实施计划表中删除时通过缓存读取的对象不正确course.getTrainPlanActiveTable() 为空，数据库中有外键关联
					/*if(course.getTrainPlanActiveTable() != null){//关联 培训计划申请实施表
						return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1652"));
					}*/
					TrainPlan tp=course.getTrainPlan();
					if(tp!= null){
						tp.getCourseSet().remove(course);
						dao.update(oSession,tp);
					}
					for(Lecturer lec :course.getLecturerList()){
						lec.getCourseList().remove(course);
						dao.update(oSession,lec);
					}
					
					List <CourseOverallComment>  commentArray =course.getCourseOverallCommentSet() != null ? course.getCourseOverallCommentSet().stream().collect(Collectors.toList()) : 
						new ArrayList<CourseOverallComment>();
			 		
					for(int j= commentArray.size()-1 ; j> 0; j--) {
						CourseOverallComment comment = commentArray.get(j);

						Iterator<TaskContentComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
						while(itemTaskContentCommentIter.hasNext()){
							TaskContentComment item = itemTaskContentCommentIter.next();
							itemTaskContentCommentIter.remove();
							dao.delete(oSession,item);
						}
						
						Iterator<CourseTeachingComment> itemCourseTeachingCommentIter=comment.getCourseTeachingCommentSet().iterator();
						while(itemCourseTeachingCommentIter.hasNext()){
							CourseTeachingComment item = itemCourseTeachingCommentIter.next();
							if(item.getLecturer() != null && item.getLecturer().getCourseTeachingComment() != null) {
								item.getLecturer().getCourseTeachingComment().remove(item);
								dao.update(oSession,item.getLecturer());
							}
							item.setCourseOverallComment(null);
							itemCourseTeachingCommentIter.remove();
							dao.delete(oSession,item);
						}
						
						comment.getCourse().getCourseOverallCommentSet().remove(comment);
						dao.delete(oSession,comment);
					}
					
					
					if(course.getCourseReportItem() != null)
					{
						course.getCourseReportItem().setCourse(null);
						dao.update(oSession, course.getCourseReportItem());
						dao.delete(oSession,course.getCourseReportItem());	
						course.setCourseReportItem( null);
					}
					List<MemberReportItem> mList=course.getMemberReportList(oSession, dao);
					for (MemberReportItem memberReportItem : mList) {
						
						dao.delete(oSession,memberReportItem);
					}
					if(course.getPanoramicTrainSet() != null) {
						List<PanoramicTrain> paList= course.getPanoramicTrainSet().stream().collect(Collectors.toList());
						for( PanoramicTrain train : paList) {
							course.getPanoramicTrainSet().remove(train);
							train.deleteAllRef(dao,dao.getSession());
						}
					}				
					
					course.forceDelete(oSession, baseDaoNoGenerics,trainWebServer.getMediator());
					dao.delete(oSession,course);	
					{
						//添加删除课程日志
						this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "deleteCourse");
					}

					// 删除ES中数据
					SearchRequest searchRequest = new SearchRequest("course_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", courseId);
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						bulkRequest.add(new DeleteRequest("course_index", "_doc", documentId));
					}
				}
			}
			if (bulkRequest.numberOfActions() > 0) {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
				logger.info("bulkResponse = " + bulkResponse);
			}
			redisStringUtil.delete("DataCenter_trainingOverview");
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1652"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		 
		return OperResult.CreateResult(OperResult.Success);
	}

	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditCourse(HttpServletRequest request, MultipartFile fromFile) {

		// TODO Auto-generated method stub
		Course course ;
		
		JSONObject oldCourse=new JSONObject();
		
		if (request.getParameter("id") != null  &&  courseDao.findById(request.getParameter("id")) != null ) {//编辑课程
			 course =courseDao.findById(request.getParameter("id"));
			 oldCourse=course.getJsonData();
		}else{
			course = new Course();
			course.setCode(GlobleCodeMsg.getInstance().getMaxCourseStr(baseDaoNoGenerics,baseDaoNoGenerics.getSession()) );
			course.setId(UUID.randomUUID().toString());
		}
		if (StringUtils.isNotBlank(request.getParameter("name")) && (StringUtils.isBlank(request.getParameter("id")) || !course.getName().equals(request.getParameter("name")))) {
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from Course as E where E.name = \'" + request.getParameter("name") + "\' and E.isPart = 0").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0739"));
			}
		}
		course.Update(request, fromFile,baseDaoNoGenerics);
		
		courseDao.save(course);
		String fileUrl="";
		if (course.getImgServerPath() != null) {
			String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
					+"://" + request.getServerName()//服务器地址 
					+ ":" + CommonHelper.getServerPort(request) //端口号 
					+ request.getContextPath() //应用名称，如果应用名称为
					; //请求参数	        
			//fileUrl=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 	
			fileUrl=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());

		}
		JSONObject obj=new JSONObject();
		obj.put("courseID", course.getId());
		obj.put("fileUrl", fileUrl);
		this.updateCourseReport(courseDao.getSession(),course.getId(),null,null);
		
		//操作日志--国际国际化转换，auto_2515=编辑课程 3000_89=创建课程
		JSONArray logParams=new JSONArray();
		String logDesc="auto_2515";
		ESCourse esCourse = new ESCourse();
		esCourse.setId(course.getId());
		esCourse.setCode(course.getCode());
		esCourse.setName(course.getName());
		esCourse.setType(course.getType() != null ? course.getType().getName() : "");
		esCourse.setCreateBy(course.getCreater().getName());
		esCourse.setCreateTime(course.getCreateTime());
		if (request.getParameter("id") != null  &&  courseDao.findById(request.getParameter("id")) != null ) {//编辑课程
			boolean flag = false;
			//只显示被修改过的属性
			if(!oldCourse.get("code").equals(course.getCode())) {
				logParams.add("4000_43"+":"+oldCourse.get("code")+"-->"+course.getCode());
				flag = true;
			}
			if(!oldCourse.get("name").equals(course.getName())) {
				logParams.add("auto_2028"+":"+oldCourse.get("name")+"-->"+course.getName());
				flag = true;
			}
			if(!oldCourse.get("typeid").equals(course.getType().getId())) {
				logParams.add("auto_2386"+":"+oldCourse.get("type")+"-->"+course.getType().getName());
				flag = true;
			}
			if(!oldCourse.get("lectures").equals(course.getLectureString())) {
				logParams.add("auto_1659"+":"+oldCourse.get("lectures")+"-->"+course.getLectureString());
			}
			//培训计划空判断
			//if(!oldCourse.get("trainPlan").equals(course.getTrainPlan())) {
				//logParams.add(LangHelper.getMessage("auto_2517")+":"+oldCourse.get("lectures")+"-->"+course.getLectureString());		
			//}
			if(!oldCourse.get("score").equals(course.getScore())) {
				logParams.add("auto_2517"+":"+oldCourse.get("score")+"-->"+course.getScore());
			}
			if (flag) {
				try {
					SearchRequest searchRequest = new SearchRequest("course_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", course.getId());
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						UpdateRequest updateRequest = new UpdateRequest("course_index", "_doc", documentId);
						updateRequest.doc(JSON.toJSONString(esCourse), XContentType.JSON);
						UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
						logger.info("updateResponse = " + updateResponse);
					}
				} catch (Exception e) {
					e.printStackTrace();
					logger.error(e.getMessage());
				}
			}
		}else{
			logParams.add("4000_43"+":"+course.getCode());
			logParams.add("auto_2028"+":"+course.getName());
			logParams.add("auto_2386"+":"+course.getType().getName());
			logParams.add("auto_1659"+":"+course.getLectureString());
			logParams.add("auto_2517"+":"+course.getScore());
			logDesc="3000_89";
			// 存入ES
			try {
				IndexRequest indexRequest = new IndexRequest("course_index", "_doc");
				indexRequest.source(JSON.toJSONString(esCourse), XContentType.JSON);
				IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
				logger.info("indexResponse = " + indexResponse);
			} catch (Exception e) {
				e.printStackTrace();
				logger.error(e.getMessage());
			}
		}
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc,logParams.toJSONString());
		redisStringUtil.delete("DataCenter_trainingOverview");
		
		return OperResult.CreateResult(OperResult.Success,obj.toString());
	}

	public EmployeeDao getEmployeeDao() {
		return employeeDao;
	}

	public void setEmployeeDao(EmployeeDao employeeDao) {
		this.employeeDao = employeeDao;
	}

	public CommTreeDao getCommTreeDao() {
		return commTreeDao;
	}

	public void setCommTreeDao(CommTreeDao commTreeDao) {
		this.commTreeDao = commTreeDao;
	}
	
	
	

	public ExaminationServer getExaminationServer() {
		return examinationServer;
	}


	public void setExaminationServer(ExaminationServer examinationServer) {
		this.examinationServer = examinationServer;
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject selectCourse(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
//		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
//				* Integer.parseInt(request.getParameter("rows"));
//		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);		
		
		List<Course> courseList = null;

		List<String> oFitlerList = new ArrayList<String>();
		
		if (request.getParameter("fromType") != null && !request.getParameter("fromType").isEmpty() && request.getParameter("fromType").equals("forPublishCourse") ) {
			nRowsCount = 10;//只显示十条数据
		}
		
		
		Boolean isVerssion=request.getParameter("verssionId")!= null && !request.getParameter("verssionId").isEmpty();
 
		String strFilterAdminCourse="";
		if(request.getParameter("auth_range") != null && !request.getParameter("auth_range").isEmpty())
		{
				
			JSONObject ret =	CommonHelper.createAuthorityFilterByCode(request.getParameter("auth_range"), this.trainWebServer.getMediator(), "E.employee");
			  
			 if(!ret.containsKey(Authority.isaddmin))
			 {
				  List<String> courseIdList =	dao.getSession().createSQLQuery("select course0_.id as col_0_0_ from Course course0_  where '"+GlobalInfo.getUserInfo()
					+"' in (select adminset1_.Employee_id from Course_Employee adminset1_ where course0_.id=adminset1_.Course_id)" ).list();
			
				  for(String iter : courseIdList)
				  {
					  if(strFilterAdminCourse.isEmpty())
					  {
						  strFilterAdminCourse = "\'"+ iter +"\'";
					  }
					  else
					  {
						  strFilterAdminCourse += ",\'"+ iter +"\'";
					  }
				  }
				  
				  if(!strFilterAdminCourse.isEmpty())
				  {
					  strFilterAdminCourse = " E.id in ("+ strFilterAdminCourse+")";
				  }
				  
				  List<String> fitlerOrLister = new ArrayList<String>();
				  fitlerOrLister.add(strFilterAdminCourse);
				  
				  
					 fitlerOrLister.add(ret.getString("cmd"));
					 oFitlerList.add( TableHelper.buildOrfilter(fitlerOrLister) );
			 }
			 
			
 
	
		}
		
		Employee curEmployee = null;
		
		if (request.getParameter("empid") != null && !request.getParameter("empid").toString().isEmpty()) {//筛选指定人的课程
			 curEmployee = dao.findById(request.getParameter("empid"), Employee.class);
		}else{
			 curEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		}
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").toString().isEmpty()) {
			oFitlerList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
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
		
		oFitlerList.add(" E.isPart=0 ");
		if (request.getParameter("state") != null && !request.getParameter("state").toString().isEmpty()) {
			if (!request.getParameter("state").equals("-1")) {
				if(request.getParameter("checkAllState")!=null){
					oFitlerList.add("(E.state=" + request.getParameter("state")+ " or E.ownerTrainClass!=null) ");
				}else{
					oFitlerList.add("E.state=" + request.getParameter("state"));
				}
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
		if (request.getParameter("openstate") != null && !request.getParameter("openstate").toString().isEmpty()) {

			if (!request.getParameter("openstate").equals("-1")) {
				oFitlerList.add("E.isOpen=" + request.getParameter("openstate"));
			}
		}
				
		 
		
		if (request.getParameter("planId") != null && !request.getParameter("planId").toString().isEmpty()) {
				oFitlerList.add("E.trainPlan.id ='" + request.getParameter("planId")+"'");
		}

		if(request.getParameter("filters") != null &&!request.getParameter("filters").isEmpty() )
		{
			JSONObject filter = JSONObject.parseObject(request.getParameter("filters"));
			
			List<String> cmdList = new ArrayList<String>();
			
		    JSONArray rules = 	filter.getJSONArray("rules") != null ? 	filter.getJSONArray("rules") : new JSONArray();

		    for(int i=0; i<rules.size(); ++i)
		    {
		    	JSONObject rule = rules.getJSONObject(i);
		    	
		    	if(rule.getString("field").equals("isopentext"))
		    	{
		    		if( rule.getString("data").equals(LangHelper.getMessage("auto_676")))
		    		{
		    			cmdList.add(" E.isOpen =1");
		    		}
		    		else
		    		{
		    			cmdList.add(" E.isOpen =0");
		    		}
		    	}
		    	if(rule.getString("field").equals("score"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.score =" + rule.getString("data") );
		    			
		    		}
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" E.score !=" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" E.score <=" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" E.score <" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" E.score >" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" E.score >=" + rule.getString("data") );
		    		}
		    		
		    	}
		    	if(rule.getString("field").equals("end"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.endTime = \'" + rule.getString("data") +"\'");
		    			
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" E.endTime < \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" E.endTime <= \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" E.endTime > \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" E.endTime >= \'" + rule.getString("data") +"\'");
		    		}
		    		
		    	}
		    	
		    	
		    	if(rule.getString("field").equals("start"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.startTime = \'" + rule.getString("data") +"\'");
		    			
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" E.startTime < \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" E.startTime <= \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" E.startTime > \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" E.startTime >= \'" + rule.getString("data") +"\'");
		    		}
		    		
		    	}
		    	
		    	
		    	
		    	if(rule.getString("field").equals("creatertime"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.createTime = \'" + rule.getString("data") +"\'");
		    			
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" E.createTime < \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" E.createTime <= \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" E.createTime > \'" + rule.getString("data") +"\'");
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" E.createTime >= \'" + rule.getString("data") +"\'");
		    		}
		    		
		    	}
		    	
		    	
		    	
		    	if(rule.getString("field").equals("creater"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.employee.name =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.employee.name like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	if(rule.getString("field").equals("type"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.type.name =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.type.name like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	if(rule.getString("field").equals("state"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			if(rule.getString("data").equals(LangHelper.getMessage("auto_1670")))
		    			{
		    			cmdList.add(" E.state =1");
		    			}
		    			else
		    			{
		    				cmdList.add(" E.state =0");
		    			}
		    			
		    		}
		    		 
		    	}
		    	if(rule.getString("field").equals("isClose"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			if(rule.getString("data").equals(LangHelper.getMessage("auto_676")))
		    			{
		    			cmdList.add(" E.isClose =1");
		    			}
		    			else
		    			{
		    				cmdList.add(" E.isClose =0");
		    			}
		    			
		    		}
		    		 
		    	}

		    	if(rule.getString("field").equals("trainPlanActiveId"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.trainPlanActiveTable.id =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.trainPlanActiveTable.id like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	if(rule.getString("field").equals("goal"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.goal =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.goal like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	if(rule.getString("field").equals("code"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.code =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.code like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	if(rule.getString("field").equals("name"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" E.name =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" E.name like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    }
		    
		    if(filter.getString("groupOp").equals("AND"))
		    {
		    
		    	for(String iter : cmdList)
		    	{
		    		oFitlerList.add(iter);
		    	}
		    }
		    if(filter.getString("groupOp").equals("OR"))
		    {
		     
		    	
		     
		    		oFitlerList.add(TableHelper.buildOrfilter(cmdList));
		    	 
		    }
		    
		    
		    
			
		}
		
		boolean filterCouse=true;//是否过虑课程的标识
		
		
		
		if (request.getParameter("selecttype") != null && !request.getParameter("selecttype").toString().isEmpty()) {
			
			if(request.getParameter("selecttype").equals("forcenter"))
			{
				oFitlerList.add("E.isOpen != 0");	
				oFitlerList.add("E.state = 1");	
				oFitlerList.add("(E.isClose = 0 or E.isClose is null)");	
				filterCouse=false;//课程中心不过滤课程
			} 	
			else	if(request.getParameter("selecttype").equals("forTemplate"))
			{				
				oFitlerList.add("E.isTemplate = 1");	
			 
			}else	if(request.getParameter("selecttype").equals("forOTSCourse"))//合盛硅业查询发布的课程
			{				
				oFitlerList.add("(E.isClose is null  or E.isClose=0 )");
				oFitlerList.add("E.state= 1 ");
			}
			
			
		}
		else
		{
			oFitlerList.add("(E.isTemplate = 0 or E.isTemplate is null)");	
		}
		
		//过滤没有权限的课程
		if( filterCouse &&  ! this.trainWebServer.getMediator().hasAuthority("2001_OTSmgr_37") ){//判断当前账号是否有管理课程的权限，管理员不过滤课程
			oFitlerList.add("((E.isCommon is null or E.isCommon  =0) or  E.employee.id = '"+GlobalInfo.getUserInfo()+"' or   S.id= '"+GlobalInfo.getUserInfo()+"' )");
		}
		
		
		if (request.getParameter("startTime") != null && !request.getParameter("startTime").toString().isEmpty()) {
			oFitlerList.add(" E.startTime >= \'" + request.getParameter("startTime") +"\'" );
	   }
		
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").toString().isEmpty()) {
			oFitlerList.add(" E.endTime <= \'" + request.getParameter("endTime") +"\'" );
	   }
		
		if (request.getParameter("applyTrainPlanActivefilter") != null && !request.getParameter("applyTrainPlanActivefilter").toString().isEmpty()) {
			oFitlerList.add("E.trainPlanActiveTable.id like \'%" + request.getParameter("applyTrainPlanActivefilter") + "%\'");
		}
		
		if (request.getParameter("creater") != null && !request.getParameter("creater").toString().isEmpty()) {
			oFitlerList.add("E.employee.name like \'%" + request.getParameter("creater") + "%\'");
		}
		/*Set<String> departRange=new HashSet<String>();
		if(request.getParameter("auth_range")!=null&&trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth_range"), departRange)){
			
			StringBuilder depHql=new StringBuilder();
			if(departRange.size()>0) {
				for (String id : departRange) {
					
					if(depHql.length()==0) {
						depHql.append("'");
					}else {
						depHql.append(",'");
					}	
					depHql.append(id).append("'");
				}
				oFitlerList.add("E.employee.department.id in ( "+ depHql + " )");
			}
		}*/
		String order = "";

		if (request.getParameter("sidx").toString().equals("creatertime")) {
			order = " order by E.createTime " + request.getParameter("sord").toString();
		}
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
		if (request.getParameter("sidx").toString().equals("trainPlanActiveId")) {
			order = " order by E.trainPlanActiveTable.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("score")) {
			order = " order by E.score " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").equals("isCommontext")) {
			order = " order by E.isCommon " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").equals("isopentext")) {
			order = " order by E.isOpen " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").equals("start")) {
			order = " order by E.startTime " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").equals("end")) {
			order = " order by E.endTime " + request.getParameter("sord");
		}
		if (request.getParameter("sidx").equals("planName")) {
			order = " order by E.trainPlan.name " + request.getParameter("sord");
		}
		if(oFitlerList.size() > 0 && !strFilterAdminCourse.isEmpty())
		{
			strFilterAdminCourse = " or " +strFilterAdminCourse;
		}
		courseList = courseDao.findByHQL("Select distinct E from Course as E  left join E.adminSet S  " + TableHelper.buildfilter(oFitlerList, true) +order,
				nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt(courseDao
				.findCountByHQL("select count(distinct E) from Course  as E left join E.adminSet S " + TableHelper.buildfilter(oFitlerList, true) )
				.toString());

		//筛选指定人的课程
		String searchEmpId= request.getParameter("empid") != null && !request.getParameter("empid").isEmpty() ? request.getParameter("empid") :GlobalInfo.getUserInfo();
		Set<String> applyingCourseIds=getAllApplyingCourseSet(dao,searchEmpId);
		
		String courseUrl = CommonHelper.getServerScheme(request)//当前链接使用的协议
        	    +"://" + request.getServerName()//服务器地址 
        	    + ":" +CommonHelper.getServerPort(request) //端口号 
        	    +"/mainFrame/index?courseId="; //地址 
		
		  boolean needEmployeeDetail =  StringUtils.isNotBlank(request.getParameter("selecttype")) &&  request.getParameter("selecttype").equals("forOTSCourse") ;
		  boolean needHasIn =  StringUtils.isNotBlank(request.getParameter("selecttype")) &&  request.getParameter("selecttype").equals("forcenter") ;
		for (int i = 0; i < courseList.size(); i++) {
			Course course=courseList.get(i);
			DataRow oRow = oTable.newRow();
			if(course.getHistoryVession().size()>0&&!isVerssion) {
				course=course.getHistoryVession().get(course.getHistoryVession().size()-1);
			}
			oRow.setValue("courseUrl", courseUrl+""+course.getId());
			oRow.setValue("code", course.getCode());
			oRow.setValue("id", course.getId());
			oRow.setValue("name", course.getName());
			if(needHasIn){
				boolean hasIn = curEmployee !=null ? course.hasMember(curEmployee) : false;		
				oRow.setValue("hasin", hasIn);
			}
			boolean hasApply = applyingCourseIds.contains(course.getId());
			oRow.setValue("hasapply", hasApply);
			
			oRow.setValue("isClose", course.getIsClose()?"0":"1");
			oRow.setValue("start", course.getStartTime() == null?"":CommonHelper.formatData(course.getStartTime(),"yyyy-MM-dd HH:mm"));
			oRow.setValue("end", course.getEndTime() == null?"":CommonHelper.formatData(course.getEndTime(),"yyyy-MM-dd HH:mm") );
			
			if(course.getType() != null)
			{
				oRow.setValue("type", course.getType().showCompleteContractor());
				oRow.setValue("typeid", course.getType().getId());
			}
			
			oRow.setValue("wf", (course.getWfid() == null || course.getWfid().isEmpty())?"":  LangHelper.getMessage(  trainWebServer.getMediator().getWorkFlowNameById(course.getWfid()) ));
			oRow.setValue("wfid",  course.getWfid() );
			String lecturerids="";
			String lecturer="";
			
			for(Lecturer Liter : course.getLecturerList())
			{
				if(lecturer.equals(""))
				{
					//lecturer = Liter.getAlias()+(Liter.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",Liter.getInnerLecturer().getName()));// 根据存储的资源文件key获取
					lecturer = Liter.getAlias();// 根据存储的资源文件key获取
					lecturerids = Liter.getId();
				}
				else
				{
					lecturerids+="##"+  Liter.getId();
					//lecturer +=","+ Liter.getAlias()+(Liter.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",Liter.getInnerLecturer().getName()));// 根据存储的资源文件key获取
					lecturer +=","+ Liter.getAlias();// 根据存储的资源文件key获取

				}
			}
			
			oRow.setValue("lecturer", lecturer);
			oRow.setValue("lecturerids", lecturerids);
			if(course.getTrainPlanActiveTable() != null){
				oRow.setValue("trainPlanActiveId", course.getTrainPlanActiveTable().getId());		
			}
			oRow.setValue("isopentext", course.isOpen?""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"");
			oRow.setValue("isopen", course.isOpen?"1":"0");
			oRow.setValue("score", course.getScore()== 0 ? "" : course.getScore());
			oRow.setValue("goal", course.getGoal());
			oRow.setValue("state", course.getStateText());
			oRow.setValue("creater", course.getEmployee() == null ? "" : course.getEmployee().getName());
			oRow.setValue("remark", course.getRemark());
			oRow.setValue("creatertime", course.getCreateTime() == null ? "" : course.getCreateTime().toString());
				//操作列返回值json数组，构造src参数
				JSONObject operParam=new JSONObject();
				//返回封面路径
				operParam.put("public", course.getState().ordinal());
				
			
			String str="";
			if (course.getImgServerPath() != null) {
				
				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
		        	    +"://" + request.getServerName()//服务器地址 
		        	    + ":" + CommonHelper.getServerPort(request) //端口号 
		        	    + request.getContextPath() //应用名称，如果应用名称为
		        	  ; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 
				str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
				
				if(str == null || str.isEmpty()) {
					str="/mainFrame/trainWeb/img/default.jpg";
				}
				
		       oRow.setValue("fileUrl", str);//文件URL地址
		       oRow.setValue("filePath", course.getImgServerPath());//文件相对路径		
			}else{
				oRow.setValue("fileUrl", "/mainFrame/trainWeb/img/default.jpg");//文件URL地址
			    oRow.setValue("filePath", "");//文件相对路径
			}			
			operParam.put("imgUrl", str);
			oRow.setValue("oper", operParam.toJSONString());
			
			if (course.getTrainPlan() != null) {
				oRow.setValue("planName", course.getTrainPlan().getPlanTypeText()+":"+course.getTrainPlan().getName());
				oRow.setValue("planId", course.getTrainPlan().getId());
			}
			oRow.setValue("verssion", course.getParent()!=null?course.getParent().getHistoryVession().lastIndexOf(course)+1:0);
			
			oRow.setValue("isCommontext", course.getIsCommon() != null && course.getIsCommon()?""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"");
			oRow.setValue("isCommon", course.getIsCommon() != null && course.getIsCommon() ?"1":"0");
		
			oRow.setValue("coursehour", course.getCourseHour());
			
			
			if(needEmployeeDetail) {
				
				
				String courseLecturerkey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_lecturer_"+course.getId());
				
				String courseLecturerkeyResult =this.redisStringUtil.get(courseLecturerkey);
				if(StringUtils.isNotBlank(courseLecturerkeyResult)) {
					oRow.setValue("lecturersdetail", courseLecturerkeyResult);
				}else {
					String basicInfoKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_basicKey_"+course.getId());//关联基本信息的缓存
					//关联缓存
					this.redisStringUtil.createRefKey(basicInfoKey,courseLecturerkey);
					
					String lecDetails="";
					for(Lecturer lecture : course.getLecturerList())
					{
						if(lecDetails.isEmpty()) {
							lecDetails += lecture.lecturerInfoDetail();
						}else {
							lecDetails += ";"+ lecture.lecturerInfoDetail();
						}
					}
					oRow.setValue("lecturersdetail", lecDetails);
					this.redisStringUtil.set(courseLecturerkey,lecDetails,RedisUtilBase.ONEWEEK);

				}
				
				String courseUserkey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_"+course.getId());
				String courseUserkeyResult =this.redisStringUtil.get(courseUserkey);
				if(StringUtils.isNotBlank(courseUserkeyResult)) {
					oRow.setValue("usersdetail", courseUserkeyResult);
				}else {
					String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+course.getId());//关联学员信息的缓存
					//关联缓存
					this.redisStringUtil.createRefKey(userRefKey,courseUserkey);

					List<Employee>  allEmployeeList =	course.getEmployeeMemberListex();
					JSONArray details= new JSONArray();
					for(Employee emp : allEmployeeList) {
						details.add( emp.userInfoDetail());
					}
					oRow.setValue("usersdetail", details.toJSONString());
					this.redisStringUtil.set(courseUserkey,details.toJSONString(),RedisUtilBase.ONEWEEK);
				}

			}			
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject basicinfo(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Course course = courseDao.findById(request.getParameter("id"));

		JSONObject ret = new JSONObject();
		ret.put("name", course.getName());
		ret.put("remark", course.getRemark());
		ret.put("type", course.getType().showCompleteContractor());
		ret.put("typeid", course.getType().getId());
		ret.put("score", course.getScore());
		ret.put("goal", course.getGoal());
		ret.put("wfid", course.getWfid());
		ret.put("wf",(course.getWfid() == null || course.getWfid().isEmpty())?"":  LangHelper.getMessage(  trainWebServer.getMediator().getWorkFlowNameById(course.getWfid()) ));
		ret.put("isOpen", course.isOpen?"1":"0");
		ret.put("isCommon", course.getIsCommon() != null && course.getIsCommon()  ? "1" : "0");//前面的数据，默认公开
		ret.put("isflowTaskOrder", course.getIsflowTaskOrder() != null && course.getIsflowTaskOrder()  ? "1" : "0");
		
		ret.put("coursePerHour", course.getCoursePerHour() == null ? 45: course.getCoursePerHour() );
		
		ret.put("courseHour", course.getCourseHour());
		if (course.getStartTime() != null) {
			ret.put("starttime", course.getStartTime() == null?"":CommonHelper.formatData(course.getStartTime(),"yyyy-MM-dd HH:mm"));
		}
		if (course.getEndTime() != null) {
			ret.put("endtime", course.getEndTime() == null?"":CommonHelper.formatData(course.getEndTime(),"yyyy-MM-dd HH:mm"));
		}
		if (course.getLecturerList() != null) {
			String names="";
			String ids="";
			for(Lecturer le: course.getLecturerList()){
				//names +=	le.getAlias()+(le.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",le.getInnerLecturer().getName()))+",";
				names +=	le.getAlias()+",";//讲师名称不添加()
				ids +=le.getId()+"##";
			}
			ret.put("lecturerNames", names);
			ret.put("lecturerIds", ids);
		}
		
		if(course.getTrainPlan() != null){
			ret.put("planname", course.getTrainPlan().getPlanTypeText()+":"+course.getTrainPlan().getName());
			ret.put("planid", course.getTrainPlan().getId());
		}
		
		if (course.getImgServerPath() != null) {
			
			String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
	        	    +"://" + request.getServerName()//服务器地址 
	        	    + ":" +CommonHelper.getServerPort(request) //端口号 
	        	    + request.getContextPath() //应用名称，如果应用名称为
	        	  ; //请求参数	       
		//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 
			String str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
			
	       ret.put("fileUrl", str);//文件URL地址
	       ret.put("filePath", course.getImgServerPath());//文件相对路径
			
		}
		  ret.put("fixEmployee", course.getFixEmployee());
		  ret.put("fixEmpAdmin", course.getFixEmpAdmin());
		  ret.put("fixAdmin", course.getFixAdmin());
		
		  ret.put("state", course.getStateText());//发布状态
		  ret.put("trainType", course.getTrainType());//培训方式
		  ret.put("directDeal", course.getHandlersArray());
		  
		return ret;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateBasicinfo(HttpServletRequest request, MultipartFile fromFile) {
		
		Course course = courseDao.findById(request.getParameter("id"));

		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		boolean flag = false;
		if (!course.getName().equals(request.getParameter("name")) || !course.getType().getId().equals(request.getParameter("typeid"))) {
			flag = true;
		}
		course.setName(request.getParameter("name"));
		
		course.setRemark(request.getParameter("remark"));
		
		course.setGoal(request.getParameter("goal"));
		
		course.setWfid(request.getParameter("wfid"));
		
		course.isOpen = request.getParameter("isOpen").toString().equals("1");
		course.setIsCommon( request.getParameter("isCommon") !=null && request.getParameter("isCommon").toString().equals("1"));
		course.setIsflowTaskOrder( request.getParameter("isflowTaskOrder") !=null && request.getParameter("isflowTaskOrder").toString().equals("1"));
		
		course.setCoursePerHour( request.getParameter("coursePerHour") !=null ? Integer.valueOf( request.getParameter("coursePerHour").toString()  ) : Integer.valueOf(45) );
		
		course.setTrainType(request.getParameter("trainType")!=null?Integer.parseInt(request.getParameter("trainType")):0);
		
		
		
		if (request.getParameter("score") != null) {
			try {
				Double score=Double.parseDouble(request.getParameter("score"));
				if(!score.equals(course.getScore())) {
					if(course.getCourseMemberAnswerList().size()>0) {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0237"));
					}
				}
				course.setScore(Double.parseDouble(request.getParameter("score")));
			} catch (Exception e) {

			}
		}
		if (GlobalInfo.getUserInfo() == null) {
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1727")+"");
		}
		//course.setEmployee(getEmployeeDao().findById(GlobalInfo.getUserInfo()));
		course.setType(getCommTreeDao().findById((String) request.getParameter("typeid")));

		if (StringUtils.isNotBlank(request.getParameter("starttime"))) {
			try {
				course.setStartTime(CommonHelper.Paser((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e1) {
				// TODO Auto-generated catch block

			}
		}else {
			course.setStartTime(null);
		}
		if (StringUtils.isNotBlank(request.getParameter("endtime"))) {
			try {
				course.setEndTime(CommonHelper.Paser((String) request.getParameter("endtime"), "yyyy-MM-dd HH:mm"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block

			}
		}else {
			course.setEndTime(null);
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
				if(course.getImgServerPath() != null && !course.getImgServerPath().isEmpty()){
					DistributionBaseMgr.deleteFile(course.getImgServerPath());
					
					//File sourceFile=new File(DistributionBaseMgr.download("").getPath(),course.getImgServerPath());
					//if(sourceFile.exists()){
					//	sourceFile.delete();
					//}	
				}	
				course.setImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		if(request.getParameter("planid") != null && !request.getParameter("planid").isEmpty())
		{
			if(course.getTrainPlan() == null){
				TrainPlan tp=dao.findById(request.getParameter("planid"), TrainPlan.class);
				course.setTrainPlan(tp);
				tp.getCourseSet().add(course);
				dao.update(tp);
			}else{
				TrainPlan tp=course.getTrainPlan();
				tp.getCourseSet().remove(course);	
				dao.update(tp);
				TrainPlan tp2=dao.findById(request.getParameter("planid"), TrainPlan.class);
				course.setTrainPlan(tp2);
				dao.update(course);
				tp2.getCourseSet().add(course);
				dao.update(tp2);
			}
		}
		
		if (request.getParameter("lecturerids") != null) {			
			String[] jsonArray=request.getParameter("lecturerids").split("##");//取出id
			List<Lecturer> lecturerList=course.getLecturerList();			
			for(Lecturer lec:lecturerList){//删除讲师下的课程
				lec.getCourseList().remove(course);
				dao.update(lec);
			}
			lecturerList.clear();//删除课程下原来的讲师
			for (int i = 0; i < jsonArray.length; i++) {
				String id=jsonArray[i];
				Lecturer lecturer=dao.findById(id,Lecturer.class);
				if(lecturer==null) {
					continue;
				}
				lecturerList.add(lecturer);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
				dao.update(course);
				lecturer.getCourseList().add(course);
				dao.update(lecturer);
			}
		}
		if(request.getParameter("fixEmployee") != null){
			course.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if(request.getParameter("fixEmpAdmin") != null){
			course.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if(request.getParameter("fixAdmin") != null){
			course.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}
		//更新批阅人
		if (request.getParameter("directDeal") != null) {			
			JSONArray jsonArray=JSONArray.parseArray(request.getParameter("directDeal"));//取出id
			Set<Employee> deals=course.getHandlers();			
			deals.clear();//删除课程下原来的讲师
			for (int i = 0; i < jsonArray.size(); i++) {
				JSONObject dealid=jsonArray.getJSONObject(i);
				Employee emp=dao.findById(dealid.getString("id"),Employee.class);

				deals.add(emp);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
			}
			dao.update(course);
		}
		courseDao.update(course);
		redisStringUtil.delete("DataCenter_LearningRank");
		
		String basicInfoKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_basicKey_"+course.getId());//关联基本信息的缓存
		this.getRedisStringUtil().deleteRefKey(basicInfoKey);
		this.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Lecturer.class.getSimpleName()));
		if (flag) {
			// 更新ES数据
			ESCourse esCourse = new ESCourse();
			esCourse.setId(course.getId());
			esCourse.setCode(course.getCode());
			esCourse.setName(course.getName());
			esCourse.setType(course.getType() != null ? course.getType().getName() : "");
			esCourse.setCreateBy(course.getCreater().getName());
			esCourse.setCreateTime(course.getCreateTime());
			try {
				SearchRequest searchRequest = new SearchRequest("course_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", course.getId());
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				for (SearchHit hit : searchResponse.getHits().getHits()) {
					String documentId = hit.getId();
					UpdateRequest updateRequest = new UpdateRequest().index("course_index").id(documentId);
					updateRequest.doc(JSON.toJSONString(esCourse), XContentType.JSON);
					UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
					logger.info("updateResponse = " + updateResponse);
				}
			} catch (Exception e) {
				e.printStackTrace();
				logger.error(e.getMessage());
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querymember(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		String filter_name=request.getParameter("filter_name")==null?"":request.getParameter("filter_name");
		Course questionnaire = courseDao.findById(request.getParameter("id"));
		
		List<MemberBasic> nCourseMembers=questionnaire.getCourseMemberListEx().stream()
				.filter(q->filter_name.isEmpty()||q.getName().contains(filter_name)).collect(Collectors.toList());
		
		 nCourseMembers=nCourseMembers.stream().filter(q->q.getEmployee() == null || q.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());
		 
		nTotalCount = nCourseMembers.size();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
				&& i < nTotalCount; ++i) {
			DataRow oRow = oTable.newRow();

			CourseMember member =  dao.findById(nCourseMembers.get(i).getId(), CourseMember.class);

			oRow.setValue("id", member.getId());

			oRow.setValue("questionnaireid", member.getOwner().getId());

			oRow.setValue("type", member.getTypeText());

			oRow.setValue("name", member.getName());
			// oRow.setValue("state", member.getAnswerList().size() > 0 ?""+LangHelper.getMessage("auto_1729")+"":""+LangHelper.getMessage("unSubmit")+"" );
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	public JSONObject deleteMember(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();

			String ids = request.getParameter("ids");

			JSONArray dyary = JSONArray.parseArray(ids);

			String strids = "";
			for (int i = 0; i < dyary.size(); ++i) {

				// TODO Auto-generated method stub
				String id = dyary.getString(i);
		 
				CourseMember member = dao.findById(oSession,id,CourseMember.class);
				
				if(member==null) {
					//传递真实Employeeid
					member=dao.findByPrimaryParamater(oSession,"from CourseMember where employee.id=?0 or visitor.id=?1", CourseMember.class,id,id);
				}
				
				//已进行课程任务的成员，禁止删除
				Course course = dao.findById(oSession,request.getParameter("ownerid"),Course.class);
				if(course.getIsClose()) {
					
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
				};
				
				if(course.hasTaskAnswer(member)) {
					
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1730")+"");
				};
				
				course.getCourseMemberAllList().remove(member);

				member.setOwner(null);

				strids = course.getId();
				dao.delete(oSession, member);
				if(request.getParameter("callback")!=null) {
					
					JSONObject mQparam=new JSONObject();
					
					mQparam.put("tid",request.getParameter("tid"));
					mQparam.put("event",MQEvent.delCourseVisitor);
					//设置三天过期时间
					redisStringUtil.set(MQEvent.delCourseVisitor.toString()+request.getParameter("tid"), request.getParameter("ids"), 3*24*3600*1000);

					this.trainWebServer.sendExternalSyncEvent(oSession,mQparam);
				}
			}
			try {
				this.updateCourseReport(oSession, strids,null,null);
				transaction.commit();
				
				String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+strids);//关联学员信息的缓存
				this.getRedisListUtil().deleteRefKey(userRefKey);
				
				
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		} catch (Exception ep) {

			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}
		
		
		return OperResult.CreateResult(OperResult.Success);

	}

	/**
	 * 添加成员——人员/访客公共方法
	 * @param course
	 * @param id
	 * @param type
	 */
	public void addEmployeeMember(Course course, String id, String type) {
		CourseMember courseMember = new CourseMember();
		if (type.equals("employee")) {
			courseMember.setEmployee(employeeDao.findById(id));
		} else if (type.equals("visitor")) {
			courseMember.setVisitor(dao.findById(id, Visitor.class));
		}
		courseMemberDao.save(courseMember);
		course.getCourseMemberAllList().add(courseMember);
		courseMember.setOwner(course);
		courseDao.update(course);
	}

	/**
	 * 添加成员——部门/职位公共方法
	 * @param course
	 * @param id
	 * @param type
	 */
	public void addDepartmentMember(Course course, String id, String type) {
		CourseMember courseMember = new CourseMember();
		courseMember.setId(UUID.randomUUID().toString());
		if (type.equals("department")) {
			Department department = departmentDao.findById(id);
			courseMember.setDepartment(department);
		} else if (type.equals("quarters")) {
			Quarters quarters = dao.findById(id, Quarters.class);
			courseMember.setQuarters(quarters);
		} else if (type.equals("visitorCompany")) {
			VisitorCompany visitorCompany = dao.findById(id, VisitorCompany.class);
			courseMember.setCompany(visitorCompany);
		}
		courseMember.setOwner(course);
		courseMemberDao.save(courseMember);
		course.getCourseMemberAllList().add(courseMember);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Course oQuestionnaire = courseDao.findById(request.getParameter("id"));
		if(oQuestionnaire.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));
		
		List<MemberBasic> emList = oQuestionnaire.getCourseMemberAllList() ;
		Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
		for(MemberBasic member :  emList) {
			if(member.getEmployee() != null) {
				existEmpIds.add(member.getEmployee().getId());
			}
		}

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);
			
			if (existEmpIds.contains(temp.getString("id"))) {
				continue;
			}

			addEmployeeMember(oQuestionnaire, temp.getString("id"), "employee");
		}

		this.updateCourseReport(courseMemberDao.getSession(),oQuestionnaire.getId(),null,null);
		
		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+oQuestionnaire.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Department(HttpServletRequest request) {
		Course course = courseDao.findById(request.getParameter("id"));
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		List<MemberBasic> e_Members = course.getCourseMemberAllList();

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

			addDepartmentMember(course, temp.getString("id"), "department");
		}
		this.updateCourseReport(courseMemberDao.getSession(),course.getId(),null,null);
		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+course.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);
		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addquartersMember(HttpServletRequest request) {
		Course course = courseDao.findById(request.getParameter("id"));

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

			addDepartmentMember(course, temp.getString("id"), "quarters");
		}
		this.updateCourseReport(courseMemberDao.getSession(),course.getId(),null,null);
		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+course.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Visitor(HttpServletRequest request) {

		// TODO Auto-generated method stub
		Course oQuestionnaire = courseDao.findById(request.getParameter("id"));
		if(oQuestionnaire.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));

		String ids="";

		boolean reTrain=request.getParameter("reTrain")!=null;

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			boolean bfind = false;
			for (int j = 0; j < oQuestionnaire.getCourseMemberAllList().size(); ++j) {
				MemberBasic oCur = oQuestionnaire.getCourseMemberAllList().get(j);

				if (oCur.getVisitor() != null && oCur.getVisitor().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				if(reTrain) {
					//重置成绩
					oQuestionnaire.adandonRecord(redisStringUtil, dao.findById(temp.getString("id"),Visitor.class));
				}
				continue;
			}
			ids+=temp.getString("id");
			addEmployeeMember(oQuestionnaire, temp.getString("id"), "visitor");
		}
		if(request.getParameter("callback")!=null) {

			JSONObject mQparam=new JSONObject();

			mQparam.putAll(request.getParameterMap());

			//设置三天过期时间
			redisStringUtil.set(MQEvent.addCourseVisitor.toString(), request.getParameter("tid"), 3*24*3600*1000);

			dao.getMqSend().send("externalSystemExchange", "", mQparam);
		}

		this.updateCourseReport(courseDao.getSession(),oQuestionnaire.getId(),null,null);

		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+oQuestionnaire.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Company(HttpServletRequest request) {
		Course course = courseDao.findById(request.getParameter("id"));
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		List<MemberBasic> e_Members = course.getCourseMemberAllList();

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("department_ids"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的公司
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getCompany() != null && oCur.getCompany().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}

			addDepartmentMember(course, temp.getString("id"), "visitorCompany");
		}
		this.updateCourseReport(courseMemberDao.getSession(),course.getId(),null,null);

		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+course.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addorEditBlock(HttpServletRequest request) {
		if (StringUtils.isBlank(request.getParameter("name"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("4000_34") + LangHelper.getMessage("auto_1421"));
		}

		CourseTaskBlock oBlock = null;//

		if (request.getParameter("id") == null) {
			oBlock = new CourseTaskBlock();
		} else {
			oBlock = (CourseTaskBlock) courseTaskBaseDao.findById(request.getParameter("id"));
		}
		Course questionnaire = courseDao.findById(request.getParameter("courseTaskid"));
		
		if(questionnaire.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(questionnaire.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		oBlock.setTitle(request.getParameter("name"));
	
		if (request.getParameter("id") == null) {
			questionnaire.getCourseTaskBaseList().add(oBlock);

			courseTaskBaseDao.save(oBlock);
		} else {
			courseTaskBaseDao.update(oBlock);
		}
		this.updateCourseReport(courseTaskBaseDao.getSession(),questionnaire.getId(),null,null);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTask(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		String typeFilter=request.getParameter("type");
		
		 
		String nameFilter=request.getParameter("name");
		
		
		Course course = courseDao.findById(request.getParameter("id"));
		
		nTotalCount = course.getCourseTaskBaseList().size();		
		List<CourseTaskBase> courseBases=course.getCourseTaskBaseList().stream().
					filter(c->(nameFilter==null|| StringUtils.isNotBlank(c.getTitle()) && c.getTitle().contains(nameFilter))&&
							(typeFilter==null|| typeFilter.equals("0") || StringUtils.isNotBlank(c.getType()) && c.getType().contains(typeFilter))).collect(Collectors.toList());
		nTotalCount=courseBases.size();
		//for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < course.getCourseTaskBaseList().size(); ++i) {
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < courseBases.size(); ++i) {
			DataRow oRow = oTable.newRow();
			//CourseTaskBase CourseTask = course.getCourseTaskBaseList().get(i);
			CourseTaskBase CourseTask =  courseBases.get(i);

			if (CourseTask == null) {
				continue;
			}
			oRow.setValue("id", CourseTask.getId());
			oRow.setValue("no", i + 1);

			//oRow.setValue("type", CourseTask.getTypeText());
			oRow.setValue("type", CourseTask.getType());
			oRow.setValue("typetext",  LangHelper.getMessage( CourseTask.getType()));
			oRow.setValue("name", CourseTask.getTitle());
			
			oRow.setValue("oper", CourseTask.getUpdateParam());
			
			oRow.setValue("mustdo", CourseTask.getMustDone());
			
			oRow.setValue("weight", CourseTask.getWeight());
			
			oRow.setValue("profile", CourseTask.getProfile());
			
			oRow.setValue("trainRequire", CourseTask.getTrainReuirements());

			
			if(CourseTask.getFinishtype() == 1)
			{
				oRow.setValue("finishType",""+LangHelper.getMessage("auto_1731")+"");  
			}
			else
			{
				oRow.setValue("finishType",""+LangHelper.getMessage("auto_1732")+"");
				try {
					oRow.setValue("startTime",   CourseTask.getStartTime() == null?"":  CommonHelper.formatTimestampToDate( CourseTask.getStartTime(), "yyyy-MM-dd HH:mm") );
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				try {
					oRow.setValue("endTime",   CourseTask.getEndTime() == null?"": CommonHelper.formatTimestampToDate( CourseTask.getEndTime(), "yyyy-MM-dd HH:mm") );
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			
			if(CourseTask.getCourseTaskType() != null && (CourseTask.getCourseTaskType().equals(CourseTaskType_enum.otstraintask) || CourseTask.getCourseTaskType().equals(CourseTaskType_enum.otstraintaskpractice))) {
				oRow.setValue("project", ((CourseTaskOTSTrain)CourseTask).getProject());
				oRow.setValue("km", ((CourseTaskOTSTrain)CourseTask).getKm());
				oRow.setValue("hmi", ((CourseTaskOTSTrain)CourseTask).getHmi());
				oRow.setValue("maxSpeed", ((CourseTaskOTSTrain)CourseTask).getMaxSpeed());
			}
		
			// oRow.setValue("mustdo", question.isMustdo());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteTask(HttpServletRequest request) {


		String ids = request.getParameter("ids");

		JSONArray dyary = JSONArray.parseArray(ids);
		
		JSONObject respon=new JSONObject();

		for (int i = 0; i < dyary.size(); ++i) {

			String id = dyary.getString(i);
			
			CourseTaskBase courseTaskBase = courseTaskBaseDao.findById(id);

			if(courseTaskBase.getOwner().isPublish())
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
			}
			
			if(!courseTaskBase.deleteBefore(dao)) {
				
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_682")+"");
			};			
			Course oQuestionnaire = courseDao.findById(request.getParameter("ownerid"));
			if(oQuestionnaire.getIsClose())
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
			}
			
			if(courseTaskBase.getOwner().refStudyGroupHasRecords())
			{
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0238"));
			}
			
			this.updateCourseReport(dao.getSession(),oQuestionnaire.getId(),null,null);
			
			
			if(courseTaskBase.getRefTask() != null)
			{
				courseTaskBase.getRefTask().setRefTask(null);
			}
			
			courseTaskBase.deleteRef();
			courseTaskBase.forceDelete(dao.getSession(),dao);
			oQuestionnaire.getCourseTaskBaseList().remove(courseTaskBase);
			
			courseTaskBaseDao.delete(courseTaskBase);

			CourseTaskOTSTrain subTrain = (CourseTaskOTSTrain) courseTaskBase;
			trainWebServer.getMediator().updateOTSTrainTemp(subTrain.getTemplateId(), "delete", dao.getSession());

			dao.update(oQuestionnaire);

		}
		// TODO Auto-generated method stub
		return OperResult.CreateResult(OperResult.Success,ids);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditVideoTask(MultipartFile docFile, HttpServletRequest request) throws CloneNotSupportedException {
		// TODO Auto-generated method stub
		 
		 String id=request.getParameter("id");
		 Course Course = courseDao.findById(request.getParameter("courseid"));
		 
         if (Course.isPublish()) {
             return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1728") + "");
         }
         if (Course.getIsClose()) {
             return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("l_0001") + "");
         }
		 if (Course.refStudyGroupHasRecords()) {
			 return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		 }
		 this.updateCourseReport(courseDao.getSession(),Course.getId(),null,null);

		String fromType=request.getParameter("fromtype");
		try {
			request.setCharacterEncoding("UTF-8");
		} catch (UnsupportedEncodingException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		boolean needConfirm=false;
		 
		{
			CourseTaskVideo courseTaskVideo = new CourseTaskVideo();
			if(id==null) {
				
				courseTaskVideo = new CourseTaskVideo();
				
				courseTaskVideo.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
				
				courseTaskVideo.setCreateTime(new Timestamp(System.currentTimeMillis()));
				
				Course.getCourseTaskBaseList().add(courseTaskVideo);
				
				courseTaskBaseDao.save(courseTaskVideo);
			}else {
				courseTaskVideo=(CourseTaskVideo)courseTaskBaseDao.findById(id);
				needConfirm=courseTaskVideo.needConfirmCourseScore(Course,request,"finishtype","startTime","endTime");
//				CourseTaskVideo courseTaskVideo_New=(CourseTaskVideo)courseTaskVideo.clone();
//				
//				courseTaskVideo.getCourseTaskBases().add(courseTaskVideo_New);
//				courseTaskBaseDao.save(courseTaskVideo_New);
				courseTaskBaseDao.update(courseTaskVideo);
			}
			
			
			String fileList=request.getParameter("fileList");
			if(fileList != null && !fileList.isEmpty()){
				JSONArray  array = JSONArray.parseArray(fileList);
				List<CourseVideoItem> courseVideoItems= new ArrayList<CourseVideoItem>();
				List<String> ids = new ArrayList<>();
				for(int j=0;j<array.size();j++){
					String itemId = array.getJSONObject(j).getString("id");
					CourseVideoItem vItem=dao.findById(itemId, CourseVideoItem.class);
					
					courseVideoItems.add(vItem);
					ids.add(itemId);
				}
				List<CourseVideoItem> videoItems = courseTaskVideo.getCourseVideoItems();
				boolean flag = false;
				if (videoItems.size() == 0){//新增视频任务则不添加版本号
					flag = false;
				}else if (videoItems.size() != ids.size()) {
					flag = true;
				} else {
					for (CourseVideoItem videoItem : videoItems) {
						if (!ids.contains(videoItem.getId())) {
							flag = true;
						}
					}
				}
				if (flag) {
					// 添加新版本
					CourseTaskVideo courseTaskVideo_New=(CourseTaskVideo)courseTaskVideo.clone();
					courseTaskVideo.getCourseTaskBases().add(courseTaskVideo_New);
					courseTaskBaseDao.save(courseTaskVideo_New);
				}
				courseTaskVideo.setCourseVideoItems(courseVideoItems);
				//编辑视频文件后重写创建者--关联版本
				courseTaskVideo.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
				courseTaskVideo.setCreateTime(new Timestamp(System.currentTimeMillis()));
			}
			
			
			if (request.getParameter("startTime") != null) {
				try {
					courseTaskVideo
							.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("startTime"), "yyyy-MM-dd"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			if (request.getParameter("endTime") != null) {
				try {
					courseTaskVideo.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endTime"), "yyyy-MM-dd"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			try {

				if (request.getParameter("finishtype") != null) {
					courseTaskVideo.setFinishtype(Integer.parseInt(request.getParameter("finishtype")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			try {
				if (request.getParameter("minviewTime") != null) {
					courseTaskVideo.setMinviewTime(Integer.parseInt(request.getParameter("minviewTime")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			courseTaskVideo.update(request, baseDaoNoGenerics);
			courseTaskVideo.setMustDone(Boolean.parseBoolean(request.getParameter("mustDone")));
			courseTaskVideo.setFromSourceType(Integer.parseInt(fromType));
			courseTaskVideo.setTitle(request.getParameter("name"));
			courseTaskVideo.setCourseTaskType(CourseTaskType_enum.videotask);
//			courseTaskVideo.setUploadFileName(docFile!=null||!uploadName.isEmpty()?uploadName:courseTaskVideo.getUploadFileName());
			courseTaskVideo.setProfile(request.getParameter("profile"));
			if(StringUtils.isNotBlank(request.getParameter("checkOnlinePermission"))) {
				courseTaskVideo.setCheckOnlinePermission(Boolean.parseBoolean(request.getParameter("checkOnlinePermission")));
			}
			if(StringUtils.isNotBlank(request.getParameter("checkOnlineTime"))) {
				courseTaskVideo.setCheckOnlineTime(Integer.parseInt(request.getParameter("checkOnlineTime")));
			}
		}
		
		return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}
	@Autowired
	WordUtil wordUtil;
	/**添加文档
	 * @param docFile
	 * @param request
	 * @return
	 * @throws CloneNotSupportedException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addWordTask(MultipartFile docFile, HttpServletRequest request) throws CloneNotSupportedException {
		// TODO Auto-generated method stub
		 
		String strFile = "";
		String  name = UUID.randomUUID().toString();
		String otherId=request.getParameter("otherId");
		String uploadName="";
		String fromType=request.getParameter("fromtype");
		
		String id=request.getParameter("id");
		Course Course = courseDao.findById(request.getParameter("courseid"));
		if(Course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(Course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (Course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		this.updateCourseReport(dao.getSession(),Course.getId(),null,null);
		WordType wordType=null;
		try {
			request.setCharacterEncoding("UTF-8");
		} catch (UnsupportedEncodingException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		//隐藏
		if(otherId!=null&&fromType.equals("2")) { //来自其他课程
			ResourceItem resourceItem=dao.findById(otherId,ResourceItem.class);
			if(resourceItem == null){
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0041")+request.getParameter("name")+LangHelper.getMessage("z_0039"));
			}
			resourceItem.setQuoteCount(resourceItem.getQuoteCount()+1);
			strFile=resourceItem.getFilePath();
			name=resourceItem.getPerViewfilePath();
			uploadName=resourceItem.getFileName();
			// 获取文件后缀
			String fileSuffix = uploadName.substring(uploadName.lastIndexOf("."),uploadName.length());
			if(fileSuffix.equals(".doc")) {
				
				wordType=WordType.doc;
			}else if(fileSuffix.equals(".docx")) {
				wordType=WordType.docx;

			}else if(fileSuffix.contains("xls")) {
				wordType=WordType.xls;
			
			}else if(fileSuffix.contains("ppt")) {
				wordType=WordType.ppt;
				
			}else if(fileSuffix.equals(".pdf")) {
				wordType=WordType.pdf;
				
			}
			
		}
		else if (docFile != null) {
			uploadName=docFile.getOriginalFilename();
			// 获取上传的原始文件名
			String fileName = docFile.getOriginalFilename();
			// 设置文件上传路径
			String filePath = GlobalInfo.getUploadPath();//GlobalInfo.getOTSWebDataPath(request);
			 
			 
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			// 判断并创建上传用的文件夹
			File file = new File(filePath);
			if (!file.exists()) {
				file.mkdir();
			}
			filePath=filePath+"/Course";
			file = new File(filePath);
			if (!file.exists()) {
				file.mkdir();
			}
			// 重新设置文件名为 UUID，以确保唯一
			strFile = "/Course/"+  name+ fileSuffix;
			//file = new File(filePath,  name+ fileSuffix);
			
			int filetype=0;
			
			if(fileSuffix.equals(".doc")) {
				
				filetype=0;
				wordType=WordType.doc;
			}else if(fileSuffix.equals(".docx")) {
				wordType=WordType.docx;
				filetype=1;
			}else if(fileSuffix.contains("xls")) {
				wordType=WordType.xls;
				filetype=2;
			}else if(fileSuffix.contains("ppt")) {
				wordType=WordType.ppt;
				filetype=3;
			}else if(fileSuffix.equals(".pdf")) {
				wordType=WordType.pdf;
				filetype=4;
			}
			try {
				// 写入文件
				//CommonHelper.inputStreamToFile(docFile.getInputStream(), file);//读取后释放，防止占用
				//上传到远程仓库
				//String relativePath= File.separator+"resource" + File.separator+"course"+File.separator+UUID.randomUUID().toString()+fileSuffix;
				//上传且转换进行转换
				//distribute.upload(docFile,relativePath);
				
				if(wordType==WordType.pdf) {
					
					//name="\\Course\\"+  name+ fileSuffix;
					distribute.upload(docFile, strFile);
				}else {
					//distribute.wordToPdf(filePath,filePath+"\\"+name+"\\"+"doc.pdf");
					
					
					distribute.upload(docFile, strFile);
					
					distribute.wordToPdf(strFile, "\\Course\\"+name+"\\"+"doc.pdf");
					//wordUtil.wordParsePDF(filePath,name,file.getAbsolutePath(),filetype);//word转化为pdf
					
					name="\\Course\\"+name+"\\"+"doc.pdf";
					 
				}
			} catch (Throwable e) {
			  return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}
		}
		boolean needConfirm=false;
		
		{
			CourseTaskWord courseTaskWord = new CourseTaskWord();
			if(id==null) {
				
				courseTaskWord = new CourseTaskWord();
				
				courseTaskWord.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
				
				courseTaskWord.setCreateTime(new Timestamp(System.currentTimeMillis()));
				
				
				Course.getCourseTaskBaseList().add(courseTaskWord);
				
				courseTaskBaseDao.save(courseTaskWord);
			}else{
				courseTaskWord=(CourseTaskWord)courseTaskBaseDao.findById(id);
				
				//判断文档任务是否有学员参与学习，且修改了任务时间
				needConfirm=courseTaskWord.needConfirmCourseScore(Course,request,"finishtype","startTime","endTime");
				
				if(docFile!=null||(otherId!=null&&!otherId.isEmpty())) {
					
					CourseTaskWord courseTaskWord_New=(CourseTaskWord)courseTaskWord.clone();
					
					courseTaskWord.getCourseTaskBases().add(courseTaskWord_New);
					
					//重写当前创建者与时间--关联版本
					courseTaskWord_New.setCreator(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
					
					courseTaskWord_New.setCreateTime(new Timestamp(System.currentTimeMillis()));
					
					courseTaskBaseDao.save(courseTaskWord_New);
					
					courseTaskBaseDao.update(courseTaskWord);
				}


			}
			
			if(docFile!=null||(otherId!=null&&!otherId.isEmpty())) {
				
				courseTaskWord.setFilePath(strFile);
				courseTaskWord.setTransePath(name);
				courseTaskWord.setDocType(wordType);
			}		
			

			
			if (request.getParameter("startTime") != null) {
				try {
					courseTaskWord
							.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("startTime"), "yyyy-MM-dd HH:mm"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			if (request.getParameter("endTime") != null) {
				try {
					courseTaskWord.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endTime"), "yyyy-MM-dd HH:mm"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			try {

				if (request.getParameter("finishtype") != null) {
					courseTaskWord.setFinishtype(Integer.parseInt(request.getParameter("finishtype")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			try {
				if (request.getParameter("minviewTime") != null) {
					courseTaskWord.setMinviewTime(Integer.parseInt(request.getParameter("minviewTime")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			//内部赋值参数不同
			courseTaskWord.update(request, baseDaoNoGenerics);
			courseTaskWord.setFromSourceType(Integer.parseInt(fromType));
			courseTaskWord.setUploadFileName(docFile!=null||!uploadName.isEmpty()?uploadName:courseTaskWord.getUploadFileName());
			courseTaskWord.setCourseTaskType(CourseTaskType_enum.wordtask);
			courseTaskWord.setMustDone(Boolean.parseBoolean(request.getParameter("mustDone")));
			courseTaskWord.setProfile(request.getParameter("profile"));
			courseTaskWord.setNeedSign(request.getParameter("needsign") != null ? request.getParameter("needsign").equals("1") : false );
			courseTaskWord.setTitle(request.getParameter("name"));
			
			
			if(StringUtils.isNotBlank(request.getParameter("checkOnlinePermission"))) {
				courseTaskWord.setCheckOnlinePermission(Boolean.parseBoolean(request.getParameter("checkOnlinePermission")));
			}
			if(StringUtils.isNotBlank(request.getParameter("checkOnlineTime"))) {
				courseTaskWord.setCheckOnlineTime(Integer.parseInt(request.getParameter("checkOnlineTime")));
			}
			
		}
		//更新报表
		updateCourseReport(courseTaskBaseDao.getSession(),Course.getId(), null, null);
		return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}
	
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject moveTask(  HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("taksids"));
		
		Course course = courseDao.findById(request.getParameter("id"));
		if(request.getParameter("dir").equals("down"))
		{
			for(int i=ary.size()-1; i>=0; i--)
			{
				for(int j=0; j< course.getCourseTaskBaseList().size(); ++j)
				{
					if(course.getCourseTaskBaseList().get(j).getId().equals(ary.getString(i)))
					{
						if(j < course.getCourseTaskBaseList().size() - 1)
						{
							
							CourseTaskBase temp =	course.getCourseTaskBaseList().get(j+1);
							course.getCourseTaskBaseList().set(j+1, course.getCourseTaskBaseList().get(j));
							
							course.getCourseTaskBaseList().set(j ,temp);
							
							
							
							break;
						}
					}
				}
			}
		}
		if(request.getParameter("dir").equals("up"))
		{
			for(int i=0; i< ary.size(); i++)
			{
				for(int j=0; j< course.getCourseTaskBaseList().size(); ++j)
				{
					if(course.getCourseTaskBaseList().get(j).getId().equals(ary.getString(i)))
					{
						if(j  > 0)
						{
							
							CourseTaskBase temp =	course.getCourseTaskBaseList().get(j-1);
							course.getCourseTaskBaseList().set(j-1, course.getCourseTaskBaseList().get(j));
							
							course.getCourseTaskBaseList().set(j ,temp);
							
							
							
							break;
						}
					}
				}
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateScormTask(MultipartFile docFile, HttpServletRequest request) throws Exception {
		
		String id=request.getParameter("taskId");
		String otherId=request.getParameter("otherId");
		String uploadName="";
		String fromType=request.getParameter("fromtype");
		CourseTaskScorm courseTaskScorm=(CourseTaskScorm)courseTaskBaseDao.findById(id);
		
		 if(courseTaskScorm.getOwner().isPublish())
		 {
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		 }
		 if (courseTaskScorm.getOwner().refStudyGroupHasRecords()) {
			 return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		 }
		 
		 
		 
		String sourcePath="";
		ArrayList<String> oList = new ArrayList<String>();
		if(otherId!=null&&fromType.equals("2")) { //来自其他课程
			ResourceItem resourceItem=dao.findById(otherId,ResourceItem.class);
			if(resourceItem == null){
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0038")+courseTaskScorm.getTitle()+LangHelper.getMessage("z_0039"));
			}
			resourceItem.setQuoteCount(resourceItem.getQuoteCount()+1);
			uploadName=resourceItem.getFileName();
			sourcePath=resourceItem.getFilePath();
		
			String[] pathArraString=resourceItem.getPerViewfilePath().split(",");
			
			for (String path : pathArraString) {
				
				oList.add(path);
			}
		} else if (docFile != null) {
			uploadName=docFile.getOriginalFilename();
			// 获取文件后缀
			String fileSuffix = uploadName.substring(uploadName.lastIndexOf("."), uploadName.length());
			// 设置文件上传路径
			String  name = UUID.randomUUID().toString();
			sourcePath=distribute.upload(docFile,"\\Course\\"+name+fileSuffix);
			distribute.upZip("\\Course", "\\Course\\"+name);
			distribute.getAllFileForScorm("\\Course\\"+name, oList, "");
		}
		
		for(int i=0; i<oList.size(); ++i)
		{
			
			String strFilePath = (String) oList.get(i);
						
			CourseTaskScorm courseTaskScorm_New = courseTaskScorm.clone();
			
			strFilePath = strFilePath.replace(request.getServletContext().getRealPath("/"), "");
			
			courseTaskScorm.setFilePath(strFilePath);
			courseTaskScorm.setSourcePath(sourcePath);
			courseTaskScorm.getCourseTaskBases().add(courseTaskScorm_New);
				
			courseTaskBaseDao.save(courseTaskScorm_New);
			
			break;
		}
		 boolean needConfirm=false;
		String courseId=request.getParameter("courseId");
		if(courseId != null && !courseId.isEmpty()) {
			Course course =dao.findById(courseId, Course.class);
			needConfirm=courseTaskScorm.needConfirmCourseScore(course,request,"finishtype","startTime","endTime");
		}
 
		
		if (request.getParameter("startTime") != null&&!request.getParameter("startTime").isEmpty()) {

			courseTaskScorm.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("startTime"), "yyyy-MM-dd"));
		}
		if (request.getParameter("endTime") != null&&!request.getParameter("endTime").isEmpty()) {
			courseTaskScorm.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endTime"), "yyyy-MM-dd"));

		}
		if (request.getParameter("finishtype") != null&&!request.getParameter("finishtype").isEmpty()) {
			courseTaskScorm.setFinishtype(Integer.parseInt(request.getParameter("finishtype")));
		}

		if (request.getParameter("minviewTime") != null&&!request.getParameter("minviewTime").isEmpty()) {
			courseTaskScorm.setMinviewTime(Integer.parseInt(request.getParameter("minviewTime")));
		}
		courseTaskScorm.update(request, baseDaoNoGenerics);
		
		boolean mustDone=Boolean.parseBoolean(request.getParameter("mustDone"));
		courseTaskScorm.setMustDone(mustDone);
		courseTaskScorm.setUploadFileName(docFile!=null||!uploadName.isEmpty()?uploadName:courseTaskScorm.getUploadFileName());
		courseTaskScorm.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
		courseTaskScorm.setCreateTime(new Timestamp(System.currentTimeMillis()));
		courseTaskScorm.setTitle(request.getParameter("name"));
		courseTaskScorm.setFromSourceType(Integer.parseInt(fromType));
		courseTaskScorm.setProfile(request.getParameter("profile"));
		
		courseTaskBaseDao.update(courseTaskScorm);
		
		this.updateCourseReport(dao.getSession(),courseTaskScorm.getOwner().getId(),null,null);
		return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addScormTask(MultipartFile docFile, HttpServletRequest request) throws IllegalStateException, IOException {
		// TODO Auto-generated method stub
		ArrayList<String> oList = new ArrayList<String>();
		String otherId=request.getParameter("otherId");
		String uploadName="";
		String fromType=request.getParameter("fromtype");
		String sourcePath="";
		Course Course = courseDao.findById(request.getParameter("courseid"));
		if(Course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if(Course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
			
		}
		if (Course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		 this.updateCourseReport(dao.getSession(),Course.getId(),null,null);
		if(otherId!=null&&fromType.equals("2")) { //来自其他课程
			ResourceItem resourceItem=dao.findById(otherId,ResourceItem.class);
			if(resourceItem == null){
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0038")+request.getParameter("name")+LangHelper.getMessage("z_0039"));
			}
			resourceItem.setQuoteCount(resourceItem.getQuoteCount()+1);
			uploadName=resourceItem.getFileName();
			sourcePath=resourceItem.getFilePath();
			/*
			 * CourseTaskScorm courseTaskScorm = new CourseTaskScorm();
			 * 
			 * courseTaskScorm.setFilePath(resourceItem.getPerViewfilePath());
			 * 
			 * courseTaskScorm.setSourcePath(resourceItem.getFilePath());
			 */
			
			String[] pathArraString=resourceItem.getPerViewfilePath().split(",");
			
			for (String path : pathArraString) {
				
				oList.add(path);
			}
			
			
		} else if (docFile != null) {
			uploadName=docFile.getOriginalFilename();
			// 设置文件上传路径
			String  name = UUID.randomUUID().toString();
			String fileSuffix = uploadName.substring(uploadName.lastIndexOf("."), uploadName.length());
			sourcePath=distribute.upload(docFile,"\\Course\\"+name+fileSuffix);
			distribute.upZip("\\Course\\"+name+fileSuffix, "\\Course\\"+name);
			distribute.getAllFileForScorm("\\Course\\"+name, oList, "");
		}
		for(int i=0; i<oList.size(); ++i)
		{
			
			String strFilePath = (String) oList.get(i);
			
			CourseTaskScorm courseTaskScorm = new CourseTaskScorm();
			
			strFilePath = strFilePath.replace(request.getServletContext().getRealPath("/"), "");
			
			courseTaskScorm.setFilePath(strFilePath);
			
			courseTaskScorm.setSourcePath(sourcePath);
			
			if (request.getParameter("startTime") != null) {
				try {
					courseTaskScorm
							.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("startTime"), "yyyy-MM-dd"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			if (request.getParameter("endTime") != null) {
				try {
					courseTaskScorm.setEndTime(CommonHelper.PaserToTimestammp((String) request.getParameter("endTime"), "yyyy-MM-dd"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block

				}

			}
			try {

				if (request.getParameter("finishtype") != null) {
					courseTaskScorm.setFinishtype(Integer.parseInt(request.getParameter("finishtype")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			try {
				if (request.getParameter("minviewTime") != null) {
					courseTaskScorm.setMinviewTime(Integer.parseInt(request.getParameter("minviewTime")));
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block

			}
			courseTaskScorm.update(request, baseDaoNoGenerics);
			boolean mustDone=Boolean.parseBoolean(request.getParameter("mustDone"));
			courseTaskScorm.setMustDone(mustDone);
			courseTaskScorm.setTitle(request.getParameter("name"));
			courseTaskScorm.setUploadFileName(docFile!=null||!uploadName.isEmpty()?uploadName:courseTaskScorm.getUploadFileName());
			courseTaskScorm.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
			courseTaskScorm.setCreateTime(new Timestamp(System.currentTimeMillis()));
			courseTaskScorm.setFromSourceType(Integer.parseInt(fromType));
			courseTaskScorm.setCourseTaskType(CourseTaskType_enum.scormtask);
			courseTaskScorm.setProfile(request.getParameter("profile"));
			Course.getCourseTaskBaseList().add(courseTaskScorm);

			courseTaskBaseDao.save(courseTaskScorm);
			
			this.updateCourseReport(dao.getSession(),Course.getId(),null,null);
		}
		if(oList.size() == 0)
		{
			return OperResult.CreateResult(OperResult.Failed , ""+LangHelper.getMessage("auto_1733")+"");
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMyCourse(HttpServletRequest request)  {
		// TODO Auto-generated method stub
		//过滤存在登录人员或者登录人员部门的课程
		Employee employee=employeeDao.findById(GlobalInfo.getUserInfo());
		
		String depId=employee.getDepartment()!=null?employee.getDepartment().getId():"-1";
		String quartersId=employee.getQuarters()!=null?employee.getQuarters().getId():"-1";
		
		String start=request.getParameter("startTime");
		String end=request.getParameter("endTime");
        java.util.Date startTime=start==null||start.isEmpty()?TypeUtils.castToDate(0):TypeUtils.castToDate(start);
        java.util.Date endTime=end==null||end.isEmpty()?TypeUtils.castToDate("2999-12-29"):TypeUtils.castToDate(end);
        
        Timestamp stampStart= CommonHelper.converDate2TimeStamp(startTime, null);
        Timestamp stampEnd= CommonHelper.converDate2TimeStamp(endTime, null);
        
    	String order = "";

    	String sidx =StringUtils.isNotBlank(request.getParameter("sidx")) ? request.getParameter("sidx") : "createtime" ;
    	String sord =StringUtils.isNotBlank(request.getParameter("sord")) ? request.getParameter("sord") : "desc" ;
    	
		if (sidx.equals("createtime")) {
			order = " order by Q.createtime " + sord;
		}else 	if (sidx.equals("start")) {
			order = " order by Q.owner.startTime " +sord;
		}else 	if (sidx.equals("end")) {
			order = " order by Q.owner.endTime " + sord;
		}else {
			order = " order by Q. "+sidx+" " + sord;
		}
		
		
		Boolean calcDateConstraints = employee.getCalcDateConstraints();
		Timestamp departChangeTime= new Timestamp(employee.getDepartChangeTime());
		Timestamp guardChangeTime= new Timestamp(employee.getGuardChangeTime());
		
		String sqlstr = "from CourseMember as Q where Q.owner.state=1 and  (   Q.employee.id=\'"
				+ employee.getId() +"\' or Q.department.id=\'" + depId + "\'  or Q.quarters.id=\'" + quartersId + "\' ) and ( Q.createtime>= \'"+stampStart+"\' and Q.createtime<=  \'"+stampEnd+"\'  ) "+order;
		
		if(!calcDateConstraints) {
			sqlstr = "select Q from  CourseMember as Q where Q.owner.state=1 and  (   Q.employee.id=\'"
					+ employee.getId() + "\' or (Q.department.id=\'" + depId + "\' and  \'"+departChangeTime+"\' <= Q.createtime)"
							+ " or ( Q.quarters.id=\'" + quartersId + "\' and \'"+guardChangeTime+"\' <= Q.createtime)) and ( Q.createtime>= \'"+stampStart+"\' and Q.createtime<=  \'"+stampEnd+"\'  ) "+order;
		}
        
		 
//        String sqlstr="from  CourseMember as Q where Q.owner.state=1 and  "
//                + "( Q.quarters.id=?0 or Q.employee.id=?1 or Q.department.id=?2 or Q.visitor.id=?3 or Q.company.id=?4 ) and "
//                + "( Q.createtime>=?5 and Q.createtime<=?6 ) "
//                + order;
        
        List<CourseMember> list = dao.findByHQL(dao.getSession(), sqlstr , CourseMember.class);

		// App 中添加名称查找过滤
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			list = list.stream()
					.filter(r -> r.getOwner().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		 
		//重复课程过滤
		List<CourseMember> ResultList =  new ArrayList<CourseMember>();

		Set<String> settemp = new HashSet<String>();
		
		for(CourseMember iter : list)
		{
			if(settemp.contains(iter.getOwner().getId()))
			{
				continue;
			}
			//若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
//			if(!iter.withinDate(employee)) {
//			    continue;
//			}
			settemp.add(iter.getOwner().getId());
			
			ResultList.add(iter); 
		}
		
		list = ResultList;
		JSONObject resultObj = new JSONObject();
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		JSONObject studyObj = new JSONObject();
		JSONObject studyWorkingObj = new JSONObject();
		JSONArray studyArray = new JSONArray();    // 待办列表：forStudy
		JSONArray studyWorkingArray = new JSONArray();    // 待办数量：queryStudyWorking

//		String requestType=request.getParameter("type");//请求的类型
		String firstRequest=request.getParameter("firstRequest");//页面首次请求的标志
		String[] array=request.getParameterValues("array[]");	 //获取上次的参数数组
		JSONArray nowArray = new JSONArray();
		Set<String> set= array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();

		for (int i = 0; i < list.size(); ++i) {
			JSONObject temp = new JSONObject();
			temp.put("year",  CommonHelper.formatData(list.get(i).getCreatetime(), "yyyy"));
			temp.put("month",  CommonHelper.formatData(list.get(i).getCreatetime(), "MM-dd"));
	    	temp.put("id", list.get(i).getOwner().getId());
			temp.put("CourseMemberid", list.get(i).getId());
			temp.put("title", list.get(i).getOwner().getName());
			temp.put("start", list.get(i).getOwner().getStartTime() == null ? "": list.get(i).getOwner().getStartTime().toString());
			temp.put("end", list.get(i).getOwner().getEndTime() == null ? "" : list.get(i).getOwner().getEndTime().toString());
			temp.put("remark", list.get(i).getOwner().getRemark());
			temp.put("createtime", CommonHelper.formatData(  list.get(i).getCreatetime(), "yyyy-MM-dd"));
			// temp.put("hasAnswer", list.get(i).getAnswerList().size() > 0 ?"1":"0" );
			// 课程图像
          	if (list.get(i).getOwner().getImgServerPath() != null) {
				String str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), list.get(i).getOwner().getImgServerPath());
		    	temp.put("imgUrl", str);//文件URL地址
			} else {
				  temp.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");//默认图像地址	
			}
          	try {
				// 判断当前时间是否有效，同时没有未完成的任务
				temp.put("useful", !list.get(i).getOwner().getIsClose() && list.get(i).getOwner().isWithinTimeFrame()  && !IsCurrentCourseTaskEmpty(request,list.get(i).getOwner()));
			} catch (ParseException e) {
				// 无法判断时间是否有效则默认为有效
				temp.put("useful", true);
			}
          	//判断当前课程是否为新增的课程，通过传递过来的参数比较是否为新增
			//判断当前距离课程的开始时间是否只有一天
			if(list.get(i).getOwner().getStartTime() != null){
				long diff=list.get(i).getOwner().getStartTime().getTime() - System.currentTimeMillis();
				temp.put("onlyoneDay",(24*3600*1000 -600*1000)< diff  && diff < (24*3600*1000 + 600*1000));//定时时间600秒
			} else {
				temp.put("onlyoneDay",false);
			}
			temp.put("isAdd",false);
			nowArray.add(list.get(i).getOwner().getId());
			if(firstRequest != null  && Boolean.parseBoolean(firstRequest) == false){//页面首次请求不比较是否为新增发布课程
				if(!set.contains(list.get(i).getOwner().getId()) && temp.get("useful") !=null && (boolean)temp.get("useful").equals(true)){
					temp.put("isAdd",true);
					String innerHtml= "<b> <a  href='#' onclick=enterStudyWaiting({id:'"+  list.get(i).getOwner().getId()+ "',memid:'"+  list.get(i).getId()+ "',title:'"+  list.get(i).getOwner().getName()+ "',style:'"+ 1+ "'})>"+ list.get(i).getOwner().getName()+ "</a></b>"+LangHelper.getMessage("auto_1734")+"";
					temp.put("content", innerHtml);
				}
			}
			studyArray.add(temp);
		}

		for (int i = 0; i < studyArray.size(); i++) {
			JSONObject temp = studyArray.getJSONObject(i);
			// 过滤useful=false的数据
			if (temp.get("useful") == null || !temp.getBooleanValue("useful")) {
				continue;
			}
			studyWorkingArray.add(temp);
		}

		// 分页过滤
		JSONArray studyTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyArray.size(); ++i) {
			
			JSONObject temp = studyArray.getJSONObject(i);
			Course course =  dao.findById(temp.getString("id") , Course.class); 
			temp.put("process", course.getProcess(employee));
			studyTempArray.add(temp);
			
		}
		JSONArray queryWorkingTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyWorkingArray.size(); ++i) {
			JSONObject item = studyWorkingArray.getJSONObject(i);
			JSONObject temp = new JSONObject();
			temp.put("id", item.getString("id"));
			temp.put("memberid", item.getString("CourseMemberid"));
			temp.put("title", item.getString("title"));
			temp.put("createtime", item.getString("year") + "-" + item.getString("month"));
			//	temp.put("paperId", item.getString("paperId"));
			temp.put("start", item.getString("start"));
			temp.put("end", item.getString("end"));
			// temp.put("disabled", item.getString("disabled"));
			// temp.put("examinated", item.getString("examinated"));
			temp.put("imgUrl", item.getString("imgUrl"));

			queryWorkingTempArray.add(temp);
		}
		studyWorkingObj.put("page", request.getParameter("page"));
		studyWorkingObj.put("total", Math.ceil(studyWorkingArray.size() * 1.0 / nRowsCount));    // 页数
		studyWorkingObj.put("records", studyWorkingArray.size());
		studyWorkingObj.put("rows", queryWorkingTempArray);

		studyObj.put("page", request.getParameter("page"));
		studyObj.put("records", studyArray.size());
		studyObj.put("array", nowArray);
		studyObj.put("data", studyTempArray);
		studyObj.put("total", Math.ceil(studyArray.size() * 1.0 / nRowsCount));    // 页数
//		studyObj.put("totalNum", studyArray.size());

		resultObj.put("forStudy", studyObj);
		resultObj.put("queryStudyWorking", studyWorkingObj);

		return resultObj;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryCourseInfo(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		JSONObject retObject = new JSONObject(); 
		
		Course course=	courseDao.findById(request.getParameter("id"));
		Employee curEmployee= dao.findById(GlobalInfo.getUserInfo(),Employee.class);
				
		String pageType=request.getParameter("pageType");//需要分页的页面类型
		String page=request.getParameter("page");
		String rows=request.getParameter("rows");	
		int nStartIndex=0;//需要分页的页面的开始索引
		int nRowsCount=0;//需要分页的页面的每页数目
		if(pageType != null && page != null && rows != null){
			nStartIndex = ((Integer.parseInt(page) - 1)* Integer.parseInt(rows));
			nRowsCount = Integer.parseInt(rows);
		}		
		Boolean is_Within=false;//是否在时间内

		try {
			is_Within=course.isWithinTimeFrame();
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1735")+"");
		}
		retObject.put("usercode", curEmployee.getId());
		retObject.put("name", course.getName());
		retObject.put("score", course.getScore());
		retObject.put("useful", is_Within);
		retObject.put("goal", course.getGoal());
		retObject.put("remark", course.getRemark());	
		retObject.put("isclose", course.getIsClose() );
		retObject.put("wfid", course.getWfid() );
		try {
			retObject.put("start", course.getStartTime()!=null?CommonHelper.formatData(course.getStartTime(), "yyyy-MM-dd HH:mm"):null);
			retObject.put("end", course.getEndTime()!=null?CommonHelper.formatData(course.getEndTime(), "yyyy-MM-dd HH:mm"):null);
		} catch (Exception e) {
			
		}
		
		Set<String> allApplyingCourseIds=getAllApplyingCourseSet(dao, GlobalInfo.getUserInfo());
		
		retObject.put("hasin", course.hasMember(curEmployee));
		retObject.put("hasapply", allApplyingCourseIds.contains(course.getId()));
		
		retObject.put("hasLecturers", course.hasLecturers());
		
		String path = request.getSession().getServletContext().getRealPath("/");//表示到项目的根目录下，要是想到目录下的子文件夹，修改"/"即可
		
		//List<CourseTaskQuestion> CourseTaskQuestionList =	course.getCourseTaskQuestionList();
		
		//问题按时间降序排序
		Comparator<CourseTaskQuestion> qComparator=null;
		Function<CourseTaskQuestion, Timestamp> function=CourseTaskQuestion::getCreatetime;
		qComparator=Comparator.comparing(function);
		List<CourseTaskQuestion>	CourseTaskQuestionList= course.getCourseTaskQuestionList().stream().collect(Collectors.toList());
		CourseTaskQuestionList.sort(qComparator.reversed());
		
		JSONArray questionAry = new JSONArray();
		
		
		if(pageType != null && pageType.equals("taskQuestion")){//针对有问有答的分页		
			for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
					&& i < CourseTaskQuestionList.size(); ++i) {
				JSONObject temp = new JSONObject();
				CourseTaskQuestionList.get(i).getJsonData(temp);	
				questionAry.add(temp);
			}
			retObject.put("total", Math.ceil(CourseTaskQuestionList.size() * 1.0 / nRowsCount));
		}else{		
			for(int i=0; i<CourseTaskQuestionList.size(); ++i)
			{

				JSONObject temp = new JSONObject();
				CourseTaskQuestionList.get(i).getJsonData(temp);

				questionAry.add(temp);


			}
		}
		retObject.put("questions", questionAry);
		
		
		//JSONArray markAry = new JSONArray();
		//List<CourseTaskMark> CourseTaskMarkList =	course.getCourseTaskMarkList();
		//笔记按时间降序排序
		Comparator<CourseTaskMark> mComparator=null;
		Function<CourseTaskMark, Timestamp> mfunction=CourseTaskMark::getCreatetime;
		mComparator=Comparator.comparing(mfunction);
		List<CourseTaskMark>	 CourseTaskMarkList= course.getCourseTaskMarkList().stream().collect(Collectors.toList());
		CourseTaskMarkList.sort(mComparator.reversed());
		
		
		questionAry=new JSONArray();//清空前面记录的问题数据
		
		
		if(pageType != null && pageType.equals("taskMark")){//针对笔记的分页	
			for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
					&& i < CourseTaskMarkList.size(); ++i) {
				JSONObject temp = new JSONObject();
				CourseTaskMarkList.get(i).getJsonData(temp);
				if(temp.getString("createrId").equals(GlobalInfo.getUserInfo())) {//设置当前账户可编辑
					temp.put("editable", true);
				}
				questionAry.add(temp);
			}
			retObject.put("total", Math.ceil(CourseTaskMarkList.size() * 1.0 / nRowsCount));
		}else{
			for(int i=0; i<CourseTaskMarkList.size(); ++i)
			{

				JSONObject temp = new JSONObject();
				CourseTaskMarkList.get(i).getJsonData(temp);

				if(temp.getString("createrId").equals(GlobalInfo.getUserInfo())) {//设置当前账户可编辑
					temp.put("editable", true);
				}

				questionAry.add(temp);

			}
		}
		retObject.put("marks", questionAry);		
		
		retObject.put("process",course.getProcess(curEmployee));//获取当前用户的课程进度

		
 		//评论按时间降序排序
		Comparator<CourseOverallComment> cComparator=null;
		Function<CourseOverallComment, String> cfunction=CourseOverallComment::getCreatetime;
		cComparator=Comparator.comparing(cfunction);
		List<CourseOverallComment>	 courseOverallCommentList= course.getCourseOverallCommentSet() != null ?
				course.getCourseOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<CourseOverallComment>();
		courseOverallCommentList.sort(cComparator.reversed());
		
		int commentSize=courseOverallCommentList.size();//评论条数
	 
		boolean hasComment=false;
		for(int i=0; i<courseOverallCommentList.size(); ++i)
		{
			if( courseOverallCommentList.get(i).getEmployee().getId().equals(GlobalInfo.getUserInfo())){
				hasComment=true;
				break;
			}
		}
		retObject.put("hasComment",hasComment);//判断当前用户是否发表过评论
		
		questionAry=new JSONArray();//清空前面记录的数据
		
    	//计算课程的综合得分 avgManageRateSum avgManageRateBase
//		double sum=0;
//		double base=0;
		double sumAvg =0;
		double avg =0;

		for(int i=0; i<courseOverallCommentList.size(); ++i)
		{
			JSONObject temp = new JSONObject();
			courseOverallCommentList.get(i).getJsonData(temp);

			if(temp.getString("createrId").equals(GlobalInfo.getUserInfo())) {//设置当前账户可编辑
				temp.put("editable", true);
			}

//			sum += temp.get("avgOverSum") != null ? temp.getDoubleValue("avgOverSum") : 0;
//			base = temp.get("avgOverBase") != null ? temp.getDoubleValue("avgOverBase") : courseOverallCommentList.size();
			sumAvg += temp.get("avgOverRate") != null ? temp.getDoubleValue("avgOverRate") : 0;

			if(pageType != null && pageType.equals("taskComment")){//针对评价的分页	
				if( nStartIndex <= i && i < nStartIndex + nRowsCount && i < courseOverallCommentList.size()) {
					questionAry.add(temp);
				}
			}else {
				questionAry.add(temp);
			}	
		}

//		avg = courseOverallCommentList.size() > 0 ? sum/(base * courseOverallCommentList.size() ) : 0;
		avg = courseOverallCommentList.size() > 0 ? sumAvg/ courseOverallCommentList.size() : 0;
		
		retObject.put("courseOverRate", Double.parseDouble((String.format("%.1f", avg))));	

		if(pageType != null && pageType.equals("taskComment")){//针对评价的分页	
			retObject.put("total", Math.ceil(courseOverallCommentList.size() * 1.0 / nRowsCount));
		} 
		
		retObject.put("comments", questionAry);	
		
		List<CourseTaskBase> oTaskList = course.getCourseTaskBaseList();
		
		JSONArray ary = new JSONArray();
		JSONObject curTask = null;
		boolean preTaskIsFinish = true;
		
		//获取当前成员有效答案
		CourseMemberAnswer courseMemberAnswer=course.getAnswer(curEmployee);
		
		for(int i=0; i<oTaskList.size(); ++i)
		{
			JSONObject temp = new JSONObject();
			temp.put("id", oTaskList.get(i).getId());
			temp.put("name", oTaskList.get(i).getTitle());
			temp.put("type",  oTaskList.get(i).getType());
			
			temp.put("process","0");
			temp.put("needSignPic",false);		

			oTaskList.get(i).getJsonData(temp,  request);
			if(courseMemberAnswer!=null) {
				for(CourseTaskAnswerBase courseTaskAnswerBase:	courseMemberAnswer.getCourseTaskAnswerBaseList()) {
					if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId())) {
						temp.put("process", courseTaskAnswerBase.getProcess());
						courseTaskAnswerBase.setJsonData(temp);
						break;
					}
				}
			}
			if (temp.get("type").equals(CourseTaskType_enum.otstraintask.toString())) {
				// 考试记录没保存到数据库里就直接拿redis缓存查
				CourseTaskOTSTrain courseTaskOTSTrain = (CourseTaskOTSTrain) oTaskList.get(i);
				String serverIp = CommonHelper.getTrainServerIP(dao, dao.getSession());
				String key = "updateOTSScore_" + serverIp + "_" + GlobalInfo.getUserInfo();
				int sum = 0;
				boolean flag = false;
				if (redisStringUtil.hasKey(key)) {
					JSONObject data = JSONObject.parseObject(redisStringUtil.get(key));
					for (String id : data.keySet()) {
						JSONObject jsonObject = data.getJSONObject(id);
						if (jsonObject.containsKey("taskid") &&
								jsonObject.getString("taskid").equals(courseTaskOTSTrain.getId())) {
							sum++;
							Double totalScore = jsonObject.getDouble("totalscore");
							Double score = jsonObject.getDouble("score");
							if (score >= totalScore * courseTaskOTSTrain.getPassRate()) {
								flag = true;
								break;
							}
						}
					}
				}
				if (flag) {
					// 已通过
					temp.put("caninto", "0");
				} else {
					// 未通过
					if (temp.get("canFix") != null && temp.getBooleanValue("canFix")) {
						// 允许补考
						// 考试次数 >= 补考次数 + 1
						temp.put("caninto", sum >= temp.getLongValue("fixTime") + 1 ? "0" : "1");
					} else {
						// 不允许补考
						temp.put("caninto", sum > 0 ? "0" : "1");
					}
				}
			}
			ary.add(temp);
			
			//非章节类型判断
			if(!"taskblock".equals( oTaskList.get(i).getType())){	
				temp.put("needfinishPerTask","0");
				//严格有序判断-需要根据课程管理中任务列表顺序进行课程学习
				if(course.getIsflowTaskOrder()!=null&&course.getIsflowTaskOrder())
				{  
					if(!temp.getString("process").equals("100")&& !preTaskIsFinish)
					{
						temp.put("needfinishPerTask","1");
					}
				}
				preTaskIsFinish = temp.getString("process").equals("100");
				//关联任务判断
				if(course.checkAssessedType(oTaskList.get(i))&&oTaskList.get(i).getRefTask()!=null) {
					CourseTaskBase cbase=oTaskList.get(i).getRefTask();
					JSONObject refTask=new JSONObject();
					boolean preFinished=true;
					//不满足关联任务条件则无法进入
					if(courseMemberAnswer!=null&&!courseMemberAnswer.getCourseTaskAnswerBaseList().stream().anyMatch(x->x.getCourseTask().equals(cbase)&&x.isPass())) {
						preFinished=true;
					}
					refTask.put("finished", preFinished);
					temp.put("refTask",refTask);
				}	
	 
			}
			if(!"taskblock".equals( oTaskList.get(i).getType())){		
				if(temp.getString("process") == "0" && curTask == null)
				{
					if(!(oTaskList.get(i).getType().equals(CourseTaskType_enum.offlinetask.toString())||
						 
							oTaskList.get(i).getType().equals(CourseTaskType_enum.virtualtask.toString())
							))
					{
						if(oTaskList.get(i).canDo( CommonHelper.getNew() ))
						{
							if(temp.getString("needfinishPerTask").equals("0"))
							{
								curTask = temp;	
							}
							
						}
					}
					
				}
			}
			
			//根据任务类型来作判断，若是类型需要将后面的任务添加到该章中
			if("taskblock".equals( oTaskList.get(i).getType())){			
				//JSONArray childTaskAry = new JSONArray();
				
				temp.put("childTasklist", new JSONArray());
				
				
				for(i=i+1; i<oTaskList.size(); ++i){
					if("taskblock".equals( oTaskList.get(i).getType())){//后面的任务类型为章，则退出当前循环
						i--;
						break;						
					}else{
						JSONObject childtemp = new JSONObject();
						childtemp.put("id", oTaskList.get(i).getId());
						childtemp.put("name", oTaskList.get(i).getTitle());
						childtemp.put("type",  oTaskList.get(i).getType());						
						childtemp.put("process","0");		
						childtemp.put("needSignPic",false);		
						oTaskList.get(i).getJsonData(childtemp,  request);					
						if(courseMemberAnswer!=null) {
							for(CourseTaskAnswerBase courseTaskAnswerBase :	courseMemberAnswer.getCourseTaskAnswerBaseList())
							{
								
								if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId()))
								{
									childtemp.put("process", courseTaskAnswerBase.getProcess());
									courseTaskAnswerBase.setJsonData(childtemp);
									break;
								}
							}	
						}
							
						childtemp.put("needfinishPerTask","0");
						
						if(course.getIsflowTaskOrder()!=null&&course.getIsflowTaskOrder())
						{  
							if(!childtemp.getString("process").equals("100")&& !preTaskIsFinish)
							{
								childtemp.put("needfinishPerTask","1");
							}
						}
						
						preTaskIsFinish = childtemp.getString("process").equals("100");
						//关联任务判断
						if(course.checkAssessedType(oTaskList.get(i))&&oTaskList.get(i).getRefTask()!=null) {
							CourseTaskBase cbase=oTaskList.get(i).getRefTask();
							JSONObject refTask=new JSONObject();
							boolean preFinished=true;
							//不满足关联任务条件则无法进入
							if(courseMemberAnswer!=null&&!courseMemberAnswer.getCourseTaskAnswerBaseList().stream().anyMatch(x->x.getCourseTask().equals(cbase)&&x.isPass())) {
								preFinished=true;
							}
							refTask.put("finished", preFinished);
							childtemp.put("refTask",refTask);
						}
//						temp.add(childtemp);
			
						if(!"taskblock".equals( oTaskList.get(i).getType())){		
							if(childtemp.getString("process") == "0" && curTask == null)
							{
								
								if(!(oTaskList.get(i).getType().equals(CourseTaskType_enum.offlinetask.toString())||
								 
										oTaskList.get(i).getType().equals(CourseTaskType_enum.virtualtask.toString())
										))
								{
									if(oTaskList.get(i).canDo( CommonHelper.getNew() ))
									{
										if(childtemp.getString("needfinishPerTask").equals("0"))
										{
											curTask = childtemp;
										}
										
									
									}
								}
								
							}
						}
						ary.add(childtemp);
					}					
				}
				
//				temp.put("childTasklist", childTaskAry);			
			}			
			
//			ary.add(temp);
		}
		
		retObject.put("tasks", ary);
		
		//部门人数+人员，去除重复人员，部门包含子部门
		List<Employee> courseMemberList=course.getEmployeeMemberList(dao,true);
	    Set<String> employeeSet=new HashSet<String>();//记录所有成员的ID
	    for(Employee emp: courseMemberList){
	    	employeeSet.add(emp.getId());
	    }
		retObject.put("memberNumber", employeeSet.size());
		
		JSONArray teacherAry = new JSONArray();
		List<Lecturer> teacherList=course.getLecturerList();
		if(teacherList != null && teacherList.size() >0){
			for(Lecturer teacher : teacherList){
				JSONObject object=new JSONObject();
				object.put("id", teacher.getId());
				object.put("teacherName", teacher.getName());
				object.put("teacherType", LangHelper.getMessage(teacher.getLecturerType().toString()));
				teacherAry.add(object);
			}		
		}
		retObject.put("lecturers", teacherAry);
		
		if(curTask != null)
		{
			retObject.put("curTask", curTask);
		}
		else
		{
			JSONObject temp = new JSONObject();
			temp.put("id", "###");
			temp.put("name", "");
			retObject.put("curTask", temp);
		}
		//操作日志-进入课程
		try {
			
			JSONArray logArray=new JSONArray();
			logArray.add("4000_43"+":"+course.getCode());
			logArray.add("auto_2028"+":"+course.getName());
			logArray.add("auto_1409"+":"+CommonHelper.formatTimestampToDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_2487",logArray.toJSONString());
		
		} catch (Exception e) {
			
		}		
		retObject.put("hasJoinedRoom", course.hasJoinedChatRoom(redisStringUtil));
		
		return retObject;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject getCourseMemberTaskInfo(HttpServletRequest request) {
		 
		CourseMember  courseMember = 	courseMemberDao.findByHql("from CourseMember as C where C.employee.id=\'"+GlobalInfo.getUserInfo()+"\' and C.owner.id=\'" + request.getParameter("courseid")+"\'");
		
		CourseTaskBase  courseTask = 	courseTaskBaseDao.findByHql("from CourseTaskBase as C where C.id=\'"+  request.getParameter("taskid")+"\'");
		
		Course course=courseDao.findById(request.getParameter("courseid"));
		
		JSONObject ret = new JSONObject(); 
		
		//只看自己
		ret.put("readField", request.getParameter("readField"));
		//返回章节目录
		List<CourseTaskBase> oTaskList = course.getCourseTaskBaseList();
		
		JSONArray ary = new JSONArray();
		
		for(int i=0; i<oTaskList.size(); ++i)
		{
			JSONObject temp = new JSONObject();
			temp.put("id", oTaskList.get(i).getId());
			temp.put("name", oTaskList.get(i).getTitle());
			temp.put("type",  oTaskList.get(i).getType());
			
			temp.put("process","0");
		 	
			oTaskList.get(i).getJsonData(temp,  request);
			
			for(int j=0; j<course.getCourseMemberAnswerList().size(); ++j)
			{
				CourseMemberAnswer courseMemberAnswer = course.getCourseMemberAnswerList().get(j);
				if(courseMemberAnswer.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
				{
					for(CourseTaskAnswerBase courseTaskAnswerBase :courseMemberAnswer.getCourseTaskAnswerBaseList())
					{
						
						if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId()))
						{
							temp.put("process", courseTaskAnswerBase.getProcess());
							break;
						}
					}
					
					break;
				}
				
			}
			//根据任务类型来作判断，若是类型需要将后面的任务添加到该章中
			if("taskblock".equals( oTaskList.get(i).getType())){			
				JSONArray childTaskAry = new JSONArray();
				for(i=i+1; i<oTaskList.size(); ++i){
					if("taskblock".equals( oTaskList.get(i).getType())){//后面的任务类型为章，则退出当前循环
						i--;
						break;						
					}else{
						JSONObject childtemp = new JSONObject();
						childtemp.put("id", oTaskList.get(i).getId());
						childtemp.put("name", oTaskList.get(i).getTitle());
						childtemp.put("type",  oTaskList.get(i).getType());						
						childtemp.put("process","0");					 	
						oTaskList.get(i).getJsonData(childtemp,  request);					
						for(int j=0; j<course.getCourseMemberAnswerList().size(); ++j)
						{
							CourseMemberAnswer courseMemberAnswer = course.getCourseMemberAnswerList().get(j);
							if(courseMemberAnswer.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
							{
								for(CourseTaskAnswerBase courseTaskAnswerBase :	courseMemberAnswer.getCourseTaskAnswerBaseList())
								{
								
									if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId()))
									{
										childtemp.put("process", courseTaskAnswerBase.getProcess());
										break;
									}
								}							
								break;
							}						
						}
						childTaskAry.add(childtemp);
					}					
				}
				temp.put("childTasklist", childTaskAry);			
			}
			
			
			ary.add(temp);
		}
		
		courseTask.getJsonData(ret, request);
		
		ret.put("tasks", ary);
		return ret;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject subVideoTask(HttpServletRequest request) {
		// TODO Auto-generated method stub
		return null;
	}
	@Autowired
	private MQSender mQSender;
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject subTask(HttpServletRequest request) throws Exception {
	  	//缓存中的id
		String taskid = UUID.randomUUID().toString();
		Map<String, Object > data = new HashMap<String, Object>();
		 
		data.put("taskid", taskid);		
		
	    data.put("data", request.getParameterMap());
	    	    	 
		return subTask(CommonHelper.getRealIp(GlobalInfo.getRequest()),request.getParameter("taskid"),data);
	}
	
	public JSONObject subTask(String ip,String taskid,Map<String, Object > data) throws Exception {
	    
		this.getmQSender().send(ExaminationMessageReceiver.subCourseTaskTopic, "sim", data );
	 
		Map<String, Object> logData = new HashMap<String , Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();
		
		systemData.put("taskID", new String[] {taskid});    // 前端传入真实的任务id
		systemData.put("userID", new String[] {GlobalInfo.getUserInfo()});
		systemData.put("operDesc", new String[] {"submitTask"});
		systemData.put("IP", new String[] {ip});
		
 		logData.put("data", systemData);
		
		this.getmQSender().send(SystemLogMessageReceiver.subTaskSystemLog, "sim", logData );

		String str = "";
		CourseTaskBase CourseTask = dao.findById(dao.getSession(), taskid, CourseTaskBase.class);
		if (CourseTask != null) {
			str += LangHelper.getMessage("4000_30") + ":" + CourseTask.getOwner().getName() + "," + LangHelper.getMessage("auto_1671") + ":" + CourseTask.getTitle();
		}

		JSONObject resultObj =new JSONObject();
		resultObj.put("taskid", data.get("taskid"));
		resultObj.put("desc", str);
		redisStringUtil.delete("DataCenter_LearningRank");
		
		return	OperResult.onlyCreateResult(OperResult.Success, resultObj);
			 
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void updateCompleteCredit(Session session,CourseMemberAnswer courseMemberAnswer) {
		 if(courseMemberAnswer.getCourse().getInductionSystemTrain()!=null || courseMemberAnswer.getCourse().getStudyGRTask()!=null) {
			 if(courseMemberAnswer.isCompleteCredit()) {
				 trainWebServer.createCompleteCredit(session,   courseMemberAnswer.getCourse().getInductionSystemTrain(),courseMemberAnswer.getEmployee(), courseMemberAnswer.getCourse());
			 }else if( courseMemberAnswer.getCourse() !=null &&  courseMemberAnswer.getEmployee() != null &&
					 courseMemberAnswer.getCourse().getProcess( courseMemberAnswer.getEmployee()) == 100 ) {//学习进度100%
				 trainWebServer.createSGTaskComplete(session,  courseMemberAnswer.getEmployee(), courseMemberAnswer.getCourse());
			 }
		 }
	}
	public CourseTaskQuestionDao getCourseTaskQuestionDao() {
		return courseTaskQuestionDao;
	}

	public void setCourseTaskQuestionDao(CourseTaskQuestionDao courseTaskQuestionDao) {
		this.courseTaskQuestionDao = courseTaskQuestionDao;
	}
	public JSONObject updateUseTime(HttpServletRequest request) {
	
		try(Session session = dao.openSession())
		{
			
			Transaction transaction = session.beginTransaction();
			
			CourseTaskAnswerBase perCourseTaskAnswerBase = dao.findById( session,request.getParameter("answerid"),CourseTaskAnswerBase.class); 
			
			if(perCourseTaskAnswerBase == null)
			{
				return null; 
			}
			if(request.getParameter("time") != null && !request.getParameter("time").isEmpty())
			{
				 perCourseTaskAnswerBase.setUseTime(Integer.parseInt( request.getParameter("time")));
			}
			
			if(request.getParameter("time") != null && !request.getParameter("time").isEmpty())
            {
                 this.updateCourseReport(dao.getSession(),perCourseTaskAnswerBase.getCourseTask().getOwner().getId(),perCourseTaskAnswerBase.getCourseMemberAnswer().getEmployee().getId(),perCourseTaskAnswerBase.getCourseMemberAnswer().getId());
            }
			
			transaction.commit();
			
			return OperResult.CreateResult(OperResult.Success);
			
		} catch (Exception e) {
			//死锁记录错误日志=
			return OperResult.onlyCreateResult(OperResult.Failed,"deadlock");
		}
		
	}
	public JSONObject getTaskCurrentTime(HttpServletRequest request) {
	
		JSONObject respon=new JSONObject();
		
		if(request.getParameter("id")!=null&&!request.getParameter("id").isEmpty()) {
			
			CourseTaskAnswerBase perCourseTaskAnswerBase = dao.findById(request.getParameter("id"),CourseTaskAnswerBase.class); 
			
			respon.put("currentTime", perCourseTaskAnswerBase.getUseTime());
		}
	
		return respon;
	}
		
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postCourseQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		CourseTaskQuestion question = new CourseTaskQuestion();
	 
		question.setTitle(request.getParameter("title"));
		question.setContent(request.getParameter("content"));
		question.setCourseTaskBase(	courseTaskBaseDao.findById(request.getParameter("taskid")));
		question.setCourse(	courseDao.findById(request.getParameter("courseid")));
		
		question.setEmployee(	employeeDao.findById(GlobalInfo.getUserInfo()));
		question.getCourse().getCourseTaskQuestionList().add(question);
		
		
		question.getCourseTaskBase().getCourseTaskQuestionList().add(question);
		
		courseTaskQuestionDao.save(question);
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postCourseMark(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id=request.getParameter("id");
		CourseTaskMark mark=null;
		if(id!=null) {
		
			mark=courseTaskMarkDao.findById(id);
		}else {
			mark = new CourseTaskMark();
			mark.setCourseTaskBase(	courseTaskBaseDao.findById(request.getParameter("taskid")));
			mark.setCourse(	courseDao.findById(request.getParameter("courseid")));
			mark.getCourse().getCourseTaskMarkList().add(mark);
			mark.getCourseTaskBase().getCourseTaskMarkList().add(mark);
			mark.setEmployee(	employeeDao.findById(GlobalInfo.getUserInfo()));
			courseTaskMarkDao.save(mark);
		}
		if(request.getParameter("title") != null && !request.getParameter("title").trim().isEmpty()) {
			mark.setTitle(request.getParameter("title"));
		}
		mark.setContent(request.getParameter("content"));

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject publishOrStop(HttpServletRequest request) {
		Course course =courseDao.findById(request.getParameter("id"));
		
		String canReview=request.getParameter("canReview") != null ? request.getParameter("canReview") : "";// -1不做改变，0关闭，1发布
		if(!canReview.isEmpty()) {
			//发布状态不做改变则不处理
			if(canReview.equals("-1") || 
					( canReview.equals("0") && course.getState() == TrainState.nopublish ) || 
					( canReview.equals("1") && course.getState() == TrainState.publish )) {
				return OperResult.CreateResult(OperResult.Success,course.getState().toString());
			}			
		}

		
		if(course.getState() == TrainState.publish)
		{
			course.setState(TrainState.nopublish);
		}
		else
		{
			String strError = course.checkTask(dao,this.trainWebServer.getMediator());
			
			if(!strError.isEmpty())
			{
				return OperResult.CreateResult(OperResult.Failed, strError);
			}
			if(course.getCourseTaskBaseList().stream().filter(x->x!=null&&!x.getType().equals("taskblock")).count()==0) {
				strError=""+LangHelper.getMessage("auto_1737")+"";
				return OperResult.CreateResult(OperResult.Failed, strError);
			}
			course.setState(TrainState.publish);
			
			if(canReview.isEmpty()) {//来自于结案时不提醒用户
				course.publishReminder(dao,dao.getSession());
			}
						
			course.createChatRoom();
		}
		courseDao.update(course);
		//最后添加防止内部错误返回日志未回退
		try {
			JSONArray logArray=new JSONArray();
			logArray.add("4000_43"+":"+course.getCode());
			logArray.add("auto_2028"+":"+course.getName());
			
			if(course.getState()==TrainState.publish) {
				
				this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_91",logArray.toJSONString());
			}else {
				
				this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1736",logArray.toJSONString());
			}
		} catch (Exception e) {
			
			e.printStackTrace();
		}
		
		
		
		return OperResult.CreateResult(OperResult.Success,course.getState().toString());
	}
	
	
	@Transactional(readOnly = true ,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject queryquestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		Course course = courseDao.findById(request.getParameter("id"));

		List<CourseTaskQuestion> courseTaskQuestions=course.getCourseTaskQuestionList().stream().collect(Collectors.toList());
		nTotalCount = course.getCourseTaskQuestionList().size();

		//排序
		Comparator<CourseTaskQuestion> qComparator=null;

		if(request.getParameter("sidx").toString().equals("title"))
		{
			Function<CourseTaskQuestion, String> titleFunction=CourseTaskQuestion::getTitle;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("task")) {
			qComparator=new Comparator<CourseTaskQuestion>() {

				@Override
				public int compare(CourseTaskQuestion o1, CourseTaskQuestion o2) {
					// TODO Auto-generated method stub
					return o1.getCourseTaskBase().getTitle().compareTo(o2.getCourseTaskBase().getTitle());
				}
			};
		}else if(request.getParameter("sidx").toString().equals("creater")) {
			qComparator=new Comparator<CourseTaskQuestion>() {

				@Override
				public int compare(CourseTaskQuestion o1, CourseTaskQuestion o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
			};
		}else if(request.getParameter("sidx").toString().equals("createtime")) {
			Function<CourseTaskQuestion, Timestamp> function=CourseTaskQuestion::getCreatetime;

			qComparator=Comparator.comparing(function);
		}else if(request.getParameter("sidx").toString().equals("lastanswertime")) {
			qComparator=new Comparator<CourseTaskQuestion>() {

				@Override
				public int compare(CourseTaskQuestion o1, CourseTaskQuestion o2) {

					List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers1= o1.getCourseTaskQuestionAnswer();

					CourseTaskQuestionAnswer lastAnswer1=courseTaskQuestionAnswers1.size()>0?courseTaskQuestionAnswers1.get(courseTaskQuestionAnswers1.size()-1):null;

					List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers2= o2.getCourseTaskQuestionAnswer();

					CourseTaskQuestionAnswer lastAnswer2=courseTaskQuestionAnswers2.size()>0?courseTaskQuestionAnswers2.get(courseTaskQuestionAnswers2.size()-1):null;

					String t1=lastAnswer1 !=null ? new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(lastAnswer1.getTime())).toString():"";
					String t2=lastAnswer2 !=null ? new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(lastAnswer2.getTime())).toString():"";
					return t1.compareTo(t2);
				}
			};
		}else if(request.getParameter("sidx").toString().equals("lasteanswer")) {
			qComparator=new Comparator<CourseTaskQuestion>() {

				@Override
				public int compare(CourseTaskQuestion o1, CourseTaskQuestion o2) {


					List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers1= o1.getCourseTaskQuestionAnswer();

					CourseTaskQuestionAnswer lastAnswer1=courseTaskQuestionAnswers1.size()>0?courseTaskQuestionAnswers1.get(courseTaskQuestionAnswers1.size()-1):null;

					List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers2= o2.getCourseTaskQuestionAnswer();

					CourseTaskQuestionAnswer lastAnswer2=courseTaskQuestionAnswers2.size()>0?courseTaskQuestionAnswers2.get(courseTaskQuestionAnswers2.size()-1):null;
					
					String t1=lastAnswer1 !=null ? lastAnswer1.getEmployee().getName():"";
					String t2=lastAnswer2 !=null ? lastAnswer2.getEmployee().getName():"";
					return t1.compareTo(t2);
				}
			};
		}
		String sortType=request.getParameter("sord");
		if(qComparator != null){
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}

			courseTaskQuestions.sort(qComparator);// 按照标题升序
		}
		
		// 内容查找过滤
		if (request.getParameter("content") != null&&!request.getParameter("content").isEmpty()) {

			courseTaskQuestions = courseTaskQuestions.stream()
					.filter(r -> r.getContent().contains(request.getParameter("content")))
					.collect(Collectors.toList());
		}
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
				&& i < courseTaskQuestions.size(); ++i) {
			DataRow oRow = oTable.newRow();

			CourseTaskQuestion member = courseTaskQuestions.get(i);

			oRow.setValue("id", member.getId());
			oRow.setValue("content", member.getContent());
			oRow.setValue("title", member.getTitle());
			oRow.setValue("task", member.getCourseTaskBase().getTitle());

			oRow.setValue("creater", member.getEmployee().getName());
 
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers= member.getCourseTaskQuestionAnswer();
			
			CourseTaskQuestionAnswer lastAnswer=courseTaskQuestionAnswers.size()>0?courseTaskQuestionAnswers.get(courseTaskQuestionAnswers.size()-1):null;
			if(lastAnswer!=null) {
				
				oRow.setValue("lasteanswer", lastAnswer.getEmployee().getName());
				
				oRow.setValue("lastanswertime",new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(lastAnswer.getTime())).toString());
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryquestion_Answer(HttpServletRequest request) {
		
		String id=request.getParameter("id");
		
		CourseTaskQuestion courseTaskQuestion=baseDaoNoGenerics.findById(id, CourseTaskQuestion.class);
		
		//分页
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;

		List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers=courseTaskQuestion.getCourseTaskQuestionAnswer();
		
		nTotalCount=courseTaskQuestionAnswers.size();
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)&& i < courseTaskQuestionAnswers.size(); ++i) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskQuestionAnswer courseTaskQuestionAnswer=courseTaskQuestionAnswers.get(i);

			oRow.setValue("id", courseTaskQuestionAnswer.getId());
			
			oRow.setValue("content", courseTaskQuestionAnswer.getContent());
			
			oRow.setValue("creater", courseTaskQuestionAnswer.getEmployee().getName());
			
			oRow.setValue("createtime",new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(courseTaskQuestionAnswer.getTime())).toString());

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}	 
	@Transactional(readOnly = true,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject querymark(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		Course course = courseDao.findById(request.getParameter("id"));

		nTotalCount = course.getCourseTaskMarkList().size();
		List<CourseTaskMark> courseTaskMarks=course.getCourseTaskMarkList().stream().collect(Collectors.toList());
		Comparator<CourseTaskMark> qComparator=null;

		if(request.getParameter("sidx").toString().equals("title"))
		{
			Function<CourseTaskMark, String> titleFunction=CourseTaskMark::getTitle;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("task")) {
			qComparator=new Comparator<CourseTaskMark>() {

				@Override
				public int compare(CourseTaskMark o1, CourseTaskMark o2) {
					// TODO Auto-generated method stub
					return o1.getTitle().compareTo(o2.getTitle());
				}
			};
		}else if(request.getParameter("sidx").toString().equals("creater")) {
			qComparator=new Comparator<CourseTaskMark>() {

				@Override
				public int compare(CourseTaskMark o1, CourseTaskMark o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
			};
		}else if(request.getParameter("sidx").toString().equals("createtime")) {
			Function<CourseTaskMark, Timestamp> function=CourseTaskMark::getCreatetime;

			qComparator=Comparator.comparing(function);
		}
		String sortType=request.getParameter("sord");
		
		if(qComparator != null){
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}

			courseTaskMarks.sort(qComparator);// 按照标题升序
		}

		// 内容查找过滤
		String otitle=request.getParameter("content");
		if ( otitle!= null&&!otitle.isEmpty()) {

			courseTaskMarks = courseTaskMarks.stream()
					.filter(r -> r.getContent().contains(request.getParameter("content")))
					.collect(Collectors.toList());
		}
		
		for (int i = nStartIndex; i < courseTaskMarks.size(); ++i) {
			DataRow oRow = oTable.newRow();

			CourseTaskMark member = courseTaskMarks.get(i);

			oRow.setValue("id", member.getId());

			oRow.setValue("title", member.getTitle());
			oRow.setValue("content", member.getContent());
			oRow.setValue("task", member.getCourseTaskBase().getTitle());

			oRow.setValue("creater", member.getEmployee().getName());
 
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			oTable.addRow(oRow);
		}
		nTotalCount=courseTaskMarks.size();
    		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryPapers(HttpServletRequest request) {

		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
				
		String id=request.getParameter("id");
		
		Course course=courseDao.findById(id);
		
		List<ExaminationPaper> examinationPapers=course.getExaminationPapers();
		
		nTotalCount=examinationPapers.size();
		
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < examinationPapers.size(); i++) {
			
			DataRow oRow = oTable.newRow();
			
			ExaminationPaper examinationPaper = examinationPapers.get(i);
			
			oRow.setValue("id", examinationPaper.getId());
			
			oRow.setValue("name", examinationPaper.getName());

			oRow.setValue("score", examinationPaper.getFixedAllScore()>=0? (examinationPaper.getFixedAllScore() >0? String.format("%.1f",examinationPaper.getFixedAllScore()):"0"):"--");
			
			oRow.setValue("type", examinationPaper.getTaskEnum().ordinal());
			
			oRow.setValue("create", examinationPaper.getCourse().getEmployee()!= null ?examinationPaper.getCourse().getEmployee().getName():""  
			
					);
			oRow.setValue("createtime", examinationPaper.getCreateTime()!=null?examinationPaper.getCreateTime().toString():"" );
			int number=0;
			if(examinationPaper.getTaskEnum().equals(Task_Enum.RANDOM)) {
				
				number=examinationPaper.getQuestionNumber(this.getRedisListUtil());
			}else {
				
				number=examinationPaper.getQuestions().size();
			}
			oRow.setValue("number",number);
			
		//	oRow.setValue("create", examinationPaper.getEmployee()!=null?examinationPaper.getEmployee().getName():"");
			
			oTable.addRow(oRow);
		}
			
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Autowired
	private RedisListUtil redisListUtil;
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deletePaper(HttpServletRequest request) {

		JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
		Course  course  =dao.findById(request.getParameter("ownerid"),Course.class);

		for (int i = 0; i < ary.size(); ++i) {
			
			String id=ary.getString(i);
			
			ExaminationPaper examinationPaper=examinationPaperDao.findById(id);
			
			if (examinationPaper.getCourseTaskExaminationList().size()!=0) {
				
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1738")+"");
			}
			if(course!=null) {
				course.getExaminationPapers().remove(examinationPaper);
			}
			examinationPaperDao.delete(ary.getString(i));
		}
		return OperResult.CreateResult(OperResult.Success);

	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject selectQuestionnaireForCourse(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<Questionnaire> questionnaireList = null;

		List<String> oFitlerList = new ArrayList<String>();

		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").toString().isEmpty()) {
			oFitlerList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
		}
		
		 
		oFitlerList.add("E.course.id=\'" + request.getParameter("ownerid") +"\'");
		
		String order = "";

//		if (request.getParameter("sidx").toString().equals("creatertime")) {
//			order = " order by E.createTime " + request.getParameter("sord").toString();
//		}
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
		questionnaireList = dao.findByHQL(
				"from Questionnaire as E " + TableHelper.buildfilter(oFitlerList, true) + order, Questionnaire.class);
		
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
		
		
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL(
						"select count(*) from Questionnaire  as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());

        for (int i = nStartIndex; i < filterQuestionnaireList.size()&&i<(nStartIndex+nRowsCount); i++) {
		    Questionnaire questionnaire =filterQuestionnaireList.get(i);
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", questionnaire.getId());
			oRow.setValue("name", questionnaire.getName());
			oRow.setValue("type", questionnaire.getType().getName());
			
			oRow.setValue("IsAnonymous", questionnaire.getIsAnonymous() ?""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"");
			
			
			
		 
			oRow.setValue("creater", questionnaire.getEmployee() == null ? "" : questionnaire.getEmployee().getName());
			oRow.setValue("remark", questionnaire.getRemark());
			oRow.setValue("creatertime",
					questionnaire.getCreateTimeEx() == null ? "" : questionnaire.getCreateTimeEx().toString());

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectPapers(HttpServletRequest request) {

		String id=request.getParameter("courseId");
		
		Course course=courseDao.findById(id);
		
		List<ExaminationPaper> examinationPapers=course.getExaminationPapers();
		
		JSONObject eJsonObj=new JSONObject();
		
		JSONArray eJsonAry = new JSONArray();

		for (ExaminationPaper examinationPaper : examinationPapers) {
			
			//List<CourseTaskExamination> courseTaskExaminations=examinationPaper.getCourseTaskExaminationList();
			
			JSONObject ejson=new JSONObject();
			
			ejson.put("name", examinationPaper.getName());
			
			ejson.put("id", examinationPaper.getId());
			
			//ejson.put("parentId", courseTaskExaminations.size()!=0?courseTaskExaminations.get(0).getId():"");
			
			eJsonAry.add(ejson);
		}
		
		eJsonObj.put("child", eJsonAry);//json数组添加到json中
		
		return eJsonObj;

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectCourseQuestionnaire(HttpServletRequest request) {

		String id=request.getParameter("courseId");
		
		Course course=courseDao.findById(id);
		
		List<Questionnaire> examinationPapers=course.getCourseQuestionnaireList();
		
		JSONObject eJsonObj=new JSONObject();
		
		JSONArray eJsonAry = new JSONArray();

		for (Questionnaire examinationPaper : examinationPapers) {
			
			 
			 
			JSONObject ejson=new JSONObject();
			
			ejson.put("name", examinationPaper.getName());
			
			ejson.put("id", examinationPaper.getId());
			 
			
			eJsonAry.add(ejson);
		}
		
		eJsonObj.put("child", eJsonAry);//json数组添加到json中
		
		return eJsonObj;

	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addExaminationTask(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id=request.getParameter("id");
		
		Course course=courseDao.findById(id);
		
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		CourseTaskExamination courseTaskExamination=new CourseTaskExamination();
		
		course.getCourseTaskBaseList().add(courseTaskExamination);
		courseTaskExamination.update( request,dao);
		if (StringUtils.isNotBlank(request.getParameter("isEasyCourse"))) {
			ExaminationPaper examinationPaper = dao.findById(request.getParameter("paperId"), ExaminationPaper.class);
			course.clonePager2Course(dao.getSession(), dao, examinationPaper);
		}
		courseTaskExamination.setCourseTaskType(CourseTaskType_enum.examinationtask);
		boolean mustDone=Boolean.parseBoolean(request.getParameter("mustDone"));
		courseTaskExamination.setMustDone(mustDone);
		//初始化的同时初始化异常信息类，并进行关联
		ExamTaskEmployeeRunState ers=new ExamTaskEmployeeRunState();
		ers.setExamination(courseTaskExamination);
		dao.save(ers);
		
		courseTaskBaseDao.save(courseTaskExamination);
		
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
	    return OperResult.CreateResult(OperResult.Success);
	}
	

	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addQuestionnaireTask(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id=request.getParameter("id");
		
		String title=request.getParameter("title");
		 
		
		Questionnaire questionnaire = dao.findById(request.getParameter("Questionnaireid"), Questionnaire.class);
		
		Course course=courseDao.findById(id);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		CourseTaskQuestionnaire courseTaskQuestionnaire=new CourseTaskQuestionnaire(); 
		
		courseTaskQuestionnaire.update(request, dao);
		courseTaskQuestionnaire.setCourseTaskType(CourseTaskType_enum.Questionnairetask);
		
		course.getCourseTaskBaseList().add(courseTaskQuestionnaire);
		if (StringUtils.isNotBlank(request.getParameter("isEasyCourse"))) {
			try {
				Questionnaire copy_questionnaire = questionnaire.copy(dao.getSession(), dao, false);
				copy_questionnaire.setCourse(course);
				copy_questionnaire.setPart(true);
				dao.save(dao.getSession(), copy_questionnaire);
				course.getCourseQuestionnaireList().add(copy_questionnaire);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
		
		dao.save(courseTaskQuestionnaire );
		
	    return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateCourseTask(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String taskId=request.getParameter("taskId");
		
		CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(taskId);
		if (courseTaskBase.getOwner().refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		
		boolean needConfirm=false;
		//判断文档任务是否有学员参与学习，且修改了任务时间
		String courseId=request.getParameter("courseId");
		if(courseId != null && !courseId.isEmpty()) {
			Course course =dao.findById(courseId, Course.class);
			needConfirm=courseTaskBase.needConfirmCourseScore(course,request,"finishType","starttime","endtime");
		}
		{
			courseTaskBase.update(request,dao);
			//初始化缓存，重载实现多个缓存接口
			courseTaskBase.clearCache(redisStringUtil);
		}
		courseTaskBaseDao.update(courseTaskBase);
		
		//报表更新
		updateCourseReport(courseTaskBaseDao.getSession(), courseTaskBase.getOwner().getId(), null, null);
		return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTaskInfoById(HttpServletRequest request) throws ParseException {
		// TODO Auto-generated method stub
	
		String taskId=request.getParameter("id");
		
		String type=request.getParameter("type");
		
		JSONObject courseInfo=new JSONObject();
		
		CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(taskId);
		
		if(courseTaskBase.getClass().equals(CourseTaskOTSTrain.class) || courseTaskBase.getClass().equals(CourseTaskPano.class)) {//判断是否为OTS云培训类或360全景
			
			Course course= courseDao.findById(request.getParameter("ownerid"));
			if(course != null) {
				courseInfo.put("hasMember", course.targetTaskHasAnswer(taskId));
			}			
			
		}
		
		courseInfo.put("title", courseTaskBase.getTitle());
		
		courseInfo.put("name", courseTaskBase.getTitle());
		if (courseTaskBase.getType().equals("Questionnairetask")) {
			CourseTaskQuestionnaire courseTaskQuestionnaire = (CourseTaskQuestionnaire) courseTaskBase;
			courseInfo.put("name", courseTaskQuestionnaire.getQuestionnaire().getName());
		} else if (courseTaskBase.getType().equals("examinationtask")) {
			courseInfo.put("isTemplatePaper", true);
		}

		courseInfo.put("taskId",courseTaskBase.getId());
		
		courseInfo.put("type",courseTaskBase.getType());//返回type不是typeText
		 
		courseTaskBase.getJsonData(courseInfo,  request);
		
		List<CourseTaskAnswerBase> courseTaskAnswerBases=courseTaskAnswerBaseDao.findByHQL("from CourseTaskAnswerBase where courseTask.id=\'"+taskId+"\'");
		if(courseTaskAnswerBases.size()>0) {
			
			courseInfo.put("hasLearn", "1");
			
		//	return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1739")+"");
		}
		else
		{
			courseInfo.put("hasLearn", "0");
		}
		if(courseTaskBase.getOwner().getState().equals(TrainState.publish)) {
			
			courseInfo.put("hasPublish", "1");
		}else {
			courseInfo.put("hasPublish", "0");
		}
		// 如果培训计划有提交记录全景配置无法修改
		if (courseTaskBase.getOwner().refStudyGroupHasRecords()) {
			courseInfo.put("hasSGRecord", true);
		}
		courseInfo.put("profile", courseTaskBase.getProfile());
		return courseInfo;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postCourseQuestionAnswer(HttpServletRequest request) {
		// TODO Auto-generated method stub
			String id=request.getParameter("id");
			
			String content=request.getParameter("content");
			
			CourseTaskQuestion c_question=baseDaoNoGenerics.findById(id,CourseTaskQuestion.class);
			
			CourseTaskQuestionAnswer courseTaskQuestionAnswer=new CourseTaskQuestionAnswer();
			
			courseTaskQuestionAnswer.setContent(content);
			
			courseTaskQuestionAnswer.setCourseTaskQuestion(c_question);
			
			courseTaskQuestionAnswer.setEmployee(baseDaoNoGenerics.findById(GlobalInfo.getUserInfo(),Employee.class));
			
			baseDaoNoGenerics.save(courseTaskQuestionAnswer);
			
			c_question.getCourseTaskQuestionAnswer().add(courseTaskQuestionAnswer);
			
			return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editCourseQuestionAnswer(HttpServletRequest request) {
		// TODO Auto-generated method stub
			String id=request.getParameter("id");
			
			String content=request.getParameter("content");
			
			CourseTaskQuestionAnswer courseTaskQuestionAnswer=baseDaoNoGenerics.findById(id, CourseTaskQuestionAnswer.class);
			
			courseTaskQuestionAnswer.setContent(content);
			
			return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCourseMark(HttpServletRequest request) {
		//点击每一项后面的删除按钮进行删除
		String id=request.getParameter("id");
		if(id != null &&  !id.toString().trim().isEmpty()){		

			CourseTaskMark mark=courseTaskMarkDao.findById( id);	
			mark.getCourse().getCourseTaskMarkList().remove(mark);
			mark.getCourseTaskBase().getCourseTaskMarkList().remove(mark);
			courseTaskMarkDao.delete(id);
		}else{
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
			if(ids != null){
				for (int i = 0; i < ids.size(); ++i) {
					CourseTaskMark mark=courseTaskMarkDao.findById(ids.get(i).toString());	
					mark.getCourse().getCourseTaskMarkList().remove(mark);
					mark.getCourseTaskBase().getCourseTaskMarkList().remove(mark);
					courseTaskMarkDao.delete(ids.get(i).toString());
				}
			}	
		}		

		return OperResult.CreateResult(OperResult.Success);
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	public JSONObject addcourse(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONObject workflowret  = new JSONObject();
		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();
			Map<String, String[]> param = new HashMap<String, String[]>();
			
			param.put("wfid", new String[1]);
			param.put("TableType", new String[1]);
			param.get("TableType")[0] = ApplyAddCourseTable.tableName;
			 
		 
			
		 //pplyAddCourseTable
		 	 
		
			param.put("actionStartId", new String[1]);
			
			param.get("actionStartId")[0] =  dao.findById(session,request.getParameter("id"), Course.class).getWfid();
			
			
			
			param.put("oper", new String[1]);
			param.get("oper")[0] = TableOperResult.sub;

			param.put("typeid", new String[1]);
			param.get("typeid")[0] = "ffff";

			param.put("_creater", new String[1]);
			param.get("_creater")[0] = "";
			
			
			param.put("courseid", new String[1]);
			param.get("courseid")[0] = request.getParameter("id");
			
			param.put("employeeid", new String[1]);
			param.get("employeeid")[0] =  GlobalInfo.getUserInfo();
			
			param.put("remark", new String[1]);
			param.get("remark")[0] =   request.getParameter("remark");
			
			
			param.put("nextdeal", new String[1]);
			param.get("nextdeal")[0] =  request.getParameter("nextdeal");
			
			try
			{
				workflowret =	trainWebServer.getMediator().dealWorkFlow(session,   param);
			}
			catch(Exception ep)
			{
				return OperResult.onlyCreateResult(OperResult.Failed,ep.getMessage());
			}
			
			try
			{
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return OperResult.onlyCreateResult(OperResult.Failed,ep.getMessage());
			}
			
			
		}
		return   OperResult.CreateResult(OperResult.Success,  workflowret.toString()); 
	}

	/**返回人员本课程的任务进度，考试报告等
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTask_Member(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);

		JSONObject data = queryTask_Member_Inner(request);

		JSONArray osArray=data.getJSONArray("records");

		for (int i = 0; i < osArray.size(); i++) {

			DataRow oRow = oTable.newRow();

			JSONObject aJson=osArray.getJSONObject(i);
				
			oRow.setValue("id",aJson.get("id"));

			oRow.setValue("score",aJson.get("score"));

			oRow.setValue("answerid",aJson.get("answerid"));

			oRow.setValue("isAnonymous",aJson.get("isAnonymous"));

			oRow.setValue("typecode",aJson.get("typecode"));

			oRow.setValue("type",aJson.get("type"));
			
			oRow.setValue("name",aJson.get("name"));
			
			oRow.setValue("weight",aJson.get("weight"));

			oRow.setValue("process",aJson.get("process"));
			
			oRow.setValue("useTime",aJson.get("useTime"));

			oRow.setValue("employeename",aJson.get("employeename"));

			oRow.setValue("employeeId",aJson.get("employeeId"));

			oRow.setValue("SignImg",aJson.get("SignImg"));
			
			oRow.setValue("oper",aJson.get("oper"));
			
			oTable.addRow(oRow);
		}	

		return TableHelper.createJsonFromTable(request, oTable, data.getInteger("total"));
	}
	
	
	public JSONObject queryTask_Member_Inner(HttpServletRequest request) {
		
		JSONObject returnObj = new JSONObject();

		//多页面复用，membreId可能未成员id或answerid
		String memebreId=request.getParameter("id");//memberId

		String courseId=request.getParameter("courseId");

		//分页
		int nTotalCount = 0;

		int nRowsCount = TableHelper.parseRows(request);

		int nStartIndex = TableHelper.parseStartIndex(request);

		List<Employee> employeeList = new ArrayList<>();

		CourseMember courseMember  = null;
		//排序
		try
		{
			courseMember = courseMemberDao.findById(memebreId);
		}
		catch(Exception ep)
		{

		}
		CourseMemberAnswer answer =   null;

		try
		{ 
			answer =   dao.findById(memebreId, CourseMemberAnswer.class);
			employeeList.add(answer.getEmployee());
		}
		catch(Exception ep)
		{

		}
		List<CourseMemberAnswer> courseMemberAnswers= new ArrayList<CourseMemberAnswer>();
		if(answer == null)
		{
			List<String> ids=new ArrayList<>();

			if (courseMember != null) {
				employeeList = courseMember.getEmployeeList();
				ids=employeeList.stream().map(Employee::getId).collect(Collectors.toList());
			} else {
				String userid=request.getParameter("userid");
				if(userid==null||userid.isEmpty()||userid=="undefined") {
					userid=request.getParameter("id");
				}
				ids.add(userid);
			}
			//获取任务对象
			List<List<String>> lids=CommonHelper.sliceList(ids);
			for (List<String> list : lids) {
				courseMemberAnswers.addAll(courseMemberAnswerDao.findAnswerByEmployee(courseId,list));
			}
			if(courseMemberAnswers.size()==0) {
				returnObj.put("records", new JSONArray());
				returnObj.put("total", 0);
				return returnObj;
			}
		}
		else
		{
			courseMemberAnswers.add(answer);
		}
		int i=0;

		Course course = dao.findById(courseId, Course.class);		

		Map<String,Set<CourseTaskAnswerBase>> empCourseTaskAnswerBaseMap=new HashMap<String,Set<CourseTaskAnswerBase>>();//人员关联的任务回答集合
		boolean loadEmp=false;
		if(employeeList.size()==0) {
			loadEmp=true;
		}
		for (CourseMemberAnswer courseMemberAnswer : courseMemberAnswers) {
			Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
			for(	CourseTaskAnswerBase base : courseTaskAnswerBases) {
				if(empCourseTaskAnswerBaseMap.get(courseMemberAnswer.getEmployee().getId()) == null) {
					empCourseTaskAnswerBaseMap.put(courseMemberAnswer.getEmployee().getId(),new HashSet<CourseTaskAnswerBase>());
				}
				empCourseTaskAnswerBaseMap.get(courseMemberAnswer.getEmployee().getId()).add(base);
			}		
			if(loadEmp) {
				employeeList.add(courseMemberAnswer.getEmployee());
			}
		}

		JSONArray records = new JSONArray();

		nTotalCount+= course.getCourseTaskBaseList().size() * employeeList.size() ;
		for(Employee employee : employeeList) {
			for(CourseTaskBase courseTaskBase : course.getCourseTaskBaseList()) {
				
				JSONObject row = new JSONObject();

				if(!(i >= nStartIndex && i< nStartIndex + nRowsCount))
				{
					i++;
					continue;
				}

				i++;

				Set<CourseTaskAnswerBase> currentEmpAllAnswers=  empCourseTaskAnswerBaseMap.get(employee.getId());//获取当前人员的回答

				CourseTaskAnswerBase courseTaskAnswerBase=null;
				if(currentEmpAllAnswers != null) {

					for(CourseTaskAnswerBase answerBase : currentEmpAllAnswers) {
						if(answerBase.getCourseTask().equals(courseTaskBase)) {
							courseTaskAnswerBase=answerBase;
							break;
						}

					}

				}


				if(courseTaskAnswerBase != null) {
					//如果为考试对象返回考试报告id
					if(courseTaskBase.getType().equals("examinationtask") ) {

						JSONObject examResult = ((CourseExaminationAnswer)courseTaskAnswerBase).getScore()  ; 

						if(examResult != null)
						{ 
							row.put("id",examResult.getString("id"));
							row.put("score",  examResult.getString("score"));
						}
						else
						{
							row.put("id","-1");
						}
					}
					else if( courseTaskBase.getType().equals("execisetask")) {

						JSONObject examResult = ((CourseExaminationAnswer)courseTaskAnswerBase).getExercisScore(); 

						if(examResult != null)
						{ 
							row.put("id",examResult.getString("id"));
							row.put("score",  examResult.getString("score"));
						}
						else
						{
							row.put("id","-1");
						}
					}
					else if(courseTaskBase.getType().equals("Questionnairetask")) {

						CourseTaskQuestionnaire courseTaskQuestionnaire = dao.findById(courseTaskBase.getId(), CourseTaskQuestionnaire.class);
						row.put("id", courseTaskQuestionnaire.getQuestionnaire().getId());
						row.put("answerid",courseTaskAnswerBase.getId());
						row.put("isAnonymous",courseTaskQuestionnaire.getQuestionnaire().getIsAnonymous());

					}else if(courseTaskBase.getType().equals("offlinetask")) {

						CourseTaskOffline courseTaskOffline = dao.findById(courseTaskBase.getId(), CourseTaskOffline.class);

						row.put("id", courseTaskOffline.getId());

						row.put("score",((CourseOfflineAnswer)courseTaskAnswerBase).getOfflineScore());

					} else {

						row.put("score", courseTaskAnswerBase.getAssessScoreToString());
						row.put("id", courseTaskBase.getId());
					}
				}else {
					row.put("id", UUID.randomUUID().toString().replace("-", ""));
				}


				row.put("typecode",courseTaskBase.getClass().getSimpleName());
				row.put("type",courseTaskBase.getTypeText());
				row.put("name",courseTaskBase.getTitle());
				row.put("weight",courseTaskBase.getWeight());
				row.put("process", courseTaskAnswerBase != null ? courseTaskAnswerBase.getProcess() : "0");
				row.put("useTime", courseTaskAnswerBase != null ?  courseTaskAnswerBase.getUseTime() : "0");
				row.put("employeename", employee.getName() );

				JSONObject oparam=new JSONObject();
				oparam.put("employeeId", employee.getId());
				oparam.put("answerid",  courseTaskAnswerBase != null  ? courseTaskAnswerBase.getId() : "");

				if( courseTaskAnswerBase != null  && courseTaskAnswerBase.getSignImgServerPath() != null && !courseTaskAnswerBase.getSignImgServerPath().isEmpty())
				{
					String strTemp = DistributionBaseMgr.getPreViewUrl(request, courseTaskAnswerBase.getSignImgServerPath()) ;
					if(!strTemp.isEmpty()){//判断文件是否存在
						row.put("SignImg",strTemp);	
						try {
							InputStream stream = distribute.getFileInputStream(courseTaskAnswerBase.getSignImgServerPath());
							row.put("signStream", stream);

						} catch (IOException e) {
 							e.printStackTrace();
						}
					}
				}
				row.put("oper", courseTaskAnswerBase != null ? oparam : "");

				records.add(row);
			}

		}
		returnObj.put("records", records);
		returnObj.put("total", nTotalCount);
		
		return returnObj;
	}
	
	/**返回当前部门的人员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMember_Department(HttpServletRequest request) {
		
		String memebreId=request.getParameter("id");//memberId

		
		String courseId=request.getParameter("courseId");
		
		CourseMember courseMember =courseMemberDao.findById(memebreId);
		
		String departId=courseMember.getDepartment().getId();//memberId
		
		//分页
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
		//排序
		
		Department department=departmentDao.findById(departId);
		//获取任务对象
		List<Employee> employees=department.getEmployeeList(true);

		nTotalCount=employees.size();
		for (int i = nStartIndex; i < employees.size()&&i<(nStartIndex+nRowsCount); i++) {
			
			Employee employee=employees.get(i);
			DataRow row = oTable.newRow();
			row.setValue("id", employee.getId());
			row.setValue("name",employee.getName());

			oTable.addRow(row);
			
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyCourse(HttpServletRequest request, MultipartFile fromFile) throws Exception {
		
		String id=request.getParameter("id");
		String remark=request.getParameter("remark");
		String name=request.getParameter("name");
		String typeId=request.getParameter("typeid");
		String score=request.getParameter("score");
		Boolean vessionUp=request.getParameter("vessionCheck")!=null;
		Boolean copyMember=request.getParameter("copyMember")!=null;
		
		Course course=dao.findById(id, Course.class);
		
		Course c_course=course.copy(dao.getSession(),dao, copyMember  );
		c_course.setIsTemplate(false);
		this.updateCourseReport(dao.getSession(),c_course.getId(),null,null);
		//hidden
		if (request.getParameter("hidden") != null  && request.getParameter("hidden").equals("1")) {//是否隐藏该课程,来自于培训实施计划申请所以不复制培训计划
			c_course.setTrainPlan(null);
		}
		
		
		c_course.Update(request,fromFile, baseDaoNoGenerics);
		
		
		c_course.setState(TrainState.nopublish);
	
	//	c_course.setName(name);
	//	c_course.setType(commTreeDao.findById(typeId));
		///c_course.setRemark(remark);
	//	c_course.setWfid(request.getParameter("wfid"));
		//c_course.isOpen = request.getParameter("isopen").equals("1");
		
		//c_course.setScore(Integer.parseInt(score));
			if(vessionUp) {
				if(course.getParent()!=null) {
					c_course.setVessionTag(course.getParent().getHistoryVession().size()+1);
					c_course.setParent(course.getParent());
					course.getParent().getHistoryVession().add(c_course);
				}else {
					course.getHistoryVession().add(c_course);
					c_course.setParent(course);
				}
			}
			dao.save(c_course);
			
			String fileUrl="";
			if (c_course.getImgServerPath() != null) {

				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//fileUrl=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+c_course.getImgServerPath(); 	
				fileUrl =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), c_course.getImgServerPath());
			}
			
			JSONObject obj=new JSONObject();
			obj.put("courseID", c_course.getId());
			obj.put("fileUrl", fileUrl);
			try {
				//操作日志--国际国际化转换，auto_2515=编辑课程 3000_89=创建课程
				JSONArray logParams=new JSONArray();
				JSONObject oldCourse=course.getJsonData();
				//只显示被修改过的属性
				logParams.add("3000_157"+":"+course.getCode()+"-"+c_course.getCode());
				if(!oldCourse.get("name").equals(c_course.getName())) {
					logParams.add("auto_2028"+":"+oldCourse.get("name")+"-->"+c_course.getName());
				}
				if(!oldCourse.get("typeid").equals(c_course.getType().getId())) {
					logParams.add("auto_2386"+":"+oldCourse.get("type")+"-->"+c_course.getType().getName());
				}
				if(!oldCourse.get("lectures").equals(c_course.getLectureString())) {
					logParams.add("auto_1659"+":"+oldCourse.get("lectures")+"-->"+c_course.getLectureString());
				}
				//培训计划空判断
				//if(!oldCourse.get("trainPlan").equals(course.getTrainPlan())) {
					//logParams.add(LangHelper.getMessage("auto_2517")+":"+oldCourse.get("lectures")+"-->"+course.getLectureString());		
				//}
				if(!oldCourse.get("score").equals(c_course.getScore())) {
					logParams.add("auto_2517"+":"+oldCourse.get("score")+"-->"+c_course.getScore());
				}
				this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_157",logParams.toJSONString());
			} catch (Exception e) {
				//防止日志报错破坏主逻辑
				e.printStackTrace();
			}


			return OperResult.CreateResult(OperResult.Success,obj.toString());

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getCourseGeneral(HttpServletRequest request) {
		String id=request.getParameter("id");
		Course course=courseDao.findById(id);
		
		JSONObject backJson=new JSONObject();

		 	
		//计算学员人数
		/*for (CourseMember courseMember : courseMembersDepartment) {
			
			Department department=courseMember.getDepartment();
			
			List<Employee> employees=department.getEmployeeList();
			
			memberCount+=employees.size();
			
			for (Employee employee : employees) {
				
				for (CourseMember cMember  : courseMembersEmployee) {
					
					if(cMember.getEmployee().getId().equals(employee.getId())) {
						
						memberCount--;
					}
				}

			}
		}*/
		backJson.put("unMarked", examinationReportDao.selectExaminationReportByMakeState(id,false,"forCourse").size());
		backJson.put("markNumber", course.getCourseTaskMarkList().size());
		backJson.put("studentNumber", course.getEmpCount(dao));
		backJson.put("question", course.getCourseTaskQuestionList().size());
		
		return backJson;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getTaskStatistic(HttpServletRequest request) {
		// 分页
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=request.getParameter("id");
		Course course=courseDao.findById(id);
		
		if(course == null){
			return TableHelper.createJsonFromTable(request, oTable, 0);
		}
		
	
		List<CourseTaskBase> courseTaskBases=course.getCourseTaskBaseList();
		
		List<CourseTaskBase> filterCourseTaskBases=new ArrayList<CourseTaskBase>();
		if(courseTaskBases != null){
			filterCourseTaskBases=courseTaskBases.stream().collect(Collectors.toList());
		}
		
		
		//名称过滤
		if (request.getParameter("employeeName") != null&&!request.getParameter("employeeName").isEmpty()) {

			filterCourseTaskBases = filterCourseTaskBases.stream()
					.filter(r -> r.getTitle().contains(request.getParameter("employeeName")))
					.collect(Collectors.toList());
		}

		
		int taskCount=filterCourseTaskBases.size();
		
		int empCount=0;
		if(course.isPart() && course.getOwnerTrainClass() != null) {
			empCount=course.getOwnerTrainClass().getEmployeeMemberList(dao,true).size();
		}else {
			empCount=course.getEmployeeMemberList(dao,true).size();	 
		}
		
	
		int index = 0;
		
		for (int i=0;i< filterCourseTaskBases.size();i++) {
			CourseTaskBase courseTaskBase=filterCourseTaskBases.get(i);
			
			if(courseTaskBase.getType().equals("taskblock")) {
				taskCount--;//章节块不计入任务数目中
				continue;
			}
			
			if(index>= nStartIndex && index< nStartIndex+nRowsCount){ //只添加分页需要的数据
				
				
			DataRow oRow = oTable.newRow();
			int process=0;
			int courseAnswerCount=0;
			List<CourseMemberAnswer> courseMemberAnswers=course.getCourseMemberAnswerList();
			for (CourseMemberAnswer courseMemberAnswer  : courseMemberAnswers) {
				
				Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
				
				for (CourseTaskAnswerBase a_base : courseTaskAnswerBases) {
					
					if(a_base.getCourseTask().equals(courseTaskBase)){
						process+=a_base.getProcess();
						courseAnswerCount++;
					}
				}
			}
			oRow.setValue("id", courseTaskBase.getId());
			oRow.setValue("task", courseTaskBase.getTypeText());
			oRow.setValue("name", courseTaskBase.getTitle());
			oRow.setValue("process", empCount!=0?process/empCount:0);
			try {
				oRow.setValue("starttime", courseTaskBase.getStartTime() != null ? CommonHelper.formatTimestamp(  courseTaskBase.getStartTime(), "yyyy-MM-dd"):"" );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				oRow.setValue("endtime", courseTaskBase.getEndTime() != null ?  CommonHelper.formatTimestamp(  courseTaskBase.getEndTime(), "yyyy-MM-dd"):"" );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			oRow.setValue("competeRate", empCount!=0?process/empCount>100?100:process/empCount:0);
			oTable.addRow(oRow);
		}
			index++;
		}
		//返回员工人数，构造前端列格的参数
		return TableHelper.createJsonFromTable(request, oTable, taskCount);
	}
	
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getStudentStatistic(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);

		JSONObject data = getStudentStatisticInner(request);

		JSONArray osArray=data.getJSONArray("records");

		for (int i = 0; i < osArray.size(); i++) {

			DataRow oRow = oTable.newRow();

			JSONObject aJson=osArray.getJSONObject(i);

			oRow.setValue("id",aJson.get("id"));

			oRow.setValue("name",aJson.get("name"));

			oRow.setValue("dname",aJson.get("dname"));

			oRow.setValue("time",aJson.get("time"));

			oRow.setValue("process",aJson.get("process"));

			oRow.setValue("score",aJson.get("score"));
			
			oRow.setValue("result",aJson.get("result"));
			
			
			oTable.addRow(oRow);
		}	

		return TableHelper.createJsonFromTable(request, oTable, data.getInteger("total"));

	}
	
	public JSONObject getStudentStatisticInner(HttpServletRequest request) {
	
		JSONObject returnObj = new JSONObject();
		
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int memberCount=0;
		String id=request.getParameter("id");
		Course course=courseDao.findById(id);
		List<Employee> employeeList = null;
		if(course.isPart() && course.getOwnerTrainClass() != null) {
			employeeList=course.getOwnerTrainClass().getEmployeeMemberList(dao,true);	  
		}else {
			employeeList=course.getEmployeeMemberList(dao,true);
		}
		
		if(employeeList == null) {
			employeeList = new ArrayList<Employee>(); 
		}
		
		List<Employee> oFileterEmployeeList = employeeList.stream().collect(Collectors.toList());

		String state = request.getParameter("state");
		String ename = request.getParameter("name");

		if(StringUtils.isNotBlank(state)&& StringUtils.isNotBlank(ename)) {
			if(state.equals("0")) {//全部
				oFileterEmployeeList = oFileterEmployeeList.stream().filter(e-> ( (e != null && e.getName().contains(ename)) ||
						(e != null && e.getDepartment() != null && e.getDepartment().getName().contains(ename)))).collect(Collectors.toList());	
			}
			if(state.equals("1")) {//人员
				oFileterEmployeeList = oFileterEmployeeList.stream().filter(e-> (e != null && e.getName().contains(ename))).collect(Collectors.toList());

			}else if(state.equals("2")) {//部门
				oFileterEmployeeList = oFileterEmployeeList.stream().filter(e-> (e != null && e.getDepartment() != null && e.getDepartment().getName().contains(ename))).collect(Collectors.toList());
			}
		}
			
		if(request.getParameter("employeeName") != null)
		{
			String empName = request.getParameter("employeeName");
			oFileterEmployeeList = oFileterEmployeeList.stream().filter(e-> (e != null && e.getName().contains(empName))).collect(Collectors.toList());

		}
		memberCount=oFileterEmployeeList.size();
		JSONArray records = new JSONArray();
		
		for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<oFileterEmployeeList.size() ;i++) {  
			Employee courseMember =oFileterEmployeeList.get(i);
			if(courseMember!=null) {
 
				JSONObject oRow =new JSONObject();
				
				oRow.put("id", courseMember.getId());
				oRow.put("name", courseMember.getName());
				oRow.put("code", courseMember.getCode());
				oRow.put("dname", courseMember.getDepartment().getName());
				oRow.put("time", course.getMemberInTime( courseMember )!=null?course.getMemberInTime( courseMember ).toString():"");
				oRow.put("process",  course.getProcess(courseMember));

 				CourseMemberAnswer answer =course.getAnswer(courseMember); 
	
				oRow.put("score", answer == null?"":( answer.isCompleteCredit()?course.getScore():0));
					
				oRow.put("result",  answer == null ? "0.00": String.format("%.2f",course.getAssessScore(answer)));

				records.add(oRow); 
			} 
			
		}
		
		returnObj.put("records", records);
		returnObj.put("total", memberCount);
		
 		return returnObj;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTaskProcessDetail(HttpServletRequest request) {
		
		// 分页
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=StringUtils.isNotBlank(request.getParameter("0")) ? request.getParameter("0") : request.getParameter("id") ;
		int memberCount=0;
		int studetnTaskState=0;
		CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(id);
		
		Course course=courseTaskBase.getOwner();
		
		if(course.isPart()&&course.getOwnerTrainClass()!=null) {
			
			List<Employee> trainClassMembers=course.getOwnerTrainClass().getEmployeeMemberList(dao,true);
			
			String filterName= request.getParameter("_name");
			String filterCode= request.getParameter("_code");
			List<String> filterCodeList = StringUtils.isNotBlank(filterCode) ? Arrays.asList(filterCode.split(",")): new ArrayList<String>();
			
			List<Employee> tempList =trainClassMembers.stream().filter(q->( (StringUtils.isBlank(filterName)  || q.getName().contains(filterName)) &&
					(StringUtils.isBlank(filterCode)  || filterCodeList.contains(q.getCode())  || (StringUtils.isNotBlank(q.getClerkcode()) && filterCodeList.contains(q.getClerkcode()) )))).collect(Collectors.toList());
			
			trainClassMembers= tempList;
			
		 
				memberCount=trainClassMembers.size();
				for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<trainClassMembers.size() ;i++) {  
				   Employee Eiter = trainClassMembers.get(i);
					
					List<CourseMemberAnswer> courseMemberAnswerLists=null;
					  {
					 
						
						DataRow oRow = oTable.newRow();
						int process=0;
						oRow.setValue("id", Eiter.getId());
						oRow.setValue("name", Eiter.getName());
						courseMemberAnswerLists=course.getCourseMemberAnswerList().stream().filter(c->c.getEmployee().getId().equals(Eiter.getId())).collect(Collectors.toList());
						studetnTaskState=-1;
						for (CourseMemberAnswer cMmAnswer : courseMemberAnswerLists) {
							Set<CourseTaskAnswerBase> courseTaskAnswerBases=cMmAnswer.getCourseTaskAnswerBaseList();

							for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
								
								if(courseTaskAnswerBase.getCourseTask().equals(courseTaskBase)) {
									process=courseTaskAnswerBase.getProcess();
									
									oRow.setValue("studytime", courseTaskAnswerBase.getUseTime());
									if(courseTaskAnswerBase.getSignImgServerPath() != null && !courseTaskAnswerBase.getSignImgServerPath().isEmpty())
									{
										String strTemp = DistributionBaseMgr.getPreViewUrl(request, courseTaskAnswerBase.getSignImgServerPath()) ;
										if(!strTemp.isEmpty()){//判断文件是否存在
											oRow.setValue("SignImg",strTemp);	
										}
									}
									
									if(process==100) {
										studetnTaskState=1;
										
										  if(courseTaskBase.getType().equals("examinationtask") ) {
												JSONObject ret =((CourseExaminationAnswer)courseTaskAnswerBase).getScore();
											    
												
											  if(ret != null) {
												  oRow.setValue("score", ret.getString("score"));
											  }else
											  {
												  oRow.setValue("score", "--");
											  }
										  }
										  else if( 
												  courseTaskBase.getType().equals("execisetask")) {
											  
											  JSONObject ret =((CourseExaminationAnswer)courseTaskAnswerBase).getExercisScore() ;
											    
												
											  if(ret != null) {
												  oRow.setValue("score", ret.getString("score"));
											  }else
											  {
												  oRow.setValue("score", "--");
											  }
											  
											  
												 
										  }
										  
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.offlinetask.toString()   ))
										  {
											  CourseOfflineAnswer courseOfflineAnswer = (CourseOfflineAnswer)courseTaskAnswerBase;
											  oRow.setValue("score", courseOfflineAnswer.getOfflineScore());
											  
										  }
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.virtualtask.toString()   ))
										  {
											  CourseVirtualAnswer courseOfflineAnswer = (CourseVirtualAnswer)courseTaskAnswerBase;
											  oRow.setValue("score", courseOfflineAnswer.getCurrentScore());
											  
										  }
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.simtraintask.toString()   ))
										  {
											  CourseSimTrainAnswer courseOfflineAnswer = (CourseSimTrainAnswer)courseTaskAnswerBase;
											  oRow.setValue("score", courseOfflineAnswer.getCurrentScore());
											  
										  }
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.wordtask.toString()   )||
												  courseTaskBase.getType().equals(CourseTaskType_enum.videotask.toString()   )
												  )
										  {
											  
											  Double score = courseTaskBase.getMemberTaskScore(cMmAnswer);
											  if(score != null)
											  {
											  oRow.setValue("score", score);
											  }
											  else
											  {
												  oRow.setValue("score", "--");
											  }
											  
										  }else if(courseTaskBase.getType().equals(CourseTaskType_enum.otstraintask.toString())||
												  courseTaskBase.getType().equals(CourseTaskType_enum.otsexam.toString())) {
											  
											  oRow.setValue("score", ((CourseOTSTrainAnswer)courseTaskAnswerBase).getCurrentScore());
											  
										  }
										  
										  else
										  {
											  oRow.setValue("score", "--");
										  }
									}else {
										studetnTaskState=-1;
									}
									continue;
								}
							}
						}
						oRow.setValue("state", studetnTaskState);
						oRow.setValue("process", process);
						
						oTable.addRow(oRow);
						
					} 
				}
			
		}else {
			List<Employee> employeeList = course.getEmployeeMemberList(dao,true);
			
			
			String filterName= request.getParameter("_name");
			String filterCode= request.getParameter("_code");
			List<String> filterCodeList = StringUtils.isNotBlank(filterCode) ? Arrays.asList(filterCode.split(",")): new ArrayList<String>();
			
			List<Employee> tempList =employeeList.stream().filter(q->( (StringUtils.isBlank(filterName)  || q.getName().contains(filterName)) &&
					(StringUtils.isBlank(filterCode)  || filterCodeList.contains(q.getCode()) || (StringUtils.isNotBlank(q.getClerkcode()) && filterCodeList.contains(q.getClerkcode())) ))).collect(Collectors.toList());
			
			employeeList= tempList;
			
			//List<CourseMember> courseMembers=course.getCourseMemberList();
			
			//List<CourseMember> courseMembersEmployee=courseMembers.stream().filter(q->q.getEmployee()!=null).collect(Collectors.toList());
			
			memberCount=employeeList.size();
			for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<employeeList.size() ;i++) {  

			   Employee courseMember= employeeList.get(i);
				
				List<CourseMemberAnswer> courseMemberAnswerLists=null;
				//if(courseMember.getEmployee()!=null) 
				{
					//if(!courseMember.getEmployee().getnState().equals(EmployeeState.WORK)){//过滤离职状态的人员
						//memberCount--;
					//	continue;
					
					
					DataRow oRow = oTable.newRow();
					int process=0;
					oRow.setValue("id", courseMember.getId());
					oRow.setValue("name", courseMember.getName());
					oRow.setValue("code", courseMember.getCode());
					oRow.setValue("clerkcode", courseMember.getClerkcode());
					
					courseMemberAnswerLists=course.getCourseMemberAnswerList().stream().filter(
							c->c.getEmployee().getId().equals(courseMember.getId())).collect(Collectors.toList());
					studetnTaskState=-1;
					for (CourseMemberAnswer cMmAnswer : courseMemberAnswerLists) {
						Set<CourseTaskAnswerBase> courseTaskAnswerBases=cMmAnswer.getCourseTaskAnswerBaseList();

						for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
							
							if(courseTaskAnswerBase.getCourseTask().equals(courseTaskBase)) {
								oRow.setValue("studytime", courseTaskAnswerBase.getUseTime());
								
								if(courseTaskAnswerBase.getSignImgServerPath() != null && !courseTaskAnswerBase.getSignImgServerPath().isEmpty())
								{
									String strTemp = DistributionBaseMgr.getPreViewUrl(request, courseTaskAnswerBase.getSignImgServerPath()) ;
									if(!strTemp.isEmpty()){//判断文件是否存在
										oRow.setValue("SignImg",strTemp);	
									}
								}
								
								process=courseTaskAnswerBase.getProcess();
								if(process==100) {
									studetnTaskState=1;
									
									 if(courseTaskBase.getType().equals("examinationtask") ) {
											JSONObject ret =((CourseExaminationAnswer)courseTaskAnswerBase).getScore();
										    
											
										  if(ret != null) {
											  oRow.setValue("score", ret.getString("score"));
										  }else
										  {
											  oRow.setValue("score", "--");
										  }
									  }
									  else if( 
											  courseTaskBase.getType().equals("execisetask")) {
										  
										  JSONObject ret =((CourseExaminationAnswer)courseTaskAnswerBase).getExercisScore() ;
										    
											
										  if(ret != null) {
											  oRow.setValue("score", ret.getString("score"));
										  }else
										  {
											  oRow.setValue("score", "--");
										  }
										  
										  
											 
									  }
									  
									 
								 
									  else if(courseTaskBase.getType().equals(CourseTaskType_enum.offlinetask.toString()   ))
									  {
										  CourseOfflineAnswer courseOfflineAnswer = (CourseOfflineAnswer)courseTaskAnswerBase;
										  oRow.setValue("score", courseOfflineAnswer.getOfflineScore());
										  
									  }
									  else if(courseTaskBase.getType().equals(CourseTaskType_enum.virtualtask.toString()   ))
									  {
										  CourseVirtualAnswer courseOfflineAnswer = (CourseVirtualAnswer)courseTaskAnswerBase;
										  oRow.setValue("score", courseOfflineAnswer.getCurrentScore());
										  
									  }
									  else if(courseTaskBase.getType().equals(CourseTaskType_enum.simtraintask.toString()   ))
									  {
										  CourseSimTrainAnswer courseOfflineAnswer = (CourseSimTrainAnswer)courseTaskAnswerBase;
										  oRow.setValue("score", courseOfflineAnswer.getCurrentScore());
										  
									  }
									  else
									  {
										  Double score = courseTaskBase.getMemberTaskScore(cMmAnswer);
											 if(score != null)
											 {
												 oRow.setValue("score", score);
											 }   
									    	
									  }
								}else {
									studetnTaskState=-1;
								}
								continue;
							}
						}
					}
					oRow.setValue("state", studetnTaskState);
					oRow.setValue("process", process);
					oTable.addRow(oRow);
					
				}
				
			}
			
		}

		//返回员工人数，构造前端列格的参数
		return TableHelper.createJsonFromTable(request, oTable, memberCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querytaskQuestionAnswers(HttpServletRequest request) {
		String id=request.getParameter("id");
		CourseTaskQuestion courseTaskQuestion=baseDaoNoGenerics.findById(id, CourseTaskQuestion.class);	
		JSONObject temp = new JSONObject();
		if(courseTaskQuestion != null){
			courseTaskQuestion.getJsonData(temp);
			//获取分页信息
			String page=request.getParameter("page");
			String rows=request.getParameter("rows");	
			int nStartIndex=0;//需要分页的页面的开始索引
			int nRowsCount=0;//需要分页的页面的每页数目
			if( page != null && rows != null){
				nStartIndex = ((Integer.parseInt(page) - 1)* Integer.parseInt(rows));
				nRowsCount = Integer.parseInt(rows);
				JSONArray ary = new JSONArray();
				JSONArray aryTemp=new JSONArray();
				ary=(JSONArray) temp.get("answers");
				if(ary != null){
					for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
							&& i < ary.size(); ++i) {
						aryTemp.add(ary.get(i));
					}
					temp.put("answers", aryTemp);
					temp.put("total", Math.ceil(ary.size() * 1.0 / nRowsCount));
				}
				
			}	
		}
		return temp;
		
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deletetaskQuestionAnswer(HttpServletRequest request) {
		String answerId=request.getParameter("answerId");		
		CourseTaskQuestionAnswer answer=baseDaoNoGenerics.findById( answerId,CourseTaskQuestionAnswer.class);			
		if(answer == null){
			return OperResult.CreateResult(OperResult.Failed);
		}
		answer.getCourseTaskQuestion().getCourseTaskQuestionAnswer().remove(answer);
		baseDaoNoGenerics.delete(answer);		
	 
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCourseQuestion(HttpServletRequest request) {	

		//点击每一项后面的删除按钮进行删除
		String id=request.getParameter("id");
		if(id != null &&  !id.toString().trim().isEmpty()){		
			CourseTaskQuestion question = courseTaskQuestionDao.findById( request.getParameter("id"));
			question.getCourse().getCourseTaskQuestionList().remove(question);
			question.getCourseTaskBase().getCourseTaskQuestionList().remove(question);
			courseTaskQuestionDao.delete(id);

		}else{
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
			if(ids != null){
				for (int i = 0; i < ids.size(); ++i) {					
					CourseTaskQuestion question = courseTaskQuestionDao.findById(ids.get(i).toString());
					question.getCourse().getCourseTaskQuestionList().remove(question);
					question.getCourseTaskBase().getCourseTaskQuestionList().remove(question);
					courseTaskQuestionDao.delete(ids.get(i).toString());
				}
			}	
		}		

		return OperResult.CreateResult(OperResult.Success);
	}
	/**获取文档类型历史列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTask_Vession(HttpServletRequest request) {	
		
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=request.getParameter("id");
		
		CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(id);

		List<CourseTaskBase> courseTaskSource=courseTaskBase.getCourseTaskBases();
		
		String name=request.getParameter("name");
		
		List<CourseTaskBase> courseTaskBasesSourse =courseTaskSource.stream().collect(Collectors.toList());
		
		courseTaskBasesSourse.add(courseTaskBase);
		
		List<CourseTaskBase> courseTaskBases = courseTaskBasesSourse.stream().filter(q->((name == null ||  name.isEmpty() ) || q.getTitle().contains(name))      ).collect(Collectors.toList());
		
		
		String sortType=request.getParameter("sord") != null ? request.getParameter("sord") : "desc" ;
		String sordName=request.getParameter("sidx") !=null ? request.getParameter("sidx") : "createtime";
		//排序
		Comparator<CourseTaskBase> qComparator=null;
		
		if(sordName.equals("createtime"))
		{
			Function<CourseTaskBase, Timestamp> titleFunction=CourseTaskBase::getCreateTime;
			qComparator=Comparator.comparing(titleFunction);
		}
	 
 		if(sortType.equals("desc")) {
			
			qComparator=qComparator.reversed();//降序
		}
		if(qComparator!=null) {
			courseTaskBases.sort(qComparator);
		}
		
		for (int i =nStartIndex; i < nStartIndex + nRowsCount && i < courseTaskBases.size(); i++) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskBase c_child=courseTaskBases.get(i);
			
			oRow.setValue("id", c_child.getId());
			
			oRow.setValue("name", c_child.getTitle());
			
			try {
				oRow.setValue("createtime",c_child.getCreateTime()!=null?   CommonHelper.formatTimestampToDate(c_child.getCreateTime(), "yyyy-MM-dd HH:mm:ss") :null);
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			oRow.setValue("creator", c_child.getCreator()!=null?c_child.getCreator().getName():null);
			
			oRow.setValue("vessionNumber", courseTaskBasesSourse.lastIndexOf(courseTaskBases.get(i)));
			
			//返回文件预览地址
			oRow.setValue("previewUrl", courseTaskBase.getFilePath());
			
			oRow.setValue("type", c_child.getType());

			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable,courseTaskBases.size());
	}

	/**下载文件
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> downloadFile(HttpServletRequest request) throws IOException{
		
		String id=request.getParameter("taskId");
		
		ServletContext servletContext = request.getServletContext();
		
		String path="";
		
		String fileName="";
		
		CourseTaskBase courseTaskbase=courseTaskBaseDao.findById(id);
		
 		String markPDFPath="";
	
		if(courseTaskbase.getType().equals("scormtask")) {
			
			//servletContext.getRealPath(((CourseTaskScorm)courseTaskbase).getFilePath());
			this.getDistributionBase().download(((CourseTaskScorm)courseTaskbase).getSourcePath());
			
			path= GlobalInfo.getUploadPath()+((CourseTaskScorm)courseTaskbase).getSourcePath();
			fileName=((CourseTaskScorm)courseTaskbase).getUploadFileName();
			
		}else if(courseTaskbase.getType().equals("videotask")) {

			//path=servletContext.getRealPath(((CourseTaskVideo)courseTaskbase).getFilePath());
			String itemid=request.getParameter("itemid");
			CourseVideoItem item =dao.findById(itemid, CourseVideoItem.class);
			
			this.getDistributionBase().download(item.getUrlServerPath());
			
			
			path=GlobalInfo.getUploadPath()+item.getUrlServerPath();
			fileName=item.getUploadFileName();
			
		}else if(courseTaskbase.getType().equals("wordtask")) {

			
			if(GlobalInfo.getDownLoadWatermark()) {
				CourseTaskWord wordTask=(CourseTaskWord)courseTaskbase;
				String transePath= wordTask.getTransePath();
				if(wordTask.getDocType() ==WordType.pdf ||GlobalInfo.getPublicNet()) {
					transePath= wordTask.getFilePath();
				}
				
				String destPath = transePath + "_Watermark_" + GlobalInfo.getUserInfo() + "_.pdf";
				File destFile = new File(DistributionBaseMgr.download("").getPath(), destPath);
				if (!destFile.exists()) {
					DistributionBaseMgr.addWaterMarkPDFFile(transePath, destPath, this.trainWebServer.getMediator().getUserWaterMarkDesc());
				}
				markPDFPath=destPath;
				path = GlobalInfo.getUploadPath() + destPath;
				fileName=wordTask.getUploadFileName()+"_Watermark_.pdf";
			}else{
				
				//path=servletContext.getRealPath(((CourseTaskWord)courseTaskbase).getFilePath());
				this.getDistributionBase().download(courseTaskbase.getFilePath());
				
				
				path=GlobalInfo.getUploadPath()+courseTaskbase.getFilePath();
				fileName=((CourseTaskWord)courseTaskbase).getUploadFileName();
				
			}
			
		}
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(path);
		//File file=distribute.download(path);
		
		if(!file.exists()) {
			return null;
		}
		
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		//headers.setContentDispositionFormData("attachment",fileName);   
		
		if(fileName != null &&  fileName.lastIndexOf(".") == -1 && path != null  &&  path.lastIndexOf(".") != -1 ) {//文件没有类型名后缀
			
			fileName  +=  path.substring( path.lastIndexOf("."));
		}
		
		
		 headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));

		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers,HttpStatus.CREATED);
		
		// 删除水印文件
		if (GlobalInfo.getDownLoadWatermark()&& StringUtils.isNotBlank(markPDFPath)) {
			try {
				File dFile= new File(DistributionBaseMgr.download("").getPath(),markPDFPath);
				if (dFile.exists()) {
					dFile.delete();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		
		return response;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectWare_OtherCourse(HttpServletRequest request) {
		
		//分页
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=request.getParameter("courseId");
		
		String type=request.getParameter("type");
		
		int count=courseTaskBaseDao.selectCourseTask_fromOtherCourseCount(id,CourseTaskType_enum.valueOf(type));
		
		List<CourseTaskBase> courseTaskBases=courseTaskBaseDao.selectCourseTask_fromOtherCourse(nStartIndex, nRowsCount,id,CourseTaskType_enum.valueOf(type));
		

		for (int i =0; i < courseTaskBases.size(); i++) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskBase c_child=courseTaskBases.get(i);
			
			oRow.setValue("id", c_child.getId());
			
			oRow.setValue("name", c_child.getTitle());
			
			oRow.setValue("from", c_child.getOwner().getName());
			
			oRow.setValue("createTime",c_child.getCreateTime()!=null?new Date(c_child.getCreateTime().getTime()).toString():null);
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable,count);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOfflineTask(HttpServletRequest request) {
		
		String id=request.getParameter("courseId");
		
		String taskId=request.getParameter("taskId");
		
		Course course=courseDao.findById(id);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		CourseTaskOffline courseTaskOffline=new CourseTaskOffline(); 
		
		boolean needConfirm=false;
		if(taskId!=null) {
			
			courseTaskOffline=dao.findById(taskId, CourseTaskOffline.class);
			
			needConfirm=courseTaskOffline.needConfirmCourseScore(course,request,"finishType","startTime","endTime");
			
			boolean isTaskEvavaluteStyleChange = courseTaskOffline.IsTaskEvavaluteStyleChange(course,request);
			
			if(isTaskEvavaluteStyleChange) {
				return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0469"));
			}
			

		}else {
			
			course.getCourseTaskBaseList().add(courseTaskOffline);
			
			courseTaskOffline.setOwner(course);
			
			courseTaskBaseDao.save(courseTaskOffline);
		}
		courseTaskOffline.update(request, dao);
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
		return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}
	/**查询培训任务
	 * @param request
	 * @return
	 */
	public JSONObject queryTrainRecords(HttpServletRequest request) {
		
		int nTotalCount = 0;
		
		int nStartIndex =0;
		
		int nRowsCount = Integer.MAX_VALUE;
		
		nRowsCount = TableHelper.parseRows(request);//需要的数量
		
		nStartIndex = TableHelper.parseStartIndex(request);
		
		DataTable oTable = TableHelper.CreateTable(request);
			String nameFilter=request.getParameter("name");
			String typeFilter=request.getParameter("typeFilter");
		Course course = courseDao.findById(request.getParameter("id"));
		
		//考试类型title可能为空	
		List<CourseTaskBase> courseTaskbases=course.getCourseTaskRecordList(nameFilter, typeFilter);		
		
		nTotalCount = courseTaskbases.size();

		for (int i =nStartIndex; i <courseTaskbases.size()&&i<nStartIndex + nRowsCount; i++) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskBase c_child=courseTaskbases.get(i);
			
			oRow.setValue("id", c_child.getId());
			
			oRow.setValue("name", c_child.getTitle());	
			
			String creator=c_child.getCreator()!=null?c_child.getCreator().getDepartment()!=null?c_child.getCreator().getDepartment().getName():"":"";
			
			oRow.setValue("depart", creator);
			
			oRow.setValue("operation","");
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	/**查询培训记录列表
	 * @param request
	 * @return
	 * @throws IOException 
	 */
	public JSONObject queryTrainRecordsMember(HttpServletRequest request) throws IOException {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		JSONObject data=queryTrainRecordsInner(request,request.getParameter("taskId"));

		JSONArray osArray=data.getJSONArray("trainRecords");
		
		for (int i = 0; i < osArray.size(); i++) {
			
			DataRow oRow = oTable.newRow();
			
			JSONObject aJson=osArray.getJSONObject(i);
			
			oRow.setValue("id",aJson.get("id"));
			
			oRow.setValue("depart",aJson.get("depart"));
			
			oRow.setValue("name",aJson.get("name"));
			
			oRow.setValue("sign",aJson.get("sign"));
			
			oRow.setValue("state",aJson.get("state"));
			
			oRow.setValue("operation","");
			oTable.addRow(oRow);
		}	

		return TableHelper.createJsonFromTable(request, oTable, data.getInteger("total"));
	}
	/**导出培训记录表
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainRecordsForm(HttpServletRequest request) throws Exception{
				
		JSONObject dataMap=trainRecordsDatas(request,request.getParameter("taskId"));
		
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("course_training_records"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 

			String xmlName="course_training_records"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="course_training_records"+CommonHelper.getModuleFileLanguageType(request)+".docx";
			String customName= "course_training_records.doc";
			//response = CommonHelper.exportFileWithAttach(os ,templateFileDes ,xmlName, docxName,customName,false,null, distributionBase,attachMap);  			
			response = CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,false,null, distributionBase,false);  
			
		} catch (IOException e) {
			
		}
		return response;
	}

	public JSONObject trainRecordsDatas(HttpServletRequest request,String taskid) {
	    
	    JSONObject os=queryTrainRecordsInner(request,taskid);
        
        JSONArray osArray=os.getJSONArray("trainRecords");
        //构造map
        Map<String,String> attachMap=new HashMap<String,String>();
        
        List<JSONObject> images = new ArrayList<JSONObject>();
        List<JSONObject> studentTable = new ArrayList<JSONObject>();
        JSONObject map = new JSONObject();  
        int j=1;
        for (int i = 0; i < osArray.size(); i++) {
            
            JSONObject aJson=osArray.getJSONObject(i);
            
            map.put("dep"+j, aJson.get("depart"));
            map.put("name"+j, aJson.get("name"));
            map.put("evaluation"+j, aJson.get("state"));
            if(aJson.get("signTemp")!=null) {
                
                JSONObject json=aJson.getJSONObject("signTemp");
                JSONObject mapSign = new JSONObject();  
                attachMap.put(json.getString("abPath"), json.getString("name"));
                
                mapSign.put("key", "img_"+(i));
                //测试使用
                mapSign.put("val", CommonHelper.getImageBase64Str((json.getString("abPath"))));
                
                images.add(mapSign);
                
                map.put("signimg"+(j),"img_"+(i));
                
                map.put("img"+j, "data:image/jpeg;base64,"+CommonHelper.getImageBase64Str((json.getString("abPath"))));
            }
            
            if(i==osArray.size()-1) {
                
                studentTable.add(map);
            }else {
                if(j==2) {
                    studentTable.add(map);
                    j=1;
                    map = new JSONObject();  
                }else {
                    j++;
                }
            }
        }
        
        JSONObject dataMap = new JSONObject();  

        dataMap.put("year",os.getString("year"));
        dataMap.put("month",os.getString("month"));
        dataMap.put("day",os.getString("day"));
        //培训名称
        dataMap.put("trainName",os.getString("name"));
        //培训内容
        dataMap.put("content",os.getString("content"));
        //培训部门
        dataMap.put("department",os.getString("depart"));
        //培训讲师
        dataMap.put("lecturers",os.get("lecturers"));
        //任务开始时间
        dataMap.put("start",os.get("start"));
        //任务结束时间
        dataMap.put("end",os.get("end"));
        //培训共计
        dataMap.put("lecTime",os.getString("time"));
        //效果评价方式
        dataMap.put("evtype",os.get("evtype"));
        //培训要求效果
        dataMap.put("tvtype",os.get("tvtype"));
        //总结
        dataMap.put("summary",os.get("summary"));
        
        dataMap.put("studentTable",studentTable);
        dataMap.put("allsign",images);
        return dataMap;
	}
	public JSONObject queryTrainRecordsInner(HttpServletRequest request,String taskid){
		
		CourseTaskBase taskbase=dao.findById(taskid, CourseTaskBase.class);
		
		Course course=dao.findById(request.getParameter("id"), Course.class);
		
		List<Employee> employees=course.getEmployeeMemberList(dao,true);
		//名称过滤
		if(request.getParameter("name")!=null&&!request.getParameter("name").isEmpty()) {
		    
			employees=employees.stream().filter(x->x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
		}
		//分页
		int nStartIndex =0;
		
		int nRowsCount = Integer.MAX_VALUE;
		
		nRowsCount = TableHelper.parseRows(request);//需要的数量
		
		nStartIndex = TableHelper.parseStartIndex(request);
		//TODO过滤
		//导出时需要使用，指定图片位置
		JSONObject returnJSON=new JSONObject();
        
        JSONArray returnArray=new JSONArray();
		
		for (int i = 0; i < employees.size(); i++) {
			
			JSONObject rowJson=new JSONObject();
			
			Employee emp=employees.get(i);
			
			rowJson.put("id",emp.getId());
			
			rowJson.put("name",emp.getName());
			
			rowJson.put("depart",emp.getDepartment().getName());
			//签名-图片
			rowJson.put("sign","");
			//考核分数
			rowJson.put("state","");
			
			CourseMemberAnswer answer=course.getAnswer(emp);
			if(answer!=null) {
				CourseTaskAnswerBase canswer=answer.getAnswerBase(taskid);
				if(canswer!=null) {
					if (canswer.getSignImgServerPath() != null)  {				
						String signPath = DistributionBaseMgr.getPreViewUrl(request, canswer.getSignImgServerPath()) ;
						String abPath="";
                        try {
                            abPath = DistributionBaseMgr.getAbsolutePath(canswer.getSignImgServerPath());
                        } catch (IOException e) {
                            logger.error("queryTrainRecordsInner abpath error");
                        }
						if(!signPath.isEmpty()){//判断文件是否存在
							
							rowJson.put("sign",signPath);	
							//创建临时文件
							JSONObject sign=new JSONObject();
							sign.put("id", i+2);
							sign.put("name", "image"+(i+2));
							sign.put("des", "des"+i+2);
							sign.put("abPath", abPath);
							rowJson.put("signTemp",sign);
						}
					}
					rowJson.put("assess",canswer.getCourseTask().getWeight());
					//除了课程考核其他都按原始成绩显示
					rowJson.put("state",canswer.getAssessScoreToString());
				}		
			}
			
			
			returnArray.add(rowJson);
		}
		//Todo排序
		//排序 默认根据时间排序
		JSONArray rePageArray=new JSONArray();
		
		for (int j = nStartIndex; j < returnArray.size()&&j<nStartIndex+nRowsCount; j++) {
			
			rePageArray.add(returnArray.get(j));
		}
		//用户成绩详情
		returnJSON.put("trainRecords", rePageArray);
		returnJSON.put("total",employees.size());
		//添加一般参数
		returnJSON.put("name",course.getName());//培训名称
		returnJSON.put("content",taskbase.getTitle());//培训内容
		returnJSON.put("depart",course.getEmployee().getDepartment()!=null?course.getEmployee().getDepartment().getName():"");//培训部门
		returnJSON.put("time",String.format("%.1f",taskbase.getClassHour()/course.getCoursePerHour()));//培训用时
		String startTime="";
		String endTime="";
		try {
			if(taskbase.getEndTime()!=null) {
				startTime=CommonHelper.formatTimestampToDate(taskbase.getStartTime(), "yyyy-MM-dd HH:mm");
				Calendar cale = Calendar.getInstance();
				cale.setTimeInMillis(taskbase.getStartTime().getTime());
				returnJSON.put("year",cale.get(Calendar.YEAR));//任务开始时间
				returnJSON.put("month",cale.get(Calendar.MONTH) + 1);//任务开始时间
				returnJSON.put("day",cale.get(Calendar.DATE));//任务开始时间
			}
			if(taskbase.getStartTime()!=null) {
				endTime=CommonHelper.formatTimestampToDate(taskbase.getEndTime(), "yyyy-MM-dd HH:mm");
			}
		} catch (ParseException e) {
			
			e.printStackTrace();
		}
		
		returnJSON.put("start",startTime);//任务开始时间
		returnJSON.put("end",endTime);//任务结束时间
		returnJSON.put("evtype",taskbase.getMarkMode());//效果评价方式
		returnJSON.put("tvtype",taskbase.getTrainReuirements());//培训要求效果
		returnJSON.put("lecturers",course.getLectureString());//讲师
		returnJSON.put("summary","");//总结
		List<CourseLectureComment> commentList=taskbase.getCourseLectureCommentList();
		
		JSONArray commentArray=new JSONArray();
		
		if(commentList!=null&&commentList.size()>0) {
			
			for (CourseLectureComment cc : commentList) {
				
				commentArray.add(cc.getEmployee().getName()+":"+cc.getContent());
				
			}
			returnJSON.put("summary",commentArray);//总结
		}
		
		return returnJSON;
	}
	
	
	
	public JSONObject queryOffline(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String name=request.getParameter("name");
		Course course = courseDao.findById(request.getParameter("id"));

		List<CourseTaskBase> courseTaskOfflines=course.getCourseTaskBaseList().stream().filter(e->e.getType().equals("offlinetask")&&(name==null||e.getTitle().contains(name))).collect(Collectors.toList());
		
		nTotalCount = courseTaskOfflines.size();

		for (int i =nStartIndex; i <courseTaskOfflines.size()&&i<nStartIndex + nRowsCount; i++) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskOffline c_child=(CourseTaskOffline)courseTaskOfflines.get(i);
			
			oRow.setValue("id", c_child.getId());
			
			oRow.setValue("title", c_child.getTitle());
			
			oRow.setValue("name", c_child.getTitle());	
			
			oRow.setValue("profile", c_child.getProfile());
			
			Integer iRateType=c_child.getRateMethodType();
			iRateType=iRateType != null ? iRateType:0;
			
			if(iRateType == 0){
				oRow.setValue("allScore", c_child.getTotalScore());
				oRow.setValue("passRate", c_child.getPassRate());
			}else{
				oRow.setValue("allScore", "---");
				oRow.setValue("passRate", "---");
			}
			
			oRow.setValue("rateType", iRateType);
			
			oRow.setValue("rateTypeText", c_child.getRateMethodTypeText());
			
			oRow.setValue("studyTime", c_child.getClassHour());
			
			oRow.setValue("operation","");
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	public JSONObject queryOfflineMember(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		List<Employee> courseMembers=new ArrayList<Employee>();
		int nTotalCount=queryOfflineMemberInner(request,courseMembers);

		String taskId=request.getParameter("taskId");
		Course course = courseDao.findById(request.getParameter("id"));
		
		CourseTaskOffline courseTaskOffline=dao.findById(taskId, CourseTaskOffline.class);		
		
		for (Employee courseMember : courseMembers) {
					
			int state=0;
			{
				DataRow oRow = oTable.newRow();
				oRow.setValue("id", courseMember.getId());
				oRow.setValue("name", courseMember.getName());

				CourseMemberAnswer courseAnswer=course.getAnswer(courseMember);

				CourseOfflineAnswer courseOfflineAnswer=null;
				if(courseAnswer!=null) {
					courseOfflineAnswer=(CourseOfflineAnswer)courseAnswer.getAnswerBase(taskId);
				}
				String score="";
				JSONArray urlArr=new JSONArray();//文件预览路径
				JSONArray sourceUrlArr=new JSONArray();//文件相对路径
				Double learningTime = null;
				if(courseOfflineAnswer!=null) {
					score=courseOfflineAnswer.getOfflineScore();
					learningTime=courseOfflineAnswer.getLearningTime();
					//sourceUrl=courseOfflineAnswer.getAttachmentPath()!=null?distribute.fileUrl(courseOfflineAnswer.getAttachmentPath()):"";
					//String strPath=courseOfflineAnswer.getAttachmentPath();
 					if(courseOfflineAnswer.getAttachmentPathSet()!=null && courseOfflineAnswer.getAttachmentPathSet().size() >0) {
						for(CourseOfflineAnswerAttach attach:courseOfflineAnswer.getAttachmentPathSet()) {
							
							String attachName=attach.getAttachmentName();
							String	sourceUrl=attach.getAttachmentPath()!=null?distribute.fileUrl(attach.getAttachmentPath()):"";
							if(!sourceUrl.isEmpty()) {
								JSONObject sourceObj=new JSONObject();
								sourceObj.put("name", attachName);
								sourceObj.put("sourceUrl", sourceUrl);
								sourceUrlArr.add(sourceObj);
							}
							
							String tempStrPath=attach.getAttachmentPath();
							if(tempStrPath != null && !tempStrPath.isEmpty()){
								String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
										+"://" + request.getServerName()//服务器地址 
										+ ":" + CommonHelper.getServerPort(request) //端口号 
										+ request.getContextPath() //应用名称，如果应用名称为
										; //请求参数	        														
								String  str1=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), tempStrPath.replace("\\", "/"));
								
								JSONObject urlObj=new JSONObject();
								urlObj.put("name", attachName);
								urlObj.put("url", str1);
								urlArr.add(urlObj);
							}
						}							
					}else {//兼容就数据
						 
						String sourceUrl=courseOfflineAnswer.getAttachmentPath()!=null?distribute.fileUrl(courseOfflineAnswer.getAttachmentPath()):"";
						 String strPath=courseOfflineAnswer.getAttachmentPath();

						 if(!sourceUrl.isEmpty()) {
							 JSONObject sourceObj=new JSONObject();
							 sourceObj.put("name", "attach");
							 sourceObj.put("sourceUrl", sourceUrl);
							 sourceUrlArr.add(sourceObj);
						 }
						 
						
							
						if(strPath != null && !strPath.isEmpty()){
							String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
									+"://" + request.getServerName()//服务器地址 
									+ ":" + CommonHelper.getServerPort(request) //端口号 
									+ request.getContextPath() //应用名称，如果应用名称为
									; //请求参数	        						
							//String  str1=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+strPath.replace("\\", "/");

							String  str1=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), strPath.replace("\\", "/"));

							JSONObject urlObj=new JSONObject();
							urlObj.put("name", "attach");
							urlObj.put("url", str1);
							urlArr.add(urlObj);

						}
						
						
					}
					state=1;
				}else {
					state=-1;
				}
				
				oRow.setValue("allScore",courseTaskOffline.getTotalScore());
				oRow.setValue("score",score);
				oRow.setValue("learningTime",learningTime);
				oRow.setValue("attach",urlArr.toJSONString());
				oRow.setValue("state",state);
				oRow.setValue("url",sourceUrlArr.toJSONString());
				oRow.setValue("empType",courseMember.getClass().getSimpleName().contains("Employee") ? LangHelper.getMessage("2001_11"):LangHelper.getMessage("auto_1695"));//存在懒加载用equals判断不正确
								
				oTable.addRow(oRow);

			} 

		}
		//nTotalCount=course.getEmpCount();
		//oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	public Integer queryOfflineMemberInner(HttpServletRequest request,List<Employee> oCourseMembers) {

		int nTotalCount = 0;

		int nRowsCount = TableHelper.parseRows(request); 
		int nStartIndex =TableHelper.parseStartIndex(request);

		String taskId=request.getParameter("taskId");
		String name=request.getParameter("name");
		Course course = courseDao.findById(request.getParameter("id"));
		List<Employee> courseMembers=null;
		courseMembers=course.getEmployeeMemberList(dao,true);
		if(name!=null&&!name.isEmpty()) {

			courseMembers=courseMembers.stream().filter(q->( q.getName().contains(name)) ).collect(Collectors.toList());
		}
		//List<CourseMember> courseMembersEmployee=courseMembers.stream().filter(q->q.getEmployee()!=null).collect(Collectors.toList());

		for (Employee courseMember : courseMembers) {

			if(nTotalCount >= nStartIndex && nTotalCount <nStartIndex+nRowsCount){
				oCourseMembers.add(courseMember);
			}

			nTotalCount++;

		}
		return nTotalCount;
	}


	/**导入线下任务模板，批量为学员赋值以及上传线下任务附件
	 * @param request
	 * @param fromFile
	 * @param picFileList 
	 * @return
	 */
	public JSONObject uploadOfflineModel(HttpServletRequest request, MultipartFile fromFile, MultipartFile[] picFileList) {
		
	
		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();
			
			Map<String,MultipartFile>picFileMap=new HashMap<String,MultipartFile>();
			if(picFileList !=null) {
				for(MultipartFile file : picFileList) {
					picFileMap.put( file.getOriginalFilename(),file);
				}
			}
			
			
			
			
			String taskId=request.getParameter("taskId");
			
			Course course=dao.findById(session,request.getParameter("courseId"), Course.class);

			CourseTaskOffline courseTaskOffline=dao.findById(session,taskId, CourseTaskOffline.class);
			Integer rateType=courseTaskOffline.getRateMethodType();//评分类型
			boolean isHistoryData=false;//判断是否是历史数据
			if(rateType == null){//类型为空的历史数据，赋值为0类型
				isHistoryData=true;
				rateType=0;
			}		
			
			double totalScore =courseTaskOffline.getAllScore();//总分
			
			Set<Employee> updateEmps=new HashSet<Employee>();
			try {
				if(!(courseTaskOffline.isWithinTimeFrame() && course.isWithinTimeFrame()))
				{
					return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1740")+"");
					 
				}
			} catch (ParseException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			//开启一个session和事务，手动提交，解析错误回滚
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
			
			int columDatasNum=6;//一共6列数据
			
			try {
				// 写入文件
				fromFile.transferTo(file);

				//读取Excel文件
				FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
				List<List<Object>> list;
				
				list = ImportExcelUtil.getBankListByExcel_Attachment(inputStream,fileName,columDatasNum-1,columDatasNum-1);//目前有五列数据，一列图片
				
				if(list.size() == 0){
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1449")+"");
				}	
				
				
				

				//读取完后删除文件
				try{
					File destFile =new File(filePath, fileName);
					destFile.delete();
				}catch(Exception e){
					transaction.rollback();
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1450")+"");
				}	
				
				Map<String,Employee> employeeMap=new HashMap<String,Employee>();
				List<Employee> oEmployeetList =dao.findByHQL(session,"from Employee as E where E.class= Employee ",Employee.class);//基础人员
				for(Employee emp : oEmployeetList){
					employeeMap.put(emp.getCode(), emp);
				}
				Map<String,Employee> visitorMap=new HashMap<String,Employee>();
				List<Employee> oVisitorList =dao.findByHQL(session,"from Employee as E where E.class= Visitor ",Employee.class);//访客
				for(Employee emp : oVisitorList){
					visitorMap.put(emp.getCode(), emp);
				}
				String errorMsg="";
				String A2HStr="ABCDEFGH";
				//用获取的list开始赋值
				for (int index=0;index< list.size();index++) {//0:人员编号，1:类型，2:人员名称，3：分数/等级，4：时长，5：图片附件

					List<Object> cellValues = list.get(index);

					String rowErrorMsg="";
					/*if(cellValues.size() > columDatasNum)
					{
						return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1741")+"");
					}*/
					String empCode=cellValues.size() >0 ? cellValues.get(0).toString() : "";//判断人员编号
					String empStyle=cellValues.size() >1 ? cellValues.get(1).toString() :"";//判断人员类型
					String empScore=cellValues.size() >3 ? cellValues.get(3).toString() :"";//分数
					String empLearningTime=cellValues.size() >4 ? cellValues.get(4).toString() :"";//时长
									
					if(empCode.isEmpty()){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_43")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}
					
					boolean isEmployee=true;
					if(empStyle.equals(""+LangHelper.getMessage("2001_11")+"")){
						isEmployee=true;
					}else if(empStyle.equals(""+LangHelper.getMessage("auto_1695")+"")){
						isEmployee=false;
					}else{
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("0000_root")+":</span>"+empStyle+""+LangHelper.getMessage("auto_1742")+";&nbsp;&nbsp;";
					}
					if(rowErrorMsg.isEmpty()){//编号和类型必填项填写无误，判断编号的有效性
						if(isEmployee){
							if(!employeeMap.containsKey(empCode)){
								rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+":</span>"+empCode+""+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
							}
						}else{
							if(!visitorMap.containsKey(empCode)){
								rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1507")+":</span>"+empCode+""+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
							}
						}
					}
					
					if(empScore.isEmpty()){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0058")+"/"+LangHelper.getMessage("auto_1743")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}else{
						switch (rateType) {
						case 0://计分类型判断是否输入的为数字
							if(!empScore.matches("^\\+?\\d+(\\.\\d+)?$")){
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0058")+"/"+LangHelper.getMessage("auto_1743")+":</span>"+empScore+""+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
							}else if(Double.parseDouble(empScore)>totalScore || Double.parseDouble(empScore) < 0 ){//不在[0,总分]范围内
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0058")+"/"+LangHelper.getMessage("auto_1743")+":</span>"+empScore+""+LangHelper.getMessage("z_0070")+""+totalScore+";&nbsp;&nbsp;";
							}
							break;
						case 1://等级类型判断是否输入的为字母
							if(!(A2HStr.contains(empScore))){
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0058")+"/"+LangHelper.getMessage("auto_1743")+":</span>"+empScore+""+LangHelper.getMessage("z_0068")+";&nbsp;&nbsp;";
							}
							break;
						case 2://合格类型判断是否输入的合格、不合格auto_1773、auto_1773
							if(!empScore.equals(LangHelper.getMessage("auto_1773")) && !empScore.equals(LangHelper.getMessage("auto_1774")) ){
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0058")+"/"+LangHelper.getMessage("auto_1743")+":</span>"+empScore+""+LangHelper.getMessage("z_0068")+" "+LangHelper.getMessage("z_0069")+";&nbsp;&nbsp;";
							}
							break;
						
						}	 
						
					}
					
					if(!empLearningTime.isEmpty() && !empLearningTime.matches("^\\+?\\d+(\\.\\d+)?$")){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(index+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0067")+":</span>"+empLearningTime+" "+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
					}
						
					
					if(!rowErrorMsg.isEmpty()){
						errorMsg+="<p>"+rowErrorMsg+"</p>";
					}
				}
				if(!errorMsg.isEmpty()){
					return OperResult.onlyCreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
				}
			
				
				for (List<Object> cellValues :list) {//0:人员编号，1:类型，2:人员名称，3：分数，4:时长 ,5：图片附件
										
					if(cellValues.size() <columDatasNum){//可能获取的值不满足6列，需要填充数据
						for(int j=cellValues.size();j<columDatasNum;j++){
							  cellValues.add("");
						}
					}
					
					
					String empCode=cellValues.get(0).toString();//人员编号

					String empStyle=cellValues.get(1).toString();//判断人员类型
									
					boolean isEmployee=true;
					if(empStyle.equals(""+LangHelper.getMessage("2001_11")+"")){
						isEmployee=true;
					}else if(empStyle.equals(""+LangHelper.getMessage("auto_1695")+"")){
						isEmployee=false;
					}
											
						Employee employee=isEmployee ? employeeMap.get(empCode): visitorMap.get(empCode);
						
						if(employee!=null) {
							
							updateEmps.add(employee);
							//新建或者更新人员回答
							CourseMemberAnswer courseMemberAnswer=course.getAnswer(employee);
							
							if(courseMemberAnswer==null) {
								
								courseMemberAnswer = new CourseMemberAnswer();
								
								courseMemberAnswer.setEmployee(employee);
								
								course.getCourseMemberAnswerList().add(courseMemberAnswer);
								
								courseMemberAnswer.setCourse(course); 
								
								dao.save(session,courseMemberAnswer);
							}
							CourseOfflineAnswer courseTaskAnswer = (CourseOfflineAnswer)courseMemberAnswer.getAnswerBase(taskId);
							//更新与保存
							String scoreGet=cellValues.get(3).toString();
							if(courseTaskAnswer!=null) {
								
								dao.update(session,courseTaskAnswer);
							}else {
								try {
									courseTaskAnswer=new CourseOfflineAnswer();
									
									courseTaskAnswer.setId(UUID.randomUUID().toString());
									//线下任务评分即等于提交，完成进度为100
									courseTaskAnswer.setCourseTask(courseTaskOffline);
									
									courseMemberAnswer.getCourseTaskAnswerBaseList().add(courseTaskAnswer);
									
									courseTaskAnswer.setCourseMemberAnswer(courseMemberAnswer);
									
									courseMemberAnswer.updateLastUpdateTime();
									
									dao.save(session,courseTaskAnswer);
								} catch (Exception e) {
									
									return OperResult.CreateResult(OperResult.Failed, e.getMessage());
								}

							}
							//###### 线下任务答案赋值
							courseTaskAnswer.setProcess(100);
							if(rateType == 2){
								courseTaskAnswer.setOfflineScore(scoreGet.equals(LangHelper.getMessage("auto_1773")) ? "0" : "1");
							}else if(isHistoryData){//历史数据需要添加到原来的变量中进行管理
								courseTaskAnswer.setCurrentScore(Double.parseDouble(scoreGet));
							}else{
								courseTaskAnswer.setOfflineScore(scoreGet);
							}
							
							if(cellValues.get(4) !=null && !cellValues.get(4).toString().isEmpty()) {
								courseTaskAnswer.setLearningTime(Double.parseDouble(cellValues.get(4).toString()));
							}
							
							
//							if(cellValues.get(5)!=null&&!cellValues.get(5).toString().isEmpty()) {
//								
//								byte[] bytes=(byte[])cellValues.get(5);
//								String path= File.separator+"resource" + File.separator+"offlineIMG"+File.separator+UUID.randomUUID().toString();
//								String relativePath=distribute.upload(bytes,path);
//								courseTaskAnswer.setAttachmentPath(relativePath);
//							}else {
//								courseTaskAnswer.setAttachmentPath(null);
//							}
							//多图片的上传
							 if(courseTaskAnswer.getAttachmentPathSet() != null && courseTaskAnswer.getAttachmentPathSet().size() >0){
									Iterator<CourseOfflineAnswerAttach> itemTaskContentCommentIter=courseTaskAnswer.getAttachmentPathSet().iterator();
									while(itemTaskContentCommentIter.hasNext()){
										CourseOfflineAnswerAttach item = itemTaskContentCommentIter.next();
										itemTaskContentCommentIter.remove();
										dao.delete(session,item);
									}
									
							}
							 courseTaskAnswer.setAttachmentPath(null); 
							
							if(cellValues.size() > 5) {
								
								for(int n=5;n<cellValues.size();n++) {
									if(cellValues.get(n) != null) {
										
										if(cellValues.get(n) instanceof byte[]) {//是否为字节数组
											byte[] bytes=(byte[])cellValues.get(n);
											String path= File.separator+"resource" + File.separator+"offlineIMG"+File.separator+UUID.randomUUID().toString();
											String relativePath=distribute.upload(bytes,path);
											courseTaskAnswer.setAttachmentPath(relativePath);
											
											CourseOfflineAnswerAttach item = new CourseOfflineAnswerAttach();
											item.setAttachmentPath(relativePath);
											item.setAttachmentName(relativePath.substring(relativePath.lastIndexOf(File.separator)+1));
											dao.save(session,item);
											courseTaskAnswer.getAttachmentPathSet().add(item);
										}else	if(cellValues.get(n) instanceof String) {//是否为String
											String value=cellValues.get(n).toString();
											if(!value.isEmpty()) {
												if(picFileMap.containsKey(value)) {//包含文件名称
													//保存文件
													MultipartFile mfile=picFileMap.get(value);
													String relativePath= File.separator+"resource" + File.separator+"offlineIMG"+File.separator+UUID.randomUUID().toString()+mfile.getOriginalFilename().replaceAll(" ", "");//replaceAll删除文件名中可能的空格
													String path=distribute.upload(mfile,relativePath);
													String fname=mfile.getOriginalFilename().replaceAll(" ", "");

													CourseOfflineAnswerAttach attach=new  CourseOfflineAnswerAttach();
													attach.setAttachmentName(fname);
													attach.setAttachmentPath(path);
													dao.save(session,attach);
													courseTaskAnswer.getAttachmentPathSet().add(attach);
													
												}
											}
											
											
										}
										
									
									}
								}
								
							} 
							
							
							
							this.updateCompleteCredit(dao.getSession(),courseMemberAnswer);
							this.updateCourseReport(session, course.getId(),employee.getId(),courseMemberAnswer.getId());
						}
						
					}
			
			} catch (Exception e) {
				
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1745")+""+e.getMessage());
			}
			try
			{
				transaction.commit();		
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return OperResult.onlyCreateResult(OperResult.Failed,ep.getMessage());
			}
		}			
		
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}
	/**导出线下任务模板
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportOfflineModel(HttpServletRequest request)throws IOException{
		
		String taskId=request.getParameter("taskId");
		String courseId=request.getParameter("courseId");
		CourseTaskOffline courseTaskOffline=dao.findById(taskId, CourseTaskOffline.class);
		Course course=courseDao.findById(courseId);

		List<Employee> courseMembers=new ArrayList<Employee>();
        queryOfflineMemberInner(request, courseMembers);

		
	 	List<List<Object>> list = new ArrayList<List<Object>>();
		
	 	Integer rateType=courseTaskOffline.getRateMethodType();
	 	rateType=rateType != null ? rateType : 0;

		
		//1.读取线下任务人员信息，并填入列表
		for (Employee courseMember : courseMembers) {

			String score="";
			Double learnTime=null;
			boolean state=false;
			Set<InputStream> inStreamSet=new HashSet<InputStream>();
			//InputStream inStream=null;
			BufferedImage bimage=null;
			  {
				
				List<Object> li = new ArrayList<Object>();
				
				CourseMemberAnswer courseAnswer=course.getAnswer(courseMember);
				if(courseAnswer!=null) {
					for (CourseTaskAnswerBase answerBase : courseAnswer.getCourseTaskAnswerBaseList()) {
						
						if(!answerBase.getCourseTask().equals(courseTaskOffline)) {
							
							continue;
						}
						state=true;
						CourseOfflineAnswer courseOfflineAnswer=(CourseOfflineAnswer)answerBase;
						
						score=courseOfflineAnswer.getOfflineScore();
												
						
						learnTime=courseOfflineAnswer.getLearningTime();
						//读取文件转化为数组
						/*String attchPath=distribute.getAbsolutePath(courseOfflineAnswer.getAttachmentPath());
						if(courseOfflineAnswer.getAttachmentPath()!=null) {
							InputStream stream=distribute.getFileInputStream(courseOfflineAnswer.getAttachmentPath());
							inStream=stream;
							
						}*/
						
						if(courseOfflineAnswer.getAttachmentPathSet()!=null && courseOfflineAnswer.getAttachmentPathSet().size() >0) {
							
							for(CourseOfflineAnswerAttach attach:courseOfflineAnswer.getAttachmentPathSet()) {
								InputStream stream=distribute.getFileInputStream(attach.getAttachmentPath());
								inStreamSet.add(stream);
							}							
						}else {//兼容就数据
							if(courseOfflineAnswer.getAttachmentPath()!=null) {
								InputStream stream=distribute.getFileInputStream(courseOfflineAnswer.getAttachmentPath());
								inStreamSet.add(stream);
								
							}
						}
						
						break;
						//bytes=stream.read
					}
					/*
					 * List<CourseTaskAnswerBase>
					 * answerBases=courseAnswer.getCourseTaskAnswerBaseList().stream().filter(x->x.
					 * getCourseTask().getId().equals(taskId)).collect(Collectors.toList());
					 * 
					 * if(answerBases.size()!=0) { //如果已经赋值，添加分数与附件到列表中 score=0; }
					 */
				}	
				li.add(courseMember.getCode());
				li.add(courseMember.getClass().getSimpleName().contains("Employee") ? ""+LangHelper.getMessage("2001_11")+"" : ""+LangHelper.getMessage("auto_1695")+"");
				li.add(courseMember.getName());
				li.add(score);
				li.add(learnTime);
				li.add(state?""+LangHelper.getMessage("auto_1746")+"":""+LangHelper.getMessage("auto_1747")+"");
				for(InputStream instream : inStreamSet) {
					li.add(instream);
				}
				list.add(li);
			} 
			
		}
		ServletContext servletContext = request.getServletContext();

		String templatePath = servletContext.getRealPath("/trainWeb/template/task_offline_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置
		
		ResponseEntity<byte[]> response = null;
		
		try {
			response = CommonHelper.exportFile(templatePath, list, "offline.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postCourseComment(HttpServletRequest request) {

		String content=request.getParameter("content");
		String scoreContentRate=request.getParameter("scoreContentRate");
		String scoreEasyRate=request.getParameter("scoreEasyRate");
		String scoreLogicRate=request.getParameter("scoreLogicRate");

		CourseTaskComment comment = new CourseTaskComment();
		comment.setContent(content != null && !content.isEmpty() ? content.trim(): "");
		comment.setContentRate(scoreContentRate != null && !scoreContentRate.isEmpty() ? Double.parseDouble(scoreContentRate.trim()): 0);
		comment.setDifficultyRate(scoreEasyRate != null && !scoreEasyRate.isEmpty() ? Double.parseDouble(scoreEasyRate.trim()): 0);
		comment.setLogicRate(scoreLogicRate != null && !scoreLogicRate.isEmpty() ? Double.parseDouble(scoreLogicRate.trim()): 0);
		Course course=courseDao.findById(request.getParameter("courseid"));
		comment.setCourse(course);
		course.getCourseTaskCommentList().add(comment);	
		comment.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));

		dao.save(comment);
		return OperResult.CreateResult(OperResult.Success);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCourseCommentt(HttpServletRequest request) {
		//点击每一项后面的删除按钮进行删除
		String id=request.getParameter("id");
		if(id != null &&  !id.toString().trim().isEmpty()){		
			CourseTaskComment comment=baseDaoNoGenerics.findById( id,CourseTaskComment.class);	
			if(comment == null){
				return OperResult.CreateResult(OperResult.Failed);
			}
			comment.getCourse().getCourseTaskCommentList().remove(comment);
			baseDaoNoGenerics.delete(comment);
		}else{
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
			if(ids != null){
				for (int i = 0; i < ids.size(); ++i) {
					CourseTaskComment comment=baseDaoNoGenerics.findById( ids.getString(i),CourseTaskComment.class);	
					if(comment == null){
						return OperResult.CreateResult(OperResult.Failed);
					}
					comment.getCourse().getCourseTaskCommentList().remove(comment);
					baseDaoNoGenerics.delete(comment);
				}
			}	
		}		
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadOfflineAttach(HttpServletRequest request, MultipartFile[] files) {
		
		//上传
		try {
			
			String id=request.getParameter("memberId");//人员
			String taskId=request.getParameter("taskId");//课程任务
			String parentId=request.getParameter("parentId");//课程
			String hasAttach=request.getParameter("hasAttach");
			
			String scoreStr=request.getParameter("score");//得分
			String score=scoreStr !=null && !scoreStr.isEmpty() ? scoreStr : "0";//分数
			
			String rankScoreStr=request.getParameter("rankScore");
			String rankScore=rankScoreStr !=null && !rankScoreStr.isEmpty() ? rankScoreStr : "";//等级
			
			String qRankScoreStr=request.getParameter("qRankScore");//合格等级
			String qRankScore=qRankScoreStr !=null && !qRankScoreStr.isEmpty() ? qRankScoreStr : "";//分数
			
			
			Course course = dao.findById(parentId, Course.class);
			
			CourseTaskOffline courseTask=dao.findById(taskId, CourseTaskOffline.class);
						 
			try {
				if(!(courseTask.isWithinTimeFrame() && course.isWithinTimeFrame()))
				{

					return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1740")+"");
				 
				}
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			
	 
			
			Employee employee=dao.findById(id, Employee.class);
			
	 		CourseMemberAnswer courseMemberAnswer=course.getAnswer(employee);
	 		Map<String,String> relativePathMap=new HashMap<String,String>();
 	 		//上传文件保存
	 		if(files!=null) {
	 			//中文前端编码转换无法识别
	 			for(MultipartFile file :files) {
	 				String relativePath= File.separator+"resource" + File.separator+"offlineIMG"+File.separator+UUID.randomUUID().toString()+file.getOriginalFilename().replaceAll(" ", "");//replaceAll删除文件名中可能的空格
	 				String path=distribute.upload(file,relativePath);
	 				relativePathMap.put(path,file.getOriginalFilename().replaceAll(" ", ""));
	 			}
	 		
	 		}
	 		
	 		 
	 		
	 		
	 		
	 		
	 		String courseScoreStr="";
	 		boolean isHistoryData=false;
 			if(courseTask != null){
 				
 				if(courseTask.getRateMethodType() != null){
 				
 				switch(courseTask.getRateMethodType()){
 				case 0:{//计分制
 					courseScoreStr=score;
 					break;
 				}
 				case 1:{//等级制ABCD
 					courseScoreStr=rankScore;
 					break;
 				}
 				case 2:{//合格制
 					courseScoreStr=qRankScore;
 					break;
 				}
 			}
 			}else{
 				isHistoryData=true;
  				courseScoreStr=score;
 			}
 			}
 			
 			String learingTimeStr=request.getParameter("learningTime");//学习时长
 			
			Double learningTime=learingTimeStr !=null && !learingTimeStr.isEmpty() ? Double.parseDouble(learingTimeStr) : null;//学习时长
	 		
	 		CourseOfflineAnswer offlineAnswer=null;
	 		
	 		if(courseMemberAnswer!=null) {
	 			
	 			Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
	 			
	 			for (CourseTaskAnswerBase c : courseTaskAnswerBases) {
					
	 				if(c.getCourseTask().getId().equals(taskId)) {
	 					
	 					offlineAnswer=(CourseOfflineAnswer)c;
	 				}
				}
	 			if(offlineAnswer!=null) {
	 				//更新
	 				dao.update(offlineAnswer);
	 				
	 				//更新可能需要删除的文件
	 				String removeFileList=request.getParameter("removeFileList");//待删除的文件
	 				
	 				JSONArray deleFileArray=removeFileList !=null && !removeFileList.isEmpty() ? JSON.parseArray(removeFileList) : new JSONArray();
	 				
	 				for(int i=0;i<deleFileArray.size();i++) {
	 					
	 					JSONObject object=deleFileArray.getJSONObject(i);
	 					if(offlineAnswer.getAttachmentPathSet() != null && offlineAnswer.getAttachmentPathSet().size() > 0) {
	 						 for(CourseOfflineAnswerAttach attach : offlineAnswer.getAttachmentPathSet()) {
	 							 
	 							String fileUrl=distribute.fileUrl(attach.getAttachmentPath().replace("\\", "/"));
	 							if(fileUrl.equals(object.getString("url"))) {
 		 							offlineAnswer.getAttachmentPathSet().remove(attach);
		 							break;
		 						}
	 						 }
	 						
	 						
	 					}else if(offlineAnswer.getAttachmentPath() != null){
 							String fileUrl=distribute.fileUrl(offlineAnswer.getAttachmentPath().replace("\\", "/"));
	 						if(fileUrl.equals(object.getString("url"))) {
	 							offlineAnswer.setAttachmentPath(null);
	 						}
	 						
	 						
	 					}
	 					
	 					
	 					
	 				}
	 				
	 				
	 				
	 			}else {
	 				//保存
	 				offlineAnswer=new CourseOfflineAnswer();
	 				offlineAnswer.setCourseTask(courseTask);
	 				offlineAnswer.setCourseMemberAnswer(courseMemberAnswer);
	 				courseMemberAnswer.getCourseTaskAnswerBaseList().add(offlineAnswer);
	 				courseMemberAnswer.updateLastUpdateTime();
	 				dao.save(offlineAnswer);
	 			}
	 			if(files!=null) {
		 			//offlineAnswer.setAttachmentPath(path);
	 				if(offlineAnswer.getAttachmentPathSet() == null) {
	 					offlineAnswer.setAttachmentPathSet(new HashSet<CourseOfflineAnswerAttach>()); 
	 				}

		 			for(String path : relativePathMap.keySet()) {
		 				
		 				CourseOfflineAnswerAttach attach=new  CourseOfflineAnswerAttach();
		 				attach.setAttachmentName(relativePathMap.get(path));
		 				attach.setAttachmentPath(path);
		 				dao.save(attach);
		 				offlineAnswer.getAttachmentPathSet().add(attach);
		 			}
		 			
		 			
	 			}
	 			offlineAnswer.setProcess(100);
	 			
	 			if(isHistoryData){
		 			offlineAnswer.setCurrentScore(Double.parseDouble(courseScoreStr));
	 			}else{
		 			offlineAnswer.setOfflineScore(courseScoreStr);
	 			}
 				offlineAnswer.setLearningTime(learningTime);
	 			
 				
 				
	 		}else {
	 			
	 			courseMemberAnswer=new CourseMemberAnswer();
	 			
	 			courseMemberAnswer.setCourse(course);
	 			
	 			courseMemberAnswer.setEmployee(employee);
	 			
	 			dao.save(courseMemberAnswer);
	 			
	 			offlineAnswer=new CourseOfflineAnswer();
	 			
	 			offlineAnswer.setProcess(100);
	 			
	 			if(isHistoryData){
		 			offlineAnswer.setCurrentScore(Double.parseDouble(courseScoreStr));
	 			}else{
		 			offlineAnswer.setOfflineScore(courseScoreStr);
	 			}
	 			
 				offlineAnswer.setLearningTime(learningTime);

	 			//offlineAnswer.setAttachmentPath(path);
	 			
	 			if(files!=null) {
 		 			for(String path : relativePathMap.keySet()) {
		 				if(offlineAnswer.getAttachmentPathSet() == null) {
		 					offlineAnswer.setAttachmentPathSet(new HashSet<CourseOfflineAnswerAttach>()); 
		 				}
		 				CourseOfflineAnswerAttach attach=new  CourseOfflineAnswerAttach();
		 				attach.setAttachmentName(relativePathMap.get(path));
		 				attach.setAttachmentPath(path);
		 				dao.save(attach);
		 				offlineAnswer.getAttachmentPathSet().add(attach);
		 			}
		 			
		 			
	 			}
	 			
	 			
	 			offlineAnswer.setCourseTask(courseTask);
	 			
	 			
	 			offlineAnswer.setCourseMemberAnswer(courseMemberAnswer);
	 			
	 			courseMemberAnswer.getCourseTaskAnswerBaseList().add(offlineAnswer);
	 			
	 			courseMemberAnswer.updateLastUpdateTime();
	 			
	 			course.getCourseMemberAnswerList().add(courseMemberAnswer);	 	
	 			
	 			

	 			dao.save(offlineAnswer);
	 			
	 			

	 			
	 			
	 		}
	 		this.updateCourseReport(dao.getSession(), course.getId(),employee.getId(),courseMemberAnswer.getId());
	 		this.updateCompleteCredit(dao.getSession(),courseMemberAnswer);
			
		} catch (IllegalStateException | IOException e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed,e.getMessage());
		}
		
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getOfflineMemberInfo(HttpServletRequest request) {
		
		String id=request.getParameter("memberId");//人员
		String taskId=request.getParameter("taskId");//课程任务
		String parentId=request.getParameter("parentId");//课程

		String score="";
		JSONObject data=new JSONObject();
		
		JSONArray fileArray=new JSONArray();
		
		//获取人员在某线下任务的成绩详情
		Course course=dao.findById(parentId, Course.class);
		Employee employee=dao.findById(id, Employee.class);
		CourseTaskOffline courseTaskOffline=dao.findById(taskId, CourseTaskOffline.class);
		//获取
		CourseMemberAnswer courseMemberAnswer=course.getAnswer(employee);
		
		data.put("name", courseTaskOffline.getTitle());
		
		courseTaskOffline.getJsonData(data, request);
		CourseOfflineAnswer offlineAnswer=null;
		if(request.getParameter("answerid")!=null) {
				offlineAnswer=dao.findById(request.getParameter("answerid"), CourseOfflineAnswer.class);
		}else {
			if(courseMemberAnswer!=null) {
	 			
	 			offlineAnswer=(CourseOfflineAnswer)courseMemberAnswer.getAnswerBase(taskId);
	 		}
		}
 		if(offlineAnswer!=null) {
				data.put("isPass", offlineAnswer.isPass());
				data.put("learningTime", offlineAnswer.getLearningTime());
				data.put("overTime",offlineAnswer.getOverTime().toString());
				data.put("currentScore", offlineAnswer.getOfflineScore());
				
				score=offlineAnswer.getOfflineScore();
				
				if(offlineAnswer.getAttachmentPathSet()!=null && offlineAnswer.getAttachmentPathSet().size() >0) {
					for(CourseOfflineAnswerAttach attach:offlineAnswer.getAttachmentPathSet()) {
						JSONObject fileJson=new JSONObject();
						fileJson.put("name", attach.getAttachmentName());
		 				fileJson.put("url",distribute.fileUrl(attach.getAttachmentPath().replace("\\", "/")));
		 				fileArray.add(fileJson);
					}							
				}else {//兼容就数据
					if(offlineAnswer.getAttachmentPath()!=null) {
						JSONObject fileJson=new JSONObject();
						fileJson.put("name", "attachment");
		 				fileJson.put("url",distribute.fileUrl(offlineAnswer.getAttachmentPath().replace("\\", "/")));
		 				fileArray.add(fileJson);
						
					}
				}		
				/*if(offlineAnswer.getAttachmentPath()!=null) {
					
	 				fileJson.put("name", "attachment");
	 				fileJson.put("url",distribute.fileUrl(offlineAnswer.getAttachmentPath().replace("\\", "/")));
	 				fileArray.add(fileJson);
				}*/

		}
		data.put("fileList", fileArray);
		
		if(courseTaskOffline.getRateMethodType() != null){
		switch (courseTaskOffline.getRateMethodType()) {
		case 0:
			data.put("score",score);	
			break;
		case 1:
			data.put("rankScore",score);	
			break;
		case 2:
			data.put("qRankScore",score !=null && !score.isEmpty() ? score.equals(LangHelper.getMessage("auto_1773")) ? "0" : "1" :"");	
			break;
		}
		}else{
			data.put("score",score);	
		}
		
		
		return data;
	}
	//下载导入模板文件
	public ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException {
		String taskId=request.getParameter("taskId");
		String courseId=request.getParameter("courseId");
		CourseTaskOffline courseTaskOffline=dao.findById(taskId, CourseTaskOffline.class);
		Course course=courseDao.findById(courseId);
		List<Employee> courseMembers=course.getEmployeeMemberList(dao,true);
		
		 List<List<Object>> list = new ArrayList<List<Object>>();
		

		
		//1.读取线下任务人员信息，并填入列表
		for (Employee courseMember : courseMembers) {
			String score="";
			Double learningTime=null;
			/*boolean state=false;
			InputStream inStream=null;*/
			  {
				
				List<Object> li = new ArrayList<Object>();
				
				CourseMemberAnswer courseAnswer=course.getAnswer(courseMember);
				if(courseAnswer!=null) {
					for (CourseTaskAnswerBase answerBase : courseAnswer.getCourseTaskAnswerBaseList()) {
						
						if(!answerBase.getCourseTask().equals(courseTaskOffline)) {
							
							continue;
						}
						//state=true;
						CourseOfflineAnswer courseOfflineAnswer=(CourseOfflineAnswer)answerBase;
						
						score=courseOfflineAnswer.getOfflineScore();
						learningTime=courseOfflineAnswer.getLearningTime();
						
						//读取文件转化为数组
						/*String attchPath=distribute.getAbsolutePath(courseOfflineAnswer.getAttachmentPath());
						if(courseOfflineAnswer.getAttachmentPath()!=null) {
							InputStream stream=distribute.getFileInputStream(courseOfflineAnswer.getAttachmentPath());
							
							inStream=stream;
						}*/
						break;
						//bytes=stream.read
					}
					/*
					 * List<CourseTaskAnswerBase>
					 * answerBases=courseAnswer.getCourseTaskAnswerBaseList().stream().filter(x->x.
					 * getCourseTask().getId().equals(taskId)).collect(Collectors.toList());
					 * 
					 * if(answerBases.size()!=0) { //如果已经赋值，添加分数与附件到列表中 score=0; }
					 */
				}	
				li.add(courseMember.getCode());
				li.add(courseMember.getClass().getSimpleName().contains("Employee") ? ""+LangHelper.getMessage("2001_11")+"" : ""+LangHelper.getMessage("auto_1695")+"");
				li.add(courseMember.getName());
				li.add(score);
				li.add(learningTime);
				list.add(li);
			} 
			
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/task_offline_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "task_offline_model.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;

	}
	//下载附件文件
	public ResponseEntity<byte[]> downloadAttachFile(HttpServletRequest request) throws IOException {
		
		HttpHeaders headers = new HttpHeaders();    
		File file=distribute.download(request.getParameter("fileID").replace(GlobalInfo.getResourceUrl(),""));
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", "attachment.jpg");    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public  int	queryCourseReport(HttpServletRequest request, List<Course> result )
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
			oFitlerList.add(" E.endTime <= \'" + request.getParameter("endTime") +"\'" );
		}
		if (request.getParameter("courses")!=null&&!request.getParameter("courses").isEmpty()) {
			
			JSONArray c_Arrays=JSONArray.parseArray(request.getParameter("courses"));
			String cids="";
			if(c_Arrays.size()>0) {
				for (Object object : c_Arrays) {
					if(cids.isEmpty()) {
						cids+="\'" + object.toString() + "\'";//" employee.id=\'"+userId+"\'";
					}else {
						cids+=",\'" + object.toString() + "\'";
					}	
				}
				oFitlerList.add(" E.id in(" + cids +")" );
			}
		}
		if (request.getParameter("selectids") != null && !request.getParameter("selectids").isEmpty()) {
			
            JSONArray ids =			JSONArray.parseArray(request.getParameter("selectids"));
            
            if(ids.size() > 0)
            {
            	String strIds = "";
            	
            	for(int i=0; i<ids.size(); ++i)
            	{
            		if(strIds.isEmpty())
            		{
            			strIds = "\'" +ids.getString(i) + "\'";
            		}
            		else
            		{
            			strIds += ",\'" +ids.getString(i) + "\'";
            		}
            	}
            	oFitlerList.add(" E.id in (" + strIds +")" );
            }
			
		}
		
		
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
		    	
		    	if(field.equals("start"))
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
		    	
		    	if(field.equals("end"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.endTime = \'" + data +"\'");
		    		}
		    		
		    		if(op.equals("ne"))
		    		{
		    			cmdList.add(" (E.endTime is null or E.endTime != \'" + data +"\')");   			
		    		}
		    				    		
		    		
		    		if(op.equals("lt"))
		    		{
		    			cmdList.add(" E.endTime < \'" + data +"\'");
		    		}
		    		if(op.equals("le"))
		    		{
		    			cmdList.add(" E.endTime <= \'" + data +"\'");
		    		}
		    		if(op.equals("ge"))
		    		{
		    			cmdList.add(" E.endTime > \'" + data +"\'");
		    		}
		    		if(op.equals("gt"))
		    		{
		    			cmdList.add(" E.endTime >= \'" + data +"\'");
		    		}
		    		
		    	}
		    	
		    	if(field.equals("typename"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.type.name =\'" + data + "\'");
		    			
		    		}
		    		if(op.equals("cn"))
		    		{
		    			cmdList.add(" E.type.name like \'%" + data + "%\'");
		    			
		    		}
		    		 
		    	}
		    	 
		    	if(field.equals("createTime"))
		    	{
		    		if(op.equals("eq"))
		    		{
		    			cmdList.add(" E.createTime = \'" + data +"\'");
		    		}
		    		
		    		if(op.equals("ne"))
		    		{
		    			cmdList.add(" (E.createTime is null or E.createTime != \'" + data +"\')");    			
		    		}
		    				    		
		    		
		    		if(op.equals("lt"))
		    		{
		    			cmdList.add(" E.createTime < \'" + data +"\'");
		    		}
		    		if(op.equals("le"))
		    		{
		    			cmdList.add(" E.createTime <= \'" + data +"\'");
		    		}
		    		if(op.equals("ge"))
		    		{
		    			cmdList.add(" E.createTime > \'" + data +"\'");
		    		}
		    		if(op.equals("gt"))
		    		{
		    			cmdList.add(" E.createTime >= \'" + data +"\'");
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
		
		
		
		
		oFitlerList.add("(  (E.state=1 and E.isPart=0))");
		oFitlerList.add("(E.isTemplate = 0 or E.isTemplate is null)");	//过滤掉模板
		//oFitlerList.add(" E.state=1 ");
		
		 
		int nTotalCount = 0;

		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from Course as E  " + TableHelper.buildfilter(oFitlerList, true))
				.toString());

		

		if(request.getParameter("authcode") != null)
		{
			JSONObject ret =	CommonHelper.createAuthorityFilterByCode(request.getParameter("authcode"), this.trainWebServer.getMediator(), "E.employee");
			  
			 if(!ret.containsKey(Authority.isaddmin))
			 {
				  List<String> courseIdList =	dao.getSession().createSQLQuery("select course0_.id as col_0_0_ from Course course0_  where '"+GlobalInfo.getUserInfo()
					+"' in (select adminset1_.Employee_id from Course_Employee adminset1_ where course0_.id=adminset1_.Course_id)" ).list();
			
				  String strFilterAdminCourse = "";
				  for(String iter : courseIdList)
				  {
					  if(strFilterAdminCourse.isEmpty())
					  {
						  strFilterAdminCourse = "\'"+ iter +"\'";
					  }
					  else
					  {
						  strFilterAdminCourse += ",\'"+ iter +"\'";
					  }
				  }
				  
				  if(!strFilterAdminCourse.isEmpty())
				  {
					  strFilterAdminCourse = " E.id in ("+ strFilterAdminCourse+")";
				  }
				  
				  List<String> fitlerOrLister = new ArrayList<String>();
				  fitlerOrLister.add(strFilterAdminCourse);
				  
				  
					 fitlerOrLister.add(ret.getString("cmd"));
					 oFitlerList.add( TableHelper.buildOrfilter(fitlerOrLister) );
			 }
		}
		int nStartIndex = TableHelper.parseStartIndex(request);
				
		int nRowsCount = TableHelper.parseRows(request);
		

		List<Course> examinationDaoList = null;

		String strOrder = "";
		if (StringUtils.isNotBlank(request.getParameter("sidx"))) {
			if (request.getParameter("sidx").toString().equals("name")) {
				strOrder = " order by E.name " + request.getParameter("sord");
			}

			if (request.getParameter("sidx").toString().equals("code")) {
				strOrder = " order by E.code " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("type")) {
				strOrder = " order by E.type.name " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("createtime")) {
				strOrder = " order by E.createDate " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("start")) {
				strOrder = " order by E.startTime " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("end")) {
				strOrder = " order by E.endTime " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").toString().equals("createTime")) {
				strOrder = " order by E.createTime " + request.getParameter("sord");
			}
		} else {
			strOrder = "order by E.createTime desc";
		}

		examinationDaoList = dao.findByHQL(
				"from Course as E  " + TableHelper.buildfilter(oFitlerList, true) + strOrder, Course.class, nStartIndex,
				nRowsCount);
		
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from Course as E  " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		
		for(Course iter : examinationDaoList )
		{
			 
			result.add( iter );
		}
		return nTotalCount;
}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryCourseReport(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		DataTable oTable = TableHelper.CreateTable(request);
		List<Course> examinationDaoList = new ArrayList<Course>();
		
		int nTotalCount = queryCourseReport(  request,examinationDaoList );
		
		for (int i = 0; i < examinationDaoList.size()  ; i++) {

			Course course = examinationDaoList.get(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", course.getId());
			oRow.setValue("code", course.getCode());// 根据存储的资源文件key获取

			oRow.setValue("name", course.getName());// 根据存储的资源文件key获取

			oRow.setValue("oper", "");


			oRow.setValue("createTime", course.getCreateTime().toString());

			oRow.setValue("courseHour", course.getCourseHour());
		

			oRow.setValue("state", course.getStateText());
			oRow.setValue("start", course.getStartTime() == null?"":course.getStartTime().toString() );
			oRow.setValue("end", course.getEndTime() == null?"": course.getEndTime().toString());
			oRow.setValue("typename", course.getType().getName());
			if(course.getCourseReportItem() != null)
			{
				oRow.setValue("innumber", course.getCourseReportItem().getInnumber() );
				oRow.setValue("studynumber",course.getCourseReportItem().getLearnNumber() );
				
				if(course.getCourseReportItem().getInnumber()> 0)
				{
					oRow.setValue("avg", String.format("%.1f", course.getCourseReportItem().getLearnNumber() * 100.0 / course.getCourseReportItem().getInnumber() ));
				}
				
				oRow.setValue("finishnumber", course.getCourseReportItem().getFinishNumber() );
				
				
				oRow.setValue("studytotaltime",course.getCourseReportItem().getUseTime());
		
			
				
				
				if(course.getCourseReportItem().getLearnNumber() > 0)
				{
					oRow.setValue("finishaigo", String.format("%.1f",((course.getCourseReportItem().getFinishNumber() *100.0/ course.getCourseReportItem().getLearnNumber()))));
					 
					oRow.setValue("avgtime",  String.format("%.1f",(course.getCourseReportItem().getUseTime() *1.0/ course.getCourseReportItem().getLearnNumber())));
				 
					oRow.setValue("avgprocess",  String.format("%.1f",(course.getCourseReportItem().getTotalprocess() *1.0/course.getCourseReportItem().getLearnNumber())));
				}
				else
				{
					 
					oRow.setValue("finishaigo", 0);
					 
					oRow.setValue("avgtime", 0);
				 
					oRow.setValue("avgprocess",  0);
				}
			}
			 
			
			oTable.addRow(oRow);
		}
		// oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryAICourseReport(JSONObject jsonObject) {
		JSONObject resultObj = new JSONObject();
		List<Course> courseList = new ArrayList<>();
		Map<String, Object> map = new HashMap<>();
		for (String key : jsonObject.keySet()) {
			map.put(key, jsonObject.get(key));
		}
		HttpServletRequest request = new ParameterRequestWrapper(new CustomRequest(), map);
		JSONObject dataObj = new JSONObject();
		JSONArray code = new JSONArray();
		JSONArray name = new JSONArray();
		JSONArray courseHour = new JSONArray();
		JSONArray startTime = new JSONArray();
		JSONArray endTime = new JSONArray();
		JSONArray innumber = new JSONArray();
		JSONArray studynumber = new JSONArray();
		JSONArray avg = new JSONArray();
		JSONArray finishnumber = new JSONArray();
		JSONArray finishaigo = new JSONArray();
		JSONArray studytotaltime = new JSONArray();
		JSONArray avgtime = new JSONArray();
		JSONArray avgprocess = new JSONArray();
		JSONArray type = new JSONArray();
		JSONArray createTime = new JSONArray();

		try {
			int total = queryCourseReport(request, courseList);
			for (int i = 0; i < courseList.size(); i++) {
				Course course = courseList.get(i);
				code.add(course.getCode());
				name.add(course.getName());
				courseHour.add(course.getCourseHour());
				startTime.add(course.getStartTime() != null ? CommonHelper.formatData(course.getStartTime(), "yyyy-MM-dd HH:mm:ss") : "");
				endTime.add(course.getEndTime() != null ? CommonHelper.formatData(course.getEndTime(), "yyyy-MM-dd HH:mm:ss") : "");
				innumber.add(course.getCourseReportItem() != null ? course.getCourseReportItem().getInnumber() : "");
				studynumber.add(course.getCourseReportItem() != null ? course.getCourseReportItem().getLearnNumber() : "");
				avg.add(course.getCourseReportItem() != null && course.getCourseReportItem().getInnumber() > 0 ?
						String.format("%.1f", course.getCourseReportItem().getLearnNumber() * 100.0 / course.getCourseReportItem().getInnumber()) : "");
				finishnumber.add(course.getCourseReportItem() != null ? course.getCourseReportItem().getFinishNumber() : 0);
				finishaigo.add(course.getCourseReportItem() != null && course.getCourseReportItem().getLearnNumber() > 0 ?
						String.format("%.1f", course.getCourseReportItem().getFinishNumber() * 100.0 / course.getCourseReportItem().getLearnNumber()) : 0);
				studytotaltime.add(course.getCourseReportItem() != null ? course.getCourseReportItem().getUseTime() : 0);
				avgtime.add(course.getCourseReportItem() != null && course.getCourseReportItem().getLearnNumber() > 0 ?
						String.format("%.1f", course.getCourseReportItem().getUseTime() * 1.0 / course.getCourseReportItem().getLearnNumber()) : 0);
				avgprocess.add(course.getCourseReportItem() != null && course.getCourseReportItem().getLearnNumber() > 0 ?
						String.format("%.1f", course.getCourseReportItem().getTotalprocess() / course.getCourseReportItem().getLearnNumber()) : 0);
				type.add(course.getType() != null ? course.getType().getName() : "");
				createTime.add(course.getCreateTime() != null ? CommonHelper.formatData(course.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");
			}
			dataObj.put(LangHelper.getMessage("auto_638"), code);
			dataObj.put(LangHelper.getMessage("auto_2028"), name);
			dataObj.put(LangHelper.getMessage("z_0405"), courseHour);
			dataObj.put(LangHelper.getMessage("0000_starttime"), startTime);
			dataObj.put(LangHelper.getMessage("0000_endtime"), endTime);
			dataObj.put(LangHelper.getMessage("auto_2389"), innumber);
			dataObj.put(LangHelper.getMessage("auto_2129"), studynumber);
			dataObj.put(LangHelper.getMessage("auto_2390") + "%", avg);
			dataObj.put(LangHelper.getMessage("auto_2387"), finishnumber);
			dataObj.put(LangHelper.getMessage("auto_2079") + "%", finishaigo);
			dataObj.put(LangHelper.getMessage("auto_2391") + "(" + LangHelper.getMessage("auto_1792") + ")", studytotaltime);
			dataObj.put(LangHelper.getMessage("auto_2392") + "(" + LangHelper.getMessage("auto_1792") + ")", avgtime);
			dataObj.put(LangHelper.getMessage("auto_2393") + "%", avgprocess);
			dataObj.put(LangHelper.getMessage("auto_1667"), type);
			dataObj.put(LangHelper.getMessage("4000_05"), createTime);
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

	public void updateCourseReport(Session session, String id,String eId,String answerid)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		if(eId!=null) {
			param.put("eId", eId);
		}
		if(answerid!=null) {
			param.put("answerid", answerid);
		}
		TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject saveOrUpdateVirtualTask(HttpServletRequest request) {
		
		String courseId=request.getParameter("courseId");
		
		String taskId=request.getParameter("taskId");
		
		Course course=dao.findById(courseId, Course.class);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		CourseTaskVirtual courseTaskVitual=new CourseTaskVirtual();
		courseTaskVitual.setCreateTime(new Timestamp(System.currentTimeMillis()));
		boolean needConfirm=false;
		if(taskId!=null) {
			
			courseTaskVitual=dao.findById(taskId, CourseTaskVirtual.class);
			needConfirm=courseTaskVitual.needConfirmCourseScore(course,request,"finishType","startTime","endTime");

		}else {
			course.getCourseTaskBaseList().add(courseTaskVitual);
			courseTaskVitual.setOwner(course);
		}
		courseTaskVitual.update(request, dao);
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
		return OperResult.onlyCreateResult(OperResult.Success,String.valueOf(needConfirm));
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryVirtualTask(HttpServletRequest request) {
		
		String sortType=request.getParameter("sord");

		String courseId=request.getParameter("id");
		
		String nameFilter=request.getParameter("name");
		
		Course course=dao.findById(courseId, Course.class);
			
		List<CourseTaskBase> courseTaskBases=course.getCourseTaskBaseList();
		//分页
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)* nRowsCount;
		
		//排序
		Comparator<CourseTaskBase> qComparator=null;
		
		String sordName=request.getParameter("sidx");
		if(sordName.equals("title"))
		{
			Function<CourseTaskBase, String> titleFunction=CourseTaskBase::getTitle;
			qComparator=Comparator.comparing(titleFunction);
		}
		//过滤
		Predicate<CourseTaskBase> qPredicate=x->x.getType().equals(CourseTaskType_enum.virtualtask.toString());//lambda表达式过滤为半实物类型任务
		if(request.getParameter("name")!=null&&!request.getParameter("name").isEmpty()) {
			qPredicate=qPredicate.and(x->x.getTitle().contains(nameFilter));
			//qPredicate.and(x->x.getTitle().equals(nameFilter));
		}
		List<CourseTaskBase> vitualTasks=courseTaskBases.stream().filter(qPredicate).collect(Collectors.toList());
		if(sortType.equals("desc")) {
			
			qComparator=qComparator.reversed();//降序
		}
		if(qComparator!=null) {
			
			vitualTasks.sort(qComparator.reversed());
		}
		nTotalCount=vitualTasks.size();
		
		for (int i = 0; i < vitualTasks.size()&&i<nStartIndex + nRowsCount; i++) {
			
			DataRow oRow = oTable.newRow();
			
			CourseTaskVirtual c_child=(CourseTaskVirtual)vitualTasks.get(i);
			
			oRow.setValue("id", c_child.getId());
			
			oRow.setValue("title", c_child.getTitle());
			
			oRow.setValue("name", c_child.getTitle());
			
			oRow.setValue("url", c_child.getRemoteUrl());
			
			oRow.setValue("profile", c_child.getProfile());
			
			oRow.setValue("operation",c_child.getRemoteUrl());
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	public JSONObject queryVirtualMember(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)* nRowsCount;
	
		String taskId=request.getParameter("taskId");
		String name=request.getParameter("name");
		Course course = courseDao.findById(request.getParameter("id"));
		
		List<Employee> courseMembers=course.getEmployeeMemberList(dao,true) ;
		if(name!=null&&!name.isEmpty()) {
			
			courseMembers=courseMembers.stream().filter(q->
					 q.getName().contains(name)
				 ).collect(Collectors.toList());
		}
		for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<courseMembers.size() ;i++) {  
		    Employee courseMember = courseMembers.get(i);
			int state=0;
		  {
				DataRow oRow = oTable.newRow();
				oRow.setValue("id", courseMember.getId());
				oRow.setValue("name", courseMember.getName());
				
				CourseMemberAnswer courseAnswer=course.getAnswer(courseMember);
				
				CourseVirtualAnswer courseOfflineAnswer=null;
				if(courseAnswer!=null) {
					courseOfflineAnswer=(CourseVirtualAnswer)courseAnswer.getAnswerBase(taskId);
				}
				double score=0d;
				String url="";
				if(courseOfflineAnswer!=null) {
					score=courseOfflineAnswer.getCurrentScore();
					url=courseOfflineAnswer.getAttachmentPath()!=null?distribute.fileUrl(courseOfflineAnswer.getAttachmentPath()):"";
					state=1;
				}else {
					state=-1;
				}
				
				oRow.setValue("score",score);
				oRow.setValue("attach",url);
				oRow.setValue("state",state);
				oTable.addRow(oRow);
				
			} 
			
		}
		nTotalCount=course.getEmpCount(dao);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}


	public JSONObject queryTrainAdmin(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String forType=request.getParameter("type");
		
		Set<Employee> employees=new HashSet<>();
		
		if(forType.equals("forExam")) {
			
			Examination oNode = dao.findById(request.getParameter("id"), Examination.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forCourse")) {
			
			Course oNode = dao.findById(request.getParameter("id"), Course.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forClass")) {
			TrainClass oNode = dao.findById(request.getParameter("id"), TrainClass.class);
			employees=oNode.getAdminSet();
		} else if (forType.equals("forStudyGroup")) {
			StudyGroup oNode = dao.findById(request.getParameter("id"), StudyGroup.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditGoods")) {
			CreditGoods oNode = dao.findById(request.getParameter("id"), CreditGoods.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditPoint")) {
			CreditPoint oNode = dao.findById(request.getParameter("id"), CreditPoint.class);
			employees = oNode.getAdminSet();
		}
		String name=request.getParameter("name");
		
		Predicate<Employee> eFilter=e->(!e.getDeleted() && (name==null||e.getName().contains(name)));

		employees=employees.stream().filter(eFilter).collect(Collectors.toSet());
		
		nTotalCount = employees.size();
		 
		int nCount = 0;
		for(Employee iter :employees)
		{
			if(nCount >= nStartIndex && nCount < nStartIndex + nRowsCount)
			{
				DataRow oRow = oTable.newRow();
				
				oRow.setValue("id",iter.getId());
				oRow.setValue("name", iter.getName());
				oRow.setValue("code", iter.getCode());
				oRow.setValue("dep", iter.getDepartment().getName() );
			    
				oTable.addRow(oRow);
			}
			nCount++;
		}
		
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addTrainAdmin(HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("employeeids"));
		
		Set<Employee> employees=new HashSet<>();
		
		String forType=request.getParameter("type");
		
		if(forType.equals("forExam")) {
			
			Examination oNode = dao.findById(request.getParameter("id"), Examination.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forCourse")) {
			
			Course oNode = dao.findById(request.getParameter("id"), Course.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forClass")) {
			
			TrainClass oNode = dao.findById(request.getParameter("id"), TrainClass.class);
			employees=oNode.getAdminSet();
		} else if (forType.equals("forStudyGroup")) {
			StudyGroup oNode = dao.findById(request.getParameter("id"), StudyGroup.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditGoods")) {
			CreditGoods oNode = dao.findById(request.getParameter("id"), CreditGoods.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditPoint")) {
			CreditPoint oNode = dao.findById(request.getParameter("id"), CreditPoint.class);
			employees = oNode.getAdminSet();
		}


		for(int i=0; i<ary.size(); ++i)
		{
			Employee oEmployee = dao.findById( ary.getJSONObject(i).getString("id"), Employee.class);
			if(employees.contains(oEmployee))
			{
				 return OperResult.CreateResult(OperResult.Failed, oEmployee.getName() + ""+LangHelper.getMessage("auto_1441")+"");
			}
			employees.add(oEmployee);
			
		}
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject delTrainAdmin(HttpServletRequest request) {
		
		Set<Employee> employees=new HashSet<>();
		
		String forType=request.getParameter("type");
		
		if(forType.equals("forExam")) {
			
			Examination oNode = dao.findById(request.getParameter("id"), Examination.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forCourse")) {
			
			Course oNode = dao.findById(request.getParameter("id"), Course.class);
			employees=oNode.getAdminSet();
		}else if(forType.equals("forClass")) {
			
			TrainClass oNode = dao.findById(request.getParameter("id"), TrainClass.class);
			employees=oNode.getAdminSet();
		} else if (forType.equals("forStudyGroup")) {
			StudyGroup oNode = dao.findById(request.getParameter("id"), StudyGroup.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditGoods")) {
			CreditGoods oNode = dao.findById(request.getParameter("id"), CreditGoods.class);
			employees = oNode.getAdminSet();
		} else if (forType.equals("forCreditPoint")) {
			CreditPoint oNode = dao.findById(request.getParameter("id"), CreditPoint.class);
			employees = oNode.getAdminSet();
		}

		JSONArray ary = JSONArray.parseArray(request.getParameter("employeeids"));
		
		for(int i=0; i<ary.size(); ++i)
		{
			Employee oEmployee = dao.findById( ary.getString(i), Employee.class);
			if (!employees.contains(oEmployee)) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0828") + ": " + oEmployee.getName() + LangHelper.getMessage("auto_680"));
			}
			employees.remove(oEmployee);
		}
		 return OperResult.CreateResult(OperResult.Success);
	}
	
	public boolean hasTrainAdminRight(String forType, String id)
	{
		Set<Employee> employees=new HashSet<>(); 
		boolean right = false; 
		Employee currentUser = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		
		Employee creator=null;
	
		if(forType.equals("forExam")) { 
			Examination oNode = dao.findById( id , Examination.class);
			employees=oNode.getAdminSet();
			creator=oNode.getCreator();
		}else if(forType.equals("forCourse")) {
			
			Course oNode = dao.findById(id, Course.class);
			employees=oNode.getAdminSet();
			creator=oNode.getEmployee();
		}else if(forType.equals("forClass")) {
			TrainClass oNode = dao.findById(id, TrainClass.class);
			employees=oNode.getAdminSet();
			creator=oNode.getEmployee();
		} else if (forType.equals("forStudyGroup")) {
			StudyGroup oNode = dao.findById(id, StudyGroup.class);
			employees = oNode.getAdminSet();
			creator = oNode.getCreateBy();
		} else if (forType.equals("forTalentTrain")) {
			TechTalentPlan oNode = dao.findById(id, TechTalentPlan.class);
			employees = oNode.getAdminSet();
			creator = oNode.getCreateBy();
		} else if (forType.equals("forCreditGoods")) {
			CreditGoods oNode = dao.findById(id, CreditGoods.class);
			employees = oNode.getAdminSet();
			creator = oNode.getCreateBy();
		} else if (forType.equals("forCreditPoint")) {
			CreditPoint oNode = dao.findById(id, CreditPoint.class);
			employees = oNode.getAdminSet();
			creator = oNode.getCreater();
		}

		JSONObject ret = new JSONObject();
		
		right=creator.equals(currentUser)||employees.contains(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
			
		return right;
		 
	}
	
	public JSONObject queryTrainAdminRight(HttpServletRequest request) {
		 
		JSONObject ret = new JSONObject(); 
	 
		ret.put("right", hasTrainAdminRight(request.getParameter("type"),request.getParameter("id") )?"true":"false");
		return ret;
	}
	
	//判断当前课程任务是否为空
	public boolean IsCurrentCourseTaskEmpty(HttpServletRequest request ,Course course){

		List<CourseTaskBase> oTaskList = course.getCourseTaskBaseList();

	return  course.getProcess(dao.findById(GlobalInfo.getUserInfo(), Employee.class)) == 100 ;
 /*
		
		
		JSONObject curTask = null;
		for(int i=0; i<oTaskList.size(); ++i)
		{
			JSONObject temp = new JSONObject();
			temp.put("id", oTaskList.get(i).getId());
			temp.put("name", oTaskList.get(i).getTitle());
			temp.put("type",  oTaskList.get(i).getType());

			temp.put("process","0");

			oTaskList.get(i).getJsonData(temp,  request);
			for(int j=0; j<course.getCourseMemberAnswerList().size(); ++j)
			{
				CourseMemberAnswer courseMemberAnswer = course.getCourseMemberAnswerList().get(j);
				if(courseMemberAnswer.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
				{
					for(int t=0;t < courseMemberAnswer.getCourseTaskAnswerBaseList().size(); ++t)
					{
						CourseTaskAnswerBase courseTaskAnswerBase =	courseMemberAnswer.getCourseTaskAnswerBaseList().get(t);
						if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId()))
						{
							temp.put("process", courseTaskAnswerBase.getProcess());
							break;
						}
					}

					break;
				}

			}
			if(!"taskblock".equals( oTaskList.get(i).getType())){		
				if(temp.getString("process") == "0" && curTask == null)
				{

					if(oTaskList.get(i).canDo( CommonHelper.getNew() ))
					{
						curTask = temp;
					}

				}
			}

			//根据任务类型来作判断，若是类型需要将后面的任务添加到该章中
			if("taskblock".equals( oTaskList.get(i).getType())){			
				for(i=i+1; i<oTaskList.size(); ++i){
					if("taskblock".equals( oTaskList.get(i).getType())){//后面的任务类型为章，则退出当前循环
						i--;
						break;						
					}else{
						JSONObject childtemp = new JSONObject();
						childtemp.put("id", oTaskList.get(i).getId());
						childtemp.put("name", oTaskList.get(i).getTitle());
						childtemp.put("type",  oTaskList.get(i).getType());						
						childtemp.put("process","0");					 	
						oTaskList.get(i).getJsonData(childtemp,  request);					
						for(int j=0; j<course.getCourseMemberAnswerList().size(); ++j)
						{
							CourseMemberAnswer courseMemberAnswer = course.getCourseMemberAnswerList().get(j);
							if(courseMemberAnswer.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
							{
								for(int t=0;t < courseMemberAnswer.getCourseTaskAnswerBaseList().size(); ++t)
								{
									CourseTaskAnswerBase courseTaskAnswerBase =	courseMemberAnswer.getCourseTaskAnswerBaseList().get(t);
									if(courseTaskAnswerBase.getCourseTask().getId().equals(oTaskList.get(i).getId()))
									{
										childtemp.put("process", courseTaskAnswerBase.getProcess());
										break;
									}
								}							
								break;
							}						
						}
						if(!"taskblock".equals( oTaskList.get(i).getType())){		
							if(childtemp.getString("process") == "0" && curTask == null)
							{

								if(oTaskList.get(i).canDo( CommonHelper.getNew() ))
								{
									curTask = childtemp;
								}

							}
						}

					}					
				}
			}			
		}

		if(curTask != null)
		{
			return false;
		}
		else
		{
			return true;
		}*/

	}


	public JSONObject getPreTaskInfo(HttpServletRequest request) {
			
			//返回预览对象
			
	      return	getCourseMemberTaskInfo(request);
	}
 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject copyCourseTask(HttpServletRequest request) throws CloneNotSupportedException {
		
		String taskId=request.getParameter("taskId");
		
		String courseId=request.getParameter("courseId");
		
		Course course=courseDao.findById(courseId);
		
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2207")+"");
		}
		
		CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(taskId).clone();
		
		courseTaskBase.update(request, baseDaoNoGenerics);
		
		course.getCourseTaskBaseList().add(courseTaskBase);
		
		dao.save(courseTaskBase);
		
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject saveOrUpdateExeciseTask(HttpServletRequest request) {
		
		//添加考试练习，考试练习等同于考试。不需要分数，得分率和时间
		// TODO Auto-generated method stub
		String id=request.getParameter("id");
		
		String taskId=request.getParameter("taskId");
		
		Course course=courseDao.findById(id);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		CourseTaskExamination courseTaskExamination=new CourseTaskExamination();
		boolean needConfirm=false;
		if(taskId!=null) {
			
			courseTaskExamination=(CourseTaskExamination)courseTaskBaseDao.findById(taskId);
			
			//needConfirm=courseTaskExamination.needConfirmCourseScore(course,request,"finishType","starttime","endtime");
		}else {
			courseTaskExamination.setCourseTaskType(CourseTaskType_enum.execisetask);
			course.getCourseTaskBaseList().add(courseTaskExamination);
		}
		courseTaskExamination.update(request, baseDaoNoGenerics);
		courseTaskBaseDao.saveOrUpdata(courseTaskExamination);
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
	    return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}


	/**获取远程考试实训试卷列表
	 * @param request
	 * @return
	 */
	public JSONObject getAllExamTask(HttpServletRequest request) {
		
		JSONArray jsonArray=new JSONArray();
		//使用httpclient发送webservice请求，要求返回json格式数据
		JSONObject param=new JSONObject();
		
		JSONArray resultArray=new JSONArray();
		try {
			JSONObject result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/getAllExamTask", null, false);
			if(result!=null) {
				
				resultArray=result.getJSONArray("data");
			}
		} catch (Exception e) {
			
			return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1748"));
		}
//		if(resultArray==null||resultArray.size()==0) {
//			
//			return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1749")+"");
//		}
		if(resultArray == null) {
			
			resultArray = new JSONArray();
		}
		for (Object object : resultArray) {
			
			JSONObject obj=(JSONObject)object;
			
			jsonArray.add(obj);
		}
		JSONObject data=new JSONObject();
		data.put("data", jsonArray);
		return data;
	}

	/**保存更新发布仿真实训试卷
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject saveOrUpdateSimTrainTask(HttpServletRequest request) {
		
		//添加考试练习，考试练习等同于考试。不需要分数，得分率和时间
	
		String id=request.getParameter("courseId");
		
		String taskId=request.getParameter("taskId");
		
		Course course=courseDao.findById(id);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		CourseTaskSimTrain courseTaskSimTrain=new CourseTaskSimTrain();
		JSONObject publishParam=new JSONObject();
		publishParam.put("courseid",id);
		publishParam.put("taskid",request.getParameter("paperId"));
		publishParam.put("examTime", Long.parseLong(request.getParameter("examinationTime"))*60);
		publishParam.put("passaigo", request.getParameter("passRate")!=null?request.getParameter("passRate"):60);
		
		JSONObject result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/publishExamTask", publishParam, false);
		String examId=result.getString("examid");
		boolean needConfirm=false;
		if(taskId!=null) {
			
			 //调用远程接口，修改考试
			if(result==null||result.getIntValue("error")!=0) {
				
				return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1750")+"");
			}
			
			courseTaskSimTrain=(CourseTaskSimTrain)courseTaskBaseDao.findById(taskId);
			courseTaskBaseDao.update(courseTaskSimTrain);
			
//			needConfirm=courseTaskSimTrain.needConfirmCourseScore(course,request,"finishType","starttime","endtime");
			
		}else {
			
			 //调用远程接口，发布实训考试
			 /*URL形式：
			  *	http://59.111.104.40/home/publishExamTask   
			  *	参数: {“courseid”:”XXX”, “taskid”:”taskid1”,  “examTime”:”100”, “passaigo”:”60”},
			  * 返回： {“examid”:”XXX”, “error”:”0”, “errormsg”} error ：”0” 表示成功， 非0表示失败 ，错误信息在
			  * “errormsg”字段中
			  */

			
			if(result==null||result.getIntValue("error")!=0) {
				
				return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1751")+"");
			}
			courseTaskSimTrain.setCourseTaskType(CourseTaskType_enum.simtraintask);
			course.getCourseTaskBaseList().add(courseTaskSimTrain);
			courseTaskBaseDao.save(courseTaskSimTrain);
		}
		courseTaskSimTrain.setExamId(examId);
		courseTaskSimTrain.update(request, baseDaoNoGenerics);
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
	    return OperResult.CreateResult(OperResult.Success,String.valueOf(needConfirm));
	}


	public boolean subExamScore(JSONObject param) {
		// TODO Auto-generated method stub
		try(Session session = dao.openSession())
		{
			int type=param.getIntValue("type");

			if(type == 0)//不记录练习
			{
				return true;
			}
			Transaction transaction = session.beginTransaction();
			//回调属性
			String courseId=param.getString("courseid");
			String examId=param.getString("examid");
			String userId=param.getString("userID");
			String taskId=param.getString("taskid");
			Employee user=dao.findById(session, userId,Employee.class);
			if(user==null) {
				return false;
			}
		    Course course=dao.findById(session,courseId, Course.class);
		    CourseTaskSimTrain courseTaskSimTrain=null;
			//examId为唯一标识 
		    List<CourseTaskSimTrain> courseTaskSimTrains=dao.findByHQL(session,"from CourseTaskSimTrain where id=\'"+taskId+"\'", CourseTaskSimTrain.class);
		    for (CourseTaskSimTrain cTrain : courseTaskSimTrains) {
				
		    	if(cTrain.getExamId().equals(examId)) {
		    		courseTaskSimTrain=cTrain;
		    	}
			}
		    try {
		    	CourseMemberAnswer courseMemberAnswer =	course.getAnswer(user);
		    	if(courseMemberAnswer==null) {
		    		courseMemberAnswer = new CourseMemberAnswer();
					
					courseMemberAnswer.setEmployee(user);
					
					course.getCourseMemberAnswerList().add(courseMemberAnswer);
					
					courseMemberAnswer.setCourse(course); 
					
					dao.save(session,courseMemberAnswer);
		    	}
		    	CourseSimTrainAnswer cs=(CourseSimTrainAnswer) courseMemberAnswer.getAnswerBase(taskId);
		    	 if(cs!=null) {
		    		 if(type==1) {
		    			 
		    			 cs.setProcess(100);
		    			 cs.setOverTime(new Timestamp(System.currentTimeMillis()));
		    			 cs.setDetailOperation(param.getString("result"));
		    		 }
		    		 dao.update(session,cs);
		    	 }else {
						cs=(CourseSimTrainAnswer)courseTaskSimTrain.createAnswer(this,param);
						
						cs.setType(type);
						courseMemberAnswer.getCourseTaskAnswerBaseList().add(cs);
						courseMemberAnswer.updateLastUpdateTime();
						cs.courseMemberAnswer = courseMemberAnswer;
						
						dao.save(session,cs);
		    	 }

		    	 this.updateCompleteCredit(dao.getSession(),courseMemberAnswer);
		    	 this.updateCourseReport(session,  course.getId(),user.getId(),courseMemberAnswer.getId());
			} catch (Exception e) {
				
				return false;
			}
		    
			try
			{
				
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return false;
			}
		}
		return true;
	}	
	public boolean subSimVirtualScore(JSONObject param) {
		// TODO Auto-generated method stub
		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();
			//回调属性
			String courseId=param.getString("courseid");
			String examId=param.getString("examid");
			String userId=param.getString("userID");
			
			Employee user=dao.findById(session, userId,Employee.class);
			
		    Course course=dao.findById(session,courseId, Course.class);
		    //课程结案则不进行插入操作
		    if(course.getIsClose()) {
		    	return false;
		    }
		    CourseTaskSimTrain courseTaskSimTrain=null;
			//examId为唯一标识 
		    List<CourseTaskSimTrain> courseTaskSimTrains=dao.findByHQL(session,"from CourseTaskSimTrain where examId=\'"+examId+"\'", CourseTaskSimTrain.class);
		    for (CourseTaskSimTrain cTrain : courseTaskSimTrains) {
				
		    	if(cTrain.getExamId().equals(examId)) {
		    		courseTaskSimTrain=cTrain;
		    	}
			}
		    try {
		    	CourseMemberAnswer courseMemberAnswer =	course.getAnswer(user);
		    	if(courseMemberAnswer==null) {
		    		courseMemberAnswer = new CourseMemberAnswer();
					
					courseMemberAnswer.setEmployee(user);
					
					course.getCourseMemberAnswerList().add(courseMemberAnswer);
					
					courseMemberAnswer.setCourse(course); 
					
					dao.save(session,courseMemberAnswer);
		    	}
		    	
				CourseSimTrainAnswer cs=(CourseSimTrainAnswer)courseTaskSimTrain.createAnswer( this,param);
				
				courseMemberAnswer.getCourseTaskAnswerBaseList().add(cs);
				courseMemberAnswer.updateLastUpdateTime();
				cs.courseMemberAnswer = courseMemberAnswer;
				this.updateCompleteCredit(dao.getSession(),courseMemberAnswer);
				dao.save(session,CourseSimTrainAnswer.class);
				this.updateCourseReport(session, course.getId(),user.getId(),courseMemberAnswer.getId());
			} catch (Exception e) {
				
				return false;
			}
		    
			try
			{
				
				
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return false;
			}
		}
		return true;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	/** 启动客户端应用
	 * @param request  'courseid': '1', 'examid': '7d38456946ed45a8b7e96a22e08bf004', 'userID': '123'
	 * @return
	 */
	public JSONObject startupApplication(HttpServletRequest request) {
		
		String id=request.getParameter("courseid");
		
		String examId=request.getParameter("examid");//远程考试的id
		
		String taskid=request.getParameter("taskid");
		
		String type=request.getParameter("type");
		
		JSONObject publishParam=new JSONObject();
		publishParam.put("courseid",id);
		publishParam.put("userID",GlobalInfo.getUserInfo());
		publishParam.put("taskid", taskid);
		publishParam.put("examid", examId);
		publishParam.put("type", type);
		JSONObject result=null;
		//判断进度情况
		Course course=dao.findById(id, Course.class);
		double process=course.getTaskProcess(taskid,dao.findById(GlobalInfo.getUserInfo(),Employee.class));
		
		if(process>=100&&type.equals("1")) {
			
			return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1752")+"");
		}
		try {
			result=HttpRequestUtil.httpPost(GlobalInfo.getRemoteUrl()+"/home/startupApplication", publishParam, false);
		} catch (Exception e) {
			return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1753")+""+e.getMessage());
		}
		
		
		if(result==null||result.getIntValue("error")!=0) {
			
			return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1753")+"");
		}
		
		return result;
	}
	public JSONObject uploadCousreImgFile(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			
			if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1754")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684")+"");
			}
			
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	
				return OperResult.CreateResult(OperResult.Success, filePath);

			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1755")+"");
			}
		}else{
			return OperResult.CreateResult(OperResult.Success, "");
		}
	}


	public JSONObject startupTask(HttpServletRequest request) {
		String taskId=request.getParameter("taskId");
		Course course=dao.findById(request.getParameter("courseId"), Course.class);
		CourseTaskBase courseTaskBase=dao.findById(taskId, CourseTaskBase.class);
		int process=0;
		//完成情况
		for(int j=0; j<course.getCourseMemberAnswerList().size(); ++j)
		{
			CourseMemberAnswer courseMemberAnswer = course.getCourseMemberAnswerList().get(j);
			if(!courseMemberAnswer.getValidate()) {
				continue;
			}
			if(courseMemberAnswer.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
			{
				for(CourseTaskAnswerBase courseTaskAnswerBase :	courseMemberAnswer.getCourseTaskAnswerBaseList())
				{
					
					if(courseTaskAnswerBase.getCourseTask().getId().equals(courseTaskBase.getId()))
					{
						process=courseTaskAnswerBase.getProcess();
						
						break;
					}
				}
				
				break;
			}
		}
		
		if(process>=100) {
			
			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1756")+"");
		};
		JSONObject inParam=new JSONObject();
		//调用验证接口
		boolean canStart=courseTaskBase.startupTask(inParam);
		if(!canStart) {
			return inParam;
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(readOnly = true,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querycomment(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		Course course = courseDao.findById(request.getParameter("id"));

		nTotalCount = course.getCourseTaskCommentList().size();
		List<CourseTaskComment> courseTaskComments=course.getCourseTaskCommentList();
		Comparator<CourseTaskComment> qComparator=null;

		if(request.getParameter("sidx").toString().equals("user"))
		{
			qComparator=new Comparator<CourseTaskComment>() {
				@Override
				public int compare(CourseTaskComment o1, CourseTaskComment o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
			};
		}else if(request.getParameter("sidx").toString().equals("overallRate")) {
			Function<CourseTaskComment, Double> titleFunction=CourseTaskComment::getOverallRate;
			qComparator=Comparator.comparing(titleFunction);			
		}else if(request.getParameter("sidx").toString().equals("contentRate")) {
			Function<CourseTaskComment, Double> titleFunction=CourseTaskComment::getContentRate;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("difficultyRate")) {
			Function<CourseTaskComment, Double> titleFunction=CourseTaskComment::getDifficultyRate;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("logicRate")) {
			Function<CourseTaskComment, Double> titleFunction=CourseTaskComment::getLogicRate;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("createtime")) {
			Function<CourseTaskComment, Timestamp> titleFunction=CourseTaskComment::getCreatetime;
			qComparator=Comparator.comparing(titleFunction);
		}
		String sortType=request.getParameter("sord");
		if(qComparator != null){
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}
			courseTaskComments.sort(qComparator);// 按照标题升序
		}

		// 名称查找过滤
		String otitle=request.getParameter("name");
		if ( otitle!= null&&!otitle.isEmpty()) {
			courseTaskComments = courseTaskComments.stream().filter(r -> r.getEmployee().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		nTotalCount=courseTaskComments.size();
		for (int i = nStartIndex;  (i< nStartIndex + nRowsCount) && (i < courseTaskComments.size()); ++i) {
			DataRow oRow = oTable.newRow();

			CourseTaskComment member = courseTaskComments.get(i);
			oRow.setValue("id", member.getId());
			oRow.setValue("user", member.getEmployee().getName());
			oRow.setValue("userId", member.getEmployee().getId());
			oRow.setValue("overallRate", member.getOverallRate());
			oRow.setValue("contentRate", member.getContentRate());
			oRow.setValue("difficultyRate", member.getDifficultyRate());
			oRow.setValue("logicRate", member.getLogicRate());
			oRow.setValue("createtime", member.getCreatetime().toString());
			oRow.setValue("content", member.getContent());
			oRow.setValue("isCurrentUser", member.getEmployee().getId().equals(GlobalInfo.getUserInfo()));//判断是否为当前用户，移动端做编辑处理的标识
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	/**导出课程学习统计情况表
	 * @param request
	 * @return
	 * @throws IOException 
	 */
	public ResponseEntity<byte[]> exportCourseSituationForm(HttpServletRequest request)  {

		Map<String, Object> dataMap = new HashMap<String, Object>();  
 		exportCourseReportInner(request,dataMap);
 		
		if (  request.getParameter("filetype").equals("2")) {

			
			
			List<Map<String, Object>> courseList = dataMap.get("courselist") != null ? (List<Map<String, Object>>)dataMap.get("courselist") : 	new ArrayList<Map<String, Object>>();

			 
			Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();
			if(Integer.valueOf( request.getParameter("level")) >= 1 )
				{
					List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
					dataListMap.put(0, Sheetlist );
					 for(Map<String, Object> courseIter : courseList)
					 {
						 List<Object> itemList = new ArrayList<Object>();
						 
						 itemList.add(courseIter.get("code"));
						 itemList.add(courseIter.get("name"));
						 itemList.add(courseIter.get("courseHour"));
						 itemList.add(courseIter.get("start"));
						 itemList.add(courseIter.get("end"));
						 itemList.add(courseIter.get("innumber"));
						 itemList.add(courseIter.get("studynumber"));
						 itemList.add(courseIter.get("avg"));
						 itemList.add(courseIter.get("finishnumber"));
						 itemList.add(courseIter.get("finishaigo"));
						 itemList.add(courseIter.get("studytotaltime"));
						 itemList.add(courseIter.get("avgtime"));
						 itemList.add(courseIter.get("avgprocess"));
						 itemList.add(courseIter.get("typename"));
						 itemList.add(courseIter.get("createTime"));
						 Sheetlist.add(itemList);
						 
						 
						 
					 }
				}
			
			if(Integer.valueOf( request.getParameter("level")) >= 2 )
			{
				List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
				dataListMap.put(1, Sheetlist );
				 for(Map<String, Object> courseIter : courseList)
				 { 
					List<Map<String, Object>> taskMapList = courseIter.get("tasklist") != null ? (List<Map<String, Object>>)courseIter.get("tasklist") : 	new ArrayList<Map<String, Object>>();
					  
					 List<Object> itemList = new ArrayList<Object>();
					 if(taskMapList.size() > 0) {
						 itemList.add(courseIter.get("code") +":" + courseIter.get("name"));
						 Sheetlist.add(itemList);
					 }				 
					 
					 for(Map<String, Object> Titer : taskMapList)
					 {
						itemList = new ArrayList<Object>();
						itemList.add("");
						 itemList.add(Titer.get("type"));
						 itemList.add(Titer.get("name"));
						 itemList.add(Titer.get("finishaigo"));
						 
						 itemList.add(Titer.get("starttime"));
						 itemList.add(Titer.get("endtime"));
						 Sheetlist.add(itemList);
						 
					 }
					 
				 }
			}
			if(Integer.valueOf( request.getParameter("level")) >= 3 )
			{
				List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
				dataListMap.put(2, Sheetlist );
				 for(Map<String, Object> courseIter : courseList)
				 { 
					List<Map<String, Object>> taskMapList = courseIter.get("tasklist") != null ? (List<Map<String, Object>>)courseIter.get("tasklist") : 	new ArrayList<Map<String, Object>>();

					
					 
					 for(Map<String, Object> Titer : taskMapList)
					 {
						 						 
						 List<Object> itemList = new ArrayList<Object>();
						 
						 List<Map<String, Object> > detailListMap = Titer.get("scoredetail") != null ? (List<Map<String, Object>>)Titer.get("scoredetail") : 	new ArrayList<Map<String, Object>>();
						 
						 if(detailListMap.size() > 0) {
							 itemList.add(courseIter.get("code") +":" + courseIter.get("name") +  " > " + Titer.get("name"));
							 Sheetlist.add(itemList);
						 }
						 
						
						 
						 for(Map<String, Object> Diter : detailListMap)
						 {
							 itemList = new ArrayList<Object>();
							 
							 itemList.add("");
							 itemList.add(Diter.get("name"));
							 itemList.add(Diter.get("time"));
							 
							 itemList.add(Diter.get("process"));
							 itemList.add(Diter.get("state"));
							 itemList.add(Diter.get("score"));
							 
							 if(Diter.containsKey("SignImgServerPath")  )
							 {
								 
								try {
									InputStream stream = distribute.getFileInputStream(String.valueOf(Diter.get("SignImgServerPath")));
									 itemList.add(stream);
								} catch (IOException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
								
							 }
							 Sheetlist.add(itemList);
						 }
						 
						
						 
					 }
					 
				 }
			}
			
			ServletContext servletContext = request.getServletContext();
			String templatePath = servletContext.getRealPath("/trainWeb/template/couse_learn_export_model"
					+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
			ResponseEntity<byte[]> response = null;
			try {
				response = CommonHelper.exportFile(templatePath, dataListMap, "Course_study_report.xlsx");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;
			/*
			
			List<List<Object>> list = new ArrayList<List<Object>>();
			// 1.读取课程学习情况
			List<Course> examinationDaoList = new ArrayList<Course>();

			int nTotalCount = queryCourseReport(request, examinationDaoList);

			for (int i = 0; i < examinationDaoList.size() && i < (nTotalCount); i++) {

				Course course = examinationDaoList.get(i);

				List<Object> oRow = new ArrayList<Object>();

				oRow.add(course.getName());// 根据存储的资源文件key获取
				oRow.add(course.getCourseHour());
				// oRow.add(course.getStateText());
				oRow.add(course.getStartTime() == null ? "" : course.getStartTime().toString());
				oRow.add(course.getEndTime() == null ? "" : course.getEndTime().toString());

				if (course.getCourseReportItem() != null) {

					oRow.add(course.getCourseReportItem().getInnumber());
					oRow.add(course.getCourseReportItem().getLearnNumber());

					if (course.getCourseReportItem().getInnumber() > 0) {
						oRow.add(String.format("%.1f", course.getCourseReportItem().getLearnNumber() * 100.0
								/ course.getCourseReportItem().getInnumber()));
					} else {
						oRow.add("");
					}

					oRow.add(course.getCourseReportItem().getFinishNumber());

					if (course.getCourseReportItem().getLearnNumber() > 0) {
						oRow.add(String.format("%.1f", ((course.getCourseReportItem().getFinishNumber() * 100.0
								/ course.getCourseReportItem().getLearnNumber()))));
						Integer totalUseTime = course.getCourseReportItem().getUseTime();
						oRow.add(CommonHelper.formatSeconds(totalUseTime));
						oRow.add(CommonHelper.formatSeconds(String.format("%.1f",
								(totalUseTime * 1.0 / course.getCourseReportItem().getLearnNumber()))));
						oRow.add(String.format("%.1f", (course.getCourseReportItem().getTotalprocess() * 1.0
								/ course.getCourseReportItem().getLearnNumber())));
					}

					else {
						oRow.add(0);
						oRow.add(0);
						oRow.add(0);

						oRow.add(0);

					}
				} else {
					oRow.add("");
					oRow.add("");
					oRow.add("");

					oRow.add("");
					oRow.add(0);
					oRow.add(0);
					oRow.add(0);

					oRow.add(0);
				}
				oRow.add(course.getType().getName());
				oRow.add(course.getCreateTime().toString());

				list.add(oRow);
			}

			ServletContext servletContext = request.getServletContext();
			String templatePath = servletContext.getRealPath("/trainWeb/template/couse_learn_export_model"
					+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
			ResponseEntity<byte[]> response = null;
			try {
				response = CommonHelper.exportFile(templatePath, list, "Course_study_report.xlsx");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;*/
		} 
		else {
			
				
			ResponseEntity<byte[]> response = null; 
			try {
				ServletContext servletContext = request.getServletContext();
				String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
				String xmlName="train_course_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
				String docxName="train_course_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".doc";
				String customName= "Course_study_report.doc";
				response = CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,false,null, getDistributionBase(),false);  

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;
		}
	 
	}
	public void exportCourseReportInner(HttpServletRequest request ,Map<String, Object> dataMap ) 
	 {
		 
		 int signIndex=0;
		 List<Map<String, Object>> images = new ArrayList<Map<String, Object>>();
			// 1.读取课程学习情况
			List<Course> courseList = new ArrayList<Course>();

			int nTotalCount = queryCourseReport(request, courseList);
			
			List<Map<String, Object>> courseMapList = new ArrayList<Map<String, Object>>();//培训计划表
			dataMap.put("courselist",  courseMapList);
			dataMap.put("allsign",images);
			
			for(Course course : courseList)
			{
				Map<String, Object> courseMap = new HashMap<String, Object>();
				courseMapList.add(courseMap);
				courseMap.put("createTime", course.getCreateTime().toString());
				courseMap.put("courseHour", course.getCourseHour());
				courseMap.put("name", course.getName());
				courseMap.put("code", course.getCode());
				courseMap.put("start", course.getStartTime() == null ? "" : course.getStartTime().toString());
				courseMap.put("end", course.getEndTime() == null ? "" : course.getEndTime().toString());
				if (course.getCourseReportItem() != null) {
				courseMap.put("innumber", course.getCourseReportItem().getInnumber());
				courseMap.put("studynumber", course.getCourseReportItem().getLearnNumber());
				}
				
				courseMap.put("typename", course.getType().getName());
				
				if (course.getCourseReportItem() != null && course.getCourseReportItem().getInnumber() > 0) {
		 
					
					courseMap.put("avg", String.format("%.1f", course.getCourseReportItem().getLearnNumber() * 100.0
							/ course.getCourseReportItem().getInnumber()));
				 
					courseMap.put("finishnumber", course.getCourseReportItem().getFinishNumber());
					
					if (course.getCourseReportItem().getLearnNumber() > 0) {
						courseMap.put("finishaigo", String.format("%.1f", ((course.getCourseReportItem().getFinishNumber() * 100.0
								/ course.getCourseReportItem().getLearnNumber()))));
						Integer totalUseTime = course.getCourseReportItem().getUseTime();
						courseMap.put("studytotaltime", CommonHelper.formatSeconds(totalUseTime));
						courseMap.put("avgtime",CommonHelper.formatSeconds(String.format("%.1f",
								(totalUseTime * 1.0 / course.getCourseReportItem().getLearnNumber()))));
						courseMap.put("avgprocess", String.format("%.1f", (course.getCourseReportItem().getTotalprocess() * 1.0
								/ course.getCourseReportItem().getLearnNumber())));
					}
					
					
				} else {
					 
				}
				
				
				if(request.getParameter("level").equals("1"))
				{
					continue;
				}
				List<Map<String, Object>> taskMapList = new ArrayList<Map<String, Object>>();//培训计划表
				
				
				courseMap.put("tasklist", taskMapList);
				
				List<CourseTaskBase> courseTaskBases=course.getCourseTaskBaseList();
				int index = 0;
				int taskCount=courseTaskBases.size();
				
				int empCount=0;
				if(course.isPart() && course.getOwnerTrainClass() != null) {
					empCount=course.getOwnerTrainClass().getEmployeeMemberList(dao,true).size();
				}else {
					empCount=course.getEmployeeMemberList(dao,true).size();	 
				}
				for (int i=0;i< courseTaskBases.size();i++) {
					CourseTaskBase courseTaskBase=courseTaskBases.get(i);
					
					if(courseTaskBase.getType().equals("taskblock")) {
					 
						continue;
					}
					
					
					int process=0;
					int courseAnswerCount=0;
					List<CourseMemberAnswer> courseMemberAnswers=course.getCourseMemberAnswerList();
					for (CourseMemberAnswer courseMemberAnswer  : courseMemberAnswers) {
						
						Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();
						
						for (CourseTaskAnswerBase a_base : courseTaskAnswerBases) {
							
							if(a_base.getCourseTask().equals(courseTaskBase)){
								process+=a_base.getProcess();
								courseAnswerCount++;
							}
						}
					}
					
					Map<String, Object> taskItemMap = new HashMap<String, Object>();
					taskMapList.add(taskItemMap);
				  //只添加分页需要的数据
						 

					 taskItemMap.put("type", courseTaskBase.getTypeText());
					 taskItemMap.put("name", courseTaskBase.getTitle());
				 
					try {
						taskItemMap.put("starttime", courseTaskBase.getStartTime() != null ? CommonHelper.formatTimestamp(  courseTaskBase.getStartTime(), "yyyy-MM-dd"):"" );
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					try {
						taskItemMap.put("endtime", courseTaskBase.getEndTime() != null ?  CommonHelper.formatTimestamp(  courseTaskBase.getEndTime(), "yyyy-MM-dd"):"" );
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					taskItemMap.put("finishaigo", empCount!=0?process/empCount>100?100:process/empCount:0);
					 
					
					
					if(request.getParameter("level").equals("2"))
					{
						continue;
					}
					
					
					
					List<Map<String, Object> > scoredetailListMap = new 	ArrayList<Map<String, Object> > ();
					
					List<Map<String, Object> > normaldetailListMap = new 	ArrayList<Map<String, Object> > ();
					
					
					List<Employee> employeeList = course.getEmployeeMemberList(dao,true);
					
					for (int j=0 ;  j<employeeList.size() ;j++) {  

						   Employee courseMember= employeeList.get(j);

							List<CourseMemberAnswer> courseMemberAnswerLists=course.getCourseMemberAnswerList().stream().filter(
									c->c.getEmployee().getId().equals(courseMember.getId())).collect(Collectors.toList());

							   Map<String, Object> taskdetailMap = new HashMap<String, Object>();
								
							  boolean hasfinished = false;
							for (CourseMemberAnswer cMmAnswer : courseMemberAnswerLists) {

								Set<CourseTaskAnswerBase> courseTaskAnswerBases=cMmAnswer.getCourseTaskAnswerBaseList();

								for (CourseTaskAnswerBase courseTaskAnswerBase : courseTaskAnswerBases) {
									
									if(courseTaskAnswerBase.getCourseTask().equals(courseTaskBase)) {
										process=courseTaskAnswerBase.getProcess();
										if(process==100) {
											hasfinished = true;
											 
										}

										
										CourseTaskBase courseTaskBaseTemp=courseTaskAnswerBase.getCourseTask();
									    
									  
									    
									    
									    
									    //如果为考试对象返回考试报告id
									    if(courseTaskBaseTemp.getType().equals("examinationtask") ) {
									    	
									    	JSONObject ret = ((CourseExaminationAnswer)courseTaskAnswerBase).getScore() ;
									    	if(ret != null)
									    	{
									    		taskdetailMap.put("score", ret.getString("score"));
									    	}
									    	
									    	/*List<ExaminationReport> examinationReports=((CourseExaminationAnswer)courseTaskAnswerBase).getExaminationReportList();
									    	
									    	
									    	
									    	if(examinationReports.size() > 0)
									    	{
										    	if(!examinationReports.get(examinationReports.size()-1).getMarkingState()) {
										    		
										    		taskdetailMap.put("hasMark", "否");
										    	}else {
													
										    		taskdetailMap.put("hasMark", "是");
										    		taskdetailMap.put("score", examinationReports.get(examinationReports.size()-1).getCurrentScore());
										    		 
												}
									    	}
									    	else
									    	{
									    		taskdetailMap.put("hasMark", "否");
									    		 
									    	}*/
									    	scoredetailListMap.add(taskdetailMap);
									    	
									    }
									    else if( courseTaskBaseTemp.getType().equals("execisetask")) {
									    	
									    	JSONObject ret = ((CourseExaminationAnswer)courseTaskAnswerBase).getExercisScore();
									    	if(ret != null)
									    	{
									    		taskdetailMap.put("score", ret.getString("score"));
									    	}
									    	/*
									    	List<ExaminationReport> examinationReports=((CourseExaminationAnswer)courseTaskAnswerBase).getExercisReportList();
									    	
									    	if(examinationReports.size() > 0)
									    	{
									    	if(!examinationReports.get(examinationReports.size()-1).getMarkingState()) {
									    		
									    		taskdetailMap.put("hasMark", "否");
									    	}else {
									    		taskdetailMap.put("hasMark", "是");
									    		taskdetailMap.put("score", examinationReports.get(examinationReports.size()-1).getCurrentScore());
										    	
											}
									    	}
									    	else
									    	{
									    		taskdetailMap.put("hasMark", "否");
									    	}*/
									    	scoredetailListMap.add(taskdetailMap);
									    	
									    }
									    else if(courseTaskBase.getType().equals(CourseTaskType_enum.offlinetask.toString()   ))
										  {
											  CourseOfflineAnswer courseOfflineAnswer = (CourseOfflineAnswer)courseTaskAnswerBase;
											  taskdetailMap.put("score", courseOfflineAnswer.getOfflineScore());
											  scoredetailListMap.add(taskdetailMap);
										  }
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.virtualtask.toString()   ))
										  {
											  CourseVirtualAnswer courseOfflineAnswer = (CourseVirtualAnswer)courseTaskAnswerBase;
											  taskdetailMap.put("score", courseOfflineAnswer.getCurrentScore());
											  scoredetailListMap.add(taskdetailMap);
										  }
										  else if(courseTaskBase.getType().equals(CourseTaskType_enum.simtraintask.toString()   ))
										  {
											  CourseSimTrainAnswer courseOfflineAnswer = (CourseSimTrainAnswer)courseTaskAnswerBase;
											  taskdetailMap.put("score", courseOfflineAnswer.getCurrentScore());
											  scoredetailListMap.add(taskdetailMap);
										  }
									    else if(courseTaskBaseTemp.getType().equals("Questionnairetask")) {
									    	CourseTaskQuestionnaire courseTaskQuestionnaire = dao.findById(courseTaskBaseTemp.getId(), CourseTaskQuestionnaire.class);
									    	taskdetailMap.put("state", LangHelper.getMessage("auto_1097"));

									    	normaldetailListMap.add(taskdetailMap);
									    }  
									    else
									    {
									    	Double score = courseTaskBaseTemp.getMemberTaskScore(cMmAnswer);
									    	
									    	if(score != null)
									    	{
									    		 taskdetailMap.put("score", score);
									    	}
									    	normaldetailListMap.add(taskdetailMap);
									    }
								 
										taskdetailMap.put("process",courseTaskAnswerBase.getProcess()); 
										taskdetailMap.put("state",courseTaskAnswerBase.getProcess()==100?LangHelper.getMessage("4000_38"):LangHelper.getMessage("4000_39"));
										taskdetailMap.put("time", (courseTaskAnswerBase.getUseTime() ));
										taskdetailMap.put("name", courseMember.getName() );
										
										if(courseTaskAnswerBase.getSignImgServerPath() != null)
										{
											String abPath="";
											try {
												abPath = DistributionBaseMgr.getAbsolutePath(courseTaskAnswerBase.getSignImgServerPath());
											} catch (IOException e) {
												// TODO Auto-generated catch block
												e.printStackTrace();
											}
											if(!abPath.isEmpty()){//判断文件是否存在
												
												taskdetailMap.put("SignImgServerPath", courseTaskAnswerBase.getSignImgServerPath());
												
												
												Map<String, Object> mapSign = new HashMap<String, Object>();  
												
												
												mapSign.put("key", "img_"+(signIndex));
												mapSign.put("val", CommonHelper.getImageBase64Str(abPath));
												
												images.add(mapSign);
												taskdetailMap.put("signimg","img_"+(signIndex));
												signIndex++;
											}
										}
										
										 
										 
									}
								}
							}
							
							if(hasfinished)
							{
								taskdetailMap.put("state", LangHelper.getMessage("4000_38"));
							}
							else
							{
								taskdetailMap.put("name", courseMember.getName() );
								taskdetailMap.put("state", LangHelper.getMessage("4000_39"));
								taskdetailMap.put("process",0); 
								if(courseTaskBase.getType().equals(CourseTaskType_enum.examinationtask.toString()  )||
										courseTaskBase.getType().equals(CourseTaskType_enum.execisetask.toString()  )||
										courseTaskBase.getType().equals(CourseTaskType_enum.offlinetask.toString())
												||
												courseTaskBase.getType().equals(CourseTaskType_enum.virtualtask.toString())
														||
														courseTaskBase.getType().equals(CourseTaskType_enum.simtraintask.toString())
															
														
														 
										
										)
								{
									
									scoredetailListMap.add(taskdetailMap);
								}
								else
								{
									normaldetailListMap.add(taskdetailMap);
								}
									
							}
								
							 
					}
					
					
					
					
					
					
					
				 	//获取任务对象
					  
					
					
					
					if(normaldetailListMap.size() > 0)
					{
					taskItemMap.put("scoredetail",normaldetailListMap);
					}
					if(scoredetailListMap.size() > 0)
					{
					taskItemMap.put("scoredetail",scoredetailListMap);
					}
					
					
					
				 
					index++;
				}
			}
			
			
		}
	@Autowired
	private	DistributionBase distributionBase;
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	/**返回全部课程及其半实物仿真任务
	 * @return
	 */
	public JSONObject getAllTask() {
		JSONObject backJson=new JSONObject();
		JSONArray backArray=new JSONArray();
		
		List<Course> courses=courseDao.findByHQL("from Course");
		for (Course course : courses) {
		
			//已结案则不返回给外部服务器
			if(course.getIsClose()) {
				continue;
			}
			JSONObject courseJson=new JSONObject();
			JSONArray  taskJsonArray=new JSONArray();
			courseJson.put("course_id", course.getId());
			courseJson.put("name", course.getName());
			//过滤半实物仿真课程任务
			if(course.getCourseTaskBaseList()==null) {
				continue;
			}
			List<CourseTaskBase> courseTaskVirtuals=course.getCourseTaskBaseList().stream().filter(x->x.getCourseTaskType()!=null&&x.getCourseTaskType().equals(CourseTaskType_enum.virtualtask)).collect(Collectors.toList());
			
			for (CourseTaskBase courseTaskBase  : courseTaskVirtuals) {
				
				CourseTaskVirtual courseTaskVirtual=(CourseTaskVirtual)courseTaskBase;
				
				JSONObject taskjson=new JSONObject();
				
				taskjson.put("task_id", courseTaskVirtual.getId());
				
				taskjson.put("name", courseTaskVirtual.getTitle());
				
				taskJsonArray.add(taskjson);
			}
			courseJson.put("tasks", taskJsonArray);
			backArray.add(courseJson);
		}
		backJson.put("data", backArray);
		
		return backJson;
	}

	
	public JSONObject putTaskScore(JSONObject params) {
		JSONObject errorJson=new JSONObject();
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();


				JSONObject courseVitual=(JSONObject)params;
				CourseTaskVirtual courseTaskVirtual=dao.findById(oSession,courseVitual.getString("task_id"),CourseTaskVirtual.class);
				
				Course course=courseTaskVirtual.getOwner();
				Employee user=dao.findById(oSession,courseVitual.getString("user_id"),Employee.class);
				//如果不存在employee
				if(!course.hasMember(user)) {
					
					CourseMember oMember = new CourseMember();
					oMember.setEmployee(user);

					dao.save(oSession,oMember);
					course.getCourseMemberAllList().add(oMember);
					oMember.setOwner(course);
					dao.update(oSession,course);
				}
				
		    	CourseMemberAnswer courseMemberAnswer =	course.getAnswer(user);
		    	if(courseMemberAnswer==null) {
		    		courseMemberAnswer = new CourseMemberAnswer();
					
					courseMemberAnswer.setEmployee(user);
					
					course.getCourseMemberAnswerList().add(courseMemberAnswer);
					
					courseMemberAnswer.setCourse(course); 
					
					dao.save(oSession,courseMemberAnswer);
		    	}
		    	
				CourseVirtualAnswer cs=(CourseVirtualAnswer)courseTaskVirtual.createAnswer( this,courseVitual);
				
				courseMemberAnswer.getCourseTaskAnswerBaseList().add(cs);
				courseMemberAnswer.updateLastUpdateTime();
				cs.courseMemberAnswer = courseMemberAnswer;
				
				dao.save(oSession,cs);
				
				CourseTaskAnswerBase courseTaskAnswer =courseMemberAnswer.getAnswerBase(courseTaskVirtual.getId());
				//更新与保存
				if(courseTaskAnswer!=null) {
					((CourseVirtualAnswer)courseTaskAnswer).setCurrentScore(courseVitual.getDoubleValue("score"));
					dao.update(oSession,courseTaskAnswer);
				}else {
					try {
						CourseVirtualAnswer virtualAnswer=new CourseVirtualAnswer();
						
						virtualAnswer.setId(UUID.randomUUID().toString());
						//线下任务评分即等于提交，完成进度为100
						virtualAnswer.setCurrentScore(courseVitual.getDoubleValue("score"));
						virtualAnswer.setProcess(100);
						virtualAnswer.setCourseTask(courseTaskVirtual);
						
						courseMemberAnswer.getCourseTaskAnswerBaseList().add(courseTaskAnswer);
						courseMemberAnswer.updateLastUpdateTime();
						virtualAnswer.courseMemberAnswer = courseMemberAnswer;
						
						dao.save(oSession,courseTaskAnswer);
					} catch (Exception e) {
						transaction.rollback();
						errorJson.put("error", e.getMessage());
						return errorJson;
					}

				}
				this.updateCompleteCredit(dao.getSession(),courseMemberAnswer);
				this.updateCourseReport(dao.getSession(), course.getId(), user.getId(), courseMemberAnswer.getId());
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				errorJson.put("error", ep.getMessage());
				return errorJson;
			}
		} catch (Exception ep) {
			errorJson.put("error", ep.getMessage());
			return errorJson;
		}
		errorJson.put("error", "0");
		return errorJson;
	}


	public JSONObject queryCourseQuestionnaireData(HttpServletRequest request) {
		// TODO Auto-generated method stub
			int nTotalCount = 0;
			DataTable oTable = TableHelper.CreateTable(request);
			int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
					* Integer.parseInt(request.getParameter("rows"));
			int nRowsCount = Integer.parseInt(request.getParameter("rows"));
			Questionnaire questionnaire = dao.findById(request.getParameter("id"), Questionnaire.class);
			
			
		
			List<String> filterList = new  ArrayList<String>();
			
			filterList.add("Q.owner.id=\'"+ request.getParameter("id") +"\'");
			if(request.getParameter("name") != null && !request.getParameter("name").isEmpty())
			{
				 
				filterList.add("Q.emp.name like \'%"+ request.getParameter("name") +"%\'");	
			}
				
			String strOrd = "";
			
			if(request.getParameter("sidx").equals("code"))
			{
				strOrd = " order by Q.emp.code " + request.getParameter("sord");
			}
			if(request.getParameter("sidx").equals("name"))
			{
				strOrd = " order by Q.emp.name " + request.getParameter("sord");
			}
			
			List<CourseTaskQuestionnaireAnswer> list =	dao.findByHQL("from CourseTaskQuestionnaireAnswer as Q " + TableHelper.buildfilter(filterList, true) + strOrd, CourseTaskQuestionnaireAnswer.class, nStartIndex, nRowsCount);
			
			nTotalCount = Integer.valueOf(dao.findCountByHQL("select count(*) from CourseTaskQuestionnaireAnswer as Q " + TableHelper.buildfilter(filterList, true)).toString());
			
				
			for(int i=0; i<list.size(); ++i)
			{
				DataRow row = oTable.newRow();
				
				oTable.addRow(row);
				//row.setValue("id", list.get(i).getEmployee().getId());
				
				if(questionnaire.getIsAnonymous())
				{
					row.setValue("name", "********");
					row.setValue("code", "********");
				}
				else
				{
				row.setValue("name", list.get(i).getEmp().getName());
				row.setValue("code", list.get(i).getEmp().getCode());
				}
				for(int j=0; j<list.get(i).getAnswerList().size(); ++j)
				{
					row.setValue(list.get(i).getAnswerList().get(j).getQuestion().getId(), list.get(i).getAnswerList().get(j).getAnswerText());	
				}
				
			}
				
			return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryCourse_ReportDetail(HttpServletRequest request) {
		String taskId=request.getParameter("taskId");
		
		CourseTaskExamination courseTaskExamination=dao.findById(taskId, CourseTaskExamination.class);
		
		Course course=courseTaskExamination.getOwner();
		
		CourseMemberAnswer courseMemberAnswer=course.getAnswer(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
		
		ExaminationReport examinationReport=null;
		if(courseMemberAnswer!=null) {
			CourseTaskAnswerBase cAnswer=null;
			for (CourseTaskAnswerBase c :courseMemberAnswer.getCourseTaskAnswerBaseList()) {
				
				if(c.getCourseTask().equals(courseTaskExamination)) {
					cAnswer=c;
					break;
				}
			}
			//查询报告状态
			if(cAnswer!=null) {
				
				List<ExaminationReport> cReports=((CourseExaminationAnswer)cAnswer).getExaminationReportList();
				//获取详细报告列表
				for (int i = cReports.size(); i > 0; i--) {
					
					ExaminationReport ep=cReports.get(i-1);
					
					if(ep.getMarkingState()&&ep.getReportType().equals(Report_type.EXAMINATION)) {
						
						//返回报告id
						examinationReport=ep;
						break;
					}
					
				}
			}else {
				
				return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1757")+"");
			}

		}
		if(examinationReport!=null) {
			return OperResult.onlyCreateResult(OperResult.Success,examinationReport.getId());
		}else {
			return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1758")+"");
		}
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectOtherScore(HttpServletRequest request) {
		
		JSONObject os=otherScoreDataCommon(request);
		
		JSONArray osArray=os.getJSONArray("rows");
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		
		for (int i = 0; i < osArray.size(); i++) {
			
			JSONObject rowJSON=osArray.getJSONObject(i);
			
			DataRow row = oTable.newRow();
			
			row.setValue("id", rowJSON.get("id"));
			
			row.setValue("no", rowJSON.get("no"));
			
			row.setValue("name", rowJSON.get("name"));
			
			row.setValue("overTime", rowJSON.get("overTime"));
			
			row.setValue("score", rowJSON.get("score"));
			
			row.setValue("detail", rowJSON.get("detail"));
			
			oTable.addRow(row);
		}
		return TableHelper.createJsonFromTable(request, oTable, osArray.size());
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportOtherScoreForm(HttpServletRequest request) throws IOException {
		
		List<List<Object>> list = new ArrayList<List<Object>>();
		
		JSONObject os=otherScoreDataCommon(request);
		
		JSONArray osArray=os.getJSONArray("rows");
		
		for (int i = 0; i < osArray.size(); i++) {
			
			List<Object> row=new ArrayList<Object>();
			
			JSONObject aJson=osArray.getJSONObject(i);
			
			row.add(aJson.get("no"));
			
			row.add(aJson.get("name"));
			
			row.add(aJson.get("overTime"));
			
			row.add(aJson.get("score"));
			
			row.add(aJson.get("detail"));
			
			list.add(row);
		}
		
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/other_score_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "score.xlsx");
		return response;
	}

	public JSONObject otherScoreDataCommon(HttpServletRequest request) {
		JSONObject returnJSON=new JSONObject();
		JSONArray returnArray=new JSONArray();
		String taskId=request.getParameter("taskId");
		String type=request.getParameter("type");
		String courseId=request.getParameter("id");
		Course course=dao.findById(courseId, Course.class);
		List<Employee> employees=course.getEmployeeMemberList(dao,true);
		//分页

		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;
		if(request.getParameter("page")!=null) {
			nRowsCount = Integer.parseInt(request.getParameter("rows"));
			nStartIndex =((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
		}
		//过滤
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			employees=employees.stream().filter(x->x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
		}
		for (int i = 0; i < employees.size(); i++) {
			
			JSONObject rowJson=new JSONObject();
			Employee employee=employees.get(i);
			
			CourseMemberAnswer cAnswer = course.getAnswer(employee);
			if(cAnswer == null)
			{
				continue;
			}
			CourseTaskAnswerBase answer=cAnswer.getAnswerBase(taskId);
			if(answer==null) {
				continue;
			}
			Double score=0d;
			String detail="";
			//搜索
			if(type.equals(CourseTaskType_enum.simtraintask.toString())) {
				
				CourseSimTrainAnswer simAnswer=(CourseSimTrainAnswer)answer;
				if(simAnswer.getType()==0) {
					continue;
				}
				//查找回答集合
				score=simAnswer.getCurrentScore();
				detail=simAnswer.getDetailOperation();
				
			}else if(type.equals(CourseTaskType_enum.virtualtask.toString())) {
				
				CourseVirtualAnswer vitulAnswer=(CourseVirtualAnswer)answer;
				//查找回答集合
				score=vitulAnswer.getCurrentScore();
			}
			
			rowJson.put("id",employee.getId());
			rowJson.put("no",i+1);
			rowJson.put("name",employee.getName());
			rowJson.put("overTime",answer.getOverTime().toString());
			rowJson.put("score",score);
			rowJson.put("detail",detail);
			returnArray.add(rowJson);
			
		}
		//排序
		//排序 默认根据时间排序
		Comparator<Object> qComparator=null;
		if(request.getParameter("sidx").equals("score")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getDouble("score").compareTo(((JSONObject)o2).getDouble("score"));
				}
			};
		}else if(request.getParameter("sidx").equals("no")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getInteger("no").compareTo(((JSONObject)o2).getInteger("no"));
				}
			};
		}else if(request.getParameter("sidx").equals("name")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getString("name").compareTo(((JSONObject)o2).getString("name"));
				}
			};
		}

		String sortType=request.getParameter("sord");
		if(qComparator != null){
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}
			returnArray.sort(qComparator);
		}
		
		JSONArray rePageArray=new JSONArray();
		for (int j = nStartIndex; j < returnArray.size()&&j<nStartIndex+nRowsCount; j++) {
			
			rePageArray.add(returnArray.get(j));
		}
		
		returnJSON.put("rows", rePageArray);
		return returnJSON;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryExamTaskCheckPermission(HttpServletRequest request) {
		
		ExaminationReport eReport=dao.findById(request.getParameter("id"), ExaminationReport.class);
		
		JSONObject data=new JSONObject();
		
		data.put("canlookanswer", ((CourseTaskExamination)eReport.getCourseExaminationAnswer().getCourseTask()).getCanlookanswer()?"1":"0");
		
		data.put("canlookscore", ((CourseTaskExamination)eReport.getCourseExaminationAnswer().getCourseTask()).getCanlookscore()?"1":"0");
		
		return data;
	}

	@Autowired
	private RedisStringUtil redisStringUtil;
		
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject changeCourseToTemplte(HttpServletRequest request) throws Exception {
		// TODO Auto-generated method stub
		JSONArray ids =  JSONArray.parseArray(request.getParameter("ids").toString());
		if(ids != null){
			for (int i = 0; i < ids.size(); ++i) {
			
				Course course = dao.findById(ids.getString(i), Course.class);
				Boolean isCopy=false;
				Course c_course=course.copy(dao.getSession(),dao, isCopy);
				
				for(CourseTaskBase courseTaskbase : c_course.getCourseTaskBaseList())
				{
					courseTaskbase.setStartTime(null);
					courseTaskbase.setEndTime (null);
				}
				c_course.setTrainPlan(null);
				//c_course.setPart(true);
				c_course.setIsClose(false);
				c_course.setIsTemplate(true);
				c_course.setStartTime(null);
				c_course.setEndTime(null);
				c_course.setState(TrainState.nopublish);
				 
				c_course.setLecturerList(new ArrayList<Lecturer>());
				dao.save(c_course);
				
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
		
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryCourseTeachers(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String courseId=request.getParameter("courseId");
		Course course=dao.findById(courseId, Course.class);
		JSONArray dataArray=new JSONArray();
		
		List<Lecturer> teachers=course.getLecturerList();
		for (Lecturer lecturer : teachers) {
			JSONObject lec=new JSONObject();
			lec.put("id", lecturer.getId());
			lec.put("name",lecturer.getName());
			lec.put("classTime",0);
			lec.put("teacherTime","");
			dataArray.add(lec);
		}
		JSONObject data=new JSONObject();
		data.put("course", courseId);
		data.put("teachers",dataArray);
		return data;
	}
	
	
	//查询课程任务中的问答
	@Transactional(readOnly = true ,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTaskQuestions(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		CourseTaskBase  courseTask = 	courseTaskBaseDao.findByHql("from CourseTaskBase as C where C.id=\'"+  request.getParameter("taskId")+"\'");
		JSONArray ary =new JSONArray();
		if(courseTask != null){
			JSONObject ret = new JSONObject();  	
			ret.put("readField", request.getParameter("readField"));
			courseTask.getJsonData(ret, request);
			ary = (JSONArray) ret.get("questions");
			nTotalCount=ary.size();
		}
		

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < ary.size(); ++i) {
			DataRow oRow = oTable.newRow();

			JSONObject member = (JSONObject) ary.get(i);

			oRow.setValue("id", member.getString("id"));
			oRow.setValue("title", member.getString("title"));
			oRow.setValue("content", member.getString("content"));
			oRow.setValue("creater", member.getString("creater"));
			oRow.setValue("createrId", member.getString("createrId"));
			oRow.setValue("createtime",member.getString("createtime"));
			oRow.setValue("skipCount",  member.getInteger("skipCount"));
			oRow.setValue("answerCount", member.getInteger("answerCount"));
			oRow.setValue("answers", member.getJSONArray("answers"));
			oRow.setValue("answersLastestIndex", member.getInteger("answersLastestIndex"));
			oRow.setValue("editable", member.getBoolean("editable"));

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	
	//查询课程任务中的笔记 
	@Transactional(readOnly = true ,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTaskMarks(HttpServletRequest request) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		CourseTaskBase  courseTask = 	courseTaskBaseDao.findByHql("from CourseTaskBase as C where C.id=\'"+  request.getParameter("taskId")+"\'");
		JSONArray ary =new JSONArray();
		if(courseTask != null){
			JSONObject ret = new JSONObject();  	
			ret.put("readField", request.getParameter("readField"));
			courseTask.getJsonData(ret, request);
			ary = (JSONArray) ret.get("marks");
			nTotalCount=ary.size();
		}


		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < ary.size(); ++i) {
			DataRow oRow = oTable.newRow();
			JSONObject member = (JSONObject) ary.get(i);			
			oRow.setValue("id", member.getString("id"));
			oRow.setValue("title", member.getString("title"));
			oRow.setValue("content", member.getString("content"));
			oRow.setValue("creater", member.getString("creater"));
			oRow.setValue("createrId", member.getString("createrId"));
			oRow.setValue("createtime",member.getString("createtime"));
			oRow.setValue("editable", member.getBoolean("editable"));
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
 

	@Autowired
	private RedisTemplate<String, String> redisTemplate;
	public RedisTemplate<String, String> getRedisTemplate() {
		return redisTemplate;
	}


	public void setRedisTemplate(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}
 

	public DistributionBase getDistributionBase() {
		return distributionBase;
	}


	public void setDistributionBase(DistributionBase distributionBase) {
		this.distributionBase = distributionBase;
	}
 


	public JSONObject exportCourseSituationFormPDF(HttpServletRequest request) {
		
		Map<String, Object> dataMap = new HashMap<String, Object>();  
 		exportCourseReportInner(request,dataMap);
			
		ResponseEntity<byte[]> response = null; 
				
		JSONObject pdfFilePath=new JSONObject();
		try {
			ServletContext servletContext = request.getServletContext();
			String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
			String xmlName="train_course_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="train_course_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".doc";
			String customName= "Course_study_report.doc";

			String pdfFile =  "/TableExportTemp/" + UUID.randomUUID().toString()+".pdf";
			CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,true ,pdfFile, distributionBase,false);  
			pdfFilePath.put("pdfFile",distributionBase.fileUrl(pdfFile));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return OperResult.onlyCreateResult(OperResult.Success,pdfFilePath);
		
		
	}
	//查询课程任务列表
	@Transactional(readOnly = true ,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selCourseTasks(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		Course course=dao.findById(request.getParameter("id"), Course.class);
		//过滤出可关联的任务
		Set<CourseTaskBase> tasks=course.getCourseTaskBaseList().stream().filter(
				x->x.getCourseTaskType()==CourseTaskType_enum.scormtask
					||x.getCourseTaskType()==CourseTaskType_enum.videotask
					||x.getCourseTaskType()==CourseTaskType_enum.wordtask
					).collect(Collectors.toSet());
		int total = tasks.size();
		JSONArray taskArray=new JSONArray();
		int index = 0;
		for (CourseTaskBase ct : tasks) {
			if (index >= startIndex && index < startIndex + rows) {
				JSONObject _data=new JSONObject();
				_data.put("id", ct.getId());
				_data.put("name", ct.getTitle());
				_data.put("type", ct.getTypeText());
				_data.put("ref", ct.getRefTask()!=null?ct.getRefTask().getTitle():"");
				taskArray.add(_data);
			} else if (index > startIndex + rows) {
				break;
			}
			index++;
		}
		resultObj.put("records", total);
		resultObj.put("total", total / rows + 1);
		resultObj.put("data", taskArray);

		return resultObj;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject autoNormalization(HttpServletRequest request) {
		
		Course course=dao.findById(request.getParameter("id"), Course.class);
		
		course.autoNormalization();
		
		dao.saveOrUpdate(course);
		
		this.updateCourseReport(courseDao.getSession(),course.getId(),null,null);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	public JSONObject queryLectureComments(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		String typeFilter=request.getParameter("type");
		
		 
		String nameFilter=request.getParameter("name");
		
		
		Course course = courseDao.findById(request.getParameter("id"));
		
		nTotalCount = course.getCourseTaskBaseList().size();		
		List<CourseTaskBase> courseBases=course.getCourseTaskBaseList().stream().
					filter(c->( !c.getType().equals("taskblock") )&&(nameFilter==null||c.getTitle().contains(nameFilter))&&					 
							
							(
							(c.getType()!=CourseTaskType_enum.execisetask.toString()&&c.getType()!=CourseTaskType_enum.examinationtask.toString()&&c.getType()!=CourseTaskType_enum.offlinetask.toString())
							||
							(c.getType()==CourseTaskType_enum.examinationtask.toString() && c.getRefTask() == null)
							||
							(c.getType()==CourseTaskType_enum.offlinetask.toString() && c.getRefTask() == null)
							)						
							&&(c != null) && (StringUtils.isBlank(typeFilter) || typeFilter.equals("0") || c.getType().equals(typeFilter))).collect(Collectors.toList());
		nTotalCount=courseBases.size();
		
 		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < courseBases.size(); ++i) {
			DataRow oRow = oTable.newRow();
 			CourseTaskBase CourseTask =  courseBases.get(i);

			if (CourseTask == null) {
				continue;
			}
			oRow.setValue("id", CourseTask.getId());
			oRow.setValue("no", i + 1);

 			oRow.setValue("type", CourseTask.getType());
			oRow.setValue("typetext",  LangHelper.getMessage( CourseTask.getType()));
			oRow.setValue("name", CourseTask.getTitle());
			
			oRow.setValue("oper", CourseTask.getUpdateParam());
			
			oRow.setValue("mustdo", CourseTask.getMustDone());
			
			oRow.setValue("weight", CourseTask.getWeight());
			
			oRow.setValue("profile", CourseTask.getProfile());
			
			oRow.setValue("trainRequire", CourseTask.getTrainReuirements());
			
			if(CourseTask.getFinishtype() == 1)
			{
				oRow.setValue("finishType",""+LangHelper.getMessage("auto_1731")+"");  
			}
			else
			{
				oRow.setValue("finishType",""+LangHelper.getMessage("auto_1732")+"");
				try {
					oRow.setValue("startTime",   CourseTask.getStartTime() == null?"":  CommonHelper.formatTimestamp( CourseTask.getStartTime(), "yyyy-MM-dd") );
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				try {
					oRow.setValue("endTime",   CourseTask.getEndTime() == null?"": CommonHelper.formatTimestamp( CourseTask.getEndTime(), "yyyy-MM-dd") );
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			
			oRow.setValue("commentNums",  CourseTask.getCourseLectureCommentList() != null ? CourseTask.getCourseLectureCommentList().size() : 0);
		
 			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditLecComment(HttpServletRequest request) {

		CourseTaskBase courseTaskBase = courseTaskBaseDao.findById(request.getParameter("taskid"));
 		CourseLectureComment courseLectureComment=null ;
		if (request.getParameter("ctid") != null) {//编辑课程
			courseLectureComment =dao.findById(request.getParameter("ctid"),CourseLectureComment.class);
			
			if(courseLectureComment.getEmployee() != null && !courseLectureComment.getEmployee().getId().equals(GlobalInfo.getUserInfo())){
				return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0272"));
			}
			
		}
		
		if(courseLectureComment == null){
			courseLectureComment = new CourseLectureComment();
			dao.save(courseLectureComment);
			if(courseTaskBase.getCourseLectureCommentList() == null){
				courseTaskBase.setCourseLectureCommentList(new ArrayList<CourseLectureComment>());
			}
			courseTaskBase.getCourseLectureCommentList().add(courseLectureComment);	
 		}
		courseLectureComment.setContent(request.getParameter("content"));
		courseLectureComment.setCreatetime(new Timestamp(System.currentTimeMillis()));
		courseLectureComment.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));
		courseLectureComment.setCourseTaskBase(courseTaskBase);
		
				
			
		return OperResult.CreateResult(OperResult.Success);
      }


	public JSONObject queryLectureCommentsDetail(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));


		String nameFilter=request.getParameter("name");


		CourseTaskBase courseTask = dao.findById(request.getParameter("taskid"),CourseTaskBase.class);

		nTotalCount = courseTask.getCourseLectureCommentList() != null ? courseTask.getCourseLectureCommentList().size() :0;		
		List<CourseLectureComment> courseLecCommentList=courseTask.getCourseLectureCommentList().stream().
				filter(c->(c != null )&&( nameFilter==null || nameFilter.isEmpty() || c.getEmployee().getName().contains(nameFilter) )).collect(Collectors.toList());
		nTotalCount=courseLecCommentList.size();
		
		//排序
		Comparator<CourseLectureComment> qComparator=null;
		
		//用户名称
		if(request.getParameter("sidx").toString().equals("creator")) {
			qComparator=new Comparator<CourseLectureComment>() {
				@Override
				public int compare(CourseLectureComment o1, CourseLectureComment o2) {
					// TODO Auto-generated method stub
					return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
				}
			};
		}
		//评语
		if(request.getParameter("sidx").toString().equals("content")) {
			Function<CourseLectureComment, String> function=CourseLectureComment::getContent;
			qComparator=Comparator.comparing(function);
		}
		//发布状态
		if(request.getParameter("sidx").toString().equals("createTime")) {
			Function<CourseLectureComment, Timestamp> function=CourseLectureComment::getCreatetime;
			qComparator=Comparator.comparing(function);
		}

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			courseLecCommentList.sort(qComparator);
		}
		

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < courseLecCommentList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			CourseLectureComment comment =  courseLecCommentList.get(i);

			oRow.setValue("id", comment.getId());

			oRow.setValue("creator", comment.getEmployee().getName());
			
			oRow.setValue("creatorid", comment.getEmployee().getId());
			
			oRow.setValue("content", comment.getContent());
			
			oRow.setValue("createTime",  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(comment.getCreatetime()));
	 
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}


	public JSONObject deleteLectureComments(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));

			for (int i = 0; i < ary.size(); ++i) {
 
				String commenId=ary.getString(i);		
				CourseLectureComment comment=dao.findById( oSession,commenId,CourseLectureComment.class);
				if(comment  != null){
					if(!comment.getEmployee().getId().equals(GlobalInfo.getUserInfo()))
					{
						return OperResult.onlyCreateResult(OperResult.Failed ,LangHelper.getMessage("z_0273") );
					}
					comment.getCourseTaskBase().getCourseLectureCommentList().remove(comment);
					comment.setCourseTaskBase(null);
					dao.delete(oSession,comment);
				} else {
					return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0269") + LangHelper.getMessage("x_0829"));
				}

			}
			try {

				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1652"));
			}

		}

		return OperResult.CreateResult(OperResult.Success);
	}

	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject signCourseTask(HttpServletRequest request) {
		 
		CourseTaskAnswerBase perCourseTaskAnswerBase = dao.findById( request.getParameter("answerid"),CourseTaskAnswerBase.class); 
	 	perCourseTaskAnswerBase.setSignImgServerPath( request.getParameter("signUrl"));
	 	
		return OperResult.CreateResult(OperResult.Success);
	}

   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject noticeTaskUploadDone(HttpServletRequest request) throws IOException { 
	   String filePath = request.getParameter("filePath"); 
	   if(filePath == null || filePath.isEmpty()){
		   filePath = "";
	   }
	   
	   String fromtype = request.getParameter("fromtype");
	   String fileFullName= request.getParameter("fileName");
	   String  otherId = request.getParameter("otherId");

	   boolean fromOther=false;
	   
	   if(fromtype !=null && fromtype.equals("2") && otherId != null && !otherId.isEmpty()) { //来自其他课程
		   fromOther=true;
		   ResourceItem resourceItem=dao.findById(otherId,ResourceItem.class);
		   if(resourceItem == null){
			   throw new BizException("NoTargetObject",LangHelper.getMessage("z_0040")+request.getParameter("name")+LangHelper.getMessage("z_0039"));
		   }
		   resourceItem.setQuoteCount(resourceItem.getQuoteCount()+1);
		   filePath=StringUtils.isNotBlank( resourceItem.getPerViewfilePath()) ? resourceItem.getPerViewfilePath(): resourceItem.getFilePath();//使用知识库中的预览路径
		   if(fileFullName==null||fileFullName.isEmpty()) {
		       fileFullName=resourceItem.getFileName();
		   }
	   }else if(fromtype !=null && fromtype.equals("1")){
		   String strEx = "";
		   String  id = request.getParameter("flag");
		   
		   filePath =  "/Course/" + id;
		   int index = fileFullName.lastIndexOf(".");

		   if(index >= 0)
		   {
			   strEx = fileFullName.substring( index);
		   }
		   {
			   filePath = filePath+strEx ;
		   }

		   if(id!=null){
			   this.distributionBase.mergeTempFile(request,filePath) ;
		   }
	   }  

	   try {
		   String  itemid = request.getParameter("itemid");
			CourseVideoItem courseVideoItem = dao.findById( itemid,CourseVideoItem.class); 
			if(courseVideoItem == null){
				courseVideoItem=new CourseVideoItem();
				courseVideoItem.setId(itemid);
				filePath =filePath.replace(request.getServletContext().getRealPath("/"), "");
				courseVideoItem.setUrlServerPath(filePath);				
				dao.save(courseVideoItem);
			}
			String  lectureid = request.getParameter("lectureid");
			if(lectureid != null && !lectureid.isEmpty()){
				Lecturer lecturer = dao.findById( lectureid,Lecturer.class); 
				courseVideoItem.setLecturer(lecturer);
			}
		
			if(fromtype ==null || !fromtype.equals("NoUpdateFile") ){
				filePath =filePath.replace(request.getServletContext().getRealPath("/"), "");
				courseVideoItem.setUrlServerPath(filePath);
				
				if (GlobalInfo.getDownLoadWatermark() && !fromOther && (!fromtype.equals("2") || otherId != null && !otherId.isEmpty())) {
					String outputFile = filePath + "_Watermark_" + GlobalInfo.getUserInfo() + "_.mp4";
					courseVideoItem.setUrlServerPath(outputFile);
					Map<String, Object> logData = new HashMap<String, Object>();
					Map<String, String[]> systemData = new HashMap<String, String[]>();
					systemData.put("inputFile", new String[] {filePath});
					systemData.put("outputFile", new String[] {outputFile});
					systemData.put("text", new String[] {this.trainWebServer.getMediator().getUserWaterMarkDesc()});
					logData.put("data", systemData);
					// 视频处理状态设置缓存
					this.redisStringUtil.set(outputFile, "processing", RedisStringUtil.ONEDAY);
					mQSender.send(VideoWmMessageReceiver.addVideoWatermarkLog, "sim", logData);
				}
				
			}
			
			int index = fileFullName.lastIndexOf("/");
			if(index >= 0)
			{
				fileFullName = fileFullName.substring( index);
			}
			courseVideoItem.setUploadFileName(fileFullName);
			
	   } catch (IllegalStateException e) {
		   // TODO Auto-generated catch block
		   e.printStackTrace();

		   return OperResult.CreateResult(OperResult.Failed, e.getMessage());
	   }

	   return OperResult.CreateResult(OperResult.Success);


   }

	/**获取视频类型历史列表详情
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTaskVessionDetail(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;

		String id=request.getParameter("id");

 
		CourseTaskVideo courseTaskBase=dao.findById(id,CourseTaskVideo.class);

		List<CourseVideoItem> courseVideoItems=courseTaskBase.getCourseVideoItems();
		
		List<CourseVideoItem> courseVideoItemsFilter =new ArrayList<CourseVideoItem>();
		
		 if(courseTaskBase.getUploadFileName() != null && !courseTaskBase.getUploadFileName().isEmpty() && (courseVideoItems== null || courseVideoItems.size() == 0)){//兼容旧数据

			CourseVideoItem itemTemp=new CourseVideoItem();
			itemTemp.setId(UUID.randomUUID().toString().replace("-", ""));
			itemTemp.setUploadFileName(courseTaskBase.getUploadFileName());
			itemTemp.setUrlServerPath(courseTaskBase.getFilePath());
			courseVideoItems.add(itemTemp);
			courseVideoItemsFilter.add(itemTemp);
		}else if(courseVideoItems != null && courseVideoItems.size() > 0){
			
			courseVideoItemsFilter =courseVideoItems;

		}

		String name=request.getParameter("name");
		
		String lecName=request.getParameter("lecName");
		
		courseVideoItemsFilter = courseVideoItemsFilter.stream().filter(q->( ((name == null ||  name.isEmpty() ) || q.getUploadFileName().contains(name)))&&
				((lecName == null ||  lecName.isEmpty() ) || q.getLecturer()!= null &&q.getLecturer().getName().contains(lecName)) ).collect(Collectors.toList());
		
		//排序
		Comparator<CourseVideoItem> qComparator=null;
		 
		if(request.getParameter("sidx").toString().equals("name")) {
			 
			if(request.getParameter("sidx").toString().equals("name")) {
				Function<CourseVideoItem, String> function=CourseVideoItem::getUploadFileName;
				qComparator=Comparator.comparing(function);
			}
	 
		}
		
		if(request.getParameter("sidx").toString().equals("lecture")) {
			 
			if(request.getParameter("sidx").toString().equals("lecture")) {
				
 				qComparator=new Comparator<CourseVideoItem>() {

					@Override
					public int compare(CourseVideoItem o1, CourseVideoItem o2) {

						String t1=o1.getLecturer() !=null ? o1.getLecturer().getName():"";
						String t2=o2.getLecturer() !=null ? o2.getLecturer().getName():"";
						return t1.compareTo(t2);
					}
				};
			}

		}

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			courseVideoItemsFilter.sort(qComparator);
		}


		for (int i =nStartIndex; i < nStartIndex + nRowsCount && i < courseVideoItemsFilter.size(); i++) {

			DataRow oRow = oTable.newRow();

			CourseVideoItem c_child=courseVideoItemsFilter.get(i);

			oRow.setValue("id", c_child.getId());

			oRow.setValue("name", c_child.getUploadFileName());

			oRow.setValue("fileUrl",c_child.getUrlServerPath());

			oRow.setValue("lecture", c_child.getLecturer() !=  null ? c_child.getLecturer().getName() : "");

			oRow.setValue("lectureid", c_child.getLecturer() !=  null ? c_child.getLecturer().getId() : "");
 
 
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable,courseVideoItemsFilter.size());
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectLectures(HttpServletRequest request) {

			String id=request.getParameter("courseId");
			
			Course course=courseDao.findById(id);
			
			List<Lecturer> lecturers=course.getLecturerList();
			
			JSONObject eJsonObj=new JSONObject();
			
			JSONArray eJsonAry = new JSONArray();

			for (Lecturer lec : lecturers) {
								
				JSONObject ejson=new JSONObject();
				
				ejson.put("name", lec.getName());
				
				ejson.put("id", lec.getId());
 				
				eJsonAry.add(ejson);
			}
			
			eJsonObj.put("data", eJsonAry);//json数组添加到json中
			
			return eJsonObj;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectCourseForTMS(HttpServletRequest request){
		
		String code=request.getParameter("code");
		
		if(code==null) {
			
			return OperResult.CreateResult(OperResult.Failed,"error code is null");
		}
		List<Course> courses=dao.findByHQL(dao.getSession(),"from Course where type.code=?0 and state=1", Course.class, code);
		JSONArray cArray=new JSONArray();
		
		for (Course cs : courses) {
			
			JSONObject cJSON=new JSONObject();
			cJSON.put("id", cs.getId() );
			cJSON.put("name", cs.getName());
			cJSON.put("remark",cs.getRemark() );
			cJSON.put("code", cs.getCode());
			cArray.add(cJSON);
		}
		return OperResult.CreateResult(OperResult.Success,cArray.toJSONString());
	}

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}


	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}


	public MQSender getmQSender() {
		return mQSender;
	}


	public void setmQSender(MQSender mQSender) {
		this.mQSender = mQSender;
	}
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}


	public RedisListUtil getRedisListUtil() {
		return redisListUtil;
	}


	public void setRedisListUtil(RedisListUtil redisListUtil) {
		this.redisListUtil = redisListUtil;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> empSet) {
	
		Course oQuestionnaire = courseDao.findById(request.getParameter("id"));
		if(oQuestionnaire.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
 
		List<MemberBasic> allMemberList =	oQuestionnaire.getCourseMemberAllList();
		
		Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
		for(MemberBasic member :  allMemberList) {
			if(member.getEmployee() != null) {
				existEmpIds.add(member.getEmployee().getId());
			}
		}
		
		for (Employee employee : empSet) {
		 
			if (existEmpIds.contains(employee.getId())) {
				continue;
			}

			CourseMember oMember = new CourseMember();
			oMember.setEmployee(employee);

			courseMemberDao.save(oMember);
			allMemberList.add(oMember);
			oMember.setOwner(oQuestionnaire);
			courseDao.update(oQuestionnaire);
		}

		this.updateCourseReport(courseMemberDao.getSession(),oQuestionnaire.getId(),null,null);
		
		String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+oQuestionnaire.getId());//关联学员信息的缓存
		this.getRedisListUtil().deleteRefKey(userRefKey);
		
		
		return OperResult.CreateResult(OperResult.Success);
	}

	public JSONObject queryMultiAngleComment(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryMultiAngleCommentInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}
		return TableHelper.createJsonFromTable(request, oTable, total);		
		
	}

	public Integer queryMultiAngleCommentInner(HttpServletRequest request , List<DataRow> oDataRow) {
		int nTotalCount = 0;
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);

		Course course = courseDao.findById(request.getParameter("id"));
		if(course == null) {
			return nTotalCount;
		}

		nTotalCount = course.getCourseOverallCommentSet().size();
		List<CourseOverallComment> courseTaskComments=course.getCourseOverallCommentSet().stream().	collect(Collectors.toList());
		Comparator<CourseOverallComment> qComparator=null;

		if(request.getParameter("sidx").toString().equals("creater"))
		{
			qComparator=new Comparator<CourseOverallComment>() {
				@Override
				public int compare(CourseOverallComment o1, CourseOverallComment o2) {
					String t1= o1.getEmployee().getName();
					String t2= o2.getEmployee().getName();
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("arrangeRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getArrangeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("serviceRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getServiceRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("materialsRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getMaterialsRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("siteFacilityRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getSiteFacilityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("teachOrganizationRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getTeachOrganizationRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("helpfulnessRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getHelpfulnessRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("strictRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getStrictRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("recommendabilityRate"))
		{
			Function<CourseOverallComment, Double> titleFunction=CourseOverallComment::getRecommendabilityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("impressionContent"))
		{
			Function<CourseOverallComment, String> titleFunction=CourseOverallComment::getImpressionContent;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("suggestionsContent"))
		{
			Function<CourseOverallComment, String> titleFunction=CourseOverallComment::getSuggestionsContent;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("createtime"))
		{
			Function<CourseOverallComment, String> titleFunction=CourseOverallComment::getCreatetime;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		
		if(qComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}
			courseTaskComments.sort(qComparator);// 按照标题升序
		}

		// 名称查找过滤
		String otitle=request.getParameter("name");
		if ( otitle!= null&&!otitle.isEmpty()) {
			courseTaskComments = courseTaskComments.stream().filter(r -> r.getEmployee().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		nTotalCount=courseTaskComments.size();
		
		DataTable oTable = TableHelper.CreateTable(request);

		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		
		for (int i = 0;  i < nTotalCount ; ++i) {
			DataRow oRow = oTable.newRow();

			CourseOverallComment member = courseTaskComments.get(i);
			oRow.setValue("id", member.getId());
			
			oRow.setValue("courseDesc", member.getCourse().getName()+"("+member.getCourse().getCode()+")");
			
			oRow.setValue("creater", member.getEmployee().getName());
			oRow.setValue("createrId", member.getEmployee().getId());
			oRow.setValue("createtime", member.getCreatetime().toString());
			
			
			oRow.setValue("taskContentRate", member.getTaskContentCommentSet() != null && member.getTaskContentCommentSet().size() > 0 ? "hasData": "");
			oRow.setValue("teachingRate", member.getCourseTeachingCommentSet() != null && member.getCourseTeachingCommentSet().size() > 0 ? "hasData": "");			
						
			oRow.setValue("arrangeRate", member.getArrangeRate());
			oRow.setValue("serviceRate", member.getServiceRate());
			oRow.setValue("materialsRate", member.getMaterialsRate());
			oRow.setValue("siteFacilityRate", member.getSiteFacilityRate());
			oRow.setValue("teachOrganizationRate", member.getTeachOrganizationRate());
			oRow.setValue("helpfulnessRate", member.getHelpfulnessRate());
			oRow.setValue("strictRate", member.getStrictRate());
			oRow.setValue("recommendabilityRate", member.getRecommendabilityRate());
			
			oRow.setValue("impressionContent", member.getImpressionContent());
			oRow.setValue("suggestionsContent", member.getSuggestionsContent());
			
			JSONObject temp=new JSONObject();
			member.getJsonData(temp);
			
			oRow.setValue("avgOverRate", temp.get("avgOverRate"));
			oRow.setValue("avgTaskConentItems", temp.get("avgTaskConentItems"));
			oRow.setValue("avgTeachConentItems", temp.get("avgTeachConentItems"));
			oRow.setValue("avgManageRate", temp.get("avgManageRate"));
				
			oRow.setValue("isCurrentUser", member.getEmployee().getId().equals(GlobalInfo.getUserInfo()));//判断是否为当前用户，移动端做编辑处理的标识
			
			oDataRowFilter.add(oRow);
		}
		
		if(request.getParameter("sidx").toString().equals("avgOverRate"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgOverRate") != null ?  Double.parseDouble(o1.getValue("avgOverRate").toString()): 0d;
					Double t2=  o2.getValue("avgOverRate") != null ?  Double.parseDouble(o2.getValue("avgOverRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		if(request.getParameter("sidx").toString().equals("avgManageRate"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgManageRate") != null ?  Double.parseDouble(o1.getValue("avgManageRate").toString()): 0d;
					Double t2=  o2.getValue("avgManageRate") != null ?  Double.parseDouble(o2.getValue("avgManageRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		if(request.getParameter("sidx").toString().equals("avgTaskConentItems"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgTaskConentItems") != null ?  Double.parseDouble(o1.getValue("avgTaskConentItems").toString()): 0d;
					Double t2=  o2.getValue("avgTaskConentItems") != null ?  Double.parseDouble(o2.getValue("avgTaskConentItems").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		if(request.getParameter("sidx").toString().equals("avgTeachConentItems")){
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgTeachConentItems") != null ?  Double.parseDouble(o1.getValue("avgTeachConentItems").toString()): 0d;
					Double t2=  o2.getValue("avgTeachConentItems") != null ?  Double.parseDouble(o2.getValue("avgTeachConentItems").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		
		for (int i = nStartIndex;  (i< nStartIndex + nRowsCount) && (i < courseTaskComments.size()) ; ++i) {
			oDataRow.add(oDataRowFilter.get(i));
		}
		
		return nTotalCount;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postCourseOverallComment(HttpServletRequest request) {
		
		List<CourseOverallComment> oldCourseOverallComList= dao.findByHQL("from CourseOverallComment as C where C.employee.id = \'"+GlobalInfo.getUserInfo()+"\'  and C.course.id = \'"+request.getParameter("courseid")+"\' ", CourseOverallComment.class);
		
		for(CourseOverallComment comment : oldCourseOverallComList) {
 			 
			Iterator<TaskContentComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
			
			while(itemTaskContentCommentIter.hasNext()){
				TaskContentComment item = itemTaskContentCommentIter.next();
				itemTaskContentCommentIter.remove();
				dao.delete(item);
			}
			
			Iterator<CourseTeachingComment> itemCourseTeachingCommentIter=comment.getCourseTeachingCommentSet().iterator();
			while(itemCourseTeachingCommentIter.hasNext()){
				CourseTeachingComment item = itemCourseTeachingCommentIter.next();
				itemCourseTeachingCommentIter.remove();
				if(item.getLecturer() != null && item.getLecturer().getCourseTeachingComment() != null) {
					item.getLecturer().getCourseTeachingComment().remove(item);
					dao.update(item.getLecturer());
				}
				item.setCourseOverallComment(null);
				dao.delete(item);
			}
			comment.getCourse().getCourseOverallCommentSet().remove(comment);
			dao.delete(comment);
		}
		

		JSONObject userOverallComment=JSON.parseObject(request.getParameter("userOverallComment"));
		
		CourseOverallComment comment =new CourseOverallComment();
		
		dao.save(comment);
		
		//任务内容评价
 		JSONArray taskCommentArray =JSON.parseArray(userOverallComment.getString("taskConentItems"));
 		taskCommentArray = taskCommentArray == null ? new JSONArray() :taskCommentArray;
 		for(int i=0;i<taskCommentArray.size();i++) {
 			JSONObject jsonObj = taskCommentArray.getJSONObject(i);
 			String taskId=jsonObj.getString("taskid");
 			Double necessityRate = jsonObj.get("necessityRate") !=null ? Double.parseDouble(jsonObj.getString("necessityRate").trim()): 0;
 			Double pertinenceRate = jsonObj.get("pertinenceRate") !=null ? Double.parseDouble(jsonObj.getString("pertinenceRate").trim()): 0;
 			Double processRate = jsonObj.get("processRate") !=null ? Double.parseDouble(jsonObj.getString("processRate").trim()): 0;
 			
 			CourseTaskBase taskbase=dao.findById(taskId, CourseTaskBase.class);
 			if(taskbase != null) {
 				TaskContentComment taskComment =new TaskContentComment();
 				taskComment.setCourseTaskBase(taskbase);
 				taskComment.setNecessityRate(necessityRate);
 				taskComment.setPertinenceRate(pertinenceRate);
 				taskComment.setProcessRate(processRate);
 				dao.save(taskComment);
 				comment.getTaskContentCommentSet().add(taskComment);
 			}
 			
 		}
		
		
		//授课讲师评价
 		JSONArray teacherCommentArray =JSON.parseArray(userOverallComment.getString("teachConentItems"));
 		teacherCommentArray = teacherCommentArray == null ? new JSONArray() :teacherCommentArray;
 		
 		for(int i=0;i<teacherCommentArray.size();i++) {
 			JSONObject jsonObj = teacherCommentArray.getJSONObject(i);
 			String lecId=jsonObj.getString("tid");
 			Double knowledgeRate = jsonObj.get("knowledgeRate") !=null ? Double.parseDouble(jsonObj.getString("knowledgeRate").trim()): 0;
 			Double attitudeRate = jsonObj.get("attitudeRate") !=null ? Double.parseDouble(jsonObj.getString("attitudeRate").trim()): 0;
 			Double interactionRate = jsonObj.get("interactionRate") !=null ? Double.parseDouble(jsonObj.getString("interactionRate").trim()): 0;
 			Double flexibleRate = jsonObj.get("flexibleRate") !=null ? Double.parseDouble(jsonObj.getString("flexibleRate").trim()): 0;
 			Double explainRate = jsonObj.get("explainRate") !=null ? Double.parseDouble(jsonObj.getString("explainRate").trim()): 0;
 			
 	 		Lecturer lecturer= dao.findById(lecId,Lecturer.class);
 	 		
 			if(lecturer != null) {
 				CourseTeachingComment lecComment =new CourseTeachingComment();
 				lecComment.setLecturer(lecturer);
 				lecComment.setKnowledgeRate(knowledgeRate);
 				lecComment.setAttitudeRate(attitudeRate);
 				lecComment.setInteractionRate(interactionRate);
 				lecComment.setFlexibleRate(flexibleRate);
 				lecComment.setExplainRate(explainRate);
 				lecComment.setCourseOverallComment(comment);
 				dao.save(lecComment);
 				if(lecComment.getLecturer().getCourseTeachingComment() == null) {
 					lecComment.getLecturer().setCourseTeachingComment(new HashSet<CourseTeachingComment>());
 				}
 				lecComment.getLecturer().getCourseTeachingComment().add(lecComment);
 				
 				comment.getCourseTeachingCommentSet().add(lecComment);
 		 
 			}	
 		}
		
		Double arrangeRate = userOverallComment.get("arrangeRate") !=null ? Double.parseDouble(userOverallComment.getString("arrangeRate").trim()): 0;
		Double serviceRate = userOverallComment.get("serviceRate") !=null ? Double.parseDouble(userOverallComment.getString("serviceRate").trim()): 0;
		Double materialsRate = userOverallComment.get("materialsRate") !=null ? Double.parseDouble(userOverallComment.getString("materialsRate").trim()): 0;
		Double siteFacilityRate = userOverallComment.get("siteFacilityRate") !=null ? Double.parseDouble(userOverallComment.getString("siteFacilityRate").trim()): 0;
		Double teachOrganizationRate = userOverallComment.get("teachOrganizationRate") !=null ? Double.parseDouble(userOverallComment.getString("teachOrganizationRate").trim()): 0;
		Double helpfulnessRate = userOverallComment.get("helpfulnessRate") !=null ? Double.parseDouble(userOverallComment.getString("helpfulnessRate").trim()): 0;
		Double strictRate = userOverallComment.get("strictRate") !=null ? Double.parseDouble(userOverallComment.getString("strictRate").trim()): 0;
		Double recommendabilityRate =userOverallComment.get("recommendabilityRate") !=null ? Double.parseDouble(userOverallComment.getString("recommendabilityRate").trim()): 0;

    	comment.setArrangeRate( arrangeRate);
    	comment.setServiceRate( serviceRate);
    	comment.setMaterialsRate( materialsRate);
    	comment.setSiteFacilityRate( siteFacilityRate);
    	comment.setTeachOrganizationRate( teachOrganizationRate);
    	comment.setHelpfulnessRate( helpfulnessRate);
    	comment.setStrictRate( strictRate);
    	comment.setRecommendabilityRate( recommendabilityRate);

    	comment.setImpressionContent( userOverallComment.getString("impressionContent"));
    	comment.setSuggestionsContent( userOverallComment.getString("suggestionsContent"));	
		
    	Course course=courseDao.findById(request.getParameter("courseid"));
    	comment.setCourse(course); 
    	course.getCourseOverallCommentSet().add(comment);
    	comment.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));
    
		 
		return OperResult.CreateResult(OperResult.Success);

	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryCourseTaskEvalution(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryCourseTaskEvalutionInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}	

		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryCourseTaskEvalutionInner(HttpServletRequest request,List<DataRow> oDataRowList) {

		int nStartIndex =  TableHelper.parseStartIndex(request);
		int nRowsCount =  TableHelper.parseRows(request) ;

		String  cid=request.getParameter("cid");
		String  name=request.getParameter("name");
		
		CourseOverallComment comment=dao.findById(cid,CourseOverallComment.class);
    	if(comment == null) {
    		return 0;
    	}
  
		List<TaskContentComment> taskCommentList =comment.getTaskContentCommentSet().stream().collect(Collectors.toList());
		
		//任务名称过滤
		if (name != null && !name.isEmpty()) {
			taskCommentList =taskCommentList.stream().filter(r -> r.getCourseTaskBase().getTitle().contains(name)).collect(Collectors.toList());
		}
		
		
		//排序
		Comparator<TaskContentComment> qComparator=null;
		
		//任务类型
		if(request.getParameter("sidx").toString().equals("type")) {
			qComparator=new Comparator<TaskContentComment>() {

				@Override
				public int compare(TaskContentComment o1, TaskContentComment o2) {
					String t1= o1.getCourseTaskBase().getType();
					String t2= o2.getCourseTaskBase().getType();
					return t1.compareTo(t2);
				}
			};
		}
		
		//任务名称
		if(request.getParameter("sidx").toString().equals("task")) {
			qComparator=new Comparator<TaskContentComment>() {

				@Override
				public int compare(TaskContentComment o1, TaskContentComment o2) {
					String t1= o1.getCourseTaskBase().getTitle();
					String t2= o2.getCourseTaskBase().getTitle();
					return t1.compareTo(t2);
				}
			};
		}
		
		//课程必要性
		if(request.getParameter("sidx").toString().equals("necessityRate")) {
			Function<TaskContentComment, Double> titleFunction=TaskContentComment::getNecessityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		//有针对性
		if(request.getParameter("sidx").toString().equals("pertinenceRate")) {
			Function<TaskContentComment, Double> titleFunction=TaskContentComment::getPertinenceRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		//提高程度
		if(request.getParameter("sidx").toString().equals("processRate")) {
			Function<TaskContentComment, Double> titleFunction=TaskContentComment::getProcessRate;
			qComparator=Comparator.comparing(titleFunction);
		}

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			taskCommentList.sort(qComparator);
		}
		
		

		int nTotalCount = taskCommentList.size();
		
		DataTable oTable = TableHelper.CreateTable(request);
 
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < nTotalCount; ++i) {

			TaskContentComment taskComment = taskCommentList.get(i);

			DataRow oR = oTable.newRow();
			
			oR.setValue("id",taskComment.getId());
			oR.setValue("type",taskComment.getCourseTaskBase().getTypeText());
			oR.setValue("task",taskComment.getCourseTaskBase().getTitle());
			
			oR.setValue("necessityRate",taskComment.getNecessityRate());
			oR.setValue("pertinenceRate",taskComment.getPertinenceRate());
			oR.setValue("processRate",taskComment.getProcessRate());
			
			oDataRowList.add(oR);
		}


		return nTotalCount;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryCourseTeacherEvalution(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryCourseTeacherEvalutionInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}	

		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryCourseTeacherEvalutionInner(HttpServletRequest request,List<DataRow> oDataRowList) {

		int nRowsCount = TableHelper.parseRows(request);//需要的数量
		int nStartIndex = TableHelper.parseStartIndex(request );

		String  cid=request.getParameter("cid");
		String  name=request.getParameter("name");

		CourseOverallComment comment=dao.findById(cid,CourseOverallComment.class);
		if(comment == null) {
			return 0;
		}

		List<CourseTeachingComment> lecCommentList =comment.getCourseTeachingCommentSet().stream().collect(Collectors.toList());

		//任务名称过滤
		if (name != null && !name.isEmpty()) {
			lecCommentList =lecCommentList.stream().filter(r -> r.getLecturer().getName().contains(name)).collect(Collectors.toList());
		}

		//排序
		Comparator<CourseTeachingComment> qComparator=null;

		//讲师类型
		if(request.getParameter("sidx").toString().equals("type")) {
			qComparator=new Comparator<CourseTeachingComment>() {

				@Override
				public int compare(CourseTeachingComment o1, CourseTeachingComment o2) {
					String t1= o1.getLecturer().getLecturerType().toString();
					String t2= o2.getLecturer().getLecturerType().toString();
					return t1.compareTo(t2);
				}
			};
		}

		//任务名称
		if(request.getParameter("sidx").toString().equals("name")) {
			qComparator=new Comparator<CourseTeachingComment>() {

				@Override
				public int compare(CourseTeachingComment o1, CourseTeachingComment o2) {
					String t1= o1.getLecturer().getName();
					String t2= o2.getLecturer().getName();
					return t1.compareTo(t2);
				}
			};
		}

 
		if(request.getParameter("sidx").toString().equals("knowledgeRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getKnowledgeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("attitudeRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getAttitudeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("interactionRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getInteractionRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("flexibleRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getFlexibleRate;
			qComparator=Comparator.comparing(titleFunction);
		}

		
		if(request.getParameter("sidx").toString().equals("explainRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getExplainRate;
			qComparator=Comparator.comparing(titleFunction);
		}
  

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			lecCommentList.sort(qComparator);
		}


		int nTotalCount = lecCommentList.size();

		DataTable oTable = TableHelper.CreateTable(request);

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < nTotalCount; ++i) {

			CourseTeachingComment tComment = lecCommentList.get(i);
			
			JSONObject temp=new JSONObject();			
			tComment.getJsonData(temp);
			

			DataRow oR = oTable.newRow();
			oR.setValue("id",temp.getString("id"));
			oR.setValue("name",temp.get("lecturer") != null  ? temp.getString("lecturer") : "");
			oR.setValue("type", temp.get("type") != null  ? temp.getString("type") : "");
			oR.setValue("knowledgeRate",temp.get("knowledgeRate") != null  ? temp.getDouble("knowledgeRate") : "");
			oR.setValue("attitudeRate",temp.get("attitudeRate") != null  ? temp.getDouble("attitudeRate") : "");
			oR.setValue("interactionRate",temp.get("interactionRate") != null  ? temp.getDouble("interactionRate") : "");
			oR.setValue("flexibleRate",temp.get("flexibleRate") != null  ? temp.getDouble("flexibleRate") : "");
			oR.setValue("explainRate",temp.get("explainRate") != null  ? temp.getDouble("explainRate") : "");
			
			oR.setValue("user",temp.get("user") != null  ? temp.getString("user") : "");
			oR.setValue("avgTeacherRate",temp.get("avgTeacherRate") != null  ? temp.getString("avgTeacherRate") : "");		
			oR.setValue("createtime",temp.get("createtime") != null  ? temp.getString("createtime") : "");


			oDataRowList.add(oR);
		}


		return nTotalCount;
	}


 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCourseOverallComment(HttpServletRequest request) {
		//点击每一项后面的删除按钮进行删除
		String id=request.getParameter("id");
		if(id != null &&  !id.toString().trim().isEmpty()){		
			CourseOverallComment comment=baseDaoNoGenerics.findById( id,CourseOverallComment.class);	
			if(comment == null){
				return OperResult.CreateResult(OperResult.Failed);
			}
			
			Iterator<TaskContentComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
			
			while(itemTaskContentCommentIter.hasNext()){
				TaskContentComment item = itemTaskContentCommentIter.next();
				itemTaskContentCommentIter.remove();
				baseDaoNoGenerics.delete(item);
			}
			
			Iterator<CourseTeachingComment> itemCourseTeachingCommentIter=comment.getCourseTeachingCommentSet().iterator();
			while(itemCourseTeachingCommentIter.hasNext()){
				CourseTeachingComment item = itemCourseTeachingCommentIter.next();
				itemCourseTeachingCommentIter.remove();
				if(item.getLecturer() != null && item.getLecturer().getCourseTeachingComment() != null) {
					item.getLecturer().getCourseTeachingComment().remove(item);
					baseDaoNoGenerics.update(item.getLecturer());
				}
				item.setCourseOverallComment(null);
				baseDaoNoGenerics.delete(item);
			}
			comment.getCourse().getCourseOverallCommentSet().remove(comment);
			baseDaoNoGenerics.delete(comment);
			
		}else{
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
			if(ids != null){
				for (int i = 0; i < ids.size(); ++i) {		
					CourseOverallComment comment=baseDaoNoGenerics.findById( ids.getString(i),CourseOverallComment.class);	
					if(comment == null){
						return OperResult.CreateResult(OperResult.Failed);
					}
					
					Iterator<TaskContentComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
					
					while(itemTaskContentCommentIter.hasNext()){
						TaskContentComment item = itemTaskContentCommentIter.next();
						itemTaskContentCommentIter.remove();
						baseDaoNoGenerics.delete(item);
					}
					
					Iterator<CourseTeachingComment> itemCourseTeachingCommentIter=comment.getCourseTeachingCommentSet().iterator();
					while(itemCourseTeachingCommentIter.hasNext()){
						CourseTeachingComment item = itemCourseTeachingCommentIter.next();
						item.setCourseOverallComment(null);
						itemCourseTeachingCommentIter.remove();
						if(item.getLecturer() != null && item.getLecturer().getCourseTeachingComment() != null) {
							item.getLecturer().getCourseTeachingComment().remove(item);
							baseDaoNoGenerics.update(item.getLecturer());
						}
						baseDaoNoGenerics.delete(item);
					}
					comment.getCourse().getCourseOverallCommentSet().remove(comment);
					baseDaoNoGenerics.delete(comment);
					
				}
			}	
		}		
		return OperResult.CreateResult(OperResult.Success);

	}

	
	/**自动保存考试记录
	 * @param map 
	 * @return
	 */
	public JSONObject autoSaveTempExamination(Map<String, String> map) {
		
		JSONObject json=new JSONObject();
		
		json.putAll(map);
		String key=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
				,RedisKeyEnum.tempExaminationResult.toString()+map.get("parentId")+map.get("id")+GlobalInfo.getUserInfo());
		//试卷id关联缓存
		this.redisStringUtil.createRefKey(map.get("id"),key);
		this.redisStringUtil.createRefKey(map.get("id")+GlobalInfo.getUserInfo(),key);
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() ,map.get("id")),key);
		this.redisStringUtil.set(key,json.toJSONString(),RedisUtilBase.ONEWEEK);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	/**获取考试记录
	 * @param request
	 * @return
	 */
	public JSONObject getTempTaskRecords(HttpServletRequest request) {
		
		JSONObject cache=new JSONObject();
		
		cache.putAll(request.getParameterMap());
		
		this.redisStringUtil.get(RedisKeyEnum.tempExaminationResult.toString()+request.getParameter("id")+GlobalInfo.getUserInfo());
		
		return OperResult.CreateResult(OperResult.Success);
	}
	/**任务进度缓存
	 * @param map
	 * @return
	 */
	public JSONObject updateTaskTempCurrentTime(HttpServletRequest request) {
		//记录视频进度或者文档页码
		String time=request.getParameter("currentTime");
		String itemid=request.getParameter("itemid");
		//在线验证次数
		String verifyCount=request.getParameter("verifyCount");
		//剩余时间（秒）
		String remainTime=request.getParameter("remainTime");		
		String userId=GlobalInfo.getUserInfo();

		Map<String, Object > data = new HashMap<String, Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();
		systemData.put("userId",  new String[] {userId});		
		systemData.put("itemid", new String[] { itemid});		
		systemData.put("time",  new String[] {time});		
		systemData.put("remainTime",  new String[] {remainTime});		
		systemData.put("verifyCount", new String[] { verifyCount});			
		data.put("data", systemData);
		this.getmQSender().send(ExaminationMessageReceiver.subUpdateCourseTaskTime, "sim", data );

		return OperResult.CreateResult(OperResult.Success);
	}
	/**获取任务时间进度缓存
	 * @param map
	 * @return
	 */
	public JSONObject getTaskTempCurrentTime(HttpServletRequest request) {
		
		JSONObject obj=new JSONObject();
		
		String itemid=request.getParameter("itemid");
		
		String currentTime=this.redisStringUtil.get(RedisKeyEnum.tempVideoCurrentTime+itemid+GlobalInfo.getUserInfo());
		
		String verifyCount =this.redisStringUtil.get(RedisKeyEnum.tempVerifyCount+itemid+GlobalInfo.getUserInfo());
		
		String remainTime =this.redisStringUtil.get(RedisKeyEnum.tempTaskRemainTime+itemid+GlobalInfo.getUserInfo());
		
		if(StringUtils.isNotBlank(currentTime)) {
			obj.put("currentTime", currentTime);
		}
		
		if(StringUtils.isNotBlank(verifyCount)) {
			obj.put("verifyCount", verifyCount);
		}
		
		if(StringUtils.isNotBlank(remainTime)) {
			obj.put("remainTime", remainTime);
		}
		
		return obj;
	}


	@Transactional(readOnly = true ,propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOffineTaskResourceList(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		CourseTaskOffline task = dao.findById(request.getParameter("taskid"),CourseTaskOffline.class);

		List<CourseOffineTaskResource> courseOffineTaskResourceList= task.getCourseOffineTaskResourceSet() !=null ?  task.getCourseOffineTaskResourceSet().stream().collect(Collectors.toList()) :
			new ArrayList<CourseOffineTaskResource>();
		
		nTotalCount = courseOffineTaskResourceList.size();

		//排序
		Comparator<CourseOffineTaskResource> qComparator=null;

		if(request.getParameter("sidx").toString().equals("title"))
		{
			Function<CourseOffineTaskResource, String> titleFunction=CourseOffineTaskResource::getTitle;
			qComparator=Comparator.comparing(titleFunction);
		}else if(request.getParameter("sidx").toString().equals("profile")) {
			
			Function<CourseOffineTaskResource, String> titleFunction=CourseOffineTaskResource::getProfile;
			qComparator=Comparator.comparing(titleFunction);
			 
		}else if(request.getParameter("sidx").toString().equals("fromSourceType")) {
			Function<CourseOffineTaskResource, Integer> titleFunction=CourseOffineTaskResource::getFromSourceType;
			qComparator=Comparator.comparing(titleFunction);
			
		}else if(request.getParameter("sidx").toString().equals("createTime")) {
			Function<CourseOffineTaskResource, Timestamp> function=CourseOffineTaskResource::getCreateTime;
			qComparator=Comparator.comparing(function);
			
		}else if(request.getParameter("sidx").toString().equals("creator")) {
			qComparator=new Comparator<CourseOffineTaskResource>() {
				@Override
				public int compare(CourseOffineTaskResource o1, CourseOffineTaskResource o2) {
					return o1.getCreator().getName().compareTo( o2.getCreator().getName());
				}
			};			 
		}else if(request.getParameter("sidx").toString().equals("resourceType")) {
			Function<CourseOffineTaskResource, String> titleFunction=CourseOffineTaskResource::getResourceType;
			qComparator=Comparator.comparing(titleFunction);
			
		}else if(request.getParameter("sidx").toString().equals("resourceType")) {
			Function<CourseOffineTaskResource, String> titleFunction=CourseOffineTaskResource::getResourceType;
			qComparator=Comparator.comparing(titleFunction);
			
		}else if(request.getParameter("sidx").toString().equals("uploadFileName")) {
			Function<CourseOffineTaskResource, String> titleFunction=CourseOffineTaskResource::getUploadFileName;
			qComparator=Comparator.comparing(titleFunction);
			
		}
		
		String sortType=request.getParameter("sord");
		if(qComparator != null){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}
			courseOffineTaskResourceList.sort(qComparator);// 按照标题升序
		}

		// 名称查找过滤
		if (request.getParameter("title") != null&&!request.getParameter("title").isEmpty()) {

			courseOffineTaskResourceList = courseOffineTaskResourceList.stream()
					.filter(r -> r.getTitle().contains(request.getParameter("title")))
					.collect(Collectors.toList());
		}
		
		//创建人名称查找过滤
		if (request.getParameter("creator") != null&&!request.getParameter("creator").isEmpty()) {

			courseOffineTaskResourceList = courseOffineTaskResourceList.stream()
					.filter(r -> r.getCreator().getName().contains(request.getParameter("creator")))
					.collect(Collectors.toList());
		}
		
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)&& i < courseOffineTaskResourceList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			CourseOffineTaskResource member = courseOffineTaskResourceList.get(i);
			oRow.setValue("id", member.getId());
 			oRow.setValue("title", member.getTitle());
			oRow.setValue("creator", member.getCreator().getName());
			oRow.setValue("createTime", member.getCreateTime().toString());
			oRow.setValue("resourceType", member.getResourceType());
 			oRow.setValue("fromSourceType", member.getFromSourceType());
 			oRow.setValue("profile", member.getProfile());
 			
 			if( member.getPreviewFilePath()!= null && !member.getPreviewFilePath().isEmpty() ) {

 				if (member.getResourceType().equals("1")) {//课件
 					try {
 						distributionBase.download(member.getFilePath());
 						distributionBase.upZip(member.getFilePath(), member.getFilePath().substring(0,  member.getFilePath().lastIndexOf(".")));
 						
 						String str = member.getPreviewFilePath();

 	 					List<String> otempList = CommonHelper.splitToArry(str, ",");

 	 					String strTemp = null;

 	 					for (String Siter : otempList) {
 	 						if (strTemp == null) {
 	 							strTemp = distributionBase.fileUrl(Siter);
 	 						} else {
 	 							strTemp += "," + distributionBase.fileUrl(Siter);
 	 						}
 	 					}

 	 					oRow.setValue("previewPath", strTemp);
 					}catch (Exception e) {
						 e.printStackTrace();
					}
 
 				} else {

 					oRow.setValue("previewPath", distributionBase.fileUrl(member.getPreviewFilePath()));
 				}
 			}
 			
  			oRow.setValue("uploadFileName", member.getUploadFileName());
 			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditOffineResource(MultipartFile docFile, HttpServletRequest request) throws CloneNotSupportedException {


		String rid=request.getParameter("rid");//培训资料id
		String resourceType=request.getParameter("resourceType");//培训资料文件类型


		CourseTaskOffline task = dao.findById(request.getParameter("taskid"),CourseTaskOffline.class);

		String 	strFilePath = "";//文件路径
		String 	strPreViewFilePath = "";//文件预览路径
		String 	otherId=request.getParameter("otherId");
		String  uploadName="";//记录文件名
		String fromType=request.getParameter("fromSourceType");
		String name=UUID.randomUUID().toString();
		try {
			request.setCharacterEncoding("UTF-8");
		} catch (UnsupportedEncodingException e1) {
			e1.printStackTrace();
		}

		CourseOffineTaskResource courseTaskVideo = new CourseOffineTaskResource();
		if(rid==null || rid.isEmpty()) {

			courseTaskVideo = new CourseOffineTaskResource();

			courseTaskVideo.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
			courseTaskVideo.setCreateTime(new Timestamp(System.currentTimeMillis()));

			if(task.getCourseOffineTaskResourceSet() == null) {//兼容旧数据
				task.setCourseOffineTaskResourceSet(new HashSet<CourseOffineTaskResource>());
			}
			courseTaskVideo.setOwner(task);
			dao.save(courseTaskVideo);

			task.getCourseOffineTaskResourceSet().add(courseTaskVideo);

		}else {
			courseTaskVideo= dao.findById(rid,CourseOffineTaskResource.class);
			dao.update(courseTaskVideo);
		}

		if(fromType.equals("2")) { //来自内部资源
			if(otherId!=null && !otherId.isEmpty()) {
				ResourceItem resourceItem=dao.findById(otherId,ResourceItem.class);
				if(resourceItem == null){
					throw new BizException("NoTargetObject",LangHelper.getMessage("z_0428"));
				}
				courseTaskVideo.setResourceItem(resourceItem);

				resourceItem.setQuoteCount(resourceItem.getQuoteCount()+1);
				strFilePath=resourceItem.getFilePath();
				uploadName=resourceItem.getFileName();
				strPreViewFilePath=resourceItem.getPerViewfilePath();
			}
		}	else if (docFile != null) {
			// 获取上传的原始文件名
			uploadName=docFile.getOriginalFilename();			
			// 设置文件上传路径
			String  globalFilePath = GlobalInfo.getUploadPath();
			// 获取文件后缀
			String fileSuffix = "";			
			int index = uploadName.lastIndexOf(".");
			if(index >= 0)
			{
				fileSuffix = uploadName.substring( index);
			}

			// 判断并创建上传用的文件夹
			File file = new File(globalFilePath);
			if (!file.exists()) {
				file.mkdir();
			}
			globalFilePath=globalFilePath+"/Course";
			file = new File(globalFilePath);
			if (!file.exists()) {
				file.mkdir();
			}
			// 重新设置文件名为 UUID，以确保唯一
			String strFile = "/Course/"+  name+ fileSuffix;	//文件的相对路径			
 			try {

				//添加课件scorm
				if(request.getParameter("resourceType").equals("1"))
				{
					
					try {
						distributionBase.upload(docFile, strFile);
												
						strFilePath=strFile;	
						
						distributionBase.upZip(strFile, "/Course/" + name);
						
						ArrayList<String> fileList = new ArrayList<String>();
						distributionBase.getAllFileForScorm("/Course/" + name, fileList, "");
						
						 strPreViewFilePath = null;
						
						if(fileList.size() > 0)
						{
							for(int i=0; i<fileList.size(); ++i)
							{
								if(strPreViewFilePath == null)
								{
									strPreViewFilePath =  ( fileList.get(i));
								}
								else
								{
									strPreViewFilePath += "," + fileList.get(i);
								}
							}
							
							
 						}
						else
						{
							return  OperResult.CreateResult(OperResult.Failed, "Scorm"+LangHelper.getMessage("auto_1955")+"");
						}
					} catch (IllegalStateException | IOException e) {
 						e.printStackTrace();
						return  OperResult.CreateResult(OperResult.Failed, e.getMessage());
						
					}     	

				}else {

					distributionBase.upload(docFile, strFile); 

					strPreViewFilePath=strFile;

					//2:word,3:excel,7:ppt
					if(  request.getParameter("resourceType").equals("2")||
							request.getParameter("resourceType").equals("3")||
							request.getParameter("resourceType").equals("7"))
					{
						strPreViewFilePath= strFile+".pdf";
						distributionBase.wordToPdf(   strFile , strPreViewFilePath); 
					}

					strFilePath=strFile;		
				}

			} catch (Throwable e) {
				return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}
		}

		courseTaskVideo.setResourceType(resourceType);
		if(strFilePath != null && !strFilePath.isEmpty()) {//避免编辑请求过来置空的问题
			courseTaskVideo.setFilePath(strFilePath);
		}
		if(strPreViewFilePath != null && !strPreViewFilePath.isEmpty()) {//避免编辑请求过来置空的问题
			courseTaskVideo.setPreviewFilePath(strPreViewFilePath);
		}
		if(uploadName != null && !uploadName.isEmpty()) {//避免编辑请求过来置空的问题
			courseTaskVideo.setUploadFileName(uploadName);	
		}
		 
		courseTaskVideo.setFromSourceType(Integer.parseInt(fromType));
		courseTaskVideo.setTitle(request.getParameter("title"));
		courseTaskVideo.setProfile(request.getParameter("profile"));

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteOffineResources(HttpServletRequest request) {
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));

			for (int i = 0; i < ary.size(); ++i) {
				CourseOffineTaskResource question = dao.findById(oSession,ids.get(i).toString(),CourseOffineTaskResource.class);
				question.getOwner().getCourseOffineTaskResourceSet().remove(question);
				dao.delete(oSession,question);
			}	

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("z_0429"));
			}

		}
		return OperResult.CreateResult(OperResult.Success);	

	}
	
	/**下载文件
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> downloadOfflineResourceFile(HttpServletRequest request) throws IOException{

		String rid=request.getParameter("rid");

		String path="";

		String fileName="";

		CourseOffineTaskResource courseTaskbase=dao.findById(rid,CourseOffineTaskResource.class);

		this.getDistributionBase().download(courseTaskbase.getFilePath());
		path=GlobalInfo.getUploadPath()+courseTaskbase.getFilePath();
		fileName=courseTaskbase.getUploadFileName();


		HttpHeaders headers = new HttpHeaders();    
		File file = new File(path);

		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    

		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));

		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers,HttpStatus.CREATED);
		return response;
	}


 	public JSONObject queryCourseScore( HttpServletRequest request) {

		String courseId=request.getParameter("courseId");//培训资料id	
		Course course=dao.findById( courseId,Course.class);			

		 String score =String.valueOf(course.getScore());
		
		return OperResult.CreateResult(OperResult.Success,score);
	}
	 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateCourseScore( HttpServletRequest request) {

		String courseId=request.getParameter("courseid");//培训资料id
		String score=request.getParameter("score");//培训资料文件类型
	
		Course course=dao.findById( courseId,Course.class);			

		if (score != null  && !score.trim().isEmpty()) {
			try {
				course.setScore(Double.parseDouble(score));
			} catch (Exception e) {

			}
		}else{
			course.setScore(0);//赋值为0
		}
		
		
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addTask(HttpServletRequest request) {
		
		//判断是何种类型的任务
		JSONObject requestJson=JSON.parseObject(request.getParameter("data"));
				
		Course course=dao.findById(requestJson.getString("courseid"), Course.class);
		
		CourseTaskOTSExam task=new CourseTaskOTSExam();
		
		JSONObject data=requestJson.getJSONObject("data");
		
		JSONArray nodes=data.getJSONArray("items");
		
		task.setTitle(requestJson.getString("title"));
		
		for (Object object : nodes) {
			
			JSONObject node=(JSONObject)object;
			
			task.getOtsNodes().add(node.getString("code"));
		}
		task.setOwner(course);
		
		course.getCourseTaskBaseList().add(task);
		
		dao.save(task);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	public JSONObject getUserWebChatDetail(HttpServletRequest request) {
		
		if(!GlobalInfo.getActiveOpenFireServer()) {			
			return OperResult.onlyCreateResult(OperResult.Failed,"");
		}
		
		String uid= GlobalInfo.getUserInfo() ;//request.getParameter("id");		
		Employee oEmployee = this.employeeDao.findById( uid);	 
 		JSONObject detailsObj=new JSONObject();
		detailsObj.put("jid", oEmployee.getUserName());
		detailsObj.put("name", oEmployee.getName());
		detailsObj.put("pwd", oEmployee.getPassword());
		 			
		oEmployee.updateChatAccount();
		
		JSONObject openfireObj=trainWebServer.getMediator().getOpenfireServerDetails();
		if(openfireObj != null) {
			detailsObj.put("inverseServerUrl", openfireObj.getString("inverseServerUrl"));
			detailsObj.put("domain", openfireObj.getString("domain"));
			detailsObj.put("inversePort", openfireObj.getString("inversePort"));
		}
		
		String gid=request.getParameter("groupid");
		if(gid != null && !gid.isEmpty()) {
			
		    Course course =courseDao.findById(gid);
		    course.createChatRoom();
			detailsObj.put("rooms",course.getCourseChatName());
		}
		else{//目前自动加入，如果房间不存在则自动创建
			String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Course.class.getSimpleName() , "webchat_"+GlobalInfo.getUserInfo());
			String historyData=redisStringUtil.get(strKey);
			JSONArray  historyDataJSON=historyData != null ?  JSONArray.parseArray(historyData) : new JSONArray();
			
			//还需要判断课程是否发布且存在
			List<Course> courseList=	dao.findByHQL("from Course as E  where E.state=1",Course.class);//查询开放的课程
			Set<String> courseMap=new HashSet<String>();
			
			if(courseList != null) {
				for(Course course : courseList) {
					courseMap.add(course.getCourseChatName());		
				}
			}
			
			String rooms="";
			
			for(Object obj : historyDataJSON) {
				
				String cobj=obj.toString();
				int find=cobj.indexOf(JavaOpenfireUtil.getConference());
				if(find != -1) {
					cobj=cobj.substring(0, find);
				}else {
					continue;
				}
				
				
				if(courseMap.contains(cobj)) {
					if(rooms.isEmpty()) {
						rooms=cobj;
					}else {
						rooms +=";"+cobj;
					}
				}
			}
			
			detailsObj.put("rooms", rooms);
		}
		
		return OperResult.CreateResult(OperResult.Success,detailsObj.toJSONString());
	}
	
	
	public JSONObject updateUserWithRoom(HttpServletRequest request) {
		
		if(!GlobalInfo.getActiveOpenFireServer()) {			
			return OperResult.onlyCreateResult(OperResult.Failed,"");
		}
		
		/*目前聊天室可以记录加入的群记录,所以不记录群聊缓存
		String uid=request.getParameter("id");		
	    Course course =courseDao.findById(uid);
		String room =JavaOpenfireUtil.getChatRoomByName( course.getCourseChatName());
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Course.class.getSimpleName() , "webchat_"+GlobalInfo.getUserInfo());
		String option=request.getParameter("option");
		
		String historyData=redisStringUtil.get(strKey);
		JSONArray  historyDataJSON=historyData != null ?  JSONArray.parseArray(historyData) : new JSONArray();
		
		if(option.equals("enter")) {//加入聊天室
			if(!historyDataJSON.contains(room)) {
				historyDataJSON.add(room);	
			}
		}else 	if(option.equals("exit")){//退出聊天室
			if(historyDataJSON.contains(room)) {
				historyDataJSON.remove(room);
			}

		}
		redisStringUtil.set(strKey, historyDataJSON.toJSONString(), RedisStringUtil.ONE_MONTH);
	 */
		
		return OperResult.onlyCreateResult(OperResult.Success,"");	
	}


	public JSONObject queryCourseLectureComments(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		
		String typeFilter=request.getParameter("type");//讲师类型
			 
		String nameFilter=request.getParameter("name");//讲师名称
		
		String courseId =request.getParameter("id");
		
 		List<Lecturer> lectureList= new ArrayList<Lecturer>();
 		
 		if(courseId != null && !courseId.isEmpty()) {//查询当前课程下的讲师
 			Course course = courseDao.findById(courseId);	
 			if(course.getLecturerList() != null) {
 				lectureList=course.getLecturerList().stream().filter(c->( c.getCourseTeachingComment() !=null  && c.getCourseTeachingComment().size() > 0)).collect(Collectors.toList());
 			}

 		}else {//查询全部讲师
 			List<Lecturer> queryList = dao.findByHQL(	"from Lecturer ", Lecturer.class);
 			if(queryList != null) {
 				lectureList=queryList.stream().filter(c->( c.getCourseTeachingComment() !=null  && c.getCourseTeachingComment().size() > 0)).collect(Collectors.toList());
 			}

 		}
 		
 		if(!nameFilter.isEmpty()) {
				lectureList=lectureList.stream().filter(c->( c.getName().contains(nameFilter))).collect(Collectors.toList());
 		}
 		
 		
 		Map< Lecturer ,List<CourseTeachingComment>> courseTeachingCommentsMap =new HashMap<Lecturer , List<CourseTeachingComment>>();
 		
 		for(Lecturer lecture :  lectureList ) {

 			if(lecture.getCourseTeachingComment() != null) {
 				for(CourseTeachingComment tcom :  lecture.getCourseTeachingComment()) {

 					if(courseId != null && !courseId.isEmpty()) {//查询当前课程下的讲师
 						if(!tcom.getCourseOverallComment().getCourse().getId().equals(courseId)) {
 							continue;
 						}
 					}
 					
 					if(courseTeachingCommentsMap.get(lecture) == null) {
 						courseTeachingCommentsMap.put(lecture,new ArrayList<CourseTeachingComment>());
 					}
 					courseTeachingCommentsMap.get(lecture).add(tcom);
 					nTotalCount++;		
 				}					
 			}
 		}
 		
 
 		
 		List<DataRow> oDataRowFilter =new ArrayList<DataRow>();
 		
 		for(Lecturer lec : courseTeachingCommentsMap.keySet()) {

 			DataRow oRow = oTable.newRow();
 			oRow.setValue("id", lec.getId());
 			oRow.setValue("name", lec.getName());
 			oRow.setValue("code", lec.getWorkCode());
 			oRow.setValue("type", LangHelper.getMessage(request,lec.getLecturerType().toString()));

 			Double sum=0d;
 			Double devBase=1d;
 			Double overRate=0d;
 			//统计讲师的综合评分
 			if(courseTeachingCommentsMap.get(lec).size() > 0) {
 				for(CourseTeachingComment  comment: courseTeachingCommentsMap.get(lec)) {
 					JSONObject temp =new JSONObject();
 					comment.getJsonData(temp);
 					sum += temp.getDouble("avgTeacherRateSum");
 					devBase =temp.getDouble("avgTeacherRateBase");	
 				}
 				overRate=sum/(devBase * courseTeachingCommentsMap.get(lec).size());
 			}
 			oRow.setValue("overRate",Double.parseDouble((String.format("%.1f", overRate))));

 			oDataRowFilter.add(oRow);

 		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("overRate"))
		{
			
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("overRate") != null ?  Double.parseDouble(o1.getValue("overRate").toString()): 0d;
					Double t2=  o2.getValue("overRate") != null ?  Double.parseDouble(o2.getValue("overRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("code"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("code") != null ?  (o1.getValue("code").toString()): "";
					String t2=  o2.getValue("code") != null ? (o2.getValue("code").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		
 		for(int  index = nStartIndex ;  (index < nStartIndex + nRowsCount) && index<oDataRowFilter.size(); index++ ){

 			oTable.addRow(oDataRowFilter.get(index));
 		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}

	public JSONObject queryCourseLectureCommentDetails(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
				
		String courseId =request.getParameter("id");
		
		String lecId =request.getParameter("lid");
		 		
		Lecturer   lecture = dao.findById(lecId, Lecturer.class); 		
 		
		List<CourseTeachingComment> courseTeachingComList = new  ArrayList<CourseTeachingComment>();
 		
		if(lecture.getCourseTeachingComment() != null) {
			for(CourseTeachingComment tcom :  lecture.getCourseTeachingComment()) {

				if(courseId != null && !courseId.isEmpty()) {//查询当前课程下的讲师
					if(!tcom.getCourseOverallComment().getCourse().getId().equals(courseId)) {
						continue;
					}
				}
				courseTeachingComList.add(tcom);		
			}					
		} 
		
		String nameFilter =request.getParameter("name");
		
		if(!nameFilter.isEmpty()) {
			courseTeachingComList=courseTeachingComList.stream().filter(c->( c.getCourseOverallComment() != null && c.getCourseOverallComment().getEmployee().getName().contains(nameFilter))).collect(Collectors.toList());
		}
		nTotalCount = courseTeachingComList.size();
		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
 		for( int index = 0 ;  index <  courseTeachingComList.size() ; index++ ) {
 				
 				DataRow oRow = oTable.newRow();

 				CourseTeachingComment comt=	courseTeachingComList.get(index);
 				oRow.setValue("id", comt.getId());
 				
 				Employee emp =comt.getCourseOverallComment().getEmployee();
 				oRow.setValue("name", emp.getName()); 				
 				oRow.setValue("code",  emp.getCode());
 				
 				oRow.setValue("knowledgeRate",  comt.getKnowledgeRate());
 				oRow.setValue("attitudeRate",  comt.getAttitudeRate());
 				oRow.setValue("interactionRate",  comt.getInteractionRate());
 				oRow.setValue("flexibleRate",  comt.getFlexibleRate());
 				oRow.setValue("explainRate",  comt.getExplainRate());
 				oRow.setValue("createtime",  comt.getCourseOverallComment().getCreatetime().toString());
 					
 				JSONObject temp =new JSONObject();
 				comt.getJsonData(temp);
 				oRow.setValue("avgTeacherRate", temp.getString("avgTeacherRate"));
 			 
 				oDataRowFilter.add(oRow);
 		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("code"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("code") != null ?  (o1.getValue("code").toString()): "";
					String t2=  o2.getValue("code") != null ? (o2.getValue("code").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("knowledgeRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("knowledgeRate") != null ?  Double.parseDouble(o1.getValue("knowledgeRate").toString()): 0d;
					Double t2=  o2.getValue("knowledgeRate") != null ? Double.parseDouble(o2.getValue("knowledgeRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("attitudeRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("attitudeRate") != null ?  Double.parseDouble(o1.getValue("attitudeRate").toString()): 0d;
					Double t2=  o2.getValue("attitudeRate") != null ? Double.parseDouble(o2.getValue("attitudeRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		if(request.getParameter("sidx").toString().equals("interactionRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("interactionRate") != null ?  Double.parseDouble(o1.getValue("interactionRate").toString()): 0d;
					Double t2=  o2.getValue("interactionRate") != null ? Double.parseDouble(o2.getValue("interactionRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		if(request.getParameter("sidx").toString().equals("flexibleRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("flexibleRate") != null ?  Double.parseDouble(o1.getValue("flexibleRate").toString()): 0d;
					Double t2=  o2.getValue("flexibleRate") != null ? Double.parseDouble(o2.getValue("flexibleRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		if(request.getParameter("sidx").toString().equals("explainRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("explainRate") != null ?  Double.parseDouble(o1.getValue("explainRate").toString()): 0d;
					Double t2=  o2.getValue("explainRate") != null ? Double.parseDouble(o2.getValue("explainRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		if(request.getParameter("sidx").toString().equals("avgTeacherRate"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgTeacherRate") != null ?  Double.parseDouble(o1.getValue("avgTeacherRate").toString()): 0d;
					Double t2=  o2.getValue("avgTeacherRate") != null ? Double.parseDouble(o2.getValue("avgTeacherRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("createtime"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Timestamp t1= o1.getValue("createtime") != null ?   Timestamp.valueOf(o1.getValue("createtime").toString()): (CommonHelper.getNew());
					Timestamp t2= o2.getValue("createtime") != null ?   Timestamp.valueOf(o2.getValue("createtime").toString()): (CommonHelper.getNew());
					return t1.compareTo(t2);
				}
			};
		}
		
		
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		
 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}
	
	
	//查询讲师评价详情
	public JSONObject queryLectureDetailEvalution(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryLectureDetailEvalutionInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}	

		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryLectureDetailEvalutionInner(HttpServletRequest request,List<DataRow> oDataRowList) {

		int nRowsCount = TableHelper.parseRows(request);//需要的数量
		int nStartIndex = TableHelper.parseStartIndex(request );

		String  lid=request.getParameter("lid");
		String  ename=request.getParameter("name");//人员名称
		String  cname=request.getParameter("cname");//课程名称

		Lecturer lecturer=dao.findById(lid,Lecturer.class);
		if(lecturer == null) {
			return 0;
		}

		List<CourseTeachingComment> lecCommentList =lecturer.getCourseTeachingComment() != null ? lecturer.getCourseTeachingComment().stream().collect(Collectors.toList()) : new ArrayList<CourseTeachingComment>();

		//人员名称过滤
		if (ename != null && !ename.isEmpty()) {
			lecCommentList =lecCommentList.stream().filter(r -> r.getCourseOverallComment().getEmployee().getName().contains(ename)).collect(Collectors.toList());
		}
		
		//课程名称过滤
		if (cname != null && !cname.isEmpty()) {
			lecCommentList =lecCommentList.stream().filter(r -> r.getCourseOverallComment().getCourse().getName().contains(cname)).collect(Collectors.toList());
		}
		
		//排序
		Comparator<CourseTeachingComment> qComparator=null;
	 

		//用户名称
		if(request.getParameter("sidx").toString().equals("name")) {
			qComparator=new Comparator<CourseTeachingComment>() {
				@Override
				public int compare(CourseTeachingComment o1, CourseTeachingComment o2) {
					String t1= o1.getCourseOverallComment().getEmployee().getName();
					String t2= o2.getCourseOverallComment().getEmployee().getName();
					return t1.compareTo(t2);
				}
			};
		}
		
		//用户编码
		if(request.getParameter("sidx").toString().equals("code")) {
			qComparator=new Comparator<CourseTeachingComment>() {
				@Override
				public int compare(CourseTeachingComment o1, CourseTeachingComment o2) {
					String t1= o1.getCourseOverallComment().getEmployee().getCode();
					String t2= o2.getCourseOverallComment().getEmployee().getCode();
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("createtime")) {
			qComparator=new Comparator<CourseTeachingComment>() {
				@Override
				public int compare(CourseTeachingComment o1, CourseTeachingComment o2) {
					return o1.getCourseOverallComment().getCreatetime().compareTo(o2.getCourseOverallComment().getCreatetime());
				}
			};
		}

 
		if(request.getParameter("sidx").toString().equals("knowledgeRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getKnowledgeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("attitudeRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getAttitudeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("interactionRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getInteractionRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("flexibleRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getFlexibleRate;
			qComparator=Comparator.comparing(titleFunction);
		}

		
		if(request.getParameter("sidx").toString().equals("explainRate")) {
			Function<CourseTeachingComment, Double> titleFunction=CourseTeachingComment::getExplainRate;
			qComparator=Comparator.comparing(titleFunction);
		}
  

		String sortType=request.getParameter("sord");

		if(qComparator != null){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			lecCommentList.sort(qComparator);
		}


		int nTotalCount = lecCommentList.size();

		DataTable oTable = TableHelper.CreateTable(request);
		
		List<DataRow> oDataFilter=new ArrayList<DataRow>();
		
		for (CourseTeachingComment tComment : lecCommentList) {
			
			DataRow row = oTable.newRow();
						
			JSONObject temp=new JSONObject();			
			tComment.getJsonData(temp); 
			row.setValue("id",temp.getString("id"));
			row.setValue("lecName",temp.get("lecturer") != null  ? temp.getString("lecturer") : "");
			row.setValue("type", temp.get("type") != null  ? temp.getString("type") : "");
			row.setValue("knowledgeRate",temp.get("knowledgeRate") != null  ? temp.getDouble("knowledgeRate") : "");
			row.setValue("attitudeRate",temp.get("attitudeRate") != null  ? temp.getDouble("attitudeRate") : "");
			row.setValue("interactionRate",temp.get("interactionRate") != null  ? temp.getDouble("interactionRate") : "");
			row.setValue("flexibleRate",temp.get("flexibleRate") != null  ? temp.getDouble("flexibleRate") : "");
			row.setValue("explainRate",temp.get("explainRate") != null  ? temp.getDouble("explainRate") : "");
			row.setValue("user",temp.get("user") != null  ? temp.getString("user") : "");
			row.setValue("name",temp.get("user") != null  ? temp.getString("user") : "");
			row.setValue("code",temp.get("ecode") != null  ? temp.getString("ecode") : "");
			
			row.setValue("avgTeacherRate",temp.get("avgTeacherRate") != null  ? temp.getString("avgTeacherRate") : "");		
			row.setValue("createtime",temp.get("createtime") != null  ? temp.getString("createtime") : "");

			oDataFilter.add(row);
		}
		
		//排序
		Comparator<Object> qRateComparator=null;
		//用户名称
		if(request.getParameter("sidx").toString().equals("avgTeacherRate")) {
			qRateComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					String t1= ((DataRow)o1).getValue("avgTeacherRate").toString();
					String t2= ((DataRow)o2).getValue("avgTeacherRate").toString();

					Double d1= !t1.isEmpty() ? Double.parseDouble(t1) : 0d;
					Double d2= !t2.isEmpty() ? Double.parseDouble(t2) : 0d;
					return d1.compareTo(d2);
				}
			};
		}
		
		if(qRateComparator != null  ){
			if(sortType.equals("desc")) {
				qRateComparator=qRateComparator.reversed();//降序
			}			
			oDataFilter.sort(qRateComparator);
		}

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < nTotalCount; ++i) {
			oDataRowList.add(oDataFilter.get(i));
		}


		return nTotalCount;
	}
	
	
	//查询当前人员所有审批过程中的课程申请表单
	public Set<String> getAllApplyingCourseSet(BaseDaoNoGenericsImp dao,String eid){
		Set<String> applyingCourseSet = new HashSet<String>();
		List<ApplyAddCourseTable>  tableList=dao.findByHQL("from ApplyAddCourseTable as TB where TB.state=0 and TB.employee.id = \'"+eid+"\'", ApplyAddCourseTable.class) ;//.findByHql("from ApplyAddCourseTable as C",ApplyAddCourseTable.class);
		if(tableList != null && tableList.size() > 0) {
			for(ApplyAddCourseTable table : tableList) {
				if(table.getCourse() != null) {
					applyingCourseSet.add(table.getCourse().getId());
				}
			}
		}
		return applyingCourseSet;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject saveOrUpdateOTSTrainTask(HttpServletRequest request) {
		String courseId=request.getParameter("courseId");
		String taskId=request.getParameter("taskId");
		String templateId = request.getParameter("templateId");

		Course course=dao.findById(courseId, Course.class);
		if(course.isPublish())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		}
		if(course.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		if (course.refStudyGroupHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0239"));
		}
		
		String fromTaskType=request.getParameter("fromTaskType");
		CourseTaskOTSTrain courseTaskOTS=new CourseTaskOTSTrain();
		if(fromTaskType != null && fromTaskType.equals("otsTrainPractice")) {
			courseTaskOTS=new CourseTaskOTSTrainPractice();
		}
				
		courseTaskOTS.setCreateTime(new Timestamp(System.currentTimeMillis()));
		boolean needConfirm=false;
		if (StringUtils.isNotBlank(templateId)) {
			trainWebServer.getMediator().updateOTSTrainTemp(templateId, "add", dao.getSession());
		}
		if (StringUtils.isNotBlank(taskId)) {
			courseTaskOTS=dao.findById(taskId, CourseTaskOTSTrain.class);
			needConfirm=courseTaskOTS.needConfirmCourseScore(course,request,"finishtype","startTime","endTime");
			if (StringUtils.isNotBlank(courseTaskOTS.getTemplateId()) &&
					!courseTaskOTS.getTemplateId().equals(templateId)) {
				trainWebServer.getMediator().updateOTSTrainTemp(courseTaskOTS.getTemplateId(), "delete", dao.getSession());
			}
		} else {
			course.getCourseTaskBaseList().add(courseTaskOTS);
			courseTaskOTS.setOwner(course);
		}
		courseTaskOTS.update(request, dao);
		this.updateCourseReport(dao.getSession(),course.getId(),null,null);
		return OperResult.onlyCreateResult(OperResult.Success,String.valueOf(needConfirm));
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryCourseOTSTrainList(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		String courseId =request.getParameter("courseid");
		Course  course = dao.findById(courseId, Course.class); 
		String nameFilter =request.getParameter("ename");
		List<Employee> employeeList = null;
		if(course.isPart() && course.getOwnerTrainClass() != null) {
		  employeeList=course.getOwnerTrainClass().getEmployeeMemberList(dao,true);			  
		} else {
			  employeeList=course.getEmployeeMemberList(dao,true);
		}
		
		if(nameFilter != null && !nameFilter.isEmpty())
		{
			List<Employee> tempResult  = new ArrayList<Employee>();
			for(Employee iter : employeeList )
			{
				if(iter.getName().contains(nameFilter))
				{
					tempResult.add(iter);
				}
			}
			employeeList = tempResult;
		}
		nTotalCount=employeeList.size();//人数
		
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,JSONObject> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByUser();
		 	
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		for( int index = 0 ;  index <  employeeList.size() ; index++ ) {
			Employee emp=employeeList.get(index);

			DataRow oRow = oTable.newRow();
			String eid = emp.getId();
			
			boolean hasKey=taskCourseTrainCfgSet.containsKey(eid);
			boolean isOnline =  hasKey ?  isStudentOnline(taskCourseTrainCfgSet.get(eid).getString("ip")) : false;
			if(hasKey && !isOnline) {
				task.clearMemberAllCfg(dao, dao.getSession(), emp.getId(), true,true);
				taskCourseTrainCfgSet.put(eid, task.getCourseTrainCfgByUser(eid));
			}
			
			oRow.setValue("id", eid);
 			oRow.setValue("ename", emp.getName()); 				
			oRow.setValue("ecode",  emp.getCode());
			oRow.setValue("project", task.getProject());
 			oRow.setValue("km", task.getKm()); 				
			oRow.setValue("hmi",  task.getHmi());
			oRow.setValue("maxSpeed", task.getMaxSpeed());
			oRow.setValue("conditions",  hasKey ? taskCourseTrainCfgSet.get(eid).getString("conditionArr") :"");
 			oRow.setValue("mulfuctions",  hasKey ? taskCourseTrainCfgSet.get(eid).getString("mulfunctionArr") :""); 	//这里区分故障
			oRow.setValue("examstate",  hasKey ? taskCourseTrainCfgSet.get(eid).getString("examstate") :""); ;//未参与考试，考试中，已考试，考试异常
			oRow.setValue("examPublishState",  hasKey ? taskCourseTrainCfgSet.get(eid).getString("examPublishState") :""); ;//未发布，发布成功，发布失败

			oRow.setValue("ip",  hasKey ? taskCourseTrainCfgSet.get(eid).getString("ip"):"");
			oRow.setValue("isonline",isOnline);	
			
			if(hasKey &&  taskCourseTrainCfgSet.get(eid).getString("examstate").equals(OTSTrainLearningState_enum.overcome.toString())) {
				CourseTaskAnswerBase answer=	course.getTargetTaskAnswer(taskId, eid);
				oRow.setValue("score", answer != null ? CommonHelper.roundNoOf(((CourseOTSTrainAnswer)answer).getCurrentScore() , 2) : 0);//考试成绩
			}else {
				oRow.setValue("score",  0);//考试成绩。需要answer中考试成绩

			}
			

			oDataRowFilter.add(oRow);
		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("ename"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("ename") != null ?  (o1.getValue("ename").toString()): "";
					String t2=  o2.getValue("ename") != null ? (o2.getValue("ename").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("ecode"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("ecode") != null ?  (o1.getValue("ecode").toString()): "";
					String t2=  o2.getValue("ecode") != null ? (o2.getValue("ecode").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		 
		if(request.getParameter("sidx").toString().equals("ip"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("ecode") != null ?  (o1.getValue("ecode").toString()): "";
					String t2=  o2.getValue("ecode") != null ? (o2.getValue("ecode").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		
 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}
	public JSONObject detectLocalEnviroment(HttpServletRequest request) {
		
		JSONObject respon = new JSONObject();
		
		respon.put("host","localClient");
		respon.put("type","detectLocalEnviroment");
		
		if(WsSessionManager.localServerAlive(request.getRemoteAddr())) {
			
			respon.put("state", 0);
		}else {
			respon.put("state", 1);
		}
		return respon;
	}
	public JSONObject downLocalEnviroment(HttpServletRequest request) {
		
		JSONObject respon=new JSONObject();
		
		respon.put("host","webClient");
		
		if(request.getHeader("User-Agent")!=null && request.getHeader("User-Agent").toLowerCase().contains("windows")){
			respon.put("path", GlobalInfo.getResourceUrl()+"//OTSData//OTSLocalServer-Setup.zip?id="+UUID.randomUUID().toString());
		}else{
			respon.put("path", GlobalInfo.getResourceUrl()+"//OTSData//OTSLocalServer-Setup.tar.gz?id="+UUID.randomUUID().toString());
		}

		respon.put("state",0);
		
		return respon;
	}
	
	public JSONObject queryOTSStandardSnapList(HttpServletRequest request) {


		String serverIP=GlobalInfo.getCloudOTSServerIP();
		String projectName = request.getParameter("projectName");
 
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("projectName", projectName);

		JSONObject paramObject = new JSONObject();
		paramObject.put("param", jsonObject.toString());

		JSONObject dataObj = HttpRequestUtil.httpPost(trainWebServer.getMediator().getOTSServerUrl(serverIP) + "cloudQueryOTStandardSnap", paramObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
		
		
		int nTotalCount =oArray.size();
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
		
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
		 Map<String,HashSet<String>> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByCfg(OTSTrainBase_enum.condition);
		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		for( int index = 0 ;  index <  oArray.size() ; index++ ) {
			JSONObject obj =oArray.getJSONObject(index);
			DataRow oRow = oTable.newRow();			
 			
			oRow.setValue("id", obj.getString("ID"));
			oRow.setValue("sname", obj.getString("Name"));
			oRow.setValue("type", obj.get("type")  != null ?  obj.getString("type") : "" );
			oRow.setValue("simultime", CommonHelper.getTargetTime( obj.getString("lSimuTime")));//年月日时分秒
 			oRow.setValue("members", CommonHelper.getFromStrFromSet(taskCourseTrainCfgSet.get(obj.getString("ID")), ",") );//下发成员			
			oRow.setValue("createtime", obj.getString("SnapshotTime"));//毫秒为单位
			oRow.setValue("desc", obj.getString("Desc"));
			oDataRowFilter.add(oRow);
		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("sname"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("sname")  != null ?  (o1.getValue("sname").toString()): "";
					String t2=  o2.getValue("sname") != null ? (o2.getValue("sname").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		 
		if(request.getParameter("sidx").toString().equals("simultime"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("simultime") != null ?  (o1.getValue("simultime").toString()): "";
					String t2=  o2.getValue("simultime") != null ? (o2.getValue("simultime").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		if(request.getParameter("sidx").toString().equals("createtime"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("createtime") != null ?  (o1.getValue("createtime").toString()): "";
					String t2=  o2.getValue("createtime") != null ? (o2.getValue("createtime").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}

	/*
	 * 下发工况、故障
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject publishOTSConfig(HttpServletRequest request) {
		
 		String ptype = request.getParameter("ptype") != null ? request.getParameter("ptype") :"" ;
		String projectName = request.getParameter("projectname") != null ? request.getParameter("projectname") :"" ;
		JSONArray groupsArr = request.getParameter("groups") != null ? JSONArray.parseArray(request.getParameter("groups")) : new JSONArray() ;
		JSONArray dataArr=new JSONArray();
		for(int i=0; i<groupsArr.size(); i++) {
			JSONObject obj =new JSONObject();
			obj.put("ID", groupsArr.getJSONObject(i).getString("id"));
			dataArr.add(obj);			
		}
		
		String eids = request.getParameter("eids");
		JSONArray dyary = JSONArray.parseArray(eids);

		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,JSONObject> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByUser();
		
	    String postMethod="";
	    JSONObject paramObject = new JSONObject();
		JSONObject jsonObject = new JSONObject();		

	    switch (ptype) {
	    case "0":{//工况
	    	postMethod="cloudLoadOTSSnapshot";
	    	jsonObject.put("snapshotID", dataArr.getJSONObject(0).getString("ID"));
			paramObject.put("param", jsonObject.toString());		
	    	break;
	    }
	    case "1":{//标准故障
	    	postMethod="cloudLoadOTSDiagnose";
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", dataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    case "2":{//高级故障通用故障
	    	postMethod="cloudReleaseOTSFault";
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", dataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    case "3":{//高级故障程度故障
	    	postMethod="cloudReleaseANAOTSFault";
	    	
	    	dataArr=new JSONArray();
			for(int i=0; i<groupsArr.size(); i++) {
				JSONObject obj =new JSONObject();
				obj.put("UUID", groupsArr.getJSONObject(i).getString("id"));
				dataArr.add(obj);			
			}
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", dataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    default:
	    	break;
	    }
	    
	    if(postMethod.isEmpty()) {
	 		return OperResult.CreateResult(OperResult.Failed);
	    }  
	    
	    String warMsg="";
	    
 		for (int i = 0; i < dyary.size(); ++i) {//遍历人员ids
 			String eid=dyary.getString(i);
   			JSONObject obj=taskCourseTrainCfgSet.get(eid);
 			String eip=obj != null ? obj.getString("ip") : null;//人员id
 			
 			if(eip != null && !eip.isEmpty() && isStudentOnline(eip)) {
 				
 				JSONObject result=this.trainWebServer.getMediator().postOTSTargetMethod(eip, postMethod, paramObject);
 				
 				//遍历绑定task CourseOTSTrainMemberCfg OTSTrainCfg OTSTrainBase之间的关系
 				for(int index= 0 ; index<groupsArr.size() ;index++) {
 					
 					String sid =groupsArr.getJSONObject(index).getString("id");
 					String sname =groupsArr.getJSONObject(index).getString("name");
 					String desc =groupsArr.getJSONObject(index).getString("desc");
 					String type =groupsArr.getJSONObject(index).getString("type");
 					
 					List<OTSTrainBase> newBaseList =dao.findByHQL("from OTSTrainBase as T where T.sid = \'"+sid+"\' and T.projectName = \'"+projectName+"\'  ",OTSTrainBase.class);
 					OTSTrainBase newBaseTmp =new OTSTrainBase();
 					if(newBaseList == null ||  newBaseList.size() == 0) {
 						
 						switch (ptype) {
 						case "0":{//工况
 							newBaseTmp=new OTSTrainCondition();	
 							break;
 						}
 						case "1":{//标准故障
 							newBaseTmp=new OTSTrainStandardFault();	
 							break;
 						}
 						case "2":{//高级故障通用故障
 							newBaseTmp=new OTSTrainAdvGenFault();	
 							break;
 						}
 						case "3":{//高级故障程度故障
 							newBaseTmp=new OTSTrainAdvDegreeFault();	
 							break;
 						}
 						default:
 							break;
 						}
 						newBaseTmp.setSid(sid);
 						newBaseTmp.setName(sname);
 						newBaseTmp.setSourceType(type);
 						newBaseTmp.setDesc(desc); 
 						newBaseTmp.setProjectName(projectName);
 						dao.save(newBaseTmp);
 					}else {
 						newBaseTmp=newBaseList.get(0);
 					}
 					Set<OTSTrainCfg>  OTSTrainCfgSet=task.getOtsTrainCfgSet();
 					if(OTSTrainCfgSet == null) {
 						task.setOtsTrainCfgSet(new HashSet<OTSTrainCfg>());
 					}

 					

 					Set<CourseOTSTrainMemberCfg>  courseOTSTrainMemberCfgSet=task.getCourseOTSTrainMemberCfgSet();
 					if(courseOTSTrainMemberCfgSet == null) {
 						task.setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
 					}

 					//判断人员配置类中是否包含指定的人员id
 					Map<String, CourseOTSTrainMemberCfg>  memberCfgMap = task.getAllMemberCfgMap();
 					for(int j= 0; j<dyary.size();j++) {//遍历要下发的学员
 						String eidObj= dyary.getString(j);
 						CourseOTSTrainMemberCfg newMemberCfg =null;
 						if(!memberCfgMap.containsKey(eidObj)) {//不包含人员信息的配置信息，则添加该信息
 							newMemberCfg = new CourseOTSTrainMemberCfg();
 							newMemberCfg.setCourseTaskBase(task);
 							newMemberCfg.setEmployee(dao.findById(eidObj, Employee.class));
 							dao.save(newMemberCfg);
 							task.getCourseOTSTrainMemberCfgSet().add(newMemberCfg);
 	 						
 						}else {
 							newMemberCfg = memberCfgMap.get(eidObj);
 						}
 						dao.update(newMemberCfg);
 						
 						OTSTrainCfg otsTrainCfg= task.hasOTSTrainBase(newBaseTmp,newMemberCfg);
 	 					if(otsTrainCfg == null) {
 	 						otsTrainCfg = new OTSTrainCfg();
 	 						otsTrainCfg.setCourseTaskBase(task);
 	 						otsTrainCfg.setOtsTrainBase(newBaseTmp);
 	 						task.getOtsTrainCfgSet().add(otsTrainCfg);
 	 					}
 						
 						Set<OTSTrainCfg> memberTrainCfgSet=newMemberCfg.getOtsTrainCfgSet();
 						if(!memberTrainCfgSet.contains(otsTrainCfg)) {
 							memberTrainCfgSet.add(otsTrainCfg);
 							otsTrainCfg.setOtsTrainMemberCfg(newMemberCfg);
 						}
 					} 		
 				}
 			}else {
 			   Employee cuser=	dao.findById(eid, Employee.class);
 			   if(warMsg.isEmpty()) {
 	 			  warMsg +=cuser.getName()+"("+cuser.getCode()+")";
 			   }else {
 	 			  warMsg +=","+cuser.getName()+"("+cuser.getCode()+")";
 			   }
 			}
		}
 		if(StringUtils.isNotBlank(warMsg)) {
 	 		return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_2201") + "："+warMsg+"，" + LangHelper.getMessage("x_0240"));
 		}else {
 	 		return OperResult.CreateResult(OperResult.Success);
 		}
	}
	/*
	 * 下发OTS考试
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject publishOTSExam(HttpServletRequest request) {

		JSONObject param=new JSONObject();
		param.put("projectName", request.getParameter("projectName"));
		param.put("subject", request.getParameter("subject"));
		param.put("subjectID", request.getParameter("subjectID"));
		param.put("remindertime", request.getParameter("remindertime"));
		param.put("examTime", request.getParameter("examTime"));
		param.put("examno", request.getParameter("examno"));
		param.put("hmi", request.getParameter("hmi"));
		param.put("taskID", request.getParameter("taskid"));
		param.put("reviewShow", request.getParameter("reviewShow"));
		param.put("canLoadSnapshot", request.getParameter("canLoadSnapshot"));
		param.put("canChangeKM", request.getParameter("canChangeKM"));
		param.put("canReplay", request.getParameter("canReplay"));
		param.put("subProcess", request.getParameter("subProcess"));
		param.put("dataConmmu", request.getParameter("dataConmmu"));
		param.put("maxSpeed", request.getParameter("maxSpeed"));
		JSONObject res=new JSONObject();
		try {
			param.put("taskIP",request.getServerName()+":"+CommonHelper.getServerPort(request));
			logger.warn(request.getServerName()+":"+CommonHelper.getServerPort(request));	
			
			Employee student = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
			param.put("studentName", student.getName());
			param.put("studentCode", student.getCode());
		} catch (Exception e) {
			e.printStackTrace();
		}
		res.put("param", param.toJSONString());
		JSONObject result=this.trainWebServer.getMediator().postOTSTargetMethod(request.getParameter("eip"), "cloudSetExam",res);

		//是否是云仿真任务的练习
		if (StringUtils.isNotBlank(request.getParameter("isOTSCloud"))) {
			return result;
		}

		CourseTaskBase task = dao.findById(request.getParameter("taskid"), CourseTaskBase.class);
		task.clearMemberAllCfg(dao,dao.getSession(),GlobalInfo.getUserInfo(),false,false);


		String eip=request.getParameter("eip");
		String taskId=request.getParameter("taskid");
		String  eid = GlobalInfo.getUserInfo();

		//创建调度任务，查询60次，每次间隔10秒的任务
		scheduledTask.runOrderTask((edao)->{
			boolean hasResult=false;

 			if(StringUtils.isNotBlank(eip) && isStudentOnline(eip)) {
			

				try(Session oSession = dao.openSession()){	
		            Transaction transaction = oSession.beginTransaction();

					CourseTaskOTSTrain otstask= dao.findById(oSession,taskId, CourseTaskOTSTrain.class);

					Map<String, CourseOTSTrainMemberCfg> taskCourseTrainCfgSet= otstask.getAllMemberCfgMap();

					Set<CourseOTSTrainMemberCfg>  courseOTSTrainMemberCfgSet=otstask.getCourseOTSTrainMemberCfgSet();
					if(courseOTSTrainMemberCfgSet == null) {
						otstask.setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
					}

					CourseOTSTrainMemberCfg newMemberCfg =null;
					if(!taskCourseTrainCfgSet.keySet().contains(eid)) {//不包含人员信息的配置信息，则添加该信息
						newMemberCfg = new CourseOTSTrainMemberCfg();
						newMemberCfg.setCourseTaskBase(otstask);
						newMemberCfg.setEmployee(dao.findById(oSession,eid, Employee.class));
						dao.save(oSession,newMemberCfg);
						otstask.getCourseOTSTrainMemberCfgSet().add(newMemberCfg);

					}else {
						newMemberCfg = taskCourseTrainCfgSet.get(eid);
					} 
					newMemberCfg.setIp(eip);
					newMemberCfg.setExamPublishState(OTSTrainPState_enum.publishSuccess);
					newMemberCfg.setExamState(OTSTrainLearningState_enum.starting);
					dao.update(oSession,newMemberCfg);
					
					 try {
						 transaction.commit();
					 } catch (Exception ep) {
						 transaction.rollback();
						 hasResult=true;//结束调度
					 }

				} catch (Exception e) {
					e.printStackTrace();
					logger.error("publishOTSExam "+e.getMessage());
				}
				hasResult=true;//结束调度
			}
			return hasResult;
		}, 60, 10);//10min的时间间隔

		return OperResult.CreateResult(OperResult.Success,result.toString());
	}

	/*
	 * 查询标准故障
	 * */
	public JSONObject queryOTSStandardFault(HttpServletRequest request) {

		String serverIP=GlobalInfo.getCloudOTSServerIP();
		String projectName = request.getParameter("projectName");
 
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("projectName", projectName);

		JSONObject paramObject = new JSONObject();
		paramObject.put("param", jsonObject.toString());

		JSONObject dataObj = HttpRequestUtil.httpPost(trainWebServer.getMediator().getOTSServerUrl(serverIP) + "cloudQueryOTSDiagnose", paramObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
				
		int nTotalCount =oArray.size();
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
		
		
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,HashSet<String>> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByCfg(OTSTrainBase_enum.standard_fault);
		
		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		for( int index = 0 ;  index <  oArray.size() ; index++ ) {
			JSONObject obj =oArray.getJSONObject(index);
			DataRow oRow = oTable.newRow();			
			oRow.setValue("id", obj.getString("ID"));
			oRow.setValue("name", obj.getString("name")); 
			oRow.setValue("desc", obj.getString("Desc")); 
			oRow.setValue("content", obj.getString("name")); 
			oRow.setValue("type", obj.getString("Type").equals("0") ? LangHelper.getMessage("z_0521") : LangHelper.getMessage("z_0522") ); 
			oRow.setValue("members", !taskCourseTrainCfgSet.isEmpty() ? CommonHelper.getFromStrFromSet(taskCourseTrainCfgSet.get(obj.getString("ID")), ",") : "");//下发成员

			oDataRowFilter.add(oRow);
		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("desc"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("desc") != null ?  (o1.getValue("desc").toString()): "";
					String t2=  o2.getValue("desc") != null ? (o2.getValue("desc").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("content"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("content") != null ?  (o1.getValue("content").toString()): "";
					String t2=  o2.getValue("content") != null ? (o2.getValue("content").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		
	}


	public JSONObject queryOTSAdvancedGeneralFault(HttpServletRequest request) {

		String serverIP=GlobalInfo.getCloudOTSServerIP();
		String projectName = request.getParameter("projectName");
 
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("projectName", projectName);

		JSONObject paramObject = new JSONObject();
		paramObject.put("param", jsonObject.toString());

		JSONObject dataObj = HttpRequestUtil.httpPost(trainWebServer.getMediator().getOTSServerUrl(serverIP) + "cloudQueryOTSFault", paramObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
				
		int nTotalCount =oArray.size();
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
		
		
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,HashSet<String>> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByCfg(OTSTrainBase_enum.advanced_general_fault);
		
		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		for( int index = 0 ;  index <  oArray.size() ; index++ ) {
			JSONObject obj =oArray.getJSONObject(index);
			DataRow oRow = oTable.newRow();			
			oRow.setValue("id", obj.getString("ID"));
			oRow.setValue("name", obj.getString("Name")); 
 			oRow.setValue("desc", obj.getString("Desc")); 
			oRow.setValue("type", AdvancedFault_Enum.values()[Integer.parseInt(obj.getString("Style"))].getpaperType()); 
			oRow.setValue("members", !taskCourseTrainCfgSet.isEmpty() ? CommonHelper.getFromStrFromSet(taskCourseTrainCfgSet.get(obj.getString("ID")), ",") : "");//下发成员

			oDataRowFilter.add(oRow);
		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("desc"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("desc") != null ?  (o1.getValue("desc").toString()): "";
					String t2=  o2.getValue("desc") != null ? (o2.getValue("desc").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		
	}


	public JSONObject queryOTSAdvancedDegreeFault(HttpServletRequest request) {

		String serverIP=GlobalInfo.getCloudOTSServerIP();
		String projectName = request.getParameter("projectName");
 
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("projectName", projectName);

		JSONObject paramObject = new JSONObject();
		paramObject.put("param", jsonObject.toString());

		JSONObject dataObj = HttpRequestUtil.httpPost(trainWebServer.getMediator().getOTSServerUrl(serverIP) + "cloudQueryOTSANAFault", paramObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
				
		int nTotalCount =oArray.size();
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
		
		
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,HashSet<String>> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByCfg(OTSTrainBase_enum.advanced_degree_fault);
		
		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();
		for( int index = 0 ;  index <  oArray.size() ; index++ ) {
			JSONObject obj =oArray.getJSONObject(index);
			DataRow oRow = oTable.newRow();			
			oRow.setValue("id", obj.getString("UUID"));
			oRow.setValue("name", obj.getString("Name")); 
 			oRow.setValue("desc", obj.getString("Desc")); 
			oRow.setValue("type", AdvancedFault_Enum.values()[Integer.parseInt(obj.getString("DataType"))].getpaperType()); 
			oRow.setValue("members", !taskCourseTrainCfgSet.isEmpty() ? CommonHelper.getFromStrFromSet(taskCourseTrainCfgSet.get(obj.getString("UUID")), ",") : "");//下发成员

			oDataRowFilter.add(oRow);
		}
 		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("desc"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("desc") != null ?  (o1.getValue("desc").toString()): "";
					String t2=  o2.getValue("desc") != null ? (o2.getValue("desc").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		
	}


	//查询活动故障
	public JSONObject queryOTSEffectFault(HttpServletRequest request) {
				
		int nTotalCount =0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
				
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
 
		Map<OTSTrainBase, HashSet<Employee>>  otsTrainCfgMap =task.getAllFaultsInTask();	    
 		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();    
	    	    
		
		for(OTSTrainBase  trainBase : otsTrainCfgMap.keySet() ) {

			HashSet<Employee> userInfoSet=otsTrainCfgMap.get(trainBase);
			HashSet<String> userDescSet=new HashSet<String>();//人员描述
			HashSet<String> userIdSet =new HashSet<String>();//人员id
			for(Employee emp : userInfoSet) {
				userDescSet.add( emp.getName()+"("+emp.getCode()+")");
				userIdSet.add( emp.getId());
			}
			

			DataRow oRow = oTable.newRow();			
			oRow.setValue("id", trainBase.getSid());
			oRow.setValue("name",trainBase.getName()); 
			oRow.setValue("desc",trainBase.getDesc()); 
			oRow.setValue("type", trainBase.getSourceType()); 
			oRow.setValue("members", CommonHelper.getFromStrFromSet(userDescSet, ",") );//下发成员
			//oRow.setValue("memberids", CommonHelper.getFromStrFromSet(userIdSet, ",") );//下发成员
			
			String ptype="1";
			switch (trainBase.getTrainType()) {
			case condition:{
				ptype="0";
				break;
			}
			case standard_fault:{
				ptype="1";
				break;
			}
			case advanced_general_fault:{
				ptype="2";
				break;
			}
			case advanced_degree_fault:{
				ptype="3";
				break;
			}
			default:
				break;
			}
			oRow.setValue("ptype", ptype); 
			oDataRowFilter.add(oRow);
		}
		nTotalCount=oDataRowFilter.size();
		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("desc"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("desc") != null ?  (o1.getValue("desc").toString()): "";
					String t2=  o2.getValue("desc") != null ? (o2.getValue("desc").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	
	/*
	 * 取消下发故障
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject cancelOTSConfig(HttpServletRequest request) {
		
 		String ptype = request.getParameter("ptype") != null ? request.getParameter("ptype") :"" ;
		String projectName = request.getParameter("projectname") != null ? request.getParameter("projectname") :"" ;
		JSONArray groupsArr = request.getParameter("groups") != null ? JSONArray.parseArray(request.getParameter("groups")) : new JSONArray() ;
		JSONArray faultDataArr=new JSONArray();//记录要下发的故障集合
		for(int i=0; i<groupsArr.size(); i++) {
			JSONObject obj =new JSONObject();
			obj.put("ID", groupsArr.getJSONObject(i).getString("id"));
			faultDataArr.add(obj);			
		}
		
		String eids = request.getParameter("eids");
		JSONArray studentArray = JSONArray.parseArray(eids);//记录人员id集合

		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
	    Map<String,JSONObject> taskCourseTrainCfgSet= task.getCourseAllTrainCfgByUser();
		
	    String postMethod="";
	    JSONObject paramObject = new JSONObject();
		JSONObject jsonObject = new JSONObject();		

	    switch (ptype) {
	    case "1":{//标准故障
	    	postMethod="cloudCancelOTSDiagnose";
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", faultDataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    case "2":{//高级故障通用故障
	    	postMethod="cloudCancelOTSFault";
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", faultDataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    case "3":{//高级故障程度故障
	    	postMethod="cloudCancelANAOTSFault";
	    	
	    	faultDataArr=new JSONArray();
			for(int i=0; i<groupsArr.size(); i++) {
				JSONObject obj =new JSONObject();
				obj.put("UUID", groupsArr.getJSONObject(i).getString("id"));
				obj.put("ID", groupsArr.getJSONObject(i).getString("id"));
				faultDataArr.add(obj);			
			}
	    	jsonObject.put("projectName", projectName);
	    	jsonObject.put("data", faultDataArr);
			paramObject = new JSONObject();
			paramObject.put("param", jsonObject.toString());
	    	break;
	    }
	    default:
	    	break;
	    }
	    
	    if(postMethod.isEmpty()) {
	 		return OperResult.CreateResult(OperResult.Failed);
	    }  
	    
	    String warMsg="";
	    
 		for (int i = 0; i < studentArray.size(); ++i) {//遍历人员ids
 			String eid=studentArray.getString(i);
   			JSONObject obj=taskCourseTrainCfgSet.get(eid);
   			String eip=obj != null ? obj.getString("ip") : null;//人员id
 			
 			if(eip != null && !eip.isEmpty() && isStudentOnline(eip)) {
 				
 				JSONObject result=this.trainWebServer.getMediator().postOTSTargetMethod(eip, postMethod, paramObject);
 				
 				//遍历解除绑定task CourseOTSTrainMemberCfg OTSTrainCfg OTSTrainBase之间的关系
 				for(int index= 0 ; index<faultDataArr.size() ;index++) {
 					
 					String sid =faultDataArr.getJSONObject(index).getString("ID");
  					 					
 					 List<OTSTrainBase> newBaseList =dao.findByHQL("from OTSTrainBase as T where T.sid = \'"+sid+"\' and T.projectName = \'"+projectName+"\'  ",OTSTrainBase.class);
 				     OTSTrainBase newBase=null;
 				     if(newBaseList == null || newBaseList.size() == 0) {
 				    	continue;	
 					 }else {
 						newBase = newBaseList.get(0);
 					 }
 				      					
 					Set<OTSTrainCfg>  OTSTrainCfgSet=task.getOtsTrainCfgSet();
 					if(OTSTrainCfgSet == null) {
 						task.setOtsTrainCfgSet(new HashSet<OTSTrainCfg>());
 					}

 					{


 						Set<CourseOTSTrainMemberCfg>  courseOTSTrainMemberCfgSet=task.getCourseOTSTrainMemberCfgSet();
 						if(courseOTSTrainMemberCfgSet == null) {
 							task.setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
 						}

 						//判断人员配置类中是否包含指定的人员id
 						Map<String, CourseOTSTrainMemberCfg>  memberCfgMap = task.getAllMemberCfgMap();
 						{

 							CourseOTSTrainMemberCfg newMemberCfg =memberCfgMap.get(eid);
 							if(newMemberCfg != null) {
 								Set<OTSTrainCfg> memberTrainCfgSet=newMemberCfg.getOtsTrainCfgSet();

 								OTSTrainCfg otsTrainCfg= task.hasOTSTrainBase(newBase,newMemberCfg);
 								if(otsTrainCfg != null) {

 									task.getOtsTrainCfgSet().remove(otsTrainCfg);
 									otsTrainCfg.setCourseTaskBase(null);

 									if(memberTrainCfgSet.contains(otsTrainCfg)) {
 										memberTrainCfgSet.remove(otsTrainCfg);
 										otsTrainCfg.setOtsTrainMemberCfg(null);
 									}
 									dao.delete(otsTrainCfg);
 								}
 							} 

 						} 		
 					}
 				}
 			}  else {
 				Employee cuser=	dao.findById(eid, Employee.class);
 				if(warMsg.isEmpty()) {
 					warMsg +=cuser.getName()+"("+cuser.getCode()+")";
 				}else {
 					warMsg +=","+cuser.getName()+"("+cuser.getCode()+")";
 				}
 			}
		}

 		if(StringUtils.isNotBlank(warMsg)) {
 			return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_2201") + "："+warMsg+"，" + LangHelper.getMessage("x_0241"));
 		}else {
 			return OperResult.CreateResult(OperResult.Success);
 		}
	}
	/*
	 * 判断学员是否在线考试
	 * */
	public boolean isStudentOnline(String eip) {
		
		return CommonHelper.isStudentOnline(this.trainWebServer.getMediator() , eip);
		
	}
 
	/**
	 * 查询OTS培训任务
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryStudentOTSTrain(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		String taskId = request.getParameter("taskid");
		if (StringUtils.isNotBlank(taskId)) {
			CourseTaskOTSTrain courseTaskOTSTrain = dao.findById(taskId, CourseTaskOTSTrain.class);
			JSONObject temp = new JSONObject();
			courseTaskOTSTrain.getJsonData(temp, request);
			resultObj.put("data", temp);
		}
		return resultObj;
	}
	@Autowired
	private ScheduledTask scheduledTask;
	

	/*
	 * 实时获取到学员成绩,麒麟环境学员证交卷调用的
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject synGainStudentOTSScore( HttpServletRequest request ,Map<String, Object> info) {

		String eid=info.get("ecode") != null ? info.get("ecode").toString() : "";
		String taskId = info.get("taskid") != null ? info.get("taskid").toString() : ""; 
		if(StringUtils.isBlank(taskId) || StringUtils.isBlank(eid)){
			logger.info("synGainStudentOTSScore error: taskId  is null or taskId is null");
			return OperResult.CreateResult(OperResult.Failed,"taskId  is null or taskId is null");
		}

		
		String realIP=CommonHelper.getRealIp(request);
		CourseTaskOTSTrain courseTask =dao.findById(taskId, CourseTaskOTSTrain.class);
		logger.info("courseTask " + (courseTask == null));
		if (courseTask == null) {
			logger.info("ots仿真任务执行地方");
			// Linux系统OTS仿真任务成绩缓存调用的是这里
			//this.trainWebServer.getMediator().pushOTSScore(request, info);
			return OperResult.CreateResult(OperResult.Success);
		}
		Course course = courseTask.getOwner();
		Employee employee=dao.findById(eid, Employee.class);

		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());

		String lastOTSExamID= courseTask.getLastOTSRecordId(employee);

		JSONArray oArray = new JSONArray();
		try{				

			if(employee == null) {
				logger.info("synGainStudentOTSScore error: employee is null");
				return OperResult.CreateResult(OperResult.Failed,"employee is null");
			}

			JSONObject extraParam = new JSONObject();
			extraParam.put("userid",eid);
			extraParam.put("ecode",eid);
			extraParam.put("courseid",courseTask.getOwner().getId());
			extraParam.put("taskid",taskId);
			extraParam.put("examo",courseTask.getScene());

			JSONObject oParam = new JSONObject();
			getFilterData((CourseTaskOTSTrain)courseTask,oParam,extraParam);//人员查询参数
			JSONObject oJson =   HttpRequestUtil.httpPost(this.trainWebServer.getMediator().getOTSServerUrl(serverIP) + "WebQueryScoreCache", oParam, false) ;
			logger.info("synGainStudentOTSScore receive:"+oJson);
			if(oJson != null && oJson.getJSONArray("data") != null && oJson.getJSONArray("data").size() > 0 ) {					
				oArray = oJson.getJSONArray("data");
				JSONObject studentObj=oArray.getJSONObject(0);//获取第一条记录	

				String currentExamID=studentObj.getString("id");
				if(StringUtils.isNotBlank(lastOTSExamID) && currentExamID.equals(lastOTSExamID)) {//和上一次的考试成绩id相同，则退出当前操作
					logger.info("synGainStudentOTSScore error: currentExamID equals lastOTSExamID");
					return OperResult.CreateResult(OperResult.Failed,"currentExamID equals lastOTSExamID");
				}

				JSONObject oDetailParam = new JSONObject();
				JSONArray jsonArr=new JSONArray();
				jsonArr.add(currentExamID);
				JSONObject examObject =new JSONObject();
				examObject.put("examids",jsonArr.toString());
				oDetailParam.put("param", examObject.toString());
				//查询记录下的详情步骤
				JSONObject oDetailJson =  HttpRequestUtil.httpPost(this.trainWebServer.getMediator().getOTSServerUrl(serverIP) + "WebQueryScoreDetail", oDetailParam, false);
				JSONArray oDetailArray = new JSONArray();
				if(oDetailJson != null && oDetailJson.getJSONArray("data") != null && oDetailJson.getJSONArray("data").size() > 0) {
					oDetailArray = oDetailJson.getJSONArray("data");//获取考试详情的记录
				}

				Map<String, String[] > requestMap = new HashMap<String, String[] >();

				String userToken = TokenUtil.getToken(eid);
				
				requestMap.put("token", new String[] {userToken});
				requestMap.put("courseid", new String[] {course.getId()});
				requestMap.put("taskid", new String[] {taskId});
				requestMap.put("scoreRecord",new String[] { studentObj.toJSONString()});
				requestMap.put("detailOperation", new String[] { oDetailArray.toJSONString()});		
				
				
				JSONObject ret = new JSONObject();
				ret.put("token",userToken );
				ret.put("userId", eid);
				String strKey =   ret.getString("token");
				redisStringUtil.set(strKey, ret.toJSONString() , RedisUtilBase.ONEDAY);
				GlobalInfo.updateThreadLocal(ret);

				//缓存中的id
				String taskid = UUID.randomUUID().toString();
				Map<String, Object > data = new HashMap<String, Object>();

				data.put("taskid", taskid);
				data.put("data", requestMap);
				subTask(realIP,taskId, data);
				return OperResult.CreateResult(OperResult.Success);
			}
		} catch (Exception e) {
			logger.error("synGainStudentOTSScore"+e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Failed,"finished");
	}
	
	/*
	 * 轮询查询学员成绩
	 * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject gainStudentOTSTrainResult( HttpServletRequest request ,Map<String, Object> info) {
			
		String realIP=CommonHelper.getRealIp(request);
		String taskId = info.get("taskid").toString();
		CourseTaskOTSTrain courseTask =dao.findById(taskId, CourseTaskOTSTrain.class);
 				
		Course course = courseTask.getOwner(); 
		Employee employee=dao.findById(info.get("ecode").toString(), Employee.class);

		Object lock = new Object();	
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
			
		final String lastOTSExamID= courseTask.getLastOTSRecordId(employee);
		//创建调度任务，查询20次，每次间隔3秒的任务
		scheduledTask.runOrderTask((edao)->{
			JSONArray oArray = new JSONArray();
			boolean hasResult=false;
			try{				
				
				String eid=info.get("ecode") != null ? info.get("ecode").toString() : "";
				
				if(employee == null) {
					return hasResult;
				}
				
				JSONObject extraParam = new JSONObject();
				extraParam.put("userid",eid);
				extraParam.put("ecode",info.get("ecode").toString());
				extraParam.put("courseid",courseTask.getOwner().getId());
				extraParam.put("taskid",info.get("taskid").toString());
				extraParam.put("examo",courseTask.getScene());
				
				JSONObject oParam = new JSONObject();
				getFilterData((CourseTaskOTSTrain)courseTask,oParam,extraParam);//人员查询参数
				JSONObject oJson =   HttpRequestUtil.httpPost(this.trainWebServer.getMediator().getOTSServerUrl(serverIP) + "WebQueryScoreCache", oParam, false) ;
				logger.info("gainStudentOTSTrainResult"+oJson);
				if(oJson != null && oJson.getJSONArray("data") != null && oJson.getJSONArray("data").size() > 0 ) {					
					oArray = oJson.getJSONArray("data");
					JSONObject studentObj=oArray.getJSONObject(0);//获取第一条记录	
					
					
						
					String currentExamID=studentObj.getString("id");
					if(StringUtils.isNotBlank(lastOTSExamID) && currentExamID.equals(lastOTSExamID)) {//和上一次的考试成绩id相同，则退出当前操作
						return false;
					}
					
					JSONObject oDetailParam = new JSONObject();
					JSONArray jsonArr=new JSONArray();
					jsonArr.add(currentExamID);
					JSONObject examObject =new JSONObject();
					examObject.put("examids",jsonArr.toString());
					oDetailParam.put("param", examObject.toString());
					//查询记录下的详情步骤
					JSONObject oDetailJson =   HttpRequestUtil.httpPost(this.trainWebServer.getMediator().getOTSServerUrl(serverIP) + "WebQueryScoreDetail", oDetailParam, false);
					JSONArray oDetailArray = new JSONArray();
					if(oDetailJson != null && oDetailJson.getJSONArray("data") != null && oDetailJson.getJSONArray("data").size() > 0) {
						oDetailArray = oDetailJson.getJSONArray("data");//获取考试详情的记录
					}
 
					Map<String, String[] > requestMap = new HashMap<String, String[] >();
					
					JSONObject ret = new JSONObject();
					ret.put("token", TokenUtil.getToken(eid));
					ret.put("userId", eid);
					String strKey =   ret.getString("token");
					redisStringUtil.set(strKey, ret.toJSONString() , RedisUtilBase.ONEWEEK);
					GlobalInfo.updateThreadLocal(ret);
					
					requestMap.put("token", new String[] {GlobalInfo.getToken()});
					requestMap.put("courseid", new String[] {course.getId()});
					requestMap.put("taskid", new String[] {taskId});
					requestMap.put("scoreRecord",new String[] { studentObj.toJSONString()});
					requestMap.put("detailOperation", new String[] { oDetailArray.toJSONString()});			
										
					//缓存中的id
					String taskid = UUID.randomUUID().toString();
					Map<String, Object > data = new HashMap<String, Object>();

					data.put("taskid", taskid);
					data.put("data", requestMap);
					
					synchronized(lock)
					{
						subTask(realIP,taskId, data);
						hasResult=true;//结束调度
						return hasResult;
					}
					
					
				}
			} catch (Exception e) {
				logger.error("gainStudentOTSTrainResult"+e.getMessage());
			}
			
			return hasResult;
		}, 120, 10);//20min的时间间隔
		
 		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 构造OTS培训的过滤条件
	 * JSONObject extraParam:{
	 * "userid":"人员id",
	 * "ecode":"人员编号",
	 * "courseid":"课程id",
	 * "taskid":"任务id" 
	 * }
	 * 
	 */
	 public JSONObject getFilterData(CourseTaskOTSTrain courseTask,JSONObject oParam ,JSONObject extraParam) {
			JSONObject data = new JSONObject();
			JSONArray employeeids =new JSONArray();
 			employeeids.add(extraParam.getString("ecode"));
			data.put("employeeids", employeeids.toString());
			 			
			String project = courseTask.getProject();// request.getParameter("project");
			String km = courseTask.getKm();//request.getParameter("km");
			
			JSONArray filtersArr=new JSONArray();
			
			JSONObject proObject =new JSONObject();
			proObject.put("project", project);
			JSONArray kmArr=new JSONArray();
			kmArr.add(km);	
			proObject.put("km", kmArr.toJSONString());
			filtersArr.add(proObject);
			
			data.put("filters",filtersArr.toJSONString());
			
			int nRowsCount = Integer.MAX_VALUE;//TableHelper.parseRows(request);
			int nStartIndex = 0;//TableHelper.parseStartIndex(request );
			nStartIndex=0;//nStartIndex/nRowsCount;

			data.put("page", nStartIndex);
			data.put("rows", nRowsCount);
			
			data.put("sord", "desc");
			data.put("sidx", "start");
			
//			data.put("ecode", extraParam.getString("ecode"));
//			data.put("courseid", extraParam.getString("courseid"));
//			data.put("examo", extraParam.getString("examo"));				
			data.put("taskid", extraParam.getString("taskid"));
			oParam.put("param", data.toString());
			return oParam;
	   }
	   
	 
	 /*
	  * 配置学员的ip
	  * */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject configStudentStationIP(HttpServletRequest request) {

		 String  taskId =request.getParameter("taskid");
		 String  eid =request.getParameter("eid");
		 String  eip =request.getParameter("eip");

		 CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);

		 Map<String, CourseOTSTrainMemberCfg> taskCourseTrainCfgSet= task.getAllMemberCfgMap();

		 Set<CourseOTSTrainMemberCfg>  courseOTSTrainMemberCfgSet=task.getCourseOTSTrainMemberCfgSet();
		 if(courseOTSTrainMemberCfgSet == null) {
			 task.setCourseOTSTrainMemberCfgSet(new HashSet<CourseOTSTrainMemberCfg>());
		 }

		 CourseOTSTrainMemberCfg newMemberCfg =null;
		 if(!taskCourseTrainCfgSet.keySet().contains(eid)) {//不包含人员信息的配置信息，则添加该信息
			 newMemberCfg = new CourseOTSTrainMemberCfg();
			 newMemberCfg.setCourseTaskBase(task);
			 newMemberCfg.setEmployee(dao.findById(eid, Employee.class));
			 dao.save(newMemberCfg);
			 task.getCourseOTSTrainMemberCfgSet().add(newMemberCfg);
			
		 }else {
			 newMemberCfg = taskCourseTrainCfgSet.get(eid);
		 } 
		 newMemberCfg.setIp(eip);
		 newMemberCfg.setExamPublishState(OTSTrainPState_enum.publishSuccess);
		 newMemberCfg.setExamState(OTSTrainLearningState_enum.starting);
		 dao.update(newMemberCfg);
		
		 return OperResult.CreateResult(OperResult.Success);
	 }
	
	 /*
	  *查询OTS培训任务下的任务详情
	  * */
	 public JSONObject queryOTSTrainScoreDetail(HttpServletRequest request) {
 
		 List<DataRow> scoreDataRow=new ArrayList<DataRow>();
		Integer totalCount =this.queryOTSTrainScoreDetailInner(request,scoreDataRow,true,"");
		 
		DataTable oTable = TableHelper.CreateTable(request);
 
		 SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		for(DataRow row : scoreDataRow) {
			
			DataRow oRow = oTable.newRow();
  
			 oRow.setValue("eid", row.getValue("eid").toString());
			 oRow.setValue("ename",row.getValue("ename").toString()); 
			 oRow.setValue("studytime", row.getValue("studytime").toString());
			 
			 oRow.setValue("SignImg",row.getValue("SignImg")!=null?row.getValue("SignImg").toString():"");	
			 oRow.setValue("escore", row.getValue("escore").toString());
			 oRow.setValue("state", row.getValue("state").toString());
			 oRow.setValue("process", row.getValue("process").toString());
			 oRow.setValue("courseid", row.getValue("courseid").toString());
			 oRow.setValue("coursename", row.getValue("coursename").toString());
			 oRow.setValue("taskid", row.getValue("taskid").toString());
			 oRow.setValue("taskname", row.getValue("taskname").toString());
			 
			 oRow.setValue("examid", row.getValue("examid").toString());
			 oRow.setValue("start", sdf.format(Long.parseLong(row.getValue("start").toString())));
			 oRow.setValue("end", sdf.format(Long.parseLong(row.getValue("end").toString())));
			 oRow.setValue("name", row.getValue("name").toString());
			 oRow.setValue("code", row.getValue("ecode").toString());
			 oRow.setValue("km", row.getValue("km").toString());
			 oRow.setValue("project", row.getValue("project").toString());
			 oRow.setValue("totalScore", row.getValue("totalScore").toString());
			 oRow.setValue("score", row.getValue("score").toString());				
			 oRow.setValue("stationNo",row.getValue("stationNo").toString());
			 oRow.setValue("examno", row.getValue("examno").toString());
			 oRow.setValue("pecent", row.getValue("pecent").toString());
			 oRow.setValue("answerid", row.getValue("answerid").toString());

			 oTable.addRow(oRow);
		 }
		 
		 //返回员工人数，构造前端列格的参数
		 return TableHelper.createJsonFromTable(request, oTable, totalCount);

	 }
	
	 /*
	  *查询OTS培训任务下的任务详情
	  *
	  *@needPage : 是否需要分页
	  * */
	 public Integer queryOTSTrainScoreDetailInner(HttpServletRequest request, List<DataRow> scoreDataRow,boolean needPage,String redisTag) {
		 
		  String str = CommonHelper.createParamStr(request);
 			
		  String taskid = needPage ? request.getParameter("taskid") : request.getAttribute("taskid").toString();
		  
		  String qkey = "queryOTSTrainScoreDetailInner" + str+"_"+taskid+"_"+redisTag;
		  
		  //关联缓存变更
		  String refKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CourseTaskPanoAnswer.class.getSimpleName(), "courseOTSTask_"+taskid);
		  this.redisStringUtil.createRefKey(refKey, qkey);	  

			 // 分页
			 int nRowsCount = TableHelper.parseRows(request);//需要的数量
			 int nStartIndex = TableHelper.parseStartIndex(request );

			 boolean allData= StringUtils.isNotBlank(request.getParameter("allData")) ;
			 
			 if(allData) {//返回全部的数据
				  nRowsCount = Integer.MAX_VALUE;
				  nStartIndex = 0;
			 }

		  String result = this.redisStringUtil.get(qkey, RedisUtilBase.ONEDAY, (dao) -> {
		 
		 
		 
		 String sname=request.getParameter("ename");

		 int memberCount=0;
		 int studetnTaskState=0;//记录学员的培训情况

		 CourseTaskBase courseTaskBase=courseTaskBaseDao.findById(taskid);
		 Course course=courseTaskBase.getOwner();

		 //JSONObject dyAllRet = this.trainWebServer.getMediator().getAllEmployeeData(dao.getSession());	

		 String strFilterAdminCourse= request.getParameter("strFilterAdminCourse");
		 //获取课程下的学员
		 List<Employee> tempList =  course.getEmployeeMemberList(dao.getSession(),dao,true,strFilterAdminCourse);

		 //过滤用户名
		 List<Employee> trainClassMembers =tempList != null ?  tempList.stream().filter(c -> ( !c.getDeleted() && ( StringUtils.isBlank(sname) || c.getName().contains(sname)))).collect(Collectors.toList())
				 : new ArrayList<Employee>() ;
		 Set<Employee> allCourseTargetMembers = new HashSet<Employee>();
		 // 过滤员工、部门、访客姓名、访客公司
		 if (StringUtils.isAllBlank(request.getParameter("employeeids"), request.getParameter("visitorids"), request.getParameter("depids"), request.getParameter("companyids"))) {
			 allCourseTargetMembers.addAll(trainClassMembers);
		 } else {
			 if (StringUtils.isNotBlank(request.getParameter("employeeids"))) {
				 List<String> employeeidsList = Arrays.asList(request.getParameter("employeeids").split(","));
				 List<Employee> fmemberList = trainClassMembers.stream().filter(c-> employeeidsList.contains(c.getId())).collect(Collectors.toList());	 
				 allCourseTargetMembers.addAll(fmemberList);
			 }
			 if (StringUtils.isNotBlank(request.getParameter("visitorids"))) {
				 List<String> visitoridList = Arrays.asList(request.getParameter("visitorids").split(","));
				 List<Employee> fmemberList = trainClassMembers.stream().filter(c-> visitoridList.contains(c.getId())).collect(Collectors.toList());
				 allCourseTargetMembers.addAll(fmemberList);
			 }
			 if (StringUtils.isNotBlank(request.getParameter("depids"))) {
				 List<String> depidsList = Arrays.asList(request.getParameter("depids").split(","));
				 List<Employee> fmemberList = trainClassMembers.stream().filter(c-> depidsList.contains(c.getDepartment().getId())).collect(Collectors.toList());
				 allCourseTargetMembers.addAll(fmemberList); 
			 }
			 if (StringUtils.isNotBlank(request.getParameter("companyids"))) {
				 List<String> companyids = Arrays.asList(request.getParameter("companyids").split(","));
				 List<Employee> fmemberList = trainClassMembers.stream().filter(c-> companyids.contains(c.getDepartment().getId())).collect(Collectors.toList());
				 allCourseTargetMembers.addAll(fmemberList);
			 }
		 }

		 //有效的课程答案
		 List<CourseMemberAnswer> effectiveTrainClassMembers = new ArrayList<CourseMemberAnswer>();
		 for (Employee eiter : allCourseTargetMembers) {
			 //获取该用户的所有培训情况列表
			 List<CourseMemberAnswer> efMember = course.getCourseMemberAnswerList().stream().filter(c -> c.getEmployee().getId().equals(eiter.getId())
					 && c.getAnswerBase(taskid) != null
					 ).collect(Collectors.toList());
			 if(efMember != null && efMember.size()  > 0) {
				 effectiveTrainClassMembers.addAll(efMember);
			 }
		 }

		 JSONArray allDataRow =new JSONArray();
		Timestamp compareStartTime=StringUtils.isNotBlank(request.getParameter("starttime")) ? Timestamp.valueOf(request.getParameter("starttime") + " 00:00:00") : Timestamp.valueOf("1970-01-01 00:00:00");
		Timestamp compareEndTime=StringUtils.isNotBlank(request.getParameter("endtime")) ? Timestamp.valueOf(request.getParameter("endtime") + " 23:59:59") : Timestamp.valueOf("3999-12-31 23:59:59");
		 for (int i=0 ;i< effectiveTrainClassMembers.size() ;i++) { 

			 CourseMemberAnswer cMmAnswer = effectiveTrainClassMembers.get(i);

			 Employee eiter = cMmAnswer.getEmployee();

			 JSONObject oRow =new  JSONObject();

			 studetnTaskState=-1;

			 CourseOTSTrainAnswer courseTaskAnswerBase = (CourseOTSTrainAnswer) cMmAnswer.getAnswerBase(taskid);

			 oRow.put("eid", eiter.getId());
			 oRow.put("ename", eiter.getName());

			 int process=courseTaskAnswerBase.getProcess();

			 oRow.put("studytime", courseTaskAnswerBase.getUseTime());
			 if(courseTaskAnswerBase.getSignImgServerPath() != null && !courseTaskAnswerBase.getSignImgServerPath().isEmpty())
			 {
				 String strTemp = DistributionBaseMgr.getPreViewUrl(request, courseTaskAnswerBase.getSignImgServerPath()) ;
				 if(!strTemp.isEmpty()){//判断文件是否存在
					 oRow.put("SignImg",strTemp);	
				 }
			 }

			 if(process==100) {
				 studetnTaskState=1;

				 if(courseTaskBase.getType().equals(CourseTaskType_enum.otstraintask.toString()) || 
						 courseTaskBase.getType().equals(CourseTaskType_enum.otstraintaskpractice.toString())){
					 oRow.put("escore", courseTaskAnswerBase.getCurrentScore());						 
				 }else{
					 oRow.put("escore", "--");
				 }
			 }

			 oRow.put("state", studetnTaskState);
			 oRow.put("process", process);

			 oRow.put("courseid", course.getId());
			 oRow.put("coursename", course.getName());
			 oRow.put("coursecode", course.getCode());
			 oRow.put("taskid", courseTaskBase.getId());
			 oRow.put("taskname", courseTaskBase.getTitle());
			 oRow.put("taskName", courseTaskBase.getTitle());
			 JSONObject oTemp=  JSONObject.parseObject(courseTaskAnswerBase.getScoreRecord());//获取成绩记录
			 if(oTemp == null ||  oTemp.isEmpty()) {
				 continue;
			 }

			 oRow.put("examid", oTemp.get("id"));

			 Date startDate = new Date(oTemp.getLong("start"));
			 Date endDate = new Date(oTemp.getLong("end"));
			 if (startDate.before(compareStartTime) || endDate.after(compareEndTime)) {
				 continue;
			 }
			 oRow.put("start", startDate);
			 oRow.put("end", endDate);

			 JSONArray oEmployeeIDSAry = JSONArray.parseArray(oTemp.getString("employeeids"));
			 String strEmployeeTemp = "";
			 String strEmployeeCodeTemp = "";
			 for (int j = 0; j < oEmployeeIDSAry.size(); ++j) {
				Employee dyRet = dao.findById(oEmployeeIDSAry.getString(j), Employee.class);
				if (dyRet == null) {
					continue;
				}
				if (strEmployeeTemp == "") {
					strEmployeeTemp = dyRet.getName();
					strEmployeeCodeTemp = dyRet.getCode();
				} else {
					strEmployeeTemp += "," + dyRet.getName();
					strEmployeeCodeTemp += "," + dyRet.getCode();
				}
			 }
			// 工程
			if (StringUtils.isNotBlank(request.getParameter("project")) && !oTemp.get("project").equals(request.getParameter("project"))) {
				continue;  // 执行下一次循环
			}
			// 科目
			if (StringUtils.isNotBlank(request.getParameter("km")) && !oTemp.get("km").equals(request.getParameter("km"))) {
				continue;
			}
			// 场次
			if (StringUtils.isNotBlank(request.getParameter("examno")) && !oTemp.get("examno").toString().contains(request.getParameter("examno"))) {
				continue;
			}
			 oRow.put("answerid", courseTaskAnswerBase.getId());
			 oRow.put("name", strEmployeeTemp);
			 oRow.put("code", strEmployeeCodeTemp);
			 oRow.put("ecode", eiter.getCode());
			 oRow.put("project", oTemp.get("project"));
			 oRow.put("km", oTemp.get("km"));
			 oRow.put("totalScore", oTemp.get("totalScore"));
			 oRow.put("score", oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "");				
			 oRow.put("stationNo", oTemp.get("stationNo"));
			 oRow.put("examno", oTemp.get("examno"));
			 double scorePacent=0;
			 if(oTemp.get("score")!=null&&oTemp.get("totalScore")!=null) {
				 if(oTemp.getDouble("totalScore")!=0) {
					 scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");
				 }
			 }
			 oRow.put("pecent",CommonHelper.roundNoOf(scorePacent*100,2));

			 allDataRow.add(oRow);
		 }	
		
		 	return   allDataRow.toJSONString();
		});

		  JSONArray dataArr= JSONArray.parseArray(result);
		  List<DataRow> allDataRow=new ArrayList<DataRow>();
		  
		  for(int i= 0 ; i< dataArr.size() ;i++) {
			  JSONObject obj =dataArr.getJSONObject(i);
			  
			  DataRow oRow =new  DataRow();
				 oRow.setValue("eid", obj.get("eid") != null ? obj.getString("eid") : "");
				 oRow.setValue("ename", obj.get("ename") != null ? obj.getString("ename") : "");
				 oRow.setValue("studytime", obj.get("studytime") != null ? obj.getString("studytime") : "");			 
				 oRow.setValue("SignImg", obj.get("SignImg") != null ? obj.getString("SignImg") : "");
				 oRow.setValue("escore", obj.get("escore") != null ? obj.getString("escore") : "");
				 oRow.setValue("state", obj.get("state") != null ? obj.getString("state") : "");
				 oRow.setValue("process", obj.get("process") != null ? obj.getString("process") : "");
				 oRow.setValue("courseid", obj.get("courseid") != null ? obj.getString("courseid") : "");
				 oRow.setValue("coursename", obj.get("coursename") != null ? obj.getString("coursename") : "");
				 oRow.setValue("coursecode", obj.get("coursecode") != null ? obj.getString("coursecode") : "");
				 oRow.setValue("taskid", obj.get("taskid") != null ? obj.getString("taskid") : "");
				 oRow.setValue("taskname", obj.get("taskname") != null ? obj.getString("taskname") : "");
				 oRow.setValue("taskName", obj.get("taskName") != null ? obj.getString("taskName") : "");
				 oRow.setValue("examid", obj.get("examid") != null ? obj.getString("examid") : "");				 
				 oRow.setValue("start", obj.get("start") != null ? obj.getString("start") : "");
				 oRow.setValue("end", obj.get("end") != null ? obj.getString("end") : "");
				 oRow.setValue("answerid", obj.get("answerid") != null ? obj.getString("answerid") : "");
				 oRow.setValue("name", obj.get("name") != null ? obj.getString("name") : "");
				 oRow.setValue("code", obj.get("code") != null ? obj.getString("code") : "");
				 oRow.setValue("ecode", obj.get("ecode") != null ? obj.getString("ecode") : "");
				 oRow.setValue("project", obj.get("project") != null ? obj.getString("project") : "");
				 oRow.setValue("km", obj.get("km") != null ? obj.getString("km") : "");
				 oRow.setValue("totalScore", obj.get("totalScore") != null ? obj.getString("totalScore") : "");
				 oRow.setValue("score", obj.get("score") != null ? obj.getString("score") : "");				
				 oRow.setValue("stationNo", obj.get("stationNo") != null ? obj.getString("stationNo") : "");
				 oRow.setValue("examno", obj.get("examno") != null ? obj.getString("examno") : "");
				 oRow.setValue("pecent",obj.get("pecent") != null ? obj.getString("pecent") : "");

				 allDataRow.add(oRow);  
		  }
		  
			 Comparator<DataRow> qComparator=null;
			 if (request.getParameter("sidx") != null) {
				 //学员名称
				 if(request.getParameter("sidx").toString().equals("ename"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("ename") != null ?  o1.getValue("ename").toString(): "";
							 String t2= o2.getValue("ename") != null ?  o2.getValue("ename").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 //学习用时
				 if(request.getParameter("sidx").toString().equals("studytime"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 Double t1= o1.getValue("studytime") != null ?  Double.parseDouble(o1.getValue("studytime").toString()) : 0d;
							 Double t2= o2.getValue("studytime") != null ?  Double.parseDouble(o2.getValue("studytime").toString()) : 0d;
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 //开始时间
				 if(request.getParameter("sidx").toString().equals("start"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("start") != null ?  o1.getValue("start").toString(): "";
							 String t2= o2.getValue("start") != null ?  o2.getValue("start").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 //结束时间
				 if(request.getParameter("sidx").toString().equals("end"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("end") != null ?  o1.getValue("end").toString(): "";
							 String t2= o2.getValue("end") != null ?  o2.getValue("end").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("name"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("name") != null ?  o1.getValue("name").toString(): "";
							 String t2= o2.getValue("name") != null ?  o2.getValue("name").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("code"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("code") != null ?  o1.getValue("code").toString(): "";
							 String t2= o2.getValue("code") != null ?  o2.getValue("code").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("km"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("km") != null ?  o1.getValue("km").toString(): "";
							 String t2= o2.getValue("km") != null ?  o2.getValue("km").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("project"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("project") != null ?  o1.getValue("project").toString(): "";
							 String t2= o2.getValue("project") != null ?  o2.getValue("project").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("totalScore"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 Double t1= o1.getValue("totalScore") != null ?  Double.parseDouble(o1.getValue("totalScore").toString()): 0d;
							 Double t2= o2.getValue("totalScore") != null ?  Double.parseDouble(o2.getValue("totalScore").toString()): 0d;
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("score"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 Double t1= o1.getValue("score") != null ?  Double.parseDouble(o1.getValue("score").toString()): 0d;
							 Double t2= o2.getValue("score") != null ?  Double.parseDouble(o2.getValue("score").toString()): 0d;
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("stationNo"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("stationNo") != null ?  o1.getValue("stationNo").toString(): "";
							 String t2= o2.getValue("stationNo") != null ?  o2.getValue("stationNo").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("examno"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 String t1= o1.getValue("examno") != null ?  o1.getValue("examno").toString(): "";
							 String t2= o2.getValue("examno") != null ?  o2.getValue("examno").toString(): "";
							 return t1.compareTo(t2);
						 }
					 };		
				 }

				 if(request.getParameter("sidx").toString().equals("pecent"))
				 {
					 qComparator=new Comparator<DataRow>() {
						 @Override
						 public int compare(DataRow o1, DataRow o2) {
							 Double t1= o1.getValue("pecent") != null ?  Double.parseDouble(o1.getValue("pecent").toString()): 0d;
							 Double t2= o2.getValue("pecent") != null ?  Double.parseDouble(o2.getValue("pecent").toString()): 0d;
							 return t1.compareTo(t2);
						 }
					 };		
				 }
			 }
			 if(qComparator != null) {
				 String sortType=request.getParameter("sord");
				 if(sortType.equals("desc")) {
					 qComparator=qComparator.reversed();//降序
				 }
				 allDataRow.sort(qComparator);// 按照标题升序
			 }
		  
		  
		  if(!needPage) {
				 scoreDataRow.addAll(allDataRow);			 
			 }else {
				 for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<allDataRow.size() ;i++) { 
					 scoreDataRow.add(allDataRow.get(i));		 
				 }		
			 }

		 //返回员工人数，构造前端列格的参数
		 return dataArr.size();

	 }


	 public ResponseEntity<byte[]> exportOTSTrainScoreDetail(HttpServletRequest request) throws IOException {

		 List<DataRow> scoreDataRow=new ArrayList<DataRow>();
		 //过滤条件
		 Integer totalCount =this.queryOTSTrainScoreDetailInner(request,scoreDataRow,true,"");
		 List<List<Object>> list = new ArrayList<List<Object>>();
		 SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		 for(DataRow row : scoreDataRow) {

			 List<Object> oRow = new ArrayList<Object>();
						 
			 oRow.add(sdf.format(Long.parseLong(row.getValue("start").toString())));//考试开始时间
			 oRow.add(sdf.format(Long.parseLong(row.getValue("end").toString())));//考试结束时间
			 oRow.add(row.getValue("ename").toString());//姓名
			 oRow.add(row.getValue("ecode").toString());//学号
			 oRow.add(row.getValue("stationNo").toString());//站号
			 oRow.add(row.getValue("km").toString());//考试科目
			 oRow.add(row.getValue("project").toString());//工程名
			 oRow.add(row.getValue("examno").toString());//场次
			 oRow.add(row.getValue("totalScore").toString());//总分
			 oRow.add(row.getValue("score").toString());//成绩			
			 oRow.add(row.getValue("pecent").toString());//百分比成绩
			 list.add(oRow);
		 }

		 ServletContext servletContext = request.getServletContext();
		 String templatePath = servletContext.getRealPath("/trainWeb/template/course_ots_score_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		 ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "course_ots_score_export.xlsx");
		 return response;

	 }


	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject saveOrEditTrainPanoTask(HttpServletRequest request) {

		 String id=request.getParameter("id");
		 Course course=courseDao.findById(id);

		 if(course.isPublish())
		 {
			 return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1728")+"");
		 }
		 if(course.getIsClose())
		 {
			 return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		 }
		 if (course.refStudyGroupHasRecords()) {
			 return OperResult.CreateResult(OperResult.Failed, "课程关联的学习项目或人才规划已有学员学习记录，无法修改");
		 }

		 CourseTaskPano courseTaskQuestionnaire=new CourseTaskPano(); 
		 String taskid=request.getParameter("taskid");
		 if(!StringUtils.isEmpty(taskid)) {
			 courseTaskQuestionnaire=dao.findById(taskid, CourseTaskPano.class); 
		 }

		 courseTaskQuestionnaire.update(request, dao);
		 courseTaskQuestionnaire.setCourseTaskType(CourseTaskType_enum.trainPanoTask);
		 
		 if(StringUtils.isEmpty(taskid)) {
			 course.getCourseTaskBaseList().add(courseTaskQuestionnaire);
		 }
		 

		 return OperResult.CreateResult(OperResult.Success);

	 }


	public JSONObject queryTargetOTSEffectFault(HttpServletRequest request) {
		
		int nTotalCount =0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request); 
				
		String  taskId =request.getParameter("taskid");
	    CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
 
	    String  eid =request.getParameter("eid");
	    
		Set<OTSTrainBase>  otsTrainBaseSet =task.getAllFaultsInTask(eid);	    
 		
		List<DataRow> oDataRowFilter=new ArrayList<DataRow>();    
	    	    
		
		for(OTSTrainBase  trainBase : otsTrainBaseSet ) {

			DataRow oRow = oTable.newRow();			
			oRow.setValue("id", trainBase.getSid());
			oRow.setValue("name",trainBase.getName()); 
			oRow.setValue("desc",trainBase.getDesc()); 
			oRow.setValue("type", trainBase.getSourceType()); 
			
			String ptype="1";
			switch (trainBase.getTrainType()) {
			case condition:{
				ptype="0";
				break;
			}
			case standard_fault:{
				ptype="1";
				break;
			}
			case advanced_general_fault:{
				ptype="2";
				break;
			}
			case advanced_degree_fault:{
				ptype="3";
				break;
			}
			default:
				break;
			}
			
			oRow.setValue("ptype", ptype); 
			
			oDataRowFilter.add(oRow);
		}
		nTotalCount=oDataRowFilter.size();
		
 		Comparator<DataRow> qDataComparator=null;
 		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("name") != null ?  (o1.getValue("name").toString()): "";
					String t2=  o2.getValue("name") != null ? (o2.getValue("name").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("desc"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("desc") != null ?  (o1.getValue("desc").toString()): "";
					String t2=  o2.getValue("desc") != null ? (o2.getValue("desc").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
 
		if(request.getParameter("sidx").toString().equals("type"))
		{
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1= o1.getValue("type") != null ?  (o1.getValue("type").toString()): "";
					String t2=  o2.getValue("type") != null ? (o2.getValue("type").toString()): "";
					return t1.compareTo(t2);
				}
			};
		}
				
		if(qDataComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
 		 		
 		for( int index = nStartIndex ;  index < (nStartIndex + nRowsCount) && index < oDataRowFilter.size() ; index++ ) {			 
				oTable.addRow(oDataRowFilter.get(index));
		}
 		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	 

	 /**
	  * 创建全景实训任务
	  * @param request
	  * @param fromFile
	  * @return 
	  * @throws Exception
	  */
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject addPanoPractice(HttpServletRequest request, MultipartFile[] fromFile) throws Exception {
		 PanoramicTrain panoramicTrain = new PanoramicTrain();
		 List<PanoScene> panoScenes = new ArrayList<>();
		 panoramicTrain.setName(request.getParameter("name"));
		 panoramicTrain.setRemark(request.getParameter("remark"));
		 panoramicTrain.setCreater( dao.findById(GlobalInfo.getUserInfo(),Employee.class ));
		 panoramicTrain.setCreateTime(new java.util.Date());
		 panoramicTrain.setIsPart(true);
		 if(fromFile != null) {
			 int order = 1;
			 for(MultipartFile file : fromFile) {
				 // 原始文件名
				 String fileName = file.getOriginalFilename();
				 // 文件后缀
				 String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				 // 设置文件上传路径
				 String filePath = "/" + FileDirectory_Enum.panoramicPicPath + "/" + UUID.randomUUID().toString() + fileSuffix;// 相对路径
				 try {
					 // 写入到文件
					 DistributionBaseMgr.upload(file, filePath);
					 logger.info(LangHelper.getMessage("x_0164") + "->" + filePath);
					 PanoScene panoScene = new PanoScene();
					 panoScene.setImgServerPath(filePath);
					 panoScene.setSequence(order);
					 panoSceneDao.save(panoScene);
					 order++;
					 panoScenes.add(panoScene);
				 } catch (IOException e) {
					 e.printStackTrace();
				 }
			 }
		 }
		 panoramicTrain.setPanoScenes(panoScenes);
		 panoramicTrain.setCode(GlobleCodeMsg.getInstance().getMaxPanoTrainStr(dao,dao.getSession()));

		 // 添加到课程
		 if (request.getParameter("type") != null && request.getParameter("type").equals("forCourse")) {
			 Course course = dao.findById(request.getParameter("ownerid"), Course.class);
			 course.getPanoramicTrainSet().add(panoramicTrain);
			 panoramicTrain.setCourse(course);
		 }
		 panoramicTrainDao.save(panoramicTrain);

		 return OperResult.CreateResult(OperResult.Success);
	 }

	 /**
	  * 编辑全景实训任务
	  * @param request
	  * @return
	  */
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject updatePanoPractice(HttpServletRequest request) {
		 PanoramicTrain oldTrain = new PanoramicTrain();
		 if (StringUtils.isNotBlank(request.getParameter("id")) && panoramicTrainDao.findById(request.getParameter("id")) != null) {
			 oldTrain = panoramicTrainDao.findById(request.getParameter("id"));
			 // 实训名称
			 if (StringUtils.isNotBlank(request.getParameter("name"))) {
				 oldTrain.setName(request.getParameter("name"));
			 }
			 // 备注
			 if (StringUtils.isNotBlank(request.getParameter("remark"))) {
				 oldTrain.setRemark(request.getParameter("remark"));
			 }
			 panoramicTrainDao.update(oldTrain);

			 // 课程集合里面的也得改
			 if (StringUtils.isNotBlank(request.getParameter("ownerid")) && dao.findById(request.getParameter("ownerid"), Course.class) != null) {
				 Course course = dao.findById(request.getParameter("ownerid"), Course.class);
				 Set<PanoramicTrain> panoramicTrainSet = course.getPanoramicTrainSet();
				 for (PanoramicTrain panoramicTrain : panoramicTrainSet) {
					 if (panoramicTrain.getId().equals(request.getParameter("id"))) {
						 // 拷贝新数据
						 BeanUtils.copyProperties(panoramicTrain, oldTrain);
					 }
				 }
			 }
		 }

		 return OperResult.CreateResult(OperResult.Success);
	 }

	 /**
	  * 获取课程全景任务列表
	  * @param request
	  * @return
	  */
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject getCoursePanoPractice(HttpServletRequest request) {
		 DataTable oTable = TableHelper.CreateTable(request);
		 int nRowsCount = TableHelper.parseRows(request);
		 int nStartIndex = TableHelper.parseStartIndex(request);
		 int total = 0;

		 List<PanoramicTrain> panoramicTrainList = null;
		 List<String> oFitlerList = new ArrayList<String>();
		 
		
		 JSONObject ret = CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._Train_PANOPRACTICE_MGR.toString(), this.trainWebServer.getMediator(),	"E.creater");

		 if(!ret.containsKey(Authority.isaddmin))
		 {
			 oFitlerList.add(ret.getString("cmd"));
		 }
		 
		 if (StringUtils.isNotBlank(request.getParameter("name"))) {
			 oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		 }
		 // 过滤出指定课程下的实训
		 if (StringUtils.isNotBlank(request.getParameter("ownerid"))) {
			 oFitlerList.add("E.course = \'" + request.getParameter("ownerid") +"\'"); 
		 }else {
			 oFitlerList.add("E.state= 1 ");//发布状态
			 oFitlerList.add("(E.isPart is null or E.isPart = 0)");//独立模块
		 }

		 String order = "";
		 if (request.getParameter("sidx").toString().equals("name")) {
			 order = " order by E.name " + request.getParameter("sord").toString();
		 }
		 if (request.getParameter("sidx").toString().equals("remark")) {
			 order = " order by E.remark " + request.getParameter("sord").toString();
		 }
		 if (request.getParameter("sidx").toString().equals("createBy")) {
			 order = " order by E.createBy " + request.getParameter("sord").toString();
		 }
		 panoramicTrainList = dao.findByHQL("from PanoramicTrain as E" + TableHelper.buildfilter(oFitlerList, true) + order, PanoramicTrain.class);
		 List<PanoramicTrain> filterPanoramicTrainList = panoramicTrainList.stream().collect(Collectors.toList());

		 Comparator<PanoramicTrain> qDataComparator = null;
		 if (request.getParameter("sidx").toString().equals("createTime")) {
			 qDataComparator = new Comparator<PanoramicTrain>() {
				 @Override
				 public int compare(PanoramicTrain o1, PanoramicTrain o2) {
					 java.util.Date t1=o1.getCreateTime();
					 java.util.Date t2=o2.getCreateTime();
					 return t1.compareTo(t2);
				 }
			 };
		 }
		 if (qDataComparator != null) {
			 if (request.getParameter("sord").toString().equals("desc")) {
				 qDataComparator = qDataComparator.reversed();  // 降序
			 }
			 filterPanoramicTrainList.sort(qDataComparator);
		 }

		 total = Integer.parseInt(dao.findCountByHQL("select count(*) from PanoramicTrain as E " + TableHelper.buildfilter(oFitlerList, true)).toString());
		 for (int i = nStartIndex; i < filterPanoramicTrainList.size() && i < (nStartIndex + nRowsCount); i++) {
			 PanoramicTrain panoramicTrain = filterPanoramicTrainList.get(i);
			 DataRow oRow = oTable.newRow();
			 oRow.setValue("id", panoramicTrain.getId());
			 oRow.setValue("code", panoramicTrain.getCode());
			 oRow.setValue("name", panoramicTrain.getName());
			 oRow.setValue("remark", panoramicTrain.getRemark());
 			 oRow.setValue("createBy", panoramicTrain.getCreateBy());
			 oRow.setValue("createTime", panoramicTrain.getCreateTime());
			 oRow.setValue("updateTime", panoramicTrain.getUpdateTime());
			 oRow.setValue("pubState", panoramicTrain.getPubState());
			 oRow.setValue("sourceId", panoramicTrain.getSourceId());			

			 oTable.addRow(oRow);
		 }

		 return TableHelper.createJsonFromTable(request, oTable, total);
	 }

	 /**
	  * 删除课程任务下的全景培训
	  * @param request
	  * @return
	  */
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject deletePanoPractice(HttpServletRequest request) {
		 Course course = null;
		 Set<PanoramicTrain> panoramicTrainSet = null;
		 if (StringUtils.isNotBlank(request.getParameter("ownerid")) && dao.findById(request.getParameter("ownerid"), Course.class) != null) {
			 course = dao.findById(request.getParameter("ownerid"), Course.class);
			 panoramicTrainSet = course.getPanoramicTrainSet();
		 }
		 JSONArray ids = JSON.parseArray(request.getParameter("ids"));
		 for (int i = 0; i < ids.size(); i++) {
			 String id = ids.getString(i);
			 PanoramicTrain oldTrain = panoramicTrainDao.findById(id);
			 if (oldTrain != null) {
				 // 先删除实训下所有场景
				 List<PanoScene> panoScenes = oldTrain.getPanoScenes();
				 for (PanoScene panoScene : panoScenes) {
					 panoSceneDao.delete(panoScene.getId());
				 }
				 // 再删除实训
				 panoramicTrainDao.delete(oldTrain);

				 // 课程集合里面的移除
				 for (PanoramicTrain panoramicTrain : panoramicTrainSet) {
					 if (panoramicTrain.getId().equals(id)) {
						 panoramicTrainSet.remove(panoramicTrain);
						 break;
					 }
				 }
			 }
		 }

		 return OperResult.CreateResult(OperResult.Success);
	 }
	 
	 
	 /*
	  * 活动故障取消下发故障
	  * */
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	 public JSONObject cancelEffectOTSConfig(HttpServletRequest request) {
		 
		 String  taskId =request.getParameter("taskid");//任务id
		 CourseTaskOTSTrain task=dao.findById(taskId, CourseTaskOTSTrain.class);
		 
		 String ptype = request.getParameter("ptype") != null ? request.getParameter("ptype") :"" ;//故障类型
		 String fid=request.getParameter("fid");//故障id
		 
		 String projectName = task.getProject() ;
		 
		 JSONArray faultDataArr=new JSONArray();
		 JSONObject obj =new JSONObject();
		 obj.put("ID", fid);
		 faultDataArr.add(obj);			

	     List<OTSTrainBase> newBaseList =dao.findByHQL("from OTSTrainBase as T where T.sid = \'"+fid+"\' and T.projectName = \'"+projectName+"\'  ",OTSTrainBase.class);
	     OTSTrainBase targetNewBase=null;
	     if(newBaseList == null || newBaseList.size() == 0) {
			 return OperResult.CreateResult(OperResult.Failed);
		 }else {
			 targetNewBase = newBaseList.get(0);
		 }
		 
		 //获取任务下指定故障的人员配置集合
		 List<CourseOTSTrainMemberCfg> memberCfgList = task.getAllMemberCfgByFault(targetNewBase);
	
		 String postMethod="";
		 JSONObject paramObject = new JSONObject();
		 JSONObject jsonObject = new JSONObject();		

		 switch (ptype) {
		 case "1":{//标准故障
			 postMethod="cloudCancelOTSDiagnose";
			 jsonObject.put("projectName", projectName);
			 jsonObject.put("data", faultDataArr);
			 paramObject = new JSONObject();
			 paramObject.put("param", jsonObject.toString());
			 break;
		 }
		 case "2":{//高级故障通用故障
			 postMethod="cloudCancelOTSFault";
			 jsonObject.put("projectName", projectName);
			 jsonObject.put("data", faultDataArr);
			 paramObject = new JSONObject();
			 paramObject.put("param", jsonObject.toString());
			 break;
		 }
		 case "3":{//高级故障程度故障
			 postMethod="cloudCancelANAOTSFault";

			 faultDataArr=new JSONArray();
			 JSONObject objectJson =new JSONObject();
			 objectJson.put("UUID",fid);
			 objectJson.put("ID", fid);
			 faultDataArr.add(objectJson);
			 jsonObject.put("projectName", projectName);
			 jsonObject.put("data", faultDataArr);
			 paramObject = new JSONObject();
			 paramObject.put("param", jsonObject.toString());
			 break;
		 }
		 default:
			 break;
		 }

		 if(postMethod.isEmpty()) {
			 return OperResult.CreateResult(OperResult.Failed);
		 }  
			 
		 String warMsg="";
		 
		 for ( CourseOTSTrainMemberCfg memberCfg : memberCfgList) {
			 
			 String eip =memberCfg.getIp();

			 if(eip != null && !eip.isEmpty() && isStudentOnline(eip)) {

				 JSONObject result=this.trainWebServer.getMediator().postOTSTargetMethod(eip, postMethod, paramObject);

				 //遍历解除绑定task CourseOTSTrainMemberCfg OTSTrainCfg OTSTrainBase之间的关系
				 for(int index= 0 ; index<faultDataArr.size() ;index++) {

					 String sid =faultDataArr.getJSONObject(index).getString("ID");
					 
				     List<OTSTrainBase> tnewBaseList =dao.findByHQL("from OTSTrainBase as T where T.sid = \'"+sid+"\' and T.projectName = \'"+projectName+"\'  ",OTSTrainBase.class);
				     OTSTrainBase newBase=null;
				     if(tnewBaseList == null || tnewBaseList.size() == 0) {
						 continue;
					 }else {
						 newBase = tnewBaseList.get(0);
					 }
					 
					 
					 Set<OTSTrainCfg>  OTSTrainCfgSet=task.getOtsTrainCfgSet();
					 if(OTSTrainCfgSet == null) {
						 task.setOtsTrainCfgSet(new HashSet<OTSTrainCfg>());
					 }

					 { 
						 if(memberCfg != null) {//不包含人员信息的配置信息，则添加该信息
							 Set<OTSTrainCfg> memberTrainCfgSet=memberCfg.getOtsTrainCfgSet();

							 OTSTrainCfg otsTrainCfg= task.hasOTSTrainBase(newBase,memberCfg);
							 if(otsTrainCfg != null) {

								 task.getOtsTrainCfgSet().remove(otsTrainCfg);
								 otsTrainCfg.setCourseTaskBase(null);

								 if(memberTrainCfgSet.contains(otsTrainCfg)) {
									 memberTrainCfgSet.remove(otsTrainCfg);
									 otsTrainCfg.setOtsTrainMemberCfg(null);
								 }
								 dao.delete(otsTrainCfg);
							 }
						 } 
					 }
				 }
			 } else {
				 Employee cuser=	memberCfg.getEmployee();
				 if(warMsg.isEmpty()) {
					 warMsg +=cuser.getName()+"("+cuser.getCode()+")";
				 }else {
					 warMsg +=","+cuser.getName()+"("+cuser.getCode()+")";
				 }
			 }
		 }

		 if(StringUtils.isNotBlank(warMsg)) {
			 return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_2201") + "："+warMsg+"，" + LangHelper.getMessage("x_0241"));
		 }else {
			 return OperResult.CreateResult(OperResult.Success);
		 }
		 
	 }

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject deletePanoTrain(HttpServletRequest request) {
		 
			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
			Course  course  =dao.findById(request.getParameter("ownerid"),Course.class);

			for (int i = 0; i < ary.size(); ++i) {
				
				String id=ary.getString(i);
				
				PanoramicTrain panoramicTrain=dao.findById(id,PanoramicTrain.class);
				course.getPanoramicTrainSet().remove(panoramicTrain);
				 panoramicTrain.deleteAllRef(dao,dao.getSession());
			}
			return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject synCoursePanoTask(HttpServletRequest request) {
		CourseTaskPano courseTask = (CourseTaskPano) dao.findById(dao.getSession(), request.getParameter("taskid"), CourseTaskBase.class);
		Course course = courseTask.getOwner();
		Employee emp = dao.findById(dao.getSession(), GlobalInfo.getUserInfo(), Employee.class);
		boolean hasOvered = false;
		CourseTaskAnswerBase answerBase = new CourseTaskAnswerBase();
		if (courseTask != null && courseTask.getPanoramicTrain() != null) {
			PanoramicTrain panoramicTrain = courseTask.getPanoramicTrain();
			hasOvered = panoramicTrain.panoTrainCompleted(dao, emp.getId());
			if (hasOvered) {
				answerBase = courseTask.createAnswer(request.getParameterMap(), dao, dao.getSession());
				dao.save(answerBase);
				CourseMemberAnswer courseMemberAnswerInner = course.getAnswer(emp);
				if(courseMemberAnswerInner == null) {
					courseMemberAnswerInner = new CourseMemberAnswer();
					courseMemberAnswerInner.setEmployee(emp);
					courseMemberAnswerInner.setCourse(course);
					course.getCourseMemberAnswerList().add(courseMemberAnswerInner);
					dao.save(courseMemberAnswerInner);
				}
				courseMemberAnswerInner.getCourseTaskAnswerBaseList().add(answerBase);
				courseMemberAnswerInner.updateLastUpdateTime();
				answerBase.setCourseTask(courseTask);	
				answerBase.setCourseMemberAnswer(courseMemberAnswerInner);
				if (StringUtils.isNotBlank(request.getParameter("useTime"))) {
					answerBase.setUseTime(Integer.parseInt(request.getParameter("useTime")));
				}
//				dao.save(answerBase);
				
				this.updateCourseReport(dao.getSession(), course.getId(), emp.getId(), courseMemberAnswerInner.getId());
				this.updateCompleteCredit(dao.getSession(), courseMemberAnswerInner);
			}
		}

		JSONObject msg = new JSONObject();
		msg.put("hasOvered", hasOvered);
		msg.put("needSign", courseTask.getNeedSign());
		msg.put("answerId", answerBase.getId());
		msg.put("name", courseTask.getTitle());
		
		try {
			logger.info("synCoursePanoTask at :"+ CommonHelper.formatTimestamp(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss") +",result is:" +msg.toString());
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return OperResult.onlyCreateResult(OperResult.Success, msg);
	}


	/*
	 * 进入考试前的判断：
	 * 1：判断是否指定的学员站是否有人正在考试，否则无法进入考试，提示学员站正在考试中，无法重复进入；
	 * 2：无人考试，判断是否有考试记录，有考试记录，则判断是否能补考，否则进入考试
	 * */
	public JSONObject checkOTSTrainState(HttpServletRequest request) {

		Course course =dao.findById(request.getParameter("courseid"), Course.class);
		CourseTaskOTSTrain courseTask =dao.findById(request.getParameter("taskid"), CourseTaskOTSTrain.class);
		Employee employee=dao.findById(GlobalInfo.getUserInfo(), Employee.class);

		CourseMemberAnswer courseMemberAnswer =	course.getAnswer(employee);

		CourseTaskAnswerBase perCourseTaskAnswerBase = null;
		List<CourseTaskAnswerBase>courseTaskAnsList=new ArrayList<CourseTaskAnswerBase>();
		if(courseMemberAnswer != null) {
			courseTaskAnsList.addAll(courseMemberAnswer.getCourseTaskAnswerBaseList());
		}

		for(int i=courseTaskAnsList.size() -1 ; i >= 0; --i)
		{
			if( courseTaskAnsList.get(i).getCourseTask() == null||	 courseTaskAnsList.get(i).getCourseTask().getId().equals(courseTask.getId()))
			{
				perCourseTaskAnswerBase = courseTaskAnsList.get(i);
				break;
			}
		}
		JSONObject obj=new JSONObject();
		if(perCourseTaskAnswerBase != null) {//已作答
			JSONObject resultObj=new JSONObject();
			courseTask.getJsonData(resultObj,request);
			perCourseTaskAnswerBase.setJsonData(resultObj);
			if(resultObj.get("caninto").equals("0")) {//不可重复考试
				obj.put("state", "-1");
			}else {
				obj.put("state", "0");
			}
		}else {
 			obj.put("state", "0");
 		}
		
		if(courseTask.getClass().equals(CourseTaskOTSTrainPractice.class)) {
			obj.put("state", "0");
		}
		
		//判断是否考试中  -2
//		if(courseTask.isMemberExaming(this,GlobalInfo.getUserInfo())) {
//			obj.put("state", "-2");
//		}
		
		return OperResult.onlyCreateResult(OperResult.Success,obj);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject gainCourseOTSTrainResult(HttpServletRequest request) {
		return gainStudentOTSTrainResult( request ,CommonHelper.requestConvertMap(request)) ;
	}


	public JSONObject checkStudentExanState(HttpServletRequest request) {
		
		String taskid =  request.getParameter("taskid");
		 CourseTaskOTSTrain courseTaskBase=(CourseTaskOTSTrain) courseTaskBaseDao.findById(taskid);
		 boolean state =  courseTaskBase.isMemberExaming(this,GlobalInfo.getUserInfo());
		 
		 return OperResult.onlyCreateResult(OperResult.Success, String.valueOf(state));
	}
	
	/**
	 * 自动添加人员到课程中
	 * @param request
	 * @return 返回人员的id
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject autoAddMember(HttpServletRequest request) {
 
		Course oQuestionnaire = courseDao.findById(request.getParameter("id"));
		if(oQuestionnaire.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		
 		List<Employee> emList = oQuestionnaire.getEmployeeMemberListex();
		String eid=GlobalInfo.getUserInfo();
		
		boolean find=false;
		for(Employee emp : emList) {
			if(emp.getId().equals(eid)) {
				find =true;
				break;
			}
		}
		
		if(!find) {
			
			CourseMember oMember = new CourseMember();
			oMember.setEmployee(employeeDao.findById(eid));
			courseMemberDao.save(oMember);
			oQuestionnaire.getCourseMemberAllList().add(oMember);
			oMember.setOwner(oQuestionnaire);
//			courseDao.update(oQuestionnaire);			
			this.updateCourseReport(courseMemberDao.getSession(),oQuestionnaire.getId(),null,null);
			
			String userRefKey=RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),"forotscourse+course_userKey_"+oQuestionnaire.getId());//关联学员信息的缓存
			this.getRedisListUtil().deleteRefKey(userRefKey);
		}
	
		
		return OperResult.CreateResult(OperResult.Success,eid);
	}

	

	public ResponseEntity<byte[]> exportStudentStatistic(HttpServletRequest request) {
		
		JSONObject data = getStudentStatisticInner(request);

		JSONArray osArray=data.getJSONArray("records");
		
		Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();
	
		for(int i=0 ;i<2 ;i++) {//初始化2个sheet表
			List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
			dataListMap.put(i, Sheetlist );
		}
		
		List<List<Object>> sheet_1_list = dataListMap.get(0);
		List<List<Object>> sheet_2_list = dataListMap.get(1);

 		
		for (int i = 0; i < osArray.size(); i++) {
			JSONObject obj = osArray.getJSONObject(i);
			List<Object> oRow=new ArrayList<Object>();

			String empDesc= obj.get("name")!= null ? obj.getString("name")+"("+obj.getString("code")+")" : "";
			oRow.add(empDesc);//学员名称
			oRow.add(obj.get("dname")!= null ? obj.getString("dname") : "");//部门
			oRow.add(obj.get("process")!= null ? obj.getString("process") : "");//完成进度
			oRow.add(obj.get("score")!= null ? obj.getString("score") : "");//学分
			oRow.add(obj.get("result")!= null ? obj.getString("result") : "");//考核成绩
			
			//二级查询学员的任务统计
			
			//二级 培训项目表
			Map<String, Object> planRequestMap=new HashMap<>();
			planRequestMap.put("querycolumn","[ 'id','employeename’,'type','name','weight',’process’,'useTime','score','isAnonymous','typecode' ]");
			planRequestMap.put("idcolumn","id");
			planRequestMap.put("id",obj.get("id"));
			planRequestMap.put("courseId",request.getParameter("id"));
			
			planRequestMap.put("page","0");
			planRequestMap.put("start",null);
			planRequestMap.put("end",null);
			planRequestMap.put("rows",null);

			JSONObject tdata = queryTask_Member_Inner(new ParameterRequestWrapper(request, planRequestMap));
			JSONArray ostArray=tdata.getJSONArray("records");	

			if(ostArray != null && ostArray.size() > 0) {
				List<Object> oRowEmp2=new ArrayList<Object>();
				oRowEmp2.add(empDesc);
				sheet_2_list.add(oRowEmp2);//学员名称


				for (int j = 0; j < ostArray.size(); j++) {
					JSONObject obj2 = ostArray.getJSONObject(j);

					List<Object> oRow2=new ArrayList<Object>();
					oRow2.add("");
 					oRow2.add(obj2.get("type")!= null ? obj2.getString("type") : "");//任务类型
 					oRow2.add(obj2.get("name")!= null ? obj2.getString("name") : "");//任务名称
 					oRow2.add(obj2.get("weight")!= null ? obj2.getString("weight") : "");//权重
 					oRow2.add(obj2.get("process")!= null ? obj2.getString("process") : "");//进度%
 					oRow2.add(obj2.get("useTime")!= null ? CommonHelper.formatSeconds(obj2.getString("useTime")) : "");//用时
 					oRow2.add(obj2.get("score")!= null ? obj2.getString("score") : "");//成绩
 					oRow2.add(obj2.get("signStream")!= null ? obj2.get("signStream") : "");//电子签名图片
					sheet_2_list.add(oRow2);
				}
			}
			
			sheet_1_list.add(oRow);
		}
		
		
		
		
		
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/course_students_records_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=null;
		try {
			response = CommonHelper.exportFile(templatePath, dataListMap, "course_students_records.xlsx");
		} catch (IOException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		
		
		return response;
	}


	 
	
}