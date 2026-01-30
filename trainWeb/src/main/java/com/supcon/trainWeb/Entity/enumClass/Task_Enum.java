package com.supcon.trainWeb.Entity.enumClass;

import com.supcon.commonResource.LangHelper;

public enum Task_Enum {
    RANDOM("4000_37"),
    FIXED("4000_36"),
	EXERCISE("4000_38");

    private String paperType;

    Task_Enum(String paperType) {
        this.setpaperType(paperType);
    }
	
	public String getpaperType() {
		return LangHelper.getMessage(paperType);
	}

	public void setpaperType(String paperType) {
		this.paperType = paperType;
	}
}
