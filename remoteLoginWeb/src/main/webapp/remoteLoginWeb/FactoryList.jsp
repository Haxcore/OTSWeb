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
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px">
				<div class="row-fluid">
					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_name" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_code" />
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
		</div>
	</form>
	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>


	<div id="editRemoteDlg" style="display: none">
		<table
			style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
			cellspacing="10">
			<tr>
				<td><spring:message code="2000_code" /></td>
				<td><input type="text" id="editRemoteDlg_code"
					class="editRemoteDlg_cell" /></td>
				<td><spring:message code="2000_name" /></td>
				<td><input type="text" id="editRemoteDlg_name"
					class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_url" /></td>
				<td colspan="3"><input style="width: 100%" type="text"
					id="editRemoteDlg_url" class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_remark" /></td>
				<td colspan="3"><textarea style="width: 100%"
						id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea></td>
			</tr>
		</table>
	</div>
	<script type="text/javascript">
		$(function() {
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
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			$("#editRemoteDlg_department").click(function() {
				OpenSelecteDep(function(data) {
					$("#editRemoteDlg_departmentid").val(data["ID"]);
					$("#editRemoteDlg_department").val(data["Name"]);
				});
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
										text: getLanguage("0000_ok"),
										"click" : function() {
											var param = {};
											param["code"] = $("#editRemoteDlg_code")
													.val();
											param["name"] = $("#editRemoteDlg_name")
													.val();
											param["url"] = $("#editRemoteDlg_url")
													.val();
											param["type"] = "1";
											param["remark"] = $(
													"#editRemoteDlg_remark").val();
											if ($("#editRemoteDlg").dialog(
													"option", "title") == g_edit) {
												param["id"] = $("#grid-table")
														.jqGrid('getGridParam',
																'selarrrow')[0];
											}
											PostRequest(
													"/mainFrame/Remote/addOrEditNode",
													function(data) {
														reloadjqgrid();
														$("#editRemoteDlg").dialog(
																"close");
													}, param);
										}
									},
									{
										text: getLanguage("0000_cancle"),
										"click": function() {
											$(this).dialog("close");
										}
									}
								],
								close : function() {
								}
							});
			$("#grid-table")
					.cacheGrid(
							{
								url : '/mainFrame/Remote/queryRemoteNode?type=2&&aType=forRemote',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id',
											'name', 'code', 'url', 'remark',
											'oper' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_43')+'', ''+getLanguage('auto_960')+'', ''+getLanguage('4000_44')+'',
										''+getLanguage('4000_41')+'' ],
								colModel : [
										{
											name : 'id',
											width : 60,
											hidden : true,
											sorttype : "int",
											editable : true
										},
										{
											name : 'name',
											width : 100,
											classes: "tomit",
										},
										{
											name : 'code',
											width : 100
										},
										{
											name : 'url',
											width : 100,
											hidden:true
										},
										{
											name : 'remark',
											classes: "tomit",
											width : 100,
										},
										{
											name : 'oper',
											width : 100,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												var disabled="";
												/* if(!cellvalue){
													disabled= 'disabled="disabled"'
												} */
												var Fun = "onclick=Jump(this)";
												return "<button  type='button' class='btn btn-xs btn-primary ' " + Fun + " url= '" + rowObject[3] + "' rowid='"+rowObject[0]+"' "+disabled+"' ><spring:message code="4000_41"/></button>";
											}
										} ],
								toolbar : [ true, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],			
								pager : $("#grid-pager"),
								multiselect : false,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							}, "factory_list_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			reloadjqgrid();
		});
		function Jump(target) {
			//查看是否处于空闲状态
			PostRequest("/mainFrame/Remote/checkActivityState",
					function(data) {
							if (data["result"] == "success") { 

								window.open($(target).attr("url"));
							} else {
								
								OpenMsgDlg(data["param"]);
							}
							
					}, {id:$(target).attr("rowid")});
			
		}
		function reloadjqgrid() {
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
