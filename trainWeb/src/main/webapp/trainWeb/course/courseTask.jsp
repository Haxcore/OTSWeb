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
	.btn-group{
		display: flex !important;
		flex-wrap: wrap;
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
							<select id="filter_type"
								class="col-md-12   filter_cell"  >
								<option value="0"><spring:message code="4000_08"/> </option>
								<option value="taskblock"><spring:message code="taskblock"/> </option>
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
								<option value="trainPanoTask"><spring:message code="h_panoTrain"/></option>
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

			<button  type='button' class="btn btn-primary btn-sm" id="createBlock">
				<spring:message code="4000_32" />
			</button>
			<button  type='button' class="btn btn-primary btn-sm" id="addQuestion">
				<spring:message code="4000_33" />
			</button>
		 
			<button  type='button' class="btn btn-primary btn-sm" id="up">
				<spring:message code="auto_617"/>
			</button>
			
			<button  type='button' class="btn btn-primary btn-sm" id="down">
				<spring:message code="auto_618"/>
			</button>
			
		</div>

		<table id="courseTaskTable"></table>
		<div id="courseTaskTablenav"></div>
		<div id="editcourseTaskDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="4000_34" /></div>
				</div>
				<div class="inputCont">
					<input type="text"
						id="editcourseTaskDlg_name" name="editcourseTaskDlg_name"
						style="width: 100%"
						class="editcourseTaskDlg_cell  required editcourseTaskDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
						
						<input type="hidden" id="editcourseTaskDlg_id" class="editcourseTaskDlg_cell"/>
				</div>
			</div>
		</div>

		<div id="editcourseScoreDlg" style="display: none">
			<div class="inputWrapCom" style="padding-top: 20px;">
				<div  class="inputLabel" > 
					<div class="labelName"><spring:message code="auto_2517" /></div>
				</div>
				<div class="inputCont">
					<input type="text"
						id="editcourseScoreDlg_course_score" name="editcourseScoreDlg_course_score"
						style="width: 100%"
						class="editcourseScoreDlg_cell  required editcourseScoreDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />	
					<input type="hidden" id="editcourseScoreDlg_course_score_max" class="editcourseScoreDlg_cell " />
 				</div>
			</div>
		</div>
		
 </form>
	<script type="text/javascript">
		var g_initselect = [];
		var parentType = '';


		function openTask(target) {
			
			parent.AddItem("trainWeb/courseTask.jsp");
		}
		function verssionSelect(target) {
			var param={
				'url':"/mainFrame/trainWeb/Course/selectTask_Vession",
				"id" :$( target).attr("rowid"),
				"courseId":g_courseid
			}
			//打开版本选择窗口
			window.top.openSelecteTaskVession(function(data) {
				
				
				
			},param);
		}
		function copyTask(target){
			if(!!parseInt(sessionStorage.getItem("cPubState"))){
				window.top.OpenMsgDlg(""+getLanguage("h_notCopy")+"");
				return false;
			};
			var param = {
				"id" :$(target).attr("rowid"),
				"ownerid" : g_courseid,
				"type" :$(target).attr("rowtype"),
				"update":true
			};
			PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById",
				function(param) {

					param["update"]=true;
					param["courseId"]=g_courseid;
					if(param["type"] == 'examinationtask'){
							
						param["taskId"] = $( target).attr("rowid");
						param["courseId"] = g_courseid;
						
						window.top.OpenTaskExaminationDlg(function(data) {
							
							data["courseId"]=g_courseid;
							data["type"]=param["type"];
							data["taskId"] = $( target).attr("rowid");
							PostRequest("/mainFrame/trainWeb/copyCourseTask",
									function(data) {

										if (data["result"] == "success") {
											reloadTaskjqgrid();

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data);
						},param); //传入课程id
					}else if(param["type"] == 'otstraintask' || param["type"] == 'otstraintaskpractice'){

						if(param["type"] == 'otstraintaskpractice'){
							param["fromTaskType"] = "otsTrainPractice"
						}
						param["funcType"] = "copy"
						
						window.top.OpenOTSTrainDlg(function(data) {
											
							PostRequest("/mainFrame/trainWeb/copyCourseTask",
								function(data) {
									if (data["result"] == "success") {
										showConfirmCredit(data);
										reloadTaskjqgrid() 
									} else {
										window.top.OpenMsgDlg(data["param"]);
									}
							},data);
							
						},param);
						
					}

				}, param);
		
		}
		function editQuestionForTask(target){
			if(!!parseInt(sessionStorage.getItem("cPubState"))){
				
				window.top.OpenMsgDlg(""+getLanguage("auto_2031")+"");
				return false;
			};
			var param = {
				 
					"id" :$( target).attr("rowid"),
					"ownerid" : g_courseid,
					"type" :$( target).attr("rowtype"),
					"update":true
				};
			
			PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById",
					function(param) { 
					
					
					param["update"]=true;
					param["courseId"]=g_courseid;
					if(param["type"] == 'Questionnairetask'){
						 
						    param["taskId"] = $( target).attr("rowid");
							param["courseId"] = g_courseid;
							console.log(param);
							 
							window.top.OpenTaskQuestinnaireDlg(function(data) {

								//  if(param["hasLearn"]=="1"){
									 
								// 	 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
									 
								// 	 return;
								//  }
								 if(param["hasPublish"]=="1"){
									 
									 window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
									 
									 return;
								 }
								 
								 
								data["courseId"]=g_courseid;
								data["type"]=param["type"];
								data["taskId"] = $( target).attr("rowid");
							 	PostRequest("/mainFrame/trainWeb/Course/updateCourseTask",
										function(data) {

											if (data["result"] == "success") {

												showConfirmCredit(data);


												reloadTaskjqgrid();

											} else {
												window.top.OpenMsgDlg(data["param"]);
											}
										},data);
							 	
							},param); //传入课程id
					 }
					if(param["type"] == 'examinationtask'){
							
							param["taskId"] = $( target).attr("rowid");
							param["courseId"] = g_courseid;
							console.log(param);
							window.top.OpenTaskExaminationDlg(function(data) {
								
 								// if(param["hasLearn"]=="1"){
									 
								// 	 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
									 
								// 	 return;
								//  }
								 if(param["hasPublish"]=="1"){
									 
									 window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
									 
									 return;
								 }
								data["courseId"]=g_courseid;
								data["type"]=param["type"];
								data["taskId"] = $( target).attr("rowid");
							 	PostRequest("/mainFrame/trainWeb/Course/updateCourseTask",
										function(data) {

											if (data["result"] == "success") {

												showConfirmCredit(data);
												reloadTaskjqgrid();

											} else {
												window.top.OpenMsgDlg(data["param"]);
											}
										},data);
							 	
							},param); //传入课程id
					}else if(param["type"] =='taskblock'){//章节返回类型为null
							
							$("#editcourseTaskDlg_name").val(param["title"]);
							$("#editcourseTaskDlg_id").val(param["taskId"]);
							$("#editcourseTaskDlg").dialog("option", "title", g_edit);
							$("#editcourseTaskDlg").dialog("open");
							
							return;
					 
					}else if(param["type"] == 'videotask'){ 


							window.top.OpenTaskVideoDlg(function(data) {
								
	 							// if(param["hasLearn"]=="1"){
										 
								// 		 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
										 
								// 		 return;
								// }
								if(param["hasPublish"]=="1"){
									 
									 window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
									 
									 return;
								}
								data.append("courseid",g_courseid);
								data.append("id",$( target).attr("rowid"));
								 PostRequest("/mainFrame/trainWeb/Course/addVideoTask",
											function(data) {

						 				if (data["result"] == "success") {

											showConfirmCredit(data);

											reloadTaskjqgrid() 

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data,true,null,false,false);
								 
							},param
							);
							
							
							}
					else if(param["type"] == 'scormtask'){ 

						  	// if(param["hasLearn"]=="1"){
								 
							// 	 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
								 
							// 	 return;
							//  }
							 if(param["hasPublish"]=="1"){
								 
								 window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
								 
								 return;
							 }
						 	 window.top.OpenTaskDocDlg(function(data) {
									 data.append("taskId",$( target).attr("rowid"));
									 data.append("courseId",g_courseid);
						 			
						 			PostRequest("/mainFrame/trainWeb/Course/updateScormTask",
											function(data) {

						 				if (data["result"] == "success") {

											showConfirmCredit(data);
											reloadTaskjqgrid() 

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data,true,null,false,false);						 			
									 
								},param);
								
								
							}
					else if(param["type"] == 'wordtask'){ 
						
							window.top.OpenTaskWordDlg(function(data) {
						// if(param["hasLearn"]=="1"){
									
						// 		 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
									
						// 		 return;
						//  }
							if(param["hasPublish"]=="1"){
								
								window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
								
								return;
							}
							
						data.append("courseid",g_courseid);
						data.append("id",$( target).attr("rowid"));
						data.append("type",param["type"]);
							PostRequest("/mainFrame/trainWeb/Course/addWordTask",
									function(data) {

								if (data["result"] == "success") {
									
									showConfirmCredit(data);

									reloadTaskjqgrid() 
									

								} else {
									window.top.OpenMsgDlg(data["param"]);
								}
							},data,true,null,false,false);									 
							},param);
						}
					else if(param["type"] == 'offlinetask'){//线下任务

						param["taskId"] = $( target).attr("rowid");
						param["courseId"] = g_courseid;
						//param["teachers"]=JSON.parse(param["teachers"]);
						window.top.openTaskModalDlg(function(data) {
							
							if(param["hasPublish"]=="1"){
								
								window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
								
								return;
							}

							data=JSON.parse(data);
							data["courseId"]=g_courseid;
							data["teachers"]=JSON.stringify(data["teachers"]);
							data["refTask"]=JSON.stringify(data["refTask"]);
							PostRequest("/mainFrame/trainWeb/Course/addOfflineTask",
									function(data) {

										if (data["result"] == "success") {
											showConfirmCredit(data);
											reloadTaskjqgrid();

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data);
						},param);
					}
					else if(param["type"] == 'virtualtask'){
						
						param["taskId"] = $( target).attr("rowid");
						param["courseId"] = g_courseid;

						window.top.openVirtualTask(function(data) {
							
						// if(param["hasLearn"]=="1"){
									
						// 		 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
									
						// 		 return;
						// 	 }
							if(param["hasPublish"]=="1"){
								
								window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
								
								return;
							}

							data=JSON.parse(data);
							data["courseId"]=g_courseid;
							PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateVirtualTask",
									function(data) {

										if (data["result"] == "success") {
											showConfirmCredit(data);
											reloadTaskjqgrid();

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data);
						},param);
					}
					else if(param["type"] == 'simtraintask'){//仿真实训
						
						//读取试卷列表
						PostRequest("/mainFrame/trainWeb/getAllExamTask", function(data){
							if(!IsNull(data["result"])){
								window.top.OpenMsgDlg(data["param"]);
								return;
							}
							var plist=data["data"];
							if(plist.length>0){
								
								for(var i=0; i<plist.length;i++)
								{
									var ti=plist[i];
									var json={"id":ti.id,"name":ti.name };
									param["paperList"].push(json);
								}
								window.top.OpenSimTrainTaskDlg(function(data) {
									// if(data["hasLearn"]=="1"){
											
									// 	 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
											
									// 	 return;
									//  }
										if(data["hasPublish"]=="1"){
											
											window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
											
											return;
										}
									data["courseId"]=g_courseid;
									var param=data;
									//调用远程接口发布考试
									PostRequest("/mainFrame/trainWeb/saveOrUpdateSimTrainTask",
										function(data) {

											if (data["result"] == "success") {
												showConfirmCredit(data);
												reloadTaskjqgrid();

											} else {
												window.top.OpenMsgDlg(data["param"]);
											}
										},param);
									
								},param);//传入课程id
							}else{
								
								window.top.OpenMsgDlg(""+getLanguage("auto_2208")+"");
							}

							
						},{"courseId":g_courseid});
						
					}
					else if(param["type"] == 'execisetask'){//练习
						
						//打开练习修改表单
						window.top.OpenTaskExeciseDlg(function(data) {
							// if(param["hasLearn"]=="1"){
									
							// 	 window.top.OpenMsgDlg(""+getLanguage("auto_2206")+"");
									
							// 	 return;
							//  }
							if(param["hasPublish"]=="1"){
									
									window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
									
									return;
							}
							data["id"]=g_courseid;
							data["taskId"] = $( target).attr("rowid");

							PostRequest("/mainFrame/trainWeb/saveOrUpdateExeciseTask",
									function(data) {

										if (data["result"] == "success") {
											showConfirmCredit(data);
											reloadTaskjqgrid();

										} else {
											window.top.OpenMsgDlg(data["param"]);
										}
									},data);
						},param); //传入课程id
					}
					else if(param["type"] == 'otstraintask' || param["type"] == 'otstraintaskpractice'){//OTS培训
						
						if(param["type"] == 'otstraintaskpractice'){
							param["fromTaskType"] = 'otsTrainPractice'
						}

						window.top.OpenOTSTrainDlg(function(data) {

							if(param["hasPublish"]=="1"){
								window.top.OpenMsgDlg(""+getLanguage("auto_2207")+"");
								return;
							}
							data["taskId"] = $( target).attr("rowid");

							PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateOTSTrainTask",
								function(data) {
									if (data["result"] == "success") {
										showConfirmCredit(data);
										reloadTaskjqgrid() 
									} else {
										window.top.OpenMsgDlg(data["param"]);
									}
							},data);
							
						},param);

					}else if(param["type"] == 'trainPanoTask'){
						let paramData = {
							courseId: GetRequest()["id"],
							taskId : $(target).attr("rowid"),
						}
						window.top.OpenPanoTrainDlg(function(data) {
							reloadTaskjqgrid()
						},{...paramData, ...param})
					}
			
				}, param);
			
			
		}	
		function changePanoTrain(target){
			if(!!parseInt(sessionStorage.getItem("cPubState"))){
				
				window.top.OpenMsgDlg(""+getLanguage("h_notConfigured")+"");
				return false;
			};
			var param = {
				 
				 "id" :$( target).attr("rowid"),
				 "ownerid" : g_courseid,
				 "type" :$( target).attr("rowtype"),
				 "update":true
			 };
		 
		 	PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById",
				function(param) { 
					param["update"]=true;
                    param["courseId"]=g_courseid;
					if(param["type"] == 'trainPanoTask'){

						if(param.hasMember){
						    let isJsp = 'addItem_'+param.hasMember
							OpenConfirmDlg(getLanguage('x_0421'), function(resp){
								if(resp != 'cancle'){
									parent.AddItem("trainPractice/index.html#/trainManage/"+param.panoramicTrainid+"/panoTrain/"+isJsp, ""+param.panoramicTrainName+"" , false);
								}
							}, {})
						}else if(param.hasSGRecord){
                            let isJsp = 'addItem_'+param.hasSGRecord
							OpenConfirmDlg(getLanguage('x_0422'), function(resp){
								if(resp != 'cancle'){
									parent.AddItem("trainPractice/index.html#/trainManage/"+param.panoramicTrainid+"/panoTrain/"+isJsp, ""+param.panoramicTrainName+"" , false);
								}
							}, {})
						}else{
                            let isJsp = 'addItem_false'
							parent.AddItem("trainPractice/index.html#/trainManage/"+param.panoramicTrainid+"/panoTrain/"+isJsp, ""+param.panoramicTrainName+"" , false);
						}

					}
				}, param);
		}	
		function deleteQuestionForTask(target)
		{
			if(!!parseInt(sessionStorage.getItem("cPubState"))){
				
				window.top.OpenMsgDlg(""+getLanguage("auto_2209")+"");
				return false;
			};
			var ids = [];
	 
			var param = {				 
					"ids" : "["+ JSON.stringify( $( target).attr("rowid")) +"]",					
					"ownerid" : g_courseid
				};

			window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
				
				PostRequest(
						"/mainFrame/trainWeb/course/deleteTask",
						function(data) {

							if (data["result"] == "success") {
								reloadTaskjqgrid();

							} else {
								window.top.OpenMsgDlg(data["param"]);
							}
						}, param);
				
			}, param);
				
				
				return;
        }
        
        function synPanoTrainScore(target)
		{
			var ids = [];
			var param = {
				"taskid" : $( target).attr("rowid"),
				"courseid" : g_courseid
			};
			PostRequest("/mainFrame/trainWeb/Course/synCoursePanoTask",
			function(data) {
				if (data["result"] == "success") {
					window.top.OpenMsgDlg(getLanguage('x_0423'));
				}
			}, param);
		 	return;
        }
		function previewPanoTrain(target){
			var param = {
				 "id" :$( target).attr("rowid"),
				 "ownerid" : g_courseid,
				 "type" :$( target).attr("rowtype"),
				 "update":true
			};
			PostRequest("/mainFrame/trainWeb/Course/queryTaskInfoById", function(res){
				console.log(res);
				PostRequest("/mainFrame/trainPano/panoPractice/checkPanoPractice", function(param){
                    let list = JSON.parse(param.data.panoScenes);
					if(list.length>0){
						let createTime = ''
						let num = 0
						for(let i=0;i<list.length;i++){
							let panoNodes = JSON.parse(list[i].panoNodes)
							for(let j=0;j<panoNodes.length;j++){
								if(!panoNodes[j].valve){
									if(createTime == '' || panoNodes[j].createTime<createTime){
										createTime = panoNodes[j].createTime
										num = i
									}
								}
							}
						}
						let nodeId = list[num].id
						let url = 'trainPractice/index.html#/pano/'+nodeId+'/'+res.panoramicTrainid+'/preview/preview'
						parent.AddItem(url, ""+getLanguage("h_scenarioDetail")+"" , false)	
					}else{
						window.top.OpenMsgDlg(""+getLanguage("h_donthaveSane")+"")
					}
				}, {id: res.panoramicTrainid})
			}, param)
			
		}
		
        

		var g_courseid = null;
		g_docReady = (function() {
			g_courseid=GetRequest()["id"];
			parentType = GetRequest()["fromtype"];


			$.validator.addMethod("course_score_judge", function (value, element) {

				var score = $('#editcourseScoreDlg_course_score').val();

				if (IsNull(score)) {
					return true;
				}
				//var regnum="^[1-9]//d*.//d*[0.d*[1-9]//d*$]";
				var regnum = "^\\d+(\\.\\d+)?$";
				return new RegExp(regnum).test(score);
			},
				"<spring:message code='4000_editQuestionnaireDlg_score_invalid'/>");
			$('#editcourseScoreDlg_course_score').rules("add", {
				course_score_judge: true
			});



			$("#up").click(function(){
	          if(!!parseInt(sessionStorage.getItem("cPubState"))){			
					window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
				};
				var allIds= $("#courseTaskTable").jqGrid('getDataIDs');
				var ids = $("#courseTaskTable").jqGrid('getGridParam', 'selarrrow');
				//根据所有行的allIds修改可能乱序ids的顺序
				ids=orderSelarrrow(allIds,ids);
				
				if(ids.length > 0)
					{
					var param = {"id": g_courseid,
							"taksids":JSON.stringify(ids),
							"dir":"up"
							};				
					var postParm={
							src:"/mainFrame/trainWeb/Course/moveTask",
							callback:function(data) {
								reloadTaskjqgrid();
						 		g_initselect = ids;
							},
							data:param
					};
					PostRequestPlugin(postParm);			 		

					}
			});
			$("#down").click(function(){
	          if(!!parseInt(sessionStorage.getItem("cPubState"))){			
					window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
				};
				var allIds= $("#courseTaskTable").jqGrid('getDataIDs');
				var ids = $("#courseTaskTable").jqGrid('getGridParam', 'selarrrow');
				ids=orderSelarrrow(allIds,ids);
				
				if(ids.length > 0)
				{
					var param = {"id": g_courseid,
							"taksids":JSON.stringify(ids),
							"dir":"down"
							};
					var postParm={
							src:"/mainFrame/trainWeb/Course/moveTask",
							callback:function(data) {
								reloadTaskjqgrid();
						 		g_initselect = ids;
							},
							data:param
					};
					PostRequestPlugin(postParm);					 	
				 	
					}
					
				
				 
			});
			$("#createBlock").click(function() {

				if(!!parseInt(sessionStorage.getItem("cPubState"))){
					
					window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
				};
				
				$(".editcourseTaskDlg_cell").val("");
				$("#editcourseTaskDlg").dialog("option", "title", g_add);
				$("#editcourseTaskDlg").dialog("open");

			});
			//课程任务添加
			$.contextMenu({
						trigger : 'left', 
						selector : '#addQuestion',
						build : function($trigger, e) {

							if(!!parseInt(sessionStorage.getItem("cPubState"))){
								
								window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
								return false;
							};
							var itemsAry = {};
							itemsAry["_1"] = {//scorm课件
								name : "SCORM"+getLanguage("z_0008")+"",
								icon : ""
							};
							itemsAry["_2"] = {//视频
									name : ""+getLanguage("videotask")+"",
									icon : ""
								};
							itemsAry["_3"] = {//考试
									name : ""+getLanguage("z_0009")+"",
									icon : ""
								};
							itemsAry["_4"] = {//文档
									name : ""+getLanguage("z_0010")+"",
									icon : ""
								};
							itemsAry["_5"] = {//问卷
								name : ""+getLanguage("4000_00")+"",
								icon : ""
							};

							itemsAry["_6"] = {//线下任务
									name : ""+getLanguage("offlinetask")+"",
									icon : ""
								};
							itemsAry["_7"] = {//半实物仿真
									name : ""+getLanguage("virtualtask")+"",
									icon : ""
								};
							itemsAry["_8"] = {//仿真实训
									name : ""+getLanguage("simtraintask")+"",
									icon : ""
								};
							itemsAry["_9"] = {//练习
									name : ""+getLanguage("execisetask")+"",
									icon : ""
								};
							// itemsAry["_10"] = {//练习
							// 	name : "OTS考试",
							// 	icon : ""
							// };
							itemsAry["_11"] = {//OTS培训
									name : getLanguage("otstraintask"),
									icon : ""
								};
							itemsAry["_12"] = {//OTS培训练习
								name : ""+getLanguage("otstraintaskpractice")+"",
								icon : ""
							};
							itemsAry["_13"] = {//360全景培训
								name : ""+ getLanguage("h_panoTrain")+"",
								icon : ""
							}

							return {
								callback : function(key, options) {
									
									var paramData={"courseId":g_courseid}
									
									if (key == "_2") {/* 视频*/
										window.top.OpenTaskVideoDlg(function(data) {
											data.append("courseid",g_courseid)
											PostRequest("/mainFrame/trainWeb/Course/addVideoTask",
													function(data) {

								 				if (data["result"] == "success") {
													reloadTaskjqgrid() 

												} else {
													window.top.OpenMsgDlg(data["param"]);
												}
											},data,true,null,false,false);
											
										},paramData);
										
									}/* 视频*/
									if (key == "_1") {/* scorm课件*/

										window.top.OpenTaskDocDlg(function(data) {
											data.append("courseid",g_courseid)
								 			
								 			PostRequest("/mainFrame/trainWeb/Course/addDocTask",
													function(data) {

								 				if (data["result"] == "success") {
													reloadTaskjqgrid() 

												} else {
													window.top.OpenMsgDlg(data["param"]);
												}
											},data,true,null,false,false);												 
										 

										},paramData);
									}/* scorm课件*/
									if (key == "_3") { /* 考试 */

										window.top.OpenTaskExaminationDlg(function(data) {

											 
											data["id"]=g_courseid;

										 	PostRequest("/mainFrame/trainWeb/Course/addExaminationTask",
													function(data) {

														if (data["result"] == "success") {
															reloadTaskjqgrid();

														} else {
															window.top.OpenMsgDlg(data["param"]);
														}
													},data);
										},{"courseId":g_courseid}); //传入课程id
									} 
									if (key == "_5") { /* 问卷 */

										window.top.OpenTaskQuestinnaireDlg(function(data) {

											 
											data["id"]=g_courseid;

										 	PostRequest("/mainFrame/trainWeb/Course/addQuestionnaireTask",
													function(data) {

														if (data["result"] == "success") {
															reloadTaskjqgrid();

														} else {
															window.top.OpenMsgDlg(data["param"]);
														}
													},data);
													
										},{"courseId":g_courseid}); //传入课程id
									} 
									if (key == "_4") { /* 文档 */

										window.top.OpenTaskWordDlg(function(data) {
											
											data.append("courseid",g_courseid);
											 PostRequest("/mainFrame/trainWeb/Course/addWordTask",
														function(data) {

									 				if (data["result"] == "success") {
														reloadTaskjqgrid() 

													} else {
														window.top.OpenMsgDlg(data["param"]);
													}
												},data,true,null,false,false);
											
										},paramData);//传入课程id
									}/* 文档 */
									if (key == "_6") { /* 线下任务 */
										paramData["url"]="/mainFrame/trainWeb/course/control/addOfflineTask.jsp";
										//查询所有的教师集合
									 	PostRequest("/mainFrame/trainWeb/Course/queryCourseTeachers",
												function(data0) {
									 					param={tTime:0,weight:0,'refTask':{id:"",name:""},"mustDone":true,"id":"","name":"","allScore":"","passRate":"","profile":"","startTime":"","endTime":"","trainRequirements":"","finishType":"1","rate":"0","markMode":"1"};
									 					param = Object.assign(data0,param );
														window.top.openTaskModalDlg(function(data) {
															data=JSON.parse(data);
															data["courseId"]=g_courseid;
															data["teachers"]=JSON.stringify(data["teachers"]);
															data.refTask=JSON.stringify(data.refTask)
														 	PostRequest("/mainFrame/trainWeb/Course/addOfflineTask",
																	function(data) {
																		if (data["result"] == "success") {
																			reloadTaskjqgrid();
																		} else {
																			window.top.OpenMsgDlg(data["param"]);
																		}
																	},data);
														},param);//传入课程id

												},paramData);
									}/* 线下任务 */
									
									/*半实物仿真 */
									else if (key == "_7") { /* 半实物仿真 */
										window.top.openVirtualTask(function(data) {
											data=JSON.parse(data);
											data["courseId"]=g_courseid;
										 	PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateVirtualTask",
													function(data) {

														if (data["result"] == "success") {
															reloadTaskjqgrid();

														} else {
															window.top.OpenMsgDlg(data["param"]);
														}
													},data);
										});//传入课程id
									}/* 半实物仿真 */
									else if (key == "_8") { /*仿真实训 */
										//读取试卷列表
										// ShowLoading();

										PostRequest("/mainFrame/trainWeb/getAllExamTask", function(data){
											HidenLoading();
											if(!IsNull(data["result"])){
												window.top.OpenMsgDlg(data["param"]);
												return;
											}
											var plist=data["data"];
											if(plist.length>0){
												
												var simTrainParam={"mustDone":true,"passRate":60,"id":"","title":"","profile":"","examinationTime":5,"paperList":[],"finishType":"1","trainRequirements":""};
												for(var i=0; i<plist.length;i++)
												{
													var ti=plist[i];
													var json={"id":ti.id,"name":ti.name };
													simTrainParam["paperList"].push(json);
												}
												window.top.OpenSimTrainTaskDlg(function(data) {
													data["courseId"]=g_courseid;
													var param=data;
													//调用远程接口发布考试
													PostRequest("/mainFrame/trainWeb/saveOrUpdateSimTrainTask",
														function(data) {

															if (data["result"] == "success") {
																reloadTaskjqgrid();

															} else {
																window.top.OpenMsgDlg(data["param"]);
															}
														},param);
												 
												},simTrainParam);//传入课程id
											}else{
												
												window.top.OpenMsgDlg(""+getLanguage("auto_2208")+"");
											}

											
										},{"courseId":g_courseid});

									}/* 仿真实训 */
									else if (key == "_9") { /*练习 */
										//每次调用重新读取试卷
										PostRequest("/mainFrame/trainWeb/Course/selectPapers", function(data){
											var tilist=data["child"];
											var execiseParam={"mustDone":false,"id":"","title":"","profile":"","needsign":"0","paperList":[],"finishType":"1","trainRequirements":"","state":"0"};
											//试卷数量为0则不可创建
											if(tilist.length>0){
												for(var i=0; i<tilist.length;i++)
												{
													var ti=tilist[i];
													var json={"id":ti.id,"name":ti.name };
													execiseParam["paperList"].push(json);
												}
												//打开练习创建表单
												window.top.OpenTaskExeciseDlg(function(data) {
													data["id"]=g_courseid;
													data["examType"]="execise";
												 	PostRequest("/mainFrame/trainWeb/saveOrUpdateExeciseTask",
															function(data) {

																if (data["result"] == "success") {
																	reloadTaskjqgrid();

																} else {
																	window.top.OpenMsgDlg(data["param"]);
																}
															},data);
												},execiseParam); //传入课程id
											}else{
												
												window.top.OpenMsgDlg(""+getLanguage("auto_2210")+"");
											}

											
										},{"courseId":g_courseid});
									}/* 练习*/
									else if (key == "_10") { //OTS考试
										//读取云培训主机列表
										PostRequest("/mainFrame/Remote/selRemoteNode", function(remode_data){
											window.top.OpenTaskOTSExamDlg(function(callback_data) {
												callback_data.courseid=g_courseid;
												callback_data.token=sGet("token");
												PostRequest("/mainFrame/trainWeb/Course/addTask",
														function (data) {

														if (data["result"] == "success") {
															reloadTaskjqgrid()

														} else {
															window.top.OpenMsgDlg(data["param"]);
														}
													}, {data:JSON.stringify(callback_data)});
												
											},{...paramData,...remode_data});
										});
									}/* OTS考试*/
									else if (key == "_11" || key == "_12") { /* OTS培训*/
										let fromTaskType = key === "_12" ?'otsTrainPractice':''
										window.top.OpenOTSTrainDlg(function(data) {
											
											PostRequest("/mainFrame/trainWeb/Course/saveOrUpdateOTSTrainTask ",
												function(data) {
													if (data["result"] == "success") {
														showConfirmCredit(data);
														reloadTaskjqgrid() 
													} else {
														window.top.OpenMsgDlg(data["param"]);
													}
											},data);
											
										},{...paramData,fromTaskType});
									}/* OTS培训*/
									else if(key == '_13'){
										paramData.taskId = null
										window.top.OpenPanoTrainDlg(function(data) {
											reloadTaskjqgrid()
										},{...paramData})
									}
								},
								items : itemsAry

							};
						}
					});

			$("#editcourseTaskDlg_type").click(function() {
				window.top.OpenselectCommonTree(function(data) {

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
				var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val()
				};
				$('#courseTaskTable').jqGrid("clearGridData");
				$("#courseTaskTable").jqGrid('appendPostData', param);
				$("#courseTaskTable").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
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
														
													"courseTaskid" : g_courseid

												};
												if ($("#editcourseTaskDlg")
														.dialog("option",
																"title") == g_edit) {
													param["id"] =  $("#editcourseTaskDlg_id").val()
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
																window.top.OpenMsgDlg(data["param"]);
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
								url : '/mainFrame/trainWeb/Course/queryTask',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								autowidth:true,
								shrinkToFit:true,
								// width : $("html").width(),
								postData : {
									"querycolumn" : JSON.stringify([ 'id','no',
											'type','typetext', 'name', 'finishType','startTime','endTime','mustdo','weight','trainRequire','profile','project','km','hmi','oper' ]),
									"idcolumn" : "id"
								},
								colNames : ['id',
										'<spring:message code="4000_15"/>',
										'<spring:message code="4000_18"/>',
										'<spring:message code="4000_18"/>',
										'<spring:message code="4000_16"/>',

										'<spring:message code="auto_2211"/>',
										'<spring:message code="0000_starttime"/>',
										'<spring:message code="0000_endtime"/>',
										
										'<spring:message code="auto_2047"/>',
										'<spring:message code="z_0268"/>',
										'<spring:message code="z_0257"/>',
										'<spring:message code="auto_2052"/>',
										'<spring:message code="4000_07"/>' ],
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
											classes: "tomit",
											width : 100,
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
											classes: "tomit",
											width : 100,
										},
										{
											name : 'trainRequire',
											formatter: "select", 
											width : 250,
											editoptions: { value: "1:"+getLanguage("z_0258")+";2:"+getLanguage("z_0259")+";3:"+getLanguage("z_0260")+";4:"+getLanguage("z_0261")+"" }, 
										},
										{
											name : 'profile',
											classes: "tomit",
											width : 150,hidden:true,
										},	
										{
											name : 'oper',
											width : 500,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												
												
												var Fun = "onclick=openTask(this)";
												var delFunc = "onclick=deleteQuestionForTask(this)";
												var editFunc = "onclick=editQuestionForTask(this)";
												var verssionSelect="onclick=verssionSelect(this)";
												var scoreRank="onclick=scoreRankCheck(this)";
												var otherScoreRank="onclick=otherScoreRankCheck(this)";
												var copyTask="onclick=copyTask(this)";
												var mistakeApply="onclick=openMistakeSet(this)";
												var scoreDetail="onclick=openScoreDetail(this)";
												var trainManager="onclick=openTrainMgr(this)";
                                                var panoTrainManager="onclick=synPanoTrainScore(this)";
                                                var previewPano= "onclick=previewPanoTrain(this)"
												var changePano = "onclick=changePanoTrain(this)"
												return "	<div class='btn-group'>"
												//+"<button  class='btn btn-primary btn-sm'  " + Fun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"
														+ "<button  type='button'  class='btn btn-primary btn-sm'  rowtype='"+ rowObject[2]  +"' " + editFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_edit")+"</button>"
														+ "<button  type='button'  class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
														+ ((rowObject[2] =="scormtask" ||
																rowObject[2] =="videotask" ||
																rowObject[2] =="wordtask" 
																
														)?("<button  type='button'  class='btn btn-primary btn-sm'  " + verssionSelect + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2085")+"</button>"):"")
														+ ((rowObject[2] =="simtraintask")
																?("<button  type='button'  class='btn btn-primary btn-sm' rowtype='"+ rowObject[2]  +"' " + otherScoreRank + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2212")+"</button>"):"")
														+ ((rowObject[2] =="examinationtask")
																?("<button  type='button'  class='btn btn-primary btn-sm'  " + scoreRank + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2212")+"</button>")
																 +("<button  type='button'  class='btn btn-primary btn-sm'  " + mistakeApply + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2213")+"</button>")
																 +("<button  type='button'  class='btn btn-primary btn-sm'  " + copyTask + " rowid= '" + options.rowId + "' >"+getLanguage("auto_699")+"</button>"):"")
														+ ((rowObject[2] =="otstraintask" || rowObject[2] =="otstraintaskpractice")
																?("<button  type='button'  class='btn btn-primary btn-sm'  " + "project='"+rowObject[12]+"'km='"+rowObject[13]+"'"+scoreDetail + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2212")+"</button>")
																 +("<button  type='button'  class='btn btn-primary btn-sm'  " + "project='"+rowObject[12]+"'km='"+rowObject[13]+"'hmi='"+rowObject[14]+"'"+trainManager + " rowid= '" + options.rowId + "' >"+getLanguage("2001_3")+"</button>")
                                                                 +("<button  type='button'  class='btn btn-primary btn-sm'  " + copyTask + " rowid= '" + options.rowId + "' >"+getLanguage("auto_699")+"</button>"):"")
                                                        // + ((rowObject[2] =="trainPanoTask")
														// 		?("<button  type='button'  class='btn btn-primary btn-sm'  " + panoTrainManager + " rowid= '" + options.rowId + "' >"+getLanguage("z_0508")+"</button>"):"")
														+ ((rowObject[2] =="trainPanoTask")
																?("<button  type='button'  class='btn btn-primary btn-sm'  " + previewPano + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"):"")
														+ ((rowObject[2] =="trainPanoTask")
																?("<button  type='button'  class='btn btn-primary btn-sm'  " + changePano + " rowid= '" + options.rowId + "' >"+getLanguage("h_changePano")+"</button>"):"")
                                                                 
														+"</div>";
											}
										}, ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 60,100 ],
								pager : $("#courseTaskTablenav"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
									if(g_initselect.length > 0){ 
									    $.each(g_initselect, function(i,v){
							 				$( "#courseTaskTable" ).jqGrid("setSelection", v,true);	
							 		    });
									    g_initselect = [];
									}
									window.parent.resizePage3Pageframe && window.parent.resizePage3Pageframe();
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
									if(!!parseInt(sessionStorage.getItem("cPubState"))){
										
										window.top.OpenMsgDlg(""+getLanguage("auto_1807")+"");
										return false;
									};
									
									var $jqgried = $("#courseTaskTable");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									formatJqGridPage($jqgried);
									var param = {
										"ids" : JSON.stringify(selectid),
										"ownerid" : g_courseid
									};
									
									window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
									PostRequest(
											"/mainFrame/trainWeb/course/deleteTask",
											function(data) {
												if (data["result"] == 'Failed') {
													window.top.OpenMsgDlg(data["param"]);
												}
												reloadTaskjqgrid();
											}, param);
									},param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			
			$("#editcourseScoreDlg")
				.dialog(
					{
						closeText: "" + getLanguage("0000_close") + "",
						autoOpen: false,
						width: 600,
						modal: true,
						appendTo: "form",
						resizable: true,
						//show: 'fade',
						////hide: 'fade',
						title: getLanguage("z_0455"),
						buttons: [
							{
								text: "<spring:message code='0000_ok'/>",
								"class": "btn btn-primary btn-minier",
								click: function () {

									if (!$(".editcourseScoreDlg_needchck").valid()) {
										return;
									}

									var score =$("#editcourseScoreDlg_course_score").val();

									var max_score =$("#editcourseScoreDlg_course_score_max").val();

									if(parseFloat(score) > parseFloat(max_score) ){

										window.top.OpenMsgDlg(getLanguage("z_0456")+":"+max_score);

										return;
									}
									
									 

									var param = {
										"score":score ,
										"courseid": g_courseid,
									};
									 
									PostRequest(
										"/mainFrame/trainWeb/Course/updateCourseScore",
										function (data) {

											if (data["result"] == "success") {
 												$("#editcourseScoreDlg").dialog("close");
											} else {
												window.top.OpenMsgDlg(data["param"]);
											}
										}, param);
								}
							},
							{
								text: "<spring:message code='0000_cancle'/>",
								"class": "btn btn-default btn-minier",
								click: function () {
									$(this).dialog("close");
								}
							}],
						close: function () {
						}
					});

					
			
			if(!parentType){
				setJqgridWidthAutoAttr("courseTaskTable", "courseTaskTablenav");
				resizeGirdHeight("courseTaskTable",100);
			}else{
				let clientWidth = document.documentElement.clientWidth
				let clientHeight = document.documentElement.clientHeight
				console.log('clientWidth,clientHeight',clientWidth,clientHeight);
				$("#courseTaskTable").setGridWidth(clientWidth-30);
				$("#courseTaskTable").setGridHeight(clientHeight/1.4);
			}
			
			reloadTaskjqgrid();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
		});
	 	function scoreRankCheck(target){
	 		
	 		window.top.openMoreScoreRank(function(data){},
	 				{"id":g_courseid,"type":"forCourse","taskId":$( target).attr("rowid")})
	 	}
		function otherScoreRankCheck(target){
	 		
			openOtherScoreDlg(function(data){},
	 				{"id":g_courseid,"type":$( target).attr("rowtype"),"taskId":$( target).attr("rowid")})
		}

		function openScoreDetail(target) {
			let url = '/mainFrame/trainWeb/Course/queryOTSTrainScoreDetail'
			let	type = 'type_scoreDetail'
			let	postData = {
				querycolumn: JSON.stringify(['eid','oper','start','end','ename','code','stationNo','km','project','examno','totalScore','score','pecent','answerid']),
				idcolumn: "eid",
				ename:'',
				sidx: "start",
				sord: 'desc',
				taskid:$( target).attr("rowid"),
				project:$( target).attr("project"),
				km:$( target).attr("km"),
			}
			let	labelList=[
				{label:'<spring:message code="4000_07" />'},//操作
				{label:'<spring:message code="0000_starttime" />',width:150},//开始时间
				{label:'<spring:message code="0000_endtime" />',width:150},//结束时间
				{label:'<spring:message code="3000_35" />'},//姓名
				{label:'<spring:message code="2001_17" />'},//学号
				{label:'<spring:message code="2001_18" />'},//站号
				{label:'<spring:message code="2001_19" />'},//考试科目
				{label:'<spring:message code="2001_20" />'},//工程名
				{label:'<spring:message code="2001_22" />',width:150},//场次
				{label:'<spring:message code="auto_1170" />'},//总分
				{label:'<spring:message code="2001_21" />'},//成绩
				{label:'<spring:message code="auto_2759" />'},//百分比成绩
								
			]
			let filterLbale = [{label:getLanguage('auto_2201'),key:'ename'}]
			
			InitselectTableControl(function (data) {

			},url, type , postData, labelList,filterLbale,'<spring:message code="auto_2212" />',false)

		}
		function openTrainMgr(target) {
			console.log('培训管理',target);
			OpenOTSTrainMgrDlg( function () {
				reloadTaskjqgrid();
			},{ 
				courseid: g_courseid, 
				taskid:$(target).attr("rowid"),
				project:$(target).attr("project"),
				km:$(target).attr("km"),
				hmi:$(target).attr("hmi"),
			}
		)}
		
	 	function openMistakeSet(target){
			 //打开异常设置窗口
   			window.top.openMistakeSetDlg(function(data){
   				
   			},{"id":$(target).attr("rowid"),"type":"forCourse"});


			 
	  }
		function reloadTaskjqgrid() {
			//$("#courseTaskTable").jqGrid('clearGridData');
			$("#courseTaskTable").jqGrid('appendPostData', {
				"id" : g_courseid
			});
			$("#courseTaskTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function resizeGirdPageHeight() {
			resizeGirdHeight("courseTaskTable", 0);
			$("#courseTaskTable").setGridWidth($("html").width() - 10);
		}
		function refreshData(){
			
			reloadTaskjqgrid();
		}


		//判断是否需要修改课程学分
		function showConfirmCredit(data){
			if(data["param"] == "true"){//需要更新学分										
			window.top.OpenConfirmDlg(getLanguage("z_0457"), function (param) {

				$(".editcourseScoreDlg_cell").val("");
				PostRequest("/mainFrame/trainWeb/Course/queryCourseScore",
					function (data) {
						
						var orginScore=data["param"];
						orginScore = orginScore === "0.0" ? "0": orginScore;
						$("#editcourseScoreDlg_course_score").val(orginScore );
						$("#editcourseScoreDlg_course_score_max").val(orginScore);
						$("#editcourseScoreDlg").dialog("open");
					},{"courseId": g_courseid});



			}, null);
			}
		}

	</script>
</body>
</html>
