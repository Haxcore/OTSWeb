package com.supcon.organizeWeb.server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sinopec.siam.provisioning.entity.EventType;
import com.supcon.Mediator.IMediator;
import com.supcon.Mediator.IWebServer;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableOperType;
import com.supcon.TableObj.TableState;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.CommonCode;
import com.supcon.commonResource.Entity.DataDictionaryClass;
import com.supcon.commonResource.Entity.DataDictionaryItem;
import com.supcon.commonResource.Entity.RequestResultMap;
import com.supcon.commonResource.Entity.enumClass.Boolean_Enum;
import com.supcon.commonResource.Entity.enumClass.CommTreeRoot_Enum;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.MQEvent;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.ExportExcelUtil;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.HttpRequestUtil;
import com.supcon.commonResource.HttpsRequestUtils;
import com.supcon.commonResource.ImportExcelUtil;
import com.supcon.commonResource.JobTask.JobTaskBase;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.SMUtil;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.commonResource.util.RedisUtilBase;
import com.supcon.commonResource.util.TokenUtil;
import com.supcon.organizeEntity.ActiveEmployee;
import com.supcon.organizeEntity.Antecedents;
import com.supcon.organizeEntity.ApplyADITable;
import com.supcon.organizeEntity.Certificate;
import com.supcon.organizeEntity.CompanyOrg;
import com.supcon.organizeEntity.Degree;
import com.supcon.organizeEntity.DegreeAuthorityItem;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.ESEmployee;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Employee.EmployeeSex;
import com.supcon.organizeEntity.EmployeeCef;
import com.supcon.organizeEntity.EmployeePendingSet;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Honor;
import com.supcon.organizeEntity.LecturerProfessionalType;
import com.supcon.organizeEntity.PendingTableItem;
import com.supcon.organizeEntity.PositionItem;
import com.supcon.organizeEntity.PositionType;
import com.supcon.organizeEntity.ProfessionalQualification;
import com.supcon.organizeEntity.ProfessionalTitle;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.RemoteRecord;
import com.supcon.organizeEntity.RoleGroup;
import com.supcon.organizeEntity.Visitor;
import com.supcon.organizeEntity.VisitorCompany;
import com.supcon.organizeEntity.WorkOutItem;
import com.supcon.organizeEntity.enumClass.EmployeePeopleMsgDic_enum;
import com.supcon.organizeEntity.enumClass.Employee_enum;
import com.supcon.organizeEntity.enumClass.ProQualityGrade_Enum;
import com.supcon.organizeEntity.enumClass.ProTitleGrade_Enum;
import com.supcon.organizeEntity.enumClass.ProTitleReviewMethod_Enum;
import com.supcon.organizeEntity.mainDataSync.MainDataEmployeeInterface;
import com.supcon.organizeEntity.mainDataSync.MainDataOrganizeInterface;
import com.supcon.organizeEntity.mainDataSync.MainDataPostInterface;
import com.supcon.organizeEntity.mainDataSync.MainDataRoleInterface;
import com.supcon.organizeEntity.mainDataSync.TPT.RoleFeignResp;
import com.supcon.organizeEntity.mainDataSync.TPT.TPTRole;
import com.supcon.organizeEntity.mainDataSync.TPT.WsTPTEntity;
import com.supcon.organizeWeb.JobTask.Impl.JJSHSynOrgTask;
import com.supcon.organizeWeb.JobTask.Impl.ProCefEmailJobTask;
import com.supcon.organizeWeb.JobTask.Impl.SassSynJobTask;
import com.supcon.organizeWeb.JobTask.Impl.YSYBatchSysnUserTask;
import com.supcon.organizeWeb.JobTask.Impl.YSYSynOrgTask;
import com.supcon.organizeWeb.JobTaskReceiver.SaasOrgSynReceiver;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.organizeWeb.dao.PendingTableItemDao;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
@Component
public class OrganizeServer implements IWebServer {
	
	
	public IMediator mediator;
	public IMediator getMediator() {
		return mediator;
	}
	public void setMediator(IMediator pMediator) {
		this.mediator = pMediator;
	}
	
	private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	
	@Override
	public void getLeftMenu(HttpServletRequest request, JSONArray oJSONArray) {
		//if (mediator.hasAuthority("200014")) {//人员管理，add by chenzhuo at 20200304 

			JSONObject oEmployeeNode = new JSONObject();
			oEmployeeNode.put("id", "oEmployeeNode");
			oEmployeeNode.put("name",  ( "1000_employeemgr"));
			oEmployeeNode.put("icon", "fa fa-user");
			JSONArray EmployeeChildAry = new JSONArray();
			
			if (mediator.hasAuthority("200013")) {//部门管理，modify by chenzhuo at 20200304 200011->200013
				JSONObject oDepNode = new JSONObject();
				oDepNode.put("id", "oDepNode");
				oDepNode.put("name",  ( "1000_depmgr"));
				oDepNode.put("url", "organizeWeb/DepMgr.jsp");
				oDepNode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oDepNode);
			}		

			if (mediator.hasAuthority("200018")) {
				JSONObject oPeolpleNode = new JSONObject();
				oPeolpleNode.put("id", "oPeolpleNode");
				oPeolpleNode.put("name",  ( "1000_Peolplemgr"));
				oPeolpleNode.put("url", "organizeWeb/EmployeeMgr.jsp");
				oPeolpleNode.put("icon", "fa fa-user-o");
				EmployeeChildAry.add(oPeolpleNode);
			}
			if (mediator.hasAuthority("200020")) {
				JSONObject oPositionNode = new JSONObject();
				oPositionNode.put("id", "oPositionNode");
				oPositionNode.put("name",  ( "1000_Positionmgr"));
				oPositionNode.put("url", "organizeWeb/PositionSystem.jsp");
				oPositionNode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oPositionNode);
			}

		if (mediator.hasAuthority("_Lecturer_Level_MGR")) {    // 讲师级别管理
			JSONObject oLecturerLevelNode = new JSONObject();
			oLecturerLevelNode.put("id", "oLecturerLevelNode");
			oLecturerLevelNode.put("name", ("1000_LecturerLevelMgr"));
			oLecturerLevelNode.put("url", "organizeWeb/LecturerLevelMgr.jsp");
			oLecturerLevelNode.put("icon", "fa fa-user-circle-o");
			EmployeeChildAry.add(oLecturerLevelNode);
		}
			
			if (mediator.hasAuthority("2000ApplyADI")) {//学历学位申请
				JSONObject oAPINode = new JSONObject();
				oAPINode.put("id", "oAPINode");
				oAPINode.put("name",  (  "3000_147"));
				oAPINode.put("url", "organizeWeb/ApplyADIMgr.jsp");
				oAPINode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oAPINode);
			}
			
			if (mediator.hasAuthority("2000ADIList")) {//学历学位列表
				JSONObject oAPINode = new JSONObject();
				oAPINode.put("id", "oAPIListNode");
				oAPINode.put("name",  (  "3000_151"));
				oAPINode.put("url", "organizeWeb/DegreeList.jsp");
				oAPINode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oAPINode);
			}
			
			if (mediator.hasAuthority("2000HonorList")) {//荣誉信息列表
				JSONObject oAPINode = new JSONObject();
				oAPINode.put("id", "oHonorListNode");
				oAPINode.put("name",  (  "3000_155"));
				oAPINode.put("url", "organizeWeb/HonorList.jsp");
				oAPINode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oAPINode);
			}
//			if (mediator.hasAuthority("2000TalentMgr")) {//人才库
//				JSONObject oAPINode = new JSONObject();
//				oAPINode.put("id", "oTalentMgrNode");
//				oAPINode.put("name",  (  "3000_177"));
//				oAPINode.put("url", "organizeWeb/TalentMgr.jsp");
//				oAPINode.put("icon", "fa fa-user-circle-o");
//				EmployeeChildAry.add(oAPINode);
//			}
			
			if (mediator.hasAuthority("2000VisitorMgr")) {//访客管理
				JSONObject oPeolpleNode = new JSONObject();
				oPeolpleNode.put("id", "oVisitorMgrNode");
				oPeolpleNode.put("name",  ( "3000_200"));
				oPeolpleNode.put("url", "organizeWeb/VisitorMgr.jsp");
				oPeolpleNode.put("icon", "fa fa-user-o");
				EmployeeChildAry.add(oPeolpleNode);
			}
			
			if (mediator.hasAuthority("2000VisitorCompanyMgr")) {//访客公司管理
				JSONObject oPeolpleNode = new JSONObject();
				oPeolpleNode.put("id", "oVisitorCompanyMgrNode");
				oPeolpleNode.put("name",  (  "3000_201"));
				oPeolpleNode.put("url", "organizeWeb/VisitorCompanyMgr.jsp");
				oPeolpleNode.put("icon", "fa fa-user-o");
				EmployeeChildAry.add(oPeolpleNode);
			}
			
			if (mediator.hasAuthority("2000CompanyORGMgr")) {//公司管理
				JSONObject oPeolpleNode = new JSONObject();
				oPeolpleNode.put("id", "0CompanyORGMgrNode");
				oPeolpleNode.put("name",  (  "z_0621"));
				oPeolpleNode.put("url", "organizeWeb/companyOrgMgr.jsp");
				oPeolpleNode.put("icon", "fa fa-user-o");
				EmployeeChildAry.add(oPeolpleNode);
			}
			
			
			if (mediator.hasAuthority("2000ManageSign")) {//电子签名管理
				JSONObject oDepNode = new JSONObject();
				oDepNode.put("id", "2000ManageSignNode");
				oDepNode.put("name",   "z_0247");
				oDepNode.put("url", "organizeWeb/SignatureMgr.jsp");
				oDepNode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oDepNode);
			}
			
			if (mediator.hasAuthority("SkillCertificateMg")) {//技能证书管理
				JSONObject oDepNode = new JSONObject();
				oDepNode.put("id", "SkillCertificateMgrNode");
				oDepNode.put("name",   "z_0612");
				oDepNode.put("url", "organizeWeb/SkillCertificateMgr.jsp");
				oDepNode.put("icon", "fa fa-user-circle-o");
				EmployeeChildAry.add(oDepNode);
			}

		if (mediator.hasAuthority("_Administrator_MGR")) {    // 管理员管理
			JSONObject oAdministratorNode = new JSONObject();
			oAdministratorNode.put("id", "oAdministratorNode");
			oAdministratorNode.put("name", ("x_0736"));
			oAdministratorNode.put("url", "organizeWeb/AdministratorMgr.jsp");
			oAdministratorNode.put("icon", "fa fa-user-circle-o");
			EmployeeChildAry.add(oAdministratorNode);
		}
			
			//oEmployeeNode.put("id", "oEmployeeNode");
			//oEmployeeNode.put("name", LangHelper.getMessage(request, "1000_1"));
			oEmployeeNode.put("children", EmployeeChildAry);

			if(EmployeeChildAry.size() > 0)//有子节点才添加人员管理节点
			{
				oJSONArray.add(oEmployeeNode);
			}		
		
	}
	@Autowired
	public BaseDaoNoGenericsImp dao;

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	@Qualifier("restHighLevelClient")
	private RestHighLevelClient restHighLevelClient;
	
	public static final Logger LOGGER = LogManager.getLogger(OrganizeServer.class);
	
	//系统编码
	public  void initSystemCode() {

		List<CommonCode> oDepList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.DepartmentCode.ordinal(), CommonCode.class);	//部门编码
		if(oDepList == null || oDepList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.DepartmentCode);
			courseCode.setFomartExpress("D");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oEmployeeList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.EmployeeCode.ordinal(), CommonCode.class);	//人员编码
		if(oEmployeeList == null || oEmployeeList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.EmployeeCode);
			courseCode.setFomartExpress("E");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oPositionList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.PositionCode.ordinal(), CommonCode.class);	//职级编码
		if(oPositionList == null || oPositionList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.PositionCode);
			courseCode.setFomartExpress("P");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oQuartList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.QuartersCode.ordinal(), CommonCode.class);	//职位编码
		if(oQuartList == null || oQuartList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.QuartersCode);
			courseCode.setFomartExpress("Q");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oVisitorList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.VisitorCode.ordinal(), CommonCode.class);	//访客编码
		if(oVisitorList == null || oVisitorList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.VisitorCode);
			courseCode.setFomartExpress("V");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oCmpList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.CompanyCode.ordinal(), CommonCode.class);	//访客公司编码
		if(oCmpList == null || oCmpList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.CompanyCode);
			courseCode.setFomartExpress("C");		
			dao.save(courseCode);
		}
		
		List<CommonCode> acaApplyList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Academic_degree_Code.ordinal(), CommonCode.class);	//学历学位编号
		if(acaApplyList == null || acaApplyList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Academic_degree_Code);
			courseCode.setFomartExpress("ADI_%tY-%tm-%td%dno%no");		
			dao.save(courseCode);
		}
 
		List<CommonCode> oCmpOrgList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.CompanyORGCode.ordinal(), CommonCode.class);	//公司编码
		if(oCmpOrgList == null || oCmpOrgList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.CompanyORGCode);
			courseCode.setFomartExpress("O");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oSkillTrainingCertList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Skill_Training_Cert_Code.ordinal(), CommonCode.class);	//技能证书编码
		if(oSkillTrainingCertList == null || oSkillTrainingCertList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Skill_Training_Cert_Code);
			courseCode.setFomartExpress("OTS_%tY-%tm-%td_%no");		
			dao.save(courseCode);
		}
		
		List<CommonCode> oTalentPollList = dao.findByHQL(  "  from CommonCode as Q where Q.codeType = "+SystemCodeType_Enum.Talent_Pool_Code.ordinal(), CommonCode.class);	//人才库编码
		if(oTalentPollList == null || oTalentPollList.size() == 0) {
			CommonCode  courseCode = new CommonCode();
			courseCode.setCodeType(SystemCodeType_Enum.Talent_Pool_Code);
			courseCode.setFomartExpress("ET");		
			dao.save(courseCode);
		}
		
		
	}
	
	
	public static String determined_position_item_id ="OS_PSI_ID";//待定职务ID
	public static String determined_position_item_code ="OS_PSI";//待定职务编码
	
	public static String determined_quarter_id ="OS_QUA_ID";//待定职位ID
	public static String determined_quarter_code ="OS_QUA";//待定职位编码
	
	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public AuthorityGroup init() {
		initSystemCode();
		
		initType();
		
		initTableWF();		
		
		// 创建管理员
		Employee employee = new Employee();
		employee.setCode("0");
		employee.setUserName(GlobalInfo.getAdminName());
		employee.setName(GlobalInfo.getAdminName());
		employee.setnState(EmployeeState.WORK);
		List<Employee> listEmployees = employeeDao.findByHQL("from Employee as E where E.class= Employee and  E.department is null and (E.deleted is null or E.deleted = 0) and E.userName = \'"+GlobalInfo.getAdminName()+"\' ");
		if (listEmployees.size() == 0) {
			employee.setId(UUID.randomUUID().toString());
			employee.setPassword(GlobalInfo.getAdminName());
			employeeDao.save(employee);
		}

		//查询所有人员，对隐私数据进行加密
		List<Employee> allListEmployees = employeeDao.findByHQL("from Employee");
		if (allListEmployees.size() != 0) {
			
			for(Employee emp : allListEmployees) {
				boolean result=emp.initPrivacyData();
				if(result) {
					employeeDao.update(emp);
				}
				
			}
			 
		}
		
		
		if(dao.findById(PositionType.RootId, PositionType.class) == null)
		{

			PositionType type = new PositionType();
			type.setId(PositionType.RootId);
			type.setName("auto_1434");
			dao.save(type);
		}

		if (dao.findById(LecturerProfessionalType.RootId, LecturerProfessionalType.class) == null) {
			LecturerProfessionalType lecturerProfessionalType = new LecturerProfessionalType();
			lecturerProfessionalType.setId(LecturerProfessionalType.RootId);
			lecturerProfessionalType.setName("auto_1434");
			dao.save(lecturerProfessionalType);
		}
		
	 
		
		
		if(dao.findByHQL("from Department as D where D.class=Department  and D.parent is null", Department.class).size() == 0)
		{

			Department type = new Department();
			type.setCode("Root");
			type.setName("1000_2");
			dao.save(type);
		}
		
		if(dao.findByHQL("from Department as D where D.class=VisitorCompany and  D.parent is null", VisitorCompany.class).size() == 0)
		{

			VisitorCompany type = new VisitorCompany();
			type.setCode("Root");
			type.setName("auto_1434");
			dao.save(type);
		}
		
		if(dao.findByHQL("from Department as D where D.class=CompanyOrg and  D.parent is null", CompanyOrg.class).size() == 0)
		{

			CompanyOrg type = new CompanyOrg();
			type.setCode("Root");
			type.setName("auto_1434");
			dao.save(type);
		}
		
		//创建待定职务
		PositionItem positionItem = dao.findById(determined_position_item_id,PositionItem.class);
		if (positionItem == null) {

			positionItem =new PositionItem();
			positionItem.setCode(determined_position_item_code);
			positionItem.setName(LangHelper.getMessage("z_0513"));
			positionItem.setId(determined_position_item_id);
			dao.save(positionItem);
			
			PositionType rootType =dao.findById(PositionType.RootId,PositionType.class);
			rootType.getItemSet().add(positionItem);
			positionItem.setOwnerType(rootType);
		}

		//创建待定职位
		Quarters quarterItem = dao.findById(determined_quarter_id,Quarters.class);
		if (quarterItem == null) {
			quarterItem =new Quarters();
			quarterItem.setId(determined_quarter_id);
			quarterItem.setCode(determined_quarter_code);
			quarterItem.setName(LangHelper.getMessage("z_0514"));
			dao.save(quarterItem); 

			quarterItem.setoPosition(positionItem);
		}

		//判断公司是否绑定了待定职务
		List<Department> rootDepList =dao.findByHQL("from Department as D where D.class=Department  and D.parent is null ", Department.class);

		if(rootDepList != null && rootDepList.size() > 0) {

			Department rootDep=rootDepList.get(0);

			Map<String, WorkOutItem> workMap = rootDep.getWorkOutItemMap();
			if(workMap == null ) {
				rootDep.setWorkOutItemMap(new HashMap<String, WorkOutItem>());
			}

			if(!workMap.containsKey(determined_quarter_id)) {

				WorkOutItem  oItem = new WorkOutItem();
				oItem.setoQuarters(dao.findById(determined_quarter_id,Quarters.class));
				oItem.setNumber(1000);
				oItem.setPrimary(false);
				oItem.setParent(rootDep);
				dao.save(oItem);
				rootDep.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
			}			
		}
		
		// 新建权限组与权限项
		AuthorityGroup oGroup = new AuthorityGroup();
		AuthorityItem oItem1 = new AuthorityItem();// {{ //新建权限项
		AuthorityItem oItem2 = new AuthorityItem();// {{ //新建权限项或从数据库中获取
		AuthorityItem oItem3 = new AuthorityItem();//部门管理
		//AuthorityItem oItem4 = new AuthorityItem();//人员管理
		AuthorityItem oItem5 = new AuthorityItem();//添加部门
		AuthorityItem oItem6 = new AuthorityItem();//修改部门
		AuthorityItem oItem7 = new AuthorityItem();//删除部门
		AuthorityItem oItem8 = new AuthorityItem();//人事档案
		AuthorityItem oItem9= new AuthorityItem();//编辑人员
		AuthorityItem oItem10= new AuthorityItem();//职位管理
		AuthorityItem oItem11= new AuthorityItem();//修改职务体系
		AuthorityItem oItem12= new AuthorityItem();//删除职务体系
		//AuthorityItem oItem13= new AuthorityItem();//增加类别
		AuthorityItem oItem14= new AuthorityItem();//增加职务
		AuthorityItem oItem15= new AuthorityItem();//增加职级
		AuthorityItem oItem16= new AuthorityItem();//修改职级
		AuthorityItem oItem17= new AuthorityItem();//删除职级
		AuthorityItem oItem18= new AuthorityItem();//部门导入
		AuthorityItem oItem19= new AuthorityItem();//部门导出
		AuthorityItem oItem20= new AuthorityItem();//学历学位信息申请
		AuthorityItem oItem21= new DegreeAuthorityItem();//学历学位申请制单
		/*AuthorityItem oItem21= new AuthorityItem();//添加学历学位信息申请
		AuthorityItem oItem22= new AuthorityItem();//编辑学历学位信息申请
		AuthorityItem oItem23= new AuthorityItem();//删除学历学位信息申请
*/		AuthorityItem oItem24 = new AuthorityItem();//学历学位列表
		AuthorityItem oItem25= new AuthorityItem();//添加荣誉信息
		AuthorityItem oItem26= new AuthorityItem();//编辑荣誉信息
		AuthorityItem oItem27= new AuthorityItem();//删除荣誉信息
		AuthorityItem oItem28 = new AuthorityItem();//荣誉信息列表
		AuthorityItem oItem29= new AuthorityItem();//人员导入
		AuthorityItem oItem30= new AuthorityItem();//人员导出
		AuthorityItem oItem31= new AuthorityItem();//添加职位编制
		AuthorityItem oItem32= new AuthorityItem();//编辑职位编制
		AuthorityItem oItem33= new AuthorityItem();//删除职位编制
//		AuthorityItem oItem34= new AuthorityItem();//人才库
//		AuthorityItem oItem35= new AuthorityItem();//添加人才库
//		AuthorityItem oItem36= new AuthorityItem();//编辑人才库
//		AuthorityItem oItem37= new AuthorityItem();//删除人才库
		AuthorityItem oItem38 = new AuthorityItem();//荣誉信息导出
		AuthorityItem oItem39 = new AuthorityItem();//学历学位导出
		AuthorityItem oItem40 = new AuthorityItem();//学历学位导入
		AuthorityItem oItem41 = new AuthorityItem();//上传学历证书
		AuthorityItem oItem42 = new AuthorityItem();//删除学历证书
		AuthorityItem oItem43 = new AuthorityItem();//上传学位证书
		AuthorityItem oItem44 = new AuthorityItem();//删除学位证书
		AuthorityItem oItem45 = new AuthorityItem();//删除学历学位
		AuthorityItem oItem46 = new AuthorityItem();//荣誉信息导入
		AuthorityItem oItem47 = new AuthorityItem();//上传荣誉证书
		AuthorityItem oItem48 = new AuthorityItem();//删除荣誉证书
		AuthorityItem oItem49 = new AuthorityItem();//删除荣誉信息
		
		AuthorityItem oItem50 = new AuthorityItem();//访客管理
		AuthorityItem oItem50_1 = new AuthorityItem();//访客管理
		AuthorityItem oItem50_2 = new AuthorityItem();//访客管理
		AuthorityItem oItem50_3 = new AuthorityItem();//访客管理
		
		AuthorityItem oItem51 = new AuthorityItem();//访客公司管理
		//AuthorityItem oItem52 = new AuthorityItem();//移动部门
		AuthorityItem oItem53 = new AuthorityItem();//添加访客公司
		AuthorityItem oItem54 = new AuthorityItem();//编辑访客公司
		AuthorityItem oItem55 = new AuthorityItem();//删除访客公司
		//AuthorityItem oItem56= new AuthorityItem();//移动访客公司
		AuthorityItem oItem57 = new AuthorityItem();//导入访客
		AuthorityItem oItem58 = new AuthorityItem();//导出访客
		
		AuthorityItem oItem59 = new AuthorityItem();//添加电子签名
		AuthorityItem oItem60 = new AuthorityItem();//编辑电子签名
		AuthorityItem oItem61 = new AuthorityItem();//删除电子签名
		AuthorityItem oItem62 = new AuthorityItem();//导入电子签名
		AuthorityItem oItem63 = new AuthorityItem();//导出电子签名
		AuthorityItem oItem64 = new AuthorityItem();//电子签名管理
		
		AuthorityItem oItem65 = new AuthorityItem();//个人中心
		AuthorityItem oItem66 = new AuthorityItem();//技能证书管理
		AuthorityItem oItem67 = new AuthorityItem();//添加技能证书
		AuthorityItem oItem68 = new AuthorityItem();//编辑技能证书
		AuthorityItem oItem69 = new AuthorityItem();//删除技能证书

		AuthorityItem oItem74 = new AuthorityItem();//讲师级别管理
		AuthorityItem oItem75 = new AuthorityItem();//增加讲师专业类型
		AuthorityItem oItem76 = new AuthorityItem();//修改讲师专业类型
		AuthorityItem oItem77 = new AuthorityItem();//删除讲师专业类型
		AuthorityItem oItem78 = new AuthorityItem();//增加讲师级别
		AuthorityItem oItem79 = new AuthorityItem();//修改讲师级别
		AuthorityItem oItem80 = new AuthorityItem();//删除讲师级别

		AuthorityItem oItem81 = new AuthorityItem();    // 管理员管理
		AuthorityItem oItem82 = new AuthorityItem();    // 添加管理员
		AuthorityItem oItem83 = new AuthorityItem();    // 删除管理员

		// 设置权限组属性
		oGroup.setName("3000_Employeemgr");
		oGroup.setDes("MemberManage_Plugin");
		oGroup.setId("10002");
		// 添加人员管理权限
		// 删除人员
		oItem1.setDesc("delete");
		oItem1.setName("3000_7");// 存储资源文件中的key值
		oItem1.setCode("200011");
		oItem1.setPageName("1000_Peolplemgr");
		// 添加人员
		oItem2.setName("3000_8");
		oItem2.setDesc("Add");
		oItem2.setCode("200012");
		oItem2.setPageName("1000_Peolplemgr");
		// 添加部门权限项
		// 部门管理
		oItem3.setName("3000_52");
		oItem3.setDesc("DManager");
		oItem3.setCode("200013");
		oItem3.setPageName("3000_52");
		// 人员管理
		/*oItem4.setName("1000_employeemgr");
		oItem4.setDesc("EmpManager");
		oItem4.setCode("200014");
		oItem4.setPageName("1000_employeemgr");*/
		// 添加部门
		oItem5.setName("4000_26");
		oItem5.setDesc("EmpAdd");
		oItem5.setCode("200015");
		oItem5.setPageName("3000_52");
		// 修改部门
		oItem6.setName("3000_55");
		oItem6.setDesc("EmpModify");
		oItem6.setCode("200016");
		oItem6.setPageName("3000_52");
		// 删除部门
		oItem7.setName("3000_56");
		oItem7.setDesc("EmpDel");
		oItem7.setCode("200017");
		oItem7.setPageName("3000_52");
		//人事档案
		oItem8.setName("1000_Peolplemgr");
		oItem8.setDesc("PeolpManager");
		oItem8.setCode("200018");
		oItem8.setPageName("1000_Peolplemgr");
		oItem8.setHasBasicDataRange(true);
		//编辑人员
		oItem9.setName("3000_57");
		oItem9.setDesc("ModifyEmp");
		oItem9.setCode("200019");
		oItem9.setPageName("1000_Peolplemgr");
		
		//职位管理
		oItem10.setName("1000_Positionmgr");
		oItem10.setDesc("Positionmg");
		oItem10.setCode("200020");
		oItem10.setPageName("1000_Positionmgr");
		//修改职务体系
		oItem11.setName("3000_120");
		oItem11.setDesc("Positionmg");
		oItem11.setCode("200021");
		oItem11.setPageName("1000_Positionmgr");
		//删除职务体系
		oItem12.setName("3000_121");
		oItem12.setDesc("");
		oItem12.setCode("200022");
		oItem12.setPageName("1000_Positionmgr");
		//增加类别
		//oItem13.setName("3000_122");
		//oItem13.setDesc("");
		//oItem13.setCode("200023");
		//oItem13.setPageName("1000_Positionmgr");
		//增加职务
		oItem14.setName("3000_123");
		oItem14.setDesc("");
		oItem14.setCode("200024");
		oItem14.setPageName("1000_Positionmgr");
		//增加职级
		oItem15.setName("3000_124");
		oItem15.setDesc("");
		oItem15.setCode("200025");
		oItem15.setPageName("1000_Positionmgr");
		//修改职级
		oItem16.setName("3000_125");
		oItem16.setDesc("");
		oItem16.setCode("200026");
		oItem16.setPageName("1000_Positionmgr");
		//删除职级
		oItem17.setName("3000_126");
		oItem17.setDesc("");
		oItem17.setCode("200027");
		oItem17.setPageName("1000_Positionmgr");
		// 导入部门
		oItem18.setName("3000_141");
		oItem18.setDesc("DepImport");
		oItem18.setCode("200028");
		oItem18.setPageName("3000_52");
		// 导出部门
		oItem19.setName("3000_142");
		oItem19.setDesc("DepExport");
		oItem19.setCode("200029");
		oItem19.setPageName("3000_52");
		// 添加职位编制
		oItem31.setName("3000_170");
		oItem31.setDesc("AddDepPosition");
		oItem31.setCode("2000AddDepPosition");
		oItem31.setPageName("3000_52");
		//编辑职位编制
		oItem32.setName("3000_171");
		oItem32.setDesc("EditDepPosition");
		oItem32.setCode("2000EditDepPosition");
		oItem32.setPageName("3000_52");
		//删除职位编制
		oItem33.setName("3000_172");
		oItem33.setDesc("DelDepPosition");
		oItem33.setCode("2000DelDepPosition");
		oItem33.setPageName("3000_52");
		// 导入人员
		oItem29.setName("3000_168");
		oItem29.setDesc("EmpImport");
		oItem29.setCode("2000EmpImport");
		oItem29.setPageName("1000_Peolplemgr");
		// 导出人员
		oItem30.setName("3000_169");
		oItem30.setDesc("EmpExport");
		oItem30.setCode("2000EmpExport");
		oItem30.setPageName("1000_Peolplemgr");

		// 讲师级别管理
		oItem74.setName("1000_LecturerLevelMgr");
		oItem74.setDesc("LecturerLevelMgr");
		oItem74.setCode("_Lecturer_Level_MGR");
		oItem74.setPageName("1000_LecturerLevelMgr");
		// 增加讲师专业类型
		oItem75.setName("x_0086");
		oItem75.setDesc("");
		oItem75.setCode("_Add_Lecturer_Professional_Type");
		oItem75.setPageName("1000_LecturerLevelMgr");
		// 修改讲师专业类型
		oItem76.setName("x_0087");
		oItem76.setDesc("");
		oItem76.setCode("_Modify_Lecturer_Professional_Type");
		oItem76.setPageName("1000_LecturerLevelMgr");
		// 删除讲师专业类型
		oItem77.setName("x_0088");
		oItem77.setDesc("");
		oItem77.setCode("_Delete_Lecturer_Professional_Type");
		oItem77.setPageName("1000_LecturerLevelMgr");
		// 增加讲师级别
		oItem78.setName("x_0091");
		oItem78.setDesc("");
		oItem78.setCode("_Add_Lecturer_Level");
		oItem78.setPageName("1000_LecturerLevelMgr");
		// 修改讲师级别
		oItem79.setName("x_0092");
		oItem79.setDesc("");
		oItem79.setCode("_Modify_Lecturer_Level");
		oItem79.setPageName("1000_LecturerLevelMgr");
		// 删除讲师级别
		oItem80.setName("x_0093");
		oItem80.setDesc("");
		oItem80.setCode("_Delete_Lecturer_Level");
		oItem80.setPageName("1000_LecturerLevelMgr");
		
		// 学历学位信息申请
		oItem20.setName("3000_147");
		oItem20.setDesc("ApplyADI");
		oItem20.setCode("2000ApplyADI");
		oItem20.setPageName("3000_147");
		// 学历学位申请制单
		oItem21.setName("3000_165");
		oItem21.setDesc("ApplyADIForm");
		oItem21.setCode("2000ApplyADIForm-v1");
		oItem21.setHasBasicDataRange(true);
		oItem21.setParamurl("/mainFrame/organizeWeb/userControl/degreeParamRange.jsp");//参数待设置
		oItem21.setPageName("3000_147");
		/*// 添加学历学位信息申请
		oItem21.setName("3000_148");
		oItem21.setDesc("AddADI");
		oItem21.setCode("2000AddADI");
		oItem21.setPageName("3000_147");
		// 编辑学历学位信息申请
		oItem22.setName("3000_149");
		oItem22.setDesc("EditADI");
		oItem22.setCode("2000EditADI");
		oItem22.setPageName("3000_147");
		// 删除学历学位信息申请
		oItem23.setName("3000_150");
		oItem23.setDesc("DelADI");
		oItem23.setCode("2000DelADI");
		oItem23.setPageName("3000_147");*/	
		// 学历学位列表
		oItem24.setName("3000_151");
		oItem24.setDesc("ADIList");
		oItem24.setCode("2000ADIList");
		oItem24.setPageName("3000_151");
		//添加荣誉信息
		 oItem25.setName("3000_152");
		 oItem25.setDesc("AddHonor");
		 oItem25.setCode("2000AddHonor");
		 oItem25.setPageName("1000_Peolplemgr");
		//编辑荣誉信息
		 oItem26.setName("3000_153");
		 oItem26.setDesc("EditHonor");
		 oItem26.setCode("2000EditHonor");
		 oItem26.setPageName("1000_Peolplemgr");
		//删除荣誉信息
		 oItem27.setName("3000_154");
		 oItem27.setDesc("DelHonor");
		 oItem27.setCode("2000DelHonor");
		 oItem27.setPageName("1000_Peolplemgr");
		//荣誉信息列表
		 oItem28.setName("3000_155");
		 oItem28.setDesc("HonorList");
		 oItem28.setCode("2000HonorList");
		 oItem28.setPageName("3000_155");		
	    //荣誉信息导出
		 oItem38.setName("3000_188");
		 oItem38.setDesc("HonorListExport");
		 oItem38.setCode("2000HonorListExport");
		 oItem38.setPageName("3000_155");
		//学历学位导出
		 oItem39.setName("3000_189");
		 oItem39.setDesc("DegreeListExport");
		 oItem39.setCode("2000DegreeListExport");
		 oItem39.setPageName("3000_151");	
		 
		//学历学位导入
		 oItem40.setName("3000_190");
		 oItem40.setDesc("ImportDegreeList");
		 oItem40.setCode("2000ImportDegreeList");
		 oItem40.setPageName("3000_151");	
		 
		//上传学历证书
		 oItem41.setName("3000_191");
		 oItem41.setDesc("UploadACACef");
		 oItem41.setCode("2000UploadACACef");
		 oItem41.setPageName("3000_151");	
		 
		//删除学历证书
		 oItem42.setName("3000_192");
		 oItem42.setDesc("DeleteACACef");
		 oItem42.setCode("2000DeleteACACef");
		 oItem42.setPageName("3000_151");	
		 
		//上传学位证书
		 oItem43.setName("3000_193");
		 oItem43.setDesc("UploadDegreeCef");
		 oItem43.setCode("2000UploadDegreeCef");
		 oItem43.setPageName("3000_151");	
		 
		//删除学位证书
		 oItem44.setName("3000_194");
		 oItem44.setDesc("DeleteDegreeCef");
		 oItem44.setCode("2000DeleteDegreeCef");
		 oItem44.setPageName("3000_151");	
		 
		//删除学历学位
		 oItem45.setName("3000_195");
		 oItem45.setDesc("DeleteDegreeList");
		 oItem45.setCode("2000DeleteDegreeList");
		 oItem45.setPageName("3000_151");	
		 
		 
		//荣誉信息导入
		 oItem46.setName("3000_196");
		 oItem46.setDesc("ImportHonorList");
		 oItem46.setCode("2000ImportHonorList");
		 oItem46.setPageName("3000_155");	
		 
		//上传荣誉证书
		 oItem47.setName("3000_197");
		 oItem47.setDesc("UploadHonorCef");
		 oItem47.setCode("2000UploadHonorCef");
		 oItem47.setPageName("3000_155");	
		 
		//删除荣誉证书
		 oItem48.setName("3000_198");
		 oItem48.setDesc("DeleteHonorCef");
		 oItem48.setCode("2000DeleteHonorCef");
		 oItem48.setPageName("3000_155");	
		 
		//删除荣誉信息
		 oItem49.setName("3000_199");
		 oItem49.setDesc("DeleteHonorList");
		 oItem49.setCode("2000DeleteHonorList");
		 oItem49.setPageName("3000_155");		
		 
		 //访客管理
		 oItem50.setName("3000_200");
		 oItem50.setDesc("VisitorMgr");
		 oItem50.setCode("2000VisitorMgr");
		 oItem50.setPageName("3000_200");	
		 
		 
		 oItem50_1.setName("3000_200_1");
		 oItem50_1.setDesc("");
		 oItem50_1.setCode("2000VisitorMgr_add");
		 oItem50_1.setPageName("3000_200");
			
		 
		 oItem50_2.setName("3000_200_2");
		 oItem50_2.setDesc("");
		 oItem50_2.setCode("2000VisitorMgr_edit");
		 oItem50_2.setPageName("3000_200");
		 
		 oItem50_3.setName("3000_200_3");
		 oItem50_3.setDesc("");
		 oItem50_3.setCode("2000VisitorMgr_del");
		 oItem50_3.setPageName("3000_200");
		 
		 
			
		//访客公司管理
		 oItem51.setName("3000_201");
		 oItem51.setDesc("VisitorCompanyMgr");
		 oItem51.setCode("2000VisitorCompanyMgr");
		 oItem51.setPageName("3000_200");	
		 
		//移动部门
		/* oItem52.setName("3000_202");
		 oItem52.setDesc("MoveDep");
		 oItem52.setCode("2000MoveDep");
		 oItem52.setPageName("3000_52");*/	
		//添加访客公司
		 oItem53.setName("3000_203");
		 oItem53.setDesc("AddVisitorCompany");
		 oItem53.setCode("2000AddVisitorCompany");
		 oItem53.setPageName("3000_201");	
		//编辑访客公司
		 oItem54.setName("3000_204");
		 oItem54.setDesc("EditVisitorCompany");
		 oItem54.setCode("2000EditVisitorCompany");
		 oItem54.setPageName("3000_201");	
		//删除访客公司
		 oItem55.setName("3000_205");
		 oItem55.setDesc("DelVisitorCompany");
		 oItem55.setCode("2000DelVisitorCompany");
		 oItem55.setPageName("3000_201");	
		//移动访客公司
		 /*oItem56.setName("3000_206");
		 oItem56.setDesc("MoveVisitorCompany");
		 oItem56.setCode("2000MoveVisitorCompany");
		 oItem56.setPageName("3000_201");	*/
		 //导入访客
		 oItem57.setName("3000_208");
		 oItem57.setDesc("ImportVisitor");
		 oItem57.setCode("2000ImportVisitor");
		 oItem57.setPageName("3000_200");	
		 //导出访客
		 oItem58.setName("3000_209");
		 oItem58.setDesc("ExportVisitor");
		 oItem58.setCode("2000ExportVisitor");
		 oItem58.setPageName("3000_200");
		 
		 //添加电子签名
		 oItem59.setName("z_0248");
		 oItem59.setDesc("AddSign");
		 oItem59.setCode("2000AddSign");
		 oItem59.setPageName("z_0247");
		 //编辑电子签名
		 oItem60.setName("z_0249");
		 oItem60.setDesc("EditSign");
		 oItem60.setCode("2000EditSign");
		 oItem60.setPageName("z_0247");
		 //删除电子签名
		 oItem61.setName("z_0250");
		 oItem61.setDesc("DeleteSign");
		 oItem61.setCode("2000DeleteSign");
		 oItem61.setPageName("z_0247");
		 //导入电子签名
		 oItem62.setName("z_0251");
		 oItem62.setDesc("ImportSign");
		 oItem62.setCode("2000ImportSign");
		 oItem62.setPageName("z_0247");
		 //导出电子签名
		 oItem63.setName("z_0252");
		 oItem63.setDesc("ExportSign");
		 oItem63.setCode("2000ExportSign");
		 oItem63.setPageName("z_0247");
		 //电子签名管理
		 oItem64.setName("z_0247");
		 oItem64.setDesc("ManageSign");
		 oItem64.setCode("2000ManageSign");
		 oItem64.setPageName("z_0247");
		 oItem64.setHasBasicDataRange(true);

		 //个人中心
		 oItem65.setName("z_0506");
		 oItem65.setDesc("PersonalCenter");
		 oItem65.setCode("2000PersonalCenter");
		 oItem65.setPageName("z_0506");
		 
		 //技能证书管理
		 oItem66.setName("z_0612");
		 oItem66.setDesc("");
		 oItem66.setCode("SkillCertificateMg");
		 oItem66.setPageName("z_0612");
		 //新增技能证书
		 oItem67.setName("z_0613");
		 oItem67.setDesc("");
		 oItem67.setCode("AddSkillCertificate");
		 oItem67.setPageName("z_0613");
		 //编辑技能证书
		 oItem68.setName("z_0615");
		 oItem68.setDesc("");
		 oItem68.setCode("EditSkillCertificate");
		 oItem68.setPageName("z_0615");
		 //删除技能证书
		 oItem69.setName("z_0614");
		 oItem69.setDesc("");
		 oItem69.setCode("DelSkillCertificate");
		 oItem69.setPageName("z_0614");

		// 管理员管理
		oItem81.setName("x_0736");
		oItem81.setDesc("");
		oItem81.setCode("_Administrator_MGR");
		oItem81.setPageName("x_0736");
		// 添加管理员
		oItem82.setName("x_0737");
		oItem82.setDesc("");
		oItem82.setCode("_Add_Administrator");
		oItem82.setPageName("x_0736");
		// 删除管理员
		oItem83.setName("x_0738");
		oItem83.setDesc("");
		oItem83.setCode("_Delete_Administrator");
		oItem83.setPageName("x_0736");

         AuthorityItem oItem70 = new AuthorityItem();//公司管理
		 AuthorityItem oItem71 = new AuthorityItem();//添加公司
		 AuthorityItem oItem72 = new AuthorityItem();//编辑公司
		 AuthorityItem oItem73 = new AuthorityItem();//删除公司

		 //公司管理
		 oItem70.setName("z_0621");
		 oItem70.setDesc("CompanyORGMgr");
		 oItem70.setCode("2000CompanyORGMgr");
		 oItem70.setPageName("z_0621");		
		 //添加公司
		 oItem71.setName("z_0622");
		 oItem71.setDesc("AddCompanyORGMgr");
		 oItem71.setCode("2000AddCompanyORGMgr");
		 oItem71.setPageName("z_0621");	
		 //编辑公司
		 oItem72.setName("z_0623");
		 oItem72.setDesc("EditCompanyORGMgr");
		 oItem72.setCode("2000EditCompanyORGMgr");
		 oItem72.setPageName("z_0621");	
		 //删除公司
		 oItem73.setName("z_0624");
		 oItem73.setDesc("DelCompanyORGMgr");
		 oItem73.setCode("2000DelCompanyORGMgr");
		 oItem73.setPageName("z_0621");
 		 

		// 设置权限项所属权限项
		oItem1.setOwner(oGroup);
		oItem2.setOwner(oGroup);
		oItem3.setOwner(oGroup);
		//oItem4.setOwner(oGroup);
		oItem5.setOwner(oGroup);
		oItem6.setOwner(oGroup);
		oItem7.setOwner(oGroup);
		oItem8.setOwner(oGroup);
		oItem9.setOwner(oGroup);
		oItem29.setOwner(oGroup);
		oItem30.setOwner(oGroup);
		oItem10.setOwner(oGroup);
		oItem11.setOwner(oGroup);
		oItem12.setOwner(oGroup);
		//oItem13.setOwner(oGroup);
		oItem14.setOwner(oGroup);
		oItem15.setOwner(oGroup);
		oItem16.setOwner(oGroup);
		oItem17.setOwner(oGroup);
		oItem18.setOwner(oGroup);
		oItem19.setOwner(oGroup);
		oItem20.setOwner(oGroup);
		oItem21.setOwner(oGroup);
	/*	oItem21.setOwner(oGroup);
		oItem22.setOwner(oGroup);
		oItem23.setOwner(oGroup);*/
		oItem24.setOwner(oGroup);
		oItem25.setOwner(oGroup);
		oItem26.setOwner(oGroup);
		oItem27.setOwner(oGroup);
		oItem28.setOwner(oGroup);
		oItem31.setOwner(oGroup);
		oItem32.setOwner(oGroup);
		oItem33.setOwner(oGroup);
	
		oItem38.setOwner(oGroup);
		oItem39.setOwner(oGroup);
		
		oItem40.setOwner(oGroup);
		oItem41.setOwner(oGroup);
		oItem42.setOwner(oGroup);
		oItem43.setOwner(oGroup);
		oItem44.setOwner(oGroup);
		oItem45.setOwner(oGroup);
		oItem46.setOwner(oGroup);
		oItem47.setOwner(oGroup);
		oItem48.setOwner(oGroup);
		oItem49.setOwner(oGroup);	
		
		oItem50.setOwner(oGroup);
		
		oItem50_1.setOwner(oGroup);
		
		oItem50_2.setOwner(oGroup);
		
		oItem50_3.setOwner(oGroup);
		
		oItem51.setOwner(oGroup);	
		
//		oItem52.setOwner(oGroup);	
		oItem53.setOwner(oGroup);	
		oItem54.setOwner(oGroup);	
		oItem55.setOwner(oGroup);	
		//oItem56.setOwner(oGroup);
		oItem57.setOwner(oGroup);	
		oItem58.setOwner(oGroup);	
		oItem59.setOwner(oGroup);	
		oItem60.setOwner(oGroup);	
		oItem61.setOwner(oGroup);	
		oItem62.setOwner(oGroup);	
		oItem63.setOwner(oGroup);	
		oItem64.setOwner(oGroup);	
		oItem65.setOwner(oGroup);	
		oItem66.setOwner(oGroup);	
		oItem67.setOwner(oGroup);	
		oItem68.setOwner(oGroup);	
		oItem69.setOwner(oGroup);	
        oItem70.setOwner(oGroup);	
		oItem71.setOwner(oGroup);	
		oItem72.setOwner(oGroup);	
		oItem73.setOwner(oGroup);
		oItem74.setOwner(oGroup);
		oItem75.setOwner(oGroup);
		oItem76.setOwner(oGroup);
		oItem77.setOwner(oGroup);
		oItem78.setOwner(oGroup);
		oItem79.setOwner(oGroup);
		oItem80.setOwner(oGroup);
		oItem81.setOwner(oGroup);
		oItem82.setOwner(oGroup);
		oItem83.setOwner(oGroup);

		
		// 权限项加入权限组
		//oGroup.getChildAuthorityItemList().add(oItem4);
		oGroup.getChildAuthorityItemList().add(oItem3);
		oGroup.getChildAuthorityItemList().add(oItem5);
		oGroup.getChildAuthorityItemList().add(oItem6);
		oGroup.getChildAuthorityItemList().add(oItem7);
		oGroup.getChildAuthorityItemList().add(oItem18);
		oGroup.getChildAuthorityItemList().add(oItem19);
		oGroup.getChildAuthorityItemList().add(oItem31);
		oGroup.getChildAuthorityItemList().add(oItem32);
		oGroup.getChildAuthorityItemList().add(oItem33);
		oGroup.getChildAuthorityItemList().add(oItem8);
		oGroup.getChildAuthorityItemList().add(oItem2);
		oGroup.getChildAuthorityItemList().add(oItem9);
		oGroup.getChildAuthorityItemList().add(oItem1);
		oGroup.getChildAuthorityItemList().add(oItem29);
		oGroup.getChildAuthorityItemList().add(oItem30);
		oGroup.getChildAuthorityItemList().add(oItem10);
		oGroup.getChildAuthorityItemList().add(oItem11);
		oGroup.getChildAuthorityItemList().add(oItem12);
		//oGroup.getChildAuthorityItemList().add(oItem13);
		oGroup.getChildAuthorityItemList().add(oItem14);
		oGroup.getChildAuthorityItemList().add(oItem15);
		oGroup.getChildAuthorityItemList().add(oItem16);
		oGroup.getChildAuthorityItemList().add(oItem17);
		oGroup.getChildAuthorityItemList().add(oItem20);
		oGroup.getChildAuthorityItemList().add(oItem21);
	/*	oGroup.getChildAuthorityItemList().add(oItem21);
		oGroup.getChildAuthorityItemList().add(oItem22);
		oGroup.getChildAuthorityItemList().add(oItem23);*/
		oGroup.getChildAuthorityItemList().add(oItem24);
		oGroup.getChildAuthorityItemList().add(oItem25);
		oGroup.getChildAuthorityItemList().add(oItem26);
		oGroup.getChildAuthorityItemList().add(oItem27);
		oGroup.getChildAuthorityItemList().add(oItem28);
		
		oGroup.getChildAuthorityItemList().add(oItem38);
		oGroup.getChildAuthorityItemList().add(oItem39);
		oGroup.getChildAuthorityItemList().add(oItem40);
		oGroup.getChildAuthorityItemList().add(oItem41);
		oGroup.getChildAuthorityItemList().add(oItem42);
		oGroup.getChildAuthorityItemList().add(oItem43);
		oGroup.getChildAuthorityItemList().add(oItem44);
		oGroup.getChildAuthorityItemList().add(oItem45);
		oGroup.getChildAuthorityItemList().add(oItem46);
		oGroup.getChildAuthorityItemList().add(oItem47);
		oGroup.getChildAuthorityItemList().add(oItem48);
		oGroup.getChildAuthorityItemList().add(oItem49);
		oGroup.getChildAuthorityItemList().add(oItem50);
		oGroup.getChildAuthorityItemList().add(oItem50_1);
		oGroup.getChildAuthorityItemList().add(oItem50_2);
		oGroup.getChildAuthorityItemList().add(oItem50_3);
		oGroup.getChildAuthorityItemList().add(oItem51);
//		oGroup.getChildAuthorityItemList().add(oItem52);
		oGroup.getChildAuthorityItemList().add(oItem53);
		oGroup.getChildAuthorityItemList().add(oItem54);
		oGroup.getChildAuthorityItemList().add(oItem55);
		//oGroup.getChildAuthorityItemList().add(oItem56);
		oGroup.getChildAuthorityItemList().add(oItem57);
		oGroup.getChildAuthorityItemList().add(oItem58);
		oGroup.getChildAuthorityItemList().add(oItem64);
		oGroup.getChildAuthorityItemList().add(oItem59);
		oGroup.getChildAuthorityItemList().add(oItem60);
		oGroup.getChildAuthorityItemList().add(oItem61);
		oGroup.getChildAuthorityItemList().add(oItem62);
		oGroup.getChildAuthorityItemList().add(oItem63);
		oGroup.getChildAuthorityItemList().add(oItem65);
		oGroup.getChildAuthorityItemList().add(oItem66);
		oGroup.getChildAuthorityItemList().add(oItem67);
		oGroup.getChildAuthorityItemList().add(oItem68);
		oGroup.getChildAuthorityItemList().add(oItem69);
        oGroup.getChildAuthorityItemList().add(oItem70);
		oGroup.getChildAuthorityItemList().add(oItem71);
		oGroup.getChildAuthorityItemList().add(oItem72);
		oGroup.getChildAuthorityItemList().add(oItem73);
		oGroup.getChildAuthorityItemList().add(oItem74);
		oGroup.getChildAuthorityItemList().add(oItem75);
		oGroup.getChildAuthorityItemList().add(oItem76);
		oGroup.getChildAuthorityItemList().add(oItem77);
		oGroup.getChildAuthorityItemList().add(oItem78);
		oGroup.getChildAuthorityItemList().add(oItem79);
		oGroup.getChildAuthorityItemList().add(oItem80);
		oGroup.getChildAuthorityItemList().add(oItem81);
		oGroup.getChildAuthorityItemList().add(oItem82);
		oGroup.getChildAuthorityItemList().add(oItem83);

		// 返回权限组
		return oGroup;
	}
	private EmployeeDao employeeDao;
	private DepartmentDao departmentDao;
	private PendingTableItemDao pendingTableItemDao;
	 
	public JSONObject delDepartment(HttpServletRequest request) {
		 
		
		try(Session oSession = dao.openSession())
		{
		
		Transaction transaction = oSession.beginTransaction();
		
		
		Department oDepartment = departmentDao.findById(oSession, request.getParameter("id"));
	 
		if (oDepartment.getParent() == null) {
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage(request, "1000_4"));
		}
		if (oDepartment.getChildrenList().size() > 0 || oDepartment.getEmployeeListEx().size() > 0) {
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage(request, "1000_5"));
		}
		oDepartment.getParent().getChildrenList().remove(oDepartment);
		oDepartment.setParent(null);
		oDepartment.setCode("");
		oDepartment.setDeleted(true);
		oDepartment.setCompanyCertCode("");
		
		//操作日志
		String desc="3000_56";
		JSONArray logArray=new JSONArray();
		logArray.add("auto_615" + ":"+oDepartment.getCode());
		logArray.add("4000_16" + ":"+oDepartment.getName());
		this.getMediator().addLog(GlobalInfo.getUserInfo(),desc,logArray.toJSONString());
		if(request.getParameter("callback")!=null) {
			
			JSONObject mQparam=new JSONObject();
			
			mQparam.putAll(request.getParameterMap());
			mQparam.put("event",MQEvent.delCompany);
			//设置三天过期时间
			redisStringUtil.set(MQEvent.delCompany.toString()+request.getParameter("tid"), request.getParameter("ids"), 3*24*3600*1000);

			this.mediator.sendExternalSyncEvent(oSession,mQparam);
		}
		try
		{
			transaction.commit();
		}
		catch(Exception ep)
		{
			transaction.rollback();
			
			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
		}
		
		}
	 
		return OperResult.CreateResult(OperResult.Success);
	}
	 
	public JSONObject delEmployee(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();
			
			JSONObject oRet = new JSONObject();
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids"));
			for (Object object : ids) {
				String id = (String) object;
				if (id.equals(GlobalInfo.getUserInfo())) {
					return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_1435"));
				}
			}
			StringBuilder codes=new StringBuilder();
			StringBuilder names=new StringBuilder();
			BulkRequest bulkRequest = new BulkRequest();    // 批量删除请求
			for (int i = 0; i < ids.size(); ++i) {
				Employee oEmployee=dao.findById(oSession, ids.get(i).toString(), Employee.class);

				this.getMediator().updateDepart(oSession,oEmployee.getDepartment().getId());
				if(oEmployee.getQuarters() != null)
				{
					this.getMediator().updateQuarters(oSession,oEmployee.getQuarters().getId());
				}
				this.getMediator().deleteLogItem(oSession,oEmployee.getId());

				this.getMediator().updateEmployeeNsate(oSession, oEmployee.getId());
				codes.append("	").append(oEmployee.getCode());
				names.append("  ").append(oEmployee.getName());

				/*
				 * if (oEmployee.getQuarters() != null) { Quarters
				 * ss=dao.findById(oEmployee.getQuarters().getId(), Quarters.class); Map<String,
				 * Employee> remv=ss.getEmployeeMapAll();
				 * if(remv.containsKey(oEmployee.getId())){ remv.remove(oEmployee.getId());
				 * dao.update(oSession, oEmployee.getQuarters()); } }
				 */
				if (oEmployee.getDepartment() != null) {
					oEmployee.getDepartment().getEmployeeAllList().remove(oEmployee);
					dao.update(oSession, oEmployee.getDepartment());
				}
				oEmployee.setDepartment(null);
				oEmployee.setQuarters(null);
				oEmployee.setUserName("");
				oEmployee.setCode("");
				oEmployee.setClerkcode("");
				oEmployee.setClerkNumber("");
				oEmployee.setDeleted(true);
				dao.update(oSession, oEmployee);
				//删除人员待办单据
				dao.delete(oSession,oEmployee.getEmployeePendingSet(dao, oSession));
//				dao.delete(oSession,oEmployee );

				try {
					// 删除ES数据
					SearchRequest searchRequest = new SearchRequest("employee_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", ids.get(i).toString());
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						bulkRequest.add(new DeleteRequest("employee_index").id(documentId));
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			try {
				if (bulkRequest.numberOfActions() > 0) {
					BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
					//System.out.println("bulkResponse = " + bulkResponse);
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			redisStringUtil.delete("DataCenter_trainingOverview");

			//操作日志
			String desc="3000_7";
			JSONArray logArray=new JSONArray();
			logArray.add("auto_615" +":"+codes.toString());
			logArray.add("4000_16" +":"+names.toString());
			this.getMediator().addLog(GlobalInfo.getUserInfo(),desc,logArray.toJSONString());
			if(request.getParameter("callback")!=null) {
				
				JSONObject mQparam=new JSONObject();
				
				mQparam.putAll(request.getParameterMap());
				mQparam.put("event",MQEvent.delVisitor);
				//设置三天过期时间
				redisStringUtil.set(MQEvent.delVisitor.toString(), request.getParameter("tid"), 3*24*3600*1000);

				this.mediator.sendExternalSyncEvent(oSession,mQparam);
			}
			try {
				
				transaction.commit();
				
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
			}
		}catch (Exception ep) {
			ep.printStackTrace();
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryDepartment(HttpServletRequest request) {

		boolean isCompany=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isCompany");

		boolean isVisitor=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isVisitor");
		String hqlStr="";
		if(isCompany){
			hqlStr="from Department as D where D.class=CompanyOrg and D.parent is null and (D.deleted = 0 or D.deleted is null)";
		}else if(isVisitor){
			hqlStr="from Department as D where D.class=VisitorCompany and D.parent is null and (D.deleted = 0 or D.deleted is null)";
		}else{
			hqlStr="from Department as D where D.class=Department and D.parent is null and (D.deleted = 0 or D.deleted is null)";
		}
		
		return dao.findByHQL(hqlStr, Department.class).get(0).getTreeJson();
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryEmployee(HttpServletRequest request) {
		
		List<Employee> oEmployeeList = new ArrayList<Employee>();
		int total=queryEmployeeInner(oEmployeeList,request);
		StringBuilder filterBuilder=new StringBuilder();

		DataTable oTable = TableHelper.CreateTable(request);
		
		for (Employee iter : oEmployeeList) {
			DataRow oRow = oTable.newRow();
			
			//过滤人才库信息
			if (request.getParameter("talentName") != null && !request.getParameter("talentName").isEmpty()) {
				String targetName=request.getParameter("talentName").trim();
				boolean hasTname=false;
				for(CommTree talent:iter.getTalentList()){
					if(talent.getName().contains(targetName)){
						hasTname=true;
						break;
					}
				}
				if(!hasTname){
					continue;
				}		
			}
			
			
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getName());
			oRow.setValue("code", iter.getCode());
			oRow.setValue("userName", iter.getUserName());
			oRow.setValue("password", CommonHelper.encryptStr(iter.getPassword()));
			
			oRow.setValue("quartersLeave", iter.getQuartersLeave());
			
			oRow.setValue("Email", iter.getEmail());
			oRow.setValue("phone", iter.getPhone());
			oRow.setValue("address", iter.getHomeaddress());
			oRow.setValue("state", iter.getnState().getValue());
			oRow.setValue("calcDateConstraints", iter.getCalcDateConstraints() == null ? null : (iter.getCalcDateConstraints() ? 1 : 0));
			
			if(iter.getQuarters() != null)
			{
				oRow.setValue("quarters", iter.getQuarters().getName());
				oRow.setValue("quartersid", iter.getQuarters().getId());
					
			}
			
			if (iter.getDepartment() != null)  {
				oRow.setValue("dep", iter.getDepartment().getName());
				oRow.setValue("depid", iter.getDepartment().getId());
			}
			
			oRow.setValue("sex", iter.getnSex().getValue());
			
			
			if (iter.getEnterWorkDate() != null)  {
				oRow.setValue("enterWorkTime",new SimpleDateFormat("yyyy-M-d").format(iter.getEnterWorkDate()));
			}
			oRow.setValue("politicalStatusID",(iter.getPoliticalStatusDicItem() == null )? "": iter.getPoliticalStatusDicItem().getId());
			oRow.setValue("politicalStatus", (iter.getPoliticalStatusDicItem() == null ) ? "":CommonHelper.getDictionItemNameByID(request,dao, iter.getPoliticalStatusDicItem().getId()));//政治面貌
			oRow.setValue("nationID", (iter.getNationDicItem() == null )? "":iter.getNationDicItem().getId());
			oRow.setValue("nation",(iter.getNationDicItem() == null )? "":CommonHelper.getDictionItemNameByID(request,dao, iter.getNationDicItem().getId()));//民族
			oRow.setValue("certificateTypeID", (iter.getCertificateTypeDicItem() == null ) ? "":iter.getCertificateTypeDicItem().getId());
			oRow.setValue("certificateType", (iter.getCertificateTypeDicItem() == null ) ? "" :CommonHelper.getDictionItemNameByID(request,dao, iter.getCertificateTypeDicItem().getId()));//证件类型
			oRow.setValue("certificateNumber", iter.getCertificateNumber());
			oRow.setValue("officePhone", iter.getOfficePhone());
			
			if (iter.getSmBirthDate() != null)  {
				oRow.setValue("birthDay",new SimpleDateFormat("yyyy-M").format(iter.getSmBirthDate()));
			}
			
			if (iter.getEffectiveStartDate() != null)  {
				oRow.setValue("effectiveStartDate",new SimpleDateFormat("yyyy-MM-dd").format(iter.getEffectiveStartDate()));
			}
			
			if (iter.getEffectiveEndDate() != null)  {
				oRow.setValue("effectiveEndDate",new SimpleDateFormat("yyyy-MM-dd").format(iter.getEffectiveEndDate()));
			}
			
			String tids="";
			String tName="";
			for(CommTree talent : iter.getTalentList())
			{
				if(tName.equals(""))
				{
					tName = talent.getName();
				    tids = talent.getId();
				}
				else
				{
					tName+=","+  talent.getName();
					tids +="##"+ talent.getId();
				}
			}
			oRow.setValue("talentNames", tName);
			oRow.setValue("talentids", tids);
			
			oRow.setValue("photo",iter.getPhotoPreviewUrl(request));	
			
			oTable.addRow(oRow);
		}
		
		return TableHelper.createJsonFromTable(request, oTable, total);
	}
	
	public Integer queryEmployeeInner(List<Employee> employeeSourceList,HttpServletRequest request) {
		int nTotalCount = 0;
		int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request );
		
		String JoinFilter = "";
		
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("(E.deleted = 0 or E.deleted is null)");
		
		boolean isVistor=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isVisitor");//来自于访客

		if(isVistor){
			oFitlerList.add("E.class = Visitor");
		}else{
			oFitlerList.add("E.class = Employee");
		}
		
		
		if (request.getParameter("code") != null && !request.getParameter("code").isEmpty()) {
			oFitlerList.add("E.code like \'%" + request.getParameter("code") + "%\'");
		}
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
//		if(request.getParameter("departName")!= null && !request.getParameter("departName").isEmpty()) {
//			oFitlerList.add("E.department.name like \'%" + request.getParameter("departName") + "%\'");
//		}
		if (request.getParameter("fstate") != null && !request.getParameter("fstate").isEmpty()) {	
			if (request.getParameter("fstate").equals("1")) {
				oFitlerList.add("E.nState= 0");	
			}else if (request.getParameter("fstate").equals("2")) {
				oFitlerList.add("E.nState= 1");	
			}
		}
		
		
		//过滤人才库信息
		if (request.getParameter("talentName") != null && !request.getParameter("talentName").isEmpty()) {
			String targetName=request.getParameter("talentName").trim();
			JoinFilter = " left join E.talentList  T  ";
			oFitlerList.add("T.name like \'%"+targetName+"%\'");	
		}
		
		if(request.getParameter("departName")!= null && !request.getParameter("departName").isEmpty()) {
			String departName=request.getParameter("departName").trim();			 
			oFitlerList.add("E.department.name like \'%"+departName+"%\'"); 
		}
		
		
		List<String>  quartersidList = 	CommonHelper.splitToArry( request.getParameter("quartersid"),";");
		

		  if (quartersidList.size() > 0)
		  {
			  

			  String strtemp = "";

			  for  (String iter : quartersidList)
			  {
				  if (strtemp == "")
				  {


					  strtemp = String.format(" \'%s\'", iter );

				  }
				  else
				  {
					  strtemp += String.format(",\'%s\'", iter);
				  }
			  }
 
			  if (strtemp != "")
			  {
				  oFitlerList.add("E.quarters.id in (" + strtemp + ")");
			  }

		  }
		
		String strDepID = request.getParameter("Filter_DepID");
		
		
		  if (strDepID != null && !strDepID.isEmpty())
		  {
			  Department oDepartment = dao.findById(strDepID, Department.class);

			  List<Department> list = new ArrayList<Department>();
			  oDepartment.getAllChildrenList(list);

			  String strtemp = "";

			  for  (Department iter : list)
			  {
				  if (strtemp == "")
				  {


					  strtemp = String.format(" \'%s\'", iter.getId());

				  }
				  else
				  {
					  strtemp += String.format(",\'%s\'", iter.getId());
				  }
			  }

			  if (strtemp != "")
			  {
				  oFitlerList.add("E.department.id in (" + strtemp + ")");
			  }

		  }
		//权限参数判断过滤人员
		if(request.getParameter("authType")!=null&&!request.getParameter("authType").isEmpty()){
			String strtemp = "";
			Set<String> params=new HashSet<>();
			ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
	
			/*
			 * oFitlerList.add("E.id in (" +
			 * String.format(" \'%s\'",GlobalInfo.getUserInfo()) + ")"); }else {
			 */
			/*this.mediator.getAuthorityInfo(request.getParameter("authType"), oParamList);
			for (int i = 0; i < oParamList.size(); ++i) {
				JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
				if(oAry!=null&&oAry.size()>0) {

					for (int j = 0; j < oAry.size(); ++j) {
						JSONObject oTemp = oAry.getJSONObject(j);
						params.add(oTemp.getString("id"));
					}
				}
			}
			if(params.size()==0) {
				
				oFitlerList.add("E.id in (" + String.format(" \'%s\'",GlobalInfo.getUserInfo()) + ")");
			}
			for (String eId : params) {
				
				if (strtemp == "")
				  {
					  strtemp = String.format(" \'%s\'",eId);

				  }
				  else
				  {
					  strtemp += String.format(",\'%s\'", eId);
				  }
			}
			if(!strtemp.isEmpty()) {
				  oFitlerList.add("E.department.id in (" + strtemp + ")");
			}
			*/
			
			Set<String> employeeIDSet = new HashSet<String>();
			Set<String> depIDSet = new HashSet<String>();
			Boolean isAll =   this.mediator.getAuthorityRangeInfo(request.getParameter("authType") ,
				  employeeIDSet,
				  depIDSet 
				   ); 
						
				
			 if(!isAll)
			 {
				  String strTemp = "";
				 
				  String strFilterEmployee =  CommonHelper.joinSetToString(employeeIDSet, ",");
				  String strFilterDep =  CommonHelper.joinSetToString(depIDSet, ",");
				  if(!strFilterEmployee.isEmpty())
				  {
					  strFilterEmployee = "E.id in ("+strFilterEmployee+")";
				  }
				  if(!strFilterDep.isEmpty())
				  {
					  strFilterDep = "E.department.id  in ("+strFilterDep+")";
				  }
				  
				  if(!strFilterEmployee.isEmpty() || !strFilterDep.isEmpty())
				  {
					  oFitlerList.add(TableHelper.buildOrfilter(strFilterEmployee, strFilterDep));
				  }
				  
			 }
				

			
		}
		
		String order = "";
		oFitlerList.add("E.department is not null");
		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("effectiveStartDate")) {
			order = " order by E.effectiveStartDate " + request.getParameter("sord");
		}	
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("effectiveEndDate")) {
			order = " order by E.effectiveEndDate " + request.getParameter("sord");
		}
		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
			order = " order by E.name " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("code")) {
			order = " order by E.code " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("dep")) {
			order = " order by E.department.name " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("birthDay")) {
			order = " order by E.birthDate " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("enterWorkTime")) {
			order = " order by E.enterWorkDate " + request.getParameter("sord");
		}	
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("userName")) {
			order = " order by E.userName " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("sex")) {
			order = " order by E.nSex " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("state")) {
			order = " order by E.nState " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("quarters")) {
			order = " order by E.quarters.name " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("politicalStatus")) {
			order = " order by E.politicalStatus " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("nation")) {
			order = " order by E.nation " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("certificateType")) {
			order = " order by E.certificateType " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("certificateNumber")) {
			order = " order by E.certificateNumber " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("officePhone")) {
			order = " order by E.officePhone " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("address")) {
			order = " order by E.homeaddress " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("phone")) {
			order = " order by E.phone " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("Email")) {
			order = " order by E.Email " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("quartersLeave")) {
			order = " order by E.quartersLeave " + request.getParameter("sord");
		}
			
		
		
		
		List<Employee> oEmployeeList = employeeDao.findByHQL(
				"Select distinct E from Employee as E "+JoinFilter + TableHelper.buildfilter(oFitlerList, true) + order,nStartIndex,nRowsCount);
		nTotalCount = Integer.parseInt(employeeDao
				.findCountByHQL("select count(distinct E) from Employee  as E "+JoinFilter + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		for (int i = 0; i < oEmployeeList.size(); ++i) {
			employeeSourceList.add(oEmployeeList.get(i));
		}
			
 		return nTotalCount;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getDepartmentInfo(HttpServletRequest request) {
		
		Department department = departmentDao.findById(request.getParameter("id"));
		
		JSONObject json=new JSONObject();
		
		json.put("name", department.getName());
		
		json.put("code", department.getCode());
		
		json.put("c_type", department.getCompanyType());
		
		json.put("c_attr", department.getCompanyAttr());
		
		json.put("c_cert", department.getCompanyCertCode());
		
		return json;
	}
	/**添加编辑部门
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditDepartment(HttpServletRequest request) {
		
		dao.a++;
		boolean isCompany=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isCompany");
		boolean isVisitor=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isVisitor");
		
		String oldName="";
		String oldCode="";
		
		String oldCompanyAttr="";
		String oldCompanyType="";
		String oldCompanyCer="";
		
		
		// TODO Auto-generated method stub
		Department department = null;
		if (request.getParameter("id") == null) {    // 新增
			String hqlStr="";
			
			if(isCompany){
				hqlStr="from Department as D where  D.class=CompanyOrg and  D.parent is null and (D.deleted = 0 or D.deleted is null)";
				department = new CompanyOrg();
			}else if(isVisitor){
				hqlStr="from Department as D where  D.class=VisitorCompany and  D.parent is null and (D.deleted = 0 or D.deleted is null)";
				department = new VisitorCompany();
			}else{
				hqlStr="from Department as D where  D.class=Department and  D.parent is null and (D.deleted = 0 or D.deleted is null)";
				department = new Department();
			}
			Department parentDepartment=null;
			if(request.getParameter("parentid")==null) {
				parentDepartment=departmentDao.findByHQL(hqlStr).get(0);
			}else {
				parentDepartment = departmentDao.findById(request.getParameter("parentid"));
			}
			
			parentDepartment.getChildrenList().add(department);
			department.setParent(parentDepartment);
			department.setDeleted(false);
		 
			
		} else {    // 编辑
			department = departmentDao.findById(request.getParameter("id"));
			oldName=department.getName();
			oldCode=department.getCode();
			
			if(isVisitor || isCompany) {
				oldCompanyAttr=department.getCompanyAttr();
				oldCompanyType=department.getCompanyType();
				oldCompanyCer=department.getCompanyCertCode();
			}

			// 编辑部门名称，修改ES中数据
			if (!oldName.equals(request.getParameter("name"))) {
				try {
					SearchRequest searchRequest = new SearchRequest("employee_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("department", oldName);
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					if (searchResponse.getHits().getTotalHits() > 0) {
						BulkRequest bulkRequest = new BulkRequest();
						for (SearchHit hit : searchResponse.getHits().getHits()) {
							String documentId = hit.getId();
							Map<String, Object> map = hit.getSourceAsMap();
							ESEmployee esEmployee = new ESEmployee();
							esEmployee.setId(map.get("id").toString());
							esEmployee.setCode(map.get("code").toString());
							esEmployee.setUsername(map.get("username").toString());
							esEmployee.setSex(map.get("sex").toString());
							esEmployee.setDepartment(request.getParameter("name"));
							esEmployee.setQuarters(map.get("quarters").toString());
							esEmployee.setPhone(map.get("phone").toString());
							esEmployee.setEmail(map.get("email").toString());
							UpdateRequest updateRequest = new UpdateRequest().index("employee_index").id(documentId);
							updateRequest.doc(JSON.toJSONString(esEmployee), XContentType.JSON);
							bulkRequest.add(updateRequest);
						}
						if (bulkRequest.numberOfActions() > 0) {
							BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
							System.out.println("bulkResponse = " + bulkResponse);
						}
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		department.setCode(request.getParameter("code"));
		
		if(department.getCode() == null || department.getCode().isEmpty())
		{
			int nCount = 0;
			if(isCompany){
				nCount =  Integer.parseInt ( dao.findCountByHQL("select count(*) from Department as E where E.class=CompanyOrg").toString()); 
			}else if(isVisitor){
				nCount =  Integer.parseInt ( dao.findCountByHQL("select count(*) from Department as E where E.class=VisitorCompany").toString()); 
			}
			else
			{
				nCount =Integer.parseInt ( dao.findCountByHQL("select count(*) from Department as E where E.class=Department").toString());
			}
			
			String strNewCode = "";
			String hqlStr="";
			while(true)
			{
				if(isCompany){
					Map<String,String> map=new HashMap<String,String> ();
					map.put("no",String.valueOf(nCount));
					strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.CompanyORGCode,map,dao,dao.getSession());

					hqlStr="select count(*) from Department as E where E.class=CompanyOrg  and  E.code=\'"+strNewCode+"\' and E.id !=\'" + department.getId()+"\'";

				}else if(isVisitor){
					Map<String,String> map=new HashMap<String,String> ();
					map.put("no",String.valueOf(nCount));
					strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.CompanyCode,map,dao,dao.getSession());

					hqlStr="select count(*) from Department as E where E.class=VisitorCompany  and  E.code=\'"+strNewCode+"\' and E.id !=\'" + department.getId()+"\'";

				}
				else
				{

					Map<String,String> map=new HashMap<String,String> ();
					map.put("no",String.valueOf(nCount));
					strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.DepartmentCode,map,dao,dao.getSession());
					hqlStr="select count(*) from Department as E where E.class= Department and  E.code=\'"+strNewCode+"\' and E.id !=\'" + department.getId()+"\'";

				}

				if( Integer.parseInt (departmentDao.findCountByHQL(hqlStr).toString() )==0) {

					break;
				}
				else
				{
					nCount++;
				}


			}
			
			department.setCode(strNewCode);
		}
		department.setName(request.getParameter("name"));
		department.setCompanyAttr(request.getParameter("DepartmentAttribute"));
		department.setCompanyType(request.getParameter("DepartmentType"));
		department.setCompanyCertCode(request.getParameter("DepartmentCertCode"));

		JSONObject requestObj = new JSONObject();
		
		departmentDao.saveOrUpdata(department);
		 
		String hqlStr="";
		if(isCompany){
			hqlStr="from Department as E where E.class=CompanyOrg and E.code=\'"+department.getCode()+"\' and E.id !=\'" + department.getId()+"\'";
		}else if(isVisitor){
			hqlStr="from Department as E where E.class=VisitorCompany and E.code=\'"+department.getCode()+"\' and E.id !=\'" + department.getId()+"\'";
		}else{
			hqlStr="from Department as E where E.class= Department and E.code=\'"+department.getCode()+"\' and E.id !=\'" + department.getId()+"\'";
		}
		
		 List<Department> elist=departmentDao.findByHQL(hqlStr);
		if(elist.size()>0) {
			 
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1436"));
		}
				 
		
		requestObj.put("code", department.getCode());
		requestObj.put("id", department.getId());
		
		requestObj.put("companyAttr", department.getCompanyAttr());
		requestObj.put("companyType", department.getCompanyType());
		requestObj.put("companyCertCode", department.getCompanyCertCode());
		
		if(request.getParameter("callback")!=null) {
			
			JSONObject mQparam=new JSONObject();
			
			mQparam.putAll(request.getParameterMap());
			mQparam.putAll(requestObj);
			mQparam.put("event",MQEvent.addCompany);
			mQparam.put("callback", request.getParameter("callback"));
			//设置三天过期时间
			redisStringUtil.set(MQEvent.addCompany.toString()+department.getCode(), department.getId(), RedisStringUtil.THREEDAY);
			
			this.mediator.sendExternalSyncEvent(dao.getSession(), mQparam);
		}
		
		//操作日志
		String desc=isCompany ? "z_0622" : (isVisitor ? "3000_203" : "4000_26");
		JSONArray logArray=new JSONArray();
		if(request.getParameter("id")!=null) {
			desc=isCompany ? "z_0623" : (isVisitor ? "3000_204" : "z_0774");
			logArray.add( LangHelper.getMessage("z_0775")+oldCode+"-->"+department.getCode());
			logArray.add( LangHelper.getMessage("z_0776")+oldName+"-->"+department.getName());
			
			if(isVisitor || isCompany) {
				logArray.add(LangHelper.getMessage("z_0777")+oldCompanyAttr+"-->"+department.getCompanyAttr());
				logArray.add(LangHelper.getMessage("z_0778")+oldCompanyType+"-->"+department.getCompanyType());
				logArray.add(LangHelper.getMessage("z_0779")+oldCompanyCer+"-->"+department.getCompanyCertCode());	
			}
			
		}else {
			logArray.add("z_0775"+department.getCode());
			logArray.add("z_0776"+department.getName());
			
			if(isVisitor || isCompany) {
				logArray.add("z_0777"+department.getCompanyAttr());
				logArray.add("z_0778"+department.getCompanyType());
				logArray.add("z_0779"+department.getCompanyCertCode());
			}
			
		}
		this.getMediator().addLog(GlobalInfo.getUserInfo(),desc,logArray.toJSONString());
		return requestObj;
	}
 
	
	/**添加编辑人事档案
	 * @param request
	 * @param fromFile 封面图片文件
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditEmployee(HttpServletRequest request, MultipartFile fromFile) {
		String id = CommonHelper.decryptStr(request.getParameter("id"));
		boolean isVisitor =request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isVisitor") ;//标识是否为访客
		
		String strOldDepId = null;
		String strOldQuartersId = null;
		
		//编辑前对象
		JSONObject oldEmployee=new JSONObject();
		
		Employee oEmployee = null;
		Department oDepartment = this.departmentDao.findById(CommonHelper.decryptStr(request.getParameter("depid")));
		boolean isChangeCache=false;//标识是否该重构权限缓存（1：添加用户2：编辑用户更改部门时需要重构权限缓存，3：编辑用户将离职改为在职）
		boolean isStateChange=false;//人员在职状态是否改变
		boolean isChangeDep=false;
		boolean isChangeQuarters=false;
		JSONObject dyDepChange = new JSONObject();
		
		if (id == null) {    // 新增
			if(isVisitor){
				oEmployee = new Visitor();
			}else{
				oEmployee = new Employee();
			}
			oEmployee.setDepartment(oDepartment);
			oEmployee.setDeleted(false);
			isChangeCache=true;//添加用户
			isStateChange=true; 
		} else {    // 编辑
			oEmployee = employeeDao.findById(id);
			oEmployee.getJSONData(oldEmployee);
			if (oEmployee.getDepartment().getId() != oDepartment.getId()) {//更新了部门
				
				
				this.getMediator().updateDepart(dao.getSession(), oEmployee.getDepartment().getId());
				
				CommonHelper.getDepartChangeInfo(dyDepChange, oEmployee.getDepartment().getPath().split("--"), oDepartment.getPath().split("--"));
				oEmployee.getDepartment().getEmployeeAllList().remove(oEmployee);
				departmentDao.update(oEmployee.getDepartment());
				oEmployee.setDepartment(null);
				oEmployee.setDepartment(oDepartment);
				
				this.getMediator().updateDepart(dao.getSession(),oEmployee.getDepartment().getId());
				isChangeDep = true;
				oEmployee.getDepartment().getEmployeeAllList().add(oEmployee);
				isChangeCache=true;//更新部门
			}
			
			if(oEmployee.getnState().equals(EmployeeState.LEAVE) && (CommonHelper.decryptStr(request.getParameter("state")) != null && CommonHelper.decryptStr(request.getParameter("state")).equals("1") )){
				isChangeCache=true;//用户状态由离职改为在职
			}
			strOldDepId = oEmployee.getDepartment().getId();
			if(oEmployee.getQuarters()!=null) {
				strOldQuartersId = oEmployee.getQuarters().getId();
			}
		}
		oEmployee.setCode(CommonHelper.decryptStr(request.getParameter("code")));
		
		
		
		oEmployee.setEmail(CommonHelper.decryptStr(request.getParameter("Email")));
		oEmployee.setHomeaddress(CommonHelper.decryptStr(request.getParameter("address")));
		// 手机号唯一
		String encryptPhone = SMUtil.smEncrypt(CommonHelper.decryptStr(request.getParameter("phone")));
		if (StringUtils.isNotBlank(encryptPhone)) {
			String hqlStr = "";
			if(StringUtils.isNotBlank(id)) {
				hqlStr =  "select count(*) from Employee as E where E.phone = \'" + encryptPhone + "\' and E.id != \'"+id+"\' and E.class = Employee";
			}else {
				hqlStr =  "select count(*) from Employee as E where E.phone = \'" + encryptPhone + "\' and E.class = Employee";
			}
						
			int phoneUser = Integer.parseInt(dao.findCountByHQL(hqlStr).toString());
			if( phoneUser > 0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0107"));

			}
		}
		oEmployee.setPhone(CommonHelper.decryptStr(request.getParameter("phone")));
		
		
		
		if(!isVisitor){
			
			if( CommonHelper.decryptStr(request.getParameter("state")) != null && (CommonHelper.decryptStr(request.getParameter("state")).equals("1") && !oEmployee.getnState().equals(EmployeeState.WORK) ||
					CommonHelper.decryptStr(request.getParameter("state")).equals("2") && !oEmployee.getnState().equals(EmployeeState.LEAVE) )  ){//人员职位状态改变
				isStateChange=true; 
			}
			
			oEmployee.setCalcDateConstraints(CommonHelper.decryptStr(request.getParameter("calcDateConstraints")) != null && CommonHelper.decryptStr(request.getParameter("calcDateConstraints")).equals("1") ? true : false);
			
			oEmployee.setQuartersLeave(CommonHelper.decryptStr(request.getParameter("quartersLeave")));

			oEmployee.setnState(CommonHelper.decryptStr(request.getParameter("state")) != null && CommonHelper.decryptStr(request.getParameter("state")).equals("1")?EmployeeState.WORK:EmployeeState.LEAVE);

			Quarters old= oEmployee.getQuarters();


		 	
			
			oEmployee.setQuarters(dao.findById(CommonHelper.decryptStr(request.getParameter("quartersid")), Quarters.class));
			if(old == null   )
			{
					this.getMediator().updateQuarters(dao.getSession(),oEmployee.getQuarters().getId());
				 
					
			}
			if(old != null && !old.getId().equals(oEmployee.getQuarters().getId()))
			{
				this.getMediator().updateQuarters(dao.getSession(),old.getId() );
				this.getMediator().updateQuarters(dao.getSession(),oEmployee.getQuarters().getId());
				isChangeQuarters = true;
				
			}
			if (id == null) {
				dao.save(oEmployee);
				oEmployee.getQuarters().getEmployeeMapAll().add(oEmployee);
				
				//关联人员与EmployeePendingSet类
				EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();
				newEmpPendingSet.setEmployee(oEmployee);
				dao.save(newEmpPendingSet);
			}
			else
			{
				if(!oEmployee.getQuarters().getId().equals(old.getId()))
				{
					old.getEmployeeMapAll().remove(oEmployee);
					oEmployee.getQuarters().getEmployeeMapAll().add(oEmployee);
				}
			}

			if (CommonHelper.decryptStr(request.getParameter("talentids")) != null) {
				String[] jsonArray = CommonHelper.decryptStr(request.getParameter("talentids")).split("##");
				oEmployee.setTalentList(new ArrayList<CommTree>());
				List<CommTree> tList=oEmployee.getTalentList();
				for (int i = 0; i < jsonArray.length; i++) {
					if(jsonArray[i].isEmpty())
					{
						continue;
					}
					String commTreeId = jsonArray[i];
					CommTree ct = dao.findById(commTreeId, CommTree.class);
					if(ct==null) {
						continue;
					}
					tList.add(ct);//对于get出来的实体，如果改变了属性，则事务结束后自动持久化--保存入数据库
				}
				dao.update(oEmployee);
			}

		}else{//来自于访客
			if(request.getParameter("effectiveStartDate") != null && !request.getParameter("effectiveStartDate").trim().isEmpty()){				
				try {
					Date date = new SimpleDateFormat("yyyy-MM-dd").parse( request.getParameter("effectiveStartDate").trim());
					oEmployee.setEffectiveStartDate(new java.sql.Date(date.getTime()));
				} catch (ParseException e) {
					e.printStackTrace();
				}		
			}

			if(request.getParameter("effectiveEndDate") != null && !request.getParameter("effectiveEndDate").trim().isEmpty()){				
				try {
					Date date = new SimpleDateFormat("yyyy-MM-dd").parse( request.getParameter("effectiveEndDate").trim());
					oEmployee.setEffectiveEndDate(new java.sql.Date(date.getTime()));
				} catch (ParseException e) {
					e.printStackTrace();
				}		
			}
			if (id == null) {//提前保存oEmployee对象
				dao.save(oEmployee);
			}
			
		}

		oEmployee.setName(CommonHelper.decryptStr(request.getParameter("name")));
		if((id == null) || !(CommonHelper.decryptStr(request.getParameter("password")).equals(Employee_enum._Default_8bit_PWD.toString()))){//添加用户或更改密码时，需要重新设置密码
			oEmployee.setPassword(CommonHelper.decryptStr(request.getParameter("password")));
		}
		oEmployee.setUserName(CommonHelper.decryptStr(request.getParameter("userName")));
		
		oEmployee.setnSex(CommonHelper.decryptStr(request.getParameter("sex")) != null && CommonHelper.decryptStr(request.getParameter("sex")).equals("1")?EmployeeSex.MAN:EmployeeSex.WOMAN);
		
		if(CommonHelper.decryptStr(request.getParameter("birthDay")) != null && !CommonHelper.decryptStr(request.getParameter("birthDay")).trim().isEmpty()){
//			try {
//				Date date = new SimpleDateFormat("yyyy-M").parse( request.getParameter("birthDay").trim());
//				oEmployee.setBirthDate(new java.sql.Date(date.getTime()));
//			} catch (ParseException e) {
//				e.printStackTrace();
//			}		
			oEmployee.setSmBirthDate(CommonHelper.decryptStr(request.getParameter("birthDay")));
		}
		
		if(CommonHelper.decryptStr(request.getParameter("enterWorkTime")) != null && !CommonHelper.decryptStr(request.getParameter("enterWorkTime")).trim().isEmpty()){
			try {
				Date date = new SimpleDateFormat("yyyy-M-d").parse(CommonHelper.decryptStr(request.getParameter("enterWorkTime")).trim());
				oEmployee.setEnterWorkDate(new java.sql.Date(date.getTime()));
			} catch (ParseException e) {
				e.printStackTrace();
			}		
		}

		if(CommonHelper.decryptStr(request.getParameter("politicalStatus")) != null && !CommonHelper.decryptStr(request.getParameter("politicalStatus")).trim().isEmpty()){
			oEmployee.setPoliticalStatusDicItem(dao.findById(CommonHelper.decryptStr(request.getParameter("politicalStatus")), DataDictionaryItem.class));
		}
		if(CommonHelper.decryptStr(request.getParameter("nation")) != null && !CommonHelper.decryptStr(request.getParameter("nation")).trim().isEmpty()){
			oEmployee.setNationDicItem(dao.findById(CommonHelper.decryptStr(request.getParameter("nation")), DataDictionaryItem.class));
		}
		if(CommonHelper.decryptStr(request.getParameter("certificateType")) != null && !CommonHelper.decryptStr(request.getParameter("certificateType")).trim().isEmpty()){
			oEmployee.setCertificateTypeDicItem(dao.findById(CommonHelper.decryptStr(request.getParameter("certificateType")), DataDictionaryItem.class));
		}

		oEmployee.setCertificateNumber(CommonHelper.decryptStr(request.getParameter("certificateNumber")));
		oEmployee.setOfficePhone(CommonHelper.decryptStr(request.getParameter("officePhone")));
		
		if(fromFile!=null) {

			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		
			// 获取文件后缀
			String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
			if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1437")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684"));
			}	
			
			// 设置文件上传路径
			String filePath ="/"+FileDirectory_Enum.employeesHeadportraitPath.toString()+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
			try {
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	

				//删除原来路径下的文件，路径下的文件若存在则删除
				if(oEmployee.getHeadportraitUrlServerPath() != null && !oEmployee.getHeadportraitUrlServerPath().isEmpty()){
					 
					DistributionBaseMgr.deleteFile(oEmployee.getHeadportraitUrlServerPath());
				}	
				oEmployee.setHeadportraitUrlServerPath(filePath);//获取当前文件路径在工程下的相对路径
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		//统一判断登录账号是否重复
		
		
		if(oEmployee.getCode() == null || oEmployee.getCode().isEmpty())
	  		{
	  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from Employee as E ").toString());

	  			String strNewCode = "";
	  			String hqlStr="";
	  			while(true)
	  			{
	  					if(isVisitor){
	  						//strNewCode = "V"+nCount;
	  						Map<String,String> map=new HashMap<String,String> ();
	  						map.put("no",String.valueOf(nCount));
	  						strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.VisitorCode,map,dao,dao.getSession());
		  					
	  						hqlStr="select count(*) from Employee as E where  E.class= Visitor and  (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + oEmployee.getId()+"\'";
	  					}else{
	  						//strNewCode = "E"+nCount;
	  						Map<String,String> map=new HashMap<String,String> ();
	  						map.put("no",String.valueOf(nCount));
	  						strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.EmployeeCode,map,dao,dao.getSession());
	  						hqlStr="select count(*) from Employee as E where  E.class= Employee and  (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + oEmployee.getId()+"\'";
	  					}
	  					if( Integer.parseInt (dao.findCountByHQL(hqlStr).toString() )==0) {
	  						 
	  						break;
	  					}
	  					else
	  					{
	  						nCount++;
	  					}
	  					
	  			}
	  			
	  			oEmployee.setCode(strNewCode);
	  		}

		List<Employee> elist=employeeDao.findByHQL("from Employee as E where ( E.userName =\'" + oEmployee.getUserName()+"\' ) and E.id !=\'" + oEmployee.getId()+"\'");
		if(elist.size()>0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1438"));
		}
		
		//分别判断编号是否重复
		String hqlStr="";
		if(isVisitor){
			hqlStr="from Employee as E where  E.class= Visitor and  (E.code=\'"+oEmployee.getCode()	+"\' ) and E.id !=\'" + oEmployee.getId()+"\'";
		}else{
			hqlStr="from Employee as E where  E.class= Employee and  (E.code=\'"+oEmployee.getCode()	+"\' ) and E.id !=\'" + oEmployee.getId()+"\'";
		}
		
		List<Employee> elist2=employeeDao.findByHQL(hqlStr);
		if(elist2.size()>0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1436"));
		}
		
		if (id == null) {

			//oDepartment.employeeList.add(oEmployee);
			oDepartment.getEmployeeAllList().add(oEmployee);

		} 		

		employeeDao.update(oEmployee);		//oEmployee已保存
		
		redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.ORGANIZE, Employee.class.getName() , oEmployee.getId()));
		redisStringUtil.delete("DataCenter_trainingOverview");
			
		if(isChangeCache || oEmployee.getnState().equals(EmployeeState.LEAVE)){//重构权限缓存
			mediator.reBuildAllAuthorityCache();//重新构造缓存	
		}
		/*if(!(oEmployee.nState.equals(EmployeeState.WORK))){//用户状态为离职，则设置对应的用户权限为空
			mediator.setAuthorityCacheEmptyByKey(oEmployee.getId());
		}*/
		
		for(Honor honor : oEmployee.getHonorSet()){		
			dao.findById(honor.getId(), Honor.class).setOwner(oEmployee);
		}
		
		if(isStateChange){//人员职位状态发生
			this.getMediator().updateEmployeeNsate(dao.getSession(),oEmployee.getId());
		}

		this.getMediator().addInductionEvent(oEmployee.getId(),strOldDepId,strOldQuartersId);

		//构造变更事件
		JSONObject param = new JSONObject();
		param.put("id", oEmployee.getId());
		param.put("name", oEmployee.getName());
		param.put("code", oEmployee.getCode());
		
		if (id == null) {
			if(!isVisitor){
				param.put("type", "addEmployee"); 
				 
			} 
		}
		else
		{
			param.put("type", "updateEmployee");
			param.put("isChangeQuarters", isChangeQuarters);
			param.put("isChangeDep", isChangeDep); 
			param.put("_2Change", dyDepChange.getBoolean("_2Change"));
			param.put("_3Change", dyDepChange.getBoolean("_3Change"));
			param.put("_4Change", dyDepChange.getBoolean("_4Change"));
			param.put("_5Change", dyDepChange.getBoolean("_5Change"));
			
			
		}
		this.getMediator().sendEvent(dao.getSession(), param);
		
		//履历变动--新增成员时也要添加
		if(isChangeQuarters || isChangeDep || id == null) {
			Antecedents ants=new Antecedents();
			ants.setDepart(oDepartment);
			ants.setEmployee(oEmployee);
			if(oEmployee.getAntecedents()!=null&&oEmployee.getAntecedents().size()>0) {
				
				List<Antecedents> antes=oEmployee.getAntecedents().stream().sorted(Comparator.comparing(Antecedents::getTime).reversed()).collect(Collectors.toList());
				
				ants.setPastAnte(antes.get(0));
				
			}
			if(strOldQuartersId!=null) {
				ants.setQuarters(dao.findById(strOldQuartersId, Quarters.class));
			}else {
				ants.setQuarters(oEmployee.getQuarters());
			}
			ants.setTime(new Timestamp(System.currentTimeMillis()));
			dao.save(ants);
		}
		//添加用户操作日志
		JSONArray str=new JSONArray();
		String desc="";
		ESEmployee esEmployee = new ESEmployee();
		esEmployee.setId(oEmployee.getId());
		esEmployee.setCode(oEmployee.getCode() != null ? oEmployee.getCode() : "");
		esEmployee.setUsername(oEmployee.getName());
		esEmployee.setSex(oEmployee.getnSex().getValue() == 1 ? LangHelper.getMessage("1000_man") : LangHelper.getMessage("1000_woman"));
		esEmployee.setDepartment(oEmployee.getDepartment() != null ? oEmployee.getDepartment().getName() : "");
		esEmployee.setQuarters(oEmployee.getQuarters() != null ? oEmployee.getQuarters().getName() : "");
		esEmployee.setPhone(oEmployee.getPhone() != null ? oEmployee.getPhone() : "");
		esEmployee.setEmail(oEmployee.getEmail() != null ? oEmployee.getEmail() : "");
		if(id == null) {
			desc="3000_8";
			str.add("auto_615"+":"+oEmployee.getCode());
			str.add("4000_16"+":"+oEmployee.getName());
			if(oEmployee.getQuarters() != null) {
				str.add("3000_38"+":"+oEmployee.getQuarters().getCode()+"-"+oEmployee.getQuarters().getName());
				//在职状态,访客没有在职状态
				str.add("auto_1465"+":"+(oEmployee.getnState() == EmployeeState.WORK ? "1000_incumbency" : "1000_dimission"));
			}
			str.add("2001_10" + ":"+oEmployee.getDepartment().getCode()+"-"+oEmployee.getDepartment().getName());
			str.add("auto_1458" + ":"+oEmployee.getUserName());
			// 存入Elasticsearch
			try {
				IndexRequest indexRequest = new IndexRequest("employee_index", "_doc");
				indexRequest.source(JSON.toJSONString(esEmployee), XContentType.JSON);
				IndexResponse indexResponse = restHighLevelClient.index(indexRequest);
				System.out.println("indexResponse = " + indexResponse);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}else {
//			Map<String, Object> updatedFields = new HashMap<>();
			//编辑时只显示修改项
			desc="3000_57";
			boolean flag = false;
			if(!oldEmployee.getString("code").equals(oEmployee.getCode())) {
				str.add("auto_615" + ":"+oldEmployee.getString("code")+"-->"+oEmployee.getCode());
//				updatedFields.put("code", oEmployee.getCode());
				flag = true;
			}else {
				str.add("auto_615" + ":"+oEmployee.getCode());
			}
			if(!oldEmployee.getString("name").equals(oEmployee.getName())) {
				str.add("4000_16" + ":"+oldEmployee.getString("name")+"-->"+oEmployee.getName());
				flag = true;
			}else {
				str.add("4000_16" + ":"+oEmployee.getName());
			}
			if(!oldEmployee.getString("userName").equals(oEmployee.getUserName())) {
				str.add("auto_1458" + ":"+oldEmployee.getString("userName")+"-->"+oEmployee.getUserName());
//				updatedFields.put("username", oEmployee.getUserName());
			}
			if(!oldEmployee.getString("password").equals(oEmployee.getPassword())) {
				str.add("auto_1459" + ":"+"*********"+"-->"+"*********");
			}
			if(!oldEmployee.getString("depCode").equals(oEmployee.getDepartment().getCode())) {
				str.add("2001_10" + ":"+oldEmployee.getString("depCode")+"-"+oldEmployee.getString("depName")+
						"-->"+oEmployee.getDepartment().getCode()+"-"+oEmployee.getDepartment().getName());
				flag = true;
//				updatedFields.put("department", oEmployee.getDepartment().getName());
			}
			if(oEmployee.getQuarters() != null && !oldEmployee.getString("quartCode").equals(oEmployee.getQuarters().getCode())) {
				str.add("3000_38" + ":"+oldEmployee.getString("quartCode")+"-"+oldEmployee.getString("quartName")+
						"-->"+oEmployee.getQuarters().getCode()+"-"+oEmployee.getQuarters().getName());
				flag = true;
//				updatedFields.put("quarters", oEmployee.getQuarters().getName());
			}
			if(oEmployee.getnState() != null && !oldEmployee.getBoolean("isLeave").equals(oEmployee.getnState() == EmployeeState.LEAVE)) {
				str.add("auto_1465" + ":"+(!oldEmployee.getBoolean("isLeave")? "1000_incumbency" : "1000_dimission")+"-->"+(oEmployee.getnState() == EmployeeState.WORK ? "1000_incumbency" : "1000_dimission"));
				flag = true;
			}
			if (flag) {
				// 更新ES数据
				try {
					SearchRequest searchRequest = new SearchRequest("employee_index");
					SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
					QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", id);
					sourceBuilder.query(queryBuilder);
					searchRequest.source(sourceBuilder);
					// 6.5版本以上
//					UpdateByQueryRequest updateByQueryRequest = new UpdateByQueryRequest(searchRequest);
					// 忽略乐观锁版本号冲突
//					updateByQueryRequest.setAbortOnVersionConflict(false);
//					ScriptType scriptType = ScriptType.INLINE;
//					String lang = "painless";
//					for (String key : updatedFields.keySet()) {
//						updateByQueryRequest.setScript(new Script(scriptType, lang,
//								"ctx._source." + key + " = params.updatedValue", Collections.singletonMap("updatedValue", updatedFields.get(key))));
//					}
					// 查询要更新的数据
					SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						UpdateRequest updateRequest = new UpdateRequest().index("employee_index").id(documentId);
						updateRequest.doc(JSON.toJSONString(esEmployee), XContentType.JSON);
						// 更新
						UpdateResponse updateResponse = restHighLevelClient.update(updateRequest);
						System.out.println("updateResponse = " + updateResponse);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
		
		
		this.getMediator().addLog(GlobalInfo.getUserInfo(),desc,str.toJSONString());
		JSONObject empObj=new JSONObject();
		empObj.put("id", oEmployee.getId());
		empObj.put("code", oEmployee.getCode());
		
		if(request.getParameter("callback")!=null) {
			
			JSONObject mQparam=new JSONObject();
			
			mQparam.putAll(empObj);
			
			mQparam.put("callback", request.getParameter("callback"));
			//设置三天过期时间
			redisStringUtil.set(MQEvent.addVisitor.toString()+oEmployee.getCode(), oEmployee.getId(), 3*24*3600*1000);
			
			this.mediator.sendExternalSyncEvent(dao.getSession(), mQparam);
		}
		
		
		return OperResult.CreateResult(OperResult.Success,empObj.toJSONString());
	}
	
	public EmployeeDao getEmployeeDao() {
		return employeeDao;
	}
	@Autowired
	public void setEmployeeDao(EmployeeDao employeeDao) {
		this.employeeDao = employeeDao;
	}
	public DepartmentDao getDepartmentDao() {
		return departmentDao;
	}
	@Autowired
	public void setDepartmentDao(DepartmentDao departmentDao) {
		this.departmentDao = departmentDao;
	}
	
	public PendingTableItemDao getPendingTableItemDao() {
		return pendingTableItemDao;
	}
	@Autowired
	public void setPendingTableItemDao(PendingTableItemDao pendingTableItemDao) {
		this.pendingTableItemDao = pendingTableItemDao;
	}
	
	public String CheckUser(Session seesion, HttpServletResponse response, String userName, String password) {
		// TODO Auto-generated method stub
//		String userName=request.getParameter("UserName");
//		String password=request.getParameter("Password");
		return CheckUserInfo(seesion, userName, password,true);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public String CheckUser(HttpServletRequest request, HttpServletResponse response) {
		// TODO Auto-generated method stub
		String userName=request.getParameter("UserName");
		String password=request.getParameter("Password");
		return CheckUserInfo(userName, password,true);
	}
	@Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.REPEATABLE_READ)
	public String CheckUser(String userName, String password) {
		// TODO Auto-generated method stub
	 /*	if (userName.equals(GlobalInfo.getAdminName()))// 测试
		{
			return ""+LangHelper.getMessage("auto_1439")+"";
		}*/
		String pswStr="(\'"+password+"\',\'"+SMUtil.smEncrypt(password)+"\')";//密码字段，可能是加密后的字段，需要考虑未加密和加密两种可能	
		List<Employee> oResultList = this.employeeDao.findByHQL(
				" from Employee as E where E.userName=\'" + userName + "\' and E.password in " + pswStr , 0, 1);
		if (oResultList.size() != 0) {
			// this.employeeDao.getSession().evict(oResultList.get(0));
			return oResultList.get(0).getId();
		}
		return null;
	}
	
	@Autowired
	private RedisStringUtil redisStringUtil;

	public String CheckUserInfo(Session session,String userName, String password ,boolean checkLockStatus) {
		return CheckUserInfoInner(session,userName,password,checkLockStatus);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public String CheckUserInfo(String userName, String password ,boolean checkLockStatus) { 
		return CheckUserInfoInner(dao.getSession(),userName,password,checkLockStatus);
	}
	
	public String CheckUserInfoInner(Session session,String userName, String password ,boolean checkLockStatus) {
		boolean hasLock =false;
		
		String pswStr="(\'"+password+"\',\'"+SMUtil.smEncrypt(password)+"\')";//密码字段，可能是加密后的字段，需要考虑未加密和加密两种可能	
		
		List<Employee> oResultList= this.employeeDao.findByHQL(session," from Employee as E where  E.userName=\'"
					+ userName + "\' and E.password in "+ pswStr ,
					0, 1);
		if (oResultList.size() == 1) {
			
			if(oResultList.get(0).getEffectiveStartDate() != null ){//判断访客用户的有效时间

				long nowTime=CommonHelper.getNew().getTime();
				if(oResultList.get(0).getEffectiveStartDate() != null  && oResultList.get(0).getEffectiveStartDate().getTime() > nowTime  ){//还未生效
					return null;
				}
				if(oResultList.get(0).getEffectiveEndDate() != null  && CommonHelper.getZeroTimeStamp(	new Timestamp(oResultList.get(0).getEffectiveEndDate().getTime()),-1).getTime() <  nowTime  ){//结束时间的第二天零点已失效
					return null;
				}

			}
			if(oResultList.get(0).getnState() == EmployeeState.LEAVE)
			{
				return null;
			}
			
			//登录成功
			if(checkLockStatus) {



				if(oResultList.get(0).checkLockStatus()) {//判定是否锁定

					JSONObject ret = new JSONObject();
					ret.put("locked", "1");
					return ret.toString();
				}
			}
			
			
			
			// 保存用户名id进session
			
			JSONObject ret = new JSONObject();
			ret.put("token", TokenUtil.getToken(oResultList.get(0).getId()));
			ret.put("userId", oResultList.get(0).getId());
			
			ret.put("needMark", GlobalInfo.getDownLoadWatermark());
			
			//登录账号
			ret.put("accountName", oResultList.get(0).getUserName());
			
			//用户名
			ret.put("UserName", oResultList.get(0).getName());
 			
			ret.put("UserId", oResultList.get(0).getId());
			
			ret.put("ucode",  oResultList.get(0).getDepartment() == null ? GlobalInfo.getAdminName() : oResultList.get(0).getCode());
			
			ret.put("_Department", oResultList.get(0).getDepartment() == null?"":oResultList.get(0).getDepartment().getName());
			
			ret.put("_Quarters", oResultList.get(0).getQuarters() == null?"":oResultList.get(0).getQuarters().getName());
			
			ret.put("_Email", oResultList.get(0).getEmail() == null?"":oResultList.get(0).getEmail() );
						
			HashSet<String> set = this.getMediator().getAllAuthorityByEmployeeId(oResultList.get(0).getId());
			
			JSONArray rightAry = new JSONArray();
			
			 
			for(String iter : set)
			{
				rightAry.add(iter);
			}
			
			ret.put("rights", rightAry);
			
		//	GlobalInfo.getSession().setAttribute("UserName", oResultList.get(0).getName());
		//	GlobalInfo.getSession().setAttribute("UserId", oResultList.get(0).getId());
			if (oResultList.get(0).getDepartment() == null)// 测试
			{
				// 未存session
				mediator.setFullAccess(GlobalInfo.getAdminName());
			}
		//	GlobalInfo.getSession().setAttribute("_Department", oResultList.get(0).getDepartment() == null?"":oResultList.get(0).getDepartment().getName() );
		//	GlobalInfo.getSession().setAttribute("_Quarters", oResultList.get(0).getQuarters() == null?"":oResultList.get(0).getQuarters().getName());
		//	GlobalInfo.getSession().setAttribute("_Email", oResultList.get(0).getEmail() == null?"":oResultList.get(0).getEmail() );
			
			return ret.toString();
		}else if(checkLockStatus){//密码错误，则账号对应的账户，失败次数加一
			List<Employee> oFailResultList= this.employeeDao.findByHQL(session," from Employee as E where  E.userName=\'"+ userName+"\'");
			if(oFailResultList != null) {
				for(Employee emp : oFailResultList) {
					Timestamp nowTime=CommonHelper.getNew();

					if (emp.getLastLoginFailureTime() == null || (nowTime.getTime() - emp.getLastLoginFailureTime().getTime())/(60*1000) > GlobalInfo.getLogFailLockPeriod()) {//上次失败时间超过了限定时间则重新计数
						emp.setLoginAttempts(1);
					}else {
						emp.setLoginAttempts(emp.getLoginAttempts()+1);
					}
					emp.setLastLoginFailureTime(nowTime);

					if(emp.getLoginAttempts() > GlobalInfo.getMaxLogFailCount()) {
						emp.setIsLocked(true);
						hasLock=true;
					}

				}
			}
		}
		if(hasLock) {
			JSONObject ret = new JSONObject();
			ret.put("locked", "1");
			return ret.toString();
		}
		
		return null;
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONArray queryEmployeeByName(String employeeName) {
		return queryEmployeeByName(employeeName,"Employee");
	}
	
	public JSONArray queryEmployeeByName(String employeeName,String type) {
		JSONArray ret = new JSONArray();
		if (employeeName == null || employeeName.isEmpty()) {
			return ret;
		}
		String[] filterEmployeeAry = employeeName.split("\\,");
		String filterCmd = "";
		for (String iter : filterEmployeeAry) {
			if (filterCmd == "") {
				filterCmd = " E.name like \'%" + iter + "%\' ";
			} else {
				filterCmd += " or E.name like \'%" + iter + "%\' ";
			}
		}
		String cmd="";
		if(type == null) {
			cmd = "from Employee as E where (" + filterCmd+")";
		}else if(type.equals("Employee")) {
			cmd = "from Employee as E where  E.class= Employee and (" + filterCmd+")";
		}else if(type.equals("Visitor")) {
			cmd = "from Employee as E where  E.class= Visitor and (" + filterCmd+")";
		}
		
		List<Employee> oEmployeeList = this.employeeDao.findByHQL(cmd);
		for (Employee iter : oEmployeeList) {
			JSONObject temp = new JSONObject();
			temp.put("id", iter.getId());
			ret.add(temp);
		}
		return ret;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONArray queryEmployeeByDepName(String depName) {
		// TODO Auto-generated method stub
		JSONArray ret = new JSONArray();
		if (depName == null || depName.isEmpty()) {
			return ret;
		}
		String[] filterEmployeeAry = depName.split("\\,");
		String filterCmd = "";
		for (String iter : filterEmployeeAry) {
			String[] split=iter.split(":");//传递过来的值是编号:名称 格式
			iter=split.length > 0 ?split[split.length -1] : iter;
			
			if (filterCmd == "") {
				filterCmd = " E.department.name like \'%" + iter + "%\' ";
			} else {
				filterCmd += " or E.department.name like \'%" + iter + "%\' ";
			}
		}
		List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where E.class=Employee and (" + filterCmd+")");
		for (Employee iter : oEmployeeList) {
			JSONObject temp = new JSONObject();
			temp.put("id", iter.getId());
			ret.add(temp);
		}
		return ret;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONArray queryEmployeeByDepIds(String depIds) {
		// TODO Auto-generated method stub
		JSONArray ret = new JSONArray();
		if (depIds == null || depIds.isEmpty()) {
			return ret;
		}
		String[] filterEmployeeAry = depIds.split("\\,");
		String filterCmd = "";
		for (String iter : filterEmployeeAry) {
			
			if(iter == null || iter.isEmpty()) {
				continue;
			}
			
			if(filterCmd.isEmpty()) {
				filterCmd+="\'" + iter + "\'";
			}else {
				filterCmd+=",\'" + iter + "\'";
			}
		}
		List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where E.department.id  in (" + filterCmd+")");
		for (Employee iter : oEmployeeList) {
			JSONObject temp = new JSONObject();
			temp.put("id", iter.getId());
			ret.add(temp);
		}
		return ret;
	}
	
	public JSONObject queryEmployeeByID(HttpServletRequest request) {
		// TODO Auto-generated method stub
		Employee iter = employeeDao.findById(request.getParameter("id"));
		GlobalInfo.setAttribute("UserName", iter.getName());
				
		JSONObject oRet = new JSONObject();
			
		//用户类型
		oRet.put("currentType", iter.getUserType());
 		oRet.put("name", iter.getName());
		oRet.put("code", iter.getCode());
		oRet.put("userName", iter.getUserName());
		
		oRet.put("quartersLeave", iter.getQuartersLeave());
		
		oRet.put("Email", iter.getEmail());
		oRet.put("phone", iter.getPhone());
		oRet.put("address", iter.getHomeaddress());
		oRet.put("state",  iter.getnState().equals(EmployeeState.WORK)? LangHelper.getMessage("1000_incumbency"): LangHelper.getMessage("1000_dimission"));
		
		if(iter.getQuarters() != null)
		{
			oRet.put("quarters", iter.getQuarters().getName());
			oRet.put("quartersid", iter.getQuarters().getId());		
		}
		
		if (iter.getDepartment() != null)  {
			oRet.put("dep", iter.getDepartment().getName());
			oRet.put("depid", iter.getDepartment().getId());
		}
		
		oRet.put("sex", iter.getnSex().equals(EmployeeSex.MAN)? LangHelper.getMessage("1000_man"): LangHelper.getMessage("1000_woman"));
		
		
		if (iter.getEnterWorkDate() != null)  {
			oRet.put("enterWorkTime",new SimpleDateFormat("yyyy-M-d").format(iter.getEnterWorkDate()));
		}
 		oRet.put("politicalStatus", (iter.getPoliticalStatusDicItem() == null ) ? "":CommonHelper.getDictionItemNameByID(request,dao, iter.getPoliticalStatusDicItem().getId()));//政治面貌
 		oRet.put("nation",(iter.getNationDicItem() == null )? "":CommonHelper.getDictionItemNameByID(request,dao, iter.getNationDicItem().getId()));//民族
//		oRet.put("certificateTypeID", (iter.getCertificateTypeDicItem() == null ) ? "":iter.getCertificateTypeDicItem().getId());
		oRet.put("certificateType", (iter.getCertificateTypeDicItem() == null ) ? "" :CommonHelper.getDictionItemNameByID(request,dao, iter.getCertificateTypeDicItem().getId()));//证件类型
		oRet.put("certificateNumber", iter.getCertificateNumber());
		oRet.put("officePhone", iter.getOfficePhone());
		
		if (iter.getSmBirthDate() != null)  {
			oRet.put("birthDay",new SimpleDateFormat("yyyy-M").format(iter.getSmBirthDate()));
		}
		
		if (iter.getEffectiveStartDate() != null)  {
			oRet.put("effectiveStartDate",new SimpleDateFormat("yyyy-MM-dd").format(iter.getEffectiveStartDate()));
		}
		
		if (iter.getEffectiveEndDate() != null)  {
			oRet.put("effectiveEndDate",new SimpleDateFormat("yyyy-MM-dd").format(iter.getEffectiveEndDate()));
		}
		
		
		String tids="";
		String tName="";
		for(CommTree talent : iter.getTalentList())
		{
			if(tName.equals(""))
			{
				tName = talent.getName();
			    tids = talent.getId();
			}
			else
			{
				tName+=","+  talent.getName();
				tids +="##"+ talent.getId();
			}
		}
		oRet.put("talentNames", tName);
		oRet.put("talentids", tids);
		
		
		if (iter.getHeadportraitUrlServerPath() != null)  {				
			/*String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
					+"://" + request.getServerName()//服务器地址 
					+ ":" + CommonHelper.getServerPort(request) //端口号 
					+ request.getContextPath() //应用名称，如果应用名称为
					; //请求参数	        
			//String  str1 =   requestUrl + "\\"+ iter.getHeadportraitUrlServerPath(); 
			String  str1=  requestUrl + "/CommonResource/downTrainHeadFile?imgUrl="+iter.getHeadportraitUrlServerPath();
			if(DistributionBaseMgr.download(iter.getHeadportraitUrlServerPath()).exists()){//判断文件是否存在
				oRet.put("photo",str1);	
			}*/
			String strTemp = DistributionBaseMgr.getPreViewUrl(request, iter.getHeadportraitUrlServerPath()) ;
			if(!strTemp.isEmpty()){//判断文件是否存在
				oRet.put("photo",strTemp);	
			}
			
		}
		
		//统计获取证书数量
		oRet.put("validCertNum",iter.getEmpValidCertSet().size());	
		//统计勋章数量
		oRet.put("validMedalNum",iter.getEmpValidMedalSet().size());
		//统计总积分
		oRet.put("totalCredits",iter.getTotalCreditScore());	
		//统计点点券
		oRet.put("totalTickets",iter.getTickets());
		
		return oRet;
		
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getEmployeeByID(String id) {
		JSONObject oRet = new JSONObject();
		Employee oEmployee = this.employeeDao.findById(id);
		if (oEmployee != null) {			
			oRet.put("id", oEmployee.getId());
			oRet.put("userName", oEmployee.getUserName());
			oRet.put("name", oEmployee.getName());
			oRet.put("depart", oEmployee.getDepartment() == null ?"": oEmployee.getDepartment().getName());
			oRet.put("code", oEmployee.getCode());
			oRet.put("password", oEmployee.getPassword());
			oRet.put("quarters", oEmployee.getQuarters()!=null?oEmployee.getQuarters().getName():"");
			oRet.put("position", oEmployee.getQuarters()!=null?oEmployee.getQuarters().getoPosition().getName():"");
			oRet.put("departpath", oEmployee.getDepartment() == null ?"": oEmployee.getDepartment().getPath());
			
			return oRet;
		}
		return new JSONObject();
	}
	
 	public JSONObject getAllEmployeeData(Session session) {
 		JSONObject oData=new JSONObject();
//		//提前获取人员Map
// 		List<Employee> oEmployeetList =dao.findByHQL(session,"from Employee as E ",Employee.class);
// 		for(Employee oEmployee : oEmployeetList) {
//
// 			JSONObject oRet = new JSONObject();
// 			if (oEmployee != null) {
// 				oRet.put("name", oEmployee.getName());
// 				oRet.put("depart", oEmployee.getDepartment() == null ?"": oEmployee.getDepartment().getName());
// 				oRet.put("code", oEmployee.getCode());
// 				oRet.put("certNumber", oEmployee.getCertificateNumber());
// 				oRet.put("password", oEmployee.getPassword());
// 				oRet.put("quarters", oEmployee.getQuarters()!=null?oEmployee.getQuarters().getName():"");
// 				oRet.put("position", oEmployee.getQuarters()!=null?oEmployee.getQuarters().getoPosition().getName():"");
// 				oRet.put("departpath", oEmployee.getDepartment() == null ?"": oEmployee.getDepartment().getPath());
// 				oData.put(oEmployee.getId(), oRet);
// 			} 			
// 		}
 		

 		employeeDao.getAllEmployee(session,null, oData);

 		return oData;
	}
	
	public Boolean updataPassword(String eID, String password) {
		// TODO Auto-generated method stub
		try {
			Employee em = employeeDao.findById(eID);
			
			em.setPassword(password);
			employeeDao.update(em);
			return true;
		} catch (Exception e) {
			return false;
		}
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querypositionsystem(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		PositionType oRoot = dao.findById(PositionType.RootId,PositionType.class);
		
		return oRoot.getTree();
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addpositiontype(HttpServletRequest request) {
		// TODO Auto-generated method stub
		 PositionType oChildtype = null;
		 
		  oChildtype = new PositionType();
          PositionType otype = dao.findById( request.getParameter("parentNode"), PositionType.class);
          oChildtype.setName(request.getParameter("NodeContent"));
          oChildtype.setCode(request.getParameter("Code"));
          oChildtype.setoParent(otype);
          otype.getChildtypeset().add(oChildtype);
          
          dao.save(oChildtype);
         
         
          if(oChildtype.getCode() == null || oChildtype.getCode().isEmpty())
  		{
  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from PositionType as E ").toString());
  		 
  			
  			String strNewCode = "";
  			String hqlStr="";
  			while(true)
  			{
  				 
  				{

  					strNewCode = "P"+nCount;
  					hqlStr="select count(*) from PositionType as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oChildtype.getId()+"\'";
  					
  				}
  				
  			 
  					if( Integer.parseInt (departmentDao.findCountByHQL(hqlStr).toString() )==0) {
  						 
  						break;
  					}
  					else
  					{
  						nCount++;
  					}
  					
  					
  			}
  			
  			oChildtype.setCode(strNewCode);
  		}
          
          
          
          
          if ( Integer.parseInt(dao.findCountByHQL("select count(*) from PositionType as P where P.code=\'"+ oChildtype.getCode()+"\'  and P.id !=\'"+oChildtype.getId() +"\'").toString() )  > 0)
          {
        	return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638") + oChildtype.getCode() + LangHelper.getMessage("auto_1441"));
          }


          if (oChildtype.getoParent() == null)
          {
        	  return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1442"));
          }
          
          
          JSONObject ret = new JSONObject();
          ret.put("id", oChildtype.getId());
          ret.put("code", oChildtype.getCode());
          
          
          
		return OperResult.CreateResult(OperResult.Success, ret.toString());
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editpositiontype(HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
        PositionType oChildtype = dao.findById( request.getParameter("id"), PositionType.class);
        oChildtype.setName(request.getParameter("NodeContent"));
        oChildtype.setCode(request.getParameter("Code"));
        
        dao.update(oChildtype);
        
        if(oChildtype.getCode() == null || oChildtype.getCode().isEmpty())
  		{
  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from PositionType as E ").toString());
  		 
  			
  			String strNewCode = "";
  			String hqlStr="";
  			while(true)
  			{
  				 
  				{

  					strNewCode = "P"+nCount;
  					hqlStr="select count(*) from PositionType as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oChildtype.getId()+"\'";
  					
  				}
  				
  			 
  					if( Integer.parseInt (departmentDao.findCountByHQL(hqlStr).toString() )==0) {
  						 
  						break;
  					}
  					else
  					{
  						nCount++;
  					}
  					
  					
  			}
  			
  			oChildtype.setCode(strNewCode);
  		}
          
        
        
        if ( Integer.parseInt(dao.findCountByHQL("select count(*) from PositionType as P where P.code=\'"+ oChildtype.getCode()+"\'  and P.id !=\'"+oChildtype.getId() +"\'").toString()  ) > 0)
        {
      	return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638") + oChildtype.getCode() + LangHelper.getMessage("auto_1441"));
        }


        if (oChildtype.getoParent() == null)
        {
      	  return  OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1442"));
        }
        
        
        
        
        JSONObject ret = new JSONObject();
        ret.put("id", oChildtype.getId());
        ret.put("code", oChildtype.getCode());
        
        
        
		return     OperResult.CreateResult(OperResult.Success, ret.toString());
	}
 

	public JSONObject deletepositiontype(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		try(Session oSession = dao.openSession())
		{
		Transaction transaction = oSession.beginTransaction();
		   PositionType oChildtype = dao.findById(oSession, request.getParameter("id"), PositionType.class);
		   
		   if(oChildtype.getChildtypeset().size() > 0)
		   {
			   return     OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1443"));
		   }
		   if(oChildtype.getItemSet().size() > 0)
		   {
			   return     OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_1444"));
		   }
		   oChildtype.getoParent().getChildtypeset().remove(oChildtype);
		   
		  
		   oChildtype.setoParent(null);
		
		   dao.delete(oSession,oChildtype);
		   
		   
			try
			{
				transaction.commit();
			}
			catch(Exception ep)
			{
				transaction.rollback();
				
				return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_681"));
			}
		}
		catch(Exception ep)
		{
		 
			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}
		   return     OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addPositionItem(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		PositionItem oChildtype = null;
		
		PositionType otype = null;
        oChildtype = new PositionItem();
        dao.save(oChildtype);
       
        otype = dao.findById(request.getParameter("parentNode"), PositionType.class);

        if(otype  == null)
        {
        
        	oChildtype.setParent(dao.findById(request.getParameter("parentNode"), PositionItem.class) );
        	oChildtype.getParent().getChildrenList().add(oChildtype);
        }
        else
        {
        
        	otype.getItemSet().add(oChildtype);
        	oChildtype.setOwnerType(otype);
        
        }
        oChildtype.setName(request.getParameter("NodeContent"));
        oChildtype.setCode(request.getParameter("Code"));
        oChildtype.setIsDel(false);

      
        if(oChildtype.getCode() == null || oChildtype.getCode().isEmpty())
  		{
  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from PositionItem as E ").toString());
  		 
  			
  			String strNewCode = "";
  			String hqlStr="";
  			while(true)
  			{
  				 
  				 

  					//strNewCode = "P"+nCount;
  					
  					Map<String,String> map=new HashMap<String,String> ();
	  				map.put("no",String.valueOf(nCount));
	  				strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.PositionCode,map,dao,dao.getSession());
  					
  					hqlStr="select count(*) from PositionItem as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oChildtype.getId()+"\'";
  					
  				 
  				
  			 
  					if( Integer.parseInt (dao.findCountByHQL(hqlStr).toString() )==0) {
  						 
  						break;
  					}
  					else
  					{
  						nCount++;
  					}
  					
  					
  			}
  			
  			oChildtype.setCode(strNewCode);
  		}
          
        
        
        
        if ( Integer.parseInt(dao.findCountByHQL("select count(*) from PositionItem as P where P.code=\'"+ oChildtype.getCode()+"\'  and P.id !=\'"+oChildtype.getId() +"\'").toString() )  > 0)
        {
        	return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638") + oChildtype.getCode() + LangHelper.getMessage("auto_1441"));
        }
        
        
        
        JSONObject ret = new JSONObject();
        ret.put("id", oChildtype.getId());
        ret.put("code", oChildtype.getCode());
        
        
        
		return OperResult.CreateResult(OperResult.Success, ret.toString());
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject editPositionItem(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		PositionItem oChildtype =dao.findById(request.getParameter("id"), PositionItem.class);
		
		 oChildtype.setName(request.getParameter("NodeContent"));
	        oChildtype.setCode(request.getParameter("Code"));

	        dao.update(oChildtype);
	        
	        if(oChildtype.getCode() == null || oChildtype.getCode().isEmpty())
	  		{
	  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from PositionItem as E ").toString());
	  		 
	  			
	  			String strNewCode = "";
	  			String hqlStr="";
	  			while(true)
	  			{
	  				 
	  			 

	  					//strNewCode = "P"+nCount;
	  				Map<String,String> map=new HashMap<String,String> ();
	  				map.put("no",String.valueOf(nCount));
	  				strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.PositionCode,map,dao,dao.getSession());
	  					hqlStr="select count(*) from PositionItem as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oChildtype.getId()+"\'";
	  					
	  				 
	  				
	  			 
	  					if( Integer.parseInt (dao.findCountByHQL(hqlStr).toString() )==0) {
	  						 
	  						break;
	  					}
	  					else
	  					{
	  						nCount++;
	  					}
	  					
	  					
	  			}
	  			
	  			oChildtype.setCode(strNewCode);
	  		}
	          
	        
	        if ( Integer.parseInt(dao.findCountByHQL("select count(*) from PositionItem as P where P.code=\'"+ oChildtype.getCode()+"\'  and P.id !=\'"+oChildtype.getId() +"\'").toString() )  > 0)
	        {
	      	return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+ LangHelper.getMessage("auto_638")+ oChildtype.getCode() + LangHelper.getMessage("auto_1441"));
	        }
	        
	        
	        JSONObject ret = new JSONObject();
	        ret.put("id", oChildtype.getId());
	        ret.put("code", oChildtype.getCode());
	        
	        
	        
			return OperResult.CreateResult(OperResult.Success, ret.toString());
	}
 
	public JSONObject deletePositionItem(HttpServletRequest request) {
		// TODO Auto-generated method stub

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();
			PositionItem oChildtype = dao.findById(oSession, request.getParameter("id"), PositionItem.class);

			if (oChildtype.quartersSet.size() > 0) {
				return OperResult.onlyCreateResult(OperResult.Failed,  LangHelper.getMessage("x_0059"));
			}
			if (oChildtype.getChildrenList().size() > 0) {
				return OperResult.onlyCreateResult(OperResult.Failed,  LangHelper.getMessage("auto_1445"));
			}
			
			if(oChildtype.getOwnerType() != null)
			{
			oChildtype.getOwnerType().getItemSet().remove(oChildtype);
			
			dao.update(oSession, oChildtype.getOwnerType());
			
			oChildtype.setOwnerType(null);
			}
			else
			{
				oChildtype.getParent().getChildrenList().remove(oChildtype);
				oChildtype.setParent(null);
			}
			oChildtype.setCode("");
			oChildtype.setIsDel(true);
			dao.update(oSession, oChildtype);
//			dao.delete(oSession, oChildtype);

			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_681"));
			}

		} catch (Exception ep) {
			return OperResult.onlyCreateResult(OperResult.Failed, ep.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject editquarter(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		Quarters oQuarter = dao.findById(request.getParameter("id"), Quarters.class) ;
		// 编辑职位名称，修改ES中数据
		if (!oQuarter.getName().equals(request.getParameter("quartersname"))) {
			try {
				SearchRequest searchRequest = new SearchRequest("employee_index");
				SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
				QueryBuilder queryBuilder = QueryBuilders.termQuery("quarters", oQuarter.getName());
				sourceBuilder.query(queryBuilder);
				searchRequest.source(sourceBuilder);
				SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
				if (searchResponse.getHits().getTotalHits() > 0) {
					BulkRequest bulkRequest = new BulkRequest();
					for (SearchHit hit : searchResponse.getHits().getHits()) {
						String documentId = hit.getId();
						Map<String, Object> map = hit.getSourceAsMap();
						ESEmployee esEmployee = new ESEmployee();
						esEmployee.setId(map.get("id").toString());
						esEmployee.setCode(map.get("code").toString());
						esEmployee.setUsername(map.get("username").toString());
						esEmployee.setSex(map.get("sex").toString());
						esEmployee.setDepartment(map.get("department").toString());
						esEmployee.setQuarters(request.getParameter("quartersname"));
						esEmployee.setPhone(map.get("phone").toString());
						esEmployee.setEmail(map.get("email").toString());
						UpdateRequest updateRequest = new UpdateRequest().index("employee_index").id(documentId);
						updateRequest.doc(JSON.toJSONString(esEmployee), XContentType.JSON);
						bulkRequest.add(updateRequest);
					}
					if (bulkRequest.numberOfActions() > 0) {
						BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
						System.out.println("bulkResponse = " + bulkResponse);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
        oQuarter.setName(request.getParameter("quartersname"));
        oQuarter.setCode(request.getParameter("Code"));
        oQuarter.setStrDesc(request.getParameter("desc"));
        oQuarter.setRzyqDesc(request.getParameter("rzyqDesc"));
        oQuarter.setGzyq(request.getParameter("gzyq"));

		if(oQuarter.getCode() == null || oQuarter.getCode().isEmpty())
	  		{
	  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from Quarters as E ").toString()); 
	  			String strNewCode = "";
	  			String hqlStr="";
	  			while(true)
	  			{ 
	  					//strNewCode = "Q"+nCount;
	  					Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(nCount));
  						strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.QuartersCode,map,dao,dao.getSession());
	  					
	  					hqlStr="select count(*) from Quarters as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oQuarter.getId()+"\'";
	  					 
	  					if( Integer.parseInt (dao.findCountByHQL(hqlStr).toString() )==0) { 
	  						break;
	  					}
	  					else
	  					{
	  						nCount++;
	  					} 
	  			}
	  			
	  			oQuarter.setCode(strNewCode);
	  		}
	          
        if ( Integer.parseInt(dao.findCountByHQL("select count(*) from Quarters as P where P.code=\'"+ oQuarter.getCode()+"\'  and P.id !=\'"+oQuarter.getId() +"\'").toString() )  > 0)
	    {
	      	return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638") + oQuarter.getCode() + LangHelper.getMessage("auto_1441"));
	    }
        dao.update(oQuarter);

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject addquarter(HttpServletRequest request) {
		// TODO Auto-generated method stub
		 
        
         Quarters oQuarter = new Quarters();
         PositionItem positionItem = dao.findById(request.getParameter("parentid"), PositionItem.class);
         
         oQuarter.setName(request.getParameter("quartersname"));
         oQuarter.setCode(request.getParameter("Code"));
         oQuarter.setStrDesc(request.getParameter("desc"));
         oQuarter.setRzyqDesc(request.getParameter("rzyqDesc"));
         oQuarter.setGzyq(request.getParameter("gzyq"));
         oQuarter.setIsDel(false);
         oQuarter.setoPosition(positionItem);
         positionItem.getQuartersSet().add(oQuarter);
         
         dao.save(oQuarter);
         
         if(oQuarter.getCode() == null || oQuarter.getCode().isEmpty())
	  		{
	  			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from Quarters as E ").toString());
	  		 
	  			
	  			String strNewCode = "";
	  			String hqlStr="";
	  			while(true)
	  			{ 
//	  					strNewCode = "Q"+nCount;
	  				     Map<String,String> map=new HashMap<String,String> ();
						map.put("no",String.valueOf(nCount));
						strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.QuartersCode,map,dao,dao.getSession());
	  					hqlStr="select count(*) from Quarters as E where E.code=\'"+strNewCode+"\' and E.id !=\'" + oQuarter.getId()+"\'";
	  					
	  				 
	  				
	  			 
	  					if( Integer.parseInt (dao.findCountByHQL(hqlStr).toString() )==0) {
	  						 
	  						break;
	  					}
	  					else
	  					{
	  						nCount++;
	  					}
	  					
	  					
	  			}
	  			
	  			oQuarter.setCode(strNewCode);
	  		}
	          
         if ( Integer.parseInt(dao.findCountByHQL("select count(*) from Quarters as P where P.code=\'"+  oQuarter.getCode()+"\'  and P.id !=\'"+oQuarter.getId() +"\'").toString() )  > 0)
        {
 	      	return  OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("auto_1440")+","+LangHelper.getMessage("auto_638") + oQuarter.getCode() + LangHelper.getMessage("auto_1441"));
        }
         
         return     OperResult.CreateResult(OperResult.Success);
	}
	 

	public JSONObject deletequarter(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		
		try(Session oSession = dao.openSession())
		{ 
			Transaction transaction = oSession.beginTransaction();
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				Quarters quarters = dao.findById(oSession, id, Quarters.class);
				quarters.setCode("");
				quarters.setIsDel(true);
				quarters.getoPosition().getQuartersSet().remove(quarters);
				dao.update(oSession, quarters);
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
					
				return OperResult.onlyCreateResult(OperResult.Failed,LangHelper.getMessage("auto_681"));
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

	public JSONObject queryquarters(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("(Q.isDel = 0 or Q.isDel is null)");
		if (request.getParameter("id") != null && !request.getParameter("id").isEmpty()) {
			oFitlerList.add("Q.oPosition.id = \'" + request.getParameter("id") + "\'");
		}
		
		if (request.getParameter("depid") != null && !request.getParameter("depid").isEmpty()) {
			
			Department dep = dao.findById(request.getParameter("depid"), Department.class);
			
			
			String strQuartestid = "";
		 for(String Siter :	dep.getWorkOutItemMap().keySet())
		 {
			 if(strQuartestid.isEmpty())
			 {
				 strQuartestid = "\'" + Siter+"\'";
			 }
			 else
			 {
				 strQuartestid =strQuartestid + ",\'" + Siter+"\'";
			 }
		 }
			if(!strQuartestid.isEmpty()){
				oFitlerList.add("Q.id in  (" + strQuartestid + ")");
			}else{//职务不存在，直接返回
				return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
			}
		}
		
		
		
		
		if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
			oFitlerList.add("Q.name like \'%" + request.getParameter("name") + "%\'");
		}
		
		String order = "";
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
			order = " order by Q.name " + request.getParameter("sord");
		}
		List<Quarters> oQuartersList = dao.findByHQL("from Quarters as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Quarters.class, nStartIndex, nRowsCount);
		
		nTotalCount = Integer.parseInt(dao
				.findCountByHQL("select count(*) from Quarters  as Q " + TableHelper.buildfilter(oFitlerList, true))
				.toString());
		
		
		for(Quarters iter :oQuartersList)
		{
			DataRow oRow = oTable.newRow();
			
			oRow.setValue("id",iter.getId());
			oRow.setValue("quartersname", iter.getName());
			oRow.setValue("name", iter.getName());
			oRow.setValue("quarterscode", iter.getCode());
			oRow.setValue("Des", iter.getStrDesc());
            
			oRow.setValue("rzyqDesc", iter.getRzyqDesc());
			oRow.setValue("gzyq", iter.getGzyq());
             
			if(iter.getoPosition() != null)
			{
				oRow.setValue("position", iter.getoPosition().getName());
				oRow.setValue("positionid", iter.getoPosition().getId());
				if(iter.getoPosition().getOwnerType() != null)
				{
			
					oRow.setValue("positiontypeid", iter.getoPosition().getOwnerType().getId());
					oRow.setValue("positiontype", iter.getoPosition().getOwnerType().getName());
				}
			}
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	public JSONObject queryresult(HttpServletRequest request) {
		// TODO Auto-generated method stub
		
		return	JSONObject.parseObject( RequestResultMap.getResult(request.getParameter("id")));
		
	}

		
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public boolean curUserisAdmin() {
		// TODO Auto-generated method stub
		
		if(GlobalInfo.getUserInfo()==null) {
			throw new BizException("701", "curUser is null");
		}
		
		Employee oEmployee = this.employeeDao.findById( GlobalInfo.getUserInfo() );
		if (oEmployee == null) {
			return false;
		}
			
		return  oEmployee.getDepartment()  == null || GlobalInfo.getSinopecAdminUIDs().contains(oEmployee.getClerkNumber());
	}
	
	public boolean curUserisAdmin(String userID) {
		Employee oEmployee = this.employeeDao.findById(userID );
		return  oEmployee != null && (oEmployee.getDepartment()  == null ||
				GlobalInfo.getSinopecAdminUIDs().contains(oEmployee.getClerkNumber()));
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryWorkWaitingData(HttpServletRequest request) {
		Employee oEmployee = this.employeeDao.findById( GlobalInfo.getUserInfo() );
		if (oEmployee == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0846"));
		}
		//Timestamp nowTS=new Timestamp(System.currentTimeMillis());//当前时间
		Timestamp now=CommonHelper.getZeroTimeStamp(0);//当前时间零点零分零秒时间戳
		Timestamp dayb7=CommonHelper.getZeroTimeStamp(7-1);//7天前的时间零点零分零秒时间戳
		Timestamp dayb30=CommonHelper.getZeroTimeStamp(30-1);//30天前的时间零点零分零秒时间戳

		int dayNum=0;//今日待办数
		int weekNum=0;//一周待办数
		int monthNum=0;//一月待办数
		int allNum=0;//全部待办数

		JSONArray ary = new JSONArray();	
		String requestType=request.getParameter("type");//请求的类型
		String firstRequest=request.getParameter("firstRequest");//页面首次请求的标志
		String[] array=request.getParameterValues("array[]");	 //获取上次的参数数组
		JSONArray nowArray = new JSONArray();
		Set<String> set= array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();

		for( PendingTableItem pd:  oEmployee.getPendingSet(dao,null).values()){
			/* double differece=(nowTS.getTime()-pd.achieveTime.getTime())/(1000*86400);//一天有86400秒,计算相隔天数
			 if(differece <1){//一天以内
				 dayNum++;
				 weekNum++;
				 monthNum++;
				 allNum++;			 
			 }else if(differece <7){//一周以内
				 weekNum++;
				 monthNum++;
				 allNum++;
			 }else if(differece <30){//一月以内
				 monthNum++;
				 allNum++;	
			 }else{//一月以上
				 allNum++;	
			 }*/
			if(pd.getAchieveTime().after(now)){//当前时间的零点零分零秒之后
				JSONObject temp = new JSONObject();
				//判断当前今日待办是否为新增的待办，通过传递过来的参数比较是否为新增
				if(requestType != null  && requestType.equals("forWork")){
					//判断当前距离课程的开始时间是否只有一天        	  
					temp.put("isAdd",false);
					nowArray.add(pd.getId());
					if(firstRequest != null  && Boolean.parseBoolean(firstRequest) == false){//页面首次请求不比较是否为新增发布课程
						if(!set.contains(pd.getId())){
							temp.put("isAdd",true);
				
							String innerHtml= LangHelper.getMessage("auto_1446")+"<b>"+"<a  href='#' onclick=openTable(this)  type='" +pd.getTable().getShowname() + "' tableid= " +pd.getTable().getId() + " >"
									+LangHelper.getMessage(pd.getTable().getShowname())+pd.getTable().getId()+ "</a></b>"+LangHelper.getMessage("auto_1178");				
							temp.put("content", innerHtml);
						}        		  
					}	
				}
				ary.add(temp);			

				dayNum++;
				weekNum++;
				monthNum++;
				allNum++;				
			}else if(pd.getAchieveTime().after(dayb7)){//七天前的零点零分零秒时间之后
				weekNum++;
				monthNum++;
				allNum++;	
			}else if(pd.getAchieveTime().after(dayb30)){//30天前的零点零分零秒时间之后
				monthNum++;
				allNum++;	
			}else{//一月以上
				allNum++;	
			}
		}
		JSONObject requestObj = new JSONObject();
		requestObj.put("dayUpcoming", dayNum);
		requestObj.put("weekUpcoming", weekNum);
		requestObj.put("monthUpcoming", monthNum);
		requestObj.put("allUpcoming", allNum);

		requestObj.put("array", nowArray);   
		requestObj.put("data", ary);

		return requestObj;
	}
 
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public boolean tableIsInEmployeePendingList(String userInfo, String tableid) {
		// TODO Auto-generated method stub
		 
		
		return employeeDao.findById(userInfo).getPendingSet(dao,null).containsKey(tableid);
	}
 
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public String queryDepIDByUserID(String loginId) {
		Employee oEmployee = this.employeeDao.findById(loginId );	
		return oEmployee.getDepartment().getId();
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryWorkWaitingList(HttpServletRequest request) {

		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("P.pendingEmployee.id=\'"+GlobalInfo.getUserInfo()+"\'");

		String workwaitingstyle=request.getParameter("workwaitingstyle");
		if (workwaitingstyle != null && !workwaitingstyle.toString().isEmpty()) {
			//long nowtime=new Date().getTime();
			Timestamp current=new Timestamp(System.currentTimeMillis());//当前时间
			Timestamp now=CommonHelper.getZeroTimeStamp(0);//当前时间零点零分零秒时间戳
			//Timestamp dayb1=CommonHelper.getZeroTimeStamp(1);//一天前的时间零点零分零秒时间戳
			Timestamp dayb7=CommonHelper.getZeroTimeStamp(7-1);//7天前的时间零点零分零秒时间戳
			Timestamp dayb30=CommonHelper.getZeroTimeStamp(30-1);//30天前的时间零点零分零秒时间戳

			if(workwaitingstyle.equals("dayUpcoming")){//一天内
				oFitlerList.add("P.achieveTime between \'"+now+"\' and \'"+current+"\'");
			}else if(workwaitingstyle.equals("weekUpcoming")){//一周内
				oFitlerList.add("P.achieveTime between \'"+dayb7+"\' and \'"+current+"\'");
			}else if(workwaitingstyle.equals("monthUpcoming")){//一月内
				oFitlerList.add("P.achieveTime between \'"+dayb30+"\' and \'"+current+"\'");
			}/*else if(workwaitingstyle.equals("allUpcoming")){//所有			
			}*/					
		}


		String order = "";
		oFitlerList.add("P.pendingEmployee is not null");
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("pendname")) {
			order = " order by P.pendingOperType " + request.getParameter("sord");
		}
		if (request.getParameter("sidx") != null &&  request.getParameter("sidx").equals("createtime")) {
			order = " order by P.achieveTime " + request.getParameter("sord");
		}
		/*if (request.getParameter("sidx").equals("postusername")) {
			order = " order by P.table. " + request.getParameter("sord");
		}*/
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("tableId")) {
			order = " order by P.table.id " + request.getParameter("sord");
		}
		
		List<PendingTableItem> oEmployeeList = pendingTableItemDao.findByHQL("Select P from PendingTableItem P "+ TableHelper.buildfilter(oFitlerList, true) + order, nStartIndex, nRowsCount);


		nTotalCount = Integer.parseInt(pendingTableItemDao.findCountByHQL("Select count(*) from PendingTableItem P "+ TableHelper.buildfilter(oFitlerList, true)).toString());

		SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		for (PendingTableItem iter : oEmployeeList) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getTable().getId());
			oRow.setValue("class", iter.getTable().getShowname());
			//oRow.setValue("tableId", iter.table.getId());			
			oRow.setValue("pendname", LangHelper.getMessage( iter.getTable().getShowname()));
			if(iter.getTable().getCreateTableEmployeeID() != null)
				oRow.setValue("postusername",this.employeeDao.findById(iter.getTable().getCreateTableEmployeeID()).getName());

			oRow.setValue("createtime",  format.format(new Date(iter.getAchieveTime().getTime())));
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		 

	}
	
	//下载导入模板文件
	public ResponseEntity<byte[]> downloadModule(HttpServletRequest request) throws IOException {

		//1：获取证件类型、民族、政治面貌数据
		List<String>  nationSourceList =new ArrayList<>();
		List<String>  certificateTypeSourceList =new ArrayList<>();
		List<String>  politicsSourceList =new ArrayList<>();

		DataDictionaryClass nationClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrNationID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	nationList=new ArrayList<DataDictionaryItem>(); 
		nationClass.getAllChild(nationList);
		for(DataDictionaryItem item : nationList){
			nationSourceList.add( LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}

		DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
		certificateClass.getAllChild(cList);
		for(DataDictionaryItem item : cList){
			certificateTypeSourceList.add( LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}

		DataDictionaryClass politicsClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrPoliticsID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	pList=new ArrayList<DataDictionaryItem>(); 
		politicsClass.getAllChild(pList);
		for(DataDictionaryItem item : pList){
			politicsSourceList.add(LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}
		
		Map<String,Integer> politicsSourcePotion=new HashMap<String,Integer>();
		politicsSourcePotion.put("firstRow",2);
		politicsSourcePotion.put("firstCol",11);
		politicsSourcePotion.put("endRow",5000);
		politicsSourcePotion.put("endCol",11);
		
		Map<String,Integer> nationSourcePotion=new HashMap<String,Integer>();
		nationSourcePotion.put("firstRow",2);
		nationSourcePotion.put("firstCol",12);
		nationSourcePotion.put("endRow",5000);
		nationSourcePotion.put("endCol",12);
		
		Map<String,Integer> certificateTypeSourcePotion=new HashMap<String,Integer>();
		certificateTypeSourcePotion.put("firstRow",2);
		certificateTypeSourcePotion.put("firstCol",13);
		certificateTypeSourcePotion.put("endRow",5000);
		certificateTypeSourcePotion.put("endCol",13);
    			
		//2：构造传入的参数
		List<List<String>>dataSource=new ArrayList<>();//保存记录的数据
		List<Map> positionSource=new ArrayList<Map>();//保留位置的数据
		dataSource.add(politicsSourceList);
		positionSource.add(politicsSourcePotion);
		dataSource.add(nationSourceList);
		positionSource.add(nationSourcePotion);
		dataSource.add(certificateTypeSourceList);
		positionSource.add(certificateTypeSourcePotion);
		
		//3:保存数据到模板文件，添加下拉框
		String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
		// 设置文件后缀
		String exfileSuffix = ".xlsx";
		// 判断并创建保存用的文件夹
		File exfile = new File(exfilePath);
		if (!exfile.exists()) {
			exfile.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
		String destPath=new File(exfilePath,exfileName).getAbsolutePath();

		ServletContext servletContext = request.getServletContext();
		String fileName="user_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
		
		ExportExcelUtil.readImpTempleAddDownBox(realPath, dataSource, positionSource, destPath);
		
		//4:读取指定位置的文件流到本地
		HttpHeaders headers = new HttpHeaders();    
		File tempExecfile = new File(exfilePath,exfileName);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", fileName);    
		ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(tempExecfile), headers, HttpStatus.CREATED);
		
		//5:删除文件
		try{
			tempExecfile.delete();
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}	
		return response;

	}
	
	//导入用户数据文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public  JSONObject importEmployeesDataFile(MultipartFile fromFile, HttpServletRequest request) {

		
		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();
		// 设置文件上传路径
		String filePath =GlobalInfo.getImportEmployeesFilePath();//获取文件的上传目录
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		if(!fileSuffix.equals(".xls") && !fileSuffix.equals(".xlsx")){
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1447")+"xls"+LangHelper.getMessage("auto_1448")+"xlsx"+LangHelper.getMessage("auto_684"));
		}
		// 判断并创建上传用的文件夹
		File file = new File(filePath);
		if (!file.exists()) {
			file.mkdirs();
		}
		// 重新设置文件名为 UUID，以确保唯一
		fileName=UUID.randomUUID() + fileSuffix;//重新设置文件名
		file = new File(filePath, fileName);
		
		String warnMsg="";//记录警告信息
		String rowWarnMsg="";//记录每行的警告信息提示
		try {
			// 写入文件
			fromFile.transferTo(file);

			//读取Excel文件
			FileInputStream inputStream = new FileInputStream(new File(filePath, fileName));
			List<List<Object>> list;
			list = ImportExcelUtil.getBankListByExcel(inputStream,fileName);
			
			if(list.size() == 0){
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1449"));
			}
			
			//读取完后删除文件
			try{
	            File destFile =new File(filePath, fileName);
	            destFile.delete();
	        }catch(Exception e){
	            e.printStackTrace();
	            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1450"));
	        }			
			
			//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证、部门编号有效性验证、职位编号有效性验证、用户名重复性验证、数据用户编码及用户名重复性验证。错误信息提示行列位置和错误的值
			Map<String,Employee>  emplyoeesMap =new HashMap<String,Employee>();//记录用户的code和Emplyoee对象
			Map<String,Department>  departmentsMap =new HashMap<String,Department>();//记录部门的code和Department对象
			Map<String,Quarters>  quartersMap =new HashMap<String,Quarters>();//记录职位的code和Quarters对象
			Map<String,List<String>>  department2QuarterMap =new HashMap<String,List<String>>();//记录部门的code,对应的所有职位code集合
			
			
			List<Department> oDepartmentList = dao.findByHQL("from Department as D where D.class= Department ",Department.class);
			List<Quarters> oQuartersList = dao.findByHQL("from Quarters",Quarters.class);

			for(Department dep : oDepartmentList){
				departmentsMap.put(dep.getCode(), dep);
				
				if(dep.getWorkOutItemMap()!=null){
					for(String qid:dep.getWorkOutItemMap().keySet()){//遍历部门下的所有职位
						if(department2QuarterMap.get(dep.getCode()) ==null){
							department2QuarterMap.put(dep.getCode(), new ArrayList<String>());
						}
						List<Quarters> quartersFilterList=(List<Quarters>)oQuartersList.stream().filter(c->c.getId().equals(qid)).collect(Collectors.toList());
						if(quartersFilterList != null ){
							department2QuarterMap.get(dep.getCode()).add(quartersFilterList.get(0).getCode());
						}
					}
				}
			}
			for(Quarters quart : oQuartersList){
				quartersMap.put(quart.getCode(), quart);
			}
			Map<String,String> phoneMap = new HashMap<String,String>();
			List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee  ",Employee.class);
			for(Employee emp : oEmployeetList){
				emplyoeesMap.put(emp.getCode(), emp);
				if (StringUtils.isNotBlank(emp.getPhone())) {
					phoneMap.put(emp.getCode(),emp.getPhone());    // 真实手机号
				}
			}
			int empCount =  emplyoeesMap.size();//记录人员数
			
			//查询民族、证件类型、政治面貌Map
			Map<String,String>  nationMap =new HashMap<String,String>();//记录民族的code和String
			Map<String,String>  certificateTypeMap =new HashMap<String,String>();//记录证件类型的code和String
			Map<String,String>  politicsMap =new HashMap<String,String>();//记录政治面貌的code和String
			Map<String,String>  talentMap =new HashMap<String,String>();//记录人才库的code和String
			
			Map<String,DataDictionaryItem> dataDicItemMap=new HashMap<String,DataDictionaryItem>();//记录字典项和字典对象的集合
			
			DataDictionaryClass nationClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrNationID.toString(), DataDictionaryClass.class);
			List<DataDictionaryItem>	nationList=new ArrayList<DataDictionaryItem>(); 
			nationClass.getAllChild(nationList);
			for(DataDictionaryItem item : nationList){
				nationMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
				dataDicItemMap.put(item.getId(), item);
			}
			
			DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
			List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
			certificateClass.getAllChild(cList);
			for(DataDictionaryItem item : cList){
				certificateTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
				dataDicItemMap.put(item.getId(), item);
			}
			
			DataDictionaryClass politicsClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrPoliticsID.toString(), DataDictionaryClass.class);
			List<DataDictionaryItem>	pList=new ArrayList<DataDictionaryItem>(); 
			politicsClass.getAllChild(pList);
			for(DataDictionaryItem item : pList){
				politicsMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
				dataDicItemMap.put(item.getId(), item);
			}
			
			CommTree talentRoot=dao.findById("TalentTreeRoot",CommTree.class);//查询人才库
			List<CommTree>	tList=new ArrayList<CommTree>(); 
			talentRoot.getAllChildrenList(tList);
			for(CommTree item : tList){
				talentMap.put(item.getId(), item.getName());
			}
			
			Map<String,String> checkedEmpCodeMap=new HashMap<String,String>();//记录检测的的员工code
			Map<String,String> checkedEmpUserNameMap=new HashMap<String,String>();//记录检测的的员工UserName		
			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			
			for(int i = 0; i< list.size();i++) {		
				rowErrorMsg="";
				rowWarnMsg="";
				//获取每行数据
				String lcode="";//编号
				String lname="";//姓名
				String luserName="";//登录账号
				String lpwd="";//登录密码	       		
				String ldep="";//部门
				String lposition="";//职位		        		
				String lnsate="";//员工状态
				String lpolitics="";//政治面貌
				String lnation="";//民族
				String lcertificate="";//证件类型
				String ltalentName="";//所属人才库
				String lphone = "";    // 手机号码
				String lcalcDateConstraints = "";//培训内容可见范围
				
				try{
					lcode=list.get(i).get(0).toString();//编号
					lname=list.get(i).get(1).toString();//姓名
					luserName=list.get(i).get(2).toString();//登录账号
					lpwd=list.get(i).get(3).toString();//登录密码	       		
					ldep=list.get(i).get(6).toString();//部门
					lposition=list.get(i).get(7).toString();//职位		        		
					lnsate=list.get(i).get(8).toString();//员工状态					
					
					//判断必填项是否有效，若无效则退出流程
					if( 
							lname == null || lname.equals("") ||
							luserName == null || luserName.equals("") ||
							lpwd == null || lpwd.equals("") ||
							ldep == null || ldep.equals("") ||
							lposition == null || lposition.equals("") ||
							lnsate == null || lnsate.equals("")){
						rowErrorMsg+=LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
					}
				}catch(Exception e){
					//e.printStackTrace();
					if(list.get(i).size() == 1 && !lcode.isEmpty()){//解决下拉框引起的读取无效数据行问题
						continue;
					}
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}

				if(lcode == null || lcode.equals("")){
					while(true)
					{
						Map<String,String> map=new HashMap<String,String> ();
  						map.put("no",String.valueOf(++empCount));
  						lcode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.EmployeeCode,map,dao,dao.getSession());
						
						if(!emplyoeesMap.containsKey(lcode))
						{
							break;
						}						
					}
					list.get(i).set(0, lcode);
				}
				if(lname == null || lname.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1457")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				if(luserName == null || luserName.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				if(lpwd == null || lpwd.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1459")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				boolean departmentExsit=false;
				/*判断部门编号是否存在*/
				/*List<Department> oDepartmentList = dao.findByHQL("from Department as D where D.code= \'"+ldep.trim()+"'",Department.class);	*/				
				if(	ldep == null || ldep.equals("") || !departmentsMap.containsKey(ldep.split(":")[0].trim())){//不存在对应部门
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1460")+":"+ldep.split(":")[0].trim()+"</span>"+LangHelper.getMessage("auto_1742")+";&nbsp;&nbsp;";
				}else{//部门存在
					departmentExsit=true;
				}
				
				/*判断职位编号是否存在*/			
				if(lposition == null || lposition.equals("")){//不存在对应职位
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1461")+":"+lposition.split(":")[0].trim()+"</span>"+LangHelper.getMessage("auto_2767")+";&nbsp;&nbsp;";
				} else {//职位不为空
					if(departmentExsit ){//部门存在
						List<String> dCodeList=department2QuarterMap.get(ldep.split(":")[0].trim());
						if(dCodeList ==null  || !dCodeList.contains(lposition.split(":")[0].trim())){
							rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1461")+":"+lposition.split(":")[0].trim()+"</span>"+LangHelper.getMessage("auto_2768")+";&nbsp;&nbsp;";
						}	
					}

				}
				/*数据用户编码及用户名重复性验证*/
				if(checkedEmpCodeMap.containsKey(lcode.trim())){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+":"+lcode.trim()+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
				}else if(lcode != null && !lcode.equals("")){//不为空加添加到map中
					checkedEmpCodeMap.put(lcode.trim(), "checkedEmpCodeMap");
				}
				if(checkedEmpUserNameMap.containsKey(luserName.trim())){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+":"+luserName.trim()+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
				}else if(luserName != null && !luserName.equals("")){//不为空加添加到map中
					checkedEmpUserNameMap.put(luserName.trim(), "checkedEmpUserNameMap");
				}

				/*用户名重复性验证*/			
				if(lcode != null && !lcode.equals("") && luserName  != null && !luserName.equals("")){
					/*List<Employee> exitUserNameList=dao.findByHQL("from Employee as E where E.userName =\'" + luserName.trim()+"\'",Employee.class);//查询是否存在的username*/	
					Iterator it=	emplyoeesMap.values().iterator();
					boolean sameUsername=false;//判断登录账号是否重复
					while(it.hasNext()){
						Employee emp=(Employee) it.next();
						if(emp.getUserName().equals(luserName.trim()) && !emp.getCode().equals(lcode)) {//用户名存在重复
							rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+":"+luserName.trim()+"</span>"+LangHelper.getMessage("z_0101")+";&nbsp;&nbsp;";
							sameUsername=true;
							break;
						}
					}
					//编码不同，登录账号也不存在，判断用户密码是否为默认的********，若是则提示错误
					if(!emplyoeesMap.containsKey(lcode) && lpwd != null && lpwd.equals(Employee_enum._Default_8bit_PWD.toString())){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1464")+"********"+LangHelper.getMessage("auto_1353")+"</span>;&nbsp;&nbsp;";
					}


				}
				if(lnsate == null || lnsate.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1465")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				
				/*判断出生日期和工作时间数据的有效性*/
				String lbirthDate=list.get(i).size() >5? list.get(i).get(5).toString():"";//出生年月		
				String lenterwork=list.get(i).size() >10? list.get(i).get(10).toString():"";//工作时间				
				try{
					if(!lbirthDate.equals("")){
						Date date=new SimpleDateFormat("yyyy-M").parse( lbirthDate.trim());
					}
				}catch(Exception e){
					list.get(i).set(5, "");
					rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1466")+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
				}
				try{
					if(!lenterwork.equals("")){
						Date date2=new SimpleDateFormat("yyyy-M-d").parse( lenterwork.trim().toString());
					}
				}catch(Exception e){
					list.get(i).set(10, "");
					rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1468")+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
				}
				
				//判断数据字典类型的数据库的有效性
				lpolitics=list.get(i).size() >11?list.get(i).get(11).toString().trim():"";
				lnation=list.get(i).size() >12?list.get(i).get(12).toString().trim():"";        		
				lcertificate=list.get(i).size() >13?list.get(i).get(13).toString().trim():"";
				ltalentName=list.get(i).size() >15?list.get(i).get(15).toString().trim():"";
				lcalcDateConstraints = list.get(i).size() > 20 ? list.get(i).get(20).toString().trim() : "";//培训内容可见范围
				if(lpolitics != null && !lpolitics.isEmpty()){
					if(!politicsMap.containsValue(lpolitics)){
						list.get(i).set(11, "");
						rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_politics")+"</span>"+LangHelper.getMessage("auto_1469")+";&nbsp;&nbsp;";
					}
				}
				if(lnation != null && !lnation.isEmpty()){
					if(!nationMap.containsValue(lnation)){
						list.get(i).set(12, "");
						rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_nation")+"</span>"+LangHelper.getMessage("auto_1469")+";&nbsp;&nbsp;";
					}
				}
				if(lcertificate != null && !lcertificate.isEmpty()){
					if(!certificateTypeMap.containsValue(lcertificate)){
						list.get(i).set(13, "");
						rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_CertificateType")+"</span>"+LangHelper.getMessage("auto_1469")+";&nbsp;&nbsp;";
					}
				}
				if(ltalentName != null && !ltalentName.isEmpty()){
					String tNameArray[]=ltalentName.split("##");
					boolean talentHasError=false;
					for(String str: tNameArray){
						if(!talentMap.containsValue(str)){
							talentHasError=true;
							rowWarnMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1470")+""+str+"</span>"+LangHelper.getMessage("auto_1471")+";&nbsp;&nbsp;";
						}				
					}
					if(talentHasError){
						list.get(i).set(15, "");
					}		
				}
				lphone=list.get(i).size() >17?list.get(i).get(17).toString().trim():"";  // 手机号码，非必填

				if (StringUtils.isNotBlank(lphone)) {
					
					//手机号已存在，但编码不相同，提示手机号已注册
					if(phoneMap.values().contains(lphone) ) {
						
						String exsitKey = (String) CommonHelper.getMapFirstKeyByValue(phoneMap, lphone);
						if(exsitKey.isEmpty() || !exsitKey.equals(lcode)) {//已有新增的数据，或者手机号对应的编码不相等
							rowErrorMsg += LangHelper.getMessage("auto_1451") + (i + 3) + LangHelper.getMessage("auto_1452") + ":<span style='color:#FF0000;font-weight:bold;'>" + LangHelper.getMessage("x_0107") + "</span>;&nbsp;&nbsp;";
						}
						
					}else {//不包含的场景，则新增数据到phoneMap
						phoneMap.put(lcode, lphone);
					}
				
				}
				
				if(lcalcDateConstraints != null && !lcalcDateConstraints.isEmpty()) {
					if(!lcalcDateConstraints.equals(LangHelper.getMessage("x_0004")) && !lcalcDateConstraints.equals(LangHelper.getMessage("x_0005"))) {
						list.get(i).set(20, "");
						rowWarnMsg += "" + LangHelper.getMessage("auto_1451") + "" + (i+3) + "" + LangHelper.getMessage("auto_1452") + ",<span style='color:#FF0000;font-weight:bold;'>" + LangHelper.getMessage("x_0003") + "</span>" + LangHelper.getMessage("x_0006") + ";&nbsp;&nbsp;";
					}
				}
				
                if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
                	errorMsg+="<p>"+rowErrorMsg+"</p>";
                }
                if(!rowWarnMsg.equals("")){//行信息警告信息
                	warnMsg+="<p>"+rowWarnMsg+"</p>";
                }
			}
			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}

			boolean isChangeCache=false;//标识是否该重构权限缓存（1：添加用户2：编辑用户更改部门时需要重构权限缓存，3：编辑用户将离职改为在职）
			//List<String> dismissionList=new ArrayList<>();//记录离职人员的id集合
			List<ESEmployee> esEmployeeList_add = new ArrayList<>();
			List<ESEmployee> esEmployeeList_update = new ArrayList<>();
			for(int i = 0; i< list.size();i++) {	
				
				if(list.get(i).size() == 1 && !list.get(i).get(0).toString().isEmpty()){//解决下拉框引起的读取无效数据行问题
					continue;
				}
				
				boolean isAdd=true;//标识是添加还是更新
 				
				boolean isStateChange=false;//人员在职状态是否改变

				if(list.get(i).size() <21){//可能获取的值不满足21列，需要填充数据
					for(int j=list.get(i).size();j<21;j++){
						list.get(i).add("");
					}
				}
				
				//获取每行数据
				String lcode=list.get(i).get(0).toString();//编号
				String lname=list.get(i).get(1).toString();//姓名
				String luserName=list.get(i).get(2).toString();//登录账号
				String lpwd=list.get(i).get(3).toString();//登录密码	       		
				String lsex=list.get(i).get(4).toString();//性别
				String lbirthDate=list.get(i).get(5).toString();//出生年月
				String ldep=list.get(i).get(6).toString();//部门
				String lposition=list.get(i).get(7).toString();//职位		        		
				String lnsate=list.get(i).get(8).toString();//员工状态
				String leave=list.get(i).get(9).toString();//职级
				String lenterwork=list.get(i).get(10).toString();//工作时间
				String lpoliticalStatus=list.get(i).get(11).toString();//政治面貌
				String lnation=list.get(i).get(12).toString();//民族
				String lcertificateType=list.get(i).get(13).toString();//证件类型
				String lcertificateNum=list.get(i).get(14).toString();//证件号
				String ltalentName=list.get(i).get(15).toString();//人才库
				String lofficePhone=list.get(i).get(16).toString();//办公电话
				String lphone=list.get(i).get(17).toString();//手机号码
				String lemail=list.get(i).get(18).toString();//邮件
				String lhomeaddress=list.get(i).get(19).toString();//家庭住址
				String lcalcDateConstraints = list.get(i).get(20).toString();    // 培训内容可见范围
			
				Employee oEmployee = null;
				Department oDepartment =(Department)departmentsMap.get(ldep.split(":")[0].trim());					
				Quarters oquateers =(Quarters)quartersMap.get(lposition.split(":")[0].trim());

				
				if( emplyoeesMap.get(lcode.trim()) == null){//集合中存储的值为空，则部分操作为添加操作
					isAdd=true;
				}else{
					isAdd=false;
				}
				Quarters old= null;
				JSONObject param = new JSONObject();
				boolean isChangeDep = false;//标识部门是否更新
			    
				if (isAdd) {
					oEmployee = new Employee();
					oEmployee.setId(UUID.randomUUID().toString());//这里需要手动添加id
					oEmployee.setDepartment(oDepartment);
					isChangeCache=true;//添加用户
					isStateChange=true;
				} else {
					oEmployee =(Employee) emplyoeesMap.get(lcode.trim());
					if (oEmployee.getDepartment().getId() != oDepartment.getId()) {//更新了部门
						
						CommonHelper.getDepartChangeInfo(param, oEmployee.getDepartment().getPath().split("--"), oDepartment.getPath().split("--"));
						oEmployee.getDepartment().getEmployeeAllList().remove(oEmployee);
						departmentDao.update(oEmployee.getDepartment());
						oEmployee.setDepartment(null);
						oEmployee.setDepartment(oDepartment);
						//oEmployee.getDepartment().employeeList.add(oEmployee);
						oEmployee.getDepartment().getEmployeeAllList().add(oEmployee);
						isChangeCache=true;//更新部门
						isChangeDep = true;
						
//						this.getMediator().updateDepart(dao.getSession(),oEmployee.getDepartment().getId());//更新部门
					}
					if(oEmployee.getnState().equals(EmployeeState.LEAVE) && (lnsate).equals(LangHelper.getMessage("1000_incumbency"))){
						isChangeCache=true;//用户状态由离职改为在职
					}
				}
				oEmployee.setCode(lcode.trim());	        		

				boolean blnsate=lnsate.equals(LangHelper.getMessage("1000_incumbency"));
				if(blnsate && !oEmployee.getnState().equals(EmployeeState.WORK) ||
						!blnsate && !oEmployee.getnState().equals(EmployeeState.LEAVE)  ){//人员职位状态改变
					isStateChange=true; 
				}
				
				oEmployee.setnState((lnsate).equals(LangHelper.getMessage("1000_incumbency").trim())?EmployeeState.WORK:EmployeeState.LEAVE);

			/*	oEmployee.setQuarters(dao.findById(lposition.trim(), Quarters.class));*/
				
				
				old= oEmployee.getQuarters(); 
			 	
				
				
				oEmployee.setQuarters(oquateers);		
				
				boolean isChangeQuarters = false;//标识职位是否更新
				if(old != null)
				{
					if(!oEmployee.getQuarters().getId().equals(old.getId()))
					{
						old.getEmployeeMapAll().remove(oEmployee);
						oEmployee.getQuarters().getEmployeeMapAll().add(oEmployee);
						isChangeQuarters = true;
						//更新职位
//						this.getMediator().updateQuarters(dao.getSession(),old.getId());
//						this.getMediator().updateQuarters(dao.getSession(),oEmployee.getQuarters().getId());

					}
				}
				else
				{
					oEmployee.getQuarters().getEmployeeMapAll().add(oEmployee);
//					this.getMediator().updateQuarters(dao.getSession(),oEmployee.getQuarters().getId());

				}
				
				if(lcalcDateConstraints != null && !lcalcDateConstraints.isEmpty()) {
					oEmployee.setCalcDateConstraints((lcalcDateConstraints).equals(LangHelper.getMessage("x_0004").trim()) ? true : false);
				} else {
					oEmployee.setCalcDateConstraints(false);
				}
				 
				if(!lsex.equals("")){
					oEmployee.setnSex((lsex).equals(LangHelper.getMessage("1000_man"))?EmployeeSex.MAN:EmployeeSex.WOMAN);
				}
				
				if(!lbirthDate.equals("")){
//					Date date=new SimpleDateFormat("yyyy-M").parse( lbirthDate.trim());
//					oEmployee.setBirthDate(new java.sql.Date(date.getTime()));
					
					oEmployee.setSmBirthDate(lbirthDate.trim());
				}

				if(!lenterwork.equals("")){
					Date date2=new SimpleDateFormat("yyyy-M-d").parse( lenterwork.trim());
					oEmployee.setEnterWorkDate(new java.sql.Date(date2.getTime()));
				}
				
				if(!lpoliticalStatus.equals("")){
					oEmployee.setPoliticalStatusDicItem(dataDicItemMap.get((String) CommonHelper.getMapFirstKeyByValue(politicsMap,lpoliticalStatus.trim())));
				}
				if(!lnation.equals("")){
					oEmployee.setNationDicItem(dataDicItemMap.get((String) CommonHelper.getMapFirstKeyByValue(nationMap, lnation.trim())));
				}
				if(!lcertificateType.equals("")){
					oEmployee.setCertificateTypeDicItem(dataDicItemMap.get((String) CommonHelper.getMapFirstKeyByValue(certificateTypeMap, lcertificateType.trim())));
				}
				if(!lcertificateNum.equals("")){
					oEmployee.setCertificateNumber( lcertificateNum.trim());
				}
				if(!lofficePhone.equals("")){
					oEmployee.setOfficePhone( lofficePhone.trim());
				}if(!leave.equals("")){
					oEmployee.setQuartersLeave( leave.trim());
				}
				if(!lphone.equals("")){
					oEmployee.setPhone(lphone.trim());
				}
				if(!lemail.equals("")){
					oEmployee.setEmail( lemail.trim());
				}
				if(!lhomeaddress.equals("")){
					oEmployee.setHomeaddress(lhomeaddress.trim());
				}

				oEmployee.setName(lname.trim());
				if(isAdd || !(lpwd.trim().toString().equals(Employee_enum._Default_8bit_PWD.toString()))){//添加用户或更改密码时，需要重新设置密码
					oEmployee.setPassword(lpwd.trim());
				}
				oEmployee.setUserName(luserName.trim());
				if(!ltalentName.equals("")){
					if(oEmployee.getTalentList().size()>0){
						oEmployee.setTalentList(new ArrayList<CommTree>());
					}
					String tNameArray[]=ltalentName.split("##");
					for(String str: tNameArray){
						CommTree talent= dao.findById(CommonHelper.getMapFirstKeyByValue(talentMap, str).toString(), CommTree.class);
						if(!oEmployee.getTalentList().contains(talent)){
							oEmployee.getTalentList().add(talent);
						}
					}		
				}
				
				JSONObject eventJSON = new JSONObject();
				eventJSON.put("id", oEmployee.getId());
				eventJSON.put("name", oEmployee.getName());
				eventJSON.put("code", oEmployee.getCode());
				if (isAdd) {				 
					oDepartment.getEmployeeAllList().add(oEmployee);
					employeeDao.save(oEmployee);
					
					eventJSON.put("type", "addEmployee"); 
					 
					
					//关联人员与EmployeePendingSet类
					EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();
					newEmpPendingSet.setEmployee(oEmployee);
					dao.save(newEmpPendingSet);
				} else {			
				 
					eventJSON.put("type", "updateEmployee");
					eventJSON.put("isChangeQuarters", isChangeQuarters);
					eventJSON.put("isChangeDep", isChangeDep); 
					employeeDao.update(oEmployee);						
				}
				this.getMediator().sendEvent(employeeDao.getSession(), eventJSON);
				
				if(!(oEmployee.getnState().equals(EmployeeState.WORK))){//用户状态为离职，则设置对应的用户权限为空
					/*dismissionList.add(oEmployee.getId());*/
					isChangeCache=true;//存在离职状态需要更新缓存
				}
				
				if(isStateChange){//人员职位状态发生
//					this.getMediator().updateEmployeeNsate(dao.getSession(),oEmployee.getId());
				}
				
				//履历变动--新增成员时也要添加
				if( isAdd || isChangeQuarters || isChangeDep) {
					Antecedents ants=new Antecedents();
					ants.setDepart(oDepartment);
					ants.setEmployee(oEmployee);
					if(oEmployee.getAntecedents()!=null&&oEmployee.getAntecedents().size()>0) {
						
						List<Antecedents> antes=oEmployee.getAntecedents().stream().sorted(Comparator.comparing(Antecedents::getTime).reversed()).collect(Collectors.toList());
						ants.setPastAnte(antes.get(0));
						
					}
					ants.setQuarters(oEmployee.getQuarters());
					ants.setTime(new Timestamp(System.currentTimeMillis()));
					dao.save(ants);
				}

				ESEmployee esEmployee = new ESEmployee();
				esEmployee.setId(oEmployee.getId());
				esEmployee.setCode(oEmployee.getCode() != null ? oEmployee.getCode() : "");
				esEmployee.setUsername(oEmployee.getName());
				esEmployee.setSex(oEmployee.getnSex().getValue() == 1 ? LangHelper.getMessage("1000_man") : LangHelper.getMessage("1000_woman"));
				esEmployee.setDepartment(oEmployee.getDepartment() != null ? oEmployee.getDepartment().getName() : "");
				esEmployee.setQuarters(oEmployee.getQuarters() != null ? oEmployee.getQuarters().getName() : "");
				esEmployee.setPhone(oEmployee.getPhone() != null ? oEmployee.getPhone() : "");
				esEmployee.setEmail(oEmployee.getEmail() != null ? oEmployee.getEmail() : "");
				if (isAdd) {
					esEmployeeList_add.add(esEmployee);
				} else {
					esEmployeeList_update.add(esEmployee);
				}

			}
			try {
				// 批量插入
				if (!esEmployeeList_add.isEmpty()) {
					BulkRequest bulkRequest = new BulkRequest();
					for (ESEmployee esEmployee : esEmployeeList_add) {
						IndexRequest indexRequest = new IndexRequest("employee_index", "_doc");
						indexRequest.source(JSON.toJSONString(esEmployee), XContentType.JSON);
						bulkRequest.add(indexRequest);
					}
					if (bulkRequest.numberOfActions() > 0) {
						BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
						System.out.println("bulkResponse for insert employee = " + bulkResponse);
					}
				}
				// 批量更新
				if (!esEmployeeList_update.isEmpty()) {
					BulkRequest bulkRequest = new BulkRequest();
					for (ESEmployee esEmployee : esEmployeeList_update) {
						SearchRequest searchRequest = new SearchRequest("employee_index");
						SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
						QueryBuilder queryBuilder = QueryBuilders.termQuery("id.keyword", esEmployee.getId());
						sourceBuilder.query(queryBuilder);
						searchRequest.source(sourceBuilder);
						SearchResponse searchResponse = restHighLevelClient.search(searchRequest);
						for (SearchHit hit : searchResponse.getHits().getHits()) {
							String documentId = hit.getId();
							UpdateRequest updateRequest = new UpdateRequest("employeeRequest", "_doc", documentId);
							updateRequest.doc(JSON.toJSONString(esEmployee), XContentType.JSON);
							bulkRequest.add(updateRequest);
						}
					}
					if (bulkRequest.numberOfActions() > 0) {
						BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest);
						//System.out.println("bulkResponse for update employee = " + bulkResponse);
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			//循环结束后统一更新缓存
			if(isChangeCache){//重构权限缓存
				mediator.reBuildAllAuthorityCache();//重新构造缓存	
			}
			/*for(String userId: dismissionList){
				mediator.setAuthorityCacheEmptyByKey(userId);
			}*/
			
			this.getMediator().updateAllReports(dao.getSession());
			
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}
         if(warnMsg.isEmpty()){
     		return OperResult.CreateResult(OperResult.Success, LangHelper.getMessage("auto_1474"));
         }else{
     		return OperResult.CreateResult(OperResult.Success, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("z_0102")+"</span></p>"+warnMsg);
         }
	}
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public boolean pendingItemisReInit(String strTableID) {
		// TODO Auto-generated method stub

		Employee employee = employeeDao.findById(GlobalInfo.getUserInfo()); 
		  if(employee.getPendingSet(dao,null).containsKey(strTableID))
		  {
 			  PendingTableItem oItem =employee.getPendingSet(dao,null).get(strTableID);
			  return oItem.getTableNeedType() == TableOperType.REINIT ;
		  }
		
		  return false;
		
	}
	//导出人员档案数据到文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportEmployeesDataFile(HttpServletRequest request) throws IOException {		
		//1:读取数据库中的数据库
		//List<Employee> oEmployeetList =dao.findByHQL("from Employee ",Employee.class);
		
		List<Employee> oEmployeetList =new ArrayList<Employee>();
		queryEmployeeInner(oEmployeetList,request);
		
		
		//查询民族、证件类型、政治面貌Map
		Map  nationMap =new HashMap();//记录用户的code和String
		Map  certificateTypeMap =new HashMap();//记录用户的code和String
		Map  politicsMap =new HashMap();//记录用户的code和String

		DataDictionaryClass nationClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrNationID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	nationList=new ArrayList<DataDictionaryItem>(); 
		nationClass.getAllChild(nationList);
		for(DataDictionaryItem item : nationList){
			nationMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}
		
		DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
		certificateClass.getAllChild(cList);
		for(DataDictionaryItem item : cList){
			certificateTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}
		
		DataDictionaryClass politicsClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgPeolplemgrPoliticsID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	pList=new ArrayList<DataDictionaryItem>(); 
		politicsClass.getAllChild(pList);
		for(DataDictionaryItem item : pList){
			politicsMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
		}
		
		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for(Employee emp: oEmployeetList){
			if(emp.getDepartment() == null){//管理员账号，不可导出
				continue;
			}
			List<Object> li = new ArrayList<Object>();
			//设置每行数据
			//编号
			if(emp.getCode() == null){
				return null;
			}
			li.add(emp.getCode());		
			//姓名
			if(emp.getName() == null){
				return null;
			}
			li.add(emp.getName());			
			//登录账号
			if(emp.getUserName() == null){
				return null;
			}
			li.add(emp.getUserName());			
			//登录密码	       	
			if(emp.getPassword() == null){
				return null;
			}
			//li.add(emp.getPassword());
			li.add(Employee_enum._Default_8bit_PWD.toString());
			//性别
			if(emp.getnSex() == null){
				li.add("");
			}else{
			    li.add(emp.getnSex().equals(EmployeeSex.MAN)? LangHelper.getMessage("1000_man"): LangHelper.getMessage("1000_woman"));		
			}
			//出生年月
			if(emp.getSmBirthDate() == null){
				li.add("");
			}else{
			    li.add(new SimpleDateFormat("yyyy-M").format(emp.getSmBirthDate()));		
			}
			//部门
			if(emp.getDepartment() == null){
				return null;
			}
			li.add(emp.getDepartment().getCode()+":"+emp.getDepartment().getName());		
			//职位		
			if(emp.getQuarters() == null){
				return null;
			}
			li.add(emp.getQuarters().getCode()+":"+emp.getQuarters().getName());	
			//员工状态
			if(emp.getnState() == null){
				return null;
			} 
		    li.add(emp.getnState().equals(EmployeeState.WORK)? LangHelper.getMessage("1000_incumbency"): LangHelper.getMessage("1000_dimission"));					 
		  //职级
		    if(emp.getQuartersLeave() == null){
		    	 
			    li.add("" );		
		    }
		    else
		    {
		    	li.add(emp.getQuartersLeave() );		
		    }
		    //工作时间
		    if(emp.getEnterWorkDate() == null){
		    	li.add("");
			}else{
			    li.add(new SimpleDateFormat("yyyy-M-d").format(emp.getEnterWorkDate()));		
			}
			//政治面貌
		    if(emp.getPoliticalStatusDicItem() == null){
		    	li.add("");
			}else{
			    li.add(politicsMap.containsKey(emp.getPoliticalStatusDicItem().getId()) ? politicsMap.get(emp.getPoliticalStatusDicItem().getId()) : "");		
			}
			//民族
		    if(emp.getNationDicItem() == null){
		    	li.add("");
			}else{
			    li.add(nationMap.containsKey(emp.getNationDicItem().getId()) ? nationMap.get(emp.getNationDicItem().getId()) : "");		
			}
			//证件类型
		    if(emp.getCertificateTypeDicItem() == null){
		    	li.add("");
			}else{
			    li.add(certificateTypeMap.containsKey(emp.getCertificateTypeDicItem().getId()) ? certificateTypeMap.get(emp.getCertificateTypeDicItem().getId()) : "");		
			}
			//证件号
		    if(emp.getCertificateNumber() == null){
		    	li.add("");
			}else{
			    li.add(emp.getCertificateNumber());		
			}
		  //人才库
		    if(emp.getTalentList().size() == 0){
		    	li.add("");
			}else{
			    String talentName="";
			    for(CommTree talent: emp.getTalentList()){
			    	if(talentName.equals("")){
			    		talentName =talent.getName();
			    	}else{
			    		talentName +="##"+talent.getName();
			    	}
			    }
			    li.add(talentName);		
			}
			//办公电话
		    if(emp.getOfficePhone() == null){
		    	li.add("");
			}else{
			    li.add(emp.getOfficePhone());		
			}
			//手机号码
			if(emp.getPhone() == null){
				li.add("");
			}else{
			    li.add(emp.getPhone());		
			}
			//邮件
			if(emp.getEmail() == null){
				li.add("");
			}else{
			    li.add(emp.getEmail());		
			}
			//家庭住址
			if(emp.getHomeaddress() == null){
				li.add("");
			}else{
			    li.add(emp.getHomeaddress());		
			}
			// 配置培训内容可见范围
			if(emp.getCalcDateConstraints() == null) {
				li.add("");
			} else {
				li.add(emp.getCalcDateConstraints() ? LangHelper.getMessage("x_0004") : LangHelper.getMessage("x_0005"));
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
		String fileName="user_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
	//下载部门导入模板
	public ResponseEntity<byte[]> downloadDepModule(HttpServletRequest request) throws IOException{		
		ServletContext servletContext = request.getServletContext();
		String fileName="department_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
		File file = new File(realPath);
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		headers.setContentDispositionFormData("attachment", fileName);    
		return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
	}
	
	//导入部门数据文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importDepartmentsDataFile(MultipartFile fromFile, HttpServletRequest request) {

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
			
			//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证，检测上级部门编号是否有效（数据库中没有，检查表格中是否存在）。错误信息提示行列位置和错误的值
			Map<String,Department>  departmentsMap =new HashMap<String,Department>();//记录用户的code和Department对象			
			List<Department> oDepartmentList = dao.findByHQL("from Department as D where D.class=Department ",Department.class);
			for(Department dep : oDepartmentList){
				departmentsMap.put(dep.getCode(), dep);
			}
		
			Map checkedDepCodeMap=new HashMap();//记录检测的部门编号
			String errorMsg="";//记录错误信息
			String rowErrorMsg="";//记录每行的错误信息提示
			for(int i = 0; i< list.size();i++) {		
				rowErrorMsg="";
				//获取每行数据
				String lcode="";//部门编号
				String lname="";//部门名称
				String lparentCode="";//上级部门编号
				try{
					
					lcode=list.get(i).size() >0 ? list.get(i).get(0).toString().trim() : "";
					lname=list.get(i).size() >1 ? list.get(i).get(1).toString().trim() : "";
					//判断必填项是否有效，若无效则退出流程
					if(lname == null || lname.equals("")){
						rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
					}
				}catch(Exception e){
					e.printStackTrace();
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
					errorMsg+="<p>"+rowErrorMsg+"</p>";
					continue;
				}

				if(lcode == null || lcode.equals("")){
					//rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1460")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
					int count =  departmentsMap.size();
					while(true)
					{
						Map<String,String> map=new HashMap<String,String> ();
						map.put("no",String.valueOf(count));
						lcode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.DepartmentCode,map,dao,dao.getSession());

						if(!departmentsMap.containsKey(lcode))
						{
							break;
						}
						count++;
						
					}
					list.get(i).set(0, lcode);
				
				}
				if(lname == null || lname.equals("")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("3000_39")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
				}
				
				if(lname != null && !lname.isEmpty() && CommonHelper.containllegalCharacters(lname)){//判断部门名称是否包含特殊字符
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("2001_10")+"</span>"+LangHelper.getMessage("z_0011")+";&nbsp;&nbsp;";
				}
				
				lparentCode=list.get(i).size() >2 ? list.get(i).get(2).toString().trim() :"";
				//判断上级部门编号是否存在
				if(lparentCode != null && !lparentCode.toString().isEmpty()){
					if(!checkedDepCodeMap.containsKey(lparentCode.trim()) && !departmentsMap.containsKey(lparentCode.trim())){//在存储的表中和前面的行中都没有该上级部门编号的存在
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1475")+"</span>;&nbsp;&nbsp;";
					}
					if(lcode != null && !lcode.equals("") && lparentCode.equals(lcode)){
						rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1476")+"</span>;&nbsp;&nbsp;";
					}
				}
				if(lcode != null && !lcode.equals("")){//将当前部门的编号添加到Map					
					checkedDepCodeMap.put(lcode.trim(), "checkedDepCodeMap");		
				}			
				
                if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
                	errorMsg+="<p>"+rowErrorMsg+"</p>";
                }
			}
			if(!errorMsg.equals("")){
				return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
			}
			Department rootDep= departmentDao.findByHQL("from Department as D where D.parent is null").get(0);//根节点
			for(int i = 0; i< list.size();i++) {		

				//获取每行数据
				String lcode=list.get(i).get(0).toString().trim();//部门编号
				String lname=list.get(i).get(1).toString().trim();//部门名称
				String lparentCode=list.get(i).size() >2 ? list.get(i).get(2).toString().trim() :"";//部门名称

				boolean isAdd=true;//用于标识该部门是否添加到数据库还是在数据库中更新

				Department oDepartment =departmentsMap.get(lcode);				
			/*	List<Department> elist=departmentDao.findByHQL("from Department as E where  E.class=Department and  E.code=\'"+lcode+"\'");*/
				
				if(oDepartment != null) {//编码已存在
					isAdd=false;
				}else{//部门不存在
					oDepartment=new Department();
					oDepartment.setCode(lcode);
				}
				oDepartment.setName(lname);
				Department parentDepartment =null;			
				if(lparentCode.isEmpty()){//添加到根节点下
					parentDepartment=rootDep;
				}else{
					parentDepartment=departmentsMap.get(lparentCode);//departmentDao.findByHQL("from Department as E where  E.class=Department and E.code=\'"+lparentCode+"\'").get(0);
				}
				if(isAdd){//新加的部门
					oDepartment.setParent(parentDepartment);
					departmentDao.save(oDepartment);
					parentDepartment.getChildrenList().add(oDepartment);
					departmentDao.update(parentDepartment);
				}else{//部门已存在
					Department parentDepBF =oDepartment.getParent();	
					if(parentDepBF == null){//部门为根节点
						if(!lparentCode.isEmpty()){//设置了根节点的上级编号
							return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1477")+"");
						}else{//只修改根节点的名称
							departmentDao.update(oDepartment);
						}
					}else{//非根节点
						if(parentDepBF.getId() == parentDepartment.getId()){//上级节点为同一个
							departmentDao.update(oDepartment);
						}else{
							parentDepBF.getChildrenList().remove(oDepartment);
							departmentDao.update(parentDepBF);
							oDepartment.setParent(null);
							oDepartment.setParent(parentDepartment);
							departmentDao.update(oDepartment);
							parentDepartment.getChildrenList().add(oDepartment);
							departmentDao.update(parentDepartment);
						}
					}
				}			
			}
			//循环结束后统一更新缓存
		//	mediator.reBuildAllAuthorityCache();//重新构造缓存			
		} catch (Exception e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
		}
		return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
	}
	//导出部门数据到文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportDepartmentsDataFile(HttpServletRequest request) throws IOException{
		// 1:获取选中节点及子部门
		String depId = request.getParameter("id");
		Department department = null;
		if(StringUtils.isBlank(depId)){
			String 	hqlStr="from Department as D where D.class=Department and D.parent is null and (D.deleted = 0 or D.deleted is null)";
			department = dao.findByHQL(hqlStr, Department.class).get(0);
		}else{
			 department = departmentDao.findById(depId);
		}
		List<Department> departmentList = new ArrayList<>();
		department.getAllChildrenList(departmentList);
		departmentList.stream().filter(dep -> !dep.getDeleted()).collect(Collectors.toList());
		departmentList.sort(Comparator.comparing(Department::getCode));

		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for (Department dep: departmentList) {
			if (dep == null) {
				continue;
			}
			List<Object> li = new ArrayList<Object>();
			//设置每行数据		
			//部门编号
			li.add(dep.getCode());
			//部门名称
			li.add(dep.getName());
			//上级部门编号
			li.add(dep.getParent() != null ? (dep.getParent().getCode()): "");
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
		String fileName="department_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
	
	@Override
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public  List<Object> initDictionary(){
		
		List<Object > resultList=new ArrayList<Object>();

		//人事档案
		DataDictionaryClass dictionaryClass=new DataDictionaryClass();
		dictionaryClass.setId(EmployeePeopleMsgDic_enum.OrgPeolplemgrID.toString());
		dictionaryClass.setName("1000_Peolplemgr");

		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//民族
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.OrgPeolplemgrNationID.toString());
			dictionaryNationClass.setName("1000_nation");
			this.mediator.addConfigItem(dictionaryNationClass, "nation");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryNationClass);
		}

		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//政治面貌
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgPeolplemgrPoliticsID.toString());
			dictionaryPoliticsClass.setName("1000_politics");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "politics");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}		 

		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//专业类型
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgProfessionalTypeID.toString());
			dictionaryPoliticsClass.setName("1000_professionalType");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "professionalType");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}	
		
		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//学历类型
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgEducationTypeID.toString());
			dictionaryPoliticsClass.setName("1000_EducationType");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "education");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}	
		
		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//学位类型
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgDegreeTypeID.toString());
			dictionaryPoliticsClass.setName("1000_DegreeType");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "degree");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}	
		
		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//获奖级次
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgHonorLevelID.toString());
			dictionaryPoliticsClass.setName("1000_HonorLevel");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "honorLevel");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}	
		

		{
			DataDictionaryClass dictionaryPoliticsClass=new DataDictionaryClass();//证件类型
			dictionaryPoliticsClass.setId(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString());
			dictionaryPoliticsClass.setName("1000_CertificateType");
			this.mediator.addConfigItem(dictionaryPoliticsClass, "certificateType");//添加配置文件中的子数据到父类节点中
			dictionaryPoliticsClass.setoParentClass(dictionaryClass);//设置父节点
			dictionaryClass.getChildClassSet().add(dictionaryPoliticsClass);
		}
		
		dictionaryClass.setoParentClass(dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class));//添加到根节点下
		
		//职称信息
		DataDictionaryClass empTitleClass=new DataDictionaryClass();
		empTitleClass.setId(EmployeePeopleMsgDic_enum.empTitleTypeID.toString());
		empTitleClass.setName("z_0544");

		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//工程技术人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleEngineerTypeID.toString());
			dictionaryNationClass.setName("titleName_1");
			this.mediator.addConfigItem(dictionaryNationClass, "titleEngineerTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//统计专业人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleStatisticsTypeID.toString());
			dictionaryNationClass.setName("titleName_2");
			this.mediator.addConfigItem(dictionaryNationClass, "titleStatisticsTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//软考类
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleSoftwareTypeID.toString());
			dictionaryNationClass.setName("titleName_3");
			this.mediator.addConfigItem(dictionaryNationClass, "titleSoftwareTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//档案专业人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleArchivesTypeID.toString());
			dictionaryNationClass.setName("titleName_4");
			this.mediator.addConfigItem(dictionaryNationClass, "titleArchivesTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//研究员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleResearcherTypeID.toString());
			dictionaryNationClass.setName("titleName_5");
			this.mediator.addConfigItem(dictionaryNationClass, "titleResearcherTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//审计专业人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleAuditTypeID.toString());
			dictionaryNationClass.setName("titleName_6");
			this.mediator.addConfigItem(dictionaryNationClass, "titleAuditTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//经济专业人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleEcoTypeID.toString());
			dictionaryNationClass.setName("titleName_7");
			this.mediator.addConfigItem(dictionaryNationClass, "titleEcoTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//会计专业人员
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleAccoutTypeID.toString());
			dictionaryNationClass.setName("titleName_8");
			this.mediator.addConfigItem(dictionaryNationClass, "titleAccoutTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//高等学校教师
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.titleTeacherTypeID.toString());
			dictionaryNationClass.setName("titleName_9");
			this.mediator.addConfigItem(dictionaryNationClass, "titleTeacherTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empTitleClass);//设置父节点
			empTitleClass.getChildClassSet().add(dictionaryNationClass);
		}
		
		empTitleClass.setoParentClass(dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class));//添加到根节点下
		
		
		//职业资格信息
		DataDictionaryClass empCareerClass=new DataDictionaryClass();
		empCareerClass.setId(EmployeePeopleMsgDic_enum.empCareerTypeID.toString());
		empCareerClass.setName("z_0545");

		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//水平评价类
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerLevelTypeID.toString());
			dictionaryNationClass.setName("careerName_1");
			this.mediator.addConfigItem(dictionaryNationClass, "careerLevelTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//准入类
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerAdmissionTypeID.toString());
			dictionaryNationClass.setName("careerName_2");
			this.mediator.addConfigItem(dictionaryNationClass, "careerAdmissionTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//PMP
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerPMPTypeID.toString());
			dictionaryNationClass.setName("careerName_3");
			this.mediator.addConfigItem(dictionaryNationClass, "careerPMPTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//资历证书
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerQualificationTypeID.toString());
			dictionaryNationClass.setName("careerName_4");
			this.mediator.addConfigItem(dictionaryNationClass, "careerQualificationTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//咨询类
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerConsultantTypeID.toString());
			dictionaryNationClass.setName("careerName_5");
			this.mediator.addConfigItem(dictionaryNationClass, "careerConsultantTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//教师类
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerEduTeacherTypeID.toString());
			dictionaryNationClass.setName("careerName_6");
			this.mediator.addConfigItem(dictionaryNationClass, "careerEduTeacherTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		{
			DataDictionaryClass dictionaryNationClass=new DataDictionaryClass();//其他证书
			dictionaryNationClass.setId(EmployeePeopleMsgDic_enum.careerOthersTypeID.toString());
			dictionaryNationClass.setName("careerName_7");
			this.mediator.addConfigItem(dictionaryNationClass, "careerOthersTypeID");//添加配置文件中的子数据到父类节点中
			dictionaryNationClass.setoParentClass(empCareerClass);//设置父节点
			empCareerClass.getChildClassSet().add(dictionaryNationClass);
		}
		empCareerClass.setoParentClass(dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class));//添加到根节点下

		// 人才鉴定证书
		DataDictionaryClass trainingCertClass = new DataDictionaryClass();
		trainingCertClass.setId(EmployeePeopleMsgDic_enum.TrainingCertTypeID.toString());
		trainingCertClass.setName("x_0065");
		this.mediator.addConfigItem(trainingCertClass, "TrainingCertTypeID");    // 添加数据项到父类节点中
		trainingCertClass.setoParentClass(dao.findById(DataDictionaryClass.RootID, DataDictionaryClass.class));    // 添加到根节点下

		resultList.add(dictionaryClass);
		resultList.add(empTitleClass);
		resultList.add(empCareerClass);
		resultList.add(trainingCertClass);

		return resultList;
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadCefFile(HttpServletRequest request, MultipartFile fromFile) {
		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
					
			// 设置文件上传路径
			//String filePath = GlobalInfo.getUploadCefFilePathTEMP(request);//全路径				

			// 获取文件后缀
			String fileSuffix ="";
			if(fileName.lastIndexOf(".") != -1){//没有后缀
				fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			}
			/*if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
				return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1437")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684")+"");
			}	*/		
			// 判断并创建上传用的文件夹
			/*File dirFile = new File(filePath);
			if (!dirFile.exists()) {
				dirFile.mkdirs();
			}*/
			
			
			// 重新设置文件名为 UUID，以确保唯一
			//文件路径
			String uuidFileName=UUID.randomUUID() + fileSuffix;			
			/*dirFile = new File(filePath,uuidFileName);*/
			
			// 设置文件上传路径
			String  filePath ="/"+FileDirectory_Enum.uploadCefFilePathTemp+"/"+uuidFileName;//相对路径
	
			try {
				// 写入文件
				//fromFile.transferTo(dirFile);
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件
				
				//删除上一次上传的文件
				String prevfileID=request.getParameter("prevfileID"); //获取之前的上传的文件，并删除	
				EmployeeCef employeeCef=null;
				if(prevfileID != null &&  !prevfileID.equals("") ){
					employeeCef=dao.findById(prevfileID, EmployeeCef.class);
				}
				boolean isUpdate=false;
				if(employeeCef != null){
					isUpdate=true;
					/*if(isHonorCef){//荣誉证书文件
				 	   employeeCef.deleteStorageFile(request);//删除原来的文件
					}*/
				}else{
					employeeCef=new EmployeeCef();
				}
	
				employeeCef.setCefType(Integer.parseInt(request.getParameter("type")));
				//employeeCef.setFilePath(dirFile.getPath().replace(request.getServletContext().getRealPath("/"), ""));//获取当前文件路径在工程下的相对路径
				employeeCef.setFilePath(filePath);
				employeeCef.setUploadFileName(fileName);
				employeeCef.setUUIDFileName(uuidFileName);
				if(isUpdate){
					dao.update(employeeCef);
				}else{
					dao.save(employeeCef);
				}
				
				
				JSONObject obj=new JSONObject();
				obj.put("fileID", employeeCef.getId());
				obj.put("fileName", employeeCef.getUploadFileName());
				
				return obj;
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1478")+"");
			}
		}
		return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1479")+"");
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> downloadCefFile(HttpServletRequest request) {
		 
		String fileID=request.getParameter("fileID");
		EmployeeCef employeeCef=dao.findById(fileID, EmployeeCef.class);
		if(employeeCef == null){
			 return null; 
		}	
		
		String fileName=employeeCef.getUploadFileName();	
		//String realPath = GlobalInfo.getUploadCefFilePathTEMP(request);//得到文件所在位置
		HttpHeaders headers = new HttpHeaders();    
	/*	File file = new File(realPath,employeeCef.getUUIDFileName());*/
		//File file = new File(request.getServletContext().getRealPath("/"),employeeCef.getFilePath());
		//File file = new File(employeeCef.getFilePath());
		File file=DistributionBaseMgr.download(employeeCef.getFilePath()); 
		
		headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
		try {
		    headers.setContentDispositionFormData("attachment", new String(fileName.getBytes("UTF-8"), "ISO8859-1"));  //解决谷歌浏览器中文件名中文乱码问题
			return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteCefFile(HttpServletRequest request) {//上传的文件放在临时文件，不作单独的删除文件处理	
		/*if(request.getParameter("type") != null && request.getParameter("type").equals("2")){
			String fileID=request.getParameter("fileID"); 
			EmployeeCef employeeCef=dao.findById(fileID, EmployeeCef.class);
			if(employeeCef == null){
				return OperResult.CreateResult(OperResult.Failed);
			}	
			employeeCef.deleteStorageFile(request);//删除存储的文件
			//dao.delete(employeeCef);//直接删除会报错，外键错误
			employeeCef=null; 
		}*/
		return OperResult.CreateResult(OperResult.Success);
	}
	 
	public static String OrganizeWFID ="OrganizeWFID";
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	private void initTableWF()
	{
		List<Object> tableList = new ArrayList<Object>();
		TableBasic applyADITable = new ApplyADITable();

		applyADITable.setPrexname("ADI");
		applyADITable.setShowname(ApplyADITable.tableName);
		applyADITable.setId(ApplyADITable.tableName);

		tableList.add(applyADITable); 			
		this.mediator.initWF(OrganizeWFID, "1000_employeemgr", tableList);
	}
    
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    private void initType() {
    	ArrayList<String> oList = new ArrayList<String>();
    	oList.add(CommTreeRoot_Enum.TalentTreeRoot.name());//人才树根节点

    	for (int i = 0; i < oList.size(); ++i) {
    		if (null == dao.findById(oList.get(i),CommTree.class)) {
    			CommTree oTree =  new CommTree();
    			oTree.setId(oList.get(i));
    			oTree.setName(CommTreeRoot_Enum.TalentTreeRoot.toString());
    			dao.save(oTree);
    		}
    	}
    }
    
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryDegreeList(HttpServletRequest request) {
		
    	int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		String id=request.getParameter("id");
		if(id == null || id.equals("null")){
			return null;
		}
		
		Employee emp = dao.findById(id,Employee.class);
		
		nTotalCount = emp.getDegreeSet().size();		
		List<Degree> degreeList=new ArrayList<>(emp.getDegreeSet());
		degreeList.sort(Comparator.comparing(Degree::getId));//排序
		nTotalCount=degreeList.size();
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < degreeList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			Degree degree =  degreeList.get(i);

			if (degree == null) {
				continue;
			}

			oRow.setValue("id", degree.getId());
			oRow.setValue("adminssionTime", new SimpleDateFormat("yyyy-M-d").format(degree.getAdminssionTime()));
			oRow.setValue("graduationTime", new SimpleDateFormat("yyyy-M-d").format(degree.getGraduationTime()));
			oRow.setValue("school",degree.getGraduationSchool());
			oRow.setValue("professionalType",degree.getProfessionalTypeDicItem() == null ? "":degree.getProfessionalTypeDicItem().getId());
			oRow.setValue("professionalTypeValue",  degree.getProfessionalTypeDicItem() == null ? "": CommonHelper.getDictionItemNameByID(request,dao,degree.getProfessionalTypeDicItem().getId()));
			oRow.setValue("major", degree.getMajor() != null ? degree.getMajor() :"" );
			oRow.setValue("education",degree.getEducationDicItem() == null ? "":degree.getEducationDicItem().getId());
			oRow.setValue("educationValue", degree.getEducationDicItem() == null ? "":  CommonHelper.getDictionItemNameByID(request,dao,degree.getEducationDicItem().getId()));
			oRow.setValue("isHigestEDU",degree.getIsHigestEDU().equals(Boolean_Enum.NULL)? "":(degree.getIsHigestEDU().equals(Boolean_Enum.FALSE)? "0": "1"));			
			oRow.setValue("EDUCNumber", degree.getEducationCNumber() != null ? degree.getEducationCNumber() :"" );
			oRow.setValue("degree", degree.getDegreeDicItem() != null ? degree.getDegreeDicItem().getId() :"");
			oRow.setValue("degreeValue",degree.getDegreeDicItem() != null ?   CommonHelper.getDictionItemNameByID(request,dao,degree.getDegreeDicItem().getId()) :"");
			oRow.setValue("isHighestACA",degree.getIsHighestACA().equals(Boolean_Enum.NULL)? "":(degree.getIsHighestACA().equals(Boolean_Enum.FALSE)? "0": "1"));			
			oRow.setValue("ACACNumber", degree.getAcaCNumber() != null ? degree.getAcaCNumber() :"" );
			oRow.setValue("learningStyle", degree.getLearningStyle() != null ? degree.getLearningStyle() :"" );
			
			EmployeeCef eduFileCef=degree.getEmployeeEDUCef();
			EmployeeCef acaFileCef=degree.getEmployeeACACef();		
			oRow.setValue("EDUFileID",  eduFileCef != null ?  eduFileCef.getId() :"" );
			oRow.setValue("EDUFileName",  eduFileCef != null ?  eduFileCef.getUploadFileName() :"" );
			oRow.setValue("EDUFiled", "");
			
			oRow.setValue("ACAFileID",  acaFileCef != null ?  acaFileCef.getId() :"" );
			oRow.setValue("ACAFileName", acaFileCef != null ? acaFileCef.getUploadFileName() :"" );
			oRow.setValue("ACAFiled", "");	
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
    
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public List<String> getAllEmployeeIDByName(String name) {

    	List<String> oFitlerList = new ArrayList<String>();
    	oFitlerList.add("E.class= Employee ");
		if (name!= null && !name.toString().isEmpty()) {
			oFitlerList.add("E.name like \'%" + name + "%\'");
		}
    	List<Employee> oEmployeeList = employeeDao.findByHQL("from Employee as E " + TableHelper.buildfilter(oFitlerList, true));
        List<String> empIDList=new ArrayList<String>();
        for(Employee e: oEmployeeList){
        	empIDList.add(e.getId());
        }
        if(empIDList.size() == 0){
        	empIDList.add("");
        }
		return empIDList;
	}
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
	public JSONObject queryActiveDegreeList(HttpServletRequest request) {
    	
    	List<Degree> oDegreeList=new ArrayList<Degree>();
		int nTotalCount=queryActiveDegreeListInner(request,oDegreeList);
		DataTable oTable = TableHelper.CreateTable(request);
		
		/*for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < oDegreeList.size(); ++i) {*/
		for (Degree degree :oDegreeList) {
			DataRow oRow = oTable.newRow();

			if (degree == null) {
				continue;
			}

			oRow.setValue("id", degree.getId());
			oRow.setValue("name", degree.getApplyEmployee().getName());
			oRow.setValue("userID", degree.getApplyEmployee().getId());
			oRow.setValue("dep", degree.getApplyEmployee().getDepartment().getName());
			oRow.setValue("adminssionTime", new SimpleDateFormat("yyyy-M-d").format(degree.getAdminssionTime()));
			oRow.setValue("graduationTime", new SimpleDateFormat("yyyy-M-d").format(degree.getGraduationTime()));
			oRow.setValue("school",degree.getGraduationSchool());
			oRow.setValue("professionalType",degree.getProfessionalTypeDicItem() == null ? "":degree.getProfessionalTypeDicItem().getId());
			oRow.setValue("professionalTypeValue",degree.getProfessionalTypeDicItem() == null ? "": CommonHelper.getDictionItemNameByID(request,dao,degree.getProfessionalTypeDicItem().getId()));
			oRow.setValue("major", degree.getMajor() != null ? degree.getMajor() :"" );
			oRow.setValue("education",degree.getEducationDicItem() == null ? "":degree.getEducationDicItem().getId());
			oRow.setValue("educationValue",degree.getEducationDicItem() == null ? "": CommonHelper.getDictionItemNameByID(request,dao,degree.getEducationDicItem().getId()));
			oRow.setValue("isHigestEDU",degree.getIsHigestEDU().equals(Boolean_Enum.NULL)? "":(degree.getIsHigestEDU().equals(Boolean_Enum.FALSE)? "0": "1"));			
			oRow.setValue("EDUCNumber", degree.getEducationCNumber() != null ? degree.getEducationCNumber() :"" );
			oRow.setValue("degree", degree.getDegreeDicItem() != null ? degree.getDegreeDicItem().getId() :"");
			oRow.setValue("degreeValue",degree.getDegreeDicItem() != null ?  CommonHelper.getDictionItemNameByID(request,dao,degree.getDegreeDicItem().getId()) :"");
			oRow.setValue("isHighestACA",degree.getIsHighestACA().equals(Boolean_Enum.NULL)? "":(degree.getIsHighestACA().equals(Boolean_Enum.FALSE)? "0": "1"));			
			oRow.setValue("ACACNumber", degree.getAcaCNumber() != null ? degree.getAcaCNumber() :"" );
			oRow.setValue("learningStyle", degree.getLearningStyle() != null ? degree.getLearningStyle() :"" );
			
			EmployeeCef eduFileCef=degree.getEmployeeEDUCef();
			EmployeeCef acaFileCef=degree.getEmployeeACACef();		
			oRow.setValue("EDUFileID",  eduFileCef != null ?  eduFileCef.getId() :"" );
			oRow.setValue("EDUFileName",  eduFileCef != null ?  eduFileCef.getUploadFileName() :"" );
			oRow.setValue("EDUFiled", "");
			
			oRow.setValue("ACAFileID",  acaFileCef != null ?  acaFileCef.getId() :"" );
			oRow.setValue("ACAFileName", acaFileCef != null ? acaFileCef.getUploadFileName() :"" );
			oRow.setValue("ACAFiled", "");	
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
    
    public Integer queryActiveDegreeListInner(HttpServletRequest request, List<Degree> oDegreeList) {

    	int nTotalCount = 0;

    	int nStartIndex = TableHelper.parseStartIndex(request);
    	int nRowsCount = TableHelper.parseRows(request);

    	List<String> oFitlerList = new ArrayList<String>();

    	//oFitlerList.add("Q.table.state  =\'" +  String.valueOf( TableState.OK.value )+"\' ");//加上Q.table is null 解决导入的学历学位信息 table 为null查询不到的问题

    	if (request.getParameter("empName") != null && !request.getParameter("empName").isEmpty()) {
    		oFitlerList.add("Q.applyEmployee.name like \'%" + request.getParameter("empName") + "%\'");
    	}
    	
 	   if (request.getParameter("depID") != null && !request.getParameter("depID").isEmpty()) {
 			 
		   String[] ids=request.getParameter("depID").split(";");
			
			String strIds = "";
			for(String cid : ids)
			{
				if(cid.isEmpty()) {
					continue;
				}
				if(strIds.isEmpty())
				{
					strIds = "\'" + cid +"\'"; 
				}
				else
				{
					strIds += ",\'" + cid+"\'"; 
				}
			} 
			oFitlerList.add(" Q.applyEmployee.department.id   in (" + strIds + ")"); 
		}
    	

    	if (request.getParameter("startPage") != null && !request.getParameter("startPage").isEmpty()) {
    		oFitlerList.add("Q.adminssionTime >=\'" + request.getParameter("startPage") + "\'  ");
    	}
    	if (request.getParameter("endPage") != null && !request.getParameter("endPage").isEmpty()) {
    		oFitlerList.add("Q.graduationTime <=\'" + request.getParameter("endPage") + "\'  ");
    	}

    	String order = "";
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
    		order = " order by Q.applyEmployee.name " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("adminssionTime")) {
    		order = " order by Q.adminssionTime " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("graduationTime")) {
    		order = " order by Q.graduationTime " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("school")) {
    		order = " order by Q.graduationSchool " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("professionalTypeValue")) {
    		order = " order by Q.professionalType " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("major")) {
    		order = " order by Q.major " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("educationValue")) {
    		order = " order by Q.education " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("isHigestEDU")) {
    		order = " order by Q.isHigestEDU " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("EDUCNumber")) {
    		order = " order by Q.educationCNumber " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("degreeValue")) {
    		order = " order by Q.degree " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("isHighestACA")) {
    		order = " order by Q.isHighestACA " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("ACACNumber")) {
    		order = " order by Q.acaCNumber " + request.getParameter("sord");
    	}
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("learningStyle")) {
    		order = " order by Q.learningStyle " + request.getParameter("sord");
    	}	
    	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("dep")) {
    		order = " order by Q.applyEmployee.department.name " + request.getParameter("sord");
    	}

    	//List<Degree> degreeList = dao.findByHQL("from Degree as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Degree.class, nStartIndex, nRowsCount); 
    	List<Degree> degreeList = dao.findByHQL("from Degree as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Degree.class);
    	for(Degree degree: degreeList){
    		if(degree.getTable() == null || degree.getTable().getState().equals(TableState.OK)){

    			if( nTotalCount >=  nStartIndex && nTotalCount<nStartIndex+nRowsCount){
    	    		oDegreeList.add(degree);
    	    	}
    			nTotalCount++;
    		}	
    	}

    	//nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from Degree  as Q " + TableHelper.buildfilter(oFitlerList, true)).toString());

    	return nTotalCount;
    }

    //导出学历学位数据到文件
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportDegreeDataFile(HttpServletRequest request) throws IOException {
		
		//1:读取数据库中的数据库
		List<String> oFitlerList = new ArrayList<String>();
		/*oFitlerList.add("Q.table.state  =" +  String.valueOf( TableState.OK.value ));
		String order = "";
		order = " order by Q.applyEmployee.name asc";
		List<Degree> oDegreeList = dao.findByHQL("from Degree as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Degree.class);*/
		List<Degree> oDegreeList =new ArrayList<Degree>();
		queryActiveDegreeListInner(request,oDegreeList);

		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for(Degree degree: oDegreeList){
			if(degree == null){
				continue;
			}
			List<Object> li = new ArrayList<Object>();
			//设置每行数据
			li.add(degree.getApplyEmployee().getCode());
			//姓名
			li.add(degree.getApplyEmployee().getName());
			//部门
			li.add(degree.getApplyEmployee().getDepartment().getName());
			//入学日期
			li.add(new SimpleDateFormat("yyyy-M-d").format(degree.getAdminssionTime()));
			//毕业日期
			li.add(new SimpleDateFormat("yyyy-M-d").format(degree.getGraduationTime()));
			//毕业院校
			li.add(degree.getGraduationSchool());
			//专业类型
			li.add(degree.getProfessionalTypeDicItem()== null ? "":CommonHelper.getDictionItemNameByID(request,dao,degree.getProfessionalTypeDicItem().getId()));
			//毕业专业
			li.add(degree.getMajor() != null ? degree.getMajor() :"" );
			//学历
			li.add(degree.getEducationDicItem()== null ? "": CommonHelper.getDictionItemNameByID(request,dao,degree.getEducationDicItem().getId()));
			//是否最高学历
			li.add(degree.getIsHigestEDU().equals(Boolean_Enum.NULL)? "":(degree.getIsHigestEDU().equals(Boolean_Enum.FALSE)? ""+LangHelper.getMessage("auto_677")+"": ""+LangHelper.getMessage("auto_676")+""));		
			//学历证书号
			li.add(degree.getEducationCNumber() != null ? degree.getEducationCNumber() :"" );
			//学位
			li.add(degree.getDegreeDicItem() != null ? CommonHelper.getDictionItemNameByID(request,dao,degree.getDegreeDicItem().getId()) :"");
			//是否最高学位
			li.add(degree.getIsHighestACA().equals(Boolean_Enum.NULL)? "":(degree.getIsHighestACA().equals(Boolean_Enum.FALSE)? ""+LangHelper.getMessage("auto_677")+"": ""+LangHelper.getMessage("auto_676")+""));	
			//学位证书号
			li.add(degree.getAcaCNumber() != null ? degree.getAcaCNumber() :"" );
			//学习方式
			if(degree.getLearningStyle() == null || degree.getLearningStyle().trim().toString().isEmpty()){
				li.add("");
			}else{
				try{
					switch( Integer.parseInt(degree.getLearningStyle().trim().toString()) ){
					case 0: li.add(""+LangHelper.getMessage("auto_1480")+"");break;
					case 1: li.add(""+LangHelper.getMessage("auto_1481")+"");break;
					case 2: li.add(""+LangHelper.getMessage("auto_1482")+"");break;
					case 3: li.add(""+LangHelper.getMessage("auto_1483")+"");break;
					case 4: li.add(""+LangHelper.getMessage("auto_1484")+"");break;
					case 5: li.add(""+LangHelper.getMessage("certificateType_10")+"");break;
					default:li.add("");break;
					}
				}catch(Exception e){
					li.add("");
				}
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
		String fileName="degree_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
	public JSONObject queryHonorByID(HttpServletRequest request) {
		
    	int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		String id=request.getParameter("id");
		Employee emp=employeeDao.findById(id);
		nTotalCount = emp.getHonorSet() != null ?  emp.getHonorSet().size() : 0;		
		List<Honor>  honorList=new ArrayList<Honor>(emp.getHonorSet());
	
		honorList.sort(Comparator.comparing(Honor::getId));//排序
 		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < honorList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			Honor honor =honorList.get(i);
			 
			oRow.setValue("id", honor.getId());
			oRow.setValue("name", honor.getHonerName());
			oRow.setValue("time",  new SimpleDateFormat("yyyy-M-d").format( honor.getHonerTime()));
			oRow.setValue("level", honor.getHonerLevelDicItem()==null ? "": honor.getHonerLevelDicItem().getId());
			oRow.setValue("levelValue",  honor.getHonerLevelDicItem()==null ? "":CommonHelper.getDictionItemNameByID(request, dao, honor.getHonerLevelDicItem().getId()));
			oRow.setValue("issuer", honor.getIssuer());
			oRow.setValue("number",honor.getCefNumber());
			oRow.setValue("year", ( honor.getHonorYear() !=null && !honor.getHonorYear().toString().isEmpty()) ?  new SimpleDateFormat("yyyy").format(honor.getHonorYear()) :  "");
			EmployeeCef cef= honor.getHonorCef();
			oRow.setValue("fileID", (cef !=null) ?  cef.getId() :  "");
			oRow.setValue("fileName", (cef !=null) ?  cef.getUploadFileName() :  "");
			oRow.setValue("filed", (cef !=null) ?  createHtmlElement(cef.getId(),cef.getUploadFileName()) :  "");	
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	private String createHtmlElement(String fileID,String fileName){
		String down = "onclick=downCefFile(this)";
		String op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "' fileID='"+ fileID+ "'  "+ down+ ">"+ fileName + "</a>";
		return op;
	}
	
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
   public JSONObject queryActivHonorList(HttpServletRequest request) {
	
	   DataTable oTable = TableHelper.CreateTable(request);
	   List<Honor> oHonorList =new ArrayList<Honor>();
	   int nTotalCount=queryActivHonorListInner(oHonorList, request);
	   
	   for (int i = 0; i < oHonorList.size() && i < (nTotalCount); i++) {
		   DataRow oRow = oTable.newRow();
		   Honor honor =  oHonorList.get(i);

		   if (honor == null) {
			   continue;
		   }	   
		   oRow.setValue("id", honor.getId());
		   oRow.setValue("name", honor.getOwner().getName());
		   oRow.setValue("userID", honor.getOwner().getId());
		   oRow.setValue("dep", honor.getOwner().getDepartment().getName());
		   oRow.setValue("depID", honor.getOwner().getDepartment().getName());		 
		   oRow.setValue("honorName", honor.getHonerName());
		   oRow.setValue("time",  new SimpleDateFormat("yyyy-M-d").format( honor.getHonerTime()));
		   oRow.setValue("level", honor.getHonerLevelDicItem()==null ? "": honor.getHonerLevelDicItem().getId());
		   oRow.setValue("levelValue", honor.getHonerLevelDicItem()==null ? "": CommonHelper.getDictionItemNameByID(request, dao, honor.getHonerLevelDicItem().getId()));
		   oRow.setValue("issuer", honor.getIssuer());
		   oRow.setValue("number",honor.getCefNumber());
		   oRow.setValue("year", ( honor.getHonorYear() !=null && !honor.getHonorYear().toString().isEmpty()) ?  new SimpleDateFormat("yyyy").format(honor.getHonorYear()) :  "");
		   EmployeeCef cef= honor.getHonorCef();
		   oRow.setValue("fileID", (cef !=null) ?  cef.getId() :  "");
		   oRow.setValue("fileName", (cef !=null) ?  cef.getUploadFileName() :  "");
		   oRow.setValue("filed", (cef !=null) ?  createHtmlElement(cef.getId(),cef.getUploadFileName()) :  "");		

		   oTable.addRow(oRow);
	   }
	   return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
   }
   
   public Integer queryActivHonorListInner(List<Honor> list,HttpServletRequest request) {
	   
	   int nTotalCount = 0;
	   int nRowsCount = TableHelper.parseRows(request);
		int nStartIndex = TableHelper.parseStartIndex(request );
	   
	   List<String> oFitlerList = new ArrayList<String>();

	   
	   if (request.getParameter("honername") != null && !request.getParameter("honername").isEmpty()) {
		   oFitlerList.add("Q.honerName like \'%" + request.getParameter("honername") + "%\'");
	   }
	   if (request.getParameter("empName") != null && !request.getParameter("empName").isEmpty()) {
		   oFitlerList.add("Q.owner.name like \'%" + request.getParameter("empName") + "%\'");
	   }
	   if (request.getParameter("depIDs") != null && !request.getParameter("depIDs").isEmpty()) {
		 
		   String[] ids=request.getParameter("depIDs").split(";");
			
			String strIds = "";
			for(String cid : ids)
			{
				if(cid.isEmpty()) {
					continue;
				}
				if(strIds.isEmpty())
				{
					strIds = "\'" + cid +"\'"; 
				}
				else
				{
					strIds += ",\'" + cid+"\'"; 
				}
			} 
			oFitlerList.add(" Q.owner.department.id   in (" + strIds + ")"); 
		}
	   
	   
	   
	   if (request.getParameter("honorLevel") != null && !request.getParameter("honorLevel").isEmpty()) {
		   oFitlerList.add("Q.honerLevelDicItem.id = '" + request.getParameter("honorLevel") + "' ");
	   }
	   
	   if (request.getParameter("eid") != null && !request.getParameter("eid").isEmpty()) {
		   oFitlerList.add("Q.owner.id = '" + request.getParameter("eid") + "' ");
	   }

	   String order = "";
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
		   order = " order by Q.owner.name " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("dep")) {
		   order = " order by Q.owner.department.name " + request.getParameter("sord");
	   }	   
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("honorName")) {
		   order = " order by Q.honerName " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("time")) {
		   order = " order by Q.honerTime " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("levelValue")) {
		   order = " order by Q.honerLevel " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("issuer")) {
		   order = " order by Q.issuer " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("number")) {
		   order = " order by Q.cefNumber " + request.getParameter("sord");
	   }
	   if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("year")) {
		   order = " order by Q.honorYear " + request.getParameter("sord");
	   }

	   List<Honor> oHonorList = dao.findByHQL("from Honor as Q " + TableHelper.buildfilter(oFitlerList, true) + order ,Honor.class, nStartIndex, nRowsCount);

	   nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from Honor  as Q " + TableHelper.buildfilter(oFitlerList, true)).toString());


	   for (int i = 0;  i < oHonorList.size(); ++i) {
		   Honor honor =  oHonorList.get(i);

		   if (honor == null) {
			   continue;
		   }	 
		   list.add(honor);
	   }
	   return nTotalCount;
   }
   
   @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	
   public ResponseEntity<byte[]> exportHonorDataFile(HttpServletRequest request) throws IOException {
		
		//1:读取数据库中的数据库
	/*	String order = "";
		order = " order by Q.owner.name asc";
		List<Honor> oHonorList = dao.findByHQL("from Honor as Q " + order ,Honor.class);*/
	   List<Honor> oHonorList =new ArrayList<Honor>();
	   int nTotalCount=queryActivHonorListInner(oHonorList,request);

		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for(Honor honor: oHonorList){
			if(honor == null){
				continue;
			}
			List<Object> li = new ArrayList<Object>();
			//设置每行数据		
			li.add(honor.getOwner().getCode());
			//姓名
			li.add(honor.getOwner().getName());
			//部门
			li.add(honor.getOwner().getDepartment().getName());
			//获奖名称
			li.add(honor.getHonerName());
			//获奖时间
			li.add(new SimpleDateFormat("yyyy-M-d").format( honor.getHonerTime()));
			//获奖级次
			if( honor.getHonerLevelDicItem()!= null){
				li.add(CommonHelper.getDictionItemNameByID(request, dao, honor.getHonerLevelDicItem().getId()));
			}else{
				li.add("");
			}
			//颁发单位
			li.add(honor.getIssuer());
			//文号
			li.add(honor.getCefNumber());
			//年度
			li.add(( honor.getHonorYear() !=null && !honor.getHonorYear().toString().isEmpty()) ?  new SimpleDateFormat("yyyy").format(honor.getHonorYear()) :  "");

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
		String fileName="honor_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
   
   
	@Override
	public Object initJobTask() {
		List<JobTaskBase> list = new ArrayList<JobTaskBase>();
		list.add(new ProCefEmailJobTask(dao));
		
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			list.add(new SassSynJobTask(dao));
		}
		
		if(StringUtils.isNotBlank(GlobalInfo.getJJSHOrgRestUrl())) {
			list.add(new JJSHSynOrgTask(dao,restTemplate));
		}
		
		if(StringUtils.isNotBlank(GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl"))) {
			list.add(new YSYBatchSysnUserTask());
			list.add(new YSYSynOrgTask(dao,restTemplate));
		}
		
		return list;
	}
	

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	

public JSONObject movedepot(HttpServletRequest request)  {
	// TODO Auto-generated method stub
	
	 Department oDep = dao.findById( request.getParameter("id"), Department.class);

     if (oDep.getParent() == null)
     {

    		return 	 OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1485")+"" );
     }
     
 
     
     oDep.getParent().getChildrenList().remove(oDep);
     

     Department Parent = dao.findById(request.getParameter("ref"), Department.class);
     if (Parent == null)
     {

    		return 	 OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1486")+"" );
     }
   
     
     if( Integer.valueOf(request.getParameter("position")) >= Parent.getChildrenList().size())
     {
    	 Parent.getChildrenList().add(   oDep);
     }
     else
     {
     Parent.getChildrenList().add( Integer.valueOf(request.getParameter("position")), oDep);
     }
     oDep.setParent( Parent);
     
     
 	return 	 OperResult.CreateResult(OperResult.Success );
}
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	

public JSONObject addworkoutItem(HttpServletRequest request) {
	// TODO Auto-generated method stub
	
	WorkOutItem  oItem = new WorkOutItem();
     Department oParentDep = dao.findById(request.getParameter("parentdepid"),Department.class );

  List<String> idList =  CommonHelper.splitToArry(request.getParameter("quartersID"), ","   );


    
  for(int i=0; i<idList.size(); ++i)
     {
	  
    	 if(oParentDep.getWorkOutItemMap().containsKey((idList.get(i))))
    			 {
    		 
    			return 	 OperResult.CreateResult(OperResult.Failed,  dao.findById(idList.get(i),Quarters.class).getName() +""+LangHelper.getMessage("auto_1441")+"" );
    			 }
    	 
    	 oItem = new WorkOutItem();
    	   oItem.setoQuarters(dao.findById(idList.get(i),Quarters.class));
    	   
           oItem.setNumber(Integer.valueOf(request.getParameter( "number" )));

           oItem.setPrimary(  Boolean.valueOf(request.getParameter( "isPrimary" )));
           
           oItem.setParent(oParentDep);
    	 oParentDep.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
         
     }
     
     
  return 	 OperResult.CreateResult(OperResult.Success );
}
	 

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)	

public JSONObject batchUpdateDepQuarters(HttpServletRequest request) {
	// TODO Auto-generated method stub
	 

    List<String> depidsList =  CommonHelper.splitToArry(request.getParameter("depids"), ","   );
    
    List<String> idList =  CommonHelper.splitToArry(request.getParameter("quartersids"), ","   );


    for(String depid : depidsList)
    {
    	 Department oDep = dao.findById(depid,Department.class );

    	  for(String quartersid : idList)
    	    {
    		  
    		  if(!oDep.getWorkOutItemMap().containsKey(quartersid))
    		  {
    		
    			  WorkOutItem item =  new WorkOutItem();
    			  oDep.getWorkOutItemMap().put(quartersid, item);
    			  item.setParent(oDep);
    			 
    		  }
    		  
    		  WorkOutItem oItem =  oDep.getWorkOutItemMap().get(quartersid);
    		  
    		  oItem.setoQuarters(dao.findById(quartersid,Quarters.class));
       	   
              oItem.setNumber(Integer.valueOf(request.getParameter( "number" )));

              oItem.setPrimary(  Boolean.valueOf(request.getParameter( "isPrimary" )));
              
    	    }
    }
    
    

     
     
  return 	 OperResult.CreateResult(OperResult.Success );
}
	 

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject queryworkitem(HttpServletRequest request) {
	int nTotalCount = 0;
	DataTable oTable = TableHelper.CreateTable(request);
	int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
			* Integer.parseInt(request.getParameter("rows"));
	int nRowsCount = Integer.parseInt(request.getParameter("rows"));
	List<String> oFitlerList = new ArrayList<String>();
	 
	
	  String strDepID = request.getParameter("Filter_DepID");
	
	
	  if (strDepID != null && !strDepID.isEmpty())
      {
          Department oDepartment = dao.findById(strDepID, Department.class);

        List<Department> list = new ArrayList<Department>();
          oDepartment.getAllChildrenList(list);

          String strtemp = "";

          for  (Department iter : list)
          {
              if (strtemp == "")
              {


                  strtemp = String.format(" \'%s\'", iter.getId());

              }
              else
              {
                  strtemp += String.format(",\'%s\'", iter.getId());
              }
          }

          if (strtemp != "")
          {
        	  oFitlerList.add("E.parent.id in (" + strtemp + ")");
          }

      }
	  
	  
	  
	
	String order = "";
	
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("quartersCode")) {
		order = " order by E.oQuarters.code " + request.getParameter("sord");
	}
	 
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("quartersName")) {
		order = " order by E.oQuarters.name " + request.getParameter("sord");
	}
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("number")) {
		order = " order by E.number " + request.getParameter("sord");
	}
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("depname")) {
		order = " order by E.parent.name " + request.getParameter("sord");
	}
	 
	
	List<WorkOutItem> oEmployeeList = dao.findByHQL(
			"from WorkOutItem as E " + TableHelper.buildfilter(oFitlerList, true) + order,  WorkOutItem.class,nStartIndex, nRowsCount);
	nTotalCount = Integer.parseInt(dao
			.findCountByHQL("select count(*) from WorkOutItem  as E " + TableHelper.buildfilter(oFitlerList, true))
			.toString());
	
	
	for (WorkOutItem iter : oEmployeeList) {
		DataRow oRow = oTable.newRow();
		oRow.setValue("id", iter.getId());
		oRow.setValue("quartersCode", iter.getoQuarters().getCode() );
		oRow.setValue("quartersName", iter.getoQuarters().getName() );
		oRow.setValue("number", iter.getNumber());	
		oRow.setValue("quartersID", iter.getoQuarters().getId());
		oRow.setValue("isPrimarytext", iter.isPrimary() ?""+LangHelper.getMessage("auto_676")+"":""+LangHelper.getMessage("auto_677")+"");
		oRow.setValue("isPrimary", iter.isPrimary() ?"1":"0");
		
		oRow.setValue("depname", iter.getParent().getName());
		
		 
		
		oTable.addRow(oRow);
	}
	return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
}
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

public JSONObject delworkoutItem(HttpServletRequest request) {
		JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
		for (int i = 0; i < ids.size(); i++) {
			String id = ids.getString(i);
			WorkOutItem oItem = dao.findById(id, WorkOutItem.class);

			oItem.getParent().getWorkOutItemMap().remove(oItem.getoQuarters().getId());
			oItem.setParent(null);
			dao.delete(oItem);
		}

		return OperResult.CreateResult(OperResult.Success );
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)

public JSONObject editworkoutItem(HttpServletRequest request) {
	// TODO Auto-generated method stub
	
	   WorkOutItem oItem = dao.findById(request.getParameter("id"), WorkOutItem.class);

       
	   oItem.setNumber(Integer.valueOf(request.getParameter( "number" )));

       oItem.setPrimary(  Boolean.valueOf(request.getParameter( "isPrimary" )));
       
       
       return 	 OperResult.CreateResult(OperResult.Success );
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public  JSONObject importDegreeDataFile(MultipartFile fromFile, HttpServletRequest request) {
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

		//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证、员工编号有效性验证、是否最高学历/学位有效性、专业类型、学历、学位、学习方式的数据是否存在于数据字典中。错误信息提示行列位置和错误的值
		Map  emplyoeesMap =new HashMap();//记录用户的code和Emplyoee对象
		List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee ",Employee.class);
		for(Employee emp : oEmployeetList){
			emplyoeesMap.put(emp.getCode(), emp);
		}

		Map  professionTypeMap =new HashMap();//记录专业类型的code和String
		Map  eduTypeMap =new HashMap();//记录学历的code和String
		Map  degreeTypeMap =new HashMap();//记录学位的code和String
		
		Map<String,DataDictionaryItem> dataDicItemMap=new HashMap<String,DataDictionaryItem>();//记录字典项和字典对象的集合
		

		DataDictionaryClass pClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgProfessionalTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	pList=new ArrayList<DataDictionaryItem>(); 
		pClass.getAllChild(pList);
		for(DataDictionaryItem item : pList){
			professionTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
			dataDicItemMap.put(item.getId(), item);
		}

		DataDictionaryClass eClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgEducationTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	eList=new ArrayList<DataDictionaryItem>(); 
		eClass.getAllChild(eList);
		for(DataDictionaryItem item : eList){
			eduTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
			dataDicItemMap.put(item.getId(), item);
		}

		DataDictionaryClass dClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgDegreeTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	dList=new ArrayList<DataDictionaryItem>(); 
		dClass.getAllChild(dList);
		for(DataDictionaryItem item : dList){
			degreeTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
			dataDicItemMap.put(item.getId(), item);
		}
  
		List<String> learningTypeList=new ArrayList<String>();//学习方式集合
		learningTypeList.add(""+LangHelper.getMessage("auto_1480")+"");
		learningTypeList.add(""+LangHelper.getMessage("auto_1481")+"");
		learningTypeList.add(""+LangHelper.getMessage("auto_1482")+"");
		learningTypeList.add(""+LangHelper.getMessage("auto_1483")+"");
		learningTypeList.add(""+LangHelper.getMessage("auto_1484")+"");
		learningTypeList.add(""+LangHelper.getMessage("certificateType_10")+"");
		
		Map  learnTypeMap =new HashMap();//记录学习方式的code和String
		learnTypeMap.put("0",""+LangHelper.getMessage("auto_1480")+"");		
		learnTypeMap.put("1",""+LangHelper.getMessage("auto_1481")+"");	
		learnTypeMap.put("2",""+LangHelper.getMessage("auto_1482")+"");	
		learnTypeMap.put("3",""+LangHelper.getMessage("auto_1483")+"");	
		learnTypeMap.put("4",""+LangHelper.getMessage("auto_1484")+"");	
		learnTypeMap.put("5",""+LangHelper.getMessage("certificateType_10")+"");	
		
		
		String errorMsg="";//记录错误信息
		String rowErrorMsg="";//记录每行的错误信息提示
		for(int i = 0; i< list.size();i++) {		
			rowErrorMsg="";
			//获取每行数据
			String lcode="";//员工编号
			String lenterDate="";//入学日期	       		
			String loutDate="";//毕业日期
			String lschool="";//毕业院校		        		
			String lprefessionType="";//专业类型
			String ldegreeType="";//学历
			String lhighestDegree="";//是否最高学历
			
			String lacaTyle="";//学位
			String lhighestAca="";//是否最高学位
			String llearningTyle="";//学习方式
			
 

			try{
				lcode=list.get(i).get(0).toString();
				lenterDate=list.get(i).get(3).toString();
				loutDate=list.get(i).get(4).toString();
				lschool=list.get(i).get(5).toString();	       		
				lprefessionType=list.get(i).get(6).toString();
				ldegreeType=list.get(i).get(8).toString();	        		
				lhighestDegree=list.get(i).get(9).toString();	


				//判断必填项是否有效，若无效则退出流程
				if(lcode ==null || lcode.equals("") ||
						lenterDate == null || lenterDate.equals("") ||
						loutDate == null || loutDate.equals("") ||
						lschool == null || lschool.equals("") ||
						lprefessionType == null || lprefessionType.equals("") ||
						ldegreeType == null || ldegreeType.equals("") ||
						lhighestDegree == null || lhighestDegree.equals("")){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
				}
			}catch(Exception e){
				e.printStackTrace();
				if(list.get(i).size() == 1 && !lcode.isEmpty()){//解决下拉框引起的读取无效数据行问题
					continue;
				}
				rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
				errorMsg+="<p>"+rowErrorMsg+"</p>";
				continue;
			}
			
            //检测表格数据必填的有效性验证
			if(lcode == null || lcode.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				//员工编号有效性验证
				if(!emplyoeesMap.containsKey(lcode)){//不存在对应员工编号
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+":"+lcode+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
			}
			
			boolean tagDate=false;//标识入学日期是否正确
			
			if(lenterDate == null || lenterDate.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1487")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				try{ 
					Date date=new SimpleDateFormat("yyyy-M-d").parse( lenterDate.trim());			
					tagDate=true;
				}catch(Exception e){
					rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1488")+"</span>"+lenterDate+""+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
				}
			
			}
			
			if(loutDate == null || loutDate.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1489")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				try{ 
					Date date=new SimpleDateFormat("yyyy-M-d").parse( loutDate.trim());			
					if(tagDate && new SimpleDateFormat("yyyy-M-d").parse( lenterDate.trim()).getTime() > date.getTime()){
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1490")+"</span>&nbsp;&nbsp;";
					}
				}catch(Exception e){
					rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1491")+"</span>"+loutDate+""+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
				}
				
			}
			
			if(lschool == null || lschool.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1492")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			if(lprefessionType == null || lprefessionType.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_professionalType")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				//专业类型是否存在于数据字典中
				if(CommonHelper.getMapFirstKeyByValue(professionTypeMap, lprefessionType) == null){//不存在对应专业类型
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_professionalType")+":"+lprefessionType+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
			}
			if(ldegreeType == null || ldegreeType.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1493")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				//学历类型是否存在于数据字典中
				if(CommonHelper.getMapFirstKeyByValue(eduTypeMap,ldegreeType ) == null){//不存在对应学历
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1493")+""+ldegreeType+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
				
			}
			lacaTyle=	list.get(i).size() >11? list.get(i).get(11).toString():"";		
		    lhighestAca=list.get(i).size() >12? list.get(i).get(12).toString():"";
			llearningTyle=list.get(i).size() >14? list.get(i).get(14).toString():"";
			
			if(lhighestDegree == null || lhighestDegree.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1494")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{//是否最高学历
				if(!lhighestDegree.equals(""+LangHelper.getMessage("auto_676")+"") && !lhighestDegree.equals(""+LangHelper.getMessage("auto_677")+"")){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1494")+"</span>"+LangHelper.getMessage("auto_1495")+":"+lhighestDegree+""+LangHelper.getMessage("auto_1496")+";&nbsp;&nbsp;";
				}
			}
			//学位有效性
			if( lhighestAca != null && !lhighestAca.isEmpty() &&   !lhighestAca.equals(""+LangHelper.getMessage("auto_676")+"") && !lhighestAca.equals(""+LangHelper.getMessage("auto_677")+"")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1497")+"</span>"+LangHelper.getMessage("auto_1495")+":"+lhighestAca+""+LangHelper.getMessage("auto_1496")+";&nbsp;&nbsp;";
			}
		
			if( lacaTyle != null && !lacaTyle.isEmpty() && CommonHelper.getMapFirstKeyByValue(degreeTypeMap, lacaTyle) == null){//不存在对应学位
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1498")+""+lacaTyle+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
			}
			
			if( llearningTyle != null && !llearningTyle.isEmpty() && !learningTypeList.contains( llearningTyle) ){//不存在对应学习方式
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1499")+""+llearningTyle+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
			}

			if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
				errorMsg+="<p>"+rowErrorMsg+"</p>";
			}
		}
		if(!errorMsg.equals("")){
			return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
		}

		boolean isChangeCache=false;//标识是否该重构权限缓存（1：添加用户2：编辑用户更改部门时需要重构权限缓存，3：编辑用户将离职改为在职）

		for(int i = 0; i< list.size();i++) {	

			if(list.get(i).size() == 1 && !list.get(i).get(0).toString().isEmpty()){//解决下拉框引起的读取无效数据行问题
				continue;
			}

			if(list.get(i).size() <15){//可能获取的值不满足十五列，需要填充数据
				for(int j=list.get(i).size();j<15;j++){
					list.get(i).add("");
				}
			}

			//获取每行数据
			String lcode=list.get(i).get(0).toString();
			String lenterDate=list.get(i).get(3).toString();
			String loutDate=list.get(i).get(4).toString();
			String lschool=list.get(i).get(5).toString();	       		
			String lprefessionType=list.get(i).get(6).toString();
			String lprefession=list.get(i).get(7).toString();
			String leduType=list.get(i).get(8).toString();	        		
			String lhighestEdu=list.get(i).get(9).toString();	
			String eduNum=list.get(i).get(10).toString();	
			String ldegreeType=list.get(i).get(11).toString();	        		
			String lhighestDegree=list.get(i).get(12).toString();	
			String degreeNum=list.get(i).get(13).toString();	
			String learningType=list.get(i).get(14).toString();	

	     ///##########添加数据
			Degree degree = new Degree();
			degree.setApplyEmployee((Employee)emplyoeesMap.get(lcode));

			try {
				degree.setAdminssionTime(CommonHelper.PaserToTimestammp(lenterDate, "yyyy-M-d"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			try {
				degree.setGraduationTime(CommonHelper.PaserToTimestammp(loutDate, "yyyy-M-d"));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}


			degree.setGraduationSchool( lschool);

			degree.setProfessionalTypeDicItem(dataDicItemMap.get((String)CommonHelper.getMapFirstKeyByValue(professionTypeMap, lprefessionType)));

			if(lprefession != null && ! lprefession.isEmpty()){
				degree.setMajor( lprefession);
			}

			degree.setEducationDicItem(dataDicItemMap.get((String)CommonHelper.getMapFirstKeyByValue(eduTypeMap, leduType)));

			degree.setIsHigestEDU( lhighestEdu.isEmpty()? Boolean_Enum.NULL: (lhighestEdu.equals(""+LangHelper.getMessage("auto_677")+"")?  Boolean_Enum.FALSE: Boolean_Enum.TRUE));

			if(eduNum != null && !eduNum.isEmpty()){
				degree.setEducationCNumber(eduNum);
			}

			if(ldegreeType != null && !ldegreeType.isEmpty()){
				degree.setDegreeDicItem(dataDicItemMap.get((String)CommonHelper.getMapFirstKeyByValue(degreeTypeMap, ldegreeType)));
			}

			degree.setIsHighestACA(lhighestDegree.isEmpty()? Boolean_Enum.NULL: (lhighestDegree.equals(""+LangHelper.getMessage("auto_677")+"")?  Boolean_Enum.FALSE: Boolean_Enum.TRUE));

			if(degreeNum != null && !degreeNum.isEmpty()){
				degree.setAcaCNumber(degreeNum);
			}

			if(learningType != null && !learningType.isEmpty()){
				degree.setLearningStyle((String)CommonHelper.getMapFirstKeyByValue(learnTypeMap, learningType));
			}else{
				degree.setLearningStyle("");
			}
			degree.setTable(null);//不经过申请表
			dao.save(degree);		
			
			Employee emp=degree.getApplyEmployee();	
			emp.getDegreeSet().add(degree);
			dao.update( emp);				

		}
		 

 
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
	}

	return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
}

public ResponseEntity<byte[]> downloadDegreeDataModule(HttpServletRequest request) throws IOException {

	//1：获取专业类型、学历、学位数据
	List<String>  professionTypeList =new ArrayList<>();
	List<String>  eduTypeList =new ArrayList<>();
	List<String>  degreeTypeList =new ArrayList<>();
	List<String>  learningTypeList =new ArrayList<>();


	DataDictionaryClass pClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgProfessionalTypeID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	pList=new ArrayList<DataDictionaryItem>(); 
	pClass.getAllChild(pList);
	for(DataDictionaryItem item : pList){
		professionTypeList.add(LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}

	DataDictionaryClass eClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgEducationTypeID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	eList=new ArrayList<DataDictionaryItem>(); 
	eClass.getAllChild(eList);
	for(DataDictionaryItem item : eList){
		eduTypeList.add( LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}

	DataDictionaryClass dClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgDegreeTypeID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	dList=new ArrayList<DataDictionaryItem>(); 
	dClass.getAllChild(dList);
	for(DataDictionaryItem item : dList){
		degreeTypeList.add(LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}

	learningTypeList.add(""+LangHelper.getMessage("auto_1480")+"");
	learningTypeList.add(""+LangHelper.getMessage("auto_1481")+"");
	learningTypeList.add(""+LangHelper.getMessage("auto_1482")+"");
	learningTypeList.add(""+LangHelper.getMessage("auto_1483")+"");
	learningTypeList.add(""+LangHelper.getMessage("auto_1484")+"");
	learningTypeList.add(""+LangHelper.getMessage("certificateType_10")+"");


	Map map1=new HashMap<>();
	map1.put("firstRow",2);
	map1.put("firstCol",6);
	map1.put("endRow",5000);
	map1.put("endCol",6);

	Map map2=new HashMap<>();
	map2.put("firstRow",2);
	map2.put("firstCol",8);
	map2.put("endRow",5000);
	map2.put("endCol",8);

	Map map3=new HashMap<>();
	map3.put("firstRow",2);
	map3.put("firstCol",11);
	map3.put("endRow",5000);
	map3.put("endCol",11);

	Map map4=new HashMap<>();
	map4.put("firstRow",2);
	map4.put("firstCol",14);
	map4.put("endRow",5000);
	map4.put("endCol",14);

	//2：构造传入的参数
	List<List<String>>dataSource=new ArrayList<>();//保存记录的数据
	List<Map> positionSource=new ArrayList<>();//保留位置的数据
	dataSource.add(professionTypeList);
	positionSource.add(map1);
	dataSource.add(eduTypeList);
	positionSource.add(map2);
	dataSource.add(degreeTypeList);
	positionSource.add(map3);
	dataSource.add(learningTypeList);
	positionSource.add(map4);
	//3:保存数据到模板文件，添加下拉框
	String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
	// 设置文件后缀
	String exfileSuffix = ".xlsx";
	// 判断并创建保存用的文件夹
	File exfile = new File(exfilePath);
	if (!exfile.exists()) {
		exfile.mkdirs();
	}
	// 重新设置文件名为 UUID，以确保唯一
	String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
	String destPath=new File(exfilePath,exfileName).getAbsolutePath();

	ServletContext servletContext = request.getServletContext();
	String fileName="degree_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
	String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置

	ExportExcelUtil.readImpTempleAddDownBox(realPath, dataSource, positionSource, destPath);

	//4:读取指定位置的文件流到本地
	HttpHeaders headers = new HttpHeaders();    
	File tempExecfile = new File(exfilePath,exfileName);
	headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
	headers.setContentDispositionFormData("attachment", fileName);    
	ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(tempExecfile), headers, HttpStatus.CREATED);

	//5:删除文件
	try{
		tempExecfile.delete();
	}catch(Exception e){
		e.printStackTrace();
		return null;
	}	
	return response;
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject deleteDegreeCefFile(HttpServletRequest request) {
	String degreeID=request.getParameter("degreeID"); 
	
	Degree degree=dao.findById(degreeID, Degree.class);
	String fileID=request.getParameter("fileID"); 
	EmployeeCef employeeCef=dao.findById(fileID, EmployeeCef.class);
	if(employeeCef == null){
		return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1500")+"");
	}	
	employeeCef.deleteStorageFile(request);//删除存储的文件
	if(degree.getEmployeeEDUCef()!= null &&degree.getEmployeeEDUCef().equals(employeeCef)){
		degree.setEmployeeEDUCef(null);
	}else if(degree.getEmployeeACACef()!= null && degree.getEmployeeACACef().equals(employeeCef)){
		degree.setEmployeeACACef(null);
	}
	dao.delete(employeeCef);
	dao.update(degree);
	return OperResult.CreateResult(OperResult.Success);
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject uploadDegreeCefFile(HttpServletRequest request, MultipartFile fromFile) {

	if(fromFile!=null) {
		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();		

		// 获取文件后缀
		String fileSuffix ="";
		if(fileName.lastIndexOf(".") != -1){//没有后缀
			fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
		}

		//文件路径
		String uuidFileName=UUID.randomUUID() + fileSuffix;			

		// 设置文件上传路径
		String  filePath ="/"+FileDirectory_Enum.uploadCefFilePath+"/"+uuidFileName;//相对路径

		try {
			// 写入文件
			DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件

			//删除保存的的文件
			Degree degree=dao.findById(request.getParameter("degreeID"), Degree.class); //获取当前学位
			String type=request.getParameter("type");
			String ftype="";
			if(type != null && type.equals("EDUFile")){//删除学历证书文件
				ftype="0";
				EmployeeCef  employeeCef=degree.getEmployeeEDUCef();
				if(employeeCef != null){
					employeeCef.deleteStorageFile(request);//删除存储的文件
					degree.setEmployeeEDUCef(null);
					dao.delete(employeeCef);
					dao.update(degree);
					
				}
				
			}else if(type != null && type.equals("ACAFile")){//删除学位证书文件
				ftype="1";
				EmployeeCef  employeeCef=degree.getEmployeeACACef();
				if(employeeCef != null){
					employeeCef.deleteStorageFile(request);//删除存储的文件
					degree.setEmployeeACACef(null);
					dao.delete(employeeCef);
					dao.update(degree);
				
				}
			}
	
			EmployeeCef employeeCef=new EmployeeCef();

			employeeCef.setCefType(Integer.parseInt(ftype));
			employeeCef.setFilePath(filePath);
			employeeCef.setUploadFileName(fileName);
			employeeCef.setUUIDFileName(uuidFileName);
			dao.save(employeeCef);

			
			if(type != null && type.equals("EDUFile")){
				degree.setEmployeeEDUCef(employeeCef);
			}else if(type != null && type.equals("ACAFile")){
				degree.setEmployeeACACef(employeeCef);
			}
			
			
			JSONObject obj=new JSONObject();
			obj.put("fileID", employeeCef.getId());
			obj.put("fileName", employeeCef.getUploadFileName());		

			return obj;
		} catch (IOException e) {
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1478")+"");
		}
	}
	return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1479")+"");
}

public JSONObject deleteDegree(HttpServletRequest request) {


	try (Session oSession = dao.openSession()) {

		Transaction transaction = oSession.beginTransaction();

		JSONObject oRet = new JSONObject();
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());
	
		for (int i = 0; i < ids.size(); ++i) {
			Degree degree=dao.findById(oSession, ids.get(i).toString(), Degree.class);		
			if(degree.getTable() != null){
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
			EmployeeCef  employeeCef=degree.getEmployeeACACef();
			if(employeeCef != null){
				employeeCef.deleteStorageFile(request);//删除存储的文件
				degree.setEmployeeACACef(null);
				dao.delete(oSession,employeeCef);
			}

			EmployeeCef  employeeCef2=degree.getEmployeeEDUCef();
			if(employeeCef2 != null){
				employeeCef2.deleteStorageFile(request);//删除存储的文件
				degree.setEmployeeEDUCef(null);
				dao.delete(oSession,employeeCef2);
			}
			Employee	oEmployee=	degree.getApplyEmployee();
			oEmployee.getDegreeSet().remove(degree);
			dao.delete(oSession,degree);
			dao.update(oSession,oEmployee );
		}
		

		try {

			transaction.commit();
		} catch (Exception ep) {
			transaction.rollback();

			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
		}
	}

	return OperResult.CreateResult(OperResult.Success);

}

public ResponseEntity<byte[]> downloadHonorDataModule(HttpServletRequest request) throws IOException {

	//1：获取获奖级次数据
	List<String>  honorLevelList =new ArrayList<>();


	DataDictionaryClass hClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgHonorLevelID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	hList=new ArrayList<DataDictionaryItem>(); 
	hClass.getAllChild(hList);
	for(DataDictionaryItem item : hList){
		honorLevelList.add(LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}

	Map map1=new HashMap<>();//第六列数据
	map1.put("firstRow",2);
	map1.put("firstCol",5);
	map1.put("endRow",5000);
	map1.put("endCol",5);

	//2：构造传入的参数
	List<List<String>>dataSource=new ArrayList<>();//保存记录的数据
	List<Map> positionSource=new ArrayList<>();//保留位置的数据
	dataSource.add(honorLevelList);
	positionSource.add(map1);
	
	//3:保存数据到模板文件，添加下拉框
	String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
	// 设置文件后缀
	String exfileSuffix = ".xlsx";
	// 判断并创建保存用的文件夹
	File exfile = new File(exfilePath);
	if (!exfile.exists()) {
		exfile.mkdirs();
	}
	// 重新设置文件名为 UUID，以确保唯一
	String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
	String destPath=new File(exfilePath,exfileName).getAbsolutePath();

	ServletContext servletContext = request.getServletContext();
	String fileName="honor_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
	String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置

	ExportExcelUtil.readImpTempleAddDownBox(realPath, dataSource, positionSource, destPath);

	//4:读取指定位置的文件流到本地
	HttpHeaders headers = new HttpHeaders();    
	File tempExecfile = new File(exfilePath,exfileName);
	headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
	headers.setContentDispositionFormData("attachment", fileName);    
	ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(tempExecfile), headers, HttpStatus.CREATED);

	//5:删除文件
	try{
		tempExecfile.delete();
	}catch(Exception e){
		e.printStackTrace();
		return null;
	}	
	return response;
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject importHonorDataFile(MultipartFile fromFile, HttpServletRequest request) {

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

		//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证、员工编号有效性验证、获奖时间和年度格式是否正确、获奖级次的数据是否存在于数据字典中。错误信息提示行列位置和错误的值
		Map  emplyoeesMap =new HashMap();//记录用户的code和Emplyoee对象
		List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee ",Employee.class);
		for(Employee emp : oEmployeetList){
			emplyoeesMap.put(emp.getCode(), emp);
		}

		Map honorLevelMap =new HashMap();//记录获奖级次的code和String
		Map<String,DataDictionaryItem> dataDicItem=new HashMap<String,DataDictionaryItem>();

		DataDictionaryClass hClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgHonorLevelID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	hList=new ArrayList<DataDictionaryItem>(); 
		hClass.getAllChild(hList);
		for(DataDictionaryItem item : hList){
			honorLevelMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
			dataDicItem.put(item.getId(), item);
		}

	


		String errorMsg="";//记录错误信息
		String rowErrorMsg="";//记录每行的错误信息提示
		for(int i = 0; i< list.size();i++) {		
			rowErrorMsg="";
			//获取每行数据
			String lcode="";//员工编号
			String honorName="";//获奖名称	       		
			String honorDate="";//获奖时间
			String honorLevel="";//获奖级次		        		
			String honorIns="";//颁发单位
			String honorNum="";//文号



			try{
				lcode=list.get(i).get(0).toString();
				honorName=list.get(i).get(3).toString();
				honorDate=list.get(i).get(4).toString();
				honorLevel=list.get(i).get(5).toString();	       		
				honorIns=list.get(i).get(6).toString();	        		
				honorNum=list.get(i).get(7).toString();	


				//判断必填项是否有效，若无效则退出流程
				if(lcode ==null || lcode.equals("") ||
						honorName == null || honorName.equals("") ||
								honorDate == null || honorDate.equals("") ||
										honorLevel == null || honorLevel.equals("") ||
												honorIns == null || honorIns.equals("") ||
														honorNum == null || honorNum.equals("")){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
				}
			}catch(Exception e){
				//e.printStackTrace();
				if(list.get(i).size() == 1 && !lcode.isEmpty() && CommonHelper.getMapFirstKeyByValue(honorLevelMap,list.get(i).get(0)) != null ){//解决下拉框引起的读取无效数据行问题
					continue;
				}
				rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
				errorMsg+="<p>"+rowErrorMsg+"</p>";
				continue;
			}

			String honorYear=list.get(i).size() >8? list.get(i).get(8).toString():"";//年度
			
			//检测表格数据必填的有效性验证
			if(lcode == null || lcode.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				//员工编号有效性验证
				if(!emplyoeesMap.containsKey(lcode)){//不存在对应员工编号
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+":"+lcode+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
			}

			if(honorName == null || honorName.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1501")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			
			
			if(honorDate == null || honorDate.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1502")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				try{ 
					Date date=new SimpleDateFormat("yyyy-M-d").parse( honorDate.trim());			
				}catch(Exception e){
					rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1503")+"</span>"+honorDate+""+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
				}

			}

			if(honorLevel == null || honorLevel.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_HonorLevel")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else{
				if(CommonHelper.getMapFirstKeyByValue(honorLevelMap, honorLevel) == null){
					rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_HonorLevel")+":"+honorLevel+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
			}
			
			if(honorIns == null || honorIns.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1504")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			
			if(honorNum == null || honorNum.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1505")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			
			if( honorYear != null && !honorYear.isEmpty() ){//
				try{ 
					Date date=new SimpleDateFormat("yyyy").parse( honorYear.trim());			
				}catch(Exception e){
					rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1506")+""+honorYear+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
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

			if(list.get(i).size() == 1 && !list.get(i).get(0).toString().isEmpty()){//解决下拉框引起的读取无效数据行问题
				continue;
			}

			if(list.get(i).size() <9){//可能获取的值不满足9列，需要填充数据
				for(int j=list.get(i).size();j<9;j++){
					list.get(i).add("");
				}
			}

			//获取每行数据
			String lcode=list.get(i).get(0).toString();
			String honorName=list.get(i).get(3).toString();
			String honorDate=list.get(i).get(4).toString();
			String honorLevel=list.get(i).get(5).toString();	       		
			String honorIns=list.get(i).get(6).toString();	        		
			String honorNum=list.get(i).get(7).toString();
			String honorYear=list.get(i).get(8).toString();

			///##########添加数据			
			 
			Honor oHonor=new Honor();
			Employee emp=(Employee) emplyoeesMap.get(lcode);
			oHonor.setOwner(emp);			
			oHonor.setHonerName(honorName);
			try {
				oHonor.setHonerTime(CommonHelper.PaserToTimestammp(honorDate, "yyyy-M-d"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
			oHonor.setHonerLevelDicItem(dataDicItem.get((String)CommonHelper.getMapFirstKeyByValue(honorLevelMap, honorLevel)));
			oHonor.setIssuer(honorIns);
			oHonor.setCefNumber(honorNum);
			if(honorYear != null && !honorYear.isEmpty()){
				try {
					oHonor.setHonorYear(CommonHelper.PaserToTimestammp(honorYear, "yyyy"));
				} catch (ParseException e) {
					e.printStackTrace();
				}
			}
	
			dao.save(oHonor);
			emp.getHonorSet().add(oHonor);
			employeeDao.update(emp);

		}



	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
	}

	return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject uploadHonorCefFile(HttpServletRequest request, MultipartFile fromFile) {

		if(fromFile!=null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();		

			// 获取文件后缀
			String fileSuffix ="";
			if(fileName.lastIndexOf(".") != -1){//没有后缀
				fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
			}

			//文件路径
			String uuidFileName=UUID.randomUUID() + fileSuffix;			

			// 设置文件上传路径
			String  filePath ="/"+FileDirectory_Enum.uploadCefFilePath+"/"+uuidFileName;//相对路径

			try {
				// 写入文件
				DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件

				//删除保存的的文件
				Honor ohonor=dao.findById(request.getParameter("honorID"), Honor.class); //获取当前荣誉

	 
				EmployeeCef  oldCef=ohonor.getHonorCef();
				if(oldCef != null){
					oldCef.deleteStorageFile(request);//删除存储的文件
					ohonor.setHonorCef(null);
					dao.delete(oldCef);
					dao.update(ohonor);

				}			 
		
				EmployeeCef employeeCef=new EmployeeCef();

				employeeCef.setCefType(3);
				employeeCef.setFilePath(filePath);
				employeeCef.setUploadFileName(fileName);
				employeeCef.setUUIDFileName(uuidFileName);
				dao.save(employeeCef);
			
				ohonor.setHonorCef(employeeCef);		
				
				JSONObject obj=new JSONObject();
				obj.put("fileID", employeeCef.getId());
				obj.put("fileName", employeeCef.getUploadFileName());		

				return obj;
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1478")+"");
			}
		}
		return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1479")+"");
 
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject deleteHonorCefFile(HttpServletRequest request) {

	String honorID=request.getParameter("honorID"); 

	Honor ohonor=dao.findById(honorID, Honor.class);
	String fileID=request.getParameter("fileID"); 
	EmployeeCef employeeCef=dao.findById(fileID, EmployeeCef.class);
	if(employeeCef == null){
		return OperResult.CreateResult(OperResult.Failed,""+LangHelper.getMessage("auto_1500")+"");
	}	
	employeeCef.deleteStorageFile(request);//删除存储的文件
	 
	ohonor.setHonorCef(null);
	dao.delete(employeeCef);
	dao.update(ohonor);
	return OperResult.CreateResult(OperResult.Success);

}


public JSONObject deleteHonor(HttpServletRequest request) {

	try (Session oSession = dao.openSession()) {

		Transaction transaction = oSession.beginTransaction();

		JSONObject oRet = new JSONObject();
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids").toString());

		for (int i = 0; i < ids.size(); ++i) {
			Honor ohonor=dao.findById(oSession, ids.get(i).toString(), Honor.class);		
			
			
			EmployeeCef  employeeCef=ohonor.getHonorCef();
			if(employeeCef != null){
				employeeCef.deleteStorageFile(request);//删除存储的文件
				ohonor.setHonorCef(null);
				dao.delete(oSession,employeeCef);
			}
		
			Employee	oEmployee=	ohonor.getOwner();
			oEmployee.getDegreeSet().remove(ohonor);
			dao.delete(oSession,ohonor);
			dao.update(oSession,oEmployee);
		}

		try {

			transaction.commit();
		} catch (Exception ep) {
			transaction.rollback();

			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
		}
	}

	return OperResult.CreateResult(OperResult.Success);


}

public ResponseEntity<byte[]> downloadVisitorModule(HttpServletRequest request) throws IOException {

	//1：获取证件类型数据
	List<String>  certificateTypeSourceList =new ArrayList<>();

	DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
	certificateClass.getAllChild(cList);
	for(DataDictionaryItem item : cList){
		certificateTypeSourceList.add( LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}


	Map certificateTypeSourcePotion=new HashMap<>();
	certificateTypeSourcePotion.put("firstRow",2);
	certificateTypeSourcePotion.put("firstCol",9);
	certificateTypeSourcePotion.put("endRow",5000);
	certificateTypeSourcePotion.put("endCol",9);

	//2：构造传入的参数
	List<List<String>>dataSource=new ArrayList<>();//保存记录的数据
	List<Map> positionSource=new ArrayList<>();//保留位置的数据
	dataSource.add(certificateTypeSourceList);
	positionSource.add(certificateTypeSourcePotion);

	//3:保存数据到模板文件，添加下拉框
	String exfilePath =GlobalInfo.getExportEmployeesFilePath();//获取文件的导出目录
	// 设置文件后缀
	String exfileSuffix = ".xlsx";
	// 判断并创建保存用的文件夹
	File exfile = new File(exfilePath);
	if (!exfile.exists()) {
		exfile.mkdirs();
	}
	// 重新设置文件名为 UUID，以确保唯一
	String exfileName=UUID.randomUUID() + exfileSuffix;//重新设置文件名
	String destPath=new File(exfilePath,exfileName).getAbsolutePath();

	ServletContext servletContext = request.getServletContext();
	String fileName="visitor_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
	String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置

	ExportExcelUtil.readImpTempleAddDownBox(realPath, dataSource, positionSource, destPath);

	//4:读取指定位置的文件流到本地
	HttpHeaders headers = new HttpHeaders();    
	File tempExecfile = new File(exfilePath,exfileName);
	headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
	headers.setContentDispositionFormData("attachment", fileName);    
	ResponseEntity<byte[]> response=new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(tempExecfile), headers, HttpStatus.CREATED);

	//5:删除文件
	try{
		tempExecfile.delete();
	}catch(Exception e){
		e.printStackTrace();
		return null;
	}	
	return response;

 
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject importVisitorsDataFile(MultipartFile fromFile, HttpServletRequest request) {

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

		//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证、所属公司有效性验证、职位编号有效性验证、用户名重复性验证、数据用户编码及登录账号重复性验证。错误信息提示行列位置和错误的值
		Map<String,Employee>  visitorMap =new HashMap<String,Employee>();//记录用户的code和Visitor对象
		Map<String,Employee>  employeeMap =new HashMap<String,Employee>();//记录用户的code和Employee对象
		Map<String,Department>  companyMap =new HashMap<String,Department>();//记录公司的code和VisitorCompany对象
       VisitorCompany rootCompany=dao.findByHQL("from VisitorCompany as D where D.parent is null",VisitorCompany.class).get(0);//根节点

		List<Department> oDepartmentList = dao.findByHQL("from Department as D where D.class=VisitorCompany ",Department.class);//查询公司
		for(Department dep : oDepartmentList){
			companyMap.put(dep.getCode(), dep);
		}
		
		List<Employee> oEmployeetList =dao.findByHQL("from Employee as E where E.class= Employee ",Employee.class);//基础人员
		for(Employee emp : oEmployeetList){
			employeeMap.put(emp.getCode(), emp);
		}
		
		List<Employee> oEmployeet2List =dao.findByHQL("from Employee as E where E.class= Visitor ",Employee.class);//访客
		for(Employee emp : oEmployeet2List){
			visitorMap.put(emp.getCode(), emp);
		}
		int count =  visitorMap.size();

		//证件类型Map
		Map<String,String>  certificateTypeMap =new HashMap<String,String> ();//记录证件类型的code和String
		Map<String,DataDictionaryItem> dataDicItemMap=new HashMap<String,DataDictionaryItem>();

		DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
		List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
		certificateClass.getAllChild(cList);
		for(DataDictionaryItem item : cList){
			certificateTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
			dataDicItemMap.put(item.getId(), item);
		}

		Map checkedEmpCodeMap=new HashMap();//记录检测的的员工code
		Map checkedEmpUserNameMap=new HashMap();//记录检测的的员工UserName		
		String errorMsg="";//记录错误信息
		String rowErrorMsg="";//记录每行的错误信息提示
		for(int i = 0; i< list.size();i++) {		
			rowErrorMsg="";
			//获取每行数据，必填项
			String lcode="";//编号
			String lname="";//姓名
			String luserName="";//登录账号
			String lpwd="";//登录密码	    

			try{
				lcode=list.get(i).get(0).toString();//编号
				lname=list.get(i).get(1).toString();//姓名
				luserName=list.get(i).get(2).toString();//登录账号
				lpwd=list.get(i).get(3).toString();//登录密码	       		


				//判断必填项是否有效，若无效则退出流程
				if(lname == null || lname.equals("") ||
						luserName == null || luserName.equals("") ||
						lpwd == null || lpwd.equals("")){
					rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
				}
			}catch(Exception e){
				if(list.get(i).size() == 1 && !lcode.isEmpty() && CommonHelper.getMapFirstKeyByValue(certificateTypeMap,lcode) != null  ){//解决下拉框引起的读取无效数据行问题
					continue;
				}
				rowErrorMsg+=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
				errorMsg+="<p>"+rowErrorMsg+"</p>";
				continue;
			}

			/*if(lcode == null || lcode.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1507")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}*/
			if(lcode == null || lcode.equals("")){
				while(true)
				{
					//lcode = "V" +count;
					Map<String,String> map=new HashMap<String,String> ();
					map.put("no",String.valueOf(++count));
					lcode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.VisitorCode,map,dao,dao.getSession());

					if(!visitorMap.containsKey(lcode))
					{
						break;
					}
					
				}
				list.get(i).set(0, lcode);
			}
			
			
			if(lname == null || lname.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1508")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			if(luserName == null || luserName.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			if(lpwd == null || lpwd.equals("")){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1459")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}
			
			
			/*数据用户编码及用户名重复性验证*/
			if(checkedEmpCodeMap.containsKey(lcode.trim())){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1455")+":"+lcode.trim()+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
			}else if(lcode != null && !lcode.equals("")){//不为空加添加到map中
				checkedEmpCodeMap.put(lcode.trim(), "checkedEmpCodeMap");
			}
			if(checkedEmpUserNameMap.containsKey(luserName.trim())){
				rowErrorMsg += ""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+":"+luserName.trim()+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
			}else if(luserName != null && !luserName.equals("")){//不为空加添加到map中
				checkedEmpUserNameMap.put(luserName.trim(), "checkedEmpUserNameMap");
			}

			/*登陆账号重复性验证*/			
			if(lcode != null && !lcode.equals("") && luserName  != null && !luserName.equals("")){
				
				//判断普通用户的登陆账号是否存在
				boolean exit=false;
				Iterator it=	employeeMap.values().iterator();
				while(it.hasNext()){
					Employee emp=(Employee) it.next();
					if(emp.getUserName().equals(luserName.trim())) {//登陆账号存在重复
						exit=true;
						rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+":"+luserName.trim()+"</span>"+LangHelper.getMessage("auto_1509")+";&nbsp;&nbsp;";
						break;
					}
				}
				
				if(!exit){
					//判断访客中的登陆账号重复性
					
					Iterator itor=	visitorMap.values().iterator();
					while(itor.hasNext()){
						Employee emp=(Employee) itor.next();
						if(emp.getUserName().equals(luserName.trim()) && !emp.getCode().equals(lcode.trim())) {//登陆账号存在重复
							rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1458")+":"+luserName.trim()+"</span>"+LangHelper.getMessage("auto_1463")+";&nbsp;&nbsp;";
							break;
						}
					}
					
					
				}
			}

			/*判断出生日期和工作时间数据的有效性*/
			String lbirthDate=list.get(i).size() >5? list.get(i).get(5).toString():"";//出生年月
			String leffStart=list.get(i).size() >6? list.get(i).get(6).toString():"";//身份生效时间		
			String leffEnd=list.get(i).size() >7? list.get(i).get(7).toString():"";//身份失效时间
			try{
				if(!lbirthDate.equals("")){
					Date date=new SimpleDateFormat("yyyy-MM").parse( lbirthDate.trim());
				}
			}catch(Exception e){
				rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1466")+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
			}
			
			try{
				if(!leffStart.equals("")){
					Date date=new SimpleDateFormat("yyyy-MM-dd").parse( leffStart.trim());
				}
			}catch(Exception e){
				rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1510")+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
			}
			try{
				if(!leffEnd.equals("")){
					Date date=new SimpleDateFormat("yyyy-MM").parse( leffEnd.trim());
				}
			}catch(Exception e){
				rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_1511")+"</span>"+LangHelper.getMessage("auto_1467")+";&nbsp;&nbsp;";
			}

			//判断所属公司的有效性
			String lcompany=list.get(i).size() >8?list.get(i).get(8).toString().trim():"";
			if(lcompany != null && !lcompany.equals("") && !companyMap.containsKey(lcompany.split(":")[0].trim())) {
				rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_637")+":"+lcompany+"</span>"+LangHelper.getMessage("auto_1512")+";&nbsp;&nbsp;";
			}	
			
			//判断数据字典类型的数据库的有效性	
			String lcertificate=list.get(i).size() >9?list.get(i).get(9).toString().trim():"";
			if(lcertificate != null && !lcertificate.isEmpty()){
				if(!certificateTypeMap.containsValue(lcertificate)){
					rowErrorMsg +=""+LangHelper.getMessage("auto_1451")+""+(i+3)+""+LangHelper.getMessage("auto_1452")+",<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("1000_CertificateType")+"</span>"+LangHelper.getMessage("auto_1469")+";&nbsp;&nbsp;";
				}
			}
			

			if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
				errorMsg+="<p>"+rowErrorMsg+"</p>";
			}
		}
		if(!errorMsg.equals("")){
			return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
		}

		boolean isChangeCache=false;//标识是否该重构权限缓存（1：添加用户2：编辑用户更改部门时需要重构权限缓存，3：编辑用户将离职改为在职）
		for(int i = 0; i< list.size();i++) {

			if(list.get(i).size() == 1 && !list.get(i).get(0).toString().isEmpty()  && CommonHelper.getMapFirstKeyByValue(certificateTypeMap,list.get(i).get(0).toString() ) != null  ){//解决下拉框引起的读取无效数据行问题
				continue;
			}

			boolean isAdd=true;//标识是添加还是更新
			if(list.get(i).size() <15){//可能获取的值不满足15列，需要填充数据
				for(int j=list.get(i).size();j<15;j++){
					list.get(i).add("");
				}
			}

			//获取每行数据
			String lcode=list.get(i).get(0).toString();//编号
			String lname=list.get(i).get(1).toString();//姓名
			String luserName=list.get(i).get(2).toString();//登录账号
			String lpwd=list.get(i).get(3).toString();//登录密码	       		
			String lsex=list.get(i).get(4).toString();//性别
			String lbirthDate=list.get(i).get(5).toString();//出生年月
			String leffStartTime=list.get(i).get(6).toString();//身份生效时间
			String leffEndTime=list.get(i).get(7).toString();//身份失效时间
			String lcompany=list.get(i).get(8).toString();//所属公司		
			String lcertificateType=list.get(i).get(9).toString();//证件类型
			String lcertificateNum=list.get(i).get(10).toString();//证件号	 
			String lofficePhone=list.get(i).get(11).toString();//办公电话
			String lphone=list.get(i).get(12).toString();//手机号码
			String lemail=list.get(i).get(13).toString();//邮件
			String lhomeaddress=list.get(i).get(14).toString();//家庭住址
			
			Employee oEmployee = null;
			
			Department oCompany=null;		
			if(!lcompany.isEmpty()){
				 oCompany =(Department)companyMap.get(lcompany.split(":")[0].trim());		
			}else{//根节点
				oCompany=rootCompany;
			}
					

	
			if( visitorMap.get(lcode.trim()) == null){//集合中存储的值为空，则部分操作为添加操作
				isAdd=true;
			}else{
				isAdd=false;
			}

			if (isAdd) {
				oEmployee = new Visitor();
				oEmployee.setId(UUID.randomUUID().toString());//这里需要手动添加id
				oEmployee.setDepartment(oCompany);
				isChangeCache=true;//添加用户
			} else {
				oEmployee =(Employee) visitorMap.get(lcode.trim());
				if (oEmployee.getDepartment().getId() != oCompany.getId()) {//更新了部门
					oEmployee.getDepartment().getEmployeeAllList().remove(oEmployee);
					departmentDao.update(oEmployee.getDepartment());
					oEmployee.setDepartment(null);
					oEmployee.setDepartment(oCompany);
					oEmployee.getDepartment().getEmployeeAllList().add(oEmployee);
					isChangeCache=true;//更新部门
					
					this.getMediator().updateDepart(departmentDao.getSession(), oEmployee.getDepartment().getId());//更新公司
				}
				
			}
			oEmployee.setCode(lcode.trim());	        		


			if(!lsex.equals("")){
				oEmployee.setnSex((lsex).equals(LangHelper.getMessage("1000_man"))?EmployeeSex.MAN:EmployeeSex.WOMAN);
			}

			if(!lbirthDate.equals("")){
//				Date date=new SimpleDateFormat("yyyy-M").parse( lbirthDate.trim());
//				oEmployee.setBirthDate(new java.sql.Date(date.getTime()));
				
				oEmployee.setSmBirthDate(lbirthDate.trim());
			}

			if(!leffStartTime.equals("")){			
				try {
					Date date = new SimpleDateFormat("yyyy-MM-dd").parse( leffStartTime.trim());
					oEmployee.setEffectiveStartDate(new java.sql.Date(date.getTime()));
				} catch (ParseException e) {
					e.printStackTrace();
				}		
			}

			if(!leffEndTime.equals("")){			
				try {
					Date date = new SimpleDateFormat("yyyy-MM-dd").parse( leffEndTime.trim());
					oEmployee.setEffectiveEndDate(new java.sql.Date(date.getTime()));
				} catch (ParseException e) {
					e.printStackTrace();
				}		
			}
			
			
			
			
			
			if(!lcertificateType.equals("")){
				oEmployee.setCertificateTypeDicItem(dataDicItemMap.get((String) CommonHelper.getMapFirstKeyByValue(certificateTypeMap, lcertificateType.trim())));
			}
			if(!lcertificateNum.equals("")){
				oEmployee.setCertificateNumber( lcertificateNum.trim());
			}
			if(!lofficePhone.equals("")){
				oEmployee.setOfficePhone( lofficePhone.trim());
			}
			if(!lphone.equals("")){
				oEmployee.setPhone(lphone.trim());
			}
			if(!lemail.equals("")){
				oEmployee.setEmail( lemail.trim());
			}
			if(!lhomeaddress.equals("")){
				oEmployee.setHomeaddress(lhomeaddress.trim());
			}

			oEmployee.setName(lname.trim());
			if(isAdd || !(lpwd.trim().toString().equals(Employee_enum._Default_8bit_PWD.toString()))){//添加用户或更改密码时，需要重新设置密码
				oEmployee.setPassword(lpwd.trim());
			}
			oEmployee.setUserName(luserName.trim());


			if (isAdd) {				 
				oCompany.getEmployeeAllList().add(oEmployee);
				employeeDao.save(oEmployee);								
			} else {			
				employeeDao.update(oEmployee);						
			}
			
			if(isAdd){//添加访客，也需要更新表
				this.getMediator().updateEmployeeNsate(employeeDao.getSession(), oEmployee.getId());
			}

		}
		//循环结束后统一更新缓存
		if(isChangeCache){//重构权限缓存
			mediator.reBuildAllAuthorityCache();//重新构造缓存	
		}
	
	} catch (Exception e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		return OperResult.CreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_1473")+"");
	}

	return 	 OperResult.CreateResult(OperResult.Success, ""+LangHelper.getMessage("auto_1474")+"");
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public ResponseEntity<byte[]> exportVisitorsDataFile(HttpServletRequest request) throws IOException {
	//1:读取数据库中的数据库	
	List<Employee> oEmployeetList =new ArrayList<Employee>();
	queryEmployeeInner(oEmployeetList,request);
	
	//查询证件类型Map
	Map  certificateTypeMap =new HashMap();//记录用户的code和String
	
	DataDictionaryClass certificateClass=	dao.findById(EmployeePeopleMsgDic_enum.OrgCertificateTypeID.toString(), DataDictionaryClass.class);
	List<DataDictionaryItem>	cList=new ArrayList<DataDictionaryItem>(); 
	certificateClass.getAllChild(cList);
	for(DataDictionaryItem item : cList){
		certificateTypeMap.put(item.getId(), LangHelper.getMessage(request, item.getName()).equals(item.getName())? item.getName(): LangHelper.getMessage(request, item.getName()));
	}
	
	
	//2:转化数据格式
	List<List<Object>> list = new ArrayList<List<Object>>();
	for(Employee emp: oEmployeetList){
		if(emp.getDepartment() == null){//管理员账号，不可导出
			continue;
		}
		List<Object> li = new ArrayList<Object>();
		//设置每行数据
		//编号
		if(emp.getCode() == null){
			return null;
		}
		li.add(emp.getCode());		
		//姓名
		if(emp.getName() == null){
			return null;
		}
		li.add(emp.getName());			
		//登录账号
		if(emp.getUserName() == null){
			return null;
		}
		li.add(emp.getUserName());			
		//登录密码	       	
		if(emp.getPassword() == null){
			return null;
		}
		//li.add(emp.getPassword());
		li.add(Employee_enum._Default_8bit_PWD.toString());
		//性别
		if(emp.getnSex() == null){
			li.add("");
		}else{
		    li.add(emp.getnSex().equals(EmployeeSex.MAN)? LangHelper.getMessage("1000_man"): LangHelper.getMessage("1000_woman"));		
		}
		//出生年月
		if(emp.getSmBirthDate() == null){
			li.add("");
		}else{
		    li.add(new SimpleDateFormat("yyyy-M").format(emp.getSmBirthDate()));		
		}
		//身份生效时间
		if(emp.getEffectiveStartDate() == null){
			li.add("");
		}else{
		    li.add(new SimpleDateFormat("yyyy-MM-dd").format(emp.getEffectiveStartDate()));		
		}
		
		//身份失效时间
		if(emp.getEffectiveEndDate() == null){
			li.add("");
		}else{
			li.add(new SimpleDateFormat("yyyy-MM-dd").format(emp.getEffectiveEndDate()));		
		}

		//所属公司
		if(emp.getDepartment() == null){
			li.add("");
		}else{
			li.add(emp.getDepartment().getCode() + ":"+emp.getDepartment().getName());		
		}
		
		 
		//证件类型
	    if(emp.getCertificateTypeDicItem() == null){
	    	li.add("");
		}else{
		    li.add(certificateTypeMap.containsKey(emp.getCertificateTypeDicItem().getId()) ? certificateTypeMap.get(emp.getCertificateTypeDicItem().getId()) : "");		
		}
		//证件号
	    if(emp.getCertificateNumber() == null){
	    	li.add("");
		}else{
		    li.add(emp.getCertificateNumber());		
		}
	  
		//办公电话
	    if(emp.getOfficePhone() == null){
	    	li.add("");
		}else{
		    li.add(emp.getOfficePhone());		
		}
		//手机号码
		if(emp.getPhone() == null){
			li.add("");
		}else{
		    li.add(emp.getPhone());		
		}
		//邮件
		if(emp.getEmail() == null){
			li.add("");
		}else{
		    li.add(emp.getEmail());		
		}
		//家庭住址
		if(emp.getHomeaddress() == null){
			li.add("");
		}else{
		    li.add(emp.getHomeaddress());		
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
	String fileName="visitor_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
	String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
public JSONObject appBasicConfiguration(HttpServletRequest request) {
	JSONObject config=new JSONObject();
	
	String serverPath=CommonHelper.getServerScheme(request)+"://"+GlobalInfo.getMobileUrl();

	JSONObject resultObject=new JSONObject();
	config.put("msg",  "success");
	config.put("result", resultObject);
	config.put("code",  0 );
	JSONObject dataObject=new JSONObject();
	resultObject.put("data", dataObject);
	JSONObject responseObject=new JSONObject();
	dataObject.put("appModuleStyleResponse", responseObject);
	responseObject.put("indexType", 2);
	responseObject.put("indexPage", true);
	responseObject.put("myCenterPage",false);
	responseObject.put("indexURL", serverPath+"/mainFrame/trainApp/index.html#/learn");
	return config;
}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject login_app(HttpServletRequest request,Map<String,Object> userInfo){
	
	String uName=CommonHelper.decryptStr(userInfo.get("userName").toString());
	String pWord=CommonHelper.decryptStr(userInfo.get("password").toString());

	JSONObject ret = new JSONObject();
	ret.put("msg", "success");
	ret.put("code",  0 );

	String CheckResult = CheckUserInfo(uName, pWord,true);
			
	if(CheckResult != null   ) {

		JSONObject param = JSONObject.parseObject(CheckResult); 
		 
		String locked = param.getString("locked");
		if(StringUtils.isNotEmpty(locked)&& locked.equals("1")) {//锁定状态
			return param;
		}
			
		String strKey = param.getString("token") ;
		
		redisStringUtil.set(strKey, param.toJSONString(), RedisUtilBase.ONEWEEK);
		GlobalInfo.updateThreadLocal(param);
		
		JSONObject jsonObject = new JSONObject();
		
		if(!CommonHelper.lockLogin(redisStringUtil, jsonObject,CommonHelper.getIpAddr(request)))
		{
			ret.put("msg",jsonObject.getString("msg"));
			ret.put("code",  1003 ); 
			return ret;
		}
		
		 
		if (!CommonHelper.hasDogAuth(redisStringUtil, true, new JSONObject())) {
			ret.put("msg", LangHelper.getMessage("z_1127"));
			ret.put("code",  1003 );
			return ret;
		}
		
		String serverPath=GlobalInfo.getMobileUrl();
		if(!serverPath.startsWith("http")) {
			serverPath="http://"+serverPath;
		}
		
		JSONObject result = new JSONObject();
		
		result.put("lastOperaTime", new Date().getTime());
		ret.put("result", result);
		
		JSONObject data = new JSONObject();
		result.put("data", data);
		
		JSONObject company = new JSONObject();
		company.put("address", "<null>");
		company.put("code", "<null>");
		company.put("email","<null>");
		company.put("fax", "<null>");
		company.put("id",21148);
		company.put("name","");
		company.put("phoneNum", "<null>");
		company.put("postcode", "<null>");
		company.put("remarks", "<null>");
		company.put("shortName", "<null>");
		company.put("website","<null>");
	    
		data.put("company",company);
		data.put("version","1.0.0");
		
		//下方菜单栏
		JSONArray tms=new JSONArray();
		data.put("tabbarModules", tms);
		
//		JSONObject tabItem = new JSONObject();
//		tabItem.put("id", 4_0);
//		tabItem.put("orders","1");
//		tabItem.put("name", "我的学习");
//		tabItem.put("position","bottom");
//		tabItem.put("normalLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("activeLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("url", serverPath+"/mainFrame/trainApp/index.html#/learn");
//		tms.add(tabItem);
//
//		tabItem = new JSONObject();
//		tabItem.put("id", 4_1);
//		tabItem.put("orders","2");
//		tabItem.put("name", "学习中心");
//		tabItem.put("position","bottom");
//		tabItem.put("normalLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("activeLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("url", serverPath+"/mainFrame/trainApp/index.html#/center");
//		tms.add(tabItem);
//		tabItem = new JSONObject();
//		tabItem.put("id", 4_2);
//
//		tabItem.put("orders","3");
//		tabItem.put("name", "工作台");
//		tabItem.put("position","bottom");
//		tabItem.put("normalLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("activeLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
//		tabItem.put("url", serverPath+"/mainFrame/trainApp/index.html#/application"); 
//		tms.add(tabItem);
		
		//模块
		JSONArray modules = new JSONArray();
		data.put("modules", modules);

		JSONObject item = new JSONObject();
		modules.add(item);

		item.put("id", 13);
		item.put("name_cn", LangHelper.getMessage("3000_77"));
		item.put("name",  LangHelper.getMessage("3000_77"));
		item.put("orders", "2");
		item.put("position","home");
		item.put("name_us", "My Learning");
		item.put("normalLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("activeLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("url", serverPath+"/mainFrame/trainApp/index.html#/learn");
		
		item=new JSONObject();
		modules.add(item);

		item.put("id", 14);
		item.put("name_cn",  LangHelper.getMessage("3000_75"));
		item.put("name",  LangHelper.getMessage("3000_75"));
		item.put("orders", "3");
		item.put("position","home");
		item.put("name_us", "Work Center");
		item.put("normalLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("activeLogoUrl",serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("url", serverPath+"/mainFrame/trainApp/index.html#/center");
		
		item=new JSONObject();
		modules.add(item);

		item.put("id", 15);
		item.put("name_cn",LangHelper.getMessage("z_0780"));
		item.put("name", LangHelper.getMessage("z_0780"));
		item.put("orders","4");
		item.put("position","home");
		item.put("name_us", "Application");
		item.put("normalLogoUrl", serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("activeLogoUrl", serverPath+"/mainFrame/trainApp/logo192.png");
		item.put("url",serverPath+"/mainFrame/trainApp/index.html#/application");
		
		JSONObject staffInfo = new JSONObject();
		staffInfo.put("post", "");
		staffInfo.put("dept", "");
		
		data.put("staffInfo", staffInfo);
		//token生成
		//String token=TokenUtil.getToken(GlobalInfo.getUserInfo());

		//当前后端采用session方式保存用户信息
		data.put("token", param.getString("token"));
		data.put("refreshToken", param.getString("token"));
		data.put("UserId", param.getString("UserId"));
		
		//refreshToken生成,用于登录失败后更新token
		//String refreshToken=TokenUtil.getToken(GlobalInfo.getUserInfo());
		//data.put("refreshToken", refreshToken);

		ActiveEmployee activeEmployee;
		List<ActiveEmployee> activeEmployeeList = dao.findByHQL("from ActiveEmployee where employee.id = \'" + param.getString("userId") + "\'", ActiveEmployee.class);
		if (activeEmployeeList.isEmpty()) {
			activeEmployee = new ActiveEmployee();
			activeEmployee.setId(UUID.randomUUID().toString());
			activeEmployee.setEmployee(dao.findById(param.getString("userId"), Employee.class));
			dao.save(activeEmployee);
		} else {
			activeEmployee = activeEmployeeList.get(0);
		}
		activeEmployee.setLoginTime(new Date());
	}else {
		ret.put("msg", LangHelper.getMessage("z_0781"));
		ret.put("code",  1003 );
	}
	
	return ret;
}
public JSONObject loginOut_app(HttpServletRequest request){

	JSONObject ret = new JSONObject();
	ret.put("msg", "success");
	ret.put("code",  0 );
	
	CommonHelper.unlockLogin(redisStringUtil, CommonHelper.getIpAddr(request) ); 
		
		 
		 	
	
	
	return ret;
}
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONArray queryCompanyByName(String name) {
	JSONArray ret = new JSONArray();
	if (name == null || name.isEmpty()) {
		return ret;
	}
	String[] filterEmployeeAry = name.split("\\,");
	String filterCmd = "";
	for (String iter : filterEmployeeAry) {
		String[] split=iter.split(":");//传递过来的值是编号:名称格式
		iter=split.length > 0 ?split[split.length -1] : iter;
		if (filterCmd == "") {
			filterCmd = " E.department.name like \'%" + iter + "%\' ";
		} else {
			filterCmd += " or E.department.name like \'%" + iter + "%\' ";
		}
	}
	List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where E.class=Visitor and (" + filterCmd+")");
	for (Employee iter : oEmployeeList) {
		JSONObject temp = new JSONObject();
		temp.put("id", iter.getId());
		ret.add(temp);
	}
	return ret;
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONArray queryVisitorByName(String name) {
	JSONArray ret = new JSONArray();
	if (name == null || name.isEmpty()) {
		return ret;
	}
	String[] filterEmployeeAry = name.split("\\,");
	String filterCmd = "";
	for (String iter : filterEmployeeAry) {
		if (filterCmd == "") {
			filterCmd = " E.name like \'%" + iter + "%\' ";
		} else {
			filterCmd += " or E.name like \'%" + iter + "%\' ";
		}
	}
	List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where  E.class= Visitor and (" + filterCmd+")");
	for (Employee iter : oEmployeeList) {
		JSONObject temp = new JSONObject();
		temp.put("id", iter.getId());
		ret.add(temp);
	}
	return ret;
}
/**学历学位申请人权限查询
 * @param request
 * @return
 */
public JSONObject checkDegreeApplyMemberAuth(HttpServletRequest request) {
	
	JSONObject jsonObject=new JSONObject();
	String userid=request.getParameter("id");
	Employee user=dao.findById(userid, Employee.class);
	if(!mediator.hasAuthority("2000ApplyADIForm-v1")) {
		if(!userid.equals(GlobalInfo.getUserInfo())){
			
			return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("0000_permission")+","+LangHelper.getMessage("auto_1514")+"");
		}
		return OperResult.CreateResult(OperResult.Success, "");
	}
	ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();
	this.mediator.getAuthorityInfo("2000ApplyADIForm-v1", oParamList);
	Set<String> params=new HashSet<>();
	if(oParamList.size()==0) {
		
		return OperResult.onlyCreateResult(OperResult.Success, "");
	}
	for (int i = 0; i < oParamList.size(); ++i) {
		JSONArray oAry = JSONArray.parseArray((String) oParamList.get(i).get("data"));
		if(oAry!=null&&oAry.size()>0) {
			String id="";
			for (int j = 0; j < oAry.size(); ++j) {
				JSONObject oTemp = oAry.getJSONObject(j);
				params.add(oTemp.getString("id"));
			}
		}
	}
	if (!params.contains(user.getDepartment().getId())) {
		
		return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("0000_permission")+"");
	}
	return OperResult.onlyCreateResult(OperResult.Success, "");
}

/**
 * 获取当前用户的相关信息
 * @param request
 * @return
 */
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject getCurrentUserInfor(HttpServletRequest request) {
	JSONObject ret = new JSONObject();

	String userID=GlobalInfo.getUserInfo();//获取当前用户的id
	Employee employee=employeeDao.findById(userID);
	ret.put("userID", employee.getId());
	ret.put("userName", employee.getName());
	if( employee.getDepartment() != null){
		ret.put("DepartID", employee.getDepartment().getId());
		ret.put("DepartName", employee.getDepartment().getName());
	}
	
	ret.put("ucode",  employee.getDepartment() == null ? GlobalInfo.getAdminName() : employee.getCode());	
	ret.put("needMark", GlobalInfo.getDownLoadWatermark()); 	
	
	ret.put("userInfoToken", TokenUtil.getToken());
	return ret;
}

/**
 * 查询部门（包含部门下的子部门和人员的信息）
 * @param request
 * @return
 */
@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject queryDepWithEmpById(HttpServletRequest request) {
	boolean isCompany=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isCompany");
	boolean isVisitor=request.getParameter("fromVisitor") != null && request.getParameter("fromVisitor").equals("isVisitor");
	String depIDStr=request.getParameter("id") !=null && !request.getParameter("id").isEmpty() ? "D.id ='"+request.getParameter("id")+"'" : "D.parent is null";
	String hqlStr="";
	if(isCompany){
		hqlStr="from Department as D where  D.class=CompanyOrg and "+depIDStr;
	}else if(isVisitor){
		hqlStr="from Department as D where  D.class=VisitorCompany and "+depIDStr;
	}else{
		hqlStr="from Department as D where  D.class=Department and "+depIDStr;
	}

	return dao.findByHQL(hqlStr, Department.class).get(0).getTreeWithEmployeeJson(request);
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject getUserInfoByToken(HttpServletRequest request) {
	
	JSONObject ret = new JSONObject();
	String userID= TokenUtil.getTokenUserId();//获取当前用户的id
	Employee employee=employeeDao.findById(userID);
	if(employee != null){
		ret.put("userName", employee.getName());
		ret.put("dept", employee.getDepartment() == null? "" : employee.getDepartment().getName());
		ret.put("deptid", employee.getDepartment() == null? "" : employee.getDepartment().getId());
		ret.put("post", employee.getQuarters() == null? "" :  employee.getQuarters().getName());
		ret.put("postid", employee.getQuarters() == null? "" :  employee.getQuarters().getId());		
		ret.put("token", TokenUtil.getToken());
	}
	return ret;
}
 
public RedisStringUtil getRedisStringUtil() {
	return redisStringUtil;
}
public void setRedisStringUtil(RedisStringUtil redisStringUtil) {
	this.redisStringUtil = redisStringUtil;
}
 


public JSONObject queryAppVersion(HttpServletRequest request, Map<String, Object> paramInfo) {
 
 
	JSONObject ret = new JSONObject();
	ret.put("msg", "success");
	ret.put("code",  0 );
	JSONObject resultObj = new JSONObject();
	ret.put("result", resultObj);
 	JSONObject dataObj = new JSONObject();
	resultObj.put("data", dataObj);
	
	String appVersion= GlobalInfo.getLatestAppVersion();
	dataObj.put("latestAppVersion", appVersion != null ? appVersion : "");
	dataObj.put("lowestAppVersion", "1.0.0");
	dataObj.put("updateInfo", "Version 1.2.0");
	
	String deviceType=paramInfo.get("deviceType") != null && !paramInfo.get("deviceType").toString().isEmpty() ? paramInfo.get("deviceType").toString() : "";
	String updateUrl="";
	if(deviceType.equals("IOS")){
    	updateUrl=GlobalInfo.getIOSUpdateAndress();
    }else if(deviceType.equals("ANDROID")){
    	updateUrl = GlobalInfo.getAndroidUpdateAndress();
    }
	dataObj.put("updateUrl", updateUrl);
 	
	return ret;
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject addOrEditHonor(HttpServletRequest request) {
	JSONObject data = JSONObject.parseObject(request.getParameter("data"));
	Employee oEmployee = employeeDao.findById(data.getString("id"));

	Honor oHonor=new Honor();
	boolean needUpdate= false;
	if(data.getString("honorid") != null && !data.getString("honorid").isEmpty()){
		oHonor = dao.findById(data.getString("honorid"), Honor.class);
		if(oHonor != null){
			needUpdate =true;
		}
	}else{
		oHonor.setId(UUID.randomUUID().toString());
		oHonor.setOwner(oEmployee);
		dao.save(oHonor);
	}

	//比较文件fileID来判断是否删除原来的荣誉证书文件
	String fileId= data.getString("fileID") != null && !data.getString("fileID").isEmpty() ? data.getString("fileID") : "";
	if(needUpdate && ( fileId.isEmpty() &&  oHonor.getHonorCef() != null || !fileId.isEmpty() &&  
			oHonor.getHonorCef() != null && !oHonor.getHonorCef().getId().equals(fileId))){
		EmployeeCef  cef= oHonor.getHonorCef();
		cef.deleteStorageFile(request);
		oHonor.setHonorCef(null);
		dao.delete(cef);
	}


	oHonor.setHonerName(data.getString("name"));
	try {
		oHonor.setHonerTime(CommonHelper.PaserToTimestammp(data.getString("time"), "yyyy-M-d"));
	} catch (ParseException e) {
		e.printStackTrace();
	}
	oHonor.setHonerLevelDicItem(dao.findById(data.getString("level"),DataDictionaryItem.class));
	oHonor.setIssuer(data.getString("issuer"));
	oHonor.setCefNumber(data.getString("number"));

	if(data.getString("year") != null && !data.getString("year").isEmpty()){
		try {
			oHonor.setHonorYear(CommonHelper.PaserToTimestammp(data.getString("year"), "yyyy"));
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}
	if(!fileId.isEmpty() && ( oHonor.getHonorCef() == null || !oHonor.getHonorCef().getId().equals(fileId))){
				
		//将荣誉证书文件从临时目录复制到保存目录
		EmployeeCef cef=dao.findById(data.getString("fileID"), EmployeeCef.class);
		if(cef != null){
			String realPath =  GlobalInfo.getUploadPath();//资源上传路径
			File source=new File(realPath,cef.getFilePath());

			String filePath="";
			try {
//				filePath=CommonHelper.copyFile(source,realPath+"/"+FileDirectory_Enum.uploadCefFilePath);
				 filePath= DistributionBaseMgr.copyFile(cef.getFilePath(), FileDirectory_Enum.uploadCefFilePath.toString());

			} catch (IOException e) {
			}
			int index=filePath.indexOf(FileDirectory_Enum.uploadCefFilePath.toString())-1;
			if(index >= 0){
				String newPath=filePath.substring(index);
				cef.setFilePath(newPath);
			}							

			oHonor.setHonorCef(cef);		

		}		

	}
	if(!needUpdate){
		oEmployee.getHonorSet().add(oHonor);
	}

	return OperResult.CreateResult(OperResult.Success);

}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject uploadEmployeeSignature(HttpServletRequest request, MultipartFile fromFile) {
	
	{
	String strKey = request.getParameter("token");
	String ret = this.redisStringUtil.get(strKey);
	

			if (ret != null) {
				JSONObject param = JSONObject.parseObject(ret);
				GlobalInfo.updateThreadLocal(param);

			}
	
	}
	
	String pwd =request.getParameter("pwd") != null  ?  request.getParameter("pwd").toString() : "" ;//密码
	
	Employee oEmployee = this.employeeDao.findById( GlobalInfo.getUserInfo() );	 
	
	if(!pwd.equals(oEmployee.getPassword())){
		return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("z_0241") );
	}

	String filePath=oEmployee.getSignImgServerPath() != null ? oEmployee.getSignImgServerPath() : "";
	
	if(fromFile!=null) {

		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();		
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
		if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1437")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684"));
		}	
		
		// 设置文件上传路径
		filePath ="/"+FileDirectory_Enum.employeesSignatruePath.toString()+"/"+UUID.randomUUID().toString()+fileSuffix;//相对路径	
		try {
			DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	
			oEmployee.setSignImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			oEmployee.setModifySignImgTime(CommonHelper.getNew());
		} catch (IOException e) {
			e.printStackTrace();
			filePath="";
		}
	}
	JSONObject signFilePath=new JSONObject();
	signFilePath.put("signUrl", filePath);
	
	return OperResult.onlyCreateResult(OperResult.Success,signFilePath );	
}


public JSONObject queryEmployeSignatrue(HttpServletRequest request) {

	Employee oEmployee = this.employeeDao.findById( GlobalInfo.getUserInfo() );	 
	String filePath= "";
	JSONObject signFilePath=new JSONObject();
	
	if (oEmployee.getSignImgServerPath() != null)  {				
		filePath = DistributionBaseMgr.getPreViewUrl(request, oEmployee.getSignImgServerPath()) ;	 
	}
	signFilePath.put("signUrl", filePath);
	
	
	return OperResult.onlyCreateResult(OperResult.Success,signFilePath );	
}

public Integer queryAllEmployeSignatrueInner(List<Employee> employeeSourceList,HttpServletRequest request) {
	int nTotalCount = 0;
	int nRowsCount = TableHelper.parseRows(request);
	int nStartIndex = TableHelper.parseStartIndex(request );

	List<String> oFitlerList = new ArrayList<String>();

	oFitlerList.add("E.class = Employee");

	oFitlerList.add("E.signImgServerPath  is not null ");

	if (request.getParameter("code") != null && !request.getParameter("code").isEmpty()) {
		oFitlerList.add("E.code like \'%" + request.getParameter("code") + "%\'");
	}
	if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
		oFitlerList.add("E.name like \'%" + request.getParameter("name") + "%\'");
	}
	if(request.getParameter("departName")!= null && !request.getParameter("departName").isEmpty()) {
		oFitlerList.add("E.department.name like \'%" + request.getParameter("departName") + "%\'");
	}
	
	if(request.getParameter("quarters")!= null && !request.getParameter("quarters").isEmpty()) {
		oFitlerList.add("E.quarters.name like \'%" + request.getParameter("quarters") + "%\'");
	}
	
	if(request.getParameter("startTime")!= null && !request.getParameter("startTime").isEmpty()) {
		oFitlerList.add("E.modifySignImgTime >=\'" + request.getParameter("startTime") + "\'");
	}
	
	if(request.getParameter("endTime")!= null && !request.getParameter("endTime").isEmpty()) {
		
		String end= request.getParameter("endTime");
		if(end!=null&&end.length()>2) {
			try {
				Timestamp endTime=new Timestamp(new SimpleDateFormat("yyyy-MM-dd").parse(end).getTime());
				Timestamp endStamp=CommonHelper.getZeroTimeStamp(endTime,-1);
									
    			oFitlerList.add(" E.modifySignImgTime < \'" + endStamp +"\'" );
					

			} catch (ParseException e) {	
				e.printStackTrace();
			}
			
		}
		
		
		
	}
 
	//权限参数判断过滤人员
	if(request.getParameter("authType")!=null&&!request.getParameter("authType").isEmpty()){
		String strtemp = "";
		Set<String> params=new HashSet<>();
		ArrayList<JSONObject> oParamList = new ArrayList<JSONObject>();

		Set<String> employeeIDSet = new HashSet<String>();
		Set<String> depIDSet = new HashSet<String>();
		Boolean isAll =   this.mediator.getAuthorityRangeInfo(request.getParameter("authType") ,
				employeeIDSet,
				depIDSet 
				); 


		if(!isAll)
		{
			String strTemp = "";

			String strFilterEmployee =  CommonHelper.joinSetToString(employeeIDSet, ",");
			String strFilterDep =  CommonHelper.joinSetToString(depIDSet, ",");
			if(!strFilterEmployee.isEmpty())
			{
				strFilterEmployee = "E.id in ("+strFilterEmployee+")";
			}
			if(!strFilterDep.isEmpty())
			{
				strFilterDep = "E.department.id  in ("+strFilterDep+")";
			}

			if(!strFilterEmployee.isEmpty() || !strFilterDep.isEmpty())
			{
				oFitlerList.add(TableHelper.buildOrfilter(strFilterEmployee, strFilterDep));
			}

		}
	}

	String order = "";
	oFitlerList.add("E.department is not null");
	

	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
		order = " order by E.name " + request.getParameter("sord");
	}
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("code")) {
		order = " order by E.code " + request.getParameter("sord");
	}
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("dep")) {
		order = " order by E.department.name " + request.getParameter("sord");
	}
  
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("quarters")) {
		order = " order by E.quarters.name " + request.getParameter("sord");
	}
	 
	if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("updatetime")) {
		order = " order by E.modifySignImgTime " + request.getParameter("sord");
	}

	List<Employee> oEmployeeList = employeeDao.findByHQL(
			"from Employee as E " + TableHelper.buildfilter(oFitlerList, true) + order);

	int total=0;
	List<Employee> oEList = 	new ArrayList<Employee>();
	for (Employee iter : oEmployeeList) {
		total++;
		oEList.add(iter);
	}
	//过滤开始页面和结束页面
	for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < oEList.size(); ++i) {
		employeeSourceList.add(oEList.get(i));
	}
	return total;
}



@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject queryAllEmployeSignatrue(HttpServletRequest request) {

	List<Employee> oEmployeeList = new ArrayList<Employee>();
	int total=queryAllEmployeSignatrueInner(oEmployeeList,request);

	DataTable oTable = TableHelper.CreateTable(request);

	for (Employee iter : oEmployeeList) {
		DataRow oRow = oTable.newRow();

		oRow.setValue("id", iter.getId());
		oRow.setValue("name", iter.getName());
		oRow.setValue("code", iter.getCode());
 
		if(iter.getQuarters() != null)
		{
			oRow.setValue("quarters", iter.getQuarters().getName());
			oRow.setValue("quartersid", iter.getQuarters().getId());

		}

		if (iter.getDepartment() != null)  {
			oRow.setValue("dep", iter.getDepartment().getName());
			oRow.setValue("depid", iter.getDepartment().getId());
		}

		if (iter.getModifySignImgTime() != null)  {
			oRow.setValue("updatetime",new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(iter.getModifySignImgTime()));
		}

		if (iter.getSignImgServerPath() != null)  {				
			String strTemp = DistributionBaseMgr.getPreViewUrl(request, iter.getSignImgServerPath()) ;
			if(!strTemp.isEmpty()){//判断文件是否存在
				oRow.setValue("photo",strTemp);	
			}
		}

		oTable.addRow(oRow);
	}
	return TableHelper.createJsonFromTable(request, oTable, total);
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject addOrEditEmployeeSignature(HttpServletRequest request, MultipartFile fromFile) {
	Employee oEmployee = employeeDao.findById(request.getParameter("userID"));
	
	boolean  addSignBool =request.getParameter("operType") != null &&  request.getParameter("operType").equals("add") ;
	
	boolean  canOver = request.getParameter("canOver") != null &&  request.getParameter("canOver").equals("canOver");
	
	
	if(addSignBool && oEmployee.getSignImgServerPath() != null && !canOver) {//添加已经包含签章图片的用户
		
		return OperResult.CreateResult(OperResult.Failed,"needConfirm");
	}
	
	if(fromFile!=null) {

		// 获取上传的原始文件名
		String fileName = fromFile.getOriginalFilename();		
		// 获取文件后缀
		String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());	
		if(!fileSuffix.equalsIgnoreCase(".jpg") && !fileSuffix.equalsIgnoreCase(".gif") && !fileSuffix.equalsIgnoreCase(".png") && !fileSuffix.equalsIgnoreCase(".bmp") ){
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1437")+".jpg,.gif,.png,.bmp"+LangHelper.getMessage("auto_684"));
		}	
		
		// 设置文件上传路径
		String filePath ="/"+ FileDirectory_Enum.employeesSignatruePath +"/"+ UUID.randomUUID() +fileSuffix;//相对路径
		try {
			DistributionBaseMgr.upload(fromFile, filePath);// 写入到文件	
			oEmployee.setSignImgServerPath(filePath);//获取当前文件路径在工程下的相对路径
			oEmployee.setModifySignImgTime(CommonHelper.getNew());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
 
	employeeDao.update(oEmployee);		 
  
	return OperResult.CreateResult(OperResult.Success);
}

public JSONObject delEmployeeSignature(HttpServletRequest request) {

	try (Session oSession = dao.openSession()) {

		Transaction transaction = oSession.beginTransaction();

		JSONObject oRet = new JSONObject();
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids"));
	
		for (int i = 0; i < ids.size(); ++i) {
			Employee oEmployee=dao.findById(oSession, ids.get(i).toString(), Employee.class);
			oEmployee.setSignImgServerPath(null);
		}

		try {
			transaction.commit();
		} catch (Exception ep) {
			transaction.rollback();

			return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
		}
	}catch (Exception ep) {
		ep.printStackTrace();
	}

	return OperResult.CreateResult(OperResult.Success);
}

public ResponseEntity<byte[]> downloadSignModule(HttpServletRequest request) throws IOException {		
	ServletContext servletContext = request.getServletContext();
	String fileName="signatures_import"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
	String realPath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
	HttpHeaders headers = new HttpHeaders();
	File file = new File(realPath);
	headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
	headers.setContentDispositionFormData("attachment", fileName);    
	return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.CREATED);
}

@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
public JSONObject importSignsDataFile(MultipartFile fromFile, HttpServletRequest request) {

	// 获取上传的原始文件名
	String fileName = fromFile.getOriginalFilename();
	// 设置文件上传路径
	String filePath =GlobalInfo.getImportEmployeesFilePath();//获取文件的上传目录
	// 获取文件后缀
	String fileSuffix = fileName.substring(fileName.lastIndexOf("."));
	if(!fileSuffix.equals(".xls") && !fileSuffix.equals(".xlsx")){
		return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1447")+"xls"+LangHelper.getMessage("auto_1448")+"xlsx"+LangHelper.getMessage("auto_684"));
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
		list = ImportExcelUtil.getBankListByExcel_Attachment(inputStream, fileName, 0,0);

		if(list.size() == 0){
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1449"));
		}

		//读取完后删除文件
		try{
			File destFile =new File(filePath, fileName);
			destFile.delete();
		}catch(Exception e){
			e.printStackTrace();
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1450"));
		}			

		//提前查询出Map减少读取数据库次数,检测表格数据必填的有效性验证，检测上级部门编号是否有效（数据库中没有，检查表格中是否存在）。错误信息提示行列位置和错误的值
		Map<String,Employee>  employeesMap =new HashMap<String,Employee>();//记录用户的code和Employee对象			
		List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where E.class=Employee");
		for(Employee emp : oEmployeeList){
			employeesMap.put(emp.getCode(), emp);
		}

		Map<String,String> checkedCodeMap=new HashMap<String,String>();//记录检测的编号
		String errorMsg="";//记录错误信息
		String rowErrorMsg="";//记录每行的错误信息提示
		for(int i = 0; i< list.size();i++) {		
			rowErrorMsg="";
			//获取每行数据
			String lpicture="";//签名图片
			String lcode="";//人员编码
 			try{

 				lpicture=list.get(i).size() >0 ? list.get(i).get(0).toString().trim() : "";
 				lcode=list.get(i).size() >1 ? list.get(i).get(1).toString().trim() : "";
				//判断必填项是否有效，若无效则退出流程
				if( lpicture.isEmpty() || lcode.isEmpty()){
					rowErrorMsg+= LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1453")+";&nbsp;&nbsp;";
				}
			}catch(Exception e){
				e.printStackTrace();
				rowErrorMsg+= LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":"+LangHelper.getMessage("auto_1454")+";&nbsp;&nbsp;";
				errorMsg+="<p>"+rowErrorMsg+"</p>";
				continue;
			}

			if(lpicture == null || lpicture.isEmpty()){
				rowErrorMsg += LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("z_0243")+"</span>;&nbsp;&nbsp;";
			}
			if(lcode == null || lcode.isEmpty()){
				rowErrorMsg += LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_638")+"</span>"+LangHelper.getMessage("auto_1456")+";&nbsp;&nbsp;";
			}else if(checkedCodeMap.containsKey(lcode)){//检测编号是否已填写
				rowErrorMsg += LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_638")+"</span>"+LangHelper.getMessage("auto_1462")+";&nbsp;&nbsp;";
			}else{
				if(employeesMap.containsKey(lcode)){
					checkedCodeMap.put(lcode.trim(), "checkedDepCodeMap");	
				}else{
					rowErrorMsg += LangHelper.getMessage("auto_1451")+(i+3)+LangHelper.getMessage("auto_1452")+":<span style='color:#FF0000;font-weight:bold;'>"+LangHelper.getMessage("auto_638")+":"+lcode+"</span>"+LangHelper.getMessage("auto_680")+";&nbsp;&nbsp;";
				}
			}		

			if(!rowErrorMsg.equals("")){//行信息不为空则将信息添加到段落
				errorMsg+="<p>"+rowErrorMsg+"</p>";
			}
		}
		if(!errorMsg.equals("")){
			return OperResult.CreateResult(OperResult.Failed, "<p><span style='font-weight:bold;'>"+LangHelper.getMessage("auto_1472")+"</span></p>"+errorMsg);//all  line
		}
		
		Timestamp currentTime= CommonHelper.getNew();
		for(int i = 0; i< list.size();i++) {		

			//获取每行数据
 			String lcode=list.get(i).get(1).toString().trim();//人员编码
 
			Employee oEmployee =employeesMap.get(lcode);
			
			byte[] bytes=(byte[])list.get(i).get(0);
			
			String path= "/"+ FileDirectory_Enum.employeesSignatruePath +  "/"+"upload"+ "/"+ UUID.randomUUID();
			String signImgServerPath=DistributionBaseMgr.upload(bytes,path);
			oEmployee.setSignImgServerPath(signImgServerPath);
			oEmployee.setModifySignImgTime(currentTime);
		 		
		}
		//循环结束后统一更新缓存
		//	mediator.reBuildAllAuthorityCache();//重新构造缓存			
	} catch (Exception e) {
		e.printStackTrace();
		return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1473"));
	}
	return 	 OperResult.CreateResult(OperResult.Success, LangHelper.getMessage("auto_1474"));

}

	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public ResponseEntity<byte[]> exportSignsDataFile(HttpServletRequest request) throws IOException{		
		
		List<Employee> oEmployeetList =new ArrayList<Employee>();
		queryAllEmployeSignatrueInner(oEmployeetList, request);
		
		//2:转化数据格式
		List<List<Object>> list = new ArrayList<List<Object>>();
		for(Employee emp: oEmployeetList){
			if(emp.getDepartment() == null){//管理员账号，不可导出
				continue;
			}
			List<Object> li = new ArrayList<Object>();
			//设置每行数据
	
			InputStream inStream=null;
	 		if(emp.getSignImgServerPath() !=null) {
				InputStream stream=DistributionBaseMgr.getFileInputStream(emp.getSignImgServerPath());
				inStream=stream;
			}
			li.add(inStream);
			
			//编号
			li.add(emp.getCode());		
			//姓名
			li.add(emp.getName());
			//部门
			li.add(emp.getDepartment().getCode()+":"+emp.getDepartment().getName());		
			//职位		
			li.add(emp.getQuarters().getCode()+":"+emp.getQuarters().getName());	
		  
		    //签名更新时间
		    if(emp.getModifySignImgTime() == null){
		    	li.add("");
			}else{
			    li.add(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(emp.getModifySignImgTime()));		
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
		String fileName="signatures_export"+CommonHelper.getModuleFileLanguageType(request)+".xlsx";
		String templatePath = servletContext.getRealPath("/organizeWeb/template/"+fileName);//得到文件所在位置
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
	public JSONObject selAntecedents(HttpServletRequest request) {
	
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		String empid=request.getParameter("id");
		
		List<Antecedents> ants = dao.findPartPageByHQL(dao.getSession(),"from Antecedents where employee.id=?0",Antecedents.class,nStartIndex, nRowsCount,empid);
	
		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from Antecedents as E where E.employee.id=\'"+empid+"\'").toString());
	
		
		for (Antecedents iter : ants) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getEmployee().getName());		
			oRow.setValue("depart", iter.getDepart().getName());
			oRow.setValue("quater", iter.getQuarters().getName());
			oRow.setValue("pastAntes", iter.getPastAnte()!=null?iter.getPastAnte().getAntesDetail():"");
			oRow.setValue("time", new SimpleDateFormat("yyyy-MM-dd").format(new Date(iter.getTime().getTime())));	
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		 
	
	}
	
	/**
	 * 零点调度，不需要考虑事件丢失，采用scheduled
	 * {
			    "code": 200,
			    "data": [
			        {
			            "staffCode": "wy",						人员编码
			            "certClassName": "人员资质",				资质分类名称
			            "reviewDate": "2022-07-01",				复审日期
			            "reviewRemindDate": "2022-07-01",			复审提醒日期
			            "certName": "test",						资质名称
			            "validDate": "2022-07-02",					有效日期
			            "staffName": "王颖",						人员名称
			            "certLvName": "test1",					资质等级名称
			            "remindDate": "2022-07-02",				提醒日期
			            "issueDate": "2022-06-29",					发证日期
			            "certFileNo": "1111",						证书编号
			            "docIds": [								附件id列表
			                2507316572610992            
			]
			        }
			    ],
			    "message": "操作成功"
		}
	 */
//	@Scheduled(cron="0 */1 * * * ?")
	@Transactional
	//测试代码
	public JSONObject scheduleUpdateCERTTest() {
		
		updateCERT();
		return new JSONObject();
	}
	@Transactional
	public JSONObject selCerts(HttpServletRequest request) {
		
		int nTotalCount = 0;
		DataTable oTable = TableHelper.CreateTable(request);
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1)
				* Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));
		
		String empid=request.getParameter("id");
		
		Employee emp=dao.findById(empid, Employee.class);
		
		if(emp==null) {
			return new JSONObject();
		}
		
		String code=emp.getCode();
		
		List<Certificate> ants = dao.findPartPageByHQL(dao.getSession(),"from Certificate where staffCode=?0",Certificate.class,nStartIndex, nRowsCount,code);
	
		nTotalCount = Integer.parseInt(dao.findCountByHQL("select count(*) from Certificate as E where E.staffCode=\'"+code+"\'").toString());
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		for (Certificate iter : ants) {
			DataRow oRow = oTable.newRow();
			oRow.setValue("id", iter.getId());
			oRow.setValue("name", iter.getCertName());		
			oRow.setValue("code", iter.getCertFileNo());		
			oRow.setValue("type", iter.getCertClassName());	 	
			oRow.setValue("validDay",iter.getValidDate()!=null?iter.getValidDate().toString():"");		
			oRow.setValue("getDay",iter.getIssueDate()!=null?iter.getIssueDate().toString():"");		
			oRow.setValue("level", iter.getCertLvName());		
			oRow.setValue("operation", "");	
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	}
	public JSONObject getCertsDetail(HttpServletRequest request) {
		
		String id=request.getParameter("id");
		
		Certificate detail=dao.findById(id, Certificate.class);
		
		Set<String> docs=detail.getDocPaths();
		
		Set<String> docid=detail.getDocIds();
		
		JSONObject res=new JSONObject();
		
		JSONArray items=new JSONArray();
		
		int count=1;
		
		for (String str : docs) {
			
			JSONObject item=new JSONObject();
			
			DistributionBaseMgr.download(str);
			
			item.put("url", GlobalInfo.getResourceUrl()+str);
			
			item.put("name", count++);
			
			items.add(item);
		}
		res.put("files",items);
		return res;
	}
	@Scheduled(cron="0 0 1 * * ?")
	@Transactional
	public void scheduleUpdateCERT() {
		updateCERT();
	}
	/**全量更新信息化培训记录--全删全增记录
	 * @param param
	 */
	public void updateCERT() {
		//全量同步
		String url=GlobalInfo.getCertAddress();
		
		if(url.isEmpty()) {
			return;
		}
		
		JSONObject res=HttpRequestUtil.httpGet(url);	
			
		if(res==null) {
			return;
		}	
		if(res.get("data")!=null&&res.getJSONArray("data").size()>0) {
			
			List<Certificate> certs=dao.findByHQL("from Certificate",Certificate.class);
			
			for (Certificate certificate : certs) {
				dao.delete(certificate);
			}
			
			JSONArray datas=res.getJSONArray("data");
			for (Object obj : datas) {
				
				JSONObject data= (JSONObject)obj;
				
				Certificate cert=JSONObject.toJavaObject(data, Certificate.class);
				
				dao.save(cert);
				
				Set<String> ids=cert.getDocIds();
				
				Set<String> paths=new HashSet<String>();
				
				if(ids.size()>0) {
					for (String id : ids) {
						String path=updateCertFile(id);
						if(path!=null) {
							paths.add(path);
						}
					}
				}
				cert.setDocPaths(paths);
				
				dao.save(cert);
			}
		}
		
	}
	public JSONObject fileTest() throws IOException {
		
		File file=new File("C://1.jpg");
		
		JSONObject data=new JSONObject();
		
		data.put("fileName", file.getName());
		
		data.put("content", FileUtils.readFileToByteArray(file));
		
		return data;
	}
	public String updateCertFile(String fileid) {
		
		try {
			//资质信息同步完毕后，抓取文件
			String url=GlobalInfo.getCertFileAddress();
			
			JSONObject res=HttpRequestUtil.httpGet(url+"?linkId="+fileid);
			
			JSONObject data=res.getJSONObject("data");//fileTest();
			
			String fileName=fileid+data.getString("fileName");
			
			byte[] fileBytes=data.getBytes("content");
			
			// 设置文件上传路径
			String filePath =File.separator+ FileDirectory_Enum.uploadCefFilePath;//相对路径
			
			DistributionBaseMgr.deleteFile(filePath+File.separator+fileName);

			return DistributionBaseMgr.uploadbyte2File(fileBytes, filePath,fileName);
			
		} catch (Exception e) {
			
			LOGGER.error(e.getMessage());
		}
		return null;
		
	}
	
	/*注册人员（部门在公司，职务为待定职务）
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject registerEmployee(HttpServletRequest request) {
		if(request.getParameter("userName") == null || request.getParameter("userName").isEmpty() || 
				request.getParameter("password") == null || request.getParameter("password").isEmpty() ) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0495"));
		}

		List<Employee> elist=employeeDao.findByHQL("from Employee as E where ( E.userName =\'" + CommonHelper.decryptStr(request.getParameter("userName")) +"\' ) ");
		if(elist.size()>0) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0515"));
		}
		
		//判断编号是否重复
		/*if(request.getParameter("code") != null) {
			
			String hqlStr="from Employee as E where  E.class= Employee and  E.code=\'"+request.getParameter("code")+"\' ";
			List<Employee> elist2=employeeDao.findByHQL(hqlStr);
			if(elist2.size()>0) {
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1436"));
			}
			
		}*/
		
		
		
		Employee oEmployee = new Employee();
		
		Department oDepartment = null;
		
		String depid = CommonHelper.decryptStr(request.getParameter("depid"));
		
		if(depid != null && !depid.isEmpty()) {
 			oDepartment = this.departmentDao.findById(depid);
		}else {
			oDepartment = dao.findByHQL("from Department as D where D.class=Department  and D.parent is null ",Department.class).get(0);
		}
		if(oDepartment == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0518"));
		}
			
		oEmployee.setDepartment(oDepartment);

//		oEmployee.setCalcDateConstraints( request.getParameter("calcDateConstraints") != null && request.getParameter("calcDateConstraints").equals("1") ? true : false);
		oEmployee.setCalcDateConstraints(true);
		
		boolean isChangeCache=true;//标识是否该重构权限缓存（1：添加用户2：编辑用户更改部门时需要重构权限缓存，3：编辑用户将离职改为在职）
		boolean isStateChange=true;//人员在职状态是否改变

		JSONObject dyDepChange = new JSONObject();

		oEmployee.setnState( EmployeeState.WORK);
		
		String quartersid  = CommonHelper.decryptStr(request.getParameter("quartersid"));
		Quarters quarters = null;
		if(quartersid  != null && !quartersid .isEmpty()) {
			quarters = this.dao.findById(quartersid ,Quarters.class);
		}else {
			quarters = dao.findById(determined_quarter_id, Quarters.class);
		}
		if(quarters == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0519"));
		}
		oEmployee.setQuarters(quarters);
		
		dao.save(oEmployee);
		oEmployee.getQuarters().getEmployeeMapAll().add(oEmployee);

		//关联人员与EmployeePendingSet类
		EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();
		newEmpPendingSet.setEmployee(oEmployee);
		dao.save(newEmpPendingSet);

		oEmployee.setName(CommonHelper.decryptStr(request.getParameter("userName")));
		oEmployee.setPassword(CommonHelper.decryptStr(request.getParameter("password")));
		oEmployee.setUserName(CommonHelper.decryptStr(request.getParameter("userName")));
		oEmployee.setCode(request.getParameter("code"));

		if(oEmployee.getCode() == null || oEmployee.getCode().isEmpty())
		{
			int nCount   =Integer.parseInt ( dao.findCountByHQL("select count(*) from Employee as E ").toString());
			String strNewCode = "";
			
			while(true)
			{ 

				Map<String,String> map=new HashMap<String,String> ();
				map.put("no",String.valueOf(nCount));
				strNewCode =CommonHelper.getCodeFormat(redisStringUtil, SystemCodeType_Enum.EmployeeCode,map,dao,dao.getSession());
				String hqlStr2="select count(*) from Employee as E where  E.class= Employee and  (E.code=\'"+strNewCode	+"\' ) and E.id !=\'" + oEmployee.getId()+"\'";

				if( Integer.parseInt (dao.findCountByHQL(hqlStr2).toString() )==0) {

					break;
				}
				else
				{
					nCount++;
				}
			}

			oEmployee.setCode(strNewCode);
		}
		oDepartment.getEmployeeAllList().add(oEmployee);	
		
		employeeDao.update(oEmployee);		//oEmployee已保存
		
		Antecedents ants=new Antecedents();
		ants.setDepart(oDepartment);
		ants.setEmployee(oEmployee);
	    ants.setQuarters(oEmployee.getQuarters());
		ants.setTime(new Timestamp(System.currentTimeMillis()));
		dao.save(ants);

		mediator.reBuildAllAuthorityCache();//重新构造缓存	
		this.getMediator().updateEmployeeNsate(dao.getSession(),oEmployee.getId());//人员职位状态发生
	
		//构造变更事件
		JSONObject param = new JSONObject();
		param.put("id", oEmployee.getId());
		param.put("name", oEmployee.getName());
		param.put("code", oEmployee.getCode());
		param.put("type", "addEmployee"); 

		this.getMediator().sendEvent(dao.getSession(), param);

		return OperResult.CreateResult(OperResult.Success);
	}
    /**外部人员同步接口--单用户推送
     * @param createEmployee
     * @return    /**{
		    "code":200,
		    "message":"接收成功",
		    "data":[
		        {
		            "uuid":"xxxx-xxxx-xxxx",
		            "thirduuid":"xxx-xxxx-xxxx",
		            "status":"S",
		            "msg":"接收成功"
		        },
		        {
		            "uuid":"xxxx-xxxx-dddd",
		            "thirduuid":"xxx-xxxx-xxxx",
		            "status":"E",
		            "msg":"接收失败,XXXXXXXXX"
		        }
		    ]
		}
     *
     */
    public JSONObject syncMainEmployee(MainDataEmployeeInterface param) {
        
        JSONObject ob=new JSONObject();
        
        try(Session oSession = dao.openSession()){
            
            Transaction transaction = oSession.beginTransaction();

            //增量同步判断是否存在，进行转岗等关联操作
            Department dp=null;
            if(StringUtils.isNotBlank(param.getDepartCode())){
            	dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getDepartCode());
            }
            if(dp == null) {
            	dp=dao.findByHQL("from Department as D where D.class=Department  and D.parent is null", Department.class).get(0);
            }
            
            Quarters quarterItem=null;
            if(StringUtils.isNotBlank(param.getPostCode())) {
            	quarterItem = dao.findByPrimaryParamater(oSession, "from Quarters where code=?0",Quarters.class,param.getPostCode());
            }
            //若当前成员未定岗或无岗位则加入到部门默认岗位中
            if(quarterItem==null) {
            	//加入到默认岗位中
            	quarterItem=dao.findById(oSession,determined_quarter_id,Quarters.class);
            			
            	if(!dp.getWorkOutItemMap().containsKey(determined_quarter_id)) {
            		
            		WorkOutItem oItem = new WorkOutItem();
                	
              	    oItem.setoQuarters(dao.findById(oSession,determined_quarter_id,Quarters.class));
              	   
                    oItem.setNumber(100);

                    oItem.setPrimary(false);
                     
                    oItem.setParent(dp);
                     
                    dp.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
                    
                    dao.save(oSession,oItem);
            	}
            }
            //绑定职务岗位
            Employee e=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.code =?0)",Employee.class,param.getCode());
            
            e=param.createEmployee(e);
             
            e.setQuarters(quarterItem);
            
          //更新人员中职位map外键
//			e.getQuarters().getEmployeeMapAll().add(e);
            
            e.setDepartment(dp);
//            
//            //关联人员与EmployeePendingSet类
//            EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();
//            
//            newEmpPendingSet.setEmployee(e);
            
//            dao.save(oSession,newEmpPendingSet);
            
            dao.saveOrUpdate(oSession, e);
            
            ob.put("uuid", param.getUUID());
            ob.put("thirduuid", e.getCode());
            ob.put("status","S");
            ob.put("msg","");
            try {
                transaction.commit();
            } catch (Exception ep) {
                
                transaction.rollback();
                ob.put("status","E");
                ob.put("msg", ep.getMessage());
                LOGGER.error(ep);
            }
        }catch (Exception e) {
           
            LOGGER.error(e);
            ob.put("status","E");
            ob.put("msg", e.getMessage());
        }
        return ob;
    }
    /**外部组织推送接口，单部门推送
     * @param param
     * @return
     */
    public JSONObject syncMainDepartment(MainDataOrganizeInterface param) {
        
        JSONObject ob=new JSONObject();
        String error="";
		int status=0;
        try(Session oSession = dao.openSession()){
            
            Transaction transaction = oSession.beginTransaction();

            //根节点
            Department dp=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getCode());
      
            dp=param.createDepartment(dp);
            
            Department oldParent=dp.getParent();

            //获取上级部门
            Department parent=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,param.getFatherCode());
            //无上级部门则直接加入根节点
            if(parent==null) {
				ob.put("uuid", param.getUUID());
				ob.put("status","E");
				ob.put("msg", "上级组织/部门"+param.getFatherCode()+"不存在");
                return ob;
            }
            dp.setParent(parent);
            //更新部门排序关系
            if(dp.getId()==null||!parent.getChildrenList().contains(dp)) {
            	
            	if(oldParent!=null&&!oldParent.equals(parent)) {
            		oldParent.getChildrenList().remove(dp);
            		dao.update(oSession, oldParent);
            	}
            	parent.getChildrenList().add(dp);
            }
            dao.saveOrUpdate(oSession, dp);
            dao.update(oSession, parent);
            
            ob.put("uuid", param.getUUID());
            ob.put("thirduuid", dp.getCode());
            ob.put("status","S");
            ob.put("msg","");
            try {
                transaction.commit();
            } catch (Exception ep) {
                
                transaction.rollback();
                ob.put("status","E");
                ob.put("msg", ep.getMessage());
                LOGGER.error(ep);
            }
        }catch (Exception e) {
           
            LOGGER.error(e);
            ob.put("status","E");
            ob.put("msg", e.getMessage());
        }
        return ob;
    }
	public JSONObject syncMainPost(MainDataPostInterface obj) {
		
		JSONObject ob=new JSONObject();
		String error="";
		int status=0;
	
        try(Session oSession = dao.openSession()){
            
            Transaction transaction = oSession.beginTransaction();
			ob.put("uuid", obj.getUUID());
			ob.put("thirduuid", obj.getCode());
            //获取待定职务
    		PositionItem positionItem = dao.findById(determined_position_item_id,PositionItem.class);

    		//将新职位加入待定职务中
    		Quarters quarterItem = dao.findByPrimaryParamater(oSession, "from Quarters where code=?0",Quarters.class,obj.getCode());
    		if (quarterItem == null) {
    			
    			quarterItem =new Quarters();
    			quarterItem.setId(UUID.randomUUID().toString());
    			quarterItem.setCode(obj.getCode());
    			quarterItem.setName(obj.getName());
    			dao.save(oSession,quarterItem); 
    			quarterItem.setoPosition(positionItem);
    		}
    		//部门为空则下方空指针异常跳出
    		Department parent=dao.findByPrimaryParamater(oSession, "from Department where code=?0",Department.class,obj.getDeptCode());
    		//查看当前部门中是否存在该职位编制
    		Map<String, WorkOutItem> workMap = parent.getWorkOutItemMap();
			if(workMap == null ) {
				parent.setWorkOutItemMap(new HashMap<String, WorkOutItem>());
			}
			if(!workMap.containsKey(quarterItem.getId())) {

				WorkOutItem  oItem = new WorkOutItem();
				oItem.setoQuarters(quarterItem);
				oItem.setNumber(1000);
				oItem.setPrimary(false);
				oItem.setParent(parent);
				dao.save(oSession,oItem);
				parent.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
			}			

            dao.saveOrUpdate(oSession, quarterItem);
            
            ob.put("uuid", obj.getUUID());
            ob.put("thirduuid", quarterItem.getCode());
            ob.put("status","S");
            ob.put("msg","");
            try {
                transaction.commit();
            } catch (Exception ep) {
                
                transaction.rollback();
                ob.put("status","E");
                ob.put("msg", ep.getMessage());
                LOGGER.error(ep);
            }
        }catch (Exception e) {
           
            LOGGER.error(e);
            ob.put("status","E");
            ob.put("msg", e.getMessage());
        }
        return ob;
	}

	/**
	 * 同步角色组
	 * @param role
	 */
	public JSONObject syncMainRole(MainDataRoleInterface role) {
		LOGGER.info(role);
		JSONObject ob=new JSONObject();
		try(Session oSession = dao.openSession()){
			Transaction transaction = oSession.beginTransaction();
			//增量同步判断角色组是否存在
			this.getMediator().updateRoleGroup(role.getId(),"root",role.getId(),role.getName(),oSession);
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				LOGGER.error(ep);
			}
		}catch (Exception e) {

			LOGGER.error(e);
		}
		return ob;
	}
	//同步添加成员到角色组中
	public JSONObject syncMainEmployeeToRoles(WsTPTEntity param,Set<TPTRole> roleSet) {
		JSONObject ob=new JSONObject();
		try(Session oSession = dao.openSession()){
			Transaction transaction = oSession.beginTransaction();
			Employee e=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.code =?0)",Employee.class,param.getCode());

			Set<String> roleIDSet = new HashSet<String>();
			if(roleSet != null){
				for(TPTRole trole : roleSet){
					roleIDSet.add(trole.getId());
				}
			}

			//记录重复的角色组，重复的角色组不重复添加
			Set<String> esxitRoleIdSet = new HashSet<String>();
			List<String>  empRoleGroup = this.mediator.getEmployeeAllRoleGroup(oSession,e.getId());
			if(empRoleGroup != null){
				for(String roleId :  empRoleGroup){
					if(!roleIDSet.contains(roleId)){
						//旧角色不再新增的角色组内，则删除角色组中的人员
						this.getMediator().delEmployeeInRoleGroup(oSession,e.getId(),roleId);
					}else{
						esxitRoleIdSet.add(roleId);
					}
				}
			}

			for(String trole : roleIDSet){
				if(!esxitRoleIdSet.contains(trole)){
					//增量同步角色组
					this.getMediator().addEmployeeToRoleInner(oSession,trole,e.getId());
				}
			}


			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				LOGGER.error(ep);
			}
		}catch (Exception e) {

			LOGGER.error(e);
		}
		return ob;
	}
	//增量更新角色组
	public void syncEmployeeRoles(MainDataEmployeeInterface param, Set<? extends MainDataRoleInterface> roles) {
		JSONObject ob=new JSONObject();
		try(Session oSession = dao.openSession()){
			Transaction transaction = oSession.beginTransaction();
			Employee e=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.code =?0)",Employee.class,param.getCode());
			//增量同步角色组
			List<String> rolesStr=this.getMediator().findRoleIDSByUserID(oSession,e.getId());
			for (MainDataRoleInterface str:roles) {
				if(!rolesStr.contains(str.getId())){
					this.getMediator().delEmployeeInRoleGroup(oSession,e.getId(),str.getId());
				}
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				LOGGER.error(ep);
			}
		}catch (Exception e) {

			LOGGER.error(e);
		}
	}

    public JSONObject checkUsers(JSONArray ob) {
       
        JSONObject respon=new JSONObject();
        try {
            
            JSONArray arespon=new JSONArray();
            respon.put("state", 0);
            for (Object id : ob) {
                
                JSONObject data=new JSONObject();
                
                data.put("user_code", id);
                
                Employee emp=dao.findByPrimaryParamater(dao.getSession(),"from Employee where code=?0",Employee.class,id.toString());
                
                data.put("state",0);
                
                arespon.add(data);
                
                if(emp==null) {
                    
                    data.put("state",1);
                    respon.put("state", 1);
                    continue;
                }
                data.put("user_name", emp.getName());
                
                data.put("user_id", emp.getId());
                
            }
            
            
            respon.put("data", arespon);
            
            return respon;
            
        } catch (Exception e) {
          
            return respon;
        }
    }
    
	public JSONObject getUserInfoByKey(HttpServletRequest request) {
		String userCode =request.getParameter("usekey");
		String uID =request.getParameter("uID");
		
		JSONObject result = new JSONObject();
	 
		try {
			if(StringUtils.isNotBlank(userCode)){
				List<Employee> userList =new ArrayList<Employee>();
				if(userCode.equals("SupOTSAdmin")) {
					userList =  dao.findByHQL("from Employee as C where C.department is null ",Employee.class);
				}else {
					userList = dao.findByHQL("from Employee as C where  C.clerkcode =\'"+userCode+"\' or C.code =\'"+userCode+"\' ",Employee.class);
				}
				if (userList != null && userList.size() > 0) {
					Employee user = userList.get(0);
					String ret = CheckUserInfo(user.getUserName(), user.getPassword(),false);
					if (ret != null) {
						JSONObject param = JSONObject.parseObject(ret); 

						String strKey =   param.getString("token") ;

						result.put("token", strKey);	

						redisStringUtil.set(strKey, param.toJSONString() , RedisUtilBase.ONEDAY);

						GlobalInfo.updateThreadLocal(param);

					}
				}
			}else if(StringUtils.isNotBlank(uID)){
				Employee user =  employeeDao.findById(uID);
				 
				if (user != null) {
 					String ret = CheckUserInfo(user.getUserName(), user.getPassword(),false);
					if (ret != null) {
						JSONObject param = JSONObject.parseObject(ret); 

						String strKey =   param.getString("token") ;

						result.put("token", strKey);	

						redisStringUtil.set(strKey, param.toJSONString() , RedisUtilBase.ONEDAY);

						GlobalInfo.updateThreadLocal(param);

					}
				}
			}
		 
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return result;
	}

    public String getUserWaterMarkDesc() {

    	Employee employee =employeeDao.findById(GlobalInfo.getUserInfo());

    	if(employee != null) {
    		
    		String time="";
			try {
				time = CommonHelper.currentFormatTime("yyyy-MM-dd");
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

    		return employee.getName() + " ("+employee.getCode()+") " +time ;

    	}else {
    		return "";
    	}

    }
    
	public String CheckCertUser(String userName, String certNumber) {
		String certificateNumberStr="(\'"+certNumber+"\',\'"+SMUtil.smEncrypt(certNumber)+"\')";//证件字段，可能是加密后的字段，需要考虑未加密和加密两种可能	
		List<Employee> oResultList = this.employeeDao.findByHQL(
				" from Employee as E where E.userName=\'" + userName + "\' and E.certificateNumber in " + certificateNumberStr);
		if (oResultList.size() != 0) {
 			return oResultList.get(0).getId();
		}
		return null;
	}
	
	
	public String CheckLecturer(String userName, String password) {
		String passwordStr="(\'"+password+"\',\'"+SMUtil.smEncrypt(password)+"\')";//密码字段，可能是加密后的字段，需要考虑未加密和加密两种可能	
		List<Employee> oResultList = this.employeeDao.findByHQL(
				" from Employee as E where E.userName=\'" + userName + "\' and E.password in " + passwordStr);
		if (oResultList.size() != 0) {
			if( this.mediator.isInnerLecturer(oResultList.get(0).getId())){
				return oResultList.get(0).getId();
			}   
		}
		return null;
	}
	public JSONObject queryEmployeeByCode(String ecode) {
 
		JSONObject ret = new JSONObject();
		if (ecode == null || ecode.isEmpty()) {
			return ret;
		}
 		String filterCmd = " E.code  =  \'" + ecode + "\' ";
		List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where  E.class= Employee and (" + filterCmd+")");
		if(oEmployeeList != null && oEmployeeList.size() > 0) {
			ret.put("id", oEmployeeList.get(0).getId());
		}
 		return ret;
	}
	
	public JSONArray queryEmployeeByCodes(String ecodes) {
		 
		JSONObject ret = new JSONObject();
		if (ecodes == null || ecodes.isEmpty()) {
			return null;
		}
		
		String[] userArray=ecodes.split(",");
		String employeeCodeCmd="";
		
		for (String str : userArray) {
 			if (employeeCodeCmd.isEmpty()) {
 				employeeCodeCmd = "\'" + str + "\'";
			} else {
				employeeCodeCmd += ",'" + str + "'";
			}
		}
		
		
 		String filterCmd = " E.code  in  (" + employeeCodeCmd + ") or  E.clerkcode  in  (" + employeeCodeCmd + ") ";
		List<Employee> oEmployeeList = this.employeeDao.findByHQL("from Employee as E where  E.class= Employee and (" + filterCmd+")");
		
		JSONArray ids = null;
		
		if(oEmployeeList != null && oEmployeeList.size() > 0) {
			ids= new JSONArray();
			for( Employee emp : oEmployeeList) {
				ids.add(emp.getId());
			}			
		}
		
 		return ids;
	}
	
	/**
	 * 上传职称证书文件
	 * @param request
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadProfessionalCefFile(HttpServletRequest request, MultipartFile fromFile) {
		if (fromFile != null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 获取文件后缀
			String fileSuffix = "";
			if (fileName.lastIndexOf(".") != -1) {
				fileSuffix = fileName.substring(fileName.lastIndexOf("."));
			}
			// 文件路径
			String uuidFileName = UUID.randomUUID() + fileSuffix;
			// 设置文件上传路径
			String filePath = "/" + FileDirectory_Enum.uploadCefFilePath + "/" + uuidFileName;    // 相对路径
			try {
				// 写入文件
				DistributionBaseMgr.upload(fromFile, filePath);
				// 获取当前职称
				ProfessionalTitle professionalTitle = dao.findById(request.getParameter("professionalId"), ProfessionalTitle.class);
				EmployeeCef oldCef = professionalTitle.getProfessionalCef();
				// 删除保存的文件
				if (oldCef != null) {
					oldCef.deleteStorageFile(request);
					professionalTitle.setProfessionalCef(null);
					dao.delete(oldCef);
					dao.update(professionalTitle);
				}
				
				EmployeeCef employeeCef = new EmployeeCef();
				employeeCef.setCefType(4);
				employeeCef.setFilePath(filePath);
				employeeCef.setUploadFileName(fileName);
				employeeCef.setUUIDFileName(uuidFileName);
				dao.save(employeeCef);
				professionalTitle.setProfessionalCef(employeeCef);
				
				JSONObject obj = new JSONObject();
				obj.put("fileID", employeeCef.getId());
				obj.put("fileName", employeeCef.getUploadFileName());
				
				return obj;
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1478"));
			}
		}
		
		return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1479"));
	}
	
	/**
	 * 删除职称证书文件
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteProfessionalCefFile(HttpServletRequest request) {
		String id = request.getParameter("professionalId");
		ProfessionalTitle professionalTitle = dao.findById(id, ProfessionalTitle.class);
		String fileId = request.getParameter("fileID");
		EmployeeCef employeeCef = dao.findById(fileId, EmployeeCef.class);
		if (employeeCef == null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1500"));
		}
		employeeCef.deleteStorageFile(request);
		
		professionalTitle.setProfessionalCef(null);
		dao.delete(employeeCef);
		dao.update(professionalTitle);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加或编辑职称信息
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditProfessionalTitle(HttpServletRequest request) {
		Employee employee = employeeDao.findById(request.getParameter("employeeId"));
		
		try {
			ProfessionalTitle professionalTitle = new ProfessionalTitle();
			boolean needUpdate = false;
			if (StringUtils.isNotBlank(request.getParameter("professionalId"))) {
				professionalTitle = dao.findById(request.getParameter("professionalId"), ProfessionalTitle.class);
				if (professionalTitle != null) {
					professionalTitle.setUpdateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss"));
					needUpdate = true;
				}
			} else {
				professionalTitle.setEmployee(employee);
				professionalTitle.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()),"yyyy-MM-dd HH:mm:ss"));
			}
			
			if (StringUtils.isNotBlank(request.getParameter("name"))) {
				DataDictionaryItem nameDicItem = dao.findById(request.getParameter("name"), DataDictionaryItem.class);
				professionalTitle.setNameDicItem(nameDicItem);
				professionalTitle.setName(LangHelper.getMessage(nameDicItem.getName()));
			}
			if (StringUtils.isNotBlank(request.getParameter("grade"))) {
				String grade = request.getParameter("grade");
				if (grade.equals(ProTitleGrade_Enum.employee_level.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.employee_level);
				} else if (grade.equals(ProTitleGrade_Enum.assistant_level.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.assistant_level);
				} else if (grade.equals(ProTitleGrade_Enum.intermediate_level.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.intermediate_level);
				} else if (grade.equals(ProTitleGrade_Enum.senior_level.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.senior_level);
				} else if (grade.equals(ProTitleGrade_Enum.professor_level.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.professor_level);
				} else if (grade.equals(ProTitleGrade_Enum.none.getState())) {
					professionalTitle.setGrade(ProTitleGrade_Enum.none);
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("category"))) {
				DataDictionaryClass categoryDicItem = dao.findById(request.getParameter("category"), DataDictionaryClass.class);
				professionalTitle.setCategoryDicItem(categoryDicItem);
				professionalTitle.setCategory(LangHelper.getMessage(categoryDicItem.getName()));
			}
			if (StringUtils.isNotBlank(request.getParameter("major"))) {
				professionalTitle.setMajor(request.getParameter("major"));
			}
			if (StringUtils.isNotBlank(request.getParameter("highestLevel"))) {
				professionalTitle.setHighestLevel(request.getParameter("highestLevel").equals(LangHelper.getMessage("auto_676")));
			}
			if (StringUtils.isNotBlank(request.getParameter("reviewMethod"))) {
				String reviewMethod = request.getParameter("reviewMethod");
				if (reviewMethod.equals(ProTitleReviewMethod_Enum.review.getState())) {
					professionalTitle.setReviewMethod(ProTitleReviewMethod_Enum.review);
				} else if (reviewMethod.equals(ProTitleReviewMethod_Enum.exam.getState())) {
					professionalTitle.setReviewMethod(ProTitleReviewMethod_Enum.exam);
				} else if (reviewMethod.equals(ProTitleReviewMethod_Enum.specially_approved.getState())) {
					professionalTitle.setReviewMethod(ProTitleReviewMethod_Enum.specially_approved);
				} else if (reviewMethod.equals(ProTitleReviewMethod_Enum.preliminary_determined.getState())) {
					professionalTitle.setReviewMethod(ProTitleReviewMethod_Enum.preliminary_determined);
				} else if (reviewMethod.equals(ProTitleReviewMethod_Enum.other.getState())) {
					professionalTitle.setReviewMethod(ProTitleReviewMethod_Enum.other);
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("issuanceDate"))) {
				professionalTitle.setIssuanceDate(new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("issuanceDate")));
			}
			if (StringUtils.isNotBlank(request.getParameter("issuanceUnit"))) {
				professionalTitle.setIssuanceUnit(request.getParameter("issuanceUnit"));
			}
			if (StringUtils.isNotBlank(request.getParameter("effectiveDate"))) {
				professionalTitle.setEffectiveDate(new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("effectiveDate")));
			}
			if (StringUtils.isNotBlank(request.getParameter("evaluationDate"))) {
				professionalTitle.setEvaluationDate(new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("evaluationDate")));
			}
			if (StringUtils.isNotBlank(request.getParameter("evaluationUnit"))) {
				professionalTitle.setEvaluationUnit(request.getParameter("evaluationUnit"));
			}
			if (StringUtils.isNotBlank(request.getParameter("description"))) {
				professionalTitle.setDescription(request.getParameter("description"));
			}
			if (StringUtils.isNotBlank(request.getParameter("certificateNumber"))) {
				professionalTitle.setCertificateNumber(request.getParameter("certificateNumber"));
			}
			if (StringUtils.isNotBlank(request.getParameter("remark"))) {
				professionalTitle.setRemark(request.getParameter("remark"));
			}
			
			String fileId = StringUtils.isNotBlank(request.getParameter("fileId")) ? request.getParameter("fileId") : "";
			// 编辑操作：删除源文件或上传新文件
			if (needUpdate && ((StringUtils.isBlank(fileId) && professionalTitle.getProfessionalCef() != null) || 
					(StringUtils.isNotBlank(fileId) && professionalTitle.getProfessionalCef() != null && !professionalTitle.getProfessionalCef().getId().equals(fileId)))) {
				EmployeeCef employeeCef = professionalTitle.getProfessionalCef();
				employeeCef.deleteStorageFile(request);
				professionalTitle.setProfessionalCef(null);
				dao.delete(employeeCef);
			}
			// 添加操作
			// 先调用uploadProfessionalCefFile?
			if (StringUtils.isNotBlank(fileId) && (professionalTitle.getProfessionalCef() == null || !professionalTitle.getProfessionalCef().getId().equals(fileId))) {
				// 将证书文件从临时目录复制到保存目录
				EmployeeCef employeeCef = dao.findById(fileId, EmployeeCef.class);
				if (employeeCef != null) {
					String uploadPath = GlobalInfo.getUploadPath();
					File file = new File(uploadPath, employeeCef.getFilePath());
					String filePath = "";
					try {
						filePath = DistributionBaseMgr.copyFile(employeeCef.getFilePath(), FileDirectory_Enum.uploadCefFilePath.toString());
					} catch (IOException e) {
						e.printStackTrace();
					}
					int index = filePath.indexOf(FileDirectory_Enum.uploadCefFilePath.toString()) - 1;
					if (index >= 0) {
						String newPath = filePath.substring(index);
						employeeCef.setFilePath(newPath);
					}
					professionalTitle.setProfessionalCef(employeeCef);
				}
			}
			
			if (!needUpdate) {
				employee.getProfessionalTitleSet().add(professionalTitle);
			}
			dao.saveOrUpdate(professionalTitle);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 删除职称信息
	 * @param request
	 * @return
	 */
	public JSONObject deleteProfessionalTitle(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				ProfessionalTitle professionalTitle = dao.findById(session, ids.get(i).toString(), ProfessionalTitle.class);
				// 删除证书文件
				EmployeeCef employeeCef = professionalTitle.getProfessionalCef();
				if (employeeCef != null) {
					employeeCef.deleteStorageFile(request);
					professionalTitle.setProfessionalCef(null);
					dao.delete(session, employeeCef);
				}
				Employee employee = professionalTitle.getEmployee();
				employee.getProfessionalTitleSet().remove(professionalTitle);
				dao.update(session, employee);
				dao.delete(session, professionalTitle);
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
	 * 职称信息列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryProfessionalTitleList(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		String employeeId = request.getParameter("employeeId");
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		
		String order = "";
		if (StringUtils.isBlank(request.getParameter("sidx"))) {
			order = " order by E.createTime desc";
		} else {
			if (request.getParameter("sidx").equals("name")) {
				order = " order by E.name " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("grade")) {
				order = " order by E.grade " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("category")) {
				order = " order by E.category " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("major")) {
				order = " order by E.major " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("reviewMethod")) {
				order = " order by E.reviewMethod " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("issuanceDate")) {
				order = " order by E.issuanceDate " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("issuanceUnit")) {
				order = " order by E.issuanceUnit " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("effectiveDate")) {
				order = " order by E.effectiveDate " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("evaluationDate")) {
				order = " order by E.evaluationDate " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("evaluationUnit")) {
				order = " order by E.evaluationUnit " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("certificateNumber")) {
				order = " order by E.certificateNumber " + request.getParameter("sord");
			}
		}
		List<ProfessionalTitle> professionalTitleList = dao.findByHQL("from ProfessionalTitle as E where E.employee = \'" + employeeId + "\'" + order, ProfessionalTitle.class, startIndex, rows);
		int totalCount = professionalTitleList.size();
		
		for (int i = 0; i < totalCount; i++) {
			DataRow dataRow = dataTable.newRow();
			ProfessionalTitle professionalTitle = professionalTitleList.get(i);
			if (professionalTitle == null) {
				continue;
			}
			dataRow.setValue("id", professionalTitle.getId());
			dataRow.setValue("nameId", professionalTitle.getNameDicItem() != null ? professionalTitle.getNameDicItem().getId() : "");
			dataRow.setValue("name", professionalTitle.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalTitle.getNameDicItem().getId()) : "");
			dataRow.setValue("grade", professionalTitle.getGrade() != null ? professionalTitle.getGrade().getState() : "");
			dataRow.setValue("categoryId", professionalTitle.getCategoryDicItem() != null ? professionalTitle.getCategoryDicItem().getId() : "");
			dataRow.setValue("category", professionalTitle.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalTitle.getCategoryDicItem().getId()) : "");
			dataRow.setValue("major", professionalTitle.getMajor() != null ? professionalTitle.getMajor() : "");
			dataRow.setValue("highestLevel", professionalTitle.getHighestLevel() != null ? (professionalTitle.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
			dataRow.setValue("reviewMethod", professionalTitle.getReviewMethod() != null ? professionalTitle.getReviewMethod().getState() : "");
			dataRow.setValue("issuanceDate", professionalTitle.getIssuanceDate() != null ? professionalTitle.getIssuanceDate() : "");
			dataRow.setValue("issuanceUnit", professionalTitle.getIssuanceUnit() != null ? professionalTitle.getIssuanceUnit() : "");
			dataRow.setValue("effectiveDate", professionalTitle.getEffectiveDate() != null ? professionalTitle.getEffectiveDate() : "");
			dataRow.setValue("evaluationDate", professionalTitle.getEvaluationDate() != null ? professionalTitle.getEvaluationDate() : "");
			dataRow.setValue("evaluationUnit", professionalTitle.getEvaluationUnit() != null ? professionalTitle.getEvaluationUnit() : "");
			dataRow.setValue("certificateNumber", professionalTitle.getCertificateNumber() != null ? professionalTitle.getCertificateNumber() : "");
			dataRow.setValue("remark", professionalTitle.getRemark() != null ? professionalTitle.getRemark() : "");
			EmployeeCef employeeCef = professionalTitle.getProfessionalCef();
			dataRow.setValue("fileId", employeeCef != null ? employeeCef.getId() : "");
			dataRow.setValue("fileName", employeeCef != null ? employeeCef.getUploadFileName() : "");
			dataRow.setValue("filed", employeeCef != null ? createHtmlElement(employeeCef.getId(), employeeCef.getUploadFileName()) : "");
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, totalCount);
	}
	
	/**
	 * 上传职业资格证书文件
	 * @param request
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject uploadProfessionalQualifyCefFile(HttpServletRequest request, MultipartFile fromFile) {
		if (fromFile != null) {
			// 获取上传的原始文件名
			String fileName = fromFile.getOriginalFilename();
			// 获取文件后缀
			String fileSuffix = "";
			if (fileName.lastIndexOf(".") != -1) {
				fileSuffix = fileName.substring(fileName.lastIndexOf("."));
			}
			// 文件路径
			String uuidFileName = UUID.randomUUID() + fileSuffix;
			// 设置文件上传路径
			String filePath = "/" + FileDirectory_Enum.uploadCefFilePath + "/" + uuidFileName;    // 相对路径
			try {
				// 写入文件
				DistributionBaseMgr.upload(fromFile, filePath);
				// 获取当前职业资格
				ProfessionalQualification professionalQualification = dao.findById(request.getParameter("professionalQualifyId"), ProfessionalQualification.class);
				EmployeeCef oldCef = professionalQualification.getProfessionalQualifyCef();
				// 删除保存的文件
				if (oldCef != null) {
					oldCef.deleteStorageFile(request);
					professionalQualification.setProfessionalQualifyCef(null);
					dao.delete(oldCef);
					dao.update(professionalQualification);
				}
				
				EmployeeCef employeeCef = new EmployeeCef();
				employeeCef.setCefType(5);
				employeeCef.setFilePath(filePath);
				employeeCef.setUploadFileName(fileName);
				employeeCef.setUUIDFileName(uuidFileName);
				dao.save(employeeCef);
				professionalQualification.setProfessionalQualifyCef(employeeCef);
				
				JSONObject obj = new JSONObject();
				obj.put("fileID", employeeCef.getId());
				obj.put("fileName", employeeCef.getUploadFileName());
				
				return obj;
			} catch (IOException e) {
				e.printStackTrace();
				return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1478"));
			}
		}
		
		return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1479"));
	}
	
	/**
	 * 删除职业资格证书文件
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteProfessionalQualifyCefFile(HttpServletRequest request) {
		String id = request.getParameter("professionalQualifyId");
		ProfessionalQualification professionalQualification = dao.findById(id, ProfessionalQualification.class);
		String fileId = request.getParameter("fileID");
		EmployeeCef employeeCef = dao.findById(fileId, EmployeeCef.class);
		if (employeeCef != null) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1500"));
		}
		employeeCef.deleteStorageFile(request);
		
		professionalQualification.setProfessionalQualifyCef(null);
		dao.delete(employeeCef);
		dao.update(professionalQualification);
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加或编辑职业资格信息
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditProfessionalQualification(HttpServletRequest request) {
		Employee employee = employeeDao.findById(request.getParameter("employeeId"));
		try {
			ProfessionalQualification professionalQualification = new ProfessionalQualification();
			boolean needUpdate = false;
			if (StringUtils.isNotBlank(request.getParameter("professionalQualifyId"))) {
				professionalQualification = dao.findById(request.getParameter("professionalQualifyId"), ProfessionalQualification.class);
				if (professionalQualification != null) {
					professionalQualification.setUpdateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
					needUpdate = true;
				}
			} else {
				professionalQualification.setEmployee(employee);
				professionalQualification.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			}
			
			if (StringUtils.isNotBlank(request.getParameter("name"))) {
				DataDictionaryItem nameDicItem = dao.findById(request.getParameter("name"), DataDictionaryItem.class);
				professionalQualification.setNameDicItem(nameDicItem);
				professionalQualification.setName(LangHelper.getMessage(request.getParameter("name")));
			}
			if (StringUtils.isNotBlank(request.getParameter("category"))) {
				DataDictionaryClass categoryDicItem = dao.findById(request.getParameter("category"), DataDictionaryClass.class);
				professionalQualification.setCategoryDicItem(categoryDicItem);
				professionalQualification.setCategory(LangHelper.getMessage(categoryDicItem.getName()));
			}
			if (StringUtils.isNotBlank(request.getParameter("certificateName"))) {
				professionalQualification.setCertificateName(request.getParameter("certificateName"));
			}
			if (StringUtils.isNotBlank(request.getParameter("grade"))) {
				String grade = request.getParameter("grade");
				if (grade.equals(ProQualityGrade_Enum.superior_technician.getState())) {
					professionalQualification.setGrade(ProQualityGrade_Enum.superior_technician);
				} else if (grade.equals(ProQualityGrade_Enum.technician.getState())) {
					professionalQualification.setGrade(ProQualityGrade_Enum.technician);
				} else if (grade.equals(ProQualityGrade_Enum.superior_technique.getState())) {
					professionalQualification.setGrade(ProQualityGrade_Enum.superior_technique);
				} else if (grade.equals(ProQualityGrade_Enum.intermediate_technique.getState())) {
					professionalQualification.setGrade(ProQualityGrade_Enum.intermediate_technique);
				} else if (grade.equals(ProQualityGrade_Enum.primary_technique.getState())) {
					professionalQualification.setGrade(ProQualityGrade_Enum.primary_technique);
				}
			}
			if (StringUtils.isNotBlank(request.getParameter("theoryScore"))) {
				professionalQualification.setTheoryScore(request.getParameter("theoryScore"));
			}
			if (StringUtils.isNotBlank(request.getParameter("operationScore"))) {
				professionalQualification.setOperationScore(request.getParameter("operationScore"));
			}
			if (StringUtils.isNotBlank(request.getParameter("highestLevel"))) {
				professionalQualification.setHighestLevel(request.getParameter("highestLevel").equals(LangHelper.getMessage("auto_676")));
			}
			if (StringUtils.isNotBlank(request.getParameter("description"))) {
				professionalQualification.setDescription(request.getParameter("description"));
			}
			if (StringUtils.isNotBlank(request.getParameter("issuanceDate"))) {
				professionalQualification.setIssuanceDate(new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("issuanceDate")));
			}
			if (StringUtils.isNotBlank(request.getParameter("evaluationScore"))) {
				professionalQualification.setEvaluationScore(request.getParameter("evaluationScore"));
			}
			if (StringUtils.isNotBlank(request.getParameter("issuanceUnit"))) {
				professionalQualification.setIssuanceUnit(request.getParameter("issuanceUnit"));
			}
			if (StringUtils.isNotBlank(request.getParameter("certificateNumber"))) {
				professionalQualification.setCertificateNumber(request.getParameter("certificateNumber"));
			}
			if (StringUtils.isNotBlank(request.getParameter("expirationDate"))) {
				professionalQualification.setExpirationDate(new SimpleDateFormat("yyyy-MM-dd").parse(request.getParameter("expirationDate")));
			}
			if (StringUtils.isNotBlank(request.getParameter("remark"))) {
				professionalQualification.setRemark(request.getParameter("remark"));
			}
			
			String fileId = StringUtils.isNotBlank(request.getParameter("fileId")) ? request.getParameter("fileId") : "";
			// 编辑操作：删除源文件或上传新文件
			if (needUpdate && ((StringUtils.isBlank(fileId) && professionalQualification.getProfessionalQualifyCef() != null) || 
					(StringUtils.isNotBlank(fileId) && professionalQualification.getProfessionalQualifyCef() != null && !professionalQualification.getProfessionalQualifyCef().getId().equals(fileId)))) {
				EmployeeCef employeeCef = professionalQualification.getProfessionalQualifyCef();
				employeeCef.deleteStorageFile(request);
				professionalQualification.setProfessionalQualifyCef(null);
				dao.delete(employeeCef);
			}
			// 添加操作
			if (StringUtils.isNotBlank(fileId) && (professionalQualification.getProfessionalQualifyCef() == null || !professionalQualification.getProfessionalQualifyCef().getId().equals(fileId))) {
				// 将证书文件从临时目录复制到保存目录
				EmployeeCef employeeCef = dao.findById(fileId, EmployeeCef.class);
				if (employeeCef != null) {
					String uploadPath = GlobalInfo.getUploadPath();
					File file = new File(uploadPath, employeeCef.getFilePath());
					String filePath = "";
					try {
						filePath = DistributionBaseMgr.copyFile(employeeCef.getFilePath(), FileDirectory_Enum.uploadCefFilePath.toString());
					} catch (IOException e) {
						e.printStackTrace();
					}
					int index = filePath.indexOf(FileDirectory_Enum.uploadCefFilePath.toString()) - 1;
					if (index >= 0) {
						String newPath = filePath.substring(index);
						employeeCef.setFilePath(newPath);
					}
					professionalQualification.setProfessionalQualifyCef(employeeCef);
				}
			}
			
			if (!needUpdate) {
				employee.getProfessionalQualificationSet().add(professionalQualification);
			}
			dao.saveOrUpdate(professionalQualification);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 删除职业资格信息
	 * @param request
	 * @return
	 */
	public JSONObject deleteProfessionalQualification(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				ProfessionalQualification professionalQualification = dao.findById(session, ids.get(i).toString(), ProfessionalQualification.class);
				// 删除证书文件
				EmployeeCef employeeCef = professionalQualification.getProfessionalQualifyCef();
				if (employeeCef != null) {
					employeeCef.deleteStorageFile(request);
					professionalQualification.setProfessionalQualifyCef(employeeCef);
					dao.delete(session, employeeCef);
				}
				Employee employee = professionalQualification.getEmployee();
				employee.getProfessionalQualificationSet().remove(professionalQualification);
				dao.update(session, employee);
				dao.delete(session, professionalQualification);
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
	 * 职业资格信息列表
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryProfessionalQualifyList(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		String employeeId = request.getParameter("employeeId");
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		
		String order = "";
		if (StringUtils.isBlank(request.getParameter("sidx"))) {
			order = " order by E.createTime desc";
		} else {
			if (request.getParameter("sidx").equals("category")) {
				order = " order by E.category " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("name")) {
				order = " order by E.name " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("certificateName")) {
				order = " order by E.certificateName " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("grade")) {
				order = " order by E.grade " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("theoryScore")) {
				order = " order by E.theoryScore " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("operationScore")) {
				order = " order by E.operationScore " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("description")) {
				order = " order by E.description " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("issuanceDate")) {
				order = " order by E.issuanceDate " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("evaluationScore")) {
				order = " order by E.evaluationScore " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("issuanceUnit")) {
				order = " order by E.issuanceUnit " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("certificateNumber")) {
				order = " order by E.certificateNumber " + request.getParameter("sord");
			}
			if (request.getParameter("sidx").equals("expirationDate")) {
				order = " order by E.expirationDate " + request.getParameter("sord");
			}
		}
		List<ProfessionalQualification> professionalQualificationList = dao.findByHQL("from ProfessionalQualification as E where E.employee = \'" +
				employeeId + "\'" + order, ProfessionalQualification.class);
		int totalCount = professionalQualificationList.size();
		
		for (int i = 0; i < totalCount; i++) {
			DataRow dataRow = dataTable.newRow();
			ProfessionalQualification professionalQualification = professionalQualificationList.get(i);
			if (professionalQualification == null) {
				continue;
			}
			dataRow.setValue("id", professionalQualification.getId());
			dataRow.setValue("categoryId", professionalQualification.getCategoryDicItem() != null ? professionalQualification.getCategoryDicItem().getId() : "");
			dataRow.setValue("category", professionalQualification.getCategoryDicItem() != null ? CommonHelper.getDictionClassNameById(request, dao, professionalQualification.getCategoryDicItem().getId()) : "");
			dataRow.setValue("nameId", professionalQualification.getNameDicItem() != null ? professionalQualification.getNameDicItem().getId() : "");
			dataRow.setValue("name", professionalQualification.getNameDicItem() != null ? CommonHelper.getDictionItemNameByID(request, dao, professionalQualification.getNameDicItem().getId()) : "");
			dataRow.setValue("certificateName", professionalQualification.getCertificateName() != null ? professionalQualification.getCertificateName() : "");
			dataRow.setValue("grade", professionalQualification.getGrade() != null ? professionalQualification.getGrade().getState() : "");
			dataRow.setValue("theoryScore", professionalQualification.getTheoryScore() != null ? professionalQualification.getTheoryScore() : "");
			dataRow.setValue("operationScore", professionalQualification.getOperationScore() != null ? professionalQualification.getOperationScore() : "");
			dataRow.setValue("highestLevel", professionalQualification.getHighestLevel() != null ? (professionalQualification.getHighestLevel() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677")) : "");
			dataRow.setValue("description", professionalQualification.getDescription() != null ? professionalQualification.getDescription() : "");
			dataRow.setValue("issuanceDate", professionalQualification.getIssuanceDate() != null ? professionalQualification.getIssuanceDate() : "");
			dataRow.setValue("evaluationScore", professionalQualification.getEvaluationScore() != null ? professionalQualification.getEvaluationScore() : "");
			dataRow.setValue("issuanceUnit", professionalQualification.getIssuanceUnit() != null ? professionalQualification.getIssuanceUnit() : "");
			dataRow.setValue("certificateNumber", professionalQualification.getCertificateNumber() != null ? professionalQualification.getCertificateNumber() : "");
			dataRow.setValue("expirationDate", professionalQualification.getExpirationDate() != null ? professionalQualification.getExpirationDate() : "");
			dataRow.setValue("remark", professionalQualification.getRemark() != null ? professionalQualification.getRemark() : "");
			EmployeeCef employeeCef = professionalQualification.getProfessionalQualifyCef();
			dataRow.setValue("fileId", employeeCef != null ? employeeCef.getId() : "");
			dataRow.setValue("fileName", employeeCef != null ? employeeCef.getUploadFileName() : "");
			dataRow.setValue("filed", employeeCef != null ? createHtmlElement(employeeCef.getId(), employeeCef.getUploadFileName()) : "");
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, totalCount);
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject saasVerifyCheckToken(HttpServletRequest request) throws Exception {
	 
		String randomNumber=""+(new Random().nextInt(90000) + 10000);// 生成一个5位随机整数
		String timeStamp=""+System.currentTimeMillis();
        String token=request.getParameter("stoken");
		if(StringUtils.isNotBlank(token)){
			if(!token.startsWith("Bearer") && !token.startsWith("bearer") ){
				token= "Bearer "+token;
			}
		}
		String sign=CommonHelper.md5Encryption("&randomNumber="+randomNumber+"&timeStamp="+timeStamp+"&token="+token);
		
		String result="";
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/verify/check/token";
			
			JSONObject param =new JSONObject();
			
			param.put("token", token);
			param.put("randomNumber", randomNumber);
			param.put("timeStamp", timeStamp);
			param.put("sign", sign);

			JSONObject resultObj =null;
			
			if( postURL.startsWith("https")) {
				result = HttpsRequestUtils.doIgnoreVerifySSLPost(postURL, param);
				resultObj = StringUtils.isNotBlank(result)? JSONObject.parseObject(result) : new JSONObject();
				LOGGER.info("saasVerifyCheckToken https result is:"+result);
			}else if(postURL.startsWith("http")) {
				resultObj =HttpRequestUtil.httpPost(postURL, param, false);
				result =resultObj != null ? resultObj.toJSONString() : null;
				LOGGER.info("saasVerifyCheckToken http result is:"+result);
			}
		
			JSONObject data= resultObj.getJSONObject("data") != null ?  resultObj.getJSONObject("data") : new JSONObject();
			String resToken = data.getString("token");
			String logOutUrl=GlobalInfo.getSaasRedirectUri();
			boolean checkFlag=data.getBoolean("checkFlag");
			String appList=data.get("appList") != null ? data.getString("appList")  : "";
//			String resLogOutUrl=data.get("logOutUrl") != null ? data.getString("logOutUrl")  : "";

			JSONObject rsult=new JSONObject();
			rsult.put("token", StringUtils.isNotBlank(resToken) ? resToken : token);
			
//			if(StringUtils.isNotBlank(resLogOutUrl)) {
//				logOutUrl = resLogOutUrl;
//			}
			
//			String requestUrl = CommonHelper.getServerScheme(request) //当前链接使用的协议
//					+"://" + request.getServerName()//服务器地址 
//					+ ":" + CommonHelper.getServerPort(request) //端口号 
//					+ request.getContextPath()+"/login";
			rsult.put("logOutUrl", logOutUrl);
			
			if(resultObj.getBoolean("success") && checkFlag) {//验证成功

				String uid = saasVerifyGetUserInfoByToken(rsult.getString("token"));
				if(StringUtils.isNotBlank(uid)) {
					Employee employee = dao.findByPrimaryParamater(dao.getSession(),"from Employee as E where E.clerkcode=?0",Employee.class,uid);
					if(employee != null && employee.beInComORGValid()){
						rsult.put("code", employee.getCode());
						
						//同步人员的云培训权限
						if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
							//发送消息执行sass人员同步
//							JSONObject mQparam=new JSONObject();
//							mQparam.put("event",EventType.ACCOUNT_MODIFIED);
//							JSONObject parm = new JSONObject();
//							parm.put("eid", employee.getId());
//							parm.put("appList", appList);
//							mQparam.put("param",parm.toJSONString());
//							dao.getMqSend().send(SaasOrgSynReceiver.exchangeName,"", mQparam);
							
							Set<String> appCodeSet = GlobalInfo.getSaasApplicationSet();//获取云培训应用的编码集合
							//更新人员拥有的有效权限
							JSONArray codesArr = StringUtils.isBlank(appList) ? new JSONArray() : JSONArray.parseArray(appList) ;

							employee.setSaasAppCodeSet(new HashSet<String>());
							 
							
							for(Object obj: codesArr) {
								String saasCode = (String)obj;
								if(appCodeSet.contains(saasCode)) {
									employee.getSaasAppCodeSet().add(saasCode);
								}
							}
							dao.update(employee);

						}
						
						return OperResult.onlyCreateResult(OperResult.Success,rsult.toJSONString());
					}
					
					
					
				}
			}
			//验证失败
			return OperResult.onlyCreateResult(OperResult.Failed,rsult.toJSONString());		
		}
		
		return OperResult.onlyCreateResult(OperResult.Failed,"");	
	}
	
	public JSONObject saasVerifyRefreshToken(HttpServletRequest request) throws Exception {

		String randomNumber=""+(new Random().nextInt(90000) + 10000);// 生成一个5位随机整数
		String timeStamp=""+System.currentTimeMillis();
		String token=request.getParameter("token");
		String sign=CommonHelper.md5Encryption("&randomNumber="+randomNumber+"&timeStamp="+timeStamp+"&token="+token);

		String result="";
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/refresh/check/token";

			JSONObject param =new JSONObject();

			param.put("token", token);
			param.put("randomNumber", randomNumber);
			param.put("timeStamp", timeStamp);
			param.put("sign", sign);

			if( postURL.startsWith("https")) {
				result = HttpsRequestUtils.doIgnoreVerifySSLPost(postURL, param);
				LOGGER.info("saasVerifyRefreshToken https result is:"+result);
			}else if(postURL.startsWith("http")) {
				JSONObject resultObj =HttpRequestUtil.httpPost(postURL, param, false);
				result =resultObj != null ? resultObj.toJSONString() : null;
				LOGGER.info("saasVerifyRefreshToken http result is:"+result);
			}
		}

		return OperResult.CreateResult(OperResult.Success,result);	
	}
	
	public String saasVerifyGetUserInfoByToken(String token) throws Exception {
		 
		 
		String result="";
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/verify/getUserInfoByToken";
			
			JSONObject param =new JSONObject();
			param.put("Authorization", token);

			JSONObject resultObj =null;
			
			if( postURL.startsWith("https")) {
				result = HttpsRequestUtils.doIgnoreVerifySSLGet(postURL, param);
				resultObj = StringUtils.isNotBlank(result)? JSONObject.parseObject(result) : new JSONObject();
				LOGGER.info("saasVerifyCheckToken https result is:"+result);
			}else if(postURL.startsWith("http")) {
				resultObj =HttpRequestUtil.httpGet(postURL, param, false,true);
				result =resultObj != null ? resultObj.toJSONString() : null;
				LOGGER.info("saasVerifyCheckToken http result is:"+result);
			}
			if(resultObj != null &&resultObj.getBoolean("success") &&  resultObj.get("data") != null ) {

				JSONObject data= resultObj.getJSONObject("data");
				String uid = data.getString("mobile");
 			
				return uid;	
			}	
		}
		
		return null;	
	}
	
	
	
	public JSONObject queryEmployeeCompanys(HttpServletRequest request) {

		DataTable oTable = TableHelper.CreateTable(request);
		String employeeId = request.getParameter("eid");
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		int nTotalCount = 0;
		
		if(StringUtils.isBlank(employeeId)) {
			return TableHelper.createJsonFromTable(request, oTable, 0);
		}
		
		Employee employee = employeeDao.findById(employeeId);
		
		List<Department> compList=employee.getCompanys() !=null ? employee.getCompanys().stream().collect(Collectors.toList())
				: new ArrayList<Department>();
 		nTotalCount=compList.size(); 		
 		
 		String order = "";
		Comparator<Department> qComparator=null;
		String sidex = request.getParameter("sidx") != null ? request.getParameter("sidx") : "name";
		
		if (sidex.equals("code")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					return o1.getCode().compareTo(o2.getCode());
				}
			};
		}
		
		if (sidex.equals("name")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					return o1.getName().compareTo(o2.getName());
				}
			};
		}
		
		if (sidex.equals("cattr")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					String str1= StringUtils.isNotBlank(o1.getCompanyAttr()) ? o1.getCompanyAttr() :"";
					String str2= StringUtils.isNotBlank(o2.getCompanyAttr()) ? o2.getCompanyAttr() :"";
					return str1.compareTo(str2);
				}
			};
		}

		if (sidex.equals("ctype")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					String str1= StringUtils.isNotBlank(o1.getCompanyType()) ? o1.getCompanyType() :"";
					String str2= StringUtils.isNotBlank(o2.getCompanyType()) ? o2.getCompanyType() :"";
					return str1.compareTo(str2);
				}
			};
		}
		
		if (sidex.equals("cercode")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					String str1= StringUtils.isNotBlank(o1.getCompanyCertCode()) ? o1.getCompanyCertCode() :"";
					String str2= StringUtils.isNotBlank(o2.getCompanyCertCode()) ? o2.getCompanyCertCode() :"";
					return str1.compareTo(str2);
				}
			};
		}
		
		if (sidex.equals("estart")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					Date str1= o1.getEffectiveStartDateTime()!= null  ? o1.getEffectiveStartDateTime() : null;
					Date str2= o2.getEffectiveStartDateTime()!= null  ? o2.getEffectiveStartDateTime() : null;

					if(str1 == null && str2 == null) {
						return 0;
					}else if(str1 == null){
						return -1;
					}else if(str2 == null){
						return 1;
					}else {
						return str1.compareTo(str2);
					}
					
				}
			};
		}
	
		if (sidex.equals("eend")) {

			qComparator=new Comparator<Department>() {
				@Override
				public int compare(Department o1, Department o2) {
					Date str1= o1.getEffectiveEndDateTime()!= null  ? o1.getEffectiveEndDateTime() : null;
					Date str2= o2.getEffectiveEndDateTime()!= null  ? o2.getEffectiveEndDateTime() : null;

					if(str1 == null && str2 == null) {
						return 0;
					}else if(str1 == null){
						return -1;
					}else if(str2 == null){
						return 1;
					}else {
						return str1.compareTo(str2);
					}		
				}
			};
		}
		
		if(qComparator != null){
			String sortType=request.getParameter("sord");
			if(sortType.equals("desc")) {			
				qComparator=qComparator.reversed();//降序
			}
			compList.sort(qComparator);// 按照名称
		}
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < compList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			CompanyOrg company =  (CompanyOrg) compList.get(i);
			if (company == null) {
				continue;
			}

			oRow.setValue("id", company.getId());
			oRow.setValue("code",company.getCode());
			oRow.setValue("name",company.getName());
			oRow.setValue("cattr",company.getCompanyAttr());
			oRow.setValue("ctype",company.getCompanyType());
			oRow.setValue("cercode",company.getCompanyCertCode());
			oRow.setValue("estart",CommonHelper.formatData(company.getEffectiveStartDateTime(),"yyyy-MM-dd HH:mm:ss"));
			oRow.setValue("eend",CommonHelper.formatData(company.getEffectiveEndDateTime(),"yyyy-MM-dd HH:mm:ss"));
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);
	
	}
	
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addEmpCompanys(HttpServletRequest request) {

		String employeeId = request.getParameter("eid");
		
		if(StringUtils.isBlank(employeeId)) {
			return OperResult.CreateResult(OperResult.Failed);
		}
		
		Employee employee = employeeDao.findById(employeeId);

		if(employee.getCompanys() ==null) {
			employee.setCompanys(new ArrayList<Department>());
		}
		
		List<Department> compList=employee.getCompanys();
		
		JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids"));
		
		for (int i = 0; i < ids.size(); ++i) {
			Department dep=dao.findById( ids.get(i).toString(), Department.class);
			
			if(dep == null || compList.contains(dep)) {
				continue;
			}
			compList.add(dep);
		}
		
		return OperResult.CreateResult(OperResult.Success);

	}
	public JSONObject delEmpCompanys(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			String employeeId = request.getParameter("eid");
			
			if(StringUtils.isBlank(employeeId)) {
				return OperResult.CreateResult(OperResult.Failed);
			}
			
			Employee employee = dao.findById(oSession,employeeId,Employee.class);
			if(employee.getCompanys() ==null) {
				employee.setCompanys(new ArrayList<Department>());
			}
			
			List<Department> compList=employee.getCompanys();
			

			JSONObject oRet = new JSONObject();
			JSONArray ids = (JSONArray) JSONArray.parse(request.getParameter("ids"));

			for (int i = 0; i < ids.size(); ++i) {
				Department odep=dao.findById(oSession, ids.get(i).toString(), Department.class);		
				compList.remove(odep);			 
			}
				
			try {

				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();

				return OperResult.CreateResult(OperResult.Failed);
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	public JSONObject testSaas(HttpServletRequest request) throws Exception {

//		String param=null;//"['test123','ots-003','ots-002']";
//
//		Employee employee=dao.findByPrimaryParamater(dao.getSession(),"from Employee as E where ( E.name =?0)",Employee.class,"hkx");
//		//同步云培训的权限
//		if(StringUtils.isNotBlank( param)){
//
//			JSONArray dataArr = JSONArray.parseArray(param);
//			Set<String> userCloudSet= new HashSet<String>();//记录人员云培训的权限码
//			for(int j = 0 ; j < dataArr.size(); j++){
//				if(GlobalInfo.getSaasOTSCloudCodeMaps().containsKey(dataArr.getString(j))){
//					userCloudSet.add(GlobalInfo.getSaasOTSCloudCodeMaps().getString(dataArr.getString(j)));
//				}
//			}
//			if(userCloudSet.size() > 0){
//				this.getMediator().updateUserSaasAuthorities(dao.getSession(),employee.getId(),userCloudSet);
//			}else{//没有权限要删除原来可能创建的角色组
//				this.getMediator().delUserCloudAuthorities(dao.getSession(),employee.getId());
//			}
//
//		}else{//没有权限要删除原来可能创建的角色组
//			this.getMediator().delUserCloudAuthorities(dao.getSession(),employee.getId());
//		}
		
		String randomNumber=""+(new Random().nextInt(90000) + 10000);// 生成一个5位随机整数
		String timeStamp=""+System.currentTimeMillis();
		String token=request.getParameter("token");
		String sign=CommonHelper.md5Encryption("&randomNumber="+randomNumber+"&timeStamp="+timeStamp+"&token="+token);

		String result="";
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/refresh/check/token";

			JSONObject param =new JSONObject();

			param.put("token", token);
			param.put("randomNumber", randomNumber);
			param.put("timeStamp", timeStamp);
			param.put("sign", sign);
 
		}
		
		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			//发送消息执行sass人员同步
			JSONObject mQparam=new JSONObject();
			
			mQparam.put("event",EventType.ACCOUNT_CREATED);
			mQparam.put("param", new JSONObject().toJSONString());
			dao.getMqSend().send(SaasOrgSynReceiver.exchangeName,"", mQparam);
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	
	public JSONObject saasLogout(HttpServletRequest request) {
 		if(StringUtils.isNotBlank(GlobalInfo.getSaasServivePre())) {
			String postURL=GlobalInfo.getSaasServivePre()+"/inter-api/user/v1/user/token";
			String token = request.getParameter("stoken");

			JSONObject param =new JSONObject();
			param.put("Authorization", token);

			JSONObject resultObj =null;

			if( postURL.startsWith("https")) {
				resultObj = HttpsRequestUtils.doIgnoreVerifySSLDelete(postURL, param);
				LOGGER.info("saasLogout https result is:"+(resultObj != null ? resultObj.toJSONString() : ""));
			}else if(postURL.startsWith("http")) {
				resultObj =HttpRequestUtil.httpDelete(postURL, param);
				LOGGER.info("saasLogout http result is:"+(resultObj != null ? resultObj.toJSONString() : ""));
			}
			if(resultObj != null && resultObj.get("success")!= null && resultObj.getBoolean("success")  ) {
				String data = resultObj.get("data") != null ? resultObj.getString("data") : "";
				return OperResult.CreateResult(OperResult.Success,data );
			}
		}

		return OperResult.onlyCreateResult(OperResult.Failed, "saasLogout");
	}
	
	public JSONObject batchUpadateManagers(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {

			Transaction transaction = oSession.beginTransaction();

			String type = request.getParameter("type");
			String idsStr = request.getParameter("ids");
			
			if(StringUtils.isBlank(type) || StringUtils.isBlank(idsStr)){
				return OperResult.CreateResult(OperResult.Failed);
			}
			
			JSONArray ids = (JSONArray) JSONArray.parse(idsStr);
			for (int i = 0; i < ids.size(); ++i) {
				Employee  odep=dao.findById(oSession, ids.get(i).toString(), Employee.class);
                odep.setIsAdminUser(type.equals("1"));
			}
			try {
				transaction.commit();
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.CreateResult(OperResult.Failed);
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	
		
	}
	public JSONObject queryManagers(HttpServletRequest request) {
		DataTable oTable = TableHelper.CreateTable(request);
		String employeeId = request.getParameter("eid");
		
		int nStartIndex = TableHelper.parseStartIndex(request);
		int nRowsCount = TableHelper.parseRows(request);
		int nTotalCount = 0;
				
		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("(E.deleted = 0 or E.deleted is null)");
		oFitlerList.add("E.isAdminUser = 1");
		oFitlerList.add("E.department is not null");

		if(StringUtils.isNotEmpty(employeeId)) {
			oFitlerList.add("E.id = \'"+employeeId+"\'");
		}
		String order = "";
		
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("code")) {
			order = " order by E.code " + request.getParameter("sord");
		}	
		if (request.getParameter("sidx") != null && request.getParameter("sidx").equals("name")) {
			order = " order by E.name " + request.getParameter("sord");
		}
		
		List<Employee> oEmployeeList = employeeDao.findByHQL("from Employee as E " + TableHelper.buildfilter(oFitlerList, true) + order,nStartIndex,nRowsCount);
		nTotalCount = Integer.parseInt(employeeDao.findCountByHQL("from Employee as E "+ TableHelper.buildfilter(oFitlerList, true) ).toString());
		
		for (int i =0;  i < oEmployeeList.size(); ++i) {
			DataRow oRow = oTable.newRow();
			Employee company = oEmployeeList.get(i);

			oRow.setValue("id", company.getId());
			oRow.setValue("code",company.getCode());
			oRow.setValue("name",company.getName());
			
			oTable.addRow(oRow);
		}
		return TableHelper.createJsonFromTable(request, oTable, nTotalCount);		
	}
	
	
 	public JSONObject checkPayPWD(HttpServletRequest request) {

		String pwd =request.getParameter("pwd") != null  ?  request.getParameter("pwd").toString() : "" ;//密码
		if(StringUtils.isNotBlank(pwd)) {
			Employee oEmployee = this.employeeDao.findById(GlobalInfo.getUserInfo());	 

			if(pwd.equals(oEmployee.getPassword())){				
				return OperResult.onlyCreateResult(OperResult.Success, new  JSONObject());
			}
		}
		
		return OperResult.onlyCreateResult(OperResult.Failed, new  JSONObject());

	}

	/**
	 * 云培训学习记录——浏览时长
	 * @param session
	 * @param request
	 */
	public String addOrEditRemoteRecord(Session session, HttpServletRequest request) {
		String uid = GlobalInfo.getUserInfo();
		if(StringUtils.isBlank(uid)){
			return "";
		} 		
		Employee employee = this.employeeDao.findById(session, uid);
		RemoteRecord remoteRecord = null;
		String id = request.getParameter("RemoteRecordId");
		if (StringUtils.isBlank(id)) {
			remoteRecord = new RemoteRecord();
			remoteRecord.setRemoteNode(request.getParameter("code"));
			remoteRecord.setEmployee(employee);
			try {
				remoteRecord.setStartTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
			dao.save(session, remoteRecord);
			employee.getRemoteRecordSet().add(remoteRecord);
		} else {
			remoteRecord = dao.findById(session, id, RemoteRecord.class);
			try {
				remoteRecord.setEndTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
			} catch (ParseException e) {
				e.printStackTrace();
			}
		}

		return remoteRecord.getId();
	}

	/**
	 * 获取浏览时间记录
	 * @param session
	 * @param endTime 
	 * @param startTime 
	 * @return
	 */
	public Map<String, BigInteger> getBrowseTimeMap(Session session,String userid, String startTime, String endTime) {
		Map<String, BigInteger> map = new HashMap<>();
		JSONObject param = new JSONObject();
		if(StringUtils.isNotBlank(userid)){
			param.put("eids", userid);
		}
		
		if(StringUtils.isNotBlank(startTime)){
			param.put("startTime", startTime);
		}
		
		if(StringUtils.isNotBlank(endTime)){
			param.put("endTime", endTime);
		}
		
		
		
		employeeDao.getAllEmployeeBrowerTime(session, param, map);
		
//		List<Employee> employeeList = dao.findByHQL(session, "from Employee as E where (E.deleted = 0 or E.deleted is null) and E.class = Employee", Employee.class);		
//		for (Employee employee : employeeList) {
//			long totalBrowseTime = 0;
//			if (employee.getRemoteRecordSet() != null ) {
//				for (RemoteRecord remoteRecord : employee.getRemoteRecordSet()) {
//					if (remoteRecord.getStartTime() != null && remoteRecord.getEndTime() != null) {
//						long browseTime = Math.abs(remoteRecord.getEndTime().getTime() - remoteRecord.getStartTime().getTime());
//						totalBrowseTime += browseTime / 1000;    // 毫秒转化为秒
//					}
//				}
//			}
//			map.put(employee.getId(), totalBrowseTime);
//		}

		return map;
	}

	/**
	 * 获取浏览次数
	 * @param session
	 * @param userid
	 * @return
	 */
	public Map<String, Integer> getBrowseNumber(Session session, String userid,String startTime, String endTime) {
		Map<String, Integer> map = new HashMap<>();
		JSONObject param = new JSONObject();
		if (StringUtils.isNotBlank(userid)) {
			param.put("eids", userid);
		}
		if(StringUtils.isNotBlank(startTime)){
			param.put("startTime", startTime);
		}
		
		if(StringUtils.isNotBlank(endTime)){
			param.put("endTime", endTime);
		}
		employeeDao.getAllEmployeeTrainTime(session, param, map);

		return map;
	}

	/**
	 * 获取人员浏览记录集合
	 * @param employeeId 人员id
	 * @return
	 */
	public Integer  getEmployeeBrowseList(HttpServletRequest request , List<JSONObject> filterRecordList ) {

		List<JSONObject> recordList  = new ArrayList<JSONObject>();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);

		Integer total = 0;
		String employeeId = request.getParameter("id");
		Employee employee = employeeDao.findById(employeeId);

		String startTime = request.getParameter("startTime");
		String endTime =  request.getParameter("endTime");

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

		Date startDate = null;
		Date endDate = null;

		if(StringUtils.isNotBlank(startTime)){
			try {
				startDate = dateFormat.parse(startTime);
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}


		if(StringUtils.isNotBlank(endTime)){
			try {
				Date dateTemp = dateFormat.parse(endTime);
				// 获取当前时间
				Calendar calendar = Calendar.getInstance();
				calendar.setTime(dateTemp);
				// 让日期加一天
				calendar.add(Calendar.DAY_OF_YEAR, 1);
				// 清除小时、分钟、秒和毫秒字段
				calendar.set(Calendar.HOUR_OF_DAY, 0);
				calendar.set(Calendar.MINUTE, 0);
				calendar.set(Calendar.SECOND, 0);
				calendar.set(Calendar.MILLISECOND, 0);
				endDate = calendar.getTime();
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		List<RemoteRecord>  allDateList = employee.getRemoteRecordSetEx();

		for (RemoteRecord remoteRecord : allDateList) {			
			if( (startDate == null || remoteRecord.getStartTime().after(startDate)) &&
					(endDate == null || remoteRecord.getEndTime().before(endDate))
					){
				JSONObject jsonObject = remoteRecord.getJSONData();
				recordList.add(jsonObject);
			}	
		}		
		total = recordList.size();

		for(int i = startIndex ; i < (startIndex + rows) && i < total ; i++){
			filterRecordList.add(recordList.get(i));
		}

		return total;
	}

	public JSONObject queryRemoteNodeHistoryInner(HttpServletRequest request, Session session) {

		JSONObject returnObj = new JSONObject();

		JSONArray records = new JSONArray();
		int nTotalCount = 0;
		int nStartIndex =0;
		int nRowsCount = Integer.MAX_VALUE;

		nRowsCount = TableHelper.parseRows(request);//需要的数量
		nStartIndex = TableHelper.parseStartIndex(request );

		List<String> oFitlerList = new ArrayList<String>();
		
		if(request.getParameter("remoteNode") != null && !request.getParameter("remoteNode").toString().isEmpty() )
		{
			oFitlerList.add("R.remoteNode = \'" + request.getParameter("remoteNode") + "\'");
		}		

		//人名
		if(request.getParameter("name") != null && !request.getParameter("name").toString().isEmpty() )
		{
			oFitlerList.add("R.employee.name like \'%" + request.getParameter("name") + "%\'");
		}

		if (request.getParameter("startTime") != null && !request.getParameter("startTime").isEmpty()) {
			oFitlerList.add(" R.startTime >= \'" + request.getParameter("startTime") +"\'" );
		}
		if (request.getParameter("endTime") != null && !request.getParameter("endTime").isEmpty()) {
			oFitlerList.add(" R.endTime <= \'" + request.getParameter("endTime") +"\'" );
		}


		String order = "";
		if (StringUtils.isNotBlank(request.getParameter("sidx"))) {
			if(request.getParameter("sidx").equals( "name"))
			{
				order = " order by R.employee.name " + request.getParameter("sord").toString();
			}
			if(request.getParameter("sidx").equals(  "code"))
			{
				order = " order by R.employee.code " + request.getParameter("sord").toString();
			}
			if(request.getParameter("sidx").equals(  "startTime"))
			{
				order = " order by R.startTime " + request.getParameter("sord").toString();
			}
			if(request.getParameter("sidx").equals(  "endTime"))
			{
				order = " order by R.endTime " + request.getParameter("sord").toString();
			}
		}

		List<RemoteRecord> oRemoteRecordList =dao.findByHQL(session, "from RemoteRecord as R " + TableHelper.buildfilter(oFitlerList, true)+  order,RemoteRecord.class , nStartIndex, nRowsCount);
		nTotalCount = Integer.parseInt( dao.findCountByHQL(session, "select count(*) from RemoteRecord as R  "+ TableHelper.buildfilter(oFitlerList, true)  ).toString());

		for(RemoteRecord iter : oRemoteRecordList)
		{
			JSONObject oRow = new JSONObject();
			oRow.put("id",  iter.getId() );
			Employee employee = iter.getEmployee();
			if(employee != null){
				oRow.put("userID", employee.getId());
				oRow.put("userName", employee.getUserName() != null ? employee.getUserName() : "");
				oRow.put("name", employee.getName() != null ? employee.getName() : "");
				oRow.put("code", employee.getCode() != null ? employee.getCode() : "");
			}
			Date start = iter.getStartTime();
			Date end = iter.getEndTime();
			
			oRow.put("startTime", start != null ? CommonHelper.formatData(new Timestamp(start.getTime()),"yyyy-MM-dd HH:mm:ss") : "");
			oRow.put("endTime", end != null ? CommonHelper.formatData(new Timestamp(end.getTime()),"yyyy-MM-dd HH:mm:ss") : "");
			oRow.put("allTime", start != null && end != null ? CommonHelper.msecToTime((int)end.getTime() - (int)start.getTime()) : "");

			records.add(oRow);
		}		
		returnObj.put("records", records);
		returnObj.put("total", nTotalCount);
		return   returnObj;	
	}

	
	/**
	 * 云培训学习记录——浏览时长
	 * @param session
	 * @param request
	 */
	public JSONObject getRemoteRecordJSON(Session session, HttpServletRequest request) {
		RemoteRecord remoteRecord = null;
		String id = request.getParameter("RemoteRecordId");
		if (StringUtils.isBlank(id)) {
			return new JSONObject();
		} else {
			remoteRecord = dao.findById(session, id, RemoteRecord.class);
		}
		return remoteRecord.getJSONData();
	}
	
	public JSONObject loginCheckByCodeAndPwd(String code, String password) {
		String passwordStr="(\'"+password+"\',\'"+SMUtil.smEncrypt(password)+"\')";//密码字段，可能是加密后的字段，需要考虑未加密和加密两种可能	
		List<Employee> oResultList = this.employeeDao.findByHQL(" from Employee as E where E.code=\'" + code + "\' and E.password in " + passwordStr);
		
		JSONObject json = new JSONObject();
		if (oResultList != null && oResultList.size() != 0) {
			oResultList.get(0).getJSONData(json);
			return json;
		}
		return null;
	}
	
	/*
	 * 
	 * 同步人员
	 * "adminId": "88",
		"nickName": "liuzijun",
		"username": "liuzijun"			
	 * */
	public Employee  syncMainEmployee(RoleFeignResp param , Session oSession) {

		//绑定职务岗位
		Employee e=dao.findByPrimaryParamater(oSession,"from Employee as E where ( E.code =?0)",Employee.class,param.getAdminId());
		if(e == null){
			e= param.createEmployee(e);
			//增量同步判断是否存在，进行转岗等关联操作
			Department dp= dao.findByHQL(oSession,"from Department as D where D.class=Department  and D.parent is null", Department.class).get(0);
			//若当前成员未定岗或无岗位则加入到部门默认岗位中
			//加入到默认岗位中
			Quarters quarterItem= dao.findById(oSession,determined_quarter_id,Quarters.class);
			if(!dp.getWorkOutItemMap().containsKey(determined_quarter_id)) {

				WorkOutItem oItem = new WorkOutItem();

				oItem.setoQuarters(dao.findById(oSession,determined_quarter_id,Quarters.class));

				oItem.setNumber(100);

				oItem.setPrimary(false);

				oItem.setParent(dp);

				dp.getWorkOutItemMap().put(oItem.getoQuarters().getId(), oItem);
				dao.save(oSession,oItem);
			}
			e.setQuarters(quarterItem);
			
			//更新人员中职位map外键
			e.getQuarters().getEmployeeMapAll().add(e);
			
			e.setDepartment(dp);
		}
		dao.saveOrUpdate(oSession, e);

		//关联人员与EmployeePendingSet类
		EmployeePendingSet newEmpPendingSet=new EmployeePendingSet();

		newEmpPendingSet.setEmployee(e);

		dao.save(oSession,newEmpPendingSet);
		
		return e;
	}
	
	
	//更新权限角色下的人员
	public void updateRoleGroupEmployes(String roleId, JSONArray jsonArray, Session oSession) {
		RoleGroup roleGroup= null;
		if (roleId != null) {
 			roleGroup = dao.findById(oSession,roleId,RoleGroup.class);
 			if(roleGroup !=null){ 
 				//清空原有的人员列表
 				roleGroup.setEmployeeList(new ArrayList<Employee>());
 				if(jsonArray != null && !jsonArray.isEmpty()){
 					Set<RoleFeignResp> users=jsonArray.stream().map(x->
 					JSONObject.parseObject(x.toString(),RoleFeignResp.class)).
 							collect(Collectors.toSet());
 					if(users != null){
 						for(RoleFeignResp  user :  users){
 							//同步人员
 							Employee e = syncMainEmployee(user,oSession);
 							//增量同步角色组
 							roleGroup.getEmployeeList().add(e);
 						}
 					}
 				}
 			}
		}
	}
	
	/**
	 * 设置部门通用属性
	 *
	 * @param department  部门
	 * @param fullName    全称
	 * @param fullPath    全路径
	 * @param description 描述
	 */
	public void setDepartmentAttribute(Department department, String fullName, String fullPath, String description) {
		department.setName(fullName);
		// 公司类别作为全路径
		department.setCompanyType(fullPath);
		// 公司属性作为描述
		department.setCompanyAttr(description);
	}

	/**
	 * SupOS同步公司/部门
	 * 公司和部门都用Department，通过isCompany字段区分
	 * 不用原先的D.class=CompanyOrg区分因为CompanyOrg继承Department，SupOS逻辑为部门所属公司
	 * 没有公司无法创建部门，root是根节点，公司至少到一级子节点
	 * @param topic 事件主题
	 * @param event 事件类型
	 * @param param 事件内容
     */
	public JSONArray synSaaSDepartment(String topic, String event, JSONObject param) throws Exception {
		JSONArray idArray = new JSONArray();
		JSONArray body = param.getJSONArray("data");
		for (int i = 0; i < body.size(); i++) {
			JSONObject data = body.getJSONObject(i);
			String code = data.getString("code");
			String parentCode = data.getString("parentCode");
			String fullPath = data.getString("fullPath");
			String description = data.getString("description");
			if (topic.equals("COMPANY")) {
				Department company = null;
				String fullName = data.getString("fullName");
				if (event.equals("CREATE")) {
					company = new Department();
					List<Department> departmentList = departmentDao.findByHQL("from Department as D where D.code = \'" +
							parentCode + "\' and (D.deleted is null or D.deleted = 0) and D.class = Department");
					if (departmentList == null || departmentList.isEmpty()) {
						departmentList = departmentDao.findByHQL("from Department as D where D.parent is null " +
								"and (D.deleted is null or D.deleted = 0) and D.class = Department");
					}
					Department parent = departmentList.get(0);
					parent.getChildrenList().add(company);
					company.setParent(parent);
					company.setCode(code);
					setDepartmentAttribute(company, fullName, fullPath, description);
					company.setCreateTime(sdf.parse(param.getString("createTime")).getTime());
					company.setCompany(true);
					company.setDeleted(false);
					departmentDao.save(company);
				} else if (event.equals("UPDATE")) {
					company = departmentDao.findByHQL("from Department as D where D.code = \'" + code +
							"\' and D.isCompany = 1 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
					Department oldParent = company.getParent();
					if (!oldParent.getCode().equals(parentCode)) {
						oldParent.getChildrenList().remove(company);
						company.setParent(null);
						Department newParent = departmentDao.findByHQL("from Department as D where D.code = \'" + parentCode +
								"\' and D.isCompany = 1 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
						newParent.getChildrenList().add(company);
						company.setParent(newParent);
					}
					setDepartmentAttribute(company, fullName, fullPath, description);
					departmentDao.update(company);
				} else if (event.equals("DELETE")) {
					company = departmentDao.findByHQL("from Department as D where D.code = \'" + code +
							"\' and D.isCompany = 1 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
					Department parent = company.getParent();
					parent.getChildrenList().remove(company);
					company.setParent(null);
					company.setDeleted(true);
					departmentDao.update(company);
				}
				idArray.add(company.getId());
			} else if (topic.equals("DEPARTMENT")) {
				Department department = null;
				String name = data.getString("name");
				String companyCode = data.getString("companyCode");
				if (event.equals("CREATE")) {
					department = new Department();
					Department parent = null;
					List<Department> departmentList = new ArrayList<>();
					if (StringUtils.isNotBlank(parentCode)) {
						departmentList = departmentDao.findByHQL("from Department as D where D.code = \'" + parentCode +
								"\' and D.isCompany = 0 and (D.deleted is null or D.deleted = 0) and D.class = Department");
					}
					if (departmentList.isEmpty()) {
						departmentList = departmentDao.findByHQL("from Department as D where D.code = \'" + companyCode +
								"\' and D.isCompany = 1 and (D.deleted is null or D.deleted = 0) and D.class = Department");
					}
					parent = departmentList.get(0);
					parent.getChildrenList().add(department);
					department.setParent(parent);
					department.setCode(code);
					setDepartmentAttribute(department, name, fullPath, description);
					department.setCreateTime(sdf.parse(param.getString("createTime")).getTime());
					department.setCompany(false);
					department.setDeleted(false);
					departmentDao.save(department);
				} else if (event.equals("UPDATE")) {
					department = departmentDao.findByHQL("from Department as D where D.code = \'" + code +
							"\' and D.isCompany = 0 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
					Department parent = department.getParent();
					if (parent.getDeleted() || !parent.getCode().equals(parentCode)) {
						// 上级部门删除或变更
						// 不通过isCompany区分公司还是部门因为父节点可能是公司
						parent.getChildrenList().remove(department);
						department.setParent(null);
						parent = departmentDao.findByHQL("from Department as D where D.code = \'" + parentCode +
								"\' and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
						parent.getChildrenList().add(department);
						department.setParent(parent);
					}
					setDepartmentAttribute(department, name, fullPath, description);
					departmentDao.update(department);
				} else if (event.equals("DELETE")) {
					department = departmentDao.findByHQL("from Department as D where D.code = \'" + code +
							"\' and D.isCompany = 0 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
					Department parent = department.getParent();
					parent.getChildrenList().remove(department);
					department.setParent(null);
					department.setDeleted(true);
					departmentDao.update(department);
				}
				idArray.add(department.getId());
			}
		}
		
		return idArray;
	}

	/**
	 * 设置职位通用属性
	 * @param quarters 职位
	 * @param name 名称
	 * @param fullPath 全路径
	 * @param description 描述
	 */
	public void setQuartersAttribute(Quarters quarters, String name, String fullPath, String description) {
		quarters.setName(name);
		quarters.setRzyqDesc(fullPath);
		quarters.setStrDesc(description);
	}

	/**
	 * SupOS同步职位
	 * 职务默认都为PositionItem的根节点，新建WorkOutItem绑定部门和职位，没有层级关系，父编码和所属公司编码不用管
	 * WorkOutItem默认编制为100，是否为负责人职位为否
	 * @param topic 事件主题
	 * @param event 事件类型
	 * @param param 事件内容
	 */
	public JSONArray synSaaSQuarters(String topic, String event, JSONObject param) throws Exception {
		JSONArray idArray = new JSONArray();
		JSONArray body = param.getJSONArray("data");
		PositionItem positionItem = dao.findById(determined_position_item_id, PositionItem.class);
		for (int i = 0; i < body.size(); i++) {
			JSONObject data = body.getJSONObject(i);
			String code = data.getString("code");
			String departmentCode = data.getString("departmentCode");
			String name = data.getString("name");
			String fullPath = data.getString("fullPath");
			String description = data.getString("description");
			Quarters quarters = null;
			if (event.equals("CREATE")) {
				quarters = new Quarters();
				dao.save(quarters);
				WorkOutItem workOutItem = new WorkOutItem();
				workOutItem.setoQuarters(quarters);
				Department department = departmentDao.findByHQL("from Department as D where D.code = \'" + departmentCode +
						"\' and D.isCompany = 0 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
				workOutItem.setParent(department);
				workOutItem.setNumber(100);
				workOutItem.setPrimary(false);
				department.getWorkOutItemMap().put(quarters.getId(), workOutItem);
				dao.save(workOutItem);

				quarters.setCode(code);
				setQuartersAttribute(quarters, name, fullPath, description);
				quarters.setoPosition(positionItem);
				positionItem.getQuartersSet().add(quarters);
				quarters.setIsDel(false);
			} else if (event.equals("UPDATE")) {
				quarters = dao.findByHQL("from Quarters as Q where Q.code = \'" + code +
						"\' and (Q.isDel is null or Q.isDel = 0)", Quarters.class).get(0);
				WorkOutItem workOutItem = dao.findByHQL("from WorkOutItem as W where W.oQuarters.id = \'"
						+ quarters.getId() + "\'", WorkOutItem.class).get(0);
				Department oldDepartment = workOutItem.getParent();
				if (!oldDepartment.getCode().equals(departmentCode)) {
					// 改变了部门
					if (!oldDepartment.getWorkOutItemMap().isEmpty()) {
						oldDepartment.getWorkOutItemMap().remove(quarters.getId());
					}
					Department newDepartment = departmentDao.findByHQL("from Department as D where D.code = \'" + departmentCode +
							"\' and D.isCompany = 0 and (D.deleted is null or D.deleted = 0) and D.class = Department").get(0);
					workOutItem.setParent(newDepartment);
					newDepartment.getWorkOutItemMap().put(quarters.getId(), workOutItem);
					dao.update(workOutItem);
				}
				setQuartersAttribute(quarters, name, fullPath, description);
				dao.update(quarters);
			} else if (event.equals("DELETE")) {
				quarters = dao.findByHQL("from Quarters as Q where Q.code = \'" + code +
						"\' and (Q.isDel is null or Q.isDel = 0)", Quarters.class).get(0);
				quarters.setIsDel(true);
				quarters.getoPosition().getQuartersSet().remove(quarters);
				dao.update(quarters);
			}
			idArray.add(quarters.getId());
		}

		return idArray;
	}

	/**
	 * 设置人员通用属性
	 * @param employee 人员
	 * @param name 名称
	 * @param phone 手机号
	 * @param email 邮箱
	 * @param gender 性别(0-女，1-男)
	 * @param username 用户名
	 */
	public void setEmployeeAttribute(Employee employee, String name, String phone, String email, int gender, String username) {
		employee.setName(name);
		employee.setPhone(phone);
		employee.setEmail(email);
		if (gender == 1) {
			employee.setnSex(EmployeeSex.MAN);
		} else if (gender == 0) {
			employee.setnSex(EmployeeSex.WOMAN);
		}
		employee.setUserName(username);
	}

	/**
	 * SupOS同步人员
	 * 默认密码和用户名username相同
	 * @param topic 事件主题
	 * @param event 事件类型
	 * @param param 事件内容
	 */
	public JSONArray synSaaSEmployee(String topic, String event, JSONObject param) throws Exception {
		JSONArray idArray = new JSONArray();
		JSONArray body = param.getJSONArray("data");
		if (topic.equals("USER")) {
			// 避免PERSON还没处理完成就触发USER事件
			Thread.sleep(1000L);
		}
		for (int i = 0; i < body.size(); i++) {
			JSONObject data = body.getJSONObject(i);
			Employee employee = null;
			if (topic.equals("PERSON")) {
				String code = data.getString("code");
				String name = data.getString("name");
				String phone = data.getString("phone");
				String email = data.getString("email");
				int gender = data.getInteger("gender") != null ? data.getInteger("gender") : 1;
				String username = data.getString("username");
				String quartersCode = data.getString("positionCode");
				Quarters quarters = null;
				List<Quarters> quartersList = dao.findByHQL("from Quarters as Q where Q.code = \'" + quartersCode +
						"\' and (Q.isDel is null or Q.isDel = 0)", Quarters.class);
				if (quartersList != null && !quartersList.isEmpty()) {
					quarters = quartersList.get(0);
				} else {
					quarters = dao.findById(determined_quarter_id, Quarters.class);
				}
				WorkOutItem workOutItem = dao.findByHQL("from WorkOutItem as W where W.oQuarters.id = \'"
						+ quarters.getId() + "\'", WorkOutItem.class).get(0);
				Department department = workOutItem.getParent();
				if (event.equals("CREATE")) {
					employee = new Employee();
					employee.setCode(code);
					setEmployeeAttribute(employee, name, phone, email, gender, username);
					// 解密：CommonHelper.decryptStr(username);
					employee.setPassword(username != null ? username : name);
					employee.setDepartment(department);
					employeeDao.save(employee);
					department.getEmployeeAllList().add(employee);
					dao.update(department);
					employee.setQuarters(quarters);
					quarters.getEmployeeMapAll().add(employee);
					dao.update(quarters);
					employee.setCreateTime(sdf.parse(param.getString("createTime")).getTime());
					employee.setDeleted(false);
//					mediator.reBuildAllAuthorityCache();
//					addAntecedents(employee, quarters);
				} else if (event.equals("UPDATE")) {
					employee = employeeDao.findByHQL("from Employee as E where E.code = \'" + code +
							"\' and (E.deleted is null or E.deleted = 0) and E.class = Employee").get(0);
					Quarters oldQuarters = employee.getQuarters();
					if (!oldQuarters.getCode().equals(quartersCode)) {
						// 改变了职位
						if (!oldQuarters.getEmployeeMapAll().isEmpty()) {
							oldQuarters.getEmployeeMapAll().remove(employee);
							dao.update(oldQuarters);
						}
						employee.getDepartment().getEmployeeAllList().remove(employee);
						employee.setQuarters(quarters);
						quarters.getEmployeeMapAll().add(employee);
						dao.update(quarters);
						employee.setDepartment(department);
						department.getEmployeeAllList().add(employee);
						dao.update(department);
//						this.getMediator().updateQuarters(dao.getSession(), oldQuarters.getId());
//						this.getMediator().updateQuarters(dao.getSession(), quarters.getId());
//						mediator.reBuildAllAuthorityCache();
						// 履历变动
//						addAntecedents(employee, oldQuarters);
					}
					setEmployeeAttribute(employee, name, phone, email, gender, username);
					employeeDao.update(employee);
				} else if (event.equals("DELETE")) {
					employee = employeeDao.findByHQL("from Employee as E where E.code = \'" + code +
							"\' and (E.deleted is null or E.deleted = 0) and E.class = Employee").get(0);
					if (!employee.getQuarters().getEmployeeMapAll().isEmpty()) {
						employee.getQuarters().getEmployeeMapAll().remove(employee);
						dao.update(employee.getQuarters());
					}
					employee.getDepartment().getEmployeeAllList().remove(employee);
					dao.update(employee.getDepartment());
					employee.setDeleted(true);
					employeeDao.update(employee);
				}
			} else if (topic.equals("USER")) {
				String personCode = data.getString("personCode");
				String username = data.getString("username");
				int accountType = data.getInteger("accountType") != null ? data.getInteger("accountType") : 0;
				int status = data.getInteger("status") != null ? data.getInteger("status") : 0;
				employee = employeeDao.findByHQL("from Employee as E where E.code = \'" + personCode +
						"\' and (E.deleted is null or E.deleted = 0) and E.class = Employee").get(0);
				if (event.equals("CREATE") || event.equals("UPDATE")) {
					employee.setUserName(username);
					employee.setIsAdminUser(accountType == 1);
					employee.setnState(status == 1 ? EmployeeState.LEAVE : EmployeeState.WORK);
				} else if (event.equals("DELETE")) {
					employee.setDeleted(true);
				}
				employeeDao.update(employee);
			}
			idArray.add(employee.getId());
		}

		return idArray;
	}

	/**
	 * 履历变动
	 * @param employee 人员
	 * @param quarters 职位
	 */
	public void addAntecedents(Employee employee, Quarters quarters) {
		Antecedents ants = new Antecedents();
		ants.setEmployee(employee);
		ants.setDepart(employee.getDepartment());
		if (employee.getAntecedents() != null && !employee.getAntecedents().isEmpty()) {
			List<Antecedents> antecedentsList = employee.getAntecedents().stream().sorted(
					Comparator.comparing(Antecedents::getTime).reversed()
			).collect(Collectors.toList());
			if (antecedentsList != null && !antecedentsList.isEmpty()) {
				ants.setPastAnte(antecedentsList.get(0));
			}
		}
		ants.setQuarters(quarters);
		ants.setTime(new Timestamp(System.currentTimeMillis()));
		dao.save(ants);
	}

	/**
	 * SaaS化同步组织数据
	 * @param param 推送的数据
	 * @return 对象id集合
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deliverySupOS(JSONObject param) {
		JSONArray idArray = new JSONArray();
		String topic = param.getString("topic");
		String event = param.getString("event");
		try {
			if (topic.equals("COMPANY") || topic.equals("DEPARTMENT")) {
				idArray = synSaaSDepartment(topic, event, param);
			} else if (topic.equals("POSITION")) {
				idArray = synSaaSQuarters(topic, event, param);
			} else if (topic.equals("PERSON") || topic.equals("USER")) {
				idArray = synSaaSEmployee(topic, event, param);
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e);
			return OperResult.CreateResult(OperResult.Failed, e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success, idArray.toJSONString());
	}
	public void addYSYBatchSysnUserTask(JSONArray batch) {
		YSYBatchSysnUserTask.getInstance().addTask(batch);								    	
	}
	
	public JSONObject ysyVerifyCheckToken(HttpServletRequest request) throws Exception {
		JSONObject ret =new JSONObject();
		try{
			String ysyToken  = request.getParameter("stoken");
			String requestOrgUrl = GlobalInfo.getValueFromYSYBaseConfig("baseUserUrl")+"SSO/DirectAuthLogin/GetAuthInfo";
			JSONObject paramOrgObj =new JSONObject();
			paramOrgObj.put("token", ysyToken);
			JSONObject sysnOrgRet =  CommonHelper.YSYEntryPost(requestOrgUrl, System.currentTimeMillis(), paramOrgObj.toString());
			LOGGER.info("YSYSYN-ysyVerifyCheckToken-repson data is :"+sysnOrgRet.toJSONString());
			
			if(sysnOrgRet.getBooleanValue("status") ){

				JSONObject  allUserData = JSONObject.parseObject(sysnOrgRet.getString("data"));
				String username = allUserData.getString("Username");
				if(StringUtils.isNotEmpty(username)){

					Employee emp = dao.findByPrimaryParamater(dao.getSession(),"from Employee as E where E.code=?0",Employee.class,username);
					if(emp != null ){
						String accessToken= TokenUtil.getToken(emp.getId());
						ret.put("token", accessToken);
						ret.put("userId", emp.getId());
						ret.put("UserName", emp.getName());
						ret.put("UserId", emp.getId());
						ret.put("_Department", emp.getDepartment() == null?"":emp.getDepartment().getName());
						ret.put("_Quarters", emp.getQuarters() == null?"":emp.getQuarters().getName());
						ret.put("_Email", emp.getEmail() == null?"":emp.getEmail() );
						redisStringUtil.set(accessToken, ret.toString());
						GlobalInfo.updateThreadLocal(ret);
					} 
				}
			}
		}catch(Exception ex){
			ex.printStackTrace();
			LOGGER.error("YSYSYN-ysyVerifyCheckToken-exception is :"+ex.toString());
		}
		return ret;	
	}

	
}
