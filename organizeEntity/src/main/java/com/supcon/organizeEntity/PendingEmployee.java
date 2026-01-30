package com.supcon.organizeEntity;

import java.util.ArrayList;

public class PendingEmployee {

	public boolean TableIsOk;
	
	  private ArrayList<PendingEmployeeItem> pending;
	  
	private String tableid;

	public ArrayList<PendingEmployeeItem> getPending() {
		return pending;
	}

	public void setPending(ArrayList<PendingEmployeeItem> pending) {
		this.pending = pending;
	}

	public String getTableid() {
		return tableid;
	}

	public void setTableid(String tableid) {
		this.tableid = tableid;
	}
}
