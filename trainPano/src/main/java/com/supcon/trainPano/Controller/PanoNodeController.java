package com.supcon.trainPano.Controller;

import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainPano.Service.PanoNodeService;
import com.supcon.trainWeb.Entity.PanoNode;
import com.supcon.trainWeb.Entity.PanoramicTrain;
import com.supcon.trainWeb.Entity.PanoramicTrainAnswer;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import springfox.documentation.annotations.ApiIgnore;

@Controller
@RequestMapping("/trainPano/panoNode")
//@Api(value="信息点", tags="信息点")
public class PanoNodeController {

	@Autowired
	private PanoNodeService panoNodeService;
	
	@ResponseBody
	@RequestMapping(name = "新增节点", value = "/addNodeInfo", method = RequestMethod.POST)
	public JSONObject addNodeInfo(PanoNode panoNode, String id, @RequestParam(value="fromFile",required=false) MultipartFile[] fromFile, 
			@RequestParam(value="video",required=false) MultipartFile video) throws ParseException {
		return panoNodeService.addNodeInfo(panoNode, id, fromFile, video);
	}
	
	@ResponseBody
	@RequestMapping(name = "查询节点信息", value = "/getNodeInfo", method = RequestMethod.POST)
	public JSONObject getNodeInfo(String id) {
		return panoNodeService.getNodeInfo(id);
	}
	
	@ResponseBody
	@RequestMapping(name = "修改节点信息", value = "/updateNodeInfo", method = RequestMethod.POST)
	public JSONObject updateNodeInfo(PanoNode panoNode, @RequestParam(value = "video", required = false) MultipartFile video, 
			@RequestParam(value = "fromFile", required = false) MultipartFile[] fromFile) {
		return panoNodeService.updateNodeInfo(panoNode, video, fromFile);
	}
	
	@ResponseBody
	@RequestMapping(name = "删除节点", value = "/deleteNodeInfo", method = RequestMethod.POST)
	public JSONObject deleteNodeInfo(String id) {
		return panoNodeService.deleteNodeInfo(id);
	}
	
	@ResponseBody
	@RequestMapping(name = "查询题目信息", value = "/getExaminationInfo", method = RequestMethod.POST)
	public JSONObject getExaminationInfo(String ids) {
		return panoNodeService.getExaminationInfo(ids);
	}
	
	@ResponseBody
	@RequestMapping(name = "克隆题目", value = "/copyExaminationQuestions", method = RequestMethod.POST)
	public JSONObject copyExaminationQuestions(String ids) {
		return panoNodeService.copyExaminationQuestions(ids);
	}
	
	@ResponseBody
	@RequestMapping(name = "提交答案", value = "/submitAnswers", method = RequestMethod.POST)
	public JSONObject submitAnswers(HttpServletRequest request, PanoramicTrainAnswer panoramicTrainAnswer, String panoramicTrainId, String panoNodeId, String taskId) {
		return panoNodeService.submitAnswers(request, panoramicTrainAnswer, panoramicTrainId, panoNodeId, taskId);
	}
	
	@ResponseBody
	@RequestMapping(name = "获取答题记录", value = "/getAnswerRecord", method = RequestMethod.POST)
	public JSONObject getAnswerRecord(String eid, String panoNodeId) {
		return panoNodeService.getAnswerRecord(eid, panoNodeId);
	}
	
	@ApiOperation(value="上传文件")
	@ResponseBody
	@RequestMapping(name = "上传文件",value="/uploadPanoFile", method=RequestMethod.POST)  
	public JSONObject uploadPanoFile(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	panoNodeService.uploadPanoFile(request, fromFile); 
	}
	
}
