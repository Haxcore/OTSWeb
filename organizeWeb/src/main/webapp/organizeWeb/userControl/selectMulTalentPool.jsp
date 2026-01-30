<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selecteMulTalentDlg" style="display:none" title="<spring:message code='auto_1613'/>" >

    <div id="select_MulTalentTreeView">

    </div>



</div>

<script type="text/javascript" language="javascript">

    var MulTalentview_hasloadtree = false;

    var SelectedNodeCfg;

    function GetSelectedMulTalent() {
        var SelectedNode = $("#select_MulTalentTreeView").jstree("get_selected");

        if (SelectedNode.length == 0) {
            return null;
        }

        var text =  $("#select_MulTalentTreeView").jstree("get_text", SelectedNode) ;

       var t= text.split(":");

        return { "ID": SelectedNode.data("id"), "Name":t[1], "Code":t[0]};
    }

    var selectMulTalentCallBack = null;
	var OpenSelecteMulTalentInner_param = null;

    function OpenSelecteMulTalentInner(callBack,param) {
		selectMulTalentCallBack = callBack;
		OpenSelecteMulTalentInner_param = param

		if (!MulTalentview_hasloadtree) {
			MulTalentview_hasloadtree = true;
			$("#select_MulTalentTreeView")

			.jstree({
				"json_data" : {

					"ajax" : {
						"type" : "post",
							"url": "/mainFrame/trainWeb/queryTypeTree",
						"dataType" : "json",
						"data" : {
							"rootid": "TalentTreeRoot","token":sGet("token")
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

								$("#select_MulTalentTreeView").jstree(
										"check_all");

							}
						},

						"notall" : {

							"label" : ""+getLanguage("auto_1609")+"",
							"action" : function(obj) {

								$("#select_MulTalentTreeView").jstree(
										"uncheck_all");

							}

						},
						"reverse" : {
							"separator_before" : false,
							"separator_after" : true,
							"label" : ""+getLanguage("auto_1610")+"",
							"action" : function(obj) {

								var checkednodes = $(
										"#select_MulTalentTreeView")
										.jstree("get_checked");
								var uncheckednodes = $(
										"#select_MulTalentTreeView")
										.jstree("get_unchecked");

								$.each(checkednodes, function(i, n) {

									$("#select_MulTalentTreeView").jstree(
											"uncheck_node", $(n));

								});
								$.each(uncheckednodes, function(i, n) {

									$("#select_MulTalentTreeView").jstree("check_node", n);

								});

							}

						},
						"allchild" : {

							"label" : ""+getLanguage("auto_1611")+"",
							"action" : function(obj) {
								var nodes = obj.find("li");
								$("#select_MulTalentTreeView").jstree(
										"check_node", obj);
								$.each(nodes, function(index, value) {

									$("#select_MulTalentTreeView").jstree(
											"check_node", value);
								});

							}

						},
						"notallchild" : {

							"label" : ""+getLanguage("auto_1612")+"",
							"action" : function(obj) {
								var nodes = obj.find("li");
								$("#select_MulTalentTreeView").jstree(
										"uncheck_node", obj);
								$.each(nodes, function(index, value) {

									$("#select_MulTalentTreeView").jstree(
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
					let list = OpenSelecteMulTalentInner_param.ids
					if(list.length){
						list.map(el=>{
                            $("#select_MulTalentTreeView").jstree("check_node", $("#select_MulTalentTreeView").find("#"+el) );
						})
					}
				});

			$("#selecteMulTalentDlg").dialog({

				autoOpen : false,
				width : getClientWidth() - 500,
				title : ""+getLanguage("auto_1613")+"",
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

						selectMulTalentOK();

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
			$("#select_MulTalentTreeView").jstree("refresh");
		}
		
		$("#selecteMulTalentDlg").dialog("open");
		return false;
	}

	function selectMulTalentOK() {

		var SelectedNode = null;

		SelectedNode = $("#select_MulTalentTreeView").jstree("get_checked"); //使用get_checked方法

		var selectcfg = [];
		$.each(SelectedNode, function(index, value) {
			var temp = {}
			temp["id"] = $(value).attr("id");
			temp["value"] = $("#select_MulTalentTreeView").jstree("get_text",value)
			selectcfg.push(temp);
		});

		selectMulTalentCallBack(selectcfg);

		$("#selecteMulTalentDlg").dialog("close");

	}
</script>
