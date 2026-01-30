<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_1975"/></title>

</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
		<style>
			.reportDatepicker .el-input__inner{
				height: 30px !important;
			}
			.el-input__icon{
				line-height: 30px;
			}	
			.el-date-editor .el-input{
				width: 100%;		
			}
		</style>
		<div id="summaryTeacher">
			<div class="container-fluid  form-horizontal " style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid" style="display: flex;flex-wrap: wrap;">
					<div style="width: 15%;">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="auto_2779"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="name"	class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>

					<div style="width: 15%;">
						<div class="row-fluid form-group">

							<label class="col-md-4  control-label no-padding-right">
								<spring:message code="auto_1573"/>
							</label>

							<div class="col-md-8">
								<div>
									<select v-model="state" class="col-md-12">
										<option value="-1"><spring:message code="auto_1263"/></option>
										<option value="1" ><spring:message code="1000_incumbency"/></option>
										<option value="2"><spring:message code="1000_dimission"/></option>
									</select>
								</div>
							</div>
						</div>
					</div>
					<div style="width: 15%;">
						<div class="row-fluid form-group">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_2503"/>
							</label>
							<div class="col-md-8">
								<div>
									<select v-model="type" class="col-md-12">
										<option value="-1"><spring:message code="auto_1263"/></option>
										<option value="0" ><spring:message code="auto_1965"/></option>
										<option value="1"><spring:message code="auto_1655"/></option>
									</select>
								</div>
							</div>
						</div>
					</div>
					<div style="width: 17%;">
						<div class="row-fluid form-group">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_1403"/>
							</label>
							<div class="col-md-8">
								<el-date-picker v-model="startTime" type="date" name="startTime" placeholder="<spring:message code='0000_starttime'/>"  :picker-options="pickerOptions0"></el-date-picker>
							</div>
						</div>
					</div>
					<div style="width: 17%;">
						<div class="row-fluid form-group">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_1405"/>
							</label>
							<div class="col-md-8">
								<el-date-picker v-model="endTime" type="date" name="endTime" placeholder="<spring:message code='0000_endtime'/>"  :picker-options="pickerOptions1"></el-date-picker>
							</div>
						</div>
					</div>
					<div style="margin-left: 15px;">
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
	</form>
	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
	<div id="detailDlg" style="dispaly:none">
		<table id="detail-table"></table>
		<div id="detail-pager"></div>
	</div>	  
	<script type="text/javascript">
	    var teacherApp=null;
		$(function() {
			var langStr = getLangCode();
			if(langStr === "EN"){
				ELEMENT.locale(ELEMENT.lang.en);
			}
			// 表格的一些配置项
			var postUrl = "/mainFrame/trainWeb/summaryTeacherDataList";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id','name',"totalTime","operation"]),
					"idcolumn" : "id"
				};
			var postDataArray=[ 'id','name',"from","perTime"];
			var app=new Vue({
				el:"#summaryTeacher",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						name:"",
						startTime:"",
						state:"-1",
						type:"-1",
						endTime:"",
						pickerOptions0: {        
							disabledDate: time => {

							          if (this.endTime != "" && this.endTime) {
							            let timeStr = new Date(this.endTime.toString().replace(/-/g, "/"));
							            return time.getTime() > timeStr;
							          } else {
							            return "";
							          }
							        }
							      },//picker0
						pickerOptions1: {
						        disabledDate: time => {

						          if (this.startTime != "" && this.startTime) {
						            let timeStr = new Date(this.startTime.toString().replace(/-/g, "/"));
						            return time.getTime() < timeStr;
						          } else if (this.startTime == "") {
						            return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
						          } else {
						            return "";
						          }
						        }
						     }//picker1
						
/* 						pickerOptions0: {        
							disabledDate: time => {

							          if (this.endTime != "" && this.endTime) {
							            let timeStr = new Date(this.endTime.toString().replace(/-/g, "/"));
							            return time.getTime() > timeStr;
							          } else {
							            return "";
							          }
							        }
							      },//picker0
						pickerOptions1: {
						        disabledDate: time => {

						          if (this.startTime != "" && this.startTime) {
						            let timeStr = new Date(this.startTime.toString().replace(/-/g, "/"));
						            return time.getTime() < timeStr;
						          } else if (this.startTime == "") {
						            return time.getTime() < Date.now() - 8.64e7; //如果没有后面的-8.64e7就是不可以选择今天
						          } else {
						            return "";
						          }
						        }
						     }//picker1 */
					}
				},
				methods:{
					selectUser:function(e){
						var _this=this;

					},
					query:function(e){
						this.reload();
					},
					clear:function(e){

						this.name="";
						this.startTime = "";
						this.endTime = "";
						this.type="-1";
						this.state="-1";
					},
					exportData:function(e){
						var _this=this;
						
						window.top.OpenExportDlg(function(param){
							  var filter = _this.getFilterParam();
	
			                  filter["sord"] = _this.order;
			                  filter["sidx"] = _this.sortname;
			                  //filter["type"] = param["type"];
			                  if (param["type"] != "all") { 
			                	  filter["end"] =  param["end"] ;
			                     filter["start"] =  param["start"] ;
			                     filter["rows"] =  parseInt(_this.rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1);    
			                  } 
			                  turnpage('/mainFrame/trainWeb/summaryTeacherDataExport', filter);
						});
					},
					print: function() {
						var _this = this;
						console.error(""+getLanguage("auto_2405")+"")
						// 避免清空数据之后打印出错
						 // window.open(  "/mainFrame/trainWeb/print.jsp");
						window.top.OpenExportDlg(function(param){
							var filter = _this.getFilterParam();
			                 filter["sord"] = _this.order;
			                 filter["sidx"] = _this.sortname;
			              // 选择打印全部
						  	if(param.type !== "all"){
						  		// 选择打印部分
						  		filter["start"] =  param["start"] ;
						  		filter["end"] =  param["end"] ;
		                     	filter["rows"] =  parseInt(_this.rows);  
						  	} 
						  	var colNames =  [ 'id',''+getLanguage('4000_42')+'',''+getLanguage('auto_2780')+'('+getLanguage('auto_2695')+')'];
							var colModel = [
								{
									name : 'id',
									hidden : true,
									width : 100
								},
								{
									name : 'name' 
								},{
									name : 'totalTime' 
								}
								
							];
							
						  	// 表格的配置项也需要传递过去
						  	var gridConfig = {
					  			colNames: colNames,
					  			colModel: colModel,
					  			postData: postData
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
					reload:function(){
						var _this=this;
						var param = this.getFilterParam();
						
							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', param);
							$("#grid-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					},
					openDetail:function(target){
						//传入id
						$("#detail-table").jqGrid('appendPostData', {
								"id" : $(target).attr("rowid"),
							});
						$("#detail-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
						$("#detailDlg").dialog("open");
					},
					getFilterParam:function(){
						var _this=this;
						return{
								"name" : _this.name,
								"startTime": _this.startTime ? formatTime(_this.startTime) : "",
								"endTime":_this.endTime ? formatTime(_this.endTime) : "",
								"state":_this.state,
								"type":_this.type,
								"authcode":"_Train_SummaryClassTimeStatistic_REPORT_MGR"
							};
					},
					init:function(){
						//*********************************************************************//初始化
						$("#detailDlg").dialog({
							closeText : ""+getLanguage("0000_close")+"",
							autoOpen : false,
							width : getContentWidth()*0.6,
							modal : true,
							appendTo : "form",
							resizable : true,
							title : ""+getLanguage("auto_2781")+"",
							buttons : [
									{
										text : "<spring:message code='0000_ok'/>",
										"class" : "btn btn-primary btn-minier",
										click : function() {
											$(this).dialog("close");
										}
									},
									{
										text : "<spring:message code='0000_cancle'/>",
										"class" : "btn btn-default btn-minier",
										click : function() {
											$(this).dialog("close");
										}
									} ],
							close : function() {
							}
						});
						$("#detail-table").cacheGrid({
							url : "/mainFrame/trainWeb/queryTeacherClassTimeDetail",
							datatype : 'local',
							mtype : 'post',
							height : 250,
							width : getContentWidth() *0.58,
							postData:{
								"querycolumn" : JSON.stringify([ 'id','name',"from","perTime","applyData"]),
								"idcolumn" : "id"
							},
							colNames : [ 'id',''+getLanguage('auto_2783')+'',''+getLanguage('auto_2784')+'',""+getLanguage("auto_2782")+"",""+getLanguage("auto_2773")+""],
							colModel : [ {
								name : 'id',
								hidden : true,
								width : 100
							},
							{
								name : 'name' 
							},{
								name : 'from' 
							},{
								name : 'perTime' 
							},{
								name : 'applyData' 
							}],
							toolbar : [ false, "top" ],
							viewrecords : true,
							rowNum : 30,
							rowList : [ 30, 50, 100 ],
						    sortname: "name",
			                sortorder: "desc",
							pager : $("#detail-pager"),
							multiselect : false,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							},
							gridComplete: function () {
				                //合并单元格
								/*  app.rows = this.p.rowNum;
				                 app.sortname = this.p.sortname;
				                 app.order = this.p.sortorder; */
				            }
						}, "detail_cache");
						$("#detail-table").jqGrid('navGrid', "#detail-pager", { //navbar options
							edit : false,
							add : false,
							search : false,
							del : false,
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						});
						//*********************************************************************//
					}
				}
			});
			
			$("#grid-table").cacheGrid({url : postUrl,
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
				postData : postData,
				colNames : [ 'id',''+getLanguage('4000_42')+'',''+getLanguage('auto_2785')+'',""+getLanguage("4000_07")+""],
				colModel : [ {
					name : 'id',
					hidden : true,
					width : 100
				},
				{
					name : 'name' 
				},{
					name : 'totalTime' 
				},{
					name : 'operation',
					sortable:false,
					formatter : function(cellvalue,options, rowObject) {
						var detailFunc="onclick=openTeacherDetail(this)";
						var editBtn = "<div class='btn-group'> "
									+ "<button   type='button' class='btn btn-primary btn-sm '" + detailFunc +" rowid= '" + rowObject[0] + "'>"+getLanguage("auto_2008")+"</button>"
									+ "</div>";

						return editBtn;
					}
				}],
				toolbar : [ false, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				sortname: "name",
				sortorder: "desc",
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
			}, "report_summaryTeacher_statistic_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});

			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			teacherApp=app;
			app.init();
			app.reload();
		});
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
		function openTeacherDetail(target){
			//传入id
			$("#detail-table").jqGrid('appendPostData', {
					"id" : $(target).attr("rowid"),
					"startTime": teacherApp.startTime ? formatTime(teacherApp.startTime) : "",
					"endTime":teacherApp.endTime ? formatTime(teacherApp.endTime) : ""
				});
			$("#detail-table").jqGrid('setGridParam', {
					datatype : 'json',
					page:1
				}).trigger('reloadGrid');
			$("#detailDlg").dialog("open");
		}
	</script>
</body>
</html>
