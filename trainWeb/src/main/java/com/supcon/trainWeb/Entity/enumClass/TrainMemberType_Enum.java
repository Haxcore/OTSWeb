package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**培训成员类型 人员与部门
 * @author liyiwei
 * 2019-12-30
 */
public enum TrainMemberType_Enum {
    employee("4000_22"),
    departMent("4000_23"),
	quarter("auto_1694");

    private String state;

    TrainMemberType_Enum (String state) {
        this.setMemberType(state);
    }
	
	public String getMemberType() {
		return LangHelper.getMessage(state);
	}

	public void setMemberType(String state) {
		this.state = state;
	}
}
