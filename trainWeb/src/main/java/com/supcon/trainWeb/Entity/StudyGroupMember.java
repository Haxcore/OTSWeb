package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.Session;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Entity
@Table
public class StudyGroupMember extends MemberBasic {

	@ManyToOne(cascade=CascadeType.DETACH,fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="StudyGroup_ID",nullable=true)
	private StudyGroup owner;
	
	public StudyGroup getOwner() {
		return owner;
	}

	public void setOwner(StudyGroup owner) {
		this.owner = owner;
	}

	@Override
	public MemberBasic getCopy() {
		StudyGroupMember mem = new StudyGroupMember();
		mem.copyBasic(this);

		return mem;
	}

	@Override
	public void setTrainBasic(TrainBasic trainbasic) {
		
		super.setTrainBasic(trainbasic);
		setOwner((StudyGroup)trainbasic);
	}
	public  QuestionnaireMemAsetsObj getQuestionnaireMemberAnswerSetObj(BaseDaoNoGenericsImp dao,Session session) {

		List<QuestionnaireMemAsetsObj> ePendingSet=null;
		if(session == null){
			ePendingSet=dao.findByHQL("from QuestionnaireMemAsetsObj as E where E.questionnaireMember.id='" +this.getId() +"'",QuestionnaireMemAsetsObj.class);
		}else{
			ePendingSet=dao.findByHQL(session,"from QuestionnaireMemAsetsObj as E where E.questionnaireMember.id='" +this.getId() +"'",QuestionnaireMemAsetsObj.class);
		}
		return ePendingSet !=null && ePendingSet.size() >0 ? ePendingSet.get(0) : new QuestionnaireMemAsetsObj();
	} 
	
	public void saveOrUpdateQuestionnaireMemberAnswerSet(QuestionnaireMemAsetsObj qMemberAnswer,BaseDaoNoGenericsImp dao,Session session) {
		if(session == null){
			dao.saveOrUpdate(qMemberAnswer);
		}else{
			dao.saveOrUpdate(session,qMemberAnswer);
		}
	}
	
	 public void addQuestionnaireMemberAnswerSet(QuestionnaireMemberAnswer oItem,BaseDaoNoGenericsImp dao,Session session) {
		 QuestionnaireMemAsetsObj ePendingSet=getQuestionnaireMemberAnswerSetObj(dao,session);
		 ePendingSet.setQuestionnaireMember(this);
		 ePendingSet.getQuestionnaireMemberAnswerSet().add(oItem);
		 saveOrUpdateQuestionnaireMemberAnswerSet(ePendingSet,dao,session);
	 }
	
	
}
