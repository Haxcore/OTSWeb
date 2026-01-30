package com.supcon.organizeEntity.enumClass;

public enum Employee_enum {

	_Default_8bit_PWD("********");
    private String state;

    Employee_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
