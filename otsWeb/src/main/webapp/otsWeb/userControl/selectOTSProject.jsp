<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteOTSProjectDlg" style="display: none">
	<table id="selectOTSProjectTable"></table>
	<div id="selectOTSProjectTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">

    var selectOTSProjectCallBack = null;
	var g_OpenselecteOTSProjectInner = false;
	var g_OpenselecteOTSProjectInner_param = null;


    function OpenselecteOTSProjectInner(callBack,param) {

        selectOTSProjectCallBack = callBack;
        g_OpenselecteOTSProjectInner_param = param;

        if (!g_OpenselecteOTSProjectInner) {
        	g_OpenselecteOTSProjectInner = true;
        	$("#selectOTSProjectTable").jqGrid({
        		url:param['reqUrl'],
        	    datatype: 'local',
        	    mtype: 'post',
        	    height: 500,
				width:770,
				postData: {
					"querycolumn": JSON.stringify(['id', 'name' ]), "idcolumn": "id"
				},
				colNames:[ 'ID','<spring:message code="2001_26"/>' ],
				colModel:[
					{name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
					{name:'name', width:100,sortable: false,formatter : function(cellvalue,options, rowObject) {										
						//格式化工程名称
						// var pname=cellvalue.substring(cellvalue.indexOf("_")+1,cellvalue.lastIndexOf("."));
						var pname=cellvalue;
						if(cellvalue.lastIndexOf(".") != -1){
							pname=cellvalue.substring(0,cellvalue.lastIndexOf(".")).replaceAll("LOG_","");
						}
						
						return pname;
					}}  
				], 
				viewrecords : true,
				rowNum:10,
				rowList:[10,20,30],
				pager : $("#selectOTSProjectTable_nav"),
				multiselect: false,
				ondblClickRow: function (rowid, irow, iCol, e) {
						selectOTSProjectOK();
					},
				loadComplete : function() {
					var table = this;
					setTimeout(function(){
						updatePagerIcons(table);
					}, 0);
				} 
			});
        	$("#selectOTSProjectTable").jqGrid('navGrid', "#selectOTSProjectTable_nav" ,
        			{ 	//navbar options
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });
            $("#selecteOTSProjectDlg").dialog({
                autoOpen: false,
            	width:800,
                title:'<spring:message code="2001_44"/>',
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:[
	                {
	                    text:"<spring:message code='0000_ok'/>",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () {
	                    	   selectOTSProjectOK();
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

       	var $jqgrid = $("#selectOTSProjectTable");
	    $jqgrid.jqGrid("clearGridData");

        $jqgrid.jqGrid('appendPostData', {
			"otsnodeid":param["otsNodeid"],
			"type":param["type"],
			"authType":param["authType"]
		});
    	$("#selectOTSProjectTable").jqGrid('setGridParam', { 
			datatype: 'json',
			url:g_OpenselecteOTSProjectInner_param.reqUrl
		}).trigger('reloadGrid');
        $("#selecteOTSProjectDlg").dialog("open");
        return false;
    }
    function selectOTSProjectOK() {
    var $jqgrid = $("#selectOTSProjectTable");
    	var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
    	if(id != null)
    		{
    		selectOTSProjectCallBack($jqgrid.jqGrid('getRowData', id));
    		}
        $("#selecteOTSProjectDlg").dialog("close");
    }
</script>
