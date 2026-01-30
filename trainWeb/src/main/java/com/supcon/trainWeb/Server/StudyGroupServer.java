package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.TableObj.TableOperResult;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeWeb.dao.DepartmentDao;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.StudyGroupMemberDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.ApplyAddSGroupTable;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.QuestionnaireMemAsetsObj;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.SGRoundRecord;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupMember;
import com.supcon.trainWeb.Entity.StudyGroupWorkFlowInstance;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import com.supcon.trainWeb.JobTaskReceiver.StudyGroupJobTaskReceiver;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Component
public class StudyGroupServer {
	
	private final Logger logger = LoggerFactory.getLogger(StudyGroupServer.class);
	
	private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	
	private static DecimalFormat df = new DecimalFormat("0.00");

	private static BigDecimal zero = BigDecimal.ZERO;
	
	private static BigDecimal hundred = BigDecimal.valueOf(100);
	
	@Autowired
	private BaseDaoNoGenericsImp dao;
	@Autowired
	private EmployeeDao employeeDao;
	@Autowired
	public TrainWebServer trainWebServer;
	@Autowired
	public CourseServer courseServer;
	@Autowired
	public StudyGroupMemberDao studyGroupMemberDao;
	@Autowired
	private DepartmentDao departmentDao;
	@Autowired
	private RedisStringUtil redisStringUtil;
	
	public EmployeeDao getEmployeeDao() {
		return employeeDao;
	}

	public void setEmployeeDao(EmployeeDao employeeDao) {
		this.employeeDao = employeeDao;
	}

	/**
	 * 新建或修改学习项目
	 * @param request
	 * @param fromFile
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addOrEditStudyGroup(HttpServletRequest request, MultipartFile fromFile) {
		StudyGroup studyGroup = null;
		JSONObject oldStudyGroup = new JSONObject();
		Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
		try {
			if (StringUtils.isNotBlank(request.getParameter("id"))) {
				studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
				oldStudyGroup = studyGroup.getJSONData();
			} else {
				studyGroup = new StudyGroup();
				studyGroup.setId(UUID.randomUUID().toString());
				studyGroup.setCode(GlobleCodeMsg.getInstance().getMaxStudyGroupStr(dao, dao.getSession()));
				studyGroup.setCreateBy(employee);
				studyGroup.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
				studyGroup.getAdminSet().add(employee);
			}
			
			if (StringUtils.isNotBlank(request.getParameter("name"))) {
				if (StringUtils.isBlank(request.getParameter("id")) || !studyGroup.getName().equals(request.getParameter("name"))) {
					int dumplicateName = Integer.parseInt(dao.findCountByHQL(
							"select count(*) from StudyGroup as E where E.name = \'" + request.getParameter("name") + "\' and (E.isPart is null or E.isPart = 0) and " +
									"E.class = StudyGroup").toString());
					if (dumplicateName > 0) {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0742"));
					}
				}
				studyGroup.setName(request.getParameter("name"));
			}
			if (StringUtils.isNotBlank(request.getParameter("startTime")) && !request.getParameter("startTime").equals("null")) {
				studyGroup.setStartTimeTamp(sdf.parse(request.getParameter("startTime")));
			} else {
				studyGroup.setStartTimeTamp(null);
			}
			if (StringUtils.isNotBlank(request.getParameter("endTime")) && !request.getParameter("endTime").equals("null")) {
				studyGroup.setEndTimeTamp(sdf.parse(request.getParameter("endTime")));
			} else {
				studyGroup.setEndTimeTamp(null);
			}
			if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
				CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
				studyGroup.setType(commTree);
			}
			
			studyGroup.setWfid(request.getParameter("wfid"));
			
			if (StringUtils.isNotBlank(request.getParameter("isOpen"))) {
				String isOpen = request.getParameter("isOpen");
				if (isOpen.equals("1")) {
					studyGroup.setIsOpen(true);
				} else {
					if (!Boolean.parseBoolean(isOpen)) {
						studyGroup.setIsOpen(false);
					} else if (Boolean.parseBoolean(isOpen)) {
						studyGroup.setIsOpen(true);
					}
				}
				if(studyGroup.getIsOpen() && StringUtils.isBlank(studyGroup.getWfid()))
				{
					return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1919"));
				}
 			}
			if (StringUtils.isNotBlank(request.getParameter("intruction"))) {
				studyGroup.setIntruction(request.getParameter("intruction"));
			}
			if (StringUtils.isNotBlank(request.getParameter("visible"))) {
				if (request.getParameter("visible").equals("0") || request.getParameter("visible").equals("1")) {
					if (request.getParameter("visible").equals("0")) {
						studyGroup.setVisible(false);
					} else if (request.getParameter("visible").equals("1")) {
						studyGroup.setVisible(true);
					}
				} else {
					if (!Boolean.parseBoolean(request.getParameter("visible"))) {
						studyGroup.setVisible(false);
					} else if (Boolean.parseBoolean(request.getParameter("visible"))) {
						studyGroup.setVisible(true);
					}
				}
			}
			
			if (StringUtils.isNotBlank(request.getParameter("isNeedCert"))) {
 				String isNeedCert = request.getParameter("isNeedCert");
				
				if(isNeedCert.equals("0") && studyGroup.getNeedCert()) {//当前取消绑定证书，原始绑定了证书
 					if(studyGroup.hasMemberCompleted(dao)) {//判断是否有学员完成了学习项目
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0248"));
					}
				}else if(isNeedCert.equals("1") && !studyGroup.getNeedCert()) {//当前绑定证书，原始未绑定证书
					if(studyGroup.hasMemberCompleted(dao)) {//判断是否有学员完成了学习项目
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0249"));
					}
					
				}else if(isNeedCert.equals("1") && studyGroup.getNeedCert()) {//判断绑定的证书是否更改

					String certId =  request.getParameter("certId") != null ? request.getParameter("certId") : "";
					String currentCertId = studyGroup.getFirstCertSet() != null ? studyGroup.getFirstCertSet().getId() : "";
					if(StringUtils.isNotBlank(certId) && StringUtils.isNotBlank(certId) && !currentCertId.equals(certId)) {
						if(studyGroup.hasMemberCompleted(dao)) {//判断是否有学员完成了学习项目
							return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0250"));
						}
					}
				}
								
				
				studyGroup.setNeedCert(isNeedCert.equals("0") ? false : true);
				
				if(studyGroup.getNeedCert())
				{
					if( StringUtils.isNotBlank(request.getParameter("certId"))){
						TrainingCert cert = dao.findById(request.getParameter("certId"), TrainingCert.class);
						studyGroup.setCertSet(new HashSet<TrainingCert>());
						if(cert != null){
							studyGroup.getCertSet().add(cert);
						}
					}
				}
 			}
			
			// 封面
			if (fromFile != null) {
				// 获取上传的原始文件名
				String fileName = fromFile.getOriginalFilename();
				// 获取文件后缀
				String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
				// 设置文件上传路径
				String filePath = "/" + FileDirectory_Enum.uploadTrainHeadPath + "/" + UUID.randomUUID().toString() + fileSuffix;    // 相对路径
				DistributionBaseMgr.upload(fromFile, filePath);    // 写入到文件
				// 删除源文件
				if (StringUtils.isNotBlank(studyGroup.getImgServerPath())) {
					DistributionBaseMgr.deleteFile(studyGroup.getImgServerPath());
				}
				studyGroup.setImgServerPath(filePath);
			}
			
			if (StringUtils.isNotBlank(request.getParameter("id"))) {
				dao.update(studyGroup);
			} else {
				dao.save(studyGroup);
			}

			// 操作日志
			JSONArray logParams = new JSONArray();
			String logDesc = "";
			if (StringUtils.isNotBlank(request.getParameter("id"))) {
				logDesc = "x_0756";
				// 只显示被修改过的属性
				if (!oldStudyGroup.get("code").equals(studyGroup.getCode())) {
					logParams.add("4000_43" + ":" + oldStudyGroup.get("code") + "-->" + studyGroup.getCode());
				}
				if (!oldStudyGroup.get("name").equals(studyGroup.getName())) {
					logParams.add("z_0573" + ":" + oldStudyGroup.get("name") + "-->" + studyGroup.getName());
				}
				if (!oldStudyGroup.get("typeid").equals(studyGroup.getType().getId())) {
					logParams.add("z_0577" + ":" + oldStudyGroup.get("type") + "-->" + studyGroup.getType().getName());
				}
			} else {
				logDesc = "z_0565";
				logParams.add("4000_43" + ":" + studyGroup.getCode());
				logParams.add("z_0573" + ":" + studyGroup.getName());
				logParams.add("z_0577" + ":" + studyGroup.getType().getName());
			}
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc, logParams.toJSONString());
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	// 查询当前人员所有审批过程中的学习项目申请表单
	public Set<String> getAllApplyingSet(BaseDaoNoGenericsImp dao, String eid) {
		Set<String> set = new HashSet<String>();
		List<ApplyAddSGroupTable> tableList = dao.findByHQL("from ApplyAddSGroupTable as TB where TB.state = 0 and TB.employee.id = \'" + eid + "\'", ApplyAddSGroupTable.class);
		if (tableList != null && tableList.size() > 0) {
			for (ApplyAddSGroupTable table : tableList) {
				if (table.getStudyGroup() != null) {
					set.add(table.getStudyGroup().getId());
				}
			}
		}
		
		return set;
	}
	
	/**
	 * 申请加入学习项目
	 * @param request
	 * @return
	 */
	public JSONObject addStudyGroup(HttpServletRequest request) {
		JSONObject workflowObj = new JSONObject();
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();
			Map<String, String[]> param = new HashMap<String, String[]>();

			param.put("wfid", new String[1]);
			param.put("TableType", new String[1]);
			param.get("TableType")[0] = ApplyAddSGroupTable.tableName;
			
			param.put("actionStartId", new String[1]);
			param.get("actionStartId")[0] = dao.findById(session, request.getParameter("id"), StudyGroup.class).getWfid();
			
			param.put("oper", new String[1]);
			param.get("oper")[0] = TableOperResult.sub;
			
			param.put("typeid", new String[1]);
			param.get("typeid")[0] = "ffff";
			
			param.put("_creater", new String[1]);
			param.get("_creater")[0] = "";
			
			param.put("studyGroupId", new String[1]);
			param.get("studyGroupId")[0] = request.getParameter("id");
			
			param.put("employeeid", new String[1]);
			param.get("employeeid")[0] = GlobalInfo.getUserInfo();
			
			param.put("remark", new String[1]);
			param.get("remark")[0] = request.getParameter("remark");
			
			param.put("nextdeal", new String[1]);
			param.get("nextdeal")[0] = request.getParameter("nextdeal");
			
			try {
				workflowObj = trainWebServer.getMediator().dealWorkFlow(session, param);
			} catch (Exception e) {
				return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}
			
			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}
		}
		
		return OperResult.CreateResult(OperResult.Success, workflowObj.toString());
	}
	
	/**
	 * 查询学习项目
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryStudyGroup(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;
		List<StudyGroup> studyGroupList = new ArrayList<StudyGroup>();
		//筛选指定人的学习项目
		String searchEmpId = StringUtils.isNotBlank(request.getParameter("empid")) ? request.getParameter("empid") : GlobalInfo.getUserInfo();
		Employee curEmployee = dao.findById(searchEmpId, Employee.class);
		Set<String> applyingStudyGroupIds = getAllApplyingSet(dao, searchEmpId);
		
		List<String> filterList = new ArrayList<String>();
		filterList.add("(E.isPart is null or E.isPart = 0)");
		filterList.add("E.class = StudyGroup");
		if (StringUtils.isNotBlank(request.getParameter("selecttype"))) {
			if (request.getParameter("selecttype").equals("forTemplate")) {
				filterList.add("E.isTemplate = 1");
			} else if (request.getParameter("selecttype").equals("forcenter")) {
				filterList.add("E.isOpen != 0");
				filterList.add("E.state = 1");
				filterList.add("(E.isClose is null or E.isClose = 0)");
			}
		} else {
			filterList.add("(E.isTemplate is null or E.isTemplate = 0)");
		}
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
		}
		if (StringUtils.isNotBlank(request.getParameter("type"))) {
			filterList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
		}
		if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
			if (StringUtils.isNotBlank(request.getParameter("selecttype")) && request.getParameter("selecttype").equals("forTemplate")) {
				CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
				List<CommTree> children = new ArrayList<>();
				commTree.getAllChildrenList(children);
				String str = "";
				for (CommTree child : children) {
					if (str.isEmpty()) {
						str = "\'" + child.getId() + "\'";
					} else {
						str += ",\'" + child.getId() + "\'";
					}
				}
				if (!str.isEmpty()) {
					filterList.add("E.type.id in (" + str + ")");
				}
			} else {
				filterList.add("E.type.id = \'" + request.getParameter("typeid") + "\'");
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("code"))) {
			filterList.add("E.code like \'%" + request.getParameter("code") + "%\'");
		}
		// 发布状态
		if (StringUtils.isNotBlank(request.getParameter("state")) && !request.getParameter("state").equals("-1")) {
			filterList.add("E.state = " + Integer.parseInt(request.getParameter("state")));
		}
		// 结案状态
		if (StringUtils.isNotBlank(request.getParameter("isClose")) && !request.getParameter("isClose").equals("-1")) {
			if (request.getParameter("isClose").equals("0")) {
				filterList.add("(E.isClose is null or E.isClose = 0)");
			}
			if (request.getParameter("isClose").equals("1")) {
				filterList.add("E.isClose = 1");
			}
		}
		if (StringUtils.isNotBlank(request.getParameter("auth_range"))) {
			JSONObject ret = CommonHelper.createAuthorityFilterByCode(request.getParameter("auth_range"), trainWebServer.getMediator(), "E.createBy");
			 if(!ret.containsKey(Authority.isaddmin))
			 {
				 List<String> idList = dao.getSession().createSQLQuery("select id from StudyGroup where '" + GlobalInfo.getUserInfo() + 
						 "' in (select Employee_id from StudyGroup_Employee adminset1_ where StudyGroup.id = StudyGroup_id)").list();
				 String adminFilter = "";
				 for (String id : idList) {
					 if (adminFilter.isEmpty()) {
						 adminFilter = "\'"+ id +"\'";
					 } else {
						 adminFilter += ",\'"+ id +"\'";
					 }
				 }
				 if (!adminFilter.isEmpty()) {
					 adminFilter = " E.id in (" + adminFilter + ")";
				 }
				 List<String> filter = new ArrayList<String>();
				 filter.add(adminFilter);
				 filter.add(ret.getString("cmd"));
				 filterList.add(TableHelper.buildOrfilter(filter));
			 }
		}
		
		String order = "";
		if (StringUtils.isBlank(request.getParameter("sidx"))) {
			order = " order by E.createTime desc";
		} else {
			if (request.getParameter("sidx").equals("code")) {
				order = " order by E.code " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").equals("name")) {
				order = " order by E.name " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("type")) {
				order = " order by E.type.name " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("startTime")) {
				order = " order by E.startTimeTamp " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("endTime")) {
				order = " order by E.endTimeTamp " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("createBy")) {
				order = " order by E.createBy.name " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("createTime")) {
				order = " order by E.createTime " + request.getParameter("sord").toString();
			}
			if (request.getParameter("sidx").toString().equals("state")) {
				order = " order by E.state " + request.getParameter("sord").toString();
			}
		}
		studyGroupList = dao.findByHQL("from StudyGroup as E " + TableHelper.buildfilter(filterList, true) + order, StudyGroup.class, startIndex, rows);
		total = Integer.parseInt(dao.findCountByHQL("select count(*) from StudyGroup as E " + TableHelper.buildfilter(filterList, true)).toString());
		
		for (StudyGroup studyGroup : studyGroupList) {
			DataRow dataRow = dataTable.newRow();
			dataRow.setValue("id", studyGroup.getId());
			dataRow.setValue("code", studyGroup.getCode() != null ? studyGroup.getCode() : "");
			dataRow.setValue("name", studyGroup.getName() != null ? studyGroup.getName() : "");
			if (studyGroup.getType() != null) {
				dataRow.setValue("type", studyGroup.getType().showCompleteContractor());
				dataRow.setValue("typeid", studyGroup.getType().getId());
			}
			dataRow.setValue("startTime", studyGroup.getStartTimeTamp() != null ? CommonHelper.formatData(studyGroup.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
			dataRow.setValue("endTime", studyGroup.getEndTimeTamp() != null ? CommonHelper.formatData(studyGroup.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
			dataRow.setValue("createBy", studyGroup.getCreateBy() != null ? studyGroup.getCreateBy().getName() : "");
			dataRow.setValue("createTime", studyGroup.getCreateTime() != null ? CommonHelper.formatData(studyGroup.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");
			dataRow.setValue("state", studyGroup.getStateText());
			dataRow.setValue("isClose", studyGroup.getIsClose() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677"));
			dataRow.setValue("intruction", studyGroup.getIntruction() != null ? studyGroup.getIntruction() : "");
			dataRow.setValue("wfid", StringUtils.isNotBlank(studyGroup.getWfid()) ? studyGroup.getWfid() : "");
			dataRow.setValue("visible", studyGroup.getVisible());
			dataRow.setValue("isOpen", studyGroup.getIsOpen());
			dataRow.setValue("fromFile", studyGroup.getImgServerPath() != null ? studyGroup.getImgServerPath() : "");
			dataRow.setValue("hasin", curEmployee != null ? studyGroup.hasMember(curEmployee) : false);
			dataRow.setValue("hasapply", applyingStudyGroupIds.contains(studyGroup.getId()));
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	
	/**
	 * 学习项目复制
	 * @param request
	 * @param fromFile
	 * @return
	 * @throws Exception
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject copyStudyGroup(HttpServletRequest request, MultipartFile fromFile) throws Exception {
		if (StringUtils.isBlank(request.getParameter("name"))) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0573") + LangHelper.getMessage("auto_1421"));
		}
		String id = request.getParameter("id");
		Boolean copyMember = request.getParameter("copyMember") != null ? request.getParameter("copyMember").equals("true") : false;
		StudyGroup studyGroup = dao.findById(id, StudyGroup.class);
		StudyGroup c_studyGroup = studyGroup.copy(dao.getSession(), dao, copyMember);
		c_studyGroup.setIsTemplate(false);
		c_studyGroup.Update(request, fromFile, dao);
		
		String fileUrl = "";
		if (StringUtils.isNotBlank(c_studyGroup.getImgServerPath())) {
			fileUrl = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), c_studyGroup.getImgServerPath());
		}
		
		JSONObject obj = new JSONObject();
		obj.put("studyGroupId", c_studyGroup.getId());
		obj.put("fileUrl", fileUrl);
		
		return OperResult.CreateResult(OperResult.Success, obj.toString());
	}

	/**
	 * 发布/停止
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject publishOrStop(HttpServletRequest request) {

		StudyGroup sGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		
		String canReview=request.getParameter("canReview") != null ? request.getParameter("canReview") : "";// -1不做改变，0关闭，1发布
		if(!canReview.isEmpty()) {
			//发布状态不做改变则不处理
			if(canReview.equals("-1") || 
					( canReview.equals("0") && sGroup.getState() == TrainState.nopublish ) || 
					( canReview.equals("1") && sGroup.getState() == TrainState.publish )) {
				return OperResult.CreateResult(OperResult.Success,sGroup.getState().toString());
			}
		}
		

		if (sGroup.getState() ==  TrainState.publish) {
			sGroup.setState( TrainState.nopublish);
		} else {
			sGroup.setState( TrainState.publish);
		}
		List<StudyGroupsRound> roundTask= sGroup.getStudyGroupsRoundListInOrder();
		int trainNum = 0;
		for(StudyGroupsRound round : roundTask)
		{
			for(StudyGRTask iter : round.getStudyGRTasksInOrder() ) {
				if (iter == null) {
					continue;
				}
				trainNum++;
				
				if(iter.getExamination()!= null)
				{
					if(iter.getExamination().getPaper() == null){
						return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0604")+":"+round.getName()+LangHelper.getMessage("z_0605")+":"+iter.getExamination().getName()+LangHelper.getMessage("auto_1922"));
					}
					if(iter.getExamination().getPaper().getTaskEnum() == Task_Enum.FIXED){
						String str =iter.getExamination().getPaper().checkPaper(dao);

						if(!str.isEmpty())
						{
							return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0604")+":"+round.getName()+LangHelper.getMessage("z_0605")+":"+ iter.getExamination().getName()+"--"+str);

						}
					}else if(!iter.getExamination().checkPaperState()) {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0604")+":"+round.getName()+LangHelper.getMessage("z_0605")+":"+ iter.getExamination().getName()+"--"+LangHelper.getMessage("l_0005"));
					}
					iter.getExamination().setState(sGroup.getState());
				}else if(iter.getCourse() != null)	{
					List<CourseTaskBase> courseTaskBases=iter.getCourse().getCourseTaskBaseList();				
					for (CourseTaskBase courseTaskBase : courseTaskBases) {
						if(courseTaskBase.getType().equals("examinationtask")) {
							CourseTaskExamination courseTaskExamination = (CourseTaskExamination) courseTaskBase;
							if(courseTaskExamination.getExaminationPaper() == null){
								return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0604")+":"+round.getName()+LangHelper.getMessage("z_0606")+"--"+iter.getCourse().getName()+"--"+LangHelper.getMessage("z_0607")+":"+courseTaskExamination.getTitle()+""+LangHelper.getMessage("auto_1924")+"");
							}

							String str = courseTaskExamination.getExaminationPaper().checkPaper(dao);

							if(!courseTaskExamination.getExaminationPaper().getTaskEnum().equals(Task_Enum.FIXED)) {

								str=courseTaskExamination.checkPaperState(str);
							}

							if(!str.isEmpty())
							{
								return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0604")+":"+round.getName() +LangHelper.getMessage("z_0606")+"--"+iter.getCourse().getName()+"--"+LangHelper.getMessage("z_0607")+":"+courseTaskExamination.getTitle()+""+LangHelper.getMessage("auto_1672")+"" + str);
							}

						}
						
					}
					
					iter.getCourse().setState(sGroup.getState());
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
								return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0604")+":"+round.getName()+LangHelper.getMessage("z_0606")+"--"+iter.getCourse().getName()+":"+strCourseTask);
	
							}
						}
					
					}
				}
			}
		}
		//操作日志
		JSONArray logArray=new JSONArray();
		logArray.add("4000_43"+":"+sGroup.getCode());
		logArray.add("z_0572"+":"+sGroup.getName());
		if(sGroup.getState()==TrainState.publish) {
			
			if( roundTask.size() == 0 || trainNum == 0) {
				return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0233"));
        	}
			
			String error = sGroup.checkTaskWithinTime(request);
			if(!error.isEmpty()) {
				return OperResult.CreateResult(OperResult.Failed,error);
			}
			
			
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0608",logArray.toJSONString());
			
			 JSONObject param1=new JSONObject();
			 param1.put("id", sGroup.getId());
			 param1.put("type","publish");
			 TrainWebReportJobTask.getInstance().addEvent(dao.getSession() ,WebReportEvent.STUDYGROUP_PUBLIC, param1); 
			 
		}else {
			this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "z_0609",logArray.toJSONString());
		}
		dao.update(sGroup);

		return OperResult.CreateResult(OperResult.Success,sGroup.getState().toString());
	}
	
	/**
	 * 转化为模板
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject changeToTemplate(HttpServletRequest request) throws Exception {
		JSONObject param=new JSONObject();
		param.put("ids", request.getParameter("ids"));
		param.put("token", request.getParameter("token"));
		dao.getMqSend().send(StudyGroupJobTaskReceiver.exchangs.templateChangeExchange.toString(),StudyGroupJobTaskReceiver.routeKey.templateKey.toString(), param);
		return OperResult.CreateResult(OperResult.Success,LangHelper.getMessage("x_0251"));
	}
	
	/**
	 * 添加学习项目成员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember(HttpServletRequest request) {
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getIsClose()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		Set<String> existEmployeeIds = new HashSet<String>();
		List<MemberBasic> existMemberList = studyGroup.getCourseMemberAllList();
		for (MemberBasic memberBasic : existMemberList) {
			if (memberBasic.getEmployee() != null) {
				existEmployeeIds.add(memberBasic.getEmployee().getId());
			}
		}
		
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			if (existEmployeeIds.contains(data.getString("id"))) {
				continue;
			}
			StudyGroupMember studyGroupMember = new StudyGroupMember();
//			studyGroupMember.setId(UUID.randomUUID().toString());
			studyGroupMember.setEmployee(employeeDao.findById(data.getString("id")));
			studyGroupMemberDao.save(studyGroupMember);
			studyGroup.getCourseMemberAllList().add(studyGroupMember);
			studyGroupMember.setOwner(studyGroup);
			dao.update(studyGroup);
		}
		
		updateStudyGroupMember(dao.getSession(),studyGroup.getId());
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加学习项目成员——部门
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Department(HttpServletRequest request) {
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getIsClose()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		List<MemberBasic> existMemberList = studyGroup.getCourseMemberAllList();
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			// 过滤已经添加的人员
			boolean flag = false;
			for (int j = 0; j < existMemberList.size(); j++) {
				MemberBasic memberBasic = existMemberList.get(j);
				if (memberBasic.getDepartment() != null && memberBasic.getDepartment().getId().equals(data.getString("id"))) {
					flag = true;
					break;
				}
			}
			if (flag) {
				continue;
			}
			
			StudyGroupMember studyGroupMember = new StudyGroupMember();
//			studyGroupMember.setId(UUID.randomUUID().toString());
			Department department = departmentDao.findById(data.getString("id"));
			studyGroupMember.setDepartment(department);
			studyGroupMember.setOwner(studyGroup);
			studyGroupMemberDao.save(studyGroupMember);
			studyGroup.getCourseMemberAllList().add(studyGroupMember);
			dao.update(studyGroup);
		}
		updateStudyGroupMember(dao.getSession(),studyGroup.getId());
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 添加学习项目成员——职位
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject addMember_Quarters(HttpServletRequest request) {
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getIsClose()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		List<MemberBasic> existMemberList = studyGroup.getCourseMemberAllList();
		JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
		for (int i = 0; i < datas.size(); i++) {
			JSONObject data = datas.getJSONObject(i);
			// 过滤已经添加的人员
			boolean flag = false;
			for (int j = 0; j < existMemberList.size(); j++) {
				MemberBasic memberBasic = existMemberList.get(j);
				if (memberBasic.getQuarters() != null && memberBasic.getQuarters().getId().equals(data.getString("id"))) {
					flag = true;
					break;
				}
			}
			if (flag) {
				continue;
			}
			
			StudyGroupMember studyGroupMember = new StudyGroupMember();
//			studyGroupMember.setId(UUID.randomUUID().toString());
			Quarters quarters = dao.findById(data.getString("id"), Quarters.class);
			studyGroupMember.setQuarters(quarters);
			studyGroupMember.setOwner(studyGroup);
			studyGroupMemberDao.save(studyGroupMember);
			studyGroup.getCourseMemberAllList().add(studyGroupMember);
			dao.update(studyGroup);
		}
		updateStudyGroupMember(dao.getSession(),studyGroup.getId());
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 导入学习项目成员
	 * @param request
	 * @param employeeSet
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getIsClose()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		
		Set<String> existEmployeeIds = new HashSet<String>();
		List<MemberBasic> existMemberList = studyGroup.getCourseMemberAllList();
		for (MemberBasic memberBasic : existMemberList) {
			if (memberBasic.getEmployee() != null) {
				existEmployeeIds.add(memberBasic.getEmployee().getId());
			}
		}
		
		for (Employee employee : employeeSet) {
			if (existEmployeeIds.contains(employee.getId())) {
				continue;
			}
			StudyGroupMember studyGroupMember = new StudyGroupMember();
//			studyGroupMember.setId(UUID.randomUUID().toString());
			studyGroupMember.setEmployee(employee);
			studyGroupMemberDao.save(studyGroupMember);
			existMemberList.add(studyGroupMember);
			studyGroupMember.setOwner(studyGroup);
			dao.update(studyGroup);
		}
		updateStudyGroupMember(dao.getSession(),studyGroup.getId());
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 删除学习项目成员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteMember(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();

			StudyGroup studyGroup = dao.findById( oSession,request.getParameter("ownerid"), StudyGroup.class);
			if (studyGroup.getIsClose()) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
			}
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				StudyGroupMember member = dao.findById(oSession, id, StudyGroupMember.class);
				if (member == null) {
					member = dao.findByPrimaryParamater(oSession,"from StudyGroupMember where employee.id=?0", StudyGroupMember.class, id);
				}

				// taskRecord中有记录，成员已经参与学习项目，不允许删除
				List<Employee> employeeList = member.getEmployeeList();
				JSONArray eids = new JSONArray();
				for(Employee emp : employeeList) {
					eids.add(emp.getId());
					String ename=emp.getCode()+":"+emp.getName();
					if(studyGroup.hasStudyRecords(emp)) {
						return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_2201") + "("+ename+")" + LangHelper.getMessage("x_0252"));
					}
				}

				// 删除答案与目标用户等数据
				QuestionnaireMemAsetsObj qs = member.getQuestionnaireMemberAnswerSetObj(dao, oSession);
				if(qs.getQuestionnaireMemberAnswerSet() != null) {
					for(QuestionnaireMemberAnswer qanswer : qs.getQuestionnaireMemberAnswerSet()) {
						if(qanswer.getAnswerList() != null) {
							for(Answer answer : qanswer.getAnswerList()) {
								answer.forceDelete();
								answer.setQuestion(null);
								answer.setQuestionnaireMember(null);
								dao.delete(oSession, answer);
							}
							qanswer.getAnswerList().clear();
						}
					}
					qs.getQuestionnaireMemberAnswerSet().clear();
				}
				dao.delete(oSession, qs);

				studyGroup.getCourseMemberAllList().remove(member);
				member.setOwner(null);
				dao.delete(oSession, member);
				
				
				JSONObject param =new JSONObject();
				param.put("sid", studyGroup.getId());
				param.put("eids", eids.toJSONString());
				deleteStudyGroupMember(oSession,param);

			}
			try {
				transaction.commit();			
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
		} catch (Exception e) {
			logger.error(e.toString(),e);
			return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 查询学习项目成员
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMember(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;
		
		String name = request.getParameter("filter_name") != null ? request.getParameter("filter_name") : "";
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		List<MemberBasic> memberList = studyGroup.getCourseMemberListEx().stream().filter(q -> name.isEmpty() || q.getName().contains(name)).collect(Collectors.toList());
		memberList = memberList.stream().filter(q -> q.getEmployee() == null || q.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());
		total = memberList.size();
		
		for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
			DataRow dataRow = dataTable.newRow();
			
			StudyGroupMember member = dao.findById(memberList.get(i).getId(), StudyGroupMember.class);
			dataRow.setValue("id", member.getId());
			dataRow.setValue("eid", member.getMemberIdInSystem());
			dataRow.setValue("ownerid", studyGroup.getId());
			dataRow.setValue("type", member.getTypeText());
			dataRow.setValue("name", member.getName());
			if (member.getCreatetime() != null) {
				dataRow.setValue("createtime", member.getCreatetime().toString());
			}
			dataTable.addRow(dataRow);
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	/**
	 * 学习项目快捷栏信息(学员人数、环节数、课程数、考试数、问卷数)
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getGeneral(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		int courseNumber = 0;
		int examNumber = 0;
		int questionnaireNumber = 0;
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getPart() != null && studyGroup.getPart()) {
			resultObj.put("studentNumber", studyGroup.getTrainPlanTask().getOwner().getEmployeeMemberList(dao, true).size());
		} else {
			resultObj.put("studentNumber", studyGroup.getEmpCount(dao));
		}
		List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundListInOrder();
		resultObj.put("roundNumber", roundList.size());
		for (StudyGroupsRound round : roundList) {
			List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
			for (StudyGRTask task : taskList) {
				if (task == null) {
					continue;
				}
				if (task.getTaskType() == 0) {    // 课程任务
					courseNumber++;
				}
				if (task.getTaskType() == 1) {    // 考试任务
					examNumber++;
				}
				if (task.getTaskType() == 2) {    // 问卷任务
					questionnaireNumber++;
				}
			}
		}
		resultObj.put("courseNumber", courseNumber);
		resultObj.put("examNumber", examNumber);
		resultObj.put("questionnaireNumber", questionnaireNumber);
		
		return resultObj;
	}
	
	public void updateStudyGroupMember(Session session, String  id) {
		JSONObject param = new JSONObject();
		param.put("id", id);
		TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.STUDYGROUP_UPDATE_USERS, param);
	}
	
	public void deleteStudyGroupMember(Session session, JSONObject param) {
		
		TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.STUDYGROUP_DELETE_MEMBER, param);
	}
	
	/**
	 * 学员统计概况
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getStudentStatistic(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		List<Employee> employeeList = new ArrayList<>();
		if (studyGroup.getPart() != null && studyGroup.getPart()) {
			employeeList = studyGroup.getTrainPlanTask().getOwner().getEmployeeMemberList(dao, true);
		} else {
			employeeList = studyGroup.getEmployeeMemberList(dao, true);
		}
		total = employeeList.size();
		for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
			Employee employee = employeeList.get(i);
			if (employee != null) {
				DataRow dataRow = dataTable.newRow();
				dataRow.setValue("id", employee.getId());
				dataRow.setValue("name", employee.getName());
				dataRow.setValue("time", studyGroup.getMemberInTime(employee) != null ? studyGroup.getMemberInTime(employee).toString() : "");
				if (BigDecimal.valueOf(studyGroup.getProcess(employee)).compareTo(zero) == 0) {
					dataRow.setValue("process", 0);
				} else if (BigDecimal.valueOf(studyGroup.getProcess(employee)).compareTo(hundred) == 0) {
					dataRow.setValue("process", 100);
				} else {
					dataRow.setValue("process", studyGroup.getProcess(employee));
				}
				dataRow.setValue("completeProcess", studyGroup.getCompleteProcess(dao, employee));
				dataTable.addRow(dataRow);
			}
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	/**
	 * 环节统计概况
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getSGRoundStatistic(HttpServletRequest request) {
		DataTable dataTable = TableHelper.CreateTable(request);
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		List<Employee> employeeList = studyGroup.getEmployeeMemberList(dao, true);
		List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundListInOrder();
		total = roundList.size();
		int index = 0;
		for (StudyGroupsRound round : roundList) {
			if (index >= startIndex && index < startIndex + rows) {
				DataRow dataRow = dataTable.newRow();
				dataRow.setValue("id", round.getId());
				dataRow.setValue("name", round.getName());
				// 该环节正在学习，curNode等于当前环节
				List<StudyGroupWorkFlowInstance> workflowList = dao.findByHQL("from StudyGroupWorkFlowInstance as E where E.curNode = \'" + round.getId() + "\'", StudyGroupWorkFlowInstance.class);
				// 该环节已学过，SGRoundRecord中有记录
				List<SGRoundRecord> roundRecordList = dao.findByHQL("select distinct employee from SGRoundRecord as E where E.round = \'" + round.getId() + "\'", SGRoundRecord.class);
				dataRow.setValue("process", workflowList.size() + roundRecordList.size() != 0 ? df.format((double) roundRecordList.size() / (workflowList.size() + roundRecordList.size()) * 100) : "0.00");
				double process = Double.parseDouble(dataRow.getValue("process").toString());
				if (BigDecimal.valueOf(process).compareTo(zero) == 0) {
					dataRow.setValue("completeRate", 0);
				} else if (BigDecimal.valueOf(process).compareTo(hundred) == 0) {
					dataRow.setValue("completeRate", 100);
				} else {
					dataRow.setValue("completeRate", dataRow.getValue("process"));
				}
				dataRow.setValue("startTime", round.getStartTimeTamp() != null ? round.getStartTimeTamp() : "");
				dataRow.setValue("endTime", round.getEndTimeTamp() != null ? round.getEndTimeTamp() : "");
				dataTable.addRow(dataRow);
			}
			index++;
		}
		
		return TableHelper.createJsonFromTable(request, dataTable, total);
	}
	
	/**
	 * 查询我的学习项目
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject queryMySGroup(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
		String depId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
		String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
		String start = request.getParameter("startTime");
		String end = request.getParameter("endTime");
		java.util.Date startTime = StringUtils.isNotBlank(start) ? TypeUtils.castToDate(start) : TypeUtils.castToDate(0);
		java.util.Date endTime = StringUtils.isNotBlank(end) ? TypeUtils.castToDate(end) : TypeUtils.castToDate("2999-12-29");
		
		String order = "";
		String sidx = StringUtils.isNotBlank(request.getParameter("sidx")) ? request.getParameter("sidx") : "createTime" ;
    	String sord = StringUtils.isNotBlank(request.getParameter("sord")) ? request.getParameter("sord") : "desc" ;
    	if (sidx.equals("createTime")) {
    		order = " order by Q.createtime " + sord;
    	} else if (sidx.equals("start")) {
			order = " order by Q.owner.startTime " + sord;
		} else if (sidx.equals("end")) {
			order = " order by Q.owner.endTime " + sord;
		} else {
			order = " order by Q." + sidx + " " + sord;
		}
    	String hql = "from StudyGroupMember as Q where Q.owner.state = 1 and (Q.owner.isPart is null or Q.owner.isPart = 0) and (Q.employee.id =?0 or Q.department.id=?1 or Q.quarters.id=?2) and "
    			 + "(Q.createtime >=?3 and Q.createtime <=?4) " + order;
    	List<StudyGroupMember> memberList = dao.findByHQL(dao.getSession(), hql, StudyGroupMember.class, GlobalInfo.getUserInfo(), depId, quartersId, startTime, endTime);
    	// App添加名称过滤
    	if (StringUtils.isNoneBlank(request.getParameter("name"))) {
    		memberList = memberList.stream().filter(r -> r.getOwner().getName().contains(request.getParameter("name"))).collect(Collectors.toList());
    	}
    	// 重复学习项目过滤
    	List<StudyGroupMember> tempList = new ArrayList<StudyGroupMember>();
    	Set<String> tempIds = new HashSet<String>();
    	for (StudyGroupMember member : memberList) {
    		if (tempIds.contains(member.getOwner().getId())) {
    			continue;
    		}
    		// 若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
    		if (!member.withinDate(employee)) {
    			continue;
    		}
    		tempIds.add(member.getOwner().getId());
    		tempList.add(member);
    	}
    	memberList = tempList;
    	
    	int startIndex = TableHelper.parseStartIndex(request);
    	int rows = TableHelper.parseRows(request);
    	JSONArray ary = new JSONArray();
		
		String requestType = request.getParameter("type");    // 请求的类型
		String firstRequest = request.getParameter("firstRequest");    // 页面首次请求的标志
		String[] array = request.getParameterValues("array[]");    // 获取上次的参数数组
		
		 
        //完成状态，1:完成，0：未完成，-1全部
        int completeState = -1;
        String completeParam= request.getParameter("completeState");
        if(StringUtils.isNotBlank(completeParam)) {
        	if(completeParam.equals("1")) {
        		completeState = 1;
        	}else if(completeParam.equals("0")) {
        		completeState = 0;
        	}
        }
		
		
		JSONArray nowArray = new JSONArray();
		Set<String> set = array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();
		for (int i = 0; i < memberList.size(); i++) {
			JSONObject temp = new JSONObject();

			
			StudyGroup sg = memberList.get(i).getOwner();
			double studyProcess = sg.getProcess(employee);
			temp.put("studyProcess", studyProcess);//学习进度

			double completeProcess = sg.getCompleteProcess(dao,employee);
			temp.put("completeProcess",completeProcess);//完成进度

			if(completeState == 1 && completeProcess <  100 ||	completeState == 0  && completeProcess == 100) {
				continue;
			}
			
			temp.put("year", CommonHelper.formatData(memberList.get(i).getCreatetime(), "yyyy"));
			temp.put("month", CommonHelper.formatData(memberList.get(i).getCreatetime(), "MM-dd"));
	    	temp.put("id", memberList.get(i).getOwner().getId());
			temp.put("memberid", memberList.get(i).getId());
			temp.put("name", memberList.get(i).getOwner().getName());
			temp.put("startTime", memberList.get(i).getOwner().getStartTimeTamp() == null ? "": memberList.get(i).getOwner().getStartTimeTamp().toString());
			temp.put("endTime", memberList.get(i).getOwner().getEndTimeTamp() == null ? "" : memberList.get(i).getOwner().getEndTimeTamp().toString());
			temp.put("induction", memberList.get(i).getOwner().getRemark() != null ? memberList.get(i).getOwner().getRemark() : "");
			temp.put("createtime", CommonHelper.formatData(memberList.get(i).getCreatetime(), "yyyy-MM-dd"));
			// 封面
			if (memberList.get(i).getOwner().getImgServerPath() != null) {
				String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), memberList.get(i).getOwner().getImgServerPath());
				temp.put("imgUrl", str);    // 文件URL地址
			} else {
				temp.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
			}
		    try {
		    	// 判断当前时间是否有效，同时没有未完成的任务
				temp.put("useful", !memberList.get(i).getOwner().getIsClose() && memberList.get(i).getOwner().isWithinTimeFrame() && memberList.get(i).getOwner().getProcess(employee) < 1);
			} catch (ParseException e) {
				temp.put("useful", true);    // 无法判断时间是否有效则默认为有效
			}
		    
		    // 通过传递过来的参数比较当前学习项目是否为新增的学习项目
		    if (requestType != null && requestType.equals("forStudyGroup")) {
				// 判断当前距离学习项目的开始时间是否只有一天
				if(memberList.get(i).getOwner().getStartTimeTamp() != null){
					long diff = memberList.get(i).getOwner().getStartTimeTamp().getTime() - System.currentTimeMillis();
					temp.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
				} else {
					temp.put("onlyoneDay", false);
				}
				temp.put("isAdd", false);
				nowArray.add(memberList.get(i).getOwner().getId());
				if(firstRequest != null && Boolean.parseBoolean(firstRequest) == false){    // 页面首次请求不比较是否为新增发布学习项目
					if(!set.contains(memberList.get(i).getOwner().getId()) && temp.get("useful") != null && (boolean)temp.get("useful").equals(true)) {
						temp.put("isAdd", true);
						String innerHtml = "<b> <a href='#' onclick=enterStudyWaiting({id:'" + memberList.get(i).getOwner().getId() + "',memid:'" + memberList.get(i).getId() + "',title:'" + memberList.get(i).getOwner().getName() + "',style:'" + 1 + "'})>" + memberList.get(i).getOwner().getName() + "</a></b>" + LangHelper.getMessage("auto_1734") + "";
						temp.put("content", innerHtml);
					}
				}
		    }
			if(requestType != null && requestType.equals("queryStudyWorking")) {    // 来自于学习待办的列表查询
				if(temp.get("useful") == null || !temp.getBooleanValue("useful")) {    // 过滤useful=false的数据
					continue;
				}
			}
			ary.add(temp);
		}
		// 分页过滤
		JSONArray aryFilter = new JSONArray();
		for (int i = startIndex; (i < startIndex + rows) && i < ary.size(); i++) {
			aryFilter.add(ary.get(i));
		}
		resultObj.put("records", ary.size());
		resultObj.put("page", request.getParameter("page"));
		if(requestType != null && requestType.equals("queryStudyWorking")){    // 来自于学习待办的列表查询
			JSONArray aryTemp = new JSONArray();
			for (int i = startIndex; (i < startIndex + rows) && i < ary.size(); i++) {    // 过滤ary，进行分页
				JSONObject item = ary.getJSONObject(i);
				JSONObject temp = new JSONObject();
				temp.put("id", item.getString("id"));
				temp.put("memberid", item.getString("memberid"));
				temp.put("name", item.getString("name"));
				temp.put("createtime", item.getString("year") + "-" + item.getString("month"));
				temp.put("startTime", item.getString("startTime"));
				temp.put("endTime", item.getString("endTime"));
				temp.put("induction", item.getString("induction"));
				temp.put("imgUrl", item.getString("imgUrl"));
				aryTemp.add(temp);
			}
			resultObj.put("total", Math.ceil(ary.size() * 1.0 / rows));
			resultObj.put("page", request.getParameter("page"));
			resultObj.put("records", ary.size());
			resultObj.put("rows", aryTemp);
		} else {
			resultObj.put("array", nowArray);
			resultObj.put("data", aryFilter);
			resultObj.put("total", Math.ceil(memberList.size() * 1.0 / rows));
			resultObj.put("totalNum", memberList.size());
		}
		
		return resultObj;
	}
	
	/**
	 * 我的学习项目详情
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject querySGroupInfo(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
		
		//进入我的学习详情页面，将当前人员添加到参与人员中
		if(studyGroup.getParticipantSet() == null){
			studyGroup.setParticipantSet(new HashSet<Employee>());
		}
		if(!studyGroup.getParticipantSet().contains(employee)){
			studyGroup.getParticipantSet().add(employee);
			
			if(studyGroup.getTrainPlanTask() != null && 
					studyGroup.getTrainPlanTask().getOwner() != null) {
				//更新培训计划的参与人数缓存
				this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
						"getTechPlanStatisData_particleStuNoRefKey_"+studyGroup.getTrainPlanTask().getOwner().getId()));
			}

			//触发消息，更新人员流程
			JSONObject param1=new JSONObject();
			param1.put("id", studyGroup.getId());
			param1.put("eid", employee.getId());
			param1.put("type","STUDYGROUP_ENTER");
			TrainWebReportJobTask.getInstance().addEvent(dao.getSession() ,WebReportEvent.STUDYGROUP_ENTER, param1);
		}

		resultObj.put("id", studyGroup.getId());
		resultObj.put("name", studyGroup.getName());
		resultObj.put("code", studyGroup.getCode());
		resultObj.put("type", studyGroup.getType().getName());
		resultObj.put("startTime", studyGroup.getStartTimeTamp());
		resultObj.put("endTime", studyGroup.getEndTimeTamp());
		resultObj.put("intruction", studyGroup.getIntruction());
		resultObj.put("isOpen", studyGroup.getIsOpen());
		resultObj.put("state", studyGroup.getState());
		resultObj.put("visible", studyGroup.getVisible());
		resultObj.put("imgServerPath", studyGroup.getImgServerPath());
		resultObj.put("isClose", studyGroup.getIsClose());
		resultObj.put("createBy", studyGroup.getCreateBy().getName());
		resultObj.put("createTime", studyGroup.getCreateTime());
		resultObj.put("isclose", studyGroup.getIsClose() );//是否结案
		
		boolean sgNoStart = false;
		boolean sgIsEnd = false;
		
		try {
			long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
			sgNoStart = studyGroup.getStartTimeTamp() != null ?  studyGroup.getStartTimeTamp().getTime() > currenTime : false;
			sgIsEnd = studyGroup.getEndTimeTamp() != null ?  studyGroup.getEndTimeTamp().getTime() <  currenTime :false;
			resultObj.put("nostart", sgNoStart );//是否开始
			resultObj.put("isEnd", sgIsEnd);//是否结束

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

          
		try {
			resultObj.put("timeUseful", studyGroup.isWithinTimeFrame());
		} catch (ParseException e1) {
			e1.printStackTrace();
		}
		// curNode?
		int index = 0;//studyGroup.getStudyGroupsRoundListInOrder().size();
		/*if (!studyGroup.getVisible()) {    // 学员仅可见自己触发的环节
			// 从workflowInstance中查出curNode
			List<StudyGroupWorkFlowInstance> workflowInstanceList = dao.findByHQL("from StudyGroupWorkFlowInstance as E where E.owner.id = \'" + studyGroup.getId() + "\' and E.oEmployee.id = \'" + employee.getId() + "\'", StudyGroupWorkFlowInstance.class);
			if (workflowInstanceList.size() > 0) {
				// 记录curNode在roundList中的位置
				StudyGroupWorkFlowInstance workflowInstance = workflowInstanceList.get(0);
				StudyGroupsRound curNode = workflowInstance.getCurNode();
				if(curNode != null) {
					for (int i = 0; i < studyGroup.getStudyGroupsRoundListInOrder().size(); i++) {
						if (studyGroup.getStudyGroupsRoundListInOrder().get(i).getId().equals(curNode.getId())) {
							index = i;
							break;
						}
					}
				}else{
					index = studyGroup.getStudyGroupsRoundListInOrder().size() -1;
				}
			}
		}*/
		
		
		boolean continueJudge = true;//是否继续判断下一个环节是否已完成
		
		JSONArray roundProcessArray = new JSONArray();
		for (int i = 0; i < studyGroup.getStudyGroupsRoundListInOrder().size(); i++) {
			 
			StudyGroupsRound round = studyGroup.getStudyGroupsRoundListInOrder().get(i);
			JSONObject roundObj = new JSONObject();
			roundObj.put("name", round.getName());
			Double process = round.completeProcess(dao.getSession(),dao,employee);
			if(process < 100) {
				continueJudge =false;
			}else if(continueJudge) {
				index = (index +1) < studyGroup.getStudyGroupsRoundListInOrder().size() ? (index+1) : studyGroup.getStudyGroupsRoundListInOrder().size() -1;
			}
			roundObj.put("process",process );
			roundProcessArray.add(roundObj);
		}
		resultObj.put("roundProcessArray", roundProcessArray);
        
		JSONArray roundArray = new JSONArray();
		for (int i = 0; i < studyGroup.getStudyGroupsRoundListInOrder().size(); i++) {
			if (!studyGroup.getVisible() && i > index) {
				// curNode之后的环节不可见
				break;
			}
			StudyGroupsRound round = studyGroup.getStudyGroupsRoundListInOrder().get(i);
			JSONObject roundObj = new JSONObject();
			roundObj.put("id", round.getId());
			roundObj.put("name", round.getName());
			List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
			JSONArray taskArray = new JSONArray();
			int completeTaskNum = 0;
			for (StudyGRTask task : taskList) {
				if (task == null) {
					continue;
				}
				JSONObject taskObj = new JSONObject();
				taskObj.put("id", task.getId());
				taskObj.put("type", task.getTaskType());
				taskObj.put("name", task.getName());
				taskObj.put("required", task.getRequired());
				taskObj.put("finish", StringUtils.isNotBlank(task.getFinish()) ? task.getFinish() : "");
				double process = task.getProcess(employee);
				taskObj.put("process", process);
				if (task.isComplete(dao, employee)) {
					completeTaskNum++;
				}

				JSONObject jsonObj = new JSONObject();
				jsonObj.put("memberid", getMemberId(employee, studyGroup));
				if (task.getTaskType() == 0) {
					Course course = task.getCourse();
					jsonObj.put("id", course.getId());
					try {
						// 判断当前时间是否有效，同时没有未完成的任务
						jsonObj.put("useful", !studyGroup.getIsClose() && course.isWithinTimeFrame() && !courseServer.IsCurrentCourseTaskEmpty(request, course));
					} catch (ParseException e) {
						// 无法判断时间是否有效则默认为有效
						jsonObj.put("useful", true);
					}
					// 这里应该按照各个培训内容的时间判断，待修改
					try {
						long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
						jsonObj.put("nostart", course.getStartTime() != null ?  course.getStartTime().getTime() > currenTime : sgNoStart);//是否开始
						jsonObj.put("isEnd", course.getEndTime() != null ?  course.getEndTime().getTime() <  currenTime :sgIsEnd);//是否结束
						jsonObj.put("startTime", course.getStartTime() != null ? CommonHelper.formatData(course.getStartTime(), "yyyy-MM-dd HH:mm") : "");
						jsonObj.put("endTime", course.getEndTime() != null ? CommonHelper.formatData(course.getEndTime(), "yyyy-MM-dd HH:mm") : "");
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					jsonObj.put("isclose", course.getIsClose());
					jsonObj.put("isComplete", process == 100 ? LangHelper.getMessage(request, "z_0056") : (process == 0 ? LangHelper.getMessage(request, "4000_39") : LangHelper.getMessage(request, "auto_2077")));
				}
				if (task.getTaskType() == 1) {
					Examination examination = task.getExamination();
					jsonObj.put("id", examination.getId());
					// 根据时间、是否有考试和是否允许补考来判断待办类型,忽略是否允许补考
					jsonObj.put("useful", !studyGroup.getIsClose() && examination.canExaminate(this.redisStringUtil, employee, true));
					jsonObj.put("hasExaminate", examination.hasExaminate(employee) ? "1" : "0");
					jsonObj.put("examinated", examination.canExaminate(this.redisStringUtil, employee, false));
					jsonObj.put("canlookscore", examination.checkScorePubStrategy() ? "1" : "0");
					jsonObj.put("paperId", examination.getPaper().getId());
					// 这里应该按照各个培训内容的时间判断，待修改
					try {
						long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
						jsonObj.put("nostart", examination.getStartTime() != null ?  examination.getStartTime().getTime() > currenTime : sgNoStart);//是否开始
						jsonObj.put("isEnd", examination.getDeadline() != null ?  examination.getDeadline().getTime() <  currenTime :sgIsEnd);//是否结束
						jsonObj.put("startTime", examination.getStartTime() != null ? CommonHelper.formatData(examination.getStartTime(), "yyyy-MM-dd HH:mm") : "");
						jsonObj.put("endTime", examination.getDeadline() != null ? CommonHelper.formatData(examination.getDeadline(), "yyyy-MM-dd HH:mm") : "");
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					jsonObj.put("isclose", examination.getIsClose());
					if (!examination.hasExaminate(employee)) {
						jsonObj.put("isComplete", LangHelper.getMessage(request, "4000_39"));    // 未完成
					} else {
						ExaminationReport examinationReport = examination.lastExaminateReport(employee);
						if (examinationReport != null) {
//							double aigo = examinationReport.getAllScore() > 0 ? examinationReport.getNowScore() / examinationReport.getAllScore() * 100 : 0;
							if (examinationReport.getNowScore() >= examinationReport.getAllScore() * examination.getPassmark() / 100) {
								jsonObj.put("isComplete", LangHelper.getMessage(request, "4000_38"));    // 已完成
							} else {
								jsonObj.put("isComplete", LangHelper.getMessage(request, "auto_1774"));    // 不合格
							}
						} else {
							jsonObj.put("isComplete", LangHelper.getMessage(request, "auto_1775"));    // 待批阅
						}
					}
				}
				if (task.getTaskType() == 2) {
					Questionnaire questionnaire = task.getQuestionnaire();
					jsonObj.put("id", questionnaire.getId());
					// 标识当前问卷的代办类型
					boolean useful = true;
					jsonObj.put("nostart", false);
					jsonObj.put("isclose", studyGroup.getIsClose());
					String hasAnswer = studyGroup.hasAnswer(employee) ;
					jsonObj.put("hasAnswer", hasAnswer != null ? "1" : "0");
					if(useful && hasAnswer != null ) {    // 时间有效，但已作答
						useful = false;
					}
					jsonObj.put("useful", !studyGroup.getIsClose() && useful);
					// 这里应该按照各个培训内容的时间判断，待修改
					try {
						long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
						jsonObj.put("nostart", questionnaire.getStartTime() != null ?  questionnaire.getStartTime().getTime() > currenTime : sgNoStart);//是否开始
						jsonObj.put("isEnd", questionnaire.getEndTime() != null ?  questionnaire.getEndTime().getTime() <  currenTime :sgIsEnd);//是否结束
						jsonObj.put("startTime", questionnaire.getStartTime() != null ? CommonHelper.formatTimestamp(questionnaire.getStartTime(), "yyyy-MM-dd HH:mm") : "");
						jsonObj.put("endTime", questionnaire.getEndTime() != null ? CommonHelper.formatTimestamp(questionnaire.getEndTime(), "yyyy-MM-dd HH:mm") : "");
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					jsonObj.put("isclose", questionnaire.getIsClose());
					jsonObj.put("isComplete", process == 100 ? LangHelper.getMessage(request, "z_0056") : LangHelper.getMessage(request, "4000_39"));
				}
				taskObj.put("jsonObj", jsonObj);
				taskArray.add(taskObj);
			}
			// 环节一：33.33%，环节二：0%
			roundObj.put("isComplete", round.isComplete(dao, employee) ? LangHelper.getMessage(request, "z_0056") : LangHelper.getMessage(request, "auto_2077"));
			roundObj.put("completeRate", taskList.size() > 0 ? df.format((double) completeTaskNum / taskList.size() * 100) : 0);
			roundObj.put("tasks", taskArray);
			roundArray.add(roundObj);
		}
		if (studyGroup.getProcess(employee) == 0) {
			resultObj.put("isComplete", LangHelper.getMessage(request, "auto_1202"));    // 未开始
		} else if (studyGroup.isComplete(dao, employee)) {
			resultObj.put("isComplete", LangHelper.getMessage(request, "z_0056"));    // 已完成
		} else {
			resultObj.put("isComplete", LangHelper.getMessage(request, "auto_2077"));    // 进行中
		}
		resultObj.put("workflows", roundArray);

		return resultObj;
	}
	
	/**
	 * 学习项目基本信息，返回格式：{"fromFile":"","id":"","workflows":[{"name":"环节1",...,"tasks":[{"name":"任务1"},...]},{"name":"环节2",...},'']}
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject basicInfo(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		try {
			StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
			resultObj.put("id", studyGroup.getId());
			resultObj.put("name", studyGroup.getName() != null ? studyGroup.getName() : "");
			resultObj.put("code", studyGroup.getCode() != null ? studyGroup.getCode() : "");
			resultObj.put("type", studyGroup.getType().getName() != null ? studyGroup.getType().getName() : "");
			resultObj.put("typeid", studyGroup.getType().getId());
			resultObj.put("startTime", studyGroup.getStartTimeTamp() != null ? studyGroup.getStartTimeTamp() : "");
			resultObj.put("endTime", studyGroup.getEndTimeTamp() != null ? studyGroup.getEndTimeTamp() : "");
			resultObj.put("intruction", studyGroup.getIntruction() != null ? studyGroup.getIntruction() : "");
			resultObj.put("isOpen", studyGroup.getIsOpen() != null ? studyGroup.getIsOpen() : "");
			resultObj.put("state", studyGroup.getState() != null ? studyGroup.getState() : "");
			resultObj.put("visible", studyGroup.getVisible() != null ? studyGroup.getVisible() : "");
			resultObj.put("imgServerPath", studyGroup.getImgServerPath() != null ? studyGroup.getImgServerPath() : "");
			resultObj.put("isClose", studyGroup.getIsClose() != null ? studyGroup.getIsClose() : "");
			resultObj.put("createBy", studyGroup.getCreateBy().getName() != null ? studyGroup.getCreateBy().getName() : "");
			resultObj.put("createTime", studyGroup.getCreateTime() != null ? studyGroup.getCreateTime() : "");
			resultObj.put("wfid", StringUtils.isNotBlank(studyGroup.getWfid()) ? studyGroup.getWfid() : "");
			resultObj.put("wfName", StringUtils.isNotBlank(studyGroup.getWfid()) ? LangHelper.getMessage(trainWebServer.getMediator().getWorkFlowNameById(studyGroup.getWfid())) : "");
			List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundListInOrder(); 

			JSONArray roundArray = new JSONArray();
			if (roundList.size() > 0) {
				for (StudyGroupsRound round : roundList) {
					JSONObject roundObj = new JSONObject();
					roundObj.put("id", round.getId());
					roundObj.put("name", round.getName() != null ? round.getName() : "");
					List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
					JSONArray taskArray = new JSONArray();
					for (StudyGRTask task : taskList) {
						if (task == null) {
							continue;
						}
						JSONObject taskObj = new JSONObject();
						taskObj.put("id", task.getId());
						taskObj.put("type", task.getTaskType() != null ? task.getTaskType() : "");
						taskObj.put("name", task.getName() != null ? task.getName() : "");
						taskObj.put("required", task.getRequired() != null ? task.getRequired() : "");
						taskObj.put("finish", task.getFinish() != null ? task.getFinish() : "");
						taskObj.put("sourceId", task.getTrainSourceId() != null ? task.getTrainSourceId() : "");
						taskObj.put("trainId", task.getTrainBasicObject()!= null ? task.getTrainBasicObject().getId() : "");
						taskArray.add(taskObj);
					}
					roundObj.put("tasks", taskArray);
					roundArray.add(roundObj);
				}
			}
			resultObj.put("workflows", roundArray);
			resultObj.put("isNeedCert", studyGroup.getNeedCert() != null  ? ( studyGroup.getNeedCert() ? "1" : "0") : "0");
			TrainingCert cert = studyGroup.getFirstCertSet();
			resultObj.put("certName", cert != null ? cert.getName() : "");
			resultObj.put("certId",  cert != null ? cert.getId() : "");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e.getMessage());
		}
		
		return resultObj;
	}
	
	/**
	 * 更新流程
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject updateBasicInfo(HttpServletRequest request) {
		Session session = dao.getSession();
		StudyGroup studyGroup = dao.findById(session, request.getParameter("id"), StudyGroup.class);
		if (studyGroup.getIsClose()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
		}
		if (studyGroup.isPublish()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0572") + LangHelper.getMessage("auto_1807"));
		}
		
		// 判断是否有学习记录
		if (studyGroup.refHasRecords()) {
			return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0060"));
		}
		JSONObject jsonObj = JSON.parseObject(request.getParameter("data"));
		JSONArray workflow = jsonObj.getJSONArray("workflow");
		// 判断删除
		// 原先的id不在新的id集合中就是删除
		List<StudyGroupsRound> oldRoundList = studyGroup.getStudyGroupsRoundListInOrder();
		List<StudyGRTask> oldTaskList = new ArrayList<StudyGRTask>();
		if (oldRoundList.size() > 0) {
			for (StudyGroupsRound round : oldRoundList) {
				List<StudyGRTask> tempTaskList = round.getStudyGRTasksInOrder();
				if (tempTaskList.size() > 0) {
					oldTaskList.addAll(tempTaskList);
				}
			}
		}
		List<String> newRoundList = new ArrayList<>();
		List<String> newTaskList = new ArrayList<>();
		List<String> roundNameList = new ArrayList<>();
		if (workflow.size() > 0) {
			for (int i = 0; i < workflow.size(); i++) {
				JSONObject roundObj = workflow.getJSONObject(i);
				if (StringUtils.isNotBlank(roundObj.getString("id"))) {
					newRoundList.add(roundObj.getString("id"));
					if (!roundNameList.contains(roundObj.getString("name"))) {
						roundNameList.add(roundObj.getString("name"));
					} else {
						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0826"));
					}
				}
				JSONArray taskAry = roundObj.getJSONArray("tasks");
				if (taskAry.size() > 0) {
					for (int j = 0; j < taskAry.size(); j++) {
						JSONObject taskObj = taskAry.getJSONObject(j);
						if (StringUtils.isNotBlank(taskObj.getString("id"))) {
							newTaskList.add(taskObj.getString("id"));
						}
					}
				}
			}
		}
		List<String> deleteTaskListInRound = new ArrayList<String>();
		for (int i = oldRoundList.size() - 1; i >= 0; i--) {
			StudyGroupsRound round = oldRoundList.get(i);
			if (!newRoundList.contains(round.getId())) {
				if (round.getStudyGRTasksInOrder().size() > 0) {
					for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
						if (task == null) {
							continue;
						}
						deleteTaskListInRound.add(task.getId());
					}
				}
				deleteStudyGroupRound(session, dao, round);
			}
		}
		// 遍历时有remove操作要从后往前遍历
		for (int i = oldTaskList.size() - 1; i >= 0; i--) {
			StudyGRTask task = oldTaskList.get(i);
			// 如果删除的任务在上面已经删除的环节中，直接continue
			if (task == null || deleteTaskListInRound.contains(task.getId())) {
				continue;
			}
			if (!newTaskList.contains(task.getId())) {
				deleteTask(session, dao, task);
			}
		}
		// 删除End
		
		if (!workflow.isEmpty()) {
			List<StudyGroupsRound> roundList = new ArrayList<>();
			for (int i = 0; i < workflow.size(); i++) {
				JSONObject roundObj = workflow.getJSONObject(i);
				JSONArray taskAry = roundObj.getJSONArray("tasks");
				StudyGroupsRound round = null;
				if (StringUtils.isNotBlank(roundObj.getString("id"))) {
					round = dao.findById(session, roundObj.getString("id"), StudyGroupsRound.class);
					// 空环节直接删除
					if (taskAry.isEmpty()) {
						deleteStudyGroupRound(session, dao, round);
						continue;
					}
					if (!round.getName().equals(roundObj.getString("name"))) {
						round.setName(roundObj.getString("name"));
						dao.update(session, round);
					}
				} else {
					round = new StudyGroupsRound();
					round.setStudyGroup(studyGroup);
					round.setName(roundObj.getString("name"));
					dao.save(session, round);
				}
				round.setqIndex(i);
				
				List<StudyGRTask> taskList = new ArrayList<StudyGRTask>();
				if (!taskAry.isEmpty()) {
					for (int j = 0; j < taskAry.size(); j++) {
						JSONObject taskObj = taskAry.getJSONObject(j);
						StudyGRTask task = null;
						if (StringUtils.isNotBlank(taskObj.getString("id"))) {
							// 原先的任务
							task = dao.findById(session, taskObj.getString("id"), StudyGRTask.class);
							if (task != null && task.getRequired() != null) {
								task.setRequired(taskObj.getBoolean("required"));
							}
							if (task != null && task.getFinish() != null) {
								task.setFinish(taskObj.getString("finish"));
							}
							dao.update(session, task);
						} else {
							// 新增的任务
							task = new StudyGRTask();
							try {
								if (taskObj.getString("type").equals("0")) {
									Course course = dao.findById(session, taskObj.getString("courseId"), Course.class);
									Course c_copy = course.copy(session, dao, false);
									c_copy.setOwnerTrainClass(round);
									c_copy.setPart(true);
									c_copy.setStudyGRTask(task);
									
									
									//设置两个时间的交集 
									JSONObject  result = CommonHelper.getTimeStampIntersection(c_copy.getStartTime(), c_copy.getEndTime(), studyGroup.getStartTimeTamp(), studyGroup.getEndTimeTamp());
									if(result == null){
										// 不在区间内重置任务的起止时间
										c_copy.setStartTime(studyGroup.getStartTimeTamp());
										c_copy.setEndTime(studyGroup.getEndTimeTamp());
									}else{
										c_copy.setStartTime(result.getDate("left"));
										c_copy.setEndTime(result.getDate("right"));
									}
									
									
 									task.setCourse(c_copy);
								}
								if (taskObj.getString("type").equals("1")) {
									Examination examination = dao.findById(session, taskObj.getString("examId"), Examination.class);
									Examination c_copy = examination.copy(session, dao, false);
									c_copy.setOwnerTrainClass(round);
									c_copy.setPart(true);
									c_copy.setStudyGRTask(task);
									
									
									//设置两个时间的交集 
									JSONObject  result = CommonHelper.getTimeStampIntersection(c_copy.getStartTime(), c_copy.getDeadline(), studyGroup.getStartTimeTamp(), studyGroup.getEndTimeTamp());
									if(result == null){
										// 不在区间内重置任务的起止时间
										c_copy.setStartTime(studyGroup.getStartTimeTamp());
										c_copy.setDeadline(studyGroup.getEndTimeTamp());
									}else{
										c_copy.setStartTime(result.getDate("left"));
										c_copy.setDeadline(result.getDate("right"));
									}

									task.setExamination(c_copy);
								}
								if (taskObj.getString("type").equals("2")) {
									Questionnaire questionnaire = dao.findById(session, taskObj.getString("questionnaireId"), Questionnaire.class);
									Questionnaire c_copy = questionnaire.copy(session, dao, false);
									c_copy.setStudyGroupsRound(round);
									dao.save(session, c_copy);
									c_copy.setPart(true);
									c_copy.setStudyGRTask(task);
									
									
									//设置两个时间的交集 
									JSONObject  result = CommonHelper.getTimeStampIntersection(c_copy.getStartTime(), c_copy.getEndTime(), studyGroup.getStartTimeTamp(), studyGroup.getEndTimeTamp());
									if(result == null){
										// 不在区间内重置任务的起止时间 										
										c_copy.setStartTime(CommonHelper.converDate2TimeStamp(studyGroup.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss"));
										c_copy.setEndTime(CommonHelper.converDate2TimeStamp(studyGroup.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss"));
									}else{
										
										c_copy.setStartTime(CommonHelper.converDate2TimeStamp(result.getDate("left"), "yyyy-MM-dd HH:mm:ss"));
										c_copy.setEndTime(CommonHelper.converDate2TimeStamp(result.getDate("right"), "yyyy-MM-dd HH:mm:ss"));
									}
									
									task.setQuestionnaire(c_copy);
								}
							} catch (Exception e) {
								logger.error(LangHelper.getMessage("x_0253") + ": " + e.getMessage(), e);
								return OperResult.CreateResult(OperResult.Failed, e.getMessage());
							}
							task.setRequired(taskObj.getBoolean("required"));
							task.setFinish(taskObj.getString("finish"));
							dao.save(session, task);
						}
						task.setQIndex(j);
						taskList.add(task);
					}
				}
				round.getStudyGRTasks().clear();
				for (StudyGRTask taskTemp : taskList) {
					round.getStudyGRTasks().add(taskTemp);
				}
				roundList.add(round);
			}
			studyGroup.getStudyGroupsRoundList().clear();
			for (StudyGroupsRound roundTemp : roundList) {
				studyGroup.getStudyGroupsRoundList().add(roundTemp);
			}
		}
		
		return OperResult.CreateResult(OperResult.Success);
	}
	
	/**
	 * 学习项目进度总览
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getSGStatistic(HttpServletRequest request) {
		JSONObject resultObj = new JSONObject();
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		resultObj.put("id", studyGroup.getId());
		resultObj.put("name", studyGroup.getName());
		resultObj.put("type", studyGroup.getType().getName());
		resultObj.put("startTime", studyGroup.getStartTimeTamp());
		resultObj.put("endTime", studyGroup.getEndTimeTamp());
		List<Employee> employeeList = studyGroup.getEmployeeMemberList(dao, true);
		resultObj.put("totalNum", employeeList.size());
		// 获取学习项目下所有任务id集合
		String taskIdStr = "";
		if (studyGroup.getStudyGroupsRoundListInOrder().size() > 0) {
			for (StudyGroupsRound round : studyGroup.getStudyGroupsRoundListInOrder()) {
				if (round == null) {
					continue;
				}
				List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
				if (taskList.size() > 0) {
					for (StudyGRTask task : taskList) {
						if (task == null) {
							continue;
						}
						if (taskIdStr.isEmpty()) {
							taskIdStr = "\'" + task.getId() + "\'";
						} else {
							taskIdStr += ",\'" + task.getId() + "\'";
						}
					}
				}
			}
		}
		// 去重
		int joinNumber = studyGroup.getParticipantSet() != null ? studyGroup.getParticipantSet().size() : 0;
	 
		resultObj.put("participateNum", joinNumber);
		resultObj.put("participateRate", employeeList.size() != 0 ? df.format((double) joinNumber / employeeList.size() * 100) : 0);
		List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundListInOrder();
		
		// 获取完成的人数
		int completeNum = studyGroup.getCompletedMemberList(dao).size();
		resultObj.put("completeNum", completeNum);
		resultObj.put("completeRate", employeeList.size() != 0 ? df.format((double) completeNum / employeeList.size() * 100) : 0);
		JSONArray roundArray = new JSONArray();
		for (StudyGroupsRound round : roundList) {
			JSONObject roundObj = new JSONObject();
			roundObj.put("id", round.getId());
			roundObj.put("name", round.getName());
			// 该环节正在学习，curNode等于当前环节
			List<StudyGroupWorkFlowInstance> workflowList = dao.findByHQL("from StudyGroupWorkFlowInstance as E where E.curNode = \'" + round.getId() + "\'", StudyGroupWorkFlowInstance.class);
			// 该环节已学过，SGRoundRecord中有记录
			List<SGRoundRecord> roundRecordList = dao.findByHQL("select distinct employee from SGRoundRecord as E where E.round = \'" + round.getId() + "\'", SGRoundRecord.class);
			// 某一环节任务都是非必做，那么进入环节人数统计有问题
			roundObj.put("enterNum", workflowList.size() + roundRecordList.size());
			roundObj.put("completeNum", round.getNumber(dao, employeeList).get("completeNum"));
			if (workflowList.size() + roundRecordList.size() == 0) {
				roundObj.put("completeRate", round.getNumber(dao, employeeList).get("completeNum") > 0 ? 100 : 0);
			} else if ((double) round.getNumber(dao, employeeList).get("completeNum") / (workflowList.size() + roundRecordList.size()) * 100 > 100) {
				roundObj.put("completeRate", 100);
			} else {
				roundObj.put("completeRate", df.format((double) round.getNumber(dao, employeeList).get("completeNum") / (workflowList.size() + roundRecordList.size()) * 100));
			}
			List<StudyGRTask> taskList = round.getStudyGRTasksInOrder();
			JSONArray taskArray = new JSONArray();
			for (StudyGRTask task : taskList) {
				if (task == null) {
					continue;
				}
				JSONObject taskObj = new JSONObject();
				taskObj.put("id", task.getId());
				taskObj.put("type", task.getTaskType());
				taskObj.put("name", task.getName());
				taskObj.put("completeNum", task.completeNum(dao, employeeList));
				if (workflowList.size() + roundRecordList.size() == 0) {
					taskObj.put("completeRate", task.completeNum(dao, employeeList) > 0 ? 100 : 0);
				} else if ((double) task.completeNum(dao, employeeList) / (workflowList.size() + roundRecordList.size()) * 100 > 100) {
					taskObj.put("completeRate", 100);
				} else {
					taskObj.put("completeRate", df.format((double) task.completeNum(dao, employeeList) / (workflowList.size() + roundRecordList.size()) * 100));
				}
				if (task.getTaskType() == 0) {
					taskObj.put("courseId", task.getCourse().getId());
				} else if (task.getTaskType() == 1) {
					taskObj.put("examId", task.getExamination().getId());
				} else if (task.getTaskType() == 2) {
					taskObj.put("questionnaireId", task.getQuestionnaire().getId());
				}
				taskArray.add(taskObj);
			}
			roundObj.put("tasks", taskArray);
			roundArray.add(roundObj);
		}
		resultObj.put("workflows", roundArray);
		
		return resultObj;
	}
	
	// 人员在学习项目中的成员id
	public String getMemberId(Employee employee, StudyGroup studyGroup) {
		String depId=employee.getDepartment()!=null?employee.getDepartment().getId():"-1";
		String quartersId=employee.getQuarters()!=null?employee.getQuarters().getId():"-1";

		String sqlstr="";
		List<MemberBasic> list =  new ArrayList<MemberBasic>();
		Set<String> settemp = new HashSet<String>();

		// App中添加名称查找过滤
		//			if (request.getParameter("name") != null && !request.getParameter("name").isEmpty()) {
		//				list = list.stream()
		//						.filter(r -> r.getOwner().getName().contains(request.getParameter("name")))
		//						.collect(Collectors.toList());
		//			}

		if(studyGroup.getTrainPlanTask() != null){
			sqlstr="from TechTalentPlanMember as Q where Q.owner.state = 1 and Q.owner.id =?0 and ( Q.quarters.id=?1 or Q.employee.id=?2 or Q.department.id=?3 ) ";
			List<TechTalentPlanMember> mList = dao.findByHQL(dao.getSession(), sqlstr, TechTalentPlanMember.class,studyGroup.getTrainPlanTask().getOwner().getId(), quartersId, employee.getId(), depId);
			// 重复学习项目过滤
			for(TechTalentPlanMember iter : mList) {
				if(settemp.contains(iter.getOwner().getId())) {
					continue;
				}
				// 若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
				if(!iter.withinDate(employee)) {
					continue;
				}
				settemp.add(iter.getOwner().getId());
				list.add(iter); 
			}


		}else{
			sqlstr="from StudyGroupMember as Q where Q.owner.state = 1 and Q.owner.id =?0 and ( Q.quarters.id=?1 or Q.employee.id=?2 or Q.department.id=?3 ) ";
			List<StudyGroupMember> mList = dao.findByHQL(dao.getSession(), sqlstr, StudyGroupMember.class,studyGroup.getId(), quartersId, employee.getId(), depId);

			// 重复学习项目过滤
			for(StudyGroupMember iter : mList) {
				if(settemp.contains(iter.getOwner().getId())) {
					continue;
				}
				// 若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
				if(!iter.withinDate(employee)) {
					continue;
				}
				settemp.add(iter.getOwner().getId());
				list.add(iter); 
			}
		}

		return  list != null && list.size() > 0  ?  list.get(0).getId() : "";		 

	}
	
	/**
	 * 学习项目(单个)环节统计概况
	 * @param request
	 * @return
	 */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject getRoundStatistic(HttpServletRequest request) {
		JSONObject result = new JSONObject();
		JSONArray data = new JSONArray();
		int startIndex = TableHelper.parseStartIndex(request);
		int rows = TableHelper.parseRows(request);
		int total = 0;
		
		StudyGroup studyGroup = dao.findById(request.getParameter("id"), StudyGroup.class);
		List<Employee> employeeList = studyGroup.getEmployeeMemberList(dao, true);
		if (StringUtils.isNotBlank(request.getParameter("eids"))) {
			employeeList = employeeList.stream().filter(e -> request.getParameter("eids").contains(e.getId())).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("name"))) {
			employeeList = employeeList.stream().filter(e -> e.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("departmentIds"))) {
			employeeList = employeeList.stream().filter(e -> e.getDepartment() != null && request.getParameter("departmentIds").contains(e.getDepartment().getId())).collect(Collectors.toList());
		}
		if (StringUtils.isNotBlank(request.getParameter("quartersIds"))) {
			employeeList = employeeList.stream().filter(e -> e.getQuarters() != null && request.getParameter("quartersIds").contains(e.getQuarters().getId())).collect(Collectors.toList());
		}
		total = employeeList.size();
		List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundListInOrder();
		List<StudyGRTask> taskList = new ArrayList<>();
		StudyGroupsRound round = null;
		boolean singleFlag = false;
		if (StringUtils.isNotBlank(request.getParameter("roundId"))) {
			singleFlag = true;
			round = dao.findById(request.getParameter("roundId"), StudyGroupsRound.class);
			taskList = round.getStudyGRTasksInOrder();
		}
		int index = 0;
		for (Employee employee : employeeList) {
			if (index >= startIndex && index < startIndex + rows) {
				JSONObject resultObj = new JSONObject();
				resultObj.put("id", employee.getId());
				resultObj.put("name", employee.getUserName());
				resultObj.put("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
				resultObj.put("quarters", employee.getQuarters() != null ? employee.getQuarters().getName() : "");
				resultObj.put("code", employee.getCode());
				JSONArray process = new JSONArray();
				if (singleFlag) {
					for (StudyGRTask task : taskList) {
						if (task == null) {
							continue;
						}
						JSONObject obj = new JSONObject();
						// 成员id和课程id
						obj.put("memberid", getMemberId(employee, studyGroup));
						if (task.getTaskType() == 0) {
							obj.put("id", task.getCourse().getId());
						} else if (task.getTaskType() == 1) {
							obj.put("id", task.getExamination().getId());
						} else if (task.getTaskType() == 2) {
							obj.put("id", task.getQuestionnaire().getId());
							obj.put("answerid", task.getQuestionnaire().hasAnswer(employee));							
						}
						obj.put("type", task.getTaskType());
						process.add(obj);
					}
				} else {
					for (StudyGroupsRound studyGroupsRound : roundList) {
						JSONObject obj = new JSONObject();
						obj.put("roundId", studyGroupsRound.getId());
						obj.put("isComplete", studyGroupsRound.isComplete(dao, employee));
						process.add(obj);
					}
				}
				resultObj.put("process", process);
				data.add(resultObj);
			}
			index++;
		}
		result.put("total", total);
		result.put("data", data);
		
		return result;
	}

	/**
	 * 删除环节
	 * @param session
	 * @param dao
	 * @param round
	 */
	public void deleteStudyGroupRound(Session session, BaseDaoNoGenericsImp dao, StudyGroupsRound round) {
		StudyGroup studyGroup = round.getStudyGroup();
		// 删除roundRecord
		List<SGRoundRecord> roundRecordList = dao.findByHQL(session, "from SGRoundRecord as E where E.round.id = \'" + round.getId() + "\'", SGRoundRecord.class);
		if (roundRecordList.size() > 0) {
			for (SGRoundRecord roundRecord : roundRecordList) {
				roundRecord.setRound(null);
				dao.delete(session, roundRecord);
			}
		}
		List<StudyGroupsRound> roundList = studyGroup.getStudyGroupsRoundList();

      	StudyGroupsRound nextRound = null;

     	List<StudyGroupsRound>  studyGroupsRounds = studyGroup.getStudyGroupsRoundListInOrder();
     	for(int i = 0; i< studyGroupsRounds.size() ;i++){
     		StudyGroupsRound cuGroupsRound = studyGroupsRounds.get(i);
     		if(cuGroupsRound.equals(round)){
     			if(i != studyGroupsRounds.size() -1){
     				nextRound = studyGroupsRounds.get(i+1);
     			}
     			break;
     		}
     	}


		List<StudyGRTask> taskList = round.getStudyGRTasks();
		for (int i = taskList.size() - 1; i >= 0; i--) {
			StudyGRTask task = taskList.get(i);
			if (task == null) {
				continue;
			}
			task.deleteReference(session, dao, trainWebServer.getMediator());
			task.setStudyGroupsRound(null);
			taskList.remove(task);
			dao.delete(session, task);
		}

		Set<StudyGroupWorkFlowInstance> workflowSet = round.getCurrentWF();
		Iterator<StudyGroupWorkFlowInstance> workflowIter = workflowSet.iterator();
		while (workflowIter.hasNext()) {
			StudyGroupWorkFlowInstance workflow = workflowIter.next();
			workflow.setCurNode(nextRound);
			dao.update(session, workflow);
		}
		round.setStudyGRTasks(null);
		round.setStudyGroup(null);
		round.setCurrentWF(null);
		roundList.remove(round);
		studyGroup.setStudyGroupsRoundList(roundList);
		dao.delete(session, round);
		dao.update(session, studyGroup);

	}

	/**
	 * 删除学习任务
	 * @param session
	 * @param dao
	 * @param task
	 */
	public void deleteTask(Session session, BaseDaoNoGenericsImp dao, StudyGRTask task) {
		StudyGroupsRound round = task.getStudyGroupsRound();
		round.getStudyGRTasks().remove(task);
		task.deleteReference(session, dao, trainWebServer.getMediator());
		dao.update(session, round);
		task.setStudyGroupsRound(null);
		dao.delete(session, task);
	}
	
	public void updateReport(Session session, String id)
	{
		JSONObject param = new JSONObject();
		param.put("id", id);
		TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.UPDATREPORT, param);
	}

	/**
	 * 删除人才鉴定证书
	 * @param request
	 * @return
	 */
	public JSONObject delTrainingCert(HttpServletRequest request) {
		try (Session session = dao.openSession()) {
			Transaction transaction = session.beginTransaction();

			// 所有绑定证书的学习项目
			List<StudyGroup> studyGroupList = dao.findByHQL(session, "from StudyGroup as E where E.needCert = 1", StudyGroup.class);
			Map<TrainingCert, Set<StudyGroup>> map = new HashMap<>();
			for (StudyGroup studyGroup : studyGroupList) {
				for (TrainingCert trainingCert : studyGroup.getCertSet()) {
					if (map.containsKey(trainingCert)) {
						map.get(trainingCert).add(studyGroup);
					} else {
						Set<StudyGroup> studyGroupSet = new HashSet<>();
						studyGroupSet.add(studyGroup);
						map.put(trainingCert, studyGroupSet);
					}
				}
			}
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids").toString());
			String errorStr = "";
			for (int i = 0; i < ids.size(); i++) {
				TrainingCert trainingCert = dao.findById(session, ids.get(i).toString(), TrainingCert.class);
				if (map.containsKey(trainingCert)) {
					errorStr += "<p>" + LangHelper.getMessage("y_0074") + "：" + trainingCert.getName() + LangHelper.getMessage("x_0254") + "：</p>";
					Set<StudyGroup> studyGroupSet = map.get(trainingCert);
					Iterator iterator = studyGroupSet.iterator();
					while (iterator.hasNext()) {
						StudyGroup studyGroup = (StudyGroup) iterator.next();
						if (studyGroup.getTrainPlanTask() != null) {
							errorStr += "<p>" + LangHelper.getMessage("y_0030") + "(" + studyGroup.getTrainPlanTask().getOwner().getCode() + ":" + studyGroup.getTrainPlanTask().getOwner().getName() +
									")--" + LangHelper.getMessage("auto_1671") + "(" + studyGroup.getCode() + ":" + studyGroup.getName() + ")</p>";
						} else {
							errorStr += "<p>" + LangHelper.getMessage("z_0572") + "(" + studyGroup.getCode() + ":" + studyGroup.getName() + ")</p>";
						}
					}
				}
				if (errorStr.isEmpty()) {
					trainingCert.setDelete(true);
					dao.update(session, trainingCert);
				} else {
					continue;
				}
			}
			if (!errorStr.isEmpty()) {
				return OperResult.onlyCreateResult(OperResult.Failed, errorStr);
			}

			try {
				transaction.commit();
			} catch (Exception e) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
			}
		}

		return OperResult.CreateResult(OperResult.Success);
	}
	
}
