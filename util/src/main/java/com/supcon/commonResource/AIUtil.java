package com.supcon.commonResource;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

import java.util.concurrent.TimeUnit;

/**
 * AI工具类
 */
@Component
public class AIUtil {

    //简化连接restful服务器
    private RestTemplate restTemplate;

    private final Logger logger = LoggerFactory.getLogger(AIUtil.class);//当前无效不知为啥
    /**
     * AI阅卷
     * @param total_mark    总分
     * @param q_title       题干
     * @param answer        参考答案
     * @param user_Answer   用户答案
     * @return 获取结果用id,无结果或错误则返回null值
     */
    public String ai_Mark(double total_mark,String q_title,String answer,String user_Answer){

        String url=String.format("http://%s/%s", ai_server_ip, "api/subjective/get_mark");

        String task_id="";

        JSONObject requestData = new JSONObject();

        requestData.put("user_answer", user_Answer);

        requestData.put("question", q_title);

        requestData.put("answer", answer);

        requestData.put("total_mark", total_mark);

        // 构建请求体
        JSONObject requestBody = new JSONObject();

        requestBody.put("data", new JSONArray(){{ add(requestData); }});

        JSONObject response=ai_Restful_Request(requestBody,url);

        if(response.containsKey("task_id")){

            task_id=response.getString("task_id");
        }
        return task_id;
    }
    public String ai_Marks(JSONArray requestData){

        String url=String.format("http://%s/%s", ai_server_ip, "api/subjective/get_mark");

        String task_id="";

        // 构建请求体
        JSONObject requestBody = new JSONObject();

        requestBody.put("data",requestData);

        JSONObject response=ai_Restful_Request(requestBody,url);

        if(response!=null&&response.containsKey("task_id")){

            task_id=response.getString("task_id");
        }
        return task_id;
    }
    public JSONObject ai_Mark_Get(String id){

        String url=String.format("http://%s/%s", ai_server_ip, "api/subjective/get_task_status");

        JSONObject requestData = new JSONObject();

        requestData.put("task_ids", new JSONArray(){{ add(id); }});

        return ai_Restful_Request(requestData,url);

    }
    public JSONObject ai_Restful_Request(JSONObject param,String url){
        logger.info("AI url"+url);
        // 设置请求头
        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        headers.add("accept-language", "zh_CN");

        logger.info("AI param"+param);
        // 创建请求实体
        HttpEntity<JSONObject> requestEntity = new HttpEntity<>(param, headers);
        try {
            // 发起POST请求
            ResponseEntity<JSONObject> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, JSONObject.class);
            // 解析返回结果
            if(responseEntity.getStatusCodeValue() == 200) {

                JSONObject responseBody = responseEntity.getBody();

                if (responseBody != null) {

                    logger.info("AI response"+responseBody);

                    return responseBody;
                }
            }
        } catch (Exception e) {

            logger.error("AI MARK ERROR:"+e.getMessage());
        }
        return null;
    }
    /**
     * 等待生成完毕并返回mark返回值
     * @param taskId 生成任务的ID
     * @return mark值，生成未完成则返回null
     */
    public JSONArray waitForMark(String taskId) {

        int maxRetries = 10; // 设置最大重试次数

        int retryDelay = 3000; // 每次重试的延迟，单位为毫秒

        for (int i = 0; i < maxRetries; i++) {

            JSONObject response = ai_Mark_Get(taskId);
            // 检查是否成功
            if (response != null && response.containsKey("codes")) {

                int code = response.getJSONArray("codes").getIntValue(0);

                if (code == 200) {

                    return response.getJSONArray("data").getJSONArray(0);

                } else if (code == 2001) { // 生成中
                    logger.info("AI任务 ID " + taskId + " 仍在生成中，等待...");
                    try {

                        TimeUnit.MILLISECONDS.sleep(retryDelay); // 等待一段时间再重试
                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        logger.error("线程被中断: " + e.getMessage());
                    }
                } else {
                    logger.error("未知代码: " + code);
                    break;
                }
            } else {
                logger.error("获取AI MARK状态失败，任务 ID: " + taskId);
                break;
            }
        }
        return null; // 如果最大重试次数达到，返回null
    }
    private String ai_server_ip;

    private boolean ai_open=false;
    
	//AI考试是否需要人工复审
	private  boolean  ai_exam_manual_review = false;

    public boolean isAi_open() {
        return ai_open;
    }
    @Value("${ai_open:false}")
    public void setAi_open(boolean ai_open) {
        this.ai_open = ai_open;
    }

    public String getAi_server_ip() {
        return ai_server_ip;
    }

    @Value("${ai_server_ip:'10.16.11.21:8016'}")
    public void setAi_server_ip(String ai_server_ip) {
        this.ai_server_ip = ai_server_ip;
    }
    
    public boolean isAi_exam_manual_review() {
		return ai_exam_manual_review;
	}
    
    @Value("${ai_exam_manual_review:false}")
	public void setAi_exam_manual_review(boolean ai_exam_manual_review) {
		this.ai_exam_manual_review = ai_exam_manual_review;
	}
	public RestTemplate getRestTemplate() {
        return restTemplate;
    }
    @Autowired
    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
}
