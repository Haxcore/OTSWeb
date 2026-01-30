<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteTrainGoalDlg" style="display: none">
	<table id="selectTrainGoalTable"></table>
	<div id="selectTrainGoalTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectTrainGoalCallBack = null;
	var g_OpenselecteTrainGoalInner = false;
    function OpenselecteTrainGoalInner(callBack ) {
        selectTrainGoalCallBack = callBack;
        if (!g_OpenselecteTrainGoalInner) {
        	g_OpenselecteTrainGoalInner = true;
        	$("#selectTrainGoalTable").jqGrid({
        		url : '/mainFrame/trainWeb/plan/queryTrainGoal',
				 
        	      datatype: 'local',
        	      mtype: 'post',
        	      height: 500,
        						width:900,
        						postData : {
        							"querycolumn" : JSON.stringify([ 'id', 'title', 'content',
        								'standard' ,'condition', 'remark', 'creater' ,'createtime'  ]),
        							"idcolumn" : "id"
        						},
        						colNames : [ 'ID',''+getLanguage('auto_964')+'', ''+getLanguage('auto_2349')+'', ''+getLanguage('auto_2350')+'', ''+getLanguage('auto_2351')+'', ''+getLanguage('4000_44')+'' ,''+getLanguage('4000_04')+'',''+getLanguage('auto_2352')+''],
        						colModel : [
        						{
        							name : 'id',
        							width : 60,
        							hidden : true,  
        							editable : true
        						}, {
        							name : 'title' 
        							 
        						}, {
        							name : 'content' 
        							 
        						}, {
        							name : 'standard' 
        						}, {
        							name : 'condition' 
        						} , {
        							name : 'remark' 
        						} , {
        							name : 'creater' 
        						} , {
        							name : 'createtime' 
        						} ],
        						viewrecords : true,
        						rowNum:30,
        						rowList:[30,50,100],
        						pager : $("#selectTrainGoalTable_nav"),
        						multiselect: false,
        						   ondblClickRow: function (rowid, irow, iCol, e) {
        							   selectTrainGoalOK();
        			                },
        						loadComplete : function() {
        							var table = this;
        							setTimeout(function(){
        								updatePagerIcons(table);
        							}, 0);
        						} 
        					});
        	$("#selectTrainGoalTable").jqGrid('navGrid', "#selectTrainGoalTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selecteTrainGoalDlg").dialog({
                autoOpen: false,
            	width:930,
                title:''+getLanguage('3000_135')+'',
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
	                    	 
	                    	   selectTrainGoalOK();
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
            $("#selectTrainGoalTable").jqGrid("clearGridData");
             
    	$("#selectTrainGoalTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        $("#selecteTrainGoalDlg").dialog("open");
        return false;
    }
    function selectTrainGoalOK() {
    var $jqgrid = $("#selectTrainGoalTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	if(id != null)
    		{
    		selectTrainGoalCallBack($jqgrid.jqGrid('getRowData', id));
    		}
        $("#selecteTrainGoalDlg").dialog("close");
    }
</script>
