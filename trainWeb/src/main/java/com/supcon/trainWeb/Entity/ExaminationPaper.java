package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.Difficult;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import org.hibernate.Session;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Entity
public class ExaminationPaper implements Cloneable{

	public ExaminationPaper() {
		super();
		this.id=UUID.randomUUID().toString();
//		this.name = examination.getName();
		this.name="preExercise";
		taskEnum=Task_Enum.EXERCISE;
		questions=new ArrayList<Question>();
		examinationPaperSettingNodes=new ArrayList<>();
		templateFlag=false;
		handleHiddenName=false;
 	}
	@ManyToOne
	@JoinColumn(name="createrId")
	private Employee creater;//试卷创建人
	
	public Employee getCreater() {
		return creater;
	}
	public void setCreater(Employee creater) {
		this.creater = creater;
	}
	
	/**
	 * 开启全局得分策略
	 */
	private Boolean openStrategy;
	
	public Boolean getOpenStrategy() {
		return openStrategy!=null?openStrategy:false;
	}
	public void setOpenStrategy(Boolean openStrategy) {
		this.openStrategy = openStrategy;
	}
	/**
	 * 多选题得分策略 0：全选得分 1：少选得分（ 不超过最大分值） 2：少选按比例得分（例如正确答案为A、B、C，总分为3只选了C个则得分为1分）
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
	
	@Column(nullable = true)
	private Boolean templateFlag;//是否为试卷库标志位
	
	public Boolean getTemplateFlag() {
		return templateFlag;
	}

	public void setTemplateFlag(Boolean templateFlag) {
		this.templateFlag = templateFlag;
	}
	@ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="typeid")
	private CommTree paperCommType;//试卷类型
	
	public CommTree getPaperCommType() {
		return paperCommType;
	}

	public void setPaperCommType(CommTree paperCommType) {
		this.paperCommType = paperCommType;
	}
	
	/*
	 * canCovered：
	 * null :重复的编码给出提示。
	 * 1：重复的编码覆盖。return 0
	 * 0：重复的编码不覆盖。return 0
	 * */
	public int addQuestionForQuestionList(Question question, Boolean canCovered, BaseDaoNoGenericsImp dao)
	{
		for(Question iter : this.getQuestions() )
		{
			if(iter.getCode().equals(question.getCode()))
			{
				if(canCovered == null) {
					return 1;
				}else if(canCovered) {//覆盖
					iter.forceDelete(null,dao);
					this.getQuestions().remove(iter);
					dao.delete(iter);
					break;
				}else{//不覆盖
					return 0;
				}
			}
		}
		this.getQuestions().add(question);
		return 0;
	}
	
	public void getFrom(JSONObject dyTemp)
	{ 
		if( getCourse() != null)
		{
			if( getCourse().getOwnerTrainClass() == null)
			{ 
				 
				dyTemp.put("from", ""+LangHelper.getMessage("4000_30")+"");
				dyTemp.put("fromName", getCourse().getName() != null ? getCourse().getName() : "");
				dyTemp.put("version", getCourse().getVessionTag());
				dyTemp.put("code", getCourse().getCode() != null ? getCourse().getCode() : "");
			}
			else
			{
				 
				dyTemp.put("from", ""+LangHelper.getMessage("3000_78")+"");
				dyTemp.put("fromName", getCourse().getOwnerTrainClass().getName() != null ? getCourse().getOwnerTrainClass().getName() : "");
				dyTemp.put("code", getCourse().getOwnerTrainClass().getCode() != null ? getCourse().getOwnerTrainClass().getCode() : "");
				
			}
		}
		else if( getExamination() != null)
		{
			if( getExamination().getOwnerTrainClass() == null)
			{
				 
				dyTemp.put("from", ""+LangHelper.getMessage("z_0009")+"");
				dyTemp.put("fromName", getExamination().getName() != null ? getExamination().getName() : "");
				dyTemp.put("version", getExamination().getVessionTag());
				dyTemp.put("code", getExamination().getCode() != null ? getExamination().getCode() : "");
			}
			else
			{
				dyTemp.put("from", ""+LangHelper.getMessage("3000_78")+"");
				 
				dyTemp.put("fromName", getExamination().getOwnerTrainClass().getName() != null ? getExamination().getOwnerTrainClass().getName() : "");
				dyTemp.put("code", getExamination().getOwnerTrainClass().getCode() != null ? getExamination().getOwnerTrainClass().getCode() : "");
			}
			
		}
		if (getCompProcess() != null) {
			dyTemp.put("from", LangHelper.getMessage("x_0158"));
			dyTemp.put("fromName", getCompProcess().getName() != null ? getCompProcess().getName() : "");
//			dyTemp.put("version", getCompProcess().getVessionTag());
			dyTemp.put("code", getCompProcess().getCode() != null ? getCompProcess().getCode() : "");
		}
	}
	
	public String checkPaper(  BaseDaoNoGenericsImp dao)
	{
		//试卷正确性
		String strError="";
		if(this.getTaskEnum() == Task_Enum.FIXED)
		{
			strError = checkPerAnswer(dao, strError);
			strError = checkRefQuestion(dao, strError);
			strError = checkRefLoopQuestion(dao, strError);
			strError = checkRefDefaultShowQuestion(dao, strError);
			strError = checkRefHideQuestion(dao, strError);
			
		}
		
		return strError;
		
	}
	private String checkRefHideQuestion(BaseDaoNoGenericsImp dao, String strError) {
		for(Question question  : this.getQuestions() ) {
			
			if( question.getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
			 
			{
				FillQuestion fillQuestion = dao.findById(question.getId(),  FillQuestion.class );
				for(int k=0; k<fillQuestion.getFillQuestionItemList().size(); ++k)
				{
					
					 
					
					if(fillQuestion.getShowRefCode() == null || fillQuestion.getShowRefCode().isEmpty()||
						fillQuestion.getShowRefItemList().size() == 0
							)
					{
						
						continue;
					}
					
				 	
					
					 
					for(int t=0; t<fillQuestion.getShowRefItemList().size(); ++t)
					{
						
				 
					 
						String strRefCode = fillQuestion.getShowRefItemList().get(t).getShowRefCode(); 
						
						List<String> list =	CommonHelper.splitToArry(strRefCode, ".");
					 	 
						if(list.size() > 1)
						{
							strRefCode = list.get(0);
						}
						 
					 
						 boolean bfind = false;
						 for(int j=0; j<this.getQuestions().size(); ++j)
						 {
							 if(this.getQuestions().get(j).getId().equals(question.getId()))
							 {
								 continue;
							 }
							 if(getQuestions().get(j).getCode().equals(strRefCode) )
							 {
							  
								  bfind = true;
								 
							 }
						 }
						 
						 if(!bfind) {
							 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),strRefCode );
						 }
							 
					}
					 
					 
				}
			}
		}
		return strError;
	}
	
	private String checkRefDefaultShowQuestion(BaseDaoNoGenericsImp dao, String strError) {
		for(Question question  : this.getQuestions() ) {
			
			if( question.getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
			 
			{
				FillQuestion fillQuestion = dao.findById(question.getId(),  FillQuestion.class );
				for(int k=0; k<fillQuestion.getFillQuestionItemList().size(); ++k)
				{
					
					if(!fillQuestion.getFillQuestionItemList().get(k).isComplexDefaultShowItem()  )
					{
						continue;
					}
					
					if(fillQuestion.getFillQuestionItemList().get(k).getDefaultshow().isEmpty())
					{
						
						continue;
					}
					
					JSONArray ary = JSONArray.parseArray(fillQuestion.getFillQuestionItemList().get(k).getDefaultshow());
					
					
					for(int kk=0; kk < ary.size(); ++kk)
					{
						String strRefCode = ary.getJSONObject(kk).getString("refCode");
						if(strRefCode.equals("Exam.Condition"))
						{
							continue;
						}
						
						List<String> list =	CommonHelper.splitToArry(strRefCode, ";");
						 
						 for(int i=0; i<list.size(); ++i)
						 {
							  
							 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
							 
							 if(codelist.size() == 1)
							 {
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 if(this.getQuestions().get(j).getId().equals(question.getId()))
									 {
										 continue;
									 }
									 if(getQuestions().get(j).getCode().equals(codelist.get(0)) )
									 {
										 if(getQuestions().get(j).getCode().equals(  Question_Enum.FillQuestion.toString()) )
										 {
											 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_1684")+"</p>",  getQuestions().get(j).getCode() ,strRefCode );
										 }
										 
										 
										  bfind = true;
										 
									 }
								 }
								 
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							 else
							 { 
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 

									 String code = codelist.get(0);
									 
									 if(code.equals("this"))
									 {
										 code = fillQuestion.getCode();
									 }
									 
									 if( this.getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
									 {
										 FillQuestion temp = dao.findById(this.getQuestions().get(j).getId(),  FillQuestion.class );
											
										 
										 for(int t=0; t<temp.getFillQuestionItemList().size(); ++t)
											{
											 	
											 if(fillQuestion.getFillQuestionItemList().get(k).getId().equals(temp.getFillQuestionItemList().get(t).getId()))
											 {
												 continue;
											 }
											   if((temp.getCode()+"." + temp.getFillQuestionItemList().get(t).getCode() ).equals(code+"."+codelist.get(1)))
												{
												   bfind = true;
												}
										 
											}
									 }
								 }
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							  
						 } 
						 
					}
					 
				}
			}
		}
		return strError;
	}

	private String checkRefLoopQuestion(BaseDaoNoGenericsImp dao, String strError) {
		for(Question question  : this.getQuestions() ) {
			
			
			Set<String > routeSet = new HashSet<String>();
			
			String strPath="";
			 
			 if(question.getQuestionType().equals(  Question_Enum.FillQuestion.toString()) )
			 {
				 
				 FillQuestion fillQuestion =	 dao.findById(question.getId(), FillQuestion.class);
				 
				for(FillQuestionItem iter : fillQuestion.getFillQuestionItemList())
				{
					routeSet = new HashSet<String>();
					strError  =   question.checkRefLoop(dao, iter.getCode(), getQuestions(), strError,strPath, routeSet);
				}
			 }
			 else
				 
			 {
				 routeSet = new HashSet<String>();
			strError =   question.checkRefLoop(dao, "", getQuestions(), strError,strPath, routeSet);
			 }
			 
		}
		
		return strError;
	}
	private String checkRefQuestion(BaseDaoNoGenericsImp dao, String strError) {
		for(Question question  : this.getQuestions() ) {
			
			if(!question.getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
			{
				
				if(question.getAnswertype() == 0)
				{
					continue;
				}
				
				if(question.getStandardAnswer().isEmpty())
				{
					strError += "<p>"+question.getCode() + " "+LangHelper.getMessage("4000_false")+":"+LangHelper.getMessage("auto_1685")+"</p>";
					continue;
				}
				
				JSONArray ary = JSONArray.parseArray(question.getStandardAnswer());
				
				for(int i=0; i<ary.size(); ++i)
				{
					String strRefCode = ary.getJSONObject(i).getString("refCode");
				 
					if(strRefCode.equals("Exam.Condition"))
					{
						continue;
					}
					List<String> codelist = CommonHelper.splitToArry(strRefCode, ".");
					 
					 if(codelist.size() == 1)
					 {
						 boolean bfind = false;
						 for(int j=0; j<this.getQuestions().size(); ++j)
						 {
							 if(this.getQuestions().get(j).getId().equals(question.getId()))
							 {
								 continue;
							 }
								
									
									
							 if(getQuestions().get(j).getCode().equals(codelist.get(0)) )
							 {
								 if(getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()) )
								 {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_1684")+"</p>",  question.getCode(),strRefCode );
								 }
								  bfind = true;
								 
							 }
						 }
						 
						 if(!bfind) {
							 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),strRefCode );
						 }
					 }
					 else
					 { 
						 boolean bfind = false;
						 for(int j=0; j<this.getQuestions().size(); ++j)
						 {
							 

							 String code = codelist.get(0);
							 
							 if( this.getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
							 {
								 FillQuestion fillQuestion = dao.findById(this.getQuestions().get(j).getId(),  FillQuestion.class );
									
								 
								 for(int t=0; t<fillQuestion.getFillQuestionItemList().size(); ++t)
									{
									 	
									   if((fillQuestion.getCode()+"."+ fillQuestion.getFillQuestionItemList().get(t).getCode() ).equals(strRefCode))
										{
										   bfind = true;
										}
								 
									}
							 }
						 }
						 if(!bfind) {
							 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),strRefCode );
						 }
					 }
				}
					 
				
			}
			else
			{
				FillQuestion fillQuestion = dao.findById(question.getId(),  FillQuestion.class );
				for(int k=0; k<fillQuestion.getFillQuestionItemList().size(); ++k)
				{
					
					if(!fillQuestion.getFillQuestionItemList().get(k).isComplexItem() )
					{
						continue;
					}
					
					if(fillQuestion.getFillQuestionItemList().get(k).getAnswer() == null || fillQuestion.getFillQuestionItemList().get(k).getAnswer().isEmpty())
					{
						strError +="<p>"+ question.getCode() + " "+LangHelper.getMessage("4000_false")+":"+LangHelper.getMessage("auto_1685")+"</p>";
						continue;
					}
					
					JSONArray ary = JSONArray.parseArray(fillQuestion.getFillQuestionItemList().get(k).getAnswer());
					
					
					for(int kk=0; kk < ary.size(); ++kk)
					{
						String strRefCode = ary.getJSONObject(kk).getString("refCode");
						if(strRefCode.equals("Exam.Condition"))
						{
							continue;
						}
						
						List<String> list =	CommonHelper.splitToArry(strRefCode, ";");
						 
						 for(int i=0; i<list.size(); ++i)
						 {
							  
							 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
							 
							 if(codelist.size() == 1)
							 {
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 if(this.getQuestions().get(j).getId().equals(question.getId()))
									 {
										 continue;
									 }
									 if(getQuestions().get(j).getCode().equals(codelist.get(0)) )
									 {
										 if(getQuestions().get(j).getCode().equals(  Question_Enum.FillQuestion.toString()) )
										 {
											 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_1684")+"</p>",  getQuestions().get(j).getCode() ,strRefCode );
										 }
										 
										 
										  bfind = true;
										 
									 }
								 }
								 
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							 else
							 { 
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 

									 String code = codelist.get(0);
									 
									 if(code.equals("this"))
									 {
										 code = fillQuestion.getCode();
									 }
									 
									 if( this.getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
									 {
										 FillQuestion temp = dao.findById(this.getQuestions().get(j).getId(),  FillQuestion.class );
											
										 
										 for(int t=0; t<temp.getFillQuestionItemList().size(); ++t)
											{
											 	
											 if(fillQuestion.getFillQuestionItemList().get(k).getId().equals(temp.getFillQuestionItemList().get(t).getId()))
											 {
												 continue;
											 }
											   if((temp.getCode()+"." + temp.getFillQuestionItemList().get(t).getCode() ).equals(code+"."+codelist.get(1)))
												{
												   bfind = true;
												}
										 
											}
									 }
								 }
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1683")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							  
						 } 
						 
					}
					 
				}
			}
		}
		return strError;
	}
	private String checkPerAnswer(BaseDaoNoGenericsImp dao, String strError) {
		for(Question question  : this.getQuestions() ) {
			
			if(!question.getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
			{
				if(question.getPerAnswer() != null && !question.getPerAnswer().isEmpty())
				{
					 List<String> list =	CommonHelper.splitToArry(question.getPerAnswer(), ";");
					 
					 for(int i=0; i<list.size(); ++i)
					 {
						  
						 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
						 
						 if(codelist.size() == 1)
						 {
							 boolean bfind = false;
							 for(int j=0; j<this.getQuestions().size(); ++j)
							 {
								 if(this.getQuestions().get(j).getId().equals(question.getId()))
								 {
									 continue;
								 }
								 if(getQuestions().get(j).getCode().equals(codelist.get(0)) )
								 {
									  bfind = true;
									 
								 }
							 }
							 
							 if(!bfind) {
								 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("z_0055")+" %s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
							 }
						 }
						 else
						 { 
							 boolean bfind = false;
							 for(int j=0; j<this.getQuestions().size(); ++j)
							 {
								 

								 String code = codelist.get(0);
								 
								 if( this.getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
								 {
									 FillQuestion fillQuestion = dao.findById(this.getQuestions().get(j).getId(),  FillQuestion.class );
										
									 
									 for(int t=0; t<fillQuestion.getFillQuestionItemList().size(); ++t)
										{
										 	
										   if((fillQuestion.getCode()+"."+ fillQuestion.getFillQuestionItemList().get(t).getCode() ).equals(list.get(i)))
											{
											   bfind = true;
											}
									 
										}
								 }
							 }
							 if(!bfind) {
								 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1686")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
							 }
						 }
						  
					 } 
					 
				} 
				
			}
			else
			{
				FillQuestion fillQuestion = dao.findById(question.getId(),  FillQuestion.class );
				for(int k=0; k<fillQuestion.getFillQuestionItemList().size(); ++k)
				{
					String strPerAnswer = fillQuestion.getFillQuestionItemList().get(k).getPerAnswer();
					if( strPerAnswer!= null &&
							!strPerAnswer.isEmpty()
							)
					{
						 List<String> list =	CommonHelper.splitToArry(strPerAnswer, ";");
						 
						 for(int i=0; i<list.size(); ++i)
						 {
							  
							 List<String> codelist = CommonHelper.splitToArry(list.get(i), ".");
							 
							 if(codelist.size() == 1)
							 {
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 if(this.getQuestions().get(j).getId().equals(question.getId()))
									 {
										 continue;
									 }
									 if(getQuestions().get(j).getCode().equals(codelist.get(0)) )
									 {
										  bfind = true;
										 
									 }
								 }
								 
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1686")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							 else
							 { 
								 boolean bfind = false;
								 for(int j=0; j<this.getQuestions().size(); ++j)
								 {
									 

									 String code = codelist.get(0);
									 
									 if(code.equals("this"))
									 {
										 code = fillQuestion.getCode();
									 }
									 
									 if( this.getQuestions().get(j).getQuestionType().equals(  Question_Enum.FillQuestion.toString()))
									 {
										 FillQuestion temp = dao.findById(this.getQuestions().get(j).getId(),  FillQuestion.class );
											
										 
										 for(int t=0; t<temp.getFillQuestionItemList().size(); ++t)
											{
											 	
											 if(fillQuestion.getFillQuestionItemList().get(k).getId().equals(temp.getFillQuestionItemList().get(t).getId()))
											 {
												 continue;
											 }
											   if((temp.getCode()+"." + temp.getFillQuestionItemList().get(t).getCode() ).equals(code+"."+codelist.get(1)))
												{
												   bfind = true;
												}
										 
											}
									 }
								 }
								 if(!bfind) {
									 strError += String.format("<p>"+LangHelper.getMessage("auto_1682")+" %s  "+LangHelper.getMessage("auto_1686")+"%s "+LangHelper.getMessage("auto_680")+"</p>",  question.getCode(),list.get(i) );
								 }
							 }
							  
						 } 
					}
						
						
				}
			}
		}
		return strError;
	}
	@Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	
	private String id;
	
	/**
	 * 试卷名称
	 */
	@Column
	private String name;
	
	/**
	 * 批阅流程
	 */ 
	
	@Column
	private String applyworkFlowID;
	//@OneToMany 
	//@JoinColumn(name="ExaminationPaperRefRemarker_id")
	//private List<Employee> remarkerList;//批阅人
	
	
	/**
	 * 试卷类型
	 */
	@Column
	private Task_Enum taskEnum;
	
	/**
	 * 总分
	 */
	 
	
	/**
	 * 试卷问题集合
	 */
	@OneToMany(fetch = FetchType.LAZY, cascade =CascadeType.ALL)
	@JoinColumn(name="examinationPaper_id")
	@OrderColumn(name="questionsIndex")
	private List<Question> questions;
	
	/**
	 * 所属考试
	 */
	@OneToOne(  fetch = FetchType.LAZY)
	@JoinColumn(name="examination_id")//mappedBy卸载从表中指向主表，表示关系的被维护者
	private Examination examination;
	
	/**
	 * 所属课程
	 */
	@ManyToOne(  fetch = FetchType.LAZY)
	@JoinColumn(name="course_id")
	private Course course;

	/**
	 * 所属竞赛
	 */
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CompProcess_id")
	private CompProcess compProcess;
	
	/**
	 * 所属考试
	 */
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinColumn(name="courseExamination_id")
	private Set<CourseTaskExamination> courseTaskExaminationList;
	/**
	 * 试卷生成配置json字符串废弃  改为examinationPaperSettingNodes;
	 */
	/*
	 * @Lob private String paperSetting;
	 */
	
	@OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@JoinColumn(name="examinationPaper_id")
	@OrderColumn(name="settigNodeIndex")  
	private List<ExaminationPaperSettingNode> examinationPaperSettingNodes;
	
	/**
	 * 难度，存储为int类型
	 */
	@Column
	private Difficult difficult;
	/**
	 * 练习等指定的题目数量
	 */
	@Column
	private int customCount;
	/**
	 * 工况
	 */
	@Column
	private String workSituation;
	/**
	 * 简介
	 */
	@Column
	@Lob
	private String profile;
	
	@Column(name="createTime",nullable = true)
	private	Timestamp createTime;
	
	/**
	 * 自动分组
	 */
	@Column(nullable = true)
	private Boolean autoGroup;
	
	
	/**
	 * 试卷编码
	 */
	@Column(nullable = true)
	private String code;
	
	public Boolean getAutoGroup() {
		return autoGroup;
	}

	public void setAutoGroup(Boolean autoGroup) {
		this.autoGroup = autoGroup;
	}

	public Timestamp getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}

	public String getProfile() {
		return profile;
	}

	public void setProfile(String profile) {
		this.profile = profile;
	}

	public String getWorkSituation() {
		return workSituation;
	}
	public void setWorkSituation(String workSituation) {
		this.workSituation = workSituation;
	}
	public int getCustomCount() {
		return customCount;
	}
	public void setCustomCount(int customCount) {
		this.customCount = customCount;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
 
	public Task_Enum getTaskEnum() {
		return taskEnum;
	}
	public void setTaskEnum(Task_Enum taskEnum) {
		this.taskEnum = taskEnum;
	}
	
	
	
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public boolean hasHidenQuestion(RedisStringUtil redisStringUtil) {
		 
		
		String strKey =  RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,ExaminationPaper.class.getSimpleName()
				,  this.getId()+ "hasHidenQuestion" );
		
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , this.getId()  ), strKey);
		
		
		return	redisStringUtil.get(
				strKey
				 
				 
				,  (dao)->{
					
					 if(taskEnum.equals(Task_Enum.FIXED)) {
						 for(Question iter : getQuestions())
						 {
							 
							 if(iter.isrefForHiden())
							 {
								 return "1";
							 }
							 
						 }
					 } 
					 return "0";
					
				}).equals("1");
			
		
 
	}
	
	
	public boolean hasHidenQuestion() {
		 
		 if(taskEnum.equals(Task_Enum.FIXED)) {
			 for(Question iter : getQuestions())
			 {
				 
				 if(iter.isrefForHiden())
				 {
					 return true;
				 }
				 
			 }
		 } 
		 return false;
	}
	public double getFixedAllScore() {
		 double dbAll = 0;
		 if(taskEnum.equals(Task_Enum.FIXED)) {
			 for(Question iter : getQuestions())
			 {
				 if(iter == null)
				 {
					 continue;
				 }
				 dbAll += iter.getScore();
			 }
		 }else {
			 return -1;
			/*
			 * for(ExaminationPaperSettingNode iter : examinationPaperSettingNodes) { dbAll
			 * += iter.getScore(); }
			 */
		 }
		 return dbAll;
	}
	
public double getFixedAllScore(RedisStringUtil redisStringUtil) {
		 
		
		String strKey =  RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,ExaminationPaper.class.getSimpleName()
				,  this.getId()+ "getFixedAllScore" );
		
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
				ExaminationPaper.class.getSimpleName() , this.getId()  ), strKey);
		
		
		return	 Double.valueOf( redisStringUtil.get(
				strKey
				 
				 
				,  (dao)->{
					
					 double dbAll = 0;
					 if(taskEnum.equals(Task_Enum.FIXED)) {
						 for(Question iter : getQuestions())
						 {
							 if(iter == null)
							 {
								 continue;
							 }
							 dbAll += iter.getScore();
						 }
					 }else {
						 return "-1";
						/*
						 * for(ExaminationPaperSettingNode iter : examinationPaperSettingNodes) { dbAll
						 * += iter.getScore(); }
						 */
					 }
					 return  String.valueOf(dbAll) ;
					
				}) );
			
		
 
	}
	
public List<Question> getQuestionTempList(RedisListUtil redisListUtil) {
	 
	String strKey =  RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,ExaminationPaper.class.getSimpleName()
			,  this.getId()+ "getQuestionTempList" );
	
	redisListUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,Examination.class.getSimpleName()
			,  this.getId()+ "_getQuestionList" ),  strKey);
	
	
	
	List<String> strQuestionList =	redisListUtil.get(strKey 
			,  (dao)->{
				
				List<String> list = new ArrayList<String>();
				
				for(Question iter : questions)
				{
					
					 
					list.add(iter.getJsonData().toJSONString());
					
				}
				
				 
				return list;
				
			});
	 List<Question> questionList = new ArrayList<Question>();
	for(String iter : strQuestionList)
	{
		JSONObject temp = JSON.parseObject(iter);
		
	 
			questionList.add(  Question.createFromJsonData(temp) );
		 
				
		
		
	}
	return questionList;

}






	public List<Question> getQuestions() {
		return questions;
	}
	public void setQuestions(List<Question> questions) {
		this.questions = questions;
	}
	public Examination getExamination() {
		return examination;
	}
	public AnswerState_enum getAnswerState()
	{
		if( getExamination() != null)
		{
			return  getExamination().getAnswerState();
		}
		
		return null;
	}
	public void setExamination(Examination examination) {
		this.examination = examination;
	}
	public Course getCourse() {
		return course;
	}
	public void setCourse(Course course) {
		this.course = course;
	}

	public CompProcess getCompProcess() {
		return compProcess;
	}

	public void setCompProcess(CompProcess compProcess) {
		this.compProcess = compProcess;
	}

	public Set<CourseTaskExamination> getCourseTaskExaminationList() {
		return courseTaskExaminationList;
	}
	public void setCourseTaskExaminationList(Set<CourseTaskExamination> courseTaskExaminationList) {
		this.courseTaskExaminationList = courseTaskExaminationList;
	}
	
	public List<ExaminationPaperSettingNode> getExaminationPaperSettingNodes() {
		return examinationPaperSettingNodes;
	}
	public void setExaminationPaperSettingNodes(List<ExaminationPaperSettingNode> examinationPaperSettingNodes) {
		this.examinationPaperSettingNodes = examinationPaperSettingNodes;
	}
	public int getQuestionNumber(RedisListUtil redisListUtil) {
		int number=0;
		
		if(taskEnum==Task_Enum.RANDOM) {
			
			if(this.examinationPaperSettingNodes!=null) {
				
				for (ExaminationPaperSettingNode object : examinationPaperSettingNodes) {
					
					number+=object.getNumber();
				}
			}
		}else if(taskEnum==Task_Enum.FIXED) {
			
			 
					
					number+=this.getQuestionTempList(redisListUtil).size();
				 
			 
		}else if(taskEnum==Task_Enum.EXERCISE) {
			number=getCustomCount();
		}
		return number;
	}
	public int getParentQuestionNumber() {
		if(examination!=null) {
			
			return examination.getQuestionList().size();
		}else if(course!=null) {
			
			return course.getQuestionList().size();
		} else if (compProcess != null) {
			return compProcess.getQuestionList().size();
		}
		return 0;
	}
	public Difficult getDifficult() {
		return difficult;
	}
	public void setDifficult(Difficult difficult) {
		this.difficult = difficult;
	}
	public String getApplyworkFlowID() {
		return applyworkFlowID;
	}
	public void setApplyworkFlowID(String applyworkFlowID) {
		this.applyworkFlowID = applyworkFlowID;
	}
	@Column(nullable = true)
	private String  cloneId;
	
	public String getCloneId() {
		return cloneId;
	}
	public void setCloneId(String cloneId) {
		this.cloneId = cloneId;
	}
 
	public ExaminationPaper getClone(Session session,BaseDaoNoGenerics dao) throws CloneNotSupportedException   {
		ExaminationPaper e=(ExaminationPaper)super.clone();
		e.setId(UUID.randomUUID().toString());
		e.setCloneId(this.getId());
		e.setCourse(null);
		e.setExamination(null);
		e.setCompProcess(null);
		e.setCourseTaskExaminationList(new HashSet<>());
		e.setQuestions(new ArrayList<>());
		e.setExaminationPaperSettingNodes(new ArrayList<>());
		e.setCreater(dao.findById(session,GlobalInfo.getUserInfo(), Employee.class));
 		dao.save(session, e);
		for (ExaminationPaperSettingNode es : examinationPaperSettingNodes) {
		     ExaminationPaperSettingNode e_node=es.clone();
		     e_node.setId(null);
		     e.getExaminationPaperSettingNodes().add(e_node);
		     e_node.setExaminationPaper(e);
		     
		   //  dao.save(session,e_node);
		}
		return e;
	}

	public ExaminationPaper getCloneForCompetition(Session session, BaseDaoNoGenerics dao, Map<String, String> paperIdMap) throws CloneNotSupportedException {
		ExaminationPaper e = (ExaminationPaper) super.clone();
		e.setId(UUID.randomUUID().toString());
		for (String key : paperIdMap.keySet()) {
			if (key.equals(this.getCloneId())) {
				e.setCloneId(paperIdMap.get(key));    // 复制后的试卷id
			}
		}
		e.setCourse(null);
		e.setExamination(null);
		e.setCompProcess(null);
		e.setCourseTaskExaminationList(new HashSet<>());
		e.setQuestions(new ArrayList<>());
		e.setExaminationPaperSettingNodes(new ArrayList<>());
		e.setCreater(dao.findById(session, GlobalInfo.getUserInfo(), Employee.class));
		dao.save(session, e);
		for (ExaminationPaperSettingNode es : examinationPaperSettingNodes) {
			ExaminationPaperSettingNode e_node = es.clone();
			e_node.setId(null);
			e.getExaminationPaperSettingNodes().add(e_node);
			e_node.setExaminationPaper(e);
			//  dao.save(session, e_node);
		}
		return e;
	}
	
	public boolean isPublish() {
		// TODO Auto-generated method stub
		
		if(this.getExamination() != null)
		{
			return this.getExamination().isPublish();
		}
		
		if(this.getCourse() != null)
		{
			return this.getCourse().isPublish();
		}

		if (this.getCompProcess() != null) {
			return this.getCompProcess().isPublish();
		}
		return false;
	}
	public boolean parentIsTemplate() {

		if(this.getCourse()!=null) {
			return this.getCourse().getIsTemplate()!=null&&this.getCourse().getIsTemplate();
		}
		return false;
	}
	public Boolean getCanCheckBack() {
		
		if(this.getExamination() != null)
		{
			return this.getExamination().getBackChackPermission();
		}
		return true;
	}
	/**题目乱序
	 * @return
	 */
	public Boolean getPaperRandom(String parentId) {
		
		if(this.getExamination() != null)
		{
			return this.getExamination().getPaperRandom();
		}
		if(this.getCourseTaskExaminationList()!=null&&this.getCourseTaskExaminationList().size()>0) {
			
			Optional<CourseTaskExamination> t=this.getCourseTaskExaminationList().stream().filter(x->(x!=null &&  x.getId().equals(parentId))).findFirst();
			if(t.isPresent()) {
				return t.get().getForbidOper();
			}
		}
		return false;
	}
	@Column
	private Boolean handleHiddenName;

	public Boolean getHandleHiddenName() {
		return handleHiddenName!=null?handleHiddenName:false;
	}
	public void setHandleHiddenName(Boolean handleHiddenName) {
		this.handleHiddenName = handleHiddenName;
	}

	 
}
