<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<script type="text/javascript" src="/mainFrame/commonResource/table/tableoper.js?v=<spring:message code='jsVersion'/>"></script>

<form enctype="multipart/form-data">
	<div id="ApplyADITable" title="<spring:message code='auto_1598'/>" style="display: none">

		<div>

			<div id="editADIDlg" style="display: none">
				<!--解决第一个编辑被默认选中的问题，这里添加一个隐藏的框 -->
				<input type="text" id="editADIDlg_texthiden"
					name="editADIDlg_texthiden" class="editADIDlg_cell"
					style="width: 1px; height: 0px; border: 0; padding: 0;" />
				<div class="tab-content" id="tab-content">
					<table class=""
						style="border-collapse: separate; border-spacing: 0px 0px; width: 100%; border-color: rgba(255, 255, 255, 0.15); text-align: center;"
						border="1" cellspacing="10">
						<tr>
							<td><spring:message code="auto_1518"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">

									<input type="text" id="editADIDlg_EmployeeUserName"
										readonly="readonly" name="editADIDlg_EmployeeUserName"
										placeholder="<spring:message code='0000_clickselect'/>"
										class="editADIDlg_cell   required editADIDlg_needcheck" /> <input
										type="hidden" id="editADIDlg_EmployeeId"
										class="editADIDlg_cell" value="">


									<!-- 	<input id="ApplyADI_ApplyEmployee" type="text"
						class="TextBoxStyle" placeholder="<spring:message code='0000_clickselect'/>" /> <input
						id="ApplyADI_ApplyEmployeeid" type="text" class="TextBoxStyle"
						style="display: none" /> -->

								</div>
							</td>

							<td><spring:message code="auto_1487"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">


									<input type="text" id="editADIDlg_admission_time"
										readonly="readonly" name="editADIDlg_admission_time"
										placeholder="<spring:message code='0000_clickselect'/>"
										class="editADIDlg_cell  date-picker  required editADIDlg_needcheck" />
								</div>
							</td>


							<td><spring:message code="auto_1489"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<input type="text" id="editADIDlg_graduation_time"
										readonly="readonly" name="editADIDlg_graduation_time"
										placeholder="<spring:message code='0000_clickselect'/>"
										class="editADIDlg_cell date-picker  required editADIDlg_needcheck" />
								</div>
							</td>

						</tr>

						<tr>
							<td><spring:message code="auto_1492"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<input type="text" id="editADIDlg_graduation_school"
										name="editADIDlg_graduation_school"
										class="editADIDlg_cell required editADIDlg_needcheck" />
								</div>
							</td>

							<td><spring:message code="1000_professionalType"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">

									<select id="editADIDlg_professional_type"
										name="editADIDlg_professional_type"
										class="required editADIDlg_needcheck editADIDlg_cell"
										name="editADIDlg_professional_type" style="width: 159px">
									</select>

								</div>
							</td>


							<td><spring:message code="auto_1533"/></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<input type="text" id="editADIDlg_major"
										name="editADIDlg_major" class="editADIDlg_cell  " />
								</div>
							</td>
						</tr>

						<tr>

							<td><spring:message code="auto_1493"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<select id="editADIDlg_education" name="editADIDlg_education"
										class="required editADIDlg_needcheck editADIDlg_cell"
										style="width: 159px">
									</select>
								</div>
							</td>

							<td><spring:message code="auto_1494"/><span class="red1">*</span></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<select id="editADIDlg_isHighestEDU"
										name="editADIDlg_isHighestEDU"
										class="required editADIDlg_needcheck editADIDlg_cell"
										style="width: 159px">
										<option value="" selected="selected"><spring:message code="auto_626"/></option>
										<option value="0"><spring:message code="auto_677"/></option>
										<option value="1"><spring:message code="auto_676"/></option>
									</select>
								</div>
							</td>


							<td><spring:message code="auto_1534"/></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<input type="text" id="editADIDlg_EDU_C_number"
										name="editADIDlg_EDU_C_number" class="editADIDlg_cell " />
								</div>
							</td>
						</tr>

						<tr>
							<td><spring:message code="auto_1498"/></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<select id="editADIDlg_academic_degree" class="editADIDlg_cell"
										name="editADIDlg_academic_degree" style="width: 159px">
									</select>
								</div>
							</td>

							<td><spring:message code="auto_1497"/></td>
							<td class="sec-td">
								<div class="form-group form-div">

									<select id="editADIDlg_isHighestACA" class="editADIDlg_cell"
										name="editADIDlg_isHighestACA" style="width: 159px">
										<option value="" selected="selected"><spring:message code="auto_626"/></option>
										<option value="0"><spring:message code="auto_677"/></option>
										<option value="1"><spring:message code="auto_676"/></option>
									</select>
								</div>
							</td>


							<td><spring:message code="auto_1535"/></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<input type="text" id="editADIDlg_ACA_C_number"
										name="editADIDlg_ACA_C_number" class="editADIDlg_cell" />
								</div>
							</td>
						</tr>
						<tr>
							<td><spring:message code="auto_1499"/></td>
							<td class="sec-td">
								<div class="form-group form-div">
									<select id="editADIDlg_learning_style" class="editADIDlg_cell"
										name="editADIDlg_learning_style" style="width: 159px">
										<option value="" selected="selected"><spring:message code="auto_626"/></option>
										<option value="0"><spring:message code="auto_1480"/></option>
										<option value="1"><spring:message code="auto_1481"/></option>
										<option value="2"><spring:message code="auto_1482"/></option>
										<option value="3"><spring:message code="auto_1483"/></option>
										<option value="4"><spring:message code="auto_1484"/></option>
										<option value="5"><spring:message code="certificateType_10"/></option>
									</select>
								</div>
							</td>

							<td><spring:message code="auto_1536"/></td>
							<td><input class="up_file" id="addEDUFile" type="file"
								style="width: 0; height: 0" onchange="uploadCefFile(0)" />
							<!--设置标签不可见  -->
								<div style="text-align: left;">
									<a style="font-size: 12px; color: #333"
										href="javascript:void(0)" id="addEDUFileAElemet"><span
										class="glyphicon glyphicon-paperclip"></span><spring:message code="auto_1581"/></a>
									<div class="file-item" id="EDU_fileitem" fileID="" fileName="">
										<!-- <a href="javascript:void(0)"
											style="color: #803232; cursor: auto" title="<spring:message code='auto_1599'/>(2).txt=""><spring:message code="auto_1599"/> (2).txt</a> 
											<i class="glyphicon glyphicon-save file-download" style="cursor: pointer" title="<spring:message code='auto_1540'/>"></i> 
											<i class="glyphicon glyphicon-remove file-delete"   style="cursor: pointer" title="<spring:message code='0000_title_del'/>"></i> -->
									</div>
								</div></td>

							<td><spring:message code="auto_1537"/></td>
							<td><input class="up_file" id="addACAFile" type="file"
								style="width: 0; height: 0" onchange="uploadCefFile(1)" />
							<!--设置标签不可见  -->
								<div style="text-align: left;">
									<a style="font-size: 12px; color: #333"
										href="javascript:void(0)" id="addACAFileAElemet"><span
										class="glyphicon glyphicon-paperclip"></span><spring:message code="auto_1581"/></a>
									<div class="file-item" id="ACA_fileitem" fileID="" fileName="">
									</div>
								</div></td>

						</tr>

					</table>
				</div>
			</div>


			<fieldset
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">
				<legend>
					<span id="ApplyADITable_title"></span><span class="TableNo"></span>
					<span class="hasBalance"></span>
				</legend>
				<table cellspacing="5px"
					style="width: 100%; border-collapse: separate !important; border-spacing: 5px;">
					<tr>
						<td style="width: 60px"><span><spring:message code="auto_1517"/>:</span></td>
						<td><input id="ApplyADI_EmployeeName" type="text"
							class="TextBoxStyle" readonly="readonly" /> <input
							id="ApplyADI_EmployeeNameid" type="hidden" class="TextBoxStyle" />
						</td>
						<td style="width: 70px"><span><spring:message code="auto_1521"/>:</span></td>
						<td><input id="ApplyADI_DepName" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>
						<td style="width: 60px"><span><spring:message code="auto_1522"/>:</span></td>
						<td><input id="ApplyADI_InitData" type="text"
							class="TextBoxStyle" readonly="readonly" /></td>

					</tr>
					<tr>
						<td style="width: 60px"><spring:message code="auto_1600"/></td>
						<td colspan="7"><textarea id="ApplyADI_TextBox_Reason"
								rows="2" cols="76" class="  tablecell"
								style="width: 100%; margin-top: 5px 0;"></textarea></td>
					</tr>
				</table>
				<p class="hightlight" style="margin-bottom: 5px"><spring:message code="3000_151"/>:</p>
				<table id="ApplyADI_listtable">
				</table>
				<div id="ApplyADI_listtable_nav"></div>
				<div style="display: block; height: 10px;"></div>

			</fieldset>
		</div>
		<div style="padding-top: 5px">
			<fieldset class="hislogarea" id="ApplyADI_hislogarea"
				style="width: 100%; margin: 0px; padding: 0px; border-width: 0px !important">


				<button type='button' id="toggle_ApplyADI__hislog"
					class="btn btn-primary btn-sm"><spring:message code="auto_1601"/></button>
				<div style="width: 100%; height: 100%; display: none"
					id="assess_ApplyADI_content">
					<table class="hislogtable" border="0" cellspacing="0"
						cellpadding="0" width="100%"></table>
				</div>


			</fieldset>
		</div>

	</div>
</form>

<script type="text/javascript">
	var ApplyADI_tableoper = null;

	function ApplyADIInit() {
		getModelDropDownList('editADIDlg_professional_type',
				'OrgProfessionalTypeID');//专业类型下拉框数据
		getModelDropDownList('editADIDlg_education', 'OrgEducationTypeID');//学历类型下拉框数据
		getModelDropDownList('editADIDlg_academic_degree', 'OrgDegreeTypeID');//学位类型下拉框数据

		$("#addEDUFileAElemet").click(function() {
			$("#addEDUFile").trigger("click");
		});

		$("#addACAFileAElemet").click(function() {
			$("#addACAFile").trigger("click");
		});

		$("#editADIDlg")
				.dialog(
						{
							closeText : ""+getLanguage("0000_close")+"",
							autoOpen : false,
							width : getClientWidth() - 400,
							minHeight: 500,
							maxHeight : getClientHeight() - 100,
							modal : true,
							appendTo : "form",
							resizable : true,
							//show: 'fade',
							////hide: 'fade',
							title : ""+getLanguage("auto_1582")+"",
							buttons : [
									{
										text : "<spring:message code='0000_ok'/>",
										"class" : "btn btn-primary btn-minier",
										click : function() {
											if (!$(".editADIDlg_needcheck")
													.valid()) {
												return;
											}

											var param = {
												"applyUserName" : $("#editADIDlg_EmployeeUserName").val(),
												"applyUserId" : $("#editADIDlg_EmployeeId").val(),
												"adminssionTime" : $("#editADIDlg_admission_time").val(),
												"graduationTime" : $("#editADIDlg_graduation_time").val(),
												"school" : $("#editADIDlg_graduation_school").val(),
												"professionalType" : $("#editADIDlg_professional_type").val(),
												"professionalTypeValue" : IsNull($("#editADIDlg_professional_type").val()) ? "" : $("#editADIDlg_professional_type").find("option:selected").text(),//获取选项内容
												"major" : $("#editADIDlg_major").val(),
												"education" : $("#editADIDlg_education").val(),
												"educationValue" : IsNull($("#editADIDlg_education").val()) ? "": $("#editADIDlg_education").find("option:selected").text(),//获取选项内容
												"isHigestEDU" : $("#editADIDlg_isHighestEDU").val(),
												"EDUCNumber" : $("#editADIDlg_EDU_C_number").val(),
												"degree" : $("#editADIDlg_academic_degree").val(),
												"degreeValue" : IsNull($("#editADIDlg_academic_degree").val()) ? "": $("#editADIDlg_academic_degree").find("option:selected").text(),//获取选项内容
												"isHighestACA" : $("#editADIDlg_isHighestACA").val(),
												"ACACNumber" : $("#editADIDlg_ACA_C_number").val(),
												"learningStyle" : $("#editADIDlg_learning_style").val(),
												"EDUFileID" : $("#EDU_fileitem").attr("fileID"),
												"EDUFileName" : $("#EDU_fileitem").attr("fileName"),
												"EDUFiled" : IsNull($("#EDU_fileitem").attr("fileID")) ? "": createFileOper($("#EDU_fileitem").attr("fileName"),$("#EDU_fileitem").attr("fileID")),
												"ACAFileID" : $("#ACA_fileitem").attr("fileID"),
												"ACAFileName" : $("#ACA_fileitem").attr("fileName"),
												"ACAFiled" : IsNull($("#ACA_fileitem").attr("fileID")) ? "": createFileOper($("#ACA_fileitem").attr("fileName"),$("#ACA_fileitem").attr("fileID")),
											};

											console.log("param:"
													+ JSON.stringify(param));

											if ($("#editADIDlg").dialog(
													"option", "title") == g_edit) {//编辑
												//获取当前表格中选中行的ID
												var $jqgried = $("#ApplyADI_listtable");
												var selectid = $jqgried.jqGrid(
														'getGridParam',
														'selarrrow');
												setRowData(selectid[0], param);
											} else {
												addNewRow(param);
											}

											$(this).dialog("close");
											resetValidator(); //清除校验

										}
									},
									{
										text : "<spring:message code='0000_cancle'/>",
										"class" : "btn btn-default btn-minier",
										click : function() {
											$(this).dialog("close");
											resetValidator(); //清除校验
										}
									} ],
							close : function() {
								resetValidator(); //清除校验
							}
						});

		$('#editADIDlg_admission_time').datepicker({
			language : getDatepickerLanguageType(),
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd"
		})

		$('#editADIDlg_graduation_time').datepicker({
			language : getDatepickerLanguageType(),
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd"
		})

		$("#editADIDlg_EmployeeUserName").click(function() {
			if (!ApplyADI_tableoper.canedit) {
				return;
			}

			/* console.log("s:" + $("#editADIDlg_EmployeeUserName").val()); */
			 
			//管理员可申请指定或所有人员权限,非管理员只能申请自身的权限
			OpenselecteEmployee(function(data) {
				if(data && data instanceof Array ){
					if (data.length > 0) {
						$("#editADIDlg_EmployeeUserName").val(data[0]["name"]);
						$("#editADIDlg_EmployeeId").val(data[0]["id"]);
					}
				}else if(data){
					$("#editADIDlg_EmployeeUserName").val(data.name);
					$("#editADIDlg_EmployeeId").val(data.id);
				}
				/* console.log("data.length:" + data.length
						+ ",data[0][name]:" + data[0]["name"]
						+ ",data[0][id]:" + data[0]["id"] + ",s2:"
						+ $("#editADIDlg_EmployeeUserName").val()); */
			}, null, false,null,null,null,"2000ApplyADIForm-v1");
		});

		initOperArea("ApplyADI_hislogarea");

		$("#toggle_ApplyADI__hislog").click(
				function(e) {
					$("#assess_ApplyADI_content").toggle();

					if ($("#toggle_ApplyADI__hislog").hasClass(
							"ui-icon-triangle-1-s")) {

						$("#toggle_ApplyADI__hislog").removeClass(
								"ui-icon-triangle-1-s");
						$("#toggle_ApplyADI__hislog").addClass(
								"ui-icon-triangle-1-n")
					} else if ($("#toggle_ApplyADI__hislog").hasClass(
							"ui-icon-triangle-1-n")) {
						$("#toggle_ApplyADI__hislog").removeClass(
								"ui-icon-triangle-1-n");
						$("#toggle_ApplyADI__hislog").addClass(
								"ui-icon-triangle-1-s")
					}
					return false;
				});
		ApplyADI_tableoper = new ApplyADITableOper("ApplyADITable");
		ApplyADI_tableoper.TableHisLog.InitHislogTable("ApplyADI_hislogarea",
				"ApplyADIhislogtable");
		ApplyADI_tableoper.TableHisLog.resizeHislogTable("ApplyADI_hislogarea",
				"ApplyADIhislogtable", getClientWidth() - 130);

		$("#ApplyADI_listtable").jqGrid(
				{

					datatype : 'local',
					mtype : 'post',
					height : 250,
					width : getContentWidth() - 130,
					/* shrinkToFit : false, */
					postData : {
						"querycolumn" : JSON.stringify([ 'id', 'applyUserName',
								'applyUserId', 'adminssionTime',
								'graduationTime', 'school', 'professionalType',
								'professionalTypeValue', 'major', 'education',
								'educationValue', 'isHigestEDU', 'EDUCNumber',
								'degree', 'degreeValue', 'isHighestACA',
								'ACACNumber', 'learningStyle', 'EDUFileID',
								'EDUFileName', 'EDUFiled', 'ACAFileID',
								'ACAFileName', 'ACAFiled' ]),
						"idcolumn" : "id"
					},
					colNames : [ 'ID', ''+getLanguage('auto_1518')+'', ''+getLanguage('auto_1518')+'ID', ""+getLanguage("auto_1487")+"", ""+getLanguage("auto_1489")+"", ""+getLanguage("auto_1492")+"",
							""+getLanguage("1000_professionalType")+"ID", ""+getLanguage("1000_professionalType")+"", ""+getLanguage("auto_1533")+"", ""+getLanguage("auto_1493")+"ID", ""+getLanguage("auto_1493")+"", ""+getLanguage("auto_1494")+"",
							""+getLanguage("auto_1534")+"", ""+getLanguage("auto_1498")+"ID", ""+getLanguage("auto_1498")+"", ""+getLanguage("auto_1497")+"", ""+getLanguage("auto_1535")+"", ""+getLanguage("auto_1499")+"",
							""+getLanguage("auto_1536")+"ID", "EDUFileName", ""+getLanguage("auto_1536")+"", ""+getLanguage("auto_1537")+"ID",
							"ACAFileName", ""+getLanguage("auto_1537")+"" ],
					colModel : [ {
						name : 'id',
						width : 60,
						hidden : true,
						sorttype : "int",
						editable : true
					}, {
						name : 'applyUserName',
						width : 100
					}, {
						name : 'applyUserId',
						hidden : true,
						width : 100
					}, {
						name : 'adminssionTime',
						width : 100
					}, {
						name : 'graduationTime',
						width : 100
					}, {
						name : 'school',
						width : 100
					}, {
						name : 'professionalType',
						hidden : true,
						width : 100
					}, {
						name : 'professionalTypeValue',
						width : 100
					}, {
						name : 'major',
						width : 100
					}, {
						name : 'education',
						hidden : true,
						width : 100
					}, {
						name : 'educationValue',
						width : 100
					}, {
						name : 'isHigestEDU',
						width : 100,
						formatter : 'select',
						editoptions : {
							value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
						}
					}, {
						name : 'EDUCNumber',
						width : 100
					}, {
						name : 'degree',
						hidden : true,
						width : 100
					}, {
						name : "degreeValue",
						width : 100
					}, {
						name : 'isHighestACA',
						width : 100,
						formatter : 'select',
						editoptions : {
							value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
						}
					}, {
						name : 'ACACNumber',
						width : 100
					}, {
						name : 'learningStyle',
						width : 100,
						formatter : 'select',
						editoptions : {
							value : "0:"+getLanguage("auto_1480")+";1:"+getLanguage("auto_1481")+";2:"+getLanguage("auto_1482")+";3:"+getLanguage("auto_1483")+";4:"+getLanguage("auto_1484")+";5:"+getLanguage("certificateType_10")+""
						}
					}, {
						name : "EDUFileID",
						hidden : true,
						width : 100
					}, {
						name : "EDUFileName",
						hidden : true,
						width : 100
					}, {
						name : 'EDUFiled',
						width : 200
					}, {
						name : "ACAFileID",
						hidden : true,
						width : 100
					}, {
						name : "ACAFileName",
						hidden : true,
						width : 100
					}, {
						name : 'ACAFiled',
						width : 200
					} ],
					viewrecords : true,
					  rowList: [],
			            pgbuttons: false,
			            pginput: false,
			            
					pager : $("#ApplyADI_listtable_nav"),

					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				});
		$("#ApplyADI_listtable")
				.jqGrid(

						'navGrid',
						"#ApplyADI_listtable_nav",
						{ //navbar options
							edit :	true, 
							editicon : 'ace-icon fa fa-pencil blue',
							add : true,
							addicon : 'ace-icon fa fa-plus-circle purple',
							search : false,
							editfunc : function() {

								var $jqgried = $("#ApplyADI_listtable");
								var selectid = $jqgried.jqGrid('getGridParam',
										'selarrrow');
								if (selectid.length == 0) {
									return;
								}

								$(".editADIDlg_cell").val("");
								$(".file-item").val("");
								$(".file-item").attr("fileID", "");
								$(".file-item").attr("fileName", "");
								$(".file-item").empty();
								$(".up_file").val("");//置空文件标签的值

								var rowData = $jqgried.jqGrid('getRowData',
										selectid[0]);

								$("#editADIDlg_EmployeeUserName").val(
										rowData["applyUserName"]);
								$("#editADIDlg_EmployeeId").val(
										rowData["applyUserId"]);
								$("#editADIDlg_admission_time").val(
										rowData["adminssionTime"]);
								$("#editADIDlg_graduation_time").val(
										rowData["graduationTime"]);
								$("#editADIDlg_graduation_school").val(
										rowData["school"]);
								$("#editADIDlg_professional_type").val(
										rowData["professionalType"]);
								$("#editADIDlg_major").val(rowData["major"]);
								$("#editADIDlg_education").val(
										rowData["education"]);
								$("#editADIDlg_isHighestEDU").val(
										rowData["isHigestEDU"]);
								$("#editADIDlg_EDU_C_number").val(
										rowData["EDUCNumber"]);
								$("#editADIDlg_academic_degree").val(
										rowData["degree"]);
								$("#editADIDlg_isHighestACA").val(
										rowData["isHighestACA"]);
								$("#editADIDlg_ACA_C_number").val(
										rowData["ACACNumber"]);
								$("#editADIDlg_learning_style").val(
										rowData["learningStyle"]);

								//构造上传文件标签
								createFileElements("EDU_fileitem",
										rowData["EDUFileID"],
										rowData["EDUFileName"]);
								createFileElements("ACA_fileitem",
										rowData["ACAFileID"],
										rowData["ACAFileName"]);
								$(".up_file").val("");//置空文件标签的值

								$("#editADIDlg").dialog("option", "title",
										g_edit);
								$("#editADIDlg").dialog("open");

							},
							addfunc : function() {
								/* addNewRow(); */
								$(".editADIDlg_cell").val("");
								$(".file-item").val("");
								$(".file-item").attr("fileID", "");
								$(".file-item").attr("fileName", "");
								$(".file-item").empty();
								$(".up_file").val("");//置空文件标签的值

								$("#editADIDlg").dialog("option", "title",
										g_add);
								$("#editADIDlg").dialog("open");
							},
							del : true,
							delfunc : function() {

						 	var $jqgried = $("#ApplyADI_listtable");
							var selectid = $jqgried.jqGrid('getGridParam',
										'selarrrow');
							if (selectid.length == 0) {
									return;
								} 
						
								
								OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
									
								   var ids = $jqgried.jqGrid('getGridParam', 'selarrrow');//支持多选
									var v;
									for(var i=ids.length-1;i>=0;i--){		
											//debugger;
											var v=ids[i];
											var rowData = $jqgried.jqGrid('getRowData',v);
											//delCefFileByID(rowData["EDUFileID"]);
											//delCefFileByID(rowData["ACAFileID"]);
											$jqgried.jqGrid("delRowData", v);	 
										};							
								});

							},
							delicon : 'ace-icon fa fa-trash-o red',
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green' 
							
						});
		setJqgridWidthAutoAttr("ApplyADI_listtable", "ApplyADI_listtable_nav");

		  $.validator.addMethod(
		            "editQuestionnaireDlg_compareDate",
		            function (value, element) {
		            	 
		            	var startDate = $('#editADIDlg_admission_time').val();
						var endDate = $('#editADIDlg_graduation_time').val();	
						if(IsNull(startDate) || IsNull(endDate))
							{
							return true;
							}
						return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date
								.parse(endDate.replace("-", "/")));
		            },""+getLanguage("auto_1490")+""
		    );
		  
		  $('#editADIDlg_admission_time').rules("add",{
			  editQuestionnaireDlg_compareDate:true
		  });		
		  $('#editADIDlg_graduation_time').rules("add",{
			  editQuestionnaireDlg_compareDate:true
		  });
		
		ApplyADI_tableoper.init();

	};
	var lastsel = null;
	var g_ApplyADIInit_IsInit = false;
	function openApplyADIDlgInner(option) {

		//debugger;
		if (!g_ApplyADIInit_IsInit) {
			g_ApplyADIInit_IsInit = true;
			ApplyADIInit();
		}

        option["tabletype"] = "ApplyADITable";

        
		ApplyADI_tableoper.open(option);

	}

	function ApplyADITableOper(tableoperdlgid) {
		this.baseTaleconstruct = SimpleTableOper;

		this.baseTaleconstruct(tableoperdlgid);
		delete this.baseTaleconstruct;
		this.preViewCallback = null;
		var tableoper = this;
		var that = this;
		this.fieldvaludchange = function(id) {

		}
		
		this.initctrlstateinner = function (data) {
    		var that = this;
    		ApplyADI_tableoper.canedit = false;
    	 
    		 $("#add_ApplyADI_listtable").hide();
    		 $("#edit_ApplyADI_listtable").hide();
    		 $("#del_ApplyADI_listtable").hide();
    	    {
    			$.each(data["canedit"], function (index, value) {
    				if ("ApplyADI_listtable" == value["ctrlid"]) {
    					ApplyADI_tableoper.canedit = true;
    		    		 $("#add_ApplyADI_listtable").show();
    		    		 $("#edit_ApplyADI_listtable").show();
    		    		 $("#del_ApplyADI_listtable").show();

    				}

    			});
    		}
    	}
		

		this.getApplyEmployeeCtrlID = function() {
			return "ApplyADI_ApplyEmployeeName";
		}
		//申请部门ID

		this.getApplyDepCtrlID = function() {
			return "ApplyADI_ApplyDepName";
		}

		this.dataIsVaild = function() {
			
			 var $jqgrid = $("#ApplyADI_listtable");
	    	   if(IsNull($jqgrid.attr("canedit")) ||  $jqgrid.attr("canedit") != 'true'){//不可编辑，不做判断列表是否为空
					return true;
				}
	    	   
	    	   
	 		   var ids = $jqgrid.jqGrid('getDataIDs');   		
	 		   
	 		   if(ids.length  == 0){
	 			  OpenMsgDlg(""+getLanguage("auto_1602")+"");
	 			   return false;
	 		   }
	 		   
			return true;
		}

		this.getInitTimeID = function() {
			return "ApplyADI_InitData";
		}

		this.otherresize = function() {

		}

		this.canCloseDlg = function() {

			return false;
		}
		this.gethislogparentid = function() {
			return "ApplyADI_hislogarea";
		}
		this.gethislogtableid = function() {
			return "ApplyADIhislogtable";
		}

		this.checkotherdata = function() {
		}

		this.getTabledata = function() {
			var $jqgrid = $("#ApplyADI_listtable")

			$jqgrid.jqGrid("saveRow", lastsel);
			var rows = [];

			var ids = $jqgrid.jqGrid('getDataIDs');
			$.each(ids, function(index, value) {

				var rowdata = $jqgrid.jqGrid('getRowData', value);
			  	if (!IsNull(rowdata["applyUserId"])) { 			
					rows.push(rowdata);
				}

			});

			var data = {
				"ApplyEmployeeid" : $("#ApplyADI_ApplyEmployeeid").val(),
				"items" : JSON.stringify(rows),
				"remark" : $("#ApplyADI_TextBox_Reason").val()
			};

			return data;
		}

		this.getEmployeeID = function() {

			return "ApplyADI_EmployeeName";
		}

		this.getDepNameID = function() {

			return "ApplyADI_DepName";
		}

		this.clearTable = function() {

			/* $("#ApplyADI_ApplyEmployee").val(getEmployeeName());
			$("#ApplyADI_ApplyEmployeeid").val(getEmployeeId()); */

			//$("#ApplyADI_TextBox_Reason").val("");
			//$('#ApplyADI_listtable').jqGrid("clearGridData");
			//TryAddNewRow("ApplyADI_listtable", "code");

			this.clearoperbutton();
			//this.setEditState(true);
		}

 

		this.resizeDlg = function() {
			$("#" + this.ID).dialog("option", "width", getClientWidth() - 100);

			$('#ApplyADI_listtable').setGridWidth(getClientWidth() - 140);

			ApplyADI_tableoper.TableHisLog.resizeHislogTable(
					"ApplyADIhislogarea", "ApplyADIhislogtable",
					getClientWidth() - 140);

		}
		this.getVaildGroupName = function() {
			return "ApplyADI_needcheck";
		}
		//设置表单数据

		this.getCreateEmployeeID = function() {

			return "ApplyADI_EmployeeName";
		}

		this.getCreateEmployeeDepID = function() {
			return "ApplyADI_DepName";
		}
		this.getEmployeeHiddenID = function() {

			return "ApplyADI_EmployeeNameid";
		}

		this.InitTableInner = function(data) {
		}
		this.InitMenuState = function(data) {
		};
		this.getMenuItem = function() {

		}
		this.MenuSelectCallback = function(selectmenuid) {
		}
		this.InitTable = function(data) {

			$("#" + this.getCreateEmployeeID()).val(data["creater"]);
			$("#" + this.getCreateEmployeeDepID()).val(data["createdep"]);
			$("#" + this.getInitTimeID()).val(data["inittimie"]);

			$("#ApplyADI_TextBox_Reason").val(data["remark"]);

			/* 	$("#ApplyADI_ApplyEmployee").val(data["ApplyEmployee"]);
				$("#ApplyADI_ApplyEmployeeid").val(data["ApplyEmployeeid"]); */

			var $jqgrid = $('#ApplyADI_listtable');
			$jqgrid.jqGrid("clearGridData");
			$jqgrid.jqGrid("addRowData", "id", eval(data["items"]));

			//TryAddNewRow("ApplyADI_listtable", "code");

			this.InitTableInner(data);
			//this.setEditState(data["state"] != "OK");

		}

	}

	function uploadCefFile(type) {

		var file = (type == '0') ? document.querySelector('#addEDUFile')
				: document.querySelector('#addACAFile');

		if (IsNull(file.files[0])) {//为空则不作处理
			return;
		}

		var fileitem;
		if (type == '0') {//学历文件
			fileitem = "EDU_fileitem";
		} else {//学位文件
			fileitem = "ACA_fileitem";
		}

		var formData = new FormData();
		formData.append("fromFile", file.files[0]);
		formData.append("type", type);
		formData.append("prevfileID", $("#" + fileitem).attr("fileID"));
		formData.append("token",  sGet("token") );
        PostRequestPlugin({
			src:"/mainFrame/Organize/uploadCefFile",
			processData:false,
			contentType:false,
			needshowloading: true,
			data:formData,
			callback: function(data){

				$(".up_file").val("");//置空文件标签的值

				var fileID = data["fileID"];
				var fileName = data["fileName"];
				console.log("fileID:" + fileID);

				$("#" + fileitem).empty();//置空原来的信息

				var down = "onclick=downCefFile(this)";
				var del = "onclick=delCefFile(this)";

				$("<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
								+ fileName
								+ "'>"
								+ fileName
								+ "</a>"
								+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "
								+ "<i class='glyphicon glyphicon-remove file-delete' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' fileID='"+fileID+"'   parentID='"+fileitem+"' "+del+"></i>")
						.appendTo($("#" + fileitem)); //添加标签			
				$("#" + fileitem).attr("fileID", fileID);
				$("#" + fileitem).attr("fileName", fileName);
			}
		})  
		/* $.ajax({
					url : "/mainFrame/Organize/uploadCefFile",
					type : "post",
					data : formData,
					dataType : "json",

					success : function(data) {
						HidenLoading();
						$(".up_file").val("");//置空文件标签的值

						var fileID = data["fileID"];
						var fileName = data["fileName"];
						console.log("fileID:" + fileID);

						$("#" + fileitem).empty();//置空原来的信息

						var down = "onclick=downCefFile(this)";
						var del = "onclick=delCefFile(this)";

						$("<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
										+ fileName
										+ "'>"
										+ fileName
										+ "</a>"
										+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "
										+ "<i class='glyphicon glyphicon-remove file-delete' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' fileID='"+fileID+"'   parentID='"+fileitem+"' "+del+"></i>")
								.appendTo($("#" + fileitem)); //添加标签			
						$("#" + fileitem).attr("fileID", fileID);
						$("#" + fileitem).attr("fileName", fileName);
					},
					cache : false, // 不缓存
					processData : false, // jQuery不要去处理发送的数据
					contentType : false, // jQuery不要去设置Content-Type请求头
					cache : false,
					async : true,
					error : function(data) {
						HidenLoading();
						OpenMsgDlg(data["param"]);
					}
				}); */

	}

	// 模拟表单提交同步方式下载文件
	// 能够弹出保存文件对话框
	function downCefFile(target) {
		//console.log("down FileID"+getLanguage("auto_1603")+"" + $(target).attr("FileID"));
		var alink = document.createElement('a');
		alink.href = "/mainFrame/Organize/downloadCefFile?fileID="
				+ $(target).attr("FileID");
		document.body.appendChild(alink);
		alink.click();
		document.body.removeChild(alink);
	}

	function delCefFile(target) {
		/* console.log("$(target).attr('FileID'):" + $(target).attr("FileID"));
		$.ajax({
			url : "/mainFrame/Organize/deleteCefFile",
			type : "post",
			data : {
				fileID : $(target).attr("FileID")
			},
			success : function(data) {
				$("#" + $(target).attr("parentID")).empty();

				$("#" + $(target).attr("parentID")).attr("FileID", "");

			},
			error : function(data) {
				OpenMsgDlg(""+getLanguage("auto_1583")+"");
			}
		}); */
		$("#" + $(target).attr("parentID")).empty();
		$("#" + $(target).attr("parentID")).attr("FileID", "");

	}

	function createFileOper(fileName, fileID) {
		var down = "onclick=downCefFile(this)";
		var op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
				+ fileName
				+ "' fileID='"
				+ fileID
				+ "'  "
				+ down
				+ ">"
				+ fileName + "</a>";
		return op;
	}
	function createFileElements(fileitem, fileID, fileName) {
		if (!IsNull(fileID)) {
			$("#" + fileitem).empty();//置空原来的信息			
			var down = "onclick=downCefFile(this)";
			var del = "onclick=delCefFile(this)";

			$(
					"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
							+ fileName
							+ "'>"
							+ fileName
							+ "</a>"
							+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "
							+ "<i class='glyphicon glyphicon-remove file-delete' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' fileID='"+fileID+"'   parentID='"+fileitem+"' "+del+"></i>")
					.appendTo($("#" + fileitem)); //添加标签			
			$("#" + fileitem).attr("fileID", fileID);
			$("#" + fileitem).attr("fileName", fileName);
		}

	}

	var row_count = 0;
	function addNewRow(parm) {
		var table = $('#ApplyADI_listtable');
		//var rowid = table.getGridParam("reccount");//获取行数
		table.addRowData(generateUUID(), parm, "last");
	}

	function setRowData(rowid, parm) {
		var table = $('#ApplyADI_listtable');
		table.setRowData(rowid, parm);
	}
	
	
	function delCefFileByID(targetID) {
		//debugger;
		console.log("targetID:"+targetID);
		if(IsNull(targetID)){
			return;
		}
		PostRequestPlugin({
				src:"/mainFrame/Organize/deleteCefFile",
				needshowloading: false,
				data:{fileID : targetID},
				callback: function(data){
				}
			})  
	/* 	$.ajax({
			url : "/mainFrame/Organize/deleteCefFile",
			type : "post",
			data : {
				fileID : targetID
			},
			success : function(data) {
			},
			error : function(data) {
				OpenMsgDlg(""+getLanguage("auto_1583")+"");
			}
		}); */
	}
	function checkApplyMemberAuth(param){
		PostRequest("/mainFrame/Organize/checkDegreeApplyMemberAuth",
				function(data) {
					if (data["result"] == 'Failed') {
						OpenMsgDlg(data["param"]);
						return;
					}
					$("#editADIDlg_EmployeeUserName").val(param["name"]);
					$("#editADIDlg_EmployeeId").val(param["id"]);
				}, {"id":param["id"]});
	}
	
</script>
<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}

.sec-td {
	min-width: 211px;
}

.red1 {
	color: #F00;
	font-size: 15px;
	font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
		"Microsoft Yahei";
	margin-left: 2px;
}
</style>
