package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.ManyToMany;
import javax.persistence.MapKeyColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.QuestionErrorCode;
import com.supcon.trainWeb.Server.QuestionnaireServer;

@Entity 
@Table
public class MulSelectAnswer extends SelectAnswer {
	
	public MulSelectAnswer()
	{
		setSelectItemList(new ArrayList<SelectItem>());	
	}
 
	
	@ManyToMany(cascade=CascadeType.PERSIST,fetch=FetchType.LAZY)
	@JoinTable(name="MulSelectAnswer_SelectItem",joinColumns={@JoinColumn(name="mulSelectAnswer_id")},inverseJoinColumns ={@JoinColumn(name="SelectItem_id")})
	/*
	 * @OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	 * 
	 * @JoinColumn(name="MulSelectAnswer")
	 * 
	 * @OrderColumn(name="MulSelectAnswerIndex")
	 */
	private List<SelectItem> selectItemList;
	
	
 
	public List<SelectItem> getSelectItemList() {
		
		if(this.getRecordsJsonData() != null) {
			return MulSelectAnswer.createItemFromJSONData(JSON.parseArray(this.getRecordsJsonData()),  this.getQuestion().getJsonData());
		}
		
		return selectItemList;
		
	}
	public void setSelectItemList(List<SelectItem> selectItemList) {
		this.selectItemList = selectItemList;
	}
	@Override
	public String getAnswerText( ) {
		String str = "";
		if(getSelectItemList().size() > 0 )
		{
			
			for(SelectItem iter : getSelectItemList())
			{
				str+= iter.getTitle()+";";
			}
		
		}
		return str;
	}
	@Override
	public String	getAnswerTextForRef()
	{
		String str = "";
		if(getSelectItemList().size() > 0 )
		{
			
			for(SelectItem iter : getSelectItemList())
			{
				if(str.isEmpty())
				{
					str = iter.getItemNo();	
				}
				else
				{
					str += ";"+ iter.getItemNo();	
				}
				
				
			}
		
		}
		return str;
		 
	}
	@Override
	public void report(BaseDaoNoGenericsImp dao, JSONArray jsonAry) {
		// TODO Auto-generated method stub
		 super.report(dao, jsonAry);
		
		for(int i=0; i<jsonAry.size(); ++i)
		{
			JSONObject temp = jsonAry.getJSONObject(i);
			
			if(temp.getString("questionid").equals(this.getQuestion().getId()))
			{
				JSONArray items = temp.getJSONArray("items");
				
				for(int j=0; j<items.size(); ++j)
				{
					JSONObject itemTemp = items.getJSONObject(j);
					
					for(int t=0; t<this.getSelectItemList().size(); ++t)
					{
					if(itemTemp.getString("id").equals(   this.getSelectItemList().get(t).getId()  ))
					{
						itemTemp.put("count",   itemTemp.getInteger("count")  + 1 );
					}
					}
				}
			}
		}
	}
	
	
	//@Autowired
	//public SelectItemDao selectitemDao;
	
	@Override
	public	void createAnswer(Session session,JSONObject obj,BaseDaoNoGenericsImp selectItemDao)
	{
		JSONArray ary =	obj.getJSONArray("state");
		
		 JSONArray arry=new JSONArray();

		 boolean needSaveJSON=false;
		 
		for(int i=0; i<ary.size(); ++i)
		{			 
			 SelectItem item = selectItemDao.findById(session,ary.getString(i),SelectItem.class);
			 if(item != null) {
				 getSelectItemList().add(item);		 
			 }else {
				 MultSelectQuestion question=(MultSelectQuestion)this.getQuestion();
					for(SelectItem iterItem : question.getSelectItemList()) {
						
						if(iterItem.getId().equals(ary.getString(i))) {
							needSaveJSON=true;
							arry.add(iterItem.getJsonData());
							continue;
						}
						
					}
				 
			 }
			 
			 
		}
		if(needSaveJSON) {
			setRecordsJsonData(arry.toJSONString());
		}
		
		
		
		 
	
		 
	}
	
	@Override
	public boolean calcScore(ExaminationReport report, List<Answer> answerList,Session session, BaseDaoNoGenericsImp dao) throws Exception  
	{
		if(this.getQuestion().getAnswertype() == 0)
		{ 	
			this.setStandardAnswer(CommonHelper.joinJSONArray(JSONArray.parseArray(this.getQuestion().getStandardAnswer()), ";"));
			
			
		}
		else
		{
			String strStandarAnswer = Answer.getStnadardAnswerForComplex(report, this.getQuestion().getCode(), session, dao,
					answerList, this.getQuestion().getStandardAnswer());

				this.setStandardAnswer(strStandarAnswer);
		}
		if (this.getQuestion().getPerAnswer() != null && !this.getQuestion().getPerAnswer().isEmpty()) {
			if (!this.isPerAnswerRight(report, answerList, this.getQuestion().getPerAnswer(), session, dao)) {

				this.setErrorCode(QuestionErrorCode.PERANSWERISERROR);
				this.setIsRight(false);
				this.setScore(0);
				return true;
			}
		}
		MultSelectQuestion question = (MultSelectQuestion)getQuestion();
		
		boolean	isRightAnswer = question.isRightSelect(getSelectItemList()); 
		if(isRightAnswer)
		{
			this.setScore(question.getScore());
		}else {
			//判断得分策略
			this.setScore(getStrategyScore(question));
			this.setErrorCode(QuestionErrorCode.NOEQUAL);
		}
	
		this.setIsRight(isRightAnswer);
		this.setHasCalcScore(true);

		return this.isHasCalcScore();
	}
	private double getStrategyScore(MultSelectQuestion question) { 
		
		List<SelectItem> correntSelectItemList=new ArrayList<SelectItem>();//正确的个数
		List<SelectItem> wrongSelectItemList=new ArrayList<SelectItem>();//错误的个数
		
		for(SelectItem item : getSelectItemList()) {
			if(item.isPicked()) {
				correntSelectItemList.add(item);
			}else {
				wrongSelectItemList.add(item);
			}
		}
		
		long count=(wrongSelectItemList ==null || wrongSelectItemList.size() == 0 )? ( correntSelectItemList != null ? correntSelectItemList.size() : 0) : 0;//包含错误答案则不得分，获取正确的选项个数
		
		double score=question.getScore();
		
		//全选正确则获得所有分数
		Integer stra=0;
		Double strScore=0d;
		if(this.getExaminationReport()!=null) {
			ExaminationPaper paper=this.getExaminationReport().getExaminationPaper();
			if(paper!=null&&paper.getOpenStrategy()) {
				stra=paper.getScoreStrategy();
				strScore=paper.getStrategyScore();
			}else {
				stra=question.getScoreStrategy();
				strScore=question.getStrategyScore();
			}
		}
		if(stra==0) {
			return 0;
		}
		else if(stra==1) {
			//少选得分
			score=count*strScore;
		}else if(stra==2){
			//按比例得分
			score=question.getScore()*count/question.getSelectItemList().stream().filter(x->x.isPicked()).count();
		}
		return score;
	}
	@Override
	public void setAnswer(JSONObject temp) {
		// TODO Auto-generated method stub
		JSONArray items = new JSONArray();
		
		for(int i=0; i<getSelectItemList().size(); ++i)
		{
			items.add(getSelectItemList().get(i).getId());
		}
		temp.put("state", items);
		
		temp.put("score", this.getScore());
		
		 
		if(this.getIsRight() != null && !this.getIsRight())
		{
			temp.put("errormsg", LangHelper.getMessage( this.getErrorCode().toString()));
		}
		
		temp.put("isRight", this.getScore()>0?true:false);
		 
		temp.put("rightIndex", this.getStandardAnswer());
		
		temp.put("isPartRight",this.getQuestion().getScore()!= this.getScore());
		
		temp.put("partScore",this.getScore());
		
		temp.put("myscore", this.getScore());
	}
	@Override
	public void forceDelete() {
		
		this.getSelectItemList().clear();
	}
	
	public static List<SelectItem> createItemFromJSONData(JSONArray arry ,JSONObject questionObject) {
		List<SelectItem> items=new ArrayList<SelectItem>();
		
		List<String> ids = new ArrayList<String>();
		for(int i= 0;i<arry.size();i++) {
			JSONObject job=arry.getJSONObject(i);
			ids.add(job.getString("id"));
		}
		
		MultSelectQuestion question =new MultSelectQuestion();
		question.setJsonData(questionObject);
		
		for(SelectItem iterItem : question.getSelectItemList()) {

			if(ids.contains(iterItem.getId())) {

				items.add(iterItem.clone());		
				continue;
			}

		}
		
		return items;
	}
	
	
	
}
