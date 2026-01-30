package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.QuestionType_Enum;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

@Entity 
@Table
public class SingleSelectQuestion extends SelectQuestion{
	
	@Override
	public String getTypeText()
	{
		return   LangHelper.getMessage(  "4000_22") ;
	}
	@Override
	public String getQuestionType() {
		return	Question_Enum.SingleQuestion.toString();
		
		 
	}

	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =       super.getJsonData();
	  
		ret.put("type", 0);
		ret.put("pickedAnswers", "");
		
		return ret;
	}
	
	
 
	
	
	public void parse(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)
	{
		parse(request, baseDaoNoGenerics, null);
	}
	
	public void parse(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics,Session session)
	{
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		
		
		super.update(request, baseDaoNoGenerics, session);
		
		if(questionJson.getString("score") != null && !questionJson.getString("score").isEmpty())
		{
			this.setScore(questionJson.getDouble("score"));
		}
		updateCode(baseDaoNoGenerics, session);
		
		if(request.getParameter("from") == null ||  !request.getParameter("from").equals("fromImport") ){
			super.forceDelete(session, baseDaoNoGenerics);
		}
		
		for(int i=0; i<getSelectItemList().size(); ++i)
		{
			if (session != null) {
				baseDaoNoGenerics.delete(session, (SelectItem)getSelectItemList().get(i));
			} else {
				baseDaoNoGenerics.delete((SelectItem)getSelectItemList().get(i));
			}
			
		}
		getSelectItemList().clear();
		
		setTitle(questionJson.getString("title"));

		
			
		
		setAnswertype(questionJson.getIntValue("answertype") );
		
		boolean isRef=false;
		
		if(questionJson.getIntValue("answertype")  == 1) 
		{
			isRef=true;
			this.setStandardAnswer (questionJson.getString("complexAnswer"));
		}
		else
		{
			this.setStandardAnswer (questionJson.getString("picked"));
			
		}
		setQuestionDesc(questionJson.getString("questiondesc"));
		
		setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
		
		JSONArray dyItems = questionJson.getJSONArray("items");


		if(this.getPerAnswer() != null && !this.getPerAnswer().isEmpty())
		{
			isRef=true;
		}
		this.setHasRefOtherQuestion(isRef);
		
		for (int i = 0; i < dyItems.size(); ++i) {
			
			SelectItem oItem = new SelectItem();
			
			JSONObject obj = dyItems.getJSONObject(i);
			
			oItem.setTitle(obj.getString("title"));
			
		 
			
			oItem.setItemNo(obj.getString("no"));
			
			if(questionJson.getIntValue("answertype")  == 0)
			{
				if(obj.getString("no").equals(questionJson.getString("picked")))
				{
					oItem.setPicked(true);
				}
			}
	 
		
		
			baseDaoNoGenerics.save(session, oItem);
			
			selectItemList.add(oItem);
		}
		
		/*if(questionJson.getString("type").equals( "forresource" )){
			  setQuestionType_Enum(QuestionType_Enum.scoringbank);
		}
		else if(questionJson.getString("type").equals( "forInquiryresource" )){
			setQuestionType_Enum(QuestionType_Enum.InquiryBank);
		}*/
		
	}
	
	@Override
	public void update(HttpServletRequest request,BaseDaoNoGenerics  dao)
	{
		super.update(request, dao);
		parse(request, dao);
		
		dao.update(this);
		
		 
	}
	
	@Override
	public SingleSelectQuestion cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		
		SingleSelectQuestion singleSelectQuestion=(SingleSelectQuestion)CommonHelper.CloneObject(this);
		singleSelectQuestion.clearclonedata();
		singleSelectQuestion.setId(UUID.randomUUID().toString());
		singleSelectQuestion.setPracticesSet(new HashSet<>());

		singleSelectQuestion.setQuestionCommType(this.getQuestionCommType());
		
		singleSelectQuestion.setTags(new ArrayList<DataDictionaryItem>());
		
		singleSelectQuestion.setSelectItemList(new ArrayList<SelectItem>());
		
		for (DataDictionaryItem item : this.getTags()) {

			singleSelectQuestion.getTags().add(item);
			
		}
		if(needSave) {
			dao.save(session,singleSelectQuestion);
		}

		List<SelectItem> selectItems=new ArrayList<SelectItem>();
		
		for (SelectItem selectItem : this.getSelectItemList()) {
			
			SelectItem sItem=(SelectItem)CommonHelper.CloneObject(selectItem);
			
			sItem.setId(UUID.randomUUID().toString());
			
			sItem.setQuestion(singleSelectQuestion);
			
			if(needSave) {
				dao.save(session,sItem);
			}
			selectItems.add(sItem);
			
		}
		
		singleSelectQuestion.setSelectItemList(selectItems);
		
		singleSelectQuestion.setCloneSourceId(this.getId());
		
		return singleSelectQuestion;
	}
	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}
}
