package com.supcon.commonResource;

import java.util.ArrayList;
import java.util.List;
    
    
public final class DataTable {
    
       private DataRowCollection rows; //用于保存DataRow的集合对象
       private DataColumnCollection columns; //用于保存DataColumn的对象
       private String tableName; //表名
       private boolean readOnly = false;
       private int nextRowIndex = 0;
      
       private Object tag;
    
       public DataTable() {
           this.columns = new DataColumnCollection();
           this.rows = new DataRowCollection();
           this.rows.setColumns(columns);
         
       }
    
       public DataTable(String dataTableName) {
           this();
           this.tableName = dataTableName;
       }
    
       public int getTotalCount() {
           return rows.size();
       }
    
       public boolean isReadOnly() {
           return this.readOnly;
       }
    
       public void setReadOnly(boolean readOnly) {
           this.readOnly = readOnly;
       }
    
       /**  
        * 功能描述：  返回表名
        * @param    
        */
       public String getTableName() {
           return this.tableName;
       }
    
       /**  
        * 功能描述：  设置表名
        * @param    
        */
       public void setTableName(String tableName) {
           this.tableName = tableName;
       }
    
       /**  
        * 功能描述：  返回该表引用的封装类
        * @param
        * @return: DataRowCollection    
        */
       public DataRowCollection getRows() {
           return this.rows;
       }
    
       public DataColumnCollection getColumns() {
           return this.columns;
       }
    
       /**  
        * 功能描述：  获取指定行指定列的数据
        * @param
        * @return: Object    
        */
    
       public Object getValue(int row,
               String colName) {
           return this.rows.get(row).getValue(colName);
       }
    
       public Object getValue(int row,
               int col) {
           return this.rows.get(row).getValue(col);
       }
    
       /**  
        * 功能描述：  为该表数据新建一行
        * @param
        * @return: DataRow     
        */
       public DataRow newRow()   {
           DataRow tempRow = new DataRow(this);
           nextRowIndex = nextRowIndex < this.rows.size() ? this.rows.size()
                   : nextRowIndex;
           tempRow.setColumns(this.columns);
           tempRow.setRowIndex(nextRowIndex++);
           return tempRow;
       }
    
       public void setValue(int row,
               int col,
               Object value) {
           this.rows.get(row).setValue(col, value);
       }
    
      
    
       /**  
        * @param tag
        */
       public void setTag(Object tag) {
           this.tag = tag;
       }
    
       /**  
        * @return  the tag   
       */
       public Object getTag() {
           return tag;
       }
    
       public DataColumn addColumn(String columnName 
              )  {
           return this.columns.addColumn(columnName );
       }
    
       public boolean addRow(DataRow row)  {
           if (row.getRowIndex() > this.rows.size())
               row.setRowIndex(this.rows.size());
           return this.rows.add(row);
       }
     
    
       
    
       public DataTable select(String tableName,
               String selectField,
               String filterString,
               String groupField) {
           DataTable result = new DataTable();
           //
           return result;
       }
    
 
    
       public Object max(String columns,
               String filter) {
           return null;
       }
    
       public Object min(String columns,
               String filter) {
           return null;
       }
    
       public Object avg(String columns,
               String filter) {
           return null;
       }
    
       public Object max(String columns,
               String filter,
               String groupBy) {
           return null;
       }
    
       public Object min(String columns,
               String filter,
               String groupBy) {
           return null;
       }
    
       public Object avg(String columns,
               String filter,
               String groupBy) {
           return null;
       }
    
       private List<DataColumn> getColumns(String colString) {
           List<DataColumn> columns = new ArrayList<DataColumn>();
    
           return columns;
       }
       public void removeRow(int index) {
    	   rows.remove(index);
       }
       public void removeToIndex(int index) {
    	   rows.removeToIndex(index);
       }
       public void getRowsByIndex(int index) {
    	   rows.getRowsByIndex(index);
       }
       
   }