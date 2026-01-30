<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="selecteCourseTaskCommentDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">
		<div class="row-fluid  form-group">
 
			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message
							code="auto_2071" />:
					</label>
					<div class="col-md-8">
						<input type="text" id="filter_task" 
							class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>

			<div class="col-md-4" style="float: right;">
				<div class="btn-group pull-right">
					<button type='button' class="btn btn-sm btn-primary "
						id="query_courseTaskCom_select">
						<spring:message code="0000_query" />
					</button>
					<button type='button' class="btn btn-sm btn-default "
						id="clear_courseTaskCom_select">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>

		</div>		

	</div>
	<div class="row-fluid">
		<table id="selectCourseTaskComTable"></table>
		<div id="selectCourseTaskComTable_nav"></div>
	</div>
</div>
<script type="text/javascript" language="javascript">
 
	var selectCourseTaskComCallBack = null;
	var selectCourseTaskComParam = null;
	var reqUrl=null
	var colName=null
	var dlgTitle=null
	var g_selectCourseDlg=null


	function openselecteCourseTaskComInner(callBack,param) {
		
 		selectCourseTaskComCallBack = callBack;
		selectCourseTaskComParam=param;

	
		if(param?.type == 'classTask'){
			reqUrl = '/mainFrame/trainWeb/trainClass/queryClassTaskEvalution'
			colName = [ 'id', '<spring:message code="4000_18" />', '<spring:message code="auto_1671" />',
						getLanguage('x_0649'), '<spring:message code="z_0295" />', '<spring:message code="z_0296" />',
					]
			dlgTitle = getLanguage('x_0656')
		}else{
			dlgTitle = getLanguage('z_0293')
			reqUrl = '/mainFrame/trainWeb/Course/queryCourseTaskEvalution'
			colName = [ 'id',
						'<spring:message code="4000_18" />',
						'<spring:message code="auto_1671" />',
						'<spring:message code="z_0294" />',
						'<spring:message code="z_0295" />',
						'<spring:message code="z_0296" />',
					]
		}
		
		$("#selectCourseTaskComTable").jqGrid(
				{
					url : reqUrl,
					datatype : 'local',
					mtype : 'post',
					width : getContentWidth() - 620,
					height : getContentHeight() - 400,
					shrinkToFit: false,
					postData: { "querycolumn": JSON.stringify(['id','type','task','necessityRate','pertinenceRate', 'processRate']), "idcolumn": "id" },  
					colNames : colName,
					
					colModel : [
							{
								name : 'id',
								hidden:true,
								width : 100
							},
							{
								name: 'type',
								width : 100, 
							},  
							{
								name: 'task',
								width : 100, 
							},  
							{
								name: 'necessityRate',
								width : 100, 
							}, 
							{
								name: 'pertinenceRate',
								width : 100, 
							},  
							{
								name: 'processRate',
								width : 100, 
							},  
																		
					],
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					pager : $("#selectCourseTaskComTable_nav"),
					multiselect : false,
					sortname:"type",
					sortorder:'desc',
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					},
				});
		$("#selectCourseTaskComTable").jqGrid('navGrid',
				"#selectCourseTaskComTable_nav", { //navbar options
					edit : false,
					add : false,
					search : false,
					del : false,
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
		$("#selectCourseTaskComTable").jqGrid("clearGridData");
		courseTaskComReload();
		

		g_selectCourseDlg = $("#selecteCourseTaskCommentDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 600,
				height:600,
				title : dlgTitle,
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : [{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						g_selectCourseDlg.dialog("close");
						$.jgrid.gridUnload('#selectCourseTaskComTable')
					}
				}],
				close : function() {
					if(selectCourseTaskComCallBack != null){
						selectCourseTaskComCallBack();
					}
					$.jgrid.gridUnload('#selectCourseTaskComTable')

				}
			});
		

		courseTaskComClear();
		g_selectCourseDlg.dialog("open");
		return false;
	}

	$(function() {
		$("#selectCourseTaskComTable").jqGrid("clearGridData");
		courseTaskComReload();
	})

	$("#selecteCourseTaskCommentDlg #query_courseTaskCom_select").click(function(){ 
		courseTaskComReload();
	})
	 
	$("#selecteCourseTaskCommentDlg #clear_courseTaskCom_select").click(function(){  	 
		courseTaskComClear();
	})

	function courseTaskComClear(){
		$("#selecteCourseTaskCommentDlg .filter_cell").val("");
  	}

	function courseTaskComReload() {
		var param = {
			"name":$("#selecteCourseTaskCommentDlg #filter_task").val(), 
			...selectCourseTaskComParam,
		};

		$('#selectCourseTaskComTable').jqGrid("clearGridData");

		$("#selectCourseTaskComTable").jqGrid('appendPostData', param);
		$("#selectCourseTaskComTable").jqGrid('setGridParam', {
			datatype : 'json',
			url : reqUrl,
		}).trigger('reloadGrid');
		
		
	}

	</script>
