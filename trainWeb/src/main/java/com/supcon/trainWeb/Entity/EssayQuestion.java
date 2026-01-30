package com.supcon.trainWeb.Entity;


import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import org.hibernate.Session;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
@Entity 
@Table
public class EssayQuestion extends Question{
	@Override
	public String getTypeText()
	{
		return  ""+LangHelper.getMessage("4000_essayquestion")+"" ;
	}
	@Override
	public String getQuestionType() {
		
	return	Question_Enum.QuestAndAnswer.toString();
		//return "essayquestionexam";
	}
	public String getAnalyze() {
		return analyze;
	}
	public void setAnalyze(String analyze) {
		this.analyze = analyze;
	}
	@Override
	public void setJsonData(JSONObject obj) {
		super.setJsonData(obj);
		
		this.setScore(obj.getDoubleValue("allscore"));
		
	}
	 
	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =       super.getJsonData();
		  

 
		ret.put("state", "");
		
	
		ret.put("analyze", getAnalyze());
		ret.put("allscore",   this.getScore());
		return ret;
	}
	
 
	@Lob
	@Column(name="analyzeex" ) //大字段问题
	private String analyze;
	
	
	@Override
	public EssayQuestion cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		
		EssayQuestion essayQuestion=(EssayQuestion)CommonHelper.CloneObject(this);
		essayQuestion.clearclonedata();
		essayQuestion.setId(UUID.randomUUID().toString());
		 
		essayQuestion.setCloneSourceId(this.getId());
		essayQuestion.setPracticesSet(new HashSet<>());
		essayQuestion.setTags(new ArrayList<>());
		if (needSave) {
			dao.save(session, essayQuestion);
		}
		
		for (DataDictionaryItem item : this.getTags()) {
			
			essayQuestion.getTags().add(item);
			
		}
		return essayQuestion;
	}
	
	@Override
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)
	{
		super.update(request, baseDaoNoGenerics);
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		EssayQuestion question = this;
		question.setTitle(questionJson.getString("title"));
	
		
		if(questionJson.get("analyze") !=null ){
			question.setAnalyze(questionJson.getString("analyze"));
		}
		if(questionJson.get("score") !=null ){
			question.setScore(questionJson.getDouble("score"));
		}
		if(questionJson.get("difficult") !=null ){
			question.setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
		}
		
		question.setQuestionDesc(questionJson.getString("questiondesc"));
		  
		baseDaoNoGenerics.update(question);
	}
	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}
	
}
