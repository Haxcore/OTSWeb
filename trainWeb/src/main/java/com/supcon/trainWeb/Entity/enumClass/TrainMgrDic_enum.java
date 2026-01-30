package com.supcon.trainWeb.Entity.enumClass;

//人事档案字典相关ID
public enum TrainMgrDic_enum {
  
	TrainMgrID("TrainMgrID"),//培训管理
	TrainTagID("TrainTagID");//标签管理
	
    private String state;

    TrainMgrDic_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
