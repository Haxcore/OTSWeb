package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Server.CourseServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.util.Map;
import java.util.Set;

@Api(value="课程管理接口",tags="课程管理接口")
@Controller
public class CourseControl {

	@Autowired
	private	CourseServer courseServer;

	public CourseServer getCourseServer() {
		return courseServer;
	}

	public void setCourseServer(CourseServer courseServer) {
		this.courseServer = courseServer;
	}
	@ApiOperation(value="课程任务上移")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="taksids",value="课程任务id数组",required=true,paramType="query",example = "['id1','id2','id3']"),
 	    @ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="dir",value="up（上移）或者down（下移）",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/moveTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject moveTask(HttpServletRequest request )
	{  
		return	courseServer.moveTask(request); 
	}
	
	@ApiOperation(value="申请加入课程")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="课程id",required=true,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="nextdeal",value="下一步处理人",required=true,paramType="query",dataType = "String"),
	})
	@RequestMapping(value="/trainWeb/addcourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addcourse(HttpServletRequest request )
	{  
		return	courseServer.addcourse(request); 
	}
	
	
	@ApiOperation(value="将课程加入模板")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="课程id",required=true,paramType="query",dataType = "String",example = "['id1','id2','id3']"),
	})
	@RequestMapping(value="/trainWeb/changeCourseToTemplte", method=RequestMethod.POST)  
	public @ResponseBody JSONObject changeCourseToTemplte(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.changeCourseToTemplte(request); 
	}
	
	@ApiOperation(value="删除课程")
	@ApiImplicitParam(name="ids",value="课程id数组",required=true,paramType="query",dataType = "String",example = "['id1','id2','id3']")
	@OperationLog(opModule = "4000_30",operType = "deleteCourse",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteQuestionnaire(HttpServletRequest request )
	{  
		
		try {
			return	courseServer.deleteCourse(request); 
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return   OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1652")); 
		}
	}
	@ApiOperation(value="提交课程问答")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="title",value="标题",required=true,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="content",value="内容",required=false,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query",dataType = "String"),
	})
	@RequestMapping(value="/trainWeb/postCourseQuestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postCourseQuestion(HttpServletRequest request )
	{  
		return	courseServer.postCourseQuestion(request); 
	}
	@ApiOperation(value="更新学习时长")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="answerid",value="课程任务答案id",required=true,paramType="query",dataType = "String"),
 	    @ApiImplicitParam(name="time",value="用时",required=true,paramType="query",dataType = "Long"),
	})
	@RequestMapping(value="/trainWeb/Course/updateUseTime", method=RequestMethod.POST)  
	public @ResponseBody JSONObject updateUseTime(HttpServletRequest request )
	{  
		return	courseServer.updateUseTime(request); 
	}
	@RequestMapping(value="/trainWeb/Course/getTaskCurrentTime", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getTaskCurrentTime(HttpServletRequest request )
	{  
		return	courseServer.getTaskCurrentTime(request); 
	}
	@ApiOperation(value="课程学习报表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','name','start','end','innumber','studynumber','avg','finishnumber','finishaigo','studycount','studytotaltime','avgtime','avgprocess','typename']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(课程名称name)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseReport(HttpServletRequest request )
	{  
		return	courseServer.queryCourseReport(request); 
	}

	@ApiOperation(value="TPT-OTS课程学习报表查询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页的数据量", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列(课程名称name)", required = true, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "课程名称", required = false, paramType = "query"),
			@ApiImplicitParam(name = "type", value = "课程类别", required = false, paramType = "query"),
			@ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
			@ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/Course/queryAICourseReport", method = RequestMethod.POST)
	public JSONObject queryAICourseReport(@RequestBody JSONObject jsonObject) {
		return courseServer.queryAICourseReport(jsonObject);
	}

	@ApiOperation(value="新建或编辑课程笔记")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="笔记id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="taskid",value="任务id-新建必填",required=false,paramType="query"),
		@ApiImplicitParam(name="courseid",value="课程id-新建必填",required=false,paramType="query"),
		@ApiImplicitParam(name="title",value="标题",required=false,paramType="query"),
		@ApiImplicitParam(name="content",value="内容",required=false,paramType="query")
	})
	@RequestMapping(value="/trainWeb/postCourseMark", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postCourseMark(HttpServletRequest request )
	{  
		return	courseServer.postCourseMark(request); 
	}
	@ApiOperation(value="新建或编辑课程")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="笔记id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="name",value="课程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="typeid",value="课程类型",required=true,paramType="query"),
		@ApiImplicitParam(name="isopen",value="是否开放0不开放 1开放", defaultValue = "0",dataType="int",required=true,paramType="query"),
			@ApiImplicitParam(name = "isflowTaskOrder", value = "简易课程：按任务顺序学习，0——否，1——是", required = false, paramType = "query"),
			@ApiImplicitParam(name = "directDeal", value = "简易课程：指定批阅人", required = false, paramType = "query")
	})
	@RequestMapping(value="/trainWeb/addOrEditCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditQuestionnaire(HttpServletRequest request ,
			@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		
		return	courseServer.addOrEditCourse(request,fromFile); 
	}

	@ApiOperation(value="课程中添加问卷任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="Questionnaireid",value="问卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="title",value="问卷标题",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="finishType",value="完成时间1为不限时",defaultValue = "1",required=true,paramType="query",dataType = "int"),
			@ApiImplicitParam(name = "isEasyCourse", value = "是否为简易课程", required = false, paramType = "query")
	})
	@RequestMapping(value="/trainWeb/Course/addQuestionnaireTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addQuestionnaireTask(HttpServletRequest request )
	{  
		return	courseServer.addQuestionnaireTask(request); 
	}
	@ApiOperation(value="查询课程、课程模板")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页号",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="rows",value="每页数据量",required=true,paramType="query",dataType="Long"),
	    @ApiImplicitParam(name="querycolumn",value="数据列，请填写[\"id\",\"name\",\"type\",\"score\",\"lecturer\",\"lecturerids\",\"isopen\",\"isopentext\",\"wf\",\"creater\",\"creatertime\",\"state\",\"isClose\",\"trainPlanActiveId\",\"remark\",\"goal\",\"typeid\",\"wfid\",\"start\",\"end\",\"filePath\",\"fileUrl\",\"planName\",\"planId\",\"verssion\",\"oper\",\"courseUrl\"]",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="默认为id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectCourse", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selectCourse(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	courseServer.selectCourse(request); 
	}
	@ApiOperation(value="获取课程基本信息")
	@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query",dataType="String")
	@RequestMapping(value="/trainWeb/Course/basicinfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject basicinfo(HttpServletRequest request )
	{  
		return	courseServer.basicinfo(request); 
	}
	@ApiOperation(value="更新课程基本信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="课程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="remark",value="备注",required=true,paramType="query"),
		@ApiImplicitParam(name="goal",value="培训目标",required=true,paramType="query"),
		@ApiImplicitParam(name="wfid",value="培训计划id",required=true,paramType="query"),
		@ApiImplicitParam(name="isOpen",value="是否开放让成员主动加入{1：开放，0：关闭}",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/updateBasicInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject updateBasicInfo(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	courseServer.updateBasicinfo(request,fromFile); 
	}
	
	@ApiOperation(value="添加课程成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/Course/addMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember(HttpServletRequest request )
	{  
		return	courseServer.addMember(request); 
	}
	@ApiOperation(value="添加课程成员-访客")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="访客id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/Course/addMember_Visitor", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember_Visitor(HttpServletRequest request )
	{  
		return	courseServer.addMember_Visitor(request); 
	}
	@ApiOperation(value="添加课程成员-部门")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="部门id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/Course/addMember_Department", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember_Department(HttpServletRequest request )
	{  
		return	courseServer.addMember_Department(request); 
	}

	@ApiOperation(value="添加课程成员-岗位")
	@ApiImplicitParams({
			@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
			@ApiImplicitParam(name="datas",value="岗位id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/Course/addquartersMember", method=RequestMethod.POST)
	public @ResponseBody JSONObject addquartersMember(HttpServletRequest request )
	{
		return	courseServer.addquartersMember(request);
	}

	@ApiOperation(value="添加课程成员-公司")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="datas",value="公司id数组,为空时填写:[]。",required=true,paramType="query",example = "[{'id':'id1'},{'id':'id2'},{'id':'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/Course/addMember_Company", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addMember_Company(HttpServletRequest request )
	{  
		return	courseServer.addMember_Company(request); 
	}
	
	@ApiOperation(value="删除课程成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="ids",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0765",operDesc = "x_0796")
	@RequestMapping(value="/trainWeb/Course/deleteMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteMember(HttpServletRequest request )
	{  
		return	courseServer.deleteMember(request); 
	}
	@ApiOperation(value="删除问答")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问答id 单选删除",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="问答id数组 多选删除",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0778",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteCourseQuestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteCourseQuestion(HttpServletRequest request )
	{  
		return	courseServer.deleteCourseQuestion(request); 
	}
 
	
	
	@ApiOperation(value="删除课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="ids",value="课程任务数组，为空时填写:[]",required=true,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0779",operDesc = "")
	@RequestMapping(value="/trainWeb/course/deleteTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteTask(HttpServletRequest request )
	{  
		try {
			JSONObject object=courseServer.deleteTask(request); 
			return	object;
		} catch (Exception e) {
			// TODO: handle exception
			return   OperResult.onlyCreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1653")+"."); 
		}

	}
	
	
	@ApiOperation(value="查询课程成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id', 'type', 'name','createtime', 'state','oper', 'questionnaireid']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="filter_name",value="成员名称",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/querymember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject querymember(HttpServletRequest request )
	{  
		return	courseServer.querymember(request); 
	}

	@ApiOperation(value="添加或修改章节任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="章节任务id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="courseTaskid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="章节标题",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addorEditBlock", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addorEditBlock(HttpServletRequest request )
	{  
		return	courseServer.addorEditBlock(request); 
	}
	
	@ApiOperation(value="查询课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','no','type','typetext', 'name', 'finishType','startTime','endTime','mustdo','profile' ,'oper' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTask(HttpServletRequest request )
	{  
		return	courseServer.queryTask(request); 
	}
	@ApiOperation(value="添加课程课件任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="otherId",value="知识库中资源id，来自知识库时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="fromtype",value="是否来自知识库 2为来自知识库 1为本地上传",defaultValue = "1",required=true,paramType="query",dataType="int"),
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",dataType="Boolean",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="标题",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addDocTask", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addDocTask(@ApiParam(value = "file，本地上传时必填", required = false)@RequestParam("docfile") @Nullable MultipartFile docfile  ,HttpServletRequest request,HttpServletResponse response) throws IllegalStateException, IOException
	{   
		return 	courseServer.addScormTask(docfile,request); 
	} 
	@ApiOperation(value="更新课程课件任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="otherId",value="知识库中资源id，来自知识库时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="fromtype",value="是否来自知识库 2为来自知识库 1为本地上传",required=true,paramType="query",dataType="int"),
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="name",value="标题",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/updateScormTask", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject updateScormTask(@ApiParam(value = "file", required = false)@RequestParam("docfile") @Nullable MultipartFile docfile ,HttpServletRequest request,HttpServletResponse response) throws Exception
	{   
		try {
			return 	courseServer.updateScormTask(docfile,request); 
		} catch (Exception e) {
			
			return   OperResult.onlyCreateResult(OperResult.Failed,e.getMessage()); 
		}
		
	} 
	@ApiOperation(value="添加或更新视频课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="任务id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="otherId",value="知识库中资源id，来自知识库时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="fromtype",value="是否来自知识库 2为来自知识库 1为本地上传",required=true,paramType="query",dataType="int"),
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="name",value="标题",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addVideoTask", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addVideoTask(@ApiParam(value = "file", required = false)@RequestParam("docfile") @Nullable MultipartFile docfile ,HttpServletRequest request,HttpServletResponse response) throws CloneNotSupportedException
	{   
		return 	courseServer.addOrEditVideoTask(docfile,request); 
	} 
	@ApiOperation(value="添加或更新文档课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="任务id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="otherId",value="知识库中资源id，来自知识库时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="fromtype",value="是否来自知识库 2为来自知识库 1为本地上传",required=true,paramType="query",dataType="int"),
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="name",value="标题",required=true,paramType="query"),
			@ApiImplicitParam(name = "checkOnlinePermission", value = "考生在线验证", required = true, paramType = "query"),
			@ApiImplicitParam(name = "checkOnlineTime", value = "在线验证次数", required = true, paramType = "query")
	})
	@RequestMapping(value="/trainWeb/Course/addWordTask", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addWordTask(@ApiParam(value = "file", required = false)@RequestParam("docfile") @Nullable MultipartFile docfile ,HttpServletRequest request,HttpServletResponse response) throws CloneNotSupportedException
	{   
		return 	courseServer.addWordTask(docfile,request); 
	} 
	
	@ApiOperation(value="查询我的课程")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
//	    @ApiImplicitParam(name="type",value="请求的类型 forStudy工作中心、考试学习则不填",required=false,paramType="query"),
	    @ApiImplicitParam(name="firstRequest",value="是否首次请求",defaultValue = "true",required=true,paramType="query",dataType="Boolean"),
	})
	@RequestMapping(value="/trainWeb/Course/queryMyCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMyCourse(HttpServletRequest request )
	{  
		return	courseServer.queryMyCourse(request); 
	}
	@ApiOperation(value="查询课程详细信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="pageType",value="分页类型 taskMark或taskQuestion",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseInfo(HttpServletRequest request )
	{  
		return	courseServer.queryCourseInfo(request); 
	}
	@ApiOperation(value="查询课程任务运行时详细信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="readField",value="是否只看自己 checked，否则不填",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/getCourseMemberTaskInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getCourseMemberTaskInfo(HttpServletRequest request )
	{  
		return	courseServer.getCourseMemberTaskInfo(request); 
	}
	@ApiOperation(value="提交、完成课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="time",value="用时",required=true,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="data",value="提交课程任务时传递数据",required=false,paramType="query")
	})
	@OperationLog(opModule = "4000_30",operType = "submitTask",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/subTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject subTask(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.subTask(request); 
	}
	@ApiIgnore
	@RequestMapping(value="/trainWeb/Course/subVideoTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject subVideoTask(HttpServletRequest request )
	{  
		return	courseServer.subVideoTask(request); 
	}
	@ApiOperation(value="发布、停止课程")
	@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/Course/publishOrStop", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOrStop(HttpServletRequest request )
	{  
		return	courseServer.publishOrStop(request); 
	}
	@ApiOperation(value="获取课程问答")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','content', 'task', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryquestion", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryquestion(HttpServletRequest request )
	{  
		return	courseServer.queryquestion(request); 
	}
	@ApiOperation(value="获取课程笔记")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','title', 'task','content', 'answerandlook', 'creater','createtime','lasteanswer','lastanswertime' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/querymark", method=RequestMethod.POST)  
	public @ResponseBody JSONObject querymark(HttpServletRequest request )
	{  
		return	courseServer.querymark(request); 
	}
	@ApiOperation(value="获取课程试卷-列表展示")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','type','number', 'score','create','createtime',\"operation\",\"parentId\"]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryPapers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryPapers(HttpServletRequest request )
	{  
		return	courseServer.queryPapers(request); 
	}
	@ApiOperation(value="删除课程试卷")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0780",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deletePaper", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deletePaper(HttpServletRequest request )
	{  
		return	courseServer.deletePaper(request); 
	}
	 
	
	@ApiOperation(value="获取课程试卷-试卷任务内选择试卷")
	@ApiImplicitParam(name="courseId",value="课程id",required=false,paramType="query")
	@RequestMapping(value="/trainWeb/Course/selectPapers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectPapers(HttpServletRequest request )
	{  
	 
		return	courseServer.selectPapers(request); 
	}
	@ApiOperation(value="获取课程问卷任务--课程任务内选择")
	@ApiImplicitParam(name="courseId",value="课程id",required=false,paramType="query")
	@RequestMapping(value="/trainWeb/Course/selectCourseQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectCourseQuestionnaire(HttpServletRequest request )
	{  
	 
		return	courseServer.selectCourseQuestionnaire(request); 
	}
	@ApiOperation(value="获取课程问卷任务列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="课程id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name', 'type','IsAnonymous','creater', 'creatertime','remark','oper']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/selectQuestionnaireForCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectQuestionnaireForCourse(HttpServletRequest request )
	{  
	 
		return	courseServer.selectQuestionnaireForCourse(request); 
	}
	@ApiOperation(value="添加考试课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="title",value="标题",required=true,paramType="query"),
		@ApiImplicitParam(name="examinationTime",value="考试时间 0为不限时",defaultValue = "0",required=true,paramType="query",dataType = "Long"),
		@ApiImplicitParam(name="paperId",value="试卷id",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="finishType",value="完成时间1为不限时",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="passType",value="完成条件",defaultValue = "SUBMITED",required=true,paramType="query"),
		@ApiImplicitParam(name="passRate",value="合格率",defaultValue = "0",required=true,paramType="query"),
		@ApiImplicitParam(name="situation",value="工况",required=false,paramType="query"),
		@ApiImplicitParam(name="canlookscore",value="是否可查看分数",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="canlookanswer",value="是否可查看答案",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="state",value="答题模式0整卷作答1逐题作答",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="canReCheck",value="是否可以补考",defaultValue = "0",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="fixTime",value="补考次数",defaultValue = "0",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="profile",value="备注",defaultValue = "备注",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addExaminationTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addExaminationTask(HttpServletRequest request )
	{  
		return	courseServer.addExaminationTask(request); 
	}
	@ApiOperation(value="更新课程任务")
	@RequestMapping(value="/trainWeb/Course/updateCourseTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject updateCourseTask(HttpServletRequest request )
	{  
		return	courseServer.updateCourseTask(request); 
	}
	@ApiOperation(value="获取课程任务基本信息")
	@ApiImplicitParam(name="id",value="课程任务id",required=false,paramType="query")
	@RequestMapping(value="/trainWeb/Course/queryTaskInfoById", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTaskInfoById(HttpServletRequest request ) throws ParseException
	{  
	
		return	courseServer.queryTaskInfoById(request);
	}
	/**提交问题回答
	 * @param request
	 * @return
	 */
	@ApiOperation(value="提交问题回答")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问答id",required=true,paramType="query"),
		@ApiImplicitParam(name="content",value="回答内容",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/postCourseQuestionAnswer", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postCourseQuestionAnswer(HttpServletRequest request )
	{  
		return	courseServer.postCourseQuestionAnswer(request); 
	}
	/**删除笔记
	 * @param request
	 * @return
	 */
	@ApiOperation(value="删除笔记")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="笔记id-多选删除时不填",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="多选删除id数组",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0781",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteCourseMark", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteCourseMark(HttpServletRequest request )
	{  
		return	courseServer.deleteCourseMark(request); 
	}
	/**查找课程任务-
	 * @param request
	 * @return
	 */
	@ApiOperation(value="获取成员本课程的任务进度")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程成员id",required=false,paramType="query"),
		@ApiImplicitParam(name="courseId",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id', 'employeename','type', 'name','process','useTime','answerid','isAnonymous', 'oper','typecode' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryTask_Member", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTask_Member(HttpServletRequest request )
	{  
		return	courseServer.queryTask_Member(request); 
	}
	/**查找课程任务-
	 * @param request
	 * @return
	 */
	@ApiIgnore
	@ApiOperation(value="获取部门本课程的任务进度")
	@Deprecated
	@RequestMapping(value="/trainWeb/Course/queryMember_Department", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	queryMember_Department(HttpServletRequest request )
	{  
		return	courseServer.queryMember_Department(request); 
	}
	/**复制课程
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="复制课程")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="typeid",value="类型id",required=true,paramType="query"),
		@ApiImplicitParam(name="isopen",value="是否开放0不开放 1开放", defaultValue = "0",dataType="int",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="课程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="goal",value="目标",required=false,paramType="query"),
		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
		@ApiImplicitParam(name="score",value="学分",dataType="Long",required=true,paramType="query"),
		@ApiImplicitParam(name="lecturerids",value="讲师",defaultValue = "[]",required=false,paramType="query"),
		@ApiImplicitParam(name="planid",value="培训计划id",required=false,paramType="query"),
		@ApiImplicitParam(name="copyMember",value="是否复制人员 不复制不填",defaultValue = "checked",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/copyCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	copyCourse(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile ) throws Exception
	{  
		return	courseServer.copyCourse(request,fromFile); 
	}
	/**课程概况快捷栏信息
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="课程概况快捷栏信息")
	@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/Course/getCourseGeneral", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	getCourseGeneral(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.getCourseGeneral(request); 
	}
	/**学员概况
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="课程概况-学员概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','time','process','score']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/getStudentStatistic", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	getStudentStatistic(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.getStudentStatistic(request); 
	}
	/**任务概况
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="课程概况-任务概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','task','name','process','competeRate','starttime','endtime','oper']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/getTaskStatistic", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	getTaskStatistic(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.getTaskStatistic(request); 
	}
	/**查找任务详情（各成员进度）
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="获取任务详情（各成员进度）")
	@ApiImplicitParams({
		@ApiImplicitParam(name="0",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id', 'name','state','process']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/selectTaskProcessDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectTaskProcessDetail(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.selectTaskProcessDetail(request); 
	}
	/**查找问答的回答
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="获取课程问答的回答-课程管理")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问答id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','content','creater','createtime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryquestion_Answer", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	queryquestion_Answer(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.queryquestion_Answer(request); 
	}
	/**有问有答页面中查找问题的回答
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="查找课程问答的回答-课程学习")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问答id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/querytaskQuestionAnswers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	querytaskQuestionAnswers(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.querytaskQuestionAnswers(request); 
	}
	/**删除问有答页面中问题的回答
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="删除课程问答的回答")
	@ApiImplicitParams({
		@ApiImplicitParam(name="answerId",value="回答的id-查询时返回的id",required=true,paramType="query"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0782",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deletetaskQuestionAnswer", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	deletetaskQuestionAnswer(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.deletetaskQuestionAnswer(request); 
	}
	/**编辑问有答页面中问题的回答
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="编辑问答的回答-课程学习")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="回答的id-查询时返回的id",required=true,paramType="query"),
		@ApiImplicitParam(name="content",value="内容",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/editCourseQuestionAnswer", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	editCourseQuestionAnswer(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.editCourseQuestionAnswer(request); 
	}	
	@ApiOperation(value="查询课程任务版本信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="线下任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','vessionNumber','name','creator','createtime','operation']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称过滤",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/selectTask_Vession", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectTask_Vession(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.selectTask_Vession(request); 
	}
	@ApiOperation(value="下载课程任务附件-课件、视频、文档")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="课程任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/downloadFile", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadFile(HttpServletRequest request) throws IOException{
		
		return courseServer.downloadFile(request);
	}
	/**查找其他课程文件
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiIgnore
	@RequestMapping(value="/trainWeb/Course/selectWare_OtherCourse", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectWare_OtherCourse(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.selectWare_OtherCourse(request); 
	}
	@ApiIgnore
	@RequestMapping(value = "/filePreview", method = RequestMethod.GET)
    public @ResponseBody ModelAndView filePreview(Model model, HttpServletRequest request) {
		//地址重定向
		ModelAndView modelAndView=new ModelAndView();
		
		modelAndView.setViewName("redirect:OTSWebData/Course/0a5f0f98-aaa0-47ed-a6bf-46a6250fc020.pdf");
		return modelAndView;
	}
	@ApiOperation(value="添加或编辑线下任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="线下任务id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="rank",value="0、1",required=true,paramType="query"),
		@ApiImplicitParam(name="allScore",value="总分rank为0时必填",required=false,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="passRate",value="合格率rank为0时必填",required=false,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="studyTime",value="学习时长",required=false,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="title",value="标题",required=true,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="teachers",value="讲师授课时间",defaultValue = "[]",required=false,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="finishType",value="完成时间1为不限时",defaultValue = "1",required=true,paramType="query",dataType = "int")
	})
	@RequestMapping(value="/trainWeb/Course/addOfflineTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOfflineTask(HttpServletRequest request )
	{  
		return	courseServer.addOfflineTask(request); 
	}
	@ApiOperation(value="查询线下任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="start",value="开始页",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','rateTypeText','rateType','studyTime','allScore','passRate','profile','operatio']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryOffline", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOffline(HttpServletRequest request )
	{  
		return	courseServer.queryOffline(request); 
	}
	/**查询课程任务列表-培训记录
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/trainWeb/Course/queryTrainRecords", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainRecords(HttpServletRequest request )
	{  
		return	courseServer.queryTrainRecords(request); 
	}
	/**查询成员某任务记录列表
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/trainWeb/Course/queryTrainRecordsMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainRecordsMember(HttpServletRequest request )throws IOException
	{  
		return	courseServer.queryTrainRecordsMember(request); 
	}
	/**导出成员培训记录表
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@OperationLog(opModule = "4000_30",operType = "x_0783",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/exportTrainRecordsForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainRecordsForm(HttpServletRequest request) throws Exception{
		
		return courseServer.exportTrainRecordsForm(request);
	}
	@ApiOperation(value="获取线下任务成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="start",value="开始页",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','rateTypeText','rateType','studyTime','allScore','passRate','profile','operatio']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryOfflineMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOfflineMember(HttpServletRequest request )
	{  
		return	courseServer.queryOfflineMember(request); 
	}
	@ApiOperation(value="导入线下任务成绩")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query")
	})
	@OperationLog(opModule = "4000_30",operType = "x_0784",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/uploadOfflineModel", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadOfflineModel(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="file",required=false) MultipartFile file,@ApiParam(value = "picFile", required = false)@RequestParam(value="picFile",required=false) MultipartFile[] picFileList)
	{  
 		return	courseServer.uploadOfflineModel(request,file,picFileList); 
	}
	@ApiOperation(value="线下任务评分")
	@ApiImplicitParams({
		@ApiImplicitParam(name="memberId",value="人员id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="parentId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="score",value="得分-线下任务评分类型为分数制时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="rankScore",value="等级ABCD-得分-线下任务评分类型为等级制时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="qRankScore",value="合格等级-得分-线下任务评分类型为合格制时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="learningTime",value="学习时长",defaultValue = "0",required=true,paramType="query",dataType="Long"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0785",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/uploadOfflineAttach", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadOfflineAttach(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="file",required=false) MultipartFile files[])
	{  
		return	courseServer.uploadOfflineAttach(request,files); 
	}
	@ApiOperation(value="导出线下任务成绩")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="start",value="开始页",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0786",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/exportOfflineModel", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportOfflineModel(HttpServletRequest request) throws IOException{
		
		return courseServer.exportOfflineModel(request);
	}
	/**提交评论
	 * @param request
	 * @return
	 */
	@ApiOperation(value="提交评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="content",value="评价",required=false,paramType="query"),
		@ApiImplicitParam(name="scoreContentRate",value="内容充实星级评分",required=true,paramType="query",dataType="Double"),
		@ApiImplicitParam(name="scoreEasyRate",value="难度评分",required=true,paramType="query",dataType="Double"),
		@ApiImplicitParam(name="scoreLogicRate",value="逻辑评分",required=true,paramType="query",dataType="Double"),
	})
	@RequestMapping(value="/trainWeb/Course/postCourseComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postCourseComment(HttpServletRequest request )
	{  
		return	courseServer.postCourseComment(request); 
	}
	/**删除评论
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="删除评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="评论id-多选删除时不填",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="多选删除id数组",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0787",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteCourseComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	deleteCourseComment(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.deleteCourseCommentt(request); 
	}
	/**获取线下任务人员详情
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="获取线下任务人员详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="memberId",value="成员id",required=true,paramType="query"),
		@ApiImplicitParam(name="parentId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/getOfflineMemberInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	getOfflineMemberInfo(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.getOfflineMemberInfo(request); 
	}
	/**下载线下任务模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载线下任务模板")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="线下任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/downloadModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException
	{  
		return	courseServer.downloadModule(request); 
	}	
	/**下载线下任务模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载线下任务附件")
	@ApiImplicitParam(name="fileID",value="文件id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/Course/downloadAttachFile", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadAttachFile(HttpServletRequest request) throws IOException
	{  
		return	courseServer.downloadAttachFile(request); 
	}	
	/**保存或者更新半实物任务
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="保存或者更新半实物任务")
	@RequestMapping(value="/trainWeb/Course/saveOrUpdateVirtualTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	saveOrUpdateVirtualTask(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.saveOrUpdateVirtualTask(request); 
	}
	/**获取半实物任务列表
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="获取半实物任务列表")
	@RequestMapping(value="/trainWeb/Course/queryVirtualTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	queryVirtualTask(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.queryVirtualTask(request); 
	}
	/**获取人员列表
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="获取课程人员列表-半实物仿真使用")
	@RequestMapping(value="/trainWeb/Course/queryVirtualMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	queryVirtualMember(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.queryVirtualMember(request); 
	}
	/**获取课程管理人员列表
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="获取课程管理人员列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id', 'code', 'name', 'dep' ]",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="type",value="forExam、forCourse、forClass、forStudyGroup、forCreditPoint、forCreditGoods",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryTrainAdmin", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	queryTrainAdmin(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.queryTrainAdmin(request); 
	}
	/**添加课程管理员
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="添加课程管理员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="type",value="forExam、forCourse、forClass、forStudyGroup、forCreditPoint、forCreditGoods",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="课程、班级、考试、学习项目、积分、积分商品的id",required=true,paramType="query"),
		@ApiImplicitParam(name="employeeids",value="成员id数组",required=true,paramType="query",example = "[{id:'id1'},{id:'id2'},{id:'id3'}]"),
	})
	@RequestMapping(value="/trainWeb/addTrainAdmin", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	addTrainAdmin(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.addTrainAdmin(request); 
	}
	/**删除管理员
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="删除课程管理员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="type",value="forexam、forCourse、forClass、forStudyGroup、forCreditPoint、forCreditGoods",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="课程、班级、考试、学习项目、积分、积分商品的id",required=true,paramType="query"),
		@ApiImplicitParam(name="employeeids",value="成员id数组",required=true,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0788",operDesc = "")
	@RequestMapping(value="/trainWeb/delTrainAdmin", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	delTrainAdmin(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.delTrainAdmin(request); 
	}
	/**获取权限
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="获取课程、班级、考试、学习项目培训、培训计划权限")
	@ApiImplicitParams({
		@ApiImplicitParam(name="type",value="forexam、forCourse、forClass、forStudyGroup、forTalentTrain、forCreditPoint、forCreditGoods",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="课程、班级、考试、学习项目、培训计划、积分、积分商品的id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryTrainAdminRight", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainAdminRight(HttpServletRequest request) 
	{
		return	courseServer.queryTrainAdminRight(request); 
	}
	@ApiOperation(value="预览课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/getPreTaskInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getPreTaskInfo(HttpServletRequest request )
	{  
		return	courseServer.getPreTaskInfo(request); 
	}
	@ApiOperation(value="复制课程任务-当前只有考试任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="练习任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="title或name",value="标题",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="必做",required=true,paramType="query"),
		@ApiImplicitParam(name="finishType或finishtype",value="完成类型",required=true,paramType="query"),
		@ApiImplicitParam(name="starttime或者startTime",value="开始时间",required=false,paramType="query"),
		@ApiImplicitParam(name="endtime或者endTime",value="结束时间",required=false,paramType="query"),
		@ApiImplicitParam(name="weight",value="权重",required=false,paramType="query"),
		@ApiImplicitParam(name="trainRequirements",value="培训需求",required=false,paramType="query"),
		@ApiImplicitParam(name="weight",value="权重",required=false,paramType="query"),
		@ApiImplicitParam(name="profile",value="备注",defaultValue = "备注",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/copyCourseTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject copyCourseTask(HttpServletRequest request ) throws CloneNotSupportedException
	{  
		return	courseServer.copyCourseTask(request); 
	}
	@ApiOperation(value="保存更新练习任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="练习任务id-编辑时必填",paramType="query"),
		@ApiImplicitParam(name="paperId",value="试卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="title",value="考试名称",required=true,paramType="query"),
		@ApiImplicitParam(name="finishType",value="完成时间1为不限时",defaultValue = "1",required=true,paramType="query",dataType = "int"),
	})
	@RequestMapping(value="/trainWeb/saveOrUpdateExeciseTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject saveOrUpdateExeciseTask(HttpServletRequest request ) throws CloneNotSupportedException
	{  
		return	courseServer.saveOrUpdateExeciseTask(request); 
	}
	/**保存更新仿真实训，并调用远程接口发布考试
	 * @param request
	 * @return
	 */
	@ApiOperation(value="保存更新仿真实训，并调用远程接口发布考试")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="仿真实训任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="examTime",value="远程考试的id",required=true,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="paperId",value="外部仿真培训试卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="passaigo",value="通过率",required=true,paramType="query",dataType="Long"),
	})
	@RequestMapping(value="/trainWeb/saveOrUpdateSimTrainTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject saveOrUpdateSimTrainTask(HttpServletRequest request )
	{  
		return	courseServer.saveOrUpdateSimTrainTask(request); 
	}
	/**调用远程webservice接口，取得数据
	 * @param request
	 * @return
	 * @throws CloneNotSupportedException
	 */
	@ApiOperation(value="获取所有考试任务信息")
	@RequestMapping(value="/trainWeb/getAllExamTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getAllExamTask(HttpServletRequest request )
	{  
		return	courseServer.getAllExamTask(request); 
	}
	/**调用远程接口，取得客户端软件启动参数
	 * @param request
	 * @return
	 * @throws CloneNotSupportedException
	 */
	@ApiOperation(value="取得桌面客户端软件启动参数")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="仿真实训任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="examid",value="远程考试的id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="培训类型 0考试或1练习",defaultValue ="0",required=true,paramType="query",dataType="int"),
	})
	@RequestMapping(value="/trainWeb/startupApplication", method=RequestMethod.POST)  
	public @ResponseBody JSONObject startupApplication(HttpServletRequest request )
	{  
		return	courseServer.startupApplication(request); 
	}
	
	/**
	 * 上传课程图像
	 * */
	@ApiOperation(value="上传课程图像")
	@RequestMapping(value="/trainWeb/uploadCousreImgFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadCousreImgFile(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	courseServer.uploadCousreImgFile(request,fromFile); 
	}
	/**
	 * 课程任务进入验证接口
	 * */
	@ApiOperation(value="课程任务进入验证接口")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/startupTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject ustartupTask(HttpServletRequest request)
	{  
		return	courseServer.startupTask(request); 
	}
	
	/*查询用户评价*/
	@ApiOperation(value="查询用户评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','user', 'userId', 'overallRate', 'contentRate','difficultyRate','logicRate','content','createtime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/querycomment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject querycomment(HttpServletRequest request )
	{  
		return	courseServer.querycomment(request); 
	}	
	/*查询课程问卷任务数据*/
	@ApiOperation(value="查询课程内问卷任务历史数据")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['code','name']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseQuestionnaireData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseQuestionnaireData(HttpServletRequest request )
	{  
		return	courseServer.queryCourseQuestionnaireData(request); 
	}
	/*查询课程考试任务详细报告*/
	@ApiOperation(value="查询课程考试任务详细报告")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="课程任务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryCourse_ReportDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourse_ReportDetail(HttpServletRequest request )
	{  
		return	courseServer.queryCourse_ReportDetail(request); 
	}
	/*查询课程考试任务详细报告*/
	@ApiOperation(value="查询成绩排行-半实物仿真、仿真实训等外部培训")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="查询类型simtraintask（仿真实训）、virtualtask（半实物仿真） ",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','no','name','overTime','score']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectOtherScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectOtherScore(HttpServletRequest request )
	{  
		return	courseServer.selectOtherScore(request); 
	}
	/*查询课程考试任务详细报告*/
	@ApiOperation(value="导出成绩排行-半实物仿真、仿真实训等外部培训")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="查询类型simtraintask（仿真实训）、virtualtask（半实物仿真） ",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="start",value="开始页",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="end",value="结束页",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0789",operDesc = "")
	@RequestMapping(value="/trainWeb/exportOtherScoreForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportOtherScoreForm(HttpServletRequest request ) throws IOException
	{  
		return	courseServer.exportOtherScoreForm(request); 
	}
	/*查询课程考试任务可查看情况*/
	@ApiOperation(value="查询课程考试任务报告可查看情况")
	@ApiImplicitParam(name="id",value="报告id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/queryExamTaskCheckPermission", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryExamTaskCheckPermission(HttpServletRequest request )
	{  
		return	courseServer.queryExamTaskCheckPermission(request); 
	}
	/*查询当前课程教师集合*/
	@ApiOperation(value="查询当前课程教师集合")
	@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/Course/queryCourseTeachers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseTeachers(HttpServletRequest request )
	{  
		return	courseServer.queryCourseTeachers(request); 
	}
	
	/**App 查询任务问答列表，默认按时间降序排序
	 * @param request
	 * @return
	 */
	@ApiOperation(value="App 查询任务问答列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="任务id",required=false,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','content','creater','createrId','createtime','skipCount','answerCount','answers','answersLastestIndex','editable']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryTaskQuestions", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTaskQuestions(HttpServletRequest request )
	{  
		return	courseServer.queryTaskQuestions(request); 
	}
	
	/**App 查询任务笔记列表，默认按时间降序排序
	 * @param request
	 * @return
	 */
	@ApiOperation(value="App 查询任务笔记列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskId",value="任务id",required=false,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','content','creater','createrId','createtime','editable']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryTaskMarks", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTaskMarks(HttpServletRequest request )
	{  
		return	courseServer.queryTaskMarks(request); 
	}
	@RequestMapping(value="/trainWeb/Course/selCourseTasks", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selCourseTasks(HttpServletRequest request )
	{  
		return	courseServer.selCourseTasks(request); 
	}
	@RequestMapping(value="/trainWeb/autoNormalization", method=RequestMethod.POST)  
	public @ResponseBody JSONObject autoNormalization(HttpServletRequest request )
	{  
		return	courseServer.autoNormalization(request); 
	}
	
	/**查询课程任务讲师点评列表
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/trainWeb/Course/queryLectureComments", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryLectureComments(HttpServletRequest request )
	{  
		return	courseServer.queryLectureComments(request); 
	}
	
	@ApiOperation(value="新建或编辑课程点评")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="content",value="评语",required=true,paramType="query"),
		@ApiImplicitParam(name="ctid",value="评论id",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addOrEditLecComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditLecComment(HttpServletRequest request)
	{  
		
		return	courseServer.addOrEditLecComment(request); 
	}
	
	/**查询课程任务讲师点评详情
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/trainWeb/Course/queryLectureCommentsDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryLectureCommentsDetail(HttpServletRequest request )
	{  
		return	courseServer.queryLectureCommentsDetail(request); 
	}
	
	/**删除课程任务讲师点评
	 * @param request
	 * @return
	 */
	@OperationLog(opModule = "4000_30",operType = "x_0790",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteLectureComments", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteLectureComments(HttpServletRequest request )
	{  
		return	courseServer.deleteLectureComments(request);  
	}
	@ApiOperation(value="提交、完成课程任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="time",value="用时",required=true,paramType="query",dataType="Long"),
		@ApiImplicitParam(name="data",value="提交课程任务时传递数据",required=false,paramType="query")
	})
	
	
	/**课程任务补签
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/trainWeb/Course/signCourseTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject signCourseTask(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.signCourseTask(request); 
	}
	
	@ApiOperation(value="查看课程任务上传文件的状态")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="flag",value="flag",required=true,paramType="query"),
 	    @ApiImplicitParam(name="itemid",value="资源id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="fileName",value="文件名带后缀",required=true,paramType="query"),
 	    @ApiImplicitParam(name="flag",value="flag",required=true,paramType="query"),
 	    @ApiImplicitParam(name="lectureid",value="讲师id",required=true,paramType="query"), 	   
	})
	@RequestMapping(value="/trainWeb/Course/noticeTaskUploadDone", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject noticeTaskUploadDone(HttpServletRequest request) throws IOException, CloneNotSupportedException
	{  
		return 	courseServer.noticeTaskUploadDone(request);
	}
	
	@ApiOperation(value="查询课程任务版本信息详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="任务id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','lecture','lectureid','operation']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称过滤",required=true,paramType="query"),
	    @ApiImplicitParam(name="lecName",value="名称过滤",required=true,paramType="query"),

	})
	@RequestMapping(value="/trainWeb/Course/selectTaskVessionDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectTaskVessionDetail(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.selectTaskVessionDetail(request); 
	}
	@ApiOperation(value="获取课程所有讲师")
	@ApiImplicitParam(name="courseId",value="课程id",required=false,paramType="query")
	@RequestMapping(value="/trainWeb/Course/selectLectures", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectLectures(HttpServletRequest request )
	{  
	 
		return	courseServer.selectLectures(request); 
	}
	@RequestMapping(value="/trainWeb/selectCourseForTMS", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectCourseForTMS(HttpServletRequest request )
	{  
		return	courseServer.selectCourseForTMS(request); 
	}

	//导入考试学员
	@ApiOperation(value="导入课程学员")
	@OperationLog(opModule = "4000_30",operType = "x_0791",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/importStudentsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importStudentsDataFile(HttpServletRequest request,Set<Employee> employeeList )
	{  
		return	courseServer.importStudentsDataFile(request,employeeList ); 
	}
	
	/*查询课程用户多维度评价*/
	@ApiOperation(value="查询用户评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','creater', 'createrId', 'taskContentReate', 'teachingRate','arrangeRate','serviceRate','materialsRate','siteFacilityRate','teachOrganizationRate','helpfulnessRate','strictRate','recommendabilityRate','impressionContent','suggestionsContent']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryMultiAngleComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryMultiAngleComment(HttpServletRequest request )
	{  
		return	courseServer.queryMultiAngleComment(request); 
	}
	
	/**提交多维度评论
	 * @param request
	 * @return
	 */
	@ApiOperation(value="提交评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="userOverallComment",value="评价",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/postCourseOverallComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject postCourseOverallComment(HttpServletRequest request )
	{  
		return	courseServer.postCourseOverallComment(request); 
	}
	
	/*查询课程任务评价*/
	@ApiOperation(value="查询课程任务评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','type', 'task','necessityRate','pertinenceRate','processRate']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseTaskEvalution", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseTaskEvalution(HttpServletRequest request )
	{  
		return	courseServer.queryCourseTaskEvalution(request); 
	}
	
	/*查询课程讲师评价*/
	@ApiOperation(value="查询课程讲师评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name', 'type','necessityRate','pertinenceRate','processRate']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "user",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseTeacherEvalution", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseTeacherEvalution(HttpServletRequest request )
	{  
		return	courseServer.queryCourseTeacherEvalution(request); 
	}
	
	/**删除评论
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="删除评论")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="评论id-多选删除时不填",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="多选删除id数组",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0792",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteCourseOverallComment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	deleteCourseOverallComment(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.deleteCourseOverallComment(request); 
	}
	/**缓存考试信息
	 * @param map
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value="/trainWeb/autoSaveTempExamination", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	autoSaveTempExamination(@RequestParam Map<String, String> map) throws Exception
	{  
		return	courseServer.autoSaveTempExamination(map); 
	}
	/**缓存视频任务等时间
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value="/trainWeb/Course/updateTaskTempCurrentTime", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	updateTaskTempCurrentTime(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.updateTaskTempCurrentTime(request); 
	}
	/**获取课程视频任务等缓存时间
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@RequestMapping(value="/trainWeb/Course/getTaskTempCurrentTime", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	getTaskTempCurrentTime(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.getTaskTempCurrentTime(request); 
	}
	
	@ApiOperation(value="获取线下任务的培训资料列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="线下任务id",required=false,paramType="query"),
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['id','title','createTime', 'creator', 'profile', 'fromSourceType','uploadFileName']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/queryOffineTaskResourceList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOffineTaskResourceList(HttpServletRequest request )
	{  
		return	courseServer.queryOffineTaskResourceList(request); 
	}
	
	
	@ApiOperation(value="添加或更新线下任务的培训资料")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="线下任务id", required=false,paramType="query"),
		@ApiImplicitParam(name="rid",value="培训资料id-编辑时必填",required=false,paramType="query"),
		@ApiImplicitParam(name="title",value="培训资料标题",required=false,paramType="query"),
		@ApiImplicitParam(name="profile",value="培训资料备注",required=true,paramType="query"),
		@ApiImplicitParam(name="fromSourceType",value="文件来源,1：来自本地; 2来自培训资源",required=true,paramType="query"),
		@ApiImplicitParam(name="otherid",value="内部资源id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/addOrEditOffineResource", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addOrEditOffineResource(@ApiParam(value = "file", required = false)@RequestParam("file") @Nullable MultipartFile docfile ,HttpServletRequest request,HttpServletResponse response) throws CloneNotSupportedException
	{   
		return 	courseServer.addOrEditOffineResource(docfile,request); 
	} 
	
	@ApiOperation(value="删除线下任务的培训资料")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="ids",value="培训资料id数组 多选删除",required=false,paramType="query",example = "['id1','id2','id3']"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0793",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/deleteOffineResources", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteOffineResources(HttpServletRequest request )
	{  
		return	courseServer.deleteOffineResources(request); 
	}
	
	@ApiOperation(value="下载课程线下任务中的培训资源文件")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="培训资源id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/downloadOfflineResourceFile", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadOfflineResourceFile(HttpServletRequest request) throws IOException{
		
		return courseServer.downloadOfflineResourceFile(request);
	}
	
	
	@ApiOperation(value="查询课程学分")
	@ApiImplicitParams({
   		@ApiImplicitParam(name="courseId",value="课程id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/queryCourseScore", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryCourseScore(HttpServletRequest request)
	{   
		return 	courseServer.queryCourseScore(request); 
	} 
	
	@ApiOperation(value="修改课程学分")
	@ApiImplicitParams({
   		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
 		@ApiImplicitParam(name="score",value="学分",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/updateCourseScore", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject updateCourseScore(HttpServletRequest request)
	{   
		return 	courseServer.updateCourseScore(request); 
	} 
	@ApiOperation(value="添加课程任务")
	@RequestMapping(value="/trainWeb/Course/addTask", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addTask(HttpServletRequest request)
	{   
		return 	courseServer.addTask(request); 
	}
	
	 
	@ApiOperation(value="获取聊天室中人员的基本信息")
	@ApiImplicitParams({
   		@ApiImplicitParam(name="groupid",value="课程id",required=false,paramType="query"),
 	})
	@RequestMapping(value = "trainWeb/Course/getUserWebChatDetail", method = RequestMethod.POST)
	public 	@ResponseBody JSONObject getUserWebChatDetail(HttpServletRequest request){
		return courseServer.getUserWebChatDetail(request);
	}
	
	@ApiOperation(value="更新人员和房间的缓存")
	@ApiImplicitParams({
   		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
   		@ApiImplicitParam(name="option",value="enter/exit",required=true,paramType="query"),
 	})
	@RequestMapping(value = "trainWeb/Course/updateUserWithRoom", method = RequestMethod.POST)
	public  	@ResponseBody JSONObject updateUserWithRoom(HttpServletRequest request){
		return courseServer.updateUserWithRoom(request);
	}
	
	/*查询讲师评价*/
	@ApiOperation(value="查询讲师评价")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','code' ,'type', 'overRate']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "overRate",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseLectureComments", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseLectureComments(HttpServletRequest request )
	{  
		return	courseServer.queryCourseLectureComments(request); 
	}
	
	/*查询课程讲师评价详情*/
	@ApiOperation(value="查询课程讲师评价详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="lid",value="讲师id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','code','knowledgeRate','attitudeRate','interactionRate','flexibleRate','explainRate' ,'createtime','avgTeacherRate']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "createtime",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseLectureCommentDetails", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseLectureCommentDetails(HttpServletRequest request )
	{  
		return	courseServer.queryCourseLectureCommentDetails(request); 
	}
	
	/*查询讲师评价详情*/
	@ApiOperation(value="查询讲师评价详情")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="lid",value="讲师id",required=true,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','ename','ecode','knowledgeRate','attitudeRate','interactionRate','flexibleRate','explainRate' ,'avgTeacherRate','createtime']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="code",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "avgTeacherRate",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryLectureDetailEvalution", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryLectureDetailEvalution(HttpServletRequest request )
	{  
		return	courseServer.queryLectureDetailEvalution(request); 
	}
	
	/**保存或者更新OTS培训任务
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="保存或者更新OTS培训任务")
	@RequestMapping(value="/trainWeb/Course/saveOrUpdateOTSTrainTask", method=RequestMethod.POST)  
	@ApiImplicitParams({
 		@ApiImplicitParam(name="courseId ",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskId ",value="任务id",required=false,paramType="query"),
		@ApiImplicitParam(name="project ",value="工程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="km",value="科目名称",required=true,paramType="query"),
		@ApiImplicitParam(name="hmi",value="hmi工程名称",required=true,paramType="query"),
		@ApiImplicitParam(name="minviewTime ",value="考试时间",required=true,paramType="query"),
		@ApiImplicitParam(name="remindertime ",value="考试结束前的提醒时间",required=true,paramType="query"),
		@ApiImplicitParam(name="scene",value="场次",required=false,paramType="query"),
		@ApiImplicitParam(name="name",value="任务名称",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",required=false,paramType="query"),
		@ApiImplicitParam(name="finishtype",value="完成时间类型",required=false,paramType="query"),
		@ApiImplicitParam(name="profile",value="备注",required=false,paramType="query"),
		@ApiImplicitParam(name="needsign",value="是否需要电子签名",required=false,paramType="query"),
		@ApiImplicitParam(name="trainRequirements",value="培训要求",required=false,paramType="query"),
		@ApiImplicitParam(name="weight",value="权重",required=false,paramType="query"),
		@ApiImplicitParam(name="startTime",value="开始时间",required=false,paramType="query"),
		@ApiImplicitParam(name="endTime",value="结束时间",required=false,paramType="query"),
		@ApiImplicitParam(name="templateId",value="工程模板id",required=false,paramType="query"),
		@ApiImplicitParam(name="fromTaskType",value="任务类型,更新ots培训练习时填写otsTrainPractice",required=false,paramType="query"),

	})
	public @ResponseBody JSONObject	saveOrUpdateOTSTrainTask(HttpServletRequest request ) throws Exception
	{  
		return	courseServer.saveOrUpdateOTSTrainTask(request); 
	}
	
	@ApiOperation(value="检测本地检测服务是否存在，是否已连接")
	@RequestMapping(value="/detectLocalEnviroment")  
	public @ResponseBody JSONObject detectLocalEnviroment(HttpServletRequest request )
	{  
		return	courseServer.detectLocalEnviroment(request); 
	}
	
	
	@ApiOperation(value="下载本地检测服务")
	@RequestMapping(value="/downLocalEnviroment")  
	public @ResponseBody JSONObject downLocalEnviroment(HttpServletRequest request )
	{  
		return	courseServer.downLocalEnviroment(request); 
	}
	
	/*查询课程培训管理列表*/
	@ApiOperation(value="查询课程培训管理列表")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
 		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ename",value="学员名称",required=false,paramType="query"),
		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','ename','ecode','project','km','hmi','conditions','mulfuctions' ,'examstate','ip','isonline','score']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "ename",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryCourseOTSTrainList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryCourseOTSTrainList(HttpServletRequest request )
	{  
		return	courseServer.queryCourseOTSTrainList(request); 
	}
	
	

	/*查询工况列表*/
	@ApiOperation(value="查询工况列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','sname','type','simultime','members','createtime','desc']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "ename",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSStandardSnapList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSStandardSnapList(HttpServletRequest request )
	{  
		return	courseServer.queryOTSStandardSnapList(request); 
	}

	

	/*下发工况或故障*/
	@ApiOperation(value="下发工况或故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="eids",value="人员id['id1','id2',...]",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectname",value="工程名",required=false,paramType="query"),
		@ApiImplicitParam(name="groups",value="工况或故障集合,[{'id':'id1','name':'name1','desc':'desc','type':'type'},{'id':'id2','name':'name2','desc':'desc','type':'type'},{'id':'id3','name':'name3','desc':'desc','type':'type'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="ptype",value="下发类型，工况0，标准故障1，高级故障通用2，高级程度故障3",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/publishOTSConfig", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOTSConfig(HttpServletRequest request )
	{  
		return	courseServer.publishOTSConfig(request); 
	}
	/*下发OTS考试*/
	@ApiOperation(value="下发OTS考试")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectname",value="工程名",required=false,paramType="query"),
 		@ApiImplicitParam(name="subject",value="科目",required=false,paramType="query"),
 		@ApiImplicitParam(name="localOTSIp",value="客户端ip",required=false,paramType="query"),
 		@ApiImplicitParam(name="examno",value="场次",required=false,paramType="query"),
 		@ApiImplicitParam(name="remindertime",value="提醒时间",required=false,paramType="query"),
 		@ApiImplicitParam(name="hmi",value="hmi工程",required=false,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/publishOTSExam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOTSExam(HttpServletRequest request)
	{  
		return	courseServer.publishOTSExam(request); 
	}
	
	/*取消故障*/
	@ApiOperation(value="取消故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="eids",value="人员id['id1','id2',...]",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectname",value="工程名",required=false,paramType="query"),
		@ApiImplicitParam(name="groups",value="工况或故障集合,[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
 		@ApiImplicitParam(name="ptype",value="下发类型，标准故障1，高级故障通用2，高级程度故障3",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/cancelOTSConfig", method=RequestMethod.POST)  
	public @ResponseBody JSONObject cancelOTSConfig(HttpServletRequest request )
	{  
		return	courseServer.cancelOTSConfig(request); 
	}
	
	@ApiOperation(value=" 活动故障取消下发故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="fid",value="取消的故障id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ptype",value="下发类型，标准故障1，高级故障通用2，高级程度故障3",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/cancelEffectOTSConfig", method=RequestMethod.POST)  
	public @ResponseBody JSONObject cancelEffectOTSConfig(HttpServletRequest request )
	{  
		return	courseServer.cancelEffectOTSConfig(request); 
	}
	
	/*查询标准故障*/
	@ApiOperation(value="查询标准故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','desc','content','type','members']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "ename",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSStandardFault", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSStandardFault(HttpServletRequest request )
	{  
		return	courseServer.queryOTSStandardFault(request); 
	}
	
	/*查询高级故障-通用故障*/
	@ApiOperation(value="查询高级故障-通用故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','desc','type','members']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "ename",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSAdvancedGeneralFault", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSAdvancedGeneralFault(HttpServletRequest request )
	{  
		return	courseServer.queryOTSAdvancedGeneralFault(request); 
	}
	
	/*查询高级故障-程度故障*/
 	@ApiOperation(value="查询高级故障-程度故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
 		@ApiImplicitParam(name="projectName",value="工程名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','desc','type','members']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "ename",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSAdvancedDegreeFault", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSAdvancedDegreeFault(HttpServletRequest request )
	{  
		return	courseServer.queryOTSAdvancedDegreeFault(request); 
	}
	
	/*查询活动故障*/
 	@ApiOperation(value="查询活动故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
  		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','desc','type','delay','targetvalue','period','members','ptype']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc，降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSEffectFault", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSEffectFault(HttpServletRequest request )
	{  
		return	courseServer.queryOTSEffectFault(request); 
	}
	
	/*查询学员的活动故障*/
 	@ApiOperation(value="查询学员的活动故障")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="",required=true,paramType="query"),
		@ApiImplicitParam(name="eid",value="学员id",required=false,paramType="query"),
 		@ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'id','name','desc','type','delay','targetvalue','period','ptype']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc，降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryTargetOTSEffectFault", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTargetOTSEffectFault(HttpServletRequest request )
	{  
		return	courseServer.queryTargetOTSEffectFault(request); 
	}
	
 	
	/*查询学员OTS培训信息*/
 	@ApiOperation(value="查询学员OTS培训信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/Course/queryStudentOTSTrain", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryStudentOTSTrain(HttpServletRequest request)
	{  
		return	courseServer.queryStudentOTSTrain(request);
	}
 	
	/*配置学员ip*/
	@ApiOperation(value="配置学员ip")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="eid",value="人员id",required=true,paramType="query"),
 		@ApiImplicitParam(name="eip",value="学员站ip地址",required=false,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/Course/configStudentStationIP", method=RequestMethod.POST)  
	public @ResponseBody JSONObject configStudentStationIP(HttpServletRequest request )
	{  
		return	courseServer.configStudentStationIP(request); 
	}
	
	/*轮询查询学员成绩*/
	@ApiOperation(value="轮询查询学员成绩")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ecode",value="学员code",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/Course/gainStudentOTSTrainResult", method=RequestMethod.POST)  
	public @ResponseBody JSONObject gainStudentOTSTrainResult(HttpServletRequest request,HttpServletResponse response,@RequestBody @Nullable Map<String,Object> info )
	{  
		return	courseServer.gainStudentOTSTrainResult(request,info); 
	}
 	
	
	/*获取服务器推送过来的学员成绩*/
	@ApiOperation(value="获取服务器推送过来的学员成绩")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ecode",value="学员code",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/Course/synGainStudentOTSScore", method=RequestMethod.POST)  
	public @ResponseBody JSONObject synGainStudentOTSScore(HttpServletRequest request,HttpServletResponse response,@RequestBody @Nullable Map<String,Object> info )
	{  
		return	courseServer.synGainStudentOTSScore(request,info); 
	}
	
	/*轮询查询学员成绩*/
	@ApiOperation(value="课程内轮询查询学员成绩")
	@ApiImplicitParams({
 		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ecode",value="学员code",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/Course/gainCourseOTSTrainResult", method=RequestMethod.POST)  
	public @ResponseBody JSONObject gainCourseOTSTrainResult(HttpServletRequest request )
	{  
		return	courseServer.gainCourseOTSTrainResult(request); 
	}
	
	/*查询OTS培训任务成绩详情*/
 	@ApiOperation(value="查询OTS培训任务成绩详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="ename",value="学员名称",required=false,paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="[ 'eid','ename','studytime','SignImg','escore','process','courseid','coursename','taskid','taskname','examid','start','end','name','code','km','project','totalScore','score','stationNo','examno','pecent','answerid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc，降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "eid",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/queryOTSTrainScoreDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryOTSTrainScoreDetail(HttpServletRequest request )
	{  
		return	courseServer.queryOTSTrainScoreDetail(request); 
	}
 	
	@ApiOperation(value="导出OTS培训任务成绩详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query"),
 		@ApiImplicitParam(name="sname",value="学员名称",required=false,paramType="query"),
		@ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",defaultValue="['start','end','name','code','stationNo','km','project','totalScore','score','examno','pecent']",readOnly = true,required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",defaultValue="id",readOnly = true,required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue = "desc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue = "name",required=true,paramType="query"),
	 	@ApiImplicitParam(name="project",value="工程名称",required=true,paramType="query"),
	 	@ApiImplicitParam(name="km",value="科目名称",required=false,paramType="query"),
	 	
	})
	@RequestMapping(value="/trainWeb/Course/exportOTSTrainScoreDetail", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportOTSTrainScoreDetail(HttpServletRequest request) throws IOException{
		return courseServer.exportOTSTrainScoreDetail(request);
	}
	
	@ApiOperation(value = "创建全景培训任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "forCourse", required = false, paramType = "form"),
		@ApiImplicitParam(name = "name", value = "实训名称", required = true, paramType = "form"),
		@ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "form"),
		@ApiImplicitParam(name = "ownerid", value = "课程id", required = true, paramType = "form"),
	})
	@RequestMapping(value = "/trainWeb/Course/addPanoPractice", method = RequestMethod.POST)
	public @ResponseBody JSONObject addPanoPractice(HttpServletRequest request, @ApiParam(value = "file", required = false) @RequestParam(value = "fromFile", required = false) MultipartFile[] fromFile) throws Exception {
		return courseServer.addPanoPractice(request, fromFile);
	}
	
	@ApiOperation(value = "编辑全景实训任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "实训id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "实训名称", required = false, paramType = "query"),
		@ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query"),
		@ApiImplicitParam(name = "ownerid", value = "课程id", required = true, paramType = "query"),
	})
	@RequestMapping(value = "/trainWeb/Course/updatePanoPractice", method = RequestMethod.POST)
	public @ResponseBody JSONObject updatePanoPractice(HttpServletRequest request) {
		return courseServer.updatePanoPractice(request);
	}
	
	@ApiOperation(value = "获取课程全景任务列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识，请填写['id','name','remark','createBy','createTime','oper']", 
				required = true, paramType = "query"),
		@ApiImplicitParam(name = "idcolumn", value = "id列，请填写id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页的数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "ownerid", value = "课程id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "实训名称", required = false, paramType = "query"),
	})
	@RequestMapping(value = "/trainWeb/Course/getCoursePanoPractice", method = RequestMethod.POST)
	public @ResponseBody JSONObject getCoursePanoPractice(HttpServletRequest request) {
		return courseServer.getCoursePanoPractice(request);
	}
	
	@ApiOperation(value = "删除课程任务下的全景培训")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ids", value = "['id1', 'id2', 'id3', ...]", required = true, paramType = "query"),
		@ApiImplicitParam(name = "ownerid", value = "课程id", required = true, paramType = "query"),
	})
	@RequestMapping(value = "/trainWeb/Course/deletePanoPractice", method = RequestMethod.POST)
	public @ResponseBody JSONObject deletePanoPractice(HttpServletRequest request) {
		return courseServer.deletePanoPractice(request);
	}
	
	/**保存或者更新360全景培训任务
	 * @param request
	 * @return
	 * @throws Exception
	 */
	@ApiOperation(value="保存或者更新360全景培训任务")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="panoid",value="仿真实训id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="任务id",required=false,paramType="query"),
		@ApiImplicitParam(name="title",value="标题",required=true,paramType="query"),
		@ApiImplicitParam(name="mustDone",value="是否必修",defaultValue = "true",required=true,paramType="query",dataType = "Boolean"),
		@ApiImplicitParam(name="finishType",value="完成时间1为不限时",defaultValue = "1",required=true,paramType="query",dataType = "int"),
		@ApiImplicitParam(name="startTime",value="开始时间",required=false,paramType="query"),
		@ApiImplicitParam(name="endTime",value="结束时间",required=false,paramType="query"),
		@ApiImplicitParam(name="weight",value="权重",required=false,paramType="query"),
		@ApiImplicitParam(name="profile",value="说明",required=false,paramType="query"),
		@ApiImplicitParam(name="needsign",value="是否需要签名",required=false,dataType = "Boolean"),
		@ApiImplicitParam(name="trainRequirements",value="培训需求",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/saveOrEditTrainPanoTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject saveOrEditTrainPanoTask(HttpServletRequest request )
	{  
		return	courseServer.saveOrEditTrainPanoTask(request); 
	}
	
	@ApiOperation(value="删除课程下的培训场景")
	@ApiImplicitParams({
		@ApiImplicitParam(name="ownerid",value="课程id",required=false,paramType="query"),
		@ApiImplicitParam(name="ids",value="用户id数组,为空时填写:[]。",required=true,paramType="query",example = "['id1','id2','id3']"),
	})
 	@RequestMapping(value="/trainWeb/Course/deletePanoTrain", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deletePanoTrain(HttpServletRequest request )
	{  
		return	courseServer.deletePanoTrain(request); 
	}
	
	@ApiOperation(value="同步360全景培训任务成绩")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="课程任务id",required=true,paramType="query"),
	})
	@OperationLog(opModule = "4000_30",operType = "x_0794",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/synCoursePanoTask", method=RequestMethod.POST)  
	public @ResponseBody JSONObject synCoursePanoTask(HttpServletRequest request) throws Exception
	{  
		return	courseServer.synCoursePanoTask(request); 
	}
	
	/*检测课程OTS任务是否已完成*/
 	@ApiOperation(value="检测学员课程OTS任务完成状态")
	@ApiImplicitParams({
		@ApiImplicitParam(name="courseid",value="课程id",required=true,paramType="query"),
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/checkOTSTrainState", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkOTSTrainState(HttpServletRequest request )
	{  
		return	courseServer.checkOTSTrainState(request); 
	}
	
	/*检测课程OTS任务是否已完成*/
 	@ApiOperation(value="检测学员的考试状态")
 	@ApiImplicitParams({
		@ApiImplicitParam(name="taskid",value="任务id",required=true,paramType="query")
	})
	@RequestMapping(value="/trainWeb/Course/checkStudentExanState", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkStudentExanState(HttpServletRequest request )
	{  
		return	courseServer.checkStudentExanState(request); 
	}
 	
	@ApiOperation(value="自动添加课程成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="课程id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/Course/autoAddMember", method=RequestMethod.POST)  
	public @ResponseBody JSONObject autoAddMember(HttpServletRequest request )
	{  
		return	courseServer.autoAddMember(request); 
	}
	
	/**导出课程概述下的学员统计表
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@OperationLog(opModule = "4000_30",operType = "x_0795",operDesc = "")
	@RequestMapping(value="/trainWeb/Course/exportStudentStatistic", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportStudentStatistic(HttpServletRequest request) throws Exception{
		
		return courseServer.exportStudentStatistic(request);
	}
	
	
}
