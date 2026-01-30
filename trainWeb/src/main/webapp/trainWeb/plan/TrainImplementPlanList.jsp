<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
<style>
 
	
</style>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="impPlanFilter">
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px">
				<div class="row-fluid  form-group">

					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="z_0119" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_project"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>

					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="z_0118" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="auto_2353" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_code"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
				
				</div>
				<div class="row-fluid  form-group">
				<div class="col-md-4">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="z_0121" />
						</label>
						<div class="col-md-8 type-input">
				
							<div class="input-group margin">
								<input type="text" id="filter_implementers" readonly="readonly" class="form-control  filter_cell" />
								<input type="hidden" id="filter_implementersids" class="filter_cell" />
							</div>
							<div class="input-group-btn filter-type-search " id="filter_typename_btn"></div>
				
						</div>
				
					</div>
				</div>
				<div class="col-md-4">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right">
							<spring:message code="z_0284" />
						</label>
						<div class="col-md-8 type-input">
				
							<div class="input-group margin">
								<input type="text" id="filter_implementers_dep" readonly="readonly" class="form-control  filter_cell" />
								<input type="hidden" id="filter_implementers_dep_ids" class="filter_cell" />
							</div>
							<div class="input-group-btn filter-type-search " id="filter_typename_dep_btn"></div>
				
						</div>
				
					</div>
				</div>
					
					<div class="col-md-4" style="margin-top: 5px; margin-bottom: 5px;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary "  type='button' id="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-primary"   type='button' id="export"><spring:message code="z_0026"/></button>
						</div>
					</div>

				</div>
			</div>
		</div>
	</form>
	<div>
		<table id="grid-implan-table"></table>
		<div id="grid-implan-pager"></div>
	</div>

	<script type="text/javascript">

	 var g_sortname = "";
     var g_sortorder = "";
     var g_rows = 10;
	 function reload()
	 {
		 var param = getfilterdata();
				$('#grid-implan-table').jqGrid("clearGridData");
				$("#grid-implan-table").jqGrid('appendPostData', param);
				$("#grid-implan-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
	 }
	function getfilterdata()
	{
		return  {
			"project":$("#filter_project").val(),
			"code" : $("#filter_code").val(),
			"name" : $("#filter_name").val(),
			"iempids" : $("#filter_implementersids").val(),
			"depids" : $("#filter_implementers_dep_ids").val()			
		};
	}
		$(function() {
			$("#filter_implementers,#filter_typename_btn").click(function(){
				OpenselecteEmployee(function(data) {
										

					if(data.length > 0)
					{ 
						
						var names="";
						var ids="";
						for(var i=0;i<data.length;i++){
							if(names !=""){
								names+=";"+data[i]["name"];
							}else{
								names+= data[i]["name"];
							}
							
							if(ids !=""){
								ids+=";"+data[i]["id"];
							}else{
								ids+=data[i]["id"];
							}
						}
						
						$("#filter_implementers").val(names);
						$("#filter_implementersids").val(ids);
					}
					
			
				});

			});

			$("#filter_implementers_dep,#filter_typename_dep_btn").click(function(){



				OpenSelecteMulDep(function (data) {
					if (data.length > 0) {

						var names = "";
						var ids = "";
						for (var i = 0; i < data.length; i++) {
							if (names != "") {
								names += ";" + data[i]["value"];
							} else {
								names += data[i]["value"];
							}

							if (ids != "") {
								ids += ";" + data[i]["id"];
							} else {
								ids += data[i]["id"];
							}
						}
						$("#filter_implementers_dep").val(names);
						$("#filter_implementers_dep_ids").val(ids);
					}

				});

			});
			
			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$("#impPlanFilter .filter_cell").val("");
			});
			$("#export").click(function(){
				//根据表格筛选导出
				OpenExportDlg(function(param){
				  var filter = getfilterdata();
	
				  filter["idcolumn"] = "id";
                  filter["sord"] = g_sortorder;
                  filter["sidx"] = g_sortname;
                  var url = "";
                  if (param["type"] != "all") { 
                     filter["rows"] =g_rows;
                     filter["start"] =  param["start"] ;
                     filter["end"] =  param["end"] ;
				  }
				  filter["auth"] = "_Train_IMPLEMENT_PLANList";
                 
                  turnpage('/mainFrame/trainWeb/plan/exportTrainImplementPlanForm', filter);
				});
			});
			 
			
			$("#grid-implan-table")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/plan/queryActiveImplementPlanList?auth=_Train_IMPLEMENT_PLANList',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								shrinkToFit: false,
								postData: { "querycolumn": JSON.stringify([
									'id',
									'project',
									'projectid',
									'plan',
									'planid',
									'planCode',
									'item',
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
									getLanguage("z_0121"),
									'implementerids',
									getLanguage('z_0122'),
									'traineeids',
									getLanguage('z_0284'),
									'traineedepids',
									getLanguage('z_0123'),
									getLanguage('4000_44'),
									getLanguage('4000_05'),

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
											width : 150 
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
											width : 150 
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
											width : 150 
										},
										{
											name : 'item',
											editable:true,  
											width : 150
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
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],			
								pager : $("#grid-implan-pager"),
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
									 
									 //Merger("grid-implan-table", 'planid');
									 //MergerOne("grid-implan-table");
					             
								}								 
							});
			$("#grid-implan-table").jqGrid('navGrid', "#grid-implan-pager", { //navbar options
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
			setJqgridWidthAutoAttr("grid-implan-table", "grid-implan-pager");
			resizeGirdHeight("grid-implan-table");
		 
			reload();
		});
		function Jump(target) {
			window.open($(target).attr("url"));
		}
		
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-implan-table").setGridWidth(getContentWidth() - 30);
			setJqgridWidthAutoAttr("grid-implan-table", "grid-implan-pager");
			resizeGirdHeight("grid-implan-table");
			$(".ui-jqgrid-hbox .ui-jqgrid-htable").css("width", "100%")
			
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
</body>
</html>
