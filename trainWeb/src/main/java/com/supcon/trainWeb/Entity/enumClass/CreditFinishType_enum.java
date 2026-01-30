package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/*
 *积分规则完成枚举类型
 * */
public enum CreditFinishType_enum {
	one_day("z_0143"),/*每日*/
	one_week("z_0159"),/*每周*/
	one_month("z_0149"),/*每月*/
	specified_time("x_0139"),/*指定时间*/
	;

    private String state;
    CreditFinishType_enum(String pstate) {
        this.state = (pstate);
    }

    public String getState() {
        return LangHelper.getMessage(state);
    }

    public void setState(String state) {
        this.state = state;
    }

    public String toString()
    {
    	return state.toString();
    }
}
