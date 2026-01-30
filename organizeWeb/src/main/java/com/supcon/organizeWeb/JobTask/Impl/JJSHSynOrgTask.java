package com.supcon.organizeWeb.JobTask.Impl;

import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.enumClass.ScheduleEnum;
import com.supcon.commonResource.util.MQSender;
import com.supcon.organizeWeb.JobTaskReceiver.SinopecOrgSynReceiver;

/**
 * 九江石化同步人员信息
 * @author chenzhuo
 *
 */
public class JJSHSynOrgTask extends JobTaskBase {

	private final Logger logger = LogManager.getLogger(JJSHSynOrgTask.class);

	public JJSHSynOrgTask(BaseDaoNoGenericsImp dao,RestTemplate restTemplate) {
		super(dao);
		this.restTemplate = restTemplate;
	}

	private RestTemplate restTemplate;


	// 调度方式
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.one_hour_schedule;
	}
	
	public MQSender getMqSend() {
		return dao.getMqSend();
	}

	public void fetchData() {

		// 创建路径参数
		//String rentCode = "";
		//String systemCode = "";
		//人员是account，组织机构是org
        //String modelCode = "";
				
		try {

			//先同步组织架构
			Map<String, String> uriVariables = new HashMap<>();
			uriVariables.put("modelCode", "org");
			// 调用 RESTful 接口
			ResponseEntity<String> response = restTemplate.getForEntity(GlobalInfo.getJJSHOrgRestUrl(), String.class, uriVariables);
			if (response.getStatusCode().is2xxSuccessful()){
				String responseBody = response.getBody();
				logger.info("JJSHSYN-org-repson data is :"+responseBody);

				if(StringUtils.isNotBlank(responseBody) && CommonHelper.isJSONValid(responseBody)) {
					// 处理返回的 JSON 数据
					processOrgResponse(responseBody);
				} 				
			} else {
				logger.info("JJSHSYN-org-repson failed ,status code is :"+response.getStatusCode());
			}

			//再同步人员
			Map<String, String> accountVariables = new HashMap<>();
			accountVariables.put("modelCode", "account");
			// 调用 RESTful 接口
			ResponseEntity<String> accountResponse = restTemplate.getForEntity(GlobalInfo.getJJSHOrgRestUrl(), String.class, accountVariables);
			if (accountResponse.getStatusCode().is2xxSuccessful()){
				String responseBody = accountResponse.getBody();
				logger.info("JJSHSYN-account-repson data is :"+responseBody);

				if(StringUtils.isNotBlank(responseBody) && CommonHelper.isJSONValid(responseBody)) {
					// 处理返回的 JSON 数据
					processOrgResponse(responseBody);
				} 				
			} else {
				logger.info("JJSHSYN-account-repson failed ,status code is :"+accountResponse.getStatusCode());
			}


		} catch (Exception e) {

			e.printStackTrace();
			logger.error("JJSHSYN-JJSHSynOrgTask error , msg is :"+e.getMessage());

		}

	}

	private void processOrgResponse(String jsonResponse) {
		System.out.println("Received  processOrgResponse data: " + jsonResponse);
		JSONObject resultObj = JSONObject.parseObject(jsonResponse);
		if(resultObj.containsKey("collection")) {
			JSONObject collectionObj = resultObj.getJSONObject("collection");
			if(!collectionObj.containsKey("error") && collectionObj.containsKey("items")) {
				JSONArray itemsObjArr = collectionObj.getJSONArray("items");
				for(int i = 0;i< itemsObjArr.size();i++) {
					JSONObject itemObj = itemsObjArr.getJSONObject(i);
					JSONArray dataArrObj = itemObj.getJSONArray("data");
					// 新建一个 JSON 对象
			        JSONObject jsonObject = new JSONObject();
			        // 遍历 JSON 数组，将每个对象的键值对放入 JSON 对象中
			        for (int j = 0; j < dataArrObj.size(); j++) {
			            JSONObject item = dataArrObj.getJSONObject(j);
			            String name = item.getString("name");
			            Object value = item.get("value");
			            jsonObject.put(name, value);
			        }
					
					String eventTypeStr = jsonObject.getString("eventType");
					if(StringUtils.isNotBlank(eventTypeStr)) {
						
						EventType eventType = EventType.valueOf(eventTypeStr);
						if(eventType != null) {
							JSONObject param =new JSONObject();
							param.put("event", eventType);
							param.put("param", jsonObject.toJSONString());
						    getMqSend().send(SinopecOrgSynReceiver.exchangeName,"", param);
							
						}

					}
					
				}
				
			}
		}
	}


	@Override
	public boolean run() {		
		if(StringUtils.isNotBlank(GlobalInfo.getJJSHOrgRestUrl())) {
			fetchData();
		}
		return false;
	}



}
