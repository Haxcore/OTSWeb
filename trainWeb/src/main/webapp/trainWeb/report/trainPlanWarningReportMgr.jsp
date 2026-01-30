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
<style>
    .differentFlag {
        color:#FF0000;
    }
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
</style>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>

		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px;">
				<div class="row-fluid form-group">

					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_code" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_code"
									class="col-md-12  filter_cell" />
							</div>
						</div>
					</div>

					<div class="col-md-3" style="display: none;">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2354"/>:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>


					<div class="col-md-3" >
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="z_0326"/>:
							</label>
							<div class="col-md-8 name-input">
								<input readonly type="text" id="filter_plan_name" class="col-md-12 filter_cell"/>
								<input hidden type="text" id="filter_plan_ids" class="col-md-12 filter_cell"/>
								<div class="input-group-btn filter-search" id="filter_plan_search"></div>
							</div>
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-5 control-label no-padding-right">
								<spring:message code="2001_12"/>: </label>
							<div class="col-md-7">
								<input type="text" id="filter_startTime"
									placeholder="yyyy-MM" class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>

					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="2001_13"/>: </label>
							<div class="col-md-8">
								<input type="text" id="filter_endTime" placeholder="yyyy-MM"
									class="col-md-12 filter_cell needtime" />
							</div>
						</div>
					</div>
				</div>
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2413"/>:
							</label>
							<div class="col-md-8">
								<select id="filter_state" style="margin-bottom:5px;width:100%;">
		
									<option value="-1"><spring:message code="4000_08" /></option>
									<option value="apply"><spring:message code="auto_1724"/></option>
									<option value="appless"><spring:message code="auto_1722"/></option>
		
								</select>
							</div>
						</div>
					</div>
					<div class="col-md-3" >
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="auto_2421"/>:
							</label>
							<div class="col-md-8">								
								<select id="filter_overstate" style="margin-bottom:5px;width:100%;">
								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="auto_2422"/></option>
								<option value="0"><spring:message code="auto_2423"/></option>
							</select>
								
							</div>
						</div>
					</div>

				

					<div class="col-md-3" >
						<div class="row-fluid ">
							<label class="col-md-5 control-label no-padding-right">
								<spring:message code="z_0199" />:
							</label>
							<div class="col-md-7 name-input">								
								<input readonly type="text" id="filter_impplan_name" class="col-md-12 filter_cell"/>
								<input hidden type="text" id="filter_impplan_ids" class="col-md-12 filter_cell"/>
								<div class="input-group-btn filter-search" id="filter_impplan_search"></div>
							</div>
						</div>
					</div>
					
					<div class="col-md-3" style="margin-top: 5px; float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button' id="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button' id="clear"><spring:message code="0000_clear"/></button>
							<button  type='button' class="btn btn-primary "  id="trainWarnReportMgr_advancedquery">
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
		<table id="warning-grid-table"></table>
		<div id="warning-grid-pager"></div>
	</div>


	<div id="editRemoteDlg" style="display: none">
		<table
			style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
			cellspacing="10">
			<tr>
				<td><spring:message code="2000_code" /></td>
				<td><input type="text" id="editRemoteDlg_code"
					class="editRemoteDlg_cell" /></td>
				<td><spring:message code="2000_name" /></td>
				<td><input type="text" id="editRemoteDlg_name"
					class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_url" /></td>
				<td colspan="3"><input style="width: 100%" type="text"
					id="editRemoteDlg_url" class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_remark" /></td>
				<td colspan="3"><textarea style="width: 100%"
						id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea></td>
			</tr>
		</table>
	</div>
	<script type="text/javascript">
	var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
	var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
	var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
	var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
	var g_evluation="-1:;1:1;2:2;3:3";

		function reload() {
			var param = getfilterdata();
			if(!param){
				return false;
			}
			$('#warning-grid-table').jqGrid("clearGridData");
			$("#warning-grid-table").jqGrid('appendPostData', param);
			$("#warning-grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function getfilterdata(){
			let startTime = $("#filter_startTime").val().replace('-','')
			let endTime = $("#filter_endTime").val().replace('-','')
			if(startTime && endTime && startTime > endTime){
				OpenMsgDlg(""+getLanguage("auto_2037")+"");
				return;
			}
			return  {
				"code" : $("#filter_code").val(),
				"name" : $("#filter_name").val(),				
				"startTime" : $("#filter_startTime").val(),
				"endTime" : $("#filter_endTime").val(),
				"state":$("#filter_state").val(),
				"overstate":$("#filter_overstate").val(),
				"plans":$("#filter_plan_ids").val(),
				"impplans":$("#filter_impplan_ids").val(),
				"auth":"_Train_PLAN_WARN_REPORT_MGR",
				"filters": $("#warning-grid-table").jqGrid("getGridParam","postData").filters ? $("#warning-grid-table").jqGrid("getGridParam","postData").filters : "",
				};
		}
		$(function() {
			// 表格的一些配置项
			var langStr = getLangCode();
			var postUrl = "/mainFrame/trainWeb/plan/queryActivePlanWarnReportList";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id', 'project','projectid','planid','code', 'name', 'trainCategory','goal','classification','trainflock','traintype','lecturer','start', 'end','organizer','supervisor','postname','ProjectNums','overdue','overdueNums','closedNums',
					         						'mgrstate','option','parentCode','evaluation','lessonPre','studentnumber','hours','interOrExterTrain','cost' ,'address','createTime']),
				"idcolumn" : "id"
			};
			
			
			
			$('.needtime').datepicker({
				language : getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				startView:1,
				minViewMode:1,
				maxViewMode:1,
				format : "yyyy-mm"
			})
			
			$("#trainWarnReportMgr_advancedquery").click(function(){$("#search_grid-table").trigger("click")});

			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				$("#filter_state").val("-1");
				$("#filter_closestate").val("-1");
				$("#filter_overstate").val("-1");
				$("#fbox_grid-table_reset").trigger("click");
			});
			$("#filter_plan_search").click(function() {

				let IDs=[]
				if($("#filter_plan_ids").val()){
					IDs = JSON.parse($("#filter_plan_ids").val()) 
				}

				OpenselecteTrainPaln (function(data){
					//多选对象
					var ids=[];
					var names="";
					if(data){
						data.forEach((e)=>{
							names+=e.name+";";
							ids.push(e.id);
						})
					}	
					$("#filter_plan_ids").val(JSON.stringify(ids));
					$("#filter_plan_name").val(names);
		  		},{tablePlanType: "plan" ,multiselect:true,IDs});
			});

			$("#filter_impplan_search").click(function () {

				let subIDs=[]
				if($("#filter_impplan_ids").val()){
					subIDs = JSON.parse($("#filter_impplan_ids").val()) 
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

					$("#filter_impplan_name").val(names);
					$("#filter_impplan_ids").val(JSON.stringify(ids));

				}, { "multiselect": true,subIDs });
 
			});



			$("#export").click(function(){
				
				//根据表格筛选导出
				OpenExportDlg(function(param){
				  var filter = getfilterdata();				   
				   filter["querycolumn"] = postData.querycolumn;
				  filter["idcolumn"] = "id";
                  filter["sord"] = g_sortorder;
                  filter["sidx"] = g_sortname;
                  var url = "";
                  if (param["type"] != "all") { 
                     filter["rows"] =g_rows;
                     filter["start"] =  param["start"] ;
                     filter["end"] =  param["end"] ;
				  }

                  turnpage('/mainFrame/trainWeb/plan/exportTrainPlanWarnForm', filter);
				});
				//window.open('/mainFrame/trainWeb/exportTrainPlanSituationForm');
			});

			var colNames = [
					'id',
					getLanguage('z_0110'),
					'projectid', 
					'planid',
					getLanguage('auto_2353') ,
					getLanguage('auto_2354'),
					getLanguage('z_0104'),
					getLanguage('3000_135'),
					getLanguage('z_0105'),
					getLanguage('auto_2355'),
					getLanguage('auto_2358'),
					getLanguage('auto_2359'),
					getLanguage('auto_2361'),
					getLanguage('auto_2362'),
					getLanguage('z_0113') ,
					getLanguage('auto_2367'),
					getLanguage('auto_1201'),
					getLanguage('auto_2424'),
					getLanguage('auto_653'),
					getLanguage('auto_2425'),
					getLanguage('auto_2426'),
					getLanguage('auto_654'),
					getLanguage('4000_07'), 
					getLanguage('z_0112'),
					getLanguage('auto_2356'),
					getLanguage('auto_2360'),
					getLanguage('auto_2363'),
					getLanguage('auto_2364') + '(' + getLanguage('auto_2365') + ')',
					getLanguage('auto_1931') + '/' + getLanguage('auto_2366') + '',
					getLanguage('auto_2368') + '(' + getLanguage('auto_2369') + ')',
					getLanguage('auto_2344'),
					getLanguage('4000_05')]

			$("#print").click(function() {
				
				var colModel = [ {
					name : 'id',
					hidden : true,
				}, {
					name : 'project',
				},{
					name: 'projectid',
					hidden:true,
				},{
					name : 'planid',
					hidden : true
				},{
                    name : 'code',
                    sortable: false
				}, {
                    name : 'name',
                    sortable: false
				}, {
					name : 'trainCategory',formatter: "select", editoptions: { value: g_trainCategory }, sortable:false,
				},{
                    name : 'goal',
                    sortable: false
				},{
					name : 'classification',sortable:false,
				},{
                    name : 'trainflock',
                    sortable: false
				}, {
					name : 'traintype',						 
					formatter : "select",
					editoptions : {
						value : g_tyep

					},
				}, {
					name : 'lecturer'
				},{
					name : 'start'
				}, {
					name : 'end'
				},{
                    name : 'organizer',
                    sortable: false
				}, {
					name : 'supervisor'
				},{
					name : 'postname'
				},{
					name : 'ProjectNums'
				}, {
					name : 'overdue',
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
				},{
					name : 'overdueNums'
				},{
					name : 'closedNums'
				},
				{
					name : 'mgrstate',
					formatter:'select',
					editoptions:{value:"0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724")+""},
				},{
					name : 'option',hidden:true
				},
				{
                    name : 'parentCode',
                    sortable: false
				},
				{
					name : 'evaluation',formatter: "select", editoptions: { value: g_evluation },
				},
				{
                    name : 'lessonPre',
                    sortable: false
				},{
					name : 'studentnumber'
				},
				{
					name : 'hours'
				},
				{
					name : 'interOrExterTrain',
					formatter : "select",
					editoptions : {
						value : g_train
					},
				},
				{
					name : 'cost'
				},		
				{
					name : 'address'
				},
				{
					name : 'createTime'
				}];
				OpenExportDlg(function(param){
					var filter = getfilterdata();
	                  filter["sord"] = g_sortorder;
	                  filter["sidx"] = g_sortname;
	  	            if (param["type"] != "all") { 
	  	               filter["start"] =  param["start"] ;
	  	               filter["rows"] =  parseInt(g_rows) ;//* (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
	  	               filter["end"] =  param["end"] ;   
	  	            } 
	  	            var gridConfig = {
	  		  			colNames: colNames,
	  		  			colModel: colModel,
	  		  			postData: postData
	  			  	}
	  	            var time =  new Date().getTime();
	  			  	// 因为数据量过大，所以使用localstorage传值
	  			  	openPrintPage({
	  			  		"url": postUrl,
	  			  		"filter": filter,
	  			  		"gridConfig": gridConfig
	  			  	}, time)
	  		  	 	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
				})
			})

			$("#warning-grid-table")
					.cacheGrid(
							{
								url : postUrl,
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : postData,
								colNames : colNames,
								colModel : [ {
									name : 'id',
									hidden : true,
									width : 100
								}, {
									name : 'project',sortable:false,
									width : 100,
									classes: "tomit",searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'project' + rowId + "\'"
								}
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
                                    width : 200,
                                    sortable: false,
									classes: "tomit",searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'code' + rowId + "\'"
									}	
								}, {
									name : 'name',
                                    width : 200,
                                    sortable: false,
									classes: "tomit",searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'name' + rowId + "\'"
									}
								},  {
									name : 'trainCategory',formatter: "select", editoptions: { value: g_trainCategory }, sortable:false,
									width : 100,
									classes: "tomit",
									stype:"select",
									searchoptions:{sopt:['eq','ne'],value:"0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'trainCategory' + rowId + "\'"
									}
								}, {
									name : 'goal',
                                    width : 100,
                                    sortable: false,
									classes: "tomit",searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'goal' + rowId + "\'"
									}
								},	{
									name : 'classification',sortable:false,
									width : 100,
									classes: "tomit",searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'classification' + rowId + "\'"
									}
								},
								{
                                    name : 'trainflock',
                                    sortable: false,
									width: 150,searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'trainflock' + rowId + "\'"
									}
								}, 
								{
									name : 'traintype',
									width: 150,
									formatter : "select",
									editoptions : {
										value : g_tyep
									},
									stype:"select",
									searchoptions:{
										sopt:['eq','ne'],
										value:g_tyep
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'traintype' + rowId + "\'"
									}
								},
								{
									name : 'lecturer',
									width: 150,sortable:false,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'lecturer' + rowId + "\'"
									}
								},{
									name : 'start',
									width : 150,
									searchoptions:{
										sopt:['le','lt','gt','ge'],
										dataInit: function (element) {
											$(element).datepicker({
												language : getDatepickerLanguageType(),
												autoclose : true,
												todayHighlight : true,
												startView:1,
												minViewMode:1,
												maxViewMode:1,
												format : "yyyy-mm"
											})
											$(element).attr("autocomplete","off");
										},
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'start' + rowId + "\'"
									}
								}, {
									name : 'end',
									width : 150,
									searchoptions:{
										sopt:['le','lt','gt','ge'],
										dataInit: function (element) {
											$(element).datepicker({
												language : getDatepickerLanguageType(),
												autoclose : true,
												todayHighlight : true,
												startView:1,
												minViewMode:1,
												maxViewMode:1,
												format : "yyyy-mm"
											})
											$(element).attr("autocomplete","off");
										},
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'end' + rowId + "\'"
									}
								}, {
									name : 'organizer',
                                    width: 120,
                                    sortable: false,
									searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'organizer' + rowId + "\'"
									}
								},	{
									name : 'supervisor',
									width : 150,sortable:false,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'supervisor' + rowId + "\'"
									}
								},{
									name : 'postname',
									width : 150,sortable:false,classes: "tomit",
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'postname' + rowId + "\'"
									}
								}, 
								{
									name : 'ProjectNums',
									width : 120,sortable:false,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'ProjectNums' + rowId + "\'"
									}
								}, {
									name : 'overdue',
									width : 120,sortable:false,
									search:false,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},

									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'overdue' + rowId + "\'"
									}
								},{
									name : 'overdueNums',
									width : 120,sortable:false,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'overdueNums' + rowId + "\'"
									}
								},{
									name : 'closedNums',
									width : 120,sortable:false,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'closedNums' + rowId + "\'"
									}
								},
								{
									name : 'mgrstate',
									width : 120,sortable:false,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724")+""},
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'mgrstate' + rowId + "\'"
									}
								}, {
									name : 'option',
									width : 150,sortable:false,search:false,
									formatter : function(cellvalue,
											options, rowObject) {
										var taskProcessFunc="onclick=taskProcessFunc(this)";
										var paramObject={};
										for(var i=0;i<rowObject.length-1;i++){
											paramObject[i]=rowObject[i];
										}
										var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
		
										var display=rowObject[21] != '0'  ? 'block': 'none';
										return		'<div class="btn-group" style="margin-left:0px;">' 								
										 + "<button   type='button' class='btn btn-primary btn-sm'  style='display: "+display+";'  " + taskProcessFunc + " rowid= '" + rowObject[0] +"'> "+getLanguage("auto_2427")+"</button>"
										+"</div>";
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'option' + rowId + "\'"
									}
								},{
									name : 'parentCode',
                                    width: 150,
                                    sortable: false,
                                    searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'parentCode' + rowId + "\'"
									}
								}, 
								{
									name : 'evaluation',
									width: 120,
									formatter: "select",
									editoptions: { value: g_evluation },
									stype:"select",
									searchoptions:{sopt:['eq','ne'],value:"1:1;2:2;3:3"},

									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'evaluation' + rowId + "\'"
									}
								},								
								{
									name : 'lessonPre',
                                    width: 120,
                                    sortable: false,
                                    searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'lessonPre' + rowId + "\'"
									}
								},
								
								{
									name : 'studentnumber',
									width : 120,
									searchoptions: {
										sopt: [  'le', 'lt', 'gt', 'ge']
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'studentnumber' + rowId + "\'"
									}
								},
								{
									name : 'hours',
									width : 120,
									searchoptions: {
										sopt: [  'le', 'lt', 'gt', 'ge']
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'hours' + rowId + "\'"
									}
								},
								{
									name : 'interOrExterTrain',
									width: 120,
									formatter : "select",
									editoptions : {
										value : g_train
									},
									stype:"select",
									searchoptions:{sopt:['eq','ne'],value:g_train},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'interOrExterTrain' + rowId + "\'"
									}
								},
								{
									name : 'cost',
									width : 120,
									searchoptions: {
										sopt: [  'le', 'lt', 'gt', 'ge']
									},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'cost' + rowId + "\'"
									}
								},
							
								{
									name : 'address',
									width : 180,
									searchoptions:{sopt:['eq', 'cn' ]},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'address' + rowId + "\'"
									}
								},{
									name : 'createTime',
									width : 200,
									search:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
										 return 'id=\'createTime' + rowId + "\'"
									}
								} ], 
								shrinkToFit: false,
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#warning-grid-pager"),
								multiselect : false,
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
					                //Merger("warning-grid-table", 'planid');//以planid即每个TrainPlan对象的id为比较依据
					                //Merger("warning-grid-table", 'planid','trainPlanActiveId');
									
									MergerOne("warning-grid-table", 'projectid');
					                //对于逾期的行字体用红色表示
				  
					                 //获取这一页所有的id
					                 var ids = $("#warning-grid-table").jqGrid("getDataIDs");
					                 //如果id存在
					                 if(ids){
					                     //循环id
					                     for(var i=0; i<ids.length; i++){
					                         //指定id行的数据
					                         var rowData = $("#warning-grid-table").jqGrid("getRowData",ids[i]);
					                        
					                        if(rowData["overdue"] == "1" &&  parseFloat(rowData.overdueNums) >parseFloat(rowData.closedNums)){//逾期数大于结案数，却未结案标红
					                             //插入样式，注意：当一个页面中包含多个jqgrid的时候，addClass的时候不能只根据id来添加，需要在id之前加上tableId
					                             //$('#warning-grid-table'+'#'+ids[i]).find("td").addClass("differentFlag"); 
					                             $('#warning-grid-table '+'#'+ids[i]).addClass("differentFlag"); 
					                      
					                         }else{
					                        	 //  $('#warning-grid-table'+'#'+ids[i]).find("td").removeClass("differentFlag"); 
					                        	$('#'+ids[i]).removeClass("differentFlag"); 
					                         }
					                     }
					                 }
								}
							}, "report_train_plan_warning_canche");
			$("#warning-grid-table").jqGrid('navGrid', "#warning-grid-pager", { //navbar options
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
				top:200
			});
			setJqgridWidthAutoAttr("warning-grid-table", "warning-grid-pager");
			resizeGirdHeight("warning-grid-table");

			reload();
		});
		function Jump(target) {
			window.open($(target).attr("url"));
		}
		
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
														 //$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
										 //$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
				
				 if (!hasRight("2001_OTSmgr_42")  ) {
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
														 //$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
													}else{
														target.textContent=""+getLanguage("z_0054")+""
														//$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
										 //$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
									}else{
										target.textContent=""+getLanguage("z_0054")+""
										//$("#warning-grid-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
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
			openTrainPlanStatistic({
				"parentId" :$(target).attr("rowid"),
				"impplanids":$("#filter_impplan_ids").val(),
			});			 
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
							$("#" + gridName + "").setCell(showIds[j], 'traintype', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'lecturer', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'start', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'end', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'organizer', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'supervisor', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'postname', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'ProjectNums', '', { display: 'none' });


							$("#" + gridName + "").setCell(showIds[j], 'overdue', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'overdueNums', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'closedNums', '', { display: 'none' });

							$("#" + gridName + "").setCell(showIds[j], 'mgrstate', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'option', '', { display: 'none' });
							$("#" + gridName + "").setCell(showIds[j], 'parentCode', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'evaluation', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'lessonPre', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'studentnumber', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'hours', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'interOrExterTrain', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'cost', '', { display: 'none' });
		                    $("#" + gridName + "").setCell(showIds[j], 'address', '', { display: 'none' });
		                    
		                    
		                    
		                    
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
						$("#traintype" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#lecturer" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#start" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#end" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#organizer" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#supervisor" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#postname" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#ProjectNums" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);

						$("#overdue" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#overdueNums" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#closedNums" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);

						$("#mgrstate" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#option" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
						$("#parentCode" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#evaluation" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#lessonPre" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#studentnumber" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#hours" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#interOrExterTrain" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#cost" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                $("#address" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
		                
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
			$("#warning-grid-table").setGridWidth(getContentWidth() - 30);
			setJqgridWidthAutoAttr("warning-grid-table", "warning-grid-pager");
			resizeGirdHeight("warning-grid-table");
			$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%")
			
		}
	</script>
</body>
</html>
