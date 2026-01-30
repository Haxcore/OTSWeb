<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
</head>
<style>
	body{
		overflow-x: hidden;
	}
	.passwordDom{
		position: relative;
	}
	.viewIcon{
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
	.ui-jqgrid .ui-jqgrid-btable td {
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
</style>
<body class="EmployeeMgrBodyDom">
	<form enctype="multipart/form-data">
	    <%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/crypto-js.min.js" ></script>

		<div class="container-fluid  form-horizontal diF "  id="filterWrap" style="padding-top: 10px;">
			<filter-form-gronp :config="configData" @search="search" @handleimport="handleimport"
			 @handleexport="handleexport" :hasexport="true" :hasimport="true"></filter-form-gronp>
		</div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editEmployeeDlg" style="display: none">
			<ul class="nav nav-tabs">
				<li  class="active"><a id="emp_msg"
					href="#panel-1" data-toggle="tab"><spring:message code="auto_1554"/></a></li>
				<li ><a
					href="#panel-2" data-toggle="tab"><spring:message code="auto_1555"/></a></li>
				<li ><a
					href="#panel-3" data-toggle="tab"><spring:message code="auto_1556"/></a></li>
				<li ><a
					href="#panel-Company" data-toggle="tab"><spring:message code="auto_631"/></a></li>					
				<li ><a
					href="#panel-4" data-toggle="tab"><spring:message code="l_0016"/></a></li>
				<li ><a
					href="#panel-5" data-toggle="tab"><spring:message code="z_0792"/></a></li>
				<!--<li >
					 <a
					href="#panel-6" data-toggle="tab"><spring:message code="z_0793"/></a></li>-->
				<li > 
					<a
					href="#panel-7" data-toggle="tab"><spring:message code="z_0544"/></a></li>
				<li ><a
					href="#panel-8" data-toggle="tab"><spring:message code="z_0794"/></a></li>
			</ul>
        <div class="tab-content" id="tab-content">
           <div class="tab-pane active" id="panel-1" >
          
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;" border="1" 
				cellspacing="10">
				<tr>
					<td><spring:message code="auto_1455" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editEmployeeDlg_code" placeholder="<spring:message code='auto_1546'/>"
								name="editEmployeeDlg_code"
								class="editEmployeeDlg_cell    " />
						</div>
					</td>
							    
					
					<td><spring:message code="auto_1457" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editEmployeeDlg_name" placeholder="<spring:message code='0000_required'/>"
								name="editEmployeeDlg_name"
								class="editEmployeeDlg_cell required editEmployeeDlg_needcheck" />
						</div>
					</td>
					
					<td rowspan="3"><spring:message code="auto_1558"/></td>

					<td rowspan="3">
					<div style="width: 159px;height: 159px;background-color: #dddddd;float:left;" id=>
						<img src="#" style="width: 159px;height: 159px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top: 67px;margin-left:5px;width: 192px;">
							<label for="editEmployeeDlg_photo" style="cursor: pointer;"><spring:message code="y_0164"/></label>
							<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp"
								style="opacity: 0;"
								class="input_cell editEmployeeDlg_cell" onchange="showPic(this.value)">
						</div>

					</td>
					
				</tr>
				<tr>
					<td><spring:message code="auto_1458" /></td>
					<td class="sec-td">
						<div class="form-group form-div">
								<input 
								type="text" id="editEmployeeDlg_userName" 
								placeholder="<spring:message code='0000_required'/>"
								name="editEmployeeDlg_userName"
								onkeyup="filterSpace(this)"
								class="editEmployeeDlg_cell required editEmployeeDlg_needcheck"  />
								
						</div>
					</td>
							<td><spring:message code="auto_1459" /></td>
							<td class="sec-td">
								<div class="form-group form-div passwordDom" >	
							<!--添加  readonly="readonly" onfocus="this.removeAttribute('readonly');" onblur="this.setAttribute('readonly',true); 属性解决浏览器自动填充密码的问题-->			 
									<input type="text" 
										style="-webkit-text-security:disc"
										id="editEmployeeDlg_password"
										placeholder="<spring:message code='0000_required'/>"
										name="editEmployeeDlg_password"
										class="editEmployeeDlg_cell required editEmployeeDlg_needcheck" 
										readonly="readonly"
										onfocus="this.removeAttribute('readonly');" 
										onblur="this.setAttribute('readonly',true);"/>
									<img class="viewIcon" src="/mainFrame/organizeWeb/img/view.svg" alt="" width="16" height="16">
								</div>
								<div id="needcheckPassWordDom" style="color: red;font-size: 12px;text-align: left;display: none;">
								</div>
								<div id="needcheckPassWordDom2" style="color: red;font-size: 12px;text-align: left;display: none;"><spring:message code='y_0231'/></div>

							</td>
						</tr>

				<tr>
					<td><spring:message code="auto_1559"/></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<select id="editEmployeeDlg_sex" style="width: 159px;">
								<option value="1" selected="selected"><spring:message code="1000_man"/></option>
								<option value="2"><spring:message code="1000_woman"/></option>
							</select>
						</div>
					</td>
					<td><spring:message code="auto_1466"/></td>
					<td class="form-group sec-td">
						<div class="input-group form-div">
							<input class="form-control date-picker editEmployeeDlg_cell" readonly="readonly"
								id="editEmployeeDlg_birthday" type="text" />
						</div>
					</td>

				</tr>

				<tr>
					<td><spring:message code="2001_10" />
					</td>
					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_department" readOnly
								name="editEmployeeDlg_department"
								class="editEmployeeDlg_cell   required editEmployeeDlg_needcheck"
							placeholder="<spring:message code='auto_1560'/>"
								name="editEmployeeDlg_department" /> <input type="hidden"
								id="editEmployeeDlg_departmentid" class="editEmployeeDlg_cell" />

						</div>
					</td>
					
					<td><spring:message code="3000_38"/>
					</td>
					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_quarters" readOnly
								 
								class="editEmployeeDlg_cell   required editEmployeeDlg_needcheck"
								placeholder="<spring:message code='auto_1560'/>"
								name="editEmployeeDlg_quarters" /> <input type="hidden"
								id="editEmployeeDlg_quartersid" class="editEmployeeDlg_cell" />

						</div>
					</td>
					<td><spring:message code="auto_1465"/></td>
					<td class="sec-td">
						<div class="form-group form-div">
							<select id="editEmployeeDlg_state" style="width: 159px;">
								<option value="1" selected="selected"><spring:message code="1000_incumbency"/></option>
								<option value="2"><spring:message code="1000_dimission"/></option>
							</select>
						</div>
					</td>

				</tr>

				<tr>
				<td><spring:message code="auto_1561"/></td>
					<td class="form-group form-div sec-td">
						<div class="input-group">
							<input class="form-control date-picker editEmployeeDlg_cell"  
								id="editEmployeeDlg_quartersLeave" type="text" />
						</div>
					</td>
			
					<td><spring:message code="auto_1468"/></td>
					<td class="form-group form-div sec-td">
						<div class="input-group">
							<input class="form-control date-picker editEmployeeDlg_cell" readonly="readonly"
								id="editEmployeeDlg_enterWortkTime" type="text" />
						</div>
					</td>
			
					<td><spring:message code="1000_politics"/></td>

					<td class="sec-td">
						<div class="form-group form-div">
		
								<select id="editEmployeeDlg_politicalStatus" name="editEmployeeDlg_politicalStatus"
											class="editEmployeeDlg_cell"  style="width: 159px">
								</select>

						</div>

					</td>
					
			 <tr><td><spring:message code="1000_nation"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

								<select id="editEmployeeDlg_nation" name="editEmployeeDlg_nation"
											class="editEmployeeDlg_cell"  style="width: 159px">
								</select>

						</div>

					</td>
				
					<td><spring:message code="auto_1562"/></td>

					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editEmployeeDlg_talent" readOnly
								name="editEmployeeDlg_talent"
								class="editEmployeeDlg_cell "
							placeholder="<spring:message code='0000_clickselect'/>"
								 /> <input type="hidden"
								id="editEmployeeDlg_talent_ids" class="editEmployeeDlg_cell" />
						</div>
					</td>
					
					<td><spring:message code="1000_CertificateType"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

                          <select id="editEmployeeDlg_certificateType" name="editEmployeeDlg_certificateType"
											class="editEmployeeDlg_cell"  style="width: 159px">
								</select>

						</div>

					</td>
				
					
			 </tr>
			 <tr>
			 	<td><spring:message code="auto_1563"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_certificateNumber"
								name="editEmployeeDlg_certificateNumber"
								class="editEmployeeDlg_cell      " />

						</div>

					</td>
			 
			 
			 
			 <td><spring:message code="auto_1564"/></td>

					<td class="sec-td">
						<div class="form-group form-div">
							<input type="text" id="editEmployeeDlg_officePhone" name="editEmployeeDlg_officePhone"
								class="editEmployeeDlg_cell " />

						</div>

					</td>
					<td><spring:message code="auto_1565"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_phone"
								name="editEmployeeDlg_phone" class="editEmployeeDlg_cell      " />

						</div>

					</td>
					
</tr><tr>

              <td><spring:message code="auto_1566"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_Email"
								name="editEmployeeDlg_Email" class="editEmployeeDlg_cell      " />

						</div>

					</td>

					<td><spring:message code="auto_1567"/></td>

					<td class="sec-td">
						<div class="form-group form-div">

							<input type="text" id="editEmployeeDlg_address"
								name="editEmployeeDlg_address"
								class="editEmployeeDlg_cell      " />

						</div>

                    </td>
                    
                    <td>
                        <spring:message code="x_0003" />
                    </td>
                    <td class="sec-td">
                        <div class="form-group form-div">
                            <select id="editEmployeeDlg_calcDateConstraints" style="width: 180px;">
                                <option value="1" >
                                    <spring:message code="x_0001" />
                                </option>
                                <option value="0" selected="selected">
                                    <spring:message code="x_0002" />
                                </option>
                            </select>
                        </div>
                    </td>
				</tr>
			</table>
			</div>
			<div class="tab-pane" id="panel-2">
			
			<iframe frameborder="0" id="pageDegreePage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-3">
			
			<iframe frameborder="0" id="pageHonorPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-Company">
			
				<iframe frameborder="0" id="pageCompanyPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-4">
				
				<iframe frameborder="0" id="pageHistoryPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-5">
				
				<iframe frameborder="0" id="pageAntecedentsPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-6">
				
				<iframe frameborder="0" id="pageCertPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-7">
				
				<iframe frameborder="0" id="pageJobPage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
			<div class="tab-pane" id="panel-8">
				
				<iframe frameborder="0" id="pageQualificatePage"   class="contentframe"  style="height:100%;" width="100%"  ></iframe>
			</div>
	    </div>
	</div>
		<div id="inputEmployeesDlg" style="display: none">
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
													<p data-v-cbc705a8=""><spring:message code="auto_1570"/></p>
												    <a  href="/mainFrame/Organize/downloadModule" class="mt-10 inlineBlock"  >											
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
													<p data-v-cbc705a8=""><spring:message code="auto_1571"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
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
	var filterWrapVue ;
	var viewFlag = false
    function filterSpace(target){
    	target.value = target.value.replace(/\s/g, "");
    }
	// 清空校验
	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}

		$(function() {			
			filterWrapVue = new Vue({
				el:"#filterWrap",
				data: function() {
					return {
						configData: [
							{
								type: "text",  
								label: '<spring:message code="1000_editEmployeeDlg_name" />',
								key: "name",
								placeholder: ""
							},
							{
								type: "text",
								label: '<spring:message code="1000_editEmployeeDlg_code" />',
								key: "code",
								placeholder: ""
							},
							{
								type: "text",  
								label: ""+getLanguage("auto_1470")+"",
								key: "talentName",
								placeholder: ""
							},
							{
								type: "text",  
								label: ""+getLanguage("auto_1572")+"",
								key: "departName",
								placeholder: ""
							},
							{
								type: "select",  
								label: ""+getLanguage("auto_1573")+"",
								key: "fstate",
								placeholder: "",
								defaultValue: "-1",
								options: [
									{
										label: ""+getLanguage("auto_1263")+"", value: "-1"
									},
									{
										label: ""+getLanguage("1000_incumbency")+"", value: "1"
									},
									{
										label: ""+getLanguage("1000_dimission")+"", value: "2"
									}
								]
							},
							{
								type: "quarter", 
								placeholder: ""+getLanguage("auto_626")+":",
								label: ""+getLanguage("z_0977")+"",
								key: "quarters",
								id:'quartersid'
							},
						],
						searchData: {
							"code" : "",
							"name" : "",
							"fstate" : "-1",
							"talentName" : "",
							"departName" : "",
							quartersid:'',
							quarters:'',
						}
					}
				},
				methods: {
					search(data={}) {
						this.searchData = Object.assign({}, data)
						var param = data;
						console.log('筛选数据',param);
						param.authType="200018";
						$('#grid-table').jqGrid("clearGridData");
						$("#grid-table").jqGrid('appendPostData', param);
						$("#grid-table").jqGrid('setGridParam', {
							datatype : 'json'
						}).trigger('reloadGrid');
					},
					resizeTable(){
						setJqgridWidthAutoAttr("grid-table", "grid-pager");
						resizeGirdHeight("grid-table");
					},
					handleimport(){
						importClick()
					},
					handleexport(){
						exportClick()
					},
				}
			})
			getModelDropDownList('editEmployeeDlg_politicalStatus','OrgPeolplemgrPoliticsID');//政治面貌下拉框数据
			getModelDropDownList('editEmployeeDlg_nation','OrgPeolplemgrNationID');//民族下拉框数据
			getModelDropDownList('editEmployeeDlg_certificateType','OrgCertificateTypeID');//证件类型下拉框数据
			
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
			function importClick() {
				if (!hasRight("2000EmpImport")    ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputEmployeesDlg").dialog("open");
			}
			function exportClick() {
				if (!hasRight("2000EmpExport")    
						  ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				getExportEmplpyeesFileData();
			}
			$("#editEmployeeDlg_department").click(function() {
				OpenSelecteDep(function(data) {
					$("#editEmployeeDlg_departmentid").val(data["ID"]);
					$("#editEmployeeDlg_department").val(data["Name"]);
					
					$("#editEmployeeDlg_quartersid").val("");
					$("#editEmployeeDlg_quarters").val("");
					
					
				});
			});

			$("#editEmployeeDlg_quarters").click(function() {
				if( IsNull($("#editEmployeeDlg_departmentid").val())){
					OpenMsgDlg(""+getLanguage("auto_1220")+"");
					return;
				}
				let ids = $("#editEmployeeDlg_quartersid").val()+',';
				let names = $("#editEmployeeDlg_quarters").val()+',';
				OpenselecteQuarters(function(data) {
					$("#editEmployeeDlg_quartersid").val("");
					$("#editEmployeeDlg_quarters").val("");
			 
					 if(data == null){
						 return;
					}
				 
					$("#editEmployeeDlg_quartersid").val(data["id"]);
					$("#editEmployeeDlg_quarters").val(data["quartersname"]);
				}, {"isMult":"0","depid": $("#editEmployeeDlg_departmentid").val(),selectData:{ids,names}});
			});
			
			$("#editEmployeeDlg_talent").click(function() {
				let paramIds = $("#editEmployeeDlg_talent_ids").val().split('##').filter(el=>{return !IsNull(el)})
				let paramNames = $("#editEmployeeDlg_talent").val().split(',').filter(el=>{return !IsNull(el)})
				let param  ={
					ids:paramIds,
					name:paramNames
				}
				window.top.OpenSelecteMulTalent(function(data) {
					
					var ids = '';
					var values = '';
					$.each(data, function(i, v) {
						values += v.value + ",";
						ids += v.id + "##";
					});
					let resultVaule = values.slice(0,values.length-1)
					$("#editEmployeeDlg_talent").val(resultVaule);
					$("#editEmployeeDlg_talent_ids").val(ids);
					
					
				},param);
			});
			
			
			$('#editEmployeeDlg_birthday').datepicker({
				language: getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format: "yyyy-m"
			})
			$('#editEmployeeDlg_enterWortkTime').datepicker({
				language: getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format: "yyyy-m-d"
			})
			
			if(sGet('needCheckPWD') === 'true'){
				$('#editEmployeeDlg_password').rules("add", {
					checkPassWord: true
				});
				$.validator.addMethod( "checkPassWord",
					function (value, element) {
						// const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;

						// !内蒙现场要求
						// 1.长度至少8位，至多20位
						// 2.大写字母、小写字母、数字、其他字符(不含 ?!*~'&)四选三组合
						const minLength = sGet('loginRegstrMinLength'); // 自定义的最小长度
						const maxLength = sGet('loginRegstrMaxLength'); // 自定义的最大长度
						const regex1 = /[!?*~'&]/ //是否含有不被允许的特殊字符
						const result1 = !regex1.test(value)
				
						const regex = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)|(?=.*[A-Z])(?=.*[a-z])(?=.*[^\\w\\s])|(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s])|(?=.*[a-z])(?=.*\\d)(?=.*[^\\w\\s]))[A-Za-z\\d\\W]{" + minLength + "," + maxLength + "}$";
						const regex2 = new RegExp(regex);
						const result2 = regex2.test(value)
						const result = result1 && result2
						if(!result){
							return false;
						}else{
							return true;
						}
					},getLanguage("z_0796")
				);
				const txt = getLanguage("y_0228")+getLanguage('loginRegstrMinLength')+getLanguage("y_0229")+getLanguage("loginRegstrMaxLength")+getLanguage("y_0230")
				const myDiv = document.getElementById('needcheckPassWordDom');
				myDiv.innerHTML =txt
				$('#needcheckPassWordDom').show()
				$('#needcheckPassWordDom2').show()
				
			}
			
			checkTextLen(20)//校验输入长度为50
			$('#editEmployeeDlg_name').rules("add", {
				checklength: true
			});
			$('#editEmployeeDlg_userName').rules("add", {
				checklength: true
			});
			$('#editEmployeeDlg_quartersLeave').rules("add", {
				checklength: true
			});
			$('#editEmployeeDlg_phone').rules("add", {
				checkPhone: true
			});
			$.validator.addMethod( "checkPhone",function (value, element) {
				const regex = /^1[3-9]\d{9}$/;
				if(!IsNull(value) && !regex.test(value)){
					return false;
				}else{
					return true;
				}
			},getLanguage("z_0797"));

			$('#editEmployeeDlg_Email').rules("add", {
				checkEmail: true
			});
			$.validator.addMethod( "checkEmail",function (value, element) {
				const regex = /^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/;
				if(!IsNull(value) && !regex.test(value)){
					return false;
				}else{
					return true;
				}
			},getLanguage("z_0798"));

			$('#editEmployeeDlg_address').rules("add", {
				checkAddress: true
			});
			$.validator.addMethod("checkAddress", function (value, element) {
				if (!IsNull(value) && value.length <= 50) {
					return true;
				}
			},getLanguage("z_0799"));


			$('#editEmployeeDlg_officePhone').rules("add", {
				checkMobile: true
			});
			$.validator.addMethod("checkMobile", function (value, element) {
				const regex = /^(\d{3,4}-)?\d{7,8}$/;
				if(!IsNull(value) && !regex.test(value)){
					return false;
				}else{
					return true;
				}
			},getLanguage("z_0800"));


			$('#editEmployeeDlg_certificateNumber').rules("add", {
				checkIDCard: true
			});
			$.validator.addMethod("checkIDCard", function (value, element) {
				const regex = /^[A-Za-z0-9]+$/;
				if(!IsNull(value) && !regex.test(value)){
					return false;
				}else{
					return true;
				}
			},getLanguage("z_0801"));

			
			$("#editEmployeeDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : getContentWidth()*0.88,
				height : getClientHeight() - 100,
				modal : true,
				appendTo : "form",
				resizable : true,
				title : "",
				buttons : [
						{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier",
							click : function() {
								$("#emp_msg").trigger("click");//点击确定时跳转到用户管理tab页，判断用户信息的合法性，若不跳转无法判断“dispaly:none”的tab
					
								if (!$(".editEmployeeDlg_needcheck").valid()) {
									return;
								}
								if($('#editEmployeeDlg_name').val() && !$('#editEmployeeDlg_name').valid()){
									return
								}
								if($('#editEmployeeDlg_userName').val() && !$('#editEmployeeDlg_userName').valid()){
									return
								}
								if($('#editEmployeeDlg_quartersLeave').val() && !$('#editEmployeeDlg_quartersLeave').valid()){
									return
								}
								if($('#editEmployeeDlg_Email').val() && !$('#editEmployeeDlg_Email').valid()){
									return
								}
								if($('#editEmployeeDlg_address').val() && !$('#editEmployeeDlg_address').valid()){
									return
								}
								if($('#editEmployeeDlg_officePhone').val() && !$('#editEmployeeDlg_officePhone').valid()){
									return
								}
								if($('#editEmployeeDlg_phone').val() && !$('#editEmployeeDlg_phone').valid()){
									return
								}
								if($('#editEmployeeDlg_certificateNumber').val() && !$('#editEmployeeDlg_certificateNumber').valid()){
									return
								}
								
								var file = document.querySelector('#editEmployeeDlg_photo');
								var formData = new FormData();
								formData.append("fromFile",file.files[0]);
								formData.append("token", sGet("token"));						        
								formData.append("code", encrypt($("#editEmployeeDlg_code").val()) );
								formData.append("name" ,encrypt($("#editEmployeeDlg_name").val()) );
								formData.append("userName", encrypt($("#editEmployeeDlg_userName").val()) );
								formData.append("password" ,encrypt($("#editEmployeeDlg_password").val()) );
								formData.append("sex",encrypt($("#editEmployeeDlg_sex").val())  );
								formData.append("birthDay",encrypt($("#editEmployeeDlg_birthday").val()) );
								formData.append("depid" , encrypt($("#editEmployeeDlg_departmentid").val()) );
								formData.append("quartersid",encrypt($("#editEmployeeDlg_quartersid").val()) );
								formData.append("quartersLeave",encrypt($("#editEmployeeDlg_quartersLeave").val()));
								
								
								
								formData.append("state",encrypt($("#editEmployeeDlg_state").val()));
								formData.append("calcDateConstraints", encrypt($("#editEmployeeDlg_calcDateConstraints").val()) );
								formData.append("enterWorkTime",encrypt($("#editEmployeeDlg_enterWortkTime").val()) );
								formData.append("politicalStatus",encrypt($("#editEmployeeDlg_politicalStatus").val()) );
								formData.append("nation",encrypt($("#editEmployeeDlg_nation").val()));
								formData.append("certificateType",encrypt($("#editEmployeeDlg_certificateType").val()));
								formData.append("certificateNumber",encrypt($("#editEmployeeDlg_certificateNumber").val()));
								formData.append("officePhone",encrypt($("#editEmployeeDlg_officePhone").val()));													
								formData.append("Email",encrypt($("#editEmployeeDlg_Email").val()));
								formData.append("phone",encrypt($("#editEmployeeDlg_phone").val()));
								formData.append("address",encrypt($("#editEmployeeDlg_address").val()));	
								formData.append("talentids" ,encrypt($("#editEmployeeDlg_talent_ids").val()));
								
								
								if ($("#editEmployeeDlg").dialog("option","title") == g_edit) {
									
								//	param["id"] =editId;
									formData.append("id",encrypt(editId));	
								}

								//获取荣誉管理页面的数据
								// var tabledata = $("#pageHonorPage")[0].contentWindow.getTabledata();
								// var requestParam = null;
								//  if(!IsNull(tabledata)){
								// 	 requestParam=tabledata["items"];
								//  }
								//  formData.append("honorDataItems",requestParam);                                         

									PostRequestPlugin({
									src: "/mainFrame/Organize/addOrEditEmployee",
									processData: false,
									contentType: false,
									needshowloading: true,
									data: formData,
									callback: function(data){

										if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]); 
											return;
										}else if(data["result"] == 'success'){
											reloadjqgrid();
											$("#editEmployeeDlg").dialog("close");
										}			
							
										$('.editEmployeeDlg_cell').val('');
										$("#editEmployeeDlg_state").val("1");//初始化选择器
										$("#editEmployeeDlg_sex").val("1");//初始化选择器		
										$("#editEmployeeDlg_calcDateConstraints").val("0");//初始化选择器										  
										$("#editEmployeeDlg_photo").val("");
										$("#pic-img").hide();
									}
								});
									//$.ajax({
										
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
					resetValidator()
				}
			});
			$("#inputEmployeesDlg")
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
	"class" : "btn btn-primary btn-minier btn-emp-ok",
	click : function() {
		console.log($('#chooseFile').val());
		$(".btn-emp-ok").attr("disabled",true);
		if(IsNull($('#chooseFile').val())){
			OpenMsgDlg(""+getLanguage("auto_1539")+"");
			$(".btn-emp-ok").removeAttr("disabled");
			return;
		}

		var file = document.querySelector('#chooseFile');
		var formData = new FormData();
        formData.append("fromFile",file.files[0]);
        formData.append("token", sGet("token"));
        console.log(formData);
        PostRequestPlugin({
			src: "/mainFrame/Organize/importEmployeesDataFile",
			processData: false,
			contentType: false,
			needshowloading: true,
			data: formData,
			callback: function(data={}){
				$(".btn-emp-ok").removeAttr("disabled");
				if (data["result"] == 'Failed') {
					 OpenBigMsgDlg(data["param"]); 
	 
				}else if(data["result"] == 'success'){
					reloadjqgrid();//刷新表格
     				OpenMsgDlg(data["param"]); 
				}			
	
				$('#chooseFile').val('');
				$("#uploadList").empty();
			}
		})  
        //$.ajax({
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
							"querycolumn" : JSON.stringify([ 'id','photo','name','code', 'userName', 'sex', 'birthDay','dep', 
								'depid','quarters','quartersid', 'quartersLeave',
								'state', 'calcDateConstraints', 'enterWorkTime','politicalStatusID','politicalStatus','nationID',
								'nation','certificateTypeID','certificateType','certificateNumber','talentNames','talentids','officePhone','phone','Email', 'address','password']),
							"idcolumn" : "id"
						},
					colNames : [ 'ID', ''+getLanguage('auto_1558')+'',''+getLanguage('2001_16')+'', ''+getLanguage('4000_43')+'', ''+getLanguage('auto_1574')+'', ''+getLanguage('auto_1559')+'',''+getLanguage('auto_1466')+'',''+getLanguage('3000_36')+'',''+getLanguage('3000_36')+'id', ''+getLanguage('3000_38')+'', ''+getLanguage('3000_38')+'id',''+getLanguage('auto_1561')+'' ,''+getLanguage('auto_1465')+'', '' + getLanguage('x_0003') + '', ''+getLanguage('auto_1468')+'','politicalStatusID',''+getLanguage('1000_politics')+'','nationID',''+getLanguage('1000_nation')+'','certificateTypeID',''+getLanguage('1000_CertificateType')+'',''+getLanguage('auto_1563')+'',''+getLanguage('auto_1562')+'','talentids',''+getLanguage('auto_1564')+'',''+getLanguage('auto_1565')+'',''+getLanguage('auto_1566')+'',''+getLanguage('auto_1567')+'','password'],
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
							sortable: false,
							editable : true,

						},{
							name : 'name',
							width : 100,
							sortable: false,
							editable : true,
						}, {
							name : 'code',
							width : 100,
							sortable: false,
							editable : true,
						}, {
							name : 'userName',
							width : 100,
							sortable: false,
							editable : true,
						},{
							name : 'sex',
							width : 80,
							sortable: false,
							editable : true,
							formatter:'select',
							editoptions:{value:"1:"+getLanguage("1000_man")+";2:"+getLanguage("1000_woman")+""}		
						}, {
							name : 'birthDay',
							width : 100,
							sortable: false,
							editable : true,
						},{
							name : 'dep',
							width : 100,
							sortable: false,
							editable : true,
						}, {
							name : 'depid',
							hidden : true,
							width : 100
						}, {
							name : 'quarters',
							width : 100,
							sortable: false,
							editable : true,			 
						}, {
							name : 'quartersid',hidden : true,
							width : 100 						 
						}, 
						{
							name : 'quartersLeave',
							width : 100,
							sortable: false,
							editable : true,
						},
						{
							name : 'state',
							width : 80,
							formatter:'select',
							sortable: false,
							editable : true,
							editoptions:{value:"1:"+getLanguage("1000_incumbency")+";2:"+getLanguage("1000_dimission")+""}						 
						},{
                            name: 'calcDateConstraints',
							width: 350,
							sortable: false,
							editable : true,
                            formatter: 'select',
							editoptions: { value: "1:" + getLanguage("x_0001") + ";0:" + getLanguage("x_0002") + "" },
                        },{
							name : 'enterWorkTime',
							width : 100,
							sortable: false,
							editable : true,		 
						},{
							name : 'politicalStatusID',
							width : 100,hidden:true			 
						},{
							name : 'politicalStatus',
							width : 100,
							sortable: false,
							editable : true,		 
						},{
							name : 'nationID',
							width : 100,hidden:true			 
						},{
							name : 'nation',
							width : 80,
							sortable: false,
							editable : true,		 
						},{
							name : 'certificateTypeID',
							width : 100,hidden:true			 
						},{
							name : 'certificateType',
							width : 100,
							sortable: false,
							editable : true,	 
						},{
							name : 'certificateNumber',
							width : 100,
							sortable: false,
							editable : true,		 
						},{
							name : 'talentNames',
							width : 100,
							sortable: false,
							editable : true,
						}, {
							name : 'talentids',
							hidden : true,
							width : 100
						},{
							name : 'officePhone',
							width : 100,
							sortable: false,
							editable : true,			 
						},{
							name : 'phone',
							width : 100,
							sortable: false,
							editable : true,				 
						},{
							name : 'Email',
							width : 100,
							sortable: false,
							editable : true,					 
						},{
							name : 'address',
							width : 100,
							sortable: false,
							editable : true,			 
						},{
							name : 'password',
							width : 100,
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
					}, "employee_mgr_cache");

			var editId="";
			$("#grid-table").jqGrid(
					'navGrid',
					"#grid-pager",
					{ //navbar options
						edit :  hasRight("200019")     ,
						editicon : 'ace-icon fa fa-pencil blue',
						add :  hasRight("200012")      ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							
							var rowData = $jqgried.jqGrid('getRowData',selectid[0]);

							$("#editEmployeeDlg_code").val(rowData["code"]);
							$("#editEmployeeDlg_name").val(rowData["name"]);
							
							$("#editEmployeeDlg_quarters").val(rowData["quarters"]);
							$("#editEmployeeDlg_quartersid").val(rowData["quartersid"]);
							$("#editEmployeeDlg_quartersLeave").val(rowData["quartersLeave"]);
							
							$("#editEmployeeDlg_Email").val(rowData["Email"]);
							
							$("#editEmployeeDlg_phone").val(rowData["phone"]);
							
							$("#editEmployeeDlg_address").val(rowData["address"]);
							$("#editEmployeeDlg_state").val(rowData["state"]);
							$("#editEmployeeDlg_calcDateConstraints").val(rowData["calcDateConstraints"]);
							 
							
							
					 		editId=$("#grid-table").jqGrid('getGridParam','selarrrow')[0];
							
							$("#editEmployeeDlg_userName").val( rowData["userName"]);
							$("#editEmployeeDlg_password").val( Decrypt(rowData["password"]) );
							$("#editEmployeeDlg_department") .val(rowData["dep"]);
							$("#editEmployeeDlg_departmentid").val( rowData["depid"]);
							$("#editEmployeeDlg_talent").val(rowData["talentNames"]);
							$("#editEmployeeDlg_talent_ids").val(rowData["talentids"]);
							$("#editEmployeeDlg_sex").val(rowData["sex"]);
							$("#editEmployeeDlg_birthday").val(rowData["birthDay"]);
							$("#editEmployeeDlg_enterWortkTime").val(rowData["enterWorkTime"]);
							$("#editEmployeeDlg_politicalStatus").val(rowData["politicalStatusID"]);
							$("#editEmployeeDlg_nation").val(rowData["nationID"]);
							$("#editEmployeeDlg_certificateType").val(rowData["certificateTypeID"]);
							$("#editEmployeeDlg_certificateNumber").val(rowData["certificateNumber"]);
							$("#editEmployeeDlg_officePhone").val(rowData["officePhone"]);
																			
							$("#pic-img").attr("src",  $(rowData["photo"]).attr('src'));
							$("#pic-img").show();
											
							$("#pageDegreePage").attr("src","/mainFrame/organizeWeb/DegreeMgr.jsp?id="+rowData["id"]);
							$("#pageHonorPage").attr("src","/mainFrame/organizeWeb/HonorMgr.jsp?id="+rowData["id"]);
							$("#pageCompanyPage").attr("src","/mainFrame/organizeWeb/CompanyMgr.jsp?id="+rowData["id"]);
							$("#pageHistoryPage").attr("src","/mainFrame/trainWeb/inductionTrain/inductionCredits.jsp?id="+rowData["id"]);
							$("#pageAntecedentsPage").attr("src","/mainFrame/organizeWeb/userControl/antecedents.jsp?id="+rowData["id"]);
							$("#pageCertPage").attr("src","/mainFrame/organizeWeb/userControl/certs.jsp?id="+rowData["id"]);
							$("#pageJobPage").attr("src","/mainFrame/organizeWeb/userControl/JobMgr.jsp?id="+rowData["id"]);
							$("#pageQualificatePage").attr("src","/mainFrame/organizeWeb/userControl/qualificateMgr.jsp?id="+rowData["id"]);

							$("#editEmployeeDlg").dialog("option", "title", g_edit);
							$("#editEmployeeDlg").dialog("open");
						},
						addfunc : function() {
						 
							  $('.editEmployeeDlg_cell').val('');
							$("#editEmployeeDlg_state").val("1");//初始化选择器
							$("#editEmployeeDlg_calcDateConstraints").val("0");//初始化选择器	
							$("#editEmployeeDlg_sex").val("1");//初始化选择器														  
							$("#editEmployeeDlg_photo").val("");
							$("#pic-img").hide();
							
							//新建成员清空历史窗口
							$("#pageDegreePage").attr("src","/mainFrame/organizeWeb/DegreeMgr.jsp?id=null");
							$("#pageHonorPage").attr("src","/mainFrame/organizeWeb/HonorMgr.jsp?id=null");
							$("#pageCompanyPage").attr("src","/mainFrame/organizeWeb/HonorMgr.jsp?id=null");
							
							$("#pageHistoryPage").attr("src","/mainFrame/trainWeb/inductionTrain/inductionCredits.jsp?id=null");
							$("#pageAntecedentsPage").attr("src","/mainFrame/organizeWeb/userControl/antecedents.jsp?id=null");
							$("#pageCertPage").attr("src","/mainFrame/organizeWeb/userControl/certs.jsp?id=null");
							$("#pageJobPage").attr("src","/mainFrame/organizeWeb/userControl/JobMgr.jsp?id=null");
							$("#pageQualificatePage").attr("src","/mainFrame/organizeWeb/userControl/qualificateMgr.jsp?id=null");

							$("#editEmployeeDlg").dialog("option", "title", g_add);
							$("#editEmployeeDlg").dialog("open");
					
						},
						del :hasRight("200011")     ,
						delfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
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
			
			resizePageDegreePageframe();
			// 统一调用iframeResizeLoad进行界面的重置
			/* $(window).resize(function() {
				$(window).unbind("onresize");
				resizeGirdHeight("grid-table");
				$(window).bind("onresize", this);
			}); */
		});
		function iframeResizeLoad() {
			console.error(""+getLanguage("auto_1575")+"resize"+getLanguage("auto_1576")+" employeeMgr");
			resizeGirdHeight("grid-table");
		}
		function reloadjqgrid() {
			filterWrapVue.search();
		}

		function Decrypt(text) {
		
			const key = CryptoJS.enc.Utf8.parse('SUPCONOTSWEB4DES'); 

			let decrypted = CryptoJS.DES.decrypt(text, key, {
				mode: CryptoJS.mode.ECB,
				padding: CryptoJS.pad.Pkcs7
			}).toString(CryptoJS.enc.Utf8); 


			return decrypted
		}
		
		function getExportEmplpyeesFileData() {
		/* 	console.log("getExportEmplpyeesFileData");
			var alink=document.createElement('a');
			alink.href="/mainFrame/Organize/exportEmployeesDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink); */
			//根据表格筛选导出
			OpenExportDlg(function(param){
			  var filter = getfilterdata();
              filter["sord"] = g_sortorder;
              filter["sidx"] = g_sortname;
              if (param["type"] != "all") { 
            	  filter["rows"] =g_rows;
                 filter["start"] =  param["start"] ;
                 filter["end"] =  param["end"] ;
              }//else{
            	 // 	filter["page"] =  1;
               	//	filter["rows"] =  10000;  
              //}
              turnpage('/mainFrame/Organize/exportEmployeesDataFile', filter);
			});
			
		}
		
		 function imageFormat(cellvalue, options, rowObject) {
			if(!IsNull(cellvalue)){
				  return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
			}else
				 return '<img src="/mainFrame/commonResource/images/default_photo.png"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
		}
		
		 function showPic(filename) {
			var file = document.getElementById("editEmployeeDlg_photo").files[0];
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
			
			// $("#panel-1").css("height", (($("#panel-2").height())+"px"));
			$("#panel-3").css("height", (($("#panel-2").height())+"px"));
			$("#panel-4").css("height", (($("#panel-2").height())+"px"));
			$("#panel-5").css("height", (($("#panel-2").height())+"px"));
			$("#panel-6").css("height", (($("#panel-2").height())+"px"));
			$("#panel-7").css("height", (($("#panel-2").height())+"px"));
			$("#panel-8").css("height", (($("#panel-2").height())+"px"));
			$("#panel-Company").css("height", (($("#panel-2").height())+"px"));

			$("#pageDegreePage").css("height", ($("#panel-2").height()- 30 )+"px");
			$("#pageHonorPage").css("height", ($("#panel-3").height()- 30 )+"px");
			$("#pageCompanyPage").css("height", ($("#panel-Company").height()- 30 )+"px");
			$("#pageHistoryPage").css("height", ($("#panel-4").height()- 30 )+"px");
			$("#pageAntecedentsPage").css("height", ($("#panel-5").height()- 30 )+"px");
			$("#pageCertPage").css("height", ($("#panel-6").height()- 30 )+"px");
			$("#pageJobPage").css("height", ($("#panel-6").height()- 30 )+"px");
			$("#pageQualificatePage").css("height", ($("#panel-6").height()- 30 )+"px");
			
		}
		
		 function getfilterdata(){
			 if(filterWrapVue && filterWrapVue.searchData){
				 return filterWrapVue.searchData
			 }else{
				 return {
						"code" : "",
						"name" : "",
						"fstate" : "-1",
						"talentName" : "",
						"departName" : ""
					};
			 }
					
		}
		$('.viewIcon').click(function() {
			viewFlag = !viewFlag
			if(viewFlag){
				$('#editEmployeeDlg_password').css('-webkit-text-security', 'none');
			}else{
				$('#editEmployeeDlg_password').css('-webkit-text-security', 'disc');

			}
		})
		
	</script>

<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".EmployeeMgrBodyDom")[0]

		window.frameTour = new Shepherd.Tour({
			defaultStepOptions: {
				cancelIcon: {
					enabled: true
				},
				scrollTo: { behavior: 'smooth', block: 'center' },
				popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
			},
			useModalOverlay: true,
			classes: 'shadow-md bg-purple-dark',
			modalContainer: domNode,
			stepsContainer: domNode
		})
	})
</script>
</body>
</html>
