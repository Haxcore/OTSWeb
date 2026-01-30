package com.supcon.otsWeb.server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.otsWeb.Domain.OTSTrainTemDao;
import com.supcon.otsWeb.Domain.VxOtsNodeDao;
import com.supcon.otsWeb.Entity.OTSReportRangeAuthority;
import com.supcon.otsWeb.Entity.OTSTrainTem;
import com.supcon.otsWeb.Entity.VxOtsNode;
import com.supcon.otsWeb.Entity.enumClass.OTSMsgType_enum;
import com.supcon.otsWeb.JobTask.impl.SynOTSScore2YSYJobTask;
import com.supcon.otsWeb.JobTask.impl.SynTeacherStationScoreJobTask;
import com.supcon.otsWeb.JobTaskReceiver.BnlTrainMessageReceiver;
import com.supcon.otsWeb.JobTaskReceiver.OTSScoreMessageReceiver;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

 
@Component
public class OtsServer implements IWebServer {

	@Autowired
	private RedisTemplate<String, String> redisTemplate;
	public IMediator mediator;
	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}
	
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	@Autowired
	private MQSender mQSender;
	
	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}
	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}
	
	public MQSender getmQSender() {
		return mQSender;
	}
	public void setmQSender(MQSender mQSender) {
		this.mQSender = mQSender;
	}
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		//if (mediator.hasAuthority("2001_OTSmgr_5")) {

		JSONObject oTrainNode = new JSONObject();
			oTrainNode.put("id", "teahcher");
			oTrainNode.put("name",  ( "2001_0"));//教师站
			oTrainNode.put("icon", "fa fa-users");

			JSONArray oTeahcherChildAry = new JSONArray();
			
//			if (mediator.hasAuthority("2001_OTSmgr_2")) {
//				JSONObject oteahcherNodeMgr = new JSONObject();
//				oteahcherNodeMgr.put("id", "teahcherMgr");
//				oteahcherNodeMgr.put("url", "otsWeb/otsNodeManger.jsp");
//				oteahcherNodeMgr.put("name",  (  "2001_1"));//服务器管理
//				oteahcherNodeMgr.put("icon", "fa fa-user-secret");
//				oTeahcherChildAry.add(oteahcherNodeMgr);
//			}
			if (mediator.hasAuthority("2001_OTSmgr_9")) {
				JSONObject oTeahcherMgr = new JSONObject();
				oTeahcherMgr.put("id", "teahcherMgr");
				oTeahcherMgr.put("name",  (  "2001_2"));//教师管理
				oTeahcherMgr.put("icon", "fa fa-user-secret");
				//oTeahcherChildAry.add(oTeahcherMgr);
			}
			JSONObject oTrainMgr = new JSONObject();
			oTrainMgr.put("id", "oTrainMgr");
			oTrainMgr.put("name",  (  "2001_3"));//培训管理
			oTrainMgr.put("icon", "fa fa-rss");

			JSONArray oTrainMgrChildAry = new JSONArray();
			oTrainMgr.put("children", oTrainMgrChildAry);
			if (mediator.hasAuthority("2001_OTSmgr_3")) {
				JSONObject oTrainStateMgr = new JSONObject();
				oTrainStateMgr.put("id", "oTrainStateMgr");
				oTrainStateMgr.put("name",  ( "2001_4"));//考试状态
				oTrainStateMgr.put("url", "otsWeb/ExamState.jsp");
				oTrainStateMgr.put("icon", "fa fa-rss");
				//oTrainMgrChildAry.add(oTrainStateMgr);
			}
			//if (mediator.hasAuthority("2001_OTSmgr_13")) {
				if(oTrainMgrChildAry.size() > 0)//节点数大于0，则添加培训管理节点
				{
					//oTeahcherChildAry.add(oTrainMgr);
				}
			//}
			JSONObject oScoreMgr = new JSONObject();
			//if (mediator.hasAuthority("2001_OTSmgr_1")) {
				oScoreMgr.put("id", "oScoreMgr");
				oScoreMgr.put("name",  (  "2001_41"));//成绩报表
				oScoreMgr.put("icon", "fa fa-rss");
				
			//}

			JSONArray oScoreMgrChildAry = new JSONArray();
		
			if(GlobalInfo.getIsBblStation()){
				// 仿真成绩查询
				if (mediator.hasAuthority("2001_OTSmgr_19")) {
					JSONObject simulationScoreQuery = new JSONObject();
					simulationScoreQuery.put("id", "simulationScoreQuery");
					simulationScoreQuery.put("name", ("x_0827"));
					simulationScoreQuery.put("icon", "fa fa-bar-chart");
					simulationScoreQuery.put("url", "otsWeb/simulationScoreQuery.jsp");
					oScoreMgrChildAry.add(simulationScoreQuery);
				}
				
			}else{
				if (mediator.hasAuthority("2001_OTSmgr_4")) {
					JSONObject oScoreQuery = new JSONObject();
					oScoreQuery.put("id", "oScoreQuery");
					oScoreQuery.put("name",  ( "2001_5"));//成绩查询
					oScoreQuery.put("url", "otsWeb/ScoreQuery.jsp");
					oScoreQuery.put("icon", "fa fa-check-square");
					oScoreMgrChildAry.add(oScoreQuery);
				}
				
				// 成绩分布
				if (mediator.hasAuthority("2001_OTSmgr_15")) {
					JSONObject oScoreAnaylzeFB = new JSONObject();
					oScoreAnaylzeFB.put("id", "oScoreAnaylzeFB");
					oScoreAnaylzeFB.put("url", "otsWeb/ScoreDistributeQuery.jsp");
					oScoreAnaylzeFB.put("name",  (  "2001_7"));//成绩分布
					oScoreAnaylzeFB.put("icon", "fa fa-rss");
					oScoreMgrChildAry.add(oScoreAnaylzeFB);
				}
				// 历史成绩对比
				if (mediator.hasAuthority("2001_OTSmgr_16")) {
					JSONObject oScoreAnaylzeHistory = new JSONObject();
					oScoreAnaylzeHistory.put("id", "oScoreAnaylzeHistory");
					oScoreAnaylzeHistory.put("name",  ( "2001_8"));//历史成绩对比
					oScoreAnaylzeHistory.put("icon", "fa fa-rss");
					oScoreAnaylzeHistory.put("url", "otsWeb/ScoreComparisons.jsp");
					oScoreMgrChildAry.add(oScoreAnaylzeHistory);
				}
				// 错题分析
				if (mediator.hasAuthority("2001_OTSmgr_17")) {
					JSONObject oScoreAnaylzeMistake = new JSONObject();
					oScoreAnaylzeMistake.put("id", "oScoreAnaylzeMistake");
					oScoreAnaylzeMistake.put("name",  (  "2001_42"));//错题统计
					oScoreAnaylzeMistake.put("icon", "fa fa-bar-chart");
					oScoreAnaylzeMistake.put("url", "otsWeb/ScoreMistakeConclusion.jsp");
					oScoreMgrChildAry.add(oScoreAnaylzeMistake);
				}
			}		
			
			JSONObject oScoreAnaylze = new JSONObject();
			oScoreAnaylze.put("id", "oScoreAnaylze");
			oScoreAnaylze.put("name",  (  "2001_6"));//成绩统计
			oScoreAnaylze.put("icon", "fa fa-paper-plane");
			JSONArray oScoreAnaylzeChildAry = new JSONArray();
			
			// 培训汇总统计
			if (mediator.hasAuthority("2001_OTSmgr_18")) {
				JSONObject otsTrainStatisticsNode = new JSONObject();
				otsTrainStatisticsNode.put("id", "otsTrainStatisticsNode");
				otsTrainStatisticsNode.put("name",  (  "z_1126"));//培训汇总统计
				otsTrainStatisticsNode.put("icon", "fa fa-bar-chart");
				otsTrainStatisticsNode.put("url", "otsWeb/otsTrainStatistics.jsp");
				oScoreMgrChildAry.add(otsTrainStatisticsNode);
			}
			oScoreAnaylze.put("children", oScoreAnaylzeChildAry);

			oScoreMgr.put("children", oScoreMgrChildAry);
			
			if(oScoreMgrChildAry.size() > 0)//有子节点才添加学习报表节点
			{
				oTeahcherChildAry.add(oScoreMgr);
			}		
			
			oTrainNode.put("children", oTeahcherChildAry);
			if(oTeahcherChildAry.size() > 0)//有子节点才添加教师站节点
			{
				oJSONArray.add(oTrainNode); //大金暂时不需要
			}	
		//}
	}
	@Override
	public AuthorityGroup init() {
	
		initOTSScore();
		
		AuthorityGroup oGroup = new AuthorityGroup();
	 
		/*{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_1");//服务器管理
			oItem1.setCode("2001_OTSmgr_2");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_1");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_68");//添加服务器
			oItem1.setCode("2001_OTSmgr_6");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_1");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_69");//编辑服务器
			oItem1.setCode("2001_OTSmgr_7");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_1");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_70");//删除服务器
			oItem1.setCode("2001_OTSmgr_8");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_1");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// 
			oItem1.setDesc("");
			oItem1.setName("2001_2");//教师管理
			oItem1.setCode("2001_OTSmgr_9");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_2");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// 
			oItem1.setDesc("");
			oItem1.setName("3000_71");//添加教师
			oItem1.setCode("2001_OTSmgr_10");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_2");
		//	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// 
			oItem1.setDesc("");
			oItem1.setName("3000_72");//编辑教师
			oItem1.setCode("2001_OTSmgr_11");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_2");
		//	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// 
			oItem1.setDesc("");
			oItem1.setName("3000_73");//删除教师
			oItem1.setCode("2001_OTSmgr_12");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_2");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
	 
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_4");//考试状态
			oItem1.setCode("2001_OTSmgr_3");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_4");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// 
			oItem1.setDesc("");
			oItem1.setName("3000_74");//停止考试
			oItem1.setCode("2001_OTSmgr_14");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_4");
			//oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		/*{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //新建权限项
			oItem1.setDesc("");
			oItem1.setName("2001_OTSmgr_ReportRangeMgr");//成绩报表
			oItem1.setCode("2001_OTSmgr_1");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_OTSmgr_ReportRangeMgr");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}*/		
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_5");//成绩查询
			oItem1.setCode("2001_OTSmgr_4");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_5");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_7");//成绩分布
			oItem1.setCode("2001_OTSmgr_15");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_7");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_8");//历史成绩对比
			oItem1.setCode("2001_OTSmgr_16");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_8");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new OTSReportRangeAuthority();// {{ //
			oItem1.setDesc("");
			oItem1.setName("2001_42");//错题统计
			oItem1.setCode("2001_OTSmgr_17");
			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("2001_42");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("z_1126");//培训汇总统计
			oItem1.setCode("2001_OTSmgr_18");
//			oItem1.setParamurl("/mainFrame/otsWeb/userControl/otsProjectRange.jsp");//参数待设置
			oItem1.setOwner(oGroup);
		    oItem1.setPageName("z_1126");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}

		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("x_0827");
			oItem1.setCode("2001_OTSmgr_19");
//			oItem1.setParamurl("/mainFrame/otsWeb/userControl/simulationScoreQuery.jsp");//参数待设置
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0827");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		oGroup.setName("3000_TeacherStationmgr");//教师站权限
		oGroup.setDes("");
		oGroup.setId("2001");
		/////////////////
		   //oGroup = new AuthorityGroup();
		return oGroup; //大金暂时不需要
		
		 
	}
	
	//更新教师站成绩
	public void initOTSScore() {
		Map<String, Object> logData = new HashMap<String , Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();
		logData.put("data", systemData);
		logData.put("type", OTSMsgType_enum.UPDATE_SCORE_DATA.toString());
		this.getmQSender().send(OTSScoreMessageReceiver.subOTSScoreMessage, "sim", logData );

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryRemoteNode(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		if (request.getParameter("type") != null && request.getParameter("type").equals("forOtsReport"))// 考勤成绩报表
		{
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
			this.mediator.getAuthorityInfo(request.getParameter("authType"), oParamList);
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry!=null&&oAry.size()>0) {
					String serverIds="";
					for (int j = 0; j < oAry.size(); ++j) {
						JSONObject oTemp = oAry.getJSONObject(j);
						
						if(serverIds.isEmpty()) {
							serverIds+="\'" + oTemp.getString("serverid") + "\'";
						}else {
							serverIds+=",\'" + oTemp.getString("serverid") + "\'";
						}	
					}
					oFitlerList.add("R.id in ("+serverIds+")");
				}
			}
		}
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("R.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("R.name like \'%" + request.getParameter("name") + "%\'");
		}
		String order = "";
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by R.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by R.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("dep")) {
			order = " order by R.department.name " + request.getParameter("sord").toString();
		}
		List<VxOtsNode> oRemoteNodeList = vxOtsNodeDao.findByHQL(
				"from VxOtsNode as R  " + TableHelper.buildfilter(oFitlerList, true) + order, nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt(vxOtsNodeDao
				.findCountByHQL("select count(*) from VxOtsNode as R  " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		for (VxOtsNode iter : oRemoteNodeList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("ip", iter.getIp());
			oRow.setValue("remark", iter.getRemark());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject delNode(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONObject oRet = new JSONObject();
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
		for (int i = 0; i < ids.size(); ++i) {
			vxOtsNodeDao.delete(ids.get(i).toString());
		}
		this.mediator.addLog(GlobalInfo.getUserInfo(), "3000_70");
		return oRet;
	}
	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}
	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	@Autowired
	private BaseDaoNoGenericsImp dao;
	private VxOtsNodeDao vxOtsNodeDao;
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditNode(HttpServletRequest request) {
		// TODO Auto-generated method stub
		VxOtsNode oNode = null;
		if (request.getParameter("id") == null) {
			oNode = new VxOtsNode();
			oNode.setId(UUID.randomUUID().toString());
		} else {
			oNode = vxOtsNodeDao.findById(request.getParameter("id").toString());
		}
		oNode.setName(request.getParameter("name").toString());
		oNode.setCode(request.getParameter("code").toString());
		oNode.setIp(request.getParameter("ip").toString());
		oNode.setRemark(request.getParameter("remark").toString());
		
		if(oNode.getCode().isEmpty())
  		{
  			int nCount   =Integer.parseInt ( getDao().findCountByHQL("select count(*) from VxOtsNode as E ").toString());
  		 
  			
  			String strNewCode = "";
  			String hqlStr="";
  			while(true)
  			{  
						strNewCode = "O"+nCount; 
						hqlStr="select count(*) from VxOtsNode as E where    (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + oNode.getId()+"\'";
  					  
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
	 
	 
	  if ( Integer.parseInt(dao.findCountByHQL("select count(*) from VxOtsNode as P where P.code=\'"+ oNode.getCode()+"\'  and P.id !=\'"+oNode.getId() +"\'").toString() )  > 0)
        {
      	return  OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638")+"" + oNode.getCode() + ""+LangHelper.getMessage("auto_1441")+"");
        }
	  
	  
		if (request.getParameter("id") == null) {
			vxOtsNodeDao.save(oNode);
			this.mediator.addLog(GlobalInfo.getUserInfo(), "3000_68");
		} else {
			vxOtsNodeDao.update(oNode);
			this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2740");
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	public VxOtsNodeDao getVxOtsNodeDao() {
		return vxOtsNodeDao;
	}
	@Autowired
	public void setVxOtsNodeDao(VxOtsNodeDao vxOtsNodeDao) {
		this.vxOtsNodeDao = vxOtsNodeDao;
	}
	public String GetOTSServerUrl(String IP) {
		return "http://" + IP + ":1920/TranServer/";		
	}
	
	//下发给指定的ip的执行指定的方法
	public JSONObject postOTSTargetMethod(String targetIP,String method,JSONObject paramObject){
		JSONObject dataObj = HttpRequestUtil.httpPost("http://"+targetIP+":1920/TranServer/"+method, paramObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
		return dataObj;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSProject(HttpServletRequest request) {

		String authType = request.getParameter("type");
		List<String> oFitlerList = new ArrayList<String>();
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
//		String str =  CommonHelper.createParamStr(request); 
//		JSONObject  dataObj=JSONObject.parseObject( redisStringUtil.get("queryOTSProject_"+str+"_"+serverIP, RedisUtilBase.ONEDAY,
//				(dao)->{
//
//					JSONObject oJson = HttpRequestUtil.httpPost(GetOTSServerUr(serverIP) + "WebQueryProject", null, false);
//					oJson=oJson == null ? new JSONObject() : oJson;
//
//					return oJson.toJSONString();
//				}));
		
		JSONObject dataObj = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "WebQueryProject", null, false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;

		if (authType != null && authType.equals("forOtsReport"))// 过滤工程
		{
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
			this.mediator.getAuthorityInfo(request.getParameter("authType"), oParamList);
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry==null||oAry.size()==0) {
					continue;
				}
				for (Object object : oAry) {
					JSONObject oTemp = (JSONObject) object;
					String projectName = oTemp.getString("project");
					if (!projectName.equals("") && projectName != null) {
						oFitlerList.add(projectName);
					}
				}
			}
		}
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray=oArray != null ? oArray :new JSONArray();
		out: for (int i = nStartIndex; i < oArray.size() && i < nStartIndex + nRowsCount; ++i)// 过滤时分页有bug
		{
			DataRow oRow = oTable.newRow();
			Boolean addFlag = false;
			JSONObject oTemp = (JSONObject) oArray.get(i);
			String projectName = oTemp.get("name").toString();
			if (oFitlerList.size() != 0) {
				inner: for (int j = 0; j < oFitlerList.size(); j++) {
					if (oFitlerList.get(j).equals(projectName.toUpperCase().replace("LOG_", "").replace(".SCC", ""))) {
						addFlag = true;
						break;
					}
				}
			} else {
				addFlag = true;
			}
			oRow.setValue("id", i);

			//projectName = projectName.substring(0,projectName.lastIndexOf(".")).substring(projectName.indexOf("_") + 1);
			oRow.setValue("name",projectName);
			if (addFlag) {
				oTable.addRow(oRow);
			}
		}
		return TableHelper.createJsonFromTable(request, oTable, dataObj.getIntValue("total"));
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSDistributeScore(HttpServletRequest request) {
		/*String str =  CommonHelper.createParamStr(request); 
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
		
		
		String qkey="queryOTSDistributeScore_"+str+"_"+serverIP;
		String authType=request.getParameter("authType");
		
		//关联权限变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() , authType),  qkey);
		
		String updateStr= request.getParameter("needupdate");
		boolean  needUpdate=false ;
		if(updateStr != null && !updateStr.isEmpty() ) {
			needUpdate= updateStr .equals("true") ;
			
			if(needUpdate) {//更新缓存
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() , authType));
			}	
		}
		
		
		JSONObject  dataObj=JSONObject.parseObject( redisStringUtil.get(qkey, RedisUtilBase.ONEDAY,
				(dao)->{
					JSONObject oParam = new JSONObject();
					getFilterData(request,oParam);
					JSONObject oJson =  CommonHelper.BatchOTSRequest(GetOTSServerUrl(serverIP) + "WebQueryDistributeScore", oParam, false) ;

					oJson=oJson == null ? new JSONObject() : oJson;

					return oJson.toJSONString();
				}));*/
		JSONObject  dataObj= new JSONObject();
		
		//过滤
		JSONObject requestParam =new JSONObject();
		getFilterData(request, requestParam); 
		List<JSONObject>  allDataObject = CommonHelper.getAllTeachStationData(redisStringUtil, dao, dao.getSession(),null, false,requestParam);
		
		JSONArray data = new JSONArray();
		int total = allDataObject.size();
		//['0~79', '80~89', '90~94', '95~100' ];//动态配置的数组

		int p1Num = 0;
		int p2Num = 0;
		int p3Num = 0;
		int p4Num = 0;
		
		for (int i = 0; i < allDataObject.size(); i++) {
			JSONObject jObject = allDataObject.get(i); 			
 			double scorePacent=0;
			if(jObject.get("score")!=null&&jObject.get("totalScore")!=null) {
				if(jObject.getDouble("totalScore")!=0) {
					scorePacent=jObject.getDouble("score")/jObject.getDouble("totalScore");
				}
			}
			if(scorePacent < 0.8) {
				p1Num++;
			}else if(scorePacent < 0.90) {
				p2Num++;
			}else if(scorePacent < 0.95) {
				p3Num++;
			}else{
				p4Num++;
			}
		}
		
		double d1 = 0d;
		double d2 = 0d;
		double d3 = 0d;
		double d4 = 0d;
		if(total > 0) {
			d1 = (int)(p1Num*100 / total)+ 0d;
			d2 = (int)(p2Num*100 / total)+ 0d;
			d3 = (int)(p3Num*100 / total)+ 0d;
			d4 = (int)(p4Num*100 / total)+ 0d;
		}
	
		data.add(d1);
		data.add(d2);
		data.add(d3);
		data.add(d4);
		
		//归一化处理
		double s = d1+d2+d3+d4 -100;
		if(total > 0 && s != 0) {
			for (int i = 0 ; i < data.size() ; i++) {
				double curWeight= data.getDoubleValue(i);
				if(curWeight-s>0) {
					data.set(i, curWeight-s);
					break;
				}
			}
		}
				
		dataObj.put("data", data);
		dataObj.put("total", 4);
		
		return dataObj == null ? new JSONObject() : dataObj;
	}
 
	public JSONObject queryOtsScore(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray =new JSONArray();
		int totalCount=0;
		Map<String,String> resultMap =new HashMap<String,String>();
		queryOTSScoreInner(request,resultMap);
		totalCount=resultMap.get("total") != null ? Integer.valueOf(resultMap.get("total")) : 0;
		oArray= JSONArray.parseArray(resultMap.get("data"));

		for (int i = 0; i < oArray.size(); ++i) {
			DataRow oRow = oTable.newRow();
			
			JSONObject oTemp=	oArray.getJSONObject(i);
			if(oTemp.isEmpty()) {
				continue;
			}

			oRow.setValue("id", oTemp.get("id"));

			Date startTime  = oTemp.getLong("start") != null ? new Date(oTemp.getLong("start")) : null;
			Date endTime  = oTemp.getLong("end") != null ? new Date(oTemp.getLong("end")) : null;

			oRow.setValue("start", startTime != null ? CommonHelper.formatData(startTime, "yyyy-MM-dd HH:mm:ss") : "");
			oRow.setValue("end", endTime != null ? CommonHelper.formatData(endTime, "yyyy-MM-dd HH:mm:ss") : "");
//				long diffInMilliSeconds = Math.abs(endTime.getTime() - startTime.getTime());
//				long diffInSeconds = diffInMilliSeconds / 1000; // 将毫秒转换为秒
//				oRow.setValue("useTime",  diffInSeconds);
			oRow.setValue("useTime",  oTemp.getLong("useTime"));
			oRow.setValue("name", oTemp.getString("name"));
			oRow.setValue("code", oTemp.getString("code"));
			oRow.setValue("km", oTemp.get("km"));
			oRow.setValue("project", oTemp.get("project"));
			oRow.setValue("totalScore", oTemp.get("totalScore"));
			oRow.setValue("score", oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "");
			oRow.setValue("stationNo", oTemp.get("stationNo"));
			oRow.setValue("examno",oTemp.get("examno") );
			double scorePacent=0;
			if(oTemp.get("score")!=null&&oTemp.get("totalScore")!=null) {
				if(oTemp.getDouble("totalScore")!=0) {
					scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");
				}
			}
			oRow.setValue("pecent",CommonHelper.roundNoOf(scorePacent*100,2));

//				oRow.setValue("detail", oTemp.get("detail"));

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, totalCount);
	}
	private HttpServletRequest stateRequest;
	private JSONObject examStateJsonObject;
	public JSONObject queryHostList(HttpServletRequest request) {
		// 过滤条件JSON
		this.stateRequest = request;
		String serverIP = request.getParameter("ip");
		JSONObject jsonObject = new JSONObject();
		JSONObject data = new JSONObject();
		data.put("ip", serverIP);
		data.put("projectName", request.getParameter("projectName"));
		data.put("state", request.getParameter("state"));
		data.put("stationName", request.getParameter("stationName"));
		data.put("runShow", request.getParameter("runShow"));
		jsonObject.put("param", data.toString());
		// 发送远程服务获取数据
		JSONObject oJson = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "queryHostList", jsonObject, false);
		if (oJson == null) {
			System.out.println("oJson is null");
		}
		// 构造dataTable返回前端
		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray = oJson.getJSONArray("data");
		int page = Integer.parseInt(request.getParameter("page"));
		int rows = Integer.parseInt(request.getParameter("rows"));// 一页显示行数
		int itemStart = (page - 1) * rows;
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
		for (int i = itemStart; i < oArray.size(); ++i) {
			DataRow oRow = oTable.newRow();
			JSONObject oTemp = (JSONObject) oArray.get(i);
			oRow.setValue("id", i);
			oRow.setValue("group", oTemp.get("group"));
			oRow.setValue("projectName", oTemp.get("projectName"));
			oRow.setValue("subjectName", oTemp.get("subjectName"));
			oRow.setValue("snapShot", oTemp.get("snapShot"));
			oRow.setValue("runningState", oTemp.get("runningState"));
			oRow.setValue("runningSpeed", oTemp.get("speed"));
			oRow.setValue("runningTime", CommonHelper.msecToTime(oTemp.getIntValue("runTime")));
			oRow.setValue("examState", oTemp.get("examState"));
			oRow.setValue("useTime", CommonHelper.msecToTime(oTemp.getIntValue("useTime")));
			oRow.setValue("accidentRecord", oTemp.get("accidentRecord"));
			oRow.setValue("score", oTemp.get("score"));
			oRow.setValue("runningShow", oTemp.get("runningShow"));
			oTable.addRow(oRow);
		}
		examStateJsonObject = TableHelper.createJsonFromTable(request, oTable, oJson.getIntValue("total"));
		return examStateJsonObject;
	}
	@SuppressWarnings("deprecation")
	public JSONObject queryComparison(HttpServletRequest request) {

		/*String str =  CommonHelper.createParamStr(request); 
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
		
		String qkey="queryComparison_"+str+"_"+serverIP;
		String authType=request.getParameter("authType");
		
		//关联权限变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() , authType),  qkey);
		
		String updateStr= request.getParameter("needupdate");
		boolean  needUpdate=false ;
		if(updateStr != null && !updateStr.isEmpty() ) {
			needUpdate= updateStr .equals("true") ;
			
			if(needUpdate) {//更新缓存
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() , authType));
			}	
		}
		
		JSONObject  dataObj=JSONObject.parseObject( redisStringUtil.get(qkey, RedisUtilBase.ONEDAY,
				(dao)->{

					
					JSONObject oParam = new JSONObject();
					getFilterData(request,oParam);

//					JSONObject oJson = HttpRequestUtil.httpPost(GetOTSServerUr(serverIP) + "queryOTSScoreComparisonData",
//							oParam, false);
					JSONObject oJson =  CommonHelper.BatchOTSRequest(GetOTSServerUrl(serverIP) + "WebQueryScoreCache", oParam, false) ;

					oJson=oJson == null ? new JSONObject() : oJson;

					return oJson.toJSONString();
				}));

		JSONArray jDate = (JSONArray) dataObj.get("data");
		if(jDate==null) {
		    jDate=new JSONArray();
        }
		*/
		//过滤
		JSONObject requestParam =new JSONObject();
		getFilterData(request, requestParam); 
		List<JSONObject>  allDataObject = CommonHelper.getAllTeachStationData(redisStringUtil, dao, dao.getSession(),null, false,requestParam);
	
		JSONArray scoreArray = new JSONArray();
		List<Double> scoreList = new ArrayList<Double>();
		Date date = null;
		JSONArray labels=new JSONArray();
		
		for (int i = 0; i < allDataObject.size(); i++) {
			JSONObject jObject = allDataObject.get(i);
			long time = ((JSONObject) jObject).getLong("start");// 同一天
			double score = ((JSONObject) jObject).getDouble("score") != null ? ((JSONObject) jObject).getDouble("score") : 0;
			Date eDate = new Date(time);
			JSONObject scoreJson = new JSONObject();
			if (date == null || CommonHelper.comparamIsSameDay(eDate, date)) {
				scoreList.add(score);				
			} else {
				// 计算该时间分数特征值 double dd1=Collections.max(scoreList);
				DoubleSummaryStatistics dss = scoreList.stream().mapToDouble(x -> x).summaryStatistics();
				double max = dss.getMax();
				double average = dss.getAverage();
				double min = dss.getMin();
				scoreJson.put("max",  CommonHelper.roundNoOf(max,2) );
				scoreJson.put("min",  CommonHelper.roundNoOf(min,2));
				scoreJson.put("average", CommonHelper.roundNoOf(average,2));
				scoreJson.put("time", CommonHelper.parseDateTime(date));
				scoreArray.add(scoreJson);
				labels.add(CommonHelper.parseDateTime(date));
				scoreList.clear();
				scoreList.add(score);
//				date = null;
//				continue;
			}
			
			date = eDate;
			
			if (i == allDataObject.size() - 1) {
				DoubleSummaryStatistics dss = scoreList.stream().mapToDouble(x -> x).summaryStatistics();
				double max = dss.getMax();
				double average = dss.getAverage();
				double min = dss.getMin();
									
				scoreJson.put("max",  CommonHelper.roundNoOf(max,2) );
				scoreJson.put("min",  CommonHelper.roundNoOf(min,2));
				scoreJson.put("average", CommonHelper.roundNoOf(average,2));
				scoreJson.put("time", CommonHelper.parseDateTime(eDate));
				labels.add(CommonHelper.parseDateTime(date));
				scoreArray.add(scoreJson);
				scoreList.clear();
				break;
			}
			
			
		}
		JSONObject backJson = new JSONObject();
		backJson.put("scoreList", scoreArray);
		backJson.put("labels", labels);
		return backJson;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryOTSSubject(HttpServletRequest request) {
	
		// 科目过滤标志
		String authType = request.getParameter("type");
		List<String> oFitlerList = new ArrayList<String>();
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
//		String paramsStr =  CommonHelper.createParamStr(request); 
//		JSONObject  dataObj=JSONObject.parseObject( redisStringUtil.get("queryOTSSubject_"+paramsStr+"_"+serverIP, RedisUtilBase.ONEDAY,
//				(dao)->{
// 					String projectName = request.getParameter("projectName");
//					 
//					JSONObject jsonObject = new JSONObject();
//					JSONObject data = new JSONObject();
//					jsonObject.put("project", projectName);
// 					JSONObject oJson = HttpRequestUtil.httpPost(GetOTSServerUr(serverIP) + "WebQuerySubject", jsonObject,
//							false);
//					oJson=oJson == null ? new JSONObject() : oJson;
//
//					return oJson.toJSONString();
//				}));
		String projectName = request.getParameter("projectName");
		 
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("project", projectName);
		JSONObject dataObj = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "WebQuerySubject", jsonObject,false);
		dataObj=dataObj == null ? new JSONObject() : dataObj;
		// 报表过滤科目
		if (authType != null && authType.equals("forOtsReport")) {
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
			this.mediator.getAuthorityInfo(request.getParameter("authType"), oParamList);
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry==null||oAry.size()==0) {
					continue;
				}
				for (Object object : oAry) {
					JSONObject oTemp = (JSONObject) object;
					String subjectName = oTemp.getString("subproject");
					if (subjectName != null&&subjectName != ""&&!subjectName.isEmpty()  ) {
						oFitlerList.add(subjectName);
					}
				}
			}
		}
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray = dataObj.getJSONArray("data");
		oArray= oArray != null ? oArray : new JSONArray();
		JSONArray pageArray=new JSONArray();
		//分页问题
		Set<String> subjectSet=new HashSet<>();
		for (int i = 0; i < oArray.size(); ++i) {
			Boolean addFlag = false;
			JSONObject oTemp = (JSONObject) oArray.get(i);
			String subName = oTemp.get("name").toString();
			if (oFitlerList.size() != 0) {
				for (int j = 0; j < oFitlerList.size(); j++) {
					if (oFitlerList.get(j).equals(subName)) {
						addFlag = true;
						break;
					}
				}
			} else {
				addFlag = true;
			}
			if (addFlag) {
				//pageArray.add(oTemp);
				subjectSet.add(subName);
			}
		}
		for (String str : subjectSet) {
			pageArray.add(str);
		}
		for (int i = nStartIndex; i < pageArray.size() && i < nStartIndex + nRowsCount; ++i) {
			DataRow oRow = oTable.newRow();
			//JSONObject oTemp = (JSONObject) oArray.get(i);
			String name=(String)pageArray.get(i);
			oRow.setValue("id",i);
			oRow.setValue("name", name);
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, pageArray.size());
	}
	public JSONObject queryMistakeConclusion(HttpServletRequest request) {

		/*
		String str =  CommonHelper.createParamStr(request); 
		String serverIP=CommonHelper.getTrainServerIP(dao, dao.getSession());
		
		//查询的key
		String qkey="queryMistakeConclusion_"+str+"_"+serverIP;
		String dataObjStr = redisStringUtil.get(qkey);
		JSONObject  dataObj= StringUtils.isNotBlank(dataObjStr) ? JSONObject.parseObject(dataObjStr) : new JSONObject();
		JSONArray jData = (JSONArray) dataObj.get("data");
		JSONObject backJson = new JSONObject();
		backJson.put("errorQuestionList", jData == null ? new JSONArray() : jData);
		
		
		//发送消息进行更新
		JSONObject oParam = new JSONObject();
		getFilterData(request,oParam);
		Map<String, Object> logData = new HashMap<String , Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();
		systemData.put("requestParam", new String[] {str});
		systemData.put("serverIp", new String[] {serverIP });
		systemData.put("needupdate", new String[] {request.getParameter("needupdate")});
		systemData.put("authType", new String[] {request.getParameter("authType")});
 		systemData.put("OTSServerUrl", new String[] {GetOTSServerUrl(serverIP)});
		systemData.put("filterParam", new String[] {oParam.toJSONString()});
 			 
	 	logData.put("data", systemData);
		logData.put("type", OTSMsgType_enum.SYNC_TEACHER_MISTAKE.toString());
		this.getmQSender().send(OTSScoreMessageReceiver.subOTSScoreMessage, "sim", logData );
		return backJson;*/

		String serverIP = CommonHelper.getTrainServerIP(dao, dao.getSession());
		JSONObject oParam = new JSONObject();
		// 添加时间范围：本周、本月、本年、所有，默认本周
		getFilterData(request, oParam);

		JSONObject dataObj = CommonHelper.BatchOTSRequest(GetOTSServerUrl(serverIP) + "WebQueryMistakeStatistic", oParam, false);
		dataObj = dataObj == null ? new JSONObject() : dataObj;
		JSONArray jData = (JSONArray) dataObj.get("data");
		JSONObject backJson = new JSONObject();
		backJson.put("errorQuestionList", jData);

		return backJson;
	}
	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}
	@Override
	public Object initJobTask() {
		List<JobTaskBase> oList=new ArrayList<JobTaskBase>();
//		if(StringUtils.isNotBlank(GlobalInfo.getDykSynOTSTrainAddress())) {
//			oList.add(new SynOTSScoreJobTask(dao,this));	
//			oList.add(new SynOTSScoreJobTaskZero(dao,this));		
//		}
		//定时同步OTS成绩
		oList.add(new SynTeacherStationScoreJobTask(dao,this));
		if(GlobalInfo.getValueFromYSYBaseConfig("baseTrainUrl") != null){
			//定时同步OTS和伯努利成绩至易思云平台
			oList.add(new SynOTSScore2YSYJobTask(dao,this));
		}
	

		return oList;
	}
	
   public void queryOTSScoreInner(HttpServletRequest request,Map<String,String> result) {
	   queryOTSScoreInnerFunction(request,result,dao,dao.getSession());
   }
	
   public void queryOTSScoreInner(HttpServletRequest request,Map<String,String> result,BaseDaoNoGenericsImp dao,Session session) {
	   queryOTSScoreInnerFunction(request,result,dao,session);
   }

   public ResponseEntity<byte[]> exportTrainNodeScore(HttpServletRequest request) {

	   JSONArray oArray=new JSONArray();
	   Map<String,String> resultMap =new HashMap<String,String>();
	   queryOTSScoreInner(request,resultMap);
	   oArray=(JSONArray) JSONArray.parse(resultMap.get("data"));
	   //2:转化数据格式
	   List<List<Object>> list = new ArrayList<List<Object>>();

	   List<Map<String,String>> scoreListArr=new ArrayList<Map<String,String>>();//记录每行数据项的键值对

	   for (int i = 0; i < oArray.size(); ++i) {

		   List<Object> itemList = new ArrayList<Object>();

		   JSONObject oTemp=	oArray.getJSONObject(i);
		   if(oTemp.isEmpty()) {
			   continue;
		   }

		   String recordeId= oTemp.getString("id");

		   Date startTime = new Date(oTemp.getLong("start"));
		   Date endTime = new Date(oTemp.getLong("end"));

		   itemList.add(CommonHelper.formatData(startTime, "yyyy-MM-dd HH:mm:ss"));
		   itemList.add(CommonHelper.formatData(endTime, "yyyy-MM-dd HH:mm:ss"));

//		   long diffInMilliSeconds = Math.abs(endTime.getTime() - startTime.getTime());
//		   itemList.add(CommonHelper.msecToTime((int)diffInMilliSeconds));
		   long longValue = oTemp.getLong("useTime");
		   int intValue = (int) longValue; 
		   itemList.add(oTemp.getLong("useTime") != null ? CommonHelper.msecToTime(intValue*1000) : "");
		   itemList.add(oTemp.getString("name"));
		   itemList.add(oTemp.getString("code"));
		   itemList.add(oTemp.get("stationNo"));
		   itemList.add(oTemp.get("km"));
		   itemList.add( oTemp.get("project"));
		   itemList.add(oTemp.get("examno"));
		   itemList.add( oTemp.get("totalScore"));
		   itemList.add( oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "");

		   double scorePacent=0;
		   if(oTemp.get("score")!=null&&oTemp.get("totalScore")!=null) {
			   if(oTemp.getDouble("totalScore")!=0) {
				   scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");
			   }
		   }
		   itemList.add(CommonHelper.roundNoOf(scorePacent*100,2));

		   Map<String,String> rowMap=new HashMap<String,String>();
		   rowMap.put("id", recordeId);
		   rowMap.put("sname", oTemp.getString("name"));
		   rowMap.put("scode", oTemp.getString("code"));
		   scoreListArr.add(rowMap);

		   list.add(itemList);
	   }


	   ServletContext servletContext = request.getServletContext();
	   String templatePath = servletContext.getRealPath("/otsWeb/template/train_state_score_export"+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
	   ResponseEntity<byte[]> response = null;
	   try {
		   response = CommonHelper.exportFile(templatePath, list, "train_state_score_export.xlsx");
	   } catch (IOException e) {
		   // TODO Auto-generated catch block
		   e.printStackTrace();
	   }
	   return response;

   }

    //考试记录详情
   public JSONObject queryOtsScoreDetail(HttpServletRequest request) {
	   JSONObject jsonObject= new JSONObject();
	   Map<String,String> data=new HashMap<String,String>();
	   queryOtsScoreDetailInner(dao,dao.getSession(),request,data);
	   jsonObject=(JSONObject) JSONObject.parse(data.get("data"));
	   
 	   return jsonObject;
   }
   
   public void queryOtsScoreDetailInner(BaseDaoNoGenericsImp oDao, Session oSession,HttpServletRequest request,Map<String,String> data) {
	   String str =  CommonHelper.createParamStr(request); 
	   String serverIp=CommonHelper.getTrainServerIP(oDao, oSession);

	   String qkey="OtsScoreDetail_"+str+"_"+serverIp;
	   String authType=request.getParameter("authType");
		//关联权限变更
		this.redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.AUTHORITY,
				Authority.class.getSimpleName() , authType),  qkey);
	   
	   JSONObject dataObj= JSONObject.parseObject( redisStringUtil.get(qkey, RedisUtilBase.ONEDAY,
			   (dao)->{
				   JSONObject oParam = new JSONObject();				   
				   String rids=request.getParameter("rid");
				   if(rids == null || rids.isEmpty()) {
					   return (new JSONObject()).toJSONString();
				   }
				   String[] ridsArr=rids.split(";");
				   JSONArray jsonArr=new JSONArray();
				   for(String id : ridsArr) {
					   if(id.isEmpty()) {
						   continue;
					   }
 					   jsonArr.add(id);
				   }
				   JSONObject examObject =new JSONObject();
				   examObject.put("examids",jsonArr.toString());
				   oParam.put("param", examObject.toString());
 				   
					JSONObject oJson =  CommonHelper.BatchOTSRequest(GetOTSServerUrl(serverIp) + "WebQueryScoreDetail", oParam, false) ;

				   oJson=oJson == null ? new JSONObject() : oJson;
				   return oJson.toJSONString();
			   }));

	   if(dataObj == null) {
		   dataObj= new JSONObject();
	   }
	   data.put("data", dataObj.toJSONString());
    }
   
   
   public String getStateDesc(int  state){
		switch(state){
			 
			case 1:{
				return LangHelper.getMessage("z_0483");
			}
			case 3:{
				return LangHelper.getMessage("z_0484");
			}
			case 4:{
				return LangHelper.getMessage("z_0485");
			}
			default :{
				return LangHelper.getMessage("z_0482");
			}

		}

	}
   
   public String getTypeDesc(String type){
	   
	   if(type.equals("Generalstep")) {
		   return LangHelper.getMessage("z_0486");
	   }else if(type.equals("Qualitystep")) {
		   return LangHelper.getMessage("z_0487");
	   }else if(type.equals("Curvetrackstep")) {
		   return LangHelper.getMessage("z_0488");
	   }else if(type.equals("PointFittingTrajectoryStep")) {
		   return LangHelper.getMessage("z_0489");
	   }else if(type.equals("PolylineittingStep")) {
		   return LangHelper.getMessage("z_0490");
	   }else {
		   return "";
	   }

	}
   
   public void getDataFromTrainNodeDetail(List<List<Object>> list,  JSONObject detailObject,String lastProName) {
   
	   List<Object> proList = new ArrayList<Object>();
	   
	   String proName=detailObject.getString("ProName");
	   double totalScore=0;
	   list.add(proList);
	   
	if(detailObject.get("Children") != null) {
		JSONArray   childrenArray=detailObject.getJSONArray("Children");
		for(int cindex =0; cindex < childrenArray.size();cindex ++) {
			  JSONObject childrenObject = childrenArray.getJSONObject(cindex);
			  
			  if(childrenObject.get("IsPro") != null && childrenObject.getBoolean("IsPro") == true) {
				  getDataFromTrainNodeDetail(list,childrenObject,proName);
			  }else {
				  totalScore += childrenObject.get("Getsocre") != null ? childrenObject.getDoubleValue("Getsocre") : 0;

				  List<Object> itemList = new ArrayList<Object>();
				  
				  String cindexDesc= lastProName.isEmpty() ? String.valueOf(cindex+1) : proName+"->"+(cindex+1) ;
				  
				  itemList.add(cindexDesc);
				  //状态	条件	 超过上偏差次数	 超过下偏差次数	最大上偏差	最大下偏差	完成值	设定分	实际得分	完成时间	 详情
				  itemList.add(childrenObject.get("Type")!= null ? getTypeDesc(childrenObject.getString("Type")) : "");
				  itemList.add(getStateDesc(childrenObject.get("State")!= null ? childrenObject.getIntValue("State") : 100));
				  itemList.add(childrenObject.get("Name")!= null ? childrenObject.getString("Name") : "");
				  itemList.add(childrenObject.get("ConStr")!= null ? childrenObject.getString("ConStr") : "");
				  itemList.add(childrenObject.get("Desc")!= null ? childrenObject.getString("Desc") : "");
//				  itemList.add(childrenObject.get("TooBig")!= null ? childrenObject.getString("TooBig") : "");
//				  itemList.add(childrenObject.get("TooSmall")!= null ? childrenObject.getString("TooSmall") : "");
				  itemList.add(childrenObject.get("DeviationUp")!= null ? childrenObject.getString("DeviationUp") : "");
				  itemList.add(childrenObject.get("DeviationDown")!= null ? childrenObject.getString("DeviationDown") : "");
				  itemList.add(childrenObject.get("finish")!= null ? childrenObject.getString("finish") : "#");
				  itemList.add(childrenObject.get("Score")!= null ? childrenObject.getString("Score") : "");		  
				   
				   itemList.add( childrenObject.get("Getsocre") != null &&  !childrenObject.getString("Getsocre").isEmpty() ? 
						   CommonHelper.roundNoOf(Double.parseDouble(childrenObject.getString("Getsocre")),2) : "");

				  itemList.add(childrenObject.get("TimerStr")!= null && !childrenObject.getString("TimerStr").equals("UnFinished") ? childrenObject.getString("TimerStr") : LangHelper.getMessage("4000_39"));
				  list.add(itemList);
			  }			  
			  
			  
		}
		
	}
	   String cuttProName= lastProName.isEmpty() ? proName : lastProName+"->"+proName ;
	   
	 String  totalScoreStr=  CommonHelper.roundNoOf(totalScore,2) ;
	   
	   proList.add(cuttProName+"  "+LangHelper.getMessage("auto_2483")+totalScoreStr);
   }
   
   public ResponseEntity<byte[]> exportTrainNodeScoreDetail(HttpServletRequest request) {

	   JSONArray oArray=new JSONArray();
	   Map<String,String> resultMap =new HashMap<String,String>();
	   queryOtsScoreDetailInner(dao,dao.getSession(),request,resultMap);

	   oArray=  JSONObject.parseObject(resultMap.get("data")).getJSONArray("data") ;
	   //2:转化数据格式
	   List<List<Object>> list = new ArrayList<List<Object>>();


	   if(oArray != null) {

		   JSONObject object = oArray.getJSONObject(0);

		   JSONArray detailArray = object.getJSONArray("detail");
		   if(detailArray != null && detailArray.size() > 0) {

			   for(int dindex = 0 ; dindex < detailArray.size() ; dindex ++) {
				   JSONObject detailObject = object.getJSONArray("detail").getJSONObject(dindex);
				   getDataFromTrainNodeDetail(list,detailObject,"");		 
			   }

		   }



	   }

	   ServletContext servletContext = request.getServletContext();
	   String templatePath = servletContext.getRealPath("/otsWeb/template/train_state_score_details_export"+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
	   ResponseEntity<byte[]> response = null;
	   try {
		   response = CommonHelper.exportFile(templatePath, list, "train_state_score_details_export.xlsx");
	   } catch (IOException e) {
		   // TODO Auto-generated catch block
		   e.printStackTrace();
	   }
	   return response;

   }
   
   //原先的格式JSON中tostring不符合规范
   public JSONObject getFilterData(HttpServletRequest request ,JSONObject oParam) {
		JSONObject data = new JSONObject();
		JSONArray oEmployeeAryInfo = getMediator().queryEmployeeByName(request.getParameter("employee"));
		//查询员工不存在
		if(request.getParameter("employee") !=null && !request.getParameter("employee").toString().isEmpty() && ( oEmployeeAryInfo==null || oEmployeeAryInfo.size() == 0)){
			return  TableHelper.createJsonFromTable(request, TableHelper.CreateTable(request),0);
		}
		
		//查询员工不存在
		if(request.getParameter("employeeids") !=null && !request.getParameter("employeeids").toString().isEmpty()){
			String[] eids=request.getParameter("employeeids") .split(",");
			for(String id : eids) {
				if(id== null || id.isEmpty()) {
					continue;
				}
				JSONObject obj=new JSONObject();
				obj.put("id",id);
				oEmployeeAryInfo.add(obj);
			}
		}
		//查询员code
		if(StringUtils.isNotBlank(request.getParameter("ecode"))){
			String ecode=request.getParameter("ecode");			
			JSONArray objData=getMediator().queryEmployeeByCodes(ecode);
			
			//查询人员编码不存在
			if(objData == null || objData.size() == 0){
				return  TableHelper.createJsonFromTable(request, TableHelper.CreateTable(request),0);
			}
			
			for(int i= 0;i<objData.size(); i++) {
				String id = objData.getString(i);
				if(id== null || id.isEmpty()) {
					continue;
				}
				JSONObject obj=new JSONObject();
				obj.put("id",id);
				oEmployeeAryInfo.add(obj);
			}
		}
		

		JSONArray oEmployeeAryByDep = getMediator().queryEmployeeByDepName(request.getParameter("dep"));
		//查询部门不存在
		if(request.getParameter("dep") !=null && !request.getParameter("dep").toString().isEmpty() && ( oEmployeeAryByDep==null || oEmployeeAryByDep.size() == 0)){
			return  TableHelper.createJsonFromTable(request, TableHelper.CreateTable(request),0);
		}
		
		if(request.getParameter("depids") !=null && !request.getParameter("depids").toString().isEmpty()){
				JSONArray oEmployeeAryByDepIds = getMediator().queryEmployeeByDepIds(request.getParameter("depids"));
			
				if(oEmployeeAryByDepIds == null || oEmployeeAryByDepIds.isEmpty()) {//无数据，则添加空的筛选数据
					JSONObject onbj=new JSONObject();
					onbj.put("id","nodata");
					oEmployeeAryByDep.add(onbj);
				}else {
					for(int i=0;i<oEmployeeAryByDepIds.size();i++) {
						oEmployeeAryByDep.add(oEmployeeAryByDepIds.getJSONObject(i));
					}
				}
				
				
		}
		

		JSONArray oVisitorAryInfo = getMediator().queryVisitorByName(request.getParameter("visitor"));
		//查询访客不存在
		if(request.getParameter("visitor") !=null && !request.getParameter("visitor").toString().isEmpty() && ( oVisitorAryInfo==null || oVisitorAryInfo.size() == 0)){
			return  TableHelper.createJsonFromTable(request, TableHelper.CreateTable(request),0);
		}

		if(request.getParameter("visitorids") !=null && !request.getParameter("visitorids").toString().isEmpty()){
			String[] eids=request.getParameter("visitorids") .split(",");
			for(String id : eids) {
				if(id== null || id.isEmpty()) {
					continue;
				}
				JSONObject obj=new JSONObject();
				obj.put("id",id);
				oEmployeeAryInfo.add(obj);
			}
		}

		JSONArray oCompanyAryByDep = getMediator().queryCompanyByName(request.getParameter("company"));
		//查询公司不存在
		if(request.getParameter("company") !=null && !request.getParameter("company").toString().isEmpty() && ( oCompanyAryByDep==null || oCompanyAryByDep.size() == 0)){
			return  TableHelper.createJsonFromTable(request, TableHelper.CreateTable(request),0);
		}
		
		if(request.getParameter("companyids") !=null && !request.getParameter("companyids").toString().isEmpty()){
				JSONArray oCompanyAryByDepIds = getMediator().queryEmployeeByDepIds(request.getParameter("companyids"));
				
				if(oCompanyAryByDepIds == null || oCompanyAryByDepIds.isEmpty()) {//无数据，则添加空的筛选数据
					JSONObject onbj=new JSONObject();
					onbj.put("id","nodata");
					oCompanyAryByDep.add(onbj);
				}else {
					for(int i=0;i<oCompanyAryByDepIds.size();i++) {
						oCompanyAryByDep.add(oCompanyAryByDepIds.getJSONObject(i));
					}
				}
				
				
		}
		
		

		Map<String, String> map = new HashMap<String, String>();
		for (int i = 0; i < oEmployeeAryInfo.size(); ++i) {
			String strTemp = (String) ((JSONObject) oEmployeeAryInfo.get(i)).get("id");
			map.put(strTemp, strTemp);
		}
		for (int i = 0; i < oEmployeeAryByDep.size(); ++i) {
			String strTemp = (String) ((JSONObject) oEmployeeAryByDep.get(i)).get("id");
			map.put(strTemp, strTemp);
		}
		for (int i = 0; i < oVisitorAryInfo.size(); ++i) {
			String strTemp = (String) ((JSONObject) oVisitorAryInfo.get(i)).get("id");
			map.put(strTemp, strTemp);
		}
		for (int i = 0; i < oCompanyAryByDep.size(); ++i) {
			String strTemp = (String) ((JSONObject) oCompanyAryByDep.get(i)).get("id");
			map.put(strTemp, strTemp);
		}
		JSONArray employeeids = new JSONArray();
		for (String iter : map.keySet()) {
			employeeids.add(iter);
		}

		//时间过滤条件传递long值
		try {
			String sTime=request.getParameter("starttime");
			String eTime=request.getParameter("endtime");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			data.put("start",sTime!=null&&!sTime.isEmpty()?sdf.parse(sTime).getTime():null);
			data.put("end", eTime!=null&&!eTime.isEmpty()?CommonHelper.addDayforDate(sdf.parse(eTime), 1).getTime():null);
		} catch (ParseException e) {
			// 返回前端报错信息
			e.printStackTrace();
		}

		data.put("employeeids", employeeids.toString());		
//		data.put("project", request.getParameter("project"));
//		data.put("km", request.getParameter("km"));
		
		String authType =request.getParameter("authType");
		Map<String,Set<String>> filtersMap=new HashMap<String,Set<String>>();//记录工程和科目的集合
		Map<String,Boolean> projectFiltersMap=new HashMap<String,Boolean>();//记录工程是否全可见的集合
		
		// 报表过滤科目
		if (authType != null ) {
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
			this.mediator.getAuthorityInfo(request.getParameter("authType"), oParamList);
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry==null||oAry.size()==0) {
					continue;
				}
				for (Object object : oAry) {
					JSONObject oTemp = (JSONObject) object;
					String projectName = oTemp.getString("project");
					String subjectName = oTemp.getString("subproject");
					
					if(projectFiltersMap.get(projectName) != null && projectFiltersMap.get(projectName)) {
						continue;
					}

					if(filtersMap.get(projectName) == null) {
						filtersMap.put(projectName, new HashSet<String>());
					}
					
					if(subjectName == null ||subjectName.isEmpty()) {
						projectFiltersMap.put(projectName, true);
						filtersMap.put(projectName, new HashSet<String>());
					}else {
						filtersMap.get(projectName).add(subjectName);
					}
					
					 
				}
			}
		}
		
		String project =request.getParameter("project");
		String km =request.getParameter("km");
		
		JSONArray filtersArr=new JSONArray();
		
		if(project != null && !project.isEmpty()) {
			Set<String> kmValueSet=filtersMap.get(project);
			Set<String> kmSet = kmValueSet != null ? kmValueSet : new HashSet<String>() ;
			JSONObject proObject =new JSONObject();
			proObject.put("project", project);
			JSONArray kmArr=new JSONArray();
			if(km != null && !km.isEmpty()) {

				kmArr.add(km);						
			}else {
				for(String kmStr : kmSet) {
					kmArr.add(kmStr);
				}							
			}
			proObject.put("km", kmArr.toJSONString());
			filtersArr.add(proObject);
		}else {
			
			for(String projectKey : filtersMap.keySet()) {
				
				Set<String> kmSet = filtersMap.get(projectKey);
				JSONObject proObject =new JSONObject();
				proObject.put("project", projectKey);
				JSONArray kmArr=new JSONArray();
				for(String kmStr : kmSet) {
					kmArr.add(kmStr);
				}							
				proObject.put("km", kmArr.toJSONString());
				filtersArr.add(proObject);
			}
			
		}
		
		data.put("filters",filtersArr.toJSONString() );		
		
		

		if (request.getParameter("sidx") != null &&  !request.getParameter("sidx").isEmpty()) {
			data.put("sidx", request.getParameter("sidx"));
			data.put("sord", request.getParameter("sord"));
		}
		
		if (request.getParameter("page") != null &&  !request.getParameter("page").isEmpty()) {

			int nRowsCount = TableHelper.parseRows(request);
			int nStartIndex = TableHelper.parseStartIndex(request );
			nStartIndex=nStartIndex/nRowsCount;//这里往外传的时页码，所以要除以总页数

			data.put("page", nStartIndex);
			data.put("rows", nRowsCount);
		}
		if(request.getParameter("examno") != null && !request.getParameter("examno").isEmpty()) {
			data.put("examo", request.getParameter("examno"));
		}
		if(request.getParameter("examQuestion") != null && !request.getParameter("examQuestion").isEmpty()) {
			data.put("examQuestion", request.getParameter("examQuestion"));
		}
		
		oParam.put("param", data.toString());
		return null;
   }
      
   
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject queryCloudOTSAllProject(HttpServletRequest request) {

	   String serverIP=GlobalInfo.getCloudOTSServerIP();
	   String projectName = request.getParameter("projectName");

	   JSONObject dataObj = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "cloudQueryOTSProject", null,false);
	   dataObj=dataObj == null ? new JSONObject() : dataObj;
	   
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
	   
	   DataTable oTable = TableHelper.CreateTable(request);
	   JSONArray oArray = dataObj.getJSONArray("data");
	   oArray= oArray != null ? oArray : new JSONArray();
	   List<String> pageArray=new ArrayList<String>();
	   //分页问题
	   for (int i = 0; i < oArray.size(); ++i) {
		   JSONObject oTemp = (JSONObject) oArray.get(i);
		   String subName = oTemp.get("name").toString();
		   pageArray.add(subName);
	   }    
	   List<String>  pageFilterArray=pageArray.stream().filter(( r -> (projectName == null ||  projectName.isEmpty() || r.contains(projectName)))).collect(Collectors.toList());

	   for (int i = nStartIndex; i < pageFilterArray.size() && i < nStartIndex + nRowsCount; ++i) {
		   DataRow oRow = oTable.newRow();
		   String name=(String)pageFilterArray.get(i);
		   oRow.setValue("id",i);
		   oRow.setValue("name", name);
		   oTable.addRow(oRow);
	   }
	   return TableHelper.createJsonFromTable(request, oTable, pageFilterArray.size());
   }
 
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject queryCloudOTSAllSubject(HttpServletRequest request) {

	   String serverIP=GlobalInfo.getCloudOTSServerIP();
	   String projectName = request.getParameter("projectName");
	   String km = request.getParameter("km");


	   JSONObject jsonObject = new JSONObject();
	   jsonObject.put("projectName", projectName);
	   
	   JSONObject paramObject = new JSONObject();
	   paramObject.put("param", jsonObject.toString());
	   
	   JSONObject dataObj = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "cloudQueryOTSSubject", paramObject,false);
	   dataObj=dataObj == null ? new JSONObject() : dataObj;
 
	   int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
	   DataTable oTable = TableHelper.CreateTable(request);
	   JSONArray oArray = dataObj.getJSONArray("data");
	   oArray= oArray != null ? oArray : new JSONArray();
	   List<String> pageArray=new ArrayList<String>();
  	   for (int i = 0; i < oArray.size(); ++i) {
 		   JSONObject oTemp = (JSONObject) oArray.get(i);
		   String subName = oTemp.get("name").toString();
		   pageArray.add(subName);
	   }
	   List<String>  pageFilterArray=pageArray.stream().filter(( r -> (km == null ||  km.isEmpty() || r.contains(km)))).collect(Collectors.toList());

  	   for (int i = nStartIndex; i < pageFilterArray.size() && i < nStartIndex + nRowsCount; ++i) {
		   DataRow oRow = oTable.newRow();
 		   String name=(String)pageFilterArray.get(i);
		   oRow.setValue("id",i);
		   oRow.setValue("name", name);
		   oTable.addRow(oRow);
	   }
	   return TableHelper.createJsonFromTable(request, oTable, pageFilterArray.size());

   }
   public JSONObject queryOTSHMIList(HttpServletRequest request) {

	   String serverIP=GlobalInfo.getCloudOTSServerIP();
	   String name = request.getParameter("name");

	   JSONObject dataObj = HttpRequestUtil.httpPost(GetOTSServerUrl(serverIP) + "cloudQueryHMIProject", null,false);
	   dataObj=dataObj == null ? new JSONObject() : dataObj;

	   int nStartIndex = TableHelper.parseStartIndex(request);
	   int nRowsCount = TableHelper.parseRows(request);
	   DataTable oTable = TableHelper.CreateTable(request);
	   JSONArray oArray = dataObj.getJSONArray("data");
	   oArray= oArray != null ? oArray : new JSONArray();
	   List<String> pageArray=new ArrayList<String>();
	   for (int i = 0; i < oArray.size(); ++i) {
		   JSONObject oTemp = (JSONObject) oArray.get(i);
		   String subName = oTemp.get("name").toString();
		   pageArray.add(subName);
	   }
	   List<String>  pageFilterArray=pageArray.stream().filter(( r -> (name == null ||  name.isEmpty() || r.contains(name)))).collect(Collectors.toList());

	   for (int i = nStartIndex; i < pageFilterArray.size() && i < nStartIndex + nRowsCount; ++i) {
		   DataRow oRow = oTable.newRow();
		   String hname=(String)pageFilterArray.get(i);
		   oRow.setValue("id",i);
		   oRow.setValue("name", hname);
		   oTable.addRow(oRow);
	   }
	   return TableHelper.createJsonFromTable(request, oTable, pageArray.size());
   }
   
public JSONObject querySynOTSScore(HttpServletRequest request) {
//	boolean needPartData = request.getParameter("needPartData") != null ? Boolean.parseBoolean(request.getParameter("needPartData") ) : true;
//	 SynOTSScoreJobTask.getTaskList().add(needPartData);
	return OperResult.CreateResult(OperResult.Success);
}

public void queryOTSScoreInnerFunction (HttpServletRequest request,Map<String,String> result,BaseDaoNoGenericsImp dao,Session session) {

	/*
	String requestParam =  CommonHelper.createParamStr(request); 
	String serverIp=CommonHelper.getTrainServerIP(dao, session);

	//查询成绩的key
	String qkey="queryOTSScoreInner_"+requestParam+"_"+serverIp;
	
	//查询上一次的更新缓存数据
	String lastDataObjStr = redisStringUtil.get(qkey);
	//缓存数据转化为json格式
	JSONObject  lastDataObj=lastDataObjStr != null ? JSONObject.parseObject(lastDataObjStr) : new JSONObject();
	
	JSONArray oArray = lastDataObj.getJSONArray("data");
	if(oArray == null) {
		oArray=new JSONArray();
	}
	result.put("total", lastDataObj.getString("total"));
	result.put("data", oArray.toJSONString());	
	*/
	
	//###获取全部教师站的数据
	//过滤
	JSONObject requestParam =new JSONObject();
	getFilterData(request, requestParam); 
		
	List<JSONObject>  allDataObject = CommonHelper.getAllTeachStationData(redisStringUtil, dao, session,null, false,requestParam);
	
 	int total = allDataObject.size();
 
	//分页处理
	JSONArray oArray = new JSONArray();
	int startIndex = TableHelper.parseStartIndex(request);
	int rows = TableHelper.parseRows(request);

	int i =0;
	for(JSONObject rowObj : allDataObject ) {
		if(startIndex <= i && i < startIndex + rows && i < total) {
			oArray.add(rowObj);
		}
		i++;
	}
	result.put("total", String.valueOf(total));
	result.put("data", oArray.toJSONString());	

	//发送消息进行更新
//	JSONObject oParam = new JSONObject();
//	getFilterData(request,oParam);
//	
//	Map<String, Object> logData = new HashMap<String , Object>();
//	Map<String, String[] > systemData = new HashMap<String , String[]>();
//	systemData.put("requestParam", new String[] {requestParam});
//	systemData.put("serverIp", new String[] {serverIp });
//	systemData.put("needupdate", new String[] {request.getParameter("needupdate")});
//	systemData.put("authType", new String[] {request.getParameter("authType")});
//	systemData.put("needPartDataStr", new String[] {request.getParameter("needPartData")});
//	systemData.put("OTSServerUrl", new String[] {GetOTSServerUrl(serverIp)});
//	systemData.put("filterParam", new String[] {oParam.toJSONString()});
//	systemData.put("parseRows", new String[] {String.valueOf(TableHelper.parseRows(request))});	
//
// 	logData.put("data", systemData);
//	logData.put("type", OTSMsgType_enum.SYNC_TEACHER_SCORE.toString());

//	this.getmQSender().send(OTSScoreMessageReceiver.subOTSScoreMessage, "sim", logData );
}


public JSONObject pushOTSScore(HttpServletRequest request, Map<String, Object> info) {
	
	if(StringUtils.isBlank(GlobalInfo.getDykSynOTSTrainAddress())) {
		return OperResult.CreateResult(OperResult.Failed);
	}
	
	
 	String data = JSON.toJSONString(info.get("data"));
	if(StringUtils.isNotBlank(data)) {

		Map<String, Object> logData = new HashMap<String , Object>();
		Map<String, String[] > systemData = new HashMap<String , String[]>();

		systemData.put("scoreData", new String[] {data});
		logData.put("data", systemData);
		logData.put("type", OTSMsgType_enum.PUSH_SINGLE_SCORE.toString());

		this.getmQSender().send(OTSScoreMessageReceiver.subOTSScoreMessage, "sim", logData );
	}

	return OperResult.CreateResult(OperResult.Success);
}

public JSONObject queryOTSTrainStatics(HttpServletRequest request) {

	DataTable oTable = TableHelper.CreateTable(request);
	JSONArray oArray =new JSONArray();
	int totalCount=0;
	Map<String,String> resultMap =new HashMap<String,String>();


	String isSelf =  request.getParameter("isSelf");
	JSONObject dyAllRet =  new JSONObject();

	//查询个人成绩，这里用到缓存
	if(StringUtils.isNotBlank(isSelf) && isSelf.equals("1")){
		JSONObject userObj = this.mediator.getEmployeeByID(GlobalInfo.getUserInfo());
		dyAllRet.put(GlobalInfo.getUserInfo(), userObj);

		String querySelfOTSTrainStaticsKey = RedisKeyFactory.createKey(RedisKeyFactory.OTSServer,OtsServer.class.getSimpleName()+"_"+GlobalInfo.getUserInfo() ,"querySelfOTSTrainStatics"); 
		JSONObject ret = JSONObject.parseObject( this.redisStringUtil.get(querySelfOTSTrainStaticsKey,  RedisUtilBase.ONEMINUTE*30,  (dao)->{
			Map<String,String> dataMap =new HashMap<String,String>();	
			queryOTSTrainStaticsInner(request,dataMap,dao,dao.getSession());
			JSONObject retObj = new JSONObject() ;
			retObj.putAll(dataMap);
			return retObj.toJSONString();
		}));

		if(ret != null){
			for (Map.Entry<String, Object> entry : ret.entrySet()) {
				String key = entry.getKey();
				String value = (String) entry.getValue(); // 强制类型转换
				resultMap.put(key, value);
			}
		}
	}else{		
		dyAllRet = this.mediator.getAllEmployeeData(dao.getSession());	
		queryOTSTrainStaticsInner(request,resultMap,dao,dao.getSession());

	}
	
	totalCount=resultMap.get("total") != null ? Integer.valueOf(resultMap.get("total")) : 0;
	oArray= JSONArray.parseArray(resultMap.get("data"));

	for (int i = 0; i < oArray.size(); ++i) {
		DataRow oRow = oTable.newRow();

		JSONObject oTemp=	oArray.getJSONObject(i);
		if(oTemp.isEmpty()) {
			continue;
		}
		// 没引OrganizeEntity模块，不能在这查询
		oRow.setValue("id", oTemp.get("id"));

		JSONObject dyRet =dyAllRet.getJSONObject(oTemp.getString("id"));	 
		if (dyRet != null) {
			// 获取所有学员数据，根据id获取姓名和学号
			oRow.setValue("name", dyRet.getString("name"));
			oRow.setValue("code", dyRet.getString("code"));
		}else {
			continue;
		}  

		oRow.setValue("studyTimes",  oTemp.getLong("studyTimes"));
		oRow.setValue("trainTimes", oTemp.getLong("trainTimes") != null ? oTemp.getLong("trainTimes") : "");
		oRow.setValue("totalTimes", oTemp.getLong("totalTimes") != null ? oTemp.getLong("totalTimes") : "");

		Long  totalUseTime =  oTemp.getLong("totalUseTime") == null ?  0L :   oTemp.getLong("totalUseTime");
		Long  totalBrowseTime =  oTemp.getLong("totalBrowseTime") == null ?  0L :   oTemp.getLong("totalBrowseTime");

		oRow.setValue("totalUseTime", totalUseTime);
		oRow.setValue("totalBrowseTime", totalBrowseTime);

		oRow.setValue("totalTrainTime", totalUseTime + totalBrowseTime);
		oRow.setValue("maxScore", oTemp.getDouble("maxScore"));
		oRow.setValue("avgScore",  oTemp.getDouble("avgScore"));
		oRow.setValue("avgPecent",  oTemp.getDouble("avgPecent"));		

		oTable.addRow(oRow);
	}
	return TableHelper.createJsonFromTable(request, oTable, totalCount);
}

public void queryOTSTrainStaticsInner(HttpServletRequest request,Map<String,String> result,BaseDaoNoGenericsImp dao,Session session) {

	JSONObject requestParam =new JSONObject();
	getFilterData(request, requestParam); 
	//###获取全部学员的数据

	List<JSONObject> oDataArr = new ArrayList<JSONObject>();
	int total = CommonHelper.getAllTeachStationDataByStudent(this.redisStringUtil, this.mediator, dao,session,oDataArr,requestParam);

	//###

	//分页处理
	JSONArray oArray = new JSONArray();
	int startIndex = TableHelper.parseStartIndex(request);
	int rows = TableHelper.parseRows(request);

	int i =0;
	for(JSONObject rowObj : oDataArr ) {
		if(startIndex <= i && i < startIndex + rows && i < total) {
			oArray.add(rowObj);
		}
		i++;
	}
	result.put("total", String.valueOf(total));
	result.put("data", oArray.toJSONString());	
}
public ResponseEntity<byte[]> exportOTSTrainStatics(HttpServletRequest request) {

	   JSONArray oArray=new JSONArray();
	   Map<String,String> resultMap =new HashMap<String,String>();
	   queryOTSTrainStaticsInner(request,resultMap,dao,dao.getSession());
	   oArray=(JSONArray) JSONArray.parse(resultMap.get("data"));
	   //2:转化数据格式
	   List<List<Object>> list = new ArrayList<List<Object>>();


	   JSONObject dyAllRet = this.mediator.getAllEmployeeData(dao.getSession());	

	   List<Map<String,String>> scoreListArr=new ArrayList<Map<String,String>>();//记录每行数据项的键值对

	   for (int i = 0; i < oArray.size(); ++i) {

		   List<Object> itemList = new ArrayList<Object>();

		   JSONObject oTemp=	oArray.getJSONObject(i);
		   if(oTemp.isEmpty()) {
			   continue;
		   }

		   String recordeId= oTemp.getString("id");

		   String eName ="";
		   String eCode ="";

		   JSONObject dyRet =dyAllRet.getJSONObject(oTemp.getString("id"));	 
		   if (dyRet != null) {			 
			   eName =  dyRet.getString("name");
			   eCode = dyRet.getString("code");
		   }else {
			   continue;
		   }
		   itemList.add(eName);
		   itemList.add(eCode);
		   Long studyTimes =oTemp.getLong("studyTimes") != null ? oTemp.getLong("studyTimes") : 0L;
		   Long trainTimes = oTemp.getLong("trainTimes") != null ? oTemp.getLong("trainTimes") : 0L;
		   Long totalTimes =  oTemp.getLong("totalTimes") != null ? oTemp.getLong("totalTimes") : 0L;
		   itemList.add( totalTimes == 0L ?  "0" : (totalTimes+"("+trainTimes+"+"+ studyTimes+")") );

		   long  longValue =  oTemp.getLong("totalUseTime") == null ?  0L :   oTemp.getLong("totalUseTime");
		   long  totalBrowseTimeLong =  oTemp.getLong("totalBrowseTime") == null ?  0L :   oTemp.getLong("totalBrowseTime");

		   int intValue = (int) longValue; 
		   int totalBrowseTimeInt = (int) totalBrowseTimeLong;

		   String  totalUseTimeStr = oTemp.getLong("totalUseTime") != null ? CommonHelper.msecToTime(intValue*1000) : "0";
		   String  totalBrowseTimeStr = oTemp.getLong("totalBrowseTime") != null ? CommonHelper.msecToTime(totalBrowseTimeInt*1000) : "0";

		   String allTimes = (intValue + totalBrowseTimeInt)  == 0L ?
				   "0" :   (CommonHelper.msecToTime((intValue + totalBrowseTimeInt) * 1000)+"("+totalBrowseTimeStr+"+"+ totalUseTimeStr+")");
		   
		   itemList.add(allTimes);
		   
 		   itemList.add( oTemp.getDouble("avgScore"));
		   itemList.add( oTemp.getDouble("avgPecent"));
		   itemList.add(oTemp.getDouble("maxScore"));
		   list.add(itemList);
	   }

	   ServletContext servletContext = request.getServletContext();
	   String templatePath = servletContext.getRealPath("/otsWeb/template/train_state_statisc_export"+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
	   ResponseEntity<byte[]> response = null;
	   try {
		   response = CommonHelper.exportFile(templatePath, list, "train_state_statisc_export.xlsx");
	   } catch (IOException e) {
		   // TODO Auto-generated catch block
		   e.printStackTrace();
	   }
	   return response;

}

	/**
	 * 查询人员浏览详情
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getEmployeeBrowseDetail(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		List<JSONObject> recordList = new ArrayList<JSONObject>();
		int total =this.mediator.getEmployeeBrowseList(request,recordList);
		
		for (JSONObject jsonObject : recordList) {
			DataRow dataRow = dataTable.newRow();
			dataRow.setValue("id", jsonObject.getString("id"));
			dataRow.setValue("name", jsonObject.getString("name"));
			dataRow.setValue("code", jsonObject.getString("code"));
			dataRow.setValue("startTime", jsonObject.get("startTime"));
			dataRow.setValue("endTime", jsonObject.get("endTime"));
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	public void sendBnlMessger(Map<String, Object> data) {
		this.mQSender.send(BnlTrainMessageReceiver.subBnlTrainMessage, "sim", data);
	}
	
	
	public JSONObject queryBnlOtsScore(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		JSONArray oArray =new JSONArray();
		int totalCount=0;
		Map<String,String> resultMap =new HashMap<String,String>();
//		queryBnlOtsScoreInner(request,resultMap,dao,dao.getSession());		
		queryOTSScoreInner(request,resultMap);
		
		totalCount=resultMap.get("total") != null ? Integer.valueOf(resultMap.get("total")) : 0;
		oArray= JSONArray.parseArray(resultMap.get("data"));

		for (int i = 0; i < oArray.size(); ++i) {
			DataRow oRow = oTable.newRow();
			
			JSONObject oTemp=	oArray.getJSONObject(i);
			if(oTemp.isEmpty()) {
				continue;
			}

			oRow.setValue("id", oTemp.get("id"));


			Date startTime  = oTemp.getLong("start") != null ? new Date(oTemp.getLong("start")) : null;
			Date endTime  = oTemp.getLong("end") != null ? new Date(oTemp.getLong("end")) : null;

			oRow.setValue("start", startTime != null ? CommonHelper.formatData(startTime, "yyyy-MM-dd HH:mm:ss") : "");
			oRow.setValue("end", endTime != null ? CommonHelper.formatData(endTime, "yyyy-MM-dd HH:mm:ss") : "");
			oRow.setValue("useTime",  oTemp.getLong("useTime"));
			oRow.setValue("name", oTemp.getString("name"));
			oRow.setValue("code", oTemp.getString("code"));
			
			String scoreStr = "";
			try{
				scoreStr = oTemp.get("score") != null &&  !oTemp.getString("score").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("score")),2) : "";
			}catch(Exception ex){
				ex.printStackTrace();
			}
			oRow.setValue("score", scoreStr);
			String totalScoreStr = "";
			try{
				totalScoreStr = oTemp.get("totalScore") != null &&  !oTemp.getString("totalScore").isEmpty() ? CommonHelper.roundNoOf(Double.parseDouble(oTemp.getString("totalScore")),2) : "";
			}catch(Exception ex){
				
			}
			oRow.setValue("totalScore", totalScoreStr);
			
			double scorePacent=0;
			try{
				if(oTemp.getDouble("score") != null  &&  oTemp.getDouble("totalScore") != null && oTemp.getDouble("totalScore") != 0) {
					scorePacent=oTemp.getDouble("score")/oTemp.getDouble("totalScore");				 
				}
			}catch(Exception ex){
				ex.printStackTrace();
			}
			
			oRow.setValue("pecent",CommonHelper.roundNoOf(scorePacent*100,2));
			
			//仿真详情类似，默认是OTS仿真培训的记录，BNL：伯努利培训记录，DF:东方仿真记录
			String fromType = oTemp.getString("fromType") != null ? oTemp.getString("fromType") : "OTS";
			oRow.setValue("fromType", fromType);			

			oRow.setValue("details", oTemp.getString("details"));
			
			if(fromType.equals("BNL")){
				oRow.setValue("examQuestion", oTemp.getString("examQuestion"));
			

			}else if(fromType.equals("DF")){

			} else if(fromType.equals("OTS")){

				oRow.setValue("km", oTemp.get("km"));
				oRow.setValue("project", oTemp.get("project"));
				oRow.setValue("stationNo", oTemp.get("stationNo"));
				oRow.setValue("examno",oTemp.get("examno"));
				oRow.setValue("taskid", oTemp.get("taskid"));
			} 			

			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, totalCount);
	}
	
	
	public void queryBnlOtsScoreInner (HttpServletRequest request,Map<String,String> result,BaseDaoNoGenericsImp dao,Session session) {
		//过滤
		JSONObject requestParam =new JSONObject();
		getFilterData(request, requestParam); 

		List<JSONObject>  allDataObject = CommonHelper.getAllBNLStationData(redisStringUtil, dao, session,null, false,requestParam);

		int total = allDataObject.size();

		//分页处理
		JSONArray oArray = new JSONArray();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);

		int i =0;
		for(JSONObject rowObj : allDataObject ) {
			if(startIndex <= i && i < startIndex + rows && i < total) {
				oArray.add(rowObj);
			}
			i++;
		}
		result.put("total", String.valueOf(total));
		result.put("data", oArray.toJSONString());	
	}

	public ResponseEntity<byte[]> exportBnlOtsScore(HttpServletRequest request) {
		JSONArray jsonArray = new JSONArray();
		Map<String, String> resultMap = new HashMap<>();
		queryOTSScoreInner(request, resultMap);
		jsonArray = JSONArray.parseArray(resultMap.get("data"));
		// 转化数据格式
		List<List<Object>> list = new ArrayList<>();
		// 记录每行数据的键值对
		List<Map<String, String>> scoreList = new ArrayList<>();
		for (int i = 0; i < jsonArray.size(); ++i) {
			List<Object> itemList = new ArrayList<>();
			JSONObject jsonObject = jsonArray.getJSONObject(i);
			if (jsonObject.isEmpty()) {
				continue;
			}
			String recordId = jsonObject.getString("id");
			Date startTime  = jsonObject.getLong("start") != null ? new Date(jsonObject.getLong("start")) : null;
			Date endTime  = jsonObject.getLong("end") != null ? new Date(jsonObject.getLong("end")) : null;
			itemList.add(CommonHelper.formatData(startTime, "yyyy-MM-dd HH:mm:ss"));
			itemList.add(CommonHelper.formatData(endTime, "yyyy-MM-dd HH:mm:ss"));
			itemList.add(jsonObject.getLong("useTime") != null ?
					CommonHelper.formatSeconds(jsonObject.getLong("useTime")) : "00:00:00");
			itemList.add(jsonObject.getString("name"));
			itemList.add(jsonObject.getString("code"));
			itemList.add(StringUtils.isNotBlank(jsonObject.getString("stationNo")) ?
					jsonObject.getString("stationNo") : "");
			itemList.add(StringUtils.isNotBlank(jsonObject.getString("examQuestion")) ?
					jsonObject.getString("examQuestion") : "");
			itemList.add(StringUtils.isNotBlank(jsonObject.getString("km")) ?
					jsonObject.getString("km") : "");
			itemList.add(StringUtils.isNotBlank(jsonObject.getString("project")) ?
					jsonObject.getString("project") : "");
			itemList.add(StringUtils.isNotBlank(jsonObject.getString("examno")) ?
					jsonObject.getString("examno") : "");
			String totalScore = "";
			try {
				totalScore = StringUtils.isNotBlank(jsonObject.getString("totalScore")) ?
						CommonHelper.roundNoOf(Double.parseDouble(jsonObject.getString("totalScore")), 2) : "";
			} catch (Exception e){
				e.printStackTrace();
			}
			itemList.add(totalScore);
			String score = "";
			try {
				score = StringUtils.isNotBlank(jsonObject.getString("score")) ?
						CommonHelper.roundNoOf(Double.parseDouble(jsonObject.getString("score")), 2) : "";
			} catch (Exception e) {
				e.printStackTrace();
			}
			itemList.add(score);
			double pecent = 0;
			try {
				if (jsonObject.getDouble("score") != null && jsonObject.getDouble("totalScore") != null &&
						jsonObject.getDouble("totalScore") != 0) {
					pecent = jsonObject.getDouble("score") / jsonObject.getDouble("totalScore");
				}
			} catch (Exception e){
				e.printStackTrace();
			}
			itemList.add(pecent);
			list.add(itemList);

			Map<String, String> rowMap = new HashMap<>();
			rowMap.put("id", recordId);
			rowMap.put("sname", jsonObject.getString("name"));
			rowMap.put("scode", jsonObject.getString("code"));
			scoreList.add(rowMap);
		}

		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/otsWeb/template/bnl_train_state_score_export" +
				CommonHelper.getModuleFileLanguageType(request) + ".xlsx");
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "bnl_train_state_score_export.xlsx");
		} catch (IOException e) {
			e.printStackTrace();
		}

		return response;
	}

	public void updateOTSTrainTemp(String id, String type, Session session) {
		OTSTrainTem otsTrainTem = dao.findById(session, id, OTSTrainTem.class);
		if (otsTrainTem == null) {
			return;
		}
		int hasUsed = otsTrainTem.getHasUsed();
		if ("add".equals(type)) {
			otsTrainTem.setHasUsed(hasUsed + 1);
		} else {
			otsTrainTem.setHasUsed(hasUsed - 1);
		}
		dao.update(session, otsTrainTem);
	}

}
