<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<style>
	.linktext{
		color: #337ab7;
		cursor: pointer;
	}
	.linktext:hover{
		text-decoration: underline;
	}
</style>
<div id="editWorkDlg" style="display: none">
	<table id="grid-table"></table>
	<div id="grid-pager"></div>
</div>
<div id="showStudyWaitingDlg" style="display: none">
	<table id="grid-study-table"></table>
	<div id="grid-study-pager"></div>
</div>

<script type="text/javascript" language="javascript">
    var workWaitingCallBack = null;
    var studyWaitingCallBack = null;

	function OpenWorkWaitingMsgDlgInner(obj, callback) {
		workWaitingCallBack=callback;
		var param = {
			"workwaitingstyle" : obj.id
		};
		$('#grid-table').jqGrid("clearGridData");
		$("#grid-table").jqGrid('appendPostData', param);
		$("#grid-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

		var title = '';
		if (obj.id == 'dayUpcoming') {
			title = ''+getLanguage('auto_1192')+'';
		} else if (obj.id == 'weekUpcoming') {
			title = ''+getLanguage('auto_1193')+'';
		} else if (obj.id == 'monthUpcoming') {
			title = ''+getLanguage('auto_1194')+'';
		} else if (obj.id == 'allUpcoming') {
			title = ''+getLanguage('auto_1195')+'';
		}

		$("#editWorkDlg").dialog("option", "title", title);
		$("#editWorkDlg").dialog("open");
	}

	function OpenStudyWaitingMsgDlgInner(obj, callback) {
		studyWaitingCallBack=callback;
		$('#grid-study-table').jqGrid("clearGridData");

		var title = '';

		if (obj.id == 'classUpcoming') {
			title = ''+getLanguage('auto_1196')+'';
			$("#grid-study-table").jqGrid('setGridParam', {
				url : "/mainFrame/trainWeb/trainClass/queryMyTrainClass",
				datatype : 'json',
			}).trigger('reloadGrid');

		} else if (obj.id == 'courseUpcoming') {
			title = ''+getLanguage('auto_1197')+'';
			$("#grid-study-table").jqGrid('setGridParam', {
				url : "/mainFrame/trainWeb/Course/queryMyCourse",
				datatype : 'json',
			}).trigger('reloadGrid');

		} else if (obj.id == 'questionaireUpcoming') {
			title = ''+getLanguage('auto_1198')+'';
			$("#grid-study-table").jqGrid('setGridParam', {
				url : "/mainFrame/trainWeb/queryMyQuestionnaire?type=queryStudyWorking",
				datatype : 'json',
			}).trigger('reloadGrid');
		} else if (obj.id == 'examUpcoming') {
			title = ''+getLanguage('auto_1199')+'';
			$("#grid-study-table") .jqGrid('setGridParam',{
				url : "/mainFrame/trainWeb/ExaminationPageFolder/queryMyExamination",
				datatype : 'json',
			}).trigger('reloadGrid');

		}

		$("#showStudyWaitingDlg").dialog("option", "title", title);
		$("#showStudyWaitingDlg").dialog("open");
	}
	
	
	function lookExam(parm){
		openQuestionnarieView({"id" : $(parm).attr("id"),"answerid":  $(parm).attr("answerid")});
	}

	//刷新工作待办表格
	function reloadjqgrid() {
		$('#grid-table').jqGrid("clearGridData");
		$("#grid-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	
	$(function() {
		$("#editWorkDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 1000,
			height : getClientHeight() - 130,
			modal : true,
			appendTo : "form",
			resizable : true,
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() {
					$('#grid-table').jqGrid("clearGridData");
					$("#editWorkDlg").dialog("close");
				}
			} ],
			close : function() {
				workWaitingCallBack();//刷新工作待办列表	
			}
		});
		$("#grid-table").jqGrid({
			url : "/mainFrame/queryWorkWaitingListx",
			datatype : 'local',
			mtype : 'post',
			height : getClientHeight() - 340,
			width : 980,
			postData : {
				"querycolumn" : JSON.stringify([ 'pendname', 'class', 'id', 'postusername', 'createtime' ]),
				"idcolumn" : "id"
			},
			colNames : [ ''+getLanguage('4000_42')+'', 'class', ''+getLanguage('auto_1200')+'', ''+getLanguage('auto_1201')+'', ''+getLanguage('4000_05')+'' ],
			colModel : [
					{
						name : 'pendname',
						width : 100
					},
					{
						name : 'class',
						hidden : true,
						width : 100
					},
					{
						name : 'id',
						width : 140,
						formatter : function(cellvalue,
								options, rowObject) {
							var Fun = "onclick=openTable(this,reloadjqgrid)";

							return "<span  class='linktext' " + Fun + "   type='" + rowObject[1] + "' tableid= " +options.rowId + " >"
									+ cellvalue + "</span>";
						}

					}, {
						name : 'postusername',
						width : 100
					}, {
						name : 'createtime',
						width : 100
					} ],
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 60, 90 ],
			sortname : "createtime",
			sortorder : 'desc',
			pager : $("#grid-pager"),
			multiselect : false,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			}
		});

		var editId = "";
		$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			del : false,
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});

		$("#showStudyWaitingDlg").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 1000,
			height : getClientHeight() - 130,
			modal : true,
			appendTo : "form",
			resizable : true,
			//show: 'fade',
			////hide: 'fade',
			title : "",
			buttons : [ {
				text : "<spring:message code='0000_ok'/>",
				"class" : "btn btn-primary btn-minier",
				click : function() {
					
					$('#grid-study-table').jqGrid("clearGridData");
					$("#showStudyWaitingDlg").dialog("close");
				}
			} ],
			close : function() {
				studyWaitingCallBack();
			}
		});
		$("#grid-study-table").jqGrid({
			url : "",
			datatype : 'local',
			mtype : 'post',
			height : getClientHeight() - 340,
			width : 980,
			postData : {
				"querycolumn" : JSON.stringify([ 'id',
						'memberid', 'title', 'createtime',
						'start', 'end', 'paperId', 'disabled',
						'examinated','isNotStart','isEnd','hasAnswer','answerid', 'option' ]),
				"idcolumn" : "id"
			},
			colNames : [ 'id', 'Memberid', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_05')+'',
					''+getLanguage('0000_starttime')+'', ''+getLanguage('0000_endtime')+'', 'paperId', 'disabled',
					'examinated',''+getLanguage('auto_1202')+'',''+getLanguage('auto_1203')+'','hasAnswer','answerid', ''+getLanguage('4000_07')+'' ],
			colModel : [
					{
						name : 'id',
						hidden : true,
						width : 100
					},
					{
						name : 'memberid',
						hidden : true,
						width : 100
					},
					{
						name : 'title',
						width : 100,
						sortable : false
					},
					{
						name : 'createtime',
						width : 100,
						sortable : false
					},
					{
						name : 'start',
						width : 100,
						sortable : false
					},
					{
						name : 'end',
						width : 100,
						sortable : false
					},
					{
						name : 'paperId',
						hidden : true,
						width : 100
					},
					{
						name : 'disabled',
						hidden : true,
						width : 100
					},
					{
						name : 'examinated',
						hidden : true,
						width : 100
					},
					{
						name : 'isNotStart',
						hidden : true,
						width : 100
					},
					{
						name : 'isEnd',
						hidden : true,
						width : 100
					},{
						name : 'hasAnswer',
						hidden : true,
						width : 100
					},{
						name : 'answerid',
						hidden : true,
						width : 100
					},
					{
						name : 'option',
						width : 100,
						sortable : false,
						formatter : function(cellvalue,options, rowObject) {

							var title = $("#showStudyWaitingDlg").dialog("option", "title");
							console.log("title:" + title);

							if (title == ''+getLanguage('auto_1196')+'') {
							
								
								return "<div class='btn-group' >"
								+ "<button   type='button' class='btn btn-primary btn-sm'  "
								+ "onclick='enterStudyWaiting(this)'  parentId = '"+ options.rowId+"' memid='"+ rowObject.memberid+"' title='"+ rowObject.title+ "' style='0' "
								+ ">"+getLanguage("4000_41")+"</button></div>"; 
										
							} else if (title == ''+getLanguage('auto_1197')+'') {
								
								return "<div class='btn-group' >"
								+ "<button   type='button' class='btn btn-primary btn-sm'  "
								+ "onclick='enterStudyWaiting(this)'  id = '"+ options.rowId+"' memid='"+ rowObject.memberid+"' title='"+ rowObject.title+ "' style='1' "
								+ ">"+getLanguage("4000_41")+"</button></div>"; 
								
							} else if (title == ''+getLanguage('auto_1198')+'') {
								/* return '<div class="btn-group" >'
										+ "<button   type='button' class='btn btn-primary btn-sm'  "
										+ "onclick=enterStudyWaiting({id:'"
										+ options.rowId
										+ "',memid:'"
										+ rowObject[1]
										+ "',style:'"
										+ 2
										+ "'})"
										+ ">"+getLanguage("4000_41")+"</button>"; */

										if(rowObject.hasAnswer != '1'){
											
											return "<div class='btn-group' >"
											+ "<button   type='button' class='btn btn-primary btn-sm'  "
											+ "onclick='enterStudyWaiting(this)'  id = '"+ options.rowId+"' memid='"+ rowObject.memberid+"' isNotStart='"+ rowObject.isNotStart+ "'  isEnd='"+ rowObject.isEnd+ "'  title='"+ rowObject.title+ "'style='2' "
											+ ">"+getLanguage("4000_41")+"</button></div>"; 

										}else{
											
											return "<div class='btn-group' >"
											+ "<button   type='button' class='btn btn-primary btn-sm'  "
											+ "onclick='lookExam(this)'  id = '"+ options.rowId+"' memid='"+ rowObject.memberid+"' answerid='"+ rowObject.answerid+ "'  title='"+ rowObject.title+ "' "
											+ ">"+getLanguage("auto_1204")+"</button></div>"; 												
										}
								
							} else if (title == ''+getLanguage('auto_1199')+'') {
								/* if (rowObject[7] == true) {
									return '<div class="btn-group" >'
											+ "<button   type='button' class='btn btn-primary btn-sm btn'    style='disabled:true'>"+getLanguage("4000_41")+"</button>";
								} */
								
								return "<div class='btn-group' >"
								+ "<button   type='button' class='btn btn-primary btn-sm'  "
								+ "onclick='enterStudyWaiting(this)'  memid = '"+ rowObject.memberid+"' paperId='"+ rowObject.paperId+"' parentId='"+ options.rowId+ "' title='"+ rowObject.title+ "'style='3' "
								+ ">"+getLanguage("4000_41")+"</button></div>"; 
					
								
							}

						}
					} ],
			viewrecords : true,
			rowNum : 30,
			rowList : [30, 60, 90 ],
			sortname : "id",
			sortorder : 'asc',
			pager : $("#grid-study-pager"),
			multiselect : false,
			loadComplete : function(res) {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
				

				let title = $("#showStudyWaitingDlg").dialog("option", "title");

				let data = (title && title ==getLanguage('auto_1198')) ? res : res.queryStudyWorking
				console.log('res',title,data);

				if (data?.total != 0) {

					if (title == ''+getLanguage('auto_1196')+'') {//班级
						for ( var i in data.rows) {
							var d = data.rows[i];
							var jsonObj = {
								"id" : d.id,//创建ID
								"memberid" : d.Memberid,
								"title" : d.title,
								"createtime" : d.createtime,
								"start" : d.start,
								"end" : d.end
							};

							var table = $('#grid-study-table');
							table.addRowData(data.rows[i].id, jsonObj, "last");

						}

					} else if (title == ''+getLanguage('auto_1197')+'') {//课程
						for ( var i in data.rows) {
							var d = data.rows[i];
							var jsonObj = {
								"id" : d.id,
								"memberid" : d.CourseMemberid,
								"title" : d.title,
								"createtime" : d.createtime,
								"start" : d.start,
								"end" : d.end
							};

							var table = $('#grid-study-table');
							table.addRowData(data.rows[i].id, jsonObj, "last");
						}
					} else if (title == ''+getLanguage('auto_1198')+'') {//问卷
						return;
										
					} else if (title == ''+getLanguage('auto_1199')+'') {//考试

						//后台没有做分页处理，而是返回全部数据，所以这里要做分页处理									   
						var nStartIndex = $("#grid-study-table").jqGrid('getGridParam', 'page'); //获取当前页条数
						var nRowsCount = $("#grid-study-table").jqGrid("getGridParam","rowNum"); //获取每页记录数				 									   
						nStartIndex = (parseInt(nStartIndex) - 1) * parseInt(nRowsCount);

						for (var i = 0;   i < data.rows.length; ++i) {
							var d = data.rows[i];
							// if(d.useful != true){continue;}
							var jsonObj = {
								"id" : d.id,
								"memberid" : d.memberid,
								"title" : d.title,
								"createtime" : d.createtime,
								"paperId" : d.paperId,
								"start" : d.start,
								"end" : d.end,
								"disabled" : d.disabled,
								"examinated" : d.examinated
							};

							var table = $('#grid-study-table');
							table.addRowData(data.rows[i].id,jsonObj, "last");
						
						}
					}

				}

			}
		});

		$("#grid-study-table").jqGrid('navGrid', "#grid-study-pager", { //navbar options
			edit : false,
			editicon : 'ace-icon fa fa-pencil blue',
			add : false,
			addicon : 'ace-icon fa fa-plus-circle purple',
			search : false,
			del : false,
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
	});
</script>
