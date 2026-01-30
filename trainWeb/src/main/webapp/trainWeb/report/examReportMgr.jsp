<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
	.filter-search{
		width: 34px !important;
		height: 100%;
		background-color: #00a2ca;
		background-image: url(data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAwCAYAAABXAvmHAAADTklEQVRoQ+1Z7VEVQRDsiUCJQI1AjECMQIlAyQAjECNQIxAygAiECNQI1AjECNpqa6/qbt3Z3dl3FEfpVL0fD+5mp+ezZ5/hjovdcfvx7wIg+RDAcwAHAO4D0Hd9rgF8SZG9BHBhZtP31QMejgDJlwCOAewHrPkO4BTABzMTwNWkGwBJefpN8vioAQJyYmZnowry97oAkJThJ2sdCuAcwNEa0agCIKncfgfg1YrGT6pUF4dmpqgMSwvAxw7jL1LRyqApv5VuKugXAO5VrNM7z3aJhAuApFJGqVOSXwDe69M6nKSiJ10PHF3nZnY4GoIigFSwnxylX+XZSOhTKgqwOlhJ3prZUI15AGS80iAXdY/jltc9b5JU+1VN5aLUezSi9y8AKeTK/Vzk+YORQ+aKSGoelCJxZmbhZlEC8LkwpJTz+5G0qeU0SRXv48Ize1EHLQAkevCtoHg4R0tAKjWm2aAIdUsOwMvRsGdaFjhREG9S6+2WHIAmpAjaXMJKe0532vS1me31vD89kwMQe3yaKVg1fSbdXhqZWRe98QD8TNR4jkHjXpFZVSr1pnbaTS/yCLBgpUa9IrO6kNz5vByABkrOXW4EQJrOinguofM2VwMAQh2vB8DQhGzlm0crdi3iEgMNt7aW8fo/yVLLvjKzEgdzVeYR0J4rKpFLeELWQFQ60GszE2vtlhIXUgvLubv+9iTKUzwrSHpsN9RCpb8EwFtkTs3sqNs1zoMVthtOHw+A9mCxxdIGFQ7xHAdJL0X1WKh9Tnq9hUa8vLQT6L2hSFQ8L53DfKu2E3uLhw5UhBSN5oROBStntLrLUKOoAVAqycDS4jFFUEDUDvXcD3GYNGH1jtJFRkfocRhE61pFVyMysAZi17reqWU3qWvyqNIp3xPWNnyurzsSTQCT1rSAaGOrXVT1gNJFWI8zukB0A0jjX3VRu9+pAbhKF7uXjY4UikQIwCwaAqLinIrUi4qMVg3p9m2xpKwFYghAyc2pXaro/7TZHtqxBojVAPQkvwO8NjSb6XTrAFJtDYPYBIAgiAVn2gyAAIgFa90UgF4Q87VzcwA6QGw7ArNZ4xX2dmsgb7Pp+lGTX2RSv0/ox5UFhd9kCkVmyn8AEW/dxLO/AbMQakCbOwe6AAAAAElFTkSuQmCC);
		background-repeat: no-repeat;
		background-size: 22px;
		background-position: center;
		margin-left: -1px;
		height: 34px;
	}
	.name-input{
		display: flex;
	}
	.name-input .input-group {
		flex: 1;
	}
	a{
		cursor:pointer;
	}
</style>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
	<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
			
		<div class="row-fluid form-group" style="display: flex;">		
			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right"><spring:message code='x_0540'/>:
					</label>
					<div class="col-md-7 name-input">
						<input readonly type="text" id="filter_exams_name" class="col-md-12 filter_cell" />
						<input hidden type="text" id="filter_exams_ids" class="col-md-12 filter_cell" />
						<div class="input-group-btn filter-search" id="filter_name_search"></div>
					</div>
				</div>
			</div>
		
			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code="2001_12" />:
					</label>
					<div class="col-md-7">
						<input type="text" id="filter_startTime" placeholder="yyyy-MM-dd"
							class="col-md-12 filter_cell needtime" />
					</div>
				</div>
			</div>
		
			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code="2001_13" />:
					</label>
					<div class="col-md-7">
						<input type="text" id="filter_endTime" placeholder="yyyy-MM-dd"
							class="col-md-12 filter_cell needtime" />
					</div>
				</div>
			</div>

			
			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code='auto_1559'/>:
					</label>
					<div class="col-md-7">
						<select class="col-md-12 filter_cell"  style="width: 100%" id="sex">
							<option value="-1"><spring:message code="auto_1263"/></option>
							<option value="0"><spring:message code='1000_man'/></option>
							<option value="1"><spring:message code='1000_woman'/></option>
						</select>
					</div>
				</div>
			</div>
		</div>
		<div class="row-fluid form-group" style="display: flex;">
		
			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code='x_0541'/>:
					</label>
					<div class="col-md-7">
						<input type="text" id="age" placeholder="<spring:message code='x_0542'/>" class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>

			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code='auto_642'/>:
					</label>
					<div class="col-md-7">
						<input type="text" id="creep"  class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>

			<div style="width:23%">
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code='3000_38'/>(<spring:message code='x_0543'/>):
					</label>
					<div class="col-md-7">
						<input type="text" id="cree"  class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>
			<div style="flex: 1;">
				<button  type='button' class="btn btn-primary " id="query">
					<spring:message code="0000_query" />
				</button>
				<button  type='button' class="btn btn-default " id="clear">
					<spring:message code="0000_clear" />
				</button>

				<button  type='button' class="btn btn-primary "  id="examReportMgr_advancedquery">
					<spring:message code="0000_AdvancedQuery" />
				</button>

				<button  type='button' class="btn btn-primary "  id="examReportMgr_chart">
					<spring:message code='x_0533'/>
				</button>

				<button  type='button' class="btn btn-primary " id="export">
					<spring:message code="z_0026"/>
				</button>
				<button  type='button' class="btn btn-primary " id="print">
					<spring:message code="auto_841"/>
				</button>
			</div>	
		</div>
	</div>
		 	
	<table id="dataTable">
	
	</table>
	<div id="dataTable_nav">
	</div>
	
	</form>

	<div id="lackdlg" hidden>
		<table id="lackTable">
		</table>
		<div id="lackTable_nav">
		</div>
	</div>

	<div id="chartdlg" hidden>
		<div id="chartExam">
			<canvas id="chart-area" style="margin: auto"></canvas>
		</div>
	</div>

	<script type="text/javascript">
	
	function getfilterdata(){
		let startTime = $("#filter_startTime").val()
		let endTime = $("#filter_endTime").val()
		if($("#age").val()){
			if(!/^(\d+-?)+$/.test($("#age").val())){
				OpenMsgDlg(getLanguage('x_0544'));
				return false;
			}
		}else if(startTime && endTime && startTime > endTime){
			OpenMsgDlg(""+getLanguage("auto_2037")+"");
			return false;
		}
		return {
			"startTime" : $("#filter_startTime").val(),
			"endTime" : $("#filter_endTime").val(),
			"exams": $("#filter_exams_ids").val(),
			"authcode":"4000_49",
			"filters": $("#dataTable").jqGrid("getGridParam","postData").filters ? $("#dataTable").jqGrid("getGridParam","postData").filters : "",
			rows:$("#dataTable").getGridParam().rowNum,
			page:$("#dataTable").getGridParam().page,
			sidx:$("#dataTable").getGridParam().sortname,
			sord:$("#dataTable").getGridParam().sortorder,
			param:JSON.stringify({
				sex:$("#sex").val(),
				age:$("#age").val(),
				creep:$("#creep").val(),
				cree:$("#cree").val()
			})
		 };
	}
	
	function reload()
	{
		var param= getfilterdata();
		if(!param){
			return false;
		}
		$("#dataTable").jqGrid('clearGridData');
		$("#dataTable").jqGrid('appendPostData', param);
		$("#dataTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
    var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    
	$(function(){
		var langStr = getLangCode();
		// 表格的一些配置参数
		var postUrl = "/mainFrame/trainWeb/ExaminationPageFolder/queryExamReport?authcode=4000_49";
		var postData = {
			"querycolumn" : JSON.stringify([ 'id','code', "name",'memberNumber', "number",
			"passnumber" ,'avg',  'passaigo','avgscore','startTime','endTime',"avgUseTime","avgQuesTime"]),
			"idcolumn" : "id",
		};
		var colNames = [ 'ID', getLanguage('auto_638'), ""+getLanguage("auto_1808")+"", ''+getLanguage('auto_2197')+'', ""+getLanguage("auto_2396")+"",""+getLanguage("auto_2397")+"", ''+getLanguage('auto_2390')+'%',""+getLanguage("auto_2046")+"%",""+getLanguage("auto_1913")+"" ,''+getLanguage('2001_12')+'',''+getLanguage('2001_13')+'', getLanguage('x_0545') + "(" + getLanguage('auto_2074') + ")", getLanguage('x_0546') + "(" + getLanguage('auto_2074') + ")"];
		var colModel = [ 
			{name : 'id',hidden : true,width : 0}, 
			{name : 'code', classes: "tomit", width: 60,searchoptions:{sopt:['eq', 'cn' ]}}, 
			{name : 'name', classes: "tomit", width: 200,searchoptions:{sopt:['eq', 'cn' ]},
				formatter : function(cellvalue,options, rowObject) {
						
					return '<a onclick="openExamReportDeatil(this)" rowid="'+rowObject[0]+'">'+cellvalue+'</a>';
                },
                sortable: false
			}, 
			{name : 'memberNumber',search:false, sortable: false}, 
			{name : 'number',search:false, sortable: false},
			{name : 'passnumber',search:false, sortable: false},
			{name : 'avg',search:false,
				formatter : function(cellvalue,options, rowObject) {
						
						return '<a onclick="openLackDetail(this)" rowid="'+rowObject[0]+'">'+cellvalue+'</a>';
                },
                sortable: false
			},
			{name : 'passaigo',search:false, sortable: false},
			{name : 'avgscore',search:false, sortable: false},
			{name : 'startTime',searchoptions:{
				sopt:['le','lt','gt','ge'],
				dataInit: function (element) {
					$(element).datepicker({
						language: langStr === "en" ? "en-US" : 'zh-CN',
						autoclose: true,
						todayHighlight: true,
						format: "yyyy-mm-dd"
					})
					$(element).attr("autocomplete","off");
                },
			}, sortable: false},
			{name : 'endTime',searchoptions:{
				sopt:['le','lt','gt','ge'],
				dataInit: function (element) {
					$(element).datepicker({
						language: langStr === "en" ? "en-US" : 'zh-CN',
						autoclose: true,
						todayHighlight: true,
						format: "yyyy-mm-dd"
					})
					$(element).attr("autocomplete","off");
                },
			}, sortable: false},
			{name : 'avgUseTime',search:false, sortable: false},
			{name : 'avgQuesTime',search:false, sortable: false},
		]
		var printColModel = $.extend(true, [], colModel);
		
		$('.needtime').datepicker({
			language : langStr === "en" ? "en-US" :  'zh-CN',
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd"
		})
		$("#clear").click(function(){
			
			$(".filter_cell").val("");
			$("#fbox_dataTable_reset").trigger("click");
			$("#sex").val("-1")
		});
		
		$("#examReportMgr_advancedquery").click(function(){$("#search_dataTable").trigger("click")});

		$("#query").click(reload);
		$("#export").click(function(){
			//根据表格筛选导出
			
			window.top.OpenExportDlg(function(param){

				  var filter = getfilterdata();
				  
				if(!filter){
						return false;
				}
                  filter["sord"] = g_sortorder;
                  filter["sidx"] = g_sortname;
                  //filter["type"] = param["type"];
                 


                  var url = "";
                  if (param["type"] != "all") { 

                     filter["start"] =  param["start"] ;
                     filter["rows"] =  parseInt(g_rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
                     filter["end"] =  param["end"] ;
                      
                  } 

 
                  turnpage('/mainFrame/trainWeb/exportExamSituationForm', filter);
			});
			//window.open('/mainFrame/trainWeb/exportExamSituationForm');
			
		});
		// 打印功能
		
		$("#print").click(function(){
			window.top.OpenExportDlg(function(param){
				var filter = getfilterdata();
				if(!filter){
					return false;
				}
	            filter["sord"] = g_sortorder;
	            filter["sidx"] = g_sortname;
	            filter["authcode"]="4000_49";
	            if (param["type"] != "all") { 
	               filter["start"] =  param["start"] ;
	               filter["rows"] =  parseInt(g_rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
	               filter["end"] =  param["end"] ;   
	            } 
	            var gridConfig = {
		  			colNames: colNames,
		  			colModel: printColModel,
		  			postData: postData
			  	}
	            var time =  new Date().getTime();
			  	// 因为数据量过大，所以使用localstorage传值
			  	window.top.openPrintPage({
			  		"url": postUrl,
			  		"filter": filter,
			  		"gridConfig": gridConfig
			  	}, time)
		  	 	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
			})
		})
		
		$("#filter_name_search").click(function(){
			let IDs=[]
			if($("#filter_exams_ids").val()){
				IDs = JSON.parse($("#filter_exams_ids").val()) 
			}
			
			window.top.openSelecteExam (function(data){
				//多选对象
				var ids=[];
				var names="";
				if(data){
					data.forEach((e)=>{
						names+=e.name+";";
						ids.push(e.id);
					})
				}	
				$("#filter_exams_ids").val(JSON.stringify(ids));
				$("#filter_exams_name").val(names);
		  	},{multiselect:true,IDs});
		})
		 
		$("#dataTable").cacheGrid(
					{
						url : postUrl,
						datatype : 'json',
						mtype : 'post',
						height : 500,
						width : getClientWidth() - 200,
						postData : postData,
						colNames : colNames,
						colModel : colModel,
						viewrecords : true,
						rowNum : 10,
						rowList : [10, 30, 50, 100 ],			
						sortname:"name",
						sortorder:'asc',
						pager : $("#dataTable_nav"),
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}   , 
						gridComplete: function (pgButton) {
		                    g_rows = this.p.rowNum;
		                    g_sortname = this.p.sortname;
		                    g_sortorder = this.p.sortorder;
		                }
					}, "report_exam_cache");

		$("#dataTable").jqGrid(
				'navGrid',
				"#dataTable_nav",
				{ //navbar options
					edit :false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : false,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : true,
					editfunc : function() { 
					},
					addfunc : function() { 
				
					},
					del : false,
					delfunc : function() { 
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				},{},{},{},{
					multipleSearch:true,
					multipleGroup:false,
					showQuery: false,
					modal:true , 
					searchOnEnter:true,
					left:getClientWidth()/2-200,
					top:200});
		
		setJqgridWidthAutoAttr("dataTable", "dataTable_nav");
		resizeGirdHeight("dataTable");
		reload();

		lackdlgInit();

	})
	function openLackDetail(e){

		var param=getfilterdata();
		if(!getfilterdata){
			return false;
		}
		$('#lackTable').jqGrid("clearGridData");
		$("#lackTable").jqGrid('appendPostData', {id:$(e).attr("rowid"),...param});
		$("#lackTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
		$("#lackdlg").dialog("open");
	}

	function openExamReportDeatil(target) {

		openExamReportDeatilDlg(function () {
			
		},{id:$(target).attr("rowid")})
	}
	function lackdlgInit(){

		$("#lackTable").cacheGrid({
						url : "/mainFrame/trainWeb/getLackEmoloyee",
						datatype : 'once',
						mtype : 'post',
						loadonce:true,
						postData : {
							"querycolumn" : JSON.stringify([ 'id','name', "sex",'depart', "quarts","postionType"]),
							"idcolumn" : "id",
						},
						colNames : [ 'id', getLanguage('4000_42'), getLanguage('auto_1559'), getLanguage('2001_10'), getLanguage('3000_38'), getLanguage('auto_642')],
						colModel : [
									{name : 'id',hidden : true,width : 0}, 
									{name : 'name',sortable:false}, 
									{name : 'sex',sortable:false,
										formatter : function(cellvalue,options, rowObject) {
						
											if(cellvalue.toLowerCase()=="man"){
												return getLanguage('1000_man');
											}else{
												return getLanguage('1000_woman');
											}
											return getLanguage('1000_man');
										}
									}, 
									{name : 'depart',sortable:false}, 
									{name : 'quarts',sortable:false},
									{name : 'postionType',sortable:false}
								],		
						sortname:"name",
						sortorder:'asc',
						viewrecords : true,
						rowNum:30,
						rowList:[30,50,100],
						pager : $("#lackTable_nav"), 
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}   , 
						gridComplete: function (pgButton) {

		                }
					});
		$("#lackTable").jqGrid('navGrid', "#lackTable_nav" ,
        	{
        		edit: false, 
        		add: false, 
        		search:false, 
        		del: false,
        		refresh: true,
        		refreshicon : 'ace-icon fa fa-refresh green'  });

		$("#lackdlg").dialog({
				closeText: "" + getLanguage("0000_close") + "",
				autoOpen: false,
				modal: true,
				width:820,
				height:400,
				appendTo: "form",
				resizable: true,
				title: getLanguage('x_0547'),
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
	}
	function reloadjqgrid() {
		 
		$("#grid-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	// 增加iframeResizeLoad事件， resize的时候调用
	function iframeResizeLoad() {
		$("#dataTable").setGridWidth(getContentWidth() - 30);
		setJqgridWidthAutoAttr("dataTable", "dataTable_nav");
		resizeGirdHeight("dataTable");
		$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%")
		
	}
	
</script>

<script type="text/javascript">
	$(function() {
		var app=new Vue({
			el:"#chartExam",
			data:function(){
				return {
					config:{
						type:"bar",
						data:{
							labels: [],
							datasets: [

							]
					   }},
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
							labels: [getLanguage('x_0548'), getLanguage('x_0549'), getLanguage('x_0550')],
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
				openChart:function(){
					if(!getfilterdata()){
						return false;
					}
					var _this=this;
					PostRequest('/mainFrame/trainWeb/getExamReportChart', function(ret) {
						
							_this.barConfig={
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
									labels:ret.labels,
									datasets: [
										{
											label: getLanguage('x_0536'),
											backgroundColor : "rgba(202,0,75,1)",
											data: ret.number
										},
										{
											label: getLanguage('auto_1913'),
											backgroundColor : "rgba(0,53,202,1)",
											data: ret.avg
										},
										{
											label: getLanguage('auto_2046'),
											backgroundColor : "rgba(22,202,0,1)",
											data: ret.pass
										}
									]
								}
							}

							window.myChart.config=_this.barConfig;
							window.myChart.update();
							$("#chartdlg").dialog("open");
							
					},getfilterdata());
					
				},
				initExamDlg:function(){
					$("#chartdlg").dialog({
							closeText: "" + getLanguage("0000_close") + "",
							autoOpen: false,
							modal: true,
							width:1000,
							height:600,
							appendTo: "form",
							resizable: true,
							title: getLanguage('x_0551'),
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
				}
			},
			mounted:function(){
				//初始化柱状图
				var ctx = document.getElementById('chart-area').getContext('2d');
				window.myChart = new Chart(ctx, this.barConfig);
			}
		});
		$("#examReportMgr_chart").click(function(){
			app.openChart();
		})
		app.initExamDlg();
		
	});

</script>

</body>
</html>
