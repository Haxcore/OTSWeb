package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;

import com.supcon.commonResource.Entity.CommTree;

@Entity
@Table
public class StudyGroupNode extends CommTree {

	public StudyGroupNode() {
		super();
		setStudyGroupList(new ArrayList<StudyGroup>());
	}
	
	@OneToMany(fetch = FetchType.LAZY)
	@JoinColumn(name = "StudyGroupNode_id")
	private List<StudyGroup> studyGroupList;

	public List<StudyGroup> getStudyGroupList() {
		return studyGroupList;
	}

	public void setStudyGroupList(List<StudyGroup> studyGroupList) {
		this.studyGroupList = studyGroupList;
	}
	
	public boolean preDelValidCheck() {
		if (studyGroupList.size() > 0) {
			return false;
		}
		return true;
	}
	
}
