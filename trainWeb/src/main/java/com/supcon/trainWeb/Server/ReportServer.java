package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisSetUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.ActiveEmployee;
import com.supcon.organizeEntity.Certificate;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Visitor;
import com.supcon.trainWeb.Dao.AnswerDao;
import com.supcon.trainWeb.Dao.TrainBasicDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseExaminationAnswer;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.CourseOTSTrainAnswer;
import com.supcon.trainWeb.Entity.CourseOfflineAnswer;
import com.supcon.trainWeb.Entity.CourseOverallComment;
import com.supcon.trainWeb.Entity.CourseTaskAnswerBase;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.CourseTaskOffline;
import com.supcon.trainWeb.Entity.CourseTaskQuestionnaireAnswer;
import com.supcon.trainWeb.Entity.CourseTeacherNode;
import com.supcon.trainWeb.Entity.CourseTeachingComment;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.InductionEntity.InductionCredit;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.PersonalSuggestion;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainBasicInterface.Train_type;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainClassOverallComment;
import com.supcon.trainWeb.Entity.TrainHistoryReportItem;
import com.supcon.trainWeb.Entity.TrainRecord;
import com.supcon.trainWeb.Entity.TrainRecordItem;
import com.supcon.trainWeb.Entity.TrainRecordSync;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.TrainAuthorityCode;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liyiwei
 *
 */
@Component
public class ReportServer {

	@Autowired
	private BaseDaoNoGenericsImp dao;
	@Autowired
	private TrainBasicDao trainBasicDao;	
	@Autowired
	private TrainWebServer trainWebServer;
	@Autowired
	private TrainClassServer trainClassServer;
	@Autowired
	private CourseServer courseServer;
	@Autowired
	private IMediator observer;
	@Autowired
	private  RedisStringUtil redisStringUtil;
	@Autowired
	private RedisSetUtil redisSetUtil;
	
	public TrainWebServer getTrainWebServer() {
		return trainWebServer;
	}
	public void setTrainWebServer(TrainWebServer trainWebServer) {
		this.trainWebServer = trainWebServer;
	}
	public TrainClassServer getTrainClassServer() {
		return trainClassServer;
	}
	public void setTrainClassServer(TrainClassServer trainClassServer) {
		this.trainClassServer = trainClassServer;
	}
	public CourseServer getCourseServer() {
		return courseServer;
	}
	public void setCourseServer(CourseServer courseServer) {
		this.courseServer = courseServer;
	}

	/**
	 * 日志记录
	 */
	private final Logger logger = LogManager.getLogger(ReportServer.class);
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	
	private final DecimalFormat df = new DecimalFormat("0.00");
	
	//学习履历报表
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainHistoryList(HttpServletRequest request) {
		JSONObject requestJSON=trainHistoryDataCollection(request);
		if(requestJSON == null){
			return null;
		}
		JSONArray historyJsonObjects=requestJSON.getJSONArray("rows");
		int nTotal=requestJSON.getIntValue("total");
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		//获取所有考试数据
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("user", userJson.getJSONObject("user").getString("name"));
			oRow.setValue("userid", userJson.getJSONObject("user").getString("id"));
			oRow.setValue("code", userJson.getJSONObject("user").getString("code"));
			oRow.setValue("clerkcode", userJson.getJSONObject("user").getString("clerkcode"));
			oRow.setValue("dep", userJson.getJSONObject("user").getString("dep"));
			oRow.setValue("id", userJson.getString("id"));
			oRow.setValue("realid", i);
			oRow.setValue("name", userJson.getString("name"));
		 
			oRow.setValue("type", userJson.getString("type"));
			
			oRow.setValue("sourceType", userJson.get("sourceType"));
			oRow.setValue("source", userJson.get("source"));
			
			oRow.setValue("end", userJson.getString("end"));
			oRow.setValue("state", userJson.get("state"));
			oRow.setValue("score", userJson.get("score"));
			oRow.setValue("useTime",userJson.get("useTime"));
			oRow.setValue("isAnonymous",userJson.get("isAnonymous"));
/*			JSONObject param=new JSONObject();
			param.put("parentId", userJson.get("parentId"));
			param.put("check", userJson.get("check"));*/
			oRow.setValue("weight",userJson.get("weight"));
			oRow.setValue("tTime",userJson.get("tTime"));
			oRow.setValue("complete",userJson.get("complete"));
			oRow.setValue("option", userJson.getJSONObject("option"));
			
			oRow.setValue("totalScore", userJson.get("totalScore"));
			oRow.setValue("passScore", userJson.get("passScore"));
			oRow.setValue("passExam", userJson.get("passExam"));
			
			oTable.addRow(oRow);
		}
		//排序
		return TableHelper.createJsonFromTable(request, oTable, nTotal);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainHistoryForm(HttpServletRequest request) throws IOException {
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONObject requestJSON=trainHistoryDataCollection(request);
		JSONArray historyJsonObjects=requestJSON.getJSONArray("rows");
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		String isTPT = request.getParameter("isTPT");
		
		if(StringUtils.isNotBlank(isTPT) && isTPT.equals("1")){
		//来自于TPT
			for (int i = 0; i < historyJsonObjects.size(); i++) {
				JSONObject userJson=historyJsonObjects.getJSONObject(i);
				List<Object> oRow = new ArrayList<Object>();
				//人员
 				oRow.add(userJson.getJSONObject("user").getString("name"));
 				//考试名称
				oRow.add(userJson.getString("name"));
				//类型
				if(userJson.getString("type").equals("exam")){
					oRow.add(LangHelper.getMessage("z_0009"));
				}else if(userJson.getString("type").equals("course")){
					oRow.add(LangHelper.getMessage("4000_30"));
				}else  {
					oRow.add(LangHelper.getMessage("4000_00"));
				}
				//完成时间
				oRow.add(userJson.get("end"));
				//总分
				oRow.add(userJson.getString("totalScore"));
				//合格分
				oRow.add(userJson.getString("passScore"));
				//成绩
				oRow.add(userJson.getString("weight")+"("+userJson.get("state")+"%)");
				//所用时长				
				oRow.add(CommonHelper.formatSeconds(userJson.get("useTime")));
				//考核结果
				oRow.add(userJson.getBoolean("passExam") != null  && userJson.getBoolean("passExam") 	? LangHelper.getMessage("auto_1796") : LangHelper.getMessage("auto_1797"));
				list.add(oRow);
			}
		}else{

			for (int i = 0; i < historyJsonObjects.size(); i++) {
				JSONObject userJson=historyJsonObjects.getJSONObject(i);
				List<Object> oRow = new ArrayList<Object>();
				oRow.add(userJson.getJSONObject("user").getString("dep"));
				oRow.add(userJson.getJSONObject("user").getString("name"));
				oRow.add(userJson.getString("name"));
				if(userJson.getString("type").equals("exam")){
					oRow.add( ""+LangHelper.getMessage("z_0009")+"");

				}else if(userJson.getString("type").equals("course")){
					oRow.add( ""+LangHelper.getMessage("4000_30")+"");
				}else  {
					oRow.add( ""+LangHelper.getMessage("4000_00")+"");
				}

				if(userJson.get("sourceType") != null && StringUtils.isNotBlank(userJson.getString("sourceType"))) {
					String sourceType = userJson.getString("sourceType");
					if(sourceType.equals("0")) {
						sourceType = LangHelper.getMessage("4000_30");
					}else if(sourceType.equals("1")) {
						sourceType = LangHelper.getMessage("z_0009");
					}else if(sourceType.equals("2")) {
						sourceType = LangHelper.getMessage("4000_00");
					}else if(sourceType.equals("3")) {
						sourceType = LangHelper.getMessage("z_0572");
					}else if(sourceType.equals("4")) {
						sourceType = LangHelper.getMessage("y_0072");
					}else if(sourceType.equals("5")) {
						sourceType = LangHelper.getMessage("3000_78");
					}else if(sourceType.equals("6")) {
						sourceType = LangHelper.getMessage("x_0158");
					}

					oRow.add(sourceType);
					oRow.add(userJson.get("source"));
				}else {
					oRow.add("");
					oRow.add("");
				}	

				oRow.add(userJson.getString("end"));
				oRow.add(userJson.get("state"));
				oRow.add(userJson.get("score"));
				oRow.add(userJson.get("tTime"));
				oRow.add(userJson.get("weight"));
				oRow.add(CommonHelper.formatSeconds(userJson.get("useTime")));

				list.add(oRow);
			}

		}
		
		
		ServletContext servletContext = request.getServletContext();
		
		
		Boolean isSelf=Boolean.parseBoolean(request.getParameter("self"));
		//根据参数类型不同获取模板
		String moduleName="";
		if(isSelf != null && isSelf) {
			moduleName="/trainWeb/template/trainHistory_self_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}else  if(StringUtils.isNotBlank(isTPT) && isTPT.equals("1")){
			//TPT报表
			moduleName="/trainWeb/template/tpt_trainHistory_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}else {
			moduleName="/trainWeb/template/trainHistory_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}

		
		String templatePath = servletContext.getRealPath(moduleName);//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "score.xlsx");
		return response;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject trainHistoryDataCollection(HttpServletRequest request){
		//分页
		//是否需要分页
		//int nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);//需要的数量
		nStartIndex = TableHelper.parseStartIndex(request );
		//过滤
		JSONArray oTable = new JSONArray();
		JSONObject returnJSON=new JSONObject();
		List<String> oFitlerList = new ArrayList<String>();
		 
		String estateStr=request.getParameter("estate");
		Boolean bestate=(StringUtils.isNotBlank(estateStr)  && !estateStr.equals("-1")) ? (estateStr.equals("0") ? true : false) : null;//人员在职状态
		Boolean isSelf=Boolean.parseBoolean(request.getParameter("self"));
		
		JSONObject filterObj=new JSONObject();
		filterObj.put("ename", request.getParameter("name"));
		String sname= request.getParameter("name");
		
		JSONArray queryUserArr = StringUtils.isNotBlank(request.getParameter("user")) ? JSONArray.parseArray(request.getParameter("user")) : new JSONArray();
		JSONArray queryVisitorArr = StringUtils.isNotBlank(request.getParameter("visitor")) ? JSONArray.parseArray(request.getParameter("visitor")) : new JSONArray();

		if(StringUtils.isNotBlank(sname)){
			
			JSONArray userDataArray = trainWebServer.getMediator().queryEmployeeByName(sname,"Employee");
			if(userDataArray != null && userDataArray.size() > 0) {
				queryUserArr.addAll(userDataArray);
			}
			
			JSONArray visitorDataArray = trainWebServer.getMediator().queryEmployeeByName(sname,"Visitor");
			if(visitorDataArray != null && visitorDataArray.size() > 0) {
				queryVisitorArr.addAll(visitorDataArray);
			}

			
		}
		
		
		filterObj.put("deps", request.getParameter("deps"));
		filterObj.put("user", queryUserArr);
		filterObj.put("visitor", queryVisitorArr);
		filterObj.put("company", request.getParameter("company"));
		filterObj.put("self",isSelf);
		oFitlerList=this.getUserFilter(filterObj);
		if(oFitlerList==null) {
			return new JSONObject();
		}
		
		int nCount=0;//分页计数
		//过滤
		String end=request.getParameter("end");
		String type=request.getParameter("type");
		String name=request.getParameter("name");
		String complete=request.getParameter("complete");
		String cree=request.getParameter("creeid");
		String sourceType=request.getParameter("sourceType");
		

		oFitlerList.add("(Q.employee.deleted is null or Q.employee.deleted = 0)");		

		if(bestate != null){//默认为全部
			if(bestate){//在职
				oFitlerList.add("Q.employee.nState = 0");
			}else{//离职
				oFitlerList.add("Q.employee.nState = 1");
			}
		}

		if(end!=null&&end.length()>2) {
			try {
				Timestamp stamp=CommonHelper.PaserToTimestammp(end, "yyyy-MM-dd");
				oFitlerList.add("Q.answertime<\'"+new Timestamp(stamp.getTime()+3600*24*1000)+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		if(name!=null&&!name.isEmpty()) {
			oFitlerList.add("Q.employee.name like \'%"+name+"%\'");
		}
		if(cree!=null&&!cree.isEmpty()) {
			oFitlerList.add("Q.employee.quarters.id=\'"+cree+"\'");
		}
		if(type!=null&&!type.isEmpty()&&!type.equals("-1")) {
			oFitlerList.add("Q.type=\'"+type+"\'");
		}
		if(sourceType!=null&&!sourceType.isEmpty()&&!sourceType.equals("-1")) {
			oFitlerList.add("Q.sourceFromJSONStr like '%\"sourceType\":\""+sourceType+"\"%' ");
		}
//		if(complete!=null&&!complete.isEmpty()&&!complete.equals("-1")) {
//			if(complete.equals("0")) {
//				//完成返回考试和问卷与进度100%课程
//				oFitlerList.add(" (Q.type='1' or Q.type='2' or  Q.process = 100 ) ");
//			}else {
//				oFitlerList.add("( Q.type='0' and Q.process < 100) ");//一直报错NaN无法转化
//			}
//			
//		}
		
		if(!isSelf){
			JSONObject ret = CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._Study_History_REPORT_MGR.toString(), observer,"Q.employee");

			if(!ret.containsKey(Authority.isaddmin))
			{
				oFitlerList.add(ret.getString("cmd"));
			}
		}
		oFitlerList.add("Q.employee is not null ");
		String order = "";		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("end")) {
			order = " order by Q.endtime " + request.getParameter("sord");
		}
		
		List<TrainHistoryReportItem> historyItems =new ArrayList<TrainHistoryReportItem>();
		if(StringUtils.isNotBlank(complete) &&!complete.equals("-1")) {
			 			
			List<TrainHistoryReportItem> allHistoryItems=dao.findByHQL("from TrainHistoryReportItem as Q  "+TableHelper.buildfilter(oFitlerList, true)+order, TrainHistoryReportItem.class);
			List<TrainHistoryReportItem> allData = allHistoryItems != null ? allHistoryItems.stream().filter(
					c -> ( complete.equals("0") ? 
							( c.getType() == 1 || c.getType() == 2 ||  (StringUtils.isNotBlank(c.getProcess()) && c.getProcess().matches("\\d+(\\.\\d+)?") && Double.parseDouble(c.getProcess()) == 100 )):
						(c.getType() == 0  && StringUtils.isNotBlank(c.getProcess()) && c.getProcess().matches("\\d+(\\.\\d+)?") && Double.parseDouble(c.getProcess()) < 100 ))).collect(Collectors.toList()) :	
							new ArrayList<TrainHistoryReportItem>();
			nCount= allData.size();

			for(int i = nStartIndex ; i< nStartIndex + nRowsCount && i< allData.size() ; i++) {
				historyItems.add(allData.get(i));
			}
			
		}else {
			historyItems=dao.findByHQL("from TrainHistoryReportItem as Q  "+TableHelper.buildfilter(oFitlerList, true)+order, TrainHistoryReportItem.class,nStartIndex,nRowsCount);
			nCount=Integer.parseInt(dao.findCountByHQL("select Count(*) from TrainHistoryReportItem as Q  "+TableHelper.buildfilter(oFitlerList, true)).toString());

		}
		
		
		

		
		for (TrainHistoryReportItem trainHistoryReportItem : historyItems) {
			JSONObject oRow = new JSONObject();

			TrainBasic trainBasic=trainHistoryReportItem.getTrainBasic();
				
			Employee em=trainHistoryReportItem.getEmployee();
			JSONObject userJson=new JSONObject();			
			userJson.put("id",em.getId());
			userJson.put("name",em.getName());
			userJson.put("dep",em.getDepartment().getName());
			userJson.put("code",em.getCode());
			userJson.put("clerkcode",em.getClerkcode());
			
			oRow.put("tTime", trainHistoryReportItem.getHourTime());
			oRow.put("weight",trainHistoryReportItem.getAssessScore()!=null?String.format("%.2f",trainHistoryReportItem.getAssessScore()):null);
			oRow.put("complete", true);
			String check="1";
			String checkScore="1";
			String state=trainHistoryReportItem.getProcess();
			String parenttype="";
			String parentName="";
			String score= trainHistoryReportItem.getScore()!=null?trainHistoryReportItem.getScore().toString():"";
			
			//总分
			String totalScore="--";
			//合格分
			String passScore="--";
			//是否合格
			Boolean passExam = null;
			
			if (trainHistoryReportItem.getType()==0) {

				Course course = dao.findById(trainBasic.getId(), Course.class);
				
				if (course != null) {
					parentName=course.getName();
				}
				
				//score=trainHistoryReportItem.getCompleteCheck()?Double.toString(course.getScore()):"0";
				
				parenttype="course";
				
				oRow.put("tTime", course != null && course.getCoursePerHour()!=null && trainHistoryReportItem.getHourTime() != null ?
						String.format("%.2f",trainHistoryReportItem.getHourTime()/course.getCoursePerHour()) : 0);
				
				oRow.put("complete", state!=null?Double.parseDouble(state)==100d:false);
			} else if (trainHistoryReportItem.getType()==1) {

				Examination examination = dao.findById(trainBasic.getId(), Examination.class);
				
				check=examination.getCheckPermission()!=null?(examination.getCheckPermission()?"1":"0"):"0";
				
				checkScore=examination.getCanlookscore()!=null?(examination.getCanlookscore()?"1":"0"):"0";
				
				//百分比考试成绩
				state=isSelf ? (examination.getCanlookscore()?trainHistoryReportItem.getProcess():"*"):trainHistoryReportItem.getProcess();
//				state="";
				
				parentName=examination.getName();
				
				if(!examination.getPaper().hasHidenQuestion(this.redisStringUtil)){

					double allScore =   examination.getPaper().getFixedAllScore(this.redisStringUtil);
					if(allScore >= 0){
						totalScore = ""+allScore;
						passScore = String.format("%.2f", allScore * examination.getPassmark() / 100d);
						if(!state.equals("*")){
							if(Double.parseDouble(state) >= examination.getPassmark()){
								passExam = true;
							}else{
								passExam = false;
							}
						}
					}else{
						passExam = true;
					}

				}
				
				score="--";
				
				parenttype="exam";
				
			} else if (trainHistoryReportItem.getType()==2) {

				Questionnaire questionnaire = dao.findById(trainBasic.getId(), Questionnaire.class);

				oRow.put("isAnonymous",questionnaire.getIsAnonymous() );
				
				parentName=questionnaire.getName();
				
				state="100";
				
				score="--";
				
				parenttype="naire";
			}
			oRow.put("user", userJson);
			oRow.put("id",trainHistoryReportItem.getTargetId());
			oRow.put("name", parentName);
			oRow.put("type", parenttype);
			
			String sourceJSONStr = trainHistoryReportItem.getSourceFromJSONStr();
			if(StringUtils.isNotBlank(sourceJSONStr)) {
				JSONObject ret = JSON.parseObject(sourceJSONStr);
				oRow.put("sourceType", ret.get("sourceType"));
				oRow.put("sourceId", ret.get("sourceId"));
				oRow.put("source", ret.get("sourceCode") + ":"+ret.get("sourceName"));
			}else {
				oRow.put("sourceType", "");
				oRow.put("sourceId", "");
				oRow.put("source", "");
			}
			
			
			oRow.put("end", trainHistoryReportItem.getEndtime());
			oRow.put("state", state);
			oRow.put("score",score);
			oRow.put("useTime",trainHistoryReportItem.getUseTime()!=null?trainHistoryReportItem.getUseTime():0l);

			JSONObject param=new JSONObject();
			param.put("parentId", trainBasic.getId());
			param.put("check",check);
			param.put("checkScore",checkScore);
			if(trainHistoryReportItem.getAnswerid()!=null&&!trainHistoryReportItem.getAnswerid().isEmpty()) {
				//存有answerid时取该值进行计算
				param.put("answerid", trainHistoryReportItem.getAnswerid());
			}
			oRow.put("option", param);
			
			oRow.put("totalScore", totalScore);
			oRow.put("passScore", passScore);
			oRow.put("passExam", passExam);
			
			oRow.put("option", param);
			
			oTable.add(oRow);
		}
		//排序 默认根据时间排序
		Comparator<Object> qComparator=null;
		if(request.getParameter("sidx").equals("name")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getString("name").compareTo(((JSONObject)o2).getString("name"));
				}
			};
		}else if(request.getParameter("sidx").equals("type")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getString("type").compareTo(((JSONObject)o2).getString("type"));
				}
			};
		}else if(request.getParameter("sidx").equals("useTime")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					return ((JSONObject)o1).getLong("useTime").compareTo(((JSONObject)o2).getLong("useTime"));
				}
			};
		}else if(request.getParameter("sidx").equals("sourceType")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					return ((JSONObject)o1).getString("sourceType").compareTo(((JSONObject)o2).getString("sourceType"));
				}
			};
		}else if(request.getParameter("sidx").equals("source")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					return ((JSONObject)o1).getString("source").compareTo(((JSONObject)o2).getString("source"));
				}
			};
		}
		String sortType=request.getParameter("sord");
		
		if(qComparator!=null) {
			if(sortType.equals("desc")) {
				
				qComparator=qComparator.reversed();//降序
			}
			oTable.sort(qComparator);
		}

		returnJSON.put("rows", oTable);
		returnJSON.put("total",nCount);
		return returnJSON;
	}
	/**多人过滤条件
	 * @param request
	 * @return
	 */
	private List<String> getUserFilter(JSONObject request){
		
		String employeeidCmd = "";
		String depidCmd = "";
		String visitoridCmd = "";
		String companyidCmd = "";
		//部门
		JSONArray depArray = new JSONArray();
		if (StringUtils.isNotBlank(request.getString("deps"))) {
			depArray = JSONArray.parseArray(request.getString("deps"));
		}
		//访客
		JSONArray visitorArray=new JSONArray();
		if (StringUtils.isNotBlank(request.getString("visitor"))) {
			visitorArray=JSONArray.parseArray(request.getString("visitor"));
		}
		//公司
		JSONArray companyArray=new JSONArray();
		if (StringUtils.isNotBlank(request.getString("company"))) {
			companyArray=JSONArray.parseArray(request.getString("company"));
		}
		//成员
		JSONArray userArray=new JSONArray();
		if (StringUtils.isNotBlank(request.getString("user"))) {
			userArray=JSONArray.parseArray(request.getString("user"));
		}
		
		List<String> oFitlerList = new ArrayList<String>();
		 
		Boolean isSelf=request.get("self")!=null?request.getBoolean("self"):false;
		
		if(isSelf){
			Employee self=dao.findById(GlobalInfo.getUserInfo(), Employee.class);
			oFitlerList.add((" Q.employee.id in (\'" + self.getId() + "\')"));
		}else {
			if (userArray != null&&userArray.size()>0) {
				for (Object str : userArray) {
					JSONObject obj=(JSONObject)str;
					if (employeeidCmd.isEmpty()) {
						employeeidCmd = "\'" + obj.getString("id") + "\'";
					} else {
						employeeidCmd += ",\'" + obj.getString("id") + "\'";
					}
				}
			}
			if (depArray!= null&&depArray.size()>0) {
				for (Object str : depArray) {
					JSONObject obj=(JSONObject)str;
					if (depidCmd.isEmpty()) {
						depidCmd = "\'" + obj.getString("id") + "\'";
					} else {
						depidCmd += ",\'" + obj.getString("id") + "\'";
					}
				}
			}
			if (visitorArray!= null&&visitorArray.size()>0) {
				for (Object str : visitorArray) {
					JSONObject obj=(JSONObject)str;
					if (visitoridCmd.isEmpty()) {
						visitoridCmd = "\'" + obj.getString("id") + "\'";
					} else {
						visitoridCmd += ",\'" + obj.getString("id") + "\'";
					}
				}
			}
			if (companyArray!= null&&companyArray.size()>0) {
				for (Object str : companyArray) {
					JSONObject obj=(JSONObject)str;
					if (companyidCmd.isEmpty()) {
						companyidCmd = "\'" + obj.getString("id") + "\'";
					} else {
						companyidCmd += ",\'" + obj.getString("id") + "\'";
					}
				}
			}
		}
		String strCmd = "";

		if (!employeeidCmd.isEmpty()) {
			List<String> list = Arrays.asList(employeeidCmd.split(","));

			List<List<String>> lids = CommonHelper.sliceList(list);

			for (List<String> lt : lids) {

				String strOper = "";
				if (strCmd.isEmpty()) {
					strOper = "  ";
				} else {
					strOper = " or ";
				}
				strCmd += strOper + ("   Q.employee.id in (" + StringUtils.join(lt, ",") + ")");
			}
		}
		if (!depidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   Q.employee.department.id in (" + depidCmd + ")");
		}
		if (!visitoridCmd.isEmpty()) {

			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("  Q.employee.id in (" + visitoridCmd + ")");

		}
		if (!companyidCmd.isEmpty()) {
			String strOper = "";
			if (strCmd.isEmpty()) {
				strOper = "  ";
			} else {
				strOper = " or ";

			}
			strCmd += strOper + ("   Q.employee.department.id in (" + companyidCmd + ")");
		}
		oFitlerList.add(strCmd);
		
		return oFitlerList;
	}
	/**学习档案报表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject trainRecordsReport(HttpServletRequest request){
		JSONObject requestJSON=trainRecordsReportDataCollection(request);
		JSONArray historyJsonObjects=requestJSON != null ? requestJSON.getJSONArray("rows") : null;
		int nTotal=requestJSON!=null ? requestJSON.getIntValue("total") :0;
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		//获取所有考试数据
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", userJson.getString("id"));
			oRow.setValue("name", userJson.getString("name"));
			oRow.setValue("totalScore", userJson.get("totalScore"));
			oRow.setValue("summaryScore", userJson.get("summaryScore"));
			oRow.setValue("summaryUseTime", userJson.get("summaryUseTime"));
			oRow.setValue("detail", userJson.get("detail"));
			oRow.setValue("offtime", userJson.get("offtime"));
			oRow.setValue("ontime", userJson.get("ontime"));
			oTable.addRow(oRow);
		}
		//排序
		return TableHelper.createJsonFromTable(request, oTable, nTotal);
	}
	
	/**导出学习档案
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainRecordsReport(HttpServletRequest request) throws IOException {
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONObject requestJSON=summaryDataCollection(request);
		JSONArray historyJsonObjects=requestJSON.getJSONArray("rows");
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);
			List<Object> oRow = new ArrayList<Object>();
			
			oRow.add(userJson.get("name"));
	
			oRow.add(userJson.get("totalScore"));
			
			oRow.add(userJson.get("summaryScore"));
			
			oRow.add(CommonHelper.formatSeconds(userJson.get("summaryUseTime")));
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_summaryStatistic"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "summary.xlsx");
		return response;
	}
	/**查询学习档案数据
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject trainRecordsReportDataCollection(HttpServletRequest request){
		// 分页
		// 是否需要分页
		// int nTotalCount = 0;
		int nStartIndex = 0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);
		nStartIndex = TableHelper.parseStartIndex(request);
		// 过滤
		JSONArray oTable = new JSONArray();
		JSONObject returnJSON = new JSONObject();
		
		JSONObject filterObj=new JSONObject();
		filterObj.put("deps", request.getParameter("deps"));
		filterObj.put("user", request.getParameter("user"));
		filterObj.put("visitor", request.getParameter("visitor"));
		filterObj.put("company", request.getParameter("company"));
		List<String> oFitlerList=this.getUserFilter(filterObj);
		
		oFitlerList.add("(Q.employee.deleted is null or Q.employee.deleted = 0)");
		String end = request.getParameter("endTime");
		String start = request.getParameter("startTime");
		if (start != null && start.length() > 2) {
			try {
				Timestamp startStamp = CommonHelper.PaserToTimestammp(start, "yyyy-MM-dd");
				oFitlerList.add("Q.joinTime>=\'" + startStamp + "\'");
			} catch (ParseException e) {

				e.printStackTrace();
			}
		}
		if (end != null && end.length() > 2) {
			try {
				Timestamp endStamp = CommonHelper.PaserToTimestammp(end, "yyyy-MM-dd");
				endStamp = new Timestamp(endStamp.getTime() + 3600 * 24 * 1000);
				oFitlerList.add("Q.joinTime<\'" + endStamp + "\'");
			} catch (ParseException e) {

				e.printStackTrace();
			}
		}
		String name = request.getParameter("name");
		String state = request.getParameter("state");
		if(name != null && !name.isEmpty()) {
			oFitlerList.add("Q.employee.name like \'%" + name + "\'%");
		}
		if(state != null && !state.equals("-1")) {
			oFitlerList.add("Q.employee.nState=\'" + state + "\'");
		}
		if(request.getParameter("ctype")!=null&&!request.getParameter("ctype").isEmpty()) {
		    
		    CommTree commtree=dao.findById(request.getParameter("ctype"),CommTree.class);
		    
		    List<CommTree> commtrees=new ArrayList<>();
		    
		    commtree.getAllChildrenList(commtrees);
		    
		    //同时查看子节点
		    Object[] arr=commtrees.stream().map(CommTree::getId).collect(Collectors.toList()).toArray();
		    
		    oFitlerList.add("Q.course.type in ( \'" + StringUtils.join(arr, "\',\'") + "\')");
		}
		JSONObject ret = CommonHelper.createAuthorityFilterByCode(
				TrainAuthorityCode._Train_TrainRecords_REPORT_MGR.toString(), observer, "Q.employee");

		if (!ret.containsKey(Authority.isaddmin)) {
			if(ret.get("cmd")!=null) {
				oFitlerList.add(ret.getString("cmd"));
			}
		}
		List<Object[]> courMemberReportItems = dao.findByHQL(
				"select sum(Q.useTime),sum(Q.point),sum(Q.course.score),Q.employee.name,Q.employee.id,sum(Q.offTime) from MemberReportItem as Q "
						+ TableHelper.buildfilter(oFitlerList, true)
						+ " group by Q.employee.id,Q.employee.name",
				Object[].class, nStartIndex, nRowsCount);
		
		Long count = Long.parseLong(dao.findCountByHQL(
				"select count(distinct Q.employee.id) from MemberReportItem as Q "
						+ TableHelper.buildfilter(oFitlerList, true)).toString());
		
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		
		for (int i = 0; i < courMemberReportItems.size(); i++) {

			Object[] members = courMemberReportItems.get(i);

			// 统计总用时和总学分
			JSONObject oRow = new JSONObject();

			String empid = members[4].toString();

			Employee emp = dao.findById(empid, Employee.class);
			if(emp.getClass().equals(Visitor.class)){
				oRow.put("socialCode", emp.getDepartment().getCompanyCertCode());
				oRow.put("trade", emp.getDepartment().getCompanyType());
			}else {
				oRow.put("socialCode", setting.getSocyCode());
				oRow.put("trade", setting.getWorkType());
			}
			

			oRow.put("detail", emp.getDetailMessage());
			//培训评估列，线上培训用时 线下培训用时
			oRow.put("offtime", members[5]!=null?members[5].toString():"");
			//培训评估列，线上培训用时 线下培训用时
			oRow.put("ontime", (Long) members[0] - ((members[5]) != null ? (Long) members[5] : 0));

			oRow.put("id", members[4]);
			oRow.put("name", members[3]);
			oRow.put("totalScore", CommonHelper.roundNoOf((Double) members[2], 1));
			oRow.put("summaryScore", CommonHelper.roundNoOf((Double) members[1], 1));
			oRow.put("summaryUseTime", (Long) members[0]);
			oTable.add(oRow);
		}
		// 排序
		Comparator<Object> qComparator = null;
		if (request.getParameter("sidx").equals("summaryScore")) {//获取学分
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {

					return ((JSONObject) o1).getDouble("summaryScore")
							.compareTo(((JSONObject) o2).getDouble("summaryScore"));
				}
			};
		} else if (request.getParameter("sidx").equals("name")) {//名称
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {

					return ((JSONObject) o1).getString("name").compareTo(((JSONObject) o2).getString("name"));
				}
			};
		} else if (request.getParameter("sidx").equals("summaryUseTime")) {//总用时
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {

					Long o1Time=((JSONObject) o1).getString("summaryUseTime").isEmpty() ? 0 :  ((JSONObject) o1).getLong("summaryUseTime") ;
					Long o2Time=((JSONObject) o2).getString("summaryUseTime").isEmpty() ? 0 :  ((JSONObject) o2).getLong("summaryUseTime") ;

					return o1Time.compareTo(o2Time);
				}
			};
		} else if (request.getParameter("sidx").equals("totalScore")) {//总学分
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {

					return ((JSONObject) o1).getDouble("totalScore")
							.compareTo(((JSONObject) o2).getDouble("totalScore"));
				}
			};
		} else if (request.getParameter("sidx").equals("detail")) {//成员信息
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {

					return ((JSONObject) o1).getString("detail").compareTo(((JSONObject) o2).getString("detail"));
				}
			};
		} else if (request.getParameter("sidx").equals("ontime")) {//线上培训用时
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					Long o1Time=((JSONObject) o1).getString("ontime").isEmpty() ? 0 :  ((JSONObject) o1).getLong("ontime") ;
					Long o2Time=((JSONObject) o2).getString("ontime").isEmpty() ? 0 :  ((JSONObject) o2).getLong("ontime") ;

					return o1Time.compareTo(o2Time);

 				}
			};
		}  else if (request.getParameter("sidx").equals("offtime")) {//线下培训用时
			qComparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					Long o1Time=((JSONObject) o1).getString("offtime").isEmpty() ? 0 :  ((JSONObject) o1).getLong("offtime") ;
					Long o2Time=((JSONObject) o2).getString("offtime").isEmpty() ? 0 :  ((JSONObject) o2).getLong("offtime") ;

					return o1Time.compareTo(o2Time);
				}
			};
		}
		
		if (request.getParameter("sord").equals("desc")) {
			qComparator = qComparator.reversed();
		}

		oTable.sort(qComparator);
		returnJSON.put("rows", oTable);
		returnJSON.put("total", count);
		return returnJSON;
	}
	
	/**查询学习档案数据
	 * @param request
	 * @return
	 * @throws IOException 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject trainRecordsDetailCollection(HttpServletRequest request){
		
		Employee emp=dao.findById(request.getParameter("id"), Employee.class);
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		
		int nRowsCount =TableHelper.parseRows(request);
		//累计总学时-计算累计总学时
		float totalTime=0;
		float offTotalTime=0;
		//本年累计学时
		float yearTime=0;
		float yearOffTime=0;
		//本月累计学时
		float monOffTime=0;
		float monTime=0;
		//构造本月时间戳
		Timestamp mtimeBegin=CommonHelper.getMonthBegin();
		Timestamp mtimeEnd=CommonHelper.getMonthEnd();
		//构造本年度时间戳
		Timestamp ytimeBegin=CommonHelper.getYearBegin();
		Timestamp ytimeEnd=CommonHelper.getYearEnd();
		//年度平均考核分
		float yscore = 0,mscore=0,tscore=0;
		//月度平均考核分
		//考试测评
		JSONObject data=emp.getJSONDataDetail();
		
		JSONArray details=new JSONArray();
		
		Long count=0l;
		
		if(request.getParameter("isManual")!=null&&Boolean.parseBoolean(request.getParameter("isManual"))) {
			//课程明细

			TrainRecord it=dao.findByPrimaryParamater(dao.getSession(),"from TrainRecord as Q where Q.employee.id=?0", TrainRecord.class,emp.getId());
			count=it.getTrainRecordItems().size()+0l;
			for (TrainRecordItem trainRecord : it.getTrainRecordItems()) {
				
				JSONObject item=new JSONObject();

				item.put("id", it.getEmployee().getId());
				item.put("cName", trainRecord.getName());
				item.put("cType", trainRecord.getType());
				item.put("cTime", trainRecord.getTime());
				item.put("cScore", trainRecord.getResult());
				item.put("cTeacher", trainRecord.getLecturer());
				item.put("cSystemName",trainRecord.getSystem());
				
				details.add(item);
			}
			//累计总学时-计算累计总学时
			 totalTime=it.getOnTotal()+it.getOffTotal();
			 offTotalTime=it.getOffTotal();
			//本年累计学时
			 yearTime=it.getOnYearTotal()+it.getOffYearTotal();
			 yearOffTime=it.getOffYearTotal();
			//本月累计学时
			 monOffTime=it.getOffMonthTotal();
			 monTime=it.getOffMonthTotal()+it.getOnMonthTotal();;
			//年度平均考核分
			 yscore=it.getExamResultYearTotal();
			 mscore=it.getExamResultMonthTotal();
			 tscore=it.getExamResultTotal();
			
		}else {
			//课程明细
		    List<TrainHistoryReportItem> items=dao.findPartPageByHQL(dao.getSession(),"from TrainHistoryReportItem as Q where Q.employee.id=?0 and Q.type=0", TrainHistoryReportItem.class,nStartIndex,nRowsCount,emp.getId());
            count=Long.parseLong(dao.findCountByHQL(dao.getSession(),"select count(*) from TrainHistoryReportItem as Q where Q.employee.id=?0 and Q.type=0",emp.getId()).toString());
			
            CommTree ct=null;dao.findById(request.getParameter("ctype"),CommTree.class);
            
            if(request.getParameter("ctype")!=null||request.getParameter("ctype").isEmpty()) {
                
                ct=dao.findById(request.getParameter("ctype"),CommTree.class);
            }
            
			for (TrainHistoryReportItem tr : items) {
				
				JSONObject item=new JSONObject();
				TrainBasic train=tr.getTrainBasic();
				if(ct!=null) {
				    if(!ct.contain(train.getType())) {
				        continue;
				    }
				}
				
				item.put("id", tr.getEmployee().getId());
				item.put("cName", train.getName());
				item.put("cType", train.getTrainType());
				item.put("cTime", Math.round(tr.getHourTime()*100)/100f);//保留两位小数
				item.put("cScore", tr.getScore());
				item.put("cTeacher", train.getLectureString());
				//学时计算
				CourseMemberAnswer answer=null;
				if(tr.getAnswerid()!=null) {
					answer=dao.findById(dao.getSession(), tr.getAnswerid(), CourseMemberAnswer.class);
				}else {
					answer=dao.findById(dao.getSession(), train.getId(), Course.class).getAnswer(emp);
				}
				if(answer!=null) {
					//获取线下年度总课时
					totalTime+=answer.getTaskHourTime();
					offTotalTime+=answer.getTaskHourTime(CourseTaskType_enum.offlinetask);
					yearOffTime+=answer.getTaskHourTime(ytimeBegin,ytimeEnd,CourseTaskType_enum.offlinetask);
					monOffTime+=answer.getTaskHourTime(mtimeBegin,mtimeEnd,CourseTaskType_enum.offlinetask);
					yearTime+=answer.getTaskHourTime(ytimeBegin,ytimeEnd);
					monTime+=answer.getTaskHourTime(mtimeBegin,mtimeEnd);
					
					float score=answer.getCourse().getAssessScore(answer);
					if(answer.getLastupdateTime()!=null) {
						//年度均分
						if(answer.getLastupdateTime().after(ytimeBegin)&&answer.getLastupdateTime().before(ytimeEnd)) {
							yscore+=score;
						}
						//月度均分
						if(answer.getLastupdateTime().after(mtimeBegin)&&answer.getLastupdateTime().before(mtimeEnd)) {
							mscore+=score;
						}
						//总均分
						tscore+=answer.getCourse().getTaskTotalHourTime();
					}
					
				}
				details.add(item);
			}
		}

		//线下学时
		data.put("ofTotal", offTotalTime);
		data.put("ofCurMon", monOffTime);
		data.put("ofCurYear", yearOffTime);
		//线上学时
		data.put("onTotal", totalTime-offTotalTime);
		data.put("onCurMon", monTime-monOffTime);
		data.put("onCurYear", yearTime-yearOffTime);
		//输出平均分
		data.put("tscore", tscore);
		data.put("yscore", yscore);
		data.put("mscore", mscore);
		
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		
		if(emp.getClass().equals(Visitor.class)){
			data.put("socialCode", emp.getDepartment().getCompanyCertCode());
			data.put("trade", emp.getDepartment().getCompanyType());
			data.put("workSpace", emp.getDepartment().getName());
		}else {
			data.put("workSpace", setting.getComanyName());
			data.put("socialCode", setting.getSocyCode());
			data.put("trade", setting.getTrainType());
		}

		//
		List<Certificate> ants = dao.findByHQL(dao.getSession(),"from Certificate where staffCode=?0",Certificate.class,emp.getCode());
		if(ants.size()>0) {
			String cert="";
			for (Certificate certificate : ants) {
				
				cert+=certificate.getCertName()+";";
			}
			data.put("honor", cert);
		}
		//平台名称
		data.put("systemName", setting.getSystemName());
		//输出考试测评？
		data.put("total", count);
		data.put("trainDetails", details);
		return data;
	}
	/**导出学习档案明细
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainRecordsDetails(HttpServletRequest request) throws IOException {
		
		Employee emp=dao.findById(request.getParameter("id"), Employee.class);
		
		JSONObject os=trainRecordsDetailCollection(request);
		
		os.put("picture", CommonHelper.getImageBase64Str(DistributionBaseMgr.getAbsolutePath(emp.getHeadportraitUrlServerPath())));
		
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 

			String xmlName="course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".doc";
			String customName= "course_training_records.doc";
			response = CommonHelper.exportFile(os ,templateFileDes ,xmlName, docxName,customName,false,null, distribute,false);  
			
		} catch (IOException e) {

			e.printStackTrace();
		}
		return response;
	}
	/**导出手动上传的学习档案明细
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainRecordsManualDetails(HttpServletRequest request) throws IOException {
		
		Employee emp=dao.findById(request.getParameter("id"), Employee.class);
		
		JSONObject os=trainRecordsDetailCollection(request);
		
		os.put("picture", CommonHelper.getImageBase64Str(DistributionBaseMgr.getAbsolutePath(emp.getHeadportraitUrlServerPath())));
		
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 

			String xmlName="course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="course_training_records_Detail"+CommonHelper.getModuleFileLanguageType(request)+".doc";
			String customName= "course_training_records.doc";
			response = CommonHelper.exportFile(os ,templateFileDes ,xmlName, docxName,customName,false,null, distribute,false);  
			
		} catch (IOException e) {

			e.printStackTrace();
		}
		return response;
	}
	/**导入学习档案记录
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importTrainRecordsDetails(String param) throws IOException {
		try {
			
			JSONArray inners=(JSONArray) JSONArray.parse(param);
			
			for (int i = 0; i < inners.size(); i++) {
				
				JSONObject json=inners.getJSONObject(i);
				
				Employee emp=dao.findByPrimaryParamater(dao.getSession(), "from Employee where code=?0", Employee.class, json.getString("code"));
				
				if(emp==null) {
					
					return OperResult.onlyCreateResult(OperResult.Failed,"employee code:"+json.getString("code")+" is valid");
				}
				//检测传入参数是否正确
				TrainRecord trainRecord=dao.findByPrimaryParamater(dao.getSession(),"from TrainRecord as Q where Q.employee.code=?0",TrainRecord.class,json.getString("code"));
				if(trainRecord==null) {
					trainRecord=new TrainRecord();
				}
				JSONObject ontotal=json.getJSONObject("trainResult").getJSONObject("online");
				
				JSONObject offtotal=json.getJSONObject("trainResult").getJSONObject("offline");
				
				JSONObject examtotal=json.getJSONObject("trainResult").getJSONObject("examResult");
						
				trainRecord.setEmployee(emp);
				
				trainRecord.setOnTotal(ontotal.getFloat("total"));
				trainRecord.setOnYearTotal(ontotal.getFloat("year"));
				trainRecord.setOnMonthTotal(ontotal.getFloat("month"));
				
				trainRecord.setOffTotal(offtotal.getFloat("total"));
				trainRecord.setOffYearTotal(offtotal.getFloat("year"));
				trainRecord.setOffMonthTotal(offtotal.getFloat("month"));
				
				trainRecord.setExamResultTotal(examtotal.getFloat("total"));
				trainRecord.setExamResultYearTotal(examtotal.getFloat("year"));
				trainRecord.setExamResultMonthTotal(examtotal.getFloat("month"));
				
				JSONArray trainResultDetail=json.getJSONArray("trainResultDetail");
				
				for (int j = 0; j < trainResultDetail.size(); j++) {
					
					JSONObject detail=trainResultDetail.getJSONObject(j);
					
					TrainRecordItem item=new TrainRecordItem();
					
					item.setName(detail.getString("name"));
					
					item.setLecturer(detail.getString("lecturer"));
					
					item.setResult(detail.getFloat("result"));
					
					item.setType(2);
					
					item.setTime(detail.getFloat("time"));
					
					item.setSystem(detail.getString("system"));
					
					dao.save(item);
					
					trainRecord.getTrainRecordItems().add(item);
				}
				dao.save(trainRecord);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.onlyCreateResult(OperResult.Failed,e.toString());
		}
		
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}
	/**查询学时明细列表
	 * @param request
	 * @return
	 */
	public JSONObject trainRecordsDetail(HttpServletRequest request) {
		JSONObject requestJSON=trainRecordsDetailCollection(request);
		JSONArray historyJsonObjects=requestJSON != null ? requestJSON.getJSONArray("trainDetails") : null;
		int nTotal=requestJSON!=null ? requestJSON.getIntValue("total") :0;
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		//获取所有考试数据
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", userJson.getString("id"));
			oRow.setValue("cName", userJson.getString("cName"));
			oRow.setValue("cType", userJson.get("cType"));
			oRow.setValue("cTime", userJson.get("cTime"));
			oRow.setValue("cTeacher", userJson.get("cTeacher"));
			oRow.setValue("cScore", userJson.get("cScore"));
			oTable.addRow(oRow);
		}
		//排序
		return TableHelper.createJsonFromTable(request, oTable, nTotal);
	}
	/**对比统计分析
	 * @param request
	 * @return
	 */
	public JSONObject queryComparaReportList(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		//获取参数
		JSONObject rowsData=queryComparamDataCollection(request);
		
		JSONArray rows=rowsData.getJSONArray("oRows");
		
		int nTotalCount=rowsData.getIntValue("total");
		if(rows!=null&&rows.size()!=0) {
			for (Object object : rows) {
				JSONObject row=(JSONObject)object;
				DataRow oRow = oTable.newRow();
				for (String key : row.keySet()) {
					oRow.setValue(key, row.getString(key));
				}
				oTable.addRow(oRow);
			}
		}

		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	public JSONObject queryComparamData(HttpServletRequest request) {
		//获取部门加入初始化参数//
		JSONObject postData=JSONObject.parseObject(request.getParameter("postData"));
		JSONArray colNames=JSONArray.parseArray(request.getParameter("colNames"));
		JSONArray colModel=JSONArray.parseArray(request.getParameter("colModel"));
		JSONArray queryColums=JSONArray.parseArray(postData.getString("querycolumn"));
		JSONArray departs=new JSONArray();
		Set<Department> departments=queryDepartmentCollection(request);
		JSONObject backJSON=new JSONObject();
		
		//部门信息加入表格初始化参数构造表格
		for (Department depart :departments) {
			String departJsonAvgHead="DepartmentAvg"+depart.getId();
			String departJsonPassHead="DepartmentPass"+depart.getId();
			queryColums.add(departJsonAvgHead);
			queryColums.add(departJsonPassHead);
			colNames.add(LangHelper.getMessage("auto_1913")+"("+depart.getName()+")");
			colNames.add(LangHelper.getMessage("auto_1914")+"("+depart.getName()+")");
			JSONObject departAvgJSON=new JSONObject();
			departAvgJSON.put("name", departJsonAvgHead);
			departAvgJSON.put("sortable", false);
			JSONObject departPassJSON=new JSONObject();
			departPassJSON.put("name", departJsonPassHead);
			departPassJSON.put("sortable", false);
			colModel.add(departAvgJSON);
			colModel.add(departPassJSON);
			departs.add(depart.getName());
		}
		postData.put("querycolumn", queryColums.toJSONString());
		backJSON.put("postData", postData);
		backJSON.put("colNames", colNames);
		backJSON.put("colModel", colModel);
		backJSON.put("departs", departs);
		return backJSON;
	}
	public JSONObject queryComparamChart(HttpServletRequest request){
		
		JSONObject data=new JSONObject();
		
		JSONArray name=new JSONArray();
		
		JSONArray avg=new JSONArray();
		
		JSONArray pass=new JSONArray();
		
		JSONArray count=new JSONArray();
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("papers"));
		
		String id=ary.getJSONObject(0).getString("id");
		
		Examination exam=dao.findById(id, Examination.class);
		
		CourseTaskExamination cte=dao.findById(id, CourseTaskExamination.class);
		
		HashMap<Department, List<Employee>> dmap=new HashMap<Department, List<Employee>>();
		
		if(exam!=null) {
			//考试
			if(exam.isPart()&&exam.getOwnerTrainClass()!=null) {
				//班级中
				dmap=exam.getOwnerTrainClass().getDepartmentMemberMap(dao,true);
				
			}else {
				dmap=exam.getDepartmentMemberMap(dao,true);
			}
		}else if(cte!=null) {
			//课程
			Course course=cte.getOwner();
			
			if(course.isPart()&&course.getOwnerTrainClass()!=null) {
				//班级中
				if(course.getOwnerTrainClass() != null)
				{
					dmap=course.getOwnerTrainClass().getDepartmentMemberMap(dao,true);
				}
			}else {
				dmap=course.getDepartmentMemberMap(dao,true);
			}
		}
		for (Department department : dmap.keySet()) {
			if(exam!=null) {
				avg.add(String.format("%.1f", exam.getAvgScore_Employee(dmap.get(department))));
				pass.add(String.format("%.1f", exam.getPssRate_Employee(dmap.get(department))));
			}else {
				avg.add(String.format("%.1f", cte.getAvgScore_Employee(dmap.get(department))));
				pass.add(String.format("%.1f", cte.getPssRate_Employee(dmap.get(department))));
			}
			name.add(department.getName());
			count.add(dmap.get(department)!=null?dmap.get(department).size():0);
		}
		data.put("names", name);
		data.put("avg", avg);
		data.put("pass", pass);
		data.put("count", count);
		return data;
	}
	public Set<Department> queryDepartmentCollection(HttpServletRequest request){
		JSONArray ary = JSONArray.parseArray(request.getParameter("papers"));//考试集合
		Set<Department> departmentSets=new HashSet<Department>();
		if(ary==null||ary.size()==0) {
			return departmentSets;
		}
		/*String state=request.getParameter("state");
		Boolean isLeave=null;
		if(state!=null&&!state.equals("-1")) {
			if(state.equals(EmployeeState.WORK.toString())) {
				isLeave=true;
			}else {
				isLeave=false;
			}
		}*/
		Boolean isLeave=true;//对比统计报表只查询在职人员
		//解析paper获取部门信息
		for (Object object : ary) {
			JSONObject paperJson=(JSONObject)object;
			String paperId=paperJson.getString("id");
			ExaminationPaper paper=dao.findById(paperId, ExaminationPaper.class);
			if(paper.getExamination()!=null) {
				//考试
				Examination examination=paper.getExamination();
				if(examination.isPart()&&examination.getOwnerTrainClass()!=null) {
					//班级中
					TrainClass trainClass=examination.getOwnerTrainClass();
					
					departmentSets.addAll(trainClass.getDepartmentMemberMap(dao,isLeave).keySet());
					
				}else {
					departmentSets.addAll(examination.getDepartmentMemberMap(dao,isLeave).keySet());
				}
			}else if(paper.getCourse()!=null) {
				//课程
				Course course=paper.getCourse();
				
				if(course.isPart()&&course.getOwnerTrainClass()!=null) {
					//班级中
					if(course.getOwnerTrainClass() != null)
					{
						TrainClass trainClass=course.getOwnerTrainClass();
					
						departmentSets.addAll(trainClass.getDepartmentMemberMap(dao,isLeave).keySet());
					}
				}else {
					departmentSets.addAll(course.getDepartmentMemberMap(dao,isLeave).keySet());
				}
			} else if (paper.getCompProcess() != null) {
				// 竞赛
				CompProcess compProcess = paper.getCompProcess();
				departmentSets.addAll(compProcess.getDepartmentMemberMap(dao, isLeave).keySet());
			}
		}
		return departmentSets;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportComparaForm(HttpServletRequest request) throws IOException {
	
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONArray gridDepart=JSONArray.parseArray(request.getParameter("colNames"));//new String(request.getParameter("colNames").getBytes("ISO-8859-1"),"utf-8"));
		//获取数据集合
		JSONObject rowsData=queryComparamDataCollection(request);
		Set<Department> departs=queryDepartmentCollection(request);
		List<Department> depatList=new ArrayList<Department>();
		for (Department department : departs) {
			depatList.add(department);
		}
		JSONArray rows=rowsData.getJSONArray("oRows");
		List<Object> HeadInit=new ArrayList<Object>();
		for (int i = 0; i < gridDepart.size(); i++) {
			String headName=gridDepart.getString(i);
			if(headName.equals("id")) {
				continue;
			}
			HeadInit.add(headName);
		}
		list.add(HeadInit);
		for (int i = 0; i < rows.size(); i++) {
			
			JSONObject row=rows.getJSONObject(i);
			List<Object> exportRow=new ArrayList<Object>();
			//动态加载公司
			int rowIndex=0;
			int departIndex=0;
			int departTime=0;
			for (String key : row.keySet()) {
				
				if(key.equals("id")){
					rowIndex++;
					continue;
				}
				if(rowIndex>4) {
					for (int j = departIndex; j < depatList.size(); j++) {
						if(key.contains(depatList.get(j).getId())) {
							if(departIndex==j&&departTime!=0) {
								departIndex=departIndex+1;
								departTime=0;
							}else {
								departIndex=j;
								departTime++;
							}
							exportRow.add(row.getString(key));
							break;
						}else {
							exportRow.add(null);
							exportRow.add(null);
							departIndex=j+1;
						}
					}
				}else {
					exportRow.add(row.getString(key));
				}


				rowIndex++;
			}
			
			list.add(exportRow);
		}
		
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/comparamAnalyze_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "comparamAnalyze.xlsx",1);
		return response;
	}
	public JSONObject queryComparamDataCollection(HttpServletRequest request) {
		//分页
		//int nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;
		if(request.getParameter("page")!=null) {
			nRowsCount = Integer.parseInt(request.getParameter("rows"));
			nStartIndex =((Integer.parseInt(request.getParameter("page"))) - 1)*nRowsCount;
		}
		//获取考试集合
		JSONArray ary = JSONArray.parseArray(request.getParameter("papers"));//考试集合
		JSONArray backArray=new JSONArray();
		JSONObject backJson=new JSONObject();
		
		if(ary==null||ary.size()==0) {
			return backJson;
		}
		//离职状态、对比统计默认为在职 true
		Boolean state=true;
		
		//权限范围过滤
		List<Employee> employeeFilters=this.trainWebServer.authorityRangeFilter(TrainAuthorityCode._Train_ComparaStatistic_REPORT_MGR.toString());
		//int total=ary.size();
		//过滤
		//排序
		//int departCount=0;
		for (int i = 0; i < ary.size(); i++) {
			
			JSONObject paperJson=ary.getJSONObject(i);
			String paperId=paperJson.getString("id");
			//String paperName=paperJson.getString("name");
			ExaminationPaper paper=dao.findById(paperId, ExaminationPaper.class);
			if(employeeFilters.size()>0) {
				if(employeeFilters.contains(paper.getCreater()));
			}
			String paperName=paper.getName();
			if(paper.getExamination()!=null) {
				//考试
				JSONObject oRow =new JSONObject(true);
				Examination examination=paper.getExamination();

				oRow.put("id", examination.getId());
				oRow.put("name", paperName);
				oRow.put("type", ""+LangHelper.getMessage("examinationtask")+"");

				//List<Department> departments=new ArrayList<Department>();
				List<Employee> employees=new ArrayList<Employee>();
				//部门与该考试中的该部门成员集合
				HashMap<Department,List<Employee>> depHash=new HashMap<Department,List<Employee>>();
				if(examination.isPart()&&examination.getOwnerTrainClass()!=null) {
					//班级中
					TrainClass trainClass=examination.getOwnerTrainClass();
					
					//departments=trainClass.getOutDepartment() ;
					
					employees=trainClass.getEmployeeMemberList(dao,state);
					
					depHash=trainClass.getDepartmentMemberMap(dao,state);
				}else {
					//departments=examination.getDepartment();
					
					depHash=examination.getDepartmentMemberMap(dao,state);
					
					employees=examination.getEmployeeMemberList(dao,state);
				}
				oRow.put("average", String.format("%.1f", examination.getAvgScore_Employee(employees)));
				oRow.put("passRate",String.format("%.1f", examination.getPssRate_Employee(employees)));
				/*
				 * for (Department depart :departments) { //获取所有部门成绩 String
				 * departAvgHead="DepartmentAvg"+depart.getId(); String
				 * departPassHead="DepartmentPass"+depart.getId(); oRow.put(departAvgHead,
				 * examination.getAvgScore_Department(depart)); oRow.put(departPassHead,
				 * examination.getPassRate_Department(depart)); departCount++; }
				 */
				for (Department depart : depHash.keySet()) {
					
					List<Employee> es=depHash.get(depart);
					//获取所有部门成绩
					String departAvgHead="DepartmentAvg"+depart.getId();
					String departPassHead="DepartmentPass"+depart.getId();
					oRow.put(departAvgHead, String.format("%.1f", examination.getAvgScore_Employee(es)));
					oRow.put(departPassHead, String.format("%.1f", examination.getPssRate_Employee(es)));
					//departCount++;
				}

				backArray.add(oRow);
			}else if(paper.getCourse()!=null) {
				//课程
				Set<CourseTaskExamination> courseTaskExaminations=paper.getCourseTaskExaminationList();
				JSONObject oRow =new JSONObject(true);
				Course course=paper.getCourse();
				CourseTaskExamination courseTaskExamination=null;
				for (CourseTaskExamination ce : courseTaskExaminations) {
					if(ce == null)
					{
						continue;
					}
					if(ce.getExaminationPaper()!=null&&ce.getExaminationPaper().getId().equals(paperId)) {
						
						courseTaskExamination=ce;
						break;
					}
				}
				if(courseTaskExamination==null) {
					continue;
				}
				oRow.put("id", courseTaskExamination.getId());
				oRow.put("name", paperName);
				oRow.put("type", ""+LangHelper.getMessage("4000_30")+"");
				//List<Department> departments=new ArrayList<Department>();
				List<Employee> employees=new ArrayList<Employee>();
				HashMap<Department,List<Employee>> depHash=new HashMap<Department,List<Employee>>();
				if(course.isPart()&&course.getOwnerTrainClass()!=null) {
					//班级中
					TrainClass trainClass=course.getOwnerTrainClass();
					if(trainClass != null)
					{
					//departments=trainClass.getOutDepartment();
					depHash=trainClass.getDepartmentMemberMap(dao,state);
					
					employees=trainClass.getEmployeeMemberList(dao,state);
					}
					else
					{
						continue;
					}
					
				}else{
					//departments=course.getOutDepartment();					
					depHash=course.getDepartmentMemberMap(dao,state);
					
					employees=course.getEmployeeMemberList(dao,state);
				}
				oRow.put("average", String.format("%.1f", courseTaskExamination.getAvgScore_Employee(employees)));
				oRow.put("passRate",String.format("%.1f",  courseTaskExamination.getPssRate_Employee(employees)));
				/*
				 * for (Department depart :departments) { //获取所有部门成绩 String
				 * departAvgHead="DepartmentAvg"+depart.getId(); String
				 * departPassHead="DepartmentPass"+depart.getId(); oRow.put(departAvgHead,
				 * courseTaskExamination.getAvgScore_Department(depart));
				 * oRow.put(departPassHead,
				 * courseTaskExamination.getPassRate_Department(depart)); departCount++; }
				 */
				for (Department depart : depHash.keySet()) {
					List<Employee> es=depHash.get(depart);
					//获取所有部门成绩
					String departAvgHead="DepartmentAvg"+depart.getId();
					String departPassHead="DepartmentPass"+depart.getId();
					oRow.put(departAvgHead,String.format("%.1f",  courseTaskExamination.getAvgScore_Employee(es)));
					oRow.put(departPassHead,String.format("%.1f",  courseTaskExamination.getPssRate_Employee(es)));
					//departCount++;
				}
				backArray.add(oRow);
			} else if (paper.getCompProcess() != null) {
				// 竞赛
				CompProcess compProcess = paper.getCompProcess();
				JSONObject oRow = new JSONObject(true);
				Examination examination = null;
				for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
					if (examination != null) {
						break;
					}
					for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
						if (task.getExamination().getPaper().getId().equals(paperId)) {
							examination = task.getExamination();
							break;
						}
					}
				}
				if (examination != null) {
					oRow.put("id", examination.getId());
					oRow.put("name", paperName);
					oRow.put("type", LangHelper.getMessage("x_0158"));
					//List<Department> departments = new ArrayList<Department>();
					List<Employee> employees = new ArrayList<Employee>();
					HashMap<Department, List<Employee>> depHash = new HashMap<Department,List<Employee>>();
					//departments = course.getOutDepartment();
					depHash = compProcess.getDepartmentMemberMap(dao, state);
					employees = compProcess.getEmployeeMemberList(dao, state);
					oRow.put("average", String.format("%.1f", examination.getAvgScore_Employee(employees)));
					oRow.put("passRate", String.format("%.1f", examination.getPssRate_Employee(employees)));
					/*
					 * for (Department depart :departments) { //获取所有部门成绩 String
					 * departAvgHead="DepartmentAvg"+depart.getId(); String
					 * departPassHead="DepartmentPass"+depart.getId(); oRow.put(departAvgHead,
					 * courseTaskExamination.getAvgScore_Department(depart));
					 * oRow.put(departPassHead,
					 * courseTaskExamination.getPassRate_Department(depart)); departCount++; }
					 */
					for (Department depart : depHash.keySet()) {
						List<Employee> es = depHash.get(depart);
						// 获取所有部门成绩
						String departAvgHead = "DepartmentAvg" + depart.getId();
						String departPassHead = "DepartmentPass" + depart.getId();
						oRow.put(departAvgHead, String.format("%.1f", examination.getAvgScore_Employee(es)));
						oRow.put(departPassHead, String.format("%.1f", examination.getPssRate_Employee(es)));
						//departCount++;
					}
					backArray.add(oRow);
				}
			}
		}
		//分页
		JSONArray pageArray=new JSONArray();
		for (int i = nStartIndex; i < backArray.size()&&i<(nStartIndex+nRowsCount); i++) {
			
			pageArray.add(backArray.get(i));
		}
		backJson.put("oRows", pageArray);
		backJson.put("total", backArray.size());
		return backJson;
	}
	public JSONObject queryDistributeScore_Analyze(HttpServletRequest request) {
		
		return queryDistributeScoreDataCollection(request);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportPaperAnalyze(HttpServletRequest request) {
		
		JSONObject obj=queryDistributeScoreDataCollection(request);
		//考试集合
		JSONArray ary = JSONArray.parseArray(request.getParameter("papers"));//考试集合
		
		for (Object object : ary) {
			JSONObject paperJson=(JSONObject)object;
			String paperId=paperJson.getString("id");
			ExaminationPaper paper=dao.findById(paperId, ExaminationPaper.class);
			obj.put("name", paper.getName());
		}
		//输出具体信息
		obj.put("picture", request.getParameter("charts"));
		
		
		
		ResponseEntity<byte[]> response = null;
		try {
			String templateFileDes=   CommonHelper.getTemplateDir("paper_analyze_export"+CommonHelper.getModuleFileLanguageType(request)+".xml");//得到模板文件所在位置 

			String xmlName="paper_analyze_export"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			
			String docxName="paper_analyze_export"+CommonHelper.getModuleFileLanguageType(request)+".doc";
			
			String customName= "paper_analyze.doc";
			
			response = CommonHelper.exportFile(obj ,templateFileDes ,xmlName, docxName,customName,false,null, distribute,false);  
			
		} catch (IOException e) {

			e.printStackTrace();
		}
		return response;
	}
	public JSONObject queryDistributeScoreDataCollection(HttpServletRequest request) {
		
		JSONObject scoreJsonObject=new JSONObject();
		JSONArray scoreArray=new JSONArray();
		//String analyzeType=request.getParameter("analyzeType");
		JSONArray labels=new JSONArray();
		JSONArray avgArray=new JSONArray();
		JSONArray passRateArray=new JSONArray();
		JSONArray examedPassRateArray=new JSONArray();
		JSONArray wrongRateArray=new JSONArray();//错题率
		JSONArray departmentsArray=new JSONArray();
		//最高分
		JSONArray highArray=new JSONArray();
		//最低分
		JSONArray lowerArray=new JSONArray();
		//区分度
		JSONArray partArray=new JSONArray();
		//难度系数
		JSONArray diffRateArray=new JSONArray();
		//标准差
		JSONArray standardxArray=new JSONArray();
		
		if(request.getParameter("departments")!=null&&request.getParameter("departments").length()>4) {
			departmentsArray=JSONArray.parseArray(request.getParameter("departments"));
		}
		JSONArray companysArray=new JSONArray();
		if(request.getParameter("companys")!=null&&request.getParameter("companys").length()>4) {
			companysArray=JSONArray.parseArray(request.getParameter("companys"));
		}
		
		
		List<Department> filtDepartments=new ArrayList<Department>();
		for (int i = 0; i <departmentsArray.size(); i++) {
			
			JSONObject departjson=departmentsArray.getJSONObject(i);
			filtDepartments.add(dao.findById(departjson.getString("id"), Department.class));
		}
		
		for (int i = 0; i <companysArray.size(); i++) {

			JSONObject departjson=companysArray.getJSONObject(i);
			filtDepartments.add(dao.findById(departjson.getString("id"), Department.class));
		}
		
		
		boolean hasFilterDepart=filtDepartments.size()>0;
		/*
		 * JSONObject chartData=JSON.parseObject(request.getParameter("config"));
		 * JSONArray labels=chartData.getJSONArray("labels"); JSONArray
		 * datasets=chartData.getJSONArray("datasets");
		 */
		//考试集合
		JSONArray ary = JSONArray.parseArray(request.getParameter("papers"));//考试集合
		List<Double> scoreList=new ArrayList<Double>();
		String state=request.getParameter("state");
		Boolean isLeave=null;
		if(state!=null&&!state.equals("-1")) {
			if(state.equals(Integer.toString(EmployeeState.LEAVE.ordinal()))) {
				isLeave=false;
			}else {
				isLeave=true;
			}
		}
		//权限范围过滤
		List<Employee> employeeFilters=this.trainWebServer.authorityRangeFilter(TrainAuthorityCode._Train_PaperAnalyze_REPORT_MGR.toString());
		//解析paper获取成绩
		for (Object object : ary) {
			JSONObject paperJson=(JSONObject)object;
			String paperId=paperJson.getString("id");
			ExaminationPaper paper=dao.findById(paperId, ExaminationPaper.class);
			if(employeeFilters.size()>0) {
				if(employeeFilters.contains(paper.getCreater())) {
					continue;
				}
			}
			if(paper.getExamination()!=null) {
				//考试
				Examination examination=paper.getExamination();
				//成绩分布
				//List<Department> departments=new ArrayList<Department>();
				List<Employee> employees=new ArrayList<Employee>();
				HashMap<Department,List<Employee>> depHash=new HashMap<Department,List<Employee>>();
				if(examination.isPart()&&examination.getOwnerTrainClass()!=null) {

					employees=examination.getOwnerTrainClass().getEmployeeMemberList(dao,isLeave);
					depHash=examination.getOwnerTrainClass().getDepartmentMemberMap(dao,isLeave);
				}else {
				
					employees=examination.getEmployeeMemberList(dao,isLeave);
					depHash=examination.getDepartmentMemberMap(dao,isLeave);
				}
				
				for (Employee e : employees) {
					scoreList.add(examination.lastExaminatePassRate(e));
				}
				if(hasFilterDepart) {

					for (Department depart : depHash.keySet()) {
						if(!filtDepartments.contains(depart)) {
							continue;
						}
						List<Employee> es=depHash.get(depart);
						labels.add(depart.getName());
						avgArray.add(examination.getAvgScore_Department(depart,isLeave));
						passRateArray.add(examination.getPssRate_Employee(es));
						examedPassRateArray.add(examination.getExamedRate_Employee(es));
						wrongRateArray.add(examination.getExamedWrongRate_Employee(es));
						//最高分
						highArray.add(examination.getExamedHighScore_Employee(es));
						//最低分
						lowerArray.add(examination.getExamedLowerScore_Employee(es));
						//区分度
						partArray.add(examination.getExamedpartRate_Employee(es));
						//难度系数
						diffRateArray.add(examination.getExamedDiffRate_Employee(es));
						//标准差
						standardxArray.add(examination.getExamedStandardX_Employee(es));
					}
				}else {
					labels.add(paper.getName());
					avgArray.add(examination.getAvgScore_Employee(employees));
					passRateArray.add(examination.getPssRate_Employee(employees));
					examedPassRateArray.add(examination.getExamedRate_Employee(employees));
					wrongRateArray.add(examination.getExamedWrongRate_Employee(employees));
					//最高分
					highArray.add(examination.getExamedHighScore_Employee(employees));
					//最低分
					lowerArray.add(examination.getExamedLowerScore_Employee(employees));
					//区分度
					partArray.add(examination.getExamedpartRate_Employee(employees));
					//难度系数
					diffRateArray.add(examination.getExamedDiffRate_Employee(employees));
					//标准差
					standardxArray.add(examination.getExamedStandardX_Employee(employees));

					for (Department depart : depHash.keySet()) {
						List<Employee> es=depHash.get(depart);
						labels.add(depart.getName());
						avgArray.add(examination.getAvgScore_Department(depart,isLeave));
						passRateArray.add(examination.getPssRate_Employee(es));
						examedPassRateArray.add(examination.getExamedRate_Employee(es));
						wrongRateArray.add(examination.getExamedWrongRate_Employee(es));
						//最高分
						highArray.add(examination.getExamedHighScore_Employee(es));
						//最低分
						lowerArray.add(examination.getExamedLowerScore_Employee(es));
						//区分度
						partArray.add(examination.getExamedpartRate_Employee(es));
						//难度系数
						diffRateArray.add(examination.getExamedDiffRate_Employee(es));
						//标准差
						standardxArray.add(examination.getExamedStandardX_Employee(es));
					}
				}
			}else if(paper.getCourse()!=null) {
				//课程
				Course course=paper.getCourse();
				Set<CourseTaskExamination> courseTaskExaminations=paper.getCourseTaskExaminationList();
				CourseTaskExamination courseTaskExamination=null;
				for (CourseTaskExamination ce : courseTaskExaminations) {
					
					if(ce == null) {
						continue;
					}
					
					
					if(ce.getExaminationPaper()!=null&&ce.getExaminationPaper().equals(paper)) {
						
						courseTaskExamination=ce;
					}

					if(courseTaskExamination==null) {
						continue;
					}
					//成绩分布
					List<Employee> employees=new ArrayList<Employee>();
					HashMap<Department,List<Employee>> depHash=new HashMap<Department,List<Employee>>();
					if(course.isPart()&&course.getOwnerTrainClass()!=null) {
						
						employees=course.getOwnerTrainClass().getEmployeeMemberList(dao,isLeave);
						depHash=course.getOwnerTrainClass().getDepartmentMemberMap(dao,isLeave);
					}else {

						employees=course.getEmployeeMemberList(dao,isLeave);
						depHash=course.getDepartmentMemberMap(dao,isLeave);
					}
					for (Employee e : employees) {
						scoreList.add(courseTaskExamination.lastExaminatePassRate(e));
					}
					if(hasFilterDepart) {

						for (Department depart : depHash.keySet()) {
							if(!filtDepartments.contains(depart)) {
								continue;
							}
							List<Employee> es=depHash.get(depart);
							labels.add(depart.getName());
							avgArray.add(courseTaskExamination.getAvgScore_Department(depart,isLeave));
							passRateArray.add(courseTaskExamination.getPssRate_Employee(es));
							examedPassRateArray.add(courseTaskExamination.getExamedRate_Employee(es));
							wrongRateArray.add(courseTaskExamination.getExamedWrongRate_Employee(es));
							//最高分
							highArray.add(courseTaskExamination.getExamedHighScore_Employee(es));
							//最低分
							lowerArray.add(courseTaskExamination.getExamedLowerScore_Employee(es));
							//区分度
							partArray.add(courseTaskExamination.getExamedpartRate_Employee(es));
							//难度系数
							diffRateArray.add(courseTaskExamination.getExamedDiffRate_Employee(es));
							//标准差
							standardxArray.add(courseTaskExamination.getExamedStandardX_Employee(es));
						}
					}else {
						labels.add(courseTaskExamination.getTitle());
						avgArray.add(courseTaskExamination.getAvgScore_Employee(course.getEmployeeMemberList(dao,isLeave)));
						passRateArray.add(courseTaskExamination.getPssRate_Employee(employees));
						examedPassRateArray.add(courseTaskExamination.getExamedRate_Employee(employees));
						wrongRateArray.add(courseTaskExamination.getExamedWrongRate_Employee(employees));
						//最高分
						highArray.add(courseTaskExamination.getExamedHighScore_Employee(employees));
						//最低分
						lowerArray.add(courseTaskExamination.getExamedLowerScore_Employee(employees));
						//区分度
						partArray.add(courseTaskExamination.getExamedpartRate_Employee(employees));
						//难度系数
						diffRateArray.add(courseTaskExamination.getExamedDiffRate_Employee(employees));
						//标准差
						standardxArray.add(courseTaskExamination.getExamedStandardX_Employee(employees));
						
						for (Department depart : depHash.keySet()) {
							List<Employee> es=depHash.get(depart);
							labels.add(depart.getName());
							avgArray.add(courseTaskExamination.getAvgScore_Department(depart,isLeave));
							passRateArray.add(courseTaskExamination.getPssRate_Employee(es));
							examedPassRateArray.add(courseTaskExamination.getExamedRate_Employee(es));
							wrongRateArray.add(courseTaskExamination.getExamedWrongRate_Employee(es));
							//最高分
							highArray.add(courseTaskExamination.getExamedHighScore_Employee(es));
							//最低分
							lowerArray.add(courseTaskExamination.getExamedLowerScore_Employee(es));
							//区分度
							partArray.add(courseTaskExamination.getExamedpartRate_Employee(es));
							//难度系数
							diffRateArray.add(courseTaskExamination.getExamedDiffRate_Employee(es));
							//标准差
							standardxArray.add(courseTaskExamination.getExamedStandardX_Employee(es));
						}
					}
					break;
				}
			} else if (paper.getCompProcess() != null) {
				// 竞赛
				CompProcess compProcess = paper.getCompProcess();
				Examination examination = null;
				for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
					if (examination != null) {
						break;
					}
					for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
						if (task.getExamination().getPaper().getId().equals(paperId)) {
							examination = task.getExamination();
							break;
						}
					}
				}
				if (examination != null) {
					//成绩分布
					//List<Department> departments=new ArrayList<Department>();
					List<Employee> employeeList = examination.getEmployeeMemberList(dao, isLeave);
					HashMap<Department, List<Employee>> depHash = examination.getDepartmentMemberMap(dao, isLeave);
					for (Employee employee : employeeList) {
						scoreList.add(examination.lastExaminatePassRate(employee));
					}
					if (hasFilterDepart) {
						for (Department depart : depHash.keySet()) {
							if (!filtDepartments.contains(depart)) {
								continue;
							}
							List<Employee> es = depHash.get(depart);
							labels.add(depart.getName());
							avgArray.add(examination.getAvgScore_Department(depart, isLeave));
							passRateArray.add(examination.getPssRate_Employee(es));
							examedPassRateArray.add(examination.getExamedRate_Employee(es));
							wrongRateArray.add(examination.getExamedWrongRate_Employee(es));
							// 最高分
							highArray.add(examination.getExamedHighScore_Employee(es));
							// 最低分
							lowerArray.add(examination.getExamedLowerScore_Employee(es));
							// 区分度
							partArray.add(examination.getExamedpartRate_Employee(es));
							// 难度系数
							diffRateArray.add(examination.getExamedDiffRate_Employee(es));
							// 标准差
							standardxArray.add(examination.getExamedStandardX_Employee(es));
						}
					} else {
						labels.add(paper.getName());
						avgArray.add(examination.getAvgScore_Employee(employeeList));
						passRateArray.add(examination.getPssRate_Employee(employeeList));
						examedPassRateArray.add(examination.getExamedRate_Employee(employeeList));
						wrongRateArray.add(examination.getExamedWrongRate_Employee(employeeList));
						// 最高分
						highArray.add(examination.getExamedHighScore_Employee(employeeList));
						// 最低分
						lowerArray.add(examination.getExamedLowerScore_Employee(employeeList));
						// 区分度
						partArray.add(examination.getExamedpartRate_Employee(employeeList));
						// 难度系数
						diffRateArray.add(examination.getExamedDiffRate_Employee(employeeList));
						// 标准差
						standardxArray.add(examination.getExamedStandardX_Employee(employeeList));
						for (Department depart : depHash.keySet()) {
							List<Employee> es = depHash.get(depart);
							labels.add(depart.getName());
							avgArray.add(examination.getAvgScore_Department(depart, isLeave));
							passRateArray.add(examination.getPssRate_Employee(es));
							examedPassRateArray.add(examination.getExamedRate_Employee(es));
							wrongRateArray.add(examination.getExamedWrongRate_Employee(es));
							// 最高分
							highArray.add(examination.getExamedHighScore_Employee(es));
							// 最低分
							lowerArray.add(examination.getExamedLowerScore_Employee(es));
							// 区分度
							partArray.add(examination.getExamedpartRate_Employee(es));
							// 难度系数
							diffRateArray.add(examination.getExamedDiffRate_Employee(es));
							// 标准差
							standardxArray.add(examination.getExamedStandardX_Employee(es));
						}
					}
				}
			}
		}
		
		scoreArray.add(scoreList.stream().filter(x->x<=59).count());
		scoreArray.add(scoreList.stream().filter(x->x>59&&x<=69).count());
		scoreArray.add(scoreList.stream().filter(x->x>69&&x<=79).count());
		scoreArray.add(scoreList.stream().filter(x->x>69&&x<=89).count());
		scoreArray.add(scoreList.stream().filter(x->x>89&&x<=100).count());
		//根据系统设置去除错题率低于该设置的数据
		if(request.getParameter("analyzeType")!=null&&request.getParameter("analyzeType").equals("3")&&!request.getParameter("wrongRate").isEmpty()) {
			Double wrongset=request.getParameter("wrongRate")!=null?Double.parseDouble(request.getParameter("wrongRate")):0;
			for (int i = wrongRateArray.size()-1; i >=0; i--) {
				if(wrongset>wrongRateArray.getDouble(i)){
					wrongRateArray.remove(i);
					labels.remove(i);
				}
			}
		}
		scoreJsonObject.put("data", scoreArray);
		scoreJsonObject.put("labels",labels);
		scoreJsonObject.put("avgs",avgArray);
		scoreJsonObject.put("passRate", passRateArray);
		scoreJsonObject.put("examedRate", examedPassRateArray);
		scoreJsonObject.put("wrongRate", wrongRateArray);
		
		//最高分
		scoreJsonObject.put("highSore", highArray);
		//最低分
		scoreJsonObject.put("lowScore", lowerArray);
		//难度系数
		scoreJsonObject.put("diffRate", diffRateArray);
		//区分度
		scoreJsonObject.put("partRate", partArray);
		//标准差
		scoreJsonObject.put("standardX", standardxArray);
		//成绩分布
		scoreJsonObject.put("scoretribute", scoreArray);
		
		return scoreJsonObject;
	}
	/**统计所学课程总学分与总用时
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject summaryStatisticTableList(HttpServletRequest request){
		JSONObject requestJSON=summaryDataCollection(request);
		JSONArray historyJsonObjects=requestJSON != null ? requestJSON.getJSONArray("rows") : null;
		int nTotal=requestJSON!=null ? requestJSON.getIntValue("total") :0;

		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		//获取所有考试数据
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);

			DataRow oRow = oTable.newRow();
			oRow.setValue("id", userJson.getString("id"));
			oRow.setValue("name", userJson.getString("name"));
			oRow.setValue("totalScore", userJson.get("totalScore"));
			oRow.setValue("summaryScore", userJson.get("summaryScore"));
			oRow.setValue("summaryUseTime", userJson.get("summaryUseTime"));
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotal);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainSummaryStatisticForm(HttpServletRequest request) throws IOException {
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONObject requestJSON=summaryDataCollection(request);
		JSONArray historyJsonObjects=requestJSON.getJSONArray("rows");
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);
			List<Object> oRow = new ArrayList<Object>();
			
			oRow.add(userJson.get("name"));
	
			oRow.add(userJson.get("totalScore"));
			
			oRow.add(userJson.get("summaryScore"));
			
			oRow.add(CommonHelper.formatSeconds(userJson.get("summaryUseTime")));
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_summaryStatistic"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "summary.xlsx");
		return response;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject summaryDataCollection(HttpServletRequest request){
		//分页
		//是否需要分页
		//int nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;
	
		nRowsCount = TableHelper.parseRows(request);
		nStartIndex = TableHelper.parseStartIndex(request );
		//过滤
		JSONArray oTable = new JSONArray();
		JSONObject returnJSON=new JSONObject();
 
		List<String> oFitlerList=new ArrayList<String>();
		JSONObject filterObj=new JSONObject();
		filterObj.put("deps", request.getParameter("deps"));
		filterObj.put("user", request.getParameter("user"));
		filterObj.put("visitor", request.getParameter("visitor"));
		filterObj.put("company", request.getParameter("company"));
		oFitlerList=this.getUserFilter(filterObj);
		if(oFitlerList==null) {
			return new JSONObject();
		}
		String end=request.getParameter("endTime");
		String start=request.getParameter("startTime");
		
		if(start!=null&&start.length()>2) {
			try {
				Timestamp	startStamp=CommonHelper.PaserToTimestammp(start, "yyyy-MM-dd");
				oFitlerList.add("Q.joinTime>=\'"+startStamp+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
			
			//oFitlerList.add("createTime>=\'"+new Timestamp(Timestamp.parse(start))+"\'");
		}
		if(end!=null&&end.length()>2) {
			//oFitlerList.add("createTime<\'"+new Timestamp(Timestamp.parse(end)+3600*24*1000)+"\'");
			try {
				Timestamp endStamp=CommonHelper.PaserToTimestammp(end, "yyyy-MM-dd");
				endStamp=new Timestamp(endStamp.getTime()+3600*24*1000);
				oFitlerList.add("Q.joinTime<\'"+endStamp+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		String name=request.getParameter("name");
		String state=request.getParameter("state");
		if(name!=null&&!name.isEmpty()) {
			oFitlerList.add("Q.employee.name like \'%"+name+"\'%");
		}
		if(state!=null&&!state.equals("-1")) {
			oFitlerList.add("Q.employee.nState=\'"+state+"\'");
		}
			
		JSONObject ret = 	CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._Train_SummaryStatistic_REPORT_MGR.toString(),observer, "Q.employee");		 
		 	
		if(!ret.containsKey(Authority.isaddmin)){
			
			 oFitlerList.add(ret.getString("cmd"));
		}
		List<Object[]> courMemberReportItems=new ArrayList<Object[]>();
		if(request.getParameter("loadOnce")==null) {
			courMemberReportItems=dao.findByHQL("select sum(Q.useTime),sum(Q.point),sum(Q.course.score),Q.employee.name,Q.employee.id from MemberReportItem as Q "+TableHelper.buildfilter(oFitlerList, true)+" group by Q.employee.id,Q.employee.name", Object[].class,nStartIndex,nRowsCount);
		}else {
			courMemberReportItems=dao.findByHQL("select sum(Q.useTime),sum(Q.point),sum(Q.course.score),Q.employee.name,Q.employee.id from MemberReportItem as Q "+TableHelper.buildfilter(oFitlerList, true)+" group by Q.employee.id,Q.employee.name", Object[].class);
		}

		
		for (int i = 0; i < courMemberReportItems.size(); i++) {

			Object[] members=courMemberReportItems.get(i);
			//Double summaryScore=0d;
			//Long summaryUseTime=0l;
			//Double totalScore=0d;
			//统计总用时和总学分
			JSONObject oRow=new JSONObject();
			oRow.put("id", members[4]);
			oRow.put("name",members[3]);
			oRow.put("totalScore", CommonHelper.roundNoOf((Double)members[2],1));
			oRow.put("summaryScore", CommonHelper.roundNoOf((Double)members[1],1));
			oRow.put("summaryUseTime",(Long)members[0]);
			oTable.add(oRow);
		}
		//排序
		Comparator<Object> qComparator=null;
		if(request.getParameter("sidx").equals("summaryScore")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getDouble("summaryScore").compareTo(((JSONObject)o2).getDouble("summaryScore"));
				}
			};
		}else if(request.getParameter("sidx").equals("name")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getString("name").compareTo(((JSONObject)o2).getString("name"));
				}
			};
		}else if(request.getParameter("sidx").equals("summaryUseTime")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getLong("summaryUseTime").compareTo(((JSONObject)o2).getLong("summaryUseTime"));
				}
			};
		}else if(request.getParameter("sidx").equals("totalScore")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getDouble("totalScore").compareTo(((JSONObject)o2).getDouble("totalScore"));
				}
			};
		}
		if(request.getParameter("sord").equals("desc")) {
			qComparator=qComparator.reversed();
		}

		oTable.sort(qComparator);
		returnJSON.put("rows", oTable);
		returnJSON.put("total",courMemberReportItems.size());
		return returnJSON;
	}
	
	@Autowired
	private DistributionBase distribute;
	
	/**统计教师课时列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject summaryTeacherDataList(HttpServletRequest request) {
		
		JSONArray inputArray=new JSONArray();
		DataTable oTable = TableHelper.CreateTable(request);
		int totalCount=summaryTeacherDataCollection(request,inputArray);
		for (int i = 0; i < inputArray.size(); i++) {
			DataRow oRow = oTable.newRow();
			JSONObject tData=inputArray.getJSONObject(i);
			oRow.setValue("id", tData.get("id"));
			oRow.setValue("name", tData.get("name"));
			oRow.setValue("totalTime", tData.get("totalTime"));
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable,totalCount);
	}
	/**统计教师课时列表导出
	 * @param request
	 * @return
	 * @throws IOException 
	 */
	public ResponseEntity<byte[]> summaryTeacherDataExport(HttpServletRequest request) throws IOException{
		
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONArray inputArray=new JSONArray();

		summaryTeacherDataCollection(request,inputArray);

		for (int i = 0; i < inputArray.size(); i++) {
			JSONObject userJson=inputArray.getJSONObject(i);
			List<Object> oRow = new ArrayList<Object>();
			
			oRow.add(userJson.get("name"));
	
			oRow.add(userJson.get("totalTime"));
			
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_summaryStatistic_TeacherClassTime"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, list, "summary.xlsx");
		return response;
	}
	/**统计教师列表
	 * @param request
	 * @return
	 */
	public int summaryTeacherDataCollection(HttpServletRequest request,JSONArray teacherArrary){
		
		//分页
		//是否需要分页
		long nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;
	
		nRowsCount = TableHelper.parseRows(request);
		nStartIndex = TableHelper.parseStartIndex(request );
		//过滤
		List<String> filterList = new  ArrayList<String>();		
		boolean whereBegin=true;
		
		filterList.add("(E.innerLecturer is null or E.innerLecturer.deleted is null or E.innerLecturer.deleted = 0)");
		
		String name=request.getParameter("name");
		if(name!=null&&!name.isEmpty()) {
			
			filterList.add("E.name like \'%"+name+"%\'");
			whereBegin=true;
		}		
		
		//时间过滤
		String end=request.getParameter("endTime");
		String start=request.getParameter("startTime");
		List<String> oFitlerList = new ArrayList<String>();

		if(start!=null&&start.length()>2) {
			try {
				Timestamp stamp=CommonHelper.PaserToTimestammp(start, "yyyy-MM-dd");
				oFitlerList.add("teacherTime>=\'"+stamp+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		if(end!=null&&end.length()>2) {

			try {
				Timestamp stamp=CommonHelper.PaserToTimestammp(end, "yyyy-MM-dd");
				oFitlerList.add("teacherTime<\'"+new Timestamp(stamp.getTime()+3600*24*1000)+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		
		
		if(request.getParameter("type")!=null&&!request.getParameter("type").equals("-1")) {

			if(request.getParameter("type").equals("0")) {
				filterList.add("(E.innerLecturer is null)");//外部
			}else {
				filterList.add("(E.innerLecturer is not null)");//内部
				if(request.getParameter("state")!=null&&!request.getParameter("state").equals("-1")) {
					if(request.getParameter("state").equals("1")) {
						filterList.add("(E.innerLecturer is null or E.innerLecturer.nState= 0)");
					}else {
						filterList.add("(E.innerLecturer is null or E.innerLecturer.nState= 1)");
					}
				}
			}
			whereBegin=true;
		}else {
			if(request.getParameter("state")!=null&&!request.getParameter("state").equals("-1")) {

				if(request.getParameter("state").equals("1")) {
					filterList.add("(E.innerLecturer is null or E.innerLecturer.nState= 0)");
				}else {
					filterList.add("(E.innerLecturer is null or E.innerLecturer.nState= 1)");
				}
				whereBegin=true;
			}
		}			
		JSONObject ret = CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._Train_SummaryClassTimeStatistic_REPORT_MGR.toString(),observer,"E.innerLecturer");		 
		 	
		if(!ret.containsKey(Authority.isaddmin)){ 		
			 filterList.add(ret.getString("cmd"));
			 whereBegin=true;
		}
		List<Lecturer> teachers=dao.findByHQL("from Lecturer as E"+TableHelper.buildfilter(filterList, whereBegin), Lecturer.class,nStartIndex, nRowsCount);
		nTotalCount=(Long)(dao.findCountByHQL("select count(*) from Lecturer as E"+TableHelper.buildfilter(filterList, whereBegin)));
		for (int i = 0; i < teachers.size(); i++) {
			Lecturer lecturer=teachers.get(i);
			JSONObject lec=new JSONObject();
			List<CourseTeacherNode> courseTeacherNodes=dao.findByHQL(
					"from CourseTeacherNode where (courseTaskOffline.owner.isPart=0 or courseTaskOffline.owner.ownerTrainClass!=null or courseTaskOffline.owner.inductionSystemTrain!=null) and courseTaskOffline.owner.isTemplate=0 "
					+ "and lecturer.id=\'"+lecturer.getId()+"\'"+TableHelper.buildfilter(oFitlerList, false), CourseTeacherNode.class);
			//Set<CourseTeacherNode> courseTeacherNodes=lecturer.getCourseTeacherNode();
			Float classTime=0f;
			for (CourseTeacherNode cs : courseTeacherNodes) {
				
				classTime+=cs.getClassTime();

			}
			lec.put("id",lecturer.getId());
			lec.put("name",lecturer.getName());
			lec.put("totalTime",classTime);
			teacherArrary.add(lec);
		}
		//排序
		String sidx=request.getParameter("sidx");
		Comparator<Object> qComparator=null;
		if(sidx!=null&&sidx.equals("totalTime")) {
			
			//排序 默认根据时间排序
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getInteger("totalTime").compareTo(((JSONObject)o2).getInteger("totalTime"));
				}
			};
			if(request.getParameter("sord").equals("desc")) {
				qComparator=qComparator.reversed();
			}
			teacherArrary.sort(qComparator);
		}else if(sidx!=null&&sidx.equals("name")) {
			
			//排序 默认根据时间排序
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					
					return ((JSONObject)o1).getString("name").compareTo(((JSONObject)o2).getString("name"));
				}
			};
			if(request.getParameter("sord").equals("desc")) {
				qComparator=qComparator.reversed();
			}
			teacherArrary.sort(qComparator);
		}
		
		
		return new Long(nTotalCount).intValue();
	}
	public JSONObject queryTeacherClassTimeDetail(HttpServletRequest request) {

		String id=request.getParameter("id");
		//分页
		//是否需要分页
		long nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;
	
		nRowsCount = TableHelper.parseRows(request);
		nStartIndex = TableHelper.parseStartIndex(request );
		//过滤
		List<String> filterList = new  ArrayList<String>();		
		
		filterList.add("E.lecturer.id=\'"+id+"\'");

		if(request.getParameter("name")!=null) {
			filterList.add("E.lecturer.name \'%"+request.getParameter("name")+"%\'");
		}
		String end=request.getParameter("endTime");
		String start=request.getParameter("startTime");


		if(start!=null&&start.length()>2) {
			try {
				Timestamp stamp=CommonHelper.PaserToTimestammp(start, "yyyy-MM-dd");
				filterList.add("E.teacherTime>=\'"+stamp+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		if(end!=null&&end.length()>2) {

			try {
				Timestamp stamp=CommonHelper.PaserToTimestammp(end, "yyyy-MM-dd");
				filterList.add("E.teacherTime<\'"+new Timestamp(stamp.getTime()+3600*24*1000)+"\'");
			} catch (ParseException e) {
				
				e.printStackTrace();
			}
		}
		//排序
		String sidx=request.getParameter("sidx");
		String soder="";
		if(sidx!=null) {
			if(sidx.equals("name")) {
				
				soder+="order by E.lecturer.name ";
			}else if(sidx.equals("classTime")) {
				
				soder+="order by E.classTime ";
			}else if(sidx.equals("startTime")) {
				
				soder+="order by E.startTime ";
			}
			soder+=request.getParameter("sord");
		}
		List<CourseTeacherNode> courseTeacherNodes=dao.findByHQL("from CourseTeacherNode as E where (E.courseTaskOffline.owner.isPart=0 or E.courseTaskOffline.owner.ownerTrainClass!=null or E.courseTaskOffline.owner.inductionSystemTrain!=null) and E.courseTaskOffline.owner.isTemplate=false "+TableHelper.buildfilter(filterList,false)+soder, CourseTeacherNode.class,nStartIndex,nRowsCount);
		SimpleDateFormat sdf=new SimpleDateFormat("yyyy-MM-dd");
		nTotalCount=(Long)(dao.findCountByHQL("select count(*) from CourseTeacherNode as E where (E.courseTaskOffline.owner.isPart=0 or E.courseTaskOffline.owner.ownerTrainClass!=null or E.courseTaskOffline.owner.inductionSystemTrain!=null) and E.courseTaskOffline.owner.isTemplate=false "+TableHelper.buildfilter(filterList,false)));
		
		//JSONArray detailArray=new JSONArray();
		DataTable oTable = TableHelper.CreateTable(request);
		for (CourseTeacherNode courseTeacherNode : courseTeacherNodes) {
			//JSONObject lec=new JSONObject();
			DataRow oRow = oTable.newRow();
			CourseTaskOffline courseOff=courseTeacherNode.getCourseTaskOffline();
			oRow.setValue("id",courseOff.getId());
			oRow.setValue("name",courseOff.getTitle());
			oRow.setValue("from",courseOff.getOwner().getName());
			oRow.setValue("perTime",courseTeacherNode.getClassTime());
			
			Date dtime=courseTeacherNode.getTeacherTime();
			oRow.setValue("applyData",courseTeacherNode.getTeacherTime()!=null?sdf.format(dtime):null);
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable,(int)nTotalCount);
	}
	/**培训体系数据获取
	 * @param request
	 * @return
	 */
	private JSONObject trainSystemDataCollection(HttpServletRequest request) {
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount  = TableHelper.parseRows(request);//需要的数量;
		//过滤条件
		JSONObject param=JSONObject.parseObject(request.getParameter("data"));
		List<String> oFitlerList = new ArrayList<String>();
		{
			
			oFitlerList=this.getUserFilter(param);
			
			if(!(param.getInteger("access")==-1)) {
			
				oFitlerList.add("Q.abandoned=\'"+param.getInteger("access")+"\'");
			}
			if(!param.getString("userName").isEmpty()) {
				
				oFitlerList.add("Q.employee.name like \'%"+param.getString("userName")+"%\'");
			}
			if(!param.getString("depName").isEmpty()) {
				
				oFitlerList.add("Q.employee.department.name like \'%"+param.getString("depName")+"%\'");
			}
			if(param.get("startTime")!=null&&!param.getString("startTime").isEmpty()) {
				
				oFitlerList.add("Q.overTime>=\'"+param.getTimestamp("startTime")+"\'");
			}
			if(param.get("endTime")!=null&&!param.getString("endTime").isEmpty()) {
				
				oFitlerList.add("Q.overTime<\'"+CommonHelper.getZeroTimeStamp(param.getTimestamp("endTime"), -1)+"\'");
				
			}
			
			if(param.get("estate")!=null&&!param.getString("estate").isEmpty()) {
				oFitlerList.add("Q.employee.nState=\'"+param.getInteger("estate")+"\'");
			}
		}
		
		
		if(request.getParameter("selectids")!= null && !request.getParameter("selectids").isEmpty())
		{
			JSONArray ids =  JSONArray.parseArray(request.getParameter("selectids")) ;
			
			String strids = "";
			for(int i=0; i<ids.size(); ++i)
			{
				if(strids.isEmpty())
				{
					strids = "Q.id =\'" + ids.getString(i) + "\'";
				}
				else
				{
					strids += " or Q.id =\'" + ids.getString(i) + "\'";
				}
			}
			
			if(!strids.isEmpty())
			{
				oFitlerList.add("(" + strids + ")");
			}
			
		}
		
		String strOrder = "";
		
		if(request.getParameter("sidx").equals("overTime")) {
			
			strOrder = " order by Q.overTime " + request.getParameter("sord");
		}
		if(request.getParameter("sidx").equals("name")) {
			
			strOrder = " order by  Q.trainName " + request.getParameter("sord");
		}
		if(request.getParameter("sidx").equals("userName")) {
			
			strOrder = " order by  Q.employee.name " + request.getParameter("sord");
		}
		JSONObject ret = CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._Train_TrainSystem_REPORT_MGR.toString(),observer,"Q.employee");		 
	 	
		if(!ret.containsKey(Authority.isaddmin)){ 		
			oFitlerList.add(ret.getString("cmd"));
		}
		JSONArray data=new JSONArray();
		
		
		List<InductionCredit> ics=dao.findByHQL("from InductionCredit as Q"+TableHelper.buildfilter(oFitlerList, true) +strOrder, InductionCredit.class,nStartIndex,nRowsCount);
		Long total=(Long)dao.findCountByHQL("select count(*) from InductionCredit as Q"+TableHelper.buildfilter(oFitlerList, true));
		
		ics = ics.stream().filter(x -> (
				x.getEmployee() != null && !x.getEmployee().getDeleted() ||
				x.getDepart() != null && !x.getDepart().getDeleted() ||
				x.getQuarter() != null && !x.getQuarter().getIsDel()
				)).collect(Collectors.toList());
		total = (long) ics.size();
		for (InductionCredit credit : ics) {
			JSONObject i=credit.getJSONData();
			
			i.put("userName", credit.getEmployee().getName());
			
			i.put("dep", credit.getEmployee().getDepartment().getPath());
			
			i.put("type",credit.getTrainbasic().getRealType());
 
			i.put("trainid", credit.getTrainbasic().getId());
			
			i.put("courseHour", credit.getCourseHour() );
			
			String useTime="0";
			if(credit.getAnswerId()!=null) {
				CourseMemberAnswer answer=dao.findById(credit.getAnswerId(), CourseMemberAnswer.class);
				if(answer!=null) {
					useTime=CommonHelper.formatSeconds( dao.findById(credit.getAnswerId(), CourseMemberAnswer.class).getUseTime());
				}
			}
			i.put("useTime", useTime);
				
			i.put("score", credit.getScore());
			
			i.put("answerId", credit.getAnswerId());
			 
			data.add(i);
		}
		JSONObject response=new JSONObject();
		response.put("total", total);
		response.put("data", data);
		return response;
	}
	/**导出培训体系报表
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportTrainSystemReport(HttpServletRequest request) throws IOException {
		
		List<List<Object>> list = new ArrayList<List<Object>>();
		JSONObject requestJSON=trainSystemDataCollection(request);
		
		JSONArray historyJsonObjects=requestJSON.getJSONArray("data");
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();
		if(Integer.valueOf( request.getParameter("level")) >= 1 )
		{
			List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
			dataListMap.put(0, Sheetlist );
			
			
			for (int i = 0; i < historyJsonObjects.size(); i++) {
				JSONObject userJson=historyJsonObjects.getJSONObject(i);
				List<Object> oRow = new ArrayList<Object>();
				oRow.add(userJson.get("dep"));
				oRow.add(userJson.get("userName"));	
				oRow.add(userJson.get("name"));
				oRow.add(LangHelper.getMessage(userJson.getString("type").equals(Train_type.course.toString())?"c_0005":"c_0007"));
	 
				oRow.add( userJson.get("courseHour"));
				oRow.add( userJson.get("useTime"));
				oRow.add( userJson.get("score"));
				oRow.add(userJson.get("overTime")); 
				
				oRow.add(userJson.get("liveDate"));
				Sheetlist.add(oRow);
			}
		}
		
		if(Integer.valueOf( request.getParameter("level")) >= 2 )
		{
			List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
			dataListMap.put(1, Sheetlist );
			
			for (int i = 0; i < historyJsonObjects.size(); i++) {
				JSONObject userJson=historyJsonObjects.getJSONObject(i);
				
				List<Object> oRow = new ArrayList<Object>();
				
				oRow.add(userJson.get("dep") +":" + userJson.get("userName") +":" +  userJson.get("name"));
				Sheetlist.add(oRow);
			
				
				if(userJson.getString("answerId") != null) {
					CourseMemberAnswer courseMemberAnswer =    dao.findById( userJson.getString("answerId"), CourseMemberAnswer.class);
					if(courseMemberAnswer != null){

						Set<CourseTaskAnswerBase> courseTaskAnswerBases=courseMemberAnswer.getCourseTaskAnswerBaseList();

						for (CourseTaskAnswerBase  courseTaskAnswerBase : courseTaskAnswerBases) {

							CourseTaskBase courseTaskBase=courseTaskAnswerBase.getCourseTask();

							oRow = new ArrayList<Object>();
							Sheetlist.add(oRow);
							oRow.add( "");

							oRow.add( courseMemberAnswer.getEmployee().getName() );
							oRow.add(  courseTaskBase.getTypeText() );
							oRow.add(courseTaskBase.getTitle());
							oRow.add( courseTaskAnswerBase.getProcess());
							oRow.add( courseTaskAnswerBase.getUseTime() );


							//如果为考试对象返回考试报告id
							if(courseTaskBase.getType().equals("examinationtask") ) {

								JSONObject examResult = ((CourseExaminationAnswer)courseTaskAnswerBase).getScore()  ; 

								if(examResult != null)
								{ 
									oRow.add( examResult.getString("score") );

								}
								else
								{

								}
							}
							else if( courseTaskBase.getType().equals("execisetask")) {

								JSONObject examResult = ((CourseExaminationAnswer)courseTaskAnswerBase).getExercisScore(); 

								if(examResult != null)
								{ 
									oRow.add( examResult.getString("score") );

								}
								else
								{

								}



							}
							else if(courseTaskBase.getType().equals("Questionnairetask")) {


							}else if(courseTaskBase.getType().equals("offlinetask")) {
								CourseTaskOffline courseTaskOffline = dao.findById(courseTaskBase.getId(), CourseTaskOffline.class);

								oRow.add(((CourseOfflineAnswer)courseTaskAnswerBase).getOfflineScore());


							} else {



								Double score = courseTaskBase.getMemberTaskScore(courseMemberAnswer);
								if(score != null)
								{
									oRow.add(score);


								}   






							}
							if(courseTaskAnswerBase.getSignImgServerPath() != null)
							{
								try {
									InputStream stream = distribute.getFileInputStream(courseTaskAnswerBase.getSignImgServerPath() ) ;
									oRow.add(stream);
								} catch (IOException e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}

						}
					}
				}
				
				
				
			}
		}
		
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		for (int i = 0; i < historyJsonObjects.size(); i++) {
			JSONObject userJson=historyJsonObjects.getJSONObject(i);
			List<Object> oRow = new ArrayList<Object>();
			oRow.add(userJson.get("dep"));
			oRow.add(userJson.get("userName"));	
			oRow.add(userJson.get("name"));
			oRow.add(LangHelper.getMessage(userJson.getString("type").equals(Train_type.course.toString())?"c_0005":"c_0007"));
 
			oRow.add( userJson.get("courseHour"));
			oRow.add( userJson.get("useTime"));
			oRow.add( userJson.get("score"));
			oRow.add(userJson.get("overTime")); 
			
			oRow.add(userJson.get("liveDate"));
			list.add(oRow);
		}
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/trainSystemHistory_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response=CommonHelper.exportFile(templatePath, dataListMap, "trainSystem.xlsx");
		return response;
	}
	/**培训体系报表
	 * @param request
	 * @return
	 */
	@Transactional
	public JSONObject selInductionSystemCreditsReport(HttpServletRequest request) {
		
		JSONArray data=new JSONArray();
		JSONObject requestJSON=trainSystemDataCollection(request);
		JSONArray historyJsonObjects=requestJSON.getJSONArray("data");
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		for (int j = 0; j < historyJsonObjects.size(); j++) {
			
			JSONObject i=historyJsonObjects.getJSONObject(j);
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", i.get("id"));
			oRow.setValue("dep", i.get("dep"));
			oRow.setValue("userName", i.get("userName"));
			oRow.setValue("name", i.get("name"));
			oRow.setValue("type", i.get("type"));
			oRow.setValue("abandon", i.get("abandon"));
			oRow.setValue("overTime", i.get("overTime"));
			oRow.setValue("liveDate", i.get("liveDate"));
			oRow.setValue("courseHour", i.getString("courseHour"));
			oRow.setValue("useTime", i.getString("useTime"));
			oRow.setValue("score", i.getString("score"));
			oRow.setValue("trainid", i.getString("trainid"));
			oRow.setValue("answerId",i.getString("answerId"));
			oRow.setValue("operation", i);
			oTable.addRow(oRow);
			data.add(i);
		}
		return TableHelper.createJsonFromTable(request, oTable, requestJSON.getInteger("total"));
	}
	/**错题反馈--知识点统计、错题总览
	 * @param request
	 * @return
	 */
	@Transactional
	public JSONObject selQuestionFeedback(HttpServletRequest request) {
		
		JSONArray data=new JSONArray();
		
		JSONArray labels=new JSONArray();
		
		JSONObject responseJSON=new JSONObject();
		
		//获取所有成员错题数量
		List<Object[]> ans=dao.findByHQL("select examinationReport.employee.id,count(id),isRight from Answer group by examinationReport.employee.id,isRight", Object[].class,0,30);
		Map<String,JSONObject> o=new HashMap<String,JSONObject>();
		for (Object[] objects : ans) {
			
			JSONObject json=new JSONObject();
			
			String id=objects[0].toString();
			
			if(o.get(id)!=null) {
				
				json=o.get("id");
			}
			Employee emp=dao.findById(id, Employee.class);
			
			json.put("id", id);
			
			json.put("name", emp.getName());
			
			json.put((Boolean)objects[2]?"right":"wrong", objects[1]);
			
			o.put(id, json);
		}
		for (String id : o.keySet()) {
			
			JSONObject json=o.get(id);
			
			
		}
		//标签数据集合，错误数量
		responseJSON.put("data", data);
		//标签名称集合
		responseJSON.put("lables", labels);
		return responseJSON;
	}
	/**错题反馈--成员知识点统计
	 * @param request
	 * @return
	 */
	@Transactional
	public JSONObject selQuestionFeedbackChartData(HttpServletRequest request) {
		
		JSONArray data=new JSONArray();
		
		JSONArray labels=new JSONArray();
		
		JSONObject responseJSON=new JSONObject();
		
		//过滤
		List<String> filter = new  ArrayList<String>();
		
		String strCmd="select count(Q),Q.questionCode from Answer as Q";
		
		filter.add("Q.examinationReport != null ");
		
		String rediskey="";
		if(request!=null) {
			
			if(request.getParameter("self")!=null) {
				
				filter.add("Q.examinationReport.employee.id=\'"+GlobalInfo.getUserInfo()+"\'");
				rediskey=GlobalInfo.getUserInfo();
			}else {
				
				if(request.getParameter("ename")!=null&&!request.getParameter("ename").isEmpty()) {
					filter.add(" Q.examinationReport.employee.name like \'%"+request.getParameter("ename")+"%\'");
				}
				rediskey=request.getParameter("ename")!=null?request.getParameter("ename"):"";
			}
			
			if(request.getParameter("questionDesc")!=null&&!request.getParameter("questionDesc").isEmpty()) {
				filter.add(" Q.questionTitleForsearch like \'%" + request.getParameter("questionDesc") + "%\'");
				rediskey+=request.getParameter("questionDesc");
			}
			
			if(request.getParameter("code")!=null&&!request.getParameter("code").isEmpty()) {
				filter.add(" Q.questionCode like  \'%"+request.getParameter("code")+"%\'");
				rediskey+=request.getParameter("code");
			}
			
			if(request.getParameter("type")!=null&&!request.getParameter("type").equals("-1")&&!request.getParameter("type").isEmpty()) {
				String type=request.getParameter("type");
				filter.add(" Q.class="+type);
				rediskey+=request.getParameter("type");
			}
			
//			if(request.getParameter("questionDesc")!=null&&!request.getParameter("questionDesc").isEmpty()) {
//				filter.add(" Q.question.questionDesc like \'%" + request.getParameter("questionDesc")  +"%\'");
//				rediskey+=request.getParameter("questionDesc");
//			}
//			if(request.getParameter("tag")!=null&&!request.getParameter("tag").isEmpty()&&!request.getParameter("tag").equals("-1")) {
//				
//				strCmd=" select distinct Q  from Answer as Q , DataDictionaryItem as D ";
// 						
//				filter.add("D.id=\'" + request.getParameter("tag") + "\' and D in elements(Q.question.tags)");
//				rediskey+=request.getParameter("tag");
//			}
			
		}
		String redisResponse=redisStringUtil.get(RedisKeyEnum.mistakeFeedback+rediskey);
		if(redisResponse!=null) {
			return JSON.parseObject(redisResponse);
		}
		
		filter.add(" Q.isRight!=1 ");
		//总体错题知识点分析
		List<Object[]> was=dao.findByHQL(dao.getSession(),strCmd+TableHelper.buildfilter(filter, true)+" group by Q.questionCode order by count(Q) desc ", Object[].class,0,10);

		for (Object[] q : was) {
			
			data.add(q[0]);

			labels.add(q[1]);
			
		}
		//标签数据集合，错误数量
		responseJSON.put("data", data);
		//标签名称集合
		responseJSON.put("lables", labels);
		
		redisStringUtil.set(RedisKeyEnum.mistakeFeedback+rediskey, responseJSON.toJSONString(), RedisStringUtil.ONEDAY);
		
		return responseJSON;
	}
	/**错题反馈--单一培训错题统计
     * @param request
     * @return
     */
    @Transactional
    public JSONObject selQuestionFeedbackChartDataDirectTrain(HttpServletRequest request) {
        
        JSONArray data=new JSONArray();
        
        JSONArray labels=new JSONArray();
        
        JSONObject responseJSON=new JSONObject();
        
        //过滤
        List<String> filter = new  ArrayList<String>();
        
        String strCmd="select count(Q),Q.questionCode from Answer as Q";

        if(request!=null) {
            
            if(request.getParameter("self")!=null) {
                
                filter.add("Q.examinationReport.employee.id=\'"+GlobalInfo.getUserInfo()+"\'");

            }else {
                
                if(request.getParameter("ename")!=null&&!request.getParameter("ename").isEmpty()) {
                    filter.add(" Q.examinationReport.employee.name=\'"+request.getParameter("ename")+"\'");
                }

            }
            
            if(request.getParameter("questionDesc")!=null&&!request.getParameter("questionDesc").isEmpty()) {
                filter.add(" Q.questionTitleForsearch like \'%" + request.getParameter("questionDesc") + "%\'");

            }
            if(request.getParameter("code")!=null&&!request.getParameter("code").isEmpty()) {
                filter.add(" Q.questionCode like \'%"+request.getParameter("code")+"%\'");

            }
            if(request.getParameter("type")!=null&&!request.getParameter("type").equals("-1")&&!request.getParameter("type").isEmpty()) {
                String type=request.getParameter("type");
                filter.add(" Q.class="+type);

            }
          
            if(request.getParameter("tag")!=null&&!request.getParameter("tag").isEmpty()&&!request.getParameter("tag").equals("-1")) {
                
                strCmd=" select distinct Q  from Answer as Q , DataDictionaryItem as D ";
                        
                filter.add("D.id=\'" + request.getParameter("tag") + "\' and D in elements(Q.question.tags)");

            }
            if(request.getParameter("otype")!=null) {
                if(request.getParameter("otype").equals("1")) {
                    
                    filter.add("Q.examinationReport.examination.id=\'"+request.getParameter("ownerid")+"\'");
                }
                else if(request.getParameter("otype").equals("2")) {
                    
                    filter.add("Q.examinationReport.course.id=\'"+request.getParameter("ownerid")+"\'");
                }
            }
        }
        filter.add(" Q.isRight!=1 ");
        //总体错题知识点分析
        List<Object[]> was=dao.findByHQL(dao.getSession(),strCmd+TableHelper.buildfilter(filter, true)+" group by Q.questionCode order by count(Q) desc ", Object[].class,0,10);

        for (Object[] q : was) {
            
            data.add(q[0]);

            labels.add(q[1]);
            
        }
        //标签数据集合，错误数量
        responseJSON.put("data", data);
        //标签名称集合
        responseJSON.put("lables", labels);
        
        return responseJSON;
    }
	@Autowired
	private TrainBasicDao tdao;
	@Autowired
	private AnswerDao answerDao;
	/**错题反馈--成员具体错题列表(错题分析)
	 * @param request
	 * @return
	 */
	@Transactional
	public JSONObject selQuestionFeedbackData(HttpServletRequest request) {
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount  = TableHelper.parseRows(request);//需要的数量;
		DataTable oTable = TableHelper.CreateTable(request);
		
		//总体错题知识点分析
		//条件参数
		String ownerId=request.getParameter("id");
		//过滤
		JSONObject param=new JSONObject();
		int type=1;
	    //课程考试过滤
        if(ownerId!=null&&!ownerId.isEmpty()) {
        	type=Integer.parseInt(request.getParameter("otype"));//.getParameter("otype")
        	param.put("ownerId", ownerId);
        }
        param.put("self", request.getParameter("self"));
        if(request.getParameter("self")!=null) {
        	param.put("userid", GlobalInfo.getUserInfo());
        }
		if(request.getParameter("questionDesc")!=null&&!request.getParameter("questionDesc").isEmpty()) {
			param.put("questionDesc", request.getParameter("questionDesc"));
		}
        param.put("title", request.getParameter("title"));
        param.put("code", request.getParameter("code"));
        
        param.put("sidx", request.getParameter("sidx"));
        param.put("sord",request.getParameter("sord"));

 		
		List<Answer> was=answerDao.getMistakeAnswerByParent(param,type,nStartIndex,nRowsCount);
//		List<String> filterList = new ArrayList<String>();

//		if(ownerId!=null&&!ownerId.isEmpty()) {
//			type=Integer.parseInt(request.getParameter("otype"));//.getParameter("otype")
//			if(type==1) {
//				filterList.add("E.examination.id =\'"+ownerId+"\'");
//			}else {
//				filterList.add("E.course.id =\'"+ownerId+"\'");
//			}
//		}
// 		if(request.getParameter("self")!=null) {
//			filterList.add("E.employee.id = \'"+GlobalInfo.getUserInfo()+"\'");
// 		}
//		if(request.getParameter("questionDesc")!=null&&!request.getParameter("questionDesc").isEmpty()) {
//			filterList.add("A.question.titleforseach like = \'% "+request.getParameter("questionDesc")+"%\' ");
//		}
//		
//		String hql = "from Answer A left join ExaminationReport E on A.examinationReport.id = E.id ";
		
//    	List<Answer> was = answerDao.findByHQL(hql + TableHelper.buildfilter(filterList, true), nStartIndex, nRowsCount);
//    	Integer totalCount=Integer.parseInt (answerDao.findCountByHQL(hql + TableHelper.buildfilter(filterList, true)).toString());
    	
		//int totalCount=Integer.parseInt(dao.findCountByHQL(strCountCmd+TableHelper.buildfilter(filter, true)).toString());
		
       Integer totalCount=answerDao.getMistakeAnswerCountByParent(param,type);
		
    	List<Answer> fileterWas=was.stream().collect(Collectors.toList());
		
		//排序 默认根据时间排序
	
		
		for (Answer answer : fileterWas) {
			DataRow oRow = oTable.newRow();
			Question question=answer.getQuestion();
			oRow.setValue("id", answer.getId());
			oRow.setValue("type", question.getTypeText());
			oRow.setValue("code", question.getCode());
			oRow.setValue("topic", question.getTopic());
			oRow.setValue("name", question.getTitleforseach());
			oRow.setValue("score", question.getScore());
			oRow.setValue("remark", question.getQuestionDesc());
			oRow.setValue("qttype",  question.getQuestionCommType() != null ? question.getQuestionCommType().getName() :"");
			oRow.setValue("tag",  question.getTagsText());
			oRow.setValue("difficult", question.getDifficult()!=null?question.getDifficult().toString():"");
			//判断重复性，重复则不可用
			oRow.setValue("dumplicate",false);
			oRow.setValue("user", answer.getExaminationReport() != null ? answer.getExaminationReport().getEmployee().getName() : "");
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable,totalCount);
	}
	/**错题反馈--课程,考试,班级
	 * @return
	 */
	public JSONObject selTrainQuestionFeedback(HttpServletRequest request) {
	    //根据属性进行查询数据源,个人或者全局
	    int total=0;
	    int nRowsCount = TableHelper.parseRows(request);//需要的数量
	    JSONObject respon=new JSONObject();        
    	Map<String, Object> planRequestMap=new HashMap<>();
		planRequestMap.put("tname",  StringUtils.isNotBlank(request.getParameter("name"))? request.getParameter("name") : request.getParameter("tname"));
		planRequestMap.put("name",  null);
		planRequestMap.put("code",  request.getParameter("code"));
 		planRequestMap.put("page", request.getParameter("page"));
  		planRequestMap.put("rows",  request.getParameter("rows"));
 		
 		String type = request.getParameter("type");
 		if(StringUtils.isNotBlank(type)){
 			if(type.equals("1")){//考试
 	 	 		planRequestMap.put("type",  "1");
 			}else if(type.equals("2") || type.equals("0")){//课程
 				planRequestMap.put("type",  "0");
 			}else{
 				planRequestMap.put("type",  "1");
 			}
 		}else{
 	 		planRequestMap.put("type",  "1");
 		}
 		
		planRequestMap.put("self",  request.getParameter("self"));
            
        JSONArray returnJSON  = new JSONArray();
        total = getTrainContentInTrainHistoryCollection( new ParameterRequestWrapper(request, planRequestMap),returnJSON);
    
        if(request.getParameter("self")!=null) {
            /*if(type.equals("1")) {
                List<Examination> exams=tdao.queryMyExamination(GlobalInfo.getUserInfo());
                if (StringUtils.isNotBlank(name)) {
                	exams = exams.stream().filter(c -> c.getName().contains(name)).collect(Collectors.toList());
                }
                if (StringUtils.isNotBlank(common)) {
                	exams = exams.stream().filter(c ->  c.getType().getName() != null  && c.getType().getName().contains(common)).collect(Collectors.toList());
                }
                total=exams.size();
                if(nStartIndex<total) {
                    exams = total < page * nRowsCount ? exams.subList(nStartIndex, total) : exams.subList(nStartIndex, page * nRowsCount);
                    for (Examination examination : exams) {
                        JSONObject data=examination.getJSONData();
                        resonary.add(data);
                    }
                }

            }
            else if(type.equals("2")) {
                List<Course> courses=tdao.queryMyCourse(GlobalInfo.getUserInfo());
                if (StringUtils.isNotBlank(name)) {
                	courses = courses.stream().filter(c -> c.getName().contains(name)).collect(Collectors.toList());
                }
                if (StringUtils.isNotBlank(common)) {
                	courses = courses.stream().filter(c -> c.getType().getName().contains(common)).collect(Collectors.toList());
                }
                total=courses.size();
                if(nStartIndex<total) {
                    courses = total < page * nRowsCount ? courses.subList(nStartIndex, total) : courses.subList(nStartIndex, page * nRowsCount);
                    for (Course course : courses) {
                        JSONObject data=course.getJsonData();
                        resonary.add(data);
                    }
                }
            }*/
        	
        }else {
//            if(type.equals("1")) {
//                List<Examination> exams=dao.findByHQL("from Examination as E"+TableHelper.buildfilter(filter, true) + "order by E.createDate desc",Examination.class,nStartIndex,nRowsCount);
//                total=dao.findCount("select Count(*) from Examination as E"+TableHelper.buildfilter(filter, true));
//                //查询全部或个人考试
//                for (Examination examination : exams) {
//                    JSONObject data=examination.getJSONData();
//                    resonary.add(data);
//                }
//            }
//            else if(type.equals("2")) {
//                
//                List<Course> courses=dao.findByHQL("from Course as E"+TableHelper.buildfilter(filter, true) + "order by E.createTime desc",Course.class,nStartIndex,nRowsCount);
//                total=dao.findCount("select Count(*) from Course as E"+TableHelper.buildfilter(filter, true));
//                for (Course course : courses) {
//                    JSONObject data=course.getJsonData();
//                    resonary.add(data);
//                }
//            }
        }
	    respon.put("data", returnJSON);
	    respon.put("total", nRowsCount != 0 ? total/nRowsCount : 0);    // 页数
		respon.put("totalCount", total);
	    return respon;
	}
	public DistributionBase getDistribute() {
		return distribute;
	}
	public void setDistribute(DistributionBase distribute) {
		this.distribute = distribute;
	}
	public JSONObject getAllRecordInfo(String param) {
		
		JSONObject dateParam=JSON.parseObject(param);
		//分页
		java.util.Date start=dateParam.getDate("start");
		
		java.util.Date end=dateParam.getDate("end");
		//分页
		int page=Optional.ofNullable(dateParam.get("page")).map(x->(Integer)x).orElse(1);
		int rows=Optional.ofNullable(dateParam.get("rows")).map(x->(Integer)x).orElse(Integer.MAX_VALUE);
		int startCount=(page-1)*rows;
		 
		List<TrainHistoryReportItem> historyItems=dao.findPartPageByHQL(dao.getSession(),"from TrainHistoryReportItem as Q where Q.endtime>=?0 and Q.endtime<=?1 and Q.class=TrainHistoryReportItem", TrainHistoryReportItem.class,startCount,rows,start,end);
		
		Long total=Long.parseLong(dao.findCountByHQL(dao.getSession(),"select Count(*) from TrainHistoryReportItem as Q where Q.endtime>=?0 and Q.endtime<=?1 and Q.class=TrainHistoryReportItem",start,end).toString());
		
		JSONArray oTable=new JSONArray();
		JSONObject returnJSON=new JSONObject();
		
		for (TrainHistoryReportItem trainHistoryReportItem : historyItems) {
			
			JSONObject oRow = new JSONObject();

			TrainBasic trainBasic=trainHistoryReportItem.getTrainBasic();
				
			Employee em=trainHistoryReportItem.getEmployee();
			
			oRow.put("c_id","");
			
			oRow.put("e_id","");
			
			oRow.put("e_times", 0);//考试次数
			
			oRow.put("dep_code", trainHistoryReportItem.getDep_code()!=null?trainHistoryReportItem.getDep_code():"");
			
			oRow.put("dep_path", trainHistoryReportItem.getDep_path()!=null?trainHistoryReportItem.getDep_path():"");
					
			if (trainHistoryReportItem.getType()==0) {

				oRow.put("c_id",trainBasic.getId());
				
				oRow.put("e_id", "");//考试id
				
				Set<TrainRecordSync> syncs=trainHistoryReportItem.getChilds();
				
				JSONArray subarray=new JSONArray();
				for (TrainRecordSync sync : syncs) {
					
					JSONObject recordItem=new JSONObject();
					recordItem.put("user_code", em.getCode());
					recordItem.put("name",sync.getName());//课程任务名称
					recordItem.put("c_id",trainBasic.getId());
					recordItem.put("e_id", "");//考试id
					recordItem.put("e_times", sync.getE_times());//考试次数
					recordItem.put("e_result",sync.getE_result());//考试成绩
					recordItem.put("train_data",sync.getEndtime());
					recordItem.put("train_time", sync.getUseTime());
					recordItem.put("train_type", 1);
					recordItem.put("train_state", sync.getTrain_state());
					recordItem.put("remark",sync.getRemark());//课程任务备注
					
					subarray.add(recordItem);
				}
				oRow.put("childs", subarray);
				
			} else if (trainHistoryReportItem.getType()==1) {

				oRow.put("e_id",trainBasic.getId());//考试id

			} else if (trainHistoryReportItem.getType()==2) {

				continue;
			}
			oRow.put("user_code", em.getCode());
			oRow.put("name",trainBasic.getName());//名称
			oRow.put("train_type", trainHistoryReportItem.getType());	
			oRow.put("e_times", trainHistoryReportItem.getE_times());//考试次数
			oRow.put("train_data",trainHistoryReportItem.getEndtime());
			oRow.put("train_time", trainHistoryReportItem.getUseTime());
			oRow.put("train_state", trainHistoryReportItem.getTrain_state());
			oRow.put("e_result",trainHistoryReportItem.getE_result());//考试成绩
			oRow.put("remark",trainHistoryReportItem.getRemark());//考试成绩
			oTable.add(oRow);
		}
		List<Course> courses=dao.findByHQL("from Course where (isPart=false or ownerTrainClass!=null) and isTemplate=false",Course.class);
		
		List<Examination> exams=dao.findByHQL("from Examination where isPart=false or ownerTrainClass!=null",Examination.class);
		
		//全部课程考试对象的数组
		JSONArray data_compare=new JSONArray();
		
		for (Course course : courses) {
			
			JSONObject json=new JSONObject();
			
			json.put("id", course.getId());
			
			json.put("type", 1);
			
			data_compare.add(json);
		}
		
		for (Examination examination : exams) {
			
			JSONObject json=new JSONObject();
			
			json.put("id", examination.getId());
			
			json.put("type", 0);
			
			data_compare.add(json);
		}
		returnJSON.put("data", oTable);
		returnJSON.put("data_compare", data_compare);
		returnJSON.put("total",total);
		return returnJSON;
	}
	/**查询问卷类别集合
	 * @param json
	 * @return
	 */
	public JSONObject selQuestionaireCommtreeReport(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		//所有问卷类别 4为问卷类型根属性
		CommTree comm=dao.findById("4", CommTree.class);
		
		List<CommTree> list=new ArrayList<>();
		
		comm.getAllChildrenList(list);
		
		//返回 类型 问卷数量 上报需求数量  
		//List<Object[]> reps=dao.findByHQL(dao.getSession(),"select C.id,count(Q),count(P) from CommTree C, Questionnaire Q, PersonalSuggestion P where Q.type.id=C.id or P.type.id=C.id",Object[].class);
			
		for (CommTree commTree : list) {
			
			DataRow oRow = oTable.newRow();
			
			int qcount=dao.findCount("select Count(*) from Questionnaire where type.id=?0", commTree.getId());
			
			int pcount=dao.findCount("select Count(*) from PersonalSuggestion where type.id=?0", commTree.getId());
			
			oRow.setValue("id", commTree.getId());
			oRow.setValue("tCode", commTree.getCode());
			oRow.setValue("tName", commTree.getName());
			oRow.setValue("qcount", qcount);
			oRow.setValue("pcount", pcount);
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, list.size());
	}
	/**查询问卷详情集合
	 * @param json
	 * @return
	 */
	public JSONObject selQuestionaireReportDetail(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
	
		//所有问卷类别 4为问卷类型根属性
		CommTree comm=dao.findById(request.getParameter("id"), CommTree.class);
		
		//返回 类型 问卷数量 上报需求数量  
		//List<Object[]> reps=dao.findByHQL(dao.getSession(),"select C.id,count(Q),count(P) from CommTree C, Questionnaire Q, PersonalSuggestion P where Q.type.id=C.id or P.type.id=C.id",Object[].class);
		
		List<Questionnaire> qs=dao.findByHQL(dao.getSession(),"from Questionnaire where type.id=?0", Questionnaire.class,nStartIndex,nRowsCount,comm.getId());
		
		int qcount=dao.findCount("select Count(*) from Questionnaire where type.id=?0", comm.getId());
		
		for (Questionnaire q : qs) {
			
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("tId", q.getId());
			oRow.setValue("tCode", q.getCode());
			oRow.setValue("tName", q.getName());
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, qcount);
	}
	/**查询上报信息集合
	 * @param json
	 * @return
	 */
	public JSONObject selSuggestReportDetail(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
	
		//所有问卷类别 4为问卷类型根属性
		CommTree comm=dao.findById(request.getParameter("id"), CommTree.class);
		
		//返回 类型 问卷数量 上报需求数量  
		//List<Object[]> reps=dao.findByHQL(dao.getSession(),"select C.id,count(Q),count(P) from CommTree C, Questionnaire Q, PersonalSuggestion P where Q.type.id=C.id or P.type.id=C.id",Object[].class);
		
		List<PersonalSuggestion> qs=dao.findByHQL(dao.getSession(),"from PersonalSuggestion where type.id=?0", PersonalSuggestion.class,nStartIndex,nRowsCount,comm.getId());
		
		int qcount=dao.findCount("select Count(*) from PersonalSuggestion where type.id=?0", comm.getId());
		
		for (PersonalSuggestion q : qs) {
			
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("tId", q.getId());
			oRow.setValue("tEm", q.getEmoloyee().getName());
			oRow.setValue("tContent", q.getApplyContent());
			oRow.setValue("tHiden", q.getHidenName());
			oRow.setValue("tImg", q.getImgPath());
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, qcount);
	}
	/**生成需求调查统计报表
	 * @param json
	 * @return
	 */
	public JSONObject initRequestCollectionReport(HttpServletRequest request) {
		
		JSONObject respon=new JSONObject();
		//统计数据，输出所有问卷项 答案及图表分布
		CommTree comm=dao.findById(request.getParameter("id"), CommTree.class);
		//输出该类型下所有问卷数据与需求上报数据
		List<PersonalSuggestion> qs=dao.findByHQL(dao.getSession(),"from PersonalSuggestion Q where Q.type.id=?0", PersonalSuggestion.class,comm.getId());
		
		List<Questionnaire> qr=dao.findByHQL(dao.getSession(),"from Questionnaire P where P.type.id=?0", Questionnaire.class,comm.getId());
		
		JSONArray qArray=new JSONArray();
		
		for (Questionnaire ques : qr) {
			
			JSONObject qData=new JSONObject();
			
			JSONArray responArray=ques.initReport();
		
			//问卷答案
			if(ques.getCourse()!=null) {
				
				List<CourseTaskQuestionnaireAnswer> clist =	dao.findByHQL(dao.getSession(),"from CourseTaskQuestionnaireAnswer as Q where Q.id=?0", CourseTaskQuestionnaireAnswer.class,ques.getId());
				
				for (CourseTaskQuestionnaireAnswer qa : clist) {
					for (Answer a : qa.getAnswerList()) {
						a.report(dao, responArray);
					}
				}
			}else {
				Set<QuestionnaireMemberAnswer> list =	ques.getQuestionnaireMemberAnswerList();
				for (QuestionnaireMemberAnswer qa : list) {
					for (Answer a : qa.getAnswerList()) {
						a.report(dao, responArray);
					}
				}
			}
			//标题
			qData.put("title", ques.getName());
			
//			JSONArray asy=new JSONArray();
//			
//			if(responArray.size()!=0) {
//				for (int i = 0; i < responArray.size(); i++) {
//					
//					JSONObject js=responArray.getJSONObject(i);
//					
//					JSONArray items=js.getJSONArray("items");
//					
//					for (int j = 0; j < items.size(); j++) {
//						
//						//横坐标
//						JSONArray labels=new JSONArray();
//						//纵坐标
//						JSONArray data=new JSONArray();
//						
//						JSONObject item=items.getJSONObject(j);
//						
//						asy.add(item);
//					}
//				}
//			}
			qData.put("qArray", responArray);
			
			qArray.add(qData);
		}
		JSONArray persArray=new JSONArray();
		
		for (PersonalSuggestion pers : qs) {
			
			persArray.add(pers.getApplyContent());
		}
		
		respon.put("personData", persArray);
		
		respon.put("quesData", qArray);
		
		return respon;
	}
	
	//查询培训评估报表
	public JSONObject selTrainCommentReport(HttpServletRequest request) {
		
		JSONArray data=new JSONArray();
		JSONObject requestJSON=selTrainCommentReportInner(request);
		JSONArray historyJsonObjects=requestJSON.getJSONArray("data");
		//获取所有考试数据
		if(historyJsonObjects == null){
			historyJsonObjects=new JSONArray();
		}
		DataTable oTable = TableHelper.CreateTable(request);
		for (int j = 0; j < historyJsonObjects.size(); j++) {
			
			JSONObject i=historyJsonObjects.getJSONObject(j);
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", i.get("id"));
			oRow.setValue("type", i.get("type"));
			oRow.setValue("code", i.get("code"));
			oRow.setValue("name", i.get("name"));
			oRow.setValue("source", i.get("source"));
			oRow.setValue("overRate", i.get("overRate"));
			oTable.addRow(oRow);
			data.add(i);
		}
		return TableHelper.createJsonFromTable(request, oTable, requestJSON.getInteger("total"));
	}
	
	/**
	 * 培训评估报表
	 */
	private JSONObject selTrainCommentReportInner(HttpServletRequest request) {
		
		int nStartIndex = 0;
		int nRowsCount  = 0;
		//过滤条件
		
		if(request.getParameter("commentStart") != null)
		{
			nStartIndex =   ((Integer.parseInt(request.getParameter("commentStart"))) - 1)*Integer.parseInt(request.getParameter("rows"));
		}else{
			nStartIndex = TableHelper.parseStartIndex(request );
		} 
		if(request.getParameter("commentStart") != null && request.getParameter("commentEnd") != null)
		{
			if(request.getParameter("rows") != null)
			{
				nRowsCount = Integer.parseInt(request.getParameter("rows"));
			}
			nRowsCount =  nRowsCount * (
					(Integer.parseInt(request.getParameter("commentEnd")) - Integer.parseInt(request.getParameter("commentStart")) +1)  
					);
		}else{
			nRowsCount=TableHelper.parseRows(request);
		} 
 		
		String commentHql="";
		
 		if (request.getParameter("selectids") != null && !request.getParameter("selectids").toString().isEmpty()) {
			 JSONArray idsArray=JSONArray.parseArray(request.getParameter("selectids"));
			 
			for(int i=0;i<idsArray.size();i++){
			
				String id= (String) idsArray.get(i);
				 
				if(commentHql.isEmpty()) {
					commentHql+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
				}else {
					commentHql+=",\'" + id + "\'";
				}	
			 }
		}
		
 		
		String targetType =request.getParameter("targetType");
		String name = request.getParameter("name");
		
		String sortname = request.getParameter("sidx") != null && !request.getParameter("sidx").isEmpty() ? request.getParameter("sidx") : "overRate" ;
		String strOrder = request.getParameter("sord") != null &&  !request.getParameter("sord").isEmpty() ? request.getParameter("sord") : "desc" ;
 
		JSONArray oData=new JSONArray();
		JSONArray data=new JSONArray();
			
		JSONObject response=new JSONObject();
		int nTotalCount=0;
		
		
		//问题按时间降序排序
		Comparator<Object> qComparator=null;
		if(sortname.equals("overRate")) {
			qComparator=new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					return ((JSONObject)o1).getDouble("overRate").compareTo(((JSONObject)o2).getDouble("overRate"));
				}
			};
		}		
				
		List<String> targetList=new ArrayList<String>();
		if(targetType.equals("all")) {
			targetList.add("0");
			targetList.add("1");
			targetList.add("2");
		}else {
			targetList.add(targetType);
		}
		
	
		
		for(String type : targetList) {
			List<String> oFitlerList = new ArrayList<String>();
			
			if(!commentHql.isEmpty()) {
				oFitlerList.add("E.id in (" + commentHql + ") ");
			}
			
			if(type.equals("0")) {//班级评估				
				oFitlerList.add(" (E.isApply is null or E.isApply=0) ");//不在申请状态
				oFitlerList.add("E.state = 1");//已发布
				oFitlerList.add("(E.isClose = 0 or E.isClose is null)");	//未结案

				if(name != null && !name.isEmpty()) {
					oFitlerList.add("E.name  like '%"+name+"%'");
				}

				List<TrainClass> trainClassList = dao.findByHQL("from TrainClass as E " + TableHelper.buildfilter(oFitlerList, true),
						TrainClass.class);
				nTotalCount += Integer.parseInt(dao
						.findCountByHQL("select count(*) from TrainClass  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());

				for(TrainClass trainClass : trainClassList) {
					JSONObject obj= new JSONObject();
					obj.put("id", trainClass.getId());
					obj.put("type",LangHelper.getMessage("3000_78"));//班级
					obj.put("code", trainClass.getCode());
					obj.put("name", trainClass.getName());
					obj.put("source", LangHelper.getMessage("3000_78"));	

					//评论按时间降序排序
					List<TrainClassOverallComment>	 classOverallCommentList= trainClass.getClassOverallCommentSet() != null ?
							trainClass.getClassOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<TrainClassOverallComment>(); 						
					//计算课程的综合得分 avgManageRateSum avgManageRateBase
					double sum=0;
					double base=0;
					double avg =0;

					for(int i=0; i<classOverallCommentList.size(); ++i)
					{
						JSONObject temp = new JSONObject();
						classOverallCommentList.get(i).getJsonData(temp);

						sum += temp.get("avgOverSum") != null ? temp.getDoubleValue("avgOverSum") : 0;
						base = temp.get("avgOverBase") != null ? temp.getDoubleValue("avgOverBase") : classOverallCommentList.size();
					}

					avg = classOverallCommentList.size() > 0 ? sum/(base * classOverallCommentList.size() ) : 0;

					obj.put("overRate", Double.parseDouble((String.format("%.1f", avg))));

					oData.add(obj);
				}


			}else if(type.equals("1")) {//课程评估

				//			List<String> oFitlerList = new ArrayList<String>();

				oFitlerList.add("E.state = 1");//已发布
				oFitlerList.add("(E.isClose = 0 or E.isClose is null)");	//未结案
				oFitlerList.add("(E.isTemplate = 0 or E.isTemplate is null)");	//非模板

				if(name != null && !name.isEmpty()) {
					oFitlerList.add("E.name  like '%"+name+"%'");
				}

				List<Course> courseList = dao.findByHQL("from Course as E " + TableHelper.buildfilter(oFitlerList, true),
						Course.class);
				nTotalCount += Integer.parseInt(dao.findCountByHQL("select count(*) from Course  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());

				for(Course course : courseList) {
					JSONObject obj= new JSONObject();
					obj.put("id", course.getId());
					obj.put("type",LangHelper.getMessage("4000_30"));//课程
					obj.put("code", course.getCode());
					obj.put("name", course.getName());
					obj.put("source",  course.isPart()  ? LangHelper.getMessage("3000_78") :  LangHelper.getMessage("4000_30"));	

					//评论按时间降序排序
					List<CourseOverallComment>	 courseOverallCommentList= course.getCourseOverallCommentSet() != null ?
							course.getCourseOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<CourseOverallComment>();

					//计算课程的综合得分 avgManageRateSum avgManageRateBase
					//				double sum=0;
					//				double base=0;
					double sumAvg =0;
					double avg =0;

					for(int i=0; i<courseOverallCommentList.size(); ++i)
					{
						JSONObject temp = new JSONObject();
						courseOverallCommentList.get(i).getJsonData(temp);

						//					sum += temp.get("avgOverSum") != null ? temp.getDoubleValue("avgOverSum") : 0;
						//					base = temp.get("avgOverBase") != null ? temp.getDoubleValue("avgOverBase") : courseOverallCommentList.size();
						sumAvg += temp.get("avgOverRate") != null ? temp.getDoubleValue("avgOverRate") : 0;
					}

					//				avg = courseOverallCommentList.size() > 0 ? sum/(base * courseOverallCommentList.size() ) : 0;
					avg = courseOverallCommentList.size() > 0 ? sumAvg/ courseOverallCommentList.size() : 0;

					obj.put("overRate", Double.parseDouble((String.format("%.1f", avg))));

					oData.add(obj);
				}


			}else if(type.equals("2")) {//讲师评估

				if(name != null && !name.isEmpty()) {
					oFitlerList.add("E.name  like '%"+name+"%'");
				}

				List<Lecturer> lecturerList = dao.findByHQL("from Lecturer  as E" + TableHelper.buildfilter(oFitlerList, true),
						Lecturer.class);
				nTotalCount += Integer.parseInt(dao.findCountByHQL("select count(*) from Lecturer  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());

				for(Lecturer lecturer : lecturerList) {
					JSONObject obj= new JSONObject();
					obj.put("id", lecturer.getId());
					obj.put("type",LangHelper.getMessage("auto_1659"));//讲师
					obj.put("code", StringUtils.isNotBlank(lecturer.getWorkCode()) ? lecturer.getWorkCode() : "");
					obj.put("name", lecturer.getName());
					obj.put("source", LangHelper.getMessage("4000_30"));

					//评论按时间降序排序
					List<CourseTeachingComment>	 courseTeachCommentList= lecturer.getCourseTeachingComment() != null ?
							lecturer.getCourseTeachingComment().stream().collect(Collectors.toList()) : new ArrayList<CourseTeachingComment>();

					//计算课程的综合得分 avgManageRateSum avgManageRateBase
					double sum=0;
					double base=0;
					double avg =0;

					for(int i=0; i<courseTeachCommentList.size(); ++i)
					{
						JSONObject temp = new JSONObject();
						courseTeachCommentList.get(i).getJsonData(temp);

						sum += temp.get("avgTeacherRateSum") != null ? temp.getDoubleValue("avgTeacherRateSum") : 0;
						base = temp.get("avgTeacherRateBase") != null ? temp.getDoubleValue("avgTeacherRateBase") : courseTeachCommentList.size();
					}

					avg = courseTeachCommentList.size() > 0 ? sum/(base * courseTeachCommentList.size() ) : 0;

					obj.put("overRate", Double.parseDouble((String.format("%.1f", avg))));

					oData.add(obj);
				}

			}
		}
		
		if(sortname.equals("overRate")) {
			if(strOrder.equals("desc")) {
				oData.sort(qComparator.reversed());
			}else {
				oData.sort(qComparator);
			}
		}
		
		for(int i = nStartIndex; i <oData.size()  &&  i< nStartIndex +nRowsCount ; i++) {
			data.add(oData.get(i));
		}
		
		response.put("total", nTotalCount);
		response.put("data", data);
		return response;
	}
	
	
	public ResponseEntity<byte[]> exportTrainCommentReport(HttpServletRequest request) throws IOException {

 		
		//表单级数
		String tableLayerStr = request.getParameter("level");

		int tableLayer= tableLayerStr != null ? Integer.parseInt(tableLayerStr) :1;
		 
		//表单导出类型
 		String exportFileType=request.getParameter("filetype") != null ? request.getParameter("filetype"):"";

		String targetType=request.getParameter("targetType") != null ? request.getParameter("targetType"):"";//导出类型，0：班级（三个级别，0）；1：课程；2：讲师

		if (exportFileType.equals("2")) {//导出类型为excel


			Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();//记录每个sheet页中的数据

			if(tableLayer >= 1 )
			{				

				for(int i=0 ;i<7 ;i++) {//初始化7个sheet表
					List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
					dataListMap.put(i, Sheetlist );
				}
				
				JSONObject exportTableParames=request.getParameter("exportTableParames") != null ? 	JSON.parseObject(request.getParameter("exportTableParames")) : new JSONObject();

				JSONObject commtableObject=JSON.parseObject((String) exportTableParames.get("commentTable"));//获取评估列表的查询表
				Map<String, Object> planRequestMap=new HashMap<>();
				planRequestMap.put("querycolumn",  commtableObject.get("querycolumn"));
				planRequestMap.put("idcolumn",  commtableObject.get("idcolumn"));

				JSONObject commentTableResult=selTrainCommentReportInner(new ParameterRequestWrapper(request, planRequestMap));//查询全部评估的数据
				JSONArray commentArray = commentTableResult.getJSONArray("data");
				Integer total =commentTableResult.getInteger("total");
				
				List<String> targetList=new ArrayList<String>();
				if(targetType.equals("all")) {
					targetList.add("0");
					targetList.add("1");
					targetList.add("2");
					
					List<List<Object>> Sheetlist = dataListMap.get(0);
					for(Object commentObj : commentArray) {
						JSONObject commentJSONObj =(JSONObject) commentObj;

						List<Object> commenItemList = new ArrayList<Object>();
						commenItemList.add(commentJSONObj.getString("type"));//类型
						commenItemList.add(commentJSONObj.getString("code"));//编码
						commenItemList.add(commentJSONObj.getString("name"));//名称
						commenItemList.add(commentJSONObj.getString("source"));//来源
						commenItemList.add(commentJSONObj.getString("overRate"));//综合评分
						Sheetlist.add(commenItemList);
					}
					
				}else {
					targetList.add(targetType);
				}
				
				for(String type: targetList) {
					if(type.equals("0")) {//班级的评估

						List<List<Object>> Sheetlist = dataListMap.get(0);

						if(total > 0) {//存在数据

							for(Object commentObj : commentArray) {
								JSONObject commentJSONObj =(JSONObject) commentObj;

								List<Object> commenItemList = new ArrayList<Object>();
								commenItemList.add(commentJSONObj.getString("type"));//类型
								commenItemList.add(commentJSONObj.getString("code"));//编码
								commenItemList.add(commentJSONObj.getString("name"));//名称
								commenItemList.add(commentJSONObj.getString("source"));//来源
								commenItemList.add(commentJSONObj.getString("overRate"));//综合评分

								if(!targetType.equals("all")) {
									Sheetlist.add(commenItemList);
								}
								
								

								if(tableLayer >= 2 ) {// 二级 班级评估详情表

									List<List<Object>> Sheetlist1 = dataListMap.get(1);

									String lastComment=commentJSONObj.getString("name")+"("+commentJSONObj.getString("code")+")";

									//查询班级详情表
									JSONObject classTableObject=JSON.parseObject((String) exportTableParames.get("classTable"));//获取评估列表的查询表
									Map<String, Object> classRequestMap=new HashMap<>();
									classRequestMap.put("querycolumn",  classTableObject.get("querycolumn"));
									classRequestMap.put("idcolumn",  classTableObject.get("idcolumn"));
									classRequestMap.put("id",  commentJSONObj.getString("id"));
									classRequestMap.put("sord",  "desc");
									classRequestMap.put("sidx",  "createtime");
									classRequestMap.put("name",  "");

									List<DataRow> classDataRow=new ArrayList<DataRow>();
									Integer classTotal =this.getTrainClassServer().queryMultiAngleCommentInner(new ParameterRequestWrapper(request, classRequestMap),classDataRow);
									if(classTotal > 0) {//存在数据

										List<Object> classItemListHeader = new ArrayList<Object>();
										classItemListHeader.add( lastComment);
										Sheetlist1.add(classItemListHeader);

										for(DataRow classRow : classDataRow) {
											List<Object> classItemList = new ArrayList<Object>();
											classItemList.add("");
											classItemList.add(classRow.getValue("creater"));//用户
											classItemList.add(classRow.getValue("avgOverRate"));//班级综合评分
											classItemList.add(classRow.getValue("avgTaskConentItems"));//班级内容评分
											classItemList.add(classRow.getValue("avgManageRate"));//培训管理评分
											classItemList.add(classRow.getValue("arrangeRate"));//班级安排合理
											classItemList.add(classRow.getValue("serviceRate"));//服务热情周到
											classItemList.add(classRow.getValue("materialsRate"));//培训资料齐全
											classItemList.add(classRow.getValue("siteFacilityRate"));//培训场地设施良好
											classItemList.add(classRow.getValue("teachOrganizationRate"));//教学组织严密
											classItemList.add(classRow.getValue("helpfulnessRate"));//培训后对工作有帮助
											classItemList.add(classRow.getValue("strictRate"));//对学员管理严格
											classItemList.add(classRow.getValue("recommendabilityRate"));//我愿将此培训推荐给别人
											classItemList.add(classRow.getValue("impressionContent"));//评价
											classItemList.add(classRow.getValue("suggestionsContent"));//建议和意见
											classItemList.add(classRow.getValue("createtime"));//提交时间						
											Sheetlist1.add(classItemList);


											if(tableLayer >= 3 ) {// 三级 班级任务详情表

												List<List<Object>> Sheetlist4 = dataListMap.get(4);

												String lastClassComment=classRow.getValue("trainClassDesc")+":"+classRow.getValue("creater");

												//查询班级详情表
												JSONObject classTaskDetailTableObject=JSON.parseObject((String) exportTableParames.get("classTaskDetailTable"));//获取班级任务的查询表
												Map<String, Object>  classTaskRequestMap=new HashMap<>();
												classTaskRequestMap.put("querycolumn",  classTaskDetailTableObject.get("querycolumn"));
												classTaskRequestMap.put("idcolumn",  classTaskDetailTableObject.get("idcolumn"));
												classTaskRequestMap.put("cid",  classRow.getValue("id"));
												classTaskRequestMap.put("sord",  "desc");
												classTaskRequestMap.put("sidx",  "type");
												classTaskRequestMap.put("name",  "");

												List<DataRow> classTaskDataRow=new ArrayList<DataRow>();
												Integer classTaskTotal =this.getTrainClassServer().queryClassTaskEvalutionInner(new ParameterRequestWrapper(request, classTaskRequestMap),classTaskDataRow);
												if(classTaskTotal > 0) {//存在数据

													List<Object> classTaskItemListHeader = new ArrayList<Object>();
													classTaskItemListHeader.add( lastClassComment);
													Sheetlist4.add(classTaskItemListHeader);

													for(DataRow classTaskRow : classTaskDataRow) {
														List<Object> classTaskItemList = new ArrayList<Object>();
														classTaskItemList.add("");
														classTaskItemList.add(classTaskRow.getValue("type"));//类型
														classTaskItemList.add(classTaskRow.getValue("task"));//任务名称
														classTaskItemList.add(classTaskRow.getValue("necessityRate"));//班级必要性
														classTaskItemList.add(classTaskRow.getValue("pertinenceRate"));//有针对性
														classTaskItemList.add(classTaskRow.getValue("processRate"));//提高程度

														Sheetlist4.add(classTaskItemList);

													}

												}

											}

										}

									}
								}

							}
						}

					}else if(type.equals("1")) {//课程的评估

						List<List<Object>> Sheetlist = dataListMap.get(0);

						if(total > 0) {//存在数据

							for(Object commentObj : commentArray) {
								JSONObject commentJSONObj =(JSONObject) commentObj;

								List<Object> commenItemList = new ArrayList<Object>();
								commenItemList.add(commentJSONObj.getString("type"));//类型
								commenItemList.add(commentJSONObj.getString("code"));//编码
								commenItemList.add(commentJSONObj.getString("name"));//名称
								commenItemList.add(commentJSONObj.getString("source"));//来源
								commenItemList.add(commentJSONObj.getString("overRate"));//综合评分

								if(!targetType.equals("all")) {
									Sheetlist.add(commenItemList);
								}

								if(tableLayer >= 2 ) {// 二级 课程评估详情表

									List<List<Object>> Sheetlist2 = dataListMap.get(2);

									String lastComment=commentJSONObj.getString("name")+"("+commentJSONObj.getString("code")+")";

									//查询课程评估详情表
									JSONObject courseTableObject=JSON.parseObject((String) exportTableParames.get("courseTable"));//获取评估列表的查询表
									Map<String, Object> courseRequestMap=new HashMap<>();
									courseRequestMap.put("querycolumn",  courseTableObject.get("querycolumn"));
									courseRequestMap.put("idcolumn",  courseTableObject.get("idcolumn"));
									courseRequestMap.put("id",  commentJSONObj.getString("id"));
									courseRequestMap.put("sord",  "desc");
									courseRequestMap.put("sidx",  "createtime");
									courseRequestMap.put("name",  "");

									List<DataRow> courseDataRow=new ArrayList<DataRow>();
									Integer courseTotal =this.getCourseServer().queryMultiAngleCommentInner(new ParameterRequestWrapper(request, courseRequestMap),courseDataRow);
									if(courseTotal > 0) {//存在数据

										List<Object> courseItemListHeader = new ArrayList<Object>();
										courseItemListHeader.add( lastComment);
										Sheetlist2.add(courseItemListHeader);

										for(DataRow courseRow : courseDataRow) {
											List<Object> courseItemList = new ArrayList<Object>();
											courseItemList.add("");
											courseItemList.add(courseRow.getValue("creater"));//用户
											courseItemList.add(courseRow.getValue("avgOverRate"));//课程综合评分
											courseItemList.add(courseRow.getValue("avgTaskConentItems"));//课程内容评分
											courseItemList.add(courseRow.getValue("avgTeachConentItems"));//课程内容评分
											courseItemList.add(courseRow.getValue("avgManageRate"));//培训管理评分
											courseItemList.add(courseRow.getValue("arrangeRate"));//课程安排合理
											courseItemList.add(courseRow.getValue("serviceRate"));//服务热情周到
											courseItemList.add(courseRow.getValue("materialsRate"));//培训资料齐全
											courseItemList.add(courseRow.getValue("siteFacilityRate"));//培训场地设施良好
											courseItemList.add(courseRow.getValue("teachOrganizationRate"));//教学组织严密
											courseItemList.add(courseRow.getValue("helpfulnessRate"));//培训后对工作有帮助
											courseItemList.add(courseRow.getValue("strictRate"));//对学员管理严格
											courseItemList.add(courseRow.getValue("recommendabilityRate"));//我愿将此培训推荐给别人
											courseItemList.add(courseRow.getValue("impressionContent"));//评价
											courseItemList.add(courseRow.getValue("suggestionsContent"));//建议和意见
											courseItemList.add(courseRow.getValue("createtime"));//提交时间						
											Sheetlist2.add(courseItemList);

											if(tableLayer >= 3 ) {// 三级 课程任务详情表

												List<List<Object>> Sheetlist5 = dataListMap.get(5);

												String lastCourseComment=courseRow.getValue("courseDesc")+":"+courseRow.getValue("creater");

												//查询课程详情表
												JSONObject courseTaskDetailTableObject=JSON.parseObject((String) exportTableParames.get("courseTaskTable"));//获取课程任务的查询表
												Map<String, Object>  courseTaskRequestMap=new HashMap<>();
												courseTaskRequestMap.put("querycolumn",  courseTaskDetailTableObject.get("querycolumn"));
												courseTaskRequestMap.put("idcolumn",  courseTaskDetailTableObject.get("idcolumn"));
												courseTaskRequestMap.put("cid",  courseRow.getValue("id"));
												courseTaskRequestMap.put("sord",  "desc");
												courseTaskRequestMap.put("sidx",  "type");
												courseTaskRequestMap.put("name",  "");

												List<DataRow> courseTaskDataRow=new ArrayList<DataRow>();
												Integer courseTaskTotal =this.getCourseServer().queryCourseTaskEvalutionInner(new ParameterRequestWrapper(request, courseTaskRequestMap),courseTaskDataRow);
												if(courseTaskTotal > 0) {//存在数据

													List<Object> courseTaskItemListHeader = new ArrayList<Object>();
													courseTaskItemListHeader.add( lastCourseComment);
													Sheetlist5.add(courseTaskItemListHeader);

													for(DataRow courseTaskRow : courseTaskDataRow) {
														List<Object> classTaskItemList = new ArrayList<Object>();
														classTaskItemList.add("");
														classTaskItemList.add(courseTaskRow.getValue("type"));//类型
														classTaskItemList.add(courseTaskRow.getValue("task"));//任务名称
														classTaskItemList.add(courseTaskRow.getValue("necessityRate"));//班级必要性
														classTaskItemList.add(courseTaskRow.getValue("pertinenceRate"));//有针对性
														classTaskItemList.add(courseTaskRow.getValue("processRate"));//提高程度

														Sheetlist5.add(classTaskItemList);

													}

													List<List<Object>> Sheetlist6 = dataListMap.get(6);
													//查询课程讲师详情表
													JSONObject courseLectureTableObject=JSON.parseObject((String) exportTableParames.get("courseLectureTable"));//获取课程讲师的查询表
													Map<String, Object> courseLectureRequestMap=new HashMap<>();
													courseLectureRequestMap.put("querycolumn",  courseLectureTableObject.get("querycolumn"));
													courseLectureRequestMap.put("idcolumn",  courseLectureTableObject.get("idcolumn"));
													courseLectureRequestMap.put("cid",  courseRow.getValue("id"));
													courseLectureRequestMap.put("sord",  "desc");
													courseLectureRequestMap.put("sidx",  "type");
													courseLectureRequestMap.put("name",  "");


													List<DataRow> courseLectureTaskDataRow=new ArrayList<DataRow>();
													Integer courseLecTaskTotal =this.getCourseServer().queryCourseTeacherEvalutionInner(new ParameterRequestWrapper(request, courseLectureRequestMap),courseLectureTaskDataRow);
													if(courseLecTaskTotal > 0) {//存在数据

														List<Object> courseLecItemListHeader = new ArrayList<Object>();
														courseLecItemListHeader.add( lastCourseComment);
														Sheetlist6.add(courseLecItemListHeader);

														for(DataRow courseLecRow : courseLectureTaskDataRow) {
															List<Object> classTaskItemList = new ArrayList<Object>();
															classTaskItemList.add("");
															classTaskItemList.add(courseLecRow.getValue("name"));//讲师名称
															classTaskItemList.add(courseLecRow.getValue("type"));//类型
															//														classTaskItemList.add(courseLecRow.getValue("avgTeacherRate"));//讲师综合评分
															classTaskItemList.add(courseLecRow.getValue("knowledgeRate"));//专业知识水平
															classTaskItemList.add(courseLecRow.getValue("attitudeRate"));//教学态度
															classTaskItemList.add(courseLecRow.getValue("interactionRate"));//课堂互动性
															classTaskItemList.add(courseLecRow.getValue("flexibleRate"));//教学形式灵活
															classTaskItemList.add(courseLecRow.getValue("explainRate"));//讲解清楚
															Sheetlist6.add(classTaskItemList);

														}


													}

												}

											}

										}
									}

								}
							}
						}


					}else if(type.equals("2")) {//讲师的评估

						List<List<Object>> Sheetlist = dataListMap.get(0);

						if(total > 0) {//存在数据

							for(Object commentObj : commentArray) {
								JSONObject commentJSONObj =(JSONObject) commentObj;

								List<Object> commenItemList = new ArrayList<Object>();
								commenItemList.add(commentJSONObj.getString("type"));//类型
								commenItemList.add(commentJSONObj.getString("code"));//编码
								commenItemList.add(commentJSONObj.getString("name"));//名称
								commenItemList.add(commentJSONObj.getString("source"));//来源
								commenItemList.add(commentJSONObj.getString("overRate"));//综合评分

								if(!targetType.equals("all")) {
									Sheetlist.add(commenItemList);
								}

								if(tableLayer >= 2 ) {// 二级 讲师评估详情表

									List<List<Object>> Sheetlist3 = dataListMap.get(3);

									String lastComment=commentJSONObj.getString("name")+"("+commentJSONObj.getString("code")+")";

									//查询讲师评估详情表
									JSONObject lectureDetailTableObject=JSON.parseObject((String) exportTableParames.get("lectureDetailTable"));//获取评估列表的查询表
									Map<String, Object> lectureDetailTableMap=new HashMap<>();
									lectureDetailTableMap.put("querycolumn",  lectureDetailTableObject.get("querycolumn"));
									lectureDetailTableMap.put("idcolumn",  lectureDetailTableObject.get("idcolumn"));
									lectureDetailTableMap.put("lid",  commentJSONObj.getString("id"));
									lectureDetailTableMap.put("sord",  "desc");
									lectureDetailTableMap.put("sidx",  "createtime");
									lectureDetailTableMap.put("name",  "");

									//查询讲师的课程评价
									List<DataRow> lectureDetailTableDataRow=new ArrayList<DataRow>();									
									Integer lectureDetailsTotal=this.getCourseServer().queryLectureDetailEvalutionInner(new ParameterRequestWrapper(request, lectureDetailTableMap),lectureDetailTableDataRow);

									if(lectureDetailsTotal > 0) {//存在数据

										List<Object> lecDetailItemListHeader = new ArrayList<Object>();
										lecDetailItemListHeader.add( lastComment);
										Sheetlist3.add(lecDetailItemListHeader);

										for(DataRow lecDetailsRow : lectureDetailTableDataRow) {
											List<Object> lecDetailsItemList = new ArrayList<Object>();
											lecDetailsItemList.add("");
											lecDetailsItemList.add(lecDetailsRow.getValue("user"));//用户
											lecDetailsItemList.add(lecDetailsRow.getValue("code"));//编码
											//lecDetailsItemList.add(lecDetailsRow.getValue("avgTeacherRate"));//讲师综合评分
											lecDetailsItemList.add(lecDetailsRow.getValue("knowledgeRate"));//专业知识水平
											lecDetailsItemList.add(lecDetailsRow.getValue("attitudeRate"));//教学态度
											lecDetailsItemList.add(lecDetailsRow.getValue("interactionRate"));//课堂互动性
											lecDetailsItemList.add(lecDetailsRow.getValue("flexibleRate"));//教学形式灵活				
											lecDetailsItemList.add(lecDetailsRow.getValue("explainRate"));//讲解清楚
											lecDetailsItemList.add(lecDetailsRow.getValue("createtime"));//提交时间

											Sheetlist3.add(lecDetailsItemList);

										}				
									}

								}

							}
						}	

					}
				}
			}
				

			ServletContext servletContext = request.getServletContext();
			String templatePath = servletContext.getRealPath("/trainWeb/template/trainComment_report"
					+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
			ResponseEntity<byte[]> response = null;
			try {
				response = CommonHelper.exportFile(templatePath, dataListMap, LangHelper.getMessage("z_0504")+".xlsx");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;
		}
		return null;
	}
	
	/**
	 * OTS培训任务公用方法
	 * @param request
	 * @return
	 */
	public List<DataRow> getOTSTrainTask(HttpServletRequest request) {

		List<DataRow> dataRowList = new ArrayList<>();

		List<String> courseFilterList = new ArrayList<String>();
		if (StringUtils.isNotBlank(request.getParameter("courseIds"))) {
			String course_ids = "";
			// 遍历课程id
			List<String> courseIds = Arrays.asList(request.getParameter("courseIds").split(","));
			for (String courseId : courseIds) {
				if (course_ids.isEmpty()) {
					course_ids += "\'" + courseId + "\'";
				} else {
					course_ids += ",\'" + courseId + "\'";
				}
			}
			courseFilterList.add("E.id in (" + course_ids + ")");
		}
		courseFilterList.add("( (E.state = 1 and E.isPart = 0) or E.ownerTrainClass!=null )");  // 状态为已发布
		courseFilterList.add("( E.isTemplate = 0 or E.isTemplate is null)");	 //过滤掉模板
		// 判断权限组
		String strFilterAdminCourse="";
		JSONObject ret =	CommonHelper.createAuthorityFilterByCode(TrainAuthorityCode._OTS_Training_Statistics_Report_MGR.toString(), this.trainWebServer.getMediator(), "e");
		if(!ret.containsKey(Authority.isaddmin))
		{
			strFilterAdminCourse=  ret.getString("cmd");
		}

		Map<String, Object> map=new HashMap<>();
		map.put("strFilterAdminCourse", strFilterAdminCourse);
		map.put("allData", request.getParameter("allData"));//解决新建的request中allData获取不到的问题
		ParameterRequestWrapper parameterRequestWrapper =new ParameterRequestWrapper(request, map);
		//request中map新增的参数无法获取到，需要创建obbj标识字符
		JSONObject obbj=new JSONObject();
		obbj.put("strFilterAdminCourse", strFilterAdminCourse);
		obbj.put("allData", request.getParameter("allData"));

		// 课程列排序
		String order = "";
		if (request.getParameter("sidx") != null && request.getParameter("sidx").toString().equals("courseName")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		List<Course> courseList = dao.findByHQL("from Course as E" + TableHelper.buildfilter(courseFilterList, true) + order, Course.class);

		// 遍历课程集合
		for (Course course : courseList) {
			List<CourseTaskBase> otsTrainList = course.getCourseTaskBaseList().stream().filter(
					task -> (task.getCourseTaskType() != null && task.getCourseTaskType().equals(CourseTaskType_enum.otstraintask))).collect(Collectors.toList());
			// 远程调用查询成绩
			if (otsTrainList != null && !otsTrainList.isEmpty()) {
				for (CourseTaskBase otsTrain : otsTrainList) {
					request.setAttribute("taskid", otsTrain.getId());
					this.courseServer.queryOTSTrainScoreDetailInner(parameterRequestWrapper, dataRowList, false,obbj.toJSONString());
				}
			}
		}
		 
		// 在这里转化，导出、分布、对比转化无法对jsonArray排序
		List<DataRow> dataRowList2 = new ArrayList<>();
 
		for (DataRow obj : dataRowList) {
			DataRow dataRow =new DataRow();
  			dataRow.setValue("answerid", obj.getValue("answerid"));
			dataRow.setValue("coursecode", obj.getValue("coursecode"));
			dataRow.setValue("coursename", obj.getValue("coursename"));
			dataRow.setValue("taskName", obj.getValue("taskName"));
			dataRow.setValue("start", obj.getValue("start"));
			dataRow.setValue("end", obj.getValue("end"));
			dataRow.setValue("name", obj.getValue("name"));
			dataRow.setValue("code", obj.getValue("code"));
			dataRow.setValue("stationNo", obj.getValue("stationNo"));
			dataRow.setValue("km", obj.getValue("km"));
			dataRow.setValue("project", obj.getValue("project"));
			dataRow.setValue("examno", obj.getValue("examno"));
			dataRow.setValue("totalScore", obj.getValue("totalScore"));
			dataRow.setValue("score", obj.getValue("score"));
			dataRow.setValue("pecent", obj.getValue("pecent"));
			dataRowList2.add(dataRow);
		}
		
		return dataRowList2;
	}
	
	/**
	 * OTS培训统计报表
	 * @param request
	 * @return
	 */
	public JSONObject otsTrainTaskReport(HttpServletRequest request) {
		
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		
		//解决分页的问题
		Map<String, Object> map=new HashMap<>();
		map.put("allData", "allData");//标志需要返回全部数据
		ParameterRequestWrapper parameterRequestWrapper =new ParameterRequestWrapper(request, map);
		
		List<DataRow> dataRowList = getOTSTrainTask(parameterRequestWrapper);
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int total = dataRowList.size();
		
		Comparator<DataRow> qDataComparator = null;
		// 任务列排序
		if (request.getParameter("sidx").toString().equals("taskname")) {
			qDataComparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1 = o1.getValue("taskname") != null ? (o1.getValue("taskname").toString()) : "";
					String t2 = o2.getValue("taskname") != null ? (o2.getValue("taskname").toString()) : "";
					return t1.compareTo(t2);
				}
			};
		}
		// 开始时间排序
		if (request.getParameter("sidx").toString().equals("start")) {
			qDataComparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1 = o1.getValue("start") != null ? o1.getValue("start").toString() : "";
					String t2 = o2.getValue("start") != null ? o2.getValue("start").toString() : "";
					return t1.compareTo(t2);
				}
			};
		}
		// 结束时间排序
		if (request.getParameter("sidx").toString().equals("end")) {
			qDataComparator = new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					String t1 = o1.getValue("end") != null ? o1.getValue("end").toString() : "";
					String t2 = o2.getValue("end") != null ? o2.getValue("end").toString() : "";
					return t1.compareTo(t2);
				}
			};
		}
		if (qDataComparator != null) {
			String sortType = request.getParameter("sord");
			if (sortType.equals("desc")) {
				qDataComparator = qDataComparator.reversed();  // 降序
			}
			dataRowList.sort(qDataComparator);  // 升序
		}
		
		// 分页
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < dataRowList.size(); i++) {
			DataRow dataRow = dataRowList.get(i);
			DataRow oRow = new DataRow();
			oRow.setValue("id", dataRow.getValue("answerid"));
			oRow.setValue("courseCode", dataRow.getValue("coursecode"));  // 课程编码
			oRow.setValue("courseName", dataRow.getValue("coursename"));
			oRow.setValue("taskName", dataRow.getValue("taskName"));
			oRow.setValue("start", sdf.format(Long.parseLong(dataRow.getValue("start").toString())));
			oRow.setValue("end", sdf.format(Long.parseLong(dataRow.getValue("end").toString())));
			oRow.setValue("name", dataRow.getValue("name"));
			oRow.setValue("code", dataRow.getValue("code"));
			oRow.setValue("stationNo", dataRow.getValue("stationNo"));
			oRow.setValue("km", dataRow.getValue("km"));
			oRow.setValue("project", dataRow.getValue("project"));
			oRow.setValue("examno", dataRow.getValue("examno"));
			oRow.setValue("totalScore", dataRow.getValue("totalScore"));
			oRow.setValue("score", dataRow.getValue("score"));
			oRow.setValue("pecent", dataRow.getValue("pecent"));
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	/**
	 * 导出OTS培训统计报表
	 * @param request
	 * @return
	 */
	public ResponseEntity<byte[]> exportOTSTrainTaskReport(HttpServletRequest request) {
		ResponseEntity<byte[]> response = null;
		List<List<Object>> list = new ArrayList<List<Object>>();
		
		
		//解决分页的问题
		Map<String, Object> map=new HashMap<>();
		map.put("allData", "allData");//标志需要返回全部数据
		ParameterRequestWrapper parameterRequestWrapper =new ParameterRequestWrapper(request, map);
		
		List<DataRow> dataRowList = getOTSTrainTask(parameterRequestWrapper);

		
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		
		for (int i = nStartIndex; i < nStartIndex + nRowsCount && i < dataRowList.size(); i++) {
			DataRow dataRow = dataRowList.get(i);
			
			List<Object> oRow = new ArrayList<Object>();
			oRow.add(dataRow.getValue("coursecode") != null ? dataRow.getValue("coursecode") : "");  // 编码
			oRow.add(dataRow.getValue("coursename") != null ? dataRow.getValue("coursename") : "");  // 课程名称
			oRow.add(dataRow.getValue("taskName") != null ? dataRow.getValue("taskName") : "");  // 任务名称
			oRow.add(dataRow.getValue("start") != null ? sdf.format(Long.parseLong(dataRow.getValue("start").toString())) : "");  // 考试开始时间
			oRow.add(dataRow.getValue("end") != null ? sdf.format(Long.parseLong(dataRow.getValue("end").toString())) : "");  // 考试结束时间
			oRow.add(dataRow.getValue("name") != null ? dataRow.getValue("name") : "");  // 姓名
			oRow.add(dataRow.getValue("code") != null ? dataRow.getValue("code") : "");  // 学号
			oRow.add(dataRow.getValue("stationNo") != null ? dataRow.getValue("stationNo") : "");  // 站号
			oRow.add(dataRow.getValue("km") != null ? dataRow.getValue("km") : "");  // 考试科目
			oRow.add(dataRow.getValue("project") != null ? dataRow.getValue("project") : "");  // 工程名
			oRow.add(dataRow.getValue("examno") != null ? dataRow.getValue("examno") : "");  // 场次
			oRow.add(dataRow.getValue("totalScore") != null ? dataRow.getValue("totalScore") : "");  // 总分
			oRow.add(dataRow.getValue("score") != null ? dataRow.getValue("score") : "");  // 成绩
			oRow.add(dataRow.getValue("pecent") != null ? dataRow.getValue("pecent") : "");  // 百分比成绩
			list.add(oRow);
		}
		
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath(
				"/trainWeb/template/otsTrainTask_report" + CommonHelper.getModuleFileLanguageType(request) + ".xlsx");  // 得到文件所在位置
		try {
			response = CommonHelper.exportFile(templatePath, list, LangHelper.getMessage("z_0520") + ".xlsx");
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return response;
	}
	
	/**
	 * OTS培训报表详情
	 * @param request
	 * @return
	 */
	public JSONObject queryOTSTrainStepDetail(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		if (StringUtils.isNotBlank(request.getParameter("answerid")) && dao.findById(request.getParameter("answerid"), CourseOTSTrainAnswer.class) != null) {
			CourseOTSTrainAnswer courseTaskAnswerBase = dao.findById(request.getParameter("answerid"), CourseOTSTrainAnswer.class);
			resultObj.put("data", JSONArray.parseArray(courseTaskAnswerBase.getDetailOperation()));
		}
		
		return resultObj;
	}
	
	/**
	 * 导出OTS培训报表详情
	 * @param request
	 * @return
	 */
	public ResponseEntity<byte[]> exportOTSTrainStepDetail(HttpServletRequest request) {
		ResponseEntity<byte[]> response = null;
		
		if (StringUtils.isNotBlank(request.getParameter("answerid")) && dao.findById(request.getParameter("answerid"), CourseOTSTrainAnswer.class) != null) {
			CourseOTSTrainAnswer courseTaskAnswerBase = dao.findById(request.getParameter("answerid"), CourseOTSTrainAnswer.class);
			JSONArray oArray = JSONArray.parseArray(courseTaskAnswerBase.getDetailOperation());  // 获取成绩步骤记录
			// 2:转化数据格式
			List<List<Object>> list = new ArrayList<List<Object>>();
			if(oArray != null) {
				JSONObject object = oArray.getJSONObject(0);
				JSONArray detailArray = object.getJSONArray("detail");
				if (detailArray != null && detailArray.size() > 0) {
					for (int dindex = 0; dindex < detailArray.size(); dindex++) {
						JSONObject detailObject = object.getJSONArray("detail").getJSONObject(dindex);
						this.trainWebServer.getMediator().getDataFromTrainNodeDetail(list, detailObject, "");
					}
				}
			}
			
			ServletContext servletContext = request.getServletContext();
			String templatePath = servletContext.getRealPath("/trainWeb/template/course_ots_score_details_export" + CommonHelper.getModuleFileLanguageType(request) + ".xlsx");  // 得到文件所在位置
			try {
				response = CommonHelper.exportFile(templatePath, list, "course_ots_score_details_export.xlsx");
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		
		return response;
	}
	
	/**
	 * 成绩分布——OTS培训统计报表
	 * @param request
	 * @return
	 */
	public JSONObject otsTrainReportDistribute(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		List<DataRow> dataRowList = getOTSTrainTask(request);
		List<String> list = new ArrayList<>();
		int[] rate = new int[4];
		for (DataRow dataRow : dataRowList) {
			double percent = Double.parseDouble(dataRow.getValue("pecent").toString());
			if (percent >= 0 && percent < 80) {
				rate[0]++;
			} else if (percent >= 80 && percent < 90) {
				rate[1]++;
			} else if (percent >= 90 && percent < 95) {
				rate[2]++;
			} else if (percent >= 95 && percent <= 100) {
				rate[3]++;
			}
		}
		int total = dataRowList.size();
		for (int i = 0; i < 4; i++) {
			double num = total != 0 ? (double) rate[i] / total : 0;
			BigDecimal bigDecimal = new BigDecimal(num * 100).setScale(1, BigDecimal.ROUND_HALF_UP);
			list.add(bigDecimal.toString());
		}
		resultObj.put("total", total);
		resultObj.put("data", list);
		
		return resultObj;
	}
	
	/**
	 * 历史成绩对比——OTS培训统计报表
	 * @param request
	 * @return
	 * @throws ParseException 
	 */
	public JSONObject otsTrainReportComparison(HttpServletRequest request) throws ParseException {
		JSONObject resultObj = new JSONObject();
		
		List<DataRow> dataRowList = getOTSTrainTask(request);
		JSONArray dataArr = new JSONArray();
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		for (int i = 0; i < dataRowList.size(); i++) {
			DataRow dataRow = dataRowList.get(i);
			String date = simpleDateFormat.format(Long.parseLong(dataRow.getValue("start").toString()));
			if (i == 0) {  // 第一条数据
				JSONObject obj = new JSONObject();
				JSONArray scores = new JSONArray();
				scores.add(dataRow.getValue("score"));
				obj.put("date", simpleDateFormat.format(Long.parseLong(dataRow.getValue("start").toString())));
				obj.put("scores", scores);
				dataArr.add(obj);
			} else {
				// 不是第一条数据，遍历现有的dataArr
				boolean flag = false;
				for (int j = 0; j < dataArr.size(); j++) {
					JSONObject tempObj = dataArr.getJSONObject(j);
					if (CommonHelper.comparamIsSameDay(simpleDateFormat.parse(date), tempObj.getDate("date"))) {  // 当前数据和dataArr中现有数据的date相同，是同一日期
						flag = true;
						tempObj.getJSONArray("scores").add(dataRow.getValue("score"));
						break;
					}
				}
				if (!flag) {  // 当前数据和dataArr中现有数据的date不同，不是同一日期
					JSONObject obj = new JSONObject();
					JSONArray scores = new JSONArray();
					scores.add(dataRow.getValue("score"));
					obj.put("date", date);
					obj.put("scores", scores);
					dataArr.add(obj);
				}
			}
		}
		// dataArr按照date排序
		dataArr.sort(Comparator.comparing(obj -> ((JSONObject) obj).getString("date")));
		List<String> labels = new ArrayList<>();
		JSONArray scoreList = new JSONArray();
		for (int i = 0; i < dataArr.size(); i++) {
			JSONObject obj = dataArr.getJSONObject(i);
			labels.add(obj.getString("date"));
			JSONObject scoreObj = new JSONObject();
			List<Double> scores = new ArrayList<>();
			JSONArray tempScores = obj.getJSONArray("scores");
			for (int j = 0; j < tempScores.size(); j++) {
				String score = tempScores.getString(j);
				scores.add(Double.parseDouble(score));
			}
			DoubleSummaryStatistics dss = scores.stream().mapToDouble(x -> x).summaryStatistics();
			scoreObj.put("max", dss.getMax());
			scoreObj.put("min", dss.getMin());
			scoreObj.put("average", new BigDecimal(dss.getAverage()).setScale(2, BigDecimal.ROUND_HALF_UP));
			scoreObj.put("time", obj.getString("date"));
			scoreList.add(scoreObj);
		}
		resultObj.put("labels", labels);
		resultObj.put("scoreList", scoreList);
		
		return resultObj;
	}

	/**
	 * 数据中心——培训总览
	 * @return
	 */
	public JSONObject trainingOverview() {
		String key = "DataCenter_trainingOverview";
		JSONObject resultObj = JSONObject.parseObject(redisStringUtil.get(key));
		if (resultObj == null) {
			resultObj = new JSONObject();
			int employeeNum = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from Employee as E where (E.deleted = 0 or E.deleted is null) and E.class = Employee").toString());
			List<Course> courseList = dao.findByHQL("from Course as E where E.isPart = 0 and (E.isTemplate is null or E.isTemplate = 0)", Course.class);
			int courseNum = courseList.size();
			List<Examination> examinationList = dao.findByHQL(
					"from Examination as E where E.isPart = 0 and E.parent is null and (E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1)", Examination.class);
			int examinationNum = examinationList.size();
			resultObj.put("employeeNum", employeeNum >= 1 ? employeeNum - 1 : employeeNum);
			resultObj.put("courseNum", courseNum);
			resultObj.put("examinationNum", examinationNum);
			Float currentCourseHour = 0f;
			Float lastCourseHour = 0f;
			// 获取当前年份
			// 使用EXTRACT函数
			Calendar calendar = Calendar.getInstance();
			int currentYear = calendar.get(Calendar.YEAR);
			int lastYear = currentYear - 1;
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy");
			for (Course course : courseList) {
				int year = Integer.parseInt(simpleDateFormat.format(course.getCreateTime()));
				if (year == currentYear) {
					currentCourseHour += course.getCourseHour();
				} else if (year == lastYear) {
					lastCourseHour += course.getCourseHour();
				}
			}
			resultObj.put("currentCourseHour", currentCourseHour != 0 ? df.format(currentCourseHour) : "0.00");    // 年总课时
			Float subCourseHour = currentCourseHour - lastCourseHour;
			resultObj.put("courseHourChange", lastCourseHour != 0 ? df.format(subCourseHour / lastCourseHour * 100) : "0.00");
			int completeExamNum = 0;
			for (Examination examination : examinationList) {
				int year = Integer.parseInt(simpleDateFormat.format(examination.getCreateDate()));
				if (year == currentYear) {
					completeExamNum += examination.getPassNumber(dao);
				}
			}
			resultObj.put("completeExamNum", completeExamNum);
			redisStringUtil.set(key, resultObj.toJSONString(), RedisUtilBase.ONE_MONTH);
		}

		return resultObj;
	}

	/**
	 * 数据中心——使用情况
	 * @return
	 */
	public JSONObject usage() {
		JSONObject resultObj = new JSONObject();

		// 在线人数
		String sessionManageKey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "sessionManage");
		SetOperations<String, String> setOperations = redisSetUtil.getRedisTemplate().opsForSet();
		Set<String> set = setOperations.members(sessionManageKey);
//		int lastIndex = key.lastIndexOf("_");    // 最后一个下划线的位置
//		int secondLastIndex = key.lastIndexOf("_", lastIndex - 1);    // 倒数第二个下划线的位置
//		String employeeId = key.substring(secondLastIndex + 1, lastIndex);
		resultObj.put("onlineNum", set != null ? set.size() : 0);
		// 周活跃用户
		int currentWeekActiveNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from ActiveEmployee where EXTRACT(WEEKDAY FROM loginTime) = EXTRACT(WEEKDAY FROM CURRENT_DATE)").toString());
		resultObj.put("weekActiveNum", currentWeekActiveNum);
		int lastWeekActiveNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from ActiveEmployee where EXTRACT(WEEKDAY FROM loginTime) = EXTRACT(WEEKDAY FROM CURRENT_DATE) - 1").toString());
		resultObj.put("weekActiveChange", lastWeekActiveNum != 0 ? df.format((double) (currentWeekActiveNum - lastWeekActiveNum) / lastWeekActiveNum * 100) : "0.00");
		// 月活跃用户
		int currentMonthActiveNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from ActiveEmployee where EXTRACT(YEAR FROM loginTime) = EXTRACT(YEAR FROM CURRENT_DATE)" +
						"and EXTRACT(MONTH FROM loginTime) = EXTRACT(MONTH FROM CURRENT_DATE)").toString());
		resultObj.put("monthActiveNum", currentMonthActiveNum);
		// TODO——当前月是一月
		int lastMonthActiveNum = Integer.parseInt(dao.findCountByHQL(
				"select count(*) from ActiveEmployee where EXTRACT(YEAR FROM loginTime) = EXTRACT(YEAR FROM CURRENT_DATE)" +
						"and EXTRACT(MONTH FROM loginTime) = EXTRACT(MONTH FROM CURRENT_DATE) - 1").toString());
		resultObj.put("monthActiveChange", lastMonthActiveNum != 0 ? df.format((double) (currentMonthActiveNum - lastMonthActiveNum) / lastMonthActiveNum * 100) : "0.00");

		return resultObj;
	}

	/**
	 * 数据中心——部门学时汇总统计
	 * @return
	 */
	public JSONObject depHourSummaryStatistics() {
		JSONObject resultObj = new JSONObject();

		JSONArray dataArray = new JSONArray();
		List<Department> departmentList = dao.findByHQL("from Department as D where (D.deleted is null or D.deleted = 0)", Department.class);
		// 本月登录的人都查出来
		List<ActiveEmployee> activeEmployeeList = dao.findByHQL("from ActiveEmployee where EXTRACT(YEAR FROM loginTime) = EXTRACT(YEAR FROM CURRENT_DATE) " +
				"and EXTRACT(MONTH FROM loginTime) = EXTRACT(MONTH FROM CURRENT_DATE)", ActiveEmployee.class);
		Set<String> activeIdSet = new HashSet<>();
		for (ActiveEmployee activeEmployee : activeEmployeeList) {
			activeIdSet.add(activeEmployee.getEmployee().getId());
		}
		for (Department department : departmentList) {
			// 只遍历叶子节点部门
			if (!department.getChildrenList().isEmpty()) {
				continue;
			}
			JSONObject data = new JSONObject();
			data.put("id", department.getId());
			data.put("name", department.getName());
			List<Employee> employeeList = department.getEmployeeList(true);
			data.put("userNum", employeeList.size());
			long useTime = 0;
			int monthActiveNum = 0;
			for (Employee employee : employeeList) {
				List<Object> memberReportItemList = dao.findByHQL(
						"select sum(Q.useTime) from MemberReportItem as Q where Q.employee.id = \'" + employee.getId() + "\'", Object.class);
				for (int j = 0; j < memberReportItemList.size(); j++) {
					Object memberReportItem = memberReportItemList.get(j);
					if (memberReportItem != null) {
						useTime += (Long) memberReportItem;
					}
				}
				if (activeIdSet.contains(employee.getId())) {
					monthActiveNum++;
				}
			}
			data.put("totalUseTime", df.format((double) useTime / 3600));
			data.put("averageUseTime", !employeeList.isEmpty() ? df.format((double) useTime / 3600 / employeeList.size()) : "0.00");
			data.put("monthActiveNum", monthActiveNum);
			dataArray.add(data);
		}
		resultObj.put("data", dataArray.toJSONString());

		return resultObj;
	}

	public JSONObject courseLearningInfo(Session session, BaseDaoNoGenericsImp dao, List<Course> courseList) {
		JSONObject jsonObject = new JSONObject();
		int joinNum = 0;
		int learnNum = 0;
		double completeRate = 0;
		long useTime = 0;
		jsonObject.put("courseNum", courseList.size());
		for (Course course : courseList) {
			JSONObject learningInfo = course.getEmpLearnInfo(session, dao);
			joinNum += learningInfo.getIntValue("innumber");
			learnNum += course.getCourseReportItem() != null ? course.getCourseReportItem().getLearnNumber() : 0;
			int completeNum = learningInfo.getIntValue("finishNumber");
			completeRate += learningInfo.getIntValue("innumber") != 0 ? (double) completeNum / learningInfo.getIntValue("innumber") : 0;
			useTime += course.getCourseReportItem() != null ? course.getCourseReportItem().getUseTime() : 0;
		}
		jsonObject.put("joinNum", joinNum);
		jsonObject.put("completeRate", !courseList.isEmpty() ? df.format(completeRate / courseList.size()) : "0.00");
		jsonObject.put("avgLearnTime", learnNum != 0 ? df.format(useTime / learnNum) : 0);

		return jsonObject;
	}

	/**
	 * 数据中心——课程学习报表
	 * @return
	 */
	public JSONObject courseLearningReport() {
		JSONObject resultObj = new JSONObject();

		Session session = dao.getSession();
		List<Course> currentMonthCourseList = dao.findByHQL(
				"from Course as E where E.isPart = 0 and (E.isTemplate is null or E.isTemplate = 0) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE)", Course.class);
		JSONObject currentMonthObj = courseLearningInfo(session, dao, currentMonthCourseList);
		resultObj.put("currentMonth", currentMonthObj);
		// TODO——当前月是一月
		List<Course> lastMonthCourseList = dao.findByHQL(
				"from Course as E where E.isPart = 0 and (E.isTemplate is null or E.isTemplate = 0) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE) - 1", Course.class);
		JSONObject lastMonthObj = courseLearningInfo(session, dao, lastMonthCourseList);
		resultObj.put("lastMonth", lastMonthObj);
		// TODO——当前月是二月
		List<Course> monthBeforeLastCourseList = dao.findByHQL(
				"from Course as E where E.isPart = 0 and (E.isTemplate is null or E.isTemplate = 0) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE) - 2", Course.class);
		JSONObject monthBeforeLastObj = courseLearningInfo(session, dao, monthBeforeLastCourseList);
		resultObj.put("monthBeforeLast", monthBeforeLastObj);

		return resultObj;
	}

	public JSONObject examinationScoreInfo(BaseDaoNoGenericsImp dao, List<Examination> examinationList) {
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("examinationNum", examinationList.size());
		int joinNum = 0;
		double participateRate = 0;
		double passRate = 0;
		double averageScore = 0;
		for (Examination examination : examinationList) {
			List<Employee> employeeList = examination.getEmployeeMemberList(dao, true);
			joinNum += employeeList.size();
			participateRate += !employeeList.isEmpty() ? (double) examination.getExaminationNumber(dao) / examination.getEmployeeMemberList(dao, true).size() : 0;
			passRate += examination.getPssRate_Employee(employeeList);
			averageScore += examination.getAvgScore_Employee(employeeList);
		}
		jsonObject.put("joinNum", joinNum);
		jsonObject.put("participateRate", !examinationList.isEmpty() ? df.format(participateRate / examinationList.size()) : "0.00");
		jsonObject.put("passRate", !examinationList.isEmpty() ? df.format(passRate / examinationList.size()) : "0.00");
		jsonObject.put("averageScore", !examinationList.isEmpty() ? df.format(averageScore / examinationList.size()) : "0.00");

		return jsonObject;
	}

	/**
	 * 数据中心——考试成绩报表
	 * @return
	 */
	public JSONObject examinationScoreReport() {
		JSONObject resultObj = new JSONObject();

		List<Examination> currentMonthExamList = dao.findByHQL(
				"from Examination as E where E.isPart = 0 and E.parent is null and (E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE)", Examination.class);
		JSONObject currentMonthObj = examinationScoreInfo(dao, currentMonthExamList);
		resultObj.put("currentMonth", currentMonthObj);
		List<Examination> lastMonthExamList = dao.findByHQL(
				"from Examination as E where E.isPart = 0 and E.parent is null and (E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE) - 1", Examination.class);
		JSONObject lastMonthObj = examinationScoreInfo(dao, lastMonthExamList);
		resultObj.put("lastMonth", lastMonthObj);
		List<Examination> monthBeforeLastExamList = dao.findByHQL(
				"from Examination as E where E.isPart = 0 and E.parent is null and (E.isEasyTrainBasic is null or E.isEasyTrainBasic = 1) " +
						"and EXTRACT(YEAR FROM E.startTimeTamp) = EXTRACT(YEAR FROM CURRENT_DATE) and EXTRACT(MONTH FROM E.startTimeTamp) = EXTRACT(MONTH FROM CURRENT_DATE) - 2", Examination.class);
		JSONObject monthBeforeLastObj = examinationScoreInfo(dao, monthBeforeLastExamList);
		resultObj.put("monthBeforeLast", monthBeforeLastObj);

		return resultObj;
	}

	/**
	 * 数据中心——学习排行
	 * @return
	 */
	public JSONObject learningRank() {
		String key = "DataCenter_LearningRank";
		JSONObject resultObj = JSONObject.parseObject(redisStringUtil.get(key));
		if (resultObj == null) {
			resultObj = new JSONObject();
			JSONArray dataArray = new JSONArray();
			List<String> filterList = new ArrayList<>();
			filterList.add("(Q.employee.deleted is null or Q.employee.deleted = 0)");
//		JSONObject authorityFilter = CommonHelper.createAuthorityFilterByCode(
//				TrainAuthorityCode._Train_TrainRecords_REPORT_MGR.toString(), observer, "Q.employee");
//		if (!authorityFilter.containsKey(Authority.isaddmin)) {
//			if (authorityFilter.get("cmd") != null) {
//				filterList.add(authorityFilter.getString("cmd"));
//			}
//		}
			List<Object[]> memberReportItems = dao.findByHQL(
					"select sum(Q.useTime), sum(Q.point), sum(Q.course.score), Q.employee.name, Q.employee.id, sum(Q.offTime) from MemberReportItem as Q "
							+ TableHelper.buildfilter(filterList, true)
							+ " group by Q.employee.id, Q.employee.name", Object[].class);
//		Long count = Long.parseLong(dao.findCountByHQL(
//				"select count(distinct Q.employee.id) from MemberReportItem as Q "
//						+ TableHelper.buildfilter(filterList, true)).toString());
			SystemSetting systemSetting = dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
			for (int i = 0; i < memberReportItems.size(); i++) {
				Object[] memberReportItem = memberReportItems.get(i);
				JSONObject data = new JSONObject();
				String employeeId = memberReportItem[4].toString();
				Employee employee = dao.findById(employeeId, Employee.class);
				if (employee.getClass().equals(Visitor.class)) {    // 访客
					data.put("socialCode", employee.getDepartment().getCompanyCertCode());
					data.put("trade", employee.getDepartment().getCompanyType());
				} else {
					data.put("socialCode", systemSetting.getSocyCode());
					data.put("trade", systemSetting.getWorkType());
				}
				data.put("detail", employee.getDetailMessage());
				// 线上培训用时
				data.put("ontime", memberReportItem[0] != null && memberReportItem[5] != null && Double.parseDouble(memberReportItem[0].toString()) - Double.parseDouble(memberReportItem[5].toString()) >= 0 ?
						df.format((Double.parseDouble(memberReportItem[0].toString()) - Double.parseDouble(memberReportItem[5].toString())) / 3600) : 0);
				// 线下培训用时
				data.put("offtime", memberReportItem[5] != null ?
						df.format(Double.parseDouble(memberReportItem[5].toString()) / 3600) : 0);
				data.put("id", memberReportItem[4]);
				data.put("name", memberReportItem[3]);
				data.put("totalScore", CommonHelper.roundNoOf((Double) memberReportItem[2], 1));
				data.put("summaryScore", CommonHelper.roundNoOf((Double) memberReportItem[1], 1));
				data.put("summaryUseTime", memberReportItem[0] != null && Double.parseDouble(memberReportItem[0].toString()) >= 0 ?
						df.format(Double.parseDouble(memberReportItem[0].toString()) / 3600) : 0);
				dataArray.add(data);
			}
			// 排序
			JSONObject learningRankWeight = GlobalInfo.getLearningRankWeight();
			Comparator<Object> comparator = new Comparator<Object>() {
				@Override
				public int compare(Object o1, Object o2) {
					JSONObject jsonObject1 = (JSONObject) o1;
					JSONObject jsonObject2 = (JSONObject) o2;
					Double o1Score = jsonObject1.getDouble("totalScore");
					Double o2Score = jsonObject2.getDouble("totalScore");
					Double o1Time = jsonObject1.getString("summaryUseTime").isEmpty() ? 0 : jsonObject1.getDouble("summaryUseTime");
					Double o2Time = jsonObject2.getString("summaryUseTime").isEmpty() ? 0 : jsonObject2.getDouble("summaryUseTime");
					Double value1 = o1Score * learningRankWeight.getDouble("score") + o1Time * learningRankWeight.getDouble("useTime");
					Double value2 = o2Score * learningRankWeight.getDouble("score") + o2Time * learningRankWeight.getDouble("useTime");
					return value1.compareTo(value2);
				}
			};
			dataArray.sort(comparator.reversed());    // 降序
			int num = Math.min(dataArray.size(), 10);
			JSONArray dataTable = new JSONArray();
			for (int i = 0; i < num; i++) {
				dataTable.add(dataArray.getJSONObject(i));
			}
			resultObj.put("data", dataTable);
			redisStringUtil.set(key, resultObj.toJSONString(), RedisUtilBase.ONE_MONTH);
		}

		return resultObj;
	}

	/**
	 * 数据中心——培训评估报表
	 * @return
	 */
	public JSONObject trainCommentReport() {
		JSONObject resultObj = new JSONObject();

		// 班级
		JSONArray trainClassArray = new JSONArray();
		List<String> trainClassFilterList = new ArrayList<>();
		trainClassFilterList.add("E.state = 1");    // 已发布
		trainClassFilterList.add("(E.isClose = 0 or E.isClose is null)");    // 未结案
		trainClassFilterList.add("(E.isApply is null or E.isApply = 0)");    // 不在申请状态
		List<TrainClass> trainClassList = dao.findByHQL("from TrainClass as E " + TableHelper.buildfilter(trainClassFilterList, true), TrainClass.class);
		for (TrainClass trainClass : trainClassList) {
			JSONObject trainClassObj = new JSONObject();
			trainClassObj.put("id", trainClass.getId());
			trainClassObj.put("type", LangHelper.getMessage("3000_78"));    // 班级
			trainClassObj.put("code", trainClass.getCode());
			trainClassObj.put("name", trainClass.getName());
			trainClassObj.put("source", LangHelper.getMessage("3000_78"));
			List<TrainClassOverallComment> trainClassCommentList = trainClass.getClassOverallCommentSet() != null ?
                    new ArrayList<>(trainClass.getClassOverallCommentSet()) : new ArrayList<>();
			// 计算综合评分
			double sum = 0;
			double base = 0;
			double avg = 0;
			for (TrainClassOverallComment trainClassComment : trainClassCommentList) {
				JSONObject jsonObject = new JSONObject();
				trainClassComment.getJsonData(jsonObject);
				sum += jsonObject.get("avgOverSum") != null ? jsonObject.getDoubleValue("avgOverSum") : 0;
				base = jsonObject.get("avgOverBase") != null? jsonObject.getDoubleValue("avgOverBase") : trainClassCommentList.size();
			}
			avg = !trainClassCommentList.isEmpty() ? sum / (base * trainClassCommentList.size()) : 0;
			trainClassObj.put("overRate", Double.parseDouble(String.format("%.1f", avg)));
			trainClassArray.add(trainClassObj);
		}
		// 课程
		JSONArray courseArray = new JSONArray();
		List<String> courseFilterList = new ArrayList<>();
		courseFilterList.add("E.state = 1");    // 已发布
		courseFilterList.add("(E.isClose is null or E.isClose = 0)");    // 未结案
		courseFilterList.add("(E.isTemplate is null or E.isTemplate = 0)");    // 非模板
		List<Course> courseList = dao.findByHQL("from Course as E " + TableHelper.buildfilter(courseFilterList, true), Course.class);
		for (Course course : courseList) {
			JSONObject courseObj = new JSONObject();
			courseObj.put("id", course.getId());
			courseObj.put("type", LangHelper.getMessage("4000_30"));    // 课程
			courseObj.put("code", course.getCode());
			courseObj.put("name", course.getName());
			courseObj.put("source", course.isPart() ? LangHelper.getMessage("3000_78") : LangHelper.getMessage("4000_30"));
			List<CourseOverallComment> courseCommentList = course.getCourseOverallCommentSet() != null ?
					new ArrayList<>(course.getCourseOverallCommentSet()) : new ArrayList<>();
			// 计算综合评分
			double sum = 0;
			double avg = 0;
			for (CourseOverallComment courseComment : courseCommentList) {
				JSONObject jsonObject = new JSONObject();
				courseComment.getJsonData(jsonObject);
				sum += jsonObject.get("avgOverRate") != null ? jsonObject.getDoubleValue("avgOverRate") : 0;
			}
			avg = !courseCommentList.isEmpty() ? sum / courseCommentList.size() : 0;
			courseObj.put("overRate", Double.parseDouble(String.format("%.1f", avg)));
			courseArray.add(courseObj);
		}
		// 讲师
		JSONArray lecturerArray = new JSONArray();
		List<Lecturer> lecturerList = dao.findByHQL("from Lecturer", Lecturer.class);
		for (Lecturer lecturer : lecturerList) {
			JSONObject lecturerObj = new JSONObject();
			lecturerObj.put("id", lecturer.getId());
			lecturerObj.put("type", LangHelper.getMessage("auto_1659"));    // 讲师
			lecturerObj.put("code", lecturer.getWorkCode());
			lecturerObj.put("name", lecturer.getName());
			lecturerObj.put("source", LangHelper.getMessage("4000_30"));
			List<CourseTeachingComment> lecturerCommentList = lecturer.getCourseTeachingComment() != null ?
					new ArrayList<>(lecturer.getCourseTeachingComment()) : new ArrayList<>();
			// 计算综合评分
			double sum = 0;
			double base = 0;
			double avg = 0;
			for (CourseTeachingComment lecturerComment : lecturerCommentList) {
				JSONObject jsonObject = new JSONObject();
				lecturerComment.getJsonData(jsonObject);
				sum += jsonObject.get("avgTeacherRateSum") != null ? jsonObject.getDoubleValue("avgTeacherRateSum") : 0;
				base = jsonObject.get("avgTeacherRateBase") != null ? jsonObject.getDoubleValue("avgTeacherRateBase") : lecturerCommentList.size();
			}
			avg = !lecturerCommentList.isEmpty() ? sum / (base * lecturerCommentList.size()) : 0;
			lecturerObj.put("overRate", Double.parseDouble(String.format("%.1f", avg)));
			lecturerArray.add(lecturerObj);
		}
		// 按综合评分降序排列
		Comparator<Object> comparator = new Comparator<Object>() {
			@Override
			public int compare(Object o1, Object o2) {
				return ((JSONObject) o1).getDouble("overRate").compareTo(((JSONObject) o2).getDouble("overRate"));
			}
		};
		trainClassArray.sort(comparator.reversed());
		courseArray.sort(comparator.reversed());
		lecturerArray.sort(comparator.reversed());

		JSONArray trainClassTable = new JSONArray();
		int trainClassNum = Math.min(trainClassArray.size(), 10);
		for (int i = 0; i < trainClassNum; i++) {
			trainClassTable.add(trainClassArray.getJSONObject(i));
		}
		resultObj.put("trainClass", trainClassTable);
		JSONArray courseTable = new JSONArray();
		int courseNum = Math.min(courseArray.size(), 10);
		for (int i = 0; i < courseNum; i++) {
			courseTable.add(courseArray.getJSONObject(i));
		}
		resultObj.put("course", courseTable);
		JSONArray lecturerTable = new JSONArray();
		int lecturerNum = Math.min(lecturerArray.size(), 10);
		for (int i = 0; i < lecturerNum; i++) {
			lecturerTable.add(lecturerArray.getJSONObject(i));
		}
		resultObj.put("lecturer", lecturerTable);

		return resultObj;
	}

	/**
	 * 数据中心——题目知识点分布
	 * @return
	 */
	public JSONObject questionTagDistribution() {
		String key = "DataCenter_questionTagDistribution";
		JSONObject resultObj = JSONObject.parseObject(redisStringUtil.get(key));
		if (resultObj == null) {
			resultObj = new JSONObject();
			List<Question> questionList = dao.findByHQL("from Question as Q where Q.cloneSourceId is null or Q.cloneSourceId = ''", Question.class);
			JSONArray data = new JSONArray();
			if (!questionList.isEmpty()) {
				Map<String, Integer> tagMap = new HashMap<>();
				for (Question question : questionList) {
					if (StringUtils.isNotBlank(question.getTagsText())) {
						String tagsText = question.getTagsText();
						String[] tags = tagsText.split(",");
						for (String tag : tags) {
							if (tagMap.containsKey(tag)) {
								int num = tagMap.get(tag);
								tagMap.put(tag, num + 1);
							} else {
								tagMap.put(tag, 1);
							}
						}
					}
				}
				for (String tag : tagMap.keySet()) {
					JSONObject jsonObject = new JSONObject();
					jsonObject.put("tag", tag);
					jsonObject.put("num", tagMap.get(tag));
					// CommonHelper.roundNoOf((double) (tagMap.get(key) / questionList.size() * 100), 2)
					jsonObject.put("rate", df.format((double) tagMap.get(tag) / questionList.size() * 100));
					data.add(jsonObject);
				}
			}
			resultObj.put("data", data);
			redisStringUtil.set(key, resultObj.toJSONString(), RedisUtilBase.ONE_MONTH);
		}

		return resultObj;
	}

	/**
	 * 数据中心——人才分布
	 * @return
	 */
	public JSONObject talentDistribution() {
		JSONObject resultObj = new JSONObject();

		Session session = dao.getSession();
		List<TechTalentPlanMember> memberList = dao.findByHQL(session,
				"from TechTalentPlanMember as E where E.owner.isDeleted is null or E.owner.isDeleted = 0", TechTalentPlanMember.class);
		Map<String, Integer> map = new HashMap<>();
		Set<Employee> employeeSet = new HashSet<>();    // 全部人才集合
		for (TechTalentPlanMember member : memberList) {
			TechTalentPlan techTalentPlan = member.getOwner();
			String typeName = techTalentPlan.getName();
			for (Employee employee : member.getEmployeeList()) {
				// 是否获得人才库证书
				if (!techTalentPlan.isAcquireCert(employee, session)) {
					continue;
				}
				if (map.containsKey(typeName)) {
					int num = map.get(typeName);
					map.put(typeName, num + 1);
				} else {
					map.put(typeName, 1);
				}
				employeeSet.add(employee);
			}
		}
		JSONArray data = new JSONArray();
		for (String key : map.keySet()) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("typeName", key);
			jsonObject.put("num", map.get(key));
			jsonObject.put("rate", !employeeSet.isEmpty() ? df.format((double) map.get(key) / employeeSet.size() * 100) : "0.00");
			data.add(jsonObject);
		}
		resultObj.put("data", data);

		return resultObj;
	}
	
	//查询学习履历记录中的学习对象（课程、考试、问卷）
	public Integer getTrainContentInTrainHistoryCollection(HttpServletRequest request,JSONArray dataObj){

		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);//需要的数量
		nStartIndex = TableHelper.parseStartIndex(request );
		
		int nCount=0;//分页计数
		//过滤条件
		JSONObject filterObj=new JSONObject();
		
		//是否查询个人记录
		Boolean isSelf=Boolean.parseBoolean(request.getParameter("self"));
		//type 1：考试，0：课程
		String type=request.getParameter("type");
		//培训对象的名称
		String name=request.getParameter("tname");		
		String code=request.getParameter("code");		

		//来源类型，-1:全部，0:课程，1:考试，2:问卷，3:学习项目，4:技能培训，5:班级，6:竞赛，
		String sourceType=request.getParameter("sourceType");

		filterObj.put("name",name);
		filterObj.put("code",code);
		filterObj.put("sourceType",sourceType);
		
		if(isSelf) {
			filterObj.put("self",isSelf);
			filterObj.put("userid", GlobalInfo.getUserInfo());
		} 
		
		int typeInt =Integer.parseInt(type);
		if(type.equals("0")) {
			typeInt = 0;
		}else {
			typeInt = 1;
		}
		
		List<TrainBasic> historyAllItems = trainBasicDao.getTrainBasicWithMistakeAnswer(filterObj, typeInt, nStartIndex, nRowsCount);
		nCount =  trainBasicDao.getTrainBasicWithMistakeAnswerCount(filterObj, typeInt);
		
		List<TrainBasic> historyItems = new ArrayList<TrainBasic>();

		for(int i  = 0 ; i < historyAllItems.size() ; i++ ) {
			historyItems.add(historyAllItems.get(i));
		}
		
		for (TrainBasic trainBasic : historyItems) {
			JSONObject oRow = new JSONObject();
			trainBasic.getJSONRowStr(oRow);
			dataObj.add(oRow);
		}
		return nCount;
	}
	
	
}
