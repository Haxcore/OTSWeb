package com.supcon.mainFrame.exception;

import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Entity.BaseErrorInfoInterface;

/**
 * @author liyiwei
 *
 */
public enum CommonEnum implements BaseErrorInfoInterface {
	// 数据操作错误定义
	SUCCESS("200", "z_0044"), 
	BODY_NOT_MATCH("400","z_0045"),
	SIGNATURE_NOT_MATCH("401","z_0046"),
	NOT_FOUND("404", "z_0047"), 
	INTERNAL_SERVER_ERROR("500", "z_0048"),
	SERVER_BUSY("503","z_0049"),
	DATABASE_LOCKED("601","z_0050"),
	Optimistic_LockException("602","z_0051")
	;

	/** 错误码 */
	private String resultCode;

	/** 错误描述 */
	private String resultMsg;

	CommonEnum(String resultCode, String resultMsg) {
		this.resultCode = resultCode;
		this.resultMsg = resultMsg;
	}

	@Override
	public String getResultCode() {
		return resultCode;
	}

	@Override
	public String getResultMsg() {
		return LangHelper.getMessage(resultMsg);
	}

}