<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
</head>
<body>
	<div>
		<ul class="nav nav-pills">
		  <li role="presentation" ><a href="examinationMarking.jsp"><spring:message code="auto_1765"/></a></li>
		  <li role="presentation" class="active"><a href="examinationMarked.jsp"><spring:message code="auto_2292"/></a></li>
		</ul>
	</div>
    <div id="filter" class="container-fluid  form-horizontal"
		style="margin-top: 10px">
		<div class="row-fluid form-group">
			<div class="row-fluid ">
				<div class="col-md-12">
					<div class="input-group pull-left" style="width: 100%">
						<input placeholder="<spring:message code='auto_2293'/>" id="selectFilterText" type="text" />
						<button  type='button' class="btn btn-primary" id="select" style="margin-left:10px"><spring:message code="0000_query"/></button>
					</div>
				</div>
			</div>
		</div>
	</div>
	<div>
		<table id="examinationMarking-table"></table>
	</div>
</body>
<script type="text/javascript">
$(function(){
		//考试表格初始化
		var id=sessionStorage.getItem("examinationId");
		
		$("#examinationMarking-table").jqGrid({
			url : "selectExaminationReportMarked",
			datatype : 'json',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			height:600,
			width : getContentWidth(),
			loadui : "Disable",//禁止loading
			postData : {
				"querycolumn" : JSON.stringify([ 'id', "name","examinationName","submitTime","score"]),
				"idcolumn" : "id",
				"id":id
			},
			colNames : [ 'ID',""+getLanguage("auto_2201")+"",""+getLanguage("auto_1808")+"",""+getLanguage("auto_2108")+"",""+getLanguage("2001_38")+"",""+getLanguage("4000_07")+""],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},
					{
						name : 'name',
					},
					{
						name : 'examinationName',
					},{
						name : 'submitTime',
					},{
						name : 'score',
					},{
						name: 'operation',
						formatter : function(cellvalue,options, rowObject) {
							var id=rowObject[0];
							var editBtn = "<div class='btnBox'> "
	                                + "<button type='button' onclick=\"checkResult('" + id + "')\" class='btn btn-link'>"+getLanguage("auto_1204")+"</button></div>"
							return editBtn;
						}
					}],
			beforeSelectRow : function(rowid, e) { //选中行不选中checkbox
				var $myGrid = $(this), i = $.jgrid
						.getCellIndex($(e.target).closest('td')[0]), cm = $myGrid
						.jqGrid('getGridParam', 'colModel');
				return (cm[i].name === 'cb');
			},
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],			
			multiselect : false,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			},
		});
	});
	function checkResult(reportId){
		var param={"id":reportId,"memberId":reportId, "canChange": "1"};
		window.top.openExaminationReport(param);
	}
</script>
</html>
