package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.StudyGroupServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Api(value="学习项目接口",tags="学习项目接口")
@RestController
public class StudyGroupControl {
	@Autowired
	public StudyGroupServer studyGroupServer;
	
	@ApiOperation(value = "新建或修改学习项目", response = JSONObject.class)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id-编辑时必填", required = false, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "学习项目名称", required = true, paramType = "query"),
		@ApiImplicitParam(name = "typeid", value = "类型id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
		@ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
		@ApiImplicitParam(name = "isOpen", value = "是否开放：0不开放，1开放", defaultValue = "0", required = true, paramType = "query"),
		@ApiImplicitParam(name = "wfid", value = "审核流程id", defaultValue = "", required = false, paramType = "query"),
		@ApiImplicitParam(name = "intruction", value = "简介", required = false, paramType = "query"),
		@ApiImplicitParam(name = "visible", value = "可见全部环节范围：0查看已触发的环节，1全部环节", required = false, paramType = "query")
	})
	@RequestMapping(value="/trainWeb/studyGroup/addOrEditStudyGroup", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditStudyGroup(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{
		return studyGroupServer.addOrEditStudyGroup(request,fromFile); 
	}
	
	@ApiOperation(value = "申请加入学习项目")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query", dataType = "String"),
 	    @ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query", dataType = "String"),
 	    @ApiImplicitParam(name = "nextdeal", value = "下一步处理人", required = true, paramType = "query", dataType = "String")
	})
	@ResponseBody
	@RequestMapping(name = "申请加入学习项目", value = "/trainWeb/studyGroup/addStudyGroup", method = RequestMethod.POST)
	public JSONObject addStudyGroup(HttpServletRequest request) {
		return studyGroupServer.addStudyGroup(request);
	}
	
	@ApiOperation(value = "查询学习项目")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", 
			defaultValue = "['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 'state', 'isClose', 'intruction', 'wfid', 'visible', 'isOpen', 'fromFile', 'hasin', 'hasapply']"),
		@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "学习项目名称", required = false, paramType = "query"),
		@ApiImplicitParam(name = "type", value = "分类", required = false, paramType = "query"),
		@ApiImplicitParam(name = "code", value = "学习项目编码", required = false, paramType = "query"),
		@ApiImplicitParam(name = "state", value = "发布状态", required = false, paramType = "query"),
		@ApiImplicitParam(name = "isClose", value = "结案状态", required = false, paramType = "query"),
		@ApiImplicitParam(name = "selecttype", value = "forTemplate: 学习项目模板，forcenter: 学习项目中心", required = false, paramType = "query"),
		@ApiImplicitParam(name = "empid", value = "指定人员id", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "查询学习项目", value = "/trainWeb/studyGroup/queryStudyGroup", method = RequestMethod.POST)
	public JSONObject queryStudyGroup(HttpServletRequest request) {
		return studyGroupServer.queryStudyGroup(request);
	}
	
	@ApiOperation(value = "学习项目复制")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "学习项目名称", required = true, paramType = "query"),
		@ApiImplicitParam(name = "typeid", value = "类型id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
		@ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
		@ApiImplicitParam(name = "isOpen",value = "是否开放：0不开放，1开放", defaultValue = "0", required = true, paramType = "query"),
		@ApiImplicitParam(name = "intruction", value = "详情", required = false, paramType = "query"),
		@ApiImplicitParam(name = "copyMember", value = "是否复制人员，不复制不填", defaultValue = "checked", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目复制", value = "/trainWeb/studyGroup/copyStudyGroup", method = RequestMethod.POST)
	public JSONObject copyStudyGroup(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile) throws Exception {
		return studyGroupServer.copyStudyGroup(request, fromFile);
	}
	
	@ApiOperation(value = "转化为模板")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ids", value = "学习项目id，填写格式['id1', 'id2', 'id3', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目转化为模板", value = "/trainWeb/studyGroup/changeToTemplate", method = RequestMethod.POST)
	public JSONObject changeToTemplate(HttpServletRequest request) throws Exception {
		return studyGroupServer.changeToTemplate(request);
	}
	
	@ApiOperation(value="发布、停止学习项目")
	@ApiImplicitParam(name="id",value="学习项目id",required=true,paramType="query")
	@RequestMapping(value="/trainWeb/studyGroup/publishOrStop", method=RequestMethod.POST)  
	public @ResponseBody JSONObject publishOrStop(HttpServletRequest request )
	{  
		return	studyGroupServer.publishOrStop(request); 
	}
	
	@ApiOperation(value = "添加学习项目成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加学习项目成员", value = "/trainWeb/studyGroup/addMember", method = RequestMethod.POST)
	public JSONObject addMember(HttpServletRequest request) {
		return studyGroupServer.addMember(request);
	}
	
	@ApiOperation(value = "添加学习项目成员——部门")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加学习项目成员——部门", value = "/trainWeb/studyGroup/addMember_Department", method = RequestMethod.POST)
	public JSONObject addMember_Department(HttpServletRequest request) {
		return studyGroupServer.addMember_Department(request);
	}
	
	@ApiOperation(value = "添加学习项目成员——职位")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
	})
	@ResponseBody
	@RequestMapping(name = "添加学习项目成员——职位", value = "/trainWeb/studyGroup/addMember_Quarters", method = RequestMethod.POST)
	public JSONObject addMember_Quarters(HttpServletRequest request) {
		return studyGroupServer.addMember_Quarters(request);
	}
	
//	@ApiOperation(value = "导入学习项目成员")
//	@ApiImplicitParams({
//		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query")
//	})
//	@ResponseBody
//	@RequestMapping(name = "导入学习项目成员", value = "/trainWeb/studyGroup/importStudentsDataFile", method = RequestMethod.POST)
//	public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
//		return studyGroupServer.importStudentsDataFile(request, employeeSet);
//	}
	
	@ApiOperation(value = "删除学习项目成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ownerid", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "ids", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
	})
	@ResponseBody
	@RequestMapping(name = "删除学习项目成员", value = "/trainWeb/studyGroup/deleteMember", method = RequestMethod.POST)
	public JSONObject deleteMember(HttpServletRequest request) {
		return studyGroupServer.deleteMember(request);
	}
	
	@ApiOperation(value = "查询学习项目成员")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
	    @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
	    @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'ownerid', 'type', 'name', 'createtime', 'oper']", readOnly = true, required = true, paramType = "query"),
	    @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
 	    @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
 	    @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
 	    @ApiImplicitParam(name = "filter_name", value = "成员名称", required = false, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "查询学习项目成员", value = "/trainWeb/studyGroup/queryMember", method = RequestMethod.POST)
	public JSONObject queryMember(HttpServletRequest request) {
		return studyGroupServer.queryMember(request);
	}
	
	@ApiOperation(value = "学习项目快捷栏信息(学员人数、环节数、课程数、考试数、问卷数)")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目快捷栏信息", value = "/trainWeb/studyGroup/getGeneral", method = RequestMethod.POST)
	public JSONObject getGeneral(HttpServletRequest request) {
		return studyGroupServer.getGeneral(request);
	}
	
	@ApiOperation(value="学习项目-学员统计概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
	    @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
	    @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'time', 'process']", readOnly = true, required = true, paramType = "query"),
	    @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
	    @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
 	    @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学员统计概况", value = "/trainWeb/studyGroup/getStudentStatistic", method = RequestMethod.POST)
	public JSONObject getStudentStatistic(HttpServletRequest request) {
		return studyGroupServer.getStudentStatistic(request);
	}
	
	@ApiOperation(value="学习项目-环节统计概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
	    @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
	    @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'process', 'completeRate', 'startTime', 'endTime']", readOnly = true, required = true, paramType = "query"),
	    @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
	    @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
 	    @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "环节统计概况", value = "/trainWeb/studyGroup/getSGRoundStatistic", method = RequestMethod.POST)
	public JSONObject getSGRoundStatistic(HttpServletRequest request) {
		return studyGroupServer.getSGRoundStatistic(request);
	}
	
	@ApiOperation(value = "查询我的学习项目")
	@ApiImplicitParams({
	    @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "type", value = "请求的类型：forStudyGroup，工作中心、考试学习则不填", required = false, paramType = "query"),
	    @ApiImplicitParam(name = "firstRequest", value = "是否首次请求", defaultValue = "true", required = true, paramType = "query", dataType = "Boolean"),
	})
	@ResponseBody
	@RequestMapping(name = "我的学习项目", value = "/trainWeb/studyGroup/queryMySGroup", method = RequestMethod.POST)
	public JSONObject queryMySGroup(HttpServletRequest request) {
		return studyGroupServer.queryMySGroup(request);
	}
	
	@ApiOperation(value = "我的学习项目详情")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "我的学习项目详情", value = "/trainWeb/studyGroup/querySGroupInfo", method = RequestMethod.POST)
	public JSONObject querySGroupInfo(HttpServletRequest request) {
		return studyGroupServer.querySGroupInfo(request);
	}
	
	@ApiOperation(value = "学习项目基本信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目基本信息", value = "/trainWeb/studyGroup/basicInfo", method = RequestMethod.POST)
	public JSONObject basicInfo(HttpServletRequest request) {
		return studyGroupServer.basicInfo(request);
	}
	
	@ApiOperation(value="更新流程")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "data", value = "json字符串", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "更新学习项目基本信息", value = "/trainWeb/studyGroup/updateBasicInfo", method = RequestMethod.POST)
	public JSONObject updateBasicInfo(HttpServletRequest request) {
		return studyGroupServer.updateBasicInfo(request);
	}
	
	@ApiOperation(value = "学习项目进度总览")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目进度总览", value = "/trainWeb/studyGroup/getSGStatistic", method = RequestMethod.POST)
	public JSONObject getSGStatistic(HttpServletRequest request) {
		return studyGroupServer.getSGStatistic(request);
	}
	
	@ApiOperation(value = "学习项目(单个)环节统计概况")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
	    @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "id", value = "学习项目id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "roundId", value = "环节id，查询单个环节统计概况时需要", required = false, paramType = "query"),
		@ApiImplicitParam(name = "eids", value = "人员id集合", required = true, paramType = "query"),
		@ApiImplicitParam(name = "name", value = "人员姓名", required = true, paramType = "query"),
		@ApiImplicitParam(name = "departmentIds", value = "部门id集合", required = true, paramType = "query"),
		@ApiImplicitParam(name = "quartersIds", value = "职位id集合", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "学习项目(单个)环节统计概况", value = "/trainWeb/studyGroup/getRoundStatistic", method = RequestMethod.POST)
	public JSONObject getRoundStatistic(HttpServletRequest request) {
		return studyGroupServer.getRoundStatistic(request);
	}

	@ApiOperation(value = "人才鉴定证书删除")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "人才鉴定证书id，填写格式['id1', 'id2', 'id3', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "人才鉴定证书删除", value = "/trainWeb/studyGroup/delTrainingCert", method = RequestMethod.POST)
	public JSONObject delTrainingCert(HttpServletRequest request) {
		return studyGroupServer.delTrainingCert(request);
	}
	
}
