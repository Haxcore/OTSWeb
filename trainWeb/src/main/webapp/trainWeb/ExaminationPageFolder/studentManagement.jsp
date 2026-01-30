<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
</head>
<style>
	html{
		width: 100%;
    	overflow: hidden;
	}
	#student-table button{
		margin-left: 5px;
	}
</style>
<body>
 <form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>	
<div id="filter" class="row-fluid form-group">
		<div class="col-md-3">
		
		<div class="row-fluid ">
				<label class="col-md-4 control-label no-padding-right">
					 <spring:message code="4000_42"/>: </label>

				<div class="col-md-8">
					<input type="text" id="selectFilterText" class="col-md-12 filter_cell" />
				</div>

			</div>
			
			
		</div>
		
		 
		
		<div class="col-md-9">
			<div class="btn-group pull-right">
				<button  type='button' class="btn btn-primary " id="query_exam">
					<spring:message code="0000_query" />
				</button>

				<button class="btn btn-default " id="clear_exam">
					<spring:message code="0000_clear" />
				</button>


			</div>


		</div>
</div>
		
		
	<div class="btn-group" style="width: 100%">
		<button class="btn btn-primary btn-sm" type='button' id="importMember">
			<spring:message code="auto_1525" />
		</button>	
		
		<button type='button' id="addEmployee" class="btn btn-primary btn-sm">
			<spring:message code="0000_title_add" />
		</button>

	</div>
	<div>
		<table id="student-table"></table>
		<div id="student-pager"></div>
	</div>
	<!-- 增加模态框（Modal）人员与部门 -->
	<div id="addModal" style="display: none">
			<div class="form-group">
				<label><spring:message code="3000_8"/>: </label> <input id="addText" class="required input_cell input-need-check form-control"></input>
			</div>
			<div class="form-group">
				<label><spring:message code="auto_2338"/>: </label> <input id="addRemark" class="required input_cell input-need-check form-control"></input>
			</div>
	</div>
	<!-- 详细报告模态框-->
	<div id="reportModal" style="display: none">
			<div id="detailReport"></div>
	</div>
	<div id="EmployeeListDlg" style="display: none">
			<table id="EmployeeListDlg-table"></table>
			<div id="EmployeeListDlg-table-pager"></div>
	</div>
	</form>
</body>
<script type="text/javascript">
	var examinationID=sessionStorage.getItem("examinationId");
	var pState=parseInt(GetRequest()["pState"]);//考试发布状态
	function reloadstudent()
	{
		$('#student-table').jqGrid("clearGridData");
		$("#student-table").jqGrid('appendPostData', {

			"name" : $("#selectFilterText").val() 
		});

		$("#student-table").jqGrid('setGridParam', { datatype: 'json' }).trigger("reloadGrid");
	}
	$(function(){
		$("#student-table").jqGrid(
						{
							url : "selectExaminationMember",
							datatype : 'json',/* local不加载数据 xml/json加载数据 */
							mtype : 'post',
							forceFit: true,
							//autowidth : true,
							//width : getContentWidth(),
							 
							postData : {
								"querycolumn" : JSON.stringify([ 'id', "name","type","addtime","score","state","operation"]),
								"idcolumn" : "id","id":examinationID
							},
							colNames : [ 'ID', ""+getLanguage("4000_42")+"", ""+getLanguage("auto_1667")+"", ""+getLanguage("4000_27")+"",""+getLanguage("2001_38")+"",""+getLanguage("4000_28")+"",""+getLanguage("4000_07")+""],
							colModel : [ {
								name : 'id',
								index : "id",
								hidden : true,
								sortType : "int",
								width : 0
							}, {
								name : 'name',
							}, {
								name : 'type',
								width : 100
							}, {
								name : 'addtime',
									width : 100
							}, {
								name : 'score',
								width : 100
							}, {
								name : 'state',
								width : 100
							}, {
								name : 'operation',
								title:false,
								width: 200,
							} ],
							 
							viewrecords : true,
							rowNum : 30,
							rowList : [ 30, 50, 100 ],			
							sortname:"addtime",
							sortorder:'asc',
							pager : $("#student-pager"),
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							},
							gridComplete : function() { // 第二步：数据加载完成后 添加操作按钮  
								var ids = $("#student-table").jqGrid(
										'getDataIDs'); //获取表格的所有列
	
								for (var i = 0; i < ids.length; i++) {
									var id = ids[i];
									var nameText = $("#student-table").jqGrid(
											"getRowData", ids[i])["name"];
									var remarkText = $("#student-table").jqGrid(
											"getRowData", ids[i])["remark"];
									var editBtn = "<div class='btnBox'> "
											+ "<button type='button' class='btn btn-primary'  onclick=\"openDetailReportList('"
											+ id
											+ "')\" data-target='#updateModal'>"+getLanguage('auto_1697')+"</button>" //\后面双引号与单引号要分开
											+ "<button type='button' class='btn btn-normal' onclick=\"setDeleteValue('"
											+ id
											+ "')\" data-target='#deleteModal'>"+getLanguage('0000_title_del')+"</button></div>"
	
									$("#student-table").jqGrid('setRowData',
											ids[i], {
												operation : editBtn
											}); //给每一列添加操作按钮
								}//end for (var i = 0; i < ids.length; i++)
							}
						});
		$("#student-table").jqGrid('navGrid',"#student-pager",{
			edit : false,
			del : true,
			add : false,
			search : false,
			delfunc : function() {
				/* if(!!parseInt(sessionStorage.getItem("examPubState"))){
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return;
				} */
				 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
					 
					 var $jqgried = $("#student-table");
						var selectid = $jqgried.jqGrid(
								'getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							return;
						}
						var param = {
							"id" : JSON.stringify(selectid)
						};
						PostRequest("deleteExaminationMember",callback, param);
				 });
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});

		$("#importMember").click(function () {

			openImportModuleDlg(function (file,moduleCallBack) {

 				var formData = new FormData();
				formData.append("fromFile", file);
				formData.append("token", sGet("token"));
				formData.append("importType", "fromExam");
				formData.append("id", examinationID);
				console.log(formData);
				PostRequestPlugin({
					src: "/mainFrame/trainWeb/importStudentsDataFile",
					processData: false,
					contentType: false,
					needshowloading: true,
					data: formData,
					callback: function (data = {}) {
 
						if (data["result"] == 'Failed') {
							OpenBigMsgDlg(data["param"]);

						} else if (data["result"] == 'success') {
							reloadstudent();//刷新表格
							OpenMsgDlg(getLanguage("auto_1474"));
						}
					   
						if(moduleCallBack){
							moduleCallBack();
						}
						
					}
				})  




			}, {
				"downloadModuleDesc": getLanguage("z_0291"),
				"downloadModuleLink": "/mainFrame/trainWeb/downloadStuModule",
				"chooseFileModuleDesc": getLanguage("z_0292"),
			})
		});

		$("#query_exam").click(function() {
		 
			reloadstudent();
			
		});
		
		$("#clear_exam").click(function() {
			//模糊搜索
			 $(".filter_cell").val("");
			
		});
		reloadstudent();
		setJqgridWidthAutoAttr("student-table", "student-pager");
	 
	})	
	 
	 

	
	
	//返回处理函数
	function callback(data,target) {
		if(data["result"]=="success")
		{
			$("#student-table").jqGrid('setGridParam', {
				datatype : 'json',
				page:1
			}).trigger('reloadGrid');
			$(".input_cell").val(""); //清空输入框
			$(target).dialog("close");
		}else{
			OpenMsgDlg(data["param"]);
		}
	}
	//向模态框传值
	function setDeleteValue(id) {
		/* if(!!parseInt(sessionStorage.getItem("examPubState"))){
			OpenMsgDlg(""+getLanguage("auto_1807")+"");
			return;
		} */
		var ids=[];
		ids.push(id);
		OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(data){
			PostRequest("deleteExaminationMember",callback, data);
		}, {"id":JSON.stringify(ids)});
	}
	//打开详细报告列表窗口
	function openDetailReportList(id) {
		debugger;
		$("#EmployeeListDlg-table").jqGrid('appendPostData', {
			"id" :id,
			"parentId":GetRequest()["id"]
		});
		$("#EmployeeListDlg-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
		 
		
		$("#EmployeeListDlg").dialog("open");
		return;


	}
	//打开详细报告
	function openDetailReport(target) {
		//判断是否有报告
		//var e_Done=$("#student-table").jqGrid("getRowData",$(target).attr("reportId"));
		//if(e_Done['state']==""+getLanguage("4000_38")+""){
			var strs=target.split(",");
			var param={"id":strs[0],"memberId":""};
			if(strs[2]=="true"){
				window.top.openExaminationReport(param);
			}else{
				OpenMsgDlg(""+getLanguage("auto_1765")+"");
			}

/* 		}else{
			OpenMsgDlg(""+getLanguage("auto_1802")+"");
		} */

	}
</script>
<script type="text/javascript">
	//add模态框jqueryUI初始化
	$(function(){
		$("#addModal").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			appendTo:"form",
			resizable : true,
			buttons : [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {

							if (!$(".input-need-check").valid()){
								return;
							}
							var param = {
									"name" : $("#addText").val(),
									"remarks" : $("#addRemark").val()
							};
							//保存
							PostRequest("addTrainSpace", function(data){
										callback(data,"#addModal");	
							}, param);
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					} ],
		});
	//详细报告模态框
	$("#reportModal").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			appendTo:"form",
			resizable : true,
			buttons : [{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					}],
		});
	//详细报告集合窗口
	$("#EmployeeListDlg-table").jqGrid(
					{
						url : 'selectExaminationMemberReport',
						datatype : 'local',
						mtype : 'post',
						autoWidth:true,
						height : parent.innerHeight - 325,
						width : parent.getContentWidth()-230,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name',
									'state', 'time' ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID', ''+getLanguage('2001_16')+'', ''+getLanguage('4000_28')+'', ''+getLanguage('auto_1409')+'', ''+getLanguage('4000_07')+'' 
								 ],
						colModel : [ {
							name : 'id',
							hidden : true,
							sorttype : "int",
							editable : true,
						}, {
							name : 'name',
						}, {
							name : 'state',
							formatter : function(cellvalue,
									options, rowObject) {
								debugger;
						 		if(cellvalue){
						 			return ""+getLanguage("auto_2292")+"";
						 		}else{
						 			return ""+getLanguage("auto_1765")+"";
						 		}
							}
						}, {
							name : 'time',
						}, {
							name : 'oper',
							title:false,
							formatter : function(cellvalue,
									options, rowObject) {
						 
			 					//打开详细报告
			 					
								var detailFunc = "onclick=\"openDetailReport('"+rowObject+"')\"";
								return  '<div class="btn-group" >' +
							 
								"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '"+ options.rowId + "'  >"+getLanguage("auto_2019")+"</button></div>"
									+"</div>"
								;
							}
						} 
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						sortname:"code",
						sortorder:'asc',
						pager : $("#EmployeeListDlg-table-pager"),
						 
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					});

			$("#EmployeeListDlg-table").jqGrid('navGrid',"#EmployeeListDlg-table-pager",
					{ //navbar options
						edit :false,
						editicon : 'ace-icon fa fa-pencil blue',
						add : false,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() { 
						},
						addfunc : function() { 
					
						},
						del : false,
						delfunc : function() { 
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			console.error("body -------- height", document.body.offsetHeight, $("body").height())
			$("#EmployeeListDlg").dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width :parent.getContentWidth()-200,
						height: parent.innerHeight - 100,
						modal : true,
						appendTo:"form",
						resizable : true,
						title : "",
						buttons : [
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
			
			
			if(!IsNull(parent.resizeStudentManagementframe))
				{
				parent.resizeStudentManagementframe();
				}
	})
			
</script>
<script>
		$.contextMenu({
		    trigger: 'left',
		    selector: '#addEmployee',
		    build: function ($trigger, e) {
		        var itemsAry = {};
		        itemsAry["_1"] = { name: ""+getLanguage("3000_8")+""};
		        itemsAry["_2"] = { name: ""+getLanguage("4000_26")+""};
		        itemsAry["_3"] = { name: ""+getLanguage("auto_1588")+""};
				 
		        return {
		            callback: function (key, options) { 
		            	/* if(!!parseInt(sessionStorage.getItem("examPubState"))){
		    				OpenMsgDlg(""+getLanguage("auto_1807")+"");
		    				return;
		    			} */
		    			
		    			if (key == "_3") {

							OpenselecteQuarters(function(data) {
								 if(data.length == 0)
								 {
								 return;
								 }
								 
							//	$("#editEmployeeDlg_quartersid").val(data["id"]);
							//	$("#editEmployeeDlg_quarters").val(data["quartersname"]);
								
								var param = {
										"datas" : JSON.stringify(data),
										"id" : examinationID
									};
								
								
								
								PostRequest(
										"/mainFrame/trainWeb/ExaminationPageFolder/addquartersMember",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);

											} else {
												$("#student-table").trigger("reloadGrid");
											}
										}, param);
								
								
							}, {"isMult":"1" });
							
							
							
						 
						}
		    			
		                if (key == "_1") { 
							//open添加人员窗口
		        			OpenselecteEmployee(function(data){
		        				/* 打开人员选择窗口 */ 
								var param = {
										"employee_ids" :JSON.stringify(data),//多选添加，数组后台解析
										"id" : examinationID
									};
									PostRequest("addEmployeeExaminationMember",callback, param);
							});/* 打开人员选择窗口 */ 
		                }else if (key == "_2") {

							OpenSelecteMulDep(function(data) {
								
								var param = {
										"department_ids" :JSON.stringify(data),//多选添加，数组后台解析
										"id" : examinationID
									};
									PostRequest("addDepartmentExaminationMember",callback, param);
							});
						}
		            },
		            items: itemsAry
		        };
		    }
		});
</script>
</html>
