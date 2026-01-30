package com.supcon.commonResource.Entity.enumClass;

public enum Boolean_Enum {
	NULL(""),/*空,针对真假外的为选择情况*/
	TRUE("true"),/*true*/
	FALSE("false");/*false*/
    private String judge;

    Boolean_Enum(String judge) {
        this.judge = (judge);
    }
	
    public String toString()
    {
    	return judge.toString();
    }
}
