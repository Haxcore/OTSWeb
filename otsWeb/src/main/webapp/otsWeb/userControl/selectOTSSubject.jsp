<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selectOTSSubjectDlg" style="display: none">
	<table id="selectOTSSubjectTable"></table>
	<div id="selectOTSSubjectTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectOTSSubjectCallBack = null;
	var g_OpenselectOTSSubjectInner = false;
	var g_OpenselectOTSSubjectInner_param = null;

    function OpenselectOTSSubjectInner(callBack,param) {

        selectOTSSubjectCallBack = callBack;
        g_OpenselectOTSSubjectInner_param = param;

        if (!g_OpenselectOTSSubjectInner) {
        	g_OpenselectOTSSubjectInner = true;

        	$("#selectOTSSubjectTable").jqGrid({
				url: param['reqUrl'],
				datatype: 'local',
				mtype: 'post',
				height: 500,
				width:770,
				postData: {
					"querycolumn": JSON.stringify(['id', 'name' ]), "idcolumn": "id"
				},
				colNames:[ 'ID','<spring:message code="2001_14"/>' ],
				colModel:[
					{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
					{name:'name', sortable: false, width:100  }  
				], 
				viewrecords : true,
				rowNum:10,
				rowList:[10,20,30],
				pager : $("#selectOTSSubjectTable_nav"),
				multiselect: false,
				ondblClickRow: function (rowid, irow, iCol, e) {
					selectOTSSubjectOK();
				},
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
						updatePagerIcons(table);
					}, 0);
				} 
			});
        	$("#selectOTSSubjectTable").jqGrid('navGrid', "#selectOTSSubjectTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selectOTSSubjectDlg").dialog({
                autoOpen: false,
            	width:800,
                title:'<spring:message code="2001_45"/>',
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:[
	                {
	                    text:"<spring:message code='0000_ok'/>",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () {
	                    	   selectOTSSubjectOK();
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

		var $jqgrid = $("#selectOTSSubjectTable");
		$jqgrid.jqGrid("clearGridData");
		
		$jqgrid.jqGrid('appendPostData', {
			"projectName":param["projectName"],
			"type":param["type"],
			"authType":param["authType"]
		});
    	$("#selectOTSSubjectTable").jqGrid('setGridParam', { 
			datatype: 'json',
			url:g_OpenselectOTSSubjectInner_param.reqUrl
		}).trigger('reloadGrid');
		
        $("#selectOTSSubjectDlg").dialog("open");
        return false;
    }
    function selectOTSSubjectOK() {
    	var $jqgrid = $("#selectOTSSubjectTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	if(id != null){
    		selectOTSSubjectCallBack($jqgrid.jqGrid('getRowData', id));
    	}
        $("#selectOTSSubjectDlg").dialog("close");
    }
</script>
