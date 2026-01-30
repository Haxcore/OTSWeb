package com.supcon.trainWeb.Entity;

 
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Entity 
@Table
public class FillQuestionAnswerItem implements Cloneable{
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
 
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		FillQuestionAnswerItem other = (FillQuestionAnswerItem) obj;
		 return	 (getId().equals(other.getId())); 
	}
	public String getId() {
		return id;
	}
	
	@ManyToOne(fetch = FetchType.LAZY)
	 
    @JoinColumn(name="FillQuestionAnswer",nullable=true)
	private FillQuestionAnswer owner;
	
	 @Column
	private Double score;

	public double calcItemScore(ExaminationReport report, List<Answer> answerList, Session session, BaseDaoNoGenericsImp dao 
			 ) throws Exception {
		
		this.setScore( 0.0);
		double total = 0;
		FillQuestionAnswerItem item = this;
		//标准答案赋值
		item.setStandardAnswer(	item.getFillQuestionItem().calcStandardAnswer(report,answerList,   session, dao, item));
		//是否设置前置项
		if(item.getFillQuestionItem().getPerAnswer() != null &&
				!item.getFillQuestionItem().getPerAnswer().isEmpty()
				)
		{
			if(! this.getOwner().isPerAnswerRight(report,answerList,    item.getFillQuestionItem().getPerAnswer(), session,   dao))
			{
				item.setErrorCode(2);
				item.setRight(false);
			 
				
				
				return 0;
			}
		}
			
		
		if(item.getFillQuestionItem().isEqualAnswer(   item.getAnswer() ,item ))
		{
			
			boolean isRightNo = true;
			if(item.getFillQuestionItem().getAnswerNo( ) != 0  )
			{
				//if(   item.getAnswerTime() != null)
				{
					for(int j=0; j<this.getOwner().getFillQuestionAnswerItemList().size(); ++j)
					{
						if(this.getOwner().getFillQuestionAnswerItemList().get(j).getFillQuestionItem().getId().equals(item.getFillQuestionItem().getId()))
						{
							continue;
						}
						if(this.getOwner().getFillQuestionAnswerItemList().get(j).getFillQuestionItem().getAnswerNo() == 0 )
						{
							continue;	
						}
						if(this.getOwner().getFillQuestionAnswerItemList().get(j).getFillQuestionItem().getAnswerNo() < item.getFillQuestionItem().getAnswerNo())
						{
							
							if(this.getOwner().getFillQuestionAnswerItemList().get(j).getAnswerTime() == null)
							{
								this.getOwner().getFillQuestionAnswerItemList().get(j).setAnswerTime(CommonHelper.PaserToTimestammp("1900-01-01", "yyyy-MM-dd"));
							}
							if( 
									this.getOwner().getFillQuestionAnswerItemList().get(j).getAnswerTime().compareTo( item.getAnswerTime()) > 0)
							{
								isRightNo = false;
								break;
							}
							
						 
						}
					}
				}
				//else
				{
					//isRightNo = false;
				}
			}
			 
			if(isRightNo)
			{
				total= item.getFillQuestionItem().getScore();
				item.setRight(true);
				this.setScore( total);
				
			}
			else
			{
				item.setErrorCode(1);
			}
		}
		else
		{
			item.setErrorCode(3);
		}
		return total;
	}
	
	public void setId(String id) {
		this.id = id;
	}
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	@Version
	private int version; 
	  
	@Column
	private Timestamp answerTime;
	public FillQuestionAnswerItem()
	{
		setId(UUID.randomUUID().toString());
	 
	this.isRight=false;
	}
	
 
	public FillQuestionItem getFillQuestionItem() {
		return fillQuestionItem;
	}


	public void setFillQuestionItem(FillQuestionItem fillQuestionItem) {
		this.fillQuestionItem = fillQuestionItem;
	}

	public String getAnswer() {
		return answer;
	}


	public void setAnswer(String answer) {
		this.answer = answer;
	}

	public Timestamp getAnswerTime() {
		return answerTime;
	}


	public void setAnswerTime(Timestamp answerTime) {
		this.answerTime = answerTime;
	}

	public boolean isRight() {
		return isRight;
	}


	public void setRight(boolean isRight) {
		this.isRight = isRight;
	}

	public int getErrorCode() {
		return errorCode;
	}


	public void setErrorCode(int errorCode) {
		this.errorCode = errorCode;
	}

	@ManyToOne(  fetch = FetchType.LAZY)
    @JoinColumn(name="fillQuestionItem")
	private FillQuestionItem fillQuestionItem;
	
	@Column 
	private String standardAnswer;//标准答案

	@Column(name="answerex")   //大字段问题
	@Lob
	private String answer;

	@Column 
	private boolean isRight;
	
	@Column 
	private int errorCode; // 2:值错误  1: 顺号错误
	
	public String getAnswerTextForRef() {
		// TODO Auto-generated method stub
		return answer;
	}


	public String getStandardAnswer() {
		
 
		return standardAnswer;
	}


	public void setStandardAnswer(String standardAnswer) {
		this.standardAnswer = standardAnswer;
	}


	public FillQuestionAnswer getOwner() {
		return owner;
	}


	public void setOwner(FillQuestionAnswer owner) {
		this.owner = owner;
	}


	public Double getScore() {
		return score;
	}


	public void setScore(Double score) {
		this.score = score;
	}
	
	public JSONObject getJsonData(String fillQuestionItemId) {
		JSONObject ret =   new JSONObject();
		ret.put("fillQuestionItemId", fillQuestionItemId);
		
		ret.put("id", this.getId());
		ret.put("score", this.getScore());
		ret.put("answerTime", this.getAnswerTime());
		ret.put("standardAnswer", this.getStandardAnswer());
		ret.put("answer", this.getAnswer());
		ret.put("isRight", this.isRight());
		ret.put("errorCode", this.getErrorCode());	

		return ret;
	}
	
	public static FillQuestionAnswerItem setJSONData(JSONObject obj){
		FillQuestionAnswerItem item=new FillQuestionAnswerItem();
		item.setId(obj.getString("id"));
		item.setScore(obj.get("score") != null ? obj.getDouble("score") : null);
		item.setAnswerTime(obj.get("answerTime") != null ? obj.getTimestamp("answerTime") : null);
		item.setStandardAnswer(obj.get("standardAnswer") != null ? obj.getString("standardAnswer"):null);
		item.setAnswer(obj.get("answer") != null ?  obj.getString("answer") : null);
		item.setRight(obj.get("isRight") != null ? obj.getBoolean("isRight") : null);
		item.setErrorCode(obj.get("errorCode") != null ? obj.getInteger("errorCode") : null);
		
		return item;
		
	}
	
	
	
	
}
