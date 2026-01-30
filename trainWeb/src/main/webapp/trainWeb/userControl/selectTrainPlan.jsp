<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<div id="selecteTrainPlanDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">

		<div class="col-md-4">
			<div class="row-fluid ">
				<label class="col-md-4 control-label no-padding-right"> <spring:message
						code="z_0119" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_project_sub"
						class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>

		<div class="col-md-4">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right"> <spring:message
						code="auto_978" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_plancode"
						class="col-md-12 needtime filter_cell" />
				</div>
			</div>
		</div>

		<div class="col-md-4">
			<div class="row-fluid ">
				<label class="col-md-4 control-label no-padding-right"> <spring:message
						code="auto_2414" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_planname"
						class="col-md-12 needtime filter_cell" />
				</div>
			</div>
		</div>
		</div>
		<div class="row-fluid container-fluid  form-horizontal " style="margin: 10px 0;">

		<div class="col-md-4">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right"> <spring:message
						code="z_0183" />
				</label>
				<div class="col-md-8">
					<select id="filter_planStyle" style="width: 100%">
						<option value="0" ><spring:message code="auto_652" /></option>
						<option value="1" selected="selected" ><spring:message code="z_0180" /></option>
					</select>
				</div>
			</div>
		</div>

		<div class="col-md-4 show_plan_item">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right"> <spring:message
						code="z_0120" />
				</label>
				<div class="col-md-8">
					<input type="text" id="filter_planItem_sub"
						class="col-md-12 filter_cell" />
				</div>
			</div>
		</div>

		<div class="col-md-4" style="float: right;">
			<div class="btn-group pull-right" style="padding-top: 5px;">
				<button type='button' class="btn btn-sm btn-primary "
					id="query_select">
					<spring:message code="0000_query" />
				</button>
				<button type='button' class="btn btn-sm btn-default "
					id="clear_select">
					<spring:message code="0000_clear" />
				</button>
			</div>
		</div>

	</div>
	<div class="row-fluid show_selectTrainPlanTable">
		<table id="selectTrainPlanTable"></table>
		<div id="selectTrainPlanTable_nav"></div>
	</div>
	<div class="row-fluid show_selectTrainImpPlanTableSub">
		<table id="selectTrainImpPlanTableSub"></table>
		<div id="selectTrainImpPlanTableSub_nav"></div>
	</div>

</div>
<script type="text/javascript" language="javascript">
	var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
	var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
	var g_trainCategory="0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
	var g_evluation="-1:;1:1;2:2;3:3";
	var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");

	var selectTrainPlanCallBack = null;
	var selectTrainPlanParam = null;
	var g_OpenselecteTrainPlanInner = false;
	var selectedRows =[]
	var selectedSubRows =[]


 	function OpenselecteTrainPlanInner(callBack,param) {

		selectTrainPlanCallBack = callBack;
		selectTrainPlanParam=param;
		selectedRows =param?.IDs;
		selectedSubRows =param?.subIDs;

console.log('selectedSubRows',param);

		
		if (!g_OpenselecteTrainPlanInner) {
			g_OpenselecteTrainPlanInner = true;
		
			$("#selectTrainPlanTable").jqGrid(
					{
						url : '/mainFrame/trainWeb/plan/queryActivePlanList',
						datatype : 'local',
						mtype : 'post',
						height : 500,
						width : 880,
						shrinkToFit: false,
						postData: { "querycolumn": JSON.stringify(['id','project','projectid','code','name', 'trainCategory','goal','mgrstate','impPlanNum','classification','classificationid','trainFlock','parentCode','evaluation', 'traintype', 'trainTearcher','teacherIds','lessonPre','start','end',
								  'studentnumber', 'hours','interOrExterTrain','cost', 'address','organizer','supervisor','supervisorid','remark','createTime'
								]), "idcolumn": "id" },  
						colNames : [  'id',getLanguage('z_0110'),'projectid',''+getLanguage('auto_2353')+'',''+getLanguage('auto_2354')+'',	getLanguage('z_0104'),''+getLanguage('3000_135')+'',getLanguage('auto_654'),getLanguage('z_0189'),getLanguage('z_0105'),'classificationid',''+getLanguage('auto_2355')+'',getLanguage('z_0112'),''+getLanguage('auto_2356')+'',''+getLanguage('auto_2358')+'',''+getLanguage('auto_2359')+'','teacherIds',''+getLanguage('auto_2360')+'',''+getLanguage('auto_2361')+'',''+getLanguage('auto_2362')+'',''+getLanguage('auto_2363')+'',''+getLanguage('auto_2364')+'('+getLanguage('auto_2365')+')',''+getLanguage('auto_1931')+'/'+getLanguage('auto_2366')+'',
							''+getLanguage('auto_2368')+'('+getLanguage('auto_2369')+')', ''+getLanguage('auto_2344')+'',getLanguage('z_0113'),""+getLanguage("auto_2367")+"","supervisorid",''+getLanguage('4000_44')+'',getLanguage("4000_05")],
						
						colModel : [
								{
									name : 'id',hidden:true,
									width : 100
								},
								{
									name : 'project',sortable:false,
									width : 100,
									classes: "tomit",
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
									name : 'code',
									width : 100
								},{
									name : 'name',
									width : 100,
									classes: "tomit"
								}, 
								
								{
									name : 'trainCategory',formatter: "select", editoptions: { value: g_trainCategory }, sortable:false,
									width : 100,
									classes: "tomit"
								},
								{
									name : 'goal',
									width : 100,
									classes: "tomit"
								}, {
									name : 'mgrstate',formatter: "select", editoptions: { value: g_state }, sortable:false,
									width : 100,
									classes: "tomit"
								},{
									name:'impPlanNum',
									width : 150,
								},
								{
									name : 'classification',sortable:false,
									width : 100,
									classes: "tomit"
								},
								{
									name : 'classificationid',sortable:false,
									width : 100,hidden:true,
									classes: "tomit"
								},
								
								{
									name : 'trainFlock',
									width : 100
								},{
									name : 'parentCode',
									width : 150
								},
								{
									name : 'evaluation',formatter: "select", editoptions: { value: g_evluation }, 
									width : 100
								},
								{
									name : 'traintype',formatter: "select", editoptions: { value: g_tyep }, 
									width : 100
									},
									
									{
										name : 'trainTearcher',sortable:false,
										width : 100
									}, {
										name:'teacherIds',hidden:true,
										width : 100,
									},{
										name : 'lessonPre',
										width : 100
									},{
										name : 'start',
										width : 150
									} , 
									{
										name : 'end',
										width : 150
									}, 
									{
										name : 'studentnumber',
										width : 100
									} , 
									{
										name : 'hours',
										width : 100
									}, {
										name : 'interOrExterTrain',formatter: "select", editoptions: { value: g_train }, 
										width : 100
									},
									{
										name : 'cost',
										width : 100
									} , 
									{
										name : 'address',
										width : 100,
										classes: "tomit"
									},{
									name : 'organizer',
									width : 100
									},
									{
										name : 'supervisor',sortable:false,
										width : 100,
										classes: "tomit"
									},{
										name : 'supervisorid',hidden:true,
										width : 100,
										classes: "tomit"
									},
									{
										name : 'remark',
										width : 100,
										classes: "tomit"
									},
									{
										name : 'createTime',
										width : 200,
										classes: "tomit"
									}
																			
									],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectTrainPlanTable_nav"),
						multiselect :true,// param?param.multiselect == true:false,
						sortname:"createTime",
						sortorder:'desc',
						ondblClickRow : function(rowid, irow, iCol, e) {
							selectTrainPlanOK();
						},
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
						gridComplete: function () {						
							Merger("selectTrainPlanTable", 'projectid');
							if(selectedRows && selectedRows.length){
								$.each(selectedRows, function (index, value) {
									$('#selectTrainPlanTable').jqGrid('setSelection', value,false);
								});
							}
											             
						}
					});
			$("#selectTrainPlanTable").jqGrid('navGrid',
					"#selectTrainPlanTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			
			$("#selectTrainImpPlanTableSub").jqGrid(
				{

					url: '/mainFrame/trainWeb/plan/queryActiveImplementPlanList',
					datatype: 'local',
					mtype: 'post',
					height : 500,
					width : 880,
					shrinkToFit: false,
					postData: {
						"querycolumn": JSON.stringify([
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
							'name',
							'trainTearcher',
							'teacherIds',
							'createTime'

						]), "idcolumn": "id"
					},

					colNames: [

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
						'name',
						'trainTearcher',
						'teacherIds',
						getLanguage('4000_05'),
					],
					colModel: [

						{
							name: 'id',
							editable: true,
							hidden: true,
						},
						{
							name: 'project',
							editable: true,
							width: 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'project' + rowId + "\'"
							},
						},
						{
							name: 'projectid',
							editable: true,
							hidden: true,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'projectid' + rowId + "\'"
							},
						},
						{
							name: 'plan',
							editable: true,
							width: 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'plan' + rowId + "\'"
							},
						},
						{
							name: 'planid',
							editable: true,
							hidden: true,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'planid' + rowId + "\'"
							},
						},
						{
							name: 'planCode',
							editable: true,
							width: 150,
							cellattr: function (rowId, tv, rawObject, cm, rdata) {
								//合并单元格
								return 'id=\'planCode' + rowId + "\'"
							},
						},
						{
							name: 'item',
							editable: true,
							width: 150
						}, {
							name: 'mgrstate', formatter: "select", editoptions: { value: g_state }, sortable: false,
							width: 100,
						},
						{
							name: 'implementer',
							editable: true,
							width: 150,
							sortable: false,
						},
						{
							name: 'implementerids',
							editable: true,
							hidden: true,
						},
						{
							name: 'trainee',
							editable: true,
							width: 150,
							sortable: false,
						},
						{
							name: 'traineeids',
							editable: true,
							hidden: true,
						},
						{
							name: 'traineedep',
							editable: true,
							width: 150,
							sortable: false,
						},
						{
							name: 'traineedepids',
							editable: true,
							hidden: true,
						},
						{
							name: 'schedule',
							editable: true,
							width: 150
						},
						{
							name: 'remark',
							editable: true,
							width: 200
						},
						{
							name: 'name',
							hidden: true,
						},{
							name: 'trainTearcher',
							hidden: true,
						},{
							name: 'teacherIds',
							hidden: true,
						},
						{
							name: 'createTime',
							editable: true,
							width: 200
						},
					],
					viewrecords: true,
					rowNum: 30,
					rowList: [30, 50, 100],
					pager: $("#selectTrainImpPlanTableSub_nav"),
					multiselect: true,//param?param.multiselect === true :false,
					sortname: "createTime",
					sortorder: 'desc',
					ondblClickRow: function (rowid, irow, iCol, e) {
						selectTrainImpPlanOKSub();
					},
					loadComplete: function () {
						var table = this;
						setTimeout(function () {
							updatePagerIcons(table);
						}, 0);
					},
					gridComplete: function () {
						Merger("selectTrainImpPlanTableSub", 'planid');
						//MergerOne('selectTrainImpPlanTableSub');
						if(selectedSubRows && selectedSubRows.length){
							$.each(selectedSubRows, function (index, value) {
								$('#selectTrainImpPlanTableSub').jqGrid('setSelection', value,false);
							});
						}
					}
				});
			$("#selectTrainImpPlanTableSub").jqGrid('navGrid',
				"#selectTrainImpPlanTableSub_nav", { //navbar options
				edit: false,
				add: false,
				search: false,
				del: false,
				refresh: true,
				refreshicon: 'ace-icon fa fa-refresh green'
			});
			
			
			$("#selecteTrainPlanDlg").dialog({
				autoOpen : false,
				width : 'auto',
				title : getLanguage("auto_652")+'-'+getLanguage('z_0468')+'',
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
						if ($("#selecteTrainPlanDlg #filter_planStyle").val() === "0") {
							selectTrainPlanOK();
					   }else{
							selectTrainImpPlanOKSub();
					   }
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

		$("#selecteTrainPlanDlg .filter_cell").val("");


		if(selectTrainPlanParam && selectTrainPlanParam.tablePlanType == "plan"){//impPlan:拆解计划，plan:培训计划
			$("#selecteTrainPlanDlg #filter_planStyle").val("0");
			//设置为培训计划则下拉框不可选择
			$("#selecteTrainPlanDlg #filter_planStyle").attr("disabled", "disabled");
		}else{
			$("#selecteTrainPlanDlg #filter_planStyle").val("1");
			$("#selecteTrainPlanDlg #filter_planStyle").removeAttr("disabled");
		}

		setJqgridSelection("selecteTrainPlanDlg","selectTrainPlanTable",param);	 	
		setJqgridSelection("selecteTrainPlanDlg","selectTrainImpPlanTableSub",param);	 	

		

		$("#selectTrainPlanTable").jqGrid("clearGridData");
		$("#selectTrainImpPlanTableSub").jqGrid("clearGridData");
		changePlanStyle();
		reload();
		$("#selecteTrainPlanDlg").dialog("open");
		return false;
	}

	$("#selecteTrainPlanDlg #query_select").click(function(){ 
		reload();
	})
	 
	$("#selecteTrainPlanDlg #clear_select").click(function(){  	 

	   $("#selecteTrainPlanDlg .filter_cell").val("");

	   //没有设置表格的固定类型，点击清空时下拉框才可以恢复
	   if( !selectTrainPlanParam || selectTrainPlanParam.tablePlanType !== "plan"){
		   $("#selecteTrainPlanDlg #filter_planStyle").val("1");
	   }
	   changePlanStyle();
    })
	

	$("#selecteTrainPlanDlg #filter_planStyle").change(function(){
		changePlanStyle();
	});


	var planTitle=getLanguage("auto_652")+'-'+getLanguage('z_0468');
	var iplanTitle=getLanguage('z_0180')+"-"+getLanguage("z_0120");

	function changePlanStyle() {

		$("#selecteTrainPlanDlg #filter_planItem_sub").val("");

		if ($("#selecteTrainPlanDlg #filter_planStyle").val() == "1") {
			$("#selecteTrainPlanDlg .show_plan_item").show();
			$("#selecteTrainPlanDlg").dialog("option", "title",	iplanTitle);

		} else {
			$("#selecteTrainPlanDlg .show_plan_item").hide();
			$("#selecteTrainPlanDlg").dialog("option", "title",	planTitle);


		}

	}


	function selectTrainPlanOK() {
		if(selectTrainPlanParam&&selectTrainPlanParam.multiselect == true){
			var ids=$("#selectTrainPlanTable").jqGrid('getGridParam', 'selarrrow');
			var rows=[];
			if(ids!= null&&ids.length>0){
				for(var i=ids.length-1;i>=0;i--){		
					//debugger;
					var v=ids[i];
					var rowData = $("#selectTrainPlanTable").jqGrid('getRowData',v);
					rows.push(rowData);
				};	
			}
			selectTrainPlanCallBack(rows);

			if(selectedRows && selectedRows.length){
				$.each(selectedRows, function (index, value) {
					$('#selectTrainPlanTable').jqGrid('setSelection', value,false);
				});
			}
		}else{
			var $jqgrid = $("#selectTrainPlanTable");
			var id = $jqgrid.jqGrid('getGridParam', 'selrow');
			if (id != null) {
				selectTrainPlanCallBack($jqgrid.jqGrid('getRowData', id));
			}
		}
		$("#selecteTrainPlanDlg").dialog("close");
	}

	function selectTrainImpPlanOKSub() {
		if(selectTrainPlanParam&&selectTrainPlanParam.multiselect == true){
			var ids=$("#selectTrainImpPlanTableSub").jqGrid('getGridParam', 'selarrrow');
			var rows=[];
			if(ids!= null&&ids.length>0){
				for(var i=ids.length-1;i>=0;i--){		
					//debugger;
					var v=ids[i];
					var rowData = $("#selectTrainImpPlanTableSub").jqGrid('getRowData',v);
					rows.push(rowData);
				};	
			}
			selectTrainPlanCallBack(rows);

			if(selectedSubRows && selectedSubRows.length){
				$.each(selectedSubRows, function (index, value) {
					$('#selectTrainImpPlanTableSub').jqGrid('setSelection', value,false);
				});
			}


		}else{
			var $jqgrid = $("#selectTrainImpPlanTableSub");
			var id = $jqgrid.jqGrid('getGridParam', 'selrow');
			if (id != null) {
				selectTrainPlanCallBack($jqgrid.jqGrid('getRowData', id));
			}
		}
		
		$("#selecteTrainPlanDlg").dialog("close");
	}


	function reload() {

		if ($("#selecteTrainPlanDlg #filter_planStyle").val() === "0") {
			$("#selecteTrainPlanDlg .show_selectTrainPlanTable").show();
			$("#selecteTrainPlanDlg .show_selectTrainImpPlanTableSub").hide();
			var param = {
				"code": $("#selecteTrainPlanDlg #filter_plancode").val(),
				"name": $("#selecteTrainPlanDlg #filter_planname").val(),
				'parentId': "",
				'project': $("#selecteTrainPlanDlg #filter_project_sub").val(),
				'item': $("#selecteTrainPlanDlg #filter_planItem_sub").val(),
				...selectTrainPlanParam,
			};
			$('#selecteTrainPlanDlg #selectTrainPlanTable').jqGrid("clearGridData");
			$("#selecteTrainPlanDlg #selectTrainPlanTable").jqGrid('appendPostData', param);
			$("#selecteTrainPlanDlg #selectTrainPlanTable").jqGrid('setGridParam', {
				datatype: 'json'
			}).trigger('reloadGrid');
		} else {
			$("#selecteTrainPlanDlg .show_selectTrainPlanTable").hide();
			$("#selecteTrainPlanDlg .show_selectTrainImpPlanTableSub").show();

			var param = {
				"project": $("#selecteTrainPlanDlg #filter_project_sub").val(),
				"code": $("#selecteTrainPlanDlg #filter_plancode").val(),
				"name": $("#selecteTrainPlanDlg #filter_planname").val(),
				"item": $("#selecteTrainPlanDlg #filter_planItem_sub").val(),
				...selectTrainPlanParam,
			};
			$('#selecteTrainPlanDlg #selectTrainImpPlanTableSub').jqGrid("clearGridData");
			$("#selecteTrainPlanDlg #selectTrainImpPlanTableSub").jqGrid('appendPostData', param);
			$("#selecteTrainPlanDlg #selectTrainImpPlanTableSub").jqGrid('setGridParam', {
				datatype: 'json'
			}).trigger('reloadGrid');

		}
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
</script>
