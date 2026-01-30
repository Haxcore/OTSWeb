<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
#editQuestionnaireDlg_type-error{
	position: absolute;
    width: 200px;
    display: block;
    z-index: 2;
    bottom: -16px;
}
</style>
</head>
<body>
	<form>
		<div class="container-fluid  form-horizontal " style="margin-top: 5px">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_01" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_02" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_type"
								class="col-md-12 needtime filter_cell" />
						</div>
					</div>
				</div>
				 


				<div class="col-md-6">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button' class="btn btn-primary btn-sm" id="create">
				<spring:message code="4000_11" />
			</button>

			<button  type='button' class="btn btn-primary btn-sm" id="createQsnFromTemplate">
				<spring:message code='x_0412'/>
			</button>

		</div>

		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editQuestionnaireDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>

					<td><spring:message code="4000_01" /></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_name" name="editQuestionnaireDlg_name"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  required editQuestionnaireDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
					
						<input type='hidden' id="editQuestionnaireDlg_id" class="editQuestionnaireDlg_cell" />
					</td>
				</tr><tr>

					<td><spring:message code="auto_2192"/></td>
					<td class="form-group"> 
					
					<select id="editQuestionnaireDlg_isAnonymous" style="width:140px">
<option value="0"><spring:message code="auto_677"/></option>
<option value="1"><spring:message code="auto_676"/></option>
</select>
					</td>
				</tr>
					<tr>

					<td><spring:message code="4000_44"/></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_remark" name="editQuestionnaireDlg_remark"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  "
						  /></td>
				</tr>
				<tr>
					<td><spring:message code="4000_02" /></td>
					<td class="form-group">
						<div class=" input-group" id="editQuestionnaireDlg_typeDom">
							<input
								class="form-control required editQuestionnaireDlg_cell required editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_type" name="editQuestionnaireDlg_type"
								type="text" readonly="readonly"
								placeholder='<spring:message code="0000_required" />' /> 
							<input type='hidden' id="editQuestionnaireDlg_typeid" /> 
							<span class="input-group-addon" id="editQuestionnaireDlg_typebtn"> 
								<i class="fa fa-binoculars bigger-110"></i>
							</span>
						</div>
					</td>
				</tr>
				 
			</table>
		</div>
		
	
		 
		 
<%@ include file="../../commonResource/jsp/head.jsp"%>
	</form>
	<script type="text/javascript">
		function openQuestionnarie(target) {
			  var row=$("#grid-table").jqGrid("getRowData",$(target).attr("rowid"));
			   if (typeof (GetRequest()["from"]) != 'undefined'
					  && GetRequest()["from"] == "ApplyTrainPlanActive") {//来自于培训计划实施申请打开的课程对话框,此时用对话框的形式打开网页
				   openCourseQuestionnaireMgrDlg("/mainFrame/trainWeb/questionnaire.jsp?id="
							+ $(target).attr("rowid") +"&public="+sessionStorage.getItem("cPubState")+ "&type=forCourseNaire&ownerid="+GetRequest()["id"]+"&from="+ GetRequest()["from"] );
			   }else{
		       	parent.AddItem("trainWeb/questionnaire.jsp?id="
					+ $(target).attr("rowid") +"&public="+sessionStorage.getItem("cPubState")+ "&type=forCourseNaire&ownerid="+GetRequest()["id"],   getTopTitle()+"/"+row.name ,false); 
			   }	
		}
		
		function openQuestionnarieViewFunc(target)
		{
	 
			openQuestionnarieView({"id": $(target).attr("rowid")  });
		}
		
		function	publishOrStop(target)
		{
		 
			PostRequest(
					"/mainFrame/trainWeb/publishOrSteopQuestionnaire",
					function(data) {

						if (data["result"] == "success") {
							reloadjqgrid();
							 
						} else {
							OpenMsgDlg(data["param"]);
						}
					}, {"id": $(target).attr("rowid")  });
		}
		
		
		
		$(function() {
			 
			 
			  
			 
			 // 事件委托绑定
			$("#editQuestionnaireDlg_typeDom").click(function(e) {
				var nodeId = e.target.id || '';
				if(nodeId && nodeId === "editQuestionnaireDlg_type-error"){
					return false;
				}
				//错误提示不触发
					OpenselectCommonTree(function(data) {
						$("#editQuestionnaireDlg_typeid").val(data["id"]);
						$("#editQuestionnaireDlg_type").val(data["name"]);
					}, {
						"url" : "/mainFrame/trainWeb/queryTypeTree",
						"rootid" : 4
					});
			});

			$("#create").click(function() {
				
				if(!!parseInt(sessionStorage.getItem("cPubState"))){
					
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				};
				
				$(".editQuestionnaireDlg_cell").val("");
				$("#editQuestionnaireDlg_isAnonymous").val("0");
				$("#editQuestionnaireDlg").dialog("option", "title", g_add);
				$("#editQuestionnaireDlg").dialog("open");
			});

			$("#createQsnFromTemplate").click(function() {
				
				if(!!parseInt(sessionStorage.getItem("cPubState"))){	
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				};
				openSelecteQuestionnaire(function(ret){
			 
					if(ret.length == 0)
					{
						return;
					}
						 
					var param = {
							"id" :  ret ["id"]
					};
					PostRequest("/mainFrame/trainWeb/queryQuestionnaire_basicinfo",
						function(data) {

							$(".editQuestionnaireDlg_cell").val("");

							$("#editQuestionnaireDlg_isAnonymous").val("0");

							$("#editQuestionnaireDlg_id").val(ret["id"]);
							
							$("#editQuestionnaireDlg_name").val(data["name"]); ;
							
							$("#editQuestionnaireDlg_type").val(data["type"]);
							
							$("#editQuestionnaireDlg_typeid").val(data["typeid"]);
							
							$("#editQuestionnaireDlg_remark").val(data["remark"]);
							
							$("#editQuestionnaireDlg_isAnonymous").val(data["isAnonymous"]);
																	
							$("#editQuestionnaireDlg").dialog("option","title", g_copy);
								
							resetValidator();
							$("#editQuestionnaireDlg").dialog("open");
						}
					,param);
				},{"isMult":"0"});

			});

			$("#query").click(function() {
				reloadjqgrid();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				
				$("#filter_state").val("-1");
			});
			
			
			
			$("#editQuestionnaireDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 600,
								modal : true,
								minHeight: 320,
								maxHeight: 500,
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

												if (!$(".editQuestionnaireDlg_needchck").valid()) {
													console.log("editQuestionnaireDlg_needchck");
													return;
												}
												var formData = new FormData();
												formData.append("token", sGet("token"));	
												formData.append("isAnonymous", $("#editQuestionnaireDlg_isAnonymous").val());
												
												formData.append("name", $("#editQuestionnaireDlg_name").val());
												formData.append("remark", $("#editQuestionnaireDlg_remark").val());
												formData.append("typeid", $("#editQuestionnaireDlg_typeid").val());
												formData.append("starttime", $("#editQuestionnaireDlg_starttime").val());
												formData.append("endtime", $("#editQuestionnaireDlg_endtime").val());
												formData.append("type",GetRequest()["type"]);
												formData.append("ownerid", GetRequest()["id"]);

												var url="/mainFrame/trainWeb/addQuestionnaire";

												var dlg_title=$("#editQuestionnaireDlg").dialog("option","title");

												if (dlg_title == g_edit) {
													formData.append("id", $("#grid-table").jqGrid('getGridParam','selrow'));
												}else if(dlg_title == g_copy){
									
													formData.append("id",$("#editQuestionnaireDlg_id").val());
													url="/mainFrame/trainWeb/copyQuestionnaire";
												}

												var postParm={
													src:url,
													data : formData,
													callback:function(data) {
														if (data["result"] == "success") {
															reloadjqgrid();
															$("#editQuestionnaireDlg").dialog("close");
														} else {
															OpenMsgDlg(data["param"]);
														}
													 
													},
													processData: false,                // jQuery不要去处理发送的数据
													contentType: false,  
										
												};
												PostRequestPlugin(postParm);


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
			$("#grid-table")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/selectQuestionnaireForCourse',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getClientWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id',
											'name', 'type',  'IsAnonymous',
											'creater', 'creatertime',  'remark',
											'oper' ]),
									"idcolumn" : "id"
								},
								 shrinkToFit: false,
								colNames : [ 'ID',
										'<spring:message code="4000_01"/>',
										'<spring:message code="4000_02"/>',
									 ''+getLanguage('auto_2192')+'',
										'<spring:message code="4000_04"/>',
										'<spring:message code="4000_05"/>',
								 
										''+getLanguage('4000_44')+'',
										'<spring:message code="4000_07"/>' ],
								colModel : [
										{
											name : 'id',
											width : 60,
											hidden : true,
											editable : true
										},
										{
											name : 'name',
											width : 400
										},
										{
											name : 'type',
											width : 200
										},
										{
											name : 'IsAnonymous',
											width : 80
										}, 
										{
											name : 'creater',
											width : 100
										},
										{
											name : 'creatertime',
											width : 100
										},
										 {
											name : 'remark',
											width : 300
										},
										{
											name : 'oper',
											width : 250,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												var Fun = "onclick=openQuestionnarie(this)";
												var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
												var publishOrStop = "onclick=publishOrStop(this)";
												//  return '<button ' + Fun + " rowid= '" + options.rowId + '  class="btn btn-primary btn-sm"  >'+getLanguage('auto_2086')+'</button>';
												return		'<div class="btn-group" >' + "<button    type='button' class='btn btn-primary btn-sm'  " + Fun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2086")+"</button>"
												+"<button  type='button'  class='btn btn-primary btn-sm'  " + ViewFun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"
												
												 
												
												+"</div>"
												;
											}
										}, ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								   sortname: "creatertime",
					                sortorder: "desc",
					                
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#grid-table")
					.jqGrid(
							
							'navGrid',
							"#grid-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									};
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selrow');
									if (selectid.length == 0) {
										return;
									}
									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);
									$("#editQuestionnaireDlg_code").val(
											rowData["code"]);
									$("#editQuestionnaireDlg_name").val(
											rowData["name"]);
									$("#editQuestionnaireDlg_userName").val(
											rowData["userName"]);
									$("#editQuestionnaireDlg_password").val(
											"********");
									$("#editQuestionnaireDlg_department").val(
											rowData["dep"]);
									$("#editQuestionnaireDlg_departmentid")
											.val(rowData["depid"]);
									$("#editQuestionnaireDlg").dialog("option",
											"title", g_edit);
									$("#editQuestionnaireDlg").dialog("open");
								},
								addfunc : function() {
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									};
									$(".editQuestionnaireDlg_cell").val("");
									$("#editQuestionnaireDlg").dialog("option",
											"title", g_add);
									$("#editQuestionnaireDlg").dialog("open");
								},
								del : hasRight("2001_OTSmgr_74")  ,
								delfunc : function() {
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									};
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									formatJqGridPage($jqgried);
									var param = {
										"ids" : JSON.stringify(selectid)
									};
									PostRequest(
											"/mainFrame/trainWeb/deleteQuestionnaire",
											function(data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												reloadjqgrid();
											}, param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
		 

			reloadjqgrid();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
			if(!IsNull( parent.resizeQuestionnaire))
				{
				parent.resizeQuestionnaire();
				}
		});
		function reloadjqgrid() {
			var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val(),
					"state":$("#filter_state").val(),
					"ownerid":GetRequest()["id"]
				};
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
		}
	</script>
</body>
</html>
