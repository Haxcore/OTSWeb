<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
		<!DOCTYPE html>
		<html>
		<head>
			<meta charset="utf-8">
			<title>Insert title here</title>
		</head>
		<%@ include file="../commonResource/jsp/head.jsp" %>
		<body class="dataDictionaryPage">
			<form>
				<div style="margin: 10px">
					<div class="tab-pane fade in">
						<div id="orgComTree" class="Tree"></div>
					</div>
				</div>
			</form>
			<div id="orgDepModify" style="display: none">
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="required-icon">*</div>
						<div class="labelName"><spring:message code="auto_638"/></div>
					</div>
					<div class="inputCont">
						<input type="text" id="orgDepartmentCode" placeholder="<spring:message code='auto_1546'/>" name="orgDepartmentCode" class="" />
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='z_0787'/>"></a>
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="required-icon">*</div>
						<div class="labelName"><spring:message code="1000_2"/></div>
					</div>
					<div class="inputCont">
						<input type="text" id="orgDepartmentName" name="orgDepartmentName" class="required DepModify_needcheck" />
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='auto_636'/>"></a>
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='z_0788'/></div>
					</div>
					<div class="inputCont">
						<input class="visitorDepAtr" type="text" id="orgDepartmentAttribute" name="orgDepartmentAttribute"/>
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='z_0788'/>"></a>
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='z_0789'/></div>
					</div>
					<div class="inputCont">
						<input class="visitorDepAtr" type="text" id="orgDepartmentType" name="orgDepartmentType"/>
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='z_0789'/>"></a>
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='z_0785'/></div>
					</div>
					<div class="inputCont">
						<input class="visitorDepAtr" type="text" id="orgDepartmentCertCode" name="orgDepartmentCertCode"/>
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='z_0785'/>"></a>
					</div>
				</div>
			</div>
		</body>
		
		<script type="text/javascript" language="javascript">

			$(function () {
				$("[data-toggle='tooltip']").tooltip();
				orgInitTree();
			});
			function orgReloadworkitem() {
				var oSelectNode = $("#orgComTree").jstree("get_selected");
				$("#itemgrid").jqGrid("clearGridData");
				$("#itemgrid").jqGrid('appendPostData', { "Filter_DepID": $(oSelectNode).data("id") });
				$("#itemgrid").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
			}

			function orgInitTree() {
				$("#orgDepModify").dialog(
						{
							closeText: "" + getLanguage("0000_close") + "",
							autoOpen: false,
							width: 500,
							modal: true,
							appendTo: "form",
							//show: 'fade',
							////hide: 'fade',
							buttons: [
								{
									text: "" + getLanguage("0000_ok") + "",
									"class": "btn btn-primary btn-minier",
									click: function () {

										if (!$(".DepModify_needcheck").valid()) {
											return;
										}
										var Title = $("#orgDepModify").dialog("option","title");
										if (Title == g_add) {
											var selectedNode = ($("#orgComTree").jstree("get_selected"));
											PostRequest(
												"/mainFrame/Organize/addOrEditDepartment",
												function (data) {
													if (data["result"] == "Failed") {
														OpenMsgDlg(data["param"]);
														return;
													}
													var selectedNode = ($("#orgComTree").jstree("get_selected"));
													var js = {
														data:data["code"]+ ":"+ $("#orgDepartmentName").val()
													};
													var NewNode = $("#orgComTree").jstree("create_node",selectedNode,"last",js,null,true);
													$(NewNode).attr("id", data["id"]);
													$(NewNode).data("id",data["id"]);
													$("#orgComTree").jstree("open_node",selectedNode);
													$("#orgDepModify").dialog("close");
												},
												{
													"parentid": $(selectedNode).data("id"),
													"name": $("#orgDepartmentName").val(),
													"code": $("#orgDepartmentCode").val(),
													"DepartmentAttribute":$("#orgDepartmentAttribute").val(),
													"DepartmentType":$("#orgDepartmentType").val(),
													"DepartmentCertCode":$("#orgDepartmentCertCode").val(),
													"fromVisitor": 'isCompany'
												});
										} else if (Title == g_edit) {
											var selectedNode = ($("#orgComTree").jstree("get_selected"));
											PostRequest(
												"/mainFrame/Organize/addOrEditDepartment",
												function (data) {

													if (data["result"] == "Failed") {
														OpenMsgDlg(data["param"]);
														return;
													}
													var selectedNode = ($("#orgComTree").jstree("get_selected"));
													var jsondata = $("#orgComTree").jstree(
															"rename_node",
															selectedNode,
															data["code"]
															+ ":"
															+ $("#orgDepartmentName").val());

													$("#orgDepModify").dialog("close");
												},
												{
													"id": $(selectedNode).data("id"),
													"name": $("#orgDepartmentName").val(),
													"code": $("#orgDepartmentCode").val(),
													"DepartmentAttribute":$("#orgDepartmentAttribute").val(),
													"DepartmentType":$("#orgDepartmentType").val(),
													"DepartmentCertCode":$("#orgDepartmentCertCode").val(),
													"fromVisitor": 'isCompany'
												});
										}
									}
								},
								{
									text: "" + getLanguage("0000_cancle") + "",
									"class": "btn btn-default btn-minier",
									click: function () {
										$(this).dialog("close");


									}
								}
							]
							,
							close: function () {
								$(this).dialog("close");
							}
						});
				var menuitems = {};

				if (hasRight("2000AddCompanyORGMgr")) {
					menuitems["create"] = {
						"separator_before": false,
						"separator_after": true,
						"label": "" + getLanguage("auto_1552") + "",
						"icon": "../commonResource/js/jstree/jstreeicon/page_white_add.png",
						"action": function (obj) {
							$("#orgDepModify").dialog("option", "title", g_add);
							$("#orgDepartmentCode").val("");
							$("#orgDepartmentName").val("");
							$(".visitorDepAtr").val("");
							$("#orgDepModify").dialog("open");
						}
					};
				} else {
					menuitems["create"] = null;
				}
				if (hasRight("2000EditCompanyORGMgr")) {
					menuitems["rename"] = {
						"separator_before": false,
						"separator_after": true,
						"label": "" + getLanguage("3000_45") + "",
						"icon": "images/jstreeicon/page_white_edit.png",
						"action": function (obj) {
							var selectedNode = ($("#orgComTree").jstree("get_selected"));
							$("#orgDepModify").dialog("option", "title", g_edit);
							//后台选择
							PostRequest("/mainFrame/Organize/getDepartmentInfo",
								function (data) {
									//获取节点信息
									$("#orgDepartmentCode").val(data.code);
									$("#orgDepartmentName").val(data.name);
									$("#orgDepartmentAttribute").val(data.c_attr);
									$("#orgDepartmentType").val(data.c_type);
									$("#orgDepartmentCertCode").val(data.c_cert);
									$("#orgDepModify").dialog("open");
								}, {"id": $(selectedNode).data("id")});	
						}
					};
				} else {
					menuitems["rename"] = null;
				}
				if (hasRight("2000DelCompanyORGMgr")) {
					menuitems["remove"] = {
						"separator_before": false,
						"separator_after": true,
						"label": "" + getLanguage("0000_title_del") + "",
						"icon": "images/jstreeicon/cut.png",
						"action": function (obj) {
							var selectedNode = ($("#orgComTree")
								.jstree("get_selected"));
							PostRequest("/mainFrame/Organize/delDepartment",
								function (data) {
									if (data["result"] == "success") {
										var selectedNode = ($("#orgComTree")
											.jstree("get_selected"));
										var jsondata = $("#orgComTree").jstree(
											"delete_node", selectedNode);
									} else {
										OpenMsgDlg(data["param"]);
									}
								}, {
								"id": selectedNode.data("id")


							});
						}
					};
				} else {
					menuitems["remove"] = null;
				}
				menuitems["ccp"] = null;
				menuitems["reflashtree"] = {
					"separator_before": false,
					"separator_after": true,
					"label": "" + getLanguage("3000_47") + "",
					"icon": "images/jstreeicon/door.png",
					"action": function (obj) {
						reflashtree();
					}
				};
				$("#orgComTree").jstree(
						{
							// the `plugins` array allows you to configure the active plugins on this instance
							// it makes sense to configure a plugin only if overriding the defaults
							"json_data": {
								"ajax": {
									"type": "post",
									"url": "/mainFrame/Organize/queryDepartment",
									"dataType": "json",
									"data": {
										"filter": "all",
										"needcode": true,
										"fromVisitor": "isCompany"
										, "token": sGet("token")
									}
								}
							},
							"contextmenu": {
								select_node: true,
								items: menuitems
							},
							"themes": {
								"theme": "apple"
							},
							"plugins": ["themes", "json_data", "ui",
								"contextmenu"]
						}).bind("move_node.jstree", function (e, data) {

							data["needCancleBack"] = "1";

							OpenConfirmDlg("" + getLanguage("auto_1553") + "?", function (data) {

								if (typeof (data) == "string" && data == g_cancle) {
									reflashtree();
									return;
								}

								data.rslt.o.each(function (i) {

									SendRequest("/mainFrame/Organize/moveDepartment", function (ret) {

										if (ret["result"] != "success") {


											$.jstree.rollback(data.rlbk);
											OpenMsgDlg(ret["param"]);
										}
									}, {
										"id": $(this).attr("id"),

										"ref": data.rslt.cr === -1 ? 1 : data.rslt.np.attr("id"),

										"position": data.rslt.cp + i

									});
								});

							}, data);
						})
					.bind("select_node.jstree", function () {
						orgReloadworkitem();
					}).bind("load_node.jstree", function (e, data) {
						data.inst.open_all(-1);
					});
			}
			function reflashtree() {
				$("#orgComTree").jstree("refresh", -1);
			}
		</script>
		</html>