<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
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
						<div class="labelName"><spring:message code="auto_2467"/></div>
					</div>
					<div class="inputCont">
						<input 
							type="text"  
							id="trainClass_basicInfo_name" 
							name="trainClass_basicInfo_name"
							style="width: 100%"
							class="trainClass_basicInfo_cell  required trainClass_basicInfo_needchck required"
							placeholder='<spring:message code="0000_required"/>' 
						/>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2029"/></div>
					</div>
					<div class="inputCont">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;" ><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp"  class="trainClass_basicInfo_cell file-select-input"  />
							<input type="hidden" id="file_path" class=" trainClass_basicInfo_cell" />
						</div>
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_44"/></div>
					</div>
					<div class="inputCont">
						<input 
							type="text"  
							id="trainClass_basicInfo_remark" name="trainClass_basicInfo_remark"
							style="width: 100%"
							class="trainClass_basicInfo_cell"
						 />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="0000_5"/></div>
					</div>
					<div class="inputCont">
						<input 
							type="text"  
							id="trainClass_basicInfo_goal" 
							name="trainClass_basicInfo_goal"
							style="width: 100%"
							class="trainClass_basicInfo_cell "
						 />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_02" /></div>
					</div>
					<div class="inputCont">
						<div id="div_trainClass_basicInfo_type">
							<input readonly class="form-control required trainClass_basicInfo_cell required trainClass_basicInfo_needchck"
							id="trainClass_basicInfo_type" name="trainClass_basicInfo_type" type="text"
							placeholder='<spring:message code="0000_required" />' /> 
							<input type='hidden' id="trainClass_basicInfo_typeid" />
						</div>
					</div>
				</div>
				
				
			</div>
			<div class="right_container">
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1663"/></div>
					</div>
					<div class="inputCont switch_nav">
						<div id="trainClass_basicInfo_isOpen" class="toggle-switch switch-off">
							<div class="switch-handle"></div>
						</div>
					</div>
				</div>
				
				<div class="inputWrapCom"  id="inputDivWF">
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1664"/></div>
					</div>
					<div class="inputCont">
						<input 
							class="form-control trainClass_basicInfo_needchck" 
							type="text" readonly="readonly"
							style="width: 97% !important;"
							id="trainClass_basicInfo_wf" placeholder="<spring:message code='0000_clickselect'/>" name="trainClass_basicInfo_wf"/> 
						<input type="hidden" id="trainClass_basicInfo_wfid" />
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_652" /></div>
					</div>
					<div class="inputCont delete_nav">
						<input class="trainClass_basicInfo_cell" type="text" readonly="readonly"
							id="editQuestionnaireDlg_plan" placeholder="<spring:message code='0000_clickselect'/>" name="editQuestionnaireDlg_plan" /> <input class="trainClass_basicInfo_cell"
							type="hidden"  id="editQuestionnaireDlg_planId" />
						<span id="clearPlanId" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span> 
					</div>
				</div>
					
				<div class="inputWrapCom">
					<div class="inputLabel">
						<div class="labelName">
							<spring:message code="0000_starttime" />
						</div>
					</div>
					<div class="inputCont delete_nav">
						<input class="date-picker" id="trainClass_basicInfo_starttime" name="trainClass_basicInfo_starttime"
							type="text" placeholder="<spring:message code='0000_clickselect'/>" />
						<span id="clearStartDate" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span> 
					</div>
				</div>
				
				<div class="inputWrapCom">
					<div class="inputLabel">
						<div class="labelName">
							<spring:message code="0000_endtime" />
						</div>
					</div>
					<div class="inputCont delete_nav">
						<input class="date-picker" id="trainClass_basicInfo_endtime" type="text" placeholder="<spring:message code='0000_clickselect'/>" />
						<span id="clearEndDate" style="margin-left: 5px;cursor: pointer;">
							<img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
						</span>  
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2030"/></div>
					</div>
					<div class="inputCont" style="margin-top: 4px;"> 
						<input type="checkBox"  name="fixEmployee" id="fixEmployee" ><spring:message code="auto_1706"/></input>
						<input type="checkBox"  name="fixEmpAdmin" id="fixEmpAdmin" style="display: inline-block; margin-left: 20px !important;"><spring:message code="auto_1703"/></input>
						<input type="checkBox"  name="fixAdmin" id="fixAdmin" style="display: inline-block; margin-left: 20px !important;"><spring:message code="auto_1705"/></input>
					</div>
				</div>
			</div>
		</div>
		<div class="btn_container">
			<button  type='button' id="saveBtn" class="btn btn-primary control-label" style="margin-left:140px;"><spring:message code="auto_1217"/></button>
		</div>
		
		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	
<script type="text/javascript">
	function trainClass_basicInfo_isOpenChange(autoUpdate){
		if($("#trainClass_basicInfo_isOpen").hasClass('switch-off')){
			$("#inputDivWF").hide();

			$("#trainClass_basicInfo_wfid").val("");
			$("#trainClass_basicInfo_wf").val("");

			$("#trainClass_basicInfo_wf").rules("add",{
				required:false
				
			})
		} else if($("#trainClass_basicInfo_isOpen").hasClass('switch-on')){
			$("#inputDivWF").show();
			
			$("#trainClass_basicInfo_wf").rules("add",{
				required:true
				
			})
			if(autoUpdate == true){//true时自动填充流程
				//自动添加最新版本的课程申请单流程
				 SendRequest("/mainFrame/workflow/queryWfByType",
							function(data) { 
								 $("#trainClass_basicInfo_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
								 $("#trainClass_basicInfo_wfid").val(data["id"]);
								 
							}, {"type":"ApplyAddTrainClass" });
			}
		}
	}
	
	g_docReady =(function() {
		trainClass_basicInfo_isOpenChange(false);
		// 是否开放
		$('#trainClass_basicInfo_isOpen').on('click', function() {
			let isOpen = $('#trainClass_basicInfo_isOpen')
			isOpen.toggleClass('switch-on switch-off');
			if(isOpen.hasClass('switch-on')){
				isOpen.attr('data-value',1)
			}else{
				isOpen.attr('data-value',0)
			}
			trainClass_basicInfo_isOpenChange(true);
		});
		
		
		$("#div_trainClass_basicInfo_type").click(function() {
			OpenselectCommonTree(function(data) {

				$("#trainClass_basicInfo_typeid").val(data["id"]);
				$("#trainClass_basicInfo_type").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 1
			});
			return false;
		});
		$("#clearPlanId").click(function(e) {
			e.stopPropagation()
			$("#editQuestionnaireDlg_plan").val('');
			$("#editQuestionnaireDlg_planId").val('');
		});
		
		$('#trainClass_basicInfo_starttime').datetimepicker({
			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
		});

		$('#trainClass_basicInfo_endtime').datetimepicker({
			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
		});
		$("#clearStartDate").click(function() {
			$('#trainClass_basicInfo_starttime').val("");
		})
		$("#clearEndDate").click(function(){
			$('#trainClass_basicInfo_endtime').val("");
		})
		
		$("#editEmployeeDlg_photo").change(function() {
			if(this.files && this.files.length > 0){
				$("#file-place-name-baseInfo").text(this.files[0].name)
			}
			showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
		})
		

		checkTextLen(50)//校验输入长度为50

		$('#trainClass_basicInfo_goal').rules("add", {
			checklength: true
		});
		$('#trainClass_basicInfo_remark').rules("add", {
			checklength: true
		});
		
		
		$("#trainClass_basicInfo_wf").click(function(){
			OpenselectWorkFlowDlg(function(data){
			
				$("#trainClass_basicInfo_wf").val(data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]);
				$("#trainClass_basicInfo_wfid").val(data["id"]);
			},{id:'ApplyAddTrainClass'});
		});
		
		$("#editQuestionnaireDlg_plan").click(function(){
			OpenselecteTrainPaln(function(data){
				$("#editQuestionnaireDlg_plan").val(data["name"]);
				$("#editQuestionnaireDlg_planId").val(data["id"]);
			});
		});
		
		
		$("#saveBtn").click(function(){		
			saveBasicInfo()			
		});
		var param = {
				"id" :  GetRequest()["id"]
			};
		
			PostRequest(
					"/mainFrame/trainWeb/trainClass/basicinfo",
					function(data) {
						
						$("#trainClass_basicInfo_wf").val(data["wf"]);
							
						$("#trainClass_basicInfo_wfid").val(data["wfid"]);
						
						if(data["isOpen"] == "true"){
							$("#trainClass_basicInfo_isOpen").removeClass('switch-off');
							$("#trainClass_basicInfo_isOpen").addClass('switch-on');
							$("#trainClass_basicInfo_isOpen").attr('data-value',1);
						}else{
							$("#trainClass_basicInfo_isOpen").removeClass('switch-on');
							$("#trainClass_basicInfo_isOpen").addClass('switch-off');
							$("#trainClass_basicInfo_isOpen").attr('data-value',0);
						}
						trainClass_basicInfo_isOpenChange(false);
						
						$("#trainClass_basicInfo_name").val(data["name"]);
						$("#trainClass_basicInfo_remark").val(data["remark"]);
						$("#trainClass_basicInfo_goal").val(data["goal"]);
						$("#trainClass_basicInfo_type").val(data["type"]);
						$("#trainClass_basicInfo_typeid").val(data["typeid"]);
						$("#trainClass_basicInfo_starttime").val(data["starttime"]);
						$("#trainClass_basicInfo_endtime").val(data["endtime"]);
						
						$("#editQuestionnaireDlg_plan").val(data["planname"]);
						$("#editQuestionnaireDlg_planId").val(data["planid"]);
						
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
						
						
						if(!IsNull(data["fileUrl"])){
							$("#pic-img").attr("src",data["fileUrl"]);
							$("#pic-img").show();
							$("#file_path").val(data["filePath"]);
						}else{
							$("#pic-img").hide();
							$("#file_path").val('');
						}
						
						
					}, param);
		
	});

	function saveBasicInfo(type) {

		if(!!parseInt(sessionStorage.getItem("classPubState"))){			
			OpenMsgDlg(""+getLanguage("auto_1807")+"");
			return false;
		}
		if (!$(".trainClass_basicInfo_needchck").valid()) {
			return;
		}	
		
		var file = document.querySelector('#editEmployeeDlg_photo');
		var formData = new FormData();
		formData.append("fromFile",file.files[0]);
		formData.append("token", sGet("token"));				        
		formData.append("id",GetRequest()["id"]);
		formData.append("isopen",$("#trainClass_basicInfo_isOpen").attr('data-value'));
		formData.append("wfid",$("#trainClass_basicInfo_wfid").val());
		formData.append("name", $("#trainClass_basicInfo_name").val());
		formData.append("goal",$("#trainClass_basicInfo_goal").val());
		formData.append("remark",$("#trainClass_basicInfo_remark").val());
		formData.append("typeid",$("#trainClass_basicInfo_typeid").val());
		formData.append("planid",$("#editQuestionnaireDlg_planId").val());
		formData.append("starttime",$("#trainClass_basicInfo_starttime").val());
		formData.append("endtime",$("#trainClass_basicInfo_endtime").val());
		
		formData.append("fixEmployee",document.getElementById("fixEmployee").checked);
		formData.append("fixEmpAdmin",document.getElementById("fixEmpAdmin").checked);
		formData.append("fixAdmin",document.getElementById("fixAdmin").checked);
		
		var postParm={
			src: "/mainFrame/trainWeb/addOrEditTrainClass",
			data: formData,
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
			processData: false,                // jQuery不要去处理发送的数据
			contentType: false,                // jQuery不要去设置Content-Type请求头
		};
		PostRequestPlugin(postParm);	
	}
</script>
</body>
</html>
