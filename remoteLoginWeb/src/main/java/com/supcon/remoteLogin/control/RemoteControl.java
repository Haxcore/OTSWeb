package com.supcon.remoteLogin.control;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.remoteLogin.server.RemoteLoginServer;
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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

@Controller
@Api(value="云培训管理",tags="云培训管理")
public class RemoteControl {
	@ApiOperation(value="添加或修改云培训节点信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="code",value="节点编码",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="节点编码",required=true,paramType="query"),
		@ApiImplicitParam(name="url",value="节点url-需要通过url正则验证",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="工厂或者云培训",defaultValue = "1",required=true,paramType="query"),
		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	})
	@OperationLog(opModule = "2000_1",operType = "x_0772",operDesc = "")
	@RequestMapping(value="/Remote/addOrEditNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   addOrEditNode(HttpServletRequest request )
	{  
		return 	remoteLoginServer.addOrEditNode(request ); 
	}
	@ApiOperation(value="删除云培训节点")
	@ApiImplicitParam(name="ids",value="节点id",required=true,paramType="query",allowMultiple = true,example = "['id1','id2','id3']")
	@OperationLog(opModule = "2000_1",operType = "x_0773",operDesc = "")
	@RequestMapping(value="/Remote/delNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   delNode(HttpServletRequest request )
	{  
		 return	remoteLoginServer.delNode(request ); 
	}
	@ApiOperation(value="查询云培训节点")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",defaultValue = "1",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",defaultValue = "30",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id', 'name','code', 'url', 'remark' ]",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "code",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="查看工厂或者云培训",defaultValue = "1",required=true,paramType="query"),
	})
	@RequestMapping(value="/Remote/queryRemoteNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryRemoteNode(HttpServletRequest request )
	{  
		return	remoteLoginServer.queryRemoteNode(request ); 
	} 
	@ApiOperation(value="接收远程虚拟机心跳包")
	@ApiImplicitParams({
		@ApiImplicitParam(name="Codes",value="节点编码code",example ="code1,code2,code3" ,required=true,paramType="query"),
		@ApiImplicitParam(name="Activity",value="活跃状态",dataType="Boolean",defaultValue = "true",required=true,paramType="query"),
			@ApiImplicitParam(name = "RemoteRecordId", value = "培训记录id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "code", value = "节点编码", required = true, paramType = "query"),
			@ApiImplicitParam(name = "endTime", value = "浏览时间", required = false, paramType = "query")
	})
	@RequestMapping(value="/Remote/acceptRemoteHeartPackage", method=RequestMethod.POST)  
	public @ResponseBody JSONObject acceptRemoteHeartPackage(HttpServletRequest request )
	{  
		return	remoteLoginServer.acceptRemoteHeartPackage(request ); 
	} 
	@ApiOperation(value="检查远程虚拟机活跃状态")
	@ApiImplicitParam(name="id",value="节点id",required=false,paramType="query")
	@OperationLog(opModule = "2000_1",operType = "x_0774",operDesc = "")
	@RequestMapping(value="/Remote/checkActivityState", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkActivityState(HttpServletRequest request )
	{  
		return	remoteLoginServer.checkActivityState(request ); 
	}
	
	@ApiOperation(value="查询远程跳转服务器站点列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",defaultValue = "1",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",defaultValue = "30",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id', 'name','code', 'rip', 'rport', 'remark' ]",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "code",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Remote/queryJumpServerNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryJumpServerNode(HttpServletRequest request )
	{  
		return	remoteLoginServer.queryJumpServerNode(request ); 
	}
	
	@ApiOperation(value="添加或修改跳转服务器站点信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="code",value="节点编码",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="节点编码",required=true,paramType="query"),
		@ApiImplicitParam(name="rip",value="跳转服务器站点ip",required=true,paramType="query"),
		@ApiImplicitParam(name="rport",value="跳转服务器站点端口号",required=true,paramType="query"),
		@ApiImplicitParam(name="ip",value="跳转服务器站点ip",required=true,paramType="query"),
 		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	})
	@OperationLog(opModule = "2000_1",operType = "x_0775",operDesc = "")
	@RequestMapping(value="/Remote/addOrEditJumpServerNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   addOrEditJumpServerNode(HttpServletRequest request )
	{  
		return 	remoteLoginServer.addOrEditJumpServerNode(request ); 
	}
	
	@ApiOperation(value="删除跳转服务器站点")
	@ApiImplicitParam(name="ids",value="节点id",required=true,paramType="query",allowMultiple = true,example = "['id1','id2','id3']")
	@OperationLog(opModule = "2000_1",operType = "x_0776",operDesc = "")
	@RequestMapping(value="/Remote/delJumpServerNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delJumpServerNode(HttpServletRequest request )
	{  
		 return	remoteLoginServer.delJumpServerNode(request ); 
	}
	
	@RequestMapping(value="/Remote/getPushAuth", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getPushAuth(HttpServletRequest request )
	{  
		return 	remoteLoginServer.getPushAuth(request ); 
	}
	@RequestMapping(value="/Remote/getRoomState", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getRoomState(HttpServletRequest request )
	{  
		return 	remoteLoginServer.getRoomState(request ); 
	}
	@RequestMapping(value="/Remote/createRoom", method=RequestMethod.POST)  
	public @ResponseBody JSONObject createRoom(HttpServletRequest request )
	{  
		return 	remoteLoginServer.createRoom(request ); 
	}
	@RequestMapping(value="/Remote/selRemoteNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selRemoteNode(HttpServletRequest request )
	{  
		return 	remoteLoginServer.selRemoteNode(request); 
	}
	
	@ApiOperation(value="查询空闲状态的虚拟机站地址")
	@ApiImplicitParam(name="type",value="类型（forstudent:获取学员站 ,forteacher：获取教师站）",required=false,paramType="query",example = "forstudent")
	@OperationLog(opModule = "2000_1",operType = "x_0777",operDesc = "")
 	@RequestMapping(value="/Remote/getFreeRemoteNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getFreeRemoteNode(HttpServletRequest request )
	{  
		return 	remoteLoginServer.getFreeRemoteNode(request); 
	}	
	
	@ApiOperation(value="批量修改虚拟机中服务器的地址")
	@ApiImplicitParams({
		@ApiImplicitParam(name="preUrl",value="服务器地址前缀",required=true,paramType="query"),
		@ApiImplicitParam(name="ids",value="待修改的虚拟机节点id",required=true,paramType="query"), 
	})
 	@RequestMapping(value="/Remote/batchUpdateRemotePreUrl", method=RequestMethod.POST)  
	public @ResponseBody JSONObject batchUpdateRemotePreUrl(HttpServletRequest request )
	{  
		return 	remoteLoginServer.batchUpdateRemotePreUrl(request); 
	}	
	
	@ApiOperation(value="下载云培训导入模板")
	@RequestMapping(value="/Remote/downloadModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException
	{  
		return	remoteLoginServer.downloadModule(request); 
	}
	
	@ApiOperation(value="导出云培训站点信息")
	@RequestMapping(value="/Remote/exportCloudTrainingDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportEmployeesDataFile(HttpServletRequest request ) throws IOException
	{  
		return	remoteLoginServer.exportCloudTrainingDataFile(request ); 
	}
	
	@ApiOperation(value="导入云培训站点信息")
	@RequestMapping(value="/Remote/importCloudTrainingDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importDepartmentsDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	remoteLoginServer.importCloudTrainingDataFile(fromFile,request ); 
	}
	
	@ApiOperation(value="进入云培训虚拟机")
	@ApiImplicitParams({
		@ApiImplicitParam(name="code",value="节点编码code",example ="code1" ,required=true,paramType="query"),
 	})
	@RequestMapping(value="/Remote/enterRemoteStation", method=RequestMethod.POST)  
	public @ResponseBody JSONObject enterRemoteStation(HttpServletRequest request )
	{  
		return	remoteLoginServer.enterRemoteStation(request ); 
	}

	@ApiOperation(value = "离开云培训虚拟机")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "code", value = "节点编码code", example = "code1", required = true, paramType = "query"),
	})
//	@OperationLog(opModule = "2000_1", operType = "x_0825", operDesc = "")
	@ResponseBody
	@RequestMapping(value = "/Remote/removeRemoteStation", method = RequestMethod.POST)
	public JSONObject removeRemoteStation(HttpServletRequest request) {
		return remoteLoginServer.removeRemoteStation(request);
	}
	
	
	@ApiOperation(value="查询云培训的高级设置信息")
	@RequestMapping(value="/Remote/selRemoteAdvSetting", method=RequestMethod.POST)
	public  @ResponseBody JSONObject selRemoteAdvSetting(HttpServletRequest request,HttpServletResponse response)
	{   
		return 	remoteLoginServer.selRemoteAdvSetting(request); 
	}

	
	@ApiOperation(value="更新云培训的高级设置信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="openOnlineCheck",value="是否开启云培训时长检测功能",required=true,paramType="query"),
		@ApiImplicitParam(name="maxReminderTime",value="最大空闲时间",required=true,paramType="query"),
		@ApiImplicitParam(name="maxNoResponseTime",value="最大提醒无响应时间",required=true,paramType="query"),
	})
	@RequestMapping(value="/Remote/updateRemoteAdvInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   updateRemoteAdvInfo(HttpServletRequest request )
	{  
		return 	remoteLoginServer.updateRemoteAdvInfo(request ); 
	}
	
	@ApiOperation(value="查询云培训站点的历史使用记录")
	@ApiImplicitParams({
		@ApiImplicitParam(name="nodeId",value="云培训站点id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页号",defaultValue = "1",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",defaultValue = "30",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="['id','name','code','startTime','endTime','allTime']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "startTime",required=true,paramType="query"),
 	})
 	@RequestMapping(value="/Remote/queryRemoteNodeHistory", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryRemoteNodeHistory(HttpServletRequest request )
	{  
		return 	remoteLoginServer.queryRemoteNodeHistory(request); 
	}

	@ApiOperation(value = "预约学员机站点")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "remoteNodeId", value = "学员机站点id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "employeeId", value = "预约人id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "employeeCode", value = "预约人编码", required = true, paramType = "query"),
			@ApiImplicitParam(name = "employeeName", value = "预约人名称", required = true, paramType = "query"),
			@ApiImplicitParam(name = "reserveStartTime", value = "预约开始时间", required = true, paramType = "query"),
			@ApiImplicitParam(name = "reserveEndTime", value = "预约结束时间", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/Remote/addRemoteNodeReserve", method = RequestMethod.POST)
	public JSONObject addRemoteNodeReserve(HttpServletRequest request) {
		return remoteLoginServer.addRemoteNodeReserve(request);
	}

	@ApiOperation(value = "批量取消预约")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "预约id数组", required = true)
	})
	@ResponseBody
	@RequestMapping(value = "/Remote/deleteRemoteNodeReserve", method = RequestMethod.POST)
	public JSONObject deleteRemoteNodeReserve(HttpServletRequest request) {
		return remoteLoginServer.deleteRemoteNodeReserve(request);
	}

	@ApiOperation(value = "学员预约信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "remoteNodeCode", value = "学员机编码", required = true, paramType = "query"),
			@ApiImplicitParam(name = "remoteNodeName", value = "学员机名称", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/Remote/queryMyReserveInfo", method = RequestMethod.POST)
	public JSONArray queryMyReserveInfo(HttpServletRequest request) {
		return remoteLoginServer.queryMyReserveInfo(request);
	}

	@ApiOperation(value = "学员机预约信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "学员机id数组", required = true)
	})
	@ResponseBody
	@RequestMapping(value = "/Remote/queryRemoteNodeReserveInfo", method = RequestMethod.POST)
	public JSONArray queryRemoteNodeReserveInfo(HttpServletRequest request) {
		return remoteLoginServer.queryRemoteNodeReserveInfo(request);
	}
	
	
	private RemoteLoginServer remoteLoginServer;
	
	@Autowired
	public void setRemoteLoginServer(RemoteLoginServer remoteLoginServer)
	{
		this.remoteLoginServer = remoteLoginServer;
	}
	
	public RemoteLoginServer getRemoteLoginServer( )
	{
		return this.remoteLoginServer ;
	}
	
}
