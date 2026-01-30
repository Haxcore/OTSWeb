package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Entity.enumClass.WSMsgResult_enum;
import com.supcon.trainWeb.Entity.enumClass.WSMsgType_enum;

/***
 * ws消息返回格式
 * @author chenzhuo
 *
 */
public class WebSocketResultMsg { 
	
	public WebSocketResultMsg(WSMsgType_enum type, WSMsgResult_enum result,JSONObject param){
		this.setType(type);
		this.setResult(result);
		this.setParam(param.toJSONString());		
	}
	
	//消息类型
	private  WSMsgType_enum type;
	
	//处理结果
	private WSMsgResult_enum result;
	
	//附加消息
	private String param;
	
	
	public WSMsgType_enum getType() {
		return type;
	}

	public void setType(WSMsgType_enum type) {
		this.type = type;
	}

	public WSMsgResult_enum getResult() {
		return result;
	}

	public void setResult(WSMsgResult_enum result) {
		this.result = result;
	}

	public String getParam() {
		return param;
	}
	
	public void setParam(String param) {
		this.param = param;
	}


	public String toString(){
		JSONObject resultObj =new JSONObject();
		resultObj.put("result", getResult().toString());
		resultObj.put("type", getType().toString());
		resultObj.put("param", param);	
		
		return resultObj.toJSONString();
	}
	
	
	
	 
}
