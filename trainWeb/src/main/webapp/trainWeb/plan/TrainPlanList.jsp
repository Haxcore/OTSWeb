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
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px">
				<div class="row-fluid">
					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_name" />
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
									code="2000_code" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_code"
									class="col-md-12 needtime filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-4">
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
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>


	<div id="editRemoteDlg" style="display: none">
		<table
			style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
			cellspacing="10">
			<tr>
				<td><spring:message code="2000_code" /></td>
				<td><input type="text" id="editRemoteDlg_code"
					class="editRemoteDlg_cell" /></td>
				<td><spring:message code="2000_name" /></td>
				<td><input type="text" id="editRemoteDlg_name"
					class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_url" /></td>
				<td colspan="3"><input style="width: 100%" type="text"
					id="editRemoteDlg_url" class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_remark" /></td>
				<td colspan="3"><textarea style="width: 100%"
						id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea></td>
			</tr>
		</table>
	</div>
	<script type="text/javascript">
	 var g_tyep="0:"+getLanguage("auto_1928")+";1:"+getLanguage("auto_1929")+";2:"+getLanguage("auto_1930")+"";
	 var g_train="0:"+getLanguage("auto_1931")+";1:"+getLanguage("auto_1932")+"";
	 var g_trainCategory="-1:;0:"+getLanguage("z_0106")+";1:"+getLanguage("z_0107")+";2:"+getLanguage("z_0108")+"";
	 var g_evluation="-1:;1:1;2:2;3:3";

	 var g_sortname = "";
     var g_sortorder = "";
     var g_rows = 10;
	 function reload()
	 {
		 var param = {
					"code" : $("#filter_code").val(),
					"name" : $("#filter_name").val()
				};
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
	 }
	function getfilterdata()
	{
		return  {
			"code" : $("#filter_code").val(),
			"name" : $("#filter_name").val()
		};
	}
		$(function() {
			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			$("#export").click(function(){
				//根据表格筛选导出
				OpenExportDlg(function(param){
				  var filter = getfilterdata();
				 /*  filter["querycolumn"] =  JSON.stringify(['id','goal', 'code',  
					  							'name', 'traintype', 'trainTearcher',
					  							'studentnumber', 'cost',
					 							'address','start','end','remark'
					  ]); */
				  filter["idcolumn"] = "id";
                  filter["sord"] = g_sortorder;
                  filter["sidx"] = g_sortname;
                  var url = "";
                  if (param["type"] != "all") { 
                     filter["rows"] =g_rows;
                     filter["start"] =  param["start"] ;
                     filter["end"] =  param["end"] ;
                  }
				  filter["auth"] = "_Train_PLANList";
                  turnpage('/mainFrame/trainWeb/plan/exportTrainPlanForm', filter);
				});
			});
			 
			
			$("#grid-table")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/plan/queryActivePlanList?auth=_Train_PLANList',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								shrinkToFit: false,
								postData: { "querycolumn": JSON.stringify(['id','project','projectid','code','name', 'trainCategory','goal' ,'classification','trainFlock','parentCode','evaluation', 'traintype', 'trainTearcher','lessonPre','start','end',
								  'studentnumber', 'hours','interOrExterTrain','cost', 'address','organizer','supervisor','supervisorid','remark','createTime'
								]), "idcolumn": "id" },
						           
								  
								colNames : [  'id',getLanguage('z_0110'),'projectid',''+getLanguage('auto_2353')+'',''+getLanguage('auto_2354')+'',	getLanguage('z_0104'),''+getLanguage('3000_135')+'',getLanguage('z_0105'),''+getLanguage('auto_2355')+'',getLanguage('z_0112'),''+getLanguage('auto_2356')+'',''+getLanguage('auto_2358')+'',''+getLanguage('auto_2359')+'',''+getLanguage('auto_2360')+'',''+getLanguage('auto_2361')+'',''+getLanguage('auto_2362')+'',''+getLanguage('auto_2363')+'',''+getLanguage('auto_2364')+'('+getLanguage('auto_2365')+')',''+getLanguage('auto_1931')+'/'+getLanguage('auto_2366')+'',
								 ''+getLanguage('auto_2368')+'('+getLanguage('auto_2369')+')', ''+getLanguage('auto_2344')+'',getLanguage('z_0113'),""+getLanguage("auto_2367")+"","supervisorid",''+getLanguage('4000_44')+'', getLanguage('4000_05') ],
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
										width : 200,
										classes: "tomit"
									}, 
									{
										name : 'classification',sortable:false,
										width : 100,
										classes: "tomit"
									},{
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
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],			
								pager : $("#grid-pager"),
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
									 
									 Merger("grid-table", 'projectid');

					             
								}								 
							});
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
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
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		 
			reload();
		});
		function Jump(target) {
			window.open($(target).attr("url"));
		}
		
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30);
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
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
</body>
</html>
