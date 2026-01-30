package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.TalentTrainServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Controller
@Api(value = "人才鉴定平台", tags = "人才鉴定平台")
public class TalentTrainControl {

    @Autowired
    private TalentTrainServer talentTrainServer;

    @ApiOperation(value = "添加或编辑人才培训计划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "pid", value = "培训计划id-编辑时必填", required = false, paramType = "query"),
        @ApiImplicitParam(name = "name", value = "培训计划名称", required = true, paramType = "query"),
        @ApiImplicitParam(name = "typeid", value = "人才库类型id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
        @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
        @ApiImplicitParam(name = "isOpen", value = "是否开放：0不开放，1开放", defaultValue = "0", required = true, paramType = "query"),
        @ApiImplicitParam(name = "wfid", value = "审核流程id", defaultValue = "", required = false, paramType = "query"),
        @ApiImplicitParam(name = "intruction", value = "简介", required = false, paramType = "query"),
        @ApiImplicitParam(name = "certType", value = "证书获取方式：0：自动获取，1：管理员审核", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "添加或编辑人才培训计划", value = "/trainWeb/cert/addOrEditTalentTrain", method = RequestMethod.POST)
    public JSONObject addOrEditTalentTrain(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) {
        return talentTrainServer.addOrEditTalentTrain(request, fromFile);
    }

    @ApiOperation(value = "申请加入培训计划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "nextdeal", value = "下一步处理人", required = true, paramType = "query", dataType = "String")
    })
    @ResponseBody
    @RequestMapping(name = "申请加入培训计划", value = "/trainWeb/cert/applyAddTalentTrain", method = RequestMethod.POST)
    public JSONObject applyAddTalentTrain(HttpServletRequest request) {
        return talentTrainServer.applyAddTalentTrain(request);
    }

    @ApiOperation(value = "查询人才培训计划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                defaultValue = "['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 'state', 'isClose', 'intruction', 'wfid', 'isOpen', 'fromFile', 'hasin', 'hasapply', 'oper']"),
        @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "title", value = "培训计划名称", required = false, paramType = "query"),
        @ApiImplicitParam(name = "typeid", value = "类别id", required = false, paramType = "query"),
        @ApiImplicitParam(name = "code", value = "培训计划编码", required = false, paramType = "query"),
        @ApiImplicitParam(name = "selecttype", value = "forcenter: 培训计划中心", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "查询人才培训计划", value = "/trainWeb/cert/selectTalentTrainList", method = RequestMethod.POST)
    public JSONObject selectTalentTrainList(HttpServletRequest request) {
        return talentTrainServer.selectTalentTrainList(request);
    }

    @ApiOperation(value = "发布、停止人才培训计划")
    @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query")
    @ResponseBody
    @RequestMapping(value = "/trainWeb/cert/publishOrStop", method = RequestMethod.POST)
    public JSONObject publishOrStop(HttpServletRequest request) {
        return talentTrainServer.publishOrStop(request);
    }

    @ApiOperation(value = "我的培训计划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "name", value = "培训计划名称", required = false, paramType = "query"),
        @ApiImplicitParam(name = "startTime", value = "培训计划开始时间", required = false, paramType = "query"),
        @ApiImplicitParam(name = "endTime", value = "培训计划结束时间", required = false, paramType = "query"),
        @ApiImplicitParam(name = "type", value = "请求的类型：forTalentTrain，工作中心、考试学习则不填", required = false, paramType = "query"),
        @ApiImplicitParam(name = "firstRequest", value = "是否首次请求", defaultValue = "true", required = true, paramType = "query", dataType = "Boolean")
    })
    @ResponseBody
    @RequestMapping(name = "我的培训计划", value = "/trainWeb/cert/queryMyTalentTrainList", method = RequestMethod.POST)
    public JSONObject queryMyTalentTrainList(HttpServletRequest request) {
        return talentTrainServer.queryMyTalentTrainList(request);
    }

    @ApiOperation(value = "培训计划详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "培训计划详情", value = "/trainWeb/cert/queryTalentTrainInfo", method = RequestMethod.POST)
    public JSONObject queryTalentTrainInfo(HttpServletRequest request) {
        return talentTrainServer.queryTalentTrainInfo(request);
    }

    @ApiOperation(value = "添加培训计划成员")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(name = "添加培训计划成员", value = "/trainWeb/cert/addMember", method = RequestMethod.POST)
    public JSONObject addMember(HttpServletRequest request) {
        return talentTrainServer.addMember(request);
    }

    @ApiOperation(value = "添加培训计划成员——部门")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(name = "添加培训计划成员——部门", value = "/trainWeb/cert/addMember_Department", method = RequestMethod.POST)
    public JSONObject addMember_Department(HttpServletRequest request) {
        return talentTrainServer.addMember_Department(request);
    }

    @ApiOperation(value = "添加培训计划成员——职位")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(name = "添加培训计划成员——职位", value = "/trainWeb/cert/addMember_Quarters", method = RequestMethod.POST)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        return talentTrainServer.addMember_Quarters(request);
    }

    @ApiOperation(value = "查询培训计划成员")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'ownerid', 'type', 'name', 'createtime', 'oper']", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "filter_name", value = "成员名称", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(name = "查询培训计划成员", value = "/trainWeb/cert/queryMember", method = RequestMethod.POST)
    public JSONObject queryMember(HttpServletRequest request) {
        return talentTrainServer.queryMember(request);
    }

    @ApiOperation(value = "删除培训计划成员")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "ownerid", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "ids", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
    })
    @ResponseBody
    @RequestMapping(name = "删除培训计划成员", value = "/trainWeb/cert/deleteMember", method = RequestMethod.POST)
    public JSONObject deleteMember(HttpServletRequest request) {
        return talentTrainServer.deleteMember(request);
    }

    @ApiOperation(value = "培训计划快捷栏信息(学员人数、任务数)")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "培训计划快捷栏信息", value = "/trainWeb/cert/getGeneral", method = RequestMethod.POST)
    public JSONObject getGeneral(HttpServletRequest request) {
        return talentTrainServer.getGeneral(request);
    }

    @ApiOperation(value="培训计划-学员统计概况")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'time', 'process']", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "学员统计概况", value = "/trainWeb/cert/getStudentStatistic", method = RequestMethod.POST)
    public JSONObject getStudentStatistic(HttpServletRequest request) {
        return talentTrainServer.getStudentStatistic(request);
    }

    @ApiOperation(value="培训计划-任务统计概况")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'process', 'completeRate']", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "任务统计概况", value = "/trainWeb/cert/getTaskStatistic", method = RequestMethod.POST)
    public JSONObject getTaskStatistic(HttpServletRequest request) {
        return talentTrainServer.getTaskStatistic(request);
    }

    @ApiOperation(value = "批量添加人才培训计划任务")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "ids", value = "学习项目id数组，为空时填写:[]。", example = "['id1','id2','id3']", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/trainWeb/cert/addTrainPlanTask", method = RequestMethod.POST)
    public JSONObject addTrainPlanTask(HttpServletRequest request) throws Exception {
        return talentTrainServer.addTrainPlanTask(request);
    }

    @ApiOperation(value = "查询人才培训计划任务")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'name', 'typeid', 'type', 'createBy', 'createTime', 'oper']", readOnly = true, required = true, paramType = "query"),
        @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true,required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc",required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", defaultValue = "name", required = true, paramType = "query"),
        @ApiImplicitParam(name = "name", defaultValue = "根据名称过滤", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/trainWeb/cert/queryTrainPlanTask", method = RequestMethod.POST)
    public JSONObject queryTrainPlanTask(HttpServletRequest request ) {
        return talentTrainServer.queryTrainPlanTask(request);
    }

    @ApiOperation(value = "删除人才培训计划任务")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
        @ApiImplicitParam(name = "ids", value = "任务id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']", allowMultiple = true)
    })
    @ResponseBody
    @RequestMapping(value = "/trainWeb/cert/deleteTrainPlanTask", method = RequestMethod.POST)
    public JSONObject deleteTrainPlanTask(HttpServletRequest request) {
        return talentTrainServer.deleteTrainPlanTask(request);
    }

    @ApiOperation(value = "人才培训计划统计")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "人才培训计划统计", value = "/trainWeb/cert/getTalentTrainStatistic", method = RequestMethod.POST)
    public JSONObject getTalentTrainStatistic(HttpServletRequest request) {
        return talentTrainServer.getTalentTrainStatistic(request);
    }

    @ApiOperation(value = "人才库列表")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                defaultValue = "['id', 'code', 'name', 'talentType', 'talentPlan', 'talentCertNums', 'certNums', 'medalNums', 'oper']"),
        @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "typeid", value = "人才库类别id", required = false, paramType = "query"),
        @ApiImplicitParam(name = "ename", value = "人员名称", required = false, paramType = "query"),
        @ApiImplicitParam(name = "overTime", value = "获得时间", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "人才库列表", value = "/trainWeb/cert/queryTrainingTalents", method = RequestMethod.POST)
    public JSONObject queryTrainingTalents(HttpServletRequest request) {
        return talentTrainServer.queryTrainingTalents(request);
    }

    @ApiOperation(value = "人才库列表查看详情")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                defaultValue = "['id', 'name', 'isComplete', 'talentCert', 'acquiredTrainingCertNum', 'trainingCertNum', 'acquiredTrainingMedalNum', 'trainingMedalNum']"),
        @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "typeid", value = "人才库类别id", required = false, paramType = "query"),
        @ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "人才库列表查看详情", value = "/trainWeb/cert/queryTalentTrainingDetail", method = RequestMethod.POST)
    public JSONObject queryTalentTrainingDetail(HttpServletRequest request) {
        return talentTrainServer.queryTalentTrainingDetail(request);
    }

    @ApiOperation(value = "岗位能力认定")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "岗位能力认定", value =  "/trainWeb/cert/queryUserTalentInfo", method = RequestMethod.POST)
    public JSONObject queryUserTalentInfo(HttpServletRequest request) {
        return talentTrainServer.queryUserTalentInfo(request);
    }

    @ApiOperation(value = "人员进度详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                    defaultValue = "['id', 'name', 'taskName', 'type', 'startTime', 'endTime', 'createBy', 'createTime', 'process']"),
            @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "培训计划id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "memberId", value = "成员id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "人员进度详情", value = "/trainWeb/cert/getStudentProcess", method = RequestMethod.POST)
    public JSONObject getStudentProcess(HttpServletRequest request) {
        return talentTrainServer.getStudentProcess(request);
    }
    
    @ApiOperation(value = "删除培训计划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "ids", value = "培训计划id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
    })
    @ResponseBody
    @RequestMapping(name = "删除培训计划", value = "/trainWeb/cert/deleteTrainPlan", method = RequestMethod.POST)
    public JSONObject deleteTrainPlan(HttpServletRequest request) {
        return talentTrainServer.deleteTrainPlan(request);
    }
    
    
    @ApiOperation(value = "查询学员已经完成的人才培训规划")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                defaultValue = "['id', 'name', 'code', 'type','typeid', 'hasCert', 'startTime', 'endTime', 'creator', 'createtime']"),
        @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "name", value = "人才规划名称", required = true, paramType = "query"),
        @ApiImplicitParam(name = "code", value = "人才规划编码", required = true, paramType = "query")

     })
    @ResponseBody
    @RequestMapping(name = "查询学员已经完成的人才培训规划", value = "/trainWeb/cert/queryOvercomeTalentTraining", method = RequestMethod.POST)
    public JSONObject queryOvercomeTalentTraining(HttpServletRequest request) {
        return talentTrainServer.queryOvercomeTalentTraining(request);
    }

    @ApiOperation(value = "查看人员证书或勋章详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                    defaultValue = "人才库证书：['id', 'name', 'typeName', 'talentPool', 'acquireTime']," +
                                    "技能证书：['id', 'name', 'typeName', 'studyGroup', 'acquireTime']," +
                                    "勋章：['id', 'name', 'typeName', 'trainBasic', 'acquireTime']"),
            @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "人才计划id，查看详情弹框时需要", required = false, paramType = "query"),
            @ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "type", value = "对话框类型，人才库证书：talentCert，技能证书：trainingCert，勋章：medal", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "查看人员证书或勋章详情", value = "/trainWeb/cert/getCertOrMedalDetail", method = RequestMethod.POST)
    public JSONObject getCertOrMedalDetail(HttpServletRequest request) {
        return talentTrainServer.getCertOrMedalDetail(request);
    }

}
