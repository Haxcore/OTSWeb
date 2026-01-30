package com.supcon.organizeWeb.JobTask.Impl;

import java.util.HashMap;
import java.util.Map;

import javax.transaction.Synchronization;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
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
import com.supcon.organizeWeb.JobTaskReceiver.YSYOrgSynReceiver;

/**
 * 易思云同步人员信息
 * @author chenzhuo
 *
 */
public class YSYSynOrgTask extends JobTaskBase {

	private final Logger logger = LogManager.getLogger(YSYSynOrgTask.class);

	public YSYSynOrgTask(BaseDaoNoGenericsImp dao,RestTemplate restTemplate) {
		super(dao);
		this.restTemplate = restTemplate;
		cm = this;
	}

	private RestTemplate restTemplate;
	private static YSYSynOrgTask cm = null;// 懒汉模式

	// 调度方式
	@Override
	public ScheduleEnum getScheduleStyle() {
		return ScheduleEnum.one_week_schedule;
	}
	
	public MQSender getMqSend() {
		return dao.getMqSend();
	}
	
	public static YSYSynOrgTask getInstance() {
		return cm;
	}

	public void fetchData() {

		try {
			//先全量获取全部部门的数据
			JSONObject sysnOrgRet = new JSONObject();//记录同步软件信息的状态
			String requestOrgUrl = GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl")+"SSO/SyncData/GetCompany";
			JSONObject paramOrgObj =new JSONObject();
			paramOrgObj.put("parentId", null);
			//加密的参数					
			sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
			logger.info("YSYSYN-org-repson data is :"+sysnOrgRet.toJSONString());
			if(sysnOrgRet.getBooleanValue("status") ){
				JSONArray  allOrgData =(JSONArray) JSONArray.parse(sysnOrgRet.getString("data"));
				if(allOrgData != null && allOrgData.size() > 0){
					processOrgResponse(allOrgData.toJSONString(),EventType.ORGUNIT_MODIFIED.toString());
					
					//再全量同步人员
					for(int i = 0 ; i < allOrgData.size(); i++){
											
						JSONObject currentOrg =  allOrgData.getJSONObject(i);
						String companyId = currentOrg.getString("companyId");
						if(StringUtils.isNotBlank(companyId)){
							JSONObject sysnUserRet = new JSONObject();//记录同步软件信息的状态
							String requestUserUrl = GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl")+"SSO/SyncData/GetPeople";
							JSONObject paramUserObj =new JSONObject();
							paramUserObj.put("companyId", companyId);
							//加密的参数					
							sysnUserRet =  CommonHelper.YSYEntryPost(requestUserUrl, System.currentTimeMillis(), paramUserObj.toString());
							logger.info("YSYSYN-user-repson companyId is "+companyId+", data is :"+sysnUserRet.toJSONString());
							if(sysnUserRet.getBooleanValue("status") ){
								JSONArray  allUserData = (JSONArray) JSONArray.parse(sysnUserRet.getString("data"));
								if(allUserData != null && allUserData.size() > 0){
									
									int batchSize = 500;//每次更新五百人
									int totalSize = allUserData.size();
									for (int j = 0; j <totalSize ; j += batchSize) {
										int end = Math.min(j + batchSize, totalSize); // 计算当前批次的结束索引
										JSONArray batch = new JSONArray();
										
										// 将当前批次的元素添加到 batch 中
										for (int index = j; index < end; index++) {
											batch.add(allUserData.get(index));
										}

										// 在这里处理当前批次的 batch
										YSYBatchSysnUserTask.getInstance().addTask(batch);								            
									}
																		
								}
							}
						}
					}					
				}
			}

			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("YSYSYN-org-error exception is :"+e.getMessage());
		}

	}

	public void processOrgResponse(String jsonResponse,String eventTypeStr) {
		EventType eventType = EventType.valueOf(eventTypeStr);
		if(eventType != null) {
			JSONObject param =new JSONObject();
			param.put("event", eventType);
			param.put("param", jsonResponse);
			getMqSend().send(YSYOrgSynReceiver.exchangeName,"", param);
		}
	}

	@Override
	public boolean run() {		
		if(StringUtils.isNotBlank(GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl"))) {
			fetchData();
		}
		return false;
	}



}
