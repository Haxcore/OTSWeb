package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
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

/*
 * 课程360全景培训任务
 * */

@Entity
@Table
public class CourseTaskPano extends CourseTaskBase {

	@Override
	public String getTypeText() {
		return ""+LangHelper.getMessage("trainPanoTask")+"";
	}

	@Override
	public String getType() {
		return "trainPanoTask";
	}

	public CourseTaskPano() {

	}
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "panoramicTrainid")
	private PanoramicTrain panoramicTrain;

	public PanoramicTrain getPanoramicTrain() {
		return panoramicTrain;
	}

	public void setPanoramicTrain(PanoramicTrain panoramicTrain) {
		this.panoramicTrain = panoramicTrain;
	}

	@Override
	public CourseTaskAnswerBase createAnswer(Map<String, String[]> request, BaseDaoNoGenericsImp baseDao, Session session) {

		CourseTaskPanoAnswer courseTaskQuestionnaireAnswer = new CourseTaskPanoAnswer();
		courseTaskQuestionnaireAnswer.setCourseTask(this);
		courseTaskQuestionnaireAnswer.setProcess(100);
		courseTaskQuestionnaireAnswer.update(request, baseDao,session);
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

		if (getPanoramicTrain() != null) {
			temp.put("panoramicTrainid", getPanoramicTrain().getId());
			temp.put("panoramicTrainName", getPanoramicTrain().getName());		
			temp.put("panoramicSourceId", getPanoramicTrain().getSourceId());	
		}
	}

	@Override
	public void update(HttpServletRequest request, BaseDaoNoGenericsImp dao) {
		super.update(request, dao);
		if (request.getParameter("panoid") != null || request.getParameter("panoramicTrainid") != null) {
			String panoramicTrainid=request.getParameter("panoid") !=null ? request.getParameter("panoid") : request.getParameter("panoramicTrainid");
			PanoramicTrain targetQuestionnaire=dao.findById(panoramicTrainid, PanoramicTrain.class);
			if(targetQuestionnaire != null ){
				
				if(this.getPanoramicTrain() == null || !this.getPanoramicTrain().getId().equals(panoramicTrainid)) {
				
				PanoramicTrain copPanoramicTrain=null;
				try {
					
					if(this.getPanoramicTrain() != null) {
						this.getPanoramicTrain().deleteAllRef(dao,dao.getSession());
					}
					
					copPanoramicTrain=targetQuestionnaire.clone(dao.getSession(), dao);
					copPanoramicTrain.setIsPart(true);
					dao.save( copPanoramicTrain);					
				} catch (Exception e) {
					e.printStackTrace();
				}
				
				this.setPanoramicTrain(copPanoramicTrain);
				}
			}else{//添加的问卷不存在，则抛出异常
				throw new BizException("NoTargetObject",LangHelper.getMessage("z_0529")+":"+this.getTitle()+LangHelper.getMessage("auto_680"));
			}
			 
		}
	}

	public JSONObject getUpdateParam(String type) {

		JSONObject jsonObject = new JSONObject();
		jsonObject.put("panoramicTrainid", this.getPanoramicTrain().getId());
		jsonObject.put("id", this.getId());

		return jsonObject;

	}

	@Override
	public CourseTaskPano clone() throws CloneNotSupportedException {

		CourseTaskPano c_courseTaskScorm = (CourseTaskPano) (super.clone());
		c_courseTaskScorm.setCourseTaskBases(new ArrayList<CourseTaskBase>());
		c_courseTaskScorm.setOwner(null);
//		c_courseTaskScorm.setPanoramicTrain(null);
	 
		return c_courseTaskScorm;
	}
	
	@Override
	public void forceDelete(Session oSession, BaseDaoNoGenericsImp dao) {
		PanoramicTrain panoramicTrain =this.getPanoramicTrain();
		if(panoramicTrain != null) {
			List<PanoramicTrainAnswer> pList=dao.findByHQL(oSession,"from PanoramicTrainAnswer as E where E.panoramicTrain.id='" +panoramicTrain.getId() +"'",PanoramicTrainAnswer.class);
			for(PanoramicTrainAnswer answer : pList ) {
				dao.delete(oSession, answer);
			}
			
		}
		
	}


}
