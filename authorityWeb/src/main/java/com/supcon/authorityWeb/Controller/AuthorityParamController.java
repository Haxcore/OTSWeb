package com.supcon.authorityWeb.Controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityWeb.Service.AuthorityCfgService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiImplicitParams;

@Api(value="权限参数接口",tags="权限参数接口")
@Controller 
public class AuthorityParamController {
	@Autowired
	AuthorityCfgService acService;
	@ApiOperation(value="查询权限参数详情")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="itemId",value="权限项id",required=true,paramType="query"),
	    @ApiImplicitParam(name="roleId",value="角色节点id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryParamData", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryParamData(HttpServletRequest request)//,@RequestParam String itemId,@RequestParam String roleId)
	{  
		return acService.queryParamData(request);
	} 
}
