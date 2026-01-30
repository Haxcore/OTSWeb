package com.supcon.otsWeb.control;


import com.alibaba.fastjson.JSONObject;
import com.supcon.otsWeb.server.OtsSimuServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.configuration.ConfigurationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Controller
@Api(value="仿真管理",tags="仿真管理")
public class OtsSimuControl {

	@ApiOperation(value="上传OTS工程文件")
	@RequestMapping(value="/OtsWeb/uploadOTSObject", method=RequestMethod.POST)
	public @ResponseBody JSONObject uploadOTSObject(
			@RequestParam(value = "file", required = true) MultipartFile file,
			HttpServletRequest request) throws IllegalStateException, IOException, ConfigurationException {
		return otsServer.uploadOTSObject(file, request);
	}

	@ApiOperation(value="删除文件")
	@RequestMapping(value="/OtsWeb/deleteOTSObject", method=RequestMethod.POST)
	public @ResponseBody JSONObject deleteOTSObject(
			@RequestParam(value = "id", required = true) String id) throws IllegalStateException, IOException
	{
		return otsServer.deleteOTSObject(id);
	}

	@ApiOperation(value="查询OTS工程")
	@ApiImplicitParams({
			@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Int",paramType="query"),
			@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Int",paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSObjectList", method=RequestMethod.POST)
	public @ResponseBody JSONObject queryOTSObjectList(HttpServletRequest request)
	{
		return otsServer.queryOTSObjectList(request);
	}

	@ApiOperation(value="下载OTS工程")
	@RequestMapping(value="/OtsWeb/downloadOTSObject", method=RequestMethod.POST)
	public @ResponseBody JSONObject downloadOTSObject(
			@RequestParam(value = "id") String id,
			HttpServletResponse response)
	{

		return otsServer.downloadOTSObject(id, "OTS", response, "");
	}

	@ApiOperation(value="传递文件流")
	@RequestMapping(value="/OtsWeb/uploadOTSStream", method=RequestMethod.POST)
	public @ResponseBody ResponseEntity<byte[]> uploadOTSStream(
			@RequestParam(value = "id") String id,
			HttpServletResponse response) throws IOException
	{
		return otsServer.uploadOTSStream(id);
	}




	@ApiOperation(value="新增仿真任务")
	@RequestMapping(value="/OtsWeb/addSimilarTask", method=RequestMethod.POST)
	public @ResponseBody JSONObject addSimilarTask(
			@RequestParam(value = "name", required = true) String name,
			@RequestParam(value = "templateId", required = true) String templateId,
			@RequestParam(value = "taskId") String taskId,
			HttpServletRequest request) throws IllegalStateException, IOException
	{
		return otsServer.addSimilarTask(name, templateId, request);
	}

	@ApiOperation(value="删除仿真任务")
	@RequestMapping(value="/OtsWeb/deleteSimilarTask", method=RequestMethod.POST)
	public @ResponseBody JSONObject deleteSimilarTask(
			@RequestParam(value = "id", required = true) String id,
			@RequestParam(value = "templateId", required = true) String templateId) throws IllegalStateException, IOException
	{
		return otsServer.deleteSimilarTask(id, templateId);
	}

	@ApiOperation(value="查询仿真任务")
	@ApiImplicitParams({
			@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Int",paramType="query"),
			@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Int",paramType="query"),
			@ApiImplicitParam(name = "name", value = "仿真任务名称", required = false, paramType = "query"),
			@ApiImplicitParam(name = "forStudent", value = "是否为学员端，1——学员端，只返回当前人员数据", required = true, paramType = "query"),
	})
	@RequestMapping(value="/OtsWeb/querySimilarTask", method=RequestMethod.POST)
	public @ResponseBody JSONObject querySimilarTask(HttpServletRequest request)
	{
		return otsServer.querySimilarTask(request);
	}

	@ApiOperation(value="新增仿真培训模板")
	@RequestMapping(value="/OtsWeb/addOTSTrainTemplate", method=RequestMethod.POST)
	public @ResponseBody JSONObject addOTSTrainTemplate(HttpServletRequest request) throws IllegalStateException, IOException
	{
		return otsServer.addOTSTrainTemplate(request);
	}

	@ApiOperation(value="删除仿真培训模板")
	@RequestMapping(value="/OtsWeb/deleteOTSTrainTemplate", method=RequestMethod.POST)
	public @ResponseBody JSONObject deleteOTSTrainTemplate(
			@RequestParam(value = "id", required = true) String id,
			@RequestParam(value = "otsProjectId", required = true) String otsProjectId) throws IllegalStateException, IOException
	{
		return otsServer.deleteOTSTrainTemplate(id, otsProjectId);
	}

	@ApiOperation(value = "删除仿真培训模板人员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "仿真任务模板id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "employeeIds", value = "人员id数组", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/OtsWeb/deleteOTSTrainTemplateMember", method = RequestMethod.POST)
	public JSONObject deleteOTSTrainTemplateMember(HttpServletRequest request) {
		return otsServer.deleteOTSTrainTemplateMember(request);
	}

	@ApiOperation(value="查询OTS工程模板")
	@ApiImplicitParams({
			@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Int",paramType="query"),
			@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Int",paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSTrainTemplate", method=RequestMethod.POST)
	public @ResponseBody JSONObject queryOTSTrainTemplate(HttpServletRequest request)
	{
		return otsServer.queryOTSTrainTemplate(request);
	}



	@ApiOperation(value="查询安装包")
	@RequestMapping(value="/OtsWeb/queryInstallSoftware", method=RequestMethod.POST)
	public @ResponseBody JSONObject queryInstallSoftware(HttpServletRequest request)
	{
		return otsServer.queryInstallSoftware(request);
	}


	@ApiOperation(value="上传OTS安装包")
	@RequestMapping(value="/OtsWeb/uploadInstallFile", method=RequestMethod.POST)
	public @ResponseBody JSONObject uploadInstallFile(
			@RequestParam(value = "file", required = true) MultipartFile file,
			@RequestParam(value="type", required = true) String type,
			@RequestParam(value="fileName", required = true) String fileName,
			@RequestParam(value="index", required = true) Integer index,
			@RequestParam(value="totalChunks", required = true) Integer totalChunks,
			@RequestParam(value="fileId", required = true) String fileId,
			HttpServletRequest request) throws IllegalStateException, IOException
	{
		return otsServer.uploadInstallFile(file, type, fileName, index, totalChunks, fileId, request);
	}

	@ApiOperation(value="删除OTS安装包")
	@RequestMapping(value="/OtsWeb/deleteInstallFile", method=RequestMethod.POST)
	public @ResponseBody JSONObject deleteInstallFile(
			@RequestParam(value="id", required = true) String id,
			@RequestParam(value="softId", required = true) String softId,
			HttpServletRequest request) throws IllegalStateException, IOException
	{
		return otsServer.deleteInstallFile(id, softId);
	}


	@ApiOperation(value="下载OTS安装包")
	@RequestMapping(value="/OtsWeb/downloadOtsSoftware", method=RequestMethod.POST)
	public @ResponseBody ResponseEntity<byte[]> downloadOtsSoftware(
			@RequestParam(value="id", required = true) String id,
			@RequestParam(value="fileName", required = true) String fileName,
			HttpServletResponse reqResponse) throws IOException
	{
		return otsServer.downloadOtsSoftware(id, fileName);
	}

	@ApiOperation(value="下载OTS安装包")
	@RequestMapping(value="/OtsWeb/getDownloadOtsSoftware", method=RequestMethod.GET)
	public @ResponseBody ResponseEntity<InputStreamResource> getDownloadOtsSoftware(HttpServletRequest request) throws IOException
	{
		return otsServer.getDownloadOtsSoftware(request);
	}


	@ApiOperation(value="上传OTSWeb包")
	@RequestMapping(value="/OtsWeb/uploadOTSBack", method=RequestMethod.POST)
	public @ResponseBody JSONObject uploadOTSBack(
			@RequestParam(value = "file", required = true) MultipartFile file,
			HttpServletRequest request) throws IllegalStateException, IOException
	{
		return otsServer.uploadOTSBack(file, request);
	}

	@ApiOperation(value="删除OTSWeb包")
	@RequestMapping(value="/OtsWeb/deleteOTSBack", method=RequestMethod.POST)
	public @ResponseBody JSONObject deleteOTSBack(
			@RequestParam(value = "id", required = true) String id) throws IllegalStateException, IOException
	{
		return otsServer.deleteOTSBack(id);
	}

	@ApiOperation(value="查询OTSWeb包")
	@ApiImplicitParams({
			@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Int",paramType="query"),
			@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Int",paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSBack", method=RequestMethod.POST)
	public @ResponseBody JSONObject queryOTSBack(HttpServletRequest request)
	{
		return otsServer.queryOTSBack(request);
	}

	@ApiOperation(value="回滚OTSWeb版本")
	@RequestMapping(value="/OtsWeb/downloadOTSBack", method=RequestMethod.POST)
	public @ResponseBody JSONObject downloadOTSBack(@RequestParam(value = "id") String id, HttpServletResponse response) throws IOException
	{
		return otsServer.downloadOTSBack(id);
	}

	private OtsSimuServer otsServer;
	public OtsSimuServer getOtsServer() {
		return otsServer;
	}
	@Autowired
	public void setOtsServer(OtsSimuServer otsSimuServer) {
		this.otsServer = otsSimuServer;
	}

	
}
