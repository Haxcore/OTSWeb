package com.supcon.trainWeb.Entity.enumClass;

public enum LecturerType_Enum {
	
	InternalLecturer("auto_1655"),//内部讲师
	Externallecturer("auto_1965");//外部讲师
	
    private String state;

    LecturerType_Enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
	
}
