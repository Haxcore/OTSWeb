<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="selecteTrainImpPlanDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">
	
	
		<div class="col-md-4">
			<div class="row-fluid ">
				<label class="col-md-4 control-label no-padding-right">
					<spring:message code="z_0119" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_project" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
	
		<div class="col-md-4">
			<div class="row-fluid ">
				<label class="col-md-4 control-label no-padding-right">
					<spring:message code="z_0118" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
		<div class="col-md-4">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right">
					<spring:message code="auto_2353" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_code" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
	</div>
	<div class="row-fluid container-fluid  form-horizontal " style="margin: 10px 0;">
		<div class="col-md-4">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right">
					<spring:message code="z_0120" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_planItem" class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>
	
		<div class="col-md-4" style="float: right;">
	
			<div class="btn-group pull-right">
				<button class="btn btn-primary " type='button' id="plan_query_select">
					<spring:message code="0000_query" />
				</button>
				<button class="btn btn-default " type='button' id="plan_clear_select">
					<spring:message code="0000_clear" />
				</button>
			</div>
		</div>
	
	
	</div>
 
	<div class="row-fluid">
		<table id="selectTrainImpPlanTable"></table>
		<div id="selectTrainImpPlanTable_nav"></div>
	</div>
</div>
<script type="text/javascript" language="javascript">
	 
	 var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");

	var selectTrainImpPlanCallBack = null;
	var selectTrainImpPlanParam = null;
	var g_OpenselecteTrainImpPlanInner = false;
	var selectedSubRows =[]

	function OpenselecteTrainImpPlanInner(callBack,param) {

		selectTrainImpPlanCallBack = callBack;
		selectTrainImpPlanParam=param;
		selectedSubRows =param?.subIDs;

		if (!g_OpenselecteTrainImpPlanInner) {
			g_OpenselecteTrainImpPlanInner = true;


			$("#selectTrainImpPlanTable").jqGrid(
					{

						url : '/mainFrame/trainWeb/plan/queryActiveImplementPlanList',
						datatype : 'local',
						mtype : 'post',
						height : 400,
						width : getContentWidth()/1.5 - 30,
						shrinkToFit: true,
						postData: { "querycolumn": JSON.stringify([
							'id',
							'project',
							'projectid',
							'plan',
							'planid',
							'planCode',
							'item',
							'mgrstate',
							'implementer',
							'implementerids',
							'trainee',
							'traineeids',
							'traineedep',
							'traineedepids',
							'schedule',
							'remark',
							'createTime'

						]), "idcolumn": "id" }, 
					  
						colNames : [ 

							'id',
							getLanguage("z_0119"),
							'projectid',
							getLanguage("z_0118"),
							'planid',
							getLanguage('auto_2353'),
							getLanguage("z_0120"),
							getLanguage('auto_654'),
							getLanguage("z_0121"),
							'implementerids',
							getLanguage('z_0122'),
							'traineeids',
							getLanguage('z_0284'),
							'traineedepids',
							getLanguage('z_0123'),
							getLanguage('4000_44'),
							getLanguage('4000_05')
							],
					colModel : [

						{
							name : 'id',
							editable:true,  
							hidden:true,
						},
						{
							name : 'project',
							editable:true,  
							width : 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'project' + rowId + "\'"
							},
					},
						{
							name : 'projectid',
							editable:true,  
							hidden:true,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'projectid' + rowId + "\'"
							},
						},
						{
							name : 'plan',
							editable:true,  
							width : 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'plan' + rowId + "\'"
							},
						},
						{
							name : 'planid',
							editable:true,  
							hidden:true,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'planid' + rowId + "\'"
							},
						},
						{
							name : 'planCode',
							editable:true,  
							width : 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'planCode' + rowId + "\'"
							},
						},
						{
							name : 'item',
							editable:true,  
							width : 150
						},{
							name : 'mgrstate',formatter: "select", editoptions: { value: g_state }, sortable:false,
							width : 100,
						},
						{
							name : 'implementer',
							editable:true,  
							width : 150,
							sortable: false,
						},
						{
							name : 'implementerids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'trainee',
							editable:true,  
							width : 150,
							sortable: false,
						},
						{
							name : 'traineeids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'traineedep',
							editable:true,  
							width : 150,
							sortable: false,
						},
						{
							name : 'traineedepids', 
							editable:true,  
							hidden:true,
						},
						{
							name : 'schedule',
							editable:true,  
							width : 150
						},
						{
							name : 'remark',
							editable:true,  
							width : 200
						},		
						{
							name : 'createTime',
							editable:true,  
							width : 200
						},											
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectTrainImpPlanTable_nav"),
						multiselect : param?param.multiselect  == true :false,
						sortname:"createTime",
						sortorder:'desc',
						ondblClickRow : function(rowid, irow, iCol, e) {
							selectTrainImpPlanOK();
						},
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
						gridComplete: function () {						
							Merger("selectTrainImpPlanTable", 'planid');	
							MergerOne('selectTrainImpPlanTable');
							if(selectedSubRows && selectedSubRows.length){
								$.each(selectedSubRows, function (index, value) {
									$('#selectTrainImpPlanTable').jqGrid('setSelection', value,false);
								});
							}
						}
					});
			$("#selectTrainImpPlanTable").jqGrid('navGrid',
					"#selectTrainImpPlanTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			$("#selecteTrainImpPlanDlg").dialog({
				autoOpen : false,
				// width : getContentWidth()/1.5,
				width : 'auto',
				title : getLanguage('z_0180')+"-"+getLanguage("z_0120"),
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				//show: 'fade',
				////hide: 'fade',
				buttons : [ {
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						selectTrainImpPlanOK();
					}
				}, {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],
				close : function() {
				}
			});
		}

		setJqgridSelection("selecteTrainImpPlanDlg","selectTrainImpPlanTable",param);	

 		$("#selectTrainImpPlanTable .filter_cell").val("");
		$("#selectTrainImpPlanTable").jqGrid("clearGridData");
		impPlanReload();
		$("#selecteTrainImpPlanDlg").dialog("open");
		return false;
	}

	$("#selecteTrainImpPlanDlg #plan_query_select").click(function(){ 
		impPlanReload();
	})
	 
	$("#selecteTrainImpPlanDlg #plan_clear_select").click(function(){  	 
       $("#selecteTrainImpPlanDlg .filter_cell").val("");
    })
	
	function selectTrainImpPlanOK() {


		if (selectTrainImpPlanParam && selectTrainImpPlanParam.multiselect == true) {//多选
			var ids = $("#selectTrainImpPlanTable").jqGrid('getGridParam', 'selarrrow');
			var rows = [];
			if (ids != null && ids.length > 0) {

				for (var i = ids.length - 1; i >= 0; i--) {
 					var v = ids[i];
					var rowData = $("#selectTrainImpPlanTable").jqGrid('getRowData', v);
					rows.push(rowData);
				};
			}
			selectTrainImpPlanCallBack(rows);
			
			if(selectedSubRows && selectedSubRows.length){
				$.each(selectedSubRows, function (index, value) {
					$('#selectTrainImpPlanTable').jqGrid('setSelection', value,false);
				});
			}

		} else {//单选
			var $jqgrid = $("#selectTrainImpPlanTable");
			var id = $jqgrid.jqGrid('getGridParam', 'selrow');
			if (id != null) {
				selectTrainImpPlanCallBack($jqgrid.jqGrid('getRowData', id));
			}
		}


		
		$("#selecteTrainImpPlanDlg").dialog("close");
	}

	function impPlanReload() {
		var param = {
			"project":$("#filter_project").val(),
			"code" : $("#filter_code").val(),
			"name" : $("#filter_name").val(),
			"item" : $("#filter_planItem").val(),
			...selectTrainImpPlanParam,
		};
		$('#selectTrainImpPlanTable').jqGrid("clearGridData");
		$("#selectTrainImpPlanTable").jqGrid('appendPostData', param);
		$("#selectTrainImpPlanTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}

	//合并单元格
	function Merger(gridName, CellName) {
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
					// $("#" + gridName + "").setCell(showIds[j], 'project', '', { display: 'none' });
					// $("#" + gridName + "").setCell(showIds[j], 'projectid', '', { display: 'none' });
					
					$("#" + gridName + "").setCell(showIds[j], 'plan', '', { display: 'none' });
					$("#" + gridName + "").setCell(showIds[j], 'planid', '', { display: 'none' });
					$("#" + gridName + "").setCell(showIds[j], 'planCode', '', { display: 'none' });
					
				} else {
					// rowSpanTaxCount = 1;
					break;
				}
				
				// $("#project" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				// $("#projectid" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				$("#plan" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				$("#planid" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				$("#planCode" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
				
			}			
			i+=rowSpanTaxCount;
		}
	}
	
	//合并第一个单元格
	function MergerOne(gridName) {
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
				if (before["projectid"] == end["projectid"] && end["projectid"] !== '') {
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


			i += rowSpanTaxCount;
		}
	}
</script>
