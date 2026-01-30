<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<table id="otsProjectRangTable"></table>
<div id="otsProjectRangTable_nav"></div>
<div id="otsProjectRangDlg" title='<spring:message code="2001_43"/>'
	style="display: none; z-index: 9050 !important">
	<table
		style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
		cellspacing="10">
		<tr style="display: none;">
			<td><spring:message code="2001_9" /></td>
			<td><input type="text" id="otsProjectRangDlg_server"
				class="otsProjectRangDlg_cell" readonly="readonly"
				placeholder='<spring:message code="0000_clickselect"/>' /> <input
				type="hidden" id="otsProjectRangDlg_serverid"  class="otsProjectRangDlg_cell" /></td>
		</tr>
		<tr>
			<td><spring:message code="2001_20" /></td>
			<td><input type="text" id="otsProjectRangDlg_project"
				class="otsProjectRangDlg_cell" readonly="readonly"
				placeholder='<spring:message code="0000_clickselect"/>' /> <input
				type="hidden" id="otsProjectRangDlg_projectid" class="otsProjectRangDlg_cell" /></td>
		</tr>
		<tr>
			<td><spring:message code="2001_14" /></td>
			<td><input type="text" id="otsProjectRangDlg_subject"
				class="otsProjectRangDlg_cell" readonly="readonly"
				placeholder='<spring:message code="0000_clickselect"/>' /> <input
				type="hidden" id="otsProjectRangDlg_subjectid" class="otsProjectRangDlg_cell"/></td>
		</tr>
	</table>
</div>
<script type="text/javascript">
	var g_otsProjectRangTableIsInit = false;
	function otsProjectRangTableIsInit() {
		$("#otsProjectRangDlg_subject").click(function() {
			if(!$('#otsProjectRangDlg_projectid').val() ){
				OpenMsgDlg(''+getLanguage('z_0750'))
				return
			}
			
			OpenselecteOTSSubject(function(data) {
				$("#otsProjectRangDlg_subject").val(data["name"]);
				$("#otsProjectRangDlg_subjectid").val(data["id"]);
			}, {
				// "otsNodeid" : $("#otsProjectRangDlg_serverid").val(),
				"projectName" : $("#otsProjectRangDlg_project").val(),
				"projectid" : $("#otsProjectRangDlg_projectid").val(),
                reqUrl:'/mainFrame/OtsWeb/queryOTSSubject'
			});
		});
		$("#otsProjectRangDlg_server").click(function() {
			OpenselecteOTSNode(function(data) {
				// $("#otsProjectRangDlg_server").val(data["name"]);
				// $("#otsProjectRangDlg_serverid").val(data["id"]);
			}, {
				"type" : "all"
			});
		});
		$("#otsProjectRangDlg_project").click(function() {
			window.top.OpenselecteOTSProject(function(data) {
				$("#otsProjectRangDlg_project").val(data["name"]);
				$("#otsProjectRangDlg_projectid").val(data["id"]);
			}, {
				reqUrl: '/mainFrame/OtsWeb/queryOTSProject',
				// "otsNodeid" : $("#otsProjectRangDlg_serverid").val()
			});
		});
		$("#otsProjectRangTable")
				.jqGrid(
						{
							//url:   '/mainFrame/OtsWeb/queryOtsNode'  ,
							datatype : 'local',
							mtype : 'post',
							height : 400,
							colNames : [ 'ID', 'serverid',
									"<spring:message code='2001_9'/>",
									"<spring:message code='2001_20'/>",
									'projectid',
									"<spring:message code='2001_14'/>",
									'subprojectid' ],
							colModel : [
							{
								name : 'id',
								width : 60,
								hidden : true,
								editable : true
							}, {
								name : 'serverid',
								width : 60,
								hidden : true,
								editable : true
							},
							{
								name : 'server',
								width : 200,
								hidden : true,
								
							}, {
								name : 'project',
								width : 200
							}, {
								name : 'projectid',
								width : 200,
								hidden : true,
								editable : true
							}, {
								name : 'subproject',
								width : 200
							}, {
								name : 'subprojectid',
								width : 100,
								hidden : true,
								editable : true
							} ],
							toolbar : [ false, "top" ],
							viewrecords : true,
							  rowList: [],
					            pgbuttons: false,
					            pginput: false,	
							pager : $("#otsProjectRangTable_nav"),
							shrinkToFit : false,
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						});
		$("#otsProjectRangTable").jqGrid(
				'navGrid',
				"#otsProjectRangTable_nav",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : true,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					addfunc : function() {
						$(".otsProjectRangDlg_cell").val('');
						$("#otsProjectRangDlg").dialog("open");
					},
					del : true,
					delfunc : function() {
						var selectids = $("#otsProjectRangTable").jqGrid(
								'getGridParam', 'selarrrow');
						if (selectids.length > 0) {
							/* $.each(selectids, function(i, v) {
								$("#otsProjectRangTable").jqGrid("delRowData",
										v);
							}); */
							var len=selectids.length;
							for(var i=0;i<len;i++){
								$("#otsProjectRangTable").jqGrid("delRowData",selectids[0]);
							}
						}
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh:false,
				}
		);
		setJqgridWidthAutoAttr("otsProjectRangTable", "otsProjectRangTable_nav");
		$("#otsProjectRangDlg").dialog(
				{
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					width : 400,
					modal : true,
					appendTo : "#setParamDialog",
					resizable : true,
					//show: 'fade',
					////hide: 'fade',
					title : "",
					buttons :
					[
							{
								text : "<spring:message code='0000_ok'/>",
								"class" : "btn btn-primary btn-minier",
								click : function() {

									if( IsNull($("#otsProjectRangDlg_projectid").val()) && IsNull($("#otsProjectRangDlg_subjectid").val())){
										$(this).dialog("close");
										return;
									}

									var row = {
										"id" : guidGenerator(),
										// 'serverid' : $(
										// 		"#otsProjectRangDlg_serverid")
										// 		.val(),
										// 'server' : $(
										// 		"#otsProjectRangDlg_server")
										// 		.val(),
										'projectid' : $(
												"#otsProjectRangDlg_projectid")
												.val(),
										'project' : $(
												"#otsProjectRangDlg_project")
												.val(),
										'subprojectid' : $(
												"#otsProjectRangDlg_subjectid")
												.val(),
										'subproject' : $(
												"#otsProjectRangDlg_subject")
												.val()
									};
									

									//检测是否添加了重复的行
									$jqgrid=$("#otsProjectRangTable");
									var ids =$jqgrid.jqGrid('getDataIDs');

									console.error("row",row);
									var canAdd=true;
									if (ids.length != 0) {
										$.each(ids, function (index, value) {
											var rowdata = $jqgrid.jqGrid('getRowData', value);

											if (rowdata.projectid == row.projectid && rowdata.subprojectid == row.subprojectid ) {//必填项
												OpenMsgDlg(getLanguage('z_0898'));
												canAdd=false;
												return false;
  											}
										});
									}
									if(canAdd){
										$("#otsProjectRangTable").jqGrid("addRowData", row["id"], row);
									}
									$(this).dialog("close");
								}
							}, {
								text : "<spring:message code='0000_cancle'/>",
								"class" : "btn btn-default btn-minier",
								click : function() {
									$(this).dialog("close");
								}
							}
					],
					close : function() {
					}
				});
	}
	function DialogInit(data) {
		if (!g_otsProjectRangTableIsInit) {
			g_otsProjectRangTableIsInit = true;
			otsProjectRangTableIsInit();
		}
		if (typeof (data) != 'undefined') {
			data = eval(data["data"]);
			var $jqgrid = $("#otsProjectRangTable");
			$jqgrid.jqGrid("clearGridData");
			$.each(data, function(i, v) {
				$jqgrid.jqGrid("addRowData", v["id"], v);
			});
		}
	};
	function getParamData() {
		var rowdata = [];
		var $jqgrid = $("#otsProjectRangTable");
		var ids = $jqgrid.jqGrid('getDataIDs');
		$.each(ids, function(i, v) {
			rowdata.push($jqgrid.jqGrid('getRowData', v));
		});
		return {
			"data" : JSON.stringify(rowdata)
		};
	};
</script>
