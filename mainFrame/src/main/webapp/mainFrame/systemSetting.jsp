<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
		<!DOCTYPE html>
		<html>

		<head>
			<meta charset="utf-8">
			<title>Insert title here</title>
			<link rel="stylesheet" href="./css/logMessage.css">
			<style>
				.row_poi {
					display: flex;
					flex-direction: row;
					padding: 5px 0;
				}

				.td_title {
					width: 100px;
				}

				.td_content {
					flex: 1;
				}

				.width_control {
					width: 100%;
				}

				.content-li {
					display: flex;
				}

				.content-title,
				.content-op {
					flex: 1;
				}

				.class_for_img{
					display: flex;
					flex-direction: row;
				}
				.lable-photo{
					line-height: 86px;
				}
				.lable_photo_div_img{
					width: 361.23px;
					height: 94px;
					background-color: #dddddd;
					float:left;
					background: url('/mainFrame/mainFrame/images/scorll-bg2.png');
					background-size: 100% 100%;
				}
				.lable_photo_img{
					width: 361.23px;
					height: 94px;
					display: none;
				}
				.lable_form_group{
					float:left; 
					padding-top:33.5px;
					margin-left:5px;
					width: 300px;
					position: relative;
				} 
				.lable_file_form_image{
					max-width: 114px;
				}
			</style>
		</head>
		<body class="logMessage">
			<%@ include file="../commonResource/jsp/head.jsp" %>
				<div class="main-container container content" id="main-container">
					<!-- 系统配置各种配置项 -->
					<form class="form-horizontal" role="form">
						<div class="space-4"></div>
						<!-- #section:elements.form -->

						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-company"> 
								<spring:message code='z_1000'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="form-field-company" placeholder="<spring:message code='z_0347'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>

						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-socycode"> 
								<spring:message code='z_1001'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="form-field-socycode" placeholder="<spring:message code='z_0347'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>

						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-1"> 
								<spring:message code='z_0789'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="form-field-1" placeholder="<spring:message code='z_0347'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>
						<div class="space-4"></div>
						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-2"> 
								<spring:message code='z_1002'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="form-field-2" placeholder="<spring:message code='z_0347'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>
						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="trainNodeServerIP"> 
								<spring:message code='z_1003'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="trainNodeServerIP" placeholder="<spring:message code='z_0973'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>
						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="isuseInterDog">
								<spring:message code='isuseInterDog'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="checkbox" id="isuseInterDog"
									   onchange="useInterDogChange(event)"
									style="margin-top: 10px">
							</div>
						</div>
						<div class="form-group" id="showInternetDog">
							<label class="col-sm-3 control-label no-padding-right" for="internetDogIP">
								<spring:message code='internetDogIP'/>
							</label>
							<div class="col-sm-9">
								<input maxlength="50" type="text" id="internetDogIP" placeholder="<spring:message code='z_0973'/>" class="col-xs-10 col-sm-5">
							</div>
						</div>
						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right lable-photo" for="trainNodeServerIP">
								<spring:message code='z_1004'/>
							</label>
							<div class="col-sm-9 class_for_img">
									<div class="lable_photo_div_img">
										<img src="#" class="lable_photo_img" id="pic-img_1">
									</div>
									<div class="lable_form_group">
										<div class="class_for_img_btn">
											<button class="newBtn btn-search" type='button'>
												<spring:message code="auto_1531" />
											</button>
											<button class="newBtn btn-reset" id="place_image_1" type='button' onclick="reduction('1')">
												<spring:message code='z_1007'/>
											</button>

											<div id="system_name_1" class="tomit"></div>
										</div>
										<input type="file" id="systemDlg_photo_1" accept="image/png, image/jpeg, image/jpg"
											class="addModal_cell file-select-input lable_file_form_image" style="max-width: 114px;" />
										<input type="hidden" id="file_path_1" class=" addModal_cell" />
										<input type="hidden" id="img_state_1"/>
									</div>
								 
						
							</div>
						</div>

						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right lable-photo" for="trainNodeServerIP">
								<spring:message code='z_1005'/>
							</label>
							<div class="col-sm-9 class_for_img">
								 
									<div class="lable_photo_div_img">
										<img src="#" class="lable_photo_img" id="pic-img_2">
									</div>
									<div class="lable_form_group">
										<div class="class_for_img_btn">
											<button class="newBtn btn-search" type='button'>
												<spring:message code="auto_1531" />
											</button>
											<button class="newBtn btn-reset" id="place_image_2" type='button' onclick="reduction('2')">
												<spring:message code='z_1007'/>
											</button>
 
											<div id="system_name_2" class="tomit"></div>
										</div>
										<input type="file" id="systemDlg_photo_2" accept="image/png, image/jpeg, image/jpg"
											class="addModal_cell file-select-input lable_file_form_image" style="max-width: 114px;"/>
										<input type="hidden" id="file_path_2" class=" addModal_cell" />
										<input type="hidden" id="img_state_2"/>
									</div>
								 
						
							</div>
						</div>


						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right lable-photo" for="trainNodeServerIP">
								<spring:message code='z_1006'/>
							</label>
							<div class="col-sm-9 class_for_img">
								 
									<div class="lable_photo_div_img">
										<img src="#" class="lable_photo_img" id="pic-img_3">
									</div>
									<div class="lable_form_group">
										<div class="class_for_img_btn">
											<button class="newBtn btn-search" type='button'>
												<spring:message code="auto_1531" />
											</button>
											<button class="newBtn btn-reset" id="place_image_3" type='button' onclick="reduction('3')">
												<spring:message code='z_1007'/>
											</button>
											<div id="system_name_3" class="tomit"></div>
										</div>
										<input type="file" id="systemDlg_photo_3" accept="image/png, image/jpeg, image/jpg"
											class="addModal_cell file-select-input lable_file_form_image" style="max-width: 114px;" />
										<input type="hidden" id="file_path_3" class=" addModal_cell" />
										<input type="hidden" id="img_state_3"/>
									</div>
								 
						
							</div>
						</div>






						<div class="space-4"></div>
						<!-- <div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-2-1">
								 <spring:message code='z_1008'/>
							</label>
							<div class="col-sm-9">
								<input type="text" id="form-field-2-1" placeholder=" <spring:message code='y_0072'/>" class="col-xs-10 col-sm-5">
							</div>
						</div> -->
						<!-- /section:elements.form -->
						<!-- <div class="space-4"></div>
						<div class="form-group">
							<label class="col-sm-3 control-label no-padding-right" for="form-field-3"> 
								<spring:message code='z_1009'/>
							</label>
							<div class="col-sm-9">
								<input type="number" id="form-field-3" placeholder="<spring:message code='z_1010'/>"
									class="col-xs-10 col-sm-5">
								<span class="help-inline col-xs-12 col-sm-7">
									<span class="bottom"><spring:message code='z_1011'/></span>
								</span>
							</div>
						</div> -->
						<div class="form-group">
							<div class="col-sm-12" style="text-align: center;">
								<button type="button" class="btn btn-primary" id="save" ><spring:message code='auto_1217'/></button>
							</div>
							<!-- <div class="col-sm-6">
								<input type="button" id="reset" class="col-xs-10 col-sm-5"><spring:message code='auto_1247'/></input>
							</div> -->
						</div>
						<div class="space-4"></div>
					</form>
				</div>
				<script type="text/javascript">

					function useInterDogChange(param){
						debugger
						if(param.target.checked){
							$("#showInternetDog").show()
						}else{
							$("#showInternetDog").hide()
						}

					}

					var selectid = "";
					var defaultVal={
						workType:"",
						systemName:"",
						trainType:'',
						wrongRate:'',
					};


					function reduction(target){

						OpenConfirmDlg(getLanguage("z_1007")+"?", function () {
							$("#img_state_"+target).val("1");
							$("#systemDlg_photo_"+target).val("");//清空文件内容
							$("#pic-img_"+target).attr("src", "");
							$("#pic-img_"+target).hide();
							$("#system_name_"+target).text("");
							$("#place_image_"+target).hide();
							
						});

						
					}

					$(function () {
						try {
							ace.settings.check('main-container', 'fixed')
						} catch (e) { }
						//查询
						PostRequest('/mainFrame/CommonResource/selSystemSetting',
								function (data) {
									$("#form-field-company").val(data.company),
									$("#form-field-socycode").val(data.socycode),
									$("#form-field-1").val(data.workType);
									$("#form-field-2").val(data.systemName);
									$("#trainNodeServerIP").val(data.serverIP)
									$("#isuseInterDog")[0].checked = data.isuseInterDog && data.isuseInterDog == "true"?true:false
									if(data.isuseInterDog && data.isuseInterDog == "true"){
										$("#showInternetDog").show()
										$("#internetDogIP").val(data.internetDogIP)
									}else{
										$("#showInternetDog").hide()
									}

									//$("#form-field-2-1").val(data.trainType);
									//$("#form-field-3").val(data.wrongRate);

									var photoArr=['1','2','3'];

									$.each(photoArr, function(i, v) {
										if(data["fileUrl"+v]){

											var url =data["fileUrl"+v];
											$("#pic-img_"+v).attr("src",url);
											$("#system_name_"+v).text("");//url.substr(url.lastIndexOf("/") +1)
											$("#pic-img_"+v).show();
											$("#place_image_"+v).show();
										}else{
											$("#systemDlg_photo_"+v).val("");//清空文件内容
											$("#pic-img_"+v).attr("src", "");
											$("#pic-img_"+v).hide();
											$("#system_name_"+v).text("");
											$("#place_image_"+v).hide();
										}
									});

									


						});


						$("#systemDlg_photo_1").change(function () {
							if (this.files && this.files.length > 0) {
								if (!/\.(jpg|jpeg|png|JPG|PNG)$/.test(this.value)) {
									OpenConfirmDlg(getLanguage("z_1012"));
									return ;
								}

								$("#img_state_1").val("0");
								$("#system_name_1").text(this.files[0].name)
							}
							showPic(this.value, 'systemDlg_photo_1', 'file_path_1', 'pic-img_1');
							$("#place_image_1").show();
						})

						$("#systemDlg_photo_2").change(function () {
							if (this.files && this.files.length > 0) {
								if (!/\.(jpg|jpeg|png|JPG|PNG)$/.test(this.value)) {
									OpenConfirmDlg(getLanguage("z_1012"));
									return ;
								}
								$("#img_state_2").val("0");
								$("#system_name_2").text(this.files[0].name)
							}
							showPic(this.value, 'systemDlg_photo_2', 'file_path_2', 'pic-img_2');
							$("#place_image_2").show();
						})

						$("#systemDlg_photo_3").change(function () {
							if (this.files && this.files.length > 0) {
								if (!/\.(jpg|jpeg|png|JPG|PNG)$/.test(this.value)) {
									OpenConfirmDlg(getLanguage("z_1012"));
									return ;
								}
								$("#img_state_3").val("0");
								$("#system_name_3").text(this.files[0].name)
							}
							showPic(this.value, 'systemDlg_photo_3', 'file_path_3', 'pic-img_3');
							$("#place_image_3").show();
						})
						


						//保存按钮
						$("#save").click(x=>{
							OpenConfirmDlg(
								getLanguage("z_1013")+"?",
								function() {

									var serverIP=$("#trainNodeServerIP").val();

									if(!IsNull(serverIP) && !checkIPAddress(serverIP)){
										OpenMsgDlg(getLanguage("z_1014"));
										return;
									}

									var internetIP = $("#internetDogIP").val();
									if(!IsNull(internetIP) && !checkIPAddress(internetIP)){
										OpenMsgDlg(getLanguage("internetIPCheck"));
										return;
									}
									var formData = new FormData();

									var file1 = document.querySelector('#systemDlg_photo_1');
									formData.append("fromFile1",file1.files[0]);
									formData.append("imgState1",$("#img_state_1").val());//是否还原图片
									
									var file2= document.querySelector('#systemDlg_photo_2');
 									formData.append("fromFile2",file2.files[0]);
									formData.append("imgState2",$("#img_state_2").val());//是否还原图片	

									var file3 = document.querySelector('#systemDlg_photo_3');
 									formData.append("fromFile3",file3.files[0]);
									formData.append("imgState3",$("#img_state_3").val());//是否还原图片	


									let param={
										company:$("#form-field-company").val(),
										socycode:$("#form-field-socycode").val(),
										workType:$("#form-field-1").val(),
										systemName:$("#form-field-2").val(),
										trainType:$("#form-field-2-1").val(),
										serverIP:serverIP,
										internetDogIP: internetIP,
										isuseInterDog: $("#isuseInterDog")[0].checked
 									};

									formData.append("company", param.company);
									formData.append("socycode", param.socycode);
									formData.append("workType", param.workType);
									formData.append("systemName", param.systemName);
									formData.append("trainType", param.trainType);
									formData.append("serverIP", param.serverIP);
									formData.append("internetDogIP", param.internetDogIP);
									formData.append("isuseInterDog", param.isuseInterDog)
									formData.append("token", sGet("token"));

									PostRequestPlugin({
			                             			src: '/mainFrame/CommonResource/updateSystemSetting',
			                             			processData: false,
			                             			contentType: false,
			                             			needshowloading: true,
			                             			data: formData,
			                             			callback: function(data){

														if (data["result"] == "success") {
															OpenMsgDlg(getLanguage("auto_1761"));
														} else {
															OpenMsgDlg(data["param"]);
															return;
														}														 
			                             			}
			                             		});


								});
						})
						$("#reset").click(x=>{
							//重置
						})
					});
				</script>
		</body>

		</html>