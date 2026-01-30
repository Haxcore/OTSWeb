package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.LangHelper;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

@Entity 
@Table
public class JudgeQuestion  extends Question{
	@Override
	public String getTypeText()
	{
		return  ""+LangHelper.getMessage("4000_judgeQuetion")+"" ;
	}
	@Override
	public String getQuestionType() {
		
		return  Question_Enum.TrueOrFalseQuestion.toString();
	}
	

	public void parse(HttpServletRequest request, BaseDaoNoGenerics dao )
	{
		parse(request, dao, null);
	}
	
	public void parse(HttpServletRequest request, BaseDaoNoGenerics dao, Session session)
	{
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		
		setTitle(questionJson.getString("title"));
		super.update(request, dao, session);
		updateCode(dao, session);
		//setAnalyze(questionJson.getString("analyze"));
		if(request.getParameter("from") == null ||  !request.getParameter("from").equals("fromImport") ){
			super.forceDelete(session,dao);
		}
		
		if(questionJson.getString("score") != null)
		{
			setScore(Double.valueOf(questionJson.getString("score") ));
		}
		
		setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
		
		setQuestionDesc(questionJson.getString("questiondesc"));
		
		setAnswertype(questionJson.getIntValue("answertype") );
		
		boolean isRef=false;
		
		if(questionJson.getIntValue("answertype")  == 1) 
		{
			isRef=true;
			
			this.setStandardAnswer (questionJson.getString("complexAnswer"));
		}
		else
		{
			this.setStandardAnswer (questionJson.getString("isright"));
			
		}
		
		if(this.getPerAnswer() != null && !this.getPerAnswer().isEmpty())
		{
			isRef=true;
		}
		this.setHasRefOtherQuestion(isRef);
	}
	
	@Override
	public void setJsonData(JSONObject obj) {
		super.setJsonData(obj);
		
		if(getAnswertype ()  ==  0)
		{
			this.setStandardAnswer(obj.getString("isright")); 
		 
		}
	 	else
	 	{
	 		this.setStandardAnswer(obj.getString("complexAnswer")); 
			 	
 
	 	}
		
	}
	
	
	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =       super.getJsonData();
		  
		
	 	if(getAnswertype ()  ==  0)
		{
	 		 ret.put("isright", this.getStandardAnswer());
		 
		}
	 	else
	 	{
	 		ret.put("complexAnswer", this.getStandardAnswer());
	 	}
	 		
				
		return ret;
	}

	@Override
	public void report(  JSONArray jsonAry) {
		// TODO Auto-generated method stub
		
		boolean bfind = false;
		
		for(int i=0; i<jsonAry.size(); ++i)
		{
			JSONObject temp = jsonAry.getJSONObject(i);
			
			if(temp.getString("questionid").equals( getId()))
			{
				bfind = true;
				
				
			}
		}
		
		if(!bfind)
		{
			JSONObject temp = new JSONObject();
			temp.put("questionid", getId());
			temp.put("title",  getTitle());
			
			JSONArray items = new JSONArray();
			
		 
		 
			
			JSONObject item = new JSONObject();
			item.put("id",  getId() +"_1");
			item.put("count", 0);
			item.put("title", ""+LangHelper.getMessage("auto_1692")+"");
			items.add(item);
			 
			
			item = new JSONObject();
			item.put("id",  getId() +"_2");
			item.put("count", 0);
			item.put("title", ""+LangHelper.getMessage("auto_1693")+"");
			items.add(item);
				
				
			jsonAry.add(temp);
		}
	}
	@Override
	public JudgeQuestion cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		JudgeQuestion querystion=(JudgeQuestion)CommonHelper.CloneObject(this);
		querystion.clearclonedata();
		querystion.setId(UUID.randomUUID().toString());
		querystion.setTags(new ArrayList<>());
		querystion.setPracticesSet(new HashSet<>());
		for (DataDictionaryItem item : this.getTags()) {
			querystion.getTags().add(item);
		}
		querystion.setCloneSourceId(this.getId());
		if (needSave) {
			dao.save(session, querystion);
		}

		return querystion;
	}
	 

	
	@Override
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)
	{ 
	 
 
	 
		this.parse(request, baseDaoNoGenerics);
		
		baseDaoNoGenerics.update(this);
	}	
	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}
 
}
