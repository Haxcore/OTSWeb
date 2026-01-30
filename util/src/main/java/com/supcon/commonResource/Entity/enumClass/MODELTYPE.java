package com.supcon.commonResource.Entity.enumClass;

public enum MODELTYPE {
	ORGANIZE("organize"),
	MAINFRAME("mainFrame");
	
	private String type;

	MODELTYPE(String type) {
        this.type = (type);
    }
	
    public String toString()
    {
    	return type.toString();
    }
    
}
