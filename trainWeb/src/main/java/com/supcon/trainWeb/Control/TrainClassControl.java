package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Server.TrainClassServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.Set;

@Api(value="班级管理接口",tags="班级管理接口")
@RestController
public class TrainClassControl {
	@Autowired
	public TrainClassServer trainClassServer;
	
	@ApiOperation(value="新建或修改课程",response = JSONObject.class)
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="typeid",value="类型id",required=true,paramType="query"),
		@ApiImplicitParam(name="isopen",value="是否开放0不开放 1开放", defaultValue = "0",dataType="int",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
		@ApiImplicitParam(name="goal",value="目标",required=false,paramType="query"),
		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/addOrEditTrainClass", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditTrainClass(HttpServletRequest request,@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	trainClassServer.addOrEditTrainClass(request,fromFile); 
	}
	
	@ApiOperation(value="班级列表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",defaultValue = "1",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",defaultValue = "30",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="['id','name','type','isopen','isopentext','wf','creater','creatertime','state','isClose','remark','goal','filePath','fileUrl','planName','planId','oper','statecode']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryTrainClass", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainClass(HttpServletRequest request )
	{  
		return	trainClassServer.queryTrainClass(request); 
	}
	
	@ApiOperation(value="删除班级")
	@ApiImplicitParam(name="ids",value="班级id",required=true,paramType="query",allowMultiple = true,example = "['id1','id2','id3']")
	@OperationLog(opModule = "3000_78",operType = "3000_96",operDesc = "")
	@RequestMapping(value="/trainWeb/delTrainClass", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delTrainClass(HttpServletRequest request )
	{  
		try {
			return	trainClassServer.delTrainClass(request); 
		} catch (Exception e) {
			// TODO: handle exception
			return   OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1654")+""); 
		}
	}
	@ApiOperation(value="查询班级中的问答")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id','title', 'task', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime' ,'course','courseid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/TrainClass/queryCourseQuestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseQuestion(HttpServletRequest request )
	{  
		return	trainClassServer.queryCourseQuestion(request); 
	}
	@ApiOperation(value="查询班级学员概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id','title', 'task', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime' ,'course','courseid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/TrainClass/getStudentStatistic", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getStudentStatistic(HttpServletRequest request )
	{  
		return	trainClassServer.getStudentStatistic(request); 
	}
	@ApiOperation(value="查询班级任务概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id','task','process','competeRate','oper']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/TrainClass/getTaskStatistic", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getTaskStatistic(HttpServletRequest request )
	{  
		return	trainClassServer.getTaskStatistic(request); 
	}
	
	@ApiOperation(value="查询班级中的笔记")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",defaultValue ="[ 'id','title', 'task', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime' ,'course','courseid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",defaultValue = "id",required=true,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/TrainClass/queryCoursemark", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCoursemark(HttpServletRequest request )
	{  
		return	trainClassServer.queryCoursemark(request); 
	}
	@ApiOperation(value="获取班级快捷跳转栏信息")
	@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/TrainClass/getGeneral", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getGeneral(HttpServletRequest request )
	{  
		return	trainClassServer.getGeneral(request); 
	}
	@ApiOperation(value="发布、停止班级")
	@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/trainClass/publishOrStop", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOrStop(HttpServletRequest request )
	{  
		return	trainClassServer.publishOrStop(request); 
	}
	@ApiOperation(value="获取班级基本信息")
	@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/trainClass/basicinfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject basicinfo(HttpServletRequest request ) throws ParseException
	{  
		return	trainClassServer.basicinfo(request); 
	}
	
	@ApiOperation(value="添加班级成员_人员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/trainClass/addMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember(HttpServletRequest request )
	{  
		return	trainClassServer.addMember(request); 
	}
	@ApiOperation(value="添加班级任务_课程")
	@ApiImplicitParams({
		@ApiImplicitParam(name="classid",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="班级或考试id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/addCourseTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addCourseTask(HttpServletRequest request ) throws Exception
	{  
		return	trainClassServer.addCourseTask(request); 
	}
	@ApiOperation(value="添加班级任务_考试")
	@ApiImplicitParams({
		@ApiImplicitParam(name="classid",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="班级或考试id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/addExaminTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addExaminTask(HttpServletRequest request ) throws Exception
	{  
		return	trainClassServer.addExaminTask(request); 
	}
	@ApiOperation(value="添加班级成员_部门")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/trainClass/addMember_Department", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember_Department(HttpServletRequest request )
	{  
		return	trainClassServer.addMember_Department(request); 
	}
	@ApiOperation(value="删除班级成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ids",value="删除成员id",required=true,paramType="query",allowMultiple = true,example = "['id1','id2','id3']"),
		@ApiImplicitParam(name="ownerid",value="班级id",required=true,paramType="query")
	})
	@OperationLog(opModule = "3000_78",operType = "auto_1926",operDesc = "")
	@RequestMapping(value="/trainWeb/trainClass/deleteMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteMember(HttpServletRequest request )
	{  
		return	trainClassServer.deleteMember(request); 
	}
	@ApiOperation(value="查询班级成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','type','name','createtime','state','oper','questionnaireid']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="filter_name",value="成员名称",required=false,paramType="query"),
 	   @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/querymember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject querymember(HttpServletRequest request )
	{  
		return	trainClassServer.querymember(request); 
	}
	@ApiOperation(value="删除班级任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="ids",value="删除成员id",required=true,paramType="query",example = "['id1','id2','id3']",allowMultiple = true),
	})
	@RequestMapping(value="/trainWeb/trainClass/deleteTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteTask(HttpServletRequest request )
	{  
		try {
			return	trainClassServer.deleteTask(request); 
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return   OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1653")+"."); 
		}
	}
	@ApiOperation(value="查询班级任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','no','type','reallyid','name','mustdo','oper','typecode']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
		@ApiImplicitParam(name="name",defaultValue="根据名称过滤",required=false,paramType="query"),
		@ApiImplicitParam(name="type",defaultValue="类型过滤exam、course",required=false,paramType="query"),
		@ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/trainClass/queryTrainClassTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainClassTask(HttpServletRequest request )
	{  
		return	trainClassServer.queryTrainClassTask(request); 
	}
	
	@ApiOperation(value="查询班级任务进度")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级成员id",required=true,paramType="query"),
		@ApiImplicitParam(name="trainClassId",value="班级id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','no','type','reallyid','name','mustdo','oper','typecode']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/queryTaskProcess", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTaskProcess(HttpServletRequest request )
	{  
		return	trainClassServer.queryTaskProcess(request); 
	}
	@ApiOperation(value="查询我的班级")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
//	    @ApiImplicitParam(name="type",value="工作中心查找时必填",defaultValue ="forStudy",required=false,paramType="query"),
	    @ApiImplicitParam(name="firstRequest",value="工作中心查找时必填",defaultValue ="true",required=false,dataType="Boolean",paramType="query"),
	})
	@RequestMapping(value="/trainWeb/trainClass/queryMyTrainClass", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMyTrainClass(HttpServletRequest request ) throws ParseException
	{  
	 
			return	trainClassServer.queryMyTrainClass(request);
		 
	}
	@ApiOperation(value="查询班级详情")
	@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/trainClass/queryTrainClassDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainClassDetail(HttpServletRequest request ) throws ParseException
	{  
	 
			return	trainClassServer.queryTrainClassDetail(request);
		 
	}
	@ApiOperation(value="查询班级任务进度详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级任务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','task','process','competeRate','oper']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/selectTaskProcessDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectTaskProcessDetail(HttpServletRequest request ) throws Exception
	{  
		return	trainClassServer.selectTaskProcessDetail(request); 
	}
	
	//导入学员
	@ApiOperation(value="导入班级学员")
	@RequestMapping(value="/trainWeb/trainClass/importStudentsDataFile", method=RequestMethod.POST)  
	@OperationLog(opModule = "3000_78",operType = "x_0804",operDesc = "")
	public @ResponseBody  JSONObject  importStudentsDataFile(HttpServletRequest request,Set<Employee> employeeList )
	{  
		return	trainClassServer.importStudentsDataFile(request,employeeList ); 
	}
	
	/**复制班级
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="复制班级")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="typeid",value="类型id",required=true,paramType="query"),
		@ApiImplicitParam(name="isopen",value="是否开放0不开放 1开放", defaultValue = "0",dataType="int",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="课程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="goal",value="目标",required=false,paramType="query"),
		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
 		@ApiImplicitParam(name="planid",value="培训计划id",required=false,paramType="query"),
		@ApiImplicitParam(name="copyMember",value="是否复制人员 不复制不填",defaultValue = "checked",required=true,paramType="query")
	})
	@OperationLog(opModule = "3000_78",operType = "z_0404",operDesc = "")
	@RequestMapping(value="/trainWeb/trainClass/copyTrainClass", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	copyTrainClass(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile ) throws Exception
	{  
		return	trainClassServer.copyTrainClass(request,fromFile); 
	}
	
	
	/**提交班级多维度评论
	 * @param request
	 * @return
	 */
	@ApiOperation(value="提交班级评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="classid",value="班级id",required=false,paramType="query"),
		@ApiImplicitParam(name="userOverallComment",value="评价",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/trainClass/postClassOverallComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postClassOverallComment(HttpServletRequest request )
	{  
		return	trainClassServer.postClassOverallComment(request); 
	}
	
	/**删除班级评论
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="删除班级评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="评论id-多选删除时不填",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="多选删除id数组",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "3000_78",operType = "x_0805",operDesc = "")
	@RequestMapping(value="/trainWeb/trainClass/deleteClassOverallComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	deleteClassOverallComment(HttpServletRequest request ) throws Exception
	{  
		return	trainClassServer.deleteClassOverallComment(request); 
	}
	
	/*查询班级用户多维度评价*/
	@ApiOperation(value="查询班级用户评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','creater', 'createrId', 'taskContentReate', 'arrangeRate','serviceRate','materialsRate','siteFacilityRate','teachOrganizationRate','helpfulnessRate','strictRate','recommendabilityRate','impressionContent','suggestionsContent','createtime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/queryMultiAngleComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMultiAngleComment(HttpServletRequest request )
	{  
		return	trainClassServer.queryMultiAngleComment(request); 
	}
	
	
	/*查询班级任务评价*/
	@ApiOperation(value="查询班级任务评价")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="cid",value="班级评价id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','type', 'task','necessityRate','pertinenceRate','processRate']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/trainClass/queryClassTaskEvalution", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryClassTaskEvalution(HttpServletRequest request )
	{  
		return	trainClassServer.queryClassTaskEvalution(request); 
	}
	
	
	@ApiOperation(value="添加班级成员-岗位")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="班级id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="岗位id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/trainClass/addquartersMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addquartersMember(HttpServletRequest request )
	{  
		return	trainClassServer.addquartersMember(request); 
	}
	
	
}
