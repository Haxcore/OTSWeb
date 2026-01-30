package com.supcon.authorityWeb.Controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityWeb.Service.AuthorityMgrService;
import com.supcon.authorityWeb.Service.RoleGroupService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
@Api(value="角色组管理接口",tags="角色组管理接口")
@Controller   //控制层	调用service进行业务逻辑控制
public class RoleController {

	@Autowired
	private RoleGroupService roleGroupService;
	
	@ApiOperation(value="查询角色组部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",defaultValue="['id','name']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryDepartmentByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryDepartmentByRoleID(HttpServletRequest request)
	{  
		return roleGroupService.queryDepartmentByRoleID(request);
	} 
	@ApiOperation(value="查询指定角色组的权限")
	@ApiImplicitParams({
		  @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
		    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
		    @ApiImplicitParam(name="querycolumn",value="查询的列标识",defaultValue="['id','authoritySet','AuthorityItem','PageName','parameter','GroupName','AuthorityID']",
		    required=true,paramType="query"),
		    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
	 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
		    @ApiImplicitParam(name="sidx",value="权限项AuthorityItem、所属页面PageName)",
		    required=true,paramType="query"),
		    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryAuthorityByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryAuthorityByRoleID(HttpServletRequest request)
	{  
		return roleGroupService.queryAuthorityByRoleID(request);
	} 
	@ApiOperation(value="查询角色组成员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",defaultValue="['id','name','code','dep','depid','postion']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryEmployeeByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryEmployeeByRoleID(HttpServletRequest request)
	{  
		JSONObject jsonObject=roleGroupService.queryEmployeeByRoleID(request);
		return jsonObject; //index 不能为空
	} 
	@ApiOperation(value="添加角色组成员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="成员id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addEmployeeToRole", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addEmployeeToRole(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String data)//根据参数名取json中的参数
	{  
		return roleGroupService.addEmployeeToRole(request,nodeId,data);
	}
	@ApiOperation(value="添加角色组部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="depId",value="部门id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addDepartmentToRole", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addDepartmentToRole(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String depId)//根据参数名取json中的参数
	{  
		return roleGroupService.addDepartmentToRole(request,nodeId,depId);
	}
	@ApiOperation(value="删除角色组成员")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="emId",value="成员id,填写格式：['id1','id2','id3'...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/delEmployeeInRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody void delEmployeeInRoleGroup(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String emId)//根据参数名取json中的参数
	{  
		roleGroupService.delEmployeeInRoleGroup(request,nodeId,emId);
	}
	@ApiOperation(value="删除角色组部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="depId",value="成员id,填写格式：['id1','id2','id3'...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/delDepartmentInRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody void delDepartmentInRoleGroup(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String depId)//根据参数名取json中的参数
	{  
		roleGroupService.delDepartmentInRoleGroup(request,nodeId,depId);
	}
	@ApiOperation(value="添加角色组访客")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="成员id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addVisitorToRole", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addVisitorToRole(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String data)//根据参数名取json中的参数
	{  
		return roleGroupService.addVisitorToRole(request,nodeId,data);
	}
	@ApiOperation(value="查询角色组访客")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",defaultValue="['id','name','code','dep','company','companyid']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryVisitorByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryVisitorByRoleID(HttpServletRequest request)
	{  
		JSONObject jsonObject=roleGroupService.queryVisitorByRoleID(request);
		return jsonObject; //index 不能为空
	} 
	@ApiOperation(value="删除角色组访客")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="emId",value="成员id,填写格式：['id1','id2','id3'...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/delVisitorInRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody void delVisitorInRoleGroup(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String emId)//根据参数名取json中的参数
	{  
		roleGroupService.delVisitorInRoleGroup(request,nodeId,emId);
	}
	@ApiOperation(value="添加角色组公司")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="depId",value="成员id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addVisitorCompanyToRole", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addVisitorCompanyToRole(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String depId)//根据参数名取json中的参数
	{  
		return roleGroupService.addVisitorCompanyToRole(request,nodeId,depId);
	}
	@ApiOperation(value="查询角色组公司")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",defaultValue="['id','name']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryVisitorCompanyByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryVisitorCompanyByRoleID(HttpServletRequest request)
	{  
		JSONObject jsonObject=roleGroupService.queryVisitorCompanyByRoleID(request);
		return jsonObject; //index 不能为空
	} 
	@ApiOperation(value="删除角色组公司")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="depId",value="成员id,填写格式：['id1','id2','id3'...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/delVisitorCompanyInRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody void delVisitorCompanyInRoleGroup(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String depId)//根据参数名取json中的参数
	{  
		roleGroupService.delVisitorCompanyInRoleGroup(request,nodeId,depId);
	}

	@ApiOperation(value="添加角色组职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="职位id,填写格式：[{'id':'id1'},{'id':'id2'},{'id':'id3'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addQuartersToRole", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addQuartersToRole(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String data)//根据参数名取json中的参数
	{  
		return roleGroupService.addQuartersToRole(request,nodeId,data);
	}
	@ApiOperation(value="查询角色组职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="['quarterscode','quartersname','Des','rzyqDesc','gzyq','id','position','positionid','positiontype','positiontypeid']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/queryQuartersByRoleID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryQuartersByRoleID(HttpServletRequest request)
	{  
		JSONObject jsonObject=roleGroupService.queryQuartersByRoleID(request);
		return jsonObject; //index 不能为空
	} 
	@ApiOperation(value="删除角色组职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="qId",value="成员id,填写格式：['id1','id2','id3'...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="nodeId",value="角色组id",required=true,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/delQuartersInRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody void delQuartersInRoleGroup(HttpServletRequest request,@RequestParam String nodeId,@RequestParam String qId)//根据参数名取json中的参数
	{  
		roleGroupService.delQuartersInRoleGroup(request,nodeId,qId);
	}
	
	
}
