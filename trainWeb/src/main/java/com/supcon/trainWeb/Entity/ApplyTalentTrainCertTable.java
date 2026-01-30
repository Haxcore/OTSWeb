package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.Dao.BaseDaoNoGenerics;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.SystemSetting;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.organizeEntity.Employee;
import com.supcon.organizeEntity.EmployeeTrainingCert;
import com.supcon.organizeEntity.TrainingCert;

import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import java.sql.Timestamp;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 人才库证书申请单
 * @author chenzhuo
 * @date 2023年10月15日
 */
@Entity
@Table
public class ApplyTalentTrainCertTable extends TableBasic {

    public static String tableName = "ApplyTalentTrainCertTable";

    public TableBasic copyInner() {
        return new ApplyTalentTrainCertTable();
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
        return SystemCodeType_Enum.ApplyTalentTrainCertTable_Code;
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
        ret.put("TalentType", (getTechTalentPlan() == null || getTechTalentPlan().getType() == null) ? "" : getTechTalentPlan().getType().getName());
        ret.put("TalentTypeid", (getTechTalentPlan() == null || getTechTalentPlan().getType() == null) ? "" : getTechTalentPlan().getType().getId());
        ret.put("remark", getRemark());
        getTableCommParam(mediator, dao, ret);

        return ret;
    }

    @Override
    public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
        if (getTechTalentPlan() != null && getEmployee() != null) {
        	//判断人员是否获得了人才库的证书
        	if( getTechTalentPlan() != null && getTechTalentPlan().getType() != null && getEmployee()!= null
        			&& !getEmployee().hasAcquireTargetCert(session,getTechTalentPlan().getType())){
            	getEmployee().addTalentCert( session, dao , getTechTalentPlan().getType().getId() , getTechTalentPlan().getId());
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
    	temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyTalentTrainType.toString());
		temp.put("ctrlid", "ApplyTalentTrainCert_ApplyTalentTrainType");
		temp.put("name",  "3000_177") ;
		temp.put("systemrequired","true");
		temp.put("required", "0000_required") ;
		ret.add(temp);
        
        temp.put("role", TableFieldRole.role_employee.toString());
        temp.put("ctrlid", "ApplyTalentTrainCert_ApplyEmployee");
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
        temp.put("ctrlid", "ApplyTalentTrainCert_ApplyTalentTrain");
        temp.put("name", "y_0020");
        temp.put("systemrequired","true");
        temp.put("required", "0000_required") ;
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_mulinput.toString());
        temp.put("ctrlid", "ApplyTalentTrainCert_TextBox_Reason");
        temp.put("name", "4000_44");
        temp.put("systemrequired", "false");
        temp.put("required", "auto_1433");
        ret.add(temp);

        return ret.toString();
    }
    
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {		 
		oRow.setValue("fromtype",  LangHelper.getMessage("z_0629"));
		oRow.setValue("from", (getTechTalentPlan() == null || getTechTalentPlan().getType() == null) ? "" : getTechTalentPlan().getType().getName());
	}


}
