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
							<button class="btn btn-default " type='button'  id="clear"><spring:message code="0000_clear"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>

	</div>
	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
		<div id="editRemoteDlg" style="display: none" class="form-group">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>
					<td><spring:message code="2000_code" /></td>
					<td><input type="text" id="editRemoteDlg_code" name="editRemoteDlg_code"
						class="editRemoteDlg_cell    " placeholder="<spring:message code='auto_1546'/>" /></td>
					<td><spring:message code="2000_name" /></td>
					<td><input type="text" id="editRemoteDlg_name"  name="editRemoteDlg_name"
						class="editRemoteDlg_cell editRemoteDlg_needcheck required"   placeholder="<spring:message code='0000_required'/>"/></td>
				</tr>
				<tr>
					<td><spring:message code="2000_url" /></td>
					<td colspan="3"><input style="width: 100%" type="text"
						id="editRemoteDlg_url" name="editRemoteDlg_url" class="editRemoteDlg_cell editRemoteDlg_needcheck required"   placeholder="<spring:message code='0000_required'/>"/></td>
				</tr>
				<tr>
					<td><spring:message code="2000_remark" /></td>
					<td colspan="3"><textarea style="width: 100%" 	name="editRemoteDlg_remark"
							id="editRemoteDlg_remark" class="editRemoteDlg_cell "></textarea>
					</td>
				</tr>
			</table>
		</div>
		
		<script type="text/javascript">
			$(function() {
				  
				  
				  $.validator.addMethod(
				            "checkurl",
				            function (value, element) {
				            	 
				           
				return  isURL(value);
				            },
				            ""+getLanguage("auto_1629")+""
				    );
				  
				  
				  $('#editRemoteDlg_url').rules("add",{
					  checkurl:true
				  });
				  
				  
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
												text : ""+getLanguage("0000_ok")+"",
												"class" : "btn btn-primary btn-minier",
												click : function() {
													if(!$(".editRemoteDlg_needcheck").valid()){
														return;
													}
												 
													var param = {};
													param["code"] = $(
															"#editRemoteDlg_code")
															.val();
													param["name"] = $(
															"#editRemoteDlg_name")
															.val();
													param["url"] = $(
															"#editRemoteDlg_url")
															.val();
													param["type"] = "2";
													param["remark"] = $(
															"#editRemoteDlg_remark")
															.val();
													if ($("#editRemoteDlg")
															.dialog("option",
																	"title") == g_edit) {
														param["id"] = $("#grid-table").jqGrid(
																		'getGridParam',
																		'selarrrow')[0];
													}
													PostRequest(
															"/mainFrame/Remote/addOrEditNode",
															function(data) {
																
																if (data["result"] == "success") { 
																	
																	reloadjqgrid();
									    						} else {
									    							OpenMsgDlg(data["param"]);
									    							return;
									    						}
																
																$("#editRemoteDlg").dialog("close");
															}, param);
												}
											},
											{
												text : ""+getLanguage("0000_cancle")+"",
												"class" : "btn btn-default btn-minier",
												click : function() {
													$(this).dialog("close");
												}
											}
									],
									close : function() {
									}
								});
				$("#grid-table").cacheGrid(
						{
							url : '/mainFrame/Remote/queryRemoteNode?type=2',
							datatype : 'local',
							mtype : 'post',
							height : 250,
							width : getContentWidth() - 30,
							postData : {
								"querycolumn" : JSON.stringify([ 'id', 'name',
										'code', 'url', 'remark' ]),
								"idcolumn" : "id"
							},
							colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_43')+'', ''+getLanguage('auto_960')+'', ''+getLanguage('4000_44')+'' ],
							colModel : [
							{
								name : 'id',
								width : 60,
								hidden : true,
								sorttype : "int",
								editable : true
							}, {
								name : 'name',
								width : 100,
								classes: "tomit",
							}, {
								name : 'code',
								width : 100
							}, {
								name : 'url',
								width : 100,
								classes: "tomit",
							}, {
								name : 'remark',
								width : 100,
								classes: "tomit",
							} ],
							toolbar : [ true, "top" ],
							viewrecords : true,
							 
							sortname:"code",
							sortorder:'asc',
							rowNum : 30,
							rowList : [ 30, 50, 100 ],			
							pager : $("#grid-pager"),
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						}, "factory_manger_cache");
				$("#grid-table").jqGrid(
						'navGrid',
						"#grid-pager",
						{ //navbar options
							edit :  hasRight("Remote_200027")    ,
							editicon : 'ace-icon fa fa-pencil blue',
							add : hasRight("Remote_200026")       ,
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
								$("#editRemoteDlg_url").val(rowData["url"]);
								$("#editRemoteDlg_remark").val(
										rowData["remark"]);
								$("#editRemoteDlg").dialog("option", "title",
										g_edit);
								$("#editRemoteDlg").dialog("open");
							},
							addfunc : function() {
								$(".editRemoteDlg_cell").val("");
								$("#editRemoteDlg").dialog("option", "title",
										g_add);
								$("#editRemoteDlg").dialog("open");
							},
							del :hasRight("Remote_200028")         ,
							delfunc : function() {
								var $jqgried = $("#grid-table");
								var selectid = $jqgried.jqGrid('getGridParam',
										'selarrrow');
								if (selectid.length == 0) {
									return;
								}
								formatJqGridPage($jqgried);
								var names=[];
								for(i=0;i<selectid.length;i++){
									var rowName=$("#grid-table").jqGrid('getRowData',selectid[i]).name;

									names.push(rowName);
								}
								var colNames= $jqgried.jqGrid('getGridParam','colModel');
								var param = {
									"ids" : JSON.stringify(selectid)
								};
								OpenConfirmDlg(""+getLanguage("auto_1630")+""+JSON.stringify(names)+""+getLanguage("auto_1631")+"?", function(data) {
									
									PostRequest("/mainFrame/Remote/delNode",
											function(data) {
												reloadjqgrid();
											}, param);
									
								}, param);

							},
							delicon : 'ace-icon fa fa-trash-o red',
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						}
				);
				setJqgridWidthAutoAttr("grid-table", "grid-pager");
				resizeGirdHeight("grid-table");
				reloadjqgrid();
			});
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
	</form>
</body>
</html>
