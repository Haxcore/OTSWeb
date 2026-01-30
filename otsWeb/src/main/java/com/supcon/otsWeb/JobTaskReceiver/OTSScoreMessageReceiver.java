package com.supcon.otsWeb.JobTaskReceiver;

import cn.hutool.crypto.Mode;
import cn.hutool.crypto.Padding;
import cn.hutool.crypto.symmetric.DES;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.CustomRequest;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.HttpsRequestUtils;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.otsWeb.Entity.enumClass.OTSMsgType_enum;
import com.supcon.otsWeb.server.OtsServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequestWrapper;
 
@Component
public class OTSScoreMessageReceiver {
	
	@Autowired
	private OtsServer otsServer;
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private RedisStringUtil redisStringUtil;

	@Autowired
	private IMediator mediator;
	
	public static String subOTSScoreMessage = "subOTSScoreMessage";
	
	public static final Logger LOGGER = LogManager.getLogger(OTSScoreMessageReceiver.class);

	
	@RabbitListener( containerFactory="moreConsumerSimpleRabbitListenerContainerFactory" , bindings = @QueueBinding(  value = @Queue(name="subOTSScoreMessage"  , durable = "true", autoDelete = "false"), 
			exchange = @Exchange(value = "subOTSScoreMessage", durable = "true", autoDelete = "false",	type = ExchangeTypes.FANOUT)))
	@RabbitHandler
	public void process(org.springframework.messaging.Message< Map<String, Object>> paramMap, Message message,  Channel channel ) throws Exception {

		Map<String, String[] > data =  (Map<String, String[] >) paramMap.getPayload().get("data");
		String type = (String) paramMap.getPayload().get("type");

		try (Session oSession =dao.openSession()){

			if(type.equals(OTSMsgType_enum.PUSH_SINGLE_SCORE.toString())){//推送单个成绩
				String scoreData= CommonHelper.getParam(data,"scoreData");

				JSONObject oTemp = JSONObject.parseObject(scoreData);
				if(oTemp.isEmpty()) {
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);		
					return;
				}
				// 更新指定用户的缓存成绩
				// 当前记录所有学员id
				Set<String> employeeIdSet = new HashSet<>();
				JSONArray employeeIds = JSONArray.parseArray(oTemp.getString("employeeids"));
				if (employeeIds != null && !employeeIds.isEmpty()) {
					for (int i = 0; i < employeeIds.size(); i++) {
						String employeeId = employeeIds.getString(i);
						if (StringUtils.isBlank(employeeId)) {
							employeeId = "";
						}
						employeeIdSet.add(employeeId);
					}
				} else {
					employeeIdSet.add("");
				}
				String serverIp = CommonHelper.getTrainServerIP(dao, oSession);
				for (String employeeId : employeeIdSet) {
					String key = "updateOTSScore_" + serverIp + "_" + employeeId;
					JSONObject employeeObj = mediator.getEmployeeByID(employeeId);
					if (redisStringUtil.hasKey(key)) {
						JSONObject jsonObject = JSONObject.parseObject(redisStringUtil.get(key));
						// 新的成绩加入到缓存
						jsonObject.put(oTemp.getString("id"), oTemp);
						oTemp.put("name", employeeObj != null ? employeeObj.getString("name") : "");
						oTemp.put("code", employeeObj != null ? employeeObj.getString("code") : "");
						redisStringUtil.set(key, jsonObject.toJSONString());
					} else {
						JSONObject jsonObject = new JSONObject();
						jsonObject.put(oTemp.getString("id"), oTemp);
						oTemp.put("name", employeeObj != null ? employeeObj.getString("name") : "");
						oTemp.put("code", employeeObj != null ? employeeObj.getString("code") : "");
						redisStringUtil.set(key, jsonObject.toJSONString());
					}
				}

				//推送成绩数据
				String postURL=GlobalInfo.getDykSynOTSTrainAddress();
				if(StringUtils.isNotBlank(postURL)) {

					JSONObject dyAllRet = this.otsServer.getMediator().getAllEmployeeData(oSession);	

					JSONObject param=new JSONObject();
					param.put("token", auth());
					param.put("otskaoshijiluid", oTemp.get("id"));
					
					String otsScoreRecordKey= oTemp.get("id") != null && StringUtils.isNotBlank(oTemp.getString("id")) ? "otsScoreRecordKey_"+oTemp.getString("id") : null;
					if( otsScoreRecordKey== null || redisStringUtil.hasKey(otsScoreRecordKey)) {//存在记录的id则不再推送该记录
						channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);		
						return;
					}
					redisStringUtil.set(otsScoreRecordKey,"1",RedisUtilBase.ONEDAY);
					
					param.put("kaoshikaishishijian", oTemp.getLong("start") != null ? new Date(oTemp.getLong("start")).toLocaleString() : "");
					param.put("kaoshijieshushijian", oTemp.getLong("end") != null ? new Date(oTemp.getLong("end")).toLocaleString() : "");
					JSONArray oEmployeeIDSAry = JSONArray.parseArray(oTemp.getString("employeeids"));
					String strEmployeeTemp = "";
					String strEmployeeCodeTemp = "";
					String strEmployeeCertNumberTemp = "";
					if (oEmployeeIDSAry != null && !oEmployeeIDSAry.isEmpty()) {
						for (int j = 0; j < oEmployeeIDSAry.size(); ++j) {
							JSONObject dyRet =dyAllRet.getJSONObject(oEmployeeIDSAry.getString(j));
							if (dyRet == null ) {
								continue;
							}
							if (strEmployeeTemp == "") {
								strEmployeeTemp = dyRet.getString("name");
								strEmployeeCodeTemp = dyRet.getString("code");
								strEmployeeCertNumberTemp = dyRet.getString("certNumber");
							} else {
								strEmployeeTemp += "," + dyRet.getString("name");
								strEmployeeCodeTemp += "," + dyRet.getString("code");
								strEmployeeCertNumberTemp  += "," +  dyRet.getString("certNumber");
							}
						}
					}
					param.put("xingming", strEmployeeTemp);
					param.put("xuehao", strEmployeeCodeTemp);
					param.put("shenfenzhenghao", strEmployeeCertNumberTemp);
					param.put("kaoshikemu", oTemp.get("km"));
					param.put("gongchengming", oTemp.get("project"));
					param.put("zongfen", oTemp.get("totalScore"));
					param.put("chengji", oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "");				
					param.put("zhanhao", oTemp.get("stationNo"));
					param.put("changci",oTemp.get("examno") );
					double scorePacent=0;
					if(oTemp.get("score")!=null&&oTemp.get("totalScore")!=null) {
						if(oTemp.getDouble("totalScore")!=0) {
							scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");
						}
					}
					param.put("baifenbichengji",CommonHelper.roundNoOf(scorePacent*100,2));

					if( StringUtils.isNotBlank(postURL) && postURL.startsWith("https")) {
						LOGGER.info("OTSScoreMessageReceiver https process at:"+CommonHelper.currentFormatTime(null)+" , send data is "+param.toString());
						String result = HttpsRequestUtils.doIgnoreVerifySSLPost(postURL, param);
						LOGGER.info("OTSScoreMessageReceiver https result is:"+result);
					}else if( StringUtils.isNotBlank(postURL) && postURL.startsWith("http")) {
						LOGGER.info("OTSScoreMessageReceiver http process at:"+CommonHelper.currentFormatTime(null)+" , send data is "+param.toString());
						JSONObject resultObj =HttpRequestUtil.httpPost(postURL, param, false);
						String result =resultObj != null ? resultObj.toJSONString() : null;
						LOGGER.info("OTSScoreMessageReceiver http result is:"+result);
					}
				}
			}else if(type.equals(OTSMsgType_enum.PUSH_SCORE_YISIYUN.toString())) {//同步至易思云平台
				
				//先同步软件信息
				JSONObject sysnSoftwareRet = new JSONObject();//记录同步软件信息的状态

				try{
					String requestUrl = GlobalInfo.getValueFromYSYBaseConfig("baseTrainUrl")+"simulation/addproject";

					JSONObject paramObj =new JSONObject();
					paramObj.put("platformId", GlobalInfo.getValueFromYSYBaseConfig("platformId"));
					paramObj.put("projectId", GlobalInfo.getValueFromYSYBaseConfig("projectId"));
					paramObj.put("projectName", GlobalInfo.getValueFromYSYBaseConfig("projectId"));
					paramObj.put("projectVersion", GlobalInfo.getValueFromYSYBaseConfig("projectVersion"));
					JSONArray itemArray = new JSONArray();
					JSONObject itemObj  =  new JSONObject();
					itemObj.put("itemId","gk-001");
					itemObj.put("itemIndex","1");
					itemObj.put("itemName","默认工况");
					itemArray.add(itemObj);
					paramObj.put("itemList", itemArray);
					//加密的参数					
					sysnSoftwareRet =  CommonHelper.YSYEntryPost(requestUrl, System.currentTimeMillis(), paramObj.toString());

					//同步培训记录
					if( sysnSoftwareRet.getBooleanValue("status")){
					  
						String serverIp=CommonHelper.getTrainServerIP(dao, oSession);
						String ysyRecordKey = "YSYOTSRecord_"+serverIp;
						String ysyRecord=  redisStringUtil.get(ysyRecordKey);
						JSONObject ysyRecordObj = new JSONObject();//记录已传输的培训记录id
						if(StringUtils.isNotBlank(ysyRecord)){
							ysyRecordObj = JSONObject.parseObject(ysyRecord);
						}
						
						batchQueryRedis("updateOTSScore_"+serverIp+"_*",ysyRecordObj );
						batchQueryRedis("BNLTrainScore_*",ysyRecordObj );
						
						//更新记录的缓存
						redisStringUtil.set(ysyRecordKey,ysyRecordObj.toJSONString());
					
					}

				}catch (Exception e) {
					LOGGER.error("OTSScoreMessageReceiver_PUSH_SCORE_YISIYUN process at:"+CommonHelper.currentFormatTime(null)+" , HttpRequestUtil.httpPost catch  Exception  is "+e.getMessage());
					channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
					return;
				}
				
				
				
			}else if(type.equals(OTSMsgType_enum.UPDATE_SCORE_DATA.toString())) {//更新成绩缓存数据
			
 				String serverIp=CommonHelper.getTrainServerIP(dao, oSession);
				//查询成绩的key
				String qkey="updateOTSScore_"+serverIp;
				/*
				String otsScoreCacheRedisKey = "redis_"+qkey + "_otsScoreCacheRedisKey" ; 
				String otsScoreValue =  this.redisStringUtil.get(otsScoreCacheRedisKey);
				
				//存在值则不做更新
				if(StringUtils.isNotEmpty(otsScoreValue) && otsScoreValue.equals("1") ) {
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);
					return;
				}*/
				
				// 遍历一遍数据库，获取人员映射
				JSONObject dyAllRet = this.mediator.getAllEmployeeData(oSession);
				
				//进行一次全量更新动作，考虑到教师站成绩缓存时间不一定实时，增量更新的数据有缺少数据的风险
				JSONObject oParamTemp =new JSONObject();
				JSONArray employeeids = new JSONArray();
				oParamTemp.put("employeeids", employeeids.toString());
				JSONArray filtersArr=new JSONArray();
				oParamTemp.put("filters",filtersArr.toJSONString());
				String requestUrl ="http://" + serverIp + ":1920/TranServer/WebQueryScoreCache";
				
				//考虑返回的数据量很大，这里进行分页查询，每页1000个数据，直到查询数据为空停止
				int startPage = 0;
				int rows = 1000;
				
				//存储每个学员的答题记录
				Map<String,Map<String,JSONObject>> scoreDataMap = new HashMap<String,Map<String,JSONObject>>(); 
				
				while(true) {
					JSONObject paramObj =new JSONObject();
					oParamTemp.put("page", startPage++);
					oParamTemp.put("rows", rows);
					paramObj.put("param", oParamTemp.toString());

					JSONObject oJsonTemp  = null; 
					try{
						oJsonTemp = HttpRequestUtil.httpPost(requestUrl, paramObj, false);
					}catch (Exception e) {
						LOGGER.error("OTSScoreMessageReceiver process at:"+CommonHelper.currentFormatTime(null)+" , HttpRequestUtil.httpPost catch  Exception  is "+e.getMessage());
						channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
						return;
					}

					Integer total = oJsonTemp != null && oJsonTemp.get("total") != null  ?  oJsonTemp.getInteger("total"): null ;
					if(total == null || total == 0) {//总数为空，退出循环
						break;
					}
					
					if(oJsonTemp != null && oJsonTemp.size() > 0) {
						JSONArray dataArr = oJsonTemp.getJSONArray("data");
						
						if(dataArr != null && dataArr.size() > 0) {
							for(int index = 0 ;index < dataArr.size() ; index ++) {
								
								JSONObject recordObj = dataArr.getJSONObject(index);
								//计算用时时间
								
								Date startTime  = new Date(recordObj.getLong("start"));
								Date endTime  = new Date(recordObj.getLong("end"));								
								long diffInMilliSeconds = Math.abs(endTime.getTime() - startTime.getTime());
								long diffInSeconds = diffInMilliSeconds / 1000; // 将毫秒转换为秒
								recordObj.put("useTime", diffInSeconds);
								
								String recordId = recordObj.getString("id");
								
								JSONArray oEmployeeIDSAry = JSONArray.parseArray(recordObj.getString("employeeids"));
								//获取当前记录的所有学员id，若没有id,则赋值空
								Set<String> currentEmployeeSet = new HashSet<String>();
								
								if(oEmployeeIDSAry == null || oEmployeeIDSAry.size() == 0) {
									currentEmployeeSet.add("");//记录没有学员信息
								}else {
									for (int j = 0; j < oEmployeeIDSAry.size(); ++j) {
	 									String eid = oEmployeeIDSAry.getString(j);
	 									if(StringUtils.isBlank(eid)) {
	 										eid = "";
	 									}
										currentEmployeeSet.add(eid);
	 								}
								}
 								
								for(String eId : currentEmployeeSet) {
									if(!scoreDataMap.containsKey(eId)) {
										scoreDataMap.put(eId, new HashMap<String,JSONObject>());
									}
									Map<String,JSONObject> userRecordsMap= scoreDataMap.get(eId);
									if (StringUtils.isNotBlank(eId) && dyAllRet.containsKey(eId)) {
										recordObj.put("userName", dyAllRet.getJSONObject(eId).getString("userName"));
										recordObj.put("name", dyAllRet.getJSONObject(eId).getString("name"));
										recordObj.put("code", dyAllRet.getJSONObject(eId).getString("code"));
									} else {
										recordObj.put("userName", "");
										recordObj.put("name", "");
										recordObj.put("code", "");
									}
									
									
									//中天合创现场，同步OTS记录中对应的培训详情
									if(GlobalInfo.getIsBblStation()){

										JSONObject jsonObject= new JSONObject();
										Map<String,String> resultMap =new HashMap<String,String>();
										
										Map<String, Object> map = new HashMap<>();
										map.put("rid", recordId);
 										HttpServletRequestWrapper requestWrapper = new ParameterRequestWrapper(new CustomRequest(), map);
										this.mediator.queryOtsScoreDetailInner(oSession, requestWrapper, resultMap);

										jsonObject=(JSONObject) JSONObject.parse(resultMap.get("data"));
										recordObj.put("details", jsonObject != null ? jsonObject.toJSONString() : "");
									}
									
									
									userRecordsMap.put(recordId, recordObj);//添加记录									
								}
							}
						}else {
							//当前查询结果为空，退出循环
							break;
						}
					}
				}
				
				//成绩缓存存在数据，则将数据记录到redis缓存中
				if(!scoreDataMap.isEmpty()) {
					
					//清空原始的成绩
					String recordsKey="updateOTSScore_"+serverIp+"_*";
					Set<String> retSet = redisStringUtil.getPatternAllKeys(recordsKey);
					//所有缓存数据
	 				for(String key :retSet) {
						redisStringUtil.delete(key);					 
					}
					
	 				//更新学员学习记录
					for (String outerKey : scoreDataMap.keySet()) {
			            Map<String, JSONObject> innerMap = scoreDataMap.get(outerKey);

			            JSONObject innerJson = new JSONObject();
			            for (String innerKey : innerMap.keySet()) {
			                innerJson.put(innerKey, innerMap.get(innerKey));
			            }
			            this.redisStringUtil.set(qkey+"_"+outerKey,innerJson.toString());
			        }
					
//					this.redisStringUtil.set(otsScoreCacheRedisKey,"1");
					
				}else {
//					this.redisStringUtil.set(otsScoreCacheRedisKey,"0");
					channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);		
					return;
				}
			
			}else if(type.equals(OTSMsgType_enum.SYNC_TEACHER_MISTAKE.toString())) {//同步错题分布
				
				String requestParam= CommonHelper.getParam(data,"requestParam");
 				String serverIp=CommonHelper.getParam(data, "serverIp");
 				//是否同步更新
				String updateStr= CommonHelper.getParam(data, "needupdate");
				//是否同步更新
				String authType= CommonHelper.getParam(data, "authType");
 				String OTSServerUrl= CommonHelper.getParam(data,"OTSServerUrl");
				JSONObject oParam = CommonHelper.getParam(data,"filterParam") != null ? JSONObject.parseObject(CommonHelper.getParam(data,"filterParam")) : new JSONObject();
  				
				//查询的key
				String qkey="queryMistakeConclusion_"+requestParam+"_"+serverIp;
 				
				//关联权限变更
				this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
						Authority.class.getSimpleName() , authType),  qkey);
				
 				boolean  needUpdate=false ;
				if(updateStr != null && !updateStr.isEmpty() ) {
					needUpdate= updateStr .equals("true") ;
					
					if(needUpdate) {//更新缓存
						this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
						Authority.class.getSimpleName() , authType));
					}	
				}
				JSONObject oJson = null;
				try{
					oJson =  CommonHelper.BatchOTSRequest(OTSServerUrl + "WebQueryMistakeStatistic", oParam, false) ;
				}catch (Exception e) {
					LOGGER.error("OTSScoreMessageReceiver process at:"+CommonHelper.currentFormatTime(null)+" , catch CommonHelper.BatchOTSRequest  Exception  is "+e.getMessage());
					channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
					return;
				}
				
				oJson=oJson == null ? new JSONObject() : oJson;
				this.redisStringUtil.set(qkey, oJson.toJSONString());	
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("OTSScoreMessageReceiver process at:"+CommonHelper.currentFormatTime(null)+" , catch  Exception  is "+e.getMessage());
			channel.basicNack(message.getMessageProperties().getDeliveryTag(),false,false);
			return;
		}
		channel.basicAck(message.getMessageProperties().getDeliveryTag(),false);		
	}
	
	private String auth() {
	    String text = "ots" + "|" + System.currentTimeMillis();
	    // key：DES模式下，key必须为8位
	    String key = "dygyycbg";
	    // iv：偏移量，ECB模式不需要，CBC模式下必须为8位
	    String iv = "gbcyygyd";
	    DES des = new DES(Mode.CBC, Padding.PKCS5Padding, key.getBytes(), iv.getBytes());
	    return des.encryptBase64(text);
	}
	
	private void batchQueryRedis(String pattern,JSONObject ysyRecordObj ){
		int pageSize = 10;//每次读取10个人的全部记录
		int pageNumber = 1;
		
		while(true){
			
			JSONObject requestParam =new JSONObject();
			JSONObject paramJson =new JSONObject();
			paramJson.put("pageSize", pageSize);
			paramJson.put("pageNumber", pageNumber);						 
			requestParam.put("param", paramJson);
			
			//分页查询，减小系统开销
			Set<String>  retSet = this.redisStringUtil.getPaginatedKeys(pattern, pageSize, pageNumber);
			
			//所有缓存数据
			List<JSONObject> allDataObject = new ArrayList<JSONObject>();
			for(String key : retSet) {
				if(StringUtils.isBlank(key)) {
					continue;
				}
				JSONObject recordObeject = JSONObject.parseObject(redisStringUtil.get(key));//当前用户所有记录
				if(recordObeject !=  null) {
					for(String rid : recordObeject.keySet()) {
						JSONObject restObj = recordObeject.getJSONObject(rid);
						allDataObject.add(restObj);
					}
				}
			}
			
			
			if(allDataObject != null &&  allDataObject.size() > 0){

				pageNumber++;

				JSONObject submitTrainRecord = new JSONObject();
				JSONObject submitTrainRecordDetails = new JSONObject();

				for(JSONObject dataObj :  allDataObject){
					if(!dataObj.containsKey("name")){//过滤无效的数据
						continue;
					}
					if(dataObj.getString("code").isEmpty()){
						continue;
					}
					String recordId = dataObj.getString("id");
					if(ysyRecordObj.containsKey(recordId)){
						continue;
					}								 

					submitTrainRecord = new JSONObject();
					submitTrainRecord.put("platformId", GlobalInfo.getValueFromYSYBaseConfig("platformId"));
					submitTrainRecord.put("projectId", GlobalInfo.getValueFromYSYBaseConfig("projectId"));
					submitTrainRecord.put("itemId","gk-001");

					submitTrainRecord.put("username",dataObj.getString("code") );
					submitTrainRecord.put("beginTime", CommonHelper.timestampConvertToISO8601(dataObj.getLongValue("start")));
					submitTrainRecord.put("endTime", CommonHelper.timestampConvertToISO8601(dataObj.getLongValue("end")));
					double scorePacent=0;
					try{
						if(dataObj.getDouble("score")!=null &&  dataObj.getDouble("totalScore")!=null && dataObj.getDouble("totalScore")!=0) {
							scorePacent=dataObj.getDouble("score")/dataObj.getDouble("totalScore"); 
						}		
					}catch(Exception exp){
						exp.printStackTrace();
					}
					String scorePacentStr = CommonHelper.roundNoOf(scorePacent*100,2);
					submitTrainRecord.put("score", CommonHelper.formatStringToNumber(scorePacentStr,2));//百分比成绩

					submitTrainRecordDetails = new JSONObject();
					submitTrainRecordDetails.put("Id", recordId);//记录ID
					submitTrainRecordDetails.put("Username", dataObj.getString("code") );//用户名
					submitTrainRecordDetails.put("Realname", dataObj.getString("name") );//姓名
					submitTrainRecordDetails.put("ProjectId", GlobalInfo.getValueFromYSYBaseConfig("projectId"));//项目ID
					submitTrainRecordDetails.put("ProjectVersion", GlobalInfo.getValueFromYSYBaseConfig("projectVersion"));//项目版本
					submitTrainRecordDetails.put("ProjectName", GlobalInfo.getValueFromYSYBaseConfig("projectId"));//项目名称
					submitTrainRecordDetails.put("ProjectItemId", "gk-001");//工况ID
					submitTrainRecordDetails.put("ProjectItemName", "默认工况");//工况名称
					submitTrainRecordDetails.put("FinalScore", CommonHelper.formatStringToNumber(scorePacentStr,2));//百分制最终得分
					submitTrainRecordDetails.put("TotalScore", CommonHelper.formatStringToNumber(dataObj.getString("totalScore"),2) );//总计分值
					submitTrainRecordDetails.put("UserScore", CommonHelper.formatStringToNumber(dataObj.getString("score"),2) );//用户得分

					int  UseSecond = 0;
					Object  useTimeStr =dataObj.get("useTime");
					if(useTimeStr != null){
						try{
							UseSecond = dataObj.getInteger("useTime");
						}catch(Exception ex){
							ex.printStackTrace();
						}
					}
					submitTrainRecordDetails.put("UseSecond", UseSecond);//回答用时（秒）
					submitTrainRecordDetails.put("ScoreSubDetail", null);
					submitTrainRecord.put("scoreDetail", submitTrainRecordDetails);

					String fromType = dataObj.getString("fromType");
					JSONObject detailArray = StringUtils.isNotBlank(dataObj.getString("details")) ? JSONObject.parseObject(dataObj.getString("details")) : null;
					if(detailArray != null) {
						if(StringUtils.isNotBlank(fromType) && fromType.equals("BNL")){//伯努利的培训记录	
							/**
							 * 
							 * {
    "record_1": {
        "examDetailDesc_1": {
            "exam_1": {
                "examTime": "2024-12-17 15:13:04", 
                "useTime": "16.526", 
                "question": "BC001 A侧引风机跳闸", 
                "description": "2.开启引风机联络门", 
                "score": 10
            }
        }, 
        "ruleDetailsDesc_1": {
            "rule_1": {
                "question": "BC001 A侧引风机跳闸", 
                "description": "3.调整炉膛负压正常", 
                "scoringDetails": "0 + 10 x 1 = 10 ", 
                "scoreDesc": "0 + 10 x 1 = 10 ", 
                "deduction": 0
            }
        }
    }
}
							 * 
							 * */
							//伯努利平台明细给出的接口数据太少，无法统计明细
							submitTrainRecordDetails.put("ScoreGroupList", null);

						}else{//默认是ots的培训记录

							JSONArray ScoreGroupList =new JSONArray();
							submitTrainRecordDetails.put("ScoreGroupList", ScoreGroupList);

							JSONObject scoreGroupDetailObj =new JSONObject();
							ScoreGroupList.add(scoreGroupDetailObj);
							
							scoreGroupDetailObj.put("Id", recordId+"_1");//"Id": "",//分组ID(同一仿真项目ID相同)
							scoreGroupDetailObj.put("Title", "操作步骤得分");//"Title": "",//分组名称(同一仿真项目ID相同)			
							
							scoreGroupDetailObj.put("TotalScore", submitTrainRecordDetails.get("TotalScore") != null ? CommonHelper.formatStringToNumber( submitTrainRecordDetails.getString("TotalScore"),2) : 0d);
							scoreGroupDetailObj.put("UserScore", submitTrainRecordDetails.get("UserScore") != null ? CommonHelper.formatStringToNumber( submitTrainRecordDetails.getString("UserScore"),2) : 0d);
							scoreGroupDetailObj.put("TitleName", "操作步骤");
							scoreGroupDetailObj.put("RemarkName", "描述");
							JSONArray ColumnsArray = new JSONArray();
							ColumnsArray.add("条件");
							scoreGroupDetailObj.put("Columns", ColumnsArray);					
							
							
							JSONArray SubGroupDetailList = new JSONArray();//这里记录过程和步骤的详情
							scoreGroupDetailObj.put("SubGroupList", SubGroupDetailList);
							scoreGroupDetailObj.put("PictureList", null);
							
 							JSONArray detailArrayData = detailArray.getJSONArray("data");
							if(detailArrayData != null && detailArrayData.size() > 0) {
								JSONObject otsDetailDataArray = detailArrayData.getJSONObject(0);
								JSONArray otsDetailArray = otsDetailDataArray.getJSONArray("detail");								
								//这里层级可能很深，易思云只支持两层过程->步骤，对于过程->步骤->步骤/过程无法处理
								if(otsDetailArray != null && otsDetailArray.size() >0) {
									for( int j = 0 ;j<otsDetailArray.size() ;j++) {
										JSONObject otsDetailLevlTop = new JSONObject();
										getOTSDetailsToYSY(otsDetailArray.getJSONObject(j),otsDetailLevlTop);
										SubGroupDetailList.add(otsDetailLevlTop);
									}
								}

							}

						}
					}

					//同步成绩
					JSONObject sysnSoftwareRet2 = new JSONObject();
					String requestUrl2 = GlobalInfo.getValueFromYSYBaseConfig("baseTrainUrl")+"simulation/addstudyrecord"; 	
					//加密的参数					
					sysnSoftwareRet2 =  CommonHelper.YSYEntryPost(requestUrl2, System.currentTimeMillis(), submitTrainRecord.toJSONString());

					if(sysnSoftwareRet2.getBooleanValue("status")){
						ysyRecordObj.put(recordId, recordId);
						LOGGER.info("OTSScoreMessageReceiver_PUSH_SCORE_YISIYUN_detail success :"+ submitTrainRecord.toJSONString());
					}else{
						LOGGER.error("OTSScoreMessageReceiver_PUSH_SCORE_YISIYUN_detail  failed :"+ submitTrainRecord.toJSONString());
					}

				}

			}else{
				break;
			}
		}
	}

	//将OTS的成绩详情转化为易思云格式
	private void getOTSDetailsToYSY(JSONObject jsonObject, JSONObject otsDetailLevlTop) {
		
		if(jsonObject.getBooleanValue("IsPro")){
			otsDetailLevlTop.put("Id", jsonObject.getString("ID"));
			otsDetailLevlTop.put("Name", jsonObject.getString("ProName"));
		}else{
			otsDetailLevlTop.put("Id", jsonObject.getString("ID")+"_1");
 			otsDetailLevlTop.put("Name", "默认步骤过程");
		}
		JSONArray otsProcessDetailsArr = new JSONArray();
		otsDetailLevlTop.put("Detail", otsProcessDetailsArr); 
		getOTSProcessDetail(jsonObject,otsProcessDetailsArr);
		
	}
 
	//获取全部的步骤数据
	private void getOTSProcessDetail(JSONObject jsonObject, JSONArray detailResultArr) {		

		JSONArray chilArray = jsonObject.getJSONArray("Children");
		if(chilArray != null) {
			for(int i = 0 ; i < chilArray.size() ;i++) {	

				JSONObject childrenObj = chilArray.getJSONObject(i);
				if(childrenObj != null) {
					if(childrenObj.getBooleanValue("IsPro")) {
						getOTSProcessDetail(childrenObj,detailResultArr);
					}else{

						JSONObject onks = new JSONObject();
						detailResultArr.add(onks);
						onks.put("Id", childrenObj.getString("ID"));
						onks.put("ScoreType", "步骤分");
						onks.put("Title", childrenObj.getString("Name"));
						onks.put("Remark", childrenObj.getString("Desc"));
						onks.put("TotalScore",  childrenObj.get("Score")   != null ?  CommonHelper.formatStringToNumber( childrenObj.getString("Score"),2) : 0d);
						onks.put("UserScore",  childrenObj.get("Getsocre")  != null ?  CommonHelper.formatStringToNumber( childrenObj.getString("Getsocre"),2) : 0d);
						JSONArray ColumnValues = new JSONArray();
						ColumnValues.add(childrenObj.getString("ConStr"));
						onks.put("ColumnValues", ColumnValues);
						onks.put("Pictures", null);
					}
				}				
			}
		}

	}
	
}
