package com.supcon.trainWeb.Entity.enumClass;

 
//计划类型
public enum Plan_Enum {

	TrainPlan("TrainPlan"),//培训计划
    ImpPlan("ImpPlan");//培训拆解计划
    private String type;

    Plan_Enum(String type) {
        this.type = (type);
    }
	
    public String toString()
    {
    	return type.toString();
    }
	
}
