package com.supcon.authorityWeb.Service;

import com.alibaba.fastjson.JSONObject;
import com.supcon.Mediator.IMediator;
import com.supcon.authorityObj.Entity.Authority;
import com.supcon.authorityObj.Entity.AuthorityGroup;
import com.supcon.authorityObj.Entity.AuthorityItem;
import com.supcon.organizeEntity.RoleGroup;
import org.hibernate.Session;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;

public interface AuthorityMgrService extends BaseService<Authority>{
	    JSONObject addOrUpdataRoleGroup(HttpServletRequest request);

	JSONObject updateRoleGroup(String roleId,
							   String parentid,
							   String code,
							   String name,
							   Session oSession,
							   List<RoleGroup> roleGroupList);

	JSONObject addOrUpdataDepartMember();
		JSONObject queryAuthoritys(HttpServletRequest request);
		String addAuthority(HttpServletRequest request, String data);
		String hasRight(HttpServletRequest request );
		String hasCloudRight(HttpServletRequest request );
		
		JSONObject queryRoleGroups(HttpServletRequest request);
		JSONObject delRoleGroup(HttpServletRequest request);
		AuthorityGroup getAllAuthority();
		JSONObject saveOrUpdateAuthorityItem(AuthorityItem oGroup);
		JSONObject saveOrUpdateAuthorityAuthority(Authority oGroup);
		//AuthorityGroup getAuthorityGroupByDes(String pluginName);
		JSONObject selectAuthorityInit(HttpServletRequest request);
		JSONObject saveAuthorityParam(HttpServletRequest request);
		String deleteAuthority(HttpServletRequest request);
		JSONObject updateAuthrityRange(HttpServletRequest request);
		JSONObject batchUpdateAuthrityRange(HttpServletRequest request);
		
		JSONObject selAuthorityRangeInfo(HttpServletRequest request);
		
		RoleGroup getTargetRoleGroup(Session oSession,String targetId);
		RoleGroup checkTargetUserRole(Session oSession, RoleGroup sassRootRole, String userInfo,boolean needAdd);
		void addSaasCloudAuthority(Session oSession, RoleGroup userRoleGroup, Set<String> userCloudSet, IMediator mediator);
		void delSaasCloudAuthority(Session oSession, String string, RoleGroup userRoleGroup);
		RoleGroup rebuildTargetUserRole(Session oSession, RoleGroup sassRootRole, String userInfo);

	JSONObject getTaskNavAuthority(String id);

	public JSONObject openDesktopAssistant();

}
