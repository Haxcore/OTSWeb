<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteMulDepDlg" style="display:none" title=<spring:message code="1000_editEmployeeDlg_password"/> >

    <div id="select_MulDepTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var MulDepview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedMulDep() {
        var SelectedNode = $("#select_MulDepTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_MulDepTreeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    var selectMulDepCallBack = null;
	var OpenSelecteMulDepInner_param = null;

    function OpenSelecteMulDepInner(callBack,params) {
		selectMulDepCallBack = callBack;

		if(typeof(params) != 'undefined')
			{
			OpenSelecteMulDepInner_param = params;
			}
		else
			 {
			OpenSelecteMulDepInner_param = null;
			 }
			
		if (!MulDepview_hasloadtree) {
			MulDepview_hasloadtree = true;
			$("#select_MulDepTreeView").jstree(
					{
						"json_data" : {

							"ajax" : {
								"type" : "post",
								"url" : "/mainFrame/Organize/queryDepartment",
								"dataType" : "json",
								"data" : {
									"filter" : "all",
									"needcode" : true,"token":sGet("token")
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

										$("#select_MulDepTreeView").jstree(
												"check_all");

									}
								},

								"notall" : {

									"label" : ""+getLanguage("auto_1609")+"",
									"action" : function(obj) {

										$("#select_MulDepTreeView").jstree(
												"uncheck_all");

									}

								},
								"reverse" : {
									"separator_before" : false,
									"separator_after" : true,
									"label" : ""+getLanguage("auto_1610")+"",
									"action" : function(obj) {

										var checkednodes = $(
												"#select_MulDepTreeView")
												.jstree("get_checked");
										var uncheckednodes = $(
												"#select_MulDepTreeView")
												.jstree("get_unchecked");

										$.each(checkednodes, function(i, n) {

											$("#select_MulDepTreeView").jstree(
													"uncheck_node", $(n));

										});
										$.each(uncheckednodes, function(i, n) {

											$("#select_MulDepTreeView").jstree(
													"check_node", n);

										});

									}

								},
								"allchild" : {

									"label" : ""+getLanguage("auto_1611")+"",
									"action" : function(obj) {
										$("#select_MulDepTreeView").jstree(
												"check_node", obj);
										
										var nodes = obj.find("li");

										$.each(nodes, function(index, value) {

											$("#select_MulDepTreeView").jstree(
													"check_node", value);
										});

									}

								},
								"notallchild" : {

									"label" : ""+getLanguage("auto_1612")+"",
									"action" : function(obj) {
										$("#select_MulDepTreeView").jstree(
												"uncheck_node", obj);
										
										var nodes = obj.find("li");

										$.each(nodes, function(index, value) {

											$("#select_MulDepTreeView").jstree(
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
				if(OpenSelecteMulDepInner_param != null)
					{
					
					var temp = OpenSelecteMulDepInner_param.split(",");
					$.each(temp, function(i,v){
						
						$("#select_MulDepTreeView").jstree(
								"check_node",  $("#select_MulDepTreeView").find("#"+v) );
					})
					}
			});

			$("#selecteMulDepDlg").dialog({

				autoOpen : false,
				width : getClientWidth() - 500,
				title : ""+getLanguage("auto_1605")+"",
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

						selectMulDepartmentOK();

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
			$("#select_MulDepTreeView").jstree("refresh");
		}
		$("#selecteMulDepDlg").dialog("open");
		return false;
	}

	function selectMulDepartmentOK() {

		var SelectedNode = null;

		SelectedNode = $("#select_MulDepTreeView").jstree("get_checked"); //使用get_checked方法

		var selectcfg = [];

		$.each(SelectedNode, function(index, value) {
			var temp = {}
			temp["id"] = $(value).attr("id");
			temp["code"] = $(value).attr("code");
			var vleue=$("#select_MulDepTreeView").jstree("get_text",value);
			temp["value"] = vleue.substr(vleue.indexOf(":")+1);
			selectcfg.push(temp);
		});
		console.log('部门',selectcfg);
		selectMulDepCallBack(selectcfg);

		$("#selecteMulDepDlg").dialog("close");

	}
</script>
