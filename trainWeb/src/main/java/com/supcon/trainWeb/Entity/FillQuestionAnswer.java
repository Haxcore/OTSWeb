package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Entity 
@Table
public class FillQuestionAnswer extends Answer {
		
	public   FillQuestionAnswer()
	{
		this.setAnswerScoreChangeLogItemList(new ArrayList<AnswerScoreChangeLogItem>());
		setFillQuestionAnswerItemList(new ArrayList<FillQuestionAnswerItem> ());
	}
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="FillQuestionAnswer")
	@OrderColumn(name="FillQuestionAnswerIndex")  
	private List<FillQuestionAnswerItem> fillQuestionAnswerItemList;
	
	@Lob
	@Column(name="contentex" ) //大字段问题
	private String content;
	
	public int getQuestionNumber() {
		// TODO Auto-generated method stub
		return getFillQuestionAnswerItemList().size();
	}
	
	@Override
	public	void createAnswer(Session session, JSONObject obj,BaseDaoNoGenericsImp selectItemDao)
	{
		this.setIshiden(obj.getBoolean("canshow")==null?false:!obj.getBoolean("canshow"));
		
		JSONArray ary =	obj.getJSONArray("items");
	 
		content = obj.getString("content");
		
		
		
	
		if(ary == null)
		{
			return;
		}
		
	     boolean needSaveJSON=false;
		JSONArray arry=new JSONArray();
		for(int i=0; i<ary.size(); ++i)
		{ 
			//传入id为answerId
			FillQuestionItem  targetItem=selectItemDao.findById(session,ary.getJSONObject(i).getString("id"),FillQuestionItem.class);

			FillQuestionAnswerItem item = new FillQuestionAnswerItem();

			item.setAnswer(ary.getJSONObject(i).getString("value")); 
			if(ary.getJSONObject(i).getString("time") != null)
			{
				item.setAnswerTime(new  Timestamp(    ary.getJSONObject(i).getLong("time")   )    ); 
			}
			else
			{
				item.setAnswerTime(null);
			}
			
			if(targetItem != null) {
				selectItemDao.save( session,item);
				item.setOwner(this);
				item.setFillQuestionItem(targetItem); 
				

				getFillQuestionAnswerItemList().add(item) ;
			}else {
				needSaveJSON=true;
				item.setOwner(this);
				arry.add(item.getJsonData(ary.getJSONObject(i).getString("id")));

			}
		}
		if(needSaveJSON) {
			setRecordsJsonData(arry.toJSONString());

		}
		
		 
	//	obj.put("score", this.getScore());
		
	 
	}
	
	@Override
	public void updateScore( )  
	{
		double total = 0;
		for(int i=0; i<getFillQuestionAnswerItemList().size(); ++i)
		{
			FillQuestionAnswerItem item = getFillQuestionAnswerItemList().get(i);
			
			total +=  item.getScore();
		}
		
		this.setScore(total);
	}
	@Override
	public boolean calcScore(ExaminationReport report,  List<Answer> answerList,Session session, BaseDaoNoGenericsImp dao) throws Exception  
	{
		if(this.isIshiden())
		{
			this.setScore(0);
		}
		else
		{
			double total = 0;
			JSONArray arry=new JSONArray();
			for(int i=0; i<getFillQuestionAnswerItemList().size(); ++i)
			{
				FillQuestionAnswerItem item = getFillQuestionAnswerItemList().get(i);
				
				total += item.calcItemScore(report , answerList, session, dao);
			
				arry.add( 	item.getJsonData( item.getFillQuestionItem().getId()));
				
			}
			
			if(getRecordsJsonData() != null) {
			 
				this.setRecordsJsonData(arry.toJSONString());
			}
			this.setIsRight(total==this.getQuestion().getScore());
			
			this.setScore(total);
		}
		 return true;
	}

    public boolean hasChangeScore(String id)
    {
    	for(AnswerScoreChangeLogItem iter : this.getAnswerScoreChangeLogItemList())
    	{
    		if(iter.getAnswerItemid().equals(id)) {
    			return true;
    		}
    	}
    	return false;
    }

    public String getChangeScoreRemark(String id)
    {
    	
    	
    	for(int i =  this.getAnswerScoreChangeLogItemList().size()-1; i>=0; i-- )
    	{
    		if(getAnswerScoreChangeLogItemList().get(i).getAnswerItemid().equals(id)) {
    			return    			getAnswerScoreChangeLogItemList().get(i).getRemark();
    		}
    	}
    	return null;
    }

	@Override
	public void setAnswer(JSONObject temp) {
		// TODO Auto-generated method stub
		temp.put("content",content );
		
		JSONArray ary = new  JSONArray();
		
		String myanswer="";
		String answer="";
		
		double totoalScore=0d;
		
		JSONArray myanswerAry = new JSONArray();
		
		
		for(int i=0; i<getFillQuestionAnswerItemList().size(); ++i)
		{
			JSONObject myAnserItem = new JSONObject();
			
			JSONObject item = new JSONObject();
			
			myanswerAry.add(myAnserItem);
			
			myAnserItem.put("itemid",   this.getFillQuestionAnswerItemList().get(i).getId() );
			myAnserItem.put("answerid",   this.getId() );
			myAnserItem.put("_id",   this.getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getId());
			
			item.put("id", this.getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getId());
			totoalScore += getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getScore();
			
			myAnserItem.put("fullscore",   getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getScore() );
			myAnserItem.put("curscore",   getFillQuestionAnswerItemList().get(i).getScore()  == null?0:getFillQuestionAnswerItemList().get(i).getScore());
			myAnserItem.put("type",   getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getItemtype() );
			myAnserItem.put("code",   getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getCode());
			
			
			String strMyAnswer = this.getFillQuestionAnswerItemList().get(i).getAnswer();
			
			if(this.getFillQuestionAnswerItemList().get(i).getFillQuestionItem().getItemtype().equals("3") )
			{

				JSONArray valueary = JSONArray.parseArray(	this.getFillQuestionAnswerItemList().get(i).getAnswer());
			 
				String str = "";
				for(int j=0; j<valueary.size(); ++j)
				{
					if(str.isEmpty())
					{
						str = valueary.getString(j);
					}
					else
					{
						str = str +";"+ valueary.getString(j);
					}
				}
				strMyAnswer =  str ;
			}
			item.put("value",  strMyAnswer);
			
			myAnserItem.put("myanswer", strMyAnswer );
			
			boolean haschange = this.hasChangeScore(this.getFillQuestionAnswerItemList().get(i).getId());
			myAnserItem.put("haschange", haschange );
			
			if(haschange)
			{
				myAnserItem.put("remark", this.getChangeScoreRemark(this.getFillQuestionAnswerItemList().get(i).getId()) );
			}
			
			if(this.getFillQuestionAnswerItemList().get(i).isRight()  
					|| haschange)
			{
			 
			    myanswer +=  "<span>"+ strMyAnswer+ " </span>";
			}
			else
			{
				String strErrorcode = "";
				if(this.getFillQuestionAnswerItemList().get(i).getErrorCode() == 1)
				{
					
					strErrorcode=""+LangHelper.getMessage("auto_1689")+"";
				}
				if(this.getFillQuestionAnswerItemList().get(i).getErrorCode() == 2)
				{
					
					strErrorcode=""+LangHelper.getMessage("auto_1690")+"";
				}
				if(this.getFillQuestionAnswerItemList().get(i).getErrorCode() == 3 || getFillQuestionAnswerItemList().get(i).getScore() == null)
				{
					
					strErrorcode=""+LangHelper.getMessage("auto_1691")+"";
				}
				myAnserItem.put("error", strErrorcode );
				
				myanswer +=  "<span style=\'color:red\' >"+ strMyAnswer + strErrorcode + " </span>";
			}
			if(this.getFillQuestionAnswerItemList().get(i).getStandardAnswer()  != null)
			{ 
				String strStandardAnswer =  this.getFillQuestionAnswerItemList().get(i).getStandardAnswer();
				
				myAnserItem.put("standardAnswer", strStandardAnswer );
				
				answer += strStandardAnswer +" ";
			}
			ary.add(item);
		}
		
		 
		//this.setScore(calcScore());
	 
	    temp.put("myscore", this.getScore());
	
	    
		temp.put("answer", ary);
		
	 
		temp.put("canshow",!this.isIshiden());
		
		temp.put("myanswer",myanswer);
		temp.put("myanswerAry",myanswerAry);
		temp.put("standanswer",answer);
		temp.put("isRight",this.getScore()>0?true:false);
		temp.put("isPartRight",this.getScore() != totoalScore);//判断当前问答题的总分是否等于得分
		
		
	}

	public List<FillQuestionAnswerItem> getFillQuestionAnswerItemList() {

		if(getRecordsJsonData() != null) {
			return FillQuestionAnswer.createItemFromJSONData(JSON.parseArray(getRecordsJsonData()), this.getQuestion().getJsonData(),this);
		}
		return fillQuestionAnswerItemList;
		
	}

	public void setFillQuestionAnswerItemList(List<FillQuestionAnswerItem> fillQuestionAnswerItemList) {
		this.fillQuestionAnswerItemList = fillQuestionAnswerItemList;
	}
	@Override
	public void forceDelete() {
		
		super.forceDelete();
		
		for (FillQuestionAnswerItem item : getFillQuestionAnswerItemList()) {
			
			item.setFillQuestionItem(null);
			item.setOwner(null);
			
		}
		
	}

	public static  List<FillQuestionAnswerItem> createItemFromJSONData(JSONArray arry, JSONObject fillQuestionData,FillQuestionAnswer answer){
		List<FillQuestionAnswerItem> items =new ArrayList<FillQuestionAnswerItem>();
	    Map<String,JSONObject> idsMap = new HashMap<String,JSONObject>();
		for(int i= 0;i<arry.size();i++) {
			JSONObject job=arry.getJSONObject(i);
 			idsMap.put(job.getString("fillQuestionItemId"), job);
		}
		
		FillQuestion question = new FillQuestion();
		question.setJsonData(fillQuestionData);
		
		for(FillQuestionItem iterItem : question.getFillQuestionItemList()) {
			if(idsMap.containsKey(iterItem.getId())) {

				FillQuestionAnswerItem  item = FillQuestionAnswerItem.setJSONData(idsMap.get(iterItem.getId()));
				item.setOwner(answer);
				item.setFillQuestionItem(iterItem);
				iterItem.setAnswerItemId(item.getId());

				items.add(item);		
				continue;
			}
		}
		return items;
	}


	
}
