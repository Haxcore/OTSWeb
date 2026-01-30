package com.supcon.trainWeb.Server;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.TableHelper;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.PendingTableItem;
import com.supcon.trainWeb.Dao.ExaminationDao;
import com.supcon.trainWeb.Entity.Course;
import com.supcon.trainWeb.Entity.CourseMember;
import com.supcon.trainWeb.Entity.Examination;
import com.supcon.trainWeb.Entity.ExaminationPaper;
import com.supcon.trainWeb.Entity.Questionnaire;
import com.supcon.trainWeb.Entity.QuestionnaireMember;
import com.supcon.trainWeb.Entity.StudyGroup;
import com.supcon.trainWeb.Entity.StudyGroupMember;
import com.supcon.trainWeb.Entity.TechTalentPlan;
import com.supcon.trainWeb.Entity.TechTalentPlanMember;
import com.supcon.trainWeb.Entity.TrainClass;
import com.supcon.trainWeb.Entity.TrainClassMember;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author lijiaxin
 * @date 2024年3月7日
 * 站内信消息中心
 */
@Component
public class MessageCenterServer {

    private final Logger logger = LoggerFactory.getLogger(MessageCenterServer.class);

    @Autowired
    public BaseDaoNoGenericsImp dao;
    @Resource(name = "examinationHibernateDao")
    private ExaminationDao examinationDao;
    @Autowired
    private RedisStringUtil redisStringUtil;

    /**
     * 消息通知数量
     * @return
     */
    public JSONObject getMessageCount() {
        JSONObject resultObj = new JSONObject();

        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        if(employee == null) {
        	return resultObj;
        }
        String departmentId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
        String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
        Boolean calcDateConstraints = employee.getCalcDateConstraints();
        Timestamp departChangeTime = new Timestamp(employee.getDepartChangeTime());
        Timestamp quartersChangeTime = new Timestamp(employee.getGuardChangeTime());
//        JSONObject workUpcomingList = getWorkUpcomingList(employee);
        // 或许更快
        JSONObject workUpcomingObj = getWorkUpcomingNum(employee);
        resultObj.put("dayUpcoming", workUpcomingObj.getInteger("dayNum"));
        resultObj.put("weekUpcoming", workUpcomingObj.getInteger("weekNum"));
        resultObj.put("monthUpcoming", workUpcomingObj.getInteger("monthNum"));
        resultObj.put("allUpcoming", workUpcomingObj.getInteger("totalNum"));
        // 课程、考试、问卷、班级、学习项目、培训计划
        resultObj.put("courseUpcoming", getCourseUpcoming(employee, departmentId, quartersId, calcDateConstraints, departChangeTime, quartersChangeTime).size());
        resultObj.put("examinationUpcoming", getExaminationUpcoming(employee, departmentId, quartersId).size());
        resultObj.put("questionnaireUpcoming", getQuestionnaireUpcoming(employee, departmentId, quartersId).size());
        resultObj.put("trainClassUpcoming", getTrainClassUpcoming(employee, departmentId, quartersId).size());
        resultObj.put("studyGroupUpcoming", getStudyGroupUpcoming(employee, departmentId, quartersId).size());
        resultObj.put("techTalentPlanUpcoming", getTechTalentPlanUpcoming(employee, departmentId, quartersId).size());

        return resultObj;
    }

    /**
     * 消息通知列表
     * @param request
     * @return
     */
    public JSONObject getMessageList(HttpServletRequest request) {
        JSONObject resultObj = new JSONObject();

        int startIndex = TableHelper.parseStartIndex(request);
        int rows = TableHelper.parseRows(request);
        String type = request.getParameter("type");    // 消息通知类型
        Employee employee = dao.findById(GlobalInfo.getUserInfo(), Employee.class);
        String departmentId = employee.getDepartment() != null ? employee.getDepartment().getId() : "-1";
        String quartersId = employee.getQuarters() != null ? employee.getQuarters().getId() : "-1";
        Boolean calcDateConstraints = employee.getCalcDateConstraints();
        Timestamp departChangeTime = new Timestamp(employee.getDepartChangeTime());
        Timestamp quartersChangeTime = new Timestamp(employee.getGuardChangeTime());
        JSONObject workUpcomingList = getWorkUpcomingList(employee);
        JSONArray jsonArray = new JSONArray();
        switch (type) {
            case "dayUpcoming": {
                jsonArray = workUpcomingList.getJSONArray("dayPendingTableArray");
                break;
            }
            case "weekUpcoming": {
                jsonArray = workUpcomingList.getJSONArray("weekPendingTableArray");
                break;
            }
            case "monthUpcoming": {
                jsonArray = workUpcomingList.getJSONArray("monthPendingTableArray");
                break;
            }
            case "allUpcoming": {
                jsonArray = workUpcomingList.getJSONArray("allPendingTableArray");
                break;
            }
            case "courseUpcoming": {
                jsonArray = getCourseUpcoming(employee, departmentId, quartersId, calcDateConstraints, departChangeTime, quartersChangeTime);
                break;
            }
            case "examinationUpcoming": {
                jsonArray = getExaminationUpcoming(employee, departmentId, quartersId);
                break;
            }
            case "questionnaireUpcoming": {
                jsonArray = getQuestionnaireUpcoming(employee, departmentId, quartersId);
                break;
            }
            case "trainClassUpcoming": {
                jsonArray = getTrainClassUpcoming(employee, departmentId, quartersId);
                break;
            }
            case "studyGroupUpcoming": {
                jsonArray = getStudyGroupUpcoming(employee, departmentId, quartersId);
                break;
            }
            case "techTalentPlanUpcoming": {
                jsonArray = getTechTalentPlanUpcoming(employee, departmentId, quartersId);
                break;
            }
            default: break;
        }
        resultObj.put("total", jsonArray.size());
        // 分页
        JSONArray tempArray = new JSONArray();
        for (int i = startIndex; (i < startIndex + rows) && i < jsonArray.size(); i++) {
            tempArray.add(jsonArray.getJSONObject(i));
        }
        resultObj.put("data", tempArray);

        return resultObj;
    }

    /**
     * 工作待办数量
     * @param employee
     * @return
     */
    public JSONObject getWorkUpcomingNum(Employee employee) {
        Timestamp now = CommonHelper.getZeroTimeStamp(0);    // 当前时间零点零分零秒时间戳
        Timestamp dayb7 = CommonHelper.getZeroTimeStamp(7 - 1);    // 7天前的时间零点零分零秒时间戳
        Timestamp dayb30 = CommonHelper.getZeroTimeStamp(30 - 1);    // 30天前的时间零点零分零秒时间戳
        JSONObject resultObj = new JSONObject();
        int dayNum = 0;    // 今日待办数
        int weekNum = 0;    // 一周待办数
        int monthNum = 0;    // 一月待办数
        int totalNum = 0;    // 全部待办数
        for (PendingTableItem item : employee.getPendingSet(dao, null).values()) {
            totalNum++;
            if (item.getAchieveTime().after(now)) {
                dayNum++;
                weekNum++;
                monthNum++;
            } else if (item.getAchieveTime().after(dayb7)) {
                weekNum++;
                monthNum++;
            } else if (item.getAchieveTime().after(dayb30)) {
                monthNum++;
            }
        }
        resultObj.put("dayNum", dayNum);
        resultObj.put("weekNum", weekNum);
        resultObj.put("monthNum", monthNum);
        resultObj.put("totalNum", totalNum);

        return resultObj;
    }

    /**
     * 构造工作待办json对象
     * @param pendingTableItemList
     * @return
     */
    public JSONArray buildPendingTableArray(List<PendingTableItem> pendingTableItemList) {
        JSONArray jsonArray = new JSONArray();
        for (PendingTableItem pendingTableItem : pendingTableItemList) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("id", pendingTableItem.getTable().getId());
            jsonObject.put("class", pendingTableItem.getTable().getShowname());
            jsonObject.put("pendingName", LangHelper.getMessage(pendingTableItem.getTable().getShowname()));
            if (StringUtils.isNotBlank(pendingTableItem.getTable().getCreateTableEmployeeID())) {
                jsonObject.put("postUsername", dao.findById(pendingTableItem.getTable().getCreateTableEmployeeID(), Employee.class).getName());
            }
            jsonObject.put("createTime", CommonHelper.formatData(new Date(pendingTableItem.getAchieveTime().getTime()), "yyyy-MM-dd HH:mm:ss"));
            jsonArray.add(jsonObject);
        }

        return jsonArray;
    }

    /**
     * 工作待办列表
     * @param employee
     * @return
     */
    public JSONObject getWorkUpcomingList(Employee employee) {
        Timestamp current = new Timestamp(System.currentTimeMillis());    // 当前时间
        Timestamp now = CommonHelper.getZeroTimeStamp(0);    // 当前时间零点零分零秒时间戳
        Timestamp dayb7 = CommonHelper.getZeroTimeStamp(7 - 1);    // 7天前的时间零点零分零秒时间戳
        Timestamp dayb30 = CommonHelper.getZeroTimeStamp(30 - 1);    // 30天前的时间零点零分零秒时间戳
        JSONObject resultObj = new JSONObject();
        String order = " order by P.achieveTime desc";
        List<PendingTableItem> dayPendingTableList = dao.findByHQL("from PendingTableItem as P where P.achieveTime between \'" + now + "\' and \'" + current + "\' " +
                "and P.pendingEmployee is not null and P.pendingEmployee.id = \'" + employee.getId() + "\'" + order, PendingTableItem.class);
        List<PendingTableItem> weekPendingTableList = dao.findByHQL("from PendingTableItem as P where P.achieveTime between \'" + dayb7 + "\' and \'" + current + "\' " +
                "and P.pendingEmployee is not null and P.pendingEmployee.id = \'" + employee.getId() + "\'" + order, PendingTableItem.class);
        List<PendingTableItem> monthPendingTableList = dao.findByHQL("from PendingTableItem as P where P.achieveTime between \'" + dayb30 + "\' and \'" + current + "\' " +
                "and P.pendingEmployee is not null and P.pendingEmployee.id = \'" + employee.getId() + "\'" + order, PendingTableItem.class);
        List<PendingTableItem> allPendingTableList = dao.findByHQL("from PendingTableItem as P where P.pendingEmployee is not null " +
                "and P.pendingEmployee.id = \'" + employee.getId() + "\'" + order, PendingTableItem.class);
        resultObj.put("dayPendingTableArray", buildPendingTableArray(dayPendingTableList));
        resultObj.put("weekPendingTableArray", buildPendingTableArray(weekPendingTableList));
        resultObj.put("monthPendingTableArray", buildPendingTableArray(monthPendingTableList));
        resultObj.put("allPendingTableArray", buildPendingTableArray(allPendingTableList));

        return resultObj;
    }

    /**
     * 课程待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @param calcDateConstraints
     * @param departChangeTime
     * @param quartersChangeTime
     * @return
     */
    public JSONArray getCourseUpcoming(Employee employee, String departmentId, String quartersId,
                                       Boolean calcDateConstraints, Timestamp departChangeTime, Timestamp quartersChangeTime) {
        JSONArray courseArray = new JSONArray();    // 待办列表
        String courseSql = "from CourseMember as Q where Q.owner.state = 1 and (Q.employee.id = \'" + employee.getId() +
                "\' or Q.department.id = \'" + departmentId + "\' or Q.quarters.id = \'" + quartersId + "\') order by Q.createtime desc";
        if (!calcDateConstraints) {
            courseSql = "from CourseMember as Q where Q.owner.state = 1 and (Q.employee.id = \'" + employee.getId() +
                    "\' or (Q.department.id = \'" + departmentId + "\' and \'" + departChangeTime + "\' <= Q.createtime)" +
                    " or (Q.quarters.id = \'" + quartersId + "\' and \'" + quartersChangeTime + "\' <= Q.createtime)) order by Q.createtime desc";
        }
        List<CourseMember> courseMemberList = dao.findByHQL(courseSql, CourseMember.class);
        // 重复课程过滤
        List<CourseMember> repeatedCourseList = new ArrayList<>();
        Set<String> courseSet = new HashSet<>();
        for (CourseMember courseMember : courseMemberList) {
            if (courseSet.contains(courseMember.getOwner().getId())) {
                continue;
            }
            courseSet.add(courseMember.getOwner().getId());
            repeatedCourseList.add(courseMember);
        }
        courseMemberList = repeatedCourseList;
        for (int i = 0; i < courseMemberList.size(); ++i) {
            Course course = courseMemberList.get(i).getOwner();
            // 判断当前时间是否有效，同时没有未完成的任务
            try {
                if (course.getIsClose() || !course.isWithinTimeFrame() || course.getProcess(employee) == 100) {
                    continue;
                }
            } catch (ParseException e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("year", CommonHelper.formatData(courseMemberList.get(i).getCreatetime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(courseMemberList.get(i).getCreatetime(), "MM-dd"));
            jsonObject.put("id", course.getId());
            jsonObject.put("CourseMemberid", courseMemberList.get(i).getId());
            jsonObject.put("title", course.getName());
            jsonObject.put("start", course.getStartTime() == null ? "" : course.getStartTime().toString());
            jsonObject.put("end", course.getEndTime() == null ? "" : course.getEndTime().toString());
            jsonObject.put("remark", course.getRemark() != null ? course.getRemark() : "");
            jsonObject.put("joinTime", CommonHelper.formatData(courseMemberList.get(i).getCreatetime(), "yyyy-MM-dd"));
            // temp.put("hasAnswer", courseMemberList.get(i).getAnswerList().size() > 0 ?"1":"0" );
            // 课程图像
            if (course.getImgServerPath() != null) {
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), course.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            // 判断当前距离课程的开始时间是否只有一天
            if(course.getStartTime() != null){
                long diff = course.getStartTime().getTime() - System.currentTimeMillis();
                jsonObject.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
            } else {
                jsonObject.put("onlyoneDay", false);
            }
            courseArray.add(jsonObject);
        }

        return courseArray;
    }

    /**
     * 考试待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @return
     */
    public JSONArray getExaminationUpcoming(Employee employee, String departmentId, String quartersId) {
        JSONArray examinationArray = new JSONArray();
        List<Examination> examinationList = examinationDao.queryUserExaminations(employee.getId(),
                StringUtils.isNotBlank(departmentId) ? departmentId : null,
                StringUtils.isNotBlank(quartersId) ? quartersId : null);
        // 最后查询考试要更新缓存
        for (Examination examination : examinationList) {
            if(examination.getPaper() == null) {
                continue;
            }
            ExaminationPaper examinationPaper = examination.getPaper();
            // 根据时间、是否有考试和是否允许补考来判断待办类型，忽略是否允许补考
            if (examination.getIsClose() || examination.hasExaminate(employee) || !examination.canExaminate(redisStringUtil, employee, true)) {
                continue;
            }
            JSONObject jsonObject = new JSONObject();
//            if (examination.hasExaminate(employee)) {
//                jsonObject.put("hasExaminate", "1");
//                String queryEmployeeLastReport = RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
//                        Examination.class.getSimpleName() + "_ExaminationReportList_queryEmployeeLastReport", examination.getId() + employee.getId());
//                redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
//                        Examination.class.getSimpleName() + "_ExaminationReportList", examination.getId() + employee.getId()), queryEmployeeLastReport);
//                redisStringUtil.createRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB,
//                        Examination.class.getSimpleName(), examination.getId()), queryEmployeeLastReport);
//                JSONObject tt = JSONObject.parseObject(redisStringUtil.get(queryEmployeeLastReport, RedisStringUtil.ONEDAY, (dao) -> {
//                    ExaminationReport examinationReport = examination.lastExaminateReport(employee);
//                    JSONObject t = new JSONObject();
//                    if (examinationReport != null) {
//                        double aigo = examinationReport.getAllScore() > 0
//                                ? examinationReport.getNowScore() / examinationReport.getAllScore() * 100
//                                : 0;
//                        t.put("lastExaminateScore", examinationReport.getNowScore());
//                        if (aigo >= examination.getPassmark()) {
//                            t.put("ExaminateState", LangHelper.getMessage("auto_1773"));
//                            t.put("pass", "1");
//                        } else {
//                            t.put("pass", "0");
//                            t.put("ExaminateState", LangHelper.getMessage("auto_1774"));
//                        }
//                        t.put("lastExaminateScoreaigo", aigo);
//                    } else {
//                        t.put("ExaminateState", LangHelper.getMessage("auto_1775"));
//                        t.put("lastExaminateScore", 0);
//                    }
//                    return t.toJSONString();
//                }));
//                // 过滤合格的考试
//                if (tt.get("pass") != null && tt.getString("pass").equals("1")) {
//                    continue;
//                }
//                CommonHelper.combineJson(jsonObject, tt);
//                if (!examination.checkScorePubStrategy()) {
//                    // 考试已进行，且未评卷，则设置考试状态为成绩待公布
//                    if(tt.get("ExaminateState") != null && !tt.get("ExaminateState").toString().equals(LangHelper.getMessage("auto_1772")) && !tt.get("ExaminateState").toString().equals(LangHelper.getMessage("auto_1775"))) {
//                        jsonObject.put("ExaminateState", LangHelper.getMessage("z_0507"));
//                        jsonObject.put("lastExaminateScore", 0);
//                    }
//                }
//            }
            jsonObject.put("hasExaminate", "0");
            jsonObject.put("ExaminateState", LangHelper.getMessage("auto_1772"));
            jsonObject.put("lastExaminateScore", 0);

            jsonObject.put("id", examination.getId());
            jsonObject.put("name", examination.getName());
            jsonObject.put("passscore", !examinationPaper.hasHidenQuestion(redisStringUtil) && examinationPaper.getFixedAllScore(redisStringUtil) >= 0 ? String.format("%.1f", examinationPaper.getFixedAllScore(redisStringUtil) * examination.getPassmark() / 100d) : "--");
            jsonObject.put("totalscore", !examinationPaper.hasHidenQuestion(redisStringUtil) && examinationPaper.getFixedAllScore(redisStringUtil) >= 0 ? examinationPaper.getFixedAllScore(redisStringUtil) : "--");
            jsonObject.put("profile", examination.getProfile());
            jsonObject.put("year", CommonHelper.formatData(examination.getCreateDate(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(examination.getCreateDate(), "MM-dd"));
            jsonObject.put("canlookscore", examination.checkScorePubStrategy() ? "1" : "0");
            jsonObject.put("memberId", employee.getId());
            jsonObject.put("paperId", examinationPaper.getId());
            jsonObject.put("start", examination.getStartTime() != null ? examination.getStartTime().toString() : "");
            jsonObject.put("end", examination.getDeadline() != null ? examination.getDeadline().toString() : "");
            try {
                if (examination.getStartTime() != null &&
                        examination.getStartTime().getTime() > CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime()) {
                    // temp.put("overTime", true);
                    jsonObject.put("disabled", true);
                }
                if (examination.getDeadline() != null && examination.getDeadline().getTime() < CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime()) {
                    jsonObject.put("overTime", true);
                    jsonObject.put("disabled", true);
                }
            } catch (ParseException e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
            jsonObject.put("examinated", examination.canExaminate(redisStringUtil, employee, false));
            // 课程图像
            if (examination.getImgServerPath() != null) {
                //String str = requestUrl + "/CommonResource/downTrainHeadFile?imgUrl=" + examination.getImgServerPath();
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), examination.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            //判断当前距离考试的开始时间是否只有一天
            if(examination.getStartTime() != null){
                long diff = examination.getStartTime().getTime() - System.currentTimeMillis();
                jsonObject.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
            } else {
                jsonObject.put("onlyoneDay", false);
            }
            examinationArray.add(jsonObject);
        }

        return examinationArray;
    }

    /**
     * 问卷待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @return
     */
    public JSONArray getQuestionnaireUpcoming(Employee employee, String departmentId, String quartersId) {
        JSONArray questionnaireArray = new JSONArray();    // 待办列表
        List<QuestionnaireMember> questionnaireMemberList = dao.findByHQL("from QuestionnaireMember as Q where Q.owner.state = 1 and (" +
                "Q.employee.id = \'" + employee.getId() + "\' or Q.department.id = \'" + (StringUtils.isNotBlank(departmentId) ? departmentId : "") + "\') " +
                "order by Q.createtime desc", QuestionnaireMember.class);
        // 重复问卷过滤
        List<QuestionnaireMember> repeatedQuestionnaireList = new ArrayList<>();
        Set<String> questionnaireSet = new HashSet<>();
        for (QuestionnaireMember questionnaireMember : questionnaireMemberList) {
            if (questionnaireSet.contains(questionnaireMember.getOwner().getId())) {
                continue;
            }
            questionnaireSet.add(questionnaireMember.getOwner().getId());
            if (!questionnaireMember.withinDate(employee)) {
                continue;
            }
            repeatedQuestionnaireList.add(questionnaireMember);
        }
        questionnaireMemberList = repeatedQuestionnaireList;
        for (int i = 0; i < questionnaireMemberList.size(); ++i) {
            Questionnaire questionnaire = questionnaireMemberList.get(i).getOwner();
            if (questionnaire.getIsClose()) {
                continue;
            }
            boolean useful = true;
            try {
                if (questionnaire.getStartTime() != null) {
                    if (CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime() < questionnaire.getStartTime().getTime()) {
                        useful = false;
                    }
                }
                if (questionnaire.getEndTime() != null) {
                    if (CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime() >= CommonHelper.addDayforDate(questionnaire.getEndTime(), 1).getTime()) {
                        useful = false;
                    }
                }
            } catch (ParseException e) {
                logger.error(e.getMessage());
                e.printStackTrace();
            }
            if (!useful || questionnaire.hasAnswer(employee) != null) {
                // 过期或已作答
                continue;
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("year", CommonHelper.formatData(questionnaireMemberList.get(i).getCreatetime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(questionnaireMemberList.get(i).getCreatetime(), "MM-dd"));
            jsonObject.put("id", questionnaire.getId());
            jsonObject.put("QuestionnaireMemberid", questionnaireMemberList.get(i).getId());
            jsonObject.put("title", questionnaire.getName());
            jsonObject.put("remark", StringUtils.isNotBlank(questionnaire.getRemark()) ? questionnaire.getRemark() : "");
            jsonObject.put("isclose", questionnaire.getIsClose());
            jsonObject.put("joinTime", CommonHelper.formatData(questionnaireMemberList.get(i).getCreatetime(), "yyyy-MM-dd"));
            try {
                jsonObject.put("start", questionnaire.getStartTime() == null ? "" : CommonHelper.formatTimestampToDate(questionnaire.getStartTime(), "yyyy-MM-dd HH:mm"));
                jsonObject.put("end", questionnaire.getEndTime() == null ? "" : CommonHelper.formatTimestampToDate(questionnaire.getEndTime(), "yyyy-MM-dd HH:mm"));
            } catch (ParseException e) {
                e.getMessage();
                e.printStackTrace();
            }
            jsonObject.put("isNotStart", "0");
            jsonObject.put("isEnd", "0");
            jsonObject.put("hasAnswer", questionnaire.hasAnswer(employee) != null ? "1" : "0");
            jsonObject.put("answerid", questionnaire.hasAnswer(employee));
            // 问卷图像
            if (questionnaire.getImgServerPath() != null) {
                // String str = requestUrl + "/CommonResource/downTrainHeadFile?imgUrl=" +list.get(i).getOwner().getImgServerPath();
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), questionnaire.getImgServerPath());
                jsonObject.put("imgUrl", str);//文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            questionnaireArray.add(jsonObject);
        }

        return questionnaireArray;
    }

    /**
     * 班级待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @return
     */
    public JSONArray getTrainClassUpcoming(Employee employee, String departmentId, String quartersId) {
        JSONArray trainClassArray = new JSONArray();    // 待办列表
        List<TrainClassMember> trainClassMemberList = dao.findByHQL("from TrainClassMember as T where T.owner.class = TrainClass " +
                "and T.owner.state = 1 and (T.owner.ispart is null or T.owner.ispart = 0) and (T.employee.id = \'" + employee.getId() + "\' " +
                "or T.department.id = \'" + departmentId + "\' or T.quarters.id = \'" + quartersId + "\') order by T.createtime desc", TrainClassMember.class);
        // 重复班级过滤
        List<TrainClassMember> repeatedTrainClassList = new ArrayList<>();
        Set<String> trainClassSet = new HashSet<>();
        for (TrainClassMember trainClassMember : trainClassMemberList) {
            if (trainClassSet.contains(trainClassMember.getOwner().getId())) {
                continue;
            }
            // 若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
            if (!trainClassMember.withinDate(employee)) {
                continue;
            }
            trainClassSet.add(trainClassMember.getOwner().getId());
            repeatedTrainClassList.add(trainClassMember);
        }
        trainClassMemberList = repeatedTrainClassList;
        for (int i = 0; i < trainClassMemberList.size(); ++i) {
            TrainClass trainClass = trainClassMemberList.get(i).getOwner();
            try {
                if (trainClass.getIsClose() || !trainClass.isWithinTimeFrame() || trainClass.getProcess(employee) >= 1) {
                    continue;
                }
            } catch (ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("year", CommonHelper.formatData(trainClassMemberList.get(i).getCreatetime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(trainClassMemberList.get(i).getCreatetime(), "MM-dd"));
            jsonObject.put("id", trainClass.getId());
            jsonObject.put("Memberid", trainClassMemberList.get(i).getId());
            jsonObject.put("title", trainClass.getName() != null ? trainClass.getName() : "");
            jsonObject.put("classnumber", trainClass.getCourseTaskNumber());
            jsonObject.put("examnumber", trainClass.getExamTaskNumber());
            jsonObject.put("start", trainClass.getStartTime() == null ? "" : CommonHelper.formatData(trainClass.getStartTime(), "yyyy-MM-dd HH:mm"));
            jsonObject.put("end", trainClass.getEndTime() == null ? "" : CommonHelper.formatData(trainClass.getEndTime(), "yyyy-MM-dd HH:mm"));
            jsonObject.put("joinTime", CommonHelper.formatData(trainClassMemberList.get(i).getCreatetime(), "yyyy-MM-dd"));
            if(trainClass.getStartTime() != null && trainClass.getEndTime() != null) {
                jsonObject.put("split", "-");
            }
            jsonObject.put("process", trainClass.getProcess(employee)) ;
            jsonObject.put("remark", trainClass.getRemark() != null ? trainClass.getRemark() : "");
            // 课程图像
            if (StringUtils.isNotBlank(trainClass.getImgServerPath())) {
                // String str = requestUrl + "/CommonResource/downTrainHeadFile?imgUrl=" + list.get(i).getOwner().getImgServerPath();
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), trainClass.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            // 判断当前距离班级的开始时间是否只有一天
            if(trainClass.getStartTime() != null){
                long diff = trainClass.getStartTime().getTime() - System.currentTimeMillis();
                jsonObject.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
            } else {
                jsonObject.put("onlyoneDay", false);
            }
            trainClassArray.add(jsonObject);
        }

        return trainClassArray;
    }

    /**
     * 学习项目待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @return
     */
    public JSONArray getStudyGroupUpcoming(Employee employee, String departmentId, String quartersId) {
        JSONArray studyGroupArray = new JSONArray();    // 待办列表
        List<StudyGroupMember> studyGroupMemberList = dao.findByHQL("from StudyGroupMember as E where E.owner.state = 1 " +
                "and (E.owner.isPart is null or E.owner.isPart = 0) and (E.employee.id = \'" + employee.getId() + "\' " +
                "or E.department.id = \'" + departmentId + "\' or E.quarters.id = \'" + quartersId + "\') order by E.createtime desc", StudyGroupMember.class);
        List<StudyGroupMember> repeatedStudyGroupList = new ArrayList<>();
        Set<String> studyGroupSet = new HashSet<>();
        for (StudyGroupMember studyGroupMember : studyGroupMemberList) {
            if (studyGroupSet.contains(studyGroupMember.getOwner().getId())) {
                continue;
            }
            studyGroupSet.add(studyGroupMember.getOwner().getId());
            repeatedStudyGroupList.add(studyGroupMember);
        }
        studyGroupMemberList = repeatedStudyGroupList;
        for (int i = 0; i < studyGroupMemberList.size(); ++i) {
            StudyGroup studyGroup = studyGroupMemberList.get(i).getOwner();
            try {
                if (studyGroup.getIsClose() || !studyGroup.isWithinTimeFrame() || studyGroup.getProcess(employee) >= 100) {
                    continue;
                }
            } catch (ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("year", CommonHelper.formatData(studyGroupMemberList.get(i).getCreatetime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(studyGroupMemberList.get(i).getCreatetime(), "MM-dd"));
            jsonObject.put("id", studyGroup.getId());
            jsonObject.put("StudyGroupMemberid", studyGroupMemberList.get(i).getId());
            jsonObject.put("title", studyGroup.getName());
            jsonObject.put("start", studyGroup.getStartTimeTamp() == null ? "" : studyGroup.getStartTimeTamp());
            jsonObject.put("end", studyGroup.getEndTimeTamp() == null ? "" : studyGroup.getEndTimeTamp());
            jsonObject.put("remark", studyGroup.getRemark() != null ? studyGroup.getRemark() : "");
            jsonObject.put("joinTime", CommonHelper.formatData(studyGroupMemberList.get(i).getCreatetime(), "yyyy-MM-dd"));
            // temp.put("hasAnswer", courseMemberList.get(i).getAnswerList().size() > 0 ?"1":"0" );
            // 课程图像
            if (studyGroup.getImgServerPath() != null) {
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), studyGroup.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            // 判断当前距离课程的开始时间是否只有一天
            if(studyGroup.getStartTimeTamp() != null){
                long diff = studyGroup.getStartTimeTamp().getTime() - System.currentTimeMillis();
                jsonObject.put("onlyoneDay", (24 * 3600 * 1000 - 600 * 1000) < diff && diff < (24 * 3600 * 1000 + 600 * 1000));    // 定时时间600秒
            } else {
                jsonObject.put("onlyoneDay", false);
            }
            studyGroupArray.add(jsonObject);
        }

        return studyGroupArray;
    }

    /**
     * 人才培训计划待办
     * @param employee
     * @param departmentId
     * @param quartersId
     * @return
     */
    public JSONArray getTechTalentPlanUpcoming(Employee employee, String departmentId, String quartersId) {
        JSONArray techTalentPlanArray = new JSONArray();
        List<TechTalentPlanMember> techTalentPlanMemberList = dao.findByHQL("from TechTalentPlanMember as Q where Q.owner.state = 1 and " +
                "(Q.owner.isDeleted is null or Q.owner.isDeleted = 0) and (Q.employee.id = \'" + employee.getId() + "\' or " +
                "Q.department.id = \'" + departmentId + "\' or Q.quarters.id = \'" + quartersId + "\') order by Q.createtime desc", TechTalentPlanMember.class);
        // 重复培训计划过滤
        List<TechTalentPlanMember> repeatedTechTalentPlanList = new ArrayList<>();
        Set<String> TechTalentPlanSet = new HashSet<>();
        for (TechTalentPlanMember techTalentPlanMember : techTalentPlanMemberList) {
            if (TechTalentPlanSet.contains(techTalentPlanMember.getOwner().getId())) {
                continue;
            }
            // 若为部门、职位等课程成员对象，则判断课程成员创建时间与成员转岗时间对比
            if (!techTalentPlanMember.withinDate(employee)) {
                continue;
            }
            TechTalentPlanSet.add(techTalentPlanMember.getOwner().getId());
            repeatedTechTalentPlanList.add(techTalentPlanMember);
        }
        techTalentPlanMemberList = repeatedTechTalentPlanList;
        for (int i = 0; i < techTalentPlanMemberList.size(); ++i) {
            TechTalentPlan techTalentPlan = techTalentPlanMemberList.get(i).getOwner();
            try {
                if (techTalentPlan.getIsClose() || !techTalentPlan.isWithinTimeFrame() || techTalentPlan.getProcess(employee) < 1) {
                    continue;
                }
            } catch (ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("studyProcess", techTalentPlan.getProcess(employee));    // 学习进度
            jsonObject.put("completeProcess", techTalentPlan.getCompleteProcess(dao, employee));    // 完成进度
            jsonObject.put("year", CommonHelper.formatData(techTalentPlan.getCreateTime(), "yyyy"));
            jsonObject.put("month", CommonHelper.formatData(techTalentPlan.getCreateTime(), "MM-dd"));
            jsonObject.put("id", techTalentPlan.getId());
            jsonObject.put("memberid", techTalentPlanMemberList.get(i).getId());
            jsonObject.put("name", techTalentPlan.getName());
            jsonObject.put("code", techTalentPlan.getCode());
            jsonObject.put("type", techTalentPlan.getType().getName());
            jsonObject.put("isclose", techTalentPlan.getIsClose());
            jsonObject.put("startTime", techTalentPlan.getStartTimeTamp() == null ? "": techTalentPlan.getStartTimeTamp().toString());
            jsonObject.put("endTime", techTalentPlan.getEndTimeTamp() == null ? "" : techTalentPlan.getEndTimeTamp().toString());
            jsonObject.put("induction", techTalentPlan.getIntruction());
            jsonObject.put("joinTime", CommonHelper.formatData(techTalentPlan.getCreateTime(), "yyyy-MM-dd"));
            jsonObject.put("isclose", techTalentPlan.getIsClose());    // 是否结案
            // 封面
            if (techTalentPlan.getImgServerPath() != null) {
                String str = DistributionBaseMgr.getPreViewUrl(GlobalInfo.getRequest(), techTalentPlan.getImgServerPath());
                jsonObject.put("imgUrl", str);    // 文件URL地址
            } else {
                jsonObject.put("imgUrl", "/mainFrame/trainWeb/img/default.jpg");    // 默认图像地址
            }
            boolean planNoStart = false;
            boolean planIsEnd = false;
            try {
                long currenTime = CommonHelper.getDate(CommonHelper.getNew(), "yyyy-MM-dd HH:mm:ss").getTime();
                planNoStart = techTalentPlan.getStartTimeTamp() != null && techTalentPlan.getStartTimeTamp().getTime() > currenTime;
                planIsEnd = techTalentPlan.getEndTimeTamp() != null && techTalentPlan.getEndTimeTamp().getTime() < currenTime;
                jsonObject.put("nostart", planNoStart);    // 是否开始
                jsonObject.put("isEnd", planIsEnd);    // 是否结束
            } catch (ParseException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
            techTalentPlanArray.add(jsonObject);
        }

        return techTalentPlanArray;
    }

}
