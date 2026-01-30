package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.CreditPointServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/trainWeb")
@Api(value = "积分管理", tags = "积分管理")
public class CreditPointControl {

    @Autowired
    private CreditPointServer creditPointServer;

    @ApiOperation(value = "添加或编辑积分")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分id——编辑时必填", required = false, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "简介", required = false, paramType = "query"),
            @ApiImplicitParam(name = "type", value = "积分类型", required = true, paramType = "query"),
            @ApiImplicitParam(name = "isPublic", value = "是否公开", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/addOrEditCreditPoint", method = RequestMethod.POST)
    public JSONObject addOrEditCreditPoint(HttpServletRequest request) {
        return creditPointServer.addOrEditCreditPoint(request);
    }

    @ApiOperation(value = "查询积分")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列，默认为createTime", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "code", value = "编码", required = false, paramType = "query"),
            @ApiImplicitParam(name = "type", value = "积分类型", required = false, paramType = "query"),
            @ApiImplicitParam(name = "state", value = "发布状态", required = false, paramType = "query"),
            @ApiImplicitParam(name = "isClose", value = "结案状态", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/queryCreditPoint", method = RequestMethod.POST)
    public JSONObject queryCreditPoint(HttpServletRequest request) {
        return creditPointServer.queryCreditPoint(request);
    }

    @ApiOperation(value = "复制积分")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "remark", value = "简介", required = false, paramType = "query"),
            @ApiImplicitParam(name = "projectType", value = "积分类型", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "copyMember", value = "是否复制人员，不复制不填", defaultValue = "checked", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/copyCreditPoint", method = RequestMethod.POST)
    public JSONObject copyCreditPoint(HttpServletRequest request) throws Exception {
        return creditPointServer.copyCreditPoint(request);
    }

    @ApiOperation(value = "发布、停止积分")
    @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query")
    @ResponseBody
    @RequestMapping(value = "/creditPoint/publishOrStop", method = RequestMethod.POST)
    public JSONObject publishOrStop(HttpServletRequest request) {
        return creditPointServer.publishOrStop(request);
    }

    @ApiOperation(value = "积分基本信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "积分基本信息", value = "/creditPoint/basicInfo", method = RequestMethod.POST)
    public JSONObject basicInfo(HttpServletRequest request) {
        return creditPointServer.basicInfo(request);
    }

    @ApiOperation(value = "添加积分规则")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分规则名称", required = true, paramType = "query"),
            @ApiImplicitParam(name = "finishType", value = "完成周期", required = true, paramType = "query"),
            @ApiImplicitParam(name = "particleCredit", value = "参与积分", required = true, paramType = "query"),
            @ApiImplicitParam(name = "overcomeCredit", value = "完成积分", required = true, paramType = "query"),
            @ApiImplicitParam(name = "maxCredit", value = "积分上限", required = true, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "profile", value = "备注", required = false, paramType = "query"),
            @ApiImplicitParam(name = "trainBasicIds", value = "关联任务id集合", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/addCreditPointTask", method = RequestMethod.POST)
    public JSONObject addCreditPointTask(HttpServletRequest request) {
        return creditPointServer.addCreditPointTask(request);
    }

    @ApiOperation(value = "编辑积分规则")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分规则名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "finishType", value = "完成周期", required = false, paramType = "query"),
            @ApiImplicitParam(name = "particleCredit", value = "参与积分", required = false, paramType = "query"),
            @ApiImplicitParam(name = "overcomeCredit", value = "完成积分", required = false, paramType = "query"),
            @ApiImplicitParam(name = "maxCredit", value = "积分上限", required = false, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "profile", value = "备注", required = false, paramType = "query"),
            @ApiImplicitParam(name = "trainBasicIds", value = "关联任务id集合", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/editCreditPointTask", method = RequestMethod.POST)
    public JSONObject editCreditPointTask(HttpServletRequest request) {
        return creditPointServer.editCreditPointTask(request);
    }

    @ApiOperation(value = "查询积分规则")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "name", value = "积分规则名称", required = false, paramType = "query"),
            @ApiImplicitParam(name = "finishType", value = "完成周期", required = false, paramType = "query"),
            @ApiImplicitParam(name = "startTime", value = "开始时间", required = false, paramType = "query"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/queryCreditPointTask", method = RequestMethod.POST)
    public JSONObject queryCreditPointTask(HttpServletRequest request) {
        return creditPointServer.queryCreditPointTask(request);
    }

    @ApiOperation(value = "删除积分规则")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ids", value = "积分规则id数组", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditMall/deleteCreditPointTask", method = RequestMethod.POST)
    public JSONObject deleteCreditPointTask(HttpServletRequest request) {
        return creditPointServer.deleteCreditPointTask(request);
    }

    @ApiOperation(value = "添加积分规则成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "用户id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/addMember", method = RequestMethod.POST)
    public JSONObject addMember(HttpServletRequest request) {
        return creditPointServer.addMember(request);
    }

    @ApiOperation(value = "添加积分规则成员——部门")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "部门id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/addMember_Department", method = RequestMethod.POST)
    public JSONObject addMember_Department(HttpServletRequest request) {
        return creditPointServer.addMember_Department(request);
    }

    @ApiOperation(value = "添加积分规则成员——职位")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "datas", value = "职位id数组，为空时填写[]", required = true, paramType = "query", example = "[{'id': 'id1'}, {'id': 'id2'}, {'id': 'id3'}]")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/addMember_Quarters", method = RequestMethod.POST)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        return creditPointServer.addMember_Quarters(request);
    }

    @ApiOperation(value = "查询积分规则成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'eid', 'ownerid', 'type', 'name', 'createtime', 'oper']", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "filter_name", value = "成员名称", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/queryMember", method = RequestMethod.POST)
    public JSONObject queryMember(HttpServletRequest request) {
        return creditPointServer.queryMember(request);
    }

    @ApiOperation(value = "删除积分规则成员")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "ownerid", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "ids", value = "用户id数组，为空时填写:[]。", required = true, paramType = "query", example = "['id1','id2','id3']"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/deleteMember", method = RequestMethod.POST)
    public JSONObject deleteMember(HttpServletRequest request) {
        return creditPointServer.deleteMember(request);
    }

    @ApiOperation(value = "积分概况")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/getGeneral", method = RequestMethod.POST)
    public JSONObject getGeneral(HttpServletRequest request) {
        return creditPointServer.getGeneral(request);
    }

    @ApiOperation(value = "学员统计")
    @ApiImplicitParams({
	    	@ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
	        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
	        @ApiImplicitParam(name = "sidx", value = "排序列，默认为createTime", required = true, paramType = "query"),
	        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "积分id", required = true, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/getStudentStatistic", method = RequestMethod.POST)
    public JSONObject getStudentStatistic(HttpServletRequest request) {
        return creditPointServer.getStudentStatistic(request);
    }

    @ApiOperation(value = "积分规则指派学员查看详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", defaultValue = "1", required = true, dataType="Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页的数据量", defaultValue = "30", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "querycolumn", defaultValue="['id', 'name', 'createTime', 'acquireScore', 'currentScore', 'status', 'completeNum']",
                    readOnly = true, required = true, paramType = "query"),
            @ApiImplicitParam(name = "idcolumn", defaultValue = "id", readOnly = true, required = true, paramType = "query"),
//            @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
//            @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
            @ApiImplicitParam(name = "id", value = "积分规则id", required = true, paramType = "query"),
            @ApiImplicitParam(name = "filter_name", value = "学员名称", required = false, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/creditPoint/getTaskStudentDetail", method = RequestMethod.POST)
    public JSONObject getTaskStudentDetail(HttpServletRequest request) {
        return creditPointServer.getTaskStudentDetail(request);
    }
    
    @ApiOperation(value="查询我的积分任务")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",defaultValue ="1",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",defaultValue ="30",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="type",value="积分任务类型，-1:全部;0:登录;1:课程学习;2:考试学习;3:问卷调查;4:培训班级;5:题库练习;6:专题专项;7:每周一练;8:每日答题;9:每月一考;",required=false,paramType="query"),
	})
    @ResponseBody
	@RequestMapping(value="/creditPoint/queryMyCreditTasks", method=RequestMethod.POST)  
	public JSONObject queryMyCreditTasks(HttpServletRequest request )
	{  
		return	creditPointServer.queryMyCreditTasks(request); 
	}
    
    @ApiOperation(value="查询成长总积分数据")
    @ApiImplicitParams({
    	@ApiImplicitParam(name="type",value="-1",required=false,paramType="query"),
    })
    @ResponseBody
    @RequestMapping(value="/creditPoint/queryMyCreditRecords", method=RequestMethod.POST)  
  	public JSONObject queryMyCreditRecords(HttpServletRequest request )
  	{  
  		return	creditPointServer.queryMyCreditRecords(request); 
  	}
    
    @ApiOperation(value="查询指定时间成长积分数据详情")
    @ApiImplicitParams({
    	@ApiImplicitParam(name="date",value="2024-04-01",required=false,paramType="query"),
	    @ApiImplicitParam(name="type",value="积分任务类型，-1:全部;0:登录;1:课程学习;2:考试学习;3:问卷调查;4:培训班级;5:题库练习;6:专题专项;7:每周一练;8:每日答题;9:每月一考;",required=false,paramType="query"),
    })
    @ResponseBody
    @RequestMapping(value="/creditPoint/queryMyCreditRecordsDetail", method=RequestMethod.POST)  
  	public JSONObject queryMyCreditRecordsDetail(HttpServletRequest request )
  	{  
  		return	creditPointServer.queryMyCreditRecordsDetail(request); 
  	}
    
    @ApiOperation(value="查询积分排行")
    @ApiImplicitParams({
    	@ApiImplicitParam(name="self",value="true/false",required=false,paramType="query"),
    	@ApiImplicitParam(name="type",value="-1",required=false,paramType="query"),
    })
    @ResponseBody
    @RequestMapping(value="/creditPoint/queryCreditRankData", method=RequestMethod.POST)  
  	public JSONObject queryCreditRankData(HttpServletRequest request )
  	{  
  		return	creditPointServer.queryCreditRankData(request); 
  	}
}
