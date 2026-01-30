package com.supcon.commonResource.Entity;

public enum CommonAuthorityCode   {
 
	_Data_Center("_Data_Center"),//数据中心
	_Web_Chat("_Web_Chat");//培训交流
 
    private String state;

    CommonAuthorityCode(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
	
}