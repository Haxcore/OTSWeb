package com.supcon.commonResource;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

public class OperResult {

	public static String Success ="success";
	public static String Failed ="Failed";
	public static JSONObject CreateResult(String Ret )
	{
		return CreateResult(Ret,"");
		
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public static JSONObject CreateResult(String Ret, String param)
	{
		if(Ret.equals( OperResult.Failed))
		{
			TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
		}
		JSONObject oRet = new JSONObject();
		
		oRet.put("result", Ret);
		oRet.put("param", param);
		
		return oRet;
	}
	
	public static JSONObject onlyCreateResult(String Ret, String param)
	{
	 
		JSONObject oRet = new JSONObject();
		
		oRet.put("result", Ret);
		oRet.put("param", param);
		
		return oRet;
	}
	public static JSONObject onlyCreateResult(String Ret, JSONObject param)
	{
	 
		JSONObject oRet = new JSONObject();
		
		oRet.put("result", Ret);
		oRet.put("param", param);
		
		return oRet;
	}
	public static JSONObject onlyCreateResult(String Ret, JSONArray param)
	{
	 
		JSONObject oRet = new JSONObject();
		
		oRet.put("result", Ret);
		oRet.put("param", param);
		
		return oRet;
	}
	
	
}
