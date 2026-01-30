package com.supcon.authorityWeb.Service;

import javax.servlet.http.HttpServletRequest;

import org.hibernate.Session;

import com.alibaba.fastjson.JSONObject;
import com.supcon.organizeEntity.RoleGroup;

import java.util.List;

public interface RoleGroupService extends BaseService<RoleGroup>{

	JSONObject queryAuthorityByRoleID(HttpServletRequest request);

	JSONObject queryEmployeeByRoleID(HttpServletRequest request);

	JSONObject addEmployeeToRole(HttpServletRequest request, String data, String data2);

	JSONObject addEmployeeToRoleInner(Session oSession, HttpServletRequest request, String nodeId, String data, List<RoleGroup> rgList, boolean rebuild);

	void addEmployeeToRoleInner(Session oSession, String nodeId, String id);

	JSONObject addDepartmentToRole(HttpServletRequest request, String nodeId, String data);

	JSONObject queryDepartmentByRoleID(HttpServletRequest request);

	void delEmployeeInRoleGroup(HttpServletRequest request, String nodeId, String emId);

	void delEmployeeInRoleGroupInner(Session session, HttpServletRequest request, String emId,String nodeId);

	void delDepartmentInRoleGroup(HttpServletRequest request, String nodeId, String depId);

	JSONObject addVisitorToRole(HttpServletRequest request, String nodeId, String data);

	JSONObject queryVisitorByRoleID(HttpServletRequest request);

	void delVisitorInRoleGroup(HttpServletRequest request, String nodeId, String emId);

	JSONObject addVisitorCompanyToRole(HttpServletRequest request, String nodeId, String depId);

	JSONObject queryVisitorCompanyByRoleID(HttpServletRequest request);

	void delVisitorCompanyInRoleGroup(HttpServletRequest request, String nodeId, String emId);

	JSONObject addQuartersToRole(HttpServletRequest request, String nodeId, String data);

	JSONObject queryQuartersByRoleID(HttpServletRequest request);

	void delQuartersInRoleGroup(HttpServletRequest request, String nodeId, String qId);
	
	RoleGroup saasAddEmployeeToRole(Session session,String string, RoleGroup userRoleGroup,boolean rebuild);

	void saasDeleteEmployeeInRole(Session oSession, String userId, RoleGroup userRoleGroup);
}
