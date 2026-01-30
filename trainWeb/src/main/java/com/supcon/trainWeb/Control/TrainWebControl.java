package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.trainWeb.Server.TrainPlanServer;
import com.supcon.trainWeb.Server.TrainWebServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Api(value="培训管理中介者工程调用接口",tags="培训管理中介者管理接口")
@RestController
public class TrainWebControl {
	@Autowired
	private TrainWebServer trainWebServer;
	
	@ApiOperation(value="创建问卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="问卷名称",required=true,paramType="form"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="form"),
	    @ApiImplicitParam(name="typeid",value="类别id",required=true,paramType="form"),
 	    @ApiImplicitParam(name="starttime",value="开始时间yyyy-mm-dd",required=false,paramType="form"),
	    @ApiImplicitParam(name="endtime",value="结束时间yyyy-mm-dd",required=false,paramType="form"),
 	    @ApiImplicitParam(name="isAnonymous",value="是否匿名(1:是，0:否)",required=true,paramType="form"),
	})
	@RequestMapping(value="/trainWeb/addQuestionnaire", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addQuestionnaire(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
 
		return 	trainWebServer.addQuestionnaire(request,fromFile); 
	}
	 
	@RequestMapping(value="/trainWeb/queryTrainSystemItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryTrainSystemItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryTrainSystemItem(request); 
	}
	
	@ApiIgnore
	@RequestMapping(value="/trainWeb/updateQuestionnaire", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject updateQuestionnaire(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.updateQuestionnaire(request); 
	}
	@RequestMapping(value="/trainWeb/queryTrainSystemWFInfo", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryTrainSystemWFInfo(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryTrainSystemWFInfo(request); 
	} 	
	@RequestMapping(value="/trainWeb/saveTrainSystemWF", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject saveTrainSystemWF(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.saveTrainSystemWF(request); 
	}
	@RequestMapping(value="/trainWeb/querytrainSystemWffield", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querytrainSystemWffield(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.querytrainSystemWffield(request); 
	}
	
	
	@Autowired
	public TrainPlanServer trainPlanServer;
	
	@ApiOperation(value="查询问卷列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','name','type','usernumber','IsAnonymous','creater','creatertime','state','isClose','remark','filePath','fileUrl','oper']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(创建时间createTime、问卷名称name、发布状态state、备注remark、分类type、创建人creater)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectQuestionnaire", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selectQuestionnaire(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectQuestionnaire(request); 
	}
	
	/**复制问卷
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value="复制问卷")
	@ApiImplicitParams({
		@ApiImplicitParam(name="id",value="问卷id",required=true,paramType="query"),
		@ApiImplicitParam(name="typeid",value="类型id",required=true,paramType="query"),
		@ApiImplicitParam(name="isAnonymous",value="是否匿名0否 1是", defaultValue = "0",dataType="int",required=true,paramType="query"),
		@ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
 		@ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
 		@ApiImplicitParam(name="type",value="请求类型，默认填写forCourse",required=true,paramType="query"),
 		@ApiImplicitParam(name="ownerid",value="所属对象id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/copyQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	copyQuestionnaire(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile ) throws Exception
	{  
		return	trainWebServer.copyQuestionnaire(request,fromFile); 
	}
	
	@ApiOperation(value="查询树节点")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="rootid",value="根节点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryTypeTree", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryTypeTree(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryTypeTree(request); 
	}
	
	@ApiOperation(value="删除班级、问卷、考试、课程对象")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="批量删除删除班级、问卷、考试、课程对象的id，填写格式：['id1','id2','id3',...],",required=true,paramType="query"),
	 })
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0813",operDesc = "")
	@RequestMapping(value="/trainWeb/forceDelete", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject forceDelete(HttpServletRequest request)
	{  
		return 	trainWebServer.forceDeleteTrainObject(request); 
	}
	
	

	
	
	@ApiOperation(value="添加树节点")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentid",value="父节点id",required=true,paramType="query"),
	    @ApiImplicitParam(name="rootid",value="根节点id(添加计分题目类别、调查题目类别、课件库、视频库、资源库、图书库节点时必填)",required=false,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编号(计分题目类别、调查题目类别填写)",required=false,paramType="query"),
	    @ApiImplicitParam(name="Name",value="节点名",required=true,paramType="query")
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0814",operDesc = "")
	@RequestMapping(value="/trainWeb/addCommtree", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addCommtree(HttpServletRequest request )
	{  
		return	trainWebServer.addCommtree(request); 
	}
	@RequestMapping(value="/trainWeb/queryTrainSystemItemInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainSystemItemInfo(HttpServletRequest request )
	{  
		return	trainWebServer.queryTrainSystemItemInfo(request); 
	}
	
	@ApiOperation(value = "添加培训体系项")
	@OperationLog(opModule = "1000_Trainmgr",operType = "trainsystemtask_4",operDesc = "")
	@RequestMapping(value="/trainWeb/addTrainSystemItem", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addTrainSystemItem(HttpServletRequest request )
	{  
		return	trainWebServer.addTrainSystemItem(request); 
	}
	@ApiOperation(value = "编辑培训体系项")
	@OperationLog(opModule = "1000_Trainmgr",operType = "trainsystemtask_5",operDesc = "")
	@RequestMapping(value="/trainWeb/editTrainSystemItem", method=RequestMethod.POST)  
	public @ResponseBody JSONObject editTrainSystemItem(HttpServletRequest request )
	{  
		return	trainWebServer.editTrainSystemItem(request); 
	}

	@ApiOperation(value = "删除培训体系项")
	@OperationLog(opModule = "1000_Trainmgr",operType = "trainsystemtask_6",operDesc = "")
	@RequestMapping(value="/trainWeb/delTrainSystemItem", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delTrainSystemItem(HttpServletRequest request )
	{  
		return	trainWebServer.delTrainSystemItem(request); 
	}
 
	
	@ApiOperation(value="编辑树节点")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="rootid",value="根节点id(添加计分题目类别、调查题目类别必填)",required=false,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编号(计分题目类别、调查题目类别填写)",required=false,paramType="query"),
	    @ApiImplicitParam(name="Name",value="节点名",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="节点id",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0815",operDesc = "")
	@RequestMapping(value="/trainWeb/editCommtree", method=RequestMethod.POST)  
	public @ResponseBody JSONObject editCommtree(HttpServletRequest request )
	{  
		return	trainWebServer.editCommtree(request); 
	}
	
	@ApiOperation(value="删除树节点")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="节点id",required=true,paramType="query")
	 })
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0816",operDesc = "")
	@RequestMapping(value="/trainWeb/delCommtree", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delCommtree(HttpServletRequest request)
	{  
		return	trainWebServer.delCommtree(request);
	}
 
	@ApiIgnore
	@RequestMapping(value="/trainWeb/addOrEditQuestionnaire", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditQuestionnaire(HttpServletRequest request )
	{  
		return	trainWebServer.addOrEditQuestionnaire(request); 
	}
	
	@ApiOperation(value="查询所有难度")
	@RequestMapping(value="/trainWeb/selectDifficult", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectDifficult(HttpServletRequest request )
	{  
		return	trainWebServer.selectDifficult(request); 
	}
	
	@ApiOperation(value="查询所有标签")
	@RequestMapping(value="/trainWeb/queryTrainTags", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTrainTags(HttpServletRequest request )
	{  
		return	trainWebServer.queryTags(request); 
	}
	
	@ApiOperation(value="查询授课列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写[ 'id','applyname','applytime','courseId','name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf','creater', 'creatertime', 'state','remark','goal','typeid','wfid','start','end','filePath','fileUrl','planName','planId']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="code",value="过滤编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="coursename",value="课程名称",required=false,paramType="query"),
	    @ApiImplicitParam(name="applyname",value="过滤制单人名称",required=false,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(表单编码id、制单时间applytime、课程名称name、发布状态state、分类type、开放isopentext、学分score、创建人creater、创建时间creatertime、备注remark、简介goal、开始时间start、结束时间end)",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="lectureId",value="讲师id",required=false,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryActiveLectureCourseList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryActiveLectureCourseList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryActiveLectureCourseList(request); 
	}
	
	@ApiOperation(value="查询案例视频申请列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识，请填写['id','creater','createrId','createTime','itemId','ApplyName','ApplyId','itemName','style','styleId','type','typeId','remark']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="code",value="过滤编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="videoname",value="过滤视频名称",required=false,paramType="query"),
	    @ApiImplicitParam(name="applyname",value="过滤申请人名称",required=false,paramType="query"),
	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(表单编码id、制单时间createTime、申请人ApplyName、名称itemName、类型type、类别style、备注remark)",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/queryActiveApplyVideoList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryActiveApplyVideoList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.queryActiveApplyVideoList(request); 
	}
	
	@ApiOperation(value="删除试卷")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="批量删除试卷的id，填写格式：['id1','id2','id3',...],",required=true,paramType="query"),
 	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0817",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteRepositoryPaper", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deletePaper(HttpServletRequest request )
	{  
		return	trainWebServer.deleteRepositoryPaper(request);  
	}
	
	/**下载考试、课程、班级学员模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载考试、课程、班级学员模板")
	@RequestMapping(value="/trainWeb/downloadStuModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadStuModule(HttpServletRequest request) throws IOException
	{  
		return	trainWebServer.downloadStuModule(request); 
	}	
	
	//导入考试学员
	@ApiOperation(value="导入考试学员")
	@RequestMapping(value="/trainWeb/importStudentsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importStudentsDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	trainWebServer.importStudentsDataFile(fromFile,request ); 
	}
	/**外部方法确认 ark消息队列
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/mqArk", method=RequestMethod.GET)  
	public @ResponseBody JSONObject mqArk(HttpServletRequest request )
	{  
		return trainWebServer.mqArk(request);  
	}
	/**下载培训档案记录导入模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载培训档案记录导入模板")
	@RequestMapping(value="/trainWeb/downloadTrainReocrdModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadTrainReocrdModule(HttpServletRequest request) throws IOException
	{  
		return	trainWebServer.downloadTrainReocrdModule(request); 
	}

	@ApiOperation(value="课程、考试、班级、问卷、学习项目、人才培训计划、积分、积分商品的结案与取消结案")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="课程、考试、班级、问卷、学习项目、人才培训计划、积分、积分商品数组、竞赛",required=true,paramType="query",dataType = "String",example = "['id1','id2','id3']"),
 	    @ApiImplicitParam(name="state",value="0（结案）或者（1）取消结案",required=true,paramType="query"),
	})
	// opModule = "${LangHelper.getMessage('4000_30')}"
	@OperationLog(opModule = "4000_30", operType = "x_0761", operDesc = "")
	@RequestMapping(value="/trainWeb/OpenOrClose", method=RequestMethod.POST)  
	public @ResponseBody JSONObject openOrClose(HttpServletRequest request )
	{  
		return	trainWebServer.openOrClose(request); 
	}

	@ApiOperation(value = "添加管理员成员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/addAuthorityMember", method = RequestMethod.POST)
	public JSONObject addAuthorityMember(HttpServletRequest request) {
		return trainWebServer.addAuthorityMember(request);
	}

	@ApiOperation(value = "添加管理员成员——部门")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/addAuthorityMember_Department", method = RequestMethod.POST)
	public JSONObject addAuthorityMember_Department(HttpServletRequest request) {
		return trainWebServer.addAuthorityMember_Department(request);
	}

	@ApiOperation(value = "添加管理员成员——职位")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/addAuthorityMember_Quarters", method = RequestMethod.POST)
	public JSONObject addAuthorityMember_Quarters(HttpServletRequest request) {
		return trainWebServer.addAuthorityMember_Quarters(request);
	}

	@ApiOperation(value = "查询管理员成员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'eid', 'ownerid', 'name', 'type', 'createTime', 'oper']", readOnly = true, required = true, paramType = "query"),
			@ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "filter_name", value = "成员名称", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/queryAuthorityMember", method = RequestMethod.POST)
	public JSONObject queryAuthorityMember(HttpServletRequest request) {
		return trainWebServer.queryAuthorityMember(request);
	}

	@ApiOperation(value = "删除管理员成员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/deleteAuthorityMember", method = RequestMethod.POST)
	public JSONObject deleteAuthorityMember(HttpServletRequest request) {
		return trainWebServer.deleteAuthorityMember(request);
	}

	@ApiOperation(value = "判断当前登录人员是否有管理端权限")
	@ResponseBody
	@RequestMapping(value = "/trainWeb/hasAdminAuthority", method = RequestMethod.POST)
	public JSONObject hasAdminAuthority() {
		return trainWebServer.hasAdminAuthority();
	}
	
	@ApiOperation(value = "九江定制项目-获取操作导航的操作数")
	@RequestMapping(value="/trainWeb/getOperDataTree", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject getOperDataTree(HttpServletRequest request)
	{  
		return 	trainWebServer.getOperDataTree(request); 
	}
	
	
	
}
