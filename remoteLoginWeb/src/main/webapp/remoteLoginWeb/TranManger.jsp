<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<link rel="stylesheet" href="/mainFrame/commonResource/css/inputFile.css">
<style>
	.ui-userdata{
		height: 0 !important;
	}
	.setting_row{
		width: 250px;
		text-align: right;
		padding-right: 10px;
	}
</style>
</head>
<body class="TranMangerPage">
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div>
			<div class="container-fluid  form-horizontal "
				style="padding: 5px 0;">
				<div class="row-fluid">
					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_name" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2000_code" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_code"
									class="col-md-12 needtime filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-4">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  id="query"><spring:message code="0000_query" /></button>
							<button class="btn btn-default "  type='button' id="clear"><spring:message code="0000_clear" /></button>
						</div>
					</div>
				</div>
			</div>
			<div style="padding:5px 0 5px 10px;">
				<button class="btn btn-primary btn-sm" type='button' id="importStation"><spring:message code="auto_1525"/></button>
				<button class="btn btn-primary btn-sm" type='button' id="exportStation"><spring:message code="auto_1532"/></button>
				<button class="btn btn-primary " type='button'  id="multiEdit"><spring:message code="auto_2297" /></button>
				<button class="btn btn-primary " type='button'  id="settingBtn"><spring:message code="y_0217" /></button>
			</div>

			<table id="grid-table"></table>
			<div id="grid-pager"></div>
		</div>


		<div id="editRemoteDlg" style="display: none" class="form-group">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>
					<td><spring:message code="2000_code" /></td>
					<td><input type="text" id="editRemoteDlg_code" name="editRemoteDlg_code" placeholder='<spring:message code="auto_1546" />'
						class="editRemoteDlg_cell  " /></td>
					<td><spring:message code="2000_name" /></td>
					<td><input type="text" id="editRemoteDlg_name" name="editRemoteDlg_name" placeholder="<spring:message code='0000_required'/>"
						class="editRemoteDlg_cell editRemoteDlg_needcheck required" /></td>
				</tr>
				<tr>
					<td><spring:message code="z_0643" /></td>
					<td colspan="3"><input style="width: 100%" type="text"
						id="editRemoteDlg_url" name="editRemoteDlg_url" placeholder="<spring:message code='0000_required'/>" class="editRemoteDlg_needcheck editRemoteDlg_cell required"  /></td>
				</tr>

				<tr>
					<td><spring:message code="z_0337" />:</td>
					<td ><input style="width: 100%" type="text"
						id="editRemoteDlg_timeout" name="editRemoteDlg_timeout" placeholder="<spring:message code='0000_required'/>" class="editRemoteDlg_needcheck editRemoteDlg_cell required"  /></td>

					<td><spring:message code="z_0912"/>:</td>
					<td ><input style="width: 100%" type="text"
						id="editRemoteDlg_studentIP" name="editRemoteDlg_studentIP" class="editRemoteDlg_needcheck editRemoteDlg_cell"  /></td>
				</tr>
				<tr>
					<td><spring:message code="y_0250" /></td>
					<td colspan="3">
						<select name="editRemoteDlg_autoClose" id="editRemoteDlg_autoClose" style="width: 44%;">
							<option value="1"><spring:message code="auto_676" /></option>
							<option value="0" selected><spring:message code="auto_677" /></option>
						</select>
					</td>
				</tr>
				<tr>
					<td><spring:message code="2000_remark" /></td>
					<td colspan="3"><textarea style="width: 100%" name="editRemoteDlg_remark" 
							id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea>
					</td>
				</tr>
			</table>
		</div>

		<div id="multiEditDlg" style="display: none;padding: 20px;">
			<div style="margin-bottom: 15px;display: flex;">
				<div><spring:message code='y_0045'/>：</div>
				<div style="color:red">
					<div>http://127.0.0.1:8800</div>
					<div>https://127.0.0.1:8800</div>
				</div>
				
			</div>
			<div class="row-fluid" style="display: flex;">
				<label style="width: 115px;"> 
					<spring:message code="z_0587" />：
				</label>
				<input type="text" id="node_editName" style="width: 100%;"/>
			</div>
		</div>

		<div id="importStationDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px; height: 250px;">
							<div class="el-dialog__body">
								<section  style="height: 210px;">
									<div 
										class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
										<div 
											class="el-steps el-step-groups el-steps--vertical">
											<div  class="el-step-group">
												<div  class="el-step is-vertical"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="margin-right: 0px;">
															<i class="el-step__line-inner"
																style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
														</div>
														<div class="el-step__icon is-text">

															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div  class="el-step-content ml-10">
													<p><spring:message code="z_0641"/></p>
													<a href="javascript:void(0)" id="alinkdownStationModule"
														class="mt-10 inlineBlock">
														<button type="button" id="down"
															class="el-button el-button--primary el-button--mini">
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													</a>

												</div>
											</div>
											<div  class="el-step-group">
												<div  class="el-step is-vertical is-flex"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">

															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div  class="el-step-content ml-10">
													<p ><spring:message code="z_0642"/></p>
													<div  class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data"
																id="eform">
																<button  type="button" id="chooseStation" onclick="openStaionLocalFile();"
																	class="el-button el-button--primary el-button--small">


																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseStationFile"
																	accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text"
															id="uploadStationList">
														</ul>
													</div>
												</div>
											</div>
										</div>
									</div>
								</section>
							</div>
						</div>
					</td>
				</tr>
			</table>
		</div>

		<div id="settingDialog" style="display: none;padding: 20px;">
			<div class="row-fluid" style="display: flex;">
				<label class="setting_row"> 
					<spring:message code="y_0218" />：
				</label>
				<input type="checkBox"  name="openOnlineCheck" id="openOnlineCheck" style="margin: -4px 6px 0 0 !important;"/>
				<span><spring:message code="y_0221"/></span>
				
			</div>
			<div id="freeTime_row" class="row-fluid" style="display: flex;margin: 22px 0;">
				<label class="setting_row"> 
					<spring:message code="y_0219" />：
				</label>
				<input type="number" id="freeTime" />
			</div>
			<div id="responseTime_row" class="row-fluid" style="display: flex;">
				<label class="setting_row"> 
					<spring:message code="y_0220" />：
				</label>
				<input type="number" id="responseTime" />
			</div>
		</div>
		
	</form>
	<script type="text/javascript">
		var multiEditDlgDom = null;
		var g_sortname = "";
		var g_sortorder = "";
		var g_rows = 10;
		var g_settingDlg = null
		$(function() {
			// 清除下表单的验证信息
				function resetValidator() {
					validateInit.resetForm();
					var errorDomArr = $(".has-error");
					errorDomArr.each(function() {
						$(this).removeClass("has-error");
					})
				}
			  $.validator.addMethod(
		            "checkurl",
		            function (value, element) {
							return  isURL(value);
		           },
			           ""+getLanguage("auto_1629")+""
			   );

			   $.validator.addMethod("checknumber", function (value, element) {

				var score = $('#editRemoteDlg_timeout').val();

				if (IsNull(score)) {
					return true;
				}
				 
				var regnum = "^\\d+(\\.\\d+)?$";
				return new RegExp(regnum).test(score);
			},
				"<spring:message code='auto_705'/>");

			$('#editRemoteDlg_timeout').rules("add", {
				checknumber: true
			});
			  
			  
			 var validateData =  $('#editRemoteDlg_url').rules("add",{
				  checkurl:true
			  });

			  $.validator.addMethod("checkip",
				function (value, element) {
					if(IsNull(value)){
						return true;
					}
					return checkIPAddress(value);
				},
				""+getLanguage('y_0048')
			);
			 $('#editRemoteDlg_studentIP').rules("add", {
				checkip: true
			});



			$("#alinkdownStationModule").click(function() {
					$("#alinkdownStationModule").attr('href',"/mainFrame/Remote/downloadModule");			
			});

			$("#chooseStationFile").on('change',function() {
				var file=$("#chooseStationFile").val();
				var fileName=getFileName(file);
				function getFileName(o){
					var pos=o.lastIndexOf("\\");
					return o.substring(pos+1);
				}			
				$("#uploadStationList").empty();
					$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"+												 
						"<a class='el-upload-list__item-name'>"+
						"<i class='el-icon-document'></i>"+
						"<span >"+fileName+"</span> </a>"+													
						"</li> ").appendTo($("#uploadStationList"));	
			});
				
			
			$("#importStation").click(function() {	
				 
				$('#chooseStationFile').val('');
				$("#uploadStationList").empty();
				$("#importStationDlg").dialog("open");
			}); 
			
			$("#exportStation").click(function() {
				
				// if (GetRequest()["type"]=='forlevel' && !hasRight("_levelBank_export_question") ) {
				// 	OpenMsgDlg("<spring:message code='0000_permission'/>");
				// 	return;
				// }
				OpenExportDlg(function(param){
					var filter = getfilterdata();
					filter["sord"] = g_sortorder;
					filter["sidx"] = g_sortname;
					if (param["type"] != "all") { 
						filter["rows"] =g_rows;
						filter["start"] =  param["start"] ;
						filter["end"] =  param["end"] ;
					}
					turnpage('/mainFrame/Remote/exportCloudTrainingDataFile', filter);
				});
			});
			
			$("#importStationDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : 800,
				modal : true,
				appendTo : "form",
				resizable : true,
				//show: 'fade',
				////hide: 'fade',
				title : ""+getLanguage("auto_1525")+"",
				buttons : [ {
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier stationManagenament-btn-ok",
					click : function() { 

						$(".stationManagenament-btn-ok").attr("disabled",true);

						if (IsNull($('#chooseStationFile').val())) {
							OpenMsgDlg(""+getLanguage("auto_1539")+"");
							$(".stationManagenament-btn-ok").removeAttr("disabled");
							return;
						}
						
						var file = document.querySelector('#chooseStationFile');
						var formData = new FormData();
						formData.append("fromFile", file.files[0]);
						formData.append("type", "1");
						formData.append("token", sGet("token"));
						var postParm={
								src:"/mainFrame/Remote/importCloudTrainingDataFile",
								data:formData,
								callback:function(data) {
									
									$(".stationManagenament-btn-ok").removeAttr("disabled");
									
									if (data["result"] == 'Failed') {
										OpenBigMsgDlg(data["param"]);

									} else if (data["result"] == 'success') {
										reloadjqgrid();//刷新表格
										OpenMsgDlg(data["param"]);
									}
									
									$('#chooseStationFile').val('');
									$("#uploadStationList").empty();
								},
								processData : false, // jQuery不要去处理发送的数据
								contentType : false, // jQuery不要去设置Content-Type请求头
								
						};
						PostRequestPlugin(postParm);	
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
    
			  
			  
			$("#query").click(function() {
				var param = getfilterdata();
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			$("#editRemoteDlg_department").click(function() {
				OpenSelecteDep(function(data) {
					$("#editRemoteDlg_departmentid").val(data["ID"]);
					$("#editRemoteDlg_department").val(data["Name"]);
				});
			});

			$('#multiEdit').click(function(params) {
				let $jqgried = $("#grid-table");
				let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
				if(selectid.length){
					$("#node_editName").val("");
					multiEditDlgDom.dialog('open')
				}else{
					OpenMsgDlg(''+getLanguage('z_0588')+'')
					return
				}
			})

			$("#openOnlineCheck").change(function(e) {
				const flag = e.target.checked
				if(flag){
					$("#freeTime_row").show()
					$("#responseTime_row").show()
				}else{
					$("#freeTime_row").hide()
					$("#responseTime_row").hide()
				}
			})
			$('#settingBtn').click(function () {
				PostRequest( "/mainFrame/Remote/selRemoteAdvSetting", function(data) {												
					if (data["result"] !== 'Failed' ) {
						const res = JSON.parse(data.param)
						if(res){
							$("#openOnlineCheck").prop("checked",res.openOnlineCheck);
							$("#freeTime").val(res.maxReminderTime);
							$("#responseTime").val(res.maxNoResponseTime);
							if(res.openOnlineCheck){
								$("#freeTime_row").show()
								$("#responseTime_row").show()
							}else{
								$("#freeTime_row").hide()
								$("#responseTime_row").hide()
							}
						}else{
							$("#openOnlineCheck").prop("checked",false);
							$("#freeTime_row").hide()
							$("#responseTime_row").hide()
						}
						
						g_settingDlg.dialog("open");
					}
				});
				
			})
			
			  
			$("#editRemoteDlg").dialog({
				closeText : ""+getLanguage("0000_close")+"",
				autoOpen : false,
				width : 800,
				modal : true,
				appendTo : "form",
				resizable : true,
				title : "",
				buttons : [{
						text : ""+getLanguage("0000_ok")+"",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							if(!$(".editRemoteDlg_needcheck").valid()){
								return;
							}
							let url = $('#editRemoteDlg_url').val()
							const regex = /^(http|https):\/\//;
							if (!regex.test(url)) {
								OpenMsgDlg(''+getLanguage('z_0589')+'')
								return;
							} 
							var param = {};
							param["code"] = $( "#editRemoteDlg_code") .val();
							param["name"] = $( "#editRemoteDlg_name") .val();
							param["url"] = $( "#editRemoteDlg_url") .val();
							param["timeout"] = $("#editRemoteDlg_timeout").val();
							param["autoCloseOTS"] = $("#editRemoteDlg_autoClose").val();
							param["studentIP"] = $("#editRemoteDlg_studentIP").val();
							

							param["type"] = "1";
							param["remark"] = $( "#editRemoteDlg_remark") .val();
							if ($("#editRemoteDlg").dialog( "option", "title") == g_edit) {
								param["id"] = $( "#grid-table") .jqGrid( 'getGridParam', 'selarrrow')[0];
							}
							PostRequest( "/mainFrame/Remote/addOrEditNode", function(data) {
																									
								if (data["result"] == 'Failed') {
										OpenMsgDlg(data["param"]); 
									return;
								}
								reloadjqgrid();
								resetValidator();
								$("#editRemoteDlg").dialog( "close");
							}, param);
						}
					},
					{
						text : ""+getLanguage("0000_cancle")+"",
						"class" : "btn btn-default btn-minier",
						click : function() {
							resetValidator();
							$(this).dialog("close");
						}
					}
				],
				close : function() {
					resetValidator();
				}
			});
			
			$("#grid-table").cacheGrid({
				url : '/mainFrame/Remote/queryRemoteNode?type=1',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
				postData : {
					"querycolumn" : JSON.stringify([ 'id', 'name','code', 'ip','url','online','autoCloseOTS','timeout', 'remark','oper']),
					"idcolumn" : "id"
				},
				colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_43')+'',getLanguage('z_0912') ,''+getLanguage('z_0643')+'',getLanguage('z_0913'),getLanguage('y_0249'), getLanguage("z_0337"),''+getLanguage('4000_44')+'',getLanguage('4000_07')+'' ],
				colModel : [
				{
					name : 'id',
					width : 60,
					hidden : true,
					sorttype : "int",
					editable : true
				}, {
					name : 'name',
					width : 100,
					classes: "tomit",
				}, {
					name : 'code',
					width : 70
				}, {
					name : 'ip',
					width : 70
				},{
					name : 'url',
					width : 110,
					classes: "tomit"
				}, {
					name : 'online',
					width : 50,
					sortable:false,
					formatter: 'select',
					editoptions: { value: "1:" + getLanguage("auto_676") + ";0:" + getLanguage("auto_677") + "" }
				},{
					name : 'autoCloseOTS',
					width : 65,
					sortable:false,
					formatter: 'select',
					editoptions: { value: "1:" + getLanguage("auto_676") + ";0:" + getLanguage("auto_677") + "" }
				},{
					name : 'timeout',
					width : 65,
					classes: "tomit"
				},{
					name : 'remark',
					width : 100,
					classes: "tomit"
				},{
					name : 'oper',
					width : 100,
					classes: "tomit",
					formatter : function(cellvalue,options, rowObject) {
							var Fun = "onclick=openDetailFun(this)";									
							return		'<div class="btn-group table-btns" >' 
							+ "<button type='button' class='btn btn-primary'  " + Fun + " rowid= '" + options.rowId + "' >"+getLanguage('y_0238')+"</button>"
							+"</div>"
							;
						}
				} ],
				toolbar : [ true, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],			
				pager : $("#grid-pager"),
				multiselect : true,
				sortname:"code",
				sortorder:'asc',
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				},
				gridComplete: function () {
						g_rows = this.p.rowNum;
						g_sortname = this.p.sortname;
						g_sortorder = this.p.sortorder;
				}
			}, "tran_manger_cache");
			$("#grid-table").jqGrid(
					'navGrid',
					"#grid-pager",
					{ //navbar options
						edit : hasRight("Remote_200021")        ,
						editicon : 'ace-icon fa fa-pencil blue',
						add : hasRight("Remote_200020")    ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
							if (selectid.length == 0) {
								return;
							}

							$(".editRemoteDlg_cell").val("");

							var rowData = $jqgried.jqGrid('getRowData', selectid[0]);
							$("#editRemoteDlg_code").val(rowData["code"]);
							$("#editRemoteDlg_name").val(rowData["name"]);
							$("#editRemoteDlg_url").val(rowData["url"]);
							$("#editRemoteDlg_timeout").val(rowData["timeout"]);
							$("#editRemoteDlg_studentIP").val(rowData["ip"]);	
							$("#editRemoteDlg_autoClose").val(rowData["autoCloseOTS"]);
							$("#editRemoteDlg_remark").val(rowData["remark"]);
							$("#editRemoteDlg").dialog("option", "title", g_edit);
							$("#editRemoteDlg").dialog("open");
						},
						addfunc : function() {
							$(".editRemoteDlg_cell").val("");
							$("#editRemoteDlg") .dialog("option", "title", g_add);
							$("#editRemoteDlg").dialog("open");
						},
						del : hasRight("Remote_200022")      ,
						delfunc : function() {
							var $jqgried = $("#grid-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							formatJqGridPage($jqgried);
							var names=[];
							for(i=0;i<selectid.length;i++){
								var rowName=$("#grid-table").jqGrid('getRowData',selectid[i]).name;

								names.push(rowName);
							}
							var colNames= $jqgried.jqGrid('getGridParam','colModel');
							var param = {
								"ids" : JSON.stringify(selectid)
							};

							OpenConfirmDlg(""+getLanguage("auto_1630")+""+JSON.stringify(names)+""+getLanguage("auto_1631")+"?", function(data) {
								
								PostRequest("/mainFrame/Remote/delNode", function(
										data) {
									reloadjqgrid();
								}, param);
								
							}, param);
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					}
			);
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			reloadjqgrid();

			multiEditDlgDom = $('#multiEditDlg').dialog( { 
				autoOpen : false,
				width : 800,
				height:350,
				modal : true,
				appendTo : "form",
				resizable : true, 
				title : ""+getLanguage('auto_2297')+'',
				buttons : [
						{
							text : ""+getLanguage("0000_ok")+"",
							"class" : "btn btn-primary btn-minier",
							click : function() {
								let $jqgried = $("#grid-table");
								let selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
								let url = $('#node_editName').val()
								const regex = /^(http|https):\/\//;
								if (!regex.test(url)) {
									OpenMsgDlg(''+getLanguage('z_0589')+'')
									return;
								} 
								let param = {
									"ids":JSON.stringify(selectid),
									"preUrl" :url
								}
								PostRequest( "/mainFrame/Remote/batchUpdateRemotePreUrl", function(data) {												
									if (data["result"] == 'Failed') {
											OpenMsgDlg(data["param"]); 
										return;
									}
									reloadjqgrid();
									multiEditDlgDom.dialog( "close");
								}, param);
							}
						},
						{
							text : ""+getLanguage("0000_cancle")+"",
							"class" : "btn btn-default btn-minier",
							click : function() { 
								multiEditDlgDom.dialog("close");
							}
						}
				],
				close : function() { 
				}
			});
			
			g_settingDlg = $('#settingDialog').dialog( { 
				autoOpen : false,
				width : 750,
				height:350,
				modal : true,
				appendTo : "form",
				resizable : true, 
				title : ""+getLanguage('y_0217')+'',
				buttons : [
						{
							text : ""+getLanguage("0000_ok")+"",
							"class" : "btn btn-primary btn-minier",
							click : function() {
								const freeTime = $("#freeTime").val()
								const responseTime = $("#responseTime").val()
								if (freeTime.includes('.') || freeTime.includes('-') ||responseTime.includes('.') || responseTime.includes('-')) {
									OpenMsgDlg(getLanguage('auto_706'))
									return
								}
								var formData = new FormData();
								formData.append("openOnlineCheck",document.getElementById("openOnlineCheck").checked);
								formData.append("maxReminderTime",$("#freeTime").val());
								formData.append("maxNoResponseTime",$("#responseTime").val());
								formData.append("token",sGet("token"));
								var postParm={
									src:"/mainFrame/Remote/updateRemoteAdvInfo",
									data:formData,
									callback:function(data) {
										if(data["result"] !== 'Failed'){
											OpenMsgDlg(getLanguage('auto_1761')); 
										}else if (data["param"]) {
											OpenMsgDlg(data["param"]); 
											return;
										}
										g_settingDlg.dialog( "close");
									},
									processData:false,
									contentType:false
								};
								PostRequestPlugin(postParm);
							
							}
						},
						{
							text : ""+getLanguage("0000_cancle")+"",
							"class" : "btn btn-default btn-minier",
							click : function() { 
								g_settingDlg.dialog("close");
							}
						}
				],
				close : function() { 
					g_settingDlg.dialog("close");
				}
			});
			
		});

		function openDetailFun(target) {
			console.log('openDetailFun',target);
			const rowId = $(target).attr('rowid')
			let url = '/mainFrame/Remote/queryRemoteNodeHistory?nodeId='+rowId;
			let	type = 'type_TranManger'
			let	postData = {
				querycolumn: JSON.stringify(['id','name','code','startTime','endTime','allTime']),
				idcolumn: "id",
				sidx: "startTime",
				sord: 'desc',
				code: '',
				name : '',
			}
			let	labelList=[
				{label:'<spring:message code="auto_1383" />',width:200}, 
				{label:'<spring:message code="h_code" />',width:150}, 
				{label:'<spring:message code="0000_starttime" />',width:200}, 
				{label:'<spring:message code="0000_endtime" />',width:200},
				{label:''+getLanguage('y_0239')+"("+getLanguage('z_0394')+")",width:250},  
								
			]
			let filterLbale = [
				{label:'<spring:message code="auto_1383" />',key:'name'},
				{label:'<spring:message code="0000_starttime" />',key:'startTime',type:'dataPick'},
				{label:'<spring:message code="0000_endtime" />',key:'endTime',type:'dataPick'},
			]
			
			InitselectTableControl( (data)=> {
				// console.log('InitselectTableControl',data);
			},url, type, {...postData,token:sGet('token')},labelList,filterLbale,getLanguage('y_0238'),false,{})	
		}
		function getfilterdata(){
			 return {
					"code" : $("#filter_code").val(),
					"name" : $("#filter_name").val()
			};
					
		}

		function openStaionLocalFile() {
			$("#chooseStationFile").trigger("click");			
		}

		function reloadjqgrid() {
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		} 
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		} 
	</script>
	<script type="text/javascript" language="javascript">
		$(function () {
			let domNode = $(".TranMangerPage")[0]

			window.frameTour = new Shepherd.Tour({
				defaultStepOptions: {
					cancelIcon: {
						enabled: true
					},
					scrollTo: { behavior: 'smooth', block: 'center' },
					popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
				},
				useModalOverlay: true,
				classes: 'shadow-md bg-purple-dark',
				modalContainer: domNode,
				stepsContainer: domNode
				// highlightClass:"shepherd-step-highlight",
			})
		})
	</script>
</body>
</html>
