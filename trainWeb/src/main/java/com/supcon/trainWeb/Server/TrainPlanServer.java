package com.supcon.trainWeb.Server;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.quartz.CronExpression;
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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableState;
import com.supcon.TableObj.WFSignLog;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.ExportExcelUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.trainWeb.Entity.ApplyChangePlanTable;
import com.supcon.trainWeb.Entity.ApplyImplementPlanTable;
import com.supcon.trainWeb.Entity.ApplyTrainPlanActiveTable;
import com.supcon.trainWeb.Entity.ApplyTrainPlanTable;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskQuestion;
import com.supcon.trainWeb.Entity.CourseTaskQuestionAnswer;
import com.supcon.trainWeb.Entity.ImplementPlan;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainGoal;
import com.supcon.trainWeb.Entity.TrainPlan;
import com.supcon.trainWeb.Entity.TrainSpace;
import com.supcon.trainWeb.Entity.TrainState;

@Component
public class TrainPlanServer {

	@Autowired
	private BaseDaoNoGenericsImp dao;
	
	@Autowired
	private TrainWebServer trainWebServer;
	
	@Autowired
	private	DistributionBase distributionBase;
	 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEdotTrainGoal(HttpServletRequest request) {
		// TODO Auto-generated method stub

		TrainGoal goal =  null;//new TrainGoal();

		if(request.getParameter("id") == null )
		{
			goal =   new TrainGoal();
			goal.setCreater(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		}
		else
		{
			goal =  dao.findById( request.getParameter("id").toString(), TrainGoal.class);

		}
		if (StringUtils.isNotBlank(request.getParameter("title")) && (StringUtils.isBlank(request.getParameter("id")) || !goal.getTitle().equals(request.getParameter("title")))) {
			int dumplicateName = Integer.parseInt(dao.findCountByHQL(
					"select count(*) from TrainGoal as E where E.title = \'" + request.getParameter("title") + "\'").toString());
			if (dumplicateName > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0744"));
			}
		}
		goal.setCondition(request.getParameter("condition"));
		goal.setContent(request.getParameter("content"));
		goal.setStandard(request.getParameter("standard"));
		goal.setRemark(request.getParameter("remark"));
		goal.setTitle(request.getParameter("title"));
		goal.setCreatetime(CommonHelper.getNew());

		dao.saveOrUpdate(goal);

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject delTrainGoal(HttpServletRequest request) {
		// TODO Auto-generated method stub

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			TrainGoal trainGoal = dao.findById(oSession, request.getParameter("id").toString(), TrainGoal.class);

			dao.delete(oSession, trainGoal);

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}

		}

		return OperResult.CreateResult(OperResult.Success);

	}

	public BaseDaoNoGenericsImp getDao() {
		return dao;
	}

	public void setDao(BaseDaoNoGenericsImp dao) {
		this.dao = dao;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryTrainGoal(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		if (request.getParameter("title") != null && !request.getParameter("title").toString().isEmpty()) {
			oFitlerList.add("Q.title like \'%" + request.getParameter("title") + "%\'");
		}
		if (request.getParameter("content") != null && !request.getParameter("content").toString().isEmpty()) {
			oFitlerList.add("Q.content like \'%" + request.getParameter("content") + "%\'");
		}
		if (request.getParameter("condition") != null && !request.getParameter("condition").toString().isEmpty()) {
			oFitlerList.add("Q.condition like \'%" + request.getParameter("condition") + "%\'");
		}
		if (request.getParameter("standard") != null && !request.getParameter("standard").toString().isEmpty()) {
			oFitlerList.add("Q.standard like \'%" + request.getParameter("standard") + "%\'");
		}
		String order = "";
		if (request.getParameter("sidx").toString().equals("title")) {
			order = " order by Q.title " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("condition")) {
			order = " order by Q.condition " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("content")) {
			order = " order by Q.content " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("standard")) {
			order = " order by Q.standard " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("createtime")) {
			order = " order by Q.createtime " + request.getParameter("sord").toString();
		}if (request.getParameter("sidx").toString().equals("creater")) {
			order = " order by Q.creater.name " + request.getParameter("sord").toString();
		}
		TrainGoal a;
		List<TrainGoal> oTrainGoalList = dao.findByHQL("from TrainGoal as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainGoal.class, nStartIndex, nRowsCount);
		
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from TrainGoal  as Q " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		
		for(TrainGoal iter :oTrainGoalList)
		{
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id",iter.getId());
			oRow.setValue("title", iter.getTitle());
			oRow.setValue("condition", iter.getCondition());
			oRow.setValue("content", iter.getContent());
			oRow.setValue("standard", iter.getStandard());
			oRow.setValue("createtime", iter.getCreatetime().toString());
			oRow.setValue("creater",iter.getCreater().getName());
			oRow.setValue("remark",iter.getRemark());
	           
		 
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryActivePlanList(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		List<TrainPlan> oTrainGoalList= new ArrayList<TrainPlan>();
		nTotalCount=queryActivePlanListInner(request,oTrainGoalList);
		
		
		for (int i = 0;  i <oTrainGoalList.size(); ++i) {	
			TrainPlan iter=oTrainGoalList.get(i);

			DataRow oRow = oTable.newRow();

			oRow.setValue("id",iter.getId());
			oRow.setValue("address", iter.getAddress());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("name", iter.getName());
			oRow.setValue("traintype", iter.getTraintype());

			oRow.setValue("goal", iter.getNewTrainGoal() );
			oRow.setValue("studentnumber",new BigDecimal(iter.getNumber()).toPlainString());
			oRow.setValue("remark",iter.getRemark());
			oRow.setValue("cost",new BigDecimal(iter.getCost()).toPlainString());
			oRow.setValue("parentCode", iter.getParentCode() );


			if(iter.getStart() != null)
			{
				try {
					oRow.setValue("start",  CommonHelper.formatTimestamp(   iter.getStart(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			if(iter.getEnd() != null)
			{
				try {
					oRow.setValue("end",  CommonHelper.formatTimestamp(   iter.getEnd(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			//oRow.setValue("trainTearcher", iter.getLecturer() != null ? iter.getLecturer().getName():"");

			String teacherName="";
			String teacherIds="";

			Set<Lecturer> lecSet=iter.getLecturerSet();
			if( lecSet != null){
				for(Lecturer lec:lecSet){
					teacherName += lec.getName()+",";
					teacherIds += lec.getId()+"##";
				}		
			}
			oRow.setValue("trainTearcher",teacherName);
			oRow.setValue("teacherIds",teacherIds);

			if(iter.getSupervisorSet() != null){
				String names="";
				String ids="";
				for(Employee emp: iter.getSupervisorSet()){
					if(names.equals("")){
						names =emp.getName();
					}else{
						names +=";"+emp.getName();
					}
					if(ids.equals("")){
						ids =emp.getId();
					}else{
						ids +=";"+emp.getId();
					}
				}
				oRow.setValue("supervisor",names);
				oRow.setValue("supervisorid",ids);
			}
			oRow.setValue("trainFlock", iter.getTrainFlock());
			oRow.setValue("evaluation", iter.getEvaluation());
			oRow.setValue("organizer", iter.getOrganizer());
			oRow.setValue("lessonPre", iter.getLessonPre());
			oRow.setValue("hours", iter.getHours());
			oRow.setValue("interOrExterTrain", iter.getInterOrExterTrain());	
			oRow.setValue("project", iter.getParent() != null ? iter.getParent().getName() : "");
			oRow.setValue("projectid", iter.getParent() != null ? iter.getParent().getId() : "");
			oRow.setValue("trainCategory", iter.getProjectType() != null ? iter.getProjectType() : "");
			oRow.setValue("classification", iter.getClassification() != null ? iter.getClassification().getName() : "");

			oRow.setValue("classificationid", iter.getClassification() != null ? iter.getClassification().getId() : "");

			if(iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0){//未实施

				oRow.setValue("mgrstate",  "0");			
			}else{//已实施
				oRow.setValue("mgrstate",  "1");
			}

			oRow.setValue("impPlanNum",  iter.getImplmenPlanSet() != null ?  iter.getImplmenPlanSet().size() : 0);

			oRow.setValue("createTime", iter.getTable() != null ? iter.getTable().getInitTime().toString() : "");
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public Integer queryActivePlanListInner(HttpServletRequest request,List<TrainPlan> trainGoalList) {
		int nTotalCount = 0;
	 
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request );
		List<String> oFitlerList = new ArrayList<String>();
		
		oFitlerList.add(" Q.class= TrainPlan");
		
		oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
		
		if (request.getParameter("parentId") != null && !request.getParameter("parentId").toString().isEmpty()) {
			oFitlerList.add("Q.parent != null and Q.parent.id =\'" + request.getParameter("parentId") + "\'");
		}
		if (request.getParameter("project") != null && !request.getParameter("project").toString().isEmpty()) {
			oFitlerList.add("Q.parent != null and Q.parent.name like \'%" + request.getParameter("project")+ "%\'");
		}
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		 
		if(request.getParameter("auth") != null &&  !request.getParameter("auth").toString().isEmpty()) {
			Set<String> employeeIDSet = new HashSet<String>();
			Set<String> depIDSet = new HashSet<String>();
			Boolean isAll =  this.trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth") ,
				  employeeIDSet,
				  depIDSet 
				   ); 
			
			if(!isAll)
			{
				 List<String> fitlerOrLister = new ArrayList<String>();
					
				 String strdepID = "";
				for(String iter : depIDSet)
				{
					if(iter.equals(Authority.company))
					{
						fitlerOrLister.add("(Q.parent.depType=\'0\'  )");
					}
					else
					{
						if(strdepID.isEmpty())
						{
							strdepID = "\'" + iter + "\'";
						}
						else
						{
							strdepID += ",\'" + iter + "\'";
						}
					}
				}
				
				if(!strdepID.isEmpty())
				{
					fitlerOrLister.add("  Q.parent.belongDep.id in (" + strdepID +")") ;
				}
				
				
				  oFitlerList.add(TableHelper.buildOrfilter(fitlerOrLister));
				  
			}
			
		}
		
		
		
		String order = "";
		
		//所属计划
		if (request.getParameter("sidx").toString().equals("project")) {
			order = " order by Q.parent.name " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("projectid")) {
			order = " order by Q.parent.id " + request.getParameter("sord").toString();
		}	
		
		//目标
		if (request.getParameter("sidx").toString().equals("goal")) {
			order = " order by Q.newTrainGoal " + request.getParameter("sord").toString();
		}	
		
		//计划名称
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}
		
		//计划编码
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by Q.code " + request.getParameter("sord").toString();
		}
		
		//计划类型
		if (request.getParameter("sidx").toString().equals("trainCategory")) {
			order = " order by Q.projectType " + request.getParameter("sord").toString();
		}	
		
	   //计划分类
		if (request.getParameter("sidx").toString().equals("classification")) {
			order = " order by Q.classification.name " + request.getParameter("sord").toString();
		}	
		
		//培训对象
		if (request.getParameter("sidx").toString().equals("trainFlock")) {
			order = " order by Q.trainFlock " + request.getParameter("sord").toString();
		}
		
		//效果评估
		if (request.getParameter("sidx").toString().equals("evaluation")) {
			order = " order by Q.evaluation " + request.getParameter("sord").toString();
		}
		
		//主办单位
		if (request.getParameter("sidx").toString().equals("organizer")) {
			order = " order by Q.organizer " + request.getParameter("sord").toString();
		}
		
		//培训方式
		if (request.getParameter("sidx").toString().equals("traintype")) {
			order = " order by Q.traintype " + request.getParameter("sord").toString();
		}
		
		//教案准备
		if (request.getParameter("sidx").toString().equals("lessonPre")) {
			order = " order by Q.lessonPre " + request.getParameter("sord").toString();
		}
		
		//开始时间
		if (request.getParameter("sidx").toString().equals("start")) {
			order = " order by Q.start " + request.getParameter("sord").toString();
		}
		
	    //结束时间
		if (request.getParameter("sidx").toString().equals("end")) {
			order = " order by Q.end " + request.getParameter("sord").toString();
		}
		
		//培训人数
		if (request.getParameter("sidx").toString().equals("studentnumber")) {
			order = " order by Q.number " + request.getParameter("sord").toString();
		}
		
		//时数
		if (request.getParameter("sidx").toString().equals("hours")) {
			order = " order by Q.hours " + request.getParameter("sord").toString();
		}
		
		//内外训
		if (request.getParameter("sidx").toString().equals("interOrExterTrain")) {
			order = " order by Q.interOrExterTrain " + request.getParameter("sord").toString();
		}
		
		//培训费用
		if (request.getParameter("sidx").toString().equals("cost")) {
			order = " order by Q.cost " + request.getParameter("sord").toString();
		}
		
		//场地
		if (request.getParameter("sidx").toString().equals("address")) {
			order = " order by Q.address " + request.getParameter("sord").toString();
		}
		
		//备注
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by Q.remark " + request.getParameter("sord").toString();
		}
		
		//上级编码
		if (request.getParameter("sidx").toString().equals("parentCode")) {
			order = " order by Q.parentCode " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by Q.table.initTime " + request.getParameter("sord").toString();
		}
 
		List<TrainPlan> oTrainGoalList = dao.findByHQL("from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainPlan.class);
		
		for(TrainPlan trainplan : oTrainGoalList){
			
			if(nTotalCount >= nStartIndex &&  nTotalCount < nStartIndex + nRowsCount){
				trainGoalList.add(trainplan);
			}		
			nTotalCount++;
			
		}
		
		return nTotalCount;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryActivePlanReportList(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> rowArr=new ArrayList<DataRow>();
		int total=queryActivePlanReportListInner(request,rowArr);

		for (DataRow oRow:rowArr) {
			oTable.addRow(oRow);	
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public Integer queryActivePlanReportListInner(HttpServletRequest request,List<DataRow> rowArr) {
		// TODO Auto-generated method stub
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);
		List<String> oFitlerList = new ArrayList<String>();

		oFitlerList.add(" Q.class= TrainPlan");
		oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
		
		if (request.getParameter("projectid") != null && !request.getParameter("projectid").toString().isEmpty()) {
			oFitlerList.add("Q.parent != null and Q.parent.id =\'" + request.getParameter("projectid") + "\'");
		}
		

		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.code like \'%" + request.getParameter("code") + "%\'");
		}
		
		if (request.getParameter("tids") != null && !request.getParameter("tids").toString().isEmpty()) {
			JSONArray idsArray=JSONArray.parseArray(request.getParameter("tids"));

			String planHql="";

			for(int i=0;i<idsArray.size();i++){

				String id= (String) idsArray.get(i);

				if(planHql.isEmpty()) {
					planHql+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
				}else {
					planHql+=",\'" + id + "\'";
				}	
			}
			oFitlerList.add(" Q.id in (" + planHql + ") ");

		}
		
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		

		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
			
			//oFitlerList.add(" Q.start >= \'" + request.getParameter("startTime") +"\'" );
			String start= request.getParameter("startTime");
			if(start!=null&&start.length()>2) {
				try {
					Timestamp	startStamp=CommonHelper.PaserToTimestammp(start, "yyyy-MM");
 					oFitlerList.add(" Q.start >= \'" + startStamp +"\'" );
				} catch (ParseException e) {	
					e.printStackTrace();
				}
				
			}
			
		}
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {
			//oFitlerList.add(" Q.end <= \'" + request.getParameter("endTime") +"\'" );
			String end= request.getParameter("endTime");
			if(end!=null&&end.length()>2) {
				try {
					Timestamp endStamp=null;
					//转化为日期的当月的最后一天
					Calendar calendar=CommonHelper.PaserToCalendar(end,"yyyy-MM");
					calendar.set(Calendar.DAY_OF_MONTH,1);//设置本月第一天
					calendar.set(Calendar.HOUR_OF_DAY, 0);
					calendar.set(Calendar.MINUTE, 0);
					calendar.set(Calendar.SECOND, 0);
					calendar.set(Calendar.MILLISECOND, 0);
					calendar.add(Calendar.MONTH, 1);//月份加一
			 		endStamp= new Timestamp(calendar.getTime().getTime());//下个月的第一天零点的时间
										
  					oFitlerList.add(" Q.end < \'" + endStamp +"\'" );
				} catch (ParseException e) {	
					e.printStackTrace();
				}
				
			}
		}
		String  projectFilter=request.getParameter("projectName");
		String    stateFilter=request.getParameter("state");
		String  trainPlanActiveIDFilter=request.getParameter("trainPlanActiveId");
		String  closeStateFilter=request.getParameter("closeState");
		boolean isStateFilter=stateFilter != null && !stateFilter.toString().isEmpty()&&!stateFilter.equals("-1");
		boolean isProjectFilter=projectFilter!= null && !projectFilter.toString().isEmpty();
		boolean isTrainPlanActiveIDFilter=trainPlanActiveIDFilter!= null && !trainPlanActiveIDFilter.toString().isEmpty();
		boolean isCloseFilter=closeStateFilter!= null && !closeStateFilter.toString().isEmpty()&&!closeStateFilter.equals("-1");

		String order = "";
		
		
		//所属计划
		if (request.getParameter("sidx").toString().equals("project")) {
			order = " order by Q.parent.name " + request.getParameter("sord").toString();
		}		
		
		if (request.getParameter("sidx").toString().equals("projectid")) {
			order = " order by Q.parent.id " + request.getParameter("sord").toString();
		}	

		//目标
		if (request.getParameter("sidx").toString().equals("goal")) {
			order = " order by Q.newTrainGoal " + request.getParameter("sord").toString();
		}	

		//计划名称
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}

		//计划编码
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by Q.code " + request.getParameter("sord").toString();
		}

		//计划类型
		if (request.getParameter("sidx").toString().equals("trainCategory")) {
			order = " order by Q.projectType " + request.getParameter("sord").toString();
		}	

		//计划分类
		if (request.getParameter("sidx").toString().equals("classification")) {
			order = " order by Q.classification.name " + request.getParameter("sord").toString();
		}	

		//培训对象
		if (request.getParameter("sidx").toString().equals("trainflock")) {
			order = " order by Q.trainFlock " + request.getParameter("sord").toString();
		}

		//效果评估
		if (request.getParameter("sidx").toString().equals("evaluation")) {
			order = " order by Q.evaluation " + request.getParameter("sord").toString();
		}

		//主办单位
		if (request.getParameter("sidx").toString().equals("organizer")) {
			order = " order by Q.organizer " + request.getParameter("sord").toString();
		}

		//培训方式
		if (request.getParameter("sidx").toString().equals("traintype")) {
			order = " order by Q.traintype " + request.getParameter("sord").toString();
		}

		//教案准备
		if (request.getParameter("sidx").toString().equals("lessonPre")) {
			order = " order by Q.lessonPre " + request.getParameter("sord").toString();
		}

		//开始时间
		if (request.getParameter("sidx").toString().equals("start")) {
			order = " order by Q.start " + request.getParameter("sord").toString();
		}

		//结束时间
		if (request.getParameter("sidx").toString().equals("end")) {
			order = " order by Q.end " + request.getParameter("sord").toString();
		}

		//培训人数
		if (request.getParameter("sidx").toString().equals("studentnumber")) {
			order = " order by Q.number " + request.getParameter("sord").toString();
		}

		//时数
		if (request.getParameter("sidx").toString().equals("hours")) {
			order = " order by Q.hours " + request.getParameter("sord").toString();
		}

		//内外训
		if (request.getParameter("sidx").toString().equals("interOrExterTrain")) {
			order = " order by Q.interOrExterTrain " + request.getParameter("sord").toString();
		}

		//培训费用
		if (request.getParameter("sidx").toString().equals("cost")) {
			order = " order by Q.cost " + request.getParameter("sord").toString();
		}

		//场地
		if (request.getParameter("sidx").toString().equals("address")) {
			order = " order by Q.address " + request.getParameter("sord").toString();
		}

		//备注
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by Q.remark " + request.getParameter("sord").toString();
		}
		
		//上级编码
		if (request.getParameter("sidx").toString().equals("parentCode")) {
			order = " order by Q.parentCode " + request.getParameter("sord").toString();
		}	
		
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by Q.table.initTime " + request.getParameter("sord").toString();
		}
		
		if(order.equals("")) {
			order = " order by Q.table.initTime desc ";
		}

		List<TrainPlan> oTrainGoalList = dao.findByHQL("from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainPlan.class);

		int total=0;
		long nowTime=CommonHelper.getNew().getTime();

		for (int i = 0;  i < oTrainGoalList.size(); ++i) {	
			TrainPlan iter=oTrainGoalList.get(i);
			DataRow oRow = oTable.newRow();
			oRow.setValue("id",iter.getId());
			oRow.setValue("planid",iter.getId());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("name", iter.getName());
			oRow.setValue("traintype", iter.getTraintype());
			oRow.setValue("goal", iter.getNewTrainGoal());
			oRow.setValue("parentCode", iter.getParentCode());
			
			oRow.setValue("project", iter.getParent() != null ? iter.getParent().getName() : "");
			oRow.setValue("projectid", iter.getParent() != null ? iter.getParent().getId() : "");
			oRow.setValue("trainCategory", iter.getProjectType() != null ? iter.getProjectType() : "");
			oRow.setValue("classification", iter.getClassification() != null ? iter.getClassification().getName() : "");

			if(iter.getStart() != null)
			{
				try {
					oRow.setValue("start",  CommonHelper.formatTimestamp(   iter.getStart(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			if(iter.getEnd() != null)
			{
				try {
					oRow.setValue("end",  CommonHelper.formatTimestamp(   iter.getEnd(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}			

			TableBasic table = dao.findById(iter.getTable().getId(), ApplyTrainPlanTable.class);
			if(table != null){
				oRow.setValue("postname",  ((ApplyTrainPlanTable)table).getApplyEmployee() == null ?"":((ApplyTrainPlanTable)table).getApplyEmployee().getName());
			}else{
				table = dao.findById(iter.getTable().getId(), ApplyChangePlanTable.class);
				if(table != null){
					oRow.setValue("postname",  ((ApplyChangePlanTable)table).getApplyEmployee() == null ?"":((ApplyChangePlanTable)table).getApplyEmployee().getName());
				}else{
					oRow.setValue("postname",  "");
				}
			}

			if(iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0/* && iter.getTableSet().size() == 0*/){//未实施
				if(isStateFilter&&stateFilter.equals("apply")) {
					continue;
				}
				oRow.setValue("mgrstate",  "0");			
			}else{//已实施
				if(isStateFilter&&stateFilter.equals("appless")) {
					continue;
				}
				oRow.setValue("mgrstate",  "1");
			}

			 
			oRow.setValue("trainflock", iter.getTrainFlock() == null? "" : iter.getTrainFlock());
		 
			oRow.setValue("evaluation",  iter.getEvaluation() == null || iter.getEvaluation()== -1 ? "" : iter.getEvaluation());
			oRow.setValue("organizer", iter.getOrganizer()  == null ? "" : iter.getOrganizer());
			
			String lname="";
			if(iter.getLecturerSet() != null){
				for(Lecturer le: iter.getLecturerSet()){
					if(lname.isEmpty()){
						lname +=le.getName();
					}else{
						lname +=";"+le.getName();
					}
				}
			}
			oRow.setValue("lecturer", lname);
			oRow.setValue("lessonPre", iter.getLessonPre()  == null ? "" : iter.getLessonPre());
			oRow.setValue("studentnumber",new BigDecimal(iter.getNumber()).toPlainString());
			oRow.setValue("hours", iter.getHours());
			oRow.setValue("interOrExterTrain", iter.getInterOrExterTrain() == null ? "" : iter.getInterOrExterTrain());
			oRow.setValue("cost", new BigDecimal(iter.getCost()).toPlainString());
			
			String lsuper="";
			if(iter.getSupervisorSet() != null){
				for(Employee emp: iter.getSupervisorSet()){
					if(lsuper.isEmpty()){
						lsuper +=emp.getName();
					}else{
						lsuper +=";"+emp.getName();
					}
				}
			}
			oRow.setValue("supervisor", lsuper);
			oRow.setValue("address", iter.getAddress()  == null ? "" : iter.getAddress());
			
			oRow.setValue("createTime", iter.getTable() != null ? iter.getTable().getInitTime().toString() : "");

			oRow.setValue("remark", iter.getRemark() != null ? iter.getRemark() : "");
			
			if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				
				//课程数
				oRow.setValue("courseNum", iter.getAllCourseSet() != null ? iter.getAllCourseSet().size() : 0);
				//班级数
				oRow.setValue("trainClassNum", iter.getAllTrainClassSet() != null ? iter.getAllTrainClassSet().size() : 0);
				//培训计划实施表单数
				oRow.setValue("planActiveTableNum", iter.getTableSet() != null ? iter.getTableSet().size() : 0);
				//培训实施项目数
				oRow.setValue("impPlanItemNum", iter.getImplmenPlanSet() != null ? iter.getImplmenPlanSet().size() : 0);
				
				//逾期状态 
				boolean overDueState=false;
				//实施班级、课程总数
				int planItems=0;
				//结案班级、课程总数
				int closedPlansItem=0;
				//学习人数
				int currentStuNum=0;
				
				boolean currentItemsClosed= true;//当前项目是否结案

				for(Course course : iter.getAllCourseSet()){

					planItems++;
					currentStuNum += course.getEmpCount(dao);

					if(course.getIsClose()){
						closedPlansItem++;
					}else{
						currentItemsClosed=false;
					}

				}

				for(TrainClass trainclass : iter.getAllTrainClassSet()){

					planItems++;
					currentStuNum += trainclass.getEmpCount(dao);
					if(trainclass.getIsClose()){
						closedPlansItem++;
					}else{
						currentItemsClosed=false;
					}

				}

				Timestamp endTime= iter.getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(iter.getEnd(), 1,0):null;
				boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
				if(timeOver && !currentItemsClosed){//计划时间已到期，项目中存在未结案的课程或班级
					overDueState=true;
				}
				
				oRow.setValue("overDueState", overDueState ? "1" : "0");
				oRow.setValue("planItems", planItems);
				oRow.setValue("closedItems", closedPlansItem);
				oRow.setValue("currentStuNum", currentStuNum);
				
				
				rowArr.add(oRow);
			}
			total++;
			
			/*oRow.setValue("trainPlanActiveId","---");//表示未经过培训计划申请


			for(Course course : iter.getCourseSet()){
				if(isProjectFilter&&!course.getName().contains(projectFilter)) {
					continue;
				}
				if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				
				DataRow oR=	oTable.newRow();
				oR.copyFrom(oRow);
				oRow.setValue("id",UUID.randomUUID().toString());//解决多行id相同的问题
				oR.setValue("ccname",  course.getName());
				oR.setValue("ccid",  course.getId());
				oR.setValue("cctype", "0");//课程
				oR.setValue("stuno", course.getCourseReportItem() == null ?"":course.getCourseReportItem().getInnumber());// course.getEmpCount(dao));//学员人数
				oR.setValue("state", course.getStateText());
				if(isCloseFilter && !course.getIsClose().equals(closeStateFilter.equals("0") ? false:true)){//结案状态过滤
					continue;
				}
				oR.setValue("isclose", course.getIsClose() ? "1" : "0");
				


				//课程可能关联培训申请表
				ApplyTrainPlanActiveTable applyTable=(ApplyTrainPlanActiveTable) course.getTrainPlanActiveTable();
				if(applyTable !=null){
					if(isTrainPlanActiveIDFilter&&!applyTable.getId().contains(trainPlanActiveIDFilter)) {//培训计划实施申请过滤，同时表格不包含对应的过滤编码
						continue;
					}
					oR.setValue("trainPlanActiveId",applyTable.getId());//表单编码 						

				}else{
					if(isTrainPlanActiveIDFilter) {//不包含培训计划实施申请的，直接过滤该课程
						continue;
					}
				}
				
				//oTable.addRow(oR);
				rowArr.add(oR);
				}
				total++;
			}

			for(TrainClass trainclass : iter.getTrainClassSet()){

				if(isTrainPlanActiveIDFilter) {//班级中不包含培训计划申请，这里直接过滤
					continue;
				}

				if(isProjectFilter&&!trainclass.getName().contains(projectFilter)) {
					continue;
				}
				if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				DataRow oR=	oTable.newRow();
				oR.copyFrom(oRow);
				oRow.setValue("id",UUID.randomUUID().toString());//解决多行id相同的问题
				oR.setValue("ccname",  trainclass.getName());
				oR.setValue("ccid",  trainclass.getId());
				oR.setValue("cctype", "1");//班级
				oR.setValue("stuno", trainclass.getEmpCount(dao));//学员人数
				oR.setValue("state", trainclass.getStateText());
				if(isCloseFilter && !trainclass.getIsClose().equals(closeStateFilter.equals("0") ? false:true)){//结案状态过滤
					continue;
				}
				oR.setValue("isclose", trainclass.getIsClose() ? "1" : "0");
				//oTable.addRow(oR);
				rowArr.add(oR);
				}
				total++;
			}

			if(iter.getCourseSet().size() == 0 && iter.getTrainClassSet().size() == 0 ){//未实施
				if(!isTrainPlanActiveIDFilter && !isProjectFilter && !isCloseFilter) {
					if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
						rowArr.add(oRow);
					}
					total++;
				}
			}*/
		}
		return total;
	}
	
	/**导出培训计划统计情况表
	 * @param request
	 * @return
	 * @throws IOException 
	 */
	public ResponseEntity<byte[]> exportTrainPlanSituationForm(HttpServletRequest request) throws IOException {

		Map<String, Object> dataMap = new HashMap<String, Object>();  
		exportTrainPlanSituationFormInner(request,dataMap);
		
		
		String tableLayerStr=request.getParameter("tableLayer");
		if(tableLayerStr != null && tableLayerStr.equals("train_plan_check_level2")) {//二级审核版excel

			Map<String, Object> ndataMap = new HashMap<String, Object>();  
			
			List<Map<String, Object>> projectTableList = dataMap.get("projectTable") != null ? (List<Map<String, Object>>)dataMap.get("projectTable") : 	new ArrayList<Map<String, Object>>();

			List<Map<String, Object>> oPlanTableList = new ArrayList<Map<String, Object>>();
			
			Map<Integer,List<Map<String,String>>> signArrMap =new HashMap<Integer,List<Map<String,String>>>();
			
			int sheetIndex=0;
			
			Map<String,Employee>  emplyoeesMap =new HashMap<String,Employee>();//记录用户的id和Emplyoee对象
			List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee  ",Employee.class);
			for(Employee emp : oEmployeetList){
				emplyoeesMap.put(emp.getId(), emp);
			}
			
			for(Map<String, Object> projectTableIter : projectTableList)
			{
				
				List<Map<String, Object>> planTableList = projectTableIter.get("planTable") != null ? (List<Map<String, Object>>)projectTableIter.get("planTable") : 	new ArrayList<Map<String, Object>>();


				Map<String, Object> map = new HashMap<String, Object>();
				
				List<Map<String,String>> sheetMapList =new ArrayList<Map<String,String>>();

				map.put("name", projectTableIter.get("projectName"));
 				
				int imgStartIndex=planTableList.size() > 0 ?( planTableList.size() < 10 ?  12 :  planTableList.size() + 2 ): 2;//图片的开始行索引
				
			

				if(projectTableIter.get("approver") != null && !projectTableIter.get("approver").toString().isEmpty() ) {	//核准人

					String signPath = DistributionBaseMgr.getAbsolutePath( projectTableIter.get("approver").toString() ) ;
					if(!signPath.isEmpty()) {
  						map.put("approver", projectTableIter.get("approverid") != null ?  emplyoeesMap.get(projectTableIter.get("approverid").toString()).getName(): "");

						Map<String,String> signMap= new HashMap<String,String>();
						signMap.put("imgPath", signPath);
						signMap.put("col1","1");
						signMap.put("row1",String.valueOf(imgStartIndex));
						signMap.put("col2","2");
						signMap.put("row2",String.valueOf(imgStartIndex+1));
						sheetMapList.add(signMap);
					}
				}
				if(projectTableIter.get("examiner") != null && !projectTableIter.get("examiner").toString().isEmpty() ) {	//审查人

					String signPath = DistributionBaseMgr.getAbsolutePath( projectTableIter.get("examiner").toString() ) ;
					if(!signPath.isEmpty()){
 						map.put("examiner", projectTableIter.get("examinerid") != null ?  emplyoeesMap.get(projectTableIter.get("examinerid").toString()).getName(): "");
						
						Map<String,String> signMap= new HashMap<String,String>();
						signMap.put("imgPath",signPath);
						signMap.put("col1","4");
						signMap.put("row1",String.valueOf(imgStartIndex));
						signMap.put("col2","5");
						signMap.put("row2",String.valueOf(imgStartIndex+1));
						sheetMapList.add(signMap);
					}
				}
				
				if(projectTableIter.get("creator") != null && !projectTableIter.get("creator").toString().isEmpty() ) {	//制单人

					String signPath = DistributionBaseMgr.getAbsolutePath( projectTableIter.get("creator").toString() ) ;
					if(!signPath.isEmpty()){
						map.put("creator", projectTableIter.get("creatorid") != null ?  emplyoeesMap.get(projectTableIter.get("creatorid").toString()).getName(): "");

						Map<String,String> signMap= new HashMap<String,String>();
						signMap.put("imgPath",signPath);
						signMap.put("col1","10");
						signMap.put("row1",String.valueOf(imgStartIndex));
						signMap.put("col2","11");
						signMap.put("row2",String.valueOf(imgStartIndex+1));
						sheetMapList.add(signMap);

					}
				}
				
				signArrMap.put(sheetIndex++,sheetMapList);

				List<Map<String, Object>> itemTableList = new ArrayList<Map<String, Object>>();
				
				int index= 0;
				for(Map<String, Object> planTiter : planTableList)
				{
 				 
					Map<String, Object> itemTableMap = new HashMap<String, Object>();
							
					itemTableMap.put("index", ++index);
					itemTableMap.put("name",planTiter.get("name"));
					itemTableMap.put("goal",planTiter.get("goal"));
					itemTableMap.put("targets",planTiter.get("trainflock"));
					itemTableMap.put("evluation",planTiter.get("evaluation"));
					itemTableMap.put("organizer",planTiter.get("organizer"));
					itemTableMap.put("lecturer",planTiter.get("lecturer"));
					itemTableMap.put("lessonPre",planTiter.get("lessonPre"));
					
					String totalTime="";
					Object startTime =planTiter.get("start");
					Object endTime =planTiter.get("end");
					if(startTime != null ||  endTime != null) {
						totalTime= (startTime != null ? startTime.toString() : "/") + " - "+  (endTime != null ? endTime.toString() : "/");
					}
					
					itemTableMap.put("totalTime",totalTime);
					itemTableMap.put("stuno",planTiter.get("studentnumber"));
					itemTableMap.put("hours",planTiter.get("hours"));
					itemTableMap.put("interOrExterTrain",planTiter.get("interOrExterTrain"));
					itemTableMap.put("cost",planTiter.get("cost") != null ? Double.parseDouble(planTiter.get("cost").toString())/10000 : "");			
					itemTableMap.put("remark",planTiter.get("remark"));
					
					itemTableList.add(itemTableMap);

				}

				if(itemTableList.size()<10) {
					
					int addNum=10-itemTableList.size();//填空空白行的个数
					
					for(int ip=0;ip<addNum;ip++) {
						Map<String, Object> itemTableMap = new HashMap<String, Object>();
						
						itemTableMap.put("index", "");
						itemTableMap.put("name","");
						itemTableMap.put("goal","");
						itemTableMap.put("targets","");
						itemTableMap.put("evluation","");
						itemTableMap.put("organizer","");
						itemTableMap.put("lecturer","");
						itemTableMap.put("lessonPre","");
						itemTableMap.put("totalTime","");
						itemTableMap.put("stuno","");
						itemTableMap.put("hours","");
						itemTableMap.put("interOrExterTrain","");
						itemTableMap.put("cost","");			
						itemTableMap.put("remark","");
						
						itemTableList.add(itemTableMap);
					}
					
				}
				
				
				
				map.put("itemTable",itemTableList);
				oPlanTableList.add(map);

			}
			
			
			
			ndataMap.put("planTable",oPlanTableList);

			
			ResponseEntity<byte[]> response = null;
			try {
 				
				String templateFileDes=   CommonHelper.getTemplateDirType("train_plan_report_level2"+CommonHelper.getModuleFileLanguageType(request)+".xml","excel");//得到模板文件所在位置 				
				String xmlName="train_plan_report_level2"+CommonHelper.getModuleFileLanguageType(request)+".xml";
 				String customName= "train_plan_report_level2.xlsx";
 				
				response = CommonHelper.exportImageExcelFile(ndataMap,signArrMap,templateFileDes,xmlName,customName);

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;
		}else {

			//表单级数
			int tableLayer=tableLayerStr != null ? Integer.parseInt(tableLayerStr) :1;
			String exportFileType=request.getParameter("exportfiletype") != null ? request.getParameter("exportfiletype"):"";

			if (  exportFileType.equals("2")) {

				List<Map<String, Object>> projectTableList = dataMap.get("projectTable") != null ? (List<Map<String, Object>>)dataMap.get("projectTable") : 	new ArrayList<Map<String, Object>>();


				Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();

				if(tableLayer >= 1 )
				{				

					for(int i=0 ;i<11 ;i++) {//初始化11个sheet表
						List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
						dataListMap.put(i, Sheetlist );
					}




					List<List<Object>> Sheetlist = dataListMap.get(0);
					for(Map<String, Object> projectTableIter : projectTableList)
					{
						List<Object> itemList = new ArrayList<Object>();

						itemList.add(projectTableIter.get("projectName"));
						itemList.add(projectTableIter.get("depType"));
						itemList.add(projectTableIter.get("department"));
						itemList.add(projectTableIter.get("planNums"));
						itemList.add(projectTableIter.get("overDuePlanNums"));
						itemList.add(projectTableIter.get("planItems"));
						itemList.add(projectTableIter.get("closedPlanItems"));
						itemList.add(projectTableIter.get("planStuNums"));
						itemList.add(projectTableIter.get("currentStuNums"));
						itemList.add(projectTableIter.get("projectCode"));
						itemList.add(projectTableIter.get("projectCreater"));
						itemList.add(projectTableIter.get("projectCreaterDep"));
						itemList.add(projectTableIter.get("projectInitTime"));
						itemList.add(projectTableIter.get("remark"));
						Sheetlist.add(itemList);


						if(tableLayer >= 2 )
						{
							List<List<Object>> Sheetlist2 = dataListMap.get(1);

							List<Map<String, Object>> planTableList = projectTableIter.get("planTable") != null ? (List<Map<String, Object>>)projectTableIter.get("planTable") : 	new ArrayList<Map<String, Object>>();


							String planLastParentRoute=(String) projectTableIter.get("projectName");

							if(planTableList.size() > 0) {
								List<Object> itemList2 = new ArrayList<Object>();
								itemList2.add( planLastParentRoute);
								Sheetlist2.add(itemList2);
							}


							for(Map<String, Object> planTiter : planTableList)
							{
								List<Object> planRowList = new ArrayList<Object>();
								planRowList.add("");

								planRowList.add(planTiter.get("code"));
								planRowList.add(planTiter.get("name"));
								planRowList.add(planTiter.get("trainCategory"));
								planRowList.add(planTiter.get("goal"));
								planRowList.add(planTiter.get("classification"));

								planRowList.add(planTiter.get("trainflock"));
								planRowList.add(planTiter.get("parentCode"));
								planRowList.add(planTiter.get("mgrstate"));
								planRowList.add(planTiter.get("trainClassNum"));
								planRowList.add(planTiter.get("courseNum"));

								planRowList.add(planTiter.get("impPlanItemNum"));
								planRowList.add(planTiter.get("planActiveTableNum"));
								planRowList.add(planTiter.get("overDueState"));
								planRowList.add(planTiter.get("planItems"));
								planRowList.add(planTiter.get("closedItems"));

								planRowList.add(planTiter.get("studentnumber"));
								planRowList.add(planTiter.get("currentStuNum"));
								planRowList.add(planTiter.get("evaluation"));
								planRowList.add(planTiter.get("traintype"));
								planRowList.add(planTiter.get("lecturer"));

								planRowList.add(planTiter.get("lessonPre"));
								planRowList.add(planTiter.get("start"));
								planRowList.add(planTiter.get("end"));
								planRowList.add(planTiter.get("hours"));
								planRowList.add(planTiter.get("interOrExterTrain"));

								planRowList.add(planTiter.get("cost"));
								planRowList.add(planTiter.get("address"));
								planRowList.add(planTiter.get("organizer"));
								planRowList.add(planTiter.get("supervisor"));
								planRowList.add(planTiter.get("postname"));
								planRowList.add(planTiter.get("createTime"));

								Sheetlist2.add(planRowList);


								if(tableLayer >= 3 )
								{

									//三级班级表								
									List<Map<String, Object>> trainClassTableList = planTiter.get("trainClassTable") != null ? (List<Map<String, Object>>)planTiter.get("trainClassTable") : 	new ArrayList<Map<String, Object>>();

									List<List<Object>> Sheetlist3 = dataListMap.get(2);


									String trainClassLastParentRoute=planLastParentRoute +" > "+(String) planTiter.get("code")+":"+(String) planTiter.get("name");

									if(trainClassTableList.size() > 0) {
										List<Object> itemList3 = new ArrayList<Object>();
										itemList3.add( trainClassLastParentRoute);
										Sheetlist3.add(itemList3);
									}

									for(Map<String, Object> trianClassTiter : trainClassTableList)
									{
										List<Object> trainClassRowList = new ArrayList<Object>();
										trainClassRowList.add("");

										trainClassRowList.add(trianClassTiter.get("tableId"));
										trainClassRowList.add(trianClassTiter.get("code"));
										trainClassRowList.add(trianClassTiter.get("name"));
										trainClassRowList.add(trianClassTiter.get("isClosed"));
										trainClassRowList.add(trianClassTiter.get("stuNo"));
										trainClassRowList.add(trianClassTiter.get("state"));								 

										Sheetlist3.add(trainClassRowList);

									}

									//三级课程表									
									List<Map<String, Object>> courseTableList = planTiter.get("courseTable") != null ? (List<Map<String, Object>>)planTiter.get("courseTable") : 	new ArrayList<Map<String, Object>>();


									List<List<Object>> Sheetlist4 = dataListMap.get(3);

									String courseLastParentRoute=planLastParentRoute +" > "+(String) planTiter.get("code")+":"+(String) planTiter.get("name");

									if(courseTableList.size() > 0) {
										List<Object> itemList4 = new ArrayList<Object>();
										itemList4.add( courseLastParentRoute);
										Sheetlist4.add(itemList4);
									}


									for(Map<String, Object> courseTiter : courseTableList)
									{
										List<Object> courseRowList = new ArrayList<Object>();
										courseRowList.add("");

										courseRowList.add(courseTiter.get("tableId"));
										courseRowList.add(courseTiter.get("code"));
										courseRowList.add(courseTiter.get("name"));
										courseRowList.add(courseTiter.get("isClosed"));
										courseRowList.add(courseTiter.get("stuNo"));
										courseRowList.add(courseTiter.get("state"));								 

										Sheetlist4.add(courseRowList);

									}



									//三级拆解计划项目表
									List<Map<String, Object>> itemTableList = planTiter.get("itemTable") != null ? (List<Map<String, Object>>)planTiter.get("itemTable") : 	new ArrayList<Map<String, Object>>();

									List<List<Object>> Sheetlist5 = dataListMap.get(4);

									String itemLastParentRoute=planLastParentRoute +" > "+(String) planTiter.get("code")+":"+(String) planTiter.get("name");

									if(itemTableList.size() > 0) {
										List<Object> itemList5 = new ArrayList<Object>();
										itemList5.add( itemLastParentRoute);
										Sheetlist5.add(itemList5);

									}

									for(Map<String, Object> itemTiter : itemTableList)
									{
										List<Object> itemRowList = new ArrayList<Object>();
										itemRowList.add("");

										itemRowList.add(itemTiter.get("name"));
										itemRowList.add(itemTiter.get("trainClassNum"));
										itemRowList.add(itemTiter.get("courseNum"));
										itemRowList.add(itemTiter.get("planActiveTableNum"));
										itemRowList.add(itemTiter.get("overDueState"));			
										itemRowList.add(itemTiter.get("planItems"));		

										itemRowList.add(itemTiter.get("closedItems"));
										itemRowList.add(itemTiter.get("currentStuNum"));
										itemRowList.add(itemTiter.get("tableId"));
										itemRowList.add(itemTiter.get("creater"));
										itemRowList.add(itemTiter.get("createrDep"));			
										itemRowList.add(itemTiter.get("initTime"));		

										itemRowList.add(itemTiter.get("state"));
										itemRowList.add(itemTiter.get("implementers"));
										itemRowList.add(itemTiter.get("trainees"));

										Sheetlist5.add(itemRowList);


										if(tableLayer >= 4 )	{
											//四级拆解计划-班级表
											List<Map<String, Object>> itemTrainClassTableList = itemTiter.get("itemTrainClassTable") != null ? (List<Map<String, Object>>)itemTiter.get("itemTrainClassTable") : 	new ArrayList<Map<String, Object>>();

											List<List<Object>> Sheetlist7 = dataListMap.get(6);


											String  itemTrainClassLastParentRoute=itemLastParentRoute +" > "+(String) itemTiter.get("tableId")+":"+(String) itemTiter.get("name");

											if(itemTrainClassTableList.size() > 0) {
												List<Object> itemList7 = new ArrayList<Object>();
												itemList7.add( itemTrainClassLastParentRoute);
												Sheetlist7.add(itemList7);

											}

											for(Map<String, Object> itemTrainClassTiter : itemTrainClassTableList)
											{
												List<Object> itemTrainClassRowList = new ArrayList<Object>();
												itemTrainClassRowList.add("");

												itemTrainClassRowList.add(itemTrainClassTiter.get("tableId"));
												itemTrainClassRowList.add(itemTrainClassTiter.get("code"));
												itemTrainClassRowList.add(itemTrainClassTiter.get("name"));
												itemTrainClassRowList.add(itemTrainClassTiter.get("isClosed"));
												itemTrainClassRowList.add(itemTrainClassTiter.get("stuNo"));	
												itemTrainClassRowList.add(itemTrainClassTiter.get("state"));								 

												Sheetlist7.add(itemTrainClassRowList);

											}

											//四级拆解计划-课程表
											List<Map<String, Object>> itemCourseTableList = itemTiter.get("itemCourseTable") != null ? (List<Map<String, Object>>)itemTiter.get("itemCourseTable") : 	new ArrayList<Map<String, Object>>();

											List<List<Object>> Sheetlist8 = dataListMap.get(7);

											String  itemCourseLastParentRoute=itemLastParentRoute +" > "+(String) itemTiter.get("tableId")+":"+(String) itemTiter.get("name");


											if(itemCourseTableList.size() > 0) {
												List<Object> itemList8 = new ArrayList<Object>();
												itemList8.add( itemCourseLastParentRoute);
												Sheetlist8.add(itemList8);
											}


											for(Map<String, Object> itemCourseTiter : itemCourseTableList)
											{
												List<Object> itemCourseRowList = new ArrayList<Object>();
												itemCourseRowList.add("");

												itemCourseRowList.add(itemCourseTiter.get("tableId"));
												itemCourseRowList.add(itemCourseTiter.get("code"));
												itemCourseRowList.add(itemCourseTiter.get("name"));
												itemCourseRowList.add(itemCourseTiter.get("isClosed"));
												itemCourseRowList.add(itemCourseTiter.get("stuNo"));	
												itemCourseRowList.add(itemCourseTiter.get("state"));								 

												Sheetlist8.add(itemCourseRowList);

											}


											//四级拆解计划-培训计划实施申请单
											List<Map<String, Object>> itemActiveTableList = itemTiter.get("itemActiveTable") != null ? (List<Map<String, Object>>)itemTiter.get("itemActiveTable") : 	new ArrayList<Map<String, Object>>();

											List<List<Object>> Sheetlist9 = dataListMap.get(8);

											String  itemActiveLastParentRoute=itemLastParentRoute +" > "+(String) itemTiter.get("tableId")+":"+(String) itemTiter.get("name");

											if(itemActiveTableList.size() > 0) {
												List<Object> itemList9 = new ArrayList<Object>();
												itemList9.add( itemActiveLastParentRoute);
												Sheetlist9.add(itemList9);
											}



											for(Map<String, Object> itemActiveTiter : itemActiveTableList)
											{
												List<Object> itemActiveRowList = new ArrayList<Object>();
												itemActiveRowList.add("");

												itemActiveRowList.add(itemActiveTiter.get("tableId"));
												itemActiveRowList.add(itemActiveTiter.get("creater"));
												itemActiveRowList.add(itemActiveTiter.get("createrDep"));
												itemActiveRowList.add(itemActiveTiter.get("initTime"));	

												Sheetlist9.add(itemActiveRowList);

												if(tableLayer >= 5 )	{

													//五级培训实施计划申请-实施班级课程
													List<Map<String, Object>> itemTargetTableList = itemActiveTiter.get("itemTargetTable") != null ? (List<Map<String, Object>>)itemActiveTiter.get("itemTargetTable") : 	new ArrayList<Map<String, Object>>();

													List<List<Object>> Sheetlist11 = dataListMap.get(10);

													String  itemTargetTableLastParentRoute=itemActiveLastParentRoute +" > "+(String) itemActiveTiter.get("tableId");

													if(itemTargetTableList.size() > 0) {
														List<Object> itemList10 = new ArrayList<Object>();
														itemList10.add( itemTargetTableLastParentRoute);
														Sheetlist11.add(itemList10);
													}



													for(Map<String, Object>  itemTargetTable : itemTargetTableList)
													{
														List<Object>  itemTargetTableRowList = new ArrayList<Object>();
														itemTargetTableRowList.add("");

														itemTargetTableRowList.add( itemTargetTable.get("type"));
														itemTargetTableRowList.add( itemTargetTable.get("code"));
														itemTargetTableRowList.add( itemTargetTable.get("name"));
														itemTargetTableRowList.add( itemTargetTable.get("isClosed"));
														itemTargetTableRowList.add( itemTargetTable.get("stuNo"));
														itemTargetTableRowList.add( itemTargetTable.get("state"));	

														Sheetlist11.add(itemTargetTableRowList);

													}	
												}

											}				
										}




									}


									//三级培训计划实施申请表
									List<Map<String, Object>> planActiveTableList = planTiter.get("planActiveTable") != null ? (List<Map<String, Object>>)planTiter.get("planActiveTable") : 	new ArrayList<Map<String, Object>>();

									List<List<Object>> Sheetlist6 = dataListMap.get(5);

									String planActiveLastParentRoute=planLastParentRoute +" > "+(String) planTiter.get("code")+":"+(String) planTiter.get("name");

									if(planActiveTableList.size() > 0) {

										List<Object> itemList6 = new ArrayList<Object>();
										itemList6.add( planActiveLastParentRoute);
										Sheetlist6.add(itemList6);

									}


									for(Map<String, Object> planActiveTiter : planActiveTableList)
									{
										List<Object> planActiveRowList = new ArrayList<Object>();
										planActiveRowList.add("");

										planActiveRowList.add(planActiveTiter.get("tableId"));
										planActiveRowList.add(planActiveTiter.get("creater"));
										planActiveRowList.add(planActiveTiter.get("createrDep"));
										planActiveRowList.add(planActiveTiter.get("initTime"));								 

										Sheetlist6.add(planActiveRowList);

										if(tableLayer >= 4 )	{
											//四级培训实施计划申请-实施班级课程
											List<Map<String, Object>> planTargetTableList = planActiveTiter.get("planTargetTable") != null ? (List<Map<String, Object>>)planActiveTiter.get("planTargetTable") : 	new ArrayList<Map<String, Object>>();

											List<List<Object>> Sheetlist10 = dataListMap.get(9);

											String  itemActiveLastParentRoute=planActiveLastParentRoute +" > "+(String) planActiveTiter.get("tableId");

											if(planTargetTableList.size() > 0) {

												List<Object> itemList10 = new ArrayList<Object>();
												itemList10.add( itemActiveLastParentRoute);
												Sheetlist10.add(itemList10);

											}

											for(Map<String, Object> planTargetTiter : planTargetTableList)
											{
												List<Object> planTargetRowList = new ArrayList<Object>();
												planTargetRowList.add("");

												planTargetRowList.add(planTargetTiter.get("type"));
												planTargetRowList.add(planTargetTiter.get("code"));
												planTargetRowList.add(planTargetTiter.get("name"));
												planTargetRowList.add(planTargetTiter.get("isClosed"));
												planTargetRowList.add(planTargetTiter.get("stuNo"));
												planTargetRowList.add(planTargetTiter.get("state"));	

												Sheetlist10.add(planTargetRowList);

											}	
										}

									}


								}



							}
						}


					}
				}




				ServletContext servletContext = request.getServletContext();
				String templatePath = servletContext.getRealPath("/trainWeb/template/train_plan_report_export"
						+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
				ResponseEntity<byte[]> response = null;
				try {
					response = CommonHelper.exportFile(templatePath, dataListMap, "train_plan_report_export.xlsx");
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				return response;

			}else {
				ResponseEntity<byte[]> response = null;
				try {
					ServletContext servletContext = request.getServletContext();
					String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
					String xmlName="train_plan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
					String docxName="train_plan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".docx";
					String customName= "train_plan_report_export.doc";
					response = CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,false,null, distributionBase,true);  

				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				return response;
			}
		}

	}
	public ResponseEntity<byte[]> exportTrainPlanForm(HttpServletRequest request) {
		
		List<TrainPlan> oTrainGoalList=new ArrayList<TrainPlan>();
        queryActivePlanListInner(request,oTrainGoalList);
        
    	List<List<Object>> list = new ArrayList<List<Object>>();
		
		for (int i = 0;  i <oTrainGoalList.size(); ++i) {	
			TrainPlan iter=oTrainGoalList.get(i);
			List<Object> olist=new ArrayList<Object>();
			ApplyTrainPlanTable applyTrainPlanTable = dao.findById(iter.getTable().getId(), ApplyTrainPlanTable.class);
		
			olist.add( iter.getParent() == null ? "" : iter.getParent().getName());//所属计划
			olist.add(iter.getCode());//培训项目编码
			olist.add(iter.getName());//培训项目名称
			olist.add(iter.getProjectType() != null ?  CommonHelper.getTrainPlanClassificationLang(iter.getProjectType()) : "");		//培训项目类型
			olist.add(iter.getNewTrainGoal());//培训目标			
			olist.add(iter.getClassification() != null ?iter.getClassification().getName():"");	//培训项目分类	
			olist.add(iter.getTrainFlock());//培训对象
			olist.add(iter.getParentCode());//上级培训项目编码
			olist.add(iter.getEvaluation() == null || iter.getEvaluation() == -1 ? "" : iter.getEvaluation());//效果评估
			olist.add(CommonHelper.getTrainPlanTypeLang(iter.getTraintype()));//培训方式
			
			String teacherName="";
			Set<Lecturer> lecSet=iter.getLecturerSet();
			if( lecSet != null){
				for(Lecturer lec:lecSet){
					teacherName += lec.getName()+";";
				}		
			}
			olist.add(teacherName);
			
			olist.add(iter.getLessonPre());//教案准备
		
			if(iter.getStart() != null){
				try {
					olist.add( CommonHelper.formatTimestamp( iter.getStart(), "yyyy-MM") );//培训项目开始日期
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					olist.add("");
				}
			}else{
				olist.add("");
			}
			
			if(iter.getEnd() != null){
				try {
					olist.add( CommonHelper.formatTimestamp( iter.getEnd(), "yyyy-MM") );//培训项目结束日期
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					olist.add("");
				}
			}else{
				olist.add("");
			}
			olist.add(new BigDecimal(iter.getNumber()).toPlainString());//培训人数
			olist.add(iter.getHours());//时数
			olist.add(CommonHelper.getTrainPlanInterOrExterLang(iter.getInterOrExterTrain()));//内外训			
			olist.add(new BigDecimal(iter.getCost()).toPlainString());//培训费用
			
			olist.add(iter.getAddress()!= null && !iter.getAddress().isEmpty() ? iter.getAddress() : "");//培训地点
			olist.add(iter.getOrganizer());//责任部门
		    if(iter.getSupervisorSet() != null){//培训项目负责人
		    	String names="";
		    	for(Employee emp: iter.getSupervisorSet()){
		    		if(names.equals("")){
		    			names =emp.getName();
		    		}else{
		    			names +=";"+emp.getName();
		    		}
		    	}
		    	olist.add(names);
		    }else{
		    	olist.add("");
		    }
		    
		    olist.add(iter.getRemark()!=null && !iter.getRemark().isEmpty() ?  iter.getRemark() : "");//备注
		    
		    olist.add(iter.getTable()!=null ? iter.getTable().getInitTime().toString() : "");//创建时间
		    
		    list.add(olist);
		}
		
		
		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_plan_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "train_plan.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;
	}
	public ResponseEntity<byte[]> downloadApplyDetailModule(HttpServletRequest request) throws IOException {
		ServletContext servletContext = request.getServletContext();
		String realPath = servletContext.getRealPath("/trainWeb/template/train_plan_apply_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment","detail.xlsx");    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject importTrainPlanApplyDetail(MultipartFile fromFile, HttpServletRequest request) {
		JSONArray data=new JSONArray();
		try {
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
				// 写入文件
				fromFile.transferTo(file);
				//读取Excel文件
				FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
				List<List<Object>> list;
				
				list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);
				
				if(list.size() == 0){
					return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1449")+"");
				}	
				File destFile =new File(filePath, fileName);
				destFile.delete();
				
				//提前获取人员Map
				Map<String,Employee> emplyoeesMap=new HashMap<String, Employee>();
				List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee  ",Employee.class);
				for(Employee emp : oEmployeetList){
					emplyoeesMap.put(emp.getCode(), emp);
				}
				
				Set<String> planStyleArr=new HashSet<String>();//培训方式
				planStyleArr.add(""+LangHelper.getMessage("auto_1928")+"");
				planStyleArr.add(""+LangHelper.getMessage("auto_1929")+"");
				planStyleArr.add(""+LangHelper.getMessage("auto_1930")+"");
				
				Set<String> interOrExterTrainArr=new HashSet<String>();//内外训
				interOrExterTrainArr.add(""+LangHelper.getMessage("auto_1931")+"");
				interOrExterTrainArr.add(""+LangHelper.getMessage("auto_1932")+"");
				
				
				List<TrainSpace> spaces=dao.findByHQL("from TrainSpace ", TrainSpace.class);
				List<String>spacesName=new ArrayList<String>();
				for(TrainSpace space : spaces){
					spacesName.add(space.getName());
				}
				
				//提前查询出讲师的Map、所有在职状态的员工Map、外部机构Map减少读取数据库次数
				Set<Lecturer>  lecturerSet =new HashSet<Lecturer>();//记录Lecturer对象
				List<Lecturer>	lectrueDaoList = dao.findByHQL("from Lecturer",Lecturer.class);
				for(Lecturer lec : lectrueDaoList){
					lecturerSet.add(lec);
				}
				
				Set<String> planClassificationArr=new HashSet<String>();//计划类型
				planClassificationArr.add(LangHelper.getMessage("z_0106"));
				planClassificationArr.add(LangHelper.getMessage("z_0107"));
				planClassificationArr.add(LangHelper.getMessage("z_0108"));
				
				//培训目标
				List<TrainGoal> oTrainGoalList = dao.findByHQL("from TrainGoal as Q ",TrainGoal.class);
				Map<String,String> goalNameMap=new HashMap<String,String>();
				for(TrainGoal goal : oTrainGoalList){
					goalNameMap.put(goal.getId(),goal.getTitle());
				}
				
				//计划分类
				Map<String,String> planTypeMap=new HashMap<String,String>();//计划类型
				CommTree oRoot = dao.findById("trainPlanClassificationRoot",CommTree.class);
				List<CommTree>	schildList=new ArrayList<CommTree>(); 
				oRoot.getAllChildrenList(schildList);
				for(CommTree tree: schildList){
					planTypeMap.put(tree.getId(),tree.getName());
				}
				
				Set<String> planCodeSet=new HashSet<String>();//计划编码

				
				Map<Integer,HashSet<Lecturer>> rowlecsMap=new HashMap<Integer,HashSet<Lecturer>>();//记录每行需要添加的讲师
				
				//检查导入数据（必填项是否填写，内外训、培训方式是否存在，效果评估、时数(时)、培训人数和培训费用是否为数字，培训地点是否存在，计划开始时间和计划结束时间是否为有效时间，结束时间是否晚于开始时间），
				String errorMsg="";//记录错误信息
				String rowErrorMsg="";//记录每行的错误信息提示
				for (int i=0; i<list.size() ; i++) {
					rowErrorMsg="";
					List<Object> li= list.get(i);
					String pCode=li.size() >0 ? li.get(0).toString().trim(): "";//培训项编码
					String pName=li.size() >1 ? li.get(1).toString().trim(): "";//培训项名称	
					String pClassifacation=li.size() >2 ? li.get(2).toString().trim(): "";//培训项类型
					String pGoal=li.size() >3 ? li.get(3).toString().trim(): ""; //培训目标
					String pPlanstyle=li.size() >4 ? li.get(4).toString().trim(): "";	//培训项分类
					String parentCode=li.size() >5 ? li.get(5).toString().trim(): "";	//上级培训项目编码
					String pTrainFlock=li.size() >6 ? li.get(6).toString().trim(): "";//培训对象
					String pEvaluation=li.size() >7 ? li.get(7).toString().trim(): "";//效果评估
					String pStyle=li.size() >8 ? li.get(8).toString().trim(): "";//培训方式
					String pLecturers=li.size() >9 ? li.get(9).toString().trim(): "";//培训讲师
					String pLessonPre=li.size() >10 ? li.get(10).toString().trim(): "";//教案准备
					String pStart=li.size() >11 ? li.get(11).toString().trim(): "";//开始日期
					String pEnd=li.size() >12 ? li.get(12).toString().trim(): "";//结束日期
					String pNum=li.size() >13 ? li.get(13).toString().trim(): "";//培训人数
					String pHours=li.size() >14 ? li.get(14).toString().trim(): "";//时数
					String pInterOrExterTrain=li.size() >15 ? li.get(15).toString().trim(): "";//内外训
					String pCost=li.size() >16 ? li.get(16).toString().trim(): "";//培训费用
					String pSpace=li.size() >17 ? li.get(17).toString().trim(): "";//培训场地
					String pOrganizer=li.size() >18 ? li.get(18).toString().trim(): "";//责任部门
					String pSupervisor=li.size() >19 ? li.get(19).toString().trim(): "";//培训项负责人
					String pMark=li.size() >20 ? li.get(20).toString().trim(): "";//备注			
					
					

					if(pCode.isEmpty()){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_2353")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}else{
						if(planCodeSet.contains(pCode)){
							rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_2353")+LangHelper.getMessage("z_0101")+";&nbsp;&nbsp;";
						}else{
							planCodeSet.add(pCode);
						}
					}
					
					if(pName.isEmpty()){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_2354")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}
					
					if(pGoal.isEmpty()){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("3000_135")+":"+LangHelper.getMessage("3000_135")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					}
					
					/*if(pClassifacation.isEmpty()){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0104") +""+LangHelper.getMessage("auto_2523")+"&nbsp;&nbsp;";
					}else	*/
					if( !pClassifacation.isEmpty() && !planClassificationArr.contains(pClassifacation)){
							rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0104")+"</span> '"+pClassifacation+"'"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}
					

					/*if(!pGoal.isEmpty() && !goalNameMap.containsValue(pGoal)){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("3000_135")+"</span> '"+pGoal+"'"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}*/
					
					if(!pPlanstyle.isEmpty() && !planTypeMap.containsValue(pPlanstyle)){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0105")+"</span> '"+pPlanstyle+"'"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}
					
					
					if(!pStyle.isEmpty() && !planStyleArr.contains(pStyle)){
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1936")+""+pStyle+"</span>"+LangHelper.getMessage("auto_1937")+";&nbsp;&nbsp;";
					}
					
					//判断讲师是否存在，若是内部讲师则验证讲师名称对应的讲师是否存在，若是外部讲师则查询对应培训机构的讲师是否存在
					if(!pLecturers.isEmpty()){
						String[] lectureArr=pLecturers.split(";");
						for(String lec: lectureArr){
							 String[] strArr=lec.split("##");//用##分隔外部讲师名称后面培训机构
							
							 if(strArr.length == 1){//不包含##，认为是内部讲师，判断内部讲师是否存在
								 boolean exit=false;
								 for(Lecturer lecturer: lecturerSet){
									 if(lecturer.getInnerLecturer() != null && lecturer.getInnerLecturer().getName().equals(strArr[0])){
										 exit=true;

										 if(rowlecsMap.get(i) == null){
											 rowlecsMap.put(i, new HashSet<Lecturer>());
										 }
										 rowlecsMap.get(i).add(lecturer);									
										 break;
									 }
								 }

								 if(!exit){
									 rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1938")+""+strArr[0]+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
								 }

							 }else{//包含##，认为是外部讲师，判断外部讲师是否存在
								 boolean exit=false;
								 String lecName=strArr[0];
								 String insName=strArr[strArr.length-1];//获取最后一个##分隔的培训机构
								 for(Lecturer lecturer: lecturerSet){
									 if(lecturer.getInistitution() != null && lecturer.getInistitution().getName().equals(insName) &&  lecturer.getName().equals(lecName)) {
										 exit=true;

										 if(rowlecsMap.get(i) == null){
											 rowlecsMap.put(i, new HashSet<Lecturer>());
										 }
										 rowlecsMap.get(i).add(lecturer);									
										 break;
									 }
								 }		
								 
								 if(!exit){
									 rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1939")+":"+insName+""+LangHelper.getMessage("auto_1940")+""+lecName+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
								 }
								 
							}
						}
						
					}else{
						rowlecsMap.put(i, new HashSet<Lecturer>());
					}
					
					
					
					boolean isStartLegal=false;
					if(!pStart.isEmpty()){
						try{
								Date date=new SimpleDateFormat("yyyy-MM").parse( pStart.trim());
								isStartLegal=true;
						}catch(Exception e){
							isStartLegal=false;
							rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1941")+""+pStart+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
						}
					}
					if(!pEnd.isEmpty()){
						try{
								Date date=new SimpleDateFormat("yyyy-MM").parse( pEnd.trim());
								if(isStartLegal){
									Date dateS=new SimpleDateFormat("yyyy-MM").parse( pStart.trim());
									if(date.getTime() < dateS.getTime()){
										rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1941")+""+pStart+""+LangHelper.getMessage("auto_1942")+""+pEnd+"</span>;&nbsp;&nbsp;";
									}
								}
								
								
						}catch(Exception e){
							rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1943")+""+pEnd+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
						}
					}
					
					if(!pNum.isEmpty() && !pNum.matches("^\\+?\\d+")){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1944")+"</span> '"+pNum+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
					}
					
					if(!pHours.isEmpty() && !pHours.matches("^\\+?\\d+(\\.\\d+)?$")){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1945")+"</span> '"+pHours+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
					}

					if(!pInterOrExterTrain.isEmpty() && !interOrExterTrainArr.contains(pInterOrExterTrain)){
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1946")+""+pInterOrExterTrain+"</span>"+LangHelper.getMessage("auto_1937")+";&nbsp;&nbsp;";
					}
					

					if(!pCost.isEmpty() && !pCost.matches("^\\+?\\d+(\\.\\d+)?$")){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1947")+"</span> '"+pCost+"'"+LangHelper.getMessage("auto_1744")+";&nbsp;&nbsp;";
					}
					
					if(!pSpace.isEmpty() && !spacesName.contains(pSpace)){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1948")+"</span> "+pSpace+""+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}				
					
					if(!pSupervisor.isEmpty()){
						String[] ids=pSupervisor.split(";");
						for(int j=0;j<ids.length;j++){
							if(!emplyoeesMap.containsKey(ids[j])){//不存在对应的员工编号
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1949")+"</span> "+ids[j]+""+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
							}
						}
						
					}
					
					
					
					 if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
		                	errorMsg+="<p>"+rowErrorMsg+"</p>";
		                }			
				}
				
				if(!errorMsg.equals("")){
					return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
				}
				
				int countTotoal=20;
				//数据构造数组
				int index=0;
				for (List<Object> li : list) {
					
					if(li.size() <countTotoal){//需要填充数据
						for(int j=li.size();j<countTotoal;j++){
							li.add("");
						}
					}
					
					String pCode=li.size() >0 ? li.get(0).toString().trim(): "";//培训项编码
					String pName=li.size() >1 ? li.get(1).toString().trim(): "";//培训项名称	
					String pClassifacation=li.size() >2 ? li.get(2).toString().trim(): "";//培训项类型
					String pGoal=li.size() >3 ? li.get(3).toString().trim(): ""; //培训目标
					String pPlanstyle=li.size() >4 ? li.get(4).toString().trim(): "";	//培训项分类
					String parentCode=li.size() >5 ? li.get(5).toString().trim(): "";	//上级培训项目编码
					String pTrainFlock=li.size() >6 ? li.get(6).toString().trim(): "";//培训对象
					String pEvaluation=li.size() >7 ? li.get(7).toString().trim(): "";//效果评估
					String pStyle=li.size() >8 ? li.get(8).toString().trim(): "";//培训方式
					String pLecturers=li.size() >9 ? li.get(9).toString().trim(): "";//培训讲师
					String pLessonPre=li.size() >10 ? li.get(10).toString().trim(): "";//教案准备
					String pStart=li.size() >11 ? li.get(11).toString().trim(): "";//开始日期
					String pEnd=li.size() >12 ? li.get(12).toString().trim(): "";//结束日期
					String pNum=li.size() >13 ? li.get(13).toString().trim(): "";//培训人数
					String pHours=li.size() >14 ? li.get(14).toString().trim(): "";//时数
					String pInterOrExterTrain=li.size() >15 ? li.get(15).toString().trim(): "";//内外训
					String pCost=li.size() >16 ? li.get(16).toString().trim(): "";//培训费用
					String pSpace=li.size() >17 ? li.get(17).toString().trim(): "";//培训场地
					String pOrganizer=li.size() >18 ? li.get(18).toString().trim(): "";//责任部门
					String pSupervisor=li.size() >19 ? li.get(19).toString().trim(): "";//培训项负责人
					String pMark=li.size() >20 ? li.get(20).toString().trim(): "";//备注					
					
					
					
					JSONObject applyDetail=new JSONObject();
					applyDetail.put("id",UUID.randomUUID().toString());
					applyDetail.put("code",pCode);
					applyDetail.put("name",pName);
					
					applyDetail.put("trainCategory",CommonHelper.getTrainPlanClassificationIndex(pClassifacation) );
					
					applyDetail.put("newTrainGoal",pGoal);
					/*if(!pGoal.isEmpty()){
						String goalKey =(String) CommonHelper.getMapFirstKeyByValue(goalNameMap, pGoal);
						applyDetail.put("trainGoal",goalNameMap.get(goalKey));
						applyDetail.put("trainGoalid",goalKey);
					}else{
						applyDetail.put("trainGoal","");
						applyDetail.put("trainGoalid","");
					}*/
					
					if(!pPlanstyle.isEmpty()){
						String pstyleKey =(String) CommonHelper.getMapFirstKeyByValue(planTypeMap, pPlanstyle);
						applyDetail.put("classification",planTypeMap.get(pstyleKey));
						applyDetail.put("classificationid",pstyleKey);
					}else{
						applyDetail.put("classification","");
						applyDetail.put("classificationid","");
					}
					
					applyDetail.put("parentCode",parentCode);
					
					applyDetail.put("trainFlock",pTrainFlock);
					applyDetail.put("evaluation",pEvaluation);
					applyDetail.put("organizer",pOrganizer);	
					applyDetail.put("traintype",CommonHelper.getTrainPlanTypeIndex(pStyle));
					
					HashSet<Lecturer> lecSet=rowlecsMap.get(index);
					String teacherName="";
					String teacherId="";
					if(lecSet != null ){
						for(Lecturer lec:lecSet){
							teacherName += lec.getName()+",";
							teacherId += lec.getId()+"##";
						}		
					}
							
					applyDetail.put("trainTearcher",teacherName);
					applyDetail.put("trainTearcherid",teacherId);
					
					applyDetail.put("lessonPre",pLessonPre);
					applyDetail.put("start",pStart);
					applyDetail.put("end",pEnd);
					applyDetail.put("studentnumber",pNum);
					applyDetail.put("hours",pHours);
					applyDetail.put("interOrExterTrain",CommonHelper.getTrainPlanInterOrExterIndex(pInterOrExterTrain));	
					applyDetail.put("cost",pCost);
					
					
					
					
					
					String spaceName="";
					if(pSpace !=null) {
						//List<TrainSpace> spaces=dao.findByHQL("from TrainSpace as Q where Q.name = \'"+li.get(5).toString().replace("\n", "")+"\'", TrainSpace.class);
						//spaceName=spaces.size()>0?li.get(5).toString():"";
						spaceName=spacesName.contains(pSpace) ? pSpace :"";
					}
					applyDetail.put("address",spaceName);
					
					applyDetail.put("goal","");
					
					applyDetail.put("organizer",pOrganizer);

					String names="";
					String eIds="";
					if(!pSupervisor.isEmpty()){
						String[] ids=pSupervisor.split(";");
						for(int i=0;i<ids.length;i++){
                               if(emplyoeesMap.containsKey(ids[i])){//存在对应的员工编号
                            	   if(!names.equals("")){
                            		   names +=";"+emplyoeesMap.get(ids[i]).getName();
                            		   eIds += ";" +emplyoeesMap.get(ids[i]).getId();
                            	   }else{
                            		   names =emplyoeesMap.get(ids[i]).getName();
                            		   eIds =  emplyoeesMap.get(ids[i]).getId();
                            	   }
                               }
						}
					}
					applyDetail.put("supervisor",names);
					applyDetail.put("supervisorid",eIds);
					applyDetail.put("remark",pMark);
					
					data.add(applyDetail);
					index++;
				}
			}catch (Exception e) {
				return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}	
		return OperResult.onlyCreateResult(OperResult.Success, data.toString());
	}
	
	public JSONObject queryActivePlanWarnReportList(HttpServletRequest request) {
		// TODO Auto-generated method stub
		DataTable oTable = TableHelper.CreateTable(request);

		List<DataRow> rowList=new ArrayList<DataRow>();
		int total=queryActivePlanWarnReportListInner(request,rowList);

		for (DataRow iter : rowList ) {	

			oTable.addRow(iter);
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public Integer queryActivePlanWarnReportListInner(HttpServletRequest request,List<DataRow> rowJsonArr) {
	 
		List<String> oFitlerList = new ArrayList<String>();
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex  = TableHelper.parseStartIndex(request );
		oFitlerList.add(" Q.class= TrainPlan");
		oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));

		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("plans") != null && !request.getParameter("plans").toString().isEmpty()) {
			JSONArray e_Arrays=JSONArray.parseArray(request.getParameter("plans"));
			String eids="";
			if(e_Arrays.size()>0) {
				for (Object object : e_Arrays) {
					if(eids.isEmpty()) {
						eids+="\'" + object.toString() + "\'";//" employee.id=\'"+userId+"\'";
					}else {
						eids+=",\'" + object.toString() + "\'";
					}	
				}
				oFitlerList.add(" Q.id in(" + eids +")" );
			}
		}
		

		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {			
			String start= request.getParameter("startTime");
			if(start!=null&&start.length()>2) {
				try {
					Timestamp	startStamp=CommonHelper.PaserToTimestammp(start, "yyyy-MM");
 					oFitlerList.add(" Q.start >= \'" + startStamp +"\'" );
				} catch (ParseException e) {	
					e.printStackTrace();
				}
				
			}
			
		}
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {			
			String end= request.getParameter("endTime");
			if(end!=null&&end.length()>2) {
				try {
					Timestamp endStamp=null;
					//转化为日期的当月的最后一天
					Calendar calendar=CommonHelper.PaserToCalendar(end,"yyyy-MM");
					calendar.set(Calendar.DAY_OF_MONTH,1);//设置本月第一天
					calendar.set(Calendar.HOUR_OF_DAY, 0);
					calendar.set(Calendar.MINUTE, 0);
					calendar.set(Calendar.SECOND, 0);
					calendar.set(Calendar.MILLISECOND, 0);
					calendar.add(Calendar.MONTH, 1);//月份加一
			 		endStamp= new Timestamp(calendar.getTime().getTime());//下个月的第一天零点的时间
										
  					oFitlerList.add(" Q.end < \'" + endStamp +"\'" );
				} catch (ParseException e) {	
					e.printStackTrace();
				}
				
			}
			
		}
		String    stateFilter=request.getParameter("state");
		String    overFilter=request.getParameter("overstate");
	
		boolean isStateFilter=stateFilter != null && !stateFilter.toString().isEmpty()&&!stateFilter.equals("-1");
		boolean isoverStateFilter=overFilter != null && !overFilter.toString().isEmpty()&&!overFilter.equals("-1");
		
		String order = "";
		
		//所属计划
		if (request.getParameter("sidx").toString().equals("project")) {
			order = " order by Q.parent.name " + request.getParameter("sord").toString();
		}		


		//计划类型
		if (request.getParameter("sidx").toString().equals("trainCategory")) {
			order = " order by Q.projectType " + request.getParameter("sord").toString();
		}	

		//计划分类
		if (request.getParameter("sidx").toString().equals("classification")) {
			order = " order by Q.classification.name " + request.getParameter("sord").toString();
		}	

		
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by Q.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("start")) {
			order = " order by Q.start " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("end")) {
			order = " order by Q.end " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("trainflock")) {
			order = " order by Q.trainFlock " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("traintype")) {
			order = " order by Q.traintype " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("evaluation")) {
			order = " order by Q.evaluation " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("lessonPre")) {
			order = " order by Q.lessonPre " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("studentnumber")) {
			order = " order by Q.number " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("hours")) {
			order = " order by Q.hours " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("interOrExterTrain")) {
			order = " order by Q.interOrExterTrain " + request.getParameter("sord").toString();
		}

		if (request.getParameter("sidx").toString().equals("cost")) {
			order = " order by Q.cost " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("address")) {
			order = " order by Q.address " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("organizer")) {
			order = " order by Q.organizer " + request.getParameter("sord").toString();
		}
		
		//目标
		if (request.getParameter("sidx").toString().equals("goal")) {
			order = " order by Q.newTrainGoal " + request.getParameter("sord").toString();
		}
		
		//上级编码
		if (request.getParameter("sidx").toString().equals("parentCode")) {
			order = " order by Q.parentCode " + request.getParameter("sord").toString();
		}	

		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by Q.table.initTime " + request.getParameter("sord").toString();
		}	
		
		if(request.getParameter("auth") != null &&  !request.getParameter("auth").toString().isEmpty()) {
			Set<String> employeeIDSet = new HashSet<String>();
			Set<String> depIDSet = new HashSet<String>();
			Boolean isAll =  this.trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth") ,
				  employeeIDSet,
				  depIDSet 
				   ); 
			
			if(!isAll)
			{
				 List<String> fitlerOrLister = new ArrayList<String>();
					
				 String strdepID = "";
				for(String iter : depIDSet)
				{
					if(iter.equals(Authority.company))
					{
						fitlerOrLister.add("(Q.parent.depType=\'0\'  )");
					}
					else
					{
						if(strdepID.isEmpty())
						{
							strdepID = "\'" + iter + "\'";
						}
						else
						{
							strdepID += ",\'" + iter + "\'";
						}
					}
				}
				
				if(!strdepID.isEmpty())
				{
					fitlerOrLister.add("  Q.parent.belongDep.id in (" + strdepID +")") ;
				}
				
				
				  oFitlerList.add(TableHelper.buildOrfilter(fitlerOrLister));
				  
			}
			
		}
		
		
		if(request.getParameter("filters") != null &&!request.getParameter("filters").isEmpty() )
		{
			JSONObject filter = JSONObject.parseObject(request.getParameter("filters"));
			
			List<String> cmdList = new ArrayList<String>();
			
		    JSONArray rules = 	filter.getJSONArray("rules") != null ? 	filter.getJSONArray("rules") : new JSONArray();
		    
		    for(int i=0; i<rules.size(); ++i)
		    {
		    	JSONObject rule = rules.getJSONObject(i);
		    
		    	if(rule.getString("field").equals("project"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.parent.name =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.parent.name like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("code"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.code =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.code like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("name"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.name =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.name like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("trainCategory"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.projectType =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" ( Q.projectType is null or Q.projectType !=\'" + rule.getString("data") + "\')");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("goal"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.newTrainGoal =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.newTrainGoal like \'%" + rule.getString("data") + "%\'");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("classification"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.classification.name =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.classification.name like \'%" + rule.getString("data") + "%\'");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("trainflock"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.trainFlock =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.trainFlock like \'%" + rule.getString("data") + "%\'");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("traintype"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.traintype =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.traintype like \'%" + rule.getString("data") + "%\'");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("traintype"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.traintype =\'" + rule.getString("data") + "\'");

		    		}
		    		
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" ( Q.traintype is null or Q.traintype !=\'" + rule.getString("data") + "\')");

		    		}
		    	  
		    	}
		    	
		    	if(rule.getString("field").equals("start"))
		    	{
		    		
		    		try {
						Timestamp	startStamp=CommonHelper.PaserToTimestammp( rule.getString("data") , "yyyy-MM");
						
						if(rule.getString("op").equals("eq"))
			    		{
			    			cmdList.add(" Q.start = \'" + startStamp +"\'");
			    			
			    		}
			    		if(rule.getString("op").equals("lt"))
			    		{
			    			cmdList.add(" Q.start < \'" + startStamp +"\'");
			    		}
			    		if(rule.getString("op").equals("le"))
			    		{
			    			cmdList.add(" Q.start <= \'" +startStamp +"\'");
			    		}
			    		if(rule.getString("op").equals("ge"))
			    		{
			    			cmdList.add(" Q.start > \'" + startStamp +"\'");
			    		}
			    		if(rule.getString("op").equals("gt"))
			    		{
			    			cmdList.add(" Q.start >= \'" + startStamp +"\'");
			    		}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
		    		
		    	}
		    	
		    	if(rule.getString("field").equals("end"))
		    	{
		    		
		    		//转化为日期的当月的最后一天
					Calendar calendar;
					try {
						calendar = CommonHelper.PaserToCalendar(rule.getString("data"),"yyyy-MM");

						calendar.set(Calendar.DAY_OF_MONTH,1);//设置本月第一天
						calendar.set(Calendar.HOUR_OF_DAY, 0);
						calendar.set(Calendar.MINUTE, 0);
						calendar.set(Calendar.SECOND, 0);
						calendar.set(Calendar.MILLISECOND, 0);
 

						if(rule.getString("op").equals("eq"))
						{
							cmdList.add(" Q.end = \'" +  new Timestamp(calendar.getTime().getTime())+"\'");

						}
						if(rule.getString("op").equals("lt"))
						{
							calendar.add(Calendar.MONTH, 1);
							
							cmdList.add(" Q.end < \'" + new Timestamp(calendar.getTime().getTime()) +"\'");
						}
						if(rule.getString("op").equals("le"))
						{
							calendar.add(Calendar.MONTH, 1);
							
							cmdList.add(" Q.end <  \'" + new Timestamp(calendar.getTime().getTime()) +"\'");
						}
						if(rule.getString("op").equals("ge"))
						{
							cmdList.add(" Q.end > \'" + new Timestamp(calendar.getTime().getTime()) +"\'");
						}
						if(rule.getString("op").equals("gt"))
						{
							cmdList.add(" Q.end >= \'" +new Timestamp(calendar.getTime().getTime()) +"\'");
						}
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
		    		
		    	}
		    	
		    	if(rule.getString("field").equals("organizer"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.organizer =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.organizer like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("parentCode"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.parentCode =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.parentCode like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("evaluation"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.evaluation =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" ( Q.evaluation is null or Q.evaluation !=\'" + rule.getString("data") + "\')");
		    			
		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("lessonPre"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.lessonPre =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.lessonPre like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
		    	
		  
		    	 
		    	if(rule.getString("field").equals("studentnumber"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.number =" + rule.getString("data") );
		    			
		    		}
		    	 
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" Q.number <=" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" Q.number <" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" Q.number >" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" Q.number >=" + rule.getString("data") );
		    		}
		    		
		    	}
		    	
		   	 
		    	if(rule.getString("field").equals("hours"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.hours =" + rule.getString("data") );
		    			
		    		}
		    	 
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" Q.hours <=" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" Q.hours <" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" Q.hours >" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" Q.hours >=" + rule.getString("data") );
		    		}
		    		
		    	}
		    	
		    	if(rule.getString("field").equals("interOrExterTrain"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.interOrExterTrain =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" ( Q.interOrExterTrain is null or Q.interOrExterTrain !=\'" + rule.getString("data") + "\')");
		    		}
		    	}
		    	
		    	
		    	if(rule.getString("field").equals("cost"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.cost =" + rule.getString("data") );
		    			
		    		}
		    	 
		    		if(rule.getString("op").equals("le"))
		    		{
		    			cmdList.add(" Q.cost <=" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("lt"))
		    		{
		    			cmdList.add(" Q.cost <" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("gt"))
		    		{
		    			cmdList.add(" Q.cost >" + rule.getString("data") );
		    		}
		    		if(rule.getString("op").equals("ge"))
		    		{
		    			cmdList.add(" Q.cost >=" + rule.getString("data") );
		    		}
		    		
		    	}
		    	
		    	
		    	if(rule.getString("field").equals("address"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.address =\'" + rule.getString("data") + "\'");
		    			
		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.address like \'%" + rule.getString("data") + "%\'");
		    			
		    		}
		    	}
 
		    	
		    }
		    
		    if(filter.getString("groupOp").equals("AND"))
		    {
		    
		    	for(String iter : cmdList)
		    	{
		    		oFitlerList.add(iter);
		    	}
		    }
		    if(filter.getString("groupOp").equals("OR"))
		    {
		    	oFitlerList.add(TableHelper.buildOrfilter(cmdList));
		    	 
		    }
		    
		}
		
		
		List<TrainPlan> oTrainGoalList = dao.findByHQL("from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainPlan.class);
		
		
  
		String impplans=request.getParameter("impplans");
		List<String> filterImpIdsList=new ArrayList<String>();
		
		if(impplans != null && !impplans.isEmpty()){

			JSONArray e_Arrays=JSONArray.parseArray(impplans);
 			if(e_Arrays.size()>0) {
				for (Object object : e_Arrays) {	
					filterImpIdsList.add(object.toString());
				}
 			}
		}else {
			filterImpIdsList=null;
		} 

		int total=0;
		DataTable oTable = TableHelper.CreateTable(request);
		for (int i = 0;  i < oTrainGoalList.size(); ++i) {	
			TrainPlan iter=oTrainGoalList.get(i);
			
			Set<Course> allCourseSet = iter.getAllCourseSet();
			Set<TrainClass> allClassSet= iter.getAllTrainClassSet();
			
			
			List<Course> allFilterCourseList =allCourseSet != null ? allCourseSet.stream().collect(Collectors.toList()) : new ArrayList<Course>(); 	
			List<TrainClass> allFilterClassSet = allClassSet != null ? allClassSet.stream().collect(Collectors.toList()) : new ArrayList<TrainClass>(); 	
			
			if(filterImpIdsList != null ) {

				boolean courseFind=false;
				boolean classFind=false;

				for( int j= allFilterCourseList.size() -1 ; j>0 ; j--) {

					Course course =allFilterCourseList.get(j);

					if(course.getTrainPlan() != null && filterImpIdsList.contains(course.getTrainPlan().getId())) {
						courseFind =true;
					}else {
						allFilterCourseList.remove(course);
					}
				}	 

				for( int j= allFilterClassSet.size() -1 ; j>0 ; j--) {
					TrainClass trainClass =allFilterClassSet.get(j);
					if(trainClass.getTrainPlan() != null && filterImpIdsList.contains(trainClass.getTrainPlan().getId())) {
						classFind =true;
					}else {
						allFilterClassSet.remove(trainClass);
					}
				}	 



				if( !courseFind &&  !classFind ) {//班级和课程都未绑定该计划
					continue;
				}
			}
			
			
			
			
			DataRow oRow = oTable.newRow();
			oRow.setValue("id",iter.getId());
			oRow.setValue("planid",iter.getId());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("name", iter.getName());
			oRow.setValue("traintype", iter.getTraintype());
			
			oRow.setValue("project", iter.getParent() != null ? iter.getParent().getName() : "");
			oRow.setValue("projectid", iter.getParent() != null ? iter.getParent().getId() : "");
			oRow.setValue("trainCategory", iter.getProjectType() != null ? iter.getProjectType() : "");
			oRow.setValue("classification", iter.getClassification() != null ? iter.getClassification().getName() : "");
			oRow.setValue("goal", iter.getNewTrainGoal());
			oRow.setValue("parentCode", iter.getParentCode());
			if(iter.getStart() != null)
			{
				try {
					oRow.setValue("start",  CommonHelper.formatTimestamp(   iter.getStart(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			if(iter.getEnd() != null)
			{
				try {
					oRow.setValue("end",  CommonHelper.formatTimestamp(   iter.getEnd(), "yyyy-MM"));
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}			

			//表单可能是培训计划申请单或者培训计划变更申请单			
			TableBasic table = dao.findById(iter.getTable().getId(), ApplyTrainPlanTable.class);
			if(table != null){
				oRow.setValue("postname",  ((ApplyTrainPlanTable)table).getApplyEmployee() == null ?"":((ApplyTrainPlanTable)table).getApplyEmployee().getName());
			}else{
				table = dao.findById(iter.getTable().getId(), ApplyChangePlanTable.class);
				if(table != null){
					oRow.setValue("postname",  ((ApplyChangePlanTable)table).getApplyEmployee() == null ?"":((ApplyChangePlanTable)table).getApplyEmployee().getName());
				}else{
					oRow.setValue("postname",  "");
				}
			}
			

			if(iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0/* && iter.getTableSet().size() == 0*/){//未实施
				if(isStateFilter&&stateFilter.equals("apply")) {
					continue;
				}
				oRow.setValue("mgrstate",  "0");			
			}else{//已实施
				if(isStateFilter&&stateFilter.equals("appless")) {
					continue;
				}
				oRow.setValue("mgrstate",  "1");
			}


			oRow.setValue("trainflock", iter.getTrainFlock() == null? "" : iter.getTrainFlock());

			oRow.setValue("evaluation",  iter.getEvaluation() == null || iter.getEvaluation()== -1 ? "" : iter.getEvaluation());

			oRow.setValue("organizer", iter.getOrganizer()  == null ? "" : iter.getOrganizer());

			String lname="";
			if(iter.getLecturerSet() != null){
				for(Lecturer le: iter.getLecturerSet()){
					if(lname.isEmpty()){
						lname +=le.getName();
					}else{
						lname +=";"+le.getName();
					}
				}
			}
			oRow.setValue("lecturer", lname);
			oRow.setValue("lessonPre", iter.getLessonPre()  == null ? "" : iter.getLessonPre());
			oRow.setValue("studentnumber",new BigDecimal(iter.getNumber()).toPlainString());
			oRow.setValue("hours", iter.getHours());
			oRow.setValue("interOrExterTrain", iter.getInterOrExterTrain() == null ? "" : iter.getInterOrExterTrain());
			oRow.setValue("cost", new BigDecimal(iter.getCost()).toPlainString());

			String lsuper="";
			if(iter.getSupervisorSet() != null){
				for(Employee emp: iter.getSupervisorSet()){
					if(lsuper.isEmpty()){
						lsuper +=emp.getName();
					}else{
						lsuper +=";"+emp.getName();
					}
				}
			}
			oRow.setValue("supervisor", lsuper);
			oRow.setValue("address", iter.getAddress()  == null ? "" : iter.getAddress());
			
			oRow.setValue("createTime", iter.getTable() != null  ? iter.getTable().getInitTime().toString() : "");

			
			int planNum=0;//计划个数
			int overdueNum=0;//逾期个数
			int closedNum=0;//结案个数

			long nowTime=CommonHelper.getNew().getTime();
			Timestamp endTime= iter.getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(iter.getEnd(), 1,0):null;
			boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
			
			

			for(Course course : allFilterCourseList){

				planNum++;

				//判断培训计划结束时间（第二天零点）到期时对应的课程或班级是否关闭
				if(timeOver){//计划时间已到底，课程未关闭
					overdueNum++;
				}
				
				if(course.getIsClose()){
					closedNum++;
				}

			}

			for(TrainClass trainclass : allFilterClassSet ){

				planNum++;
				//判断培训计划结束时间（第二天零点）到期时对应的课程或班级是否关闭
				if(timeOver ){//计划时间已到底，课程未关闭
					overdueNum++;
				}
				if(trainclass.getIsClose()){
					closedNum++;
				}

			}

			if(isoverStateFilter&&overFilter.equals("1") && overdueNum == 0 ) {//逾期
				continue;
			}else if(isoverStateFilter&&overFilter.equals("0") && overdueNum > 0  ){//未愈期
				continue;
			}

			oRow.setValue("ProjectNums", planNum);
			oRow.setValue("overdue",overdueNum > 0 ? "1":"0");
			oRow.setValue("overdueNums", overdueNum);
			oRow.setValue("closedNums", closedNum);

			if(iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0 /*&&  iter.getTableSet().size() == 0*/){//未实施
				oRow.setValue("mgrstate", "0");
			}else{
				oRow.setValue("mgrstate", "1");
			}	
			
			if(total >=nStartIndex && total < nStartIndex+nRowsCount){
				rowJsonArr.add(oRow);
			}
			total++;

		}
		return total;
	}
	
	public ResponseEntity<byte[]> exportTrainPlanWarnForm(HttpServletRequest request) {	

		List<DataRow> rowList=new ArrayList<DataRow>();
		queryActivePlanWarnReportListInner(request,rowList);

		List<List<Object>>list=new ArrayList<List<Object>>();
		for (DataRow iter : rowList) {	
				
			Map<String,Object>  rowObj=iter.getItemMap();
			List<Object> oRow = new ArrayList<Object>();
			
			oRow.add(rowObj.get("project")!= null ? rowObj.get("project").toString() : "");//所属计划			
			oRow.add(rowObj.get("code") != null ? rowObj.get("code").toString() : "");//培训项目编码
			oRow.add(rowObj.get("name") != null ? rowObj.get("name").toString() : "");//培训项目名称
			oRow.add(rowObj.get("trainCategory")!= null ?  CommonHelper.getTrainPlanClassificationLang(rowObj.get("trainCategory").toString()) : "");//培训项目类型
			oRow.add(rowObj.get("goal")!= null ? rowObj.get("goal").toString() : "");//培训目标
			oRow.add(rowObj.get("classification")!= null ? rowObj.get("classification").toString() : "");//培训项目分类
			oRow.add(rowObj.get("trainflock") != null ? rowObj.get("trainflock").toString() : "");//培训对象
			oRow.add(CommonHelper.getTrainPlanTypeLang(rowObj.get("traintype") != null ? rowObj.get("traintype").toString() : ""));//培训方式 
			oRow.add(rowObj.get("lecturer") != null ? rowObj.get("lecturer").toString() : "");//培训讲师 
			oRow.add(rowObj.get("start") != null ? rowObj.get("start").toString() : "");//开始时间
			oRow.add(rowObj.get("end") != null ? rowObj.get("end").toString() : "");//结束时间
			oRow.add(rowObj.get("organizer") != null ? rowObj.get("organizer").toString() : "");//责任部门 
			oRow.add(rowObj.get("supervisor") != null ? rowObj.get("supervisor").toString() : "");//培训项目负责人 
			oRow.add(rowObj.get("postname") != null ? rowObj.get("postname").toString() : "");//提交人
			oRow.add(rowObj.get("ProjectNums") != null ? rowObj.get("ProjectNums").toString() : "");//项目个数
			oRow.add(rowObj.get("overdue") != null ? rowObj.get("overdue").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"": "");//是否逾期 
			oRow.add(rowObj.get("overdueNums") != null ? rowObj.get("overdueNums").toString() : "");//逾期个数 
			oRow.add(rowObj.get("closedNums") != null ? rowObj.get("closedNums").toString() : "");//结案个数 
			oRow.add(rowObj.get("mgrstate") != null ? rowObj.get("mgrstate").toString().equals("0")?""+LangHelper.getMessage("auto_1722")+"":""+LangHelper.getMessage("auto_1724")+"" : "");//实施状态 
			oRow.add(rowObj.get("parentCode") != null ? rowObj.get("parentCode").toString() : "");//上级编码 
			oRow.add(rowObj.get("evaluation") != null ? rowObj.get("evaluation").toString() : "");//效果评估 
			oRow.add(rowObj.get("lessonPre") != null ? rowObj.get("lessonPre").toString() : "");//教案准备
			oRow.add(rowObj.get("studentnumber") != null ? rowObj.get("studentnumber").toString() : "");//培训人数
			oRow.add(rowObj.get("hours") != null ? rowObj.get("hours").toString() : "");//时数(时)
			oRow.add(CommonHelper.getTrainPlanInterOrExterLang(rowObj.get("interOrExterTrain") != null ? rowObj.get("interOrExterTrain").toString() : ""));//内/外训
			oRow.add(rowObj.get("cost") != null ? rowObj.get("cost").toString() : "");//培训费用(元)
			oRow.add(rowObj.get("address") != null ? rowObj.get("address").toString() : "");//培训场地
			oRow.add(rowObj.get("createTime") != null ? rowObj.get("createTime").toString() : "");//创建时间

			list.add(oRow);
		}			 


		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_plan_warn_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "train_plan.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryActivePlanWarnReportByID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;


		nRowsCount = TableHelper.parseRows(request);
		nStartIndex = TableHelper.parseStartIndex(request );

		TrainPlan oTrainGoal = dao.findByHQL("from TrainPlan as Q where Q.class= TrainPlan and  Q.id='"+request.getParameter("id")+"'"  ,TrainPlan.class).get(0);

		int total=0;
		DataRow oRow = oTable.newRow();
		oRow.setValue("id",oTrainGoal.getId());
		oRow.setValue("trainPlanActiveId","---");

		long nowTime=CommonHelper.getNew().getTime();
		Timestamp endTime= oTrainGoal.getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(oTrainGoal.getEnd(), 1,0):null;
		boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达

		
		String impplans=request.getParameter("impplans");
		List<String> filterImpIdsList=new ArrayList<String>();
		
		if(impplans != null && !impplans.isEmpty()){

			JSONArray e_Arrays=JSONArray.parseArray(impplans);
 			if(e_Arrays.size()>0) {
				for (Object object : e_Arrays) {	
					filterImpIdsList.add(object.toString());
				}
 			}
		}else {
			filterImpIdsList=null;
		}
		
		Set<Course> allCourseSet = oTrainGoal.getAllCourseSet();
		Set<TrainClass> allClassSet= oTrainGoal.getAllTrainClassSet();
		
		
		List<Course> allFilterCourseList =allCourseSet != null ? allCourseSet.stream().collect(Collectors.toList()) : new ArrayList<Course>(); 	
		List<TrainClass> allFilterClassSet = allClassSet != null ? allClassSet.stream().collect(Collectors.toList()) : new ArrayList<TrainClass>(); 	
		
		if(filterImpIdsList != null ) {

			boolean courseFind=false;
			boolean classFind=false;

			for( int j= allFilterCourseList.size() -1 ; j>0 ; j--) {

				Course course =allFilterCourseList.get(j);

				if(course.getTrainPlan() != null && filterImpIdsList.contains(course.getTrainPlan().getId())) {
					courseFind =true;
				}else {
					allFilterCourseList.remove(course);
				}
			}	 

			for( int j= allFilterClassSet.size() -1 ; j>0 ; j--) {
				TrainClass trainClass =allFilterClassSet.get(j);
				if(trainClass.getTrainPlan() != null && filterImpIdsList.contains(trainClass.getTrainPlan().getId())) {
					classFind =true;
				}else {
					allFilterClassSet.remove(trainClass);
				}
			}	 



			if( !courseFind &&  !classFind ) {//班级和课程都未绑定该计划
				return TableHelper.createJsonFromTable(request, oTable, total);
			}
		}
		
		

		for(Course course : allFilterCourseList){

			if(total >= nStartIndex && total< nStartIndex+nRowsCount ){

				DataRow oR=	oTable.newRow();
				oR.copyFrom(oRow);
				oRow.setValue("id",UUID.randomUUID().toString());//解决多行id相同的问题
				oR.setValue("ccname",  course.getName());
				oR.setValue("ccid",  course.getId());
				oR.setValue("cctype", "0");//课程
				oR.setValue("stuno", course.getEmpCount(dao));//学员人数
				oR.setValue("state", course.getStateText());
				oR.setValue("isclose", course.getIsClose() ? "1" : "0");

				//判断培训计划结束时间（第二天零点）到期时对应的课程或班级是否关闭
				if(timeOver /*&& !course.getIsClose()*/){//计划时间已到底，课程未关闭
					oR.setValue("isoverTime", "1");
				}else{
					oR.setValue("isoverTime", "0");
				}

				//课程可能关联培训申请表
				ApplyTrainPlanActiveTable applyTable=(ApplyTrainPlanActiveTable) course.getTrainPlanActiveTable();
				if(applyTable !=null){
					oR.setValue("trainPlanActiveId",applyTable.getId());//表单编码 						
				}
				
				//培训计划
				oR.setValue("planName",  course.getTrainPlan() != null ? course.getTrainPlan().getPlanTypeText()+":"+course.getTrainPlan().getName() : "");

				oTable.addRow(oR);
			}
			total++;
		}

		for(TrainClass trainclass : allFilterClassSet){

			if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				DataRow oR=	oTable.newRow();
				oR.copyFrom(oRow);
				oRow.setValue("id",UUID.randomUUID().toString());//解决多行id相同的问题
				oR.setValue("ccname",  trainclass.getName());
				oR.setValue("ccid",  trainclass.getId());
				oR.setValue("cctype", "1");//班级
				oR.setValue("stuno", trainclass.getEmpCount(dao));//学员人数
				oR.setValue("state", trainclass.getStateText());
				oR.setValue("isclose", trainclass.getIsClose() ? "1" : "0");
				
				//课程可能关联培训申请表
				ApplyTrainPlanActiveTable applyTable=(ApplyTrainPlanActiveTable) trainclass.getTrainPlanActiveTable();
				if(applyTable !=null){
					oR.setValue("trainPlanActiveId",applyTable.getId());//表单编码 						
				}
				
				//培训计划
				oR.setValue("planName",  trainclass.getTrainPlan() != null ? trainclass.getTrainPlan().getPlanTypeText()+":"+trainclass.getTrainPlan().getName() : "");

				//判断培训计划结束时间（第二天零点）到期时对应的课程或班级是否关闭
				if(timeOver /*&& !trainclass.getIsClose()*/){//计划时间已到底，课程未关闭
					oR.setValue("isoverTime", "1");
				}else{
					oR.setValue("isoverTime", "0");
				}
				oTable.addRow(oR);
			}
			total++;
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	//查询培训计划申请对应的培训计划
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryTrainPlanListInTable(HttpServletRequest request)    {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		List<TableBasic> oTrianPlanTableList = new ArrayList<TableBasic>();
		nTotalCount=queryTrainPlanListInTableInner(request,oTrianPlanTableList);
		
		
		JSONObject exportTableParames=request.getParameter("exportTableParames") != null ? 
				JSON.parseObject(request.getParameter("exportTableParames")) : new JSONObject();
		List<TableBasic> filterOTableList = new ArrayList<TableBasic>();
		
		//是否有子节点的过滤条件
		boolean  hasSubFilter=request.getParameter("hasSubFilter") != null && request.getParameter("hasSubFilter").equals("true") ? true :false;

		if(hasSubFilter){
			//过滤培训计划下的培训项目表
			for (TableBasic  tb :oTrianPlanTableList) {
				//培训项目表
				ApplyTrainPlanTable table = (ApplyTrainPlanTable)tb;

				Map<String, Object> planRequestMap=new HashMap<>();
				planRequestMap.put("projectid",  table != null && table.getProjectPlan() != null ? table.getProjectPlan().getId() : "");
				JSONObject planObject=JSON.parseObject((String) exportTableParames.get("plan"));
				planRequestMap.put("querycolumn",  planObject.get("querycolumn"));
				planRequestMap.put("idcolumn",  planObject.get("idcolumn"));

				List<DataRow> dataRow= new ArrayList<DataRow>();
				int total=queryActivePlanReportListInner(new ParameterRequestWrapper(request, planRequestMap),dataRow);
				if(total>0){
					filterOTableList.add(tb);
				}

			}
		}else{
			filterOTableList=oTrianPlanTableList.stream().collect(Collectors.toList());
		}
		
		
		for (int i = 0; i < filterOTableList.size(); ++i) {
			DataRow oRow = oTable.newRow(); 
			oTable.addRow(oRow);
			oRow.setValue("id", filterOTableList.get(i).getId() ); 
			oRow.setValue("statecode", filterOTableList.get(i).getState().value);
			oRow.setValue("state", filterOTableList.get(i).getStateText());
			Employee employee = dao.findById(filterOTableList.get(i).getCreateTableEmployeeID() , Employee.class);
			oRow.setValue("name", employee.getName());
			oRow.setValue("departmentname", (employee.getDepartment() == null) ? "" : employee.getDepartment().getName());//添加管理员账号创建表单时部门为空判断
			oRow.setValue("inittime",   filterOTableList.get(i).getInitTime().toString() );
			ApplyTrainPlanTable table = (ApplyTrainPlanTable)filterOTableList.get(i);
			oRow.setValue("trainPlanName",  table != null && table.getProjectPlan() != null ? table.getProjectPlan().getName() : "");
			oRow.setValue("trainPlanId",   table != null  && table.getProjectPlan() != null  ? table.getProjectPlan().getId() : "");
			
			oRow.setValue("depType", table != null && table.getProjectPlan() != null ? table.getProjectPlan().getDepType() : "" ); 
			oRow.setValue("department", table != null && table.getProjectPlan() != null &&  table.getProjectPlan().getBelongDep() != null ? table.getProjectPlan().getBelongDep().getName() : "---" ); 
			oRow.setValue("remark", table != null ? table.getRemark() : "" ); 
			
			//总项目数
			int planNums=table != null && table.getProjectPlan() != null ? table.getProjectPlan().getChildrenList().size() : 0;
			//逾期项目数
			int overDuePlans=0;
			//实施课程/班级数（课程、班级）
			int planItems=0;
			//结案课程/班级数
			int closedPlansItem=0;
			//总计划人数
			int planStuNums=0;
			//总学习人数
			int currentStuNums=0;
			
			long nowTime=CommonHelper.getNew().getTime();
			
			if( table != null && table.getProjectPlan() != null ){
				for(TrainPlan plan : table.getProjectPlan().getChildrenList()){
					if(plan != null){

						planStuNums += plan.getNumber() ;
						
						boolean currentItemsClosed= true;//当前项目是否结案
						
						for(Course course : plan.getAllCourseSet()){

							planItems++;
//							currentStuNums += course.getEmpCount(dao);
							
							if(course.getIsClose()){
								closedPlansItem++;
							}else{
								currentItemsClosed=false;
							}

						}

						for(TrainClass trainclass : plan.getAllTrainClassSet()){

							planItems++;
//							currentStuNums += trainclass.getEmpCount(dao);
							if(trainclass.getIsClose()){
								closedPlansItem++;
							}else{
								currentItemsClosed=false;
							}

						}
						
						Timestamp endTime= plan.getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(plan.getEnd(), 1,0):null;
						boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
						if(timeOver && !currentItemsClosed){//计划时间已到期，项目中存在未结案的课程或班级
							overDuePlans++;
						}

						
					}

				}
			}
			
			
			oRow.setValue("planNums", planNums );//总培训项目数 			
			oRow.setValue("overDuePlanNums",overDuePlans); //逾期培训项目数
			oRow.setValue("planItems",planItems); //实施课程/班级数
			oRow.setValue("closedPlanItems",closedPlansItem); //结案课程/班级数
			oRow.setValue("planStuNums", planStuNums); //总计划人数
			oRow.setValue("currentStuNums",currentStuNums ); //总学习人数

			filterOTableList.get(i).setRowDataForList(oRow, request);
		}

		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);

	}
	
	/*
	 * 将部门JSON数据，转化为带有层次机构的行数据
	 * emptyCellNum:空单元格的个数
	 * rowArrList：记录行数据的集合
	 * depObject：部门json对象
	 * 
	 * */
	public void getDepartmentListFromJson(int  emptyCellNum,List<List<Object>> rowArrList,JSONObject depObject){
		
		List<Object> rowList=new ArrayList<Object>();
		JSONObject attr = depObject.getJSONObject("attr");
		
		for(int i=0;i<emptyCellNum;i++) {
			rowList.add("");
		}
		
		
		rowList.add(attr.get("code"));
		rowList.add(attr.get("dname"));
		rowArrList.add(rowList);
		
		JSONArray children = depObject.getJSONArray("children");
		
		if(children != null) {
			
			for(int j=0;j<children.size();j++) {
				getDepartmentListFromJson(emptyCellNum+2,rowArrList,children.getJSONObject(j));
			}
		}
		
		
	}
	
	
	
	public ResponseEntity<byte[]> downloadImpleApplyDetailModule(HttpServletRequest request) throws IOException {
		ServletContext servletContext = request.getServletContext();
		String realPath = servletContext.getRealPath("/trainWeb/template/implement_plan_apply_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置

		Map<Integer,List<List<Object>>> dataSourceMap= new HashMap<Integer, List<List<Object>>>();//保存记录的数据
		
		List<List<Object>> rowArrList= new ArrayList<List<Object>>();
 
		String hqlStr="from Department as D where  D.class=Department and  D.parent is null";
				
		JSONObject depObject = dao.findByHQL(hqlStr, Department.class).get(0).getTreeJson();
	 
		getDepartmentListFromJson(0,rowArrList,depObject);	
		
		dataSourceMap.put(1, rowArrList);
		
		List<List<Object>> rowEmpArrList= new ArrayList<List<Object>>();
			
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("E.class = Employee");
		oFitlerList.add("E.nState= 0");	
		oFitlerList.add("E.department is not null");
		String order = "";
		order = " order by E.code asc";
		
		List<Employee> oEmployeeList = dao.findByHQL(
				"from Employee as E " + TableHelper.buildfilter(oFitlerList, true) + order,Employee.class);
		
		for(Employee emp : oEmployeeList) {
			List<Object> rowList=new ArrayList<Object>();
			
			List<Department> depList= emp.getDepartment().getParents();
			
			String depStr="";
			for(int i=depList.size() -1; i>=0;i--) {
				
				String depDesc = depList.get(i).getCode()+":"+depList.get(i).getName();
				if(depStr.isEmpty()) {
					depStr =depDesc;
				}else {
					depStr +="/"+depDesc;
				}
			}
			
			
			rowList.add(depStr);
			rowList.add(emp.getName());
			rowList.add(emp.getCode());
			rowList.add(emp.getnSex().equals(EmployeeSex.MAN)  ? LangHelper.getMessage("1000_man") : LangHelper.getMessage("1000_woman"));
			rowEmpArrList.add(rowList);
		}
		 
 		
		dataSourceMap.put(2, rowEmpArrList);

		String exfilePath =GlobalInfo.getUploadPath();//获取文件的导出目录
		String exfileSuffix = ".xlsx";

		// 重新设置文件名为 UUID，以确保唯一
		String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
		
		File destFile =new File(exfilePath,exfileName);
				
		String destPath=destFile.getAbsolutePath();

		ExportExcelUtil.readImpTempleAddData(realPath, dataSourceMap,destPath);
		
		//读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();    
		 
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment","implement_plan_apply_model.xlsx");    
		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(destFile), headers, HttpStatus.CREATED);
		
		//5:删除文件
		try{
			destFile.delete();
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
		
		return response;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject importImplePlanApplyDetail(MultipartFile fromFile, HttpServletRequest request) {
		JSONArray data=new JSONArray();
		try {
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
			// 写入文件
			fromFile.transferTo(file);
			//读取Excel文件
			FileInputStream inputStream = new FileInputStream(file);
			List<List<Object>> list;
			list = ImportExcelUtil.getBankListByExcel(0,inputStream,fileName);

			if(list.size() == 0){
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1449")+"");
			}	
			File destFile =new File(filePath, fileName);
			destFile.delete();

			//提前获取人员Map
			Map<String,Employee> emplyoeesMap=new HashMap<String, Employee>();
			//人员名称、编码的集合
			Map<String,List<String>> empNameCodeMap=new HashMap<String, List<String>>();
			
			List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee  ",Employee.class);
			for(Employee emp : oEmployeetList){
				emplyoeesMap.put(emp.getCode(), emp);
				
				if(empNameCodeMap.containsKey(emp.getName())) {
					empNameCodeMap.get(emp.getName()).add(emp.getCode());
				}else {
					List<String> codeList=new ArrayList<String>();
					codeList.add(emp.getCode());
					empNameCodeMap.put(emp.getName(), codeList);
				}
				
			}
			

			//提前获取部门Map
			Map<String,Department> departmentMap=new HashMap<String, Department>();
			List<Department> oDepartmentList = dao.findByHQL("from Department as D where D.class= Department ",Department.class);
			for(Department dep : oDepartmentList){
				departmentMap.put(dep.getCode(), dep);
			}

			List<TableBasic> tableList=dao.findByHQL("from ApplyTrainPlanTable as TB where TB.state= 2 and  TB.projectPlan != null ", TableBasic.class);
			//查询计划Map<name,TrainPlan>
			Map<String,TrainPlan> projectPlanMap=new HashMap<String, TrainPlan>();
			
			//获得计划项目Map<String,Map<String,TrainPlan>>
			Map<String,Map<String,TrainPlan>> childrenTrainPlanMap=new HashMap<String, Map<String,TrainPlan>>();
			
			if(tableList != null){
				for(TableBasic table : tableList){
					TrainPlan project=((ApplyTrainPlanTable)table).getProjectPlan();
					projectPlanMap.put(project.getName(), project);
					
					for(TrainPlan plan : project.getChildrenList()){
						
						if(childrenTrainPlanMap.get(project.getName()) == null){
							childrenTrainPlanMap.put(project.getName(), new HashMap<String,TrainPlan>());
						}		
						
						childrenTrainPlanMap.get(project.getName()).put(plan.getCode(), plan);
					}			
				}	
			}
			
			Map<Integer,List<Employee>> rowImplementerMap=new HashMap<Integer,List<Employee>>();//每行对应的实施人集合
			Map<Integer,List<Employee>> rowTraineeMap=new HashMap<Integer,List<Employee>>();//每行对应的受训人集合
			Map<Integer,List<Department>> rowDepartmentMap=new HashMap<Integer,List<Department>>();//每行对应的受训部门集合
			
			
			//检查导入数据（必填项是否填写，计划是否存在，计划项目是否存在），
			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			for (int i=0; i<list.size() ; i++) {
				rowErrorMsg="";
				List<Object> li= list.get(i);
				String pProject=li.size() >0 ? li.get(0).toString().trim(): "";//计划
				String pPlan=li.size() >1 ? li.get(1).toString().trim(): "";//计划项目			 
				String psubPlan=li.size() >2 ? li.get(2).toString().trim(): "";//计划项目			 

				if(pProject.isEmpty()){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0119")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}else{
					if(! projectPlanMap.containsKey(pProject)){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0119")+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}
				}
				
				if(pPlan.isEmpty()){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0118")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}else{
					if( projectPlanMap.containsKey(pProject) ){

						Map<String,TrainPlan> map = childrenTrainPlanMap.get(pProject);
						boolean exist=false;
						
						if(map.containsKey(pPlan)){
							exist=true;
						}

						if(!exist){
							rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0118")+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
						}

					}
				}
				if(psubPlan.isEmpty()){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0120")+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				
				Set<String> implementeRecords=new HashSet<String>();//记录填写的实施人的集合
				
				String pImplementers=li.size() >3 ? li.get(3).toString().trim(): ""; //实施人
				
				if(!pImplementers.isEmpty()){
					String[] iEmpArr= pImplementers.split("##");
					
					List<Employee> implementList=new ArrayList<Employee>();					
					for(String emp : iEmpArr){
						emp=emp.trim();
						if(implementeRecords.contains(emp)) //判断人员是否存在，减少重复的提示
						{
							continue;
						}else {
							implementeRecords.add(emp);
						}
						
						emp=emp.replaceAll(":", "###").replaceAll("：","###");
						String[] empInfArr=emp.split("###");
						String empName=empInfArr[0].trim();//人员名称
						String empCode=empInfArr.length >1 ?empInfArr[1].trim() : "";//人员编码
						
						
						
						if(!empNameCodeMap.containsKey(empName)) {//人名不存在
							rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0121")+"("+empName+")"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
						}else {
							if(empNameCodeMap.get(empName).size() > 1) {//有重名
								if(empCode.isEmpty()) {//有重名，但未填写编码
									rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0121")+"("+empName+")"+
											LangHelper.getMessage("z_0288")+empNameCodeMap.get(empName).toString()+";&nbsp;&nbsp;";
								}else if(!empNameCodeMap.get(empName).contains(empCode)){//判断编码是否正确
									rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0121")+"("+empName+")"+
											LangHelper.getMessage("z_0289")+empNameCodeMap.get(empName).toString()+";&nbsp;&nbsp;";
								}else {//编码和人名对应
									implementList.add(emplyoeesMap.get(empCode));
								}
							}else {//无重名
								implementList.add(emplyoeesMap.get(empNameCodeMap.get(empName).get(0)));
							}
							
						}		
						
					}
					rowImplementerMap.put(i, implementList);	
				}
				
				String pTrainees=li.size() >4 ? li.get(4).toString().trim(): "";	//受训人

				if(!pTrainees.isEmpty()){
					String[] iEmpArr= pTrainees.split("##");
					
					List<Employee> traineeList=new ArrayList<Employee>();
					
					Set<String> traineeRecords=new HashSet<String>();//记录填写的受训人的集合

					for(String emp : iEmpArr){
						emp=emp.trim();
						if(traineeRecords.contains(emp)) //判断人员是否存在，减少重复的提示
						{
							continue;
						}else {
							traineeRecords.add(emp);
						}
						
						
						emp=emp.replaceAll(":", "###").replaceAll("：","###");
						String[] empInfArr=emp.split("###");
						String empName=empInfArr[0].trim();//人员名称
						String empCode=empInfArr.length >1 ?empInfArr[1].trim() : "";//人员编码
						
						
						
						if(!empNameCodeMap.containsKey(empName)) {//人名不存在
							rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0122")+"("+empName+")"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
						}else {
							if(empNameCodeMap.get(empName).size() > 1) {//有重名
								if(empCode.isEmpty()) {//有重名，但未太填写编码
									rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0122")+"("+empName+")"+
											LangHelper.getMessage("z_0288")+empNameCodeMap.get(empName).toString()+";&nbsp;&nbsp;";
								}else if(!empNameCodeMap.get(empName).contains(empCode)){//判断编码是否正确
									rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("z_0122")+"("+empName+")"+
											LangHelper.getMessage("z_0289")+empNameCodeMap.get(empName).toString()+";&nbsp;&nbsp;";
								}else {//编码和人名对应
									traineeList.add(emplyoeesMap.get(empCode));
								}
							}else {//无重名
								traineeList.add(emplyoeesMap.get(empNameCodeMap.get(empName).get(0)));
							}
							
						}		
						
					}
					rowTraineeMap.put(i, traineeList);
					
				}
				
				String pTraineesDep=li.size() >5 ? li.get(5).toString().trim(): "";	//受训部门
				Set<String> depRecords=new HashSet<String>();//记录填写的部门的集合

				if(!pTraineesDep.isEmpty()){
					
					List<Department> depList=new ArrayList<Department>();
					String[] iDepArr= pTraineesDep.split("##");
					for(String did : iDepArr){
	
						did=did.trim();
						if(depRecords.contains(did)) //判断人员是否存在，减少重复的提示
						{
							continue;
						}else {
							depRecords.add(did);
						}
						
						if(!did.isEmpty()){
							if( !departmentMap.containsKey(did)){
								rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1460")+"("+did+")"+
										LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";							 
								
							}else {
								depList.add(departmentMap.get(did));	
							}
						}
						
					}
					rowDepartmentMap.put(i, depList);

				}
				
				
				if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
					errorMsg+="<p>"+rowErrorMsg+"</p>";
				}			
			}

			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}

			int countTotoal=7;
			//数据构造数组
			int index=0;
			for (List<Object> li : list) {

				if(li.size() <countTotoal){//需要填充数据
					for(int j=li.size();j<countTotoal;j++){
						li.add("");
					}
				}

				String pProject=li.size() >0 ? li.get(0).toString().trim(): "";//计划
				String pPlan=li.size() >1 ? li.get(1).toString().trim(): "";//计划项目	
				String pItem=li.size() >2 ? li.get(2).toString().trim(): "";//子项目
				String pImplementers=li.size() >3 ? li.get(3).toString().trim(): ""; //实施人
				String pTrainees=li.size() >4 ? li.get(4).toString().trim(): "";	//受训人
				String pTraineesDep=li.size() >5 ? li.get(5).toString().trim(): "";	//受训部门
				String pSchedule=li.size() >6 ? li.get(6).toString().trim(): "";	//调度
				String pRemark=li.size() >7 ? li.get(7).toString().trim(): "";//备注

				JSONObject applyDetail=new JSONObject();
				applyDetail.put("id",UUID.randomUUID().toString());
				
				TrainPlan project = projectPlanMap.get(pProject);
				TrainPlan plan = childrenTrainPlanMap.get(pProject).get(pPlan);
				 
				applyDetail.put("project",project.getName());
				applyDetail.put("projectid", project.getId());
				
				applyDetail.put("plan",plan.getName());
				applyDetail.put("planid", plan.getId());
 
				applyDetail.put("item", pItem);
				
				String inames="";
				String ieIds="";
				if(!pImplementers.isEmpty()){

					List<Employee>  empList=rowImplementerMap.get(index);

					if(empList != null) {
						for(Employee emp : empList){

							if(!inames.equals("")){
								inames +=";"+emp.getName();
								ieIds += ";" +emp.getId();
							}else{
								inames =emp.getName();
								ieIds =  emp.getId();
							}

						}

					}	

				}
				applyDetail.put("implementer", inames);
				applyDetail.put("implementerids", ieIds);
				
				String tnames="";
				String teIds="";
				if(!pTrainees.isEmpty()){

					List<Employee>  empList=rowTraineeMap.get(index);

					if(empList != null) {
						for(Employee emp : empList){

							if(!tnames.equals("")){
								tnames +=";"+emp.getName();
								teIds += ";" +emp.getId();
							}else{
								tnames =emp.getName();
								teIds =  emp.getId();
							}

						}

					}	
				}
				applyDetail.put("trainee", tnames);
				applyDetail.put("traineeids", teIds);
				
				String tDnames="";
				String tDIds="";
				if(!pTraineesDep.isEmpty()){
					
					List<Department>  depList=rowDepartmentMap.get(index);
					if(depList != null) {
						for( Department dep : depList){
							if(!tDnames.equals("")){
								tDnames +=";"+dep.getName();
								tDIds += ";" +dep.getId();
							}else{
								tDnames =dep.getName();
								tDIds = dep.getId();
							}
						}
					}
				}
				applyDetail.put("traineedep", tDnames);
				applyDetail.put("traineedepids", tDIds);
				
				
				if(CronExpression.isValidExpression(pSchedule)){
					applyDetail.put("schedule", pSchedule);
				}else{
					applyDetail.put("schedule", "");
				}
				
				applyDetail.put("remark", pRemark);
 
 
				data.add(applyDetail);
				index++;
			}
		}catch (Exception e) {
			return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}	
		return OperResult.onlyCreateResult(OperResult.Success, data.toString());
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryActiveImplementPlanList(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		List<ImplementPlan> oTrainGoalList= new ArrayList<ImplementPlan>();
		nTotalCount=queryActiveImplementPlanListInner(request,oTrainGoalList);


		for (int i = 0;  i <oTrainGoalList.size(); ++i) {
			ImplementPlan iter=oTrainGoalList.get(i);

			DataRow oRow = oTable.newRow();

			oRow.setValue("id",iter.getId());
			oRow.setValue("project",iter.getProjectPlan().getName());
			oRow.setValue("projectid",iter.getProjectPlan().getId());
			oRow.setValue("plan",iter.getPlan().getName());
			oRow.setValue("planid",iter.getPlan().getId());
			oRow.setValue("item",iter.getName());
			oRow.setValue("name",iter.getName());
			oRow.setValue("planCode",iter.getPlan().getCode());
			
			oRow.setValue("mgrstate",iter.getAllCourseSet().size() == 0 && iter.getAllTrainClassSet().size() == 0 ? "0" : "1");
			
			String iName="";
			String ids="";
			Set<Employee> iempSet=iter.getImplementersSet();
			if( iempSet != null){
				for(Employee lec:iempSet){
					
					if(iName.isEmpty()){
						iName = lec.getName();
						ids = lec.getId();
					}else{
						iName += ","+lec.getName();
						ids += ";"+lec.getId();
					}
				}		
			}
			oRow.setValue("implementer",iName);
			oRow.setValue("implementerids",ids);
			
			String tName="";
			String tids="";
			Set<Employee> tempSet=iter.getTraineesSet();
			if( tempSet != null){
				for(Employee lec:tempSet){
					
					if(tName.isEmpty()){
						tName = lec.getName();
						tids = lec.getId();
					}else{
						tName += ","+lec.getName();
						tids += ";"+lec.getId();
					}
				}		
			}
			oRow.setValue("trainee",tName);
			oRow.setValue("traineeids",tids);
			
			String tDepName="";
			String tDepIds="";
			Set<Department> tempDepSet=iter.getTraineesDepSet();
			if( tempDepSet != null){
				for(Department lec:tempDepSet){
					
					if(tDepName.isEmpty()){
						tDepName = lec.getName();
						tDepIds = lec.getId();
					}else{
						tDepName += ","+lec.getName();
						tDepIds += ";"+lec.getId();
					}
				}		
			}
			oRow.setValue("traineedep",tDepName);
			oRow.setValue("traineedepids",tDepIds);
			
			oRow.setValue("schedule",iter.getScheduleExpression());
			oRow.setValue("remark",iter.getRemark());	
			
			String teacherName="";
			String teacherIds="";

			Set<Lecturer> lecSet=iter.getPlan().getLecturerSet();
			if( lecSet != null){
				for(Lecturer lec:lecSet){
					teacherName += lec.getName()+",";
					teacherIds += lec.getId()+"##";
				}		
			}
			oRow.setValue("trainTearcher",teacherName);
			oRow.setValue("teacherIds",teacherIds);
			
			oRow.setValue("createTime",iter.getApplyImplementPlanTable() != null ? iter.getApplyImplementPlanTable().getInitTime().toString() : "");	


			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	public ResponseEntity<byte[]> exportTrainImplementPlanForm(HttpServletRequest request) {

		List<ImplementPlan> trainGoalList=new ArrayList<ImplementPlan>();
				
		queryActiveImplementPlanListInner(request, trainGoalList);
    	List<List<Object>> list = new ArrayList<List<Object>>();

    	for (ImplementPlan iter : trainGoalList) {
    		List<Object> oRow=new ArrayList<Object>();

    		oRow.add(iter.getProjectPlan().getName());
    		oRow.add(iter.getPlan().getName());
    		oRow.add(iter.getPlan().getCode());
    		oRow.add(iter.getName());
    		
    		String iName="";
    		String ids="";
    		Set<Employee> iempSet=iter.getImplementersSet();
    		if( iempSet != null){
    			for(Employee lec:iempSet){

    				if(iName.isEmpty()){
    					iName = lec.getName();
    					ids = lec.getId();
    				}else{
    					iName += ","+lec.getName();
    					ids += "##"+lec.getId();
    				}
    			}		
    		}
    		oRow.add(iName);

    		String tName="";
    		String tids="";
    		Set<Employee> tempSet=iter.getTraineesSet();
    		if( tempSet != null){
    			for(Employee lec:tempSet){

    				if(tName.isEmpty()){
    					tName = lec.getName();
    					tids = lec.getId();
    				}else{
    					tName += ","+lec.getName();
    					tids += "##"+lec.getId();
    				}
    			}		
    		}
    		oRow.add(tName);
    		
    		String tDepName="";
    		Set<Department> tempDepSet=iter.getTraineesDepSet();
    		if( tempDepSet != null){
    			for(Department lec:tempDepSet){
    				if(tDepName.isEmpty()){
    					tDepName = lec.getName();
     				}else{
     					tDepName += ","+lec.getName();
     				}
    			}		
    		}
    		oRow.add(tDepName);


    		oRow.add(iter.getScheduleExpression());
    		oRow.add(iter.getRemark());	 
    		oRow.add(iter.getApplyImplementPlanTable() != null ? iter.getApplyImplementPlanTable().getInitTime().toString() : "");	

    		list.add(oRow);
    	}

		ServletContext servletContext = request.getServletContext();
		String templatePath = servletContext.getRealPath("/trainWeb/template/train_implement_plan_export_model"+CommonHelper.getModuleFileLanguageType(request)+".xlsx");//得到文件所在位置 
		ResponseEntity<byte[]> response = null;
		try {
			response = CommonHelper.exportFile(templatePath, list, "train_implement_plan.xlsx");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return response;		
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public Integer queryActiveImplementPlanListInner(HttpServletRequest request,List<ImplementPlan> trainGoalList) {
		int nTotalCount = 0;
	 
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request );
		List<String> oFitlerList = new ArrayList<String>();
		
	 
		
		oFitlerList.add("Q.applyImplementPlanTable.state  =" +  String.valueOf( TableState.OK.value ));
		
		if (request.getParameter("project") != null && !request.getParameter("project").toString().isEmpty()) {
			oFitlerList.add("Q.projectPlan.name like \'%" + request.getParameter("project") + "%\'");
		}
				
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.plan.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.plan.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (request.getParameter("item") != null && !request.getParameter("item").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("item") + "%\'");
		}
		 
		String order = "";
		
		//计划
		if (request.getParameter("sidx").toString().equals("projectid")) {
			order = " order by Q.projectPlan.id " + request.getParameter("sord").toString();
		}		
		
		//计划
		if (request.getParameter("sidx").toString().equals("project")) {
			order = " order by Q.projectPlan.name " + request.getParameter("sord").toString();
		}	
		
		if (request.getParameter("sidx").toString().equals("projectid")) {
			order = " order by Q.projectPlan.id " + request.getParameter("sord").toString();
		}	
		
		//计划项目
		if (request.getParameter("sidx").toString().equals("plan")) {
			order = " order by Q.plan.name " + request.getParameter("sord").toString();
		}	
		
		//项目编码
		if (request.getParameter("sidx").toString().equals("planCode")) {
			order = " order by Q.plan.code " + request.getParameter("sord").toString();
		}	
		
		//子项目
		if (request.getParameter("sidx").toString().equals("item")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}	
		
		
		//调度表达式
		if (request.getParameter("sidx").toString().equals("schedule")) {
			order = " order by Q.scheduleExpression " + request.getParameter("sord").toString();
		}
		
		//备注
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by Q.remark " + request.getParameter("sord").toString();
		}	
		
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by Q.applyImplementPlanTable.initTime " + request.getParameter("sord").toString();
		}	
		
		List<ImplementPlan> oTrainGoalList = dao.findByHQL("from ImplementPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,ImplementPlan.class);
		
		Boolean isAll = true;
		Set<String> employeeIDSet = new HashSet<String>();
		
		Set<String> depIDSet = new HashSet<String>();
		
		if(request.getParameter("auth") != null && !request.getParameter("auth").isEmpty())
		{ 
			isAll =   this.trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth") ,
				  employeeIDSet,
				  depIDSet 
				   );  
		}
		
		 List<String>paramsList=new ArrayList<String>();//查询的实施人
		 if (request.getParameter("iempids") != null && !request.getParameter("iempids").toString().isEmpty() ) {
 			 paramsList=Arrays.asList(request.getParameter("iempids") .split(";"));
		 }	
		 
		 List<String>paramsDepList=new ArrayList<String>();//查询的实施部门
		 if (request.getParameter("depids") != null && !request.getParameter("depids").toString().isEmpty() ) {
			 paramsDepList=Arrays.asList(request.getParameter("depids") .split(";"));
		 }	
		
		
		for(ImplementPlan trainplan : oTrainGoalList){
			
			if(!isAll)
			{
				boolean bfind = false;
				for(Employee emp : trainplan.getImplementersSet()){

					 if(employeeIDSet.contains(emp.getId()))
					 {
						 bfind = true;
						 break;
					 }
					 if(depIDSet.contains(emp.getDepartment().getId()))
					 {
						 bfind = true;
						 break;
					 }
					
				}
				
				
				if(!bfind)
				{

					continue;
				}
			}
			if (paramsList != null && paramsList.size() > 0) {

				List<String> allImpEmpIds=new ArrayList<String>();
				for(Employee emp : trainplan.getImplementersSet()){
					allImpEmpIds.add(emp.getId());
				}
				boolean contains=allImpEmpIds.containsAll(paramsList);

				if(!contains){
					continue;
				}
			}
			
			if (paramsDepList != null && paramsDepList.size() > 0) {

				List<String> allImpDepIds=new ArrayList<String>();
				for(Department dep : trainplan.getTraineesDepSet()){
					allImpDepIds.add(dep.getId());
				}
				boolean contains=allImpDepIds.containsAll(paramsDepList);

				if(!contains){
					continue;
				}
			}
			
			if(nTotalCount >= nStartIndex &&  nTotalCount < nStartIndex + nRowsCount){
				trainGoalList.add(trainplan);
			}		
			nTotalCount++;
			
		}
		
		return nTotalCount;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryActiveImpPlanReportList(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> rowArr=new ArrayList<DataRow>();
		int total=queryActiveImpPlanReportListInner(request,rowArr);

		for (DataRow oRow:rowArr) {
			oTable.addRow(oRow);	
		}
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryActiveImpPlanReportListInner(HttpServletRequest request,List<DataRow> rowArr) {
		// TODO Auto-generated method stub
		DataTable oTable = TableHelper.CreateTable(request);	
		
		int nStartIndex =0;
		if(request.getParameter("trainPlanStart") != null)
		{
			nStartIndex =   ((Integer.parseInt(request.getParameter("trainPlanStart"))) - 1)*Integer.parseInt(request.getParameter("rows"));
		}else{
			nStartIndex = TableHelper.parseStartIndex(request );
		}
		
		
		int nRowsCount =0;
		if(request.getParameter("trainPlanStart") != null && request.getParameter("trainPlanEnd") != null)
		{
			if(request.getParameter("rows") != null)
			{
				nRowsCount = Integer.parseInt(request.getParameter("rows"));
			}
			nRowsCount =  nRowsCount * (
					(Integer.parseInt(request.getParameter("trainPlanEnd")) - Integer.parseInt(request.getParameter("trainPlanStart")) +1)  
					);
		}else{
			nRowsCount=TableHelper.parseRows(request);
		}
		
		
		List<String> oFitlerList = new ArrayList<String>();


		oFitlerList.add("Q.applyImplementPlanTable.state  =" +  String.valueOf( TableState.OK.value ));
		
		
		if (request.getParameter("ids") != null && !request.getParameter("ids").toString().isEmpty()) {
			 JSONArray idsArray=JSONArray.parseArray(request.getParameter("ids"));
			 
			String planHql="";
				
			for(int i=0;i<idsArray.size();i++){
			
				String id= (String) idsArray.get(i);
				 
				if(planHql.isEmpty()) {
					 planHql+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
				}else {
					planHql+=",\'" + id + "\'";
				}	
			 }
			oFitlerList.add("Q.id in (" + planHql + ")");

		}
		
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.plan.code like \'%" + request.getParameter("code") + "%\'");
		}
		
		if (request.getParameter("planName") != null && !request.getParameter("planName").toString().isEmpty()) {
			oFitlerList.add("Q.plan.name like \'%" + request.getParameter("planName") + "%\'");
		}
				
	
		if (request.getParameter("trainCategory") != null && !request.getParameter("trainCategory").toString().isEmpty() && 
				!request.getParameter("trainCategory").equals("-1") ) {
			oFitlerList.add("Q.plan.projectType = \'" + request.getParameter("trainCategory") + "\'");
		}
		
		if (request.getParameter("item") != null && !request.getParameter("item").toString().isEmpty() ) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("item") + "%\'");
		}
		
		
		
		
		
		String  stateFilter=request.getParameter("state") != null && !request.getParameter("state").isEmpty() && 
				!request.getParameter("state").equals("-1") ? request.getParameter("state") : "" ;

		if (!stateFilter.isEmpty()) {
			
			if(request.getParameter("state").equals("appless")){//未实施
				oFitlerList.add(" ( size( Q.trainClassSet ) = 0 and size( Q.courseSet ) = 0 ) ");

			}else{//已实施
				oFitlerList.add(" (  size( Q.trainClassSet ) > 0 or  size( Q.courseSet ) > 0 ) ");
			}
 		}
		
		if(request.getParameter("filters") != null &&!request.getParameter("filters").isEmpty() )
		{
			JSONObject filter = JSONObject.parseObject(request.getParameter("filters"));
			
			List<String> cmdList = new ArrayList<String>();
			
		    JSONArray rules = 	filter.getJSONArray("rules") != null ? 	filter.getJSONArray("rules") : new JSONArray();
		    
		    for(int i=0; i<rules.size(); ++i)
		    {
		    	JSONObject rule = rules.getJSONObject(i);
		    
		    	if(rule.getString("field").equals("item"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.name =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.name like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("planCode"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.plan.code =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.plan.code like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("plan"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			cmdList.add(" Q.plan.name =\'" + rule.getString("data") + "\'");

		    		}
		    		if(rule.getString("op").equals("cn"))
		    		{
		    			cmdList.add(" Q.plan.name like \'%" + rule.getString("data") + "%\'");

		    		}
		    	}
		    	
		    	if(rule.getString("field").equals("trainCategory"))
		    	{
		    		if(rule.getString("op").equals("eq"))
		    		{
		    			if(rule.getString("data").isEmpty()) {
			    			cmdList.add(" Q.plan.projectType is null ");

		    			}else {
			    			cmdList.add(" Q.plan.projectType =\'" + rule.getString("data") + "\'");

		    			}
		    			
		    		}
		    		if(rule.getString("op").equals("ne"))
		    		{
		    			cmdList.add(" ( Q.plan.projectType is null or Q.plan.projectType !=\'" + rule.getString("data") + "\')");
		    		}
		    	}
		    }
		    
		    
		    if(filter.getString("groupOp").equals("AND"))
		    {
		    
		    	for(String iter : cmdList)
		    	{
		    		oFitlerList.add(iter);
		    	}
		    }
		    if(filter.getString("groupOp").equals("OR"))
		    {
		    	oFitlerList.add(TableHelper.buildOrfilter(cmdList));
		    	 
		    }
		    
		    
		}
		
		
		
		String  overDueSateFilter=request.getParameter("overDueState") != null && !request.getParameter("overDueState").isEmpty() && 
				!request.getParameter("overDueState").equals("-1") ? request.getParameter("overDueState") : "" ;
			

		
   
		String order = "";
		
		//培训项目编码
		if (request.getParameter("sidx").toString().equals("planCode")) {
			order = " order by Q.plan.code " + request.getParameter("sord").toString();
		}		

		//培训项目名称
		if (request.getParameter("sidx").toString().equals("plan")) {
			order = " order by Q.plan.name " + request.getParameter("sord").toString();
		}	

		if (request.getParameter("sidx").toString().equals("planid")) {
			order = " order by Q.plan.id " + request.getParameter("sord").toString();
		}	

		
		//类型
		if (request.getParameter("sidx").toString().equals("trainCategory")) {
			order = " order by Q.plan.projectType " + request.getParameter("sord").toString();
		}

		//项目名称
		if (request.getParameter("sidx").toString().equals("item")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("createTime")) {
			order = " order by Q.applyImplementPlanTable.initTime " + request.getParameter("sord").toString();
		}
		
		List<ImplementPlan> oTrainGoalList = dao.findByHQL("from ImplementPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,ImplementPlan.class); 
		
		 List<String>paramsList=new ArrayList<String>();//查询的实施人
		 if (request.getParameter("iempids") != null && !request.getParameter("iempids").toString().isEmpty() ) {
 			 paramsList=Arrays.asList(request.getParameter("iempids") .split(";"));
		 }	

		 String  projectFilter=request.getParameter("projectName");
		 String  trainPlanActiveIDFilter=request.getParameter("trainPlanActiveId");
		 String  closeStateFilter=request.getParameter("closeState");
		 boolean isStateFilter=stateFilter != null && !stateFilter.toString().isEmpty()&&!stateFilter.equals("-1");
		 boolean isProjectFilter=projectFilter!= null && !projectFilter.toString().isEmpty();
		 boolean isTrainPlanActiveIDFilter=trainPlanActiveIDFilter!= null && !trainPlanActiveIDFilter.toString().isEmpty();
		 boolean isCloseFilter=closeStateFilter!= null && !closeStateFilter.toString().isEmpty()&&!closeStateFilter.equals("-1");
		 
		 
		int total=0;
		long nowTime=CommonHelper.getNew().getTime();
		Boolean isAll = true;
		Set<String> employeeIDSet = new HashSet<String>();
		
		Set<String> depIDSet = new HashSet<String>();
		
		if(request.getParameter("auth") != null && !request.getParameter("auth").isEmpty())
		{ 
			isAll =   this.trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth") ,
				  employeeIDSet,
				  depIDSet 
				   );  
		}
		
		
		
		for (int i = 0;  i < oTrainGoalList.size(); ++i) {	
			
			if(total >= nStartIndex && total< nStartIndex+nRowsCount ){
				
				ImplementPlan iter=oTrainGoalList.get(i);
				DataRow oRow = oTable.newRow();
				
				
				if(!isAll)
				{
					boolean bfind = false;
					for(Employee emp : iter.getImplementersSet()){

						 if(employeeIDSet.contains(emp.getId()))
						 {
							 bfind = true;
							 break;
						 }
						 if(depIDSet.contains(emp.getDepartment().getId()))
						 {
							 bfind = true;
							 break;
						 }
						
					}
					
					
					if(!bfind)
					{

						continue;
					}
				}
				if (paramsList != null && paramsList.size() > 0) {

					List<String> allImpEmpIds=new ArrayList<String>();
					for(Employee emp : iter.getImplementersSet()){
						allImpEmpIds.add(emp.getId());
					}
					boolean contains=allImpEmpIds.containsAll(paramsList);

					if(!contains){
						continue;
					}
				}
				
				//课程数
				oRow.setValue("courseNum", iter.getEffectCourseSet() != null ? iter.getEffectCourseSet().size() : 0);
				//班级数
				oRow.setValue("trainClassNum", iter.getEffectTrainClassSet() != null ? iter.getEffectTrainClassSet().size() : 0);
				//培训计划实施表单数
				oRow.setValue("planActiveTableNum", iter.getTableSet() != null ? iter.getTableSet().size() : 0);
					
				//逾期状态 
				boolean overDueState=false;
				//实施班级、课程总数
				int planItems=0;
				//结案班级、课程总数
				int closedPlansItem=0;
				//学习人数
				int currentStuNum=0;
				
				boolean currentItemsClosed= true;//当前项目是否结案

				for(Course course : iter.getEffectCourseSet()){

					planItems++;
//					currentStuNum += course.getEmpCount(dao);

					if(course.getIsClose()){
						closedPlansItem++;
					}else{
						currentItemsClosed=false;
					}

				}

				for(TrainClass trainclass : iter.getEffectTrainClassSet()){

					planItems++;
//					currentStuNum += trainclass.getEmpCount(dao);
					if(trainclass.getIsClose()){
						closedPlansItem++;
					}else{
						currentItemsClosed=false;
					}

				}

				Timestamp endTime= iter.getPlan().getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(iter.getPlan().getEnd(), 1,0):null;
				boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
				if(timeOver && !currentItemsClosed){//计划时间已到期，项目中存在未结案的课程或班级
					overDueState=true;
				}
				
				if((overDueSateFilter.equals("1") && !overDueState ||  overDueSateFilter.equals("0") && overDueState)){
					continue;
				}
				
				
				oRow.setValue("overDueState", overDueState ? "1" : "0");
				oRow.setValue("planItems", planItems);
				oRow.setValue("closedItems", closedPlansItem);
				oRow.setValue("currentStuNum", currentStuNum);

				oRow.setValue("id",iter.getId());
				oRow.setValue("planCode",iter.getPlan().getCode());
				oRow.setValue("plan", iter.getPlan().getName());
				oRow.setValue("planid", iter.getPlan().getId());
				oRow.setValue("trainCategory", iter.getPlan().getProjectType());
				oRow.setValue("item", iter.getName());
				oRow.setValue("itemid", iter.getId());
				String state=iter.getEffectCourseSet().size() >0 || iter.getEffectTrainClassSet().size() > 0 ? "1" : "0";		

				oRow.setValue("mgrstate",state);
				oRow.setValue("mgr-state",state);

				String inames="";
				String ieIds="";
				if(iter.getImplementersSet() != null){

					for(Employee emp : iter.getImplementersSet()){

						if(!inames.equals("")){
							inames +=";"+emp.getName();
							ieIds += ";" +emp.getId();
						}else{
							inames =emp.getName();
							ieIds =  emp.getId();
						}
					}
				}
				oRow.setValue("implementers",inames);

				String tnames="";
				String teIds="";
				if(iter.getTraineesSet() != null){

					for(Employee emp : iter.getTraineesSet()){

						if(!tnames.equals("")){
							tnames +=";"+emp.getName();
							teIds += ";" +emp.getId();
						}else{
							tnames =emp.getName();
							teIds =  emp.getId();
						}
					}
				}
				oRow.setValue("trainees",tnames);
				
				String tDepnames="";
 				if(iter.getTraineesDepSet() != null){

					for(Department dep : iter.getTraineesDepSet()){

						if(!tDepnames.equals("")){
							tDepnames +=";"+dep.getName();
 						}else{
							tDepnames =dep.getName();
						}
					}
				}
				oRow.setValue("traineesdep",tDepnames);
				
				oRow.setValue("createTime", iter.getApplyImplementPlanTable() != null ? iter.getApplyImplementPlanTable().getInitTime().toString() : "");

				rowArr.add(oRow);
				total++;
			}
		}
		return total;
	}
	
    //导出计划实施报表	
	public ResponseEntity<byte[]> exportTrainImpPlanReportList(HttpServletRequest request) {

		Map<String, Object> dataMap = new HashMap<String, Object>();  
		exportTrainImpPlanReportListInner(request,dataMap);

		//表单级数
		int tableLayer=request.getParameter("tableLayer") != null ? Integer.parseInt(request.getParameter("tableLayer")) :1;
		String exportFileType=request.getParameter("exportfiletype") != null ? request.getParameter("exportfiletype") :"";

		if (  exportFileType.equals("2")) {

			List<Map<String, Object>> itemTableList = dataMap.get("itemTable") != null ? (List<Map<String, Object>>)dataMap.get("itemTable") : 	new ArrayList<Map<String, Object>>();


			Map<Integer, List<List<Object>>> dataListMap = new HashMap<Integer, List<List<Object>>>();

			if(tableLayer >= 1 )
			{				

				for(int i=0 ;i<5 ;i++) {//初始化5个sheet表
					List<List<Object>> Sheetlist = new ArrayList<List<Object>>();
					dataListMap.put(i, Sheetlist );
				}



				List<List<Object>> Sheetlist = dataListMap.get(0);
				for(Map<String, Object> itemTableIter : itemTableList)
				{
					List<Object> itemList = new ArrayList<Object>();

					itemList.add(itemTableIter.get("name"));
					itemList.add(itemTableIter.get("trainClassNum"));
					itemList.add(itemTableIter.get("courseNum"));
					itemList.add(itemTableIter.get("planActiveTableNum"));
					itemList.add(itemTableIter.get("overDueState"));

					itemList.add(itemTableIter.get("planItems"));
					itemList.add(itemTableIter.get("closedItems"));
					itemList.add(itemTableIter.get("currentStuNum"));
					itemList.add(itemTableIter.get("state"));
					itemList.add(itemTableIter.get("implementers"));

					itemList.add(itemTableIter.get("trainees"));
					itemList.add(itemTableIter.get("parentCode"));
					itemList.add(itemTableIter.get("parentName"));
					itemList.add(itemTableIter.get("parentTye"));				
					
					itemList.add(itemTableIter.get("createTime"));		

					Sheetlist.add(itemList);


					if(tableLayer >= 2 )
					{
						List<List<Object>> Sheetlist2 = dataListMap.get(1);

						List<Map<String, Object>> trainClassTableList = itemTableIter.get("trainClassTable") != null ? (List<Map<String, Object>>)itemTableIter.get("trainClassTable") : 	new ArrayList<Map<String, Object>>();


						String classLastParentRoute=(String) itemTableIter.get("name");

						if(trainClassTableList.size() > 0) {
							List<Object> itemList2 = new ArrayList<Object>();
							itemList2.add( classLastParentRoute);
							Sheetlist2.add(itemList2);
						}


						for(Map<String, Object> trainClassTiter : trainClassTableList)
						{
							List<Object>  trainClassRowList = new ArrayList<Object>();
							trainClassRowList.add("");

							trainClassRowList.add(trainClassTiter.get("tableId"));
							trainClassRowList.add(trainClassTiter.get("code"));
							trainClassRowList.add(trainClassTiter.get("name"));
							trainClassRowList.add(trainClassTiter.get("isClosed"));
							trainClassRowList.add(trainClassTiter.get("stuNo"));
							trainClassRowList.add(trainClassTiter.get("state"));

							Sheetlist2.add(trainClassRowList);
						}

						List<List<Object>> Sheetlist3 = dataListMap.get(2);

						List<Map<String, Object>> courseTableList = itemTableIter.get("courseTable") != null ? (List<Map<String, Object>>)itemTableIter.get("courseTable") : 	new ArrayList<Map<String, Object>>();


						String courseLastParentRoute=(String) itemTableIter.get("name");

						if(courseTableList.size() > 0) {
							List<Object> itemList3 = new ArrayList<Object>();
							itemList3.add( courseLastParentRoute);
							Sheetlist3.add(itemList3);
						}


						for(Map<String, Object> courseTiter : courseTableList)
						{
							List<Object>  courseRowList = new ArrayList<Object>();
							courseRowList.add("");

							courseRowList.add(courseTiter.get("tableId"));
							courseRowList.add(courseTiter.get("code"));
							courseRowList.add(courseTiter.get("name"));
							courseRowList.add(courseTiter.get("isClosed"));
							courseRowList.add(courseTiter.get("stuNo"));
							courseRowList.add(courseTiter.get("state"));

							Sheetlist3.add(courseRowList);
						}

						List<List<Object>> Sheetlist4 = dataListMap.get(3);

						List<Map<String, Object>> itemActiveTableList = itemTableIter.get("itemActiveTable") != null ? (List<Map<String, Object>>)itemTableIter.get("itemActiveTable") : 	new ArrayList<Map<String, Object>>();


						String itemActiveTableLastParentRoute=(String) itemTableIter.get("name");

						if(itemActiveTableList.size() > 0) {
							List<Object> itemList4 = new ArrayList<Object>();
							itemList4.add( itemActiveTableLastParentRoute);
							Sheetlist4.add(itemList4);
						}


						for(Map<String, Object> iActiveTiter : itemActiveTableList)
						{
							List<Object>  iActiveRowList = new ArrayList<Object>();
							iActiveRowList.add("");

							iActiveRowList.add(iActiveTiter.get("tableId"));
							iActiveRowList.add(iActiveTiter.get("creater"));
							iActiveRowList.add(iActiveTiter.get("createrDep"));
							iActiveRowList.add(iActiveTiter.get("initTime"));

							Sheetlist4.add(iActiveRowList);


							if(tableLayer >= 3 )	{

								//三级培训实施计划申请-实施班级课程
								List<Map<String, Object>> itemTargetTableList = iActiveTiter.get("itemTargetTable") != null ? (List<Map<String, Object>>)iActiveTiter.get("itemTargetTable") : 	new ArrayList<Map<String, Object>>();

								List<List<Object>> Sheetlist5 = dataListMap.get(4);

								String  itemTargetTableLastParentRoute=itemActiveTableLastParentRoute +" > "+(String) iActiveTiter.get("tableId");

								if(itemTargetTableList.size() > 0) {
									List<Object> itemList5 = new ArrayList<Object>();
									itemList5.add( itemTargetTableLastParentRoute);
									Sheetlist5.add(itemList5);
								}



								for(Map<String, Object>  itemTargetTable : itemTargetTableList)
								{
									List<Object>  itemTargetTableRowList = new ArrayList<Object>();
									itemTargetTableRowList.add("");

									itemTargetTableRowList.add( itemTargetTable.get("type"));
									itemTargetTableRowList.add( itemTargetTable.get("code"));
									itemTargetTableRowList.add( itemTargetTable.get("name"));
									itemTargetTableRowList.add( itemTargetTable.get("isClosed"));
									itemTargetTableRowList.add( itemTargetTable.get("stuNo"));
									itemTargetTableRowList.add( itemTargetTable.get("state"));	

									Sheetlist5.add(itemTargetTableRowList);

								}



							}
						}


					}
				}

			}
			ServletContext servletContext = request.getServletContext();
			String templatePath = servletContext.getRealPath("/trainWeb/template/train_impPlan_report_export"
					+ CommonHelper.getModuleFileLanguageType(request) + ".xlsx");// 得到文件所在位置
			ResponseEntity<byte[]> response = null;
			try {
				response = CommonHelper.exportFile(templatePath, dataListMap, "train_impPlan_report_export.xlsx");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;

		}else {



			ResponseEntity<byte[]> response = null;
			try {
				ServletContext servletContext = request.getServletContext();
				String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
				String xmlName="train_impPlan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
				String docxName="train_impPlan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".docx";
				String customName= "train_impPlan_report_export.doc";
				response = CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,false,null, distributionBase,true);  

			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return response;
		}

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryTargetsInPlan(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRow= new ArrayList<DataRow>();
		int total=queryTargetsInPlanInner(request,oDataRow);
		for(DataRow row : oDataRow){
 			oTable.addRow(row);
		}	

		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	
	//查询培训计划对应的培训计划实施单
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryTrainPlanActiveListInTable(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRowList=new ArrayList<DataRow>();
		int total= queryTrainPlanActiveListInTableInner(request, oDataRowList);

	    for(DataRow row : oDataRowList){
	    	oTable.addRow(row);
	    }
		
		return TableHelper.createJsonFromTable(request, oTable, total);	
	}
	
	//查询培训计划实施单中的班级或课程
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryProjectsInActivePlan(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRowList = new ArrayList<DataRow>();
		int total= queryProjectsInActivePlanInner(request, oDataRowList);
	
		for(DataRow row : oDataRowList){
			oTable.addRow(row);
		}

		return TableHelper.createJsonFromTable(request, oTable, total);	
	}
	
 	
 	@SuppressWarnings({ "deprecation", "unchecked" })
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Integer queryTrainPlanListInTableInner(HttpServletRequest request, List<TableBasic> oTableList)    {

		int nTotalCount = 0;
 		int nStartIndex =0;
		if(request.getParameter("trainPlanStart") != null)
		{
			nStartIndex =   ((Integer.parseInt(request.getParameter("trainPlanStart"))) - 1)*Integer.parseInt(request.getParameter("rows"));
		}else{
			nStartIndex = TableHelper.parseStartIndex(request );
		}
		
		
		int nRowsCount =0;
		if(request.getParameter("trainPlanStart") != null && request.getParameter("trainPlanEnd") != null)
		{
			if(request.getParameter("rows") != null)
			{
				nRowsCount = Integer.parseInt(request.getParameter("rows"));
			}
			nRowsCount =  nRowsCount * (
					(Integer.parseInt(request.getParameter("trainPlanEnd")) - Integer.parseInt(request.getParameter("trainPlanStart")) +1)  
					);
		}else{
			nRowsCount=TableHelper.parseRows(request);
		}
		

		@SuppressWarnings("rawtypes")
		org.hibernate.query.Query oQueryCount = null;
		@SuppressWarnings("rawtypes")
		org.hibernate.query.Query oQuery = null;

 		String strOtherFilter = "  TB.projectPlan != null and TB.state= 2 ";
 		
 		
 		if (request.getParameter("ids") != null && !request.getParameter("ids").toString().isEmpty()) {
			 JSONArray idsArray=JSONArray.parseArray(request.getParameter("ids"));
			 
			String planHql="";
				
			for(int i=0;i<idsArray.size();i++){
			
				String id= (String) idsArray.get(i);
				 
				if(planHql.isEmpty()) {
					 planHql+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
				}else {
					planHql+=",\'" + id + "\'";
				}	
			 }
			strOtherFilter += " and TB.id in (" + planHql + ") ";

		}
 		
		
		//制单人
		if ( request.getParameter("table_filter_initemploeeid") != null &&!request.getParameter("table_filter_initemploeeid").isEmpty()) {

			strOtherFilter += " and TB.createTableEmployeeID=:tablefilter_initemploeeid";
		}


		//制单部门
		if ( request.getParameter("table_filter_depid") != null && !request.getParameter("table_filter_depid").isEmpty()) {
			strOtherFilter += " and TB.CreateTableEmployee.ParentDep.ID=:tablefilter_depid";
		}
		
	 
		  if ( request.getParameter("creater") != null&&!request.getParameter("creater").isEmpty()  )
          { 
			 // strOtherFilter += " and TB.createTableEmployeeID in (:empHql) ";
			  
			  String  empHql="";
				List<String> empIdList= this.trainWebServer.getMediator().getAllEmployeeIDByName(request.getParameter("creater"));
				for(String eid : empIdList){
					if(empHql.isEmpty()) {
						empHql+="\'" + eid + "\'";
					}else {
						empHql+=",\'" + eid + "\'";
					}	
				}
			  
			  strOtherFilter += " and TB.createTableEmployeeID in ( "+empHql+") ";
          	
          }


          if ( request.getParameter("table_filter_tableinitstart") != null && !request.getParameter("table_filter_tableinitstart").isEmpty()  )
          {
               
          	
        	  strOtherFilter += " and TB.initTime >= \'" + 	 request.getParameter("table_filter_tableinitstart")  +"\'" ;
              
				  
          }

          if (request.getParameter("table_filter_tableinitend") != null && !request.getParameter("table_filter_tableinitend").isEmpty() )
          { 

        	  java.util.Date data;
        	  try {
        		  data = CommonHelper.getDate(CommonHelper.PaserToTimestammp(	request.getParameter("table_filter_tableinitend"), "yyyy-MM-dd"));
        		  data.setDate(data.getDate() + 1);
        		  strOtherFilter +=  " and TB.initTime <\'"+ CommonHelper.formatData(data, "yyyy-MM-dd") + "\'";
        	  } catch (ParseException e) {
        		  // TODO Auto-generated catch block
        		  e.printStackTrace();
        	  }


          }
 


          if (request.getParameter("table_filter_tableid") != null && !request.getParameter("table_filter_tableid").isEmpty())
          {
        	  strOtherFilter += " and  TB.id like \'%" + request.getParameter("table_filter_tableid") + "%\' ";
          }
 		
          if (request.getParameter("pids") != null && !request.getParameter("pids").toString().isEmpty()) {
        	  JSONArray idsArray=JSONArray.parseArray(request.getParameter("pids"));

        	  String planHql="";

        	  for(int i=0;i<idsArray.size();i++){

        		  String id= (String) idsArray.get(i);

        		  if(planHql.isEmpty()) {
        			  planHql+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
        		  }else {
        			  planHql+=",\'" + id + "\'";
        		  }	
        	  }
        	  strOtherFilter += " and TB.projectPlan.id in (" + planHql + ") ";

          }
          
          
          if (request.getParameter("planName") != null && !request.getParameter("planName").isEmpty())
          {
        	  strOtherFilter += " and  TB.projectPlan.name like \'%" + request.getParameter("planName") + "%\' ";
          }
          
          if(request.getParameter("filters") != null &&!request.getParameter("filters").isEmpty() )
          {
        	  JSONObject filter = JSONObject.parseObject(request.getParameter("filters"));

        	  List<String> cmdList = new ArrayList<String>();

        	  JSONArray rules = 	filter.getJSONArray("rules") != null ? 	filter.getJSONArray("rules") : new JSONArray();

        	  for(int i=0; i<rules.size(); ++i)
        	  {
        		  JSONObject rule = rules.getJSONObject(i);

        		  if(rule.getString("field").equals("trainPlanName"))
        		  {
        			  if(rule.getString("op").equals("eq"))
        			  {
        				  cmdList.add(" TB.projectPlan.name =\'" + rule.getString("data") + "\'");

        			  }
        			  if(rule.getString("op").equals("cn"))
        			  {
        				  cmdList.add(" TB.projectPlan.name like \'%" + rule.getString("data") + "%\'");

        			  }
        		  }
        		  
        		  if(rule.getString("field").equals("depType"))
        		  {
        			  if(rule.getString("op").equals("eq"))
        			  {
        				  cmdList.add(" TB.projectPlan.depType =\'" + rule.getString("data") + "\'");

        			  }
        			  if(rule.getString("op").equals("ne"))
        			  {
        				  cmdList.add(" ( TB.projectPlan.depType is null or TB.projectPlan.depType !=\'" + rule.getString("data") + "\')");
        			  }
        		  }
        		  
        		  if(rule.getString("field").equals("id"))
        		  {
        			  if(rule.getString("op").equals("eq"))
        			  {
        				  cmdList.add(" TB.id =\'" + rule.getString("data") + "\'");

        			  }
        			  if(rule.getString("op").equals("cn"))
        			  {
        				  cmdList.add(" TB.id like \'%" + rule.getString("data") + "%\'");

        			  }
        		  }
        		  
        		  if(rule.getString("field").equals("inittime"))
        		  {
        			  
        			  java.util.Date data;
                	  try {
                		  data = CommonHelper.getDate(CommonHelper.PaserToTimestammp(	rule.getString("data"), "yyyy-MM-dd"));                		  
                 		 
                		 if(rule.getString("op").equals("eq"))
                		 {
                			 cmdList.add(" TB.initTime = \'"+ CommonHelper.formatData(data, "yyyy-MM-dd") + "\'");
                		 }

                		 if(rule.getString("op").equals("le"))
                		 {
                			 data.setDate(data.getDate() + 1); 
                			 cmdList.add(" TB.initTime <=\'" +  CommonHelper.formatData(data, "yyyy-MM-dd") +"\'");
                		 }
                		 if(rule.getString("op").equals("lt"))
                		 {
                			 data.setDate(data.getDate() + 1);                			 
                			 cmdList.add(" TB.initTime < \'" +  CommonHelper.formatData(data, "yyyy-MM-dd")  +"\'");
                		 }
                		 if(rule.getString("op").equals("gt"))
                		 {
                			 cmdList.add(" TB.initTime > \'" +  CommonHelper.formatData(data, "yyyy-MM-dd")  +"\'");
                		 }
                		 if(rule.getString("op").equals("ge"))
                		 {
                			 cmdList.add(" TB.initTime >= \'" +  CommonHelper.formatData(data, "yyyy-MM-dd")  + "\'");
                		 }

                		  
                		  
                	  } catch (ParseException e) {
                		  // TODO Auto-generated catch block
                		  e.printStackTrace();
                	  }
        			  
        			  
         			  
        		  }
        		  
        		  if(rule.getString("field").equals("remark"))
        		  {
        			  if(rule.getString("op").equals("eq"))
        			  {
        				  cmdList.add(" TB.remark =\'" + rule.getString("data") + "\'");

        			  }
        			  if(rule.getString("op").equals("cn"))
        			  {
        				  cmdList.add(" TB.remark like \'%" + rule.getString("data") + "%\'");

        			  }
        		  }
        		  
        	  }
        	  if(filter.getString("groupOp").equals("AND"))
        	  {      		  
        		  
        		  strOtherFilter +=  TableHelper.buildfilter(cmdList,false);
        	  }
        	  if(filter.getString("groupOp").equals("OR"))
        	  {
        		  strOtherFilter += " and "+ TableHelper.buildOrfilter(cmdList);

        	  }
          }
          
		
		

		String strQueryCount = "";

		strQueryCount = String.format("select count(*) from ApplyTrainPlanTable  as  TB where  ");


		strQueryCount += strOtherFilter;
		String strOrder = "";
        String strTableName="TB";
		if ( request.getParameter("sidx").equals( "trainPlanName"))
		{
			strOrder = " order by " + strTableName + ".projectPlan.name ";
		}
		
		if ( request.getParameter("sidx").equals( "id"))
		{
			strOrder = " order by " + strTableName + ".id ";
		}
		
		else if (request.getParameter("sidx").equals( "inittime"))
		{

			strOrder = " order by " + strTableName + ".initTime ";
		}
		else if (request.getParameter("sidx").equals( "name"))
		{
			strOrder = " order by " + strTableName + ".CreateTableEmployee.Name ";
		}
		else if (request.getParameter("sidx").equals( "departmentname"))
		{
			strOrder = " order by " + strTableName + ".CreateTableEmployee.ParentDep.Name ";
		}
		else if (request.getParameter("sidx").equals( "state"))
		{
			strOrder = " order by " + strTableName + ".state ";
		}
		 
		else if (request.getParameter("sidx").equals( "creater"))
		{

			strOrder = " order by " + strTableName + ".CreateTableEmployee.Name ";
		}
		
		if (!strOrder.equals("")) {
			strOrder = strOrder + request.getParameter("sord");
		}else {
			strOrder = " order by " + strTableName + ".initTime desc ";
		}
		 
		String strQuery = "";

		strQuery = String.format( "from ApplyTrainPlanTable as TB where ");

	
		if(request.getParameter("auth") != null &&  !request.getParameter("auth").toString().isEmpty()) {
			Set<String> employeeIDSet = new HashSet<String>();
			Set<String> depIDSet = new HashSet<String>();
			Boolean isAll =  this.trainWebServer.getMediator().getAuthorityRangeInfo(request.getParameter("auth") ,
				  employeeIDSet,
				  depIDSet 
				   ); 
			
			if(!isAll)
			{
				 List<String> fitlerOrLister = new ArrayList<String>();
					
				 String strdepID = "";
				for(String iter : depIDSet)
				{
					if(iter.equals(Authority.company))
					{
						fitlerOrLister.add("(TB.projectPlan.depType=\'0\'  )");
					}
					else
					{
						if(strdepID.isEmpty())
						{
							strdepID = "\'" + iter + "\'";
						}
						else
						{
							strdepID += ",\'" + iter + "\'";
						}
					}
				}
				
				if(!strdepID.isEmpty())
				{
					fitlerOrLister.add("  TB.projectPlan.belongDep.id in (" + strdepID +")") ;
				}
				
				
				strOtherFilter += " and " + (TableHelper.buildOrfilter(fitlerOrLister));
				  
			}
			
		}
		

		strQuery +=  strOtherFilter;
	
		

		oQueryCount = dao.getSession().createQuery(strQueryCount);

		oQuery = dao.getSession().createQuery(strQuery+" "+strOrder);



		if (request.getParameter("tablefilter_initemploeeid") != null
				&& !request.getParameter("tablefilter_initemploeeid").isEmpty()) {
			oQuery.setString("tablefilter_initemploeeid", request.getParameter("tablefilter_initemploeeid"));
			oQueryCount.setString("tablefilter_initemploeeid", request.getParameter("tablefilter_initemploeeid"));
		}
		if (  request.getParameter("tablefilter_depid") != null && !request.getParameter("tablefilter_depid").isEmpty() ) {
			oQuery.setString("tablefilter_depid", request.getParameter("tablefilter_depid"));
			oQueryCount.setString("tablefilter_depid", request.getParameter("tablefilter_depid"));
		}

		nTotalCount = Integer.valueOf(oQueryCount.uniqueResult().toString());

		oQuery.setFirstResult(nStartIndex);
		oQuery.setMaxResults(nRowsCount);

		List<TableBasic> oGoalTableList = (List<TableBasic>) oQuery.list();
 		
		for(TableBasic tab : oGoalTableList){
			oTableList.add(tab);
		}

		return nTotalCount;

	}
 	
	public Integer queryTargetsInPlanInner(HttpServletRequest request,List<DataRow> oDataRowList) {

		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);


		String  projectFilter=request.getParameter("projectName");
		String    stateFilter=request.getParameter("state");
		String  trainPlanActiveIDFilter=request.getParameter("trainPlanActiveId");
		String  closeStateFilter=request.getParameter("closeState");
		boolean isStateFilter=stateFilter != null && !stateFilter.toString().isEmpty()&&!stateFilter.equals("-1");
		boolean isProjectFilter=projectFilter!= null && !projectFilter.toString().isEmpty();
		boolean isTrainPlanActiveIDFilter=trainPlanActiveIDFilter!= null && !trainPlanActiveIDFilter.toString().isEmpty();
		boolean isCloseFilter=closeStateFilter!= null && !closeStateFilter.toString().isEmpty()&&!closeStateFilter.equals("-1");

		List<TrainPlan> oTrainGoalList=new ArrayList<TrainPlan>();
		if(request.getParameter("planId") != null &&  !request.getParameter("planId").isEmpty()){
			TrainPlan plan = dao.findById(request.getParameter("planId"), TrainPlan.class);
			if(plan != null){
				oTrainGoalList.add(plan);
			}

		}else{
			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add(" Q.class= TrainPlan");
			oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
			String order=" order by Q.parent.id "; 
			oTrainGoalList = dao.findByHQL("from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainPlan.class);
		}

		String  type=request.getParameter("type");

		DataTable oTable = TableHelper.CreateTable(request);
		int total=0;

		for(TrainPlan plan : oTrainGoalList){

			if(type != null && type.equals("class")){//查询班级
				Set<TrainClass> classSet=plan.getAllTrainClassSet();
				List<TrainClass> classList=classSet.stream().collect(Collectors.toList());

				//排序
				Comparator<TrainClass> qComparator=null;

				//培训实施计划申请单编码
				/*if(request.getParameter("sidx").toString().equals("trainPlanActiveId")) {
				qComparator=new Comparator<TrainClass>() {
					@Override
				    public int compare(TrainClass o1, TrainClass o2) {
						if(o1.getTrainPlanActiveTable() != null && o2.getTrainPlanActiveTable() != null){
							return o1.getTrainPlanActiveTable().getId().compareTo(o2.getTrainPlanActiveTable().getId());
						}else{
							return 0;
						}
					}
			 };
			}*/
				//班级名称
				if(request.getParameter("sidx").toString().equals("ccname")) {
					Function<TrainClass, String> function=TrainClass::getName;
					qComparator=Comparator.comparing(function);
				}
				//是否结案
				if(request.getParameter("sidx").toString().equals("isclose")) {
					Function<TrainClass, Boolean> function=TrainClass::getIsClose;
					qComparator=Comparator.comparing(function);
				}
				//发布状态
				if(request.getParameter("sidx").toString().equals("state")) {
					Function<TrainClass, String> function=TrainClass::getStateText;
					qComparator=Comparator.comparing(function);
				}

				String sortType=request.getParameter("sord");

				if(qComparator != null ){
					if(sortType.equals("desc")) {
						qComparator=qComparator.reversed();//降序
					}			
					classList.sort(qComparator);
				}

				//表单编码查找过滤
				if (request.getParameter("trainPlanActiveId") != null&&!request.getParameter("trainPlanActiveId").isEmpty()) {

					classList = classList.stream()
							.filter(r -> r.getTrainPlanActiveTable()!= null && r.getTrainPlanActiveTable().getId().contains(request.getParameter("trainPlanActiveId")))
							.collect(Collectors.toList());
				}

				//班级名称过滤
				if (request.getParameter("projectName") != null&&!request.getParameter("projectName").isEmpty()) {

					classList = classList.stream()
							.filter(r -> r.getName().contains(request.getParameter("projectName")))
							.collect(Collectors.toList());
				}

				//结案状态过滤
				if (request.getParameter("closeState") != null && !request.getParameter("closeState").isEmpty() && !request.getParameter("closeState").equals("-1")) {
					classList = classList.stream()
							.filter(r -> r.getIsClose().equals(request.getParameter("closeState").equals("1")))
							.collect(Collectors.toList());
				}

				//发布状态过滤
				if (request.getParameter("state") != null && !request.getParameter("state").isEmpty() && !request.getParameter("state").equals("-1")) {
					classList = classList.stream()
							.filter(r -> r.getState().equals(request.getParameter("state").equals("1")?  TrainState.publish:  TrainState.nopublish))
							.collect(Collectors.toList());
				}


				for(int i=0; i<classList.size();i++){
					DataRow oR = oTable.newRow();
					oR.setValue("planCode",plan.getCode());
					oR.setValue("plan",plan.getName());
					TrainClass trainclass = classList.get(i);
					oR.setValue("trainPlanActiveId","---");//表示未经过培训计划申请
					oR.setValue("id",trainclass.getId());
					oR.setValue("code",  trainclass.getCode());
					oR.setValue("ccname",  trainclass.getName());
					oR.setValue("stuno", trainclass.getEmpCount(dao));//学员人数
					oR.setValue("state", trainclass.getStateText());
					if(isCloseFilter && !trainclass.getIsClose().equals(closeStateFilter.equals("0") ? false:true)){//结案状态过滤
						continue;
					}
					oR.setValue("isclose", trainclass.getIsClose() ? "1" : "0");				

					//课程可能关联培训申请表
					ApplyTrainPlanActiveTable applyTable=(ApplyTrainPlanActiveTable) trainclass.getTrainPlanActiveTable();
					if(applyTable !=null){
						oR.setValue("trainPlanActiveId",applyTable.getId());//表单编码 		
					}
					
					if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
						//oTable.addRow(oR);
						oDataRowList.add(oR);
					}
					total++;
				}	
			}else{//课程
				Set<Course> courseSet=plan.getAllCourseSet();
				List<Course> courseList=courseSet.stream().collect(Collectors.toList());

				//排序
				Comparator<Course> qComparator=null;

				//培训实施计划申请单编码
				/*if(request.getParameter("sidx").toString().equals("trainPlanActiveId")) {
				qComparator=new Comparator<Course>() {
					@Override
					public int compare(Course o1, Course o2) {
						if(o1.getTrainPlanActiveTable() != null && o2.getTrainPlanActiveTable() != null){
							return o1.getTrainPlanActiveTable().getId().compareTo(o2.getTrainPlanActiveTable().getId());
						}else{
							return 1;
						}
					}
				};
			}*/
				//课程名称
				if(request.getParameter("sidx").toString().equals("ccname")) {
					Function<Course, String> function=Course::getName;
					qComparator=Comparator.comparing(function);
				}
				//是否结案
				if(request.getParameter("sidx").toString().equals("isclose")) {
					Function<Course, Boolean> function=Course::getIsClose;
					qComparator=Comparator.comparing(function);
				}
				//发布状态
				if(request.getParameter("sidx").toString().equals("state")) {
					Function<Course, String> function=Course::getStateText;
					qComparator=Comparator.comparing(function);
				}

				String sortType=request.getParameter("sord");

				if(qComparator != null ){
					if(sortType.equals("desc")) {
						qComparator=qComparator.reversed();//降序
					}			
					courseList.sort(qComparator);
				}

				//表单编码查找过滤
				if (request.getParameter("trainPlanActiveId") != null&&!request.getParameter("trainPlanActiveId").isEmpty()) {

					courseList = courseList.stream()
							.filter(r -> r.getTrainPlanActiveTable()!= null && r.getTrainPlanActiveTable().getId().contains(request.getParameter("trainPlanActiveId")))
							.collect(Collectors.toList());
				}

				//课程名称过滤
				if (request.getParameter("projectName") != null&&!request.getParameter("projectName").isEmpty()) {

					courseList = courseList.stream()
							.filter(r -> r.getName().contains(request.getParameter("projectName")))
							.collect(Collectors.toList());
				}

				//结案状态过滤
				if (request.getParameter("closeState") != null && !request.getParameter("closeState").isEmpty() && !request.getParameter("closeState").equals("-1")) {
					courseList = courseList.stream()
							.filter(r -> r.getIsClose().equals(request.getParameter("closeState").equals("1")))
							.collect(Collectors.toList());
				}

				//发布状态过滤
				if (request.getParameter("state") != null && !request.getParameter("state").isEmpty() && !request.getParameter("state").equals("-1")) {
					courseList = courseList.stream()
							.filter(r -> r.getState().equals(request.getParameter("state").equals("1")?  TrainState.publish:  TrainState.nopublish))
							.collect(Collectors.toList());
				}


				for(int i=0; i<courseList.size();i++){
					DataRow oR = oTable.newRow();
					oR.setValue("planCode",plan.getCode());
					oR.setValue("plan",plan.getName());
					Course  course = courseList.get(i);
					oR.setValue("trainPlanActiveId","---");//表示未经过培训计划申请
					oR.setValue("id",course.getId());
					oR.setValue("code",  course.getCode());
					oR.setValue("ccname",  course.getName());
					oR.setValue("stuno", course.getCourseReportItem() == null ?"":course.getCourseReportItem().getInnumber());// course.getEmpCount(dao));//学员人数
					oR.setValue("state", course.getStateText().equals("0")? LangHelper.getMessage("4000_10"): LangHelper.getMessage("auto_1670"));
					oR.setValue("isclose", course.getIsClose() ? "1" : "0");	
					//课程可能关联培训申请表
					ApplyTrainPlanActiveTable applyTable=(ApplyTrainPlanActiveTable) course.getTrainPlanActiveTable();
					if(applyTable !=null){
						oR.setValue("trainPlanActiveId",applyTable.getId());//表单编码 		
					}
					if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
						//oTable.addRow(oR);
						oDataRowList.add(oR);
					}
					total++;
				}	
			}
		}


		return total;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryImpPlanItemsInPlan(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		List<DataRow> oDataRowList=new ArrayList<DataRow>();
		int total= queryImpPlanItemsInPlanInner(request, oDataRowList);
		
		for(DataRow row : oDataRowList){
			oTable.addRow(row);
		}

		return TableHelper.createJsonFromTable(request, oTable, total);	
	}

	public Integer queryImpPlanItemsInPlanInner(HttpServletRequest request, List<DataRow> oDataRowList) {
		DataTable oTable = TableHelper.CreateTable(request);
		int total=0;

		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);

 		
		List<TrainPlan> oTrainGoalList=new ArrayList<TrainPlan>();
		if(request.getParameter("planId") != null &&  !request.getParameter("planId").isEmpty()){
			TrainPlan plan = dao.findById(request.getParameter("planId"), TrainPlan.class);
			if(plan != null){
				oTrainGoalList.add(plan);
			}

		}else{
			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add(" Q.class= TrainPlan");
			oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
			String order=" order by Q.parent.id "; 
			oTrainGoalList = dao.findByHQL("from TrainPlan as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,TrainPlan.class);
		}
		
		for(TrainPlan plan : oTrainGoalList){

			Set<ImplementPlan> impPlanSets =plan.getImplmenPlanSet();

			List<ImplementPlan> impPlanLists=impPlanSets.stream().collect(Collectors.toList());


			//排序
			Comparator<ImplementPlan> qComparator=null;


			//编码
			if(request.getParameter("sidx").toString().equals("impPlanTableId")) {
				 
				qComparator=new Comparator<ImplementPlan>() {
					@Override
					public int compare(ImplementPlan o1, ImplementPlan o2) {
						return o1.getApplyImplementPlanTable().getId().compareTo(o2.getApplyImplementPlanTable().getId());
					}
				};
		 
		 
			}
			
			//制单时间
			if(request.getParameter("sidx").toString().equals("inittime")) {
				 
				qComparator=new Comparator<ImplementPlan>() {
					@Override
					public int compare(ImplementPlan o1, ImplementPlan o2) {
						return o1.getApplyImplementPlanTable().getInitTime().compareTo(o2.getApplyImplementPlanTable().getInitTime());
					}
				};
		 
			}
			
			//项目
			if(request.getParameter("sidx").toString().equals("item")) {
				 
				if(request.getParameter("sidx").toString().equals("item")) {
					Function<ImplementPlan, String> function=ImplementPlan::getName;
					qComparator=Comparator.comparing(function);
				}
		 
			}

			String sortType=request.getParameter("sord");

			if(qComparator != null ){
				if(sortType.equals("desc")) {
					qComparator=qComparator.reversed();//降序
				}			
				impPlanLists.sort(qComparator);
			}
    
			//项目名称
			if (request.getParameter("itemName") != null&&!request.getParameter("itemName").isEmpty()) {

				impPlanLists = impPlanLists.stream()
						.filter(r -> r.getName().contains(request.getParameter("itemName")))
						.collect(Collectors.toList());
			}
			
 
			//表单编码
			if (request.getParameter("impPlanActiveId") != null&&!request.getParameter("impPlanActiveId").isEmpty()) {

				impPlanLists = impPlanLists.stream()
						.filter(r -> r.getApplyImplementPlanTable().getId().contains(request.getParameter("impPlanActiveId")))
						.collect(Collectors.toList());
			}
			
			//制单人
			if (request.getParameter("creater") != null&&!request.getParameter("creater").isEmpty()) {


				List<String> empIdList= this.trainWebServer.getMediator().getAllEmployeeIDByName(request.getParameter("creater"));

				impPlanLists = impPlanLists.stream()
						.filter(r -> empIdList.contains(r.getApplyImplementPlanTable().getCreateTableEmployeeID()))
						.collect(Collectors.toList());
			}
      
		/*	//结案状态过滤
			if (request.getParameter("closeState") != null && !request.getParameter("closeState").isEmpty() && !request.getParameter("closeState").equals("-1")) {

				
				courseLists = courseLists.stream()
						.filter(r -> r.getIsClose().equals(request.getParameter("closeState").equals("1")))
						.collect(Collectors.toList());
			}
			
			//发布状态过滤
			if (request.getParameter("state") != null&&!request.getParameter("state").isEmpty() && !request.getParameter("state").equals("-1") ) {

				courseLists = courseLists.stream()
						.filter(r -> r.getStateText().contains(request.getParameter("state")))
						.collect(Collectors.toList());
			}*/

			long nowTime=CommonHelper.getNew().getTime();

			for (int i = 0; i <impPlanLists.size(); ++i) {

				ImplementPlan iter =impPlanLists.get(i);

				DataRow oRow = oTable.newRow(); 

				oRow.setValue("planCode",plan.getCode());
				oRow.setValue("plan",plan.getName());
				
				oRow.setValue("id",iter.getId());
				oRow.setValue("item", iter.getName());
				
				TableBasic itable =iter.getApplyImplementPlanTable();
				
				ApplyImplementPlanTable impPlanTable=dao.findById(itable.getId(), ApplyImplementPlanTable.class);
				if(impPlanTable != null){//培训拆解计划申请单
					oRow.setValue("tableType","0");
				}else{//培训拆解计划变更单
					oRow.setValue("tableType","1");
				}
				
				oRow.setValue("impPlanTableId",itable.getId());
				Employee employee = dao.findById(itable.getCreateTableEmployeeID() , Employee.class);
    			oRow.setValue("applyName", employee.getName());
    			oRow.setValue("departmentName", (employee.getDepartment() == null) ? "" : employee.getDepartment().getName());//添加管理员账号创建表单时部门为空判断
    			oRow.setValue("inittime",   itable.getInitTime().toString() );
				
				String state=iter.getEffectCourseSet().size() >0 || iter.getEffectTrainClassSet().size() > 0 ? "1" : "0";		
				oRow.setValue("mgrstate",state);

				String inames="";
				String ieIds="";
				if(iter.getImplementersSet() != null){

					for(Employee emp : iter.getImplementersSet()){

						if(!inames.equals("")){
							inames +=";"+emp.getName();
							ieIds += ";" +emp.getId();
						}else{
							inames =emp.getName();
							ieIds =  emp.getId();
						}
					}
				}
				oRow.setValue("implementers",inames);

				String tnames="";
				String teIds="";
				if(iter.getTraineesSet() != null){

					for(Employee emp : iter.getTraineesSet()){

						if(!tnames.equals("")){
							tnames +=";"+emp.getName();
							teIds += ";" +emp.getId();
						}else{
							tnames =emp.getName();
							teIds =  emp.getId();
						}
					}
				}
				oRow.setValue("trainees",tnames);
				
				oRow.setValue("implementers",inames);

				String tDepnames="";
 				if(iter.getTraineesDepSet() != null){

					for(Department dep : iter.getTraineesDepSet()){

						if(!tDepnames.equals("")){
							tDepnames +=";"+dep.getName();
 						}else{
 							tDepnames =dep.getName();
 						}
					}
				}
				oRow.setValue("traineesdep",tDepnames);
			 
				if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
 
					
					//课程数
					oRow.setValue("courseNum", iter.getEffectCourseSet() != null ? iter.getEffectCourseSet().size() : 0);
					//班级数
					oRow.setValue("trainClassNum", iter.getEffectTrainClassSet() != null ? iter.getEffectTrainClassSet().size() : 0);
					//培训计划实施表单数
					oRow.setValue("planActiveTableNum", iter.getTableSet() != null ? iter.getTableSet().size() : 0);
  					
					//逾期状态 
					boolean overDueState=false;
					//实施班级、课程总数
					int planItems=0;
					//结案班级、课程总数
					int closedPlansItem=0;
					//学习人数
					int currentStuNum=0;
					
					boolean currentItemsClosed= true;//当前项目是否结案

					for(Course course : iter.getEffectCourseSet()){

						planItems++;
						currentStuNum += course.getEmpCount(dao);

						if(course.getIsClose()){
							closedPlansItem++;
						}else{
							currentItemsClosed=false;
						}

					}

					for(TrainClass trainclass : iter.getEffectTrainClassSet()){

						planItems++;
						currentStuNum += trainclass.getEmpCount(dao);
						if(trainclass.getIsClose()){
							closedPlansItem++;
						}else{
							currentItemsClosed=false;
						}

					}

					Timestamp endTime= iter.getPlan().getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(iter.getPlan().getEnd(), 1,0):null;
					boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
					if(timeOver && !currentItemsClosed){//计划时间已到期，项目中存在未结案的课程或班级
						overDueState=true;
					}
					
					oRow.setValue("overDueState", overDueState ? "1" : "0");
					oRow.setValue("planItems", planItems);
					oRow.setValue("closedItems", closedPlansItem);
					oRow.setValue("currentStuNum", currentStuNum);	
					
					oDataRowList.add(oRow);
				}
				total++;
			}
			
		}

		return total;	
	}
	
	
	public Integer queryTrainPlanActiveListInTableInner(HttpServletRequest request,List<DataRow> oDataRowList) {
		DataTable oTable = TableHelper.CreateTable(request);
		int total=0;

		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);

		List<ApplyTrainPlanActiveTable> activePlanList=new ArrayList<ApplyTrainPlanActiveTable>();
		String parentType="plan";//查询培训计划实施单对应的计划类型，plan:培训计划，impPlan:拆解计划

		if(request.getParameter("planId") != null &&  !request.getParameter("planId").isEmpty() ||
				request.getParameter("itemId") != null &&  !request.getParameter("itemId").isEmpty()){

			Set<ApplyTrainPlanActiveTable> activePlanSets= new HashSet<ApplyTrainPlanActiveTable>();

			if(request.getParameter("planId") != null && !request.getParameter("planId").isEmpty()){
				TrainPlan plan = dao.findById(request.getParameter("planId"), TrainPlan.class);
				if(plan != null){
					activePlanSets =plan.getTableSet();
				}
			}

			if(request.getParameter("itemId") != null && !request.getParameter("itemId").isEmpty()){
				ImplementPlan impPlan = dao.findById(request.getParameter("itemId"), ImplementPlan.class);
				if(impPlan != null){
					activePlanSets =impPlan.getTableSet();
				}
				parentType="impPlan";
			}    

			if(activePlanSets != null){
				activePlanList=activePlanSets.stream().collect(Collectors.toList());
			}

		}else{


			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add("Q.state  =" +  String.valueOf( TableState.OK.value ));

			String order="";

			if(request.getParameter("tableType") != null && request.getParameter("tableType").equals("fromImpItem")){
				oFitlerList.add("Q.trainPlan !=null ");
				parentType="impPlan";
				order=" order by Q.trainPlan.id "; 
			}else{
				oFitlerList.add("Q.trainPlan !=null ");
				order=" order by Q.trainPlan.id "; 
			}
			List<ApplyTrainPlanActiveTable> oTrainGoalList = dao.findByHQL("from ApplyTrainPlanActiveTable as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,ApplyTrainPlanActiveTable.class);
			activePlanList=oTrainGoalList.stream().collect(Collectors.toList());			

		}

		//排序
		Comparator<ApplyTrainPlanActiveTable> qComparator=null;

		//培训计划实施申请单编码
		if(request.getParameter("sidx").toString().equals("id")) {
			Function<ApplyTrainPlanActiveTable, String> function=ApplyTrainPlanActiveTable::getId;
			qComparator=Comparator.comparing(function);
		}
		if(request.getParameter("sidx").toString().equals("activeid")) {
			Function<ApplyTrainPlanActiveTable, String> function=ApplyTrainPlanActiveTable::getId;
			qComparator=Comparator.comparing(function);
		}
		//制单时间
		if(request.getParameter("sidx").toString().equals("inittime")) {
			Function<ApplyTrainPlanActiveTable, Timestamp> function=ApplyTrainPlanActiveTable::getInitTime;
			qComparator=Comparator.comparing(function);
		}

		String sortType=request.getParameter("sord");

		if(qComparator != null ){
			if(sortType.equals("desc")) {
				qComparator=qComparator.reversed();//降序
			}			
			activePlanList.sort(qComparator);
		}else {
			Function<ApplyTrainPlanActiveTable, Timestamp> function=ApplyTrainPlanActiveTable::getInitTime;
			qComparator=Comparator.comparing(function);
			qComparator=qComparator.reversed();
			activePlanList.sort(qComparator);
		}


		//表单编码查找过滤
		if (request.getParameter("trainPlanActiveId") != null&&!request.getParameter("trainPlanActiveId").isEmpty()) {

			activePlanList = activePlanList.stream()
					.filter(r ->  r.getId().contains(request.getParameter("trainPlanActiveId")))
					.collect(Collectors.toList());
		}

		//表单创建人过滤
		if (request.getParameter("creater") != null&&!request.getParameter("creater").isEmpty()) {

			List<String> empIdList= this.trainWebServer.getMediator().getAllEmployeeIDByName(request.getParameter("creater"));

			activePlanList = activePlanList.stream()
					.filter(r -> empIdList.contains(r.getCreateTableEmployeeID()))
					.collect(Collectors.toList());
		}
		 
		//是否有子节点的过滤条件
		boolean  hasSubFilter=request.getParameter("hasSubFilterObj") != null && request.getParameter("hasSubFilterObj").equals("true") ? true :false;
		JSONObject exportTableParames=request.getParameter("exportTableParames") != null ? 
				JSON.parseObject(request.getParameter("exportTableParames")) : new JSONObject();
		
	   List<ApplyTrainPlanActiveTable> filterActivePlanList=new ArrayList<ApplyTrainPlanActiveTable>();
		if(hasSubFilter){
			//过滤培训计划下的培训项目表
			for (ApplyTrainPlanActiveTable  tb :activePlanList) {
				//培训项目表
				Map<String, Object> planRequestMap=new HashMap<>();
				planRequestMap.put("tableid",  tb.getId());
				JSONObject target=JSON.parseObject((String) exportTableParames.get("target"));
				planRequestMap.put("querycolumn",  target.get("querycolumn"));
				planRequestMap.put("idcolumn",  target.get("idcolumn"));

				List<DataRow> dataRow= new ArrayList<DataRow>();
				int totalChild=queryProjectsInActivePlanInner(new ParameterRequestWrapper(request, planRequestMap),dataRow);

				if( totalChild>0){//没有子项目的情况不考虑培训项目的过滤条件
					filterActivePlanList.add(tb);
				}
			}
		}else{
			filterActivePlanList=activePlanList.stream().collect(Collectors.toList());
		}
		
		for (int i = 0; i < filterActivePlanList.size(); ++i) {

			ApplyTrainPlanActiveTable activeTable =filterActivePlanList.get(i);

			DataRow oRow = oTable.newRow(); 

			if(parentType.equals("impPlan")){
				oRow.setValue("item", activeTable.getTrainPlan() != null ? activeTable.getTrainPlan().getName() : ""); 
			}else{
				oRow.setValue("planCode", activeTable.getTrainPlan() != null ? activeTable.getTrainPlan().getCode() : ""); 
				oRow.setValue("plan", activeTable.getTrainPlan() != null ? activeTable.getTrainPlan().getName() : ""); 
			}



			oRow.setValue("id", activeTable.getId() ); 
			oRow.setValue("activeid", activeTable.getId() ); 
			oRow.setValue("statecode",activeTable.getState().value);
			oRow.setValue("state",activeTable.getStateText());
			Employee employee = dao.findById(activeTable.getCreateTableEmployeeID() , Employee.class);
			oRow.setValue("name", employee.getName());
			oRow.setValue("departmentname", (employee.getDepartment() == null) ? "" : employee.getDepartment().getName());//添加管理员账号创建表单时部门为空判断
			oRow.setValue("inittime",   activeTable.getInitTime().toString() );

			if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
//				oTable.addRow(oRow);
				oDataRowList.add(oRow);
			}
			total++;
		}

		return total;	
	}
	
	public Integer queryProjectsInActivePlanInner(HttpServletRequest request , List<DataRow> oDataRowList) {
		DataTable oTable = TableHelper.CreateTable(request);
		int total=0;

		int nStartIndex = TableHelper.parseStartIndex(request );
		int nRowsCount =TableHelper.parseRows(request);

		List<ApplyTrainPlanActiveTable> oGoalList=new ArrayList<ApplyTrainPlanActiveTable>();

		if(request.getParameter("tableid") != null &&  !request.getParameter("tableid").isEmpty()){

			ApplyTrainPlanActiveTable activeTable = dao.findById(request.getParameter("tableid"), ApplyTrainPlanActiveTable.class);

			if(activeTable != null){
				oGoalList.add(activeTable);
			}

		}else{


			List<String> oFitlerList = new ArrayList<String>();
			oFitlerList.add("Q.state  =" +  String.valueOf( TableState.OK.value ));

			String order="";
			List<ApplyTrainPlanActiveTable> oTrainGoalList = dao.findByHQL("from ApplyTrainPlanActiveTable as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,ApplyTrainPlanActiveTable.class);
			oGoalList=oTrainGoalList.stream().collect(Collectors.toList());			

		}

		for(ApplyTrainPlanActiveTable activeTable : oGoalList){

			List<Course> courseSets =activeTable.getCourseList();

			List<Course> courseLists=courseSets.stream().collect(Collectors.toList());
			
			List<TrainClass> trainClassSets =activeTable.getTrainClassList();

			List<TrainClass> trainClassLists= trainClassSets != null ? trainClassSets.stream().collect(Collectors.toList()) : new ArrayList<TrainClass>();


			//排序
			/*	Comparator<Course> qComparator=null;


			//制单时间
			if(request.getParameter("sidx").toString().equals("inittime")) {
				Function<ApplyTrainPlanActiveTable, Timestamp> function=ApplyTrainPlanActiveTable::getInitTime;
				qComparator=Comparator.comparing(function);
			}

			String sortType=request.getParameter("sord");

			if(qComparator != null ){
				if(sortType.equals("desc")) {
					qComparator=qComparator.reversed();//降序
				}			
				courseLists.sort(qComparator);
			}
			 */

			//名称过滤
			if (request.getParameter("projectName") != null&&!request.getParameter("projectName").isEmpty()) {

				courseLists = courseLists.stream()
						.filter(r -> r.getName().contains(request.getParameter("projectName")))
						.collect(Collectors.toList());
				
				trainClassLists = trainClassLists.stream()
						.filter(r -> r.getName().contains(request.getParameter("projectName")))
						.collect(Collectors.toList());
			}

			//结案状态过滤
			if (request.getParameter("closeState") != null && !request.getParameter("closeState").isEmpty() && !request.getParameter("closeState").equals("-1")) {


				courseLists = courseLists.stream()
						.filter(r -> r.getIsClose().equals(request.getParameter("closeState").equals("1")))
						.collect(Collectors.toList());
				
				trainClassLists = trainClassLists.stream()
						.filter(r -> r.getIsClose().equals(request.getParameter("closeState").equals("1")))
						.collect(Collectors.toList());
				
			}

			//发布状态过滤
			if (request.getParameter("state") != null&&!request.getParameter("state").isEmpty() && !request.getParameter("state").equals("-1") ) {

				courseLists = courseLists.stream()
						.filter(r -> r.getStateText().contains(request.getParameter("state")))
						.collect(Collectors.toList());
								
				trainClassLists = trainClassLists.stream()
						.filter(r ->{
							String stateText="";
							if(request.getParameter("state").equals("0")) {
								stateText=LangHelper.getMessage("4000_10");
							 }else {
								stateText=LangHelper.getMessage("auto_1670");
							}
							return r.getStateText().equals(stateText);
						} )
						.collect(Collectors.toList());
			}



			for (int i = 0; i <courseLists.size(); ++i) {

				Course course =courseLists.get(i);

				DataRow oRow = oTable.newRow(); 
				oRow.setValue("tableid", activeTable.getId()); 
				oRow.setValue("id", course.getId()); 
				oRow.setValue("cctype", "0"); 
				oRow.setValue("code", course.getCode()); 
				oRow.setValue("ccname", course.getName());
				oRow.setValue("isclose", course.getIsClose());

				oRow.setValue("stuno", course.getCourseReportItem() == null ?"":course.getCourseReportItem().getInnumber());// course.getEmpCount(dao));//学员人数
				oRow.setValue("state", course.getStateText().equals("0")? LangHelper.getMessage("4000_10"): LangHelper.getMessage("auto_1670"));
				oRow.setValue("isclose", course.getIsClose() ? "1" : "0");


				if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
					oDataRowList.add(oRow);
				}
				total++;
			}
			
			for (int i = 0; i <trainClassLists.size(); ++i) {

				TrainClass course =trainClassLists.get(i);

				DataRow oRow = oTable.newRow(); 
				oRow.setValue("tableid", activeTable.getId()); 
				oRow.setValue("id", course.getId()); 
				oRow.setValue("cctype", "0"); 
				oRow.setValue("code", course.getCode()); 
				oRow.setValue("ccname", course.getName());
				oRow.setValue("isclose", course.getIsClose());

				oRow.setValue("stuno", course.getEmployeeMemberSize(dao));//学员人数
				oRow.setValue("state", course.getStateText());
				oRow.setValue("isclose", course.getIsClose() ? "1" : "0");


				if(total >= nStartIndex && total< nStartIndex+nRowsCount ){	 
					oDataRowList.add(oRow);
				}
				total++;
			}

		}

		return  total;	
	}
	
	/**导出培训计划统计情况表
	 * @param request
	 * @return
	 */
	public void exportTrainPlanSituationFormInner(HttpServletRequest request ,Map<String, Object> dataMap ) {
		
		//表单级数
		String tableLayerStr = request.getParameter("tableLayer");
		if( tableLayerStr != null && tableLayerStr.equals("train_plan_check_level2")) {
			tableLayerStr = "2";
		}
		
		int tableLayer= tableLayerStr != null ? Integer.parseInt(tableLayerStr) :1;
		
		JSONObject exportTableParames=request.getParameter("exportTableParames") != null ? 
				JSON.parseObject(request.getParameter("exportTableParames")) : new JSONObject();
		
		int nTotalCount = 0;
 		List<TableBasic> oTrainPlanTableList = new ArrayList<TableBasic>();
		
		List<Map<String, Object>> projectTableList = new ArrayList<Map<String, Object>>();//培训计划表
		nTotalCount=queryTrainPlanListInTableInner(request,oTrainPlanTableList);
		
 		List<TableBasic> filterOTableList = new ArrayList<TableBasic>();
		
		//是否有子节点的过滤条件
		boolean  hasSubFilter=request.getParameter("hasSubFilter") != null && request.getParameter("hasSubFilter").equals("true") ? true :false;

		if(hasSubFilter){
			//过滤培训计划下的培训项目表
			//过滤培训计划下的培训项目表
			for (TableBasic  tb :oTrainPlanTableList) {
				//培训项目表
				ApplyTrainPlanTable table = (ApplyTrainPlanTable)tb;

				Map<String, Object> planRequestMap=new HashMap<>();
				planRequestMap.put("projectid",  table != null && table.getProjectPlan() != null ? table.getProjectPlan().getId() : "");
				JSONObject planObject=JSON.parseObject((String) exportTableParames.get("plan"));
				planRequestMap.put("querycolumn",  planObject.get("querycolumn"));
				planRequestMap.put("idcolumn",  planObject.get("idcolumn"));

				List<DataRow> dataRow= new ArrayList<DataRow>();
				int total=queryActivePlanReportListInner(new ParameterRequestWrapper(request, planRequestMap),dataRow);

				if( total>0){//没有子项目的情况不考虑培训项目的过滤条件
					filterOTableList.add(tb);
				}



			}
		}else{
			filterOTableList=oTrainPlanTableList.stream().collect(Collectors.toList());
		}		
		

		for (TableBasic  tb :filterOTableList) {
			
			//一级 培训计划表
			Map<String, Object> map = new HashMap<String, Object>();  
			
			ApplyTrainPlanTable table = (ApplyTrainPlanTable)tb;
			String trainPlanName =  table != null && table.getProjectPlan() != null ? table.getProjectPlan().getName() : "";
			map.put("projectName", trainPlanName);
			map.put("projectCode", table.getId());
			Employee employee = dao.findById(tb.getCreateTableEmployeeID() , Employee.class);
			map.put("projectCreater", employee.getName());
			map.put("projectCreaterDep", (employee.getDepartment() == null) ? "" : employee.getDepartment().getName());
			map.put("projectInitTime", table.getInitTime().toString());
			
			map.put("depType", table != null && table.getProjectPlan() != null ? table.getProjectPlan().getDepType().equals("0") ? LangHelper.getMessage("z_0181"):LangHelper.getMessage("z_0182")  : "" ); 
			map.put("department", table != null && table.getProjectPlan() != null &&  table.getProjectPlan().getBelongDep() != null ? table.getProjectPlan().getBelongDep().getName() : "---" ); 
			map.put("remark", table != null ? table.getRemark() : "" ); 
			
			List<WFSignLog> wflogList=tb.getSignlist();
			Map<String,String> signOperUrlMap=new HashMap<String,String>();
			Map<String,String> signOperIDMap=new HashMap<String,String>();

			if(wflogList != null) {		 
				
				Map<String,String> targetOperResult=new HashMap<String,String>();
				targetOperResult.put(LangHelper.getMessage("auto_1519"), LangHelper.getMessage("applyto"));//制单
				targetOperResult.put(LangHelper.getMessage("z_0286"), LangHelper.getMessage("agree"));//核准
				targetOperResult.put(LangHelper.getMessage("z_0287"), LangHelper.getMessage("agree"));//审查
				 
				
				for(WFSignLog log :wflogList) {
					if(targetOperResult.keySet().contains(log.getActionNodeTitle()) &&  log.getDealResult() != null &&
							LangHelper.getMessage(log.getDealResult()).equals(targetOperResult.get(log.getActionNodeTitle()))) {
						signOperUrlMap.put(log.getActionNodeTitle(),log.getSignUrl());
						signOperIDMap.put(log.getActionNodeTitle(),log.getSignEmployeeId());
					}
				}
				
			}
			
			map.put("creator", signOperUrlMap.get(LangHelper.getMessage("auto_1519")) ); 
			map.put("creatorid", signOperIDMap.get(LangHelper.getMessage("auto_1519")) ); 
			
			map.put("approver", signOperUrlMap.get(LangHelper.getMessage("z_0286")) ); 
			map.put("approverid", signOperIDMap.get(LangHelper.getMessage("z_0286")) ); 
			
			map.put("examiner", signOperUrlMap.get(LangHelper.getMessage("z_0287")) ); 
			map.put("examinerid", signOperIDMap.get(LangHelper.getMessage("z_0287")) ); 
			
			//总项目数
			int planNums=table != null && table.getProjectPlan() != null ? table.getProjectPlan().getChildrenList().size() : 0;
			//逾期项目数
			int overDuePlans=0;
			//实施课程/班级数（课程、班级）
			int planItems=0;
			//结案课程/班级数
			int closedPlansItem=0;
			//总计划人数
			int planStuNums=0;
			//总学习人数
			int currentStuNums=0;
			
			long nowTime=CommonHelper.getNew().getTime();
			
			if( table != null && table.getProjectPlan() != null ){
				for(TrainPlan plan : table.getProjectPlan().getChildrenList()){
					if(plan != null){

						planStuNums += plan.getNumber() ;
						
						boolean currentItemsClosed= true;//当前项目是否结案
						
						for(Course course : plan.getAllCourseSet()){

							planItems++;
							currentStuNums += course.getEmpCount(dao);
							
							if(course.getIsClose()){
								closedPlansItem++;
							}else{
								currentItemsClosed=false;
							}

						}

						for(TrainClass trainclass : plan.getAllTrainClassSet()){

							planItems++;
							currentStuNums += trainclass.getEmpCount(dao);
							if(trainclass.getIsClose()){
								closedPlansItem++;
							}else{
								currentItemsClosed=false;
							}

						}
						
						Timestamp endTime= plan.getEnd()!= null ? CommonHelper.getMonthZeroTimeStamp(plan.getEnd(), 1,0):null;
						boolean timeOver=endTime == null ? false :  endTime.getTime() < nowTime ;//标识培训计划结束时间是否到达
						if(timeOver && !currentItemsClosed){//计划时间已到期，项目中存在未结案的课程或班级
							overDuePlans++;
						}
						
					}

				}
			}
			
			
			map.put("planNums", planNums );//总培训项目数 			
			map.put("overDuePlanNums",overDuePlans); //逾期培训项目数
			map.put("planItems",planItems); //实施课程/班级数
			map.put("closedPlanItems",closedPlansItem); //结案课程/班级数
			map.put("planStuNums", planStuNums); //总计划人数
			map.put("currentStuNums",currentStuNums ); //总学习人数
			
			if(tableLayer > 1){

				//二级 培训项目表
				List<Map<String, Object>> planTable = new ArrayList<Map<String, Object>>();//培训项目表	
				Map<String, Object> planRequestMap=new HashMap<>();
				planRequestMap.put("projectid",  table != null && table.getProjectPlan() != null ? table.getProjectPlan().getId() : "");
				JSONObject planObject=JSON.parseObject((String) exportTableParames.get("plan"));
				planRequestMap.put("querycolumn",  planObject.get("querycolumn"));
				planRequestMap.put("idcolumn",  planObject.get("idcolumn"));

				List<DataRow> dataRow= new ArrayList<DataRow>();
				int total=queryActivePlanReportListInner(new ParameterRequestWrapper(request, planRequestMap),dataRow);		

				for (DataRow row : dataRow) {  

					Map<String, Object> iplanMap = new HashMap<String, Object>();  

					iplanMap.put("code", row.getValue("code"));
					iplanMap.put("name", row.getValue("name"));
					iplanMap.put("trainCategory",row.getValue("trainCategory")!= null ?  CommonHelper.getTrainPlanClassificationLang(row.getValue("trainCategory").toString()) : "");//培训项目类型
					iplanMap.put("goal", row.getValue("goal"));
					iplanMap.put("classification", row.getValue("classification"));		
					iplanMap.put("trainflock", row.getValue("trainflock"));
					iplanMap.put("parentCode", row.getValue("parentCode"));
					iplanMap.put("mgrstate",row.getValue("mgrstate")!= null ? row.getValue("mgrstate").toString().equals("0")? ""+LangHelper.getMessage("auto_1722")+"":""+LangHelper.getMessage("auto_1724")+"" : "");//实施状态
					iplanMap.put("trainClassNum",row.getValue("trainClassNum"));
					iplanMap.put("courseNum", row.getValue("courseNum"));
					iplanMap.put("impPlanItemNum", row.getValue("impPlanItemNum"));
					iplanMap.put("planActiveTableNum",row.getValue("planActiveTableNum"));
					iplanMap.put("evaluation", row.getValue("evaluation"));
					iplanMap.put("traintype", CommonHelper.getTrainPlanTypeLang(row.getValue("traintype")!= null ? row.getValue("traintype").toString() : ""));//培训方式
					iplanMap.put("lecturer", row.getValue("lecturer"));
					iplanMap.put("lessonPre", row.getValue("lessonPre"));
					iplanMap.put("start", row.getValue("start"));
					iplanMap.put("end", row.getValue("end"));
					iplanMap.put("studentnumber", row.getValue("studentnumber"));
					iplanMap.put("hours", row.getValue("hours"));
					iplanMap.put("interOrExterTrain",CommonHelper.getTrainPlanInterOrExterLang(row.getValue("interOrExterTrain")!= null ? row.getValue("interOrExterTrain").toString() : ""));//内/外训
					iplanMap.put("cost", row.getValue("cost"));
					iplanMap.put("address", row.getValue("address"));
					iplanMap.put("organizer",row.getValue("organizer"));
					iplanMap.put("supervisor", row.getValue("supervisor"));
					iplanMap.put("postname", row.getValue("postname"));
					iplanMap.put("createTime", row.getValue("createTime"));
					
					iplanMap.put("overDueState", row.getValue("overDueState").equals("1") ? LangHelper.getMessage("auto_676"): LangHelper.getMessage("auto_677"));
					iplanMap.put("planItems", row.getValue("planItems"));
					iplanMap.put("closedItems", row.getValue("closedItems"));
					iplanMap.put("currentStuNum", row.getValue("currentStuNum"));
					
					iplanMap.put("remark", row.getValue("remark"));
					
					if(tableLayer > 2){
						//三级 班级、课程表、拆解计划项目表、培训计划实施申请表
						
						//班级表-培训项目
						List<Map<String, Object>> trainClassTable = new ArrayList<Map<String, Object>>();//班级表-培训项目
						Map<String, Object> classRequestMap=new HashMap<>();
						classRequestMap.put("planId",  row.getValue("id"));
						JSONObject classObject=JSON.parseObject((String) exportTableParames.get("trainClass"));
						classRequestMap.put("querycolumn",  classObject.get("querycolumn"));
						classRequestMap.put("idcolumn",  classObject.get("idcolumn"));
						classRequestMap.put("type", "class");
						List<DataRow> classDataRow= new ArrayList<DataRow>();
						int classTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, classRequestMap),classDataRow);		

						for (DataRow classRow : classDataRow) {  

							Map<String, Object> itrainClassMap = new HashMap<String, Object>();  
							itrainClassMap.put("tableId", classRow.getValue("trainPlanActiveId"));
							itrainClassMap.put("name", classRow.getValue("ccname"));
							itrainClassMap.put("isClosed",classRow.getValue("isclose")!= null ? classRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
							itrainClassMap.put("stuNo", classRow.getValue("stuno"));
							itrainClassMap.put("state", classRow.getValue("state"));	
							itrainClassMap.put("code", classRow.getValue("code"));		

							trainClassTable.add(itrainClassMap);
						}  
						if(trainClassTable.size() > 0){
							iplanMap.put("trainClassTable", trainClassTable);
						}
						
						//课程表-培训项目
						List<Map<String, Object>> courseTable = new ArrayList<Map<String, Object>>();
						Map<String, Object> courseRequestMap=new HashMap<>();
						courseRequestMap.put("planId",  row.getValue("id"));
						JSONObject courseObject=JSON.parseObject((String) exportTableParames.get("course"));
						courseRequestMap.put("querycolumn",  courseObject.get("querycolumn"));
						courseRequestMap.put("idcolumn",  courseObject.get("idcolumn"));
						courseRequestMap.put("type", "course");
						List<DataRow> courseDataRow= new ArrayList<DataRow>();
						int courseTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, courseRequestMap),courseDataRow);		

						for (DataRow classRow : courseDataRow) {  

							Map<String, Object> iCourseMap = new HashMap<String, Object>();  
							iCourseMap.put("tableId", classRow.getValue("trainPlanActiveId"));
							iCourseMap.put("name", classRow.getValue("ccname"));
							iCourseMap.put("isClosed",classRow.getValue("isclose")!= null ? classRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
							iCourseMap.put("stuNo", classRow.getValue("stuno"));
							iCourseMap.put("state", classRow.getValue("state"));					
							iCourseMap.put("code", classRow.getValue("code"));	
							courseTable.add(iCourseMap);
						}  
						if(courseTable.size() > 0){
							iplanMap.put("courseTable", courseTable);
						}
						//拆解计划项目表-培训项目
						List<Map<String, Object>> itemTable = new ArrayList<Map<String, Object>>();
						Map<String, Object> itemRequestMap=new HashMap<>();
						itemRequestMap.put("planId",  row.getValue("id"));
						JSONObject itemObject=JSON.parseObject((String) exportTableParames.get("item"));
						itemRequestMap.put("querycolumn",  itemObject.get("querycolumn"));
						itemRequestMap.put("idcolumn",  itemObject.get("idcolumn"));
						List<DataRow> itemDataRow= new ArrayList<DataRow>();
						int itemTotal=queryImpPlanItemsInPlanInner(new ParameterRequestWrapper(request, itemRequestMap),itemDataRow);			
						
						for (DataRow itemRow : itemDataRow) {  

							Map<String, Object> itemTableMap = new HashMap<String, Object>();  
							itemTableMap.put("tableId", itemRow.getValue("impPlanTableId"));
							itemTableMap.put("name", itemRow.getValue("item"));
							itemTableMap.put("creater", itemRow.getValue("applyName"));
							itemTableMap.put("createrDep", itemRow.getValue("departmentName"));
							itemTableMap.put("initTime", itemRow.getValue("inittime"));
							itemTableMap.put("state",itemRow.getValue("mgrstate")!= null ? itemRow.getValue("mgrstate").toString().equals("0")? ""+LangHelper.getMessage("auto_1722")+"":""+LangHelper.getMessage("auto_1724")+"" : "");//实施状态							
							itemTableMap.put("implementers", itemRow.getValue("implementers"));
							itemTableMap.put("trainees", itemRow.getValue("trainees"));
							itemTableMap.put("traineesdep", itemRow.getValue("traineesdep"));
							
							itemTableMap.put("trainClassNum", itemRow.getValue("trainClassNum"));
							itemTableMap.put("courseNum", itemRow.getValue("courseNum"));
							itemTableMap.put("planActiveTableNum", itemRow.getValue("planActiveTableNum"));
							itemTableMap.put("overDueState", itemRow.getValue("overDueState").equals("1") ? LangHelper.getMessage("auto_676"): LangHelper.getMessage("auto_677"));
							itemTableMap.put("planItems", itemRow.getValue("planItems"));
							itemTableMap.put("closedItems", itemRow.getValue("closedItems"));
							itemTableMap.put("currentStuNum", itemRow.getValue("currentStuNum"));
							
							
							//四级-培训计划实施申请单-培训项目
							if(tableLayer >3){
								
								//班级表-拆解计划项目
								List<Map<String, Object>> itemTrainClassTable = new ArrayList<Map<String, Object>>();
								Map<String, Object> itemTrainClassRequestMap=new HashMap<>();
								itemTrainClassRequestMap.put("planId",   itemRow.getValue("id"));
								JSONObject itemTrainClassObject=JSON.parseObject((String) exportTableParames.get("trainClass"));
								itemTrainClassRequestMap.put("querycolumn",  itemTrainClassObject.get("querycolumn"));
								itemTrainClassRequestMap.put("idcolumn",  itemTrainClassObject.get("idcolumn"));
								itemTrainClassRequestMap.put("type", "class");
								List<DataRow> itemTrainClassDataRow= new ArrayList<DataRow>();
								int itemTrainClassTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, itemTrainClassRequestMap),itemTrainClassDataRow);		

								for (DataRow itemTrainClassRow : itemTrainClassDataRow) {  

									Map<String, Object> itrainClassMap = new HashMap<String, Object>();  
									itrainClassMap.put("tableId", itemTrainClassRow.getValue("trainPlanActiveId"));
									itrainClassMap.put("name", itemTrainClassRow.getValue("ccname"));
									itrainClassMap.put("isClosed",itemTrainClassRow.getValue("isclose")!= null ? itemTrainClassRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
									itrainClassMap.put("stuNo", itemTrainClassRow.getValue("stuno"));
									itrainClassMap.put("state", itemTrainClassRow.getValue("state"));					
									itrainClassMap.put("code", itemTrainClassRow.getValue("code"));	
									itemTrainClassTable.add(itrainClassMap);
								}  
								if(itemTrainClassTable.size() > 0){
									itemTableMap.put("itemTrainClassTable", itemTrainClassTable);
								}
								//课程表-拆解计划项目
								List<Map<String, Object>> itemCourseTable = new ArrayList<Map<String, Object>>();
								Map<String, Object> itemCourseRequestMap=new HashMap<>();
								itemCourseRequestMap.put("planId",  itemRow.getValue("id"));
								JSONObject itemCourseObject=JSON.parseObject((String) exportTableParames.get("course"));
								itemCourseRequestMap.put("querycolumn",  itemCourseObject.get("querycolumn"));
								itemCourseRequestMap.put("idcolumn",  itemCourseObject.get("idcolumn"));
								itemCourseRequestMap.put("type", "course");
								List<DataRow> itemCourseDataRow= new ArrayList<DataRow>();
								int itemCourseTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, itemCourseRequestMap),itemCourseDataRow);		

								for (DataRow itemCourseRow : itemCourseDataRow) {  

									Map<String, Object> iCourseMap = new HashMap<String, Object>();  
									iCourseMap.put("tableId", itemCourseRow.getValue("trainPlanActiveId"));
									iCourseMap.put("name", itemCourseRow.getValue("ccname"));
									iCourseMap.put("isClosed",itemCourseRow.getValue("isclose")!= null ? itemCourseRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
									iCourseMap.put("stuNo", itemCourseRow.getValue("stuno"));
									iCourseMap.put("state", itemCourseRow.getValue("state"));		
									iCourseMap.put("code", itemCourseRow.getValue("code"));	

									itemCourseTable.add(iCourseMap);
								}  
								if(itemCourseTable.size() > 0){
									itemTableMap.put("itemCourseTable", itemCourseTable);
								}

								List<Map<String, Object>> itemActiveTable = new ArrayList<Map<String, Object>>();//培训计划实施申请单-培训项目
								
								Map<String, Object> itemActiveRequestMap=new HashMap<>();
								itemActiveRequestMap.put("itemId",  itemRow.getValue("id"));
								JSONObject itemActiveObject=JSON.parseObject((String) exportTableParames.get("itemActive"));
								itemActiveRequestMap.put("querycolumn",  itemActiveObject.get("querycolumn"));
								itemActiveRequestMap.put("idcolumn",  itemActiveObject.get("idcolumn"));
								List<DataRow> itemActiveDataRow= new ArrayList<DataRow>();
								int itemActiveTotal=queryTrainPlanActiveListInTableInner(new ParameterRequestWrapper(request, itemActiveRequestMap),itemActiveDataRow);			
								
								
								for (DataRow itemActiveRow : itemActiveDataRow) {  

									Map<String, Object> itemActiveTableMap = new HashMap<String, Object>();  
									itemActiveTableMap.put("tableId", itemActiveRow.getValue("activeid"));
									itemActiveTableMap.put("creater", itemActiveRow.getValue("name"));
									itemActiveTableMap.put("createrDep", itemActiveRow.getValue("departmentname"));
									itemActiveTableMap.put("initTime", itemActiveRow.getValue("inittime"));								

									//五级-实施班级/课程-培训计划实施申请单
									if(tableLayer >4){
										
										List<Map<String, Object>> itemTargetTable = new ArrayList<Map<String, Object>>();//实施班级/课程-培训计划实施申请单
										Map<String, Object> itemTargetRequestMap=new HashMap<>();
										itemTargetRequestMap.put("tableid",  itemActiveRow.getValue("activeid"));
										JSONObject  itemTargetObject=JSON.parseObject((String) exportTableParames.get("itemTarget"));
										itemTargetRequestMap.put("querycolumn",  itemTargetObject.get("querycolumn"));
										itemTargetRequestMap.put("idcolumn",  itemTargetObject.get("idcolumn"));
										List<DataRow>  itemTargetDataRow= new ArrayList<DataRow>();
										int  itemTargetTotal=queryProjectsInActivePlanInner(new ParameterRequestWrapper(request, itemTargetRequestMap),itemTargetDataRow);	
										
										for(DataRow itemTargetRow : itemTargetDataRow) {  

											Map<String, Object> itemTargetTableMap = new HashMap<String, Object>();  
											itemTargetTableMap.put("type", itemTargetRow.getValue("cctype").equals("0") ? LangHelper.getMessage("4000_30") : LangHelper.getMessage("3000_78"));
											itemTargetTableMap.put("name", itemTargetRow.getValue("ccname"));
											itemTargetTableMap.put("isClosed", itemTargetRow.getValue("isclose").equals("0") ? LangHelper.getMessage("auto_677") :  LangHelper.getMessage("auto_676"));
											itemTargetTableMap.put("stuNo", itemTargetRow.getValue("stuno"));
											itemTargetTableMap.put("state", itemTargetRow.getValue("state"));
											itemTargetTableMap.put("code", itemTargetRow.getValue("code"));
											itemTargetTable.add(itemTargetTableMap);
										}  
										if(itemTargetTable.size() > 0){
											itemActiveTableMap.put("itemTargetTable", itemTargetTable);
										}
									}


									itemActiveTable.add(itemActiveTableMap);
								}  
								if(itemActiveTable.size() > 0){
									itemTableMap.put("itemActiveTable", itemActiveTable);
								}
							}
							
						
							itemTable.add(itemTableMap);

						}  
						if(itemTable.size() > 0){
							iplanMap.put("itemTable", itemTable);
						}
						//培训计划实施申请-培训项目
						List<Map<String, Object>> planActiveTable = new ArrayList<Map<String, Object>>();
						Map<String, Object> planActiveRequestMap=new HashMap<>();
						planActiveRequestMap.put("planId",  row.getValue("id"));
						JSONObject planActiveObject=JSON.parseObject((String) exportTableParames.get("planActive"));
						planActiveRequestMap.put("querycolumn",  planActiveObject.get("querycolumn"));
						planActiveRequestMap.put("idcolumn",  planActiveObject.get("idcolumn"));
						List<DataRow> planActiveDataRow= new ArrayList<DataRow>();
						int planActiveTotal=queryTrainPlanActiveListInTableInner(new ParameterRequestWrapper(request, planActiveRequestMap),planActiveDataRow);			
						
						for (DataRow planActiveRow : planActiveDataRow) {  

							Map<String, Object> planActiveTableMap = new HashMap<String, Object>();  
							planActiveTableMap.put("tableId", planActiveRow.getValue("activeid"));
							planActiveTableMap.put("creater", planActiveRow.getValue("name"));
							planActiveTableMap.put("createrDep", planActiveRow.getValue("departmentname"));
							planActiveTableMap.put("initTime", planActiveRow.getValue("inittime"));
							
							//四级-实施班级/课程-培训计划实施申请单
							if(tableLayer >3){
								
								List<Map<String, Object>> planTargetTable = new ArrayList<Map<String, Object>>();//实施班级/课程-培训计划实施申请单
								Map<String, Object>  planTargetRequestMap=new HashMap<>();
								 planTargetRequestMap.put("tableid",  planActiveRow.getValue("activeid"));
								JSONObject  planTargetObject=JSON.parseObject((String) exportTableParames.get("planTarget"));
								 planTargetRequestMap.put("querycolumn",  planTargetObject.get("querycolumn"));
								 planTargetRequestMap.put("idcolumn",  planTargetObject.get("idcolumn"));
								List<DataRow>  planTargetDataRow= new ArrayList<DataRow>();
								int  planTargetTotal=queryProjectsInActivePlanInner(new ParameterRequestWrapper(request, planTargetRequestMap),planTargetDataRow);	
								
								for(DataRow planTargetRow : planTargetDataRow) {  

									Map<String, Object> itemTargetTableMap = new HashMap<String, Object>();  
									itemTargetTableMap.put("type", planTargetRow.getValue("cctype").equals("0") ? LangHelper.getMessage("4000_30") : LangHelper.getMessage("3000_78"));
									itemTargetTableMap.put("name", planTargetRow.getValue("ccname"));
									itemTargetTableMap.put("isClosed", planTargetRow.getValue("isclose").equals("0") ? LangHelper.getMessage("auto_677") :  LangHelper.getMessage("auto_676"));
									itemTargetTableMap.put("stuNo", planTargetRow.getValue("stuno"));
									itemTargetTableMap.put("state", planTargetRow.getValue("state"));
									itemTargetTableMap.put("code", planTargetRow.getValue("code"));
									planTargetTable.add(itemTargetTableMap);
								}  
								if(planTargetTable.size() > 0){
									planActiveTableMap.put("planTargetTable", planTargetTable);
								}
							}
							
							
			
							planActiveTable.add(planActiveTableMap);
						}
						if(planActiveTable.size() > 0){
							iplanMap.put("planActiveTable", planActiveTable);
						}
					}

					planTable.add(iplanMap);
				}
				if(planTable.size() > 0){
					map.put("planTable", planTable);
				}
			}
			projectTableList.add(map);
 
 		}
		 if(projectTableList.size() > 0){
			 dataMap.put("projectTable", projectTableList); 
		 }
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject exportTrainPlanSituationFormPDF(HttpServletRequest request) {
		Map<String, Object> dataMap = new HashMap<String, Object>();  
 		exportTrainPlanSituationFormInner(request,dataMap);
		JSONObject pdfFilePath=new JSONObject();
 		try {
			ServletContext servletContext = request.getServletContext();
			String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
			String xmlName="train_plan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="train_plan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".docx";
			String customName= "train_plan_report_export.doc";
 
	    	String pdfFile =  "/TableExportTemp/" + UUID.randomUUID().toString()+".pdf";
			CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,true,pdfFile, distributionBase,true);  
			pdfFilePath.put("pdfFile",distributionBase.fileUrl(pdfFile));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return OperResult.onlyCreateResult(OperResult.Success,pdfFilePath);
	}
	
 
	public void exportTrainImpPlanReportListInner(HttpServletRequest request ,Map<String, Object> dataMap ) {
		
		//表单级数
		int tableLayer=request.getParameter("tableLayer") != null ? Integer.parseInt(request.getParameter("tableLayer")) :1;
		
		JSONObject exportTableParames=request.getParameter("exportTableParames") != null ? 
				JSON.parseObject(request.getParameter("exportTableParames")) : new JSONObject();
				
		List<Map<String, Object>> itemTableList = new ArrayList<Map<String, Object>>();//拆解计划表		
		
		List<DataRow> rowArr=new ArrayList<DataRow>();
		
		Map<String, Object> itemRequestMap=new HashMap<>();
 		JSONObject itemObject=JSON.parseObject((String) exportTableParames.get("item"));
 		itemRequestMap.put("querycolumn",  itemObject.get("querycolumn"));
 		itemRequestMap.put("idcolumn",  itemObject.get("idcolumn")); 		
		queryActiveImpPlanReportListInner(new ParameterRequestWrapper(request, itemRequestMap), rowArr);
		
		for (DataRow row:rowArr) {

			//一级 培训计划表
			Map<String, Object> map = new HashMap<String, Object>();  

			map.put("name",row.getValue("item")!= null ? row.getValue("item").toString() : "");

			map.put("trainClassNum",row.getValue("trainClassNum")!= null ? row.getValue("trainClassNum").toString() : "");
			map.put("courseNum",row.getValue("courseNum")!= null ? row.getValue("courseNum").toString() : "");
			map.put("planActiveTableNum",row.getValue("planActiveTableNum")!= null ? row.getValue("planActiveTableNum").toString() : "");
			map.put("overDueState",row.getValue("overDueState")!= null ? row.getValue("overDueState").toString().equals("0") ?   LangHelper.getMessage("auto_677") :  LangHelper.getMessage("auto_676"): "");
			map.put("planItems",row.getValue("planItems")!= null ? row.getValue("planItems").toString() : "");
			map.put("closedItems",row.getValue("closedItems")!= null ? row.getValue("closedItems").toString() : "");
			map.put("currentStuNum",row.getValue("currentStuNum")!= null ? row.getValue("currentStuNum").toString() : "");
			map.put("state",row.getValue("mgr-state")!= null ? (row.getValue("mgr-state").toString().equals("0") ? LangHelper.getMessage("auto_1722") :  LangHelper.getMessage("auto_1724")): "");
			map.put("implementers",row.getValue("implementers")!= null ? row.getValue("implementers").toString() : "");
			map.put("trainees",row.getValue("trainees")!= null ? row.getValue("trainees").toString() : "");
			map.put("traineesdep",row.getValue("traineesdep")!= null ? row.getValue("traineesdep").toString() : "");		
			
			map.put("parentCode",row.getValue("planCode")!= null ? row.getValue("planCode").toString() : "");
			map.put("parentName",row.getValue("plan")!= null ? row.getValue("plan").toString() : "");
			map.put("parentTye",row.getValue("trainCategory")!= null ? CommonHelper.getTrainPlanClassificationLang(row.getValue("trainCategory").toString()) : "");
			map.put("createTime",row.getValue("createTime")!= null ? row.getValue("createTime").toString() : "");


			if(tableLayer > 1){

				//二级 班级、课程表、培训计划实施申请表

				//班级表-培训项目
				List<Map<String, Object>> trainClassTable = new ArrayList<Map<String, Object>>();//班级表-培训项目
				Map<String, Object> classRequestMap=new HashMap<>();
				classRequestMap.put("planId",  row.getValue("id"));
				JSONObject classObject=JSON.parseObject((String) exportTableParames.get("trainClass"));
				classRequestMap.put("querycolumn",  classObject.get("querycolumn"));
				classRequestMap.put("idcolumn",  classObject.get("idcolumn"));
				classRequestMap.put("type", "class");
				List<DataRow> classDataRow= new ArrayList<DataRow>();
				int classTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, classRequestMap),classDataRow);		

				for (DataRow classRow : classDataRow) {  

					Map<String, Object> itrainClassMap = new HashMap<String, Object>();  
					itrainClassMap.put("tableId", classRow.getValue("trainPlanActiveId"));
					itrainClassMap.put("code", classRow.getValue("code"));
					itrainClassMap.put("name", classRow.getValue("ccname"));
					itrainClassMap.put("isClosed",classRow.getValue("isclose")!= null ? classRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
					itrainClassMap.put("stuNo", classRow.getValue("stuno"));
					itrainClassMap.put("state", classRow.getValue("state"));					

					trainClassTable.add(itrainClassMap);
				}  
				if(trainClassTable.size() > 0){
					map.put("trainClassTable", trainClassTable);
				}

				//课程表-培训项目
				List<Map<String, Object>> courseTable = new ArrayList<Map<String, Object>>();
				Map<String, Object> courseRequestMap=new HashMap<>();
				courseRequestMap.put("planId",  row.getValue("id"));
				JSONObject courseObject=JSON.parseObject((String) exportTableParames.get("course"));
				courseRequestMap.put("querycolumn",  courseObject.get("querycolumn"));
				courseRequestMap.put("idcolumn",  courseObject.get("idcolumn"));
				courseRequestMap.put("type", "course");
				List<DataRow> courseDataRow= new ArrayList<DataRow>();
				int courseTotal=queryTargetsInPlanInner(new ParameterRequestWrapper(request, courseRequestMap),courseDataRow);		

				for (DataRow classRow : courseDataRow) {  

					Map<String, Object> iCourseMap = new HashMap<String, Object>();  
					iCourseMap.put("tableId", classRow.getValue("trainPlanActiveId"));
					iCourseMap.put("code", classRow.getValue("code"));
					iCourseMap.put("name", classRow.getValue("ccname"));
					iCourseMap.put("isClosed",classRow.getValue("isclose")!= null ? classRow.getValue("isclose").toString().equals("0")?""+LangHelper.getMessage("auto_677")+"":""+LangHelper.getMessage("auto_676")+"" : "");//是否结案
					iCourseMap.put("stuNo", classRow.getValue("stuno"));
					iCourseMap.put("state", classRow.getValue("state"));					

					courseTable.add(iCourseMap);
				}  
				if(courseTable.size() > 0){
					map.put("courseTable", courseTable);
				}

				//二级-培训计划实施申请单-培训项目

				List<Map<String, Object>> itemActiveTable = new ArrayList<Map<String, Object>>();//培训计划实施申请单-培训项目

				Map<String, Object> itemActiveRequestMap=new HashMap<>();
				itemActiveRequestMap.put("itemId",  row.getValue("id"));
				JSONObject itemActiveObject=JSON.parseObject((String) exportTableParames.get("itemActive"));
				itemActiveRequestMap.put("querycolumn",  itemActiveObject.get("querycolumn"));
				itemActiveRequestMap.put("idcolumn",  itemActiveObject.get("idcolumn"));
				List<DataRow> itemActiveDataRow= new ArrayList<DataRow>();
				int itemActiveTotal=queryTrainPlanActiveListInTableInner(new ParameterRequestWrapper(request, itemActiveRequestMap),itemActiveDataRow);			


				for (DataRow itemActiveRow : itemActiveDataRow) {  

					Map<String, Object> itemActiveTableMap = new HashMap<String, Object>();  
					itemActiveTableMap.put("tableId", itemActiveRow.getValue("activeid"));
					itemActiveTableMap.put("creater", itemActiveRow.getValue("name"));
					itemActiveTableMap.put("createrDep", itemActiveRow.getValue("departmentname"));
					itemActiveTableMap.put("initTime", itemActiveRow.getValue("inittime"));								

					//三级-实施班级/课程-培训计划实施申请单
					if(tableLayer >2){

						List<Map<String, Object>> itemTargetTable = new ArrayList<Map<String, Object>>();//实施班级/课程-培训计划实施申请单
						Map<String, Object> itemTargetRequestMap=new HashMap<>();
						itemTargetRequestMap.put("tableid",  itemActiveRow.getValue("activeid"));
						JSONObject  itemTargetObject=JSON.parseObject((String) exportTableParames.get("itemTarget"));
						itemTargetRequestMap.put("querycolumn",  itemTargetObject.get("querycolumn"));
						itemTargetRequestMap.put("idcolumn",  itemTargetObject.get("idcolumn"));
						List<DataRow>  itemTargetDataRow= new ArrayList<DataRow>();
						int  itemTargetTotal=queryProjectsInActivePlanInner(new ParameterRequestWrapper(request, itemTargetRequestMap),itemTargetDataRow);	

						for(DataRow itemTargetRow : itemTargetDataRow) {  

							Map<String, Object> itemTargetTableMap = new HashMap<String, Object>();  
							itemTargetTableMap.put("type", itemTargetRow.getValue("cctype").equals("0") ? LangHelper.getMessage("4000_30") : LangHelper.getMessage("3000_78"));
							itemTargetTableMap.put("code", itemTargetRow.getValue("code"));
							itemTargetTableMap.put("name", itemTargetRow.getValue("ccname"));
							itemTargetTableMap.put("isClosed", itemTargetRow.getValue("isclose").equals("0") ? LangHelper.getMessage("auto_677") :  LangHelper.getMessage("auto_676"));
							itemTargetTableMap.put("stuNo", itemTargetRow.getValue("stuno"));
							itemTargetTableMap.put("state", itemTargetRow.getValue("state"));
							itemTargetTable.add(itemTargetTableMap);
						}  
						if(itemTargetTable.size() > 0){
							itemActiveTableMap.put("itemTargetTable", itemTargetTable);
						}
					}
					itemActiveTable.add(itemActiveTableMap);
				}  
				if(itemActiveTable.size() > 0){
					map.put("itemActiveTable", itemActiveTable);
				}
			}
			itemTableList.add(map);
		}
		 if(itemTableList.size() > 0){
			 dataMap.put("itemTable", itemTableList); 
		 }
	}
	
	
	
 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject exportTrainImpPlanReportListPDF(HttpServletRequest request) {
		Map<String, Object> dataMap = new HashMap<String, Object>();  
		exportTrainImpPlanReportListInner(request,dataMap);
		JSONObject pdfFilePath=new JSONObject();
		try {
			ServletContext servletContext = request.getServletContext();
			String templateFileDes=servletContext.getRealPath("/trainWeb/template/word");//得到模板文件所在位置 
			String xmlName="train_impPlan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".xml";
			String docxName="train_impPlan_report_temp"+CommonHelper.getModuleFileLanguageType(request)+".docx";
			String customName= "train_impPlan_report_export.doc";

			String pdfFile =  "/TableExportTemp/" + UUID.randomUUID().toString()+".pdf";
			CommonHelper.exportFile(dataMap ,templateFileDes ,xmlName, docxName,customName,true,pdfFile, distributionBase,true);  
			pdfFilePath.put("pdfFile",distributionBase.fileUrl(pdfFile));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return OperResult.onlyCreateResult(OperResult.Success,pdfFilePath);

	}
	
}
