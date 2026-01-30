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
<div id="selecteClassInTrainPlanDlg" class="row-fluid">

	<div class="row-fluid container-fluid  form-horizontal ">
		<div class="row-fluid  form-group">

			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message
							code="auto_1520" />:
					</label>
					<div class="col-md-8">
						<input type="text" id="filter_tableid"
							class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>

			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message
							code="auto_2467" />:
					</label>
					<div class="col-md-8">
						<input type="text" id="filter_classname" 
							class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>
			<div class="col-md-4" >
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
			</div>

			

		</div>
		<div class="row-fluid  form-group">

			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code="4000_06"/>:
					</label>
					<div class="col-md-8">
						<select id="filter_state" style="margin-bottom:5px;width: 100%;">

							<option value="-1"><spring:message code="4000_08" /></option>
							<option value="1"><spring:message code="4000_09"/></option>
							<option value="0"><spring:message code="4000_10"/></option>

						</select>
					</div>
				</div>
			</div>

			<div class="col-md-4" style="float: right;">
				<div class="btn-group pull-right">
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

		

	</div>
	<div class="row-fluid">
		<table id="selectClassInTrainPlanTable"></table>
		<div id="selectClassInTrainPlanTable_nav"></div>
	</div>
</div>
<script type="text/javascript" language="javascript">
 
	var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");

	var selectClassInTrainPlanCallBack = null;
	var selectClassInTrainPlanParam = null;
	var g_OpenSelecteClassInTrainPlanInner = false;
	function openSelecteClassInTrainPlanInner(callBack,param) {

		selectClassInTrainPlanCallBack = callBack;
		selectClassInTrainPlanParam=param;
		if (!g_OpenSelecteClassInTrainPlanInner) {
			g_OpenSelecteClassInTrainPlanInner = true;
			$("#selectClassInTrainPlanTable").jqGrid(
					{
						url : '/mainFrame/trainWeb/plan/queryTargetsInPlan',
						datatype : 'local',
						mtype : 'post',
						height : getContentHeight() - 200,
						width : getContentWidth() - 320,
						shrinkToFit: false,
						postData: { "querycolumn": JSON.stringify(['id','trainPlanActiveId','code','ccname','isclose','stuno','state', 'option']), "idcolumn": "id" },  
						colNames : [  
							'id',
							getLanguage('auto_2415'),
							getLanguage('auto_638'),
							getLanguage('auto_2467'),
							getLanguage('auto_2083'),
							getLanguage('auto_2420'),
							getLanguage('4000_06'),
							getLanguage('4000_07'),
						],
						
						colModel : [
								{
									name : 'id',hidden:true,
									width : 100
								},
								{
									name : 'trainPlanActiveId',sortable:false,
									width : 150,
									classes: "tomit",
									formatter : function(cellvalue,	options, rowObject) {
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
									name: 'code',
									width : 100,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'code' + rowId + "\'"
									}
							 
								},{
									name: 'ccname',
									width : 100,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'ccname' + rowId + "\'"
									}
							 
								}, {
									name : 'isclose',
									width : 100,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
									cellattr: function(rowId, tv, rawObject, cm, rdata){
										//合并单元格
											return 'id=\'isclose' + rowId + "\'"
									}
								}, {
									name : 'stuno',
									width : 50,sortable:false,
								}, {
									name : 'state',
									width : 100,
								}, {
									name : 'option',
									sortable:false,
									width : 250,
								},
																			
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectClassInTrainPlanTable_nav"),
						multiselect : false,
						sortname:"trainPlanActiveId",
						sortorder:'desc',
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
						gridComplete: function () {						
							Merger("selectClassInTrainPlanTable", 'trainPlanActiveId');	
							
							
							// 设置操作
							$jqgrid=$("#selectClassInTrainPlanTable");
							var ids = $jqgrid.jqGrid('getDataIDs');   
							$.each(ids, function (index, value) {
								var rowdata = $jqgrid.jqGrid('getRowData', value);

								var publishOrStopClassDlg = "onclick=publishOrStopClassDlg(this)";
								var taskProcessFuncClassDlg="onclick=taskProcessFuncClassDlg(this)";
												
 								var optionContent='<div class="btn-group" >' 
									+ "<button  class='btn btn-primary btn-sm' type='button'   " + publishOrStopClassDlg + "   rowid= '" + rowdata.id + "'  >"+  ((rowdata.state == "0" || rowdata.state ==getLanguage("4000_10"))  ? getLanguage("z_0054") : getLanguage("auto_2100"))  +"</button>"										
									+ "<button   type='button' class='btn btn-primary btn-sm'   " + taskProcessFuncClassDlg + " rowid= '" + rowdata.id + "' > "+getLanguage("auto_2200")+"</button>"
								+"</div>";

								$jqgrid.jqGrid('setRowData',value, {
									option : optionContent
								}); 


							})
						}
					});
			$("#selectClassInTrainPlanTable").jqGrid('navGrid',
					"#selectClassInTrainPlanTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			$("#selecteClassInTrainPlanDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 300,
				title : getLanguage('3000_78'),
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				buttons : [{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				}],
				close : function() {
					if(selectClassInTrainPlanCallBack != null){
						selectClassInTrainPlanCallBack();
					}
					
				}
			});
		}

		trainClassClear();
		$("#selectClassInTrainPlanTable").jqGrid("clearGridData");
		trainClassReload();
		$("#selecteClassInTrainPlanDlg").dialog("open");
		return false;
	}

	$("#selecteClassInTrainPlanDlg #query_select").click(function(){ 
		trainClassReload();
	})
	 
	$("#selecteClassInTrainPlanDlg #clear_select").click(function(){  	 
		trainClassClear();
	})

	function trainClassClear(){
		$("#selecteClassInTrainPlanDlg .filter_cell").val("");
	   $("#selecteClassInTrainPlanDlg #filter_state").val("-1");
	   $("#selecteClassInTrainPlanDlg #filter_closestate").val("-1"); 
	}
	
	function publishOrStopClassDlg(target)
	{
			
		var ccid=$(target).attr("rowid");
 			 
		 //班级
				
		 if (!hasRight("2001_OTSmgr_42")  ) {
			PostRequest(
				"/mainFrame/trainWeb/queryTrainAdminRight",
				function (data) {

					if (data["right"] != "true") {
						OpenMsgDlg("<spring:message code='0000_permission'/>");
						return false;
					} else {
						PostRequest(
							"/mainFrame/trainWeb/trainClass/publishOrStop",
							function (data) {

								if (data["result"] == "success") {
									if (data["param"] == "publish") {
 										target.textContent = "" + getLanguage("auto_2100") + "";
										 
										$("#selectClassInTrainPlanTable").jqGrid("setCell",ccid,"state",getLanguage("4000_09")); 

									} else {
										target.textContent = "" + getLanguage("z_0054") + "";
										$("#selectClassInTrainPlanTable").jqGrid("setCell",ccid,"state",getLanguage("4000_10")); 
									}

								} else {
									OpenMsgDlg(data["param"]);
								}

							}, {
							"id": $(target).attr("rowid")
						});
						return false;
					}
				}, {
				"id": $(target).attr("rowid"),
				"type": "forClass"
			});
		} else {
			PostRequest("/mainFrame/trainWeb/trainClass/publishOrStop",
				function (data) {

					if (data["result"] == "success") {
						if (data["param"] == "publish") {
							target.textContent = "" + getLanguage("auto_2100") + "";
							$("#selectClassInTrainPlanTable").jqGrid("setCell",ccid,"state",getLanguage("4000_09")); 

						} else {
							target.textContent = "" + getLanguage("z_0054") + "";
							$("#selectClassInTrainPlanTable").jqGrid("setCell",ccid,"state",getLanguage("4000_10")); 

						}

					} else {
						OpenMsgDlg(data["param"]);
					}

				}, {
				"id": $(target).attr("rowid")
			});
			return false;
		}
		
	}
		
	function taskProcessFuncClassDlg(target){
		var ccid=$(target).attr("rowid");
		//课程任务进度对话框
		// openCourseTaskStatistic(ccid);
		//班级任务进度对话框
		openTrainClassTaskStatistic(ccid);		
	}
	
	

	function trainClassReload() {
		var param = {
			"trainPlanActiveId":$("#selecteClassInTrainPlanDlg #filter_tableid").val(),  
			"projectName":$("#selecteClassInTrainPlanDlg #filter_classname").val(),
			"state":$("#selecteClassInTrainPlanDlg #filter_state").val(),
			"closeState":$("#selecteClassInTrainPlanDlg #filter_closestate").val(),
			'planId':'',
			...selectClassInTrainPlanParam,
		};
		$('#selectClassInTrainPlanTable').jqGrid("clearGridData");
		$("#selectClassInTrainPlanTable").jqGrid('appendPostData', param);
		$("#selectClassInTrainPlanTable").jqGrid('setGridParam', {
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
				if (before[CellName] == end[CellName] && end[CellName] !== '' && end[CellName] !== '---') {
					rowSpanTaxCount++;
					$("#" + gridName + "").setCell(showIds[j], 'trainPlanActiveId', '', { display: 'none' });
 					
				} else {
					// rowSpanTaxCount = 1;
					break;
				}
				
				$("#trainPlanActiveId" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);				
			}
				
			
			i+=rowSpanTaxCount;
		}
	} 
</script>
