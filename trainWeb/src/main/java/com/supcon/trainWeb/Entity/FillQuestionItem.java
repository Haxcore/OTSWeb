package com.supcon.trainWeb.Entity;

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
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Department;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

@Entity 
@Table
public class FillQuestionItem  implements Cloneable {

 
	@Override
	public int hashCode() {//注意，这里重写与否决定于结果
	   
		return getId().hashCode();
	}
 
 
	public void  parse(JSONObject obj)
	{
		 
		//this.setAnswerType(Integer.parseInt( obj.getString("type")));
		setAnswerNo(0);
		
		if( obj.getString("type").equals("1"))
		{
			setAnswer(obj.get("answer") != null ? obj.getString("answer") : "");
			if(!obj.getString("score").isEmpty()){
				setScore(Double.parseDouble( obj.getString("score")));
			}
			if(!obj.getString("no").isEmpty())
			{
				setAnswerNo(Double.parseDouble( obj.getString("no")));
			}
		}
		if(obj.getString("type").equals("2"))
		{
			setAnswer(obj.get("answer") != null ? obj.getString("answer") : "");

			if(!obj.getString("score").isEmpty()){
				setScore(Double.parseDouble( obj.getString("score")));
			}
			if(!obj.getString("no").isEmpty())
			{
				setAnswerNo(Double.parseDouble( obj.getString("no")));
			}

		}
		if(obj.getString("type").equals("3"))
		{
			setAnswer(obj.get("answer") != null ? obj.getString("answer") : "");

			if(!obj.getString("score").isEmpty()){
				setScore(Double.parseDouble( obj.getString("score")));
			}
			if(!obj.getString("no").isEmpty())
			{
				setAnswerNo(Double.parseDouble( obj.getString("no")));
			}

		}
		setItemtype(obj.getString("type"));
		
		if(obj.getString("defaultshow") != null && !obj.getString("defaultshow").isEmpty()){
			this.setDefaultshow(  obj.getString("defaultshow") );
		}
		else
		{
			this.setDefaultshow(  "" );
		}
		
		if(obj.getString("code") != null && !obj.getString("code").isEmpty()){
			this.setCode(  obj.getString("code") );
		}
		else
		{
			this.setCode(  "");
		}
		if(obj.getString("peranswer") != null && !obj.getString("peranswer").isEmpty()){
			this.setPerAnswer(  obj.getString("peranswer") );
		}
		else
		{
			this.setPerAnswer( "");
		}
	}
	
	public boolean  isRefOtherQuestion( )
	{
		if(this.getPerAnswer() != null && !this.getPerAnswer().isEmpty())
		{
			List<String> list =	CommonHelper.splitToArry(this.getPerAnswer(), ";");
			  
			 for(int i=0; i<list.size(); ++i)
			 {
				  
				 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
				 
				 if(codelist.size() == 1)
				 {
					 return true;
				 }
				 else
				 {
					 if(!codelist.get(0).equals("this"))
					 {
						 return true;
					 }
				 }
			 }
			 
			 
		}
		boolean isSimpleDefaultShow = false;
		JSONArray ary =	null;
		try
		{
			ary =	JSONArray.parseArray(this.defaultshow);
		}
		catch(Exception ep)
		{
			isSimpleDefaultShow = true;
		}
		
		if(!isSimpleDefaultShow)
		{
			
			if(ary  != null &&
				ary.size() > 0)
			{
				return true;
			}
		}
		
		boolean isSimple = false;
		
		
		
		
		
		try
		{  
		    ary =	JSONArray.parseArray(this.answer);
		}
		catch(Exception ep)
		{
			isSimple = true;
		}
		
		try{
			if(!isSimple && ary  != null )
			{

				for(int i=0; i<ary.size(); ++i)
				{
					String strRefCode = ary.getJSONObject(i).getString("refCode");
					String strRefValue = ary.getJSONObject(i).getString("refValue");
					String strValue = ary.getJSONObject(i).getString("value");

					if(!strRefCode.equals("this"))
					{
						return true;
					}
				}
			}
		}catch(Exception ep)
		{
			ep.printStackTrace();
 		}
		return false;
		
	}
	@Column(name="answerItemId")
	private String answerItemId;
	
	@Column(name="answerex" )
 @Lob
	private String answer;
	
	
	@Column(name="code")
	private String code;
	
	@Column(name="defaultshow")
	private String defaultshow;
	
	@Column(name="itemtype")
	private String itemtype;
	
	
	
	@Column 
	private String perAnswer ; //前置项，只有答对本题目，本题才计分， 格式为 题目编码，以;分隔
	@Column 
	private double score;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
	 
    @JoinColumn(name="FillQuestion",nullable=true)
	private FillQuestion owner;
	
 
	
	@Column
	private double  answerNo;
	
	
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false; 
		FillQuestionItem other = (FillQuestionItem) obj;
		 return	 (getId().equals(other.getId())); 
	}
	
	public FillQuestionItem()
	{
		setId(UUID.randomUUID().toString());
		 
	}
	
	public String getId() {
		return id;
	}


	public void setId(String id) {
		this.id = id;
	}

	 
	

	public String getAnswerItemId() {
		return answerItemId;
	}

	public void setAnswerItemId(String answerItemId) {
		this.answerItemId = answerItemId;
	}


	public String getAnswer() {
		return answer;
	}
	
	public boolean isComplexItem()
	{
		boolean isSimple = false;
		JSONArray ary =	null;
		try
		{  
		    ary =	JSONArray.parseArray(this.answer);
		}
		catch(Exception ep)
		{
			return false;
		}
		
		return ary !=null ? true : false;
	}
	public boolean isComplexDefaultShowItem()
	{
		boolean isSimple = false;
		JSONArray ary =	null;
		try
		{  
		    ary =	JSONArray.parseArray(this.getDefaultshow());
		}
		catch(Exception ep)
		{
			return false;
		}
		
		return true;
	}
	public  String calcStandardAnswer(ExaminationReport report,List<Answer> answerList, Session session, BaseDaoNoGenericsImp dao,FillQuestionAnswerItem item )
	{ 
		boolean isSimple = false;
		JSONArray ary =	null;
		String strOld = this.answer;
		try
		{  
			if(this.answer.contains("&quot;")  )
			{
				this.answer = this.answer.replace("&quot;", "\"");
			}
		    ary =	JSONArray.parseArray(this.answer);
		}
		catch(Exception ep)
		{
			this.answer = strOld;
			isSimple = true;
		}
		
		if(isSimple || ary == null)
		{
			return  this.answer ;
		 
		}
		else
		{
			return Answer.getStnadardAnswerForComplex(report,this.getOwner().getCode(), session, dao, answerList, this.answer);
			
			 
			 
		}
		 
	}
	public boolean isEqualAnswer( String value, FillQuestionAnswerItem item )
	{ 
	 
	 
			return JudgeAnswer(item.getStandardAnswer(), value );
		 
	}


	private boolean JudgeAnswer(String panswer, String value  ) {
		
		 if(value == null || panswer == null)
		 {
			 return false;
		 }
		
		if(this.getItemtype() != null && this.getItemtype().equals("3"))  //列表
		{
		 
			JSONArray temp = JSONArray.parseArray(value);
			List<String> answerList =	CommonHelper.splitToArry(panswer, ";");
		
			boolean isEqual = true;
			for(String iter : answerList)
			{
				boolean bfind=false;
				for(int i=0; i< temp.size(); ++i   )
				{
					if(iter.trim().equals(temp.getString(i).trim())) {
						bfind=true;
					}
				}
				
				if(!bfind)
				{ 	
					isEqual = false;	
				}
			}
			
			if(isEqual)
			{
			
				
				for(int i=0; i< temp.size(); ++i   )
				{
					boolean bfind=false;
					for(String iter : answerList)
					{
						if(iter.trim().equals(temp.getString(i).trim())) {
							
							bfind=true;
						}
					}
					if(!bfind)
					{ 	

						isEqual = false;	
					}
				}
			}
			return isEqual;
		}
		else
		{
			
			return  panswer.trim().equals(value.trim());
		}
	}

	public void setAnswer(String answer) {
		String strOld =  answer;
		try
		{  
			if( answer.contains("&quot;")  )
			{
				 answer =  answer.replace("&quot;", "\"");
			}
		    JSONArray.parseArray( answer);
		}
		catch(Exception ep)
		{
			 answer = strOld;
			 
		}
		
		
		this.answer = answer;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}


	public double getScore() {
		 
		return score;
	}

	public void setScore(double score) {
		this.score = score;
	}


 

 


	public double getAnswerNo() {
		return answerNo;
	}

	public void setAnswerNo(double answerNo) {
		this.answerNo = answerNo;
	}


	public String getItemtype() {
		return itemtype;
	}


	public void setItemtype(String itemtype) {
		this.itemtype = itemtype;
	}
	public String getDefaultshow() {
		return defaultshow;
	}


	public void setDefaultshow(String defaultshow) {
		this.defaultshow = defaultshow;
	}
	public String getCode() {
		return code;
	}


	public void setCode(String code) {
		this.code = code;
	}
	public String getPerAnswer() {
		return perAnswer;
	}


	public void setPerAnswer(String perAnswer) {
		this.perAnswer = perAnswer;
	}
	public FillQuestion getOwner() {
		return owner;
	}


	public void setOwner(FillQuestion owner) {
		this.owner = owner;
	}
	@Version
	private int version; 
	  
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private String id;
	
	public FillQuestionItem clone() throws CloneNotSupportedException {
		FillQuestionItem item =(FillQuestionItem) super.clone();
		
		return item;
	}


	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		
		JSONObject obj = new JSONObject();
		obj.put("answerItemId", answerItemId);
		obj.put("answer", answer);
		obj.put("code", code);
		obj.put("defaultshow", defaultshow);
		obj.put("itemtype", itemtype);
		obj.put("perAnswer", perAnswer);
		obj.put("score", score);
		obj.put("answerNo", answerNo);
		obj.put("id", id); 
		
		return obj;
	}

	public void getJsonData(JSONObject obj) {
		// TODO Auto-generated method stub
		
		answerItemId = obj.getString("answerItemId");
		answer = obj.getString("answer");
		code = obj.getString("code");
		defaultshow = obj.getString("defaultshow");
		itemtype = obj.getString("itemtype");
		perAnswer = obj.getString("perAnswer");
		score = obj.getDoubleValue("score");
		answerNo = obj.getDoubleValue("answerNo");
		id = obj.getString("id");
		
	 
	}
}
