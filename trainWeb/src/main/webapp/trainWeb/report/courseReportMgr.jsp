<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>

<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<style>
		.ui-sghref .ui-icon-minus,
		.ui-icon-plus {
			font-size: larger;
			font-weight: bold;
			font-family: FontAwesome;
			display: inline;
		}

		.ui-sghref .ui-icon-plus::before {
			content: '\f0da';
		}

		.ui-sghref .ui-icon-minus::before {
			content: '\f0d7';
		}

		.row-detail-num {
			display: flex;
			font-weight: bold;
			color: #0077be;
		}

		.filter-type-search {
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

		.type-input {
			display: flex;
		}

		.type-input .input-group {
			flex: 1;
		}
	</style>
</head>

<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
			
		
		<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
			<div class="row-fluid form-group" style="display: flex;flex-wrap: wrap;">
				<div style="width:20%;margin-bottom: 10px;">
					<div class="row-fluid ">
						<label class="col-md-3 control-label no-padding-right"> <spring:message code='x_0539'/>:
						</label>
						<div class="col-md-9 type-input">
							<div class="input-group margin">
								<input type="text" class="form-control filter_cell" id="filter_totalName"
									readonly>
								<input hidden type="hidden" class="filter_cell" id="filter_totalIds"
									readonly>
							</div>
							<div class="input-group-btn filter-type-search" id="filter_name_btn"></div>
						</div>
					</div>
				</div>
				<div style="width:20%">
					<div class="row-fluid ">
						<label class="col-md-3 control-label no-padding-right">
							<spring:message code="auto_2386" />:
						</label>
						<div class="col-md-9 type-input">
							<div class="input-group margin">
								<input type="text" class="form-control filter_cell" id="filter_typename">
							</div>
							<div class="input-group-btn filter-type-search " id="filter_typename_btn"></div>
						</div>
					</div>
				</div>

				<div style="width:17%">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2001_12" />:
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_startTime" placeholder="yyyy-MM-dd"
								class="col-md-12 filter_cell needtime" />
						</div>
					</div>
				</div>

				<div style="width:17%">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="2001_13" />:
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_endTime" placeholder="yyyy-MM-dd"
								class="col-md-12 filter_cell needtime" />
						</div>
					</div>
				</div>

				<div style="margin-left: 15px;">
					<button type='button' class="btn btn-primary " id="query">
						<spring:message code="0000_query" />
					</button>
					<button type='button' class="btn btn-default " id="clear">
						<spring:message code="0000_clear" />
					</button>
					<button type='button' class="btn btn-primary " id="courseReportMgr_advancedquery">
						<spring:message code="0000_AdvancedQuery" />
					</button>

					<button type='button' class="btn btn-primary " id="export">
						<spring:message code="z_0026" />
					</button>
					<button type='button' class="btn btn-primary " id="print">
						<spring:message code="auto_841" />
					</button>
				</div>


			</div>

			<table id="dataTable"></table>
			<div id="dataTable_nav">
		</div>


		<div>
		<div id="detailTableDlg">

			<div class="container-fluid  form-horizontal " style="margin-top: 5px;">
				<div class="row-fluid form-group">
					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right">
								<spring:message code="4000_42" />:
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_EmployeeName"
									class="col-md-12 filter_course_cell" />
							</div>


						</div>
					</div>


					<div class="col-md-8">
						<div class="btn-group pull-left">
							<button type='button' class="btn btn-primary " id="queryEmployeeDetail">
								<spring:message code="0000_query" />
							</button>

							<button type='button' class="btn btn-default " id="clearEmployeeDetail">
								<spring:message code="0000_clear" />
							</button>

						</div>
					</div>


				</div>
			</div>
			<table id="detailTable"></table>
			<div id="detailTable_nav">
			</div>
		</div>
	</form>
	<script type="text/javascript">
		function getFilterCourseData() {
			let startTime = $("#filter_startTime").val()
			let endTime = $("#filter_endTime").val()
			if (startTime && endTime && startTime > endTime) {
				OpenMsgDlg("" + getLanguage("auto_2037") + "");
				return;
			}
			return {
				"startTime": $("#filter_startTime").val(),
				"endTime": $("#filter_endTime").val(),
				"type": $("#filter_typename").val(),
				"courses": $("#filter_totalIds").val(),
				"authcode": "4000_50",
				"filters": $("#dataTable").jqGrid("getGridParam", "postData").filters ? $("#dataTable").jqGrid("getGridParam", "postData").filters : "",
			};
		}

		function reload() {
			if (!getFilterCourseData()) {
				return false;
			}
			$("#dataTable").jqGrid('clearGridData');
			$("#dataTable").jqGrid('appendPostData', getFilterCourseData());
			$("#dataTable").jqGrid('setGridParam', {
				datatype: 'json'
			}).trigger('reloadGrid');
		}
		function openDetailFunc(param) {
			param = JSON.parse(param);
			param["url"] = "/mainFrame/trainWeb/Course/selectTaskProcessDetail";
			//打开人员该任务的详情页面
			window.top.openTaskProcessDetail(function (params) {

			}, param)


		}

		function openDetailReport(target) {

			//打开详细报告
			var rowdata = $("#taskDepDlg-table").jqGrid('getRowData', $(target).attr("rowid"));

			if (rowdata["type"] == "1") {



				var param = { "id": rowdata["reportId"], "memberId": "" };
				window.top.openExaminationReport(param);
			}
			if (rowdata["type"] == "0") {

				window.top.OpenCoursecourseTaskList({
					"id": rowdata["employeeid"],
					"courseId": rowdata["courseId"]

				})


			}


		}
		function getJqgridTable(project_id, gridTable_id, gridPager_id, employeeId) {


			$("#" + gridTable_id)
				.cacheGrid(
					{
						url: '/mainFrame/trainWeb/Course/queryTask_Member',
						datatype: 'local',
						mtype: 'post',

						postData: {
							"querycolumn": JSON.stringify(['id',
								'type', 'name', "process", 'oper', 'typecode']),
							"idcolumn": "id"
						},
						colNames: ['ID', '' + getLanguage('0000_root') + '', '' + getLanguage('4000_42') + '', '' + getLanguage('auto_2072') + '%', '' + getLanguage('4000_07') + ''
							, 'typecode'],
						colModel: [{
							name: 'id',
							hidden: true,
							sorttype: "int",
							editable: true,
						}, {
							name: 'type',
						}, {
							name: 'name',
						}, {
							name: 'process',
						}, {
							name: 'oper',
							title: false,
							formatter: function (cellvalue,
								options, rowObject) {

								if (rowObject[1] != "" + getLanguage("examinationtask") + "") {
									return '--';
								}
								//打开详细报告
								var detailFunc = "onclick=openDetailReport(this)";
								return '<div class="btn-group" >' +

									"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '" + options.rowId + "'  >" + getLanguage("auto_2008") + "</button></div>"
									+ "</div>";
							}
						}, {
							name: 'typecode', hidden: true
						}
						],
						shrinkToFit: false,
						toolbar: [false, "top"],

						rowNum: 30,
						rowList: [30, 50, 100],
						pager: $("#" + gridPager_id),
						multiselect: false,

						viewrecords: true,
						loadComplete: function () {
							var table = this;
							setTimeout(function () {
								updatePagerIcons(table);
							}, 0);
						},
						width: getClientWidth() - 200,
						gridComplete: function () {

						}
					}, gridTable_id + "_cache");
			$("#" + gridTable_id).jqGrid('navGrid', "#" + gridPager_id, { //navbar options
				edit: false,
				editicon: 'ace-icon fa fa-pencil blue',
				add: false,
				addicon: 'ace-icon fa fa-plus-circle purple',
				search: false,
				del: false,
				delicon: 'ace-icon fa fa-trash-o red',
				refresh: true,
				refreshicon: 'ace-icon fa fa-refresh green'
			});



			$('#' + gridTable_id).jqGrid("clearGridData");


			$('#' + gridTable_id).jqGrid('appendPostData', {
				"id": employeeId,
				"courseId": g_courseid


			});

			$('#' + gridTable_id).jqGrid('setGridParam', {
				datatype: 'json'
			}).trigger('reloadGrid');



		}
		var g_courseid = null;
		function openDetail(id) {
			g_courseid = id;
			clearDetailTable();
			reloadDetailTable();

			$("#detailTableDlg").dialog("open");
		}

		function reloadDetailTable() {
			$("#detailTable").jqGrid("clearGridData");
			$("#detailTable").jqGrid('appendPostData', {
				"id": g_courseid,

				"employeeName": $("#filter_EmployeeName").val()
			});

			$("#detailTable").jqGrid('setGridParam', {
				datatype: 'json'
			}).trigger('reloadGrid');
		}

		function clearDetailTable() {
			$("#detailTableDlg .filter_course_cell").val('');
		}

		$(function () {

			$("#queryEmployeeDetail").click(function () {

				reloadDetailTable();

			})

			$("#clearEmployeeDetail").click(function () {
				clearDetailTable();

			});

			$("#detailTable").jqGrid({
				url: '/mainFrame/trainWeb/Course/getTaskStatistic',
				datatype: 'json',
				mtype: 'post',
				height: window.parent.getClientHeight()*0.42,
				width: getClientWidth()*0.68,
				postData: {
					"querycolumn": JSON.stringify(['id', 'task', 'name', 'process', 'competeRate', 'starttime', 'endtime', "oper"]),
					"idcolumn": "id",
					"id": g_courseid
				},
				colNames: ['ID', "" + getLanguage("auto_2078") + "", '' + getLanguage('4000_42') + '', colNames, "" + getLanguage("auto_2079") + "%", '' + getLanguage('0000_starttime') + '', '' + getLanguage('0000_endtime') + '', "" + getLanguage("4000_07") + ""],
				colModel: [
					{
						name: 'id',
						index: "id",
						hidden: true,
						sortType: "int",
						width: 0
					}, {
						name: "task",
						width: 60
					}, {
						name: "name",
					}, {
						name: "process",
						sortable: false, hidden: true,
						width: 400,
						formatter: function (cellvalue, options, rowObject) {

							var className = "task_start";
							if (cellvalue > 0 && cellvalue < 100) {
								className = "task_processing"
							} else if (cellvalue >= 100) {
								className = "task_end"
							}
							// 判断结束时间
							if (rowObject[6]) {
								var nowTime = formatTime(new Date());
								// 任务已超时
								if (nowTime > rowObject[6] && cellvalue < 100) {
									className = "task_timeout";
								}
							}
							var process = cellvalue + '%';

							return '<div class="el-progress is-success el-popover__reference"><div class="el-progress-bar"><div class="el-progress-bar__outer" style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third ' + className + '" style="width:' + process + '"></div></div></div></div>';

						}

					}, {
						name: "competeRate", width: 100
					}, {
						name: "starttime", width: 100
					}, {
						name: "endtime", width: 100
					}, {
						name: "oper", width: 100,
						formatter: function (cellvalue, options, rowObject) {
							var paramObject = {};
							for (var i = 0; i < rowObject.length; i++) {
								paramObject[i] = rowObject[i];
							}
							var paramObject = JSON.stringify(paramObject).replace(/"/g, '&quot;');

							return "<div type='button'  class='btn btn-primary btn-sm' onclick=\"openDetailFunc('" + paramObject + "')\" >" + getLanguage("auto_655") + "</div>";

						}
					}],
				viewrecords: true,
				rowNum: 30,
				rowList: [30, 50, 100],
				pager: $("#detailTable_nav"),
				sortname: "creatertime",
				sortorder: "desc",
				rownumbers: true,
				multiselect: false,
				subGrid: false,
				subGridRowExpanded: function (subgrid_id, row_id) {

					var subgrid_table_id, pager_id;
					subgrid_table_id = subgrid_id + "_t";
					pager_id = "p_" + subgrid_table_id;
					$("#" + subgrid_id).html("<div><table id=" + subgrid_table_id + "></table><div id=" + pager_id + "></div></div>");

					var rowdata = $("#detailTable").jqGrid('getRowData', row_id);

					getJqgridTable(rowdata.trainPlanId, subgrid_table_id, pager_id, row_id);
				},
				subGridRowColapsed: function (subgrid_id, row_id) {
				},
				loadComplete: function () {

				}
			});
			$("#detailTable").jqGrid('navGrid',"#detailTable_nav",{
				edit: false,
				editicon: 'ace-icon fa fa-pencil blue',
				add: false,
				addicon: 'ace-icon fa fa-plus-circle purple',
				search: false,
				del: false,
				delicon: 'ace-icon fa fa-trash-o red',
				refresh: true,
				refreshicon: 'ace-icon fa fa-refresh green'
			});


			$("#detailTableDlg").dialog({
				closeText: "" + getLanguage("0000_close") + "",
				autoOpen: false,
				title: "<spring:message code='auto_2128'/>",
				modal: true,
				appendTo: "form",
				resizable: true,
				width: getClientWidth() * 0.7,
				buttons: [{
						text: "<spring:message code='0000_ok'/>",
						"class": "btn btn-primary btn-minier",
						id: "subbutton",
						click: function () {
							$(this).dialog("close");
						}

					}],
				close: function () {
				}
			});


			var langStr = getLangCode();
			// 表格的一些配置参数
			var postUrl = "/mainFrame/trainWeb/Course/queryCourseReport?authcode=4000_50";
			var postData = {
				"querycolumn": JSON.stringify(['id', 'oper', 'code', "name", 'courseHour', 'start', 'end', 'innumber', "studynumber", 'avg',
					"finishnumber", 'finishaigo', 'studycount', 'studytotaltime', 'avgtime', 'avgprocess', 'typename', 'createTime']),
				"idcolumn": "id",
			};
			var colNames = ['ID', getLanguage('4000_07'), getLanguage('auto_638'), "" + getLanguage("auto_2028") + "", getLanguage('auto_2782'), "" + getLanguage("0000_starttime") + "",
				"" + getLanguage("0000_endtime") + "", '' + getLanguage('auto_2389') + '', "" + getLanguage("auto_2129") + "",
				'' + getLanguage('auto_2390') + '%', "" + getLanguage("auto_2387") + "", "" + getLanguage("auto_2079") + "%",
				"" + getLanguage("auto_2388") + "", getLanguage('auto_2391'), getLanguage('auto_2392'),
				'' + getLanguage('auto_2393') + '(%)', '' + getLanguage('auto_1667') + '', getLanguage('4000_05')];
			var colModel = [
				{ name: 'id', hidden: true, width: 0 },

				{
					name: 'oper',
					width: 150, title: false,
					search: false,
					formatter: function (cellvalue,
						options, rowObject) {
						var Fun = "onclick=openDetail('" + options.rowId + "')";

						//var verssionButton= IsNull(GetRequest()["verssionId"]) ? "<button   type='button' class='btn btn-primary btn-sm'" + vessionUp + " rowid= '" + options.rowId + "'>"+getLanguage("auto_2085")+"</button>" : "";
						return '<div class="btn-group table-btns" >'
							+ "<button  type='button' class='btn btn-primary btn-sm'  " + Fun
							+ "  rowid= '" + options.rowId + "' >" + getLanguage('auto_655') + "</button>"
							+ "</div>"
							;
					}
				},
				{ name: 'code', width: 100, searchoptions: { sopt: ['eq', 'cn'] } },
				{ name: 'name', width: 200, searchoptions: { sopt: ['eq', 'cn'] }, sortable: false },
				{ name: 'courseHour', width: 80, search: false, sortable: false },
				{
					name: 'start', searchoptions: {
						sopt: ['le', 'lt', 'gt', 'ge'],
						dataInit: function (element) {
							$(element).datepicker({
								language: langStr === "en" ? "en-US" : 'zh-CN',
								autoclose: true,
								todayHighlight: true,
								format: "yyyy-mm-dd"
							})
							$(element).attr("autocomplete", "off");
						},
                    },
				},
				{
					name: 'end', searchoptions: {
						sopt: ['le', 'lt', 'gt', 'ge'],
						dataInit: function (element) {
							$(element).datepicker({
								language: langStr === "en" ? "en-US" : 'zh-CN',
								autoclose: true,
								todayHighlight: true,
								format: "yyyy-mm-dd"
							})
							$(element).attr("autocomplete", "off");
						},
					}
				},
				{ name: 'innumber', search: false, sortable: false },
				{ name: 'studynumber', search: false, sortable: false },
				{ name: 'avg', search: false, sortable: false },
				{ name: 'finishnumber', search: false, sortable: false },
				{ name: 'finishaigo', search: false, sortable: false },
				{ name: 'studycount', hidden: true },
				{
					name: 'studytotaltime', search: false,
					formatter: function (cellvalue, options, rowObject) {
						return formatSeconds(cellvalue);
                    },
                    sortable: false
				},
				{
					name: 'avgtime', search: false,
					formatter: function (cellvalue, options, rowObject) {
						return formatSeconds(cellvalue);
                    },
                    sortable: false
				},
				{ name: 'avgprocess', search: false, sortable: false },
				{ name: 'typename', searchoptions: { sopt: ['eq', 'cn'] }, sortable: false },

				{
					name: 'createTime', searchoptions: {
						sopt: ['le', 'lt', 'gt', 'ge'],
						dataInit: function (element) {
							$(element).datepicker({
								language: langStr === "en" ? "en-US" : 'zh-CN',
								autoclose: true,
								todayHighlight: true,
								format: "yyyy-mm-dd"
							})
							$(element).attr("autocomplete", "off");
						},
					}
				}
			]

			var printColModel = [
				{ name: 'id', hidden: true, width: 0 }, { name: 'oper', hidden: true, width: 0 },
				{ name: 'code', width: 60 },
				{ name: 'name', width: 90 },
				{ name: 'courseHour', width: 50 },

				{ name: 'start' },
				{ name: 'end' },
				{ name: 'innumber', width: 50 },
				{ name: 'studynumber', width: 50 },
				{ name: 'avg', width: 50 },
				{ name: 'finishnumber', width: 50 },
				{ name: 'finishaigo', width: 50 },
				{ name: 'studycount', hidden: true },
				{
					name: 'studytotaltime',
					formatter: function (cellvalue, options, rowObject) {
						return formatSeconds(cellvalue);
					}
				},
				{
					name: 'avgtime',
					formatter: function (cellvalue, options, rowObject) {
						return formatSeconds(cellvalue);
					}
				},
				{ name: 'avgprocess', width: 60 },
				{ name: 'typename', width: 60 },
				{ name: 'createTime' }
			];


			$("#filter_typename_btn").click(function () {

				window.top.OpenselectCommonTree(function (data) {

					$("#filter_typename").val(data["name"]);
				}, {
					"onlyGetName": true,
					"url": "/mainFrame/trainWeb/queryTypeTree",
					"rootid": 2
				});

			});
			$("#filter_name_btn").click(function () {

				let IDs = []
				if ($("#filter_totalIds").val()) {
					IDs = JSON.parse($("#filter_totalIds").val())
				}

				//根据权限过滤
				window.top.openSelecteCourse(function (data) {
					//多选对象
					var ids = [];
					var names = "";
					if (data) {
						data.forEach((e) => {
							names += e.name + ";";
							ids.push(e.id);
						})
					}
					$("#filter_totalIds").val(JSON.stringify(ids));
					$("#filter_totalName").val(names);
				}, { multiselect: true, IDs });
			});

			$('.needtime').datepicker({
				language: langStr === "en" ? "en-US" : 'zh-CN',
				autoclose: true,
				todayHighlight: true,
				format: "yyyy-mm-dd"
			})
			$("#clear").click(function () {

				$(".filter_cell").val("");

				$("#fbox_dataTable_reset").trigger("click");
			});

			$("#courseReportMgr_advancedquery").click(function () { $("#search_dataTable").trigger("click") });

			$("#query").click(reload);
			$("#export").click(function () {
				window.top.OpenexportlevelDlg(function (param) {
					var filter = getFilterCourseData();
					filter["sord"] = g_sortorder;
					filter["sidx"] = g_sortname;
					filter["filetype"] = param['exportfiletype'];
					filter["level"] = param["level"];

					var url = "";
					if (param["type"] == "range") {
						filter["start"] = param["start"];
						filter["rows"] = parseInt(g_rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
						filter["end"] = param["end"];
					}
					if (param["type"] == "select") {
						var ids = $("#dataTable").jqGrid('getGridParam', 'selarrrow');

						if (ids.length == 0) {
							OpenMsgDlg(getLanguage("z_0229"));
							return;
						}
						filter["selectids"] = JSON.stringify(ids);
					}
					turnpage('/mainFrame/trainWeb/exportCourseSituationForm', filter);
				}, {
					"level": [{ "value": "1", "name": getLanguage("z_0216") },
					{ "value": "2", "name": getLanguage("z_0217") },
					{ "value": "3", "name": getLanguage("z_0218") }],
					"needShowExportType": ['1', '2', '3']
				});
				//根据表格筛选导出
				//window.open('/mainFrame/trainWeb/exportCourseSituationForm');
			});
			$('#print').click(function () {
				//html方式的打印
				window.top.OpenExportDlg(function (param) {
					var filter = getFilterCourseData();
					filter["sord"] = g_sortorder;
					filter["sidx"] = g_sortname;
					if (param["type"] != "all") {
						filter["start"] = param["start"];
						filter["rows"] = parseInt(g_rows) * (parseInt(param["end"]) - parseInt(param["start"]) + 1);
						filter["end"] = param["end"];
					}
					var gridConfig = {
						colNames: colNames,
						colModel: printColModel,
						postData: postData
					}
					var time = new Date().getTime();
					// 因为数据量过大，所以使用localstorage传值
					window.top.openPrintPage({
						"url": postUrl,
						"filter": filter,
						"gridConfig": gridConfig
					}, time)
					window.open("/mainFrame/trainWeb/print.jsp?v=" + time);
				})
				return;
				//pdf方式的打印

				window.top.OpenexportlevelDlg(function (param) {

					var filter = getFilterCourseData();
					filter["sord"] = g_sortorder;
					filter["sidx"] = g_sortname;
					filter["filetype"] = param['exportfiletype'];
					filter["level"] = param["level"];


					var url = "";
					if (param["type"] == "range") {
						filter["start"] = param["start"];
						filter["rows"] = parseInt(g_rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
						filter["end"] = param["end"];
					}
					if (param["type"] == "select") {
						var ids = $("#dataTable").jqGrid('getGridParam', 'selarrrow');

						if (ids.length == 0) {
							OpenMsgDlg(getLanguage("z_0229"));
							return;
						}
						filter["selectids"] = JSON.stringify(ids);
					}

					PostRequest("/mainFrame/trainWeb/exportCourseSituationFormPDF", function (ret) {
						if (ret["result"] == "success") {
							if (ret.param && ret.param.pdfFile)
								window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type=2&showPrint=true&file=" + ret.param.pdfFile, "_blank");
						}
					}, filter);

				}, {
					"level": [{ "value": "1", "name": getLanguage("z_0216") },
					{ "value": "2", "name": getLanguage("z_0217") },
					{ "value": "3", "name": getLanguage("z_0218") }]
				});



			})






			$("#dataTable").cacheGrid(
				{
					multiselect: true,
					url: postUrl,
					datatype: 'local',
					mtype: 'post',
					height: 500,
					width: getClientWidth() - 100,
					shrinkToFit: true,
					postData: postData,
					colNames: colNames,
					colModel: colModel,
					viewrecords: true,
					rowNum: 30,
					rowList: [30, 50, 100],
					sortname: "createTime",
					sortorder: 'desc',
					pager: $("#dataTable_nav"),

					loadComplete: function () {
						var table = this;
						setTimeout(function () {
							updatePagerIcons(table);
						}, 0);
					},
					gridComplete: function (pgButton) {
						g_rows = this.p.rowNum;
						g_sortname = this.p.sortname;
						g_sortorder = this.p.sortorder;

					}
				}, "report_course_cache");


			$("#dataTable").jqGrid(
				'navGrid',
				"#dataTable_nav",
				{ //navbar options
					edit: false,
					editicon: 'ace-icon fa fa-pencil blue',
					add: false,
					addicon: 'ace-icon fa fa-plus-circle purple',
					search: true,
					editfunc: function () {
					},
					addfunc: function () {

					},
					del: false,
					delfunc: function () {
					},
					delicon: 'ace-icon fa fa-trash-o red',
					refresh: true,
					refreshicon: 'ace-icon fa fa-refresh green'
				}, {}, {}, {}, {
				multipleSearch: true,
				multipleGroup: false,
				showQuery: false,
				modal: true,
				searchOnEnter: true,
				left: getClientWidth() / 2 - 200,
				top: 200
			});



			setJqgridWidthAutoAttr("dataTable", "dataTable_nav");
			resizeGirdHeight("dataTable");
			reload();



		})

		function reloadjqgrid() {
			$("#grid-table").jqGrid('setGridParam', {
				datatype: 'json'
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
</body>

</html>