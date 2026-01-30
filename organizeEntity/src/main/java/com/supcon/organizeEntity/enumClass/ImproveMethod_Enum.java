package com.supcon.organizeEntity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 达标整改措施
 * @author lijiaxin
 *
 */
public enum ImproveMethod_Enum {

	improve_education("x_0043"),    // 学历提升
	internal_adjustment("x_0044"),    // 内部调整
	recruit_employee("x_0045");    // 人员招录
	
	private String state;
	
	ImproveMethod_Enum(String state) {
		this.state = (state);
	}

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}
	
}
