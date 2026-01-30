package com.supcon.trainWeb.Entity.enumClass;

/**
 * ws消息处理结果
 * @author chenzhuo
 *
 */
public enum WSMsgResult_enum {
	success("success"),/*成功*/
	Failed("Failed"),/*失败*/
	;
	private String state;

	WSMsgResult_enum(String pstate) {
		this.state = (pstate);
	}

	public String toString()
	{
		return state.toString();

	}
}
