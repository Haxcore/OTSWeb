package com.supcon.organizeWeb.control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeWeb.server.TalentTrainCertServer;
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
@Api(value = "人才鉴定证书", tags = "人才鉴定证书")
public class TalentTrainCertControl {

    @Autowired
    private TalentTrainCertServer talentTrainCertServer;

    @ApiOperation(value = "添加或编辑人才鉴定证书")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "id", value = "证书id", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "name", value = "证书名称id", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "typeid", value = "证书类别id", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "effectType", value = "有效期类型，0：不限，1：限定有效截止时间", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "effectEndTime", value = "有效截止时间", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "certOrg", value = "颁发机构", required = false, paramType = "query", dataType = "String"),
        @ApiImplicitParam(name = "profile", value = "说明", required = false, paramType = "query", dataType = "String")
    })
    @ResponseBody
    @RequestMapping(name = "添加或编辑人才鉴定证书", value = "/Organize/cert/addOrEditTrainingCert", method = RequestMethod.POST)
    public JSONObject addOrEditTrainingCert(HttpServletRequest request) {
        return talentTrainCertServer.addOrEditTrainingCert(request);
    }

    @ApiOperation(value = "人才鉴定证书查询")
    @ApiImplicitParams({
        @ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
        @ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query",
                defaultValue = "['id', 'code', 'nameId', 'name', 'typeid', 'type', 'effectType', 'effectEndTime', 'certOrg', 'profile']"),
        @ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
        @ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
        @ApiImplicitParam(name = "code", value = "编码", required = false, paramType = "query"),
        @ApiImplicitParam(name = "name", value = "人员id", required = false, paramType = "query"),
        @ApiImplicitParam(name = "typeid", value = "类别id", required = false, paramType = "query")
    })
    @ResponseBody
    @RequestMapping(name = "人才鉴定证书查询", value = "/Organize/cert/queryTrainingCert", method = RequestMethod.POST)
    public JSONObject queryTrainingCert(HttpServletRequest request) {
        return talentTrainCertServer.queryTrainingCert(request);
    }

}
