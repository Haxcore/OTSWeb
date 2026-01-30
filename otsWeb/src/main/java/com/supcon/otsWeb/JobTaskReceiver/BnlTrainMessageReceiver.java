package com.supcon.otsWeb.JobTaskReceiver;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.BnlOTSScoreDetailUtil;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.util.RedisStringUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequestWrapper;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


//更新伯努利培训成绩
@Component
public class BnlTrainMessageReceiver {
	
	public static final Logger LOGGER = LogManager.getLogger(BnlTrainMessageReceiver.class);

	public static String subBnlTrainMessage = "subBnlTrainMessage";
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private IMediator mediator;
	
	@Autowired
	private RedisStringUtil redisStringUtil;	
	
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	@RabbitListener(containerFactory = "moreConsumerSimpleRabbitListenerContainerFactory",
			bindings = @QueueBinding(value = @Queue(name = "subBnlTrainMessage", durable = "true", autoDelete = "false"),
			exchange = @Exchange(value = "subBnlTrainMessage", durable = "true", autoDelete = "false", type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void processCourseTask(org.springframework.messaging.Message<Map<String, Object>> paramMap, Message message, Channel channel) throws Exception {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			String type = (String) paramMap.getPayload().get("type");
			if (type == null) {
				channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
				return;
			}
			// 单人单站点同步成绩
			if (type.equals("single")) {
				
				Long start = paramMap.getPayload().get("start") != null ? Long.parseLong(String.valueOf(paramMap.getPayload().get("start"))) : 0;
				Long end =  paramMap.getPayload().get("end") != null ? Long.parseLong(String.valueOf(paramMap.getPayload().get("end"))) : null; 

				String stationIP = (String) paramMap.getPayload().get("stationIP");

				if (StringUtils.isBlank(stationIP) || start == null || end == null) {
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
					return;
				}

				String userID = (String) paramMap.getPayload().get("userID");
				JSONObject employeeObj = this.mediator.getEmployeeByID(userID);

				// 调用本地API接口
				String postURL = "http://" + stationIP + ":8888/api";    // 加个参数，date为当天的日期
				JSONObject param = new JSONObject();
				JSONObject apiResult = HttpRequestUtil.httpPost(postURL, param, false);
				if(apiResult == null || apiResult.isEmpty()){
					channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
					return;
				}
				
				JSONObject userInfoObj = new JSONObject();
				userInfoObj.put("userID", employeeObj.getString("id"));
				userInfoObj.put("code", employeeObj.getString("code"));
				userInfoObj.put("name", employeeObj.getString("name"));
				userInfoObj.put("userName", employeeObj.getString("userName"));
				
				JSONObject filteredResults = getLocalAPI(stationIP,apiResult, userInfoObj, start, end);
				flushRedis(filteredResults, userID);
			} else if (type.equals("all")) {    // 同步站点所有成绩
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				JSONArray remoteNodeList = this.mediator.getRemoteNodeList(session);
				
				
				//###start和end 从查询的时间来获取
				
				Long start = paramMap.getPayload().get("start") != null ? Long.parseLong(String.valueOf(paramMap.getPayload().get("start"))) : 0;
				Long end =  paramMap.getPayload().get("end") != null ? Long.parseLong(String.valueOf(paramMap.getPayload().get("end"))) : null; 
				
				for (int i = 0; i < remoteNodeList.size(); i++) {
					JSONObject remoteNodeObj = remoteNodeList.getJSONObject(i);
					if (StringUtils.isBlank(remoteNodeObj.getString("studentIP"))) {
						continue;
					}
//					##1先查询到站内所有成绩，每个站点只需查询一次本地API接口
					String postURL = "http://" + remoteNodeObj.getString("studentIP") + ":8888/api";    // 加个参数，date为当天的日期
					JSONObject param = new JSONObject();
					JSONObject apiResult = HttpRequestUtil.httpPost(postURL, param, false);
					if(apiResult == null || apiResult.isEmpty()){
						continue;
					}

					Map<String, Object> map = new HashMap<>();
					map.put("remoteNode", remoteNodeObj.getString("code"));    // 站点编号
					map.put("startTime", sdf.format(start));    // 开始时间
					map.put("endTime", sdf.format(end));    // 结束时间
					HttpServletRequestWrapper request = new ParameterRequestWrapper(new CustomRequest(), map);
					// 获取培训详情
					JSONObject remoteNodeHistory = this.mediator.queryRemoteNodeHistoryInner(request, session);
					if (!remoteNodeHistory.getJSONArray("records").isEmpty()) {
						for (int j = 0; j < remoteNodeHistory.getJSONArray("records").size(); j++) {
							JSONObject recordObj = remoteNodeHistory.getJSONArray("records").getJSONObject(j);
							// 培训详情在start和end时间范围内的成绩							
//							if (isWithinRange(recordObj.getString("startTime"), recordObj.getString("endTime"), start, end)) 
							{
								// 更新为培训详情中人员浏览记录的开始时间和结束时间
								Long startInner = sdf.parse(recordObj.getString("startTime")).getTime();
								Long endInner = sdf.parse(recordObj.getString("endTime")).getTime();
//								##2拿到本地成绩记录在start和end时间范围内的成绩，放入缓存
								JSONObject userInfoObj = new JSONObject();
								userInfoObj.put("userID", recordObj.getString("userID"));
								userInfoObj.put("code", recordObj.getString("code"));
								userInfoObj.put("name", recordObj.getString("name"));
								userInfoObj.put("userName", recordObj.getString("userName"));								
								JSONObject filteredResults = getLocalAPI(remoteNodeObj.getString("studentIP"),apiResult,userInfoObj, startInner, endInner);
								flushRedis(filteredResults, recordObj.getString("userID"));
							}
						}
					}
				}
			}

			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,true);
				LOGGER.error("BnlTrainMessageReceiver process at: " + CommonHelper.currentFormatTime(null) + ", catch Exception is " + e.getMessage());
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("BnlTrainMessageReceiver process at:"+CommonHelper.currentFormatTime(null)+" , catch  Exception  is "+e.getMessage());
			channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
			return;
		}
		
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false );		
	}

	private boolean isWithinRange(String startTime, String endTime, Long start, Long end) {
		boolean within = false;
		
		if(StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime) || start == null  || end == null){
			return within;
		}
		try {
			Long start1 = CommonHelper.Paser(startTime,"yyyy-MM-dd HH:mm:ss").getTime();
			Long end1 = CommonHelper.Paser(endTime,"yyyy-MM-dd HH:mm:ss").getTime();
			
			if (start1 >= start && end1 <= end) {
				within = true;
			}

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return within;
	}

	/**
	 * 在时间区间内的本地成绩记录
	 * @param stationIP 学员站IP
	 * @param apiResult 本地API接口调用结果
	 * @param userInfoObj 人员信息userID、code、name、userName			
	 * @param start 上一次更新时间
	 * @param end 当前时间
	 * @return 在时间区间内的成绩记录
	 */
	//String userID, String code, String name
	public JSONObject getLocalAPI(String stationIP,JSONObject apiResult,JSONObject userInfoObj , Long start, Long end) throws Exception {
		JSONObject filteredResults = new JSONObject();
		// 包含记录
		if (apiResult != null && apiResult.toJSONString().contains("分数")) {
			// 遍历 JSON 对象
			Set<String> keys = apiResult.keySet();
			for (String key : keys) {
				JSONObject record = apiResult.getJSONObject(key);
				// 获取开始时间并去除前后空白
				String startTime = "";
				String endTime = "";
				String totalScore = "";
				String score = "";
				String examQuestion = "";
				// 获取分数
				Set<String> recordKeys = record.keySet();
				for (String rd : recordKeys) {
					if (rd.contains("始时间")) {
						startTime = record.getString(rd).trim();
					} else if (rd.contains("束时间")) {
						endTime = record.getString(rd).trim();
					} else if (rd.contains("总分数")) {
                        String totalStr = record.getString(rd).trim();
                        // 使用 split 方法将字符串按照 " / " 拆分
                        String[] parts = totalStr.split("/");
                        score = parts.length == 2 ? parts[0].trim() : "0";
						totalScore = parts.length == 2 ? parts[1].trim() : "100";
					} 
//					else if (rd.contains("分数")) {
//						score = record.getString(rd).trim();
//					} 
					else if (rd.contains("考题")) {
						examQuestion = record.getString(rd).trim();
					}
				}
				
 				if(score.contains("/")){
 					String[] parts = score.split("/");
 					if( parts.length == 2  ){
 						score = parts[0].trim();
 						totalScore = parts[1].trim();
 					}
				}
 				try{
 					if(Double.parseDouble(score) > Double.parseDouble(totalScore)){//异常数据不做处理
 						continue;
 					}
 				}catch(Exception ex){
 					ex.printStackTrace();
 				}
 				
 				
				
				if(StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime) || StringUtils.isBlank(score)){
					continue;
				}
				// 进行时间比较，开始时间，结束时间，上一次更新时间，当前时间
				if (isWithinRange(startTime, endTime, start, end)) {
					JSONObject nRecordObj = new JSONObject();
					Long start1 = CommonHelper.Paser(startTime,"yyyy-MM-dd HH:mm:ss").getTime();
					Long end1 = CommonHelper.Paser(endTime,"yyyy-MM-dd HH:mm:ss").getTime();
					nRecordObj.put("id", UUID.randomUUID().toString());
					nRecordObj.put("start", start1);
					nRecordObj.put("end", end1);

					long diffInMilliSeconds = Math.abs(end1 - start1);
					long diffInSeconds = diffInMilliSeconds / 1000; // 将毫秒转换为秒
					nRecordObj.put("useTime", diffInSeconds);
					nRecordObj.put("score", score);
					nRecordObj.put("totalScore", totalScore);
					nRecordObj.put("userName", userInfoObj.getString("userName"));
					nRecordObj.put("name", userInfoObj.getString("name"));
					nRecordObj.put("code", userInfoObj.getString("code"));
					nRecordObj.put("examQuestion", examQuestion);
					nRecordObj.put("fromType", "BNL");

					JSONArray ids = new JSONArray();
					ids.add(userInfoObj.getString("userID"));
					nRecordObj.put("employeeids", ids);					
					
					String startTimeTaG = CommonHelper.getDateStrFormat(startTime,"yyyyMMdd-HHmmss");
					JSONObject allJsonArray = BnlOTSScoreDetailUtil.getBnlRecordDetailsByDate(stationIP,startTimeTaG);//20241005-084441
					// 输出最终的 JSON 字符串
					if(allJsonArray != null){
						nRecordObj.put("details", allJsonArray.toJSONString());
					}

					filteredResults.put(startTime, nRecordObj);
				}
			}
		}

		return filteredResults;
	}

	/**
	 * 更新缓存
	 * @param filteredResults 成绩记录
	 * @param userID 人员id
	 */
	public void flushRedis(JSONObject filteredResults, String userID) {
		if (!filteredResults.isEmpty()) {
			// 遍历成绩到人员缓存数据中
			String recordsKey = "BNLTrainScore_" + userID;
			if (redisStringUtil.hasKey(recordsKey)) {
				String retSet = redisStringUtil.get(recordsKey);
				if (StringUtils.isNotBlank(retSet)) {
					JSONObject histToryResult = JSONObject.parseObject(retSet);
					if (histToryResult == null) {
						histToryResult = new JSONObject();
					}
					// 缓存中存在记录就更新
					boolean needUpdate = false;
					Set<String> currentSet = filteredResults.keySet();
					for (String key : currentSet) {
						if (!histToryResult.containsKey(key) || !histToryResult.getJSONObject(key).containsKey("id")  || !histToryResult.getJSONObject(key).containsKey("totalScore")) {
							histToryResult.put(key, filteredResults.get(key));
							needUpdate = true;
						}
					}
					if (needUpdate) {
						redisStringUtil.set(recordsKey, histToryResult.toJSONString());
					}
				}
			} else {
				redisStringUtil.set(recordsKey, filteredResults.toJSONString());
			}
		}
	}
	
}
