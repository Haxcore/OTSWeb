package com.supcon.trainWeb.Control;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.TemplateServer;

@Controller
@RequestMapping(value = "/template")
public class TemplateControl {
    
    @Autowired
    private TemplateServer templateServer;
    
    @RequestMapping(value="/recordTemplate")  
    public @ResponseBody JSONObject recordTemplate(HttpServletRequest request,@RequestHeader Map<String,String> map)
    {  
        return  templateServer.recordTemplate(request); 
    }
    @RequestMapping(value="/recordTemplateView")  
    public @ResponseBody JSONObject recordTemplateView(HttpServletRequest request,@RequestHeader Map<String,String> map)
    {  
        return  templateServer.recordTemplateView(request); 
    }
}
