package com.supcon.trainPano.Controller;


import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.trainPano.Entity.PanoAlarm;
import com.supcon.trainPano.Entity.PanoDeviceNode;
import com.supcon.trainPano.Service.PanoNodeService;
import com.supcon.trainPano.Service.PanoStationService;
import com.supcon.trainWeb.Entity.PanoNode;

@Controller
@RequestMapping("/trainPano/panoSiteStation")
public class PanoStationController {

	@Autowired
	private PanoStationService service;
	@Autowired
	private PanoNodeService panoNodeService;
	
	@ResponseBody
	@RequestMapping(name = "查询现场站数值", value = "/getTags")
	public JSONObject getTags(HttpServletRequest request) throws Exception {
		//传递主机id
		String realip=request.getRemoteAddr();
		Map<String,String> req=new HashMap<>();
		req.put("hostip", realip);
		return service.getOTSTags(req);
	}
	@ResponseBody
	@RequestMapping(name = "现场站位号写值", value = "/setTags", method = RequestMethod.POST)
	public JSONObject setTags(HttpServletRequest request) throws Exception {
		//传递主机id
		JSONObject requestJson=new JSONObject();
		requestJson.put("ip", request.getRemoteAddr());
		requestJson.put("tagList", JSONArray.parseArray(request.getParameter("tagList")));
		return service.executeRPCWriteTag(requestJson);
	}
	@ResponseBody
	@RequestMapping(name = "阀门节点添加", value = "/addValue", method = RequestMethod.POST)
	public JSONObject addNodeInfo(PanoDeviceNode panoNode, String id) throws ParseException {
		
		return panoNodeService.addNodeInfo(panoNode, id,null, null);
	}
	@ResponseBody
	@RequestMapping(name = "阀门节点修改", value = "/updateValue", method = RequestMethod.POST)
	public JSONObject updateNodeInfo(PanoDeviceNode panoNode) {
		return panoNodeService.updateNodeInfo(panoNode, null, null);
	}
	@ResponseBody
	@RequestMapping(name = "新增报警配置", value = "/addAlarm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
	public JSONObject addAlarm(@ModelAttribute PanoAlarm panoAlarm) {
	    return service.addAlarm(panoAlarm);
	}
	@ResponseBody
	@RequestMapping(name = "修改报警配置", value = "/updateAlarm", method = RequestMethod.POST, consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
	public JSONObject updateAlarm(@ModelAttribute PanoAlarm panoAlarm) {
		return service.updateAlarm(panoAlarm);
	}
	@ResponseBody
	@RequestMapping(name = "查询报警配置", value = "/getAlarms", method = RequestMethod.POST)
	public JSONObject queryAlarm(HttpServletRequest request) {
		return service.queryAlarm(request.getParameter("id"));
	}
	@ResponseBody
	@RequestMapping(name = "删除报警配置", value = "/deleteAlarm", method = RequestMethod.POST)
	public JSONObject deleteAlarm(HttpServletRequest request) {
	    JSONArray jsonArray = JSONArray.parseArray(request.getParameter("ids"));
	    return service.deleteAlarm(jsonArray);
	}

}
