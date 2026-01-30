package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.trainWeb.Server.TrainPlanServer;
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

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
 
@Api(value="培训计划管理接口",tags="培训计划管理接口")
@RestController
public class TrainPlanControl {
	
 
	
	@Autowired
	public TrainPlanServer trainPlanServer;
	
	@ApiOperation(value="查询培训目标列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识，请填写['id','title','content','standard','condition','remark','creater','createtime']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(标题title、培训条件condition、培训内容content、培训标准standard、更新时间createtime、创建人creater)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryTrainGoal", method=RequestMethod.POST)  
	public JSONObject queryTrainGoal(HttpServletRequest request)
	{  
		return trainPlanServer.queryTrainGoal(request); 
	}
	
	@ApiOperation(value="添加或编辑培训目标")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="title",value="标题",required=true,paramType="query"),
	    @ApiImplicitParam(name="content",value="培训内容",required=true,paramType="query"),
	    @ApiImplicitParam(name="standard",value="培训标准",required=true,paramType="query"),
	    @ApiImplicitParam(name="condition",value="培训条件",required=true,paramType="query"),
	    @ApiImplicitParam(name="remark",value="备注",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="培训目标id(编辑培训目标时必填)",required=false,paramType="query")    
	})
	@RequestMapping(value="/trainWeb/plan/addOrEdotTrainGoal", method=RequestMethod.POST)  
	public JSONObject addOrEdotTrainGoal(HttpServletRequest request)
	{  
		return trainPlanServer.addOrEdotTrainGoal(request); 
	}
	 
	@ApiOperation(value="删除培训目标")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="培训目标id",required=true,paramType="query")    
	})
	@OperationLog(opModule = "auto_652",operType = "3000_138",operDesc = "")
	@RequestMapping(value="/trainWeb/plan/delTrainGoal", method=RequestMethod.POST)  
	public JSONObject delTrainGoal(HttpServletRequest request)
	{  
		return trainPlanServer.delTrainGoal(request); 
	}
 
	@ApiOperation(value="查询培训计划列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','project','projectid','code','name', 'trainCategory','goal' ,'classification','trainFlock','parentCode','evaluation', 'traintype', 'trainTearcher','lessonPre','start','end','studentnumber', 'hours','interOrExterTrain','cost', 'address','organizer','supervisor','supervisorid','remark']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(计划编码code、计划名称name、开始日期start、结束日期end、培训讲师trainTearcher)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryActivePlanList", method=RequestMethod.POST)  
	public JSONObject queryActivePlanList(HttpServletRequest request)
	{  
		return trainPlanServer.queryActivePlanList(request); 
	}
	
	@ApiOperation(value="培训计划报表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['trainPlanId','trainPlanName','id','statecode','state','name','departmentname','inittime' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(计划编码code、计划名称name、开始日期start、结束日期end、培训对象trainflock、培训方式traintype、效果评估evaluation、教案准备lessonPre、培训人数studentnumber、时数hours、内外训interOrExterTrain、培训费用cost、培训场地address、主办单位organizer)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryActivePlanReportList", method=RequestMethod.POST)  
	public JSONObject queryActivePlanReportList(HttpServletRequest request)
	{  
		return trainPlanServer.queryActivePlanReportList(request); 
	}
	
	@ApiOperation(value="培训计划列表导出")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','planid','code','name','trainflock','evaluation','organizer','traintype','lecturer','lessonPre','start','end','studentnumber','hours','interOrExterTrain','cost','address','supervisor','postname','mgrstate','trainPlanActiveId','cctype','ccname','ccid','isclose','stuno','state','option']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(计划编码code、计划名称name、开始日期start、结束日期end、培训讲师trainTearcher)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/exportTrainPlanForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainPlanForm(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainPlanForm(request);
	}
	/**下载培训表单申请导入申请明细模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载培训计划申请导入模板")
	@RequestMapping(value="/trainWeb/plan/downloadApplyDetailModule", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadApplyDetailModule(HttpServletRequest request) throws IOException
	{  
		return trainPlanServer.downloadApplyDetailModule(request);
	}	
	/**导入申请明细并返回数据给前端
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="导入培训计划申请文件")
	@RequestMapping(value="/trainWeb/plan/importTrainPlanApplyDetail", method=RequestMethod.POST)  
	public JSONObject importTrainPlanApplyDetail(@ApiParam(value = "file", required = false)@RequestParam("fromFile") MultipartFile fromFile,HttpServletRequest request) throws IOException
	{  
		return trainPlanServer.importTrainPlanApplyDetail(fromFile,request);
	}	
	
	/** 培训计划预警报表查询
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="培训计划预警报表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写[ 'id', 'project','projectid','planid','code', 'name', 'trainCategory','goal','classification','trainflock','traintype','lecturer','start', 'end','organizer','supervisor','postname','ProjectNums','overdue','overdueNums','closedNums','mgrstate','option','parentCode','evaluation','lessonPre','studentnumber','hours','interOrExterTrain','cost' ,'address']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(计划编码code、计划名称name、开始日期start、结束日期end、培训对象trainflock、培训方式traintype、效果评估evaluation、教案准备lessonPre、培训人数studentnumber、时数hours、内外训interOrExterTrain、培训费用cost、培训场地address、主办单位organizer)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryActivePlanWarnReportList", method=RequestMethod.POST)  
	public JSONObject queryActivePlanWarnReportList(HttpServletRequest request)
	{  
		return trainPlanServer.queryActivePlanWarnReportList(request); 
	}
	
	/** 培训计划预警报表导出
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="培训计划预警报表导出")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写[ 'id', 'project','projectid','planid','code', 'name', 'trainCategory','goal','classification','trainflock','traintype','lecturer','start', 'end','organizer','supervisor','postname','ProjectNums','overdue','overdueNums','closedNums','mgrstate','option','parentCode','evaluation','lessonPre','studentnumber','hours','interOrExterTrain','cost' ,'address']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(计划编码code、计划名称name、开始日期start、结束日期end、培训对象trainflock、培训方式traintype、效果评估evaluation、教案准备lessonPre、培训人数studentnumber、时数hours、内外训interOrExterTrain、培训费用cost、培训场地address、主办单位organizer)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/exportTrainPlanWarnForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainPlanWarnForm(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainPlanWarnForm(request);
	}
	
	/** 通过ID查询培训计划预警报表实施详细
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="通过ID查询培训计划预警报表实施详细")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','trainPlanActiveId','cctype', 'ccname', 'ccid','isclose','isoverTime', 'stuno' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="培训计划预警报表id",required=true,paramType="query")  
	})
	@RequestMapping(value="/trainWeb/plan/queryActivePlanWarnReportByID", method=RequestMethod.POST)  
	public JSONObject queryActivePlanWarnReportByID(HttpServletRequest request)
	{  
		return trainPlanServer.queryActivePlanWarnReportByID(request); 
	}
	
	/** 
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="查询培训计划申请对应的培训计划")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','trainPlanActiveId','cctype', 'ccname', 'ccid','isclose','isoverTime', 'stuno' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="培训计划预警报表id",required=true,paramType="query")  
	})
	@RequestMapping(value="/trainWeb/plan/queryTrainPlanListInTable", method=RequestMethod.POST)  
	public JSONObject queryTrainPlanListInTable(HttpServletRequest request)
	{  
		return trainPlanServer.queryTrainPlanListInTable(request); 
	}
	
	/**下载培训实施计划申请导入申请明细模板
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="下载培训实施计划申请导入模板")
	@RequestMapping(value="/trainWeb/plan/downloadImpleApplyDetailModule", method=RequestMethod.GET)  
	public ResponseEntity<byte[]> downloadImpleApplyDetailModule(HttpServletRequest request) throws IOException
	{  
		return trainPlanServer.downloadImpleApplyDetailModule(request);
	}	
	/**导入培训实施计划申请明细并返回数据给前端
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="导入培训实施计划文件")
	@RequestMapping(value="/trainWeb/plan/importImplePlanApplyDetail", method=RequestMethod.POST)  
	public JSONObject importImplePlanApplyDetail(@ApiParam(value = "file", required = false)@RequestParam("fromFile") MultipartFile fromFile,HttpServletRequest request) throws IOException
	{  
		return trainPlanServer.importImplePlanApplyDetail(fromFile,request);
	}	
	
	@ApiOperation(value="查询培训实施计划列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','project','projectid','plan','planid','planCode','item','implementer','implementerids','trainee','traineeids','schedule','remark',]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryActiveImplementPlanList", method=RequestMethod.POST)  
	public JSONObject queryActiveImplementPlanList(HttpServletRequest request)
	{  
		return trainPlanServer.queryActiveImplementPlanList(request); 
	}
	
	@ApiOperation(value="培训实施计划列表导出")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
  	    value="查询的列标识，请填写['id','project','projectid','plan','planid','planCode','item','implementer','implementerids','trainee','traineeids','schedule','remark',]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/exportTrainImplementPlanForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainImplementPlanForm(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainImplementPlanForm(request);
	}
	
	@ApiOperation(value="计划实施报表查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写[ 'id', 'planCode','plan','planid','trainCategory','item', 'stateText','state','implementers','trainees']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryActiveImpPlanReportList", method=RequestMethod.POST)  
	public JSONObject queryActiveImpPlanReportList(HttpServletRequest request)
	{  
		return trainPlanServer.queryActiveImpPlanReportList(request); 
	}
	
	/** 计划实施报表导出
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="计划实施报表导出")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
		@ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
		@ApiImplicitParam(name="querycolumn",
		value="查询的列标识，请填写[ 'id', 'planCode','plan','planid','trainCategory','item', 'stateText','state','implementers','trainees']",
		required=true,paramType="query"),
		@ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
		@ApiImplicitParam(name="sidx",value="排序列",
		required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/exportTrainImpPlanReportList", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainImpPlanReportList(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainImpPlanReportList(request);
	}
	
	/** 打印计划实施报表
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="打印计划实施报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
		@ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
		@ApiImplicitParam(name="querycolumn",
		value="查询的列标识，请填写[ 'id', 'planCode','plan','planid','trainCategory','item', 'stateText','state','implementers','trainees']",
		required=true,paramType="query"),
		@ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
		@ApiImplicitParam(name="sidx",value="排序列",
		required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/exportTrainImpPlanReportListPDF", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject exportTrainImpPlanReportListPDF(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainImpPlanReportListPDF(request);
	}
	
	@ApiOperation(value="培训计划实施对象（班级、课程）查询")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','trainPlanActiveId','ccname','isclose','stuno','state', 'option']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/trainWeb/plan/queryTargetsInPlan", method=RequestMethod.POST)  
	public JSONObject queryTargetsInPlan(HttpServletRequest request)
	{  
		return trainPlanServer.queryTargetsInPlan(request); 
	}
	
	/** 
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="查询培训计划对应的培训计划实施单列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','activeid','statecode','state','name','departmentname','inittime' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="培训计划id",required=true,paramType="query")  
	})
	@RequestMapping(value="/trainWeb/plan/queryTrainPlanActiveListInTable", method=RequestMethod.POST)  
	public JSONObject queryTrainPlanActiveListInTable(HttpServletRequest request)
	{  
		return trainPlanServer.queryTrainPlanActiveListInTable(request); 
	}
	
	/** 
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="查询培训计划实施单中的班级或课程")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','cctype','ccname','isclose','stuno','state', 'option']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="班级或课程id",required=true,paramType="query")  
	})
	@RequestMapping(value="/trainWeb/plan/queryProjectsInActivePlan", method=RequestMethod.POST)  
	public JSONObject queryProjectsInActivePlan(HttpServletRequest request)
	{  
		return trainPlanServer.queryProjectsInActivePlan(request); 
	}
	
	/** 
	 * @param request
	 * @return
	 * @throws IOException
	 */
	@ApiOperation(value="查询培训计划中的培训拆解项目")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','item','tableType','impPlanTableId','applyName','departmentName','inittime','mgrstate','implementers','trainees' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="培训计划id",required=true,paramType="query")  
	})
	@RequestMapping(value="/trainWeb/plan/queryImpPlanItemsInPlan", method=RequestMethod.POST)  
	public JSONObject queryImpPlanItemsInPlan(HttpServletRequest request)
	{  
		return trainPlanServer.queryImpPlanItemsInPlan(request); 
	}	
	
}
