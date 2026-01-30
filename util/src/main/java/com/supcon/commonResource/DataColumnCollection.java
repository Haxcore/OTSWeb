package com.supcon.commonResource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DataColumnCollection {

	public DataColumnCollection()
	{
		columns = new ArrayList<DataColumn>();
		nameMap = new HashMap<String, DataColumn>();
	}
	private List<DataColumn> columns;
	private HashMap<String, DataColumn> nameMap;
	
	public Boolean add(DataColumn param)
	{
		if(nameMap.containsKey(param.getColumnName() ))
				{
			return false;
				}
		 
		nameMap.put(param.getColumnName(), param);
		columns.add(param);
		
		return true;
		
	}
	
	public List<DataColumn> getColumns() {
		return columns;
	}
	public void setColumns(List<DataColumn> columns) {
		this.columns = columns;
	}
	public HashMap<String, DataColumn> getNameMap() {
		return nameMap;
	}
	public void setNameMap(HashMap<String, DataColumn> nameMap) {
		this.nameMap = nameMap;
	}

	public DataColumn addColumn(String columnName) {
		// TODO Auto-generated method stub
		
		DataColumn oDataColumn = new DataColumn();
		oDataColumn.setColumnName(columnName);
		add(oDataColumn);
		
		return null;
	}

	public DataColumn get(int index) {
		// TODO Auto-generated method stub
		return columns.get(index);
	}
}
