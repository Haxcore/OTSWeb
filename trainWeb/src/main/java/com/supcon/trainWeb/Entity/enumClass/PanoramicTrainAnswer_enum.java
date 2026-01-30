package com.supcon.trainWeb.Entity.enumClass;

/**
 * 全景实训题目类型
 * @author lijiaxin
 * @date 2023年3月23日
 *
 */
public enum PanoramicTrainAnswer_enum {

	DocumentAnswer("DocumentAnswer"),  // 文档
	VideoAnswer("VideoAnswer"),  // 视频
	ExamAnswer("ExamAnswer");  // 考试
	
	private String type;
	
	PanoramicTrainAnswer_enum(String type) {
		this.type = (type);
	}
	
	public String toString() {
		return type.toString();
	}
	
}
