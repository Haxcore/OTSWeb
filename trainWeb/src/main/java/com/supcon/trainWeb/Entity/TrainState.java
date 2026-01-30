package com.supcon.trainWeb.Entity;

public enum TrainState
{
	nopublish(0),
	publish(1);
	
	
	private final int value;

	TrainState(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
