package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.QuestionErrorCode;

@Entity
@Table
public class SingleSelectAnswer extends SelectAnswer {

	@ManyToOne(fetch = FetchType.LAZY) // 删除时撤销所有的外键关联
	@JoinColumn(name = "selectItem", nullable = true)
	private SelectItem selectItem;// 答案选项
	

	@Override
	public void createAnswer(Session session, JSONObject obj, BaseDaoNoGenericsImp selectItemDao) {

		if(obj.getString("state")==null) {
			return;
		}
		//可能存在临时区
		SelectItem item=selectItemDao.findById(session, obj.getString("state"), SelectItem.class);
		if(item != null) {
			setSelectItem(item);
		}else {	
			
			SingleSelectQuestion question=(SingleSelectQuestion)this.getQuestion();
			for(SelectItem iterItem : question.getSelectItemList()) {
				
				if(iterItem.getId().equals(obj.getString("state"))) {
					setSelectItem(null);
					setRecordsJsonData(iterItem.getJsonData().toJSONString());
					
					break;
				}
				
			}
			
		}
		

		// if(selectItem!=null) {
		// this.setScore(calcScore());
		// }
	}

	@Override
	public void report(BaseDaoNoGenericsImp dao, JSONArray jsonAry) {
		// TODO Auto-generated method stub

		super.report(dao, jsonAry);

		for (int i = 0; i < jsonAry.size(); ++i) {
			JSONObject temp = jsonAry.getJSONObject(i);

			if (temp.getString("questionid").equals(this.getQuestion().getId())) {
				JSONArray items = temp.getJSONArray("items");

				for (int j = 0; j < items.size(); ++j) {
					JSONObject itemTemp = items.getJSONObject(j);

					if (this.getSelectItem() != null && itemTemp.getString("id").equals(this.getSelectItem().getId())) {
						itemTemp.put("count", itemTemp.getInteger("count") + 1);
					}
				}
			}
		}
	}

	@Override
	public boolean calcScore(ExaminationReport report,List<Answer> answerList, Session session, BaseDaoNoGenericsImp dao) throws Exception {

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

	 
		 

			if (this.getStandardAnswer() != null && getSelectItem() != null && getSelectItem().getItemNo().equals(this.getStandardAnswer()) ) {

				this.setScore(getSelectItem().getQuestion().getScore());

				this.setIsRight(true);
			} else {
				this.setIsRight(false);
				this.setScore(0);
				this.setErrorCode(QuestionErrorCode.NOEQUAL);
			}
		 

		this.setHasCalcScore(true);
		return this.isHasCalcScore();
	}

	@Override
	public String getAnswerText() {
		if (getSelectItem() != null) {
			return getSelectItem().getTitle();
		}
		return "";
	}

	@Override
	public String getAnswerTextForRef() {

		if (getSelectItem() != null) {
			return getSelectItem().getItemNo();
		}
		return "";
	}

	@Override
	public void setAnswer(JSONObject temp) {
		// TODO Auto-generated method stub
		if (getSelectItem() != null) {
			temp.put("state", getSelectItem().getId());

			
			// 评分以及获取标准答案 写在setAnswer中
			if(this.getIsRight() != null &&  !this.getIsRight())
			{
				temp.put("errormsg", LangHelper.getMessage( this.getErrorCode().toString()));
			}
			

			

		}
		temp.put("isRight",  this.getIsRight() == null?"":this.getIsRight() );
		temp.put("rightIndex", this.getStandardAnswer());
		temp.put("score", this.getScore());
		temp.put("myscore", this.getScore());
	}

	public SelectItem getSelectItem() {
		
		if(selectItem != null) {
			return selectItem;
		}		
		return  SingleSelectAnswer.createItemFromJsonData(JSON.parseObject(this.getRecordsJsonData()), this.getQuestion().getJsonData());
	}

	public void setSelectItem(SelectItem selectItem) {
		this.selectItem = selectItem;
	}

	@Override
	public void forceDelete() {
		
		this.setSelectItem(null);
	}

	
	
	public static SelectItem createItemFromJsonData(JSONObject obj ,JSONObject  questionData ) {
		
		if(obj  == null) {
			return null;
		}
		
		SingleSelectQuestion question=new SingleSelectQuestion();
		question.setJsonData(questionData);

		SelectItem selectItem= new SelectItem();

		for(SelectItem iterItem : question.getSelectItemList()) {

			if(iterItem.getId().equals(obj.getString("id"))) {

				selectItem=iterItem.clone();		

				break;
			}

		}


		return selectItem;
	}
	
}
