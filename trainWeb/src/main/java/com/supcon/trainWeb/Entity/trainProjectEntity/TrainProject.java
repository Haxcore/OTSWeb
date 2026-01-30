package com.supcon.trainWeb.Entity.trainProjectEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.TrainClass;

/**
 * 培训项目类
 */
public class TrainProject extends TrainClass{
	/**
	 * 培训合同
	 */
	private Set<TrainProject_HT> hts;
	/**
	 * 需求变更
	 */
	private Set<TrainProject_Trainslate> trainslates;
	/**
	 * 能力提升
	 */
	private Set<TrainProject_Needs> needs;
	/**
	 * 实施通知
	 */
	private Set<TrainProject_Execute> executes;
	public Set<TrainProject_HT> getHts() {
		return hts;
	}
	public void setHts(Set<TrainProject_HT> hts) {
		this.hts = hts;
	}
	public Set<TrainProject_Trainslate> getTrainslates() {
		return trainslates;
	}
	public void setTrainslates(Set<TrainProject_Trainslate> trainslates) {
		this.trainslates = trainslates;
	}
	public Set<TrainProject_Needs> getNeeds() {
		return needs;
	}
	public void setNeeds(Set<TrainProject_Needs> needs) {
		this.needs = needs;
	}
	public Set<TrainProject_Execute> getExecutes() {
		return executes;
	}
	public void setExecutes(Set<TrainProject_Execute> executes) {
		this.executes = executes;
	}
	
	public TrainProject() {

		setCourseMemberList(new ArrayList<MemberBasic>());
		setQuestionnaireMemberAnswerList(new HashSet<QuestionnaireMemberAnswer>());
		setHts(new HashSet<TrainProject_HT>());
		setTrainslates(new HashSet<TrainProject_Trainslate>());
		setNeeds(new HashSet<TrainProject_Needs>());
		setExecutes(new HashSet<TrainProject_Execute>());
	}
	
	
}
