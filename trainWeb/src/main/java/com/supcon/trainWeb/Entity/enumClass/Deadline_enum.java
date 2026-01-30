package com.supcon.trainWeb.Entity.enumClass;

public enum Deadline_enum {
		UNLIMIT(0),
		APPOINT(1);

	    private int condition;
	
	    Deadline_enum(int condition) {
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
