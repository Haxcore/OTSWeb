package com.supcon.trainWeb.Entity;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.persistence.Version;

import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

@Entity 
@Table
public class QuestionnaireMember extends MemberBasic {
	 
	
	public QuestionnaireMember()
	{
//		setQuestionnaireMemberAnswerSet(new HashSet<QuestionnaireMemberAnswer>());
		
	 
    }
	
	 
	


 
	
	/*@ManyToMany( fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
    @JoinTable(name="QuestionnaireMember_Answer" )
	 
	private  Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerSet;*/
	
	

	 

	@ManyToOne(cascade=CascadeType.DETACH, fetch = FetchType.LAZY)//删除时撤销所有的外键关联
    @JoinColumn(name="Questionnaire_ID",nullable=true)
	private Questionnaire owner;

	
	 
	 
	  

	public Questionnaire getOwner() {
		return owner;
	}


	public void setOwner(Questionnaire owner) {
		this.owner = owner;
	}


	/*public Set<QuestionnaireMemberAnswer> getQuestionnaireMemberAnswerSet() {
		return questionnaireMemberAnswerSet;
	}


	public void setQuestionnaireMemberAnswerSet(Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerSet) {
		this.questionnaireMemberAnswerSet = questionnaireMemberAnswerSet;
	}*/ 
	
	@Override
	public MemberBasic getCopy() {
		QuestionnaireMember mem = new QuestionnaireMember();
		mem.copyBasic(this);
		
		return mem;
	}
	
	
	
}
