package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CompetitionServer;
import com.supcon.trainWeb.Server.CourseServer;
import com.supcon.trainWeb.Server.ExaminationServer;
import com.supcon.trainWeb.Server.ReportServer;
import com.supcon.trainWeb.Server.TrainPlanServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;

/**报表控制层接口
 * @author liyiwei
 *
 */
@Api(value="报表管理接口",tags="报表管理接口")
@Controller
@RequestMapping(value = "/trainWeb")
public class ReportControl {
	@Autowired
	private ExaminationServer examinationServer;
	@Autowired
	private CourseServer courseServer;
	@Autowired
	private TrainPlanServer trainPlanServer;
	@Autowired
	private ReportServer reportServer;
	@Autowired
	private CompetitionServer competitionServer;
	
	@ApiOperation(value="导出考试成绩报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','name','memberNumber','number','passnumber','avg','passaigo','avgscore','startTime','endTime']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(考试name)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/exportExamSituationForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportExamSituationForm(HttpServletRequest request) throws IOException{
		
		return examinationServer.exportExamSituationForm(request);
	}
	
	@ApiOperation(value="导出课程学习报表")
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
	@RequestMapping(value="/exportCourseSituationForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportCourseSituationForm(HttpServletRequest request) throws IOException{
		
		return courseServer.exportCourseSituationForm(request);
	}
	
	@ApiOperation(value="导出培训计划报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['trainPlanId','trainPlanName','id','statecode','state','name','departmentname','inittime' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/exportTrainPlanSituationForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainPlanSituationForm(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainPlanSituationForm(request);
	}
	
	@ApiOperation(value="打印培训计划报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['trainPlanId','trainPlanName','id','statecode','state','name','departmentname','inittime' ]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/exportTrainPlanSituationFormPDF", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject exportTrainPlanSituationFormPDF(HttpServletRequest request) throws IOException{
		
		return trainPlanServer.exportTrainPlanSituationFormPDF(request);
	}
	
	@ApiOperation(value="导出考试成绩排行")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','ename','estart','eend','eover','stuID','name','depName','isPass','score']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(分数score)",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="考试id",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="类型，请填写forExam",required=true,paramType="query"),
	})
	@RequestMapping(value="/exportScoreRankForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportScoreRankForm(HttpServletRequest request) throws IOException{
		
		return examinationServer.exportScoreRankForm(request);
	}

	@ApiOperation(value = "导出竞赛成绩排行")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'ranking', 'code', 'name', 'department', 'overTime', 'score']", readOnly = true, required = true, paramType = "query"),
			@ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
//            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
//            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "学员名称", required = false, paramType = "query"),
			@ApiImplicitParam(name = "depName", value = "部门名称", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/exportScoreRanking", method = RequestMethod.POST)
	public ResponseEntity<byte[]> exportScoreRanking(HttpServletRequest request) {
		return competitionServer.exportScoreRanking(request);
	}

	/**成绩履历报表查询
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="学习履历报表查询",notes="查询条件：用户、部门、访客、公司至少填写一项")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','dep','userid','user','name','type','end','state','score','useTime','isAnonymous','option','realid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(名称name、完成时间end、类型type、所用时长useTime)",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="类型，-1全部，0课程，1考试，2问卷",required=true,paramType="query"),
		@ApiImplicitParam(name="user",value="用户id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="deps",value="部门id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="visitor",value="访客id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="company",value="公司id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryTrainHistoryList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryTrainHistoryList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.queryTrainHistoryList(request); 
	}
	
	
	
	
	/**成绩履历报表导出
	 * @param request
	 * @param response
	 * @return
	 * @throws IOException 
	 */
	@ApiOperation(value="导出学习履历报表",notes="查询条件：用户、部门、访客、公司至少填写一项")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','dep','userid','user','name','type','end','state','score','useTime','isAnonymous','option','realid']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(名称name、完成时间end、类型type、所用时长useTime)",required=true,paramType="query"),
		@ApiImplicitParam(name="type",value="类型，-1全部，0课程，1考试，2问卷",required=true,paramType="query"),
		@ApiImplicitParam(name="user",value="用户id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="deps",value="部门id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="visitor",value="访客id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
		@ApiImplicitParam(name="company",value="公司id,为空时填写:[]。填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	})
	@RequestMapping(value="/exportTrainHistoryForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainHistoryForm(HttpServletRequest request) throws IOException
	{  
		return 	reportServer.exportTrainHistoryForm(request); 
	}
	/**对比统计报表
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="查询对比统计报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','name','type','average','passRate','DepartmentAvg2c948002785e0a0a01785e0b6bbd0005','DepartmentPass2c948002785e0a0a01785e0b6bbd0005','DepartmentAvg2c948002785e0a0a01785e0b81260006','DepartmentPass2c948002785e0a0a01785e0b81260006','DepartmentAvg2c94800278634aec017863d3d9fc004f','DepartmentPass2c94800278634aec017863d3d9fc004f']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="papers",value="考试id,填写json数组格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryComparaReportList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryComparaReportList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.queryComparaReportList(request); 
	}
	/**对比统计报表
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="查询对比统计报表表单参数")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="postData",value="请求参数，请填写{'querycolumn':'[\"id\",\"name\",\"type\",\"average\",\"passRate\"]','idcolumn':'id'}",required=true,paramType="query"),
	    @ApiImplicitParam(name="colNames",value="列名称，请填写['id','名称','类型','成员平均分','成员及格率%']",required=true,paramType="query"),
	    @ApiImplicitParam(name="colModel",
	    value="列结构，请填写[{'name':'id','hidden':true,'width':100},{'name':'name','width':100,'sortable':false},{'name':'type','width':100,'sortable':false},{'name':'average','sortable':false},{'name':'passRate','width':100,'sortable':false}]",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="papers",value="考试id,填写json数组格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryComparamData", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryComparamData(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.queryComparamData(request); 
	}

	@ApiOperation(value = "对比统计报表——图例生成")
	@RequestMapping(value="/queryComparamChart", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryComparamChart(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.queryComparamChart(request); 
	}
	@ApiOperation(value="导出对比统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="postData",value="请求参数，请填写{'querycolumn':'[\"id\",\"name\",\"type\",\"average\",\"passRate\"]','idcolumn':'id'}",required=true,paramType="query"),
		@ApiImplicitParam(name="colNames",value="列名称，请填写['id','名称','类型','成员平均分','成员及格率%']",required=true,paramType="query"),
		@ApiImplicitParam(name="colModel",
		value="列结构，请填写[{'name':'id','hidden':true,'width':100},{'name':'name','width':100,'sortable':false},{'name':'type','width':100,'sortable':false},{'name':'average','sortable':false},{'name':'passRate','width':100,'sortable':false}]",
		required=true,paramType="query"),
		@ApiImplicitParam(name="papers",value="考试id,填写json数组格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	})
	@RequestMapping(value="/exportComparaForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportComparaForm(HttpServletRequest request) throws IOException{
		
		return reportServer.exportComparaForm(request);
	}
	/**试卷分析
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="试卷分析报表查询")
	@ApiImplicitParams({
		@ApiImplicitParam(name="analyzeType",value="分析类型，平均分0，及格率1，参加考试人数占比2",required=true,paramType="query"),
		@ApiImplicitParam(name="papers",value="试卷id,填写格式[{'id':'id1'}]",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryDistributeScore_Analyze", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryDistributeScore_Analyze(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.queryDistributeScore_Analyze(request); 
	}
	/**汇总统计
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="汇总统计报表查询",notes="查询条件：用户、部门、访客、公司至少填写一项")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','name','totalScore','summaryScore','summaryUseTime']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="user",value="用户id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="deps",value="部门id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="visitor",value="访客id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="company",value="公司id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(获取学分summaryScore、名称name、总用时summaryUseTime、总学分totalScore)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/summaryStatisticTableList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject summaryStatisticTableList(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	reportServer.summaryStatisticTableList(request); 
	}
	@ApiOperation(value="导出汇总统计报表",notes="查询条件：用户、部门、访客、公司至少填写一项")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','name','totalScore','summaryScore','summaryUseTime']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="user",value="用户id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="deps",value="部门id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="visitor",value="访客id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="company",value="公司id,填写格式[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=false,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(获取学分summaryScore、名称name、总用时summaryUseTime、总学分totalScore)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/exportTrainSummaryStatisticForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]>exportTrainSummaryStatisticForm(HttpServletRequest request) throws IOException{
		
		return reportServer.exportTrainSummaryStatisticForm(request);
	}
	/**课时统计报表
	 * @param request
	 * @param response
	 * @return
	 */
	@ApiOperation(value="课时统计报表查询")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','name','totalTime','operation']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(总课时totalTime、名称name)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/summaryTeacherDataList", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject summaryTeacherDataList(HttpServletRequest request)
	{  
		return 	reportServer.summaryTeacherDataList(request); 
	}
	@ApiOperation(value="导出课时统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','name','totalTime','operation']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(总课时totalTime、名称name)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/summaryTeacherDataExport", method=RequestMethod.POST)  
	public ResponseEntity<byte[]>summaryTeacherDataExport(HttpServletRequest request) throws IOException{
		
		return reportServer.summaryTeacherDataExport(request);
	}
	/*查询教师课时详情*/
	@ApiOperation(value="查询教师课时详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name="querycolumn",value="请填写['id','name','from','perTime','applyData']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
		@ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(名称name)",required=true,paramType="query"),
		@ApiImplicitParam(name="id",value="讲师id",required=true,paramType="query"),
	})
	@RequestMapping(value="/queryTeacherClassTimeDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryTeacherClassTimeDetail(HttpServletRequest request )
	{  
		return	reportServer.queryTeacherClassTimeDetail(request); 
	}

	@ApiOperation(value = "培训体系报表")
	@RequestMapping(value="/selInductionSystemCreditsReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selInductionSystemCreditsReport(HttpServletRequest request )
	{  
		return	reportServer.selInductionSystemCreditsReport(request); 
	}

	@ApiOperation(value = "导出培训体系报表")
	@RequestMapping(value="/exportTrainSystemReport", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainSystemReport(HttpServletRequest request) throws IOException
	{  
		return 	reportServer.exportTrainSystemReport(request); 
	}
	
	@ApiOperation(value="打印课程学习报表")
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
	@RequestMapping(value="/exportCourseSituationFormPDF", method=RequestMethod.POST)  
	public @ResponseBody JSONObject exportCourseSituationFormPDF(HttpServletRequest request) throws IOException{
		
		return courseServer.exportCourseSituationFormPDF(request);
	}

	@ApiOperation(value = "学习档案报表")
	@RequestMapping(value="/trainRecordsReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject trainRecordsReport(HttpServletRequest request )
	{  
		return	reportServer.trainRecordsReport(request);
	}

	@ApiOperation(value = "导出个人培训档案")
	@RequestMapping(value="/exportTrainRecordsReport", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainRecordsReport(HttpServletRequest request) throws IOException
	{  
		return 	reportServer.exportTrainRecordsReport(request);
	}
	@ApiOperation(value="查询学习档案明细（word格式）")
	@RequestMapping(value="/trainRecordsDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject trainRecordsDetail(HttpServletRequest request )
	{  
		return	reportServer.trainRecordsDetail(request);
	}
	@ApiOperation(value="导出学习档案明细（word格式）")
	@RequestMapping(value="/exportTrainRecordsDetail", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainRecordsDetail(HttpServletRequest request) throws IOException
	{  
		return 	reportServer.exportTrainRecordsDetails(request);
	}
	//错题反馈
	@ApiOperation(value="导入学习档案JSON格式")
	@RequestMapping(value="/importTrainRecordsDetails", method=RequestMethod.POST)  
	public @ResponseBody JSONObject importTrainRecordsDetails(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.importTrainRecordsDetails(request.getParameter("inner")); 
	}
	//导出学员考试报告（word）
	@ApiOperation(value="导出试卷分析（word格式）")
	@RequestMapping(value="/exportPaperAnalyze", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportPaperAnalyze(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.exportPaperAnalyze(request); 
	}
	//错题反馈
	@ApiOperation(value="错题反馈")
	@RequestMapping(value="/selQuestionFeedback", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selQuestionFeedback(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selQuestionFeedback(request); 
	}
	//错题反馈
	@ApiOperation(value="错题反馈--知识点分析")
	@RequestMapping(value="/selQuestionFeedbackChartData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selQuestionFeedbackChartData(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selQuestionFeedbackChartDataDirectTrain(request); 
	}
	//错题反馈
	@ApiOperation(value="错题反馈--错题列表")
	@RequestMapping(value="/selQuestionFeedbackData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selQuestionFeedbackData(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selQuestionFeedbackData(request); 
	}
	@ApiOperation(value="错题反馈--按课程,考试输出")
    @RequestMapping(value="/selTrainQuestionFeedback", method=RequestMethod.POST)  
    public @ResponseBody JSONObject selTrainQuestionFeedback(HttpServletRequest request) throws Exception
    {  
        return  reportServer.selTrainQuestionFeedback(request); 
    }
	
	//管理
	@ApiOperation(value="培训需求管理")
	@RequestMapping(value="/selQuestionaireCommtreeReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selQuestionaireCommtreeReport(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selQuestionaireCommtreeReport(request); 
	}
	//问卷调查详情
	@ApiOperation(value="问卷调查详情")
	@RequestMapping(value="/selQuestionaireReportDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selQuestionaireReportDetail(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selQuestionaireReportDetail(request); 
	}
	//个人上报详情
	@ApiOperation(value="个人上报详情")
	@RequestMapping(value="/selSuggestReportDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selSuggestReportDetail(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.selSuggestReportDetail(request); 
	}
	//个人上报详情
	@ApiOperation(value="生成需求调查表")
	@RequestMapping(value="/initRequestCollectionReport", method=RequestMethod.POST)
	public @ResponseBody JSONObject initRequestCollectionReport(HttpServletRequest request) throws Exception
	{  
		return 	reportServer.initRequestCollectionReport(request);
	}
	
	@ApiOperation(value="查询培训评估报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','type','code','source','overRate']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",
	    required=true,paramType="query"),
	})
	@RequestMapping(value="/selTrainCommentReport", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selTrainCommentReport(HttpServletRequest request )
	{  
		return	reportServer.selTrainCommentReport(request); 
	}
	
	@ApiOperation(value="导出培训评估报表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn", value="查询的列标识，请填写['id','type','code','source','overRate']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列", required=true,paramType="query"),
	})
	@RequestMapping(value="/exportTrainCommentReport", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportTrainCommentReport(HttpServletRequest request) throws IOException
	{  
		return 	reportServer.exportTrainCommentReport(request); 
	}
	
	@ApiOperation(value = "OTS培训统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页的数据量", required = true, dataType = "Long", paramType="query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识，请填写['id','node','oper','courseCode','courseName','taskName','start','end','name','code','stationNo','km','project','totalScore','score','pecent']", 
		required = true, paramType = "query"),
		@ApiImplicitParam(name = "idcolumn", value = "id列，请填写id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "courseIds", value = "课程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "taskid", value = "任务", required = true, paramType = "query"),
		@ApiImplicitParam(name = "start", value = "开始日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "end", value = "结束日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "project", value = "工程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "km", value = "科目", required = false, paramType = "query"),
		@ApiImplicitParam(name = "examno", value = "场次", required = false, paramType = "query"),
		@ApiImplicitParam(name = "employeeids", value = "员工", required = false, paramType = "query"),
		@ApiImplicitParam(name = "depids", value = "部门", required = false, paramType = "query"),
		@ApiImplicitParam(name = "visitorids", value = "访客姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "companyids", value = "访客公司", required = false, paramType = "query"),
	})
	@RequestMapping(value = "/otsTrainTaskReport", method = RequestMethod.POST)
	public @ResponseBody JSONObject otsTrainTaskReport(HttpServletRequest request) {
		return reportServer.otsTrainTaskReport(request);
	}
	
	@ApiOperation(value = "导出OTS培训统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页的数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "courseIds", value = "课程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "taskid", value = "任务", required = false, paramType = "query"),
		@ApiImplicitParam(name = "start", value = "开始日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "end", value = "结束日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "project", value = "工程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "km", value = "科目", required = false, paramType = "query"),
		@ApiImplicitParam(name = "examno", value = "场次", required = false, paramType = "query"),
		@ApiImplicitParam(name = "employeeids", value = "员工", required = false, paramType = "query"),
		@ApiImplicitParam(name = "depids", value = "部门", required = false, paramType = "query"),
		@ApiImplicitParam(name = "visitorids", value = "访客姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "companyids", value = "访客公司", required = false, paramType = "query"),
	})
	@RequestMapping(value = "/exportOTSTrainTaskReport", method = RequestMethod.POST)  
	public ResponseEntity<byte[]> exportOTSTrainTaskReport(HttpServletRequest request) throws IOException {  
		return 	reportServer.exportOTSTrainTaskReport(request);
	}
	
	@ApiOperation(value = "查看OTS培训任务成绩步骤详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "answerid", value = "任务答题记录id", required = true, paramType = "query")
	})
	@RequestMapping(value = "/queryOTSTrainStepDetail", method = RequestMethod.POST)
	public @ResponseBody JSONObject queryOTSTrainStepDetail(HttpServletRequest request) {
		return reportServer.queryOTSTrainStepDetail(request);
	}
	
	@ApiOperation(value = "导出OTS培训任务成绩步骤详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "answerid", value = "任务答题记录id", required = true, paramType = "query")
	})
	@RequestMapping(value = "/exportOTSTrainStepDetail", method = RequestMethod.POST)
	public @ResponseBody ResponseEntity<byte[]> exportOTSTrainStepDetail(HttpServletRequest request ) {
		return reportServer.exportOTSTrainStepDetail(request);
	}
	
	@ApiOperation(value = "成绩分布——OTS培训统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "courseIds", value = "课程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "taskid", value = "任务", required = false, paramType = "query"),
		@ApiImplicitParam(name = "start", value = "开始日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "end", value = "结束日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "project", value = "工程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "km", value = "科目", required = false, paramType = "query"),
		@ApiImplicitParam(name = "examno", value = "场次", required = false, paramType = "query"),
		@ApiImplicitParam(name = "employeeids", value = "员工", required = false, paramType = "query"),
		@ApiImplicitParam(name = "depids", value = "部门", required = false, paramType = "query"),
		@ApiImplicitParam(name = "visitorids", value = "访客姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "companyids", value = "访客公司", required = false, paramType = "query"),
	})
	@RequestMapping(value = "/otsTrainReportDistribute", method = RequestMethod.POST)
	public @ResponseBody JSONObject otsTrainReportDistribute(HttpServletRequest request) {
		return reportServer.otsTrainReportDistribute(request);
	}
	
	@ApiOperation(value = "历史成绩对比——OTS培训统计报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "courseIds", value = "课程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "taskid", value = "任务", required = false, paramType = "query"),
		@ApiImplicitParam(name = "start", value = "开始日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "end", value = "结束日期", required = false, paramType = "query"),
		@ApiImplicitParam(name = "project", value = "工程", required = false, paramType = "query"),
		@ApiImplicitParam(name = "km", value = "科目", required = false, paramType = "query"),
		@ApiImplicitParam(name = "examno", value = "场次", required = false, paramType = "query"),
		@ApiImplicitParam(name = "employeeids", value = "员工", required = false, paramType = "query"),
		@ApiImplicitParam(name = "depids", value = "部门", required = false, paramType = "query"),
		@ApiImplicitParam(name = "visitorids", value = "访客姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "companyids", value = "访客公司", required = false, paramType = "query"),
	})
	@RequestMapping(value = "/otsTrainReportComparison", method = RequestMethod.POST)
	public @ResponseBody JSONObject otsTrainReportComparison(HttpServletRequest request) throws ParseException {
		return reportServer.otsTrainReportComparison(request);
	}

	@ApiOperation(value = "数据中心——培训总览")
	@ResponseBody
	@RequestMapping(value = "/trainingOverview", method = RequestMethod.POST)
	public JSONObject trainingOverview() {
		return reportServer.trainingOverview();
	}

	@ApiOperation(value = "数据中心——使用情况")
	@ResponseBody
	@RequestMapping(value = "/usage", method = RequestMethod.POST)
	public JSONObject usage() {
		return reportServer.usage();
	}

	@ApiOperation(value = "数据中心——部门学时汇总统计")
	@ResponseBody
	@RequestMapping(value = "/depHourSummaryStatistics", method = RequestMethod.POST)
	public JSONObject depHourSummaryStatistics() {
		return reportServer.depHourSummaryStatistics();
	}

	@ApiOperation(value = "数据中心——课程学习报表")
	@ResponseBody
	@RequestMapping(value = "/courseLearningReport", method = RequestMethod.POST)
	public JSONObject courseLearningReport() {
		return reportServer.courseLearningReport();
	}

	@ApiOperation(value = "数据中心——考试成绩报表")
	@ResponseBody
	@RequestMapping(value = "/examinationScoreReport", method = RequestMethod.POST)
	public JSONObject examinationScoreReport() {
		return reportServer.examinationScoreReport();
	}

	@ApiOperation(value = "数据中心——学习排行")
	@ResponseBody
	@RequestMapping(value = "/learningRank", method = RequestMethod.POST)
	public JSONObject learningRank() {
		return reportServer.learningRank();
	}

	@ApiOperation(value = "数据中心——培训评估报表")
	@ResponseBody
	@RequestMapping(value = "/trainCommentReport", method = RequestMethod.POST)
	public JSONObject trainCommentReport() {
		return reportServer.trainCommentReport();
	}

	@ApiOperation(value = "数据中心——题目知识点分布")
	@ResponseBody
	@RequestMapping(value = "/questionTagDistribution", method = RequestMethod.POST)
	public JSONObject questionTagDistribution() {
		return reportServer.questionTagDistribution();
	}

	@ApiOperation(value = "数据中心——人才分布")
	@ResponseBody
	@RequestMapping(value = "/talentDistribution", method = RequestMethod.POST)
	public JSONObject talentDistribution() {
		return reportServer.talentDistribution();
	}
	
}
