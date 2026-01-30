<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
<style>
	html, body, form{
	 	background-color: #ecf0f5;
	 	height: 100%;
	 	overflow: hidden;
	}
	#pagesWrap{
		height: 100%;
	}
	.form-group{
		display: flex;
	}
	.fd-wrap{
		height: 100%;
		overflow: hidden;
	}
	#pagesWrap legend{
		margin-bottom: 5px;
	}
    .ui-jqgrid tr td {
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
</style>
<form>
<%@ include file="../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>

    <div class="container-fluid  form-horizontal " id="pagesWrap">

    <two-layout v-on:resize-func = "resize">
		  	<template  v-slot:left>
					<div class="fd-wrap">
						<div id="fd" style="height: 95%; width: 100%; display: flex; flex-direction: column">
							  <legend style="padding-top: 10px;"><spring:message code="1000_professionalType"/></legend>
							<div style="width: 100%; flex: 1;overflow: auto">
								<div id="TypeTree" style="margin-left: 10px"></div>
							</div>
						</div>
					</div>
				</template>
				
					<template  v-slot:right>
					<fieldset id="Iteminfo" style="margin-top: 10px;">
					 	<legend><spring:message code="x_0090"/></legend>
                <div id="info_basic2" style="width: 100%;">
                    <table id="LecturerLevelTable">
                    </table>
                    <div id="LecturerLevelTable_nav">
                    </div>
                </div>
                </fieldset>
					</template>
	</two-layout>
      </div>
    <div style="width: 99%; height: 97%;">
        <div style="clear: both"></div>
    </div>


    <div id="newleaveDlg" style="display: none">
        <table>
            <tr>
                <td><spring:message code="x_0096"/><span class="required_prompt">*</span></td>
                <td><input type="text" id="leavename" name="leavename"  class="need_check required" />


                </td>
            </tr>
            <tr>
                <td><spring:message code="auto_1209"/></td>
                <td><input type="text" id="leavedesc" name="leavedesc" class="need_check" /></td>
            </tr>
        </table>
    </div>
    <div id="p_queryeditdlg" style="display: none">
        <table style="width:100%"> 
            <tr>
                <td>
                    <span><spring:message code="x_0095"/>:</span>
                </td>
                <td> </td>
                <td>
                    <input type="text" id="p_querylevelcode" placeholder="<spring:message code='auto_1546'/>" name="p_querylevelcode" class="TextBoxStyle" />
                </td>
                <td>
                    <span><spring:message code="x_0096"/>:</span>
                </td>
                <td><span class="required_prompt" style="color:red">*</span></td>
                <td>
                    <input type="text" id="p_querylevelname" name="p_querylevelname" class="TextBoxStyle required p_queryeditdlg_needcheck" />
                </td>
            </tr>
            <tr>
                <td>
                    <span><spring:message code="auto_1209"/>:</span>
                </td>
                <td></td>
                <td  colspan="4">
                    <textarea rows="5" id="p_queryleveldesc"  style="width:100%">
                    </textarea>
                </td>
            </tr>
        </table>
    </div>
    <div id="TypeModify" style="display: none">
        <table>
            <tr>
                <td>
                    <span><spring:message code="auto_638"/>: </span> 
                </td>
                <td>
                    <input type="text" placeholder="<spring:message code='auto_1546'/>"  id="TypeCode" name="TypeCode"  class="  TextBoxStyle" />
                </td>
                <td>
                    <span><spring:message code="x_0085"/>: </span><span class="required_prompt" style="color:red">*</span>
                </td>
                <td>
                    <input type="text" id="TypeName" name="TypeName"  class="required TypeModify_needcheck TextBoxStyle"/>
                </td>
            </tr>
        </table>
    </div>

    <div id="NodeModify" style="display: none">
        <div style="margin: 20px 0;display: flex;align-items: center;">
            <div style="display: flex;align-items: flex-end;flex-direction: column;width: max-content;justify-content: center;">
                <div><spring:message code="auto_638"/>: </div>
                <div style="display: flex;align-items: center;margin-top: 24px;">
                    <span><spring:message code="x_0085"/>: </span>
                    <span class="required_prompt" style="color:red">*</span>
                </div>
            </div>
            <div style="display: flex;align-items: center;flex-direction: column;flex: 1;">
                <input type="text" id="NodeCode" name="NodeCode"  placeholder="<spring:message code='auto_1546'/>" class="TextBoxStyle" style="width: 95%;"/>
                <input type="text" id="NodeName" name="NodeName" class="required NodeModify_needcheck TextBoxStyle"  style="width: 95%;margin-top: 15px;"/>
            </div>
        </div>

        <uc1:ImportDepControl ID="ImportDepControl1" runat="server" />
    </div>
	</form>
	
    <script type="text/javascript" language="javascript">
        var title_add = "" + getLanguage("x_0086") + "";
        var title_edit = "" + getLanguage("x_0087") + "";
     // 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			// $("#pagesWrap").css("height", getClientHeight());
			$("#LecturerLevelTable").setGridWidth( $("#Iteminfo").width());
			$("#LecturerLevelTable").setGridHeight(getClientHeight() - 160);
        } 

        function resetValidator() {
			validateInit.resetForm();
			var errorDomArr = $(".has-error");
			errorDomArr.each(function() {
				$(this).removeClass("has-error");
			})
        }
        
        function InitLecturerLevelTable(gridcaption, tableid, navid, gridwidth, gridheight) {
            {
                $("#" + tableid).cacheGrid({ 
                    datatype: "local",
                    url: '/mainFrame/trainWeb/queryLecturerLevel',
                    width: gridwidth,
                    height: gridheight,
                    pager: '#' + navid,
                    mtype: 'post',
                    rownumbers: true,
                    postData: { "querycolumn": JSON.stringify(['id', 'code', 'name', 'desc', 'typeid', 'typeName']), "idcolumn": "id" },
                    colNames: ['id', '' + getLanguage('auto_638') + '', '' + getLanguage('4000_42') + '', '' + getLanguage('auto_1209') + '', '' + getLanguage('x_0085') + '' + 'id', '' + getLanguage('x_0085') + '',],
                    colModel: [
                        { name: 'id', hidden: true, hidedlg: true },
                        { name: 'code', width:200,index: 'code', align: 'left', sorttype: "text", sortable: true, editable: true, editrules: { required: true} },
                        { name: 'name',  width:200,index: 'name', align: 'left', sorttype: "text", sortable: false, editable: true, editrules: { required: true } },
                        { name: 'desc',  width:400,index: 'desc', align: 'left', sorttype: "text", sortable: true, editable: true },
                        { name: 'typeid', align: 'left', hidden: true, hidedlg: true },
                        { name: 'typeName', align: 'left',hidden: true, hidedlg: true },
                    ],
                    ondblClickRow: function (rowid, irow, iCol, e) {
                        $("#edit_" + tableid).trigger('click');
                    },
                    multiselect: true,
                    caption: null,
                    viewrecords: true,
                    rowNum: 30,
                    rowList: [30, 50, 80],
                    sortname: "code",
                    sortorder: "desc",

                    gridComplete: function (pgButton) {
                        //  $("td[aria-describedby=QuarterTable_rzyqDesc]").addClass("TrimLine");
                         $("td[aria-describedby=QuarterTable_Des]").addClass("TrimLine");
                        //  $("td[aria-describedby=QuarterTable_gzyq]").addClass("TrimLine");
                    },
                    loadComplete: function() {
                    	// $("#pagesWrap").css("height", getClientHeight());
                    	$("#"+tableid).setGridHeight(gridheight);
                    }
                }, "lecturerLevel_system_cache");

                $("#" + tableid).jqGrid('navGrid', "#" + navid, {
                    add: hasRight("_Add_Lecturer_Level"),
                    edit:hasRight("_Modify_Lecturer_Level"),
                    del: hasRight("_Delete_Lecturer_Level"),
                    addtitle: ""+getLanguage("x_0091")+"",
                    edittitle: ""+getLanguage("x_0092")+"",
                    deltitle: ""+getLanguage("x_0093")+"",
                    addfunc: function () {
                        var oSelectNode = $("#TypeTree").jstree("get_selected");

                        if ($(oSelectNode).data("id") == null || $(oSelectNode).attr("notetype") == "type") {
                            OpenMsgDlg(  ""+getLanguage("x_0097")+"");
                            return;
                        }
                        checkTextLen(20)//校验输入长度为50

                        $('#p_querylevelname').rules("add", {
                            checklength: true
                        });
                        $("#p_querylevelname").val("");
                        $("#p_querylevelcode").val("");
                        $("#p_queryleveldesc").val("");
                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
                        resetValidator()
                        $("#p_queryeditdlg").dialog("open");
                    }
                    , search: false,
                    editfunc: function () {
                        var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');
                        
                        
                        if(id == null)
                        	{
                        	  OpenMsgDlg(  ""+getLanguage("x_0098")+"");
                              return;
                        	}
                        var rowdata = $("#" + tableid).jqGrid('getRowData', id);
                        $("#p_querylevelname").val(rowdata["name"]);
                        $("#p_querylevelcode").val(rowdata["code"]);
                        $("#p_queryleveldesc").val(rowdata["desc"]);
                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("3000_45")+"");
                        resetValidator()
                        $("#p_queryeditdlg").dialog("open");
                    },

                    delfunc: function () {
                        var $jqgried = $("#" + tableid);
						var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg( ""+getLanguage("x_0098")+"");
	                        return;
						}
						var _param = {
							"ids" : JSON.stringify(selectid),
                        };                    	
                    	
                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                            PostRequest( "/mainFrame/trainWeb/deleteLecturerLevel", function (data) {

                                if (data["result"] == "Failed") {
                                    OpenMsgDlg(  data["param"]);
                                }

                                else {
                                	formatJqGridPage($("#" + tableid));
                                    $("#" + tableid).jqGrid("delRowData", $("#" + tableid).jqGrid('getGridParam', 'selrow'));
                                    $("#" + tableid).trigger('reloadGrid');
                                }
                            }, _param);

                        });
                    }
                });
                $("#gbox_LecturerLevelTable").css("width", "100%");
                $("#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-hdiv", "#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("width", "100%");
                $("#LecturerLevelTable_nav").css("width", "100%");
            };

            $("#p_queryeditdlg").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("x_0092")+"",
                width: 700,
                modal: true,
                appendTo: "form",
                buttons:[
                    {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            if (!$(".p_queryeditdlg_needcheck").valid()) {
                                return;
                            }
                            if(containsIllegalChar($("#p_querylevelname").val())){//判断讲师级别是否包含非法字符
                                OpenMsgDlg(getLanguage("x_0090") + getLanguage("z_0011"));
                                return;
                            }

                            if ($("#p_queryeditdlg").dialog("option", "title") == ""+getLanguage("0000_title_add")+"") {
                                var oSelectNode = $("#TypeTree").jstree("get_selected");
                                PostRequest(  "/mainFrame/trainWeb/addLecturerLevel", function (data) {

                                    if (data["result"] != "success") {
                                        OpenMsgDlg(  data["param"])
                                    }
                                    else {
                                        $("#" + tableid).trigger('reloadGrid');
                                        $("#p_querylevelname").val("");
                                        $("#p_querylevelcode").val("");
                                        $("#p_queryleveldesc").val("");
                                        $("#p_queryeditdlg").dialog("close");//关闭对话框
                                        resetValidator()
                                    }

                                }, {
                                    "parentid": $(oSelectNode).data("id"),
                                    "levelName": $("#p_querylevelname").val(),
                                    "Code": $("#p_querylevelcode").val(),
                                    "desc": $("#p_queryleveldesc").val()
                                });
                            }
                            else {
                                var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');

                                PostRequest( "/mainFrame/trainWeb/editLecturerLevel", function (data) {
                                    if (data["result"] != "success") {
                                        OpenMsgDlg(  data["param"])
                                    }
                                    else {
                                        $("#" + tableid).trigger('reloadGrid');
                                        $("#p_queryeditdlg").dialog("close");
                                        resetValidator()
                                    }
                                }, {
                                    "id": id,
                                    "levelName": $("#p_querylevelname").val(), 
                                    "Code": $("#p_querylevelcode").val(), 
                                    "desc": $("#p_queryleveldesc").val()
                                });
                            }
                            
                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");
                        }
                    }
                ],
                close: function () {

                }
            });
            reloadLevelTableData();
        }
        // 重新加载表格的数据
        function reloadLevelTableData(id) {
        	id = id || "";
        	$('#itemgrid').jqGrid("clearGridData");
            $("#LecturerLevelTable").jqGrid('appendPostData', { "id": id});
            $("#LecturerLevelTable").jqGrid('setGridParam', { datatype: 'json' ,'page':1}).trigger('reloadGrid');
        }

        function resizectrl() {
            //$(".ui-jqgrid-bdiv", "#gview_itemgrid").css("height", getClientHeight() - $(".ui-tabs-nav").outerHeight() - 100-100);
            //$(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("height", getClientHeight() - 200);
           // $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("height", getClientHeight() - $(".ui-tabs-nav").outerHeight()-100-100);
           // $("#rightcontent").width(getClientWidth() - 350);
         //   $("#rightcontent").height(getClientHeight() - $("#rightcontent").offset().top - 15);
           
            //$("#rightcontent").width( getClientWidth()-$("#leftcontent").width() -25);
           // $("#fd").height($("#rightcontent").height());
        }
        var Title_AddType = ""+getLanguage("x_0086")+"";
        var Title_ModifyType = ""+getLanguage("x_0087")+"";
        var Title_AddNode = ""+getLanguage("x_0086")+"";
        var Title_ModifyNode = ""+getLanguage("x_0087")+"";
        var bedit;  //编辑权限
        var bdel;   //册除权限
        var badd;   //添加权限

       // $("#TypeTree").css("height", document.documentElement.clientHeight - 80);

        function ModifyNodeTypeCallback(data) {
            if (data["result"] == "success") {
            	data = eval("("+data["param"]+")");
            	
                var selectedNode = ($("#TypeTree").jstree("get_selected"));
                var jsondata = $("#TypeTree").jstree("rename_node", selectedNode, data["code"]+":"+ $("#TypeName").val());
                $("#TypeModify").dialog("close");
            }
            else {
                OpenMsgDlg(  data["param"])
            }
        }

        function AddNodeTypeCallback(data) {
            if (data["result"] == "success") {
            	data = eval("("+data["param"]+")");
            	
                var selectedNode = ($("#TypeTree").jstree("get_selected"));
                var js = {
                    data: data["code"]+":"+$("#TypeName").val()
                };
                var NewNode = $("#TypeTree").jstree("create_node", selectedNode, "last", js, null, true);

            
                $(NewNode).data("id", data["id"]);
                $(NewNode).attr("notetype", "type");
                $("#TypeTree").jstree("open_node", selectedNode);
                $("#TypeName").val("");
                $("#TypeCode").val("");
                $("#TypeModify").dialog("close");//关闭对话框

            }
            else {

                OpenMsgDlg(  data["param"])
            }
        }

        function OnSumbit() {
            var jsondata = $("#TypeTree").jstree("get_json", -1, [], []);
            $.post( g_root+"/server/AjaxDepServer.aspx", {"token":sGet("token") ,"update": JSON.stringify(jsondata) }, function (data) {

                $("#TypeTree").jstree("refresh", -1);
            }, "json");

        }

        function OnModifyType() {
            var SelectedNode = $("#TypeTree").jstree("get_selected");
            var path = $("#TypeTree").jstree("get_path", SelectedNode, false);
            var ary = [];
            ary = path;
            if (ary.length == 1) {
                OpenMsgDlg(  ""+getLanguage("auto_1595")+"");
                return;
            }

            var text = $("#TypeTree").jstree("get_text", SelectedNode);

            $("#TypeName").val(text.substring(text.indexOf(":") + 1));
            $("#TypeCode").val(text.substring(0,text.indexOf(":")));
            $("#TypeModify").dialog("option", { title: Title_ModifyType });
            $("#TypeModify").dialog("open");
        }

        function OnModifyNode() {
            var SelectedNode = $("#TypeTree").jstree("get_selected");
            var text = $("#TypeTree").jstree("get_text", SelectedNode);
            $("#NodeName").val(text.substring(text.indexOf(":") + 1));
            $("#NodeCode").val(text.substring(0, text.indexOf(":")));
            $("#NodeModify").dialog("option", { title: Title_ModifyNode });
            $("#NodeModify").dialog("open");
        }

        function DelNodeType() {
            var selectedNode = ($("#TypeTree").jstree("get_selected"));
            var path = $("#TypeTree").jstree("get_path", selectedNode, false);
            var ary = [];
            ary = path;
            if (ary.length == 1) {
                OpenMsgDlg(  ""+getLanguage("auto_1596")+"");
                return;
            }

            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {
                PostRequest(  "/mainFrame/trainWeb/deleteLecturerProfessionalType", function (data) {
                	
                    if (data["result"] == "success") {
                        var jsondata = $("#TypeTree").jstree("delete_node", param);
                    }
                    else {
                        OpenMsgDlg(  data["param"])
                    }
                }, {  "id": $(param).data("id") });
            }, selectedNode);

        }
        function DelNodeNode() {
            var selectedNode = ($("#TypeTree").jstree("get_selected"));
            
            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {
                PostRequest(  "/mainFrame/trainWeb/deleteLecturerProfessionalType", function (data) {
                    if (data["result"] == "success") {
                        var jsondata = $("#TypeTree").jstree("delete_node", param);
                    }
                    else {
                        OpenMsgDlg(  data["param"])
                    }
                }, {  "id": $(param).data("id") });
            }, selectedNode);
        }

        function ImportNode() {
            OpenImportDepDlg(
                function () {
                    $("#TypeTree").jstree("refresh", -1);
                }
            );
        }

        function AddNodeType() {
            $("#TypeName,#TypeCode").val("");
            $("#TypeModify").dialog("option", { title: Title_AddType });
            $("#TypeModify").dialog("open");
        }

        function AddNode() {
            $("#NodeName,#NodeCode").val("");
            $("#NodeModify").dialog("option", { title: Title_AddNode });
            $("#NodeModify").dialog("open");
        }

        function refreshtree() {
            $("#TypeTree").jstree("refresh", -1);
        }

        function DeleteNodeCallback(data) {
            if (data["result"] == "success") {
                var selectedNode = ($("#TypeTree").jstree("get_selected"));
                var jsondata = $("#TypeTree").jstree("delete_node", selectedNode);
            }
            else {

                OpenMsgDlg(  data["param"])
            }
        }

        function InitTree() {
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
            }
            else
            {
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

            $("#TypeTree")
            // call `.jstree` with the options object
                    .jstree({
                        // the `plugins` array allows you to configure the active plugins on this instance
                        // it makes sense to configure a plugin only if overriding the defaults
                        "json_data":
                    {

                        "ajax": {
                        	"type": "post",
                            "url":  "/mainFrame/trainWeb/queryLecturerProfessionalType",
                            "dataType": "json"  ,
                            "data": {  "token":sGet("token")},
                        }
                    },
                        "contextmenu":
                    {
                        select_node: true,
                        items: menuitems
                    },
                        "themes":
                    {
                        "theme": "apple"
                    },
                        "plugins": ["themes", "json_data", "ui", "contextmenu" ]
                    }).bind("select_node.jstree", function () {
                        var oSelectNode = $("#TypeTree").jstree("get_selected");
                        var id =  $(oSelectNode).data("id");
                        if ($(oSelectNode).attr("notetype") == "type" || id == 'Root') {
                            id = "";
                        }
                        reloadLevelTableData(id);
                    }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });
        }

        function InitHtml() {
            InitTree();
            $("#TypeTree").attr("height", document.documentElement.clientHeight - 130);
            $("#fd").attr("width", document.documentElement.clientWidth - 50);
            $("#TypeModify").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                width: 600,
                modal: true,
                appendTo: "form",
                //show: 'fade',
                ////hide: 'fade',
                buttons: [
                    {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            
                            if ($(".TypeModify_needcheck").valid()) {
                                var Title = $("#TypeModify").dialog("option", "title");
                                if (Title == Title_AddType) {
                                    var selectedNode = ($("#TypeTree").jstree("get_selected"));
                                    PostRequest(  "/mainFrame/trainWeb/addLecturerProfessionalType", AddNodeTypeCallback, {   "parentNode": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(),"Code":$("#TypeCode").val() });
                                }
                                else if (Title == Title_ModifyType) {
                                    var selectedNode = ($("#TypeTree").jstree("get_selected"));
                                    PostRequest(  "/mainFrame/trainWeb/editLecturerProfessionalType", ModifyNodeTypeCallback, {   "id": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(), "Code": $("#TypeCode").val() });
                                }
                            }
                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");
                        }
                    }
                ] ,
                close: function () {

                }
            });

            $("#NodeModify").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                width: 500,
                modal: true,
                appendTo: "form",
                //show: 'fade',
                //hide: 'fade',
                buttons:[
                    {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            if ($(".NodeModify_needcheck").valid()) {
                                if(containsIllegalChar($("#NodeName").val())){//判断类型名称是否包含非法字符
                                    OpenMsgDlg(getLanguage("x_0085")+getLanguage("z_0011"));
                                    return;
                                }
                                var Title = $("#NodeModify").dialog("option", "title");
                                if (Title == Title_AddNode) {
                                    var selectedNode = ($("#TypeTree").jstree("get_selected"));

                                    PostRequest( "/mainFrame/trainWeb/addLecturerProfessionalType", function (data) {

                                        if (data["result"] == "success") {
                                            var selectedNode = ($("#TypeTree").jstree("get_selected"));
                                            
                                            data = eval("("+data["param"]+")");
                                            
                                            var js = {
                                                data: { "title":data["code"] + ":" + $("#NodeName").val(), "icon": "images/adims.ico" }
                                            };
                                            var NewNode = $("#TypeTree").jstree("create_node", selectedNode, "last", js, null, true);

                                            $(NewNode).data("id", data["id"]);
                                            $("#TypeTree").jstree("open_node", selectedNode);
                                            $("#NodeName,#NodeCode").val("");
                                            $("#NodeModify").dialog("close");//关闭对话框
                                        }
                                        else {
                                            OpenMsgDlg(  data["param"])
                                        }
                                    }, {   "parentNode": $(selectedNode).data("id"),
                                        "NodeContent": $("#NodeName").val(), "Code": $("#NodeCode").val() });
                                }
                                else if (Title == Title_ModifyNode) {
                                    var selectedNode = ($("#TypeTree").jstree("get_selected"));
                                    PostRequest(  "/mainFrame/trainWeb/editLecturerProfessionalType",   function (data) {

                                        if (data["result"] == "success") {
                                            data = eval("("+data["param"]+")");
                                            var selectedNode = ($("#TypeTree").jstree("get_selected"));
                                            var jsondata = $("#TypeTree").jstree("rename_node", selectedNode,data["code"]+":"+  $("#NodeName").val());
                                            $("#NodeModify").dialog("close");
                                        }
                                        else {
                                            OpenMsgDlg(  data["param"])
                                        }
                                    },{   "id": $(selectedNode).data("id"), "NodeContent": $("#NodeName").val(), "Code": $("#NodeCode").val() } 
                                    );
                                }
                            }
                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");
                        }
                    }

                ] ,
                close: function () {

                }
            });

            $("#TypeName").rules("add", { required: true });
        }

        $(function () {
        	var Layout = new Vue({
				el: "#pagesWrap",
				data: function() {
					return {
						
					}
				},
				methods: {
					resize() {
						setTimeout(function() {
							  $("#LecturerLevelTable").setGridWidth( $("#Iteminfo").width());
							resizectrl();
						}, 100)
					}
				}
			})
			
            $("#tabs").tabs({ activate: function (event, eventData) {
                resizectrl();
            }
            });
            bedit = true;
            bdel = true;
            badd = true;

            InitHtml();
            InitLecturerLevelTable(""+getLanguage("1000_LecturerLevelMgr")+"", "LecturerLevelTable", "LecturerLevelTable_nav", getClientWidth() - 370, getClientHeight() - 160);

            $("#newleaveDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                modal: true,
                autoOpen: false,
                buttons:[
                    {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () {
                            
                            if (!$(".need_check").valid()) {
                                return;
                            }

                            var data = {};
                            data["leavename"] = $("#leavename").val();
                            data["leavedesc"] = $("#leavedesc").val();

                            var oSelectNode = $("#TypeTree").jstree("get_selected");

                            data["itemid"] = $(oSelectNode).data("id");

                            var operName = "";
                            if ($("#newleaveDlg").dialog("option", "title") == title_add) {
                                operName = "addpositionleave";
                            }
                            else {
                                data["id"] = $('#itemgrid').jqGrid('getGridParam', 'selrow');
                                operName = "editpositionleave";
                            }

                            data["oper"] = operName;
                            PostRequest("/server/AjaxQuarterInfos.aspx", function (data) {
                                if (data["result"] == "success") {
                                    $("#newleaveDlg").dialog("close");
                                }
                                else {
                                    OpenMsgDlg(  data["param"])
                                }

                                var oSelectNode = $("#TypeTree").jstree("get_selected");
                                $("#itemgrid").jqGrid("clearGridData");
                                $("#itemgrid").jqGrid('appendPostData', { "id": $(oSelectNode).data("id") });
                                $("#itemgrid").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
                            }, data);
                            
                        }
                    },
                    {
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            $(this).dialog("close");
                        }
                    }
                ]  
            });

            $(window).resize(function () {
                $(window).unbind("onresize");
                resizectrl();
                $(window).bind("onresize", this);
            });
            $("#gbox_itemgrid").css("width", "100%");
            $("#gview_itemgrid").css("width", "100%");
            $(".ui-jqgrid-hdiv", "#gview_itemgrid").css("width", "100%");
            $(".ui-jqgrid-bdiv", "#gview_itemgrid").css("width", "100%");
            $("#itemgrid_nav").css("width", "100%");

            resizectrl();
        });

    </script>
	
</body>
</html>
