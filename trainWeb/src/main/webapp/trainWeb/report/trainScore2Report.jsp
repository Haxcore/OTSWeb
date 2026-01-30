<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>

<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="../css/eui.js"></script>
		<link rel="stylesheet" href="../css/eui.css" />
</head>

<body>
	<form>

		<div class="container-fluid  form-horizontal " id="filter" style="margin-top: 15px; ">
			<div class="row-fluid form-group" style="display: flex;">
				<div style="width:19%">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="z_0543" />
						</label>
						<div class="col-md-8">
							<input id="filter_nameid" type="hidden" class="filter" />
							<input type="text" id="filter_name"
								placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly"
								class="form-control filter" />

						</div>
					</div>
				</div>

				<div style="width:19%">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2001_10" />
						</label>
						<div class="col-md-8">
							<input id="filter_depid" type="hidden" class="filter" />
							<input id="filter_dep" type="text" readonly="readonly" class="form-control filter"
								for="Input_Depart" placeholder="<spring:message code='0000_clickselect'/>">
						</div>
					</div>
				</div>

				<div style="width:19%">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="auto_2163" />
						</label>
						<div class="col-md-8">
							<input id="filter_companyid" type="hidden" class="filter" />
							<input id="filter_company" type="text" readonly="readonly"
								class="form-control filter" for="Input_Company"
								placeholder="<spring:message code='0000_clickselect'/>">
						</div>
					</div>
				</div>

				<div style="width:19%">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right filter">
							<spring:message code="1000_TrainTag" />
						</label>
						<div class="col-md-8">
							<input id="filter_questiontitleid" type="hidden" class="filter" />
							<input id="filter_questiontitle" type="text" readonly="readonly"
								class="form-control filter" for="Input_Depart"
								placeholder="<spring:message code='0000_clickselect'/>">
						</div>
					</div>
				</div>

				<div style="width:19%" style="float: right;margin-top: 5px;">
					<div class="btn-group pull-right">
						<button class="btn btn-primary " type='button' id="query">
							<spring:message code="auto_2429" />
						</button>
						<button class="btn btn-default " type='button' id="clear">
							<spring:message code="0000_clear" />
						</button>

					</div>
				</div>


			</div>
		</div>



	</form>
	<%@ include file="../../commonResource/jsp/head.jsp" %>
		<div id="paperAnalyzeGrid">
			<div id="canvas-holder" style="width: 60%; margin: auto">
				<canvas id="canvas" style="margin: auto"></canvas>
			</div>
		</div>
		<script type="text/javascript">

			$("#filter_questiontitle").click(function () {
				let param = 'knowledge'

				const ids = $("#filter_questiontitleid").val().split(",")
				const names = $("#filter_questiontitle").val().split(",")

				window.top.openSelecteQuestionTitle(function (data) {

					if (!data) {
						let arr = {}
						ids.map((val, index) => {
							names.map((_e, indey) => {
								if (val != '' && _e != '' && index == indey) {
									arr[val] = {
										id: val,
										name: _e
									}
								}
							})
						})
						console.log('arr', arr);
						return arr
					}
					$("#filter_questiontitle").val("");
					$("#filter_questiontitleid").val("");

					var jsonTagids = '';
					var jsonTagNames = '';

					$.each(data, function (i, v) {
						jsonTagids += v.id + ",";
						jsonTagNames += v.name + ",";
					});
					$("#filter_questiontitle").val(jsonTagNames);
					$("#filter_questiontitleid").val(jsonTagids);

				}, param);


			});



			//事件函数
			$("#filter_dep").click(function () {


				OpenSelecteMulDep(function (data) {

					$("#filter_dep").val("");
					$("#filter_depid").val("");

					$.each(data, function (i, v) {

						if ($("#filter_dep").val() == "") {
							$("#filter_dep").val(v["value"]);
							$("#filter_depid").val(v["id"]);
						} else {
							$("#filter_dep").val(
								$("#filter_dep").val() + ","
								+ v["value"]);
							$("#filter_depid").val(
								$("#filter_depid").val()
								+ "," + v["id"]);


						}
					});
				});
			});


			$("#filter_company").click(function () {


				OpenSelecteMulVisitorCompany(function (data) {

					$("#filter_company").val("");
					$("#filter_companyid").val("");

					$.each(data, function (i, v) {

						if ($("#filter_company").val() == "") {
							$("#filter_company").val(v["value"]);
							$("#filter_companyid").val(v["id"]);
						} else {
							$("#filter_company").val(
								$("#filter_company").val() + ","
								+ v["value"]);
							$("#filter_companyid").val(
								$("#filter_companyid").val()
								+ "," + v["id"]);


						}
					});
				});
			});


			$("#filter_name").click(function () {
				window.top.openSelecteExamAnalyze(function (data) {
					debugger;
					if (data.length > 0) {
						$("#filter_name").val(data[0]["name"]);
						$("#filter_nameid").val(data[0]["id"]);
					}
				}, { authcode: "_SCOREANALYZE2" });

			})
			$("#query").click(function () {


				//过滤参数
				var param = {
					"examid": $("#filter_nameid").val(),
					"depid": $("#filter_depid").val(),
					"companyid": $("#filter_companyid").val(),
					"questiontitleid": $("#filter_questiontitleid").val(),
					"token": sGet("token")
				};
				//清空数据源
				//	barChartData.datasets.forEach(function(dataset) {
				//dataset.data.splice(0, dataset.data.length);
				//	});
				//valueList.splice(0, valueList.length);
				//成绩数据请求
				if (IsNull($("#filter_nameid").val())) {
					OpenMsgDlg("" + getLanguage("auto_2384") + "");
					return;
				}
				if (IsNull($("#filter_questiontitleid").val())) {
					OpenMsgDlg(getLanguage("z_0071"));
					return;
				}

				$.ajax({
					url: "/mainFrame/trainWeb/queryexamanalye2",
					type: "post",
					data: param,
					dataType: "json",
					success: function (data) {
						if (!data || !data.data || data.data.length == 0) {
							OpenMsgDlg(getLanguage('x_0579'));
							return;
						}
						$("#canvas-holder").html("");
						data["data"].forEach(function (ele,
							index, self) {

							var barChartData = {
								labels: ele.dep,
								datasets: [{
									label: ele.title,
									backgroundColor: "rgba(75,192,192,1)",
									data: ele.score
								}]
							};
							build(barChartData);
							//	myBar.data.datasets[0].data[index] = ele.number;

							//valueList[index] = ele.title;
						});
						myBar.update();
					},
					cache: false,
					async: true,
					error: function (e) {
					}
				});
			});



			$("#clear").click(function () {
				$(".filter").val("");

			});
		</script>
		<script>
			var barChartData = {
				labels: [],
				datasets: [{
					label: '' + getLanguage('auto_2429') + '(' + getLanguage('x_0580') + ')',
					backgroundColor: "rgba(75,192,192,1)",
					data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
				}]
			};

			function build(barChartData) {

				//var ctx = document.getElementById('canvas').getContext('2d');
				var $canvas = $('<canvas id="canvas1" style="margin: auto"></canvas>');

				$canvas.appendTo($("#canvas-holder"));

				window.myBar = new Chart(
					$canvas,
					{
						type: 'horizontalBar',
						data: barChartData,
						options: {
							pointDot: true,//显示坐标数据点
							responsive: true,//响应式
							title: {
								display: false,
								text: 'TOP10'
							},
							tooltips: {
								mode: 'index',
								intersect: true
							},
							scales: {
								yAxes: [{
									display: true,
									beginAtZero: true,
									id: 'y-axis-1',
								}],
								xAxes: [{
									display: true,
									beginAtZero: true,
								}],
							},
							hover: {
								animationDuration: 0
							},
							animation: {
								duration: 1,
								onComplete: function () {
									var chartInstance = this.chart, ctx = chartInstance.ctx;
									ctx.font = Chart.helpers
										.fontString(
											Chart.defaults.global.defaultFontSize,
											Chart.defaults.global.defaultFontStyle,
											Chart.defaults.global.defaultFontFamily);
									ctx.textAlign = 'left';
									ctx.textBaseline = 'bottom';
									ctx.fillStyle = '#006080';
									this.data.datasets
										.forEach(function (dataset, i) {
											var meta = chartInstance.controller
												.getDatasetMeta(i);
											meta.data
												.forEach(function (arc,
													index) {
													var data = valueList[index];
													var ct = Math
														.round(arc._model.width * 0.35);
													if (ct < 12) {
														ct = 12;
													}
													ctx.font = ct
														+ 'px Arial';
													if (data != null) {
														ctx.fillText(
															data,
															60,
															data >= 0 ? arc._model.y : arc._model.y + 10);//添加文字到图标元素元数据的坐标
													}
												});
										});
								}
							},
						}
					});
			}
			var valueList = new Array();
			window.onload = function () {

				//build(barChartData);
				//build(barChartData);

				var ctx = document.getElementById('canvas').getContext('2d');


				window.myBar = new Chart(
					ctx,
					{
						type: 'horizontalBar',
						data: barChartData,
						options: {
							pointDot: true,//显示坐标数据点
							responsive: true,//响应式
							title: {
								display: false,
								text: 'TOP10'
							},
							tooltips: {
								mode: 'index',
								intersect: true
							},
							scales: {
								yAxes: [{
									display: true,
									beginAtZero: true,
									id: 'y-axis-1',
								}],
								xAxes: [{
									display: true,
									beginAtZero: true,
								}],
							},
							hover: {
								animationDuration: 0
							},
							animation: {
								duration: 1,
								onComplete: function () {
									var chartInstance = this.chart, ctx = chartInstance.ctx;
									ctx.font = Chart.helpers
										.fontString(
											Chart.defaults.global.defaultFontSize,
											Chart.defaults.global.defaultFontStyle,
											Chart.defaults.global.defaultFontFamily);
									ctx.textAlign = 'left';
									ctx.textBaseline = 'bottom';
									ctx.fillStyle = '#006080';
									this.data.datasets
										.forEach(function (dataset, i) {
											var meta = chartInstance.controller
												.getDatasetMeta(i);
											meta.data
												.forEach(function (arc,
													index) {
													var data = valueList[index];
													var ct = Math
														.round(arc._model.width * 0.35);
													if (ct < 12) {
														ct = 12;
													}
													ctx.font = ct
														+ 'px Arial';
													if (data != null) {
														ctx.fillText(
															data,
															60,
															data >= 0 ? arc._model.y : arc._model.y + 10);//添加文字到图标元素元数据的坐标
													}
												});
										});
								}
							},
						}
					});
			};
		</script>
		<script>
			function LongToDateTime(longDate) {
				var date = new Date(longDate);
				var dateType = "";
				dateType = date.getFullYear() + "-" + date.getMonth() + "-"
					+ date.getDay();
				console.log(longDate);
				console.log(date.getMonth());
				return dateType;
			};
			function DateToLong(eDate) {
				var longValue = eDate.getTime();
				return longValue;
			};
			$('.date-picker').datepicker({
				language: getDatepickerLanguageType(),
				autoclose: true,
				todayHighlight: true,
				format: "yyyy-mm-dd"
			})
		</script>
</body>

</html>