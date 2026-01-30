package com.supcon.TableObj;

public enum TableState {
	applying(0),//   
	NoPass(1),//   
	
	OK(2),//  
	delete(3),
	needSub(4)
	;//  
	
	
	public final int value;

	TableState(int value) {
       this.value = value;
   }

   public int getValue() {
       return value;
   }
}
