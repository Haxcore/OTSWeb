<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="courseTeacherComDetailDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">
		<div class="row-fluid  form-group">
 
			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"><spring:message code="auto_2201" />:</label>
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
		<table id="courseTeacherDetailTable"></table>
		<div id="courseTeacherDetailTable_nav"></div>
    </div>
</div>
<script type="text/javascript" language="javascript">
 
	var courseTeacherComCallBack = null;
	var courseTeacherComParam = null;
	var g_OpencourseTeacherComInner = false;
	var reqUrl =null
	var reqData =null
	var teacherComDlg =null
    
    
	function openCourseTeacherComDetailInner(callBack,param) {
		 
		courseTeacherComCallBack = callBack;
		courseTeacherComParam=param;
		
		if(param.type =='report'){
			reqUrl = '/mainFrame/trainWeb/Course/queryLectureDetailEvalution'
			reqData= {
				"querycolumn": JSON.stringify([ 'id','name','code','knowledgeRate','attitudeRate','interactionRate','flexibleRate','explainRate' ,'createtime']), 
				"idcolumn": "id",
				"lid":courseTeacherComParam.lid,
			}
		}else{
			reqUrl = '/mainFrame/trainWeb/Course/queryCourseLectureCommentDetails'
			reqData= {
				"querycolumn": JSON.stringify([ 'id','name','code','knowledgeRate','attitudeRate','interactionRate','flexibleRate','explainRate' ,'createtime']), 
				"idcolumn": "code",
				"id":courseTeacherComParam.id,
				"lid":courseTeacherComParam.lid,
			}

		}
		
		if (!g_OpencourseTeacherComInner) {
			g_OpencourseTeacherComInner = true;
			$("#courseTeacherDetailTable").jqGrid(
					{
						url : reqUrl,
						datatype : 'local',
						mtype : 'post',
						width : getContentWidth() - 520,
						height : getContentHeight() - 300,
						shrinkToFit: false,
						postData: reqData,  
						colNames : [  
							'id', '<spring:message code="auto_2201" />',
							'<spring:message code="auto_638" />',
							'<spring:message code="z_0298" />',
							'<spring:message code="z_0299" />',
							'<spring:message code="z_0300" />',
							'<spring:message code="z_0301" />',
							'<spring:message code="z_0302" />',
							'<spring:message code="auto_2108" />',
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
									name: 'code',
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
								},{
									name: 'flexibleRate',
									width : 100, 
								},{
									name: 'explainRate',
									width : 100, 
								},{
									name: 'createtime',
									width : 100, 
                                },
																			
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#courseTeacherDetailTable_nav"),
						multiselect : false,
						sortname:"createtime",
						sortorder:'desc',
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
					});
			$("#courseTeacherDetailTable").jqGrid('navGrid',
					"#courseTeacherDetailTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			teacherComDlg = $("#courseTeacherComDetailDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 500,
				title : getLanguage('x_0727'),
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : [{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						teacherComDlg.dialog("close");
					}
				}],
				close : function() {
					if(courseTeacherComCallBack != null){
						courseTeacherComCallBack();
					}
					teacherComDlg.dialog("close");

					
				}
			});
		}

		courseTaskComClear();
		$("#courseTeacherDetailTable").jqGrid("clearGridData");
		courseTaskComReload();
		teacherComDlg.dialog("open");
		return false;
	}

	$("#courseTeacherComDetailDlg #query_courseTaskCom_select").click(function(){ 
		courseTaskComReload();
	})
	 
	$("#courseTeacherComDetailDlg #clear_courseTaskCom_select").click(function(){  	 
		courseTaskComClear();
	})

	function courseTaskComClear(){
		$("#courseTeacherComDetailDlg .filter_cell").val("");
  	}

	function courseTaskComReload() {
		var param = {
			"name":$("#courseTeacherComDetailDlg #filter_task").val(), 
			...courseTeacherComParam,
		};
		$('#courseTeacherDetailTable').jqGrid("clearGridData");
		$("#courseTeacherDetailTable").jqGrid('appendPostData', param);
		$("#courseTeacherDetailTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}

	

	</script>
