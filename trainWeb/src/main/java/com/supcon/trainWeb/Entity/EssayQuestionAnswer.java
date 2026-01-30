package com.supcon.trainWeb.Entity;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
 
import javax.persistence.Lob;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;

import net.bytebuddy.asm.Advice.This;

@Entity 
@Table
public class EssayQuestionAnswer extends Answer {
	@Lob	
	@Column
	public String answer;//答案选项
	
	
	
	@Override
	public	void createAnswer(Session session, JSONObject obj,BaseDaoNoGenericsImp selectItemDao)
	{
		answer = obj.getString("state");
	}
	
	
	@Override
	public String getAnswerText( ) {
		
		return answer;
	}
	@Override
	public void setAnswer(JSONObject temp) {
		 

		
		super.setAnswer(temp);
		
		temp.put("state", answer);
		
		temp.put("getscore", this.getScore());
		temp.put("comment",  this.getComment() );
		temp.put("isRight",this.getScore()>0?true:false);
		temp.put("isPartRight",this.getQuestion().getScore() != this.getScore());//判断当前问答题的总分是否等于得分
		
		temp.put("myscore", this.getScore());
	}
	
	
}
