<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../css/eui.css" />
<link rel="stylesheet" href="../css/train_mini.css" />
<style type="text/css">
	#plan-grid-table .row-detail-num{
		display: flex;
		font-weight: bold;
		color: #0077be;
	}
	 
	.filter-search-select{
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
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>

		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px;">
				<div class="row-fluid  form-group">

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="z_0324"/>:</label>
							
							<div class="col-md-8 name-input">
								<input readonly type="text" id="filter_item_select" class="col-md-12 filter_cell" />
								<input hidden type="text" id="filter_item_select_ids" class="col-md-12 filter_cell" />
								<div class="input-group-btn filter-search-select" id="filter_item_select_search"></div>
							</div>

							 
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="z_0120"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_item" class="col-md-12 filter_cell" />   
							</div>
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="auto_2353" />: 
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_code"
									class="col-md-12  filter_cell" />
							</div>
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2354"/>:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" 
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
				
				</div>
				<div class="row-fluid  form-group">

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="z_0104"/>: </label>
							<div class="col-md-8">
								<select id="filter_trainCategory" style="margin-bottom:5px;width: 100%;"> 
		
									<option value="-1"><spring:message code="4000_08" /></option>
									<option value="0"><spring:message code="z_0106"/></option>
									<option value="1"><spring:message code="z_0107"/></option>
									<option value="2"><spring:message code="z_0108"/></option>
								</select>
							</div>
						</div>
					</div>


					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2413"/>:
							</label>
							<div class="col-md-8">
								<select id="filter_state" style="margin-bottom:5px;width: 100%;">
		
									<option value="-1"><spring:message code="4000_08" /></option>
									<option value="apply"><spring:message code="auto_1724"/></option>
									<option value="appless"><spring:message code="auto_1722"/></option>
		
								</select>
							</div>	
						</div>
					</div>
					
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2421"/>:
							</label>
							<div class="col-md-8">
								<select id="filter_overdue_state" style="margin-bottom:5px;width: 100%;">
									<option value="-1"><spring:message code="4000_08" /></option>
									<option value="0"><spring:message code="auto_677"/></option>
									<option value="1"><spring:message code="auto_676"/></option>
		
								</select>
							</div>	
						</div>
					</div>	

					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="z_0121" />:
							</label>
							<div class="col-md-8">
 

								<input type="text" id="filter_implementers" readonly="readonly" class="col-md-12  filter_cell" />
								<input type="hidden" id="filter_implementersids" class="filter_cell" />
							</div>
						</div>
					</div>
				
				</div>
				
				<div class="row-fluid  form-group">
			
					<div class="col-md-3" style="float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button' id="query">
								<spring:message code="0000_query" />
							</button>
							<button class="btn btn-default " type='button' id="clear">
								<spring:message code="0000_clear" />
							</button>

							<button  type='button' class="btn btn-primary " id="trainImpPlanReportMgr_advancedquery">
								<spring:message code="0000_AdvancedQuery" />
							</button>

							<button class="btn btn-primary" type='button' id="export">
								<spring:message code="z_0026" />
							</button>
							<button class="btn btn-primary" type='button' id="print">
								<spring:message code="auto_841" />
							</button>
						</div>
					</div>
				</div>

			</div>
		
	</form>
	<div>
		<table id="plan-grid-table"></table>
		<div id="plan-grid-pager"></div>
	</div>

	<script type="text/javascript">
		var g_sortname = "";
		var g_sortorder = "";
		var g_rows = 10;
	 
		var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
		 var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");


		 $("#filter_item_select_search").click(function () {

				let subIDs=[]
				if($("#filter_item_select_ids").val()){
					subIDs = JSON.parse($("#filter_item_select_ids").val()) 
				}

				OpenselecteTrainImpPaln(function (data) {

					//多选对象
					var ids = [];
					var names = "";
					if (data) {
						data.forEach((e) => {
							names += e.item + ";";
							ids.push(e.id);
						})
					}

					$("#filter_item_select").val(names);
					$("#filter_item_select_ids").val(JSON.stringify(ids));

				},{"multiselect":true,subIDs});

			});



		 
		$("#filter_implementers").click(function(){
			OpenselecteEmployee(function(data) {
									

				if(data.length > 0)
				{ 
					
					var names="";
					var ids="";
					for(var i=0;i<data.length;i++){
						if(names !=""){
							names+=";"+data[i]["name"];
						}else{
							names+= data[i]["name"];
						}
						
						if(ids !=""){
							ids+=";"+data[i]["id"];
						}else{
							ids+=data[i]["id"];
						}
					}
					
					$("#filter_implementers").val(names);
					$("#filter_implementersids").val(ids);
				}
				
		
			});

		});

		function reload() {
			var param =  getImpFilterdata();
			$('#plan-grid-table').jqGrid("clearGridData");
			$("#plan-grid-table").jqGrid('appendPostData', param);
			$("#plan-grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function getImpFilterdata()
		{
			return  {
				"ids":$("#filter_item_select_ids").val(),
				"code" : $("#filter_code").val(),
				"planName" : $("#filter_name").val(),
				"trainCategory" : $("#filter_trainCategory").val(),
				"item" : $("#filter_item").val(),
				"state" : $("#filter_state").val(),
				"overDueState":$("#filter_overdue_state").val(),
				"iempids" : $("#filter_implementersids").val(),
				"auth":"_IMP_PLAN_REPORT_MGR",
				"filters": $("#plan-grid-table").jqGrid("getGridParam","postData").filters ? $("#plan-grid-table").jqGrid("getGridParam","postData").filters : "",

			};
		}
			
		$(function() {

			// 表格的一些配置项
			var postUrl = "/mainFrame/trainWeb/plan/queryActiveImpPlanReportList";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id','item','itemid',
					'trainClassNum','courseNum','planActiveTableNum','overDueState','planItems','closedItems',
			        'currentStuNum',		
					'mgrstate','mgr-state','implementers','trainees','traineesdep' ,'planCode','plan','planid','trainCategory','trainPlanActiveId','cctype', 'ccname', 'ccid','isclose',
						 'stuno','state', 'option','createTime' ]),
				"idcolumn" : "id"
			};

			var colNames = [
					'id',
					getLanguage('z_0120'),
					'itemid',
					getLanguage('z_0195'),
					getLanguage('z_0196'),
					getLanguage('z_0198'),
					getLanguage('auto_2421'),
					getLanguage('z_0226'),
					getLanguage('z_0227'),
					getLanguage('auto_2389'),
					getLanguage('auto_654'),
					'state',
					getLanguage('z_0121'),
					getLanguage('z_0122'),
					getLanguage('z_0284'),
					getLanguage('auto_2353'),
					getLanguage('auto_2354'),
					'planid',
					getLanguage('z_0104'),
					getLanguage('auto_2416'),
					getLanguage('auto_2417'),
					getLanguage('auto_2418') + '/' + getLanguage('auto_2419'),
					'ccid',
					getLanguage('auto_2083'),
					getLanguage('auto_2420'),
					'state',
					getLanguage('4000_07'),
					getLanguage('4000_05')
				];
			

			//导出表的表格信息
			var postTrainClassData = {
				"querycolumn":
					JSON.stringify(['id', 'planCode', 'plan', 'trainPlanActiveId', 'ccname', 'isclose', 'stuno', 'state', 'option']), "idcolumn": "id"
			};
			 
			var postItemActiveTableData = {
				"querycolumn":
					JSON.stringify(['id', 'item', 'activeid', "statecode", "state", "name", "departmentname", "inittime"]), "idcolumn": "id"
			};

			var postTargetData = {
				"querycolumn":
					JSON.stringify(['id', 'tableid', 'cctype', 'ccname', 'isclose', 'stuno', 'state', 'option']), "idcolumn": "id"
			};

			var exportImpPlanTableParames = JSON.stringify({
				item: JSON.stringify(postData),//拆解计划项目
				trainClass: JSON.stringify(postTrainClassData),//班级表
				course: JSON.stringify(postTrainClassData),//课程表
				itemActive: JSON.stringify(postItemActiveTableData),//培训计划实施申请单-拆解计划项目
				itemTarget: JSON.stringify(postTargetData),//实施班级/课程-培训计划实施申请单-拆解计划项目
			});//导出、打印时可供选择的表数组

			$("#trainImpPlanReportMgr_advancedquery").click(function(){$("#search_plan-grid-table").trigger("click")});


			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				$("#filter_trainCategory").val("-1");
				$("#filter_state").val("-1");
				$("#filter_overdue_state").val("-1")
				// $("#filter_closestate").val("-1");
				$("#fbox_plan-grid-table_reset").trigger("click");
			});
			$("#export").click(function () {
				OpenexportlevelDlg(function(param){
				var params = { ...getImpFilterdata() };//过滤条件
					params["exportTableParames"] = exportImpPlanTableParames;
					params["tableLayer"] = param["level"];
					params["sord"] = g_sortorder;
					params["sidx"] = g_sortname;
 
					//分页
					if (param["type"] == "range") {
						params["trainPlanStart"] = param["start"];
						params["trainPlanEnd"] = param["end"];
						params["rows"] = parseInt(g_rows);
					}else if (param["type"] == "select") {

							var $jqgried = $("#plan-grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								OpenMsgDlg(getLanguage("z_0229")); 
								return;
							}							

							params["ids"] = JSON.stringify(selectid);
					}

					params["exportfiletype"] = param["exportfiletype"];//1: word,2:excel



					turnpage('/mainFrame/trainWeb/plan/exportTrainImpPlanReportList', params);

				},  {"level": [{ "value": "1", "name": getLanguage("z_0216") },
						{ "value": "2", "name": getLanguage("z_0217") },
						{ "value": "3", "name": getLanguage("z_0218")},
						],
					"needShowExportType":['1','2','3']
				 	
				});
		});

	
			$("#print").click(function () {

				//pdf显示的打印
					OpenexportlevelDlg(function (param) {

					var params = { ...getImpFilterdata() };//过滤条件
					params["exportTableParames"] = exportImpPlanTableParames;
					params["tableLayer"] = param["level"];
					params["sord"] = g_sortorder;
					params["sidx"] = g_sortname;

					//分页
					if (param["type"] == "range") {
						params["trainPlanStart"] = param["start"];
						params["trainPlanEnd"] = param["end"];
						params["rows"] = parseInt(g_rows);
					}else if (param["type"] == "select") {

							var $jqgried = $("#plan-grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								OpenMsgDlg(getLanguage("z_0229")); 
								return;
							}							

							params["ids"] = JSON.stringify(selectid);
					}
					
					PostRequest("/mainFrame/trainWeb/plan/exportTrainImpPlanReportListPDF", function (ret) {
						if (ret["result"] == "success") {
							if (ret.param && ret.param.pdfFile)
								window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=2&showPrint=true&file=" + ret.param.pdfFile, "_blank");
						}
					}, params);

				}, {
					"level": [{ "value": "1", "name": getLanguage("z_0216") },
					{ "value": "2", "name": getLanguage("z_0217") },
					{ "value": "3", "name": getLanguage("z_0218") }
					],
				});
			})


			$("#plan-grid-table")
					.cacheGrid(
							{
								url : postUrl,
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : postData,
								colNames :colNames,
								colModel : [
								{
									name : 'id',
									hidden : true,
									width : 100
								},{
									name : 'item',  
									width : 100,
									classes: "tomit",
									searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'item' + rowId + "\'"
									}
								},{
									name : 'itemid',  
									hidden : true,
								},
								{
									name: 'trainClassNum',
									width: 80,sortable:false,search:false,
									formatter: function (cellvalue, options, rowObject) {


										if(cellvalue == null){
											return "";
										}

										if (cellvalue == '0' || cellvalue == 0) {
											return cellvalue;
										}
										var Fun = "onclick=openSelecteClassInTrainPlan(null,this)";
										return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " + rowObject[0] + " class='row-detail-num' style='display:flex;'>"
											+ cellvalue + "</a>";
									},
									cellattr: function (rowId, tv, rawObject, cm, rdata) {
										//合并单元格
										return 'id=\'trainClassNum' + rowId + "\'"
									},
								},
								{
									name: 'courseNum',
									width: 80,sortable:false,search:false,
									formatter: function (cellvalue, options, rowObject) {

										if(cellvalue == null){
											return "";
										}

										if (cellvalue == '0' || cellvalue == 0) {
											return cellvalue;
										}
										var Fun = "onclick=openSelecteCourseInTrainPlan(null,this)";
										return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " + rowObject[0] + " class='row-detail-num' style='display:flex;'>"
											+ cellvalue + "</a>";
									},
									cellattr: function (rowId, tv, rawObject, cm, rdata) {
										//合并单元格
										return 'id=\'courseNum' + rowId + "\'"
									},
								},
								{
									name: 'planActiveTableNum',
									width: 140,sortable:false,search:false,
									formatter: function (cellvalue, options, rowObject) {

										if(cellvalue == null){
											return "";
										}

										if (cellvalue == '0' || cellvalue == 0) {
											return cellvalue;
										}
										var Fun = "onclick=openSelectTrainPlanActiveTable(null,this)";
										return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " + rowObject[0] + " class='row-detail-num' style='display:flex;'>"
											+ cellvalue + "</a>";
									},
									cellattr: function (rowId, tv, rawObject, cm, rdata) {
										//合并单元格
										return 'id=\'planActiveTableNum' + rowId + "\'"
									},
								},
								{
									name: 'overDueState',
									width: 80,
									sortable:false,
									search:false,
									formatter: 'select',
									editoptions: { value: "0:" + getLanguage("auto_677") + ";1:" + getLanguage("auto_676") + "" },
									cellattr: function (rowId, tv, rawObject, cm, rdata) {
										//合并单元格
										return 'id=\'overDueState' + rowId + "\'"
									}
								},
								{ name: 'planItems', width: 120,sortable:false,search:false, },
								{ name: 'closedItems', width: 120, sortable:false,search:false,},
								{
									name: 'currentStuNum', 
									width: 80, 
									sortable: false,
									search:false,
									hidden:true,
								},
								{
									name : 'mgrstate',
									formatter: "select", 
									editoptions: { value: g_state },
									width : 100,
									sortable:false,
									search:false,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'mgrstate' + rowId + "\'"
									}
								},{
									name : 'mgr-state',
									width : 100,
									hidden : true,
								},{
									name : 'implementers',
									sortable:false,
									search:false,
									width : 100,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'implementers' + rowId + "\'"
									}
								},{
									name : 'trainees',
									sortable:false,
									search:false,
									width : 100,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'trainees' + rowId + "\'"
									}
								},{
									name : 'traineesdep',
									sortable:false,
									search:false,
									width : 100,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'traineesdep' + rowId + "\'"
									}
								},{
									name : 'planCode',
									width : 100,
									searchoptions:{sopt:['eq', 'cn' ]},
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'planCode' + rowId + "\'"
									}
								},{
									name: 'plan',
									width : 100,
									searchoptions:{sopt:['eq', 'cn' ]},
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'plan' + rowId + "\'"
									}
								},{
									name : 'planid',
									hidden : true,
									width : 100,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'planid' + rowId + "\'"
									}
								},{
									name : 'trainCategory',
									formatter: "select", 
									editoptions: { value: g_trainCategory },
									stype:"select",
									searchoptions:{sopt:['eq','ne'],value:g_trainCategory},
									sortable:false,
									width : 100,
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'trainCategory' + rowId + "\'"
									}
								},{
									name : 'trainPlanActiveId',	hidden : true,
									width : 150,
									formatter : function(cellvalue,
												options, rowObject) {
											if(IsNull(cellvalue) || cellvalue == "---"){
												return "---";
											}    	
											var Fun = "onclick=openTable(this)";
											return "<span  class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
													+ cellvalue + "</span>";
									},
									classes: "tomit",
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'trainPlanActiveId' + rowId + "\'"
									}
								
								},{
									name : 'cctype',hidden : true,
									width : 100,sortable:false,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""},
									
								}, {
									name : 'ccname',hidden : true,
									width : 100,sortable:false,
								}, {
									name : 'ccid',
									width : 100,
									hidden : true
								},	{
									name : 'isclose',sortable:false,hidden : true,
									width : 100,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
									
								}, {
									name : 'stuno',hidden : true,
									width : 50,sortable:false,
								}, {
									name : 'state',
									width : 50,hidden:true
								}, {
									name : 'option',sortable:false,hidden : true,
									width : 250,
									// formatter : function(cellvalue,
									// 		options, rowObject) {
									// 	var publishOrStop = "onclick=publishOrStop(this)";
									// 	var taskProcessFunc="onclick=taskProcessFunc(this)";
										
									// 	var display=rowObject[7] != '0' ? !IsNull(rowObject[12]) ? 'block': 'none': 'none';
									// 	return		'<div class="btn-group" >' 
									// 	 + "<button  class='btn btn-primary btn-sm' type='button'  style='display: "+display+";' " + publishOrStop + "   rowid= '" + rowObject[14] + "'  cctype='" + rowObject[12] + "' >"+     ((rowObject[17] == "0" || rowObject[17] ==getLanguage("4000_10"))  ?""+getLanguage("z_0054")+"":""+getLanguage("auto_2100")+"")   +"</button>"										
									// 	 + "<button   type='button' class='btn btn-primary btn-sm'  style='display: "+display+";'  " + taskProcessFunc + " rowid= '" + rowObject[14] + "' cctype='" + rowObject[12] + "' > "+getLanguage("auto_2200")+"</button>"
									// 	+"</div>";
									// }
								},{
									name: 'createTime',
									width : 200,
									classes: "tomit",
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'createTime' + rowId + "\'"
									}
								},], 
								shrinkToFit: false,
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#plan-grid-pager"),
								multiselect : true,
								sortname:"createTime",
								sortorder:'desc',
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								},
								gridComplete: function () {
									 g_rows = this.p.rowNum;
					                 g_sortname = this.p.sortname;
									 g_sortorder = this.p.sortorder;
									 
					                //合并单元格
									// Merger("plan-grid-table", 'planid',['planCode','plan','trainCategory']);
									// Merger("plan-grid-table", 'itemid',['item','mgrstate','implementers','trainees']);
									// Merger("plan-grid-table", 'trainPlanActiveId',['trainPlanActiveId']);

									//设置操作
									$jqgrid=$("#plan-grid-table");
									var ids = $jqgrid.jqGrid('getDataIDs');   
									$.each(ids, function (index, value) {
										var rowdata = $jqgrid.jqGrid('getRowData', value);
										var publishOrStop = "onclick=publishOrStop(this)";
										var taskProcessFunc="onclick=taskProcessFunc(this)";
										
										var display=rowdata.mgrstate != '0' ? !IsNull(rowdata.cctype) ? 'block': 'none': 'none';
										var optionContent='<div class="btn-group" >' 
										 + "<button  class='btn btn-primary btn-sm' type='button'  style='display: "+display+";' " + publishOrStop + "   rowid= '" + rowdata.ccid + "'  cctype='" + rowdata.cctype + "' >"+     ((rowdata.state == "0" || rowdata.state ==getLanguage("4000_10"))  ?""+getLanguage("z_0054")+"":""+getLanguage("auto_2100")+"")   +"</button>"										
										 + "<button   type='button' class='btn btn-primary btn-sm'  style='display: "+display+";'  " + taskProcessFunc + " rowid= '" + rowdata.ccid + "' cctype='" + rowdata.cctype + "' > "+getLanguage("auto_2200")+"</button>"
										+"</div>";

										$jqgrid.jqGrid('setRowData',value, {
											option : optionContent
										}); 
 

									})

					            }
							}, "report_train_plan_cache");
			$("#plan-grid-table").jqGrid('navGrid', "#plan-grid-pager", { //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : true,
				del : false,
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
			setJqgridWidthAutoAttr("plan-grid-table", "plan-grid-pager");
			resizeGirdHeight("plan-grid-table");

			reload();
		});
 

		function publishOrStop(target)
		{
			
			var ccid=$(target).attr("rowid");
			var cctype=$(target).attr("cctype");//0:课程 ;1:班级
			if( cctype == '0'){
			 if (!hasRight("2001_OTSmgr_37") ) {
					//是否被设为管理员
					PostRequest(
							"/mainFrame/trainWeb/queryTrainAdminRight",
							function(data) {

								if (data["right"] != "true") {
									OpenMsgDlg("<spring:message code='0000_permission'/>");
									return false;
								} else {
									PostRequest(
											"/mainFrame/trainWeb/Course/publishOrStop",
											function(data) {

												if (data["result"] == "success") {							
													
													if(data["param"]=="publish"){
														target.textContent=""+getLanguage("auto_2100")+"";
														//修改列表值
														 //$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
													}
													
												} else {
													if(data.param==="weightError"){
														//提示任务权重分配不正确是否自动归一
														OpenConfirmDlg(
															getLanguage("weightError"),
															function(param) {
																if(param.needCancleBack){
																	PostRequest("/mainFrame/trainWeb/autoNormalization",
																		function(data) {
																			if(data.result&&data.result==="success"){
																				publishOrStop(target);
																			}
																	}, {"id":GetRequest()["id"]});
																}
															},
															{"needCancleBack":true}, true
														);
														return;
													}
													OpenMsgDlg(data["param"]);
												}

											}, {
												"id" : $(target).attr("rowid")
											});
									return false;
								}
							}, {
								"id" : ccid,
								"type" : "forCourse"
							});
				} else {

					PostRequest("/mainFrame/trainWeb/Course/publishOrStop",
							function(data) {

								if (data["result"] == "success") {
									if(data["param"]=="publish"){
										target.textContent=""+getLanguage("auto_2100")+"";
										//修改列表值
										 //$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
									}

								} else {
									if(data.param==="weightError"){
										//提示任务权重分配不正确是否自动归一
										OpenConfirmDlg(
											getLanguage("weightError"),
											function(param) {
												if(param.needCancleBack){
													PostRequest("/mainFrame/trainWeb/autoNormalization",
														function(data) {
															if(data.result&&data.result==="success"){
																publishOrStop(target);
															}
													}, {"id":GetRequest()["id"]});
												}
											},
											{"needCancleBack":true}, true
										);
										return;
									}
									OpenMsgDlg(data["param"]);
								}

							}, {
								"id" : ccid
							});
					return false;
				}
			} else if (cctype == '1')  {//班级
				
				 if (!hasRight("2001_OTSmgr_42") ) {
					PostRequest(
							"/mainFrame/trainWeb/queryTrainAdminRight",
							function(data) {

								if (data["right"] != "true") {
									OpenMsgDlg("<spring:message code='0000_permission'/>");
									return false;
								} else {
									PostRequest(
											"/mainFrame/trainWeb/trainClass/publishOrStop",
											function(data) {

												if (data["result"] == "success") {
													if(data["param"]=="publish"){
														target.textContent=""+getLanguage("auto_2100")+"";
														//修改列表值
														 //$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
													}

												} else {
													OpenMsgDlg(data["param"]);
												}

											}, {
												"id" : $(target).attr("rowid")
											});
									return false;
								}
							}, {
								"id" : $(target).attr("rowid"),
								"type" : "forClass"
							});
				} else{
					PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",
							function(data) {

								if (data["result"] == "success") {
									if(data["param"]=="publish"){
										target.textContent=""+getLanguage("auto_2100")+"";
										//修改列表值
										 //$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
									}

								} else {
									OpenMsgDlg(data["param"]);
								}

							}, {
								"id" : $(target).attr("rowid")
							});
					return false;
				}

			}
		}
		
		function taskProcessFunc(target){
			var ccid=$(target).attr("rowid");
			var cctype=$(target).attr("cctype");//0:课程 ;1:班级
			if( cctype == '0'){//课程任务进度对话框
				openCourseTaskStatistic(ccid);
			}else if( cctype == '1'){//班级任务进度对话框
				openTrainClassTaskStatistic(ccid);
			}		
		}


		//合并单元格
		function Merger(gridName, CellName,colArrs) {
			//得到显示到界面的id集合
			var showIds = $("#" + gridName + "").getDataIDs();
			//当前显示多少条
			var length = showIds.length;
			for (var i = 0; i < length;) {
				//从上到下获取一条信息
				var before = $("#" + gridName + "").jqGrid('getRowData', showIds[i]);
				//定义合并行数
				var rowSpanTaxCount = 1;
				for (j = i + 1; j <= length; j++) {
					//和上边的信息对比 如果值一样就合并行数+1 然后设置rowspan 让当前单元格隐藏
					var end = $("#" + gridName + "").jqGrid('getRowData', showIds[j]);
					if (before[CellName] == end[CellName] && end[CellName] != "---" && end[CellName] != '') {
						rowSpanTaxCount++;
						for (var r = 0; r < colArrs.length; r++) {
							$("#" + gridName + "").setCell(showIds[j], colArrs[r], '', { display: 'none' });
						}    

					} else {
						break;
					}

					for (var r = 0; r < colArrs.length; r++) {
						$("#" + colArrs[r] + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					}

				}

				i += rowSpanTaxCount;
			}
		}
		
		
		 
	</script>
</body>
</html>
