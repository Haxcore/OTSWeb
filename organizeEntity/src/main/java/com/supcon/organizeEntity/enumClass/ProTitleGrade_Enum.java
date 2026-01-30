package com.supcon.organizeEntity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 职称级别枚举
 * @author lijiaxin
 *
 */
public enum ProTitleGrade_Enum {

	employee_level("x_0029"),    // 员级
	assistant_level("x_0030"),    // 助理级（初级）
	intermediate_level("x_0031"),    // 中级
	senior_level("x_0032"),    // 副高（高级）
	professor_level("x_0033"),    // 正高（教授级）
	none("degree_6");    // 无
	
	private String state;
	
	ProTitleGrade_Enum(String state) {
		this.state = (state);
	}

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}
	
}
