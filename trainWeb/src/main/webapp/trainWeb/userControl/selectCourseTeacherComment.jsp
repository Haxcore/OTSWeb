<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="selecteCourseTeacherCommentDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">
		<div class="row-fluid  form-group">
 
			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message
							code="auto_1938" />
					</label>
					<div class="col-md-8">
						<input type="text" id="filter_teacher" 
							class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>

			<div class="col-md-4" style="float: right;">
				<div class="btn-group pull-right">
					<button type='button' class="btn btn-sm btn-primary "
						id="query_courseTeacherCom_select">
						<spring:message code="0000_query" />
					</button>
					<button type='button' class="btn btn-sm btn-default "
						id="clear_courseTeacherCom_select">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>

		</div>		

	</div>
	<div class="row-fluid">
		<table id="selectcourseTeacherComTable"></table>
		<div id="selectcourseTeacherComTable_nav"></div>
	</div>
</div>
<script type="text/javascript" language="javascript">
 
	var selectcourseTeacherComCallBack = null;
	var selectcourseTeacherComParam = null;
	var g_OpenselectecourseTeacherComInner = false;
	var g_selectecourseTeacherComDlg = null;


	function openselectecourseTeacherComInner(callBack,param) {
 		selectcourseTeacherComCallBack = callBack;
		selectcourseTeacherComParam=param;
		if (!g_OpenselectecourseTeacherComInner) {
			g_OpenselectecourseTeacherComInner = true;
			$("#selectcourseTeacherComTable").jqGrid(
					{
						url : '/mainFrame/trainWeb/Course/queryCourseTeacherEvalution',
						datatype : 'local',
						mtype : 'post',
						width : getContentWidth() - 620,
						height : getContentHeight() - 400,
						shrinkToFit: false,
						postData: { "querycolumn": JSON.stringify(['id','name','type','knowledgeRate','attitudeRate', 'interactionRate','flexibleRate','explainRate']), "idcolumn": "id" },  
						colNames : [  
							'id',
							'<spring:message code="auto_1659" />',
							'<spring:message code="4000_18" />',
							'<spring:message code="z_0298" />',
							'<spring:message code="z_0299" />',
							'<spring:message code="z_0300" />',
							'<spring:message code="z_0301" />',
							'<spring:message code="z_0302" />',
						],
						
						colModel : [
								{
									name : 'id',
									hidden:true,
									width : 100
								},
								{
									name: 'name',
									width : 100, 
								}, 
								{
									name: 'type',
									width : 100, 
								},  
								{
									name: 'knowledgeRate',
									width : 100, 
								},  
								{
									name: 'attitudeRate',
									width : 100, 
								}, 
								{
									name: 'interactionRate',
									width : 100, 
								},  
								{
									name: 'flexibleRate',
									width : 100, 
								}, 
								{
									name: 'explainRate',
									width : 100, 
								},
																			
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectcourseTeacherComTable_nav"),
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
			$("#selectcourseTeacherComTable").jqGrid('navGrid',
					"#selectcourseTeacherComTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			g_selectecourseTeacherComDlg = $("#selecteCourseTeacherCommentDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 600,
				height:600,
				title : getLanguage("z_0297"),
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : [{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						g_selectecourseTeacherComDlg.dialog("close");
					}
				}],
				close : function() {
					if(selectcourseTeacherComCallBack != null){
						selectcourseTeacherComCallBack();
					}
					
				}
			});
		}

		courseTeacherComClear();
		$("#selectcourseTeacherComTable").jqGrid("clearGridData");
		courseTeacherComReload();
		g_selectecourseTeacherComDlg.dialog("open");
		return false;
	}

	$("#selecteCourseTeacherCommentDlg #query_courseTeacherCom_select").click(function(){ 
		courseTeacherComReload();
	})
	 
	$("#selecteCourseTeacherCommentDlg #clear_courseTeacherCom_select").click(function(){  	 
		courseTeacherComClear();
	})

	function courseTeacherComClear(){
		$("#selecteCourseTeacherCommentDlg .filter_cell").val("");
  	}

	function courseTeacherComReload() {
		var param = {
			"name":$("#selecteCourseTeacherCommentDlg #filter_teacher").val(), 
			...selectcourseTeacherComParam,
		};
		$('#selectcourseTeacherComTable').jqGrid("clearGridData");
		$("#selectcourseTeacherComTable").jqGrid('appendPostData', param);
		$("#selectcourseTeacherComTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}

	</script>
