package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

 
@Entity 
@Table
public class MultSelectQuestion extends SelectQuestion{

	
	public void parse(HttpServletRequest request,BaseDaoNoGenerics dao)
	{
		parse(request, dao, null);
	}
	
	public void parse(HttpServletRequest request,BaseDaoNoGenerics dao, Session session)
	{
		JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));

		super.update(request, dao, session);
		updateCode(dao, session);
		if(request.getParameter("from") == null ||  !request.getParameter("from").equals("fromImport") ){
			super.forceDelete(session,dao);
		}
		for(int i=0; i< getSelectItemList().size(); ++i)
		{
			if(session != null) {
				dao.delete(session, (SelectItem) getSelectItemList().get(i));
			}else {
				dao.delete((SelectItem) getSelectItemList().get(i));
			}
			
		}
		 getSelectItemList().clear();
		
		
		setTitle(questionJson.getString("title"));
		setAnswertype(questionJson.getIntValue("answertype") );
		JSONArray pickedItemIDs= null;
		boolean isRef=false;
		if(questionJson.getIntValue("answertype")  == 1) 
		{
			this.setStandardAnswer (questionJson.getString("complexAnswer"));
			isRef=true;
		}
		else
		{
			this.setStandardAnswer (questionJson.getString("pickedAnswers"));
			pickedItemIDs= questionJson.getJSONArray("pickedAnswers");//答案选项item的ids数组
			
		}
		setQuestionDesc(questionJson.getString("questiondesc"));

		setMinItem(questionJson.getIntValue("minitems"));
		
		setMaxItem(questionJson.getIntValue("maxitems"));
		
		if(questionJson.getString("score") != null)
		{
			setScore(questionJson.getDoubleValue("score"));
		}
		
		
		if(this.getPerAnswer() != null && !this.getPerAnswer().isEmpty())
		{
			isRef=true;
		}
		this.setHasRefOtherQuestion(isRef);
		
		
		
		setDifficult(Difficult.values()[questionJson.getIntValue("difficult")]);
		
		JSONArray dyItems = questionJson.getJSONArray("items");

		for (int i = 0; i < dyItems.size(); ++i) {
			SelectItem oItem = new SelectItem();

			JSONObject obj = dyItems.getJSONObject(i);

			oItem.setTitle(obj.getString("title"));
			
			oItem.setId(obj.getString("id"));
			
			oItem.setItemNo(obj.getString("no"));
			 
			if(questionJson.getIntValue("answertype")  == 0 && obj.getString("no") != null && pickedItemIDs != null ) 
			{
				if(pickedItemIDs.contains(obj.getString("no"))) {
					
					oItem.setPicked(true);
				}
			}
			dao.save(session, oItem);
			
			selectItemList.add(oItem);
		}
	
		//save(request, dao);
		
		//设置多选题得分策略
		setScoreStrategy(questionJson.getInteger("strategy"));
		setStrategyScore(questionJson.get("strategyScore")!=null?questionJson.getDoubleValue("strategyScore"):0d);
	}
	
	
	@Column
	private int minItem;
	
	@Column
	private int maxItem;

	public int getMinItem() {
		return minItem;
	}

	public void setMinItem(int minItem) {
		this.minItem = minItem;
	}

	public int getMaxItem() {
		return maxItem;
	}

	public void setMaxItem(int maxItem) {
		this.maxItem = maxItem;
	}
	@Override
	public String getTypeText()
	{
		return   LangHelper.getMessage(  "4000_23") ;
	}
	
	@Override
	public void setJsonData(JSONObject obj) {
		super.setJsonData(obj);
		
		this.setMinItem(obj.getIntValue("minitems"));
		this.setMaxItem(obj.getIntValue("maxitems"));
		if(getAnswertype ()  ==  0 && obj.getJSONArray("pickedAnswers") != null)
		{
			this.setStandardAnswer(obj.getJSONArray("pickedAnswers").toJSONString()); 
		}	 	 
		this.setScoreStrategy(obj.get("strategy")!=null?obj.getInteger("strategy"):0);
		this.setStrategyScore(obj.get("strategyScore")!=null?obj.getDoubleValue("strategyScore"):0d);
	}
	
	
	
	@Override
	public JSONObject getJsonData() {
		JSONObject ret =	super.getJsonData();
		
		ret.put("minitems",  this.getMinItem() );
		ret.put("maxitems",  this.getMaxItem() );
	 
		if(this.getAnswertype() == 0)
		{
			ret.put("pickedAnswers",  JSONArray.parseArray(  this.getStandardAnswer() ));
		}
		ret.put("strategy", this.getScoreStrategy());
		ret.put("strategyScore", this.getStrategyScore());
		return ret;
	}
	
	@Override
	public String getQuestionType() {
		return	Question_Enum.MutipleQuestion.toString();
		
	 
	}
	//返回在考试时该题的默认选择状态
	@Override
	public void setInitState(JSONObject ret)
	{
		ret.put("state", new JSONArray());
	}
	@Override
	public MultSelectQuestion cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		
		MultSelectQuestion multSelectQuestion=(MultSelectQuestion)CommonHelper.CloneObject(this);
		multSelectQuestion.clearclonedata();
		multSelectQuestion.setId(UUID.randomUUID().toString());
		multSelectQuestion.setPracticesSet(new HashSet<>());

		multSelectQuestion.setTags(new ArrayList<>());
		multSelectQuestion.setSelectItemList(new ArrayList<SelectItem>());
		
		for (DataDictionaryItem item : this.getTags()) {
			
			multSelectQuestion.getTags().add(item);
			
		}
		
		multSelectQuestion.setQuestionCommType(this.getQuestionCommType());
		if(needSave) {
			dao.save(session,multSelectQuestion);
		}
		List<SelectItem> selectItems=new ArrayList<SelectItem>();
		
		for (SelectItem selectItem : this.getSelectItemList()) {
			
			SelectItem sItem=(SelectItem)CommonHelper.CloneObject(selectItem);
			
			sItem.setId(UUID.randomUUID().toString());
			
			sItem.setQuestion(multSelectQuestion);
			
			selectItems.add(sItem);
			
			if(needSave) {
				dao.save(session,sItem);
			}
		}
		multSelectQuestion.setCloneSourceId(this.getId());
		multSelectQuestion.setSelectItemList(selectItems);
		
		return multSelectQuestion;
	}
	@Override
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)
	{
		super.update(request, baseDaoNoGenerics);
	 
		 parse(request, baseDaoNoGenerics);
		 
		baseDaoNoGenerics.update(this);

	}

	
	
	public boolean isRightSelect(List<SelectItem> paramselectItemList) {
		
		if(paramselectItemList.size() == 0)
		{
			return false;
		}
		
		for(int i=0; i<paramselectItemList.size(); ++i)
		{
			if(!paramselectItemList.get(i).isPicked())
			{
				return false;
			}
		}
		//判断完全匹配
		List<SelectItem> standarAnswerList=this.getSelectItemList().stream().filter(x->x.isPicked()).collect(Collectors.toList());
		if(paramselectItemList.size()!=standarAnswerList.size()) {
			
			return false;
		}
		
		return paramselectItemList.stream().allMatch(x->standarAnswerList.contains(x));
	}	
	
	public boolean isRightSelect(List<SelectItem> paramselectItemList, String strStandarAnswer) {
		// TODO Auto-generated method stub
		
		if(paramselectItemList.size() == 0 || strStandarAnswer == null)
		{
			return false;
		}
		//ABCD选项数组
		List<String> standarAnswerList = CommonHelper.splitToArry(strStandarAnswer, ";");
		
		//判断完全匹配
		if(paramselectItemList.size()!=standarAnswerList.size()) {
			
			if(paramselectItemList.size()>standarAnswerList.size()) {
				return false;
			}
		}

		return paramselectItemList.stream().allMatch(x->standarAnswerList.contains(x.getItemNo()));
	}
	/**
	 * 多选题得分策略 0：全选得分 1：少选得分 2：少选按比例得分（例如正确答案为A、B、C，总分为3只选了C个则得分为1分）
	 */
	private Integer scoreStrategy;
	
	public Integer getScoreStrategy() {
		return scoreStrategy!=null?scoreStrategy:0;
	}

	public void setScoreStrategy(Integer scoreStrategy) {
		this.scoreStrategy = scoreStrategy;
	}
	//少选得分-分数
	private Double strategyScore;
	
	public Double getStrategyScore() {
		return strategyScore;
	}

	public void setStrategyScore(Double strategyScore) {
		this.strategyScore = strategyScore;
	}

	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}
}
