<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>

<style>
	.baseInfo_exam .inputWrapCom .inputCont input[type="text"]{
		max-width:100%;
	}
	.inputWrapCom .inputLabel{
		width: 145px !important;
	}
</style>
</head>

<body>
 <div class="baseInfo_exam">
	<div id="filter" class="container-fluid  form-horizontal"
		style="margin-top: 10px">
		<form class="baseInfoExamPage">
			<div class="row-fluid ">
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1808"/>: </div>
					</div>
					<div class="inputCont">
						<input class="form-control" id="examinationName" type="text" required />
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2029"/>: </div>
					</div>
					<div class="inputCont">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;"><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px; position: relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px:"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp"  class="file-select-input"/>
							<input type="hidden" id="file_path"  />
						</div>
					</div>
				</div>
			    
			    <div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_02"/>: </div>
					</div>
					<div class="inputCont">
						<input type="text" readonly="readonly" class="form-control" id="addExaminationType" ></input>
						<input type="hidden" class="form-control" id="addExaminationTypeId"></input>	
					</div>
				</div>

				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_1663"/>：</div>
					</div>
					<div class="inputCont">
						<select class="course_basicInfo_cell" id="examination_basicInfo_isOpen" name="examination_basicInfo_isOpen" style="width: 100%">
							<option value="1" ><spring:message code="auto_676"/></option>
							<option value="0"><spring:message code="auto_677"/></option>
						</select>
						<a class="fa fa-question" data-toggle="tooltip" title="<spring:message code='x_0442'/>"></a>
 						
					</div>
				</div>
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="y_0022"/>：</div>
					</div>
					<div class="inputCont">
						<select class="course_basicInfo_cell" id="examination_basicInfo_isLevelBank" name="examination_basicInfo_isLevelBank" style="width: 100%">
							<option value="true" ><spring:message code="auto_676"/></option>
							<option value="false"><spring:message code="auto_677"/></option>
						</select>
 						
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="4000_44"/>: </div>
					</div>
					<div class="inputCont">
						<input class="form-control" id="profile" type="text" />
					</div>
				</div>
				
				<div class="inputWrapCom" >
					<div  class="inputLabel" > 
						<div class="labelName"><spring:message code="auto_2030"/> </div>
					</div>
					<div class="inputCont">
						<div class="input-group">
						 	<input type="checkBox"  name="fixEmployee" id="fixEmployee"><spring:message code="auto_1710"/></input>
						 	<input type="checkBox"  name="fixEmpAdmin" id="fixEmpAdmin"><spring:message code="auto_1703"/></input>
						 	<input type="checkBox"  name="fixAdmin" id="fixAdmin"><spring:message code="auto_1709"/></input>
						</div>
					</div>
				</div>
				<div class="row-fluid form-group" style="margin-left: 140px">
					<button  type='button' id="saveBtn" class="btn btn-primary control-label"><spring:message code="auto_1217"/></button>
				</div>
			</div>
		
		</form>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
</body>
<script type="text/javascript">

	var pState=parseInt(GetRequest()["pState"]);//考试发布状态
	var id=sessionStorage.getItem("examinationId");
	var parentId = GetRequest()["id"];

	$(function(){
		$("[data-toggle='tooltip']").tooltip();
		var id=sessionStorage.getItem("examinationId");
		var parentId = GetRequest()["id"];
		//初始化基本信息
		var param = {"id" : id};
		$("#pic-img").hide();
		$("#file_path").val('');

		PostRequest("selectExaminationById",function(data){
			
			$("#examinationName").val(data["name"]);
			$("#profile").val(data["profile"]);
			$("#addExaminationType").val(data["type"]);
			$("#addExaminationTypeId").val(data["typeId"]);
			 
			$("#examination_basicInfo_isOpen").val( IsNull(data["isOpen"]) ||  data["isOpen"] === false ? "0" : "1" );
			$("#examination_basicInfo_isLevelBank").val( IsNull(data["isLevelBank"]) ||  data["isLevelBank"] == false ? "false" : "true" );
			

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
			
		},param);
		// 图片上传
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
		
		$("#addExaminationType").click(function(){
			let currentValue = $("#addExaminationTypeId").val()
			OpenselectCommonTree(function(data){
				$("#addExaminationTypeId").val(data["id"]);
				$("#addExaminationType").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 3
			});
		})
		
		if(!IsNull(parent.resizeBaseInformationframe)){
			parent.resizeBaseInformationframe();
		}
	});
	function saveBasicInfo(type) {
		if(!!parseInt(sessionStorage.getItem("examPubState"))){			
			OpenMsgDlg(""+getLanguage("auto_1807")+"");
			return false;
		}
		
		if(!$(".form-control").valid()){
			return;
		}

		var file = document.querySelector('#editEmployeeDlg_photo');
		var formData = new FormData();
		formData.append("fromFile",file.files[0]);
		formData.append("token", sGet("token"));				        
		formData.append("id",id);
		formData.append("name",$("#examinationName").val());
		formData.append("typeId",$("#addExaminationTypeId").val());
		formData.append("profile", $("#profile").val());
		formData.append("isOpen", $("#examination_basicInfo_isOpen").val());
		formData.append("isLevelBank", $("#examination_basicInfo_isLevelBank").val());
		
		formData.append("fixEmployee",document.getElementById("fixEmployee").checked);
		formData.append("fixEmpAdmin",document.getElementById("fixEmpAdmin").checked);
		formData.append("fixAdmin",document.getElementById("fixAdmin").checked);
		
		var postParm={
			src:"updateExamination",
			data : formData,
			callback:function(data) {
				if(type !== 'parent'){
					callbackFunction(data);
				}	
			},
			processData: false,                // jQuery不要去处理发送的数据
			contentType: false,                // jQuery不要去设置Content-Type请求头
		};
		PostRequestPlugin(postParm);
	}
		
	//回调函数
	function callbackFunction(data){
		OpenMsgDlg(data["param"]);
	}
</script>
</html>
