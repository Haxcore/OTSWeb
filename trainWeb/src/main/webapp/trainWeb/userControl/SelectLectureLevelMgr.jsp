<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectLectureLevelDlg" style="display: none;display: flex;" title=<spring:message code="1000_editEmployeeDlg_password"/> >
    <div id="selectLectureLevelTreeView" style="width: 175px;overflow: auto;"></div>
    <div id="info_basic2" style="flex:1">
        <table id="selectLecturerLevelTable"></table>
        <div id="LecturerLevelTable_nav"></div>
    </div>
</div>

<script type="text/javascript" language="javascript">

    var CommonTreeView_hasloadtree = false;

    var SelectedCommonTreeCfg;

    var paths="";
 
    var selectMulCommonTreeCallBack = null;
    var selectMulCommonTreeParams = null;
    function reloadLevelTableData(id) {
        id = id || "";
        // $('#itemgrid').jqGrid("clearGridData");
        $("#selectLecturerLevelTable").jqGrid('appendPostData', { "id": id});
        $("#selectLecturerLevelTable").jqGrid('setGridParam', { datatype: 'json' ,'page':1}).trigger('reloadGrid');
    }
    function OpenSelectProcessTypeLevelInner (callBack,param) {
        selectMulCommonTreeCallBack = callBack;
        selectMulCommonTreeParams=param;

        var menuitems = {};
            menuitems["create"] = null;
            if ( hasRight("_Add_Lecturer_Professional_Type")   ) {
                menuitems["createnode"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_43")+"",
                    "icon": "images/jstreeicon/page_white_add.png",
                    "action": function (obj) {
                    var oSelectNode = $("#TypeTree").jstree("get_selected");
                        
                   //     if ($(oSelectNode).attr("notetype") == "type") {
                          //  {
                                AddNode();
                         //   }
                     //   }
                    //    else {
                           // OpenMsgDlg(  ""+getLanguage("auto_1597")+"");
                     //   }


                    }

                };
            }
            else
            {
                menuitems["createnode"] = null;
            }
            
            if ( hasRight("_Modify_Lecturer_Professional_Type")    ) {
                menuitems["rename"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_45")+"",
                    "icon": "images/jstreeicon/page_white_edit.png",
                    "action": function (obj) {
                        var oSelectNode = $("#TypeTree").jstree("get_selected");
                        if ($(oSelectNode).attr("notetype") == "type") {
                            OnModifyType();
                        }
                        else {
                            OnModifyNode();
                        }
                    }
                };

            }
            else
            {
                menuitems["rename"] = null;
            }

            if (hasRight("_Delete_Lecturer_Professional_Type")   ) {

                {
                    menuitems["remove"] = {
                        "separator_before": false,
                        "separator_after": true,
                        "label": ""+getLanguage("3000_44")+"",
                        "icon": "images/jstreeicon/cut.png",
                        "action": function (obj) {
                            var oSelectNode = $("#TypeTree").jstree("get_selected");

                            if ($(oSelectNode).attr("notetype") == "type") {
                                DelNodeType();
                            }
                            else {
                                DelNodeNode();
                            }

                        }

                    };

                }
            }else{
                menuitems["remove"] = null;
            }

            menuitems["ccp"] = null;
            menuitems["refreshtree"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("3000_47")+"",
                "icon": "images/jstreeicon/door.png",
                "action": function (obj) { refreshtree(); }
            };
        $("#selectLectureLevelTreeView").jstree({
            "json_data":{
                "ajax": {
                        "type": "post",
                    "url":  "/mainFrame/trainWeb/queryLecturerProfessionalType",
                    "dataType": "json"  ,
                    "data": {  "token":sGet("token")},
                }
            },
            "contextmenu":{
                select_node: true,
                items: menuitems
            },
            "themes":{
                "theme": "apple"
            },
            "plugins": ["themes", "json_data", "ui", "contextmenu" ]
        }).bind("select_node.jstree", function () {
            var oSelectNode = $("#selectLectureLevelTreeView").jstree("get_selected");
            var id =  $(oSelectNode).data("id");
            if ($(oSelectNode).attr("notetype") == "type") {
                id = "";
            }
            reloadLevelTableData(id);
        }).bind("load_node.jstree", function (e, data) { 
            data.inst.open_all(-1); 
        });

        $("#selectLecturerLevelTable").jqGrid({ 
            datatype: "local",
            url: '/mainFrame/trainWeb/queryLecturerLevel',
            width: getClientWidth()*0.45,
            height: getContentHeight()*0.6,
            pager: '#LecturerLevelTable_nav',
            mtype: 'post',
            rownumbers: false,
            postData: { "querycolumn": JSON.stringify(['id', 'code', 'name', 'desc', 'typeid', 'typeName']), "idcolumn": "id" },
            colNames: ['id', '' + getLanguage('auto_638') + '', '' + getLanguage('4000_42') + '', '' + getLanguage('auto_1209') + '', '' + getLanguage('x_0085') + '' + 'id', '' + getLanguage('x_0085') + '',],
            colModel: [
                { name: 'id',hidden: true, hidedlg: true },
                { name: 'code', width:60, index: 'code', align: 'left', sorttype: "text", sortable: false, editable: true, editrules: { required: true} },
                { name: 'name', width:150, index: 'name', align: 'left', sorttype: "text", sortable: false, editable: true, editrules: { required: true } },
                { name: 'desc', width:200,index: 'desc', align: 'left', sorttype: "text", sortable: false, editable: true },
                { name: 'typeid', align: 'left', hidden: true, hidedlg: true },
                { name: 'typeName', align: 'left',hidden: true, hidedlg: true },
            ],
            ondblClickRow: function (rowid, irow, iCol, e) {
                $("#edit_selectLecturerLevelTable").trigger('click');
            },
            caption: null,
            viewrecords: true,
            rowNum: 30,
            rowList: [30, 50, 80],
            sortname: "name",
            sortorder: "asc",
            beforeSelectRow: function(rowid, e) {
                var $myGrid = $(this);
                var selRowIds = $myGrid.jqGrid("getGridParam", "selarrrow");
                var selectedRows = $("#selectLecturerLevelTable").jqGrid("getGridParam", "selarrrow");
                if(!selRowIds[0] || selectedRows.indexOf(selRowIds[0]) == -1){
                    if (selRowIds.length > 0) {
                        $myGrid.jqGrid("resetSelection");
                    }
                    return true;
                }else{
                    
                    return false
                }
            },
            gridComplete: function (pgButton) {
                    $("td[aria-describedby=QuarterTable_Des]").addClass("TrimLine");
            },
            loadComplete: function() {
            }
        });
        if($("#selectLecturerLevelTable") && $("#selectLecturerLevelTable").jqGrid){
            $("#selectLecturerLevelTable").jqGrid("resetSelection");
            reloadLevelTableData('');
        }

        $("#selectLectureLevelDlg").dialog({
            
            autoOpen: false,
            width: getClientWidth()*0.55,
            title: ""+getLanguage("x_0090")+"",
            modal: true,
            appendTo: "form",
            draggable: true,
            resizeable: true,
            buttons: [{
                    text:"<spring:message code='0000_ok'/>",
                    "class": "btn btn-primary btn-minier",
                    click: function () {
                        selectMulCommonTreeOK();
                        
                    }
                },{
                    text:"<spring:message code='0000_cancle'/>",
                    "class": "btn btn-default btn-minier",
                    click: function () {
                        $(this).dialog("close");
                    }
                }
            ],
            close: function () {

            }
        });
        
        $("#selectLectureLevelDlg").dialog("open");
        return false;
    }


    function selectMulCommonTreeOK() {
        
        var selectedRowId = $('#selectLecturerLevelTable').jqGrid('getGridParam', 'selrow');
        var rowData = {}
        if (selectedRowId) {
            rowData = $('#selectLecturerLevelTable').jqGrid('getRowData', selectedRowId);
        }
        let selectcfg={
            "professionalTypeId":rowData.typeid || '',
            "professionalType":rowData.typeName || '',
            "lecturerLevel":selectedRowId || '',
            "name": rowData?.name || ""
        } 
        if(selectMulCommonTreeCallBack){
            selectMulCommonTreeCallBack(selectcfg)

        }
        $("#selectLectureLevelDlg").dialog("close");
    }





</script>
