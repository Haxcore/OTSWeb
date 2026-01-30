package com.supcon.mainFrame.control;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bluetron.eco.sdk.api.SuposApi;
import com.bluetron.eco.sdk.dto.common.ApiResponse;
import com.sinopec.siam.utils.StringUtils;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.SignUtil;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisMapUtil;
import com.supcon.commonResource.util.RedisSetUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.mainFrame.annotation.UserLoginToken;
import com.supcon.mainFrame.server.MainFrameServer;
import com.supcon.organizeEntity.ActiveEmployee;
import com.supcon.organizeEntity.Employee;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.support.DefaultMultipartHttpServletRequest;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
@Api(value="登录、页面初始化",tags="登录、页面初始化、人员验证接口")
@Controller
public class HomeControl {
	
	public static final Logger LOGGER = LoggerFactory.getLogger(HomeControl.class);
    @Autowired
    public BaseDaoNoGenericsImp dao;
    
	@ApiIgnore
	@ApiOperation(value="检测用户并跳转到首页")
	@UserLoginToken
	@RequestMapping(value = "/checkEmployee", method = RequestMethod.GET)
	public String checkEmployee(HttpServletRequest request) throws IOException {
		return "mainFrame/index";
	}
    @RequestMapping(value = "/checkLoginState", method = RequestMethod.GET)
    @ResponseBody
    public JSONObject checkLoginState(HttpServletRequest request){
        
        String token = request.getParameter("token");
        
        JSONObject respon=mainFrameServer.heart( request ); 
        
        String res=OperResult.Success;
        
        if(respon.getString("result")!=OperResult.Success) {
            
            return respon;
        }
        if(redisStringUtil.get(token)!=null) {
            
            res=OperResult.Failed;
        }
        return OperResult.onlyCreateResult(res,"");
    }
	@RequestMapping(value = "/accessToken", method = RequestMethod.GET)
    @ResponseBody
    public JSONObject accessToken(HttpServletRequest request){
        
        String token = UUID.randomUUID().toString().replace("-", "");
        
        String code = request.getParameter("code");
        
        ApiResponse apiResponse = SuposApi.authService.accessToken(code, "/mainFrame/login" + "?code=" + token);
        
        JSONObject ret = new JSONObject();
        LOGGER.error("apires"+apiResponse.getResponseBody()+apiResponse.getHttpCode());
        if (apiResponse.getHttpCode() == 200) {
            
            JSONObject result =JSONObject.parseObject(apiResponse.getResponseBody());
            //登录用户名
            
            //TODO 将supOS用户与应用用户关联
            String personCode = result.getString("personCode");
            String accessToken = result.getString("accessToken");
            //TODO 应用自身的权限业务,此处相当于应用原来的登录成功后操作
            Employee emp=dao.findByPrimaryParamater(dao.getSession(), "from Employee where code=?0",Employee.class, personCode);
            
            ret.put("token", accessToken);
            
            ret.put("userId", emp.getId());
            
            ret.put("UserName", emp.getName());
            
            ret.put("UserId", emp.getId());

            ret.put("_Department", emp.getDepartment() == null?"":emp.getDepartment().getName());
            
            ret.put("_Quarters", emp.getQuarters() == null?"":emp.getQuarters().getName());
            
            ret.put("_Email", emp.getEmail() == null?"":emp.getEmail() );
            
            HashSet<String> set = mainFrameServer.getMediator().getAllAuthorityByEmployeeId(emp.getId());
            
            JSONArray rightAry = new JSONArray();
            
            for(String iter : set)
            {
                rightAry.add(iter);
            }
            ret.put("rights", rightAry);
            
            redisStringUtil.set(result.getString("accessToken"), ret.toString());
            
            GlobalInfo.updateThreadLocal(ret);
            
            return ret;
        } 
        return ret;
    }
	
	@RequestMapping(value = "/accessSinOpecToken", method = RequestMethod.GET)
    @ResponseBody
    public JSONObject accessSinOpecToken(HttpServletRequest request){

		String uid = request.getParameter("uid");
		LOGGER.info("UID==>" + uid);

		String ecode = request.getParameter("ecode");//应用系统编码
		JSONObject ret = new JSONObject();
		
		String cmd=" userName=?0";
		if(StringUtils.isNotEmpty(ecode)) {
			cmd="clerkNumber=?0";
			uid = ecode;
		}		
		
		 

		List<Employee> empList = dao.findByHQL(dao.getSession(), "from Employee where "+cmd+" and nState= 0 and (deleted = 0 or deleted is null)",Employee.class,uid);
		LOGGER.info("from Employee where " + cmd + " and nState= 0 and (deleted = 0 or deleted is null)");
		if(empList == null || empList.size() == 0) {
			ret.put("result", "error");
			LOGGER.info("error1==>empList.size() == 0");
			return ret;
		}else if (empList.size() > 1) {//同一用户编码，多个用户账号
			
			JSONArray arry = new JSONArray();
			for(Employee emp : empList) {
				JSONObject obj = new JSONObject();
				obj.put("id", emp.getId());
				obj.put("code", emp.getCode());//应用系统编号
				obj.put("name", emp.getName());//应用系统名称
				obj.put("clerkcode", emp.getClerkcode());//应用账号标识
				obj.put("clerknumber", emp.getClerkNumber());//员工编号
				arry.add(obj);
			}
			ret.put("result", "hasMore");
			ret.put("data", arry.toJSONString());
			return ret;
		}else {//只有一个应用账号

			Employee emp=empList.get(0);//dao.findByPrimaryParamater(dao.getSession(), "from Employee where code=?0 and nState= 0 ",Employee.class, code);

			if(emp == null) {
				ret.put("result", "error");
				LOGGER.info("error2==>emp == null");
				return ret;
			}

			String accessToken= TokenUtil.getToken(emp.getId());

			ret.put("token", accessToken);

			ret.put("userId", emp.getId());

			ret.put("UserName", emp.getName());

			ret.put("UserId", emp.getId());

			ret.put("_Department", emp.getDepartment() == null?"":emp.getDepartment().getName());

			ret.put("_Quarters", emp.getQuarters() == null?"":emp.getQuarters().getName());

			ret.put("_Email", emp.getEmail() == null?"":emp.getEmail() );

			HashSet<String> set = mainFrameServer.getMediator().getAllAuthorityByEmployeeId(emp.getId());

			JSONArray rightAry = new JSONArray();

			for(String iter : set)
			{
				rightAry.add(iter);
			}
			ret.put("rights", rightAry);

			redisStringUtil.set(accessToken, ret.toString());

			GlobalInfo.updateThreadLocal(ret);


			//登录成功
			JSONArray logArray=new JSONArray();
			logArray.add("z_0559");
			this.getMainFrameServer().addLog(emp.getId(), "auto_1358",logArray.toJSONString());


			return ret;
		}
	}


	/**
	 * 中天合创单点登录
	 * @param token 认证用户
	 * @return ret
	 */
	@RequestMapping(value = "/getAuthInfo", method = RequestMethod.GET)
	@ResponseBody
	public JSONObject getAuthInfo(String token) {
		JSONObject param = new JSONObject();
		param.put("token", token);
		JSONObject authObj = HttpRequestUtil.httpPost("{baseUrl}SSO/DirectAuthLogin/GetAuthInfo", param, false);
		if (authObj == null) {
			return OperResult.CreateResult(OperResult.Failed, "获取用户名接口失败!");
		}
		String Username = authObj.getString("Username");
		List<Employee> employeeList = dao.findByHQL("from Employee where username = \'" + Username + "\'", Employee.class);

		if(employeeList == null || employeeList.size() == 0){
			return OperResult.CreateResult(OperResult.Failed, "用户不存在");
		}

		Employee employee = employeeList.get(0);

		JSONObject ret = new JSONObject();
		String accessToken = TokenUtil.getToken(employee.getId());
		ret.put("token", accessToken);
		ret.put("userId", employee.getId());
		ret.put("UserName", employee.getName());
		ret.put("UserId", employee.getId());
		ret.put("_Department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
		ret.put("_Quarters", employee.getQuarters() != null ? employee.getQuarters().getName() : "");
		ret.put("_Email", employee.getEmail() != null ? employee.getEmail() : "");
		HashSet<String> set = mainFrameServer.getMediator().getAllAuthorityByEmployeeId(employee.getId());
		JSONArray rightArray = new JSONArray();
		rightArray.addAll(set);
		ret.put("rights", rightArray);
		redisStringUtil.set(accessToken, ret.toString());
		GlobalInfo.updateThreadLocal(ret);
		// 记录日志
		JSONArray logArray = new JSONArray();
		logArray.add("z_0559");
		mainFrameServer.addLog(employee.getId(), "auto_1358", logArray.toJSONString());

		return ret;
	}
	
	@ApiIgnore
	@RequestMapping(value="/uploadFile", method=RequestMethod.POST)  
	public     void uploadFile( DefaultMultipartHttpServletRequest request,HttpServletResponse response) throws CloneNotSupportedException, IOException
	{   
		  	mainFrameServer.uploadFile( request,response); 
	} 
	
	
	
	@ApiIgnore
	@ApiOperation(value="检查用户名称是否重复",response = JSONObject.class)
	@ApiImplicitParams({
	    @ApiImplicitParam(name="forgotName"),
	    @ApiImplicitParam(name="oPass"),
	    @ApiImplicitParam(name="nPass"),
	    @ApiImplicitParam(name="dPass"),
	})
	@RequestMapping(value = "/checkNameExist", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject checkNameExist(HttpServletRequest request, HttpServletResponse response) throws IOException {
		JSONObject jsonObject = new JSONObject();
		String newPassword = CommonHelper.decryptStr(request.getParameter("nPass"));
		String forgotName = CommonHelper.decryptStr(request.getParameter("forgotName"));
		String originPassword = CommonHelper.decryptStr(request.getParameter("oPass"));
		// 检查用户存在，返回 ID
		String eid = mainFrameServer.getMediator().CheckUser(forgotName,originPassword);




		if (eid == null) {
			jsonObject.put("result", "false");
		} else {


			// 修改密码
			Boolean updateSuccess = mainFrameServer.getMediator().updataPassword(eid, newPassword);
			if (!updateSuccess) {
				jsonObject.put("result", "error");
			} else {
				jsonObject.put("result", "true");
			}

		}
		return jsonObject;
	}
	@ApiIgnore
	@ApiOperation(value="注册页面")
	@RequestMapping(value = "/login", method = RequestMethod.GET)
	public String login() {

	 	return "mainFrame/login";
	}

	@Value("${supos.url:''}")
    private String single_url;
    @Value("${supos.signal:'1'}")
    private String single_signal;
    
	@ApiOperation(value="注销",notes="前置条件：已登录")
	@RequestMapping(value = "/signOut", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject signOut(HttpServletRequest request) {

		this.getMainFrameServer().addLog(GlobalInfo.getUserInfo(), "0000_6");
		//GlobalInfo.clearUserInfo();

		CommonHelper.unlockLogin(redisStringUtil,  CommonHelper.getIpAddr(request) );

		redisMapUtil.delete((String)GlobalInfo.getThreadLocalValue("token"));

		LoggerFactory.getLogger(HomeControl.class).error("signOut");

		JSONObject respon=new JSONObject();

		respon.put("single_url", single_url);

		respon.put("single_signal", single_signal);

		respon.put("single_sinopec_signal", GlobalInfo.getOpenSinopecFilter() && CommonHelper.getServerScheme(request).equals("https"));

		respon.put("result",OperResult.Success);
		//判断是否为单点登录
		return respon;
	}

	/**
	 * 定时刷新在线状态
	 */
	@Scheduled(cron = "0/10 * * * * ?")
	public synchronized void sessionManage() {
		// 遍历sessionManage集合，当前时间 - 上一次心跳时间 > 1min，deleteRefKey，lock
		int expireTime = 30 * 1000;
		Long currentTime = CommonHelper.getNew().getTime();
		String sessionManageKey = RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, "sessionManage");
		Set<String> set = redisSetUtil.getRefKey(sessionManageKey);
		if (set != null) {
			// 从后往前遍历
			List<String> list = new ArrayList<>(set);
			for (int i = list.size() - 1; i >= 0; i--) {
				String key = list.get(i);
				Long lastTime = redisStringUtil.get(key) != null ? Long.valueOf(redisStringUtil.get(key)) : currentTime;
				if (currentTime - lastTime > expireTime) {
					redisSetUtil.deleteSetKey(sessionManageKey, key);
				}
			}
		}
	}

	@Autowired
	public RedisMapUtil redisMapUtil;
	
	@Autowired
	private RedisStringUtil redisStringUtil;

	@Autowired
	private RedisSetUtil redisSetUtil;
	
	//    paramType：表示参数放在哪个地方
	//    header-->请求参数的获取：@RequestHeader(代码中接收注解)
	//    query-->请求参数的获取：@RequestParam(代码中接收注解)
	//    path（用于restful接口）-->请求参数的获取：@PathVariable(代码中接收注解)
	//    body-->请求参数的获取：@RequestBody(代码中接收注解)
	//    form（不常用）
	@ApiOperation(value="登录")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="UserName",value="admin",required=true,paramType="query"),
	    @ApiImplicitParam(name="Password",value="admin",required=true,paramType="query"),
	    @ApiImplicitParam(name="saveName",value="false",required=true,paramType="query",dataType="Boolean")
	})
	@RequestMapping(value = "/home", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject index(HttpServletRequest request, HttpServletResponse response) {		
		
		try(Session oSession = dao.openSession())
		{
			Transaction transaction = oSession.beginTransaction();

			JSONObject jsonObject = new JSONObject();
			String userName = CommonHelper.decryptStr(request.getParameter("UserName"));
			String password = CommonHelper.decryptStr(request.getParameter("Password"));
			String ret = mainFrameServer.getMediator().CheckUser(oSession, response, userName, password);
			if (ret != null) {


				JSONObject param = JSONObject.parseObject(ret); 

				String locked = param.getString("locked");
				if(StringUtils.isNotEmpty(locked)&& locked.equals("1")) {//锁定状态
					try
					{
						transaction.commit();
					}
					catch(Exception ep)
					{
						transaction.rollback();
					}
					return param; 
				}


				if (!CommonHelper.hasDogAuth(redisStringUtil, true, new JSONObject())) {
					return OperResult.onlyCreateResult(OperResult.Failed, "dog_auth_failed");
				}
				
				String strKey = param.getString("token") ;

				redisStringUtil.set(strKey, param.toJSONString(), RedisUtilBase.ONEDAY);
				GlobalInfo.updateThreadLocal(param);

				Employee employee = dao.findById(oSession, param.getString("userId"), Employee.class);
				ActiveEmployee activeEmployee;
				List<ActiveEmployee> activeEmployeeList = dao.findByHQL(oSession, "from ActiveEmployee where employee.id = \'" + param.getString("userId") + "\'", ActiveEmployee.class);
				if (activeEmployeeList.isEmpty()) {
					activeEmployee = new ActiveEmployee();
					activeEmployee.setId(UUID.randomUUID().toString());
					activeEmployee.setEmployee(employee);
					dao.save(oSession, activeEmployee);
				} else {
					activeEmployee = activeEmployeeList.get(0);
					dao.update(oSession, activeEmployee);
				}
				activeEmployee.setLoginTime(new Date());
				 
				param.put("id", param.getString("userId"));
				param.put("headportraitUrlServerPath", employee.getHeadportraitUrlServerPath() != null ? employee.getHeadportraitUrlServerPath() : "");
				param.put("isBblStation", GlobalInfo.getIsBblStation());
				this.mainFrameServer.getMediator().sendLoginEvent(oSession,param);

				JSONArray logArray=new JSONArray();
				logArray.add("z_0559");
				this.getMainFrameServer().getMediator().addLog(oSession,param.getString("userId"), "auto_1358",logArray.toJSONString());

				if(!CommonHelper.lockLogin(redisStringUtil, jsonObject,CommonHelper.getIpAddr(request)))
				{
					try
					{
						transaction.commit();
					}
					catch(Exception ep)
					{
						transaction.rollback();
					}
					return jsonObject;
				}

				//GlobalInfo.threadLocal.
				mainFrameServer.getMediator().saveAuthorityToSessionAttribute();

				/*
				String saveName = CommonHelper.decryptStr(request.getParameter("SaveName"));
				if (StringUtils.isEmpty(saveName)) {
					Cookie cookieSave = new Cookie("isSave", "false");
					cookieSave.setMaxAge(0);
					cookieSave.setPath("/");

					Cookie cookieUser = new Cookie("user", "false");
					cookieUser.setMaxAge(0);
					cookieUser.setPath("/");

					Cookie cookiePwd = new Cookie("pwd", "false");
					cookiePwd.setMaxAge(0);
					cookiePwd.setPath("/");

					response.addCookie(cookieSave);
					response.addCookie(cookieUser);
					response.addCookie(cookiePwd);
				} else {
					int useTime=7*24*60*60;//七天
					Cookie cookieSave = new Cookie("isSave", "true");
					cookieSave.setMaxAge(useTime);
					cookieSave.setPath("/");

					Cookie cookieUser = new Cookie("user", CommonHelper.decryptStr(request.getParameter("UserName")));
					cookieUser.setMaxAge(useTime);
					cookieUser.setPath("/");

					Cookie cookiePwd = new Cookie("pwd", CommonHelper.decryptStr(request.getParameter("Password")));
					cookiePwd.setMaxAge(useTime);
					cookiePwd.setPath("/");

					response.addCookie(cookieSave);
					response.addCookie(cookieUser);
					response.addCookie(cookiePwd);
				}
				*/
				request.getSession().setMaxInactiveInterval(24*60*60);

				//jsonObject.put("token",param.getString("token"));// TokenUtil.getToken(GlobalInfo.getUserInfo()));

				try
				{
					transaction.commit();
				}
				catch(Exception ep)
				{
					transaction.rollback();
				}
				param.put("isTPT", GlobalInfo.getIsTPT());
				return param;
			}

			//登录失败，对应的用户失败次数自加1次，判定是否到达锁定状态的次数



			JSONArray logArray=new JSONArray();
//			String userName=request.getParameter("UserName");
//			String password=request.getParameter("Password");
			logArray.add("z_0560");
			logArray.add("1000_editEmployeeDlg_userName" + userName);
			logArray.add("1000_editEmployeeDlg_password" + password);
			this.getMainFrameServer().getMediator().addLog(oSession,"", "auto_1358",logArray.toJSONString());

			jsonObject.put("error", 401);
			jsonObject.putAll(OperResult.onlyCreateResult(OperResult.Failed, "UserName or Password was wrong"));

			try
			{
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
			}
			return jsonObject;
		}
		catch(Exception ep)
		{

			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}
	}

	@RequestMapping(value = "/autoLoginAndRegister", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject autoLoginAndRegister(HttpServletRequest request, HttpServletResponse response) {

		try(Session oSession = dao.openSession())
		{
			Transaction transaction = oSession.beginTransaction();
			JSONObject jsonObject = new JSONObject();
			String username=request.getParameter("UserName");
			String ret = mainFrameServer.getMediator().CheckUser(oSession, response, username, username);
			if (ret != null) {

				JSONObject param = JSONObject.parseObject(ret);

				String strKey = param.getString("token") ;

				redisStringUtil.set(strKey, param.toJSONString(), RedisUtilBase.ONEDAY);

				GlobalInfo.updateThreadLocal(param);

				Employee employee = dao.findById(oSession, param.getString("userId"), Employee.class);

				ActiveEmployee activeEmployee;

				List<ActiveEmployee> activeEmployeeList = dao.findByHQL(oSession, "from ActiveEmployee where employee.id = \'" + param.getString("userId") + "\'", ActiveEmployee.class);
				if (activeEmployeeList.isEmpty()) {
					activeEmployee = new ActiveEmployee();
					activeEmployee.setId(UUID.randomUUID().toString());
					activeEmployee.setEmployee(employee);
					dao.save(oSession, activeEmployee);
				} else {
					activeEmployee = activeEmployeeList.get(0);
					dao.update(oSession, activeEmployee);
				}
				activeEmployee.setLoginTime(new Date());

				param.put("id", param.getString("userId"));

				param.put("headportraitUrlServerPath", employee.getHeadportraitUrlServerPath() != null ? employee.getHeadportraitUrlServerPath() : "");

				this.mainFrameServer.getMediator().sendLoginEvent(oSession,param);

				mainFrameServer.getMediator().saveAuthorityToSessionAttribute();
				try
				{
					transaction.commit();
				}
				catch(Exception ep)
				{
					transaction.rollback();
				}

				return param;
			}else{
				//注册该账号

			}

			return jsonObject;
		}
		catch(Exception ep)
		{

			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}
	}


	private MainFrameServer mainFrameServer;
	@ApiOperation(value="菜单栏初始化",notes="前置条件：已登录")
	@RequestMapping(value = "/getLeftMenu", method = RequestMethod.POST)
	public @ResponseBody JSONArray getLeftMenu(HttpServletRequest request) {
		return mainFrameServer.getMenu(request);
	}
	
	/**前端心跳服务
	 * @param request
	 * @return
	 */
	@RequestMapping(value="/heart", method=RequestMethod.POST)  
	//客户端心跳
	public     @ResponseBody JSONObject heart(HttpServletRequest request ) 
	{   
		return  mainFrameServer.heart( request ); 
	} 
	
	@RequestMapping(value="/appCheckVersion", method=RequestMethod.POST)  
	//客户端心跳
	public     @ResponseBody JSONObject appCheckVersion(HttpServletRequest request ) 
	{   
		return  mainFrameServer.appCheckVersion( request ); 
	} 
	
	
	@ApiIgnore
	@ApiOperation(value="菜单栏初始化",notes="前置条件：已登录")
	@RequestMapping(value = "/getLeftMenuex", method = RequestMethod.POST)
	public @ResponseBody JSONObject getLeftMenu(HttpServletRequest request, @RequestParam String test) {
		Exception e1 = null;
		try {
			JSONObject requestObj = (JSONObject) JSONObject.parse(test);
			JSONObject obj = new JSONObject();
			obj.put("name", requestObj.get("test"));
		} catch (Exception e) {
			e1 = e;
		}
		return null;
	}
	
	@ApiOperation(value="查询工作待办",notes="前置条件：已登录")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="type",value="请求类型，请填写forWork",required=true,paramType="query"),
	    @ApiImplicitParam(name="firstRequest",value="是否第一次请求",required=true,dataType="Boolean",paramType="query"),
	})
	@RequestMapping(value = "/queryWorkWaitingDatax", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject queryWorkWaitingData(HttpServletRequest request){
		return mainFrameServer.getMediator().queryWorkWaitingData(request);
	}
	@ApiOperation(value="查询日志",notes="前置条件：已登录")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['id','name','code','logDesc','createtime','oper']",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(时间createtime、操作logDesc)",
	    required=true,paramType="query"),
	})
	@RequestMapping(value = "/querylog", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject querylog(HttpServletRequest request){
		return mainFrameServer.querylog(request) ;
	}
 
	@ApiOperation(value="查询待办列表",notes="前置条件：已登录")
	@ApiImplicitParams({
	    @ApiImplicitParam(name="page",value="开始页码",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="rows",value="每页的数据量",required=true,dataType="Long",paramType="query"),
	    @ApiImplicitParam(name="querycolumn",
	    value="查询的列标识，请填写['pendname','class','id','postusername','createtime']",required=true,paramType="query"),
	    @ApiImplicitParam(name="idcolumn",value="id列，请填写id",required=true,paramType="query"),
 	    @ApiImplicitParam(name="sord",value="排序方法，升序asc,降序desc",required=true,paramType="query"),
	    @ApiImplicitParam(name="sidx",value="排序列(创建时间createtime、名称pendname、单据编号tableId)",
	    required=true,paramType="query"),
	    @ApiImplicitParam(name="workwaitingstyle",value="待办类型，默认为全部待办。今日dayUpcoming、一周weekUpcoming、一月monthUpcoming",
	    required=true,paramType="query"),
	})
	@RequestMapping(value = "/queryWorkWaitingListx", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject queryWorkWaitingList(HttpServletRequest request){
		return mainFrameServer.getMediator().queryWorkWaitingList(request);
	}
	@ApiIgnore
	@ApiOperation(value="查询学习待办列表",notes="前置条件：已登录")
	@RequestMapping(value = "/queryStudyWaitingDatax", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject queryStudyWaitingData(){
		return mainFrameServer.getMediator().queryStudyWaitingData();
	}
	
	/*@RequestMapping(value = "/queryStudyWaitingListx", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject queryStudyWaitingList(HttpServletRequest request){
		return mainFrameServer.getMediatorServer().queryStudyWaitingList(request);
	}*/
	
	@ApiOperation(value="获取apk二维码")
	@RequestMapping(value = "/getLoalApkCode", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject getLoalApkCode(HttpServletRequest request){
		return mainFrameServer.getLoalApkCode(request);
	}

	@ApiOperation(value = "获取登录二维码")
	@ResponseBody
	@RequestMapping(value = "/getLoginQRcode", method = RequestMethod.POST)
	public JSONObject getLoginQRcode() {
		return mainFrameServer.getLoginQRcode();
	}

	@ApiOperation(value = "根据App获取用户信息")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "qrCodeId", value = "二维码id", required = true, paramType = "query"),
			@ApiImplicitParam(name = "token", value = "app扫码token", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/getTokenFromApp", method = RequestMethod.POST)
	public JSONObject getTokenFromApp(HttpServletRequest request) {
		return mainFrameServer.getTokenFromApp(request);
	}

	@ApiOperation(value = "二维码登录——轮询")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "qrCodeId", value = "二维码id", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/qrCodeLoginPC", method = RequestMethod.POST)
	public JSONObject qrCodeLoginPC(HttpServletRequest request) {
		return mainFrameServer.qrCodeLoginPC(request);
	}

	@ApiOperation(value = "发送短信验证码")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "phoneNumber", value = "手机号", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/sendVerifyCode", method = RequestMethod.POST)
	public String sendVerifyCode(HttpServletRequest request) throws Exception {
		return mainFrameServer.sendVerifyCode(request);
	}

	@ApiOperation(value = "输入短信验证码")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "phoneNumber", value = "手机号", required = true, paramType = "query"),
			@ApiImplicitParam(name = "code", value = "验证码", required = true, paramType = "query")
	})
	@ResponseBody
	@RequestMapping(value = "/inputVerifyCode", method = RequestMethod.POST)
	public JSONObject inputVerifyCode(HttpServletRequest request) {
		return mainFrameServer.inputVerifyCode(request);
	}

	@ApiOperation(value="获取新手引导主要数据")
	@RequestMapping(value = "/getGuideMainData", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject getGuideMainData(HttpServletRequest request){
		return mainFrameServer.getGuideMainData(request);
	}
	@ApiOperation(value="获取新手引导节点数据")
	@RequestMapping(value = "/getGuideNodeData", method = RequestMethod.POST)
	@ResponseBody
	public JSONObject getGuideNodeData(HttpServletRequest request){
		return mainFrameServer.getGuideNodeData(request);
	}
	
	/**导出日志记录表
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@ApiOperation(value = "导出日志记录表")
	@RequestMapping(value="/exportLogRecordsForm", method=RequestMethod.POST)  
	public ResponseEntity<byte[]> exportLogRecordsForm(HttpServletRequest request) throws Exception{
		
		return mainFrameServer.exportLogRecordsForm(request);
	}
	
	/**用户长时间无操作，移除token信息，返回首页
	 * @param request
	 * @return
	 */
	@ResponseBody
	public JSONObject clearUserToken(HttpServletRequest request){
		return signOut(request);
	}
	
	public MainFrameServer getMainFrameServer() {
		return mainFrameServer;
	}

	@Autowired
	public void setMainFrameServer(MainFrameServer mainFrameServer) {
		this.mainFrameServer = mainFrameServer;
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

	/**
	 * OTS单点登录TPT加签
	 */
	@ResponseBody
	@RequestMapping(value = "/signature", method = RequestMethod.GET)
	public JSONObject signature() {
		if (StringUtils.isEmpty(GlobalInfo.getTptUrl())) {
			return OperResult.CreateResult(OperResult.Failed, "");
		}
		String tptAccessKey = GlobalInfo.getTptAccessKey();
		String tptSecretKey = GlobalInfo.getTptSecretKey();
		String salt = String.valueOf(System.currentTimeMillis());
		String tptUrl = GlobalInfo.getTptUrl();
		String username = GlobalInfo.getUserName();
		String tenantId = "0";
		String platform = "tpt-sso";

		// 处理参数
		Map<String, String> paramMap = new HashMap<>();
		paramMap.put("username", username);
		paramMap.put("tenantId", tenantId);
		paramMap.put("app", tptAccessKey);
		paramMap.put("salt", salt);
		paramMap.put("platform", platform);
		StringBuilder dataBuilder = new StringBuilder();
		paramMap.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.forEach(entry -> dataBuilder.append(entry.getKey())
						.append("=")
						.append(entry.getValue())
						.append("&"));
		// 移除掉多余的末尾 & 符号，否则验签的时候会报错
		String data = StrUtil.removeSuffix(dataBuilder.toString(), "&");
		// 加签
		String signature = SignUtil.generateSignature(data, tptSecretKey, salt);
		// 前端302重定向跳转
		String queryParam = data + "&sign=" + signature;

		// 请求参数有效期是5分钟，如果参数无效，则会跳回到登录页面
		// 理想情况应该是传入啥 URL 就打开啥，但是目前签名后的参数只有 /login 页面能识别，导致只能登录到主页面去
		return OperResult.CreateResult(OperResult.Success, tptUrl + "?" + queryParam);
	}
}
