package com.supcon.mainFrame.webserver;

import javax.jws.WebService;

import com.alibaba.fastjson.JSONObject;

import io.swagger.annotations.Api;

@WebService
public interface CommonService {
    Boolean subExamScore(String param);
    Boolean subSimVirtualScore(String param);
    String getAllRecordInfo(String param);
    
}
