<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	html .form-group {
    	margin-bottom: 20px;
	}
	html .form-group .error{
	    position: absolute;
    	left: 0px;
    	top: 100%;
	}
	.error{
		position: absolute;
		top: 60px;
	}
</style>
</head>
<body>
	<form>
	<%@ include file="../commonResource/jsp/head.jsp"%>
		<div id="search-bar">
			<score-search type="type_02"  @onsearch="onsearch" @onupdate="onupdate"></score-search>
		</div>
		<div id="canvas-holder" style="width: 60%; margin: auto">
			<canvas id="chart-area" style="margin: auto"></canvas>
		</div>
	</form>
	<script type="text/javascript">
		var authType="2001_OTSmgr_15";
		function thisDate(){
			const now = new Date();
			const year = now.getFullYear();
			const month = now.getMonth() + 1; // 月份从0开始，需要加1
			const day = now.getDate();
			return year+'-'+month.toString().padStart(2, '0')+'-'+day.toString().padStart(2, '0')
		}
		function formattedMonday() {
			const today = new Date();
			const dayOfTheWeek = today.getDay();
			const dayDifference = dayOfTheWeek === 0 ? 6 : dayOfTheWeek - 1;
			const monday = new Date(today);
			monday.setDate(today.getDate() - dayDifference);
			
			const year = monday.getFullYear();
			const month = (monday.getMonth() + 1).toString().padStart(2, '0');
			const day = monday.getDate().toString().padStart(2, '0');
			
			return year+'-'+month+'-'+day
		}
		function reload(needupdate=false) {
			let starttime = ''
			let endtime = thisDate()
			let filter_timeFrame = $('#filter_timeFrame').val()
			if(filter_timeFrame=='custom'){
				starttime = $("#filter_start").val()	
				endtime = $("#filter_end").val()
			}else if(filter_timeFrame == 'thisWeek'){
				starttime = formattedMonday()
			}else if(filter_timeFrame == 'thisMonth'){
				const now = new Date();
				const year = now.getFullYear();
				const month = now.getMonth() + 1
				starttime = year+"-"+month.toString().padStart(2, '0')+"-01"
			}else if(filter_timeFrame == 'thisYear'){
				const now = new Date();
				const year = now.getFullYear();
				starttime = year+"-01-01"
			}else{
				endtime = ''
			}
			var param = {
				// "employee" : $("#filter_employee").val(),
				// "dep" : $("#filter_dep").val(),
				// "visitor" : $("#filter_visitor").val(),
				// "company" : $("#filter_company").val(),
				"employeeids": $("#filter_employee_ids").val(),
				"depids": $("#filter_dep_ids").val(),
				"visitorids": $("#filter_visitor_ids").val(),
				"companyids": $("#filter_company_ids").val(),
				"km" : $("#filter_km").val(),
				"otsnodeid" : $("#filter_otsNodeid").val(),
				"starttime" : starttime,
				"endtime" : endtime,
				"project" : $("#filter_project").val(),//"LOG_"+$("#filter_project").val()+".SCC"
				"authType":authType,
			};
			param.needupdate=needupdate;
			PostRequest('/mainFrame/OtsWeb/queryOTSDistributeScore', function(
					ret) {
				config.data.datasets.forEach(function(dataset) {
					dataset.data = ret["data"];
				});
				window.myPie.update();
				//
				//	 window.myPie.destory();
				///////	var ctx = document.getElementById('chart-area').getContext('2d');
				//window.myPie = new Chart(ctx, config);
			}, param);
		}
		var config = null;
		var g_labels= ['0~79', '80~89', '90~94', '95~100' ];//动态配置的数组
		var g_data=[ 100, 0, 0, 0];
		$(function() {
			var randomScalingFactor = function() {
				return 20;
			};
			config = {
				type : 'pie',
				data : {
					datasets : [ {
						data : g_data,
						backgroundColor : [ "rgb(54, 162, 235)",
								"rgb(75, 192, 192)", "rgb(201, 203, 207)",
								"rgb(255, 159, 64)"],
						label : 'Dataset 1'
					} ],
					labels : g_labels
				},
				options : {
					responsive : true,
					devicePixelRatio:4,

				}
			};
			window.onload = function() {
				var ctx = document.getElementById('chart-area')
						.getContext('2d');
				window.myPie = new Chart(ctx, config);
			};
			/*document.getElementById('randomizeData').addEventListener('click', function() {
				config.data.datasets.forEach(function(dataset) {
					dataset.data = dataset.data.map(function() {
						return randomScalingFactor();
					});
				});
				window.myPie.update();
			});
			var colorNames = Object.keys(window.chartColors);
			document.getElementById('addDataset').addEventListener('click', function() {
				var newDataset = {
					backgroundColor: [],
					data: [],
					label: 'New dataset ' + config.data.datasets.length,
				};
				for (var index = 0; index < config.data.labels.length; ++index) {
					newDataset.data.push(randomScalingFactor());
					var colorName = colorNames[index % colorNames.length];
					var newColor = window.chartColors[colorName];
					newDataset.backgroundColor.push(newColor);
				}
				config.data.datasets.push(newDataset);
				window.myPie.update();
			});
			document.getElementById('removeDataset').addEventListener('click', function() {
				config.data.datasets.splice(0, 1);
				window.myPie.update();
			});*/
			


			sraech_BarVue = new Vue({
				el: "#search-bar",
				data() {
					return {}
				},
				methods: {
					onsearch(){
						reload();
					},
					onupdate(){
						reload(true);
					}

				}
			});

			$("#editRemoteDlg")
					.dialog(
							{
								closeText : "关闭",
								autoOpen : false,
								width : 800,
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
												var param = {};
												param["code"] = $(
														"#editRemoteDlg_code")
														.val();
												param["name"] = $(
														"#editRemoteDlg_name")
														.val();
												param["ip"] = $(
														"#editRemoteDlg_url")
														.val();
												param["remark"] = $(
														"#editRemoteDlg_remark")
														.val();
												if ($("#editRemoteDlg").dialog(
														"option", "title") == g_edit) {
													param["id"] = $(
															"#grid-table")
															.jqGrid(
																	'getGridParam',
																	'selarrrow')[0];
												}
												PostRequest(
														"/mainFrame/OtsWeb/addOrEditNode",
														function(data) {
															reloadjqgrid();
															$("#editRemoteDlg")
																	.dialog(
																			"close");
														}, param);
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
			$("#filter").show();
			reload();
		});
	</script>
</body>
</html>