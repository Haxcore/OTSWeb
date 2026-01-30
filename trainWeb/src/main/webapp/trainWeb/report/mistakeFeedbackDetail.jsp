<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
	<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
		<!DOCTYPE html>
		<html style="display: flex; flex-direction: column;">
		<head>
			<meta charset="utf-8">
			<title>Insert title here</title>
		</head>
		<link rel="stylesheet" href="../css/global.css" />
		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
		<body style="flex:1;">
			<form></form>
			<div id="mistakeAnazyDlg" style="display: none">
				<canvas id="nsk_canvas" style="overflow:scroll;"></canvas>
			</div>
			
			<!-- <h3 style="text-align:center"><spring:message code='x_0553'/></h3> -->
			<div id="mistake-filter">
				<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
					<div class="row-fluid">
						<div id="filter" class="row-fluid container-fluid  form-horizontal">
							<filter-form-gronp :config="configData" :fromtype="fromtype" @search="reload" @report="queryMistakeReport"></filter-form-gronp>
						</div>
					</div>
				</div>
				<div id="answerDlg" style="min-width: 600px;">
					<template id="question-content">
						<div :readonly="readonly" style="width: 100%; margin: auto" id="question">
							<div>
								<div style="padding: 0px">
										<component 
											:is=source.questiontype
											:no=no :data=source
											:canlookanswer=canlookanswer :canlookscore=canlookscore></component> <!-- v-bind:is 切换不同组件 -->
								</div>
							</div>
						</div>
					</template>
				</div>
			</div>
			<div>
				<table id="questionMistake-table"></table>
				<div id="questionMistake-pager"></div>
			</div>
		</body>
		<script type="text/javascript" language="javascript">
			// 前10错误率知识点
			InitQuestionExam();
			var barChartData = {
				labels: ["Top1", 'Top2', 'Top3', 'Top4', 'Top5', 'Top6', 'Top7',
					'Top8', 'Top9', 'Top10'],
				datasets: [{
					label: '' + getLanguage('auto_2757') + '',
					backgroundColor: window.chartColors.blue,
					data: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
				}]
			};
			var valueList = new Array();
			var g_readonly=true;
			var app={};
			$(function(){
 
				app=new Vue({
				el:"#mistake-filter",
				data:function(){
					return {
						
						name:"",
						code:"",
						self:GetRequest().self,
						user:{	
							userid:"",
							username:""
						},
						source:{
							questiontype:"judgequestionexam"
						},
						no:1,
						canlookanswer: '1',
						canlookscore: '1',
						groupInfo: false,
						autoGroup: false,
						readonly: true,
						showAnswerSheet: true,
						initDone:false,
						fromtype:"fromMisTake",
						configData: [
						{
							type: "text", // 标题
							label: getLanguage("auto_964")+":",
							key: "questionDesc",
							placeholder: ""
						},
						// {
						// 	type: "text", // 题目名称
						// 	label: ""+getLanguage("auto_2195")+":",
						// 	key: "name",
						// 	placeholder: ""
						// },
						{
							type: "text", // 编码
							label: getLanguage("auto_638")+":",
							key: "code",
							placeholder: ""
						},
						// {
						// 	type: "select", // 标签
						// 	label: ""+getLanguage("auto_2777")+"",
						// 	key: "tag",
						// 	placeholder: "",
						// 	defaultValue: "-1",
						// 	options: [
						// 		{"label": "<spring:message code='4000_08' />", value: "-1"}
						// 	]
						// },
					],
					filterData: {}
					}
				},
				created: function () {
						var _this = this;
						var newTags = Object.assign({}, _this.configData[3]);
						var postParm = {
							src: "/mainFrame/CommonResource/queryDataDictionnaryItemsByNodeID",
							data: { 'brandNodeID': "TrainTagID",id:GetRequest().id },
							callback: function (data) {
								
								var tagsList = [{ "label": "" + getLanguage("4000_08") + "", value: "-1" }];
								var modelList = data["oList"];
								if (modelList && modelList.length != 0) {
									for (var i = 0; i < modelList.length; i++) {
										for (var i = 0; i < modelList.length; i++) {
											tagsList.push({
												"label": modelList[i].name,
												"value": modelList[i].id
											})
										}
									}
								}
								newTags.options = tagsList;
								_this.$set(_this.configData, 3, newTags);
							},

						};
						//PostRequestPlugin(postParm);

				},
				methods:{
					// selectUser:function(e){
					// 	var _this=this;
	        		// 	OpenselecteEmployee(function(data){
	        		// 		debugger;
	        		// 		/* 打开人员选择窗口 */ 
					// 		app.user.userid=data.id;
					// 		app.user.username=data.name;
	        				
					// 	//}, null, true,null,null,null,"Study_History_REPORT_MGR");
	        		// 	}, null, false,[],[],[],"_Study_MistakeFeedback_REPORT_MGR");
					// },
					queryMistakeFeedBack:function (data){
							
							//成绩数据请求
							PostRequest('/mainFrame/trainWeb/selQuestionFeedbackChartData', function(ret) {
								
								window.myBar.data.datasets[0].data = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0];
								valueList = [];

								if(ret.data.length>0){
									 
									ret.data.forEach(function(ele,index, self) {
										window.myBar.data.datasets[0].data[index] = ele;
										valueList[index] = ret.lables[index];
									});
								}
								window.myBar.data.datasets[0].data=window.myBar.data.datasets[0].data.slice(0,10)
								valueList = valueList.slice(0,10)
								 
 								window.myBar.update();
							}, data);
					},
					reload:function(data){
						let param={token:sGet("token"),self:GetRequest().self,...data};
						//this.queryMistakeFeedBack(param);
						$("#questionMistake-table").jqGrid("clearGridData");
						$("#questionMistake-table").jqGrid('appendPostData', param);
						$("#questionMistake-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					},
					openDetail:function(id){
						//成绩数据请求
						PostRequest('/mainFrame/trainWeb/getQuestionAnswerPreview', function (ret) {
							// var questionDetail=new Vue({
							// 	el:"#question-content",
							// 	data:function(){
							// 		return {
							// 			source:{...ret},
							// 			canlookanswer: true,
							// 			canlookscore: false,
							// 			groupInfo: false,
							// 			autoGroup: false,
							// 			readonly: true,
							// 			showAnswerSheet: true,
							// 			initDone:false
							// 		}
							// 	}
							// });
							app.source=ret;
							$("#answerDlg").dialog("open");
						}, {id:id,token:sGet("token")});
					},
					queryMistakeReport:function(data){
						debugger;
 						let param={token:sGet("token"),self:GetRequest().self,otype:GetRequest().type,ownerid:GetRequest().id,...data};
						this.queryMistakeFeedBack(param);
					    $("#mistakeAnazyDlg").dialog("open");
						
					}, 
					init: function(){

						$("#questionMistake-table").jqGrid({
							url: "/mainFrame/trainWeb/selQuestionFeedbackData",
							datatype: 'json',/* local不加载数据 xml/json加载数据 */
							mtype: 'post',
							postData: {
								"querycolumn": JSON.stringify(['id', 'code', "name",
									"type", "difficult", 'score', 'tag', 'qttype','user']),
								"idcolumn": "id",
								self: GetRequest().self,
								id:GetRequest().id,
								otype:GetRequest().type
							},
							height: getContentHeight()-80,
							colNames: ['ID', "" + getLanguage("auto_638") + "", "" + getLanguage("auto_2195") + "", "" + getLanguage("0000_root") + "", "" + getLanguage("auto_1852") + "", '' + getLanguage('auto_992') + '', '' + getLanguage('1000_TrainTag') + '', "" + getLanguage("auto_1667") + "",  getLanguage("auto_2461"),"" + getLanguage("4000_07") + ""],
							colModel: [
								{
									name: 'id',
									hidden: true,
									width: 0
								},
								{
									name: 'code',
								},
								{
									name: 'name',
									editable: true,
									formatter: trim,
									classes: "tomit"
								},
								{
									name: 'type',
									sortable:false,
								},
								{
									name: 'difficult',
									sortable:false,
									formatter: 'select',
									editoptions: { value: "Easy:" + getLanguage("4000_easy") + ";General:" + getLanguage("4000_general") + ";Difficult:" + getLanguage("4000_difficult") + "" }
								}, {
									name: 'score',
									hidden: true
								}, {
									name: 'tag',
									sortable: false,
									classes: "tomit",
									hidden:true,
								}, {
									name: 'qttype', width: 80,
									classes: "tomit",
									sortable: false,
									hidden:true,
								},{
									name: 'user',
									sortable:false,
								},
								{
									name: 'operation',
									sortable: false,
									title: false,
									width: 200,
									formatter: function (cellvalue, options,rowObject) {

										var editFunc = "onclick=openDetail(this)";
										return "<div class='btn-group'>"
											+ "<button   type='button' class='btn btn-primary btn-sm'  " + editFunc+ " rowid= '" + options.rowId + "' >" + getLanguage('auto_655') + " </button>"
											"</div>";
									}
								}],
							pager: $("#questionMistake-pager"),
							viewrecords: true,
							rowNum: 20,
							rowList: [20,50,100],
							// sortname: "code",
							// sortorder: 'desc',
							multiselect: false,
							loadComplete: function () {
								var table = this;
								setTimeout(function () {
									updatePagerIcons(table);
								}, 0);
							}
						});
						$("#questionMistake-table").jqGrid('navGrid', "#questionMistake-pager", {
							edit: false,
							del: false,
							add: false,
							search: false,
							delicon: 'ace-icon fa fa-trash-o red',
							refresh: true,
							refreshicon: 'ace-icon fa fa-refresh green'
						});
						setJqgridWidthAutoAttr("questionMistake-table", "questionMistake-pager");
						//resizeGirdHeight("questionMistake-table");

						$("#answerDlg").dialog({
 							closeText : ""+getLanguage("0000_close")+"",
 							autoOpen : false,
 							height :'600',
 							width : 'auto',
 							modal : true,
 							appendTo : "body",
 							resizable : true,
 							title:""+getLanguage("auto_2019")+"",
 							buttons : [
								{
									text : "<spring:message code='0000_close'/>",
									class : "btn btn-primary btn-minier",
									click : function() {
										$("#answerDlg").dialog("close");
									}
								}
							],
						 });
						 


						var ctx = document.getElementById('nsk_canvas').getContext('2d');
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
									text: getLanguage('x_0554')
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
										ticks:{
											beginAtZero: true,
										},
										beginAtZero: true,
									}],
								},
								hover: {
									animationDuration: 0
								},
								animation: {
									duration: 1,
									onComplete: function () {
										var chartInstance = this.chart
										//ctx.fillStyle = '#'+207880;
										this.data.datasets
											.forEach(function (dataset, i) {
												var meta = chartInstance.controller.getDatasetMeta(i);
												meta.data.forEach(function (arc,index) {
														
														var data = valueList[index];
														var ct = Math.round(arc._model.width * 0.35);
														if (ct < 12) {
															ct = 12;
														}
														var ctx = chartInstance.ctx;
														ctx.font = Chart.helpers.fontString(
																Chart.defaults.global.defaultFontSize,
																Chart.defaults.global.defaultFontStyle,
																Chart.defaults.global.defaultFontFamily);
														ctx.textAlign = 'left';
														ctx.textBaseline = 'bottom';
														ctx.font = ct + 'px Arial';
														ctx.fillStyle = '#'+106134*index;
														if (data != null) {
															ctx.fillText(data,60,data >= 0 ? arc._model.y : arc._model.y + 10);//添加文字到图标元素元数据的坐标
														}
													});
											});

 											var ctop=25;
											var style=$("[aria-describedby= 'mistakeAnazyDlg']").attr("style");
											var topindex=style.indexOf("top");
											if(topindex != -1){
											
												var stylePre=style.substr(0,topindex+"top:".length);
												var styleAft=style.substr(topindex+"top:".length);
												var pxIndex=styleAft.indexOf("px");

												var newStyle=stylePre+ctop+styleAft.substr(pxIndex);
												$("[aria-describedby= 'mistakeAnazyDlg']").attr("style",newStyle);
											}

  									}
								},
							}
						});
					}
				}
			}); 
 			$("#mistakeAnazyDlg")
					.dialog(
						{
							closeText: "" + getLanguage("0000_close") + "",
							autoOpen: false,
							width: getContentWidth() - 200,
							maxHeight: $(document.body).height() - 50,
							modal: true,
							appendTo: "form",
							resizable: true,
							draggable: true,
							title: getLanguage("mistakeFeedback"),
							buttons: [
								{
									text: "<spring:message code='0000_ok'/>",
									"class": "btn btn-primary btn-minier",
									click: function () {

										$("#mistakeAnazyDlg").dialog("close");
									}
								},
							],
							close: function () {
							}
						});
					//错题列表
					//app.queryMistakeFeedBack({token:sGet("token"),self:GetRequest().self});
					app.init();
			});
			function openDetail(e){
				app.openDetail($(e).attr("rowid"));
			}
		</script>
	</html>