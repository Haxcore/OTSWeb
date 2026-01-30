package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CompetitionServer;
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
@RequestMapping("/trainWeb")
@Api(value = "竞赛管理", tags = "竞赛管理")
public class CompetitionControl {

    @Autowired
    private CompetitionServer competitionServer;

    @ApiOperation(value = "创建或修改竞赛")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id-编辑时必填", required = false, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "竞赛名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "类型id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "isOpen", value = "是否开放：0不开放，1开放", defaultValue = "0", required = true, paramType = "query"),
            @ApiImplicitParam(name = "wfid", value = "审核流程id", defaultValue = "", required = false, paramType = "query"),
            @ApiImplicitParam(name = "intruction", value = "简介", required = false, paramType = "query"),
            @ApiImplicitParam(name = "visible", value = "可见全部环节范围：0查看已触发的环节，1全部环节", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/addOrEditCompetition", method = RequestMethod.POST)
    public JSONObject addOrEditCompetition(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) {
        return competitionServer.addOrEditCompetition(request, fromFile);
    }

    @ApiOperation(value = "查询竞赛")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                    defaultValue = "['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 'state', 'isClose', 'intruction', 'wfid', 'wfName', 'visible', 'isOpen', 'fromFile', 'hasin', 'hasapply']"),
            @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "竞赛名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "code", value = "竞赛编码", required = false, paramType = "query"),
            @ApiImplicitParam(name = "type", value = "分类", required = false, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "分类id", required = false, paramType = "query"),
            @ApiImplicitParam(name = "state", value = "发布状态", required = false, paramType = "query"),
            @ApiImplicitParam(name = "isClose", value = "结案状态", required = false, paramType = "query"),
            @ApiImplicitParam(name = "selecttype", value = "forcenter: 竞赛中心", required = false, paramType = "query"),
            @ApiImplicitParam(name = "empid", value = "人员id", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/competition/queryCompetition", method = RequestMethod.POST)
    public JSONObject queryCompetition(HttpServletRequest request) {
        return competitionServer.queryCompetition(request);
    }

    @ApiOperation(value = "查询我的竞赛")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "请求的类型：forCompetition：我的竞赛，queryStudyWorking：学习待办", required = false, paramType = "query"),
            @ApiImplicitParam(name = "firstRequest", value = "是否首次请求", defaultValue = "true", required = true, paramType = "query", dataType = "Boolean"),
    })
    @ResponseBody
    @RequestMapping(name = "我的竞赛", value = "/competition/queryMyCompetition", method = RequestMethod.POST)
    public JSONObject queryMyCompetition(HttpServletRequest request) {
        return competitionServer.queryMyCompetition(request);
    }

    @ApiOperation(value = "竞赛复制")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "竞赛名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "typeid", value = "类型id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "isOpen",value = "是否开放：0不开放，1开放", defaultValue = "0", required = true, paramType = "query"),
            @ApiImplicitParam(name = "intruction", value = "详情", required = false, paramType = "query"),
            @ApiImplicitParam(name = "wfid", value = "关联流程id", required = false, paramType = "query"),
            @ApiImplicitParam(name = "visible", value = "可见设置，0：已触发环节，1：全部环节", required = false, paramType = "query"),
            @ApiImplicitParam(name = "copyMember", value = "是否复制人员，不复制不填", defaultValue = "checked", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/copyCompetition", method = RequestMethod.POST)
    public JSONObject copyCompetition(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) throws Exception {
        return competitionServer.copyCompetition(request, fromFile);
    }

    @ApiOperation(value = "发布、停止竞赛")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/publishOrStop", method = RequestMethod.POST)
    public JSONObject publishOrStop(HttpServletRequest request) {
        return competitionServer.publishOrStop(request);
    }

    @ApiOperation(value = "添加竞赛成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/addMember", method = RequestMethod.POST)
    public JSONObject addMember(HttpServletRequest request) {
        return competitionServer.addMember(request);
    }

    @ApiOperation(value = "添加竞赛成员——部门")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/addMember_Department", method = RequestMethod.POST)
    public JSONObject addMember_Department(HttpServletRequest request) {
        return competitionServer.addMember_Department(request);
    }

    @ApiOperation(value = "添加竞赛成员——职位")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/addMember_Quarters", method = RequestMethod.POST)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        return competitionServer.addMember_Quarters(request);
    }

    @ApiOperation(value = "查询竞赛成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue = "['id', 'eid', 'ownerid', 'name', 'type', 'createTime', 'oper']", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "filter_name", value = "成员名称", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/competition/queryMember", method = RequestMethod.POST)
    public JSONObject queryMember(HttpServletRequest request) {
        return competitionServer.queryMember(request);
    }

    @ApiOperation(value = "删除竞赛成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ownerid", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "ids", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
    })
    @ResponseBody
    @RequestMapping(value = "/competition/deleteMember", method = RequestMethod.POST)
    public JSONObject deleteMember(HttpServletRequest request) {
        return competitionServer.deleteMember(request);
    }

    @ApiOperation(value = "竞赛概况")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/getGeneral", method = RequestMethod.POST)
    public JSONObject getGeneral(HttpServletRequest request) {
        return competitionServer.getGeneral(request);
    }

    @ApiOperation(value = "环节统计概况")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'startTime', 'endTime', 'process', 'completeRate']", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/getRoundStatistic", method = RequestMethod.POST)
    public JSONObject getRoundStatistic(HttpServletRequest request) {
        return competitionServer.getRoundStatistic(request);
    }

    @ApiOperation(value = "学员统计概况")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'department', 'process', 'completeProcess']", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/getStudentStatistic", method = RequestMethod.POST)
    public JSONObject getStudentStatistic(HttpServletRequest request) {
        return competitionServer.getStudentStatistic(request);
    }

    @ApiOperation(value = "竞赛基本信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/basicInfo", method = RequestMethod.POST)
    public JSONObject basicInfo(HttpServletRequest request) {
        return competitionServer.basicInfo(request);
    }

    @ApiOperation(value = "更新流程")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "data", value = "json字符串", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "更新竞赛基本信息", value = "/competition/updateBasicInfo", method = RequestMethod.POST)
    public JSONObject updateBasicInfo(HttpServletRequest request) {
        return competitionServer.updateBasicInfo(request);
    }

    @ApiOperation(value = "我的竞赛详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "我的竞赛详情", value = "/competition/queryCompetitionInfo", method = RequestMethod.POST)
    public JSONObject queryCompetitionInfo(HttpServletRequest request) {
        return competitionServer.queryCompetitionInfo(request);
    }

    @ApiOperation(value = "竞赛进度总览")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/getCompetitionStatistic", method = RequestMethod.POST)
    public JSONObject getCompetitionStatistic(HttpServletRequest request) {
        return competitionServer.getCompetitionStatistic(request);
    }

    @ApiOperation(value = "竞赛(单个)环节统计概况")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "roundId", value = "环节id，查询单个环节统计概况时需要", required = false, paramType = "query"),
            @ApiImplicitParam(name = "eids", value = "人员id集合", required = false, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "人员姓名", required =false, paramType = "query"),
            @ApiImplicitParam(name = "departmentIds", value = "部门id集合", required = false, paramType = "query"),
            @ApiImplicitParam(name = "quartersIds", value = "职位id集合", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "竞赛(单个)环节统计概况", value = "/competition/getSingleRoundStatistic", method = RequestMethod.POST)
    public JSONObject getSingleRoundStatistic(HttpServletRequest request) {
        return competitionServer.getSingleRoundStatistic(request);
    }

    @ApiOperation(value = "成绩排行")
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
    @RequestMapping(value = "/competition/scoreRanking", method = RequestMethod.POST)
    public JSONObject scoreRanking(HttpServletRequest request) {
        return competitionServer.scoreRanking(request);
    }

    @ApiOperation(value = "获取竞赛试卷-列表展示")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'score', 'type', 'createBy, 'createTime', 'number']", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc,降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/queryPapers", method = RequestMethod.POST)
    public JSONObject queryPapers(HttpServletRequest request) {
        return competitionServer.queryPapers(request);
    }

    @ApiOperation(value = "自动归一化")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/autoNormalization", method = RequestMethod.POST)
    public JSONObject autoNormalization(HttpServletRequest request) {
        return competitionServer.autoNormalization(request);
    }

    @ApiOperation(value = "修改竞赛考试")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "考试id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/updateExamination", method = RequestMethod.POST)
    public JSONObject updateExamination(HttpServletRequest request) {
        return competitionServer.updateExamination(request);
    }

    @ApiOperation(value = "修改竞赛考试")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ownerid", value = "竞赛id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "ids", value = "试卷id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
    })
    @ResponseBody
    @RequestMapping(value = "/competition/deletePaper", method = RequestMethod.POST)
    public JSONObject deletePaper(HttpServletRequest request) {
        return competitionServer.deletePaper(request);
    }

    @ApiOperation(value = "竞赛是否复制完成")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "竞赛id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/competition/copyCompetitionComplete", method = RequestMethod.POST)
    public JSONObject copyCompetitionComplete(HttpServletRequest request) {
        return competitionServer.copyCompetitionComplete(request);
    }

}
