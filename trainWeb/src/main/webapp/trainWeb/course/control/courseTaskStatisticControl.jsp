<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="courseTaskStaticDlg" class="tab-pane" >
	<div>
		<table id="taskStatistic-table"></table>
		<div id="taskStatistic-pager"></div>
	</div>
</div>


<script type="text/javascript" language="javascript">
	var g_OpenCourseTaskStatisticInner_isInit = false;

	var colNames = "<p><span>"+getLanguage("auto_2075")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span><span class='legend-icon fail'>"+getLanguage("4000_39")+"</span></p>";

	function OpenCourseTaskStatisticInner(param) {
		var parentId = param;
		if (!g_OpenCourseTaskStatisticInner_isInit) {
			g_OpenCourseTaskStatisticInner_isInit = true;
			$("#taskStatistic-table")
					.jqGrid(
							{ //任务统计表格
								url : "/mainFrame/trainWeb/Course/getTaskStatistic",
								datatype : 'json',/* local不加载数据 xml/json加载数据 */
								mtype : 'post',
								height : 445,
								width : getClientWidth() - 320,
								forceFit: true,
								postData : {
									"querycolumn" : JSON.stringify([ 'id',
											'task', 'name', 'starttime','endtime', 'process',
											'competeRate', "oper" ]),
									"idcolumn" : "id",
									"id" : parentId
								},
								colNames : [ 'ID', ""+getLanguage("auto_2078")+"", ''+getLanguage('4000_42')+'',''+getLanguage('0000_starttime')+'',''+getLanguage('0000_endtime')+'', colNames,
										""+getLanguage("auto_2079")+"%", ""+getLanguage("4000_07")+"" ],
								colModel : [
										{
											name : 'id',
											index : "id",
											hidden : true,
											sortType : "int",
											width : 0
										},
										{
											name : "task",
											width : 80
										},
										{
											name : "name",
										},
										{
											name : "starttime",
											width : 100
										},
										{
											name : "endtime",
											width : 100
										},
										
										{
											name : "process",
											width: 400,
											formatter : function(cellvalue,options, rowObject) {
												var className = "task_start"; 
												if(cellvalue > 0 && cellvalue < 100){
													className ="task_processing"
												}else if(cellvalue === 100){
													className ="task_end";
												}
												
												// 判断结束时间
												if(rowObject[4]){
													var  nowTime = formatTime(new Date());
													// 任务已超时
													if(nowTime > rowObject[4] && cellvalue < 100){
														className ="task_timeout";
													}
												}
												var process=cellvalue+'%';

												return '<div class="el-progress is-success el-popover__reference"><div class="el-progress-bar"><div class="el-progress-bar__outer" style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third '+className+'" style="width:'+process +'"></div></div></div></div>';

											}

										},
										{
											name : "competeRate",
											width : 80
										},
										{
											name : "oper",
											width : 80,
											formatter : function(cellvalue,
													options, rowObject) {
												var paramObject = {};
												for (var i = 0; i < rowObject.length; i++) {
													paramObject[i] = rowObject[i];
												}
												var paramObject = JSON
														.stringify(paramObject)
														.replace(/"/g, '&quot;');
												return "<div type='button'  class='btn btn-primary btn-sm' onclick=\"openDetailFunc('"
														+ paramObject
														+ "')\" >"+getLanguage('auto_655')+"</div>";

											}
										} ],
								viewrecords : true,
								shrinkToFit : false,
								pager : $("#taskStatistic-pager"),
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								loadComplete : function() {

								}
							});
			$("#taskStatistic-table").jqGrid('navGrid',
					"#taskStatistic-pager", { //navbar options
						edit : false,
						editicon : 'ace-icon fa fa-pencil blue',
						add : false,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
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
					});

			$("#courseTaskStaticDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : getClientWidth() - 300,
				height: 670,
				modal : true,
				title : ""+getLanguage("auto_2080")+"",
				appendTo : "form",
				resizable : true,

				buttons : [ /* {
					text : ""+getLanguage("0000_ok")+"",
					"class" : "btn btn-primary btn-minier",
					click : function() {
					}
				},  */{
					text : ""+getLanguage("0000_close")+"",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],
				close : function() {
				}
			});
		}
		
		$('#taskStatistic-table').jqGrid("clearGridData");
		$("#taskStatistic-table").jqGrid('appendPostData', {"id" : parentId});
		$("#taskStatistic-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

		$("#courseTaskStaticDlg").dialog("open");

	}
	function openDetailFunc(param) {
		param = JSON.parse(param);
		param["url"] = "/mainFrame/trainWeb/Course/selectTaskProcessDetail";
		//打开人员该任务的详情页面
		openTaskProcessDetail(function (params) {
			
		},param)

	}
</script>


