<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.cellData{
		width: 100%;
		white-space: normal;	
	    word-break: break-all;
   	}
</style>
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
			 

 
 
				 
			<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>:
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
						
 



				

				<div class="col-md-9">
					<div class="btn-group pull-left">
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
		 
		
		
<table id="dataTable">

</table>
<div id="dataTable_nav">
</div>
	
	</form>
	<script type="text/javascript">
	
	
	
	function reload()
	{
		$("#dataTable").jqGrid('clearGridData');
		 $("#dataTable").jqGrid('appendPostData', {
		 	"name" : $("#filter_name").val(),
			"type":GetRequest()["type"]
		 });
		$("#dataTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	// 表头显示的时候过滤掉html标签显示
	function filterHtmlTag(str){
		var msg = str.replace(/<\/?[^>]*>/g, ''); // 去掉html tag
		msg = msg.replace(/[|]*\n/, ''); //去掉空格
		msg = msg.replace(/&nbsp;/ig, ''); // 去掉 &nbsp;
		return msg;
	}
	
	function reCreateGrid(){
		PostRequest('/mainFrame/trainWeb/queryQuestionnaireColumn', function(data){
			
			 debugger;
				
				var colNames = data["colNames"];
				var colModel = data["colModel"];
				var postData = data["postData"];
				for(var i=0; i< colNames.length; i++){
					colNames[i] = '<span class="tomit" style="display: block" title=' + filterHtmlTag(colNames[i]) + '>' + filterHtmlTag(colNames[i]) + '</span>'
					//colNames[i] =  filterHtmlTag(colNames[i])
				}
				debugger
				// 需要格式化一下表格的配置项
				for(var  i = 0; i < colModel.length; i++){
					colModel[i].sortable = false;
					colModel[i].width = 100;
					colModel[i].formatter= function(cellValue){
						return '<div class="cellData">'+cellValue+'</div>';
					}
				}
				var url='/mainFrame/trainWeb/queryQuestionnaireData?id='+GetRequest()["id"]+"&type="+GetRequest()["type"];
				if(GetRequest()["type"]=="forCourseNaire"){
					
					url='/mainFrame/trainWeb/Course/queryCourseQuestionnaireData?id='+GetRequest()["id"];
				}
				
				if(!IsNull($("#gbox_dataTable"))){//删除带有表头的数据
				 	$("#gbox_dataTable").remove();//强制清除grid容器的html,这个标签在渲染表格后由jqgrid创建的表格最外层标签
					$("body").append('<table id="dataTable"></table><div id="dataTable_nav"></div>');//再新增一个grid的渲染容器

				}
				
				
				$("#dataTable").jqGrid(
						{
							url : url,
							datatype : 'json',
							mtype : 'post',
							height : 500,
							width : $("body").width(),
							postData : {
								"querycolumn" : JSON.stringify(postData),
								"idcolumn" : "code",
								"type":""
							},
							colNames : colNames,
							colModel : colModel,
							viewrecords : true,
							rowNum : 30,
							shrinkToFit: false,
							rowList : [ 30, 50, 100 ],			
							sortname:"code",
							sortorder:'asc',
							pager : $("#dataTable_nav"),
							 
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						});

		 
				$("#dataTable").jqGrid(
						'navGrid',
						"#dataTable_nav",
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
				
				
				parent.resizePage3frame();
				
				
			}, {
				"id":GetRequest()["id"] 
			})
	}
	
	$(function(){
		
		$("#clear").click(function(){
			
			$(".filter_cell").val("");
		});
		reCreateGrid();
		$("#query").click(reload);
	
		
		
	})
</script>
</body>
</html>
