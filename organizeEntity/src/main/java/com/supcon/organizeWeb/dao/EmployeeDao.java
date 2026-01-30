package com.supcon.organizeWeb.dao;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.supcon.commonResource.Dao.Impl.BaseDaoImpl;
import com.supcon.commonResource.CommonHelper;
import com.supcon.commonResource.SMUtil;
import com.supcon.organizeEntity.Employee;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.Session;
import org.hibernate.query.NativeQuery;
import org.springframework.stereotype.Component;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
@Component
public class EmployeeDao extends BaseDaoImpl<Employee>{
 

	/**获取考试内所有错题并分页
	 * @param param 传参
	 * @param type  答案类型（课程内或考试）
	 * @param first 分页初始位置
	 * @param maxResult 每页最大数量
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public void getAllEmployee(Session session, JSONObject param,JSONObject ret) {

		String sqlQuery="SELECT EMP.ID as E1,EMP.\"PASSWORD\" as E2,EMP.CERTIFICATENUMBER as E3,EMP.CODE as E4,EMP.NAME as E5,"
				+ "DEP.CODE as E6,DEP.NAME as E7,Q.code as E8,Q.NAME as E9,P.CODE as E10,P.NAME as E11,EMP.USERName as E12 "
				+ "FROM "
				+ "( "
				+ "  SELECT E.ID, E.PARENTDEP, E.QUARTERS,E.\"PASSWORD\",E.CERTIFICATENUMBER,O1.CODE,O1.NAME,O1.DELETED,E.NSTATE,E.USERName "
				+ "  FROM Employee E "
				+ "  JOIN ORGANIZE O1 ON E.ID = O1.ID "
				+ ") AS EMP "
				+ "JOIN "
				+ "( "
				+ "  SELECT D.ID,O2.CODE,O2.NAME "
				+ "  FROM DEPARTMENT D  "
				+ "  JOIN ORGANIZE O2 ON D.ID = O2.ID "
				+ ") AS DEP "
				+ "ON EMP.PARENTDEP = DEP.ID "
				+ "JOIN QUARTERS Q "
				+ "on EMP.QUARTERS = Q.ID "
				+ "JOIN POSITIONITEM P "
				+ "on Q.OWNER = P.ID "
				+ "where EMP.NSTATE =0 and (EMP.DELETED is null or EMP.DELETED = 0)";

		NativeQuery<Object[]> query = session.createSQLQuery(sqlQuery);		
		// 4. 执行查询并封装结果		 
		List<Object[]> results = query.list();
		for (Object[] megs : results) {
			if(megs != null && megs.length > 10) {
				JSONObject obj = new  JSONObject();
				obj.put("id", megs[0]);
				//password-解密
				obj.put("password", SMUtil.smDecrypt((String)megs[1]));
				//CERTIFICATENUMBER-解密
				obj.put("certNumber", SMUtil.smDecrypt((String)megs[2]));
				//人员CODE
				obj.put("code", megs[3]);
				//人员NAME
				obj.put("name", megs[4]);
				//部门CODE
				obj.put("departCode", megs[5]);
				//部门NAME
				obj.put("depart", megs[6]);
				//部门路径
				obj.put("departpath", megs[6]);
				//职位CODE
				obj.put("quartersCode", megs[7]);
				//职位NAME
				obj.put("quarters", megs[8]);
				//职务CODE
				obj.put("positionCode", megs[9]);
				//职务NAME
				obj.put("position", megs[10]);
				//人员Username
				obj.put("userName", megs[11]);
				ret.put((String)megs[0], obj);
			}
		}

	}

	public String getCmd(JSONObject param) {
		String cmd = "";
		String eids = param.getString("eids");
		if(StringUtils.isNotBlank(eids)){
			JSONArray arry = JSONArray.parseArray(eids);
			if(arry != null && arry.size() > 0) {
				for(int i = 0 ;i<arry.size() ;i++){
					String id = arry.getString(i);
					if(StringUtils.isNotBlank(cmd)){
						if(cmd.isEmpty()) {
							cmd+="\'" + id + "\'";//" employee.id=\'"+userId+"\'";
						}else {
							cmd+=",\'" + id + "\'";
						}
					}
				}
			}
		}		

		if(StringUtils.isNotBlank(cmd)){
			cmd =" where a.EMPLOYEE_ID in ("+cmd+") ";
		}
		String startTime = param.getString("startTime");

		if(StringUtils.isNotBlank(startTime)){
			String dataStr = CommonHelper.converTimeStampStrToFormat(startTime, "yyyy-MM-dd");
			if(StringUtils.isNotBlank(dataStr)){
				String str = " a.startTime >= \'"+dataStr+"\' ";
				if(StringUtils.isNotBlank(cmd)){
					cmd +=" and "+str;
				}else{
					cmd = " where " +str;
				}
			}
			
		}

		String endTime = param.getString("endTime");
		if(StringUtils.isNotBlank(endTime)){
			String dataStr = CommonHelper.converTimeStampStrToFormat(endTime, "yyyy-MM-dd");
			if(StringUtils.isNotBlank(dataStr)){
				String str = " a.endTime < \'"+dataStr+"\' ";

				if(StringUtils.isNotBlank(cmd)){
					cmd +=" and "+str;
				}else{
					cmd = " where " +str;
				}
			}
		}

		return cmd;
	}
	
	
	/**获取人员云培训的学习浏览时间
	 * @param param 传参
 	 * @param ret 返回参数
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public void getAllEmployeeBrowerTime(Session session, JSONObject param,Map<String,BigInteger> ret) {
		String cmd = getCmd(param);
		String sqlQuery="SELECT    a.EMPLOYEE_ID, "+
				"SUM(DATEDIFF(second, a.STARTTIME, a.ENDTIME)) AS total_learning_minutes "+
				"FROM "+
				"REMOTERECORD as a  "+ 
				cmd+
				"GROUP BY "+
				"a.EMPLOYEE_ID;";

		NativeQuery<Object[]> query = session.createSQLQuery(sqlQuery);
		// 4. 执行查询并封装结果		 
		List<Object[]> results = query.list();
		for (Object[] megs : results) {
			if(megs != null && megs.length > 1) {
				String eid  = (String)megs[0];
				BigInteger time  = (BigInteger)megs[1];
 				if(StringUtils.isNotBlank(eid) && time != null){
					ret.put(eid, time);
				}
			}
		}

	}

	/**
	 * 获取人员云培训的浏览次数
	 * @param session
	 * @param param 参数
	 * @param ret 返回参数
	 */
	@SuppressWarnings("unchecked")
	public void getAllEmployeeTrainTime(Session session, JSONObject param, Map<String, Integer> ret){
		String cmd = getCmd(param);
		String filter = " a.startTime is not null and a.endtime is not null ";
		if(StringUtils.isNotBlank(cmd)){
			cmd  += " and "+ filter;
		}else{
			cmd  = " where "+ filter;
		}
			
		String sqlQuery = "SELECT a.EMPLOYEE_ID, count(*) from REMOTERECORD as a " + cmd + "GROUP BY a.EMPLOYEE_ID";
		NativeQuery<Object[]> query = session.createSQLQuery(sqlQuery);
		List<Object[]> results = query.list();
		for (Object[] megs : results) {
			if (megs != null && megs.length > 1) {
				String eid = (String) megs[0];
				int time = (int) megs[1];    // 浏览次数
				if (StringUtils.isNotBlank(eid)) {
					ret.put(eid, time);
				}
			}
		}
	}
	
}
