<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style type="text/css">
	#selecteTrainPlanActiveTableDlg .ui-sghref .ui-icon-minus,.ui-icon-plus{
		font-size:larger;
		font-weight: bold;
		font-family: FontAwesome;
		display: inline;
	}
	#selecteTrainPlanActiveTableDlg .ui-sghref .ui-icon-plus::before{
		content: '\f0da';
	}
	#selecteTrainPlanActiveTableDlg .ui-sghref .ui-icon-minus::before{
		content: '\f0d7';
	}
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
<div id="selecteTrainPlanActiveTableDlg" class="row-fluid">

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
				<div class="row-fluid">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code="auto_1517" />:
					</label>
	
					<div class="col-md-8">
						<input type="text" id="table_filter_initemploee" class="col-md-12 filter_cell" />
					</div>
	
				</div>
	
			</div>

			<div class="col-md-4">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right"> <spring:message
							code="4000_16" />:
					</label>
					<div class="col-md-8">
						<input type="text" id="filter_project_name" 
							class="col-md-12 filter_cell" />
					</div>
				</div>
			</div>
			

			

		</div>
		<div class="row-fluid  form-group">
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
		<table id="selectTrainPlanActiveTable"></table>
		<div id="selectTrainPlanActiveTable_nav"></div>
	</div>
</div>
<script type="text/javascript" language="javascript">

	// 表格的一些配置项
	var postProjectUrl = "/mainFrame/trainWeb/plan/queryTrainPlanActiveListInTable";
	var postProjectData = {
			"querycolumn" : JSON.stringify(['id','activeid',"statecode","state","name","departmentname","inittime" ]),
		"idcolumn" : "id"
	};
 
	var g_state="0:"+getLanguage("auto_1722")+";1:"+getLanguage("auto_1724");

	var selectTrainPlanActiveTableCallBack = null;
	var selectTrainPlanActiveTableParam = null;
	var g_OpenselectTrainPlanActiveTableCallBackInner = false;
	function openSelectTrainPlanActiveTableInner(callBack,param) {

		selectTrainPlanActiveTableCallBack = callBack;
		selectTrainPlanActiveTableParam=param;
		if (!g_OpenselectTrainPlanActiveTableCallBackInner) {
			g_OpenselectTrainPlanActiveTableCallBackInner = true;


			$("#selectTrainPlanActiveTable")
					.jqGrid(
							{
								url : postProjectUrl,
								datatype : 'local',
								mtype : 'post',
								height : getContentHeight() - 200,
								width : getContentWidth() - 320,
								postData : postProjectData,
								
								colNames: ["id", getLanguage('auto_1520'), 'statecode', '' + getLanguage('4000_28') + '', '' + getLanguage('auto_1517') + '', '' + getLanguage('auto_1521') + '', '' + getLanguage('auto_1522') + ''],
								colModel: [
								{ name: 'id', width: 60, editable: true, hidden: true },
								{
									name: 'activeid', width: 140, formatter: function (cellvalue, options, rowObject) {
										var Fun = "onclick=openTable(this)";
										return "<span class='linktext'  " + Fun + "   type='ApplyTrainPlanActiveTable' tableid= " + options.rowId + " >" + cellvalue + "</span>";
									}, editable: true
								},

								{ name: 'statecode', width: 60, editable: true, hidden: true },
								{ name: 'state', width: 60, editable: true ,hidden: true},

								{ name: 'name', width: 80, editable: true, sortable: false },
								{ name: 'departmentname', width: 80, editable: true, sortable: false },
								{ name: 'inittime', width: 80, editable: true }

							],
								
								shrinkToFit: true,
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#selectTrainPlanActiveTable_nav"),
								multiselect : false,
								sortname:"inittime",
								sortorder:'desc',
								subGrid:true,
								subGridRowExpanded:function(subgrid_id,row_id){
									console.error(subgrid_id, row_id);

									var subgrid_table_id, pager_id;
									subgrid_table_id = subgrid_id + "_t";
									pager_id = "p_" + subgrid_table_id;
									$("#" + subgrid_id).html("<div><table id="+subgrid_table_id+"></table><div id="+pager_id+"></div></div>");	
									
									var rowdata = $("#selecteTrainPlanActiveTableDlg #selectTrainPlanActiveTable").jqGrid('getRowData', row_id);
 
									trainPlanActiveGetJqgridTable(rowdata.id,subgrid_table_id,pager_id);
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
							});
			
			$("#selectTrainPlanActiveTable").jqGrid('navGrid',
					"#selectTrainPlanActiveTable_nav", { //navbar options
						edit : false,
						add : false,
						search : false,
						del : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			$("#selecteTrainPlanActiveTableDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 300,
				title : getLanguage('3000_181'),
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
					if(selectTrainPlanActiveTableCallBack != null){
						selectTrainPlanActiveTableCallBack();
					}
					
				}
			});
		}

		trainPlanActiveClear();
		$("#selectTrainPlanActiveTable").jqGrid("clearGridData");
		trainPlanActiveReload();
		$("#selecteTrainPlanActiveTableDlg").dialog("open");
		return false;
	}

	$("#selecteTrainPlanActiveTableDlg #query_select").click(function(){ 
		trainPlanActiveReload();
	})
	 
	$("#selecteTrainPlanActiveTableDlg #clear_select").click(function(){  	 
		trainPlanActiveClear();
	})

	function trainPlanActiveClear(){
		$("#selecteTrainPlanActiveTableDlg .filter_cell").val("");
	   $("#selecteTrainPlanActiveTableDlg #filter_state").val("-1");
	   $("#selecteTrainPlanActiveTableDlg #filter_closestate").val("-1"); 
	}
	
	function publishOrStop(target) {
			var jqid= $(target).attr("jqgridid");
 			var ccid = $(target).attr("rowid");
			var cctype = $(target).attr("cctype");//0:课程 ;1:班级
			if (cctype == '0') {
				if (!hasRight("2001_OTSmgr_37") ) {
					//是否被设为管理员
					PostRequest(
						"/mainFrame/trainWeb/queryTrainAdminRight",
						function (data) {

							if (data["right"] != "true") {
								OpenMsgDlg("<spring:message code='0000_permission'/>");
								return false;
							} else {
								PostRequest(
									"/mainFrame/trainWeb/Course/publishOrStop",
									function (data) {

										if (data["result"] == "success") {

											if (data["param"] == "publish") {
												target.textContent = "" + getLanguage("auto_2100") + "";
												//修改列表值
												$("#"+jqid).jqGrid("setCell", $(target).attr("rowid"), "state", "" + getLanguage("4000_09") + "");
											} else {
												target.textContent = "" + getLanguage("z_0054") + ""
												$("#"+jqid).jqGrid("setCell", $(target).attr("rowid"), "state", "" + getLanguage("4000_10") + "");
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
									"id": $(target).attr("rowid")
								});
								return false;
							}
						}, {
						"id": ccid,
						"type": "forCourse"
					});
				} else {

					PostRequest("/mainFrame/trainWeb/Course/publishOrStop",
						function (data) {

							if (data["result"] == "success") {
								if (data["param"] == "publish") {
									target.textContent = "" + getLanguage("4000_09") + "";
									$("#"+jqid).jqGrid("setCell", $(target).attr("rowid"), "state", "" + getLanguage("4000_09") + "");

								} else {
									target.textContent = "" + getLanguage("z_0054") + ""
									$("#"+jqid).jqGrid("setCell", $(target).attr("rowid"), "state", "" + getLanguage("4000_10") + "");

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
						"id": ccid
					});
					return false;
				}
			} else {
				//班级

				if (!hasRight("2001_OTSmgr_42")) {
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

												$("#"+jqid).jqGrid("setCell", ccid, "state", getLanguage("4000_09"));

											} else {
												target.textContent = "" + getLanguage("z_0054") + "";
												$("#"+jqid).jqGrid("setCell", ccid, "state", getLanguage("4000_10"));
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
									$("#"+jqid).jqGrid("setCell", ccid, "state", getLanguage("4000_09"));

								} else {
									target.textContent = "" + getLanguage("z_0054") + "";
									$("#"+jqid).jqGrid("setCell", ccid, "state", getLanguage("4000_10"));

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
	
	

	function trainPlanActiveReload() {
		var param = {
			...filterDesx(),
			"trainPlanActiveId":$("#selecteTrainPlanActiveTableDlg #filter_tableid").val(),  
			 "creater": $("#selecteTrainPlanActiveTableDlg #table_filter_initemploee").val(), 
			 'planId':'', 
			...selectTrainPlanActiveTableParam,
		};

		param["exportTableParames"] = JSON.stringify({
			target: JSON.stringify(post_Data),//培训计划表
		});

		$('#selectTrainPlanActiveTable').jqGrid("clearGridData");
		$("#selectTrainPlanActiveTable").jqGrid('appendPostData', param);
		$("#selectTrainPlanActiveTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}


	function filterDesx(){
		var param = {
			"projectName": $("#selecteTrainPlanActiveTableDlg #filter_project_name").val(),
			"state": $("#selecteTrainPlanActiveTableDlg #filter_state").val(),
			"closeState": $("#selecteTrainPlanActiveTableDlg #filter_closestate").val(),
 		}

		//判断json数据中是否有过滤过滤条件
		var hasSubFilter = true;

		if (param.projectName === "" && param.state === "-1" && param.closeState === "-1") {
			hasSubFilter = false;
		}

		param["hasSubFilterObj"] = hasSubFilter;

		return param;
	}


	function planTrainAcitveReloadTarget(project_id,grid_table_id) {
			
	       var param=filterDesx(project_id);
		   param["tableid"]=project_id;

			$('#'+grid_table_id).jqGrid("clearGridData");
			$('#'+grid_table_id).jqGrid('appendPostData', param);
			$('#'+grid_table_id).jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}

	var post_Data={ "querycolumn": JSON.stringify(['id','cctype','code','ccname','isclose','stuno','state', 'option']), "idcolumn": "id" };

	function trainPlanActiveGetJqgridTable(project_id,gridTable_id,gridPager_id){

		var post_url = "/mainFrame/trainWeb/plan/queryProjectsInActivePlan";
		var col_Names = [
			'id',
			getLanguage('auto_2417'),
			getLanguage('auto_638'),
			getLanguage('auto_2418') + '/' + getLanguage('auto_2419'),
			getLanguage('auto_2083'),
			getLanguage('auto_2420'),
			getLanguage('4000_06'),
			getLanguage('4000_07'),
		];


		$("#"+gridTable_id).jqGrid(
					{
						url : post_url,
						datatype : 'local',
						mtype : 'post',
						height : 500,
						width : getContentWidth() - 400,
 						postData: post_Data,  
						colNames : col_Names,
						colModel : [
								{
									name : 'id',hidden:true,
									width : 100
								},
								{
									name : 'cctype',
									width : 100,sortable:false,
									formatter:'select',
									editoptions:{value:"0:"+getLanguage("4000_30")+";1:"+getLanguage("3000_78")+""}	
								},
								{
									name: 'code',
									width : 100,sortable:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'code' + rowId + "\'"
									}
							 
								}, 
								{
									name: 'ccname',
									width : 100,sortable:false,
									cellattr: function(rowId, tv, rawObject, cm, rdata){
									//合并单元格
										return 'id=\'ccname' + rowId + "\'"
									}
							 
								}, {
									name : 'isclose',
									width : 100,
									formatter:'select',sortable:false,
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
									width : 100,sortable:false,
								}, {
									name : 'option',
									sortable:false,
									width : 250,
								},
																			
						],
						viewrecords : true,
						shrinkToFit: true,
						toolbar : [ false, "top" ],
							
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#"+gridPager_id),
						multiselect : false,

						pager : $("#"+gridPager_id),
						multiselect : false,
						sortname:"id",
						sortorder:'desc',
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						},
						gridComplete: function () {

							//设置操作
							$jqgrid=$("#"+gridTable_id);
							var ids = $jqgrid.jqGrid('getDataIDs');   
							$.each(ids, function (index, value) {
								var rowdata = $jqgrid.jqGrid('getRowData', value);

								var publishOrStop = "onclick=publishOrStop(this)";
								var taskProcessFunc="onclick=taskProcessFunc(this)";
												

								var optionContent='<div class="btn-group" >' 
									+ "<button  class='btn btn-primary btn-sm' type='button'  " + publishOrStop + "  jqgridid= '"+gridTable_id+"' rowid= '" + rowdata.id + "'  cctype='" + rowdata.cctype + "' >"+     ((rowdata.state == "0" || rowdata.state ==getLanguage("4000_10"))  ?""+getLanguage("z_0054")+"":""+getLanguage("auto_2100")+"")   +"</button>"										
									+ "<button   type='button' class='btn btn-primary btn-sm' " + taskProcessFunc + " rowid= '" + rowdata.id + "' cctype='" + rowdata.cctype + "' > "+getLanguage("auto_2200")+"</button>"
								+"</div>"
								;

								$jqgrid.jqGrid('setRowData',value, {
									option : optionContent
								}); 


							})
						}
					});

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
			planTrainAcitveReloadTarget(project_id,gridTable_id);
		}
</script>
