package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.DistributionBase;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.MultipartFileParam;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.ExportExcelUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.MQSender;
import com.supcon.commonResource.util.OfficeToPdf;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.LecturerLevel;
import com.supcon.organizeEntity.LecturerProfessionalType;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.CommTreeDao;
import com.supcon.trainWeb.Dao.CoursewareDao;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Dao.LecturerDao;
import com.supcon.trainWeb.Dao.TrainInstitutionDao;
import com.supcon.trainWeb.Dao.TrainSpaceDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseVideoItem;
import com.supcon.trainWeb.Entity.Courseware;
import com.supcon.trainWeb.Entity.ESDocument;
import com.supcon.trainWeb.Entity.Lecturer;
import com.supcon.trainWeb.Entity.ResourceItem;
import com.supcon.trainWeb.Entity.ResourceItemCollectLog;
import com.supcon.trainWeb.Entity.ResourceNode;
import com.supcon.trainWeb.Entity.ResourceUserRight;
import com.supcon.trainWeb.Entity.TrainInstitution;
import com.supcon.trainWeb.Entity.TrainSpace;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.Courseware_enum;
import com.supcon.trainWeb.Entity.enumClass.LecturerType_Enum;
import com.supcon.trainWeb.JobTaskReceiver.VideoWmMessageReceiver;
import org.apache.commons.io.FileUtils;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.support.DefaultMultipartHttpServletRequest;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Synchronization;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
/**培训资源业务逻辑层 服务类
 * @author liyiwei
 *2019-12-6
 */
@Component
public class TrainResourceServer {
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	private CoursewareDao coursewareDao;
	@Autowired
	private LecturerDao lectrueDao;
	@Autowired
	private TrainSpaceDao trainSpaceDao;
	@Autowired
	private TrainInstitutionDao trainInstitutionDao;
	@Autowired
	private CommTreeDao commTreeDao;
	@Autowired
	private ExaminationReportDao examinationReportDao;
	@Autowired
	private LecturerDao lecturerDao;
	@Autowired
	private TrainWebServer trainWebServer;
	@Autowired
	private MQSender mQSender;
	@Autowired
	private RestHighLevelClient restHighLevelClient;

	private DecimalFormat df = new DecimalFormat("0.00");
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> addCourseware(@RequestParam(value="fromFile")MultipartFile fromFile, HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			String name = request.getParameter("name");
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 设置文件上传路径
			String filePath = GlobalInfo.getCoursewareRepositoryPath();
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			// 判断并创建上传用的文件夹
			File file = new File(filePath);
			if (!file.exists()) {
				file.mkdir();
			}
			// 重新设置文件名为 UUID，以确保唯一
			file = new File(filePath, UUID.randomUUID() + fileSuffix);

			try {
				// 写入文件
				fromFile.transferTo(file);
			} catch (IOException e) {
				e.printStackTrace();
			}
			CommTree commonTree=commTreeDao.findById(request.getParameter("typeId"));
			String absolutePath = file.getName();
			Courseware courseware = new Courseware();
			courseware.setId(UUID.randomUUID().toString());
			courseware.setName(name);
			courseware.setCourseWareType(commonTree);
			// 后缀名判断文件类型，不安全，后期改为通过文件头判断
			if (fileSuffix.contains("mp4")) {
				courseware.setType(Courseware_enum.视频);
			} else {
				courseware.setType(Courseware_enum.其他);
			}
			String userID=GlobalInfo.getUserInfo();
			if(userID != null)
			{
			Employee emp = employeeDao.findById(userID);
			if (emp != null) {
				courseware.setEmployee(emp);
			}
			}
			courseware.setCreateTime(new Timestamp(System.currentTimeMillis()));
			courseware.setUrlServerPath(absolutePath);
			coursewareDao.save(courseware);
			result.put("result", "success");
		} catch (Exception e) {
			result.put("result", "failed");
		}
		return result;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCourseware(HttpServletRequest request) {
		// TODO Auto-generated method stub
		// TODO Auto-generated method stub
		coursewareDao.delete(request.getParameter("id"));
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateCourseware(MultipartFile fromFile, HttpServletRequest request) {
		// TODO Auto-generated method stub
		Courseware courseware = coursewareDao.findById(request.getParameter("id"));
		CommTree commonTree=commTreeDao.findById(request.getParameter("typeId"));
		String name = request.getParameter("name");
		//String oldPath=courseware.getUrlServerPath();
		//如果文件重新上传
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 设置文件上传路径
			String filePath = GlobalInfo.getCoursewareRepositoryPath();
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			// 判断并创建上传用的文件夹
			File file = new File(filePath);
			if (!file.exists()) {
				file.mkdir();
			}
			// 重新设置文件名为 UUID，以确保唯一
			file = new File(filePath, UUID.randomUUID() + fileSuffix);

			try {
				// 写入文件
				fromFile.transferTo(file);
				courseware.setUrlServerPath(filePath);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		courseware.setName(name);
		courseware.setCourseWareType(commonTree);
		coursewareDao.update(courseware);
		return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectCourseware(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String requestName = request.getParameter("name");
		
		int nTotalCount = 0;
		
		DataTable oTable = TableHelper.CreateTable(request);
		
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;
		
		List<Courseware> coursewareList = null;
		
		String hqlString = "from Courseware";
		if (requestName != null) {
			// 模糊查询
			hqlString += "\t where name like '%" + requestName + "%'";
		}
		coursewareList = coursewareDao.findByHQL(hqlString,nStartIndex,nRowsCount);
		
		nTotalCount  =    coursewareDao.findCountBySQL(" select count(*) " + hqlString) ;
		for (Courseware courseware : coursewareList) {  
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", courseware.getId());
			oRow.setValue("name", courseware.getName());// 根据存储的资源文件key获取
			oRow.setValue("type", courseware.getCourseWareType().getName());
			if (courseware.getEmployee() != null) {
				oRow.setValue("uploader", courseware.getEmployee().getName());
			}
			oRow.setValue("uploadTime", courseware.getCreateTime().toString());
			oRow.setValue("typeId", courseware.getCourseWareType().getId());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	// ################################################################ 讲师

	/**
	 * 添加讲师
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> addLecturer(HttpServletRequest request, Lecturer lecturer) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		lecturer.setId(UUID.randomUUID().toString());
		try {
			String agencyID = request.getParameter("trainInstitution");
			String employeeID = request.getParameter("employeeID");
			String lecturerType=request.getParameter("type");
			String workcode=request.getParameter("workcode");
			
			String professionalTypeId = request.getParameter("professionalTypeId");
			String lecturerLevelId = request.getParameter("lecturerLevelId");
			if(StringUtils.isNotBlank(professionalTypeId)){
				LecturerProfessionalType lecturerProfessionalType = dao.findById(professionalTypeId, LecturerProfessionalType.class);
				lecturer.setLecturerProfessionalType(lecturerProfessionalType);
			}
			
			if(StringUtils.isNotBlank(lecturerLevelId)){
				LecturerLevel lecturerLevel = dao.findById(lecturerLevelId, LecturerLevel.class);
				lecturer.setLecturerLevel(lecturerLevel);
			}
			
			
			if (agencyID != null) {//外部讲师
				
				//添加了工号后，外部讲师可重名
				/*String hqlString = "from Lecturer where lecturerType = 1 and   inistitution.id =  '" + agencyID + "'   and  name =  '" + lecturer.getName() + "'   ";	
				List<Lecturer>	lectrueDaoList = lectrueDao.findByHQL(hqlString);
				if(lectrueDaoList != null && lectrueDaoList.size() >0){
					result.put("result",""+LangHelper.getMessage("auto_1950")+":"+lecturer.getName());
					return result;
				}*/
 				//查看工号是否重复
				if(workcode !=null && !workcode.isEmpty()){
 					String hqlStr="from Lecturer as L where L.workCode=\'"+workcode	+"\' ";
					List<Lecturer> elist2=lectrueDao.findByHQL(hqlStr);
					if(elist2.size()>0) {
						result.put("result",workcode+":"+LangHelper.getMessage("auto_2771"));
						return result;
					}
				}else{//自动编码
				
					workcode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					while(true){
						String hqlStr="from Lecturer as L where  L.workCode=\'"+workcode	+"\' ";
						List<Lecturer> elist=lectrueDao.findByHQL(hqlStr);
						if(elist.size() ==0) {//编码不存在
							break;
						}
						workcode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					}
				}
				lecturer.setWorkCode(workcode);
				TrainInstitution ti = trainInstitutionDao.findById(agencyID);
				lecturer.setInistitution(ti);		
								
			}else if(employeeID!=null) {
				
				String hqlString = "from Lecturer where lecturerType = 0 and innerLecturer.id =  '" + employeeID + "'   ";	
				List<Lecturer>	lectrueDaoList = lectrueDao.findByHQL(hqlString);
				if(lectrueDaoList != null && lectrueDaoList.size() >0){
					result.put("result",""+LangHelper.getMessage("auto_1951")+":"+lectrueDaoList.get(0).getName());
					return result;
				}
				
				Employee em=employeeDao.findById(employeeID);
				if (StringUtils.isBlank(em.getCode())) {
					// 人员编码为空，自动生成
					workcode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					while(true){
						String hqlStr="from Lecturer as L where  L.workCode=\'"+workcode	+"\' ";
						List<Lecturer> elist=lectrueDao.findByHQL(hqlStr);
						if(elist.size() ==0) {//编码不存在
							break;
						}
						workcode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					}
					lecturer.setWorkCode(workcode);
				} else {
					String hqlStr="from Lecturer as L where L.workCode=\'"+ em.getCode() +"\' ";
					List<Lecturer> elist2=lectrueDao.findByHQL(hqlStr);
					if (!elist2.isEmpty()) {
						// 人员编码和已存在的讲师编码重复
						result.put("result",em.getCode()+":"+LangHelper.getMessage("x_0163"));
						return result;
					} else {
						lecturer.setWorkCode(em.getCode());
					}
				}
				lecturer.setInnerLecturer(em);
			}
			if(lecturerType.equals("inner")) {
				lecturer.setLecturerType(LecturerType_Enum.InternalLecturer);
			}else {
				lecturer.setLecturerType(LecturerType_Enum.Externallecturer);
			}
			
			lectrueDao.save(lecturer);
			result.put("result", "success");
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}

		return result;
	}

	/**
	 * 更新讲师
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> updateLecturer(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			String id = request.getParameter("id");
			String name = request.getParameter("name");
			String remark = request.getParameter("remark");
			String trainInstitutonID = request.getParameter("trainInstitutionID");//机构
			String specilly = request.getParameter("specilly");//特长
			String empID = request.getParameter("empID");
			String workCode = request.getParameter("outterCode");
			
			// Specility_Enum speci=request.getParameter("specilly")
			Lecturer lecturer = lectrueDao.findById(id);
			if (request.getParameter("professionalTypeId") != null && (lecturer.getLecturerProfessionalType() == null || !lecturer.getLecturerProfessionalType().getId().equals(request.getParameter("professionalTypeId")))) {
				LecturerProfessionalType lecturerProfessionalType = dao.findById(request.getParameter("professionalTypeId"), LecturerProfessionalType.class);
				lecturer.setLecturerProfessionalType(lecturerProfessionalType);
			}
			if (request.getParameter("lecturerLevelId") != null && (lecturer.getLecturerLevel() == null || !lecturer.getLecturerLevel().getId().equals(request.getParameter("lecturerLevelId")))) {
				LecturerLevel lecturerLevel = dao.findById(request.getParameter("lecturerLevelId"), LecturerLevel.class);
				lecturer.setLecturerLevel(lecturerLevel);
			}
			
			
			
			if (trainInstitutonID != null && !trainInstitutonID.isEmpty()) {
				
				//查看工号是否重复
				if(workCode !=null && !workCode.isEmpty()){
					String hqlStr="from Lecturer as L where  id !=  '" + lecturer.getId() + "'  and  L.workCode=\'"+workCode	+"\' ";
					List<Lecturer> elist2=lectrueDao.findByHQL(hqlStr);
					if(elist2.size()>0) {					
						result.put("result",workCode+":"+LangHelper.getMessage("auto_2771"));
						return result;
					}
				}else{
					workCode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					while(true){
						String hqlStr="from Lecturer as L where  id !=  '" + lecturer.getId() + "'  and  L.workCode=\'"+workCode	+"\' ";
						List<Lecturer> elist2=lectrueDao.findByHQL(hqlStr);
						if(elist2.size() ==0) {//编码不存在
							break;
						}
						workCode=GlobleCodeMsg.getInstance().getMaxTeacherCount(dao,dao.getSession());
					}
				}
				lecturer.setWorkCode(workCode);
				TrainInstitution trainInstitution = trainInstitutionDao.findById(trainInstitutonID);
				lecturer.setInistitution(trainInstitution);

			}
			/*if(lecturer.getInistitution() != null ){
				//判断同一机构下不同的ID用户是否有重复工号
				String hqlString = "from Lecturer where lecturerType = 1 and  id !=  '" + lecturer.getId() + "'  and  inistitution.id =  '" + lecturer.getInistitution().getId() + "'   and  workCode =  '" + workCode + "'   ";	
				List<Lecturer>	lectrueDaoList = lectrueDao.findByHQL(hqlString);
				if(lectrueDaoList != null && lectrueDaoList.size() >0){
					result.put("result",workCode+":"+LangHelper.getMessage("z_0057"));
					return result;
				}
			}*/
			
			if (empID != null && !empID.isEmpty()) {//内部讲师


				String hqlString = "from Lecturer where lecturerType = 0  and  id !=  '" + lecturer.getId() + "' and innerLecturer.id =  '" + empID + "'   ";	
				List<Lecturer>	lectrueDaoList = lectrueDao.findByHQL(hqlString);
				if(lectrueDaoList != null && lectrueDaoList.size() >0){
					result.put("result",""+LangHelper.getMessage("auto_1951")+":"+lectrueDaoList.get(0).getName());
					return result;
				}

				Employee emp = employeeDao.findById(empID);
				lecturer.setInnerLecturer(emp);
			}
			
			lecturer.setName(name);
			lecturer.setRemarks(remark);
			lecturer.setSpecility(specilly);
			lectrueDao.update(lecturer);
			result.put("result", "success");

			redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Lecturer.class.getSimpleName()));
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}

		return result;
	}

	/**
	 * 查询或初始化讲师列表
	 * 
	 * @param request
	 * @return
	 */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectLecturer(HttpServletRequest request) {
		// TODO Auto-generated method stub
	
		List<Lecturer> lectrueDaoList=new ArrayList<Lecturer>();
		DataTable oTable = TableHelper.CreateTable(request);
		int nTotalCount=selectLecturerInner(request,lectrueDaoList);
		
		for (Lecturer lecturer : lectrueDaoList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", lecturer.getId());
			oRow.setValue("name",lecturer.getAlias());//+(lecturer.getLecturerType()!=LecturerType_Enum.内部讲师?"":MessageFormat.format("({0})",lecturer.getInnerLecturer().getName())));// 根据存储的资源文件key获取
			oRow.setValue("remark", lecturer.getRemarks());
			oRow.setValue("specility", lecturer.getSpecility());
			if (lecturer.getInnerLecturer() != null) {
				oRow.setValue("ownerInstitution", lecturer.getInnerLecturer().getDepartment().getName());
				oRow.setValue("typeid",0);
			}else if (lecturer.getInistitution() != null) {
				oRow.setValue("ownerInstitution", lecturer.getInistitution().getName());
				oRow.setValue("ownerInstitutionid", lecturer.getInistitution().getId());
				oRow.setValue("typeid",1);
			}
			String ptype ="";
			String ptypeId = "";
			if( lecturer.getLecturerProfessionalType() != null  ) {
				ptype = lecturer.getLecturerProfessionalType().getName() ;
				ptypeId = lecturer.getLecturerProfessionalType().getId() ;

			}
			oRow.setValue("professionalType", ptype);
			oRow.setValue("professionalTypeId", ptypeId);
			
			String levelName ="";
			String levelId = "";
			if( lecturer.getLecturerLevel() != null  ) {
				levelName = lecturer.getLecturerLevel().getName() ;
				levelId = lecturer.getLecturerLevel().getId() ;

			}
			oRow.setValue("lecturerLevel", levelName);
			oRow.setValue("lecturerLevelId", levelId);
						
			oRow.setValue("workcode", lecturer.getWorkCode());
			oRow.setValue("type", LangHelper.getMessage(lecturer.getLecturerType().toString()));
			
			oTable.addRow(oRow);
		}
		//oTable.getRowsByIndex(nStartIndex);
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	public Integer selectLecturerInner(HttpServletRequest request,List<Lecturer> lectrueList) {
		// TODO Auto-generated method stub
		String requestName = request.getParameter("name");
		String requestType= request.getParameter("type");
		String requestDep = request.getParameter("dep");
		String requestIns = request.getParameter("ins");
		String userId = request.getParameter("userId");
		String lecturerLevelId = request.getParameter("lecturerLevel");
		
		int nTotalCount = 0;
	 
		int nStartIndex =TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		
		List<Lecturer> lectrueDaoList = null;
		String hqlString = "from Lecturer";
		
		List<String> oFitlerList = new ArrayList<String>();

		if (requestName!= null && !requestName.toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + requestName + "%\'");
		}
		
		if (userId!= null && !userId.toString().isEmpty()) {
			oFitlerList.add("E.lecturerType= 0 and E.innerLecturer.id = \'"+userId+"\'");
		}
		
		if (requestType!= null && !requestType.toString().isEmpty()) {
			if(requestType.toString().equals("1")){//内部讲师
				oFitlerList.add("E.lecturerType= 0");
			}else if(requestType.toString().equals("2")){//外部讲师
				oFitlerList.add("E.lecturerType= 1");
			}			
		}
		
		if (requestDep!= null && !requestDep.toString().isEmpty()) {
			oFitlerList.add("E.lecturerType =0  and E.innerLecturer.department.name like \'%" + requestDep + "%\'");
		}
		
		if (requestIns!= null && !requestIns.toString().isEmpty()) {
			oFitlerList.add("E.lecturerType =1  and E.inistitution.name like \'%" + requestIns + "%\'");
		}
		
		if (StringUtils.isNotBlank(lecturerLevelId)) {
			oFitlerList.add("E.lecturerLevel.id = \'" + lecturerLevelId + "\'");
		}
		
		String order = "";
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by E.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("workcode")) {
			order = " order by E.workCode " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("specility")) {
			order = " order by E.specility " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by E.lecturerType " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by E.remarks " + request.getParameter("sord").toString();
		}

		lectrueDaoList = lectrueDao.findByHQL("from Lecturer as E " + TableHelper.buildfilter(oFitlerList, true) + order,nStartIndex,nRowsCount);
		nTotalCount = Integer.parseInt(lectrueDao.findCountByHQL("select count(*) from Lecturer as E " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		for (Lecturer lecturer : lectrueDaoList) {
		        lectrueList.add(lecturer);
		}
		return nTotalCount;
	}
	@Autowired
	public BaseDaoNoGenericsImp dao;
	/**
	 * 删除讲师
	 * 
	 * @param request
	 * @return
	 */
	public Map<String, Object> deleteLecturer(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		String id = request.getParameter("id");
		JSONArray ary = JSONArray.parseArray(id);
		try(Session session = dao.openSession()) {
			Transaction transaction;
			for (int i = 0; i < ary.size(); ++i) {
				transaction= session.beginTransaction();
				//由于有其他外键关联，这里需要逻辑删除关联属性
				Lecturer lecturer=dao.findById(session,ary.getString(i),Lecturer.class);
				if(lecturer.getLecturerType()==LecturerType_Enum.Externallecturer && lecturer.getInistitution() != null) {
					lecturer.getInistitution().getTeacherList().remove(lecturer);
					lecturer.setInistitution(null);
				}
				lecturer.setLecturerProfessionalType(null);
				lecturer.setLecturerLevel(null);
				try
				{
					dao.delete(session, lecturer);
					transaction.commit();
				}
				catch(Exception ep)
				{
					transaction.rollback();
					
					result.put("result", lecturer.getName()+""+LangHelper.getMessage("auto_1952")+"");		
					//return OperResult.onlyCreateResult(OperResult.Failed,lecturer.getName()+""+LangHelper.getMessage("auto_1952")+"");
				    return result;
				}


			}

		}
		result.put("result", "success");
		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	// ################################################################ 培训机构
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> updateTrainingAgency(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			TrainInstitution trainInstitution = trainInstitutionDao.findById(request.getParameter("id"));
			trainInstitution.setName(request.getParameter("name"));
			trainInstitution.setRemarks(request.getParameter("remarks"));
			result.put("result", "success");
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}

		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> deleteTrainingAgency(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();
			try {
				String id = request.getParameter("id");
				TrainInstitution trainInstitution=dao.findById(session,id,TrainInstitution.class);
				dao.delete(session,trainInstitution);
				result.put("result", "success");
				transaction.commit();
			} catch (Exception e) {
				// TODO: handle exception
				result.put("result", ""+LangHelper.getMessage("auto_1953")+"");
			}

		}
		return result;
	}

	/**
	 * @param request
	 * @param trainInstitution
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> addTrainingAgency(HttpServletRequest request, TrainInstitution trainInstitution) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			trainInstitution.setId(UUID.randomUUID().toString());
			trainInstitutionDao.save(trainInstitution);
			result.put("result", "success");
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}
		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTrainingAgency(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String requestName = request.getParameter("name");
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<TrainInstitution> trainInstitutionDaoList = null;
		String hqlString = "from TrainInstitution";
		if (requestName != null) {
			// 模糊查询
			hqlString += "  where name like \'%" + requestName + "%\'";
		}
		trainInstitutionDaoList = trainInstitutionDao.findByHQL(hqlString,nStartIndex,nRowsCount);
		nTotalCount =Integer.parseInt(trainInstitutionDao.findCountByHQL("select count(*) " + hqlString ).toString());
		for ( TrainInstitution trainInstitution: trainInstitutionDaoList) {  
		   
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", trainInstitution.getId());
			oRow.setValue("name", trainInstitution.getName());// 根据存储的资源文件key获取
			oRow.setValue("remark", trainInstitution.getRemarks());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	/**
	 * @param request
	 * @return
	 */
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTrainingAgencyList(HttpServletRequest request) {
		// TODO Auto-generated method stub
		JSONArray jsonArray = new JSONArray();
		List<TrainInstitution> trainInstitutionList;
		try {
			trainInstitutionList = trainInstitutionDao.findByHQL("from TrainInstitution");
			for (TrainInstitution trainInstitution : trainInstitutionList) {
				JSONObject jsonObject = new JSONObject();
				jsonObject.put("id", trainInstitution.getId());
				jsonObject.put("name", trainInstitution.getName());
				jsonArray.add(jsonObject);
			}
		} catch (Exception e) {
			// TODO: handle exceptions
			return null;
		}
		JSONObject json = new JSONObject();
		json.put("child", jsonArray);
		return json;
	}

	// ################################################################ 培训场地
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> addTrainingGround(HttpServletRequest request, TrainSpace trainSpace) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			trainSpace.setId(UUID.randomUUID().toString());
			trainSpaceDao.save(trainSpace);
			result.put("result", "success");
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}
		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> deleteTrainingGround(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try(Session session = dao.openSession())
		{
			Transaction transaction = session.beginTransaction();

			try {
				String id = request.getParameter("id");				
				TrainSpace  trainSpace=dao.findById(session,id,TrainSpace.class);
				dao.delete(session,trainSpace);
				
				result.put("result", "success");

				transaction.commit();
			} catch (Exception e) {
				// TODO: handle exception
				result.put("result", ""+LangHelper.getMessage("auto_1954")+"");

			}
		}
		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public Map<String, Object> updateTrainingGround(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Map<String, Object> result = new HashMap<>();
		try {
			TrainSpace trainSpace = trainSpaceDao.findById(request.getParameter("id"));
			trainSpace.setName(request.getParameter("name"));
			trainSpace.setRemarks(request.getParameter("remarks"));
			result.put("result", "success");
		} catch (Exception e) {
			// TODO: handle exception
			result.put("result", "failed");
		}

		return result;
	}

	/**
	 * @param request
	 * @return
	 */
	
	@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectTrainingGround(HttpServletRequest request) {
		// TODO Auto-generated method stub
		String requestName = request.getParameter("name");
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
        int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<TrainSpace> trainSpaceDaoList = null;
		String hqlString = "from TrainSpace";
		if (requestName != null) {
			// 模糊查询
			hqlString += "\t where name like '%" + requestName + "%'";
		}
		trainSpaceDaoList = trainSpaceDao.findByHQL(hqlString,nStartIndex,nRowsCount);
		nTotalCount =Integer.parseInt(trainSpaceDao.findCountByHQL("select count(*) " + hqlString ).toString());
		for (TrainSpace trainSpace : trainSpaceDaoList) {  
		    
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", trainSpace.getId());
			oRow.setValue("name", trainSpace.getName());// 根据存储的资源文件key获取
			oRow.setValue("remark", trainSpace.getRemarks());
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	@Autowired
	OfficeToPdf officeToPdf;
	
	
	@Autowired
   private	DistributionBase distributionBase;

	/**
	 * 检查编码是否重复
	 * @param code 编码
	 *  @param item 资源项
	 * @return
	 */
	public boolean codeDuplicate(String code , ResourceItem  item) {
		
		if(StringUtils.isBlank(code)){
			return false;
		}
		
		String hql = "from ResourceItem as R where (R.isDel is null or R.isDel = 0) and R.code = \'"+code+"\'  ";
		
		List<ResourceItem> reList = item.getHistoyResourceItems();
		String resourceIds = item != null && StringUtils.isNotBlank( item.getId()) ? "\'"+ item.getId()+"\'" : "";
		
		if(reList != null && reList.size() > 0){
			
			for(ResourceItem recource : reList){
				if(StringUtils.isNotBlank(resourceIds)){
					resourceIds += ",\'" + recource.getId()+"\'";
				}else{
					resourceIds ="\'" + recource.getId()+"\'";
				}
			}
		}
		
		if(StringUtils.isNotBlank(resourceIds)){
			hql += " and R.id not in ("+resourceIds+")";
		}
		List<ResourceItem> resourceItemList = dao.findByHQL(hql, ResourceItem.class);
        return resourceItemList != null && resourceItemList.size() > 0;
    }

   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject addOrEditResourceScorm(DefaultMultipartHttpServletRequest request) throws CloneNotSupportedException   {
	   MultipartFile  oFile  = request.getFileMap().get("file"); 
	   
	   ResourceItem oItem = null;// new ResourceItem();
   	
	   	if(request.getParameter("resourceItemid") != null)
	   	{
	   		oItem = dao.findById(request.getParameter("resourceItemid"), ResourceItem.class);
	   		
	   		ResourceItem item_New=oItem.clone();
    		if(oItem.getHistoyResourceItems() == null){
    			oItem.setHistoyResourceItems(new ArrayList<>());
    		}
    		oItem.getHistoyResourceItems().add(item_New);
    		dao.save(item_New);
    		dao.update(oItem);
    		
    		
    		String typeId =request.getParameter("id");
    		  if (StringUtils.isNotBlank(typeId) && !typeId.equals(oItem.getOwner().getId())) {
	              
                  ResourceNode oldNode = oItem.getOwner();
                  oldNode.getResourceItemList().remove(oItem);
                  oItem.setOwner(null);
                  dao.update(oldNode);
                  
                  ResourceNode newNode = dao.findById(typeId, ResourceNode.class);
                  oItem.setOwner(newNode);
                  newNode.getResourceItemList().add(oItem);
              }
    		
	   	}
	   	else
	   	{
	   		oItem = new ResourceItem();
	   		
	   		ResourceNode resource = dao.findById(request.getParameter("id"), ResourceNode.class);
			oItem.setOwner(resource);
			resource.getResourceItemList().add(oItem);
	   	}
	   if (codeDuplicate(request.getParameter("code"),oItem)) {
		   return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_2568"));
	   }
		if(oFile != null)
    	{
			String filePath = ""; 
			String  id = UUID.randomUUID().toString();
			String strEx = "";
	    	filePath =  "/resource/" + request.getParameter("type") + "/" + id;
	    	int index = oFile.getOriginalFilename().lastIndexOf(".");
    		
	    	
	    	if(index >= 0)
			{
			  strEx = oFile.getOriginalFilename().substring( index);
			}
 
			{
	    		filePath = filePath+strEx ;
			}
	    	
			
			try {
				distributionBase.upload(oFile, filePath);
				
				oItem.setFilePath(filePath);
				oItem.setFileName(oFile.getOriginalFilename());
				
				distributionBase.upZip(filePath, "/resource/" + request.getParameter("type") + "/" + id);
				
				ArrayList<String> fileList = new ArrayList<String>();
				distributionBase.getAllFileForScorm("/resource/" + request.getParameter("type") + "/" + id, fileList, "");
				
				String strPerVilew = null;
				
				if(fileList.size() > 0)
				{
					for(int i=0; i<fileList.size(); ++i)
					{
						if(strPerVilew == null)
						{
							strPerVilew =  ( fileList.get(i));
						}
						else
						{
							strPerVilew += "," + fileList.get(i);
						}
					}
					oItem.setPerViewfilePath(strPerVilew);
				}
				else
				{
					return  OperResult.CreateResult(OperResult.Failed, "Scorm"+LangHelper.getMessage("auto_1955")+"");
				}
			} catch (IllegalStateException | IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				
				return  OperResult.CreateResult(OperResult.Failed, e.getMessage());
			} 
				
    	}

		oItem.setCode(request.getParameter("code"));
		if(oItem.getCode().isEmpty())
		{
			String type=request.getParameter("type");
			oItem.UpdateCode(dao.getSession(),dao,this.redisStringUtil,type);
		}
		oItem.setName(request.getParameter("name"));
		oItem.setRemark(request.getParameter("remark"));
		oItem.setResourceType(request.getParameter("resourcetype"));
		oItem.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		oItem.setUpdateTime(CommonHelper.getNew());
	   
		
		return  OperResult.CreateResult(OperResult.Success);
		
   }
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject addOrEditResourceScorm(HttpServletRequest request) throws IOException, CloneNotSupportedException   {
	   
	   String strEx = "";
	   String filePath = ""; 
	   String  id = request.getParameter("flag");

	   String  fileName=request.getParameter("fileName");
 	   filePath =  "/resource/" + request.getParameter("type") + "/" + id;
	   int index = fileName.lastIndexOf(".");
		
		if(index >= 0)
		{
		  strEx = fileName.substring( index);
		}
		{
			filePath = filePath+strEx ;
		}
	 //   File oFile=id!=null?storageService.mergeTempFile(request,filePath):null;
	   
	    if(id!=null)
		  {
		  this.distributionBase.mergeTempFile(request,filePath) ;// storageService.mergeTempFile(request,filePath):null;
		  }
	    
	    ResourceItem oItem = null;// new ResourceItem();
   	
	   	if(request.getParameter("resourceItemid") != null)
	   	{
	   		oItem = dao.findById(request.getParameter("resourceItemid"), ResourceItem.class);
	   		
	   		ResourceItem item_New=oItem.clone();
    		if(oItem.getHistoyResourceItems() == null){
    			oItem.setHistoyResourceItems(new ArrayList<>());
    		}
    		oItem.getHistoyResourceItems().add(item_New);
    		dao.save(item_New);
    		dao.update(oItem);
	   		
    		  String typeId =request.getParameter("id");
    		  if (StringUtils.isNotBlank(typeId) && !typeId.equals(oItem.getOwner().getId())) {
	              
                  ResourceNode oldNode = oItem.getOwner();
                  oldNode.getResourceItemList().remove(oItem);
                  oItem.setOwner(null);
                  dao.update(oldNode);
                  
                  ResourceNode newNode = dao.findById(typeId, ResourceNode.class);
                  oItem.setOwner(newNode);
                  newNode.getResourceItemList().add(oItem);
              }
	   	}
	   	else
	   	{
	   		oItem = new ResourceItem();
	   		
	   		ResourceNode resource = dao.findById(request.getParameter("id"), ResourceNode.class);
			oItem.setOwner(resource);
			resource.getResourceItemList().add(oItem);
	   	}
	   if (codeDuplicate(request.getParameter("code"),oItem)) {
		   return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_2568"));
	   }
		//if(oFile != null)
    	{

			try {
				//distributionBase.upload(oFile, filePath);
				
				oItem.setFilePath(filePath);
				oItem.setFileName(fileName);
				
				distributionBase.upZip(filePath, "/resource/" + request.getParameter("type") + "/" + id);
				
				ArrayList<String> fileList = new ArrayList<String>();
				distributionBase.getAllFileForScorm("/resource/" + request.getParameter("type") + "/" + id, fileList, "");
				
				String strPerVilew = null;
				
				if(fileList.size() > 0)
				{
					for(int i=0; i<fileList.size(); ++i)
					{
						if(strPerVilew == null)
						{
							strPerVilew =  ( fileList.get(i));
						}
						else
						{
							strPerVilew += "," + fileList.get(i);
						}
					}
					
					
					oItem.setPerViewfilePath(strPerVilew);
				}
				else
				{
					return OperResult.CreateResult(OperResult.Failed, "Scorm"+LangHelper.getMessage("auto_1955")+"");
				}
			} catch (IllegalStateException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				
				return  OperResult.CreateResult(OperResult.Failed, e.getMessage());
				
			} 
				
    	}
		oItem.setCode(request.getParameter("code"));
		if(oItem.getCode().isEmpty())
		{
			String stype = request.getParameter("type");
			oItem.UpdateCode(dao.getSession(),dao,this.redisStringUtil,stype);
		}
		oItem.setName(request.getParameter("name"));
		oItem.setRemark(request.getParameter("remark"));
		oItem.setResourceType(request.getParameter("resourcetype"));
		oItem.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		oItem.setUpdateTime(CommonHelper.getNew());
	   
		
		return  OperResult.CreateResult(OperResult.Success);
		
   }
   @Autowired
   StorageService storageService;
  /**该函数作用于上传文件切片
  * @param request
  * @return
  * @throws IOException 
  */
   public JSONObject uploadFun(MultipartFileParam param) throws IOException {
	   
	   distributionBase.uploadFileRandomAccessFile(param);
	   
	   return  OperResult.CreateResult(OperResult.Success);
   }

   
   
	/**此函数通知服务器端该文件所有切片已上传完毕，可以合并
	* @param request
	* @return
	* @throws IOException
	* @throws CloneNotSupportedException
	*/
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject noticeUploadDone(HttpServletRequest request) throws IOException, CloneNotSupportedException {
	   return addOrEditResource(request);
    }
   
   @Autowired
   private RedisStringUtil redisStringUtil;
   
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject addOrEditResource(HttpServletRequest request) throws IOException, CloneNotSupportedException {
                                                                                                                    
       if (request.getParameter("resourcetype").equals("1")) {
           return addOrEditResourceScorm(request);

       }
       String strEx = "";
       String filePath = "";
       String id = request.getParameter("flag");
       String fillName = request.getParameter("name");
       String fileFullName = request.getParameter("fileName");
       filePath = "/resource/" + request.getParameter("type") + "/" + id;
       int index = fileFullName.lastIndexOf(".");

       if (index >= 0) {
           strEx = fileFullName.substring(index);
       }
       {
           filePath = filePath + strEx;
       }
       if (id != null) {
           this.distributionBase.mergeTempFile(request, filePath);// storageService.mergeTempFile(request,filePath):null;
       }
       // 添加课件scorm
       try {
           ResourceItem oItem = null;// new ResourceItem();
           if (request.getParameter("resourceItemid") != null) {
               oItem = dao.findById(request.getParameter("resourceItemid"), ResourceItem.class);
               ResourceItem item_New = oItem.clone();
               if (oItem.getHistoyResourceItems() == null) {
                   oItem.setHistoyResourceItems(new ArrayList<>());
               }
               oItem.getHistoyResourceItems().add(item_New);
               dao.save(item_New);
               dao.update(oItem);

               
               String typeId =request.getParameter("id");
               if (StringUtils.isNotBlank(typeId) && !typeId.equals(oItem.getOwner().getId())) {
 	              
                   ResourceNode oldNode = oItem.getOwner();
                   oldNode.getResourceItemList().remove(oItem);
                   oItem.setOwner(null);
                   dao.update(oldNode);
                   
                   ResourceNode newNode = dao.findById(typeId, ResourceNode.class);
                   oItem.setOwner(newNode);
                   newNode.getResourceItemList().add(oItem);
               }
               
           } else {
               oItem = new ResourceItem();
           }
		   if (codeDuplicate(request.getParameter("code"),oItem)) {
			   return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_2568"));
		   }
           // if(oFile != null)
           {
               // distributionBase.upload(oFile, filePath);
               if (request.getParameter("resourcetype").equals("2") ||
                       request.getParameter("resourcetype").equals("3") ||
                       request.getParameter("resourcetype").equals("7")) {

                   distributionBase.wordToPdf(filePath, filePath + ".pdf");
               }
               oItem.setFilePath(filePath);
               oItem.setFileName(fileFullName);
               // oItem.setFileID(id);
               if (request.getParameter("resourcetype").equals("6") ||
                       request.getParameter("resourcetype").equals("5") ||
                       request.getParameter("resourcetype").equals("4")) {
            	   oItem.setPerViewfilePath(filePath);
            	   if (GlobalInfo.getDownLoadWatermark() && request.getParameter("resourcetype").equals("5")) {
            		   String outputFile = filePath + "_Watermark_" + GlobalInfo.getUserInfo() + "_.mp4";
            		   oItem.setDownloadPath(outputFile);
            		   oItem.setPerViewfilePath(outputFile);
            		   Map<String, Object> logData = new HashMap<String, Object>();
            		   Map<String, String[]> systemData = new HashMap<String, String[]>();
            		   systemData.put("inputFile", new String[] {filePath});
            		   systemData.put("outputFile", new String[] {outputFile});
            		   systemData.put("text", new String[] {this.trainWebServer.getMediator().getUserWaterMarkDesc()});
            		   logData.put("data", systemData);
            		   // 视频处理状态设置缓存
            		   this.redisStringUtil.set(outputFile, "processing", RedisStringUtil.ONEDAY);
            		   mQSender.send(VideoWmMessageReceiver.addVideoWatermarkLog, "sim", logData);
            	   }
               }
               if (request.getParameter("resourcetype").equals("2") ||
                       request.getParameter("resourcetype").equals("3") ||
                       request.getParameter("resourcetype").equals("7")) {
                   oItem.setPerViewfilePath(filePath + ".pdf");
               }
           }
           if (request.getParameter("resourceItemid") == null) {
               ResourceNode resource = dao.findById(request.getParameter("id"), ResourceNode.class);
               oItem.setOwner(resource);
               resource.getResourceItemList().add(oItem);
           }
           oItem.setOuturl(request.getParameter("outurl"));
           oItem.setCode(request.getParameter("code"));
           if (oItem.getCode() == null || oItem.getCode().isEmpty()) {
               String stype = request.getParameter("type");
               oItem.UpdateCode(dao.getSession(), dao, this.redisStringUtil, stype);
           }
           oItem.setName(request.getParameter("name"));
           oItem.setResourceType(request.getParameter("resourcetype"));
           oItem.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
           oItem.setRemark(request.getParameter("remark"));
           oItem.setUpdateTime(CommonHelper.getNew());
       } catch (IllegalStateException e) {
           
           e.printStackTrace();
           return OperResult.CreateResult(OperResult.Failed, e.getMessage());
       }
       return OperResult.CreateResult(OperResult.Success);
   }
   
   /**
    * 判断视频处理状态
    * @param request
    * @return
    */
   public JSONObject videoProcessComplete(HttpServletRequest request) {
	   JSONObject resultObj = new JSONObject();
	   boolean completed = true;
	   
	   String fromType=request.getParameter("fromType") != null ? request.getParameter("fromType") : "" ;
	   
	   if (GlobalInfo.getDownLoadWatermark()) {
		   if(fromType.equals("fromCourse")) {
			   CourseVideoItem c_child= dao.findById(request.getParameter("id"), CourseVideoItem.class);
			   String key = c_child.getUrlServerPath();
			   if (this.redisStringUtil.hasKey(key)) {
				   completed = false;
			   }			   
		   }else {
			   ResourceItem resourceItem = dao.findById(request.getParameter("id"), ResourceItem.class);
			   String key = resourceItem.getPerViewfilePath();
			   if (this.redisStringUtil.hasKey(key)) {
				   completed = false;
			   }
		   }
		  
	   }
	   resultObj.put("completed", completed);
	   return resultObj;
   }
   
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
   public JSONObject addOrEditResource(DefaultMultipartHttpServletRequest request, MultipartFile oFile)
           throws CloneNotSupportedException {
       // 添加课件scorm
       if (request.getParameter("resourcetype").equals("1")) {
           
           return addOrEditResourceScorm(request);
       }
       try {
           ResourceItem oItem = null;// new ResourceItem();
           if (request.getParameter("resourceItemid") != null) {
               oItem = dao.findById(request.getParameter("resourceItemid"), ResourceItem.class);

               //视频文件不保留
               if (request.getParameter("resourcetype").equals("5") && oFile != null && GlobalInfo.getIsDelVideoHistoryVersion()) {

                   String path=oItem.getFilePath();
                   String prePath=oItem.getPerViewfilePath();
                   dao.getSession().getTransaction().registerSynchronization(new Synchronization() {
                       
                       @Override
                       public void afterCompletion(int status) {
                           
                           distributionBase.deleteFile(path); 
                           distributionBase.deleteFile(prePath); 
                       }
                       @Override
                       public void beforeCompletion() {
 
                       }
                   });
               }
 
               ResourceItem item_New = oItem.clone();
               if (oItem.getHistoyResourceItems() == null) {
                   oItem.setHistoyResourceItems(new ArrayList<>());
               }
               if (!GlobalInfo.getIsDelVideoHistoryVersion()) {
            	   oItem.getHistoyResourceItems().add(item_New);
            	   dao.save(item_New);
               }
               dao.update(oItem);
               
               String typeId =request.getParameter("id");
               if (StringUtils.isNotBlank(typeId) && !typeId.equals(oItem.getOwner().getId())) {
            	              
                   ResourceNode oldNode = oItem.getOwner();
                   oldNode.getResourceItemList().remove(oItem);
                   oItem.setOwner(null);
                   dao.update(oldNode);
                   
                   ResourceNode newNode = dao.findById(typeId, ResourceNode.class);
                   oItem.setOwner(newNode);
                   newNode.getResourceItemList().add(oItem);
               }
               

           } else {
               oItem = new ResourceItem();
           }
		   if (codeDuplicate(request.getParameter("code"),oItem)) {
			   return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_2568"));
		   }

		   String filePath = "";
		   String strEx = "";
           if (oFile != null) {
               int index = oFile.getOriginalFilename().lastIndexOf(".");

               if (index >= 0) {
                   strEx = oFile.getOriginalFilename().substring(index);
               }

               String id = UUID.randomUUID().toString();
               filePath = "/resource/" + request.getParameter("type") + "/" + id;

               {
                   filePath = filePath + strEx;
               }

               distributionBase.upload(oFile, filePath);
               oItem.setDownloadPath(filePath);
               if (GlobalInfo.getDownLoadWatermark() && request.getParameter("resourcetype").equals("5")) {
            	   String outputFile = filePath + "_Watermark_" + GlobalInfo.getUserInfo() + "_.mp4";
            	   oItem.setDownloadPath(outputFile);
            	   oItem.setPerViewfilePath(outputFile);
                   Map<String, Object> logData = new HashMap<String, Object>();
                   Map<String, String[]> systemData = new HashMap<String, String[]>();
                   systemData.put("inputFile", new String[] {filePath});
                   systemData.put("outputFile", new String[] {outputFile});
                   systemData.put("text", new String[] {this.trainWebServer.getMediator().getUserWaterMarkDesc()});
                   logData.put("data", systemData);
                   // 视频处理状态设置缓存
                   this.redisStringUtil.set(outputFile, "processing", RedisStringUtil.ONEDAY);
                   mQSender.send(VideoWmMessageReceiver.addVideoWatermarkLog, "sim", logData);
               }

               if (request.getParameter("resourcetype").equals("2") ||
                       request.getParameter("resourcetype").equals("3") ||
                       request.getParameter("resourcetype").equals("7")) {
                   distributionBase.wordToPdf(filePath, filePath + ".pdf");
				   oItem.setPerViewfilePath(filePath + ".pdf");
			   }

               oItem.setFilePath(filePath);
               oItem.setFileName(oFile.getOriginalFilename());

               // oItem.setFileID(id);

               if (request.getParameter("resourcetype").equals("6") ||
            		  (! GlobalInfo.getDownLoadWatermark() &&  request.getParameter("resourcetype").equals("5")) ||
                       request.getParameter("resourcetype").equals("4")) {
                   oItem.setPerViewfilePath(filePath);
               }
           }

           if (request.getParameter("resourceItemid") == null) {
               ResourceNode resource = dao.findById(request.getParameter("id"), ResourceNode.class);
               oItem.setOwner(resource);
               resource.getResourceItemList().add(oItem);
           }
           oItem.setOuturl(request.getParameter("outurl"));
           oItem.setCode(request.getParameter("code"));
           if (oItem.getCode() == null || oItem.getCode().isEmpty()) {
               String stype = request.getParameter("type");
               oItem.UpdateCode(dao.getSession(), dao, this.redisStringUtil, stype);
           }
           oItem.setName(request.getParameter("name"));
           oItem.setResourceType(request.getParameter("resourcetype"));
           oItem.setEmployee(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
           oItem.setRemark(request.getParameter("remark"));
           oItem.setUpdateTime(CommonHelper.getNew());
		   if (request.getParameter("resourcetype").equals("2") ||
				   request.getParameter("resourcetype").equals("3") ||
				   request.getParameter("resourcetype").equals("4") ||
				   request.getParameter("resourcetype").equals("5") ||
				   request.getParameter("resourcetype").equals("6") ||
				   request.getParameter("resourcetype").equals("7")) {
			   /**
				* tika存在线程死锁的问题，可能导致服务器CPU资源耗尽，建议在容器（如docker）里运行，或者使用tika-server
				*/
			   try {
				   // 绝对路径：OTSWEB/Data + "/" + resource/7 + 文件名
//				   FileInputStream inputStream = new FileInputStream(GlobalInfo.getUploadPath() + oItem.getPerViewfilePath());
//				   PDDocument pdf = PDDocument.load(inputStream);
//				   PDFTextStripper stripper = new PDFTextStripper();
//				   stripper.setSortByPosition(true);    // 按行读取文件内容，默认是false
//				   String text = stripper.getText(pdf);
				   // 文档内容存入ES
				   ESDocument esDocument = new ESDocument();
				   esDocument.setId(oItem.getId());
				   esDocument.setType(oItem.getPerViewfilePath().substring(oItem.getPerViewfilePath().lastIndexOf(".")));
				   esDocument.setTitle(oItem.getName());
				   esDocument.setContent("");
				   esDocument.setCreateBy(oItem.getEmployee().getName());
				   esDocument.setCreateTime(new Date());
				   esDocument.setPreviewPath(oItem.getPerViewfilePath());
				   esDocument.setOwner(oItem.getResourceNodeText());
				   esDocument.setResourceType(oItem.getResourceType());
				   if (StringUtils.isNotBlank(request.getParameter("resourceItemid"))) {
					   SearchRequest searchRequest = new SearchRequest("file_index");
					   SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					   QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", oItem.getId());
					   sourceBuilder.query(queryBuilder);
					   searchRequest.source(sourceBuilder);
					   SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					   for (SearchHit hit : searchResponse.getHits().getHits()) {
						   String documentId = hit.getId();
						   UpdateRequest updateRequest = new UpdateRequest().index("file_index").id(documentId);
						   updateRequest.timeout("30s");
						   updateRequest.doc(JSON.toJSONString(esDocument), XContentType.JSON);
						   UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
						   System.out.println("updateResponse = " + updateResponse);
					   }
				   } else {
					   IndexRequest indexRequest = new IndexRequest("file_index", "_doc");
					   // 文档里有图片可能会超时
					   indexRequest.timeout("30s");
					   indexRequest.source(JSON.toJSONString(esDocument), XContentType.JSON);
					   IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
					   System.out.println("indexResponse for file = " + indexResponse);
				   }
//				   pdf.close();
//				   inputStream.close();
			   } catch (Exception e) {
				   e.printStackTrace();
			   }
		   }
       } catch (IllegalStateException e) {
           e.printStackTrace();
           return OperResult.CreateResult(OperResult.Failed, e.getMessage());
       } catch (IOException e) {
           return OperResult.CreateResult(OperResult.Failed, e.getMessage());
       }

       return OperResult.CreateResult(OperResult.Success);
   }
   
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject delAdmin(HttpServletRequest request) {
	   
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		
	   JSONArray ary = JSONArray.parseArray(request.getParameter("employeeids"));
		
		for(int i=0; i<ary.size(); ++i)
		{
			Employee oEmployee = dao.findById( ary.getString(i), Employee.class);
			 
			
			oNode.getAdminSet().remove(oEmployee);
			
		}
		 return OperResult.CreateResult(OperResult.Success);
		 
   }
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addAdmin(HttpServletRequest request) {
		
		
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		
		
		
		JSONArray ary = JSONArray.parseArray(request.getParameter("employeeids"));
		
		for(int i=0; i<ary.size(); ++i)
		{
			Employee oEmployee = dao.findById( ary.getJSONObject(i).getString("id"), Employee.class);
			if(oNode.getAdminSet().contains(oEmployee))
			{
				 return OperResult.CreateResult(OperResult.Failed, oEmployee.getName() + ""+LangHelper.getMessage("auto_1441")+"");
			}
			
			oNode.getAdminSet().add(oEmployee);
			
		}
		
		
		
		 return OperResult.CreateResult(OperResult.Success);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addViewCount(HttpServletRequest request) {
		
		ResourceItem oNode = dao.findById(request.getParameter("id"), ResourceItem.class);
			
		oNode.setViewCount(oNode.getViewCount() + 1);
		 
		dao.update(oNode);
		
		return OperResult.CreateResult(OperResult.Success, oNode.getViewCount().toString());
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addCollectCount(HttpServletRequest request) {
		
		ResourceItem oNode = dao.findById(request.getParameter("id"), ResourceItem.class);
		
		oNode.setCollectCount(oNode.getCollectCount() + 1);
		 
		dao.update(oNode);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryResource(HttpServletRequest request) {

		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();

		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		
		if(oNode == null) {
			return TableHelper.createJsonFromTable(request, oTable, 0);
		}

		List<CommTree> oChildList = new ArrayList<CommTree>();

		oNode.getAllChildrenList(oChildList);

		String strid = "";

		for (CommTree iter : oChildList) {
			if (strid.isEmpty()) {
				strid = " \'" + iter.getId() + "\'";
			} else {
				strid += ", \'" + iter.getId() + "\'";
			}
		}

		oFitlerList.add("Q.owner.id  in (" + strid + ")");
		oFitlerList.add("(Q.isDel is null or Q.isDel = 0)");

		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.code like \'%" + request.getParameter("code") + "%\'");
		}

		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		
		if (request.getParameter("start") != null && !request.getParameter("start").isEmpty()) {
			oFitlerList.add(" Q.updateTime >= \'" + request.getParameter("start") +"\'" );
		}
		if (request.getParameter("end") != null && !request.getParameter("end").isEmpty()) {
			SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd");

			java.util.Date date;
			try {
				date = sdf.parse(request.getParameter("end").toString());
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(date);
				calendar.add(Calendar.DAY_OF_MONTH, 1);//时间添加一天的时间
				oFitlerList.add(" Q.updateTime < \'" +sdf.format(calendar.getTime()) +"\'" );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
		}
		if (StringUtils.isNotBlank(request.getParameter("resourceType"))) {
			oFitlerList.add("Q.resourceType = \'" + request.getParameter("resourceType")+"\'");
		}
		if (StringUtils.isNotBlank(request.getParameter("myPublish")) && request.getParameter("myPublish").equals("1")) {
			oFitlerList.add("Q.employee.id = \'"+GlobalInfo.getUserInfo()+"\' ");
		}

		String order = "";
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by Q.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("resourcetype")) {
			order = " order by Q.resourceType " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("viewcount")) {
			order = " order by Q.viewCount " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("collectcount")) {
			order = " order by Q.collectCount " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by Q.remark " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by Q.owner.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("lastEmployee")) {
			order = " order by Q.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("updatetime")) {
			order = " order by Q.updateTime " + request.getParameter("sord").toString();
		}
		List<ResourceItem> oQuartersList = dao.findByHQL(
				"from ResourceItem as Q " + TableHelper.buildfilter(oFitlerList, true) + order, ResourceItem.class );
 
		Employee curEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		if (StringUtils.isNotBlank(request.getParameter("myPublish"))) {
			oQuartersList = oQuartersList.stream().filter(x -> x.getEmployee().getId().equals(curEmployee.getId())).collect(Collectors.toList());
		}

 
		int nCount = 0;
		
 		
		boolean needCheckCollected =StringUtils.isNotBlank(request.getParameter("state")) && request.getParameter("state").equals("1") ;
		
		String requestUrl =CommonHelper.getServerScheme(request) //当前链接使用的协议
				+"://" + request.getServerName()//服务器地址 
				+ ":" + CommonHelper.getServerPort(request); //端口号      
 
		for (ResourceItem iter : oQuartersList) {
			DataRow oRow = oTable.newRow();

			
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("remark", iter.getRemark());
			oRow.setValue("type", iter.getOwner().getName());
			oRow.setValue("oper", "");

			oRow.setValue("viewcount", iter.getViewCount());
			oRow.setValue("collectcount", iter.getCollectCount());
			
			oRow.setValue("filename", iter.getFileName());
			oRow.setValue("resourcetypetext", iter.getResourceTypeText());
			oRow.setValue("resourcetype", iter.getResourceType());
			boolean hasCollection = false;
			if (iter.getColectionMap().containsKey(curEmployee.getId())) {
				oRow.setValue("hasCollection", "1");
				hasCollection=true;
			} else {
				oRow.setValue("hasCollection", "0");
			}
			
			if (needCheckCollected && !hasCollection) {
				continue;
			}
						
			JSONObject right = new JSONObject();
			right.put("hasView", "0");
			right.put("hasDownLoad", "0");
			//这里不能提取到外面，因为根节点下的子节点用户权限可能不一样，不能用一个节点判断其下所有结点的权限
			iter.getOwner().getUserRight(dao, dao.findById(GlobalInfo.getUserInfo(), Employee.class), right);
			
			//根据hasView=0同时hasDownLoad=0作为判断依据，任务用户是否有当前资源的权限，若无权限，则该资源不显示
			if( right.getString("hasView").equals("0") && right.getString("hasDownLoad").equals("0") ){
				continue;
			}
			
			
			if(!(nCount >=  nStartIndex &&  nCount < nStartIndex + nRowsCount))
			{
			
				nCount++;
				continue;
			}
			
			nCount++;
			
			boolean hasView = false;
			boolean hasDownLoad = false;		
				
			oRow.setValue("viewRight", right.getString("hasView"));
			oRow.setValue("downLoadRight", right.getString("hasDownLoad"));
			oRow.setValue("lastEmployee", iter.getEmployee() == null ? "" : iter.getEmployee().getName());
			try {
				oRow.setValue("updatetime", iter.getUpdateTime() == null ? "" : CommonHelper.formatTimestamp(iter.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}

			if(iter.getResourceType().equals("8"))
			{
				oRow.setValue("preVewUrl", iter.getOuturl());
			}
			else
			{
			if (iter.getResourceType().equals("1")) {
				distributionBase.download(iter.getFilePath());
				distributionBase.upZip(iter.getFilePath(), iter.getFilePath().substring(0,  iter.getFilePath().lastIndexOf(".")));
				
				String str = iter.getPerViewfilePath();

				List<String> otempList = CommonHelper.splitToArry(str, ",");

				String strTemp = null;

				for (String Siter : otempList) {
					if (strTemp == null) {
						strTemp = distributionBase.fileUrl(Siter);
					} else {
						strTemp += "," + distributionBase.fileUrl(Siter);
					}
				}

				oRow.setValue("preVewUrl", strTemp);

			} else {

				String path= StringUtils.isNotEmpty(iter.getPerViewfilePath()) ? iter.getPerViewfilePath() : iter.getDownloadPath();
				
				oRow.setValue("preVewUrl", distributionBase.fileUrl(path));
			}

			}
			oRow.setValue("surl", requestUrl+oRow.getValue("preVewUrl"));//为了适配移动端，添加了完整路径的返回参数
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nCount);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> downloadFile(HttpServletRequest request) throws IOException{
		
		String id=request.getParameter("id");
		
		ResourceItem resourceItem=dao.findById(id, ResourceItem.class);	
		
		HttpHeaders headers = new HttpHeaders();
		File file = distributionBase.download(resourceItem.getFilePath());
		boolean pdfNeedWatermark = false;
		boolean imgNeedWatermark = false;
		if (GlobalInfo.getDownLoadWatermark()) {
			List<String> targetList=Arrays.asList(new String[] {"2","3","4","7"});//pdf文件的水印
			if(StringUtils.isNotBlank(resourceItem.getResourceType()) && targetList.contains(resourceItem.getResourceType())) {
				pdfNeedWatermark = true;
			} else if (StringUtils.isNotBlank(resourceItem.getResourceType()) && resourceItem.getResourceType().equals("6")) {
				imgNeedWatermark = true;
			}
			
			if (resourceItem.getResourceType().equals("5")) {    // 下载视频
				String destPath = resourceItem.getPerViewfilePath();
				File destFile = new File(DistributionBaseMgr.download("").getPath(), destPath);
				file = destFile;
			} else if (pdfNeedWatermark) {    // 下载文档
				String destPath = resourceItem.getPerViewfilePath() + "_Watermark_" + GlobalInfo.getUserInfo() + "_.pdf";
				File destFile = new File(DistributionBaseMgr.download("").getPath(), destPath);
				if (!destFile.exists()) {
					DistributionBaseMgr.addWaterMarkPDFFile(resourceItem.getPerViewfilePath(), destPath, this.trainWebServer.getMediator().getUserWaterMarkDesc());
				}
				file = destFile;
			} else if (imgNeedWatermark) {    // 下载图片
				String destPath = resourceItem.getPerViewfilePath() + "_Watermark_" + GlobalInfo.getUserInfo() + "_.png";
				File destFile = new File(DistributionBaseMgr.download("").getPath(), destPath);
				if (!destFile.exists()) {
					DistributionBaseMgr.addImgWatermarkFile(resourceItem.getPerViewfilePath(), destPath, this.trainWebServer.getMediator().getUserWaterMarkDesc());
				}
				file = destFile;
			}
		}
		
		if(!file.exists()) {
			return null;
		}
		
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		//headers.setContentDispositionFormData("attachment",resourceItem.getName()+resourceItem.getFileName().substring(resourceItem.getFileName().lastIndexOf(".")));
		//headers.setHeader("content-disposition","attachment;filename="+new String(excelName.getBytes("gb2312"), "ISO8859-1"));
		String fileName = resourceItem.getName() + file.getPath().substring(file.getPath().lastIndexOf("."));
		headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("utf-8"), "ISO8859-1"));
		
		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file),headers,HttpStatus.CREATED);
		// 删除水印文件
		if (GlobalInfo.getDownLoadWatermark()) {
			try {
				if (file.exists() && (pdfNeedWatermark || imgNeedWatermark)) {
					file.delete();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return response;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject queryResourceAdmin(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		
		
		
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		 		
		Set<Employee> eEmployeeSet =oNode.getAdminSet() != null ? oNode.getAdminSet() : new HashSet<Employee>() ;
		
		List<Employee> eEmployeeFilter = eEmployeeSet.stream().collect(Collectors.toList());
		
		String filterCode=request.getParameter("code") ;
		String filterName=request.getParameter("name") ;
		String filterDepName=request.getParameter("depname") ;
		
		if( filterCode != null && !filterCode.isEmpty()) {
			eEmployeeFilter = eEmployeeSet.stream().filter(r ->r.getCode().contains(filterCode)).collect(Collectors.toList());
		}
		
		if( filterName != null && !filterName.isEmpty()) {
			eEmployeeFilter = eEmployeeSet.stream().filter(r ->r.getName().contains(filterName)).collect(Collectors.toList());
		}
		
		if( filterDepName != null && !filterDepName.isEmpty()) {
			eEmployeeFilter = eEmployeeSet.stream().filter(r -> r.getDepartment() != null && r.getDepartment().getName().contains(filterDepName)).collect(Collectors.toList());
		}
		
		nTotalCount = eEmployeeFilter.size();
		
		int nCount = 0;
		for(Employee iter :eEmployeeFilter)
		{
			
			if(nCount >= nStartIndex && nCount < nStartIndex + nRowsCount)
			{
			
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id",iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("dep", iter.getDepartment().getName() );
		    
			oTable.addRow(oRow);
			}
			nCount++;
		}
		
		
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	
	public JSONObject queryResourceAdminRight(HttpServletRequest request) {
		// TODO Auto-generated method stub
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		
	JSONObject ret = new JSONObject();
	 boolean right = oNode.isAdmin(dao, dao.findById(GlobalInfo.getUserInfo(), Employee.class));
		
	 ret.put("right", right?"true":"false");
		return ret;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.SERIALIZABLE)  
	public JSONObject collectResource(HttpServletRequest request) {
	
        ResourceItem oItem = dao.findById(request.getParameter("id"), ResourceItem.class);

        JSONObject ret = new JSONObject();

        Employee curEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

        if (oItem.getColectionMap().containsKey(curEmployee.getId())) {
			// 取消收藏
            
            ResourceItemCollectLog oLog = oItem.getColectionMap().get(curEmployee.getId());

            oItem.getColectionMap().remove(curEmployee.getId());
            oLog.setEmployee(null);
            oLog.setResourceItem(null);
            dao.delete(oLog);
            oItem.setCollectCount(oItem.getCollectCount() - 1);
            ret.put("msg", "0");
        } else {
			// 收藏
            
            oItem.setCollectCount(oItem.getCollectCount() + 1);
            
            ResourceItemCollectLog oLog = new ResourceItemCollectLog();
            
            oLog.setEmployee(curEmployee);
            oLog.setResourceItem(oItem);
            
            oItem.getColectionMap().put(curEmployee.getId(), oLog);
            ret.put("msg", "1");
        }
        ret.put("collectcount", oItem.getCollectCount());
		return ret;
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)  
	public JSONObject queryResourceUser(HttpServletRequest request) {
		// TODO Auto-generated method stub
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		 
		oFitlerList.add("Q.owner.id =\'" + request.getParameter("id") + "\'");
		
		  
		
		
		List<ResourceUserRight> oResourceItemRightList = dao.findByHQL("from ResourceUserRight as Q " + TableHelper.buildfilter(oFitlerList, true)   ,ResourceUserRight.class);
		
		if(request.getParameter("name") != null){
			oResourceItemRightList = oResourceItemRightList.stream().filter(p->p.getName().contains(request.getParameter("name"))  ).collect(Collectors.toList());
		}
		
		String order = "";
		
		Comparator<ResourceUserRight> cmp = null;
		if (request.getParameter("sidx").toString().equals("type")) {
			 
			cmp = (new Comparator<ResourceUserRight>() {

				@Override
				public int compare(ResourceUserRight o1, ResourceUserRight o2) {
					// TODO Auto-generated method stub
					return o1.getType().compareTo(o2.getType());
				} });
		}
		
		if (request.getParameter("sidx").toString().equals("name")) {

			cmp = (new Comparator<ResourceUserRight>() {

				@Override
				public int compare(ResourceUserRight o1, ResourceUserRight o2) {
					// TODO Auto-generated method stub
					return o1.getName().compareTo(o2.getName());
				} });
			
			
		}
		 
		String sortType=request.getParameter("sord");
		if(sortType.equals("desc")) {
			
			cmp=cmp.reversed();//降序
		}
		
		 
		oResourceItemRightList.sort(cmp);// 按照标题升序 
		nTotalCount = oResourceItemRightList.size();
		
		
		int nCount = 0;
		for(ResourceUserRight iter :oResourceItemRightList)
		{
			if(nCount >= nStartIndex && nCount < nStartIndex + nRowsCount)
			{
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id",iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("eId", iter.getMemberId());
		 
		 
			oRow.setValue("type", iter.getType());
			oRow.setValue("right", iter.getRight() ); 
			oRow.setValue("remark", iter.getRemark() ); 
			  
			oTable.addRow(oRow);
			}
			nCount++;
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ) 
	public JSONObject addResourceUserRight(HttpServletRequest request) {
		
			ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);

			JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));

			for(int i=0; i<ary.size(); ++i)
			{
				ResourceUserRight oRight = new ResourceUserRight();
				JSONObject item=ary.getJSONObject(i);
				String _id=item.getString("id");
				if(item.get("type").equals("1")) {
					Employee oEmployee = dao.findById(item.getString("id"), Employee.class);
					if(!oNode.hasUser(oEmployee))
					{
						oRight.setEmployee(oEmployee);
						oRight.setOwner(oNode);
						oNode.getResourceUserRightList().add(oRight);
						
					}else {
						if(item.get("updateId")!=null) {
							oRight=dao.findById(item.getString("updateId"), ResourceUserRight.class);
						}
					}
				}else {
					Department oDepartment = dao.findById(_id, Department.class);
					 
					if(!oNode.hasUser(oDepartment))
					{
						oRight.setDepart(oDepartment);
						oRight.setOwner(oNode);
						oNode.getResourceUserRightList().add(oRight);
					}else {
						if(item.get("updateId")!=null) {
							oRight=dao.findById(item.getString("updateId"), ResourceUserRight.class);
						}
					}
				}
				oRight.setItemRight(Integer.valueOf(request.getParameter("right")));
				oRight.setRemark(request.getParameter("remark"));
			}
		 return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)  
	public JSONObject deleteResourceUserRight(HttpServletRequest request) {
		// TODO Auto-generated method stub
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		
		   JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
			
			for(int i=0; i<ary.size(); ++i)
			{
				ResourceUserRight  right = dao.findById( ary.getString(i), ResourceUserRight.class);
				 
				
				oNode.getResourceUserRightList().remove(right);
				
			}
			dao.update(oNode);
			 return OperResult.CreateResult(OperResult.Success);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)  
	public JSONObject deleteResourceItem(HttpServletRequest request) {
		JSONArray ary = JSONArray.parseArray(request.getParameter("ids"));
		BulkRequest bulkRequest = new BulkRequest();
		boolean flag = false;
		for(int i=0; i<ary.size(); ++i)
		{
			try(Session session = dao.openSession())
			{
				Transaction transaction = session.beginTransaction();
				ResourceItem right = dao.findById( session,ary.getString(i), ResourceItem.class);
				// 有引用就假删
				if(right.getQuoteCount() > 0) {
					right.setIsDel(true);
					try {
						dao.update(session, right);
						transaction.commit();
					} catch (Exception e) {
						e.printStackTrace();
						transaction.rollback();
						return OperResult.CreateResult(OperResult.Failed);
					}
					return OperResult.CreateResult(OperResult.Success);
				}
				right.getOwner().getResourceItemList().remove(right);
				List<ResourceItem> historyResourceItems = right.getHistoyResourceItems();
				// 视频删除历史版本
				if (historyResourceItems.size() > 0) {
					for (ResourceItem historyResourceItem : historyResourceItems) {
						distributionBase.deleteFile(historyResourceItem.getFilePath());
						if (historyResourceItem.getResourceType().equals("5") && StringUtils.isNotBlank(historyResourceItem.getDownloadPath())) {
							distributionBase.deleteFile(historyResourceItem.getDownloadPath());
						}
					}
				}

				try {
					dao.delete(session,right);
					transaction.commit();
				} catch (Exception ep) {
					transaction.rollback();
					return OperResult.onlyCreateResult(OperResult.Failed,right.getName()+""+LangHelper.getMessage("auto_1956")+"");
				}

				if(right.getResourceType().equals("6")||
						right.getResourceType().equals("5")||
						right.getResourceType().equals("4"))
				{
					distributionBase.deleteFile(right.getFilePath());
					// 删除水印视频
					if (right.getResourceType().equals("5") && StringUtils.isNotBlank(right.getDownloadPath())) {
						distributionBase.deleteFile(right.getDownloadPath());
					}
				}

				if(
						right.getResourceType().equals("2")||
						right.getResourceType().equals("3")||
						right.getResourceType().equals("7"))
				{
					distributionBase.deleteFile(right.getFilePath());
					distributionBase.deleteFile(right.getPerViewfilePath());
					// 删除ES中数据
					try {
						SearchRequest searchRequest = new SearchRequest("file_index");
						SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
						QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", i);
						sourceBuilder.query(queryBuilder);
						searchRequest.source(sourceBuilder);
						SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
						for (SearchHit hit : searchResponse.getHits().getHits()) {
							String documentId = hit.getId();
							bulkRequest.add(new DeleteRequest("file_index").id(documentId));
							if (!flag) {
								flag = true;
							}
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				if(right.getResourceType().equals("1") )
				{
					distributionBase.deleteFile(right.getFilePath());
					String str = right.getFilePath().substring(0,	right.getFilePath().lastIndexOf(".") );
					distributionBase.deleteFile(str);
				}
			}
		}
		if (flag && bulkRequest.numberOfActions() > 0) {
			try {
				BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
				System.out.println("bulkResponse = " + bulkResponse);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	public ResponseEntity<byte[]> downloadLecturerModule(HttpServletRequest request) throws IOException {
		ServletContext servletContext = request.getServletContext();
		String fileName="lecturer_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String realPath = servletContext.getRealPath("/trainWeb/template/"+fileName);//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", fileName);    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importLecturersDataFile(MultipartFile fromFile, HttpServletRequest request) {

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
			
			//提前查询出讲师的Map、所有在职状态的员工Map、外部机构Map减少读取数据库次数,检测表格数据必填的有效性验证、内部讲师用户名的有效性验证、外部讲师所属机构有效性验证、用户名重复性验证。错误信息提示行列位置和错误的值
		
			Set<Lecturer>  lecturerSet =new HashSet<Lecturer>();//记录Lecturer对象
			Map  outterInistitutiontsMap =new HashMap();//记录外部机构的的id和TrainInstitution对象
			Map innerEmploueeMap=new HashMap();//记录系统内所有在职状态的员工id和Employee对象
	
			List<Lecturer>	lectrueDaoList = lectrueDao.findByHQL("from Lecturer");
			for(Lecturer lec : lectrueDaoList){
				lecturerSet.add(lec);
			}		 
			
			List<TrainInstitution> outterInistitutiontsList = trainInstitutionDao.findByHQL("from TrainInstitution");
			for(TrainInstitution quart : outterInistitutiontsList){
				outterInistitutiontsMap.put(quart.getId(), quart);
			}
			
			List<Employee> oEmployeeList = employeeDao.findByHQL("from Employee as E  where  E.class= Employee and  E.nState= 0 and E.department is not null");
			for(Employee emp : oEmployeeList){
				innerEmploueeMap.put(emp.getId(), emp);
			}
				
			//Set<String> checkedInnerNameSet=new HashSet<String>();//记录检测的内部讲师名称
			//Map checkedOutterNameMap=new HashMap();//记录检测的外部讲师名称和对应的机构键值对	
			Set<String> checkedCodeSet=new HashSet<String>();//记录前面已填写的编号

			
			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			for(int i = 0; i< list.size();i++) {		
				rowErrorMsg="";
				//获取每行数据
				String ltype="";//讲师类型
				String lname="";//讲师名称
				String linistitution="";//所属机构
				String lcode="";//编号
				boolean isInner=false;
				//String lspecility="";//专长	       		
				//String lremark="";//备注
				try{
					ltype=list.get(i).get(0).toString().trim();//讲师类型
					lname=list.get(i).get(1).toString().trim();//讲师名称
					isInner=(ltype != null && ltype.equals(""+LangHelper.getMessage("auto_1655")+"") ) ? true: false; 
					if(! isInner){
						linistitution=list.get(i).get(2).toString().trim();//所属机构	
					}
					lcode=list.get(i).get(3).toString().trim();//编码
					//判断必填项是否有效，若无效则退出流程
					if(ltype ==null || ltype.equals("") ||
							((lname == null || lname.equals("")) &&  !isInner ) || lcode== null || lcode.equals("")
							){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
					}
				}catch(Exception e){
					e.printStackTrace();
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}

				if(ltype == null || ltype.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1957")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				if((lname == null || lname.equals("")) &&  !isInner){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1958")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}						
				/*if	(!isInner &&(linistitution == null || linistitution.equals(""))){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1959")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}*/
				if(lcode == null || lcode.isEmpty()){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("4000_43")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				
				//判断内部讲师编号是否存在
				if( lcode != null && !lcode.isEmpty() && isInner){
					Iterator it=	innerEmploueeMap.values().iterator();
					boolean exit=false;
					while(it.hasNext()){
						Employee emp=(Employee) it.next();
						if(emp.getCode().equals(lcode)) {//编号存在
							exit=true;
							break;
						}
					}
					if(!exit){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_editEmployeeDlg_code")+""+lcode+"</span>"+LangHelper.getMessage("auto_1961")+";&nbsp;&nbsp;";
					}	

				}
				
				
				//外部讲师所属机构有效性验证
				if(linistitution != null && !linistitution.equals("") && !isInner){
					Iterator it=	outterInistitutiontsMap.values().iterator();
					boolean exit=false;
					while(it.hasNext()){
						TrainInstitution ins=(TrainInstitution) it.next();
						if(ins.getName().equals(linistitution)) {
							exit=true;
							break;
						}
					}
					if(!exit){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1959")+""+linistitution+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
					}	
				}	
				
				//用户编号重复性验证
				if(lcode != null && !lcode.isEmpty()){
					if(checkedCodeSet.contains(lcode)){
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_editEmployeeDlg_code")+""+lcode+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
					}else {//不为空加添加到set中
						checkedCodeSet.add(lcode);
					}
				}

				if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
					errorMsg+="<p>"+rowErrorMsg+"</p>";
				}
			}
			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}

			for(int i = 0; i< list.size();i++) {			
				if(list.get(i).size() <5){
					for(int j=list.get(i).size();j<5;j++){
						list.get(i).add("");
					}
				}
				
				//获取每行数据
				String ltype=list.get(i).size()>0 ? list.get(i).get(0).toString() : "";//讲师类型
				String lname=list.get(i).size()>1 ? list.get(i).get(1).toString() : "";//讲师名称
				String linistitution=list.get(i).size()>2 ? list.get(i).get(2).toString() : "";//所属机构
				String lcode=list.get(i).size()>3 ? list.get(i).get(3).toString() : "";//编号
				String lspecility=list.get(i).size()>4 ? list.get(i).get(4).toString() : "";//专长	       		
				String lremark=list.get(i).size()>5 ? list.get(i).get(5).toString() : "";//备注
				boolean isInner=false;
				isInner=(ltype != null && ltype.equals(""+LangHelper.getMessage("auto_1655")+"") ) ? true: false; 
				if(isInner){//内部讲师，通过提前查询出来的map进行判断，因为导入时不允许重复的内部讲师导入，所以不必考虑导入后，重新查询Lecturer表的问题 
					boolean isAdd=true;//标识是添加还是更新内部讲师
					String lecId="";		
					for(Lecturer lec :lecturerSet){
						if(lec.getLecturerType() == LecturerType_Enum.InternalLecturer){
							if(lec.getInnerLecturer().getCode().equals(lcode)) {//内部讲师存在
								isAdd=false;
								lecId=lec.getId();
								break;
							}
						}
					}
					
					
					if(isAdd){//添加内部讲师
						Lecturer lec=new Lecturer();
						lec.setId(UUID.randomUUID().toString());
						lec.setLecturerType(LecturerType_Enum.InternalLecturer);
						
						 
						lec.setSpecility(lspecility);
						lec.setRemarks(lremark);
						Iterator itor=	innerEmploueeMap.values().iterator();
						while(itor.hasNext()){
							Employee ins=(Employee) itor.next();
							if(ins.getCode().equals(lcode)) {//内部讲师存在
								//Employee em=employeeDao.findById(ins.getId());
								lec.setInnerLecturer(ins);
								lec.setName(ins.getName());
								break;
							}
						}

						lectrueDao.save(lec);
					}else{//更新内部讲师
						if(lecId != null && !lecId.isEmpty()){
							Lecturer lec=lectrueDao.findById(lecId);
							lec.setSpecility(lspecility);
							lec.setRemarks(lremark);
							lectrueDao.update(lec);
						}
					}
				}else{//外部讲师					
					boolean isAdd=true;//标识是添加还是更新外部讲师
					String lecId="";		
					for(Lecturer lec :lecturerSet){
						if(lec.getLecturerType() == LecturerType_Enum.Externallecturer){
							if(lec.getWorkCode()!=null && lec.getWorkCode().equals(lcode) ) {//外部讲师对应的编号是否存在
								isAdd=false;
								lecId=lec.getId();
								break;
							}
						}
					}
					if(isAdd){//添加外部讲师
						Lecturer lec=new Lecturer();
						lec.setId(UUID.randomUUID().toString());
						lec.setLecturerType(LecturerType_Enum.Externallecturer);
						Iterator it=	outterInistitutiontsMap.values().iterator();
						while(it.hasNext()){
							TrainInstitution ins=(TrainInstitution) it.next();
							if(ins.getName().equals(linistitution)) {//找到外部机构名
								TrainInstitution ti = trainInstitutionDao.findById(ins.getId());
								lec.setInistitution(ti);
								break;
							}
						}
						lec.setName(lname);
						lec.setSpecility(lspecility);
						lec.setRemarks(lremark);
						lec.setWorkCode(lcode);
						lectrueDao.save(lec);
					}else{
						if(lecId != null && !lecId.isEmpty()){
							Lecturer lec=lectrueDao.findById(lecId);
							Iterator it=	outterInistitutiontsMap.values().iterator();
							while(it.hasNext()){
								TrainInstitution ins=(TrainInstitution) it.next();
								if(ins.getName().equals(linistitution)) {//找到外部机构名
									TrainInstitution ti = trainInstitutionDao.findById(ins.getId());
									lec.setInistitution(ti);
									break;
								}
							}
							
							lec.setName(lname);
							lec.setSpecility(lspecility);
							lec.setRemarks(lremark);
							lec.setWorkCode(lcode);
							lectrueDao.update(lec);
						}
					}
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}
		return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportLecturersDataFile(HttpServletRequest request) throws IOException {
		//1:读取数据库中的数据库
		//List<Lecturer> oLecturertList =dao.findByHQL("from Lecturer order by lecturerType asc",Lecturer.class);
		List<Lecturer> oLecturertList=new ArrayList<Lecturer>();
		selectLecturerInner(request,oLecturertList);
		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for(Lecturer emp: oLecturertList){
			List<Object> li = new ArrayList<Object>();
			//设置每行数据
			//讲师类型
			if(emp.getLecturerType() == LecturerType_Enum.InternalLecturer){
				li.add(""+LangHelper.getMessage("auto_1655")+"");
			}else{
				li.add(""+LangHelper.getMessage("auto_1965")+"");
			}
			//讲师名称
			if(emp.getLecturerType() == LecturerType_Enum.InternalLecturer){
				li.add(emp.getInnerLecturer().getName());
			}else{
				li.add(emp.getName());
			}
			//所属机构或部门
			if(emp.getLecturerType() == LecturerType_Enum.InternalLecturer){
				li.add(emp.getInnerLecturer().getDepartment() !=null? emp.getInnerLecturer().getDepartment().getName() : "");
			}else if(emp.getInistitution() !=null){
				li.add(emp.getInistitution().getName());
			}else{
				li.add("");
			}
			//编号     	
			if(emp.getWorkCode() == null){
				li.add("");
			}else{
				li.add(emp.getWorkCode());
			}
			//讲师专长	       	
			if(emp.getSpecility() == null){
				li.add("");
			}else{
				li.add(emp.getSpecility());
			}
			//备注
			if(emp.getRemarks() == null){
				li.add("");
			}else{
				li.add(emp.getRemarks());
			}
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
		String fileName="lecturer_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/trainWeb/template/"+fileName);//得到文件所在位置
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

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectLectureCourse(HttpServletRequest request) throws ParseException {

		//int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int total =0;
		String key = "selectLectureCourse" + CommonHelper.createParamStr(request);
		redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Lecturer.class.getSimpleName()), key);
//		JSONObject data = JSONObject.parseObject(redisStringUtil.get(key, RedisUtilBase.ONEWEEK, (dao) -> {
//			// TODO
//		}));
		List<DataRow> dataRowList = new ArrayList<DataRow>();    // 先记录行集合用于排序
		int courseTotal = 0;    // 课程总数
		JSONObject jsonObject = JSONObject.parseObject(redisStringUtil.get(key));
		if (jsonObject != null) {
			courseTotal = jsonObject.getIntValue("total");
			JSONArray datas = jsonObject.getJSONArray("data");
			for (int i = 0; i < datas.size(); i++) {
				JSONObject data = datas.getJSONObject(i);
				DataRow dataRow = oTable.newRow();
				dataRow.setValue("id", data.getString("id"));
				dataRow.setValue("lecturer", data.getString("lecturer"));    // 根据存储的资源文件key获取
				dataRow.setValue("lecturerids", data.getString("lecturerids"));
				dataRow.setValue("ltype", data.getString("ltype"));
				dataRow.setValue("professionalType", data.getString("professionalType"));
				dataRow.setValue("lecturerLevel", data.getString("lecturerLevel"));
				dataRow.setValue("lecPassRate", data.getString("lecPassRate"));
				dataRow.setValue("lecCompleteRate", data.getString("lecCompleteRate"));
				dataRow.setValue("cid", data.getString("cid"));
				dataRow.setValue("name", data.getString("name"));
				dataRow.setValue("start", data.getString("start"));
				dataRow.setValue("end", data.getString("end"));
				dataRow.setValue("typeid", data.getString("typeid"));
				dataRow.setValue("type", data.getString("type"));
				dataRow.setValue("isopen", data.getString("isopen"));
				dataRow.setValue("isopentext", data.getString("isopentext"));
				dataRow.setValue("score", data.getDouble("score"));
//					copyRow.setValue("goal", course.getGoal());
				dataRow.setValue("creater", data.getString("creater"));
//					copyRow.setValue("remark", course.getRemark());
				dataRow.setValue("creatertime", data.getString("creatertime"));
				dataRow.setValue("stuno", data.getString("stuno"));
//					copyRow.setValue("markno", course.getCourseTaskMarkList().size());
//					copyRow.setValue("unMarked", String.valueOf(examinationReportDao.selectExaminationReportByMakeState(course.getId(), false, "forCourse").size()));
				dataRow.setValue("coursePassRate", data.getString("coursePassRate"));
				dataRow.setValue("courseCompleteRate", data.getString("courseCompleteRate"));
				dataRowList.add(dataRow);
			}
		} else {
			JSONObject obj = new JSONObject();
			JSONArray datas = new JSONArray();
			List<Lecturer> lecturerList = null;
			List<String> oFitlerList = new ArrayList<String>();
			if (StringUtils.isNotBlank(request.getParameter("lecId"))) {
				//   oFitlerList.add("E.id   ='" + request.getParameter("lecId") + "'");
				String strtemp = "";
				String[] jsonArray=request.getParameter("lecId").split("##");//取出id
				for (String iter : jsonArray) {
					if (!iter.isEmpty()){
						if (strtemp.isEmpty()) {
							strtemp = "\'" + iter + "\'";
						} else {
							strtemp += ",\'" + iter + "\'";
						}
					}
				}
				if (!strtemp.isEmpty()) {
					oFitlerList.add("E.id  in  (" + strtemp + ")");
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("lecturerType")) && !request.getParameter("lecturerType").equals("-1")) {
				oFitlerList.add("E.lecturerType = " + request.getParameter("lecturerType"));
			}
			if (StringUtils.isNotBlank(request.getParameter("professionalType"))) {
				oFitlerList.add("E.lecturerProfessionalType.id = \'" + request.getParameter("professionalTypeId") + "\'");
			}
			if (StringUtils.isNotBlank(request.getParameter("lecturerLevel"))) {
				oFitlerList.add("E.lecturerLevel.id = \'" + request.getParameter("lecturerLevel") + "\'");
			}
			/*if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
				oFitlerList.add(" E.startTime >= \'" + request.getParameter("startTime") +"\'" );
			}
			if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {
				oFitlerList.add(" E.endTime <= \'" + request.getParameter("endTime") +"\'" );
			}*/
			/*oFitlerList.add(" E.isPart=0 ");
			oFitlerList.add(" E.state=1");*/

			String order = "";
			/*if (request.getParameter("sidx").toString().equals("lecturer")) {
				order = " order by E.name " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("ltype")) {
				order = " order by E.lecturerType " + request.getParameter("sord").toString();
			}*/

		/*	if (request.getParameter("sidx").toString().equals("creatertime")) {
				order = " order by E.createTime " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("start")) {
				order = " order by E.startTime " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("end")) {
				order = " order by E.endTime " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("name")) {
				order = " order by E.name " + request.getParameter("sord").toString();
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
			if (request.getParameter("sidx").toString().equals("score")) {
				order = " order by E.score " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("isopentext")) {
				order = " order by E.isOpen " + request.getParameter("sord").toString();
			}*/

			lecturerList = lecturerDao.findByHQL("from Lecturer as E " + TableHelper.buildfilter(oFitlerList, true) + order);
			//nTotalCount = Integer.parseInt(lecturerDao.findCountByHQL("select count(*) from Lecturer  as E " + TableHelper.buildfilter(oFitlerList, true)).toString());

			for (Lecturer lecturer : lecturerList) {
				DataRow dataRow = oTable.newRow();
				String uuid32 =UUID.randomUUID().toString().replace("-", "");
				dataRow.setValue("id", uuid32);
				dataRow.setValue("lecturer", lecturer.getAlias());    // 根据存储的资源文件key获取
				dataRow.setValue("lecturerids", lecturer.getId());
				dataRow.setValue("ltype", LangHelper.getMessage(lecturer.getLecturerType().toString()));
				dataRow.setValue("professionalType", lecturer.getLecturerProfessionalType() != null ? lecturer.getLecturerProfessionalType().getName() : "");
				dataRow.setValue("lecturerLevel", lecturer.getLecturerLevel() != null ? lecturer.getLecturerLevel().getName() : "");
				double passRate = 0;
				double completeRate = 0;
				int courseNum = 0;

				List<Course> courseList = new ArrayList<Course>();

				for (Course course : lecturer.getCourseList()) {
					// 课程是其他的一部分或未发布，则不统计
					if((course.isPart() == true || course.getIsTemplate() || course.getState().equals(TrainState.nopublish))
							&& (course.getOwnerTrainClass() == null || !course.getOwnerTrainClass().isPublish())) {
						continue;
					}
					// 开始时间早于查询的开始时间
					if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
						if(course.getStartTime() == null || new Timestamp(course.getStartTime().getTime()).before(CommonHelper.PaserToTimestammp((String) request.getParameter("startTime"), "yyyy-MM-dd"))) {
							continue;
						}
					}
					// 结束时间晚于查询的结束时间
					if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {
						if(course.getEndTime() == null || new Timestamp(course.getEndTime().getTime()).after(CommonHelper.PaserToTimestammp((String) request.getParameter("endTime"), "yyyy-MM-dd"))) {
							continue;
						}
					}

					courseNum++;
					courseList.add(course);

					if (total <  nStartIndex + nRowsCount) {//在最大查询数范围内，进行耗时的操作
						Map<String, Integer> map = course.passAndCompleteNum(dao, true);
						int empCount = course.getEmployeeCount(dao);
						double coursePassRate = empCount != 0 ? map.get("passNum") / empCount * 100 : 0;
						double courseCompleteRate = empCount != 0 ? map.get("completeNum") / empCount * 100 : 0;
						passRate += coursePassRate;
						completeRate += courseCompleteRate;
					}
				}

				courseTotal += courseNum;

				dataRow.setValue("lecPassRate", courseNum == 0 ? "0.00" : df.format(passRate / courseNum));
				dataRow.setValue("lecCompleteRate", courseNum == 0 ? "0.00" : df.format(completeRate / courseNum));

				for (Course course : courseList) {

					//对查询结果进行分页
					if (total  <  nStartIndex ) {//没到达指定的开始页码位置
						total ++;
						continue;
					} else if (total >= nStartIndex + nRowsCount) {//超过了最大查询数
						break;
					}

					DataRow copyRow = oTable.newRow();
					copyRow.copyFrom(dataRow);
					JSONObject data = new JSONObject();

					String cuuid32 =UUID.randomUUID().toString().replace("-", "");
					copyRow.setValue("id", cuuid32);
					copyRow.setValue("cid", course.getId());
					copyRow.setValue("name", course.getName());
					copyRow.setValue("start", course.getStartTime() == null ? "" : course.getStartTime().toString());
					copyRow.setValue("end", course.getEndTime() == null ? "" : course.getEndTime().toString());
					if (course.getType() != null) {
						copyRow.setValue("type", course.getType().getName());
						copyRow.setValue("typeid", course.getType().getId());
					} else {
						copyRow.setValue("type", "");
						copyRow.setValue("typeid", "");
					}
					copyRow.setValue("isopen", course.isOpen ? "1" : "0");
					copyRow.setValue("isopentext", course.isOpen ? "" + LangHelper.getMessage("auto_676") + "" : "" + LangHelper.getMessage("auto_677") + "");
					copyRow.setValue("score", course.getScore());
//					copyRow.setValue("goal", course.getGoal());
					copyRow.setValue("creater", course.getEmployee() == null ? "" : course.getEmployee().getName());
//					copyRow.setValue("remark", course.getRemark());
					copyRow.setValue("creatertime", course.getCreateTime() == null ? "" : course.getCreateTime().toString());
					copyRow.setValue("stuno", course.getCourseReportItem() == null ? "" : course.getCourseReportItem().getInnumber());
//					copyRow.setValue("markno", course.getCourseTaskMarkList().size());
//					copyRow.setValue("unMarked", String.valueOf(examinationReportDao.selectExaminationReportByMakeState(course.getId(), false, "forCourse").size()));
					Map<String, Integer> map = course.passAndCompleteNum(dao, true);
					int empCount = course.getEmployeeCount(dao);
					double coursePassRate = empCount != 0 ? map.get("passNum") / empCount * 100 : 0;
					double courseCompleteRate = empCount != 0 ? map.get("completeNum") / empCount * 100 : 0;
					copyRow.setValue("coursePassRate", df.format(coursePassRate));
					copyRow.setValue("courseCompleteRate", df.format(courseCompleteRate));
					dataRowList.add(copyRow);
					data.put("id", copyRow.getValue("id"));
					data.put("lecturer", copyRow.getValue("lecturer"));
					data.put("lecturerids", copyRow.getValue("lecturerids"));
					data.put("ltype", copyRow.getValue("ltype"));
					data.put("professionalType", copyRow.getValue("professionalType"));
					data.put("lecturerLevel", copyRow.getValue("lecturerLevel"));
					data.put("lecPassRate", copyRow.getValue("lecPassRate"));
					data.put("lecCompleteRate", copyRow.getValue("lecCompleteRate"));
					data.put("cid", copyRow.getValue("cid"));
					data.put("name", copyRow.getValue("name"));
					data.put("start", copyRow.getValue("start"));
					data.put("end", copyRow.getValue("end"));
					data.put("typeid", copyRow.getValue("typeid"));
					data.put("type", copyRow.getValue("type"));
					data.put("isopen", copyRow.getValue("isopen"));
					data.put("isopentext", copyRow.getValue("isopentext"));
					data.put("score", copyRow.getValue("score"));
					data.put("creater", copyRow.getValue("creater"));
					data.put("creatertime", copyRow.getValue("creatertime"));
					data.put("stuno", copyRow.getValue("stuno"));
					data.put("coursePassRate", copyRow.getValue("coursePassRate"));
					data.put("courseCompleteRate", copyRow.getValue("courseCompleteRate"));
					datas.add(data);
					total++;
				}
			}
			// 放入缓存
			obj.put("total", courseTotal);
			obj.put("data", datas);
			redisStringUtil.set(key, obj.toJSONString(), RedisUtilBase.ONEWEEK);

			/*
			if (request.getParameter("sidx").toString().equals("lecturer")) {    // 按讲师名称排序
				compatorList(request, dataRowList, "lecturer","String");
			}

			if (request.getParameter("sidx").toString().equals("ltype")) {    // 按讲师类型排序
				compatorList(request, dataRowList, "ltype","String");
			}

			if (request.getParameter("sidx").toString().equals("name")) {//按课程名称排序
				compatorList(request, dataRowList, "name","String");
			}

			if (request.getParameter("sidx").toString().equals("type")) {//按分类排序
				compatorList(request, dataRowList, "type","String");
			}

			if (request.getParameter("sidx").toString().equals("score")) {//按学分排序
				compatorList(request, dataRowList, "score","Double");
			}

			if (request.getParameter("sidx").toString().equals("isopentext")) {//按是否开放排序
				compatorList(request, dataRowList, "isopentext","String");
			}

			if (request.getParameter("sidx").toString().equals("creater")) {//按创建人排序
				compatorList(request, dataRowList, "creater","String");
			}

			if (request.getParameter("sidx").toString().equals("creatertime")) {//按创建时间排序
				compatorList(request, dataRowList, "creatertime","String");
			}

			if (request.getParameter("sidx").toString().equals("start")) {//按开始时间排序
				compatorList(request, dataRowList, "start","String");
			}

			if (request.getParameter("sidx").toString().equals("end")) {//按结束时间排序
				compatorList(request, dataRowList, "end","String");
			}

			if (request.getParameter("sidx").toString().equals("stuno")) {//按学员人数排序
				compatorList(request, dataRowList, "stuno","Integer");
			}

			if (request.getParameter("sidx").toString().equals("unMarked")) {//按考试待批阅排序
				compatorList(request, dataRowList, "unMarked","String");
			}

			if (request.getParameter("sidx").toString().equals("markno")) {//按笔记数排序
				compatorList(request, dataRowList, "markno","Integer");
			}

			if (request.getParameter("sidx").toString().equals("questionno")) {//按问答数排序
				compatorList(request, dataRowList, "questionno","Integer");
			}

			if (request.getParameter("sidx").toString().equals("remark")) {//按备注排序
				compatorList(request, dataRowList, "remark","String");
			}

			if (request.getParameter("sidx").toString().equals("goal")) {//按简介排序
				compatorList(request, dataRowList, "goal","String");
			}
			*/
		}
		
		//前面已经进行了分页查询
		for (DataRow dataRow : dataRowList) {
			oTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, courseTotal);
	}
	
	//对List集合中数据进行排序
	public void compatorList(HttpServletRequest request,List<DataRow>dataRowList,String parm,String dataType){
		
		if(dataType.equals("String")){
			if(request.getParameter("sord").toString().equalsIgnoreCase("asc")){//升序			
				dataRowList.sort((o1, o2) -> (o1.getValue(parm).toString()).compareTo( o2.getValue(parm).toString()));
			}else if(request.getParameter("sord").toString().equalsIgnoreCase("desc")){//降序
				dataRowList.sort((o1, o2) -> ( o2.getValue(parm).toString()).compareTo(  o1.getValue(parm).toString()));
				//Collections.reverse(dataRowList);//倒序
			}
		}else if(dataType.equals("Integer")){
			
			//排序 默认根据时间排序
			Comparator<DataRow> qComparator=null;
			qComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Integer v1=Integer.parseInt(o1.getValue(parm).toString());
					Integer v2=Integer.parseInt(o2.getValue(parm).toString());
					
					return v1.compareTo(v2);
				}
			};
			if(request.getParameter("sord").equals("desc")) {
				qComparator=qComparator.reversed();
			}
			dataRowList.sort(qComparator);
		}else if(dataType.equals("Double")){
			
			//排序 默认根据时间排序
			Comparator<DataRow> qComparator=null;
			qComparator=new Comparator<DataRow>() {
				@Override
				public int compare(DataRow o1, DataRow o2) {
					Double v1=Double.parseDouble(o1.getValue(parm).toString());
					Double v2=Double.parseDouble(o2.getValue(parm).toString());
					
					return v1.compareTo(v2);
				}
			};
			if(request.getParameter("sord").equals("desc")) {
				qComparator=qComparator.reversed();
			}
			dataRowList.sort(qComparator);
		}
		
	}

	public JSONObject uploadVideoFile(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			try {
				String strEx = "";
				String filePath = ""; 
				int index = fromFile.getOriginalFilename().lastIndexOf(".");

				if(index >= 0)
				{
					strEx = fromFile.getOriginalFilename().substring( index);
				}

				String  id = UUID.randomUUID().toString();
				filePath =  "/resource/" + request.getParameter("type") + "/" + id;

				filePath = filePath+strEx ;	


				distributionBase.upload(fromFile, filePath);// 写入到文件	
				return OperResult.CreateResult(OperResult.Success, filePath);

			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1966")+"");
			}
		}else{
			return OperResult.CreateResult(OperResult.Success, "");
		}
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryresourceanayze(HttpServletRequest request) {
	    JSONObject resultObj = new JSONObject();

		ResourceNode resourceNode = dao.findById("7", ResourceNode.class);    // 资源库
		ResourceNode coursewareNode = dao.findById("8", ResourceNode.class);    // 课件库
		ResourceNode videoNode = dao.findById("9", ResourceNode.class);    // 视频库
		ResourceNode bookNode = dao.findById("10", ResourceNode.class);    // 图书库
		List<ResourceItem> resourceList = new ArrayList<>();
		resourceNode.getResourceAllItemList(dao, resourceList);
		List<ResourceItem> coursewareList = new ArrayList<>();
		coursewareNode.getResourceAllItemList(dao, coursewareList);
		List<ResourceItem> videoList = new ArrayList<>();
		videoNode.getResourceAllItemList(dao, videoList);
		List<ResourceItem> bookList = new ArrayList<>();
		bookNode.getResourceAllItemList(dao, bookList);

		Comparator<ResourceItem> collectComparator = new Comparator<ResourceItem>() {
			@Override
			public int compare(ResourceItem o1, ResourceItem o2) {
				if (o1.getCollectCount() < o2.getCollectCount()) {
					return -1;
				}
				if (o1.getCollectCount() == o2.getCollectCount()) {
					return 0;
				}
				return 1;
			}
		};
		collectComparator = collectComparator.reversed();
		Comparator<ResourceItem> viewComparator = new Comparator<ResourceItem>() {
			@Override
			public int compare(ResourceItem o1, ResourceItem o2) {
				if (o1.getViewCount() < o2.getViewCount()) {
					return -1;
				}
				if (o1.getViewCount() == o2.getViewCount()) {
					return 0;
				}
				return 1;
			}
		};
		viewComparator = viewComparator.reversed();

		int maxNum = 5;
		
		JSONArray resourceCollect = new JSONArray();
		resourceList.sort(collectComparator);
		for (int i = 0; i < resourceList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", resourceList.get(i).getName());
			jsonObject.put("number", resourceList.get(i).getCollectCount());
			resourceCollect.add(jsonObject);
		}
		resultObj.put("resourceCollect", resourceCollect);
		JSONArray resourceView = new JSONArray();
		resourceList.sort(viewComparator);
		for (int i = 0; i < resourceList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", resourceList.get(i).getName());
			jsonObject.put("number", resourceList.get(i).getViewCount());
			resourceView.add(jsonObject);
		}
		resultObj.put("resourceView", resourceView);

		JSONArray coursewareCollect = new JSONArray();
		coursewareList.sort(collectComparator);
		for (int i = 0; i < coursewareList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", coursewareList.get(i).getName());
			jsonObject.put("number", coursewareList.get(i).getCollectCount());
			coursewareCollect.add(jsonObject);
		}
		resultObj.put("coursewareCollect", coursewareCollect);
		JSONArray coursewareView = new JSONArray();
		coursewareList.sort(viewComparator);
		for (int i = 0; i < coursewareList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", coursewareList.get(i).getName());
			jsonObject.put("number", coursewareList.get(i).getViewCount());
			coursewareView.add(jsonObject);
		}
		resultObj.put("coursewareView", coursewareView);

		JSONArray videoCollect = new JSONArray();
		videoList.sort(collectComparator);
		
		for (int i = 0; i < videoList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", videoList.get(i).getName());
			jsonObject.put("number", videoList.get(i).getCollectCount());
			videoCollect.add(jsonObject);
		}
		resultObj.put("videoCollect", videoCollect);
		JSONArray videoView = new JSONArray();
		videoList.sort(viewComparator);
		for (int i = 0; i < videoList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", videoList.get(i).getName());
			jsonObject.put("number", videoList.get(i).getViewCount());
			videoView.add(jsonObject);
		}
		resultObj.put("videoView", videoView);

		JSONArray bookCollect = new JSONArray();
		bookList.sort(collectComparator);
		for (int i = 0; i < bookList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", bookList.get(i).getName());
			jsonObject.put("number", bookList.get(i).getCollectCount());
			bookCollect.add(jsonObject);
		}
		resultObj.put("bookCollect", bookCollect);
		JSONArray bookView = new JSONArray();
		bookList.sort(viewComparator);
		for (int i = 0; i < bookList.size() && i < maxNum; ++i) {
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("title", bookList.get(i).getName());
			jsonObject.put("number", bookList.get(i).getViewCount());
			bookView.add(jsonObject);
		}
		resultObj.put("bookView", bookView);

		return resultObj;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectKnowledgeFile(HttpServletRequest request) {
		// TODO Auto-generated method stub

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();

		//获取当前知识库所有资源节点下的文件
		ResourceNode oNode = dao.findById(request.getParameter("id"), ResourceNode.class);
		String fileType=request.getParameter("type");
		List<CommTree> oChildList = new ArrayList<CommTree>();

		oNode.getAllChildrenList(oChildList);

		String strid = "";

		for (CommTree iter : oChildList) {
			if (strid.isEmpty()) {
				strid = " \'" + iter.getId() + "\'";
			} else {
				strid += ", \'" + iter.getId() + "\'";
			}
		}

		oFitlerList.add("Q.owner.id  in (" + strid + ")");
		oFitlerList.add("Q.resourceType=\'" + fileType + "\'");
		oFitlerList.add("(Q.isDel = 0 or Q.isDel is null)");
		if (request.getParameter("code") != null && !request.getParameter("code").toString().isEmpty()) {
			oFitlerList.add("Q.code like \'%" + request.getParameter("code") + "%\'");
		}

		if (request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		
		if (request.getParameter("start") != null && !request.getParameter("start").isEmpty()) {
			oFitlerList.add(" Q.updateTime >= \'" + request.getParameter("start") +"\'" );
		}
		if (request.getParameter("end") != null && !request.getParameter("end").isEmpty()) {
			SimpleDateFormat sdf= new SimpleDateFormat("yyyy-MM-dd");
			java.util.Date date;
			try {
				date = sdf.parse(request.getParameter("end").toString());
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(date);
				calendar.add(Calendar.DAY_OF_MONTH, 1);//时间添加一天的时间
				oFitlerList.add(" Q.updateTime < \'" +sdf.format(calendar.getTime()) +"\'" );
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		String order = "";
		if (request.getParameter("sidx").toString().equals("code")) {
			order = " order by Q.code " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("resourcetype")) {
			order = " order by Q.resourceType " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("name")) {
			order = " order by Q.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("viewcount")) {
			order = " order by Q.viewCount " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("collectcount")) {
			order = " order by Q.collectCount " + request.getParameter("sord").toString();
		}
		
		if (request.getParameter("sidx").toString().equals("remark")) {
			order = " order by Q.remark " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("type")) {
			order = " order by Q.owner.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("lastEmployee")) {
			order = " order by Q.employee.name " + request.getParameter("sord").toString();
		}
		if (request.getParameter("sidx").toString().equals("updatetime")) {
			order = " order by Q.updateTime " + request.getParameter("sord").toString();
		}
		List<ResourceItem> oQuartersList = dao.findByHQL(
				"from ResourceItem as Q " + TableHelper.buildfilter(oFitlerList, true) + order, ResourceItem.class,
				nStartIndex, nRowsCount);

		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from ResourceItem  as Q " + TableHelper.buildfilter(oFitlerList, true))
				.toString());

		Employee curEmployee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);

		for (ResourceItem iter : oQuartersList) {
			DataRow oRow = oTable.newRow();

			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("remark", iter.getRemark());
			oRow.setValue("type", iter.getOwner().getName());
			oRow.setValue("oper", "");

			oRow.setValue("viewcount", iter.getViewCount());
			oRow.setValue("collectcount", iter.getCollectCount());
			
			oRow.setValue("filename", iter.getFileName());
			oRow.setValue("resourcetypetext", iter.getResourceTypeText());
			oRow.setValue("resourcetype", iter.getResourceType());
			if (iter.getColectionMap().containsKey(curEmployee.getId())) {
				oRow.setValue("hasCollection", "1");
			} else {
				oRow.setValue("hasCollection", "0");
			}

			boolean hasView = false;
			boolean hasDownLoad = false;

			JSONObject right = new JSONObject();

			right.put("hasView", "0");
			right.put("hasDownLoad", "0");
			iter.getOwner().getUserRight(dao, dao.findById(GlobalInfo.getUserInfo(), Employee.class), right);
			oRow.setValue("viewRight", right.getString("hasView"));
			oRow.setValue("downLoadRight", right.getString("hasDownLoad"));
			oRow.setValue("lastEmployee", iter.getEmployee() == null ? "" : iter.getEmployee().getName());
			oRow.setValue("updatetime", iter.getUpdateTime() == null ? "" : iter.getUpdateTime().toString());

			if(iter.getResourceType().equals("8"))
			{
				oRow.setValue("preVewUrl", iter.getOuturl());
			}
			else
			{
			if (iter.getResourceType().equals("1")) {
				String str = iter.getPerViewfilePath();

				List<String> otempList = CommonHelper.splitToArry(str, ",");

				String strTemp = null;

				for (String Siter : otempList) {
					if (strTemp == null) {
						strTemp = distributionBase.fileUrl(Siter);
					} else {
						strTemp += "," + distributionBase.fileUrl(Siter);
					}
				}

				oRow.setValue("preVewUrl", strTemp);

			} else {

				oRow.setValue("preVewUrl", distributionBase.fileUrl(iter.getPerViewfilePath()));
			}

			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}

	/**获取资源文件的历史版本
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject selectResourceVession(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * nRowsCount;

		String id=request.getParameter("id");

		String type=request.getParameter("type");		

		ResourceItem resourceItem=dao.findById(id,ResourceItem.class);
		
		//查询是否含有管理员权限
 	    boolean adminRight = resourceItem.getOwner().isAdmin(dao, dao.findById(GlobalInfo.getUserInfo(), Employee.class));

		List<ResourceItem> historySource=resourceItem.getHistoyResourceItems();

		String name=request.getParameter("name");

		List<ResourceItem>historySourceBases =historySource != null ? historySource.stream().collect(Collectors.toList()) : new ArrayList<>();

		historySourceBases.add(resourceItem);
		
		List<ResourceItem>historySourceAll=historySourceBases.stream().collect(Collectors.toList());//记录全部

		historySourceBases = historySourceBases.stream().filter(q->((name == null ||  name.isEmpty() ) || q.getName().contains(name))  ).collect(Collectors.toList());
		
//		Comparator<ResourceItem> qComparator=new Comparator<ResourceItem>() {
//			@Override
//			public int compare(ResourceItem o1, ResourceItem o2) {
//				
//				String t1=o1.getUpdateTime() != null ? o1.getUpdateTime().toString() : "";
//				String t2=o2.getUpdateTime() != null ? o2.getUpdateTime().toString() : "";
//				return t1.compareTo(t2);
//			}
//		};
//		qComparator=qComparator.reversed();//时间倒序
//		historySourceBases.sort(qComparator);
		
		JSONObject right = new JSONObject();
		right.put("hasView", "0");
		right.put("hasDownLoad", "0");
		//这里不能提取到外面，因为根节点下的子节点用户权限可能不一样，不能用一个节点判断其下所有结点的权限
		resourceItem.getOwner().getUserRight(dao, dao.findById(GlobalInfo.getUserInfo(), Employee.class), right);
		
		
		String hasView = right.getString("hasView");
		String hasDownLoad =  right.getString("hasDownLoad");		
			

		//根据hasView=0同时hasDownLoad=0作为判断依据，任务用户是否有当前资源的权限，若无权限，则该资源不显示
		if( hasView.equals("0") && hasDownLoad.equals("0") ){
			historySourceBases=new ArrayList<>();
		}
		
		List<ResourceItem> historySourceBasesFiter = historySourceBases.stream().collect(Collectors.toList());

		String sortType=request.getParameter("sord") != null ? request.getParameter("sord") : "desc" ;
		String sordName=request.getParameter("sidx") !=null ? request.getParameter("sidx") : "updatetime";
		//排序
		Comparator<ResourceItem> qComparator=null;
		
		if(sordName.equals("updatetime"))
		{
			Function<ResourceItem, Timestamp> titleFunction=ResourceItem::getUpdateTime;
			qComparator=Comparator.comparing(titleFunction);
		}
	 
 		if(sortType.equals("desc")) {
			
			qComparator=qComparator.reversed();//降序
		}
		if(qComparator!=null) {
			historySourceBasesFiter.sort(qComparator);
		}
		

		for (int i =nStartIndex; i < nStartIndex + nRowsCount && i < historySourceBasesFiter.size(); i++) {

			DataRow oRow = oTable.newRow();

			ResourceItem c_child=historySourceBasesFiter.get(i);

			oRow.setValue("id", c_child.getId());

			oRow.setValue("vessionNumber", historySourceAll.lastIndexOf(c_child));

			oRow.setValue("name", c_child.getName());

			oRow.setValue("resourcetype", c_child.getResourceType());

			oRow.setValue("resourcetypeText", c_child.getResourceTypeText());

			oRow.setValue("updater", c_child.getEmployee() == null ? "" : c_child.getEmployee().getName());

			oRow.setValue("updatetime", c_child.getUpdateTime() == null ? "" : c_child.getUpdateTime().toString());

			oRow.setValue("viewcount", c_child.getViewCount());

			oRow.setValue("collectcount", c_child.getCollectCount());

			//返回文件预览地址
			if(c_child.getResourceType().equals("8"))
			{
				oRow.setValue("previewUrl", c_child.getOuturl());
			}
			else
			{
				if (c_child.getResourceType().equals("1")) {
					String str = c_child.getPerViewfilePath();

					List<String> otempList = CommonHelper.splitToArry(str, ",");

					String strTemp = null;

					for (String Siter : otempList) {
						if (strTemp == null) {
							strTemp = distributionBase.fileUrl(Siter);
						} else {
							strTemp += "," + distributionBase.fileUrl(Siter);
						}
					}

					oRow.setValue("previewUrl", strTemp);

				} else {

					oRow.setValue("previewUrl", distributionBase.fileUrl(c_child.getPerViewfilePath()));
				}

			}

			oRow.setValue("viewRight", hasView);
			oRow.setValue("downLoadRight", hasDownLoad);
			
			oRow.setValue("adminRight", adminRight ?  "1" : "0");

			oTable.addRow(oRow);
		}

		return TableHelper.createJsonFromTable(request, oTable,historySourceBases.size());

	}

	public RedisStringUtil getRedisStringUtil() {
		return redisStringUtil;
	}

	public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
		this.redisStringUtil = redisStringUtil;
	}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject changeResourceVerPostion(HttpServletRequest request) throws CloneNotSupportedException {


		String sourceid =request.getParameter("sourceid");
		String changeid=request.getParameter("id");

		ResourceItem oNode = dao.findById(sourceid, ResourceItem.class);
		ResourceItem ochangeNode = dao.findById(changeid, ResourceItem.class);

		List<ResourceItem> historyItems =oNode.getHistoyResourceItems() != null ?  oNode.getHistoyResourceItems() : new ArrayList<ResourceItem>();

		Map<String,ResourceItemCollectLog>  sourceCollectMap=oNode.getColectionMap();
		
		for(ResourceItem item: historyItems) {

			if(item.equals(ochangeNode)) {
				
				ResourceNode  owner =oNode.getOwner();
				ResourceItem nodeTemp = new ResourceItem();
				nodeTemp.clone(oNode);
				
				oNode.clone(ochangeNode);
				oNode.setOwner(owner);
				
				ochangeNode.clone(nodeTemp);
				
				dao.update(ochangeNode);
								
				
				for(ResourceItem im: historyItems) {

					if(im.getId().equals(changeid)) {
						oNode.getHistoyResourceItems().add(ochangeNode);
					}else {
						oNode.getHistoyResourceItems().add(im);
					}
				}
				
				//复制收藏的人员对象
 				if(sourceCollectMap != null) {
					for(String key : sourceCollectMap.keySet()) {
						ResourceItemCollectLog log=sourceCollectMap.get(key);
						log.setResourceItem(oNode);
						oNode.getColectionMap().put(key, log);
					}
				}
				
				
				dao.update(oNode);			
				return OperResult.CreateResult(OperResult.Success);
			}
		}
		return OperResult.CreateResult(OperResult.Failed);

	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject updateResourceNode(HttpServletRequest request) {
        
        JSONArray ids=JSON.parseArray(request.getParameter("ids"));
        ResourceNode node=dao.findById(request.getParameter("id"),ResourceNode.class);
        if(node==null) {
            return OperResult.CreateResult(OperResult.Failed);
        }
        for (Object object : ids) {
            String id=object.toString();
            ResourceItem item=dao.findById(id, ResourceItem.class);
            
            ResourceNode owner = item.getOwner();
            owner.getResourceItemList().remove(item);
            item.setOwner(null);
            dao.update(owner);
                        
            item.setOwner(node);
            node.getResourceItemList().add(item);
                       
        }
        return OperResult.CreateResult(OperResult.Success);
    }
	
	public boolean checkInnerLecturer(String eid ) {
		List<Lecturer> lectrueDaoList = lectrueDao.findByHQL("from Lecturer as E  where E.lecturerType =0  and E.innerLecturer.id = \'"+eid+"\' " );
		if(lectrueDaoList != null && lectrueDaoList.size() > 0) {
			return true;
		}
		return false;
	}

	/**
	 * 添加讲师专业类型
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addLecturerProfessionalType(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		LecturerProfessionalType parentNode = dao.findById(request.getParameter("parentNode"), LecturerProfessionalType.class);
		LecturerProfessionalType lecturerProfessionalType = new LecturerProfessionalType();
		dao.save(lecturerProfessionalType);
		lecturerProfessionalType.setName(request.getParameter("NodeContent"));
		lecturerProfessionalType.setCode(request.getParameter("Code"));
		lecturerProfessionalType.setParent(parentNode);
		lecturerProfessionalType.setDel(false);
		parentNode.getChildren().add(lecturerProfessionalType);

		if (StringUtils.isBlank(lecturerProfessionalType.getCode())) {
			int count = Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerProfessionalType as E ").toString());
			String newCodeStr = "";
			String hql = "";
			while (true) {
				Map<String, String> map = new HashMap<>();
				map.put("no", String.valueOf(count));
				newCodeStr = CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.Lecturer_Professional_Type_Code, map, dao, dao.getSession());
				hql = "select count(*) from LecturerProfessionalType as E where E.code = \'" + newCodeStr + "\' and E.id != \'" + lecturerProfessionalType.getId() + "\'";
				if (Integer.parseInt(dao.findCountByHQL(hql).toString()) == 0) {
					break;
				} else {
					count++;
				}
			}
			lecturerProfessionalType.setCode(newCodeStr);
		}
		if (Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerProfessionalType as E where E.code = \'" + lecturerProfessionalType.getCode() + "\' and E.id != \'" + lecturerProfessionalType.getId() + "\'").toString()) > 0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1440") + "," + LangHelper.getMessage("auto_638") + lecturerProfessionalType.getCode() + LangHelper.getMessage("auto_1441"));
		}
		resultObj.put("id", lecturerProfessionalType.getId());
		resultObj.put("code", lecturerProfessionalType.getCode());

		return OperResult.CreateResult(OperResult.Success, resultObj.toString());
	}

	/**
	 * 编辑讲师专业类型
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editLecturerProfessionalType(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		LecturerProfessionalType lecturerProfessionalType = dao.findById(request.getParameter("id"), LecturerProfessionalType.class);
		lecturerProfessionalType.setName(request.getParameter("NodeContent"));
		lecturerProfessionalType.setCode(request.getParameter("Code"));
		dao.update(lecturerProfessionalType);

		if (StringUtils.isBlank(lecturerProfessionalType.getCode())) {
			int count = Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerProfessionalType as E ").toString());
			String newCodeStr = "";
			String hql = "";
			while (true) {
				Map<String, String> map = new HashMap<>();
				map.put("no", String.valueOf(count));
				newCodeStr = CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.Lecturer_Professional_Type_Code, map, dao, dao.getSession());
				hql = "select count(*) from LecturerLevel as E where E.code = \'" + newCodeStr + "\' and E.id != \'" + lecturerProfessionalType.getId() + "\'";
				if (Integer.parseInt(dao.findCountByHQL(hql).toString()) == 0) {
					break;
				} else {
					count++;
				}
			}
			lecturerProfessionalType.setCode(newCodeStr);
		}
		if (Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerProfessionalType as E where E.code = \'" + lecturerProfessionalType.getCode() + "\' and E.id != \'" + lecturerProfessionalType.getId() + "\'").toString()) > 0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1440") + "," + LangHelper.getMessage("auto_638") + lecturerProfessionalType.getCode() + LangHelper.getMessage("auto_1441"));
		}
		resultObj.put("id", lecturerProfessionalType.getId());
		resultObj.put("code", lecturerProfessionalType.getCode());

		return OperResult.CreateResult(OperResult.Success, resultObj.toString());
	}

	/**
	 * 删除讲师专业类型
	 * @param request
	 * @return
	 */
	public JSONObject deleteLecturerProfessionalType(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			LecturerProfessionalType lecturerProfessionalType = dao.findById(session, request.getParameter("id"), LecturerProfessionalType.class);
			if (!lecturerProfessionalType.getLecturerLevelSet().isEmpty()) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0731"));
			}
			if (!lecturerProfessionalType.getChildren().isEmpty()) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1443"));
			}
			lecturerProfessionalType.setLecturerLevelSet(null);
			lecturerProfessionalType.setChildren(null);
			lecturerProfessionalType.setParent(null);
			lecturerProfessionalType.setDel(true);
			dao.update(session, lecturerProfessionalType);

			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
			}
		} catch (Exception e) {
			return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 讲师专业类型树节点信息
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryLecturerProfessionalType(HttpServletRequest request) {
		LecturerProfessionalType root = dao.findById(LecturerProfessionalType.RootId, LecturerProfessionalType.class);

		return root.getTree();
	}

	/**
	 * 新增讲师级别
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addLecturerLevel(HttpServletRequest request) {
		LecturerLevel lecturerLevel = new LecturerLevel();
		LecturerProfessionalType lecturerProfessionalType = dao.findById(request.getParameter("parentid"), LecturerProfessionalType.class);
		lecturerProfessionalType.getLecturerLevelSet().add(lecturerLevel);
		lecturerLevel.setName(request.getParameter("levelName"));
		lecturerLevel.setCode(request.getParameter("Code"));
		lecturerLevel.setDesc(request.getParameter("desc"));
		lecturerLevel.setOwnerType(lecturerProfessionalType);
		lecturerLevel.setDel(false);
		dao.save(lecturerLevel);

		// 自动生成编码
		if (StringUtils.isBlank(lecturerLevel.getCode())) {
			int count = Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerLevel as E ").toString());
			String newCodeStr = "";
			String hql = "";
			while (true) {
				Map<String, String> map = new HashMap<>();
				map.put("no", String.valueOf(count));
				newCodeStr = CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.Lecturer_Level_Code, map, dao, dao.getSession());
				hql = "select count(*) from LecturerLevel as E where E.code = \'" + newCodeStr + "\' and E.id != \'" + lecturerLevel.getId() + "\'";
				if (Integer.parseInt(dao.findCountByHQL(hql).toString()) == 0) {
					break;
				} else {
					count++;
				}
			}
			lecturerLevel.setCode(newCodeStr);
		}
		if (Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerLevel as E where E.code = \'" + lecturerLevel.getCode() + "\' and E.id != \'" + lecturerLevel.getId() + "\'").toString()) > 0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1440") + "," + LangHelper.getMessage("auto_638") + lecturerLevel.getCode() + LangHelper.getMessage("auto_1441"));
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 编辑讲师级别
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editLecturerLevel(HttpServletRequest request) {
		LecturerLevel lecturerLevel = dao.findById(request.getParameter("id"), LecturerLevel.class);
		lecturerLevel.setName(request.getParameter("levelName"));
		lecturerLevel.setCode(request.getParameter("Code"));
		lecturerLevel.setDesc(request.getParameter("desc"));

		// 自动生成编码
		if (StringUtils.isBlank(lecturerLevel.getCode())) {
			int count = Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerLevel as E ").toString());
			String newCodeStr = "";
			String hql = "";
			while (true) {
				Map<String, String> map = new HashMap<>();
				map.put("no", String.valueOf(count));
				newCodeStr = CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.Lecturer_Level_Code, map, dao, dao.getSession());
				hql = "select count(*) from LecturerLevel as E where E.code = \'" + newCodeStr + "\' and E.id != \'" + lecturerLevel.getId() + "\'";
				if (Integer.parseInt(dao.findCountByHQL(hql).toString()) == 0) {
					break;
				} else {
					count++;
				}
			}
			lecturerLevel.setCode(newCodeStr);
		}
		if (Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerLevel as E where E.code = \'" + lecturerLevel.getCode() + "\' and E.id != \'" + lecturerLevel.getId() + "\'").toString()) > 0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1440") + "," + LangHelper.getMessage("auto_638") + lecturerLevel.getCode() + LangHelper.getMessage("auto_1441"));
		}
		dao.update(lecturerLevel);

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 删除讲师级别
	 * @param request
	 * @return
	 */
	public JSONObject deleteLecturerLevel(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				LecturerLevel lecturerLevel = dao.findById(session, id, LecturerLevel.class);
				lecturerLevel.getOwnerType().getLecturerLevelSet().remove(lecturerLevel);
				lecturerLevel.setOwnerType(null);
				lecturerLevel.setDel(true);
				dao.update(session, lecturerLevel);
			}

			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}

	/**
	 * 查询讲师级别
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryLecturerLevel(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;

		List<String> filterList = new ArrayList<>();
		filterList.add("(E.isDel is null or E.isDel = 0)");
		String typeId = StringUtils.isNotBlank(request.getParameter("id")) ? request.getParameter("id") : LecturerProfessionalType.RootId;
		if (StringUtils.isNotBlank(request.getParameter("id"))) {
			filterList.add("E.ownerType.id = \'" + typeId + "\'");
		} else {
			LecturerProfessionalType lecturerProfessionalType = dao.findById(typeId, LecturerProfessionalType.class);
			String str = "";
			List<LecturerProfessionalType> children = new ArrayList<>();
			lecturerProfessionalType.getAllChildrenList(children);
			for (LecturerProfessionalType child : children) {
				if (str.isEmpty()) {
					str = "\'" + child.getId() + "\'";
				} else {
					str += ",\'" + child.getId() + "\'";
				}
			}
			if (!str.isEmpty()) {
				filterList.add("E.ownerType.id in (" + str + ")");
			} else {
				return TableHelper.createJsonFromTable(request, dataTable, total);
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}

		String order = "";
		if (StringUtils.isBlank(request.getParameter("sidx"))) {
			order = " order by E.code desc";
		} else {
			if (request.getParameter("sidx").equals("code")) {
				order = " order by E.code " + request.getParameter("sord");
			} else if (request.getParameter("sidx").equals("name")) {
				order = " order by E.name " + request.getParameter("sord");
			} else if (request.getParameter("sidx").equals("desc")) {
				order = " order by E.desc " + request.getParameter("sord");
			}
		}
		List<LecturerLevel> lecturerLevelList = dao.findByHQL("from LecturerLevel as E " + TableHelper.buildfilter(filterList, true) + order, LecturerLevel.class, startIndex, rows);
		total = Integer.parseInt(dao.findCountByHQL("select count(*) from LecturerLevel as E " + TableHelper.buildfilter(filterList, true)).toString());

		for (LecturerLevel lecturerLevel : lecturerLevelList) {
			DataRow dataRow = dataTable.newRow();
			dataRow.setValue("id", lecturerLevel.getId());
			dataRow.setValue("code", lecturerLevel.getCode());
			dataRow.setValue("name", lecturerLevel.getName());
			dataRow.setValue("desc", lecturerLevel.getDesc());
			dataRow.setValue("typeid", lecturerLevel.getOwnerType().getId());
			dataRow.setValue("typeName", lecturerLevel.getOwnerType().getName());
			dataTable.addRow(dataRow);
		}

		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
}

