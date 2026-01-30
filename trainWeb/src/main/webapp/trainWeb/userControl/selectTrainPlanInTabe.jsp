<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
<div id="selectTrainPlanInTableDlg" style="overflow: hidden;" class="row-fluid">
<div class="container-fluid  form-horizontal " style="margin-bottom:5px">

	<div class="row-fluid form-group">
		<div class="col-md-3">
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
					<spring:message code="auto_1200" />:
				</label>

				<div class="col-md-8">
					<input type="text" id="table_filter_tableid" class="col-md-12 filter_cell" />
				</div>

			</div>

		</div>

		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-5 control-label no-padding-right">
					<spring:message code="auto_1515" />:
				</label>

				<div class="col-md-7">
					<input type="text" id="table_filter_tableinitstart" placeholder="yyyy-MM-dd"
						class="col-md-12 needtime filter_cell" />
				</div>

			</div>

		</div>
		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-5 control-label no-padding-right">
					<spring:message code="auto_1516" />:
				</label>

				<div class="col-md-7">
					<input type="text" id="table_filter_tableinitend" placeholder="yyyy-MM-dd"
						class="col-md-12 needtime filter_cell" />
				</div>

			</div>

		</div>
	</div>
	<div class="row-fluid form-group">	 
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
		<div class="col-md-9 " style="padding-right: 24px;" >
			<div class="btn-group pull-right">
				<button type='button' class="btn btn-sm btn-primary " id="query_selectTrainPlanInTable">
					<spring:message code="0000_query" />
				</button>
				<button type='button' class="btn btn-sm btn-default " id="clear_selectTrainPlanInTable">
					<spring:message code="0000_clear" />
				</button>
			</div>
		</div>
	</div>


</div>
<div class="row-fluid" >
	<table id="selectTrainPlanInTableTable" ></table>
	<div id="selectTrainPlanInTableTable_nav"></div>
</div>

</div>

<script type="text/javascript" language="javascript">

$('.needtime').datepicker({
			language : getDatepickerLanguageType(),
			autoclose : true,
			todayHighlight : true,
			format : "yyyy-mm-dd"
		})


var selectTrainPlanInTableDlgCallBack = null;
var selectTrainPlanInTableDlgParams = null;
var g_OpenselectTrainPlanInTableInner = false;

function openselectTrainPlanInTableInner(callBack,params) {

	selectTrainPlanInTableDlgCallBack = callBack;
	selectTrainPlanInTableDlgParams=params;


	if (!g_OpenselectTrainPlanInTableInner) {
		g_OpenselectTrainPlanInTableInner = true;

		$("#selectTrainPlanInTableTable")
		.jqGrid(
				{
					url : '/mainFrame/trainWeb/plan/queryTrainPlanListInTable',
					datatype : 'local',
					mtype : 'post',
					height : 250,
					width:'auto',
					  postData: { "querycolumn": JSON.stringify(['trainPlanId','trainPlanName','id','statecode','state',   'name', 'departmentname', 'inittime']), "idcolumn": "id" },
		                colNames: ['trainPlanId',getLanguage('z_0119'),getLanguage('auto_1520'),'statecode',''+getLanguage('4000_28')+'',  ''+getLanguage('auto_1517')+'', ''+getLanguage('auto_1521')+'', ''+getLanguage('auto_1522')+''],
		                colModel: [
							{ name: 'trainPlanId', width: 60, editable: true, hidden: true },
							{ name: 'trainPlanName', width: 60 },						
		                    {
								name: 'id', width: 100, formatter: function (cellvalue, options, rowObject) {
									var Fun = "onclick=openTable(this,reloadjqgrid)";
									return "<span callback='reloadjqgrid' class='linktext' " + Fun + "   type='ApplyTrainPlanTable' tableid= " + options.rowId + " >" + cellvalue + "</span>";
								}, editable: true
							},	

							{ name: 'statecode', width: 60, editable: true, hidden: true },
							{ name: 'state', width: 60, editable: true },

							{ name: 'name', width: 50, editable: true, sortable: true,sortable: false  },
							{ name: 'departmentname', width: 60, editable: true, sortable: false },



							{ name: 'inittime',  editable: true }

		                ],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectTrainPlanInTableTable_nav"),
						multiselect :  params?params.multiselect == true:false,
						sortname: "inittime",
						sortorder: 'desc',
						ondblClickRow : function(rowid, irow, iCol, e) {
							selectTrainPlanInTableOK();
						},
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
				});


		$("#selectTrainPlanInTableTable").jqGrid('navGrid', "#selectTrainPlanInTableTable_nav", {
			edit: false,
			del: false,
			add: false,
			search: false,
			refresh: true,
			refreshicon: 'ace-icon fa fa-refresh green'
		});
		$("#selectTrainPlanInTableDlg").dialog({
			autoOpen: false,
			// width : getClientWidth()/1.5,
			width : 'auto',
			title: getLanguage("z_0124"),
			modal: true,
			appendTo: "form",
			draggable: true,
			resizeable: true,
			//show: 'fade',
			////hide: 'fade',
			buttons:
				[
					{
						text: "<spring:message code='0000_ok'/>",
						"class": "btn btn-primary btn-minier",
						click: function () {
							selectTrainPlanInTableOK();
						}
					},/*button确定  */
					{
						text: "<spring:message code='0000_cancle'/>",
						"class": "btn btn-default btn-minier",
						click: function () {
							$(this).dialog("close");
						}
					}
				],/* 按钮 */
			close: function () {

			}
		});
	}
	selectTrainPlanInTableDlg_select();
	setJqgridSelection("selectTrainPlanInTableDlg","selectTrainPlanInTableTable",params);
	$("#selectTrainPlanInTableDlg").dialog("open");
	return false;
}
$("#query_selectTrainPlanInTable").click(function () {
	selectTrainPlanInTableDlg_select();
})
$("#clear_selectTrainPlanInTable").click(function () {

	$("#selectTrainPlanInTableDlg .filter_cell").val("");

})
function selectTrainPlanInTableOK() {  //将选择的行打包json数组输出


	if (selectTrainPlanInTableDlgParams && selectTrainPlanInTableDlgParams.multiselect == true) {//多选
		var ids = $("#selectTrainPlanInTableTable").jqGrid('getGridParam', 'selarrrow');
		var rows = [];
		if (ids != null && ids.length > 0) {

			for (var i = ids.length - 1; i >= 0; i--) {
				var v = ids[i];
				var rowData = $("#selectTrainPlanInTableTable").jqGrid('getRowData', v);
				rows.push(rowData);
			};
		}
		selectTrainPlanInTableDlgCallBack(rows);
		

	} else {//单选
		var $jqgrid = $("#selectTrainPlanInTableTable");
		var id = $jqgrid.jqGrid('getGridParam', 'selrow');

		if (id != null) {


			selectTrainPlanInTableDlgCallBack($jqgrid.jqGrid('getRowData', id));
		}
	}

	$("#selectTrainPlanInTableDlg").dialog("close");
}
function selectTrainPlanInTableDlg_select() {

	var param = {
		"planName":$("#table_filter_planName").val(),
		"creater": $("#table_filter_initemploee").val(),
		"table_filter_tableid": $("#table_filter_tableid").val(),
		"table_filter_tableinitstart": $("#table_filter_tableinitstart").val(),
		"table_filter_tableinitend": $("#table_filter_tableinitend").val(),
	};
 
	$('#selectTrainPlanInTableTable').jqGrid("clearGridData");
	$("#selectTrainPlanInTableTable").jqGrid('appendPostData', param);
	$("#selectTrainPlanInTableTable").jqGrid('setGridParam', {
		datatype: 'json'
	}).trigger('reloadGrid');

}
</script>