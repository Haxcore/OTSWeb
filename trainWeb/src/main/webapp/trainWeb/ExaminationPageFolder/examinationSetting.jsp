<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>

<head>
	<meta charset="utf-8">
	<title></title>
	<style>
		#examinationSettingTemplate #examinationTime,
		#examinationSettingTemplate #passmark {
			width: 300px;
		}

		#examinationSettingTemplate .inputCompany {
			line-height: 34px;
			padding-left: 6px;
			padding-right: 6px;
		}
		.inputWrapCom .inputLabel{
			width: 190px !important;
		}
		.el-collapse-item{
			margin: 4px 0;
			border: 1px solid #cdd8e3 !important;
		}
		.el-collapse-item__header{
			background-color: #eef4f9 !important;
			color: #4c8fbd !important;
			font-weight: 600 !important;
			padding-left: 15px !important;
			height: 36px !important;
    		line-height: 36px !important;
		}
		.collapse_content{
			margin-top: 15px;
		}
		.el-collapse-item__wrap{
			overflow: visible !important;
		}
	</style>
	
</head>

<body>
<form>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" />
	<script type="text/javascript" language="javascript" src="/mainFrame/trainWeb/css/eui.js"></script>


	<div class="row-fluid" id="examinationSettingTemplate">

		<div id="Setting">
			<el-collapse v-model="activeName" accordion>
				<el-collapse-item :title="title1" name="1">
					<div class="collapse_content">
						<input-wrap label="<spring:message code='auto_2308' />:" :required= "true">
							<template v-slot:input-info>
								<div class="diF">
									<input class="form-control digits" id="examinationTime" min=0 type="number"
										number required />
									<span class="inputCompany" style="min-width: 60px">
										<spring:message code="auto_1792" />
									</span>
								</div>
								<div class="inputTips">(
									<spring:message code="auto_2309" />0
									<spring:message code="auto_2310" />)
								</div>
							</template>
						</input-wrap>
						<input-wrap label="<spring:message code="auto_2046" />:" :required= "true" >
							<template v-slot:input-info>
								<div class="diF">
									<input class="form-control digits" max=100 id="passmark" type="number"
										required />
									<span class="inputCompany" style="min-width: 60px">%</span>
								</div>
								<div class="inputTips">(
									<spring:message code="auto_2311" />150
									<spring:message code="auto_2312" />60%
									<spring:message code="auto_2313" />90
									<spring:message code="auto_2314" />)
								</div>
							</template>
						</input-wrap>
						<input-wrap label="<spring:message code="auto_2485" />" >
							<template v-slot:input-info>
								<div class="diF">
									<input type="text" placeholder="<spring:message code='0000_clickselect'/>" class="date-picker form-control"
										id="examinationStartDate" />
									<div class="inputCompany">
										<spring:message code="auto_1800" />
									</div>
									<input type="text" placeholder="<spring:message code='0000_clickselect'/>" class="date-picker form-control"
										id="examinationEndDate" />
									<a id="clearDate" data-toggle="tooltip" title="<spring:message code='x_0456'/>" class="fa fa-close"
										style="align-self: center; padding-left: 4px;"></a>
								</div>
							</template>
						</input-wrap>

						<input-wrap label="<spring:message code="2001_31" />:" >
							<template v-slot:input-info>
								<input class="form-control" id="examinationSituation" type="text" />
							</template>
						</input-wrap>

						<input-wrap label="<spring:message code="auto_2315" />:" >
							<template v-slot:input-info>
								<label class="radio-inline" style="padding-top: 5px">
									<input type="radio" class="btn-sm btn-default" name="answerState"
										id="answerStateOption1" value="0">
									<spring:message code="auto_2316" /></input>
								</label>
								<label class="radio-inline" style=" padding-top: 5px">
									<input type="radio" class="btn-sm btn-default" name="answerState"
										id="answerStateOption2" value="1">
									<spring:message code="auto_2317" /></input>
								</label>
							</template>
						</input-wrap>
						
						<input-wrap label="<spring:message code="y_0263" />:" >
							<template v-slot:input-info>
								<label style="padding-top: 5px">
									<input type="checkBox" name="AIScore" id="AIScore" />
									<spring:message code="y_0221" />
								</label>
							</template>
						</input-wrap>

						
						<input-wrap label="<spring:message code='x_0298'/>:">
							<template v-slot:input-info>
								<input class="required" id="directDeal" name="directDeal"
									placeholder="<spring:message code='x_0299'/>" type="text" readonly />
								<a class="fa fa-question" data-toggle="tooltip"
									title="<spring:message code='x_0457'/>"></a>
								<a id="clearDealer" class="fa fa-close" data-toggle="tooltip"
									title="<spring:message code='x_0458'/>"></a>
							</template>
						</input-wrap>
						<input-wrap hidden label="<spring:message code='4000_44' />: " style="display:none">
							<template v-slot:input-info>
								<textarea style="width:600px" class="form-control" id="profile"
									type="text"></textarea>
							</template>
						</input-wrap>
					</div>
				</el-collapse-item>
				<el-collapse-item :title="title2" name="2">
					<div class="collapse_content">

						<input-wrap label="<spring:message code='auto_2318' />:" >
						<template v-slot:input-info>
							<label style="padding-top: 5px"><input type="checkBox" name="canlookscore"
									id="canlookscore" />
								<spring:message code="auto_2319" />
							</label>
						</template>
						</input-wrap>
						<input-wrap label="<spring:message code='x_0308'/>:">
							<template v-slot:input-info>
								<div class="diF">
									<input type="text" placeholder="<spring:message code='0000_clickselect'/>" class="date-picker form-control"
										id="canlookscoreDate" />
									<a id="clearScorePubTime" data-toggle="tooltip" title="<spring:message code='x_0456'/>"
										class="fa fa-close"
										style="align-self: center; padding-left: 4px;"></a>
								</div>
							</template>
						</input-wrap>
						<input-wrap label="<spring:message code='auto_2320' />:" >
							<template v-slot:input-info>
								<label style="padding-top: 5px"><input type="checkBox" name="checkPermission"
										id="checkPermission" />
									<spring:message code="auto_2319" />
								</label>
							</template>
						</input-wrap>

						<input-wrap label="<spring:message code='auto_2050'/>:" >
							<template v-slot:input-info>
								<label style="padding-top: 5px"><input type="checkBox" name="fixPemission"
										id="fixPemission" />
									<spring:message code="auto_2003" />
								</label>
							</template>
						</input-wrap>
						<div class="form-inline forfixPemission">
							<input-wrap label="<spring:message code='auto_2051' />: " >
							<template v-slot:input-info>
								<input type="number" min=1 max=10000 class="form-control" name="fixTime"
									id="fixTime"></input>
							</template>
							</input-wrap>
						</div>
					</div>
				</el-collapse-item>
				<el-collapse-item :title="title3" name="3">
					<div class="collapse_content">

						<div class="form-inline forAnswerStateOption2">
							<input-wrap label="<spring:message code='x_0310'/>:">
								<template v-slot:input-info>
									<input type="checkBox" id="canCheckBack" />
								</template>
							</input-wrap>
						</div>

						<input-wrap label="<spring:message code='z_0435'/>: " style="display: none;">
							<template v-slot:input-info>
								<label style="padding-top: 5px"><input type="checkBox" name="snapPemission"
										id="snapPemission" />
									<spring:message code="z_0436" />
								</label>
							</template>
						</input-wrap>
						<div class="form-inline forSnapPemission" style="display: none;">
							<input-wrap label="<spring:message code='z_0437'/>: ">
								<template v-slot:input-info>
									<input type="number" min=1 max=500 class="form-control" name="snapTime"
										id="snapTime"></input>
								</template>
							</input-wrap>
						</div>


						<input-wrap label="<spring:message code='x_0311'/>: " >
							<template v-slot:input-info>
								<label style="padding-top: 5px"><input type="checkBox" name="checkOnlinePemission"
										id="checkOnlinePemission" />
								</label>
							</template>
						</input-wrap>
						<div class="form-inline forCheckOnlinePemission">
							<input-wrap label="<spring:message code='y_0106'/>">
								<template v-slot:input-info>
									<a class="fa fa-question-circle" data-placement="bottom" data-toggle="tooltip" title="<spring:message code='x_0312'/>"></a>
									：
									<input type="number" min=1 max=500 class="form-control" name="checkOnlineTime"
										id="checkOnlineTime"></input>
								</template>
							</input-wrap>
						</div>

						<input-wrap label="<spring:message code='z_0491'/>: ">
							<template v-slot:input-info>
								<label style="padding-top: 5px"><input type="checkBox"
										name="switchPemission" id="switchPemission" />
									<spring:message code="z_0492" />
								</label>
							</template>
						</input-wrap>
						<div class="form-inline forSwitchPemission">
							<input-wrap label="<spring:message code='z_0493'/>: ">
								<template v-slot:input-info>
									<input type="number" min=1 max=500 class="form-control"
										name="switchTime" id="switchTime"></input>
								</template>
							</input-wrap>
						</div>
						<div class="form-inline">
							<input-wrap label="<spring:message code='x_0313'/>: ">
								<template v-slot:input-info>
									<input type="checkbox" class="form-control" id="forbidOper"></input>
								</template>
							</input-wrap>
						</div>
						<div class="form-inline">
							<input-wrap label="<spring:message code='x_0314'/>: ">
								<template v-slot:input-info>
									<input type="checkbox" class="form-control" id="paperRandom"></input>
								</template>
							</input-wrap>
						</div>

					</div>
				</el-collapse-item>
			</el-collapse>			
		</div>

		<div style="padding-top: 10px;">
			<button type='button' id="saveBtn" class="btn btn-primary control-label">
				<spring:message code="auto_1217" />
			</button>
		</div>
	</div>
</form>

		
</body>
<script type="text/javascript">

	function changePemission() {
		if ($("#fixPemission").is(":checked")) {

			$(".forfixPemission").show();
		} else {
			$(".forfixPemission").hide();
		}
	}
	function changeAnswerType() {
		if ($("#answerStateOption2").is(":checked")) {

			$(".forAnswerStateOption2").show();
		} else {
			$(".forAnswerStateOption2").hide();
		}
	}

	function changeSnapPemission() {
		// if ($("#snapPemission").is(":checked")) {

		// 	$(".forSnapPemission").show();
		// } else {
		// 	$(".forSnapPemission").hide();
		// }
	}

	function changeCheckOnlinePemission() {
		if ($("#checkOnlinePemission").is(":checked")) {

			$(".forCheckOnlinePemission").show();
		} else {
			$(".forCheckOnlinePemission").hide();
		}
	}

	function changeLookScore() {
		var lookScore = $("#canlookscore")[0].checked;
		if (lookScore) {
			$("#checkPermission").attr("disabled", false);
			$("#checkPermission").parent().css("color", '#333');

			$("#canlookscoreDate").attr("disabled", false);
			$("#canlookscoreDate").parent().css("color", '#333');
		} else {
			$("#checkPermission").prop("checked", false);
			$("#checkPermission").attr("disabled", true)
			$("#checkPermission").parent().css("color", '#999');

			$("#canlookscoreDate").prop("checked", false);
			$("#canlookscoreDate").attr("disabled", true)
			$("#canlookscoreDate").parent().css("color", '#999');
		}
	}

	function changeSwitchPemission() {
		if ($("#switchPemission").is(":checked")) {

			$(".forSwitchPemission").show();
		} else {
			$(".forSwitchPemission").hide();
		}
	}

	var directDeal = {};
	$(function () {
		var examinationSettingVue = new Vue({
			el: "#examinationSettingTemplate",
			data(){
				return{
					activeName:'1',
					title1:getLanguage('x_0303'),
					title2:getLanguage('x_0307'),
					title3:getLanguage('x_0309'),
				}
			},
		})

		$("[data-toggle='tooltip']").tooltip();

		$("#fixPemission").change(function () {
			changePemission();
		})

		$("#canlookscore").change(function () {
			changeLookScore();
		})

		$("#snapPemission").change(function () {
			changeSnapPemission();
		})

		$("#checkOnlinePemission").change(function () {
			changeCheckOnlinePemission();
		})

		$("#switchPemission").change(function () {
			changeSwitchPemission();
		})

		//初始化基本信息
		var pState = parseInt(GetRequest()["pState"]);//考试发布状态
		var id = sessionStorage.getItem("examinationId");
		var param = { "id": id };

		PostRequest("selectExaminationSetting", function (data) {

			console.error("" + getLanguage("auto_2321") + "", data)

			$("#examinationTime").val(data["examinationTime"]);
			$("#passmark").val(data["passmark"]);
			$("#examinationStartDate").val(data["startTime"]);
			$("#examinationEndDate").val(data["deadline"]);
			$("#examinationSituation").val(data["situation"]);

			$("#fixTime").val(data["fixTime"]);
			$("#snapTime").val(data["snapTime"]);
			$("#switchTime").val(data["switchTime"]);
			$("#checkOnlineTime").val(data["checkOnlineTime"]);
			$("#AIScore").prop("checked", data["openAI"])
			
			
			if (data.directDeal && data.directDeal.length > 0) {
				var str = "";
				data.directDeal.forEach(e => {
					str += e.name + ";";
				});
				$("#directDeal").val(str);
			}
			directDeal = data.directDeal;



			if (data["state"] == "0") {
				$("#answerStateOption1").prop("checked", true)
			} else {
				$("#answerStateOption2").prop("checked", true)
			}
			$("#profile").val(data["profile"]);

			if (data["fixPemission"]) {
				$("#fixPemission").prop("checked", true);
			}
			else {
				$("#fixPemission").prop("checked", false);
			}

			if (data["snapPemission"]) {
				$("#snapPemission").prop("checked", true);
			}
			else {
				$("#snapPemission").prop("checked", false);
			}


			if (data["checkOnlinePemission"]) {
				$("#checkOnlinePemission").prop("checked", true);
			}
			else {
				$("#checkOnlinePemission").prop("checked", false);
			}

			if (data["switchPemission"]) {
				$("#switchPemission").prop("checked", true);
			}
			else {
				$("#switchPemission").prop("checked", false);
			}

			// 是否允许查看答案
			if (data["checkPermission"]) {
				$("#checkPermission").prop("checked", true);
			}
			else {
				$("#checkPermission").prop("checked", false);
			}
			// 是否允许查看成绩
			if (data["canlookscore"]) {
				$("#canlookscore").prop("checked", true);
				if (data.canlookscoreDate) {
					$("#canlookscoreDate").val(data.canlookscoreDate)
				}
			}
			else {
				$("#canlookscore").prop("checked", false);
			}
			if (data.canCheckBack) {
				$("#canCheckBack").prop("checked", true);
			}
			else {
				$("#canCheckBack").prop("checked", false);
			}
			$("#forbidOper").prop("checked",data.forbidOper);
			$("#paperRandom").prop("checked",data.paperRandom);
			changePemission();
			changeLookScore();
			changeSnapPemission();
			changeSwitchPemission();
			changeAnswerType();
			changeCheckOnlinePemission();
		}, param);
		//保存设置信息
		$("#saveBtn").click(function () {
			/*  if(!!pState){
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return;
				} */
			examinationSettingVue.activeName = '1'
			if (!!parseInt(sessionStorage.getItem("examPubState"))) {
				OpenMsgDlg("" + getLanguage("auto_1807") + "");
				return false;
			}

			if (!$(".form-control").valid()) {
				return;
			}
			if (document.getElementById("fixPemission").checked) {
				if (IsNull($("#fixTime").val())) {

					OpenMsgDlg("" + getLanguage("auto_2322") + "");
					return;
				}
				else if (!(/(^[1-9]\d*$)/.test($("#fixTime").val()))) {
					OpenMsgDlg("" + getLanguage("auto_2323") + "");
					return;
				}

			}
			if (document.getElementById("snapPemission").checked) {
				if (IsNull($("#snapTime").val())) {

					OpenMsgDlg(getLanguage("z_0438"));
					return;
				}
				else if (!(/(^[1-9]\d*$)/.test($("#snapTime").val()))) {
					OpenMsgDlg(getLanguage("z_0437") + ":" + getLanguage("auto_2323") + "");
					return;
				}
			}

			if (document.getElementById("checkOnlinePemission").checked) {
				if (IsNull($("#checkOnlineTime").val())) {

					OpenMsgDlg(getLanguage('x_0315'));
					return;
				}
				else if (!(/(^[1-9]\d*$)/.test($("#checkOnlineTime").val()))) {
					OpenMsgDlg(getLanguage('x_0316'));
					return;
				}
			}
			let canCheckOnline = document.getElementById("checkOnlinePemission").checked
			let canCheckOnlineTime = $("#checkOnlineTime").val()
			let examTime = $("#examinationTime").val() 
			let num = Number(examTime) / Number(canCheckOnlineTime)
			if(canCheckOnline && num <=2 ){
				OpenMsgDlg(getLanguage('x_0317'))
				return
			}
			if (document.getElementById("switchPemission").checked) {
				if (IsNull($("#switchTime").val())) {

					OpenMsgDlg(getLanguage("z_0494"));
					return;
				}
				else if (!(/(^[1-9]\d*$)/.test($("#switchTime").val()))) {
					OpenMsgDlg(getLanguage("z_0493") + ":" + getLanguage("auto_2323") + "");
					return;
				}

			}

			var answerState = ($("#answerStateOption1").prop("checked")) ? 0 : 1;
			var param = {
				"id": id,
				"name": $("#examinationTime").val(),
				"passmark": $("#passmark").val(),
				"profile": $("#profile").val(),
				"startTime": $("#examinationStartDate").val(),
				"deadline": $("#examinationEndDate").val(),
				"examinationTime": $("#examinationTime").val(),
				"situation": $("#examinationSituation").val(),
				"answerState": answerState,
				"checkPermission": document.getElementById("checkPermission").checked,
				"fixPemission": document.getElementById("fixPemission").checked,
				"canlookscore": document.getElementById("canlookscore").checked,
				"fixTime": $("#fixTime").val(),
				"snapPemission": document.getElementById("snapPemission").checked,
				"snapTime": $("#snapTime").val(),
				"checkOnlinePemission": document.getElementById("checkOnlinePemission").checked,
				"checkOnlineTime": $("#checkOnlineTime").val(),
				"switchPemission": document.getElementById("switchPemission").checked,
				"switchTime": $("#switchTime").val(),
				"directDeal": JSON.stringify(directDeal),
				"canCheckBack": document.getElementById("canCheckBack").checked,
				"canlookscoreDate": $("#canlookscoreDate").val(),
				"forbidOper": document.getElementById("forbidOper").checked,
				"paperRandom": document.getElementById("paperRandom").checked,
				"openAI":document.getElementById("AIScore").checked,
			};
			PostRequest("updateExaminationSetting", function (data) {
				callbackFunction(data);
			}, param);
		});
		// $('#examinationStartDate').datetimepicker({
		// 	format: "YYYY-MM-DD HH:mm",
		// 	locale: getDatepickerLanguageType()
		// });
		// $('#examinationEndDate').datetimepicker({
		// 	format: "YYYY-MM-DD HH:mm",
		// 	locale: getDatepickerLanguageType()
		// });
		$('.date-picker').datetimepicker({
			format: "YYYY-MM-DD HH:mm",
			locale: getDatepickerLanguageType()
		});

		if (!IsNull(parent.resizeexaminationSetting)) {
			parent.resizeexaminationSetting();
		}
		$("#directDeal").click(function () {
			//取出id数组对象
			var idArray = directDeal.map(e => {
				return e.id;
			})
			var nameArray = directDeal.map(e => {
				return e.name;
			})
			OpenselecteEmployee(
				function (data) {
					$.each(data, function (i, v) {
						directDeal = data;
						var str = "";
						data.forEach(e => {
							str += e.name + ";"
						});
						$("#directDeal").val(str);
					});
				}, {}, true, idArray, nameArray, [])
		});
		$("#clearDealer").click(function () {
			debugger
			$("#directDeal").val("");
			directDeal = [];
		});
		//清空时间
		$("#clearDate").click(function () {
			$("#examinationStartDate").val("");
			$("#examinationEndDate").val("");
		})
		$("#clearScorePubTime").click(function () {
			$("#canlookscoreDate").val("");
		})
		$("#answerStateOption1").click(function () {
			changeAnswerType();
		})
		$("#answerStateOption2").click(function () {
			changeAnswerType();
		})
	});
	//回调函数
	function callbackFunction(data) {
		if (data["result"] == "success") {
			OpenMsgDlg("" + getLanguage("auto_1761") + "");
		} else {
			OpenMsgDlg(data["param"]);
		}
	}
/* 	var setting=new Vue({
			el : "#examSetting",
			data:{
				examinationTime:0,
				startTime:"",
				deadline:"",
				states:[
					{id:1,name:''+getLanguage('auto_2316')+''},
					{id:2,name:''+getLanguage('auto_2317')+''},
				]
			}
		}); */
</script>

</html>