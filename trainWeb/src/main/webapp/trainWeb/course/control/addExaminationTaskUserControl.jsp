<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>


<style>
	.TaskExaminationDlg_time{
		padding-bottom: 15px;
	}
	.TaskExaminationDlg_time label.error {
		position: absolute;
		left: 0px;
		bottom: -9px;
	}
	.ui-accordion .ui-accordion-content {
		height: 400px !important;
		overflow: visible !important;
	}
</style>
<div id="TaskExaminationDlg" style="display: none">
	<form enctype="multipart/form-data" class="formTable">
		<div id="Setting">
			<h3 id="normalSetting">
				<spring:message code='x_0303'/>
			</h3>
			<div>
				<div class ="container-fluid">
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4">
								<spring:message code="auto_2040"/>:
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8">
								<input required type="text" id="TaskExaminationDlg_name" name="TaskExaminationDlg_name" style="width:100%"
								class="form-group TaskExaminationDlg_needcheck TaskExaminationDlg_cell required" />
							</div>
						</div>
						<div class="col-md-6" id="unCourseSimplePaper">
							<div class="col-md-4">
								<spring:message code="auto_2041"/>:
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8">
								<select required id="TaskExaminationDlg_fromType" style="width:100%"
									class="form-group TaskExaminationDlg_cell">
									<!-- 试卷列表 -->
								</select>
							</div>
						</div>
					</div>
					<div class="row" id="courseSimplePaper" style="display: none;">
						<div class="col-md-6">
							<div class="col-md-4">
								<spring:message code='x_0304'/>:
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8">
								<select required name="simplePaperType" id="simplePaperType"  class="form-group TaskExaminationDlg_needcheck TaskExaminationDlg_cell required" style="width:100%">
									<option value="0" selected><spring:message code='x_0305'/></option>
									<option value="1"><spring:message code='x_0306'/></option>
								</select>
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4">
								<spring:message code="auto_2041"/>:
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8">
								<input readonly type="text" id="TaskExaminationDlg_paper" name="TaskExaminationDlg_paper"  class="TaskExaminationDlg_cell" />
								<input type="hidden" id="TaskExaminationDlg_paperId" name="TaskExaminationDlg_paperId"  class="TaskExaminationDlg_cell" />
								<span id="clearPaperBtn" class="btn btn-primary btn-sm"><spring:message code='0000_clear'/></span>
							</div>
						</div>
					</div>

					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px">
								<spring:message code="auto_2042"/>(<spring:message code="auto_1792"/>):
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8" >
								<input required digits=true type="number" min="1" max="100000" 	 id="TaskExaminationDlg_Time" name="TaskExaminationDlg_Time" style="width:100%;"
								class="form-group TaskExaminationDlg_needcheck TaskExaminationDlg_cell" />	
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2043"/>:</div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%" id="TaskExaminationDlg_passType" name="TaskExaminationDlg_passType">
									<option value="PASSEXAM"><spring:message code="auto_2044"/></option>
									<option value="SUBMITED"><spring:message code="auto_2045"/></option>
								</select>
							</div>
						</div>
					</div>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2046"/>(%):<span style="color: red">*</span></div>	
							<div class="col-md-8">
								<input required type="number" min="0" max="100" id="TaskExaminationDlg_PassRate" name="TaskExaminationDlg_PassRate" style="width:100%"
								class="form-group TaskExaminationDlg_needcheck TaskExaminationDlg_cell" />
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="2001_31"/>:</div>
							<div class="col-md-8"><input type="text" id="TaskExaminationDlg_Situation" name="TaskExaminationDlg_Situation" style="width:100%"
								class="form-group TaskExaminationDlg_cell" />
							</div>
						</div>
					</div>
					<!-- 答题模式设置 -->
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2315"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%" id="TaskExaminationDlg_state">
										<option value="0"><spring:message code="auto_2316"/></option>
										<option value="1"><spring:message code="auto_2317"/></option>
								</select>
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4">
								<spring:message code="z_0262" />:
								<span style="color: red">*</span>
							</div>
							<div class="col-md-8" >
								<input type="number" id="TaskExaminationDlg_Weight" name="TaskExaminationDlg_Weight" style="width:100%" class="form-group TaskExaminationDlg_cell TaskExaminationDlg_needcheck required" />
							</div>
						</div>
					</div>
					<div class="row" id="competition_noneedDom">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="z_0264" />:</div>
							<div class="col-md-8">
								<input readonly type="text" id="TaskExaminationDlg_RefTask" name="TaskExaminationDlg_RefTask"  class="form-group TaskExaminationDlg_cell" />
								<span id="clearRefTaskBtn" class="btn btn-primary btn-sm"><spring:message code='0000_clear'/></span>
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="z_0257"/></div>
							<div class="col-md-8">
								<select  class="form-group"   style="width:100%" id="TaskExaminationDlg_trainRequirements">
									 <option value="1"><spring:message code="z_0258"/></option>
									 <option value="2"><spring:message code="z_0259"/></option>
									 <option value="3"><spring:message code="z_0260"/></option>
									 <option value="4"><spring:message code="z_0261"/></option>
								</select>
							</div>
						</div>
					</div>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2052"/>:</div>
							<div class="col-md-8"><input type="text" id="TaskExaminationDlg_Profile" name="TaskExaminationDlg_Profile" style="width:100%"
								class="form-group TaskExaminationDlg_cell" />
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px"><spring:message code="z_0240"/></div>
							<div class="col-md-8">
								<select  class="form-group" style="width:100%" id="TaskExaminationDlg_needsign">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
					</div>
					<div class="row" id="row_MustDone">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code='auto_2047'/>:</div>
							<div class="col-md-8">
								<input type="checkbox" id="TaskExaminationDlg_MustDone" name="TaskExaminationDlg_MustDone" class="form-group TaskExaminationDlg_cell" />
							</div>
						</div>
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px"><spring:message code="y_0263"/></div>
							<div class="col-md-8">
								<select  class="form-group" style="width:100%" id="AIScore">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
					</div>
				</div>
			</div>
			<h3  id="publishSetting">
				<spring:message code='x_0307'/>
			</h3>
			<div>
				<div class ="container-fluid">
					<!-- 答题模式设置 -->
					
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px"><spring:message code="auto_2048"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canlookscore">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>	
					</div>
					<div class="row">	
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px"><spring:message code="auto_2049"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canlookanswer">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>	
					</div>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4" style="padding-right:0px"><spring:message code='x_0308'/>:</div>
							<div class="col-md-8">
								<input type="text"  placeholder="<spring:message code='0000_clickselect'/>"  class="date-picker form-group" id="TaskExaminationDlg_canlookscoreDate"  />
							</div>
						</div>	
					</div>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2050"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canReCheck">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
						
						<div class="TaskExaminationDlg_fixTime col-md-6">
		
							<div class="col-md-4"><spring:message code="auto_2051"/></div>
							<div class="col-md-8">
								<input type="number" min=1 name="TaskExaminationDlg_fixTime" id="TaskExaminationDlg_fixTime" style="width:100%"></input>
							</div>
						</div>
					</div>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="auto_2053"/></div>
							<div class="col-md-8"><select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_finishType">
									<option value=1><spring:message code="auto_1731"/></option>
									<option value="2"><spring:message code="auto_2054"/></option>
							</select></div>
						</div>
					</div>
					<div class="row">
						<div class="TaskExaminationDlg_finishType col-md-6">
							<div class="col-md-4"><spring:message code="0000_starttime" /></div>
			
							<div class="form-group col-md-8">
								<div class="input-group TaskExaminationDlg_time">
									<input
										class="editQuestionnaireDlg_cell form-control date-picker TaskExaminationDlg_needcheck"
										id="TaskExaminationDlg_startTime" type="text" style="width:100%"
										name="TaskExaminationDlg_startTime" placeholder="yyyy-mm-dd HH:mm"
										/> <span
										class="input-group-addon input-group-addon-start  "> <i
										class="fa fa-calendar bigger-110"></i>
									</span>
								</div>
							</div>
						</div>
						<div class="TaskExaminationDlg_finishType col-md-6">
							<div class="col-md-4"><spring:message code="0000_endtime" /></div>
							<div class="form-group col-md-8">
								<div class="input-group TaskExaminationDlg_time">
									<input
										class="editQuestionnaireDlg_cell form-control date-picker TaskExaminationDlg_needcheck"
										id="TaskExaminationDlg_endTime" type="text" style="width:100%"
										name="TaskExaminationDlg_endTime" placeholder="yyyy-mm-dd HH:mm"
										/> <span
										class="input-group-addon input-group-addon-end"> <i
										class="fa fa-calendar bigger-110"></i>
									</span>
								</div>
							</div>
						</div>
					</div>
				</div>
			</div>
			<h3 id="cheatSetting">
				<spring:message code='x_0309'/>
			</h3>
			<div >
				<div class ="container-fluid">

					<div class="row">
						<div class="col-md-6" id="CanCheckBack">
							<div class="col-md-4"><spring:message code='x_0310'/></div>	
							<div class="col-md-8">
								<input type="checkbox" id="TaskExaminationDlg_CanCheckBack" name="TaskExaminationDlg_CanCheckBack"
								class="form-group TaskExaminationDlg_needcheck TaskExaminationDlg_cell" />
							</div>
						</div>
					</div>
					<br/>
					<div class="row" style="display: none;">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="z_0435"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canSnap">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
						
						<div class="TaskExaminationDlg_snapTime col-md-6">
		
							<div class="col-md-4"><spring:message code="z_0437"/></div>
							<div class="col-md-8">
								<input type="number" min=1 name="TaskExaminationDlg_snapTime" id="TaskExaminationDlg_snapTime" style="width:100%"></input>
							</div>
						</div>
					</div>
					<br/>

					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code='x_0311'/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canCheckOnline">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
						
						<div class="TaskExaminationDlg_checkOnlineTime col-md-6">
		
							<div class="col-md-4">
								<span><spring:message code='y_0106'/></span>
								<a class="fa fa-question-circle" data-placement="bottom" data-toggle="tooltip" title="<spring:message code='x_0312'/>"></a>
							</div>
							<div class="col-md-8">
								<input type="number" min=1 name="TaskExaminationDlg_checkOnlineTime" id="TaskExaminationDlg_checkOnlineTime" style="width:100%"></input>
							</div>
						</div>
					</div>
					<br/>

					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code="z_0491"/></div>
							<div class="col-md-8">
								<select required class="form-group" style="width:100%"
								id="TaskExaminationDlg_canSwitch">
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
								</select>
							</div>
						</div>
						
						<div class="TaskExaminationDlg_switchTime col-md-6">
		
							<div class="col-md-4"><spring:message code="z_0493"/></div>
							<div class="col-md-8">
								<input type="number" min=1 name="TaskExaminationDlg_switchTime" id="TaskExaminationDlg_switchTime" style="width:100%"></input>
							</div>
						</div>
					</div>
					<br/>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code='x_0313'/></div>
							<div class="col-md-8">
								<input type="checkbox" class="form-group TaskExaminationDlg_cell" id="forbidOper"></input>
							</div>
						</div>
					</div>
					<br/>
					<div class="row">
						<div class="col-md-6">
							<div class="col-md-4"><spring:message code='x_0314'/></div>
							<div class="col-md-8">
								<input type="checkbox" class="form-group TaskExaminationDlg_cell" id="paperRandom"></input>
							</div>
						</div>
					</div>
				</div>
			</div>
		</div>
	</form>
</div>
<!-- 引入任务选择窗口 -->
<%@ include file="./selCourseTasks.jsp"%>
<script type="text/javascript" language="javascript">

	//自执行函数。
	(function () {
		
		$("#Setting").accordion({
			heightStyle:"fill",
			height:500
		});
		$("[data-toggle='tooltip']").tooltip();

		$('#TaskExaminationDlg_Weight').on('keypress', function(e) {
			const key = e.keyCode || e.which;
			console.log('key',key);
			if (key !== 46 && key < 48 || key > 57) {
				e.preventDefault();
			}
		});

	})()
	var TaskExaminationDlgCallBack = null;
	var TaskExaminationDlgCallParam = null;
	var g_TaskExaminationDlg = false;
	var	 g_OpenTaskExaminationDlgInner_vue= null;
	var	 g_addExamDlg= null;
	

	// 清空校验
	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}


	
	function TaskExaminationDlg_canReCheckChange() {	
		if($("#TaskExaminationDlg_canReCheck").val() == "0"){
			$(".TaskExaminationDlg_fixTime").hide();
		}else{
			$(".TaskExaminationDlg_fixTime").show();
			if(!$("#TaskExaminationDlg_canlookscore").val() || $("#TaskExaminationDlg_canlookscore").val() === "0"){
				if(!$("#TaskExaminationDlg_fixTime").val()){
					$("#TaskExaminationDlg_fixTime").val("1");
				}
			}
		}			
	} 
	
	$("#TaskExaminationDlg_canReCheck").change(function(){
		TaskExaminationDlg_canReCheckChange();
	});
	
	function TaskExaminationDlg_canSnapChange() {	
		// if($("#TaskExaminationDlg_canSnap").val() == "0"){
		// 	$(".TaskExaminationDlg_snapTime").hide();
		// }else{
		// 	$(".TaskExaminationDlg_snapTime").show();
		// 	if(!$("#TaskExaminationDlg_snapTime").val() || $("#TaskExaminationDlg_snapTime").val() === "0"){
		// 		$("#TaskExaminationDlg_snapTime").val("1");
		// 	}
		// }			
	} 
	
	$("#TaskExaminationDlg_canSnap").change(function(){
		TaskExaminationDlg_canSnapChange();
	});

	function TaskExaminationDlg_checkOnlinechange() {	
		if($("#TaskExaminationDlg_canCheckOnline").val() == "0"){
			$(".TaskExaminationDlg_checkOnlineTime").hide();
		}else{
			$(".TaskExaminationDlg_checkOnlineTime").show();
			if(!$("#TaskExaminationDlg_checkOnlineTime").val() || $("#TaskExaminationDlg_checkOnlineTime").val() === "0"){
				$("#TaskExaminationDlg_checkOnlineTime").val("1");
			}
		}			
	} 
	
	$("#TaskExaminationDlg_canCheckOnline").change(function(){
		TaskExaminationDlg_checkOnlinechange();
	});

	function TaskExaminationDlg_canSwitchChange() {	
		if($("#TaskExaminationDlg_canSwitch").val() == "0"){
			$(".TaskExaminationDlg_switchTime").hide();
		}else{
			$(".TaskExaminationDlg_switchTime").show();
			if(!$("#TaskExaminationDlg_switchTime").val() || $("#TaskExaminationDlg_switchTime").val() === "0"){
				$("#TaskExaminationDlg_switchTime").val("1");
			}
		}			
	} 
	
	$("#TaskExaminationDlg_canSwitch").change(function(){
		TaskExaminationDlg_canSwitchChange();
	});
	
	function TaskExaminationDlg_answerStateChange() {	
		if($("#TaskExaminationDlg_state").val() == "0"){
			$("#CanCheckBack").hide();
		}else{
			$("#CanCheckBack").show();
		}			
	} 
	$("#TaskExaminationDlg_state").change(function(){
		TaskExaminationDlg_answerStateChange();
	});
	
	
	$('.date-picker').datetimepicker({

			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
	});
	function TaskExaminationDlg_finishTypeChange(){	 
		 if($("#TaskExaminationDlg_finishType").val() == "1"){ 
			 $(".TaskExaminationDlg_finishType").hide();	 
		 }else{		 
			 $(".TaskExaminationDlg_finishType").show(); 
		 }
	 }
	
	 function TaskExaminationDlg_canlooscoreChange(){
		var canlookscoreVal= $("#TaskExaminationDlg_canlookscore").val();

		console.error("target.value", canlookscoreVal);

		if(canlookscoreVal === "0"){
			$("#TaskExaminationDlg_canlookanswer").val('0');
			$("#TaskExaminationDlg_canlookanswer").attr('disabled', true);
			$("#TaskExaminationDlg_canlookanswer").css("background", "#efefef");

			$("#TaskExaminationDlg_canlookscoreDate").attr('disabled', true);
			$("#TaskExaminationDlg_canlookscore").css("background", "#efefef");
		}else{
			$("#TaskExaminationDlg_canlookscoreDate").attr('disabled', false);
			$("#TaskExaminationDlg_canlookscoreDate").css("background", "#fff");

			$("#TaskExaminationDlg_canlookanswer").attr('disabled', false);
			$("#TaskExaminationDlg_canlookanswer").css("background", "#fff");
		}
	 }

	var refData={refid:"",name:"",weight:0,courseId:""};
	$("#TaskExaminationDlg_RefTask").click(function(e){
		 
		openSelecteCourseTask(function(data){
			
			if(data){
				refData={...refData,...data};
				//选择关联题目后清空权重、且置灰
				$('#TaskExaminationDlg_Weight').val(0);
				document.getElementById("TaskExaminationDlg_Weight").readOnly=true;
			}
			$('#TaskExaminationDlg_RefTask').val(refData.name);
			},{id:refData.courseId,isMul:0});
	});
	$("#clearRefTaskBtn").click(function(e){
		refData={...refData,refid:"",name:"",id:""};
		document.getElementById("TaskExaminationDlg_Weight").readOnly=false;
		$('#TaskExaminationDlg_RefTask').val(refData.name);
	});
	$("#clearPaperBtn").click(function(e){
		refData={...refData,paperId:""};
		$('#TaskExaminationDlg_paper').val('');
		$('#TaskExaminationDlg_paperId').val('');
	});
	$('#TaskExaminationDlg_paper').click(function() {
		let type = $('#simplePaperType').val()
		if(type == 0){
			window.top.openSelecteExam (function(res){
				if(res){
					$('#TaskExaminationDlg_paper').val(res.name)
					$('#TaskExaminationDlg_paperId').val(res.id)
					refData={...refData,paperId:res.id};
				}
			},{multiselect:false});
			
		}else{
			window.top.OpenSelectPaperTemplate(function(res){
				if(res){
					$('#TaskExaminationDlg_paper').val(res.name)
					$('#TaskExaminationDlg_paperId').val(res.id)
					refData={...refData,paperId:res.id};
				}
			},{"isMult":"0"});
		}
	})

	function OpenTaskExaminationDlgInner(callBack, param) {
		console.log('OpenTaskExaminationDlgInner',param);
		TaskExaminationDlgCallParam = param
		refData={...refData,...param};
		let url = param.courseId ? '/mainFrame/trainWeb/Course/selectPapers' :'/mainFrame/trainWeb/competition/queryPapers'
		let reqParam = param.courseId ? param : {
			querycolumn:JSON.stringify(["id","name","type","number","score","create","createtime","operation","parentId"]),
			idcolumn: 'id',
			id:param.competitionId,
			rows:100,
			page:1,
			sord: 'asc',
			fromPage:'competition'
		}
		if(param.ifCourseSimple){
			$('#courseSimplePaper').show()
			$('#unCourseSimplePaper').hide()
		}else{
			$('#courseSimplePaper').hide()
			$('#unCourseSimplePaper').show()
		}
		// 竞赛不需要关联考核任务、培训要求
		if(!param.courseId){
			$('#competition_noneedDom').hide()
			$('#row_MustDone').hide()
		}else{
			$('#competition_noneedDom').show()
			$('#row_MustDone').show()
		}
		document.getElementById("TaskExaminationDlg_Weight").readOnly=false;
		
		PostRequest(url, function(data){
			var tilist = []
			if(param.fromPage==='competition'){
				data?.rows?.map(el=>{
					tilist.push({
						id:el.id,
						name:el.cell[1],
					})
				})
			}else{
				tilist = data["child"];
			}
			
			$("#TaskExaminationDlg_fromType").empty();
			//遍历数据，append到select标签中
			for(var i=0; i<tilist.length;i++){
				var ti=tilist[i];
				$("#TaskExaminationDlg_fromType").append("<option value='"+ti.id+"'>"+ti.name+"</option>");
			}
			TaskExaminationDlgCallBack = callBack;
			if (!g_TaskExaminationDlg) {

			 //添加自定义验证的方法，验证时间的格式是否正确
		     $.validator.addMethod(
	    		 "TaskExaminationDlg_compareDate",
				function(value, element) {
					if(IsNull($('#TaskExaminationDlg_startTime').val())  || IsNull($('#TaskExaminationDlg_endTime').val()) ){
						return true;
					}		
					var startDate = $('#TaskExaminationDlg_startTime').val();
					var endDate = $('#TaskExaminationDlg_endTime').val();
					return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date.parse(endDate.replace("-", "/")));
				},
				""+getLanguage("auto_2033")+""
			);	 
			
			TaskExaminationDlg_finishTypeChange();
			$("#TaskExaminationDlg_finishType").change(TaskExaminationDlg_finishTypeChange);
			
			TaskExaminationDlg_canlooscoreChange();
			$("#TaskExaminationDlg_canlookscore").change(TaskExaminationDlg_canlooscoreChange);


			$('#TaskExaminationDlg_startTime').rules(
				 "add",
				 { 
				 	TaskExaminationDlg_compareDate:true,
		 			required:true
				}
			 );
			  
			$('#TaskExaminationDlg_endTime').rules(
				 "add",
				{
					TaskExaminationDlg_compareDate:true  ,
					required:true 
				}
			 ); 			  
			// $('#TaskExaminationDlg_startTime').datepicker({
			// 	autoclose : true,
			// 	todayHighlight : true
			// })

			// $('#TaskExaminationDlg_endTime').datepicker({
			// 	autoclose : true,
			// 	todayHighlight : true
			// })	
			$(".TaskExaminationDlg_time .input-group-addon-start").on("click", function() {
				$("#TaskExaminationDlg_startTime").trigger("focus");
			})
			$(".TaskExaminationDlg_time .input-group-addon-end").on("click", function() {
				$("#TaskExaminationDlg_endTime").trigger("focus");
			})
		 /*   $('#TaskExaminationDlg_startTime').rules("add",{
			  TaskExaminationDlg_compareDate:true
		  });
		  
		  $('#TaskExaminationDlg_endTime').rules("add",{
			  TaskExaminationDlg_compareDate:true
		  }); 
		  */
			g_TaskExaminationDlg = true;
		  	$("#TaskExaminationDlg_fromType").validate({
	            ignore: ":hidden:not(select)",//解决无法校验select 
	       });
		   g_addExamDlg = $("#TaskExaminationDlg").dialog(
				{
					autoOpen : false,
					width : 1080,
					title : ""+getLanguage("examinationtask")+"", 
					modal : true,
					appendTo : "form",
					draggable : true,
					resizeable : true,
					height:700,
					maxHeight: getClientHeight(),
					buttons : [
						{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier",
							click : function() {	
								$("#Setting").accordion({active:0})
								if($("#TaskExaminationDlg_finishType").val() == "1"){
									 $('#TaskExaminationDlg_startTime').rules("add",{
										  TaskExaminationDlg_compareDate:false,
										  required:false
									  });
									  $('#TaskExaminationDlg_endTime').rules("add",{
										  TaskExaminationDlg_compareDate:false
										  ,
										  required:false
									  });
								 }else{
									 $('#TaskExaminationDlg_startTime').rules("add",{
										  TaskExaminationDlg_compareDate:true
										  ,
										  required:true
									  });
							  
									  $('#TaskExaminationDlg_endTime').rules("add",{
										  TaskExaminationDlg_compareDate:true  ,
										  required:true });   
								 }
								if(!$(".TaskExaminationDlg_needcheck").valid()){
									 
									return;
								}if(!$(".TaskExaminationDlg_needcheck").valid()){
									 
									return;
								}
								if(!$("#TaskExaminationDlg_fromType").valid()){
									return;
								}
								let _weight = $("#TaskExaminationDlg_Weight").val()
								if(_weight && _weight.includes('-')){
									OpenMsgDlg(''+getLanguage('y_0190'))
									return
								}
							
								var backJson={
										"paperId":TaskExaminationDlgCallParam.ifCourseSimple ? $("#TaskExaminationDlg_paperId").val() : $("#TaskExaminationDlg_fromType").val(),
										"examinationTime":$("#TaskExaminationDlg_Time").val(),
										"title":$("#TaskExaminationDlg_name").val(),
										"finishType":$("#TaskExaminationDlg_finishType").val(),
										"passType":$("#TaskExaminationDlg_passType").val(),
										"passRate":$("#TaskExaminationDlg_PassRate").val(),
										"situation":$("#TaskExaminationDlg_Situation").val(),
										"canlookscore":$("#TaskExaminationDlg_canlookscore").val(),
										
										"state":$("#TaskExaminationDlg_state").val(),
										"canlookanswer": $("#TaskExaminationDlg_canlookscore").val() === "0" ? "0" : $("#TaskExaminationDlg_canlookanswer").val(),
										"canReCheck":$("#TaskExaminationDlg_canReCheck").val(),
										"fixTime":$("#TaskExaminationDlg_fixTime").val() || '0',
										"mustDone":$("#TaskExaminationDlg_MustDone").prop("checked")?true:false,
										"openAI":$("#AIScore").val(),
										"profile":$("#TaskExaminationDlg_Profile").val(),
										"needsign":$("#TaskExaminationDlg_needsign").val(),
										"trainRequirements":$("#TaskExaminationDlg_trainRequirements").val(),
										"refTask":JSON.stringify(refData),
										"weight":$("#TaskExaminationDlg_Weight").val(),
										"canSnap":$("#TaskExaminationDlg_canSnap").val(),
										"snapTime":$("#TaskExaminationDlg_snapTime").val() || '0',

										"canCheckOnline":$("#TaskExaminationDlg_canCheckOnline").val(),
										"checkOnlineTime":$("#TaskExaminationDlg_checkOnlineTime").val() || '0',

										"canSwitch":$("#TaskExaminationDlg_canSwitch").val(),
										"switchTime":$("#TaskExaminationDlg_switchTime").val() || '0',

										backCheck:$("#TaskExaminationDlg_CanCheckBack").prop("checked")?true:false,
										canlookscoreDate:$("#TaskExaminationDlg_canlookscoreDate").val(),
										paperRandom:$("#paperRandom").prop("checked"),
										forbidOper:$("#forbidOper").prop("checked"),
										"isEasyCourse":TaskExaminationDlgCallParam.ifCourseSimple ? true : '',
								}
								
								if ($("#TaskExaminationDlg_canReCheck").val() == "1") {
									if (IsNull(backJson["fixTime"])) {
										OpenMsgDlg("" + getLanguage("auto_2056") + "");
										return;
									}
								}
								if ($("#TaskExaminationDlg_canSnap").val() == "1") {
									if (IsNull(backJson["snapTime"])) {
										OpenMsgDlg("" + getLanguage("z_0438") + "");
										return;
									} else if (!(/(^[1-9]\d*$)/.test(backJson["snapTime"]))) {
										OpenMsgDlg(getLanguage("z_0437")+":" + getLanguage("auto_2323") + "");
										return;
									}
								}

								if ($("#TaskExaminationDlg_canCheckOnline").val() == "1") {
									if (IsNull(backJson["checkOnlineTime"])) {
										OpenMsgDlg(getLanguage('x_0315'));
										return;
									} else if (!(/(^[1-9]\d*$)/.test(backJson["checkOnlineTime"]))) {
										OpenMsgDlg(getLanguage('x_0316'));
										return;
									}
								}
								let num = Number(backJson.examinationTime) / Number(backJson.checkOnlineTime)
								
								if(backJson.canCheckOnline== 1 && num <=2 ){
									OpenMsgDlg(getLanguage('x_0317'))
									return
								}
								if ($("#TaskExaminationDlg_canSwitch").val() == "1") {
									if (IsNull(backJson["switchTime"])) {
										OpenMsgDlg("" + getLanguage("z_0494") + "");
										return;
									}else if (!(/(^[1-9]\d*$)/.test(backJson["switchTime"]))) {
										OpenMsgDlg(getLanguage("z_0493")+":" + getLanguage("auto_2323") + "");
										return;
									}
								}
								if($("#TaskExaminationDlg_finishType").val()!="1"){ 
									backJson["starttime"]=$("#TaskExaminationDlg_startTime").val();	
									backJson["endtime"]=$("#TaskExaminationDlg_endTime").val();
									if(IsNull(backJson["starttime"])){
										OpenMsgDlg(""+getLanguage("auto_2057")+"");
										return;
									}
									if(IsNull(backJson["endtime"])){
										OpenMsgDlg(""+getLanguage("auto_2058")+"");
										return;
									}
									if(backJson["starttime"] > backJson["endtime"]){
										OpenMsgDlg(""+getLanguage("auto_2059")+"");
										return;
									}
								}
								$(".TaskExaminationDlg_cell").val("");
								$(".date-picker").val("");
								//返回给上一层
								TaskExaminationDlgCallBack(backJson);
								resetValidator();
								refData={refid:"",name:"",weight:0,courseId:""};
								g_addExamDlg.dialog("close");
							}
						},
						{
							text : "<spring:message code='0000_cancle'/>",
							"class" : "btn btn-default btn-minier",
							click : function() {
								resetValidator()
								g_addExamDlg.dialog("close");
							}
						}
					],
					close : function() {
						resetValidator()
						g_addExamDlg.dialog("close");

					},
					loadComplete : function(e) { 

					}	
				});

			}
			var jsonParam=param;
			console.log(jsonParam["title"]);
			let Online = jsonParam["canCheckOnline"] ? '1' : '0'
			if(typeof(jsonParam["title"])!="undefined"){
				$("#TaskExaminationDlg_fromType").val(jsonParam["paperId"]);
				$("#TaskExaminationDlg_paperId").val(jsonParam["paperId"]);
				$("#TaskExaminationDlg_paper").val(jsonParam["paperName"]);
				$("#simplePaperType").val(jsonParam["isTemplatePaper"] ? 1 : 0);
				
				$("#TaskExaminationDlg_Time").val(jsonParam["examinationTime"]/(1000*60));
				$("#TaskExaminationDlg_name").val(jsonParam["title"]);
				$("#TaskExaminationDlg_finishType").val(jsonParam["finishType"]);
				$("#TaskExaminationDlg_passType").val(jsonParam["passType"]);
				
				$("#TaskExaminationDlg_PassRate").val(jsonParam["passRate"]);
				$("#TaskExaminationDlg_Situation").val(jsonParam["situation"]);
				$("#TaskExaminationDlg_startTime").val( (jsonParam["startTime"]));
				$("#TaskExaminationDlg_endTime").val( (jsonParam["endTime"]));
				
				$("#TaskExaminationDlg_state").val(jsonParam["state"]);
				 $("#TaskExaminationDlg_canlookscore").val(jsonParam.canlookscoreSet);
				 $("#TaskExaminationDlg_canlookanswer").val(jsonParam["canlookanswer"]);
				 $("#TaskExaminationDlg_canReCheck").val(jsonParam["canReCheck"]);
				 $("#TaskExaminationDlg_fixTime").val(jsonParam["fixTime"]);
				 $("#TaskExaminationDlg_canSnap").val(jsonParam["canSnap"]);
				 $("#TaskExaminationDlg_snapTime").val(jsonParam["snapTime"]);

				 
				 $("#TaskExaminationDlg_canCheckOnline").val(Online);
				 $("#TaskExaminationDlg_checkOnlineTime").val(jsonParam["checkOnlineTime"]);

				 $("#TaskExaminationDlg_canSwitch").val(jsonParam["canSwitch"]);
				 $("#TaskExaminationDlg_switchTime").val(jsonParam["switchTime"]);
				 $("#TaskExaminationDlg_Profile").val(jsonParam["profile"]);
				 $("#TaskExaminationDlg_needsign").val(jsonParam["needsign"]);
				 $("#TaskExaminationDlg_trainRequirements").val(jsonParam["trainRequirements"]);
				 $("#TaskExaminationDlg_Weight").val(jsonParam["weight"]);
				 $("#TaskExaminationDlg_CanCheckBack").prop("checked",jsonParam.backCheck);
				 $("#TaskExaminationDlg_canlookscoreDate").val(jsonParam.canlookscoreDate);
				 $("#AIScore").val(jsonParam.openAI);
				 if(jsonParam.refTask){
					refData={...refData,...jsonParam.refTask};
					$("#TaskExaminationDlg_RefTask").val(refData.name);
					//存在关联任务，权重项置灰
					if(refData.id&&refData.id!==''){
						$('#TaskExaminationDlg_Weight').val(0);
						document.getElementById("TaskExaminationDlg_Weight").readOnly=true;
					}
				 }
				 if(jsonParam["canlookanswer"] === '0' && jsonParam["canlookscore"] === '0' ){
					 $("#TaskExaminationDlg_canlookanswer").attr('disabled', true);
					$("#TaskExaminationDlg_canlookanswer").css("background", "#efefef");
				 }else{
					 $("#TaskExaminationDlg_canlookanswer").attr('disabled', false);
					$("#TaskExaminationDlg_canlookanswer").css("background", "#fff");
				 }
				 $("#TaskExaminationDlg_MustDone").prop("checked",jsonParam["mustDone"]);	
				 $("#paperRandom").prop("checked",jsonParam.paperRandom);
				 $("#forbidOper").prop("checked",jsonParam.forbidOper);
				TaskExaminationDlg_finishTypeChange();
				TaskExaminationDlg_canlooscoreChange();
			}else
				{$("#TaskExaminationDlg_state").val("0");
				$(".TaskExaminationDlg_cell").val("");
				$(".date-picker").val("");
				$("#TaskExaminationDlg_passType").val("SUBMITED");
				$("#TaskExaminationDlg_finishType").val("1");
				$("#TaskExaminationDlg_canlookscore").val('1');
				$("#TaskExaminationDlg_canlookanswer").val('1');
				$('#TaskExaminationDlg_canReCheck').val('0');
				 $("#TaskExaminationDlg_fixTime").val("1");
				 $('#TaskExaminationDlg_canSnap').val('0');
				 $("#TaskExaminationDlg_snapTime").val("1");

				 $('#TaskExaminationDlg_canCheckOnline').val('0');
				 $("#TaskExaminationDlg_checkOnlineTime").val("1");

				 $('#TaskExaminationDlg_canSwitch').val('0');
				 $("#TaskExaminationDlg_switchTime").val("1");
				$("#TaskExaminationDlg_canlookanswer").attr('disabled', false);
				$("#TaskExaminationDlg_canlookanswer").css("background", "#fff");
				 $("#TaskExaminationDlg_MustDone").prop("checked",true);
				 $("#AIScore").val(jsonParam.openAI);
				 $("#TaskExaminationDlg_needsign").val('0');
				 $("#TaskExaminationDlg_Weight").val('0');
				 $("#TaskExaminationDlg_trainRequirements").val("");
				 $("#TaskExaminationDlg_CanCheckBack").prop("checked",true);
				TaskExaminationDlg_finishTypeChange();
				TaskExaminationDlg_canlooscoreChange();
				}

				resetValidator()
			g_addExamDlg.dialog("open");

			
			TaskExaminationDlg_canReCheckChange();
			TaskExaminationDlg_canSnapChange();
			TaskExaminationDlg_canSwitchChange();
			TaskExaminationDlg_answerStateChange();
			TaskExaminationDlg_checkOnlinechange();
			return false;
		},reqParam);
	}
	</script>
	
