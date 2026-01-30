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
	<form>
	<%@ include file="../commonResource/jsp/head.jsp"%>
		<div class="container-fluid  form-horizontal " style="margin-top: 5px">
			<div class="row-fluid form-group">
				<div class="col-md-4">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2000_name" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-4">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2000_code" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_code"
								class="col-md-12 needtime filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-4">
					<div class="btn-group pull-right">
						<button class="btn btn-primary "  type='button' id="query"><spring:message code="0000_query"/></button>
						<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear"/></button>
					</div>
				</div>
			</div>
		</div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editRemoteDlg" style="display:none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>
					<td><spring:message code="2000_code" /></td>
					<td class="form-group"><input type="text"
						id="editRemoteDlg_code" name="editRemoteDlg_code"
						placeholder='<spring:message code="auto_1546"/>'
						class="editRemoteDlg_cell  " /></td>
					<td><spring:message code="2000_name" /></td>
					<td class="form-group"><input type="text"
						id="editRemoteDlg_name" name="editRemoteDlg_name"
						placeholder='<spring:message code="0000_required"/>'
						class="editRemoteDlg_cell editRemoteDlg_needcheck required" /></td>
				</tr>
				<tr>
					<td><spring:message code="2001_IP" /></td>
					<td colspan="3" class="form-group"><input style="width: 100%"
						type="text" id="editRemoteDlg_url"
						placeholder='<spring:message code="0000_required"/>'
						name="editRemoteDlg_url"
						class="editRemoteDlg_cell editRemoteDlg_needcheck required" /></td>
				</tr>
				<tr>
					<td><spring:message code="2000_remark" /></td>
					<td colspan="3"><textarea style="width: 100%"
							id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea>
					</td>
				</tr>
			</table>
		</div>
	</form>
	<script type="text/javascript">
		$(function() {
			$("#clear").click(function(){
				
				$(".filter_cell").val("");
			})
			$("#query").click(function() {
				var param = {
					"code" : $("#filter_code").val(),
					"name" : $("#filter_name").val()
				};
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
			});
			$("#editRemoteDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 800,
								modal : true,
								appendTo : "form",
								resizable : true,
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {
												if (!$(
														".editRemoteDlg_needcheck")
														.valid()) {
													return;
												}
												if(!isValidIP($("#editRemoteDlg_url").val())){
													
													OpenMsgDlg("ip"+getLanguage("auto_2750")+"");
													return;
												}
												var param = {};
												param["code"] = $(
														"#editRemoteDlg_code")
														.val();
												param["name"] = $(
														"#editRemoteDlg_name")
														.val();
												param["ip"] = $(
														"#editRemoteDlg_url")
														.val();
												param["remark"] = $(
														"#editRemoteDlg_remark")
														.val();
												if ($("#editRemoteDlg").dialog( "option", "title") == g_edit) {
													param["id"] = $(
															"#grid-table")
															.jqGrid(
																	'getGridParam',
																	'selarrrow')[0];
												}
												PostRequest(
														"/mainFrame/OtsWeb/addOrEditNode",
														function(data) {
															if (data["result"] == "success") { 
																reloadjqgrid();
																$("#editRemoteDlg").dialog("close");
								    						} else {
								    							OpenMsgDlg(data["param"]);
								    						}
														}, param);
											}
										},
										{
											text : "<spring:message code='0000_cancle'/>",
											"class" : "btn btn-default btn-minier",
											click : function() {
												$(this).dialog("close");
											}
										} ],
								close : function() {
								}
							});
			$("#grid-table").jqGrid(
					{
						url : '/mainFrame/OtsWeb/queryOtsNode',
						datatype : 'local',
						mtype : 'post',
						height : 250,
						width : getContentWidth() - 30,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name',
									'code', 'ip', 'remark' ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID',
								'<spring:message code="2000_name"/>',
								'<spring:message code="2000_code"/>',
								' <spring:message code="2001_IP"/>',
								' <spring:message code="2000_remark"/>' ],
						colModel : [ {
							name : 'id',
							width : 60,
							hidden : true,
							editable : true
						}, {
							name : 'name',
							width : 100
						}, {
							name : 'code',
							width : 100
						}, {
							name : 'ip',
							width : 100
						}, {
							name : 'remark',
							width : 100
						} ],
						toolbar : [ true, "top" ],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						pager : $("#grid-pager"),
						multiselect : true,
						sortname:"code",
						sortorder:'asc',
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});
			$("#grid-table").jqGrid(
					'navGrid',
					"#grid-pager",
					{ //navbar options
						edit :hasRight("2001_OTSmgr_7")   ,
						editicon : 'ace-icon fa fa-pencil blue',
						add : hasRight("2001_OTSmgr_6")     ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							var rowData = $jqgried.jqGrid('getRowData',
									selectid[0]);
							$("#editRemoteDlg_code").val(rowData["code"]);
							$("#editRemoteDlg_name").val(rowData["name"]);
							$("#editRemoteDlg_url").val(rowData["ip"]);
							$("#editRemoteDlg_remark").val(rowData["remark"]);
							$("#editRemoteDlg").dialog("option", "title",
									g_edit);
							$("#editRemoteDlg").dialog("open");
						},
						addfunc : function() {
							$(".editRemoteDlg_cell").val("");
							$("#editRemoteDlg")
									.dialog("option", "title", g_add);
							$("#editRemoteDlg").dialog("open");
						},
						del : hasRight("2001_OTSmgr_8")      ,
						delfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							var param = {
								"ids" : JSON.stringify(selectid)
							};
							PostRequest("/mainFrame/OtsWeb/delNode", function(
									data) {
								reloadjqgrid();
							}, param);
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			reloadjqgrid();
		});
		function reloadjqgrid() {
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function isValidIP(ip) { 
			var reg = /^(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])$/ 
			return reg.test(ip);
		} 
	</script>
</body>
</html>
