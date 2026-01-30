package com.supcon.trainWeb.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.TableObj.TableBasic;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.Dao.Impl.BaseDaoNoGenericsImp;
import com.supcon.commonResource.Entity.enumClass.SystemCodeType_Enum;

 
@Entity
@Table
public class ApplyAddClassTable extends TableBasic {
 
	
	public static String tableName ="ApplyAddClassTable" ;
	public TableBasic copyInner() {
		return new ApplyCheckExaminationTable();
	}

	@Override
	public JSONObject getTableFieldForNextEmployeeJsonData() {
		// TODO Auto-generated method stub

		JSONArray ary = new JSONArray();

		JSONObject temp = new JSONObject();

		temp.put("id", "tearcher");
		temp.put("name", "auto_1655");

		ary.add(temp);

		temp = new JSONObject();

		temp.put("id", "Mgr");
		temp.put("name", "auto_1656");

		ary.add(temp);
		
		JSONObject ret = new JSONObject();
		ret.put("data", ary);
		return ret;
	}
	
	@Override
	public void doCompile(Session session,BaseDaoNoGenericsImp dao) {
	 
		
	}
	@Override
	public void init(Session session, BaseDaoNoGenericsImp dao, Map<String, String[]> param) {
 
	}

	public List<String> getEmployeeByTableField(Session session, BaseDaoNoGenericsImp dao, List<String> oFieldList) {
		// TODO Auto-generated method stub

		List<String> oList = new ArrayList<String>();

		 
		return oList;
	}
	
	@Override
	public SystemCodeType_Enum getTableCodeType() {
		return SystemCodeType_Enum.Class_application_Code;
	}

	 
}
