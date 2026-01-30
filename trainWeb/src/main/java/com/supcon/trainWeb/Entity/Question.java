package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.Version;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Entity 
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public class Question {
	 

	public void clearclonedata()
	{
		this.setOwnerExamination(null);
	}
	@Column(length=2550)
	private String standardAnswer; //参考答案
	public String getStandardAnswer() {
		return standardAnswer;
	}

	public void setStandardAnswer(String standardAnswer) {
		this.standardAnswer = standardAnswer;
	}
	
	
	
	public Question()
	{
		title = "";
		setId(UUID.randomUUID().toString());
		setQuestionType_Enum(QuestionType_Enum.general);
		tags=new ArrayList<>();
		setPracticesSet(new HashSet<Practice>());
	}
	public String getAnalyze() {
		return analyze;
	}
	public void setAnalyze(String analyze) {
		this.analyze = analyze;
	}
	 
	public String getAnswer()
	{
		return "";
		 
	}
	
	
	public void updateCode(BaseDaoNoGenerics  baseDaoNoGenerics)
	{
		 updateCode(baseDaoNoGenerics ,null);
	}
	
	
	public void updateCode(BaseDaoNoGenerics  baseDaoNoGenerics ,Session session)
	{
		if(code == null || code.isEmpty())
		{			
			code= GlobleCodeMsg.getInstance().getMaxCodeStr(baseDaoNoGenerics,session);
		}
	}
	
	@Column // 
	private String perAnswer;//前置题目
	
	@Column // 
	private int answertype;//答案类型 0 :简单类型   1 复杂类型
	
	@Column // 
	private boolean hasRefOtherQuestion;//是否关联其它题目
	
	@Column(name="qIndex")
	private Integer qIndex;
	
	@Lob
	@Column(name="analyzeex" ) //大字段问题
	private String analyze;
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)  
	{
		update(request,baseDaoNoGenerics,null);
	}
	
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics,Session session)  
	{
		updateCode(baseDaoNoGenerics,session);


		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

		this.setQuestionCommType(null);	
		if(questionJson.getString("qtypeid") != null &&
				!questionJson.getString("qtypeid").isEmpty()
				)
		{
			if(session != null) {
				this.setQuestionCommType(baseDaoNoGenerics.findById(session,questionJson.getString("qtypeid"), CommTree.class));
			}else{
				this.setQuestionCommType(baseDaoNoGenerics.findById(questionJson.getString("qtypeid"), CommTree.class));	
			}
		}

		if(questionJson.getString("filterTagText") != null)
		{
			setTitleforseach(CommonHelper.extractTagValuesFromHTML(questionJson.getString("filterTagText")));
		}
		else
		{
			setTitleforseach(CommonHelper.extractTagValuesFromHTML(questionJson.getString("title")));
		}
		//	if(questionJson.getString("perAnswer") != null && !questionJson.getString("perAnswer").isEmpty())
		{
			this.setPerAnswer(questionJson.getString("perAnswer")) ;
		}

		if(questionJson.getString("score") != null && !questionJson.getString("score").isEmpty())
		{
			this.setScore(questionJson.getDouble("score"));
		}
		else
		{
			this.setScore(0);
		}
		if(questionJson.getJSONObject("tag") != null)
		{
			JSONArray tags=questionJson.getJSONObject("tag").getJSONArray("values");
			this.getTags().clear();

			for (Object object : tags) {
				String tagValue=(String)object;
				if(this.tags.stream().filter(q->q.getId().equals(tagValue)).count()>0) {

					continue;
				}
				if(session!= null) {
					this.getTags().add(baseDaoNoGenerics.findById(session,tagValue, DataDictionaryItem.class));
				}else {
					this.getTags().add(baseDaoNoGenerics.findById(tagValue, DataDictionaryItem.class));
				}

			}
		}
		if(questionJson.containsKey("topic"))
		{
			this.setTopic(questionJson.getString("topic"));
		}
		if(questionJson.containsKey("analyze"))
		{
			this.setAnalyze(questionJson.getString("analyze"));
		}
	}
	
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		JSONArray tags=questionJson.getJSONObject("tag").getJSONArray("values");
		this.getTags().clear();
		for (Object object : tags) {
			String tagValue=(String)object;
			
			this.getTags().add(baseDaoNoGenerics.findById(session, tagValue, DataDictionaryItem.class));
			
		}
	}
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	
	private String id;
	/**
	 * 难度，存储为int类型
	 */
	@Column
	private Difficult difficult;
	
	@Column
	private QuestionType_Enum questionType_Enum;

	@Column
	private String comment;
	
	@Lob
	@Column(name="topicex")
	private String topic;//题目备注
	

	@Column
	private String code;
	
	@Column(name="titleex")
	@Lob
 
	private String title;
	
	@Column(name="titleforseach")
	@Lob
 
	private String titleforseach;  //仅供搜索用
	@Column
	private double score;
	
	@Version
	private int version;
	
	@OneToMany(fetch=FetchType.LAZY)
	@JoinColumn(name="currentQuestionid",nullable=true)
	private Set<Practice> practicesSet;

	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="examination_id")
	private Examination ownerExamination;
	
	 
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree questionCommType;
	
	private String cloneSourceId;
 
	@ManyToMany(fetch=FetchType.LAZY, targetEntity=DataDictionaryItem.class)
	private List<DataDictionaryItem> tags;
	
	public List<DataDictionaryItem> getTags() {
		return tags;
	}
	public void setTags(List<DataDictionaryItem> tags) {
		this.tags = tags;
	}
	public String getCloneSourceId() {
		return cloneSourceId;
	}
	public void setCloneSourceId(String cloneSourceId) {
		this.cloneSourceId = cloneSourceId;
	}
	
	public CommTree getQuestionCommType() {
		return questionCommType;
	}

	public void setQuestionCommType(CommTree questionCommType) {
		this.questionCommType = questionCommType;
	}

 

	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	
	public boolean isMustdo() {
		return mustdo;
	}

	public boolean getMustdo() {
		return mustdo;
	}
	
	public void setMustdo(boolean mustdo) {
		this.mustdo = mustdo;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getQuestionDesc() {
		return questionDesc;
	}

	public void setQuestionDesc(String questionDesc) {
		this.questionDesc = questionDesc;
	}

	public String getTitle() {
		
		if(title == null)
		{
			return "";
		}
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
		this.titleforseach= CommonHelper.extractTagValuesFromHTML(title);
	}
	public Difficult getDifficult() {
		return difficult;
	}

	public void setDifficult(Difficult difficult) {
		this.difficult = difficult;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	
	 

	public String getTopic() {
		return topic;
	}

	public void setTopic(String topic) {
		this.topic = topic;
	}
	@Column
	private boolean mustdo;
	
	@Column(name="questionDescex")
	@Lob
 
	private String questionDesc;//题目标题

	public String getQuestionText()
	{
		if(this.getDifficult() == Difficult.Difficult)
		{
			return ""+LangHelper.getMessage("4000_difficult")+"";
		}
		if(this.getDifficult() == Difficult.General)
		{
			return ""+LangHelper.getMessage("4000_general")+"";
		}
		if(this.getDifficult() == Difficult.Easy)
		{
			return ""+LangHelper.getMessage("4000_easy")+"";
		}
		return "";
	}
	
	public static Question createFromJsonData(JSONObject obj)
	{
		Question question = null;
		
		if(obj.getString("questiontype").equals(Question_Enum.SingleQuestion.toString()))
		{
			question = new SingleSelectQuestion();
		}
		else  if(obj.getString("questiontype").equals(Question_Enum.MutipleQuestion.toString()))
		{
			question = new MultSelectQuestion();
		}
		else  if(obj.getString("questiontype").equals(Question_Enum.TrueOrFalseQuestion.toString()))
		{
			question = new JudgeQuestion();
		} 
		else  if(obj.getString("questiontype").equals(Question_Enum.FillQuestion.toString()))
		{
			question = new FillQuestion();
		} else  if(obj.getString("questiontype").equals(Question_Enum.QuestAndAnswer.toString()))
		{
			question = new EssayQuestion();
		} 
		 
		
		question.setJsonData(obj);
		
		return question;
		
	}
	
	@Transient
	private String questionCommTypeId;
 
	
	public void setJsonData(JSONObject obj) {
		// TODO Auto-generated method stub
		 
		this.setId(obj.getString("id"));
		
		this.setTitle(obj.getString("title"));
 
		this.setQuestionDesc(obj.getString("questiondesc"));
		
		this.setDifficult(Difficult.values()[obj.getIntValue("difficult")]);
		
		this.setAnalyze(obj.getString("analyze"));
 
		this.setCode(obj.getString("code"));
		
		this.setScore(obj.getDoubleValue("score"));
		
		this.setPerAnswer(obj.getString("perAnswer"));
 
		this.setAnswertype(obj.getIntValue("answertype"));
		
		this.setStandardAnswer(obj.getString("standardAnswer"));		
		
		this.setQuestionCommTypeId(obj.getString("qtypeid"));
		
		this.setTopic(obj.getString("topic"));
		
		this.setHasRefOtherQuestion(obj.getBooleanValue("hasRefOtherQuestion")); 

		if(obj.get("cloneSourceId")!=null) {
			
			this.setCloneSourceId(obj.getString("cloneSourceId"));
		}
		
		JSONArray items = obj.getJSONArray("tags");
		for(int i=0; i<items.size(); ++i)
		{
			DataDictionaryItem d = new DataDictionaryItem();
			d.setId(items.getString(i));
			
			tags.add(d); 
		 
		}
		
		 
	}
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =   new JSONObject();
		ret.put("id", this.getId());
		ret.put("title",   this.getTitle());
		ret.put("type",   this.getTypeText());
		ret.put("questiontype", getQuestionType());
		ret.put("questiondesc", this.getQuestionDesc());
		ret.put("difficult", this.getDifficult() ==  null?"0":this.getDifficult().ordinal());
		ret.put("analyze", getAnalyze());
		ret.put("code", this.getCode());
		ret.put("score", this.getScore());
		ret.put("perAnswer", this.getPerAnswer());
		ret.put("answertype", this.getAnswertype());
		ret.put("standardAnswer", this.getStandardAnswer());
		ret.put("qty" +
				"peid", this.getQuestionCommType() ==  null?"":this.getQuestionCommType().getId());
		ret.put("qtype",this.getQuestionCommType()==  null?"":this.getQuestionCommType().getName() );
		ret.put("topic", this.getTopic() ==  null?"":this.getTopic());
		ret.put("hasRefOtherQuestion", this.getHasRefOtherQuestion());
		
		JSONArray items = new JSONArray();
		
		if( getTags() != null){
			for (DataDictionaryItem d : getTags())
			{
				items.add(d.getId());
			}
		}
		
		ret.put("tags", items);
		
		if(this.getCloneSourceId()!=null) {
			
			ret.put("cloneSourceId",this.getCloneSourceId());
		}
		
		return ret;
	}
	public String getQuestionType() {
		
		return "";
	}
	public String getTypeText()
	{
		return "";
	}
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return id.hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		 Question other = (Question) obj;
		 return	 (getId().equals(other.getId()));
		 
	}
	
	
	public	Answer createAnswer(JSONObject obj,BaseDaoNoGenericsImp persistDao)
	{
		 
		
		
	    return	createAnswer(null, obj, persistDao);
		
	}
	
	public	Answer createAnswer(Session session,JSONObject obj,BaseDaoNoGenericsImp persistDao)
	{
		Answer answer = null;
		String strType =obj.getString("questiontype"); 
		
		if(strType.equals( Question_Enum.MutipleQuestion.toString()    ) )
		{
			answer = new MulSelectAnswer();
		}
		
		else	if(strType.equals( Question_Enum.SingleQuestion.toString()   )  )
		{
			answer = new SingleSelectAnswer();
		}
		else if(strType.equals(Question_Enum.FillQuestion.toString()   )  )
		{
			answer = new FillQuestionAnswer();
		}
		else if(strType.equals( Question_Enum.QuestAndAnswer.toString())  )
		{
			answer = new EssayQuestionAnswer();
		}
		else if(strType.equals( Question_Enum.TrueOrFalseQuestion.toString())  )
		{
			answer = new JudegQuestionAnswer();
		}
		else
		{
			return null;
		}
		
		answer.setQuestion(null);
		answer.setQuestionJsonData(this.getJsonData().toString());
		{
			answer.createAnswer(session, obj,persistDao);
		}
		return answer;
	}
	
	

	 /**
	  * needSave ： 克隆题目是否需要保存题目的标识，当题目需要保存再缓存中时克隆题目不需保存
	  * 
	  * */
	public Question cloneQuestion(Session seesion,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {

		return null;
		
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}
	public QuestionType_Enum getQuestionType_Enum() {
		return questionType_Enum;
	}
	public void setQuestionType_Enum(QuestionType_Enum questionType_Enum) {
		this.questionType_Enum = questionType_Enum;
	}
	public void report(JSONArray jsonAry) {
		// TODO Auto-generated method stub
		
	}
	public String getTagsText() {
		// TODO Auto-generated method stub
		
		String str=null;
		for(DataDictionaryItem iter : this.getTags())
		{
			if(str == null)
			{
			 str  =	 LangHelper.getMessage(iter.getName());
			 
			}
			else
			{
				str  +=	"," +  LangHelper.getMessage(iter.getName());
			}
		}
		
		return str;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String name) {
		this.code = name;
	}
	public boolean isHasRefOtherQuestion() {
		return hasRefOtherQuestion;
	}
	public boolean getHasRefOtherQuestion() {
		return hasRefOtherQuestion;
	}
	public void setHasRefOtherQuestion(boolean hasRefOtherQuestion) {
		this.hasRefOtherQuestion = hasRefOtherQuestion;
	}
	public int getAnswertype() {
		return answertype;
	}
	public void setAnswertype(int answertype) {
		this.answertype = answertype;
	}
	public String getPerAnswer() {
		return perAnswer;
	}
	public void setPerAnswer(String perAnswer) {
		this.perAnswer = perAnswer;
	}

	public String checkRefLoop(BaseDaoNoGenericsImp dao,String childCode, List<Question> oQuestionList,   String strError, String strPath,  Set<String> routeSet) {
		// TODO Auto-generated method stub
		 if(routeSet.contains(this.getCode()))
		 {
			 
			 if(strError.indexOf(""+LangHelper.getMessage("auto_1688")+"" + strPath) < 0)
				{
				 strError += ("<p>"+LangHelper.getMessage("auto_1688")+"" + strPath+"</p>");	
				}
			 
			
			return strError;
		 }
		 
		   
		 
		 routeSet.add(this.getCode());
		 strPath += "-> " + this.getCode();
		 
		 
		 if(this.getPerAnswer() != null && !this.getPerAnswer().trim().isEmpty())
		 {
			 
			List<String> oList = CommonHelper.splitToArry(this.getPerAnswer(), ";");//当前题目的前置题目
			
			
			for(String iter : oList)
			{
				iter = iter.trim();
				
				List<String> codeList =CommonHelper.splitToArry(iter, "."); 
			 	
				for(Question Qiter : oQuestionList) 
				{	//取得当前的前置题目，进行递归验证前置题目是否循环引用
					if(Qiter.getCode().equals(codeList.get(0))) {
						Set<String> tempSet = CommonHelper.copySet(routeSet);
						  strError = Qiter.checkRefLoop(dao, codeList.size() > 1 ?codeList.get(1):"",   oQuestionList, strError, strPath, tempSet);
						 
						 
						 
						 
					}
				}
					 
			 
				
			}
		 }
		  
		 
		 if(this.getAnswertype() == 1)
		 {
				JSONArray ary = JSONArray.parseArray( this.getStandardAnswer());
				
				for(int kk=0; kk<ary.size(); ++kk)
				{
					String strRefCode = ary.getJSONObject(kk).getString("refCode");
					
					if(strRefCode.equals("Exam.Condition"))
					{
						continue;
					}
					
					List<String> list =	CommonHelper.splitToArry(strRefCode, ".");
							 
					 for(int j=0; j<oQuestionList.size(); ++j)
					 {
					 
						 if(oQuestionList.get(j).getCode().equals(list.get(0)) )
						 {
							 Set<String> tempSet = CommonHelper.copySet(routeSet);
							   strError  = oQuestionList.get(j).checkRefLoop(dao,list.size() > 1 ?list.get(1):"", oQuestionList, strError, strPath, tempSet);
							  
						 }
					 }
							 
						 
				}
				
				
		 }
		
		return strError;
	}

	public boolean isrefForHiden() {
		// TODO Auto-generated method stub
		return false;
	}

	public String getTitleforseach() {
		if(titleforseach == null)
		{
			return this.getTitle();
		}
		return titleforseach;
	}

	public void setTitleforseach(String titleforseach) {
		this.titleforseach = titleforseach;
	}

	public Examination getOwnerExamination() {
		return ownerExamination;
	}

	public void setOwnerExamination(Examination ownerExamination) {
		this.ownerExamination = ownerExamination;
	}

	public Integer getQIndex() {
		return qIndex;
	}

	public void setQIndex(Integer qIndex) {
		this.qIndex = qIndex;
	}
	
	
	
	public Set<Practice> getPracticesSet() {
		return practicesSet;
	}

	public void setPracticesSet(Set<Practice> practicesSet) {
		this.practicesSet = practicesSet;
	}

	public void forceDelete(Session session,BaseDaoNoGenerics  baseDaoNoGenericsImp){
		/*List<Answer> answerList;
		if(session != null){    // 535375
			answerList = baseDaoNoGenericsImp.findByHQL(session,"from Answer as Q where Q.question.id ='"+this.getId()+"' or  Q.questionJsonData like \'%" + this.getId()  +"%\' ", Answer.class);
		}else{
			answerList = baseDaoNoGenericsImp.findByHQL("from Answer as Q where Q.question.id ='"+this.getId()+"' or  Q.questionJsonData like \'%" + this.getId()  +"%\'", Answer.class);
		}

		for (Answer answer : answerList) {
			answer.forceDelete();//删除和答案有关的答案项绑定
			answer.setQuestion(null);//删除和题目的绑定
			
			if(answer.getExaminationReport()!=null){
				if(session != null){
					baseDaoNoGenericsImp.update(session,answer.getExaminationReport());
				}else{
					baseDaoNoGenericsImp.update(answer.getExaminationReport());
				}
			}
			
			if(session != null){
				baseDaoNoGenericsImp.delete(session,answer);
			}else{
				baseDaoNoGenericsImp.delete(answer);
			}
		}*/
		
		List<MactchPracticeRoom> mactchPracticeRooms;
		if(session != null){ 
			mactchPracticeRooms = baseDaoNoGenericsImp.findByHQL(session,"SELECT DISTINCT R from MactchPracticeRoom R JOIN R.questionList  Q "
					+ "where Q.id =\'"+this.getId()+"\'", MactchPracticeRoom.class);
		}else{
			mactchPracticeRooms = baseDaoNoGenericsImp.findByHQL("SELECT DISTINCT R from MactchPracticeRoom R JOIN R.questionList  Q "
					+ "where Q.id =\'"+this.getId()+"\'", MactchPracticeRoom.class);
		}

		for (MactchPracticeRoom room : mactchPracticeRooms) {
			room.setQuestionList(new ArrayList<Question>());//删除和题目的绑定
		}
		
		
		List<DailyPractice> dailyPractices;
		if(session != null){
			dailyPractices = baseDaoNoGenericsImp.findByHQL(session,"SELECT DISTINCT R from DailyPractice R JOIN R.questionSet  Q "
					+ "where Q.id =\'"+this.getId()+"\'", DailyPractice.class);
		}else{
			dailyPractices = baseDaoNoGenericsImp.findByHQL("SELECT DISTINCT R from DailyPractice R JOIN R.questionSet  Q "
					+ "where Q.id =\'"+this.getId()+"\'", DailyPractice.class);
		}

		for (DailyPractice practice : dailyPractices) {
			practice.setQuestionSet(new HashSet<Question>());//删除和题目的绑定
		}
		
	}
	
	/**
	 * 批量删除的题目和答案
	 * parentList:待删除题目的父关系题目集合
	 * questionIdMap：待删除的题目集合
	 * */
	public static void forceDelete(Session session,BaseDaoNoGenerics  baseDaoNoGenericsImp,List<Question> parentList,Map<String,Question> questionIdMap){
		
		if(questionIdMap.size() == 0){
			return;
		}
		Set<String> questionIdSet=questionIdMap.keySet();

// 
//		List<Answer> answerList;
//		if(session != null){
//			answerList = baseDaoNoGenericsImp.findByHQL(session,"from Answer as Q ", Answer.class);
//		}else{
//			answerList = baseDaoNoGenericsImp.findByHQL("from Answer as Q ", Answer.class);
//		}
// 
//		for (Answer answer : answerList) {
//			if(questionIdSet.contains(answer.getQuestion().getId())){
//				answer.forceDelete();//删除和答案有关的答案项绑定
//				answer.setQuestion(null);//删除和题目的绑定
//				if(session != null){
//					baseDaoNoGenericsImp.delete(session,answer);
//				}else{
//					baseDaoNoGenericsImp.delete(answer);
//				}
// 			}
//		}
		
		for(String qid : questionIdSet){
			Question question=questionIdMap.get(qid);
			if(parentList != null){
				parentList.remove(question);
			}
			question.forceDelete(session, baseDaoNoGenericsImp);
			if(session != null){
				baseDaoNoGenericsImp.delete(session,question);
			}else{
				baseDaoNoGenericsImp.delete(question);
			}
		}
		
	}
	
	//判断题目是否相同
	public boolean isEquals(Question other) {
	
		JSONObject currentJSON=this.getJsonData();
 		CommonHelper.viewJSONObject(currentJSON,"id","");//替换所有的id
		
		JSONObject otherJSON=other.getJsonData();
		CommonHelper.viewJSONObject(otherJSON,"id","");//替换所有的id
		
		return currentJSON.equals(otherJSON);
	}

	public String getQuestionCommTypeId() {
		return questionCommTypeId;
	}

	public void setQuestionCommTypeId(String questionCommTypeId) {
		this.questionCommTypeId = questionCommTypeId;
	}

 
	 

 
}
