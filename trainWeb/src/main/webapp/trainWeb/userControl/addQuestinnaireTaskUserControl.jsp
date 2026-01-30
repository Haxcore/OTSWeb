<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>


		<div id="TaskQuestinnaireDlg" class="container-fluid" style="display: none">
			<form enctype="multipart/form-data" class="formTable">
					<table>
						<tr>
							<td>
								<spring:message code="auto_2040" />:
							</td>
							<td><input required type="text" id="TaskQuestinnaireDlg_name"
									name="TaskQuestinnaireDlg_name"
									class="form-group TaskQuestinnaireDlg_needcheck TaskQuestinnaireDlg_cell required" />

						</tr>
						<tr>
							<td>
								<spring:message code="auto_2509" />:
							</td>
							<td style="display: flex;align-items: flex-start;">
								<select required id="TaskQuestinnaireDlg_fromType" name="TaskQuestinnaireDlg_fromType"
									style="width:140px"
									class="form-group TaskQuestinnaireDlg_cell TaskQuestinnaireDlg_needcheck">
									<!-- 试卷列表 -->

								</select>
								<div style="margin-left: 15px;">
									<input readonly type="text" id="TaskQuestinnaireDlg_paper" name="TaskQuestinnaireDlg_paper"  class="TaskQuestinnaireDlg_cell" />
									<input type="hidden" id="TaskQuestinnaireDlg_paperId" name="TaskQuestinnaireDlg_paperId"  class="TaskQuestinnaireDlg_cell" />
									<span id="clearPaperBtn" style="height: 30px;" class="btn btn-primary btn-sm"><spring:message code='0000_clear'/></span>
								</div>
								
							</td>
						</tr>
						<tr>
							<td>
								<spring:message code="auto_2047" />:
							</td>
							<td><input required type="checkbox" id="TaskQuestinnaireDlg_MustDone"
									name="TaskQuestinnaireDlg_MustDone" class="form-group TaskExaminationDlg_cell" />

						</tr>
						<tr>
							<td>
								<spring:message code="auto_2052" />:
							</td>
							<td><input required type="text" id="TaskQuestinnaireDlg_profile"
									name="TaskQuestinnaireDlg_profile" class="form-group TaskQuestinnaireDlg_cell" />

						</tr>
						<tr>
							<td>
								<spring:message code="auto_2053" />
							</td>
							<td><select required class="form-group" style="width:140px"
									id="TaskQuestinnaireDlg_finishType">
									<option value="1">
										<spring:message code="auto_1731" />
									</option>
									<option value="2">
										<spring:message code="auto_2054" />
									</option>
								</select></td>
						</tr>

						<tr class="TaskQuestinnaireDlg_finishType TaskQuestinnaireDlg_time">
							<td>
								<spring:message code="0000_starttime" />
							</td>
							<td class="form-group">
								<div class="input-group">
									<input
										class="editQuestionnaireDlg_cell form-control questionnaire-date-picker TaskQuestinnaireDlg_needcheck"
										id="TaskQuestinnaireDlg_startTime" type="text"
										name="TaskQuestinnaireDlg_startTime" placeholder="yyyy-MM-dd HH:mm" />
									<span class="input-group-addon input-group-addon-start ">
										<i class="fa fa-calendar bigger-110"></i>
									</span>


								</div>
							</td>
						</tr>
						<tr class="TaskQuestinnaireDlg_finishType TaskQuestinnaireDlg_time">
							<td>
								<spring:message code="0000_endtime" />
							</td>
							<td class="form-group">
								<div class="input-group">
									<input
										class="editQuestionnaireDlg_cell form-control questionnaire-date-picker TaskQuestinnaireDlg_needcheck"
										id="TaskQuestinnaireDlg_endTime" type="text" name="TaskQuestinnaireDlg_endTime"
										placeholder="yyyy-MM-dd HH:mm" />
									<span class="input-group-addon input-group-addon-end">
										<i class="fa fa-calendar bigger-110"></i>
									</span>
								</div>
							</td>
						</tr>
						<tr>
							<td>
								<spring:message code="z_0262"/>:
							</td>
							<td>
								<input type="number" id="TaskQuestinnaireDlg_weight" min="0" max="100"/>
							</td>
						</tr>
						<tr>
							<td>
								<spring:message code="z_0240" />
							</td>
							<td><select required class="form-group" style="width:140px"
									id="TaskQuestinnaireDlg_needsign">
									<option value="0">
										<spring:message code="auto_677" />
									</option>
									<option value="1">
										<spring:message code="auto_676" />
									</option>
								</select></td>
						</tr>
						<tr>
							<td>
								<spring:message code="z_0257" />
							</td>
							<td><select class="form-group" style="width:fit-content;"
									id="TaskQuestinnaireDlg_trainRequirements">
									<option value="1">
										<spring:message code="z_0258" />
									</option>
									<option value="2">
										<spring:message code="z_0259" />
									</option>
									<option value="3">
										<spring:message code="z_0260" />
									</option>
									<option value="4">
										<spring:message code="z_0261" />
									</option>
								</select></td>
						</tr>

					</table>
			</form>
		</div>
		<script type="text/javascript" language="javascript">

			
			var TaskQuestinnaireDlgCallBack = null;
			var TaskQuestinnaireDlgParam = null;
			var g_TaskQuestinnaireDlg = false;
			var g_OpenTaskQuestinnaireDlgInner_vue = null;
			var langStr = getLangCode();
			var datePickerLang = langStr === "en" ? "en-US" : "zh-CN";
			var TaskQueDlg = null;
			$.validator.addMethod('editQuestionnaireDlg_compareDate',
				function (value, element) {
					var startDate = $('#TaskQuestinnaireDlg_startTime').val();
					var endDate = $('#TaskQuestinnaireDlg_endTime').val();
					return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date.parse(endDate.replace("-", "/")));
				}, "" + getLanguage("auto_2033") + "");

			$('.questionnaire-date-picker').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: datePickerLang,
			});


			function TaskQuestinnaireDlg_finishTypeChange() {
				
				if ($("#TaskQuestinnaireDlg_finishType").val() == "1") {
					$('#TaskQuestinnaireDlg_startTime').removeClass("required");
					$('#TaskQuestinnaireDlg_endTime').removeClass("required");
					$(".TaskQuestinnaireDlg_finishType").hide();
					$('#TaskQuestinnaireDlg_startTime').rules("add", {
						editQuestionnaireDlg_compareDate: false
					});
					$('#TaskQuestinnaireDlg_endTime').rules("add", {
						editQuestionnaireDlg_compareDate: false
					});
				} else {
					$('#TaskQuestinnaireDlg_startTime').addClass("required");
					$('#TaskQuestinnaireDlg_endTime').addClass("required");
					$(".TaskQuestinnaireDlg_finishType").show();
					$('#TaskQuestinnaireDlg_startTime').rules("add", {
						editQuestionnaireDlg_compareDate: true
					});
					$('#TaskQuestinnaireDlg_endTime').rules("add", {
						editQuestionnaireDlg_compareDate: true
					});
				}
			}

			$("#TaskQuestinnaireDlg .input-group-addon-start").on("click", function () {
				$("#TaskQuestinnaireDlg_startTime").trigger("focus");
			})
			$("#TaskQuestinnaireDlg .input-group-addon-end").on("click", function () {
				$("#TaskQuestinnaireDlg_endTime").trigger("focus");
			})
			$('#clearPaperBtn').click(function() {
				$('#TaskQuestinnaireDlg_paper').val('')
				$('#TaskQuestinnaireDlg_paperId').val('')
			})
			$('#TaskQuestinnaireDlg_paper').click(function() {
				
				window.top.openSelecteQuestionnaire(function(res){
					if(res){
						$('#TaskQuestinnaireDlg_paper').val(res.name)
						$('#TaskQuestinnaireDlg_paperId').val(res.id)
					}
				},{"isMult":"0"});
				
			})

			function OpenTaskQuestinnaireDlgInner(callBack, param) {

				if(param.ifCourseSimple){
					$('#TaskQuestinnaireDlg_paper').show()
					$('#clearPaperBtn').show()
					$('#TaskQuestinnaireDlg_fromType').hide()

				}else{
					$('#TaskQuestinnaireDlg_paper').hide()
					$('#clearPaperBtn').hide()
					$('#TaskQuestinnaireDlg_fromType').show()
				}


				if ($("#TaskQuestinnaireDlg_fromType option").length == 0) {
					PostRequest("/mainFrame/trainWeb/Course/selectCourseQuestionnaire", function (data) {
						var tilist = data["child"];
						//遍历数据，append到select标签中
						for (var i = 0; i < tilist.length; i++) {
							var ti = tilist[i];
							$("#TaskQuestinnaireDlg_fromType").append("<option value='" + ti.id + "'>" + ti.name + "</option>");
						}
					}, param);
				}
				TaskQuestinnaireDlgCallBack = callBack;
				TaskQuestinnaireDlgParam = param 

				if (!g_TaskQuestinnaireDlg || !TaskQueDlg) {
					TaskQuestinnaireDlg_finishTypeChange();
					$("#TaskQuestinnaireDlg_finishType").change(TaskQuestinnaireDlg_finishTypeChange);

					g_TaskQuestinnaireDlg = true;

					TaskQueDlg = $("#TaskQuestinnaireDlg").dialog({
						autoOpen: false,
						width: 700,
						title: "" + getLanguage("4000_00") + "",
						modal: true,
						appendTo: "form",
						buttons: [{
								text: "<spring:message code='0000_ok'/>",
								"class": "btn btn-primary btn-minier",
								click: function () {

									if (!$(".TaskQuestinnaireDlg_needcheck").valid()) {

										return;
									}
									var backJson = {
										"isEasyCourse":TaskQuestinnaireDlgParam.ifCourseSimple ? true : '',
										"Questionnaireid": TaskQuestinnaireDlgParam.ifCourseSimple ? $("#TaskQuestinnaireDlg_paperId").val() : $("#TaskQuestinnaireDlg_fromType").val(),
										"finishType": $("#TaskQuestinnaireDlg_finishType").val(),
										"title": $("#TaskQuestinnaireDlg_name").val(),
										"mustDone": $("#TaskQuestinnaireDlg_MustDone").prop("checked"),
										"profile": $("#TaskQuestinnaireDlg_profile").val(),
										"weight": $("#TaskQuestinnaireDlg_weight").val(),
										"needsign": $("#TaskQuestinnaireDlg_needsign").val(),
										"trainRequirements": $("#TaskQuestinnaireDlg_trainRequirements").val(),

									}


									if ($("#TaskQuestinnaireDlg_finishType").val() != "1") {

										backJson["starttime"] = $("#TaskQuestinnaireDlg_startTime").val();
										backJson["endtime"] = $("#TaskQuestinnaireDlg_endTime").val();

										if (backJson["starttime"] > backJson["endtime"]) {
											OpenMsgDlg("" + getLanguage("auto_1820") + "");
											return;
										}

									}
									$(".TaskQuestinnaireDlg_cell").val("");
									$(".date-picker").val("");
									//返回给上一层
									TaskQuestinnaireDlgCallBack(backJson);
									// $(this).dialog("close");
									TaskQueDlg.dialog("close");
								}
							},
							{
								text: "<spring:message code='0000_cancle'/>",
								"class": "btn btn-default btn-minier",
								click: function () {
									// $(this).dialog("close");
									TaskQueDlg.dialog("close");
								}
							}

						],
						close: function () {

						},
					});

				}
				// 清除上次的验证结果
				validateInit.resetForm();
				var jsonParam = param;
				console.log(jsonParam["title"]);

				if (typeof (jsonParam["title"]) != "undefined") {
					$("#TaskQuestinnaireDlg_fromType").val(IsNull(jsonParam["questionnaireid"]) ? "" : jsonParam["questionnaireid"]);
					$("#TaskQuestinnaireDlg_paperId").val(IsNull(jsonParam["questionnaireid"]) ? "" : jsonParam["questionnaireid"]);
					$("#TaskQuestinnaireDlg_paper").val(IsNull(jsonParam["name"]) ? "" : jsonParam["name"]);

					$("#TaskQuestinnaireDlg_name").val(jsonParam["title"]);
					$("#TaskQuestinnaireDlg_finishType").val(jsonParam["finishType"]);

					$("#TaskQuestinnaireDlg_startTime").val((jsonParam["startTime"]));
					$("#TaskQuestinnaireDlg_endTime").val((jsonParam["endTime"]));
					$("#TaskQuestinnaireDlg_MustDone").prop("checked", jsonParam["mustDone"]);
					$("#TaskQuestinnaireDlg_profile").val((jsonParam["profile"]));
					$("#TaskQuestinnaireDlg_weight").val((jsonParam["weight"]))
					$("#TaskQuestinnaireDlg_needsign").val((jsonParam["needsign"]));
					$("#TaskQuestinnaireDlg_trainRequirements").val(jsonParam["trainRequirements"]);
					TaskQuestinnaireDlg_finishTypeChange();
				}
				else {
					$(".TaskQuestinnaireDlg_cell").val("");
					$(".date-picker").val("");
					$("#TaskQuestinnaireDlg_weight").val(0)
					$("#TaskQuestinnaireDlg_needsign").val("0");
					$("#TaskQuestinnaireDlg_trainRequirements").val("");

					$("#TaskQuestinnaireDlg_finishType").val("1");
					$("#TaskQuestinnaireDlg_MustDone").prop("checked", true);
					TaskQuestinnaireDlg_finishTypeChange();
				}

				// $("#TaskQuestinnaireDlg").dialog("open");
				TaskQueDlg.dialog("open");
				return false;
			}
		</script>
		<style>
			.TaskQuestinnaireDlg_time label.error {
				display: inline-block;
				position: absolute;
				left: 0;
				bottom: -9px;
			}

			.TaskQuestinnaireDlg_time .input-group {
				padding-bottom: 15px;
			}

			/* .ui-dialog{
			overflow: visible !important;
			top: 150px !important;
		} */
			/* #TaskQuestinnaireDlg{
			overflow: visible;
		} */
		</style>