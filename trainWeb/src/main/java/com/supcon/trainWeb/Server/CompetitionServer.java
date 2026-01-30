package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.Mediator.IMediator;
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
import com.supcon.commonResource.util.RedisListUtil;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeEntity.TrainingCert;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Dao.ExaminationPaperDao;
import com.supcon.trainWeb.Dao.ExaminationReportDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.ApplyAddCompetitionTable;
import com.supcon.trainWeb.Entity.CompMember;
import com.supcon.trainWeb.Entity.CompProcess;
import com.supcon.trainWeb.Entity.CompProcessMemberAnswer;
import com.supcon.trainWeb.Entity.ExamEmployeeRunState;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.ExaminationReport;
import com.supcon.trainWeb.Entity.MemberBasic;
import com.supcon.trainWeb.Entity.Question;
import com.supcon.trainWeb.Entity.QuestionnaireMemAsetsObj;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.SGRTaskRecord;
import com.supcon.trainWeb.Entity.SGRoundRecord;
import com.supcon.trainWeb.Entity.StudyGRTask;
import com.supcon.trainWeb.Entity.StudyGroupWorkFlowInstance;
import com.supcon.trainWeb.Entity.StudyGroupsRound;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.TrainWebReportJobTask;
import com.supcon.trainWeb.Entity.WebReportEvent;
import com.supcon.trainWeb.Entity.enumClass.AnswerState_enum;
import com.supcon.trainWeb.Entity.enumClass.Task_Enum;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CompetitionServer {

    private final Logger logger = LoggerFactory.getLogger(CompetitionServer.class);

    private static DecimalFormat df = new DecimalFormat("0.00");

    private static BigDecimal zero = BigDecimal.ZERO;

    private static BigDecimal hundred = BigDecimal.valueOf(100);

    @Autowired
    private BaseDaoNoGenericsImp dao;
    @Autowired
    private TrainWebServer trainWebServer;
    @Autowired
    private IMediator iMediator;
    @Autowired
    private RedisStringUtil redisStringUtil;
    @Autowired
    private RedisListUtil redisListUtil;
    @Autowired
    private ExaminationReportDao examinationReportDao;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private ExaminationPaperDao examinationPaperDao;

    /**
     * 创建或编辑竞赛
     * @param request
     * @param fromFile
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addOrEditCompetition(HttpServletRequest request, MultipartFile fromFile) {
        CompProcess compProcess = null;
        JSONObject oldCompProcess = new JSONObject();
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        if (StringUtils.isNotBlank(request.getParameter("id"))) {
            compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
            oldCompProcess = compProcess.getJSONData();
            dao.update(compProcess);
        } else {
            compProcess = new CompProcess();
            compProcess.setId(UUID.randomUUID().toString());
            compProcess.setCode(GlobleCodeMsg.getInstance().getMaxCompetitionStr(dao, dao.getSession()));
            compProcess.setCreateBy(employee);
            compProcess.setCreateTime(new Date());
            compProcess.getAdminSet().add(employee);
            dao.save(compProcess);
        }
        compProcess.setName(request.getParameter("name"));
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            CommTree commTree = dao.findById(request.getParameter("typeid"), CommTree.class);
            compProcess.setType(commTree);
        }
        if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
            try {
                compProcess.setStartTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            compProcess.setStartTimeTamp(null);
        }
        if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
            try {
                compProcess.setEndTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            compProcess.setEndTimeTamp(null);
        }
        compProcess.setWfid(request.getParameter("wfid"));
        if (StringUtils.isNotBlank(request.getParameter("isOpen"))) {
            String isOpen = request.getParameter("isOpen");
            if (isOpen.equals("1")) {
                compProcess.setIsOpen(true);
            } else if (isOpen.equals("0")){
                compProcess.setIsOpen(false);
            } else {
                compProcess.setIsOpen(Boolean.parseBoolean(isOpen));
            }
            if(compProcess.getIsOpen() && StringUtils.isBlank(compProcess.getWfid())) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1919"));
            }
        }
        compProcess.setIntruction(request.getParameter("intruction"));
        if (StringUtils.isNotBlank(request.getParameter("visible"))) {
            if (request.getParameter("visible").equals("0") || request.getParameter("visible").equals("1")) {
                if (request.getParameter("visible").equals("0")) {
                    compProcess.setVisible(false);
                } else if (request.getParameter("visible").equals("1")) {
                    compProcess.setVisible(true);
                }
            } else {
                compProcess.setVisible(Boolean.parseBoolean(request.getParameter("visible")));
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
            try {
                DistributionBaseMgr.upload(fromFile, filePath);    // 写入到文件
            } catch (IOException e) {
                e.printStackTrace();
            }
            // 删除源文件
            if (StringUtils.isNotBlank(compProcess.getImgServerPath())) {
                DistributionBaseMgr.deleteFile(compProcess.getImgServerPath());
            }
            compProcess.setImgServerPath(filePath);
        }
        try {
            // 操作日志
            JSONArray logParams = new JSONArray();
            String logDesc = "";
            if (StringUtils.isNotBlank(request.getParameter("id"))) {
                logDesc = "x_0759";
                // 只显示被修改过的属性
                if (!oldCompProcess.get("code").equals(compProcess.getCode())) {
                    logParams.add("4000_43" + ":" + oldCompProcess.get("code") + "-->" + compProcess.getCode());
                }
                if (!oldCompProcess.get("name").equals(compProcess.getName())) {
                    logParams.add("y_0165" + ":" + oldCompProcess.get("name") + "-->" + compProcess.getName());
                }
                if (!oldCompProcess.get("typeid").equals(compProcess.getType().getId())) {
                    logParams.add("x_0760" + ":" + oldCompProcess.get("type") + "-->" + compProcess.getType().getName());
                }
            } else {
                logDesc = "x_0150";
                logParams.add("4000_43" + ":" + compProcess.getCode());
                logParams.add("y_0165" + ":" + compProcess.getName());
                logParams.add("x_0760" + ":" + compProcess.getType().getName());
            }
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), logDesc, logParams.toJSONString());
        } catch (Exception e) {
            logger.error(e.getMessage());
            e.printStackTrace();
        }

        return OperResult.CreateResult(OperResult.Success, compProcess.getId());
    }

    /**
     * 查询当前人员所有审批过程中的竞赛申请单
     * @param dao
     * @param employeeId
     * @return
     */
    public Set<String> getAllApplyingSet(BaseDaoNoGenericsImp dao, String employeeId) {
        Set<String> set = new HashSet<String>();
        List<ApplyAddCompetitionTable> tableList = dao.findByHQL(
                "from ApplyAddCompetitionTable as TB where TB.state = 0 and TB.employee.id = \'" + employeeId + "\'", ApplyAddCompetitionTable.class);
        if (!tableList.isEmpty()) {
            for (ApplyAddCompetitionTable table : tableList) {
                if (table.getCompProcess() != null) {
                    set.add(table.getCompProcess().getId());
                }
            }
        }

        return set;
    }

    /**
     * 查询竞赛
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCompetition(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;
        String employeeId = StringUtils.isNotBlank(request.getParameter("empid")) ? request.getParameter("empid") : GlobalInfo.getUserInfo();
        Employee employee = dao.findById(employeeId, Employee.class);
        Set<String> applyingCompetitionIds = getAllApplyingSet(dao, employeeId);

        List<String> filterList = new ArrayList<>();
        if (request.getParameter("selecttype").equals("forcenter")) {
            filterList.add("E.isOpen != 0");
            filterList.add("E.state = 1");
            filterList.add("(E.isClose is null or E.isClose = 0)");
        }
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("code"))) {
            filterList.add("E.code like \'%" + request.getParameter("code") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("type"))) {
            filterList.add("E.type.name like \'%" + request.getParameter("type") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("typeid"))) {
            filterList.add("E.type.id = \'" + request.getParameter("typeid") + "\'");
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
            if (request.getParameter("sidx").toString().equals("close")) {
                order = " order by E.isClose " + request.getParameter("sord").toString();
            }
            if (request.getParameter("sidx").toString().equals("isOpen")) {
                order = " order by E.isOpen " + request.getParameter("sord").toString();
            }
        }
        List<CompProcess> compProcessList = dao.findByHQL("from CompProcess as E" + TableHelper.buildfilter(filterList, true) + order, CompProcess.class);
        total = compProcessList.size();
        for (int i = startIndex; i < startIndex + rows && i < compProcessList.size(); i++) {
            DataRow dataRow = dataTable.newRow();
            CompProcess compProcess = compProcessList.get(i);
            dataRow.setValue("id", compProcess.getId());
            dataRow.setValue("code", compProcess.getCode() != null ? compProcess.getCode() : "");
            dataRow.setValue("name", compProcess.getName() != null ? compProcess.getName() : "");
            if (compProcess.getType() != null) {
                dataRow.setValue("type", compProcess.getType().showCompleteContractor());
                dataRow.setValue("typeid", compProcess.getType().getId());
            }
            dataRow.setValue("startTime", compProcess.getStartTimeTamp() != null ? CommonHelper.formatData(compProcess.getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("endTime", compProcess.getEndTimeTamp() != null ? CommonHelper.formatData(compProcess.getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("createBy", compProcess.getCreateBy() != null ? compProcess.getCreateBy().getName() : "");
            dataRow.setValue("createTime", compProcess.getCreateTime() != null ? CommonHelper.formatData(compProcess.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("state", compProcess.getStateText());
            dataRow.setValue("isClose", compProcess.getIsClose() ? LangHelper.getMessage("auto_676") : LangHelper.getMessage("auto_677"));
            dataRow.setValue("intruction", compProcess.getIntruction() != null ? compProcess.getIntruction() : "");
            dataRow.setValue("wfid", StringUtils.isNotBlank(compProcess.getWfid()) ? compProcess.getWfid() : "");
            dataRow.setValue("wfName", StringUtils.isNotBlank(compProcess.getWfid()) ? LangHelper.getMessage(iMediator.getWorkFlowNameById(compProcess.getWfid())) : "");
            dataRow.setValue("visible", compProcess.getVisible());
            dataRow.setValue("isOpen", compProcess.getIsOpen());
            dataRow.setValue("fromFile", compProcess.getImgServerPath() != null ? compProcess.getImgServerPath() : "");
            dataRow.setValue("hasin", employee != null ? compProcess.hasMember(employee) : false);
            dataRow.setValue("hasapply", applyingCompetitionIds.contains(compProcess.getId()));
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 查询我的竞赛
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryMyCompetition(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
        String depId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
        String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
        String start = request.getParameter("startTime");
        String end = request.getParameter("endTime");
        Date startTime = StringUtils.isNotBlank(start) ? TypeUtils.castToDate(start) : TypeUtils.castToDate(0);
        Date endTime = StringUtils.isNotBlank(end) ? TypeUtils.castToDate(end) : TypeUtils.castToDate("2999-12-29");

        String order = "";
        String sidx = StringUtils.isNotBlank(request.getParameter("sidx")) ? request.getParameter("sidx") : "createTime";
        String sord = StringUtils.isNotBlank(request.getParameter("sord")) ? request.getParameter("sord") : "desc";
        if (sidx.equals("createTime")) {
            order = " order by Q.createtime " + sord;
        } else if (sidx.equals("start")) {
            order = " order by Q.owner.startTime " + sord;
        } else if (sidx.equals("end")) {
            order = " order by Q.owner.endTime " + sord;
        } else {
            order = " order by Q." + sidx + " " + sord;
        }
        String hql = "from CompMember as Q where Q.owner.state = 1 and (Q.owner.isPart is null or Q.owner.isPart = 0) and (Q.employee.id =?0 or Q.department.id=?1 or Q.quarters.id=?2) and "
                + "(Q.createtime >=?3 and Q.createtime <=?4) " + order;
        List<CompMember> memberList = dao.findByHQL(dao.getSession(), hql, CompMember.class, GlobalInfo.getUserInfo(), depId, quartersId, startTime, endTime);
        // App添加名称过滤
        if (StringUtils.isNoneBlank(request.getParameter("name"))) {
            memberList = memberList.stream().filter(r -> r.getOwner().getName().contains(request.getParameter("name"))).collect(Collectors.toList());
        }
        // 重复竞赛过滤
        List<CompMember> tempList = new ArrayList<>();
        Set<String> tempIds = new HashSet<String>();
        for (CompMember member : memberList) {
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
        // 完成状态，1:完成，0：未完成，-1全部
        int completeState = -1;
        String completeParam= request.getParameter("completeState");
        if (StringUtils.isNotBlank(completeParam)) {
            if (completeParam.equals("1")) {
                completeState = 1;
            } else if(completeParam.equals("0")) {
                completeState = 0;
            }
        }
        JSONArray nowArray = new JSONArray();
        Set<String> set = array != null ? new HashSet<String>(Arrays.asList(array)) : new HashSet<String>();
        for (CompMember compMember : memberList) {
            CompProcess compProcess = compMember.getOwner();
            JSONObject jsonObject = new JSONObject();
            // 学习进度
            double studyProcess = compProcess.getProcess(employee);
            jsonObject.put("studyProcess", studyProcess);
            // 完成进度
            double completeProcess = compProcess.getCompleteProcess(dao, employee);
            jsonObject.put("completeProcess", completeProcess);
            if (completeState == 1 && completeProcess < 100 || completeState == 0 && completeProcess == 100) {
                continue;
            }
            jsonObject.put("year", CommonHelper.formatData(compMember.getCreatetime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(compMember.getCreatetime(), "MM-dd"));
            jsonObject.put("id", compProcess.getId());
            jsonObject.put("memberid", compMember.getId());
            jsonObject.put("name", compProcess.getName());
            jsonObject.put("startTime", compProcess.getStartTimeTamp() == null ? "": compProcess.getStartTimeTamp().toString());
            jsonObject.put("endTime", compProcess.getEndTimeTamp() == null ? "" : compProcess.getEndTimeTamp().toString());
            jsonObject.put("induction", compProcess.getRemark() != null ? compProcess.getRemark() : "");
            jsonObject.put("createtime", CommonHelper.formatData(compMember.getCreatetime(), "yyyy-MM-dd"));
            // 封面
            if (compProcess.getImgServerPath() != null) {
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), compProcess.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            try {
                // 判断当前时间是否有效，同时没有未完成的任务
                jsonObject.put("useful", !compProcess.getIsClose() && compProcess.isWithinTimeFrame() && compProcess.getProcess(employee) < 1);
            } catch (ParseException e) {
                jsonObject.put("useful", true);    // 无法判断时间是否有效则默认为有效
            }

            // 通过传递过来的参数比较当前竞赛是否为新增的竞赛
            if (requestType != null && requestType.equals("forCompetition")) {
                // 判断当前距离竞赛的开始时间是否只有一天
                if (compProcess.getStartTimeTamp() != null) {
                    long diff = compProcess.getStartTimeTamp().getTime() - System.currentTimeMillis();
                    jsonObject.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
                } else {
                    jsonObject.put("onlyoneDay", false);
                }
                jsonObject.put("isAdd", false);
                nowArray.add(compProcess.getId());
                if (firstRequest != null && !Boolean.parseBoolean(firstRequest)) {    // 页面首次请求不比较是否为新增发布竞赛
                    if (!set.contains(compProcess.getId()) && jsonObject.get("useful") != null && jsonObject.get("useful").equals(true)) {
                        jsonObject.put("isAdd", true);
                        String innerHtml = "<b> <a href='#' onclick=enterStudyWaiting({id:'" + compProcess.getId() + "',memid:'" + compMember.getId() + "',title:'" + compProcess.getName() + "',style:'" + 1 + "'})>" + compProcess.getName() + "</a></b>" + LangHelper.getMessage("auto_1734");
                        jsonObject.put("content", innerHtml);
                    }
                }
            }
            if (requestType != null && requestType.equals("queryStudyWorking")) {    // 来自于学习待办的列表查询
                if (jsonObject.get("useful") == null || !jsonObject.getBooleanValue("useful")) {    // 过滤useful=false的数据
                    continue;
                }
            }
            ary.add(jsonObject);
        }
        // 分页过滤
        JSONArray aryFilter = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < ary.size(); i++) {
            aryFilter.add(ary.get(i));
        }
        resultObj.put("records", ary.size());
        resultObj.put("page", request.getParameter("page"));
        if (requestType != null && requestType.equals("queryStudyWorking")){    // 来自于学习待办的列表查询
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
     * 竞赛复制
     * @param request
     * @param fromFile
     * @return
     * @throws Exception
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject copyCompetition(HttpServletRequest request, MultipartFile fromFile) throws Exception {
        if (StringUtils.isBlank(request.getParameter("name"))) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("y_0165") + LangHelper.getMessage("auto_1421"));
        }
        // new CompProcess()创建一个空竞赛
        // Update(request, fromFile, dao)
        // 发消息
        String id = request.getParameter("id");
        Boolean copyMember = request.getParameter("copyMember") != null && request.getParameter("copyMember").equals("true");
        CompProcess c_compProcess = new CompProcess();
        c_compProcess.setCode(GlobleCodeMsg.getInstance().getMaxCompetitionStr(dao, dao.getSession()));
        c_compProcess.setCreateTime(CommonHelper.getNew());
        c_compProcess.setCreateBy(dao.findById(GlobalInfo.getUserInfo(), Employee.class));
        c_compProcess.Update(request, fromFile, dao);
        dao.save(dao.getSession(), c_compProcess);
        String fileUrl = "";
        if (StringUtils.isNotBlank(c_compProcess.getImgServerPath())) {
            fileUrl = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), c_compProcess.getImgServerPath());
        }
        JSONObject param = new JSONObject();
        param.put("id", id);
        param.put("copyMember", copyMember);
        param.put("c_id", c_compProcess.getId());
        param.put("employeeId", GlobalInfo.getUserInfo());
        param.put("token", request.getParameter("token"));
        dao.getMqSend().send("copyCompetition", "copyCompetitionKey", param);
        JSONObject obj = new JSONObject();
        obj.put("id", c_compProcess.getId());
        obj.put("fileUrl", fileUrl);
        redisStringUtil.set("copyCompetition", c_compProcess.getId(), 3 * 60 * 1000);

        return OperResult.CreateResult(OperResult.Success, obj.toString());
    }

    /**
     * 发布/停止
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject publishOrStop(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        // -1不做改变，0关闭，1发布
        String canReview = request.getParameter("canReview") != null ? request.getParameter("canReview") : "";
        if(!canReview.isEmpty()) {
            // 发布状态不做改变则不处理
            if(canReview.equals("-1") ||
                    (canReview.equals("0") && compProcess.getState() == TrainState.nopublish) ||
                    (canReview.equals("1") && compProcess.getState() == TrainState.publish)) {
                return OperResult.CreateResult(OperResult.Success, compProcess.getState().toString());
            }
        }
        if (compProcess.getState() == TrainState.publish) {
            compProcess.setState(TrainState.nopublish);
        } else {
            // 只在发布时检查权重
            if (!compProcess.checkWeight().isEmpty()) {
                return OperResult.CreateResult(OperResult.Failed, compProcess.checkWeight());
            }
            compProcess.setState(TrainState.publish);
        }
        int taskNum = 0;
        for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
            for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                if (task == null) {
                    continue;
                }
                taskNum++;
                if (task.getExamination() != null) {
                    if (task.getExamination().getPaper() == null) {
                        return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0604") + ":" +
                                round.getName() + LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + LangHelper.getMessage("auto_1922"));
                    }
                    if (task.getExamination().getPaper().getTaskEnum() == Task_Enum.FIXED) {
                        String str = task.getExamination().getPaper().checkPaper(dao);
                        if (!str.isEmpty()) {
                            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0604") + ":" +
                                    round.getName() + LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + "--" + str);
                        }
                    } else if (!task.getExamination().checkPaperState()) {
                        return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("z_0604") + ":" + round.getName() +
                                LangHelper.getMessage("z_0605") + ":" + task.getExamination().getName() + "--" + LangHelper.getMessage("x_0728"));
                    }
                    task.getExamination().setState(compProcess.getState());
                }
            }
        }

        // 操作日志
        JSONArray logArray = new JSONArray();
        logArray.add("4000_43" + ":" + compProcess.getCode());
        logArray.add("x_0158" + ":" + compProcess.getName());
        if (compProcess.getState() == TrainState.publish) {
            if (compProcess.getStudyGroupsRoundListInOrder().isEmpty() || taskNum == 0) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0233"));
            }
            String error = compProcess.checkTaskWithinTime(request);
            if (!error.isEmpty()) {
                return OperResult.CreateResult(OperResult.Failed, error);
            }
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0155", logArray.toJSONString());
            JSONObject param = new JSONObject();
            param.put("id", compProcess.getId());
            param.put("type", "publish");
            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(), WebReportEvent.STUDYGROUP_PUBLIC, param);
        } else {
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0156", logArray.toJSONString());
        }
        dao.update(compProcess);

        return OperResult.CreateResult(OperResult.Success, compProcess.getState().toString());
    }

    /**
     * 添加竞赛成员
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        if (compProcess.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        Set<String> existEmployeeIds = new HashSet<String>();
        List<MemberBasic> existCompMemberList = compProcess.getCompMemberList();
        for (MemberBasic compMember : existCompMemberList) {
            if (compMember.getEmployee() != null) {
                existEmployeeIds.add(compMember.getEmployee().getId());
            }
        }
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            if (existEmployeeIds.contains(data.getString("id"))) {
                continue;
            }
            CompMember compMember = new CompMember();
            compMember.setEmployee(dao.findById(data.getString("id"), Employee.class));
            compMember.setOwner(compProcess);
            dao.save(compMember);
            compProcess.getCompMemberList().add(compMember);
            dao.update(compProcess);
        }
        updateStudyGroupMember(dao.getSession(),compProcess.getId());
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加竞赛成员——部门
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Department(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        if (compProcess.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        List<MemberBasic> existCompMemberList = compProcess.getCompMemberList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            // 过滤已经添加的成员
            boolean flag = false;
            for (int j = 0; j < existCompMemberList.size(); j++) {
            	MemberBasic compMember = existCompMemberList.get(j);
                if (compMember.getDepartment() != null && compMember.getDepartment().getId().equals(data.getString("id"))) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                continue;
            }

            CompMember compMember = new CompMember();
            Department department = dao.findById(data.getString("id"), Department.class);
            compMember.setDepartment(department);
            compMember.setOwner(compProcess);
            dao.save(compMember);
            compProcess.getCompMemberList().add(compMember);
            dao.update(compProcess);
        }
        updateStudyGroupMember(dao.getSession(),compProcess.getId());
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加竞赛成员——职位
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        if (compProcess.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        List<MemberBasic> existCompMemberList = compProcess.getCompMemberList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            // 过滤已经添加的成员
            boolean flag = false;
            for (int j = 0; j < existCompMemberList.size(); j++) {
            	MemberBasic compMember = existCompMemberList.get(j);
                if (compMember.getQuarters() != null && compMember.getQuarters().getId().equals(data.getString("id"))) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                continue;
            }

            CompMember compMember = new CompMember();
            Quarters quarters = dao.findById(data.getString("id"), Quarters.class);
            compMember.setQuarters(quarters);
            compMember.setOwner(compProcess);
            dao.save(compMember);
            compProcess.getCompMemberList().add(compMember);
            dao.update(compProcess);
        }
        updateStudyGroupMember(dao.getSession(),compProcess.getId());
        return OperResult.CreateResult(OperResult.Success);
    }

    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        if (compProcess.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        Set<String> existEmployeeIds = new HashSet<String>();
        List<MemberBasic> existCompMemberList = compProcess.getCompMemberList();
        for (MemberBasic compMember : existCompMemberList) {
            if (compMember.getEmployee() != null) {
                existEmployeeIds.add(compMember.getEmployee().getId());
            }
        }

        for (Employee employee : employeeSet) {
            if (existEmployeeIds.contains(employee.getId())) {
                continue;
            }
            CompMember compMember = new CompMember();
            compMember.setEmployee(employee);
            compMember.setOwner(compProcess);
            dao.save(compMember);
            compProcess.getCompMemberList().add(compMember);
            dao.update(compProcess);
        }
        updateStudyGroupMember(dao.getSession(),compProcess.getId());
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询竞赛成员
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryMember(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        String name = request.getParameter("filter_name") != null ? request.getParameter("filter_name") : "";
        List<MemberBasic> compMemberList = compProcess.getCourseMemberListEx().stream().filter(
                q -> (name.isEmpty() || q.getName().contains(name))).collect(Collectors.toList());
        List<DataRow> dataRowList = new ArrayList<>();
        if (StringUtils.isNotBlank(request.getParameter("type"))) {
            if (request.getParameter("type").equals("employee")) {
//                compMemberList = compMemberList.stream().filter(q -> q.getEmployee() != null).collect(Collectors.toList());
                List<Employee> employeeList = compProcess.getEmployeeList(dao, true);
                total = employeeList.size();
                for (Employee employee : employeeList) {
                    DataRow dataRow = dataTable.newRow();
                    dataRow.setValue("id", "");
                    dataRow.setValue("eid", employee.getId());
                    dataRow.setValue("ownerid", compProcess.getId());
                    dataRow.setValue("name", employee.getName());
                    dataRow.setValue("type", LangHelper.getMessage("2001_11"));
                    dataRow.setValue("createTime", "");
                    for (MemberBasic memberBasic : compMemberList) {
                        if (memberBasic.hasMember(employee)) {
                            dataRow.setValue("createTime", memberBasic.getCreatetime() != null ? CommonHelper.formatData(memberBasic.getCreatetime(), "yyyy-MM-dd HH:mm:ss") : "");
                        }
                    }
                    dataRowList.add(dataRow);
                }
                for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
                    dataTable.addRow(dataRowList.get(i));
                }

                return TableHelper.createJsonFromTable(request, dataTable, total);
            }
            if (request.getParameter("type").equals("department")) {
                compMemberList = compMemberList.stream().filter(q -> q.getDepartment() != null).collect(Collectors.toList());
            }
            if (request.getParameter("type").equals("quarters")) {
                compMemberList = compMemberList.stream().filter(q -> q.getQuarters() != null).collect(Collectors.toList());
            }
        }
        total = compMemberList.size();
        for (int i = 0; i < total; i++) {
            CompMember compMember = (CompMember) compMemberList.get(i);
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", compMember.getId());
            dataRow.setValue("eid", compMember.getMemberIdInSystem());
            dataRow.setValue("ownerid", compProcess.getId());
            dataRow.setValue("name", compMember.getName());
            dataRow.setValue("type", compMember.getTypeText());
            dataRow.setValue("createTime", compMember.getCreatetime() != null ? CommonHelper.formatData(compMember.getCreatetime(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRowList.add(dataRow);
        }
        String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
        String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
        Comparator<DataRow> comparator = null;
        if (sidx.equals("name")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("name").toString().compareTo(o2.getValue("name").toString());
                }
            };
        }
        if (sidx.equals("type")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("type").toString().compareTo(o2.getValue("type").toString());
                }
            };
        }
        if (sidx.equals("createTime")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("createTime").toString().compareTo(o2.getValue("createTime").toString());
                }
            };
        }
        if (comparator != null) {
            if (sord.equals("desc")) {
                comparator = comparator.reversed();
            }
            dataRowList.sort(comparator);
        }
        for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
            dataTable.addRow(dataRowList.get(i));
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 删除竞赛成员
     * @param request
     * @return
     */
    public JSONObject deleteMember(HttpServletRequest request) {
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            CompProcess compProcess = dao.findById(session,request.getParameter("ownerid"), CompProcess.class);
            if (compProcess.getIsClose()) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
            }
            JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.getString(i);
                CompMember compMember = dao.findById(session, id, CompMember.class);
                if (compMember == null) {
                    compMember = dao.findByPrimaryParamater(session, "from CompMember where employee.id=?0", CompMember.class, id);
                }
                JSONArray eids = new JSONArray();
                for (Employee employee : compMember.getEmployeeList()) {
                	eids.add(employee.getId());
                    if (compProcess.hasStudyRecords(employee)) {
                        String ename = employee.getCode() + ":" + employee.getName();
                        return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_2201") + "(" + ename + ")" +
                                LangHelper.getMessage("x_0234") + "，" + LangHelper.getMessage("x_0235"));
                    }
                }
                // 删除答案与目标用户等数据
                QuestionnaireMemAsetsObj qs = compMember.getQuestionnaireMemberAnswerSetObj(dao, session);
                if (qs.getQuestionnaireMemberAnswerSet() != null) {
                    for (QuestionnaireMemberAnswer qanswer : qs.getQuestionnaireMemberAnswerSet()) {
                        if (qanswer.getAnswerList() != null) {
                            for (Answer answer : qanswer.getAnswerList()) {
                                answer.forceDelete();
                                answer.setQuestion(null);
                                answer.setQuestionnaireMember(null);
                                dao.delete(session, answer);
                            }
                            qanswer.getAnswerList().clear();
                        }
                    }
                    qs.getQuestionnaireMemberAnswerSet().clear();
                }
                dao.delete(session, qs);

                compProcess.getCompMemberList().remove(compMember);
                compMember.setOwner(null);
                dao.delete(session, compMember);
                dao.update(session, compProcess);
                
                JSONObject param =new JSONObject();
				param.put("sid", compProcess.getId());
				param.put("eids", eids.toJSONString());
				deleteStudyGroupMember(session,param);
            }
            try {
                transaction.commit();
            } catch (Exception ep) {
                transaction.rollback();
                return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return OperResult.onlyCreateResult(OperResult.Failed, e.getMessage());
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 竞赛概况
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getGeneral(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        if (compProcess == null) {
            return OperResult.CreateResult(OperResult.Failed);
        }
        resultObj.put("studentNum", compProcess.getEmployeeList(dao, true).size());
        resultObj.put("roundNum", compProcess.getStudyGroupsRoundListInOrder().size());
        resultObj.put("paperNum", compProcess.getExaminationPapers().size());
        List<ExaminationReport> unMarkReportList = new ArrayList<>();
        for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
            for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                List<ExaminationReport> examinationReportList = examinationReportDao.selectExaminationReportByMakeState(
                        task.getExamination().getId(), false
                );
                unMarkReportList.addAll(examinationReportList);
            }
        }
        resultObj.put("unMarkPaperNum", unMarkReportList.size());

        return resultObj;
    }

    /**
     * 环节统计概况
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getRoundStatistic(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        List<StudyGroupsRound> roundList = compProcess.getStudyGroupsRoundListInOrder();
        total = roundList.size();
        for (int i = startIndex; i < startIndex + rows && i < total; i++) {
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", roundList.get(i).getId());
            dataRow.setValue("name", roundList.get(i).getName());
            dataRow.setValue("startTime", roundList.get(i).getStartTimeTamp() != null ? CommonHelper.formatData(roundList.get(i).getStartTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            dataRow.setValue("endTime", roundList.get(i).getEndTimeTamp() != null ? CommonHelper.formatData(roundList.get(i).getEndTimeTamp(), "yyyy-MM-dd HH:mm:ss") : "");
            // 进度 = 完成率 = 已完成人数 / 参与人数
            // 该环节正在学习，curNode等于当前环节
            List<StudyGroupWorkFlowInstance> workflowList = dao.findByHQL("from StudyGroupWorkFlowInstance as E where E.curNode = \'" + roundList.get(i).getId() + "\'", StudyGroupWorkFlowInstance.class);
            // 该环节已学过，SGRoundRecord中有记录
            List<SGRoundRecord> roundRecordList = dao.findByHQL("select distinct employee from SGRoundRecord as E where E.round = \'" + roundList.get(i).getId() + "\'", SGRoundRecord.class);
            double process = workflowList.size() + roundRecordList.size() != 0 ? Double.parseDouble(df.format((double) roundRecordList.size() / (workflowList.size() + roundRecordList.size()) * 100)) : 0;
            dataRow.setValue("process", process);
            dataRow.setValue("completeRate", BigDecimal.valueOf(process).compareTo(hundred) == 0 ? 100 : process);
            dataTable.addRow(dataRow);
        }
        
        return TableHelper.createJsonFromTable(request, dataTable, total);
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

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        List<Employee> employeeList = compProcess.getEmployeeList(dao, true);
        total = employeeList.size();
        List<DataRow> dataRowList = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            Employee employee = employeeList.get(i);
            if (employee != null) {
                DataRow dataRow = dataTable.newRow();
                dataRow.setValue("id", employee.getId());
                dataRow.setValue("name", employee.getName());
                dataRow.setValue("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
                if (BigDecimal.valueOf(compProcess.getProcess(employee)).compareTo(zero) == 0) {
                    dataRow.setValue("process", 0);
                } else if (BigDecimal.valueOf(compProcess.getProcess(employee)).compareTo(hundred) == 0) {
                    dataRow.setValue("process", 100);
                } else {
                    dataRow.setValue("process", compProcess.getProcess(employee));
                }
                dataRow.setValue("completeProcess", compProcess.getCompleteProcess(dao, employee));
                dataRowList.add(dataRow);
            }
        }
        String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
        String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
        Comparator<DataRow> comparator = null;
        if (sidx.equals("name")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("name").toString().compareTo(o2.getValue("name").toString());
                }
            };
        }
        if (sidx.equals("department")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("department").toString().compareTo(o2.getValue("department").toString());
                }
            };
        }
        if (sidx.equals("process")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return Double.valueOf(o1.getValue("process").toString()).compareTo(Double.valueOf(o2.getValue("process").toString()));
                }
            };
        }
        if (sidx.equals("completeProcess")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return Double.valueOf(o1.getValue("completeProcess").toString()).compareTo(Double.valueOf(o2.getValue("completeProcess").toString()));
                }
            };
        }
        if (comparator != null) {
            if (sord.equals("desc")) {
                comparator = comparator.reversed();
            }
            dataRowList.sort(comparator);
        }
        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            dataTable.addRow(dataRowList.get(i));
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 基本信息
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject basicInfo(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        try {
            CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
            resultObj.put("id", compProcess.getId());
            resultObj.put("name", compProcess.getName() != null ? compProcess.getName() : "");
            resultObj.put("code", compProcess.getCode() != null ? compProcess.getCode() : "");
            resultObj.put("type", compProcess.getType().getName() != null ? compProcess.getType().getName() : "");
            resultObj.put("typeid", compProcess.getType().getId());
            resultObj.put("startTime", compProcess.getStartTimeTamp() != null ? compProcess.getStartTimeTamp() : "");
            resultObj.put("endTime", compProcess.getEndTimeTamp() != null ? compProcess.getEndTimeTamp() : "");
            resultObj.put("intruction", compProcess.getIntruction() != null ? compProcess.getIntruction() : "");
            resultObj.put("isOpen", compProcess.getIsOpen() != null ? compProcess.getIsOpen() : "");
            resultObj.put("state", compProcess.getState() != null ? compProcess.getState() : "");
            resultObj.put("visible", compProcess.getVisible() != null ? compProcess.getVisible() : "");
            resultObj.put("imgServerPath", compProcess.getImgServerPath() != null ? compProcess.getImgServerPath() : "");
            resultObj.put("isClose", compProcess.getIsClose() != null ? compProcess.getIsClose() : "");
            resultObj.put("createBy", compProcess.getCreateBy().getName() != null ? compProcess.getCreateBy().getName() : "");
            resultObj.put("createTime", compProcess.getCreateTime() != null ? compProcess.getCreateTime() : "");
            resultObj.put("wfid", StringUtils.isNotBlank(compProcess.getWfid()) ? compProcess.getWfid() : "");
            resultObj.put("wfName", StringUtils.isNotBlank(compProcess.getWfid()) ? LangHelper.getMessage(trainWebServer.getMediator().getWorkFlowNameById(compProcess.getWfid())) : "");
            resultObj.put("isNeedCert", compProcess.getNeedCert() != null ? (compProcess.getNeedCert() ? "1" : "0") : "0");
            TrainingCert cert = compProcess.getFirstCertSet();
            resultObj.put("certName", cert != null ? cert.getName() : "");
            resultObj.put("certId", cert != null ? cert.getId() : "");
            List<StudyGroupsRound> roundList = compProcess.getStudyGroupsRoundListInOrder();
            JSONArray roundArray = new JSONArray();
            if (!roundList.isEmpty()) {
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
                        taskObj.put("name", task.getName() != null ? task.getName() : "");
                        taskObj.put("weight", task.getWeight() != null ? task.getWeight() : 0);
                        taskObj.put("finish", task.getFinish() != null ? task.getFinish() : "");    // 完成条件
                        taskObj.put("finishType", task.getExamination().getStartTime() == null && task.getExamination().getDeadline() == null ? "1" : "2");    // 完成时间类型，1不限，2截止时间
                        taskObj.put("answerState", task.getExamination() != null ? task.getExamination().getAnswerState() : "");
                        taskObj.put("examId", task.getExamination() != null ? task.getExamination().getId() : "");
                        taskObj.put("paperId", task.getExamination() != null ? task.getExamination().getPaper().getId() : "");
                        taskObj.put("paperSourceId", task.getExamination() != null ? task.getExamination().getPaper().getCloneId() : "");
                        taskObj.put("paperName", task.getExamination() != null ? task.getExamination().getPaper().getName() : "");
                        taskObj.put("code", task.getExamination() != null ? task.getExamination().getCode() : "");
                        taskObj.put("typeid", task.getExamination().getType() != null ? task.getExamination().getType().getId() : "");
                        taskObj.put("type", task.getExamination().getType() != null ? task.getExamination().getType().getName() : "");
                        taskObj.put("createTime", task.getExamination() != null ? task.getExamination().getCreateDate() : "");
                        taskObj.put("createBy", task.getExamination() != null ? task.getExamination().getCreator().getName() : "");
                        taskObj.put("state", task.getExamination() != null ? task.getExamination().getStateText() : "");
                        taskObj.put("isOpen", task.getExamination().getIsOpen() != null ? task.getExamination().getIsOpen() : "");
                        taskObj.put("isClose", task.getExamination().getIsClose() != null ? task.getExamination().getIsClose() : "");
                        taskObj.put("startTime", task.getExamination() != null && task.getExamination().getStartTime() != null ? task.getExamination().getStartTime() : "");
                        taskObj.put("endTime", task.getExamination() != null && task.getExamination().getDeadline() != null ? task.getExamination().getDeadline() : "");
                        taskObj.put("examinationTime", task.getExamination() != null ? task.getExamination().getExaminationTime() : "");
                        taskObj.put("profile", task.getExamination().getProfile() != null ? task.getExamination().getProfile() : "");
                        taskObj.put("situation", task.getExamination().getWorkSituation() != null ? task.getExamination().getWorkSituation() : "");
                        taskObj.put("passRate", task.getExamination() != null ? task.getExamination().getPassmark() : "");
                        taskObj.put("canlookscoreSet", task.getExamination().getCanlookscore());
                        taskObj.put("canlookscoreDate", task.getExamination().getCanlookscoreDate() != null ? CommonHelper.formatTimestamp(task.getExamination().getCanlookscoreDate(), "yyyy-MM-dd HH:mm:ss") : "");
                        taskObj.put("canReCheck", task.getExamination().getFixPermission());
                        taskObj.put("fixTime", task.getExamination().getFixTime());
                        taskObj.put("canlookanswer", task.getExamination().getCheckPermission());
//                        taskObj.put("vessionTag", task.getExamination().getVessionTag());
                        taskObj.put("backCheck", task.getExamination().getBackChackPermission());
                        taskObj.put("forbidOper", task.getExamination().getForbidOper());
                        taskObj.put("paperRandom", task.getExamination().getPaperRandom());
//                        taskObj.put("snapTime", task.getExamination().getSnapTime());
//                        taskObj.put("snapPermission", task.getExamination().getSnapPermission());
                        taskObj.put("switchTime", task.getExamination().getSwitchTime() != null ? task.getExamination().getSwitchTime() : 0);
                        taskObj.put("canSwitch", task.getExamination().getSwitchPermission());
                        taskObj.put("checkOnlineTime", task.getExamination().getCheckOnlineTime() != null ? task.getExamination().getCheckOnlineTime() : 0);
                        taskObj.put("canCheckOnline", task.getExamination().getCheckOnlinePermission());
                        taskObj.put("workSituation", task.getExamination().getWorkSituation() != null ? task.getExamination().getWorkSituation() : "");
                        taskObj.put("needsign", task.getNeedSign());
                        taskObj.put("mustDone", true);
                        taskObj.put("openAI", task.getExamination().getOpenAI());
                        taskArray.add(taskObj);
                    }
                    roundObj.put("tasks", taskArray);
                    roundArray.add(roundObj);
                }
            }
            resultObj.put("workflows", roundArray);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }

        return resultObj;
    }

    /**
     * 删除环节
     * @param session
     * @param dao
     * @param round
     */
    public void deleteCompetitionRound(Session session, BaseDaoNoGenericsImp dao, CompProcess compProcess, StudyGroupsRound round) {
        // 删除roundRecord
        List<SGRoundRecord> roundRecordList = dao.findByHQL(session, "from SGRoundRecord as E where E.round.id = \'" + round.getId() + "\'", SGRoundRecord.class);
        if (!roundRecordList.isEmpty()) {
            for (SGRoundRecord roundRecord : roundRecordList) {
                roundRecord.setRound(null);
                dao.delete(session, roundRecord);
            }
        }
        List<StudyGroupsRound> roundList = compProcess.getStudyGroupsRoundList();
        StudyGroupsRound nextRound = null;
        List<StudyGroupsRound> studyGroupsRounds = compProcess.getStudyGroupsRoundListInOrder();
        for (int i = 0; i < studyGroupsRounds.size(); i++) {
            StudyGroupsRound cuGroupsRound = studyGroupsRounds.get(i);
            if (cuGroupsRound.equals(round)){
                if (i != studyGroupsRounds.size() - 1) {
                    nextRound = studyGroupsRounds.get(i + 1);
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
        compProcess.setStudyGroupsRoundList(roundList);
        dao.delete(session, round);
        dao.update(session, compProcess);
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
        if(task.getExamination() != null){
        	task.getExamination().forceDelete(session, dao, iMediator);
        }
        task.setStudyGroupsRound(null);
        dao.delete(session, task);
    }

    /**
     * 更新流程
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject updateBasicInfo(HttpServletRequest request) {
        Session session = dao.getSession();
        CompProcess compProcess = dao.findById(session, request.getParameter("id"), CompProcess.class);
        if (compProcess.getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        if (compProcess.isPublish()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0158") + LangHelper.getMessage("auto_1807"));
        }
        // 判断是否有学习记录
        if (compProcess.refHasRecords()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0060"));
        }
        JSONObject jsonObj = JSON.parseObject(request.getParameter("data"));
        JSONArray workflow = jsonObj.getJSONArray("workflow");
        // 判断删除
        // 原先的id不在新的id集合中就是删除
        List<StudyGroupsRound> oldRoundList = compProcess.getStudyGroupsRoundListInOrder();
        List<StudyGRTask> oldTaskList = new ArrayList<StudyGRTask>();
        if (!oldRoundList.isEmpty()) {
            for (StudyGroupsRound round : oldRoundList) {
                List<StudyGRTask> tempTaskList = round.getStudyGRTasksInOrder();
                if (!tempTaskList.isEmpty()) {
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
                if (!round.getStudyGRTasksInOrder().isEmpty()) {
                    for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
                        if (task == null) {
                            continue;
                        }
                        deleteTaskListInRound.add(task.getId());
                    }
                }
                deleteCompetitionRound(session, dao, compProcess, round);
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
                        deleteCompetitionRound(session, dao, compProcess, round);
                        continue;
                    }
                    if (!round.getName().equals(roundObj.getString("name"))) {
                        round.setName(roundObj.getString("name"));
                        dao.update(session, round);
                    }
                } else {
                    round = new StudyGroupsRound();
                    round.setStudyGroup(compProcess);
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
                            if (task != null && task.getFinish() != null) {
                                task.setFinish(taskObj.getString("finish"));
                            }
                            if (task != null && task.getWeight() != null) {
                                task.setWeight(taskObj.getDouble("weight"));
                            }
                            if (task != null && StringUtils.isNotBlank(taskObj.getString("needSign"))) {
                            	task.setNeedSign(taskObj.getString("needsign").equals("1"));
                            }
                            Examination exmTemp =  task.getExamination();
                            if( exmTemp != null &&  exmTemp.getType() !=null && exmTemp.getType().getId() == null){
                            	CommTree rootType = dao.findById(session,"3",CommTree.class);
                            	exmTemp.setType(rootType);
                            }
                            dao.update(session, task);
                        } else {
                            // 新增的任务
                            task = new StudyGRTask();
                            try {
                                ExaminationPaper paper = dao.findById(session, taskObj.getString("paperId"), ExaminationPaper.class);
                             
                                Examination examination = new Examination();
                                examination.setId(UUID.randomUUID().toString());
                                examination.setCode(GlobleCodeMsg.getInstance().getMaxExaminationStr(dao, session));
                                examination.setName(taskObj.getString("name"));
                                examination.setCreateDate(new Timestamp(System.currentTimeMillis()));
                                examination.setCreator(employeeDao.findById(GlobalInfo.getUserInfo()));
                                examination.setState(TrainState.nopublish);
                                examination.setLevelBank(false);
                                examination.setEasyTrainBasic(false);

                                CommTree rootType = dao.findById(session,"3",CommTree.class);
                                examination.setType(rootType);
                                dao.save(session, examination);
                                examination.clonePager2Examination(session, dao, paper, redisStringUtil);
                                if(paper.getTaskEnum().equals(Task_Enum.RANDOM)){//随机考试中没有存储题目，需要将竞赛题目复制到考试中
                                	
                                	List<Question> copyCompQuestions=compProcess.getQuestionList();	//题目列表
                        			List<Question> copyExamQuestions=examination.getQuestionList();	//试卷题目列表

                        			for (Question question : copyCompQuestions) {

                        				Question copyQuestion;
                         				try{
                        					String ncode=GlobleCodeMsg.getInstance().getMaxCodeStr(dao,session);
                        					copyQuestion = question.cloneQuestion(session,dao,true);
                        					copyQuestion.setCode(ncode);
                        					copyQuestion.setCloneSourceId(question.getId());//试卷中题目的sourceid指向新增题目的ip
                        					dao.save(session,copyQuestion);
                        					copyExamQuestions.add(copyQuestion);					
                        				} catch (Exception e1) {
                        					e1.printStackTrace();
                        				}
                        			}
                                }
                                
                              
                                ExamEmployeeRunState ers = new ExamEmployeeRunState();
                                ers.setExamination(examination);
                                dao.save(session, ers);
                                examination.setOwnerTrainClass(round);
                                examination.setPart(true);
                                examination.setStudyGRTask(task);
                                if (StringUtils.isNotBlank(taskObj.getString("answerState"))) {
                                    examination.setAnswerState(AnswerState_enum.values()[Integer.parseInt(taskObj.getString("answerState"))]);
                                }
                                examination.setProfile(StringUtils.isNotBlank(taskObj.getString("profile")) ? taskObj.getString("profile") : "");
                                examination.setWorkSituation(StringUtils.isNotBlank(taskObj.getString("situation")) ? taskObj.getString("situation") : "");
                                
                                examination.setPassmark(taskObj.getDouble("passRate") != null ? taskObj.getDouble("passRate") : 0);
                                examination.setCanlookscore(taskObj.getString("canlookscore").equals("1"));
                                if (StringUtils.isNotBlank(taskObj.getString("canlookscoreDate"))) {
                                	examination.setCanlookscoreDate(CommonHelper.PaserToTimestammp(taskObj.getString("canlookscoreDate"), "yyyy-MM-dd HH:mm:ss"));
                                }
                                examination.setFixPermission(taskObj.getString("canReCheck").equals("1"));
                                examination.setFixTime(Integer.parseInt(taskObj.getString("fixTime")));
                                examination.setCheckPermission(taskObj.getString("canlookanswer").equals("1"));
                                examination.setForbidOper(taskObj.getBoolean("forbidOper"));
                                examination.setPaperRandom(taskObj.getBoolean("paperRandom"));
                                examination.setSwitchPermission(taskObj.getString("canSwitch").equals("1"));
                                examination.setSwitchTime(Integer.parseInt(taskObj.getString("switchTime")));
                                examination.setCheckOnlinePermission(taskObj.getString("canCheckOnline").equals("1"));
                                examination.setCheckOnlineTime(Integer.parseInt(taskObj.getString("checkOnlineTime")));
                                examination.setWorkSituation(StringUtils.isNotBlank(taskObj.getString("situation")) ? taskObj.getString("situation") : "");
                                examination.setBackChackPermission(taskObj.getBoolean("backCheck"));
                                
                                // 考试设置
                                try {
                                    if (StringUtils.isNotBlank(taskObj.getString("starttime"))) {
                                        examination.setStartTime(CommonHelper.Paser(taskObj.getString("starttime"), "yyyy-MM-dd HH:mm"));
                                    } else {
                                        examination.setStartTime(null);
                                    }
                                    if (StringUtils.isNotBlank(taskObj.getString("endtime"))) {
                                        examination.setDeadline(CommonHelper.Paser(taskObj.getString("endtime"), "yyyy-MM-dd HH:mm"));
                                    } else {
                                        examination.setDeadline(null);
                                    }
                                    if (StringUtils.isNotBlank(taskObj.getString("examinationTime"))) {
                                        long examinationTime = Long.parseLong(taskObj.getString("examinationTime")) * 60 * 1000;
                                        examination.setExaminationTime(examinationTime);
                                    }
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }
                                // 设置两个时间的交集
                                JSONObject result = CommonHelper.getTimeStampIntersection(examination.getStartTime(), examination.getDeadline(), compProcess.getStartTimeTamp(), compProcess.getEndTimeTamp());
                                if (result == null){
                                    // 不在区间内重置任务的起止时间
                                    examination.setStartTime(compProcess.getStartTimeTamp());
                                    examination.setDeadline(compProcess.getEndTimeTamp());
                                } else {
                                    examination.setStartTime(result.getDate("left"));
                                    examination.setDeadline(result.getDate("right"));
                                }
                                task.setExamination(examination);
                            } catch (Exception e) {
                                logger.error(LangHelper.getMessage("x_0236") + ": " + e.getMessage(), e);
                                return OperResult.CreateResult(OperResult.Failed, e.getMessage());
                            }
                            task.setRequired(true);
                            task.setFinish(taskObj.getString("finish"));
                            task.setWeight(taskObj.getDouble("weight"));
                            task.setNeedSign(taskObj.getString("needsign").equals("1"));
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
            compProcess.getStudyGroupsRoundList().clear();
            for (StudyGroupsRound roundTemp : roundList) {
                compProcess.getStudyGroupsRoundList().add(roundTemp);
            }
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 我的竞赛详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCompetitionInfo(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        Employee employee = employeeDao.findById(GlobalInfo.getUserInfo());
        // 进入我的竞赛详情页面，将当前人员添加到参与人员中
        if (compProcess.getParticipantSet() == null) {
            compProcess.setParticipantSet(new HashSet<>());
        }
        if (!compProcess.getParticipantSet().contains(employee)) {
            compProcess.getParticipantSet().add(employee);
            // 触发消息，更新人员流程
            JSONObject param = new JSONObject();
            param.put("id", compProcess.getId());
            param.put("eid", employee.getId());
            param.put("type", "COMPETITION_ENTER");
            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(), WebReportEvent.STUDYGROUP_ENTER, param);
        }
        resultObj.put("id", compProcess.getId());
        resultObj.put("name", compProcess.getName());
        resultObj.put("code", compProcess.getCode());
        resultObj.put("type", compProcess.getType().getName());
        resultObj.put("startTime", compProcess.getStartTimeTamp());
        resultObj.put("endTime", compProcess.getEndTimeTamp());
        resultObj.put("intruction", compProcess.getIntruction());
        resultObj.put("isOpen", compProcess.getIsOpen());
        resultObj.put("state", compProcess.getState());
        resultObj.put("visible", compProcess.getVisible());
        resultObj.put("imgServerPath", compProcess.getImgServerPath());
        resultObj.put("isClose", compProcess.getIsClose());
        resultObj.put("createBy", compProcess.getCreateBy().getName());
        resultObj.put("createTime", compProcess.getCreateTime());
        resultObj.put("isclose", compProcess.getIsClose());
        boolean noStart = false;    // 是否开始
        boolean isEnd = false;    // 是否结束
        try {
            long currenTime = CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
            noStart = compProcess.getStartTimeTamp() != null ? compProcess.getStartTimeTamp().getTime() > currenTime : false;
            isEnd = compProcess.getEndTimeTamp() != null ? compProcess.getEndTimeTamp().getTime() < currenTime : false;
            resultObj.put("nostart", noStart);
            resultObj.put("isEnd", isEnd);
            resultObj.put("timeUseful", compProcess.isWithinTimeFrame());
        } catch (ParseException e) {
            e.printStackTrace();
        }
        int index = 0;
        boolean continueJudge = true;    // 是否继续判断下一个环节已完成
        JSONArray roundProcessArray = new JSONArray();
        for (int i = 0; i < compProcess.getStudyGroupsRoundListInOrder().size(); i++) {
            StudyGroupsRound round = compProcess.getStudyGroupsRoundListInOrder().get(i);
            JSONObject roundObj = new JSONObject();
            roundObj.put("name", round.getName());
            Double process = round.completeProcess(dao.getSession(), dao, employee);
            if (process < 100) {
                continueJudge = false;
            } else if (continueJudge) {
                index = (index + 1) < compProcess.getStudyGroupsRoundListInOrder().size() ? (index + 1) : compProcess.getStudyGroupsRoundListInOrder().size() - 1;
            }
            roundObj.put("process", process);
            roundProcessArray.add(roundObj);
        }
        resultObj.put("roundProcessArray", roundProcessArray);
        StudyGroupWorkFlowInstance workFlowInstance = null;    // 人员当前所在环节
        for (StudyGroupWorkFlowInstance studyGroupWorkFlowInstance : compProcess.getSgWfFlowInstances()) {
            if (studyGroupWorkFlowInstance.getoEmployee().getId().equals(employee.getId())) {
                workFlowInstance = studyGroupWorkFlowInstance;
                break;
            }
        }

        JSONArray roundArray = new JSONArray();
        for (int i = 0; i < compProcess.getStudyGroupsRoundListInOrder().size(); i++) {
            if (!compProcess.getVisible() && i > index) {
                // curNode之后的环节不可见
                break;
            }
            StudyGroupsRound round = compProcess.getStudyGroupsRoundListInOrder().get(i);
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
                taskObj.put("weight", task.getWeight() != null ? task.getWeight() : 0);
                double process = task.getProcess(employee);
                taskObj.put("process", process);
                if (task.isComplete(dao, employee)) {
                    completeTaskNum++;
                }
                JSONObject jsonObj = new JSONObject();
                jsonObj.put("memberid", getMemberId(employee, compProcess));
                Examination examination = task.getExamination();
                jsonObj.put("id", examination.getId());
                // 根据时间、是否有考试和是否允许补考来判断待办类型,忽略是否允许补考
                jsonObj.put("useful", !compProcess.getIsClose() && examination.canExaminate(redisStringUtil, employee, true));
                jsonObj.put("hasExaminate", examination.hasExaminate(employee) ? "1" : "0");
                jsonObj.put("examinated", examination.canExaminate(redisStringUtil, employee, false));
                jsonObj.put("canlookscore", examination.checkScorePubStrategy() ? "1" : "0");
                jsonObj.put("paperId", examination.getPaper().getId());
                // 这里应该按照各个培训内容的时间判断，待修改
                try {
                    long currenTime = CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
                    jsonObj.put("nostart", examination.getStartTime() != null ? examination.getStartTime().getTime() > currenTime : noStart);
                    jsonObj.put("isEnd", examination.getDeadline() != null ? examination.getDeadline().getTime() < currenTime : isEnd);
                    jsonObj.put("startTime", examination.getStartTime() != null ? CommonHelper.formatData(examination.getStartTime(), "yyyy-MM-dd HH:mm") : "");
                    jsonObj.put("endTime", examination.getDeadline() != null ? CommonHelper.formatData(examination.getDeadline(), "yyyy-MM-dd HH:mm") : "");
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                jsonObj.put("isclose", examination.getIsClose());
                if (!examination.hasExaminate(employee)) {
                    jsonObj.put("isComplete", LangHelper.getMessage(request, "4000_39"));    // 未完成
                } else {
                    ExaminationReport examinationReport = examination.lastExaminateReport(employee);
                    if (examinationReport != null) {
//						double aigo = examinationReport.getAllScore() > 0 ? examinationReport.getNowScore() / examinationReport.getAllScore() * 100 : 0;
                        if (examinationReport.getNowScore() >= examinationReport.getAllScore() * examination.getPassmark() / 100) {
                            jsonObj.put("isComplete", LangHelper.getMessage(request, "4000_38"));    // 已完成
                        } else {
                            jsonObj.put("isComplete", LangHelper.getMessage(request, "auto_1774"));    // 不合格
                        }
                    } else {
                        jsonObj.put("isComplete", LangHelper.getMessage(request, "auto_1775"));    // 待批阅
                    }
                }
                taskObj.put("jsonObj", jsonObj);
                taskArray.add(taskObj);
            }
            // 环节一：33.33%，环节二：0%
            if (round.isComplete(dao, employee)) {
                roundObj.put("isComplete", LangHelper.getMessage(request, "z_0056"));
            } else {
                if (workFlowInstance != null && workFlowInstance.getCurNode() != null && workFlowInstance.getCurNode().getId().equals(round.getId())) {
                    // 进行中或进度为0
                    roundObj.put("isComplete", LangHelper.getMessage(request, "auto_2077"));
                } else if (round.completeProcess(dao.getSession(), dao, employee) == 0) {
                    roundObj.put("isComplete", LangHelper.getMessage("auto_1202"));
                } else {
                    roundObj.put("isComplete", LangHelper.getMessage(request, "auto_2077"));
                }
            }
            roundObj.put("completeRate", taskList.size() > 0 ? df.format((double) completeTaskNum / taskList.size() * 100) : 0);
            roundObj.put("tasks", taskArray);
            roundArray.add(roundObj);
        }
        if (compProcess.getProcess(employee) == 0) {
            resultObj.put("isComplete", LangHelper.getMessage(request, "auto_1202"));    // 未开始
        } else if (compProcess.isComplete(dao, employee)) {
            resultObj.put("isComplete", LangHelper.getMessage(request, "z_0056"));    // 已完成
        } else {
            resultObj.put("isComplete", LangHelper.getMessage(request, "auto_2077"));    // 进行中
        }
        resultObj.put("workflows", roundArray);

        return resultObj;
    }

    /**
     * 竞赛进度总览
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getCompetitionStatistic(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        resultObj.put("id", compProcess.getId());
        resultObj.put("name", compProcess.getName());
        resultObj.put("type", compProcess.getType().getName());
        resultObj.put("startTime", compProcess.getStartTimeTamp());
        resultObj.put("endTime", compProcess.getEndTimeTamp());
        List<Employee> employeeList = compProcess.getEmployeeList(dao, true);
        resultObj.put("totalNum", employeeList.size());
        int joinNumber = compProcess.getParticipantSet() != null ? compProcess.getParticipantSet().size() : 0;
        resultObj.put("participateNum", joinNumber);
        resultObj.put("participateRate", !employeeList.isEmpty() ? df.format((double) joinNumber / employeeList.size() * 100) : 0);
        // 竞赛完成人数
        int completeNum = compProcess.getCompleteMemberSet(dao).size();
        resultObj.put("completeNum", completeNum);
        resultObj.put("completeRate", !employeeList.isEmpty() ? df.format((double) completeNum / employeeList.size() * 100) : 0);
        JSONArray roundArray = new JSONArray();
        for (StudyGroupsRound round : compProcess.getStudyGroupsRoundListInOrder()) {
            JSONObject roundObj = new JSONObject();
            roundObj.put("id",round.getId());
            roundObj.put("name", round.getName());
            // 该环节正在学习，curNode等于当前环节
            List<StudyGroupWorkFlowInstance> workflowList = dao.findByHQL("from StudyGroupWorkFlowInstance as E where E.curNode = \'" + round.getId() + "\'", StudyGroupWorkFlowInstance.class);
            // 该环节已学过，SGRoundRecord中有记录
            List<SGRoundRecord> roundRecordList = dao.findByHQL("select distinct employee from SGRoundRecord as E where E.round = \'" + round.getId() + "\'", SGRoundRecord.class);
            roundObj.put("enterNum", workflowList.size() + roundRecordList.size());
            roundObj.put("completeNum", round.getNumber(dao, employeeList).get("completeNum"));
            if (workflowList.size() + roundRecordList.size() == 0) {
                roundObj.put("completeRate", round.getNumber(dao, employeeList).get("completeNum") > 0 ? 100 : 0);
            } else if ((double) round.getNumber(dao, employeeList).get("completeNum") / (workflowList.size() + roundRecordList.size()) * 100 > 100) {    // int型会取整
                roundObj.put("completeRate", 100);
            } else {
                roundObj.put("completeRate", df.format((double) round.getNumber(dao, employeeList).get("completeNum") / (workflowList.size() + roundRecordList.size()) * 100));
            }
            JSONArray taskArray = new JSONArray();
            for (StudyGRTask task : round.getStudyGRTasksInOrder()) {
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
                taskObj.put("examId", task.getExamination().getId());
                taskArray.add(taskObj);
            }
            roundObj.put("tasks", taskArray);
            roundArray.add(roundObj);
        }
        resultObj.put("workflows", roundArray);

        return resultObj;
    }

    /**
     * 人员在竞赛中的成员id
     * @param employee 人员
     * @param compProcess 竞赛
     * @return
     */
    public String getMemberId(Employee employee, CompProcess compProcess) {
        String depId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
        String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
        List<MemberBasic> list = new ArrayList<MemberBasic>();
        Set<String> set = new HashSet<String>();
        String sqlstr = "from CompMember as Q where Q.owner.state = 1 and Q.owner.id =?0 and (Q.employee.id=?1 or Q.department.id=?2 or Q.quarters.id=?3)";
        List<CompMember> memberList = dao.findByHQL(dao.getSession(), sqlstr, CompMember.class, compProcess.getId(), employee.getId(), depId, quartersId);
        // 重复竞赛过滤
        for (CompMember member : memberList) {
            if (set.contains(member.getOwner().getId())) {
                continue;
            }
            // 若为部门、职位等成员对象，则成员创建时间与转岗时间对比
            if (!member.withinDate(employee)) {
                continue;
            }
            set.add(member.getOwner().getId());
            list.add(member);
        }

        return !list.isEmpty() ? list.get(0).getId() : "";
    }

    /**
     * 竞赛(单个)环节统计概况
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getSingleRoundStatistic(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        JSONArray data = new JSONArray();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        List<StudyGroupsRound> roundList = compProcess.getStudyGroupsRoundListInOrder();
        List<StudyGRTask> taskList = new ArrayList<>();
        StudyGroupsRound round = null;
        boolean singleFlag = false;
        if (StringUtils.isNotBlank(request.getParameter("roundId"))) {
            singleFlag = true;
            round = dao.findById(request.getParameter("roundId"), StudyGroupsRound.class);
            taskList = round.getStudyGRTasksInOrder();
        }
        List<Employee> employeeList = compProcess.getEmployeeList(dao, true);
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
        for (int i = startIndex; i < startIndex + rows && i < total; i++) {
            Employee employee = employeeList.get(i);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", employee.getId());
            jsonObject.put("code", employee.getCode());
            jsonObject.put("name", employee.getUserName());
            jsonObject.put("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
            jsonObject.put("quarters", employee.getQuarters() != null ? employee.getQuarters().getName() : "");
            JSONArray process = new JSONArray();
            if (singleFlag) {
                for (StudyGRTask task : taskList) {
                    if (task == null) {
                        continue;
                    }
                    JSONObject obj = new JSONObject();
                    // 成员id和课程id
                    obj.put("memberid", getMemberId(employee, compProcess));
                    obj.put("id", task.getExamination().getId());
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
            jsonObject.put("process", process);
            data.add(jsonObject);
        }
        resultObj.put("total", total);
        resultObj.put("data", data);

        return resultObj;
    }

    public Integer scoreRankingInner(HttpServletRequest request, List<DataRow> dataRowList) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        List<CompProcessMemberAnswer> memberAnswerList = compProcess.getCompMemberAnswerList();
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            memberAnswerList = memberAnswerList.stream().filter(x -> x.getEmployee().getName().contains(request.getParameter("name"))).collect(Collectors.toList());
        }
        if (StringUtils.isNotBlank(request.getParameter("depName"))) {
            memberAnswerList = memberAnswerList.stream().filter(x -> x.getEmployee().getDepartment().getName().contains(request.getParameter("depName"))).collect(Collectors.toList());
        }
        total = memberAnswerList.size();
        List<DataRow> tempList = new ArrayList<>();
        for (CompProcessMemberAnswer memberAnswer : memberAnswerList) {
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", memberAnswer.getEmployee().getId());
            dataRow.setValue("code", memberAnswer.getEmployee().getCode() != null ? memberAnswer.getEmployee().getCode() : "");
            dataRow.setValue("name", memberAnswer.getEmployee().getName() != null ? memberAnswer.getEmployee().getName() : "");
            dataRow.setValue("department", memberAnswer.getEmployee().getDepartment() != null ? memberAnswer.getEmployee().getDepartment().getName() : "");
            Set<SGRTaskRecord> answerSet = memberAnswer.getAnswerSet();
            Date overTime = TypeUtils.castToDate(0);
            double score = 0d;
            Set<String> examinationIdSet = new HashSet<>();
            for (SGRTaskRecord taskRecord : answerSet) {
                if (taskRecord.getOverTime().after(overTime)) {
                    overTime = taskRecord.getOverTime();
                }
                // 考试可能补考，计算同一个考试的最后一次成绩
                ExaminationReport examinationReport = taskRecord.getStudyGRTask().getExamination().lastExaminateReport(memberAnswer.getEmployee());
                if (examinationReport != null && !examinationIdSet.contains(taskRecord.getStudyGRTask().getExamination().getId())) {
                    score += Double.parseDouble(examinationReport.getScorePecent()) * taskRecord.getStudyGRTask().getWeight();
                    examinationIdSet.add(taskRecord.getStudyGRTask().getExamination().getId());
                }
            }
            dataRow.setValue("overTime", CommonHelper.formatData(overTime, "yyyy-MM-dd HH:mm:ss"));
            dataRow.setValue("score", score / 100);
            tempList.add(dataRow);
        }
        Comparator<DataRow> comparator = new Comparator<DataRow>() {
            @Override
            public int compare(DataRow o1, DataRow o2) {
                Double score1 = Double.parseDouble(o1.getValue("score").toString());
                Double score2 = Double.parseDouble(o2.getValue("score").toString());
                return score1.compareTo(score2);
            }
        };
        // 按照成绩降序排序
        tempList.sort(comparator.reversed());
        // 赋予排名
        int index = 0;
        Double lastScore = null;
        for (DataRow dataRow : tempList) {
            Double currentScore = Double.parseDouble(dataRow.getValue("score").toString());
            // 成绩相同排名并列
            if (lastScore == null || lastScore > currentScore) {
                lastScore = currentScore;
                index++;
            }
            dataRow.setValue("ranking", index);
        }
        // 分页
        for (int i = startIndex; i < startIndex + rows && i < total; i++) {
            dataRowList.add(tempList.get(i));
        }

        return total;
    }

    /**
     * 成绩排行
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject scoreRanking(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        List<DataRow> dataRowList = new ArrayList<>();
        int total = scoreRankingInner(request, dataRowList);
        for (DataRow dataRow : dataRowList) {
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 导出成绩排行
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public ResponseEntity<byte[]> exportScoreRanking(HttpServletRequest request) {
        List<DataRow> dataRowList = new ArrayList<>();
        scoreRankingInner(request, dataRowList);
        List<List<Object>> list = new ArrayList<>();
        for (DataRow dataRow : dataRowList) {
            List<Object> row = new ArrayList<>();
            row.add(dataRow.getValue("ranking") != null ? dataRow.getValue("ranking").toString() : "");    // 排名
            row.add(dataRow.getValue("code") != null ? dataRow.getValue("code").toString() : "");    // 人员编码
            row.add(dataRow.getValue("name") != null ? dataRow.getValue("name").toString() : "");    // 学员名称
            row.add(dataRow.getValue("department") != null ? dataRow.getValue("department").toString() : "");    // 部门
            row.add(dataRow.getValue("overTime") != null ? dataRow.getValue("overTime").toString() : "");    // 完成时间
            row.add(dataRow.getValue("score") != null ? dataRow.getValue("score").toString() : "");    // 分数
            list.add(row);
        }

        ServletContext servletContext = request.getServletContext();
        String templatePath = servletContext.getRealPath("/trainWeb/template/competition_score_rank_export_model" + CommonHelper.getModuleFileLanguageType(request) + ".xlsx");
        ResponseEntity<byte[]> response = null;
        try {
            response = CommonHelper.exportFile(templatePath, list, "competitionScoreRank.xlsx");
        } catch (IOException e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }

        return response;
    }

    /**
     * 试卷集合
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryPapers(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total = 0;

        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        total = compProcess.getExaminationPapers().size();
        List<DataRow> dataRowList = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (compProcess.getExaminationPapers().get(i) == null) {
                continue;
            }
            DataRow dataRow = dataTable.newRow();
            ExaminationPaper paper = compProcess.getExaminationPapers().get(i);
            dataRow.setValue("id", paper.getId());
            dataRow.setValue("name", paper.getName());
            dataRow.setValue("score", paper.getFixedAllScore() >= 0 ? (paper.getFixedAllScore() > 0 ? String.format("%.1f", paper.getFixedAllScore()) : "0") : "--");
            dataRow.setValue("type", paper.getTaskEnum().ordinal());
            dataRow.setValue("createBy", paper.getCreater() != null ? paper.getCreater().getName() : "");
            try {
                dataRow.setValue("createTime", paper.getCreateTime() != null ? CommonHelper.formatTimestamp(paper.getCreateTime(), "yyyy-MM-dd HH:mm:ss") : "");
            } catch (ParseException e) {
                e.printStackTrace();
            }
            int number = 0;
            if (paper.getTaskEnum().equals(Task_Enum.RANDOM)) {
                number = paper.getQuestionNumber(redisListUtil);
            } else {
                number = paper.getQuestions().size();
            }
            dataRow.setValue("number", number);
            dataRowList.add(dataRow);
        }
        String sidx = request.getParameter("sidx") != null ? request.getParameter("sidx") : "";
        String sord = request.getParameter("sord") != null ? request.getParameter("sord") : "";
        Comparator<DataRow> comparator = null;
        if (sidx.equals("name")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("name").toString().compareTo(o2.getValue("name").toString());
                }
            };
        }
        if (sidx.equals("type")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("type").toString().compareTo(o2.getValue("type").toString());
                }
            };
        }
        if (sidx.equals("number")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return Integer.valueOf(o1.getValue("number").toString()).compareTo(Integer.valueOf(o2.getValue("number").toString()));
                }
            };
        }
        if (sidx.equals("score")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    Double score1 = o1.getValue("score").toString().equals("--") ? 0 : Double.parseDouble(o1.getValue("score").toString());
                    Double score2 = o2.getValue("score").toString().equals("--") ? 0 : Double.parseDouble(o2.getValue("score").toString());
                    return score1.compareTo(score2);
                }
            };
        }
        if (sidx.equals("createBy")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("createBy").toString().compareTo(o2.getValue("createBy").toString());
                }
            };
        }
        if (sidx.equals("createTime")) {
            comparator = new Comparator<DataRow>() {
                @Override
                public int compare(DataRow o1, DataRow o2) {
                    return o1.getValue("createTime").toString().compareTo(o2.getValue("createTime").toString());
                }
            };
        }
        if (comparator != null) {
            if (sord.equals("desc")) {
                comparator = comparator.reversed();
            }
            dataRowList.sort(comparator);
        }
        for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
            dataTable.addRow(dataRowList.get(i));
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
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
     * 自动归一化
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject autoNormalization(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("id"), CompProcess.class);
        compProcess.autoNormalization();
        dao.saveOrUpdate(compProcess);

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 修改竞赛考试
     * 原先分别有基本信息和考试设置两个接口，而且字段对不上
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject updateExamination(HttpServletRequest request) {
    	CompProcess compProcess = dao.findById(request.getParameter("competitionId"), CompProcess.class);
        // 判断是否有学习记录
        if (compProcess.refHasRecords()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0060"));
        }
        Examination examination = dao.findById(request.getParameter("id"), Examination.class);
        StudyGRTask task = dao.findById(request.getParameter("taskId"), StudyGRTask.class);
        Session session = dao.getSession();
        try {
        	if (StringUtils.isNotBlank(request.getParameter("weight"))) {
                task.setWeight(Double.parseDouble(request.getParameter("weight")));
            } else {
                task.setWeight(0d);
            }
        	if (StringUtils.isNotBlank(request.getParameter("needsign"))) {
                task.setNeedSign(request.getParameter("needsign").equals("1"));
            }
        	
        	if (StringUtils.isNotBlank(request.getParameter("passType"))) {		        		
        		String finishType = request.getParameter("passType").equals("1") ? "1":"2"; 
        		task.setFinish(finishType);
            }
        	
            String paperId = request.getParameter("paperId");
            // 复制试卷
            if (StringUtils.isNotBlank(paperId) && !paperId.equals(examination.getPaper().getId())) {
                ExaminationPaper paper = dao.findById(request.getParameter("paperId"), ExaminationPaper.class);
                ExaminationPaper c_paper = paper.getClone(session, dao);
                List<Question> questionList = paper.getQuestions();
                List<Question> questionTempList = new ArrayList<>();
                for (Question question : questionList) {
                    Question c_question = question.cloneQuestion(session, dao, true);
                    questionTempList.add(c_question);
                }
                c_paper.setQuestions(questionTempList);
                c_paper.setExamination(examination);
                examination.setPaper(c_paper);
            }
            if (StringUtils.isNotBlank(request.getParameter("name"))) {
                examination.setName(request.getParameter("name"));
            }
            if (StringUtils.isNotBlank(request.getParameter("state"))) {
                examination.setAnswerState(AnswerState_enum.values()[Integer.parseInt(request.getParameter("state"))]);
            }
            if (StringUtils.isNotBlank(request.getParameter("profile"))) {
                examination.setProfile(request.getParameter("profile"));
            } else {
                examination.setProfile("");
            }
            if (StringUtils.isNotBlank(request.getParameter("examinationTime"))) {
                long examinationTime = Long.parseLong(request.getParameter("examinationTime")) * 60 * 1000;
                examination.setExaminationTime(examinationTime);
            } else {
                examination.setExaminationTime(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("passRate"))) {
                examination.setPassmark(Double.parseDouble(request.getParameter("passRate")));
            } else {
                examination.setPassmark(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("starttime"))) {
                examination.setStartTime(CommonHelper.Paser(request.getParameter("starttime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                examination.setStartTime(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("endtime"))) {
                examination.setDeadline(CommonHelper.Paser(request.getParameter("endtime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                examination.setDeadline(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("canlookscore"))) {
                examination.setCanlookscore(request.getParameter("canlookscore").equals("1"));
            }
            if (StringUtils.isNotBlank(request.getParameter("canlookscoreDate"))) {
                examination.setCanlookscoreDate(CommonHelper.PaserToTimestammp(request.getParameter("canlookscoreDate"), "yyyy-MM-dd HH:mm:ss"));;
            } else {
                examination.setCanlookscoreDate(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("canReCheck"))) {
                examination.setFixPermission(request.getParameter("canReCheck").equals("1"));
            }
            if (StringUtils.isNotBlank(request.getParameter("fixTime"))) {
                examination.setFixTime(Integer.parseInt(request.getParameter("fixTime")));
            } else {
                examination.setFixTime(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("canlookanswer"))) {
                examination.setCheckPermission(request.getParameter("canlookanswer").equals("1"));
            }
            if (StringUtils.isNotBlank(request.getParameter("forbidOper"))) {
                examination.setForbidOper(Boolean.parseBoolean(request.getParameter("forbidOper")));
            }
            if (StringUtils.isNotBlank(request.getParameter("paperRandom"))) {
                examination.setPaperRandom(Boolean.parseBoolean(request.getParameter("paperRandom")));
            }
            if (StringUtils.isNotBlank(request.getParameter("canSwitch"))) {
                examination.setSwitchPermission(request.getParameter("canSwitch").equals("1"));
            }
            if (StringUtils.isNotBlank(request.getParameter("switchTime"))) {
                examination.setSwitchTime(Integer.parseInt(request.getParameter("switchTime")));
            } else {
                examination.setSwitchTime(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("canCheckOnline"))) {
                examination.setCheckOnlinePermission(request.getParameter("canCheckOnline").equals("1"));
            }
            if (StringUtils.isNotBlank(request.getParameter("checkOnlineTime"))) {
                examination.setCheckOnlineTime(Integer.parseInt(request.getParameter("checkOnlineTime")));
            } else {
                examination.setCheckOnlineTime(0);
            }
            if (StringUtils.isNotBlank(request.getParameter("situation"))) {
                examination.setWorkSituation(request.getParameter("situation"));
            } else {
                examination.setWorkSituation("");
            }
            if (StringUtils.isNotBlank(request.getParameter("backCheck"))) {
                examination.setBackChackPermission(Boolean.parseBoolean(request.getParameter("backCheck")));
            }
            if(examination.getType() != null && examination.getType().getId() == null){
                CommTree rootType = dao.findById(session,"3",CommTree.class);
                examination.setType(rootType);            
            }
            if (StringUtils.isNotBlank(request.getParameter("openAI"))) {
                examination.setOpenAI(Boolean.parseBoolean(request.getParameter("openAI")));
            }
       
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        dao.update(examination);

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 删除竞赛试卷
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject deletePaper(HttpServletRequest request) {
        CompProcess compProcess = dao.findById(request.getParameter("ownerid"), CompProcess.class);
        JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
        for (int i = 0; i < ids.size(); ++i) {
            String id = ids.getString(i);
            for (StudyGRTask task : compProcess.getTaskSet()) {
                if (task.getExamination().getPaper().getCloneId().equals(id)) {
                    return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("auto_1738"));
                }
            }
            ExaminationPaper paper = examinationPaperDao.findById(id);
            if (compProcess != null) {
                // 删除竞赛题目管理中对应的题目
                for (Question paperQuestion : paper.getQuestions()) {
                    for (int j = compProcess.getQuestionList().size() - 1; j >= 0; j--) {
                        Question question = compProcess.getQuestionList().get(j);
                        // 参考clonePager2Competition方法，试卷中的题目来源是复制到竞赛题目列表中的题目
                        // 也就是说添加试卷时先将题目复制到竞赛的题目列表中，再从题目列表复制到添加的试卷中
                        if (StringUtils.isNotBlank(paperQuestion.getCloneSourceId()) && paperQuestion.getCloneSourceId().equals(question.getId())) {
                            question.setQuestionCommType(null);
                            question.setOwnerExamination(null);
                            compProcess.getQuestionList().remove(question);
                            dao.delete(question);
                        }
                    }
                }
                // 删除试卷中的题目
                for (int j = paper.getQuestions().size() - 1; j >= 0; j--) {
                    Question question = paper.getQuestions().get(j);
                    question.setQuestionCommType(null);
                    question.setOwnerExamination(null);
                    paper.getQuestions().remove(question);
                    dao.delete(question);
                }
                compProcess.getExaminationPapers().remove(paper);
            }
            // 删除试卷
            examinationPaperDao.delete(id);
        }
        // 删除缓存
        redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(), compProcess.getId() + "_getQuestionList"));
        String key = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, CompProcess.class.getSimpleName(),
                compProcess.getId() + "_querygetQuestionList");
        redisListUtil.delete(key);
        redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),
                "QuestionRepository" + "forCompetition" + compProcess.getId()));
        redisStringUtil.deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, Question.class.getName(),
                "QuestionRepository" + "forCompetition"));

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 竞赛是否复制完成
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject copyCompetitionComplete(HttpServletRequest request) {
        String id = request.getParameter("id");
        CompProcess compProcess = dao.findById(id, CompProcess.class);
        if (compProcess.getStudyGroupsRoundList() != null && !compProcess.getStudyGroupsRoundList().isEmpty()) {
            // 有环节默认竞赛复制完成
            redisStringUtil.delete("copyCompetition");
            return OperResult.CreateResult(OperResult.Success);
        }
        if (redisStringUtil.hasKey("copyCompetition") && redisStringUtil.get("copyCompetition").equals(id)) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0820"));
        }

        return OperResult.CreateResult(OperResult.Success);
    }
    
}
