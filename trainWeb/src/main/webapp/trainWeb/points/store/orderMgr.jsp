<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<style>
.rownav{
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    margin-bottom: 15px;
}
.formNav{
    display: flex;
    align-items: center;
    width: 25%;
}
.formNav .filter_label{
    width: 120px;
    text-align: right;
}
.formNav .filter_container{
    flex: 1;
}
.orderMgrBtn .btn-primary[disabled]{
    color: #fff !important;
}
.ui-jqgrid tr td {
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
</style>
</head>
<body>
	<form class="baseInfoPage">
	<%@ include file="../../../commonResource/jsp/head.jsp"%>

        <div class="rownav">
			<div class="formNav">
                <div class="filter_label"><spring:message code="x_0140"/>：</div>
                <div class="filter_container"><input type="text" id="filter_orderid" style="width: 90%;" class="filter_cell"></div>
            </div>
            <div  class="formNav">
                <div class="filter_label"><spring:message code="y_0125"/>：</div>
                <div class="filter_container">
					<input type="text" id="filter_startTime" placeholder="yyyy-MM-dd" style="width: 90%;" class="needtime_start filter_cell" />
                </div>
            </div>
            <div  class="formNav">
                <div class="filter_label"><spring:message code="y_0126"/>：</div>
                <div class="filter_container">
					<input type="text" id="filter_endTime" placeholder="yyyy-MM-dd" style="width: 90%;" class="needtime_end filter_cell" />
                </div>
            </div>
            <div class="formNav" >
				<button type="button" class="btn btn-primary btn-sm" id="query" style="margin-left: 20px;"><spring:message code="0000_query"/></button>
				<button type="button" class="newBtn btn-reset btn-sm" id="clear"><spring:message code="0000_clear"/></button>
            </div>
		</div>
		<table id="orderTable"></table>
        <div id="orderTable_pager"></div>

	</form>

<script type="text/javascript">

	var parentId = ''
    
	$(function() {
		
        parentId = GetRequest()["id"];

        $("#query").click(function() {
            const start = $('#filter_startTime').val()
            const end = $('#filter_endTime').val()
            if(start && end && start >= end){
                OpenMsgDlg(''+getLanguage('auto_2037'))
                return
            }
            reloadGrid();
        })
        $("#clear").click(function() {
            $(".filter_cell").val("");
        })
        
        $('#filter_startTime').datepicker({
            language : getDatepickerLanguageType(),
            autoclose : true,
            todayHighlight : true,
            format : "yyyy-mm-dd",
        })
        $('#filter_endTime').datepicker({
            language : getDatepickerLanguageType(),
            autoclose : true,
            todayHighlight : true,
            format : "yyyy-mm-dd",
        })

        $("#orderTable").jqGrid({
            url : "/mainFrame/trainWeb/creditMall/queryCreditOrder",
            datatype : 'local',
            mtype : 'post',
            postData : {
                "querycolumn": JSON.stringify(['id', 'orderid','employee',  "goodsStyle","goodsSpecific", 'number', 'unitPrice', 'totalPrice',  'remark','state','createTime', ]),
                "idcolumn" : "id",
                "id" : parentId
            },
            colNames : [ 'ID',''+getLanguage('x_0140')+'',''+getLanguage('x_0142'),''+getLanguage('y_0131'),''+getLanguage('y_0133'),''+getLanguage('x_0143')+'',
                ''+getLanguage('x_0144')+'',''+getLanguage('x_0145')+'',''+getLanguage('4000_44')+'',''+getLanguage('x_0146')+'',
                ''+getLanguage('x_0141')+'',''+getLanguage('4000_07')+''],
            colModel : [
                    {
                        name : 'id',
                        index : "id",
                        hidden : true,
                        sortType : "int", 
                        width : 0,
                        sortable: false,
                    },{
                        name:'orderid',
                        width : 150,
                        sortable: false,
                    },{
                        name:'employee',
                        width : 110,
                        sortable: false,
                    },{
                        name:'goodsStyle',
                        width : 110,
                        sortable: false,
                    },{
                        name:'goodsSpecific',
                        width : 110,
                        sortable: false,
                    },{
                        name:'number',
                        width : 60,
                        sortable: false,
                    },{
                        name:'unitPrice',
                        width : 60,
                        sortable: false,
                    },{
                        name:'totalPrice',
                        width : 60,
                        sortable: false,
                    },{
                        name:'remark',
                        width : 150,
                        sortable: false,
                    },{
                        name:'state',
                        width : 85,
                        sortable: false,
                    },{
                        name:'createTime',
                        width : 110,
                        sortable: false,
                    },
                    {
                        name:'oper',
                        width : 130,
                        sortable: false,
                    	formatter: function (cellvalue, options, rowObject) {

                            var Fun = "onclick=hanlerEditOrder(this)";
                            var state = rowObject[9] == ''+getLanguage('z_0056') ? true :false
                    		return '<div class="btn-group orderMgrBtn" >' 
                    			+ "<button " 
                    			+ "type='button' class='btn btn-primary btn-sm "  + "'  " 
                                + Fun 
                    			+ " rowid= '" 
                                + options.rowId 
                                +" ' "+ (state ? 'disabled' :'')
                    			+ ">"+getLanguage('y_0127')+"</button>"
                    			+ "</div>"
                    			;
                    	}
                    }
                ],
            viewrecords : true,
            pager : $("#orderTable_pager"),
            rowNum : 30,
            rowList : [ 30, 50, 100 ],
            sortname: "createTime",
            sortorder: "desc",
            loadComplete: function() {
            }
        });
        $("#orderTable").jqGrid('navGrid', "#orderTable_pager",{
            edit :false,
            add : false,
            search : false,
            del : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
            
        setJqgridWidthAutoAttr("orderTable", "orderTable_pager");
        resizeGirdHeight("orderTable");
        reloadGrid()
	
	})

    function hanlerEditOrder(target) {
        let id = $(target).attr('rowid')
        var rowData = $("#orderTable").jqGrid('getRowData', id);
        if(rowData.state == ''+getLanguage('z_0056')){
            return
        }

        OpenConfirmDlg( ""+getLanguage('y_0128'), function() {
            PostRequest("/mainFrame/trainWeb/creditMall/editCreditOrder",function(data) {
                if (data["result"] !== 'Failed') {
                    reloadGrid()
                }else if(data["param"]){
                    OpenMsgDlg(data["param"]);
                }
            }, {id,state:1});
        });
        
    }
	function reloadGrid(params) {
		let param  = {
            id: parentId,
            orderid: $("#filter_orderid").val(),
            startTime: $("#filter_startTime").val(),
            endTime: $("#filter_endTime").val()
        }
        $('#orderTable').jqGrid("clearGridData");
        $("#orderTable").jqGrid('appendPostData', param);
        $("#orderTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
	}
</script>
</body>
</html>
