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
	#trainplanImp-grid-table .ui-sghref .ui-icon-minus,.ui-icon-plus{
		font-size:larger;
		font-weight: bold;
		font-family: FontAwesome;
		display: inline;
	}
	#trainplanImp-grid-table .ui-sghref .ui-icon-plus::before{
		content: '\f0da';
	}
	#trainplanImp-grid-table .ui-sghref .ui-icon-minus::before{
		content: '\f0d7';
	}

	#trainplanImp-grid-table .row-detail-num{
		display: flex;
		font-weight: bold;
		color: #0077be;
	}

	
	#trainPlan_exportdlgcontrol .cell_padding {
		margin: 5px;
	}

	#trainPlan_exportdlgcontrol .row_header {
		display: inline-flex;
	}

	#trainPlan_exportdlgcontrol .row_header .item_check {
		width: 21px;
		height:21px;
	}

	#trainPlan_exportdlgcontrol .row_header .item_name {
		height: 30px;
		line-height: 30px;
	}

	#trainPlan_exportdlgcontrol .row_content .item_radio{
		display: inline-block; padding-left: 10px;
	}

	#trainPlan_exportdlgcontrol .td_content {
		border: 1px solid #ddd;
	}

	.item_radio .item_perContent{
		display: inline-block; padding-left: 10px;
	}

	.item_radio .item_perContent .item_per_num{
		padding:5px 0;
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
								<spring:message code="z_0325"/>:</label>
							
							<div class="col-md-8 name-input">
								<input readonly type="text" id="table_filter_planName_select" class="col-md-12 filter_cell" />
								<input hidden type="text" id="table_filter_planName_select_ids" class="col-md-12 filter_cell" />
								<div class="input-group-btn filter-search-select" id="table_filter_planName_select_search"></div>
							</div>

							 
						</div>
					</div>

					<div class="col-md-3" style="display: none;">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="z_0119" />:
							</label>
			
							<div class="col-md-8">
								<input type="text" id="table_filter_planName" class="col-md-12 filter_cell" />
							</div>
			
						</div>
			
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="z_0326"/>:</label>
							
							<div class="col-md-8 name-input">
								<input readonly type="text" id="filter_name_select" class="col-md-12 filter_cell" />
								<input hidden type="text" id="filter_name_select_ids" class="col-md-12 filter_cell" />
								<div class="input-group-btn filter-search-select" id="filter_name_select_search"></div>
							</div>

							 
						</div>
					</div>

				
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_1520" />:
							</label>
			
							<div class="col-md-8">
								<input type="text" id="table_filter_tableid" class="col-md-12 filter_cell" />
							</div>
			
						</div>
			
					</div>

					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_1517" />:
							</label>
			
							<div class="col-md-8">
								<input type="text" id="table_filter_initemploee" class="col-md-12 filter_cell" />
							</div>
			
						</div>
			
					</div>	
					
					
					
				
				</div>
				<div class="row-fluid  form-group">

				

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

					<!-- <div class="col-md-3">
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
								<spring:message code="auto_2418"/>/<spring:message code="auto_2419"/>:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_project" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" >
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2416"/>:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_applyID" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div> -->
					
					<!-- </div>

					<div class="row-fluid  form-group"> -->

					<!-- <div class="col-md-3" >
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2165"/>:
							</label>
							<div class="col-md-8">								
								<select id="filter_closestate" style="margin-bottom:5px;width: 100%;">
								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="auto_676"/></option>
								<option value="0"><spring:message code="auto_677"/></option>
							</select>
								
							</div>
						</div>
					</div> -->

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2361"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_startTime"
									placeholder="yyyy-MM" class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2362"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_endTime" placeholder="yyyy-MM"
									class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>

				</div>
				<div class="row-fluid  form-group">

					
						
					 
					
					<div class="col-md-3" style="float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button' id="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button' id="clear"><spring:message code="0000_clear"/></button>
							<button  type='button' class="btn btn-primary " id="trainPlanReportMgr_advancedquery">
								<spring:message code="0000_AdvancedQuery" />
							</button>
							<button class="btn btn-primary"  type='button' id="export"><spring:message code="z_0026"/></button>
							<button class="btn btn-primary"  type='button' id="print"><spring:message code="auto_841"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
	</form>
	<div>
		<table id="trainplanImp-grid-table"></table>
		<div id="trainplanImp-grid-pager"></div>
	</div>

	<div id="trainPlan_exportdlgcontrol" style="display:none">
		 
	</div>

	<script type="text/javascript">

		var g_sortname = "";
		var g_sortorder = "";
		var g_rows = 10;
		var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
		var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
		var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
		var g_evluation="-1:;1:1;2:2;3:3";
		var g_depType="0:"+getLanguage("z_0181")+";1:"+getLanguage("z_0182");

		//培训计划报表的刷新
		function reload() {
			var param = {...getTrainPlanFilterdata(),...getfilterdata()};
			
			param["exportTableParames"] = exportTableParames;

			$('#trainplanImp-grid-table').jqGrid("clearGridData");
			$("#trainplanImp-grid-table").jqGrid('appendPostData', param);
			$("#trainplanImp-grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}

		function reloadTarget(project_id,grid_table_id) {
			var param = getfilterdata();
			param={...param,projectid:project_id}
			$('#'+grid_table_id).jqGrid("clearGridData");
			$('#'+grid_table_id).jqGrid('appendPostData', param);
			$('#'+grid_table_id).jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}

		function getTrainPlanFilterdata()
		{
			return  {
				"pids":$("#table_filter_planName_select_ids").val(),
				"planName":$("#table_filter_planName").val(),
				"creater": $("#table_filter_initemploee").val(),
				"table_filter_tableid": $("#table_filter_tableid").val(),
			};
		}


		function getfilterdata(){

			let startTime = $("#filter_startTime").val()
			let endTime = $("#filter_endTime").val()
			if(startTime && endTime && startTime > endTime){
				OpenMsgDlg(""+getLanguage("auto_2037")+"");
				return;
			}
			var filterSub= {
				"tids":$("#filter_name_select_ids").val(),
				"code" : $("#filter_code").val(),
				"name" : $("#filter_name").val(),				
				"startTime" : $("#filter_startTime").val(),
				"endTime" : $("#filter_endTime").val(),
				"auth":"_Train_PLAN_REPORT_MGR",
				"filters": $("#trainplanImp-grid-table").jqGrid("getGridParam","postData").filters ? $("#trainplanImp-grid-table").jqGrid("getGridParam","postData").filters : "",

				// "state":$("#filter_state").val(),
				// "projectName":$("#filter_project").val(),
				// "trainPlanActiveId":$("#filter_applyID").val(),
				// "closeState":$("#filter_closestate").val()
			}


			//判断json数据中是否有过滤过滤条件
			 var hasSubFilter=false;
			for(var obj in filterSub){
               if(obj !== "auth" && filterSub[obj] !== ''){
				   hasSubFilter=true;
				   break;
			   }
			}
			filterSub["hasSubFilter"]=hasSubFilter;

			return filterSub;
		}


		//培训计划表表格的一些配置项
		var postProjectUrl = "/mainFrame/trainWeb/plan/queryTrainPlanListInTable";
			var postProjectData = {
					"querycolumn" : JSON.stringify([ "trainPlanId","trainPlanName",'depType','department','planNums','overDuePlanNums','planItems','closedPlanItems','planStuNums','currentStuNums',"id","statecode","state","name","departmentname","inittime",'remark' ]),
				"idcolumn" : "id"
			};
 			 
			var projectColNames = ['trainPlanId', getLanguage('z_0119'), getLanguage('z_0111'),getLanguage('2001_10'),getLanguage('z_0222'),getLanguage('z_0223'),getLanguage('z_0226'),getLanguage('z_0227'),getLanguage('z_0224'),getLanguage('auto_2389'),getLanguage('auto_1520'), 'statecode', '' + getLanguage('4000_28') + '', '' + getLanguage('auto_1517') + '', '' + getLanguage('auto_1521') + '', getLanguage('auto_1522'),getLanguage('4000_44')]
			var projectColModel = [
				{ name: 'trainPlanId', width: 60, editable: true, hidden: true },
				{
					name: 'trainPlanName', 
					width: 60,
					searchoptions: { sopt: ['eq', 'cn'] },
				},
				{ name: 'depType', 
				  width: 60,
				  formatter: "select",
				  editoptions: { value: g_depType }, 
				  sortable:false,
				  stype:"select",
				  searchoptions:{sopt:['eq','ne'],value:g_depType},
				},
				{ name: 'department', width: 80, sortable:false,search:false,},
				{ name: 'planNums', width: 80, sortable:false,search:false,},
				{ name: 'overDuePlanNums', width: 80, sortable:false,search:false,},
				{ name: 'planItems', width: 80, sortable:false,search:false,},
				{ name: 'closedPlanItems', width: 80, sortable:false,search:false,},
				{ name: 'planStuNums', width: 80, sortable:false,search:false,},
				{ name: 'currentStuNums', width: 80, sortable:false,search:false,hidden:true},
				{
					name: 'id', width: 140, formatter: function (cellvalue, options, rowObject) {
						var Fun = "onclick=openTable(this)";
						return "<span class='linktext'  " + Fun + "   type='ApplyTrainPlanTable' tableid= " + options.rowId + " >" + cellvalue + "</span>";
					}, editable: true,searchoptions: { sopt: ['eq', 'cn'] },
				},

				{ name: 'statecode', width: 60, editable: true, hidden: true },
				{ name: 'state', width: 60, editable: true, hidden: true },

				{ name: 'name', width: 80, editable: true, sortable: false,search:false,},
				{ name: 'departmentname', width: 80, editable: true, sortable: false ,search:false,},
				{
					name: 'inittime',
					width: 120,
					editable: true,
					searchoptions: {
						sopt: ['le', 'lt', 'gt', 'ge'],
						dataInit: function (element) {
							$(element).datepicker({
								language: getLangCode() === "en" ? "en-US" : 'zh-CN',
								autoclose: true,
								todayHighlight: true,
								format: "yyyy-mm-dd"
							})
							$(element).attr("autocomplete", "off");
						},
					}
				},
				{ name: 'remark', width: 80, editable: true, sortable: false,searchoptions: { sopt: ['eq', 'cn'] }, }

			];

			var projectColModel_print = [
				{ name: 'trainPlanId', hidden: true },
				{ name: 'trainPlanName' },
				{
					name: 'id'
				},

				{ name: 'statecode',hidden: true },
				{ name: 'state', hidden: true },

				{ name: 'name',},
				{ name: 'departmentname' },
				{ name: 'inittime' }

			];

            //培训项目表表格的配置
			var postUrl = "/mainFrame/trainWeb/plan/queryActivePlanReportList";
			var postData = {
					"querycolumn" : JSON.stringify([ 
						'id', 'project','projectid','planid', 'code', 
						'name',	'trainCategory','goal',	'classification','trainflock',
						'parentCode','mgrstate','trainClassNum','courseNum','impPlanItemNum','planActiveTableNum',
						'overDueState','planItems','closedItems',
						'studentnumber','currentStuNum','evaluation','traintype','lecturer','lessonPre',
						'start', 'end','hours','interOrExterTrain',
						'cost' ,'address','organizer','supervisor','postname',
						'trainPlanActiveId','cctype', 'ccname', 'ccid',
						'isclose','stuno','state', 'option','createTime' ]),
				"idcolumn" : "id"
			};

			var colNames =[
							'id',
							getLanguage('z_0110'),
							'projectid',
							'planid',
							getLanguage('auto_2353'),
							getLanguage('auto_2354'),
							getLanguage('z_0104'),
							getLanguage('3000_135'),
							getLanguage('z_0105'),
							getLanguage('auto_2355'),
							getLanguage('z_0112'),
							getLanguage('auto_654'),
							getLanguage('z_0195'),
							getLanguage('z_0196'),
							getLanguage('z_0197'),
							getLanguage('z_0198'),
							getLanguage('auto_2421'),
							getLanguage('z_0226'),
							getLanguage('z_0227'),
							getLanguage('z_0228'),
							getLanguage('auto_2389'),
							getLanguage('auto_2356'),
							getLanguage('auto_2358'),
							getLanguage('auto_2359'),
							getLanguage('auto_2360'),
							getLanguage('auto_2361'),
							getLanguage('auto_2362'),
							getLanguage('auto_2364') + '(' + getLanguage('auto_2365') + ')',
							getLanguage('auto_1931') + '/' + getLanguage('auto_2366'),
							getLanguage('auto_2368') + '(' + getLanguage('auto_2369') + ')',
							getLanguage('auto_2344'),
							getLanguage('z_0113'),
							getLanguage('auto_2367'),
							getLanguage('auto_1201'),
							getLanguage('auto_2416'),
							getLanguage('auto_2417'),
							getLanguage('auto_2418') + '/' + getLanguage('auto_2419'),
							'ccid',
							getLanguage('auto_2083'),
							getLanguage('auto_2420'),
							'state',
							getLanguage('4000_07'),
							getLanguage('4000_05'),
						
			];

			var colModel =[ 
				{
					name : 'id',
					hidden : true,
					width : 100
				}, {
					name : 'project',sortable:false,
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
					//合并单元格
						return 'id=\'project' + rowId + "\'"
					},
					hidden:true,
				},{
					name: 'projectid',
					hidden:true,
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
					//合并单元格
						return 'id=\'projectid' + rowId + "\'"
				}
				},{
					name : 'planid',
					hidden : true,
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'planid' + rowId + "\'"
					}	
				},{
					name : 'code',
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'code' + rowId + "\'"
					}	
				}, {
					name : 'name',
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'name' + rowId + "\'"
					}
				}, {
					name : 'trainCategory',formatter: "select", editoptions: { value: g_trainCategory }, sortable:false,
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'trainCategory' + rowId + "\'"
					}
				},{
					name : 'goal',
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'goal' + rowId + "\'"
					}
				},{
					name : 'classification',sortable:false,
					width : 100,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'classification' + rowId + "\'"
					}
				},
				{
					name : 'trainflock',
					width: 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'trainflock' + rowId + "\'"
					}
				}, 
				{
					name : 'parentCode',
					width: 120,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'parentCode' + rowId + "\'"
					}
				}, {
					name : 'mgrstate',
					width : 150,sortable:false,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724")+""},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'mgrstate' + rowId + "\'"
					}
				},{
					name: 'trainClassNum',
					width: 150, 
					editable: true,
					sortable:false,
					formatter : function(cellvalue,	options, rowObject) {

						if (cellvalue == null) {
							return "";
						}

						if(cellvalue == '0' || cellvalue == 0){
							return cellvalue;
						}    	
						var Fun = "onclick=openSelecteClassInTrainPlan(null,this)";
						return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " +rowObject[0] + " class='row-detail-num' style='display:flex;'>"
								+ cellvalue + "</a>";
					},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'trainClassNum' + rowId + "\'"
					},
				}, {
					name: 'courseNum',
					width: 150, 
					editable: true,sortable:false,
					formatter : function(cellvalue,	options, rowObject) {

						if (cellvalue == null) {
							return "";
						}

						if(cellvalue == '0' || cellvalue == 0){
							return cellvalue;
						}    	
						var Fun = "onclick=openSelecteCourseInTrainPlan(null,this)";
						return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " +rowObject[0] + " class='row-detail-num' style='display:flex;'>"
								+ cellvalue + "</a>";
					},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'courseNum' + rowId + "\'"
					},
				},{
					name: 'impPlanItemNum',
						width: 150, 
						editable: true,sortable:false,
						formatter : function(cellvalue,	options, rowObject) {
						if (cellvalue == null) {
							return "";
						}
						if(cellvalue == '0' || cellvalue == 0){
							return cellvalue;
						}    	
						var Fun = "onclick=openSelectImpPlanDetailTable(null,this)";
						return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " +rowObject[0] + " class='row-detail-num' style='display:flex;'>"
								+ cellvalue + "</a>";
						},
						cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'impPlanItemNum' + rowId + "\'"
					},
				}, {
					name: 'planActiveTableNum',
						width: 150, 
						editable: true,sortable:false,
						formatter : function(cellvalue,	options, rowObject) {
						if (cellvalue == null) {
							return "";
						}
						if(cellvalue == '0' || cellvalue == 0){
							return cellvalue;
						}    	
						var Fun = "onclick=openSelectTrainPlanActiveTable(null,this)";
						return "<a  title='<spring:message code='z_0201' />' href='#' " + Fun + "  planid= " +rowObject[0] + " class='row-detail-num' style='display:flex;'>"
								+ cellvalue + "</a>";
					},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'planActiveTableNum' + rowId + "\'"
					},
				},				
				{
					name : 'overDueState',
					width : 100,sortable:false,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'overDueState' + rowId + "\'"
					}
				},
				{
					name : 'planItems',
					width : 100,sortable:false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'planItems' + rowId + "\'"
					}
				},
				{
					name : 'closedItems',
					width : 100,sortable:false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'closedItems' + rowId + "\'"
					}
				},
				{
					name : 'studentnumber',
					width : 100,sortable:false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'studentnumber' + rowId + "\'"
					}
				},
				{
					name : 'currentStuNum',
					width : 100,sortable:false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'currentStuNum' + rowId + "\'"
					}
				},
				{
					name : 'evaluation',
					width: 100,formatter: "select", editoptions: { value: g_evluation },
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'evaluation' + rowId + "\'"
					}
				},
				{
					name : 'traintype',
					width: 100,
					formatter : "select",
					editoptions : {
						value : g_tyep
					},
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'traintype' + rowId + "\'"
					}
				},
				{
					name : 'lecturer',
					width: 100,sortable:false,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'lecturer' + rowId + "\'"
					}
				},
				{
					name : 'lessonPre',
					width: 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'lessonPre' + rowId + "\'"
					}
				},
				{
					name : 'start',
					width : 120,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'start' + rowId + "\'"
					}
				}, {
					name : 'end',
					width : 120,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'end' + rowId + "\'"
					}
				}, 
				{
					name : 'hours',
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'hours' + rowId + "\'"
					}
				},
				{
					name : 'interOrExterTrain',
					width: 100,
					formatter : "select",
					editoptions : {
						value : g_train
					},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'interOrExterTrain' + rowId + "\'"
					}
				},
				{
					name : 'cost',
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'cost' + rowId + "\'"
					}
				},
				{
					name : 'address',
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'address' + rowId + "\'"
					}
				},
				{
					name : 'organizer',
					width: 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'organizer' + rowId + "\'"
					}
				},
				{
					name : 'supervisor',sortable:false,
					width : 100,
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'supervisor' + rowId + "\'"
					}
				},
			
				{
					name : 'postname',
					width : 100,sortable:false,classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'postname' + rowId + "\'"
					}
				}, {
					name : 'trainPlanActiveId',
					width : 150,sortable:false,hidden:true,
					formatter : function(cellvalue,
								options, rowObject) {
							if(IsNull(cellvalue) || cellvalue == "---"){
								return "---";
							}    	
							var Fun = "onclick=openTable(this)";
							return "<span  class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
									+ cellvalue + "</span>";
					},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'trainPlanActiveId' + rowId + "\'"
					}
				},{
					name : 'cctype',
					width : 100,sortable:false,hidden:true,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""}	
				}, {
					name : 'ccname',hidden:true,
					width : 100,sortable:false,classes: "tomit",
				}, {
					name : 'ccid',
					width : 100,
					hidden : true
				},	{
					name : 'isclose',sortable:false,hidden:true,
					width : 100,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'isclose' + rowId + "\'"
					}
				}, {
					name : 'stuno',hidden:true,
					width : 50,sortable:false,
				}, {
					name : 'state',
					width : 50,hidden:true
				}, {
					name : 'option',hidden:true,
					sortable:false,
					width : 250,
				},{
					name : 'createTime',sortable:false,
					width : 200,
					classes: "tomit",
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'createTime' + rowId + "\'"
					}
				},
			];
			var colModel_print =[ 
				{
					name : 'id',
					hidden : true,
				}, {
					name : 'project'
				},{
					name: 'projectid',
					hidden:true,			
				},{
					name : 'planid',
					hidden : true,
					
				},{
					name : 'code',
					
				}, {
					name : 'name',
					
					
				}, {
					name : 'trainCategory',
					formatter: "select", 
					editoptions: { value: g_trainCategory },
					
					
				},{
					name : 'goal',
				
				},{
					name : 'classification',
					
				},
				{
					name : 'trainflock',
					
				}, 
				{
					name : 'parentCode',
					
				}, {
					name : 'mgrstate',
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724")+""},
					
				},{
					name: 'trainClassNum',
					
				}, {
					name: 'courseNum',
					
				},{
					name: 'impPlanItemNum',
						
				}, {
					name: 'planActiveTableNum',
						
				},
				{
					name : 'evaluation',
					width: 100,formatter: "select", editoptions: { value: g_evluation },
					
				},
				{
					name : 'traintype',
					width: 100,
					formatter : "select",
					editoptions : {
						value : g_tyep
					},
					
				},
				{
					name : 'lecturer',
					
				},
				{
					name : 'lessonPre',
				
				},
				{
					name : 'start',
					
				}, {
					name : 'end',
					
				}, 
				{
					name : 'studentnumber',
					
				},
				{
					name : 'hours',
					
				},
				{
					name : 'interOrExterTrain',
					formatter : "select",
					editoptions : {
						value : g_train
					},
					
				},
				{
					name : 'cost',
					
				},
				{
					name : 'address',
					
				},
				{
					name : 'organizer',
					
				},
				{
					name : 'supervisor',
									
				},
			
				{
					name : 'postname',
				
				}, {
					name : 'trainPlanActiveId',
					hidden:true,
				},{
					name : 'cctype',
					width : 100,sortable:false,hidden:true,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""}	
				}, {
					name : 'ccname',hidden:true,
					width : 100,sortable:false,classes: "tomit",
				}, {
					name : 'ccid',
					width : 100,
					hidden : true
				},	{
					name : 'isclose',sortable:false,hidden:true,
					width : 100,
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
					cellattr: function(rowId, tv, rawObject, cm, rdata){
						//合并单元格
							return 'id=\'isclose' + rowId + "\'"
					}
				}, {
					name : 'stuno',hidden:true,
					width : 50,sortable:false,
				}, {
					name : 'state',
					width : 50,hidden:true
				}, {
					name : 'option',hidden:true,
					sortable:false,
					width : 250,
				},
			];
						
			
			//导出表的表格信息
			var postTrainClassData = {
				"querycolumn":
					JSON.stringify(['id', 'planCode', 'plan', 'trainPlanActiveId', 'ccname', 'isclose', 'stuno', 'state', 'option']), "idcolumn": "id"
			};
			var postItemData = {
				"querycolumn": JSON.stringify(['id', 'planCode', 'plan', 'item', 'tableType', 'impPlanTableId', 'applyName', 'departmentName', "inittime", "mgrstate", "implementers", "trainees",]),
				"idcolumn": "id"
			};
			var postItemActiveTableData = {
				"querycolumn":
					JSON.stringify(['id', 'item', 'activeid', "statecode", "state", "name", "departmentname", "inittime"]), "idcolumn": "id"
			};
			var postTargetData = {
				"querycolumn":
					JSON.stringify(['id', 'tableid', 'cctype', 'ccname', 'isclose', 'stuno', 'state', 'option']), "idcolumn": "id"
			};
			var postPlanActiveTableData = {
				"querycolumn":
					JSON.stringify(['id', 'planCode', 'plan', 'activeid', "statecode", "state", "name", "departmentname", "inittime"]), "idcolumn": "id"
			};


			var exportTableParames = JSON.stringify({
				project: JSON.stringify(postProjectData),//培训计划表
				plan: JSON.stringify(postData),//培训项目表
				trainClass: JSON.stringify(postTrainClassData),//班级表
				course: JSON.stringify(postTrainClassData),//课程表
				item: JSON.stringify(postItemData),//拆解计划项目
				itemActive: JSON.stringify(postItemActiveTableData),//培训计划实施申请单-拆解计划项目
				itemTarget: JSON.stringify(postTargetData),//实施班级/课程-培训计划实施申请单-拆解计划项目
				planActive: JSON.stringify(postPlanActiveTableData),//培训计划实施申请单-培训项目
				planTarget: JSON.stringify(postTargetData),//	实施班级/课程-培训计划实施申请单-培训项目
			});//导出、打印时可供选择的表数组
		 

		$(function() {

			 


		 

			var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");

			



			$('.needtime').datepicker({
				language : getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				startView:1,
				minViewMode:1,
				maxViewMode:1,
				format : "yyyy-mm"
			})


			$("#table_filter_planName_select_search").click(function(){

				openSelecteTrainPlanInTableDlg(function (data) {

					//多选对象
					var ids = [];
					var names = "";
					if (data) {
						data.forEach((e) => {
							names += e.trainPlanName + ";";
							ids.push(e.trainPlanId);
						})
					}

					$("#table_filter_planName_select").val(names);
					$("#table_filter_planName_select_ids").val(JSON.stringify(ids));
					 
				},{"multiselect":true})
			});

			$("#filter_name_select_search").click(function(){

				let IDs=[]
				if($("#filter_name_select_ids").val()){
					IDs = JSON.parse($("#filter_name_select_ids").val()) 
				}
				console.log('ids',IDs);

				OpenselecteTrainPaln(function (data) {
				 
					//多选对象
					var ids = [];
					var names = "";
					if (data) {
						data.forEach((e) => {
							names += e.name + ";";
							ids.push(e.id);
						})
					}

					$("#filter_name_select").val(names);
					$("#filter_name_select_ids").val(JSON.stringify(ids));

				}, { "tablePlanType": "plan" ,"multiselect":true,"IDs":IDs});
			});

			$("#trainPlanReportMgr_advancedquery").click(function(){$("#search_grid-table").trigger("click")});
			
			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				$("#filter_state").val("-1");
				$("#filter_closestate").val("-1");
				$("#fbox_grid-table_reset").trigger("click");
			});
			$("#export").click(function(){
				
				OpenexportlevelDlg(function(param){

					var params = { ...getTrainPlanFilterdata(), ...getfilterdata()};//过滤条件
					params["exportTableParames"] = exportTableParames;
					params["tableLayer"] = param["level"];
					params["sord"] = g_sortorder;
					params["sidx"] = g_sortname;
					params["filetype"] = param['exportfiletype'];
					  	//分页
					if (param["type"] == "range") {
						params["trainPlanStart"] = param["start"];
						params["trainPlanEnd"] = param["end"];
						params["rows"] = parseInt(g_rows);
					} else if (param["type"] == "select") {

						var $jqgried = $("#trainplanImp-grid-table");
						var selectid = $jqgried.jqGrid('getGridParam',
							'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg(getLanguage("z_0229"));
							return;
						}

						params["ids"] = JSON.stringify(selectid);
					}
					params["exportfiletype"] = param["exportfiletype"];//1: word,2:excel

					turnpage('/mainFrame/trainWeb/exportTrainPlanSituationForm', params);
					
					
				}, {
					"level": [{ "value": "1", "name": getLanguage("z_0216") },
						{ "value": "2", "name": getLanguage("z_0217") },
						{ "value": "train_plan_check_level2", "name": getLanguage("z_0285") },
						{ "value": "3", "name": getLanguage("z_0218")},
						{ "value": "4", "name": getLanguage("z_0219")},
						{ "value": "5", "name": getLanguage("z_0220")},
						],
				 	"needShowExportType":['1','2','3','4','5','train_plan_check_level2']
				}
				);
			});
			$("#print").click(function() {
				
				OpenexportlevelDlg(function(param){

					var params = { ...getTrainPlanFilterdata(), ...getfilterdata()};//过滤条件
					params["exportTableParames"] = exportTableParames;
					params["tableLayer"] = param["level"];
					params["sord"] = g_sortorder;
					params["sidx"] = g_sortname;



					//分页
					if (param["type"] == "range") {
						params["trainPlanStart"] = param["start"];
						params["trainPlanEnd"] = param["end"];
						params["rows"] = parseInt(g_rows);
					} else if (param["type"] == "select") {

						var $jqgried = $("#trainplanImp-grid-table");
						var selectid = $jqgried.jqGrid('getGridParam',
							'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg(getLanguage("z_0229"));
							return;
						}

						params["ids"] = JSON.stringify(selectid);
					}


						PostRequest("/mainFrame/trainWeb/exportTrainPlanSituationFormPDF", function (ret) {
							if (ret["result"] == "success") {
	  							if (ret.param && ret.param.pdfFile)
									window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=2&showPrint=true&file=" + ret.param.pdfFile, "_blank");
							}
						}, params);
					
				}, {"level": [{ "value": "1", "name": getLanguage("z_0216") },
						{ "value": "2", "name": getLanguage("z_0217") },
						{ "value": "3", "name": getLanguage("z_0218")},
						{ "value": "4", "name": getLanguage("z_0219")},
						{ "value": "5", "name": getLanguage("z_0220")},
						],				 	
				});
				
				
				 
				
			})
 
			$("#trainplanImp-grid-table")
					.cacheGrid(
							{
								url : postProjectUrl,
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : postProjectData,
								
								colNames: projectColNames,
								colModel: projectColModel,
								
								shrinkToFit: true,
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#trainplanImp-grid-pager"),
								multiselect : true,
								sortname:"inittime",
								sortorder:'desc',
								subGrid:true,
								subGridRowExpanded:function(subgrid_id,row_id){
 
									var subgrid_table_id, pager_id;
									subgrid_table_id = subgrid_id + "_t";
									pager_id = "p_" + subgrid_table_id;
									$("#" + subgrid_id).html("<div><table id="+subgrid_table_id+"></table><div id="+pager_id+"></div></div>");	
									
									var rowdata = $("#trainplanImp-grid-table").jqGrid('getRowData', row_id);
									
									getJqgridTable(rowdata.trainPlanId,subgrid_table_id,pager_id,postUrl,postData,colNames,colModel);
								}, 
								subGridRowColapsed: function (subgrid_id, row_id) {
								},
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
									 													
					            }
							}, "report_train_plan_cache");
			$("#trainplanImp-grid-table").jqGrid('navGrid', "#trainplanImp-grid-pager", { //navbar options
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
			setJqgridWidthAutoAttr("trainplanImp-grid-table", "trainplanImp-grid-pager");
			resizeGirdHeight("trainplanImp-grid-table");
			reload();

			 
		});
			
		function publishOrStop(target)
		{
			
			var ccid=$(target).attr("rowid");
			var cctype=$(target).attr("cctype");//0:课程 ;1:班级
			if( cctype == '0'){
			 if (!hasRight("2001_OTSmgr_37")       ) {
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
														 //$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
										 //$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
				
				 if (!hasRight("2001_OTSmgr_42")     ) {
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
														 //$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
										 //$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#trainplanImp-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
		function Merger(gridName, CellName,CellName2) {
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
		                if (before[CellName] == end[CellName]) {
							rowSpanTaxCount++;
							


		                    $("#" + gridName + "").setCell(showIds[j], 'code', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'name', '', { display: 'none' });	
							$("#" + gridName + "").setCell(showIds[j], 'trainCategory', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'goal', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'classification', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'trainflock', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'parentCode', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'evaluation', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'traintype', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'lecturer', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'lessonPre', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'start', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'end', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'studentnumber', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'hours', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'interOrExterTrain', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'cost', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'address', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'organizer', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'supervisor', '', { display: 'none' });                   
		                    $("#" + gridName + "").setCell(showIds[j], 'postname', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'mgrstate', '', { display: 'none' });
							
							 
		                    
		                    
		                    
		                    
		                } else {
		                   // rowSpanTaxCount = 1;
		                    break;
						}

		                $("#code" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#name" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#trainCategory" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#goal" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#classification" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#trainflock" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#parentCode" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#evaluation" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#traintype" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#lecturer" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#lessonPre" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#start" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#end" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#studentnumber" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#hours" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#interOrExterTrain" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#cost" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#address" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#organizer" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#supervisor" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);	               
		                $("#postname" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#mgrstate" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);		
		                
		            }
		             //比较从i行到i+ rowSpanTaxCount的 CellName2   
		            
		             var rowCount=1;
		             var target=i;
		             var last;
		              for (index= i + 1; index<= i+ rowSpanTaxCount; index++) {
		            	  last = $("#" + gridName + "").jqGrid('getRowData', showIds[target]);
		            	   var now = $("#" + gridName + "").jqGrid('getRowData', showIds[index]);
			                if (last[CellName2] == now[CellName2] && now[CellName2] != "---" ) {
			                	rowCount++;
			                    $("#" + gridName + "").setCell(showIds[index], CellName2, '', { display: 'none' });	   
			                    $("#"+CellName2+"" + showIds[target] + "").attr("rowspan", rowCount);
			                } else {
			                	target+=rowCount;
			                	rowCount = 1;
			                    continue;
			                }             
		            }
		            
		            i+=rowSpanTaxCount;
		        }
		}
		
		//合并一个单元格
		function MergerOne(gridName, CellName) {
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
					if (before[CellName] == end[CellName] && end[CellName] !== '') {
						rowSpanTaxCount++;
						$("#" + gridName + "").setCell(showIds[j], 'project', '', { display: 'none' });
						$("#" + gridName + "").setCell(showIds[j], 'projectid', '', { display: 'none' });
						
					} else {
						// rowSpanTaxCount = 1;
						break;
					}
					
					$("#project" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					$("#projectid" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
					
				}				
				i+=rowSpanTaxCount;
			}
		} 
		
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#trainplanImp-grid-table").setGridWidth(getContentWidth() - 30);
			setJqgridWidthAutoAttr("trainplanImp-grid-table", "trainplanImp-grid-pager");
			resizeGirdHeight("trainplanImp-grid-table");
			$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%");
		}


		function getJqgridTable(project_id,gridTable_id,gridPager_id,post_url,post_Data,col_Names,col_Model){
			$("#"+gridTable_id)
					.cacheGrid(
							{
								url : post_url,
								datatype : 'local',
								mtype : 'post',
								height : 500,
								width : getContentWidth() - 85,
								postData : post_Data,
								colNames :col_Names,
								colModel : col_Model,
								shrinkToFit: false,
								toolbar : [ false, "top" ],
							
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#"+gridPager_id),
								multiselect : false,
								sortname:"createTime",
								sortorder:'desc',
								viewrecords : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								},
								gridComplete: function () {
									//  g_rows = this.p.rowNum;
					                //  g_sortname = this.p.sortname;
									//  g_sortorder = this.p.sortorder;
									 									  
									$jqgrid = $("#" + gridTable_id);
									var ids = $jqgrid.jqGrid('getDataIDs');
									$.each(ids, function (index, value) {

										//置空title
										$("#trainClassNum" + value).attr("title", "");
										$("#courseNum" + value).attr("title", "");
										$("#impPlanItemNum" + value).attr("title",  "");
										$("#planActiveTableNum" + value).attr("title",  "");


									});

					            }
							}, gridTable_id+"_cache");
			$("#"+gridTable_id).jqGrid('navGrid', "#"+gridPager_id, { //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : false,
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			setJqgridWidthAutoAttr(gridTable_id, gridTable_id);
			resizeGirdHeight(gridTable_id);
			reloadTarget(project_id,gridTable_id);
		}

	</script>
</body>
</html>
