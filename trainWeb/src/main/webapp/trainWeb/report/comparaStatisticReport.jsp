<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="../css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
<link rel="stylesheet" href="../css/eui.css" />
</head>
<body>
	<form>
		<div id="comparaReport">
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid">
					<div class="col-md-3">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_1808"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="projectName" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" v-on:click="addExam"
									class="col-md-12 filter_cell" />
							</div>
					</div>
					<div class="col-md-4" style="margin-top: 5px; float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  v-on:click="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button'  v-on:click="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="exportData"><spring:message code="z_0026"/></button>
							<button  type='button' class="btn btn-primary " v-on:click="openChart">
								<spring:message code='x_0533'/>
							</button>
							<button class="btn btn-primary"  type='button'  v-on:click="print"><spring:message code="auto_841"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
	</form>
	<div id="chartdlg" hidden>
		<div id="chartExam">
			<canvas id="chart-area" style="margin: auto"></canvas>
		</div>
	</div>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<div id="comparamGrid">
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
	<script type="text/javascript">
		var printColModel = [{
			name : 'id',
			hidden : true,
		},{
			name : 'name',
			sortable:false,
			classes: "tomit",
		},{
			name : 'type',
			sortable:false,
		},{
			name : 'average',
			sortable:false,
		},{
			name : 'passRate',
			sortable:false,
		}];
		$(function() {
			var app=new Vue({
				el:"#comparaReport",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						type:0,
						projectName:"",
						papers:[],
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name', 'type','average','passRate']),
							"idcolumn" : "id"
						},
						postDataInit : {
							"querycolumn" : JSON.stringify([ 'id', 'name', 'type','average','passRate']),
							"idcolumn" : "id"
						},
						colNames : [ 'id',''+getLanguage('4000_42')+'', ''+getLanguage('0000_root')+'',''+getLanguage('auto_2382')+'',''+getLanguage('auto_2383')+''],
						colNamesInit : [ 'id',''+getLanguage('4000_42')+'', ''+getLanguage('0000_root')+'',''+getLanguage('auto_2382')+'',''+getLanguage('auto_2383')+''],
						colModel : [ {
							name : 'id',
							hidden : true,
							width : 100
						},{
							name : 'name',
							width : 100,
							sortable:false,
							classes: "tomit",
						},{
							name : 'type',
							width : 100,
							sortable:false,
						},{
							name : 'average',
							width: 100,
							sortable:false,
							width : 100,
						},{
							name : 'passRate',
							width: 100,
							sortable:false,
							width : 100,
						}],
						colModelInit : [ {
							name : 'id',
							hidden : true,
							width : 100
						},{
							name : 'name',
							width : 100,
							sortable:false,
						},{
							name : 'type',
							width : 100,
							sortable:false,
						},{
							name : 'average',
							sortable:false,
						},{
							name : 'passRate',
							width: 100,
							sortable:false,
						}],
						barConfig:{
							type:"bar",
							options:{
								scales : {
									yAxes : [ {//纵坐标从0开始
										ticks:{
											min:0,
										},
									} ],
								},
							},
							data:{
								labels: [getLanguage('x_0534'), getLanguage('x_0535')],
								datasets: [
									{
										label: getLanguage('x_0536'),
										backgroundColor : "rgba(202,0,75,1)",
										data: [5, 3 , 4]
									},
									{
										label: getLanguage('auto_1913'),
										backgroundColor : "rgba(0,53,202,1)",
										data: [5, 3 , 5]
									},
									{
										label: getLanguage('auto_2046'),
										backgroundColor : "rgba(22,202,0,1)",
										data: [5, 6 , 4]
									}
								]
							}
						}
					}
				},
				methods:{
					selectUser:function(e){
						var _this=this;
	        			window.top.OpenselecteEmployee(function(data){
	        				/* 打开人员选择窗口 */ 
							_this.user=data;
	        				var names="";
	        				for(var i=0;i<data.length;i++){
	        					names+=";"+data[i]["name"];
	        				}
	        				_this.userName=names;
	        				
						});/* 打开人员选择窗口 */ 
					},
					query:function(e){
						var _this=this;
						if(!(this.projects && this.projects.length > 0)){
							OpenMsgDlg(""+getLanguage("auto_2384")+"");
							return;
						}
						$("#comparamGrid").html("");
						$("#comparamGrid").append('<table id="grid-table"></table>');
						$("#comparamGrid").append('<div id="grid-pager"></div>');
						PostRequest('/mainFrame/trainWeb/queryComparamData',function(data){
							_this.postData=data["postData"];
							_this.colNames=data["colNames"];
							_this.colModel=data["colModel"];
							printColModel = $.extend(true, [], data["colModel"]);
							_this.gridLoad();
							
						},{"postData":JSON.stringify(this.postDataInit),"colNames":JSON.stringify(this.colNamesInit),"colModel":JSON.stringify(this.colModelInit),"papers":JSON.stringify(this.projects)});
						//this.reload();
					},
					clear:function(e){
						this.projectName="";
						this.name="";
						this.userName="";
						this.user=[];
						this.projects =[];
						
					},
					exportData:function(e){
						var _this=this;
						
						if(IsNull(_this.projectName)){
							OpenMsgDlg(""+getLanguage("auto_2385")+"");
							return;
						}
						
						window.top.OpenExportDlg(function(param){
							 var filter = {
							   "papers":JSON.stringify(_this.projects),
							   "colNames":JSON.stringify(_this.colNames)
							};

							filter["sord"] = _this.order;
							filter["sidx"] = _this.sortname;
							//filter["type"] = param["type"];
							
							var url = "";
							if (param["type"] != "all") { 
								filter["end"] =  param["end"] ;
							    filter["start"] =  param["start"] ;
							    filter["rows"] =  parseInt(_this.rows); //* (parseInt(param["end"]) - parseInt(param["start"]) + 1);   
							} 
							turnpage('/mainFrame/trainWeb/exportComparaForm', filter);
						});
					},
					print: function() {
					    var _this = this;
					    if(IsNull(_this.projectName)){
							OpenMsgDlg(""+getLanguage("auto_2385")+"");
							return;
						}
						window.top.OpenExportDlg(function(param){
							 var filter = {
							   "papers":JSON.stringify(_this.projects),
							   "colNames":JSON.stringify(_this.colNames)
							};

							filter["sord"] = _this.order;
							filter["sidx"] = _this.sortname;
							//filter["type"] = param["type"];
							
							var url = "";
							if (param["type"] != "all") { 
								filter["end"] =  param["end"] ;
							    filter["start"] =  param["start"] ;
							    filter["rows"] =  parseInt(_this.rows) ;//* (parseInt(param["end"]) - parseInt(param["start"]) + 1);   
							} 
					    	// 表格的配置项也需要传递过去
						  	var gridConfig = {
					  			colNames: app.colNames,
					  			colModel: printColModel,
					  			postData: app.postData
						  	}
						  	var time =  new Date().getTime();
						  	// 因为数据量过大，所以使用localstorage传值
						  	window.top.openPrintPage({
						  		"url": '/mainFrame/trainWeb/queryComparaReportList',
						  		"filter": filter,
						  		"gridConfig": gridConfig
						  	}, time)
						  	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
						})
					},
					reload:function(){
						var param = {
								"papers":JSON.stringify(this.projects),
								"name" : this.name,
							};
							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', param);
							$("#grid-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					},
					addExam:function(e){
						var _this=this;
						openSelecteExamAnalyze(function(data){
							//多选
							_this.projects=data;
							_this.projectName="";
							for(var i=0;i<data.length;i++){
								
								_this.projectName+=data[i]["name"]+";";
							}
							
						},{authcode:"_Train_ComparaStatistic_REPORT_MGR",multiful:true});
						
					},
					gridLoad:function(){
						//从后台获取初始化参数
						var _this=this;
						$("#grid-table").cacheGrid({
							url : '/mainFrame/trainWeb/queryComparaReportList',
							datatype : 'local',
							mtype : 'post',
							height : 250,
							width : getContentWidth() - 30,
							postData : app.postData,
							colNames : app.colNames,
							colModel : app.colModel,
							toolbar : [ false, "top" ],
							viewrecords : true,
							rowNum : 30,
							rowList : [ 30, 50, 100 ],
							pager : $("#grid-pager"),
							multiselect : false,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							},
							gridComplete: function () {
				               
								 _this.rows = this.p.rowNum;
								 _this.sortname = this.p.sortname;
								 _this.order = this.p.sortorder;
				            }
						}, "report_compara_statistic_cache");
						$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
							edit : false,
							add : false,
							search : false,
							del : false,
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						});
					
						setJqgridWidthAutoAttr("grid-table", "grid-pager");
						resizeGirdHeight("grid-table");
						this.reload();
					},//GridLoad
					dlgInit:function(){
						$("#chartdlg").dialog({
							closeText: "" + getLanguage("0000_close") + "",
							autoOpen: false,
							modal: true,
							width:1000,
							height:600,
							appendTo: "form",
							resizable: true,
							title: getLanguage('x_0537'),
							buttons: [
								{
									text: "<spring:message code='0000_cancle'/>",
									"class": "btn btn-default btn-minier",
									click: function () {
										$(this).dialog("close");
									}
								}],
							close: function () {
							}
						});
					},
					openChart:function(target){
						var _this=this;
						var id  = $("#grid-table").jqGrid('getGridParam', 'selrow');
						if(!id){
							OpenMsgDlg(getLanguage('x_0538'));
							return;
						}
						var rowData =$("#grid-table").jqGrid('getRowData', id);
						PostRequest('/mainFrame/trainWeb/queryComparamChart', function(ret) {
														
							this.barConfig={
								type:"bar",
								options:{
									scales : {
										yAxes : [ {//纵坐标从0开始
											ticks:{
												min:0,
											},
										} ],
									},
								},
								data:{
									labels: ret.names,
									datasets: [
										{
											label: getLanguage('x_0536'),
											backgroundColor : "rgba(202,0,75,1)",
											data: ret.count
										},
										{
											label: getLanguage('auto_1913'),
											backgroundColor : "rgba(0,53,202,1)",
											data:  ret.avg
										},
										{
											label: getLanguage('auto_2046'),
											backgroundColor : "rgba(22,202,0,1)",
											data: ret.pass
										}
									]
								}
							}

							window.myChart.config=this.barConfig;
							window.myChart.update();
							$("#chartdlg").dialog("open");
								
						},{papers:JSON.stringify([{id:id}])});
					

					}
				},
				mounted:function(){
					var _this=this;
					PostRequest('/mainFrame/trainWeb/queryComparamData',function(data){

						_this.gridLoad();
						
					},{"postData":JSON.stringify(this.postDataInit),"colNames":JSON.stringify(this.colNames),"colModel":JSON.stringify(this.colModel),"papers":JSON.stringify(this.projects)});
					//初始化柱状图
					this.dlgInit();
					var ctx = document.getElementById('chart-area').getContext('2d');
					window.myChart = new Chart(ctx, this.barConfig);
				}
			});
			
			
		});
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
