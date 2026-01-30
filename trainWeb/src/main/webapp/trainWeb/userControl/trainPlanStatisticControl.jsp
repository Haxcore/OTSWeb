<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
<div id="trainPlanListDlg" class="tab-pane" >
	<div>
		<table id="trainPlanStatistic-table"></table>
		<div id="trainPlanStatistic-pager"></div>
	</div>
</div>


<script type="text/javascript" language="javascript">
	var g_OpenTrainPlanStatisticInner_isInit = false;

	function OpenTrainPlanStatisticInner(params) {
		var parentId = params.parentId;
		var impplanids= params.impplanids;


		if (!g_OpenTrainPlanStatisticInner_isInit) {
			g_OpenTrainPlanStatisticInner_isInit = true;
			$("#trainPlanStatistic-table")
					.jqGrid(
							{ //任务统计表格
								url : "/mainFrame/trainWeb/plan/queryActivePlanWarnReportByID",
								datatype : 'json',/* local不加载数据 xml/json加载数据 */
								mtype : 'post',
								height : 445,
								width : getClientWidth() - 320,
								forceFit: true,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','trainPlanActiveId','planName','cctype', 'ccname', 'ccid','isclose','isoverTime', 'stuno' ]),
									"idcolumn" : "id",
									"id" : parentId
								},
								colNames : [ 'ID', ''+getLanguage('auto_2416')+'', getLanguage('auto_652'),''+getLanguage('auto_2417')+'',''+getLanguage('auto_2418')+'/'+getLanguage('auto_2419')+'', 'ccid', ''+getLanguage('auto_2083')+'',''+getLanguage('auto_653')+'',''+getLanguage('auto_2420')+'' ],
								colModel : [
										{
											name : 'id',
											index : "id",
											hidden : true,
											sortType : "int",
											width : 0
										},
										{
											name : 'trainPlanActiveId',
											width : 100,sortable:false,
											formatter : function(cellvalue,
												options, rowObject) {
											if(IsNull(cellvalue) || cellvalue == "---"){
												return "---";
											}    	
											var Fun = "onclick=openTable(this)";
											return "<span class='linktext' " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " +cellvalue + " >"
													+ cellvalue + "</span>";
											
											},
										},{
											name : 'planName',
											width : 100,sortable:false,
										},{
											name : 'cctype',
											width : 80,
											sortable:false,
											formatter:'select',
											editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""}	
										}, {
											name : 'ccname',
											width : 100,sortable:false,
										}, {
											name : 'ccid',
											width : 100,
											hidden : true
										},{
											name : 'isclose',
											width : 100,
											formatter:'select',
											editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
										}, {
											name : 'isoverTime',
											width : 100,
											formatter:'select',
											editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
										}, 
										{
											name : 'stuno',
											width : 50,sortable:false,
										} ],
								viewrecords : true,
								shrinkToFit : false,
								pager : $("#trainPlanStatistic-pager"),
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								loadComplete : function() {

								}
							});
			$("#trainPlanStatistic-table").jqGrid('navGrid',
					"#trainPlanStatistic-pager", { //navbar options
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
			
			   $("#trainPlanListDlg").dialog({
	                autoOpen: false,
	            	width:getClientWidth()-200,
	                title: ""+getLanguage("auto_2427")+"",
	                modal: true,
	                appendTo: "form",
	                draggable: true,
	                resizeable: true,
	                //show: 'fade',
	                ////hide: 'fade',
	                buttons:
	                	[
	                        {
	                        	text:"<spring:message code='0000_ok'/>",
	                            "class": "btn btn-primary btn-minier",
	                            click: function () {
	                            	 $(this).dialog("close");
	                            }
	                        }
	                    ],/* 按钮 */
	                close: function () {

	                }
	            });

			 
		}
		
		$('#trainPlanStatistic-table').jqGrid("clearGridData");
		$("#trainPlanStatistic-table").jqGrid('appendPostData', {"id" : parentId,"impplans":impplanids});
		$("#trainPlanStatistic-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

		$("#trainPlanListDlg").dialog("open");

	}
</script>


