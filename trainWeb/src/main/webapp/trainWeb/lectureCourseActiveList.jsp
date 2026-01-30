<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px;margin-bottom: 5px;">
				<div class="row-fluid">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1520"/>
							</label>
							<div class="col-md-5">
								<input type="text" id="filter_code"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1517"/>
							</label>
							<div class="col-md-5">
								<input type="text" id="filter_applyname"
									class="col-md-12 needtime filter_cell" />
							</div>
						</div>
					</div>
						<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1659"/>
							</label>
							<div class="col-md-5">
								<input type="text" id="filter_letureName"
									class="col-md-12 needtime filter_cell"  	placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly"/>
								<input type="hidden" id="filter_letureId"
									class="col-md-12 needtime filter_cell" />
							</div>
						</div>
					</div>
						<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"><spring:message code="auto_2028"/>
							</label>
							<div class="col-md-5">
								<input type="text" id="filter_courseName"
									class="col-md-12 needtime filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3" style="float:right;margin-top: 5px;">
						<div class="btn-group pull-right">
							<button class="btn btn-primary "  type='button' id="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear"/></button>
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


	<div id="editRemoteDlg" style="display: none">
		<table
			style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
			cellspacing="10">
			<tr>
				<td><spring:message code="2000_code" /></td>
				<td><input type="text" id="editRemoteDlg_code"
					class="editRemoteDlg_cell" /></td>
				<td><spring:message code="2000_name" /></td>
				<td><input type="text" id="editRemoteDlg_name"
					class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_url" /></td>
				<td colspan="3"><input style="width: 100%" type="text"
					id="editRemoteDlg_url" class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_remark" /></td>
				<td colspan="3"><textarea style="width: 100%"
						id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea></td>
			</tr>
		</table>
	</div>
	<script type="text/javascript">
		$(function() {
			$("#query").click(function() {
				reloadjqgrid();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			 
			$("#filter_letureName").click(function() {
				const ids = $("#filter_letureId").val().split("##")
				const names = $("#filter_letureName").val().split(",")
				openMulSelecteTeacher(function(data) { //打开多选讲师选择对话框窗口
					if(!data){
						$("#filter_letureId").val('');
						$("#filter_letureName").val('');	
						let arr = {}
						ids.map((val,index)=>{
							names.map((_e,indey)=>{
								if(val!='' && _e!='' && index==indey){
									arr[val]={
										id:val,
										name:_e
									}
								}
							})
						})
						console.log('arr',arr);
						return arr
					}
					$("#filter_letureId").val('');
					$("#filter_letureName").val('');					
					var param = {
						"data" : JSON.stringify(data)
					};
					var jsonObj='';
					var teachername='';
					$.each(data, function(i,v){		
						teachername +=v.name+",";
						jsonObj  += v.id+"##";
					});									
					$("#filter_letureId").val(jsonObj);
					$("#filter_letureName").val(teachername);
				});
				
		});
			
			$("#grid-table")
					.jqGrid(
							{
								url : '/mainFrame/trainWeb/queryActiveLectureCourseList',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','applyname','applytime','courseId',
											'name', 'type','score', 'lecturer','lecturerids', 'isopen','isopentext','wf',
											'creater', 'creatertime', 'state','remark','goal',"typeid","wfid",'start','end','filePath','fileUrl',"planName","planId"
											 ]),
									"idcolumn" : "id"
								},
								colNames : [ ''+getLanguage('auto_1520')+'',''+getLanguage('auto_1517')+'',''+getLanguage('auto_1522')+'','courseId',
										''+getLanguage('auto_2028')+'',
										'<spring:message code="4000_02"/>',
								 ''+getLanguage('4000_31')+'',''+getLanguage('auto_1659')+'',''+getLanguage('auto_1659')+'',
								 ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
										'<spring:message code="4000_04"/>',
										'<spring:message code="4000_05"/>',
										'<spring:message code="4000_06"/>',
										''+getLanguage('4000_44')+'',
										//''+getLanguage('auto_2084')+'',
										''+getLanguage('0000_5')+'',
										'typeid',	'wfid',
										''+getLanguage('0000_starttime')+'',
										''+getLanguage('0000_endtime')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId"
								],
								colModel : [
										{
											name : 'id',
											width : 200
										},
										{
											name : 'applyname',
											width : 100,
											sortable:false,
											classes: "tomit"
										},{
											name : 'applytime',
											width : 150
										},{
											name : 'courseId',
											width : 60,
											 hidden : true
										},{
											name : 'name',
											width : 100,
											classes: "tomit"
										},
										{
											name : 'type',
											width : 60
										},
									 
										{
											name : 'score',
											width : 60
										},
										{
											name : 'lecturer',
											width : 150,sortable:false,classes: "tomit"
										},
										{
											name : 'lecturerids',hidden:true,
											width : 100
										},
										
										{name:'isopen',
										width:100	,hidden:true
										} 
										, 
										{name:'isopentext',
										width:60,
										classes: "tomit"
										},
										{name:'wf',
											width:100,sortable:false
											},
										{
											name : 'creater',
											width : 100
										},
										{
											name : 'creatertime',
											width : 150
										},
										{
											name : 'state',
											width : 60,
											formatter:'select',
											editoptions:{value:"1:"+getLanguage("4000_09")+";0:"+getLanguage("4000_10")+""}		
										},{
											name : 'remark',
											width : 100,classes: "tomit"
										},{
											name : 'goal',
											width : 100,
											classes: "tomit"
										},{
											name : 'typeid',
											hidden : true,
										},{
											name : 'wfid',
											hidden : true,
										},
										{
											name : 'start',
											width : 100
										},
										{
											name : 'end',
											width : 100
										},
										{
											name : 'filePath',
											width : 150,	
											hidden : true
										},
										{
											name : 'fileUrl',
											width : 150,	
											hidden : true
										},{
											name : 'planName',
											width : 150
										},{
											name : 'planId',
											width : 150,	
											hidden : true
										} ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								   sortname: "creatertime",
					                sortorder: "desc",
					                
								multiselect : false,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#grid-table")
					.jqGrid(
							
							'navGrid',
							"#grid-pager",
							{ //navbar options
								edit : false,
								editicon : 'ace-icon fa fa-pencil blue',
								add : false,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selrow');
									if (selectid.length == 0) {
										return;
									}
									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);
									
									$("#editLecturer").val(rowData["lecturer"]);
									$("#editLecturer_id").val(rowData["lecturerids"]);
									
									$("#editQuestionnaireDlg_isOpen").val(rowData["isopen"] );
									$("#editQuestionnaireDlg_code").val(
											rowData["code"]);
									$("#editQuestionnaireDlg_name").val(
											rowData["name"]);
									$("#editQuestionnaireDlg_userName").val(
											rowData["userName"]);
									$("#editQuestionnaireDlg_password").val(
											"********");
									$("#editQuestionnaireDlg_department").val(
											rowData["dep"]);
									$("#editQuestionnaireDlg_departmentid")
											.val(rowData["depid"]);
									$("#editQuestionnaireDlg").dialog("option",
											"title", g_edit);									
									$("#editQuestionnaireDlg").dialog("open");
								},
								addfunc : function() {
									$(".editQuestionnaireDlg_cell").val("");
									$("#editQuestionnaireDlg").dialog("option",
											"title", g_add);
									$("#editQuestionnaireDlg").dialog("open");
								},
								del : false,
								delfunc : function() {
									OpenConfirmDlg(
											""+getLanguage("auto_1994")+"",
											function() {

												var $jqgried = $("#grid-table");
												var selectid = $jqgried.jqGrid(
														'getGridParam',
														'selarrrow');
												if (selectid.length == 0) {
													return;
												}
												//判断是否存在发布课程
												for (var i = 0; i < selectid.length; i++) {
													var e_Done = $(
															"#grid-table")
															.jqGrid(
																	"getRowData",
																	selectid[i]);
													if (e_Done['state'] == ""+getLanguage("auto_1670")+"") {
														OpenMsgDlg(""+getLanguage("auto_1995")+"");
														return;
													}
												}

												var param = {
													"ids" : JSON
															.stringify(selectid)
												};
												PostRequest(
														"/mainFrame/trainWeb/deleteCourse",
														function(data) {
															if (data["result"] == 'Failed') {
																OpenMsgDlg(data["param"]);
															}
															reloadjqgrid();
														}, param);
											});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			$("#filter").show();
			resizeGirdHeight("grid-table");

			reloadjqgrid();
		});
	
		function reloadjqgrid() {
			var param = {
				"code" : $("#filter_code").val(),
				"applyname" : $("#filter_applyname").val(),
				'lectureId' : $("#filter_letureId").val(),
				'coursename' : $("#filter_courseName").val()
			};
			$('#grid-table').jqGrid("clearGridData");
			$("#grid-table").jqGrid('appendPostData', param);
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table",offsetHeight);
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
