<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteMulVisitorComDlg" style="display:none" title=<spring:message code="1000_editEmployeeDlg_password"/> >

    <div id="select_MulVisitorComTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var MulVisitorComview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedMulVisitorCom() {
        var SelectedNode = $("#select_MulVisitorComTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_MulVisitorComTreeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    var selectMulVisitorComCallBack = null;
var OpenSelecteMulVisitorComInner_param = null;

    function OpenSelecteMulVisitorCompanyInner(callBack,params) {

		selectMulVisitorComCallBack = callBack;

		if(typeof(params) != 'undefined'){
			OpenSelecteMulVisitorComInner_param = params;

		}else{
			OpenSelecteMulVisitorComInner_param = null;
		}

		if (!MulVisitorComview_hasloadtree) {
			MulVisitorComview_hasloadtree = true;
			$("#select_MulVisitorComTreeView")

			.jstree(
					{
						"json_data" : {

							"ajax" : {
								"type" : "post",
								"url" : "/mainFrame/Organize/queryDepartment",
								"dataType" : "json",
								"data" : {
									"filter" : "all",
									"needcode" : true,
									"fromVisitor" : 'isVisitor',"token":sGet("token")
								}
							}
						},
						"checkbox" : {
							"two_state" : true
						},
						"contextmenu" : {
							select_node : true,
							items : {

								"create" : null,
								"rename" : null,
								"remove" : null,
								"ccp" : null,
								"all" : {

									"label" : ""+getLanguage("auto_810")+"",
									"action" : function(obj) {

										$("#select_MulVisitorComTreeView").jstree(
												"check_all");

									}
								},

								"notall" : {

									"label" : ""+getLanguage("auto_1609")+"",
									"action" : function(obj) {

										$("#select_MulVisitorComTreeView").jstree(
												"uncheck_all");

									}

								},
								"reverse" : {
									"separator_before" : false,
									"separator_after" : true,
									"label" : ""+getLanguage("auto_1610")+"",
									"action" : function(obj) {

										var checkednodes = $(
												"#select_MulVisitorComTreeView")
												.jstree("get_checked");
										var uncheckednodes = $(
												"#select_MulVisitorComTreeView")
												.jstree("get_unchecked");

										$.each(checkednodes, function(i, n) {

											$("#select_MulVisitorComTreeView").jstree(
													"uncheck_node", $(n));

										});
										$.each(uncheckednodes, function(i, n) {

											$("#select_MulVisitorComTreeView").jstree(
													"check_node", n);

										});

									}

								},
								"allchild" : {

									"label" : ""+getLanguage("auto_1611")+"",
									"action" : function(obj) {
										var nodes = obj.find("li");
										$("#select_MulVisitorComTreeView").jstree(
												"check_node", obj);
										$.each(nodes, function(index, value) {

											$("#select_MulVisitorComTreeView").jstree(
													"check_node", value);
										});

									}

								},
								"notallchild" : {

									"label" : ""+getLanguage("auto_1612")+"",
									"action" : function(obj) {
										var nodes = obj.find("li");
										$("#select_MulVisitorComTreeView").jstree(
												"uncheck_node", obj);
										$.each(nodes, function(index, value) {

											$("#select_MulVisitorComTreeView").jstree(
													"uncheck_node", value);
										});

									}

								}

							}
						},
						"themes" : {
							"theme" : "apple"
						},
						"plugins" : [ "themes", "json_data", "ui", "checkbox",
								"contextmenu" ]
					}).bind("load_node.jstree", function(e, data) {
				data.inst.open_all(-1);

				if(OpenSelecteMulVisitorComInner_param !== null){	
									
					var temp = OpenSelecteMulVisitorComInner_param.split(",");

					$.each(temp, function(i,v){
						
						$("#select_MulVisitorComTreeView").jstree(
							"check_node",  $("#select_MulVisitorComTreeView").find("#"+v) );
					})
				}

			});

			$("#selecteMulVisitorComDlg").dialog({

				autoOpen : false,
				width : getClientWidth() - 500,
				title : ""+getLanguage("auto_1614")+"",
				height : getClientHeight() - 180,
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				//show: 'fade',
				////hide: 'fade',
				buttons :

				[

				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {

						selectMulVisitorComartmentOK();

					}
				}, {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {

						$(this).dialog("close");

					}
				}

				],
				close : function() {
					$(this).dialog("close");
				}
			});
		} else {
			$("#select_MulVisitorComTreeView").jstree("refresh");
		}
		$("#selecteMulVisitorComDlg").dialog("open");
		return false;
	}

	function selectMulVisitorComartmentOK() {

		var SelectedNode = null;

		SelectedNode = $("#select_MulVisitorComTreeView").jstree("get_checked"); //使用get_checked方法

		var selectcfg = [];

		$.each(SelectedNode, function(index, value) {
			var temp = {}
			temp["id"] = $(value).attr("id");
			temp["code"] = $(value).attr("code");

			var vleue=$("#select_MulVisitorComTreeView").jstree("get_text",value);
			temp["value"] = vleue.substr(vleue.indexOf(":")+1);
			selectcfg.push(temp);
		});

		selectMulVisitorComCallBack(selectcfg);

		$("#selecteMulVisitorComDlg").dialog("close");

	}
</script>
