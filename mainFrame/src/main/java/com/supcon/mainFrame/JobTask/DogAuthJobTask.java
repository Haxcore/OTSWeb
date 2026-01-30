package com.supcon.mainFrame.JobTask;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.util.RedisStringUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 定时判断是否拥有狗授权
 * @author lijiaxin
 * @date 2024年6月13日
 */
public class DogAuthJobTask extends JobTaskBase {

    public static final Logger LOGGER = LogManager.getLogger(DogAuthJobTask.class);

    public DogAuthJobTask(RedisStringUtil redisStringUtil) {
        super(redisStringUtil);
    }

    // 调度方式
    @Override
    public ScheduleEnum getScheduleStyle() {
        return ScheduleEnum.one_minute_schedule;
    }

    @Override
    public boolean run() {
    	try {
			Map<String,JSONObject>  licenseObjMap;
			if (GlobalInfo.getDogType().equals("Virbox")){
				licenseObjMap = getLicenseInfo();
			} else {
				licenseObjMap = hasSCDogLicense();
			}
    		if(licenseObjMap != null && !licenseObjMap.isEmpty()){
    			
    			 // 创建一个新的 LinkedHashMap 来保持顺序
    		    Map<String, Object> jsonMap = new LinkedHashMap<>();
    		    for (Map.Entry<String, JSONObject> entry : licenseObjMap.entrySet()) {
    		    	if(entry != null && entry.getValue() != null ){
        		        jsonMap.put(entry.getKey(), entry.getValue().toString()); // 转换每个 JSONObject 为 String
    		    	}
    		    }
        		redisStringUtil.set("dog_auth_Info", new JSONObject(jsonMap).toString(), 5 * 60 * 1000);
    		}else{
        		redisStringUtil.set("dog_auth_Info",  "");
    		}
    		
    	} catch (Exception e) {
    		e.printStackTrace();
    		LOGGER.error(e.getMessage());
    	}

    	return false;
    }
    
    public static Map<String,JSONObject> hasSCDogLicense() {
		Map<String, JSONObject> allResultObj = new LinkedHashMap<>();
		String url = GlobalInfo.getDogServerCheckPreUrl()+"/hasDogLicense";
		JSONObject dogsCodeMap = GlobalInfo.getCheckOTSDogsCodeMaps();
		JSONObject resultObj = new JSONObject();
		if(url.startsWith("https")){
			  resultObj =HttpRequestUtil.httpsPost(url, null, false);
		}else if(url.startsWith("http")){
			  resultObj =HttpRequestUtil.httpPost(url, null, false);
		}
		
		if(resultObj != null && resultObj.containsKey("result")){
			JSONObject objMap = dogsCodeMap.getJSONObject("1");
			String code = objMap.getString("code");
			String desc = objMap.getString("desc");

			JSONObject jsonObject = new JSONObject();
			jsonObject.put("bHasTime", 0);
			jsonObject.put("errCode", -318767136);
			jsonObject.put("lLeftTime", -1);
			jsonObject.put("bHasAuth", resultObj.getBoolean("result") == null ||
					!resultObj.getBoolean("result") ? 0 : 1);
			jsonObject.put("pointNum", -1);
			jsonObject.put("softwareName", LangHelper.getMessage(desc));
			jsonObject.put("index", code);
			allResultObj.put(desc, jsonObject);
		}
		return allResultObj;
	}
    
    public static Map<String,JSONObject> getLicenseInfo() {

    	Map<String, JSONObject> allResultObj = new LinkedHashMap<>();
    	String url = GlobalInfo.getDogServerCheckPreUrl() + "/getLicenseInfo";
    	JSONObject dogsCodeMap = GlobalInfo.getCheckOTSDogsCodeMaps();

    	List<String> keys = new ArrayList<>(dogsCodeMap.keySet());
    	List<CompletableFuture<JSONObject>> futures = new ArrayList<>();

    	// 异步请求
    	for (String key : keys) {
    		JSONObject objMap = dogsCodeMap.getJSONObject(key);
    		String code = objMap.getString("code");

    		if (StringUtils.isNotEmpty(code)) {
    			futures.add(CompletableFuture.supplyAsync(() -> {
    				JSONObject resultObj = sendRequest(url, code);
    				if (resultObj != null) {
    					String descKey = objMap.getString("desc");
    					resultObj.put("softwareName", LangHelper.getMessage(descKey));
    					return resultObj;
    				}
    				return null;
    			}));
    		} else {
    			// 可以返回一个空的JSONObject作为占位符
    			futures.add(CompletableFuture.completedFuture(new JSONObject()));
    		}
    	}

    	// 等待所有请求完成，避免逐一阻塞
    	CompletableFuture<Void> allOf = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    	try {
    		allOf.join(); // 等待所有请求完成而不会阻塞线程
    	} catch (Exception e) {
    		e.printStackTrace(); // 处理异常情况
    	}

    	// 收集结果并按顺序填充 allResultObj
    	for (int i = 0; i < keys.size(); i++) {
    		try {
    			allResultObj.put(keys.get(i), futures.get(i).get());
    		} catch (InterruptedException | ExecutionException e) {
    			allResultObj.put(keys.get(i), new JSONObject());
    		}
    	}
    	return allResultObj;
    }
	
	 private static JSONObject sendRequest(String url, String code) {
	        JSONObject param = new JSONObject();
	        param.put("code", code);
	        if (url.startsWith("https")) {
	            return HttpRequestUtil.httpsPost(url, param, false);
	        } else if (url.startsWith("http")) {
	            return HttpRequestUtil.httpPost(url, param, false);
	        }
	        return null;
	    }
}
