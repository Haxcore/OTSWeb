package com.supcon.organizeEntity;

public enum EmployeeState {

	WORK (1),//在职
	LEAVE(2); //离职
	private final int value; 
	EmployeeState(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
    
}
