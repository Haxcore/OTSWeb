package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**通过条件 考试合格，提交考试
 * @author liyiwei
 *
 */
public enum PassCondition_enum {
	PASSEXAM(0),
	SUBMITED(1);
	
    private int condition;

	PassCondition_enum(int condition) {
        this.setCondition(condition);
    }
	
	public int getCondition() {
		//return LangHelper.getMessage(condition);国际化
		return condition;
		
	}
	public void setCondition(int condition) {
		this.condition = condition;
	}
}
