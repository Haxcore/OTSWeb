package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.TableObj.TableOperResult;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.BizException;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.CommTreeRoot_Enum;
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
import com.supcon.organizeEntity.EmployeeTrainingCert;
import com.supcon.organizeEntity.EmployeeTrainingMedal;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeEntity.TrainingMedal;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.ApplyAddTalentTrainTable;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseTaskBase;
import com.supcon.trainWeb.Entity.CourseTaskExamination;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.QuestionnaireMemAsetsObj;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupWorkFlowInstance;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainPlanTask;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 人才鉴定service
 * @author lijiaxin
 * @date 2023年10月9日
 */
@Service
public class TalentTrainServer {

    private final Logger logger = LoggerFactory.getLogger(TalentTrainServer.class);

    private static SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static DecimalFormat df = new DecimalFormat("0.00");

    @Autowired
    private BaseDaoNoGenericsImp dao;
    @Autowired
    public TrainWebServer trainWebServer;
    
    @Autowired
	private RedisStringUtil redisStringUtil;

    /**
     * 添加或编辑人才培训计划
     * @param request
     * @param fromFile
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addOrEditTalentTrain(HttpServletRequest request, MultipartFile fromFile) {
        TechTalentPlan techTalentPlan = null;
        JSONObject oldTechTalentPlan = new JSONObject();
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        try {
            boolean needUpdate = false;
            if (StringUtils.isNotBlank(request.getParameter("pid"))) {
                needUpdate = true;
                techTalentPlan = dao.findById(request.getParameter("pid"), TechTalentPlan.class);
                oldTechTalentPlan = techTalentPlan.getJSONData();
            } else {
                techTalentPlan = new TechTalentPlan();
                techTalentPlan.setId(UUID.randomUUID().toString());
                techTalentPlan.setCode(GlobleCodeMsg.getInstance().getMaxTalentPlanStr(dao, dao.getSession()));
                techTalentPlan.setCreateBy(employee);
                techTalentPlan.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
                techTalentPlan.getAdminSet().add(employee);
            }
            
            if (StringUtils.isNotBlank(request.getParameter("name"))) {
                if (!needUpdate || !techTalentPlan.getName().equals(request.getParameter("name"))) {
                    int dumplicateName = Integer.parseInt(dao.findCountByHQL(
                            "select count(*) from TechTalentPlan as E where E.name = \'" + request.getParameter("name") + "\' and (E.isDeleted is null or E.isDeleted = 0)").toString());
                    if (dumplicateName > 0) {
                        return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0743"));
                    }
                }
                techTalentPlan.setName(request.getParameter("name"));
            }
            if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
                techTalentPlan.setStartTimeTamp(sdf.parse(request.getParameter("startTime")));
            } else {
                techTalentPlan.setStartTimeTamp(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
                techTalentPlan.setEndTimeTamp(sdf.parse(request.getParameter("endTime")));
            } else {
                techTalentPlan.setEndTimeTamp(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
                CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
                techTalentPlan.setType(commTree);
            }
            if (StringUtils.isNotBlank(request.getParameter("wfid"))) {
                techTalentPlan.setWfid(request.getParameter("wfid"));
            }
            if (StringUtils.isNotBlank(request.getParameter("isOpen"))) {
                String isOpen = request.getParameter("isOpen");
                techTalentPlan.setIsOpen(isOpen.equals("0") ? false : true);
                if (techTalentPlan.getIsOpen() && StringUtils.isBlank(techTalentPlan.getWfid())) {
                    return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1919"));
                }
            }
            if (StringUtils.isNotBlank(request.getParameter("certType"))) {
 
                if(techTalentPlan.getAcquireCertType()!= null && techTalentPlan.getAcquireCertType().equals(request.getParameter("certType")) 
                		&& techTalentPlan.hasMemberCompleted(dao)) {
                    return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0255"));
                }
                techTalentPlan.setAcquireCertType(request.getParameter("certType"));
            }
            techTalentPlan.setIntruction(request.getParameter("intruction"));
            // 图片文件
            if (fromFile != null) {
                // 获取上传的原始文件名
                String fileName = fromFile.getOriginalFilename();
                // 获取文件后缀
                String fileSuffix = fileName.substring(fileName.lastIndexOf("."), fileName.length());
                // 设置文件上传路径
                String filePath = "/" + FileDirectory_Enum.uploadTrainHeadPath + "/" + UUID.randomUUID().toString() + fileSuffix;    // 相对路径
                DistributionBaseMgr.upload(fromFile, filePath);    // 写入到文件
                // 删除源文件
                if (StringUtils.isNotBlank(techTalentPlan.getImgServerPath())) {
                    DistributionBaseMgr.deleteFile(techTalentPlan.getImgServerPath());
                }
                techTalentPlan.setImgServerPath(filePath);
            }

//            dao.saveOrUpdate(techTalentPlan);
            if (!needUpdate) {
            	dao.save(techTalentPlan);
            } else {
            	dao.update(techTalentPlan);
            }

            // 操作日志
            JSONArray logParams = new JSONArray();
            String logDesc = "";
            if (StringUtils.isNotBlank(request.getParameter("id"))) {
                logDesc = "x_0757";
                // 只显示被修改过的属性
                if (!oldTechTalentPlan.get("code").equals(techTalentPlan.getCode())) {
                    logParams.add("4000_43" + ":" + oldTechTalentPlan.get("code") + "-->" + techTalentPlan.getCode());
                }
                if (!oldTechTalentPlan.get("name").equals(techTalentPlan.getName())) {
                    logParams.add("x_0671" + ":" + oldTechTalentPlan.get("name") + "-->" + techTalentPlan.getName());
                }
                if (!oldTechTalentPlan.get("typeid").equals(techTalentPlan.getType().getId())) {
                    logParams.add("x_0758" + ":" + oldTechTalentPlan.get("type") + "-->" + techTalentPlan.getType().getName());
                }
            } else {
                logDesc = "x_0070";
                logParams.add("4000_43" + ":" + techTalentPlan.getCode());
                logParams.add("x_0671" + ":" + techTalentPlan.getName());
                logParams.add("x_0758" + ":" + techTalentPlan.getType().getName());
            }
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc, logParams.toJSONString());
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.toString());
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 申请加入人才培训计划
     * @param request
     * @return
     */
    public JSONObject applyAddTalentTrain(HttpServletRequest request) {
        JSONObject workflowObj = new JSONObject();

        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            Map<String, String[]> param = new HashMap<>();

            param.put("wfid", new String[1]);
            param.put("TableType", new String[1]);
            param.get("TableType")[0] = ApplyAddTalentTrainTable.tableName;

            param.put("actionStartId", new String[1]);
            param.get("actionStartId")[0] = dao.findById(session, request.getParameter("id"), TechTalentPlan.class).getWfid();

            param.put("oper", new String[1]);
            param.get("oper")[0] = TableOperResult.sub;

            param.put("typeid", new String[1]);
            param.get("typeid")[0] = "ffff";

            param.put("_creater", new String[1]);
            param.get("_creater")[0] = "";

            param.put("TalentTrainId", new String[1]);
            param.get("TalentTrainId")[0] = request.getParameter("id");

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

    // 查询当前人员所有审批过程中的培训计划申请表单
    public Set<String> getAllApplyingSet(BaseDaoNoGenericsImp dao, String eid) {
        Set<String> set = new HashSet<String>();
        List<ApplyAddTalentTrainTable> tableList = dao.findByHQL("from ApplyAddTalentTrainTable as TB where TB.state = 0 and TB.employee.id = \'" + eid + "\'", ApplyAddTalentTrainTable.class);
        if (tableList != null && tableList.size() > 0) {
            for (ApplyAddTalentTrainTable table : tableList) {
                if (table.getTechTalentPlan() != null) {
                    set.add(table.getTechTalentPlan().getId());
                }
            }
        }

        return set;
    }

    /**
     * 查询人才培训计划
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject selectTalentTrainList(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        Set<String> applyingTalentTrainIds = getAllApplyingSet(dao, GlobalInfo.getUserInfo());

        List<String> filterList = new ArrayList<String>();
        filterList.add("(E.isDeleted is null or E.isDeleted = 0)");
        if (StringUtils.isNotBlank(request.getParameter("selecttype"))) {
            if (request.getParameter("selecttype").equals("forcenter")) {
                filterList.add("E.isOpen != 0");
                filterList.add("E.state = 1");
                filterList.add("(E.isClose is null or E.isClose = 0)");
                if (StringUtils.isNotBlank(request.getParameter("name"))) {
                    filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
                }
            }
        }
        if (StringUtils.isNotBlank(request.getParameter("title"))) {
            filterList.add("E.name like \'%" + request.getParameter("title") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
            List<CommTree> children = new ArrayList<CommTree>();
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
        }
        if (StringUtils.isNotBlank(request.getParameter("code"))) {
            filterList.add("E.code like \'%" + request.getParameter("code") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("auth_range"))) {
            JSONObject ret = CommonHelper.createAuthorityFilterByCode(request.getParameter("auth_range"), trainWebServer.getMediator(), "E.createBy");
            if(!ret.containsKey(Authority.isaddmin))
            {
            	List<String> idList = dao.getSession().createSQLQuery("select id from TechTalentPlan where '" + GlobalInfo.getUserInfo() +
            			"' in (select Employee_id from techTalentPlan_Employee adminset1_ where TechTalentPlan.id = TechTalentPlan_id)").list();

            	String adminFilter = "";
            	for (String id : idList) {
            		if (adminFilter.isEmpty()) {
            			adminFilter = "\'" + id + "\'";
            		} else {
            			adminFilter += ",\'" + id + "\'";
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
        List<TechTalentPlan> techTalentPlanList = dao.findByHQL("from TechTalentPlan as E " + TableHelper.buildfilter(filterList, true) + order, TechTalentPlan.class, startIndex, rows);
        total = Integer.parseInt(dao.findCountByHQL("select count(*) from TechTalentPlan as E " + TableHelper.buildfilter(filterList, true)).toString());
        
        for (TechTalentPlan techTalentPlan : techTalentPlanList) {
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", techTalentPlan.getId());
            dataRow.setValue("code", techTalentPlan.getCode() != null ? techTalentPlan.getCode() : "");
            dataRow.setValue("name", techTalentPlan.getName() != null ? techTalentPlan.getName() : "");
            if (techTalentPlan.getType() != null) {
//                dataRow.setValue("type", techTalentPlan.getType().showCompleteContractor());
            	dataRow.setValue("type", (StringUtils.isNotEmpty(techTalentPlan.getType().getCode()) ? techTalentPlan.getType().getCode():"")+":"+techTalentPlan.getType().getName());
            	dataRow.setValue("typeid", techTalentPlan.getType().getId());
            }
            dataRow.setValue("startTime", techTalentPlan.getStartTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("endTime", techTalentPlan.getEndTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("createBy", techTalentPlan.getCreateBy() != null ? techTalentPlan.getCreateBy().getName() : "");
            dataRow.setValue("createTime", techTalentPlan.getCreateTime() != null ? CommonHelper.formatData(techTalentPlan.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("state", techTalentPlan.getStateText());
            dataRow.setValue("isClose", techTalentPlan.getIsClose() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677"));
            
        	//todo 这里应该按照各个培训内容的时间判断，待修改
			try {
				long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
				dataRow.setValue("nostart", techTalentPlan.getStartTimeTamp() != null ?  techTalentPlan.getStartTimeTamp().getTime() > currenTime : false);//是否开始
				dataRow.setValue("isEnd", techTalentPlan.getEndTimeTamp() != null ?  techTalentPlan.getEndTimeTamp().getTime() <  currenTime :false);//是否结束

			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
            
            dataRow.setValue("intruction", techTalentPlan.getIntruction() != null ? techTalentPlan.getIntruction() : "");
            dataRow.setValue("wfid", StringUtils.isNotBlank(techTalentPlan.getWfid()) ? techTalentPlan.getWfid() : "");
            dataRow.setValue("isOpen", techTalentPlan.getIsOpen());
            if (techTalentPlan.getAcquireCertType() != null) {
                dataRow.setValue("acquireCertType", techTalentPlan.getAcquireCertType().equals("0") ? LangHelper.getMessage("y_0035") : LangHelper.getMessage("y_0036"));
            }
            dataRow.setValue("hasin", employee != null ? techTalentPlan.hasMember(employee) : false);
            dataRow.setValue("hasapply", applyingTalentTrainIds.contains(techTalentPlan.getId()));
            dataRow.setValue("fromFile", techTalentPlan.getImgServerPath() != null ? techTalentPlan.getImgServerPath() : "");
            
            JSONObject dataJSON = techTalentPlan.getTechPlanStatisData(redisStringUtil);
            
       
            Integer employeeListNum = dataJSON.getIntValue("totalNum");
            Integer pemployeeListNum = dataJSON.getIntValue("particleNum");
            Integer completeNum = dataJSON.getIntValue("completeNum");

            dataRow.setValue("studyNums",employeeListNum);
            dataRow.setValue("particlesNums", pemployeeListNum+"("+ (employeeListNum != 0 ? (df.format((double) pemployeeListNum / employeeListNum * 100)+"%") : "0%")+")");
            dataRow.setValue("finishNums", completeNum+"("+ (employeeListNum != 0 ? (df.format((double) completeNum / employeeListNum * 100)+"%") : "0%")+")");
            
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 发布/停止
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject publishOrStop(HttpServletRequest request) {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        String canReview = request.getParameter("canReview") != null ? request.getParameter("canReview") : "";    // -1：不做改变，0：关闭，1：发布
        if (StringUtils.isNotBlank(canReview)) {
            // 发布状态或不做改变则不处理
            if (canReview.equals("-1") ||
                    (canReview.equals("0") && techTalentPlan.getState() == TrainState.nopublish) ||
                    (canReview.equals("1") && techTalentPlan.getState() == TrainState.publish)) {
                return OperResult.CreateResult(OperResult.Success, techTalentPlan.getState().toString());
            }
        }
        if (techTalentPlan.getState() == TrainState.publish) {
            techTalentPlan.setState(TrainState.nopublish);
        } else {
            techTalentPlan.setState(TrainState.publish);
        }

        List<TrainPlanTask> taskList = techTalentPlan.getTaskList();
        if (taskList.size() > 0) {
            for (TrainPlanTask trainPlanTask : taskList) {
                StudyGroup studyGroup = trainPlanTask.getStudyGroup();
                if (studyGroup != null ){ 
                	if( studyGroup.getStudyGroupsRoundListInOrder().size() > 0){
                		for (StudyGroupsRound round : studyGroup.getStudyGroupsRoundListInOrder()) {
                			for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                				if (task == null) {
                					continue;
                				}
                				if (task.getExamination() != null) {
                					if (task.getExamination().getPaper() == null) {
                						return OperResult.CreateResult(OperResult.Failed,  LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604") + ":" + round.getName() + LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + LangHelper.getMessage("auto_1922"));
                					}
                					if (task.getExamination().getPaper().getTaskEnum() == Task_Enum.FIXED) {
                						String str = task.getExamination().getPaper().checkPaper(dao);
                						if (!str.isEmpty()) {
                							return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604") + ":" + round.getName() + LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + "--" + str);
                						}
                					} else if (!task.getExamination().checkPaperState()) {
                						return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604") + ":" + round.getName() + LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + "--" + LangHelper.getMessage("l_0005"));
                					}
                					task.getExamination().setState(techTalentPlan.getState());
                				} else if (task.getCourse() != null) {
                					List<CourseTaskBase> courseTaskBases = task.getCourse().getCourseTaskBaseList();
                					for (CourseTaskBase courseTaskBase : courseTaskBases) {
                						if(courseTaskBase.getType().equals("examinationtask")) {
                							CourseTaskExamination courseTaskExamination = (CourseTaskExamination) courseTaskBase;
                							if(courseTaskExamination.getExaminationPaper() == null){
                								return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604") + ":" + round.getName() + LangHelper.getMessage("z_0606") + "--"+task.getCourse().getName() +"--"+ LangHelper.getMessage("z_0607") + ":" + courseTaskExamination.getTitle() + "" + LangHelper.getMessage("auto_1924") + "");
                							}

                							String str = courseTaskExamination.getExaminationPaper().checkPaper(dao);
                							if(!courseTaskExamination.getExaminationPaper().getTaskEnum().equals(Task_Enum.FIXED)) {
                								str = courseTaskExamination.checkPaperState(str);
                							}
                							if(!str.isEmpty()) {
                								return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604") + ":" + round.getName()+ LangHelper.getMessage("z_0606") + "--"+task.getCourse().getName() + "--"+LangHelper.getMessage("z_0607") + ":" + courseTaskExamination.getTitle() + "" + LangHelper.getMessage("auto_1672") + "" + str);
                							}
                						}
                						
                					}
                					task.getCourse().setState(techTalentPlan.getState());
            						if (task.getCourse().getState().equals(TrainState.publish)) {    // 创建群聊
            							task.getCourse().createChatRoom();
            						}
                					
                 					
                					if(task.getCourse().getState().equals(TrainState.publish)){
                						String strCourseTask = task.getCourse().checkTask(dao,this.trainWebServer.getMediator());
                						if(StringUtils.isNotBlank(strCourseTask)) {
                							if(strCourseTask.equals("weightError")) {//自动归一化
                								task.getCourse().autoNormalization();
                								this.updateReport(dao.getSession(),task.getCourse().getId());
                							}else {
                								return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("z_0119") +":"+studyGroup.getName()+"--"+LangHelper.getMessage("z_0604")+":"+ round.getName()+LangHelper.getMessage("z_0606")+"--"+task.getCourse().getName()+":"+strCourseTask);
                	
                							}
                						}
                					
                					}
                 				}
                			}
                		}
                	}
                	studyGroup.setState(techTalentPlan.getState());
                	
                	if(studyGroup.getState() == TrainState.publish) {
                		JSONObject param1=new JSONObject();
                		param1.put("id", studyGroup.getId());
                		param1.put("type","publish");
                		TrainWebReportJobTask.getInstance().addEvent(dao.getSession() ,WebReportEvent.STUDYGROUP_PUBLIC, param1); 
                	}
                }
            }
        }

        // 操作日志
        JSONArray logArray = new JSONArray();
        logArray.add("4000_43" + ":" + techTalentPlan.getCode());
        logArray.add("y_0020" + ":" + techTalentPlan.getName());

        if(techTalentPlan.getState() == TrainState.publish) {
        	
        	if(taskList == null || taskList.size() == 0) {
				return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0256"));
        	}

        	String error = techTalentPlan.checkTaskWithinTime(request);
			if(!error.isEmpty()) {
				return OperResult.CreateResult(OperResult.Failed,error);
			}
        	
            this.trainWebServer.getMediator().addLog(dao.getSession(),GlobalInfo.getUserInfo(), "x_0067", logArray.toJSONString());
            JSONObject param = new JSONObject();
            param.put("id", techTalentPlan.getId());
            param.put("type", "publish");
            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(), WebReportEvent.TALENTTRAIN_PUBLIC, param);
        } else {
            this.trainWebServer.getMediator().addLog(dao.getSession(),GlobalInfo.getUserInfo(), "x_0068", logArray.toJSONString());
        }
        
        
        dao.update(techTalentPlan);

        return OperResult.CreateResult(OperResult.Success, techTalentPlan.getState().toString());
    }

    /**
     * 我的培训计划列表
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryMyTalentTrainList(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        String depId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
        String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
        String start = request.getParameter("startTime");
        String end = request.getParameter("endTime");
        Date startTime = StringUtils.isNotBlank(start) ? TypeUtils.castToDate(start) : TypeUtils.castToDate(0);
        Date endTime = StringUtils.isNotBlank(end) ? TypeUtils.castToDate(end) : TypeUtils.castToDate("2999-12-29");

        String order = "";
        String sidx = StringUtils.isNotBlank(request.getParameter("sidx")) ? request.getParameter("sidx") : "createtime" ;
        String sord = StringUtils.isNotBlank(request.getParameter("sord")) ? request.getParameter("sord") : "desc" ;
        if (sidx.equals("createTime")) {
//            order = " order by Q.createTime " + sord;
        } else if (sidx.equals("start")) {
            order = " order by Q.owner.startTime " + sord;
        } else if (sidx.equals("end")) {
            order = " order by Q.owner.endTime " + sord;
        } else {
            order = " order by Q. " + sidx + " " + sord;
        }
        
        String planID = request.getParameter("planid");
        String filterParm = StringUtils.isNotBlank(planID) ?  " and Q.owner.id =\'"+planID+"\' " : "";
        
        // App添加名称过滤
        if (StringUtils.isNoneBlank(request.getParameter("name"))) {

        	String nameFilter =" Q.owner.name like \'%" + request.getParameter("name") + "%\' ";         
        	filterParm += " and "+nameFilter  ;
        }
        
        if (StringUtils.isNoneBlank(request.getParameter("code"))) {

        	String codeFilter =" Q.owner.code like \'%" + request.getParameter("code") + "%\' ";
        	filterParm += " and "+codeFilter  ;
        }
        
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
 
        
        
        String hql = "from TechTalentPlanMember as Q where Q.owner.state = 1 and (Q.employee.id =?0 or Q.department.id=?1 or Q.quarters.id=?2) and "
                + "(Q.createtime >=?3 and Q.createtime <=?4) and (Q.owner.isDeleted is null or Q.owner.isDeleted = 0) "+filterParm + order;
        List<TechTalentPlanMember> memberList = dao.findByHQL(dao.getSession(), hql, TechTalentPlanMember.class, GlobalInfo.getUserInfo(), depId, quartersId, startTime, endTime);
      
        // 重复培训计划过滤
        List<TechTalentPlanMember> tempList = new ArrayList<>();
        Set<String> tempIds = new HashSet<>();
        for (TechTalentPlanMember member : memberList) {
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

        String fromType = request.getParameter("fromType");    // 请求的类型
          
         for (int i = 0; i < memberList.size(); i++) {
            JSONObject temp = new JSONObject();
            TechTalentPlan tPlan = memberList.get(i).getOwner();
            
            double studyProcess = tPlan.getProcess(employee);
            temp.put("studyProcess", studyProcess);//学习进度
            
            double completeProcess = tPlan.getCompleteProcess(dao,employee);
			temp.put("completeProcess",completeProcess);//完成进度
			
			if(completeState == 1 && completeProcess < 100 || completeState == 0  && completeProcess == 100) {
				continue;
			}
			

            temp.put("year", CommonHelper.formatData(tPlan.getCreateTime(), "yyyy"));
            temp.put("month", CommonHelper.formatData(tPlan.getCreateTime(), "MM-dd"));
            temp.put("id", tPlan.getId());
            temp.put("memberid", memberList.get(i).getId());
            temp.put("name", tPlan.getName());
            temp.put("code", tPlan.getCode());
            temp.put("type", tPlan.getType() != null ? (tPlan.getType().getName() != null ? tPlan.getType().getName() : "") : "");
            temp.put("isclose", tPlan.getIsClose());
            temp.put("startTime", tPlan.getStartTimeTamp() == null ? "": tPlan.getStartTimeTamp().toString());
            temp.put("endTime", tPlan.getEndTimeTamp() == null ? "" : tPlan.getEndTimeTamp().toString());
            temp.put("induction", tPlan.getIntruction());
            temp.put("createtime", CommonHelper.formatData(tPlan.getCreateTime(), "yyyy-MM-dd"));
            // 封面
            if (tPlan.getImgServerPath() != null) {
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), tPlan.getImgServerPath());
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
            temp.put("isclose", tPlan.getIsClose() );//是否结案
            boolean planNoStart = false;
            boolean planIsEnd = false;
            try {
            	long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
            	planNoStart = tPlan.getStartTimeTamp() != null ?  tPlan.getStartTimeTamp().getTime() > currenTime : false;
            	planIsEnd = tPlan.getEndTimeTamp() != null ?  tPlan.getEndTimeTamp().getTime() <  currenTime :false;
            			
				temp.put("nostart",planNoStart );//是否开始
	            temp.put("isEnd", planIsEnd);//是否结束

			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

            if(fromType != null && fromType.equals("forDetail")){

            	// 学习项目集合
            	JSONArray jsonArray = new JSONArray();
            	if (memberList.get(i).getOwner().getTaskList().size() > 0) {
            		for (TrainPlanTask trainPlanTask : memberList.get(i).getOwner().getTaskList()) {
            			if (trainPlanTask.getStudyGroup() != null) {
            				JSONObject jsonObject = new JSONObject();
            				jsonObject.put("id", trainPlanTask.getStudyGroup().getId());
            				jsonObject.put("code", trainPlanTask.getStudyGroup().getCode());
            				jsonObject.put("name", trainPlanTask.getStudyGroup().getName());
            				jsonObject.put("type", trainPlanTask.getStudyGroup().getType().getName());
            				jsonObject.put("startTime", trainPlanTask.getStudyGroup().getStartTimeTamp() != null ? CommonHelper.formatData(trainPlanTask.getStudyGroup().getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            				jsonObject.put("endTime", trainPlanTask.getStudyGroup().getEndTimeTamp() != null ? CommonHelper.formatData(trainPlanTask.getStudyGroup().getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            				jsonObject.put("createBy", trainPlanTask.getStudyGroup().getCreateBy().getName());
            				jsonObject.put("createTime", trainPlanTask.getStudyGroup().getCreateTime());
            				
            				jsonObject.put("isclose", trainPlanTask.getStudyGroup().getIsClose());
            				
            				// 封面
            				if (trainPlanTask.getStudyGroup().getImgServerPath() != null) {
            					String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), trainPlanTask.getStudyGroup().getImgServerPath());
            					jsonObject.put("imgUrl", str);    // 文件URL地址
            				} else {
            					jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            				}

            				try {
            					long currenTime =CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
            					jsonObject.put("nostart", trainPlanTask.getStudyGroup().getStartTimeTamp() != null ?  trainPlanTask.getStudyGroup().getStartTimeTamp().getTime() > currenTime : planNoStart);//是否开始
            					jsonObject.put("isEnd", trainPlanTask.getStudyGroup().getEndTimeTamp() != null ?  trainPlanTask.getStudyGroup().getEndTimeTamp().getTime() <  currenTime : planIsEnd);//是否结束

            				} catch (ParseException e) {
            					// TODO Auto-generated catch block
            					e.printStackTrace();
            				}                        
            				jsonArray.add(jsonObject);
            			}
            		}
            	}
            	temp.put("taskList", jsonArray);
            }
            
            ary.add(temp);
        }
         
         //如果采用创建时间排序，这里对ary进行完成度和时间的排序
         if (sidx.equalsIgnoreCase("createTime")) {

        	 Comparator<Object> qComparator=null;

        	 qComparator=new Comparator<Object>() {
        		 @Override
        		 public int compare(Object obj1, Object obj2) {
        			 JSONObject o1 = (JSONObject)obj1;
        			 JSONObject o2 = (JSONObject)obj2;
        			 
        			 Double tc1=o1.getDouble("completeProcess");
        			 Double ts1=o1.getDouble("studyProcess");
        			 Timestamp tt1 = null;
					try {
						tt1 = CommonHelper.PaserToTimestammp(o1.getString("createtime"),"yyyy-MM-dd");
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}

        			 Double tc2=o2.getDouble("completeProcess");
        			 Double ts2=o2.getDouble("studyProcess");
        			 Timestamp tt2 = null;
					try {
						tt2 = CommonHelper.PaserToTimestammp(o2.getString("createtime"),"yyyy-MM-dd");
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}

        			 //先比较完成度
        			 int result1 = tc1.compareTo(tc2);
        			 if(result1 != 0) {
        				 return result1;
        			 }

        			 //再比较学习进度
        			 int result2 = ts1.compareTo(ts2);
        			 if(result2 != 0) {
        				 return result2;
        			 }

        			 //最后比较创建时间
        			 return tt1 != null && tt2 != null ? tt1.compareTo(tt2):0;
        		 }
        	 };


        	 if(sord.equals("desc")) {
        		 qComparator=qComparator.reversed();//降序
        	 }
        	 ary.sort(qComparator);
         }

        // 分页过滤
         JSONArray aryFilter = new JSONArray();
         for (int i = startIndex; (i < startIndex + rows) && i < ary.size(); i++) {
        	 aryFilter.add(ary.get(i));
         }
         resultObj.put("records", ary.size());
         resultObj.put("data", aryFilter);
         resultObj.put("total", Math.ceil(memberList.size() * 1.0 / rows));
         resultObj.put("totalNum", memberList.size());
        return resultObj;
    }

    /**
     * 培训计划详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryTalentTrainInfo(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        resultObj.put("id", techTalentPlan.getId());
        resultObj.put("code", techTalentPlan.getCode());
        resultObj.put("name", techTalentPlan.getName());
        resultObj.put("type", techTalentPlan.getType() != null ? (StringUtils.isNotEmpty(techTalentPlan.getType().getCode()) ? techTalentPlan.getType().getCode():"")+":"+techTalentPlan.getType().getName() : "");
        resultObj.put("startTime", techTalentPlan.getStartTimeTamp());
        resultObj.put("endTime", techTalentPlan.getEndTimeTamp());
        resultObj.put("intruction", StringUtils.isNotBlank(techTalentPlan.getIntruction())? techTalentPlan.getIntruction() :"");
        resultObj.put("isOpen", techTalentPlan.getIsOpen());
        resultObj.put("state", techTalentPlan.getState());
        resultObj.put("isClose", techTalentPlan.getIsClose());
        resultObj.put("createBy", techTalentPlan.getCreateBy().getName());
        resultObj.put("createTime", techTalentPlan.getCreateTime());
        resultObj.put("certType", techTalentPlan.getAcquireCertType() != null ? techTalentPlan.getAcquireCertType() : "");
        resultObj.put("wfid", StringUtils.isNotBlank(techTalentPlan.getWfid()) ? techTalentPlan.getWfid() : "");
        resultObj.put("wfName", StringUtils.isNotBlank(techTalentPlan.getWfid()) ? LangHelper.getMessage(trainWebServer.getMediator().getWorkFlowNameById(techTalentPlan.getWfid())) : "");
        resultObj.put("imgServerPath", techTalentPlan.getImgServerPath());
        try {
            resultObj.put("useful", techTalentPlan.isWithinTimeFrame());
        } catch (ParseException e) {
            e.printStackTrace();
        }

        JSONArray tasks = new JSONArray();
        for (int i = 0; i < techTalentPlan.getTaskList().size(); i++) {
            TrainPlanTask task = techTalentPlan.getTaskList().get(i);
            JSONObject taskObj = new JSONObject();
            StudyGroup studyGroup = task.getStudyGroup();
            taskObj.put("id", studyGroup.getId());
            taskObj.put("name", studyGroup.getName());
            taskObj.put("code", studyGroup.getCode());
            taskObj.put("type", studyGroup.getType().getName());
            taskObj.put("startTime", studyGroup.getStartTimeTamp());
            taskObj.put("endTime", studyGroup.getEndTimeTamp());
            taskObj.put("intruction", studyGroup.getIntruction());
            taskObj.put("imgServerPath", studyGroup.getImgServerPath());
            taskObj.put("isComplete", studyGroup.isComplete(dao, employee));
             // 证书集合
            Set<TrainingCert> certSet = studyGroup.getAllValidCert();
            if (certSet.size() > 0) {
                JSONArray certAry = new JSONArray();
                for (TrainingCert cert : certSet) {
                    JSONObject certObj = new JSONObject();
                    certObj.put("id", cert.getId());
                    certObj.put("name", cert.getName());
                    certObj.put("typeid", cert.getTypeDicItem() != null ? cert.getTypeDicItem().getId() : "");
                    certObj.put("type", cert.getTypeDicItem()!= null ? cert.getTypeDicItem().getName() : "");
                    certObj.put("certOrg", cert.getCertOrg());
                    certObj.put("effectType", cert.getEffectType().equals("0") ? LangHelper.getMessage("auto_1731") : LangHelper.getMessage("x_0257"));
                    certObj.put("effectEndTime", cert.getEffectEndTime() != null ? cert.getEffectEndTime() : "");
                    certObj.put("profile", cert.getProfile() != null ? cert.getProfile() : "");
                    certAry.add(certObj);
                }
                taskObj.put("certAry", certAry);
            }
            tasks.add(taskObj);
        }
        resultObj.put("tasks", tasks);

        return resultObj;
    }

    public void updateTalentTrainMember(Session session, String id) {
        JSONObject param = new JSONObject();
        param.put("id", id);
        TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.TALENTTRAIN_UPDATE_USERS, param);
    }
    
    public void delTalentTrainMember(Session session,JSONObject param) {
 
        TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.TALENTTRAIN_DELETE_MEMBER, param);
    }

    /**
     * 添加培训计划成员
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember(HttpServletRequest request) {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        if (techTalentPlan.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }

        Set<String> existEmployeeIds = new HashSet<String>();
        List<MemberBasic> existMemberList = techTalentPlan.getCourseMemberAllList();
        for (MemberBasic memberBasic : existMemberList) {
            if (memberBasic.getEmployee() != null) {
                existEmployeeIds.add(memberBasic.getEmployee().getId());
            }
        }

        boolean add = false;
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            if (existEmployeeIds.contains(data.getString("id"))) {
                continue;
            }
            add = true;
            TechTalentPlanMember techTalentPlanMember = new TechTalentPlanMember();
            techTalentPlanMember.setEmployee(dao.findById(data.getString("id"), Employee.class));
            dao.save(techTalentPlanMember);
            techTalentPlan.getCourseMemberAllList().add(techTalentPlanMember);
            techTalentPlanMember.setOwner(techTalentPlan);
            dao.update(techTalentPlan);
        }
        updateTalentTrainMember(dao.getSession(), techTalentPlan.getId());
        
        if(add) {
        	this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
					"getTechPlanStatisData_totalStuNoRefKey_"+techTalentPlan.getId()));
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加培训计划成员——部门
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Department(HttpServletRequest request) {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        if (techTalentPlan.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }

        List<MemberBasic> existMemberList = techTalentPlan.getCourseMemberAllList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        boolean add = false;
        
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

            add =true;
            TechTalentPlanMember techTalentPlanMember = new TechTalentPlanMember();
            Department department = dao.findById(data.getString("id"), Department.class);
            techTalentPlanMember.setDepartment(department);
            techTalentPlanMember.setOwner(techTalentPlan);
            dao.save(techTalentPlanMember);
            techTalentPlan.getCourseMemberAllList().add(techTalentPlanMember);
            dao.update(techTalentPlan);
        }
        updateTalentTrainMember(dao.getSession(), techTalentPlan.getId());
        if(add) {
        	this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
        			"getTechPlanStatisData_totalStuNoRefKey_"+techTalentPlan.getId()));
        }
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加培训计划成员——职位
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        if (techTalentPlan.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }

        List<MemberBasic> existMemberList = techTalentPlan.getCourseMemberAllList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        boolean add = false;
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
            add = true;
            TechTalentPlanMember techTalentPlanMember = new TechTalentPlanMember();
            Quarters quarters = dao.findById(data.getString("id"), Quarters.class);
            techTalentPlanMember.setQuarters(quarters);
            techTalentPlanMember.setOwner(techTalentPlan);
            dao.save(techTalentPlanMember);
            techTalentPlan.getCourseMemberAllList().add(techTalentPlanMember);
            dao.update(techTalentPlan);
        }
        updateTalentTrainMember(dao.getSession(), techTalentPlan.getId());

        if(add) {
        	this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
        			"getTechPlanStatisData_totalStuNoRefKey_"+techTalentPlan.getId()));
        }
        
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 导入培训计划成员
     * @param request
     * @param employeeSet
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        if (techTalentPlan.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }

        Set<String> existEmployeeIds = new HashSet<String>();
        List<MemberBasic> existMemberList = techTalentPlan.getCourseMemberAllList();
        for (MemberBasic memberBasic : existMemberList) {
            if (memberBasic.getEmployee() != null) {
                existEmployeeIds.add(memberBasic.getEmployee().getId());
            }
        }

        for (Employee employee : employeeSet) {
            if (existEmployeeIds.contains(employee.getId())) {
                continue;
            }
            TechTalentPlanMember techTalentPlanMember = new TechTalentPlanMember();
            techTalentPlanMember.setEmployee(employee);
            dao.save(techTalentPlanMember);
            existMemberList.add(techTalentPlanMember);
            techTalentPlanMember.setOwner(techTalentPlan);
            dao.update(techTalentPlan);
        }
        updateTalentTrainMember(dao.getSession(), techTalentPlan.getId());
        
        this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
    			"getTechPlanStatisData_totalStuNoRefKey_"+techTalentPlan.getId()));

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询培训计划成员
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
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        List<MemberBasic> memberList = techTalentPlan.getCourseMemberListEx().stream().filter(q -> name.isEmpty() || q.getName().contains(name)).collect(Collectors.toList());
        memberList = memberList.stream().filter(q -> q.getEmployee() == null || q.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());
        total = memberList.size();

        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            DataRow dataRow = dataTable.newRow();

            TechTalentPlanMember member = dao.findById(memberList.get(i).getId(), TechTalentPlanMember.class);
            dataRow.setValue("id", member.getId());
            dataRow.setValue("eid",member.getMemberIdInSystem());
            dataRow.setValue("ownerid", techTalentPlan.getId());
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
     * 删除培训计划成员
     * @param request
     * @return
     */
	@Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
	public JSONObject deleteMember(HttpServletRequest request) {

		try (Session oSession = dao.openSession()) {
			Transaction transaction = oSession.beginTransaction();

			TechTalentPlan techTalentPlan = dao.findById(oSession,request.getParameter("ownerid"), TechTalentPlan.class);
			if (techTalentPlan.getIsClose()) {
				return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
			}
			JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
			for (int i = 0; i < ids.size(); i++) {
				String id = ids.getString(i);
				TechTalentPlanMember member = dao.findById(oSession,id, TechTalentPlanMember.class);
				if (member == null) {
					member = dao.findByPrimaryParamater(oSession, "from TechTalentPlanMember where employee.id=?0", TechTalentPlanMember.class, id);
				}
				if(member == null) {
					continue;
				}
				JSONArray eids =new JSONArray();
				//判断是否有学员参与了学习
				List<Employee> employeeList = member.getEmployeeList();
				for(Employee emp : employeeList) {
					eids.add(emp.getId());
					String ename=emp.getCode()+":"+emp.getName();

					if(techTalentPlan.hasStudyRecords(emp)) {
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

				techTalentPlan.getCourseMemberAllList().remove(member);
				member.setOwner(null);
				dao.delete(oSession, member);

				JSONObject param =new JSONObject();
				param.put("tid", techTalentPlan.getId());
				param.put("eids", eids.toJSONString());
				delTalentTrainMember(oSession, param);  
			}

			try {
				transaction.commit();			
			} catch (Exception ep) {
				transaction.rollback();
				return OperResult.onlyCreateResult(OperResult.Failed, ""+LangHelper.getMessage("auto_681")+"");
			}
			
			this.redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
					"getTechPlanStatisData_totalStuNoRefKey_"+techTalentPlan.getId()));
			
        } catch (Exception e) {
            logger.error(e.toString());
            return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
		}

		return OperResult.CreateResult(OperResult.Success);
	}

    /**
     * 培训计划快捷栏信息(学员人数、任务数)
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getGeneral(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        resultObj.put("studentNumber", techTalentPlan.getEmpCount(dao));
        resultObj.put("taskNumber", techTalentPlan.getTaskList().size());

        return resultObj;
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

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        List<Employee> employeeList = techTalentPlan.getEmployeeMemberList(dao, true);
        total = employeeList.size();
        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            Employee employee = employeeList.get(i);
            if (employee != null) {
                DataRow dataRow = dataTable.newRow();
                dataRow.setValue("id", employee.getId());
                dataRow.setValue("name", employee.getName());
                dataRow.setValue("time", techTalentPlan.getMemberInTime(employee) != null ? techTalentPlan.getMemberInTime(employee).toString() : "");
                dataRow.setValue("process", techTalentPlan.getProcess(employee));
				dataRow.setValue("completeProcess", techTalentPlan.getCompleteProcess(dao, employee));

                dataTable.addRow(dataRow);
            }
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 任务统计概况
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getTaskStatistic(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        List<Employee> employeeList = techTalentPlan.getEmployeeMemberList(dao, true);
        List<TrainPlanTask> taskList = techTalentPlan.getTaskList();
        total = taskList.size();
        
        DecimalFormat df = new DecimalFormat("0.00");
		df.setDecimalSeparatorAlwaysShown(false);
        int index = 0;
        for (TrainPlanTask task : taskList) {
            if (index >= startIndex && index < startIndex + rows) {
                 DataRow dataRow = dataTable.newRow();
                 dataRow.setValue("id", task.getId());
                 dataRow.setValue("studyGroupId", task.getStudyGroup().getId());
                 dataRow.setValue("name", task.getName());
                 int completeNum = 0;
                 StudyGroup studyGroup = task.getStudyGroup();
                 for (Employee employee : employeeList) {
                     if (studyGroup.isComplete(dao, employee)) {
                        completeNum++;
                     }
                 }
                 //统计任务的完成率
                 dataRow.setValue("process", employeeList.size() != 0 ? df.format((double) completeNum / employeeList.size() * 100) : 0);
                 dataTable.addRow(dataRow);
            }
            index++;
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 更新报表
     * @param id
     */
    public void updateReport(String id) {
        updateReport(dao.getSession(), id);
    }

    public void updateReport(Session session, String id) {
        JSONObject param = new JSONObject();
        param.put("id", id);
        TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.UPDATREPORT, param);
    }

    /**
     * 批量添加培训计划任务
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addTrainPlanTask(HttpServletRequest request) throws Exception {
        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        
        if(techTalentPlan.hasStudyRecords()) {
            return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0258"));
        }

        String ids = request.getParameter("ids");
        JSONArray idAry = JSONArray.parseArray(ids);
        for (int i = 0; i < idAry.size(); i++) {
            String id = idAry.getString(i);
            StudyGroup studyGroup = dao.findById(id, StudyGroup.class);
            if (studyGroup == null) {
                throw new BizException("NoTargetObject", LangHelper.getMessage("z_0043"));
            }
            // 判断学习项目是否在有效期
//            if (!studyGroup.isWithinTimeFrame()) {
//                return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("x_0076") + ":" + studyGroup.getName());
//            }
            TrainPlanTask trainPlanTask = new TrainPlanTask();
            StudyGroup c_studyGroup = studyGroup.copy(dao.getSession(), dao, false);

            c_studyGroup.setState(TrainState.nopublish);
            c_studyGroup.setTrainPlanTask(trainPlanTask);
            c_studyGroup.setPart(true);
            dao.save(c_studyGroup);
            trainPlanTask.setStudyGroup(c_studyGroup);
            trainPlanTask.setOwner(techTalentPlan);
            dao.save(trainPlanTask);
            techTalentPlan.getTaskList().add(trainPlanTask);
//            dao.update(techTalentPlan);
        }
//        updateReport(request.getParameter("id"));

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询人才培训计划任务
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryTrainPlanTask(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        List<TrainPlanTask> taskList = techTalentPlan.getTaskList();
        if (taskList.size() > 0 && StringUtils.isNotBlank(request.getParameter("name"))) {
            taskList = taskList.stream().filter(x -> x.getName().contains(request.getParameter("name"))).collect(Collectors.toList());
        }
        total = taskList.size();
        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            TrainPlanTask task = taskList.get(i);
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", task.getId());
            dataRow.setValue("studyGroupId", task.getStudyGroup().getId());
            dataRow.setValue("name", task.getStudyGroup().getName());
            dataRow.setValue("typeid", task.getStudyGroup().getType().getId());
            dataRow.setValue("type", task.getStudyGroup().getType().getName());
            dataRow.setValue("createBy", task.getStudyGroup().getCreateBy().getName());
            dataRow.setValue("createTime", task.getStudyGroup().getCreateTime());
            dataRow.setValue("startTime", task.getStudyGroup().getStartTimeTamp());
            dataRow.setValue("endTime", task.getStudyGroup().getEndTimeTamp());
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 删除人才培训计划任务
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject deleteTrainPlanTask(HttpServletRequest request) {
        try {
            TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
            
            if(techTalentPlan.hasStudyRecords()) {
                return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0259"));
            }
            
            String ids = request.getParameter("ids");
            JSONArray idAry = JSONArray.parseArray(ids);
            for (int i = 0; i < idAry.size(); i++) {
                String id = idAry.getString(i);
                TrainPlanTask task = dao.findById(id, TrainPlanTask.class);
                task.setDeprecated(true);
                dao.update(task);
                techTalentPlan.getTaskList().remove(task);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return OperResult.CreateResult(OperResult.Failed, "" + LangHelper.getMessage("auto_1653") + ".");
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 人才培训计划统计
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getTalentTrainStatistic(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        resultObj.put("id", techTalentPlan.getId());
        resultObj.put("name", techTalentPlan.getName());
        resultObj.put("type", techTalentPlan.getType().getName());
        resultObj.put("startTime", techTalentPlan.getStartTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
        resultObj.put("endTime", techTalentPlan.getEndTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
        List<Employee> employeeList = techTalentPlan.getEmployeeMemberList(dao, true);
        resultObj.put("totalNum", employeeList.size());

        JSONArray taskArray = new JSONArray();
        String taskRecordIdStr = "";
        List<TrainPlanTask> taskList = techTalentPlan.getTaskList();
        if (taskList.size() > 0) {
            for (TrainPlanTask task : taskList) {
                StudyGroup studyGroup = task.getStudyGroup();
                JSONObject taskObj = new JSONObject();
                taskObj.put("id", studyGroup.getId());
                taskObj.put("name", studyGroup.getName());
                taskObj.put("type", studyGroup.getType().getName());
                taskObj.put("startTime", studyGroup.getStartTimeTamp() != null ? CommonHelper.formatData(studyGroup.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
                taskObj.put("endTime", studyGroup.getEndTimeTamp() != null ? CommonHelper.formatData(studyGroup.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
                if (studyGroup.getImgServerPath() != null) {
                    String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), studyGroup.getImgServerPath());
                    taskObj.put("imgUrl", str);    // 文件URL地址
                } else {
                    taskObj.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
                }
                int participateNum = studyGroup.getParticipantSet() != null ? studyGroup.getParticipantSet().size() : 0;
                int completeNum = studyGroup.getCompletedMemberList(dao).size();
                taskObj.put("participateNum", participateNum);
                taskObj.put("participateRate", employeeList.size() != 0 ? df.format((double) participateNum / employeeList.size() * 100) : 0);
                taskObj.put("completeNum", completeNum);
                taskObj.put("completeRate", employeeList.size() != 0 ? df.format((double) completeNum / employeeList.size() * 100) : 0);
                taskArray.add(taskObj);
                if (studyGroup.getStudyGroupsRoundListInOrder().size() > 0) {
                    for (StudyGroupsRound round : studyGroup.getStudyGroupsRoundListInOrder()) {
                        if (round == null) {
                            continue;
                        }
                        if (round.getStudyGRTasksInOrder().size() > 0) {
                            for (StudyGRTask studyGRTask : round.getStudyGRTasksInOrder()) {
                                if (studyGRTask == null) {
                                    continue;
                                }
                                if (taskRecordIdStr.isEmpty()) {
                                    taskRecordIdStr = "\'" + studyGRTask.getId() + "\'";
                                } else {
                                    taskRecordIdStr += ",\'" + studyGRTask.getId() + "\'";
                                }
                            }
                        }
                    }
                }
            }
        }
        resultObj.put("taskArray", taskArray);
//        List<SGRTaskRecord> taskRecordList = new ArrayList<>();
//        if (!taskRecordIdStr.isEmpty()) {
//            taskRecordList = dao.findByHQL("select distinct employee from SGRTaskRecord as E where E.studyGRTask in (" + taskRecordIdStr + ")", SGRTaskRecord.class);
//        }
        int pemployeeListNum = techTalentPlan.getParticipateMemberNum();
        resultObj.put("participateNum", pemployeeListNum);
        resultObj.put("participateRate", employeeList.size() != 0 ? df.format((double) pemployeeListNum / employeeList.size() * 100) : 0);
        int completeNum = techTalentPlan.getCompletedMemberList(dao).size();
        resultObj.put("completeNum", completeNum);
        resultObj.put("completeRate", employeeList.size() != 0 ? df.format((double) completeNum / employeeList.size() * 100) : 0);

        return resultObj;
    }

    /**
     * 人才库列表
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryTrainingTalents(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        Session session = dao.getSession();
        try {
            String requestTypeId = StringUtils.isNotBlank(request.getParameter("typeid")) ? request.getParameter("typeid") : CommTreeRoot_Enum.TalentTreeRoot.name();
            CommTree commTree = dao.findById(session, requestTypeId, CommTree.class);
            List<CommTree> children = new ArrayList<>();
            commTree.getAllChildrenList(children);
            String typeIds = "";
            for (CommTree child : children) {
                if (typeIds.isEmpty()) {
                    typeIds = "\'" + child.getId() + "\'";
                } else {
                    typeIds += ",\'" + child.getId() + "\'";
                }
            }
            String sqlStr = "from TechTalentPlanMember as E where E.owner.type.id in (" + typeIds + ") and (E.owner.isDeleted is null or E.owner.isDeleted = 0)";
            List<TechTalentPlanMember> memberList = dao.findByHQL(session, sqlStr, TechTalentPlanMember.class);

            String ename = StringUtils.isNotBlank(request.getParameter("ename")) ? request.getParameter("ename") : "";
            Map<Employee, Set<TechTalentPlan>> map = new HashMap<Employee, Set<TechTalentPlan>>();
            for(TechTalentPlanMember member : memberList) {
                List<Employee> employeeList = member.getEmployeeList();
                TechTalentPlan techTalentPlan = member.getOwner();
                for (Employee employee : employeeList) {
                    if (StringUtils.isNotBlank(ename) && !employee.getName().contains(ename)) {
                        continue;
                    }
                    // 是否获得人才库证书
                    if(!techTalentPlan.isAcquireCert(employee, session)) {
                        continue;
                    }
                    if (!map.containsKey(employee)) {
                        Set<TechTalentPlan> set = new HashSet<TechTalentPlan>();
                        set.add(techTalentPlan);
                        map.put(employee, set);
                    }
                    map.get(employee).add(techTalentPlan);
                }
            }

            List<DataRow> dataRowList = new ArrayList<>();
            for (Employee employee : map.keySet()) {
                DataRow dataRow = dataTable.newRow();
                dataRow.setValue("id", employee.getId());
                dataRow.setValue("code", employee.getCode());
                dataRow.setValue("name", employee.getName());
                String planNameStr = "";
                String typeNameStr = "";
                if (!map.get(employee).isEmpty()) {
                    Set<CommTree> typeSet = new HashSet<>();
                    for (TechTalentPlan techTalentPlan : map.get(employee)) {
                        if (planNameStr.isEmpty()) {
                            planNameStr += techTalentPlan.getName();
                        } else {
                            planNameStr += "," + techTalentPlan.getName();
                        }
                        typeSet.add(techTalentPlan.getType());
                    }
                    for (CommTree planType : typeSet) {
                        if (typeNameStr.isEmpty()) {
                            typeNameStr += planType.getName();
                        } else {
                            typeNameStr += "," + planType.getName();
                        }
                    }
                }
                dataRow.setValue("talentPlan", planNameStr);
                dataRow.setValue("talentType", typeNameStr);

                // 计算有效人才库证书
                dataRow.setValue("talentCertNums", employee.getValidTalentCertSet().size());
                // 计算有效技能证书
                dataRow.setValue("certNums", employee.getEmpValidCertSet().size() - employee.getValidTalentCertSet().size());
                // 计算有效勋章
                dataRow.setValue("medalNums", employee.getEmpValidMedalSet().size());
                dataRowList.add(dataRow);
            }
            // 排序
            Comparator<DataRow> comparator = null;
            if (StringUtils.isNotBlank(request.getParameter("sidx"))) {
                comparator = new Comparator<DataRow>() {
                    @Override
                    public int compare(DataRow o1, DataRow o2) {
                        // 编码
                        if (request.getParameter("sidx").toString().equals("code")) {
                            String t1 = o1.getValue("code") != null ? o1.getValue("code").toString() : "";
                            String t2 = o2.getValue("code") != null ? o2.getValue("code").toString() : "";
                            return t1.compareTo(t2);
                        }
                        // 名称
                        if (request.getParameter("sidx").toString().equals("name")) {
                            String t1 = o1.getValue("name") != null ? o1.getValue("name").toString() : "";
                            String t2 = o2.getValue("name") != null ? o2.getValue("name").toString() : "";
                            return t1.compareTo(t2);
                        }
                        // 类别
                        if (request.getParameter("sidx").toString().equals("talentType")) {
                            String t1 = o1.getValue("talentType") != null ? o1.getValue("talentType").toString() : "";
                            String t2 = o2.getValue("talentType") != null ? o2.getValue("talentType").toString() : "";
                            return t1.compareTo(t2);
                        }
                        // 培训计划
                        if (request.getParameter("sidx").toString().equals("talentPlan")) {
                            String t1 = o1.getValue("talentPlan") != null ? o1.getValue("talentPlan").toString() : "";
                            String t2 = o2.getValue("talentPlan") != null ? o2.getValue("talentPlan").toString() : "";
                            return t1.compareTo(t2);
                        }
                        // 证书数量
                        if (request.getParameter("sidx").toString().equals("certNums")) {
                            int t1 = o1.getValue("certNums") != null ? Integer.parseInt(o1.getValue("certNums").toString()) : 0;
                            int t2 = o2.getValue("certNums") != null ? Integer.parseInt(o2.getValue("certNums").toString()) : 0;
                            return t1 - t2;
                        }
                        // 勋章数量
                        if (request.getParameter("sidx").toString().equals("medalNums")) {
                            int t1 = o1.getValue("medalNums") != null ? Integer.parseInt(o1.getValue("medalNums").toString()) : 0;
                            int t2 = o2.getValue("medalNums") != null ? Integer.parseInt(o2.getValue("medalNums").toString()) : 0;
                            return t1 - t2;
                        }
                        return 0;
                    }
                };
            }
            if (comparator != null) {
                String sord = request.getParameter("sord");
                if (sord.equals("desc")) {
                    comparator = comparator.reversed();    // 降序
                }
                dataRowList.sort(comparator);    // 默认升序
            }

            // 分页
            total = dataRowList.size();
            for (int i = startIndex; i < startIndex + rows && i < total; i++) {
                dataTable.addRow(dataRowList.get(i));
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 人才库列表查看详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryTalentTrainingDetail(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

//        List<String> filterList = new ArrayList<>();
//        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
//            CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
//            List<CommTree> children = new ArrayList<>();
//            commTree.getAllChildrenList(children);
//
//            String str = "";
//            for (CommTree child : children) {
//                if (str.isEmpty()) {
//                    str = "\'" + child.getId() + "\'";
//                } else {
//                    str += ",\'" + child.getId() + "\'";
//                }
//            }
//            if (!str.isEmpty()) {
//                filterList.add("E.type.id in (" + str + ")");
//            }
//        }
        Employee employee = dao.findById(request.getParameter("employeeId"), Employee.class);

//        List<TechTalentPlan> techTalentPlanList = dao.findByHQL("from TechTalentPlan as E " + TableHelper.buildfilter(filterList, true), TechTalentPlan.class);
//        techTalentPlanList = techTalentPlanList.stream().filter(x -> x.getEmployeeMemberListex().contains(employee) && x.isComplete(dao, employee)).collect(Collectors.toList());
//        total = techTalentPlanList.size();

        List<TechTalentPlan> techTalentPlanList =new ArrayList<TechTalentPlan>();
     	JSONObject params= new JSONObject();
    	params.put("name", request.getParameter("name"));
    	params.put("code", request.getParameter("code"));
    	params.put("talentTreeId", request.getParameter("typeid"));
    	total = getEmployeeFinshedTalentPlanInner(techTalentPlanList,employee,params);
    	
    	Set<CommTree> treeSet =employee.getTalentTreeSet();
        
        int index = 0;
        for (TechTalentPlan techTalentPlan : techTalentPlanList) {
            if (index >= startIndex && index < startIndex + rows) {
                DataRow dataRow = dataTable.newRow();
                dataRow.setValue("id", techTalentPlan.getId());
                dataRow.setValue("name", techTalentPlan.getName());
                
                dataRow.setValue("hasCert", treeSet.contains(techTalentPlan.getType()) ? LangHelper.getMessage("auto_676"): LangHelper.getMessage("auto_677"));
                dataRow.setValue("isComplete", LangHelper.getMessage("4000_38"));
                dataRow.setValue("talentCert", techTalentPlan.getType().getName());
                Set<TrainBasic> taBasics= techTalentPlan.getAllTrainBasic();
                Set<String> taSet =new HashSet<String>();
                for(TrainBasic tab : taBasics) {
                    taSet.add(tab.getId());
                }
                                
                // 人员获得的技能证书集合
                Set<EmployeeTrainingCert> employeeTrainingCertSet = employee.getEmpValidCertSet();
                Set<TrainingCert> trainingCertSet =techTalentPlan.getAllValidCertExit(false);
                int acquiredTrainingCertNum = 0;
                for (EmployeeTrainingCert employeeTrainingCert : employeeTrainingCertSet) {
                    if (employeeTrainingCert.getTrainingCert() != null && trainingCertSet.contains(employeeTrainingCert.getTrainingCert())) {
                        acquiredTrainingCertNum++;
                    }
                }
                dataRow.setValue("acquiredTrainingCertNum", acquiredTrainingCertNum);
                // 培训计划下的技能证书集合
                dataRow.setValue("trainingCertNum", techTalentPlan.getAllValidCert().size());

                // 人员获得的勋章集合
                Set<EmployeeTrainingMedal> employeeTrainingMedalSet = employee.getEmpValidMedalSet();
                int acquiredMedalNum = 0;
                for (EmployeeTrainingMedal employeeTrainingMedal : employeeTrainingMedalSet) {
                    if (taSet.contains(employeeTrainingMedal.getBasicId())) {
                        acquiredMedalNum++;
                    }
                }
                dataRow.setValue("acquiredTrainingMedalNum", acquiredMedalNum);
                // 培训计划下的勋章集合
                Integer trainingMedalSetNum = techTalentPlan.getAllValidMedalNumer();
                dataRow.setValue("trainingMedalNum", trainingMedalSetNum);
                dataTable.addRow(dataRow);
            }
            index++;
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 岗位能力认定
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryUserTalentInfo(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        resultObj.put("id", techTalentPlan.getId());
        resultObj.put("name", techTalentPlan.getName());
        resultObj.put("type", techTalentPlan.getType().getName());
        resultObj.put("startTime", techTalentPlan.getStartTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
        resultObj.put("endTime", techTalentPlan.getEndTimeTamp() != null ? CommonHelper.formatData(techTalentPlan.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
        resultObj.put("createBy", techTalentPlan.getCreateBy().getName());
        resultObj.put("createTime", techTalentPlan.getCreateTime());
        if (techTalentPlan.getImgServerPath() != null) {
            String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), techTalentPlan.getImgServerPath());
            resultObj.put("imgUrl", str);    // 文件URL地址
        } else {
            resultObj.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
        }
        Set<String> emStrings = employee.getEmpValidMedalTargetSet();
            
        JSONArray studyGroupArray = new JSONArray();
        for (TrainPlanTask trainPlanTask : techTalentPlan.getTaskList()) {
            JSONObject studyGroupObj = new JSONObject();
            StudyGroup studyGroup = trainPlanTask.getStudyGroup();
            studyGroupObj.put("id", studyGroup.getId());
            studyGroupObj.put("name", studyGroup.getName());
            studyGroupObj.put("code", studyGroup.getCode());
            studyGroupObj.put("type", studyGroup.getType().getName());
            JSONArray roundArray = new JSONArray();
            if (studyGroup.getStudyGroupsRoundListInOrder().size() > 0) {
                for (StudyGroupsRound round : studyGroup.getStudyGroupsRoundListInOrder()) {
                    JSONObject roundObj = new JSONObject();
                    roundObj.put("id", round.getId());
                    roundObj.put("name", round.getName());
                    JSONArray taskArray = new JSONArray();
                    if (round.getStudyGRTasksInOrder().size() > 0) {
                        for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                            JSONObject taskObj = new JSONObject();
                            taskObj.put("id", task.getId());
                            taskObj.put("name", task.getName());
                            taskObj.put("type", task.getTypeText());
                            taskObj.put("process", task.getProcess(employee));
                            taskObj.put("has", task.getTrainBasicId() != null && emStrings.contains(task.getTrainBasicId()));
                            taskArray.add(taskObj);
                        }
                    }
                    roundObj.put("taskArray", taskArray);
                    roundArray.add(roundObj);
                }
            }
            studyGroupObj.put("roundArray", roundArray);
            studyGroupArray.add(studyGroupObj);
        }
        resultObj.put("studyGroupArray", studyGroupArray);

        return resultObj;
    }

    /**
     * 人员进度详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getStudentProcess(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        TechTalentPlan techTalentPlan = dao.findById(request.getParameter("id"), TechTalentPlan.class);
        List<TrainPlanTask> taskList = dao.findByHQL(dao.getSession(),"from TrainPlanTask where owner.id=?0", TrainPlanTask.class,techTalentPlan.getId());
        TechTalentPlanMember member = dao.findById(request.getParameter("memberId"), TechTalentPlanMember.class);
        List<Employee> employeeList = new ArrayList<Employee>();
        if(member == null) {
        	Employee emp = dao.findById(request.getParameter("memberId"), Employee.class);
        	employeeList.add(emp);
        }else {
           employeeList = member.getEmployeeList();
        }
        total = employeeList.size() * taskList.size();
        if (total == 0) {
            return TableHelper.createJsonFromTable(request, dataTable, total);
        }
        int index = 0;
        for (Employee employee : employeeList) {
            for (TrainPlanTask trainPlanTask :taskList) {
                if (index >= startIndex && index < startIndex + rows) {
                    DataRow dataRow = dataTable.newRow();
                    StudyGroup studyGroup = trainPlanTask.getStudyGroup();
                    dataRow.setValue("id", studyGroup.getId());
                    dataRow.setValue("name", employee.getName());
                    dataRow.setValue("taskName", studyGroup.getName());
                    dataRow.setValue("type", studyGroup.getType().getName());
                    dataRow.setValue("startTime", studyGroup.getStartTimeTamp() != null ? CommonHelper.formatData(studyGroup.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
                    dataRow.setValue("endTime", studyGroup.getEndTimeTamp() != null ? CommonHelper.formatData(studyGroup.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
                    dataRow.setValue("createBy", studyGroup.getCreateBy().getName());
                    dataRow.setValue("createTime", studyGroup.getCreateTime());
                    dataRow.setValue("process", studyGroup.getCompleteProcess(dao,employee));
                    dataTable.addRow(dataRow);
                }
                index++;
            }
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 删除培训计划
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject deleteTrainPlan(HttpServletRequest request) {
    	String ids = request.getParameter("ids");
    	JSONArray idAry = JSONArray.parseArray(ids);
    	for (int i = 0; i < idAry.size(); i++) {
    		String id = idAry.getString(i);
    		TechTalentPlan techTalentPlan = dao.findById(id, TechTalentPlan.class);
    	 
    		if(techTalentPlan.hasStudyRecords()) {
    			return OperResult.CreateResult(OperResult.Failed,LangHelper.getMessage("x_0260"));
    		}
    		techTalentPlan.setIsDeleted(true);
    	}
        // 操作日志
        this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0074");

    	return OperResult.CreateResult(OperResult.Success);

    }

    public JSONObject queryOvercomeTalentTraining(HttpServletRequest request) {
    	DataTable dataTable = TableHelper.CreateTable(request);
    	int startIndex = TableHelper.parseStartIndex(request);
    	int nRows = TableHelper.parseRows(request);

    	List<TechTalentPlan> allTechTalentPlanList =new ArrayList<TechTalentPlan>();
    	Employee emp =dao.findById(GlobalInfo.getUserInfo(), Employee.class);
    	JSONObject params= new JSONObject();
    	params.put("name", request.getParameter("name"));
    	params.put("code", request.getParameter("code"));
    	int total = getEmployeeFinshedTalentPlanInner(allTechTalentPlanList,emp,params);
    	Set<CommTree> treeSet =emp.getTalentTreeSet();

    	for (int j = startIndex; j < allTechTalentPlanList.size()&& j < startIndex+nRows; j++) {
    		TechTalentPlan plan= allTechTalentPlanList.get(j);
    		DataRow planObj = dataTable.newRow();
    		planObj.setValue("id", plan.getId());
    		planObj.setValue("name", plan.getName());
    		planObj.setValue("code", plan.getCode());
    		planObj.setValue("type", plan.getType().getName());
    		planObj.setValue("typeid", plan.getType().getId());
    		planObj.setValue("hasCert", treeSet.contains(plan.getType()) ? LangHelper.getMessage("auto_676"): LangHelper.getMessage("auto_677"));//是否获取到证书
    		planObj.setValue("startTime", plan.getStartTimeTamp() != null ? CommonHelper.formatData(plan.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
    		planObj.setValue("endTime", plan.getEndTimeTamp() != null ? CommonHelper.formatData(plan.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
    		planObj.setValue("creator", plan.getCreateBy().getName());
    		planObj.setValue("createtime", plan.getCreateTime() != null ? CommonHelper.formatData(plan.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");

    		dataTable.addRow(planObj);
    	}
    	return TableHelper.createJsonFromTable(request, dataTable, total);

    }
    
    /**获取人员已经完成的人才规划集合
     * @param allTechTalentPlanList:接收返回值集合
     * @param employee:目标人员
     * @param params:过滤人才规划的参数{name:"人才规划名称",code:"人才规划编码",talentTreeId::人才库id"}
     * @param params: 人员获取的
     * @return
     */
    public Integer getEmployeeFinshedTalentPlanInner(List<TechTalentPlan> allTechTalentPlanList,Employee employee ,JSONObject params ){

    	String depId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
    	String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";


    	//查询该人员所在的全部人才培训规划
    	String hql = "from TechTalentPlanMember as Q where (Q.employee.id =?0 or Q.department.id=?1 or Q.quarters.id=?2) ";
    	String str = "";
    	String talentTreeId = params != null ? params.getString("talentTreeId"):"";
    	if (StringUtils.isNotBlank(talentTreeId)) {
    		CommTree commTree = dao.findById(talentTreeId, CommTree.class);
    		List<CommTree> children = new ArrayList<>();
    		commTree.getAllChildrenList(children);


    		for (CommTree child : children) {
    			if (str.isEmpty()) {
    				str = "\'" + child.getId() + "\'";
    			} else {
    				str += ",\'" + child.getId() + "\'";
    			}
    		}
    		if (!str.isEmpty()) {
    			hql += " and Q.owner.type.id in ("+str+")";
    		}
    	}

    	List<TechTalentPlanMember> memberList = dao.findByHQL(dao.getSession(), hql, TechTalentPlanMember.class, employee.getId(), depId, quartersId);

    	Set<TechTalentPlan> planSet = new HashSet<TechTalentPlan>();
    	//过滤找到该人员已经完成的人才规划
    	for(TechTalentPlanMember member : memberList) {
    		TechTalentPlan techTalentPlan = member.getOwner();
    		//是否完成
    		if(techTalentPlan.isComplete(dao , employee)) {
    			planSet.add(techTalentPlan);
    		}
    	}
    	//考虑人员可能在被删除之前已经获得了人才证书，这里也要获得到人员已经获得人才技能证书和人才证书对应的人才规划
    	Set<EmployeeTrainingCert>  employeeTrainingCerts = employee.getValidTalentCertSet(); 
    	employeeTrainingCerts = employeeTrainingCerts != null ? employeeTrainingCerts : new HashSet<EmployeeTrainingCert>();
    	String planIdsStr = ""; 
     	for(EmployeeTrainingCert cert : employeeTrainingCerts) {
    		String pid =cert.getBasicId();
    		if(StringUtils.isNotBlank(pid)) {
    			if (planIdsStr.isEmpty()) {
    				planIdsStr = "\'" + pid + "\'";
    			} else {
    				planIdsStr += ",\'" + pid + "\'";
    			}

    		}
    	}

    	if(!planIdsStr.isEmpty()) {
    		List<String> oFilterList = new ArrayList<String>();
    		oFilterList.add("E.id in (" + planIdsStr + ")");
    		List<TechTalentPlan> techTalentPlanList = dao.findByHQL("from TechTalentPlan as E " + TableHelper.buildfilter(oFilterList, true), TechTalentPlan.class);
    		for(TechTalentPlan plan : techTalentPlanList) {
    			planSet.add(plan);
    		}       	
    	}

    	String name = params != null ? params.getString("name"):"";
    	String code = params != null ? params.getString("code"):"";

    	List<TechTalentPlan> aList = planSet != null ?  planSet.stream().filter(u->
    	(StringUtils.isBlank(name) || u.getName().contains(name))&&(StringUtils.isBlank(code) || u.getCode().contains(code))
    			).collect(Collectors.toList()) : new ArrayList<TechTalentPlan>();
    	
    	for(TechTalentPlan  plan :aList) {
    		allTechTalentPlanList.add(plan);
    	}
    	
    	int total=allTechTalentPlanList.size();

    	Comparator<TechTalentPlan> qComparator = new Comparator<TechTalentPlan>() {
    		@Override
    		public int compare(TechTalentPlan o1, TechTalentPlan o2) {
    			return o1.getCreateTime().compareTo(o2.getCreateTime());
    		}
    	};
    	allTechTalentPlanList.sort(qComparator.reversed());//按照创建时间顺序降序排列
    	return total;

    }

    /**
     * 查看人员证书或勋章详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getCertOrMedalDetail(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);

        String type = request.getParameter("type");
        boolean forDetail = StringUtils.isNotBlank(request.getParameter("id")) ? true : false;
        TechTalentPlan techTalentPlan = StringUtils.isNotBlank(request.getParameter("id")) ? dao.findById(request.getParameter("id"), TechTalentPlan.class) : null;
        Employee employee = dao.findById(request.getParameter("employeeId"), Employee.class);
        List<DataRow> dataRowList = new ArrayList<DataRow>();
        if (type.equals("talentCert")|| type.equals("allCert")) {    // 人才库证书
            Set<EmployeeTrainingCert> certSet = employee.getValidTalentCertSet();
            for (EmployeeTrainingCert employeeTrainingCert : certSet) {
                DataRow dataRow = dataTable.newRow();
                TrainingCert cert = employeeTrainingCert.getTrainingCert();
                dataRow.setValue("id", cert.getId());
                dataRow.setValue("code",cert.getCode());
                dataRow.setValue("name",cert.getName());
                dataRow.setValue("typeName", LangHelper.getMessage("x_0081"));
                dataRow.setValue("acquireTime", employeeTrainingCert.getAcquireTime() != null ? sdf.format(employeeTrainingCert.getAcquireTime()) : "");
                // 人才库下的培训计划               
                List<TechTalentPlan> techTalentPlanList =new ArrayList<TechTalentPlan>();
             	JSONObject params= new JSONObject();
             	params.put("talentTreeId", cert.getTalentType().getId());
            	getEmployeeFinshedTalentPlanInner(techTalentPlanList,employee,params);
                
                JSONArray planArry = new JSONArray();
                for (TechTalentPlan talentPlan : techTalentPlanList) {
                	JSONObject obj = new JSONObject();
                	obj.put("id", talentPlan.getId());
                	obj.put("talentPool", talentPlan != null ? talentPlan.getCode() + ":" + talentPlan.getName() : "");
                	planArry.add(obj);
                }  
                dataRow.setValue("details", planArry.toJSONString());
                dataRowList.add(dataRow); 
            }
            
            if(type.equals("allCert")) {
            	List<DataRow> sourceRowList = new ArrayList<DataRow>();
            	getEmployeeAllSkillCert(dao , employee ,sourceRowList);
            	for (DataRow row : sourceRowList) {
            		DataRow drow = dataTable.newRow();
            		drow.copyFrom(row);
            		drow.setValue("details", row.getValue("sgArry"));           		
            		dataRowList.add(drow);
            	} 
            }
        } else if (type.equals("trainingCert")) {    // 技能证书
           
            if (forDetail) {    // 详情里的技能证书
            	 Set<EmployeeTrainingCert> certSet = employee.getEmpValidCertSet();
                 certSet.removeAll(employee.getValidTalentCertSet());
                Map<String,String> certIds = new HashMap<String,String>();
                for (EmployeeTrainingCert employeeTrainingCert : certSet) {
                	String time = employeeTrainingCert.getAcquireTime() != null ? sdf.format(employeeTrainingCert.getAcquireTime()) : "";
                    certIds.put(employeeTrainingCert.getTrainingCert().getId(),time);
                }
                //遍历所有的学习项目
                for (TrainPlanTask trainPlanTask : techTalentPlan.getTaskList()) {
                    if (trainPlanTask.getStudyGroup().getNeedCert() && trainPlanTask.getStudyGroup().getFirstCertSet() != null) {
                        DataRow dataRow = dataTable.newRow();
                        TrainingCert trainingCert = trainPlanTask.getStudyGroup().getFirstCertSet();
                        if(!trainingCert.valid()) {
                        	continue;
                        }
                        dataRow.setValue("id", trainingCert.getId());
                        dataRow.setValue("code", trainingCert.getCode() != null ? trainingCert.getCode() : "");
                        dataRow.setValue("name", trainingCert.getName() != null ? trainingCert.getName() : "");
                        dataRow.setValue("typeName", LangHelper.getMessage("x_0082"));
                        dataRow.setValue("studyGroup", (trainPlanTask.getStudyGroup().getCode() != null ? trainPlanTask.getStudyGroup().getCode() : "") + ":" + trainPlanTask.getStudyGroup().getName());
                        dataRow.setValue("acquireTime", "");                        
                        if (certIds.containsKey(trainingCert.getId())) {
                            dataRow.setValue("isComplete", LangHelper.getMessage("x_0083"));
                            dataRow.setValue("acquireTime",certIds.get(trainingCert.getId()) );
                        } else {
                            dataRow.setValue("isComplete", LangHelper.getMessage("x_0084"));
                        }
                        dataRowList.add(dataRow);
                    }
                }
            } else {
            	
            	List<DataRow> sourceRowList = new ArrayList<DataRow>();
            	getEmployeeAllSkillCert(dao , employee ,sourceRowList);
            	for (DataRow row : sourceRowList) {
            		DataRow dataRow = dataTable.newRow();
            		dataRow.copyFrom(row);
            		dataRowList.add(dataRow);
            	}  	
            }
        } else if (type.equals("medal")) {    // 勋章
            Set<EmployeeTrainingMedal> medalSet = employee.getEmpValidMedalSet();
            if (forDetail) {    // 详情里的勋章
                Set<String> trainBasicIds = new HashSet<>();
                for (EmployeeTrainingMedal medal : medalSet) {
                    trainBasicIds.add(medal.getBasicId());
                }
                for (TrainBasic trainBasic : techTalentPlan.getAllTrainBasic()) {
                    DataRow dataRow = dataTable.newRow();
                    dataRow.setValue("id", trainBasic.getId());
                    dataRow.setValue("code", trainBasic.getCode() != null ? trainBasic.getCode() : "");
                    dataRow.setValue("name", trainBasic.getName() != null ? trainBasic.getName() : "");
                    if (trainBasic instanceof Course) {
                        dataRow.setValue("typeName", LangHelper.getMessage("c_0005"));
                    } else if (trainBasic instanceof Examination) {
                        dataRow.setValue("typeName", LangHelper.getMessage("c_0007"));
                    } else if (trainBasic instanceof Questionnaire) {
                        dataRow.setValue("typeName", LangHelper.getMessage("4000_00"));
                    } else if (trainBasic.getStudyGRTask() != null) {
                        dataRow.setValue("typeName", trainBasic.getStudyGRTask().getTypeText());
                    }
                    dataRow.setValue("trainBasic", (trainBasic.getCode() != null ? trainBasic.getCode() : "") + ":" + trainBasic.getName());
                    dataRow.setValue("acquireTime", "");
                    if (trainBasicIds.contains(trainBasic.getId())) {
                        dataRow.setValue("isComplete", LangHelper.getMessage("x_0083"));
                        for (EmployeeTrainingMedal employeeTrainingMedal : medalSet) {
                            if (employeeTrainingMedal.getBasicId().equals(trainBasic.getId())) {
                                dataRow.setValue("acquireTime", employeeTrainingMedal.getAcquireTime() != null ? sdf.format(employeeTrainingMedal.getAcquireTime()) : "");
                                break;
                            }
                        }
                    } else {
                        dataRow.setValue("isComplete", LangHelper.getMessage("x_0084"));
                    }
                    dataRowList.add(dataRow);
                }
            } else {
                for (EmployeeTrainingMedal employeeTrainingMedal : medalSet) {
                    DataRow dataRow = dataTable.newRow();
                    TrainingMedal medal = employeeTrainingMedal.getTrainingMedal();
                    dataRow.setValue("id", medal.getId());
                    dataRow.setValue("code", medal.getCode() != null ? medal.getCode() : "");
                    dataRow.setValue("name", medal.getName() != null ? medal.getName() : "");
                    TrainBasic trainBasic = dao.findById(employeeTrainingMedal.getBasicId(), TrainBasic.class);
                    if (trainBasic instanceof Course) {
                        dataRow.setValue("typeName", LangHelper.getMessage("c_0005"));
                    } else if (trainBasic instanceof Examination) {
                        dataRow.setValue("typeName", LangHelper.getMessage("c_0007"));
                    } else if (trainBasic instanceof Questionnaire) {
                        dataRow.setValue("typeName", LangHelper.getMessage("4000_00"));
                    } else if (trainBasic.getStudyGRTask() != null) {
                        dataRow.setValue("typeName", trainBasic.getStudyGRTask().getTypeText());
                    }
                    dataRow.setValue("trainBasic", (trainBasic.getCode() != null ? trainBasic.getCode() : "") + ":" + trainBasic.getName());
                    dataRow.setValue("acquireTime", employeeTrainingMedal.getAcquireTime() != null ? sdf.format(employeeTrainingMedal.getAcquireTime()) : "");
                    dataRowList.add(dataRow);
                }
            }
        }
        // 排序
        Comparator<DataRow> comparator = null;
        if (StringUtils.isNotBlank(request.getParameter("sidx"))) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow t1, DataRow t2) {
                    // 名称
                    if (request.getParameter("sidx").toString().equals("name")) {
                        String s1 = t1.getValue("name") != null ? t1.getValue("name").toString() : "";
                        String s2 = t2.getValue("name") != null ? t2.getValue("name").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 类型名称
                    if (request.getParameter("sidx").toString().equals("typeName")) {
                        String s1 = t1.getValue("typeName") != null ? t1.getValue("typeName").toString() : "";
                        String s2 = t2.getValue("typeName") != null ? t2.getValue("typeName").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 人才计划
                    if (request.getParameter("sidx").toString().equals("talentPool")) {
                        String s1 = t1.getValue("talentPool") != null ? t1.getValue("talentPool").toString() : "";
                        String s2 = t2.getValue("talentPool") != null ? t2.getValue("talentPool").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 学习项目
                    if (request.getParameter("sidx").toString().equals("studyGroup")) {
                        String s1 = t1.getValue("studyGroup") != null ? t1.getValue("studyGroup").toString() : "";
                        String s2 = t2.getValue("studyGroup") != null ? t2.getValue("studyGroup").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 培训内容
                    if (request.getParameter("sidx").toString().equals("trainBasic")) {
                        String s1 = t1.getValue("trainBasic") != null ? t1.getValue("trainBasic").toString() : "";
                        String s2 = t2.getValue("trainBasic") != null ? t2.getValue("trainBasic").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 是否获得
                    if (request.getParameter("sidx").toString().equals("isComplete")) {
                        String s1 = t1.getValue("isComplete") != null ? t1.getValue("isComplete").toString() : "";
                        String s2 = t2.getValue("isComplete") != null ? t2.getValue("isComplete").toString() : "";
                        return s1.compareTo(s2);
                    }
                    // 获得时间
                    if (request.getParameter("sidx").toString().equals("acquireTime")) {
                        String s1 = t1.getValue("acquireTime") != null ? t1.getValue("acquireTime").toString() : "";
                        String s2 = t2.getValue("acquireTime") != null ? t2.getValue("acquireTime").toString() : "";
                        return s1.compareTo(s2);
                    }
                    return 0;
                }
            };
        }
        if (comparator != null) {
            String sord = request.getParameter("sord");
            if (sord.equals("desc")) {
                comparator = comparator.reversed();    // 降序
            }
            dataRowList.sort(comparator);    // 默认升序
        }

        // 分页
        int total = dataRowList.size();
        int index = 0;
        for (DataRow dataRow : dataRowList) {
            if (index >= startIndex && index < startIndex + rows) {
                dataTable.addRow(dataRow);
            }
            index++;
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }
    
	//已获取的全部技能证书
    public void getEmployeeAllSkillCert( BaseDaoNoGenericsImp dao, Employee employee , List<DataRow> dataRowList){

    	Set<EmployeeTrainingCert> certSet = employee.getEmpValidCertSet();
    	certSet.removeAll(employee.getValidTalentCertSet());

    	//查询流程状态为空，并且绑定有证书、配置有环节的学习项目
    	List<StudyGroupWorkFlowInstance> studyWFList = dao.findByHQL("select distinct S from StudyGroupWorkFlowInstance as S where S.oEmployee.id = '"+employee.getId()+"'  and  S.owner.needCert = 1  and  S.owner is not null and  S.curNode is null and SIZE( S.owner.studyGroupsRoundList ) >0 order by S.owner.code asc", StudyGroupWorkFlowInstance.class);

    	Map<TrainingCert,Set<StudyGroup>> skillCertMap = new HashMap<TrainingCert,Set<StudyGroup>>();

    	for(StudyGroupWorkFlowInstance wk : studyWFList ) {

    		Set<TrainingCert> sgCertSet = wk.getOwner().getAllValidCert();

    		for(TrainingCert cert :  sgCertSet ) {

    			if(!skillCertMap.containsKey(cert)) {
    				skillCertMap.put(cert, new HashSet<StudyGroup>());
    			}
    			skillCertMap.get(cert).add( wk.getOwner());
    		}	
    	}

    	//培训计划下的学习项目
    	for (EmployeeTrainingCert employeeTrainingCert : certSet) {
    		DataRow dataRow = new DataRow();
    		TrainingCert cert = employeeTrainingCert.getTrainingCert();    		
    		dataRow.setValue("id", cert.getId());
    		dataRow.setValue("code",cert.getCode());
    		dataRow.setValue("name",cert.getName());
    		dataRow.setValue("typeName", LangHelper.getMessage("x_0082"));
    		// 多个学习项目，同一个证书多条数据
    		//            StudyGroup studyGroup = dao.findById(employeeTrainingCert.getBasicId(), StudyGroup.class);
    		//            dataRow.setValue("studyGroup", studyGroup != null ? (studyGroup.getCode() != null ? studyGroup.getCode() : "") + ":" + studyGroup.getName() : "");

    		JSONArray sgArry = new JSONArray();
    		Set<StudyGroup> sgGroupSet = skillCertMap.get(cert);
    		if(sgGroupSet == null ||sgGroupSet.size() == 0) {
    			continue;
    		}
    		for (StudyGroup sg : sgGroupSet) {
    			JSONObject obj = new JSONObject();
    			obj.put("id", sg.getId());
    			obj.put("title", sg.getCode()+":"+sg.getName());
    			if(sg.getTrainPlanTask() != null && sg.getTrainPlanTask().getOwner() != null) {
    				TechTalentPlan plan = sg.getTrainPlanTask().getOwner();
    				obj.put("parent", plan.getCode()+":"+plan.getName());
    			}
    			sgArry.add(obj);
    		}  
    		dataRow.setValue("sgArry", sgArry.toJSONString());

    		dataRow.setValue("acquireTime", employeeTrainingCert.getAcquireTime() != null ? sdf.format(employeeTrainingCert.getAcquireTime()) : "");
    		dataRowList.add(dataRow);
    	}

    }

}
