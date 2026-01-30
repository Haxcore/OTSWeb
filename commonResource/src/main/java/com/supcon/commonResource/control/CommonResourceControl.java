package com.supcon.commonResource.control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.server.CommonResourceServer;
import com.supcon.commonResource.util.MQSender;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
@Api(value="公共资源管理",tags="公共资源管理")
public class CommonResourceControl {
	
	private CommonResourceServer commonResourceServer;
		
	public CommonResourceServer getCommonResourceServer() {
		return commonResourceServer;
	}

	@Autowired
	public void setCommonResourceServer(CommonResourceServer commonResourceServer) {
		this.commonResourceServer = commonResourceServer;
	}
	@ApiOperation(value="查询字典树")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "parentId", value = "选中的节点id", required = false)
	})
	@RequestMapping(value="/CommonResource/queryDataDictionnaryTree", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryDataDictionnaryTree(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.queryDataDictionnaryTree(request); 
	} 
	
	@RequestMapping(value="/CommonResource/queryResult", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryResult(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.queryResult(request); 
	} 
	
	
	
	@ApiOperation(value="查询字典项")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",value="数据列，请填写['id','name','system','systemtext','Des']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="id",value="字典节点id",required=true,paramType="query")
	})
	@RequestMapping(value="/CommonResource/queryDataDictionnaryItems", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryDataDictionnaryItems(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.queryDataDictionnaryItems(request); 
	}	
	@ApiOperation(value="添加或修改字典项")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentid",value="所属字典项节点id。添加字典项时必填，编辑时不填",required=false,paramType="query"),
	    @ApiImplicitParam(name="name",value="数据项名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="system",value="系统项标识，1标识系统项，0标识非系统项。添加字典项时不填，编辑时必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="desc",value="描述",paramType="query"),
	    @ApiImplicitParam(name="id",value="数据项id。添加字典项时不填，编辑时必填",required=false,paramType="query"),
	})
	@RequestMapping(value="/CommonResource/addOrEditDataDictionnaryItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addOrEditDataDictionnaryItem(HttpServletRequest request,HttpServletResponse response)
	{   
		return 	commonResourceServer.addOrEditDataDictionnaryItem(request); 
	}
	@ApiOperation(value="删除字典项")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="数据项id",required=true,paramType="query"),
	})
	@RequestMapping(value="/CommonResource/deleteDataDictionnaryItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject deleteDataDictionnaryItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.deleteDataDictionnaryItem(request); 
	}
	@ApiOperation(value="查询字典项节点下的所有数据项")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="brandNodeID",value="字典节点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/CommonResource/queryDataDictionnaryItemsByNodeID", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryDataDictionnaryItemsByNodeID(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.queryDataDictionnaryItemsByNodeID(request); 
	}
	@ApiOperation(value="上传封面文件",consumes="multipart/form-data")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="fromFile",value="上传文件",required=true,dataType="file",paramType="form"),
	})
	
	@RequestMapping(value="/CommonResource/donwloadFile", method=RequestMethod.POST)  
	public     @ResponseBody JSONObject donwloadFile( HttpServletRequest request, HttpServletResponse response)  
	{   
		return commonResourceServer.donwloadFile( request,response); 
	} 
	
	
	
	@ApiIgnore
	@RequestMapping(value="/CommonResource/uploadTrainHeadFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadTrainHeadFile(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	commonResourceServer.uploadTrainHeadFile(request, fromFile); 
	}
	@ApiIgnore
	@RequestMapping(value="/CommonResource/downTrainHeadFile", method=RequestMethod.GET)  
	public  @ResponseBody void downTrainHeadFile( HttpServletRequest request,HttpServletResponse response)
	{   
		commonResourceServer.downTrainHeadFile(  request, response);
	} 
	@ApiOperation(value="下载多媒体文件")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="fileUrl",value="文件在服务器中的路径",required=true,paramType="query"),
 	    @ApiImplicitParam(name="fileName",value="文件名",required=true,paramType="query"),
	})
	@RequestMapping(value="/CommonResource/downloadVideoFile", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadVideoFile(HttpServletRequest request) throws IOException{
		
		return commonResourceServer.downloadVideoFile(request);
	}
	@ApiOperation(value="获取版本及国际化信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="currentVersion",value="当前版本号",required=false,paramType="query"),
 	    @ApiImplicitParam(name="languageType",value="当前语言类型,如zh标识中文,en标识英文",required=false,paramType="query"),
	})
	@RequestMapping(value="/CommonResource/checkWebVersion", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject checkWebVersion(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.checkWebVersion(request,response); 
	}
	
	@ApiOperation(value="查询系统中的编号")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",value="数据列，请填写['id','name', 'precode', 'suffixcode', 'example' ,'remark']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/CommonResource/querySystemCode", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querySystemCode(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.querySystemCode(request); 
	}
	
	@ApiOperation(value = "添加或编辑编号")
	@RequestMapping(value="/CommonResource/addOrEditSystemCode", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addOrEditSystemCode(HttpServletRequest request,HttpServletResponse response)
	{   
		return 	commonResourceServer.addOrEditSystemCode(request);
	}
	@ApiOperation(value="查询系统参数设置")
	@RequestMapping(value="/CommonResource/selSystemSetting", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selSystemSetting(HttpServletRequest request,HttpServletResponse response)
	{   
		return 	commonResourceServer.selSystemSetting(request); 
	}
	@ApiOperation(value="保存系统参数设置")
	@RequestMapping(value="/CommonResource/updateSystemSetting", method=RequestMethod.POST)
	public @ResponseBody JSONObject updateSystemSetting(HttpServletRequest request, @RequestParam(value="fromFile1",required=false) MultipartFile fromFile1,
			@RequestParam(value="fromFile2",required=false) MultipartFile fromFile2,@RequestParam(value="fromFile3",required=false) MultipartFile fromFile3)
	{   
		return 	commonResourceServer.updateSystemSetting(request,fromFile1,fromFile2,fromFile3); 
	}
	@ApiOperation(value="获取获取web服务器运营方信息")
	@ApiImplicitParams({
 	})
	@RequestMapping(value="/CommonResource/GetCompanyDetails", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject GetCompanyDetails(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.GetCompanyDetails(request); 
	}
	
	@ApiOperation(value="获取聊天室配置信息")
	@ApiImplicitParams({
 	})
	@RequestMapping(value="/CommonResource/GetWebchatDetails", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject GetWebchatDetails(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.GetWebchatDetails(request); 
	}
	
	@ApiOperation(value="获取openfire配置信息")
	@ApiImplicitParams({
 	})
	@RequestMapping(value="/CommonResource/GetOpenfireServerDetails", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject GetOpenfireServerDetails(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	commonResourceServer.GetOpenfireServerDetails(request); 
	}
	
	@ApiOperation(value="下载Database")
	@RequestMapping(value="/CommonResource/downloadDateBaseFile", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadDateBaseFile(HttpServletRequest request) throws IOException{
		
		return commonResourceServer.downloadDateBaseFile(request);
	}
	
	@ApiOperation(value = "获取选中节点和父节点")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "选中节点的id", required = true)
	})
	@ResponseBody
	@RequestMapping(value="/CommonResource/getParentNode", method=RequestMethod.POST)
	public JSONObject getParentNode(HttpServletRequest request) {
		return commonResourceServer.getParentNode(request);
	}
	
	
	@ApiOperation(value="查询系统首页参数设置")
	@RequestMapping(value="/CommonResource/selSystemPageSetting", method=RequestMethod.POST)
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="student or system",required=false,paramType="query")
 	})	
	public  @ResponseBody JSONObject selSystemPageSetting(HttpServletRequest request,HttpServletResponse response)
	{   
		return 	commonResourceServer.selSystemPageSetting(request); 
	}
	@ApiOperation(value="保存系统首页参数设置")
	@RequestMapping(value="/CommonResource/updateSystemPageSetting", method=RequestMethod.POST)
	@ApiImplicitParams({
		 @ApiImplicitParam(name="data",value="传输的参数json格式",required=true,paramType="query",dataType="String"),
	    @ApiImplicitParam(name="type",value="student or system",required=false,paramType="query",dataType="String ")
 	})	
	public @ResponseBody JSONObject updateSystemPageSetting(HttpServletRequest request)
	{   
		return 	commonResourceServer.updateSystemPageSetting(request); 
	}
	
	@ApiOperation(value="测试消息队列接口")
	@RequestMapping(value="/CommonResource/testMessages", method=RequestMethod.POST)
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="type",value="消息类型",required=false,paramType="query",dataType="String ")
	})	
	public @ResponseBody JSONObject testMessages(HttpServletRequest request)
	{   
		return 	commonResourceServer.testMessages(request); 
	}
	
}
