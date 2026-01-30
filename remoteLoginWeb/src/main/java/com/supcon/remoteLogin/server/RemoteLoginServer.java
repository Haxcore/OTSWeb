package com.supcon.remoteLogin.server;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.ExportExcelUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.remoteLogin.JobTask.impl.SynBNLScoreJobTask;
import com.supcon.remoteLogin.dao.RemoteNodeDao;
import com.supcon.remoteLogin.entity.CloudTrainAuthority;
import com.supcon.remoteLogin.entity.FactoryManageAuthority;
import com.supcon.remoteLogin.entity.JumpServerNode;
import com.supcon.remoteLogin.entity.RemoteNode;
import com.supcon.remoteLogin.entity.RemoteNodeAdv;

import com.supcon.remoteLogin.entity.RemoteNodeReserve;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
@Component
public class RemoteLoginServer implements IWebServer {

	private final Logger logger = LoggerFactory.getLogger(RemoteLoginServer.class);

	@Autowired
	RedisStringUtil redis;
 	public	IMediator mediator;
 	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}

	@Autowired
	private RedisStringUtil redisStringUtil;

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

	@Autowired
	private MQSender mQSender;

	public MQSender getmQSender() {
		return mQSender;
	}
	public void setmQSender(MQSender mQSender) {
		this.mQSender = mQSender;
	}
	@Override
	public void getLeftMenu(HttpServletRequest request,JSONArray oJSONArray)
	{
	//	if (mediator.hasAuthority("Remote_200017")) {
			JSONObject oTrainNode = new JSONObject();
			oTrainNode.put("id", "Train");
			oTrainNode.put("name",  (  "2000_1"));//云培训
			oTrainNode.put("icon", "fa fa-cloud");

		JSONArray oTrainChildAry = new JSONArray();
		JSONObject oTrainList = new JSONObject();
		if (mediator.hasAuthority("Remote_200015")) {
			oTrainList.put("id", "oTrainList");
			oTrainList.put("name",  (  "2000_1"));//云培训列表
			oTrainList.put("url", "remoteLoginWeb/TranList.jsp");
			oTrainList.put("icon", "fa fa-cloud");
			oTrainChildAry.add(oTrainList);
		}


		if (mediator.hasAuthority("Remote_200019")) {
			oTrainList = new JSONObject();
			oTrainList.put("id", "oTrainListMgr");
			oTrainList.put("name", ("2000_2"));//云培训管理
			oTrainList.put("url", "remoteLoginWeb/TranManger.jsp");
			oTrainList.put("icon", "fa fa-cloud");
			oTrainChildAry.add(oTrainList);
		}
		if (mediator.hasAuthority("RemoteServerMag")) {
			oTrainList = new JSONObject();
			oTrainList.put("id", "RemoteServerMag");
			oTrainList.put("name", ("z_0458"));//远程跳转服务器管理
			oTrainList.put("url", "remoteLoginWeb/TrainServerNode.jsp");
			oTrainList.put("icon", "fa fa-cloud");
			oTrainChildAry.add(oTrainList);
		}
			/*if (mediator.hasAuthority("ScreenShare")) {
				oTrainList = new JSONObject();
				oTrainList.put("id", "ScreenShare");
				oTrainList.put("name",  ( "screenShare"));//屏幕共享
				oTrainList.put("url", "remoteLoginWeb/ScreenShare.jsp");
				oTrainList.put("icon", "fa fa-cloud");
				oTrainChildAry.add(oTrainList);
			}*/

			JSONArray oTrainOnlineArray = new JSONArray();
			JSONObject oTestOnline = new JSONObject();
			oTestOnline.put("id", "oTestOnline");
			oTestOnline.put("name", ""+ ("auto_1627")+"");
			oTestOnline.put("icon", "fa fa-book");
			oTestOnline.put("url", "remoteLoginWeb/TestOnline.jsp");
			oTrainOnlineArray.add(oTestOnline);
			JSONObject oAsermblyOnline = new JSONObject();
			oAsermblyOnline.put("id", "oTestOnline");
			oAsermblyOnline.put("name", ""+ ("auto_1628")+"");
			oAsermblyOnline.put("icon", "fa fa-book");
			oAsermblyOnline.put("url", "remoteLoginWeb/AsermblyOnline.jsp");
			oTrainOnlineArray.add(oAsermblyOnline);

			oTrainNode.put("children", oTrainChildAry);
			if(oTrainChildAry.size() > 0)//有子节点才添加云培训节点
			{
				oJSONArray.add(oTrainNode);
			}
		//}

		//if (mediator.hasAuthority("Remote_200023")) {
			JSONObject oFactoryNode = new JSONObject();
			oFactoryNode.put("id", "oFactoryNode");
			oFactoryNode.put("name",  (  "2000_3"));//工厂模型
			oFactoryNode.put("icon", "fa fa-home");

			JSONArray oFactoryChildAry = new JSONArray();
			JSONObject oFactoryList = new JSONObject();
			if (mediator.hasAuthority("Remote_200024")) {
				oFactoryList.put("id", "oFactoryNode");
				oFactoryList.put("name",  (  "2000_3"));//工厂模型列表
				oFactoryList.put("url", "remoteLoginWeb/FactoryList.jsp");
				oFactoryList.put("icon", "fa fa-home");
				oFactoryChildAry.add(oFactoryList);
			}
			if (mediator.hasAuthority("Remote_200025")) {
				oFactoryList = new JSONObject();
				oFactoryList.put("id", "oFactoryNodeMgr");
				oFactoryList.put("name",  (  "2000_4")); //工厂模型管理
				oFactoryList.put("url", "remoteLoginWeb/FactoryManger.jsp");
				oFactoryList.put("icon", "fa fa-home");
				oFactoryChildAry.add(oFactoryList);
			}
			oFactoryNode.put("children", oFactoryChildAry);
			if(oFactoryChildAry.size() > 0)//有子节点才添加工厂模型节点
			{
				//oJSONArray.add(oFactoryNode);
			}
		//}
	}
	@Override
	public AuthorityGroup init() {
		//新建权限组与权限项
		AuthorityGroup oGroup=new AuthorityGroup();
		AuthorityItem oItem1 = new CloudTrainAuthority() ;//{{ //新建权限项 进入云培训
		AuthorityItem oItem2 = new FactoryManageAuthority();//{{ //新建权限项或从数据库中获取 进入工厂模型

		AuthorityItem oItem3 = new AuthorityItem();//云培训
		AuthorityItem oItem4 = new AuthorityItem();//查看云培训
		AuthorityItem oItem5 = new AuthorityItem();//云培训管理
		AuthorityItem oItem6 = new AuthorityItem();//添加云培训
		AuthorityItem oItem7 = new AuthorityItem();//编辑云培训
		AuthorityItem oItem8 = new AuthorityItem();//删除云培训

		//AuthorityItem oItem9= new AuthorityItem();//工厂模型
		AuthorityItem oItem10= new AuthorityItem();//查看工厂模型
		AuthorityItem oItem11 = new AuthorityItem();//工厂模型管理
		AuthorityItem oItem12 = new AuthorityItem();//添加工厂模型
		AuthorityItem oItem13 = new AuthorityItem();//编辑工厂模型
		AuthorityItem oItem14 = new AuthorityItem();//删除工厂模型

		AuthorityItem oItem15 = new AuthorityItem();//远程跳转服务器
		AuthorityItem oItem16 = new AuthorityItem();//添加远程跳转服务器站点
		AuthorityItem oItem17 = new AuthorityItem();//编辑远程跳转服务器站点
		AuthorityItem oItem18 = new AuthorityItem();//删除远程跳转服务器站点

//		AuthorityItem oItem19 = new AuthorityItem();//在线直播

		AuthorityItem oItem20 = new AuthorityItem();//直播端权限

		//设置权限组属性
		oGroup.setName("3000_Remotemgr");
		oGroup.setDes("remoteLogin_Plugin");
		oGroup.setId("10002");
		// 添加云培训权限项
		// 进入云培训
		oItem1.setDesc("EnterCloudTraining");
		oItem1.setName("3000_58");//存储资源文件中的key值，modify by chenzhuo at 20200304,2000_1->3000_58
		oItem1.setCode("Remote_200015");
		oItem1.setParamurl("/mainFrame/remoteLoginWeb/userControl/CloudTrainAuthorityParam.jsp");
		oItem1.setPageName("2000_1");
		// 添加工厂管理权限项
		// 工厂管理
		oItem2.setName("3000_59");//modify by chenzhuo at 20200304,3000_53->3000_59
		oItem2.setDesc("EnterFactoryModel");
		oItem2.setCode("Remote_200016");
		oItem2.setParamurl("/mainFrame/remoteLoginWeb/userControl/FactoryManageAuthorityParam.jsp");
		oItem2.setPageName("2000_3");
		// 云培训
	    oItem3.setName("2000_1");
		oItem3.setDesc("CloudTraining");
		oItem3.setCode("Remote_200017");
		oItem3.setPageName("2000_1");
		// 查看云培训
		oItem4.setName("3000_60");
		oItem4.setDesc("ViewCloudTraining");
		oItem4.setCode("Remote_200018");
		oItem4.setPageName("2000_1");
		// 云培训管理
		oItem5.setName("2000_2");
		oItem5.setDesc("CloudTrainingMag");
		oItem5.setCode("Remote_200019");
		oItem5.setPageName("2000_2");
		// 添加云培训
		oItem6.setName("3000_61");
		oItem6.setDesc("AddCloudTraining");
		oItem6.setCode("Remote_200020");
		oItem6.setPageName("2000_2");
		// 编辑云培训
		oItem7.setName("3000_62");
		oItem7.setDesc("EditCloudTraining");
		oItem7.setCode("Remote_200021");
		oItem7.setPageName("2000_2");
		// 删除云培训
		oItem8.setName("3000_63");
		oItem8.setDesc("DelCloudTraining");
		oItem8.setCode("Remote_200022");
		oItem8.setPageName("2000_2");

		//工厂模型
	/*	oItem9.setName("2000_3");
		oItem9.setDesc("FactoryModel");
		oItem9.setCode("Remote_200023");
		oItem9.setPageName("2000_3");*/
		// 查看工厂模型
		oItem10.setName("3000_64");
		oItem10.setDesc("ViewFactoryModel");
		oItem10.setCode("Remote_200024");
		oItem10.setPageName("2000_3");
		// 工厂模型管理
		oItem11.setName("2000_4");
		oItem11.setDesc("FactoryModelMag");
		oItem11.setCode("Remote_200025");
		oItem11.setPageName("2000_4");
		// 添加工厂模型
		oItem12.setName("3000_65");
		oItem12.setDesc("AddFactoryModel");
		oItem12.setCode("Remote_200026");
		oItem12.setPageName("2000_4");
		// 编辑工厂模型
		oItem13.setName("3000_66");
		oItem13.setDesc("EditFactoryModel");
		oItem13.setCode("Remote_200027");
		oItem13.setPageName("2000_4");
		// 删除工厂模型
		oItem14.setName("3000_67");
		oItem14.setDesc("DelFactoryModel");
		oItem14.setCode("Remote_200028");
		oItem14.setPageName("2000_4");


		//查看远程跳转服务器管理
		oItem15.setName("z_0458");
		oItem15.setDesc("RemoteServerMag");
		oItem15.setCode("RemoteServerMag");
		oItem15.setPageName("z_0458");
		// 添加跳转服务器站点
		oItem16.setName("z_0459");
		oItem16.setDesc("AddRemoteServerNode");
		oItem16.setCode("AddRemoteServerNode");
		oItem16.setPageName("z_0458");
		// 编辑跳转服务器站点
		oItem17.setName("z_0460");
		oItem17.setDesc("EditRemoteServerNode");
		oItem17.setCode("EditRemoteServerNode");
		oItem17.setPageName("z_0458");
		// 删除跳转服务器站点
		oItem18.setName("z_0461");
		oItem18.setDesc("DelRemoteServerNode");
		oItem18.setCode("DelRemoteServerNode");
		oItem18.setPageName("z_0458");

		//在线培训
//		oItem19.setName("screenShare");
//		oItem19.setDesc("ScreenShare");
//		oItem19.setCode("ScreenShare");
//		oItem19.setPageName("screenShare");

		//直播权限
		oItem20.setName("pushAuth");
		oItem20.setDesc("pushAuth");
		oItem20.setCode("pushAuth");
		oItem20.setPageName("pushAuth");


		// 设置权限项所属权限项
		oItem1.setOwner(oGroup);
		oItem2.setOwner(oGroup);
		oItem3.setOwner(oGroup);
		oItem4.setOwner(oGroup);
		oItem5.setOwner(oGroup);
		oItem6.setOwner(oGroup);
		oItem7.setOwner(oGroup);
		oItem8.setOwner(oGroup);
		//oItem9.setOwner(oGroup);
		oItem10.setOwner(oGroup);
		oItem11.setOwner(oGroup);
		oItem12.setOwner(oGroup);
		oItem13.setOwner(oGroup);
		oItem14.setOwner(oGroup);
		oItem15.setOwner(oGroup);
		oItem16.setOwner(oGroup);
		oItem17.setOwner(oGroup);
		oItem18.setOwner(oGroup);
//		oItem19.setOwner(oGroup);
		oItem20.setOwner(oGroup);
 		// 权限项加入权限组
		oGroup.getChildAuthorityItemList().add(oItem3);
		oGroup.getChildAuthorityItemList().add(oItem4);
		oGroup.getChildAuthorityItemList().add(oItem1);
		oGroup.getChildAuthorityItemList().add(oItem5);
		oGroup.getChildAuthorityItemList().add(oItem6);
		oGroup.getChildAuthorityItemList().add(oItem7);
		oGroup.getChildAuthorityItemList().add(oItem8);
		//oGroup.getChildAuthorityItemList().add(oItem9);
		oGroup.getChildAuthorityItemList().add(oItem10);
		oGroup.getChildAuthorityItemList().add(oItem2);
		oGroup.getChildAuthorityItemList().add(oItem11);
		oGroup.getChildAuthorityItemList().add(oItem12);
		oGroup.getChildAuthorityItemList().add(oItem13);
		oGroup.getChildAuthorityItemList().add(oItem14);
		oGroup.getChildAuthorityItemList().add(oItem15);
		oGroup.getChildAuthorityItemList().add(oItem16);
		oGroup.getChildAuthorityItemList().add(oItem17);
		oGroup.getChildAuthorityItemList().add(oItem18);
//		oGroup.getChildAuthorityItemList().add(oItem19);
		oGroup.getChildAuthorityItemList().add(oItem20);
		//返回权限组
		return oGroup;
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditNode(HttpServletRequest request ) {
		// TODO Auto-generated method stub
		 if (StringUtils.isBlank(request.getParameter("url"))) {
			 return OperResult.CreateResult(OperResult.Failed,
					 request.getParameter("name") + LangHelper.getMessage("z_0472"));
		 }

		RemoteNode oNode = null;
		if(request.getParameter("id") == null)
		{
			oNode = new RemoteNode();
			oNode.setId(UUID.randomUUID().toString());
			oNode.setNodeType(Integer.parseInt(request.getParameter("type").toString()));
		}
		else
		{
			oNode = remoteNodeDao.findById(request.getParameter("id").toString() );
		}
		oNode.setName(request.getParameter("name").toString());
		oNode.setCode(request.getParameter("code").toString());
		oNode.setUrl(request.getParameter("url").toString());
		oNode.setRemark(request.getParameter("remark").toString());

		String timeOut=request.getParameter("timeout");
		if(timeOut != null && !timeOut.isEmpty() && timeOut.matches("^\\+?\\d+(\\.\\d+)?$") ) {//小数
			oNode.setTimeout(Double.valueOf(timeOut));
		}

		String studentIP=request.getParameter("studentIP");
		if(studentIP != null && !studentIP.isEmpty() && CommonHelper.isValidIPV4(studentIP) ) {//IP
			oNode.setStudentIP(studentIP);
		}

		String autoCloseOTS=request.getParameter("autoCloseOTS");
		if(StringUtils.isNotBlank(autoCloseOTS) && autoCloseOTS.equals("1")){
			oNode.setAutoCloseOTS(true);
		}else{
			oNode.setAutoCloseOTS(false);
		}


		if(request.getParameter("id") == null)
		{
			remoteNodeDao.save(oNode);
		}
		else
		{
			remoteNodeDao.update(oNode);
		}

		 if(oNode.getCode().isEmpty())
	  		{
	  			int nCount   =Integer.parseInt ( getDao().findCountByHQL("select count(*) from RemoteNode as E where E.nodeType=\'"+ oNode.getNodeType()+"\'").toString());


	  			String strNewCode = "";
	  			String hqlStr="";
	  			while(true)
	  			{
  						strNewCode = "N"+nCount;
  						hqlStr="select count(*) from RemoteNode as E where E.nodeType=\'"+ oNode.getNodeType()+"\' and  E.code=\'"+strNewCode	+"\' and E.id !=\'" + oNode.getId()+"\'";

	  					if( Integer.parseInt (getDao().findCountByHQL(hqlStr).toString() )==0) {

	  						break;
	  					}
	  					else
	  					{
	  						nCount++;
	  					}


	  			}

	  			oNode.setCode(strNewCode);
	  		}

		  if ( Integer.parseInt(dao.findCountByHQL("select count(*) from RemoteNode as P where P.code=\'"+ oNode.getCode()+"\'  and P.id !=\'"+oNode.getId() +"\' and P.nodeType=\'"+ oNode.getNodeType()+"\'").toString() )  > 0)
	        {
	      	return  OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_638")+"" + oNode.getCode() + ""+LangHelper.getMessage("auto_1441")+"");
	        }

		return  OperResult.CreateResult(OperResult.Success,oNode.getCode());
	}
private RemoteNodeDao remoteNodeDao;
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public   JSONObject queryRemoteNode(HttpServletRequest request) {

	List<DataRow> dataRows = new ArrayList<DataRow>();
	int nTotalCount = queryRemoteNodeInner(request,dataRows);

	DataTable oTable = TableHelper.CreateTable(request);

	for(DataRow iter : dataRows)
	{
		DataRow  oRow = oTable.newRow();
		oRow.setValue("id",  iter.getValue("id") );
		oRow.setValue("name",   iter.getValue("name"));
		oRow.setValue("code",  iter.getValue("code") );
		oRow.setValue("url",  iter.getValue("url") );
		oRow.setValue("remark", iter.getValue("remark") );
		oRow.setValue("timeout", iter.getValue("timeout") );
		oRow.setValue("ip", iter.getValue("ip") );
		oRow.setValue("online", iter.getValue("online") );//网页是否在线
		oRow.setValue("autoCloseOTS", iter.getValue("autoCloseOTS") );
		oRow.setValue("oper", iter.getValue("oper") );
		//权限判断
		oTable.addRow(oRow);
	}
	return   TableHelper.createJsonFromTable(request, oTable, nTotalCount);
}
	public RemoteNodeDao getRemoteNodeDao() {
		return remoteNodeDao;
	}
	@Autowired
	public void setRemoteNodeDao(RemoteNodeDao remoteNodeDao) {
		this.remoteNodeDao = remoteNodeDao;
	}
	 @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject delNode(HttpServletRequest request) {
		// TODO Auto-generated method stub
		 JSONObject oRet = new JSONObject();
		 JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
		 for(int i=0; i<ids.size(); ++i)
		 {
			 RemoteNode node=dao.findById(ids.get(i).toString(), RemoteNode.class);
			 oRet.put(node.getCode(),node.getName());
			 if (!node.getReserveList().isEmpty()) {
				 Iterator<RemoteNodeReserve> iterator = node.getReserveList().iterator();
				 while (iterator.hasNext()) {
					 RemoteNodeReserve remoteNodeReserve = iterator.next();
					 iterator.remove();
					 remoteNodeReserve.setOwner(null);
					 dao.delete(remoteNodeReserve);
				 }
			 }
			 dao.delete(node);
		 }
		 return oRet;
	}
	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public Object initJobTask() {
		List<JobTaskBase> oList=new ArrayList<JobTaskBase>();

		if(GlobalInfo.getIsBblStation()){
			oList.add(new SynBNLScoreJobTask(dao,this.mediator));
		}
 		return oList;

	}
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}
	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE)
	public JSONObject acceptRemoteHeartPackage(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			synchronized(CommonHelper.lock)
			{
				//获取远程心跳包，禁用某一入口
 				String codes=request.getParameter("Codes");
				String activity=request.getParameter("Activity");

				String[] codesStrings=codes.split(",");
				String params="";
				for (String code : codesStrings) {

					if(params.isEmpty()) {
						params+=" code= \'" + code + "\' ";
					}else {
						params+="or code = \'" + code + "\' ";
					}

				}
				params="where nodeType='1' and ("+params+")";
				List<RemoteNode> nodeList=dao.findByHQL(session, "from RemoteNode " + params, RemoteNode.class);

				for (RemoteNode remoteNode : nodeList) {
					//获取是否活跃标志位
					if(activity!=null&&activity.toLowerCase().equals("true")) {
						remoteNode.setActivityState(true);
					}else {
						remoteNode.setActivityState(false);
					}
					remoteNode.setLastUpdateTime(new Timestamp(System.currentTimeMillis()));
				}

				// 培训记录，浏览时长
				String remoteRecordId = this.mediator.addOrEditRemoteRecord(session, request);

				try {
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();
					logger.error("acceptRemoteHeartPackage transaction  error : "+ep.getMessage());
					return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1652"));
				}

				return  OperResult.onlyCreateResult(OperResult.Success, remoteRecordId);
			}
		}catch (Exception e) {
			logger.error("acceptRemoteHeartPackage error : "+e.getMessage());
		}

		return  OperResult.onlyCreateResult(OperResult.Failed,"");
	}
	public JSONObject checkActivityState(HttpServletRequest request) {
		String id=request.getParameter("id");
		RemoteNode node=dao.findById(id, RemoteNode.class);

		//判断是否是否超过失效时间
		Double timeOut=node.getTimeout();
		if(timeOut == null) {
			timeOut=(double) 15;//默认十五分钟
		}

		Timestamp lastTime=node.getLastUpdateTime();
		boolean overCut =false;//超过间隔
		if(lastTime == null) {
			overCut=true;
		}else {
			//间隔时间
			if( (System.currentTimeMillis() -lastTime.getTime()) > timeOut*60*1000) {
				overCut=true;
			}
		}



		if(node.getActivityState()!=null&&node.getActivityState() && !overCut) {
			return  OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("l_0008"));
		}
		return  OperResult.onlyCreateResult(OperResult.Success,node.getName());
	}


	public JSONObject queryJumpServerNode(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);

		JSONObject data = queryJumpServerNodeInner(request);

		JSONArray osArray=data.getJSONArray("records");

		for (int i = 0; i < osArray.size(); i++) {

			DataRow oRow = oTable.newRow();

			JSONObject aJson=osArray.getJSONObject(i);

			oRow.setValue("id",aJson.get("id"));

			oRow.setValue("name",aJson.get("name"));

			oRow.setValue("code",aJson.get("code"));

			oRow.setValue("rtype",aJson.get("rtype"));

			oRow.setValue("rip",aJson.get("rip"));

			oRow.setValue("rport",aJson.get("rport"));

			oRow.setValue("raddress",aJson.get("raddress") != null ? aJson.get("raddress")  : "");

			oRow.setValue("wrtype",aJson.get("wrtype"));

			oRow.setValue("wrip",aJson.get("wrip"));

			oRow.setValue("wrport",aJson.get("wrport"));

			oRow.setValue("waddress",aJson.get("waddress") != null ? aJson.get("waddress") : "");

			oRow.setValue("remark",aJson.get("remark"));

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, data.getInteger("total"));
	}

	public JSONObject queryJumpServerNodeInner(HttpServletRequest request) {

		JSONObject returnObj = new JSONObject();

		JSONArray records = new JSONArray();
		// 根据权限过滤科目
		int nTotalCount = 0;

		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);//需要的数量
		nStartIndex = TableHelper.parseStartIndex(request );

		List<String> oFitlerList = new ArrayList<String>();
		if(request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty() )
		{
			oFitlerList.add("R.code like \'%" + request.getParameter("code")  +"%\'");
		}
		if(request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty() )
		{
			oFitlerList.add("R.name like \'%" + request.getParameter("name") + "%\'");
		}

		String order = "";
		if(request.getParameter("sidx").toString().equals( "name"))
		{
			order = " order by R.name " + request.getParameter("sord").toString();
		}
		if(request.getParameter("sidx").toString().equals(  "code"))
		{
			order = " order by R.code " + request.getParameter("sord").toString();
		}
		if(request.getParameter("sidx").toString().equals(  "rip"))
		{
			order = " order by R.rip " + request.getParameter("sord").toString();
		}
		if(request.getParameter("sidx").toString().equals(  "rport"))
		{
			order = " order by R.rport " + request.getParameter("sord").toString();
		}
		if(request.getParameter("sidx").toString().equals(  "remark"))
		{
			order = " order by R.remark " + request.getParameter("sord").toString();
		}

		List<JumpServerNode> oRemoteNodeList =dao.findByHQL("from JumpServerNode as R " + TableHelper.buildfilter(oFitlerList, true)+  order,JumpServerNode.class , nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt( dao.findCountByHQL("select count(*) from JumpServerNode as R  "+ TableHelper.buildfilter(oFitlerList, true)  ).toString());

		for(JumpServerNode iter : oRemoteNodeList)
		{
			JSONObject oRow = new JSONObject();


			oRow.put("id",  iter.getId() );
			oRow.put("name",  iter.getName());
			oRow.put("code",  iter.getCode() );
			oRow.put("rtype",  iter.getRequestType() != null ? iter.getRequestType() : "0" );
			oRow.put("rip",  iter.getRip());
			oRow.put("rport", iter.getRport());

			if( StringUtils.isNotBlank( iter.getRip())){
				String raddress="";

				if(iter.getRequestType() != null &&  iter.getRequestType() == 1){
					raddress="https";
				}else{
					raddress="http";
				}
				oRow.put("raddress", raddress+"://"+iter.getRip()+":"+ iter.getRport());
			}


			oRow.put("wrtype",  iter.getWebRequestType() != null ? iter.getWebRequestType() : "0" );
			oRow.put("wrip",  iter.getWebRip());
			oRow.put("wrport", iter.getWebPort());

			if( StringUtils.isNotBlank( iter.getWebRip())){
				String waddress="";

				if(iter.getWebRequestType() != null &&  iter.getWebRequestType() == 1){
					waddress="https";
				}else{
					waddress="http";
				}
				oRow.put("waddress", waddress+"://"+iter.getWebRip()+":"+ iter.getWebPort());
			}
			oRow.put("remark", iter.getRemark());
			records.add(oRow);
		}
		returnObj.put("records", records);
		returnObj.put("total", nTotalCount);

		return   returnObj;
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditJumpServerNode(HttpServletRequest request ) {

 		JumpServerNode oNode = null;
		if(request.getParameter("id") == null)
		{
			oNode = new JumpServerNode();
			oNode.setId(UUID.randomUUID().toString());
 		}
		else
		{
			oNode = dao.findById(request.getParameter("id").toString(),JumpServerNode.class);
		}
		String nodeName = request.getParameter("name").toString();
		if(StringUtils.isBlank(nodeName)){
			return  OperResult.onlyCreateResult(OperResult.Failed," The name of node can not be empty");
		}
		oNode.setName(nodeName);

		oNode.setCode(request.getParameter("code").toString());
		String rtype=request.getParameter("rtype");
		if(rtype != null && !rtype.isEmpty() && rtype.matches("^\\d+$") ) {//整数
			oNode.setRequestType(Integer.valueOf(rtype));
		}else {
			oNode.setRequestType(0);
		}

		String rip = request.getParameter("rip");
		if(StringUtils.isBlank(rip)){
			return  OperResult.onlyCreateResult(OperResult.Failed," The IP address of  jump server can not be empty");
		}
		oNode.setRip(rip);

		String port=request.getParameter("rport");
		if(port != null && !port.isEmpty()) {
			oNode.setRport(port);
		}else {
			oNode.setRport("8080");
		}


		String wrtype=request.getParameter("wrtype");
		if(wrtype != null && !wrtype.isEmpty() && wrtype.matches("^\\d+$") ) {//整数
			oNode.setWebRequestType(Integer.valueOf(wrtype));
		}else {
			oNode.setWebRequestType(0);
		}

		String wrip = request.getParameter("wrip");
		if(StringUtils.isBlank(wrip)){
			return  OperResult.onlyCreateResult(OperResult.Failed," The IP address of  web server can not be empty");
		}
		oNode.setWebRip(wrip);

		String wport=request.getParameter("wrport");
		if(wport != null && !wport.isEmpty()) {
			oNode.setWebPort(wport);
		}else {
			oNode.setWebPort("8080");
		}

		oNode.setRemark(request.getParameter("remark").toString());

		if(request.getParameter("id") == null)
		{
			dao.save(oNode);
		}
		else
		{
			dao.update(oNode);
		}

		if(oNode.getCode().isEmpty())
		{
			int nCount   =Integer.parseInt ( getDao().findCountByHQL("select count(*) from JumpServerNode as E ").toString());


			String strNewCode = "";
			String hqlStr="";
			while(true)
			{
				strNewCode = "R"+nCount;
				hqlStr="select count(*) from JumpServerNode as E where E.code=\'"+strNewCode	+"\' and E.id !=\'" + oNode.getId()+"\'";

				if( Integer.parseInt (getDao().findCountByHQL(hqlStr).toString() )==0) {

					break;
				}
				else
				{
					nCount++;
				}


			}

			oNode.setCode(strNewCode);
		}

		if ( Integer.parseInt(dao.findCountByHQL("select count(*) from JumpServerNode as P where P.code=\'"+ oNode.getCode()+"\'  and P.id !=\'"+oNode.getId() +"\'").toString() )  > 0)
		{
			return  OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_638")+"" + oNode.getCode() + ""+LangHelper.getMessage("auto_1441")+"");
		}

		return  OperResult.CreateResult(OperResult.Success);

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject delJumpServerNode(HttpServletRequest request) {

		JSONObject oRet = new JSONObject();
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
		for(int i=0; i<ids.size(); ++i)
		{
			JumpServerNode node =dao.findById(ids.get(i).toString(),JumpServerNode.class);
			dao.delete( node);
		}
		return oRet;
	}
	@Transactional
	public JSONObject getPushAuth(HttpServletRequest request) {
		//判断用户权限
		JSONObject oRet = new JSONObject();
		oRet.put("isMainPusher", mediator.hasAuthority("pushAuth"));
		return oRet;
	}
	@Transactional
	public JSONObject createRoom(HttpServletRequest request) {
		//判断用户权限
		JSONObject oRet = new JSONObject();
		if(redis.get(request.getParameter("name"))!=null) {
			oRet.put("error", "exist");
		}else {
			redis.set(request.getParameter("name"), GlobalInfo.getUserInfo(), RedisStringUtil.ONEDAY);
		}
		oRet.put("severAddress", GlobalInfo.getXmppServeerAddress());
		return oRet;
	}
	@Transactional
	public JSONObject getRoomState(HttpServletRequest request) {
		//判断用户权限
		JSONObject oRet = new JSONObject();
		if(redis.get(request.getParameter("name"))==null) {
			oRet.put("error", "unExist");
		}
		oRet.put("severAddress", GlobalInfo.getXmppServeerAddress());
		return oRet;
	}

	public JSONObject selRemoteNode(HttpServletRequest request) {
		List<RemoteNode> oRemoteNodeList = remoteNodeDao.findByHQL("from RemoteNode");
		JSONObject respon = new JSONObject();
		JSONArray resAry = new JSONArray();
		long currentTime = System.currentTimeMillis();
		for (RemoteNode iter : oRemoteNodeList) {
			JSONObject oRow = new JSONObject();
			oRow.put("id", iter.getId());
			oRow.put("name", iter.getName());
			oRow.put("code", iter.getCode());
			oRow.put("url", iter.getUrl());
			oRow.put("remark", iter.getRemark());
			oRow.put("timeout", iter.getTimeout() == null ? 15 : iter.getTimeout());

			// 判断是否是否超过失效时间
			Double timeOut = iter.getTimeout();
			if (timeOut == null) {
				timeOut = (double) 15;// 默认十五分钟
			}
			Timestamp lastTime = iter.getLastUpdateTime();
			boolean overCut = false;// 超过间隔
			if (lastTime == null) {
				overCut = true;
			} else {
				// 间隔时间
				if ((currentTime - lastTime.getTime()) > timeOut * 60 * 1000) {
					overCut = true;
				}
			}
			oRow.put("oper", iter.getActivityState() != null ? iter.getActivityState() && !overCut : false);

			resAry.add(oRow);
		}
		respon.put("items", resAry);
		respon.put("code", 200);
		return respon;
	}

	/*
	 * 获取空闲状态的虚拟机
	 * */
	public   JSONObject queryFreeRemoteNode(JSONObject param) {
		String type= "1";
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("R.nodeType = \'"+type+"\' ");

		String codeStr="";
		JSONArray arr = param.get("tcodes") != null ?  param.getJSONArray("tcodes") : new JSONArray();

		for(int i=0 ; i<arr.size() ;i++) {
			String  temp =arr.getString(i);
			if(codeStr.isEmpty())
			{
				codeStr = "\'" + temp+"\'";
			}
			else
			{
				codeStr += ",\'" +temp+"\'";
			}
		}
		if(!codeStr.isEmpty()) {
			String fromType = param.getString("type") ;
			if(fromType.equals("forteacher")) {
				oFitlerList.add("R.code in ("+codeStr+") ");
			}else {
				oFitlerList.add("R.code not in ("+codeStr+") ");
			}
		}

		boolean needFree =param.get("needFree") != null ? param.getString("needFree").equals("1"): true;//控制是否空闲状态的虚拟机

		List<RemoteNode> oRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true));

		JSONArray freeOTSNodeArr= new JSONArray();
		long currentTime =System.currentTimeMillis();
		for(RemoteNode iter : oRemoteNodeList)
		{
			JSONObject oRow= new JSONObject();
			oRow.put("id",  iter.getId() );
			oRow.put("name",  iter.getName());
			oRow.put("code",  iter.getCode() );
			oRow.put("url",  iter.getUrl() );
			oRow.put("remark", iter.getRemark());
			oRow.put("timeout", iter.getTimeout() == null ?  15 : iter.getTimeout());

			//判断是否是否超过失效时间
			Double timeOut=iter.getTimeout();
			if(timeOut == null) {
				timeOut=(double) 15;//默认十五分钟
			}

			Timestamp lastTime=iter.getLastUpdateTime();
			boolean overCut =false;//超过间隔
			if(lastTime == null) {
				overCut=true;
			}else {
				//间隔时间
				if( ( currentTime-lastTime.getTime()) > timeOut*60*1000) {
					overCut=true;
				}
			}
			boolean state= iter.getActivityState()!=null?iter.getActivityState() && !overCut:false;
			oRow.put("oper",state);
			if(needFree) {
				if(!state) {
					freeOTSNodeArr.add(oRow);//需要对结果添加缓存，避免空闲状态的虚拟机被多次查询后，同时占用空闲虚拟机
				}
			}else {
				freeOTSNodeArr.add(oRow);
			}
		}

		JSONObject data = new JSONObject();
		data.put("data", freeOTSNodeArr);
		return   data;
	}

	/*
	 * 获取空闲状态的虚拟机
	 * */
	public   JSONObject getFreeRemoteNode(HttpServletRequest request) {

		//forstudent:获取学员站 ,forteacher：获取教师站
		String type =StringUtils.isNotBlank(request.getParameter("type"))  ? request.getParameter("type") : "forStudent";

		String codes=GlobalInfo.getOtsTeacherCode();
		String[] codesArr=codes.split(",");
		JSONArray parmArr=new JSONArray();
		for(String code : codesArr) {
			if(!code.isEmpty()) {
				parmArr.add(code);
			}
		}

		if(type.equals("forStudent")) {
			JSONObject paramObj = new JSONObject();
			paramObj.put("tcodes",parmArr);
			paramObj.put("type","forstudent");
			JSONObject dataObj  = queryFreeRemoteNode(paramObj);
			JSONArray allData=dataObj.getJSONArray("data");
			for(int i= 0; i<allData.size();i++) {

				JSONObject row= allData.getJSONObject(i);
				String qkey="getFreeRemoteNode_"+row.getString("id");
				if(this.redisStringUtil.get(qkey) == null) {
					JSONObject result = new JSONObject();
					result.put("url", CommonHelper.getRealIPAddress( request ,row.getString("url")));//这里的一台远程跳转服务器的IP地址可能有多个，需要配置nginx服务，统一采用一个IP地址进行转发
					this.redisStringUtil.set(qkey,"1",RedisUtilBase.ONEMINUTE);//添加一分钟的缓存时间
					return result;
				}

			}

		}else {//获取教师机
			JSONObject paramObj = new JSONObject();
			paramObj.put("type","forteacher");
			paramObj.put("tcodes",parmArr);
			paramObj.put("needFree",0);
			JSONObject dataObj  = queryFreeRemoteNode(paramObj);
			JSONArray allData=dataObj.getJSONArray("data");
			for(int i= 0; i<allData.size();i++) {//只返回一个教师站的地址
				JSONObject row= allData.getJSONObject(i);
				JSONObject result = new JSONObject();
				result.put("url", CommonHelper.getRealIPAddress( request ,row.getString("url")));
				return result;
			}
		}

		JSONObject data = new JSONObject();
 		return   data;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject batchUpdateRemotePreUrl(HttpServletRequest request) {

		String preUrl =request.getParameter("preUrl");
		if (StringUtils.isBlank(preUrl)) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0472"));
		}

		if(StringUtils.isNotBlank(preUrl) && StringUtils.isNotBlank(request.getParameter("ids"))  && (preUrl.startsWith("https://") || preUrl.startsWith("http://")) ) {

			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());

			if(preUrl.endsWith("//")) {
				preUrl =preUrl.substring(0,preUrl.lastIndexOf("//"));
			}else	if(preUrl.endsWith("/")) {
				preUrl =preUrl.substring(0,preUrl.lastIndexOf("/"));
			}

			String type= "1";
			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add("R.nodeType = \'"+type+"\' ");

			String remote_ids = "";
			for(int i=0 ; i<ids.size(); i++) {
				if (remote_ids.isEmpty()) {
					remote_ids += "\'" + ids.getString(i) + "\'";
				} else {
					remote_ids += ",\'" + ids.getString(i) + "\'";
				}
			}
  			oFitlerList.add("R.id in (" + remote_ids + ")");

	         List<RemoteNode> oRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true));
			try {
				 for(RemoteNode node : oRemoteNodeList) {

					 URI oldUri = new URI(node.getUrl());
					 URI newUri = new URI(preUrl);
					 URI replacedUri = new URI(
							 newUri.getScheme() != null ? newUri.getScheme() : oldUri.getScheme(),
							 null,
							 newUri.getHost() != null ? newUri.getHost() : oldUri.getHost(),
							 newUri.getPort() != -1 ? newUri.getPort() : oldUri.getPort(),
							 oldUri.getPath(),
							 oldUri.getQuery(),
							 oldUri.getFragment()
					 );
					 node.setUrl(replacedUri.toString());
				 }
			} catch (URISyntaxException e) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0472"));
			}
		}else {
			return  OperResult.CreateResult(OperResult.Failed);
		}


		return  OperResult.CreateResult(OperResult.Success);
	}

	public void getCloudIdByCode(Session oSession,Set<String> userCloudSet,JSONArray cloudIDSet) {


		if(userCloudSet == null) {
			return;
		}

		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("R.nodeType = '1' ");

		if(userCloudSet.size() != 0) {
			String nodes="";
			for (String  code : userCloudSet) {
				if(nodes.isEmpty()) {
					nodes+="\'" + code + "\'";
				}else {
					nodes+=",\'" + code + "\'";
				}

			}
			oFitlerList.add("R.code in  (" + nodes + ")");
		}

		List<RemoteNode> oRemoteNodeList =   remoteNodeDao.findByHQL(oSession,"from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true));

		for(RemoteNode node : oRemoteNodeList){

			JSONObject obj = new JSONObject();
			obj.put("id",  UUID.randomUUID().toString().replace("-", ""));
			obj.put("nodeid", node.getId());
			obj.put("name", node.getName());

			cloudIDSet.add(obj);
		}
	}
	public ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException {

		ServletContext servletContext = request.getServletContext();
 		String fileName="cloud_training_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String realPath = servletContext.getRealPath("/remoteLoginWeb/template/"+fileName);//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment", fileName);
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);

	}
	public ResponseEntity<byte[]> exportCloudTrainingDataFile(HttpServletRequest request) throws IOException {

		List<List<Object>> list = new ArrayList<List<Object>>();
		List<DataRow> dataRows = new ArrayList<DataRow>();
		 queryRemoteNodeInner(request,dataRows);

		for(DataRow iter : dataRows)
		{
			List<Object> li = new ArrayList<Object>();
			li.add( iter.getValue("name"));
			li.add( iter.getValue("code"));
			li.add( iter.getValue("ip"));
			li.add( iter.getValue("url"));
			li.add( iter.getValue("timeout"));
			Integer ds = (Integer) iter.getValue("autoCloseOTS");
			li.add( ds.equals(1) ? LangHelper.getMessage("auto_676") :  LangHelper.getMessage("auto_677") );
			li.add( iter.getValue("remark"));
			list.add(li);
		}

		//3:读取文件模板，并写入数据，保存到指定位置
		String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的上传目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();//创建目录包括父目录
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
		ServletContext servletContext = request.getServletContext();
		String fileName="cloud_training_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/remoteLoginWeb/template/"+fileName);//得到文件所在位置
		String destPath=new File(exfilePath,exfileName).getAbsolutePath();
		ExportExcelUtil.readTempleAndSave(templatePath,list,destPath);

		//4:读取指定位置的文件流到本地
		//String fileName="user_export.xlsx";
		HttpHeaders headers = new HttpHeaders();
		File file = new File(exfilePath,exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		headers.setContentDispositionFormData("attachment", fileName);
		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
		//5:删除文件
		try{
           File destFile =new File(exfilePath,exfileName);
           destFile.delete();
       }catch(Exception e){
           e.printStackTrace();
           return null;
       }
		return response;
	}

	public   Integer queryRemoteNodeInner(HttpServletRequest request,List<DataRow> dataRows) {
		// 根据权限过滤科目
		int nTotalCount = 0;
		String type= request.getParameter("type");
		String authType = request.getParameter("aType");
		boolean  needChange = request.getParameter("needChange") != null ? Boolean.valueOf(request.getParameter("needChange")) : false;

		List<RemoteNode> nodeList=new ArrayList<RemoteNode>();
		if (authType != null && authType.equals("forRemote")) {
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();//[{data:[{"nodeid":""}]}]
			if(type.equals("1"))
			{
				//这里可能存在权限更新不实时，导致查询出来的结果不是准确的结果
				Set<String> nodeCodeSet =new HashSet<String>();
				this.mediator.getAuthoritySaasInfo(nodeCodeSet);//云培训

				JSONArray cloudIDArray = new JSONArray();//[{"nodeid":""}]
				if(nodeCodeSet != null && nodeCodeSet.size() > 0) {
					getCloudIdByCode(remoteNodeDao.getSession(),nodeCodeSet,cloudIDArray);
				}

				boolean has =mediator.hasAuthority("Remote_200015");
				if(has){//判断是否包含云培训权限
					this.mediator.getAuthorityInfo("Remote_200015", oParamList);//云培训
				}
				Set<String> nodeIdSet = new HashSet<String>();

				for (int i = 0; i < oParamList.size(); ++i) {
					JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
					if(oAry != null)
					{
						for (Object object : oAry) {
							JSONObject oTemp = (JSONObject) object;

							String nodeIds = oTemp.getString("nodeid");
							if(StringUtils.isNotBlank(nodeIds)) {
								nodeIdSet.add(nodeIds);
							}
						}
					}
				}

				for (int i = 0; i < cloudIDArray.size(); ++i) {
					JSONObject obj = cloudIDArray.getJSONObject(i);
					String nodeIds = obj.getString("nodeid");
					if(StringUtils.isNotBlank(nodeIds)) {
						nodeIdSet.add(nodeIds);
					}
				}

				if(!has && cloudIDArray.size() == 0) {//没有云培训的权限，且saas云培训的权限为空，则不显示
					return    0;//没有进入云培训的权限则显示空的列表
				}

				oParamList = new ArrayList<JSONObject>();
				JSONObject dataObj = new JSONObject();

				JSONArray dataArr =new JSONArray();
				for(String nodeid : nodeIdSet ) {
					JSONObject obj = new JSONObject();
					obj.put("nodeid", nodeid);
					dataArr.add(obj);
				}
				if(dataArr.size() > 0) {
					dataObj.put("data", dataArr.toJSONString());
					oParamList.add(dataObj);
				}

			}
			else {
				this.mediator.getAuthorityInfo("Remote_200016", oParamList);//工厂
			}
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry != null)
				{
					for (Object object : oAry) {
						JSONObject oTemp = (JSONObject) object;
						RemoteNode node =remoteNodeDao.findById(oTemp.getString("nodeid"));
						if(node != null){
							nodeList.add(node);
						}
					}
				}
			}
		}
//		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex =  TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		List<String> oFitlerList = new ArrayList<String>();
		if(request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty() )
		{
			oFitlerList.add("R.code like \'%" + request.getParameter("code")  +"%\'");
		}
		if(request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty() )
		{
			oFitlerList.add("R.name like \'%" + request.getParameter("name") + "%\'");
		}
		if(request.getParameter("ip") != null && !request.getParameter("ip").toString().isEmpty() )
		{
			oFitlerList.add("R.studentIP like \'%" + request.getParameter("ip") + "%\'");
		}
		if(nodeList.size()!=0) {
			String nodes="";
			for (RemoteNode remote : nodeList) {
				if(nodes.isEmpty()) {
					nodes+="\'" + remote.getId() + "\'";//" employee.id=\'"+userId+"\'";
				}else {
					nodes+=",\'" + remote.getId() + "\'";
				}

			}
			oFitlerList.add("R.id in  (" + nodes + ")");
		}
		String queryType= StringUtils.isNotBlank( request.getParameter("type")) ? request.getParameter("type") : "1";
		oFitlerList.add("R.nodeType = \'" + queryType +"\'");
		String order = "";
		if(request.getParameter("sidx").toString().equals( "name"))
		{
			order = " order by R.name " + request.getParameter("sord").toString();
		}
//		if(request.getParameter("sidx").toString().equals(  "code"))
//		{
//			order = " order by R.code " + request.getParameter("sord").toString();
//		}
		List<RemoteNode> oQueryRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true)+  order);
		nTotalCount = Integer.parseInt( remoteNodeDao.findCountByHQL("select count(*) from RemoteNode as R  "+ TableHelper.buildfilter(oFitlerList, true)  ).toString());
		/*if(nodeList.size()!=0) {
	        	 oRemoteNodeList=nodeList;
	        	 nTotalCount=oRemoteNodeList.size();
	         }
	         else {
	        	 nTotalCount = Integer.parseInt( remoteNodeDao.findCountByHQL("select count(*) from RemoteNode as R  "+ TableHelper.buildfilter(oFitlerList, true)  ).toString());
			 }*/

		List<RemoteNode> oRemoteNodeTList =oQueryRemoteNodeList != null ? oQueryRemoteNodeList.stream().collect(Collectors.toList()) : new ArrayList<RemoteNode>() ;

		if(StringUtils.isBlank(request.getParameter("sidx")) || request.getParameter("sidx").equals("code")){
			Comparator<RemoteNode> qComparator =new Comparator<RemoteNode>() {
				@Override
				public int compare(RemoteNode r1, RemoteNode r2) {
					String s1 = r1.getCode();
					String s2 = r2.getCode();
					// 提取字母部分和数字部分
					String letters1 = s1.replaceAll("[^A-Za-z]", "");
					String letters2 = s2.replaceAll("[^A-Za-z]", "");

					String numberStr1= s1.replaceAll("[^0-9]", "");
					String numberStr2= s2.replaceAll("[^0-9]", "");

					int num1 = numberStr1.isEmpty() ? 0 :  Integer.parseInt(numberStr1);
					int num2 = numberStr2.isEmpty() ? 0 :  Integer.parseInt(numberStr2);

					// 首先比较字母部分
					int letterComparison = letters1.compareTo(letters2);
					if (letterComparison != 0) {
						return letterComparison;
					}

					// 如果字母部分相同，则比较数字部分
					return Integer.compare(num1, num2);
				}
			};



			if(StringUtils.isNotBlank(request.getParameter("sord")) &&  request.getParameter("sord").equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}

			oRemoteNodeTList.sort(qComparator);

		}

		List<RemoteNode> oRemoteNodeList = new ArrayList<RemoteNode>();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < oRemoteNodeTList.size(); ++i) {
			oRemoteNodeList.add(oRemoteNodeTList.get(i));
		}


		long currentTime =System.currentTimeMillis();


		Map<String,String> maps= new HashMap<String,String>();
		String currentRequestPre ="";
		if(needChange){
			//获取当前请求的请求协议，请求ip，请求端口，与远程跳转服务中的配置进行匹配，如果匹配则将学员站虚拟机中的地址换成远程跳转服务器的地址
			currentRequestPre = CommonHelper.getServerScheme(request) //当前链接使用的协议
					+"://" + request.getServerName()//服务器地址
					+ ":" + CommonHelper.getServerPort(request); //端口号

			Map<String, Object> planRequestMap=new HashMap<String, Object>();
			planRequestMap.put("querycolumn","['id','name','code','rtype','rip','rport','wrtype','wrip','wrport','raddress','waddress','remark']");
			planRequestMap.put("idcolumn","id");
			planRequestMap.put("page","0");
			planRequestMap.put("name",null);
			planRequestMap.put("code",null);
			planRequestMap.put("start",null);
			planRequestMap.put("end",null);
			planRequestMap.put("rows",null);
			JSONObject data = queryJumpServerNodeInner(new ParameterRequestWrapper(request, planRequestMap));
			JSONArray osArray=data.getJSONArray("records");


			for (int i = 0; i < osArray.size(); i++) {
				JSONObject aJson=osArray.getJSONObject(i);
				if(StringUtils.isNotBlank(aJson.getString("waddress"))){
					maps.put(aJson.getString("waddress"), aJson.getString("raddress"));
				}
			}
		}



		for(RemoteNode iter : oRemoteNodeList)
		{
			DataRow  oRow =new DataRow();
			oRow.setValue("id",  iter.getId() );
			oRow.setValue("name",  iter.getName());
			oRow.setValue("code",  iter.getCode() );

			String sourceUrl = iter.getUrl();
			if(needChange && maps.containsKey(currentRequestPre) && sourceUrl.indexOf("/guacamole") != -1){
				sourceUrl = maps.get(currentRequestPre)+sourceUrl.substring(sourceUrl.indexOf("/guacamole"));
			}

			oRow.setValue("url",  sourceUrl);
			oRow.setValue("remark", iter.getRemark());
			oRow.setValue("timeout", iter.getTimeout() == null ?  15 : iter.getTimeout());

			//判断是否是否超过失效时间
			Double timeOut=iter.getTimeout();
			if(timeOut == null) {
				timeOut=(double) 15;//默认十五分钟
			}

			Timestamp lastTime=iter.getLastUpdateTime();
			boolean overCut =false;//超过间隔
			if(lastTime == null) {
				overCut=true;
			}else {
				//间隔时间
				if( ( currentTime-lastTime.getTime()) > timeOut*60*1000) {
					overCut=true;
				}
			}
			String studentIP =iter.getStudentIP();

			oRow.setValue("ip", studentIP);

			oRow.setValue("autoCloseOTS", iter.getAutoCloseOTS() ? 1 : 0);

			boolean online = iter.getActivityState()!=null?iter.getActivityState() && !overCut:false;

			oRow.setValue("online", online ? 1 : 0);//网页是否在线

//			oRow.setValue("studentOnline", StringUtils.isNotEmpty(studentIP) ?  CommonHelper.isStudentOnline(mediator, studentIP) : false);//学员站是否在线

			oRow.setValue("oper", online);
			//权限判断
			dataRows.add(oRow);
		}
		return   nTotalCount;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importCloudTrainingDataFile(MultipartFile fromFile, HttpServletRequest request) {

		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();
		// 设置文件上传路径
		String filePath =GlobalInfo.getImportEmployeesFilePath();//获取文件的上传目录
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		if(!fileSuffix.equals(".xls") && !fileSuffix.equals(".xlsx")){
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1447")+"xls"+LangHelper.getMessage("auto_1448")+"xlsx"+LangHelper.getMessage("auto_684")+"");
		}
		// 判断并创建上传用的文件夹
		File file = new File(filePath);
		if (!file.exists()) {
			file.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		fileName=UUID.randomUUID() + fileSuffix;//重新设置文件名
		file = new File(filePath, fileName);
		try {
			// 写入文件
			fromFile.transferTo(file);

			//读取Excel文件
			FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
			List<List<Object>> list;
			list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);

			if(list.size() == 0){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1449")+"");
			}

			//读取完后删除文件
			try{
	            File destFile =new File(filePath, fileName);
	            destFile.delete();
	        }catch(Exception e){
	            e.printStackTrace();
	            return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1450")+"");
	        }

			//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证
			Map<String,RemoteNode>  nodeMap =new HashMap<String,RemoteNode>();//记录code和RemoteNode对象
 			List<RemoteNode> oQueryRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R where R.nodeType = '1' ");
			Set<String> checkedCodeSet = new HashSet<String>();//记录检测编号

			for(RemoteNode dep : oQueryRemoteNodeList){
				nodeMap.put(dep.getCode(), dep);
				checkedCodeSet.add(dep.getCode());
			}


			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			for(int i = 0; i< list.size();i++) {
				rowErrorMsg="";
				//获取每行数据
				String lname="";//站点名称
				String lcode="";//站点编号
				String lIPAddress="";//IP地址
				String lserver="";//服务地址
				String ltime="";//失效时间
				String lremark="";//备注

				try{

					lname=list.get(i).size() >0 ? list.get(i).get(0).toString().trim() : "";
					lcode=list.get(i).size() >1 ? list.get(i).get(1).toString().trim() : "";
					lIPAddress=list.get(i).size() >2 ? list.get(i).get(2).toString().trim() : "";
					lserver=list.get(i).size() >3 ? list.get(i).get(3).toString().trim() : "";
					ltime=list.get(i).size() >4 ? list.get(i).get(4).toString().trim() : "";

					//判断必填项是否有效，若无效则退出流程
					if(StringUtils.isBlank(lname) || StringUtils.isBlank(lserver) ){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
					}

				}catch(Exception e){
					e.printStackTrace();
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}

				if( StringUtils.isBlank(lname)){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_16")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}

				if( StringUtils.isBlank(lcode)){
					int nCount =  checkedCodeSet.size();
					String strNewCode = "";
					while(true)
					{
						strNewCode = "N"+nCount;
						if(!checkedCodeSet.contains(strNewCode) ) {
							checkedCodeSet.add(strNewCode);
							break;
						}
						else
						{
							nCount++;
						}
					}

					list.get(i).set(1, strNewCode);
				}else{
					checkedCodeSet.add(lcode);
				}

				if (StringUtils.isBlank(lIPAddress) || !CommonHelper.isValidIPV4(lIPAddress) || !lIPAddress.contains("guacamole")) {
					rowErrorMsg += "" + LangHelper.getMessage("auto_1451") + "" + (i + 3) + "" + LangHelper.getMessage("auto_1452") + ":<span style='color:#FF0000;font-weight:bold;'>" + LangHelper.getMessage("z_0472") + "</span>;&nbsp;&nbsp;";
				}

				if(StringUtils.isBlank(lserver)){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0643")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}

				if(StringUtils.isNotBlank(ltime) &&  !ltime.matches("^\\+?\\d+(\\.\\d+)?$")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0337")+"</span>"+ltime+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
				}


                if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
                	errorMsg+="<p>"+rowErrorMsg+"</p>";
                }
			}
			if(StringUtils.isNotEmpty(errorMsg)){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}

 			for(int i = 0; i< list.size();i++) {

				//获取每行数据
 				String lname=list.get(i).size() >0 ? list.get(i).get(0).toString().trim() : "";
				String lcode=list.get(i).size() >1 ? list.get(i).get(1).toString().trim() : "";
				String lIPAddress=list.get(i).size() >2 ? list.get(i).get(2).toString().trim() : "";
				String lserver=list.get(i).size() >3 ? list.get(i).get(3).toString().trim() : "";
				String ltime=list.get(i).size() >4 ? list.get(i).get(4).toString().trim() : "";
				String lautoClose=list.get(i).size() >5 ? list.get(i).get(5).toString().trim() : "";
				String lremark=list.get(i).size() >6 ? list.get(i).get(6).toString().trim() : "";

				boolean isAdd=true;//用于标识该节点是否添加到数据库还是在数据库中更新

				RemoteNode oDepartment =nodeMap.get(lcode);
				if(oDepartment != null) {//编码已存在
					isAdd=false;
				}else{//不存在
					oDepartment=new RemoteNode();
					oDepartment.setCode(lcode);
				}
				oDepartment.setName(lname);
				oDepartment.setStudentIP(lIPAddress);
				oDepartment.setUrl(lserver);
				if( StringUtils.isNotEmpty(ltime) && ltime.matches("^\\+?\\d+(\\.\\d+)?$") ) {//小数
					oDepartment.setTimeout(Double.valueOf(ltime));
				}
				oDepartment.setRemark(lremark);

 				if(StringUtils.isNotBlank(lautoClose) && ( lautoClose.equals("1") || lautoClose.equals(LangHelper.getMessage("auto_676")) )){
 					oDepartment.setAutoCloseOTS(true);
				}else{
					oDepartment.setAutoCloseOTS(false);
				}

				if(isAdd){//新加的部门
					oDepartment.setId(UUID.randomUUID().toString());
					oDepartment.setNodeType(1);
					remoteNodeDao.save(oDepartment);
 				}else{//部门已存在
 					remoteNodeDao.update(oDepartment);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}
		return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject enterRemoteStation(HttpServletRequest request) {
		String remoteCode =request.getParameter("code");
		if(StringUtils.isBlank(remoteCode)){
			return OperResult.onlyCreateResult(OperResult.Failed, "code is null");
		}

		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("R.code = \'"+remoteCode+"\'");
 		oFitlerList.add("R.nodeType = '1' ");
		List<RemoteNode> oQueryRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true));
		if(oQueryRemoteNodeList.size() == 0){
			return OperResult.onlyCreateResult(OperResult.Failed, "node doesn't exit");
		}

		RemoteNode node = oQueryRemoteNodeList.get(0);
		if (GlobalInfo.isOpenReserve()) {
			if (!node.getReserveList().isEmpty()) {
				// 获取当前时间
				Date currentTime = new Date();
				for (RemoteNodeReserve remoteNodeReserve : node.getReserveList()) {
					if (currentTime.compareTo(remoteNodeReserve.getReserveStartTime()) > 0 &&
							currentTime.compareTo(remoteNodeReserve.getReserveEndTime()) < 0 &&
							!GlobalInfo.getUserInfo().equals(remoteNodeReserve.getEmployeeId())) {
						return OperResult.CreateResult(OperResult.Failed,
								LangHelper.getMessage("x_0879") + ":" + remoteNodeReserve.getReserveStartTime() +
										" - " + remoteNodeReserve.getReserveEndTime() + LangHelper.getMessage("x_0880"));
					}
				}
			}
			// 当前时间是否被登录人员预约
			if (!node.reservedByEmployee(GlobalInfo.getUserInfo())) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0881"));
			}
		}
		JSONArray logArray=new JSONArray();
 		logArray.add("3000_58" + ","+ "3000_14" +node.getCode());
 		this.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_58",logArray.toJSONString());

 		return OperResult.onlyCreateResult(OperResult.Success,node.getCode());
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject removeRemoteStation(HttpServletRequest request) {
		String code = request.getParameter("code");
		if (StringUtils.isBlank(code)) {
			return OperResult.onlyCreateResult(OperResult.Failed, "code is null");
		}
		JSONArray logArray = new JSONArray();
		logArray.add("x_0825" + "," + "3000_14" + code);
		this.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0825", logArray.toJSONString());

		//离开时，更新 培训记录，浏览时长
		this.mediator.addOrEditRemoteRecord(dao.getSession(), request);

		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("R.code = \'"+code+"\'");
 		oFitlerList.add("R.nodeType = '1' ");
		List<RemoteNode> oQueryRemoteNodeList =   remoteNodeDao.findByHQL("from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true));
		if(oQueryRemoteNodeList.size() == 0){
			return OperResult.onlyCreateResult(OperResult.Failed, "node doesn't exit");
		}
		RemoteNode node = oQueryRemoteNodeList.get(0);

		if(StringUtils.isNotBlank(node.getStudentIP()) && CommonHelper.isValidIPV4(node.getStudentIP()) &&  node.getAutoCloseOTS()){

			String closeContent = request.getParameter("closeContent");
			String method = "closeAllProcess?type=all";
			if(StringUtils.isNotBlank(closeContent)){//支持自定义关闭软件
				/*
				 * closeVF=1&closeTrain=1&closeControlManager=1&closeOtsServer=1&closeDataCommu=1&closeVxnCommu=1&closeHmiMonitor&subProcess=notepad,vxswitchTool
				 * closeVF:vf监控
				 * closeTrain:学员站
				 * closeControlManager：虚拟控制器
				 * closeOtsServer:ots服务
				 * closeDataCommu:对点软件
				 * closeVxnCommu:VxNCommu
				 * closeHmiMonitor:HMI监控
				 * subProcess:进程，支持多个
				 * */
				method = "closeAllProcess?"+closeContent;
			}

			//发送关闭仿真服务软件的请求
			String  postURL = "http://"+ node.getStudentIP()+":"+GlobalInfo.getCloudHeartServerPort()+"/"+method;
			JSONObject param = new JSONObject();
			HttpRequestUtil.httpPost(postURL, param, true);
		}


		if(GlobalInfo.getIsBblStation()){
			//伯尼利现场，退出学员站后，更新学员伯努利的培训成绩
			Map<String, Object> data = new HashMap<String, Object>();

			data.put("type", "single");

			if(StringUtils.isBlank(node.getStudentIP())){
				return OperResult.onlyCreateResult(OperResult.Failed, "student ip is empty");
			}
			data.put("userID", GlobalInfo.getUserInfo());
			data.put("stationIP", node.getStudentIP());

			JSONObject remoteRecordJSON= this.mediator.getRemoteRecordJSON(dao.getSession(), request);

			String start = remoteRecordJSON.getString("startTime");
			if(StringUtils.isBlank(start)){
				return OperResult.onlyCreateResult(OperResult.Failed, "start time is empty");
			}
			try {
				data.put("start", CommonHelper.Paser(start, "yyyy-MM-dd HH:mm:ss").getTime());
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return OperResult.onlyCreateResult(OperResult.Failed, "start time change error");
			}
			data.put("end", CommonHelper.getNew().getTime());
 			this.mediator.sendBnlMessger(data);
		}



		return OperResult.onlyCreateResult(OperResult.Success, code);
	}


	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void InitSystemSetting() {
		RemoteNodeAdv setting=dao.findById(RemoteNodeAdv.nodeSttingId,RemoteNodeAdv.class);
		if(setting==null) {
			setting=new RemoteNodeAdv();
			setting.setId(RemoteNodeAdv.nodeSttingId);
			dao.save(setting);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateRemoteAdvInfo(HttpServletRequest request) {
		RemoteNodeAdv setting=dao.findById(RemoteNodeAdv.nodeSttingId,RemoteNodeAdv.class);
		if(setting == null){
			return OperResult.CreateResult(OperResult.Failed);
		}

		Boolean openOnlineCheck = Boolean.parseBoolean(request.getParameter("openOnlineCheck"));
		Double maxReminderTime = openOnlineCheck && StringUtils.isNotBlank(request.getParameter("maxReminderTime")) ?
				Double.parseDouble(request.getParameter("maxReminderTime")) : 0;
		Double maxNoResponseTime = openOnlineCheck && StringUtils.isNotBlank(request.getParameter("maxNoResponseTime")) ?
				Double.parseDouble(request.getParameter("maxNoResponseTime")) : 0;

		setting.setOpenOnlineCheck(openOnlineCheck);
		setting.setMaxReminderTime(maxReminderTime);
		setting.setMaxNoResponseTime(maxNoResponseTime);

		return OperResult.CreateResult(OperResult.Success);
	}

	public JSONObject selRemoteAdvSetting(HttpServletRequest request) {

		RemoteNodeAdv setting=dao.findById(RemoteNodeAdv.nodeSttingId,RemoteNodeAdv.class);
		if(setting == null){
			return OperResult.CreateResult(OperResult.Failed);
		}
		JSONObject dataObj = new JSONObject();
		dataObj.put("openOnlineCheck", setting.getOpenOnlineCheck() != null ? setting.getOpenOnlineCheck() : false);
		dataObj.put("maxReminderTime", setting.getMaxReminderTime() != null ? setting.getMaxReminderTime() : 0);
		dataObj.put("maxNoResponseTime", setting.getMaxNoResponseTime() != null ? setting.getMaxNoResponseTime() : 0);
		return OperResult.CreateResult(OperResult.Success,dataObj.toJSONString());
	}

	public JSONObject queryRemoteNodeHistory(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);

		String rid = request.getParameter("nodeId");
		if(StringUtils.isBlank(rid)){
			return TableHelper.createJsonFromTable(request, oTable, 0);
		}

		RemoteNode remoteNode = dao.findById(rid, RemoteNode.class);
		if(remoteNode == null){
			return TableHelper.createJsonFromTable(request, oTable, 0);
		}

		Map<String, Object> planRequestMap=new HashMap<>();
 		planRequestMap.put("remoteNode",remoteNode.getCode());
		JSONObject data =  this.getMediator().queryRemoteNodeHistoryInner(new ParameterRequestWrapper(request, planRequestMap), dao.getSession());

		JSONArray osArray=data.getJSONArray("records");

		for (int i = 0; i < osArray.size(); i++) {

			DataRow oRow = oTable.newRow();

			JSONObject aJson=osArray.getJSONObject(i);

			oRow.setValue("id",aJson.get("id"));

			oRow.setValue("name",aJson.get("name"));

			oRow.setValue("code",aJson.get("code"));

			oRow.setValue("startTime",  aJson.get("startTime"));

			oRow.setValue("endTime",aJson.get("endTime"));

			oRow.setValue("allTime",aJson.get("allTime"));

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, data.getInteger("total"));
	}

	/**
	 * 根据ip获取站点信息
	 * @return 学员站列表
	 */
	public JSONArray getRemoteNodeList(Session session) {
		JSONArray jsonArray = new JSONArray();
		String nodeType = "1";
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("R.nodeType = \'" + nodeType + "\'");

		List<RemoteNode> remoteNodeList = dao.findByHQL(session, "from RemoteNode as R " + TableHelper.buildfilter(oFitlerList, true), RemoteNode.class);
		if (remoteNodeList != null && !remoteNodeList.isEmpty()) {
			for (RemoteNode remoteNode : remoteNodeList) {
				jsonArray.add(remoteNode.getJSONData());
			}
		}

		return jsonArray;
	}

	/**
	 * 添加预约记录
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addRemoteNodeReserve(HttpServletRequest request) {
		if (StringUtils.isBlank(request.getParameter("remoteNodeId"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0875"));
		}
		if (StringUtils.isBlank(request.getParameter("employeeId"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0876"));
		}
		if (StringUtils.isBlank(request.getParameter("reserveStartTime"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0882"));
		}
		if (StringUtils.isBlank(request.getParameter("reserveEndTime"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0883"));
		}
		RemoteNode remoteNode = remoteNodeDao.findById(request.getParameter("remoteNodeId"));
		if (remoteNode == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0877"));
		}
		String dateFormat = "yyyy-MM-dd HH:mm:ss";
		Date reserveStartTime;
		Date reserveEndTime;
		try {
			reserveStartTime = CommonHelper.Paser(request.getParameter("reserveStartTime"), dateFormat);
			reserveEndTime = CommonHelper.Paser(request.getParameter("reserveEndTime"), dateFormat);
			if (reserveStartTime.after(reserveEndTime)) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1820"));
			}
			long diff = DateUtil.between(reserveStartTime, reserveEndTime, DateUnit.MINUTE);
			if (diff < 30) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0884"));
			}
			if (diff > 12 * 60) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0885"));
			}
			if (!remoteNode.getReserveList().isEmpty()) {
				for (RemoteNodeReserve remoteNodeReserve : remoteNode.getReserveList()) {
					if (reserveStartTime.before(remoteNodeReserve.getReserveEndTime()) &&
						reserveEndTime.after(remoteNodeReserve.getReserveStartTime())) {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0886") +
								"," + remoteNodeReserve.getReserveStartTime() + " - " +
								remoteNodeReserve.getReserveEndTime() + LangHelper.getMessage("x_0880"));
					}
				}
			}
		} catch (ParseException e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0878"));
		}
		RemoteNodeReserve remoteNodeReserve = new RemoteNodeReserve();
		remoteNodeReserve.setEmployeeId(request.getParameter("employeeId"));
		remoteNodeReserve.setEmployeeCode(request.getParameter("employeeCode"));
		remoteNodeReserve.setEmployeeName(request.getParameter("employeeName"));
		remoteNodeReserve.setOwner(remoteNode);
		remoteNodeReserve.setReserveStartTime(reserveStartTime);
		remoteNodeReserve.setReserveEndTime(reserveEndTime);
		dao.save(remoteNodeReserve);

		return OperResult.CreateResult(OperResult.Success, remoteNodeReserve.getId());
	}

	/**
	 * 批量取消预约
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteRemoteNodeReserve(HttpServletRequest request) {
		JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
		for (int i = 0; i < ids.size(); i++) {
			String id = ids.getString(i);
			RemoteNodeReserve remoteNodeReserve = dao.findById(id, RemoteNodeReserve.class);
			RemoteNode remoteNode = remoteNodeReserve.getOwner();
			remoteNode.getReserveList().remove(remoteNodeReserve);
			remoteNodeReserve.setOwner(null);
			dao.delete(remoteNodeReserve);
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 学员预约信息
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONArray queryMyReserveInfo(HttpServletRequest request) {
		JSONArray jsonArray = new JSONArray();
		List<RemoteNodeReserve> remoteNodeReserveList = dao.findByHQL(
				"from RemoteNodeReserve where employeeId = \'" + GlobalInfo.getUserInfo() + "\' order by createTime desc",
				RemoteNodeReserve.class);
		if (remoteNodeReserveList != null && !remoteNodeReserveList.isEmpty()) {
			String remoteNodeCode = request.getParameter("remoteNodeCode");
			String remoteNodeName = request.getParameter("remoteNodeName");
			for (RemoteNodeReserve remoteNodeReserve : remoteNodeReserveList) {
				RemoteNode remoteNode = remoteNodeReserve.getOwner();
				if (StringUtils.isNotBlank(remoteNodeCode)) {
					if (StringUtils.isNotBlank(remoteNode.getCode()) && !remoteNode.getCode().contains(remoteNodeCode)) {
						continue;
					}
				}
				if (StringUtils.isNotBlank(remoteNodeName)) {
					if (StringUtils.isNotBlank(remoteNode.getName()) && !remoteNode.getName().contains(remoteNodeName)) {
						continue;
					}
				}
				JSONObject jsonObject = remoteNodeReserve.getJSONData();
				jsonObject.put("remoteNodeId", remoteNode.getId());
				jsonObject.put("remoteNodeCode", StringUtils.isNotBlank(remoteNode.getCode()) ? remoteNode.getCode() : "");
				jsonObject.put("remoteNodeName", StringUtils.isNotBlank(remoteNode.getName()) ? remoteNode.getName() : "");
				jsonObject.put("remoteNodeRemark", StringUtils.isNotBlank(remoteNode.getRemark()) ? remoteNode.getRemark() : "");
				jsonArray.add(jsonObject);
			}
		}

		return jsonArray;
	}

	/**
	 * 学员机预约信息
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONArray queryRemoteNodeReserveInfo(HttpServletRequest request) {
		JSONArray jsonArray = new JSONArray();
		JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
		for (int i = 0; i < ids.size(); i++) {
			String id = ids.getString(i);
			RemoteNode remoteNode = remoteNodeDao.findById(id);
			if (remoteNode == null) {
				continue;
			}
			jsonArray.add(remoteNode.getJSONData());
		}
		
		return jsonArray;
	}

}
