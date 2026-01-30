package com.supcon.otsWeb.control;


import com.alibaba.fastjson.JSONObject;
import com.supcon.otsWeb.server.OtsServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
 
@Controller
@Api(value="教师站管理",tags="教师站管理")
public class OtsWebControl {

	@ApiOperation(value="添加或修改服务器节点")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="服务节点id-修改时必填",required=false,paramType="query"),
 	    @ApiImplicitParam(name="code",value="节点编号",required=true,paramType="query"),
 	    @ApiImplicitParam(name="ip",value="服务器url",required=true,paramType="query"),
 	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/addOrEditNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   addOrEditNode(HttpServletRequest request )
	{  
		return 	otsServer.addOrEditNode(request ); 
	}
	@ApiOperation(value="删除服务器节点")
	@ApiImplicitParam(name="ids",value="节点id",required=true,paramType="body",example = "['id1','id2','id3']")
	@RequestMapping(value="/OtsWeb/delNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject   delNode(HttpServletRequest request )
	{  
		 return	otsServer.delNode(request ); 
	}
	@ApiOperation(value="查询服务器节点")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id', 'name','code', 'ip', 'remark' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "code",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryOtsNode", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryRemoteNode(HttpServletRequest request )
	{  
		return	otsServer.queryRemoteNode(request ); 
	} 
	@ApiOperation(value="OTS成绩查询")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','start','end','name','code','stationNo','km','project','totalScore','score','examno','pecent']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	 	@ApiImplicitParam(name="project",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="employee",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="dep",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	    @ApiImplicitParam(name="visitor",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="company",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	 	@ApiImplicitParam(name="km",value="科目名称",required=false,paramType="query"),
	 	@ApiImplicitParam(name="examno",value="场次",required=false,paramType="query"),
	 	@ApiImplicitParam(name="start",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="end",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOtsScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOtsScore(HttpServletRequest request )
	{  
		return	otsServer.queryOtsScore(request ); 
	} 
	@ApiOperation(value="OTS成绩分布查询")
	@ApiImplicitParams({
	 	@ApiImplicitParam(name="project",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="employee",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="dep",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	    @ApiImplicitParam(name="visitor",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="company",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	 	@ApiImplicitParam(name="km",value="科目名称",required=false,paramType="query"),
	 	@ApiImplicitParam(name="start",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="end",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSDistributeScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSDistributeScore(HttpServletRequest request )
	{  
		return	otsServer.queryOTSDistributeScore(request ); 
	} 
	@ApiOperation(value="查询OTS工程信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSProject", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSProject(HttpServletRequest request )
	{  
		return	otsServer.queryOTSProject(request ); 
	} 
	@ApiIgnore
	@ApiOperation(value="查询OTS主机状态列表信息")
	@RequestMapping(value="/OtsWeb/queryHostList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryHostList(HttpServletRequest request )
	{  
		return	otsServer.queryHostList(request ); 
	} 
	@ApiOperation(value="查询OTS成绩对比统计")
	@ApiImplicitParams({
	 	@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="otsNodeID",value="服务节点id",required=true,paramType="query"),
	 	@ApiImplicitParam(name="subjectID",value="科目名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="startTime",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="endTime",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryComparison", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryComparison(HttpServletRequest request )
	{  
		return	otsServer.queryComparison(request ); 
	} 
	@ApiOperation(value="查询OTS工程科目")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id', 'name' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryOTSSubject", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSSubject(HttpServletRequest request )
	{  
		return	otsServer.queryOTSSubject(request ); 
	} 
	@ApiOperation(value="查询OTS错题统计信息")
	@ApiImplicitParams({
	 	@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="otsNodeID",value="服务节点id",required=true,paramType="query"),
	 	@ApiImplicitParam(name="subjectID",value="科目名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="startTime",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="endTime",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryMistakeConclusion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMistakeConclusion(HttpServletRequest request )
	{  
		return	otsServer.queryMistakeConclusion(request ); 
	} 
	
	
	@ApiOperation(value="OTS成绩查询详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="rid",value="考试记录ID",required=true,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOtsScoreDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOtsScoreDetail(HttpServletRequest request )
	{  
		return	otsServer.queryOtsScoreDetail(request ); 
	} 
	
	@ApiOperation(value="导出教师站成绩查询报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','start','end','name','code','stationNo','km','project','totalScore','score','examno','pecent']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	 	@ApiImplicitParam(name="project",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="employee",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="dep",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	    @ApiImplicitParam(name="visitor",value="成员名称",example = "zy,yc",required=false,paramType="query"),
	    @ApiImplicitParam(name="company",value="部门",example = "C2:开发,D44:仿真开发",required=false,paramType="query"),
	 	@ApiImplicitParam(name="km",value="科目名称",required=false,paramType="query"),
	 	@ApiImplicitParam(name="start",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="end",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/exportTrainNodeScore", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainNodeScore(HttpServletRequest request) throws IOException{
		return otsServer.exportTrainNodeScore(request);
	}
	
	@ApiOperation(value="导出教师站成绩查询报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	 	@ApiImplicitParam(name="otsnodeid",value="服务节点id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/OtsWeb/exportTrainNodeScoreDetail", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainNodeScoreDetail(HttpServletRequest request) throws IOException{
		return otsServer.exportTrainNodeScoreDetail(request);
	}
	
	
	@ApiOperation(value="查询云培训中OTS下的所有工程信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="projectName",value="工程名称",required=false,paramType="query"),
 	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id', 'name' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryCloudOTSAllProject", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCloudOTSAllProject(HttpServletRequest request )
	{  
		return	otsServer.queryCloudOTSAllProject(request ); 
	}
	
	@ApiOperation(value="查询云培训中OTS下指定工程的科目信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 	    @ApiImplicitParam(name="km",value="科目名称",required=false,paramType="query"),
 	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id', 'name' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryCloudOTSAllSubject", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCloudOTSAllSubject(HttpServletRequest request )
	{  
		return	otsServer.queryCloudOTSAllSubject(request ); 
	}
	
	/*查询HMI工程列表*/
 	@ApiOperation(value="查询HMI工程列表")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc，降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "id",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryOTSHMIList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSHMIList(HttpServletRequest request )
	{  
		return	otsServer.queryOTSHMIList(request); 
	}
 	
 	
 	/*获取实时OTS成绩*/
 	@ApiOperation(value="获取实时OTS成绩")
	@RequestMapping(value="/OtsWeb/querySynOTSScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject querySynOTSScore(HttpServletRequest request )
	{  
		return	otsServer.querySynOTSScore(request); 
	}
 	
	/*推送学员成绩*/
	@ApiOperation(value="推送学员成绩")
	@ApiImplicitParams({
  		@ApiImplicitParam(name="data",value="学员data",required=true,paramType="query"),
  	})
	@RequestMapping(value="/OtsWeb/pushOTSScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject pushOTSScore(HttpServletRequest request,HttpServletResponse response,@RequestBody @Nullable Map<String,Object> info )
	{  
		return	otsServer.pushOTSScore(request,info); 
	}
	
	
	@ApiOperation(value="OTS培训汇总统计")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','name','code','studyTimes','trainTimes','totalTimes','totalUseTime','totalBrowseTime','totalTrainTime','avgScore','avgPecent']",
				readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
  	    @ApiImplicitParam(name="employeeid",value="成员id",required=false,paramType="query"),
	 	@ApiImplicitParam(name="start",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="end",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/queryOTSTrainStatics", method=RequestMethod.POST)
	public @ResponseBody JSONObject queryOTSTrainStatics(HttpServletRequest request )
	{  
		return	otsServer.queryOTSTrainStatics(request ); 
	} 
	
	@ApiOperation(value="导出OTS培训汇总统计")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','name','code','studyTimes','trainTimes','totalTimes','totalUseTime','totalBrowseTime','totalTrainTime','avgScore','avgPecent']",
				readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
  	    @ApiImplicitParam(name="employeeid",value="成员id",required=false,paramType="query"),
	 	@ApiImplicitParam(name="start",value="开始时间",example = "2021-04-12",required=false,paramType="query"),
	 	@ApiImplicitParam(name="end",value="结束时间",example = "2021-04-12",required=false,paramType="query"),
	})
	@RequestMapping(value="/OtsWeb/exportOTSTrainStatics", method=RequestMethod.POST)
	public ResponseEntity<byte[]> exportOTSTrainStatics(HttpServletRequest request) throws IOException{
		return otsServer.exportOTSTrainStatics(request);
	}

	@ApiOperation(value = "查询浏览记录详情")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
					defaultValue = "['id', 'name', 'code', 'startTime', 'endTime']"),
			@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "id", value = "人员id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/OtsWeb/getEmployeeBrowseDetail", method = RequestMethod.POST)
	public JSONObject getEmployeeBrowseDetail(HttpServletRequest request) {
		return otsServer.getEmployeeBrowseDetail(request);
	}
	
	@ApiOperation(value="查询伯努利培训成绩页面")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id', 'name','code', 'start', 'end','useTime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "startTime",required=true,paramType="query")
	})
	@RequestMapping(value="/OtsWeb/queryBnlOtsScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryBnlOtsScore(HttpServletRequest request )
	{  
		return	otsServer.queryBnlOtsScore(request ); 
	}

	@ApiOperation(value = "导出伯努利仿真成绩查询")
	@RequestMapping(value = "/OtsWeb/exportBnlOtsScore", method = RequestMethod.POST)
	public ResponseEntity<byte[]> exportBnlOtsScore(HttpServletRequest request) {
		return otsServer.exportBnlOtsScore(request);
	}
	
	
	
	private OtsServer otsServer;
	

	
	public OtsServer getOtsServer() {
		return otsServer;
	}
	@Autowired
	public void setOtsServer(OtsServer otsServer) {
		this.otsServer = otsServer;
	}
	
	
}
