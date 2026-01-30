<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="trainclassTaskListDlg" class="tab-pane" >
	<div>
		<table id="taskClassStatistic-table"></table>
		<div id="taskClassStatistic-pager"></div>
	</div>
</div>


<script type="text/javascript" language="javascript">
	var g_OpenTrainClasstaskClassStatisticInner_isInit = false;

	var colNames="<p><span>"+getLanguage("auto_2075")+"<span><span class='legend-icon finish'>"+getLanguage("auto_2076")+"</span><span class='legend-icon progress'>"+getLanguage("auto_2077")+"</span><span class='legend-icon notstart'>"+getLanguage("auto_1202")+"</span></p>"
		
	function OpenTrainClassTaskStatisticInner(param) {
		var parentId = param;
		if (!g_OpenTrainClasstaskClassStatisticInner_isInit) {
			g_OpenTrainClasstaskClassStatisticInner_isInit = true;
			$("#taskClassStatistic-table").jqGrid({ //任务统计表格
				url : "/mainFrame/trainWeb/TrainClass/getTaskStatistic",
				datatype : 'json',/* local不加载数据 xml/json加载数据 */
				mtype : 'post',
				width : getContentWidth()-320,
				height: 445,
				postData : {
					"querycolumn" : JSON.stringify([ 'id','task','process','competeRate',"oper"]),
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',""+getLanguage("auto_1671")+"",colNames,""+getLanguage("auto_2079")+"%",""+getLanguage("4000_07")+""],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int",
							width : 0
						},{
							name:"task",
							width: "100"
						},{
							name:"process",
							formatter : function(cellvalue,options, rowObject) {
		
								var process=cellvalue+'%';
								var className = "task_start"; 
								if(cellvalue > 0 && cellvalue < 100){
									className ="task_processing"
								}else if(cellvalue === 100){
									className ="task_end";
								}
								return	'<div class="el-progress is-success el-popover__reference"><div class="el-progress-bar"><div class="el-progress-bar__outer" style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third '+ className +'" style="width:'+process+'"></div></div></div></div>';
								
								}
							
						},{
							name:"competeRate",
							width: 100,
						},{
							name:"oper",
							width: 100,
							formatter : function(cellvalue,options, rowObject) {
								var paramObject={};
								for(var i=0;i<rowObject.length;i++){
									paramObject[i]=rowObject[i];
								}
								var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
								return	"<div type='button'  class='btn btn-primary btn-sm' onclick=\"openTrainClassDetailFunc('"+paramObject+"')\" >"+getLanguage("auto_655")+"</div>";
								
								}
						}],
				viewrecords : true,
				 
				pager : $("#taskClassStatistic-pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete : function() {
				 
				}
			});
			$("#taskClassStatistic-table").jqGrid('navGrid',
					"#taskClassStatistic-pager", { //navbar options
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

			$("#trainclassTaskListDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : getClientWidth() - 300,
				height: 670,
				modal : true,
				title : ""+getLanguage("auto_2470")+"",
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
		
		$('#taskClassStatistic-table').jqGrid("clearGridData");
		$("#taskClassStatistic-table").jqGrid('appendPostData', {"id" : parentId});
		$("#taskClassStatistic-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

		$("#trainclassTaskListDlg").dialog("open");

	}
	function openTrainClassDetailFunc(param) {
		param=JSON.parse(param);
		param["url"]="/mainFrame/trainWeb/trainClass/selectTaskProcessDetail";
		//打开人员该任务的详情页面
		openTaskProcessDetail(function (params) {
			
		},param)
	}
</script>


