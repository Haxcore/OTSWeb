package com.supcon.authorityWeb.Controller;

import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityWeb.Service.AuthorityMgrService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;

@Api(value="权限管理接口",tags="权限管理接口")
@Controller   //控制层	调用service进行业务逻辑控制
public class AuthorityController {
	
	@Autowired
	private AuthorityMgrService authoritymgr;
	
	@ApiOperation(value="权限管理页面")
	@RequestMapping(value="/Aindex", method = {RequestMethod.GET})    
	public String index()
	{
		return "authorityWeb/AuthorityRoleGroupManage";
	}
	@ApiOperation(value="添加权限")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="带添加的权限项编码集，填写形式:['code1','code2','code3',...]",required=true,paramType="query"),
 	    @ApiImplicitParam(name="roleId",value="权限节点id",required=true,paramType="query")
	})
	@RequestMapping(value="/authorityWeb/addAuthority", method=RequestMethod.POST)  
	public @ResponseBody String addAuthority(HttpServletRequest request,@RequestParam String id)  //可以传递string数组或者直接在request中赋值
	{  
	  return authoritymgr.addAuthority(request,id);
	}
	
	@RequestMapping(value="/authorityWeb/hasRight", method=RequestMethod.POST)  
	public @ResponseBody String hasRight(HttpServletRequest request )  //可以传递string数组或者直接在request中赋值
	{  
	  return authoritymgr.hasRight(request );
	}
	
	@ApiOperation(value="是否有云培训权限")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="code",value="权限编码",required=true,paramType="query"),
	    @ApiImplicitParam(name="fromPagee",value="是否来自于页面",required=true,paramType="query"),
 	    @ApiImplicitParam(name="id",value="节点id",required=true,paramType="query")
	})
	@RequestMapping(value="/authorityWeb/hasCloudRight", method=RequestMethod.POST)  
	public @ResponseBody String hasCloudRight(HttpServletRequest request )  //可以传递string数组或者直接在request中赋值
	{  
	  return authoritymgr.hasCloudRight(request );
	}
	
	@ApiOperation(value="删除权限")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="带删除的权限项编码集，填写形式:['code1','code2','code3',...]",required=true,paramType="query"),
 	    @ApiImplicitParam(name="roleId",value="权限节点id",required=true,paramType="query")
	})
	@RequestMapping(value="/authorityWeb/deleteAuthority", method=RequestMethod.POST)  
	public @ResponseBody String deleteAuthority(HttpServletRequest request)  //可以传递string数组或者直接在request中赋值
	{  
		return authoritymgr.deleteAuthority(request);
	}

	@ApiIgnore
	@ApiOperation(value="查询权限集合")
	@RequestMapping(value="/authorityWeb/queryAuthoritys", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryAuthoritys(HttpServletRequest request)
	{  
		return authoritymgr.queryAuthoritys(request);
	}
	
	//###########################################角色树
	//添加或修改角色
	@ApiOperation(value="添加或修改角色")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentid",value="父角色组节点id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="name",value="角色组名",required=true,paramType="query"),
 	    @ApiImplicitParam(name="code",value="角色组名编码,编辑角色时必填",required=false,paramType="query"),
	})
	@RequestMapping(value="/authorityWeb/addOrEditRoleGroups", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditoleGroups(HttpServletRequest request)
	{  
		return  authoritymgr.addOrUpdataRoleGroup(request);
	}

	//查找角色
	@ApiOperation(value="查询角色")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="filter",value="请填写all",required=true,paramType="query"),
 	    @ApiImplicitParam(name="needcode",value="请填写true",required=true,paramType="query",dataType="Boolean"),
 	})
	@RequestMapping(value="/authorityWeb/queryRoleGroups",method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryRoleGroups(HttpServletRequest request)
	{  
		return authoritymgr.queryRoleGroups(request);
	}
	//删除角色
	@ApiOperation(value="删除角色")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="角色组节点id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/authorityWeb/delRoleGroup", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delRoleGroup(HttpServletRequest request)
	{  
		return authoritymgr.delRoleGroup(request);
	}
	
	@ApiIgnore
	@ApiOperation(value="获取角色组集合，权限页面初始化")
	@RequestMapping(value="/authorityWeb/selectAuthorityInit", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selectAuthorityInit(HttpServletRequest request)
	{  	
		JSONObject jsonObject=authoritymgr.selectAuthorityInit(request);
		return jsonObject;
	}
	/**
	 * 保存权限参数
	 * @param request
	 */
	@ApiOperation(value="保存权限参数")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="data",value="权限参数的json数据，如[{'id':'id1','name':'name1'},{'id':'id2','name':'name2'},...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="权限项id",required=true,paramType="query"),
	    @ApiImplicitParam(name="roleId",value="角色组节点id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/authorityWeb/saveAuthorityParam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject saveAuthorityParam(HttpServletRequest request)
	{  	
		return authoritymgr.saveAuthorityParam(request);
	} 
	/**
	 * 过滤查询
	 */
	@ApiIgnore
	@RequestMapping(value="/authorityWeb/searchAuthorityByParam", method=RequestMethod.POST)  
	public @ResponseBody JSONObject searchAuthorityByParam(HttpServletRequest request)
	{  	
		return null;
	} 
	@RequestMapping(value="/authorityWeb/updateAuthrityRange", method=RequestMethod.POST)  
	public @ResponseBody JSONObject updateAuthrityRange(HttpServletRequest request)
	{  	
		return authoritymgr.updateAuthrityRange(request);
	} 
	@RequestMapping(value="/authorityWeb/batchUpdateAuthrityRange", method=RequestMethod.POST)  
	public @ResponseBody JSONObject batchUpdateAuthrityRange(HttpServletRequest request)
	{  	
		return authoritymgr.batchUpdateAuthrityRange(request);
	} 
	
	@RequestMapping(value="/authorityWeb/selAuthorityRangeInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selAuthorityRangeInfo(HttpServletRequest request)
	{  	
		return authoritymgr.selAuthorityRangeInfo(request);
	}

	@ApiOperation(value = "查询任务导航权限以及和当前人员同一角色组下其它人员")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "人员id", required = true, paramType = "query")
	})
	@CrossOrigin
	@ResponseBody
	@RequestMapping(value = "/authorityWeb/getTaskNavAuthority", method = RequestMethod.POST)
	public JSONObject getTaskNavAuthority(String id) {
		return authoritymgr.getTaskNavAuthority(id);
	}

	@ResponseBody
	@RequestMapping(value = "/authorityWeb/openDesktopAssistant", method = RequestMethod.POST)
	public JSONObject openDesktopAssistant() {
		return authoritymgr.openDesktopAssistant();
	}
}
