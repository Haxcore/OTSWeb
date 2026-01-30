package com.supcon.trainWeb.Entity.enumClass;

public enum ExamError_enum {
	submit("submit"),//提交
	unSubmit("unSubmit"),//未提交
	serverError("serverError"),//服务器异常
	refreshBrowser("refreshBrowser"),//刷新浏览器
	allowed("allowed");//允许再次考试
	
    private String state;

    ExamError_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    	
    }
}
