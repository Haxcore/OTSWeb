package com.supcon.commonResource.Entity.enumClass;

//培训类型发布时的邮件描述枚举类型
public enum TrainTypePublicDesc_Enum {
	public_course("z_0464"),
	public_examination("z_0465"),
	public_questionnaire("z_0466"),
	public_trainClass("z_0467"); 
	
    private String code;

    TrainTypePublicDesc_Enum(String judge) {
        this.code = (judge);
    }
	
    public String toString()
    {
    	return code.toString();
    }
}
