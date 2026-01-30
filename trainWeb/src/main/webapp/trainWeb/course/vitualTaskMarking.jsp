<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />  
		<style type="text/css">
			input[type="file"] {
			   position: absolute;font-size: 100px;left:0;right: 0;top: 0;opacity: 0;width:48px;heigth:29px
			}
			.ui-jqgrid .ui-jqgrid-bdiv{
				overflow-x: hidden;
			}
			#pg_vitualTablenav #vitualTablenav_left{
				width: auto !important;
			}
		</style>
</head>
	<body>
		<form>
			<div class="container-fluid  form-horizontal " style="margin-top: 5px">
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-9">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="queryVitual">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearVitual">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<table id="vitualTable"></table>
			<div id="vitualTablenav"></div>

		</form>
		<div id="evaluateDlg" style="display:none">
			<div class="container-fluid  form-horizontal " style="margin-top: 5px">
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filterEvaluate_name" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-9">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="queryEvalueate">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearScore">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<table id="evaluateTable"></table>
			<div id="evaluateTableNav"></div>
		</div>
		<div id="evaluateScoreDlg" style="display:none"><!-- action="https://jsonplaceholder.typicode.com/posts/" -->
			<div id="answer">
				
			</div>
		</div>
		
		<script type="text/javascript">
		var parentId = GetRequest()["id"];
		var taskId;
		var memberId;
		$(function(){
			$("#vitualTable").jqGrid(
				{
					url : '/mainFrame/trainWeb/Course/queryVirtualTask',
					datatype : 'local',
					mtype : 'post',
					width : $("html").width() - 10,
					postData : {
						"querycolumn" : JSON.stringify([ 'id', 
								"title","url","profile","operation"]),
						"idcolumn" : "id"
					},
					colNames : ['id',
							''+getLanguage('auto_964')+'',
							''+getLanguage('auto_960')+'', 
							''+getLanguage('auto_2052')+'',
							''+getLanguage('4000_07')+' ', 
							],
					colModel : [
							{
								name : 'id',
								editable : true,
								hidden:true
							},
							{
								name : 'title',
								editable : true,
								width : 400,
								classes: "tomit"
							},
							{
								name : 'url',
								editable : false,
								hidden:true
							},
							{
								name : 'profile',
								editable : false,
								width : 400,
								classes: "tomit"
							},
							{
								name : 'operation',
								editable : false,
								width : 400,
								title:false,
								formatter : function(cellvalue,
										options, rowObject) {
							 
									var evaluate = "onclick=evaluateOpen(this)";
									var checkAttachment = "onclick=evaluateOpen(this)";
									return  '<div class="btn-group" >' +
									"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluate + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1697")+"</button></div></div>"
									;
								}
							} ],
					viewrecords : true,
					//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
					sortable: true,
					sortname: 'title', //设置默认的排序列
					sortorder: 'asc',
					rowList : [ 30, 60,100 ],
					pager : $("#vitualTablenav"),
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							updatePagerIcons(table);
						}, 0);
					}
				});
		$("#vitualTable").jqGrid('navGrid',"#vitualTablenav",
				{ //navbar options
					edit : false,
					add : false,
					search : false,
					del : false,
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
		$("#queryVitual").click(function(){
			reloadvitualjqgrid();
		})
		$("#clearVitual").click(function(){
			$(".filter_cell").val("");
		})
		
		reloadvitualjqgrid();
		});
		function reloadvitualjqgrid() {
			$("#vitualTable").jqGrid('appendPostData', {
				"id" : parentId,
				"name":$("#filter_name").val()
			});
			$("#vitualTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid')
		}
		var evaluateInit;
		function evaluateOpen(target) {
			debugger;
			taskId=$(target).attr("rowid");
			if(IsNull(evaluateInit)){
				
				//初始化人员列表
				evaluateInit=$("#evaluateTable").jqGrid(
						{
							url : '/mainFrame/trainWeb/Course/queryVirtualMember',
							datatype : 'local',
							mtype : 'post',
							height:getClientHeight()/2,
							width : getClientWidth()/1.3,
							//shrinkToFit:true,
							postData : {
								"querycolumn" : JSON.stringify([ 'id',
										"name","score","operation"]),
								"idcolumn" : "id"
							},
							colNames : ['id',
									''+getLanguage('4000_42')+'',
									""+getLanguage("auto_1743")+"",
									''+getLanguage('4000_07')+' ', 
									],
							colModel : [
									{
										name : 'id',
										editable : true,
										hidden:true
									}
									,
									{
										name : 'name',
										width : 300,
									},
									{
										name : 'score',
										width : 300,
									},
									{
										name : 'operation',
										hidden:true,
										sortable: false,
										width : 500,
										formatter : function(cellvalue,
												options, rowObject) {
									 		
											var evaluateCommitOpen =""; //"onclick=evaluateCommitOpen(this)";

											return  '<div class="btn-group" >' +
											"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluateCommitOpen + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2243")+"</button>"

											+"</div>"
											;
										}
									} ],
							viewrecords : true, shrinkToFit: false,
							rowNum : 30,
							//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
							sortable: true,
							sortname: 'name', //设置默认的排序列
							sortorder: 'asc',
							rowList : [ 30, 60,100 ],
							pager : $("#evaluateTableNav"),
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							},
					   		gridComplete: function () {
					            $(".head-pic").each(function (index, value) {      	
					                $(value).qtip({
					                    content: {
					                        text: $("<img width=400 height=400 src=" + $(value).attr("src") + "  ></img>")
					                    }, style: {
					                        classes: 'qtip-light'
					                    }
					                });

					            });
					        }
						});		
				$("#evaluateTable").jqGrid('navGrid',"#evaluateTableNav",
						{ //navbar options
							edit : false,
							add : false,
							search : false,
							del : false,
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						});
				//初始化评分窗口
				$("#evaluateScoreDlg").dialog({
			                autoOpen: false,
			            	width:getClientWidth()/3,
			            	height:getClientHeight()/2,
			                title: ""+getLanguage("auto_2139")+"",
			                modal: false,
			                appendTo: "form",
			                draggable: true,
			                resizeable: true,
			                buttons:
			                	[
			                        {
			                        	text:"<spring:message code='0000_ok'/>",
			                            "class": "btn btn-primary btn-minier",
			                            click: function () {
			                            	dlgScore.submitUpload();
			                            }
			                        },/*button确定  */
			         				{
			                        	  text:"<spring:message code='0000_cancle'/>",
			                            "class": "btn btn-default btn-minier",
			                            click: function () {
			                                $(this).dialog("close");
			                            }
			                        }
			                    ],/* 按钮 */
			                close: function () {

			                }
			            });
				   //初始化人员列表窗口
				   $("#evaluateDlg").dialog({
		                autoOpen: false,
		            	width:getClientWidth()/1.2,
		                title: ""+getLanguage("auto_2230")+"",
		                modal: true,
		                appendTo: "form",
		                draggable: true,
		                resizeable: true,
		                //show: 'fade',
		                ////hide: 'fade',
		                buttons:
		                	[
		                        {
		                        	text:"<spring:message code='0000_ok'/>",
		                            "class": "btn btn-primary btn-minier",
		                            click: function () {
		                            	//evaluateCommitOpen();
		                            	 $(this).dialog("close");
		                            }
		                        },/*button确定  */
		         				{
		                        	  text:"<spring:message code='0000_cancle'/>",
		                            "class": "btn btn-default btn-minier",
		                            click: function () {
		                                $(this).dialog("close");
		                            }
		                        }
		                    ],/* 按钮 */
		                close: function () {

		                }
		            });

					$("#queryEvalueate").click(function() {
						evaluateReload();
					});
					$("#clearScore").click(function(){
						$(".filter_cell").val("");
					})

			}
			
		   	$("#evaluateTable").jqGrid('clearGridData');
			$("#evaluateTable").jqGrid('appendPostData', {
				"id" : parentId,
				"taskId":taskId
			});
			$("#evaluateTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
			$("#evaluateDlg").dialog("open");
			
		}
		function evaluateCommitOpen(target){
			debugger;
			memberId=$(target).attr("rowid");
			PostRequest("/mainFrame/trainWeb/Course/getVitualMemberInfo",function(data){
				
					$("#evaluateScoreDlg").dialog("open");
				
			},{"memberId":memberId,"parentId":parentId,"taskId":taskId});
			

		}
		function evaluateCommite(){
			
		}
		function evaluateReload(){
		   	$("#evaluateTable").jqGrid('clearGridData');
			$("#evaluateTable").jqGrid('appendPostData', {
				"id" : parentId,
				"taskId":taskId,
				"name":$("#filterEvaluate_name").val()
			});
			$("#evaluateTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		 function resizeGirdPageHeight(w) {
			$("#vitualTable").setGridWidth(w - 45);
			resizeGirdHeight("vitualTable", 0);
		}
		</script>
	</body>
</html>
