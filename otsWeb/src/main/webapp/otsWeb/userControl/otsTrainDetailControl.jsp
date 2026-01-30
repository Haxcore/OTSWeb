<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="OTSTrainControl" style="display: none">
	<table id="OTSTrainTable"></table>
	<div id="OTSTrainTable_nav"></div>
</div>

<script type="text/javascript" language="javascript">

    var OTSTrainTable_CallBack = null;
    var OTSTrainTable_param = {};
    var OTSTrainTable_Inner = false;
    var OTSTrainTable_Dlg = null;
    
    function openOTSTrainControlInner(callBack,param) {

        OTSTrainTable_CallBack = callBack;
        OTSTrainTable_param = param

        if (!OTSTrainTable_Inner) {
            OTSTrainTable_Inner = true;
            
        	$("#OTSTrainTable").jqGrid({
                url:'/mainFrame/OtsWeb/getEmployeeBrowseDetail',
                datatype: 'local',
                mtype: 'post',
                height: 490,
                width:getClientWidth()*0.5,
                postData: {
                    "querycolumn": JSON.stringify(['id', 'name',  'code', 'startTime', 'endTime','oper']),
                    "idcolumn": "id",
                    id:OTSTrainTable_param.userid,
                    startTime:OTSTrainTable_param.startTime,
                    endTime:OTSTrainTable_param.endTime,
                },
                colNames:[ 'ID','<spring:message code="2001_16"/>','<spring:message code="h_code"/>',' <spring:message code="0000_starttime"/>','<spring:message code="0000_endtime"/>','<spring:message code="x_0821"/>'],
                colModel:[
                    {name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                    {name:'name',  width:100,sortable:false,  }, 
                    {name:'code',  width:100,sortable:false, },
                    {name:'startTime', width:100,sortable:false,
                        formatter : function(cellvalue,options, rowObject) {
                            return	timeNumberToDate(cellvalue,true);
                        },
                    },
                    {name:'endTime',  width:100,sortable:false,
                        formatter : function(cellvalue,options, rowObject) {
                            return	timeNumberToDate(cellvalue,true);
                        },
                    },{name:'oper',  width:100,sortable:false,
                        formatter : function(cellvalue,options, rowObject) {
                            let result = rowObject[4] && rowObject[3] ? (rowObject[4]-rowObject[3])/1000 : ''
                            return	formatSeconds (result);
                        },
                    }
                ], 
                sortname:"startTime",
			    sortorder:'desc',
                viewrecords : true,
                rowNum:20,
                rowList:[20,30,50],
                pager : $("#OTSTrainTable_nav"),
                multiselect: false,
                loadComplete : function() {
                    var table = this;
                    setTimeout(function(){
                        updatePagerIcons(table);
                    }, 0);
                } 
            });
        	$("#OTSTrainTable").jqGrid('navGrid', "#OTSTrainTable_nav" ,{
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false, 
        		refresh: true,
                refreshicon : 'ace-icon fa fa-refresh green'  
            });
            OTSTrainTable_Dlg = $("#OTSTrainControl").dialog({
                autoOpen: false,
            	width:getClientWidth()*0.52,
                title:'<spring:message code="auto_655"/>',
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:[
	                {
	                    text:"<spring:message code='0000_ok'/>",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () {
                            OTSTrainTable_Dlg.dialog("close");
	                    }
	                },
	                {
	                    text:"<spring:message code='0000_cancle'/>",
	                    "class": "btn btn-default btn-minier",
	                    click: function () {
	                        OTSTrainTable_Dlg.dialog("close");
	                    }
	                }
	            ]  ,
                close: function () {
                    OTSTrainTable_Dlg.dialog("close");
                }
            });
        }
        
        $('#OTSTrainTable').jqGrid("clearGridData");
        $("#OTSTrainTable").jqGrid('appendPostData', {
            id:OTSTrainTable_param.userid,
            startTime:OTSTrainTable_param.startTime,
            endTime:OTSTrainTable_param.endTime,
        });
        $("#OTSTrainTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
        $("#OTSTrainControl").dialog("open");
        return false;
    }
</script>
