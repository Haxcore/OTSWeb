package com.supcon.organizeWeb.control;

import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.annotation.OperationLog;
import com.supcon.organizeWeb.server.OrganizeServer;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@Controller
@Api(value="组织架构管理",tags="组织架构管理")
public class OrganizeControl {
	
	private OrganizeServer organizeServer;
	
	/*@RequestMapping(value="/login", method=RequestMethod.GET)
	public String index()
	{
		 
		return "organizeWeb/login";
	}
	
	
	
	@RequestMapping(value="/Organize/checkEmployee", method=RequestMethod.POST)  
	public String   checkEmployee(HttpServletRequest request ) throws IOException
	{  
       return "/mainFrame/index";
	 
        
		 
	}*/
	@ApiOperation(value="移动端登录接口")
	@RequestMapping(value="/msc/fusionsite-are-basic/v1/app/login/account", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject login_accoun_tapp(HttpServletRequest request,HttpServletResponse response,@RequestBody @Nullable Map<String,Object> UserInfo )
	{  
		return 	organizeServer.login_app(request,UserInfo); 
	}
	@ApiOperation(value="移动端登出接口")
	@RequestMapping(value="/msc/fusionsite-are-app-management/logout/account", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject loginOut_tapp(HttpServletRequest request,HttpServletResponse response )
	{  
		return 	organizeServer.loginOut_app(request); 
	}
	@RequestMapping(value="/msc/fusionsite-are-app-management/appBasicConfiguration", method=RequestMethod.GET)  
	public  @ResponseBody JSONObject appBasicConfiguration(HttpServletRequest request)
	{  
		return 	organizeServer.appBasicConfiguration(request); 
	}
	@ApiOperation(value="版本控制信息查询")
	@RequestMapping(value="/msc/fusionsite-are-app-management/appDeviceService/queryAppVersion", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryAppVersion(HttpServletRequest request,@RequestBody @Nullable Map<String,Object> paramInfo)
	{  
		return 	organizeServer.queryAppVersion(request,paramInfo); 
	}
	
	/*移动端根据token获取用户信息*/
	@RequestMapping(value="/Organize/getUserInfoByToken", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject getUserInfoByToken(HttpServletRequest request)
	{  
		return 	organizeServer.getUserInfoByToken(request); 
	}
	
	 
	@ApiOperation(value="编辑职位信息-部门编制")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="编制id",required=true,paramType="query"),
	    @ApiImplicitParam(name="isPrimary",value="是否负责人职位",required=true,dataType="Boolean",paramType="query"),
	    @ApiImplicitParam(name="number",value="编制编制人数",required=true,dataType="Long",paramType="query"),
	})
	@RequestMapping(value="/Organize/editworkoutItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject editworkoutItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.editworkoutItem(request); 
	}
	@ApiOperation(value="添加职位-部门编制")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="quartersID",value="职位id",required=true,paramType="query"),
	    @ApiImplicitParam(name="parentdepid",value="所属部门id",required=true,paramType="query"),
	    @ApiImplicitParam(name="isPrimary",value="是否负责人职位",required=true,dataType="Boolean",paramType="query"),
	    @ApiImplicitParam(name="number",value="编制编制人数",required=true,dataType="Long",paramType="query"),
	})
	@RequestMapping(value="/Organize/addworkoutItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addworkoutItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.addworkoutItem(request); 
	}
	
	@RequestMapping(value="/Organize/batchUpdateDepQuarters", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject batchUpdateDepQuarters(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.batchUpdateDepQuarters(request); 
	}
	
	@ApiOperation(value="删除职位-部门编制")
 	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="编制id数组",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0762",operDesc = "")
	@RequestMapping(value="/Organize/delworkoutItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject delworkoutItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.delworkoutItem(request); 
	}
	
	@ApiOperation(value="查询职位-部门编制")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识，请填写['quartersName','quartersID','number','isPrimary','isPrimarytext','depname']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(部门名称depname)",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="Filter_DepID",value="部门id",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryworkitem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryworkitem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.queryworkitem(request); 
	}
	@ApiOperation(value="移动部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="待移动部门id",required=true,paramType="query"),
	    @ApiImplicitParam(name="ref",value="移动至目标部门id",required=true,paramType="query"),
	    @ApiImplicitParam(name="position",value="移动至目标部门的位置(从0开始表示第一个)",required=true,dataType="Long",paramType="query"),

	})
	@RequestMapping(value="/Organize/movedepot", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject movedepot(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.movedepot(request); 
	}
	@ApiOperation(value="查询职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['quarterscode','quartersname','Des','rzyqDesc','gzyq','id','position','positionid','positiontype','positiontypeid']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(职位名称quartersname)",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="所属职务id",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryquarters", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject queryquarters(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.queryquarters(request); 
	}
	@ApiOperation(value="删除职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="职位id数组",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "auto_1589",operDesc = "")
	@RequestMapping(value="/Organize/deletequarter", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject deletequarter(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.deletequarter(request); 
	}
	@ApiOperation(value="编辑职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="职位id",required=true,paramType="query"),
	    @ApiImplicitParam(name="quartersname",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="desc",value="职位描述",required=false,paramType="query"),
	    @ApiImplicitParam(name="rzyqDesc",value="任职要求",required=false,paramType="query"),
	    @ApiImplicitParam(name="gzyq",value="岗位职责",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/editquarter", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject editquarter(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.editquarter(request); 
	}

	@ApiOperation(value="添加职位")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentid",value="职务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="quartersname",value="名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编码",required=false,paramType="query"),
	    @ApiImplicitParam(name="desc",value="职位描述",required=false,paramType="query"),
	    @ApiImplicitParam(name="rzyqDesc",value="任职要求",required=false,paramType="query"),
	    @ApiImplicitParam(name="gzyq",value="岗位职责",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/addquarter", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addquarter(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.addquarter(request); 
	}
	@ApiOperation(value="删除职务")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="职务id",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0763",operDesc = "")
	@RequestMapping(value="/Organize/deletePositionItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject deletePositionItem(HttpServletRequest request,HttpServletResponse response)
	{ 
		return 	organizeServer.deletePositionItem(request); 
	}
	@ApiOperation(value="添加职务")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="parentNode",value="父职务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="NodeContent",value="职务名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编码",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/addPositionItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addPositionItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.addPositionItem(request); 
	}
	@ApiOperation(value="编辑职务")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="职务id",required=true,paramType="query"),
	    @ApiImplicitParam(name="NodeContent",value="职务名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="Code",value="编码",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/editPositionItem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject editPositionItem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.editPositionItem(request); 
	}
	
	@ApiIgnore
	@ApiOperation(value="删除职务根节点")
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0764",operDesc = "")
	@RequestMapping(value="/Organize/deletepositiontype", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject deletepositiontype(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.deletepositiontype(request); 
	}
	@ApiIgnore
	@ApiOperation(value="添加职务根节点")
	@RequestMapping(value="/Organize/addpositiontype", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addpositiontype(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.addpositiontype(request); 
	}
	@ApiIgnore
	@ApiOperation(value="编辑职务根节点")
	@RequestMapping(value="/Organize/editpositiontype", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject editpositiontype(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.editpositiontype(request); 
	}
	
	@ApiOperation(value="初始化职务树节点信息")
	@RequestMapping(value="/Organize/querypositionsystem", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject querypositionsystem(HttpServletRequest request,HttpServletResponse response)
	{  
		return 	organizeServer.querypositionsystem(request); 
	} 
	@ApiOperation(value="添加或修改人事档案")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="code",value="编号",required=false,paramType="query",dataType="String"),
	    @ApiImplicitParam(name="name",value="姓名",required=true,paramType="query"),
	    @ApiImplicitParam(name="userName",value="登录账号",required=true,paramType="query"),
	    @ApiImplicitParam(name="password",value="密码",required=true,paramType="query"),
	    @ApiImplicitParam(name="sex",value="男：1，女：2",required=true,paramType="query"),
	    @ApiImplicitParam(name="depid",value="部门id",required=true,paramType="query"),
	    @ApiImplicitParam(name="quartersid",value="职位id",required=true,paramType="query"),
	    @ApiImplicitParam(name="state",value="在职：1，离职：2",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="人员id，编辑人员时必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="quartersLeave",value="职级",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="certificateType",value="证件类型id",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="certificateNumber",value="证件号",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="officePhone",value="办公电话",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="phone",value="手机号码",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="Email",value="邮件",required=false,defaultValue="",paramType="query"),
	    @ApiImplicitParam(name="address",value="家庭地址",required=false,defaultValue="",paramType="query"),
	})
	@RequestMapping(value="/Organize/addOrEditEmployee", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditEmployee(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.addOrEditEmployee(request, fromFile); 
	}
	@ApiOperation(value="添加或修改部门")
	@ApiImplicitParams({
		 @ApiImplicitParam(name="parentid",value="上级部门id，添加部门时为必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="id",value="部门编号，编辑部门时为必填",required=false,paramType="query"),
	    @ApiImplicitParam(name="name",value="部门名称",required=true,paramType="query"),
	    @ApiImplicitParam(name="code",value="编码",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/addOrEditDepartment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditDepartment(HttpServletRequest request )
	{  
		return	organizeServer.addOrEditDepartment(request); 
	}
	
	@ApiOperation(value="删除人事档案")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="填写格式：['id1','id2','id3',...]",required=false,paramType="query",dataType="String"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0765",operDesc = "")
	@RequestMapping(value="/Organize/delEmployee", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delEmployee(HttpServletRequest request)
	{  
		return	organizeServer.delEmployee(request);		
	}
	
	@ApiOperation(value="删除部门")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="部门编号",required=true,paramType="query"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "3000_56",operDesc = "")
	@RequestMapping(value="/Organize/delDepartment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delDepartment(HttpServletRequest request)
	{  
		return	organizeServer.delDepartment(request);
			
			
	}
	
	@ApiIgnore
	@RequestMapping(value="/Organize/queryresult", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryresult(HttpServletRequest request)
	{  
		return	organizeServer.queryresult(request);
	}
	
	@CrossOrigin(origins = "*") // 允许所有来源
	@ApiOperation(value="查询人事档案")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="['id','photo','name','code','userName','sex','birthDay','dep','depid','quarters','quartersid','quartersLeave','state','enterWorkTime','politicalStatusID','politicalStatus','nationID','nation','certificateTypeID','certificateType','certificateNumber','talentNames','talentids','officePhone','phone','Email','address']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryEmployee", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryEmployee(HttpServletRequest request )
	{  
		return	organizeServer.queryEmployee(request ); 
	} 
	@ApiIgnore
	@ApiOperation(value="查询某人人事档案")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="人员id",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryEmployeeByID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryEmployeeByID(HttpServletRequest request )
	{  
		return organizeServer.queryEmployeeByID(request);
	} 
	
	@CrossOrigin(origins = "*") // 允许所有来源
	@ApiOperation(value="查询部门")
	@RequestMapping(value="/Organize/queryDepartment", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryDepartment(HttpServletRequest request )
	{  
		return	organizeServer.queryDepartment(request ); 
	}
	@ApiOperation(value="下载人事档案导入模板")
	@RequestMapping(value="/Organize/downloadModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadModule(request); 
	}		
	@ApiOperation(value="导入人事档案")
	@RequestMapping(value="/Organize/importEmployeesDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importEmployeesDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importEmployeesDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出人事档案")
	@RequestMapping(value="/Organize/exportEmployeesDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportEmployeesDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportEmployeesDataFile(request ); 
	}
	@ApiOperation(value="下载部门导入模板")
	@RequestMapping(value="/Organize/downloadDepModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadDepModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadDepModule(request); 
	}	
	@ApiOperation(value="导入部门信息")
	@RequestMapping(value="/Organize/importDepartmentsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importDepartmentsDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importDepartmentsDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出部门信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "选中部门节点id", required = true, paramType = "query")
	})
	@RequestMapping(value="/Organize/exportDepartmentsDataFile", method=RequestMethod.GET)  
	public @ResponseBody  ResponseEntity<byte[]>  exportDepartmentsDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportDepartmentsDataFile(request ); 
	}
	@ApiIgnore
	@ApiOperation(value="学历学位申请表单-上传文件")
	@RequestMapping(value="/Organize/uploadCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadCefFile(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.uploadCefFile(request, fromFile); 
	}
	
	@ApiOperation(value="文件下载")
	@RequestMapping(value="/Organize/downloadCefFile", method=RequestMethod.GET)  
	@ApiImplicitParams({
	    @ApiImplicitParam(name="fileID",value="文件id",required=true,paramType="query"),
	   
	})
	public @ResponseBody  ResponseEntity<byte[]>  downloadCefFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.downloadCefFile(request ); 
	}
	@ApiIgnore
	@ApiOperation(value="学历学位申请表单-文件删除")
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0766",operDesc = "")
	@RequestMapping(value="/Organize/deleteCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteCefFile(HttpServletRequest request)
	{  
		return	organizeServer.deleteCefFile(request); 
	}
	@ApiOperation(value="人事档案-查询人员学历学位列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="['id','adminssionTime','graduationTime','school','professionalType','professionalTypeValue','major','education','educationValue','isHigestEDU','EDUCNumber','degree','degreeValue','isHighestACA','ACACNumber','learningStyle','EDUFileID','EDUFileName','EDUFiled','ACAFileID','ACAFileName','ACAFiled']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="id",value="人员id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/queryDegreeList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryDegreeList(HttpServletRequest request )
	{  
		return	organizeServer.queryDegreeList(request ); 
	} 
	@ApiOperation(value="查询生效的学历学位表单列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="['id','name','userID','dep','depID','adminssionTime','graduationTime','school','professionalType','professionalTypeValue','major','education','educationValue','isHigestEDU','EDUCNumber','degree','degreeValue','isHighestACA','ACACNumber','learningStyle','EDUFileID','EDUFileName','EDUFiled','ACAFileID','ACAFileName','ACAFiled']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/queryActiveDegreeList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryActiveDegreeList(HttpServletRequest request )
	{  
		return	organizeServer.queryActiveDegreeList(request ); 
	} 
	@ApiOperation(value="上传学历学位信息")
	@RequestMapping(value="/Organize/importDegreeDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importDegreeDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importDegreeDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出学历学位信息")
	@RequestMapping(value="/Organize/exportDegreeDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportDegreeDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportDegreeDataFile(request ); 
	}
	@ApiOperation(value="下载学历学位导入模板")
	@RequestMapping(value="/Organize/downloadDegreeDataModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadDegreeDataModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadDegreeDataModule(request); 
	}	
	
	@ApiOperation(value="查询人员荣誉信息")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="id",value="人员id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/queryHonorByID", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryHonorByID(HttpServletRequest request )
	{  
		return	organizeServer.queryHonorByID(request ); 
	}
	
	@ApiOperation(value="查询荣誉列表")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="['id','name','userID','dep','depID','honorName','time','level','levelValue','issuer','number','year','fileID','fileName','filed']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="name",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/queryActivHonorList", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryActivHonorList(HttpServletRequest request )
	{  
		return	organizeServer.queryActivHonorList(request ); 
	} 
	@ApiOperation(value="删除学历学位证书")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="degreeID",value="学历学位id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="fileID",value="证书文件id",required=true,paramType="query"),
 	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0767",operDesc = "")
	@RequestMapping(value="/Organize/deleteDegreeCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteDegreeCefFile(HttpServletRequest request)
	{  
		return	organizeServer.deleteDegreeCefFile(request); 
	}
	@ApiOperation(value="上传学历学位证书")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="type",value="类型,学历证书：EDUFile、学位证书：ACAFile",defaultValue="",required=true,paramType="query"),
 	    @ApiImplicitParam(name="degreeID",value="学历学位id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/uploadDegreeCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadDegreeCefFile(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.uploadDegreeCefFile(request, fromFile); 
	}
	@ApiOperation(value="删除学历学位")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="学历学位id,填写格式['id1','id2','id3',...]",required=true,paramType="query"),
  	})
	@OperationLog(opModule = "1000_employeemgr",operType = "3000_195",operDesc = "")
	@RequestMapping(value="/Organize/deleteDegree", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteDegree(HttpServletRequest request)
	{  
		return	organizeServer.deleteDegree(request); 
	}
	@ApiOperation(value="下载荣誉信息模板")
	@RequestMapping(value="/Organize/downloadHonorDataModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadHonorDataModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadHonorDataModule(request); 
	}		
	@ApiOperation(value="导入荣誉信息")
	@RequestMapping(value="/Organize/importHonorDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importHonorDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importHonorDataFile(fromFile,request ); 
	}
	@ApiOperation(value="删除荣誉证书文件")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="honorID",value="荣誉id",required=true,paramType="query"),
  	    @ApiImplicitParam(name="fileID",value="文件id",required=true,paramType="query"),
 	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0768",operDesc = "")
	@RequestMapping(value="/Organize/deleteHonorCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteHonorCefFile(HttpServletRequest request)
	{  
		return	organizeServer.deleteHonorCefFile(request); 
	}
	@ApiOperation(value="上传荣誉证书文件")
	@ApiImplicitParams({
  	    @ApiImplicitParam(name="honorID",value="荣誉id",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/uploadHonorCefFile", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadHonorCefFile(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.uploadHonorCefFile(request, fromFile); 
	}
	@ApiOperation(value="删除荣誉")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="荣誉id,填写格式['id1','id2','id3',...]",required=true,paramType="query"),
  	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0769",operDesc = "")
	@RequestMapping(value="/Organize/deleteHonor", method=RequestMethod.POST)  
	public @ResponseBody JSONObject deleteHonor(HttpServletRequest request)
	{  
		return	organizeServer.deleteHonor(request); 
	}
	
	@ApiOperation(value="导出荣誉信息")
	@RequestMapping(value="/Organize/exportHonorDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportHonorDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportHonorDataFile(request ); 
	}
	
	
	@ApiOperation(value="下载访客导入模板")
	@RequestMapping(value="/Organize/downloadVisitorModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadVisitorModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadVisitorModule(request); 
	}	
	@ApiOperation(value="导入访客信息")
	@RequestMapping(value="/Organize/importVisitorsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importVisitorsDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importVisitorsDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出访客信息")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="fromVisitor",value="类型",defaultValue="isVisitor",required=true,paramType="query"),
  	})
	@RequestMapping(value="/Organize/exportVisitorsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportVisitorsDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportVisitorsDataFile(request ); 
	}
	@ApiOperation(value="查询学历学位申请人权限")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="id",value="申请人id",required=true,paramType="query"),
  	})
	@RequestMapping(value="/Organize/checkDegreeApplyMemberAuth", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkDegreeApplyMemberAuth(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.checkDegreeApplyMemberAuth(request ); 
	}
	@ApiIgnore
	@ApiOperation(value="获取当前用户信息")
	@RequestMapping(value="/Organize/getCurrentUserInfor", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getCurrentUserInfor(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.getCurrentUserInfor(request ); 
	}
	@ApiIgnore
	@ApiOperation(value="获取部门下的子部门和人员信息")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="fromVisitor",value="查询公司下的信息(输入isVisitor)，默认查询部门下的信息",required=false,paramType="query"),
	    @ApiImplicitParam(name="id",value="部门或公司的id，默认查询根节点下的信息",required=false,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryDepWithEmpById", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryDepWithEmpById(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.queryDepWithEmpById(request ); 
	}
	
	@ApiOperation(value="添加或编辑人员荣誉信息")
 	@ApiImplicitParams({
	    @ApiImplicitParam(name="code",value="编号",required=false,paramType="query",dataType="String"),
	    
	})
	@RequestMapping(value="/Organize/addOrEditHonor", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditHonor(HttpServletRequest request)
	{  
		return	organizeServer.addOrEditHonor(request); 
	}
	
	@ApiOperation(value="上传签章图片")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="pwd",value="签名密码",required=false,paramType="query",dataType="String"),
	})
	@RequestMapping(value="/Organize/uploadEmployeeSignature", method=RequestMethod.POST)  
	public @ResponseBody JSONObject uploadEmployeeSignature(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.uploadEmployeeSignature(request, fromFile); 
	}
	
	
	@ApiOperation(value="查询当前用户签章图片")
	@ApiImplicitParams({
 	})
	@RequestMapping(value="/Organize/queryEmployeSignatrue", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryEmployeSignatrue(HttpServletRequest request )
	{  
		return	organizeServer.queryEmployeSignatrue(request ); 
	} 
	
	@ApiOperation(value="查询用户签章图片")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",value="查询的列标识",
	    defaultValue="[ 'id','photo','name','code', 'dep','quarters','updatetime']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",defaultValue="asc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列",defaultValue="code",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/queryAllEmployeSignatrue", method=RequestMethod.POST)  
	public @ResponseBody JSONObject queryAllEmployeSignatrue(HttpServletRequest request )
	{  
		return	organizeServer.queryAllEmployeSignatrue(request ); 
	}
		
	@ApiOperation(value="添加或修改人员签名")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="userID",value="人员id",required=true,paramType="query",dataType="String"),
	})
	@RequestMapping(value="/Organize/addOrEditEmployeeSignature", method=RequestMethod.POST)  
	public @ResponseBody JSONObject addOrEditEmployeeSignature(HttpServletRequest request, @RequestParam(value="fromFile",required=false) MultipartFile fromFile)
	{  
		return	organizeServer.addOrEditEmployeeSignature(request, fromFile); 
	}
	
	@ApiOperation(value="删除人员签名")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="ids",value="填写格式：['id1','id2','id3',...]",required=false,paramType="query",dataType="String"),
	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0770",operDesc = "")
	@RequestMapping(value="/Organize/delEmployeeSignature", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delEmployeeSignature(HttpServletRequest request)
	{  
		return	organizeServer.delEmployeeSignature(request);		
	}
	
	@ApiOperation(value="下载电子签名导入模板")
	@RequestMapping(value="/Organize/downloadSignModule", method=RequestMethod.GET)  
	public @ResponseBody ResponseEntity<byte[]> downloadSignModule(HttpServletRequest request) throws IOException
	{  
		return	organizeServer.downloadSignModule(request); 
	}		
	@ApiOperation(value="导入电子签名")
	@RequestMapping(value="/Organize/importSignsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  JSONObject  importSignsDataFile(@RequestParam("fromFile") MultipartFile fromFile ,HttpServletRequest request )
	{  
		return	organizeServer.importSignsDataFile(fromFile,request ); 
	}
	@ApiOperation(value="导出电子签名")
	@RequestMapping(value="/Organize/exportSignsDataFile", method=RequestMethod.POST)  
	public @ResponseBody  ResponseEntity<byte[]>  exportSignsDataFile(HttpServletRequest request ) throws IOException
	{  
		return	organizeServer.exportSignsDataFile(request ); 
	}
	//人员履历变更列表
	@RequestMapping(value="/Organize/selAntecedents", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selAntecedents(HttpServletRequest request)
	{  
		return	organizeServer.selAntecedents(request);		
	}
	//证书列表
	@RequestMapping(value="/Organize/selCerts", method=RequestMethod.POST)  
	public @ResponseBody JSONObject selCerts(HttpServletRequest request)
	{  
		return	organizeServer.selCerts(request);		
	}
	//证书详情文件
	@RequestMapping(value="/Organize/getCertsDetail", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getCertsDetail(HttpServletRequest request)
	{  
		return	organizeServer.getCertsDetail(request);		
	}
	//证书详情文件测试接口
	@RequestMapping(value="/Organize/scheduleUpdateCERTTest", method=RequestMethod.POST)  
	public @ResponseBody JSONObject scheduleUpdateCERTTest(HttpServletRequest request)
	{  
		return	organizeServer.scheduleUpdateCERTTest();		
	}
	//获取部门信息
	@RequestMapping(value="/Organize/getDepartmentInfo", method=RequestMethod.POST)  
	public @ResponseBody JSONObject getDepartmentInfo(HttpServletRequest request)
	{  
		return	organizeServer.getDepartmentInfo(request);		
	}	
	@ApiOperation(value="注册人员信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name="code",value="编号",required=false,paramType="query"),
		@ApiImplicitParam(name="name",value="用户名",required=true,paramType="query"),
	    @ApiImplicitParam(name="userName",value="登录账号",required=true,paramType="query"),
	    @ApiImplicitParam(name="password",value="密码",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/registerEmployee", method=RequestMethod.POST)  
	public @ResponseBody JSONObject registerEmployee(HttpServletRequest request)
	{  
		return	organizeServer.registerEmployee(request); 
	}
	
	
	@CrossOrigin(origins = "*") // 允许所有来源
	@ApiOperation(value="根据Key获取人员信息")
	@RequestMapping(value="/Organize/getUserInfoByKey", method=RequestMethod.POST) 
	@ApiImplicitParams({
		@ApiImplicitParam(name="usekey",value="usekey",required=false,paramType="query"),
		@ApiImplicitParam(name="uID",value="usekey",required=false,paramType="query")
 	})
	public  @ResponseBody JSONObject getUserInfoByKey(HttpServletRequest request)
	{  
		return 	organizeServer.getUserInfoByKey(request); 
	}
	
	public OrganizeServer getOrganizeServer() {
		return organizeServer;
	}


	@Autowired
	public void setOrganizeServer(OrganizeServer organizeServer) {
		this.organizeServer = organizeServer;
	}
	
	@ApiOperation(value = "上传职称证书文件")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "professionalId", value = "职称信息id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "上传职称证书文件", value = "/Organize/uploadProfessionalCefFile", method = RequestMethod.POST)
	public JSONObject uploadProfessionalCefFile(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) {
		return organizeServer.uploadProfessionalCefFile(request, fromFile);
	}
	
	@ApiOperation(value = "删除职称证书文件")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "professionalId", value = "职称信息id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "fileID", value = "文件id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "删除职称证书文件", value = "/Organize/deleteProfessionalCefFile", method = RequestMethod.POST)
	public JSONObject deleteProfessionalCefFile(HttpServletRequest request) {
		return organizeServer.deleteProfessionalCefFile(request);
	}
	
	@ApiOperation(value = "添加或编辑职称信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "professionalId", value = "职称信息id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "name", value = "职称名称id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "grade", value = "职称级别", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "category", value = "职称类别id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "major", value = "专业", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "highestLevel", value = "是否本人最高等级", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "reviewMethod", value = "评审方式", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "issuanceDate", value = "发证时间", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "issuanceUnit", value = "发证单位", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "effectiveDate", value = "生效年月", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "evaluationDate", value = "评定日期", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "evaluationUnit", value = "评定单位", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "description", value = "填写说明", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "certificateNumber", value = "证书编号", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "fileId", value = "附件id", required = false, paramType = "query", dataType = "String")
	})
	@ResponseBody
	@RequestMapping(name = "添加或编辑职称信息", value = "/Organize/addOrEditProfessionalTitle", method = RequestMethod.POST)
	public JSONObject addOrEditProfessionalTitle(HttpServletRequest request) {
		return organizeServer.addOrEditProfessionalTitle(request);
	}
	
	@ApiOperation(value = "删除职称信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ids", value = "职称信息id，填写格式['id1', 'id2', 'id3', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "删除职称信息", value = "/deleteProfessionalTitle", method = RequestMethod.POST)
	public JSONObject deleteProfessionalTitle(HttpServletRequest request) {
		return organizeServer.deleteProfessionalTitle(request);
	}
	
	@ApiOperation(value = "职称信息列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", 
				defaultValue = "['id', 'nameId', 'name', 'grade', 'categoryId', 'category', 'major', 'highestLevel', 'reviewMethod', 'issuanceDate', 'issuanceUnit', 'effectiveDate', 'evaluationDate', 'evaluationUnit', 'certificateNumber', 'filed', 'fileId', 'fileName']"),
		@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "职称信息列表", value = "/Organize/queryProfessionalTitleList", method = RequestMethod.POST)
	public JSONObject queryProfessionalTitleList(HttpServletRequest request) {
		return organizeServer.queryProfessionalTitleList(request);
	}
	
	@ApiOperation(value = "上传职业资格证书文件")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "professionalQualifyId", value = "职业资格id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "上传职业资格证书文件", value = "/Organize/uploadProfessionalQualifyCefFile", method = RequestMethod.POST)
	public JSONObject uploadProfessionalQualifyCefFile(HttpServletRequest request, @RequestParam(value = "fromFile", required = false) MultipartFile fromFile) {
		return organizeServer.uploadProfessionalQualifyCefFile(request, fromFile);
	}
	
	@ApiOperation(value = "删除职业资格证书文件")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "professionalQualifyId", value = "职业资格id", required = true, paramType = "query"),
		@ApiImplicitParam(name = "fileID", value = "文件id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "删除职业资格证书文件", value = "/Organize/deleteProfessionalQualifyCefFile", method = RequestMethod.POST)
	public JSONObject deleteProfessionalQualifyCefFile(HttpServletRequest request) {
		return organizeServer.deleteProfessionalQualifyCefFile(request);
	}
	
	@ApiOperation(value = "添加或编辑职业资格信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "professionalQualifyId", value = "职业资格id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "category", value = "职业资格类别id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "name", value = "职业资格名称id", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "certificateName", value = "证书名称", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "grade", value = "级别", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "theoryScore", value = "理论成绩", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "operationScore", value = "操作成绩", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "highestLevel", value = "最高等级", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "description", value = "填写说明", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "issuanceDate", value = "发证时间", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "evaluationScore", value = "评定成绩", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "issuanceUnit", value = "发证机关", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "certificateNumber", value = "证书编号", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "expirationDate", value = "有效期截止", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "remark", value = "备注", required = false, paramType = "query", dataType = "String"),
		@ApiImplicitParam(name = "fileId", value = "附件id", required = false, paramType = "query", dataType = "String")
	})
	@ResponseBody
	@RequestMapping(name = "添加或编辑职业资格信息", value = "/Organize/addOrEditProfessionalQualification", method = RequestMethod.POST)
	public JSONObject addOrEditProfessionalQualification(HttpServletRequest request) {
		return organizeServer.addOrEditProfessionalQualification(request);
	}
	
	@ApiOperation(value = "删除职业资格信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "ids", value = "职称信息id，填写格式['id1', 'id2', 'id3', ...]", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "删除职业资格信息", value = "/deleteProfessionalQualification", method = RequestMethod.POST)
	public JSONObject deleteProfessionalQualification(HttpServletRequest request) {
		return organizeServer.deleteProfessionalQualification(request);
	}
	
	@ApiOperation(value = "职业资格列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", 
				defaultValue = "['id', 'categoryId', 'category', 'nameId', 'name', 'certificateName', 'grade', 'theoryScore', 'operationScore', 'highestLevel', 'description', 'issuanceDate', 'evaluationScore', 'issuanceUnit', 'certificateNumber', 'expirationDate', 'filed', 'fileId', 'fileName']"),
		@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "employeeId", value = "人员id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "职业资格列表", value = "/Organize/queryProfessionalQualifyList", method = RequestMethod.POST)
	public JSONObject queryProfessionalQualifyList(HttpServletRequest request) {
		return organizeServer.queryProfessionalQualifyList(request);
	}

	@ApiOperation(value = "Sass 验证token")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "token", value = "token认证", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "Sass 验证token", value = "/Organize/saasVerifyCheckToken", method = RequestMethod.POST)
	public JSONObject saasVerifyCheckToken(HttpServletRequest request) throws Exception {
		return organizeServer.saasVerifyCheckToken(request);
	}
	
	@ApiOperation(value = "Sass 刷新token")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "token", value = "token认证", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "Sass 刷新token", value = "/Organize/saasVerifyRefreshToken", method = RequestMethod.POST)
	public JSONObject saasVerifyRefreshToken(HttpServletRequest request) throws Exception {
		return organizeServer.saasVerifyRefreshToken(request);
	}
	
	@ApiOperation(value = "查询人员所属的公司信息")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", 
				defaultValue = "['id', 'code','name', 'cattr','ctype','cercode','estart', 'eend']"),
		@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "eid", value = "人员id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "查询人员所属的公司信息", value = "/Organize/queryEmployeeCompanys", method = RequestMethod.POST)
	public JSONObject queryEmployeeCompanys(HttpServletRequest request) {
		return organizeServer.queryEmployeeCompanys(request);
	}
	
	@ApiOperation(value="添加人员公司")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="eid",value="人员id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="cids",value="公司id",required=true,paramType="query"),
	})
	@RequestMapping(value="/Organize/addEmpCompanys", method=RequestMethod.POST)  
	public  @ResponseBody JSONObject addEmpCompanys(HttpServletRequest request)
	{  
		return 	organizeServer.addEmpCompanys(request); 
	}
	
	@ApiOperation(value="删除人员公司")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="eid",value="人员id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="ids",value="公司id,填写格式['id1','id2','id3',...]",required=true,paramType="query"),
  	})
	@OperationLog(opModule = "1000_employeemgr",operType = "x_0771",operDesc = "")
	@RequestMapping(value="/Organize/delEmpCompanys", method=RequestMethod.POST)  
	public @ResponseBody JSONObject delEmpCompanys(HttpServletRequest request)
	{  
		return	organizeServer.delEmpCompanys(request); 
	}
	
	
	@ApiOperation(value = "Sass 退出登录")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "stoken", value = "token认证", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "Sass 退出登录", value = "/Organize/saasLogout", method = RequestMethod.POST)
	public JSONObject saasLogout(HttpServletRequest request) throws Exception {
		return organizeServer.saasLogout(request);
	}
	 
	@RequestMapping(value="/Organize/testSaas", method=RequestMethod.POST)  
	public @ResponseBody JSONObject testSaas(HttpServletRequest request) throws Exception
	{  
		return	organizeServer.testSaas(request); 
	}
	
	@ApiOperation(value="批量更新管理员端用户")
	@ApiImplicitParams({
 	    @ApiImplicitParam(name="ids",value="用户id,填写格式['id1','id2','id3',...]",required=true,paramType="query"),
	    @ApiImplicitParam(name="type",value="操作类型,1:添加管理员,0:删除管理员",required=true,paramType="query"),
 	})
	@RequestMapping(value="/Organize/batchUpadateManagers", method=RequestMethod.POST)  
	public @ResponseBody JSONObject batchUpadateManagers(HttpServletRequest request )
	{  
		return	organizeServer.batchUpadateManagers(request); 
	}
	
	
	/*@ApiOperation(value = "查询管理员端用户列表")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "page", value = "开始页码", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "rows", value = "每页数据量", required = true, dataType = "Long", paramType = "query"),
		@ApiImplicitParam(name = "querycolumn", value = "查询的列标识", required = true, paramType = "query", defaultValue = "['id', 'code','name']"),
		@ApiImplicitParam(name = "idcolumn", value = "id列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sord", value = "排序方法，升序asc，降序desc", defaultValue = "desc", required = true, paramType = "query"),
		@ApiImplicitParam(name = "sidx", value = "排序列", required = true, paramType = "query"),
		@ApiImplicitParam(name = "eid", value = "人员id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(name = "查询人员所属的公司信息", value = "/Organize/queryManagers", method = RequestMethod.POST)
	public JSONObject queryManagers(HttpServletRequest request) {
		return organizeServer.queryManagers(request);
	}*/
	
	@ApiOperation(value="验证用户的支付密码")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="pwd",value="支付密码",required=true,paramType="query",dataType="String"),
	})
	@RequestMapping(value="/Organize/checkPayPWD", method=RequestMethod.POST)  
	public @ResponseBody JSONObject checkPayPWD(HttpServletRequest request)
	{  
		return	organizeServer.checkPayPWD(request); 
	}

	@ApiOperation(value = "同步SupOS组织数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "param", value = "webhook接收的事件数据结构", required = true),
	})
	@ResponseBody
	@RequestMapping(value = "/Organize/deliverySupOS", method = RequestMethod.POST)
	public JSONObject deliverySupOS(@RequestBody JSONObject param) {
		return organizeServer.deliverySupOS(param);
	}
	
	
	@ApiOperation(value = "易思云验证token")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "stoken", value = "token认证", required = true, paramType = "query"),
	})
	@ResponseBody
	@RequestMapping(name = "易思云验证token", value = "/Organize/ysyVerifyCheckToken", method = RequestMethod.POST)
	public JSONObject ysyVerifyCheckToken(HttpServletRequest request) throws Exception {
		return organizeServer.ysyVerifyCheckToken(request);
	}
	
}
