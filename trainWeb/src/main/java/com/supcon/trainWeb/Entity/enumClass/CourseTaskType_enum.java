package com.supcon.trainWeb.Entity.enumClass;

public enum CourseTaskType_enum {
	examinationtask("examinationtask"),
	scormtask("scormtask"),
	wordtask("wordtask"),
	videotask("videotask"),	
	Questionnairetask("Questionnairetask") ,
	offlinetask("offlinetask"),	
	virtualtask("virtualtask"),
	simtraintask("simtraintask"),
	execisetask("execisetask"), 
	otsexam("otsexam"),
	otstraintask("otstraintask"),
	otstraintaskpractice("otstraintaskpractice"),
	trainPanoTask("trainPanoTask");
    private String state;

    CourseTaskType_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
