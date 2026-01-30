package com.supcon.mainFrame.exception;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.BaseErrorInfoInterface;

/**
 * @author liyiwei
 *
 */
public class ResultBody {
	/**
	 * 响应代码
	 */
	private String result__code;

	/**
	 * 响应消息
	 */
	private String message;

	/**
	 * 响应结果
	 */
	private Object result;
	
	private String param;

	public ResultBody() {
	}

	public ResultBody(BaseErrorInfoInterface errorInfo) {
		this.result__code = errorInfo.getResultCode();
		this.message = errorInfo.getResultMsg();
	}

	public String getResult__code() {
		return result__code;
	}

	public void setResult__code(String result__code) {
		this.result__code = result__code;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Object getResult() {
		return result;
	}

	public void setResult(Object result) {
		this.result = result;
	}

	
	public String getParam() {
		return param;
	}

	public void setParam(String param) {
		this.param = param;
	}

	/**
	 * 成功
	 * 
	 * @return
	 */
	public static ResultBody success() {
		return success(null);
	}

	/**
	 * 成功
	 * @param data
	 * @return
	 */
	public static ResultBody success(Object data) {
		ResultBody rb = new ResultBody();
		rb.setResult__code(CommonEnum.SUCCESS.getResultCode());
		rb.setMessage(CommonEnum.SUCCESS.getResultMsg());
		rb.setResult(data);
		return rb;
	}

	/**
	 * 失败
	 */
	public static ResultBody error(BaseErrorInfoInterface errorInfo) {
		ResultBody rb = new ResultBody();
		rb.setResult__code(errorInfo.getResultCode());
		rb.setMessage(errorInfo.getResultMsg());
		rb.setResult(null);
		return rb;
	}

	/**
	 * 失败
	 */
	public static ResultBody error(String code, String message) {
		ResultBody rb = new ResultBody();
		rb.setResult__code(code);
		rb.setMessage(message);
		rb.setResult(null);
		return rb;
	}

	/**
	 * 失败
	 */
	public static ResultBody error( String message) {
		ResultBody rb = new ResultBody();
		rb.setResult__code("-1");
		rb.setMessage(message);
		rb.setResult(null);
		return rb;
	}
	/**
	 * 失败
	 */
	public static ResultBody workFlowError( String message) {
		ResultBody rb = new ResultBody();
		rb.setMessage(message);
		rb.setResult(null);
		rb.setParam(message);;
		return rb;
	}

	@Override
	public String toString() {
		return JSONObject.toJSONString(this);
	}

}