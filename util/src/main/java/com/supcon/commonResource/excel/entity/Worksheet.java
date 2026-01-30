package com.supcon.commonResource.excel.entity;

public class Worksheet {

	private String Name;

	private Table table;

	public String getName() {
		return Name;
	}

	public void setName(String name) {
		Name = name;
	}

	public Table getTable() {
		return table;
	}

	public void setTable(Table table) {
		this.table = table;
	}

	
}
