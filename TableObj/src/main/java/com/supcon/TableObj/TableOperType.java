package com.supcon.TableObj;

public enum TableOperType {

	 APPLYTYPE(1),// 审批任务
	  DELEGATETYPE(2),// 委托任务
	  NOTIFYTYPE(3),// 抄送任务
	  REINIT(4),// 重制定
	  RELEGATE(5);// 委托
	
	private final int value;

	TableOperType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
    
}
