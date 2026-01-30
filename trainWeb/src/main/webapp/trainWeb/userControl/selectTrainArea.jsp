<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteTrainAreaDlg" style="display: none">
	<table id="selectTrainAreaTable"></table>
	<div id="selectTrainAreaTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectTrainAreaCallBack = null;
	var g_OpenselecteTrainAreaInner = false;
    function OpenselecteTrainAreaInner(callBack ) {
        selectTrainAreaCallBack = callBack;
        if (!g_OpenselecteTrainAreaInner) {
        	g_OpenselecteTrainAreaInner = true;
        	$("#selectTrainAreaTable").jqGrid({
        		url : '/mainFrame/trainWeb/selectTrainSpace',
				 
        	      datatype: 'local',
        	      mtype: 'post',
        	      height: 500,
        						width:900,
        						postData : {
        							"querycolumn" : JSON.stringify([ 'id', "name",
    									"remark"  ]),
        							"idcolumn" : "id"
        						},
        						colNames : [ 'ID',""+getLanguage("auto_2344")+"", ""+getLanguage("4000_44")+""],
        						colModel : [
        						{
        							name : 'id',
        							width : 60,
        							hidden : true,  
        							editable : true
        						},  {
        							name : 'name',width:400
        						}, {
        							name : 'remark',width:400
        						} ],
        						viewrecords : true,
        						rowNum:10,
        						rowList:[10,20,30],
        						pager : $("#selectTrainAreaTable_nav"),
        						multiselect: false,
        						   ondblClickRow: function (rowid, irow, iCol, e) {
        							   selectTrainAreaOK();
        			                },
        						loadComplete : function() {
        							var table = this;
        							setTimeout(function(){
        								updatePagerIcons(table);
        							}, 0);
        						} 
        					});
        	$("#selectTrainAreaTable").jqGrid('navGrid', "#selectTrainAreaTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selecteTrainAreaDlg").dialog({
                autoOpen: false,
            	width:930,
                title:''+getLanguage('auto_2344')+'',
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:[
	                {
	                    text:"<spring:message code='0000_ok'/>",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () {
	                    	   selectTrainAreaOK();
	                    }
	                },
	 {
	                    text:"<spring:message code='0000_cancle'/>",
	                    "class": "btn btn-default btn-minier",
	                    click: function () {
	                        $(this).dialog("close");
	                    }
	                }
	            ]  ,
                close: function () {
                }
            });
        }
            $("#selectTrainAreaTable").jqGrid("clearGridData");
             
    	$("#selectTrainAreaTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        $("#selecteTrainAreaDlg").dialog("open");
        return false;
    }
    function selectTrainAreaOK() {
    var $jqgrid = $("#selectTrainAreaTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	if(id != null)
    		{
    		selectTrainAreaCallBack($jqgrid.jqGrid('getRowData', id));
    		}
        $("#selecteTrainAreaDlg").dialog("close");
    }
</script>
