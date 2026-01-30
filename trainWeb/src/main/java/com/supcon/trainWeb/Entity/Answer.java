package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.QuestionErrorCode;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Index;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity 
@Table(indexes = { @Index(name = "isRight_Index", columnList = "isRight")})
@Inheritance(strategy = InheritanceType.JOINED)
public class Answer {
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="QuestionAnswer")
	@OrderColumn(name="QuestionAnswerIndex")  
	private List<AnswerScoreChangeLogItem> answerScoreChangeLogItemList;
	
	public List<AnswerScoreChangeLogItem> getAnswerScoreChangeLogItemList() {
		return answerScoreChangeLogItemList;
	}

	public void setAnswerScoreChangeLogItemList(List<AnswerScoreChangeLogItem> answerScoreChangeLogItemList) {
		this.answerScoreChangeLogItemList = answerScoreChangeLogItemList;
	}
	
	public Answer()
	{
		setId(UUID.randomUUID().toString());
		score=0d;
		aiScore = 0d;
		errorCode=QuestionErrorCode.NOEQUAL;
		setIshiden(false);
	}

	
	@Column
	@Lob
	private String questionJsonData;
	
	
	//答题记录
	@Column
	@Lob
	private String recordsJsonData;
		
	
	@Column
	private Boolean ishiden;
	
	public boolean isIshiden() {
		if(ishiden == null)
		{
			return false;
		}
		return ishiden;
	}

	public void setIshiden(boolean ishiden) {
		this.ishiden = ishiden;
	}
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	
	private String id;
	
	@Version
	private int version;
	
	@Column
	private double score=0;
	
	//AI评分
	@Column
	private Double aiScore;
	
	@Lob
	@Column
	private String comment;//评语

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}
	
	public double getScore() {
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}

	public Double getAiScore() {
		return aiScore;
	}

	public void setAiScore(Double aiScore) {
		this.aiScore = aiScore;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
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
	 
		Answer other = (Answer) obj;
		return	 (id.equals(other.getId()));
		 
	}
	
	
	static public  List<String>  parseAnswer(String value )
	{
		 List<String> list = new ArrayList<String>();
		 
		try
		{  
			JSONArray  ary =	JSONArray.parseArray(value);
			
			for(int i=0; i<ary.size(); ++i)
			{
				list.add(ary.getString(i));
			}
		}
		catch(Exception ep)
		{
			list = CommonHelper.splitToArry(value,  ";");
		}
		return list;
	}
 
	static public boolean isEqualAnswer(String answerA, String answerB)
	{
		if(answerB == null || answerA == null)
		{
			return false;
		}
		List<String> listA = parseAnswer(answerA );
		List<String> listB =parseAnswer(answerB );
		
		
		for(int i=0; i<listA.size(); ++i)
		{
			 boolean isFind = false;
			for(int j=0; j<listB.size(); ++j)
			{
				if(  listA.get(i).trim().equals(listB.get(j).trim()))
				{
					isFind = true;
					break;
				}
			}
			
			if(!isFind) {
				return false;
			}
		}
		
		 
		for(int i=0; i<listB.size(); ++i)
		{
			 boolean isFind = false;
			for(int j=0; j<listA.size(); ++j)
			{
				if(  listA.get(j).trim().equals(listB.get(i).trim()))
				{
					isFind = true;
					break;
				}
			}
			
			if(!isFind) {
				return false;
			}
		}
		
		
		return true;
				
	}
	
	static public String getStnadardAnswerForComplex( ExaminationReport report, String myQuestionCode, Session session, BaseDaoNoGenericsImp dao, List<Answer> answerList, String complexAnswer)
	{
		JSONArray ary =	JSONArray.parseArray(complexAnswer);
		 
		for(int i=0; i<ary.size(); ++i)
		{
			String strRefCode = ary.getJSONObject(i).getString("refCode");
			String strRefValue = ary.getJSONObject(i).getString("refValue");
			String strValue = ary.getJSONObject(i).getString("value");
			
			 for(int j=0; j<answerList.size(); ++j)
			 {
				 if(strRefCode.equals("Exam.Condition"))
				 {
					 if(report.getWorkSituation() != null && report.getWorkSituation().equals(strRefValue))
					 {
						 return strValue;
					 }
					 
					 continue;
				 }
				 
				if(!answerList.get(j).getQuestion().getQuestionType().equals(Question_Enum.FillQuestion.toString()))
				{
					 if(answerList.get(j).getQuestion().getCode().equals(strRefCode))
					 {
					   if(isEqualAnswer(strRefValue,	 answerList.get(j).getAnswerTextForRef()))
					   {
						   return  strValue ;
					   }
					 }
				}
				else
				{
					 List<String> codeList = CommonHelper.splitToArry(strRefCode, ".");
					 
					 if(codeList.size() == 2)
					 {
						 String CodeTemp  = strRefCode;
						 if(codeList.get(0).equals("this"))
						 {
							 CodeTemp = myQuestionCode; 
						 }
						 else
						 {
							 CodeTemp = codeList.get(0);
						 }
						 
						 
						 if(CodeTemp.equals(answerList.get(j).getQuestion().getCode()))
						 { 
							 FillQuestionAnswer fillQuestionAnswer = dao.findById(session,answerList.get(j).getId(), FillQuestionAnswer.class);
							 
							 for(int t = 0; t<fillQuestionAnswer.getFillQuestionAnswerItemList().size(); ++t)
							 {
								 if(fillQuestionAnswer.getFillQuestionAnswerItemList().get(t).getFillQuestionItem().getCode().equals(codeList.get(1)))
								 {
									 if(isEqualAnswer(strRefValue,	 fillQuestionAnswer.getFillQuestionAnswerItemList().get(t).getAnswerTextForRef()))
									   {
									   		return  strValue ;
									   }
								 }
							 }
						 }
						 
					 }
					 
					
				}
			 }
		}
		return null;
	}
	
	public boolean isPerAnswerRight(ExaminationReport report, List<Answer> answerList, String perAnswer,Session session, BaseDaoNoGenericsImp dao) throws Exception {
		// TODO Auto-generated method stub

	 

	 List<String> list =	CommonHelper.splitToArry(perAnswer, ";");
	 
		
 
	 for(int i=0; i<list.size(); ++i)
	 {
		  
		 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
		 
		 if(codelist.size() == 1)
		 {
			 for(int j=0; j<answerList.size(); ++j)
			 {
				 if(answerList.get(j).getQuestion().getCode().equals(codelist.get(0)))
				 {
					 if(!answerList.get(j).isRight(report,answerList, session, dao))
					 {
						 return false;
					 }
					 
				 }
			 }
		 }
		 else //复杂题目类型
		 {
			 String code = codelist.get(0);
			 if(codelist.get(0).equals("this"))
			 {
				 code = this.getQuestion().getCode();
			 }
			 
				 
			 for(int j=0; j<answerList.size(); ++j)
			 {
				 if(answerList.get(j).getQuestion().getCode().equals(code))
				 {
					 FillQuestionAnswer fillQuestionAnswer = dao.findById(session,answerList.get(j).getId(), FillQuestionAnswer.class);
					 List<FillQuestionAnswerItem> fitem=fillQuestionAnswer.getFillQuestionAnswerItemList();
					 for(int t=0; t<fitem.size(); ++t)
					 {
						 if(fitem.get(t).getFillQuestionItem().getCode().equals(codelist.get(1)))
						 {
							 fitem.get(t).calcItemScore(report, answerList, session, dao);
							 
							 if(! fitem.get(t).isRight())
							 {
								 return false;
							 }
						 }
					 }
				 }
			 }
		 }
	 }
		
	 return true;
	}
	 
 
	@Column(nullable=true)
	private Boolean isRight;  //正确判断简单题目(单选，多选，问答， ） 千里
	
    @Column
    private QuestionErrorCode errorCode;
	
	private boolean isRight(ExaminationReport report,List<Answer> answerList, Session session, BaseDaoNoGenericsImp dao) throws Exception {
		// TODO Auto-generated method stub
		
		if(getIsRight() == null)
		{
			calcScore(report,  answerList,  session,   dao) ;
		}
		return getIsRight();
	}

	@ManyToOne( fetch = FetchType.LAZY)
    @JoinColumn(name="Question",nullable=true)
	private Question question;

	@ManyToOne( fetch = FetchType.LAZY) 
    @JoinColumn(name="QuestionnaireMember",nullable=true)
	private QuestionnaireMember questionnaireMember;

	@ManyToOne( fetch = FetchType.LAZY) 
    @JoinColumn(name="examinationReport_id",nullable=true)
	private ExaminationReport examinationReport;
	
	@Column(name="questionTitleForsearchEx")
	@Lob
    private String questionTitleForsearch;
	
	
	@Column
    private String questionCode;

	public	void createAnswer(Session session, JSONObject obj,BaseDaoNoGenericsImp persistDao)
	{
		
	}

	public void setAnswer(JSONObject temp) {
		// TODO Auto-generated method stub
		temp.put("answerid", this.getId());
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}

	public Question getQuestion() {
		if(question != null)
		{
			return question;
		}
		return Question.createFromJsonData(JSON.parseObject(this.getQuestionJsonData()));
	}

	public void setQuestion(Question question) {
		
		this.question = question;
	}

	public QuestionnaireMember getQuestionnaireMember() {
		return questionnaireMember;
	}

	public void setQuestionnaireMember(QuestionnaireMember questionnaireMember) {
		this.questionnaireMember = questionnaireMember;
	}

	public String getAnswerText() {
		// TODO Auto-generated method stub
		return null;
	}

	public void report(BaseDaoNoGenericsImp dao, JSONArray jsonAry) {
		// TODO Auto-generated method stub
		
	}

	public int getQuestionNumber() {
		// TODO Auto-generated method stub
		return 1;
	}
	 @Column
	private boolean hasCalcScore;
	public boolean hasCalc() {
		// TODO Auto-generated method stub
		return isHasCalcScore();
	}



	public boolean isHasCalcScore() {
		return hasCalcScore;
	}

	public void setHasCalcScore(boolean hasCalcScore) {
		this.hasCalcScore = hasCalcScore;
	}
	
	@Column
	private String standardAnswer; // 参考答案
	public String getStandardAnswer() {
		return standardAnswer;
	}

	public void setStandardAnswer(String standardAnswer) {
		this.standardAnswer = standardAnswer;
	}

	public boolean calcScore(ExaminationReport report, List<Answer> answerList,Session session, BaseDaoNoGenericsImp dao) throws Exception    {
		// TODO Auto-generated method stub
		return true;
	}

	public Boolean getIsRight() {
		
		return isRight;
	}

	public void setIsRight(Boolean isRight) {
		this.isRight = isRight;
	}

	//返回用于关联比较的答案值
	public String getAnswerTextForRef() {
		// TODO Auto-generated method stub
		return "";
	}

	public QuestionErrorCode getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(QuestionErrorCode errorCode) {
		this.errorCode = errorCode;
	}

	public void updateScore() {
		// TODO Auto-generated method stub
		
	}

	public ExaminationReport getExaminationReport() {
		return examinationReport;
	}

	public void setExaminationReport(ExaminationReport examinationReport) {
		this.examinationReport = examinationReport;
	}
	
	
	public String getQuestionTitleForsearch() {
		return questionTitleForsearch;
	}

	public void setQuestionTitleForsearch(String questionTitleForsearch) {
		this.questionTitleForsearch = questionTitleForsearch;
	}

	public Boolean getRightState() {

		return this.getScore()==this.getQuestion().getScore();
	}

	public void forceDelete() {
		
		
	}
	public Boolean basicCalculate(BaseDaoNoGenericsImp dao) {
		 
		return basicCalculate(dao,dao.getSession());
	}
	
	public Boolean basicCalculate(BaseDaoNoGenericsImp dao,Session session) {
		try {
			calcScore(null, new ArrayList<Answer>(), session, dao);
		} catch (Exception e) {
			
			e.printStackTrace();
			
			return null;
		}
		return isRight;
	}

	public String getQuestionJsonData() {
		return questionJsonData;
	}

	public void setQuestionJsonData(String questionJsonData) {
		this.questionJsonData = questionJsonData;
		
		if(StringUtils.isNotBlank(questionJsonData)){
			Question qu = Question.createFromJsonData(JSON.parseObject(questionJsonData));
			this.questionCode = qu.getCode();
			this.questionTitleForsearch = CommonHelper.extractTagValuesFromHTML(qu.getTitle());
		}
		
	}

	public String getRecordsJsonData() {
		return recordsJsonData;
	}

	public void setRecordsJsonData(String recordsJsonData) {
		this.recordsJsonData = recordsJsonData;
	}

	public String getQuestionCode() {
		return questionCode;
	}

	public void setQuestionCode(String questionCode) {
		this.questionCode = questionCode;
	}
	
	
	
	
}
