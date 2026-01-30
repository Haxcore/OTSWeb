<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
</head>
<style>
	body{
		overflow-x: hidden;
	}
	.passwordDom{
		position: relative;
	}
	.visitor_viewIcon{
		position: absolute;
		right: 10px;
		top: 50%;
		transform: translateY(-50%);
		cursor: pointer;
	}
	.form-div {
		margin: 15px 0;
		width: max-content;
	}
	.sec-td {
		min-width: 211px;
	}
</style>
<body>
	<form enctype="multipart/form-data">
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/crypto-js.min.js" ></script>
		<div class="container-fluid  form-horizontal diF "  id="filterWrap" style="padding-top: 10px;">
			<div class="row-fluid diF">
				<input-wrap >
					<template  v-slot:input-label >
						<spring:message code="auto_1508"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_name" class="col-md-12 filter_cell" />
					</template>
				</input-wrap>
				<input-wrap >
					<template  v-slot:input-label >
							<spring:message code="auto_1507"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_code" class="col-md-12  filter_cell" />
					</template>
				</input-wrap>
				
				<input-wrap label="<spring:message code='auto_1623'/>">
					<template  v-slot:input-info >
						<input type="text" id="filter_company_name" class="col-md-12  filter_cell" />
					</template>
				</input-wrap>
				  </div>
				  	<div>
					<div class="btn-group pull-right load-btn" style="display:none">
						<button class="btn btn-primary "  type='button' id="query"><spring:message code="0000_query"/></button>
						<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear"/></button>
					</div>
				</div>
				</div>
			 
		</div>
		<div class="btn-group load-btn" style="width: 100%;display:none">
			<button class="btn btn-primary btn-sm"  type='button' id="inputPeople"><spring:message code="auto_1525"/></button>
			<button class="btn btn-primary btn-sm"  type='button' id="outputPeople"><spring:message code="auto_1532"/></button>
	    </div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editVisitorDlg" style="display: none">
			<ul class="nav nav-tabs">
				<li  class="active"><a id="emp_msg"
					href="#panel-1" data-toggle="tab"><spring:message code="3000_200"/></a></li>
				<li ></li>
			</ul>
        <div class="tab-content" id="tab-content">
           <div class="tab-pane active" id="panel-1">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;" border="1" 
				cellspacing="10">
				<tr>
					<td><spring:message code="4000_43" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editVisitorDlg_code" placeholder="<spring:message code='auto_1546'/>"
								name="editVisitorDlg_code"
								class="editVisitorDlg_cell    " />
						</div>
					</td>
							    
					
					<td><spring:message code="2001_16" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editVisitorDlg_name" placeholder="<spring:message code='0000_required'/>"
								name="editVisitorDlg_name"
								class="editVisitorDlg_cell required editVisitorDlg_needcheck" />
						</div>
					</td>
					
					<td rowspan="3"><spring:message code="auto_1558"/></td>

					<td rowspan="3">
					<div style="width: 159px;height: 159px;background-color: #dddddd;float:left;" id=><img src="#" style="width: 159px;height: 159px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top: 67px;margin-left:5px;width: 192px;">
							<label for="editVisitorDlg_photo" style="cursor: pointer;"><spring:message code="y_0164"/></label>
							<input type="file" id="editVisitorDlg_photo"  accept=".jpg,.png,.gif,.bmp"
								style="opacity: 0;"
								class="input_cell editVisitorDlg_cell" onchange="showPic(this.value)">
						</div>

					</td>
					
				</tr>
				<tr>
					<td><spring:message code="1000_editEmployeeDlg_userName" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
								<input type="text" id="editVisitorDlg_userName" placeholder="<spring:message code='0000_required'/>"
								name="editVisitorDlg_userName"
								class="editVisitorDlg_cell required editVisitorDlg_needcheck"  />
								
						</div>
					</td>
							<td><spring:message code="1000_editEmployeeDlg_password" /></td>
							<td class="sec-td">
								<div class="form-group form-div passwordDom">	
							<!--添加  readonly="readonly"    onfocus="this.removeAttribute('readonly');" onblur="this.setAttribute('readonly',true); 属性解决浏览器自动填充密码的问题-->			 
									<input 	
										type="text" 
										style="-webkit-text-security:disc"
										id="editVisitorDlg_password" 
										placeholder="<spring:message code='0000_required'/>"
										name="editVisitorDlg_password"
										class="editVisitorDlg_cell required editVisitorDlg_needcheck"
										readonly="readonly" 
										onfocus="this.removeAttribute('readonly');" 
										onblur="this.setAttribute('readonly',true);"/>
									<img class="visitor_viewIcon" src="/mainFrame/organizeWeb/img/view.svg" alt="" width="16" height="16">  
								</div>
													
							</td>
						</tr>

				<tr>
					<td><spring:message code="auto_1559"/></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<select id="editVisitorDlg_sex" style="width: 159px;">
								<option value="1" selected="selected"><spring:message code="1000_man"/></option>
								<option value="2"><spring:message code="1000_woman"/></option>
							</select>
						</div>
					</td>
					<td><spring:message code="auto_1466"/></td>
					<td class="form-group sec-td"">
						<div class="input-group form-div">
							<input class="form-control  editVisitorDlg_cell" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>"
								id="editVisitorDlg_birthday" type="text" />
						</div>
					</td>

				</tr>

				<tr>		
					<td><spring:message code="auto_1510"/></td>
					<td class="form-group form-div sec-td">
						<div class="input-group">
							<input class="form-control date-picker editVisitorDlg_cell editVisitorDlg_needcheck" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>"
								id="editVisitorDlg_startTime" name="editVisitorDlg_startTime" type="text" />
						</div>
					</td>
					
					<td><spring:message code="auto_1511"/></td>
					<td class="form-group form-div sec-td">
						<div class="input-group">
							<input class="form-control date-picker editVisitorDlg_cell editVisitorDlg_needcheck" readonly="readonly" placeholder="<spring:message code='0000_clickselect'/>"
								id="editVisitorDlg_endTime"  	name="editVisitorDlg_endTime" type="text" />
						</div>
					</td>	
					
					<td><spring:message code="auto_637"/></td>

					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editVisitorDlg_company" readOnly
								name="editVisitorDlg_company"
								class="editVisitorDlg_cell required  editVisitorDlg_needcheck"
							placeholder="<spring:message code='auto_1560'/>"
								 /> <input type="hidden"
								id="editVisitorDlg_company_id" class="editVisitorDlg_cell" />

						</div>
					</td>		
			 <tr>
				
					
					
					<td><spring:message code="1000_CertificateType"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

                          <select id="editVisitorDlg_certificateType" name="editVisitorDlg_certificateType"
											class="editVisitorDlg_cell"  style="width: 159px">
								</select>

						</div>

					</td>
				
					<td><spring:message code="auto_1563"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editVisitorDlg_certificateNumber"
								name="editVisitorDlg_certificateNumber"
								class="editVisitorDlg_cell      " />

						</div>

					</td>
					
					 <td><spring:message code="auto_1564"/></td>

					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editVisitorDlg_officePhone" name=""
								editVisitorDlg_officePhone""
								class="editVisitorDlg_cell " />

						</div>

					</td>
			 </tr>
			 <tr>	 
			 
			
					<td><spring:message code="auto_1565"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editVisitorDlg_phone"
								name="editVisitorDlg_phone" class="editVisitorDlg_cell      " />

						</div>

					</td>
					
				   <td><spring:message code="auto_1566"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editVisitorDlg_Email"
								name="editVisitorDlg_Email" class="editVisitorDlg_cell      " />

						</div>

					</td>        

					<td><spring:message code="auto_1567"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editVisitorDlg_address"
								name="editVisitorDlg_address"
								class="editVisitorDlg_cell      " />

						</div>

					</td>
				</tr>
			</table>
			</div>
			</div>
	    </div>
	</div>
		<div id="inputVisitorsDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>					
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px;height:250px;">
							<div class="el-dialog__body">
								<section data-v-cbc705a8="" style="height: 210px;">
									<div data-v-cbc705a8=""
										class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
										<div data-v-cbc705a8=""
											class="el-steps el-step-groups el-steps--vertical">
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="margin-right: 0px;">
															<i class="el-step__line-inner"
																style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_1624"/></p>
												    <a  href="/mainFrame/Organize/downloadVisitorModule" class="mt-10 inlineBlock"  >											
														<button  type="button"  id="down"
															class="el-button el-button--primary el-button--mini">
															<!---->
															<!---->
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													 </a> 
													
												</div>
											</div>
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical is-flex"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_1625"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
													<div data-v-cbc705a8="" class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data" id="eform">
																<button data-v-cbc705a8="" type="button" id="choose"
																	class="el-button el-button--primary el-button--small">
																	<!---->
																	<!---->
																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"  accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text" id="uploadList">															 
														</ul>
													</div>
												</div>
											</div>
										</div>
									</div>
								</section>
							</div>
						</div>
					</td>
				</tr>		
			</table>
		</div>
	</form>
	<script type="text/javascript">
	var g_sortname = "";
    var g_sortorder = "";
	var g_rows = 10;
	var visitor_viewFlag = false
	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}

		$(function() {
					
			var filterWrapVue = new Vue({
				el:"#filterWrap",
				data: function() {
					return {}
				}
			})
			/* getModelDropDownList('editVisitorDlg_politicalStatus','OrgPeolplemgrPoliticsID');//政治面貌下拉框数据
			getModelDropDownList('editVisitorDlg_nation','OrgPeolplemgrNationID');//民族下拉框数据 */
			getModelDropDownList('editVisitorDlg_certificateType','OrgCertificateTypeID');//证件类型下拉框数据
			
			$("#choose").click(function() {
				$("#chooseFile").trigger("click");
			});
			
			 $("#chooseFile").on('change',function() {
				 var file=$("#chooseFile").val();
				var fileName=getFileName(file);
					function getFileName(o){
						var pos=o.lastIndexOf("\\");
						return o.substring(pos+1);
					}			
					$("#uploadList").empty();
					$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"+												 
							"<a class='el-upload-list__item-name'>"+
					      "<i class='el-icon-document'></i>"+
					      "<span >"+fileName+"</span> </a>"+													
					     "</li> ").appendTo($("#uploadList"));	
			 });
			 
			$("#query").click(function() {
				var param =getfilterdata();
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
				
				console.log("filter_state.val():"+$("#filter_state").val());
			});
			$("#inputPeople").click(function() {	
				 if (!hasRight("2000ImportVisitor")     ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputVisitorsDlg").dialog("open");
			});
			$("#outputPeople").click(function() {	
				 if (!hasRight("2000ExportVisitor")       ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				getExportEmplpyeesFileData();
			});
			
			
			
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			$("#editVisitorDlg_company").click(function() {
				OpenSelecteVisitorCompany(function(data) {
					$("#editVisitorDlg_company_id").val(data["ID"]);
					$("#editVisitorDlg_company").val(data["Name"]);
					
					$("#editVisitorDlg_quartersid").val("");
					$("#editVisitorDlg_quarters").val("");
					
					
				});
			});
			
			
			$('#editVisitorDlg_birthday').datepicker({
				language: getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format: "yyyy-m"
			})
			
			$('.date-picker').datepicker({
				language: getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format: "yyyy-mm-dd"
			})
			
			$.validator.addMethod(
							"base_compareDate",
							function(value, element) {
								var startDate = $('#editVisitorDlg_startTime')
										.val();
								var endDate = $('#editVisitorDlg_endTime')
										.val();

								if (IsNull(startDate) || IsNull(endDate)) {
									return true;
								}
								return new Date(Date.parse(startDate.replace(
										"-", "/"))) <= new Date(Date
										.parse(endDate.replace("-", "/")));
							}, ""+getLanguage("auto_1626")+"");

 			$('#editVisitorDlg_startTime').rules("add", {
				base_compareDate : true
			});
			$('#editVisitorDlg_endTime').rules("add", {
				base_compareDate : true
			}); 
					
			
			$("#editVisitorDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : getClientWidth() - 200,
								height : getClientHeight() - 80,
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
												if (!$(".editVisitorDlg_needcheck").valid()) {
													return;
												}
												
												var file = document.querySelector('#editVisitorDlg_photo');
												var formData = new FormData();
										        formData.append("fromFile",file.files[0]);
										        formData.append("token", sGet("token"));				        
										        formData.append("code",  encrypt($("#editVisitorDlg_code").val()));
										        formData.append("name" , encrypt($("#editVisitorDlg_name").val()));
										        formData.append("userName",  encrypt($("#editVisitorDlg_userName").val()));
										        formData.append("password" ,  encrypt($("#editVisitorDlg_password").val()));
										        formData.append("sex", encrypt($("#editVisitorDlg_sex").val()));
										        formData.append("birthDay", encrypt($("#editVisitorDlg_birthday").val()));

										        formData.append("effectiveStartDate", encrypt($("#editVisitorDlg_startTime").val()));
										        formData.append("effectiveEndDate", encrypt($("#editVisitorDlg_endTime").val()));
										        formData.append("depid", encrypt($("#editVisitorDlg_company_id").val()));
										        
										   
										        formData.append("certificateType", encrypt($("#editVisitorDlg_certificateType").val()));
											    formData.append("certificateNumber", encrypt($("#editVisitorDlg_certificateNumber").val()));
											    formData.append("officePhone", encrypt($("#editVisitorDlg_officePhone").val()));													
											    formData.append("Email", encrypt($("#editVisitorDlg_Email").val()));
											    formData.append("phone", encrypt($("#editVisitorDlg_phone").val()));
											    formData.append("address", encrypt($("#editVisitorDlg_address").val()));	
											    
											    formData.append("fromVisitor","isVisitor");
												
												if ($("#editVisitorDlg").dialog("option","title") == g_edit) {
													
											    formData.append("id",editId);	
												}
												PostRequestPlugin({
													src:"/mainFrame/Organize/addOrEditEmployee",
													processData:false,
													contentType:false,
													needshowloading: true,
													data:formData,
													callback: function(data) {
														HidenLoading();
														if (data["result"] == 'Failed') {
															 OpenMsgDlg(data["param"]); 
															return;
														}else if(data["result"] == 'success'){
															reloadjqgrid();
															$("#editVisitorDlg").dialog("close");
															resetValidator()
														}			
											
													  $('.editVisitorDlg_cell').val('');																							  
													  $("#editVisitorDlg_photo").val("");
													  $("#pic-img").hide();
													}
												})                           		                                  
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
			$("#inputVisitorsDlg")
			.dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : 800,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : ""+getLanguage("auto_1525")+"",
						buttons : [
									{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier btn-visitorMsg-ok",
									click : function() {
										console.log($('#chooseFile').val());
										$(".btn-visitorMsg-ok").attr("disabled",true);
										if(IsNull($('#chooseFile').val())){
											OpenMsgDlg(""+getLanguage("auto_1539")+"");
											$(".btn-visitorMsg-ok").removeAttr("disabled");
											return;
										}
										//ShowLoading();
										var file = document.querySelector('#chooseFile');
										var formData = new FormData();
										formData.append("token", sGet("token"));
								        formData.append("fromFile",file.files[0]);
								        console.log(formData);
								        PostRequestPlugin({
											src:"/mainFrame/Organize/importVisitorsDataFile",
											processData:false,
											contentType:false,
											needshowloading: true,
											data:formData,
											callback: function(data) {
												/* 	callback(data,"#addModal"); */
												$(".btn-visitorMsg-ok").removeAttr("disabled");
												HidenLoading();
												if (data["result"] == 'Failed') {
													 OpenBigMsgDlg(data["param"]); 
									 
												}else if(data["result"] == 'success'){
													reloadjqgrid();//刷新表格
													OpenMsgDlg(""+getLanguage("auto_1474")+"");
												}			
												$('#chooseFile').val('');
												$("#uploadList").empty();
											},
										})  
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
			$("#grid-table").cacheGrid(
					{
						url : '/mainFrame/Organize/queryEmployee',
						datatype : 'local',
						mtype : 'post',
						height : 250,
						width : getContentWidth() - 30,
						shrinkToFit: false,
						postData : {
							"querycolumn" : JSON.stringify([ 'id','photo','name','code', 'userName', 'sex', 'birthDay','effectiveStartDate', 
								'effectiveEndDate','dep','depid', 'certificateTypeID','certificateType','certificateNumber','officePhone','phone','Email', 'address','password']),
							"idcolumn" : "id",
							"fromVisitor" : 'isVisitor'
						},
					colNames : [ 'ID', ''+getLanguage('auto_1558')+'',''+getLanguage('2001_16')+'', ''+getLanguage('4000_43')+'', ''+getLanguage('auto_1574')+'', ''+getLanguage('auto_1559')+'',''+getLanguage('auto_1466')+'',''+getLanguage('auto_1510')+'',''+getLanguage('auto_1511')+'',''+getLanguage('auto_637')+'',''+getLanguage('auto_637')+'id','certificateTypeID',''+getLanguage('1000_CertificateType')+'',''+getLanguage('auto_1563')+'',''+getLanguage('auto_1564')+'',''+getLanguage('auto_1565')+'',''+getLanguage('auto_1566')+'',''+getLanguage('auto_1567')+'','password'],
						colModel : [ {
							name : 'id',
							width : 60,
							hidden : true,
							sorttype : "int",
							editable : true
						}, {
							name : 'photo',
							width : 50,
							formatter:imageFormat,
							sortable: false
						},{
							name : 'name',
							width : 100
						}, {
							name : 'code',
							width : 100
						}, {
							name : 'userName',
							width : 100
						},{
							name : 'sex',
							width : 100,
							formatter:'select',
							editoptions:{value:"1:"+getLanguage("1000_man")+";2:"+getLanguage("1000_woman")+""}		
						}, {
							name : 'birthDay',
							width : 100
						},{
							name : 'effectiveStartDate',
							width : 100 						 
						},{
							name : 'effectiveEndDate',
							width : 100 						 
						},{
							name : 'dep',
							width : 100		 
						},{
							name : 'depid',
							width : 100,hidden:true			 
						},{
							name : 'certificateTypeID',
							width : 100,hidden:true			 
						},{
							name : 'certificateType',
							width : 100 				 
						},{
							name : 'certificateNumber',
							width : 100 				 
						},{
							name : 'officePhone',
							width : 100 				 
						},{
							name : 'phone',
							width : 100 						 
						},{
							name : 'Email',
							width : 100 						 
						},{
							name : 'address',
							width : 100 					 
						},{
							name:'password',
							hidden : true, 
						} 						 
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],				
						sortname:"code",
						sortorder:'asc',
						pager : $("#grid-pager"),
						multiselect : true,
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
					    gridComplete: function () {
					    	 g_rows = this.p.rowNum;
			                 g_sortname = this.p.sortname;
			                 g_sortorder = this.p.sortorder;
				            $(".head-pic").each(function (index, value) {      	
				                $(value).qtip({
				                    content: {
				                        text: $("<img width=200 height=200 src=" + $(value).attr("src") + "  ></img>")
				                    }, style: {
				                        classes: 'qtip-light'
				                    }
				                });

				            });
				        }
					}, "visitor_mgr_grid_cache");

			var editId="";
			$("#grid-table").jqGrid(
					'navGrid',
					"#grid-pager",
					{ //navbar options
						edit :hasRight("2000VisitorMgr_edit")      ,
						editicon : 'ace-icon fa fa-pencil blue',
						add : hasRight("2000VisitorMgr_add")        ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							
							var rowData = $jqgried.jqGrid('getRowData',
									selectid[0]);
							$("#editVisitorDlg_code").val(rowData["code"]);
							$("#editVisitorDlg_name").val(rowData["name"]);
						
							
							
							 $("#editVisitorDlg_Email").val(rowData["Email"]);
							 
							 $("#editVisitorDlg_phone").val(rowData["phone"]);
							 
							 $("#editVisitorDlg_address").val(rowData["address"]);
							
							 
							
							
					 		editId=$("#grid-table").jqGrid('getGridParam','selarrrow')[0];
							
							$("#editVisitorDlg_userName").val(rowData["userName"]);
							$("#editVisitorDlg_password").val(Decrypt(rowData["password"]));
							$("#editVisitorDlg_company").val(rowData["dep"]);
							$("#editVisitorDlg_company_id").val(rowData["depid"]);
							 $("#editVisitorDlg_sex").val(rowData["sex"]);
							 $("#editVisitorDlg_birthday").val(rowData["birthDay"]);
							 $("#editVisitorDlg_startTime").val(rowData["effectiveStartDate"]);
							 $("#editVisitorDlg_endTime").val(rowData["effectiveEndDate"]);
							 
							 $("#editVisitorDlg_certificateType").val(rowData["certificateTypeID"]);
							 $("#editVisitorDlg_certificateNumber").val(rowData["certificateNumber"]);
							 $("#editVisitorDlg_officePhone").val(rowData["officePhone"]);	
							 					 							    
							 $("#pic-img").attr("src",  $(rowData["photo"]).attr('src'));
							 $("#pic-img").show();
												
							
							$("#editVisitorDlg").dialog("option", "title",
									g_edit);
							resetValidator()
							$("#editVisitorDlg").dialog("open");
						},
						addfunc : function() {
						 
							  $('.editVisitorDlg_cell').val('');
							  $("#editVisitorDlg_sex").val("1");//初始化选择器											  
							  $("#editVisitorDlg_photo").val("");
							  $("#pic-img").hide();
							  								
							
							$("#editVisitorDlg").dialog("option", "title",
									g_add);
							resetValidator()
							$("#editVisitorDlg").dialog("open");
					
						},
						del : hasRight("2000VisitorMgr_del")      ,
						delfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {

								OpenMsgDlg(getLanguage("auto_2671"));
								return;
							}							
							
							var param = {
								"ids" : JSON.stringify(selectid)
							};
	                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
							PostRequest("/mainFrame/Organize/delEmployee",
									function(data) {
										if (data["result"] == 'Failed') {
											OpenMsgDlg(data["param"]);
										}
										reloadjqgrid();
									}, param);
	                        });
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			reloadjqgrid();
			$(".load-btn").show();	

		});
		function iframeResizeLoad() {
			console.error(""+getLanguage("auto_1575")+"resize"+getLanguage("auto_1576")+" VisitorMgr");
			resizeGirdHeight("grid-table");
		}
		function reloadjqgrid() {
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		
		function getExportEmplpyeesFileData() {
		/* 	console.log("getExportEmplpyeesFileData");
			var alink=document.createElement('a');
			alink.href="/mainFrame/Organize/exportVisitorsDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink); */
			//根据表格筛选导出
			OpenExportDlg(function(param){
			  var filter = getfilterdata();
			  filter["fromVisitor"]="isVisitor";//标识访客
              filter["sord"] = g_sortorder;
              filter["sidx"] = g_sortname;
              if (param["type"] != "all") { 
            	  filter["rows"] =g_rows;
                 filter["start"] =  param["start"] ;
                 filter["end"] =  param["end"] ;
              }//else{
            	//  	filter["page"] =  1;
               	//	filter["rows"] =  10000;  
             // }
              turnpage('/mainFrame/Organize/exportVisitorsDataFile', filter);
			});
			
		}
		
		 function imageFormat(cellvalue, options, rowObject) {
			if(!IsNull(cellvalue)){
				  return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
			}else
				 return '<img src="/mainFrame/commonResource/images/default_photo.png"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
		}
		
		 function showPic(filename) {
			var file = document.getElementById("editVisitorDlg_photo").files[0];
			if (IsNull(file)) {
				//$("#pic-img").hide();
				return;
			}
			var flag = false; //状态
			var arr = [ "jpg", "png", "gif" ,"bmp"];
			//取出上传文件的扩展名
			var index = filename.lastIndexOf(".");
			var ext = filename.substr(index + 1);
			console.log("ext:" + ext + ",filename:" + filename);
			//循环比较
			for (var i = 0; i < arr.length; i++) {
				if (ext.toLowerCase() == arr[i].toLowerCase()) {
					flag = true; //一旦找到合适的，立即退出循环
					break;
				}
			}
			//条件判断
			if (!flag) {//文件名不合法，不做显示处理
				$("#pic-img").hide();
			    return;
			}
			var re = new FileReader();
			re.readAsDataURL(file);
			re.onload = function(re) {
				$("#pic-img").show();
				$("#pic-img").attr("src", re.target.result);
			}
		}

		function resizePageDegreePageframe()
		{
			
			$("#panel-2").css("height", ((getClientHeight() - 100)- $("#panel-2").offset().top  - $("#panel-2").height()- 110 )+"px");
			
			$("#panel-1").css("height", (($("#panel-2").height())+"px"));
			$("#panel-3").css("height", (($("#panel-2").height())+"px"));
			
			$("#pageDegreePage").css("height", ($("#panel-2").height()- 30 )+"px");
			$("#pageHonorPage").css("height", ($("#panel-3").height()- 30 )+"px");
		 
		}
		
		function getfilterdata()
		{
			return {
				"code" : $("#filter_code").val(),
				"name" : $("#filter_name").val(),
				"departName" : $("#filter_company_name").val()
			};
		}

		function Decrypt(text) {
		
			const key = CryptoJS.enc.Utf8.parse('SUPCONOTSWEB4DES'); 

			let decrypted = CryptoJS.DES.decrypt(text, key, {
				mode: CryptoJS.mode.ECB,
				padding: CryptoJS.pad.Pkcs7
			}).toString(CryptoJS.enc.Utf8); 


			return decrypted
		}
		
		$('.visitor_viewIcon').click(function() {
			visitor_viewFlag = !visitor_viewFlag
			if(visitor_viewFlag){
				$('#editVisitorDlg_password').css('-webkit-text-security', 'none');
			}else{
				$('#editVisitorDlg_password').css('-webkit-text-security', 'disc');

			}
		})

	</script>
</body>
</html>
