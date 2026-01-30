package com.supcon.trainWeb.Entity;

import java.sql.Timestamp;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Version;
import org.hibernate.annotations.GenericGenerator;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.trainWeb.Entity.enumClass.OTSTrainLearningState_enum;

/**
 *OTS培训任务答案报告类
 * */
@Entity
public class OTSTrainAnswerReport{

	public OTSTrainAnswerReport(){
		setCreateTime(new Timestamp(System.currentTimeMillis()));	 
	}
	
	@Id
	@Column(name = "id")
	@GeneratedValue(generator = "uuid")
	@GenericGenerator(name = "uuid", strategy = "uuid")
	private String id;

	@Version
	private int version;

	/**
	 * 记录成绩
	 */
	@Column
	@Lob
	private String scoreRecord;
	
	/**
	 * 记录成绩详细数据
	 */
	@Column
	@Lob
	private String detailOperation;
		
	// 创建时间
	@Column
	private Timestamp createTime;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "otsReportId")
	private CourseTaskOTSTrain otsTrain;
		
	public String getDetailOperation() {
		return detailOperation;
	}
	public void setDetailOperation(String detailOperation) {
		this.detailOperation = detailOperation;
	}
	public String getScoreRecord() {
		return scoreRecord;
	}
	public void setScoreRecord(String scoreRecord) {
		this.scoreRecord = scoreRecord;
	}
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public int getVersion() {
		return version;
	}

	public void setVersion(int version) {
		this.version = version;
	}
	
	public CourseTaskOTSTrain getOtsTrain() {
		return otsTrain;
	}
	
	public void setOtsTrain(CourseTaskOTSTrain otsTrain) {
		this.otsTrain = otsTrain;
	}	
		
	public Timestamp getCreateTime() {
		return createTime;
	}
	public void setCreateTime(Timestamp createTime) {
		this.createTime = createTime;
	}
	
	public boolean isPass() {

		double score=0;
		score=this.getAllScore();
		if (getOtsTrain() != null  ) {
			if (score == 0) {
				return true;
			}
			return getCurrentScore() / score * 100 >= this.getOtsTrain().getPassRate();
		}else{
			return true;
		}
		
	}
	
	public double getAllScore() {
		double score=0;
		 JSONObject oTemp=  JSONObject.parseObject(this.getScoreRecord());//获取成绩记录
		 if(oTemp == null ) {
			 return 0;
		 }			
		 score= oTemp.get("totalScore") != null &&  !oTemp.getString("totalScore").isEmpty()  ? Double.parseDouble(oTemp.getString("totalScore")) : 0d;		 
		return score;
	}
	
	public double getCurrentScore() {
		double score=0;
		 JSONObject oTemp=  JSONObject.parseObject(this.getScoreRecord());//获取成绩记录
		 if(oTemp == null ) {
			 return 0;
		 }			
		 score= oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty()  ? Double.parseDouble(CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2)) : 0d;		 
		return score;
	}
	
}
