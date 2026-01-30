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
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_02" />
						</label>
						<div class="col-md-8">
							<select id="filter_type" class="needtime filter_cell">

								<option value=""><spring:message code="4000_08"/></option>
								<option value="exam"><spring:message code="examinationtask"/></option>
								<option value="course"><spring:message code="4000_30"/></option>

							</select>
						</div>
					</div>
				</div>
		 


				<div class="col-md-6">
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
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button' class="btn btn-primary btn-sm" id="addCourse">
				<spring:message code="auto_2493"/>
			</button>
			<button  type='button' class="btn btn-primary btn-sm" id="addExam">
				<spring:message code="auto_2494"/>
			</button>
		 
		</div>

		<table id="courseTaskTable"></table>
		<div id="courseTaskTablenav"></div>
		<div id="editcourseTaskDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>

					<td><spring:message code="4000_34" /></td>
					<td class="form-group"><input type="text"
						id="editcourseTaskDlg_name" name="editcourseTaskDlg_name"
						style="width: 100%"
						class="editcourseTaskDlg_cell  required editcourseTaskDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
						
						<input type="hidden" id="editcourseTaskDlg_id" class="editcourseTaskDlg_cell"/>
						</td>
				</tr>

			</table>
		</div>
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
 </form>
	<script type="text/javascript">
		function openQuestionnarie(target) {
			if(!!parseInt(sessionStorage.getItem("classPubState"))){			
			 	OpenMsgDlg(""+getLanguage("auto_1807")+"");
				 return false;
			    }
			parent.AddItem("trainWeb/courseTask.jsp");
		}
		
		function editQuestionForQuestionnarie(target)
		{
			
			var param = {
					 
					"id" :$( target).attr("rowid"),
					"ownerid" : g_TaskClassId,
					"type" :$( target).attr("type")
				};
			
			PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById",
					function(param) {
					 
						if(param["type"] == 'examinationtask'){
							
							param["taskId"] = $( target).attr("rowid");
							param["courseId"] = g_TaskClassId;
							
							
							OpenTaskExaminationDlg(function(data) {

								data["courseId"]=g_TaskClassId;
								data["type"]=param["type"];
								data["taskId"] = $( target).attr("rowid");
								
							 	PostRequest("/mainFrame/trainWeb/Course/updateCourseTask",
										function(data) {

											if (data["result"] == "success") {
												reloadTaskjqgrid();

											} else {
												OpenMsgDlg(data["param"]);
											}
										},data);
							 	
							},param); //传入课程id
						}
						if(param["type"] ==''){//章节返回类型为null
							OpenSingleQuestionDlg(function(data)
									{
										var param = {
												"data" : JSON.stringify(data),
												"ownerid" : g_TaskClassId
											};

											PostRequest(
													"/mainFrame/trainWeb/addOrEditQuestionSingleForcourseTask",
													function(data) {

														 
														
														if (data["result"] == "success") {
															reloadTaskjqgrid();

														} else {
															OpenMsgDlg(data["param"]);
														}
													}, param);
										
									},param);
						}
						if(param["type"] == 	''+getLanguage('videotask')+''){ 
						 
							$("#editcourseTaskDlg_name").val(param["title"]);
							$("#editcourseTaskDlg_id").val(param["id"]);
							$("#editcourseTaskDlg").dialog("option", "title", g_edit);
							$("#editcourseTaskDlg").dialog("open");
							}
				
					}, param);
			
			
		}
		
		
		function deleteQuestionForQuestionnarie(target)
		{
			if(!!parseInt(sessionStorage.getItem("classPubState"))){			
			 	OpenMsgDlg(""+getLanguage("auto_1807")+"");
				 return false;
			    }
			var ids = [];
	 
			var param = {
				 
					"ids" : "["+ JSON.stringify( $( target).attr("rowid")) +"]",
					
					"ownerid" : g_TaskClassId
				};

			OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
				
				PostRequest(
						"/mainFrame/trainWeb/trainClass/deleteTask",
						function(data) {

							if (data["result"] == "success") {
								reloadTaskjqgrid();

							} else {
								OpenMsgDlg(data["param"]);
							}
						}, param);
				
			}, param);
				
				
				return;
		}
		function openExaminationViewDlg(target) { 
			if(!!parseInt(sessionStorage.getItem("classPubState"))){			
			 //	OpenMsgDlg(""+getLanguage("auto_1807")+"");
				// return false;
				}
		
			sessionStorage.setItem("examinationId", $(target).attr("reallyid"));
			var backid = guidGenerator();
			
			sAdd(backid, "/mainFrame/trainWeb/TrainClass/TrainClass.jsp?id="+g_TaskClassId);
			sessionStorage.setItem("examPubState", sessionStorage.getItem("classPubState"));

			if (g_TaskClassFrom == "ApplyTrainPlanActive") {

				examMsgDlgViewFunc($(target).attr("reallyid"),backid);

				return;
			}

			parent.AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id="+ $(target).attr("reallyid")+ "&iclass=" + true + "&backid=" + backid +  "&type="+"forTrainClass"+"&time="+new Date().getTime(),    getTopTitle()+"/"+  $(target).attr("title"),false );//添加时间戳，使得src变化重新加载iframe

		};
		function reload()
		{
			var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val(),
					"id":g_TaskClassId
				};
				$('#courseTaskTable').jqGrid("clearGridData");
				$("#courseTaskTable").jqGrid('appendPostData', param);
				$("#courseTaskTable").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
		}
		function openCourseViewDlg(target) { 
			if(!!parseInt(sessionStorage.getItem("classPubState"))){			
			 //	OpenMsgDlg(""+getLanguage("auto_1807")+"");
			//	 return false;
				}

			sessionStorage.setItem("examinationId", $(target).attr("reallyid"));
			var backid = guidGenerator();
			debugger
			sAdd(backid, "/mainFrame/trainWeb/TrainClass/TrainClass.jsp?id="+g_TaskClassId);
			sessionStorage.setItem("cPubState", sessionStorage.getItem("classPubState"));
			
			if(g_TaskClassFrom == "ApplyTrainPlanActive" ){

				courseMsgDlgViewFunc($(target).attr("reallyid"),backid);

				return;
			}			
			parent.AddItem("trainWeb/course/course.jsp?id=" +$(target).attr("reallyid")+ "&backid=" + backid +  "&type=forTrainClass"+"&iclass=" + true , getTopTitle()+"/"+ $(target).attr("title"),false);//添加时间戳，使得src变化重新加载iframe

		}


		function courseMsgDlgViewFunc(cid,backid) {

 
				//查询课程的发布状态
				PostRequest(
					"/mainFrame/trainWeb/Course/basicinfo",
					function (data) {
						var state = data["state"];
						if (!IsNull(state) && state == '' + getLanguage('auto_1670') + '') {
							sessionStorage.setItem("cPubState", 1);
						} else {
							sessionStorage.setItem("cPubState", 0);
						}
					}, { "id": cid });


				openCourseMgrDlg({"id":cid,"backid":backid,"iclass":true,"type":"forTrainClass"}, function () {

					reload();
				});
		}

		function examMsgDlgViewFunc(cid,backid) {

			//查询课程的发布状态
			PostRequest(
				"/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationById",
				function (data) {
					var state = data["state"];
					if (!IsNull(state) && state == "1") {
						sessionStorage.setItem("examPubState", 1);
					} else {
						sessionStorage.setItem("examPubState", 0);
					}

					var params={"id":cid,"pstate": state,"backid":backid,"iclass":true,"type":"forTrainClass"};

					openExaminationMgrDlg(params, function () {

						reload();
					});
				}, { "id": cid });

			
		}
		



		var g_TaskClassId = null;
		var g_TaskClassFrom = null;

		g_docReady = (function() {

			g_TaskClassId = GetRequest()["id"];
			g_TaskClassFrom=GetRequest()["from"];
			$("#addCourse").click(function() {
				if(!!parseInt(sessionStorage.getItem("classPubState"))){			
				 	OpenMsgDlg(""+getLanguage("auto_1807")+"");
					 return false;
				    }
				openSelecteCourse(function(data){
					PostRequest(
							"/mainFrame/trainWeb/trainClass/addCourseTask",
							function(data) {

								if (data["result"] == "success") {
									reloadTaskjqgrid();
								 
								} else {
									OpenMsgDlg(data["param"]);
								}
							},  
							{"id":data["id"],
								"classid":g_TaskClassId
							});
					
				});

			});
			$("#addExam").click(function(data){
				if(!!parseInt(sessionStorage.getItem("classPubState"))){			
				 	OpenMsgDlg(""+getLanguage("auto_1807")+"");
					 return false;
				    }
				openSelecteExam (function(data){
					PostRequest(
							"/mainFrame/trainWeb/trainClass/addExaminTask",
							function(data) {

								if (data["result"] == "success") {
									reloadTaskjqgrid();
									 
								} else {
									OpenMsgDlg(data["param"]);
								}
							},  
							{"id":data["id"],
								"classid":g_TaskClassId
							});
					
				});
				
			});
			 

			$("#editcourseTaskDlg_type").click(function() {
				OpenselectCommonTree(function(data) {

					$("#editcourseTaskDlg_typeid").val(data["id"]);
					$("#editcourseTaskDlg_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 2
				});

			});
			$('#editcourseTaskDlg_starttime').datepicker({
				autoclose : true,
				todayHighlight : true
			})

			$('#editcourseTaskDlg_endtime').datepicker({
				autoclose : true,
				todayHighlight : true
			})

			$("#query").click(function() {
				reload();
				
				 
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});

			$("#editcourseTaskDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 600,
								modal : true,
								appendTo : "form",
								resizable : true,
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {

												if (!$(
														".editcourseTaskDlg_needchck")
														.valid()) {
													return;
												}
												var param = {
													"name" : $(
															"#editcourseTaskDlg_name")
															.val(),
														
													"courseTaskid" : g_TaskClassId

												};
												if ($("#editcourseTaskDlg")
														.dialog("option",
																"title") == g_edit) {
													param["id"] = $(
															"#courseTaskTable")
															.jqGrid(
																	'getGridParam',
																	'selrow');
												}

									 
												PostRequest(
														"/mainFrame/trainWeb/Course/addorEditBlock",
														function(data) {

															if (data["result"] == "success") {
																reloadTaskjqgrid();
																$(
																		"#editcourseTaskDlg")
																		.dialog(
																				"close");
															} else {
																OpenMsgDlg(data["param"]);
															}
														}, param);
											}
										},
										{
											text : "<spring:message code='0000_cancle'/>",
											"class" : "btn btn-default btn-minier",
											click : function() {
												$(this).dialog("close");
											}
										} ],
								close : function() {
								}
							});
			$("#courseTaskTable")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/trainClass/queryTrainClassTask',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','no',
											'type', 'reallyid','name', 'mustdo', 'oper' ,'typecode']),
									"idcolumn" : "id"
								},
								colNames : ['id',
										'<spring:message code="4000_15"/>',
										'<spring:message code="4000_18"/>',
										'reallyid',
										'<spring:message code="4000_16"/>',
										'<spring:message code="4000_17"/>',
										'<spring:message code="4000_07"/>',
										'typecode'
										],
								colModel : [
										{
											name : 'id',
											width : 60,
											editable : true,hidden:true
										},
										{
											name : 'no',
											width : 100,
											editable : true,hidden:true
										},
										{
											name : 'type',
											width :200
										},{
											name : 'reallyid',
											width : 100,hidden:true
										},
										 
										
										
										{
											name : 'name',
											width : 200
										},
										{
											name : 'mustdo',
											width : 100,hidden:true
										},
										{
											name : 'oper',
											width : 200,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												var Fun = "onclick=openQuestionnarie(this)";
												var delFunc = "onclick=deleteQuestionForQuestionnarie(this)";
												var editFunc =null;
												var errorMgr="";
												if(rowObject[7] == "course")
													{
													editFunc =	"onclick=openCourseViewDlg(this)";	
													}
												else if(rowObject[7] == "examination")
													{
													editFunc =	"onclick=openExaminationViewDlg(this)";
													
														if(rowObject[7] == "examination"){
															errorMgr ="<button  title='"+ rowObject[4]+"' reallyid='"+ rowObject[3] +"' class='btn btn-primary btn-sm' " + "onclick=openMistakeSet(this)" + " rowid= '" + options.rowId + "'>"+getLanguage("auto_2288")+"</button>";
														}
													}
												
												
												
												return "	<div class='btn-group'>"
												 		+"<button  title='"+ rowObject[4]+"'  reallyid='"+ rowObject[3] +"' class='btn btn-primary btn-sm'  " + editFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2086")+"</button>"
												 		+ errorMgr
														+ "<button  type='button'  class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>";
											}
										},{
											name : 'typecode',
											width : 100 ,hidden:true
										},
										
										],
								viewrecords : true,
								rowNum : 30,
								 shrinkToFit: false,
								rowList : [ 30, 50,100 ],
								pager : $("#courseTaskTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										resizeTabelPageStyle("courseTaskTablenav");
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#courseTaskTable")
					.jqGrid(
							'navGrid',
							"#courseTaskTablenav",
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
								del : true,
								delfunc : function() {
									
									if(!!parseInt(sessionStorage.getItem("classPubState"))){			
									 	OpenMsgDlg(""+getLanguage("auto_1807")+"");
										 return false;
									    }
									var $jqgried = $("#courseTaskTable");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									var param = {
										"ids" : JSON.stringify(selectid),
										"ownerid" : g_TaskClassId
									};
									
									OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
									PostRequest(
											"/mainFrame/trainWeb/trainClass/deleteTask",
											function(data) {
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												reloadTaskjqgrid();
											}, param);
									},param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("courseTaskTable", "courseTaskTablenav");
			resizeGirdHeight("courseTaskTable",100);
			reload();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
			
			if(!IsNull(parent.resizePage3Pageframe))
				{
				parent.resizePage3Pageframe();
				}
		});
		
		function reloadTaskjqgrid() {
			$("#courseTaskTable").jqGrid('clearGridData');
			$("#courseTaskTable").jqGrid('appendPostData', {
				"id" : g_TaskClassId
			});
			$("#courseTaskTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function openMistakeSet(target){
			 //打开异常设置窗口
	      	openMistakeSetDlg(function(data){
	      				
	      			},{"id":$(target).attr("reallyid"),"type":"forExam"});

	 	}
	</script>
</body>
</html>
