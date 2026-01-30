package com.supcon.trainPano.Controller;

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
import com.supcon.trainPano.Service.PanoPracticeService;
import com.supcon.trainWeb.Entity.PanoScene;
import com.supcon.trainWeb.Entity.PanoramicTrain;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

@Controller
@RequestMapping("/trainPano/panoPractice")
public class PanoPracticeController {

	@Autowired
	private PanoPracticeService panoPracticeService;
	
	@ResponseBody
	@RequestMapping(name = "创建全景实训", value = "/addPanoPractice", method = RequestMethod.POST)
	public JSONObject addPanoPractice(PanoramicTrain panoramicTrain, @RequestParam(value="fromFile",required=false) MultipartFile[] fromFile) throws Exception {
		return panoPracticeService.addPanoPractice(panoramicTrain, fromFile);
	}
	
	@ResponseBody
	@RequestMapping(name = "编辑实训内容", value = "/updatePanoPractice", method = RequestMethod.POST)
	public JSONObject updatePanoPractice(PanoramicTrain panoramicTrain, @RequestParam(value="fromFile",required=false) MultipartFile[] fromFile) {
		return panoPracticeService.updatePanoPractice(panoramicTrain, fromFile);
	}
	
	@ResponseBody
	@ApiOperation(value="查询单独模块的全景培训")
	@ApiImplicitParam(name="fromType",value="fromCourse:来自于课程;fromCenter:来自于实训中心;fromManager:全景培训模块",required=true,paramType="query")
	@RequestMapping(name = "按条件查询", value = "/getPanoPractice", method = RequestMethod.POST)
	public JSONObject getPanoPractice(HttpServletRequest request,PanoramicTrain panoramicTrain) {
		return panoPracticeService.getPanoPractice(request,panoramicTrain);
	}
	
	@ResponseBody
	@RequestMapping(name = "查看实训详情", value = "/checkPanoPractice", method = RequestMethod.POST)
	public JSONObject checkPanoPractice(String id, String employeeId) {
		return panoPracticeService.checkPanoPractice(id, employeeId);
	}
	
	@ResponseBody
	@RequestMapping(name = "批量删除全景实训", value = "/deletePanoPractice", method = RequestMethod.POST)
	public JSONObject deletePanoPractice(String ids) {
		return panoPracticeService.deletePanoPractice(ids);
	}
	
	@ResponseBody
	@RequestMapping(name = "创建场景", value = "/createPanoScene", method = RequestMethod.POST)
	public JSONObject createPanoScene(HttpServletRequest request, @RequestParam(value = "fromFile", required = true) MultipartFile[] fromFile) {
		return panoPracticeService.createPanoScene(request, fromFile);
	}
	
	@ResponseBody
	@RequestMapping(name = "查询场景", value = "/getPanoScene", method = RequestMethod.POST)
	public JSONObject getPanoScene(String id, String name) {
		return panoPracticeService.getPanoScene(id, name);
	}
	
	@ResponseBody
	@RequestMapping(name = "修改场景", value = "/updatePanoScene", method = RequestMethod.POST)
	public JSONObject updatePanoScene(PanoScene panoScene, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) {
		return panoPracticeService.updatePanoScene(panoScene, fromFile);
	}
	
	@ResponseBody
	@RequestMapping(name = "批量删除场景", value = "/deletePanoScene", method = RequestMethod.POST)
	public JSONObject deletePanoScene(String ids) {
		return panoPracticeService.deletePanoScene(ids);
	}
	
	
	@ApiOperation(value="获取用户收藏的360培训列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="过滤名称",required=false,paramType="form"),
	    @ApiImplicitParam(name="page",value="起始页码",required=true,paramType="form"),
	    @ApiImplicitParam(name="rows",value="每页数量",required=true,paramType="form"),
	})
	@RequestMapping(value="/getCollectRepository", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getCollectRepository(HttpServletRequest request )
	{  
		return	panoPracticeService.getCollectRepository(request); 
	}
	
	@ApiOperation(value="收藏360培训")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="360全景培训id",required=true,paramType="form"),
	})
	@RequestMapping(value="/collection", method=RequestMethod.POST)  
	public @ResponseBody JSONObject collection(HttpServletRequest request )
	{  
		return	panoPracticeService.collection(request); 
	}
	
	@ApiOperation(value="取消收藏360培训")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="360全景培训id",required=true,paramType="form"),
	})
	@RequestMapping(value="/disCollection", method=RequestMethod.POST)  
	public @ResponseBody JSONObject disCollection(HttpServletRequest request )
	{  
		return	panoPracticeService.disCollection(request); 
	}
	
	@ApiOperation(value="发布、停止全景培训")
	@ApiImplicitParam(name="id",value="培训id",required=true,paramType="query")
	@RequestMapping(value="/publishOrStop", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOrStop(HttpServletRequest request )
	{  
		return	panoPracticeService.publishOrStop(request); 
	}
	
	@ApiOperation(value="复制360全景培训")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="全景培训id",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
 		@ApiImplicitParam(name="type",value="请求类型，课程复制填写fromCourse，其他类型不填写",required=true,paramType="query"),
 		@ApiImplicitParam(name="ownerid",value="所属对象id，课程id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/copyPanoTrain", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	copyPanoTrain(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile ) throws Exception
	{  
		return	panoPracticeService.copyPanoTrain(request,fromFile); 
	}

	@ApiOperation(value = "查看所有学员学习状态")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "id", value = "全景培训id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/getLearningInfo", method = RequestMethod.POST)
	public JSONObject getLearningInfo(HttpServletRequest request) {
		return panoPracticeService.getLearningInfo(request);
	}
	
}
