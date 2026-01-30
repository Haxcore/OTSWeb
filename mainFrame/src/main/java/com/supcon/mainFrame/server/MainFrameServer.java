package com.supcon.mainFrame.server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.SSOPrincipal;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.enumClass.RedisKeyEnum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.SMUtil;
import com.supcon.commonResource.SendSmsUtil;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.commonResource.util.YamlConfigBean;
import com.supcon.mainFrame.Entity.LogItem;
import com.supcon.mainFrame.JobTask.DogAuthJobTask;
import com.supcon.organizeEntity.ActiveEmployee;
import com.supcon.organizeEntity.Employee;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.DefaultMultipartHttpServletRequest;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;


@Component
public class MainFrameServer implements IWebServer{

	private MediatorServer mediator;

	 
	 
	public JSONArray getMenu(HttpServletRequest request) {
		// TODO Auto-generated method stub

		JSONArray oJSONArray = null;
		String strLeftKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY, Authority.class.getSimpleName() +"_LeftMenu",GlobalInfo.getUserInfo());
		
		try {
			String value = redisStringUtil.get(strLeftKey);

			if (value != null) {
				oJSONArray = JSONArray.parseArray(value);
			}

			//CommonHelper.lock.lock();
			//oJSONArray = cacheManger.getUserMenu(GlobalInfo.getUserInfo());
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			//CommonHelper.lock.unlock();
		}

		if(oJSONArray != null && oJSONArray.size() != 0 )
		{			
			return oJSONArray;
		}

		//需要保证后台权限更新完毕
		oJSONArray =  this.getMediator().getMenu(request);
		
		for(int i=0; i<oJSONArray.size();++i)
		{

			JSONObject oCurJSONObject = (JSONObject) oJSONArray.get(i);

			JSONArray oCurChildren = oCurJSONObject.getJSONArray("children");

			if(oCurChildren == null)
			{
				continue;
			}
			for(int j = i + 1; j<oJSONArray.size(); )
			{
				JSONObject oJSONObject = (JSONObject) oJSONArray.get(j);

				if(oCurJSONObject.get("id").equals(oJSONObject.get("id")))
				{
					JSONArray oChildren = oJSONObject.getJSONArray("children");

					if(oChildren != null){
						for(int t=0; t<oChildren.size(); ++t)
						{
							oCurChildren.add(oChildren.get(t));
						}
					}

					oJSONArray.remove(j);

				}
				else
				{
					j++;
				}
			}
		}
		cacheManger.addUserMenu(GlobalInfo.getUserInfo(), oJSONArray);
		
		String strKey = RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,Authority.class.getSimpleName() + RedisKeyEnum._completeSignal_);
		
		if(redisStringUtil.get(strKey)!=null) {
			
			redisStringUtil.set(strLeftKey,oJSONArray.toString());
		}

		return oJSONArray;

	}
	@Autowired
	private RedisStringUtil redisStringUtil;
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		// TODO Auto-generated method stub
		
		
		JSONObject _trainLeaning = new JSONObject();
		_trainLeaning.put("id", "basicset");
		_trainLeaning.put("name",  ("c_0001") );
		_trainLeaning.put("icon", "fa fa-users");
		JSONArray _trainLeaningChild = new JSONArray();
		if (mediator.hasAuthority("2001_OTSmgr_OperationLog"))
		{
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "logMenu");
			_myWait.put("name",  ("c_0004"));
			
			
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "mainFrame/logMgr.jsp");
			_trainLeaningChild.add(_myWait);
		}
		
		if (mediator.hasAuthority("2001_CodeMgr"))
		{
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "CodeMgr");
			_myWait.put("name",  ("z_0344"));
			
			
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "mainFrame/codeMgr.jsp");
			_trainLeaningChild.add(_myWait);
		}
		if (mediator.hasAuthority("systemSetting"))
		{
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "systemSetting");
			_myWait.put("name",  ("systemSetting"));
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "mainFrame/systemSetting.jsp");
			_trainLeaningChild.add(_myWait);
		}
		if (mediator.hasAuthority("2001_HomepageConfig")) {
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "HomepageConfig");
			_myWait.put("name", "x_0104");
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "mainFrame/homepageConfig.jsp");
			_trainLeaningChild.add(_myWait);
		}
		
		
		_trainLeaning.put("children", _trainLeaningChild);
		if (_trainLeaningChild.size() > 0)// 有子节点才添加基础设置节点
		{
		  oJSONArray.add(_trainLeaning);
		}
	}

	@Override
	public AuthorityGroup init() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}

	public MediatorServer getMediator() {
		return mediator;
	}

	@Autowired
	public void setMediator(MediatorServer mediator) {
		this.mediator = mediator;
	}

	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	@Autowired
	private CacheManger cacheManger; 
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querylog(HttpServletRequest request){
		
		List<JSONObject> oItemList = new ArrayList<JSONObject>(); 
		int  nTotalCount = querylogInner(request,oItemList);
	    
		DataTable oTable = TableHelper.CreateTable(request);
		int i=0;
		for(JSONObject iter : oItemList)
		{ 
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", i++);
			oRow.setValue("username",  iter.get("eUserName"));
			oRow.setValue("name", iter.get("ename"));
			oRow.setValue("code", iter.get("eCode"));
			oRow.setValue("createtime", iter.get("createtime"));
			oRow.setValue("logDesc", iter.get("logDesc"));
			oRow.setValue("paramData", iter.get("jsonDataStr"));
			oRow.setValue("ip", iter.get("ipAddress"));
			
			if(StringUtils.isNotBlank(iter.getString("jsonDataStr"))) {
				oRow.setValue("operation", true);
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void addLog(String employeeID, String operDesc,String... params) {
		addLogInner(dao.getSession(),employeeID,operDesc,params);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void addLog(Session oSession,String employeeID, String operDesc,String... params) {
		addLogInner(oSession,employeeID,operDesc,params);
	}
	
	public void addLogInner(Session oSession,String employeeID, String operDesc,String... params) {
		// TODO Auto-generated method stub
		
		LogItem oItem = new LogItem();
		
		if(StringUtils.isNotBlank(employeeID)) {
			oItem.setEmployee(dao.findById(oSession,employeeID, Employee.class));
			if(oItem.getEmployee() == null)
			{
				return ;
			}
		}
		oItem.setLogDesc(operDesc);
		
		//加入log详情
		if(params.length>0) {
			for (int i = 0; params != null && i < params.length; i++) {
				 
				 if(params[i]!=null) {
			            oItem.setJsonDataStr(params[i]);
				 }
		     }  
		}
		oItem.setIpAddress(CommonHelper.getRealIp(GlobalInfo.getRequest()));
		dao.save(oSession,oItem);
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void addLog(Session session,String ip,String employeeID, String operDesc,String... params) {
		// TODO Auto-generated method stub
		
		LogItem oItem = new LogItem();
		if(StringUtils.isNotBlank(employeeID)) {
			oItem.setEmployee(dao.findById(session,employeeID, Employee.class));
			if(oItem.getEmployee() == null)
			{
				return ;
			}
		}
		oItem.setLogDesc(operDesc);
		
		//加入log详情
		if(params.length>0) {
			for (int i = 0; params != null && i < params.length; i++) {
				 
				 if(params[i]!=null) {
			            oItem.setJsonDataStr(params[i]);
				 }
		     }  
		}
		oItem.setIpAddress(ip);
		dao.save(session,oItem);
	}

	@Override
	public Object initJobTask() {
		List<JobTaskBase> list = new ArrayList<JobTaskBase>();
		if (GlobalInfo.isNeedDogAuth()) {
			list.add(new DogAuthJobTask(redisStringUtil));
		}

		return list;
	}
	
	public JSONObject heart(HttpServletRequest request) {
		
		JSONObject dogAuthInfoObj = new JSONObject();
		boolean hasAuth = CommonHelper.hasDogAuth(redisStringUtil,false,dogAuthInfoObj);
		
		if (hasAuth) {
			// 不需要狗授权或拥有狗授权
			if(CommonHelper.updataLockLogin(redisStringUtil,CommonHelper.getIpAddr(request))) {
				String msg="";
				if (GlobalInfo.getOpenSinopecFilter() && CommonHelper.getServerScheme(request).equals("https")) {
					try {
						SSOPrincipal ssoPrincipal = ((SSOPrincipal) ContextHolder.getContext().getAttribute(SSOPrincipal.NAME_OF_SESSION_ATTR));
						if(ssoPrincipal.getAppAccount()==null ||ssoPrincipal.getAppAccount().length == 0){//判断是否存在本应用的账号
							msg="sinopec_auth_failed";
						}
					}catch(Exception e) {
						msg="sinopec_auth_failed";
					}
				}

				if(msg.isEmpty()){
					return OperResult.onlyCreateResult(OperResult.Success, dogAuthInfoObj);
				}else{
					return OperResult.onlyCreateResult(OperResult.Success,  msg);
				}
				
			}
		}

		return OperResult.onlyCreateResult(OperResult.Failed, dogAuthInfoObj);
	}
	
	@Autowired
	   private	DistributionBase distributionBase;
	public void uploadFile(DefaultMultipartHttpServletRequest request, HttpServletResponse resp) throws IOException {
		
		 resp.setContentType("text/html; charset=UTF-8");




	        //获取一个Response的Write对象
	        PrintWriter writer = resp.getWriter();

	        
		// TODO Auto-generated method stub
		MultipartFile  oFile  = request.getFileMap().get("imgFile");
		  
		  
		String strEx = "";
		String filePath = ""; 
		int index = oFile.getOriginalFilename().lastIndexOf(".");
		
		if(index >= 0)
		{
		  strEx = oFile.getOriginalFilename().substring( index);
		}
		
		String  id = UUID.randomUUID().toString();
    	filePath =  "/resource/imgFile/" + id;
    	

		{
    		filePath = filePath+strEx ;
		}
		  JSONObject obj = new JSONObject();
		  obj.put("error", 0);
		  obj.put("url", getDistributionBase().fileUrl( filePath));
		try {
			getDistributionBase().upload(oFile, filePath);
		} catch (IllegalStateException e) {
			// TODO Auto-generated catch block
			 obj.put("error", "1");
			  obj.put("message", e.getMessage());
			  
			e.printStackTrace();
		 
		} catch (IOException e) {
			// TODO Auto-generated catch block
			 obj.put("error", "1");
			  obj.put("message", e.getMessage());
			  
			e.printStackTrace();
		 
			
		} 
		
		
		
		
			writer.println( obj.toJSONString());
		  
		 
		  
		 //将writer对象中的内容输出
	        writer.flush();
	        //关闭writer对象
	        writer.close();
	}

	public DistributionBase getDistributionBase() {
		return distributionBase;
	}

	public void setDistributionBase(DistributionBase distributionBase) {
		this.distributionBase = distributionBase;
	}

	public CacheManger getCacheManger() {
		return cacheManger;
	}

	public void setCacheManger(CacheManger cacheManger) {
		this.cacheManger = cacheManger;
	}

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getLoalApkCode(HttpServletRequest request) {
		/*String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
				+"://" + request.getServerName()//服务器地址
				+ ":" + CommonHelper.getServerPort(request) //端口号
				+ request.getContextPath() //应用名称，如果应用名称为
				; //请求参数
		requestUrl  += "/trainApp/mobilebase_release.apk";
		String erCodePath= "/ApkCodeTemp/"+ CommonHelper.getServerScheme(request) //当前链接使用的协议
		+"_" + request.getServerName()//服务器地址
		+ "_" + CommonHelper.getServerPort(request) //端口号
		+ request.getContextPath().replace("/", "_");
		*
		*/
		String requestUrl= GlobalInfo.getAndroidUpdateAndress();
		if(requestUrl == null  || requestUrl.isEmpty()){
			
			JSONObject msg=new JSONObject();			
			msg.put("param", LangHelper.getMessage("z_0231"));
			return OperResult.onlyCreateResult(OperResult.Failed,msg);
		}
		
		String urlStr=requestUrl.substring(requestUrl.indexOf("//")+2);
		urlStr = urlStr.substring(0,urlStr.indexOf("/")).replace(".","_").replace(":","_");
		String erCodePath = "/ApkCodeTemp/"+urlStr+"_"+requestUrl.substring(requestUrl.lastIndexOf("/")+1).replace(".","_");
		File erCodeFile = distributionBase.download(erCodePath+".png");
		if (erCodeFile == null || !erCodeFile.exists()) {//文件不存在则重新生成
			ServletContext servletContext = request.getServletContext();
 			String logoPath = servletContext.getRealPath("/trainApp/app_logo.png");//得到文件所在位置
			
			CommonHelper.orCode(requestUrl, erCodePath,logoPath,distributionBase);
		}
		JSONObject codeFilePath=new JSONObject();
		String str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), erCodePath+".png");
		codeFilePath.put("erCode", str);
		
		return OperResult.onlyCreateResult(OperResult.Success,codeFilePath);
	}

	public JSONObject getLoginQRcode() {
		JSONObject resultObj = new JSONObject();
		String qrCodeId = UUID.randomUUID().toString();
		if (StringUtils.isBlank(qrCodeId)) {
			resultObj.put("param", LangHelper.getMessage("z_0231"));
			return OperResult.onlyCreateResult(OperResult.Failed, resultObj);
		}
		String qrCodeFilePath = "/loginQRcode/" + qrCodeId + "_login";
		distributionBase.download(qrCodeFilePath + ".png");
		CommonHelper.orCode(qrCodeId, qrCodeFilePath, null, distributionBase);
		String qrCodePath = distributionBase.getPreViewUrl(GlobalInfo.getRequest(), qrCodeFilePath + ".png");
		resultObj.put("qrCodeId", qrCodeId);
		resultObj.put("qrCodePath", qrCodePath);

		return resultObj;
	}

	public JSONObject getTokenFromApp(HttpServletRequest request) {
		String appToken = request.getParameter("token");
		if (StringUtils.isNotBlank(appToken)) {
			redisStringUtil.set("qrCodeLogin_" + request.getParameter("qrCodeId"), appToken, RedisUtilBase.ONEMINUTE * 5);
		} else {
			return OperResult.CreateResult(OperResult.Failed);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject qrCodeLoginPC(HttpServletRequest request) {
		String key = "qrCodeLogin_" + request.getParameter("qrCodeId");
		if (redisStringUtil.hasKey(key)) {
			String appToken = redisStringUtil.get(key);
			String userInfo = redisStringUtil.get(appToken);
			if (StringUtils.isNotBlank(userInfo)) {
				
				if (!CommonHelper.hasDogAuth(redisStringUtil, true, new JSONObject())) {
					return OperResult.onlyCreateResult(OperResult.Failed, "dog_auth_failed");
				}
				
				JSONObject param = JSONObject.parseObject(userInfo);
				String token = TokenUtil.getToken(param.getString("userId"));
				param.put("token", token);
				redisStringUtil.set(token, param.toJSONString(), RedisUtilBase.ONEDAY);
				GlobalInfo.updateThreadLocal(param);
				// 在线人员
				ActiveEmployee activeEmployee;
				List<ActiveEmployee> activeEmployeeList = dao.findByHQL("from ActiveEmployee where employee.id = \'" + param.getString("userId") + "\'", ActiveEmployee.class);
				if (activeEmployeeList.isEmpty()) {
					activeEmployee = new ActiveEmployee();
					activeEmployee.setId(UUID.randomUUID().toString());
					activeEmployee.setEmployee(dao.findById(param.getString("userId"), Employee.class));
					dao.save(activeEmployee);
				} else {
					activeEmployee = activeEmployeeList.get(0);
					dao.update(activeEmployee);
				}
				activeEmployee.setLoginTime(new Date());
				// 登录日志
				JSONArray logArray = new JSONArray();
				logArray.add("z_0559");
				this.getMediator().addLog(param.getString("userId"), "auto_1358", logArray.toJSONString());

				return OperResult.CreateResult(OperResult.Success, param.toJSONString());
			}
		}

		return OperResult.CreateResult(OperResult.Failed);
	}

	@Value("${aliyun.accessKeyId:LTAI5tBo19pmp4uiigomRc9x}")
	private String accessKeyId;

	@Value("${aliyun.accessKeySecret:nxNpeQjlUntUFts1k2TrF2Pe7QXLD5}")
	private String accessKeySecret;

	@Value("${aliyun.signName:OTSWeb}")
	private String signName;

	@Value("${aliyun.templateCode:SMS_465341094}")
	private String templateCode;

	public String sendVerifyCode(HttpServletRequest request) throws Exception {
		String phoneNumber = request.getParameter("phoneNumber");
		// 验证码自动生成
		// jdk1.7，并发安全，nextInt(n)方法产生[0, n-1)范围内的随机数，避免高位补0，第一位从1开始
		// 4位：[1000, 10000)范围内的随机数，6位：[100000, 1000000)范围内的随机数
		String code = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
		// 静态上下文调用非静态方法需要创建实例
		SendSmsUtil sendSmsUtil = new SendSmsUtil();
		sendSmsUtil.sendVerifyCode(phoneNumber, code, accessKeyId, accessKeySecret, signName, templateCode);
		redisStringUtil.set(phoneNumber, code, RedisUtilBase.ONEMINUTE);

		return code;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject inputVerifyCode(HttpServletRequest request) {
		String phoneNumber = request.getParameter("phoneNumber");
		String code = request.getParameter("code");
		JSONObject resultObj = new JSONObject();
		if (redisStringUtil.hasKey(phoneNumber) && redisStringUtil.get(phoneNumber).equals(code)) {
			
			if (!CommonHelper.hasDogAuth(redisStringUtil, true, new JSONObject())) {
				return OperResult.onlyCreateResult(OperResult.Failed, "dog_auth_failed");
			}
			
			String encryptNumber = SMUtil.smEncrypt(phoneNumber);
			// 根据手机号获取用户信息
			List<Employee> employeeList = dao.findByHQL(
					"from Employee as E where (E.deleted is null or E.deleted = 0) and E.class = Employee and (E.phone = \'" + phoneNumber + "\' or E.phone = \'" + encryptNumber + "\')",
					Employee.class);
			if (employeeList.isEmpty()) {
				// 没有用户
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0105"));
			} else {
				Employee employee = employeeList.get(0);
				resultObj.put("UserName", employee.getName());
				resultObj.put("_adminUser", employee.getIsAdminUser());
				resultObj.put("needMark", GlobalInfo.getDownLoadWatermark());
				resultObj.put("UserId", employee.getId());
				resultObj.put("_Quarters", employee.getQuarters() != null ? employee.getQuarters().getName() : "");
				resultObj.put("_Email", employee.getEmail() != null ? employee.getEmail() : "");
				JSONArray rightAry = new JSONArray();
				HashSet<String> set = this.getMediator().getAllAuthorityByEmployeeId(employee.getId());
				for (String iter : set) {
					rightAry.add(iter);
				}
				resultObj.put("rights", rightAry);
				resultObj.put("userId", employee.getId());
				resultObj.put("ucode", employee.getCode() != null ? employee.getCode() : "");
				resultObj.put("token", TokenUtil.getToken(employee.getId()));
				resultObj.put("_Department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
				redisStringUtil.set(resultObj.getString("token"), resultObj.toJSONString(), RedisUtilBase.ONEDAY);
				GlobalInfo.updateThreadLocal(resultObj);

				Session session = dao.getSession();
				// 在线人员
				ActiveEmployee activeEmployee;
				List<ActiveEmployee> activeEmployeeList = dao.findByHQL(session, "from ActiveEmployee where employee.id = \'" + employee.getId() + "\'", ActiveEmployee.class);
				if (activeEmployeeList.isEmpty()) {
					activeEmployee = new ActiveEmployee();
					activeEmployee.setId(UUID.randomUUID().toString());
					activeEmployee.setEmployee(dao.findById(session, employee.getId(), Employee.class));
					dao.save(session, activeEmployee);
				} else {
					activeEmployee = activeEmployeeList.get(0);
					dao.update(session, activeEmployee);
				}
				activeEmployee.setLoginTime(new Date());
				// 登录日志
				JSONArray logArray = new JSONArray();
				logArray.add("z_0559");
				this.getMediator().addLog(session, employee.getId(), "auto_1358", logArray.toJSONString());
			}
			return resultObj;
		} else {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0106"));
		}

	}

	public JSONObject getGuideMainData(HttpServletRequest request) {
		
		YamlConfigBean yc=new YamlConfigBean();
		
		Map map=yc.getMap();
		
		JSONObject json=new JSONObject();
		
		json.putAll(map);
		
		return json;
	}
	public JSONObject getGuideNodeData(HttpServletRequest request) {
		
		String id=request.getParameter("id");
		//获取该id节点
		YamlConfigBean yc=new YamlConfigBean();
		
		JSONObject json=new JSONObject();
		
		yc.prefix(id);
		
		json.put(id, yc.getObj());
		
		return json;
	}

	public JSONObject appCheckVersion(HttpServletRequest request) {
		 
		String strLeftKey = RedisKeyFactory.createKey(RedisKeyFactory.CommonHelper, CommonHelper.class.getSimpleName() +"_appVersion");
		String version=redisStringUtil.get(strLeftKey);
		if(version == null || version.isEmpty()) {
			version=GlobalInfo.getAppVersion();
			redisStringUtil.set(strLeftKey,GlobalInfo.getAppVersion());
		}		
		return OperResult.onlyCreateResult(OperResult.Success,version);

	}
	
	public Integer querylogInner(HttpServletRequest request , List<JSONObject> olist){

		//		String str =  CommonHelper.createParamStr(request);

		//		JSONObject resultObj = JSONObject.parseObject( redisStringUtil.get(str, RedisUtilBase.ONEMINUTE*60,
		//				(dao)->{
		//					JSONObject dataObj = new JSONObject();

		int nTotalCount = 0;
		int nStartIndex =TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		List<String> oFitlerList = new ArrayList<String>();
		//		oFitlerList.add("E.employee !=null");

		if (StringUtils.isNotBlank(request.getParameter("type"))) {
			String type = request.getParameter("type");
			if(type.equals("1")) {//登录日志
				oFitlerList.add("(E.logDesc = '" + LangHelper.getMessage(request, "auto_1358") + "' or E.logDesc = 'auto_1358')");
			}else if(type.equals("0")) {//其他日志
				oFitlerList.add("(E.logDesc != '" + LangHelper.getMessage(request, "auto_1358") + "' and E.logDesc != 'auto_1358')");
			}			
		}

		if (request.getParameter("content") != null && !request.getParameter("content").toString().isEmpty()) {
			oFitlerList.add("E.logDesc like \'%" + request.getParameter("content") + "%\'");
		}
		if (request.getParameter("ip") != null && !request.getParameter("ip").toString().isEmpty()) {
			oFitlerList.add("E.ipAddress like \'%" + request.getParameter("ip") + "%\'");
		}
		if (request.getParameter("employeeids") != null && !request.getParameter("employeeids").toString().isEmpty()) {
			String ids=request.getParameter("employeeids");
			JSONArray ars=JSONArray.parseArray(ids);
			List<List<Object>> lids=CommonHelper.sliceList(ars); 
			String strtemp = "";
			for (List<Object> listObj : lids) {
				if(strtemp.isEmpty()) {
					strtemp+="E.employee.id in (" + StringUtils.join(listObj,",").replaceAll("\\b", "'") + ") ";
				}else {
					strtemp+=" or E.employee.id in (" + StringUtils.join(listObj,",").replaceAll("\\b", "'") + ") ";
				}
			}
			oFitlerList.add(strtemp);
		}
		if (request.getParameter("startTime") != null && !request.getParameter("startTime").toString().isEmpty()) {
			oFitlerList.add("E.createtime >= \'" + request.getParameter("startTime") + "\'");
		}
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").toString().isEmpty()) {
			//默认为当前时间的0点0分0秒现在设置实现第二天的零点零分
			SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd");
			java.util.Date date;
			try {
				date = sdf.parse(request.getParameter("endTime").toString());
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(date);
				calendar.add(Calendar.DAY_OF_MONTH, 1);//时间添加一天的时间
				oFitlerList.add("E.createtime < \'" +sdf.format(calendar.getTime()) + "\'");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		String strOrder = "";
		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("createtime"))
		{
			strOrder = " order by E.createtime   " + request.getParameter("sord");
		}
		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("logDesc"))
		{
			strOrder = " order by E.logDesc   " + request.getParameter("sord");
		}

		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("code"))
		{
			strOrder = " order by E.employee.code   " + request.getParameter("sord");
		}
		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("ip"))
		{
			strOrder = " order by E.ipAddress   " + request.getParameter("sord");
		}
		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("createtime"))
		{
			strOrder = " order by E.createtime   " + request.getParameter("sord");
		}

		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("name"))
		{
			strOrder = " order by E.employee.name   " + request.getParameter("sord");
		}
		if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("username"))
		{
			strOrder = " order by E.employee.name   " + request.getParameter("sord");
		}




		List<LogItem> list = dao.findByHQL("from LogItem as E " +  TableHelper.buildfilter(oFitlerList, true) + strOrder , LogItem.class,nStartIndex,nRowsCount);

		nTotalCount = Integer.valueOf(	dao.findCountByHQL("select count(*) from LogItem as E " +  TableHelper.buildfilter(oFitlerList, true)  ).toString());


		//排序
		/*	Comparator<LogItem> qComparator=null;

					if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("code"))
					{
						qComparator=new Comparator<LogItem>() {
							@Override
							public int compare(LogItem o1, LogItem o2) {
								// TODO Auto-generated method stub
								if(o1.getEmployee() == null || o2.getEmployee() == null) {
									return o1.getEmployee() == null && o2.getEmployee() == null ? 0 : ( o1.getEmployee() == null  ? -1 : 1);
								}else {
									return o1.getEmployee().getCode().compareTo(o2.getEmployee().getCode());
								}
							}
						};
					}

					if(request.getParameter("sidx") != null && request.getParameter("sidx").equals("name"))
					{
						qComparator=new Comparator<LogItem>() {
							@Override
							public int compare(LogItem o1, LogItem o2) {
								// TODO Auto-generated method stub
								if(o1.getEmployee() == null || o2.getEmployee() == null) {
									return o1.getEmployee() == null && o2.getEmployee() == null ? 0 : ( o1.getEmployee() == null  ? -1 : 1);
								}else {
									return o1.getEmployee().getName().compareTo(o2.getEmployee().getName());
								}
							}
						};
					}

					String sortType=request.getParameter("sord");
					if(qComparator != null){
						if(sortType.equals("desc")) {

							qComparator=qComparator.reversed();//降序
						}

						list.sort(qComparator);// 按照标题升序
					}*/


		JSONArray dataArr = new JSONArray();
		for (int i=0 ;i< list.size() ;i++) {
			LogItem item = list.get(i);
			dataArr.add(item.toJSONString());
		}				

		//					dataObj.put("data", dataArr);
		//					dataObj.put("nTotalCount", nTotalCount);
		//					resultObj =  dataObj.toJSONString();
		//				}));

		//				int nTotalCount = resultObj.getInteger("nTotalCount");
		//				JSONArray dataArr = resultObj.getJSONArray("data");
		for(int j = 0; j < dataArr.size(); j++) {
			JSONObject objList = new LogItem().getJSONFromStr(dataArr.getString(j));
			olist.add(objList);
		}	
		return nTotalCount;
	}

	
	/**导出日志记录表
	 * @param request
	 * @return
	 * @throws Exception 
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportLogRecordsForm(HttpServletRequest request) throws Exception{

		List<JSONObject> oItemList = new ArrayList<JSONObject>(); 
		querylogInner(request,oItemList);

		List<List<Object>> list = new ArrayList<List<Object>>();

		for (int i = 0;  i <oItemList.size(); ++i) {	
			JSONObject iter=oItemList.get(i);
			
			List<Object> olist=new ArrayList<Object>();
			olist.add(iter.get("eUserName"));
			olist.add(iter.get("ename"));
			olist.add(iter.get("eCode"));
			olist.add(iter.get("logDesc"));
			olist.add(iter.get("createtime"));
			olist.add(iter.get("ipAddress"));
			olist.add(iter.get("jsonDataStr"));
		
			list.add(olist);
		}

		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/mainFrame/template/logRecords_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "logRecords_model.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;

	}

}
