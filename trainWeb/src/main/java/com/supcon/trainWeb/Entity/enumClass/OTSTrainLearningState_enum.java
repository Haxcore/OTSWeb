package com.supcon.trainWeb.Entity.enumClass;

/**
 * 
 * @author chenzhuo
 *OTS培训的考试状态
 */
public enum OTSTrainLearningState_enum {
	nostart("nostart"),/*未开始*/
	starting("starting"),/*进行中*/
	overcome("overcome"),/*已完成*/
	eaxmerror("eaxmerror");/*考试异常*/
    private String state;

    OTSTrainLearningState_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
