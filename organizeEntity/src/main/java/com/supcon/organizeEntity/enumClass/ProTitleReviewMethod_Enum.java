package com.supcon.organizeEntity.enumClass;

import com.supcon.commonResource.LangHelper;

/**
 * 职称评审方式枚举
 * @author lijiaxin
 *
 */
public enum ProTitleReviewMethod_Enum {

	review("x_0034"),    // 评审
	exam("3000_79"),    // 考试
	specially_approved("x_0035"),    // 特批
	preliminary_determined("x_0036"),    // 初定
	other("x_0037");    // 其它
	
	private String state;
	
	ProTitleReviewMethod_Enum(String state) {
		this.state = (state);
	}

	public String getState() {
		return LangHelper.getMessage(state);
	}

	public void setState(String state) {
		this.state = state;
	}
	
}
