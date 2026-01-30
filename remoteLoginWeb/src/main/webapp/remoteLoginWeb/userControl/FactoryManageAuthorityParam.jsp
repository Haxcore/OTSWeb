<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
    	<table id="FactoryManageTable"></table>
	<div id="FactoryManageTable_nav"></div>
<div id="FactoryManageDlg" title='<spring:message code='2000_factory_parm'/>' style="display: none; z-index: 9050 !important">
	<table
		style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
		cellspacing="10">
		<tr>
			<td><spring:message code='2000_3'/></td>
		<td><input type="text" id="FactoryManageDlg_server"
				class="FactoryManageDlg_cell" readonly="readonly"
				placeholder='<spring:message code='2000_selectProject'/>' /> <input
				type="hidden" id="FactoryManageDlg_serverid"  class="FactoryManageDlg_cell"/></td>
		</tr>
	</table>
</div>
<script type="text/javascript">
	var g_FactoryManageTableIsInit = false;
	function FactoryManageTableIsInit() {
		$("#FactoryManageDlg_server").click(function() {
			OpenselecteFactoryManage(function(data) {
				
				$("#FactoryManageDlg_serverid").val('');
				$("#FactoryManageDlg_server").val('');

				var param = {
					"data" : JSON.stringify(data)
				};
				var jsonObj = '';
				var servername = '';
				$.each(data, function(i, v) {
					servername += v.name + ",";
					jsonObj += v.id + "##";
				});
				$("#FactoryManageDlg_serverid").val(jsonObj);
				$("#FactoryManageDlg_server").val(servername)
				
			}, {
				"type" : "all"
			});
		});
		$("#FactoryManageTable")
				.jqGrid(
						{
							//url : '/mainFrame/Remote/queryCloudTrain',
							datatype : 'local',
							mtype : 'post',
							height : 400,
							colNames : [ 'ID', ''+getLanguage('auto_1633')+'id',""+getLanguage("auto_1635")+""],
							colModel : [
							{
								name : 'id',
								width : 60,
								hidden : true,
								editable : true
							}, {
								name : 'nodeid',
								width : 60,
								hidden : true,
								editable : true
							},
							{
								name : 'name',
								width : 200
							}],
							toolbar : [ false, "top" ],
							viewrecords : true,
							  rowList: [],
					            pgbuttons: false,
					            pginput: false,
							pager : $("#FactoryManageTable_nav"),
							shrinkToFit : false,
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						});
		$("#FactoryManageTable").jqGrid(
				'navGrid',
				"#FactoryManageTable_nav",
				{ //navbar options
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : true,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					addfunc : function() {
						$(".FactoryManageDlg_cell").val('');
						$("#FactoryManageDlg").dialog("open");
					},
					del : true,
					delfunc : function() {
						var selectids = $("#FactoryManageTable").jqGrid(
								'getGridParam', 'selarrrow');
						
						//alert(JSON.stringify(selectids))
						if (selectids.length > 0) {
						/* 	$.each(selectids, function(i, v) {
								alert(v);
								$("#FactoryManageTable").jqGrid("delRowData",v);
							}); */
							var len=selectids.length;
							for(var i=0;i<len;i++){
								$("#FactoryManageTable").jqGrid("delRowData",selectids[0]);
							}
						}
					},
					delicon : 'ace-icon fa fa-trash-o red'
				}
		);
		setJqgridWidthAutoAttr("FactoryManageTable", "FactoryManageTable_nav");
		$("#FactoryManageDlg").dialog(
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
									/* var row = {
										"id" : guidGenerator(),
										'nodeid' : $(
												"#FactoryManageDlg_serverid")
												.val(),
										'name' : $(
												"#FactoryManageDlg_server")
												.val(),
									};
									$("#FactoryManageTable").jqGrid(
											"addRowData", row["id"], row);
									$(this).dialog("close"); */
									
									
									
								    if(IsNull($("#FactoryManageDlg_serverid").val())){//未选择任何数据，直接关闭对话框
                                    	$(this).dialog("close");
								    return;
									}
								    
									var naddis=$("#FactoryManageDlg_serverid").val().split("##");
                                					
									 var obj = $("#FactoryManageTable").jqGrid('getDataIDs');
									 var allIds=[];
									 $.each(obj, function(i,v){
										 allIds.push($("#FactoryManageTable").getRowData(v).nodeid);
									 });
									
									
									var ids=[];
									ids=orderSelarrrow(naddis,allIds);//检查待添加的数据与列表中的数据是否有重复
									if(ids.length>0){
										OpenMsgDlg(""+getLanguage("auto_1634")+"");
										$(this).dialog("close");
										 return;
									}
									
									var names=$("#FactoryManageDlg_server").val().split(",");
									
									 $.each(naddis, function(i,v){
										 if(!IsNull(v)){
										 var row = {
													"id" : guidGenerator(),
													'nodeid' : v,
													'name' :  names[i],
												};
												$("#FactoryManageTable").jqGrid("addRowData", row["id"], row);
										 }
								     });
									
									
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
		if (!g_FactoryManageTableIsInit) {
			g_FactoryManageTableIsInit = true;
			FactoryManageTableIsInit();
		}
		if (typeof (data) != 'undefined') {
			data = eval(data["data"]);
			var $jqgrid = $("#FactoryManageTable");
			$jqgrid.jqGrid("clearGridData");
			$.each(data, function(i, v) {
				$jqgrid.jqGrid("addRowData", v["id"], v);
			});
		}
	};
	function getParamData() {
		var rowdata = [];
		var $jqgrid = $("#FactoryManageTable");
		var ids = $jqgrid.jqGrid('getDataIDs');
		$.each(ids, function(i, v) {
			rowdata.push($jqgrid.jqGrid('getRowData', v));
		});
		return {
			"data" : JSON.stringify(rowdata)
		};
	};
</script>
