package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.MultipartFileParam;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.TrainInstitution;
import com.supcon.trainWeb.Entity.TrainSpace;
import com.supcon.trainWeb.Server.QuestionServer;
import com.supcon.trainWeb.Server.TrainResourceServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.DefaultMultipartHttpServletRequest;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.util.Map;
/**培训资源控制类
 * @author liyiwei
 *2019-11-17
 */
/**
 * @author liyiwei
 *
 */
@Api(value="资源库管理接口",tags="资源库管理接口")
@RestController //RequestBody处于默认活动状态，将方法返回值添加到相应中
public class TrainResourseControl {
	@Autowired
	private TrainResourceServer trainWebServer;
	@Autowired
	private QuestionServer questionServer;
	//#######################################################################  课件
	/**添加课件
	 * @param fromFile 文件上传参数
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return Map<result, Success/Fail>返回添加成功或失败对象
	 */
	@ApiIgnore
	@ApiOperation("添加课件")
	@RequestMapping(value="/trainWeb/addCourseware", method=RequestMethod.POST)  
	public Map<String, Object> addLecturer(@ApiParam(value = "file", required = false)@RequestParam("fromFile") @Nullable MultipartFile fromFile ,HttpServletRequest request,HttpServletResponse response)
	{  
		 
		
		 
		
		return 	trainWebServer.addCourseware(fromFile,request); 
	}
	/**删除课件
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiIgnore
	@ApiOperation("删除课件")
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_103",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteCourseware", method=RequestMethod.POST)  
	public JSONObject deleteCourseware(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.deleteCourseware(request); 
	}
	/**修改课件
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiIgnore
	@ApiOperation("修改课件")
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_102",operDesc = "")
	@RequestMapping(value="/trainWeb/updateCourseware", method=RequestMethod.POST)  
	public JSONObject updateCourseware(@ApiParam(value = "file", required = false)@RequestParam("fromFile") @Nullable MultipartFile fromFile,HttpServletRequest request)
	{  
		return 	trainWebServer.updateCourseware(fromFile,request); 
	}
	/**查询课件或初始化课件列表
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiIgnore
	@ApiOperation("查询课件列表")
	@RequestMapping(value="/trainWeb/selectCourseware", method=RequestMethod.POST)  
	public JSONObject selectCourseware(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectCourseware(request); 
	}
	
	//#######################################################################  讲师
	
	/**添加讲师
	 * @param lecturer 讲师对象
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return Map<result, Success/Fail>返回添加成功或失败对象
	 */
	@ApiOperation(value="添加讲师")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="讲师名",required=true,paramType="query"),
	    @ApiImplicitParam(name="remarks",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="specility",value="专长",required=false,paramType="query"),
	    @ApiImplicitParam(name="employeeID",value="内部讲师id，添加内部讲师必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="workcode",value="编号",required=false,paramType="query"),
	    @ApiImplicitParam(name="trainInstitution",value="所属机构id",required=false,paramType="query"),
		@ApiImplicitParam(name="professionalTypeId",value="专业类型id",required=false,paramType="query"),
		@ApiImplicitParam(name="lecturerLevelId",value="讲师级别id",required=false,paramType="query"),
	    @ApiImplicitParam(name="type",value="讲师类型，内部讲师inner,外部讲师out",required=true,paramType="query",allowableValues="inner,out"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_101",operDesc = "")
	@RequestMapping(value="/trainWeb/addLecturer", method=RequestMethod.POST)  
	public Map<String, Object> addLecturer(@ApiIgnore(value = "讲师")Lecturer lecturer,HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.addLecturer(request,lecturer); 
	}
	/**删除讲师
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="删除讲师")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="讲师id，填写格式['id1','id2','id3',...]",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_106",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteLecturer", method=RequestMethod.POST)  
	public Map<String, Object> deleteLecturer(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.deleteLecturer(request); 
	}
	/**修改讲师
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="修改讲师")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="讲师id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="讲师名,内部讲师不必填写",required=false,paramType="query"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="specilly",value="专长",required=false,paramType="query"),
	    @ApiImplicitParam(name="outterCode",value="外部讲师的编号",required=false,paramType="query"),
		@ApiImplicitParam(name="professionalTypeId",value="专业类型id",required=false,paramType="query"),
		@ApiImplicitParam(name="lecturerLevelId",value="讲师级别id",required=false,paramType="query"),
	    @ApiImplicitParam(name="trainInstitutionID",value="所属机构id",required=false,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_105",operDesc = "")
	@RequestMapping(value="/trainWeb/updateLecturer", method=RequestMethod.POST)  
	public Map<String, Object> updateLecturer(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.updateLecturer(request); 
	}
	/**查询讲师或初始化讲师列表
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="查询讲师列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','ownerInstitution','ownerInstitutionid','workcode','specility','type', 'professionalType', 'lecturerLevel', 'remark','typeid']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectLecturer", method=RequestMethod.POST)  
	public JSONObject selectLecturer(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectLecturer(request); 
	}
	//#######################################################################  培训机构
	
	/**添加培训机构
	 * @param request 客户端请求对象
	 * @return Map<result, Success/Fail>返回添加成功或失败对象
	 */
	@ApiOperation(value="添加培训机构")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="remarks",value="备注",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_107",operDesc = "")
	@RequestMapping(value="/trainWeb/addTrainInstitution", method=RequestMethod.POST)  
	public Map<String, Object> addTrainingAgency(@ApiIgnore(value = "培训机构")TrainInstitution trainInstitution,HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.addTrainingAgency(request,trainInstitution); 
	}
	/**删除培训机构
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="删除培训机构")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="培训机构id",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_109",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteTrainInstitution", method=RequestMethod.POST)  
	public Map<String, Object> deleteTrainingAgency(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.deleteTrainingAgency(request); 
	}
	/**修改培训机构
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="修改培训机构")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="培训机构id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="remarks",value="备注",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_108",operDesc = "")
	@RequestMapping(value="/trainWeb/updateTrainInstitution", method=RequestMethod.POST)  
	public Map<String, Object> updateTrainingAgency(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.updateTrainingAgency(request); 
	}
	/**查询培训机构或初始化培训机构列表
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="查询培训机构")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','remark']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectTrainInstitution", method=RequestMethod.POST)  
	public JSONObject selectTrainingAgency(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectTrainingAgency(request); 
	}
	/**查询培训机构列表返回给前端
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiOperation(value="查询培训机构列表")
	@RequestMapping(value="/trainWeb/selectTrainInstitutionList", method=RequestMethod.POST)  
	public JSONObject selectTrainingAgencyList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.selectTrainingAgencyList(request);
	}
		
	//#######################################################################  培训场地
	
	/**添加培训场地
	 * @param fromFile 文件上传参数
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return Map<result, Success/Fail>返回添加成功或失败对象
	 */
	@ApiOperation(value="添加培训场地")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="remarks",value="备注",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/addTrainSpace", method=RequestMethod.POST)  
	public Map<String, Object> addTrainingGround(@ApiIgnore(value = "培训场地")TrainSpace trainSpace,HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.addTrainingGround(request,trainSpace); 
	}
	/**删除培训场地
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="删除培训场地")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="培训场地id",required=true,paramType="query"),
	 })
	@OperationLog(opModule = "1000_Trainmgr",operType = "3000_109",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteTrainSpace", method=RequestMethod.POST)  
	public Map<String, Object> deleteTrainingGround(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.deleteTrainingGround(request); 
	}
	/**修改培训场地
	 * @param request 客户端请求对象
	 * @return
	 */
	@ApiOperation(value="修改培训场地")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="培训场地id",required=true,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="remarks",value="备注",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/updateTrainSpace", method=RequestMethod.POST)  
	public Map<String, Object> updateTrainingGround(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	trainWebServer.updateTrainingGround(request); 
	}
	/**查询培训场地或初始化培训场地列表
	 * @param request 客户端请求对象
	 * @param response服务端响应对象
	 * @return
	 */
	@ApiOperation(value="查询培训场地")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','name','remark']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/selectTrainSpace", method=RequestMethod.POST)  
	public JSONObject selectTrainingGround(HttpServletRequest request)
	{  
		return 	trainWebServer.selectTrainingGround(request); 
	}
	//#######################################################################  题库操作

	@ApiIgnore
	@Deprecated
	@RequestMapping(value="/trainWeb/addRepositoryQuestion", method=RequestMethod.POST)  
	public JSONObject  addQuestion(HttpServletRequest request)
	{  
		return 	questionServer.addRepositoryQuestion(request); 
	}
	@ApiIgnore
	@Deprecated
	@RequestMapping(value="/trainWeb/deleteRepositoryQuestion", method=RequestMethod.POST)  
	public JSONObject deleteQuestion(HttpServletRequest request)
	{  
		return 	questionServer.deleteRepositoryQuestion(request); 
	}

	
	@ApiIgnore
	@Deprecated
	@RequestMapping(value="/trainWeb/updateRepositoryFillQuestion", method=RequestMethod.POST)  
	public JSONObject updateRepositoryFillQuestion(HttpServletRequest request)
	{  
		return 	questionServer.updateRepositoryFillQuestion(request); 
	}
	
	@ApiOperation(value="编辑题目",notes="题目数据data以网页上的数据为准")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="题目数据",required=true,paramType="query",
	    		example="{'fortype':null,'code':'Q76','showRefCode':'','qtype':'255','answertype':0,'perAnswer':null,'difficult':1,'qtypeid':'21299049-cc79-4cef-b868-6d93a5a31f27','title':'<div>\n\tq <input placeholder=\"填空::1:1\" readonly=\"readonly\" class=\"answerplugin\" score=\"1\" peranswer=\"\" code=\"11\" defaultshow=\"\" no=\"\" answer=\"1\" id=\"963e243a1c6459d0c6c91c7c2aa3f575\" type=\"text\" /> \n</div>','type':'填空题','questiontype':'fillquestionexam','seen':true,'showRefValue':'','score':1,'questiondesc':'qq','refShowList':[],'analyze':'','topic':'sds','id':'5117b785-2a0c-4f51-a4b4-72850658bc02','state':'','tag':{'values':[],'options':[{'label':'化学','value':'trainTag_1'},{'label':'力学','value':'trainTag_2'},{'label':'电学','value':'trainTag_3'}]},'answer':[{'id':'963e243a1c6459d0c6c91c7c2aa3f575','type':'1','answer':'1','no':'','score':'1','code':'11','defaultshow':'','peranswer':''}],'filterTagText':'q'}"
	)})
	@RequestMapping(value="/trainWeb/updateRepositoryQuestion", method=RequestMethod.POST)  
	public JSONObject updateQuestion(HttpServletRequest request)
	{  
		return 	questionServer.updateRepositoryQuestion(request); 
	}
	
	@ApiOperation(value="查询题目数据")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="题目id",required=true,paramType="query")
	 })
	@RequestMapping(value="/trainWeb/selectQuestionJsonDataById", method=RequestMethod.POST)  
	public JSONObject selectQuestionJsonDataById(HttpServletRequest request)
	{  
		return 	questionServer.selectQuestionJsonDataById(request); 
	}
	
	@ApiOperation(value = "判断视频处理状态")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "资源id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/videoProcessComplete", method = RequestMethod.POST)
	public JSONObject videoProcessComplete(HttpServletRequest request) {
		return trainWebServer.videoProcessComplete(request);
	}
	
	@ApiOperation(value="添加或编辑知识库")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="resourceItemid",value="资源id，编辑时必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="name",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="code",value="编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="id",value="类别id",required=true,paramType="query"),
	    @ApiImplicitParam(name="resourcetype",value="文件类型，1:课件,2:word,3:excel,4:pdf,7:ppt,8:外部scorm课件",required=true,paramType="query",allowableValues="1,2,3,4,7,8"),
	    @ApiImplicitParam(name="type",value="资源类型，7:资源库,8:课件库,9:视频库,10:图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
	 })
	@RequestMapping(value="/trainWeb/addOrEditResource", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addOrEditResource(@ApiIgnore DefaultMultipartHttpServletRequest request,HttpServletResponse response,@ApiParam(value = "file", required = false)@RequestParam(value="file",required=false) MultipartFile file) throws CloneNotSupportedException
	{   
		return 	trainWebServer.addOrEditResource( request,file); 
	} 
	
	@ApiOperation(value="查询资源管理员列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','code','name','dep']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="资源类型，7：资源库，8：课件库，9：视频库，10：图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
	})
	@RequestMapping(value="/trainWeb/queryResourceAdmin", method=RequestMethod.POST)  
	public   JSONObject queryResourceAdmin( HttpServletRequest request)  
	{   
		return 	trainWebServer.queryResourceAdmin( request); 
	} 
	
	@ApiOperation(value="查询资源列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['oper','resourcetypetext','code','name','remark','type','lastEmployee','updatetime','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype','viewcount','collectcount','surl']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="类别id",required=true,paramType="query"),
	    @ApiImplicitParam(name="state",value="资源状态，0：全部，1：收藏，2：未收藏，’我收藏的‘勾选传1，没选传0",required=true,paramType="query",allowableValues="0,1,2"),
		@ApiImplicitParam(name="myPublish",value="我发布的，勾选传1，没选不传",required=false,paramType="query"),
		@ApiImplicitParam(name="myDownload",value="我下载的，勾选传1，没选不传",required=false,paramType="query")
	})
	@RequestMapping(value="/trainWeb/queryResource", method=RequestMethod.POST)  
	public JSONObject queryResource(HttpServletRequest request)
	{
		return trainWebServer.queryResource(request);
	} 
	
	@ApiOperation(value="查询知识库统计分析")
//	@ApiImplicitParams({
//	    @ApiImplicitParam(name="type",value="资源类型，7：资源，8：课件，9：视频，10：图书",required=true,paramType="query",allowableValues="7,8,9,10"),
//	    @ApiImplicitParam(name="analyzetype",value="分析类型，0：按收藏量，1：按点击量",required=true,paramType="query",allowableValues="0,1"),
//	})
	@RequestMapping(value="/trainWeb/queryresourceanayze", method=RequestMethod.POST)  
	public   JSONObject queryresourceanayze( HttpServletRequest request)  
	{   
		return 	trainWebServer.queryresourceanayze( request); 
	}
	@ApiOperation(value="资源点击量加一次")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="资源id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/addViewCount", method=RequestMethod.POST)  
	public synchronized JSONObject addViewCount( HttpServletRequest request)  
	{   
		return 	trainWebServer.addViewCount( request); 
	} 
	@ApiOperation(value="资源收藏量加一次")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="资源id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/trainWeb/addCollectCount", method=RequestMethod.POST)  
	public   JSONObject addCollectCount( HttpServletRequest request)  
	{   
		return 	trainWebServer.addCollectCount( request); 
	} 
	@ApiOperation(value="删除资源")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="资源id,填写格式：['id1','id2','id3',...]",required=true,paramType="query"),
 	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0806",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteResourceItem", method=RequestMethod.POST)  
	public   JSONObject deleteResourceItem( HttpServletRequest request)  
	{   
		return 	trainWebServer.deleteResourceItem( request); 
	} 
	@ApiOperation(value="添加资源管理员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="employeeids",value="用户id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id2'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="资源类型，7：资源库，8：课件库，9：视频库，10：图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
 	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0807",operDesc = "")
	@RequestMapping(value="/trainWeb/addAdmin", method=RequestMethod.POST)  
	public   JSONObject addAdmin( HttpServletRequest request)  
	{   
		return 	trainWebServer.addAdmin( request); 
	}
	@ApiOperation(value="删除资源管理员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="employeeids",value="用户id,填写格式：['id1','id2','id3',...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="资源类型，7：资源库，8：课件库，9：视频库，10：图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
 	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0808",operDesc = "")
	@RequestMapping(value="/trainWeb/delAdmin", method=RequestMethod.POST)  
	public   JSONObject delAdmin( HttpServletRequest request)  
	{   
		return 	trainWebServer.delAdmin( request); 
	} 
	@ApiOperation(value="查询当前用户是否有资源权限")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="资源类型，7：资源库，8：课件库，9：视频库，10：图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
 	})
	@RequestMapping(value="/trainWeb/queryResourceAdminRight", method=RequestMethod.POST)  
	public   JSONObject queryResourceAdminRight( HttpServletRequest request)  
	{   
		return 	trainWebServer.queryResourceAdminRight( request); 
	} 
	@ApiOperation(value="查询资源用户列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','type','name','eId','right','remark']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="type",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="类别id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/queryResourceUser", method=RequestMethod.POST)  
	public   JSONObject queryResourceUser( HttpServletRequest request)  
	{   
		return 	trainWebServer.queryResourceUser( request); 
	} 
	@ApiOperation(value="收藏资源")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="资源id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/collectResource", method=RequestMethod.POST)  
	public   JSONObject collectResource( HttpServletRequest request)  
	{   
		return 	trainWebServer.collectResource( request); 
	} 
	
	@ApiOperation(value="添加资源用户")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="用户类型，1：员工，2：部门",required=true,paramType="query",allowableValues="1,2"),
	    @ApiImplicitParam(name="employeeids",value="用户id，类型为员工时，此项必填。填写格式: id1,id2,id3,...",required=false,paramType="query"),
	    @ApiImplicitParam(name="depids",value="部门id，类型为部门时，此项必填。填写格式: id1,id2,id3,...",required=false,paramType="query"),
	    @ApiImplicitParam(name="right",value="用户权限，0：全部，1：查看，2：下载",required=true,paramType="query",allowableValues="0,1,2"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="id",value="类别id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/addResourceUserRight", method=RequestMethod.POST)  
	public   JSONObject addResourceUserRight( HttpServletRequest request)  
	{   
		return 	trainWebServer.addResourceUserRight( request); 
	} 
	@ApiOperation(value="删除资源用户")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="用户或部门id，填写格式['id1','id2','id3',...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="类别id",required=true,paramType="query"),
  	})
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0809",operDesc = "")
	@RequestMapping(value="/trainWeb/deleteResourceUserRight", method=RequestMethod.POST)  
	public   JSONObject deleteResourceUserRight( HttpServletRequest request)  
	{   
		return 	trainWebServer.deleteResourceUserRight( request); 
	} 
	@ApiOperation(value="下载资源")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="资源id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/trainWeb/downloadFile", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadFile(HttpServletRequest request) throws IOException{
		
		return trainWebServer.downloadFile(request);
	}
	
	/*
	 * 下载导入讲师信息模板
	 * */
	@ApiOperation(value="下载讲师信息模板")
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0810",operDesc = "")
	@RequestMapping(value="/trainWeb/downloadLecturerModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadLecturerModule(HttpServletRequest request) throws IOException
	{  
		return	trainWebServer.downloadLecturerModule(request); 
	}	
	
	/*
	 * 导入讲师信息数据文件
	 * */
	@ApiOperation(value="导入讲师信息文件")
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0811",operDesc = "")
	@RequestMapping(value="/trainWeb/importLecturersDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importLecturersDataFile(@ApiParam(value = "file", required = false)@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	trainWebServer.importLecturersDataFile(fromFile,request ); 
	}
	
	/*
	 * 导出讲师信息数据文件
	 * */
	@ApiOperation(value="导出讲师信息文件")
	@OperationLog(opModule = "1000_Trainmgr",operType = "x_0812",operDesc = "")
	@RequestMapping(value="/trainWeb/exportLecturersDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportLecturersDataFile(HttpServletRequest request ) throws IOException
	{  
		return	trainWebServer.exportLecturersDataFile(request ); 
	}
	
	@ApiOperation(value="查询授课记录列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
				defaultValue="['id','cid','lecturer','lecturerids','ltype', 'professionalType', 'lecturerLevel', 'lecPassRate', 'lecCompleteRate', 'name','type'," +
						"'score','isopen','isopentext','creater','creatertime','typeid','start','end','stuno','unMarked', 'coursePassRate', 'courseCompleteRate']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="lecturer",required=true,paramType="query"),
			@ApiImplicitParam(name = "lecId", value = "讲师id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "lecturerType", value = "讲师类型，内部讲师/外部讲师", required = false, paramType = "query"),
			@ApiImplicitParam(name = "professionalType", value = "专业类型id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "lecturerLevel", value = "讲师级别id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "startTime", value = "课程开始时间", required = false, paramType = "query"),
			@ApiImplicitParam(name = "endTime", value = "课程结束时间", required = false, paramType = "query")
	})
	@RequestMapping(value="/trainWeb/selectLectureCourse", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selectLectureCourse(HttpServletRequest request,HttpServletResponse response) throws ParseException
	{  
		return 	trainWebServer.selectLectureCourse(request); 
	}
	
	/**
	 * 上传视频库文件
	 * */
	@ApiOperation(value="案例视频申请单-上传视频文件")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="文件类型",defaultValue="9",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/uploadVideoFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadVideoFile(HttpServletRequest request ,@ApiParam(value = "file", required = false)@RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	trainWebServer.uploadVideoFile(request,fromFile); 
	}public TrainResourseControl() {
		// TODO Auto-generated constructor stub
	}
	
	/**查询知识库文件
	 * @param request
	 * @param response
	 * @return
	 * @throws ParseException
	 */
	@ApiOperation(value="查询资源列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识", defaultValue="['id','resourcetypetext','code','name','remark','type','lastEmployee','updatetime','url','viewRight','downLoadRight','hasCollection','filename','preVewUrl','resourcetype','viewcount','collectcount']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="资源节点，7：资源库，8：课件库，9：视频库，10：图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
	    @ApiImplicitParam(name="type",value="文件类型，1:课件,2:word,3:excel,4:pdf,5:视频,6:图片,7:ppt,8:外部scorm课件",required=true,paramType="query",allowableValues="1,2,3,4,5,6,7,8"),
	})
	@RequestMapping(value="/trainWeb/selectKnowledgeFile", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject selectKnowledgeFile(HttpServletRequest request)
	{  
		return 	trainWebServer.selectKnowledgeFile(request); 
	}
	@ApiOperation(value="上传文件",notes="需要手动计算文件大小")
	@RequestMapping(value="/trainWeb/uploadMutipartFile", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject uploadMutipartFile(@ApiParam(value = "file", required = false)MultipartFileParam param,HttpServletRequest request) throws IOException
	{  
		return 	trainWebServer.uploadFun(param);
	}
	@ApiOperation(value="查看上传文件的状态")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="flag",value="flag",required=true,paramType="query"),
	    @ApiImplicitParam(name="remark",value="备注",required=false,paramType="query"),
	    @ApiImplicitParam(name="code",value="编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="type",value="资源类型，7:资源库,8:课件库,9:视频库,10:图书库",required=true,paramType="query",allowableValues="7,8,9,10"),
	    @ApiImplicitParam(name="resourcetype",value="文件类型，1:课件,2:word,3:excel,4:pdf,5:视频,6:图片,7:ppt,8:外部scorm课件",required=true,paramType="query",allowableValues="1,2,3,4,5,6,7,8"),
	    @ApiImplicitParam(name="fileName",value="文件名",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="资源类别节点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/noticeUploadDone", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject noticeUploadDone(HttpServletRequest request) throws IOException, CloneNotSupportedException
	{  
		return 	trainWebServer.noticeUploadDone(request);
	}
	@ApiOperation(value="查询知识库中资源的版本信息")
	@RequestMapping(value="/trainWeb/selectResourceVession", method=RequestMethod.POST)  
	public @ResponseBody JSONObject	selectResourceVession(HttpServletRequest request ) throws Exception
	{  
		return	trainWebServer.selectResourceVession(request); 
	}
	
	@ApiOperation(value="切换知识库中资源的版本为最新版")
	@RequestMapping(value="/trainWeb/changeResourceVerPostion", method=RequestMethod.POST)  
	public   JSONObject changeResourceVerPostion( HttpServletRequest request) throws CloneNotSupportedException  
	{   
		return 	trainWebServer.changeResourceVerPostion( request); 
	} 
    @ApiOperation(value="修改知识库节点等信息")
    @RequestMapping(value="/updateResourceNode", method=RequestMethod.POST)  
    public @ResponseBody JSONObject updateResourceNode(HttpServletRequest request ) throws Exception
    {  
        return  trainWebServer.updateResourceNode(request); 
    }

	@ApiOperation(value = "添加讲师专业类型")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "parentNode", value = "父类型id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "NodeContent", value = "专业类型名称", required = true, paramType = "query"),
			@ApiImplicitParam(name = "Code", value = "编码", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/addLecturerProfessionalType", method = RequestMethod.POST)
	public JSONObject addLecturerProfessionalType(HttpServletRequest request) {
		return trainWebServer.addLecturerProfessionalType(request);
	}

	@ApiOperation(value = "编辑讲师专业类型")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "类型id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "NodeContent", value = "专业类型名称", required = true, paramType = "query"),
			@ApiImplicitParam(name = "Code", value = "编码", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/editLecturerProfessionalType", method = RequestMethod.POST)
	public JSONObject editLecturerProfessionalType(HttpServletRequest request) {
		return trainWebServer.editLecturerProfessionalType(request);
	}

	@ApiOperation(value="删除讲师专业类型")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "类型id", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/deleteLecturerProfessionalType", method = RequestMethod.POST)
	public JSONObject deleteLecturerProfessionalType(HttpServletRequest request) {
		return trainWebServer.deleteLecturerProfessionalType(request);
	}

	@ApiOperation(value = "初始化讲师专业类型树节点信息")
	@ResponseBody
	@RequestMapping(value = "/trainWeb/queryLecturerProfessionalType", method = RequestMethod.POST)
	public JSONObject queryLecturerProfessionalType(HttpServletRequest request) {
		return trainWebServer.queryLecturerProfessionalType(request);
	}

	@ApiOperation(value="添加讲师级别")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "parentid", value = "专业类型id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "quartersname", value = "名称", required = true, paramType = "query"),
			@ApiImplicitParam(name = "Code", value = "编码", required = false, paramType = "query"),
			@ApiImplicitParam(name = "desc", value = "职位描述", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/addLecturerLevel", method = RequestMethod.POST)
	public JSONObject addLecturerLevel(HttpServletRequest request) {
		return trainWebServer.addLecturerLevel(request);
	}

	@ApiOperation(value="编辑讲师级别")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "级别id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "quartersname", value = "名称", required = true, paramType = "query"),
			@ApiImplicitParam(name = "Code", value = "编码", required = false, paramType = "query"),
			@ApiImplicitParam(name = "desc", value = "职位描述", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/editLecturerLevel", method = RequestMethod.POST)
	public JSONObject editLecturerLevel(HttpServletRequest request) {
		return trainWebServer.editLecturerLevel(request);
	}

	@ApiOperation(value="删除讲师级别")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "级别id数组", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/deleteLecturerLevel", method = RequestMethod.POST)
	public JSONObject deleteLecturerLevel(HttpServletRequest request) {
		return trainWebServer.deleteLecturerLevel(request);
	}

	@ApiOperation(value = "查询讲师级别")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", defaultValue = "['id', 'code', 'name', 'desc', 'typeid', 'typeName']"),
			@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列(默认级别编码code)", required = true, paramType = "query"),
			@ApiImplicitParam(name = "typeid", value = "专业类型id", required = false, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "级别名称", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/trainWeb/queryLecturerLevel", method = RequestMethod.POST)
	public JSONObject queryLecturerLevel(HttpServletRequest request) {
		return trainWebServer.queryLecturerLevel(request);
	}

}
