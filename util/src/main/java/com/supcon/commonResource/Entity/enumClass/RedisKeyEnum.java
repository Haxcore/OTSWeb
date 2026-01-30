package com.supcon.commonResource.Entity.enumClass;

public enum RedisKeyEnum {
	tempExaminationResult,	//考试成绩
	tempVideoCurrentTime,	//视频或文档的进度，视频播放进度或文档的页码进度
	mistakeFeedback,		//错题统计
	_completeSignal_,		//缓存完成标记
	tempVerifyCount,	//验证次数进度
	tempTaskRemainTime	//视频或者文档的剩余时间
}
