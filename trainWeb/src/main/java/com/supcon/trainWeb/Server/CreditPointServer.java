package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.TypeUtils;
import com.supcon.Mediator.IMediator;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.DataTable;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.TableHelper;
import com.supcon.organizeEntity.Department;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeState;
import com.supcon.organizeEntity.Quarters;
import com.supcon.organizeWeb.dao.EmployeeDao;
import com.supcon.trainWeb.Entity.Answer;
import com.supcon.trainWeb.Entity.CreditPoint;
import com.supcon.trainWeb.Entity.CreditPointTask;
import com.supcon.trainWeb.Entity.CreditPointTaskAnswer;
import com.supcon.trainWeb.Entity.CreditPointTaskMember;
import com.supcon.trainWeb.Entity.CreditTaskMemberAnswer;
import com.supcon.trainWeb.Entity.QuestionnaireMemAsetsObj;
import com.supcon.trainWeb.Entity.QuestionnaireMemberAnswer;
import com.supcon.trainWeb.Entity.TrainBasic;
import com.supcon.trainWeb.Entity.TrainState;
import com.supcon.trainWeb.Entity.enumClass.CreditFinishType_enum;
import com.supcon.trainWeb.Entity.enumClass.CreditPointType_enum;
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

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CreditPointServer {

    private final Logger logger = LoggerFactory.getLogger(CreditPointServer.class);

    @Autowired
    private BaseDaoNoGenericsImp dao;
    @Autowired
    private TrainWebServer trainWebServer;
    @Autowired
    private IMediator iMediator;
    @Autowired
	private EmployeeDao employeeDao;
    /**
     * 添加或编辑积分
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addOrEditCreditPoint(HttpServletRequest request) {
        CreditPoint creditPoint = null;
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        if (StringUtils.isNotBlank(request.getParameter("id"))) {
            creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);
            dao.update(creditPoint);
        } else {
            creditPoint = new CreditPoint();
            creditPoint.setCode(GlobleCodeMsg.getInstance().getMaxCreditPointStr(dao, dao.getSession()));
            creditPoint.setCreater(employee);
            creditPoint.getAdminSet().add(employee);
            dao.save(creditPoint);
        }
        creditPoint.setCommonName(request.getParameter("name"));
        creditPoint.setProjectType(CreditPointType_enum.values()[Integer.parseInt(request.getParameter("type"))]);
        if (Boolean.parseBoolean(request.getParameter("isPublic"))) {
            if (creditPoint.getCreditTaskList().size() > 1) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0162"));
            }
        }
        creditPoint.setIsPublic(Boolean.parseBoolean(request.getParameter("isPublic")));
        creditPoint.setRemark(request.getParameter("remark"));
        if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
            try {
                creditPoint.setStartTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            creditPoint.setStartTimeTamp(null);
        }
        if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
            try {
                creditPoint.setEndTimeTamp(CommonHelper.PaserToTimestammp(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        } else {
            creditPoint.setEndTimeTamp(null);
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询积分
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCreditPoint(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        List<String> filterList = new ArrayList<>();
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.commonName like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("code"))) {
            filterList.add("E.code like \'%" + request.getParameter("code") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("type"))) {
            filterList.add("E.projectType = " + Integer.parseInt(request.getParameter("type")));
        }
        if (StringUtils.isNotBlank(request.getParameter("state")) && !request.getParameter("state").equals("-1")) {
            filterList.add("E.state = " + Integer.parseInt(request.getParameter("state")));
        }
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
                order = " order by E.code " + request.getParameter("sord");
            } else if (request.getParameter("sidx").equals("name")) {
                order = " order by E.name " + request.getParameter("sord");
            } else if (request.getParameter("sidx").equals("createTime")) {
                order = " order by E.createTime " + request.getParameter("sord");
            }
        }
        List<CreditPoint> creditPointList = dao.findByHQL("from CreditPoint as E" + TableHelper.buildfilter(filterList, true) + order, CreditPoint.class);
        resultObj.put("records", creditPointList.size());
        resultObj.put("total", creditPointList.size() / rows + 1);
        JSONArray data = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < creditPointList.size(); i++) {
            JSONObject jsonObject = creditPointList.get(i).getJSONData();
            data.add(jsonObject);
        }
        resultObj.put("data", data);

        return resultObj;
    }

    /**
     * 复制积分
     * @param request
     * @return
     * @throws Exception
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject copyCreditPoint(HttpServletRequest request) throws Exception {
        String id = request.getParameter("id");
        Boolean copyMember = request.getParameter("copyMember") != null && request.getParameter("copyMember").equals("checked");
        CreditPoint creditPoint = dao.findById(id, CreditPoint.class);
        if (request.getParameter("isPublic") != null && Boolean.parseBoolean(request.getParameter("isPublic"))) {
            // 公开积分
            if (creditPoint.getCreditTaskList().size() > 1) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0162"));
            }
        }
        CreditPoint c_creditPoint = creditPoint.copy(dao.getSession(), dao, copyMember);
        c_creditPoint.Update(request, null, dao);
        dao.save(c_creditPoint);
        JSONObject resultObj = new JSONObject();
        resultObj.put("creditPointId", c_creditPoint.getId());
        resultObj.put("fileUrl", "");

        return resultObj;
    }

    /**
     * 发布/停止
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject publishOrStop(HttpServletRequest request) {
        CreditPoint creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);
        // -1不做改变，0关闭，1发布
        String canReview = request.getParameter("canReview") != null ? request.getParameter("canReview") : "";
        if(StringUtils.isNotBlank(canReview)) {
            // 发布状态不做改变则不处理
            if(canReview.equals("-1") ||
                    (canReview.equals("0") && creditPoint.getState() == TrainState.nopublish ) ||
                    (canReview.equals("1") && creditPoint.getState() == TrainState.publish )) {
                return OperResult.CreateResult(OperResult.Success, creditPoint.getState().toString());
            }
        }
        if (creditPoint.getState() == TrainState.publish) {
            creditPoint.setState(TrainState.nopublish);
        } else {
            creditPoint.setState(TrainState.publish);
        }
        // 操作日志
        JSONArray logArray = new JSONArray();
        logArray.add("4000_43" + ":" + creditPoint.getCode());
        logArray.add("x_0125" + ":" + creditPoint.getName());
        if(creditPoint.getState() == TrainState.publish) {
            if(creditPoint.getCreditTaskList().isEmpty()) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0242"));
            }
//            String error = sGroup.checkTaskWithinTime(request);
//            if(!error.isEmpty()) {
//                return OperResult.CreateResult(OperResult.Failed, error);
//            }

            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0126", logArray.toJSONString());
//            JSONObject param1 = new JSONObject();
//            param1.put("id", creditGoods.getId());
//            param1.put("type", "publish");
//            TrainWebReportJobTask.getInstance().addEvent(dao.getSession(), WebReportEvent.STUDYGROUP_PUBLIC, param1);
        } else {
            this.trainWebServer.getMediator().addLog(GlobalInfo.getUserInfo(), "x_0127", logArray.toJSONString());
        }
        dao.update(creditPoint);

        return OperResult.CreateResult(OperResult.Success, creditPoint.getState().toString());
    }

    /**
     * 积分基本信息
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject basicInfo(HttpServletRequest request) {
        CreditPoint creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);

        return creditPoint.getJSONData();
    }

    /**
     * 添加积分规则
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addCreditPointTask(HttpServletRequest request) {
        if (StringUtils.isBlank(request.getParameter("name"))) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("y_0140") + LangHelper.getMessage("auto_1421"));
        }
        CreditPoint creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);
        if (creditPoint.getIsPublic() && !creditPoint.getCreditTaskList().isEmpty()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("x_0162"));
        }
        CreditPointTask creditPointTask = new CreditPointTask();
        try {
            creditPointTask.setId(UUID.randomUUID().toString());
            creditPointTask.setName(request.getParameter("name"));
            creditPointTask.setFinishType(CreditFinishType_enum.values()[Integer.parseInt(request.getParameter("finishType"))]);
            creditPointTask.setParticleCredit(Double.parseDouble(request.getParameter("particleCredit")));
            creditPointTask.setOvercomeCredit(Double.parseDouble(request.getParameter("overcomeCredit")));
            creditPointTask.setMaxCredit(Double.parseDouble(request.getParameter("maxCredit")));
            if (StringUtils.isNotBlank(request.getParameter("startTime")) && !request.getParameter("startTime").equals("null")) {
                creditPointTask.setStartTime(CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                creditPointTask.setStartTime(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("endTime")) && !request.getParameter("endTime").equals("null")) {
                creditPointTask.setEndTime(CommonHelper.Paser(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                creditPointTask.setEndTime(null);
            }
            creditPointTask.setCreateTime(CommonHelper.getDate(new Timestamp(System.currentTimeMillis()), "yyyy-MM-dd HH:mm:ss"));
            creditPointTask.setProfile(request.getParameter("profile"));
            creditPointTask.setOwner(creditPoint);
            if (StringUtils.isNotBlank(request.getParameter("trainBasicIds"))) {
            	// 关联任务集合
                JSONArray trainBasicIds = JSONArray.parseArray(request.getParameter("trainBasicIds"));
                for (int i = 0; i < trainBasicIds.size(); i++) {
                    String trainBasicId = trainBasicIds.getString(i);
                    TrainBasic trainBasic = dao.findById(trainBasicId, TrainBasic.class);
                    creditPointTask.getRefTrainSet().add(trainBasic);
                }
            }
            creditPoint.getCreditTaskList().add(creditPointTask);
            dao.save(creditPointTask);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return OperResult.CreateResult(OperResult.Failed, e.getMessage());
        }
        
        return OperResult.CreateResult(OperResult.Success, creditPointTask.getId());
    }

    /**
     * 编辑积分规则
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject editCreditPointTask(HttpServletRequest request) {
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        try {
//            Set<String> set = new HashSet<>();
//            // 原先的trainBasic集合
//            for (TrainBasic trainBasic : creditPointTask.getRefTrainSet()) {
//                set.add(trainBasic.getId());
//            }
            if (StringUtils.isNotBlank(request.getParameter("name"))) {
                creditPointTask.setName(request.getParameter("name"));
            }
            if (StringUtils.isNotBlank(request.getParameter("finishType")) ) {
                creditPointTask.setFinishType(CreditFinishType_enum.values()[Integer.parseInt(request.getParameter("finishType"))]);
            }
            if (StringUtils.isNotBlank(request.getParameter("trainBasicIds"))) {
                JSONArray trainBasicIds = JSONArray.parseArray(request.getParameter("trainBasicIds"));
                creditPointTask.setRefTrainSet(new HashSet<TrainBasic>());
                for (int i = 0; i < trainBasicIds.size(); i++) {
                	TrainBasic trainBasic = dao.findById(trainBasicIds.getString(i), TrainBasic.class);
                	creditPointTask.getRefTrainSet().add(trainBasic);
                }
            }
            if (StringUtils.isNotBlank(request.getParameter("particleCredit"))) {
                creditPointTask.setParticleCredit(Double.parseDouble(request.getParameter("particleCredit")));
            }
            if (StringUtils.isNotBlank(request.getParameter("overcomeCredit"))) {
                creditPointTask.setOvercomeCredit(Double.parseDouble(request.getParameter("overcomeCredit")));
            }
            if (StringUtils.isNotBlank(request.getParameter("maxCredit"))) {
                creditPointTask.setMaxCredit(Double.parseDouble(request.getParameter("maxCredit")));
            }
            if (StringUtils.isNotBlank(request.getParameter("startTime")) && !request.getParameter("startTime").equals("null")) {
                creditPointTask.setStartTime(CommonHelper.Paser(request.getParameter("startTime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                creditPointTask.setStartTime(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("endTime")) && !request.getParameter("endTime").equals("null")) {
                creditPointTask.setEndTime(CommonHelper.Paser(request.getParameter("endTime"), "yyyy-MM-dd HH:mm:ss"));
            } else {
                creditPointTask.setEndTime(null);
            }
            if (StringUtils.isNotBlank(request.getParameter("profile"))) {
                creditPointTask.setProfile(request.getParameter("profile"));
            }
            dao.update(creditPointTask);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return OperResult.CreateResult(OperResult.Failed, e.getMessage());
        }
        
        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询积分规则
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryCreditPointTask(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        List<String> filterList = new ArrayList<>();
        filterList.add("E.owner.id = \'" + request.getParameter("id") + "\'");
        if (StringUtils.isNotBlank(request.getParameter("name"))) {
            filterList.add("E.name like \'%" + request.getParameter("name") + "%\'");
        }
        if (StringUtils.isNotBlank(request.getParameter("finishType"))) {
            filterList.add("E.finishType = " + Integer.parseInt(request.getParameter("finishType")));
        }
        if (StringUtils.isNotBlank(request.getParameter("startTime"))) {
            filterList.add("E.startTime >= " + TypeUtils.castToDate(request.getParameter("startTime")));
        }
        if (StringUtils.isNotBlank(request.getParameter("endTime"))) {
            filterList.add("E.endTime <= " + TypeUtils.castToDate(request.getParameter("endTime")));
        }
        String order = "";
        if (StringUtils.isBlank(request.getParameter("sidx"))) {
            order = " order by E.createTime desc ";
        } else {
            if (request.getParameter("sidx").equals("name")) {
                order = " order by E.name " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("particleCredit")) {
                order = " order by E.particleCredit " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("overcomeCredit")) {
                order = " order by E.overcomeCredit " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("maxCredit")) {
                order = " order by E.maxCredit " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("finishType")) {
                order = " order by E.finishType " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("startTime")) {
                order = " order by E.startTime " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("endTime")) {
                order = " order by E.endTime " + request.getParameter("sord");
            }
            if (request.getParameter("sidx").equals("profile")) {
                order = " order by E.profile " + request.getParameter("sord");
            }
        }
        List<CreditPointTask> creditPointTaskList = dao.findByHQL(
                "from CreditPointTask as E " + TableHelper.buildfilter(filterList, true) + order, CreditPointTask.class);
        int total = creditPointTaskList.size();
        resultObj.put("records", total);
        resultObj.put("total", total / rows + 1);
        JSONArray data = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < creditPointTaskList.size(); i++) {
            JSONObject jsonObject = creditPointTaskList.get(i).getJsonData();
            data.add(jsonObject);
        }
        resultObj.put("data", data);

        return resultObj;
    }

    /**
     * 删除积分规则
     * @param request
     * @return
     */
    public JSONObject deleteCreditPointTask(HttpServletRequest request) {
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.getString(i);
                CreditPointTask creditPointTask = dao.findById(session, id, CreditPointTask.class);
                creditPointTask.forceDelete(session, dao, iMediator);
            }
            try {
                transaction.commit();
            } catch (Exception e) {
                transaction.rollback();
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
            return OperResult.CreateResult(OperResult.Failed);
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加积分规则成员
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember(HttpServletRequest request) {
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        if (creditPointTask.getOwner().getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        Set<String> existEmployeeIds = new HashSet<String>();
        List<CreditPointTaskMember> existTaskMemberList = creditPointTask.getTaskMemberList();
        for (CreditPointTaskMember taskMember : existTaskMemberList) {
            if (taskMember.getEmployee() != null) {
                existEmployeeIds.add(taskMember.getEmployee().getId());
            }
        }
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            if (existEmployeeIds.contains(data.getString("id"))) {
                continue;
            }
            CreditPointTaskMember creditPointTaskMember = new CreditPointTaskMember();
            creditPointTaskMember.setEmployee(dao.findById(data.getString("id"), Employee.class));
            creditPointTaskMember.setOwner(creditPointTask);
            dao.save(creditPointTaskMember);
            creditPointTask.getTaskMemberList().add(creditPointTaskMember);
            dao.update(creditPointTask);
        }
//        updateStudyGroupMember(dao.getSession(),studyGroup.getId());

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加积分规则成员——部门
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Department(HttpServletRequest request) {
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        if (creditPointTask.getOwner().getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        List<CreditPointTaskMember> existTaskMemberList = creditPointTask.getTaskMemberList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            // 过滤已经添加的人员
            boolean flag = false;
            for (int j = 0; j < existTaskMemberList.size(); j++) {
                CreditPointTaskMember taskMember = existTaskMemberList.get(j);
                if (taskMember.getDepartment() != null && taskMember.getDepartment().getId().equals(data.getString("id"))) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                continue;
            }

            CreditPointTaskMember creditPointTaskMember = new CreditPointTaskMember();
            Department department = dao.findById(data.getString("id"), Department.class);
            creditPointTaskMember.setDepartment(department);
            creditPointTaskMember.setOwner(creditPointTask);
            dao.save(creditPointTaskMember);
            creditPointTask.getTaskMemberList().add(creditPointTaskMember);
            dao.update(creditPointTask);
        }
//        updateStudyGroupMember(dao.getSession(),studyGroup.getId());

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 添加积分规则成员——职位
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject addMember_Quarters(HttpServletRequest request) {
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        if (creditPointTask.getOwner().getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        List<CreditPointTaskMember> existTaskMemberList = creditPointTask.getTaskMemberList();
        JSONArray datas = JSONArray.parseArray(request.getParameter("datas"));
        for (int i = 0; i < datas.size(); i++) {
            JSONObject data = datas.getJSONObject(i);
            // 过滤已经添加的人员
            boolean flag = false;
            for (int j = 0; j < existTaskMemberList.size(); j++) {
                CreditPointTaskMember taskMember = existTaskMemberList.get(j);
                if (taskMember.getQuarters() != null && taskMember.getQuarters().getId().equals(data.getString("id"))) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                continue;
            }

            CreditPointTaskMember creditPointTaskMember = new CreditPointTaskMember();
            Quarters quarters = dao.findById(data.getString("id"), Quarters.class);
            creditPointTaskMember.setQuarters(quarters);
            creditPointTaskMember.setOwner(creditPointTask);
            dao.save(creditPointTaskMember);
            creditPointTask.getTaskMemberList().add(creditPointTaskMember);
            dao.update(creditPointTask);
        }
//        updateStudyGroupMember(dao.getSession(),studyGroup.getId());

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 导入积分规则成员
     * @param request
     * @param employeeSet
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject importStudentsDataFile(HttpServletRequest request, Set<Employee> employeeSet) {
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        if (creditPointTask.getOwner().getIsClose()) {
            return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
        }
        Set<String> existEmployeeIds = new HashSet<String>();
        List<CreditPointTaskMember> existTaskMemberList = creditPointTask.getTaskMemberList();
        for (CreditPointTaskMember taskMember : existTaskMemberList) {
            if (taskMember.getEmployee() != null) {
                existEmployeeIds.add(taskMember.getEmployee().getId());
            }
        }

        for (Employee employee : employeeSet) {
            if (existEmployeeIds.contains(employee.getId())) {
                continue;
            }
            CreditPointTaskMember creditPointTaskMember = new CreditPointTaskMember();
            creditPointTaskMember.setEmployee(employee);
            creditPointTaskMember.setOwner(creditPointTask);
            dao.save(creditPointTaskMember);
            creditPointTask.getTaskMemberList().add(creditPointTaskMember);
            dao.update(creditPointTask);
        }
//        updateStudyGroupMember(dao.getSession(),studyGroup.getId());

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 查询积分规则成员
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
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        List<CreditPointTaskMember> taskMemberList = creditPointTask.getTaskMemberList().stream().filter(q -> name.isEmpty() || q.getName().contains(name)).collect(Collectors.toList());
        taskMemberList = taskMemberList.stream().filter(q -> q.getEmployee() == null || q.getEmployee().getnState().equals(EmployeeState.WORK)).collect(Collectors.toList());
        total = taskMemberList.size();

        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            DataRow dataRow = dataTable.newRow();
            CreditPointTaskMember taskMember = taskMemberList.get(i);
            dataRow.setValue("id", taskMember.getId());
            dataRow.setValue("eid", taskMember.getMemberIdInSystem());
            dataRow.setValue("ownerid", creditPointTask.getId());
            dataRow.setValue("type", taskMember.getTypeText());
            dataRow.setValue("name", taskMember.getName());
            if (taskMember.getCreatetime() != null) {
                dataRow.setValue("createtime", taskMember.getCreatetime().toString());
            }
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 删除积分规则成员
     * @param request
     * @return
     */
    public JSONObject deleteMember(HttpServletRequest request) {
        try (Session session = dao.openSession()) {
            Transaction transaction = session.beginTransaction();
            CreditPointTask creditPointTask = dao.findById(request.getParameter("ownerid"), CreditPointTask.class);
            if (creditPointTask.getOwner().getIsClose()) {
                return OperResult.CreateResult(OperResult.Failed, LangHelper.getMessage("l_0001"));
            }
            JSONArray ids = JSONArray.parseArray(request.getParameter("ids"));
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.getString(i);
                CreditPointTaskMember taskMember = dao.findById(session, id, CreditPointTaskMember.class);
                if (taskMember == null) {
                    taskMember = dao.findByPrimaryParamater(session,"from CreditPointTaskMember where employee.id=?0", CreditPointTaskMember.class, id);
                }
                List<Employee> employeeList = taskMember.getEmployeeList();
                for (Employee employee : employeeList) {
                    if (creditPointTask.getOwner().hasStudyRecords(employee)) {
                        String ename = employee.getCode() + ":" + employee.getName();
                        return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_2201") + "(" + ename + ")" + LangHelper.getMessage("x_0243"));
                    }
                }
                // 删除答案与目标用户等数据
                QuestionnaireMemAsetsObj qs = taskMember.getQuestionnaireMemberAnswerSetObj(dao, session);
                if(qs.getQuestionnaireMemberAnswerSet() != null) {
                    for(QuestionnaireMemberAnswer qanswer : qs.getQuestionnaireMemberAnswerSet()) {
                        if(qanswer.getAnswerList() != null) {
                            for(Answer answer : qanswer.getAnswerList()) {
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

                creditPointTask.getTaskMemberList().remove(taskMember);
                taskMember.setOwner(null);
                dao.delete(session, taskMember);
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
            return OperResult.onlyCreateResult(OperResult.Failed, LangHelper.getMessage("auto_681"));
        }

        return OperResult.CreateResult(OperResult.Success);
    }

    /**
     * 积分概况
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getGeneral(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        CreditPoint creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);
        if (creditPoint != null) {
            resultObj.put("studentNum", creditPoint.getEmployeeMemberList(dao, true).size());
            resultObj.put("creditPointNum", creditPoint.getCreditTaskList().size());
        } else {
            return OperResult.CreateResult(OperResult.Failed);
        }

        return resultObj;
    }

    /**
     * 学员统计
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getStudentStatistic(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);

        CreditPoint creditPoint = dao.findById(request.getParameter("id"), CreditPoint.class);
        List<Employee> employeeList = creditPoint.getEmployeeMemberList(dao, true);
        int total = employeeList.size();
        resultObj.put("records", total);
        resultObj.put("total", total / rows + 1);
        JSONArray data = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < total; i++) {
            JSONObject jsonObject = new JSONObject();
            Employee employee = employeeList.get(i);
            jsonObject.put("id", employee.getId());
            jsonObject.put("name", employee.getName());
            jsonObject.put("department", employee.getDepartment() != null ? employee.getDepartment().getName() : "");
            double acquireScore = 0;    //前部 累计积分
            double currentScore = 0;    // 当前周期的累积积分

            int completeNum = 0;    //参与学习次数
            List<CreditTaskMemberAnswer> creditTaskMemberAnswerList = dao.findByHQL(
                    "from CreditTaskMemberAnswer as E where E.creditPoint.id = \'" + creditPoint.getId() + "\' and E.employee.id = \'" + employee.getId() + "\'",
                    CreditTaskMemberAnswer.class
            );
            if (creditTaskMemberAnswerList.isEmpty()) {
            	jsonObject.put("acquireScore", 0);
            	jsonObject.put("currentScore", 0);
            	jsonObject.put("status", LangHelper.getMessage("auto_1202"));
            } else {
                CreditTaskMemberAnswer creditTaskMemberAnswer = creditTaskMemberAnswerList.get(0);
                for (CreditPointTaskAnswer creditPointTaskAnswer : creditTaskMemberAnswer.getCreditPointTaskAnswerSet()) {
                    acquireScore += creditPointTaskAnswer.getAcquireScore();
                    completeNum++;
                	boolean over =creditPointTaskAnswer.getCreditPointTask().finishInTaskTime(creditPointTaskAnswer.getOverTime());
                	if(over){
                		currentScore += creditPointTaskAnswer.getAcquireScore();
                	}
                    
                }
                jsonObject.put("status", creditPoint.hasCompleted(dao.getSession(), dao, employee) ?
                        LangHelper.getMessage("4000_38") : LangHelper.getMessage("auto_2077"));
            }
            jsonObject.put("acquireScore", acquireScore);
        	jsonObject.put("currentScore", currentScore);
            jsonObject.put("completeNum", completeNum);
            data.add(jsonObject);
        }
        resultObj.put("data", data);

        return resultObj;
    }

    /**
     * 积分规则指派学员查看详情
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject getTaskStudentDetail(HttpServletRequest request) {
        DataTable dataTable = TableHelper.CreateTable(request);
        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        int total;
        CreditPointTask creditPointTask = dao.findById(request.getParameter("id"), CreditPointTask.class);
        List<Employee> employeeList = new ArrayList<>();
        // 人员和成员的对应关系
        Map<String, CreditPointTaskMember> map = new HashMap<>();
        for (CreditPointTaskMember taskMember : creditPointTask.getTaskMemberList()) {
            for (Employee employee : taskMember.getEmployeeList()) {
                if (!map.containsKey(employee.getId())) {
                    // 记录人员最早加入时间
                    map.put(employee.getId(), taskMember);
                }
            }
            employeeList.addAll(taskMember.getEmployeeList());
        }
        employeeList = employeeList.stream().distinct().collect(Collectors.toList());
        if (StringUtils.isNotBlank(request.getParameter("filter_name"))) {
            employeeList = employeeList.stream().filter(x -> x.getName().contains(request.getParameter("filter_name"))).collect(Collectors.toList());
        }
        total = employeeList.size();
        for (int i = startIndex; i < (startIndex + rows) && i < total; i++) {
            DataRow dataRow = dataTable.newRow();
            dataRow.setValue("id", employeeList.get(i).getId());
            dataRow.setValue("name", employeeList.get(i).getName());
            if (map.get(employeeList.get(i).getId()) != null && map.get(employeeList.get(i).getId()).getCreatetime() != null) {
                try {
                    dataRow.setValue("createTime", CommonHelper.formatTimestamp(map.get(employeeList.get(i).getId()).getCreatetime(), "yyyy-MM-dd HH:mm:ss"));
                } catch (ParseException e) {
                    e.printStackTrace();
                    logger.error(e.getMessage());
                }
            } else {
                dataRow.setValue("createTime", "");
            }
            // 全部累积积分、当前周期累积积分、学习次数
            Double acquireScore = 0d;
            Double currentScore = 0d;
            Integer completeNum = 0;
            List<CreditTaskMemberAnswer> creditTaskMemberAnswerList = dao.findByHQL(
                    "from CreditTaskMemberAnswer as E where E.creditPoint.id = \'" + creditPointTask.getOwner().getId() + "\' and E.employee.id = \'" + employeeList.get(i).getId() + "\'",
                    CreditTaskMemberAnswer.class
            );
            if (creditTaskMemberAnswerList.isEmpty()) {
                dataRow.setValue("status", LangHelper.getMessage("auto_1202"));
            } else {
                for (CreditPointTaskAnswer creditPointTaskAnswer : creditTaskMemberAnswerList.get(0).getCreditPointTaskAnswerSet()) {
                    acquireScore += creditPointTaskAnswer.getAcquireScore();
                    completeNum++;
                    boolean over = creditPointTaskAnswer.getCreditPointTask().finishInTaskTime(creditPointTaskAnswer.getOverTime());
                    if (over) {
                        currentScore += creditPointTaskAnswer.getAcquireScore();
                    }
                }
                dataRow.setValue("status", creditPointTask.getOwner().hasCompleted(dao.getSession(), dao, employeeList.get(i)) ? LangHelper.getMessage("4000_38") : LangHelper.getMessage("auto_2077"));
            }
            dataRow.setValue("acquireScore", acquireScore);
            dataRow.setValue("currentScore", currentScore);
//            dataRow.setValue("status", !creditTaskMemberAnswerList.isEmpty() && creditPointTask.getOwner().hasCompleted(dao.getSession(), dao, creditTaskMemberAnswerList.get(0).getEmployee()) ? LangHelper.getMessage("4000_38") : LangHelper.getMessage("auto_2077"));
            dataRow.setValue("completeNum", completeNum);
            dataTable.addRow(dataRow);
        }

        return TableHelper.createJsonFromTable(request, dataTable, total);
    }

    /**
     * 我的积分
     * @param request
     * @return
     */
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.REPEATABLE_READ)
    public JSONObject queryMyCreditPoint(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        resultObj.put("totalCreditPoint", employee.getTotalCreditScore() != null ? employee.getTotalCreditScore() : 0);
        resultObj.put("totalTickets", employee.getTickets() != null ? employee.getTickets() : 0);
        // 存在并列数据
        List<Employee> employeeList = dao.findByHQL(
                "from Employee as E where (E.deleted is null or E.deleted = 0) and E.class = Employee group by E.totalCreditPoint order by E.totalCreditPoint desc",
                Employee.class
        );
        for (int i = 0; i < employeeList.size(); i++) {
            Employee emp = employeeList.get(i);
            if (emp.getId().equals(GlobalInfo.getUserInfo())) {
                resultObj.put("rank", i + 1);
                break;
            }
        }
        // 当月成长积分数组

        return resultObj;
    }

    
	public JSONObject queryMyCreditTasks(HttpServletRequest request) {

		Employee employee=employeeDao.findById(GlobalInfo.getUserInfo());
		
		String depId=employee.getDepartment()!=null?employee.getDepartment().getId():"-1";
		String quartersId=employee.getQuarters()!=null?employee.getQuarters().getId():"-1";
		Integer type = request.getParameter("type") != null ? Integer.parseInt(request.getParameter("type")) : -1;

		String start=request.getParameter("startTime");
		String end=request.getParameter("endTime");

		
        java.util.Date startTime=start==null||start.isEmpty()?TypeUtils.castToDate(0):TypeUtils.castToDate(start);
        java.util.Date endTime=end==null||end.isEmpty()?TypeUtils.castToDate("2999-12-29"):TypeUtils.castToDate(end);
        
        Timestamp stampStart= CommonHelper.converDate2TimeStamp(startTime, null);
        Timestamp stampEnd= CommonHelper.converDate2TimeStamp(endTime, null);
        
    	String order = "";

    	String sidx =StringUtils.isNotBlank(request.getParameter("sidx")) ? request.getParameter("sidx") : "createtime" ;
    	String sord =StringUtils.isNotBlank(request.getParameter("sord")) ? request.getParameter("sord") : "desc" ;
    	
		if (sidx.equals("createtime")) {
			order = " order by Q.createtime " + sord;
		}else 	if (sidx.equals("start")) {
			order = " order by Q.owner.startTime " +sord;
		}else 	if (sidx.equals("end")) {
			order = " order by Q.owner.endTime " + sord;
		}else {
			order = " order by Q. "+sidx+" " + sord;
		}
		
		
		Boolean calcDateConstraints = employee.getCalcDateConstraints();
		Timestamp departChangeTime= new Timestamp(employee.getDepartChangeTime());
		Timestamp guardChangeTime= new Timestamp(employee.getGuardChangeTime());
		
		
		String sqlstr = "from CreditPointTaskMember as Q where Q.owner.owner.state=1 and (Q.owner.owner.isClose is null or Q.owner.owner.isClose=0) and (Q.owner.owner.isPublic is null or Q.owner.owner.isPublic = 0 ) and (Q.employee.id=\'"+ employee.getId() +
				"\' or Q.department.id=\'" + depId + "\'  or Q.quarters.id=\'" + quartersId + "\' ) and ( Q.createtime>= \'"+stampStart+"\' and Q.createtime<=  \'"+stampEnd+"\'  ) "+order;
		if(!calcDateConstraints) {
			sqlstr = " from  CreditPointTaskMember as Q where Q.owner.owner.state=1 and (Q.owner.owner.isClose is null or Q.owner.owner.isClose=0) and (Q.owner.owner.isPublic is null or Q.owner.owner.isPublic=0 ) and ( Q.employee.id=\'"
					+ employee.getId() + "\' or (Q.department.id=\'" + depId + "\' and  \'"+departChangeTime+"\' <= Q.createtime)"
							+ " or ( Q.quarters.id=\'" + quartersId + "\' and \'"+guardChangeTime+"\' <= Q.createtime ) ) and ( Q.createtime>= \'"+stampStart+"\' and Q.createtime<=  \'"+stampEnd+"\'  ) "+order;
		}
		//根据积分规则下的成员，查询已经加入的积分任务      
        List<CreditPointTaskMember> creditPointTaskMembers = dao.findByHQL(dao.getSession(), sqlstr , CreditPointTaskMember.class);
        
        //查询所有公开的积分规则
        List<CreditPoint> publicCreditPointList = dao.findByHQL(dao.getSession(), "from CreditPoint as Q where Q.state=1 and Q.isPublic=1 and (Q.isClose is null or Q.isClose=0)" , CreditPoint.class);
        
        //记录用户参与学习的积分任务和积分规则集合
        Map<CreditPoint,Set<CreditPointTask>> cpMap = new HashMap<CreditPoint,Set<CreditPointTask>>();
        
        for(CreditPoint cp :  publicCreditPointList) {        	
        	cpMap.put(cp, new HashSet<CreditPointTask>(cp.getCreditTaskList()));
        }
        
        for(CreditPointTaskMember member : creditPointTaskMembers ) {
        	CreditPoint cpOnwer = member.getOwner().getOwner();
        	if(cpOnwer  != null) {
        		if(cpMap.containsKey(cpOnwer)) {
        			cpMap.get(cpOnwer).add(member.getOwner());
        		}else {
            		List<CreditPointTask> creditPointTasks = new ArrayList<CreditPointTask>();
            		creditPointTasks.add(member.getOwner());
        			cpMap.put(cpOnwer , new HashSet<CreditPointTask>(creditPointTasks));
        		}
         	} 
        }
        
        Map<CreditPoint, Set<CreditPointTask>> filteredMap = new HashMap<CreditPoint, Set<CreditPointTask>>();
        if(!type.equals("-1") && 0 <= type && type < CreditPointType_enum.values().length) {
        	filteredMap = cpMap.entrySet()
                    .stream()
                    .filter(entry -> entry.getKey().getProjectType().ordinal()  == type)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }else {
        	// 自定义Comparator来按照key的中类型的枚举值排序
            Comparator<CreditPoint> keyComparator = new Comparator<CreditPoint>() {
            	@Override
            	public int compare(CreditPoint s1, CreditPoint s2) {

            		if (s1.getProjectType().ordinal() != s2.getProjectType().ordinal()) {
            			return Integer.compare(s1.getProjectType().ordinal(), s2.getProjectType().ordinal());
            		} else {
            			// 如果枚举值相同，则比较创建时间以区分
                        return s2.getCreateTime().compareTo(s1.getCreateTime());
            		}            		
            		
            	}
            };

            // 使用TreeMap并传入自定义Comparator来排序
            filteredMap = new TreeMap<CreditPoint, Set<CreditPointTask>>(keyComparator);
            filteredMap.putAll(cpMap);
        	
        }        
		 
		JSONObject resultObj = new JSONObject();
		JSONArray studyArray = new JSONArray();
		
		int nStartIndex = ((Integer.parseInt(request.getParameter("page"))) - 1) * Integer.parseInt(request.getParameter("rows"));
		int nRowsCount = Integer.parseInt(request.getParameter("rows"));

		int ntotal = 0;
		for(CreditPoint cp : filteredMap.keySet()) {
			ntotal += filteredMap.get(cp).size();
		}
		
		for (int i = nStartIndex; (i < nStartIndex + nRowsCount) && i < ntotal; ++i){}
		
		int i = nStartIndex;
		
		for(CreditPoint cp : filteredMap.keySet()) {
			
			JSONObject temp = new JSONObject();
			/*
			 * 积分任务ID:projectId
			 * 积分任务类型projectType
			 * 积分任务是否公开isPublic
			 * 积分任务创建时间createTime
			 * 积分任务名称owner
			 * 
			 * 规则ID:id
			 * 规则名称name
			 * 规则完成周期finishType
			 * 关联任务集合refTrainBasic:[{id,code,name,startTime,endTime,type}]
			 * 参与积分particleCredit
			 * 完成积分overcomeCredit
			 * 积分上限maxCredit
			 * 开始时间startTime
			 * 结束时间endTime
			 * 创建时间createTime
			 * 获取积分acquireCredit
			 * */
			temp.put("projectId",cp.getId());
			temp.put("projectType",cp.getProjectType().getState());
			temp.put("isPublic",cp.getIsPublic());
			temp.put("createTime",  CommonHelper.formatData(cp.getCreateTime(), "yyyy-MM-dd"));
			
			
			Set<CreditPointTask> taskList = filteredMap.get(cp);
			
			for(CreditPointTask task : taskList) {
				if((i < nStartIndex + nRowsCount) && i < ntotal) {
					JSONObject taskTemp = (JSONObject) temp.clone();
					
					task.getJsonData(taskTemp,false);	
					taskTemp.put("acquireCredit", task.getAcquireCredit(dao,dao.getSession(),employee,null));
					studyArray.add(taskTemp);
					i++;
				}else {
					break;
				}
			}
			
			if((i > nStartIndex + nRowsCount) || i >= ntotal) {
				break;
			}
	    	
		}
	 

		resultObj.put("page", request.getParameter("page"));//页码
		resultObj.put("records", ntotal);//总数
		resultObj.put("total", Math.ceil(ntotal * 1.0 / nRowsCount));    // 页数
 		resultObj.put("data", studyArray);
 		 
		return resultObj;
	}

	public JSONObject queryMyCreditRecords(HttpServletRequest request) {
		
		Calendar calendar = Calendar.getInstance();
		Date currentTime = new Date();
		calendar.setTime(currentTime);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		
		calendar.add(Calendar.DAY_OF_MONTH, -30);
		Timestamp thirtyDaysAgo = CommonHelper.converDate2TimeStamp(calendar.getTime(), null);
		Employee employee = employeeDao.findById( GlobalInfo.getUserInfo());
		
		List<CreditPointTaskAnswer> creditPointTaskAnswerList = dao.findByHQL("from CreditPointTaskAnswer as E where  E.creditTaskMemberAnswer.employee.id = \'" + employee.getId() + "\'"
				+ "and  E.overTime >= \'"+thirtyDaysAgo+"\'",CreditPointTaskAnswer.class);
		Map<String,Double> dataMap = new HashMap<String,Double>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		for(CreditPointTaskAnswer answer : creditPointTaskAnswerList) {
			String currentDate = sdf.format(answer.getOverTime());
			Double dbCredit = 0d;
			if(dataMap.containsKey(currentDate)) {
				dbCredit = dataMap.get(currentDate);
			}
			dbCredit += answer.getAcquireScore();
			dataMap.put(currentDate, dbCredit);
		}
		
		 // 对map的键进行排序
        Map<String, Double> sortedMap = dataMap.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (oldValue, newValue) -> oldValue, LinkedHashMap::new));

        JSONArray jsonArray = new JSONArray();

        // 将排序后的键值对放入JSONArray中
        for (Map.Entry<String, Double> entry : sortedMap.entrySet()) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("key", entry.getKey());
            jsonObject.put("value", entry.getValue());
            jsonArray.add(jsonObject);
        }

        JSONObject data = new JSONObject();
        data.put("data", jsonArray);
		return data;
	}

	public JSONObject queryCreditRankData(HttpServletRequest request) {

		List<String> oFitlerList = new ArrayList<String>();
		oFitlerList.add("(E.deleted = 0 or E.deleted is null)");
		oFitlerList.add("E.department is not null");
		oFitlerList.add("E.totalCreditScore is not null");
		oFitlerList.add("E.totalCreditScore > 0");
		String order = " order by E.totalCreditScore desc ";


		Boolean self =Boolean.parseBoolean(request.getParameter("self"));//是否查询自己的排行
		Employee user = employeeDao.findById(GlobalInfo.getUserInfo());

		List<Employee> oEmployeeList = employeeDao.findByHQL("from Employee as E " + TableHelper.buildfilter(oFitlerList, true) + order);

		JSONObject data = new JSONObject();
		JSONArray jsonArray = new JSONArray();

		Double lastCredit = null;
		Integer currentRank = 1;

		for (Employee emp : oEmployeeList) {

			Double currentCredit = emp.getTotalCreditScore();

			if(lastCredit != null && currentCredit <  lastCredit){
				currentRank++;
			}else{
				lastCredit = currentCredit;
			}		

			if(self && emp.equals(user) ){
				jsonArray = new JSONArray();
				JSONObject json=new JSONObject();
				json.put("rank", currentRank);
				json.put("totalCredit", currentCredit);
				json.put("totalTickets", emp.getTickets());
				data.put("data", json);
				return data;
			}

			JSONObject json=new JSONObject();
			json.put("rank", currentRank);
			json.put("empName", emp.getName());
			json.put("empCode", emp.getCode());
			json.put("totalCredit", currentCredit);
			json.put("totalTickets", emp.getTickets());

			if(emp.getQuarters() != null) {//职位
				json.put("quartCode", emp.getQuarters().getCode());
				json.put("quartName", emp.getQuarters().getName());
			}
			if(emp.getDepartment() != null) {//部门
				json.put("departCode", emp.getDepartment().getCode());
				json.put("departName", emp.getDepartment().getName());
			}
			jsonArray.add(json);
			
			//只统计前100名
			if(currentRank > 100){
				break;
			}
			
		}

		if(self ){
			jsonArray = new JSONArray();
			JSONObject json=new JSONObject();
			json.put("rank", "--");
			json.put("totalCredit", user.getTotalCreditScore());
			json.put("totalTickets", user.getTickets());
			data.put("data", json);
		}else{
			data.put("data", jsonArray);
		}

		return data;
	}

	public JSONObject queryMyCreditRecordsDetail(HttpServletRequest request) {
		
 		String queryDate = request.getParameter("date");
		
		if(StringUtils.isBlank(queryDate)){//默认查询今日的积累积分
			Date currentTime = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			queryDate  = sdf.format(currentTime);
		}
		
 		Date specifiedTime;
		try {
			specifiedTime = CommonHelper.Paser(queryDate, "yyyy-MM-dd");
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return new JSONObject();
		}

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(specifiedTime);

		// 设置时间为当天的0点时间
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
 		Timestamp zeroTime = CommonHelper.converDate2TimeStamp(calendar.getTime(), null);
		// 设置时间为当天的24点时间
 		calendar.add(Calendar.DAY_OF_MONTH, 1); // 增加一天
 		calendar.set(Calendar.HOUR_OF_DAY, 0);
 		calendar.set(Calendar.MINUTE, 0);
 		calendar.set(Calendar.SECOND, 0);
 		calendar.set(Calendar.MILLISECOND, 0);
 		Timestamp nextDayZeroTime = CommonHelper.converDate2TimeStamp(calendar.getTime(), null);
 		Employee employee = employeeDao.findById( GlobalInfo.getUserInfo());

 		List<String> oFitlerList = new ArrayList<String>();
 		oFitlerList.add(" E.creditTaskMemberAnswer.employee.id = \'" + employee.getId() + "\' ");
 		oFitlerList.add(" E.overTime >= \'"+zeroTime+"\' ");
		oFitlerList.add("  E.overTime < \'"+nextDayZeroTime+"\'");
		
 		if( StringUtils.isNotBlank(request.getParameter("type")) &&  !request.getParameter("type").equals("-1") ){
 			oFitlerList.add("E.creditPointTask.owner.projectType = \'"+request.getParameter("type")+"\' ");
 		}
 		
 		String order =" order by  E.overTime desc ";
		
		List<CreditPointTaskAnswer> creditPointTaskAnswerList = dao.findByHQL("from CreditPointTaskAnswer as E "+TableHelper.buildfilter(oFitlerList, true)+order,CreditPointTaskAnswer.class);

		JSONArray jsonArray = new JSONArray();
 
		Double totalCredit =  0d;
		
		for(CreditPointTaskAnswer answer : creditPointTaskAnswerList) {
			totalCredit += answer.getAcquireScore();
			JSONObject obj = answer.getJSONData();
			jsonArray.add(obj);
		}

		JSONObject data = new JSONObject();
		data.put("dailyTotal", totalCredit);
		data.put("data", jsonArray);
		return data;
	
	}

}
