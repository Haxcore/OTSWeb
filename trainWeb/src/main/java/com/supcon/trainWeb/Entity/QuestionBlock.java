package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.persistence.CascadeType;
 
import javax.persistence.Entity;
import javax.persistence.FetchType;
 
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

  

 
@Entity 
@Table
public class QuestionBlock  extends Question{
 
	
	/**
	 * 难度，存储为int类型
	 */ 
	 
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="QuestionBlock_ID")
	@OrderColumn(name="QuestionBlockIndex")
	private List<Question> questionList;

	public List<Question> getQuestionList() {
		return questionList;
	}

	public void setQuestionList(List<Question> questionList) {
		this.questionList = questionList;
	}
	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =  new JSONObject();
		
		ret.put("title",  this.getTitle() );
		
		ret.put("id", this.getId());
		ret.put("type",   this.getTypeText());
		
		ret.put("questiontype", this.getQuestionType() );
		
		return ret;
	}
	@Override
	public String getTypeText()
	{
		return   LangHelper.getMessage(  "4000_21") ;
	}
	@Override
	public String getQuestionType() {
		return	Question_Enum.QuestionBlock.toString();
		
 
	}
	
	@Override
	public Question cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		QuestionBlock block=(QuestionBlock)CommonHelper.CloneObject(this);
		block.setId(UUID.randomUUID().toString());
		block.setCloneSourceId(this.getId());	
		block.clearclonedata();
		List<Question> questionList=new ArrayList<Question>();
		for (Question item : this.getQuestionList()) {

			Question sItem=(Question)CommonHelper.CloneObject(item);

			sItem.setId(UUID.randomUUID().toString());
			sItem.setCloneSourceId(item.getId());
			questionList.add(sItem);

			if(needSave) {
				dao.save(session,sItem);
			}
			
		}
		block.setQuestionList(questionList);

		
		block.setTags(new ArrayList<>());
		
		 
		
		
		
		return block;
	}
}
