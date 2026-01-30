<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteMulCompanyDlg" style="display:none" >

    <div id="select_MulCmpTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var MulCmpview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedMulCmp() {
        var SelectedNode = $("#select_MulCmpTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_MulCmpTreeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    var selectMulCmpCallBack = null;
	var OpenSelecteMulCmpInner_param = null;

    function OpenSelecteMulCmpInner(callBack,params) {
		selectMulCmpCallBack = callBack;

		if(typeof(params) != 'undefined')
			{
			OpenSelecteMulCmpInner_param = params;
			}
		else
			 {
			OpenSelecteMulCmpInner_param = null;
			 }
			
		if (!MulCmpview_hasloadtree) {
			MulCmpview_hasloadtree = true;
			$("#select_MulCmpTreeView").jstree(
					{
						"json_data" : {

							"ajax" : {
								"type" : "post",
								"url" : "/mainFrame/Organize/queryDepartment",
								"dataType" : "json",
								"data" : {
									"filter" : "all",
									"fromVisitor" : 'isCompany',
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

										$("#select_MulCmpTreeView").jstree(
												"check_all");

									}
								},

								"notall" : {

									"label" : ""+getLanguage("auto_1609")+"",
									"action" : function(obj) {

										$("#select_MulCmpTreeView").jstree(
												"uncheck_all");

									}

								},
								"reverse" : {
									"separator_before" : false,
									"separator_after" : true,
									"label" : ""+getLanguage("auto_1610")+"",
									"action" : function(obj) {

										var checkednodes = $(
												"#select_MulCmpTreeView")
												.jstree("get_checked");
										var uncheckednodes = $(
												"#select_MulCmpTreeView")
												.jstree("get_unchecked");

										$.each(checkednodes, function(i, n) {

											$("#select_MulCmpTreeView").jstree(
													"uncheck_node", $(n));

										});
										$.each(uncheckednodes, function(i, n) {

											$("#select_MulCmpTreeView").jstree(
													"check_node", n);

										});

									}

								},
								"allchild" : {

									"label" : ""+getLanguage("auto_1611")+"",
									"action" : function(obj) {
										$("#select_MulCmpTreeView").jstree(
												"check_node", obj);
										
										var nodes = obj.find("li");

										$.each(nodes, function(index, value) {

											$("#select_MulCmpTreeView").jstree(
													"check_node", value);
										});

									}

								},
								"notallchild" : {

									"label" : ""+getLanguage("auto_1612")+"",
									"action" : function(obj) {
										$("#select_MulCmpTreeView").jstree(
												"uncheck_node", obj);
										
										var nodes = obj.find("li");

										$.each(nodes, function(index, value) {

											$("#select_MulCmpTreeView").jstree(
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
				if(OpenSelecteMulCmpInner_param != null)
					{
					
					var temp = OpenSelecteMulCmpInner_param.split(",");
					$.each(temp, function(i,v){
						
						$("#select_MulCmpTreeView").jstree(
								"check_node",  $("#select_MulCmpTreeView").find("#"+v) );
					})
					}
			});

			$("#selecteMulCompanyDlg").dialog({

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

						selectMulCmpartmentOK();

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
			$("#select_MulCmpTreeView").jstree("refresh");
		}
		$("#selecteMulCompanyDlg").dialog("open");
		return false;
	}

	function selectMulCmpartmentOK() {

		var SelectedNode = null;

		SelectedNode = $("#select_MulCmpTreeView").jstree("get_checked"); //使用get_checked方法

		var selectcfg = [];

		$.each(SelectedNode, function(index, value) {
			var temp = {}
			temp["id"] = $(value).attr("id");
			temp["code"] = $(value).attr("code");
			var vleue=$("#select_MulCmpTreeView").jstree("get_text",value);
			temp["value"] = vleue.substr(vleue.indexOf(":")+1);
			selectcfg.push(temp);
		});
		console.log('部门',selectcfg);
		selectMulCmpCallBack(selectcfg);

		$("#selecteMulCompanyDlg").dialog("close");

	}
</script>
