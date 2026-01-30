package com.supcon.trainWeb.Entity.enumClass;
//表单申请处理管理权限
public enum TrainAuthorityFromCode   {
	//表单类型
	_Apply_Exam("_Apply_Exam"),
	_Apply_Course("_Apply_Course"),
	_Apply_Class("_Apply_Class"),
	_Apply_Lecture("_Apply_Lecture"),
	_Apply_Sgroup("_Apply_Sgroup");
    private String state;

    TrainAuthorityFromCode(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
	
}