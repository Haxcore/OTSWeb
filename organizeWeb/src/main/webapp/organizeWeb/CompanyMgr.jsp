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
		<table id="grid-company-table"></table>
		<div id="grid-company-pager"></div>
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
		g_docReady = (function() {
	
			$("#grid-company-table")
					.jqGrid(
							{
							 	url : '/mainFrame/Organize/queryEmployeeCompanys',
								datatype : 'local',
								mtype : 'post',
								width : getClientWidth() - 30,
								height : getClientHeight() -271,
								
							    shrinkToFit : false,						
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 'code','name', 'cattr',"ctype","cercode",'estart', 'eend' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', getLanguage("auto_638"), getLanguage("4000_42"),getLanguage("z_0783"),getLanguage("z_0784"),getLanguage("z_0785"),getLanguage("y_0136"),getLanguage("z_0786") ],
								colModel : [ {
									name : 'id',
									width : 60,
									hidden : true,
									sorttype : "int",
									editable : true
								},  {
									name : 'code',
									width : 100
								}, {
									name : 'name',
									width : 100
								}, {
									name : 'cattr',
									width : 100
								}, {
									name : 'ctype',
									width : 100
								}, {
									name : 'cercode',
									width : 100
								}, {
									name : 'estart',
									width : 100,
									hidden:true
								}, {
									name : 'eend',
									width : 100,
									hidden:true
								}, 
							   ],
								viewrecords : true,
								rowNum : 10,
								rowList : [ 10, 20, 30 ],
								pager : $("#grid-company-pager"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#grid-company-table")
					.jqGrid(
							'navGrid',
							"#grid-company-pager",
							{ //navbar options
								edit :false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : hasRight("2000AddHonor")   ,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {
								},
								addfunc : function() {
									
									OpenSelecteMulCompanys(function(data) {
	
									if (Array.isArray(data) && data.length !== 0) {

										var param=[];

										$.each(data, function(i,v){	
											param.push(v.id);
										});	

										var json = {
											"eid": GetRequest()["id"],
											"ids" : JSON.stringify(param)
										}
										
										PostRequest("/mainFrame/Organize/addEmpCompanys", function(data) {
											if (data["result"] == 'Failed') {
												return;
											}else if(data["result"] == 'success'){
												reloadCompanyjqgrid();
											}	
										}, json);

									}
									},null);	
								},
								del : hasRight("2000DelHonor")    ,
								delfunc : function() {
									var $jqgried = $("#grid-company-table");
									var selectid = $jqgried.jqGrid('getGridParam',
												'selarrrow');
									if (selectid.length == 0) {
											return;
									} 
									OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
										var param = {
											"eid": GetRequest()["id"],
											"ids" : JSON.stringify(selectid)
										};
										PostRequest("/mainFrame/Organize/delEmpCompanys",
										function(data) {
											if (data["result"] !== 'Failed') {
												reloadCompanyjqgrid();
											}
										}, param);
							});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-company-table", "grid-company-pager");
			reloadCompanyjqgrid();
			
           //手动设置警告对话框的位置，解决对话框偏移的问题
			var w = 200;
			var h = 74;
			$("#alertmod_grid-company-table").css("width",w).css("height",h);
			var x = (getClientWidth()-w)/2-113;
			var y = (getClientHeight()-h)/2-86.5;
			$("#alertmod_grid-company-table").css("position","absolute");
			$("#alertmod_grid-company-table").css("top",y).css("left",x);
		});
			$(window).resize(function() {
				$(window).unbind("onresize");
				//resizeGirdHeight("grid-company-table", 100);
				$(window).bind("onresize", this);
			});
					 
		

		function reloadCompanyjqgrid() {

			var g_empId = GetRequest()["id"];
			if(IsNull(g_empId)){
				return;
			}
			$('#grid-company-table').jqGrid("clearGridData");

			$("#grid-company-table").jqGrid('appendPostData', {
				"eid" : g_empId
			});
 			$("#grid-company-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

		}
		
	</script>
	<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}
</style>
</body>
</html>
