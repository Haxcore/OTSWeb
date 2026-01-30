package com.supcon.trainWeb.Entity;

import java.util.HashSet;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.supcon.organizeEntity.Employee;

/*
 * 
 * 多人PK匹配练习
 * */
@Entity 
@Table
public class MatchPractice  extends Practice{

	public MatchPractice() {
		super();
		setMemberRecords(new HashSet<MatchPracticeMember>());
	}
	
	@OneToMany(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="PracticeID")
	private Set<MatchPracticeMember> memberRecords;//pk战学习记录

	public Set<MatchPracticeMember> getMemberRecords() {
		return memberRecords;
	}

	public void setMemberRecords(Set<MatchPracticeMember> memberRecords) {
		this.memberRecords = memberRecords;
	}
	
	//根据房间号找到答题记录
	public MatchPracticeMember getMemberByRoomId(String roomId ){
		MatchPracticeMember member = null;
		for(MatchPracticeMember memberIter : getMemberRecords()){
			if(memberIter.getRoom().getId().equals(roomId)){
				return memberIter;
			}
		}
		
		return member;
	}
	
}
