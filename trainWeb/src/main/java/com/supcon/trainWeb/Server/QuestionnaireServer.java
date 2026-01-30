package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.AnswerDao;
import com.supcon.trainWeb.Dao.QuestionDao;
import com.supcon.trainWeb.Dao.QuestionnaireDao;
import com.supcon.trainWeb.Dao.QuestionnaireMemberDao;
import com.supcon.trainWeb.Dao.StudyGroupMemberDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMemberAnswer;
import com.supcon.trainWeb.Entity.CourseTaskAnswerBase;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskQuestionnaireAnswer;
import com.supcon.trainWeb.Entity.ESQuestionnaire;
import com.supcon.trainWeb.Entity.EssayQuestion;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.MultSelectQuestion;
import com.supcon.trainWeb.Entity.PersonalSuggestion;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.QuestionBlock;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.Questionnaire.State;
import com.supcon.trainWeb.Entity.QuestionnaireMember;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.SelectItem;
import com.supcon.trainWeb.Entity.SingleSelectQuestion;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainRecord;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.CourseTaskType_enum;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class QuestionnaireServer {

	@Autowired
	public QuestionDao questionDao;
	@Autowired
	public QuestionnaireDao questionnaireDao;
	@Autowired
	private	QuestionnaireMemberDao questionnaireMemberDao;
	@Autowired
	private	StudyGroupMemberDao studyGroupMemberDao;
	@Autowired
	public	EmployeeDao employeeDao;

	@Autowired
	public	DepartmentDao departmentDao;
	
	@Autowired
	public	AnswerDao answerDao;
	
	@Autowired
	private TrainWebServer trainWebServer;
	@Autowired
	private RestHighLevelClient restHighLevelClient;
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addorEditQuestionBlock(HttpServletRequest request) {
		// TODO Auto-generated method stub

		QuestionBlock oBlock = null;//

		if(request.getParameter("id") == null)
		{
			oBlock = new QuestionBlock();
		}
		else
		{
			oBlock = (QuestionBlock)questionDao.findById(request.getParameter("id"));
		}
		oBlock.setTitle(request.getParameter("name"));
		if(request.getParameter("id") == null)
		{
			if(request.getParameter("type") != null && request.getParameter("type").equals("forCourse"))
			{
				Course course = dao.findById(request.getParameter("owner"), Course.class);
				
				course.getQuestionnaireQuestionList().add(oBlock);
				
				
			}
			else
			{
			
				Questionnaire questionnaire = questionnaireDao.findById(request.getParameter("owner"));
				questionnaire.getQuestionList().add(oBlock);
			}
		}
		
		if(request.getParameter("id") == null)
		{ 
		 
			questionDao.save(oBlock);
		}
		else
		{
			questionDao.update(oBlock);
		}
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryQuestionnaire_question(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
	 
		List<Question> questinList = null;
		if(request.getParameter("type") != null && request.getParameter("type").equals("forCourseNaire"))
		{
		 
			questinList = dao.findById(request.getParameter("id"), Course.class).getQuestionnaireQuestionList();
			
		}
		else
		{
			questinList = questionnaireDao.findById(request.getParameter("id")).getQuestionList();
			
		}
	 
		
		String qtype=request.getParameter("filter");
		String qTitle=request.getParameter("name");
		String code=request.getParameter("code");
		String questiondesc=request.getParameter("questiondesc");
		String questiontypeid=request.getParameter("questiontypeid");
		//条件过滤
		
		if(questiondesc != null && !questiondesc.isEmpty())
		{
			questinList=questinList.stream().filter(q-> q.getQuestionDesc().contains(questiondesc)).collect(Collectors.toList());
		}
		
		
		if(qtype!=null && !qtype.equals("-1") && !qtype.isEmpty()) {
			questinList=questinList.stream().filter(q-> q.getClass().toString().contains(qtype)).collect(Collectors.toList());
		}
		
		if(qTitle != null && !qTitle.isEmpty())
		{
			questinList=questinList.stream().filter(q-> q.getTitleforseach().contains(qTitle)).collect(Collectors.toList());
		}
		
		if(code != null && !code.isEmpty())
		{
			questinList=questinList.stream().filter(q-> q.getCode().contains(code)).collect(Collectors.toList());
		}		
		
		if(questiontypeid != null && !questiontypeid.isEmpty())
		{
			questinList=questinList.stream().filter(q-> q.getQuestionCommType() != null &&q.getQuestionCommType().getId().equals(questiontypeid)).collect(Collectors.toList());
		}	
		
		nTotalCount =  questinList.size();
		
		//排序
		Comparator<Question> qComparator=null;
		if(request.getParameter("sidx").toString().equals("title"))
		{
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
		}else if(request.getParameter("sidx").toString().equals("name"))
		{
			Function<Question, String> function=Question::getTitleforseach;
			qComparator=Comparator.comparing(function);
		}

		String sortType=request.getParameter("sord");
		if(qComparator!=null) {
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}
			questinList.sort(qComparator);// 按照标题升序
		}

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < questinList.size(); ++i) {
			DataRow oRow = oTable.newRow();

			Question question = questinList.get(i);
			if (question == null) {
				continue;
			}
			oRow.setValue("id", question.getId());
			oRow.setValue("no", i + 1);

			oRow.setValue("classtype",  question.getClass().getSimpleName() );
			oRow.setValue("type", question.getTypeText());

			oRow.setValue("name", question.getTitleforseach());
			oRow.setValue("mustdo", question.isMustdo());
			oRow.setValue("code", question.getCode() );
				
 			oRow.setValue("topic", question.getTopic()); 			
			oRow.setValue("remark", question.getQuestionDesc());
			oRow.setValue("qttype",  question.getQuestionCommType() != null ? question.getQuestionCommType().getName() :"");
			oRow.setValue("tag",  question.getTagsText());
			oRow.setValue("difficult", question.getDifficult()!=null?question.getDifficult().toString():"");			
			
			
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}
	
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	
	public JSONObject queryQuestionnaire_member(HttpServletRequest request) {
		// TODO Auto-generated method stub

	int nTotalCount = 0;
	DataTable oTable = TableHelper.CreateTable(request);
	int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
			* Integer.parseInt(request.getParameter("rows"));
	int nRowsCount = Integer.parseInt(request.getParameter("rows"));

	Questionnaire questionnaire = questionnaireDao.findById(request.getParameter("id"));

	
	List<MemberBasic> resultList = new ArrayList<MemberBasic>();
	
	for(int i=0; i<questionnaire.getCourseMemberListEx().size(); ++i) {
		MemberBasic memberBasic =questionnaire.getCourseMemberListEx().get(i);
		if(memberBasic == null)
		{
			continue;
		}

		if(!request.getParameter("type").equals("0")) {
			
			if(request.getParameter("type").equals("1"))
			{
				if(memberBasic.getEmployee() == null || memberBasic.getEmployee().getDeleted())
				{
					continue;
				}
			}
			if(request.getParameter("type").equals("2"))
			{
				if(memberBasic.getDepartment() == null || memberBasic.getDepartment().getDeleted())
				{
					continue;
				}
			}
			
			
			
		}
		
		 String strName =  request.getParameter("name");
		if(strName != null && !strName.isEmpty()) {
			
			if(memberBasic.getEmployee() != null)
			{
				if(memberBasic.getEmployee().getName().indexOf(strName) < 0)
				{
					continue;
				}
			}
			if(memberBasic.getDepartment() != null)
			{
				if(memberBasic.getDepartment().getName().indexOf(strName) < 0)
				{
					continue;
				}
			}
		}
		
		resultList.add(memberBasic);
		 
	}
	nTotalCount = resultList.size();

	for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < resultList.size(); ++i) {
		DataRow oRow = oTable.newRow();

		QuestionnaireMember member =  dao.findById(resultList.get(i).getId(), QuestionnaireMember.class);
		 
		oRow.setValue("id", member.getId());
	 
		oRow.setValue("canlookanswer", questionnaire.getIsAnonymous()   ?0:1);
		oRow.setValue("questionnaireid", member.getOwner().getId());
		oRow.setValue("type", member.getTypeText());

		oRow.setValue("name", member.getName());
		
		if(member.getEmployee() != null)
		{
			oRow.setValue("state",  dao.findByHQL(dao.getSession(),"from QuestionnaireMemberAnswer where employee.id=?0 and owner.id=?1", QuestionnaireMemberAnswer.class,member.getEmployee().getId(),questionnaire.getId()).size() > 0?""+LangHelper.getMessage("auto_1729")+"":""+LangHelper.getMessage("unSubmit")+"" );
		}
		else
		{
		    List<QuestionnaireMemberAnswer> answerList=new ArrayList<>();
		    for (Employee employee : member.getDepartment().getEmployeeList(true)) {
                
                List<QuestionnaireMemberAnswer> ans=dao.findByHQL(dao.getSession(),"from QuestionnaireMemberAnswer where employee.id=?0 and owner.id=?1", QuestionnaireMemberAnswer.class,employee.getId(),questionnaire.getId());
                
                answerList.addAll(ans);
            }
			oRow.setValue("state", answerList.size() + "/" + Integer.toString(member.getDepartment().getEmployeeList(true).size() ) );
		}
		
		
		if(member.getCreatetime() != null)
		{
			oRow.setValue("createtime", member.getCreatetime().toString());
		}
		oTable.addRow(oRow);
	}
	return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

@Autowired
private RedisStringUtil redisStringUtil;

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditQuestionSingleForQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub

		

		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		
		SingleSelectQuestion oSingleSelectQuestion =  null;
		
		if(questionJson.getString("id") != null)
		{
			oSingleSelectQuestion = (SingleSelectQuestion)questionDao.findById(questionJson.getString("id"));
			SingleSelectQuestion oTemp = (SingleSelectQuestion)oSingleSelectQuestion;
			for(int i=0; i<oTemp.getSelectItemList().size(); ++i)
			{
				dao.delete( (SelectItem)oTemp.getSelectItemList().get(i));
				
			}
			oTemp.getSelectItemList().clear();
			questionDao.update(oSingleSelectQuestion);
			
			
		}
		else
		{
			oSingleSelectQuestion =  new SingleSelectQuestion();
			questionDao.save(oSingleSelectQuestion);
			if(request.getParameter("type") != null && (request.getParameter("type").equals("forCourse") || request.getParameter("type").equals("forCourseNaire") ))
			{
				Course course = dao.findById(request.getParameter("ownerid"), Course.class);
				
				oSingleSelectQuestion.setQIndex(course.getQuestionnaireQuestionList().size());
				course.getQuestionnaireQuestionList().add(oSingleSelectQuestion);
			 	
				
			}
			else
			{
				Questionnaire questionnaire = questionnaireDao.findById(request.getParameter("ownerid"));
			
				oSingleSelectQuestion.setQIndex(questionnaire.getQuestionList().size());
				questionnaire.getQuestionList().add(oSingleSelectQuestion);
				
			}
		
			
		}
		oSingleSelectQuestion.parse(request,dao);

		 

		QuestionServer.loopDeleteQuestionCommonTypeKey(redisStringUtil, oSingleSelectQuestion.getQuestionCommType(), request.getParameter("type"), request.getParameter("ownerid"));
		

		return OperResult.CreateResult(OperResult.Success);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addOrEditEssayQuestionForQuestionnaire(HttpServletRequest request) {
		
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		 
		EssayQuestion fillQuestion = null;
		
		if(questionJson.getString("id") == null)
		{
			fillQuestion = new EssayQuestion(); 
			if(request.getParameter("type") != null && (request.getParameter("type").equals("forCourse")
					||request.getParameter("type").equals("forCourseNaire")))
			{
				Course course = dao.findById(request.getParameter("id"), Course.class);
				fillQuestion.setQIndex(course.getQuestionnaireQuestionList().size());
				course.getQuestionnaireQuestionList().add(fillQuestion);
			}
			else
			{ 
				Questionnaire questionnaire = questionnaireDao.findById(request.getParameter("id"));
				fillQuestion.setQIndex(questionnaire.getQuestionList().size());
				
				questionnaire.getQuestionList().add(fillQuestion); 
			}
			
			questionDao.save(fillQuestion);
		}
		else
		{
			fillQuestion = (EssayQuestion)questionDao.findById(questionJson.getString("id"));
			
			questionDao.update(fillQuestion);
		}
  
		fillQuestion.update(request, dao);
		QuestionServer.loopDeleteQuestionCommonTypeKey(redisStringUtil, fillQuestion.getQuestionCommType(), request.getParameter("type"), request.getParameter("id"));
		
		
		//fillQuestion.setTitle(questionJson.getString("title"));
		//fillQuestion.updateCode(dao);
 
		//fillQuestion.setAnalyze(questionJson.getString("analyze"));
		//fillQuestion.setScore(questionJson.getDouble("score"));  
		//fillQuestion.setDifficult( Difficult.values()[  (questionJson.getInteger("diffcult"))  ]);
		
		//fillQuestion.setQuestionDesc(questionJson.getString("questiondesc"));
		 
		
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditQuestionMultSelectForQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub

	
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

		MultSelectQuestion oMaxSelectQuestion = null;
		

		
		
		if(questionJson.getString("id") != null)
		{
			oMaxSelectQuestion = (MultSelectQuestion)questionDao.findById(questionJson.getString("id"));
			MultSelectQuestion oTemp = (MultSelectQuestion)oMaxSelectQuestion;
			for(int i=0; i<oTemp.getSelectItemList().size(); ++i)
			{
				dao.delete( (SelectItem)oTemp.getSelectItemList().get(i));
				
			}
			oTemp.getSelectItemList().clear();
			questionDao.update(oMaxSelectQuestion); 
		}
		else
		{
			oMaxSelectQuestion =  new MultSelectQuestion();
			questionDao.save(oMaxSelectQuestion);
			
			if(request.getParameter("type") != null &&( request.getParameter("type").equals("forCourse")||
					request.getParameter("type").equals("forCourseNaire"))
					
					
					)
			{
				Course course = dao.findById(request.getParameter("ownerid"), Course.class);
				oMaxSelectQuestion.setQIndex(course.getQuestionnaireQuestionList().size());
				
				course.getQuestionnaireQuestionList().add(oMaxSelectQuestion);
			}
			else
			{
				
			 
				Questionnaire questionnaire = questionnaireDao.findById(request.getParameter("ownerid"));

				oMaxSelectQuestion.setQIndex(questionnaire.getQuestionList().size());
				questionnaire.getQuestionList().add(oMaxSelectQuestion);
			}
		
			
		}
		 
		oMaxSelectQuestion.parse(request,dao);
		
		QuestionServer.loopDeleteQuestionCommonTypeKey(redisStringUtil, oMaxSelectQuestion.getQuestionCommType(), request.getParameter("type"), request.getParameter("ownerid"));
		
		
		return OperResult.CreateResult(OperResult.Success);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteQuestionForQuestionnaire(HttpServletRequest request) {

		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();

			String ids = request.getParameter("ids");


			JSONArray dyary = JSONArray.parseArray(ids);

			for(int i=0; i<dyary.size(); ++i)
			{

				String id = dyary.getString(i);
				Question question = questionDao.findById(session,id);

				if(request.getParameter("type") != null &&( request.getParameter("type").equals("forCourse")||
						request.getParameter("type").equals("forCourseNaire")))
				{
					Course course = dao.findById(session,request.getParameter("ownerid"), Course.class);
					course.getQuestionnaireQuestionList().remove(question);
				}
				else
				{


					Questionnaire oQuestionnaire = questionnaireDao.findById(session,request.getParameter("ownerid"));

					oQuestionnaire.getQuestionList().remove(question);
				}

				questionDao.delete(session,question);

			}
			if(request.getParameter("type") != null && (request.getParameter("type").equals("forCourse") || request.getParameter("type").equals("forCourseNaire")))
			{
				Course course = dao.findById(session,request.getParameter("ownerid"), Course.class);
				for(int i=0; i<course.getQuestionnaireQuestionList().size(); ++i)
				{
					course.getQuestionnaireQuestionList().get(i).setQIndex(i);
				
				}
			}
			else
			{ 

				Questionnaire oQuestionnaire = questionnaireDao.findById(session,request.getParameter("ownerid"));

				for(int i=0; i<oQuestionnaire.getQuestionList().size(); ++i)
				{
					oQuestionnaire.getQuestionList().get(i).setQIndex(i);
				
				}
				
				 
			}
			

			
			try
			{
				transaction.commit();
				QuestionServer.loopDeleteQuestionCommonTypeKey(redisStringUtil, null, request.getParameter("type"), request.getParameter("ownerid"));
				
			}
			catch(Exception ep)
			{
				transaction.rollback();	
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	
 
	public JSONObject deleteQuestionMemberForQuestionnaire(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();

			String ids = request.getParameter("ids");

			JSONArray dyary = JSONArray.parseArray(ids);
			Questionnaire oQuestionnaire = dao.findById(oSession,request.getParameter("ownerid"),Questionnaire.class);

			for (int i = 0; i < dyary.size(); ++i) {

				// TODO Auto-generated method stub
				String id = dyary.getString(i);
				QuestionnaireMember member = dao.findById(oSession, id,QuestionnaireMember.class);

				
				 oQuestionnaire.getCourseMemberAllList().remove(member);

				
				 member.setOwner(null);
				dao.delete(oSession, member);
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}

		}
		// TODO Auto-generated method stub
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject getQuestionJsonData(HttpServletRequest request) {

		String id = request.getParameter("id");
		Question question = questionDao.findById(id);

		return question.getJsonData();

		// TODO Auto-generated method stub

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject queryQuestionnaire_basicinfo(HttpServletRequest request) throws ParseException {
		// TODO Auto-generated method stub
		
		Questionnaire oQuestionnaire = questionnaireDao.findById(request.getParameter("id"));
		
		JSONObject ret = new JSONObject();
		ret.put("name", oQuestionnaire.getName());
		ret.put("remark", oQuestionnaire.getRemark());
		ret.put("type",oQuestionnaire.getType().showCompleteContractor());
		ret.put("typeid",oQuestionnaire.getType().getId());
		ret.put("state", oQuestionnaire.getStateText());
		
		ret.put("isAnonymous",  oQuestionnaire.getIsAnonymous()   ?"1":"0");

		if(oQuestionnaire.getStartTime() != null)
		{
			ret.put("starttime",CommonHelper.formatTimestampToDate(oQuestionnaire.getStartTime(), "yyyy-MM-dd HH:mm"));
		}
		if(oQuestionnaire.getEndTime() != null)
		{
			ret.put("endtime",CommonHelper.formatTimestampToDate(oQuestionnaire.getEndTime(), "yyyy-MM-dd HH:mm"));
		}
		
		  if (oQuestionnaire.getImgServerPath() != null) {
				
				String requestUrl =CommonHelper.getServerScheme(request) //当前链接使用的协议
		        	    +"://" + request.getServerName()//服务器地址 
		        	    + ":" + CommonHelper.getServerPort(request) //端口号 
		        	    + request.getContextPath() //应用名称，如果应用名称为
		        	  ; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+oQuestionnaire.getImgServerPath(); 
				String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), oQuestionnaire.getImgServerPath());
				
		       ret.put("fileUrl", str);//文件URL地址
		       ret.put("filePath", oQuestionnaire.getImgServerPath());//文件相对路径
				
		}
		  
		  ret.put("fixEmployee", oQuestionnaire.getFixEmployee());
		  ret.put("fixEmpAdmin", oQuestionnaire.getFixEmpAdmin());
		  ret.put("fixAdmin", oQuestionnaire.getFixAdmin());
		  
		return ret;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryQuestionnaire_addEmployeeMember(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Questionnaire oQuestionnaire = questionnaireDao.findById(request.getParameter("id"));
		
		
		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));
		
		for(int i=0; i<dyAry.size(); ++i)
		{
			JSONObject temp = dyAry.getJSONObject(i);
			
			boolean bfind= false;
			for(int j=0; j<oQuestionnaire.getCourseMemberAllList().size(); ++j)
			{
				MemberBasic oCur=	oQuestionnaire.getCourseMemberAllList().get(j);
				
				if(oCur.getEmployee() != null && oCur.getEmployee().getId().equals(temp.getString("id")))
				{
					bfind = true;
					break;
				}
			}
			if(bfind)
			{
				continue;
			}
			
			QuestionnaireMember oMember = new QuestionnaireMember();
			oMember.setEmployee(employeeDao.findById(temp.getString("id")));
			
			getQuestionnaireMemberDao().save(oMember);
			oQuestionnaire.getCourseMemberAllList().add(oMember);
			oMember.setOwner(oQuestionnaire);
			questionnaireDao.update(oQuestionnaire);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}

	public QuestionnaireMemberDao getQuestionnaireMemberDao() {
		return questionnaireMemberDao;
	}

	public void setQuestionnaireMemberDao(QuestionnaireMemberDao questionnaireMemberDao) {
		this.questionnaireMemberDao = questionnaireMemberDao;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryMyQuestionnaire(HttpServletRequest request) throws ParseException {
		// TODO Auto-generated method stub 
		Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
		if (employee == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0846"));
		}
		Department department =	employee.getDepartment();

		List<QuestionnaireMember> list = this.questionnaireMemberDao.findByHQL("from  QuestionnaireMember as Q where Q.owner.state=1 and   ( Q.department.id=\'"+
				(department == null?"":department.getId())
				+"\'  or Q.employee.id=\'"+GlobalInfo.getUserInfo()+"\' ) order by Q.createtime desc");
		
		// App 中添加名称查找过滤
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			list = list.stream()
					.filter(r -> r.getOwner().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
	
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		
		List<QuestionnaireMember> ResultList =  new ArrayList<QuestionnaireMember>();

		Set<String> settemp = new HashSet<String>();
		
		for(QuestionnaireMember iter : list)
		{
			if(settemp.contains(iter.getOwner().getId()))
			{
				continue;
			}
				
			settemp.add(iter.getOwner().getId());
				 
			if(!iter.withinDate(employee)) {
				continue;
			}		
			
			ResultList.add(iter); 
		}
		
	 
		JSONObject retObject = new JSONObject();
		
		JSONArray ary = new JSONArray();
		
	    Employee curEmployee =	dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		list = ResultList;
		
		String requestType=request.getParameter("type");//请求的类型
		String firstRequest=request.getParameter("firstRequest");//页面首次请求的标志
		String[] array=request.getParameterValues("array[]");	 //获取上次的参数数组
		JSONArray nowArray = new JSONArray();
		Set<String> set= array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();
		
		for (int i = 0; i < list.size(); ++i) {
			JSONObject temp = new JSONObject();
			temp.put("year",  CommonHelper.formatData(  list.get(i).getCreatetime(), "yyyy"));
			temp.put("month",  CommonHelper.formatData(  list.get(i).getCreatetime(), "MM-dd"));
			temp.put("id", list.get(i).getOwner().getId());
			temp.put("QuestionnaireMemberid", list.get(i).getId());
			temp.put("title",  list.get(i).getOwner().getName());
			try {
				temp.put("start", list.get(i).getOwner().getStartTime()  == null ?"": CommonHelper.formatTimestampToDate(  list.get(i).getOwner().getStartTime(), "yyyy-MM-dd HH:mm")  );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			try {
				temp.put("end", list.get(i).getOwner().getEndTime() == null ?"":CommonHelper.formatTimestampToDate( list.get(i).getOwner().getEndTime(), "yyyy-MM-dd HH:mm")  );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			temp.put("remark",  list.get(i).getOwner().getRemark() );
			 boolean  useful=true;//标识当前问卷的代办类型
			 temp.put("isNotStart", "0");
			 temp.put("isEnd", "0");
			 temp.put("isclose",   list.get(i).getOwner().getIsClose() );
			if( list.get(i).getOwner().getStartTime()  != null)
			{
				 if(CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime()<  list.get(i).getOwner().getStartTime().getTime() )
				 {
					 temp.put("isNotStart", "1"); 
					 useful=false;
				 }
			}
			
			 
			if( list.get(i).getOwner().getEndTime()  != null)
			{
				 if(CommonHelper.getDate(CommonHelper.getNew(),"yyyy-MM-dd HH:mm:ss").getTime() >=  CommonHelper.addDayforDate(list.get(i).getOwner().getEndTime() ,1).getTime()  )
				 {
					 temp.put("isEnd", "1");
					 useful=false;
				 }
			}
			 
			
			String hasAnswer = list.get(i).getOwner().hasAnswer(curEmployee) ;
			temp.put("hasAnswer", hasAnswer != null  ?"1":"0" );
			temp.put("answerid", hasAnswer );
			
			if(useful && hasAnswer != null ){//时间有效，但已作答
				useful=false;
			}
			temp.put("useful", !list.get(i).getOwner().getIsClose() &&  useful);//根据时间和是否作答判断待办类型的有效性
			
			//课程图像
	          if (list.get(i).getOwner().getImgServerPath() != null) {
					
					String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
			        	    +"://" + request.getServerName()//服务器地址 
			        	    + ":" + CommonHelper.getServerPort(request) //端口号 
			        	    + request.getContextPath() //应用名称，如果应用名称为
			        	  ; //请求参数	        
				//	String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+list.get(i).getOwner().getImgServerPath(); 			
					String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), list.get(i).getOwner().getImgServerPath());
					
					
					temp.put("imgUrl", str);//文件URL地址	
				}else{
					  temp.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");//默认图像地址	
				}
	          //判断当前课程是否为新增的课程，通过传递过来的参数比较是否为新增
	          if(requestType != null  && requestType.equals("forStudy")){
	        	  //判断当前距离课程的开始时间是否只有一天
	              if(list.get(i).getOwner().getStartTime() != null){
	            	  long diff=list.get(i).getOwner().getStartTime().getTime() - System.currentTimeMillis();
	            	  temp.put("onlyoneDay",(24*3600*1000 -600*1000)< diff  && diff < (24*3600*1000 + 600*1000));//定时时间600秒
	              } else{
	            	  temp.put("onlyoneDay",false);
	              }
	        	  
	        	  temp.put("isAdd",false);
	        	  nowArray.add(list.get(i).getOwner().getId());
	        	  if(firstRequest != null  && Boolean.parseBoolean(firstRequest) == false){//页面首次请求不比较是否为新增发布课程
	        		if(!set.contains(list.get(i).getOwner().getId()) && temp.get("useful") !=null && (boolean)temp.get("useful").equals(true)){
	        			temp.put("isAdd",true);
	        			String innerHtml= "<b> <a  href='#' onclick=enterStudyWaiting({id:'"+  list.get(i).getOwner().getId()+ "',memid:'"+  list.get(i).getId()+ "',isNotStart:'"+  (String)temp.get("isNotStart")+ "',isEnd:'"+   (String)temp.get("isEnd")+ "',title:'"+  list.get(i).getOwner().getName()+ "',style:'"+ 2+ "'})>"+ list.get(i).getOwner().getName()+ "</a></b>"+LangHelper.getMessage("auto_1817")+"";	
	        			temp.put("content", innerHtml);
	        		}        		  
	        	  }	
	          }
	          
	          if(requestType != null  && requestType.equals("queryStudyWorking")){//来自于学习待办的列表查询
	        	  if(temp.get("useful") == null  ||   !temp.getBooleanValue("useful")){//过滤useful=false的数据
	        		  continue;
	        	  }
	          }
	          
			ary.add(temp);
		}
		
		//分页过滤
		JSONArray aryFilter = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< ary.size(); ++i) {//过滤ary，进行分页
			aryFilter.add(ary.get(i));
		}

		if(requestType != null  && requestType.equals("queryStudyWorking")){//来自于学习待办的列表查询
			JSONArray aryTemp = new JSONArray();
			for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i< ary.size(); ++i) {//过滤ary，进行分页
				JSONObject item =	ary.getJSONObject(i);
				JSONObject temp = new JSONObject();
				temp.put("id", item.getString("id"));
				temp.put("memberid", item.getString("QuestionnaireMemberid"));
				temp.put("title", item.getString("title"));
				temp.put("createtime", item.getString("year") + "-" + item.getString("month"));
				temp.put("start", item.getString("start"));
				temp.put("end", item.getString("end"));
				temp.put("isNotStart", item.getString("isNotStart"));
				temp.put("isEnd", item.getString("isEnd"));
				temp.put("answerid", item.getString("answerid"));
				temp.put("hasAnswer", item.getString("hasAnswer"));
				aryTemp.add(temp);
			}
			retObject.put("total", Math.ceil(ary.size() * 1.0 / nRowsCount));
			retObject.put("page", request.getParameter("page"));
			retObject.put("records", ary.size());
			retObject.put("rows", aryTemp);
		}else{
			retObject.put("array", nowArray);  
			retObject.put("data", aryFilter);
			retObject.put("total", Math.ceil( list.size()*1.0 /    nRowsCount)); 
			retObject.put("totalNum", list.size()); 
		}
	
		return retObject;
	}
	
	@SuppressWarnings("deprecation")
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editQuestionnaire(HttpServletRequest request, MultipartFile fromFile) {
		// TODO Auto-generated method stub
		Questionnaire questionnaire = dao.findById(request.getParameter("id"),Questionnaire.class);
		if (StringUtils.isNotBlank(request.getParameter("name")) && !questionnaire.getName().equals(request.getParameter("name"))) {
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from Questionnaire as E where E.name = \'" + request.getParameter("name") + "\' and E.isPart = 0").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0741"));
			}
		}
		boolean flag = false;
		if (!questionnaire.getName().equals(request.getParameter("name"))) {
			flag = true;
		}

		questionnaire.setName(request.getParameter("name"));

		questionnaire.setRemark(request.getParameter("remark"));
		
		if(request.getParameter("isAnonymous").equals( "0") &&  questionnaire.getIsAnonymous())
		{
			if(questionnaire.getQuestionnaireMemberAnswerList().size() > 0)
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1818")+", "+LangHelper.getMessage("auto_1819")+"");
			}
		}
	 
		questionnaire.setIsAnonymous(request.getParameter("isAnonymous").equals("1" ));
		questionnaire.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));
		CommTree type = dao.findById( request.getParameter("typeid"), CommTree.class);
		questionnaire.setType(type );
		questionnaire.setEndTime(null);
		questionnaire.setStartTime(null);
		if (request.getParameter("starttime") != null &&!request.getParameter("starttime").isEmpty() && request.getParameter("endtime") != null && !request.getParameter("endtime").isEmpty()) {
			
			if(request.getParameter("starttime").compareTo(request.getParameter("endtime")) > 0)
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1820")+"");
			}
			
		}
		if (request.getParameter("starttime") != null) {
			try {
				questionnaire
						.setStartTime(CommonHelper.PaserToTimestammp((String) request.getParameter("starttime"), "yyyy-MM-dd HH:mm"));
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
		if(request.getParameter("fixEmployee") != null){
			questionnaire.setFixEmployee(Boolean.parseBoolean(request.getParameter("fixEmployee")));
		}
		if(request.getParameter("fixEmpAdmin") != null){
			questionnaire.setFixEmpAdmin(Boolean.parseBoolean(request.getParameter("fixEmpAdmin")));
		}
		if(request.getParameter("fixAdmin") != null){
			questionnaire.setFixAdmin(Boolean.parseBoolean(request.getParameter("fixAdmin")));
		}
		
		// questionnaire.setType(Questionnaire_enum.视频);

		// questionnaire.setSavePath(request.getParameter("url"));
		questionnaireDao.update(questionnaire);
		if (flag) {
			ESQuestionnaire esQuestionnaire = new ESQuestionnaire();
			esQuestionnaire.setId(questionnaire.getId());
			esQuestionnaire.setCode(questionnaire.getCode());
			esQuestionnaire.setName(questionnaire.getName());
			esQuestionnaire.setType(questionnaire.getType() != null ? questionnaire.getType().getName() : "");
			esQuestionnaire.setCreateBy(questionnaire.getEmployee() != null ? (questionnaire.getEmployee().getName() != null ? questionnaire.getEmployee().getName() : "") : "");
			esQuestionnaire.setCreateTime(questionnaire.getCreateTime());
			try {
				SearchRequest searchRequest = new SearchRequest("questionnaire_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", questionnaire.getId());
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				for (SearchHit hit : searchResponse.getHits().getHits()) {
					String documentId = hit.getId();
					UpdateRequest updateRequest = new UpdateRequest().index("questionnaire_index").id(documentId);
					updateRequest.doc(JSON.toJSONString(esQuestionnaire), XContentType.JSON);
					UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
					System.out.println("updateResponse = " + updateResponse);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 
	public JSONObject getQuestionnaireExam(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONObject ret = new JSONObject();

		Questionnaire questionnaire =questionnaireDao.findById(request.getParameter("id"));

		ret.put("questionNum", questionnaire.getQuestionList().size());
		
		QuestionnaireMember questionnaireMember = null;//
		
		if(request.getParameter("memid") != null)
		{
			questionnaireMember = questionnaireMemberDao.findById( request.getParameter("memid"));
		}	

		QuestionnaireMemberAnswer questionnaireMemberAnswer = null;
		List<Answer> answerList = new ArrayList<Answer>();
		if(request.getParameter("answerid") != null && !request.getParameter("answerid").isEmpty())
		{
			questionnaireMemberAnswer = dao.findById( request.getParameter("answerid"),QuestionnaireMemberAnswer.class);
			
			if(questionnaireMemberAnswer != null)
			{
				answerList = questionnaireMemberAnswer.getAnswerList();
				ret.put("createBy", questionnaireMemberAnswer.getEmployee() != null ? questionnaireMemberAnswer.getEmployee().getName() : "");
				ret.put("answerTime", questionnaireMemberAnswer.getAnswerTime() != null ? questionnaireMemberAnswer.getAnswerTime() : "");
			}
			else
			{
				CourseTaskQuestionnaireAnswer courseTaskQuestionnaireAnswer = dao.findById( request.getParameter("answerid"),CourseTaskQuestionnaireAnswer.class);
				if(courseTaskQuestionnaireAnswer != null)
				{
					answerList = courseTaskQuestionnaireAnswer.getAnswerList();
					ret.put("createBy", courseTaskQuestionnaireAnswer.getEmp() != null ? courseTaskQuestionnaireAnswer.getEmp().getName() : "");
					ret.put("answerTime", courseTaskQuestionnaireAnswer.getOverTime() != null ? courseTaskQuestionnaireAnswer.getOverTime() : "");
				}
					
			}
		} 
		
		
		List<Question> oList = questionnaire.getQuestionList();
		
		
		if(request.getParameter("taskid") != null && !request.getParameter("taskid").isEmpty())
		{
			
			CourseTaskBase courseTaskBase=dao.findById(request.getParameter("taskid"),CourseTaskBase.class);
			
			if(courseTaskBase != null)
			{
				courseTaskBase.getJsonData(ret, request);
			}
		} 
		
		
		JSONArray ary = new JSONArray();
		int nIndex = 0;
		for(int i=0; i<oList.size(); ++i)
		{
			JSONObject temp = oList.get(i).getJsonData();
			if(!oList.get(i).getQuestionType().equals(Question_Enum.QuestionBlock.toString()) )
			{
				temp.put("no", ++nIndex);
				temp.put("fortype", "questionnaire");
			}
			
			else
			{
				temp.put("no", "0");
			}
		
			
			
			if(questionnaireMember != null)
			{
		 
			}
			 
			{
				for(int j=0; j<answerList.size(); ++j)
				{
					if(answerList.get(j).getQuestion() == null)
					{
						continue;
					}
					if(answerList.get(j).getQuestion().getId().equals(oList.get(i).getId()))
					{
						answerList.get(j).setAnswer(temp);	
					}
				}
			}
			
			ary.add(temp);
		}
		
		ret.put("data", ary);
		ret.put("QuestionnaireName", questionnaire.getName());
		return ret;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 

	public JSONObject subQuestionnaireExam(HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("data"));
		
		boolean isStudyGroup=false;
		String fromType=request.getParameter("fromType");
		if(StringUtils.isNoneBlank(fromType) && fromType.equals("fromStudyGroup")) {
			isStudyGroup=true;
		}
		
		Questionnaire sourceQuestionnaire = dao.findById(request.getParameter("questionnaireid"), Questionnaire.class);
		
		MemberBasic questionnaireMember=null;
		if(isStudyGroup) {
			questionnaireMember = studyGroupMemberDao.findById( request.getParameter("memid"));	
			if(questionnaireMember == null){
				questionnaireMember = dao.findById(request.getParameter("memid"),TechTalentPlanMember.class);

			}
		}else {
			questionnaireMember = questionnaireMemberDao.findById( request.getParameter("memid"));	
		}
		
		 
		QuestionnaireMemberAnswer membernswer = new QuestionnaireMemberAnswer();
		
		for(int i=0; i<ary.size(); ++i)
		{
			JSONObject temp = ary.getJSONObject(i);
			
			Question question = questionDao.findById( temp.getString("id"));
			
			Answer answer = question.createAnswer(temp,dao);
			 
			if(answer == null)
			{
				continue;
			}
			if(!isStudyGroup) {
				answer.setQuestionnaireMember((QuestionnaireMember)questionnaireMember);
			}
			
			membernswer.getAnswerList().add(answer);
			
			answerDao.save(answer);
		}
		
		Employee userEmp = employeeDao.findById(GlobalInfo.getUserInfo());
		membernswer.setEmployee(userEmp);
		
		membernswer.setAnswerTime(new Timestamp(System.currentTimeMillis()));
		 
//		TrainBasic questionnaire = null;
//		if(isStudyGroup) {
//			questionnaire = ((StudyGroupMember)questionnaireMember).getOwner();
//		}else {
//			questionnaire = ((QuestionnaireMember)questionnaireMember).getOwner();
//		}
		
		membernswer.setOwner(sourceQuestionnaire);
		dao.save(membernswer);
		
		if (questionnaireMember != null) {
			questionnaireMember.addQuestionnaireMemberAnswerSet(membernswer, dao, null);

			if(questionnaireMember.getEmployee() != null){

				for(MemberBasic iter : sourceQuestionnaire.getCourseMemberListEx()){

					if(iter.getDepartment() != null && iter.getDepartment().getId().equals(questionnaireMember.getEmployee().getDepartment().getId())){

						dao.findById(iter.getId(), QuestionnaireMember.class ).addQuestionnaireMemberAnswerSet(membernswer,dao,null);
					}
				}
			}
			if(questionnaireMember.getDepartment() != null){

				for(MemberBasic iter : sourceQuestionnaire.getCourseMemberListEx())
				{
					if(iter.getEmployee() != null &&   iter.getEmployee().getId().equals(GlobalInfo.getUserInfo())  )
					{
						dao.findById(iter.getId(), QuestionnaireMember.class ).addQuestionnaireMemberAnswerSet(membernswer,dao,null);

					}
				}
			}
			if(questionnaireMember.getQuarters() != null){

				for(MemberBasic iter : sourceQuestionnaire.getCourseMemberListEx())
				{
					if(iter.getEmployee() != null &&   iter.getEmployee().getId().equals(GlobalInfo.getUserInfo())  )
					{
						dao.findById(iter.getId(), QuestionnaireMember.class ).addQuestionnaireMemberAnswerSet(membernswer,dao,null);

					}
				}
			}
		}
		this.trainWebServer.updateTrainBasicReport(dao.getSession(), sourceQuestionnaire.getId(),membernswer.getEmployee().getId());
				
		this.trainWebServer.createCompleteCredit(dao.getSession(), sourceQuestionnaire.getInductionSystemTrain(), userEmp, sourceQuestionnaire);
		
		JSONObject parm=new JSONObject();
		
		parm.put("membernswerid",membernswer.getId());
		
		
		return OperResult.CreateResult(OperResult.Success, parm.toJSONString());
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 

	public JSONObject publishOrSteopQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		Questionnaire questionnaire =questionnaireDao.findById(request.getParameter("id"));
		if (questionnaire.getQuestionList().isEmpty()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0755"));
		}
		
		String canReview=request.getParameter("canReview") != null ? request.getParameter("canReview") : "";// -1不做改变，0关闭，1发布
		if(!canReview.isEmpty()) {
			//发布状态不做改变则不处理
			if(canReview.equals("-1") || 
					( canReview.equals("0") && questionnaire.getState() == Questionnaire.State.nopublish ) || 
					( canReview.equals("1") && questionnaire.getState() == Questionnaire.State.publish )) {
				return OperResult.CreateResult(OperResult.Success,questionnaire.getState().toString());
			}			
		}
		
		if(questionnaire.getState() == Questionnaire.State.publish)
		{
			questionnaire.setState(Questionnaire.State.nopublish);
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1822");
		}
		else
		{
			questionnaire.setState(Questionnaire.State.publish);
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_133");
			
			if(canReview.isEmpty()) {//来自于结案时不提醒用户
				questionnaire.publishReminder(dao,dao.getSession());//问卷发布提醒
			}
			
			
		}
		questionnaireDao.update(questionnaire);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	 
	public JSONObject deleteQuestionnaire(HttpServletRequest request) {
		// TODO Auto-generated method stub
		try(Session oSession = dao.openSession())
		{
			Transaction transaction = oSession.beginTransaction(); 
			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
			BulkRequest bulkRequest = new BulkRequest();
			for(int i=0; i<ary.size(); ++i)
			{
				Questionnaire q = dao.findById(oSession, ary.getString(i), Questionnaire.class);
				
				if(q.getCourse() != null)
				{
					q.getCourse().getCourseQuestionnaireList().remove(q);
				}
				dao.delete(oSession, q);

				// 删除ES数据
				SearchRequest searchRequest = new SearchRequest("questionnaire_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", ary.getString(i));
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				for (SearchHit hit : searchResponse.getHits().getHits()) {
					String documentId = hit.getId();
					bulkRequest.add(new DeleteRequest("questionnaire_index", "_doc", documentId));
				}
			}
			if (bulkRequest.numberOfActions() > 0) {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
				System.out.println("bulkResponse = " + bulkResponse);
			}


			try
			{
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_681")+"");
			}
		}
		catch(Exception ep)
		{
			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}
		
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_134");
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryQuestionnaire_addDepartmentMember(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Questionnaire oQuestionnaire = questionnaireDao.findById(request.getParameter("id"));
		
		
		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));
		
		for(int i=0; i<dyAry.size(); ++i)
		{
			JSONObject temp = dyAry.getJSONObject(i);
			
			boolean bfind= false;
			for(int j=0; j<oQuestionnaire.getCourseMemberAllList().size(); ++j)
			{
				MemberBasic oCur=	oQuestionnaire.getCourseMemberAllList().get(j);
				
				if(oCur == null)
				{
					continue;
				}
				if(oCur.getDepartment() != null && oCur.getDepartment().getId().equals(temp.getString("id")))
				{
					bfind = true;
					break;
				}
			}
			if(bfind)
			{
				continue;
			}
			
			QuestionnaireMember oMember = new QuestionnaireMember();
			oMember.setDepartment(departmentDao.findById(temp.getString("id")));
			
			getQuestionnaireMemberDao().save(oMember);
			oQuestionnaire.getCourseMemberAllList().add(oMember);
			oMember.setOwner(oQuestionnaire);
			questionnaireDao.update(oQuestionnaire);
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryQuestionnaire_memberAnswer(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		List<QuestionnaireMemberAnswer> answerList=new ArrayList<>();
		
		String ownerid=request.getParameter("ownerid");
		//当同时存在成员与部门时，存在异常
		QuestionnaireMember member  = questionnaireMemberDao.findById( request.getParameter("id") );
		
		if(member.getEmployee()!=null)
		    
		    answerList=dao.findByHQL(dao.getSession(),"from QuestionnaireMemberAnswer where employee.id=?0 and owner.id=?1", QuestionnaireMemberAnswer.class,member.getEmployee().getId(),ownerid);
		
		else if(member.getDepartment()!=null) {
		    
    		for (Employee employee : member.getDepartment().getEmployeeList(true)) {
    		    
    		    List<QuestionnaireMemberAnswer> ans=dao.findByHQL(dao.getSession(),"from QuestionnaireMemberAnswer where employee.id=?0 and owner.id=?1", QuestionnaireMemberAnswer.class,employee.getId(),ownerid);
    		    
    		    answerList.addAll(ans);
    		}
		}
		int i = 0;
		//Set<QuestionnaireMemberAnswer> sets= member.getQuestionnaireMemberAnswerSetObj(dao, null).getQuestionnaireMemberAnswerSet();
		nTotalCount =answerList.size();
		for(QuestionnaireMemberAnswer iter : answerList)
		{
			
			if(i>=nStartIndex && i< nStartIndex + nRowsCount)
			{
				DataRow row = oTable.newRow();
				row.setValue("id",  iter.getId() );
				row.setValue("name",  iter.getEmployee().getName() );
				row.setValue("time",   iter.getAnswerTime().toString() );
				oTable.addRow(row);
			}
		}
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 
	public JSONObject queryQuestionnaireColumn(HttpServletRequest request) {
		// TODO Auto-generated method stub


	 	Questionnaire questionnaire = dao.findById(request.getParameter("id"), Questionnaire.class);
	 	
	 	JSONObject ret = new JSONObject();
	 	
	 	JSONArray postData = new JSONArray();
	 	JSONArray colModel = new JSONArray();
	 	JSONArray colNames = new JSONArray();
	 	
	 	
	  
	 	postData.add("code");
	 	postData.add("name");
	 	
	 	 JSONObject temp = new JSONObject();
		  
	 	 
	 	 temp = new JSONObject();
		  
		 
		  temp.put("name","code");
		  
	 	colModel.add(temp);
	 	temp = new JSONObject();
		  
		 
		  temp.put("name","name");
	 	colModel.add(temp);
	 	
	 
	 	colNames.add(""+LangHelper.getMessage("auto_638")+"");
	 	colNames.add(""+LangHelper.getMessage("2001_11")+"");
	 	
	  for (Question iter :	questionnaire.getQuestionList())
	  {
		  if(iter.getQuestionType().equals(Question_Enum.QuestionBlock.toString()))
		  {
			  continue;
		  }
		  postData.add(iter.getId());
		  colNames.add(iter.getTitle());
		  
		    temp = new JSONObject();
		  
			 
		  temp.put("name", iter.getId());
		  colModel.add(temp);
		  
		  
	  }
	 	
	 	
	  ret.put("colNames", colNames);
	  ret.put("colModel", colModel);
	  ret.put("postData", postData);
	  
	 	
		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 
	public JSONObject queryQuestionnaireData(HttpServletRequest request) {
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
			 
			filterList.add("Q.employee.name like \'%"+ request.getParameter("name") +"%\'");	
		}
		
		
		
	String strOrd = "";
	
	if(request.getParameter("sidx").equals("code"))
	{
		strOrd = " order by Q.employee.code " + request.getParameter("sord");
	}
	if(request.getParameter("sidx").equals("name"))
	{
		strOrd = " order by Q.employee.name " + request.getParameter("sord");
	}
	
	List<QuestionnaireMemberAnswer> list =	dao.findByHQL("from QuestionnaireMemberAnswer as Q " + TableHelper.buildfilter(filterList, true) + strOrd, QuestionnaireMemberAnswer.class, nStartIndex, nRowsCount);
	
	nTotalCount = Integer.valueOf(dao.findCountByHQL("select count(*) from QuestionnaireMemberAnswer as Q " + TableHelper.buildfilter(filterList, true)).toString());
	
		
	for(int i=0; i<list.size(); ++i)
	{
		DataRow row = oTable.newRow();
		//row.setValue("id", list.get(i).getEmployee().getId());
		
		if(questionnaire.getIsAnonymous())
		{
			row.setValue("name", "********");
			row.setValue("code", "********");
		}
		else
		{
			
		 
		row.setValue("name", list.get(i).getEmployee().getName());
		row.setValue("code", list.get(i).getEmployee().getCode());
		}
		for(int j=0; j<list.get(i).getAnswerList().size(); ++j)
		{
			row.setValue(list.get(i).getAnswerList().get(j).getQuestion().getId(), list.get(i).getAnswerList().get(j).getAnswerText());	
		}
		oTable.addRow(row);
		
	}
		
	return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
		
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	 
	
	public JSONObject queryQuestionnaireCount(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		Questionnaire questionnaire = dao.findById(request.getParameter("id"), Questionnaire.class);
		JSONArray jsonAry = new JSONArray();
		int arraySize=0;
	
		List<String> filterList = new  ArrayList<String>();
		
		filterList.add("Q.owner.id=\'"+ request.getParameter("id") +"\'");
	  
		List<Answer> answers=null;
	
	 
	for(int i=0; i<questionnaire.getQuestionList().size(); ++i)
	{
		if(questionnaire.getQuestionList().get(i).getQuestionType().equals(Question_Enum.SingleQuestion.toString())
				||
				questionnaire.getQuestionList().get(i).getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
				||
				questionnaire.getQuestionList().get(i).getQuestionType().equals(Question_Enum.TrueOrFalseQuestion.toString())
				)
		{
			questionnaire.getQuestionList().get(i).report(jsonAry);
			
		}
	}
	if(request.getParameter("type")!=null&&request.getParameter("type").equals("forCourseNaire")) {
		
		List<CourseTaskQuestionnaireAnswer> list =	dao.findByHQL("from CourseTaskQuestionnaireAnswer as Q " + TableHelper.buildfilter(filterList, true)  , CourseTaskQuestionnaireAnswer.class, nStartIndex, nRowsCount);
		arraySize=list.size();
		for(int i=0; i<list.size(); ++i)
		{
			
			for(int j=0; j<list.get(i).getAnswerList().size(); ++j)
			{
				if(list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.SingleQuestion.toString())
						||
						list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
						||
						list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.TrueOrFalseQuestion.toString())
						)
				{
					
					list.get(i).getAnswerList().get(j).report(dao,jsonAry);
					
					
				//	String title = list.get(i).getAnswerList().get(j).getQuestion().getId()+":"+list.get(i).getAnswerList().get(j).getQuestion().getTitle();		
			
								
				}
					}
			 
			
		}
	}else {
		
		List<QuestionnaireMemberAnswer> list =	dao.findByHQL("from QuestionnaireMemberAnswer as Q " + TableHelper.buildfilter(filterList, true)  , QuestionnaireMemberAnswer.class, nStartIndex, nRowsCount);
		arraySize=list.size();
		for(int i=0; i<list.size(); ++i)
		{
			
			for(int j=0; j<list.get(i).getAnswerList().size(); ++j)
			{
				if(list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.SingleQuestion.toString())
						||
						list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.MutipleQuestion.toString())
						||
						list.get(i).getAnswerList().get(j).getQuestion().getQuestionType().equals(Question_Enum.TrueOrFalseQuestion.toString())
						)
				{
					
					list.get(i).getAnswerList().get(j).report(dao,jsonAry);
					
					
				//	String title = list.get(i).getAnswerList().get(j).getQuestion().getId()+":"+list.get(i).getAnswerList().get(j).getQuestion().getTitle();		
			
								
				}
					}
			 
			
		}
	}

	
	int nIndex = 0;
	for(int i=0; i<jsonAry.size(); ++i)
	{
		JSONObject item = jsonAry.getJSONObject(i);
		
		JSONArray ary = item.getJSONArray("items");
		for(int j=0; j<ary.size(); ++j)
		{
			if(nIndex>= nStartIndex && nIndex < nStartIndex + nRowsCount)
			{
			DataRow oRow = oTable.newRow();
			JSONObject temp = ary.getJSONObject(j);
			
			oRow.setValue("id", temp.getString("id"));
			oRow.setValue("title",  item.getString("title"));
			
			oRow.setValue("item",  temp.getString("title"));
			oRow.setValue("count",  temp.getString("count"));
			int aigo = arraySize == 0? 0: (int)(100*temp.getInteger("count") / arraySize);
			oRow.setValue("process", aigo );
			
			oRow.setValue("aigo", aigo );
			oTable.addRow(oRow);
			}
			nIndex++;
		}
		
	}
		
	return TableHelper.createJsonFromTable(request, oTable, nIndex);
	}
	
	/* 判断当前问卷是否已被提交
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject checkQuesionnaireState(HttpServletRequest request) {
		String type = request.getParameter("type");
		String parentId = request.getParameter("parentId");
		String id = request.getParameter("id");

		Questionnaire questionnaire =(request.getParameter("type") != null &&type.equals("forCourse")) ? null: questionnaireDao.findById(request.getParameter("id"));//添加三元判断 解决 Course 转化Questionnaire错误的问题
		if(questionnaire != null){
			//问卷下的问卷是否被提交
		    if(request.getParameter("type") != null &&type.equals("forCourseNaire")){//是否为课程类型,课程下的问卷是否被提交

			 	Course course = dao.findById(parentId,Course.class);
			 	for(CourseMemberAnswer  courseMemberAnswer:course.getCourseMemberAnswerList()){
					 List<CourseTaskAnswerBase> courseMemList=new ArrayList<CourseTaskAnswerBase>();
					 courseMemList.addAll(courseMemberAnswer.getCourseTaskAnswerBaseList());
					 for(int i=courseMemList.size() -1; i >= 0; --i){
						 CourseTaskAnswerBase courseTaskAnswerBase=courseMemList.get(i);
						 if(courseTaskAnswerBase.getCourseTask() != null &&  courseTaskAnswerBase.getCourseTask().getCourseTaskType() !=null &&
								 courseTaskAnswerBase.getCourseTask().getCourseTaskType().equals(CourseTaskType_enum.Questionnairetask)){//选择任务类型为问卷类型的问卷答案
							 CourseTaskQuestionnaireAnswer courseTaskQuestionnaireAnswer=(CourseTaskQuestionnaireAnswer) courseTaskAnswerBase;
							 if( courseTaskQuestionnaireAnswer.getOwner().getId().equals(id)){//判断是否为当前问卷
								 if(courseTaskQuestionnaireAnswer.getAnswerList() != null && courseTaskQuestionnaireAnswer.getAnswerList().size()>0){
									 return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1823")+"");
								 }
							 }
						 }
					 }
				}
			} else {//来自于问卷
				Set<QuestionnaireMemberAnswer>  answerList=questionnaire.getQuestionnaireMemberAnswerList();
				if(answerList != null &&answerList.size() >0){
					return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1823")+"");
				}
			}

			if(checkPublicState(type,parentId,id)) {
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1807")+"");
			}
		}/*else{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1824")+"");
		}*/

		return OperResult.CreateResult(OperResult.Success);

	}
	
	public boolean checkPublicState(String type,String parentId,String id) {

		if (type.equals("forCourseNaire")) {//课程
			Course course = dao.findById(parentId,Course.class); 
			return course.getState().equals(TrainState.publish);
		} else if (type.equals("forStudyProject")) {    // 学习项目
			StudyGroup studyGroup = dao.findById(parentId, StudyGroup.class);
			return studyGroup.getState().equals(TrainState.publish);
		} else{//问卷

			Questionnaire questionnaire = questionnaireDao.findById(id);

			return questionnaire.getState().equals(State.publish);
		} 
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject moveQuestionnaire(HttpServletRequest request) {	

		JSONArray ary = JSONArray.parseArray(request.getParameter("questionids"));
		String type=request.getParameter("type");

		Course course = null;
		Questionnaire	questionnaire=null;
		List<Question> questionnaires=new ArrayList<>();	
		if(type != null && type.equals("forCourse"))
		{
			course= dao.findById(request.getParameter("id"), Course.class);
			questionnaires=course.getQuestionnaireQuestionList(); 
		}else{
			questionnaire = questionnaireDao.findById(request.getParameter("id"));
			questionnaires=questionnaire.getQuestionList(); 
 		}

		if(request.getParameter("dir").equals("down"))
		{
			for(int i=ary.size()-1; i>=0; i--)
			{
				for(int j=0; j< questionnaires.size(); ++j)
				{
					if(questionnaires.get(j).getId().equals(ary.getString(i)))
					{
						if(j < questionnaires.size() - 1)
						{

							Question temp =	questionnaires.get(j+1);
							questionnaires.get(j).setQIndex(j+1);
							questionnaires.set(j+1, questionnaires.get(j));
							temp.setQIndex(j);
							questionnaires.set(j ,temp);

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
				for(int j=0; j<questionnaires.size(); ++j)
				{
					if(questionnaires.get(j).getId().equals(ary.getString(i)))
					{
						if(j  > 0)
						{

							Question temp =questionnaires.get(j-1);
							questionnaires.get(j).setQIndex(j-1);
							
							questionnaires.set(j-1, questionnaires.get(j));
							questionnaires.set(j ,temp);
							temp.setQIndex(j);

							break;
						}
					}
				}
			}
		}


		if(request.getParameter("type") != null && request.getParameter("type").equals("forCourse") && course !=null)
		{
			dao.update(course);
		}else if(questionnaire !=null){
			dao.update(questionnaire);	
		}
		QuestionServer.loopDeleteQuestionCommonTypeKey(redisStringUtil, null, request.getParameter("type"), request.getParameter("id"));
		
		
		return OperResult.CreateResult(OperResult.Success);

	}

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
	/**个人建议需求上报
	 * @param json
	 * @return
	 */
	@Transactional
	public JSONObject putPersonSuggestion(JSONObject json) {
		
		//个人建议/需求上报--
		CommTree comm=dao.findById(json.getString("type"), CommTree.class);
		
		PersonalSuggestion sug=new PersonalSuggestion();
		
		sug.setEmoloyee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		
		sug.setHidenName(json.getBoolean("hidenName"));
		
		sug.setApplyContent(json.getString("content"));
		
		sug.setType(comm);
		
		dao.save(sug);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	public JSONObject checkManualExist(HttpServletRequest request) {
		
		//个人建议/需求上报--
		List<TrainRecord> it=dao.findByHQL(dao.getSession(),"from TrainRecord where employee.id=?0", TrainRecord.class,request.getParameter("id"));
		
		if(it!=null&&it.size()>0) {
			
			return OperResult.CreateResult(OperResult.Success);
		}
		return OperResult.CreateResult(OperResult.Failed);
	}
}
