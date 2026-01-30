package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.trainWeb.Entity.enumClass.Question_Enum;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 闯关答题信息
 * @author lijiaxin
 * @date 2024年4月18日
 */
@Entity
@Table
public class ChallengeInfo {

    public ChallengeInfo() {
		setId(UUID.randomUUID().toString());
        useTime = 0d;
        challengeTime = 0;
        pass = false;
        answerList = new ArrayList<>();
    }

    @Id
	@Column(name="id")
	@GeneratedValue(generator = "paymentableGenerator" ) 
	@GenericGenerator(name = "paymentableGenerator", strategy = "assigned")
	private	String id;

    // 关卡
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="challengeConfig_id")
    private ChallengeConfig challengeConfig;

    // 用时
    @Column
    private Double useTime;

    // 挑战次数
    @Column
    private int challengeTime;

    // 是否通过
    @Column
    private Boolean pass;
    
    // 是否超时
    @Column
    private Boolean isTimeOut;
    
    // 练习记录
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "challengeInfo_id")
    private List<Answer> answerList;

	public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ChallengeConfig getChallengeConfig() {
        return challengeConfig;
    }

    public void setChallengeConfig(ChallengeConfig challengeConfig) {
        this.challengeConfig = challengeConfig;
    }

    public Double getUseTime() {
        return useTime;
    }

    public void setUseTime(Double useTime) {
        this.useTime = useTime;
    }

    public int getChallengeTime() {
        return challengeTime;
    }

    public void setChallengeTime(int challengeTime) {
        this.challengeTime = challengeTime;
    }

    public Boolean getPass() {
        return pass != null && pass;
    }

    public void setPass(Boolean pass) {
        this.pass = pass;
    }
    
    public List<Answer> getAnswerList() {
		return answerList;
	}

	public void setAnswerList(List<Answer> answerList) {
		this.answerList = answerList;
	}

	public Boolean getIsTimeOut() {
		return isTimeOut != null && isTimeOut;
	}

	public void setIsTimeOut(Boolean isTimeOut) {
		this.isTimeOut = isTimeOut;
	}

	// 判断是否通过
    public boolean calculateIsPass() {
    	//记录答对个数
    	int num = 0;
		for (Answer answer : this.getAnswerList()) {
			boolean isError = true;

			Question currentQuestion=answer.getQuestion();
			if(currentQuestion != null){
				JSONObject temp = currentQuestion.getJsonData();
				// 通过setAnswer添加正确状态
				answer.setAnswer(temp);	
				if(temp.getBoolean("isRight") == true && (temp.get("isPartRight") == null ||  temp.getBoolean("isPartRight") == false)){
					isError=false;
				}
			}
			
			if ( !isError) {
				num++;
			}
		}
		if (num >= this.getChallengeConfig().getCorrectNumber() && (this.getChallengeConfig().getChallengeTime() == 0 || this.getChallengeTime() <= this.getChallengeConfig().getChallengeTime() )) {
			return true;
		}
		
		return false;
    }

    public JSONObject getJSONData() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", this.getId());
        jsonObject.put("configId", this.getChallengeConfig().getId());
        jsonObject.put("useTime", this.getUseTime() != null ? this.getUseTime() : 0);
        jsonObject.put("challengeTime", this.getChallengeTime());
        jsonObject.put("pass", this.getPass());
       JSONArray answerArray = new JSONArray();
        for (Answer answer : this.getAnswerList()) {
            answerArray.add(answer.getRecordsJsonData());
        }
        jsonObject.put("answer", answerArray);

        return jsonObject;
    }

}
