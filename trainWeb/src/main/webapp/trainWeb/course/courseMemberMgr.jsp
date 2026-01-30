<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<style>
	::-webkit-scrollbar {
        display: none;
    }
</style>
</head>
<body>
	<form>
		<div class="container-fluid  form-horizontal "
			style="margin-top: 5px;">
			<div class="row-fluid form-group">


				<div class="col-md-9">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right">
								<spring:message code="4000_42"/> </label>
							<div class="col-md-8">
								<input type="text" id="filter_MemberName"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>


				</div>
				<div class="col-md-3">
					<div class="btn-group pull-right">
						<button class="btn btn-primary " type='button' id="meber_query">
							<spring:message code="0000_query" />
						</button>
						<button class="btn btn-default " type='button' id="meber_clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button class="btn btn-primary btn-sm" type='button' id="importMember_course">
				<spring:message code="auto_1525" />
			</button>	

			<button class="btn btn-primary btn-sm" type='button' id="addMember">
				<spring:message code="4000_24" />
			</button>
		</div>

		<table id="MemberTable"></table>
		<div id="MemberTablenav"></div>
		<!-- 成员任务进度查看窗口 -->
		<div id="taskListDlg" style="display: none">
			<table id="taskDlg-table"></table>
			<div id="taskDlg-table-pager"></div>
		</div>
		<!-- 部门人员进度查看窗口 -->
		<div id="taskDepListDlg" style="display: none">
			<table id="taskDepDlg-table"></table>
			<div id="taskDepDlg-table-pager"></div>
		</div>


		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>



<script type="text/javascript">
	var parentType = '';

	function openQuestionnarie(target) {
		
		parent.AddItem("trainWeb/questionnaire.jsp");
	}

	function deleteMember(target) {
		
		
		var param = {

			"ids" : "[" + JSON.stringify($(target).attr("rowid")) + "]",
			"ownerid" : g_courseId
		};

		window.top.OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param) {

			PostRequest("/mainFrame/trainWeb/Course/deleteMember",
					function(data) {

						if (data["result"] == "success") {
							reloadmemberjqgrid();

						} else {
							window.top.OpenMsgDlg(data["param"]);
						}
					}, param);

		}, param);

		//return;
	};
	//打开任务进度窗口
	function openCourseMemberTaskFunc(target) {

		
		//类型为部门则打开人员列表
		var rowType = $(target).attr("rowType");
		if (!!parseInt(rowType)) {
			$("#taskDepDlg-table").jqGrid('appendPostData', {
				"id" : $(target).attr("rowid"),
				"courseId" : g_courseId,

			});
			$("#taskDepDlg-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

			$("#taskDepListDlg").dialog("open");

		} else {
			/*$("#taskDlg-table").jqGrid('appendPostData', {
				"id" : $(target).attr("rowid"),
				"courseId" : g_courseId,

			});
			$("#taskDlg-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

			$("#taskListDlg").dialog("open");
			
			*/
			window.top.OpenCoursecourseTaskList({
				"id" : $(target).attr("rowid"),
				"courseId" : g_courseId,

			});
		}
		//return;

	}
	function openDetailReport(target) {
		//打开详细报告
		var param = {
			"id" : $(target).attr("reportId"),
			"memberId" : ""
		};
		window.top.openExaminationReport(param);

	}
	function openQuestionnarieViewFunc(target) {
		openQuestionnarieView({
			"id" : $(target).attr("questionnaireid"),
			"memid" : $(target).attr("memid")
		});
	}
	
	
	g_docReady = (function() {
		parentType = GetRequest()["fromtype"];
		$("#meber_clear").click(function () {
			$(".filter_cell").val("");
			
		});

		$.contextMenu({
			trigger : 'left', 
			selector : '#addMember',
			build : function($trigger, e) {

				var itemsAry = {};
				itemsAry["_1"] = {
					name : "<spring:message code='4000_25'/>",

				};
				itemsAry["_2"] = {
					name : "<spring:message code='4000_26'/>",
					icon : "sendemail"
				};
				itemsAry["_3"] = {
						name : ""+getLanguage("3000_38")+"",
						icon : "sendemail"
					};
				itemsAry["_4"] = {
						name : ""+getLanguage("auto_1695")+"",
						icon : "sendemail"
					};
				itemsAry["_5"] = {
						name : ""+getLanguage("auto_2163")+"",
						icon : "sendemail"
					};
				return {
					callback : function(key, options) {
						
					
						if (key == "_3") {

							window.top.OpenselecteQuarters(function(data) {
									
								if(data.length == 0) {
									return;
								} 
								
								var param = {
									"datas" : JSON.stringify(data),
									"id" : g_courseId
								};
								
							PostRequest( "/mainFrame/trainWeb/Course/addquartersMember",
								function(data) {
									if (data["result"] == 'Failed') {
										OpenMsgDlg(data["param"]);

									} else {
										reloadmemberjqgrid();
									}
							}, param);
								
								
							}, {"isMult":"1" });
							
						}
						if (key == "_1") {

							window.top.OpenselecteEmployee(function(data) {

								var param = {
									"datas" : JSON.stringify(data),
									"id" : g_courseId
								};
								PostRequest(
										"/mainFrame/trainWeb/Course/addMember",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);

											} else {
												reloadmemberjqgrid();
											}
										}, param);
							});
						}
						if (key == "_2") {
							window.top.OpenSelecteMulDep(function(data) {

								var param = {
									"department_ids" : JSON
											.stringify(data),//多选添加，数组后台解析
									"id" : g_courseId
								};
								PostRequest(
										"/mainFrame/trainWeb/Course/addMember_Department",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											} else {

												reloadmemberjqgrid();
											}
										}, param);
							});

						}
						
						if (key == "_4") {

							window.top.OpenselecteVisitor(function(data) {

								var param = {
									"datas" : JSON.stringify(data),
									"id" : g_courseId
								};
								PostRequest(
										"/mainFrame/trainWeb/Course/addMember_Visitor",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											} else {
												reloadmemberjqgrid();
											}
										}, param);
							});
						}
						
						if (key == "_5") {
							window.top.OpenSelecteMulVisitorCompany(function(data) {

								var param = {
									"department_ids" : JSON.stringify(data),//多选添加，数组后台解析
									"id" : g_courseId
								};
								PostRequest(
										"/mainFrame/trainWeb/Course/addMember_Company",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											} else {

												reloadmemberjqgrid();
											}
										}, param);
							});

						}

					},
					items : itemsAry

				};
			}
		});

		$("#MemberTable").jqGrid({
			url : '/mainFrame/trainWeb/Course/querymember',
			datatype : 'local',
			mtype : 'post',
			height : 250,
			width : getContentWidth() - 30,
			postData : {
				"querycolumn" : JSON .stringify([ 'id', 'type', 'name', 'createtime',
							'state', 'oper', 'questionnaireid' ]),
				"idcolumn" : "id"
			},
			shrinkToFit : false,
			colNames : [ 'id',
					'<spring:message code="4000_18"/>',
					'<spring:message code="4000_16"/>',
					'<spring:message code="4000_27"/>',
					'<spring:message code="4000_28"/>',
					'<spring:message code="4000_07"/>',
					'questionnaireid' ],
			colModel : [
					{
						name : 'id',
						width : 60,
						editable : true,
						hidden : true
					},
					{
						name : 'type',
						width : 100 
					},
					{
						name : 'name',
						width : 200
					},
					{
						name : 'createtime',
						width : 200
					},
					{
						name : 'state',
						width : 100,
						hidden : true
					},
					{
						name : 'oper',
						width : 300,
						title:false,
						formatter : function(cellvalue,
								options, rowObject) {

							var delFunc = "onclick=deleteMember(this)";
							var lookFunc = "onclick=openCourseMemberTaskFunc(this)";
							return '<div class="btn-group" >'
									+ "<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc +" rowid= '" + options.rowId + "' rowType= '" + rowObject[1] + "'>"+getLanguage("auto_2164")+"</button>"
									+ "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
									+ "</div>";
						}
					}, {
						name : 'questionnaireid',
						width : 60,
						editable : true,
						hidden : true
					} ],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60, 100 ],
			pager : $("#MemberTablenav"),
			multiselect : true,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});
		$("#MemberTable") .jqGrid( 'navGrid', "#MemberTablenav",{
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			editfunc : function() {

			},
			addfunc : function() {

			},
			del : true,
			delfunc : function() {
				var $jqgried = $("#MemberTable");
				var selectid = $jqgried.jqGrid(
						'getGridParam', 'selarrrow');
				if (selectid.length == 0) {
					return;
				}
				var param = {
					"ids" : JSON.stringify(selectid),
					"ownerid" : g_courseId
				};
				formatJqGridPage($jqgried);
				window.top.OpenConfirmDlg(
						""+getLanguage("auto_1630")+"",
						function(param) {

							PostRequest(
									"/mainFrame/trainWeb/Course/deleteMember",
									function(data) {

										if (data["result"] == "success") {
											reloadmemberjqgrid();

										} else {
											OpenMsgDlg(data["param"]);
										}
									}, param);

						}, param);
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
		
		if (parentType) {
			let clientWidth = document.documentElement.clientWidth
			let clientHeight = document.documentElement.clientHeight
			console.log('clientWidth,clientHeight',clientWidth,clientHeight);
			$("#MemberTable").setGridWidth(clientWidth-30);
			$("#MemberTable").setGridHeight(clientHeight/1.4);
	
		}
		setJqgridWidthAutoAttr("MemberTable", "MemberTablenav");

		reloadmemberjqgrid();

		$(window).resize(function() {
			$(window).unbind("onresize");
			$(window).bind("onresize", this);
		});
		$("#meber_query").click(function() {
			reloadmemberjqgrid();
		});

		$("#importMember_course").click(function () {

			window.top.openImportModuleDlg(function (file,moduleCallBack) {

				var formData = new FormData();
				formData.append("fromFile", file);
				formData.append("token", sGet("token"));
				formData.append("importType", "fromCourse");
				formData.append("id", g_courseId);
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
							reloadmemberjqgrid();//刷新表格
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


		//任务进度详情查看窗口
		$("#taskDlg-table").jqGrid({
			url : '/mainFrame/trainWeb/Course/queryTask_Member',
			datatype : 'local',
			mtype : 'post',
			autoWidth : true,
			height : 500,
			width : getContentWidth() - 200,
			postData : {
				"querycolumn" : JSON
						.stringify([ 'id', 'type', 'name',
								"process", 'oper','typecode' ]),
				"idcolumn" : "id"
			},
			colNames : [ 'ID', ''+getLanguage('0000_root')+'', ''+getLanguage('4000_42')+'', ''+getLanguage('auto_2072')+'', ''+getLanguage('4000_07')+'','typecode'  ],
			colModel : [
					{
						name : 'id',
						hidden : true,
						sorttype : "int",
						editable : true,
					},
					{
						name : 'type',
					},
					{
						name : 'name',
					},
					{
						name : 'process',
					},
					{
						name : 'oper',
						formatter : function(cellvalue,
								options, rowObject) {

							if (rowObject[3] == "" || rowObject[1] != ""+getLanguage("examinationtask")+"") {
								return '--';
							}
							//打开详细报告
							var detailFunc = "onclick=openDetailReport(this)";
							return '<div class="btn-group" >'
									+

									"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '"+ options.rowId + "'  >"+getLanguage("auto_2008")+"</button></div>"
									+ "</div>";
						}
						
					}, {
						name : 'typecode',
					},],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],
			sortname : "code",
			sortorder : 'asc',
			pager : $("#taskDlg-table-pager"),

			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});

		$("#taskDlg-table").jqGrid('navGrid', "#taskDlg-table-pager", { //navbar options
			edit : false,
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
		$("#taskListDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : getContentWidth() - 100,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() {
				}
			}, {
				text : "<spring:message code='0000_cancle'/>",
				"class" : "btn btn-default btn-minier",
				click : function() {
					$(this).dialog("close");
				}
			} ],
			close : function() {
			}
		});
		//部门类型成员 人员列表
		$("#taskDepDlg-table").jqGrid({
			url : '/mainFrame/trainWeb/Course/queryMember_Department',
			datatype : 'local',
			mtype : 'post',
			autoWidth : true,
			height : 500,
			width : getContentWidth() - 200,
			postData : {
				"querycolumn" : JSON.stringify([ 'id',
						'name', 'oper' ]),
				"idcolumn" : "id"
			},
			colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_07')+'' ],
			colModel : [
					{
						name : 'id',
						hidden : true,
						sorttype : "int",
						editable : true,
					},
					{
						name : 'name',
					},
					{
						name : 'oper',
						formatter : function(cellvalue,
								options, rowObject) {

							//打开详细报告
							var detailFunc = "onclick=openCourseMemberTaskFunc(this)";
							//如果为考试类型则添加详细报告按钮
							return '<div class="btn-group" >'
									+

									"<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " rowid= '"+ options.rowId + "' rowType='"+0+"'>"+getLanguage("auto_2008")+"</button></div>"
									+ "</div>";
						}
					} ],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],
			sortname : "code",
			sortorder : 'asc',
			pager : $("#taskDepDlg-table-pager"),
			gridComplete: function() {
				console.error("3333")
			},
			loadComplete : function() {
				var table = this;
				console.error("kksksksksk")
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});

		$("#taskDepDlg-table").jqGrid('navGrid', "#taskDepDlg-table-pager",
				{ //navbar options
					edit : false,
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
		$("#taskDepListDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : getContentWidth() - 100,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() {
				}
			}, {
				text : "<spring:message code='0000_cancle'/>",
				"class" : "btn btn-default btn-minier",
				click : function() {
					$(this).dialog("close");
				}
			} ],
			close : function() {
			}
		});
		if(!parentType){
			parent.resizePage4Pageframe();
		}

	});
	var g_courseId = null;

	function reloadmemberjqgrid() {
		g_courseId = GetRequest()["id"];
		$("#MemberTable").jqGrid('appendPostData', {
			"id" : g_courseId,
			"filter_name" : $("#filter_MemberName").val()
		});
		$("#MemberTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
</script>
</body>
</html>
