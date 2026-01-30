package com.supcon.trainWeb.Entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.TableObj.TableBasic;
import com.supcon.TableObj.TableFieldRole;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.DataRow;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;
import com.supcon.commonResource.LangHelper;
import com.supcon.organizeEntity.LecturerLevel;
import com.supcon.organizeEntity.LecturerProfessionalType;
import org.hibernate.Session;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 讲师级别晋升申请单
 * @author lijiaxin
 * @date 2023年12月12日
 */
@Entity
@Table
public class ApplyLecturerLevelPromoteTable extends TableBasic {

    public static String tableName = "ApplyLecturerLevelPromoteTable";

    public TableBasic copyInner() {
        return new ApplyLecturerLevelPromoteTable();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturer", nullable = true)
    private Lecturer lecturer;

    // 专业类型
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professionalType", nullable = true)
    private LecturerProfessionalType lecturerProfessionalType;

    // 讲师级别
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lecturerLevel", nullable = true)
    private LecturerLevel lecturerLevel;

    public Lecturer getLecturer() {
        return lecturer;
    }

    public void setLecturer(Lecturer lecturer) {
        this.lecturer = lecturer;
    }

    public LecturerProfessionalType getLecturerProfessionalType() {
		return lecturerProfessionalType;
	}

	public void setLecturerProfessionalType(LecturerProfessionalType lecturerProfessionalType) {
		this.lecturerProfessionalType = lecturerProfessionalType;
	}

	public LecturerLevel getLecturerLevel() {
		return lecturerLevel;
	}

	public void setLecturerLevel(LecturerLevel lecturerLevel) {
		this.lecturerLevel = lecturerLevel;
	}

	@Override
    public SystemCodeType_Enum getTableCodeType() {
        return SystemCodeType_Enum.ApplyLecturerLevelPromote_Code;
    }

	@Override
    public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
//    	setEmployee(dao.findById(session, CommonHelper.getParam(param, "ApplyLecturerLevelEmployeeid"), Employee.class));
        setLecturer(dao.findById(session, CommonHelper.getParam(param, "ApplyLecturerid"), Lecturer.class));
        setLecturerProfessionalType(dao.findById(session, CommonHelper.getParam(param, "ApplyProfessionalTypeid"), LecturerProfessionalType.class));
        setLecturerLevel(dao.findById(session, CommonHelper.getParam(param, "ApplyLecturerLevelid"), LecturerLevel.class));
        setRemark(CommonHelper.getParam(param, "remark"));
    }

    public JSONObject getTableDetail(IMediator mediator, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
        JSONObject ret = new JSONObject();
        ret.put("ApplyLecturer", getLecturer() == null ? "" : getLecturer().getName());
        ret.put("ApplyLecturerid", getLecturer() == null ? "" : getLecturer().getId());
        ret.put("ApplyProfessionalType", getLecturerProfessionalType() == null ? "" : getLecturerProfessionalType().getName());
        ret.put("ApplyProfessionalTypeid", getLecturerProfessionalType() == null ? "" : getLecturerProfessionalType().getId());
        ret.put("ApplyLecturerLevel", getLecturerLevel() == null ? "" : getLecturerLevel().getName());
        ret.put("ApplyLecturerLevelid", getLecturerLevel() == null ? "" : getLecturerLevel().getId());
        ret.put("remark", getRemark());
        getTableCommParam(mediator, dao, ret);

        return ret;
    }

    @Override
    public void doCompile(Session session, BaseDaoNoGenericsImp dao) {
    	if (getLecturer() != null && getLecturerProfessionalType() != null && getLecturerLevel() != null) {
    		// 判断该讲师是否为该级别
    		boolean needUpdate= false;
    		if ( getLecturer().getLecturerProfessionalType() == null ||  !getLecturer().getLecturerProfessionalType().getId().equals(getLecturerProfessionalType().getId())) {
    			getLecturer().setLecturerProfessionalType(getLecturerProfessionalType());
    			needUpdate=true;
    		}

    		if ( getLecturer().getLecturerLevel() == null ||  !getLecturer().getLecturerLevel().getId().equals(getLecturerLevel().getId())) {
    			getLecturer().setLecturerLevel(getLecturerLevel());
    			needUpdate=true;
    		}

    		if(needUpdate) {
    			dao.update(session, getLecturer());
    		}
    	}
    }

//    @Override
//    public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
//        List<String> oList = new ArrayList<>();
//        return oList;
//    }

    @Override
    public String getTableCanEditFieldJsonData() {
        JSONArray ret = new JSONArray();

        JSONObject temp = new JSONObject();
        temp.put("role", TableFieldRole.role_applyTeacher.toString());
        temp.put("ctrlid", "ApplyLecturerLevelPromote_ApplyLecturer");
        temp.put("name", "x_0103");
        temp.put("systemrequired", "true");
        temp.put("required", "0000_required");        
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_applyLecturerProfessionalType.toString());
        temp.put("ctrlid", "ApplyLecturerLevelPromote_ApplyProfessionalType");
        temp.put("name", "x_0085");
        temp.put("systemrequired", "true");
        temp.put("required", "0000_required");
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_applyLecturerLevelType.toString());
        temp.put("ctrlid", "ApplyLecturerLevelPromote_ApplyLecturerLevelType");
        temp.put("name", "x_0090");
        temp.put("systemrequired", "true");
        temp.put("required", "0000_required");
        ret.add(temp);

        temp = new JSONObject();
        temp.put("role", TableFieldRole.role_mulinput.toString());
        temp.put("ctrlid", "ApplyLecturerLevelPromote_TextBox_Reason");
        temp.put("name", "4000_44");
        temp.put("systemrequired", "false");
        temp.put("required", "auto_1433");
        ret.add(temp);

        return ret.toString();
    }

    public void setRowDataForList(DataRow oRow, HttpServletRequest request) {
        oRow.setValue("fromtype", LangHelper.getMessage("x_0099"));
        oRow.setValue("from", this.getLecturerProfessionalType() != null && this.getLecturerLevel() != null ?
                this.getLecturerProfessionalType().getName() + ":" + this.getLecturerLevel().getName() : "");
    }
    
}
