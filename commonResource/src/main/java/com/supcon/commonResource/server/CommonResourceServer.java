package com.supcon.commonResource.server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.agent.common.ContextHolder;
import com.sinopec.siam.agent.common.SSOPrincipal;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommonCode;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.JobTask.mail.SendEmailJobTask;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.xml.XmlBeanFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.commons.CommonsMultipartResolver;
import org.springframework.web.servlet.LocaleResolver;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.stream.Collectors;
 
@Component
public class CommonResourceServer  implements IWebServer {
	
	@Autowired
	private MQSender mQSender;
	
	public MQSender getmQSender() {
		return mQSender;
	}
	public void setmQSender(MQSender mQSender) {
		this.mQSender = mQSender;
	}
	
	private final Logger logger = LogManager.getLogger(CommonResourceServer.class);
	public IMediator mediator;
	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator pMediator) {
		this.mediator = pMediator;
	}
	
	/**
	 * 获取配置文件的项，添加到对应的父节点中
	 * dictionaryNationClass:父节点
	 * key:配置文件中的key
	 * */
	public void addConfigItem(DataDictionaryClass dictionaryClass,String key){
		 ResourceBundle bundle=ResourceBundle.getBundle("dictionnary");//配置文件名
		 String nation= bundle.getString(key);
		 String[] nationDicArry=nation.split(";");
		 for(String dictionItem : nationDicArry){
			 if(dictionItem != null && !dictionItem.trim().equals("")){
				 DataDictionaryItem item=new DataDictionaryItem();
				 item.setId(dictionItem.trim());
				 item.setName(dictionItem.trim());
				 item.setSystemItem(true);//设置为系统内置项
				 dictionaryClass.getDictionarySet().add(item);
			 }        	 
		 }        
	}
	
	@Autowired
	public BaseDaoNoGenericsImp dao;
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void saveOrUpDataAllDictionary(List<DataDictionaryClass> dictionaryList){

		if(dictionaryList == null){
			return;
		}

		for (DataDictionaryClass dataDictionaryClass : dictionaryList) {

			if(dataDictionaryClass == null){
				return;
			}		

			DataDictionaryClass ag=dao.findById(dataDictionaryClass.getId(), DataDictionaryClass.class);
			if(ag==null)
			{
				DataDictionaryClass dictionaryClass = new DataDictionaryClass();
				dictionaryClass.setId(dataDictionaryClass.getId());
				dictionaryClass.setName(dataDictionaryClass.getName());

				DataDictionaryClass oParent=dao.findById(dataDictionaryClass.getoParentClass().getId(), DataDictionaryClass.class);
				oParent.getChildClassSet().add(dictionaryClass);		
				dictionaryClass.setoParentClass(oParent);
				dao.save(dictionaryClass);

				for (DataDictionaryItem iter : dataDictionaryClass.getDictionarySet()) {

					if (dao.findById(iter.getId(), DataDictionaryItem.class) != null) {
						continue;
					}
					DataDictionaryItem item = new DataDictionaryItem();
					item.setId(iter.getId());
					item.setName(iter.getName());
					item.setSystemItem(iter.isSystemItem());
					item.setStrDesc(iter.getStrDesc());

					item.setoParent(dictionaryClass); 
					dictionaryClass.getDictionarySet().add(item);					
					dao.save(item);
				}					

			}
			else {

				for (DataDictionaryItem iter : dataDictionaryClass.getDictionarySet()) {

					DataDictionaryItem item=dao.findById(iter.getId(), DataDictionaryItem.class);
					if ( item == null) {					
						item = new DataDictionaryItem();
						item.setId(iter.getId());
						item.setName(iter.getName());
						item.setSystemItem(iter.isSystemItem());
						item.setStrDesc(iter.getStrDesc());					
						item.setoParent(ag); 
						ag.getDictionarySet().add(item);
						dao.save(item);

					}else{
//						item.setName(iter.getName());
						item.setSystemItem(iter.isSystemItem());
//						item.setStrDesc(iter.getStrDesc());					
						item.setoParent(ag); 
						ag.getDictionarySet().add(item);
						dao.update(item);
					}			
				}						
				dao.update(ag);				
			}
			saveOrUpDataAllDictionary( new ArrayList<DataDictionaryClass>(dataDictionaryClass.getChildClassSet()));//递归添加
		}
	}
	
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		// TODO Auto-generated method stub
		
	}
	@Override
	public AuthorityGroup init() {
		return null;
	}
	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}
	
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject queryDataDictionnaryTree(HttpServletRequest request) {
		 String parentId = StringUtils.isNotBlank(request.getParameter("parentId")) ? request.getParameter("parentId") : DataDictionaryClass.RootID;
		 DataDictionaryClass oRoot = dao.findById(parentId, DataDictionaryClass.class);
		 return oRoot.getTree();
	 }
	 
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	 public JSONObject queryDataDictionnaryItems(HttpServletRequest request) {

		 DataTable oTable = TableHelper.CreateTable(request);
		 int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				 * Integer.parseInt(request.getParameter("rows"));
		 int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		 DataDictionaryClass wfClass = dao.findById(CommonHelper.getParam(request.getParameterMap(), "id"), DataDictionaryClass.class);

		 List<DataDictionaryItem> oStartList = new ArrayList<DataDictionaryItem>();

		 wfClass.getAllChild(oStartList);

		 List<DataDictionaryItem> oList = new ArrayList<DataDictionaryItem>();

		 for (DataDictionaryItem iter : oStartList) {

			 if(iter.isBeenDeleted()){
				 continue;
			 }	 
			 if (CommonHelper.getParam(request.getParameterMap(), "name") != null &&  !CommonHelper.getParam(request.getParameterMap(), "name").isEmpty()) {

				 if (LangHelper.getMessage(iter.getName())
						 .indexOf(CommonHelper.getParam(request.getParameterMap(), "name")) >= 0) {
					 oList.add(iter);
				 }
			 } else {
				 oList.add(iter);
			 }
		 }
		oList.sort(Comparator.comparing(DataDictionaryItem::getId));//排序
		 for (int i = nStartIndex; i < oList.size() && i < nStartIndex + nRowsCount; ++i) {
			 DataRow oRow = oTable.newRow();

			 oRow.setValue("id", oList.get(i).getId());
			 oRow.setValue("name", LangHelper.getMessage(oList.get(i).getName()));
 
			 oRow.setValue("systemtext", oList.get(i).isSystemItem() ? ""+LangHelper.getMessage("auto_676")+"" : ""+LangHelper.getMessage("auto_677")+"");
			 oRow.setValue("system", oList.get(i).isSystemItem() ? "1":"0");
				
 
			 oRow.setValue("Des", oList.get(i).getStrDesc());

			 oTable.addRow(oRow);

		 }

		 return TableHelper.createJsonFromTable(request, oTable, oList.size());
	 }
	 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditDataDictionnaryItem(HttpServletRequest request) {
		String id=request.getParameter("id") ;
		if(id == null){//添加数据项
			DataDictionaryClass oclass = dao.findById(request.getParameter("parentid"), DataDictionaryClass.class);
			
			List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
			oclass.getAllChild(oList);
			
			for(DataDictionaryItem item : oList){
				if(LangHelper.getMessage(item.getName()) !=null && LangHelper.getMessage(item.getName()).equals(request.getParameter("name")) && item.isBeenDeleted() == false){
					return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_678")+"");
				}
			}
						
			DataDictionaryItem start = new DataDictionaryItem();
			start.setName(request.getParameter("name"));
			start.setSystemItem(false);
	        start.setStrDesc(request.getParameter("desc"));
	        
	        start.setoParent(oclass);
	        oclass.getDictionarySet().add(start);
			dao.save(start);
		}else{//编辑数据项

			DataDictionaryItem start = dao.findById(id, DataDictionaryItem.class);
			if(start == null){
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_679")+"id"+LangHelper.getMessage("auto_680")+"");
			}
			
			List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
			start.getoParent().getAllChild(oList);
			
			
			for(DataDictionaryItem item : oList){
				if(!item.getId().equals(id) &&LangHelper.getMessage(item.getName()) !=null && LangHelper.getMessage(item.getName()).equals(request.getParameter("name")) && item.isBeenDeleted() == false){
					return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_678")+"");
				}
			}
			
			start.setName(request.getParameter("name"));
			start.setSystemItem(request.getParameter("system").equals("1") ? true :false);
	        start.setStrDesc(request.getParameter("desc"));
	        dao.update(start);
		}		
		return OperResult.CreateResult(OperResult.Success);

	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteDataDictionnaryItem(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();
			DataDictionaryItem start = dao.findById(oSession,request.getParameter("id"), DataDictionaryItem.class);
			if(start == null){
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_679")+"id"+LangHelper.getMessage("auto_680")+"");
			}
			DataDictionaryItem systemItemBackup=new DataDictionaryItem();
		
			if(start.isSystemItem()){//系统内置项的删除，先创建一个备份对象，若删除成功，则将备份添加到数据项中进行假删处理；若删除失败，则任务已被引用，不做处理
				systemItemBackup.setId(start.getId());
				systemItemBackup.setCode(start.getCode());
				systemItemBackup.setName(start.getName());
				systemItemBackup.setSystemItem(true);
				systemItemBackup.setStrDesc(start.getStrDesc());
				systemItemBackup.setBeenDeleted(true);//假删参数
				systemItemBackup.setoParent(start.getoParent());
			}
						
			//先统一作删除处理
			if( start.getoParent() != null){
				DataDictionaryClass oClass= dao.findById(oSession,start.getoParent().getId(), DataDictionaryClass.class);
				oClass.getChildClassSet().remove(start);
			}
			dao.delete(oSession,start);

			try {

				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("x_0831")+"");
			}
			
		
			//删除成功，添加备份
			if(systemItemBackup.isSystemItem()){
				transaction = oSession.beginTransaction();
				dao.save(oSession, systemItemBackup);
				if(systemItemBackup.getoParent() !=null){
					systemItemBackup.getoParent().getDictionarySet().add(start);
					dao.update(oSession, systemItemBackup.getoParent());
				}

				try {
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_682")+"");
				}
			}
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	
 
	
	public JSONObject donwloadFile(HttpServletRequest request, HttpServletResponse response) {
		// TODO Auto-generated method stub
		
		String strFile = request.getParameter("file");
		String strPre = "/mainFrame/Resource";
		
		int nIndex = strFile.indexOf(strPre);
		if(nIndex >= 0)
		{
			strFile = strFile.substring(nIndex+ strPre.length());
		}
		distributionBase.download(strFile);
		return OperResult.CreateResult(OperResult.Success);
	}
	
	//根据传入的节点名查询节点后的所有子项
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryDataDictionnaryItemsByNodeID(HttpServletRequest request) {

		JSONObject requestObj = new JSONObject();
		String brandNodeID=request.getParameter("brandNodeID");
		if(brandNodeID == null || brandNodeID.equals("")){
			requestObj.put("oList", null);
			return requestObj;
		}		
		List<DataDictionaryItem> oList=new ArrayList<DataDictionaryItem>();
		DataDictionaryClass start = dao.findById(brandNodeID, DataDictionaryClass.class);
		if(start == null){
			requestObj.put("oList", null);
			return requestObj;
		}
		start.getAllChild(oList);	
		oList.sort(Comparator.comparing(DataDictionaryItem::getId));//排序
		JSONArray as= new JSONArray();
		JSONObject obj;
		for(DataDictionaryItem item: oList){
			obj=new JSONObject();
			obj.put("id", item.getId());
			obj.put("name",CommonHelper.getDictionItemNameByID(request, dao, item.getId()));

			as.add(obj);
		}

		requestObj.put("oList",as); 
		return requestObj;
	}
	
	//上传图像文件到临时目录
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadTrainHeadFile(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_683")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684")+"");
			}		

			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.uploadTrainHeadPathTEMP+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				distributionBase.upload(fromFile, filePath);// 写入到临时文件
				String requestUrl =  CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+filePath; 	

				JSONObject obj=new JSONObject();
				obj.put("fileUrl", str);//文件URL地址
				obj.put("filePath", filePath);//文件相对路径

				return obj;
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_685")+"");
			}
		}
		return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_686")+"");
	}
	
	@Autowired
	private	DistributionBase distributionBase;
	
	//下载保存在本地磁盘上的图片
	public void downTrainHeadFile(HttpServletRequest request, HttpServletResponse response) {
		
		FileInputStream in;
		response.setContentType("image/jpeg;charset=UTF-8");
		try {
			String imgUrl=request.getParameter("imgUrl");
			
			if(StringUtils.isBlank(imgUrl) || imgUrl.equals("null")) {
				return;
			}
			
			//图片读取路径
			File resourceFile=distributionBase.download(imgUrl);
			if(resourceFile == null || !resourceFile.exists()){//资源不存在则直接退出
				return ;
			}
			in=new FileInputStream(resourceFile);
			int i=in.available();
			byte[]data=new byte[i];
			in.read(data);
			in.close();
			//写图片
			OutputStream outputStream=new BufferedOutputStream(response.getOutputStream());
			outputStream.write(data);
			outputStream.flush();
			outputStream.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	//下载保存在本地磁盘上的视频
	public  ResponseEntity<byte[]> downloadVideoFile(HttpServletRequest request) throws IOException {

		String fileUrl=request.getParameter("fileUrl");
		String fileName=request.getParameter("fileName");
		HttpHeaders headers = new HttpHeaders();    
		File file = distributionBase.download(fileUrl);

		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));


		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers,HttpStatus.CREATED);
		return response;
	}
	
	@Override
	public Object initJobTask() {
		List<JobTaskBase> oList=new ArrayList<JobTaskBase>();
		oList.add(SendEmailJobTask.getInstance());	
		return oList;
	}
	
	@Value("${supos.url:''}")
	private String single_url;
	@Value("${supos.signal:'1'}")
	private String single_signal;
		
	@Autowired
	private LocaleResolver localeResolver;
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject checkWebVersion(HttpServletRequest request , HttpServletResponse response) {
		JSONObject requestObj = new JSONObject();
		String currentVersion=request.getParameter("currentVersion");
		ResourceBundle bundle=ResourceBundle.getBundle("config");//配置文件名
		
		String webversion= bundle.getString("version");//
		/*	bundle.getKeys();*/
		String languageType= request.getParameter("languageType") ;	
		/*String[] nationDicArry=nation.split(";");
	for(String dictionItem : nationDicArry){
		if(dictionItem != null && !dictionItem.trim().equals("")){
			DataDictionaryItem item=new DataDictionaryItem();
			item.setId(dictionItem.trim());
			item.setName(dictionItem.trim());
			item.setSystemItem(true);//设置为系统内置项
			dictionaryClass.getDictionarySet().add(item);
		}        	 
	}        */
//		String localName=request.getLocale().getLanguage();

//		LocaleResolver localeResolver = RequestContextUtils.getLocaleResolver(request);  
		//未传递语言项，则读取请求中的语言
		 if(StringUtils.isBlank(languageType)) {
			 if( request.getLocale().equals(Locale.CHINESE) ||  request.getLocale().equals(Locale.CHINA)){//中文
				 languageType="CN";				
				}else{//其他语言
					languageType="EN";	
				}
		 }
	
		
		
//		if(currentVersion == null || currentVersion.isEmpty() || !currentVersion.equals(webversion) || 
//				languageType == null || languageType.isEmpty() || !languageType.equals(localName) /* true*/ )
		 {
			//获取语言包信息
			//1:获取语言类型
			JSONArray array=new JSONArray();
			ResourceBundle  languageBundle=null;//配置文件名
			Locale locale = null;
			if( languageType.equalsIgnoreCase("CN") || languageType.equalsIgnoreCase("zh")) {//中文
				languageBundle=ResourceBundle.getBundle("messages_zh");//配置文件名	
				locale = new Locale("zh"); // 设置为英文
			
				
 			
			}else{//其他语言
				languageBundle=ResourceBundle.getBundle("messages_en");//配置文件名		
				locale = new Locale("en"); // 设置为英文
			}
			


			
			

			for(Enumeration en= languageBundle.getKeys();en.hasMoreElements();){
				JSONObject object=new JSONObject();
				String key=(String) en.nextElement();
				object.put("key",key);
				object.put("value",languageBundle.getString(key));
				array.add(object);
			}		

			Resource recource=new FileSystemResource(request.getServletContext().getRealPath("/WEB-INF/classes/applicationContext.xml"));//读取配置文件applicationContext.xml
			XmlBeanFactory factory=new XmlBeanFactory(recource);
			CommonsMultipartResolver c=(CommonsMultipartResolver) factory.getBean("multipartResolver");

			requestObj.put("currentVersion", webversion);
			requestObj.put("languageType", languageType);
			requestObj.put("Languages", array);
			requestObj.put("maxUploadSize", c!=null && c.getFileUpload()!=null  ? c.getFileUpload().getSizeMax() : "0");//读取配置文件的上传文件的大小	
		} 
		requestObj.put("single_signal",single_signal);
        requestObj.put("supos_url",single_url);
        
        boolean sinopecFilter=GlobalInfo.getOpenSinopecFilter() && CommonHelper.getServerScheme(request).equals("https");
        requestObj.put("sinopec_single_signal",sinopecFilter);//海南单点登录
        if(sinopecFilter) {
        	try {
        		SSOPrincipal ssoPrincipal = ((SSOPrincipal) ContextHolder.getContext().getAttribute(SSOPrincipal.NAME_OF_SESSION_ATTR));
								         		
        		if(ssoPrincipal.getAppAccount()==null ||ssoPrincipal.getAppAccount().length == 0){//判断是否存在本应用的账号
        			requestObj.put("sinopec_signal_empty_accout","1");//海南单点登录
        			getSinopecLog(LangHelper.getMessage("z_0667"),false);
        		 
    				JSONArray logArray=new JSONArray();
     				logArray.add("z_0560");
     				logArray.add("z_0667");
    				logArray.add("z_0668"+":"+ssoPrincipal.getCn());
    				logArray.add("z_0669"+":"+ssoPrincipal.getUid());
    				this.getMediator().addLog(dao.getSession(),"", "auto_1358",logArray.toJSONString());
        		}else {
        			requestObj.put("sinopec_signal_accoutcode", ssoPrincipal.getUid() != null ?  ssoPrincipal.getUid() :"");//获取免登录员工的编号
        			getSinopecSSOPrincipalLog(ssoPrincipal);
        			
        		}
        	}catch(Exception e) {
        		requestObj.put("sinopec_signal_empty_accout","1");//海南单点登录
        		getSinopecLog(LangHelper.getMessage("z_0667"),false);


        		JSONArray logArray=new JSONArray();
 				logArray.add("z_0560");
 				logArray.add("z_0667");
 				this.getMediator().addLog(dao.getSession(),"", "auto_1358",logArray.toJSONString());
        		
        		
        	}
        }
        
    	requestObj.put("saas_single_signal",StringUtils.isNotBlank(GlobalInfo.getSaasServivePre()));
    	requestObj.put("saas_redirectUri",GlobalInfo.getSaasRedirectUri());
    	
    	requestObj.put("needCheckPWD", GlobalInfo.getCheckLoginPWD());
     	requestObj.put("loginRegstrMinLength", GlobalInfo.getLoginRegstrMinLength());
     	requestObj.put("loginRegstrMaxLength", GlobalInfo.getLoginRegstrMaxLength());
     	
		requestObj.put("showRegister", GlobalInfo.isShowRegister());
		
		requestObj.put("stationDesc", GlobalInfo.getStationDesc());
		
		requestObj.put("useOneAuth", GlobalInfo.getUseOneAuth());
		
    	requestObj.put("isBblStation",GlobalInfo.getIsBblStation());
		requestObj.put("openReserve", GlobalInfo.isOpenReserve());

		return requestObj;
	}
	@Autowired
	private RedisStringUtil redisStringUtil;

	//下载APK包
	public void downloadAPK(HttpServletRequest request, HttpServletResponse response) {
		
		FileInputStream in;
		response.setContentType("application/octet-stream;charset=UTF-8");
		try {
			String imgUrl=request.getParameter("apkUrl");
			//图片读取路径
			File resourceFile=distributionBase.download(imgUrl);
			if(!resourceFile.exists()){//资源不存在则直接退出
				return ;
			}
			in=new FileInputStream(resourceFile);
			int i=in.available();
			byte[]data=new byte[i];
			in.read(data);
			in.close();
			//写图片
			OutputStream outputStream=new BufferedOutputStream(response.getOutputStream());
			outputStream.write(data);
			outputStream.flush();
			outputStream.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public JSONObject queryResult(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String ret = this.redisStringUtil.get(request.getParameter("taskid"));
		String autoDelete = request.getParameter("type");
		if(ret != null)
		{
			JSONObject temp = JSONObject.parseObject(ret);
			
			if(StringUtils.isEmpty(autoDelete)){
				this.redisStringUtil.delete(request.getParameter("taskid"));
			}	 

			return temp;
		}
		else
		{
			JSONObject temp =  new JSONObject();
			temp.put("__error","noResult");
			return temp;
		}
		
	}
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
	
	 
	public JSONObject querySystemCode(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add("E.codeType  is not null");
		
		if (request.getParameter("express") != null && !request.getParameter("express").isEmpty()) {
			oFitlerList.add("E.fomartExpress like \'%" + request.getParameter("express") + "%\'");
		}
		
		if (request.getParameter("precode") != null && !request.getParameter("precode").isEmpty()) {
			oFitlerList.add("E.prefix like \'%" + request.getParameter("precode") + "%\'");
		}
		
		if (request.getParameter("suffixcode") != null && !request.getParameter("suffixcode").isEmpty()) {
			oFitlerList.add("E.suffix like \'%" + request.getParameter("suffixcode") + "%\'");
		}	 
		
		String order = "";		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("precode")) {
			order = " order by E.prefix " + request.getParameter("sord");
		}	
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("suffixcode")) {
			order = " order by E.suffix " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord");
		}
		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("express")) {
			order = " order by E.fomartExpress " + request.getParameter("sord");
		}
		
		List<CommonCode> oList = dao.findByHQL(  " from CommonCode as E "+TableHelper.buildfilter(oFitlerList, true) + order,CommonCode.class); 
		List<CommonCode> oFilterList =new ArrayList<CommonCode>();
		String requestName=request.getParameter("codeName");
		if (requestName != null && !requestName.isEmpty()) {
			oFilterList=oList.stream().filter(c->LangHelper.getMessage(c.getCodeType().toString()).contains(requestName)).collect(Collectors.toList());
		}else {
			oFilterList=oList.stream().collect(Collectors.toList());
		}
 
		for (int i = nStartIndex; i < oFilterList.size() && i < nStartIndex + nRowsCount; ++i) {
			DataRow oRow = oTable.newRow();
			CommonCode codeNode=oFilterList.get(i);
			
			 String nodeName=LangHelper.getMessage(codeNode.getCodeType().toString());			
			
			oRow.setValue("id", codeNode.getId());
			oRow.setValue("name",nodeName);
			
 			oRow.setValue("express", codeNode.getFomartExpress());
 			oRow.setValue("example", "");
			oRow.setValue("remark", codeNode.getRemark());
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, oFilterList.size());
	}
	
 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditSystemCode(HttpServletRequest request) {
		String id=request.getParameter("id") ;
		
		CommonCode codeMgr= new CommonCode();
		if(id != null) {//编辑编号
			codeMgr = dao.findById(id, CommonCode.class);
			if(codeMgr == null) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("z_0359"));
			}

		}
		
		String express=request.getParameter("express");
		if(express == null || express.isEmpty()) {
			express="";
		}
		
		codeMgr.setFomartExpress(express);
 		codeMgr.setRemark(request.getParameter("remark"));
	 
		dao.saveOrUpdate(codeMgr);
		
		SystemCodeType_Enum codeType =codeMgr.getCodeType();
		
		redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.CommonHelper,
				CommonHelper.class.getSimpleName()  , codeType.toString()+"_"+ codeType.ordinal()));
		
		return OperResult.CreateResult(OperResult.Success);

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selSystemSetting(HttpServletRequest request) {
		
		JSONObject son=new JSONObject();
		
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		
		son.put("systemName", setting.getSystemName());
		//son.put("trainType", setting.getTrainType());
		//son.put("wrongRate", setting.getWrongRate());
		son.put("workType", setting.getWorkType());
		son.put("company", setting.getComanyName());
		son.put("socycode", setting.getSocyCode());
		son.put("serverIP", setting.getTrainServerIP());
		son.put("internetDogIP", setting.getInternetDogIP());
		son.put("isuseInterDog", setting.getIsuseInterDog());
		String fileUrl1="";
		if (setting.getImgServerPath1() != null && !setting.getImgServerPath1().isEmpty() ) {
			fileUrl1=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), setting.getImgServerPath1());			
		}
		son.put("fileUrl1", fileUrl1);
		
		String fileUrl2="";
		if (setting.getImgServerPath2() != null && !setting.getImgServerPath2().isEmpty() ) {
			fileUrl2=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), setting.getImgServerPath2());			
		}
		son.put("fileUrl2", fileUrl2);
		
		String fileUrl3="";
		if (setting.getImgServerPath3() != null && !setting.getImgServerPath3().isEmpty() ) {
			fileUrl3=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), setting.getImgServerPath3());			
		}
		son.put("fileUrl3", fileUrl3);
		
		return son;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateSystemSetting(HttpServletRequest request, MultipartFile fromFile1, MultipartFile fromFile2, MultipartFile fromFile3) {
		
		String imgState1=request.getParameter("imgState1");//是否还原图片，1表示还原
		String imgState2=request.getParameter("imgState2");
		String imgState3=request.getParameter("imgState3");
		
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		
		if(fromFile1!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile1.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.systemShowPicPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile1, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(setting.getImgServerPath1() != null && !setting.getImgServerPath1().isEmpty()){
					DistributionBaseMgr.deleteFile(setting.getImgServerPath1());
				}	
				setting.setImgServerPath1(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}else if(imgState1 != null && imgState1.equals("1")) {//还原图片
			//删除原来路径下的文件，路径下的文件若存在则删除
			if(setting.getImgServerPath1() != null && !setting.getImgServerPath1().isEmpty()){
				DistributionBaseMgr.deleteFile(setting.getImgServerPath1());
			}
			setting.setImgServerPath1(null);
		}
		
		if(fromFile2!=null) {  
			// 获取上传的原始文件名
			String fileName = fromFile2.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.systemShowPicPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile2, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(setting.getImgServerPath2() != null && !setting.getImgServerPath2().isEmpty()){
					DistributionBaseMgr.deleteFile(setting.getImgServerPath2());
				}	
				setting.setImgServerPath2(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}else if(imgState2 != null && imgState2.equals("1")) {//还原图片
			//删除原来路径下的文件，路径下的文件若存在则删除
			if(setting.getImgServerPath2() != null && !setting.getImgServerPath2().isEmpty()){
				DistributionBaseMgr.deleteFile(setting.getImgServerPath2());
			}
			setting.setImgServerPath2(null);
		}
		
		if(fromFile3!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile3.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.systemShowPicPath+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile3, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(setting.getImgServerPath3() != null && !setting.getImgServerPath3().isEmpty()){
					DistributionBaseMgr.deleteFile(setting.getImgServerPath3());
				}	
				setting.setImgServerPath3(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}else if(imgState3 != null && imgState3.equals("1")) {//还原图片
			//删除原来路径下的文件，路径下的文件若存在则删除
			if(setting.getImgServerPath3() != null && !setting.getImgServerPath3().isEmpty()){
				DistributionBaseMgr.deleteFile(setting.getImgServerPath3());
			}	
			setting.setImgServerPath3(null);
		}		
		
		
		setting.setSystemName(request.getParameter("systemName"));
		//setting.setTrainType(request.getParameter("trainType"));
		//setting.setWrongRate(Float.parseFloat(request.getParameter("wrongRate")));
		setting.setWorkType(request.getParameter("workType"));
		
		setting.setComanyName(request.getParameter("company"));
		setting.setSocyCode(request.getParameter("socycode"));
		
		String oldIP = setting.getTrainServerIP();
		String newIP = request.getParameter("serverIP");
		if(StringUtils.isNotBlank(newIP) && (StringUtils.isBlank(oldIP) || !oldIP.equals(newIP))) {
			//更改了服务器IP，更新教师站成绩缓存数据
			this.mediator.updateOTSScore();
		}	
		setting.setTrainServerIP(newIP);

		setting.setInternetDogIP(request.getParameter("internetDogIP"));
		setting.setIsuseInterDog(request.getParameter("isuseInterDog"));
		setting.setScreenConfig(request.getParameter("screenConfig"));
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void InitSystemSetting() {
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		if(setting==null) {
			setting=new SystemSetting();
			dao.save(setting);
		}
		
		String strLeftKey = RedisKeyFactory.createKey(RedisKeyFactory.CommonHelper, CommonHelper.class.getSimpleName() +"_appVersion");
		redisStringUtil.set(strLeftKey,GlobalInfo.getAppVersion());
		
		
	}
	
	public JSONObject GetCompanyDetails(HttpServletRequest request) {
	
		JSONObject requestObj = new JSONObject();
//		ResourceBundle bundle=ResourceBundle.getBundle("config");//配置文件名
//		String companyLogo= bundle.getString("companyLogo");//
		requestObj.put("logoName", GlobalInfo.getCompanyLogo());
		return requestObj;
 
	}
	public JSONObject GetWebchatDetails(HttpServletRequest request) {
		JSONObject requestObj = new JSONObject();
		requestObj.put("xmppServer", GlobalInfo.getWebChatxmppServer());
		requestObj.put("activeOpenfireServer", GlobalInfo.getActiveOpenFireServer());
		return requestObj;
	}
	
	public JSONObject GetOpenfireServerDetails(HttpServletRequest request) {
		JSONObject requestObj = new JSONObject();
		JSONObject config = GlobalInfo.getOpenFireInverseServer();
		if(config != null) {
			Object inverseObj =config.get("inverse");
			if(inverseObj != null) {
				Map<String,String> inverseObject =(Map<String,String>)inverseObj;
				requestObj.put("inverseServerUrl", inverseObject.get("url"));
				requestObj.put("domain", inverseObject.get("domain"));
				requestObj.put("inversePort", inverseObject.get("inversePort"));
			}
			
		}
	
		return requestObj;
	}
	public ResponseEntity<byte[]> downloadDateBaseFile(HttpServletRequest request) throws IOException {

		String fileUrl=request.getParameter("path");
		if(StringUtils.isBlank(fileUrl)) {
			return null;
		}
		
		String fileName="web_fdb";
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(fileUrl);
		
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));

		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers,HttpStatus.CREATED);
		return response;
	}
	
	/**
	 * 获取选中节点及其父节点
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getParentNode(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		String id = request.getParameter("id");
		DataDictionaryItem node = dao.findById(id, DataDictionaryItem.class);
		DataDictionaryClass parent = dao.findById(node.getoParent().getId(), DataDictionaryClass.class);
		
		resultObj.put("nodeId", node.getId());
		resultObj.put("nodeName", LangHelper.getMessage(node.getName()));
		resultObj.put("parentid", parent.getId());
		resultObj.put("parentName", LangHelper.getMessage(parent.getName()));
		return resultObj;
	}
	
	//获取海南登录成功的信息，输出到日志文件
	public void getSinopecSSOPrincipalLog(SSOPrincipal ssoPrincipal) {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
		String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
		String text= LangHelper.getMessage("z_0670")+":"+exportExaminationReportTime+","+ LangHelper.getMessage("z_0671")+":";
		
		text+=LangHelper.getMessage("z_0668")+":"+ssoPrincipal.getCn()+",";
		text+=LangHelper.getMessage("z_0669")+":"+ssoPrincipal.getUid()+",";
		text+=LangHelper.getMessage("z_0672")+":"+Arrays.toString(ssoPrincipal.getAppAccount())+",";
		text+=LangHelper.getMessage("z_0673")+":"+ssoPrincipal.getUid()+",";
		text+=LangHelper.getMessage("z_0674")+":"+ssoPrincipal.getLastAuthenMethod()+",";
		text+=LangHelper.getMessage("z_0675")+":"+ssoPrincipal.getActualAuthMethod()+",";
		text+=LangHelper.getMessage("z_0676")+":"+ssoPrincipal.getActualAuthLevel()+",";
		text+=LangHelper.getMessage("z_0677")+":"+(ssoPrincipal.getValueAsList("selectedAccountName") == null ? "":ssoPrincipal.getValueAsList("selectedAccountName"))+",";
 		text+=LangHelper.getMessage("z_0678")+":"+(ssoPrincipal.getValueAsList("selectedAccountType") == null ? "":ssoPrincipal.getValueAsList("selectedAccountType"))+",";
		text+=LangHelper.getMessage("z_0679")+":"+(ssoPrincipal.getAdAccounts() == null ? "":Arrays.toString(ssoPrincipal.getAdAccounts()))+",";
		text+=LangHelper.getMessage("z_0680")+":"+(ssoPrincipal.getValueAsList("employeeNumber") == null ? "":ssoPrincipal.getValueAsList("employeeNumber"))+",";
		text+=LangHelper.getMessage("z_0681")+":"+(ssoPrincipal.getValueAsList("employeeType") == null ? "":ssoPrincipal.getValueAsList("employeeType"))+",";
		text+=LangHelper.getMessage("z_0682")+":"+(ssoPrincipal.getValueAsList("userType") == null ? "":ssoPrincipal.getValueAsList("userType"))+",";
		text+=LangHelper.getMessage("z_0683")+":"+(ssoPrincipal.getValueAsList("ou") == null ? "":ssoPrincipal.getValueAsList("ou"))+",";
		text+=LangHelper.getMessage("z_0684")+":"+(ssoPrincipal.getValueAsList("departmentNumber") == null ? "":ssoPrincipal.getValueAsList("departmentNumber"))+",";
		text+=LangHelper.getMessage("z_0685")+":"+(ssoPrincipal.getValueAsList("spPositionName") == null ? "":ssoPrincipal.getValueAsList("spPositionName"))+",";
		text+=LangHelper.getMessage("z_0686")+":"+(ssoPrincipal.getValueAsList("title") == null ? "":ssoPrincipal.getValueAsList("title"))+",";
		text+=LangHelper.getMessage("z_0687")+":"+(ssoPrincipal.getValueAsList("spTitleLevel") == null ? "":ssoPrincipal.getValueAsList("spTitleLevel"))+",";
		text+=LangHelper.getMessage("z_0688")+":"+(ssoPrincipal.getValueAsList("spTitleCategory") == null ? "":ssoPrincipal.getValueAsList("spTitleCategory"))+",";
		text+=LangHelper.getMessage("z_0689")+":"+(ssoPrincipal.getValueAsList("spTitleNumber") == null ? "":ssoPrincipal.getValueAsList("spTitleNumber"))+",";
		text+=LangHelper.getMessage("z_0690")+":"+(ssoPrincipal.getValueAsList("ADAccountName") == null ? "":ssoPrincipal.getValueAsList("ADAccountName"))+",";
		text+=LangHelper.getMessage("z_0691")+":"+(ssoPrincipal.getValueAsList("spOrgCodePath") == null ? "":ssoPrincipal.getValueAsList("spOrgCodePath"))+",";
		text+=LangHelper.getMessage("z_0692")+":"+(ssoPrincipal.getValueAsList("spOrgNamePath") == null ? "":ssoPrincipal.getValueAsList("spOrgNamePath"))+",";
		logger.info(text);
	}
	
	//获取海南登录成功的信息，输出到日志文件
	public void getSinopecLog(String msg,boolean succeess) {
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS");
		String exportExaminationReportTime = formatter.format(CommonHelper.getNew().getTime());
		String text=LangHelper.getMessage("z_0670")+":"+exportExaminationReportTime+","+LangHelper.getMessage("z_0693")+":"+msg;

		if(succeess) {
			logger.info(text);
		}else {
			logger.error(text);
		}
	}
	
	public JSONObject selSystemPageSetting(HttpServletRequest request) {

		String type = request.getParameter("type");
		SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
		JSONObject dataObj = new JSONObject();
		try{
			String data = "";
			if(StringUtils.isBlank(type) || type.equals("student") ){
				data = setting.getStudentHomePageJson();
			}else{
				data = setting.getSystemHomePageJson();
			}	
			if(StringUtils.isNotBlank(data)){
				dataObj = JSONObject.parseObject(data);
			}
		}catch(Exception e){
			return OperResult.CreateResult(OperResult.Failed);
		}
		return OperResult.CreateResult(OperResult.Success,dataObj.toJSONString());
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateSystemPageSetting(HttpServletRequest request) {
		String data = request.getParameter("data");
		String type = request.getParameter("type");
		if(StringUtils.isNotBlank(data)){
			SystemSetting setting=dao.findById(CommonHelper.systemSettingId, SystemSetting.class);
			try{
			JSONObject dataObj = JSONObject.parseObject(data);
			
			if(StringUtils.isBlank(type) || type.equals("student") ){
				setting.setStudentHomePageJson(dataObj.toJSONString());
			}else{
				setting.setSystemHomePageJson(dataObj.toJSONString());
			}			
			}catch(Exception e){
				return OperResult.CreateResult(OperResult.Failed);
			}
			return OperResult.CreateResult(OperResult.Success);
		}
		
		return OperResult.CreateResult(OperResult.Failed);
	}
	
	
	
	public JSONObject testMessages(HttpServletRequest request) {
		Integer type = Integer.parseInt(request.getParameter("type"));
		if( type  != null ){
			
			if( type == 1){//发送同步易思云培训消息
				
				Map<String, Object> logData = new HashMap<String , Object>();
				Map<String, String[] > systemData = new HashMap<String , String[]>();
			 	logData.put("data", systemData);
				logData.put("type", "PUSH_SCORE_YISIYUN");
				this.getmQSender().send("subOTSScoreMessage", "sim", logData );
			} else if( type == 2){//发送同步易思云人员信息
				fetchYSYData();
			}
			
		}
		
		return OperResult.CreateResult(OperResult.Success);
	
	}
	
	
	public void fetchYSYData() {
		try {
			//先全量获取全部部门的数据
			JSONObject sysnOrgRet = new JSONObject();//记录同步软件信息的状态
			String requestOrgUrl = GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl")+"SSO/SyncData/GetCompany";
			JSONObject paramOrgObj =new JSONObject();
			paramOrgObj.put("parentId", null);
			//加密的参数					
			sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
			logger.info("YSYSYN-org-repson data is :"+sysnOrgRet.toJSONString());
			if(sysnOrgRet.getBooleanValue("status") ){
				JSONArray  allOrgData =(JSONArray) JSONArray.parse(sysnOrgRet.getString("data"));
				if(allOrgData != null && allOrgData.size() > 0){
					processOrgResponse(allOrgData.toJSONString(),EventType.ORGUNIT_MODIFIED.toString());
					
					//再全量同步人员
					for(int i = 0 ; i < allOrgData.size(); i++){
						
						JSONObject currentOrg =  allOrgData.getJSONObject(i);
						String companyId = currentOrg.getString("companyId");
						if(StringUtils.isNotBlank(companyId)){
							JSONObject sysnUserRet = new JSONObject();//记录同步软件信息的状态
							String requestUserUrl = GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl")+"SSO/SyncData/GetPeople";
							JSONObject paramUserObj =new JSONObject();
							paramUserObj.put("companyId", companyId);
							//加密的参数					
							sysnUserRet =  CommonHelper.YSYEntryPost(requestUserUrl, System.currentTimeMillis(), paramUserObj.toString());
							logger.info("YSYSYN-user-repson companyId is "+companyId+", data is :"+sysnUserRet.toJSONString());
						
							if(sysnUserRet.getBooleanValue("status") ){
								JSONArray  allUserData = (JSONArray) JSONArray.parse(sysnUserRet.getString("data"));
								if(allUserData != null && allUserData.size() > 0){
									
									int batchSize = 500;//每次更新五百人
									int totalSize = allUserData.size();
									for (int j = 0; j <totalSize ; j += batchSize) {
										int end = Math.min(j + batchSize, totalSize); // 计算当前批次的结束索引
										JSONArray batch = new JSONArray();

										// 将当前批次的元素添加到 batch 中
										for (int index = j; index < end; index++) {
											batch.add(allUserData.get(index));
										}

										// 在这里处理当前批次的 batch
//										YSYBatchSysnUserTask.getInstance().addTask(batch);	
										this.getMediator().addYSYBatchSysnUserTask(batch);
									}
											
									
									
									
								}
							}
						}
					}					
				}
			}

			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error("YSYSYN-org-error exception is :"+e.getMessage());
		}

	}

	private void processOrgResponse(String jsonResponse,String eventTypeStr) {
		EventType eventType = EventType.valueOf(eventTypeStr);
		if(eventType != null) {
			JSONObject param =new JSONObject();
			param.put("event", eventType);
			param.put("param", jsonResponse);
			this.getmQSender().send("ysyOrgSynExchange","", param);
		}
	}
	
	
	
}
