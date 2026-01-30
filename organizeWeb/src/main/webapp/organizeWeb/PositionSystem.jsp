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
</style>
<form>
<%@ include file="../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>

   <div class="container-fluid  form-horizontal "   id="pagesWrap">

 <two-layout v-on:resize-func = "resize">
		  	<template  v-slot:left>
					<div class="fd-wrap">
						<div id="fd" style="height: 95%; width: 100%; display: flex; flex-direction: column">
							  <legend style="padding-top: 10px;"><spring:message code="auto_1584"/></legend>
							<div style="width: 100%; flex: 1;overflow: auto">
								<div id="PositionTree" style="margin-left: 10px"></div>
							</div>
						</div>
					</div>
				</template>
				
					<template  v-slot:right>
					<fieldset id="Iteminfo" style="margin-top: 10px;">
					 	<legend><spring:message code="3000_38"/></legend>
                <div id="info_basic2" style="width: 100%;">
                    <table id="QuarterTable">
                    </table>
                    <div id="QuarterTable_nav">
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
                <td><spring:message code="auto_1585"/><span class="required_prompt">*</span></td>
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
                    <span><spring:message code="auto_1549"/>:</span>
                </td>
                <td> </td>
                <td>
                    <input type="text" id="p_queryquarterscode"   placeholder="<spring:message code='auto_1546'/>"  name="p_queryquarterscode" class="TextBoxStyle  " />
                </td>


                <td>
                    <span><spring:message code="auto_1543"/>:</span>
                </td>
                <td><span class="required_prompt" style="color:red">*</span></td>
                <td>
                    <input type="text" id="p_queryquartersname" name="p_queryquartersname" class="TextBoxStyle required p_queryeditdlg_needcheck" />
                </td>

            </tr>

            <tr>
                <td>
                    <span><spring:message code="auto_639"/>:</span>
                </td>

                <td></td>
                <td  colspan="4">
                    
                    <textarea rows="5" id="p_queryquartersdesc"  style="width:100%">
                    </textarea>

                </td>
            </tr>

             <tr>
                <td>
                    <span><spring:message code="auto_640"/>:</span>
                </td>

                <td></td>
                <td  colspan="4">
                    
                    <textarea rows="5" id="p_rzyqDesc"  style="width:100%">
                    </textarea>

                </td>
            </tr> 
             <tr>
                <td>
                    <span><spring:message code="auto_641"/>:</span>
                </td>

                <td></td>
                <td  colspan="4">
                    
                    <textarea rows="5" id="p_gzyq"  style="width:100%">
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
                    <span><spring:message code="auto_638"/>: </span> 
                </td>
                <td>

                    <input type="text" id="NodeCode" name="NodeCode"  placeholder="<spring:message code='auto_1546'/>" class="  TextBoxStyle" />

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
     // 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			// $("#pagesWrap").css("height", getClientHeight());
			$("#QuarterTable").setGridWidth( $("#Iteminfo").width());
			$("#QuarterTable").setGridHeight(getClientHeight() - 160);
        } 

        function resetValidator() {
			validateInit.resetForm();
			var errorDomArr = $(".has-error");
			errorDomArr.each(function() {
				$(this).removeClass("has-error");
			})
		}
     
        function InitPositionTable(gridcaption, tableid, navid, gridwidth, gridheight) {
            {



                $("#" + tableid).cacheGrid({ 
                    datatype: "local",
                    url:   '/mainFrame/Organize/queryquarters',
                    width: gridwidth,
                    height: gridheight,
                    pager: '#' + navid,
                    mtype: 'post',
                    rownumbers: true,
                    postData: { "querycolumn": JSON.stringify(['quarterscode', 'quartersname', 'Des', 'rzyqDesc', 'gzyq', 'id', 'position', 'positionid', 'positiontype', 'positiontypeid']), "idcolumn": "id" },
                    colNames: [''+getLanguage('auto_638')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('auto_639')+'', ''+getLanguage('auto_640')+'', ''+getLanguage('auto_641')+'', 'id', ''+getLanguage('auto_642')+'', ''+getLanguage('auto_643')+'', ''+getLanguage('auto_644')+'', ''+getLanguage('auto_645')+''],
                    colModel: [
                        { name: 'quarterscode', index: 'quarterscode', align: 'left', sorttype: "text", sortable: false, editable: true, editrules: { required: true} },
                        { name: 'quartersname', index: 'quartersname', align: 'left',  sorttype: "text", sortable: false, editable: true, editrules: { required: true } },
                        { name: 'Des', index: 'Des', sorttype: "text", sortable: false, editable: true, align: 'left' },
                        { name: 'rzyqDesc', align: 'left' },
                        { name: 'gzyq', align: 'left' },
                        { name: 'id', hidden: true, hidedlg: true },
                        { name: 'position', align: 'left' },
                        { name: 'positionid', align: 'left', hidden: true, hidedlg: true },
                        { name: 'positiontype', align: 'left',hidden: true, hidedlg: true },
                        { name: 'positiontypeid', align: 'left', hidden: true, hidedlg: true },
                    ],
                    ondblClickRow: function (rowid, irow, iCol, e) {

                        $("#edit_" + tableid).trigger('click');
                    },
                    multiselect: true,
                    caption: null,
                    viewrecords: true,
                    rowNum: 30,
                    rowList: [30, 50, 80],
                    sortname: "quartersname",
                    sortorder: "asc",

                    gridComplete: function (pgButton) {
                         $("td[aria-describedby=QuarterTable_rzyqDesc]").addClass("TrimLine");
                         $("td[aria-describedby=QuarterTable_Des]").addClass("TrimLine");
                         $("td[aria-describedby=QuarterTable_gzyq]").addClass("TrimLine");
                    },
                    loadComplete: function() {
                    	// $("#pagesWrap").css("height", getClientHeight());
                    	$("#"+tableid).setGridHeight(gridheight);
                    }
                }, "position_system_cache");


                $("#" + tableid).jqGrid('navGrid', "#" + navid, {
                    edit:hasRight("200026")   ,
                    add: hasRight("200025")    ,
                    del: hasRight("200027")   ,
                    addtitle: ""+getLanguage("auto_1588")+"", deltitle: ""+getLanguage("auto_1589")+"", edittitle: ""+getLanguage("auto_1590")+"", addfunc: function () {
                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        if ($(oSelectNode).data("id") == null || $(oSelectNode).attr("notetype") == "type") {
                            OpenMsgDlg(  ""+getLanguage("auto_1591")+"");
                            return;
                        }
                        checkTextLen(20)//校验输入长度为50

                        $('#p_queryquartersname').rules("add", {
                            checklength: true
                        });
                        $("#p_queryquartersname").val("");
                        $("#p_queryquarterscode").val("");
                        $("#p_rzyqDesc").val("");
                        $("#p_gzyq").val("");

                        $("#p_queryquartersdesc").val("");
                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
                        resetValidator()
                        $("#p_queryeditdlg").dialog("open");
                    }, 
                    search: false,
                    editfunc: function () {
                        var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');
                        
                        
                        if(id == null)
                        	{
                        	  OpenMsgDlg(  ""+getLanguage("auto_1592")+"");
                              return;
                        	}
                        var rowdata = $("#" + tableid).jqGrid('getRowData', id);
                        $("#p_queryquartersname").val(rowdata["quartersname"]);
                        $("#p_queryquarterscode").val(rowdata["quarterscode"]);
                        $("#p_queryquartersdesc").val(rowdata["Des"]);

                        $("#p_rzyqDesc").val(rowdata["rzyqDesc"]);
                        $("#p_gzyq").val(rowdata["gzyq"]);

                        $("#p_queryeditdlg").dialog("option", "title", ""+getLanguage("3000_45")+"");
                        resetValidator()
                        $("#p_queryeditdlg").dialog("open");
                    },

                    delfunc: function () {

                        var $jqgried = $("#" + tableid);
						var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg( ""+getLanguage("auto_1592")+"");
	                        return;
						}
						var _param = {
							"ids" : JSON.stringify(selectid),

                        };
                    	 
                    	 
                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
                            PostRequest( "/mainFrame/Organize/deletequarter", function (data) {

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
                $("#gbox_QuarterTable").css("width", "100%");
                $("#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-hdiv", "#gview_QuarterTable").css("width", "100%");
                $(".ui-jqgrid-bdiv", "#gview_QuarterTable").css("width", "100%");
                $("#QuarterTable_nav").css("width", "100%");
            };


            $("#p_queryeditdlg").dialog({closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("auto_1590")+"",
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
                        if(containsIllegalChar($("#p_queryquartersname").val())){//判断职位是否包含非负字符
                            OpenMsgDlg(getLanguage("3000_38")+getLanguage("z_0011"));
                        	return;
                        }

                        if ($("#p_queryeditdlg").dialog("option", "title") == ""+getLanguage("0000_title_add")+"") {
                            var oSelectNode = $("#PositionTree").jstree("get_selected");
                            PostRequest(  "/mainFrame/Organize/addquarter", function (data) {

                                if (data["result"] != "success") {
                                    OpenMsgDlg(  data["param"])
                                }
                                else {
                                    $("#" + tableid).trigger('reloadGrid');
                                    $("#p_queryquartersname").val("");
                                    $("#p_queryquarterscode").val("");
                                    $("#p_queryquartersdesc").val("");
                                    $("#p_queryeditdlg").dialog("close");//关闭对话框
                                    resetValidator()
                                }



                            }, {
                                "parentid": $(oSelectNode).data("id"),
                                "quartersname": $("#p_queryquartersname").val(),
                                "Code": $("#p_queryquarterscode").val(),
                                "desc": $("#p_queryquartersdesc").val(),
                                "rzyqDesc": $("#p_rzyqDesc").val(),
                                "gzyq": $("#p_gzyq").val()

                            });
                        }
                        else {
                            var id = $("#" + tableid).jqGrid('getGridParam', 'selrow');

                            PostRequest( "/mainFrame/Organize/editquarter", function (data) {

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
                                "rzyqDesc": $("#p_rzyqDesc").val(),
                                "gzyq": $("#p_gzyq").val(),
                                "quartersname": $("#p_queryquartersname").val(), 
                                "Code": $("#p_queryquarterscode").val(), 
                                "desc": $("#p_queryquartersdesc").val()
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



            ]  ,
                close: function () {

                }
            });
            reloadQuarterTableData();
        }
        // 重新加载表格的数据
        function reloadQuarterTableData(id) {
        	id= id || "";
        	$('#itemgrid').jqGrid("clearGridData");
            $("#QuarterTable").jqGrid('appendPostData', { "id": id});
            $("#QuarterTable").jqGrid('setGridParam', { datatype: 'json' ,'page':1}).trigger('reloadGrid');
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
            	data = eval("("+data["param"]+")");
            	
                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                var jsondata = $("#PositionTree").jstree("rename_node", selectedNode, data["code"]+":"+ $("#TypeName").val());
                $("#TypeModify").dialog("close");
            }
            else {
                OpenMsgDlg(  data["param"])
            }
        }

        function AddNodeTypeCallback(data) {

        
        	
            if (data["result"] == "success") {
            	data = eval("("+data["param"]+")");
            	
                var selectedNode = ($("#PositionTree").jstree("get_selected"));
                var js = {
                    data: data["code"]+":"+$("#TypeName").val()
                };
                var NewNode = $("#PositionTree").jstree("create_node", selectedNode, "last", js, null, true);

            
                $(NewNode).data("id", data["id"]);
                 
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
            $.post( g_root+"/server/AjaxDepServer.aspx", {"token":sGet("token") ,"update": JSON.stringify(jsondata) }, function (data) {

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

          
 
           
            if ( hasRight("200024")   ) {
                menuitems["createnode"] = {
                    "separator_before": false,
                    "separator_after": true,
                    "label": ""+getLanguage("3000_123")+"",
                    "icon": "images/jstreeicon/page_white_add.png",
                    "action": function (obj) {
                        var oSelectNode = $("#PositionTree").jstree("get_selected");

                        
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
            
            if ( hasRight("200021")    ) {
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
            {
                menuitems["rename"] = null;
            }

            if (hasRight("200022")   ) {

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
            {
                menuitems["remove"] = null;
            }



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
                            "url":  "/mainFrame/Organize/querypositionsystem",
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
                    }) 
                .bind("select_node.jstree", function () {

                	  var oSelectNode = $("#PositionTree").jstree("get_selected");
                      var id =  $(oSelectNode).data("id");
                      if ($(oSelectNode).attr("notetype") == "type") {
                      	id = "";
                      } 
                      reloadQuarterTableData(id);
                }).bind("load_node.jstree", function (e, data) { data.inst.open_all(-1); });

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

                                PostRequest(  "/mainFrame/Organize/addpositiontype", AddNodeTypeCallback, {   "parentNode": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(),"Code":$("#TypeCode").val() });
                            }
                            else if (Title == Title_ModifyType) {
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));


                                PostRequest(  "/mainFrame/Organize/editpositiontype", ModifyNodeTypeCallback, {   "id": $(selectedNode).data("id"), "NodeContent": $("#TypeName").val(), "Code": $("#TypeCode").val() });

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
                        	 if(containsIllegalChar($("#NodeName").val())){//判断职务名称是否包含非负字符
                                 OpenMsgDlg(getLanguage("auto_642")+getLanguage("z_0011"));
                             	return;
                             }
                            var Title = $("#NodeModify").dialog("option", "title");
                            if (Title == Title_AddNode) {
                                var selectedNode = ($("#PositionTree").jstree("get_selected"));

                                PostRequest( "/mainFrame/Organize/addPositionItem", function (data) {

                                    if (data["result"] == "success") {
                                        var selectedNode = ($("#PositionTree").jstree("get_selected"));
                                        
                                        data = eval("("+data["param"]+")");
                                        
                                        var js = {
                                            data: { "title":data["code"] + ":" + $("#NodeName").val(), "icon": "images/adims.ico" }
                                        };
                                        var NewNode = $("#PositionTree").jstree("create_node", selectedNode, "last", js, null, true);

                                        $(NewNode).data("id", data["id"]);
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
                                PostRequest(  "/mainFrame/Organize/editPositionItem",   function (data) {

                                    if (data["result"] == "success") {
                                        
                                    	   data = eval("("+data["param"]+")");
                                    	   
                                        var selectedNode = ($("#PositionTree").jstree("get_selected"));
                                        var jsondata = $("#PositionTree").jstree("rename_node", selectedNode,data["code"]+":"+  $("#NodeName").val());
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
							  $("#QuarterTable").setGridWidth( $("#Iteminfo").width());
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
            InitPositionTable(""+getLanguage("1000_Positionmgr")+"", "QuarterTable", "QuarterTable_nav", getClientWidth() - 330, getClientHeight() - 160);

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
