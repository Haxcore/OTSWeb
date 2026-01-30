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
		<div id=trainCommentReport>
			<div class="container-fluid  form-horizontal " style="margin:12px 0;">
				<div class="row-fluid">
					<div class="col-md-3">
						<label class="col-md-4 control-label no-padding-right"> 
							<spring:message code="auto_2482"/>
						</label>
						<div class="col-md-8">
							<select  style="width: 100%" v-model="targetType">
								<option value="0" selected><spring:message code="3000_78"/></option>
								<option value="1" ><spring:message code="4000_30"/></option>
								<option value="2"><spring:message code="auto_1659"/></option>
								<option value="all" ><spring:message code="4000_08"/></option>
							</select>
						</div>
					</div>

					<div class="col-md-3">
						<label class="col-md-4 control-label no-padding-right"> 
							<spring:message code="auto_2779"/>
						</label>
						<div class="col-md-8">
							<input type="text" v-model="name"class="col-md-12 filter_cell" placeholder="<spring:message code='auto_2531'/>" />
						</div>
					</div>
				 
					 
				 
					<!-- <div class="col-md-3" style="margin-bottom: 10px">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
									<spring:message code="2001_10"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_dep" v-model="depNames" readonly="readonly" v-on:click="selectDep" placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div> -->
				 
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
			<table id="grid-comment-table"></table>
			<div id="grid-comment-pager"></div>
		</div>
	</body>
	<script type="text/javascript">
		$(function() {
			 
			// 表格的一些配置项 
			var postUrl = "/mainFrame/trainWeb/selTrainCommentReport";
			var postData = {
					"querycolumn" : JSON.stringify(['id','type','code','name','source','overRate','option' ]),
					"idcolumn" : "id"
				};

			//班级
			var classPostData = {
				"querycolumn": JSON.stringify([
					'id',
					'creater',
					'createrId',
					'avgOverRate',
					'avgTaskConentItems',
					'avgManageRate',
					'taskContentRate',
					'teachingRate',
					'arrangeRate',
					'serviceRate',
					'materialsRate',
					'siteFacilityRate',
					'teachOrganizationRate',
					'helpfulnessRate',
					'strictRate',
					'recommendabilityRate',
					'impressionContent',
					'suggestionsContent',
					'createtime']),
				"idcolumn": "id"
			};

			//班级任务详情
			var classTaskDetailPostData = {
				"querycolumn": JSON.stringify([
					'id',
					'type',
					'task',
					'necessityRate',
					'avgOverRate',
					'pertinenceRate',
					'processRate',
				]),
				"idcolumn": "id"
			};


			//课程
			var coursePostData = {
				"querycolumn": JSON.stringify([
					'id',
					'creater',
					'createrId',
					'avgOverRate',
					'avgTaskConentItems',
					'avgTeachConentItems',
					'avgManageRate',
					'taskContentRate',
					'teachingRate',
					'arrangeRate',
					'serviceRate',
					'materialsRate',
					'siteFacilityRate',
					'teachOrganizationRate',
					'helpfulnessRate',
					'strictRate',
					'recommendabilityRate',
					'impressionContent',
					'suggestionsContent',
					'createtime']),
				"idcolumn": "id"
			};

			//课程任务详情
			var courseTaskPostData = {
				"querycolumn": JSON.stringify([
					'id',
					'type',
					'task',
					'necessityRate',
					'pertinenceRate',
					'processRate'
				]),
				"idcolumn": "id"
			};

			//课程讲师评价详情
			var courseLecturePostData = {
				"querycolumn": JSON.stringify([
					'id',
					'name',
					'type',
					'knowledgeRate',
					'attitudeRate',
					'interactionRate',
					'flexibleRate',
					'explainRate',
				]),
				"idcolumn": "id"
			};


			//讲师评价详情
			var lectureDetailPostData = {
				"querycolumn": JSON.stringify([
					'id',
					'name',
					'avgTeacherRate',
					'knowledgeRate',
					'attitudeRate',
					'interactionRate',
					'flexibleRate',
					'explainRate',
					'createtime']),
				"idcolumn": "id"
			};
			



			var exportTableParames = JSON.stringify({
				"commentTable": JSON.stringify(postData),//培训评估报表
				"classTable": JSON.stringify(classPostData),//班级评估详情报表
				"classTaskDetailTable": JSON.stringify(classTaskDetailPostData),//班级任务评估详情报表

				"courseTable": JSON.stringify(coursePostData),//课程评估详情报表
				"courseTaskTable": JSON.stringify(courseTaskPostData),//课程任务评估详情报表
				"courseLectureTable": JSON.stringify(courseLecturePostData),//课程讲师评估详情报表

				"lectureDetailTable": JSON.stringify(lectureDetailPostData),//讲师评估详情报表 

			});//导出、打印时可供选择的表数组


			var app=new Vue({
				el:"#trainCommentReport",
				data:function(){
					return {
						rows:0,
						order:"",
						sortname:"",
						targetType:'0',
						name:"",
					 
					}
				},
				methods:{
					// selectUser:function(e){
					// 	var _this=this;
						 
					// 	OpenselecteEmployee(function(data){
					// 		let ids=[];
					// 		let names=[];
					// 		debugger;
					// 		data.forEach(e=>{
					// 			ids.push({"id":e.id});
								
					// 			names.push(e.name);
					// 		})
					// 		_this.userNames=names.toString();;
					// 		_this.user=data;
					// 	},null,true,[],[],[],"_Train_TrainSystem_REPORT_MGR");/* 打开人员选择窗口 */ 
					// },
					// selectDep:function(e){
					// 	var _this=this;
					// 	parent.OpenSelecteMulDep(function(data) {
					// 		let ids=[];
					// 		let names=[];
					// 		debugger;
					// 		data.forEach(e=>{
					// 			ids.push(e.id);
					// 			names.push(e.value);
					// 		})
					// 		_this.deps=data;
					// 		_this.depNames=names.toString();;
					// 	},{isMult:1});	
					// },
					query:function(e){
						this.reload();
					},
					clear:function(e){
						Object.assign(this.$data,this.$options.data());
					},
					getFilter:(e)=>{
						return {...app.$data};
					},
					exportData:function(e){
						
						var _this=this;

						var filter = {..._this.getFilter(),rows:null};
						window.top.OpenexportlevelDlg(function(param){
							
							
							filter["exportTableParames"] = exportTableParames;
							filter["sord"] = _this.sord;
							filter["sidx"] = _this.sidx;
							filter["filetype"] = param['exportfiletype'];
					        filter["level"] = param["level"];
					            
					            
							if (param["type"] != "all" && param["type"] != "select") { 
								filter["commentEnd"] =  param["end"];
								filter["commentStart"] =  param["start"];
								filter["rows"] =  parseInt(_this.rows);  
							}
							 if (param["type"] == "select") { 
									var ids = $("#grid-comment-table").jqGrid('getGridParam', 'selarrrow');
									
									if (ids.length == 0) {
											OpenMsgDlg(getLanguage("z_0229"));
											return;
									}
				                	 filter["selectids"] = JSON.stringify(ids);
				                }
							 
							turnpage('/mainFrame/trainWeb/exportTrainCommentReport',filter);
						},  {
							"level": filter.targetType != '2' ? [{ "value": "1", "name": getLanguage("z_0216") },
								{ "value": "2", "name": getLanguage("z_0217") },
								{ "value": "3", "name": getLanguage("z_0218") },
								] : [{ "value": "1", "name": getLanguage("z_0216") },
								{ "value": "2", "name": getLanguage("z_0217") },
								],
								"needShowExportType": filter.targetType != '2' ? ['1','2','3' ] : ['1','2'],
								"exportword":false,
								"exportexcel":true,
							});
					},
					print: function() {
						var _this = this;
						
						window.top.OpenExportDlg(function(param){
							var filter = _this.getFilter();
								filter["sord"] = _this.order;
								filter["sidx"] = _this.sortname;
							//选择打印全部
							if(param.type !== "all"){
								//选择打印部分
								filter["start"] =  param["start"] ;
								filter["end"] =  param["end"] ;
								filter["rows"] =  parseInt(_this.rows);  
							} 
							var colNames=[ 'id','<spring:message code="0000_root"/>','<spring:message code="auto_638"/>','<spring:message code="4000_16"/>','<spring:message code="auto_1992"/>','<spring:message code="auto_2103"/>'];
							var colModel=[
								{
									name : 'id',
									hidden : true,
								},
								{
									name : 'type',
									sortable:false,
								},
								{
									name : 'code',
									sortable:false,
								},
								{
									name : 'name',
									sortable:false,
								},
								{
									name : 'source',
									sortable:false,
								},
								{
									name : 'overRate',
									sortable:false,
								},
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
							window.open("/mainFrame/trainWeb/print.jsp?v="+time);
						});
					},
					
					reload:function(){
							var param =this.$data;//JSON.stringify(this.$data);
							$('#grid-comment-table').jqGrid("clearGridData");
							$("#grid-comment-table").jqGrid('appendPostData', param);
							$("#grid-comment-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					}
				}
			});
			
			$("#grid-comment-table").cacheGrid({
								url : postUrl,
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : postData,
								colNames : [ 'id','<spring:message code="0000_root"/>','<spring:message code="auto_638"/>','<spring:message code="4000_16"/>','<spring:message code="auto_1992"/>','<spring:message code="auto_2103"/>','<spring:message code="4000_07"/>' ],
								colModel : [ {
									name : 'id',
									hidden : true,
								},
								{
									name : 'type',
									sortable:false,
								},
								{
									name : 'code',
									sortable:false,
								},
								{
									name : 'name',
									sortable:false,
								},
								{
									name : 'source',
									sortable:false,
								},
								{
									name : 'overRate',
									sortable:true,
								},
								{
									name : 'option',
									sortable:false,
									formatter : function(cellvalue,options, rowObject) {
										var Fun = "onclick=openCommentDetail(this)";
										return	'<div class="btn-group table-btns" >' 
										 + "<button  type='button' class='btn btn-primary btn-sm'  " + Fun 
										  + " rowType='"+ rowObject[1]+"' typeId='"+ rowObject[0]+ "' answerid= '" + rowObject[8] + "'   trainid='" +  rowObject[9] + "'> <spring:message code='auto_655'/> </button>"
									 	 		+"</div>"
										;
									} 
								}],
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-comment-pager"),
								multiselect : true,
								sortname: "overRate",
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
									app.sidx = this.p.sortname;
									app.sord = this.p.sortorder;
								}
							}, "report_train_comment_cache");
			$("#grid-comment-table").jqGrid('navGrid', "#grid-comment-pager", { //navbar options
				edit : false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			app.reload();
			setJqgridWidthAutoAttr("grid-comment-table", "grid-comment-pager");
			resizeGirdHeight("grid-comment-table");
		});
		 
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-comment-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-comment-table", "grid-comment-pager");
			resizeGirdHeight("grid-comment-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
		
		function openCommentDetail(target){
				//打开详情页面
				var type = $(target).attr("rowType");
				var typeId = $(target).attr("typeId");

				if(type === getLanguage("3000_78")){//"班级"
					openClassCommentDlg(function (params) {
						
					}, {id:typeId,from:'reportDlg'})
				}else if(type ===  getLanguage("auto_1659")){//"讲师"
					openTeacherCommentDetailDlg(function(){

					},{"lid":typeId,"type":'report'});
				}else if(type ===  getLanguage("4000_30")){//"课程"
					openCourseCommentDlg(function (params) {
						
					}, {id:typeId,from:'reportDlg'})
				}

			 
		}
		 
		
	</script>
</html>
