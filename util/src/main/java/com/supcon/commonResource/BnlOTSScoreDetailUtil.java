package com.supcon.commonResource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;


public class BnlOTSScoreDetailUtil {	

	class ExamDetail {
		private String time;
		private String simTime;
		private String question;
		private String description;
		private int score;

		public ExamDetail(String time, String simTime, String question, String description, int score) {
			this.time = time;
			this.simTime = simTime;
			this.question = question;
			this.description = description;
			this.score = score;
		}

		// Getters
		public String getTime() {
			return time;
		}

		public String getSimTime() {
			return simTime;
		}

		public String getQuestion() {
			return question;
		}

		public String getDescription() {
			return description;
		}

		public int getScore() {
			return score;
		}
	}

	class ScoringRule {
		private String question;
		private String description;
		private String scoringDetails;
		private String score;
		private int deduction;

		public ScoringRule(String question, String description, String scoringDetails, String score, int deduction) {
			this.question = question;
			this.description = description;
			this.scoringDetails = scoringDetails;
			this.score = score;
			this.deduction = deduction;
		}

		// Getters
		public String getQuestion() {
			return question;
		}

		public String getDescription() {
			return description;
		}

		public String getScoringDetails() {
			return scoringDetails;
		}

		public String getScore() {
			return score;
		}

		public int getDeduction() {
			return deduction;
		}
	}

	public static JSONObject getBnlRecordDetailsByDate(String stationIP , String  date) {
		JSONObject objrv =new JSONObject();
		
		//String stationIP = "127.0.0.1";
		//String aparam = "?date=20241005-084441";//"?date=20240914-075247";//"?date=20240913-080307";
		if(StringUtils.isEmpty(stationIP) || StringUtils.isEmpty(date) ){			
			return null;
		}
		
		String postURL = "http://" + stationIP  + ":8888/report?date="+date;    // 加个参数，date为当天的日期
		JSONObject param = new JSONObject();
		String apiResult = HttpRequestUtil.httpPostReturnStr(postURL, param, false);
		
		if(apiResult == null || apiResult.isEmpty()){
			return null;
		}
		
		String data = apiResult;
		if(StringUtils.isEmpty(data)){
			return null;
		}
		
		data = cleanHtmlTags(data); // 清理HTML标签
		String[] lines = data.split("\n");
		List<ExamDetail> examDetails = new ArrayList<>();
		List<ScoringRule> scoringRules = new ArrayList<>();
		
		JSONObject  dataAllLinkMap = new JSONObject(true);

		boolean inScoringSection = false;

		// 解析数据
		int index = 0;
		for (String line : lines) {
			index ++;
			line = line.trim();
			if (line.isEmpty()) {
				continue; // 忽略空行
			}

			// 检查评分标准部分的开始
			if (line.startsWith("考题") && line.contains("判定描述")	&& line.contains("评分细则")){
				inScoringSection = true; // 切换到评分规则部分
				scoringRules = new ArrayList<>();
				continue;
			}

			// 处理考试记录
			if (!inScoringSection) {
				if (line.startsWith("时间") && line.contains("仿真时间")	&& line.contains("考题") && line.contains("判定描述")) {
					if(index > 1){//刚开始的标识，不做记录

						JSONObject currrentMap = new JSONObject(true);
						List<ExamDetail> copy_examDetails = examDetails.stream().collect(Collectors.toList());
						List<ScoringRule> copy_scoringRules = scoringRules.stream().collect(Collectors.toList());
						currrentMap.put("examDetails", copy_examDetails);
						currrentMap.put("scoringRules", copy_scoringRules);
						dataAllLinkMap.put("record_"+ (dataAllLinkMap.size()+1), currrentMap);
						examDetails = new ArrayList<>();
						scoringRules = new ArrayList<>();
					}
					
					continue; // 跳过表头
				}
				String[] parts = line.split("\\s+");
				if (parts.length >= 7 ) {
					String time = parts[0].trim() + " " + parts[1].trim(); // 时间
					String simTime = parts[2].trim();
					String question = parts[3].trim() + " "+ parts[4].trim();
					String description = parts[5].trim();
					
					int score = 0;
					try{
						score = Integer.parseInt(parts[6].trim());
					}catch(Exception ex){
						
					}
					// 添加到考试明细
					ExamDetail  examDetail= new BnlOTSScoreDetailUtil().new ExamDetail(time, simTime, question, description, score);
					examDetails.add(examDetail);
				}
			} else { // 处理评分标准
				if (line.startsWith("考题") && line.contains("判定描述")	&& line.contains("评分细则")){
					scoringRules = new ArrayList<>();
					continue; // 跳过评分标准的表头
				}

				// 处理评分标准记录
				String[] parts = line.split("\\s+");
				if (parts.length >= 6) {
					String question = parts[0].trim()+" "+parts[1].trim();
					String description = parts[2].trim();
					
					StringBuilder descBuilder = new StringBuilder();
					
					Integer scoringDetailsIndex = null;
					
					for (int i = 3; i <= parts.length - 2; i++) {
						
						if(parts[i].equals("=")){
							scoringDetailsIndex = i;
						}else if( scoringDetailsIndex != null && i > scoringDetailsIndex +1){
							break;
						}
						
						descBuilder.append(parts[i].trim()).append(" ");
					}
					String scoringDetails = descBuilder.toString(); // 评分细则
					
					descBuilder = new StringBuilder();
					for (int i = scoringDetailsIndex +2  ; i <= parts.length - 2; i++) {
 						descBuilder.append(parts[i].trim()).append(" ");
					}
					String scoreDesc =  descBuilder.toString(); // 得分描述
					
					int deduction = 0; // 失分
					try{
						deduction = Integer.parseInt(parts[parts.length - 1].trim());
					}catch(Exception ex){
						
					}

					scoringRules.add(new BnlOTSScoreDetailUtil().new ScoringRule(question, description, scoringDetails, scoreDesc, deduction));
				}
				// 检查下一行是否是新一组记录的开始
				if (line.startsWith("时间") && line.contains("仿真时间")	&& line.contains("考题") && line.contains("判定描述")) {
					{
						JSONObject currrentMap = new JSONObject(true);
						List<ExamDetail> copy_examDetails = examDetails.stream().collect(Collectors.toList());
						List<ScoringRule> copy_scoringRules = scoringRules.stream().collect(Collectors.toList());
						currrentMap.put("examDetails", copy_examDetails);
						currrentMap.put("scoringRules", copy_scoringRules);
						dataAllLinkMap.put("record_"+ (dataAllLinkMap.size()+1), currrentMap);
					}					
					examDetails = new ArrayList<>();
					scoringRules = new ArrayList<>();
 					inScoringSection = false; // 切换回考试记录部分
				}
			}
		}
		if(index  == lines.length ){
			{
				JSONObject currrentMap = new JSONObject(true);
				List<ExamDetail> copy_examDetails = examDetails.stream().collect(Collectors.toList());
				List<ScoringRule> copy_scoringRules = scoringRules.stream().collect(Collectors.toList());
				currrentMap.put("examDetails", copy_examDetails);
				currrentMap.put("scoringRules", copy_scoringRules);
				dataAllLinkMap.put("record_"+ (dataAllLinkMap.size()+1), currrentMap);
			}	
		}

		// 创建 JSONArray
		JSONObject allJsonArray = new JSONObject(true);
		int rindex = 0;
		for(String key : dataAllLinkMap.keySet()){
			rindex ++;
			JSONObject jsonArray = new JSONObject(true);

			
			JSONObject currrentMap = dataAllLinkMap.getJSONObject(key);
			List<ExamDetail> copy_examDetails = (List<ExamDetail>) currrentMap.get("examDetails");
			List<ScoringRule> copy_scoringRules = (List<ScoringRule>) currrentMap.get("scoringRules");
			
			JSONObject examDetailObject = new JSONObject(true);

			if(copy_examDetails == null){
				copy_examDetails  = new ArrayList<ExamDetail>();
			}
			
  			for (int i = 0; i < copy_examDetails.size(); i++) { 				
				// 添加考试明细
				ExamDetail detail = copy_examDetails.get(i);
				JSONObject timeObject = new JSONObject(true);
				timeObject.put("examTime", detail.getTime());
				timeObject.put("useTime", detail.getSimTime());
				timeObject.put("question", detail.getQuestion());
				timeObject.put("description", detail.getDescription());
				timeObject.put("score", detail.getScore());
				examDetailObject.put("exam_"+(i+1), timeObject);
			}
 			jsonArray.put("examDetailDesc_"+rindex, examDetailObject);
 			
 			JSONObject scoringDetailsObject = new JSONObject(true);
 			if(copy_scoringRules == null){
 				copy_scoringRules  = new ArrayList<ScoringRule>();
			} 			
 			for (int i = 0; i < copy_scoringRules.size(); i++) {
 				// 添加判分细则
 				ScoringRule rule = copy_scoringRules.get(i);
 				JSONObject scoringRuleObject = new JSONObject(true);
 				scoringRuleObject.put("question", rule.getQuestion());
 				scoringRuleObject.put("description", rule.getDescription());
 				scoringRuleObject.put("scoringDetails", rule.getScoringDetails());
 				scoringRuleObject.put("scoreDesc", rule.getScore());
 				scoringRuleObject.put("deduction", rule.getDeduction());
 				scoringDetailsObject.put("rule_"+(i+1), scoringRuleObject); // 1-indexed key
  			}
 			jsonArray.put("ruleDetailsDesc_"+rindex, scoringDetailsObject);
 			
 			allJsonArray.put(key, jsonArray);
		}

		
		return allJsonArray;
	}

	// 清理 HTML 标签
	private static String cleanHtmlTags(String data) {
		return data.replaceAll("<br/>", "\n")// 替换 <br> 标签为换行符
				.replaceAll("<[^>]*>", "")
				.replaceAll("&nbsp;", "");
	}
	
	public JSONObject getOrderdJSON(String jsonStr){
		Map<String, Object> map = JSON.parseObject(jsonStr, LinkedHashMap.class);
		// 创建有序的 JSONObject
		JSONObject jsonObject = new JSONObject(map);	 
		return jsonObject;
	}
	



}
