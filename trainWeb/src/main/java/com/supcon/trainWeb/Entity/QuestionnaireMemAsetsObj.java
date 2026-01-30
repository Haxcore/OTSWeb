package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyColumn;

import javax.persistence.Table;

import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.GenericGenerator;

 

@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)  
public class QuestionnaireMemAsetsObj {
	
	@Id
	@Column(name="id")
	@GeneratedValue(generator="uuid")
	@GenericGenerator(name="uuid", strategy="uuid")
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="questionnaireMember2_id", nullable = true)
	private MemberBasic questionnaireMember;//目标人员
	
 
	@ManyToMany( fetch = FetchType.LAZY)
	@Cascade(value=org.hibernate.annotations.CascadeType.SAVE_UPDATE)
    @JoinTable(name="QuestionnaireMemberAnswerEx" )
	private  Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerSet;//成员答案
	 
	public MemberBasic getQuestionnaireMember() {
		return questionnaireMember;
	}

	public void setQuestionnaireMember(MemberBasic questionnaireMember) {
		this.questionnaireMember = questionnaireMember;
	}

	public Set<QuestionnaireMemberAnswer> getQuestionnaireMemberAnswerSet() {
		return questionnaireMemberAnswerSet;
	}

	public void setQuestionnaireMemberAnswerSet(Set<QuestionnaireMemberAnswer> questionnaireMemberAnswerSet) {
		this.questionnaireMemberAnswerSet = questionnaireMemberAnswerSet;
	}

	public QuestionnaireMemAsetsObj()
	{
		setQuestionnaireMemberAnswerSet(new HashSet<QuestionnaireMemberAnswer>());
	}
 
	public String getId() {
		return id; 
	}
	 
	public void setId(String id) {
		this.id = id;
	}
	
}
