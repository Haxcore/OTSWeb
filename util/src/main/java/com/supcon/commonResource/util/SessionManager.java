package com.supcon.commonResource.util;

/*
 * 
 * 会话管理器
 * */
public interface SessionManager {

	//添加用户会话计数
	public void addSession(String username);

	//减少用户会话计数
	public void removeSession(String username);

	//检查用户会话是否活跃
	public  boolean isSessionActive(String username);

	//获取会话计数
	public int getActiveSessionCount(String username);

}
