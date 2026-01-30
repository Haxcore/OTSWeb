package com.supcon.trainWeb.Entity;

import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;

import org.apache.bcel.generic.PUTSTATIC;
import org.hibernate.Session;
import org.hibernate.annotations.Cascade;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.GlobalInfo;
import com.supcon.commonResource.LangHelper;
import com.supcon.commonResource.OperResult;
import com.supcon.commonResource.ParameterRequestWrapper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.CommTree;
import com.supcon.commonResource.Entity.GlobleCodeMsg;
import com.supcon.commonResource.Entity.enumClass.FileDirectory_Enum;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.util.DistributionBaseMgr;
import com.supcon.commonResource.util.RedisStringUtil;
import com.supcon.organizeEntity.Employee;
import com.supcon.trainWeb.Entity.enumClass.LecturerType_Enum;

@Entity
@Table
public class ApplyTrainRequestTable extends TableBasic {
	public static String tableName = "ApplyTrainRequestTable";

	public TableBasic copyInner() {
		return new ApplyTrainRequestTable();
	}

	public ApplyTrainRequestTable() {

	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "applyemployee", nullable = true)
	private Employee applyEmployee;

	public Employee getApplyEmployee() {
		return applyEmployee;
	}

	public void setApplyEmployee(Employee applyEmployee) {
		this.applyEmployee = applyEmployee;
	}

	@Column
	private String typeid; 
	
	public String getTypeid() {
		return typeid;
	}

	public void setTypeid(String typeid) {
		this.typeid = typeid;
	}
	
	@Column
	private String typeName;
	
	public String getTypeName() {
		return typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}

	@Override
	public String getTableCanEditFieldJsonData() {
		// TODO Auto-generated method stub
		JSONArray ret = new JSONArray();

		JSONObject temp = new JSONObject();
		temp.put("role", TableFieldRole.role_employee.toString());
		temp.put("ctrlid", "ApplyTrainRequest_ApplyRequestEmployee");
		temp.put("name", "auto_1518");
		temp.put("systemrequired", "true");
		temp.put("required", "0000_required");
		
		JSONObject param = new JSONObject();
		param.put("curemployee", "true");
		param.put("multiselect", "false");
		temp.put("param", param);
		ret.add(temp);
		
		//需求类型
		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_applyPersonalSuggestionType.toString());
		temp.put("ctrlid", "ApplyTrainRequest_ApplyRequest");
		temp.put("name", "auto_1667");
		temp.put("systemrequired", "true");
		temp.put("required", "0000_required");
		ret.add(temp);

		temp = new JSONObject();
		temp.put("role", TableFieldRole.role_mulinput.toString());
		temp.put("ctrlid", "ApplyTrainRequest_TextBox_Reason");
		temp.put("name", "auto_2188");
		temp.put("systemrequired", "false");
		temp.put("required", "auto_1433");
		ret.add(temp);

		return ret.toString();
	}

	@Override
	public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
	}

	@Override
	public void doCompile(Session session, BaseDaoNoGenericsImp dao) {

		try {
			// 个人需求上报申请
			PersonalSuggestion personalSuggestion=new PersonalSuggestion();
			
			personalSuggestion.setEmoloyee(this.getApplyEmployee());

			personalSuggestion.setType(dao.findById(session, getTypeid(),CommTree.class));
			
			personalSuggestion.setHidenName(false);
			
			personalSuggestion.setTable(this);
			
			personalSuggestion.setApplyContent(getRemark());
			
			dao.save(session,personalSuggestion);
			
		} catch (IllegalStateException e) {
			
			e.printStackTrace();
		}
	}

	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		setApplyEmployee(null);
		if (CommonHelper.getParam(param, "ApplyRequestEmployeeid") != null) {
			setApplyEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyRequestEmployeeid"), Employee.class));
		}
		if (CommonHelper.getParam(param, "remark") != null) {
			setRemark(CommonHelper.getParam(param, "remark"));
		}
		if (CommonHelper.getParam(param, "ApplyRequestid") != null) {
			setTypeid(CommonHelper.getParam(param, "ApplyRequestid"));
		}
		if (CommonHelper.getParam(param, "ApplyRequest") != null) {
			setTypeName(CommonHelper.getParam(param, "ApplyRequest"));
		}
	}

	public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {

		JSONObject ret = new JSONObject();
		ret.put("ApplyRequestid", getTypeid());
		ret.put("ApplyRequest", getTypeName());
		ret.put("remark", getRemark());
		getTableCommParam(mediator, dao, ret);
		return ret;
	}

	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Train_application_Code;
	}

}
