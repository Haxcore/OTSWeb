package com.supcon.commonResource;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class GlobalInfo {

	private static ThreadLocal<JSONObject> threadLocal = new ThreadLocal<JSONObject>()
	{
		@Override
		protected JSONObject initialValue()
		{
			return new JSONObject();
		}
	};
	
	private static String updateCmdPath;//@value无法为静态变量
	private static String coursewareRepositoryPath;//@value无法为静态变量
	private static String importEmployeesFilePath;//@value无法为静态变量
	private static String exportEmployeesFilePath;
	private static String employeesHeadportraitPath;
	private static String uploadCefFilePath;//证书文件上传路径
	private static String uploadCefFilePathTEMP;//证书文件临时上传路径
	private static String uploadTrainHeadPathTEMP;//课程、班级、问卷、考试图像文件临时上传路径
	private static String uploadTrainHeadPath;//课程、班级、问卷、考试图像文件上传路径
	private static String uploadPath;
	
	private static String resourceUrl;
	
	private static boolean publicNet;
	
	private static String remoteUrl;
	
	private static String appID;
	
	private static String mobileUrl;
		
	private static String latestAppVersion;
	
	private static String IOSUpdateAndress;
	
	private static String AndroidUpdateAndress;
	
	private static int officeConvertPort;

	private static Map<String,Integer> offlineConfiguration;
	
	private static JSONObject courseEvaluateConfiguration;
	
	private static JSONObject trainClassEvaluateConfiguration;
	
	private static String webChatxmppServer;
	
	private static String xmppServeerAddress;
	
	private static  JSONObject openFireInverseServer;
	
	private static boolean activeOpenFireServer;
	
	private static String companyLogo;
	
	private static String appVersion;
	
	private static String  cloudOTSServerIP;
	
	private static boolean downLoadWatermark;
	
	private static boolean isDelVideoHistoryVersion;
	
	private static String dykSynOTSTrainAddress;
	
	private static String  hsgySynQuestionsAddress;
	
	private static String otsTeacherCode;
	
	private static String menuStatus;
	
	private static String menuIDs;
	
	private static boolean openNginxJumpServer;
	
	//是否开启海南现场过滤器
	private static boolean openSinopecFilter;
	
	//默认展示的菜单
	private static String defaultMenuIDs;
	
	//saas服务地址前缀
	private static String saasServivePre;
	
	//saas服务跳转到web的地址
	private static String saasRedirectUri;
	
	//web服务器地址与跳转服务器地址的对应关系
	private static JSONObject webMappingJump;
	
	//saas权限编码与云培训编码的对应关系
	private static JSONObject saasOTSCloudCodeMaps;
	
	//saas权限角色组根节点编码
	private static String saasRootRoleCode;
	
	//登录失败的最大次数
	private static Integer maxLogFailCount;
	
	//登录失败锁定时长（分钟为单位）
	private static Double logFailLockPeriod;
	
	//是否检测密码复杂度
	private static boolean checkLoginPWD;

	// 注册入口是否开放
	private static boolean showRegister;
	
	//海南炼化管理员UID
	private static String sinopecAdminUIDs;
	
	//单用户最大会话并发量
	private static Integer maxSingleSession;

	// 数据中心——学习排行的权重配置
	private static JSONObject learningRankWeight;
	
	private static int cloudStudentServerPort;
	
	//虚拟机心跳托盘服务的端口号
	private static int cloudHeartServerPort;

	// 积分点券兑换比率
	private static Double creditPointRate;
	
	//PK答题房间学员个数
	private static Integer matchPracticeMemberCount;
	
	//PK答题答对题目数量
	private static Integer matchPracticeCorrentCount;

	// 是否需要狗授权
	private static boolean needDogAuth;
	
	// 是否需要狗授权编码
	private static int dogAuthCode;
	
	//狗授权检测前缀地址
	private static String dogServerCheckPreUrl;
	
	//密码最短字符长度
	private static Integer loginRegstrMinLength;
	
	//密码最长字符长度
	private static Integer loginRegstrMaxLength;
	
	//默认语言项
	private static String languageType;
	
	// 注册入口是否开放
	private static boolean SAMEORIGIN;
	
	// 是否伯努利定制版本
	private static boolean isBblStation;

	// 超级管理员名称
	private static String adminName;

	// 大模型Minio文件服务地址
	private static String supMinioAddr;

	// 算法服务器上传文件url
	private static String uploadFileUrl;

	// AI考试请求算法数据url
	private static String examPaperUrl;

	// 请求算法生成状态url
	private static String taskStatusUrl;
	
	// 九江石化项目操作导航websocket接口地址
	private static String JJOtsOpersAddreess;
	
	// 九江石化项目任务管理页面地址
	private static String JJOtsTaskMangerUrl;

	// 九江石化项目操作导航页面地址
	private static String JJOtsOpersGuardUrl;
	
	//OTS权限集合
	private static JSONObject checkOTSDogsCodeMaps;

	// 检测狗服务类型
	private static String dogType;
	

	// 九江石化同步主数据接口地址
	private static String JJSHOrgRestUrl;
	
	//是否学员端和管理端合并
	private static boolean useOneAuth;	
	
	//现场类型,用于判断是哪个现场
	private static String stationDesc;
	
	//中天合创现场易思云平台交互信息
	private static JSONObject YSYBaseConfig;
	
	//AI个人考试默认配置
	private static JSONObject tptAIConfig;
	
	// 算法服务器地址ai_server_ip
	private static String ai_server_ip;
	
	//stuff-exam地址
	private static String stuffExamUrl;
	
	//是否开启ai功能
	private static boolean ai_open;

	// 云培训是否开启预约功能
	private static boolean openReserve;

	// 是否需要TPT
	private static boolean isTPT;

	// OTS单点登录AccessKey
	private static String tptAccessKey;

	// OTS单点登录SecretKey
	private static String tptSecretKey;

	// TPT地址
	private static String tptUrl;
		
	public static String getXmppServeerAddress() {
		return xmppServeerAddress;
	}
	@Value("${xmppServeerAddress:''}")
	public void setXmppServeerAddress(String xmppServeerAddress) {
		GlobalInfo.xmppServeerAddress = xmppServeerAddress;
	}
	private static String certAddress;
	
	public static String getCertAddress() {
		return certAddress;
	}
	@Value("${certAddress:'http://192.168.90.212:8080/msService/public/Qualify/staffCertificate/certStaff/getStaffCertiMsg'}")
	public void setCertAddress(String certAddress) {
		GlobalInfo.certAddress = certAddress;
	}
	private static String certFileAddress;
	
	public static String getCertFileAddress() {
		return certFileAddress;
	}
	@Value("${certFileAddress:'http://192.168.90.212:8080/msService/public/Qualify/staffCertificate/certStaff/getFile'}")
	public void setCertFileAddress(String certFileAddress) {
		GlobalInfo.certFileAddress = certFileAddress;
	}
	public static Map<String, Integer> getOfflineConfiguration() {
		return offlineConfiguration;
	}
	@Value("#{${offlineMaps:null}}")
	public void setOfflineConfiguration(Map<String, Integer> offlineConfiguration) {
		GlobalInfo.offlineConfiguration = offlineConfiguration;
	}
	
	public static JSONObject getCourseEvaluateConfiguration() {
		return courseEvaluateConfiguration;
	}
	@Value("#{${courseEvaluateMaps:null}}")
	public void setCourseEvaluateConfiguration(JSONObject courseEvaluateConfiguration) {
		GlobalInfo.courseEvaluateConfiguration = courseEvaluateConfiguration;
	}
	
	public static JSONObject getTrainClassEvaluateConfiguration() {
		return trainClassEvaluateConfiguration;
	}
	@Value("#{${classEvaluateMaps:null}}")
	public void setTrainClassEvaluateConfiguration(JSONObject trainClassEvaluateConfiguration) {
		GlobalInfo.trainClassEvaluateConfiguration = trainClassEvaluateConfiguration;
	}
	
	public int getOfficeConvertPort() {
		return officeConvertPort;
	}
	@Value("${officeConvertPort:8100}")
	public void setOfficeConvertPort(int officeConvertPort) {
		GlobalInfo.officeConvertPort = officeConvertPort;
	}
	public static String getMobileUrl() {
		return mobileUrl;
	}
	 
	@Value("${appId}")
	public void setAppID(String appId) {
		appID = appId;
	}
	 
	@Value("${mobileUrl:''}")
	public void setMobileUrl(String mobileUrl) {
		GlobalInfo.mobileUrl = mobileUrl;
	}
	public static String getUpdateCmdPath() {
		return updateCmdPath;
	}
	public static String getRemoteUrl() {
		return remoteUrl;
	}
	@Value("${remoteUrl:''}")
	public void setRemoteUrl(String remoteUrl) {
		GlobalInfo.remoteUrl = remoteUrl;
	}
	public static boolean getPublicNet() {
		return publicNet;
	}
	@Value("${publicNet}")
	public void setPublicNet(boolean publicNet) {
		GlobalInfo.publicNet = publicNet;
	}
	public static String getUploadPath() {
		return uploadPath;
	}
	@Value("${localPath}") 
	public void setUploadPath(String uploadPath) {
		GlobalInfo.uploadPath = uploadPath;
	}
	
	
	@Value("${resourceUrl}")
	public void setResourceUrl(String resourceUrl) {
		GlobalInfo.resourceUrl = resourceUrl;
	}
	public static String getResourceUrl() {
		return resourceUrl;
	}
	
	public static String getUploadTrainHeadPath(HttpServletRequest request) {
		return request.getServletContext().getRealPath(GlobalInfo.getUploadTrainHeadPath());
	}
	
	public static String getUploadTrainHeadPath() {
		return uploadTrainHeadPath;
	}
	
	@Value("${CoursewareRepositoryPath}")
	public  void setUploadTrainHeadPath(String coursewareRepositoryPath) {
		GlobalInfo.uploadTrainHeadPath = coursewareRepositoryPath+File.separator+FileDirectory_Enum.uploadTrainHeadPath.toString();
	}
	
	@Value("${UpdateCmdPath}")
	public  void setUpdateCmdPath(String updateCmdPath) {
		GlobalInfo.updateCmdPath = updateCmdPath;
	}
	
	public static String getUploadTrainHeadPathTEMP(HttpServletRequest request) {
		return request.getServletContext().getRealPath(GlobalInfo.getUploadTrainHeadPathTEMP());
	}
	
	public static String getUploadTrainHeadPathTEMP() {
		return uploadTrainHeadPathTEMP;
	}
	
	@Value("${CoursewareRepositoryPath}")
	public  void setUploadTrainHeadPathTEMP(String coursewareRepositoryPath) {
		GlobalInfo.uploadTrainHeadPathTEMP = coursewareRepositoryPath+File.separator+FileDirectory_Enum.uploadTrainHeadPathTEMP.toString();
	}
	
	public static String getUploadCefFilePathTEMP(HttpServletRequest request) {
		return request.getServletContext().getRealPath(GlobalInfo.getUploadCefFilePathTEMP());
	}
	
	public static String getUploadCefFilePathTEMP() {
		return uploadCefFilePathTEMP;
	}
	
	@Value("${CoursewareRepositoryPath}")
	public  void setUploadCefFilePathTEMP(String coursewareRepositoryPath) {
		GlobalInfo.uploadCefFilePathTEMP = coursewareRepositoryPath+File.separator+FileDirectory_Enum.uploadCefFilePathTemp.toString();
	}
	
	public static String getUploadCefFilePath(HttpServletRequest request) {
		return request.getServletContext().getRealPath(GlobalInfo.getUploadCefFilePath());
	}

	public static String getUploadCefFilePath() {
		return uploadCefFilePath;
	}
	@Value("${CoursewareRepositoryPath}")
	public void setUploadCefFilePath(String coursewareRepositoryPath) {
		GlobalInfo.uploadCefFilePath = coursewareRepositoryPath+File.separator+FileDirectory_Enum.uploadCefFilePath.toString();
	}
	
	
	public static String getEmployeesHeadportraitPath(HttpServletRequest request)
	{
		//获取webRoot的真实路径 GlobalInfo.getEmployeesHeadportraitPath()定义为webRoot中文件夹名称
		return request.getServletContext().getRealPath(GlobalInfo.getEmployeesHeadportraitPath());
	}
	
	public static String getEmployeesHeadportraitPath() {
		return employeesHeadportraitPath;
	}
	@Value("${CoursewareRepositoryPath}")
	public  void setEmployeesHeadportraitPath(String coursewareRepositoryPath) {
		GlobalInfo.employeesHeadportraitPath = coursewareRepositoryPath+File.separator+FileDirectory_Enum.employeesHeadportraitPath.toString();
	}

	public static String getExportEmployeesFilePath() {
		return exportEmployeesFilePath;
	}
	
	@Value("${CoursewareRepositoryPath}")
	public void setExportEmployeesFilePath(String coursewareRepositoryPath) {
		GlobalInfo.exportEmployeesFilePath = coursewareRepositoryPath+File.separator+FileDirectory_Enum.exportEmployeesFilePath.toString();
	}

	public static String getImportEmployeesFilePath() {
		return importEmployeesFilePath;
	}
	
	@Value("${CoursewareRepositoryPath}")
	public  void setImportEmployeesFilePath(String coursewareRepositoryPath) {
		GlobalInfo.importEmployeesFilePath = coursewareRepositoryPath+File.separator+FileDirectory_Enum.ImportEmployeesFilePath.toString();
	}

	public static String getCoursewareRepositoryPath() {
		return coursewareRepositoryPath;
	}
	
	
	@Value("${CoursewareRepositoryPath}")
	public void setCoursewareRepositoryPath(String coursewareRepositoryPath) {
		GlobalInfo.coursewareRepositoryPath = coursewareRepositoryPath;
	}
	public static HttpSession getSession()
	{
		return ((ServletRequestAttributes)RequestContextHolder.getRequestAttributes()).getRequest().getSession();
	}
	
	public static HttpServletRequest getRequest()
	{
		ServletRequestAttributes servletRequestAttributes = ((ServletRequestAttributes)RequestContextHolder.getRequestAttributes());
		
		if(servletRequestAttributes == null){
			Map<String, Object> requestMap=new HashMap<String, Object>();
 			return  (HttpServletRequest) new ParameterRequestWrapper(new CustomRequest(), requestMap).getRequest();
		}
		
		return  servletRequestAttributes.getRequest();
	}
	
	public static void setUserInfo(String ID)
	{
		 getSession().setAttribute("userInfo",ID);// oResultList.get(0).getId());;
	}
	public static String getUserName()
	{
		
		return threadLocal.get().getString("UserName");
		//return 	(String) getSession().getAttribute("userInfo" );// oResultList.get(0).getId());;
	}
	
	public static String getUserInfo()
	{
		
		return threadLocal.get().getString("userId");
		//return 	(String) getSession().getAttribute("userInfo" );// oResultList.get(0).getId());;
	}
	public static String getLocal()
	{
		return 	threadLocal.get().getString("local");
	}
 
	public static String getToken()
	{
		
		return threadLocal.get().getString("token");
		//return 	(String) getSession().getAttribute("userInfo" );// oResultList.get(0).getId());;
	}
	
	public static String getOTSWebDataPath(HttpServletRequest request)
	{
		//获取webRoot的真实路径 GlobalInfo.getCoursewareRepositoryPath()定义为webRoot中文件夹名称
		return request.getServletContext().getRealPath(GlobalInfo.getCoursewareRepositoryPath());
	}
	public static String getUploadPath(HttpServletRequest request)
	{
		return GlobalInfo.getCoursewareRepositoryPath();
	}
	public static void clearUserInfo()
	{
		
		
		setUserInfo("");
		//清除所有的session
	   /* Enumeration enumeration=getSession().getAttributeNames();
	    while(enumeration.hasMoreElements())
	    {
	    	getSession().removeAttribute(enumeration.nextElement().toString());
	    } 
	    getSession().invalidate();
	    */
	}
	public static void setAttribute(String key, String value) {
		// TODO Auto-generated method stub
		 getSession().setAttribute(key,value);
		
	}
	public static String getAppID() {
		return appID;
	}


 
	 
	
	public static String getLatestAppVersion() {
		return latestAppVersion;
	}
	@Value("${latestAppVersion:''}")
	public void setLatestAppVersion(String latestAppVersion) {
		GlobalInfo.latestAppVersion = latestAppVersion;
	}
	
	public static String getIOSUpdateAndress() {
		return IOSUpdateAndress;
	}
	@Value("${IOSUpdateAndress:''}")
	public void setIOSUpdateAndress(String IOSUpdateAndress) {
		GlobalInfo.IOSUpdateAndress = IOSUpdateAndress;
	}
	
	public static String getAndroidUpdateAndress() {
		return AndroidUpdateAndress;
	}
	@Value("${AndroidUpdateAndress:''}")
	public void setAndroidUpdateAndress(String AndroidUpdateAndress) {
		GlobalInfo.AndroidUpdateAndress = AndroidUpdateAndress;
	}
	
	
	
	public static String getWebChatxmppServer() {
		return webChatxmppServer;
	}
	
	@Value("${webChatxmppServer:''}")
	public void setWebChatxmppServer(String webChatxmppServer) {
		GlobalInfo.webChatxmppServer = webChatxmppServer;
	}
	
	
	public static JSONObject getOpenFireInverseServer() {
		return openFireInverseServer;
	}
	
	@Value("#{${openFireInverseServer:null}}")
	public void setOpenFireInverseServer(JSONObject openFireInverseServer) {
		GlobalInfo.openFireInverseServer = openFireInverseServer;
	}
	
	
	public  static String getLoginmodel() {
		return GlobalInfo.loginmodel;
	}
	@Value("${loginmodel:}")  // 空或者  1 用户只允许在一个地方登陆，一个终端只能登陆一个2  随意登录
	public void setLoginmodel(String loginmodel) {
		GlobalInfo.loginmodel = loginmodel;
	}

	private  static String loginmodel;

	public static boolean getActiveOpenFireServer() {
		return activeOpenFireServer;
	}
	@Value("#{${activeOpenFireServer:false}}")
	public void setActiveOpenFireServer(boolean activeOpenFireServer) {
		GlobalInfo.activeOpenFireServer = activeOpenFireServer;
	}
	
	public static String getCompanyLogo() {
		return companyLogo;
	}
	@Value("${companyLogo:SUPCON}")
	public void setCompanyLogo(String companyLogo) {
		GlobalInfo.companyLogo = companyLogo;
	}
	
	public static String getAppVersion() {
		return appVersion;
	}
	@Value("${appVersion:'1.1.1'}")
	public void setAppVersion(String appVersion) {
		GlobalInfo.appVersion = appVersion;
	}
	
	public static String getCloudOTSServerIP() {
		return cloudOTSServerIP;
	}
	@Value("${cloudOTSServerIP:127.0.0.1}")
	public void setCloudOTSServerIP(String cloudOTSServerIP) {
		GlobalInfo.cloudOTSServerIP = cloudOTSServerIP;
	}
	
	public static boolean getDownLoadWatermark() {
		return downLoadWatermark;
	}
	@Value("#{${downLoadWatermark:false}}")
	public void setDownLoadWatermark(boolean downLoadWatermark) {
		GlobalInfo.downLoadWatermark = downLoadWatermark;
	}
	
	public static boolean getIsDelVideoHistoryVersion() {
		return isDelVideoHistoryVersion;
	}
	@Value("#{${isDelVideoHistoryVersion:false}}")
	public void setIsDelVideoHistoryVersion(boolean isDelVideoHistoryVersion) {
		GlobalInfo.isDelVideoHistoryVersion = isDelVideoHistoryVersion;
	}
	
	public static String getDykSynOTSTrainAddress() {
		return dykSynOTSTrainAddress;
	}
	@Value("${dykSynOTSTrainAddress:''}")
	public void setDykSynOTSTrainAddress(String dykSynOTSTrainAddress) {
		GlobalInfo.dykSynOTSTrainAddress = dykSynOTSTrainAddress;
	}
	
	public static String getHsgySynQuestionsAddress() {
		return hsgySynQuestionsAddress;
	}
	@Value("${hsgySynQuestionsAddress:''}")
	public void setHsgySynQuestionsAddress(String hsgySynQuestionsAddress) {
		GlobalInfo.hsgySynQuestionsAddress = hsgySynQuestionsAddress;
	}
	
	public static String getOtsTeacherCode() {
		return otsTeacherCode;
	}
	@Value("${otsTeacherCode:''}")
	public void setOtsTeacherCode(String otsTeacherCode) {
		GlobalInfo.otsTeacherCode = otsTeacherCode;
	}
	
	/*
	 * 0: 大金
	 * 1: 建德;
	 * 
	 * */
	public static int getMenuStatus() {
		return  menuStatus != null && menuStatus.equals("JD") ? 1 : 0;// 
	}
	@Value("${menuStatus:'DJ'}")
	public void setMenuStatus(String menuStatus) {
		GlobalInfo.menuStatus = menuStatus;
	}
	
	public static Set<String> getMenuIDs() {
		Set<String> showMenuIDSet =new HashSet<String>();
		if(menuIDs != null) {
 			String[] menuIDsArray = menuIDs.split(";");
			for (String menuid : menuIDsArray) {
				if (menuid != null && !menuid.trim().equals("")) {
					showMenuIDSet.add(menuid);
				}
			}
		}
		return showMenuIDSet;
	}
	@Value("${menuIDs:''}")
	public void setMenuIDs(String menuIDs) {
		GlobalInfo.menuIDs = menuIDs;
	}
	
	public static boolean getOpenNginxJumpServer() {
		return openNginxJumpServer;
	}
	@Value("#{${openNginxJumpServer:false}}")
	public void setOpenNginxJumpServer(boolean openNginxJumpServer) {
		GlobalInfo.openNginxJumpServer = openNginxJumpServer;
	}
	
	public static boolean getOpenSinopecFilter() {
		return openSinopecFilter;
	}
	@Value("#{${openSinopecFilter:false}}")
	public void setOpenSinopecFilter(boolean openSinopecFilter) {
		GlobalInfo.openSinopecFilter = openSinopecFilter;
	}
	
	public static Set<String> getDefaultMenuIDs() {
		Set<String> showMenuIDSet =new HashSet<String>();
		if(defaultMenuIDs != null) {
 			String[] menuIDsArray = defaultMenuIDs.split(";");
			for (String menuid : menuIDsArray) {
				if (menuid != null && !menuid.trim().equals("")) {
					showMenuIDSet.add(menuid);
				}
			}
		}
		return showMenuIDSet;
	}
	@Value("${defaultMenuIDs:''}")
	public void setDefaultMenuIDs(String defaultMenuIDs) {
		GlobalInfo.defaultMenuIDs = defaultMenuIDs;
	}
	
	public static String getSaasServivePre() {
		return  saasServivePre; 
	}
	@Value("${saasServivePre:}")
	public void setSaasServivePre(String saasServivePre) {
		GlobalInfo.saasServivePre = saasServivePre;
	}
	
	public static String getSaasRedirectUri() {
		return  saasRedirectUri; 
	}
	@Value("${saasRedirectUri:''}")
	public void setSaasRedirectUri(String saasRedirectUri) {
		GlobalInfo.saasRedirectUri = saasRedirectUri;
	}
	
	public static JSONObject getWebMappingJump() {
		return webMappingJump;
	}
 
	@Value("${webMappingJump:null}")
	public void setWebMappingJump(String webMappingJump) {
	    if (StringUtils.isBlank(webMappingJump) || webMappingJump.equals("{}") || webMappingJump.equals("null")) {
	        GlobalInfo.webMappingJump = null;
	    } else {
	        GlobalInfo.webMappingJump = JSON.parseObject(webMappingJump);
	    }
	}
	
	public static JSONObject getSaasOTSCloudCodeMaps() {
		return saasOTSCloudCodeMaps != null ? saasOTSCloudCodeMaps : new JSONObject();
	}
	
	@Value("${saasOTSCloudCodeMaps:null}")
	public void setSaasOTSCloudCodeMaps(String saasOTSCloudCodeMaps) {
	    if (StringUtils.isBlank(saasOTSCloudCodeMaps) || saasOTSCloudCodeMaps.equals("{}") || saasOTSCloudCodeMaps.equals("null")) {
	        GlobalInfo.saasOTSCloudCodeMaps = null;
	    } else {
	        GlobalInfo.saasOTSCloudCodeMaps = JSON.parseObject(saasOTSCloudCodeMaps);
	    }
	}
	
	public static String getSaasRootRoleCode() {
		return  saasRootRoleCode; 
	}
	@Value("${saasRootRoleCode:''}")
	public void setSaasRootRoleCode(String saasRootRoleCode) {
		GlobalInfo.saasRootRoleCode = saasRootRoleCode;
	}
	
	public static Integer getMaxLogFailCount() {
		return maxLogFailCount;
	}
	@Value("#{${maxLogFailCount:5}}")
	public void setMaxLogFailCount(Integer maxLogFailCount) {
		GlobalInfo.maxLogFailCount = maxLogFailCount;
	}
	
	public static Double getLogFailLockPeriod() {
		return logFailLockPeriod;
	}
	@Value("#{${logFailLockPeriod:10}}")
	public void setLogFailLockPeriod(Double logFailLockPeriod) {
		GlobalInfo.logFailLockPeriod = logFailLockPeriod;
	}
	
	public static boolean getCheckLoginPWD() {
		return checkLoginPWD;
	}
	@Value("#{${checkLoginPWD:false}}")
	public void setCheckLoginPWD(boolean checkLoginPWD) {
		GlobalInfo.checkLoginPWD = checkLoginPWD;
	}

	public static boolean isShowRegister() {
		return showRegister;
	}

	@Value("#{${showRegister:false}}")
	public void setShowRegister(boolean showRegister) {
		GlobalInfo.showRegister = showRegister;
	}

	//获取云培训应用的集合
	public static Set<String> getSaasApplicationSet(){
		JSONObject map =getSaasOTSCloudCodeMaps();
		if( map == null || map.isEmpty()){
			return null;
		}
		return map.keySet();
	}
	
	public static Set<String> getSinopecAdminUIDs() {
		Set<String> showMenuIDSet =new HashSet<String>();
		if(sinopecAdminUIDs != null) {
 			String[] menuIDsArray = sinopecAdminUIDs.split(";");
			for (String menuid : menuIDsArray) {
				if (menuid != null && !menuid.trim().equals("")) {
					showMenuIDSet.add(menuid);
				}
			}
		}
		return showMenuIDSet;
	}
	@Value("${sinopecAdminUIDs:''}")
	public void setSinopecAdminUIDs(String sinopecAdminUIDs) {
		GlobalInfo.sinopecAdminUIDs = sinopecAdminUIDs;
	}
	
	public static Integer getMaxSingleSession() {
		return maxSingleSession;
	}
	@Value("#{${maxSingleSession:50}}")
	public void setMaxSingleSession(Integer maxSingleSession) {
		GlobalInfo.maxSingleSession = maxSingleSession;
	}

	public static JSONObject getLearningRankWeight() {
		return learningRankWeight != null ? learningRankWeight : new JSONObject();
	}

	@Value("${learningRankWeight:{'score':0.7,'useTime':0.3}}")
	public void setLearningRankWeight(String learningRankWeight) {
		if (StringUtils.isBlank(learningRankWeight) || learningRankWeight.equals("{}") || learningRankWeight.equals("null")) {
			GlobalInfo.learningRankWeight = null;
		} else {
			GlobalInfo.learningRankWeight = JSON.parseObject(learningRankWeight);
		}
	}
	
	public static int getCloudStudentServerPort() {
		return cloudStudentServerPort;
	}
	@Value("${cloudStudentServerPort:12880}")
	public void setCloudStudentServerPort(int cloudStudentServerPort) {
		GlobalInfo.cloudStudentServerPort = cloudStudentServerPort;
	}
	
	public static int getCloudHeartServerPort() {
		return cloudHeartServerPort;
	}
	@Value("${cloudHeartServerPort:12890}")
	public void setCloudHeartServerPort(int cloudHeartServerPort) {
		GlobalInfo.cloudHeartServerPort = cloudHeartServerPort;
	}

	public static Double getCreditPointRate() {
		return creditPointRate;
	}
	@Value("#{${creditPointRate:1}}")
	public void setCreditPointRate(Double creditPointRate) {
		GlobalInfo.creditPointRate = creditPointRate;
	}

	public static Integer getMatchPracticeMemberCount() {
		return matchPracticeMemberCount;
	}
	@Value("#{${matchPracticeMemberCount:4}}")
	public void setMatchPracticeMemberCount(Integer matchPracticeMemberCount) {
		GlobalInfo.matchPracticeMemberCount = matchPracticeMemberCount;
	}
	
	public static Integer getMatchPracticeCorrentCount() {
		return matchPracticeCorrentCount;
	}
	@Value("#{${matchPracticeCorrentCount:5}}")
	public void setMatchPracticeCorrentCount(Integer matchPracticeCorrentCount) {
		GlobalInfo.matchPracticeCorrentCount = matchPracticeCorrentCount;
	}

	public static boolean isNeedDogAuth() {
		return needDogAuth;
	}

	@Value("#{${needDogAuth:false}}")
	public void setNeedDogAuth(boolean needDogAuth) {
		GlobalInfo.needDogAuth = needDogAuth;
	}
	
	public static int getDogAuthCode() {
		return dogAuthCode;
	}
	@Value("${dogAuthCode:23}")
	public void setDogAuthCode(int dogAuthCode) {
		GlobalInfo.dogAuthCode = dogAuthCode;
	}
	
	//直接Set会导致原先的存储的JSONObject值丢失，应该先获取原先的值，再根据传入的参数更新部分值
	public static void updateThreadLocal(JSONObject param){
		if(param == null ||  param.isEmpty()){
			return;
		}
		JSONObject sourceObj = threadLocal.get();
		sourceObj.putAll(param);
		threadLocal.set(sourceObj);
	}

	public static void clearThreadLocal(JSONObject param){
		threadLocal.set(new JSONObject());
	}
	
	public static Object getThreadLocalValue(String key){
		JSONObject ret = threadLocal.get();
		if(ret == null){
			return null;
		}
		return ret.get(key);
	}
	
	public static String getDogServerCheckPreUrl() {
		return dogServerCheckPreUrl;
	}
	@Value("${dogServerCheckPreUrl:http://127.0.0.1:12890}")
	public void setDogServerCheckPreUrl(String dogServerCheckPreUrl) {
		GlobalInfo.dogServerCheckPreUrl = dogServerCheckPreUrl;
	}
	
	public static Integer getLoginRegstrMinLength() {
		return loginRegstrMinLength;
	}
	
	@Value("${loginRegstrMinLength:6}")
	public void setLoginRegstrMinLength(Integer loginRegstrMinLength) {
		GlobalInfo.loginRegstrMinLength = loginRegstrMinLength;
	}
	
	public static Integer getLoginRegstrMaxLength() {
		return loginRegstrMaxLength;
	}
	
	@Value("${loginRegstrMaxLength:20}")
	public void setLoginRegstrMaxLength(Integer loginRegstrMaxLength) {
		GlobalInfo.loginRegstrMaxLength = loginRegstrMaxLength;
	}	
 
	public static String getLanguageType() {
		return languageType;
	}
	@Value("${languageType:CN}")
	public void setLanguageType(String languageType) {
		GlobalInfo.languageType = languageType;
	}
	
	public static boolean getSAMEORIGIN() {
		return SAMEORIGIN;
	}

	@Value("#{${SAMEORIGIN:true}}")
	public void setSAMEORIGIN(boolean SAMEORIGIN) {
		GlobalInfo.SAMEORIGIN = SAMEORIGIN;
	}
	
	public static boolean getIsBblStation() {
		return GlobalInfo.isBblStation;
	}

	@Value("#{${isBblStation:false}}")
	public void setIsBblStation(boolean isBblStation) {
		GlobalInfo.isBblStation = isBblStation;
	}

	public static String getAdminName() {
		return GlobalInfo.adminName;
	}

	@Value("${adminName:admin}")
	public void setAdminName(String adminName) {
		GlobalInfo.adminName = adminName;
	}

	public static String getSupMinioAddr() {
		return supMinioAddr;
	}

	@Value("${supMinioAddr:system-file-obp-dev.supcon5t.com}")
	public void setSupMinioAddr(String supMinioAddr) {
		GlobalInfo.supMinioAddr = supMinioAddr;
	}

	public static String getUploadFileUrl() {
		return   StringUtils.isEmpty(GlobalInfo.uploadFileUrl) ?  
				( StringUtils.isEmpty(GlobalInfo.ai_server_ip) ? null : ("http://"+ai_server_ip+"/api/exam/upload_files")) : GlobalInfo.uploadFileUrl;
	}

	@Value("${uploadFileUrl:#{null}}")
	public void setUploadFileUrl(String uploadFileUrl) {
		GlobalInfo.uploadFileUrl = uploadFileUrl;
	}

	public static String getExamPaperUrl() {
		return   StringUtils.isEmpty(GlobalInfo.examPaperUrl) ?  
				( StringUtils.isEmpty(GlobalInfo.ai_server_ip) ? null : ("http://"+ai_server_ip+"/api/exam/get_exam_paper")) : GlobalInfo.examPaperUrl;
	}

	@Value("${examPaperUrl:#{null}}")
	public void setExamPaperUrl(String examPaperUrl) {
		GlobalInfo.examPaperUrl = examPaperUrl;
	}

	public static String getTaskStatusUrl() {
		return   StringUtils.isEmpty(GlobalInfo.taskStatusUrl) ?  
				( StringUtils.isEmpty(GlobalInfo.ai_server_ip) ? null : ("http://"+ai_server_ip+"/api/exam/get_task_status")) : GlobalInfo.taskStatusUrl;
 	}

	@Value("${taskStatusUrl:#{null}}")
	public void setTaskStatusUrl(String taskStatusUrl) {
		GlobalInfo.taskStatusUrl = taskStatusUrl;
	}
	
	public static String getJJOtsOpersAddreess() {
		return JJOtsOpersAddreess;
	}

	@Value("${JJOtsOpersAddreess:ws://127.0.0.1:8028/api/websocket}")
	public void setJJOtsOpersAddreess(String JJOtsOpersAddreess) {
		GlobalInfo.JJOtsOpersAddreess = JJOtsOpersAddreess;
	}
	
 	
	public static String getJJOtsTaskMangerUrl() {
		return JJOtsTaskMangerUrl;
	}
 

	@Value("${JJOtsTaskMangerUrl:http://127.0.0.1:8860/#/?type=mission}")
	public void setJJOtsTaskMangerUrl(String JJOtsTaskMangerUrl) {
		GlobalInfo.JJOtsTaskMangerUrl = JJOtsTaskMangerUrl;
	}

	public static String getJJOtsOpersGuardUrl() {
		return JJOtsOpersGuardUrl;
	}
	
	@Value("${JJOtsOpersGuardUrl:http://127.0.0.1:8860/#/?type=oper}")
	public void setJJOtsOpersGuardUrl(String JJOtsOpersGuardUrl) {
		GlobalInfo.JJOtsOpersGuardUrl = JJOtsOpersGuardUrl;
	}
	
	public static JSONObject getCheckOTSDogsCodeMaps() {
		return checkOTSDogsCodeMaps != null ? checkOTSDogsCodeMaps : new JSONObject();
	}
	
	@Value("#{${checkOTSDogsCodeMaps:null}}")
	public void setCheckOTSDogsCodeMaps(JSONObject checkOTSDogsCodeMaps) {
		GlobalInfo.checkOTSDogsCodeMaps = checkOTSDogsCodeMaps;
    }

	 
	public static String getJJSHOrgRestUrl() {
		return JJSHOrgRestUrl;
	}
	
	@Value("${JJSHOrgRestUrl:}")
	public void setJJSHOrgRestUrl(String JJSHOrgRestUrl) {
		GlobalInfo.JJSHOrgRestUrl = JJSHOrgRestUrl;
	}
	
	public static boolean getUseOneAuth() {
		return useOneAuth;
	}
	
	@Value("${useOneAuth:false}")
	public void setUseOneAuth(boolean useOneAuth) {
		GlobalInfo.useOneAuth = useOneAuth;
	}
	
	public static String getStationDesc() {
		return stationDesc;
	}
	
	@Value("${stationDesc:null}")
	public void setStationDesc(String stationDesc) {
		GlobalInfo.stationDesc = stationDesc;
	}
	
	public static JSONObject getYSYBaseConfig() {
		return YSYBaseConfig != null ? YSYBaseConfig : new JSONObject();
	}
	
	@Value("#{${YSYBaseConfig:null}}")
	public void setYSYBaseConfig(JSONObject YSYBaseConfig) {
		GlobalInfo.YSYBaseConfig = YSYBaseConfig;
    }
	
	public static String getValueFromYSYBaseConfig(String key) {
		return GlobalInfo.isBblStation  ? getYSYBaseConfig().getString(key) : null;
	}
	
	public static JSONObject getTptAIConfig() {
		if(tptAIConfig == null){
			JSONObject defaultConfig = new JSONObject();
			defaultConfig.put("passRate", 60);
			defaultConfig.put("selectQuestionValue", 5);
			defaultConfig.put("selectQuestionTime", 5);
			defaultConfig.put("judgeQuestionValue", 5);
			defaultConfig.put("judgeQuestionTime", 5);
			defaultConfig.put("blankQuestionValue", 5);
			defaultConfig.put("blankQuestionTime", 5);
			defaultConfig.put("subQuestionValue", 10);
			defaultConfig.put("subQuestionTime", 10);
			defaultConfig.put("fixTime", 50);//补考次数
			return defaultConfig;
		}else{
			return tptAIConfig;
		}
	}
	
	@Value("#{${tptAIConfig:null}}")
	public void setTptAIConfig(JSONObject tptAIConfig) {
		GlobalInfo.tptAIConfig = tptAIConfig;
    }
	
	public static String getValueFromTptAIConfig(String key) {
		return  getTptAIConfig().getString(key) ;
	}
		
	@Value("${ai_server_ip:#{null}}")
	public void setAi_server_ip(String ai_server_ip) {
		GlobalInfo.ai_server_ip = ai_server_ip;
	}
	
	public static String getAi_server_ip() {
		return ai_server_ip;
	}
	
	public static String getStuffExamUrl() {
		return stuffExamUrl;
	}
	
	@Value("${stuffExamUrl:http://stuff-exam.ots:8080/otsApi}")
	public void setStuffExamUrl(String stuffExamUrl) {
		GlobalInfo.stuffExamUrl = stuffExamUrl;
	}
	
	
	public static boolean getAi_open() {
		return ai_open;
	}
	
	@Value("${ai_open:false}")
	public void setAi_open(boolean ai_open) {
		GlobalInfo.ai_open = ai_open;
	}

	public static String getDogType() {
		return dogType;
	}

	@Value("${dogType:''}")
	public void setDogType(String dogType) {
		GlobalInfo.dogType = dogType;
	}

	public static boolean isOpenReserve() {
		return openReserve;
	}

	@Value("${openReserve:false}")
	public void setOpenReserve(boolean openReserve) {
		GlobalInfo.openReserve = openReserve;
	}

	public static boolean getIsTPT() {
		return isTPT;
	}

	@Value("${isTPT:false}")
	public void setIsTPT(boolean isTPT) {
		GlobalInfo.isTPT = isTPT;
	}

	public static String getTptAccessKey() {
		return tptAccessKey;
	}

	@Value("${tptAccessKey:ots}")
	public void setTptAccessKey(String tptAccessKey) {
		GlobalInfo.tptAccessKey = tptAccessKey;
	}

	public static String getTptSecretKey() {
		return tptSecretKey;
	}

	@Value("${tptSecretKey:''}")
	public void setTptSecretKey(String tptSecretKey) {
		GlobalInfo.tptSecretKey = tptSecretKey;
	}

	public static String getTptUrl() {
		return tptUrl;
	}

	@Value("${tptUrl:''}")
	public void setTptUrl(String tptUrl) {
		GlobalInfo.tptUrl = tptUrl;
	}
}
