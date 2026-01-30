<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
canvas {
	-moz-user-select: none;
	-webkit-user-select: none;
	-ms-user-select: none;
}
	.form-group.filter-input-wrap{
	    margin-bottom: 20px;
	}
	.filter-input-wrap .error{
		position: absolute;
	    left: 0;
	    width: 100%;
	    top: 100%;
	}
	.error{
		position: absolute;
		top: 60px;
	}
	.sm-col{
	margin-bottom: 6px
	}
	
</style>
</head>
<body>
	<form>
		<div id="search-bar">
			<score-search type="type_04"  @onsearch="onsearch" @onupdate="onupdate"></score-search>
		</div>
	</form>
	<div style="width: 80%;">
		<canvas id="canvas"></canvas>
	</div>
	<%@ include file="../commonResource/jsp/head.jsp"%>
	<script type="text/javascript">

		var authType="2001_OTSmgr_17";
		//事件函数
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
		function reload(needupdate=false){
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
			//过滤参数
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
				"token":sGet("token"),
				"authType":authType,
			};
			param.needupdate=needupdate;
			
			//清空数据源
			barChartData.datasets.forEach(function(dataset) {
				dataset.data.splice(0, dataset.data.length);
			});
			valueList.splice(0, valueList.length);

			//成绩数据请求
			$.ajax({
						url : "/mainFrame/OtsWeb/queryMistakeConclusion",
						type : "post",
						data : param,
						dataType : "json",
						success : function(data) {
							data["errorQuestionList"]
									.forEach(function(ele,
											index, self) {
										console.log(data);
										myBar.data.datasets[0].data[index] = ele.ErrorNumber;
										valueList[index] = ele.Name;
									});
									myBar.data.datasets[0].data = myBar.data.datasets[0].data.slice(0,10)
									valueList = valueList.slice(0,10)
							myBar.update();
						},
						cache : false,
						async : true,
						error : function(e) {
						}
					});
				
		
		}
						
		$(function() {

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

			reload();

		});
	</script>
	<script>
		var barChartData = {
			labels : [ "Top1", 'Top2', 'Top3', 'Top4', 'Top5', 'Top6', 'Top7',
					'Top8', 'Top9', 'Top10' ],
			datasets : [ {
				label : ''+getLanguage('2001_42')+'',
				backgroundColor : window.chartColors.red,
				data : [ 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 ]
			} ]
		};
		var valueList = new Array();
		window.onload = function() {
			var ctx = document.getElementById('canvas').getContext('2d');
			window.myBar = new Chart(
					ctx,
					{
						type : 'horizontalBar',
						data : barChartData,
						options : {
							pointDot : true,//显示坐标数据点
							responsive : true,//响应式
							title : {
								display : true,
								text : ''+getLanguage('auto_2758')+' Top10'
							},
							tooltips : {
								mode : 'index',
								intersect : true
							},
							scales : {
								yAxes : [ {
									display : true,
									beginAtZero : true,
									id : 'y-axis-1',
								} ],
								xAxes : [ {
									display : true,
									ticks:{
											beginAtZero: true,
									},
									beginAtZero : true,
								} ],
							},
							hover : {
								animationDuration : 0
							},
							animation : {
								duration : 1,
								onComplete : function() {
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
											.forEach(function(dataset, i) {
												var meta = chartInstance.controller
														.getDatasetMeta(i);
												meta.data
														.forEach(function(arc,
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
																				data >= 0 ? arc._model.y: arc._model.y + 10);//添加文字到图标元素元数据的坐标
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
			autoclose : true,
			todayHighlight : true,
			format: "yyyy-mm-dd"
		})
	</script>
</body>
</html>
