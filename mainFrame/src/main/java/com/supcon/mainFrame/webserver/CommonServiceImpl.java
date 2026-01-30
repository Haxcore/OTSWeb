package com.supcon.mainFrame.webserver;


import javax.jws.WebService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.mainFrame.server.MediatorServer;

 
@Service
@WebService(endpointInterface = "com.supcon.mainFrame.webserver.CommonService")
public class CommonServiceImpl implements CommonService {
 
	@Autowired
	MediatorServer mediatorServer;
	
	/**
	 *参数: {
		 		courseid:”XXX”,
		 		examid:”XXXX”, 
			 	userID:”XXXX”, 
			 	ispass:”1”, 
			 	examtime:”XXXX”,
			 	score:”90”},
				Courseid:课程id
				Examid:仿真考试id
				userID:用户id,
				Ispass:是否通过考试 : 通过1, 不通过： 0
				Examtime：考试提交时间
			}
	 */
	@Override
	public Boolean subExamScore(String jsonString) {
		//获取考试回调的成绩信息
		JSONObject param=JSON.parseObject(jsonString);
		
		return mediatorServer.getTrainWebServer().subExamScore(param);
	}

	/**
	 *提交半实物仿真成绩
	 */
	@Override
	public Boolean subSimVirtualScore(String jsonString) {
		// 获取半实物仿真返回的成绩数据默认为double类型
		JSONObject param=JSON.parseObject(jsonString);
		
		return mediatorServer.getTrainWebServer().subSimVirtualScore(param);
	}

	@Override
	public String getAllRecordInfo(String param) {
		
		return mediatorServer.getTrainWebServer().getAllRecordInfo(param).toJSONString();
	}

}