package com.supcon.trainWeb.Entity.enumClass;

/**
 * 
 * @author chenzhuo
 *OTS培训的考试发布状态
 */
public enum OTSTrainPState_enum {
	nopublish("nopublish"),/*未发布*/
	publishSuccess("published"),/*发布成功*/
	publishError("publishError");/*发布异常*/

	private String state;

	OTSTrainPState_enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
}
