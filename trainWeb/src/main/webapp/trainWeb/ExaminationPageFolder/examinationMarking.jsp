<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html style="height:100%">
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
</head>
<body  style="height:100%">
	<form>
	<div id="examObj" class="tabbable"  >
		<div id="filter" class="container-fluid  form-horizontal"
			 >
			<div class="row-fluid form-group">
				<div class="row-fluid ">
					<div class="col-md-3">
						<div class="input-group pull-left" style="width: 100%">
							<span><spring:message code="auto_2201"/>:</span>
							<input  id="selectFilterText" type="text" />
						
						</div>
					</div>
					
					<div class="col-md-9">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="select">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clear">
								<spring:message code="0000_clear" />
							</button>
							<button  type='button' class="btn btn-default " id="exportPaper" style="display: none;">
								<spring:message code="z_0026" />
							</button>
						</div>
					</div>
				</div>
			</div>
		</div>
		<ul class="nav nav-tabs" id="myTab">
			<li class="dropdown tabitem"   rootid="1" id="li_marked"><a  class="  tabitem"  data-toggle="tab" href="#marked"><spring:message code="auto_2292"/></a></li>
			<li class="active tabitem" rootid="2" id="li_marking"><a class="  tabitem" data-toggle="tab" href="#marking"><spring:message code="auto_1765"/></a></li>
		</ul>
		<div class="tab-content" id="markTab">
			<div id="marked" class="tab-pane fade">
				<div>
					<table id="examinationMarked-table"></table>
					<div id="examinationMarked-pager"></div>
				</div>
			</div>
			<div id="marking" class="tab-pane fade in active">
				<div>
					<table id="examinationMarking-table"></table>
					<div id="examinationMarking-pager"></div>
				</div>
			</div>
		</div>
	</div>
	</form>
</body>
<script type="text/javascript">

//考试表格初始化
var id=sessionStorage.getItem("examinationId");
var parentType= null;;
var parentId = null;
var g_rows="";
var g_sortname = "";
var g_sortorder = "";
var fromType = ''

function examinationMarking(id, tableid,wfid){
	var param={"id":id, "tableid":tableid, "wfid":wfid,type:"ApplyCheckExaminationTable"};
	window.top.openTable(param,function(){
		reload();
	});
}
function checkResult(reportId){
	var param={"id":reportId,"memberId":reportId, "canChange": "1"};
	window.top.openExaminationReport(param, function() {
		reload()
	});
}

function showSnapDetail(tableid,id){

    $jqgrid=$("#"+tableid);
	var rowdata = $jqgrid.jqGrid('getRowData', id);

	window.top.openExamSnapDetaillg(null,JSON.parse(rowdata.snapArr));
}

function tableInit(){
	//初始化批阅列表
	$("#examinationMarking-table").jqGrid({
		url : "/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationReport",
		datatype : 'json',/* local不加载数据 xml/json加载数据 */
		mtype : 'post',
		 
		width : getContentWidth(),
		loadui : "Disable",//禁止loading
		postData : {
			"querycolumn" : JSON.stringify([ 'id','tableid','wfid', "name","examinationName","submitTime","snapArr"]),
			"idcolumn" : "id",
			"id":parentId,
			"pType":parentType
		},
		colNames : [ 'ID',''+getLanguage('auto_2294')+'','wfid',""+getLanguage("auto_2201")+"", ""+getLanguage("auto_1808")+"",""+getLanguage("auto_2108")+"","snapArr",""+getLanguage("4000_07")+"",""+getLanguage("auto_940")+""],
		colModel : [
				{
					name : 'id',
					index : "id",
					hidden : true,
					sortType : "int",
					width : 0
				},{
					name : 'tableid',width:200, formatter: function (cellvalue, options, rowObject) {
                        var Fun = "onclick=window.top.openTable(this)";
                        return "<span callback='reloadjqgrid' class='linktext' " + Fun + "   type='ApplyCheckExaminationTable' tableid= " + cellvalue + " >" + cellvalue + "</span>";  
                         
                    }, editable: true,sortable: false, 
                }, {
					name : 'wfid',width:200,hidden:true,sortable: false, 
				},
				{
					name : 'name',width:120,sortable: false, 
				},
				 
				{
					name : 'examinationName',width:200,sortable: false, 
				},{
					name : 'submitTime',width:170,
				},{
					name : 'snapArr',hidden:true,sortable: false, 
				},
				{
					name: 'operation',width:190,title:false,sortable: false, 
					formatter : function(cellvalue,options, rowObject) {
						var id=rowObject[0];
						var snapArr=(IsNull(rowObject[6]) || JSON.parse(rowObject[6]).length == 0) ? "" : JSON.stringify(rowObject[6]);
						var snapButtonStyle= snapArr != "" ? "" : "style='display:none;'";

						var editBtn = "<div class='btnBox'> "
								+ "<button type='button' onclick=\"examinationMarking('" + id + "','" + rowObject[1] + "' ,'" + rowObject[2] + "'  )\" class='btn btn-primary'>"+getLanguage("auto_1657")+"</button>"
								+"&nbsp;&nbsp;<button "+snapButtonStyle+" type='button'   onclick=\"showSnapDetail('examinationMarking-table','"+ id + "')\" class='btn btn-primary'>"+getLanguage("z_0440")+"</button>"
								+"</div>"
						return editBtn;
					}
				},
				{ name: 'next', sortable: false, width: 90, formatter: function (cellvalue, options, rowObject) {
					 
                     var Fun = "onclick=openNextDealEmployeeDetail(this)";
                     return "<a href='#' " + Fun + " rowid= " + rowObject[1] + " >"+getLanguage("auto_940")+" </a>";
                 }, editable: true
             	}
			],
				shrinkToFit:false,
		viewrecords : true,
		rowNum : 50,
		sortname:"submitTime",
		sortorder:'desc',
		pager : $("#examinationMarking-pager"),
		rowList : [ 50, 100, 200 ],
		multiselect : false,
		loadComplete : function() {
			var table = this;
			setTimeout(function() {
				updatePagerIcons(table);
			}, 0);
			window.parent.resizeExaminationMarkingframe && window.parent.resizeExaminationMarkingframe();
			window.parent.resizeReportPageframe && window.parent.resizeReportPageframe();
		},
	});
	$("#examinationMarking-table").jqGrid('navGrid',"#examinationMarking-pager",{
		edit : false,
		del : false,
		add : false,
		search : false,
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});
	setJqgridWidthAutoAttr("examinationMarking-table", "examinationMarking-pager");

	$("#examinationMarked-table").jqGrid({
		url : "/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationReportMarked",
		datatype : 'json',/* local不加载数据 xml/json加载数据 */
		mtype : 'post',
	 
		width : getContentWidth(),
		loadui : "Disable",//禁止loading
		postData :markedPostData,
		colNames : [ 'ID',""+getLanguage("auto_2294")+"",""+getLanguage("auto_2201")+"","statecode",""+getLanguage("4000_28")+"",""+getLanguage("auto_1808")+"",""+getLanguage("auto_2108")+"",""+getLanguage("2001_38")+"",'snap',""+getLanguage("4000_07")+""],
		colModel : [
				{
					name : 'id',
					index : "id",
					hidden : true,
					sortType : "int",
					width : 0,sortable: false, 
				},
				{
					name : 'tableid',
					width:200,
					formatter: function (cellvalue, options, rowObject) {
                        var Fun = "onclick=window.top.openTable(this)";
                        return "<span callback='reloadjqgrid' class='linktext' " + Fun + "   type='ApplyCheckExaminationTable' tableid= " + cellvalue + " >" + cellvalue + "</span>";  
                         
                    }, editable: true,sortable: false, 
                }, 
				{
					name : 'name',
					width:120,sortable: false, 
				},
				{ name: 'statecode',hidden: true,sortable: false,  },
				{ name: 'state', width: 60, editable: true,sortable: false,  },
				{
					name : 'examinationName',width:200 ,sortable: false, 
				},{
					name : 'submitTime',
					width:150
				},{
					name : 'score',
					width:100,sortable: false, 
				},{
					name : 'snapArr',hidden:true,sortable: false, 
				},{
					name: 'operation',
					width:190,
					title:false,sortable: false, 
					formatter : function(cellvalue,options, rowObject) {
 
						var id=rowObject[0];
						var snapArr= (IsNull(rowObject[8]) || JSON.parse(rowObject[8]).length == 0) ? "" : JSON.stringify(rowObject[8]);
						var snapButtonStyle= snapArr != "" ? "" : "style='display:none;'";

						var editBtn = "<div class='btnBox'> "
								+ "<button   type='button'   onclick=\"checkResult('" + id + "')\" class='btn btn-primary'>"+getLanguage("auto_1204")+"</button>"
								+"&nbsp;&nbsp;<button "+snapButtonStyle+" type='button'   onclick=\"showSnapDetail('examinationMarked-table','" + id + "')\" class='btn btn-primary'> "+getLanguage("z_0440")+"</button>"								
								+"</div>"
						return editBtn;
					}
				},
				],
				sortname:"submitTime",
				sortorder:'desc',
		shrinkToFit:false,
		viewrecords : true,
		rowNum : 50,
		pager : $("#examinationMarked-pager"),
		rowList : [ 50, 100, 200 ],
		multiselect : true,
		loadComplete : function() {
			var table = this;
			setTimeout(function() {
				updatePagerIcons(table);
			}, 0);
			window.parent.resizeReportPageframe && window.parent.resizeReportPageframe();
			window.parent.resizeExaminationMarkingframe && window.parent.resizeExaminationMarkingframe();
		},
		gridComplete: function () {
			g_rows = this.p.rowNum;
			g_sortname = this.p.sortname;
			g_sortorder = this.p.sortorder;
																
		}
	});
	$("#examinationMarked-table").jqGrid('navGrid',"#examinationMarked-pager",{
		edit : false,
		del : false,
		add : false,
		search : false,
		refresh : true,
		refreshicon : 'ace-icon fa fa-refresh green'
	});

	setJqgridWidthAutoAttr("examinationMarked-table", "examinationMarked-pager");
	
	setJqgridWidthAutoAttr("examinationMarking-table", "examinationMarking-pager");
	if(fromType){
		$('#examObj').css('width','80%')
		$('#examObj').css('margin','auto')
		let clientWidth = document.documentElement.clientWidth
		let clientHeight = document.documentElement.clientHeight
		console.log('clientWidth,clientHeight',clientWidth,clientHeight);
		$("#examinationMarking-table").setGridWidth(clientWidth*0.78);
		$("#examinationMarked-table").setGridWidth(clientWidth*0.78);
		$("#examinationMarking-table").setGridHeight(clientHeight/1.5);
		$("#examinationMarked-table").setGridHeight(clientHeight/1.5);
	}
	 
}
function resizeGirdHeightEx( ){
	resizeGirdHeight("examinationMarking-table",55);
	resizeGirdHeight("examinationMarked-table", 55);
}

function reload(){
	var param = {  "name" : $("#selectFilterText").val() };
	$("#examinationMarked-table").jqGrid('appendPostData', param);
	$("#examinationMarking-table").jqGrid('appendPostData', param);
	$("#examinationMarked-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
	$("#examinationMarking-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
}
function resizeGirdPageHeight() {
	resizeGirdHeight("examinationMarking-table",55);
	resizeGirdHeight("examinationMarked-table", 55);
}

var markedPostData= {};

g_docReady = (function(){
	
	  parentType=GetRequest()["type"]; 
	  parentId = GetRequest()["id"];
	  fromType = GetRequest()["fromtype"];

	  markedPostData= {
			"querycolumn" : JSON.stringify([ 'id',"tableid", "name","statecode", "state","examinationName","submitTime","score","snapArr"]),
			"idcolumn" : "id",
			"id":parentId,
			"pType":parentType
	};
	
	$("#exportPaper").hide();


	var isMarked=false;


	tableInit();
	
	$('a[data-toggle="tab"]').on("shown.bs.tab",function(e){
		
		resizeGirdHeightEx( );
	});
	
	$("#li_marked").click(function(){

		$("#exportPaper").show();
	});

	$("#li_marking").click(function(){
		$("#exportPaper").hide();
	});

	
	 
	$("#select").click(function(){ 
		reload();
	});
	$("#clear").click(function(){ 
		
		$("#selectFilterText").val("");
		
	});

 
	$("#exportPaper").click(function(){
			
		//根据表格筛选导出
		window.top.OpenExportDlg(function(param){
			var filter = { "name" : $("#selectFilterText").val() };		

			filter = {...filter,...markedPostData,sord:g_sortorder,sidx:g_sortname,exportType:param["type"]};
 
			if (filter.exportType == "range") { 
				filter["rows"] =g_rows;
				filter["start"] =  param["start"] ;
				filter["end"] =  param["end"] ;
			}else if (filter.exportType == "select") { 
				var $jqgried = $("#examinationMarked-table");
				var selectid = $jqgried.jqGrid('getGridParam',
					'selarrrow');
				if (selectid.length == 0) {
					OpenMsgDlg(getLanguage("z_0229"));
					return;
				}

				filter["ids"] = JSON.stringify(selectid);
			}
			debugger;

			turnpage("/mainFrame/trainWeb/batchExportExaminationReport", filter);
		},{showSelectRow:true});
		//window.open('/mainFrame/trainWeb/exportTrainPlanSituationForm');
	});

	resizeGirdHeightEx();
	
})
</script>
</html>
