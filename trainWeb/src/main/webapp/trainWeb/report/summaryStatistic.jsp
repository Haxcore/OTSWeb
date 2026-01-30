<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_1975"/></title>
<style>
	.reportDatepicker .el-input__inner{
		height: 30px !important; 
	}
	.el-input__icon{
		line-height: 30px !important;
	}	
	.el-date-editor .el-input{
		width: 100%;		
	}
	.OTS_filter .OTS_filterItem{
		margin-bottom: 10px;
	}
</style>

<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
</head>
<body>
	<form>
		<div id="summary">
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px; margin-bottom: 10px;">
				<div class="OTS_filter">
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="auto_2461"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_name" v-model="userName" readonly="readonly" v-on:click="selectUser"  placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"  style="padding-left: 0"> 
									<spring:message code="2001_10"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_dep" v-model="depName" readonly="readonly" v-on:click="selectDep"  placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="auto_1695"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_vname" v-model="visitorName" readonly="readonly" v-on:click="selectVisitor"  placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="1000_2"/>
							</label>
							<div class="col-md-9">
								<input type="text" id="filter_company" v-model="companyName" readonly="readonly" v-on:click="selectCompany"  placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>	
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
								<spring:message code='0000_starttime'/>
							</label>
							<div class="col-md-9 reportDatepicker">
								<el-date-picker style="width: 100%;" v-model="startTime" type="date" name="endTime" placeholder="<spring:message code='0000_starttime'/>"  :picker-options="pickerOptions0"></el-date-picker>
							</div>
						</div>
					</div>
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
								<spring:message code='0000_endtime'/>
							</label>
							<div class="col-md-9 reportDatepicker">
								 <el-date-picker style="width: 100%;" v-model="endTime" type="date" name="endTime" placeholder="<spring:message code='0000_endtime'/>"  :picker-options="pickerOptions1"></el-date-picker>
							</div>
						</div>
					</div>
					<div class="col-md-3 OTS_filterItem">
						<div class="row-fluid ">
							<label class="col-md-3 control-label no-padding-right"> 
									<spring:message code="4000_28"/>
							</label>
							<div class="col-md-9">
								<div>
									<select v-model="state" class="col-md-12">
										<option value="-1"><spring:message code="auto_1263"/></option>
										<option value="0" ><spring:message code="1000_incumbency"/></option>
										<option value="1"><spring:message code="1000_dimission"/></option>
									</select>
								</div>
							</div>
						</div>
					</div>
					<div class="col-md-3 OTS_filterItem" style="margin-top: 5px; float: right;">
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
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
	<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />   

	<script type="text/javascript">
		$(function() {
			var langStr = getLangCode();
			if(langStr === "EN"){
				ELEMENT.locale(ELEMENT.lang.en);
			}
			// 表格的一些配置项
			var postUrl = "/mainFrame/trainWeb/summaryStatisticTableList";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id','name',"totalScore",'summaryScore',"summaryUseTime" ]),
					"idcolumn" : "id"
				};

			var app=new Vue({
				el:"#summary",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						userName:"",
						name:"",
						user:[],
						pickerOptions0:{},
						depName:"",
						deps:[],
						visitorName:"",
						visitor:[],
						companyName:"",
						company:[],
						startTime:"",
						endTime:"",
						state:"-1",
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
					}
				},
				methods:{
					selectUser:function(e){
						var _this=this;
						const IDS = _this.user.map(el=>{return el.id})
						const NAMES = _this.user.map(el=>{return el.name})
	        			OpenselecteEmployee(function(data){
							_this.user=data;
	        				var names="";
	        				for(var i=0;i<data.length;i++){
	        					names+=data[i]["name"]+";";
	        				}
	        				_this.userName=names;
	        				
						},null,true,IDS,NAMES,[],"_Train_SummaryStatistic_REPORT_MGR");
					},
					selectDep:function(e){
						var _this=this;
						OpenSelecteMulDep(function(data) {

							_this.deps=JSON.stringify(data);
							_this.depName="";
							for(var i=0;i<data.length;i++){
								_this.deps=data;
								_this.depName+=data[i]["value"]+";";
								
							}
						});
					},
					selectVisitor:function(e){
						var _this=this;
	        			OpenselecteVisitor(function(data){
							_this.visitor=data;
	        				var names="";
	        				for(var i=0;i<data.length;i++){
	        					names+=";"+data[i]["name"];
	        				}
	        				_this.visitorName=names;
	        				
						});/* 打开人员选择窗口 */ 
					},
					selectCompany:function(e){
						var _this=this;
						OpenSelecteMulVisitorCompany(function(data) {
							_this.company=data;
							_this.companyName="";
							for(var i=0;i<data.length;i++){
								_this.companyName+=data[i]["value"]+";";
								
							}
						});
					},
					query:function(e){
						this.reload();
					},
					clear:function(e){
						this.startTime="";
						this.endTime="";
						this.userName="";
						this.user=[];
						this.deps=[];
						this.depName='';
						this.visitorName="";
						this.visitor=[];
						this.company=[];
						this.companyName='';
					},
					exportData:function(e){
						var _this=this;
						if(!(this.user && this.user.length > 0)&&!(this.deps && this.deps.length > 0) && !(this.visitor && this.visitor.length > 0)&&!(this.company && this.company.length > 0)){
		 	                OpenMsgDlg(""+getLanguage("auto_2404")+" ");
							return;
						}
						OpenExportDlg(function(param){
							  
							  var filter= _this.getFilterParam();
			                  filter["sord"] = _this.order;
			                  filter["sidx"] = _this.sortname;
			                  //filter["type"] = param["type"];
			                  if (param["type"] != "all") { 
			                	  filter["end"] =  param["end"] ;
			                     filter["start"] =  param["start"] ;
			                     filter["rows"] =  parseInt(_this.rows);// * (parseInt(param["end"]) - parseInt(param["start"]) + 1);    
			                  } 
			                  turnpage('/mainFrame/trainWeb/exportTrainSummaryStatisticForm', filter);
						});
					},
					print: function() {
						var _this = this;
						console.error(""+getLanguage("auto_2405")+"")
						// 避免清空数据之后打印出错
						if(!(this.user && this.user.length > 0)&&!(this.deps && this.deps.length > 0) && !(this.visitor && this.visitor.length > 0)&&!(this.company && this.company.length > 0) ){
							OpenMsgDlg(""+getLanguage("auto_2404")+" ");
							return;
						}
						 // window.open(  "/mainFrame/trainWeb/print.jsp");
						OpenExportDlg(function(param){
							var filter= _this.getFilterParam();
			                 filter["sord"] = _this.order;
			                 filter["sidx"] = _this.sortname;
			              // 选择打印全部
						  	if(param.type !== "all"){
						  		// 选择打印部分
						  		filter["start"] =  param["start"] ;
						  		filter["end"] =  param["end"] ;
		                     	filter["rows"] =  parseInt(_this.rows);  
						  	} 
						  	var colNames = [ 'id',''+getLanguage('4000_42')+'',''+getLanguage('auto_2406')+'',''+getLanguage('auto_2407')+'',''+getLanguage('auto_2409')+''];
							var colModel = [
								{
									name : 'id',
									hidden : true,
									width : 100
								},
								{
                                    name : 'name',
                                    sortable: false
								},{
									name : 'totalScore'
								},{
									name : 'summaryScore'
								},{
									name : 'summaryUseTime',
									formatter : function(cellvalue,options, rowObject) {
										return  formatSeconds(cellvalue);
                                    },
                                    sortable: false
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
						  	openPrintPage({
						  		"url": postUrl,
						  		"filter": filter,
						  		"gridConfig": gridConfig
						  	}, time)
					  	 	window.open(  "/mainFrame/trainWeb/print.jsp?v="+time);
						});
					},
					getFilterParam: function(){
						var _this=this;
						return {
							"name" : _this.name,
						 	"user":JSON.stringify(_this.user),
						 	"deps":JSON.stringify(_this.deps),
						 	"visitor":JSON.stringify(_this.visitor),
						 	"company":JSON.stringify(_this.company),
							"startTime": _this.startTime ? formatTime(_this.startTime) : "",
							"endTime":_this.endTime ? formatTime(_this.endTime) : "",
							"state":_this.state,
							"loadOnce":true,
							"authcode":"_Train_SummaryStatistic_REPORT_MGR"
						};
					},
					reload:function(){
				
						var _this=this;
						if(!(this.user && this.user.length > 0)&&!(this.deps && this.deps.length > 0) && !(this.visitor && this.visitor.length > 0)&&!(this.company && this.company.length > 0)){
		 	                OpenMsgDlg(""+getLanguage("auto_2404")+" ");
							return;
						}
						var param = _this.getFilterParam();
							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', param);
							$("#grid-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					}
				}
			});
			
			$("#grid-table").cacheGrid({ 
				url : postUrl,
				datatype : 'local',
				mtype : 'post',
				height : 250,
				loadonce:true,
				width : getContentWidth() - 30,
				postData : postData,
				colNames : [ 'id',''+getLanguage('4000_42')+'',''+getLanguage('auto_2406')+'',''+getLanguage('auto_2407')+'',getLanguage('auto_2409')],
				colModel : [ {
					name : 'id',
					hidden : true,
					width : 100
				},
				{
                    name : 'name' ,
                    sortable: false
				},{
					name : 'totalScore' ,
					sorttype:"float"
				},{
					name : 'summaryScore' ,
					sorttype:"float"
				},{
					name : 'summaryUseTime' ,
					formatter : function(cellvalue,options, rowObject) {
						return  formatSeconds(cellvalue);
                    },
                    sortable: false
				}],
				toolbar : [ false, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				rownumbers:true,//显示序号
				rownumWidth:100,//设置序号列的宽度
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
			}, "report_summary_statistic_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", {
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});

			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		});
		function openDetail(target){
			//打开详情页面
			var type=$(target).attr("rowType");
			if(type==="exam"){
				if($(target).attr("rowCheck")==="false"){
					
					//、、OpenMsgDlg(""+getLanguage("auto_2395")+"");
					//return;
				}
				var param={"id":$(target).attr("rowid"),"memberId":""};
				window.top.openExaminationReport(param);
			}else if(type==="course"){
				window.top.OpenCoursecourseTaskList({
					"id" : $(target).attr("rowUser"),
					"courseId" : $(target).attr("rowParent")

				});
			}else if(type==="naire"){
				
				window.top.openQuestionnarieView({"id" : $(target).attr("rowParent") ,"answerid":  $(target).attr("rowid")});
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
