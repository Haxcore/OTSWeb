package com.supcon.trainWeb.Entity.enumClass;

public enum OTSTrainBase_enum {
	condition("condition"),//工况
	standard_fault("standard_fault"),//标准故障
	advanced_general_fault("advanced_general_fault"),//高级故障-通用故障
	advanced_degree_fault("advanced_degree_fault");//高级故障-程度故障
	
    private String state;

    OTSTrainBase_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
