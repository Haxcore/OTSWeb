package com.supcon.commonResource.JobTask.enumClass;

public enum ScheduleEnum {

	zeroschedule("zeroschedule")/*零点调度*/,
	sendmailschedule("sendmailschedule"),/*邮件发送定时调度*/ 
	fiveschedule("fiveschedule"),/*五秒定时调度*/
	one_minute_schedule("one_minute_schedule"),/*1分钟定时调度*/
	five_minutes_schedule("five_minutes_schedule")/*5分钟定时调度*/,
	ten_minutes_schedule("ten_minutes_schedule")/*10分钟定时调度*/,
	twenty_minutes_schedule("twenty_minutes_schedule")/*20分钟定时调度*/,
	thirty_minutes_schedule("thirty_minutes_schedule")/*30分钟定时调度*/,
	one_week_schedule("one_week_schedule")/*每周定时调度*/,
	one_hour_schedule("one_hour_schedule")/*1小时定时调度*/,
	three_hours_schedule("three_hours_schedule")/*3小时定时调度*/;
	private String state;

	ScheduleEnum(String pstate) {
		this.state = (pstate);
	}

	public String toString()
	{
		return state.toString();
	}


}
