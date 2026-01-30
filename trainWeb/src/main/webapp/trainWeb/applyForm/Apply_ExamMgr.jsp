<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code='x_0273'/></title>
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
<body>
		<!-- /.row -->
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<%@ include file="./applyComponent.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
		<div id="nav">
			<!-- 上方过滤蓝，数据流向是单向，子组件更改无法传递给父组件-->
			<!-- <rangefilter :data="ranges" @range-change="rangeChange"></rangefilter> -->
			<!-- 子过滤蓝 -->
			<classfilter :data="data.filters" @submit="reload" @clearlove="clear"></classfilter>
			<div>
				<!-- 表格 -->
				<table id="grid-table"></table>
				<!-- 表格下方菜单栏 -->
				<div id="grid-pager"></div>
			</div>
		</div>
	<form></form>
	<script type="text/javascript">
	var langStr = getLangCode();
	if(langStr === "EN"){
		ELEMENT.locale(ELEMENT.lang.en);
	}
	 var nav= new Vue({
				el:"#nav",
				data:function(e)
				{
					return {
							data:{
								filters:{
									ranges:{
										picked:"1",//范围选择
										applyState:"",//单据类型选择
									},
									creater:"",
									applyid:"",
									applyStart:"",
									applyEnd:"",
									pickerOptions0: {        
										disabledDate: time => {

										         
										        }
										      },//picker0
									pickerOptions1: {
									        disabledDate: time => {

									        }
									     }//picker1

								}
	
							}

						};
				},
				methods:{
					clear:function(e){
						//清空过滤
						this.data.filters.applyid="";
						this.data.filters.applyStart="";
						this.data.filters.applyEnd="";
						this.data.filters.creater="";
					},
					reload:function(e)
					{
						 debugger;
						 var filt=this.data.filters;
						 var filterdata = {};

 				         filterdata["creater"] = filt.creater;
				         filterdata["tablefilter_tableid"] = filt.applyid;
				         filterdata["tablefilter_tableinitstart"] = filt.applyStart;
				         filterdata["tablefilter_tableinitend"] = filt.applyEnd; 
				         //filterdata["tablefilter_reftableid"] = $("#tablefilter_reftableid").val();
				         var range=this.data.filters.ranges.picked;
				         filterdata["range"]=this.data.filters.ranges.picked;
				         if(range=="1"){ //待办
				        	 filterdata["needtype"]="0";
				         }else{
				        	 filterdata["tablestate"]=this.data.filters.ranges.applyState;
				         }
				         filterdata["TableType"] = 'ApplyCheckExaminationTable';

							$('#grid-table').jqGrid("clearGridData");
							$("#grid-table").jqGrid('appendPostData', filterdata);
							$("#grid-table").jqGrid('setGridParam', {
								datatype : 'json'
							}).trigger('reloadGrid');
					},
					rangeChange:function(params){
						 //改变范围选择值
						 this.ranges.picked=params;
					},
					init:function(){
						//表格初始化
					 
						
						$("#grid-table").jqGrid({
									
									url : '/mainFrame/workflow/querytablelist',
									datatype : 'local',
									mtype : 'post',
									height : getClientHeight() -240,
									width : getContentWidth() - 30,
									  postData: { "querycolumn": JSON.stringify(['id','trainGoal', 'statecode','state', 'fromtype','from',  'name', 'departmentname', 'inittime', 'actionname', 'next']), "idcolumn": "id" },
						                colNames: [''+getLanguage('auto_1520')+'',''+getLanguage('3000_135')+'', 'reallystate',''+getLanguage('4000_28')+'',  ''+getLanguage('auto_1991')+'',''+getLanguage('auto_1992')+'', ''+getLanguage('auto_1517')+'', ''+getLanguage('auto_1521')+'', ''+getLanguage('auto_1522')+'', ''+getLanguage('auto_1523')+'', ''+getLanguage('auto_1524')+''],
						                colModel: [
						                                {name: 'id', width: 140, formatter: function (cellvalue, options, rowObject) {
						                                         var Fun = "onclick=openTable(this,ApplyExamMgrReload)";
						                                        return "<span callback='reloadjqgrid' class='linktext' " + Fun + "   type='ApplyCheckExaminationTable' tableid= " + options.rowId + " >" + cellvalue + "</span>";  
						                                         
						                                    }, editable: true
						                                },
						                                { name: 'trainGoal', width: 60, editable: true,hidden:true },
						                                { name: 'statecode',hidden:true, width: 60, editable: true },
						                                { name: 'state', width: 60, editable: true },
						                                { name: 'fromtype', width: 60, editable: true },
						                                { name: 'from', width: 60, editable: true },
						                                { name: 'name', width: 80, editable: true,sortable:false },
						                                { name: 'departmentname', width: 80, editable: true,sortable:false },
														{ name: 'inittime', width: 80, editable: true }, 
														{ name: 'actionname', sortable: false, width: 80, editable: true }, 
														{ name: 'next', sortable: false, width: 90, formatter: function (cellvalue, options, rowObject) {
															 if(rowObject[2] == "2"||
						                                			 rowObject[2] == "3" )
					                                    		 {
					                                    		 return "";
					                                    		 }
						                                         var Fun = "onclick=openNextDealEmployeeDetail(this)";
						                                         return "<a href='#' " + Fun + " rowid= " + options.rowId + " >"+getLanguage("auto_940")+"</a>";
						                                     }, editable: true
						                                 }
						                ],
									viewrecords : true,
									rowNum : 30,
									rowList : [ 30, 50, 100 ],
									pager : $("#grid-pager"),
									sortname: "inittime",
						            sortorder: "desc",    
									multiselect : true,
									loadComplete : function() {
										var table = this;
										setTimeout(function() {
											updatePagerIcons(table);
										}, 0);
									}
								});
						//初始化下方菜单栏
						$("#grid-table").jqGrid('navGrid',"#grid-pager",{
							
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() { 
								},
								addfunc : function() { 
								},
								del :false,
								delfunc : function() { 
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
						});
						this.reload();
					}
				},	
				mounted:function(){
					//初始化表格、下方菜单栏
					this.init();
					window.ApplyExamMgrReload=this.reload;
				}
			});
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
