<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code='auto_2088'/></title>
<style>
	.inputWrapCom {
		padding-bottom: 22px !important;
	}
	.baseInfoPage_container{
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
		padding-top: 20px;
	}
	.left_container{
		width: 43%;
	}
	.right_container{
		width: 47%;
		padding-right: 65px;
	}
	.btn_container{
		display: flex;
		justify-content: center;
		margin-top: 20px;
	}
	.toggle-switch {
		position: relative;
		width: 50px;
		height: 25px;
		background-color: #dcdfe6;
		border-radius: 15px;
		margin-top: 4px;
		cursor: pointer;
	}

	.switch-handle {
		position: absolute;
		top: 49%;
		left: 5px;
		transform: translateY(-50%);
		width: 20px;
		height: 20px;
		background-color: #fff;
		border-radius: 50%;
		box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.3);
		transition: transform 0.2s ease-in-out;
	}
	.switch-on{
		background-color: #67a9ff !important;
	}
	.switch-on .switch-handle {
		left: calc(100% - 12px);
		transform: translate(-50%, -50%);
	}

	.switch-off .switch-handle {
		left: 12px;
		transform: translate(-50%, -50%);
	}
	.switch_nav{
		display: flex;
		align-items: flex-end;
	}
	.tooltip_letter{
		font-size: 12px;
		color: #cccccc;
	}
	.delete_nav{
		display: flex;
		justify-content: center;
	}
	input[type="checkbox"]{
		margin: 0 !important;
	}
</style>
</head>
<body>
	<form class="baseInfoPage">
		<div class="baseInfoPage_container">
			<div class="left_container">
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="required-icon">*</div>
						<div class="labelName"><spring:message code="auto_2028"/></div>
					</div>
					<div class="inputCont">
						<input 
							type="text" 
							id="course_basicInfo_name" 
							name="course_basicInfo_name"
							class="course_basicInfo_cell  required course_basicInfo_needchck required"
							placeholder='<spring:message code="0000_required"/>' 
						/>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2029"/></div>
					</div>
					<div class="inputCont">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;"><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px;"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp" 
									class="course_basicInfo_cell file-select-input"  />
							<input type="hidden" id="file_path" class=" course_basicInfo_cell" />
						</div>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_44"/></div>
					</div>
					<div class="inputCont">
						<input type="text" 
								id="course_basicInfo_remark" name="course_basicInfo_remark"
								class="course_basicInfo_cell "
						 />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="0000_5"/></div>
					</div>
					<div class="inputCont">
						<input type="text"
								id="course_basicInfo_goal" name="course_basicInfo_goal"
								class="course_basicInfo_cell "
						 />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1659"/></div>
					</div>
					<div class="inputCont">
						<div id="editLecturerInputWrap">
							<input 
								class="form-control required editQuestionnaireDlg_cell"
								id="editLecturer" name="editLecturer" placeholder="<spring:message code='0000_clickselect'/>"
								type="text"
								readonly />
							<input type='hidden' id="editLecturer_id" /> 
						</div>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1663"/></div>
					</div>
					<div class="inputCont switch_nav">
						<div id="course_basicInfo_isOpen" class="toggle-switch switch-off">
							<div class="switch-handle"></div>
						</div>
						<span style="margin-left: 5px;">
							<img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
							<span class="tooltip_letter"><spring:message code='x_0295'/></span>
						</span>
					</div>
				</div>
						
				<div class="inputWrapCom"  id="courseInputDivWF">
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1664"/></div>
					</div>
					<div class="inputCont">
						<input 
							class="form-control course_basicInfo_cell" 
							type="text" 
							readOnly
							id="course_basicInfo_wf" placeholder="<spring:message code='0000_clickselect'/>" name="course_basicInfo_wf"/> 
						<input type="hidden" id="course_basicInfo_wfid" />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_31"/></div>
					</div>
					<div class="inputCont">
						<input 
							type="text" 
							id="course_basicInfo_score" name="course_basicInfo_score"
							class="course_basicInfo_cell required "
						 />
					</div>
				</div>
				<div class="inputWrapCom">
					<div class="inputLabel">
						<div class="labelName">
							<spring:message code="4000_02" />
						</div>
					</div>
					<div class="inputCont">
						<div class="" id="course_basicInfo_type_input_wrap">
							<input class="form-control required course_basicInfo_cell" id="course_basicInfo_type"
								name="course_basicInfo_type" type="text" readOnly
								placeholder='<spring:message code="0000_required" />' />
							<input type='hidden' id="course_basicInfo_typeid" />
						</div>
					</div>
				</div>
			</div>

			<div class="right_container">
				
				<div class="inputWrapCom fromApply" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_652"/></div>
						<span></span>
					</div>
					<div class="inputCont delete_nav">
						<input class="course_basicInfo_cell " type="text" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>"
						id="editQuestionnaireDlg_plan"  name="editQuestionnaireDlg_plan" />
						<span id="clearPlanId" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span>
						<input class="course_basicInfo_cell" type="hidden"  id="editQuestionnaireDlg_planId" />
					</div>
				</div>
		
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="0000_starttime" /></div>
					</div>
					<div class="inputCont delete_nav">
						<input placeholder="<spring:message code='0000_clickselect'/>" class="date-picker" id="course_basicInfo_starttime" name="course_basicInfo_starttime" type="text" />
						<span id="clearStartDate" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="0000_endtime" /></div>
					</div>
					<div class="inputCont delete_nav">
						<input placeholder="<spring:message code='0000_clickselect'/>" class="date-picker"  name="course_basicInfo_endtime" id="course_basicInfo_endtime" type="text"/> 
						<span id="clearEndDate" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span>
					</div>
				</div>

				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="z_0072"/></div>
					</div>
					<div class="inputCont switch_nav">
						<div id="course_basicInfo_isCommon" class="toggle-switch switch-off">
							<div class="switch-handle"></div>
						</div>
						<span style="margin-left: 5px;">
							<img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
							<span class="tooltip_letter"><spring:message code='x_0296'/></span>
						</span>
					</div>
				</div>

				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='x_0297'/></div>
					</div>
					<div class="inputCont switch_nav">
						<div id="course_basicInfo_isflowTaskOrder" class="toggle-switch switch-off">
							<div class="switch-handle"></div>
						</div>
					</div>
				</div>

				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='auto_2358'/></div>
					</div>
					<div class="inputCont">
						<select class="course_basicInfo_cell" id="course_basicInfo_trainType" style="width: 97%;max-width: none !important;">
							<option value="0" selected="selected"><spring:message code='auto_1375'/>/<spring:message code='auto_1680'/></option>
							<option value="1"><spring:message code='auto_1375'/></option>
							<option value="2"><spring:message code='auto_1680'/></option>
						</select>
					</div>
				</div>

				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code='x_0298'/></div>
					</div>
					<div class="inputCont">
						<div class="course_basicInfo_cell" style="display: flex;align-items: center;">
							<input class="required " id="directDeal" name="directDeal" placeholder="<spring:message code='x_0299'/>" type="text" readonly />
							<span id="clearDealer" style="margin-left: 5px;cursor: pointer;">
								<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
							</span>
						</div>
						<div>
							<img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
							<span class="tooltip_letter"><spring:message code='x_0300'/></span>
						</div>
					</div>

				</div>
				<div class="inputWrapCom" >
						<div  class="inputLabel" > 
						<div class="required-icon">*</div>
						<div class="labelName"><spring:message code='x_0301'/></div>
					</div>
					<div class="inputCont">
						<input 
							type="number" 
							min="0"
							id="course_basicInfo_coursePerHour" 
							name="course_basicInfo_coursePerHour"
							style="width: 97%"
							class="course_basicInfo_cell required course_basicInfo_needchck required"
							placeholder='<spring:message code="0000_required"/>' 
						/>
					</div>
				</div>
	
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="required-icon">*</div>
						<div class="labelName"><spring:message code="z_0405"/></div>
					</div>
					<div class="inputCont">
						<input readonly
							type="text" 
							id="course_basicInfo_courseHour" 
							name="course_basicInfo_courseHour"
							style="width: 97%"
							class="course_basicInfo_cell" 
						/>
						<div>
							<img src="/mainFrame/trainWeb/img/tooltip.png" alt="">
							<span class="tooltip_letter"><spring:message code='x_0302'/></span>
						</div>
					</div>
				</div>
				
				<div class="inputWrapCom" style="align-items: center;">
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2030"/></div>
					</div>
					<div class="inputCont" style="margin-top: 4px;">
						<input type="checkBox"  name="fixEmployee" id="fixEmployee"/><spring:message code="auto_1700"/>
						<input type="checkBox"  name="fixEmpAdmin" id="fixEmpAdmin" style="display: inline-block; margin-left: 20px !important;"/><spring:message code="auto_1703"/>
						<input type="checkBox"  name="fixAdmin" id="fixAdmin" style="display: inline-block; margin-left: 20px !important;"/><spring:message code="auto_1699"/>
					</div>
				</div>

			</div>
		</div>
		<div class="btn_container">
			<button type='button' id="saveBtn" class="btn btn-primary control-label" ><spring:message code="auto_1217"/></button>
		</div>

	</form>

	<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
<script type="text/javascript">
	
	
	var parentId = null;
	
	var param = null;

	var directDeal=[];
	var parentType ;
	g_docReady=(function() {

		$("[data-toggle='tooltip']").tooltip();

		parentId = GetRequest()["id"]; 
		parentType = GetRequest()["fromtype"];
		if(!parentType){
			parent.resizePage2Pageframe();
		}
		refreshData();
		$('#course_basicInfo_coursePerHour').on('keydown',function (e) {
			let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
			if (!a || e.shiftKey ) { e.preventDefault(); }
		})
		
		// 开始时间和结束时间的触发
		$(".input-group-addon-endtime").click(function() {
			$("#course_basicInfo_endtime").trigger("focus");
		})
		$(".input-group-addon-starttime").click(function() {
			$("#course_basicInfo_starttime").trigger("focus");
		})
			
		$("#editEmployeeDlg_photo").change(function() {
			if(this.files && this.files.length > 0){
				$("#file-place-name-baseInfo").text(this.files[0].name)
			}
			showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
		})
		//保存基本信息
		$("#saveBtn").click(function(){
			saveBasicInfo()	
		});


		$("#clearPlanId").click(function(e) {
			e.stopPropagation()
			$("#editQuestionnaireDlg_plan").val('');
			$("#editQuestionnaireDlg_planId").val('');
		});

		
		$("#course_basicInfo_wf").click(function(){
			window.top.OpenselectWorkFlowDlg(function(data){
				
				$("#course_basicInfo_wf").val(data["name"] + " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
				$("#course_basicInfo_wfid").val(data["id"]);

			},{id:'ApplyAddCourseTable'});
		});
		$('#course_basicInfo_starttime').datetimepicker({
			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
		});
		$('#course_basicInfo_endtime').datetimepicker({
			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
		});				
		$("#editQuestionnaireDlg_plan").click(function() {
			window.top.OpenselecteTrainPaln(function(data) {
				$("#editQuestionnaireDlg_plan").val(data["name"]);
				$("#editQuestionnaireDlg_planId").val(data["id"]);

					if(IsNull($("#editLecturer_id").val()) && !IsNull(data["teacherIds"])){
						$("#editLecturer").val(data["trainTearcher"]);
						$("#editLecturer_id").val(data["teacherIds"]);
					}
				
			});
		});
		$.validator.addMethod("base_score_judge", function(value, element) {

					var score = $('#course_basicInfo_score').val();
					
					if(IsNull(score))
						{
						return true;
						}
					//var regnum="^[1-9]//d*.//d*[0.d*[1-9]//d*$]";
					var regnum = "^\\d+(\\.\\d+)?$";
					return new RegExp(regnum).test(score);
				},
						"<spring:message code='4000_editQuestionnaireDlg_score_invalid'/>");
		$('#course_basicInfo_score').rules("add", {
			base_score_judge : true
		});

		checkTextLen(50)//校验输入长度为50
		$('#course_basicInfo_goal').rules("add", {
			checklength: true
		});
		$('#course_basicInfo_remark').rules("add", {
			checklength: true
		});

		// 是否开放
		$('#course_basicInfo_isOpen').on('click', function() {
			let isOpen = $('#course_basicInfo_isOpen')
			isOpen.toggleClass('switch-on switch-off');
			if(isOpen.hasClass('switch-on')){
				isOpen.attr('data-value',1)
			}else{
				isOpen.attr('data-value',0)
			}
			course_basicInfo_isOpenChange(true);
		});
		// 仅管理员可见
		$('#course_basicInfo_isCommon').on('click', function() {
			let isCommon = $('#course_basicInfo_isCommon')
			isCommon.toggleClass('switch-on switch-off');
			if(isCommon.hasClass('switch-on')){
				isCommon.attr('data-value',1)
			}else{
				isCommon.attr('data-value',0)
			}
		});
		// // 按任务顺序学习
		$('#course_basicInfo_isflowTaskOrder').on('click', function() {
			let TaskOrder = $('#course_basicInfo_isflowTaskOrder')
			TaskOrder.toggleClass('switch-on switch-off');
			if(TaskOrder.hasClass('switch-on')){
				TaskOrder.attr('data-value',1)
			}else{
				TaskOrder.attr('data-value',0)
			}
		});

		//分类
		$("#course_basicInfo_type_input_wrap").click(function() {
			window.top.OpenselectCommonTree(function(data) {

				$("#course_basicInfo_typeid").val(data["id"]);
				$("#course_basicInfo_type").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 2
			});
			return false;
		});
		//批阅人
		$("#directDeal").click(function () {
			
			//取出id数组对象
			var idArray=directDeal.map(e=>{
				return e.id;
			})
			var nameArray=directDeal.map(e=>{
				return e.name;
			})
			window.top.OpenselecteEmployee(
				function (data) {
					$.each(data, function (i, v) {
						directDeal=data;
						var str="";
						data.forEach(e => {
							str+=e.name+";"
						});
						$("#directDeal").val(str);
					});
				},{},true,idArray,nameArray,[])
		});
		$("#clearDealer").click(function () {
			
			$("#directDeal").val("");
			directDeal=[];
		});
		$("#clearStartDate").click(function () {
			$("#course_basicInfo_starttime").val("");
		});
		$("#clearEndDate").click(function () {
			$("#course_basicInfo_endtime").val("")
		});
		
		
	});

	function saveBasicInfo(type) {

		if(!!parseInt(sessionStorage.getItem("cPubState"))){
			window.top.OpenMsgDlg(""+getLanguage("auto_2031")+"");
			return;
		};
		
		if(!$(".course_basicInfo_cell").valid()){
			return;
		}
		validateInit.resetForm();
		var startTime=new Date($("#course_basicInfo_starttime").val()).getTime();
		var endTime=new Date($("#course_basicInfo_endtime").val()).getTime();
		
		if(!IsNull($("#course_basicInfo_endtime").val())&&!IsNull($("#course_basicInfo_starttime").val())){
			if(endTime<startTime){
				window.top.OpenMsgDlg(""+getLanguage("auto_2032")+"");
				return;
			}
		}
		
		var file = document.querySelector('#editEmployeeDlg_photo');
		var formData = new FormData();
		formData.append("fromFile",file.files[0]);
		formData.append("token", sGet("token"));						        
		formData.append("id",parentId);
		formData.append("name",$("#course_basicInfo_name").val());
		formData.append("remark",$("#course_basicInfo_remark").val());
		formData.append("goal",$("#course_basicInfo_goal").val());
		formData.append("typeid",$("#course_basicInfo_typeid").val());
		formData.append("score",$("#course_basicInfo_score").val());
		formData.append("starttime",$("#course_basicInfo_starttime").val());
		formData.append("endtime",$("#course_basicInfo_endtime").val());
		formData.append("wfid",$("#course_basicInfo_wfid").val());
		formData.append("isOpen",$("#course_basicInfo_isOpen").attr('data-value'));
		formData.append("lecturerids",$("#editLecturer_id").val());
		formData.append("planid",$("#editQuestionnaireDlg_planId").val());
		
		formData.append("fixEmployee",document.getElementById("fixEmployee").checked);
		formData.append("fixEmpAdmin",document.getElementById("fixEmpAdmin").checked);
		formData.append("fixAdmin",document.getElementById("fixAdmin").checked);
		
		formData.append("isCommon",$("#course_basicInfo_isCommon").attr('data-value'));
		formData.append("isflowTaskOrder",$("#course_basicInfo_isflowTaskOrder").attr('data-value'));
		formData.append("coursePerHour",$("#course_basicInfo_coursePerHour").val());
		formData.append("trainType",$("#course_basicInfo_trainType").val());
		formData.append("directDeal",JSON.stringify(directDeal));
		
		var postParm={
			src:"/mainFrame/trainWeb/Course/updateBasicInfo",
			data:formData,
			callback:function(data) {
				if(type !== 'parent'){
					if (data["result"] == "success") {
						window.top.OpenMsgDlg(""+getLanguage("auto_1761")+"");
					} else{
						window.top.OpenMsgDlg(data["param"]);
					}
				}else{
					if(data["result"] !== "success" && data["param"]){
						window.top.OpenMsgDlg(getLanguage('y_0205') +'：'+data["param"]);
					}
				}
				
				return;
			},
			processData:false,
			contentType:false
		};
		PostRequestPlugin(postParm);
	}

	function course_basicInfo_isOpenChange(autoUpdate) {
		if ($("#course_basicInfo_isOpen").hasClass('switch-off')) {
			$("#courseInputDivWF").hide();
			$("#course_basicInfo_wfid").val("");
			$("#course_basicInfo_wf").val("");
			$("#course_basicInfo_wf").rules("add", {
				required : false

			})
		} else if($("#course_basicInfo_isOpen").hasClass('switch-on')){
			$("#courseInputDivWF").show();

			$("#course_basicInfo_wf").rules("add", {
				required : true
			})
			if(autoUpdate == true){//true时自动填充流程
			//自动添加最新版本的课程申请单流程
				SendRequest("/mainFrame/workflow/queryWfByType",
						function(data) { 
								$("#course_basicInfo_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
								$("#course_basicInfo_wfid").val(data["id"]);
								
						}, {"type":"ApplyAddCourseTable" });
			}
		}
	}
	$("#editLecturerInputWrap").click(function() {
		
		const ids = $("#editLecturer_id").val().split("##")
		const names = $("#editLecturer").val().split(",")
		// 打开讲师的选择对话框
		window.top.openMulSelecteTeacher(function(data) { //打开讲师选择对话框窗口
			
			if(!data){
				$("#editLecturer_id").val('');
				$("#editLecturer").val('');
				let arr = {}
				ids.map((val,index)=>{
					names.map((_e,indey)=>{
						if(val!='' && _e!='' && index==indey){
							arr[val]={
								id:val,
								name:_e
							}
						}
					})
				})
				console.log('arr',arr);
				return arr
			}
			$("#editLecturer_id").val('');
			$("#editLecturer").val('');

			var param = {
				"data" : JSON.stringify(data)
			};
			var jsonObj = '';
			var teachername = '';
			$.each(data, function(i, v) {
				teachername += v.name + ",";
				jsonObj += v.id + "##";
			});
			$("#editLecturer_id").val(jsonObj);
			$("#editLecturer").val(teachername);
		});
		
	});
	function refreshData(){
		param = {"id" :  GetRequest()["id"]};

			PostRequest(
					"/mainFrame/trainWeb/Course/basicinfo",
					function(data) {
						
						$("#course_basicInfo_name").val(data["name"]);
						$("#course_basicInfo_remark").val(data["remark"]);
						$("#course_basicInfo_goal").val(data["goal"]);
						$("#course_basicInfo_type").val(data["type"]);
						$("#course_basicInfo_score").val(data["score"]);
						$("#course_basicInfo_typeid").val(data["typeid"]);
						$("#course_basicInfo_starttime").val(data["starttime"]);
						$("#course_basicInfo_endtime").val(data["endtime"]);
						$("#course_basicInfo_wf").val(data["wf"]);
						$("#course_basicInfo_wfid").val(data["wfid"]);
						if(data["isOpen"] == 1){
							$("#course_basicInfo_isOpen").removeClass('switch-off');
							$("#course_basicInfo_isOpen").addClass('switch-on');
							$("#course_basicInfo_isOpen").attr('data-value',1);
						}else{
							$("#course_basicInfo_isOpen").removeClass('switch-on');
							$("#course_basicInfo_isOpen").addClass('switch-off');
							$("#course_basicInfo_isOpen").attr('data-value',0);
						}
						
						$("#editLecturer").val(data["lecturerNames"]);
						$("#editLecturer_id").val(data["lecturerIds"]);
						$("#editQuestionnaireDlg_plan").val(data["planname"]);
						$("#editQuestionnaireDlg_planId").val(data["planid"]);
						if(data["isCommon"] == 1){
							$("#course_basicInfo_isCommon").removeClass('switch-off');
							$("#course_basicInfo_isCommon").addClass('switch-on');
							$("#course_basicInfo_isCommon").attr('data-value',1);
						}else{
							$("#course_basicInfo_isCommon").removeClass('switch-on');
							$("#course_basicInfo_isCommon").addClass('switch-off');
							$("#course_basicInfo_isCommon").attr('data-value',0);
						}
						if(data["isflowTaskOrder"] == 1){
							$("#course_basicInfo_isflowTaskOrder").removeClass('switch-off');
							$("#course_basicInfo_isflowTaskOrder").addClass('switch-on');
							$("#course_basicInfo_isflowTaskOrder").attr('data-value',1);
						}else{
							$("#course_basicInfo_isflowTaskOrder").removeClass('switch-on');
							$("#course_basicInfo_isflowTaskOrder").addClass('switch-off');
							$("#course_basicInfo_isflowTaskOrder").attr('data-value',0);
						}
						$("#course_basicInfo_trainType").val(data["trainType"]);
						$("#course_basicInfo_coursePerHour").val(data["coursePerHour"]);

						$("#course_basicInfo_courseHour").val(data["courseHour"]);

						if(!IsNull(data["fixEmployee"]) && data["fixEmployee"] ){//学员
							$("#fixEmployee").prop("checked",true);
						}
						else{
							$("#fixEmployee").prop("checked",false);
						}
						if(!IsNull(data["fixEmpAdmin"]) && data["fixEmpAdmin"] ){//上级负责人
							$("#fixEmpAdmin").prop("checked",true);
						}
						else{
							$("#fixEmpAdmin").prop("checked",false);
						}
						if(!IsNull(data["fixAdmin"]) && data["fixAdmin"] ){//管理员
							$("#fixAdmin").prop("checked",true);
						}
						else{
							$("#fixAdmin").prop("checked",false);
						}
						if(data.directDeal&&data.directDeal.length>0){
							var str="";
							data.directDeal.forEach(e => {
								str+=e.name+";";
							});
							$("#directDeal").val(str);
						}
						directDeal=data.directDeal;
						
						course_basicInfo_isOpenChange(false);
						if(!IsNull(data["fileUrl"])){
							$("#pic-img").attr("src",data["fileUrl"]);
							$("#pic-img").show();
							$("#file_path").val(data["filePath"]);
						}else{
							$("#pic-img").hide();
							$("#file_path").val('');
						}
						
			}, param);
	}
</script>
</body>
</html>
