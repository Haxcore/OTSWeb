package com.supcon.trainWeb.Entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.MapKeyColumn;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.alibaba.fastjson.JSONObject;

@Entity 
@Table
public class mistakedPractice extends Practice{

	public mistakedPractice() {
		super();
		questionCount=new HashMap<Question,Integer>();
		setCorrectCount(1);//默认1次
	}
	
	@Column
	private Integer correctCount;
	
	@ElementCollection
	@CollectionTable(name="misPracticeTable")
	@MapKeyColumn(name="countTime")
	@Column(name="qid")
	private Map<Question, Integer> questionCount = new HashMap<Question,Integer>();
	
	
	public Integer getCorrectCount() {
		return Optional.ofNullable(correctCount).map(u -> u).orElse(0);
	}

	public void setCorrectCount(Integer correctCount) {
		this.correctCount = correctCount;
	}

	public Map<Question, Integer> getQuestionCount() {
		return questionCount;
	}

	public void setQuestionCount(Map<Question, Integer> questionCount) {
		this.questionCount = questionCount;
	}

	//更新设置
	@Override
	public void updateSetting(Map<String,String[]> parameterMap) {

		if(parameterMap.get("correctCount")!=null) {
			setCorrectCount(Integer.parseInt(parameterMap.get("correctCount")[0].toString()));
			//questionCount.clear();
		}

	}
	@Override
	public JSONObject getSettings() {
		JSONObject js=super.getSettings();
		js.put("correctCount", getCorrectCount());
		return js;
		
	}
}
