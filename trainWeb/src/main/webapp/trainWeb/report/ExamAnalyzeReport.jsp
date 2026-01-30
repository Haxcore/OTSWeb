<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="../css/eui.css" />
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="../css/eui.js"></script>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div id=trainHistory>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid">

		 
					<div  class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_1808"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="exam" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" v-on:click="select"
									class="col-md-12 filter_cell" />
									<input type="hidden" id="filter_nameid" v-model="examid" placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" v-on:click="select"
									class="col-md-12 filter_cell" />
									
							</div>
						</div>
					</div>
				 
					<div class="col-md-8" style="margin-top: 5px; float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  v-on:click="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button'  v-on:click="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="exportData"><spring:message code="z_0026"/></button>
							<button class="btn btn-primary"  type='button'  v-on:click="print"><spring:message code="auto_841"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
		<div>
			<table id="grid-table"></table>
			<div id="grid-pager"></div>
		</div>
	</form>

	<script type="text/javascript">
		var postUrl = "/mainFrame/trainWeb/queryExamScoreAnalyze";
		var postData = {
				"querycolumn" : JSON.stringify([ 'id', 'name','number','version', 'from','fromName' ]),
				"idcolumn" : "id"
			};

		var colNames = [ 'id',''+getLanguage('auto_1808')+'', ''+getLanguage('auto_2396')+'',''+getLanguage('auto_2085')+'',''+getLanguage('auto_1991')+'',''+getLanguage('auto_1992')+''];
		var colModel = [
			{name : 'id',hidden : true,width : 100},        
			{name : 'name',classes: "tomit", sortable: false},
			{name : 'number',width : 100, sortable: false },
			{name : 'version',width : 90,sortable:false,hidden:true},
			{name : 'from',width : 100,sortable:false,},
			{name : 'fromName',sortable:false,classes: "tomit",},
		];
		var printColModel = [
			{name : 'id',hidden : true,width : 100},        
			{name : 'name',classes: "tomit", sortable: false},
			{name : 'number',width : 100, sortable: false },
			{name : 'version',width : 90,sortable:false,hidden:true},
			{name : 'from',width : 100,sortable:false,},
			{name : 'fromName',sortable:false,classes: "tomit",},
		];
		
		$(function() {
			var isSelf=!IsNull(GetRequest()["self"]);
			var app=new Vue({
				el:"#trainHistory",
				data:function(){
					return {
						type:0,
						defaultDistance:['0%-79%','80%-89%','90%-94%','95%-100%'],
						defaultPostData:[ 'id', 'name','number','version', 'from','fromName'],
						exam:"" ,
						examid:""
					}
				},
				methods:{
					select:function(e){
						var _this=this; 
						window.top.openSelecteExamAnalyze(function(data){
	        				 var ids= "";
	        				 var names = "";
							 $.each(data, function(i,v){
								if(names == "")
									{
									names  = v["name"];
									ids  = v["id"];
									}
								else
									{
									names = names +","+v["name"];
									ids = ids +","+v["id"];
									}
								
							});
							_this.exam=names;
							_this.examid = ids;
						},{authcode:"_SCOREANALYZE",multiful:true});
					},
					query:function(e){
						//initScoreDistance();
						this.reload();
					},
					clear:function(e){
						this.exam="";
						this.examid=""
					 
					},
					
					print:function(e){
						var _this = this;
						
						if(!_this.examid){
							OpenMsgDlg(""+getLanguage("auto_2384")+"");
							return;
						}
						 // window.open(  "/mainFrame/trainWeb/print.jsp");
						window.top.OpenExportDlg(function(param){
						  	var filter = {
							 	"examid" : _this.examid,
							 	"headNames":JSON.stringify(colNames),
							 	"distances":JSON.stringify(_this.defaultDistance)
							 };
						  	// 表格的配置项也需要传递过去
						  	var gridConfig = {
					  			colNames: colNames,
					  			colModel: printColModel,
					  			postData: postData
						  	}
						  	// 选择打印全部
						  	if(param.type !== "all"){
						  		// 选择打印部分
						  		filter["start"] =  param["start"] ;
						  		filter["end"] =  param["end"] ;
		                     	filter["rows"] =  parseInt(_this.rows);  
						  	} 
						  	var time =  new Date().getTime();
						  	// 因为数据量过大，所以使用localstorage传值
						  	window.top.openPrintPage({
						  		"url": postUrl,
						  		"filter": filter,
						  		"gridConfig": gridConfig
						  	}, time)
					  	 	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
						});
					},
					
					exportData:function(e){
						var _this=this;
						
						if(!_this.examid){
							OpenMsgDlg(""+getLanguage("auto_2384")+"");
							return;
						}
						
						window.top.OpenExportDlg(function(param){
							  var filter = {
									 	"examid" : _this.examid,
									 	"headNames":JSON.stringify(colNames),
									 	"distances":JSON.stringify(_this.defaultDistance)
									 };

			                  filter["sord"] = _this.order;
			                  filter["sidx"] = _this.sortname;
			                  //filter["type"] = param["type"];
			                 


			                  var url = "";
			                  if (param["type"] != "all") { 

			                  //   filter["page"] =  param["start"] ;
			                      filter["start"] =  param["start"] ;
			                      filter["rows"] =  parseInt(_this.rows) ;//* (parseInt(param["end"]) - parseInt(param["start"]) + 1); 
			                      filter["end"] =  param["end"] ;
				                  
			                  }

			 
			                  turnpage('/mainFrame/trainWeb/exportExamScoreAnalyze', filter);
						});
					},
					reload:function(){
						if(!this.examid){
							OpenMsgDlg(""+getLanguage("auto_2384")+"");
							return;
						}
						var param = {
								"examid" : this.examid,
								"distances":JSON.stringify(this.defaultDistance)
							};
							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', param);
							$("#grid-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					},
					initScoreDistance:function(){
						for(var i=0;i<this.defaultDistance.length;i++){
							colNames.push(this.defaultDistance[i]);
							colModel.push({name:'_'+(i+1),width:90, sortable: false});
							printColModel.push({name:'_'+(i+1),width:90, sortable: false});
							this.defaultPostData.push('_'+(i+1));
						}
						postData["querycolumn"]=JSON.stringify(this.defaultPostData);
					}
				}
			});
			app.initScoreDistance();
			$("#grid-table").cacheGrid({
								url : postUrl,
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30, shrinkToFit: false,
								postData : postData,
								colNames : colNames,
								colModel : colModel,
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 15,
								rowList : [15, 30, 50, 100 ],
								pager : $("#grid-pager"),
								multiselect : false,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								},
								gridComplete: function () {
					                //合并单元格
									 app.rows = this.p.rowNum;
					                 app.sortname = this.p.sortname;
					                 app.order = this.p.sortorder;
					            }
							}, "report_exam_analyze_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			if(isSelf){
				app.reload();
			}
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		});
		function openDetail(target){
			//打开详情页面
			var type=$(target).attr("rowType");
			if(type==="exam"){
				if($(target).attr("rowCheck")==="false"){
					
					OpenMsgDlg(""+getLanguage("auto_2395")+"");
					return;
				}
				var param={"id":$(target).attr("rowid"),"memberId":""};
				window.top.openExaminationReport(param);
			}else if(type==="course"){
				OpenCoursecourseTaskList({
					"id" : $(target).attr("rowUser"),
					"courseId" : $(target).attr("rowParent")

				});
			}else if(type==="naire"){
				
				openQuestionnarieView({"id" : $(target).attr("rowParent") ,"answerid":  $(target).attr("rowid")});
			}

		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
