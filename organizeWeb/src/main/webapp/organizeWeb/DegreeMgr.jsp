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

		<table id="grid-degree-table"></table>
		<div id="grid-degree-pager"></div>

		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
		g_docReady = (function() {
			$("#grid-degree-table")
					.jqGrid(
							{
							 	url : '/mainFrame/Organize/queryDegreeList',
								datatype : 'local',
								mtype : 'post',
								width : getClientWidth() - 30,
								height : getClientHeight() -271,
								
								shrinkToFit : false,
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 'adminssionTime',
											'graduationTime', 'school', 'professionalType',
											'professionalTypeValue', 'major', 'education',
											'educationValue', 'isHigestEDU', 'EDUCNumber',
											'degree', 'degreeValue', 'isHighestACA',
											'ACACNumber', 'learningStyle', 'EDUFileID',
											'EDUFileName', 'EDUFiled', 'ACAFileID',
											'ACAFileName', 'ACAFiled' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', ""+getLanguage("auto_1487")+"", ""+getLanguage("auto_1489")+"", ""+getLanguage("auto_1492")+"",
										""+getLanguage("1000_professionalType")+"ID", ""+getLanguage("1000_professionalType")+"", ""+getLanguage("auto_1533")+"", ""+getLanguage("auto_1493")+"ID", ""+getLanguage("auto_1493")+"", ""+getLanguage("auto_1494")+"",
										""+getLanguage("auto_1534")+"", ""+getLanguage("auto_1498")+"ID", ""+getLanguage("auto_1498")+"", ""+getLanguage("auto_1497")+"", ""+getLanguage("auto_1535")+"", ""+getLanguage("auto_1499")+"",
										""+getLanguage("auto_1536")+"ID", "EDUFileName", ""+getLanguage("auto_1536")+"", ""+getLanguage("auto_1537")+"ID",
										"ACAFileName", ""+getLanguage("auto_1537")+"" ],
								colModel : [ {
									name : 'id',
									width : 60,
									hidden : true,
									sorttype : "int",
									editable : true
								}, {
									name : 'adminssionTime',
									width : 100
								}, {
									name : 'graduationTime',
									width : 100
								}, {
									name : 'school',
									width : 100
								}, {
									name : 'professionalType',
									hidden : true,
									width : 100
								}, {
									name : 'professionalTypeValue',
									width : 100
								}, {
									name : 'major',
									width : 100
								}, {
									name : 'education',
									hidden : true,
									width : 100
								}, {
									name : 'educationValue',
									width : 100
								}, {
									name : 'isHigestEDU',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
									}
								}, {
									name : 'EDUCNumber',
									width : 100
								}, {
									name : 'degree',
									hidden : true,
									width : 100
								}, {
									name : "degreeValue",
									width : 100
								}, {
									name : 'isHighestACA',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
									}
								}, {
									name : 'ACACNumber',
									width : 100
								}, {
									name : 'learningStyle',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_1480")+";1:"+getLanguage("auto_1481")+";2:"+getLanguage("auto_1482")+";3:"+getLanguage("auto_1483")+";4:"+getLanguage("auto_1484")+";5:"+getLanguage("certificateType_10")+""
									}
								}, {
									name : "EDUFileID",
									hidden : true,
									width : 100
								}, {
									name : "EDUFileName",
									hidden : true,
									width : 100
								}, {
									name : 'EDUFiled',
									width : 200,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements( rowObject[17], rowObject[16]); 
									}
								}, {
									name : "ACAFileID",
									hidden : true,
									width : 100
								}, {
									name : "ACAFileName",
									hidden : true,
									width : 100
								}, {
									name : 'ACAFiled',
									width : 200,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements( rowObject[20], rowObject[19]); 
									}								
								} ],
								viewrecords : true,
								rowNum : 10,
								rowList : [ 10, 20, 30 ],
								pager : $("#grid-degree-pager"),
								multiselect : false,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#grid-degree-table")
					.jqGrid(
							'navGrid',
							"#grid-degree-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {

								},
								addfunc : function() {
									/* apply(); */
								},
								del : false,
								delfunc : function() {
								
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-degree-table", "grid-degree-pager");
			//resizeGirdHeight("grid-degree-table", 100);
			reloadDegreejqgrid();
		});
			$(window).resize(function() {
				$(window).unbind("onresize");
				//resizeGirdHeight("grid-degree-table", 100);
				$(window).bind("onresize", this);
			});
					 
		var g_empId = null;

		function reloadDegreejqgrid() {
			//debugger;
			g_empId = GetRequest()["id"];
			$("#grid-degree-table").jqGrid('appendPostData', {
				"id" : g_empId
			});
			console.log("g_empId:"+g_empId);
			$("#grid-degree-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		
		// 能够弹出保存文件对话框
		function downCefFile(target) {
			var alink = document.createElement('a');
			alink.href = "/mainFrame/Organize/downloadCefFile?fileID="
					+ $(target).attr("FileID");
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);
		}
		
		function createFileElements(fileName, fileID) {
			console.log('下载',fileName, fileID);
			//debugger;
			if(!IsNull(fileID)){
				var down = "onclick=downCefFile(this)";
				var op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "' fileID='"+ fileID+ "'  "+ down+ ">"+ fileName + "</a>";
				return	op;
			}else{
				return "";
			}		
		}
		
	</script>
</body>
</html>
