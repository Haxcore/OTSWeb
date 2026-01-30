package com.supcon.trainWeb.Entity.enumClass;

/**
 * PK答题消息枚举类型
 * @author chenzhuo
 *
 */
public enum WSMsgType_enum {
	enter_room("enter_room"),/*进入房间*/
	submit_question("submit_question"),/*交卷*/
	submit_no_pass("submit_no_pass"),/*未通过*/
	submit_pass("submit_pass"),/*通过*/
	update_room_info("update_room_info"),/*更新房间消息*/
	time_out("time_out"),/*考试时间到*/
	pong("pong"),/*心跳保活*/
	session_out("session_out"),/*会话断开*/
	exit_room("exit_room")/*离开房间*/
	 ;
	
	private String state;

	WSMsgType_enum(String pstate) {
		this.state = (pstate);
	}

	public String toString()
	{
		return state.toString();

	}
}
