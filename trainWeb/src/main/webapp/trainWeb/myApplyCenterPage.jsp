<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>vue<spring:message code="auto_2346"/></title>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div class="container-fluid  form-horizontal " style="margin-top: 5px">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2294"/>:
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
			 


				<div class="col-md-9">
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
	 

		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		 
	
		 <div>
		 
		 </div>
		 
		 
		  
	
	</form>
	<script type="text/javascript">
		 
		
		function apply(target)
		{
		 
			
			openApplyAddCourseDlg({ "mode": 0, "tableid": null, "tabletype": "ApplyAddCourseTable", "callback": function () { 
                  
              } 
              });
		      
		      return;
		 
		}
		
		 
		
		
		
		$(function() {

			$("#query").click(function() {
				
		 
				 reloadjqgrid();
				return false;
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				
				$("#filter_state").val("-1");
				 return false;
			});
			
			  
			
			 
			$("#grid-table")
					.jqGrid(
							{
								url : '/mainFrame/workflow/selectMyApply',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify(['type','class', 'id',
											'state', 'inittime','dealer' ]),
									"idcolumn" : "id"
								},
								colNames : [  
										''+getLanguage('auto_2347')+'',
										'class',
										''+getLanguage('auto_1200')+'',
										''+getLanguage('4000_28')+'',
								 ''+getLanguage('auto_1522')+'',
								 ''+getLanguage('auto_2348')+'' ],
								colModel : [{
									name : 'type',
									width : 100,
									classes: "tomit",
								},{
									name : 'class',hidden:true,
									width : 100
								},
								{
									name : 'id',
									width : 140, formatter: function (cellvalue, options, rowObject) {
										var Fun = "onclick=openTable(this,reloadjqgrid)";
										return "<span  callback='function(){   $('#myApplyCenterPage')[0].contentWindow().reloadjqgrid()}' class='linktext' " + Fun + "   type='" + rowObject[1] + "' tableid= " + options.rowId + " >" + cellvalue + "</span>";
									}
								},
								{
									name : 'state',
									width : 100
								},
								{
									name : 'inittime',
									width : 100
								},
								
								{
									name : 'dealer',
									width : '',
									sortable: false
								} ],
								viewrecords : true,
								rownumbers:true,//显示序号
								rownumWidth:80,//设置序号列的宽度
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								   sortname: "inittime",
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
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");		
			reloadjqgrid();
		});
		function reloadjqgrid() {
			var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val(),
					"state":$("#filter_state").val()
				};
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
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
