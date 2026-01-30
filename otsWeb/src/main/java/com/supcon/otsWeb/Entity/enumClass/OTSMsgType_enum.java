package com.supcon.otsWeb.Entity.enumClass;

/**
 * 教师站成绩关联的消息类别枚举类型
 */
public enum OTSMsgType_enum {
	PUSH_SINGLE_SCORE("PUSH_SINGLE_SCORE"),/*推送成绩*/
	SYNC_TEACHER_SCORE("SYNC_TEACHER_SCORE"),/*同步教师站成绩*/
	SYNC_TEACHER_MISTAKE("SYNC_TEACHER_MISTAKE"),/*同步错题分布*/
	UPDATE_SCORE_DATA("UPDATE_SCORE_DATA"),/*更新成绩信息缓存数据*/
	PUSH_SCORE_YISIYUN("PUSH_SCORE_YISIYUN");/*推送培训记录至易思云平台*/
		
	private String state;
	OTSMsgType_enum(String pstate) {
		this.state = (pstate);
	}

	public String toString()
	{
		return state.toString();
	}
}
