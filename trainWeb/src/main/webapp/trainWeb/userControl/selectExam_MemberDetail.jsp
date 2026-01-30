<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div id="EmployeeListDlg" style="display: none">
	<div class="row-fluid">
			<table id="EmployeeListDlg-table"></table>
			<div id="EmployeeListDlg-table-pager"></div>
	</div>	
</div>

<script type="text/javascript" language="javascript">



    function openExam_memberDetail(param) {
    	
 
    	//详细报告集合窗口
    	$("#EmployeeListDlg-table").jqGrid(
    					{
    						url : param["url"],
    						datatype : 'local',
    						mtype : 'post',
    						autoWidth:true,
    						height : 500,
    						width : parent.getContentWidth()*0.54,
    						postData : {
    							"querycolumn" : JSON.stringify([ 'id', 'name',
    									'state', 'time' ]),
    							"idcolumn" : "id"
    						},
    						colNames : [ 'ID', ''+getLanguage('2001_16')+'', ''+getLanguage('4000_28')+'', ''+getLanguage('auto_1409')+'', ''+getLanguage('4000_07')+'' 
    								 ],
    						colModel : [ {
    							name : 'id',
    							hidden : true,
    							sorttype : "int",
    							editable : true,
    						}, {
    							name : 'name',
    						}, {
    							name : 'state',
    							formatter : function(cellvalue,
    									options, rowObject) {
    								debugger;
    								if(cellvalue){
    									return ''+getLanguage('4000_38')+'';
    								}else{
    									return ''+getLanguage('auto_1765')+'';
    								}
    							}
    						}, {
    							name : 'time',
    						}, {
    							name : 'oper',
    							formatter : function(cellvalue,
    									options, rowObject) {
    						 
    			 					//打开详细报告
    			 					
    								var detailFunc = "onclick=\"openDetailReport('"+rowObject+"')\"";
    								return  '<div class="btn-group" >' +
    							 
    								"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '"+ options.rowId + "'  >"+getLanguage("auto_2019")+"</button></div>"
    									+"</div>"
    								;
    							}
    						} 
    						],
    						viewrecords : true,
    						rowNum : 30,
    						rowList : [ 30, 50, 100 ],			
    						sortname:"code",
    						sortorder:'asc',
    						pager : $("#EmployeeListDlg-table-pager"),
    						 
    						loadComplete : function() {
    							var table = this;
    							setTimeout(function() {
    								updatePagerIcons(table);
    							}, 0);
    						}
    					});

    			$("#EmployeeListDlg-table").jqGrid('navGrid',"#EmployeeListDlg-table-pager",
    					{ //navbar options
    						edit :false,
    						editicon : 'ace-icon fa fa-pencil blue',
    						add : false,
    						addicon : 'ace-icon fa fa-plus-circle purple',
    						search : false,
    						editfunc : function() { 
    						},
    						addfunc : function() { 
    					
    						},
    						del : false,
    						delfunc : function() { 
    						},
    						delicon : 'ace-icon fa fa-trash-o red',
    						refresh : true,
    						refreshicon : 'ace-icon fa fa-refresh green'
    					});
    			$("#EmployeeListDlg").dialog(
    					{
    						closeText : ""+getLanguage("0000_close")+"",
    						autoOpen : false,
    						width :parent.getContentWidth()*0.56,
    						modal : true,
    						appendTo:"form",
    						resizable : true,
    						title : ""+getLanguage("auto_655")+"",
    						buttons : [
    								{
    									text : "<spring:message code='0000_cancle'/>",
    									"class" : "btn btn-default btn-minier",
    									click : function() {
    										$(this).dialog("close");
    									}
    								} ],
    						close : function() {
    						}
    					});
            
        $("#EmployeeListDlg-table").jqGrid('appendPostData',param);

        $("#EmployeeListDlg-table").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        
        $("#EmployeeListDlg").dialog("open");
        return false;
    }
	//打开详细报告
	function openDetailReport(target) {
		//判断是否有报告
		var strs=target.split(",");
		var param={"id":strs[0],"memberId":""};
		if(strs[2]=="true"){
			window.top.openExaminationReport(param);
		}else{
			OpenMsgDlg(""+getLanguage("auto_1765")+"");
		}

	}
</script>
