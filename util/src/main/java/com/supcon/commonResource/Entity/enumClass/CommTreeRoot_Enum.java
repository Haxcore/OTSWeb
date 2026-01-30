package com.supcon.commonResource.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

//树的根节点枚举类型，语言配置项要配置对应类型
public enum CommTreeRoot_Enum {
	TalentTreeRoot("TalentTreeRoot"),/*人才库根节点*/
	;
	
    private String code;

    CommTreeRoot_Enum(String judge) {
        this.code = (judge);
    }
	
    public String toString()
    {
    	return LangHelper.getMessage(code);
    } 
 
    
    
}
