package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.RedisKeyFactory;
import com.supcon.organizeEntity.Employee;
import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 人才培训计划申请单
 * @author lijiaxin
 * @date 2023年10月9日
 */
@Entity
@Table
public class ApplyAddTalentTrainTable extends TableBasic {

    public static String tableName = "ApplyAddTalentTrainTable";

    public TableBasic copyInner() {
        return new ApplyAddTalentTrainTable();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talentTrainTable_id", nullable = true)
    private TechTalentPlan techTalentPlan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee", nullable = true)
    private Employee employee;

    public TechTalentPlan getTechTalentPlan() {
        return techTalentPlan;
    }

    public void setTechTalentPlan(TechTalentPlan techTalentPlan) {
        this.techTalentPlan = techTalentPlan;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    @Override
    public SystemCodeType_Enum getTableCodeType() {
        return SystemCodeType_Enum.TalentTrain_application_Code;
    }

    @Override
    public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
        setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyTalentTrainEmployeeid"), Employee.class));
        setTechTalentPlan(dao.findById(session, CommonHelper.getParam(param, "ApplyTalentTrainid"), TechTalentPlan.class));
        setRemark(CommonHelper.getParam(param, "remark"));
    }

    public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
        JSONObject ret = new JSONObject();
        ret.put("ApplyTalentTrainEmployee", getEmployee() == null ? "" : getEmployee().getName());
        ret.put("ApplyTalentTrainEmployeeid", getEmployee() == null ? "" : getEmployee().getId());
        ret.put("ApplyTalentTrain", getTechTalentPlan() == null ? "" : getTechTalentPlan().getName());
        ret.put("ApplyTalentTrainid", getTechTalentPlan() == null ? "" : getTechTalentPlan().getId());
        ret.put("remark", getRemark());
        getTableCommParam(mediator, dao, ret);

        return ret;
    }

    @Override
    public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
        if (getTechTalentPlan() != null && getEmployee() != null) {
            if (!getTechTalentPlan().hasMember(getEmployee())) {
                TechTalentPlanMember techTalentPlanMember = new TechTalentPlanMember();
                techTalentPlanMember.setEmployee(getEmployee());
                getTechTalentPlan().getCourseMemberAllList().add(techTalentPlanMember);
                techTalentPlanMember.setOwner(getTechTalentPlan());
                JSONObject param = new JSONObject();
                param.put("id", getTechTalentPlan().getId());
                TrainWebReportJobTask.getInstance().addEvent(session,WebReportEvent.TALENTTRAIN_UPDATE_USERS, param);                
                dao.save(session, techTalentPlanMember);
                
                dao.getRedisStringUtil().deleteRefKey(RedisKeyFactory.createKey(RedisKeyFactory.TRAINWEB, TechTalentPlan.class.getName(), 
            			"getTechPlanStatisData_totalStuNoRefKey_"+getTechTalentPlan().getId()));
            }
        }
    }

    @Override
    public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
        List<String> oList = new ArrayList<>();
        return oList;
    }

    @Override
    public String getTableCanEditFieldJsonData() {
        JSONArray ret = new JSONArray();

        JSONObject temp = new JSONObject();
        temp.put("role", TableFieldRole.role_employee.toString());
        temp.put("ctrlid", "ApplyAddTalentTrain_ApplyEmployee");
        temp.put("name", "auto_1518");
        temp.put("systemrequired", "true");
        temp.put("required", "0000_required");

        JSONObject param = new JSONObject();
        param.put("curemployee", "true");
        param.put("multiselect", "false");
        temp.put("param", param);
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_applyTalentTrain.toString());
        temp.put("ctrlid", "ApplyAddTalentTrain_ApplyTalentTrain");
        temp.put("name", "y_0020");
        temp.put("systemrequired","true");
        temp.put("required", "0000_required") ;
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_mulinput.toString());
        temp.put("ctrlid", "ApplyAddTalentTrain_TextBox_Reason");
        temp.put("name", "4000_44");
        temp.put("systemrequired", "false");
        temp.put("required", "auto_1433");
        ret.add(temp);

        return ret.toString();
    }

	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {		 
		oRow.setValue("fromtype",  LangHelper.getMessage("z_0610"));
		oRow.setValue("from", this.getTechTalentPlan() != null ? this.getTechTalentPlan().getName() : "");
	}
    
}
