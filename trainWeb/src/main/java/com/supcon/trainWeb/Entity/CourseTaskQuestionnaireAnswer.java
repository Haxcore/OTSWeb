package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.organizeEntity.Employee;

@Entity 
@Table
public class CourseTaskQuestionnaireAnswer extends CourseTaskAnswerBase {
	public CourseTaskQuestionnaireAnswer()
	{
		setAnswerList(new ArrayList<Answer>());
	}
	@OneToMany(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="CourseTaskQAnswer_id")
	@OrderColumn(name = "answerListIndex")
	private List<Answer>  answerList;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="employee",nullable=true)
	
	private Employee emp;
	
	public Employee getEmp() {
		return emp;
	}

	public void setEmp(Employee emp) {
		this.emp = emp;
	}

	@Override
	public void setJsonData(JSONObject temp) {
		super.setJsonData(temp);
		
		temp.put("questionnaireid", this.getOwner().getId() );
	    temp.put("answerid", this.getId());
	}
	
	
	@Override
	public void update(Map<String, String[]> request, BaseDaoNoGenericsImp dao, Session session) {
		
		for(int i=0; i<getAnswerList().size(); ++i)
		{
			dao.delete(session,getAnswerList().get(i));
		}
		getAnswerList().clear();
		
		JSONArray ary = CommonHelper.getParam(  request, "data")  == null ? new JSONArray()  : JSONArray.parseArray(CommonHelper.getParam(  request, "data"));
		
		for(int i=0; i<ary.size(); ++i)
		{
			JSONObject temp = ary.getJSONObject(i);
			Question question = dao.findById(session, temp.getString("id"),Question.class);
			
			Answer answer = question.createAnswer(session,temp,dao);
			 
			if(answer == null)
			{
				continue;
			}
		 	
			getAnswerList().add(answer);
			
			dao.save(session,answer);
			
			
		}
		if(CommonHelper.getParam(  request,"useTime") != null && !CommonHelper.getParam(  request,"useTime").isEmpty())
		{
			this.setUseTime(Integer.valueOf(CommonHelper.getParam(  request,"useTime")));
		}
	}

	public List<Answer> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<Answer> answerList) {
		this.answerList = answerList;
	}
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CourseTaskQuestionnaireid")
	private Questionnaire owner;// 相对路径

	public Questionnaire getOwner() {
		return owner;
	}

	public void setOwner(Questionnaire owner) {
		this.owner = owner;
	}

	
	
}
