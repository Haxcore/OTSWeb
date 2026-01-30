package com.supcon.commonResource;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;

public class LangHelper {


	public static String currentLanguageType="";//当前语言类型
	public static Map<String,String> chineseLanguageCacheMap=new HashMap<String,String>();//中文语言的map<Key,value>
	public static Map<String,String> englishLanguageCacheMap=new HashMap<String,String>();//英文语言的map<Key,value>


	public static String getCurrentLanguageType(){
		if(currentLanguageType== null || currentLanguageType.isEmpty()){
			ResourceBundle bundle=ResourceBundle.getBundle("config");//配置文件名
			currentLanguageType= bundle.getString("languageType");
		}
		return currentLanguageType;
	}

	//返回当前语言的Map集合
	private static Map<String,String> getlanguageCacheMap() {
		return getlanguageCacheMap(null);
	}

	private static Map<String,String> getlanguageCacheMap(Boolean isChinese) {
		if (isChinese ==null) {
			isChinese = isChineseLanguageEvn(null);
		}
		if(isChinese){//中文
			if(chineseLanguageCacheMap== null || chineseLanguageCacheMap.size() == 0){
				ResourceBundle languageBundle=ResourceBundle.getBundle("messages_zh");//配置文件名
				for(Enumeration en= languageBundle.getKeys();en.hasMoreElements();){
					String key=(String) en.nextElement();
					String value=languageBundle.getString(key);
					chineseLanguageCacheMap.put(key, value);
				}
			}
			return chineseLanguageCacheMap;
		}else{//英文
			if(englishLanguageCacheMap== null || englishLanguageCacheMap.size() == 0){
				ResourceBundle languageBundle=ResourceBundle.getBundle("messages_en");//配置文件名
				for(Enumeration en= languageBundle.getKeys();en.hasMoreElements();){
					String key=(String) en.nextElement();
					String value=languageBundle.getString(key);
					englishLanguageCacheMap.put(key, value);
				}
			}
			return englishLanguageCacheMap;
		}
	}


	//获取key对应的value值，若取不到值则返回key
	public static String getLanguageByKey(String keyStr){
		boolean existKey=false;
		String value="";

		if(getlanguageCacheMap().containsKey(keyStr)){
			existKey=true;
			value=getlanguageCacheMap().get(keyStr);
		}
		return existKey ? value : keyStr;//取不到值则返回key
	}

	//判断当前value是否为中文
	public static boolean isChineseValue(String key,String value){
		if(chineseLanguageCacheMap== null || chineseLanguageCacheMap.size() == 0){
			ResourceBundle languageBundle=ResourceBundle.getBundle("messages_zh");//配置文件名
			for(Enumeration en= languageBundle.getKeys();en.hasMoreElements();){
				String keyStr=(String) en.nextElement();
				String valueStr=languageBundle.getString(keyStr);
				chineseLanguageCacheMap.put(keyStr, valueStr);
			}
		}
		String v=chineseLanguageCacheMap.get(key);
		return v!=null?v.equals(value):false;
	}



	public static String getMessage(HttpServletRequest request, String key){
//		RequestContext requestContext = new RequestContext(request);
//		String value = requestContext.getMessage(key);
//		return value;
		return getMessage(key);
	}

	public static String getMessage( String key){
		if(getlanguageCacheMap().containsKey(key))
		{
			return	getlanguageCacheMap().get(key);
		}

		return key;
		//RequestContext requestContext = new RequestContext(GlobalInfo.getRequest());
		//String value = requestContext.getMessage(key);
		//return value;
	}

	//判断当前语言环境是否为中文
	public static boolean isChineseLanguageEvn(HttpServletRequest request){
//		if(request.getLocale().equals(Locale.CHINESE) ||  request.getLocale().equals(Locale.CHINA)){//中文
//			return true;
//		}else{//其他语言
//			return false;
//		}
		//获取当前会话的语言显示类型
		String still = GlobalInfo.getLocal();
		boolean isChinese = true;
		if(StringUtils.isNotBlank(still) ){
 			if(!still.equals("CN") && !still.equals("zh")){
 				isChinese = false;
 			}
		}else{//会话中没有语言项，则用默认配置显示
			isChinese = getCurrentLanguageType().equals("CN");
		}
		return isChinese;

	}

	//转化JSONArray中的指定的语言项targetKeySet
	public static JSONArray getMessageFromJSONArray(JSONArray paramArray,Set<String> targetKeySet){
		if(paramArray == null || targetKeySet == null || targetKeySet.size() == 0){
			return null;
		}
		for(int i = 0; i< paramArray.size() ; i++){
			JSONObject obj = paramArray.getJSONObject(i);
			for(String key : obj.keySet()){
				if(targetKeySet.contains(key)){
					obj.put(key, getMessage(obj.getString(key)));
				}
			}
		}
		return paramArray;
	}

	//转化Map中的指定的语言项targetKeySet
	//转化JSONArray中的指定的语言项targetKeySet
	public static void getMessageFromMap(Object mapParm,Set<String> targetKeySet){

		if (mapParm instanceof JSONObject) {
			JSONObject jsonObject = (JSONObject) mapParm;
			for (String key : jsonObject.keySet()) {
				Object value = jsonObject.get(key);
				if (value instanceof String) {
					if(targetKeySet.contains(key)){
						  jsonObject.put(key, getMessage(value.toString()));
					}
				}else {
					getMessageFromMap(value,targetKeySet);
				}
			}
		} else if (mapParm  instanceof List) {
			JSONArray jsonArray = (JSONArray) mapParm;
			for (int i = 0; i < jsonArray.size(); i++) {
				getMessageFromMap(jsonArray.get(i),targetKeySet);
			}
		}

	}

	//返回指定的国际化语言项
	public static String getMessageByLang(String key, Boolean isChinese) {
		Map<String, String> langSourceMap= getlanguageCacheMap(isChinese);
		if(langSourceMap.containsKey(key)) {
			return langSourceMap.get(key);
		}

		return key;
	}
	

}
