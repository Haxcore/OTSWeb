package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.MessageCenterServer;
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
@Api(value = "消息通知", tags = "站内信")
public class MessageCenterControl {

    @Autowired
    private MessageCenterServer messageCenterServer;

    @ApiOperation(value = "消息通知数量")
    @ResponseBody
    @RequestMapping(value = "/getMessageCount", method = RequestMethod.POST)
    public JSONObject getMessageCount() {
        return messageCenterServer.getMessageCount();
    }

    @ApiOperation(value = "消息通知列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "type", value = "类型：dayUpcoming——今日待办，weekUpcoming——7天内待办，" +
                    "monthUpcoming——30天内待办，allUpcoming——全部待办，courseUpcoming——课程待办，examinationUpcoming——考试待办，" +
                    "questionnaireUpcoming——问卷待办，trainClassUpcoming——班级待办，studyGroupUpcoming——学习项目待办，" +
                    "techTalentPlanUpcoming——人才培训计划待办",
                    required = true, paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/getMessageList", method = RequestMethod.POST)
    public JSONObject getMessageList(HttpServletRequest request) {
        return messageCenterServer.getMessageList(request);
    }

}
