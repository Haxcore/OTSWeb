<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteOTSNodeDlg" style="display: none">
	<table id="selectOTSNodeTable"></table>
	<div id="selectOTSNodeTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectOTSNodeCallBack = null;
	var g_OpenselecteOTSNodeInner = false;
    function OpenselecteOTSNodeInner(callBack,param) {
        selectOTSNodeCallBack = callBack;
        if (!g_OpenselecteOTSNodeInner) {
        	g_OpenselecteOTSNodeInner = true;
        	$("#selectOTSNodeTable").jqGrid({
        		  url:   '/mainFrame/OtsWeb/queryOtsNode'  ,
        	      datatype: 'local',
        	      mtype: 'post',
        	      height: 500,
        						width:770,
        						postData: {
        		                    "querycolumn": JSON.stringify(['id', 'name',  'code', 'ip', 'remark'  ]), "idcolumn": "id"
        		                },
        					colNames:[ 'ID','<spring:message code="2000_name"/>','<spring:message code="2000_code"/>',' <spring:message code="2001_IP"/>',' <spring:message code="2000_remark"/>'],
        					colModel:[
        						{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
        						{name:'name',  width:100  }, 
        						{name:'code',  width:100 },
        						{name:'ip',  width:100  },
        						{name:'remark',  width:100 }
        					], 
        						viewrecords : true,
        						rowNum:10,
        						rowList:[10,20,30],
        						pager : $("#selectOTSNodeTable_nav"),
        						multiselect: false,
        						   ondblClickRow: function (rowid, irow, iCol, e) {
        							   selectOTSNodeOK();
        			                },
        						loadComplete : function() {
        							var table = this;
        							setTimeout(function(){
        								updatePagerIcons(table);
        							}, 0);
        						} 
        					});
        	$("#selectOTSNodeTable").jqGrid('navGrid', "#selectOTSNodeTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selecteOTSNodeDlg").dialog({
                autoOpen: false,
            	width:800,
                title:'<spring:message code="2001_24"/>',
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
	                    	   selectOTSNodeOK();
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
            $("#selectOTSNodeTable").jqGrid("clearGridData");
            if(!IsNull(param))
            	{ 
            	 console.log("param"+getLanguage("auto_1636")+"");
            $("#selectOTSNodeTable").jqGrid('appendPostData', param);
            	}
    	$("#selectOTSNodeTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
        $("#selecteOTSNodeDlg").dialog("open");
        return false;
    }
    function selectOTSNodeOK() {
    var $jqgrid = $("#selectOTSNodeTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	if(id != null)
    		{
    		selectOTSNodeCallBack($jqgrid.jqGrid('getRowData', id));
    		}
        $("#selecteOTSNodeDlg").dialog("close");
    }
</script>
