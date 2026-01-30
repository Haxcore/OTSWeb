package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.supcon.commonResource.CommonHelper;
import com.supcon.organizeEntity.Employee;

/**
 * 题库PK战房间成员信息
 * @author chenzhuo
 */
@Entity 
@Table
public class MatchPracticeMember {

	public MatchPracticeMember(){
		setId(UUID.randomUUID().toString());
		setJoinDate(CommonHelper.getNew());
		setAnswers(new HashSet<Answer>());
	}
	
	//主键id
	@Id
	@Column
	private String id;
			
	  //学员
	@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="EmployeeID") 
	private Employee user;
    
	//会话特定的标识
	@Column
	private String sessionTag;

	//答案集合
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="MatchPracticeMemberId")
	private Set<Answer> answers;
	
	//所属房间
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="MactchPracticeRoomID") 
	private MactchPracticeRoom room;
	
	//所属练习
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="PracticeID") 
	private Practice practice;
	
	//加入时间
	@Column
	private Timestamp  joinDate;
	
	//答对个数
	@Column
	private Integer currentCorrentNum;
	
	//是否冠军
	@Column
	private Boolean isChampion;//是否为冠军


	public Employee getUser() {
		return user;
	}

	public void setUser(Employee user) {
		this.user = user;
	}

	public String getSessionTag() {
		return sessionTag;
	}

	public void setSessionTag(String sessionTag) {
		this.sessionTag = sessionTag;
	}

	public Set<Answer> getAnswers() {
		return answers;
	}

	public void setAnswers(Set<Answer> answers) {
		this.answers = answers;
	}

	public MactchPracticeRoom getRoom() {
		return room;
	}

	public void setRoom(MactchPracticeRoom room) {
		this.room = room;
	}

	public Practice getPractice() {
		return practice;
	}

	public void setPractice(Practice practice) {
		this.practice = practice;
	}

	public Timestamp getJoinDate() {
		return joinDate;
	}

	public void setJoinDate(Timestamp joinDate) {
		this.joinDate = joinDate;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	
	public Integer getCurrentCorrentNum() {
		return currentCorrentNum != null ? currentCorrentNum : 0;
	}

	public void setCurrentCorrentNum(Integer currentCorrentNum) {
		this.currentCorrentNum = currentCorrentNum;
	}
	
	public Boolean getIsChampion() {
		return isChampion;
	}

	public void setIsChampion(Boolean isChampion) {
		this.isChampion = isChampion;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
	 
		MatchPracticeMember other = (MatchPracticeMember) obj;
		 return	 (id.equals(other.getId())); 
		 
	}
	
	
}
