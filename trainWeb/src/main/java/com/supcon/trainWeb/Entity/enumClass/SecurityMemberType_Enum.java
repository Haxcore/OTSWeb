package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 安全人员类型
 * @author lijiaxin
 *
 */
public enum SecurityMemberType_Enum {

	security_management_member("x_0016"),    // 安全管理人员
	special_operation_member("x_0017"),    // 特种作业人员
	high_risk_operation_member("x_0018");    // 其他高风险岗位操作人员
	
	private String state;
	
	SecurityMemberType_Enum(String state) {
		this.state = (state);
	}

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}
	
}
