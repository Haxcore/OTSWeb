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
			<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div>
			<div class="container-fluid  form-horizontal "
				style="padding-top : 10px">
				<div class="row-fluid form-group"">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_964"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_title"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2349"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_content"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2350"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_standard"
									class="col-md-12   filter_cell" />
							</div>
						</div>
					</div><div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right">  <spring:message code="auto_2351"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_condition"
									class="col-md-12   filter_cell" />
							</div>
						</div>
					</div>
					</div>
					<div class="row-fluid form-group"">
					<div class="col-md-12">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  id="query"><spring:message code="0000_query" /></button>
							<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear" /></button>
						</div>
					</div>
				</div>
			</div>
			<table id="grid-table"></table>
			<div id="grid-pager"></div>
		</div>
		<div id="editRemoteDlg" style="display: none" class="form-group">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
								<tr>
					<td style="width:100px"><spring:message code="auto_964"/></td>
					<td class="form-group">
					<textarea style="width: 100%" name="editRemoteDlg_title" 
						id="editRemoteDlg_title"   class=" editRemoteDlg_cell "></textarea>

					</td>
				</tr>
				
				<tr>
					<td style="width:100px"><spring:message code="auto_2349"/></td>
					<td class="form-group">
					<textarea style="width: 100%" name="editRemoteDlg_content" 
						id="editRemoteDlg_content"   class=" editRemoteDlg_cell "></textarea>

					</td>
				</tr>
				<tr>
					<td><spring:message code="auto_2350"/></td>
					<td class="form-group" colspan="3"><textarea style="width: 100%"  
							id="editRemoteDlg_standard" name="editRemoteDlg_standard"  class=" editRemoteDlg_cell "></textarea></td>
				</tr>
				<tr>
					<td><spring:message code="auto_2351"/></td>
					<td colspan="3" class="form-group"><textarea style="width: 100%" 
							id="editRemoteDlg_condition" name="editRemoteDlg_condition"  class="  editRemoteDlg_cell "></textarea></textarea>
					</td>
				</tr>
				
				<tr>
					<td><spring:message code="4000_44"/></td>
					<td colspan="3"><textarea style="width: 100%" name="editRemoteDlg_remark" 
							id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea>
					</td>
				</tr>
				
			</table>
		</div>
	</form>
	<script type="text/javascript">
		$(function() {			  
			$("#query").click(function() {
				var param = {
						"title":$("#filter_title").val(),
					"standard" : $("#filter_standard").val(),
					"content" : $("#filter_content").val(),
					"condition" : $("#filter_condition").val()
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
												 
												if($(".editRemoteDlg_needcheck").length > 0 && !$(".editRemoteDlg_needcheck").valid()){
													return;
												}
												 
												var param = {};
												param["title"] = $("#editRemoteDlg_title").val();
												param["content"] = $("#editRemoteDlg_content").val();
												param["standard"] = $("#editRemoteDlg_standard").val();
												param["condition"] = $("#editRemoteDlg_condition").val();
										 		param["remark"] = $("#editRemoteDlg_remark").val();
												if ($("#editRemoteDlg").dialog("option", "title") == g_edit) {

													param["id"] = $("#grid-table").jqGrid('getGridParam','selrow');
												}
												let trainTitle = param.title.trim()
												if(!trainTitle){
													OpenMsgDlg(getLanguage('x_0502'));
													return;
												}
												PostRequest(
														"/mainFrame/trainWeb/plan/addOrEdotTrainGoal",
														function(data) {
                                                            if (data.result == 'success') {
                                                                reloadjqgrid();
															    $("#editRemoteDlg").dialog("close");
                                                            } else if (data.result == 'Failed') {
                                                                OpenMsgDlg(data.param);
                                                            }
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
								]
								,
								close : function() {
								}
							});
			$("#grid-table").jqGrid(
					{
						url : '/mainFrame/trainWeb/plan/queryTrainGoal',
						datatype : 'local',
						mtype : 'post',
						height : 250,
						width : getContentWidth() - 30,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'title','content',
								'standard' ,'condition', 'remark', 'creater' ,'createtime'  ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID',''+getLanguage('auto_964')+'', ''+getLanguage('auto_2349')+'', ''+getLanguage('auto_2350')+'', ''+getLanguage('auto_2351')+'', ''+getLanguage('4000_44')+'' ,''+getLanguage('4000_04')+'',''+getLanguage('auto_2352')+''],
						colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,  
							editable : true
						},  {
							name : 'title' ,
							classes: "tomit"
						}, {
							name : 'content',
							classes: "tomit"
						}, {
							name : 'standard',
							classes: "tomit"
						}, {
							name : 'condition' ,
							classes: "tomit"
						} , {
							name : 'remark' ,
							classes: "tomit"
						} , {
							name : 'creater' 
						} , {
							name : 'createtime' 
						} ],
						toolbar : [ false, "top" ],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						pager : $("#grid-pager"),
					 
						sortname:"createtime",
						sortorder:'desc',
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
						edit :  hasRight("_Train_Goal_EDIT")    ,
						editicon : 'ace-icon fa fa-pencil blue',
						add :hasRight("_Train_Goal_ADD")     ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selrow');
							if (selectid  == null) {
								return;
							}
							var rowData = $jqgried.jqGrid('getRowData',
									selectid);
							$("#editRemoteDlg_standard").val(rowData["standard"]);
							$("#editRemoteDlg_condition").val(rowData["condition"]);
							$("#editRemoteDlg_content").val(rowData["content"]);
							$("#editRemoteDlg_title").val(rowData["title"]);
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
						del :hasRight("_Train_Goal_DEL")     ,
						delfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
								 'selrow' );
							if (selectid  == null) {
								return;
							}
						 
							 
							var param = {
								"id" : selectid
							};

							OpenConfirmDlg(""+getLanguage("auto_2289")+"?", function(data) {
								
								PostRequest("/mainFrame/trainWeb/plan/delTrainGoal",  function(
										data) {
									if(data["result"] == "success")
										{ 
									reloadjqgrid();
										}
									else
										{
										OpenMsgDlg(data["param"]);
										}
								}, param);
								
							}, param);
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					}
			);
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table",70);
		 
			reloadjqgrid();
		});
		function reloadjqgrid() {
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json',
				'page':1
			}).trigger('reloadGrid');
		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth( getContentWidth() - 30);
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table",70);
			$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%")
			
		}
	</script>
</body>
</html>
