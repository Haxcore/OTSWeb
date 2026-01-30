package com.supcon.workflow.Server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.TableObj.HistoryOperItem;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableOperResult;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommonAuthorityCode;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeResultItem;
import com.supcon.organizeEntity.PendingTableItem;
import com.supcon.workflow.Entity.ActionBase;
import com.supcon.workflow.Entity.ActionDecision;
import com.supcon.workflow.Entity.ActionDelete;
import com.supcon.workflow.Entity.ActionEnd;
import com.supcon.workflow.Entity.ActionLine;
import com.supcon.workflow.Entity.ActionNode;
import com.supcon.workflow.Entity.ActionNode.DEALTYPE;
import com.supcon.workflow.Entity.ActionStart;
import com.supcon.workflow.Entity.ActionType;
import com.supcon.workflow.Entity.WFClass;
import com.supcon.workflow.Entity.WorkFlowInstance;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class WorkflowServer implements IWebServer {
	private IMediator mediator;

	public IMediator getMediator() {
		return mediator;
	}

	public void setMediator(IMediator vxOtsServer) {
		this.mediator = vxOtsServer;
	}

	public JSONObject subtable(HttpServletRequest request) {
		// TODO Auto-generated method stub

		
		
		JSONObject ret = null;
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			
			if(request.getParameter("oper").equals("delete"))
			{
				try {
					
				
					TableBasic oTable = dao.findById(session, request.getParameter("typeid"), TableBasic.class);
				    HistoryOperItem oHisOperITem = new HistoryOperItem();
		            oHisOperITem.setDealTime(CommonHelper.getNew());
		            oHisOperITem.setTable(oTable);
		            oHisOperITem.operType = TableOperResult.delete;
		            oHisOperITem.setDealDes(request.getParameter("operdesc"));
		            oHisOperITem.setDealEmployeeID(GlobalInfo.getUserInfo());
		            oHisOperITem.setDealResult(TableOperResult.delete);
		            session.save(oHisOperITem);
		            oTable.getHisOperItemSet().add(oHisOperITem);
 
		            oTable.deletetable(session);
		            List<PendingTableItem> pendingTableItemList =  dao.findByHQL(session, "from PendingTableItem as P where P.table.id=\'"+ request.getParameter("typeid")+"\'", PendingTableItem.class);

		            
		         
		          
		            oTable.setoActionStartID(null);

		            for (PendingTableItem oTemp : pendingTableItemList)
		            {
		                oTemp.getPendingEmployee().pickAndRemovePendingItem(oTemp.getTable().getId(),dao,session);
		                dao.delete(session, oTemp);
		                
		                oTable.deletetable(session);
		                
		            }

		            
		            List<WorkFlowInstance>  WorkFlowInstanceList=   dao.findByHQL(session,  "from WorkFlowInstance as W where W.curTable.id = \'"+ request.getParameter("typeid")+ "\'", WorkFlowInstance.class);
		           

		           
		            for  (WorkFlowInstance oTemp : WorkFlowInstanceList)
		            {
		            	oTemp.getCurTable().setoWFInstaneID("");
		                
		            	  dao.delete(session, oTemp);
		                
		            }
		            transaction.commit();
		            JSONObject oResult = new JSONObject();
		        	oResult.put("tableid", oTable.getId());
		        	
		        	
		        	return   oResult;
				}
				catch (Exception ep) {
					transaction.rollback();

					return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
				}
				
				 
				
			} 
				
			
			
			
			
			try {
				ret = dealWorkFlow(session, request.getParameterMap());
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
			}

		}

		return ret;

	}

	public JSONObject dealWorkFlow(Session session, Map<String, String[]> param) throws Exception {

		String WorkFlowID = CommonHelper.getParam(param, "wfid");
		JSONObject oResult = new JSONObject();

		// 判断该任务是否是抄送类型待办
		WorkFlowInstance oWFInstance = null;
		if (WorkFlowID == "" || WorkFlowID == null) // 新启流程
		{
			oWFInstance = new WorkFlowInstance();
			dao.save(session, oWFInstance);
			ActionBase oActionStart = null;

			/*if (CommonHelper.getParam(param, "actionStartId") != null
					&& !CommonHelper.getParam(param, "actionStartId").isEmpty()) {
				 oActionStart = dao.findById(session, CommonHelper.getParam(param, "actionStartId"), ActionStart.class);
			} 
			 else */ 
			
				TableBasic oTableBasic = dao.findById(session, CommonHelper.getParam(param, "TableType"),
						TableBasic.class);
				
				oActionStart = dao.findById(session, oTableBasic.getoActionStartID(), ActionStart.class);
			

			oWFInstance.setCurActionNode(oActionStart);

			if (oWFInstance.getCurActionNode() == null) {
				throw new Exception(""+LangHelper.getMessage("auto_2617")+"");
			}
			
			oWFInstance.execute(session, dao, param, GlobalInfo.getUserInfo(),this.getMediator());
			dao.saveOrUpdate(session, oWFInstance);
		} else {
			oWFInstance = dao.findById(session, WorkFlowID, WorkFlowInstance.class);
			if (oWFInstance == null) {
				// 流程可能已经被删除
				throw new Exception(""+LangHelper.getMessage("auto_2618")+","+LangHelper.getMessage("auto_2619")+"");

			}
			oWFInstance.execute(session, dao, param, GlobalInfo.getUserInfo(),this.getMediator());

		}

		if (oWFInstance.getCurTable() != null) {
			dao.saveOrUpdate(session, oWFInstance.getCurTable());

		}

		if (oWFInstance.getCurActionNode() == null) {
			// 生效时默认通知制单人
			oWFInstance.getCurTable().setoWFInstaneID(null);
			dao.update(session, oWFInstance.getCurTable());

			oResult.put("TableIsOk", "true");

			oResult.put("tableid", oWFInstance.getCurTable().getId());
						
			/*if(oWFInstance.getCurTable().getShowname().equals("ApplyAddCourseTable")){
				this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2620");
			}else if(oWFInstance.getCurTable().getShowname().equals("ApplyAddTrainClass")){
				this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2621");
			}else if(oWFInstance.getCurTable().getShowname().equals("ApplyTrainPlanTable")){
				this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2622");
			}else if(oWFInstance.getCurTable().getShowname().equals("ApplyADITable")){
				this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2623");
			}else if(oWFInstance.getCurTable().getShowname().equals("ApplyLECTable")){
				this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2624");
			}*/
			
			dao.delete(session, oWFInstance);	
			
		} else {

			JSONArray ary = new JSONArray();
			for (EmployeeResultItem iter : oWFInstance.getDealEmployeSet()) {
				
				if(iter.getResult().isEmpty())
				{
					JSONObject temp = new JSONObject();
					temp.put("id", iter.getId());
					temp.put("name", iter.getoEmployee().getName());
					temp.put("dep", iter.getoEmployee().getDepartment()!=null ? iter.getoEmployee().getDepartment().getName() :"");
					temp.put("quarters", iter.getoEmployee().getQuarters() == null?"":iter.getoEmployee().getQuarters().getName());
	
					ary.add(temp);
				}

			}
			oResult.put("pending", ary.toString());
			oResult.put("tableid", oWFInstance.getCurTable().getId());
			/*
			if(oWFInstance.getCurTable().state.equals(TableState.applying)){
				if(oWFInstance.getCurTable().getShowname().equals("ApplyAddCourseTable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2625");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyAddTrainClass")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2626");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyTrainPlanTable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2627");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyADITable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2628");
				}
			}else if(oWFInstance.getCurTable().state.equals(TableState.NoPass)){
				if(oWFInstance.getCurTable().getShowname().equals("ApplyAddCourseTable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2629");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyAddTrainClass")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2630");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyTrainPlanTable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2631");
				}else if(oWFInstance.getCurTable().getShowname().equals("ApplyADITable")){
					this.mediator.addLog(GlobalInfo.getUserInfo(), "auto_2632");
				}
			}*/
		}

		return oResult;
	}

	@Autowired
	public BaseDaoNoGenericsImp dao;

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public void initWF(String ID, String title, List<Object> tableList) {
		
		WFClass wfclass = dao.findById(ID, WFClass.class);
		
		if (wfclass == null) {

			wfclass = new WFClass();
			
			wfclass.setId(ID);
			
			wfclass.setName(title);

			WFClass oRoot = dao.findById(WFClass.RootID, WFClass.class);
			
			oRoot.getChildClassSet().add(wfclass);
			
			wfclass.setoParentClass(oRoot);

			dao.save(wfclass);
		}

		for (Object Titer : tableList) {

			TableBasic iter = (TableBasic) Titer;

			if (dao.findById(iter.getId(), TableBasic.class) != null) {
				continue;
			}
			ActionStart oStart = createWF(iter.getShowname(), wfclass);

			iter.setoActionStartID(oStart.getId());

			oStart.addRefTable(null, dao, iter);
			
			dao.save(iter);
			
			dao.save(oStart);
		}

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ActionStart initWF(String ID, String title, String name) {
		WFClass wfclass = dao.findById(ID, WFClass.class);
		if (wfclass == null) {

			wfclass = new WFClass();
			wfclass.setId(ID);
			wfclass.setName(title);

			WFClass oRoot = dao.findById(WFClass.RootID, WFClass.class);
			oRoot.getChildClassSet().add(wfclass);
			wfclass.setoParentClass(oRoot);

			dao.save(wfclass);
		}

		ActionStart oStart = createWF(name, wfclass);

		dao.save(oStart);

		return oStart;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ActionStart createWF(String Name, WFClass strType) {

		ActionStart oStart = new ActionStart();
		oStart.setSystemitem(true);

		oStart.setoWFClass(strType);

		strType.getWFSet().add(oStart);
		oStart.setName(Name);
		oStart.setDesc("");
		oStart.setLeft(5);
		oStart.setTop(5);
		oStart.setWidth(60);
		oStart.setHeight(80);
		oStart.setTitle("auto_1615");

		dao.save(oStart);

		ActionNode oInitNode = new ActionNode();

		oInitNode.setTitle("auto_1519");
		oInitNode.setLeft(57);
		oInitNode.setTop(101);
		oInitNode.setWidth(60);
		oInitNode.setHeight(80);
		oInitNode.setActionType(ActionNode.ACTIONTYPE.init);

		dao.save(oInitNode);
		ActionLine oLine = new ActionLine();

		oLine.setStartRef(oStart);
		oStart.setRefShape(oLine);
		oInitNode.getRefInShapeSet().add(oLine);

		oLine.setEndRef(oInitNode);

		dao.save(oLine);

		ActionNode oApplyNode = new ActionNode();

		oApplyNode.setTitle("auto_2633");
		oApplyNode.setLeft(166);
		oApplyNode.setTop(190);
		oApplyNode.setWidth(60);
		oApplyNode.setHeight(80);
		oApplyNode.setActionType(ActionNode.ACTIONTYPE.apply);
		oApplyNode.setDealtype(ActionNode.DEALTYPE.DYNAMIC);
		oApplyNode.setOper_argee(true);

		oApplyNode.setOper_disagree(true);
		oApplyNode.setOper_change(true);

		dao.save(oApplyNode);
		oLine = new ActionLine();

		oLine.setStartRef(oInitNode);
		oLine.setEndRef(oApplyNode);
		dao.save(oLine);
		oInitNode.addOutShape(oLine);
		oApplyNode.addInShape(oLine);

		ActionDecision oDeci = new ActionDecision();
		oDeci.setLeft(274);
		oDeci.setTop(298);
		oDeci.setWidth(60);
		oDeci.setHeight(70);
		oDeci.setTitle("auto_2634");
		oDeci.setTrueTitle("auto_1692");
		oDeci.setFalseTitle("auto_1693");
		oDeci.setFalseisnopass(true);
		oDeci.setTrueRule("x_0735");
		dao.save(oDeci);

		oLine = new ActionLine();

		oLine.setStartRef(oApplyNode);
		oLine.setEndRef(oDeci);
		oApplyNode.addOutShape(oLine);
		oDeci.RefInShapeSet.add(oLine);

		dao.save(oLine);

		ActionEnd oEnd = new ActionEnd();
		oEnd.setLeft(150);
		oEnd.setTop(332);
		oEnd.setWidth(60);
		oEnd.setHeight(80);
		oEnd.setTitle("OK");

		dao.save(oEnd);
		oLine = new ActionLine();
		oLine.setEndRef(oEnd);
		oEnd.RefShapeSet.add(oLine);
		oDeci.refTrueShape = oLine;

		oLine.setStartRef(oDeci);

		dao.save(oLine);

		oLine = new ActionLine();
		oDeci.refFalseShape = oLine;
		oLine.setStartRef(oDeci);
		oLine.setEndRef(oInitNode);
		oInitNode.addInShape(oLine);

		dao.save(oLine);

		return oStart;

	}

	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {

		// if (mediator.hasAuthority("2001_OTSmgr_60")) {
		// 培训学习根节点
		JSONObject _trainLeaning = new JSONObject();
		_trainLeaning.put("id", "basicset");
		_trainLeaning.put("name", ""+ ("3000_113")+"");
		_trainLeaning.put("icon", "fa fa-users");
		JSONArray _trainLeaningChild = new JSONArray();
		if (mediator.hasAuthority("2001_OTSmgr_61")) {
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "workflow");
			_myWait.put("name", ""+ ("3000_114")+"");
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "workflow/workflowMgr.jsp");
			_trainLeaningChild.add(_myWait);
		}
		if (mediator.hasAuthority("2001_OTSmgr_DataDictionary")) {
			JSONObject _myWait = new JSONObject();
			_myWait.put("id", "DataDictionaryNode");
			_myWait.put("name", ""+ ("3000_143")+"");
			_myWait.put("icon", "fa fa-users");
			_myWait.put("url", "workflow/DataDictionary.jsp");
			_trainLeaningChild.add(_myWait);
		}	
		_trainLeaning.put("children", _trainLeaningChild);
		if (_trainLeaningChild.size() > 0)// 有子节点才添加基础设置节点
		{
			oJSONArray.add(_trainLeaning);
		}

		// }

	}

	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public AuthorityGroup init() {
		// TODO Auto-generated method stub

		WFClass oWFClass = dao.findById(WFClass.RootID, WFClass.class);

		if (oWFClass == null) {
			oWFClass = new WFClass();
			oWFClass.setId(WFClass.RootID);
			oWFClass.setName("auto_2635");

			dao.save(oWFClass);
		}
		
		DataDictionaryClass oDataDictionaryClass = dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class);

		if (oDataDictionaryClass == null) {
			oDataDictionaryClass = new DataDictionaryClass();
			oDataDictionaryClass.setId(WFClass.RootID);
			oDataDictionaryClass.setName("3000_143");
			dao.save(oDataDictionaryClass);
		}
		
		AuthorityGroup oGroup = new AuthorityGroup();
		/*
		 * { AuthorityItem oItem1 = new AuthorityItem();// {{ // oItem1.setDesc("");
		 * oItem1.setName("3000_113");// 基础设置 oItem1.setCode("2001_OTSmgr_60");
		 * oItem1.setOwner(oGroup); oItem1.setPageName("3000_113");
		 * oGroup.getChildAuthorityItemList().add(oItem1); }
		 */
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_114");// 工作流
			oItem1.setCode("2001_OTSmgr_61");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_115");// 添加工作流
			oItem1.setCode("2001_OTSmgr_62");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
		//	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_116");// 修改工作流
			oItem1.setCode("2001_OTSmgr_63");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
		 	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_117");// 删除工作流
			oItem1.setCode("2001_OTSmgr_64");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
		//	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_143");// 数据字典
			oItem1.setCode("2001_OTSmgr_DataDictionary");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_144");// 添加权限项
			oItem1.setCode("2001_OTSmgr_AddDataItem");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_145");// 编辑数据项
			oItem1.setCode("2001_OTSmgr_EditDataItem");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("");
			oItem1.setName("3000_146");// 删除数据项
			oItem1.setCode("2001_OTSmgr_DeleteDataItem");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_114");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("3000_158");// 操作日志
			oItem1.setCode("2001_OTSmgr_OperationLog");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("3000_158");
			oGroup.getChildAuthorityItemList().add(oItem1);			
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("z_0344");//编号管理
			oItem1.setCode("2001_CodeMgr");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0344");
			oGroup.getChildAuthorityItemList().add(oItem1);			
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("");
			oItem1.setName("z_0345");// 编辑编号
			oItem1.setCode("2001_CodeMgr_edit");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0344");
			oGroup.getChildAuthorityItemList().add(oItem1);			
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("systemSettingDesc");
			oItem1.setName("systemSetting");//系统参数设置管理
			oItem1.setCode("systemSetting");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("systemSetting");
			oGroup.getChildAuthorityItemList().add(oItem1);			
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();
			oItem1.setDesc("homepageConfig");
			oItem1.setName("x_0104");
			oItem1.setCode("2001_HomepageConfig");
			oItem1.setOwner(oGroup);
			oItem1.setPageName("x_0104");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("_Data_Center");
			oItem1.setName("z_0497");//数据中心
			oItem1.setCode(CommonAuthorityCode._Data_Center.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0497");
			oGroup.getChildAuthorityItemList().add(oItem1);
		}
		{
			AuthorityItem oItem1 = new AuthorityItem();// {{ //
			oItem1.setDesc("_Web_Chat");
			oItem1.setName("z_0498");//培训交流
			oItem1.setCode(CommonAuthorityCode._Web_Chat.toString());
			oItem1.setOwner(oGroup);
			oItem1.setPageName("z_0498");
	    	oGroup.getChildAuthorityItemList().add(oItem1);
		}
		
		oGroup.setName("3000_BasicSettingmgr");// 基础设置权限
		oGroup.setDes("BasicSetting");
		oGroup.setId("BasicSettingmgrNode");
		return oGroup;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryWFTypeTree(HttpServletRequest request) {
		// TODO Auto-generated method stub
		WFClass oRoot = null;
		if (StringUtils.isNotBlank(request.getParameter("type"))) {
			oRoot = dao.findById(request.getParameter("type").equals("ApplyADITable") ? "OrganizeWFID" : "TrainWFID", WFClass.class);
		} else {
			oRoot = dao.findById(WFClass.RootID, WFClass.class);
		}

		return oRoot.getTree();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querywf(HttpServletRequest request) {
		// TODO Auto-generated method stub

		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		WFClass wfClass = null ;
		if(request.getParameter("id") != null && !request.getParameter("id").isEmpty())
		{
			wfClass = dao.findById(CommonHelper.getParam(request.getParameterMap(), "id"), WFClass.class);
		}
		else
		{
			wfClass = dao.findById(WFClass.RootID, WFClass.class);
		}
		List<ActionStart> oStartList = new ArrayList<ActionStart>();

		wfClass.getAllChild(oStartList);

		List<ActionStart> oList = new ArrayList<ActionStart>();

		for (ActionStart iter : oStartList) {

			if (iter.isBdelete()) {
				continue;
			}
			if (StringUtils.isNotBlank(request.getParameter("type")) && !request.getParameter("type").equals(iter.getName())) {
				continue;
			}
			if ( CommonHelper.getParam(request.getParameterMap(), "name")  != null && !CommonHelper.getParam(request.getParameterMap(), "name").isEmpty()) {

				// if (iter.name.indexOf(CommonHelper.getParam(request.getParameterMap(),
				// "name")) >= 0) {
				if (LangHelper.getMessage(iter.getName())
						.indexOf(CommonHelper.getParam(request.getParameterMap(), "name")) >= 0) {
					oList.add(iter);
				}
			} else {
				oList.add(iter);
			}
		}

	     oList.sort(Comparator.comparing(ActionStart::getName));
		for (int i = nStartIndex; i < oList.size() && i < nStartIndex + nRowsCount; ++i) {
			DataRow oRow = oTable.newRow();

			oRow.setValue("id", oList.get(i).getId());
			oRow.setValue("name", LangHelper.getMessage(oList.get(i).getName()));
			oRow.setValue("system", oList.get(i).isSystemitem() ? ""+LangHelper.getMessage("auto_676")+"" : ""+LangHelper.getMessage("auto_677")+"");
			oRow.setValue("state", !oList.get(i).bDisable ? ""+LangHelper.getMessage("auto_676")+"" : ""+LangHelper.getMessage("auto_677")+"");

			oRow.setValue("wfVersion",  oList.get(i).getWfVersion() );
			oRow.setValue("Des", oList.get(i).getDesc());

			String strName = "";
			String strID = "";

			for (TableBasic temptable : oList.get(i).getRefTable()) {
				if (strName == "") {
					strName = LangHelper.getMessage(temptable.getShowname());
					strID = temptable.getId();
					break;
				} else {
					strName += "," + LangHelper.getMessage(temptable.getShowname());
					strID += "," + temptable.getId();
				}
			}
			oRow.setValue("table", strName);
			oRow.setValue("tableid", strID);

			oTable.addRow(oRow);

		}

		return TableHelper.createJsonFromTable(request, oTable, oList.size());

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryWfInfo(HttpServletRequest request) {
		// TODO Auto-generated method stub

		ActionStart oStart = dao.findById(request.getParameter("id"), ActionStart.class);

		if (oStart == null) {
			return null;
		}

		if(oStart.getoWFClass() == null)
		{
			WFClass oRoot = dao.findById(WFClass.RootID, WFClass.class);
			
			List<ActionStart> oList = new ArrayList<ActionStart>();
			
			oRoot.getAllChild(oList);
			
			for(int i=0; i<oList.size(); ++i)
			{
				if(oList.get(i).getName().equals(oStart.getName()))
				{
					oStart = oList.get(i);
				}
			}
		}
		JSONObject ret = new JSONObject();
		ret.put("startid", oStart.getId());
		ret.put("data", oStart.getWFJSON());

		return ret;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject saveWF(HttpServletRequest request) {
		// TODO Auto-generated method stub

		String strDatga = request.getParameter("flowdata");

		return EditFlow(strDatga, Boolean.valueOf(request.getParameter("kill")));

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject EditFlow(String strDatga, boolean bKill) {

		JSONObject ret = new JSONObject();

		JSONArray data = JSONArray.parseArray(strDatga);
		String strStartID = null;

		for (int i = 0; i < data.size(); ++i) {
			if (data.getJSONObject(i).getString("type").equals("start")) {
				strStartID = data.getJSONObject(i).getString("id");
			}
		}

		Map<String, String> oOldToNewID = new HashMap<String, String>();

		try { // 选判断是否在流程在执行

			{

				{

					{

						if (bKill) {
							// KillWF( strStartID);
						}

						ActionStart oStart = dao.findById(strStartID, ActionStart.class);

						if (oStart == null) {
							return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2636")+"");
						}
						ActionStart oTempStart = oStart;

						oStart.setBdelete(true);

						boolean oldsystemitem = oStart.isSystemitem();
						oStart = initWF(oStart.getoWFClass().getId(), oStart.getoWFClass().getName(), oStart.getName());

						oStart.setSystemitem(oldsystemitem);
						oStart.setWfVersion(oTempStart.getWfVersion() + 1);
						oTempStart.getoWFClass().getWFSet().remove(oTempStart);

						oTempStart.getoWFClass().getWFSet().add(oStart);

					 
						oTempStart.setoWFClass(null);

						for (TableBasic iter : oTempStart.getRefTable()) {
							iter.setoActionStartID(oStart.getId());
							oStart.getRefTable().add(iter);
						}

						List<ActionBase> oListAction = new ArrayList<ActionBase>();

						Map<String, String> RequestFieldList = new HashMap<String, String>();

						for (int i = 0; i < data.size(); ++i) {
							ActionBase oTemp = null;
							if (data.getJSONObject(i).getString("type").equals(ActionType.Start)) {
								oTemp = oStart;

							} else if (data.getJSONObject(i).getString("type").equals(ActionType.End)) {
								oTemp = new ActionEnd();
								dao.save(oTemp);
								((ActionEnd) (oTemp)).setNote_CreaterEmployee(Boolean
										.valueOf((data.getJSONObject(i).getString("note_CreaterEmployee"))));

								List<String> oNoteEmployeeList = null;
								if (!data.getJSONObject(i).getString("note_employeeid").isEmpty()) {

									oNoteEmployeeList = CommonHelper
											.splitToArry(data.getJSONObject(i).getString("note_employeeid"), ",");

									for (int j = 0; j < oNoteEmployeeList.size(); ++j) {
										((ActionEnd) (oTemp)).getNote_employee()
												.add(dao.findById(oNoteEmployeeList.get(j), Employee.class));
									}
								}

							}
							else if (data.getJSONObject(i).getString("type").equals(ActionType.Delete)) {
								oTemp = new ActionDelete();
								dao.save(oTemp);
							}
							else if (data.getJSONObject(i).getString("type").equals(ActionType.Decision)) {
								oTemp = new ActionDecision();
								dao.save(oTemp);
								((ActionDecision) oTemp).setTrueTitle(data.getJSONObject(i).getString("refTrueTitle"));
								((ActionDecision) (oTemp)).setFalseTitle(data.getJSONObject(i)
										.getString("refFalseTitle"));
								((ActionDecision) (oTemp)).setTrueRule(data.getJSONObject(i).getString("TrueRule"));
								((ActionDecision) (oTemp)).setFalseisnopass(data.getJSONObject(i)
										.getBooleanValue("falseisnopass"));

							} else if (data.getJSONObject(i).getString("type").equals(ActionType.Action)) {
								oTemp = new ActionNode();
								dao.save(oTemp);
								((ActionNode) oTemp).setNeedalldeal(data.getJSONObject(i).getBooleanValue("needalldeal"));

								((ActionNode) oTemp).setDealtype(DEALTYPE
										.values()[(data.getJSONObject(i).getIntValue("dealtype"))]);
								((ActionNode) oTemp).setDealmaxtime(Double
										.valueOf(data.getJSONObject(i).getString("dealmaxtime")));
								((ActionNode) oTemp).setActionType(ActionNode.ACTIONTYPE
										.values()[(data.getJSONObject(i).getIntValue("actionType"))]);
								((ActionNode) oTemp).setNote_CreaterEmployee(Boolean
										.valueOf(data.getJSONObject(i).getString("note_CreaterEmployee")));

								((ActionNode) oTemp).setParamID(data.getJSONObject(i).getString("paramID"));
								((ActionNode) oTemp).setParamValue(data.getJSONObject(i).getString("paramValue"));

								((ActionNode) oTemp).setOper_argee(data.getJSONObject(i).getBooleanValue("oper_argee")); // true为
																														// 同意
																														// 可见
								((ActionNode) oTemp).setOper_disagree(data.getJSONObject(i)
										.getBooleanValue("oper_disagree")); // true为 不同意 可见
								((ActionNode) oTemp).setOper_save(data.getJSONObject(i).getBooleanValue("oper_save")); // true为
																														// 保留意见
																														// 可见
								((ActionNode) oTemp).setOper_check(data.getJSONObject(i).getBooleanValue("oper_check")); // true为
																														// 签收
																														// 可见
								((ActionNode) oTemp).setOper_change(data.getJSONObject(i).getBooleanValue("oper_change")); // true为委托可见
								((ActionNode) oTemp).setCaneditfieldid(data.getJSONObject(i).getString("caneditfieldid")); // true为委托可见
								((ActionNode) oTemp).setCaneditfield (data.getJSONObject(i).getString("caneditfield")); // true为委托可见

								((ActionNode) oTemp).setOper_sub(data.getJSONObject(i).getBooleanValue("oper_sub")); // true为
																													// 签收
																													// 可见
								((ActionNode) oTemp).setOper_delete(data.getJSONObject(i).getBooleanValue("oper_delete")); // true为委托可见

								List<String> oNoteEmployeeList = null;

								if (data.getJSONObject(i).getString("note_employeeid") != null
										&& !data.getJSONObject(i).getString("note_employeeid").isEmpty()) {

									oNoteEmployeeList = CommonHelper
											.splitToArry(data.getJSONObject(i).getString("note_employeeid"), ",");

									for (int j = 0; j < oNoteEmployeeList.size(); ++j) {
										((ActionNode) oTemp).getNote_employee()
												.add(dao.findById(oNoteEmployeeList.get(j), Employee.class));
									}
								}

							} else {
								continue;
							}

							oOldToNewID.put(oTemp.getId(), data.getJSONObject(i).getString("id"));

							// oTemp.ID = data[i].id;
							oTemp.setLeft(data.getJSONObject(i).getInteger("left"));
							oTemp.setTop(data.getJSONObject(i).getInteger("top"));
							oTemp.setWidth(data.getJSONObject(i).getInteger("width"));
							oTemp.setHeight(data.getJSONObject(i).getInteger("height"));
							oTemp.setTitle(data.getJSONObject(i).getString("title"));
							oTemp.setNeedsign(data.getJSONObject(i).getString("needsign").equals("1"));
							oListAction.add(oTemp);

						}

						for (int i = 0; i < data.size(); ++i) {
							ActionLine oTemp = null;

							if (!data.getJSONObject(i).getString("type").equals(ActionType.Line)) {
								continue;
							}

							oTemp = new ActionLine();
							dao.save(oTemp);
							// oTemp.ID = data[i].id;
							String oldLineID = data.getJSONObject(i).getString("id");
							ActionBase oStartRef = null;
							ActionBase oEndRef = null;

							for (int j = 0; j < oListAction.size(); ++j) {

								if (oOldToNewID.get(oListAction.get(j).getId())
										.equals(data.getJSONObject(i).getString("startrefid"))) {
									oStartRef = oListAction.get(j);
								}

								if (oOldToNewID.get(oListAction.get(j).getId())
										.equals(data.getJSONObject(i).getString("endrefid")))

								{
									oEndRef = oListAction.get(j);
								}
							}

							oTemp.setStartRef(oStartRef);
							oTemp.setEndRef(oEndRef);

							if (oStartRef instanceof ActionStart) {
								((ActionStart) (oStartRef)).setRefShape(oTemp);
							}
							if (oStartRef instanceof ActionNode) {
								((ActionNode) (oStartRef)).addOutShape(oTemp);
							}
							if (oStartRef instanceof ActionEnd) {
								((ActionEnd) (oStartRef)).addOutShape(oTemp);
							}
							if (oStartRef instanceof ActionDelete) {
								((ActionDelete) (oStartRef)).getRefShapeSet().add(oTemp);
							}
							if (oStartRef instanceof ActionDecision) {

								for (int t = 0; t < data.size(); ++t) {
									if (data.getJSONObject(t).getString("type").equals(ActionType.Decision)) {
										if (data.getJSONObject(t).getString("id")
												.equals(oOldToNewID.get(oStartRef.getId()))) {

											if (data.getJSONObject(t).getString("True") != null && data.getJSONObject(t).getString("True").equals(oldLineID)) {
												((ActionDecision) (oStartRef)).refTrueShape = oTemp;
											}
											if (data.getJSONObject(t).getString("False") != null && data.getJSONObject(t).getString("False").equals(oldLineID)) {
												((ActionDecision) (oStartRef)).refFalseShape = oTemp;
											}

										}

									}
								}
							}

							if (oEndRef instanceof ActionEnd) {
								((ActionEnd) (oEndRef)).RefShapeSet.add(oTemp);
							}
							  if (oEndRef instanceof ActionDelete)
							  {
							  ((ActionDelete)(oEndRef )).getRefShapeSet().add(oTemp);
							  }
							if (oEndRef instanceof ActionNode) {
								((ActionNode) (oEndRef)).addInShape(oTemp);
							}
							if (oEndRef instanceof ActionDecision) {
								((ActionDecision) (oEndRef)).RefInShapeSet.add(oTemp);

							}

							oListAction.add(oTemp);
							oOldToNewID.put(oTemp.getId(), oldLineID);

						}

						// 判断是否只有一个制单

						int nInitCount = 0;
						for (int i = 0; i < oListAction.size(); ++i) {
							if (oListAction.get(i) instanceof ActionLine) {
								if (((ActionLine) (oListAction.get(i))).getEndrefshape() == null
										|| ((ActionLine) (oListAction.get(i))).getStartrefshape() == null) {
									throw new Exception(""+LangHelper.getMessage("auto_2637")+"");
								}

							} else if (oListAction.get(i) instanceof ActionNode) {
								if (((ActionNode) (oListAction.get(i))).getActionType() == ActionNode.ACTIONTYPE.init) {
									nInitCount++;
								}

								if (((ActionNode) (oListAction.get(i))).getRefInShapeSet().size() == 0
										|| ((ActionNode) (oListAction.get(i))).getRefOutShape() == null) {
									throw new Exception(""+LangHelper.getMessage("auto_2638")+" "+LangHelper.getMessage("auto_2639")+"!");
								}

							} else if (oListAction.get(i) instanceof ActionDecision) {
								if (((ActionDecision) (oListAction.get(i))).refTrueShape == null
										|| ((ActionDecision) (oListAction.get(i))).refFalseShape == null
										|| ((ActionDecision) (oListAction.get(i))).RefInShapeSet.size() == 0) {
									throw new Exception(""+LangHelper.getMessage("auto_2640")+"!");
								}
							} else if (oListAction.get(i) instanceof ActionEnd) {
								if (((ActionEnd) (oListAction.get(i))).RefShapeSet.size() == 0) {
									throw new Exception(""+LangHelper.getMessage("auto_2638")+" "+LangHelper.getMessage("auto_2641")+"!");
								}
							}
							else if (oListAction.get(i) instanceof ActionDelete) {
								if (((ActionDelete) (oListAction.get(i))).getRefShapeSet().size() == 0) {
									throw new Exception(""+LangHelper.getMessage("auto_2638")+" "+LangHelper.getMessage("auto_2642")+"!");
								}
							}
						}

						if (nInitCount == 0) {
							throw new Exception(""+LangHelper.getMessage("auto_2643")+"!");
						} else if (nInitCount > 1) {
							throw new Exception(""+LangHelper.getMessage("auto_2644")+"1"+LangHelper.getMessage("auto_1864")+"!");
						}

						if (!(((ActionLine) (oStart.getRefShape())).getEndrefshape() instanceof ActionNode)) {
							throw new Exception(""+LangHelper.getMessage("auto_2638")+" "+LangHelper.getMessage("auto_2645")+"!");
						}
						// 判断是所有节点的引入与引出是否正确
						dao.save(oStart);

						ret = OperResult.CreateResult(OperResult.Success, oStart.getId());

					}

				}

			}

		}

		catch (Exception ex) {

			ex.printStackTrace();
			ret = OperResult.CreateResult(OperResult.Failed, ex.getMessage());

		}

		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querytablefieldfornextemployee(HttpServletRequest request) {
		// TODO Auto-generated method stub

		List<TableBasic> oList = dao.findByHQL(
				"from TableBasic as T where T.oActionStartID=\'" + request.getParameter("wfid") + "\'",
				TableBasic.class);

		TableBasic oTable = null;
		if (oList.size() > 0) {
			oTable = oList.get(0);
		}

		return oTable.getTableFieldForNextEmployeeJsonData();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public String getWorkFlowNameById(String applyworkFlowID) {
		// TODO Auto-generated method stub

		if(applyworkFlowID == null || applyworkFlowID.isEmpty())
		{
			return "";
		}
		ActionStart start = dao.findById(applyworkFlowID, ActionStart.class);
		return LangHelper.getMessage(start.getName()) + " ("+LangHelper.getMessage("auto_1219")+":"  + start.getWfVersion()+")";
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject querycheckfield(HttpServletRequest request) {

		List<TableBasic> oList = dao.findByHQL(
				"from TableBasic as T where T.oActionStartID=\'" + request.getParameter("wfid") + "\'",
				TableBasic.class);
		if(oList.size() == 0)
		{
			
			JSONObject ret = new JSONObject();			
			TableBasic temp = new TableBasic();			
			ret.put("data", temp.getCheckFiledByJsonData());

			return ret;
		}
		TableBasic oTable = oList.get(0);

		JSONObject ret = new JSONObject();
		ret.put("data", oTable.getCheckFiledByJsonData());

		return ret;

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addWorkFlow(HttpServletRequest request) {
		// TODO Auto-generated method stub

		WFClass oclass = dao.findById(request.getParameter("parentid"), WFClass.class);

		ActionStart start = createWF(request.getParameter("name"), oclass);

		start.setSystemitem(false);

		dao.save(start);

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject delworkflow(HttpServletRequest request) {
		// TODO Auto-generated method stub

		ActionStart oclass = dao.findById(request.getParameter("id"), ActionStart.class);
		
		if(oclass.isSystemitem())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_2789")+"");
		}
		oclass.setBdelete(true);

		dao.update(oclass);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querydetail(HttpServletRequest request) {
		// TODO Auto-generated method stub

		TableBasic oTable = dao.findById(request.getParameter("tableid"), TableBasic.class);

		return oTable.getTableDetail(this.getMediator(), dao, request.getParameterMap());
	}

	public String getWFInstanceCurActionID(String oWFInstaneID) {
		// TODO Auto-generated method stub

		if (oWFInstaneID == null || oWFInstaneID.isEmpty()
				|| dao.findById(oWFInstaneID, WorkFlowInstance.class) == null) {
			return "";
		}
		return dao.findById(oWFInstaneID, WorkFlowInstance.class).getCurActionNode().getId();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject tablehislog(HttpServletRequest request) {
		// TODO Auto-generated method stub

		if (request.getParameter("tableid") == null || request.getParameter("tableid").isEmpty()) {
			return new JSONObject();
		}
		TableBasic oTableBasic = dao.findById(request.getParameter("tableid"), TableBasic.class);

		DataTable oTable = TableHelper.CreateTable(request);

		for (HistoryOperItem oItem : oTableBasic.getHisOperItemSet()) {
			DataRow oRow = oTable.newRow();
			JSONObject empObj=this.mediator.getEmployeeByID(oItem.getDealEmployeeID());
			oRow.setValue("name", empObj.getString("name"));
			oRow.setValue("depart", empObj.getString("depart"));
			oRow.setValue("dealtime", oItem.getDealTime().toString());
			oRow.setValue("OperName", LangHelper.getMessage(oItem.operType));
			oRow.setValue("dealresoult", LangHelper.getMessage(oItem.getDealResult()));
			oRow.setValue("Des", oItem.getDealDes());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, oTable.getRows().size());

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryoperlist(HttpServletRequest request) {
		// TODO Auto-generated method stub

		TableBasic oTable = dao.findById(request.getParameter("tableid"), TableBasic.class);
		List<PendingTableItem> oQeruyPendTable = dao
				.findByHQL(
						" from PendingTableItem as P where P.table.id =\'" + request.getParameter("tableid")
								+ "\' and P.pendingEmployee.id=\'" + GlobalInfo.getUserInfo() + "\'",
						PendingTableItem.class);

		if (oQeruyPendTable.size() == 0) {

			String strResult = String.format(
					"{\"oper_argee\":%s, \"oper_disagree\":%s, \"oper_check\":%s, \"oper_save\":%s, \"oper_change\":%s}",
					"false", "false", "false", "false", "false");

			return JSONObject.parseObject(strResult);
		} else {
			
			if(oTable.getoWFInstaneID() == null){//解决表单生效后WorkFlowInstance被置空的情况下 程序报错的问题
				return null;
			}
			
			WorkFlowInstance oInstance = dao.findById(oTable.getoWFInstaneID(), WorkFlowInstance.class);
			ActionNode oActionNote = dao.findById(oInstance.getCurActionNode().getId(), ActionNode.class);// dao.findById(oInstance,
																										// entity)
																										// oSession.Get<ActionNode>(oInstance.curActionNode.ID);

			String strResult = String.format(
					"{\"oper_argee\":%s, \"oper_disagree\":%s, \"oper_check\":%s, \"oper_save\":%s, \"oper_change\":%s, \"oper_sub\":%s, \"oper_delete\":%s}",
					oActionNote.isOper_argee() ? "true" : "false", oActionNote.isOper_disagree() ? "true" : "false",
					oActionNote.isOper_check() ? "true" : "false", oActionNote.isOper_save() ? "true" : "false",
					oActionNote.isOper_change() ? "true" : "false", oActionNote.isOper_sub() ? "true" : "false",
					oActionNote.isOper_delete() ? "true" : "false");

			return JSONObject.parseObject(strResult);
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectMyApply(HttpServletRequest request) {
		// TODO Auto-generated method stub

		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("T.id like \'%" + request.getParameter("name") + "%\'");
		}
		
		String order = "";
		if (request.getParameter("sidx").toString().equals("id")) {
			order = " order by T.id " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("inittime")) {
			order = " order by T.initTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by T.showname " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("state")) {
			order = " order by T.state " + request.getParameter("sord").toString();
		}
			

		List<TableBasic> list = dao.findByHQL(
				"from TableBasic as T where T.createTableEmployeeID=\'" + GlobalInfo.getUserInfo() + "\' "
						+ TableHelper.buildfilter(oFitlerList, false) + order,
				TableBasic.class, nStartIndex, nRowsCount);
		int nTotalCount = Integer
				.parseInt(dao
						.findCountByHQL("select count(*) from TableBasic as T where T.createTableEmployeeID=\'"
								+ GlobalInfo.getUserInfo() + "\' " + TableHelper.buildfilter(oFitlerList, false))
						.toString());

		for (TableBasic iter : list) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("type", LangHelper.getMessage(iter.getShowname()));
			oRow.setValue("state", LangHelper.getMessage(iter.getState().toString()));
			oRow.setValue("inittime", iter.getInitTime().toString());
			oRow.setValue("class", iter.getShowname());
			if (iter.getoWFInstaneID() != null && !iter.getoWFInstaneID().isEmpty()) {

				String str = "";

				if (dao.findById(iter.getoWFInstaneID(), WorkFlowInstance.class) != null) {
					for (EmployeeResultItem Eiter : dao.findById(iter.getoWFInstaneID(),
							WorkFlowInstance.class).getDealEmployeSet()) {
						if (str.isEmpty()) {
							str = Eiter.getoEmployee().getName();
						} else {
							str += "," + Eiter.getoEmployee().getName();
						}
					}
					oRow.setValue("dealer", str);
				} else {

				}
			}

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@SuppressWarnings("deprecation")
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querytablelist(HttpServletRequest Request)    {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTabe = TableHelper.CreateTable(Request);
		int nStartIndex = ((Integer.parseInt(Request.getParameter("page"))) - 1)
				* Integer.parseInt(Request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(Request.getParameter("rows"));

		String strRange = Request.getParameter("range");

		String strNeedTypeCmd = "";
		@SuppressWarnings("rawtypes")
		org.hibernate.query.Query oQueryCount = null;
		@SuppressWarnings("rawtypes")
		org.hibernate.query.Query oQuery = null;

		String strFilterStart = "";
		String strFilterEnd = "";
		
		if (Request.getParameter("tablefilter_tableinitstart") != null && !Request.getParameter("tablefilter_tableinitstart").isEmpty() 
				 ) {
			strFilterStart = " and TB.initTime >=\'"+ Request.getParameter("tablefilter_tableinitstart") + "\'";
		}
		 
		 
	 
		if ( Request.getParameter("tablefilter_tableinitend") != null&&!Request.getParameter("tablefilter_tableinitend").isEmpty() 
				 ) {
			
			
			try {
				java.util.Date data = CommonHelper.getDate(CommonHelper.PaserToTimestammp(	Request.getParameter("tablefilter_tableinitend"), "yyyy-MM-dd"));
				data.setDate(data.getDate() + 1);
				strFilterEnd = " and TB.initTime <\'"+ CommonHelper.formatData(data, "yyyy-MM-dd") + "\'";
				
		
				
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			
		 
			
			
		}
		
		boolean filterClass= Request.getParameter("TableType") != null  &&   !Request.getParameter("TableType").isEmpty() ?  true : false ;//判断是否根据表单类型查询
		String filterState= Request.getParameter("filterState"); 
				
		if (strRange.equals( "2")) {
			String strTableStat = "";

			if(filterClass){
				if ( Request.getParameter("tablestate") != null && !Request.getParameter("tablestate").isEmpty() 
						) {
					strTableStat = " and TB.state=:TBState ";
				}
			}else{
				strTableStat = filterState != null && !filterState.equals("Applying") ?  " and TB.state !=0 " : " and TB.state=0 ";
			}

		
			
		 
			
			
			if (!(Request.getParameter("tablestateex") == null || Request.getParameter("tablestateex").isEmpty())) {

				JSONArray oStateList = JSONArray.parseArray(Request.getParameter("tablestateex"));

				String stateCmd = "";

				for (int i = 0; i < oStateList.size(); ++i) {
					String iter = oStateList.getString(i);
					if (stateCmd == "") {
						stateCmd = " TB.state=\'" + iter + "\'";
					} else {
						stateCmd += " or TB.state=\'" + iter + "\'";
					}
				}

				strTableStat = "and (" + stateCmd + ")";
			}
			String strTableid = "";

			String strtableinitstart = "";

			String strtableinitend = "";

			String strtablefilter_initemploeeid = "";

			if ( Request.getParameter("tablefilter_initemploeeid") != null &&!Request.getParameter("tablefilter_initemploeeid").isEmpty()
					) {

				strtablefilter_initemploeeid = " and TB.createTableEmployeeID=:tablefilter_initemploeeid";// +Request["tablefilter_initemploeeid"]
																											// + "\'";
			}

			String strtablefilter_creater = "";

			String strtablefilter_depid = "";

			if ( Request.getParameter("tablefilter_depid") != null && !Request.getParameter("tablefilter_depid").isEmpty()
					 ) {
				strtablefilter_depid = " and TB.CreateTableEmployee.ParentDep.ID=:tablefilter_depid";// +Request["tablefilter_depid"]
																										// + "\'";
			}

			String strFilterForFile = "";

			String strFilterShowName = filterClass ?  " and TB.showname=:ShowName " : "";
			String strbydealstate = "";

			Employee oCurEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

			TableBasic oTable = filterClass ? dao.findById(Request.getParameter("TableType"), TableBasic.class) : new TableBasic();
			String strOtherFilter = "";
			try {
				strOtherFilter = oTable.GetFilter(this.getMediator(),dao, Request, "TB");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
						
			String strQueryCount = "";
			if(filterClass){
				strQueryCount = String.format(
						"select count(*) from %s as TB where  ((  TB  in (  select TP.table from HistoryOperItem  as TP where TP.table.class=%s and TP.dealEmployeeID=:idEmployee)"
								+ " or  ( TB in ( select TP.table from PendingTableItem  as TP where TP.table.class=%s and TP.pendingEmployee.id=:idEmployee))))"
							,
						Request.getParameter("TableType"),Request.getParameter("TableType"),Request.getParameter("TableType"));
			}else{
				strQueryCount = String.format(
						"select count(*) from TableBasic as TB where  ((  TB  in (  select TP.table from HistoryOperItem  as TP where TP.dealEmployeeID=:idEmployee)"
								+ " or  ( TB in ( select TP.table from PendingTableItem  as TP where TP.pendingEmployee.id=:idEmployee))))"
							);
			}

			
			strQueryCount += 	 strTableStat + strTableid + strtableinitstart + strtablefilter_creater + strOtherFilter
					+ strbydealstate + strtableinitend + strtablefilter_initemploeeid + strtablefilter_depid
					+ strFilterForFile + strFilterShowName + strFilterStart + strFilterEnd;
			String strOrder = "";

			strOrder = oTable.GetOrderCmd("TB", Request);

			if (!strOrder.isEmpty()) {
				strOrder = strOrder + Request.getParameter("sord");
			}

			String strQuery = "";
			
			if(filterClass){
				strQuery = String.format(
						"from %s as TB where   ((  TB  in ( select T.table from HistoryOperItem  as T where T.table.class=%s and T.dealEmployeeID=:idEmployee) "
								+ "  or  ( TB in( select TP.table from PendingTableItem  as TP where TP.table.class=%s and TP.pendingEmployee.id=:idEmployee))) )"
								,
						Request.getParameter("TableType"),Request.getParameter("TableType"),Request.getParameter("TableType"));
			}else{
				strQuery = String.format(
						"from TableBasic as TB where   ((  TB  in ( select T.table from HistoryOperItem  as T where T.dealEmployeeID=:idEmployee) "
								+ "  or  ( TB in( select TP.table from PendingTableItem  as TP where TP.pendingEmployee.id=:idEmployee))) )"
								);
			}
			
			
			
			 
			strQuery +=   strTableStat + strTableid + strtableinitstart + strbydealstate + strtableinitend
					+ strtablefilter_creater + strOtherFilter + strtablefilter_initemploeeid+ strFilterStart + strFilterEnd
					+ strtablefilter_depid + strFilterShowName + strOrder;
			 
			oQueryCount = dao.getSession().createQuery(strQueryCount);
			 
			oQuery = dao.getSession().createQuery(strQuery);

			if(filterClass){
				oQuery.setString("ShowName", oTable.getShowname());
				oQueryCount.setString("ShowName", oTable.getShowname());
				
				if ( Request.getParameter("tablestate") != null && !Request.getParameter("tablestate").isEmpty() ) {
					oQuery.setString("TBState", Request.getParameter("tablestate"));
					oQueryCount.setString("TBState", Request.getParameter("tablestate"));
				}
			}
			oQuery.setString("idEmployee", GlobalInfo.getUserInfo());
			oQueryCount.setString("idEmployee", GlobalInfo.getUserInfo());

			

		}
		if (strRange.equals("1")) // 待办类型
		{

			if (!Request.getParameter("needtype").equals("0") && Request.getParameter("needtype") != null) {
				strNeedTypeCmd = " and P.tableNeedType=:NeedType";// +Convert.ToInt32(TABLEOPERTYPE.APPLYTYPE);
			}
			String strTableid = "";

			String strtableinitstart = "";

			String strtableinitend = "";
			
			
			if (Request.getParameter("tablefilter_tableinitstart") != null && !Request.getParameter("tablefilter_tableinitstart").isEmpty() 
					 ) {
				strtableinitstart = " and P.table.initTime >=\'"+ Request.getParameter("tablefilter_tableinitstart") + "\'";
			}
			 
			 
		 
			if ( Request.getParameter("tablefilter_tableinitend") != null&&!Request.getParameter("tablefilter_tableinitend").isEmpty() 
					 ) {
				
				
				try {
					java.util.Date data = CommonHelper.getDate(CommonHelper.PaserToTimestammp(	Request.getParameter("tablefilter_tableinitend"), "yyyy-MM-dd"));
					data.setDate(data.getDate() + 1);
					
					
					
					strtableinitend = " and P.table.initTime <\'"+ CommonHelper.formatData(data, "yyyy-MM-dd") + "\'";
					
					
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				
			 
				
				
			}
			
			
			

			String strtablefilter_initemploeeid = "";

			if (Request.getParameter("tablefilter_initemploeeid") != null
					&& !Request.getParameter("tablefilter_initemploeeid").isEmpty()) {
				strtablefilter_initemploeeid = " and P.table.createTableEmployeeID=:tablefilter_initemploeeid";// +Request["tablefilter_initemploeeid"]
																												// +
																												// "\'";
			}
			String strtablefilter_creater = "";

			String strtablefilter_depid = "";
 
		 	 

			 

			String strFilterShowName = filterClass ? " and P.table.showname=:ShowName " : "";

			String strOrder = "";

			TableBasic oTable = filterClass ?  dao.findById(Request.getParameter("TableType"), TableBasic.class) : new TableBasic();
			String strOtherFilter = "";
			try {
				strOtherFilter = oTable.GetFilter(this.getMediator(),dao, Request, "TT");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			strOrder = oTable.GetOrderCmd("TT", Request);

			if (strOrder != "") {
				strOrder = strOrder + Request.getParameter("sord");
			}

			String tableType= filterClass ? Request.getParameter("TableType") : "TableBasic";
			
			oQuery = dao.getSession().createQuery("from " + tableType
					+ " as TT where TT.id in ( select P.table.id from PendingTableItem as P where P.pendingEmployee.id =\'"+ GlobalInfo.getUserInfo()+"\' " 
					+ strNeedTypeCmd + strTableid +   strtableinitstart + strtableinitend + strtablefilter_initemploeeid
					+ strtablefilter_creater + strtablefilter_depid + strFilterShowName + ")" + strOtherFilter
					+ strOrder);

			
			
		 
		
		
		
				
				
			oQueryCount = dao.getSession().createQuery("select count(*) from " + tableType
					+ " as TT where TT.id in ( select P.table.id from PendingTableItem as P where P.pendingEmployee.id =\'"+ GlobalInfo.getUserInfo()+"\' " 
					+ strNeedTypeCmd + strTableid +   strtableinitstart + strtableinitend+ strtablefilter_initemploeeid
					+ strtablefilter_creater + strtablefilter_depid + strFilterShowName + ")" + strOtherFilter);

			if(filterClass){
				oQuery.setString("ShowName", Request.getParameter("TableType"));
				oQueryCount.setString("ShowName", Request.getParameter("TableType"));
			}
			 
			//oQueryCount.setString("EmployeeID", GlobalInfo.getUserInfo());
			if (!Request.getParameter("needtype").equals("0") && strRange.equals("1")
					&& Request.getParameter("needtype") != null) {
				oQuery.setInteger("NeedType", Integer.valueOf(Request.getParameter("needtype")));
				oQueryCount.setInteger("NeedType", Integer.valueOf(Request.getParameter("needtype")));

			}

		}

		if (Request.getParameter("tablefilter_initemploeeid") != null
				&& !Request.getParameter("tablefilter_initemploeeid").isEmpty()) {
			oQuery.setString("tablefilter_initemploeeid", Request.getParameter("tablefilter_initemploeeid"));
			oQueryCount.setString("tablefilter_initemploeeid", Request.getParameter("tablefilter_initemploeeid"));
		}
		if (  Request.getParameter("tablefilter_depid") != null && !Request.getParameter("tablefilter_depid").isEmpty() ) {
			oQuery.setString("tablefilter_depid", Request.getParameter("tablefilter_depid"));
			oQueryCount.setString("tablefilter_depid", Request.getParameter("tablefilter_depid"));
		}

		/*if (  Request.getParameter("creater") != null && !Request.getParameter("creater").isEmpty() ) {
			List<String> empIdList= mediator.getAllEmployeeIDByName(Request.getParameter("creater"));			
			oQuery.setParameterList("empIdList",empIdList);  
			oQueryCount.setParameterList("empIdList", empIdList);  
		}*/
		
		nTotalCount = Integer.valueOf(oQueryCount.uniqueResult().toString());// .UniqueResult<Int64>();

		oQuery.setFirstResult(nStartIndex);
		oQuery.setMaxResults(nRowsCount);

		@SuppressWarnings("unchecked")
		List<TableBasic> oTableList = (List<TableBasic>) oQuery.list();

		for (int i = 0; i < oTableList.size(); ++i) {
			DataRow oRow = oTabe.newRow(); 
			oTabe.addRow(oRow);
			oRow.setValue("id", oTableList.get(i).getId() ); 
			oRow.setValue("statecode", oTableList.get(i).getState().value);
			oRow.setValue("state", oTableList.get(i).getStateText());
			Employee employee = dao.findById(oTableList.get(i).getCreateTableEmployeeID() , Employee.class);
			oRow.setValue("name", employee.getName());
			oRow.setValue("departmentname", (employee.getDepartment() == null) ? "" : employee.getDepartment().getName());//添加管理员账号创建表单时部门为空判断
			try {
				oRow.setValue("inittime",  CommonHelper.formatTimestampToDate(oTableList.get(i).getInitTime(), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				oRow.setValue("inittime",  "");
			}
			
			if(oTableList.get(i).getoWFInstaneID() != null && !oTableList.get(i).getoWFInstaneID().isEmpty())
			{
				WorkFlowInstance wfinstace =	dao.findById( oTableList.get(i).getoWFInstaneID(), WorkFlowInstance.class);
				
				
				if(wfinstace != null)
				{
					oRow.setValue("actionname",  wfinstace.getCurActionNode().getTitle());
				}

			}
	
			oRow.setValue("type", LangHelper.getMessage(oTableList.get(i).getShowname()));
			oRow.setValue("class", oTableList.get(i).getShowname());
			if (oTableList.get(i).getoWFInstaneID() != null && !oTableList.get(i).getoWFInstaneID().isEmpty()) {

				String str = "";

				if (dao.findById(oTableList.get(i).getoWFInstaneID(), WorkFlowInstance.class) != null) {
					for (EmployeeResultItem Eiter : dao.findById(oTableList.get(i).getoWFInstaneID(),
							WorkFlowInstance.class).getDealEmployeSet()) {
						if (str.isEmpty()) {
							str = Eiter.getoEmployee().getName();
						} else {
							str += "," + Eiter.getoEmployee().getName();
						}
					}
					oRow.setValue("dealer", str);
				} else {

				}
			}

			oTableList.get(i).setRowDataForList(oRow, Request);
		}

		return TableHelper.createJsonFromTable(Request, oTabe, nTotalCount);

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getnextdealemployeedetail(HttpServletRequest Request) {
		// TODO Auto-generated method stub
		String strResult = "";
        String strtableid = Request.getParameter("tableid");
        
        {
            //using (ITransaction oTransaction = oSession.BeginTransaction())
            {

                //IQuery oQuery = oSession.CreateQuery("from WorkFlowInstance as W where W.curTable.ID=:TableID");
                //oQuery.SetString("TableID", strtableid);
                WorkFlowInstance oInstance = dao.findById(dao.findById(  strtableid, TableBasic.class).getoWFInstaneID(),  WorkFlowInstance.class) ;// oQuery.UniqueResult<WorkFlowInstance>();

                if (oInstance != null)
                {
                
                    List<EmployeeResultItem> oList = new ArrayList<EmployeeResultItem>();

                    for  (EmployeeResultItem oTemp :   oInstance.getDealEmployeSet() )
                    {
                        if (oTemp.getResult().isEmpty() )
                        {

                            oList.add(oTemp);
                        }
                    }




              
                    Timestamp newTime =    new Timestamp(System.currentTimeMillis());
                    for (int i = 0; i < oList.size(); ++i)
                    {


                       PendingTableItem oPendingTableItem = oList.get(i).getoEmployee().getPendingSet(dao,null).get(strtableid);



                        strResult += String.format("{\"id\":\"%s\",\"name\":\"%s\", \"dep\":\"%s\", \"quarters\":\"%s\", \"quartersID\":\"%s\", \"time\":\"%s\"}",
                            String.valueOf(i),
                            oList.get(i).getoEmployee().getName(),
                            oList.get(i).getoEmployee().getDepartment() != null ?  oList.get(i).getoEmployee().getDepartment().getName() : "",
                            		oList.get(i).getoEmployee().getQuarters()== null?"":oList.get(i).getoEmployee().getQuarters().getName() ,
                            				oList.get(i).getoEmployee().getQuarters()== null?"":oList.get(i).getoEmployee().getQuarters().getId(),
                            		
                            		TimeUnit.MILLISECONDS.toHours((newTime.getTime() - oPendingTableItem.getAchieveTime().getTime()))
                             

                            );

                        if (i < oList.size() - 1)
                        {
                            strResult += ",";
                        }


                    }


                }
            }
        }
        
        JSONObject ret = new JSONObject();
        ret.put("data","["+ strResult+"]");
        return ret;
	}

	@Override
	public  List<Object> initDictionary() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Object initJobTask() {
		// TODO Auto-generated method stub
		return null;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject queryeditfield(HttpServletRequest request) throws Exception {
		// TODO Auto-generated method stub
		
		
		ActionStart start = dao.findById(request.getParameter("wfid"), ActionStart.class);
		
		if(start.getRefTable().size() > 0)
		{
		     TableBasic  table  = (TableBasic)start.getRefTable().toArray()[0];
		     
		     JSONArray data =  JSONArray.parseArray( table.getTableCanEditFieldJsonData( ));
		     
		     JSONObject ret = new JSONObject();
		     ret.put("data", data);
		     return ret;
		}
		
		return new JSONObject();
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject queryeditfieldbytableStep(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String strCaneditField = "";
		String strTableField = "";

		TableBasic oTableBasic = dao.findById(request.getParameter("tabletype"), TableBasic.class);

		strTableField = oTableBasic.getTableCanEditFieldJsonData();

		Boolean needsign = false;
		String strWFid = request.getParameter("wfid");

		if (strWFid.isEmpty() && (request.getParameter("tableid") == null || request.getParameter("tableid").isEmpty())) // 制单阶段
		{
			ActionStart oStart = dao.findById(oTableBasic.getoActionStartID(), ActionStart.class);
			if (oStart != null) {
				ActionLine oLine = dao.findById(oStart.getRefShape().getId(), ActionLine.class);
				ActionNode oNode = dao.findById(oLine.getEndrefshape().getId(), ActionNode.class);
				strCaneditField = (oNode.getCaneditfieldid());
				needsign = oNode.getNeedsign();
			}

		} else if (strWFid != "") {
			WorkFlowInstance oWFInstance = dao.findById(strWFid, WorkFlowInstance.class);
			ActionNode oNode = dao.findById(oWFInstance.getCurActionNode().getId(), ActionNode.class); // oSession.Get<ActionNode>(oWFInstance.curActionNode.ID);
			strCaneditField = (oNode.getCaneditfieldid());
			needsign = oNode.getNeedsign();
		}
		if ((strCaneditField == null || strCaneditField.isEmpty())) {
			strCaneditField = "[]";
		}
		if ((strTableField == null || strTableField.isEmpty())) {
			strTableField = "[]";
		}

		JSONObject ret = new JSONObject();
		ret.put("field", strTableField);
		ret.put("canedit", strCaneditField);
		ret.put("needsign", needsign ? "1" : "0");
		return ret;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryWfByType(HttpServletRequest request) {

		WFClass wfClass =dao.findById(WFClass.RootID, WFClass.class);

		List<ActionStart> oStartList = new ArrayList<ActionStart>();

		wfClass.getAllChild(oStartList);

		List<ActionStart> oList = new ArrayList<ActionStart>();

		for (ActionStart iter : oStartList) {

			if (iter.isBdelete()) {
				continue;
			}
			if (CommonHelper.getParam(request.getParameterMap(), "type") != null && !CommonHelper.getParam(request.getParameterMap(), "type").isEmpty()) {

				if (iter.getName().indexOf(CommonHelper.getParam(request.getParameterMap(), "type")) >= 0) {
					oList.add(iter);
				}
			}
		}
		JSONObject ret = new JSONObject();
		if(oList.size() >0){
			ret.put("id", oList.get(0).getId());
			ret.put("name",LangHelper.getMessage(oList.get(0).getName()));
			ret.put("wfVersion", oList.get(0).getWfVersion());
		}
		return  ret;
	}
	//根据table删除工作流
	public void delworkflow(Session oSession, String tableId) {
		
		List<WorkFlowInstance> wfs=dao.findByHQL(oSession,"from WorkFlowInstance where curTable.id=?0", WorkFlowInstance.class, tableId);
		
		for (WorkFlowInstance workFlowInstance : wfs) {
			

			workFlowInstance.getCurTable().forceDelete(oSession,dao);
			workFlowInstance.ClearNextEmployeeItem(oSession, dao);
			workFlowInstance.setCurTable(null);
			dao.delete(oSession, workFlowInstance);
		}
	}

}
