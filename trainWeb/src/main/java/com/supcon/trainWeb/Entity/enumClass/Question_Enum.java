package com.supcon.trainWeb.Entity.enumClass;

 

public enum Question_Enum {

	SingleQuestion("selectquestionexam"),    // 单选题
    MutipleQuestion("mulselectquestionexam"),    // 多选题
    TrueOrFalseQuestion("judgequestionexam"),    // 判断题
	FillQuestion("fillquestionexam"),    // 填空题
	MeterialQuestion("meterialquestionexam"),    // 材料题
    QuestAndAnswer("essayquestionexam"),    // 问答题
	QuestionBlock("questionblock");
    private String state;

    Question_Enum(String pstate) {
        this.state = (pstate);
    }
	
    public String toString()
    {
    	return state.toString();
    }
    
    public static Question_Enum getEmum(String value){
    	Question_Enum[] sd=values();
    	for(Question_Enum emu : sd){
    		if(emu.toString().equals(value)){
    			return emu;
    		}
    	}
    	return null;
    	
    }
	
}
