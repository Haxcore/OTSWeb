<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<style>
.header{
    margin-bottom: 10px;
    display: flex;
    align-items: center;
}
.btn-group{
    margin-left: 40px;
}
.filterlabel{
    display: flex;
    align-items: center;
}
.filterlabel input{
    width: 300px;
}
</style>
</head>
<body>
	<form class="tasksPage">
	<%@ include file="../../../commonResource/jsp/head.jsp"%>

        <div class="header">
            <div class="filterlabel">
                <div style="width: 50px;"><spring:message code="4000_16"/>：</div>
                <input type="text" id="filter_name">
            </div>
            <div class="btn-group">
                <button  type="button" class="btn btn-primary" id="add"><spring:message code="y_0139"/></button>
                <button  type="button" class="btn btn-primary" id="query"><spring:message code="0000_query"/></button>
                <button  type="button" class="newBtn btn-reset" id="clear"><spring:message code="0000_clear"/></button>
            </div>
        </div>
        <table id="tasksTable"></table>
        <div id="tasksTable_pager"></div>

        <div id="reftTrainBasicDlg">
            <table id="reftTrainBasicTable"></table>
            <div id="reftTrainBasicTable_nav"></div>
        </div>
	</form>

<script type="text/javascript">

    var specialtype = GetRequest()["specialtype"]
    var typeIndex = GetRequest()["typeIndex"]
    var reftTrainBasicDlg = null
    var reftTrainBasicList = []

    $(function() {

        $("#tasksTable").jqGrid({
            url : '/mainFrame/trainWeb/creditMall/queryCreditPointTask',
            datatype : 'local',
            mtype : 'post',
            jsonReader: {
                root: function (obj) {  
                    return obj.data;
                },
                id: 'id'  
            },
            postData : {
                id:GetRequest()["id"],
                "idcolumn" : "id"
            },
            colNames : [ 'ID',getLanguage('y_0140'),getLanguage('y_0141'),getLanguage('y_0142'),getLanguage('y_0143'),getLanguage('y_0144'),"finishTypeIndex",getLanguage('0000_starttime'),getLanguage('0000_endtime'),getLanguage('y_0145'),getLanguage('y_0146'),getLanguage('4000_44'),getLanguage('4000_07'),],
            colModel : [ {
                name : 'id',
                width : 60,
                hidden : true,
                sorttype : "int",
                editable : true
            },{
                name : 'name',
                width : 80,
                sortable: false,
            },{
                name : 'particleCredit',
                width : 50
            },{
                name : 'overcomeCredit',
                width : 50
            },{
                name : 'maxCredit',
                width : 50,
            },{
                name : 'finishType',
                width : 50,
                sortable: false,
            },{
                name : 'finishTypeIndex',
                width : 50,
                hidden : true,
            },{
                name : 'startTime',
                width : 60,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },{
                name : 'endTime',
                width : 60,
                formatter: function(cellVall) {
                    return timeNumberToDate(cellVall);
                }
            },{
                name : 'memberList',
                width : 60,
                sortable: false,
                formatter : function(cellvalue,options, rowObject) {
                    var Edit = "onclick=handlerMember(event,this)";
                    var id= rowObject.id
                    var isPublic =sessionStorage.getItem('currentPointIsPublic')
                    return	isPublic==0 ? '<div class="table-btns" >'
                    + "<button type='button' class='btn btn-primary'  " + Edit +  " rowid= '" + id + "' >"+getLanguage("auto_2008")+"</button>"
                    +"</div>" : getLanguage("4000_08")
                }
            },
            {
                name : 'refTrainBasic',
                width : 70,
                sortable: false,
                formatter : function(cellvalue,options, rowObject) {
                    let arr = rowObject.refTrainBasic
                    let param  = encodeURIComponent(JSON.stringify(arr))
                    var Edit = "onclick=\"handlerTrainBasic(event,'"+param+"')\"";
                    var id= rowObject.id
                    return	specialtype==1 ? '<div class="table-btns" >' 
                    + "<button type='button' class='btn btn-primary'  " + Edit +  " >"+getLanguage("auto_2008")+"</button>"
                    +"</div>": ''
                }
            },{
                name : 'profile',
                width : 70,
                sortable: false,
            },{
                name : 'oper',
                search:false,
                width : 120,
                sortable: false,
                title:false,
                classes: "toolTipCell",
                formatter : function(cellvalue,options, rowObject) {
                    let arr = rowObject.refTrainBasic
                    let param  = encodeURIComponent(JSON.stringify(arr))
                    var Delete = "onclick=handlDelete(this)";
                    var id= rowObject.id

                    return	'<div class="btn-group" >' 

                    + "<button type='button' class='btn btn-primary' rowid="+id+" onclick=\"handlerEdit('"+param+"',this)\" >"+getLanguage("0000_title_edit")+"</button>"
                                        
                    + "<button type='button' class='newBtn btn-delete' "+Delete+" rowid= '" + id + "' >"+getLanguage("3000_44")+"</button>"
                                        
                    +"</div>"
                    ;
                }
            }],
            toolbar : [ true, "bottom" ],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],
            pager : $("#tasksTable_pager"),
            multiselect : true,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#tasksTable").jqGrid('navGrid',"#tasksTable_pager",{ 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            searchicon : 'ace-icon fa fa-plus-circle purple',
            del : hasRight("_OTSmgr_CreditPoint_Delete_MGR"),
            delfunc : function() {
                if(sessionStorage.getItem('pointsPubState')==1){
                    OpenMsgDlg(''+getLanguage('auto_1807'))
                    return
                }
                var $jqgried = $("#tasksTable");
                var selectid = $jqgried.jqGrid( 'getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                handlDelete(selectid,'multi')
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
        reftTrainBasicDlg = $("#reftTrainBasicDlg").dialog({
            autoOpen: false,
            width:parent.getContentWidth()*0.45,
            height:parent.getClientHeight() * 0.72,
            title: ""+getLanguage('y_0146'),
            modal: true,
            appendTo: "form",
            draggable: true,
            resizeable: true,
            buttons:[{
                        text:"<spring:message code='0000_cancle'/>",
                    "class": "btn btn-default btn-minier",
                    click: function () { 
                        reftTrainBasicDlg.dialog("close")
                    }
                }
            ],
        });
        $("#reftTrainBasicTable").jqGrid({
            datatype : 'local',
            data:reftTrainBasicList,
            mtype : 'post',
            height: parent.getClientHeight()*0.4,
            colNames : [ 'ID',""+getLanguage('0000_root'),""+getLanguage('4000_42')],
            colModel : [ {
                name : 'id',
                width : 60,
                hidden : true,
                sorttype : "int",
                editable : true
            },{
                name : 'type',
                width : 60
            },{
                name : 'name',
                width : 100
            }],
            toolbar : [ true, "bottom" ],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],
            pager : $("#reftTrainBasicTable_nav"),
            multiselect : false,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#reftTrainBasicTable").jqGrid('navGrid',"#reftTrainBasicTable_nav",{ 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            searchicon : 'ace-icon fa fa-plus-circle purple',
            del :false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : false,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
            
        setJqgridWidthAutoAttr("tasksTable", "tasksTable_pager");
        resizeGirdHeight("tasksTable",50);
        reloadjqgrid();

        $(window).resize(function() {
            $(window).unbind("onresize");
            $(window).bind("onresize", this);
        });
    })

    $('#query').click(function() {
        reloadjqgrid()
    })
    $('#clear').click(function() {
        $('#filter_name').val('')
    })
    $('#add').click(function () {
        
        if(sessionStorage.getItem('pointsPubState')==1){
            OpenMsgDlg(''+getLanguage('auto_1807'))
            return
        }
        
        // 获取表格总记录数
        var totalRecords = $("#tasksTable").jqGrid('getGridParam', 'records');
        var isPublic =sessionStorage.getItem('currentPointIsPublic')
        if(isPublic == 1 && totalRecords >= 1){
            OpenMsgDlg(''+getLanguage('y_0147'))
            return
        }
        openPointsRulesControl(function() {
            reloadjqgrid()
        },{id:GetRequest()["id"],specialtype,isPublic,typeIndex,typeDlg:'add'})
    })

    function handlerEdit(arrayParam,target) {
        if(sessionStorage.getItem('pointsPubState')==1){
            OpenMsgDlg(''+getLanguage('auto_1807'))
            return
        }
        var encodedData = decodeURIComponent(arrayParam);
        var refTrainBasic = JSON.parse(encodedData);

        var rowId = $(target).attr('rowid')
        const rowData = $('#tasksTable').jqGrid('getRowData', rowId);
        let form  = {
            ...rowData,
            refTrainBasic,
            finishType:rowData.finishTypeIndex,
            memberList:[]
        }
        var isPublic =sessionStorage.getItem('currentPointIsPublic')
        openPointsRulesControl(function() {
            reloadjqgrid()
        },{id:GetRequest()["id"],specialtype,isPublic,typeIndex,typeDlg:'edit',form})
    }

    function handlDelete(target,type) {
        if(sessionStorage.getItem('pointsPubState')==1){
            OpenMsgDlg(''+getLanguage('auto_1807'))
            return
        }
        let selectid = type == 'multi' ? target : [$(target).attr('rowid')]
        OpenConfirmDlg( ""+getLanguage("auto_1994")+"", function() {
            PostRequest( "/mainFrame/trainWeb/creditMall/deleteCreditPointTask", function(data) {
                if (data["result"] == 'Failed') {
                    OpenMsgDlg(data["param"]);
                }
                reloadjqgrid();
            }, {ids:JSON .stringify(selectid)});
        });
    }
    function handlerTrainBasic(event,arrayParam){
        event.stopPropagation()
        var encodedData = decodeURIComponent(arrayParam);
        reftTrainBasicList = JSON.parse(encodedData);

        setJqgridWidthAutoAttr("reftTrainBasicTable", "reftTrainBasicTable_nav");
        $("#reftTrainBasicTable").jqGrid('clearGridData').jqGrid('setGridParam', { data: reftTrainBasicList }).trigger('reloadGrid');
        reftTrainBasicDlg.dialog("open")
    }
    function handlerMember(event,target) {
        event.stopPropagation()
        let url = '/mainFrame/trainWeb/creditPoint/getTaskStudentDetail'
        let	type = 'type_pointsTasks'
        let	postData = {
            querycolumn: JSON.stringify(['id', 'name', 'createTime', 'acquireScore', 'currentScore', 'status', 'completeNum']),
            idcolumn: "id",
            id:$(target).attr('rowid'),
            // sidx :'createTime',
            // sord :'desc',
            filter_name : '',
        }
        let	labelList=[
            {label:getLanguage('4000_16'),width:100},
            {label:getLanguage('4000_27'),width:250},
            {label:getLanguage('y_0148'),width:150},
            {label:getLanguage('y_0149'),width:150},
            {label:getLanguage('4000_28'),width:150},
            {label:getLanguage('y_0150'),width:150},
        ]
        let filterLbale = [
            {label:getLanguage('4000_16'),key:'filter_name'},
        ]
        
        InitselectTableControl( (data)=> {

        },url, type, {...postData,token:sGet('token')},labelList,filterLbale,getLanguage('y_0151'),'single',{})
    }
    function resizeGirdPageHeight() {
        resizeGirdHeight("tasksTable", 50);
        $("#tasksTable").setGridWidth($("html").width() - 10);
    }
    function reloadjqgrid() {
        let param  = {
            name:$('#filter_name').val(),
            id:GetRequest()["id"],
        }
        $('#tasksTable').jqGrid("clearGridData");
        $("#tasksTable").jqGrid('appendPostData', param);
        $("#tasksTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
</script>
</body>
</html>
