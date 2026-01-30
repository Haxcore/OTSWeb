package com.supcon.trainWeb.Control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.trainWeb.Server.ElasticSearchServer;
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

@Api(value = "全文检索", tags = "全文检索")
@Controller
@RequestMapping("/trainWeb")
public class ElasticSearchControl {

    @Autowired
    private ElasticSearchServer elasticSearchServer;

    @ApiOperation(value = "关键字搜索")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "keyword", value = "关键字", required = true, paramType = "query"),
            @ApiImplicitParam(name = "type", value = "类型，全部：*，课程：course，考试：examination，班级：trainclass，问卷：questionnaire，知识库：file，人员：employee",
                    required = true, paramType = "query"),
            @ApiImplicitParam(name = "page", value = "开始页码", required = true, defaultValue = "1", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, defaultValue = "30", dataType = "Long", paramType = "query"),
    })
    @ResponseBody
    @RequestMapping(value = "/elasticsearch", method = RequestMethod.POST)
    public JSONObject elasticsearch(HttpServletRequest request) {
        return elasticSearchServer.elasticsearch(request);
    }

}
