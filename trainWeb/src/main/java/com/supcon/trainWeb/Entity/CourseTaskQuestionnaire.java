package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Server.CourseServer;

@Entity
@Table
public class CourseTaskQuestionnaire extends CourseTaskBase {

	@Override
	public String getTypeText() {
		return ""+LangHelper.getMessage("4000_00")+"";
	}

	@Override
	public String getType() {
		return "Questionnairetask";
	}

	public CourseTaskQuestionnaire() {

	}

	
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "CourseTaskQuestionnaireid")
	private Questionnaire questionnaire;// 相对路径

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, BaseDaoNoGenericsImp baseDao, Session session) {
		// TODO Auto-generated method stub
		CourseTaskQuestionnaireAnswer courseTaskQuestionnaireAnswer = new CourseTaskQuestionnaireAnswer();
		courseTaskQuestionnaireAnswer.setCourseTask(this);
		courseTaskQuestionnaireAnswer.setProcess(100);
		courseTaskQuestionnaireAnswer.setOwner(questionnaire);
		courseTaskQuestionnaireAnswer.setEmp(baseDao.findById(session,GlobalInfo.getUserInfo(), Employee.class));
		courseTaskQuestionnaireAnswer.update(   request, baseDao,session);
		return courseTaskQuestionnaireAnswer;
	}

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, CourseServer courseServer, JSONObject temp, Session session )
			throws Exception {

		return createAnswer(request, courseServer.getDao(), session);
	}

	@Override
	public void getJsonData(JSONObject temp, HttpServletRequest request) {
		// TODO Auto-generated method stub

		super.getJsonData(temp, request);

		if (getQuestionnaire() != null) {
			temp.put("questionnaireid", getQuestionnaire().getId());
		
		
		String url="/mainFrame/trainWeb/class/questionnaireExam.jsp?type=forCourse&id="+getQuestionnaire().getId() 
				+"&courseId="+this.getOwner().getId()
				+"&taskid="+this.getId()
				+"&memid="+GlobalInfo.getUserInfo()
				;
			  
				temp.put("url", url);
		
		}
	}

	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao) {
		super.update(request, dao);
		if (request.getParameter("Questionnaireid") != null) {
			
			Questionnaire targetQuestionnaire=dao.findById(request.getParameter("Questionnaireid"), Questionnaire.class);
			if(targetQuestionnaire != null){
				this.setQuestionnaire(targetQuestionnaire);
			}else{//添加的问卷不存在，则抛出异常
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0034")+this.getTitle()+LangHelper.getMessage("z_0035"));
			}
			 
		}
	}

	public JSONObject getUpdateParam(String type) {

		JSONObject jsonObject = new JSONObject();
		jsonObject.put("questionnaireid", this.getQuestionnaire().getId());

		jsonObject.put("id", this.getId());

		return jsonObject;

	}

	@Override
	public CourseTaskQuestionnaire clone() throws CloneNotSupportedException {

		CourseTaskQuestionnaire c_courseTaskScorm = (CourseTaskQuestionnaire) (super.clone());
		c_courseTaskScorm.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskScorm.setOwner(null);
	 
		return c_courseTaskScorm;
	}

	public Questionnaire getQuestionnaire() {
		return questionnaire;
	}

	public void setQuestionnaire(Questionnaire questionnaire) {
		this.questionnaire = questionnaire;
	}
}
