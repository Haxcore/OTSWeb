<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.baseInfoPage .inputWrapCom .inputCont input[type="text"]{
		max-width: auto;
	}
</style>
</head>
<body>
	<form class="baseInfoPage">
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="4000_01" /></div>
			</div>
			<div class="inputCont">
				<input type="text"  
				id="questionnaire_basicInfo_name" name="questionnaire_basicInfo_name"
				style="width: 100%"
				class="questionnaire_basicInfo_cell  required questionnaire_basicInfo_needchck required"
				placeholder='<spring:message code="0000_required"/>' />
			</div>
		</div>
		<div class="inputWrapCom" ">
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="auto_2029"/></div>
			</div>
			<div class="inputCont">
				<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;" ><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
				<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
					<div>
						<button class="file-place-btn"><spring:message code="auto_1531"/></button>
						<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px:"></div>
					</div>
					<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp" class="file-select-input" 
						class="questionnaire_basicInfo_cell"  />
					<input type="hidden" id="file_path" class=" questionnaire_basicInfo_cell" />
				</div>
			</div>
		</div>
		<div class="inputWrapCom">
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="4000_44"/></div>
			</div>
			<div class="inputCont">
				<input 
					type="text"  
					id="questionnaire_basicInfo_remark" name="questionnaire_basicInfo_remark"
					style="width: 100%"
					class="questionnaire_basicInfo_cell"
				 />
			</div>
		</div>
		<div class="inputWrapCom">
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="4000_02" /></div>
			</div>
			<div class="inputCont">
				<div class=" input-group" id="div_questionnaire_basicInfo_type">
					<input readonly="readonly" 
						class="form-control required questionnaire_basicInfo_cell required questionnaire_basicInfo_needchck"
						id="questionnaire_basicInfo_type" name="questionnaire_basicInfo_type"
						type="text"
						placeholder='<spring:message code="0000_required" />' /> <input
						type='hidden' id="questionnaire_basicInfo_typeid" /> <span
						class="input-group-addon"> <i
						class="fa fa-binoculars bigger-110"></i>
					</span>
				</div>
			</div>
		</div>
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="0000_starttime" /></div>
			</div>
			<div class="inputCont">
				<div class="input-group">
					<input class="form-control date-picker questionnaire_basicInfo_needchck"  
						id="questionnaire_basicInfo_starttime"
						name="questionnaire_basicInfo_starttime" type="text"
						placeholder="yyyy-MM-dd HH:mm"
						
					  /> <span id="questionnaire_basicInfo_starttimeIcon"
						class="input-group-addon"> <i
						class="fa fa-calendar bigger-110"></i>
					</span>
				</div>

			</div>
		</div>
		
		<div class="inputWrapCom">
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="0000_endtime" /></div>
			</div>
			<div class="inputCont">
				<div class="input-group">
					<input class="form-control date-picker questionnaire_basicInfo_needchck" 
						id="questionnaire_basicInfo_endtime" name="questionnaire_basicInfo_endtime" type="text"
						placeholder="yyyy-MM-dd HH:mm"
						   /> <span id="questionnaire_basicInfo_endtimeIcon"
						class="input-group-addon"> <i
						class="fa fa-calendar bigger-110"></i>
					</span>
				</div>
			</div>
		</div>
		<div class="inputWrapCom" >
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="auto_2030"/></div>
			</div>
			<div class="inputCont">
				<div class="input-group">
					 	<input type="checkBox"  name="fixEmployee" id="fixEmployee"><spring:message code="auto_1714"/></input>
					 	<input type="checkBox"  name="fixEmpAdmin" id="fixEmpAdmin"><spring:message code="auto_1703"/></input>
					 	<input type="checkBox"  name="fixAdmin" id="fixAdmin"><spring:message code="auto_1713"/></input>
				</div>
			</div>
		</div>
		<div class="inputWrapCom">
			<div  class="inputLabel" > 
				<div class="labelName"><spring:message code="auto_2377"/></div>
			</div>
			<div class="inputCont">
				<select id="isAnonymous" style="width:140px">
					<option value="0"><spring:message code="auto_677"/></option>
					<option value="1"><spring:message code="auto_676"/></option>
				</select>
			</div>
		</div>
		<button  type='button' id="saveBtn" class="btn btn-primary control-label" style="margin-left: 140px;"><spring:message code="auto_1217"/></button>
		
	</form>
	<script type="text/javascript">
		$(function() {
			var langStr = getLangCode();
			var datePickerLang = langStr === "en" ? "en-US" : "zh-CN";
			if(GetRequest()["type"] == "forCourse")
			{
			$(".forSingle").hide();
			}
			$("#editEmployeeDlg_photo").change(function() {
				if(this.files && this.files.length > 0){
            		$("#file-place-name-baseInfo").text(this.files[0].name)
            	}
				showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
			})

			$("#saveBtn").click(function(){

				saveBasicInfo()
			});

			$.validator.addMethod(
			            "questionnaire_basicInfo_compareDate",
			            function (value, element) {
			            	 
			            var startDate = $('#questionnaire_basicInfo_starttime').val();
			            var endDate = $('#questionnaire_basicInfo_endtime').val();
			            
			            
			            if(!IsNull(startDate) && !IsNull(endDate))
			            	{
			            	return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date.parse(endDate.replace("-", "/")));            	
			            	}
			return true;
			            },
			            ""+getLanguage("auto_2033")+""
			    );
			  
			  $('#questionnaire_basicInfo_starttime').rules("add",{
				  questionnaire_basicInfo_compareDate:true
			  });
			  
			  $('#questionnaire_basicInfo_endtime').rules("add",{
				  questionnaire_basicInfo_compareDate:true
			  }); 
			  
			$("#div_questionnaire_basicInfo_type").click(function() {
				OpenselectCommonTree(function(data) {

					$("#questionnaire_basicInfo_typeid").val(data["id"]);
					$("#questionnaire_basicInfo_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 4
				});

			});
			$('#questionnaire_basicInfo_starttime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: datePickerLang
			});

			$('#questionnaire_basicInfo_endtime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: datePickerLang
			});
			
			$("#questionnaire_basicInfo_starttimeIcon").click(function() {
				$('#questionnaire_basicInfo_starttime').trigger("focus");
			})
			$("#questionnaire_basicInfo_endtimeIcon").click(function(){
				$('#questionnaire_basicInfo_endtime').trigger("focus");
			})
			
			var param = {
					"id" :  GetRequest()["id"]
				};
				PostRequest(
						"/mainFrame/trainWeb/queryQuestionnaire_basicinfo",
						function(data) {
							
							$("#questionnaire_basicInfo_name").val(data["name"]);
							$("#questionnaire_basicInfo_remark").val(data["remark"]);
							$("#questionnaire_basicInfo_type").val(data["type"]);
							$("#questionnaire_basicInfo_typeid").val(data["typeid"]);
							$("#questionnaire_basicInfo_starttime").val(data["starttime"]);
							$("#questionnaire_basicInfo_endtime").val(data["endtime"]);
							
							  $("#isAnonymous").val( data["isAnonymous"]);
									
							if(!IsNull(data["fileUrl"])){
								$("#pic-img").attr("src",data["fileUrl"]);
								$("#pic-img").show();
								$("#file_path").val(data["filePath"]);
							}else{
								$("#pic-img").hide();
								$("#file_path").val('');
							}
							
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
						}, param);
			
		});

		function saveBasicInfo(type) {
			
			if (typeof (GetRequest()["type"]) != 'undefined' && (GetRequest()["type"] == "forCourse" || GetRequest()["type"] == "forCourseNaire")) {//来自于课程
				if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				}
			}else  if(!!parseInt(sessionStorage.getItem("questionnairePubState"))){			
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
			}
			
			if (!$(".questionnaire_basicInfo_needchck").valid()) {
					
				return;
			}						 		
			
			var file = document.querySelector('#editEmployeeDlg_photo');
			var formData = new FormData();
			formData.append("fromFile",file.files[0]);
			formData.append("token", sGet("token"));					        
			formData.append("name",$("#questionnaire_basicInfo_name").val());
			formData.append("remark",$("#questionnaire_basicInfo_remark").val());
			formData.append("typeid",$("#questionnaire_basicInfo_typeid").val());
			formData.append("starttime",$("#questionnaire_basicInfo_starttime").val());
			formData.append("endtime",$("#questionnaire_basicInfo_endtime").val());
			formData.append("id",GetRequest()["id"]);
			
			formData.append("fixEmployee",document.getElementById("fixEmployee").checked);
			formData.append("fixEmpAdmin",document.getElementById("fixEmpAdmin").checked);
			formData.append("fixAdmin",document.getElementById("fixAdmin").checked);
			
			formData.append("isAnonymous",$("#isAnonymous").val());
			
			
			var postParm={
				src:"/mainFrame/trainWeb/editQuestionnaire",
				data : formData,
				callback:  function(data) {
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
				},
				processData: false,                // jQuery不要去处理发送的数据
				contentType: false,                // jQuery不要去设置Content-Type请求头
					
			};
			PostRequestPlugin(postParm);
		}
	</script>
</body>
</html>
