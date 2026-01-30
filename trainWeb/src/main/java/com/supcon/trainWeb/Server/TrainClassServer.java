package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Entity.ApplyAddTrainClass;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.CourseTaskMark;
import com.supcon.trainWeb.Entity.CourseTaskQuestion;
import com.supcon.trainWeb.Entity.CourseTaskQuestionAnswer;
import com.supcon.trainWeb.Entity.ESTrainClass;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainClassMember;
import com.supcon.trainWeb.Entity.TrainClassOverallComment;
import com.supcon.trainWeb.Entity.TrainClassTask;
import com.supcon.trainWeb.Entity.TrainClassTaskComment;
import com.supcon.trainWeb.Entity.TrainPlan;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.action.update.UpdateResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
 
 

@Component
public class TrainClassServer {
	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private EmployeeDao employeeDao;
	
	@Autowired
	public TrainWebServer trainWebServer;
	
	public EmployeeDao getEmployeeDao() {
		return employeeDao;
	}

	public void setEmployeeDao(EmployeeDao employeeDao) {
		this.employeeDao = employeeDao;
	}

	@Autowired
	public ExaminationReportDao examinationReportDao;
	@Autowired
	private RestHighLevelClient restHighLevelClient;

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditTrainClass(HttpServletRequest request, MultipartFile fromFile) {
 		TrainClass trainclass =null;
		JSONObject oldTrain=new JSONObject();
		if(request.getParameter("id") == null || request.getParameter("id").isEmpty())
		{
			trainclass = new TrainClass();
			trainclass.setId(UUID.randomUUID().toString());
			trainclass.setCode(GlobleCodeMsg.getInstance().getMaxTrainClassStr(dao,dao.getSession()) );
		}
		else 
		{
			trainclass = dao.findById(request.getParameter("id"), TrainClass.class);
			oldTrain=trainclass.getJSONData();
		}
		if (StringUtils.isNotBlank(request.getParameter("name")) &&
				(StringUtils.isBlank(request.getParameter("id")) || !oldTrain.getString("name").equals(request.getParameter("name")))) {
			// 新增或编辑时修改了名称
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from TrainClass as E where E.name = \'" + request.getParameter("name") + "\' and (E.isApply is null or E.isApply = 0) and " +
							"(E.ispart is null or E.ispart = 0) and E.class = TrainClass").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0740"));
			}
		}
		trainclass.Update(request, fromFile, dao);

		if(trainclass.isOpen()) {
			if(trainclass.getWfid().isEmpty())
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1919")+"");
			}
		}
		if (request.getParameter("starttime") != null && !request.getParameter("starttime").isEmpty()  && request.getParameter("endtime") != null && !request.getParameter("endtime").isEmpty() ) {
			if(request.getParameter("starttime").compareTo(request.getParameter("endtime") ) > 0)
			{
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1820")+"");
			}
		}
		
		String fileUrl="";
		if (trainclass.getImgServerPath() != null) {
			fileUrl=  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), trainclass.getImgServerPath());			
		}

		JSONObject obj=new JSONObject();
		obj.put("trainclassId", trainclass.getId());
		obj.put("fileUrl", fileUrl);
		
		if(request.getParameter("id") == null || request.getParameter("id").isEmpty())
		{
			dao.save(trainclass);	
		}
		else
		{
			dao.update(trainclass);
		}
		
		
//		if(request.getParameter("id") == null || request.getParameter("id").isEmpty())
//		{
//			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_94");
//		}
		//操作日志-创建、编辑班级
		JSONArray logParams=new JSONArray();
		String logDesc="editClass";
		ESTrainClass esTrainClass = new ESTrainClass();
		esTrainClass.setId(trainclass.getId());
		esTrainClass.setCode(trainclass.getCode());
		esTrainClass.setName(trainclass.getName());
		esTrainClass.setType(trainclass.getType() != null ? trainclass.getType().getName() : "");
		esTrainClass.setCreateBy(trainclass.getEmployee() != null ? (trainclass.getEmployee().getName() != null ? trainclass.getEmployee().getName() : "") : "");
		esTrainClass.setCreateTime(trainclass.getCreatertime());
		if (request.getParameter("id") != null && !request.getParameter("id").isEmpty()) {//编辑课程
			//只显示被修改过的属性
			boolean flag = false;
			if(!oldTrain.get("code").equals(trainclass.getCode())) { 
				logParams.add("4000_43"+":"+oldTrain.get("code")+"-->"+trainclass.getCode());
				flag = true;
			}
			if(!oldTrain.get("name").equals(trainclass.getName())) {
				logParams.add("auto_2467"+":"+oldTrain.get("name")+"-->"+trainclass.getName());
				flag = true;
			}
			if(oldTrain.get("typeid") == null ? trainclass.getType() != null : !oldTrain.get("typeid").equals(trainclass.getType().getId())) {
				logParams.add("auto_2386"+":"+oldTrain.get("type")+"-->"+trainclass.getType().getName());
				flag = true;
			}
			if(oldTrain.get("trainPlanid") == null ?   trainclass.getTrainPlan()!=null :   !oldTrain.get("trainPlanid").equals(trainclass.getTrainPlan()!=null?trainclass.getTrainPlan().getId():"")) {
				logParams.add("auto_652"+":"+oldTrain.get("trainPlan")+"-->"+trainclass.getTrainPlan()!=null?trainclass.getTrainPlan().getName():"");
			}
			if(oldTrain.get("startTime") == null ?   trainclass.getStartTime()  != null : !oldTrain.get("startTime").equals(trainclass.getStartTime())) {
				logParams.add("0000_starttime"+":"+oldTrain.get("startTime")+"-->"+trainclass.getStartTime());
			}
			if(oldTrain.get("endTime") == null ?   trainclass.getEndTime()  != null : !oldTrain.get("endTime").equals(trainclass.getEndTime())) {
				logParams.add("0000_endtime"+":"+oldTrain.get("endTime")+"-->"+trainclass.getEndTime());
			}
			if (flag) {
				try {
					SearchRequest searchRequest = new SearchRequest("trainclass_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", trainclass.getId());
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						UpdateRequest updateRequest = new UpdateRequest().index("trainclass_index").id(documentId);
						updateRequest.doc(JSON.toJSONString(esTrainClass), XContentType.JSON);
						UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
						System.out.println("updateResponse = " + updateResponse);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}else{
			logParams.add("4000_43"+":"+trainclass.getCode());
			logParams.add("auto_2467"+":"+trainclass.getName());
			logParams.add("auto_2386"+":"+trainclass.getType().getName());
			String starttime="";
			if(trainclass.getStartTime() != null){
				try {
					starttime =CommonHelper.formatTimestampToDate(trainclass.getStartTime(), "yyyy-MM-dd HH:mm");
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			String endtime="";
			if(trainclass.getEndTime() != null){
				try {
					endtime =CommonHelper.formatTimestampToDate(trainclass.getEndTime(), "yyyy-MM-dd HH:mm");
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			logParams.add("0000_starttime"+":"+starttime);
			logParams.add("0000_endtime"+":"+ endtime);
			logDesc="3000_94";
			try {
				IndexRequest indexRequest = new IndexRequest("trainclass_index", "_doc");
				indexRequest.source(JSON.toJSONString(esTrainClass), XContentType.JSON);
				IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
				System.out.println("indexResponse = " + indexResponse);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc,logParams.toJSONString());

		return OperResult.CreateResult(OperResult.Success,obj.toString());
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject queryTrainClass(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<TrainClass> courseList = null;

		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add(" (E.isApply is null or E.isApply=0) ");
		
		oFitlerList.add(" ( (E.ispart is null or E.ispart = 0) and E.class = TrainClass ) ");
		
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("E.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("type") != null && !request.getParameter("type").toString().isEmpty()) {
			oFitlerList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
		}
		if (request.getParameter("closestate") != null && !request.getParameter("closestate").toString().isEmpty()) {

			if (request.getParameter("closestate").equals("0")) {
				oFitlerList.add("(E.isClose is null  or E.isClose=0 )");
			}
			if (request.getParameter("closestate").equals("1")) {
				oFitlerList.add(" E.isClose=1" );
			}
		}
		if (request.getParameter("openstate") != null && !request.getParameter("openstate").toString().isEmpty()) {

			if (!request.getParameter("openstate").equals("-1")) {
				oFitlerList.add("E.isOpen=" + request.getParameter("openstate"));
			}
		}
		
		
		if (request.getParameter("typeid") != null && !request.getParameter("typeid").toString().isEmpty()) {
			CommTree otree = dao.findById(request.getParameter("typeid"), CommTree.class);
			
			List<CommTree> childTree  = new ArrayList<CommTree>();
			otree.getAllChildrenList(childTree);
			
			String str = "";
			for(CommTree Citer : childTree)
			{
				
				if(str.isEmpty())
				{
					str = "\'" + Citer.getId()+"\'";
				}
				else
				{
					str += ",\'" + Citer.getId()+"\'";
				}
			}
			if(!str.isEmpty())
			{
				oFitlerList.add("E.type.id in (" + str + ")");
			}
		}
		if (request.getParameter("state") != null && !request.getParameter("state").toString().isEmpty()) {

			if (!request.getParameter("state").equals("-1")) {
				oFitlerList.add("E.state=" + request.getParameter("state"));
			}
		}
		
		if (request.getParameter("planId") != null && !request.getParameter("planId").toString().isEmpty()) {
			oFitlerList.add("E.trainPlan.id ='" + request.getParameter("planId")+"'");
		}

		if (request.getParameter("selecttype") != null && !request.getParameter("selecttype").toString().isEmpty()) {

			if (request.getParameter("selecttype").equals("forcenter")) {
				oFitlerList.add("E.isOpen != 0");
				oFitlerList.add("E.state = 1");
				oFitlerList.add("(E.isClose = 0 or E.isClose is null)");	
			}

		}
		
		Set<String> departRange=new HashSet<String>();
		if(request.getParameter("auth_range")!=null){
			JSONObject ret =	CommonHelper.createAuthorityFilterByCode(request.getParameter("auth_range"), this.trainWebServer.getMediator(), "E.employee");
			 if(!ret.containsKey(Authority.isaddmin)) {
				  List<String> courseIdList =	dao.getSession().createSQLQuery(
						  "select  id   from TrainClass    where  '"+GlobalInfo.getUserInfo() 
						  +"' in  (select  Employee_id from TrainClass_Employee adminset1_ where TrainClass.id= TrainClass_id)").list();
				  String strFilterAdminCourse="";
				  for(String iter : courseIdList)
				  {
					  if(strFilterAdminCourse.isEmpty())
					  {
						  strFilterAdminCourse = "\'"+ iter +"\'";
					  }
					  else
					  {
						  strFilterAdminCourse += ",\'"+ iter +"\'";
					  }
				  }
				  
				  if(!strFilterAdminCourse.isEmpty())
				  {
					  strFilterAdminCourse = " E.id in ("+ strFilterAdminCourse+")";
				  }
				  
				  List<String> fitlerOrLister = new ArrayList<String>();
				  fitlerOrLister.add(strFilterAdminCourse);
				  
				  
					 fitlerOrLister.add(ret.getString("cmd"));
					 oFitlerList.add( TableHelper.buildOrfilter(fitlerOrLister) );
			 }
		}
		String order = "";

		if (request.getParameter("sidx").toString().equals("creatertime")) {
			order = " order by E.creatertime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by E.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("state")) {
			order = " order by E.state " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remark " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.type.name " + request.getParameter("sord").toString();
		} 
		if (request.getParameter("sidx").toString().equals("creater")) {
			order = " order by E.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("isopentext")) {
			order = " order by E.isOpen " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("start")) {
			order = " order by E.startTime " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("end")) {
			order = " order by E.endTime " + request.getParameter("sord").toString();
		}
		courseList = dao.findByHQL("from TrainClass as E " + TableHelper.buildfilter(oFitlerList, true) + order,
				TrainClass.class, nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from TrainClass  as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		Employee curEmployee = null;

		//筛选指定人的班级
		String searchEmpId= request.getParameter("empid") != null && !request.getParameter("empid").isEmpty() ? request.getParameter("empid") :GlobalInfo.getUserInfo();
		curEmployee = dao.findById(searchEmpId, Employee.class);
		
		Set<String> applyingTrainClassIds=getAllApplyingClassSet(dao,searchEmpId);
		
		
		for (TrainClass course : courseList) {//查询时已做分页处理
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", course.getId());
			oRow.setValue("name", course.getName());
			oRow.setValue("code", course.getCode());
			if (course.getType() != null) {
				oRow.setValue("type", course.getType().showCompleteContractor());
				oRow.setValue("typeid", course.getType().getId());
			}
			oRow.setValue("wfid", course.getWfid());
 			
			boolean hasIn = curEmployee !=null ? course.hasMember(curEmployee) : false;		
			oRow.setValue("hasin", hasIn);
			boolean hasApply = applyingTrainClassIds.contains(course.getId());
			oRow.setValue("hasapply", hasApply);
			
			
			oRow.setValue("wf", (course.getWfid() == null || course.getWfid().isEmpty()) ? ""
					: LangHelper.getMessage(trainWebServer.getMediator().getWorkFlowNameById(course.getWfid())));

			oRow.setValue("isopentext", course.isOpen() ? ""+LangHelper.getMessage("auto_676")+"" : ""+LangHelper.getMessage("auto_677")+"");
			oRow.setValue("isopen", course.isOpen() ? "1" : "0");
			oRow.setValue("isClose", course.getIsClose()?""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"");
			oRow.setValue("goal", course.getGoal());
			oRow.setValue("statecode", course.getState().getValue());
			oRow.setValue("state", course.getStateText());
			oRow.setValue("creater", course.getEmployee() == null ? "" : course.getEmployee().getName());
			oRow.setValue("remark", course.getRemark());
			oRow.setValue("creatertime", course.getCreatertime().toString());

			if (course.getTrainPlan() != null) {
				oRow.setValue("planName", course.getTrainPlan().getPlanTypeText()+":"+course.getTrainPlan().getName());
				oRow.setValue("planId", course.getTrainPlan().getId());
			}
			
			if(course.getTrainPlanActiveTable() != null){
				oRow.setValue("trainPlanActiveId", course.getTrainPlanActiveTable().getId());		
			}
			
			String str="";
			if (course.getImgServerPath() != null) {

				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
						+"://" + request.getServerName()//服务器地址 
						+ ":" + CommonHelper.getServerPort(request) //端口号 
						+ request.getContextPath() //应用名称，如果应用名称为
						; //请求参数	        
				//String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+course.getImgServerPath(); 	

				str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
				
				
				oRow.setValue("fileUrl", str);//文件URL地址
				oRow.setValue("filePath", course.getImgServerPath());//文件相对路径		
			}else{
				oRow.setValue("fileUrl", "");//文件URL地址
				oRow.setValue("filePath", "");//文件相对路径		
			}
			JSONObject operParam=new JSONObject();
			operParam.put("public", course.getState().ordinal());
			operParam.put("imgUrl", str);
		    oRow.setValue("oper", operParam.toJSONString());
		    
		    //为了适配移动端，添加开始时间和结束时间的信息
		    oRow.setValue("start", course.getStartTime() == null ? "":  CommonHelper.formatData( course.getStartTime(), "yyyy-MM-dd HH:mm"));
		    oRow.setValue("end", course.getEndTime() == null ? "" : CommonHelper.formatData( course.getEndTime(), "yyyy-MM-dd HH:mm"));
			
			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	public JSONObject delTrainClass(HttpServletRequest request) {
		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();
			JSONObject oRet = new JSONObject();
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());

			BulkRequest bulkRequest = new BulkRequest();
			for (int i = 0; i < ids.size(); ++i) {
			/*	TrainClass trainClass = dao.findById(oSession, ids.get(i).toString(), TrainClass.class);
				dao.delete(oSession, trainClass);*/
				String id=ids.get(i).toString();		
				TrainClass trainClass=dao.findById(oSession, id,TrainClass.class);			
				if(trainClass != null){
					TrainPlan tp=trainClass.getTrainPlan();
					if(tp!= null){
						tp.getTrainClassSet().remove(trainClass);
						dao.update(oSession,tp);
					}
					List <TrainClassOverallComment>  commentArray =trainClass.getClassOverallCommentSet() != null ? trainClass.getClassOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<TrainClassOverallComment>();
			 		
					for(int j= commentArray.size()-1 ; j> 0; j--) {
						TrainClassOverallComment comment = commentArray.get(j);
						Iterator<TrainClassTaskComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();						
						while(itemTaskContentCommentIter.hasNext()){
							TrainClassTaskComment item = itemTaskContentCommentIter.next();
							itemTaskContentCommentIter.remove();
							dao.delete(oSession,item);
						}
						comment.getTclass().getClassOverallCommentSet().remove(comment);
						dao.delete(oSession,comment);					
					}
					dao.delete(oSession,trainClass);

					// 删除ES数据
					SearchRequest searchRequest = new SearchRequest("trainclass_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", ids.get(i).toString());
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						bulkRequest.add(new DeleteRequest("trainclass_index", "_doc", documentId));
					}
				}
			}
			if (bulkRequest.numberOfActions() > 0) {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
				System.out.println("bulkResponse = " + bulkResponse);
			}

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_96");

		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject publishOrStop(HttpServletRequest request) {
		// TODO Auto-generated method stub
		TrainClass trainClass = dao.findById(request.getParameter("id"), TrainClass.class);
		
		String canReview=request.getParameter("canReview") != null ? request.getParameter("canReview") : "";// -1不做改变，0关闭，1发布
		if(!canReview.isEmpty()) {
			//发布状态不做改变则不处理
			if(canReview.equals("-1") || 
					( canReview.equals("0") && trainClass.getState() == TrainState.nopublish ) || 
					( canReview.equals("1") && trainClass.getState() == TrainState.publish )) {
				return OperResult.CreateResult(OperResult.Success,trainClass.getState().toString());
			}			
		}
		

		if (trainClass.getState() ==  TrainState.publish) {
			trainClass.setState( TrainState.nopublish);
		} else {
			trainClass.setState( TrainState.publish);
		}
		for(TrainClassTask iter : trainClass.getTrainClassTaskList() )
		{
			if(iter.getExamination()!= null)
			{
				if(iter.getExamination().getPaper() == null){
					return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1921")+""+iter.getExamination().getName()+""+LangHelper.getMessage("auto_1922")+"");
				}
				if(iter.getExamination().getPaper().getTaskEnum() == Task_Enum.FIXED)
				{
					String str =iter.getExamination().getPaper().checkPaper(dao);
					
					if(!str.isEmpty())
					{
						return OperResult.CreateResult(OperResult.Failed, iter.getExamination().getName()+"--"+str);
						 
					}
				}
				else if(!iter.getExamination().checkPaperState()) {
					
					return OperResult.CreateResult(OperResult.Failed, iter.getExamination().getName()+"--"+LangHelper.getMessage("l_0005"));
				}
			
				iter.getExamination().setState(trainClass.getState());
			}
			if(iter.getCourse() != null)
			{
				List<CourseTaskBase> courseTaskBases=iter.getCourse().getCourseTaskBaseList();				
				for (CourseTaskBase courseTaskBase : courseTaskBases) {
					if(courseTaskBase.getType().equals("examinationtask")) {
						CourseTaskExamination	courseTaskExamination=(CourseTaskExamination) courseTaskBase;

						if(courseTaskExamination.getExaminationPaper()== null){
							return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1923")+""+courseTaskExamination.getTitle()+""+LangHelper.getMessage("auto_1924")+"");
						}

						String str =  courseTaskExamination.getExaminationPaper().checkPaper( dao);
						
						if(!courseTaskExamination.getExaminationPaper().getTaskEnum().equals(Task_Enum.FIXED)) {
							
							str=courseTaskExamination.checkPaperState(str);
						}
						
						if(!str.isEmpty())
						{
							return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1923")+""+courseTaskExamination.getTitle()+""+LangHelper.getMessage("auto_1672")+"" + str);
						}

					}

				}
				iter.getCourse().setState(trainClass.getState());
				
				if(iter.getCourse().getState().equals(TrainState.publish)) {//创建群聊
					iter.getCourse().createChatRoom();
				}
				
				if(iter.getCourse().getState().equals(TrainState.publish)){
					String strCourseTask = iter.getCourse().checkTask(dao,this.trainWebServer.getMediator());
					if(StringUtils.isNotBlank(strCourseTask)) {
						if(strCourseTask.equals("weightError")) {//自动归一化
							iter.getCourse().autoNormalization();
							this.updateReport(dao.getSession(),iter.getCourse().getId());
						}else {
							return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("4000_30")+":"+iter.getCourse().getName()+":"+strCourseTask);

						}
					}
				
				}
				
					
			}
			
		}
		//操作日志
		JSONArray logArray=new JSONArray();
		logArray.add("4000_43"+":"+trainClass.getCode());
		logArray.add("auto_2467"+":"+trainClass.getName());
		if(trainClass.getState()==TrainState.publish) {
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "3000_159",logArray.toJSONString());
			
			if(canReview.isEmpty()) {//来自于结案时不提醒用户
				trainClass.publishReminder(dao,dao.getSession());//班级发布提醒
			}
			
		}else {
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1920",logArray.toJSONString());
		}
		dao.update(trainClass);

		return OperResult.CreateResult(OperResult.Success,trainClass.getState().toString());
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject basicinfo(HttpServletRequest request) throws ParseException {
		// TODO Auto-generated method stub
	 
		TrainClass trainClass = dao.findById(request.getParameter("id"), TrainClass.class);
		
		JSONObject oldTrain=trainClass.getJSONData();

		JSONObject ret = new JSONObject();
		ret.put("name", trainClass.getName());
		ret.put("remark", trainClass.getRemark());
		ret.put("type", trainClass.getType().showCompleteContractor());
		ret.put("typeid", trainClass.getType().getId());
		 
		if(trainClass.getTrainPlan() != null){
			ret.put("planname", trainClass.getTrainPlan().getPlanTypeText()+":"+trainClass.getTrainPlan().getName());

			ret.put("planid", trainClass.getTrainPlan().getId());
		}
		ret.put("isOpen", trainClass.isOpen()?"true":"false");
		ret.put("wfid", trainClass.getWfid()); 
		 
		
		ret.put("wf", trainWebServer.getMediator().getWorkFlowNameById(trainClass.getWfid())    );
		ret.put("goal", trainClass.getGoal());
		
		if(trainClass.getStartTime() != null){
			ret.put("starttime",CommonHelper.formatTimestampToDate(trainClass.getStartTime(), "yyyy-MM-dd HH:mm"));
		}
		if(trainClass.getEndTime() != null){
			ret.put("endtime",CommonHelper.formatTimestampToDate(trainClass.getEndTime(), "yyyy-MM-dd HH:mm"));
		}
		
        if (trainClass.getImgServerPath() != null) {
			
			String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
	        	    +"://" + request.getServerName()//服务器地址 
	        	    + ":" + CommonHelper.getServerPort(request) //端口号 
	        	    + request.getContextPath() //应用名称，如果应用名称为
	        	  ; //请求参数	        
		//	String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+trainClass.getImgServerPath(); 	

			String  str =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), trainClass.getImgServerPath());

	       ret.put("fileUrl", str);//文件URL地址
	       ret.put("filePath", trainClass.getImgServerPath());//文件相对路径
			
		}
        
        ret.put("fixEmployee", trainClass.getFixEmployee());
		ret.put("fixEmpAdmin", trainClass.getFixEmpAdmin());
		ret.put("fixAdmin", trainClass.getFixAdmin());
		
		ret.put("state", trainClass.getStateText());//发布状态
		
		return ret;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addMember(HttpServletRequest request) {
		// TODO Auto-generated method stub
		TrainClass tTrainClass = dao.findById(request.getParameter("id"),TrainClass.class);

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));
		
		List<MemberBasic> emList = tTrainClass.getCourseMemberAllList() ;
		Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
		for(MemberBasic member :  emList) {
			if(member.getEmployee() != null) {
				existEmpIds.add(member.getEmployee().getId());
			}
		}

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			if (existEmpIds.contains(temp.getString("id"))) {
				continue;
			}

			TrainClassMember oMember = new TrainClassMember();
			oMember.setEmployee(dao.findById(temp.getString("id"), Employee.class));

			dao.save(oMember);
			tTrainClass.getCourseMemberAllList().add(oMember);
			oMember.setOwner(tTrainClass);
			dao.update(tTrainClass);
		}
		updateReport(request.getParameter("id"));
		return OperResult.CreateResult(OperResult.Success);
	}
	public void updateReport(String id)
	{
		updateReport(dao.getSession(),id); 
	}
	public void updateReport(Session session, String id)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		
		 TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Department(HttpServletRequest request) {
	 
		TrainClass course = dao.findById(request.getParameter("id"),TrainClass.class);

		List< MemberBasic> e_Members = course.getCourseMemberAllList();

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("department_ids"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				 MemberBasic oCur = e_Members.get(j);

				if (oCur.getDepartment() != null && oCur.getDepartment().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}

			TrainClassMember courseMember = new TrainClassMember();

			courseMember.setId(UUID.randomUUID().toString());

			Department department = dao.findById(temp.getString("id"), Department.class);

			courseMember.setDepartment(department);
			
			courseMember.setOwner(course);
			
			dao.save(courseMember);

			course.getCourseMemberAllList().add(courseMember);
		}
		updateReport(request.getParameter("id"));
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteMember(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			String ids = request.getParameter("ids");

			JSONArray dyary = JSONArray.parseArray(ids);
			
			boolean referenceState=false;
			for (int i = 0; i < dyary.size(); ++i) {

				// TODO Auto-generated method stub
				String id = dyary.getString(i);
				TrainClassMember member = dao.findById(oSession,id,TrainClassMember.class);

				TrainClass trainClass = dao.findById(oSession,request.getParameter("ownerid"),TrainClass.class);
				
				if(trainClass.hasAnswers(member)) {
					referenceState=true;
					break;
				}
				
				trainClass.getCourseMemberAllList().remove(member);

				member.setOwner(null);
				dao.delete(oSession,member);
			}
			try {
				if(!referenceState) {
					transaction.commit();
					updateReport(request.getParameter("ownerid"));
				}else {
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1925")+"");
				}
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		}
		this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "auto_1926");
		return OperResult.onlyCreateResult(OperResult.Success,"");
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querymember(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		String filter_name=request.getParameter("filter_name");
		TrainClass questionnaire = dao.findById(request.getParameter("id"), TrainClass.class);
		
		List< MemberBasic> nCourseMembers=questionnaire.getCourseMemberListEx().stream().filter(q->filter_name.isEmpty()||q.getName().contains(filter_name)).collect(Collectors.toList());
		nCourseMembers=nCourseMembers.stream().filter(q->q.getEmployee() == null || q.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());

		nTotalCount = nCourseMembers.size();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
				&& i < nTotalCount; ++i) {
			DataRow oRow = oTable.newRow();

			TrainClassMember member = dao.findById(  nCourseMembers.get(i).getId(), TrainClassMember.class);

			oRow.setValue("id", member.getId());

			oRow.setValue("questionnaireid", member.getOwner().getId());
						
			oRow.setValue("type", member.getTypeText());

			oRow.setValue("name", member.getName());
			// oRow.setValue("state", member.getAnswerList().size() > 0 ?""+LangHelper.getMessage("auto_1729")+"":""+LangHelper.getMessage("unSubmit")+"" );
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addCourseTask(HttpServletRequest request) throws Exception {
		// TODO Auto-generated method stub
		TrainClassTask  oTask = new TrainClassTask();
		TrainClass trainClass = 	dao.findById(request.getParameter("classid"), TrainClass.class);
		
	    Course cousreSource =	dao.findById(request.getParameter("id"),Course.class);
	    
	    if(cousreSource ==null){
			throw new BizException("NoTargetObject",LangHelper.getMessage("z_0042"));
	    }
	    Course course=cousreSource.copy(dao.getSession(),dao, false);
	    course.setState(TrainState.nopublish);
	    course.setOwnerTrainClass(trainClass);
	    course.setPart(true);
	    course.setOwnerTrainClassTask(oTask);
		oTask.setCourse(course);
		dao.save(course);
		
	    trainClass.getTrainClassTasks().add(oTask);
	   
	    oTask.setTrainClass(trainClass);
		
		dao.save(oTask);
		updateReport(request.getParameter("classid"));
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addExaminTask(HttpServletRequest request) throws Exception {
		// TODO Auto-generated method stub
		TrainClassTask  oTask = new TrainClassTask();		
		TrainClass trainClass =dao.findById(request.getParameter("classid"), TrainClass.class); 
		
		Examination examination =dao.findById(request.getParameter("id"),Examination.class);
		if(examination ==null){
			throw new BizException("NoTargetObject",LangHelper.getMessage("z_0043"));
	    }
		Examination temp = examination.copy(dao.getSession(),dao,false);
		
		temp.setState(TrainState.nopublish);
		temp.setOwnerTrainClass(trainClass);
		temp.setPart(true);
		temp.setOwnerTrainClassTask(oTask);
		oTask.setExamination(temp);
		 
		dao.save(temp);
		
		trainClass.getTrainClassTasks().add(oTask); 
		oTask.setTrainClass(trainClass);
		dao.save(oTask);
		updateReport(request.getParameter("classid"));
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainClassTask(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		 
		TrainClass trainClass = dao.findById(request.getParameter("id"), TrainClass.class);
		
	 
		List<TrainClassTask> templist=trainClass.getTrainClassTaskList() ;

		List<TrainClassTask> tasklist = new ArrayList<TrainClassTask>();
		
		for(TrainClassTask iter : templist)
		{
		
			if(!request.getParameter("type").isEmpty())
			{
				if(request.getParameter("type").equals("course"))
				{
					if(iter.getCourse() == null)
					{
						continue;
					}
				}
				else	if(request.getParameter("type").equals("exam"))
				{
					if(iter.getExamination()  == null)
					{
						continue;
					}
				}
				else
				{
					continue;
				}
				
			}
			if(!request.getParameter("name").isEmpty())
			{
				if(iter.getCourse() != null)
				{
				 if( iter.getCourse().getName().indexOf(request.getParameter("name")) < 0)
				 {
					 continue;
				 }
					 
				
				}else
				{
					if(  iter.getExamination().getName().indexOf(request.getParameter("name"))<0)
					 {
						 continue;
					 }
						 
					 
					
				}
			}
			tasklist.add(iter);
		}
		
		nTotalCount = tasklist.size();

		for (int i = nStartIndex; (i < nStartIndex + nRowsCount)
				&& i < nTotalCount; ++i) {
			DataRow oRow = oTable.newRow();

			TrainClassTask task = tasklist.get(i);

			oRow.setValue("id", task.getId());

			if(task.getCourse() != null)
			{
				oRow.setValue("type", ""+LangHelper.getMessage("4000_30")+"");
				oRow.setValue("name",  task.getCourse().getName() );
				oRow.setValue("typecode",  "course");
				oRow.setValue("reallyid",  task.getCourse().getId() );
			
			}else
			{
				oRow.setValue("typecode",  "examination");
				
				oRow.setValue("type", ""+LangHelper.getMessage("examinationtask")+"");
				oRow.setValue("name",  task.getExamination().getName() );
				oRow.setValue("reallyid",  task.getExamination().getId() );
				
			}
			
			oRow.setValue("no", i + 1);
			  
			 
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject deleteTask(HttpServletRequest request) {
		String ids = request.getParameter("ids");

		JSONArray dyary = JSONArray.parseArray(ids);

		TrainClass oQuestionnaire = dao.findById(request.getParameter("ownerid"), TrainClass.class);
		
		int empCount=oQuestionnaire.getEmpCount(dao);
		
		for (int i = 0; i < dyary.size(); ++i) {

			String id = dyary.getString(i);
			
			TrainClassTask task = dao.findById(id, TrainClassTask.class);

			int process=0;

			for(Employee iter : oQuestionnaire.getEmployeeMemberList(dao,true))
			{ 
				process+=task.getProcess(iter);
			}
			task.setDeprecated(true);
//			double taskProcess= empCount!=0?process/empCount:0;
//
//			if(taskProcess >0){
//				
//				String typeText=	task.getTypeText();
//				
//				return OperResult.CreateResult(OperResult.Failed,typeText+""+LangHelper.getMessage("auto_1653")+"");
//			}
//			String trainBasicId=task.getTrainBasicObject().getId();
//			
//			task.deleteReference(dao.getSession(),dao,trainWebServer.getMediator());
//			
//			oQuestionnaire.getTrainClassTaskList().remove(task);
//
//			dao.delete(task);
			//事务执行成功后才开始更新，该对象已删除导致空指针
			//updateReport(trainBasicId);
		}
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMyTrainClass(HttpServletRequest request) throws ParseException {
		// 获取考试集合
		// List<ExaminationMember> list = this.examinationMemberDao.findByHQL("from
		// ExaminationMember where examination.state=1 and
		// employee.id=\'"+GlobalInfo.getUserInfo()+"\' order by addTime desc");
		
		Employee curEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		
		String depId=curEmployee.getDepartment()!=null?curEmployee.getDepartment().getId():"-1";
		String quartersId=curEmployee.getQuarters()!=null?curEmployee.getQuarters().getId():"-1";
		
		List<TrainClassMember> list = this.dao.findByHQL("from  TrainClassMember as Q where Q.owner.state=1 and Q.owner.class = TrainClass and (Q.owner.ispart is null or Q.owner.ispart = 0 ) and   ( Q.department.id=\'"+
				depId +"\'  or Q.employee.id=\'"+GlobalInfo.getUserInfo()+ "\'   or Q.quarters.id=\'"+quartersId+ "\' ) order by Q.createtime desc " ,TrainClassMember.class);
		
		// App 中添加名称查找过滤
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			list = list.stream()
					.filter(r -> r.getOwner().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		
		
		List<TrainClassMember> ResultList =  new ArrayList<TrainClassMember>();

		
		Set<String> tempSet = new HashSet<String>();
		for(TrainClassMember iter : list)
		{
			 
			if(tempSet.contains(iter.getOwner().getId()))
			{
				continue;
			}
			//若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
            if(!iter.withinDate(curEmployee)) {
                continue;
            }
			tempSet.add(iter.getOwner().getId());
			ResultList.add(iter);
		}
		list = ResultList;

		JSONObject resultObj = new JSONObject();
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		JSONObject studyObj = new JSONObject();
		JSONObject studyWorkingObj = new JSONObject();
		JSONArray studyArray = new JSONArray();    // 待办列表：forStudy
		JSONArray studyWorkingArray = new JSONArray();    // 待办数量：queryStudyWorking
		
//		String requestType=request.getParameter("type");//请求的类型
		String firstRequest=request.getParameter("firstRequest");//页面首次请求的标志
		String[] array=request.getParameterValues("array[]");	 //获取上次的参数数组
		JSONArray nowArray = new JSONArray();
		Set<String> set= array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();
		
		for (int i = 0; i < list.size(); ++i) {
			JSONObject temp = new JSONObject();
			temp.put("year",  CommonHelper.formatData(  list.get(i).getCreatetime(), "yyyy"));
			temp.put("month",  CommonHelper.formatData(  list.get(i).getCreatetime(), "MM-dd"));	
			temp.put("id", list.get(i).getOwner().getId());
			temp.put("Memberid", list.get(i).getId());
			temp.put("title",  list.get(i).getOwner().getName());
			
			temp.put("classnumber",  list.get(i).getOwner().getCourseTaskNumber());
			
			temp.put("examnumber",  list.get(i).getOwner().getExamTaskNumber());
			
			temp.put("start", list.get(i).getOwner().getStartTime() == null ? "":  CommonHelper.formatData(  list.get(i).getOwner().getStartTime(), "yyyy-MM-dd HH:mm"));
			temp.put("end", list.get(i).getOwner().getEndTime() == null ? "" : CommonHelper.formatData(  list.get(i).getOwner().getEndTime(), "yyyy-MM-dd  HH:mm"));
			
		 	if(list.get(i).getOwner().getStartTime() != null && list.get(i).getOwner().getEndTime() != null)
		 	{
				temp.put("split", "-");
		 	}
		 	double process = list.get(i).getOwner().getProcess(curEmployee);
		 	temp.put("process", process);
	
			temp.put("remark",  list.get(i).getOwner().getRemark() );
			
			// 课程图像
	        if (list.get(i).getOwner().getImgServerPath() != null) {
				String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
			        	    +"://" + request.getServerName()//服务器地址 
			        	    + ":" + CommonHelper.getServerPort(request) //端口号 
			        	    + request.getContextPath() //应用名称，如果应用名称为
			        	  ; //请求参数	        
				// String  str=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+list.get(i).getOwner().getImgServerPath();
				String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), list.get(i).getOwner().getImgServerPath());

				temp.put("imgUrl", str);//文件URL地址
			} else {
				temp.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");//默认图像地址
			}
	        temp.put("useful",!list.get(i).getOwner().getIsClose()   && list.get(i).getOwner().isWithinTimeFrame()  && (process < 1));//判断当前时间是否有效,判断是否结案，判断当前完成进度小于1
	        // 判断当前课程是否为新增的课程，通过传递过来的参数比较是否为新增
			// 判断当前距离课程的开始时间是否只有一天
			if(list.get(i).getOwner().getStartTime() != null){
				long diff=list.get(i).getOwner().getStartTime().getTime() - System.currentTimeMillis();
				temp.put("onlyoneDay",(24*3600*1000 -600*1000)< diff  && diff < (24*3600*1000 + 600*1000));//定时时间600秒
			} else {
				temp.put("onlyoneDay",false);
			}

			temp.put("isAdd",false);
			nowArray.add(list.get(i).getOwner().getId());
			if(firstRequest != null  && Boolean.parseBoolean(firstRequest) == false){//页面首次请求不比较是否为新增发布课程
				if(!set.contains(list.get(i).getOwner().getId()) && temp.get("useful") !=null && (boolean)temp.get("useful").equals(true)){
					temp.put("isAdd",true);
					String innerHtml= "<b> <a  href='#' onclick=enterStudyWaiting({parentId:'"+ list.get(i).getOwner().getId()+ "',memid:'"+  list.get(i).getId()+ "',title:'"+  list.get(i).getOwner().getName()+ "',style:'"+ 0+ "'})>"+ list.get(i).getOwner().getName()+ "</a></b>"+LangHelper.getMessage("auto_1927")+"";
					temp.put("content", innerHtml);
				}
			}

			studyArray.add(temp);
		}

		for (int i = 0; i < studyArray.size(); i++) {
			JSONObject temp = studyArray.getJSONObject(i);
			// 过滤useful=false的数据
			if (temp.get("useful") == null || !temp.getBooleanValue("useful")) {
				continue;
			}
			studyWorkingArray.add(temp);
		}

		// 分页过滤
		JSONArray studyTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyArray.size(); ++i) {
			studyTempArray.add(studyArray.get(i));
		}
		JSONArray queryWorkingTempArray = new JSONArray();
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < studyWorkingArray.size(); ++i) {//过滤ary，进行分页
			JSONObject item = studyWorkingArray.getJSONObject(i);

			JSONObject temp = new JSONObject();
			temp.put("id", item.getString("id"));
			temp.put("memberid", item.getString("Memberid"));
			temp.put("title", item.getString("title"));
			temp.put("createtime", item.getString("year") + "-" + item.getString("month"));
			temp.put("start", item.getString("start"));
			temp.put("end", item.getString("end"));
			queryWorkingTempArray.add(temp);
		}

		studyWorkingObj.put("total", Math.ceil(studyWorkingArray.size() * 1.0 / nRowsCount));
		studyWorkingObj.put("page", request.getParameter("page"));
		studyWorkingObj.put("records", studyWorkingArray.size());
		studyWorkingObj.put("rows", queryWorkingTempArray);

		studyObj.put("array", nowArray);
		studyObj.put("data", studyTempArray);
		studyObj.put("records", studyArray.size());
		studyObj.put("total", Math.ceil(studyArray.size() * 1.0 / nRowsCount));
//		studyObj.put("totalNum", list.size());

		resultObj.put("forStudy", studyObj);
		resultObj.put("queryStudyWorking", studyWorkingObj);
	
		return resultObj;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryTrainClassDetail(HttpServletRequest request) throws ParseException {
		// TODO Auto-generated method stub
		String pageType=request.getParameter("pageType");//需要分页的页面类型
		
		String page=request.getParameter("page");
		String rows=request.getParameter("rows");	
		int nStartIndex=0;//需要分页的页面的开始索引
		int nRowsCount=0;//需要分页的页面的每页数目
		if(pageType != null && page != null && rows != null){
			nStartIndex = ((Integer.parseInt(page) - 1)* Integer.parseInt(rows));
			nRowsCount = Integer.parseInt(rows);
		}	

		TrainClass oTrainClass = dao.findById(request.getParameter("id"), TrainClass.class);
    
		Employee curEmployee= dao.findById(GlobalInfo.getUserInfo(),Employee.class);

		JSONObject ret = new JSONObject();
		ret.put("title",  oTrainClass.getName() );
		
		ret.put("profile", oTrainClass.getGoal());
		ret.put("isclose", oTrainClass.getIsClose());
		JSONArray ary = new JSONArray();
		
		ret.put("items", ary);
		
		ret.put("useful", oTrainClass.isWithinTimeFrame());
		
		ret.put("hasin", oTrainClass.hasMember(curEmployee));
	
		Set<String> allApplyingCourseIds=getAllApplyingClassSet(dao, GlobalInfo.getUserInfo());
		
		ret.put("hasapply", allApplyingCourseIds.contains(oTrainClass.getId()));
		
		 //为了适配移动端，添加开始时间和结束时间的信息，考试数，课程数
		ret.put("start", oTrainClass.getStartTime() == null ? "":  CommonHelper.formatData( oTrainClass.getStartTime(), "yyyy-MM-dd HH:mm"));
		ret.put("end", oTrainClass.getEndTime() == null ? "" : CommonHelper.formatData( oTrainClass.getEndTime(), "yyyy-MM-dd HH:mm"));
		ret.put("coursenumber", oTrainClass.getCourseTaskNumber());
		ret.put("examnumber", oTrainClass.getExamTaskNumber());
		
		 
		 double process=oTrainClass.getProcess(curEmployee);
		 ret.put("process", process) ;
		
		boolean firstFlag=true;
		JSONObject curTask=new JSONObject();
		curTask.put("name","");
		for(int i=0; i<oTrainClass.getTrainClassTaskList().size(); ++i)
		{
			JSONObject item = new JSONObject();
			ary.add(item);
			TrainClassTask  temp = oTrainClass.getTrainClassTaskList().get(i);
			item.put("no", i+1);
			Boolean useful=true;
			if(temp.getExamination() != null)
			{
				item.put("id",  temp.getExamination().getId());
				
				item.put("name",  temp.getExamination().getName() );
				item.put("type",  "Examination" );
				item.put("paperId",temp.getExamination().getPaper() == null?"": temp.getExamination().getPaper().getId());
					
				item.put("startTime", temp.getExamination().getStartTime()!=null?CommonHelper.formatData(temp.getExamination().getStartTime(), "yyyy-MM-dd HH:mm"):null);
				
				item.put("endTime", temp.getExamination().getDeadline()!=null?CommonHelper.formatData(temp.getExamination().getDeadline(), "yyyy-MM-dd HH:mm"):null);
				
				item.put("allScore",(!temp.getExamination().getPaper().hasHidenQuestion() &&  temp.getExamination().getPaper().getFixedAllScore()>=0)?temp.getExamination().getPaper().getFixedAllScore():"--");
				
				item.put("passScore", (!temp.getExamination().getPaper().hasHidenQuestion() &&  temp.getExamination().getPaper().getFixedAllScore()>=0&&temp.getExamination().getPaper().getTaskEnum().equals(Task_Enum.FIXED))?String.format("%.2f",temp.getExamination().getPaper().getFixedAllScore()*temp.getExamination().getPassmark()/100):"--");
				
				//移动端添加考试的简介描述
				item.put("profile",  temp.getExamination().getProfile());
				
				double score=0;
				double ascore=0;
				boolean isMarked=false;
				boolean isPass=false;
				ExaminationReport examinationReport=temp.getExamination().lastExaminateReport_unlimitMark(dao.findById(GlobalInfo.getUserInfo(),Employee.class));
				if(examinationReport!=null) {
					
					score=examinationReport.getNowScore();
					ascore=examinationReport.getAllScore();
					isMarked=examinationReport.isMarkingState();
					//item.put("passScore", examinationReport.getPassScore() );
					isPass=examinationReport.isPass();
					
				}
				item.put("hasMarked", isMarked);
				
				item.put("score", score);
				
				item.put("scoreRate",score!=0?(score/ascore)*100d:0);
				
				item.put("hasDone",examinationReport!=null);
				item.put("isPass", isPass);

				useful=temp.getExamination().isWithinTimeFrame();
				
				if(firstFlag&&temp.getExamination().getEmployeeReportList(GlobalInfo.getUserInfo()).size()==0) {
					//取得第一个未完成的任务项
					curTask.put("name",temp.getExamination().getName());
					curTask.put("id",temp.getExamination().getId());
					curTask.put("paperId",temp.getExamination().getPaper().getId());
					curTask.put("title",temp.getExamination().getName());
					curTask.put("type","exam");
					ret.put("curTask", curTask);
					firstFlag=false;
				}


			}
			if(temp.getCourse() != null)
			{
				item.put("id",  temp.getCourse().getId() );
				item.put("name",  temp.getCourse().getName() );
				item.put("type",  "Course" );
				item.put("scoreRate",temp.getCourse().getProcess(curEmployee));
				if(firstFlag&&temp.getCourse().getProcess(curEmployee)<1d) {
					//取得第一个未完成的任务项
					curTask.put("name", temp.getCourse().getName());
					curTask.put("id", temp.getCourse().getId());
					curTask.put("title",temp.getCourse().getName());
					curTask.put("type","course");
					ret.put("curTask", curTask);
					firstFlag=false;
				}
				//移动端添加课程的简介描述、开始时间和结束时间
				item.put("profile",  temp.getCourse().getGoal());
				item.put("startTime", temp.getCourse().getStartTime()!=null?CommonHelper.formatData(temp.getCourse().getStartTime(), "yyyy-MM-dd HH:mm"):null);
				item.put("endTime", temp.getCourse().getEndTime()!=null?CommonHelper.formatData(temp.getCourse().getEndTime(), "yyyy-MM-dd HH:mm"):null);
			}

			item.put("taskId",temp.getId());
			item.put("useful",useful);
		}
		
		if(firstFlag)
		{
			curTask.put("name", "");
			curTask.put("id", "###");
			curTask.put("title","");
			curTask.put("type","");
			ret.put("curTask", "");
		}
		
		
		//评论按时间降序排序
		Comparator<TrainClassOverallComment> cComparator=null;
		Function<TrainClassOverallComment, String> cfunction=TrainClassOverallComment::getCreatetime;
		cComparator=Comparator.comparing(cfunction);
		List<TrainClassOverallComment>	 classOverallCommentList= oTrainClass.getClassOverallCommentSet() != null ?
				oTrainClass.getClassOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<TrainClassOverallComment>();
		classOverallCommentList.sort(cComparator.reversed());
				
		int commentSize=classOverallCommentList.size();//评论条数

		boolean hasComment=false;
		for(int i=0; i<classOverallCommentList.size(); ++i)
		{
			if( classOverallCommentList.get(i).getEmployee().getId().equals(GlobalInfo.getUserInfo())){
				hasComment=true;
				break;
			}
		}
		ret.put("hasComment",hasComment);//判断当前用户是否发表过评论
				
		JSONArray	questionAry=new JSONArray();
				
		//计算课程的综合得分 avgManageRateSum avgManageRateBase
		double sum=0;
		double base=0;
		double avg =0;

		for(int i=0; i<classOverallCommentList.size(); ++i)
		{
			JSONObject temp = new JSONObject();
			classOverallCommentList.get(i).getJsonData(temp);

			if(temp.getString("createrId").equals(GlobalInfo.getUserInfo())) {//设置当前账户可编辑
				temp.put("editable", true);
			}

			sum += temp.get("avgOverSum") != null ? temp.getDoubleValue("avgOverSum") : 0;
			base = temp.get("avgOverBase") != null ? temp.getDoubleValue("avgOverBase") : classOverallCommentList.size();

			if(pageType != null && pageType.equals("taskComment")){//针对评价的分页	
				if( nStartIndex <= i && i < nStartIndex + nRowsCount && i < classOverallCommentList.size()) {
					questionAry.add(temp);
				}
			}else {
				questionAry.add(temp);
			}	
		}

		avg = classOverallCommentList.size() > 0 ? sum/(base * classOverallCommentList.size() ) : 0;

		ret.put("classOverRate", Double.parseDouble((String.format("%.1f", avg))));	

		if(pageType != null && pageType.equals("taskComment")){//针对评价的分页	
			ret.put("total", Math.ceil(classOverallCommentList.size() * 1.0 / nRowsCount));
		} 

		ret.put("comments", questionAry);		
		return ret;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryCourseQuestion(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		TrainClass trainClass = dao.findById(request.getParameter("id"), TrainClass.class);
		
	    String str = "";
	    
	    for(TrainClassTask iter :  trainClass.getTrainClassTaskList())
	    {
	    	if(iter.getCourse() != null)
	    	{
	    		if(str.isEmpty())
	    		{
	    			str = "\'"+iter.getCourse().getId() +"\'";
	    		}
	    		else
	    		{
	    			str += ",\'"+iter.getCourse().getId() +"\'";
	    		}
	    	}
	    }

			
		
	    List<String> strFliterList = new ArrayList<String>();
	    
		 
		strFliterList.add("C.course.id in (" + str +")");
		 
	
	 // 名称查找过滤
		if (request.getParameter("title") != null&&!request.getParameter("title").isEmpty()) {
			strFliterList.add("C.title like \'%" + request.getParameter("title") + "\'");
		}
		
		 String order ="";
		 if (request.getParameter("sidx").toString().equals("title")) {
			 order = " order by C.title " + request.getParameter("sord").toString();
		 }
		 if (request.getParameter("sidx").toString().equals("task")) {
			 order = " order by C.courseTaskBase.title " + request.getParameter("sord").toString();
		 }
		 if (request.getParameter("sidx").toString().equals("creater")) {
			 order = " order by C.employee.name " + request.getParameter("sord").toString();
		 }
		 if (request.getParameter("sidx").toString().equals("createtime")) {
			 order = " order by C.createtime " + request.getParameter("sord").toString();
		 }
		 
		 if (request.getParameter("sidx").toString().equals("course")) {
			 order = " order by C.course.name " + request.getParameter("sord").toString();
		 }
	 		
	    
		
	    int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
	     List<CourseTaskQuestion> CourseTaskQuestionList =  dao.findByHQL("from CourseTaskQuestion as C " +  TableHelper.buildfilter(strFliterList,true) + order, CourseTaskQuestion.class, nStartIndex, nRowsCount);
	     nTotalCount =  Integer.parseInt( dao.findCountByHQL("select count(*) from CourseTaskQuestion as C  "  +  TableHelper.buildfilter(strFliterList,true)).toString());
	     
	     
	 	for ( CourseTaskQuestion iter : CourseTaskQuestionList) {
			DataRow oRow = oTable.newRow();

			CourseTaskQuestion member = iter;

			oRow.setValue("id", member.getId());

			oRow.setValue("title", member.getTitle());
			oRow.setValue("task", member.getCourseTaskBase().getTitle());

			oRow.setValue("creater", member.getEmployee().getName());		
			
			oRow.setValue("course", iter.getCourse().getName());
			oRow.setValue("courseid", iter.getCourse().getId());
			
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			List<CourseTaskQuestionAnswer> courseTaskQuestionAnswers= member.getCourseTaskQuestionAnswer();
			
			CourseTaskQuestionAnswer lastAnswer=courseTaskQuestionAnswers.size()>0?courseTaskQuestionAnswers.get(courseTaskQuestionAnswers.size()-1):null;
			if(lastAnswer!=null) {
				
				oRow.setValue("lasteanswer", lastAnswer.getEmployee().getName());
				
				oRow.setValue("lastanswertime",new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date(lastAnswer.getTime())).toString());
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	
	public JSONObject queryCoursemark(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		TrainClass trainClass = dao.findById(request.getParameter("id"), TrainClass.class);
		
	    String str = "";
	    
	    for(TrainClassTask iter :  trainClass.getTrainClassTaskList())
	    {
	    	if(iter.getCourse() != null)
	    	{
	    		if(str.isEmpty())
	    		{
	    			str = "\'"+iter.getCourse().getId() +"\'";
	    		}
	    		else
	    		{
	    			str += ",\'"+iter.getCourse().getId() +"\'";
	    		}
	    	}
	    }

			
		
	    List<String> strFliterList = new ArrayList<String>();
	   
	    strFliterList.add("C.course.id in (" + str +")");
		 
	    
	    
	    if (request.getParameter("title") != null&&!request.getParameter("title").isEmpty()) {


 			strFliterList.add("C.title like \'%" + request.getParameter("title") + "\'");
 			
 		}
	    
	    String order ="";
		if (request.getParameter("sidx").toString().equals("title")) {
			order = " order by C.title " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("task")) {
			order = " order by C.courseTaskBase.title " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("creater")) {
			order = " order by C.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("createtime")) {
			order = " order by C.createtime " + request.getParameter("sord").toString();
		}
		
	    
	    
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));



		  List<CourseTaskMark> courseTaskMarks =  dao.findByHQL("from CourseTaskMark as C " +  TableHelper.buildfilter(strFliterList,true)+order, CourseTaskMark.class, nStartIndex, nRowsCount);
		     nTotalCount =  Integer.parseInt( dao.findCountByHQL("select count(*) from CourseTaskMark as C  "  +  TableHelper.buildfilter(strFliterList,true)).toString());
		   
		     
	 

		// 名称查找过滤
		String otitle=request.getParameter("title");
		if ( otitle!= null&&!otitle.isEmpty()) {

			courseTaskMarks = courseTaskMarks.stream()
					.filter(r -> r.getTitle().contains(request.getParameter("title")))
					.collect(Collectors.toList());
		}
		
		for (int i = 0; i < courseTaskMarks.size(); ++i) {
			DataRow oRow = oTable.newRow();

			CourseTaskMark member = courseTaskMarks.get(i);

			oRow.setValue("id", member.getId());

			oRow.setValue("title", member.getTitle());
			oRow.setValue("content", member.getContent());
			oRow.setValue("task", member.getCourseTaskBase().getTitle());

			oRow.setValue("creater", member.getEmployee().getName());
 
			if (member.getCreatetime() != null) {
				oRow.setValue("createtime", member.getCreatetime().toString());
			}
			oTable.addRow(oRow);
		}
    		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject getGeneral(HttpServletRequest request) {
		
        String id = request.getParameter("id");
        
        TrainClass course = dao.findById(id, TrainClass.class);

        JSONObject backJson = new JSONObject();

        backJson.put("unMarked",
                examinationReportDao.selectExaminationReportByMakeState(id, false, "forTrainClass").size());
        backJson.put("studentNumber", course.getEmpCount(dao));
        backJson.put("CourseTaskNumber", course.getCourseTaskNumber());
        backJson.put("ExamTaskNumber", course.getExamTaskNumber());
		return backJson;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	
	public JSONObject getStudentStatistic(HttpServletRequest request) {
		// TODO Auto-generated method stub
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=request.getParameter("id");
		TrainClass trainClass = dao.findById(id, TrainClass.class);
		
		List<Employee> courseMembersEmployee = trainClass.getEmployeeMemberList(dao,true) ;
		
	 
		int memberCount=courseMembersEmployee.size();
		for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<courseMembersEmployee.size() ;i++) { 
			Employee courseMember = courseMembersEmployee.get(i); 

			DataRow oRow = oTable.newRow();
			int process=0;
			oRow.setValue("id", courseMember.getId());
			oRow.setValue("name", courseMember.getName()); 

			oRow.setValue("process", trainClass.getProcess(courseMember )) ;

			oTable.addRow(oRow);

		}
		//返回员工人数，构造前端列格的参数
		return TableHelper.createJsonFromTable(request, oTable, memberCount);
	
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getTaskStatistic(HttpServletRequest request) {
		// 分页
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		String id=request.getParameter("id");
		TrainClass course=dao.findById(id, TrainClass.class);
	
		List<TrainClassTask> courseTaskBases=course.getTrainClassTaskList();
		
		int taskCount=courseTaskBases.size();
		
		int empCount=course.getEmpCount(dao);
		for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<courseTaskBases.size() ;i++) { 
		   TrainClassTask courseTaskBase= courseTaskBases.get(i);
			 
			DataRow oRow = oTable.newRow();
			int process=0;
		 
			if(courseTaskBase.getCourse() != null)
			{
				oRow.setValue("task", courseTaskBase.getCourse().getName());
			}
			if(courseTaskBase.getExamination() != null)
			{
				oRow.setValue("task", courseTaskBase.getExamination().getName());
			}		
			
			for(Employee iter : course.getEmployeeMemberList(dao,true))
			{ 
				process+=courseTaskBase.getProcess(iter);
			}
			
			oRow.setValue("id", courseTaskBase.getId());
			//oRow.setValue("task", courseTaskBase.getTypeText());
			oRow.setValue("process", empCount!=0?process/empCount:0);
			oRow.setValue("competeRate", empCount!=0?process/empCount:0);
			oTable.addRow(oRow);
		}
		//返回员工人数，构造前端列格的参数
		return TableHelper.createJsonFromTable(request, oTable, taskCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject selectTaskProcessDetail(HttpServletRequest request) {
		// TODO Auto-generated method stub
		// 分页
				DataTable oTable = TableHelper.CreateTable(request);
				int nRowsCount = Integer.parseInt(request.getParameter("rows"));
				int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
				
				String id=StringUtils.isNotBlank(request.getParameter("0")) ? request.getParameter("0") : request.getParameter("id") ;
				
				TrainClassTask courseTaskBase=dao.findById(id, TrainClassTask.class);
				
				TrainClass course=courseTaskBase.getTrainClass();
				
				List<Employee> employeeList =	course.getEmployeeMemberList(dao,true);
				
				List<Employee> tempList = employeeList != null ? employeeList : new ArrayList<Employee>();

 				if(request.getParameter("_name") != null && !request.getParameter("_name").isEmpty())
				{
 	 					tempList=tempList.stream().filter(c->c.getName().contains(request.getParameter("_name"))).collect(Collectors.toList());
 	 
				}
				
				
				for (int i=nStartIndex ;i< nStartIndex+nRowsCount && i<tempList.size() ;i++) { 
					Employee courseMember= tempList.get(i);

					DataRow oRow = oTable.newRow();

					oRow.setValue("id", courseMember.getId());
					oRow.setValue("name", courseMember.getName());

					double process =	courseTaskBase.getProcess(courseMember); 
					if(process >= 99.99)
					{
						oRow.setValue("state", "1");
					}
					else
					{
						oRow.setValue("state", "-1");
					}
					
					oRow.setValue("studytime", courseTaskBase.getUseTime(dao.getSession(),dao,courseMember));
					 
					oRow.setValue("process", process);
					oTable.addRow(oRow);

				}
				//返回员工人数，构造前端列格的参数
				return TableHelper.createJsonFromTable(request, oTable, tempList.size());
	}
	
	@Autowired
	private	DistributionBase distributionBase;
	 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	
	public JSONObject queryTaskProcess(HttpServletRequest request) {
		// TODO Auto-generated method stub
	
		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		TrainClassMember member = dao.findById(request.getParameter("id"), TrainClassMember.class);
		List<Employee> employeeList = new ArrayList<Employee>();		
		employeeList = member.getEmployeeList();		
		
		TrainClass trainClass = dao.findById(request.getParameter("trainClassId"), TrainClass.class);		
		
		int nCount = 0;
		
		for (int i = 0; i < employeeList.size(); ++i) {

			for (TrainClassTask iter : trainClass.getTrainClassTaskList()) {
				if (nCount >= nStartIndex && nCount < nStartIndex + nRowsCount) {
					DataRow oRow = oTable.newRow();
					oRow.setValue("id", nCount);
					oRow.setValue("taskid", iter.getId());
					oRow.setValue("employeeid", employeeList.get(i).getId());
					
					oRow.setValue("employee", employeeList.get(i).getName() );
					oRow.setValue("name", iter.getName());
					oRow.setValue("type", iter.getTaskType());
					oRow.setValue("typetext", iter.getTypeText());
					oRow.setValue("process", iter.getProcess(employeeList.get(i)));

					if(iter.getExamination() != null)
					{
					oRow.setValue("reportId", iter.getEmployeeReport(employeeList.get(i)));
					}
					if(iter.getCourse() != null)
					{
						oRow.setValue("courseId", iter.getCourse().getId());
					}
					oTable.addRow(oRow);
				}
				nCount++;
			}
		}
		
	
	
		return TableHelper.createJsonFromTable(request, oTable, nCount);

	}

	public DistributionBase getDistributionBase() {
		return distributionBase;
	}

	public void setDistributionBase(DistributionBase distributionBase) {
		this.distributionBase = distributionBase;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> empSet) {
		
 		TrainClass tTrainClass = dao.findById(request.getParameter("id"),TrainClass.class);
 		List<MemberBasic> allMemberList =	tTrainClass.getCourseMemberAllList();

 		Set<String> existEmpIds=new HashSet<String>();//已存在的人员id集合
 		for(MemberBasic member :  allMemberList) {
 			if(member.getEmployee() != null) {
 				existEmpIds.add(member.getEmployee().getId());
 			}
 		}
 
 		for (Employee employee : empSet) {
 			 
			if (existEmpIds.contains(employee.getId())) {
				continue;
			}

			TrainClassMember oMember = new TrainClassMember();
			oMember.setEmployee(employee);

			dao.save(oMember);
			allMemberList.add(oMember);
			oMember.setOwner(tTrainClass);
			dao.update(tTrainClass);
		}
		updateReport(request.getParameter("id"));
		return OperResult.CreateResult(OperResult.Success);
	}

	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyTrainClass(HttpServletRequest request, MultipartFile fromFile) throws Exception {

		String id=request.getParameter("id");

		Boolean copyMember=request.getParameter("copyMember")!=null;

		TrainClass trainClass=dao.findById(id, TrainClass.class);

		TrainClass c_trainClass=trainClass.copy(dao.getSession(),dao, copyMember);

		//hidden
		if (request.getParameter("hidden") != null  && request.getParameter("hidden").equals("1")) {//是否隐藏该课程,来自于培训实施计划申请所以不复制培训计划
			c_trainClass.setTrainPlan(null);
		}

		c_trainClass.Update(request,fromFile, dao);

		c_trainClass.setState(TrainState.nopublish);

		dao.save(c_trainClass);

		String fileUrl="";
		if (c_trainClass.getImgServerPath() != null) {
			fileUrl =  DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), c_trainClass.getImgServerPath());
		}

		JSONObject obj=new JSONObject();
		obj.put("trainclassId", c_trainClass.getId());
		obj.put("fileUrl", fileUrl);
		try {
			//操作日志--国际国际化转换
			JSONArray logParams=new JSONArray();
			JSONObject oldTrain=trainClass.getJSONData();
			//只显示被修改过的属性
			logParams.add("z_0404"+":"+trainClass.getCode()+"-"+c_trainClass.getCode());
			if(!oldTrain.get("name").equals(c_trainClass.getName())) {
				logParams.add("auto_1808"+":"+oldTrain.get("name")+"-->"+c_trainClass.getName());
			}
			if(!oldTrain.get("typeid").equals(c_trainClass.getType().getId())) {
				logParams.add("auto_1667"+":"+oldTrain.get("type")+"-->"+c_trainClass.getType().getName());
			}

			if(oldTrain.get("trainPlanid") == null ?   c_trainClass.getTrainPlan()!=null :   !oldTrain.get("trainPlanid").equals(c_trainClass.getTrainPlan()!=null?c_trainClass.getTrainPlan().getId():"")) {
								
				logParams.add("auto_652"+":"+oldTrain.get("trainPlan")+"-->"+ (c_trainClass.getTrainPlan()!=null?c_trainClass.getTrainPlan().getName():""));
			}

			if(oldTrain.get("startTime") == null ?   c_trainClass.getStartTime()  != null : !oldTrain.get("startTime").equals(c_trainClass.getStartTime())) {
				logParams.add("0000_starttime"+":"+oldTrain.get("startTime")+"-->"+c_trainClass.getStartTime());
			}

			if(oldTrain.get("endTime") == null ?   c_trainClass.getEndTime()  != null : !oldTrain.get("endTime").equals(c_trainClass.getEndTime())) {
				logParams.add("0000_endtime"+":"+oldTrain.get("endTime")+"-->"+c_trainClass.getEndTime());
			}				

			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0404",logParams.toJSONString());
		} catch (Exception e) {
			//防止日志报错破坏主逻辑
			e.printStackTrace();
			
			
			
		}


		return OperResult.CreateResult(OperResult.Success,obj.toString());

	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject postClassOverallComment(HttpServletRequest request) {
		
		List<TrainClassOverallComment> oldOverallComList= dao.findByHQL("from TrainClassOverallComment as C where C.employee.id = \'"+GlobalInfo.getUserInfo()+"\'  and C.tclass.id = \'"+request.getParameter("classid")+"\' ", TrainClassOverallComment.class);
		
    	TrainClass trainClass=dao.findById(request.getParameter("classid"),TrainClass.class);
		
		for(TrainClassOverallComment comment : oldOverallComList) {
 			 
			Iterator<TrainClassTaskComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();//班级任务评论集合
			
			while(itemTaskContentCommentIter.hasNext()){
				TrainClassTaskComment item = itemTaskContentCommentIter.next();
				itemTaskContentCommentIter.remove();
				dao.delete(item);
			}
			
			trainClass.getClassOverallCommentSet().remove(comment);
			
			dao.delete(comment);
		}

		JSONObject userOverallComment=JSON.parseObject(request.getParameter("userOverallComment"));
		
		TrainClassOverallComment comment =new TrainClassOverallComment();
		
		//任务内容评价
 		JSONArray taskCommentArray =JSON.parseArray(userOverallComment.getString("taskConentItems"));
 		taskCommentArray = taskCommentArray == null ? new JSONArray() :taskCommentArray;
 		for(int i=0;i<taskCommentArray.size();i++) {
 			JSONObject jsonObj = taskCommentArray.getJSONObject(i);
 			String taskId=jsonObj.getString("taskid");
 			Double necessityRate = jsonObj.get("necessityRate") !=null ? Double.parseDouble(jsonObj.getString("necessityRate").trim()): 0;
 			Double pertinenceRate = jsonObj.get("pertinenceRate") !=null ? Double.parseDouble(jsonObj.getString("pertinenceRate").trim()): 0;
 			Double processRate = jsonObj.get("processRate") !=null ? Double.parseDouble(jsonObj.getString("processRate").trim()): 0;
 			
 			TrainClassTask taskbase=dao.findById(taskId, TrainClassTask.class);
 			if(taskbase != null) {
 				TrainClassTaskComment taskComment =new TrainClassTaskComment();
 				taskComment.setTrainClassTask(taskbase);
 				taskComment.setNecessityRate(necessityRate);
 				taskComment.setPertinenceRate(pertinenceRate);
 				taskComment.setProcessRate(processRate);
 				dao.save(taskComment);
 				comment.getTaskContentCommentSet().add(taskComment);
 			}
 			
 		}
		
		Double arrangeRate = userOverallComment.get("arrangeRate") !=null ? Double.parseDouble(userOverallComment.getString("arrangeRate").trim()): 0;
		Double serviceRate = userOverallComment.get("serviceRate") !=null ? Double.parseDouble(userOverallComment.getString("serviceRate").trim()): 0;
		Double materialsRate = userOverallComment.get("materialsRate") !=null ? Double.parseDouble(userOverallComment.getString("materialsRate").trim()): 0;
		Double siteFacilityRate = userOverallComment.get("siteFacilityRate") !=null ? Double.parseDouble(userOverallComment.getString("siteFacilityRate").trim()): 0;
		Double teachOrganizationRate = userOverallComment.get("teachOrganizationRate") !=null ? Double.parseDouble(userOverallComment.getString("teachOrganizationRate").trim()): 0;
		Double helpfulnessRate = userOverallComment.get("helpfulnessRate") !=null ? Double.parseDouble(userOverallComment.getString("helpfulnessRate").trim()): 0;
		Double strictRate = userOverallComment.get("strictRate") !=null ? Double.parseDouble(userOverallComment.getString("strictRate").trim()): 0;
		Double recommendabilityRate =userOverallComment.get("recommendabilityRate") !=null ? Double.parseDouble(userOverallComment.getString("recommendabilityRate").trim()): 0;

    	comment.setArrangeRate( arrangeRate);
    	comment.setServiceRate( serviceRate);
    	comment.setMaterialsRate( materialsRate);
    	comment.setSiteFacilityRate( siteFacilityRate);
    	comment.setTeachOrganizationRate( teachOrganizationRate);
    	comment.setHelpfulnessRate( helpfulnessRate);
    	comment.setStrictRate( strictRate);
    	comment.setRecommendabilityRate( recommendabilityRate);

    	comment.setImpressionContent( userOverallComment.getString("impressionContent"));
    	comment.setSuggestionsContent( userOverallComment.getString("suggestionsContent"));	
		
    	comment.setTclass(trainClass); 
    	trainClass.getClassOverallCommentSet().add(comment);
    	comment.setEmployee(employeeDao.findById(GlobalInfo.getUserInfo()));
    	dao.save(comment);
		 
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteClassOverallComment(HttpServletRequest request) {

		//点击每一项后面的删除按钮进行删除
		String id=request.getParameter("id");
		if(id != null &&  !id.toString().trim().isEmpty()){		
			TrainClassOverallComment comment=dao.findById( id,TrainClassOverallComment.class);	
			if(comment == null){
				return OperResult.CreateResult(OperResult.Failed);
			}
			
			Iterator<TrainClassTaskComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
			
			while(itemTaskContentCommentIter.hasNext()){
				TrainClassTaskComment item = itemTaskContentCommentIter.next();
				itemTaskContentCommentIter.remove();
				dao.delete(item);
			}
			comment.getTclass().getClassOverallCommentSet().remove(comment);
			dao.delete(comment);
			
		}else{
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
			if(ids != null){
				for (int i = 0; i < ids.size(); ++i) {		
					TrainClassOverallComment comment=dao.findById( ids.getString(i),TrainClassOverallComment.class);	
					if(comment == null){
						return OperResult.CreateResult(OperResult.Failed);
					}
					
					Iterator<TrainClassTaskComment> itemTaskContentCommentIter=comment.getTaskContentCommentSet().iterator();
					
					while(itemTaskContentCommentIter.hasNext()){
						TrainClassTaskComment item = itemTaskContentCommentIter.next();
						itemTaskContentCommentIter.remove();
						dao.delete(item);
					}	
					
					comment.getTclass().getClassOverallCommentSet().remove(comment);
					dao.delete(comment);
					
				}
			}	
		}		
		return OperResult.CreateResult(OperResult.Success);
	}

	public JSONObject queryMultiAngleComment(HttpServletRequest request) {
		
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryMultiAngleCommentInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}
		return TableHelper.createJsonFromTable(request, oTable, total);		
	}
	
	public Integer queryMultiAngleCommentInner(HttpServletRequest request ,List<DataRow> oDataRow) {
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request ); 
		int nRowsCount =TableHelper.parseRows(request) ;

		TrainClass course = dao.findById(request.getParameter("id"),TrainClass.class);
		if( course == null) {
			return nTotalCount;
		}
		nTotalCount = course.getClassOverallCommentSet() != null ? course.getClassOverallCommentSet().size() : 0;
		List<TrainClassOverallComment> courseTaskComments= course.getClassOverallCommentSet() != null ? course.getClassOverallCommentSet().stream().collect(Collectors.toList()) : new ArrayList<TrainClassOverallComment>();
		Comparator<TrainClassOverallComment> qComparator=null;

		if(request.getParameter("sidx").toString().equals("creater"))
		{
			qComparator=new Comparator<TrainClassOverallComment>() {
				@Override
				public int compare(TrainClassOverallComment o1, TrainClassOverallComment o2) {
					String t1= o1.getEmployee().getName();
					String t2= o2.getEmployee().getName();
					return t1.compareTo(t2);
				}
			};
		}
		
		if(request.getParameter("sidx").toString().equals("arrangeRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getArrangeRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("serviceRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getServiceRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("materialsRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getMaterialsRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("siteFacilityRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getSiteFacilityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("teachOrganizationRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getTeachOrganizationRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("helpfulnessRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getHelpfulnessRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("strictRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getStrictRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("recommendabilityRate"))
		{
			Function<TrainClassOverallComment, Double> titleFunction=TrainClassOverallComment::getRecommendabilityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("impressionContent"))
		{
			Function<TrainClassOverallComment, String> titleFunction=TrainClassOverallComment::getImpressionContent;
			qComparator=Comparator.comparing(titleFunction);
		}
		if(request.getParameter("sidx").toString().equals("suggestionsContent"))
		{
			Function<TrainClassOverallComment, String> titleFunction=TrainClassOverallComment::getSuggestionsContent;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		if(request.getParameter("sidx").toString().equals("createtime"))
		{
			Function<TrainClassOverallComment, String> titleFunction=TrainClassOverallComment::getCreatetime;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		
		if(qComparator != null) {
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {

				qComparator=qComparator.reversed();//降序
			}
			courseTaskComments.sort(qComparator);// 按照标题升序
		}

		// 名称查找过滤
		String otitle=request.getParameter("name");
		if ( otitle!= null&&!otitle.isEmpty()) {
			courseTaskComments = courseTaskComments.stream().filter(r -> r.getEmployee().getName().contains(request.getParameter("name")))
					.collect(Collectors.toList());
		}
		nTotalCount=courseTaskComments.size();
		
		List<DataRow> oDataRowFilter = new ArrayList<DataRow>();
		
		for (int i = 0; i< nTotalCount ; ++i) {
			DataRow oRow = oTable.newRow();

			TrainClassOverallComment member = courseTaskComments.get(i);
			oRow.setValue("id", member.getId());
			oRow.setValue("trainClassDesc", member.getTclass().getName()+"("+member.getTclass().getCode()+")");
			oRow.setValue("creater", member.getEmployee().getName());
			oRow.setValue("createrId", member.getEmployee().getId());
			oRow.setValue("createtime", member.getCreatetime().toString());		
			
			oRow.setValue("taskContentRate", member.getTaskContentCommentSet() != null && member.getTaskContentCommentSet().size() > 0 ? "hasData": "");
 						
			oRow.setValue("arrangeRate", member.getArrangeRate());
			oRow.setValue("serviceRate", member.getServiceRate());
			oRow.setValue("materialsRate", member.getMaterialsRate());
			oRow.setValue("siteFacilityRate", member.getSiteFacilityRate());
			oRow.setValue("teachOrganizationRate", member.getTeachOrganizationRate());
			oRow.setValue("helpfulnessRate", member.getHelpfulnessRate());
			oRow.setValue("strictRate", member.getStrictRate());
			oRow.setValue("recommendabilityRate", member.getRecommendabilityRate());
			
			oRow.setValue("impressionContent", member.getImpressionContent());
			oRow.setValue("suggestionsContent", member.getSuggestionsContent());
			
			JSONObject temp=new JSONObject();
			member.getJsonData(temp);
			
			oRow.setValue("avgOverRate", temp.get("avgOverRate"));
			oRow.setValue("avgTaskConentItems", temp.get("avgTaskConentItems"));
			oRow.setValue("avgManageRate", temp.get("avgManageRate"));
				
			oRow.setValue("isCurrentUser", member.getEmployee().getId().equals(GlobalInfo.getUserInfo()));//判断是否为当前用户，移动端做编辑处理的标识
			
			oDataRowFilter.add(oRow);
		}
		
		
		if(request.getParameter("sidx").toString().equals("avgOverRate"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgOverRate") != null ?  Double.parseDouble(o1.getValue("avgOverRate").toString()): 0d;
					Double t2=  o2.getValue("avgOverRate") != null ?  Double.parseDouble(o2.getValue("avgOverRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		if(request.getParameter("sidx").toString().equals("avgManageRate"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgManageRate") != null ?  Double.parseDouble(o1.getValue("avgManageRate").toString()): 0d;
					Double t2=  o2.getValue("avgManageRate") != null ?  Double.parseDouble(o2.getValue("avgManageRate").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		if(request.getParameter("sidx").toString().equals("avgTaskConentItems"))
		{
			Comparator<DataRow> qDataComparator=null;
			qDataComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double t1= o1.getValue("avgTaskConentItems") != null ?  Double.parseDouble(o1.getValue("avgTaskConentItems").toString()): 0d;
					Double t2=  o2.getValue("avgTaskConentItems") != null ?  Double.parseDouble(o2.getValue("avgTaskConentItems").toString()): 0d;
					return t1.compareTo(t2);
				}
			};

			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {
				qDataComparator=qDataComparator.reversed();//降序
			}
			oDataRowFilter.sort(qDataComparator);// 按照标题升序
		}
		
		 
		
		for (int i = nStartIndex;  (i< nStartIndex + nRowsCount) && (i < courseTaskComments.size()) ; ++i) {
			oDataRow.add(oDataRowFilter.get(i));
		}
		
		
		return nTotalCount;
	}

	public JSONObject queryClassTaskEvalution(HttpServletRequest request) {


		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryClassTaskEvalutionInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}	

		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryClassTaskEvalutionInner(HttpServletRequest request,List<DataRow> oDataRowList) {

		int nStartIndex = TableHelper.parseStartIndex(request ); 
		int nRowsCount =TableHelper.parseRows(request) ;

		String  cid=request.getParameter("cid");
		String  name=request.getParameter("name");
		
		TrainClassOverallComment comment=dao.findById(cid,TrainClassOverallComment.class);
    	if(comment == null) {
    		return 0;
    	}
  
		List<TrainClassTaskComment> taskCommentList =comment.getTaskContentCommentSet() !=null ?    comment.getTaskContentCommentSet().stream().collect(Collectors.toList()) : new ArrayList<TrainClassTaskComment> ();
		
		//任务名称过滤
		if (name != null && !name.isEmpty()) {
			taskCommentList =taskCommentList.stream().filter(r -> r.getTrainClassTask().getName().contains(name)).collect(Collectors.toList());
		}
		
		
		//排序
		Comparator<TrainClassTaskComment> qComparator=null;
		
		//任务类型
		if(request.getParameter("sidx").toString().equals("type")) {
			qComparator=new Comparator<TrainClassTaskComment>() {

				@Override
				public int compare(TrainClassTaskComment o1, TrainClassTaskComment o2) {
					String t1= o1.getTrainClassTask().getTypeText();
					String t2= o2.getTrainClassTask().getTypeText();
					return t1.compareTo(t2);
				}
			};
		}
		
		//任务名称
		if(request.getParameter("sidx").toString().equals("task")) {
			qComparator=new Comparator<TrainClassTaskComment>() {

				@Override
				public int compare(TrainClassTaskComment o1, TrainClassTaskComment o2) {
					String t1= o1.getTrainClassTask().getName();
					String t2= o2.getTrainClassTask().getName();
					return t1.compareTo(t2);
				}
			};
		}
		
		//课程必要性
		if(request.getParameter("sidx").toString().equals("necessityRate")) {
			Function<TrainClassTaskComment, Double> titleFunction=TrainClassTaskComment::getNecessityRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		//有针对性
		if(request.getParameter("sidx").toString().equals("pertinenceRate")) {
			Function<TrainClassTaskComment, Double> titleFunction=TrainClassTaskComment::getPertinenceRate;
			qComparator=Comparator.comparing(titleFunction);
		}
		
		//提高程度
		if(request.getParameter("sidx").toString().equals("processRate")) {
			Function<TrainClassTaskComment, Double> titleFunction=TrainClassTaskComment::getProcessRate;
			qComparator=Comparator.comparing(titleFunction);
		}

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			taskCommentList.sort(qComparator);
		}
		
		int nTotalCount = taskCommentList.size();
		
		DataTable oTable = TableHelper.CreateTable(request);
 
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < nTotalCount; ++i) {

			TrainClassTaskComment taskComment = taskCommentList.get(i);

			DataRow oR = oTable.newRow();
			
			oR.setValue("id",taskComment.getId());
			oR.setValue("type",taskComment.getTrainClassTask().getTypeText());
			oR.setValue("task",taskComment.getTrainClassTask().getName());
			
			oR.setValue("necessityRate",taskComment.getNecessityRate());
			oR.setValue("pertinenceRate",taskComment.getPertinenceRate());
			oR.setValue("processRate",taskComment.getProcessRate());
			
			oDataRowList.add(oR);
		}


		return nTotalCount;
	}
	
	//查询当前人员所有审批过程中的班级申请表单
	public Set<String> getAllApplyingClassSet(BaseDaoNoGenericsImp dao,String eid){
		Set<String> applyingClassSet = new HashSet<String>();
		List<ApplyAddTrainClass>  tableList=dao.findByHQL("from ApplyAddTrainClass as TB where TB.state=0 and TB.employee.id = \'"+eid+"\'", ApplyAddTrainClass.class) ;//.findByHql("from ApplyAddCourseTable as C",ApplyAddCourseTable.class);
		if(tableList != null && tableList.size() > 0) {
			for(ApplyAddTrainClass table : tableList) {
				if(table.getTrainClass() != null) {
					applyingClassSet.add(table.getTrainClass().getId());
				}
			}
		}
		return applyingClassSet;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addquartersMember(HttpServletRequest request) {
		TrainClass trainClass = dao.findById(request.getParameter("id"),TrainClass.class);

		if(trainClass.getIsClose())
		{
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("l_0001")+"");
		}
		List<MemberBasic> e_Members = trainClass.getCourseMemberAllList();

		JSONArray dyAry = JSONArray.parseArray(request.getParameter("datas"));

		for (int i = 0; i < dyAry.size(); ++i) {
			JSONObject temp = dyAry.getJSONObject(i);

			// 过滤已经添加的人员
			boolean bfind = false;
			for (int j = 0; j < e_Members.size(); ++j) {
				MemberBasic oCur = e_Members.get(j);

				if (oCur.getQuarters()  != null && oCur.getQuarters().getId().equals(temp.getString("id"))) {
					bfind = true;
					break;
				}
			}
			if (bfind) {
				continue;
			}

			TrainClassMember courseMember = new TrainClassMember();

			courseMember.setId(UUID.randomUUID().toString());

			Quarters department = dao.findById(temp.getString("id"), Quarters.class);

			courseMember.setQuarters(department);
			
			courseMember.setOwner(trainClass);
			
			dao.save(courseMember);

			trainClass.getCourseMemberAllList().add(courseMember);
		}
		updateReport(dao.getSession(),trainClass.getId());
		return OperResult.CreateResult(OperResult.Success);
	}
	
	
}
