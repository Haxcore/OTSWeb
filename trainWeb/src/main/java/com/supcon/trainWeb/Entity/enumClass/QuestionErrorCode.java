package com.supcon.trainWeb.Entity.enumClass;

public enum QuestionErrorCode {
	NOEQUAL("QuestionErrorCode_noEqual"),
    PERANSWERISERROR("QuestionErrorCode_PERANSWERISERROR"),
    TIMEERROR("QuestionErrorCode_TIMEERROR") ;
    
    private String state;

    QuestionErrorCode(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
