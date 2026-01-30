<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	html .ui-jqgrid .ui-jqgrid-bdiv{
		overflow-x: hidden;
	}
</style>
</head>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
<body>
	<form>
	
			<div id="EmployeeListDlg" style="display: none">
					<table id="EmployeeListDlg-table"></table>
					<div id="EmployeeListDlg-table-pager"></div>
			</div>
		 <div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
			 

 
	<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="0000_root"/>:
						</label>
						<div class="col-md-8">
							 <select id="filter_select" style="width:100%">
							 
							 <option value="0"><spring:message code="4000_08"/></option>
							 <option value="1"><spring:message code="auto_1763"/></option>
							 <option value="2"><spring:message code="2001_10"/></option>
							 
							 
							 
							 </select>
						</div>
					</div>
				</div>
				 
			<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>:
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
						
 



				

				<div class="col-md-6">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="meber_query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="meber_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button' class="btn btn-primary btn-sm" id="addMember">
				<spring:message code="4000_24" />
			</button>
		</div>

		<table id="MemberTable"></table>
		<div id="MemberTablenav"></div>
		 
		 
		
	
	</form>
	<script type="text/javascript">
		function openQuestionnarie(target) {

			
			parent.AddItem("trainWeb/questionnaire.jsp");
		}
		
		
		function deleteQuestionMemberForQuestionnarie(target)
		{
		//	if(!IsNull(GetRequest()["public"])&&!!parseInt(GetRequest()["public"])){
				
			//	OpenMsgDlg(""+getLanguage("auto_1807")+"");
			//	return;
		//	};
			var param = {
					 
					"ids"  : "["+ JSON.stringify( $( target).attr("rowid")) +"]",
					"ownerid" : g_questionnaireid
				};

			OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
				
				PostRequest(
						"/mainFrame/trainWeb/deleteQuestionMemberForQuestionnaire",
						function(data) {

							if (data["result"] == "success") {
								reloadmemberjqgrid();

							} else {
								OpenMsgDlg(data["param"]);
							}
						}, param);
				
			}, param);
				
				
				return;
		}
		
		function openQuestionnarieViewFunc(target)
		{
			
			$("#EmployeeListDlg-table").jqGrid('appendPostData', {
				"id" :   $(target).attr("memid"), 
				"ownerid" : g_questionnaireid
				
			});
			$("#EmployeeListDlg-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
			 
			
			$("#EmployeeListDlg").dialog("open");
			//return;
	 
		}
		function openQuestionnarieViewFuncEx(target)
		{	
			openQuestionnarieView({"id" : g_questionnaireid ,"answerid":  $(target).attr("answerid")});
		}
		$(function() {

			 $("#meber_query").click(function(){	reloadmemberjqgrid();});
			 $("#meber_clear").click(function(){
				$(".filter_cell").val(""); 
				$("#filter_select").val("0");
			 });
			 
			$.contextMenu({
						trigger : 'left',

						selector : '#addMember',
						build : function($trigger, e) {

							var itemsAry = {};
							itemsAry["_1"] = {
								name :"<spring:message code='4000_25'/>",
							 
							};
							itemsAry["_2"] = {
								name :"<spring:message code='4000_26'/>",
								icon : "sendemail"
							};
							 

							return {
								callback : function(key, options) {
									//if(!IsNull(GetRequest()["public"])&&!!parseInt(GetRequest()["public"])){
										
									//	OpenMsgDlg(""+getLanguage("auto_1807")+"");
									//	return;
									//};
									if (key == "_1") {

										OpenselecteEmployee(function(data){
											
											var param = {
													"datas" : JSON.stringify(data),
													"id" : g_questionnaireid
												};
												PostRequest(
														"/mainFrame/trainWeb/queryQuestionnaire_addEmployeeMember",
														function(data) {
															if (data["result"] == 'Failed') {
																 
															}
															else
																{ 
															reloadmemberjqgrid();
																}
														}, param);
										}); 
									}
									if (key == "_2") {

										OpenSelecteMulDep(function(data) {
											
											var param = {
													"datas" : JSON.stringify(data),
													"id" : g_questionnaireid
												};
												PostRequest(
														"/mainFrame/trainWeb/queryQuestionnaire_addDepartmentMember",
														function(data) {
															if (data["result"] == 'Failed') {
																 
															}
															else
																{ 
															reloadmemberjqgrid();
																}
														}, param);
										});
									}
									
								},
								items : itemsAry

							};
						}
					});

		  
			$("#EmployeeListDlg-table").jqGrid(
					{
						url : '/mainFrame/trainWeb/queryQuestionnaire_memberAnswer',
						datatype : 'local',
						mtype : 'post',
						height : window.top.getClientHeight() -530,
						width : getClientWidth() - 160,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name',
									'state', 'time','oper']),
							"idcolumn" : "id"
						},
						colNames : [ 'ID', ''+getLanguage('2001_16')+'', ''+getLanguage('4000_28')+'', ''+getLanguage('auto_1409')+'', ''+getLanguage('4000_07')+''],
						colModel : [ {
							name : 'id',
							width : 60,
							hidden : true,
							sorttype : "int",
							editable : true
						}, {
							name : 'name',
							width : 100
						}, {
							name : 'state',	hidden : true,
							width : 100
						}, {
							name : 'time',
							width : 100
						}, {
							name : 'oper',
							width : 100,
							title:false,
							formatter : function(cellvalue,options, rowObject) {
						 
			 
								var viewFunc = "onclick=openQuestionnarieViewFuncEx(this)";
								return  '<div class="btn-group" >' +
							 
								"<button  type='button'  class='btn btn-primary btn-sm'  " + viewFunc + " answerid= '"+ options.rowId + "'  >"+getLanguage("auto_1697")+"</button></div>"
									+"</div>"
								;
							}
						} 
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						sortname:"time",
						sortorder:'asc',
						pager : $("#EmployeeListDlg-table-pager"),
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});

	 
			$("#EmployeeListDlg-table").jqGrid(
					'navGrid',
					"#EmployeeListDlg-table-pager",
					{ //navbar options
						edit :false,
						editicon : 'ace-icon fa fa-pencil blue',
						add : false,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() { 
						},
						addfunc : function() { 
					
						},
						del : false,
						delfunc : function() { 
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			
			

			$("#EmployeeListDlg").dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : getClientWidth() -100,
						height: window.top.getClientHeight() - 300,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : getLanguage("auto_1697"),
						buttons : [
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
			
			

			 
			$("#MemberTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/queryQuestionnaire_member',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getClientWidth() - 40,
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 
											'type', 'name', 'createtime', 'state','oper','questionnaireid','canlookanswer' ]),
									"idcolumn" : "id"
								},
								colNames : ['id',
										'<spring:message code="4000_18"/>',
										'<spring:message code="4000_16"/>',
										'<spring:message code="4000_27"/>',
										'<spring:message code="4000_28"/>',
										'<spring:message code="4000_07"/>',
										 'questionnaireid',
										 
										 
										 'canlookanswer'],
								colModel : [
										{
											name : 'id',
											width : 60,
											editable : true,
											hidden:true
										},
										{
											name : 'type',
											width : 300
										},
										{
											name : 'name',
										},
										{
											name : 'createtime',
										},
										{
											name : 'state',
											width : 300
										},
										{
											name : 'oper',
											width : 300,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
										 
												var delFunc = "onclick=deleteQuestionMemberForQuestionnarie(this)";
												var viewFunc = "onclick=openQuestionnarieViewFunc(this)";
												return  '<div class="btn-group" >' +
												"<button  type='button'  class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>"+
												
												(rowObject[7] == "1" ?  
												("<button  type='button'  class='btn btn-primary btn-sm'  " + viewFunc + " memid= '"+ options.rowId + "' questionnaireid='" + rowObject[6] + "' >"+getLanguage("auto_1697")+"</button>"):"")
												
												+"</div>"
														
													+"</div>"
												;
											}
										},
										{
											name : 'questionnaireid',
											width : 60,
											editable : true,hidden:true
										} ,
										{
											name : 'canlookanswer',
											width : 60,
											editable : true,hidden:true
										} 
										
										],
								viewrecords : true, 
								rowNum : 30,
								rowList : [ 30, 50,100 ],
								pager : $("#MemberTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this; 
									setTimeout(function() {
										updatePagerIcons(table);
										$("#MemberTablenav_left").css("width", "auto")
									}, 0);
								}
							});
			$("#MemberTable")
					.jqGrid(
							'navGrid',
							"#MemberTablenav",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {
									 
								},
								addfunc : function() {
									 
								},
								del : true,
								delfunc : function() {
									var $jqgried = $("#MemberTable");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"ids" : JSON.stringify(selectid),
										"ownerid" : g_questionnaireid
									};
									OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
										
										PostRequest(
												"/mainFrame/trainWeb/deleteQuestionMemberForQuestionnaire",
												function(data) {

													if (data["result"] == "success") {
														reloadmemberjqgrid();

													} else {
														OpenMsgDlg(data["param"]);
													}
												}, param);
										
									}, param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("MemberTable", "MemberTablenav");
			if(!IsNull(parent.resizeMemberTableframe)){
				parent.resizeMemberTableframe();
			}	
			reloadmemberjqgrid();
		});
		var g_questionnaireid = GetRequest()["id"];
		
		 
		function reloadmemberjqgrid() {
		 
			$("#MemberTable").jqGrid('appendPostData', {
				"id" : g_questionnaireid,
				"type":$("#filter_select").val(),
			"name":	$("#filter_name").val(),
				
			});
			$("#MemberTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function resizeGirdPageHeight(w) {
			resizeGirdHeight("MemberTable", 20);
			$("#MemberTable").setGridWidth(w- 80)
		}
	</script>
</body>
</html>
