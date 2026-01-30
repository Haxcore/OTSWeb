package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.QuestionErrorCode;

@Entity 
@Table
public class JudegQuestionAnswer  extends Answer {

	@Column
	public String answer;//答案选项
	
	@Override
	public	void createAnswer(Session session,JSONObject obj,BaseDaoNoGenericsImp selectItemDao)
	{
		 
	 
		answer = obj.getString("state");
		if(answer == null)
		{
			 
			return;
		}
			
	 
	}
	@Override
	public String	getAnswerTextForRef()
	{
		return answer;
	}
	@Override
	public boolean calcScore(ExaminationReport report, List<Answer> answerList,Session session, BaseDaoNoGenericsImp dao) throws Exception  
	{
		
		if (this.getQuestion().getAnswertype() == 0) {
			this.setStandardAnswer(this.getQuestion().getStandardAnswer());
		}
		else {
			String strStandarAnswer = Answer.getStnadardAnswerForComplex(report, this.getQuestion().getCode(), session, dao,
					answerList, this.getQuestion().getStandardAnswer());
			this.setStandardAnswer(strStandarAnswer);
		}
		
		
		if (this.getQuestion().getPerAnswer() != null && !this.getQuestion().getPerAnswer().isEmpty()) {
			if (!this.isPerAnswerRight(report,answerList, this.getQuestion().getPerAnswer(), session, dao)) {

				this.setErrorCode(QuestionErrorCode.PERANSWERISERROR);
				this.setIsRight(false);
				this.setScore(0);
				return true;
			}
		}
		boolean isRightAnswer =   false;
		if(this.getStandardAnswer() == null || this.getStandardAnswer().isEmpty())
		{
			isRightAnswer = false;
			this.setScore(0);
			
			this.setErrorCode(QuestionErrorCode.NOEQUAL);
		}
		else
		{
			 
			  isRightAnswer =    this.getStandardAnswer().equals(answer)  ; 
			if(isRightAnswer)
			{
				this.setScore( this.getQuestion().getScore());
			}
			else
			{
				this.setIsRight(false);
				this.setScore(0);
				this.setErrorCode(QuestionErrorCode.NOEQUAL);
			}
		}
				
			this.setIsRight(isRightAnswer);
			this.setHasCalcScore(true);
		 
		return this.isHasCalcScore();
	}
 
	
	
	
	@Override
	public String getAnswerText( ) {
		
		return answer;
	}
	
	@Override
	public void report(BaseDaoNoGenericsImp dao, JSONArray jsonAry) {
		// TODO Auto-generated method stub
	 
		
		for(int i=0; i<jsonAry.size(); ++i)
		{
			JSONObject temp = jsonAry.getJSONObject(i);
			
			if(temp.getString("questionid").equals(this.getQuestion().getId()))
			{
				JSONArray items = temp.getJSONArray("items");
				
				for(int j=0; j<items.size(); ++j)
				{
					JSONObject itemTemp = items.getJSONObject(j);
					
					if(itemTemp.getString("id").equals(  this.getQuestion().getId() +"_1" ))
					{
						itemTemp.put("count",   itemTemp.getInteger("count")  + ( this.getIsRight() ? 1:0) );
					}
					if(itemTemp.getString("id").equals(  this.getQuestion().getId() +"_2" ))
					{
						itemTemp.put("count",   itemTemp.getInteger("count")  + (getIsRight() ?0:1) );
					}
				}
			}
		}
		 
		
	}
	@Override
	public void setAnswer(JSONObject temp) {

		temp.put("state", answer);

		temp.put("isRight", getIsRight());

		//被上层覆盖
		temp.put("score", this.getScore());
		
		temp.put("myscore", this.getScore());

		if (this.getIsRight() != null && !this.getIsRight()) {
			temp.put("errormsg", LangHelper.getMessage(this.getErrorCode().toString()));
		}
		if (this.getStandardAnswer() != null) {
			if (this.getStandardAnswer().isEmpty()) {
				temp.put("rightIndex", "");
			} else {
				temp.put("rightIndex", this.getStandardAnswer().equals("1") ? ""+LangHelper.getMessage("4000_true")+"" : ""+LangHelper.getMessage("4000_false")+"");
			}
		}

	}
	
}
