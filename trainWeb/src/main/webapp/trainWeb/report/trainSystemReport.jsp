<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="../css/eui.js"></script>
	<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
	<link rel="stylesheet" href="../css/eui.css" />
	<style>
		.reportDatepicker.el-input__inner{
			height: 30px !important ;
		}
		.reportDatepicker.el-input__prefix{
			display: none;
		}
		.el-input__icon{
			line-height: 30px;
		}	
		.el-date-editor .el-input{
			width: 100%;		
		}
	</style>
</head>
	<body>
		<div id=trainSystemHistory>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px; margin-bottom: 10px;">
				<div class="row-fluid">
					<div class="col-md-3" style="margin-bottom: -5px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
									<spring:message code='auto_1763'/><spring:message code='4000_16'/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="userName"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: -5px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
									<spring:message code='2001_10'/><spring:message code='4000_16'/>
							</label>
							<div class="col-md-8">
								<input type="text" id="depName" v-model="depName"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="auto_1763"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" v-model="userNames" readonly="readonly" v-on:click="selectUser" placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="2001_10"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_dep" v-model="depNames" readonly="readonly" v-on:click="selectDep" placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<!-- <div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								有效性
							</label>
							<div class="col-md-8">
								<select id="filter_acccess" style="width: 100%" v-model="access">
									<option value="-1">全部</option>
									<option value="0">有效</option>
									<option value="1">无效</option>
								</select>
							</div>
						</div>
					</div> -->
					<div class="col-md-3">
							<div class="row-fluid ">
								<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code='x_0581'/>
								</label>
								<div class="col-md-8 reportDatepicker" >
									<el-date-picker value-format="timestamp" style="width:100%" v-model="startTime" type="date" name="startTime" placeholder="<spring:message code='0000_starttime'/>"  :picker-options="pickerOptions0"></el-date-picker>
								</div>
							</div>
					</div>
					<div class="col-md-3">
							<div class="row-fluid ">
								<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code='x_0582'/>
								</label>
								<div class="col-md-8 reportDatepicker"  >
									<el-date-picker value-format="timestamp" v-model="endTime" style="width:100%" type="date"  name="endTime" placeholder="<spring:message code='0000_endtime'/>"  :picker-options="pickerOptions1"></el-date-picker>
								</div>
							</div>
					</div>
					<div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message code="4000_28"/>
							</label>
							<div class="col-md-8">
								<select  style="width: 100%" v-model="estate">
									<option value=""><spring:message code="auto_1263"/></option>
									<option value="0" ><spring:message code="1000_incumbency"/></option>
									<option value="1"><spring:message code="1000_dimission"/></option>
								</select>
							</div>
						</div>
					</div>
					<div class="col-md-3" style="float: right;">
						<div class="btn-group pull-right">
							<button class="btn btn-sm btn-primary " type='button'  v-on:click="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-sm btn-default " type='button'  v-on:click="clear"><spring:message code="0000_clear"/></button>
							<button class="btn btn-sm btn-primary"  type='button'  v-on:click="exportData"><spring:message code="z_0026"/></button>
							<button class="btn btn-sm btn-primary"  type='button'  v-on:click="print"><spring:message code="auto_841"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
		<div>
			<table id="grid-table"></table>
			<div id="grid-pager"></div>
		</div>
	</body>
	<script type="text/javascript">
		$(function() {
			var langStr = getLangCode();
			if (langStr === "EN") {
				ELEMENT.locale(ELEMENT.lang.en);
			}
			// 表格的一些配置项
			var postUrl = "/mainFrame/trainWeb/selInductionSystemCreditsReport";
			var postData = {
					"querycolumn" : JSON.stringify([ 'id','dep','userName','name', 'type','courseHour', 'useTime', 'score', 'answerId', 'trainid','overTime','abandon','liveDate','option']),
					"idcolumn" : "id"
				};
			var app=new Vue({
				el:"#trainSystemHistory",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						type:-1,
						access:-1,
						userName:"",
						userNames:[],
						user:[],
						depName:"",
						depNames:[],
						deps:[],
						startTime:'',
						endTime:'',
						estate:'',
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
						            return time.getTime(); //如果没有后面的-8.64e7就是不可以选择今天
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
							let ids=[];
							let names=[];
							data.forEach(e=>{
								ids.push({"id":e.id});
								names.push(e.name);
							})
							_this.userNames=names.toString();;
							_this.user=data;
						},null,true,IDS,NAMES,[],"_Train_TrainSystem_REPORT_MGR");/* 打开人员选择窗口 */ 
					},
					selectDep:function(e){
						var _this=this;
						parent.OpenSelecteMulDep(function(data) {
							let ids=[];
							let names=[];
							data.forEach(e=>{
								ids.push(e.id);
								names.push(e.value);
							})
							_this.deps=data;
							_this.depNames=names.toString();;
						},{isMult:1});	
					},
					query:function(e){
						this.reload();
					},
					clear:function(e){
						Object.assign(this.$data,this.$options.data());
					},
					getFilter:(e)=>{
						return JSON.stringify(app.$data);
					},
					exportData:function(e){
						var _this=this;
						window.top.OpenexportlevelDlg(function(param){
							var filter = {data:_this.getFilter()};
							filter["sord"] = _this.sord;
							filter["sidx"] = _this.sidx;
							  filter["filetype"] = param['exportfiletype'];
					            filter["level"] = param["level"];
					            
					            
							if (param["type"] != "all") { 
								filter["end"] =  param["end"];
								filter["start"] =  param["start"];
								filter["rows"] =  parseInt(_this.rows);  
							}
							 if (param["type"] == "select") { 
									var ids = $("#grid-table").jqGrid('getGridParam', 'selarrrow');
									
									if (ids.length == 0) {
											OpenMsgDlg(getLanguage("z_0229"));
											return;
									}
				                	 filter["selectids"] = JSON.stringify(ids);
				                }
							 
							turnpage('/mainFrame/trainWeb/exportTrainSystemReport',filter);
						},  {
							"level": [{ "value": "1", "name": getLanguage("z_0216") },
								{ "value": "2", "name": getLanguage("z_0217") } 
								 ],
								"needShowExportType": ['1','2' ],
								"exportword":false,
								"exportexcel":true,
							});
					},
					print: function() {
						var _this = this;
						
						console.error(""+getLanguage("auto_2405")+"")
						// window.open(  "/mainFrame/trainWeb/print.jsp");
						window.top.OpenExportDlg(function(param){
							var filter = {data:_this.getFilter()};
								filter["sord"] = _this.order;
								filter["sidx"] = _this.sortname;
							//选择打印全部
							if(param.type !== "all"){
								//选择打印部分
								filter["start"] =  param["start"] ;
								filter["end"] =  param["end"] ;
								filter["rows"] =  parseInt(_this.rows);  
							} 
							var colNames=[getLanguage('2001_10'), getLanguage('auto_1763') + getLanguage('4000_16'), getLanguage('x_0354'), getLanguage('4000_18'), 
                            getLanguage('auto_2782'), getLanguage('x_0583'), getLanguage('2001_21'), getLanguage('auto_1809'), getLanguage('x_0473')];
							var colModel=[
								{
									name : 'dep',
									sortable:false,
								},
								{
									name : 'userName',
									sortable:false,
								},
								{
									name : 'name',
									classes: "tomit",
									sortable:false,
								}, 
								{
									name : 'type',
									formatter : function(cellvalue,options, rowObject) {
										let type='';
										switch (cellvalue) {
											case 'exam':
												type = getLanguage('3000_79');
												break;
											case 'course':
												type = getLanguage('4000_30');
												break;
											default:
												break;
										}
										return type;
									}
								},{
									name : 'courseHour',
									sortable:false,
								},
								{
									name : 'useTime',
									sortable:false,
								},
								{
									name : 'score',
									sortable:false,
								},
								{
									name : 'overTime',
									sortable:false,
								},
								{
									name : 'liveDate',
									sortable:false,
								}];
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
							window.open("/mainFrame/trainWeb/print.jsp?v="+time);
						});
					},
					reload:function(){
						const { startTime, endTime } = this.$data
						if(startTime && endTime && startTime > endTime){
							OpenMsgDlg(""+getLanguage("auto_2037")+"");
							return;
						}
						var param =JSON.stringify(this.$data);
						
						$('#grid-table').jqGrid("clearGridData");
						$("#grid-table").jqGrid('appendPostData', {data:param});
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
								width : getContentWidth() - 30,
								postData : postData,
								colNames : [ 'id', getLanguage('2001_10'), getLanguage('auto_1763') + getLanguage('4000_16'), getLanguage('x_0354'), getLanguage('4000_18'), 
                                getLanguage('auto_2782'), getLanguage('x_0583'), getLanguage('2001_21'), 'answerId', 'trainid', getLanguage('auto_1809'), getLanguage('x_0474'), 
                                getLanguage('x_0473'), getLanguage('4000_07')],
								colModel : [ {
									name : 'id',
									hidden : true,
								},
								{
									name : 'dep',
									sortable:false,
								},
								{
									name : 'userName',
									 
								},
								{
									name : 'name',
									classes: "tomit",
									 
								}, 
								{
									name : 'type',
									formatter : function(cellvalue,options, rowObject) {
										let type='';
										switch (cellvalue) {
											case 'exam':
												type = getLanguage('3000_79');
												break;
											case 'course':
												type = getLanguage('4000_30');
												break;
											default:
												break;
										}
										return type;
									}
								},
								{
									name : 'courseHour',
									sortable:false,
								},
								{
 
									name : 'useTime',
									sortable:false 
									
								},
								{
									name : 'score',
									sortable:false,
								},{
									name : 'answerId',
									sortable:false, hidden:true,
								},{
									name : 'trainid',
									sortable:false,hidden:true,
								},
								{
									name : 'overTime',
									 
								},
								{
 
 
									name : 'abandon',
									sortable:false,
									hidden:true,
									formatter : function(cellvalue,options, rowObject) {
										return cellvalue ? getLanguage('x_0477') : getLanguage('x_0476');
									}
								},
								{
									name : 'liveDate',
									sortable:false,
								},
								{
									name : 'option',
									sortable:false 
									 
									,
									formatter : function(cellvalue,options, rowObject) {
										var Fun = "onclick=openDetail(this)";
										 
										//var verssionButton= IsNull(GetRequest()["verssionId"]) ? "<button   type='button' class='btn btn-primary btn-sm'" + vessionUp + " rowid= '" + options.rowId + "'>"+getLanguage("auto_2085")+"</button>" : "";
										return		'<div class="btn-group table-btns" >' 
										 + "<button  type='button' class='btn btn-primary btn-sm'  " + Fun 
										  + " rowType='"+ rowObject[4]+ "'  answerid= '" + rowObject[8] + "'   trainid='" +  rowObject[9] + "'   >" + getLanguage('auto_655') + "</button>"
									 	 		+"</div>"
										;
									} 
								}],
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								multiselect : true,
								sortname: "overTime",
								sortorder: "desc",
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
							}, "report_train_history_cache");
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			app.reload();
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		});
		 
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
		
		function openDetail(target){


			
		 
				//打开详情页面
				var type=$(target).attr("rowType");
				if(type==="exam"){
					 
					var param={
								"id":$(target).attr("trainid"),
								"memberId":"",
								"canlookanswer": $(target).attr("rowCheck") || "1",
								"canlookscore": $(target).attr("rowCheckScore") || "1"
							};
					window.top.openExaminationReport(param);
				}else if(type==="course"){
					OpenCoursecourseTaskList({
						"id" : $(target).attr("answerid"),
						"courseId" : $(target).attr("trainid"),
						"userCheck":true
					});
				}else if(type==="naire"){
					
					openQuestionnarieView({"id" : $(target).attr("rowParent") ,"answerid":  $(target).attr("rowid")});
				}

			 
		}
		 
		
	</script>
</html>
