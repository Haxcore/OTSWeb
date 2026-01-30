package com.supcon.commonResource;

import java.util.ArrayList;
 
import java.util.List;

public class DataRowCollection {

	private DataColumnCollection columns;

	public DataRowCollection()
	{
		dataRows = new ArrayList<DataRow>();
	}
	private List<DataRow> dataRows;
	
	
	public void setColumns(DataColumnCollection param) {
		// TODO Auto-generated method stub
		columns = param;
	}


	public int size() {
		// TODO Auto-generated method stub
		return dataRows.size();
	}


	public DataRow get(int row) {
		// TODO Auto-generated method stub
		return dataRows.get(row);
	}


	public boolean add(DataRow row) {
		// TODO Auto-generated method stub
		return dataRows.add(row);
		}
	public void remove(int index) {
		dataRows.remove(index);
	}
	public void removeToIndex(int index) {
		for (int i = 0; i<index&&dataRows.size()>0; i--) {
			
			dataRows.remove(i);
		}
	}


	public void getRowsByIndex(int index) {
		List<DataRow> dRows=new ArrayList<>();
		for (int i = index; i < dataRows.size(); i++) {
			dRows.add(dataRows.get(i));
		}
		dataRows=dRows;
	}
	
	
}
