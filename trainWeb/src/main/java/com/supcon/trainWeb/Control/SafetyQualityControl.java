package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.SafetyQualityService;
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
import java.io.IOException;

@Api(value = "安全人员管理", tags = "安全人员管理")
@Controller
@RequestMapping("/safetyQuality")
public class SafetyQualityControl {

	@Autowired
	private SafetyQualityService safetyQualityService;
	
	@ApiOperation(value = "添加安全人员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "人员类型", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "[{'id':'id1'}, {'id':'id2'}, {'id':'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加安全人员", value = "/addSecurityMember", method = RequestMethod.POST)
	public JSONObject addSecurityMember(HttpServletRequest request) {
		return safetyQualityService.addSecurityMember(request);
	}
	
	@ApiOperation(value = "添加安全人员——部门")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "人员类型", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写:[]。", required = true, paramType = "query", example = "[{'id':'id1'}, {'id':'id2'}, {'id':'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加安全人员——部门", value = "/addSecurityMember_department", method = RequestMethod.POST)
	public JSONObject addSecurityMember_department(HttpServletRequest request) {
		return safetyQualityService.addSecurityMember_department(request);
	}
	
	@ApiOperation(value = "添加安全人员——职位")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "人员类型", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写:[]。", required = true, paramType = "query", example = "[{'id':'id1'}, {'id':'id2'}, {'id':'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加安全人员——职位", value = "/addSecurityMember_quarters", method = RequestMethod.POST)
	public JSONObject addSecurityMember_quarters(HttpServletRequest request) {
		return safetyQualityService.addSecurityMember_quarters(request);
	}
	
	@ApiOperation(value = "编辑安全人员类型")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "安全人员id", required = true),
		@ApiImplicitParam(name = "type", value = "人员类型，'0'：安全管理人员，'1'：特种作业人员，'2'：其他高风险岗位操作人员", required = true)
	})
	@ResponseBody
	@RequestMapping(name = "编辑安全人员类型", value = "/updateSecurityMember", method = RequestMethod.POST)
	public JSONObject updateSecurityMember(HttpServletRequest request) {
		return safetyQualityService.updateSecurityMember(request);
	}
	
	@ApiOperation(value = "删除安全人员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ids", value = "安全人员id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']")
	})
	@ResponseBody
	@RequestMapping(name = "删除安全人员", value = "/deleteSecurityMember", method = RequestMethod.POST)
	public JSONObject deleteSecurityMember(HttpServletRequest request) {
		return safetyQualityService.deleteSecurityMember(request);
	}
	
	@ApiOperation(value = "查询安全人员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'type', 'name', 'memberType', 'createtime']", required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "idcolumn", defaultValue = "id", required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "人员类型", defaultValue = "0", required = true, paramType = "query"),
		@ApiImplicitParam(name = "employeeIds", value = "人员id数组", required = false, paramType = "query"),
		@ApiImplicitParam(name = "depIds", value = "部门id数组", required = false, paramType = "query"),
		@ApiImplicitParam(name = "quartersIds", value = "职位id数组", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "查询安全人员", value = "/querySecurityMember", method = RequestMethod.POST)
	public JSONObject querySecurityMember(HttpServletRequest request) {
		return safetyQualityService.querySecurityMember(request);
	}

	@ApiOperation(value = "展示部门/职位下所有人员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "rows", value = "每页数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
			@ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'name', 'organizeName', 'type']", required = true, readOnly = true, paramType = "query"),
			@ApiImplicitParam(name = "idcolumn", defaultValue = "id", required = true, readOnly = true, paramType = "query"),
			@ApiImplicitParam(name = "sidx", value = "排序列，默认为name", required = true, paramType = "query"),
			@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
			@ApiImplicitParam(name = "id", value = "成员id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "name", value = "人员姓名", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "展示部门/职位下所有人员", value = "/getEmployeeList", method = RequestMethod.POST)
	public JSONObject getEmployeeList(HttpServletRequest request) {
		return safetyQualityService.getEmployeeList(request);
	}

	@ApiOperation(value = "安全资质管理")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'code', 'name', 'certificateNumber', 'memberType', 'reviewStatus', 'compliant', 'improveMethod', 'planCompliantTime', 'totalCourseTime', 'totalScore', 'score', 'useTime', 'safetyQualityCef', 'reviewRecord', 'oper']", 
			required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "idcolumn", defaultValue = "id", required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "人员类别，如“安全管理人员”", required = false, paramType = "query"),
		@ApiImplicitParam(name = "reviewStatus", value = "审核状态，已审核/待审核", required = false, paramType = "query"),
		@ApiImplicitParam(name = "compliant", value = "资质状态，已达标/未达标", required = false, paramType = "query"),
		@ApiImplicitParam(name = "courseType", value = "课程类别id", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "安全资质管理", value = "/safetyQualityManagement", method = RequestMethod.POST)
	public JSONObject safetyQualityManagement(HttpServletRequest request) {
		return safetyQualityService.safetyQualityManagement(request);
	}
	
	@ApiOperation(value = "查看安全资质材料")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query", dataType = "String")
	})
	@ResponseBody
	@RequestMapping(name = "查看安全资质材料", value = "/getSafetyQualityCef", method = RequestMethod.POST)
	public JSONObject getSafetyQualityCef(HttpServletRequest request) {
		return safetyQualityService.getSafetyQualityCef(request);
	}
	
	@ApiOperation(value = "安全资质审核")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "compliant", value = "安全资质是否达标：是/否", required = true, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "planCompliantTime", value = "计划达标时间", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "improveMethod", value = "达标整改措施", required = false, paramType = "query", dataType = "String")
	})
	@ResponseBody
	@RequestMapping(name = "安全资质审核", value = "/safetyQualityReview", method = RequestMethod.POST)
	public JSONObject safetyQualityReview(HttpServletRequest request) {
		return safetyQualityService.safetyQualityReview(request);
	}
	
	@ApiOperation(value = "安全资质报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'code', 'name', 'certificateNumber', 'memberType', 'compliant', 'improveMethod', 'planCompliantTime']", 
			required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "idcolumn", defaultValue = "id", required = true, readOnly = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "人员类别，如“安全管理人员”", required = false, paramType = "query"),
		@ApiImplicitParam(name = "compliant", value = "资质状态，已达标/未达标", required = false, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "安全资质报表", value = "/safetyQualityReport", method = RequestMethod.POST)
	public JSONObject safetyQualityReport(HttpServletRequest request) {
		return safetyQualityService.safetyQualityReport(request);
	}
	
	@ApiOperation(value = "导出安全资质报表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = false, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "end", value = "结束页码", required = false, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", defaultValue = "30", required = false, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "姓名", required = false, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "人员类别，如“安全管理人员”", required = false, paramType = "query"),
		@ApiImplicitParam(name = "compliant", value = "资质状态，已达标/未达标", required = false, paramType = "query")
	})
	@RequestMapping(name = "导出安全资质报表", value = "/exportSafetyQualityReport", method = RequestMethod.POST)
	public ResponseEntity<byte[]> exportSafetyQualityReport(HttpServletRequest request) throws IOException {
		return safetyQualityService.exportSafetyQualityReport(request);
	}
	
	@ApiOperation(value = "安全资质报表饼状图")
	@ResponseBody
	@RequestMapping(name = "安全资质报表饼状图", value = "/safetyQualityReportDistribution", method = RequestMethod.POST)
	public JSONObject safetyQualityReportDistribution(HttpServletRequest request) {
		return safetyQualityService.safetyQualityReportDistribution(request);
	}
	
}
