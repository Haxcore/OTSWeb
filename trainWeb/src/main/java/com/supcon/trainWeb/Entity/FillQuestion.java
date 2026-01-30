package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;
import org.hibernate.cache.spi.support.AbstractReadWriteAccess.Item;
import org.hibernate.mapping.Array;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;

 

@Entity 
@Table
public class FillQuestion extends Question{
	public FillQuestion()
	{
		FillQuestionItemList = new ArrayList<FillQuestionItem>();
		setShowRefItemList(new ArrayList<ShowRefItem>());
		
		this.setShowRefCode("");
		this.setShowRefValue("");
	}
	
	@Override
	public boolean isrefForHiden() {
		// TODO Auto-generated method stub
		
		if(!this.getShowRefCode().isEmpty() || !this.getShowRefValue().isEmpty()  )
		{
			return true;
		}
		if(this.getShowRefItemList().size() > 0)
		{ 
			return true;
		}
		return false;
	}
	
	@Override
	public String getTypeText()
	{
		return  ""+LangHelper.getMessage("4000_35")+"" ;
	}
	@Override
	public String getQuestionType() {
		return	Question_Enum.FillQuestion.toString();
		 
	}
	@Column
	private String showRefValue;
	
	@Column
	private String showRefCode;
	
	 
	
	public List<FillQuestionItem> getFillQuestionItemList() {
		return FillQuestionItemList;
	}
	public void setFillQuestionItemList(List<FillQuestionItem> fillQuestionItemList) {
		FillQuestionItemList = fillQuestionItemList;
	}

	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="FillQuestion")
	@OrderColumn(name="FillQuestionIndex")
	private List<FillQuestionItem> FillQuestionItemList;
	
	
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="FillQuestion")
	@OrderColumn(name="FillQuestionIndex")
	private List<ShowRefItem> ShowRefItemList;
	
	
	
	@Override
	public String checkRefLoop(BaseDaoNoGenericsImp dao,String childCode, List<Question> oQuestionList, String strError, String strPath,  Set<String> routeSet) {
		// TODO Auto-generated method stub
		 
	 
		
		for(int tt=0; tt<this.getFillQuestionItemList().size(); ++tt)
		{
		 
			
			if(this.getFillQuestionItemList().get(tt).getCode().equals(childCode))
			{
				FillQuestionItem fillQuestionItem = this.getFillQuestionItemList().get(tt);
				
				if(routeSet.contains(this.getCode()+"."+childCode))
				{
					
					
					if(strError.indexOf(""+LangHelper.getMessage("auto_1688")+"" + strPath) < 0)
					{
						strError += ("<p>"+LangHelper.getMessage("auto_1688")+"" + strPath+"</p>");	
					}
					return strError;
				}
				
				 routeSet.add(  this.getCode()+"."+childCode );
				 strPath += ("-> " +  this.getCode()+"."+childCode);
				 
			 	 
				 
				 if(fillQuestionItem.getPerAnswer() != null && !fillQuestionItem.getPerAnswer().isEmpty())
				 {
					 
					List<String> oList = CommonHelper.splitToArry(fillQuestionItem.getPerAnswer(), ";");
					
					
					for(String iter : oList)
					{
						iter = iter.trim();
						
						List<String> codeList = CommonHelper.splitToArry(iter, "."); 
						
						if(codeList.get(0).equals("this"))
						{
							codeList.set(0, fillQuestionItem.getOwner().getCode());
						}
						
						
						for(Question Qiter : oQuestionList) 
						{
							if(Qiter.getCode().equals(codeList.get(0))) {
								Set<String> tempSet = CommonHelper.copySet(routeSet);
								  strError= 	Qiter.checkRefLoop(dao,codeList.size()>1? codeList.get(1):"",   oQuestionList, strError, strPath, tempSet);
								
								 
							}
						}
							 
					 
						
					}
				 }
				  
				 
				 if(fillQuestionItem.isComplexItem())
				 {
						JSONArray ary = JSONArray.parseArray( fillQuestionItem.getAnswer() );
						
						for(int kk=0; kk<ary.size(); ++kk)
						{
							String strRefCode = ary.getJSONObject(kk).getString("refCode");
							
							if(strRefCode.equals("Exam.Condition"))
							{
								continue;
							}
							
							List<String> templist =	CommonHelper.splitToArry(strRefCode, ".");
						
							if(templist.get(0).equals("this"))
							{
								templist.set(0, fillQuestionItem.getOwner().getCode());
							}
							
							 for(int j=0; j<oQuestionList.size(); ++j)
							 {
							 
								 if(oQuestionList.get(j).getCode().equals(templist.get(0)) )
								 {
									 Set<String> tempSet = CommonHelper.copySet(routeSet);
									   strError  = oQuestionList.get(j).checkRefLoop(dao, templist.size()>1? templist.get(1):"" , oQuestionList, strError, strPath, tempSet);
									 
								 }
							 }
									 
								 
						}
						
						
				 }
				 
				 
			}
		}
		
		
		 
		 
		 
		 return strError;
		 
		 
		
		
	}
	 
	
	@Override
	public double getScore() {

		double total = 0;
		for(int i=0; i<FillQuestionItemList.size(); ++i)
		{
			 
			total += FillQuestionItemList.get(i).getScore();
		}
		return total;
	}
	
	@Override
	public void setJsonData(JSONObject obj) {
		super.setJsonData(obj);
		
		this.setShowRefCode(obj.getString("showRefCode"));
		this.setShowRefValue(obj.getString("showRefValue"));
	
		this.setHasRefOtherQuestion(obj.getBooleanValue("hasRefOtherQuestion"));
		
		JSONArray ary = obj.getJSONArray("refShowList");
		
		this.setScore(obj.getDoubleValue("score"));
		
		for(int i=0; i<ary.size(); ++i)
		{
			ShowRefItem item = new ShowRefItem();
			
			JSONObject temp =  ary.getJSONObject(i)  ;
			item.setShowRefCode(temp.getString("showRefCode")  );
			item.setShowRefValue(temp.getString("showRefValue")  );
			
			this.getShowRefItemList().add(item);
			
		}
		
 		JSONArray fillItemJSONArray = obj.get("fillItemJSONStr") != null ? obj.getJSONArray("fillItemJSONStr") : new JSONArray();
		
		for(int index=0; index< fillItemJSONArray.size(); ++index)	{

			//根据答案项类型，构造各个答案项的json
			JSONObject questionObj= fillItemJSONArray.getJSONObject(index);
			
			FillQuestionItem item =new FillQuestionItem();
			
			item.getJsonData(questionObj);
			 
			item.setOwner(this);
			
			this.getFillQuestionItemList().add(item);
		}
		
		
	}
	
	
	@Override
	public JSONObject getJsonData() {
		// TODO Auto-generated method stub
		JSONObject ret =       super.getJsonData();
		 
		ret.put("showRefValue", this.getShowRefValue());
		ret.put("showRefCode", this.getShowRefCode());
 
		ret.put("state", "");
		ret.put("score", this.getScore());
		JSONArray ary = new JSONArray();
		
		for(int i=0; i<this.getShowRefItemList().size(); ++i)
		{
			JSONObject item = new JSONObject();
			item.put("showRefCode", this.getShowRefItemList().get(i).getShowRefCode());
			item.put("showRefValue", this.getShowRefItemList().get(i).getShowRefValue() );
				
			ary.add(item);
		}
		ret.put("refShowList", ary);
		String anwstr="";
		
		JSONArray questionHTMLJSONArray =CommonHelper.getJsonArrFromHTML(this.getTitle());//获取答案项标签
		for(int ii=0;ii<questionHTMLJSONArray.size() ;ii++){//遍历答案标签
			JSONObject answerObject=questionHTMLJSONArray.getJSONObject(ii);//获取一次获取每个答案项
 			anwstr += answerObject.getString("answer")+";"; //获取答案
		}
		ret.put("anwstr", anwstr);
		
		JSONArray  fillItemJSONArray= new JSONArray();
		
		
		for(int i=0; i<this.getFillQuestionItemList().size(); ++i)
		{
			fillItemJSONArray.add(this.getFillQuestionItemList().get(i).getJsonData());
			
		}
		ret.put("fillItemJSONStr", fillItemJSONArray);
		ret.put("hasRefOtherQuestion", this.getHasRefOtherQuestion());
		return ret;
	}

	public void parser(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)
 {
	 parser(request, baseDaoNoGenerics, null);
		 
 }
	
	public void parser(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	 {
		 super.update(request, baseDaoNoGenerics, session);
		 JSONObject questionJson = JSONObject.parseObject(request.getParameter("data"));
		  setTitle(questionJson.getString("title")); 
			 setQuestionDesc(questionJson.getString("questiondesc")); 
			
			 //setAnalyze(questionJson.getString("analyze"));
			
			 setDifficult( Difficult.values()[  (questionJson.getInteger("difficult"))  ]);
			
			setShowRefCode(questionJson.getString("showRefCode"));
			setShowRefValue(questionJson.getString("showRefValue"));
			
			if(request.getParameter("from") == null ||  !request.getParameter("from").equals("fromImport") ){
				super.forceDelete(session, baseDaoNoGenerics);
			}
			for(int i=0; i<this.getShowRefItemList().size(); ++i)
			{
				if (session != null) {
					baseDaoNoGenerics.delete(session, this.getShowRefItemList().get(i));
				} else {
					baseDaoNoGenerics.delete(this.getShowRefItemList().get(i));
				}
			}
			
			this.getShowRefItemList().clear();
			
			/*JSONArray refShowList =  questionJson.getJSONArray("refShowList");*/
			String refShowListStr=questionJson.getString("refShowList");
			JSONArray refShowList= refShowListStr !=null && !refShowListStr.isEmpty()  ?JSONArray.parseArray(refShowListStr):new JSONArray();
			
			for (int i = 0; i < refShowList.size(); ++i) { //新建填空项
				ShowRefItem item = new ShowRefItem();
				item.setShowRefCode(refShowList.getJSONObject(i).getString("showRefCode"));
				item.setShowRefValue(refShowList.getJSONObject(i).getString("showRefValue"));
				if (session != null) {
					baseDaoNoGenerics.save(session, item);
				} else {
					baseDaoNoGenerics.save(item);
				}
				this.getShowRefItemList().add(item);
			}
			
			
			JSONArray dyItems = questionJson.getJSONArray("answer");

			setHasRefOtherQuestion(false);
			this.setScore(0);
			
			for (int i = 0; i < dyItems.size(); ++i) { //新建填空项
				
		
				JSONObject obj = dyItems.getJSONObject(i); 
				FillQuestionItem oItem =  session != null ? baseDaoNoGenerics.findById(session, obj.getString("id"), FillQuestionItem.class) : baseDaoNoGenerics.findById(obj.getString("id"), FillQuestionItem.class);
				
				boolean bNew = false;
				if(oItem == null)
				{
					bNew=true;
					oItem = new FillQuestionItem();
					oItem.setId(obj.getString("id"));
				}
				 
				 
				oItem.setAnswerItemId(obj.getString("id")); 
				oItem.parse(obj);
				
				 if(oItem.isRefOtherQuestion())
				 {
					 setHasRefOtherQuestion(true);
				 }
					
				if(bNew)
				{
					if (session != null) {
						baseDaoNoGenerics.save(session, oItem);
					} else {
						baseDaoNoGenerics.save(oItem);
					}
					getFillQuestionItemList().add(oItem);
					oItem.setOwner(this);
				}
				else
				{
					if (session != null) {
						baseDaoNoGenerics.update(session, oItem);
					} else {
						baseDaoNoGenerics.update(oItem);
					}
				}
				 
			}
			
			if(  this.getShowRefItemList().size() > 0 ||  (this.getShowRefCode() != null &&   !this.getShowRefCode().isEmpty( ) )||  
					(this.getShowRefValue() != null && !this.getShowRefValue().isEmpty()))
			{
				 setHasRefOtherQuestion(true);
			}
			
			for (int i = 0; i < this.getFillQuestionItemList().size();) {
				boolean bret = false;
				for (int j = 0; j < dyItems.size(); ++j) {
					JSONObject obj = dyItems.getJSONObject(j);
					if (this.getFillQuestionItemList().get(i).getId().equals(obj.getString("id"))) {
						bret = true;
						break;
					}
				}
				if (!bret) {
					if (session != null) {
						baseDaoNoGenerics.delete(session, this.getFillQuestionItemList().get(i));
					} else {
						baseDaoNoGenerics.delete(this.getFillQuestionItemList().get(i));
					}
					this.getFillQuestionItemList().remove(i);

				} else {
					++i;
				}
			}
			
			for (int i = 0; i < this.getFillQuestionItemList().size();	 i++) {
			 this.setScore(	this.getFillQuestionItemList().get(i).getScore() + this.getScore());
		
			}
			 
	 }
	
	@Override
	public void update(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics)  
	{
		
		
		 
		  
		
		
		this.parser(request, baseDaoNoGenerics);
		baseDaoNoGenerics.update(this);
		 
		 
		 
	}
	
	
	@Override
	public  Question cloneQuestion(Session session,BaseDaoNoGenerics dao,Boolean needSave) throws Exception {
		
		FillQuestion fillQuestion=(FillQuestion)CommonHelper.CloneObject(this);
		fillQuestion.clearclonedata();
		fillQuestion.setPracticesSet(new HashSet<>());

		fillQuestion.setId(UUID.randomUUID().toString());
		
		fillQuestion.setFillQuestionItemList(new ArrayList<FillQuestionItem>());
		
		fillQuestion.setCloneSourceId(this.getId());
		
		fillQuestion.setTags(new ArrayList<>());
		
		for (DataDictionaryItem item : this.getTags()) {
			
			fillQuestion.getTags().add(item);
			
		}
		if(needSave) {
			dao.save(session,fillQuestion);
		}
		
		//for (FillQuestionItem fillQuestionItem : this.FillQuestionItemList) {
		
		String strTitle = this.getTitle();
		
		fillQuestion.setShowRefItemList(new ArrayList<ShowRefItem>());
		
		for(int i=0; i<this.getShowRefItemList().size(); ++i)
		{
			ShowRefItem item = new ShowRefItem();
			item.setShowRefValue(this.getShowRefItemList().get(i).getShowRefValue());
			item.setShowRefCode(this.getShowRefItemList().get(i).getShowRefCode() );
			fillQuestion.getShowRefItemList().add(item);
		}
		for(int i =0 ;i < this.getFillQuestionItemList().size(); ++i)
		{
			FillQuestionItem fillQuestionItem = this.getFillQuestionItemList().get(i);
			FillQuestionItem fItem=(FillQuestionItem)CommonHelper.CloneObject(fillQuestionItem);
			
			String id = fItem.getId();
			String newId= UUID.randomUUID().toString(); 
			
			fItem.setId(newId);
			fItem.setAnswerItemId(newId);
			
			//采用缓存的方法fillQuestionItem中没有记录answerid导致空指针异常
			//if(fillQuestionItem.getAnswerItemId() != null) {
				strTitle =strTitle.replace(fillQuestionItem.getAnswerItemId(), newId);
			
			
		 	fillQuestion.getFillQuestionItemList().add(fItem);
			fItem.setOwner(fillQuestion);
			
			if(needSave) {
				dao.save(session,fItem);
			}
		}
		fillQuestion.setTitle(	strTitle);
		
		return fillQuestion;
	}
	@Override
	public void save(HttpServletRequest request,BaseDaoNoGenerics  baseDaoNoGenerics, Session session)
	{
		super.save(request, baseDaoNoGenerics, session);
	}

	public String getShowRefValue() {
		if(showRefValue == null)
		{
			return "";
		}
		return showRefValue;
	}

	public void setShowRefValue(String showRefValue) {
		this.showRefValue = showRefValue;
	}

	public String getShowRefCode() {
		if(showRefCode == null)
		{
			return "";
		}
		return showRefCode;
	}

	public void setShowRefCode(String showRefCode) {
		
		this.showRefCode = showRefCode;
	}

	public List<ShowRefItem> getShowRefItemList() {
		return ShowRefItemList;
	}

	public void setShowRefItemList(List<ShowRefItem> showRefItemList) {
		ShowRefItemList = showRefItemList;
	}
	
	//返回值ShowRefItemList的json字符串
	public String getShowRefItemListJSONStr() {
		String str="";
		if(ShowRefItemList !=null && ShowRefItemList.size() >0){
			str="[";
			for(ShowRefItem item :ShowRefItemList){
				if(!str.equals("[")){
					str +=",{";
				}else{
					str +="{";
				}
				str+="\"showRefCode\":\""+item.getShowRefCode()+"\",\"showRefValue\":\""+item.getShowRefValue()+"\"";
				str+="}";
				
			}
			str +="]";
		}
		
		return str;
	}

}
