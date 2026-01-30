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
		<div id="search-bar">
			<score-search type="type_03"  @onsearch="onsearch" @onupdate="onupdate"></score-search>
		</div>
	</form>
	<div style="width: 80%;">
		<canvas id="canvas"></canvas>
	</div>
	<%@ include file="../commonResource/jsp/head.jsp"%>
	<script type="text/javascript">//事件函数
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
			var authType="2001_OTSmgr_16";
			 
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
					"sidx":"start",
					"sord":"asc",
					"token":sGet("token"),
					"authType":authType,
				};
				param.needupdate=needupdate;

				console.log(param);
				//成绩数据请求
				PostRequestPlugin({
				src:"/mainFrame/OtsWeb/queryComparison",
				data:param,
				needshowloading: false,
				callback: function (data) {
					var arrScore;
					console.log(data["scoreList"]);
					console.log(data["labels"]);
					//myLine.data.labels.splice(0,myLine.data.labels.length);
					myLine.data.labels=data["labels"];
					myLine.data.datasets[0].data=[];
					myLine.data.datasets[1].data=[];
					myLine.data.datasets[2].data=[];
					data["scoreList"].forEach(function(ele,index,self){
						console.log(ele.max);
						console.log(ele.min);
						console.log(ele.average);
						//数据源赋值
						myLine.data.datasets[0].data[index]=ele.average;
						myLine.data.datasets[1].data[index]=ele.max;
						myLine.data.datasets[2].data[index]=ele.min;
						myLine.data.labels[index]=ele.time;
					});
					//myLine.data.labels=ms;
					
					myLine.update();
				}
				})    
		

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
	var MONTHS = ['', '', ''];
	var config = {
		type: 'line',
		data: {
			labels: MONTHS,
			datasets: [{
				label: ''+getLanguage('auto_1913')+'',
				backgroundColor: window.chartColors.red,
				borderColor: window.chartColors.red,
				data: [
				],
				fill: false,
			}, {
				label: ''+getLanguage('auto_2754')+'',
				fill: false,
				backgroundColor: window.chartColors.blue,
				borderColor: window.chartColors.blue,
				data: [
				],
			},{
				label: ''+getLanguage('auto_2755')+'',
				fill: false,
				backgroundColor: window.chartColors.yellow,
				borderColor: window.chartColors.yellow,
				data: [
				],
			}
			]
		},
		options: {
			responsive: true,
			bezierCurve:false,//是否为曲线，无效未解决
			title: {
				display: true,
				text: ''+getLanguage('auto_2756')+''
			},
			tooltips: {
				mode: 'index',
				intersect: false,
			},
			hover: {
				mode: 'nearest',
				intersect: true
			},
			scales: {
				xAxes: [{
					display: true,
					scaleLabel: {
						display: true,
						labelString: ''+getLanguage('auto_1409')+''
					}
				}],
				yAxes: [{
					display: true,
					scaleLabel: {
						display: true,
						labelString: ''+getLanguage('auto_1743')+''
					}
				}]
			}
		}
	};
	var myLine;
	var ctx;
	window.onload = function() {
		ctx = document.getElementById('canvas').getContext('2d');
		myLine = new Chart(ctx, config);
	};
	function LongToDateTime(longDate){
		var date=new Date(longDate);
		var dateType="";
		dateType=date.getFullYear()+"-"+date.getMonth()+"-"+date.getDay();
		return dateType;
	};
	function DateToLong(eDate){
		var longValue=eDate.getTime();
		return longValue;
	};
	
	</script>
</body>
</html>
