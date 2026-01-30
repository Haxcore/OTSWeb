package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.FillItemAnswerUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.trainWeb.Dao.CommTreeDao;
import com.supcon.trainWeb.Dao.CourseDao;
import com.supcon.trainWeb.Dao.ExaminationDao;
import com.supcon.trainWeb.Dao.ExaminationPaperDao;
import com.supcon.trainWeb.Dao.FillQuestionItemDao;
import com.supcon.trainWeb.Dao.QuestionDao;
import com.supcon.trainWeb.Dao.QuestionnaireDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.Authority_Question_Repo;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.EssayQuestion;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.FillQuestion;
import com.supcon.trainWeb.Entity.FillQuestionItem;
import com.supcon.trainWeb.Entity.JudgeQuestion;
import com.supcon.trainWeb.Entity.MultSelectQuestion;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.SelectItem;
import com.supcon.trainWeb.Entity.SelectQuestion;
import com.supcon.trainWeb.Entity.SingleSelectQuestion;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.QuestionTypeName_enum;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Entity.enumClass.TrainMgrDic_enum;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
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
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
/**题目操作业务逻辑层 服务类
 * @author liyiwei
 *2019-12-6
 */
@Component
public class QuestionServer {
	@Autowired
	private QuestionDao questionDao;
	@Autowired
	private FillQuestionItemDao fillQuestionItemDao;
	@Autowired
	private ExaminationDao examinationDao;
	@Autowired
	private CourseDao courseDao;
	@Autowired
	private QuestionnaireDao questionnaireDao;
	@Autowired
	private ExaminationPaperDao examinationPaperDao;
	@Autowired
	private BaseDaoNoGenerics baseDaoNoGenerics;
	@Autowired
	private TrainWebServer trainWebServer;
	@Autowired
	private CommTreeDao commTreeDao;
	
	
	@Autowired
	private	DistributionBase distributionBase;
	

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectRepositoryQuestion(HttpServletRequest request) {

		
		String str =  CommonHelper.createParamStr(request);
		
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), 
				"QuestionRepository"
						+request.getParameter("type") +  //所属对象类型
						(request.getParameter("id") != null ? request.getParameter("id"):"")  +	//所属对象id
						(request.getParameter("qttypeid") != null ? request.getParameter("qttypeid"):"")   //树节点id 
 
				), 
				str);
		
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), 
				"QuestionRepository"
						+request.getParameter("type") +  //所属对象类型
						(request.getParameter("qttypeid") != null ? request.getParameter("qttypeid"):"")   //树节点id 
				), 
				str);
		
		
		return JSONObject.parseObject( redisStringUtil.get(str, RedisUtilBase.ONEWEEK,
				(dao)->{
					String sourceName="";
					List<Question> oResult=new ArrayList<Question>();
					int nTotalCount=selectRepositoryQuestionInner(request,oResult,sourceName);
					DataTable oTable = TableHelper.CreateTable(request);
					
				 
					
					for (	Question question : oResult) {
						DataRow oRow = oTable.newRow();
					
						
						if (question == null) {
							continue;
						}
						oRow.setValue("id", question.getId());
						
						oRow.setValue("type", question.getTypeText());
						oRow.setValue("code", question.getCode());
						oRow.setValue("topic", question.getTopic());
						
						oRow.setValue("name", question.getTitleforseach());
						
						oRow.setValue("score", question.getScore());
						
						oRow.setValue("remark", question.getQuestionDesc());
						oRow.setValue("qttype",  question.getQuestionCommType() != null ? question.getQuestionCommType().getName() :"");
						oRow.setValue("tag",  question.getTagsText());
						oRow.setValue("difficult", question.getDifficult()!=null?question.getDifficult().toString():"");
					 
						oRow.setValue("sourse",  sourceName);
						
						//判断重复性，重复则不可用
			 
						oRow.setValue("dumplicate",false);
						oTable.addRow(oRow);
					}
					return TableHelper.createJsonFromTable(request, oTable, nTotalCount).toJSONString();
				}));
		
		
		
		/*String strKey = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),"getQuestionCountByComm"+   comm);
		
		
		Long ret = Long.valueOf( redisStringUtil.get(strKey, RedisUtilBase.ONEDAY,
				(dao)->{
					
					long qs=(long)dao.findCountByHQL(dao.getSession(), "select count(*) from Question where questionType_Enum=1 and questionCommType.id=?0 and hasRefOtherQuestion=0", comm);
					return String.valueOf(qs);// qs.toString();
					
				}
				));
		
		
		redisSetUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository"+comm), 
				strKey);
		
		
		return ret;*/
		
		
		

		
		
	}
	
	
	@SuppressWarnings("deprecation")
	public Integer selectRepositoryQuestionInner(HttpServletRequest request,List<Question> oResultList,String sourceName) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		
		int nRowsCount =TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request);
		
		//List<Question> questionList = questionDao.findByHQL("from Question where questionRepositoryType=?0",0,1000,"0");
		List<Question> questionList = new ArrayList<Question>();
		
		List<String> filterList = new ArrayList<String>();
		
		String parentID=request.getParameter("id");
		
		String parentType=request.getParameter("type");
		String panoType=request.getParameter("panoType");
			
		sourceName="";
		
		String strCmd = "";
		String strCountCmd = "";
		
		String defaultRootId = "";
		
		if(parentType!=null&&!parentType.isEmpty()) {
			if(parentType.equals( "forexam" ))//考试
			{			 
				defaultRootId = trainWebServer.ExamQuestionTypeGID;
				filterList.add("   Q in (select elements(D.questionList) from Examination as D where D.id=\'"+  parentID+"\')");
				strCmd = "from Question as Q ";				 
				strCountCmd = "select count(*) from  Question as Q ";
				sourceName=""+LangHelper.getMessage("examinationtask")+"";
			}
			if(parentType.equals( "forCourse" ))//课程
			{
				 
				defaultRootId = trainWebServer.ExamQuestionTypeGID;
				
				
				filterList.add("   Q in (select elements(D.questionList) from Course as D where D.id=\'"+  parentID+"\')");
				strCmd = "from Question as Q ";				 
				strCountCmd = "select count(*) from  Question as Q ";
			
				
				
				
				
				sourceName=""+LangHelper.getMessage("4000_30")+"";
			}
			if(parentType.equals( "forCourseInquiryresource" ))
			{
				//Course course=courseDao.findById(parentID);
				
			//	questionList=course.getQuestionnaireQuestionList();
				
				defaultRootId = trainWebServer.QuestionnaireTypeID;
			 
			
				
				filterList.add("   Q in (select elements(D.questionnaireQuestionList) from Course as D where D.id=\'"+  parentID+"\')");
				strCmd = "from Question as Q ";				 
				strCountCmd = "select count(*) from  Question as Q ";
				sourceName=""+LangHelper.getMessage("4000_30")+"";
			}
			
			if(parentType.equals( "forCourseNaire" ))//问卷
			{
				defaultRootId = trainWebServer.QuestionnaireTypeID;
				//Course course=courseDao.findById(parentID);
				//questionList=course.getQuestionnaireQuestionList();
				sourceName=""+LangHelper.getMessage("4000_00")+"";
				
			 
			
				
				filterList.add("   Q in (select elements(D.questionnaireQuestionList) from Course as D where D.id=\'"+  parentID+"\')");
				strCmd = "from Question as Q ";				 
				strCountCmd = "select count(*) from  Question as Q ";
				
			}
			
			if(parentType.equals( "forNaire" ))//问卷
			{
				defaultRootId = trainWebServer.QuestionnaireTypeID;
				//Questionnaire questionnaire=questionnaireDao.findById(parentID);
				
				//questionList=questionnaire.getQuestionList();
				
				sourceName=""+LangHelper.getMessage("4000_00")+"";
				
				  
				
				filterList.add("   Q in (select elements(D.questionList) from Questionnaire as D where D.id=\'"+  parentID+"\')");
				strCmd = "from Question as Q ";				 
				strCountCmd = "select count(*) from  Question as Q ";
				
			}
			
			else if(parentType.equals( "forresource" )){//培训资源计分题
				
				defaultRootId = trainWebServer.ExamQuestionTypeGID;
				if(StringUtils.isNotBlank(panoType) && panoType.equals("forPanoTrain")) {// 全景实训题目，去掉前置题目和复杂题目,问答题和填空题
					sourceName = "" + LangHelper.getMessage("panoTrainTask") + "";
					strCmd = "from Question as Q ";
					filterList.add("Q.class != EssayQuestion ");
					filterList.add("Q.class != FillQuestion ");
					filterList.add("Q.questionType_Enum = 1 and Q.answertype = 0 and (Q.perAnswer is null or Q.perAnswer = '')");
					strCountCmd = "select count(*) from Question as Q ";
				}else {
					sourceName=""+LangHelper.getMessage("3000_97")+"";
					strCmd = "from Question as Q ";
					filterList.add("Q.questionType_Enum=1");
					strCountCmd = "select count(*) from  Question as Q ";
				}
				
			}
			else if(parentType.equals( "forInquiryresource" )){//培训资源调查题
 
				defaultRootId = trainWebServer.QuestionnaireTypeID;
				sourceName=""+LangHelper.getMessage("3000_97")+"";
				strCmd = "from Question as Q ";
				filterList.add("Q.questionType_Enum=2");
				strCountCmd = "select count(*) from  Question as Q ";
			} else if (parentType.equals("forlevel")) {    // 等级认定题库
				defaultRootId = trainWebServer.LevelBankID;
				sourceName = "" + LangHelper.getMessage("x_0063") + "";
				strCmd = "from Question as Q ";
				filterList.add("Q.questionType_Enum = 3");
				strCountCmd = "select count(*) from  Question as Q ";
			} else if (parentType.equals("forCompetition")) {    // 竞赛
				defaultRootId = trainWebServer.ExamQuestionTypeGID;
				filterList.add(" Q in (select elements(D.questionList) from CompProcess as D where D.id = \'" + parentID + "\')");
				strCmd = "from Question as Q ";
				strCountCmd = "select count(*) from Question as Q ";
				sourceName = LangHelper.getMessage("x_0158");
			}

		}else {//默认返回培训资源计分题
			defaultRootId = trainWebServer.ExamQuestionTypeGID;
			
			sourceName=""+LangHelper.getMessage("3000_97")+"";
			strCmd = "from Question as Q ";
			filterList.add("Q.questionType_Enum=1");
			strCountCmd = "select count(*) from  Question as Q ";
		}
		
		
		List<Question> oResult = new ArrayList<Question>();
		
		String filterType=request.getParameter("filter");
		String name=request.getParameter("name");
		String tag=request.getParameter("tag");
		String differ=request.getParameter("differ");
		String qcode=request.getParameter("code");
		String questiondesc=request.getParameter("questiondesc");
		String questiontypeid=request.getParameter("questiontypeid");//问题类别id
		
		String questiontypeids=request.getParameter("questiontypeids");//问题类别ids
		
		
		String strqttypeCmd = ""; 
		String qttypeid = StringUtils.isNotBlank(request.getParameter("qttypeid")) ? request.getParameter("qttypeid") : defaultRootId;
		
		
		{
			CommTree tree = dao.findById(qttypeid, CommTree.class);
			
			List<CommTree> treelist = new ArrayList<CommTree>();
			
			
			tree.getAllChildrenList(treelist);
			String strIds = "";
			for(CommTree Citer : treelist)
			{
				if(strIds.isEmpty())
				{
					strIds = "\'" + Citer.getId() +"\'"; 
				}
				else
				{
					strIds += ",\'" + Citer.getId() +"\'"; 
				}
			}
			if(  qttypeid.equals(TrainWebServer.ExamQuestionTypeGID)||
					qttypeid.equals(TrainWebServer.QuestionnaireTypeID) ||
					qttypeid.equals(TrainWebServer.LevelBankID)
					
					)    
				
			{  
			  strqttypeCmd = " Q.questionCommType is null or Q.questionCommType.id in (" + strIds + ")"; 
			}
			else
			{ 
				strqttypeCmd = " Q.questionCommType is not null and Q.questionCommType.id  in (" + strIds + ")"; 
			}
			filterList.add("(" + strqttypeCmd +")");
			
		}
		
		
		
		if(filterType!=null && !filterType.equals("-1") && !filterType.isEmpty()) {
			{
				 
					 
					filterList.add("Q.class=" + filterType);
					
				 
				
			}
		}
		
		if(tag!=null && !tag.equals("-1") && !tag.isEmpty()) {
			DataDictionaryItem item=dao.findById(tag, DataDictionaryItem.class); 
				
				strCountCmd = " select distinct count(Q) " + strCmd + " , DataDictionaryItem as D ";
					filterList.add("D.id=\'" + tag + "\' and D in elements(Q.tags)");
					strCmd =  " select distinct Q " + strCmd + " , DataDictionaryItem as D ";
					
		}
		
		if(differ!=null && !differ.equals("-1") && !differ.isEmpty()) {	
			//if(iter.getDifficult() !=null && !iter.getDifficult().equals( Difficult.values()[Integer.parseInt(differ)])){
				//continue;
		//	}	
			
			filterList.add("Q.difficult=" + differ);
			
			
		}
		
		if(name!=null &&
				!name.isEmpty()) {
			 
				filterList.add("Q.titleforseach like \'%" + name  +"%\'");
			}
		
		if(qcode!=null &&
				!qcode.isEmpty()) {
			 
				filterList.add("Q.code like \'%" + qcode  +"%\'");
			}
		
		if(questiondesc !=null &&
				!questiondesc.isEmpty()) {
			 
				filterList.add("Q.questionDesc like \'%" + questiondesc  +"%\'");
			}
		
		if(questiontypeid !=null &&
				!questiontypeid.isEmpty()) {
			 
				filterList.add("Q.questionCommType.id ='" + questiontypeid  +"'");
			}
		
		if(questiontypeids !=null && !questiontypeids.isEmpty()) {
			
			String[] ids=questiontypeids.split(",");
			
			String strIds = "";
			for(String cid : ids)
			{
				if(cid.isEmpty()) {
					continue;
				}
				if(strIds.isEmpty())
				{
					strIds = "\'" + cid +"\'"; 
				}
				else
				{
					strIds += ",\'" + cid+"\'"; 
				}
			} 
				filterList.add(" Q.questionCommType.id in (" + strIds + ")"); 
			}
		
		
		String strOrder  = "";
		
		if(request.getParameter("sidx").toString().equals("name"))
		{
			strOrder = " order by Q.titleforseach " + request.getParameter("sord");
		}
		
		else if(request.getParameter("sidx").toString().equals("remark"))
		{
			strOrder = " order by Q.questionDesc " + request.getParameter("sord"); 
		}
		else if(request.getParameter("sidx").toString().equals("QuestionnaireIndex"))
		{
			strOrder = " order by Q.qIndex " + request.getParameter("sord"); 
		}

		else if(request.getParameter("sidx").toString().equals("qttype"))
		{
			strOrder = " order by Q.questionCommType.name " + request.getParameter("sord"); 
		}
		else if(request.getParameter("sidx").toString().equals("type"))
		{
			strOrder = " order by Q.class " + request.getParameter("sord"); 
		}else if(request.getParameter("sidx").toString().equals("score"))
		{
			strOrder = " order by Q.score " + request.getParameter("sord"); 
		}
		else if(request.getParameter("sidx").toString().equals("difficult"))
		{
			strOrder = " order by Q.difficult " + request.getParameter("sord"); 
		}
		else if(request.getParameter("sidx").toString().equals("code"))
		{
			strOrder = " order by CHAR_LENGTH(Q.code) "+request.getParameter("sord")+",Q.code " + request.getParameter("sord"); 
		}
		else if(request.getParameter("sidx").toString().equals("topic"))
		{
			strOrder = " order by Q.topic " + request.getParameter("sord"); 
		}
		
		 questionList =	dao.findByHQL(strCmd + TableHelper.buildfilter(filterList, true) + strOrder, Question.class,nStartIndex, nRowsCount);
			 
 
		nTotalCount = Integer.valueOf( dao.findCountByHQL(strCountCmd + TableHelper.buildfilter(filterList, true)).toString());
		
		//排序
		
		for( Question q : questionList )
		{
			oResultList.add(q);
		}
		return nTotalCount;
		
	}
	
	public  boolean  addRepositoryFillQuestionInner(HttpServletRequest request,FillQuestion fillQuestion){
		
		return addRepositoryFillQuestionInner(request,fillQuestion,dao,dao.getSession());
	}
	
	public  boolean  addRepositoryFillQuestionInner(HttpServletRequest request,FillQuestion fillQuestion, BaseDaoNoGenericsImp dao, Session session){
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		 
//		fillQuestion = new FillQuestion();
		
		String code =questionJson.get("code") == null || questionJson.getString("code").isEmpty()  ?  "" : questionJson.getString("code") ;
		boolean needUpdate= code.isEmpty() ? false : true;//标识题目是否需要更新		
				
		if(needUpdate){
			fillQuestion.setCode(code);
		}else{
			fillQuestion.updateCode(dao, session);
		}
		
		fillQuestion.parser(request, dao, session);
		/*fillQuestion.setTitle(questionJson.getString("title"));
		fillQuestion.updateCode(dao);
	 
		
		fillQuestion.setAnalyze(questionJson.getString("analyze"));
		
		 
		fillQuestion.setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
		
		fillQuestion.setQuestionDesc(questionJson.getString("questiondesc"));
		
		fillQuestion.setShowRefCode(questionJson.getString("showRefCode"));
		fillQuestion.setShowRefValue(questionJson.getString("showRefValue"));
		
		
		
		
		JSONArray dyItems = questionJson.getJSONArray("answer");

		for (int i = 0; i < dyItems.size(); ++i) {
			FillQuestionItem oItem = new FillQuestionItem();
			
			JSONObject obj = dyItems.getJSONObject(i);
			oItem.setId(obj.getString("id"));
			oItem.setAnswerItemId(obj.getString("id"));
			
			 oItem.parse(obj);
		 
			
			
			fillQuestionItemDao.save(oItem);
			
			fillQuestion.getFillQuestionItemList().add(oItem);
		}
		fillQuestion.save(request, baseDaoNoGenerics);*/
		if(session != null) {
			dao.save(session, fillQuestion);
		}else {
			dao.save(fillQuestion);
		}
		if(fillQuestion.getQuestionCommType() != null)
		{
			//this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository"+fillQuestion.getQuestionCommType().getId()));
			loopDeleteQuestionCommonTypeKey(redisStringUtil, fillQuestion.getQuestionCommType(),request.getParameter("type"), (request.getParameter("id") != null&& !request.getParameter("id").isEmpty() ? request.getParameter("id"):"") );
			
		}
		String parentID=request.getParameter("id");
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));
		this.redisStringUtil.delete("DataCenter_questionTagDistribution");

		return needUpdate;
	}
	 
	
	public static void loopDeleteQuestionCommonTypeKey(RedisStringUtil redisStringUtil, CommTree commTree, String strType, String id)
	{
		
		while(commTree != null)
		{
			 redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository"+strType+ (id==null ?"":id)+  commTree.getId()));
			 redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository" +commTree.getId()));
			 
			 commTree = commTree.getParent();
			
			 
		}
		 redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),  "QuestionRepository"+strType+ (id==null ?"":id)));
		 
			
	}
	/**添加填空题
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addRepositoryFillQuestion(HttpServletRequest request) {
		
		String parentID=request.getParameter("id");
		
		String parentType=request.getParameter("type");
		
		FillQuestion fillQuestion = new FillQuestion(); 
		boolean needUpdate=addRepositoryFillQuestionInner(request, fillQuestion);
		
		Map<String ,Question> map=new HashMap<String,Question>();
		map.put(fillQuestion.getCode(), fillQuestion);
		
		saveQuestion(parentID,parentType,map,needUpdate);
		
		return OperResult.CreateResult(OperResult.Success,fillQuestion.getId());
	}
	
	public  boolean addRepositorySingleQuestionInner(HttpServletRequest request,SingleSelectQuestion oSingleSelectQuestion){
		 
		return addRepositorySingleQuestionInner(request,oSingleSelectQuestion,dao,dao.getSession());
	}
	
	public  boolean addRepositorySingleQuestionInner(HttpServletRequest request,SingleSelectQuestion oSingleSelectQuestion,BaseDaoNoGenericsImp dao,Session session){
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

		String pickedItemID=questionJson.get("picked") == null?"":  questionJson.getString("picked");//答案选项item的id

		//oSingleSelectQuestion =new SingleSelectQuestion();

		String code =questionJson.get("code") == null || questionJson.getString("code").isEmpty()  ?  "" : questionJson.getString("code") ;
		boolean needUpdate= code.isEmpty() ? false : true;//标识题目是否需要更新		

		if(needUpdate){
			oSingleSelectQuestion.setCode(code);
		}else{
			oSingleSelectQuestion.updateCode(dao, session);
		}

		oSingleSelectQuestion.parse(request, dao, session);
		if(session != null) {
			dao.save(session, oSingleSelectQuestion);
		}else {
			dao.save(oSingleSelectQuestion);
		}
		
		String parentID=request.getParameter("id");

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));
		this.redisStringUtil.delete("DataCenter_questionTagDistribution");
		
		if(oSingleSelectQuestion.getQuestionCommType() != null)
		{
			loopDeleteQuestionCommonTypeKey(redisStringUtil, oSingleSelectQuestion.getQuestionCommType(), request.getParameter("type"), (request.getParameter("id") != null&&!request.getParameter("id").isEmpty() ? request.getParameter("id"):"") );
			
			//this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(), "QuestionRepository"+oSingleSelectQuestion.getQuestionCommType().getId()));
		}
		
		return needUpdate;
	}
	
	
	/**添加单选题
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addRepositorySingleQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		String parentID=request.getParameter("id");
		String parentType=request.getParameter("type");
	
		SingleSelectQuestion oSingleSelectQuestion =new SingleSelectQuestion();
		boolean needUpdate=addRepositorySingleQuestionInner(request ,oSingleSelectQuestion );
		
		Map<String ,Question> map=new HashMap<String,Question>();
		map.put(oSingleSelectQuestion.getCode(), oSingleSelectQuestion);
		
		saveQuestion(parentID,parentType,map,needUpdate);
		
		return OperResult.CreateResult(OperResult.Success,oSingleSelectQuestion.getId());	
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public  boolean addRepositoryEssayQuestionInner(HttpServletRequest request,EssayQuestion fillQuestion){
	
		return addRepositoryEssayQuestionInner(request, fillQuestion, dao, dao.getSession());
	}
	
	public boolean addRepositoryEssayQuestionInner(HttpServletRequest request, EssayQuestion fillQuestion, BaseDaoNoGenericsImp dao, Session session){
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

//		fillQuestion = new EssayQuestion();
		fillQuestion.setTitle(questionJson.getString("title"));

		if(questionJson.getString("filterTagText") != null)
		{
			fillQuestion.setTitleforseach(questionJson.getString("filterTagText"));
		}
		else
		{
			fillQuestion.setTitleforseach(questionJson.getString("title"));
		}

		String code =questionJson.get("code") == null || questionJson.getString("code").isEmpty()  ?  "" : questionJson.getString("code") ;
		boolean needUpdate = code.isEmpty() ? false : true;//标识题目是否需要更新		

		if(needUpdate){
			fillQuestion.setCode(code);
		}else{
			fillQuestion.updateCode(dao, session);
		}

		fillQuestion.setQuestionCommType(null);	
		if(questionJson.getString("qtypeid") != null &&
				!questionJson.getString("qtypeid").isEmpty()
				)
		{
			CommTree commTree  = session != null ? dao.findById(session, questionJson.getString("qtypeid"), CommTree.class):dao.findById(questionJson.getString("qtypeid"), CommTree.class);
			fillQuestion.setQuestionCommType(commTree);	
		}

		fillQuestion.setAnalyze(questionJson.getString("analyze"));

		if(questionJson.get("score") != null)
		{
			fillQuestion.setScore(questionJson.getDouble("score"));
		}
		if(questionJson.get("difficult") != null)
		{
			fillQuestion.setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
		}
		fillQuestion.setQuestionDesc(questionJson.getString("questiondesc"));
		if(questionJson.get("topic") != null)
		{
			fillQuestion.setTopic(questionJson.getString("topic"));
		}


		fillQuestion.save(request, dao, session);
		dao.save(session, fillQuestion);

		/*
		 * if(request.getParameter("type") != null &&
		 * request.getParameter("type").equals( "forexam" )) {
		 * 
		 * 
		 * Examination examination= examinationDao.findById(request.getParameter("id"));
		 * 
		 * examination.getQuestionList().add(fillQuestion);
		 * 
		 * examinationDao.save(examination); }
		 */
		if(fillQuestion.getQuestionCommType()!= null)
		{
			loopDeleteQuestionCommonTypeKey(redisStringUtil, fillQuestion.getQuestionCommType(), request.getParameter("type"), (request.getParameter("id") != null  && !request.getParameter("id").isEmpty()  ? request.getParameter("id"):"") );
		}
		String parentID=request.getParameter("id");
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, ExaminationPaper.class.getSimpleName(), parentID ));
		this.redisStringUtil.delete("DataCenter_questionTagDistribution");
		
		return needUpdate;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addRepositoryEssayQuestion(HttpServletRequest request) {

		
		String parentID=request.getParameter("id");

		String parentType=request.getParameter("type");
		
		EssayQuestion eassayQuestion =new EssayQuestion();
		boolean needUpdate=addRepositoryEssayQuestionInner(request ,eassayQuestion);

		Map<String ,Question> map=new HashMap<String,Question>();
		map.put(eassayQuestion.getCode(), eassayQuestion);

		saveQuestion(parentID,parentType,map,needUpdate);

		return OperResult.CreateResult(OperResult.Success,eassayQuestion.getId());
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject moveQuestion(  HttpServletRequest request) {
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("questionids"));
		
		 
	 
		{
			ExaminationPaper  course = dao.findById(request.getParameter("id"), ExaminationPaper.class);
			if(request.getParameter("dir").equals("down"))
			{
				for(int i=ary.size()-1; i>=0; i--)
				{
					for(int j=0; j< course.getQuestions().size(); ++j)
					{
						if(course.getQuestions().get(j).getId().equals(ary.getString(i)))
						{
							if(j < course.getQuestions().size() - 1)
							{
								
								Question temp =	course.getQuestions().get(j+1);
								course.getQuestions().set(j+1, course.getQuestions().get(j));
								
								course.getQuestions().set(j ,temp);
								
								
								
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
					for(int j=0; j< course.getQuestions().size(); ++j)
					{
						if(course.getQuestions().get(j).getId().equals(ary.getString(i)))
						{
							if(j  > 0)
							{
								
								Question temp =	course.getQuestions().get(j-1);
								course.getQuestions().set(j-1, course.getQuestions().get(j));
								dao.update(course.getQuestions().get(j));
								course.getQuestions().set(j ,temp);
								
								dao.update(temp);
								
								break;
							}
						}
					}
				}
			}
			dao.update(course);
			//移动试卷后清除试卷缓存
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
					ExaminationPaper.class.getSimpleName(), course.getId()));
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	public  boolean addRepositoryMultipleQuestionInner(HttpServletRequest request,MultSelectQuestion oMaxSelectQuestion){
	 		
		return addRepositoryMultipleQuestionInner(request,oMaxSelectQuestion,dao,dao.getSession());
	}
	
	public  boolean addRepositoryMultipleQuestionInner(HttpServletRequest request,MultSelectQuestion oMaxSelectQuestion, BaseDaoNoGenericsImp dao, Session session) {
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

//		oMaxSelectQuestion =  new MultSelectQuestion();
		
		String code =questionJson.get("code") == null || questionJson.getString("code").isEmpty()  ?  "" : questionJson.getString("code") ;
		boolean needUpdate= code.isEmpty() ? false : true;//标识题目是否需要更新		
		
		if(needUpdate){
			oMaxSelectQuestion.setCode(code);
		}else{
			oMaxSelectQuestion.updateCode(dao, session);
		}
		 
		oMaxSelectQuestion.parse(request,dao, session);
		if(session != null) {
			dao.save(session, oMaxSelectQuestion);
		}else {
			dao.save(oMaxSelectQuestion);
		}
		
		
		if(oMaxSelectQuestion.getQuestionCommType() != null)
		{
			loopDeleteQuestionCommonTypeKey(redisStringUtil, oMaxSelectQuestion.getQuestionCommType(), request.getParameter("type"), (request.getParameter("id") != null  && !request.getParameter("id").isEmpty()  ? request.getParameter("id"):"") );
		 	}
		String parentID=request.getParameter("id");
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));
		this.redisStringUtil.delete("DataCenter_questionTagDistribution");

		
		return needUpdate;
	}
	
	
	/**添加多选题
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addRepositoryMultipleQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		
		String parentID=request.getParameter("id");
		
		String parentType=request.getParameter("type");
		
		MultSelectQuestion question =new MultSelectQuestion();
		boolean needUpdate=addRepositoryMultipleQuestionInner(request, question);
		
		
		Map<String ,Question> map=new HashMap<String,Question>();
		map.put(question.getCode(), question);
		
		saveQuestion(parentID,parentType,map,needUpdate);
		
		return OperResult.CreateResult(OperResult.Success,question.getId());
		
	}
	/**通用保存---不覆盖原code题目
	 * @param parentID 
	 * @param parentType
	 * @param question
	 */
	/*private void saveQuestion(String parentID,String parentType,Question question) {
		
		if(parentType!=null) {
			if(parentType.equals( "forexam" ))
			{

				Examination examination=examinationDao.findById(parentID);
				examination.getQuestionList().add(question);
				examinationDao.save(examination);	
			}
			else if(parentType.equals( "forCourse" ))
			{
				
				Course course=courseDao.findById(parentID);
						
				course.getQuestionList().add(question);
				
				courseDao.save(course);	
			}
			else if(parentType.equals( "forCourseNaire" ))
			{
				
				Course course=courseDao.findById(parentID);
								
				course.getQuestionnaireQuestionList().add(question);
				question.setQIndex(course.getQuestionnaireQuestionList().size());
				dao.update(question);
				courseDao.save(course);	
			}
			else if(parentType.equals( "forNaire" ))
			{
				
				Questionnaire questionnaire=questionnaireDao.findById(parentID);
								
				questionnaire.getQuestionList().add(question);
				question.setQIndex(questionnaire.getQuestionList().size());
				dao.update(question);
				questionnaireDao.save(questionnaire);	
			}else if(parentType.equals( "forPaper" )){
				
				ExaminationPaper examinationPaper=examinationPaperDao.findById(parentID);
			 			
				examinationPaper.getQuestions().add(question);
				try {
					Question cloneQuestion=question.cloneQuestion(dao.getSession(),dao,true);
					//考试题目添加根据 设置参数赋予分数
					if(examinationPaper.getExamination()!=null) {

						examinationPaper.getExamination().getQuestionList().add(cloneQuestion);

					}else if(examinationPaper.getCourse()!=null) {

						examinationPaper.getCourse().getQuestionList().add(cloneQuestion);

					}
					questionDao.save(cloneQuestion);
				} catch (Exception e) {
				 
					TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
				}
				
			}
			else if(parentType.equals( "forresource" )){
				question.setQuestionType_Enum(QuestionType_Enum.scoringbank);
			}
			else if(parentType.equals( "forInquiryresource" )){
				question.setQuestionType_Enum(QuestionType_Enum.InquiryBank);				
			}
			
			
		}else {
			
		}
	}
	
	*/
	/**根据类型删除
	 * @param parentID 
	 * @param parentType
	 * @param question
	 */
	private void deleteQuestion(HttpServletRequest request,Question question,Session oSession) {
		
		String parentID=request.getParameter("parentId");
		
		String parentType=request.getParameter("type");
		
		
		
		if(question.getQuestionCommType() != null)
		{
		 
			loopDeleteQuestionCommonTypeKey(redisStringUtil, question.getQuestionCommType(), request.getParameter("type"), (request.getParameter("parentId") != null && !request.getParameter("parentId").isEmpty()  ? request.getParameter("parentId"):"") );
			question.setQuestionCommType(null);
		}
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));

		
		if(parentType!=null) {
			if(parentType.equals( "forexam" ))
			{
				Examination examination=dao.findById(oSession, parentID, Examination.class);
				
				examination.getQuestionList().remove(question);
				
				this.redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
							,  examination.getId()+ "_getQuestionList" ));
				
				 

			}
			else if(parentType.equals( "forCourse" ))
			{
				
				Course course=dao.findById(oSession, parentID, Course.class);
				
				course.getQuestionList().remove(question); 
				 redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(), course.getId()+ "_getQuestionList" ));
				
			
			}
			else if(parentType.equals( "forNaire" ))
			{
				
				Questionnaire questionnaire=questionnaireDao.findById(parentID);
				
				questionnaire.getQuestionList().remove(question);
				
			}else if(parentType.equals( "forPaper" )){
				
				ExaminationPaper examinationPaper=dao.findById(oSession, parentID, ExaminationPaper.class);
				
				examinationPaper.getQuestions().remove(question);
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ));
			} else if (parentType.equals("forCompetition")) {
				CompProcess compProcess = dao.findById(oSession, parentID, CompProcess.class);
				compProcess.getQuestionList().remove(question);
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), compProcess.getId() + "_getQuestionList"));
			} else {
				dao.delete(oSession, question); //question.setGlobelRepository(true);
			}
		}else {
			dao.delete(oSession, question); //question.setGlobelRepository(true);
		}
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addRepositoryQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
	 	
		 
		SingleSelectQuestion oSingleSelectQuestion = new SingleSelectQuestion();
		
		 
		oSingleSelectQuestion.parse(request,dao);
		
		//oSingleSelectQuestion.setGlobelRepository(true);
			//添加标签
	 
		questionDao.save(oSingleSelectQuestion);
		
		return OperResult.CreateResult(OperResult.Success);
		
	}
 
	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	public JSONObject deleteRepositoryQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String ids = request.getParameter("ids");
		
	   try( Session oSession = dao.openSession())
	   {
		
			Transaction transaction = oSession.beginTransaction();
			
			
			JSONArray dyary = JSONArray.parseArray(ids);
			for(int i=0; i<dyary.size(); ++i)
			{
				String id = dyary.getString(i);
				Question question = dao.findById(oSession, id, Question.class);    // 157492
				question.forceDelete(oSession,dao);
				deleteQuestion(request, question,oSession);
				dao.delete(oSession,question);
			}
			try
			{
				transaction.commit();
			}
	
			catch(Exception ep)
			{
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1825")+"");
			}
	   }
	   redisStringUtil.delete("DataCenter_questionTagDistribution");
		// TODO Auto-generated method stub
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject updateRepositoryFillQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
				JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
				
				FillQuestion fillQuestion = (FillQuestion)questionDao.findById(questionJson.getString("id"));
				
				for(int i=0; i<fillQuestion.getFillQuestionItemList().size(); ++i)
				{
					fillQuestionItemDao.delete(fillQuestion.getFillQuestionItemList().get(i));
					
				}
				fillQuestion.getFillQuestionItemList().clear();
				
				fillQuestion.setTitle(questionJson.getString("title"));
				
				fillQuestion.setQuestionDesc(questionJson.getString("questiondesc"));
				
			 
				
				fillQuestion.setAnalyze(questionJson.getString("analyze"));
				
				fillQuestion.setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
				JSONArray dyItems = questionJson.getJSONArray("answer");

				for (int i = 0; i < dyItems.size(); ++i) {
					
					FillQuestionItem oItem = new FillQuestionItem();
					
					JSONObject obj = dyItems.getJSONObject(i);
					
					oItem.setId(obj.getString("id"));
					
					oItem.setAnswerItemId(obj.getString("id"));
					
					oItem.setAnswer(obj.getString("value"));
					
				 
					fillQuestionItemDao.save(oItem);
					
					fillQuestion.getFillQuestionItemList().add(oItem);
				}
				questionDao.update(fillQuestion);
				
				return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateRepositoryQuestion(HttpServletRequest request) {
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		Question q =  questionDao.findById(questionJson.getString("id"));
		q.update(request, baseDaoNoGenerics);

		updateQuestion(request.getParameter("parentId"),request.getParameter("type"),q);

		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectQuestionJsonDataById(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String id = request.getParameter("id");
		
		Question question = questionDao.findById(id);
		
		JSONObject json= question.getJsonData();
		
		//返回标签
		JSONObject tagjson=trainWebServer.queryTags(request);
		JSONArray tags=new JSONArray();
		for (DataDictionaryItem ditem : question.getTags()) {
			
			tags.add(ditem.getId());
		}
		tagjson.put("values", tags);
		json.put("tag", tagjson);
		
		if(request.getParameter("fortype")!=null) {
			
			if(request.getParameter("fortype").equals("forQuestionnaire")) {
				
				json.put("seen", false);
			}
		}else {
			
			json.put("seen", true);
		}
		json.put("fortype", request.getParameter("fortype"));
		
		return json;
	}
	
	public  boolean  addRepositoryJudgeQuestionInner(HttpServletRequest request,JudgeQuestion fillQuestion){
		return addRepositoryJudgeQuestionInner(request,fillQuestion, dao, dao.getSession());
	}
	
	public  boolean  addRepositoryJudgeQuestionInner(HttpServletRequest request,JudgeQuestion fillQuestion, BaseDaoNoGenericsImp dao, Session session){
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		 
//		fillQuestion = new JudgeQuestion();
		
		String code =questionJson.get("code") == null || questionJson.getString("code").isEmpty()  ?  "" : questionJson.getString("code") ;
		boolean needUpdate= code.isEmpty() ? false : true;//标识题目是否需要更新		
		
		if(needUpdate){
			fillQuestion.setCode(code);
		}else{
			fillQuestion.updateCode(dao, session);
		}
		
		
		fillQuestion.parse(request, dao, session);
		if(session != null) {
			dao.save(session, fillQuestion);
		}else {
			dao.save(fillQuestion);
		}
		if(fillQuestion.getQuestionCommType() != null)
		{
			loopDeleteQuestionCommonTypeKey(this.redisStringUtil, fillQuestion.getQuestionCommType(), request.getParameter("type"), (request.getParameter("id") != null && !request.getParameter("id").isEmpty() ? request.getParameter("id"):"") );
	 }
		String parentID=request.getParameter("id");		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));
		this.redisStringUtil.delete("DataCenter_questionTagDistribution");

		
		return needUpdate;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addRepositoryJudgeQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		
		String parentID=request.getParameter("id");
		
		String parentType=request.getParameter("type");
		
		JudgeQuestion fillQuestion =new JudgeQuestion();
		boolean needUpdate = addRepositoryJudgeQuestionInner(request,fillQuestion);
		
		Map<String ,Question> map=new HashMap<String,Question>();
		map.put(fillQuestion.getCode(), fillQuestion);
		
		saveQuestion(parentID,parentType,map,needUpdate);
		
		return OperResult.CreateResult(OperResult.Success,fillQuestion.getId());
	}
	/**
	 * TODO 多选窗口添加题目 @param request @param id @return @throws
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addQuestion_parentType(HttpServletRequest request) throws Exception {

		String parentType = request.getParameter("type");
		String parentID=request.getParameter("id");

		String dataString = request.getParameter("data");
		
		String canCoveredStr = request.getParameter("canCovered");
		Boolean canCovered =  canCoveredStr != null && !canCoveredStr.isEmpty() ? canCoveredStr.equals("1") ? true : false : null;//null 表示是否覆盖需要提示，1：能覆盖，0：不覆盖

		JSONArray questionsAry = JSONArray.parseArray(dataString);
		String strError = "";
		try{
			for (int j = 0; j < questionsAry.size(); ++j) {
				JSONObject dataJson = questionsAry.getJSONObject(j);

				Question question = questionDao.findById(dataJson.getString("id"));

				Question newQuestion = question.cloneQuestion(null,this.baseDaoNoGenerics,true);
				newQuestion.setQuestionType_Enum(QuestionType_Enum.general);
				questionDao.save(newQuestion);
				this.loopDeleteQuestionCommonTypeKey(redisStringUtil, newQuestion.getQuestionCommType(), request.getParameter("type"), (request.getParameter("id") != null&&!request.getParameter("id").isEmpty()? request.getParameter("id"):"") );
				
				if(parentType!=null&&!parentType.isEmpty()) {
					if(parentType.equals( "forexam" ))
					{
						Examination examination=examinationDao.findById(parentID);

						if(examination.addQuestionForQuestionList(newQuestion,canCovered,dao) == 1)
						{
							strError += "<p>" + newQuestion.getCode()+" "+LangHelper.getMessage("auto_1441")+"</p>";
						}
						
						if(examination.getPaper() != null)
						{
							this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
									ExaminationPaper.class.getSimpleName(), examination.getPaper().getId() ));
						}
						this.redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName(),examination.getId()+ "_getQuestionList" ));
					}
					else if(parentType.equals( "forCourse" ))
					{
						Course course=courseDao.findById(parentID);


						if(course.addQuestionForQuestionList(newQuestion,canCovered,dao) == 1)
						{
							strError += "<p>" + newQuestion.getCode()+" "+LangHelper.getMessage("auto_1441")+"</p>";
						}

						this.redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(),course.getId()+ "_getQuestionList" ));
						

					}
					else if(parentType.equals( "forNaire" ))
					{
						Questionnaire questionnaire=questionnaireDao.findById(parentID);


						if(questionnaire.addQuestionForQuestionList(newQuestion,canCovered,dao) == 1)
						{
							strError += "<p>" + newQuestion.getCode()+" "+LangHelper.getMessage("auto_1441")+"</p>";
						}

					}
					else if(parentType.equals( "forCourseNaire" ))
					{
						Course course=courseDao.findById(parentID);
						if(course.addQuestionForQuestionnaireQuestionList(newQuestion,canCovered,dao) == 1)
						{
							strError += "<p>" + newQuestion.getCode()+" "+LangHelper.getMessage("auto_1441")+"</p>";
						}

					}


					else if(parentType.equals( "forPaper" )){
						ExaminationPaper examinationPaper=examinationPaperDao.findById(parentID);

						if(examinationPaper.addQuestionForQuestionList(newQuestion,canCovered,dao) == 1)
						{
							strError += "<p>" + newQuestion.getCode()+" "+LangHelper.getMessage("auto_1441")+"</p>";
						}
						this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
								ExaminationPaper.class.getSimpleName() , examinationPaper.getId()  ));

					}
					else if(parentType.equals( "forresource" )){
						question.setQuestionType_Enum(QuestionType_Enum.scoringbank);
					} else if (parentType.equals("forlevel")) {
						question.setQuestionType_Enum(QuestionType_Enum.levelBank);
					} else if(parentType.equals( "forInquiryresource" )){
						question.setQuestionType_Enum(QuestionType_Enum.InquiryBank);
					} else if (parentType.equals("forCompetition")) {
						CompProcess compProcess = dao.findById(parentID, CompProcess.class);
						if (compProcess.addQuestionForQuestionList(newQuestion, canCovered, dao) == 1) {
							strError = "<p>" + newQuestion.getCode() + " " + LangHelper.getMessage("auto_1441") + "</p>";
						}
//						this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), compProcess.getId() + "_getQuestionList"));
					}


				} 

			}
		}catch(Exception e){
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1473"));
		}

		if(!strError.isEmpty())
		{
			return OperResult.CreateResult(OperResult.Failed, strError);
		}
		return OperResult.CreateResult(OperResult.Success);
	}

	//下载导入模板文件
	public ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException {

		ServletContext servletContext = request.getServletContext();
		String parentType=request.getParameter("type");//获取请求类型下载不同的导入模板	
		String fileName="";
		if(parentType.equals( "forexam" ) || parentType.equals( "forCourse" ) || parentType.equals( "forresource" ) || parentType.equals("forlevel") || parentType.equals("forCompetition"))//考试、课程、计分题库、竞赛的导入模板
		{
			fileName="question_score_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}
		else{//其他类型，如调查题库的导入模板
			fileName="question_survey_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}
		String realPath = servletContext.getRealPath("/trainWeb/template/"+fileName);//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", fileName);    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);

	}

	//导入题目数据文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importQuestionsDataFile(MultipartFile fromFile, HttpServletRequest request) {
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
		
		String warnMsg="";//记录警告信息
		String rowWarnMsg="";//记录每行的警告信息提示
		
		try {
			// 写入文件
			fromFile.transferTo(file);

			//读取Excel文件
			FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
			List<List<Object>> list = new ArrayList<>();
			//list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);
			
			String parentType=request.getParameter("type");//获取请求类型对表格数据进行判断	
			Boolean isSurveyQuestion=false;//判断是否为调查题
			Boolean isImportQuestionnaire=false;//判断是否导入问卷
			
			if(parentType.equals( "forexam" ) || parentType.equals( "forCourse" ) || parentType.equals( "forresource" ) || parentType.equals("forlevel") || parentType.equals("forCompetition"))//考试、课程、计分题库、等级认定、竞赛题目的导入模板
			{
				isSurveyQuestion=false;
			}
			else{//其他类型，如调查题库的导入模板
				isSurveyQuestion=true;
				if(parentType.equals( "forNaire" )){//判断是否导入问卷
					isImportQuestionnaire=true;
				}
			}
			
			int columDatasNum=25;
			if(isSurveyQuestion) {
				columDatasNum=16;
			} 
			// 判断导入的是ots模板还是新模板
			boolean isNewTemplate = ImportExcelUtil.isNewTemplate(inputStream, fileName);
			LinkedHashMap<String, Integer> questionNum = new LinkedHashMap<>();
			if (isNewTemplate) {
				inputStream = new FileInputStream(new File(filePath, fileName));
				LinkedHashMap<String, Object> questionMap = ImportExcelUtil.importQuestionData(inputStream, filePath, fileName, 27);
				List<List<Object>> sheetQuestionList = new ArrayList<>();
				for (String key : questionMap.keySet()) {
					sheetQuestionList = (List<List<Object>>) questionMap.get(key);
					questionNum.put(key, sheetQuestionList.size());
					list.addAll(sheetQuestionList);
				}
				try {
					// 删除临时转化的文件
					File outputFile = new File(filePath, "template_" + fileName);
					outputFile.delete();
				} catch (Exception e) {
					e.printStackTrace();
					return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1450") + "");
				}
				
			} else {
				inputStream = new FileInputStream(new File(filePath, fileName));
				list = ImportExcelUtil.getBankListByExcel_Attachment(inputStream,fileName,columDatasNum-1,columDatasNum-1);
			}
			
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
			
			/*1)计分题：
			 * 根据不同的题型判断选项的有效性；
			 * 题型:必填（为给定题型值:单选题、多选题、填空题、判断题、问答题）
			 * 题干：必填。填空题必须要有“___”，一个“___”代表一个问题，填空题题干可能是导出的标签，通过“answerplugin”和“answerlistplugin”,"answerCheckBoxplugin"判断填空的个数；
			 * 难度：必填（为给定的难度值:简单、一般、困难)
			 * 标签：选填，标签存在于数据字典中，多个标签之间用#分割
			 *分值：必须为大于0的整数或小数，若为填空题分值可以用“#”分割，也可以只填写一个分值，与“___”个数对应，填空题只写了一个分值则各个问题均分该分值；其它题型只填写一个分值。
			 *最小项和最大项：对应多选题若填写需要判断填写值为大于0的整数，若未填写，则默认多选题的最小项和最大项为0，多选题的最小项 <=正确答案个数<=最大项；
			 *答案：选择题填写选项的大写字母（需要判定大写字母的有效性ABCDEFGH，单选题只有一个选项）；判断题答案只能为“正确”或“错误”；填空题在选项内填写答案，问答题无需填写答案
			 *选项：选择题至少填写2个选项，从选项A开始填写；填空题答案个数与问题个数对应，默认从选项A开始填写；判读题和问答题无需填写;填空题选项后若有#，则其后的代表的答题顺序必须为实数；列表类型的填空答案必须在[1~列表项内容范围内]
			 *
			 *
 <2>题型：必填,可填选项“单选题、多选题、填空题、判断题、问答题”，如果是选择题，需至少填入2个选项；
 <3>题干：必填,填空题中填空类型的项以三个连续的下划线（即：___）代表填空的位置，如：广东省的省会是___，经济特区有___、___、___；填空题题干可能是导出的标签，通过“answerplugin”,“answerlistplugin”,"answerCheckBoxplugin"判断填空的个数；
 <4>难度：必填,可填选项“简单、一般、困难”；
 <5>标签：选填，填写标签名称，请确保所填写的标签名称存在于数据字典的标签项中；可填写多个标签，标签名称之间用“#”分隔，如：标签1#标签2；
 <6>分值：除填空题外的题型必填，填写大于0的整数或小数（保留两位小数），例如：5或者2.5，只写一个分值；填空题此处不填，分值在各个选项中填写
 <7>前置题目：填空题和问答题不填，其他题型选填，只有答对该题目，本题才计分，格式为：题目编码+"." + 子题目编码,多个前置项以;分隔，问答题、填空题此处无需填写。如“Q1”、“Q1;Q2.Q2_1;Q3”、“Q1;Q2.Q2_1”
 <8>最小项：多选题的最少的选择数，填写大于0的整数，多选题选填，其它题型无需填写；
 <9>最大项：多选题的最多的选择数，填写大于0的整数，多选题选填，其它题型无需填写；默认多选题的最小项和最大项为0，多选题的最小项 <=正确答案个数<=最大项；
 <10>答案类型：除填空题问答题外的题型必填，单选题、多选题、判断题必填，分为“简单类型”和“复杂类型”。
 <11>答案：除填空题问答题外的题型必填
  （1）简单类型的答案：选择题填写正确选项的选项号（大写字母），例如：A或者ABC；判断题只能填写：“正确”或“错误”；
    （2）复杂类型的答案：说明见复杂类型答案填写规则<13>
    （3）填空题的答案填在选项内，此处无需填写；
    （4）问答题此处无需填写；
 <12>选项：单选题多选题，填空题必填
  （1）选择题依次填写各个选项的内容；
    （2）填空题依次填写各个问题的答案，答案数目与问题个数对应。填空类型的答案分为三种类型：填空类型、列表类型、复选框类型。填空题答案个数与问题个数对应，各个必填项的有效性，type类型的有效性， 同一题目内的答案项编码不能相同，分值、答题顺序的有效性，答案项若为简单类型需要判断是否在列表或选项中，答案或答案项若为复杂类型需要判断是否为json类型，默认显示项需要判断是否在列表或选项中
    其中，填空类型答案填写格式为"type:FILL#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#answer:"+LangHelper.getMessage("auto_1828")+"#score:"+LangHelper.getMessage("auto_1829")+"#index:"+LangHelper.getMessage("auto_993")+""；
                列表类型答案填写格式为"type:LIST#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#list:"+LangHelper.getMessage("auto_1830")+"#answer:"+LangHelper.getMessage("auto_1831")+"#score:"+LangHelper.getMessage("auto_1829")+"#default:"+LangHelper.getMessage("auto_1009")+"#index:"+LangHelper.getMessage("auto_993")+""；
                列表类型答案填写格式为"type:CHECK#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#items:"+LangHelper.getMessage("auto_1832")+"#answer:"+LangHelper.getMessage("auto_1831")+"#score:"+LangHelper.getMessage("auto_1829")+"#default:"+LangHelper.getMessage("auto_1009")+"#index:"+LangHelper.getMessage("auto_993")+""。
                同一题目内的答案项编码不能相同，前置题目的填写规则同<7>,分值填写规则同<6>,答题顺序为答题的次序（类型为整数,数值小的必须优先答题）。
                答案或答案项可以直接填写答案，其中,列表类型答案的列表项中用;分隔各个列表项，默认显示项为某一列表项。
                复选框类型的答案项间用;分隔。答案或答案项也可以为复杂类型，填写规则同<13>。
                复选框类型答案的选项间用;分隔各个选项，默认显示项为某一选项。
                如：type:FILL#code:Q10_1#perquestion:#answer:投物料#score:2.5#index:0，type:LIST#code:Q10_2#perquestion:Q10.Q10_1#list:投物料;加水;加热#answer:加热#score:#default:#index:，type:CHECK#code:Q10_3#perquestion:Q9#items:投物料;加水;加热#answer:[{"refCode":"Q10","refValue":"C","value":""+LangHelper.getMessage("auto_1833")+";"+LangHelper.getMessage("auto_1834")+""}]#score:10#default:加热#index:6"
    （3）其它题型无需填写；
 <13>复杂类型答案填写规则：
     <1>答案项关联题目，填写格式：{"refCode":""+LangHelper.getMessage("auto_1835")+"","refValue":""+LangHelper.getMessage("auto_1836")+"","value":""+LangHelper.getMessage("auto_1837")+""}
     <2>其中，关联题目格式为：题目编码+"." + 子题目编码, 引用本题目子题目格式为 this +"." + 子题目编码；关联题目值为所关联题目的答案，参考答案为当前题目的答案。关联题目和参考答案的填写规则：判断题参数可选值为1或0（其中1表示正确，0表示错误），选择题的参数答案可选值为A,B,C,D等,有多个选项时，以;分隔，填空题为对应的填空项答案。
     <3>答案项考试属性，填写格式：{"refCode":"Exam.Condition","refValue":""+LangHelper.getMessage("auto_1838")+"","value":""+LangHelper.getMessage("auto_1837")+""}
     <4>其中，Exam.Condition表示工况属性无需修改，属性值填写工况名，参考答案为当前题目的答案（答案填写规则同<13>(2)中关联题目和参考答案的填写规则）
     <5>答案项中可以设置多个关联题目和多个考试属性，答案项用[]包括，之间用,分隔各项，填写格式：[{"refCode":""+LangHelper.getMessage("auto_1835")+"1","refValue":""+LangHelper.getMessage("auto_1836")+"1","value":""+LangHelper.getMessage("auto_1837")+"1"},{"refCode":"Exam.Condition","refValue":""+LangHelper.getMessage("auto_1838")+"1","value":""+LangHelper.getMessage("auto_1837")+"1"}]。如：[{"refCode":"Q22","refValue":"A","value":"B;C"},{"refCode":"Exam.Condition","refValue":""+LangHelper.getMessage("2001_31")+"1","value":"D"},{"refCode":"Q2.Q2_1","refValue":"1","value":"B"},{"refCode":"Exam.Condition","refValue":""+LangHelper.getMessage("2001_31")+"2","value":"A"},{"refCode":"Q5.Q5_1","refValue":""+LangHelper.getMessage("auto_1839")+"","value":"C"}]
 <14>复杂类型默认显示填写规则：
     <1>默认显示项关联题目，填写格式：{"refCode":""+LangHelper.getMessage("auto_1835")+"","refValue":""+LangHelper.getMessage("auto_1836")+"","value":""+LangHelper.getMessage("auto_1840")+""}
     <2>其中，关联题目格式为：题目编码+"." + 子题目编码, 引用本题目子题目格式为 this +"." + 子题目编码；关联题目值为所关联题目的答案。默认显示值的填写规则：判断题参数可选值为1或0（其中1表示正确，0表示错误），选择题的参数答案可选值为A,B,C,D等,有多个选项时，以;分隔，填空题为对应的填空项答案。
     <3>默认显示项用[]包括，之间用,分隔各项，填写格式如：[{"refCode":"Q23","refValue":"A","value":""+LangHelper.getMessage("auto_1841")+""},{"refCode":"Q25","refValue":"1","value":""+LangHelper.getMessage("auto_1842")+""},{"refCode":"Q26_1","refValue":""+LangHelper.getMessage("auto_1843")+"","value":""+LangHelper.getMessage("auto_1844")+""}]
<15>显示条件：填空题选填，格式为refCode:关联题目编码##refValue:关联题目值。当满足显示依赖条件时，本题目才显示，关联题目只支持单选题，判断题。
如：refCode:Q100_6##refValue:A,refCode:Q105##refValue:1
			 *
			 *2)调查题：
			 * 根据不同的题型判断选项的有效性；
			 * 题型:必填（为给定题型值:单选题、多选题、问答题、量表题）
			 * 题干：必填
			 * 标签：选填，标签存在于数据字典中，多个标签之间用#分割
			 * 最小项和最大项：对应多选题若填写需要判断填写值为大于0的整数，若未填写，则默认多选题的最小项和最大项为0，多选题的最小项 <=多选题最大项；
			 * 选项：选择题和量表题至少填写2个选项，从选项A开始填写；量表题需要将选项内容后加上"#"+LangHelper.getMessage("auto_992")+""；问答题无需填写
			 */	
			
			
			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			String fillQuestionLine="___";//填空题的下划线
			String answerplugin="answerplugin";//填空项标签
			String answerlistplugin="answerlistplugin";//列表项标签
			String answerCheckBoxplugin="answerCheckBoxplugin";//复选框标签		
			String A2HStr="ABCDEFGH";
			int chooseItemStartCol=16;//得分题型选项A~H开始的列数，从0开始计数
			int surveyChooseItemStartCol=7;//调查题型选项A~H开始的列数，从0开始计数
			
			Map<String,String> tagsMap=new HashMap<String,String>();//存储标签中数据项的<code,name>键值对
			//获取各标签数组
			List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
			DataDictionaryClass dataTag = dao.findById(TrainMgrDic_enum.TrainTagID.toString(), DataDictionaryClass.class);
			dataTag.getAllChild(oList);	
			for (DataDictionaryItem dataDictionaryItem : oList) {				
				tagsMap.put(dataDictionaryItem.getId(), CommonHelper.getDictionItemNameByID(request, dao, dataDictionaryItem.getId()));
			}
			
			Set<String> newTagSet=new HashSet<String>();//待添加的新标签
			Map<Integer, String> newQuestionTypeMap = new HashMap<Integer, String>();//待添加的新模板类别
			
		    String ExamQuestionTypeGID = "800";// 计分题目类别
		    String QuestionnaireTypeID = "801";// 调查题目类别
			String LevelBankTypeId = "levelBankTree";    // 等级认定题库类别
			//计分题类别编码集合
			Map<String,String> scoreQuestionTypeMap=new HashMap<String,String>();
			CommTree oRoot = null;
			if (parentType.equals("forlevel")) {
				oRoot = dao.findById(LevelBankTypeId, CommTree.class);
			} else {
				oRoot = dao.findById(ExamQuestionTypeGID,CommTree.class);
			}
			List<CommTree>	schildList=new ArrayList<CommTree>();
			oRoot.getAllChildrenList(schildList);
			for(CommTree tree: schildList){
				scoreQuestionTypeMap.put(tree.getId(),tree.getCode());
			}
			//调查题类别编码集合
			Map<String,String> quireQuestionTypeMap=new HashMap<String,String>();
			CommTree qRoot = dao.findById(QuestionnaireTypeID,CommTree.class);
			List<CommTree>	qchildList=new ArrayList<CommTree>(); 
			qRoot.getAllChildrenList(qchildList);
			for(CommTree tree: qchildList){
				quireQuestionTypeMap.put(tree.getId(),tree.getCode());
			}
			
			Map<Integer,List<FillItemAnswerUtil>> fillItemAnswerUtilMap=new HashMap<Integer,List<FillItemAnswerUtil>>();//记录行号对应的填空项集合
			Map<Integer,JSONArray> fillQuestionTitleHTMLJArrMap=new HashMap<Integer,JSONArray>();//记录行号对应的填空项题干jsonarry集合
			Map<Integer,List<Map<String,String>>> simpleFilllQuestionTag=new HashMap<Integer,List<Map<String,String>>>();//记录行号对应的简单填空项位置和答案的集合
			Map<Integer,String> simpleFilllQuestionContentPlugsMap=new HashMap<Integer,String>();//记录行号对应的简单填空项位置和添加标签后的题干集合
			Map<Integer,List<Object>> simpleQuestionsPicByteArrMap=new HashMap<Integer,List<Object>>();//记录行号对应图片数组的集合
 			
			String startTag="{{";//简单答案项开始的标识
			String endTag="}}";//简单答案项结尾的标识
			
			String startPicTag="{@";//简单体型图片开始的标识
			String endPicTag="@}";//简单体型结尾的标识
			
			
			for(int i = 0; i< list.size();i++) {
				rowErrorMsg="";
				rowWarnMsg="";
				String sheetName = "";    // sheet页名
				int row = i + 3;    // 行号
				if (isNewTemplate) {
					JSONObject desc = getRealQuestionDesc(questionNum, row);
					sheetName = desc.getString("sheetName");
					row = desc.getInteger("row");
				}
				try{		
					int colsize=list.get(i).size();//列数
					
					if(!isSurveyQuestion){//非调查题
						String lquestionType=(colsize>1)?((list.get(i).get(1).toString() != null)?list.get(i).get(1).toString().trim():""):"";//题型
						String lquestionContent=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//题干
						String lquestiondiff=(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//难度
						String ltags=(colsize>5)?((list.get(i).get(5).toString() != null)?list.get(i).get(5).toString().trim():""):"";//标签
						String ltype= (isNewTemplate || colsize>6)?((list.get(i).get(6).toString() != null)?list.get(i).get(6).toString().trim():""):"";//类别
						String lscore=(colsize>7)?((list.get(i).get(7).toString() != null)?list.get(i).get(7).toString().trim():""):"";//分值
						String lpreQuestions=(colsize>8)?((list.get(i).get(8).toString() != null)?list.get(i).get(8).toString().trim():""):"";//前置题目
						String lmulQuestionMinChoosenNum="";//(colsize>6)?((list.get(i).get(6).toString() != null)?list.get(i).get(6).toString().trim():""):"";//多选题最小项,已取消
						String lmulQuestionMaxChoosenNum="";//(colsize>7)?((list.get(i).get(7).toString() != null)?list.get(i).get(7).toString().trim():""):"";//多选题最大项，已取消
						String lanswerType=(colsize>9)?((list.get(i).get(9).toString() != null)?list.get(i).get(9).toString().trim():""):"";//答案类型
						String lanswer=(colsize>10)?((list.get(i).get(10).toString() != null)?list.get(i).get(10).toString().trim():""):"";//答案
						String lshowCondition=(colsize>11)?((list.get(i).get(11).toString() != null)?list.get(i).get(11).toString().trim():""):"";//显示条件
												
						if(lquestionType.equals("") ||/*空值*/
								(!lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) && /*单选题*/
										!lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) && /*多选题*/
										!lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) && /*填空题*/
										!lquestionType.equals(QuestionTypeName_enum.judgequestionName.getQuestionName()) && /*判断题*/
										!lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName()) &&/*问答题*/
										!lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) && /*简单填空题*/
										!lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) &&/*简单单选题*/
										!lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) &&/*简单多选题*/
										!lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName()) &&/*简单判断题*/
										!lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/									
										)){
							rowErrorMsg+=sheetName + "" +LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1845")+"</span>"+LangHelper.getMessage("auto_1846")+";&nbsp;&nbsp;";
							errorMsg+="<p>"+rowErrorMsg+"</p>";
							continue;
						}else if( colsize >= columDatasNum &&
								        (lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) ||  /*简单填空题*/
										lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) ||/*简单单选题*/
										lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) ||/*简单多选题*/
										lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName()) ||/*简单判断题*/
										lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/									
										)){
							
 							simpleQuestionsPicByteArrMap.put(i, new ArrayList<Object>());
							for(int pi= columDatasNum -1;pi < colsize ;pi++) {
								Object cellValue=list.get(i).get(pi);								
								List<Object>  pictureArr=simpleQuestionsPicByteArrMap.get(i);
								pictureArr.add(cellValue);
							}							
						}
						
						int lfillquestionNums=0;//记录填空题问题的个数
														
						JSONArray questionHTMLJSONArray=CommonHelper.getJsonArrFromHTML(lquestionContent);
						
						//List<Object> fillQuestionlistItemArray=new ArrayList<Object>();//填空题中每个列表项的数据
						if(lquestionContent.equals("")){
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1847")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
						}else if(lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())){//填空题需要判断题干中是否包含三类标签
							if(  !lquestionContent.contains(answerplugin) && !lquestionContent.contains(answerlistplugin)  && !lquestionContent.contains(answerCheckBoxplugin)){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1847")+"</span>"+LangHelper.getMessage("auto_1850")+";&nbsp;&nbsp;";		
							}else{
								if(lquestionContent.contains(answerplugin)  || lquestionContent.contains(answerlistplugin) || lquestionContent.contains(answerCheckBoxplugin)){//题干包含answerplugin,answerlistplugin,answerCheckBoxplugin标签
									lfillquestionNums=questionHTMLJSONArray.size();
									
									if(lfillquestionNums == 0){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1847")+"</span>"+LangHelper.getMessage("auto_1851")+";&nbsp;&nbsp;";		
									}
									
								}else{//未填写答案项
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1847")+"</span>"+LangHelper.getMessage("auto_1850")+";&nbsp;&nbsp;";		
								}
							}
						}else if(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName())){//简单填空题需要判断题干中是否包含{{ }}标签
							 //题干中各个{{、}}对出现的位置
							
							List<Map<String,String>> dataArr= new ArrayList<Map<String,String>>();
							CommonHelper.getTagsPositionsFromStr(dataArr, lquestionContent, startTag, endTag);
							
						   if(dataArr.size() == 0) {
								rowErrorMsg+= sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0328")+"</span>&nbsp;&nbsp;";
						   }else {
								simpleFilllQuestionTag.put(i, dataArr);								
						   }						
							
						}

						if(lquestiondiff.equals("") ||/*空值*/
								(!lquestiondiff.equals(LangHelper.getMessage("4000_easy")) && /*简单*/
										!lquestiondiff.equals(LangHelper.getMessage("4000_general")) && /*一般*/
										!lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))  /*困难*/
										)){
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1852")+"</span>"+LangHelper.getMessage("auto_1853")+";&nbsp;&nbsp;";
						}
						
						if(!ltags.equals("")){//标签，选填项，判断标签是否存在于数据字典中，多个标签之间用#分割	
							String[] strArray=ltags.trim().split("#");
							boolean tagsHasError=false;
							for(String str: strArray){
								if(!tagsMap.containsValue(str)){
//									tagsHasError=true;
//									rowWarnMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_TrainTag")+":"+str+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
									if(!str.isEmpty()){//不存在的标签则添加
										newTagSet.add(str);
									}	
								} 
							}
//							if(tagsHasError){
//								list.get(i).set(5, "");
//							}
						}			
						else
						{
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""
									+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"
									+LangHelper.getMessage("1000_TrainTag")+"</span>"+LangHelper.getMessage("auto_1421")+";&nbsp;&nbsp;";

						}

						if(!ltype.equals("") && !isNewTemplate){	
							String[] strArray=ltype.trim().split(":");
							String code=strArray[0];
							if(!scoreQuestionTypeMap.containsValue(code)){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1667")+":"+code+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
							}
						} else {
							// 新模板
							String tempType = (colsize > 6) ? ((list.get(i).get(6).toString() != null) ? list.get(i).get(6).toString().trim() : "") : "";    // 类别
							newQuestionTypeMap.put(i, tempType);
						}
						
						if(!lscore.equals("")){//必填项			
									
							if( !lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())){//非填空题类型判断分值格式

								if(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName())) {//简单填空题分值可能用#分割

									String[] strArray=lscore.trim().split("#");
									for(String str: strArray){
										if(!str.matches("^\\+?\\d+(\\.\\d+)?$")){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_992")+"</span> '"+str+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
										}
									}
									//简单填空题，还需判断#分隔的分值个数与答案个数相符
									List<Map<String, String>> answerList=simpleFilllQuestionTag.get(i);
									if(answerList!=null &&  strArray.length !=  answerList.size()  && strArray.length  != 1 ){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1854")+"</span>"+LangHelper.getMessage("auto_1855")+""+strArray.length+""+LangHelper.getMessage("auto_1856")+""+ answerList.size()+""+LangHelper.getMessage("auto_1857")+";&nbsp;&nbsp;";
									} 
									if(rowErrorMsg.isEmpty()) {
										List<Map<String, String>> dataArr=simpleFilllQuestionTag.get(i);
										simpleFilllQuestionContentPlugsMap.put(i,CommonHelper.createAnswerPlugsInTargetPositions(lquestionContent, startTag, endTag,lscore,dataArr.size()));//添加修改后的题干
									}
									
								}else 	if(!lscore.matches("^\\+?\\d+(\\.\\d+)?$")){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_992")+"</span> '"+lscore+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
								}			
							}
							
						}else if( !lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())){//其他题型的分值必填
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_992")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
						}

						//答案类型
						if( !lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) &&
								!lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName())&&
								!lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) &&
								!lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) &&
								(lanswerType.equals("") ||/*空值*/
								(!lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type")) && /*简单类型*/
								  !lanswerType.equals(LangHelper.getMessage("4000_answer_complex_type")))) /*复杂类型*/
								 ){
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1187")+"</span>"+LangHelper.getMessage("auto_1858")+";&nbsp;&nbsp;";
						}
						
						if( !lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) &&
								!lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName()) && 
								!lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) &&
								!lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName())){

							//非填空题和问答题的题型，必须填写答案
							if(lanswer.equals("")){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1003")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
							}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){//答案类型为简单类型
								if(lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName())){//单选题只能填写一个答案(A~H)
									if(lanswer.trim().length() >1){//单选题填写了多个答案
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_22")+"</span>"+LangHelper.getMessage("auto_1859")+";&nbsp;&nbsp;";
									}else{
										if(!(A2HStr.contains(lanswer.trim()))){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_22")+"</span>"+LangHelper.getMessage("auto_1003")+""+lanswer+""+LangHelper.getMessage("auto_1860")+"A~H"+LangHelper.getMessage("auto_1861")+";&nbsp;&nbsp;";
										}else{
											//判断答案对应的选项是否存在
											int rex=A2HStr.indexOf(lanswer)+chooseItemStartCol+1;//选项在第11列之后，对应的列数
											if(list.get(i).size() >=rex){
												String item=list.get(i).get(rex-1).toString();
												if(item == null || item.equals("")){
													rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_22")+"</span>"+LangHelper.getMessage("auto_1003")+""+lanswer+""+LangHelper.getMessage("auto_1862")+";&nbsp;&nbsp;";
												}
											}else{
												rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_22")+"</span>"+LangHelper.getMessage("auto_1003")+""+lanswer+""+LangHelper.getMessage("auto_1862")+";&nbsp;&nbsp;";
											}
										}
									}
								}
								if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//多选题只能填写8个答案(A~H)
									if(lanswer.trim().length() >8){//最多只能有八个答案
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1863")+"8"+LangHelper.getMessage("auto_1864")+";&nbsp;&nbsp;";
									}else{
										for(int index=0;index<lanswer.trim().length();index++){
											String ss=String.valueOf(lanswer.trim().charAt(index));
											if(!(A2HStr.contains(ss))){
												rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1003")+""+ss+""+LangHelper.getMessage("auto_1860")+"A~H"+LangHelper.getMessage("auto_1861")+";&nbsp;&nbsp;";
											}else{
												//判断答案对应的选项是否存在
												int rex=A2HStr.indexOf(ss)+chooseItemStartCol+1;//对应的列数
												if(list.get(i).size() >=rex){
													String item=list.get(i).get(rex-1).toString();
													if(item == null || item.equals("")){
														rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1003")+""+ss+""+LangHelper.getMessage("auto_1862")+";&nbsp;&nbsp;";
													}
												}else{
													rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1003")+""+ss+""+LangHelper.getMessage("auto_1862")+";&nbsp;&nbsp;";
												}
											}
										}
									}
								}
								if(lquestionType.equals(QuestionTypeName_enum.judgequestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName())){//判断题答案只能为“正确或错误”
									if(!lanswer.equals(LangHelper.getMessage("4000_true")) && !lanswer.equals(LangHelper.getMessage("4000_false"))){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_judgeQuetion")+"</span>"+LangHelper.getMessage("auto_1003")+""+lanswer.trim()+""+LangHelper.getMessage("auto_1865")+";&nbsp;&nbsp;";
									}
								}
							}else if( lanswerType.equals(LangHelper.getMessage("4000_answer_complex_type"))){//答案类型为复杂类型
								//答案为复杂类型，判断答案的填写格式是否为JSON格式，键是否为“refCode、refValue、value”中的一种
								if(CommonHelper.isJsonArray(lanswer)){//判断答案是否为json格式
									//判断键是否为“refCode、refValue、value”中的一种
									JSONArray ja=	JSONArray.parseArray(lanswer);
									for(int ai=0;ai<ja.size();ai++) {
										JSONObject js=ja.getJSONObject(ai);
										Set<String> keys = js.keySet();
										for(String str: keys){
											if(!str.trim().equals("refCode") && !str.trim().equals("refValue") && !str.trim().equals("value")){
												rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1866")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"refCode"+LangHelper.getMessage("auto_1529")+"refValue"+LangHelper.getMessage("auto_1529")+"value"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
											}
										}		   
									}
								}else{
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1003")+""+lanswer.trim()+""+LangHelper.getMessage("auto_1869")+"json"+LangHelper.getMessage("auto_1870")+";&nbsp;&nbsp;";
								}
							}
						}
						
						if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//多选题
							if(!lmulQuestionMinChoosenNum.equals("")){
								if(!lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1871")+"</span>"+lmulQuestionMinChoosenNum.trim()+""+LangHelper.getMessage("auto_1872")+"0"+LangHelper.getMessage("auto_1873")+";&nbsp;&nbsp;";
								}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){//简单类型下才能比较最小项和答案个数的关系
									//最小项必须不能大于答案个数
									if(Integer.parseInt( lmulQuestionMinChoosenNum) > lanswer.trim().length() ){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1874")+";&nbsp;&nbsp;";
									}
								}
							}
							if(!lmulQuestionMaxChoosenNum.equals("")){
								if(!lmulQuestionMaxChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1875")+"</span>"+lmulQuestionMaxChoosenNum.trim()+""+LangHelper.getMessage("auto_1872")+"0"+LangHelper.getMessage("auto_1873")+";&nbsp;&nbsp;";
								}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){//简单类型下才能比较最大项和答案个数的关系
									//最大项必须不能小于答案个数
									if(Integer.parseInt( lmulQuestionMaxChoosenNum) < lanswer.trim().length() ){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1876")+";&nbsp;&nbsp;";
									}
								}
							}
							//多选题 只填了最小项但未填写最大项
							if(!lmulQuestionMinChoosenNum.equals("") && (lmulQuestionMaxChoosenNum.equals(""))){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1877")+";&nbsp;&nbsp;";
							}
							//多选题 只填了最大项但未填写最小项
							if(!lmulQuestionMaxChoosenNum.equals("") && (lmulQuestionMinChoosenNum.equals(""))){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1878")+";&nbsp;&nbsp;";
							}	
							//多选题  最大项小于最小项
							if(!lmulQuestionMaxChoosenNum.equals("") && !(lmulQuestionMinChoosenNum.equals("")) &&
									lmulQuestionMaxChoosenNum.trim().matches("^\\+?[1-9][0-9]*$") &&lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")&&
									Integer.parseInt( lmulQuestionMaxChoosenNum) < Integer.parseInt( lmulQuestionMinChoosenNum)){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1879")+";&nbsp;&nbsp;";
							}	
						}
						
						if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || 
								lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//多选题和简单多选题还需判断得分策略和多选分数
 								
							String scoreStrategy=(colsize>12)?((list.get(i).get(12).toString() != null)?list.get(i).get(12).toString().trim():""):"";//得分策略
							String multiScore=(colsize>13)?((list.get(i).get(13).toString() != null)?list.get(i).get(13).toString().trim():""):"";//多选分数
						 
							 if( scoreStrategy.isEmpty() || !scoreStrategy.equals(LangHelper.getMessage("z_0445"))&&
									 !scoreStrategy.equals(LangHelper.getMessage("z_0446"))&&
									 !scoreStrategy.equals(LangHelper.getMessage("z_0447"))) {
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0443")+":"+scoreStrategy+"</span>"+LangHelper.getMessage("z_0448")+";&nbsp;&nbsp;";
							 }else if( scoreStrategy.equals(LangHelper.getMessage("z_0446"))){//少选得分

								 if (!multiScore.matches("^\\+?\\d+(\\.\\d+)?$")) {
									 rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0444")+":"+multiScore+"</span> "+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
								 }else {//判断得分是否大于总得分
									 if (lscore.matches("^\\+?\\d+(\\.\\d+)?$")) {
										 
										 Double  dbMultiScore= Double.parseDouble(multiScore);
										 Double  dbLscore= Double.parseDouble(lscore);
										 if(dbMultiScore > dbLscore) {
											 rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0449")+";&nbsp;&nbsp;";
										 }

									 }
									 
									 
									 
								 }
							 }

 								

						}

						List<String> lchooseItem=new ArrayList<String>();//记录选项
						if( colsize > chooseItemStartCol){
							for(int c=chooseItemStartCol;c<colsize;c++){//先赋值                               								
							  lchooseItem.add(list.get(i).get(c).toString().trim());								 
							}
							removeLastBlankInItem(lchooseItem);//这里添加对最后一个元素的空格判断若是空格则会退到最近的单元格
						}
						if(!lquestionType.equals(QuestionTypeName_enum.judgequestionName.getQuestionName()) && /*判断题*/
								!lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName()) && /*问答题*/
										!lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) && //填空题
										!lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) &&//简单填空题
										!lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName()) &&/*简单判断题*/
										!lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/
								){//判断题、问答题、填空题、简单填空题无需判断选项是否为空
							for(int ii=0;ii<lchooseItem.size() && ii< 8;ii++){
								if(lchooseItem.get(ii).equals("")){
									String item= String.valueOf(A2HStr.charAt(ii));
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_20")+""+item+"</span>"+LangHelper.getMessage("auto_1880")+";&nbsp;&nbsp;";

								}
							}
						}

						if(lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) || /*单选题*/
								lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) ||  /*多选题*/
								lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) || /*简单单选*/
								lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) /*简单多选*/
								){//选择题选项至少为两项
							if(lchooseItem.size() < 2){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1881")+"</span>"+LangHelper.getMessage("auto_1882")+";&nbsp;&nbsp;";
							}else{
								if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//判断多选题的0<最小项<=最大项<=选项个数
									if(!lmulQuestionMinChoosenNum.equals("") && lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$") && !lmulQuestionMaxChoosenNum.equals("") && lmulQuestionMaxChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
										if(Integer.parseInt(lmulQuestionMinChoosenNum.trim()) > lchooseItem.size()){//最小项大于选项个数
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1883")+"</span>"+LangHelper.getMessage("auto_1884")+":"+ lmulQuestionMinChoosenNum.trim()+""+LangHelper.getMessage("auto_1885")+":"+lchooseItem.size()+";&nbsp;&nbsp;";
										}
										if(Integer.parseInt(lmulQuestionMaxChoosenNum.trim()) > lchooseItem.size()){//最大项大于选项个数
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1883")+"</span>"+LangHelper.getMessage("auto_1886")+":"+ lmulQuestionMaxChoosenNum.trim()+""+LangHelper.getMessage("auto_1885")+":"+lchooseItem.size()+";&nbsp;&nbsp;";
										}
									}
								}
							}
						}
												
						if(lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) ||
								lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName())){//填空题,修改填空题的题干为网页标签，去掉了和填空题相关的选项（直接在网页标签中中表示）
							
							if(!lshowCondition.equals("")){//判断填空题中的显示条件格式是否正确：refCode:关联题目编码##refValue:关联题目值
								if(CommonHelper.isJsonArray(lshowCondition)){//判断显示是否为json格式
									//判断键是否为“showRefCode、showRefValue”中的一种
									JSONArray ja=	JSONArray.parseArray(lshowCondition);
									boolean showHasError=false;
									for(int ai=0;ai<ja.size();ai++) {
										JSONObject js=ja.getJSONObject(ai);
										Set<String> keys = js.keySet();
										for(String str: keys){
											if(!str.trim().equals("showRefCode") && !str.trim().equals("showRefValue")){
												showHasError=true;
												rowWarnMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0052")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"showRefCode"+LangHelper.getMessage("auto_1529")+"showRefValue"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
											}
										}
									}
									if(showHasError){
										list.get(i).set(11,"");
									}
								}else{
									String[] arr=lshowCondition.split("##");
									if(arr.length != 2 ||  !arr[0].split(":")[0].equals("refCode") ||  !arr[1].split(":")[0].equals("refValue" )){//兼容refCode##refValue格式
										list.get(i).set(11,"");
										rowWarnMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0053")+""+lshowCondition.trim()+""+LangHelper.getMessage("auto_1869")+"json"+LangHelper.getMessage("auto_1870")+";&nbsp;&nbsp;";
									}
								}
								
							}
							
							//填空题答案应该与问题数对应
							if(lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())){
								
								//检查填空题中各个答案项的正确性
								String checkItemErr="";//检测各个填空项的正确性的标识
								for(int ii=0;ii<lchooseItem.size() && ii<questionHTMLJSONArray.size();ii++){
									FillItemAnswerUtil fillItemAnswerUtil =new FillItemAnswerUtil();
									//空的单元格也要存进去
									String result = lchooseItem.get(ii) != null && !lchooseItem.get(ii).isEmpty() ?fillItemAnswerUtil.checkStr(lchooseItem.get(ii)) : "";
									if(result.isEmpty()){
										
 										if(fillItemAnswerUtilMap.get(i) == null){
											fillItemAnswerUtilMap.put(i, new ArrayList<FillItemAnswerUtil>());
										}
										fillItemAnswerUtilMap.get(i).add(fillItemAnswerUtil);	
									
									}else{//检测的答案项有错误
										checkItemErr+= sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("z_0076")+":</span>"+result+"&nbsp;&nbsp;";
									}

								}
								
								if(!checkItemErr.isEmpty()){
									rowErrorMsg+=checkItemErr;
									errorMsg+="<p>"+rowErrorMsg+"</p>";						
									continue;
								}else{//检测无误，则将fillItemAnswerUtilMap中的数据转化为网页标签，替换到questionHTMLJSONArray的对应位置								
									
									for(int ii=0;ii<questionHTMLJSONArray.size() && ii< fillItemAnswerUtilMap.get(i).size() ;ii++){//遍历答案标签
										
										JSONObject answerObject=questionHTMLJSONArray.getJSONObject(ii);//获取一次获取每个答案项
										FillItemAnswerUtil fillItemAnswerUtil=fillItemAnswerUtilMap.get(i).get(ii);
										if(fillItemAnswerUtil.getCellContent() == null || fillItemAnswerUtil.getCellContent().trim().isEmpty()){
											continue;
										}else{
											questionHTMLJSONArray.set(ii, fillItemAnswerUtil.getJSONDesc(answerObject.getString("id")));
										}
																				
									}
									//更新记录填空题的<行数，题干JSONArray>的map集合
									fillQuestionTitleHTMLJArrMap.put(i,questionHTMLJSONArray);	
								}
																
								
								
								Set<String> answerCode =new HashSet<String>();//记录各个选项内答案项的编码
								/*for(int ii=0;ii<lchooseItem.size() && ii< 8;ii++){*/
								for(int ii=0;ii<questionHTMLJSONArray.size();ii++){//遍历答案标签
									
									//判断各个答案项的格式是否正确
									/*
									 * 填空类型答案填写格式为"type:FILL#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#answer:"+LangHelper.getMessage("auto_1828")+"#score:"+LangHelper.getMessage("auto_1829")+"#index:"+LangHelper.getMessage("auto_993")+"#default:"+LangHelper.getMessage("auto_1009")+""；
									 * 列表类型答案填写格式为"type:LIST#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#list:"+LangHelper.getMessage("auto_1830")+"#answer:"+LangHelper.getMessage("auto_1831")+"#score:"+LangHelper.getMessage("auto_1829")+"#default:"+LangHelper.getMessage("auto_1009")+"#index:"+LangHelper.getMessage("auto_993")+""；
									 * 复选框类型答案填写格式为"type:CHECK#code:"+LangHelper.getMessage("auto_1826")+"#perquestion:"+LangHelper.getMessage("auto_1827")+"#items:"+LangHelper.getMessage("auto_1832")+"#answer:"+LangHelper.getMessage("auto_1831")+"#score:"+LangHelper.getMessage("auto_1829")+"#default:"+LangHelper.getMessage("auto_1009")+"#index:"+LangHelper.getMessage("auto_993")+""。
									 * 
									 * */
									//1：将字符串转化为json
									/*JSONObject object=new JSONObject();
									for(String sp : lchooseItem.get(ii).split("#")){
										String[] item=sp.split(":");		
										object.put(item[0],sp.indexOf(":") != -1?sp.substring(sp.indexOf(":")+1) : "");									
									}*/
									JSONObject answerObject=questionHTMLJSONArray.getJSONObject(ii);//获取一次获取每个答案项
									
									//2：公共项判断type(必填，有效性)，code(必填，是否重复)，answer（必填，有效性，放在各个类型中判断），score（必填，有效性），index（选填，有效性）
									if(answerObject.getString("code") == null || answerObject.getString("code").equals("")){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1893")+"code;&nbsp;&nbsp;";
									}else{
										if(answerCode.contains(answerObject.getString("code"))){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_638")+answerObject.getString("code")+LangHelper.getMessage("auto_1894")+";&nbsp;&nbsp;";
										}else{
											answerCode.add(answerObject.getString("code"));
										}
									}		
									
									if(answerObject.getString("answer") == null || answerObject.getString("answer").equals("")){//由于答案项可能为空，所以在此取消了为空的验证
										//rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1895")+"answer;&nbsp;&nbsp;";
									}else{
										//判断answer的正确性
										if(CommonHelper.isJsonArray(answerObject.getString("answer"))){//判断答案是否为json格式，复杂类型
											//判断键是否为“refCode、refValue、value”中的一种
											JSONArray ja=	JSONArray.parseArray(answerObject.getString("answer"));
										    for(int ai=0;ai<ja.size();ai++) {
											      JSONObject js=ja.getJSONObject(ai);
											      Set<String> keys = js.keySet();
											       for(String str: keys){
											    	   if(!str.trim().equals("refCode") && !str.trim().equals("refValue") && !str.trim().equals("value")){
											    		   rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1896")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"refCode"+LangHelper.getMessage("auto_1529")+"refValue"+LangHelper.getMessage("auto_1529")+"value"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
											    	   }
											       }		   
											}
										}
									}	
									
									//判断复杂类型的默认显示项
									if(answerObject.getString("defaultshow") != null && !answerObject.getString("defaultshow").equals("")){//答案的默认项
										if(CommonHelper.isJsonArray(answerObject.getString("defaultshow"))){//复杂类型的类型默认项
											//判断键是否为“refCode、refValue、value”中的一种
											JSONArray ja=	JSONArray.parseArray(answerObject.getString("defaultshow"));
										    for(int ai=0;ai<ja.size();ai++) {
											      JSONObject js=ja.getJSONObject(ai);
											      Set<String> keys = js.keySet();
											       for(String str: keys){
											    	   if(!str.trim().equals("refCode") && !str.trim().equals("refValue") && !str.trim().equals("value")){
											    		   rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1009")+"defaultshow"+LangHelper.getMessage("auto_1896")+"<span style='color:#FF0000;font-weight:bold;'>"+str+"</span>"+LangHelper.getMessage("auto_1867")+"refCode"+LangHelper.getMessage("auto_1529")+"refValue"+LangHelper.getMessage("auto_1529")+"value"+LangHelper.getMessage("auto_1868")+";&nbsp;&nbsp;";
											    	   }
											       }		   
											}

										}
									}
									
									
									//判断各个答案项的类型，并判断必填项和已填写项的正确性
									if(answerObject.getString("class")!=null  && answerObject.getString("class").equals("answerplugin")){//填空类型答案
										
										
									
									}else if(answerObject.getString("class")!=null  && answerObject.getString("class").equals("answerlistplugin")){//列表类型答案
										//#list:列表（必填）#answer:答案项（必填）default:默认显示项
										Set<String> listSet=new HashSet<String>();//记录列表项
										if(answerObject.getString("list") == null || answerObject.getString("list").equals("")){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1897")+"list;&nbsp;&nbsp;";
										}else{
											for(String str :answerObject.getString("list").split(";")){
												listSet.add(str);//listSet.add(str.trim());//不去掉前后的空格，因为有些选项可能包含空格
											}
											//简单类型的答案，判断答案项中是否包含该答案
											if(answerObject.getString("answer") != null && !answerObject.getString("answer").equals("")){
												if(!CommonHelper.isJsonArray(answerObject.getString("answer"))){//判断答案是否为json格式，简单类型
													if(!listSet.contains(answerObject.getString("answer"))){
														rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+answerObject.getString("answer")+""+LangHelper.getMessage("auto_1898")+"list"+LangHelper.getMessage("auto_1899")+";&nbsp;&nbsp;";
													}

												}
											}
											if(answerObject.getString("defaultshow") != null && !answerObject.getString("defaultshow").equals("")){//答案的默认项
												if(!CommonHelper.isJsonArray(answerObject.getString("defaultshow")) &&  !listSet.contains(answerObject.getString("defaultshow")) ){//简单类型默认项
													rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1900")+""+answerObject.getString("defaultshow")+""+LangHelper.getMessage("auto_1898")+"list"+LangHelper.getMessage("auto_1899")+";&nbsp;&nbsp;";
												}
											}
											
										}	

									}else if(answerObject.getString("class")!=null  && answerObject.getString("class").equals("answerCheckBoxplugin")){//复选框类型答案
									  //#items:选项（必填）#answer:答案项（必填 ) default:默认显示项
										Set<String> itemsSet=new HashSet<String>();//记录列表项
										if(answerObject.getString("checkbox") == null || answerObject.getString("checkbox").equals("")){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1901")+"checkbox;&nbsp;&nbsp;";
										}else{
											
											if(!CommonHelper.isJsonArray(answerObject.getString("checkbox"))){//defaultshow格式
												for(String str :answerObject.getString("checkbox").split(";")){
													itemsSet.add(str);//itemsSet.add(str.trim());
												}
											}else{
												JSONArray checkBoxArr=	JSONArray.parseArray(answerObject.getString("checkbox"));//checkbox修改为了json格式
												for(int ai=0;ai<checkBoxArr.size();ai++) {
													JSONObject js=checkBoxArr.getJSONObject(ai);
													itemsSet.add(js.getString("item"));
												}
											}
											
											//简单类型的答案，判断答案项中是否包含该答案
											if(answerObject.getString("answer") != null && !answerObject.getString("answer").equals("")){
												if(!CommonHelper.isJsonArray(answerObject.getString("answer"))){//判断答案是否为json格式，简单类型
													for(String str: answerObject.getString("answer").split(";") ){
														if(!itemsSet.contains(str)){
															rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span> "+str+""+LangHelper.getMessage("auto_1860")+"checkbox"+LangHelper.getMessage("auto_1899")+";&nbsp;&nbsp;";
														}
													}										
												}
											}
											if(answerObject.getString("defaultshow") != null && !answerObject.getString("defaultshow").equals("")){//答案的默认项
												if(!CommonHelper.isJsonArray(answerObject.getString("defaultshow")) && !itemsSet.contains(answerObject.getString("defaultshow"))){//简单类型默认项										 
													rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1902")+"checkbox"+LangHelper.getMessage("auto_1899")+";&nbsp;&nbsp;";		
												}
											}	
										}		
										
									}else{
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1903")+"class;&nbsp;&nbsp;";
									}
									
								    //score（必填，有效性）
									if(answerObject.getString("score") == null || answerObject.getString("score").equals("")){
										rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_1904")+"score;&nbsp;&nbsp;";
									}else{
										if(!answerObject.getString("score").matches("^\\+?\\d+(\\.\\d+)?$")){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_992")+" score'"+answerObject.getString("score")+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
										}				
									}	
									
									//index（选填，有效性）
									if(answerObject.getString("no") != null && !answerObject.getString("no").equals("")){
										if(!answerObject.getString("no").matches("^\\+?\\d+(\\.\\d+)?$")){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1451")+""+ (ii+1)+""+LangHelper.getMessage("auto_1892")+"</span>"+LangHelper.getMessage("auto_993")+"no '"+answerObject.getString("no")+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
										}				
									}	

								}
							}												
						}
					}else{//调查题
						String lquestionType=(colsize>1)?((list.get(i).get(1).toString() != null)?list.get(i).get(1).toString().trim():""):"";//题型
						String lquestionContent=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//题干
						String ltags=(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//标签
						String ltype=(colsize>5)?((list.get(i).get(5).toString() != null)?list.get(i).get(5).toString().trim():""):"";//类别
						String lmulQuestionMinChoosenNum="";//(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//多选题最小项,已取消
						String lmulQuestionMaxChoosenNum="";//(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//多选题最大项,已取消	

						if(lquestionType.equals("") ||/*空值*/
								(!lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) && /*单选题*/
										!lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) && /*多选题*/
										!lquestionType.equals(QuestionTypeName_enum.scalequestionName.getQuestionName()) && /*量表题*/
										!lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName()) &&/*问答题*/
										!lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) && /*简单单选题*/
										!lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) && /*简单多选题*/
										!lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/
										)){
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1845")+"</span>"+LangHelper.getMessage("auto_1846")+";&nbsp;&nbsp;";
							errorMsg+="<p>"+rowErrorMsg+"</p>";
							continue;
						}else if( colsize >= columDatasNum &&
								(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) ||  /*简单填空题*/
										lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) ||/*简单单选题*/
										lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) ||/*简单多选题*/
										lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName()) ||/*简单判断题*/
										lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/									
										)){

							simpleQuestionsPicByteArrMap.put(i, new ArrayList<Object>());
							for(int pi= columDatasNum-1;pi < colsize ;pi++) {
								Object cellValue=list.get(i).get(pi);								
								List<Object>  pictureArr=simpleQuestionsPicByteArrMap.get(i);
								pictureArr.add(cellValue);
							}							
						}

						if(lquestionContent.equals("")){
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1847")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
						}

						if(!ltags.equals("")){//标签，选填项，判断标签是否存在于数据字典中，多个标签之间用#分割	
							String[] strArray=ltags.trim().split("#");
							boolean tagsHasError=false;
							for(String str: strArray){
								if(!tagsMap.containsValue(str)){
									//									tagsHasError=true;
									//									rowWarnMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_TrainTag")+":"+str+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
									if(!str.isEmpty()){//不存在的标签则添加
										newTagSet.add(str);
									}
								} 
							}
//							if(tagsHasError){
//								list.get(i).set(4, "");
//							}
						}	
						else
						{
							rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""
									+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"
									+LangHelper.getMessage("1000_TrainTag")+"</span>"+LangHelper.getMessage("auto_1421")+";&nbsp;&nbsp;";

						}

						if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//判断多选题的最小项和最大项
							if(!lmulQuestionMinChoosenNum.equals("")){
								if(!lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1871")+"</span>"+lmulQuestionMinChoosenNum.trim()+""+LangHelper.getMessage("auto_1872")+"0"+LangHelper.getMessage("auto_1873")+";&nbsp;&nbsp;";
								}
							}
							if(!lmulQuestionMaxChoosenNum.equals("")){
								if(!lmulQuestionMaxChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1875")+"</span>"+lmulQuestionMaxChoosenNum.trim()+""+LangHelper.getMessage("auto_1872")+"0"+LangHelper.getMessage("auto_1873")+";&nbsp;&nbsp;";
								}else{//最大项符合大于0的整数格式
									if(!lmulQuestionMinChoosenNum.equals("") && lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){//最小项非空且符合大于0的整数格式
										//最小项不能对于最大项
										if(Integer.parseInt(lmulQuestionMinChoosenNum.trim()) > Integer.parseInt(lmulQuestionMaxChoosenNum.trim())){
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1884")+":"+lmulQuestionMinChoosenNum.trim()+""+LangHelper.getMessage("auto_1905")+":"+lmulQuestionMaxChoosenNum.trim()+";&nbsp;&nbsp;";
										}
									}
								}								
							}
							//多选题 只填了最小项但未填写最大项
							if(!lmulQuestionMinChoosenNum.equals("") && (lmulQuestionMaxChoosenNum.equals(""))){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1877")+";&nbsp;&nbsp;";
							}
							//多选题 只填了最大项但未填写最小项
							if(!lmulQuestionMaxChoosenNum.equals("") && (lmulQuestionMinChoosenNum.equals(""))){
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_23")+"</span>"+LangHelper.getMessage("auto_1878")+";&nbsp;&nbsp;";
							}								
						}
						if(!isImportQuestionnaire){//非导入问卷时需要判断类别
							if(!ltype.equals("")){	
								String[] strArray=ltype.trim().split(":");
								String code=strArray[0];
								if(!quireQuestionTypeMap.containsValue(code)){
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1667")+":"+code+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
								}
							}
//							else{
//								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1667")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
//							}
						}
						List<String> lchooseItem=new ArrayList<String>();//记录选项
						if( colsize > surveyChooseItemStartCol){
							for(int c=surveyChooseItemStartCol;c<colsize;c++){
								lchooseItem.add(list.get(i).get(c).toString().trim());
							}
							removeLastBlankInItem(lchooseItem);
						}
						if(lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) || /*单选题*/
								lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || /*多选题*/
								lquestionType.equals(QuestionTypeName_enum.scalequestionName.getQuestionName()) ||
								lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) || /*简单单选题*/
								lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) /*简单多选题*/
								){  /*量表题*/							
							for(int ii=0;ii<lchooseItem.size() && ii< 8;ii++){//判断选择题和量表题选项是否为空
								String item= String.valueOf(A2HStr.charAt(ii));
								if(lchooseItem.get(ii).equals("")){									
									rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_20")+""+item+"</span>"+LangHelper.getMessage("auto_1880")+";&nbsp;&nbsp;";
								}else{//选项非空
									if(lquestionType.equals(QuestionTypeName_enum.scalequestionName.getQuestionName())){//判断量表题的选项内容后是否添加#分值
										if(lchooseItem.get(ii).contains("#")){
											String[] itemContent=lchooseItem.get(ii).split("#");//使用#分隔选项内容
											if(	itemContent.length<2 ||  itemContent[1] == null ||  !itemContent[1].matches("^\\+?\\d+(\\.\\d+)?$")){//判断分值格式
												rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1906")+""+item+"</span>"+LangHelper.getMessage("auto_1907")+";&nbsp;&nbsp;";
											}
										}else{
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1906")+""+item+"</span>"+LangHelper.getMessage("auto_1908")+"#"+LangHelper.getMessage("auto_1909")+";&nbsp;&nbsp;";
										}
									}										 
								}
							}
							if(lchooseItem.size() < 2){//选项至少为两项
								rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+lquestionType+"</span>"+LangHelper.getMessage("auto_1882")+";&nbsp;&nbsp;";
							}else{
								if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//判断多选题的0<最小项<=最大项<=选项个数
									if(!lmulQuestionMinChoosenNum.equals("") && lmulQuestionMinChoosenNum.trim().matches("^\\+?[1-9][0-9]*$") && !lmulQuestionMaxChoosenNum.equals("") && lmulQuestionMaxChoosenNum.trim().matches("^\\+?[1-9][0-9]*$")){
										if(Integer.parseInt(lmulQuestionMinChoosenNum.trim()) > lchooseItem.size()){//最小项大于选项个数
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1883")+"</span>"+LangHelper.getMessage("auto_1884")+":"+ lmulQuestionMinChoosenNum.trim()+""+LangHelper.getMessage("auto_1885")+":"+lchooseItem.size()+";&nbsp;&nbsp;";
										}
										if(Integer.parseInt(lmulQuestionMaxChoosenNum.trim()) > lchooseItem.size()){//最大项大于选项个数
											rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1883")+"</span>"+LangHelper.getMessage("auto_1886")+":"+ lmulQuestionMaxChoosenNum.trim()+""+LangHelper.getMessage("auto_1885")+":"+lchooseItem.size()+";&nbsp;&nbsp;";
										}
									}
								}
							}
						}									
					}
					if(!rowErrorMsg.equals("")){
						errorMsg+="<p>"+rowErrorMsg+"</p>";
					}
					
					if(!rowWarnMsg.equals("")){
						warnMsg+="<p>"+rowWarnMsg+"</p>";
					}
					
				}catch(Exception e){
					e.printStackTrace();
					rowErrorMsg+=sheetName + "" + LangHelper.getMessage("auto_1451")+""+ row +""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1910")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}
			}
			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}
			
			//添加新标签
			if(newTagSet.size() > 0) {
	
				for(String tag : newTagSet) {								
					DataDictionaryItem start = new DataDictionaryItem();
					start.setName(tag);
					start.setSystemItem(false);
			        start.setStrDesc("");
			        
			        start.setoParent(dataTag);
			        dataTag.getDictionarySet().add(start);
					dao.save(start);	
					tagsMap.put(start.getId(), LangHelper.getMessage(request,tag));
				}
			}
			
			// 新模板类别
			if (newQuestionTypeMap.size() > 0) {
				for (Integer tag : newQuestionTypeMap.keySet()) {
					String tempType = newQuestionTypeMap.get(tag);
					if (StringUtils.isNotBlank(tempType)) {
						// 类别的层次结构和名称
						String[] typeList = tempType.split("/");
						String leafCode = updateScoreQuestionTypeTree(ExamQuestionTypeGID, typeList);
						list.get(tag).set(6, leafCode);    // 修改类别列并保存
					}
				}
				
				// 新增编码添加到试题map
 				List<CommTree> schildListNew = new ArrayList<CommTree>(); 
				oRoot.getAllChildrenList(schildListNew);
				for (CommTree tree: schildListNew) {
					scoreQuestionTypeMap.put(tree.getId(), tree.getCode());
				}
			}
			
			//判断是否为简单类型的题目，然后根据开始和结束字符,以及图片数组替换相应的图片位置。
 			for(int i = 0; i< list.size();i++) {
				rowErrorMsg="";
				rowWarnMsg="";
				int colsize=list.get(i).size();//列数
				String lquestionType=(colsize>1)?((list.get(i).get(1).toString() != null)?list.get(i).get(1).toString().trim():""):"";//题型
				String lquestionContent=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//题干
				
				if( colsize >= columDatasNum &&
						(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) ||  /*简单填空题*/
								lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName()) ||/*简单单选题*/
								lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName()) ||/*简单多选题*/
								lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName()) ||/*简单判断题*/
								lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName()) /*简单问答题*/									
								)){

					List<Object> picArr=simpleQuestionsPicByteArrMap.get(i);
					
					String newTitle =CommonHelper.createPicturePlugs(lquestionContent,picArr,startPicTag,endPicTag,distributionBase);
					list.get(i).set(3, newTitle);//修改题干内容
					
					
					if(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName())) {//简单填空题还需要重新赋值
						List<Map<String, String>> dataArr=simpleFilllQuestionTag.get(i);
						String lscore="0";
						if(!isSurveyQuestion){//非调查题
 							lscore=(colsize>7)?((list.get(i).get(7).toString() != null)?list.get(i).get(7).toString().trim():""):"0";//分值
						}
						simpleFilllQuestionContentPlugsMap.put(i,CommonHelper.createAnswerPlugsInTargetPositions(newTitle, startTag, endTag,lscore,dataArr.size()));//添加修改后的题干
						
					} 						
					 						
				}
				
				

			}
			
			Map<Integer, Question> codeRequestDataMap =new HashMap<Integer,Question>();//记录导入题目的行号和问题
			
			for(int i = 0; i< list.size();i++) {		//获取每行数据
				int colsize=list.get(i).size();//获取行列数
				String lcode="";//编码
				String lquestionType="";//题型
				String lquestionContent="";//题干
				String lquestiondiff="";//难度
				String lscore="";//分值
				String lmulQuestionMinChoosenNum="";//多选题最小项
				String lmulQuestionMaxChoosenNum="";//多选题最大项	
				String lanswer="";//答案
				String lshowCondition="";//显示条件
				String lremark="";//标题
				String lresolve ="";//解析
				String ltags="";//标签
				String lpreQuestions="";//前置题目
				String lanswerType="";//答案类型
				String ltype="";//类别
				String ltitle="";//备注
				List<String> lchooseItem=new ArrayList<String>();//记录选项
				String lscoreStragy="";//多选题得分策略
				String lmultiScore="";//多选题多选得分
				
				JSONObject tagjson=trainWebServer.queryTags(request);//添加tag项，这里查询所有的tag标签
				
				if(!isSurveyQuestion){//非调查题 
					lcode=(colsize>0)?((list.get(i).get(0).toString() != null)?list.get(i).get(0).toString().trim():""):"";//编码
					lquestionType=(colsize>1)?((list.get(i).get(1).toString() != null)?list.get(i).get(1).toString().trim():""):"";//题型
					lremark=(colsize>2)?((list.get(i).get(2).toString() != null)?list.get(i).get(2).toString().trim():""):"";//标题
					lquestionContent=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//题干
					lquestiondiff=(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//难度
					ltags=(colsize>5)?((list.get(i).get(5).toString() != null)?list.get(i).get(5).toString().trim():""):"";//标签
					ltype=(colsize>6)?((list.get(i).get(6).toString() != null)?list.get(i).get(6).toString().trim():""):"";//类别
					lscore=(colsize>7)?((list.get(i).get(7).toString() != null)?list.get(i).get(7).toString().trim():""):"";//分值
					lpreQuestions=(colsize>8)?((list.get(i).get(8).toString() != null)?list.get(i).get(8).toString().trim():""):"";//前置题目
					//lmulQuestionMinChoosenNum=(colsize>6)?((list.get(i).get(6).toString() != null)?list.get(i).get(6).toString().trim():""):"";//多选题最小项
					//lmulQuestionMaxChoosenNum=(colsize>7)?((list.get(i).get(7).toString() != null)?list.get(i).get(7).toString().trim():""):"";//多选题最大项	
					lanswerType=(colsize>9)?((list.get(i).get(9).toString() != null)?list.get(i).get(9).toString().trim():""):"";//答案类型
					lanswer=(colsize>10)?((list.get(i).get(10).toString() != null)?list.get(i).get(10).toString().trim():""):"";//答案
					lshowCondition=(colsize>11)?((list.get(i).get(11).toString() != null)?list.get(i).get(11).toString().trim():""):"";//显示条件
					
					lscoreStragy=(colsize>12)?((list.get(i).get(12).toString() != null)?list.get(i).get(12).toString().trim():""):"";//多选题得分策略
					lmultiScore =(colsize>13)?((list.get(i).get(13).toString() != null)?list.get(i).get(13).toString().trim():""):"";//多选题多选得分		
					
					ltitle=(colsize>14)?((list.get(i).get(14).toString() != null)?list.get(i).get(14).toString().trim():""):"";//备注
					lresolve =(colsize>15)?((list.get(i).get(15).toString() != null)?list.get(i).get(15).toString().trim():""):"";//解析					
					
					if( colsize > chooseItemStartCol){
						for(int c=chooseItemStartCol;c<colsize;c++){
							lchooseItem.add(list.get(i).get(c).toString().trim());
						}
						removeLastBlankInItem(lchooseItem);//这里添加对最后一个元素的空格判断若是空格则会退到最近的单元格
					}
				}else{//调查题
					lcode=(colsize>0)?((list.get(i).get(0).toString() != null)?list.get(i).get(0).toString().trim():""):"";//编码
					lquestionType=(colsize>1)?((list.get(i).get(1).toString() != null)?list.get(i).get(1).toString().trim():""):"";//题型
					lremark=(colsize>2)?((list.get(i).get(2).toString() != null)?list.get(i).get(2).toString().trim():""):"";//标题
					lquestionContent=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//题干
					ltags=(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//标签
					ltype=(colsize>5)?((list.get(i).get(5).toString() != null)?list.get(i).get(5).toString().trim():""):"";//标签
					//lmulQuestionMinChoosenNum=(colsize>3)?((list.get(i).get(3).toString() != null)?list.get(i).get(3).toString().trim():""):"";//多选题最小项
					//lmulQuestionMaxChoosenNum=(colsize>4)?((list.get(i).get(4).toString() != null)?list.get(i).get(4).toString().trim():""):"";//多选题最大项	
					ltitle=(colsize>6)?((list.get(i).get(6).toString() != null)?list.get(i).get(6).toString().trim():""):"";//备注
					if( colsize > surveyChooseItemStartCol){
						for(int c=surveyChooseItemStartCol;c<colsize;c++){
							lchooseItem.add(list.get(i).get(c).toString().trim());
						}
						removeLastBlankInItem(lchooseItem);//这里添加对最后一个元素的空格判断若是空格则会退到最近的单元格
					}
				}
				
				if(lquestionType.equals("")){//题型为空，提示导入失败
					return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1911")+"</span>"+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1912")+"</p>");
				}
				
				if(lquestionType.equals(QuestionTypeName_enum.selectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simpleselectquestionName.getQuestionName())){//单选题

					JSONObject jsonObject=new JSONObject();
					JSONArray jsonArray=new JSONArray();
					for(int index=0;index<lchooseItem.size() && index<8;index++){//构建各个选项						
						JSONObject jobj=new JSONObject();
						jobj.put("title", lchooseItem.get(index));//选项内容						
						String uuid32 =UUID.randomUUID().toString().replace("-", "");
						jobj.put("id", uuid32);//选项ID
						jobj.put("no", String.valueOf(A2HStr.charAt(index)));//选项类“A、B、C...”
						if(!isSurveyQuestion){
							if(A2HStr.indexOf(lanswer) == index){
								//jsonObject.put("picked", uuid32);//选项答案的ID,这里的ID可能为空，调查题库不需要添加答案
								jsonObject.put("picked", lanswer);
							}
						}
						jsonArray.add(jobj);			
					}
					jsonObject.put("code", lcode);
					jsonObject.put("items", jsonArray);
					jsonObject.put("title", lquestionContent);//问题题干
					jsonObject.put("questiondesc", lremark);//问题标题
					jsonObject.put("topic", ltitle);//问题备注
					jsonObject.put("analyze", lresolve);//问题解析

					String code[]=ltype.split(":");
					if(!isSurveyQuestion){
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",ExamQuestionTypeGID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, code[0]));//类别
						}
					}else{
						
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",QuestionnaireTypeID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(quireQuestionTypeMap, code[0]));//类别
						}						
 					}
					String diffictStatus="";			
					if(!isSurveyQuestion){
						if(lquestiondiff.equals(LangHelper.getMessage("4000_easy"))){ /*简单*/
							diffictStatus="0";
						}else if(lquestiondiff.equals(LangHelper.getMessage("4000_general"))){ /*一般*/
							diffictStatus="1";
						}else if(lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))){ /*困难*/
							diffictStatus="2";
						}
						jsonObject.put("difficult", diffictStatus);//难易程度，这里要"0,1,2"
						if(!lscore.equals("")){//分值
							jsonObject.put("score", lscore);
						}
						
						
						if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){ /*简单类型*/
							jsonObject.put("answertype", "0");
							jsonObject.put("complexAnswer", "");
						}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_complex_type"))){ /*复杂类型*/
							jsonObject.put("answertype", "1");
							if(!lanswer.equals("")){//复杂类型的答案
								jsonObject.put("complexAnswer", lanswer);
							}else{
								jsonObject.put("complexAnswer", "");
							}
						}
						if(!lpreQuestions.equals("")){//前置题目
							jsonObject.put("perAnswer", lpreQuestions);
						}else{
							jsonObject.put("perAnswer", "");
						}					
					}else{
						jsonObject.put("difficult", "0");//调查题此项为0
					}
					
					JSONObject tempTag=tagjson;
					if(!ltags.isEmpty()){			
						JSONArray tags=new JSONArray();
						for(String str: ltags.split("#")){
							String key=(String) CommonHelper.getMapFirstKeyByValue(tagsMap,str);
							if(key != null){
								tags.add(key);
							}
						}			
						tempTag.put("values", tags);					
					}
					jsonObject.put("tag", tempTag);
					
					Map<String, Object> map=new HashMap<>();
					map.put("data", jsonObject);
					 //addRepositorySingleQuestion(new ParameterRequestWrapper(request, map));//添加参数data到重写的request中
					map.put("from", "fromImport");
					SingleSelectQuestion question=new SingleSelectQuestion();
					addRepositorySingleQuestionInner(new ParameterRequestWrapper(request, map),question);
					codeRequestDataMap.put(i, question);
				}else if(lquestionType.equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplemulselectquestionName.getQuestionName())){//多选题
													
					JSONObject jsonObject=new JSONObject();
					JSONArray jsonArray=new JSONArray();
					JSONArray jsonPickedArray=new JSONArray();
					for(int index=0;index<lchooseItem.size() && index<8;index++){//构建各个选项						
						JSONObject jobj=new JSONObject();
						jobj.put("title", lchooseItem.get(index));//选项内容						
						String uuid32 =UUID.randomUUID().toString().replace("-", "");
						jobj.put("id", uuid32);//选项ID
						String intemNo=String.valueOf(A2HStr.charAt(index));
						jobj.put("no",intemNo );//选项类“A、B、C...”
						if(!isSurveyQuestion){
							if(lanswer.contains(intemNo)){//判断答案中是否包含该选项名
								//jsonPickedArray.add(uuid32);//选项答案的ID,这里的ID可能为空，调查题库不需要添加答案
								jsonPickedArray.add(intemNo);
							}
						}
						jsonArray.add(jobj);			
					}
					jsonObject.put("code", lcode);
					jsonObject.put("pickedAnswers", jsonPickedArray);//问题正确答案对应的选项ID
					jsonObject.put("items", jsonArray);
					jsonObject.put("title", lquestionContent);//问题题干
					jsonObject.put("questiondesc", lremark);//问题标题
					jsonObject.put("topic", ltitle);//问题备注
					jsonObject.put("minitems", lmulQuestionMinChoosenNum.equals("")?"0":lmulQuestionMinChoosenNum);//问题最小项
					jsonObject.put("maxitems", lmulQuestionMaxChoosenNum.equals("")?"0":lmulQuestionMaxChoosenNum);//问题最大项
					jsonObject.put("analyze", lresolve);//问题解析

					String code[]=ltype.split(":");
					if(!isSurveyQuestion){
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",ExamQuestionTypeGID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, code[0]));//类别
						}
					}else{
						
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",QuestionnaireTypeID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(quireQuestionTypeMap, code[0]));//类别
						}						
 					}
					String diffictStatus="";
					if(lquestiondiff.equals(LangHelper.getMessage("4000_easy"))){ /*简单*/
						diffictStatus="0";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_general"))){ /*一般*/
						diffictStatus="1";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))){ /*困难*/
						diffictStatus="2";
					}
					if(!isSurveyQuestion){
						jsonObject.put("difficult", diffictStatus);//难易程度，这里要"0,1,2"
						if(!lscore.equals("")){//分值
							jsonObject.put("score", lscore);
						}
						if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){ /*简单类型*/
							jsonObject.put("answertype", "0");
							jsonObject.put("complexAnswer", "");
						}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_complex_type"))){ /*复杂类型*/
							jsonObject.put("answertype", "1");
							if(!lanswer.equals("")){//复杂类型的答案
								jsonObject.put("complexAnswer", lanswer);
							}else{
								jsonObject.put("complexAnswer", "");
							}
						}
						if(!lpreQuestions.equals("")){//前置题目
							jsonObject.put("perAnswer", lpreQuestions);
						}else{
							jsonObject.put("perAnswer", "");
						}		
						
						String strategy="";
						if(lscoreStragy.equals(LangHelper.getMessage("z_0445"))) {
							strategy="0";
						}else if(lscoreStragy.equals(LangHelper.getMessage("z_0446"))) {
							strategy="1";
						}else if(lscoreStragy.equals(LangHelper.getMessage("z_0447"))) {
							strategy="2";
						}
						jsonObject.put("strategy", strategy);//得分策略
						if(strategy.equals("1")) {
							jsonObject.put("strategyScore", lmultiScore);//多选得分
						}

						
					}else{
						jsonObject.put("difficult", "0");//调查题此项为0
					}
					
					JSONObject tempTag=tagjson;
					if(!ltags.isEmpty()){			
						JSONArray tags=new JSONArray();
						for(String str: ltags.split("#")){
							String key=(String) CommonHelper.getMapFirstKeyByValue(tagsMap,str);
							if(key != null){
								tags.add(key);
							}
						}			
						tempTag.put("values", tags);					
					}
					jsonObject.put("tag", tempTag);
					
					Map<String, Object> map=new HashMap<>();
					map.put("data", jsonObject);
//				    addRepositoryMultipleQuestion(new ParameterRequestWrapper(request,map));//添加参数data到重写的request中	
					map.put("from", "fromImport");
					MultSelectQuestion question=new MultSelectQuestion();
					addRepositoryMultipleQuestionInner(new ParameterRequestWrapper(request, map),question);
					codeRequestDataMap.put(i, question);
				}else if(lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName()) ){//填空题和简单填空题

					JSONObject jsonObject=new JSONObject();
					JSONArray jsonArray=new JSONArray();
					
					int lfillquestionNums=0;
					JSONArray fillItemListJsonArray=new JSONArray();
					String newTile="";
					
					if(lquestionType.equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())) {
						JSONArray questionHTMLJSONArray= fillQuestionTitleHTMLJArrMap.get(i);//CommonHelper.getJsonArrFromHTML(lquestionContent);

						lfillquestionNums=questionHTMLJSONArray.size();

						//替换原来的答案项input标签
						for(int index=0;index<lfillquestionNums;index++){//这里只修改了其中的id,由于去掉了选项所以其他标签属性未改变
							JSONObject obj=questionHTMLJSONArray.getJSONObject(index);
							String preid=obj.getString("id");
							obj.put("id",  UUID.randomUUID().toString().replace("-", ""));//重新设置答案项id
							obj.put("preid", preid);//原来的id,用于替换input标签使用		
							fillItemListJsonArray.add(obj);
						}
						newTile=CommonHelper.setHTMLAttrFromJSON(lquestionContent, fillItemListJsonArray);
 					}else if(lquestionType.equals(QuestionTypeName_enum.simplefillQuestionName.getQuestionName())) {
 
					 
 						fillItemListJsonArray =  CommonHelper.getJsonArrFromHTML(simpleFilllQuestionContentPlugsMap.get(i));

						lfillquestionNums= fillItemListJsonArray != null ? fillItemListJsonArray.size() : 0;
						
						newTile=simpleFilllQuestionContentPlugsMap.get(i);
 					}
					jsonObject.put("title", newTile);
					 
					 
					 jsonObject.put("code", lcode);
				   //添加过滤网页字符
				   String filterTagText=CommonHelper.Html2Text(jsonObject.getString("title"));
				   jsonObject.put("filterTagText", filterTagText);////填空题内容题干
				   String code[]=ltype.split(":");
				   if(!isSurveyQuestion){
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",ExamQuestionTypeGID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, code[0]));//类别
						}
					}else{
						
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",QuestionnaireTypeID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(quireQuestionTypeMap, code[0]));//类别
						}						
					}
					
					/*for(int index=0;index<lchooseItem.size() && index<8;index++){*///构建各个答案项				
				   for(int index=0;index<lfillquestionNums;index++){
						JSONObject jobj=new JSONObject();		

						//根据答案项类型，构造各个答案项的json
						JSONObject questionObj= fillItemListJsonArray.getJSONObject(index);
						if(questionObj.get("class") != null){
							if(questionObj.get("class").equals("answerplugin")){//填空类型的答案
								jobj.put("id", getValueFromJSON(questionObj, "id"));//答案项ID
								jobj.put("type", "1");//答案项类型
								jobj.put("answer", getValueFromJSON(questionObj, "answer").replaceAll("\"", "&quot;"));//答案项答案
								jobj.put("no", getValueFromJSON(questionObj, "no"));//答案项顺序
								jobj.put("score", getValueFromJSON(questionObj, "score"));//答案项得分
								jobj.put("code", getValueFromJSON(questionObj, "code"));//答案项编码
								jobj.put("defaultshow", getValueFromJSON(questionObj, "defaultshow").replaceAll("\"", "&quot;"));//默认显示项
								jobj.put("peranswer", getValueFromJSON(questionObj, "peranswer"));//答案项
							}else if(questionObj.get("class").equals("answerlistplugin")){//列表类型的答案
								jobj.put("id", getValueFromJSON(questionObj, "id"));//答案项ID
								jobj.put("type", "2");//答案项类型
								jobj.put("answer", getValueFromJSON(questionObj, "answer").replaceAll("\"", "&quot;"));//答案项答案
								jobj.put("no", getValueFromJSON(questionObj, "no"));//答案项顺序
								jobj.put("score", getValueFromJSON(questionObj, "score"));//答案项得分
								jobj.put("code", getValueFromJSON(questionObj, "code"));//答案项编码
								jobj.put("peranswer", getValueFromJSON(questionObj, "peranswer"));//答案项
								jobj.put("answerlist", getValueFromJSON(questionObj, "answerlist"));//列表项
								jobj.put("defaultshow", getValueFromJSON(questionObj, "defaultshow").replaceAll("\"", "&quot;"));//列表项
							}else if(questionObj.get("class").equals("answerCheckBoxplugin")){//复选框类型的答案						
								jobj.put("id", getValueFromJSON(questionObj, "id"));//答案项ID
								jobj.put("type", "3");//答案项类型
								jobj.put("answer", getValueFromJSON(questionObj, "answer").replaceAll("\"", "&quot;"));//答案项答案
								jobj.put("no", getValueFromJSON(questionObj, "no"));//答案项顺序
								jobj.put("score", getValueFromJSON(questionObj, "score"));//答案项得分
								jobj.put("code", getValueFromJSON(questionObj, "code"));//答案项编码
								jobj.put("peranswer", getValueFromJSON(questionObj, "peranswer"));//答案项
								jobj.put("answerlist", getValueFromJSON(questionObj, "answerlist"));//列表项
								jobj.put("defaultshow", getValueFromJSON(questionObj, "defaultshow").replaceAll("\"", "&quot;"));//列表项
							}
						}
						
						
						jsonArray.add(jobj);			
					}
					jsonObject.put("answer", jsonArray);//问题答案项（包括答案和分值）
					
					jsonObject.put("questiondesc", lremark);//问题标题
					jsonObject.put("topic", ltitle);//问题备注
					jsonObject.put("analyze", lresolve);//问题解析
					String diffictStatus="";
					if(lquestiondiff.equals(LangHelper.getMessage("4000_easy"))){ /*简单*/
						diffictStatus="0";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_general"))){ /*一般*/
						diffictStatus="1";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))){ /*困难*/
						diffictStatus="2";
					}
					jsonObject.put("difficult", diffictStatus);//难易程度，这里要"0,1,2"
					jsonObject.put("refShowList", "");
					//显示项
					if(!lshowCondition.equals("")){//判断填空题中的显示条件格式是否正确：refCode:关联题目编码##refValue:关联题目值
									
						if(CommonHelper.isJsonArray(lshowCondition)){//判断显示是否为json格式
							jsonObject.put("refShowList",lshowCondition);
						}else{
							String[] arr=lshowCondition.trim().split("##");
							if(arr.length == 2 &&  arr[0].contains("refCode:") && arr[1].contains("refValue:" )){
								jsonObject.put("showRefCode",  arr[0].replaceAll("refCode:", ""));//显示条件关联题目编码
								jsonObject.put("showRefValue", arr[1].replaceAll("refValue:", ""));//显示条件关联题目值
							}
						}		
					
					} 
					
					//添加tag项，这里查询所有的tag标签
					JSONObject tempTag=tagjson;
					if(!ltags.isEmpty()){			
						JSONArray tags=new JSONArray();
						for(String str: ltags.split("#")){
							String key=(String) CommonHelper.getMapFirstKeyByValue(tagsMap,str);
							if(key != null){
								tags.add(key);
							}
						}			
						tempTag.put("values", tags);					
					}
					jsonObject.put("tag", tempTag);				
					
					Map<String, Object> map=new HashMap<>();
					map.put("data", jsonObject);			
//					addRepositoryFillQuestion(new ParameterRequestWrapper(request,map));//添加参数data到重写的request中	
					map.put("from", "fromImport");
					FillQuestion question=new FillQuestion();
					addRepositoryFillQuestionInner(new ParameterRequestWrapper(request, map),question);
					codeRequestDataMap.put(i, question);
				}else if(lquestionType.equals(QuestionTypeName_enum.judgequestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simplejudgequestionName.getQuestionName())){//判断题

					JSONObject jsonObject=new JSONObject();
					jsonObject.put("code", lcode);
					jsonObject.put("title", lquestionContent);//问题题干
					jsonObject.put("analyze", lresolve);//问题解析
					jsonObject.put("questiondesc", lremark);//问题标题
					jsonObject.put("topic", ltitle);//问题备注
					String code[]=ltype.split(":");
					if(!isSurveyQuestion){
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",ExamQuestionTypeGID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, code[0]));//类别
						}
					}else{
						
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",QuestionnaireTypeID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(quireQuestionTypeMap, code[0]));//类别
						}						
 					}
					String isrightStatus="";
					if(lanswer.equals(LangHelper.getMessage("4000_false"))){ /*错误*/
						isrightStatus="0";
					}else if(lanswer.equals(LangHelper.getMessage("4000_true"))){ /*正确*/
						isrightStatus="1";
					}
					jsonObject.put("isright", isrightStatus);//难易程度，这里要"0,1,2"									
					String diffictStatus="";
					if(lquestiondiff.equals(LangHelper.getMessage("4000_easy"))){ /*简单*/
						diffictStatus="0";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_general"))){ /*一般*/
						diffictStatus="1";
					}else if(lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))){ /*困难*/
						diffictStatus="2";
					}					
					jsonObject.put("difficult", diffictStatus);//难易程度，这里要"0,1,2"
					if(!lscore.equals("")){//分值
						jsonObject.put("score", lscore);
					}
					
					if(lanswerType.equals(LangHelper.getMessage("4000_answer_simple_type"))){ /*简单类型*/
						jsonObject.put("answertype", "0");
						jsonObject.put("complexAnswer", "");
					}else if(lanswerType.equals(LangHelper.getMessage("4000_answer_complex_type"))){ /*复杂类型*/
						jsonObject.put("answertype", "1");
						if(!lanswer.equals("")){//复杂类型的答案
							jsonObject.put("complexAnswer", lanswer);
						}else{
							jsonObject.put("complexAnswer", "");
						}
					}
					if(!lpreQuestions.equals("")){//前置题目
						jsonObject.put("perAnswer", lpreQuestions);
					}else{
						jsonObject.put("perAnswer", "");
					}	
					
					
					
					JSONObject tempTag=tagjson;
					if(!ltags.isEmpty()){			
						JSONArray tags=new JSONArray();
						for(String str: ltags.split("#")){
							String key=(String) CommonHelper.getMapFirstKeyByValue(tagsMap,str);
							if(key != null){
								tags.add(key);
							}
						}			
						tempTag.put("values", tags);					
					}
					jsonObject.put("tag", tempTag);
					
					Map<String, Object> map=new HashMap<>();
					map.put("data", jsonObject);
//					addRepositoryJudgeQuestion(new ParameterRequestWrapper(request, map));//添加参数data到重写的request中
					map.put("from", "fromImport");
					JudgeQuestion question=new JudgeQuestion();
					addRepositoryJudgeQuestionInner(new ParameterRequestWrapper(request, map),question);
					codeRequestDataMap.put(i, question);
				}else if(lquestionType.equals(QuestionTypeName_enum.essayquestionName.getQuestionName()) || lquestionType.equals(QuestionTypeName_enum.simpleessayquestionName.getQuestionName())){//问答题
					JSONObject jsonObject=new JSONObject();
					jsonObject.put("code", lcode);
					jsonObject.put("title", lquestionContent);//问题题干					
					jsonObject.put("questiondesc", lremark);//问题标题
					jsonObject.put("topic", ltitle);//问题备注
					String code[]=ltype.split(":");
					if(!isSurveyQuestion){
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",ExamQuestionTypeGID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, code[0]));//类别
						}
					}else{
						
						if(code[0].trim().isEmpty()) {
							jsonObject.put("qtypeid",QuestionnaireTypeID);//类别
						}else {
							jsonObject.put("qtypeid",CommonHelper.getMapFirstKeyByValue(quireQuestionTypeMap, code[0]));//类别
						}						
 					}
					if(!isSurveyQuestion){
						jsonObject.put("analyze", lresolve);//问题解析
						jsonObject.put("score", lscore.equals("")?"0":lscore);//分值
						String diffictStatus="";
						if(lquestiondiff.equals(LangHelper.getMessage("4000_easy"))){ /*简单*/
							diffictStatus="0";
						}else if(lquestiondiff.equals(LangHelper.getMessage("4000_general"))){ /*一般*/
							diffictStatus="1";
						}else if(lquestiondiff.equals(LangHelper.getMessage("4000_difficult"))){ /*困难*/
							diffictStatus="2";
						}
						jsonObject.put("difficult", diffictStatus);//难易程度，这里要"0,1,2"
						if(!lscore.equals("")){//分值
							jsonObject.put("score", lscore);
						}
					}
					
					JSONObject tempTag=tagjson;
					if(!ltags.isEmpty()){			
						JSONArray tags=new JSONArray();
						for(String str: ltags.split("#")){
							String key=(String) CommonHelper.getMapFirstKeyByValue(tagsMap,str);
							if(key != null){
								tags.add(key);
							}
						}			
						tempTag.put("values", tags);					
					}
					jsonObject.put("tag", tempTag);
					
					Map<String, Object> map=new HashMap<>();
					map.put("data", jsonObject);
//					addRepositoryEssayQuestion(new ParameterRequestWrapper(request, map));//添加参数data到重写的request中
					map.put("from", "fromImport");
					EssayQuestion question=new EssayQuestion();
					addRepositoryEssayQuestionInner(new ParameterRequestWrapper(request, map),question);
					codeRequestDataMap.put(i, question);
				}/*else if(lquestionType.equals(QuestionTypeName_enum.scalequestionName.getQuestionName())){//量表题					 
				}*/
			}	
			
			//处理codeRequestDataMap
			String parentID=request.getParameter("id");
			Map<String,Question> mesgMap=new HashMap<String,Question>();
			
			for(Integer  index : codeRequestDataMap.keySet()){
				mesgMap.put(codeRequestDataMap.get(index).getCode(), codeRequestDataMap.get(index));
			}
			
 			//将题目统一保存对应parentType的位置
			saveQuestion(parentID, parentType,mesgMap , true);
			this.redisStringUtil.delete("DataCenter_questionTagDistribution");
			
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}

		
		if(warnMsg.isEmpty()){
			return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
		}else{
     		return OperResult.CreateResult(OperResult.Success, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("z_0102")+"</span></p>"+warnMsg);
		}
		
	}
	
	//去除空格对选项的影响，从最后一个数据可以比较，若为空，则比较前一个，直到不为空
	private void removeLastBlankInItem(List<String> lchooseItem) {
		if(lchooseItem.size() == 0){
			return;
		}
		if(lchooseItem.size() > 8 ||  lchooseItem.get(lchooseItem.size()-1).trim().isEmpty()){//判断集合中最后一个元素是否为空
			lchooseItem.remove(lchooseItem.size()-1);//删除该位置的元素
			removeLastBlankInItem(lchooseItem);
		}else{
			return;
		}
	}

	//导出题目数据到文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportQuestionsDataFile(HttpServletRequest request) throws IOException {		
		//1:读取数据库中的数据库
		List<Question> questionList = new ArrayList<Question>();
		
		boolean  expQuestionType=request.getParameter("expQuestionType") != null && request.getParameter("expQuestionType").equals("0") ? true : false ;//题目类型，true表示简单类型
		String parentID=request.getParameter("id");
		String parentType=request.getParameter("type");
		
		String answerplugin="answerplugin";//填空项标签
		String answerlistplugin="answerlistplugin";//列表项标签
		String answerCheckBoxplugin="answerCheckBoxplugin";//复选框标签		
		String startStr="<input", endStr=" />";
		String listStartStrP="list=\"", listEndP="\"";
		String checkStartStrP="checkbox=\"", checkEndP="\"";
		String idStartStrP="id=\"", idEndP="\"";
		

		/*if(parentType!=null&&!parentType.isEmpty()) {
			if(parentType.equals( "forexam" ))//考试
			{
				Examination examination=examinationDao.findById(parentID);
				questionList=examination.getQuestionList();
				//sourceName=""+LangHelper.getMessage("examinationtask")+"";
			}
			if(parentType.equals( "forCourse" ))//课程
			{
				Course course=courseDao.findById(parentID);
				questionList=course.getQuestionList();
				//sourceName=""+LangHelper.getMessage("4000_30")+"";
			}
			if(parentType.equals( "forCourseNaire" ))//问卷
			{
				Course course=courseDao.findById(parentID);
				questionList=course.getQuestionnaireQuestionList();
				//sourceName=""+LangHelper.getMessage("4000_00")+"";
			}
			
			if(parentType.equals( "forNaire" ))//问卷
			{
				Questionnaire questionnaire=questionnaireDao.findById(parentID);
				questionList=questionnaire.getQuestionList();
				//sourceName=""+LangHelper.getMessage("4000_00")+"";
			}
			else if(parentType.equals( "forresource" )){//培训资源计分题
				questionList = questionDao.findByHQL("from Question where questionType_Enum=1");
				//sourceName=""+LangHelper.getMessage("3000_97")+"";
			}
			else if(parentType.equals( "forInquiryresource" )){//培训资源调查题
				questionList = questionDao.findByHQL("from Question where questionType_Enum=2");
				//sourceName=""+LangHelper.getMessage("3000_97")+"";
			}
		}else {//默认返回培训资源计分题
			questionList = questionDao.findByHQL("from Question where questionType_Enum=1");
			//sourceName=""+LangHelper.getMessage("3000_97")+"";
		}*/
		selectRepositoryQuestionInner(request,questionList,"");
		

		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();			
		Boolean isSurveyQuestion=false;//判断是否为调查题
		if(parentType.equals( "forexam" ) || parentType.equals( "forCourse" ) || parentType.equals( "forresource" ) || parentType.equals("forlevel") || parentType.equals("forCompetition"))//考试、课程、计分题库、竞赛的导入模板
		{
			isSurveyQuestion=false;
		}
		else{//其他类型，如调查题库的导出
			isSurveyQuestion=true;
		}
		
		int columDatasNum=25;
		if(isSurveyQuestion) {
			columDatasNum=16;
		} 
		
		String fillQuestionLine="___";//填空题的下划线
		String A2HStr="ABCDEFGH";
		
		Map<String,String> tagsMap=new HashMap<String,String>();//存储标签中数据项的<code,name>键值对
		//获取各标签数组
		List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
		DataDictionaryClass dataTag = dao.findById(TrainMgrDic_enum.TrainTagID.toString(), DataDictionaryClass.class);
		dataTag.getAllChild(oList);	
		for (DataDictionaryItem dataDictionaryItem : oList) {				
			tagsMap.put(dataDictionaryItem.getId(), CommonHelper.getDictionItemNameByID(request, dao, dataDictionaryItem.getId()));
		}
		
		
		for(Question question: questionList){			
			List<Object> li = new ArrayList<Object>();
			//设置每行数据			
			//根据各个题型分类作判断
			if(question.getTypeText() != null  && !question.getTypeText().equals("")){//题型不为空
				
				//将简单题型中的图片标签转化为{<>}格式和图片数组
				List<InputStream> inStreamSet=new ArrayList<InputStream>();
				String newTitle= question.getTitle() !=null ? question.getTitle().toString() :"";

				if(expQuestionType) {
					newTitle= CommonHelper.changeImgPlugs2Text(newTitle,inStreamSet,distributionBase);//.replaceAll("&lt;",'<'+ "").replaceAll("&gt;",'>'+"");
				}
				
				
				
				if(question.getTypeText().equals(QuestionTypeName_enum.selectquestionName.getQuestionName())){//单选题
					//编码
					li.add(question.getCode() != null ?question.getCode().toString() : "");
					//题型
					if(expQuestionType) {
						li.add( QuestionTypeName_enum.simpleselectquestionName.getQuestionName() );
					}else {
						li.add( QuestionTypeName_enum.selectquestionName.getQuestionName() );
					}
					//标题
					li.add(question.getQuestionDesc() != null ?question.getQuestionDesc().toString() : "");
					//题干
					if(expQuestionType) {
						li.add(newTitle !=null ? CommonHelper.Html2Text(newTitle) :"" );
					}else {
						li.add(newTitle !=null ? newTitle :"" );
					}
					if(!isSurveyQuestion){
						//难度
						li.add(question.getDifficult() !=null ? question.getQuestionText():"");
					}
					//标签
					String strTags="";
					int size=question.getTags().size();
					if(question.getTags() != null && question.getTags().size() >0){								
						for(int i=0;i<size-1;i++){
							strTags+=tagsMap.get(question.getTags().get(i).getId())+"#";
						}
						strTags +=tagsMap.get(question.getTags().get(size-1).getId());
					}			
					li.add(strTags);
					
					//类别
					CommTree type=question.getQuestionCommType();
					li.add(type!= null ? (type.getCode()!=null? type.getCode() : "") +":"+type.getName():"");				
					if(!isSurveyQuestion){	
						//分值
						li.add(String.valueOf((question.getScore())));
						//前置题目####
						li.add(question.getPerAnswer() !=null ? question.getPerAnswer().toString() :"");//前置题目
					}
					//多选题最小项
					//li.add("");
					//多选题最大项	
					//li.add("");
					SelectQuestion sq=(SelectQuestion)question;
					List<SelectItem> selectList=sq.getSelectItemList();
					if(!isSurveyQuestion){
						//答案类型####
						if( question.getAnswertype() == 0){//简单类型答案
							li.add(""+LangHelper.getMessage("4000_answer_simple_type")+"");
							try {
								//答案
								if(selectList == null){
									li.add("");
								}else{
									String itemNo="";
									for(SelectItem item : selectList){
										if(item.isPicked()){
											itemNo=item.getItemNo().toString();//获得答案
											break;//只有一个答案
										}
									}
									li.add(itemNo);
								}
							} catch (Exception e) {
								// TODO
							}
						}else{//复杂类型答案
							li.add(""+LangHelper.getMessage("4000_answer_complex_type")+"");
							li.add(question.getStandardAnswer() != null ? question.getStandardAnswer() : "" );
						}


						//显示条件####
						li.add("");


					}
					if(!isSurveyQuestion){//得分策略和多选得分
						li.add("");
						li.add("");
					}
					//备注
					li.add(question.getTopic() !=null ? question.getTopic().toString() :"" );
					if(!isSurveyQuestion){
						//解析
						li.add(question.getAnalyze() !=null ? question.getAnalyze().toString() :"");//解析为空
					}
					try {
						//选项记录
						if(selectList == null){
							li.add("");
						}else{
							for(SelectItem item : selectList){
								if(item != null){
									li.add(item.getTitle() != null ? item.getTitle().toString() : "");//答案默认是从选项ABC的顺序开始填写
								}else{
									li.add("");
								}
							}
						}
					} catch (Exception e) {
						// TODO
					}
				}else if(question.getTypeText().equals(QuestionTypeName_enum.mulselectquestionName.getQuestionName())){//多选题					
					MultSelectQuestion mq=(MultSelectQuestion)question;
					//编码
					li.add(question.getCode() != null ?question.getCode().toString() : "");
					//题型
					if(expQuestionType) {
						li.add( QuestionTypeName_enum.simplemulselectquestionName.getQuestionName() );
					}else {
						li.add( QuestionTypeName_enum.mulselectquestionName.getQuestionName() );
					}
					//标题
 					li.add(question.getQuestionDesc() !=null ? question.getQuestionDesc().toString() :"" );
					//题干
 					if(expQuestionType) {
 						li.add(newTitle !=null ? CommonHelper.Html2Text(newTitle) :"" );
					}else {
						li.add(newTitle !=null ? newTitle :"" );
					}
					if(!isSurveyQuestion){
						//难度
						li.add(question.getDifficult() !=null ? question.getQuestionText():"");
					}
					//标签
					String strTags="";
					int size=question.getTags().size();
					if(question.getTags() != null && question.getTags().size() >0){					
						for(int i=0;i<size-1;i++){
							strTags+=tagsMap.get(question.getTags().get(i).getId())+"#";
						}
						strTags +=tagsMap.get(question.getTags().get(size-1).getId());
					}			
					li.add(strTags);
					//类别
					CommTree type=question.getQuestionCommType();
					li.add(type!= null ? (type.getCode()!=null? type.getCode() : "") +":"+type.getName():"");				
					if(!isSurveyQuestion){
						//分值
						li.add(String.valueOf((question.getScore())));
						//前置题目####
						li.add(question.getPerAnswer() !=null ? question.getPerAnswer().toString() :"");//前置题目
					}
					//多选题最小项
					//li.add(mq.getMinItem() != 0 ? (String.valueOf(mq.getMinItem())): "");
					//多选题最大项	
					//li.add(mq.getMaxItem() != 0 ? (String.valueOf(mq.getMaxItem())): "");								
					List<SelectItem> selectList=mq.getSelectItemList();
					if(!isSurveyQuestion){
						//答案类型####
						
						if( question.getAnswertype() == 0){//简单类型答案
							li.add(""+LangHelper.getMessage("4000_answer_simple_type")+"");
							//第八列答案	
							if(selectList == null){
								li.add("");
							}else{
								String itemNo="";
								for(SelectItem item : selectList){
									if(item.isPicked()){
										itemNo +=item.getItemNo().toString();//获得答案
									}
								}
								li.add(itemNo);
							}		
							
						}else{//复杂类型答案
							li.add(""+LangHelper.getMessage("4000_answer_complex_type")+"");
							li.add(question.getStandardAnswer() != null ? question.getStandardAnswer() : "" );
						}				
						
						//显示条件####
						li.add("");
						
						
					}
					if(!isSurveyQuestion){//得分策略和多选得分
						
						Integer strategy=mq.getScoreStrategy();
						String strategyStr="";
						String mutiScore="";
						
						if(strategy != null) {
						
							switch (strategy) {
							case 0:{
								strategyStr=LangHelper.getMessage("z_0445");
								break;
							}
							case 1:{
								strategyStr=LangHelper.getMessage("z_0446");
								mutiScore=mq.getStrategyScore() != null ?String.valueOf(mq.getStrategyScore()) :"";
								break;
							}
							case 2:{
								strategyStr=LangHelper.getMessage("z_0447");
								break;
							}
							default:
								break;
							}
							
						}
						
						li.add(strategyStr);
						li.add(mutiScore);
						
						
						
						
					}
					//备注
					li.add(question.getTopic() != null ?question.getTopic().toString() : "");
					if(!isSurveyQuestion){
						//解析
						li.add(question.getAnalyze() !=null ? question.getAnalyze().toString() :"");//解析为空
					}
					//选项记录
					if(selectList == null){
						li.add("");
					}else{
						for(SelectItem item : selectList){
							if(item != null){
								li.add(item.getTitle() != null ? item.getTitle().toString() : "");//答案默认是从选项ABC的顺序开始填写
							}else{
								li.add("");
							}
						}
					}					
				}else if(question.getTypeText().equals(QuestionTypeName_enum.judgequestionName.getQuestionName())){//判断题
					JudgeQuestion jq=(JudgeQuestion)question;
					//编码
					li.add(question.getCode() != null ?question.getCode().toString() : "");
					//题型
					if(expQuestionType) {
						li.add(QuestionTypeName_enum.simplejudgequestionName.getQuestionName());
					}else {
						li.add(QuestionTypeName_enum.judgequestionName.getQuestionName());
					}
					//标题
					li.add(question.getQuestionDesc() !=null ? question.getQuestionDesc().toString() :"" );
					//题干
					if(expQuestionType) {
						li.add(newTitle !=null ? CommonHelper.Html2Text(newTitle) :"" );
					}else {
						li.add(newTitle !=null ? newTitle :"" );
					}
					//难度
					li.add(question.getDifficult() !=null ? question.getQuestionText():"");
					//标签
					String strTags="";
					int size=question.getTags().size();
					if(question.getTags() != null && question.getTags().size() >0){							
						for(int i=0;i<size-1;i++){
							strTags+=tagsMap.get(question.getTags().get(i).getId())+"#";
						}
						strTags +=tagsMap.get(question.getTags().get(size-1).getId());
					}			
					li.add(strTags);
					//类别
					CommTree type=question.getQuestionCommType();
					li.add(type!= null ? (type.getCode()!=null? type.getCode() : "") +":"+type.getName():"");				
					//分值
					li.add(String.valueOf((question.getScore())));
					//前置题目####
					li.add(question.getPerAnswer() !=null ? question.getPerAnswer().toString() :"");//前置题目
					
					//多选题最小项
					//li.add("");
					//多选题最大项	
					//li.add("");
                	//答案类型####
					if( question.getAnswertype() == 0){//简单类型答案
						li.add(""+LangHelper.getMessage("4000_answer_simple_type")+"");
						//答案				
						 li.add(jq.getStandardAnswer() != null ? (jq.getStandardAnswer().toString().equals("1") ? LangHelper.getMessage("4000_true") : LangHelper.getMessage("4000_false")):"");		
						
					}else{//复杂类型答案
						li.add(""+LangHelper.getMessage("4000_answer_complex_type")+"");
						li.add(question.getStandardAnswer() != null ? question.getStandardAnswer() : "" );
						
					}				
					

					//显示条件####
					li.add("");
					if(!isSurveyQuestion){//得分策略和多选得分
							li.add("");
							li.add("");
					}
					 //备注
					li.add(question.getTopic() != null ?question.getTopic().toString() : "");
					//解析
					li.add(question.getAnalyze() != null ? question.getAnalyze().toString() : "");//解析为空
					//选项记录
					 li.add("");	
				}else if(question.getTypeText().equals(QuestionTypeName_enum.fillQuestionName.getQuestionName())){//填空题
					FillQuestion fq=(FillQuestion)question;
					//编码
					li.add(question.getCode() != null ?question.getCode().toString() : "");
					//题型
					if(expQuestionType) {
						li.add(QuestionTypeName_enum.simplefillQuestionName.getQuestionName());
					}else {
						li.add(QuestionTypeName_enum.fillQuestionName.getQuestionName());
					}
					//标题
					li.add(question.getQuestionDesc() != null ?question.getQuestionDesc().toString() : "");
					//题干，对标签内容不做改动					
					String sourceTitle=newTitle !=null ? newTitle :"";
					//ss=ss.replaceAll("&quot;","\"");
					/*String startStr="<input", endStr="/input>";				
					while(true){
						StringBuffer sb=new StringBuffer(ss);
						int start=ss.indexOf(startStr);
						int end=ss.indexOf(endStr);
						if(start == -1 || end == -1){
							break;
						}
						sb.replace(start, end+endStr.length(),fillQuestionLine);
						ss=sb.toString();
					}*/	
					if(expQuestionType) {
						li.add(CommonHelper.changeFillQuestionContent2Text(sourceTitle));
					}else {
						li.add(sourceTitle);
					}
					
					
					
					//解析标题中的列表的选择项数据，复选框的选项数据，保存到集合fillQuestionSourceItemArray
					List<String> fillQuestionSourceItemArray=new ArrayList<String>();//填空题中每个答案项的数据，填空类型,列表类型，复选框数据
					List<String> fillQuestionSourceItemIDArray=new ArrayList<String>();//填空题中每个答案项的ID  ，后面答案列表中可能顺序与答案项不一致，所以通过ID进行选择
					JSONArray fillQuestionHTMLJSONArr=CommonHelper.getJsonArrFromHTML(sourceTitle);
					for(int index=0;index<fillQuestionHTMLJSONArr.size();index++ ){
						fillQuestionSourceItemIDArray.add(fillQuestionHTMLJSONArr.getJSONObject(index).getString("id"));
					}
					
					/*String temp=ss;
					while(true){//循环将所有列表项的数据添加到fillQuestionlistItemArray中
						StringBuffer sb=new StringBuffer(temp);
						int start=sb.indexOf(startStr);		
						int end= (start == -1) ? -1:start+sb.substring(start).indexOf(endStr);

						if(start == -1 || end == -1){//不包含列表项							
							break;
						}		

						String item=sb.substring(start+startStr.length(), end);//获取列表项
						
						//获取答案项id
						int iStartP=item.indexOf(idStartStrP);		
						int iEndP= (iStartP == -1) ? -1:iStartP+idStartStrP.length()+item.substring(iStartP+idStartStrP.length()).indexOf(idEndP);	
						if(iStartP == -1 || iEndP == -1){//不包含id=""							
							fillQuestionSourceItemIDArray.add("");
						}else{
							String s=item.substring(iStartP+idStartStrP.length(), iEndP);
							fillQuestionSourceItemIDArray.add(s);
						}
						
						
						
						if(item.contains(answerplugin)){
							fillQuestionSourceItemArray.add("");
						}else if(item.contains(answerlistplugin)){//获取list=",,,,"中的值
							int startP=temp.indexOf(listStartStrP);		
							int endP= (start == -1) ? -1:startP+listStartStrP.length()+temp.substring(startP+listStartStrP.length()).indexOf(listEndP);	
							if(start == -1 || end == -1){//不包含ist=",,,,"列表项							
								fillQuestionSourceItemArray.add("");
							}else{
								String s=sb.substring(startP+listStartStrP.length(), endP);
								fillQuestionSourceItemArray.add(s);
							}		
						}else if(item.contains(answerCheckBoxplugin)){//获取list=",,,,"中的值
							int startP=temp.indexOf(checkStartStrP);		
							int endP= (start == -1) ? -1:startP+checkStartStrP.length()+temp.substring(startP+checkStartStrP.length()).indexOf(checkEndP);	
							if(start == -1 || end == -1){//不包含ist=",,,,"列表项							
								fillQuestionSourceItemArray.add("");
							}else{
								String s=sb.substring(startP+checkStartStrP.length(), endP);
								fillQuestionSourceItemArray.add(s);
							}		
						}
						
						temp=sb.substring(end+endStr.length());
					}*/
					
					
					
					
					//难度
					li.add(question.getDifficult() !=null ? question.getQuestionText():"");
					//标签
					String strTags="";
					int size=question.getTags().size();
					if(question.getTags() != null && question.getTags().size() >0){								
						for(int i=0;i<size-1;i++){
							strTags+=tagsMap.get(question.getTags().get(i).getId())+"#";
						}
						strTags +=tagsMap.get(question.getTags().get(size-1).getId());
					}			
					li.add(strTags);
					//类别
					CommTree type=question.getQuestionCommType();
					li.add(type!= null ? (type.getCode()!=null? type.getCode() : "") +":"+type.getName():"");				
					//分值,填空题还需判断各个问题的分值，若各个问题的分值不同则用“分值1#分值2#分值3"的形式表示，若各个问题的分值相同，则分值=各个问题相同的分值*问题个数。
					if(expQuestionType) {
						List<FillQuestionItem> fqItemList=fq.getFillQuestionItemList();
						if(fqItemList == null || fqItemList.size() == 0){
							li.add("");
						}else{
							String combineStr="";
							//取出答案项中的各个得分，用#相连
							for(int item=0;item<fqItemList.size()-1;item++){
								combineStr +=String.valueOf(fqItemList.get(item).getScore())+"#";
							}
							double endScore=fqItemList.get(fqItemList.size()-1).getScore();
							combineStr+=String.valueOf(endScore);
							//判断各个各个答案项的分值是否相同
							if(fqItemList.size() == (combineStr.length() - combineStr.replace(String.valueOf(endScore), "").length())/String.valueOf(endScore).length()){//相同
								li.add(String.valueOf(endScore*fqItemList.size()));//相同则分值设置为相同的分值*问题项个数
							}else{//不同
								li.add(combineStr);
							}
						}	
					}else {
						li.add("");
					}

				
				
					//前置题目####
					li.add("");
					//多选题最小项
					//li.add("");
					//多选题最大项	
					//li.add("");
					//答案类型####
					li.add("");
					//答案				
					li.add("");
					//显示条件####
					String showJson=fq.getShowRefItemListJSONStr();
					if(showJson != null && !showJson.isEmpty()){
						li.add(showJson);
					}else if(fq.getShowRefCode() != null && !fq.getShowRefCode().isEmpty() && fq.getShowRefValue() != null && !fq.getShowRefValue().isEmpty()){						
						li.add("refCode:"+fq.getShowRefCode()+"##refValue:"+fq.getShowRefValue());
					}else{
						li.add("");
					}
					
					if(!isSurveyQuestion){//得分策略和多选得分
						li.add("");
						li.add("");
					}
					
					//备注
					li.add(question.getTopic() != null ?question.getTopic().toString() : "");
					//解析
					li.add(question.getAnalyze() != null ? question.getAnalyze().toString() : "");//解析为空
					//选项记录
					if(!expQuestionType)  {
						for(int index=0;index<fillQuestionHTMLJSONArr.size();index++ ){
							li.add( FillItemAnswerUtil.getCellcontentFromJSON(fillQuestionHTMLJSONArr.getJSONObject(index)));
						}
					}

					
					
					
					
				}else if(question.getTypeText().equals(QuestionTypeName_enum.essayquestionName.getQuestionName())){//问答题
					EssayQuestion eq=(EssayQuestion)question;
					//编码
					li.add(question.getCode() != null ?question.getCode().toString() : "");
					//题型
					if(expQuestionType) {
						li.add(QuestionTypeName_enum.simpleessayquestionName.getQuestionName());
					}else {
						li.add(QuestionTypeName_enum.essayquestionName.getQuestionName());
					}
					//标题
					li.add(question.getQuestionDesc() !=null ? question.getQuestionDesc().toString() :"" );
					//题干
					if(expQuestionType) {
						li.add(newTitle !=null ? CommonHelper.Html2Text(newTitle) :"" );
					}else {
						li.add(newTitle !=null ? newTitle :"" );
					}
					
					if(!isSurveyQuestion){
						//难度
						li.add(question.getDifficult() !=null ? question.getQuestionText():"");
					}
					//标签
					String strTags="";
					int size=question.getTags().size();
					if(question.getTags() != null && question.getTags().size() >0){							
						for(int i=0;i<size-1;i++){
							strTags+=tagsMap.get(question.getTags().get(i).getId())+"#";
						}
						strTags +=tagsMap.get(question.getTags().get(size-1).getId());
					}			
					li.add(strTags);
					//类别
					CommTree type=question.getQuestionCommType();
					li.add(type!= null ? (type.getCode()!=null? type.getCode() : "") +":"+type.getName():"");				
					if(!isSurveyQuestion){
						//分值
						li.add(String.valueOf(question.getScore()));
						//前置题目####
						li.add("");
						
						
					}
				
					
					//多选题最小项
					//li.add("");
					//多选题最大项	
					//li.add("");
					
					
				
					
					if(!isSurveyQuestion){
						
						//答案类型####
						li.add("");			
						
						//答案				
						li.add("");
						
						//显示条件####
						li.add("");
						
						li.add("");
						li.add("");
						
					}
					
					

					
					//备注
					li.add(question.getTopic() != null ?question.getTopic().toString() : "");
					if(!isSurveyQuestion){
						//解析
						li.add(question.getAnalyze() != null ? question.getAnalyze().toString() : "");//解析为空
					}
					//选项记录
					li.add("");	
				}
				
				if(expQuestionType && inStreamSet.size() > 0) {
					
					for(int si=li.size();si< columDatasNum-1;si++) {
						li.add("");
					}
					for(InputStream instream : inStreamSet) {
						li.add(instream);
					}
					 
				}
				
							
			}else{//题型为空则这一行数据不填充
				continue;
			}
			if(!li.isEmpty()){//不为空则添加到数据集合
				list.add(li);
			}		
		}
		//3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
		ServletContext servletContext = request.getServletContext();
		String fileName="";
		if(!isSurveyQuestion){
			fileName="question_score_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}else{
			fileName="question_survey_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		}
		String templatePath = servletContext.getRealPath("/trainWeb/template/"+fileName);//得到文件所在位置
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "user_export.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
//		String destPath=new File(exfilePath,exfileName).getAbsolutePath();
//		ExportExcelUtil.readTempleAndSave(templatePath,list,destPath);
//
//		//4:读取指定位置的文件流到本地
//		//String fileName="user_export.xlsx";
//		HttpHeaders headers = new HttpHeaders();    
//		File file = new File(exfilePath,exfileName);
//		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
//		headers.setContentDispositionFormData("attachment", fileName);    
//		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
//		//5:删除文件
//		try{
//			File destFile =new File(exfilePath,exfileName);
//			destFile.delete();
//		}catch(Exception e){
//			e.printStackTrace();
//			return null;
//		}	
		return response;
	}
	public JSONObject queryTagData(HttpServletRequest request) {
		
		String parentID=request.getParameter("id");
		
		String parentType=request.getParameter("type");

		List<Question> questionList = new ArrayList<Question>();

		
		if(parentType!=null&&!parentType.isEmpty()) {
			if(parentType.equals( "forexam" ))
			{
				Examination examination=examinationDao.findById(parentID);
				
				questionList=examination.getQuestionList();
				
			}
			if(parentType.equals( "forCourse" ))
			{
				Course course=courseDao.findById(parentID);
				
				questionList=course.getQuestionList();
				
			}
			if(parentType.equals( "forCourseInquiryresource" ))
			{
				Course course=courseDao.findById(parentID);
				
				questionList=course.getQuestionnaireQuestionList();
				
			}
			
			if(parentType.equals( "forNaire" ))
			{
				Questionnaire questionnaire=questionnaireDao.findById(parentID);
				
				questionList=questionnaire.getQuestionList();
				
			}
			
			else if(parentType.equals( "forresource" )){
				questionList = questionDao.findByHQL("from Question where questionType_Enum=1");
			}
			else if(parentType.equals( "forInquiryresource" )){
				questionList = questionDao.findByHQL("from Question where questionType_Enum=2");
			} else if (parentType.equals("forlevel")) {
				questionList = questionDao.findByHQL("from Question where questionType_Enum = 3");
			} else if (parentType.equals("forCompetition")) {
				CompProcess compProcess = dao.findById(parentID, CompProcess.class);
				questionList = compProcess.getQuestionList();
			}

		}else {
			questionList = questionDao.findByHQL("from Question where questionType_Enum=1");
		}
		
		//获取各标签数组
		List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
		DataDictionaryClass start = dao.findById(TrainMgrDic_enum.TrainTagID.toString(), DataDictionaryClass.class);
		start.getAllChild(oList);	
		
		String qtype=request.getParameter("qtype");
		int qdiff= Integer.parseInt(request.getParameter("difficult"));
		Difficult difficult = Difficult.values()[qdiff];
		JSONObject obj=new JSONObject();
		JSONArray jarray=new JSONArray();
		for (DataDictionaryItem dataDictionaryItem : oList) {
			
			JSONObject tagJson=new JSONObject();
			
			List<Question> quest=questionList.stream().filter(q->q.getQuestionType().equals(qtype)
					&&!q.getHasRefOtherQuestion()
					&&q.getTags().contains(dataDictionaryItem)
					&&(difficult == Difficult.UNLIMIT || q.getDifficult() == difficult)).collect(Collectors.toList());
			
			if(quest.size()==0) {
				continue;
			}
			tagJson.put("name", CommonHelper.getDictionItemNameByID(request, dao, dataDictionaryItem.getId()));
			tagJson.put("id", dataDictionaryItem.getId());
			tagJson.put("number",quest.size());
			tagJson.put("value", 0);
			
			jarray.add(tagJson);
		}
		obj.put("tags", jarray);
		return obj;
	}
	//获取json对象中的值，若为NULL则返回空字符串
	public String getValueFromJSON(JSONObject obj,String key){
		return obj.getString(key) !=null ? obj.getString(key):"";
	}
	
	/**批量保存
	 * @param parentID 
	 * @param parentType
	 * @param question
	 * @param Map<String, Question> questionMap :题目编码和题目的集合
	 * @param needCover:标识是否需要覆盖题目
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	private void saveQuestion(String parentID,String parentType,Map<String, Question> questionMap,boolean needCover) {
		
		for(Question iter : questionMap.values()){
			
			if(iter.getQuestionCommType() != null)
			{
				loopDeleteQuestionCommonTypeKey(redisStringUtil, iter.getQuestionCommType(),parentType,parentID );
				
		 	}
			
		}
		
		
		if(parentType!=null) {
			
			Set<String> codeSet=questionMap.keySet();//待添加题目的编码集合
			
			if(parentType.equals( "forexam" ))
			{

				Examination examination=examinationDao.findById(parentID);
				
				List<Question> examList=examination.getQuestionList();
			 
				if(needCover){
					//遍历题目，删除重复编号的题目
					Map<String,Question> questionIdMap=new HashMap<String,Question>();
					for(int index=examList.size()-1;index>= 0;index--){
						Question iter=examList.get(index);
						if(codeSet.contains(iter.getCode())){
							questionIdMap.put(iter.getId(), iter);
						}
					}
					Question.forceDelete(null, dao,examList, questionIdMap);
				}
					
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					examList.add(questionMap.get(code));
				}
 
				if(examination.getPaper() != null)
				{
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						ExaminationPaper.class.getSimpleName() , examination.getPaper().getId()));
 
				}
				this.redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
						,  examination.getId()+ "_getQuestionList" ));
				examinationDao.save(examination);	
			}
			else if(parentType.equals( "forCourse" ))
			{		
				
				Course course=courseDao.findById(parentID);
				List<Question> courseList=course.getQuestionList();
				
				if(needCover){
					//遍历题目，删除重复编号的题目
					Map<String,Question> questionIdMap=new HashMap<String,Question>();
					for(int index=courseList.size()-1;index>= 0;index--){
						Question iter=courseList.get(index);
						if(codeSet.contains(iter.getCode())){
							questionIdMap.put(iter.getId(), iter);
						}
					}
					Question.forceDelete(null, dao,courseList, questionIdMap);
				}
				
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					courseList.add(questionMap.get(code));
				}
				
				courseDao.save(course);	
				
				 redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(), course.getId()+ "_getQuestionList" ));
					
				 
				
			}
			else if(parentType.equals( "forCourseNaire" ))
			{
				
				Course course=courseDao.findById(parentID);
				List<Question> courseQuestionNaireList=course.getQuestionnaireQuestionList();
				if(needCover){
					//遍历题目，删除重复编号的题目
					Map<String,Question> questionIdMap=new HashMap<String,Question>();
					for(int index=courseQuestionNaireList.size()-1;index>= 0;index--){
						Question iter=courseQuestionNaireList.get(index);
						if(codeSet.contains(iter.getCode())){			
							questionIdMap.put(iter.getId(), iter);
						}
					}
					Question.forceDelete(null, dao,courseQuestionNaireList, questionIdMap);
				}
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					courseQuestionNaireList.add(questionMap.get(code));
					questionMap.get(code).setQIndex(courseQuestionNaireList.size());
					dao.update(questionMap.get(code));
				}
				
				courseDao.save(course);	
			}
			else if(parentType.equals( "forNaire" ))
			{
				
				Questionnaire questionnaire=questionnaireDao.findById(parentID);
				List<Question> questionnaireList=questionnaire.getQuestionList();
				
				if(needCover){
					//遍历题目，删除重复编号的题目
					Map<String,Question> questionIdMap=new HashMap<String,Question>();
					for(int index=questionnaireList.size()-1;index>= 0;index--){
						Question iter=questionnaireList.get(index);
						if(codeSet.contains(iter.getCode())){
							questionIdMap.put(iter.getId(), iter);
						}
					}
					Question.forceDelete(null, dao,questionnaireList, questionIdMap);
				}
				
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					questionnaireList.add(questionMap.get(code));
					questionMap.get(code).setQIndex(questionnaireList.size());
					dao.update(questionMap.get(code));
				}
				
				questionnaireDao.save(questionnaire);	
			}else if(parentType.equals( "forPaper" )){
				
				ExaminationPaper examinationPaper=examinationPaperDao.findById(parentID);
				List<Question> pagerList=examinationPaper.getQuestions();			 

				if(needCover){
					//遍历题目，删除重复编号的题目
					Map<String,Question> questionIdMap=new HashMap<String,Question>();
					for(int index=pagerList.size()-1;index>= 0;index--){
						Question iter=pagerList.get(index);
						if(codeSet.contains(iter.getCode())){			
							questionIdMap.put(iter.getId(), iter);
						}
					}
					Question.forceDelete(null, dao,pagerList, questionIdMap);
				}
				
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					pagerList.add(questionMap.get(code));
				}
				
				try {
					
					Map<String ,Question> cloneQuestionMap=new HashMap<String,Question>();
					if(needCover){
						for(String code : questionMap.keySet()){
							Question cloneQuestion=questionMap.get(code).cloneQuestion(dao.getSession(),dao,true);
							cloneQuestionMap.put(code, cloneQuestion);
							questionDao.save(cloneQuestion);
						}
					}
					//考试题目添加根据 设置参数赋予分数
					if(examinationPaper.getExamination()!=null) {
												
						Examination examination=examinationPaper.getExamination();
						List<Question> pagerExamQuestionList=examination.getQuestionList();			 

						if(needCover){
							//遍历题目，删除重复编号的题目
							Map<String,Question> questionIdMap=new HashMap<String,Question>();
							for(int index=pagerExamQuestionList.size()-1;index>= 0;index--){
								Question iter=pagerExamQuestionList.get(index);
								if(codeSet.contains(iter.getCode())){
									questionIdMap.put(iter.getId(), iter);
								}
							}
							Question.forceDelete(null, dao,pagerExamQuestionList, questionIdMap);
						}
						
						//遍历map集合，将题目添加
						for(String code : cloneQuestionMap.keySet()){
							pagerExamQuestionList.add(cloneQuestionMap.get(code));
						}
 
					}else if(examinationPaper.getCourse()!=null) {
						
						Course course=examinationPaper.getCourse();
						List<Question> pagerCourseQuestionList=course.getQuestionList();			 

						if(needCover){
							//遍历题目，删除重复编号的题目
							Map<String,Question> questionIdMap=new HashMap<String,Question>();
							for(int index=pagerCourseQuestionList.size()-1;index>= 0;index--){
								Question iter=pagerCourseQuestionList.get(index);
								if(codeSet.contains(iter.getCode())){
									questionIdMap.put(iter.getId(), iter);
								}
							}
							Question.forceDelete(null, dao,pagerCourseQuestionList, questionIdMap);
						}
						
						//遍历map集合，将题目添加
						for(String code : cloneQuestionMap.keySet()){
							pagerCourseQuestionList.add(cloneQuestionMap.get(code));
						}


					} else if (examinationPaper.getCompProcess() != null) {
						CompProcess compProcess = examinationPaper.getCompProcess();
						List<Question> questionList = compProcess.getQuestionList();
						if (needCover) {
							// 遍历题目，删除重复编号的题目
							Map<String, Question> questionIdMap = new HashMap<String,Question>();
							for (int index = questionList.size() - 1; index >= 0; index--) {
								Question iter = questionList.get(index);
								if (codeSet.contains(iter.getCode())) {
									questionIdMap.put(iter.getId(), iter);
								}
							}
							Question.forceDelete(null, dao, questionList, questionIdMap);
						}
						// 遍历map集合，将题目添加
						for (String code : cloneQuestionMap.keySet()) {
							questionList.add(cloneQuestionMap.get(code));
						}
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
				}
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
						ExaminationPaper.class.getSimpleName() , examinationPaper.getId()));
				
				
			}
			else if(parentType.equals( "forresource" )){
				List<String> codeList=new ArrayList<String>();
				List<String> idList=new ArrayList<String>();
				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){
					Question question=questionMap.get(code);
					codeList.add( question.getCode());
					idList.add( question.getId());
					
					question.setQuestionType_Enum(QuestionType_Enum.scoringbank);
					dao.update(question);
				}
				if(needCover){
					List<Question> questionList =	dao.findByHQL("from Question as Q where Q.questionType_Enum=1", Question.class);
					if(questionList != null){
						Map<String,Question> questionIdMap=new HashMap<String,Question>();
						for(Question q : questionList){
							if(codeList.contains(q.getCode()) && !idList.contains(q.getId())){
								questionIdMap.put(q.getId(), q);
							}
						}
						Question.forceDelete(null, dao,null, questionIdMap);
					}
				}
			}
			else if (parentType.equals("forlevel")) {
				List<String> codeList = new ArrayList<String>();
				List<String> idList = new ArrayList<String>();
				//遍历map集合，将题目添加
				for (String code : questionMap.keySet()){
					Question question = questionMap.get(code);
					codeList.add(question.getCode());
					idList.add(question.getId());
					question.setQuestionType_Enum(QuestionType_Enum.levelBank);
					dao.update(question);
				}
				if (needCover) {
					List<Question> questionList = dao.findByHQL("from Question as Q where Q.questionType_Enum = 3", Question.class);
					if (questionList != null) {
						Map<String, Question> questionIdMap = new HashMap<String, Question>();
						for(Question q : questionList) {
							if(codeList.contains(q.getCode()) && !idList.contains(q.getId())) {
								questionIdMap.put(q.getId(), q);
							}
						}
						Question.forceDelete(null, dao,null, questionIdMap);
					}
				}
			}
			else if(parentType.equals( "forInquiryresource" )){

				List<String> codeList=new ArrayList<String>();
				List<String> idList=new ArrayList<String>();

				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){

					Question question=questionMap.get(code);

					codeList.add( question.getCode());
					idList.add( question.getId());

					question.setQuestionType_Enum(QuestionType_Enum.InquiryBank);
					dao.update(question);
				}

				if(needCover){
					List<Question> questionList =	dao.findByHQL("from Question as Q where Q.questionType_Enum=2", Question.class);
					if(questionList != null){
						Map<String,Question> questionIdMap=new HashMap<String,Question>();
						for(Question q : questionList){
							if(codeList.contains(q.getCode()) && !idList.contains(q.getId())){
								questionIdMap.put(q.getId(), q);
							}
						}
						Question.forceDelete(null, dao,null, questionIdMap);
					}
				}
			}else if(parentType.equals( "forPanoType" )){//添加全景里面的题目

				List<String> codeList=new ArrayList<String>();
				List<String> idList=new ArrayList<String>();

				//遍历map集合，将题目添加
				for(String code : questionMap.keySet()){

					Question question=questionMap.get(code);

					codeList.add( question.getCode());
					idList.add( question.getId());
					question.setQuestionType_Enum(QuestionType_Enum.general);
					dao.update(question);
				}

				if(needCover){
					List<Question> questionList =	dao.findByHQL("from Question as Q where Q.questionType_Enum=0", Question.class);
					if(questionList != null){
						Map<String,Question> questionIdMap=new HashMap<String,Question>();
						for(Question q : questionList){
							if(codeList.contains(q.getCode()) && !idList.contains(q.getId())){
								questionIdMap.put(q.getId(), q);
							}
						}
						Question.forceDelete(null, dao,null, questionIdMap);
					}
				}
			} else if (parentType.equals("forCompetition")) {
				CompProcess compProcess = dao.findById(parentID, CompProcess.class);
				List<Question> questionList = compProcess.getQuestionList();
				if (needCover) {
					// 遍历题目集合，删除重复编号的题目
					Map<String, Question> questionIdMap = new HashMap<>();
					for (int index = questionList.size() - 1; index >= 0; index--) {
						Question question = questionList.get(index);
						if (codeSet.contains(question.getCode())) {
							questionIdMap.put(question.getId(), question);
						}
					}
					Question.forceDelete(null, dao, questionList, questionIdMap);
				}
				// 遍历map集合，将题目添加
				for (String code : questionMap.keySet()) {
					questionList.add(questionMap.get(code));
				}
				dao.save(compProcess);
				redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), compProcess.getId() + "_getQuestionList"));
			}

		}
		
		
	}
	
	/**
	 * 自动同步保存题目
	 * @param parentID
	 * @param parentType
	 * @param questionMap 编码和题目的集合
	 * @param baseDaoImpl
	 * @param session
	 * @param needCover 是否需要覆盖题目
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	private void synSaveQuestion(String parentID, String parentType, Map<String, Question> questionMap, BaseDaoNoGenericsImp baseDaoImpl, Session session, boolean needCover) {
		for (Question question : questionMap.values()) {
			if (question.getQuestionCommType() != null) {
				loopDeleteQuestionCommonTypeKey(redisStringUtil, question.getQuestionCommType(), parentType, parentID);
			}
		}
		if (StringUtils.isNotBlank(parentType)) {
			Set<String> codeSet = questionMap.keySet();    // 待添加题目的编码集合
			List<String> codeList = new ArrayList<String>();
			List<String> idList = new ArrayList<String>();
			// 添加题目
			for (String code : codeSet) {
				Question question = questionMap.get(code);
				codeList.add(question.getCode());
				idList.add(question.getId());
				question.setQuestionType_Enum(QuestionType_Enum.scoringbank);
				baseDaoImpl.save(session, question);
			}
			List<Question> questionList = baseDaoImpl.findByHQL(session, "from Question as Q where Q.questionType_Enum = 1", Question.class);
			if (questionList != null) {
				Map<String, Question> questionIdMap = new HashMap<String, Question>();
				for (Question question : questionList) {
					if (codeList.contains(question.getCode()) && !idList.contains(question.getId())) {
						questionIdMap.put(question.getId(), question);
					}
				}
				Question.forceDelete(session, baseDaoImpl, null, questionIdMap);
			}
		}
	}
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	//创建、编辑题库权限
	@Transactional
	public JSONObject updateRepository_Departs(HttpServletRequest request) {
		
		JSONObject param=JSON.parseObject(request.getParameter("param"));
		boolean isCreate=param.getBooleanValue("isCreate");
		if(isCreate) {
			JSONArray ids=param.getJSONObject("currentRepo").getJSONArray("ids");
			JSONArray qids=param.getJSONObject("currentQuarts").getJSONArray("ids");

			for (Object object : ids) {
				String objecString=object.toString();
				Authority_Question_Repo repo=new Authority_Question_Repo();
				repo.setCreator(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
				repo.setDepartment(dao.findById(request.getParameter("id"),Department.class));
				repo.setQuestionRepo(dao.findById(objecString, CommTree.class));
				repo.setExtended(param.getBoolean("isExtend"));
				for (Object q : qids) {
					String qid=q.toString();
					Quarters qs=dao.findById(qid, Quarters.class);
					repo.getWorkouts().add(qs);
				}
				dao.save(repo);
			}
		}else {
			Authority_Question_Repo repo=dao.findById(param.getString("id"),Authority_Question_Repo.class);
			repo.getWorkouts().clear();
			JSONArray ids=param.getJSONObject("currentQuarts").getJSONArray("ids");
			Set<Quarters> quarts=new HashSet<Quarters>();
			for (Object object : ids) {
				String objecString=object.toString();
				Quarters qs=dao.findById(objecString, Quarters.class);
				quarts.add(qs);
			}
			repo.setWorkouts(quarts);
			dao.update(repo);
		}
		
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Authority_Question_Repo.class.getName() ));
		
		return OperResult.CreateResult(OperResult.Success);
	}
	//删除题库权限
	@Transactional
	public JSONObject delRepository_Departs(HttpServletRequest request) {
		
		JSONArray ids=JSONArray.parseArray(request.getParameter("ids"));
		for (Object object : ids) {
			String id=object.toString();
			
			Authority_Question_Repo it=dao.findById(id, Authority_Question_Repo.class);
			
			dao.delete(it);
		}
		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Authority_Question_Repo.class.getName() ));
		
		
		return OperResult.CreateResult(OperResult.Success);
	}
	//查询题库权限
	@Transactional
	public JSONObject selRepository_DepartInfo(HttpServletRequest request) {
		Authority_Question_Repo aqr=dao.findById(request.getParameter("id"),Authority_Question_Repo.class);
			
		return aqr.getJSONObject();
	}
	//查询题库权限
	@Transactional
	public JSONObject selRepository_Departs(HttpServletRequest request) {
		
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = (Integer.parseInt(request.getParameter("page")) - 1)*nRowsCount;
				
		List<String> oFitlerList = new ArrayList<String>();
		
		JSONObject filter=JSONObject.parseObject(request.getParameter("filterData"));
		if(filter!=null&&filter.get("name")!=null&&!filter.getString("name").isEmpty()) {
			
			 oFitlerList.add("E.questionRepo.name like \'%" + filter.getString("name")  +"%\'");
		}
		 
		String strDepID=request.getParameter("id");
		
		if (strDepID != null && !strDepID.isEmpty()){
			
	        Department oDepartment = dao.findById(strDepID, Department.class);
	        
	        List<Department> list = new ArrayList<Department>();
	        
	        oDepartment.getAllChildrenList(list);
	
	        String strtemp = "";
	
	        for  (Department iter : list){
	              if (strtemp == ""){
	
	                  strtemp = String.format(" \'%s\'", iter.getId());
	              }
	              else{
	            	  
	                  strtemp += String.format(",\'%s\'", iter.getId());
	              }
	        }
	        if (strtemp != ""){
	        	
	        	  oFitlerList.add("E.department.id in (" + strtemp + ")");
	        }
	    }
		String order = "";
		 
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
			order = " order by E.questionRepo.name " + request.getParameter("sord");
		}else if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("deprtName")) {
			order = " order by E.department.name " + request.getParameter("sord");
		}
		List<Authority_Question_Repo> ars = dao.findByHQL(
				"from Authority_Question_Repo as E " + TableHelper.buildfilter(oFitlerList, true) + order,  
				Authority_Question_Repo.class,
				nStartIndex, 
				nRowsCount
		);
		
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from Authority_Question_Repo  as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());

		for (Authority_Question_Repo iter : ars) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getQuestionRepo().getName());
			oRow.setValue("departName", iter.getDepartment().getName());
			oRow.setValue("create", iter.getCreator().getName());
			oRow.setValue("isExtend", iter.getExtended());
			oRow.setValue("quarts", iter.getJSONObject().get("currentQuarts"));
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	
 
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}


	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}


	public JSONObject getQuestionAnswerPreview(String id) {
		
		Answer answer=dao.findById(id,Answer.class);
		Question question=answer.getQuestion();
		
		JSONObject temp = question.getJsonData();
		// 通过setAnswer添加正确状态
		answer.setAnswer(temp);
		
		// 题目是否显示答案  
		temp.put("score", question.getScore());
		
		temp.put("hasAnswer", true);

		temp.put("model","resultview");// 已批阅设置为结果查看模式

		temp.put("no", 1);
		temp.put("fortype", "Examination");
		
		return temp;
	}
	
	/*导入题目时调用
	 * questionNum
	 * {
	 * 	singleQuestion: 10,
	 *  ....
	 * }
	 */
	public JSONObject getRealQuestionDesc(LinkedHashMap<String, Integer> questionNum, int row) {
		JSONObject obj =new JSONObject();
		String sheetName = "";
		int rowNum = row - 2;    // list中的行数
		
		for (String key : questionNum.keySet()) {
			if (rowNum > questionNum.get(key)) {
				rowNum -= questionNum.get(key);
			} else {
				sheetName = key;
				break;
			}
		}
		
		obj.put("sheetName", sheetName);
		obj.put("row", rowNum + 3);    // sheet页中的行数
		return obj;
	}
	
	/**
	 * 判断类别的目录结构是否存在，存在返回叶子节点编码，不存在则创建，返回编码
	 * @param typeList
	 * @return
	 */
	public String updateScoreQuestionTypeTree(String ExamQuestionTypeGID, String[] typeList) {
		String name = "";
		String code = "";
		CommTree parentTree = commTreeDao.findById(ExamQuestionTypeGID);    // 根节点
		for (int i = 0; i < typeList.length; i++) {
			name = typeList[i];
			CommTree currentTree = null;
			List<CommTree> childList = parentTree.getChildrenList();
			for(CommTree commonTree : childList) {
				if(commonTree.getName().equals(name)) {
					currentTree = commonTree;
					break;
				}
			}
			if (currentTree == null) {
				JSONObject paramObj = new JSONObject();
				paramObj.put("rootId", ExamQuestionTypeGID);
				paramObj.put("name", name);
				paramObj.put("code", "");
				paramObj.put("parentId", parentTree.getId());
				JSONObject parentNode = trainWebServer.addCommonTree(paramObj);
				currentTree = commTreeDao.findById(parentNode.getString("id"));
			}
			parentTree = currentTree;
			code = parentTree.getCode();
		}
		
		// 返回叶子节点编码
		return code;
	}
	
	/**
	 * 自动同步题库
	 * @param request
	 * @param idao
	 * @param oSession
	 */
	public void synQuestionBank(HttpServletRequest request, BaseDaoNoGenericsImp idao, Session oSession) {
		String A2HStr = "ABCDEFGH";    // A-H
		String ExamQuestionTypeGID = "800";    // 计分题目类别
//		String QuestionnaireTypeID = "801";    // 调查题目类别
//		boolean isSurveyQuestion = false;
		String startTag = "[[";
		String endTag = "]]";
		try {
			//计分题类别编码集合
			Map<String,String> scoreQuestionTypeMap = new HashMap<String, String>();
			CommTree oRoot = idao.findById(oSession, ExamQuestionTypeGID, CommTree.class);
			List<CommTree> schildList = new ArrayList<CommTree>();
			oRoot.getAllChildrenList(schildList);
			for (CommTree tree : schildList) {
				scoreQuestionTypeMap.put(tree.getId(), tree.getCode());
			}
			
			JSONObject tagJson = this.trainWebServer.queryTags(request);
			Map<String, String> tagsMap = new HashMap<String, String>();
			// 获取标签数组
			List<DataDictionaryItem> oList = new ArrayList<DataDictionaryItem>();
			DataDictionaryClass dataTag = idao.findById(oSession, TrainMgrDic_enum.TrainTagID.toString(), DataDictionaryClass.class);
			dataTag.getAllChild(oList);
			for (DataDictionaryItem dataDictionaryItem : oList) {
				tagsMap.put(dataDictionaryItem.getId(), CommonHelper.getDictionItemNameByID(request, idao, oSession, dataDictionaryItem.getId()));
			}
			Map<Integer, Question> codeRequestDataMap = new HashMap<Integer, Question>();
						
			JSONArray questionArr = JSON.parseArray(request.getParameter("data"));
			for (int i = 0; i < questionArr.size(); i++) {
				JSONObject question = questionArr.getJSONObject(i);
//				isSurveyQuestion = !question.getString("isQuestionScore").equals("Y");
				String bankId = (question.get("bankId") != null) ? question.get("bankId").toString() : ExamQuestionTypeGID;    // 题库id
				String questionId = (question.get("questionId") != null) ? question.get("questionId").toString() : "";    // 题目id
				String type = (question.get("type") != null) ? question.get("type").toString() : "";
				String questionText = (question.get("questionText") != null) ? question.get("questionText").toString() : "";
				String score = (question.get("score") != null) ? question.get("score").toString() : "0";
				JSONObject questionObj = new JSONObject();
				questionObj.put("code", questionId);
				questionObj.put("topic", question.getString("remark"));
				questionObj.put("analyze", question.getString("correctText"));
				questionObj.put("questiondesc", questionText);
				JSONArray optionList = question.getJSONArray("optionList");
				// optionList按照orderSort从小到大排序
				if (optionList != null && optionList.size() > 0) {
					optionList.sort(Comparator.comparing(obj -> ((JSONObject) obj).getInteger("orderSort")));
				}
				
				JSONArray items = new JSONArray();
				if (type.equals("R")) {    // 单选题
					questionObj.put("title", questionText);
					if (optionList != null) {
						for (int j = 0; j < optionList.size(); j++) {
							JSONObject option = optionList.getJSONObject(j);
							JSONObject item = new JSONObject();
							String itemNo = String.valueOf(A2HStr.charAt(j));
							item.put("id", UUID.randomUUID().toString().replace("-", ""));
							item.put("title", option.getString("optionText"));
							item.put("no", itemNo);
							if (option.get("isCorrect") != null && option.getString("isCorrect").equals("Y")) {
								questionObj.put("picked", itemNo);
							}
							items.add(item);
						}
					}
				} else if (type.equals("M")) {    // 多选题
					questionObj.put("title", questionText);
					JSONArray pickedAnswers = new JSONArray();
					if (optionList != null) {
						for (int j = 0; j < optionList.size(); j++) {
							JSONObject option = optionList.getJSONObject(j);
							JSONObject item = new JSONObject();
							String itemNo = String.valueOf(A2HStr.charAt(j));
							item.put("id", UUID.randomUUID().toString().replace("-", ""));
							item.put("title", option.getString("optionText"));
							item.put("no", itemNo);
							if (option.get("isCorrect") != null && option.getString("isCorrect").equals("Y")) {
								pickedAnswers.add(itemNo);
							}
							items.add(item);
						}
					}
					questionObj.put("pickedAnswers", pickedAnswers);
					questionObj.put("strategy", 0);    // 得分策略：全选得分
				} else if (type.equals("T")) {    // 判断题
					questionObj.put("title", questionText);
					String isright = "";
					if (optionList != null) {
						for (int j = 0; j < optionList.size() && j < 2; j++) {
							JSONObject option = optionList.getJSONObject(j);
							JSONObject item = new JSONObject();
							item.put("id", UUID.randomUUID().toString().replace("-", ""));
							item.put("title", option.getString("optionText"));
							items.add(item);
							if (option.getString("isCorrect") != null && option.getString("isCorrect").equals("Y")) {
								if (option.getString("optionText").equals(LangHelper.getMessage("4000_false"))) {
									isright = "0";
								} else if (option.getString("optionText").equals(LangHelper.getMessage("4000_true"))) {
									isright = "1";
								}
							}
						}
					}
					questionObj.put("isright", isright);
				} else if (type.equals("F")) {    // 填空题
					String newTitle = "";
					JSONArray fillItems = new JSONArray();
					List<Map<String, String>> dataArr = new ArrayList<Map<String, String>>();
					CommonHelper.getTagsPositionsFromStr(dataArr, questionText, startTag, endTag);
					newTitle = CommonHelper.createAnswerPlugsInTargetPositions(questionText, startTag, endTag, score, dataArr.size());    // 添加<input>标签
					questionObj.put("title", newTitle);
					String filterTagText = CommonHelper.Html2Text(questionObj.getString("title"));
					questionObj.put("filterTagText", filterTagText);
					JSONArray fillAnswerArr = CommonHelper.getJsonArrFromHTML(newTitle);
					for (int j = 0; j < fillAnswerArr.size(); j++) {
						JSONObject item = new JSONObject();
						JSONObject fillAnswerObj = fillAnswerArr.getJSONObject(j);
						if (fillAnswerObj.get("class") != null && fillAnswerObj.get("class").equals("answerplugin")) {
							item.put("id", getValueFromJSON(fillAnswerObj, "id"));    // 标签中id属性：答案项id
							item.put("type", "1");    // 标签中type属性：答案项类型
							item.put("answer", getValueFromJSON(fillAnswerObj, "answer").replaceAll("\"", "&quot;"));    // 标签中answer属性：答案项答案
							item.put("no", getValueFromJSON(fillAnswerObj, "no"));    // 标签中no属性：答案项顺序
							item.put("score", getValueFromJSON(fillAnswerObj, "score"));    // 标签中score属性：答案项得分
							item.put("code", getValueFromJSON(fillAnswerObj, "code"));    // 标签中code属性：答案项编码
							item.put("defaultshow", getValueFromJSON(fillAnswerObj, "defaultshow").replaceAll("\"", "&quot;"));    // 标签中defaultshow属性：默认显示项
							item.put("peranswer", getValueFromJSON(fillAnswerObj, "peranswer"));    // 标签中peranswer属性：答案项
						}
						fillItems.add(item);
					}
					questionObj.put("answer", fillItems);
					questionObj.put("refShowList", "");
				} else if (type.equals("A")) {    // 问答题
					questionObj.put("title", questionText);
				}
				questionObj.put("items", items);
				
				//
				String qCode = StringUtils.isNotBlank(bankId) ? bankId : ExamQuestionTypeGID;
				Object qtypeIdObj = CommonHelper.getMapFirstKeyByValue(scoreQuestionTypeMap, qCode);
				String qtypeId = "";
				if (qtypeIdObj != null) {
					qtypeId = (String) qtypeIdObj;
				} else {
					// 添加新类别
					CommTree parentNode = idao.findById(oSession,ExamQuestionTypeGID,CommTree.class);    // 根节点
					CommTree oNewNode = new CommTree();
					oNewNode.setCode(bankId);
					oNewNode.setName(question.get("bankName")!= null ? question.getString("bankName"): bankId );
					oNewNode.setParent(parentNode);
					parentNode.getChildrenList().add(oNewNode);
					idao.save(oSession, oNewNode);
					
					qtypeId = oNewNode.getId();
					scoreQuestionTypeMap.put(qtypeId, oNewNode.getCode());
				}				
				questionObj.put("qtypeid", qtypeId);    // 题目类别
				
				Integer difficultyLevel = question.getInteger("difficultyLevel");
				if (difficultyLevel == 1 || difficultyLevel == 2) {
					questionObj.put("difficult", "0");
				} else if (difficultyLevel == 3) {
					questionObj.put("difficult", "1");
				} else if (difficultyLevel == 4 || difficultyLevel == 5) {
					questionObj.put("difficult", "2");
				}
				questionObj.put("score", score);
				questionObj.put("answertype", "0");
				questionObj.put("complexAnswer", "");
				
				String label = question.getString("label");
				JSONObject tempTag = tagJson;
				if (StringUtils.isNotBlank(label)) {
					JSONArray tags = new JSONArray();
					String[] labelArr =label.split(",");
					for (String tag : labelArr) {
						String key = (String) CommonHelper.getMapFirstKeyByValue(tagsMap, tag);
						if (StringUtils.isNotBlank(key)) {
							tags.add(key);
						} else {
							//添加新标签
							DataDictionaryItem start = new DataDictionaryItem();
							start.setName(tag);
							start.setSystemItem(false);
							start.setStrDesc("");
							start.setoParent(dataTag);
							dataTag.getDictionarySet().add(start);
							idao.save(oSession, start);	
							tagsMap.put(start.getId(), LangHelper.getMessage(request, tag));
							
							tags.add(start.getId());
						}
					}
					tempTag.put("values", tags);
				} else {
					JSONArray tags = new JSONArray();
					String key = (String) CommonHelper.getMapFirstKeyByValue(tagsMap, LangHelper.getMessage("trainTag_1"));
					tags.add(key);
					tempTag.put("values", tags);
				}
				questionObj.put("tag", tempTag);
				
				// 处理codeRequestDataMap
				Map<String, Object> map = new HashMap<String, Object>();
				map.put("data", questionObj);
				map.put("from", "fromImport");
				if (type.equals("R")) {
					SingleSelectQuestion singleSelectQuestion = new SingleSelectQuestion();
					addRepositorySingleQuestionInner(new ParameterRequestWrapper(request, map), singleSelectQuestion, idao, oSession);
					codeRequestDataMap.put(i, singleSelectQuestion);
				} else if (type.equals("M")) {
					MultSelectQuestion multSelectQuestion = new MultSelectQuestion();
					addRepositoryMultipleQuestionInner(new ParameterRequestWrapper(request, map), multSelectQuestion, idao, oSession);
					codeRequestDataMap.put(i, multSelectQuestion);
				} else if (type.equals("T")) {
					JudgeQuestion judgeQuestion = new JudgeQuestion();
					addRepositoryJudgeQuestionInner(new ParameterRequestWrapper(request, map), judgeQuestion, idao, oSession);
					codeRequestDataMap.put(i, judgeQuestion);
				} else if (type.equals("F")) {
					FillQuestion fillQuestion = new FillQuestion();
					addRepositoryFillQuestionInner(new ParameterRequestWrapper(request, map), fillQuestion, idao, oSession);
					codeRequestDataMap.put(i, fillQuestion);
				} else if (type.equals("A")) {
					EssayQuestion essayQuestion = new EssayQuestion();
					addRepositoryEssayQuestionInner(new ParameterRequestWrapper(request, map), essayQuestion, idao, oSession);
					codeRequestDataMap.put(i, essayQuestion);
				}
			}
			String parentId = "";
			String parentType = "forresource";
			Map<String, Question> messageMap = new HashMap<String, Question>();
			for (Integer i : codeRequestDataMap.keySet()) {
				messageMap.put(codeRequestDataMap.get(i).getCode(), codeRequestDataMap.get(i));
			}
			// 将题目统一保存对应的parentType位置
			synSaveQuestion(parentId, parentType, messageMap, idao, oSession, true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	//更新题目时使用,更新题目列表
	private void updateQuestion(String parentID,String parentType,Question question) {

		if(question.getQuestionCommType() != null){
			loopDeleteQuestionCommonTypeKey(redisStringUtil, question.getQuestionCommType(), parentType, 	(StringUtils.isNotBlank(parentID) ? parentID:"") );
		}

		this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID ));

		redisStringUtil.delete("DataCenter_questionTagDistribution");

		//删除题库关联的题目缓存
		redisStringUtil.delete(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getSimpleName(),  "practiceQuestion"+question.getId()));	

		ExaminationPaper paper = dao.findById(parentID, ExaminationPaper.class);
		if(paper!= null )
		{
			if(paper.getExamination() != null){
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	Examination.class.getSimpleName() ,paper.getExamination().getId()+ "_getQuestionList" ));
			}
			else if(paper.getCourse() != null){
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	Course.class.getSimpleName() ,paper.getCourse().getId()+ "_getQuestionList" ));
			}
			else if(paper.getCompProcess() != null){
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	CompProcess.class.getSimpleName() ,paper.getCompProcess().getId()+ "_getQuestionList" ));
			}
			
			
			
		}
		
		if(StringUtils.isNotBlank(parentType) && StringUtils.isNotBlank(parentID)){

			if(parentType.equals( "forexam" )){
				this.redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName(), parentID+ "_getQuestionList" ));
			}
			else if(parentType.equals( "forCourse" )){
				redisStringUtil.deleteRefKey( RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Course.class.getSimpleName(), parentID+ "_getQuestionList" ));
			}
			else if(parentType.equals( "forPaper" )){				
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,	ExaminationPaper.class.getSimpleName() , parentID));
			} 
			else if (parentType.equals("forCompetition")) {
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), parentID + "_getQuestionList"));
			} 

		}

	}
	
	/**
	 * 根据TPT生成题目
	 * @param examObj 考试对象
	 * @param request parentType: 题目保存位置，parentId 父类id
	 */
	public void generateFromTPT(BaseDaoNoGenericsImp dao, Session session, JSONObject examObj, HttpServletRequest request) {
		ExaminationPaper examinationPaper = null;
		if (StringUtils.isNotBlank(request.getParameter("fromTPT"))) {
			Examination examination = dao.findById(session,request.getParameter("parentId"), Examination.class);
			if(examination != null){
				examinationPaper = examination.getPaper();
			}
		}
		String ExamQuestionTypeGID = "800";    // 计分题目类别
		String A2HStr = "ABCDEFGH";    // A-H
		String startTag = "_";
		String endTag = "_";
		String parentType = request.getParameter("parentType");
		String parentId = request.getParameter("parentId");
		// 每种题型的分值
		Map<String, Double> questionScoreMap = new HashMap<>();
		JSONArray questionTypes = JSONArray.parseArray(examObj.getString("questionTypes"));
		for (int i = 0; i < questionTypes.size(); i++) {
			JSONObject questionType = questionTypes.getJSONObject(i);
			questionScoreMap.put(questionType.getString("type"), questionType.getDouble("score"));
		}
	    List<Question> codeRequestDataList = new ArrayList<Question>();
	   
		JSONObject algResult = JSONObject.parseObject(examObj.getString("algResult"));
		JSONArray questionArray = algResult.getJSONArray("data");
		for (int i = 0; i < questionArray.size(); i++) {
			JSONObject tptQuestion = questionArray.getJSONObject(i);
			String type = tptQuestion.getString("type") != null ? tptQuestion.getString("type") : "";
			JSONArray correctAnswer = JSONArray.parseArray(tptQuestion.getString("answer"));
			JSONArray answerOptional = JSONArray.parseArray(tptQuestion.getString("answerOptional") != null ?
					tptQuestion.getString("answerOptional") : tptQuestion.getString("answer_optional"));
			JSONObject questionObj = new JSONObject();
			questionObj.put("title", tptQuestion.getString("question"));
			questionObj.put("questiondesc", tptQuestion.getString("question"));
			questionObj.put("analyze", tptQuestion.getString("explain"));
			questionObj.put("qtypeid", request.getParameter("typeId") != null ? request.getParameter("typeId") : ExamQuestionTypeGID);
			JSONObject tagObj = new JSONObject();
			JSONArray tags = new JSONArray();
			tags.add("trainTag_1");
			tagObj.put("values", tags);
			questionObj.put("tag", tagObj);
			questionObj.put("difficult", "0");
			questionObj.put("answertype", "0");
			questionObj.put("complexAnswer", "");
			JSONArray items = new JSONArray();
			if (type.equals("single_choice") || type.equals("multiple_choice")) {
				questionObj.put("score", type.equals("single_choice") ? questionScoreMap.get("single_choice") : questionScoreMap.get("multiple_choice"));
				if (correctAnswer.size() == 1) {
					// 单选题
					String answer = correctAnswer.getString(0);
					for (int j = 0; j < answerOptional.size(); j++) {
						String option = answerOptional.getString(j);
						JSONObject item = new JSONObject();
						String itemNo = String.valueOf(A2HStr.charAt(j));
						item.put("id", UUID.randomUUID().toString().replace("-", ""));
						item.put("title", option);
						item.put("no", itemNo);
						if (option.equals(answer)) {
							// 正确答案
							questionObj.put("picked", itemNo);
						}
						items.add(item);
					}
				} else if (correctAnswer.size() > 1) {
					// 多选题
					JSONArray pickedAnswers = new JSONArray();
					for (int j = 0; j < answerOptional.size(); j++) {
						String option = answerOptional.getString(j);
						JSONObject item = new JSONObject();
						String itemNo = String.valueOf(A2HStr.charAt(j));
						item.put("id", UUID.randomUUID().toString().replace("-", ""));
						item.put("title", option);
						item.put("no", itemNo);
						if (correctAnswer.contains(option)) {
							pickedAnswers.add(itemNo);
						}
						items.add(item);
					}
					questionObj.put("pickedAnswers", pickedAnswers);
					questionObj.put("strategy", 0);
				}
				questionObj.put("items", items);
			} else if (type.equals("true_false")) {
				questionObj.put("score", questionScoreMap.get("true_false"));
				String isright = "";
				for (int j = 0; j < answerOptional.size() && j < 2; j++) {
					String option = answerOptional.getString(j);
					JSONObject item = new JSONObject();
					item.put("id", UUID.randomUUID().toString().replace("-", ""));
					item.put("title", option);
					items.add(item);
				}
				if (correctAnswer.isEmpty()) {
					isright = "0";
				} else {
					if (correctAnswer.getString(0).equals("True") || correctAnswer.getString(0).equals("正确")) {
						isright = "1";
					} else if (correctAnswer.getString(0).equals("False") || correctAnswer.getString(0).equals("错误")) {
						isright = "0";
					}
				}
				questionObj.put("isright", isright);
			} else if (type.equals("blank_filling")) {
				questionObj.put("score", questionScoreMap.get("blank_filling"));
				String newTitle = CommonHelper.getFillQuestionForTPT(tptQuestion.getString("question"), correctAnswer, questionScoreMap.get("blank_filling"), startTag, endTag);
				questionObj.put("title", newTitle);
				JSONArray fillItems = new JSONArray();
				JSONArray fillAnswerArray = CommonHelper.getJsonArrFromHTML(newTitle);
				for (int j = 0; j < fillAnswerArray.size(); j++) {
					JSONObject fillAnswerObj = fillAnswerArray.getJSONObject(j);
					JSONObject item = new JSONObject();
					if (fillAnswerObj.get("class") != null && fillAnswerObj.get("class").equals("answerplugin")) {
						item.put("id", fillAnswerObj.getString("id") != null ? fillAnswerObj.getString("id") : "");    // 标签中id属性：答案项id
						item.put("type", "1");    // 标签中type属性：答案项类型
						item.put("answer", fillAnswerObj.getString("answer") != null ? fillAnswerObj.getString("answer").replaceAll("\"", "&quot;") : "");    // 标签中answer属性：答案项答案
						item.put("no", fillAnswerObj.getString("no") != null ? fillAnswerObj.getString("no") : "");    // 标签中no属性：答案项顺序
						item.put("score", fillAnswerObj.getString("score") != null ? fillAnswerObj.getString("score") : "");    // 标签中score属性：答案项得分
						item.put("code", fillAnswerObj.getString("code") != null ? fillAnswerObj.getString("code") : "");    // 标签中code属性：答案项编码
						item.put("defaultshow", fillAnswerObj.getString("defaultshow") != null ? fillAnswerObj.getString("defaultshow").replaceAll("\"", "&quot;") : "");    // 标签中defaultshow属性：默认显示项
						item.put("peranswer", fillAnswerObj.getString("peranswer") != null ? fillAnswerObj.getString("peranswer") : "");    // 标签中peranswer属性：答案项
					}
					fillItems.add(item);
				}
				questionObj.put("answer", fillItems);
				questionObj.put("refShowList", "");
			} else if (type.equals("subjective")) {
				//主观题的解析答案对应TPT中的答案项
				if (!correctAnswer.isEmpty()) {
					String answer =  correctAnswer.getString(0);
					if(StringUtils.isNotEmpty(answer)) {
						questionObj.put("analyze", answer);
					}
				}
				questionObj.put("score", questionScoreMap.get("subjective"));
			}
			Map<String, Object> map = new HashMap<>();
			map.put("data", questionObj);
			map.put("from", "fromImport");
			HttpServletRequestWrapper requestWrapper = new ParameterRequestWrapper(new CustomRequest(), map);
	
			if (type.equals("single_choice") || type.equals("multiple_choice")) {
				if (correctAnswer.size() == 1) {
					SingleSelectQuestion singleSelectQuestion = new SingleSelectQuestion();
					addRepositorySingleQuestionInner(requestWrapper, singleSelectQuestion, dao, session);
					codeRequestDataList.add( singleSelectQuestion);
				} else if (correctAnswer.size() > 1) {
					MultSelectQuestion multSelectQuestion = new MultSelectQuestion();
					addRepositoryMultipleQuestionInner(requestWrapper, multSelectQuestion, dao, session);
					codeRequestDataList.add( multSelectQuestion);
				}
			} else if (type.equals("true_false")) {
				JudgeQuestion judgeQuestion = new JudgeQuestion();
				addRepositoryJudgeQuestionInner(requestWrapper, judgeQuestion, dao, session);
				codeRequestDataList.add( judgeQuestion);
			} else if (type.equals("blank_filling")) {
				FillQuestion fillQuestion = new FillQuestion();
				addRepositoryFillQuestionInner(requestWrapper, fillQuestion, dao, session);
				codeRequestDataList.add(fillQuestion);
			} else if (type.equals("subjective")) {
				EssayQuestion essayQuestion = new EssayQuestion();
				addRepositoryEssayQuestionInner(requestWrapper, essayQuestion, dao, session);
				codeRequestDataList.add(essayQuestion);
			}
		}
		Map<String, Question> messageMap = new HashMap<>();
		for (Question q : codeRequestDataList) {
			if (examinationPaper != null) {
				examinationPaper.getQuestions().add(q);
			}
			messageMap.put(q.getCode(), q);
		}
		// 将题目统一保存对应parentType的位置,isTPTExcercise=true时，不必为了省时同步题目到考试
		boolean  isTPTExcercise = request.getParameter("isTPTExcercise") != null  ? Boolean.valueOf(request.getParameter("isTPTExcercise")) : false; 
		if(!isTPTExcercise){
			saveQuestion(parentId, parentType, messageMap, true);	
		}
		
		
	}
	
}
