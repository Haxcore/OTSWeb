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
</style>

</head>

<body>
<form>
<template id="BarChartDom">
	<div>
		<div class="barHeader">
			<div class="legend" style="background: #00b164;"></div>
			<span style="color:#00b164 ;"><spring:message code='x_0584'/></span>
			<div class="legend" style="background: #6196ff;margin-left: 30px;"></div>
			<span style="color:#6196ff ;"><spring:message code='x_0585'/></span>
		</div>

		<el-row :gutter="20">
			<el-col :span="12">
				<div class="chart_container" >
					<canvas id="canvas1"></canvas>
				</div>
			</el-col>
			<el-col :span="12">
				<div class="chart_container">
					<canvas id="canvas2"></canvas>
				</div>
			</el-col>
		</el-row>
		<el-row :gutter="20" style="margin-top: 25px;margin-bottom: 35px;">
			<el-col :span="12">
				<div class="chart_container">
					<canvas id="canvas3"></canvas>
				</div>
			</el-col>
			<el-col :span="12">
				<div class="chart_container">
					<canvas id="canvas4"></canvas>
				</div>
			</el-col>
		</el-row>
		
	</div>
</template>
</form>

<script type="text/javascript">

	Vue.component('renderbarchart'/*名字不能有大寫*/, {
		template : $('#BarChartDom').html(),
		props : [],
		data() {
			return {
				resParam:{},

				list:[
					{
						id:'canvas1',
						titleText: getLanguage('auto_1681'),
						collect:'coursewareCollect',
						view:'coursewareView'
					},{
						id:'canvas2',
						titleText: getLanguage('z_0028'),
						collect:'videoCollect',
						view:'videoView'
					},{
						id:'canvas3',
						titleText: getLanguage('auto_2431'),
						collect:'resourceCollect',
						view:'resourceView'
					},{
						id:'canvas4',
						titleText: getLanguage('auto_2432'),
						collect:'bookCollect',
						view:'bookView'
					},
				],
				commonOptions : {
					maintainAspectRatio: false,
					pointDot : true,//显示坐标数据点
					responsive : true,//响应式
					title : {
						display : true,
						text : '',
						fontSize: 17,
					},
					legend: {
						display: false // 不显示图例
					},
					tooltips : {
						enabled: false, // 禁用 tooltip
					},
					scales : {
						yAxes : [ {
							display : true,
							beginAtZero : true,
							id : 'y-axis-1',
							categoryPercentage: 0.65,
							barPercentage: 1,
							offset: true,
							gridLines: {
								offsetGridLines: true
							}
						} ],
						xAxes : [ {
							display : true,
							beginAtZero : true,
							ticks: {
								autoSkip: true,
							}
						}],
					},
					hover : {
						animationDuration : 0
					},
					animation: {
						onComplete: function() {
							const chartInstance = this;
							const ctx = chartInstance.ctx;

							ctx.font = Chart.helpers.fontString(Chart.defaults.global.defaultFontSize, 'normal', Chart.defaults.global.defaultFontFamily);
							ctx.textAlign = 'left';
							ctx.textBaseline = 'middle';

							chartInstance.data.datasets.forEach(function(dataset, datasetIndex) {

								const meta = chartInstance.getDatasetMeta(datasetIndex);
								meta.data.forEach(function(bar, index) {
									const data = dataset.data[index];
									const xPos = bar._model.x + 5; // 调整 x 坐标位置
									const yPos = bar.tooltipPosition().y; // 获取 y 坐标位置

									ctx.font = '14px Arial';
									ctx.fillStyle = dataset.backgroundColor;
									ctx.fillText(dataset.title[index] + '  '+data, xPos, yPos);
								});
							});
						}
					}
					
				},
			}
		},
		mounted() {
			this.fetchData()
		},
		methods: {
			fetchData(){
				let _this = this
				ShowLoading();
				PostRequest("/mainFrame/trainWeb/queryresourceanayze", function (res) {
					HidenLoading();
					if(res.result !== 'Failed'){
						_this.resParam = res
						_this.renderChart()
					}
				});
			},
			renderChart(){

				let option = this.commonOptions

				this.list.map((el,index)=>{
					let chart = document.getElementById(el.id).getContext('2d');
					option.title.text = el.titleText

					let collectMax = this.resParam[el.collect].map(el=>{return el.number})[0]
					let viewMax = this.resParam[el.view].map(el=>{return el.number})[0]
					let MAX = Math.max(collectMax,viewMax)
					let gap = Math.ceil(MAX/9) 

					option.scales.xAxes[0].ticks.max = gap*10
					option.scales.xAxes[0].ticks.stepSize = gap

					new Chart(chart,{
						type: 'horizontalBar',
						data: {
							labels : [ "Top1", 'Top2', 'Top3', 'Top4', 'Top5'],
							datasets : [ {
								backgroundColor :'#00b164',
								data : this.resParam[el.collect].map(el=>{return el.number}),
								title:this.resParam[el.collect].map(el=>{
									return el.title.length > 10 ? el.title.slice(0,10)+'...' : el.title
								}),
							},{
								backgroundColor :'#6196ff',
								data : this.resParam[el.view].map(el=>{return el.number}),
								title : this.resParam[el.view].map(el=>{
									return el.title.length > 10 ? el.title.slice(0,10)+'...' : el.title
								})
							}]
						},
						options: option
					});
				})
				
			},
			
		},

	});


</script>
</body>
</html>
