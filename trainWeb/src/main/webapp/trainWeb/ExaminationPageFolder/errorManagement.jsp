<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
</head>
<body>
  	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="mistakedlgInner" class="row-fluid" >
			<div class="row-fluid" style="padding-bottom: 30px;margin-bottom:20px">
				<div  class="col-md-4 ">
					<label class="col-md-2 control-label no-padding-right" style="margin-top:5px">
						<spring:message code="auto_1811"/>: </label>
					<div class="col-md-10">
						<input type="text" id="mistakeTable_filter_name" class="col-md-12 filter_cell" />
					</div>
				</div>
				 <div class="col-md-3" style="margin-top: 5px;margin-bottom: 5px;">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-sm btn-primary " id="query_selectMistake">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-sm btn-default " id="clear_selectMistake">
								<spring:message code="0000_clear" />
							</button>
						</div>
				</div>
			</div>
			<div class="row-fluid">
				<table id="mistakeTable"></table>
				<div id="mistakeTable_nav"></div>
			</div>
		</div>
	</form>	
</body>

<script type="text/javascript" language="javascript">
	//立即执行函数
    $(function(){
		//异常管理、后期操作在这个页面写、例如作弊等操作异常####################################################################################
		$("#mistakeTable").jqGrid({ 
			datatype: "local",
			url:'/mainFrame/trainWeb/queryExamMistake',
			height:getClientHeight()-550,
        	width: getClientWidth() - 100,
			mtype: 'post',
			postData: { "querycolumn": JSON.stringify(['id', 'name', 'dep','errorCode','operation' ]), "idcolumn": "id" },
			colNames: [ 'id', ''+getLanguage('4000_42')+'', ''+getLanguage('2001_10')+'',''+getLanguage('auto_2601')+'',''+getLanguage('4000_07')+''],
			colModel: [
				
				{ name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
				{ name:'name',  width : 100, sorttype: "text", editable: true, editrules: { required: true} },
				{ name:'dep',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } },
				{ name:'errorCode',   width : 250,sorttype: "text",  editable: true },
				{ name:'operation',   width : 250,sorttype: "text",  editable: false,	
					formatter : function(cellvalue,options, rowObject) {
					var permission ="onclick=operationMistakeApply(this)";
					return cellvalue == 1 ? " <div class='btn-group'>"
							+"<button  type='button'  class='btn btn-primary btn-sm'" + permission + " rowid= '" + options.rowId + "' >"+getLanguage("allowed")+"</button>"
							+"</div>" : ''+getLanguage('y_0188')
				} } 
			],
			multiselect: true,
			viewrecords: true,
			rowNum: 30,
			rowList: [30, 50, 100],
			pager:'#mistakeTable_nav',
			sortname: "quartersname",
			sortorder: "asc",
			gridComplete: function (pgButton) {
			},
			loadComplete : function() {
					
				window.parent.resizeErrorManagementframe && window.parent.resizeErrorManagementframe();
			} 
		});
		//下方菜单栏
		$("#mistakeTable" ).jqGrid('navGrid', "#mistakeTable_nav"  , {
			edit: false,
			add:  false,
			del:  false,
			search: false,
			refresh:true
		});
		//异常管理####################################################################################
		resizeGirdHeight("mistakeTable", 40);
		reload_mistake();
		$("#query_selectMistake").click(function(){ 
			reload_mistake();
		})
		$("#clear_selectMistake").click(function(){  	 
			$(".filter_cell").val("");
		})
	});  	
    function operationMistakeApply(target){
    	//设置操作错误解决方式
    	PostRequest("/mainFrame/trainWeb/operationMistakeApply", function (data) {
			if(data.result !=='Failed'){
				reload_mistake();
			}else if(data.param){
				OpenMsgDlg(data["param"])
			}
			
		},{"id":$(target).attr("rowid"),"type":GetRequest()["type"],"parentId":GetRequest()["id"]});

    }
    function reload_mistake()
    {
    	var param = {
    		 	"id":GetRequest()["id"],
    		 	"type":GetRequest()["type"],
    		 	"name":$("#mistakeTable_filter_name").val()
    		};
    		$('#mistakeTable').jqGrid("clearGridData");
    		$("#mistakeTable").jqGrid('appendPostData', param);
    		$("#mistakeTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
	}
</script>
