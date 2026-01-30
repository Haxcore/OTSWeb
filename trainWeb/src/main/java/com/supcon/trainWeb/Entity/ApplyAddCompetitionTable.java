package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 竞赛申请单
 */
@Entity
@Table
public class ApplyAddCompetitionTable extends TableBasic {

    public static String tableName = "ApplyAddCompetitionTable";

    public TableBasic copyInner() {
        return new ApplyAddCompetitionTable();
    }

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name = "compProcess_id", nullable = true)
    private CompProcess compProcess;

    @ManyToOne(fetch= FetchType.LAZY)
    @JoinColumn(name = "employee", nullable = true)
    private Employee employee;

    public CompProcess getCompProcess() {
        return compProcess;
    }

    public void setCompProcess(CompProcess compProcess) {
        this.compProcess = compProcess;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public SystemCodeType_Enum getTableCodeType() {
        return SystemCodeType_Enum.Competition_application_code;
    }

    @Override
    public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
        setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyCompetitionEmployeeid"), Employee.class));
        setCompProcess(dao.findById(session, CommonHelper.getParam(param, "ApplyCompetitionid"), CompProcess.class));
        setRemark(CommonHelper.getParam(param, "remark"));
    }

    @Override
    public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
        if (getCompProcess() != null && getEmployee() != null) {
            if (!getCompProcess().hasMember(getEmployee())) {
                CompMember compMember = new CompMember();
                compMember.setOwner(getCompProcess());
                compMember.setEmployee(getEmployee());
                getCompProcess().getCourseMemberAllList().add(compMember);
                dao.save(session, compMember);

                JSONObject param = new JSONObject();
                param.put("id", getCompProcess().getId());
                TrainWebReportJobTask.getInstance().addEvent(session, WebReportEvent.STUDYGROUP_UPDATE_USERS, param);
               
            }
        }
    }

    public String getTableCanEditFieldJsonData() {
        JSONArray ret = new JSONArray();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("role", TableFieldRole.role_employee.toString());
        jsonObject.put("ctrlid", "ApplyAddCompetition_ApplyEmployee");
        jsonObject.put("name", "auto_1518");
        jsonObject.put("systemrequired", "true");
        jsonObject.put("required", "0000_required");
        JSONObject param = new JSONObject();
        param.put("curemployee", "true");
        param.put("multiselect", "false");
        jsonObject.put("param", param);
        ret.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("role", TableFieldRole.role_applyCompetition.toString());
        jsonObject.put("ctrlid", "ApplyAddComp_ApplyCompetition");
        jsonObject.put("name", "x_0158");
        jsonObject.put("systemrequired", "true");
        jsonObject.put("required", "0000_required");
        ret.add(jsonObject);

        jsonObject = new JSONObject();
        jsonObject.put("role", TableFieldRole.role_mulinput.toString());
        jsonObject.put("ctrlid", "ApplyAddCompetition_TextBox_Reason");
        jsonObject.put("name", "4000_44");
        jsonObject.put("systemrequired", "false");
        jsonObject.put("required", "auto_1433");
        ret.add(jsonObject);

        return ret.toString();
    }

    @Override
    public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
        List<String> oList = new ArrayList<String>();
        return oList;
    }

    public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
        JSONObject ret = new JSONObject();
        ret.put("ApplyCompetitionEmployeeid", getEmployee() == null ? "" : getEmployee().getId());
        ret.put("ApplyCompetitionEmployee", getEmployee() == null ? "" : getEmployee().getName());
        ret.put("ApplyCompetitionid", getCompProcess() == null ? "" : getCompProcess().getId());
        ret.put("ApplyCompetition", getCompProcess() == null ? "" : getCompProcess().getName());
        ret.put("remark", getRemark());
        getTableCommParam(mediator, dao, ret);

        return ret;
    }

}
