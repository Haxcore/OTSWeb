package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

/**考试进行状态（已完成、未开始）
 * @author liyiwei
 *	2019-12-30
 */
public enum ExaminationState_enum {
	    DONE("4000_38"),
	    NotStarted("4000_39");

	
	    private String state;

	    ExaminationState_enum(String state) {
	        this.setState(state);
	    }
		
		public String getState() {
			return LangHelper.getMessage(state);
		}

		public void setState(String state) {
			this.state = state;
		}
}
