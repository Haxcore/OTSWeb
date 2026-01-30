package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.Session;
import org.hibernate.annotations.DynamicInsert;

import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;


@Entity 
@Table
public class MockPractice extends Practice{

	public MockPractice() {
		super();
		
	}
	//考试设置数据（题目数和分值）
	@Lob
	@Column(name="examSettingEx")
	private String examSetting;

	//考试时间
	@Column
	private int  examTime;

	//考试是否可中断
	@Column
	private Boolean examCanPause;
	
	//考试用时
	@Column
	private Integer  useTime;

	@Column
	private Float examPass=0f;
	
	@Column
	public Double totalScore;
	
	public float getExamPass() {
		return examPass;
	}

	public void setExamPass(float examPass) {
		this.examPass = examPass;
	}

	public String getExamSetting() {
		return examSetting;
	}

	public void setExamSetting(String examSetting) {
		this.examSetting = examSetting;
	}

	public int getExamTime() {
		return examTime;
	}

	public void setExamTime(int examTime) {
		this.examTime = examTime;
	}

	public Boolean getExamCanPause() {
		return examCanPause;
	}

	public void setExamCanPause(Boolean examCanPause) {
		this.examCanPause = examCanPause;
	}
	//计算练习题的总得分
	public double calcScore( Session session, BaseDaoNoGenericsImp dao) throws Exception {
		// TODO Auto-generated method stub


		/*int nCalcCount = 0;

				for(Answer as : this.getAnswers())
				{
					nCalcCount +=as.getQuestionNumber();
				}

				while(nCalcCount > 0)
				{
					nCalcCount --;

					boolean hasNoCalc = false;

					for(Answer as : this.getAnswers())
					{

						if(!as.hasCalc())
						{
							try
							{


							if(!as.calcScore( dao) )
							{
								hasNoCalc = true;
							}
							}
							catch   (Exception ep) 
							{


								throw new Exception(""+LangHelper.getMessage("auto_1687")+""+  ep.getStackTrace());


								//nCalcCount --;
							}
						} 
					}



					if(!hasNoCalc)
					{
						break  ;
					}

				}*/

		double totalScore = 0;

		for(Answer as : this.getAnswers())
		{
			totalScore += as.getScore();
		}
		return totalScore;

	}


	public Integer getUseTime() {
		return useTime;
	}

	public void setUseTime(Integer useTime) {
		this.useTime = useTime;
	}
	
	public Double getTotalScore() {
		return totalScore;
	}

	public void setTotalScore(Double totalScore) {
		this.totalScore = totalScore;
	}

	public void setExamPass(Float examPass) {
		this.examPass = examPass;
	}

	//获取模拟考试的剩余时间（总时间-中断前的时间）,单位毫秒
	public int getExamRemainTime(){
		return  getUseTime() != null ? getExamTime()*60*1000 -getUseTime()*1000 :getExamTime()*60*1000;
	}

	@Override
	public void clear() {
		super.clear();
		setUseTime(0);
	}

}
