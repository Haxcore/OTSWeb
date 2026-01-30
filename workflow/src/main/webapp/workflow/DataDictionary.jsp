<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="./css/workflow.css">
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">

<style>
    .PositionTreeNav::-webkit-scrollbar {
        width: 6px;
        height: 6px;
    }
    .PositionTreeNav::-webkit-scrollbar-thumb {
        background-color: #dcdcdc;
        border-radius: 6px;
    }
</style>
</head>
<body class ="dataDictionaryPage">
<form>
	<%@ include file="../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
  <div class="container-fluid  form-horizontal " style="margin-top:5px" >
  		<div id="pagesWrap">
  			<two-layout v-on:resize-func = "resize">
				<template  v-slot:left>
		      		<div class="fd-wrap">
		   				<fieldset id="fd" style="width: 100%;margin: 0px; margin-top: 10px;">	
			                <legend><spring:message code="3000_143"/></legend>
			                <div class="PositionTreeNav" style="width: 100%; height: 93%; overflow: auto">
			                    <div id="PositionTree" style="margin-top: 10px; margin-left: 10px">
			                    </div>
			                </div>
		       			</fieldset>
		    		</div>
	      		</template>
	         	<template  v-slot:right> 
	          		<div id="rightcontent" style="width: 100%;margin-top: 10px;   ">
			            <div id="tabs"  style="height:100%">
			               	<legend><spring:message code="auto_679"/></legend>
			                <div id="info_basic2" style="width: 100%;">
			                    <table id="QuarterTable">
			                    </table>
			                    <div id="QuarterTable_nav">
			                    </div>
			                </div>
			            </div>
	        		</div>
	        	</template>
	      	</two-layou>
  		</div>
      	
    <!-- <div style="width: 99%; height: 97%;">
           <div style="clear: both"></div>
    </div> -->
    <div id="newleaveDlg" style="display: none">
        <table>
            <tr>
                <td><spring:message code="auto_1585"/><span class="required_prompt">*</span></td>
                <td><input type="text" id="leavename" name="leavename"  class="need_check required" />


                </td>
            </tr>
            <tr>
                <td><spring:message code="auto_1209"/></td>
                <td><input type="text" id="leavedesc" name="leavedesc" class="need_check" maxlength = "300" /></td>
            </tr>
        </table>
    </div>
    <div id="p_queryeditdlg" style="display: none">

        <table style="width:100%">
			<input-wrap label="<spring:message code='4000_16'/>:" :required= "true">
				<template  v-slot:input-info >
					<input type="text" id="nation_name" name="nation_name" class="TextBoxStyle required p_queryeditdlg_needcheck cellbox" />
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='auto_2648'/>:" >
				<template  v-slot:input-info >
					<select id="nation_system" style="width: 162.8px;height:32px; background-color: #eeeeee;" disabled="disabled">
						<option value="0" selected="selected"><spring:message code="auto_677"/></option>
						<option value="1"><spring:message code="auto_676"/></option>
					</select>
				</template>
			</input-wrap>
			<input-wrap label="<spring:message code='auto_1209'/>:" >
				<template  v-slot:input-info >
					<textarea rows="5" id="nation_desc" class="cellbox" maxlength = "300"
							style="width: 100%">
                    </textarea>
				</template>
			</input-wrap>

			</table>
    </div>
    <div id="TypeModify" style="display: none">
        <table>
            <tr>
             	 <td>
                    <span><spring:message code="auto_638"/>: </span><span class="required_prompt" style="color:red">*</span>
                </td>
                <td>

                    <input type="text" id="TypeCode" name="TypeCode"  class="required TypeModify_needcheck TextBoxStyle" />

                </td>


                <td>
                    <span><spring:message code="auto_644"/>: </span><span class="required_prompt" style="color:red">*</span>
                </td>
                <td>

                    <input type="text" id="TypeName" name="TypeName"  class="required TypeModify_needcheck TextBoxStyle"/>

                </td>
            </tr>
        </table>
    </div>

    <div id="NodeModify" style="display: none">
        <table>
            <tr> <td>
                    <span><spring:message code="auto_638"/>: </span><span class="required_prompt" style="color:red">*</span>
                </td>
                <td>

                    <input type="text" id="NodeCode" name="NodeCode" class="required NodeModify_needcheck TextBoxStyle" />

                </td>
                <td>
                    <span><spring:message code="auto_642"/>: </span><span class="required_prompt" style="color:red">*</span>
                </td>
                <td>

                    <input type="text" id="NodeName" name="NodeName" class="required NodeModify_needcheck TextBoxStyle" />

                </td>
            </tr>
        </table>

        <uc1:ImportDepControl ID="ImportDepControl1" runat="server" />
    </div>
	</form>
    <script type="text/javascript" language="javascript">
        var title_add = ""+getLanguage("auto_1586")+"";
        var title_edit = ""+getLanguage("auto_1587")+"";
        function resetValidator() {
			validateInit.resetForm();
			var errorDomArr = $(".has-error");
			errorDomArr.each(function() {
				$(this).removeClass("has-error");
			})
		}
        function iframeResizeLoad() {
        	resizectrl();
        }
        function InitPositionTable(gridcaption, tableid, navid, gridwidth, gridheight) {
            {
                $("#" + tableid).cacheGrid({ 
                    datatype: "local",
                    url:   '/mainFrame/CommonResource/queryDataDictionnaryItems',
                    width: gridwidth,
                    height: gridheight,
                    pager: '#' + navid,
                    mtype: 'post',
                    rownumbers: true,
                    postData: { "querycolumn": JSON.stringify(['id', 'name', 'system','systemtext', 'Des']), "idcolumn": "id" },
                    colNames: ['id',getLanguage('4000_42'), 'system',getLanguage('auto_2648'), getLanguage('auto_1209') ],
                    colModel: [
                               { name: 'id', hidden: true, hidedlg: true },
                                { name: 'name', index: 'name', align: 'left',  sorttype: "text", sortable: false, editable: true, editrules: { required: true }, classes: "tomit" },
                                { name: 'system', hidden: true,  width:40,  align:'left', sorttype: "text", title: false, align: "center" },
                                { name: 'systemtext', width:40,  align:'left', sorttype: "text", title: false, },
                                
                                { name: 'Des', index: 'Des', align:'left',sorttype: "text", sortable: false, editable: true}

                    ],
                    ondblClickRow: function (rowid, irow, iCol, e) {
                        $("#edit_" + tableid).trigger('click');
                    },

                    multiselect: false,
                    caption: null,
                    viewrecords: true,
                   
                    rowNum: 30,
                    rowList: [30, 50, 80],
                    sortname: "itemname",
                    sortorder: "asc",

                    gridComplete: function (pgButton) {
                      /*    $("td[aria-describedby=QuarterTable_rzyqDesc]").addClass("TrimLine");
                         $("td[aria-describedby=QuarterTable_Des]").addClass("TrimLine");
                         $("td[aria-describedby=QuarterTable_gzyq]").addClass("TrimLine"); */
                    }
                }, "data_dictionary_cache");
                $("#" + tableid).jqGrid('navGrid', "#" + navid, {
                    edit: hasRight("2001_OTSmgr_EditDataItem") ,
                    add: hasRight("2001_OTSmgr_AddDataItem")  ,
                    del: hasRight("2001_OTSmgr_DeleteDataItem")  ,
                    addtitle: ""+getLanguage("3000_144")+"",
                    deltitle: ""+getLanguage("3000_146")+"",
                    edittitle: ""+getLanguage("3000_145")+"",
                    addfunc: function () {
                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        if ($(oSelectNode).data("id") == null) {
                            OpenMsgDlg(  ""+getLanguage("auto_2649")+"");
                            return;
                        }
                        checkTextLen(50)
                        $('#nation_name').rules("add", {
                            checklength: true
                        });
                        $(".cellbox").val("");
                        $("#nation_system").val("0");
                        resetValidator(); //清除校验
                        

                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
                        $("#p_queryeditdlg").dialog("open");
                    },
                    search: false,
                    editfunc: function () {
                        var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');
                        if(IsNull(id)){
                        	 OpenMsgDlg(""+getLanguage("auto_2466")+"");
                             return;
                        }
                        checkTextLen(50)
                        $('#nation_name').rules("add", {
                            checklength: true
                        });
                        var rowdata = $("#" + tableid).jqGrid('getRowData', id);
                        $("#nation_name").val(rowdata["name"]);
                        $("#nation_system").val(rowdata["system"] );
                        $("#nation_desc").val(rowdata["Des"]);
                        resetValidator(); //清除校验
                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("3000_45")+"");
                        $("#p_queryeditdlg").dialog("open");
                    },
                    delfunc: function () {
                        var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');
                        if (IsNull(id)) {
                            OpenMsgDlg("" + getLanguage("auto_2466") + "");
                            return;
                        }

                       	var rowdata = $("#" + tableid).jqGrid('getRowData', id);
                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                        	
                            PostRequest( "/mainFrame/CommonResource/deleteDataDictionnaryItem", function (data) {
                                if (data["result"] == "Failed") {
                                    OpenMsgDlg(  data["param"]);
                                } else {
                                	if(rowdata){
                                		formatJqGridPage($("#" + tableid));
                                	}
                                    $("#" + tableid).jqGrid("delRowData", $("#" + tableid).jqGrid('getGridParam', 'selrow'));
                                    $("#" + tableid).trigger('reloadGrid');
                                }
                            }, {    "id": $("#" + tableid).jqGrid('getGridParam', 'selrow') });
                        }
                        );
                    }
                });
                $("#gbox_QuarterTable").css("width", "100%");
                $("#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-hdiv", "#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("width", "100%");
                $("#QuarterTable_nav").css("width", "100%");
            };
            $("#p_queryeditdlg").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("auto_679")+"",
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
                        if ($("#p_queryeditdlg").dialog("option", "title") == ""+getLanguage("0000_title_add")+"") {

                            var oSelectNode = $("#PositionTree").jstree("get_selected");
                            PostRequest(  "/mainFrame/CommonResource/addOrEditDataDictionnaryItem", function (data) {
                                if (data["result"] != "success") {
                                    OpenMsgDlg(  data["param"])
                                }
                                else {
                                    $("#" + tableid).trigger('reloadGrid');
                                    $(".cellbox").val("");
                                    $("#nation_system").val("0");
                                    $("#p_queryeditdlg").dialog("close");//关闭对话框
                                }
                            }, {
                                "parentid": $(oSelectNode).data("id"),
                                "name": $("#nation_name").val(),
                                "desc": $("#nation_desc").val(),
                            });
                        }
                        else {
                            var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');
                            PostRequest( "/mainFrame/CommonResource/addOrEditDataDictionnaryItem", function (data) {
                                if (data["result"] != "success") {
                                    OpenMsgDlg(  data["param"])
                                }
                                else {
                                	$(".cellbox").val("");
                                    $("#nation_system").val("0");
                                    $("#" + tableid).trigger('reloadGrid');
                                    $("#p_queryeditdlg").dialog("close");
                                }
                            }, {
                                "id": id,
                                "name": $("#nation_name").val(),
                                "system": $("#nation_system").val(),
                                "desc": $("#nation_desc").val(),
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

        }
        function resizectrl() {
            //$(".ui-jqgrid-bdiv", "#gview_itemgrid").css("height", getClientHeight() - $(".ui-tabs-nav").outerHeight() - 100-100);
            $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("height", getClientHeight() - $(".ui-jqgrid-bdiv", "#gview_QuarterTable").offset().top - 60);
           // $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("height", getClientHeight() - $(".ui-tabs-nav").outerHeight()-100-100);
           // $("#rightcontent").width(getClientWidth() - 350);
         //   $("#rightcontent").height(getClientHeight() - $("#rightcontent").offset().top - 15);
            //$("#rightcontent").width( getClientWidth()-$("#leftcontent").width() -25);
            $("#fd").height($("#rightcontent").height());
        }
        var Title_AddType = ""+getLanguage("3000_127")+"";
        var Title_ModifyType = ""+getLanguage("auto_1593")+"";
        var Title_AddNode = ""+getLanguage("3000_123")+"";
        var Title_ModifyNode = ""+getLanguage("auto_1594")+"";
        var bedit;  //编辑权限
        var bdel;   //册除权限
        var badd;   //添加权限
       // $("#PositionTree").css("height", document.documentElement.clientHeight - 80);
        function ModifyNodeTypeCallback(data) {
            if (data["result"] == "success") {
                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                var jsondata = $("#PositionTree").jstree("rename_node", selectedNode, $("#TypeCode").val()+":"+ $("#TypeName").val());
                $("#TypeModify").dialog("close");
            }
            else {
                OpenMsgDlg(  data["param"])
            }
        }
        function AddNodeTypeCallback(data) {
            if (data["result"] == "success") {
                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                var js = {
                    data: $("#TypeCode").val()+":"+$("#TypeName").val()
                };
                var NewNode = $("#PositionTree").jstree("create_node", selectedNode, "last", js, null, true);
                $(NewNode).data("id", data["param"]);
                $(NewNode).attr("notetype", "type");
                $("#PositionTree").jstree("open_node", selectedNode);
                $("#TypeName").val("");
                $("#TypeCode").val("");
                $("#TypeModify").dialog("close");//关闭对话框
            }
            else {
                OpenMsgDlg(  data["param"])
            }
        }
        function OnSumbit() {
            var jsondata = $("#PositionTree").jstree("get_json", -1, [], []);
            $.post( g_root+"/server/AjaxDepServer.aspx", { "update": JSON.stringify(jsondata) }, function (data) {
                $("#PositionTree").jstree("refresh", -1);
            }, "json");
        }
        function OnModifyType() {
            var SelectedNode = $("#PositionTree").jstree("get_selected");
            var path = $("#PositionTree").jstree("get_path", SelectedNode, false);
            var ary = [];
            ary = path;
            if (ary.length == 1) {
                OpenMsgDlg(  ""+getLanguage("auto_1595")+"");
                return;
            }
            var text = $("#PositionTree").jstree("get_text", SelectedNode);
            $("#TypeName").val(text.substring(text.indexOf(":") + 1));
            $("#TypeCode").val(text.substring(0,text.indexOf(":")));
            $("#TypeModify").dialog("option", { title: Title_ModifyType });
            $("#TypeModify").dialog("open");
        }
        function OnModifyNode() {
            var SelectedNode = $("#PositionTree").jstree("get_selected");
            var text = $("#PositionTree").jstree("get_text", SelectedNode);
            $("#NodeName").val(text.substring(text.indexOf(":") + 1));
            $("#NodeCode").val(text.substring(0, text.indexOf(":")));
            $("#NodeModify").dialog("option", { title: Title_ModifyNode });
            $("#NodeModify").dialog("open");
        }
        function DelNodeType() {
            var selectedNode = ($("#PositionTree").jstree("get_selected"));
            var path = $("#PositionTree").jstree("get_path", selectedNode, false);
            var ary = [];
            ary = path;
            if (ary.length == 1) {
                OpenMsgDlg(  ""+getLanguage("auto_1596")+"");
                return;
            }
            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {	 
                PostRequest(  "/mainFrame/Organize/deletepositiontype", function (data) {
                    if (data["result"] == "success") {
                        var jsondata = $("#PositionTree").jstree("delete_node", param);
                    }
                    else {
                        OpenMsgDlg(  data["param"])
                    }
                }, {  "id": $(param).data("id") });
            }, selectedNode);
        }
        function DelNodeNode() {
            var selectedNode = ($("#PositionTree").jstree("get_selected"));            
            OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function (param) {
                PostRequest(  "/mainFrame/Organize/deletePositionItem", function (data) {
                    if (data["result"] == "success") {
                        var jsondata = $("#PositionTree").jstree("delete_node", param);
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
	                $("#PositionTree").jstree("refresh", -1);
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
        function reflashtree() {
            $("#PositionTree").jstree("refresh", -1);
        }
        function DeleteNodeCallback(data) {
            if (data["result"] == "success") {
                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                var jsondata = $("#PositionTree").jstree("delete_node", selectedNode);
            }
            else {
                OpenMsgDlg(  data["param"])
            }
        }
        function InitTree() {
            var menuitems = {};
            menuitems["create"] = null;

           <%--  
                menuitems["createtype"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_127")+"",
                    "icon": "images/jstreeicon/page_white_add.png",
                    "action": function (obj) {

                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        if ($(oSelectNode).attr("notetype") == "type") {
                            AddNodeType();
                        }
                        else {
                            OpenMsgDlg(  ""+getLanguage("auto_2651")+"");
                        }
                    }
                };
            }
            else
            { --%>
                menuitems["createtype"] = null;
           /*  } */
            	
            <%--  {
                menuitems["createnode"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_123")+"",
                    "icon": "images/jstreeicon/page_white_add.png",
                    "action": function (obj) {
                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        
                        if ($(oSelectNode).attr("notetype") == "type") {
                            {
                                AddNode();
                            }
                        }
                        else {
                            OpenMsgDlg(  ""+getLanguage("auto_1597")+"");
                        }
                    }

                };
            }
            else
            { --%>
                menuitems["createnode"] = null;
           /*  } */
            
            <%--  
                menuitems["rename"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_45")+"",
                    "icon": "images/jstreeicon/page_white_edit.png",
                    "action": function (obj) {

                        var oSelectNode = $("#PositionTree").jstree("get_selected");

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
            { --%>
                menuitems["rename"] = null;
            /* } */

            <%--  

                {
                    menuitems["remove"] = {
                        "separator_before": false,
                        "separator_after": true,
                        "label": ""+getLanguage("0000_title_del")+"",
                        "icon": "images/jstreeicon/cut.png",
                        "action": function (obj) {
                            var oSelectNode = $("#PositionTree").jstree("get_selected");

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
            { --%>
                menuitems["remove"] = null;
            /* } */
            menuitems["ccp"] = null;
            menuitems["reflashtree"] = {
                "separator_before": false,
                "separator_after": true,
                "label": ""+getLanguage("3000_47")+"",
                "icon": "images/jstreeicon/door.png",
                "action": function (obj) { reflashtree(); }
            };

            $("#PositionTree")
            // call `.jstree` with the options object
                    .jstree({
                        // the `plugins` array allows you to configure the active plugins on this instance
                        // it makes sense to configure a plugin only if overriding the defaults
                        "json_data":
                    {

                        "ajax": {
                        	 "type": "post",
                            "url":  "/mainFrame/CommonResource/queryDataDictionnaryTree",
                            "dataType": "json",
                            "data":{"token":sGet( "token")}
                            
                            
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
                    })
                .bind("select_node.jstree", function () {
                	loadTabel();
                }).bind("load_node.jstree", function (e, data) {
                	data.inst.open_all(-1); 
                	//初始化的时候默认加载最顶层的数据
	           		 var oSelectNode = $("#PositionTree").jstree("get_selected");
	           		 if(!(oSelectNode && oSelectNode.length > 0)){
	           			 var treeData = data.inst.get_json();
	           			 var id = treeData && treeData.length > 0 ? treeData[0].metadata.id : void 0;
	           			 if(id){
	           				loadTabel(id);
	           			 }
	           		 }
               	});
        }
		function loadTabel(id) {
			if(!id){
				 var oSelectNode = $("#PositionTree").jstree("get_selected");
				 if ($(oSelectNode).attr("notetype") == "type") {
                     return;
                 } 
				 id = $(oSelectNode).data("id");
			}
			 $('#itemgrid').jqGrid("clearGridData");
             $("#QuarterTable").jqGrid("clearGridData");
             $("#QuarterTable").jqGrid('appendPostData', { "id":id });             
             $("#QuarterTable").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
		}

        function InitHtml() {
            InitTree();
            $("#PositionTree").attr("height", document.documentElement.clientHeight - 130);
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
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));

                                PostRequest(  "/mainFrame/CommonResource/addpositiontype", AddNodeTypeCallback, {   "parentNode": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(),"Code":$("#TypeCode").val() });
                            }
                            else if (Title == Title_ModifyType) {
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));


                                PostRequest(  "/mainFrame/CommonResource/editpositiontype", ModifyNodeTypeCallback, {   "id": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(), "Code": $("#TypeCode").val() });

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
                ////hide: 'fade',
                buttons:[
                	{
	                    text: ""+getLanguage("0000_ok")+"",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () {
	                        if ($(".NodeModify_needcheck").valid()) {
	                            var Title = $("#NodeModify").dialog("option", "title");
	                            if (Title == Title_AddNode) {
	                                var selectedNode = ($("#PositionTree").jstree("get_selected"));
	
	                                PostRequest( "/mainFrame/CommonResource/addPositionItem", function (data) {
	
	                                    if (data["result"] == "success") {
	                                        var selectedNode = ($("#PositionTree").jstree("get_selected"));
	                                        var js = {
	                                            data: { "title": $("#NodeCode").val() + ":" + $("#NodeName").val(), "icon": "images/adims.ico" }
	                                        };
	                                        var NewNode = $("#PositionTree").jstree("create_node", selectedNode, "last", js, null, true);
	
	                                        $(NewNode).data("id", data["param"]);
	                                        $("#PositionTree").jstree("open_node", selectedNode);
	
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
	                                var selectedNode = ($("#PositionTree").jstree("get_selected"));
	                                PostRequest(  
                                		"/mainFrame/CommonResource/editPositionItem",  
                                		function (data) {
		                                    if (data["result"] == "success") {     
		                                        var selectedNode = ($("#PositionTree").jstree("get_selected"));
		                                        var jsondata = $("#PositionTree").jstree("rename_node", selectedNode,$("#NodeCode").val()+":"+  $("#NodeName").val());
		                                        $("#NodeModify").dialog("close");
		
		                                    }
		                                    else {
		                                        OpenMsgDlg(  data["param"])
		                                    }
		                                },
		                                {  
		                                	"id": $(selectedNode).data("id"), 
		                                	"NodeContent": $("#NodeName").val(), 
		                                	"Code": $("#NodeCode").val()
	                                	} 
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
            $("#tabs").tabs({ activate: function (event, eventData) {
           	   		resizectrl();
            	}
         	});
            var Layout = new Vue({
            	el: "#pagesWrap",
            	data: function() {
            		return {
            			
            		}
            	},
            	methods: {
            		resize() {
            			setTimeout(function() {
            				resizectrl();
            			}, 100)
            		}
            	}
            })
            // 添加的时候
            var p_queryeditdlgVue = new Vue({
				el:"#p_queryeditdlg",
				data: function() {
					return {}
				}
			})
            bedit = true;
            bdel = true;
            badd = true;
            InitHtml();
            InitPositionTable(""+getLanguage("auto_2652")+"", "QuarterTable", "QuarterTable_nav", getClientWidth() - 330, getContentHeight() - 100);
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
	                        var oSelectNode = $("#PositionTree").jstree("get_selected");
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
	
	                            var oSelectNode = $("#PositionTree").jstree("get_selected");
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
            $("#gbox_itemgrid").css("width", "100%");
            $("#gview_itemgrid").css("width", "100%");
            $(".ui-jqgrid-hdiv", "#gview_itemgrid").css("width", "100%");
            $(".ui-jqgrid-bdiv", "#gview_itemgrid").css("width", "100%");
            $("#itemgrid_nav").css("width", "100%");
            resizectrl();
        });
    </script>
	
</body>
<script type="text/javascript" language="javascript">
    $(function () {
                let domNode = $(".dataDictionaryPage")[0]
                console.log('dataDictionaryPage:domNode', domNode);
                // this.$nextTick(() => {
                window.frameTour = new Shepherd.Tour({
                    defaultStepOptions: {
                        cancelIcon: {
                            enabled: true
                        },
                        // modalOverlayOpeningPadding: 5,
                        // 空白像素的圆角
                        // modalOverlayOpeningRadius: 3,    
                        // scrollTo: true,
                        scrollTo: { behavior: 'smooth', block: 'center' },
                        popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
                    },
                    useModalOverlay: true,
                    classes: 'shadow-md bg-purple-dark',
                    modalContainer: domNode,
                    stepsContainer: domNode
                    // highlightClass:"shepherd-step-highlight",
                })
                console.log('dataDictionaryPage:window', window);
            })
</script>
</html>
