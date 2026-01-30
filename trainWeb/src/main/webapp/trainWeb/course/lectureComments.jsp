<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>

<style>
	html .ui-jqgrid .ui-jqgrid-bdiv{
		overflow-x: hidden;
	}
</style>
<body>
 <form>
 <%@ include file="../../commonResource/jsp/asynhead.jsp"%>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/> 
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_lecture_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_02" />
						</label>
						<div class="col-md-8">
							<select id="filter_lecture_type"
								class="col-md-12   filter_cell"  >
								<option value="0"><spring:message code="4000_08"/> </option>
								<!-- <option value="taskblock"><spring:message code="taskblock"/> </option> -->
								<option value="scormtask">SCORM<spring:message code="auto_1681"/> </option>
								<option value="videotask"><spring:message code="videotask"/> </option>
								<option value="examinationtask"><spring:message code="examinationtask"/> </option>
								<option value="execisetask"><spring:message code="execisetask"/></option>
								<option value="Questionnairetask"><spring:message code="4000_00"/> </option>
								<option value="offlinetask"><spring:message code="offlinetask"/> </option>
								<option value="wordtask"><spring:message code="wordtask"/> </option>
								<option value="simtraintask"><spring:message code="simtraintask"/></option>
								<option value="virtualtask"><spring:message code="virtualtask"/></option>
								<option value="otstraintask"><spring:message code="otstraintask"/></option>
								<option value="otstraintaskpractice"><spring:message code="otstraintaskpractice"/></option>
								<option value="trainPanoTask"><spring:message code="z_0529"/></option>

								</select>
						</div>
					</div>
				</div>

				<div class="col-md-6">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="lquery">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="lclear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>

		<table id="lectureCommentTable"></table>
		<div id="lectureCommentTablenav"></div>
		<div id="editlectureCommentDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="4000_34" /></div>
				</div>
				<div class="inputCont">
					<input type="text"
						id="editlectureCommentDlg_name" name="editlectureCommentDlg_name"
						style="width: 100%"
						class="editlectureCommentDlg_cell  required editlectureCommentDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
						
						<input type="hidden" id="editlectureCommentDlg_id" class="editlectureCommentDlg_cell"/>
				</div>
			</div>
		</div>
		
 </form>
	<script type="text/javascript">
	var g_initselect = [];
		function openTask(target) {
			
			parent.AddItem("trainWeb/lectureComment.jsp");
		}
		function verssionSelect(target) {
			var param={
				'url':"/mainFrame/trainWeb/Course/selectTask_Vession",
				"id" :$( target).attr("rowid"),
				"courseId":g_courseid
			}
			//打开版本选择窗口
			openSelecteTaskVession(function(data) {
				
				
				
			},param);
		}
	 
		var g_courseid = null;
		g_docReady = (function() {
			g_courseid=GetRequest()["id"];

			$("#lquery").click(function() {
				var param = {
					"type" : $("#filter_lecture_type").val(),
					"name" : $("#filter_lecture_name").val()
				};
				$('#lectureCommentTable').jqGrid("clearGridData");
				$("#lectureCommentTable").jqGrid('appendPostData', param);
				$("#lectureCommentTable").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
			});
			$("#lclear").click(function() {
				$(".filter_cell").val("");
			});

			$("#lectureCommentTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/Course/queryLectureComments',
								datatype : 'local',
								mtype : 'post',
								//height : 250,
								width : $("html").width(),
								postData : {
									"querycolumn" : JSON.stringify([ 'id','no',
											'type','typetext', 'name','commentNums','oper', 'finishType','startTime','endTime','mustdo','weight','trainRequire','profile' ]),
									"idcolumn" : "id"
								},
								colNames : ['id',
										'<spring:message code="4000_15"/>',
										'<spring:message code="4000_18"/>',
										'<spring:message code="4000_18"/>',
										'<spring:message code="4000_16"/>',
										'<spring:message code="z_0270"/>',
										'<spring:message code="4000_07"/>',

										'<spring:message code="auto_2211"/>',
										'<spring:message code="0000_starttime"/>',
										'<spring:message code="0000_endtime"/>',
										
										'<spring:message code="4000_17"/>',
										'<spring:message code="z_0268"/>',
										'<spring:message code="z_0257"/>',
										'<spring:message code="auto_2052"/>',
										 ],
								colModel : [
										{
											name : 'id',
											width : 200,
											editable : true,hidden:true
										},
										{
											name : 'no',
											width : 80,
											editable : true,hidden:true
										},
										{
											name : 'type',hidden:true,
											width : 100  
									
										},
										{
											name : 'typetext',
											width : 100  
									
										},
									
										{
											name : 'name',
											classes: "tomit"
										},
										{
											name : 'commentNums',
											classes: "tomit"
										},
										{
											name : 'oper',
											width : 200,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												
												var lecCheckFunc = "onclick=lecCheckFunc(this)";
												return  '<div class="btn-group" >' +
												"<button   type='button' class='btn btn-primary btn-sm'  " + lecCheckFunc + " rowid="+rowObject[0]+" ><spring:message code='z_0271'/></button></div>"
												
												+"</div>"
												;
											}
										},
										{
											name : 'finishType',
											width :100
										},
										{
											name : 'startTime',
											width : 160
										},
										{
											name : 'endTime',
											width : 160
										},	
										{
											name : 'mustdo',
											formatter : function(cellvalue,options, rowObject) {
												
												return cellvalue?""+getLanguage("auto_676")+"":""+getLanguage("auto_677")+"";
											},
											width : 80
										},
										{
											name : 'weight',
											classes: "tomit"
										},
										{
											name : 'trainRequire',
											formatter: "select", 
											width : 250,
											editoptions: { value: "1:"+getLanguage("z_0258")+";2:"+getLanguage("z_0259")+";3:"+getLanguage("z_0260")+";4:"+getLanguage("z_0261")+"" }, 
										},
										{
											name : 'profile',
											classes: "tomit"
										},	
										],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 60,100 ],
								pager : $("#lectureCommentTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
									if(g_initselect.length > 0){ 
									    $.each(g_initselect, function(i,v){
							 				$( "#lectureCommentTable" ).jqGrid("setSelection", v,true);	
							 		    });
									    g_initselect = [];
									}
									window.parent.resizeLectureComments && window.parent.resizeLectureComments();
								}
							});
			$("#lectureCommentTable")
					.jqGrid(
							'navGrid',
							"#lectureCommentTablenav",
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
			// setJqgridWidthAutoAttr("lectureCommentTable", "lectureCommentTablenav");
			// resizeGirdHeight("lectureCommentTable",100);
			reloadLecTaskjqgrid();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
		});
	 	 
		function reloadLecTaskjqgrid() {
			//$("#lectureCommentTable").jqGrid('clearGridData');
			$("#lectureCommentTable").jqGrid('appendPostData', {
				"id" : g_courseid
			});
			$("#lectureCommentTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
 

		function lecCheckFunc(target) {
			OpenLectCommentsDetailsDlg(function(){
			debugger;
			reloadLecTaskjqgrid();
			},{"taskid":$(target).attr("rowid")})

		}
		
	</script>
</body>
</html>
