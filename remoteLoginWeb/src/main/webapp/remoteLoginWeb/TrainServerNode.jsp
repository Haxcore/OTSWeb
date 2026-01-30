<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/common.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
</head>
<body class="TrainServerNodePage">
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div>
			<div class="container-fluid  form-horizontal "
				style="margin-top: 5px">
				<div class="row-fluid">
					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message	code="2000_name" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_rserver_name"
									class="col-md-12 filter_rserver_cell" />
							</div>
						</div>
					</div>

					<div class="col-md-4">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> 
								<spring:message	code="2000_code" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_rserver_code"
									class="col-md-12 filter_rserver_cell" />
							</div>
						</div>

					</div>
				 
					<div class="col-md-4">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button'  id="rserver_query"><spring:message code="0000_query" /></button>
							<button class="btn btn-default "  type='button' id="rserver_clear"><spring:message code="0000_clear" /></button>
						</div>
					</div>
				</div>			
			</div>
			<table id="grid-rserver-table"></table>
			<div id="grid-rserver-pager"></div>
		</div>
		<div id="editRserverDlg" style="display: none;height:270px !important" class="form-group">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>
					<td><spring:message code="2000_code" /></td>
					<td><input type="text" id="editRserverDlg_code" name="editRserverDlg_code" placeholder='<spring:message code="auto_1546" />'
						class="editRserverDlg_cell  " /></td>
					<td><spring:message code="2000_name" /></td>
					<td><input type="text" id="editRserverDlg_name" name="editRserverDlg_name" placeholder="<spring:message code='0000_required'/>"
						class="editRserverDlg_cell editRserverDlg_needcheck  required" /></td>
				</tr>

				<tr>
					<td><spring:message code='y_0046'/>:</td>
					<td >

						<select id="editRserverDlg_rtype" class="editRserverDlg_cell" style="width: 180px;">
							<option value="1" >
							   https
							</option>
							<option value="0" selected="selected">
								http
							</option>
						</select>
					</td>
			 
					<td><spring:message code="z_0470" />:</td>
					<td >
						<input style="width: 287px;" type="text"
						id="editRserverDlg_rip" name="editRserverDlg_rip" placeholder="<spring:message code='0000_required'/>&nbsp;&nbsp;<spring:message code='y_0056'/>：0.0.0.0~255.255.255.255" class="editRserverDlg_needcheck editRserverDlg_cell required"  />
					</td>
				 
					<td><spring:message code="z_0471" />:</td>
					<td >
						<input style="width: 100%" type="text"
						id="editRserverDlg_rport" name="editRserverDlg_rport" placeholder="<spring:message code='0000_required'/>&nbsp;&nbsp;<spring:message code='y_0057'/>：0~65535" class="editRserverDlg_cell editRserverDlg_needcheck required"  />
					</td>
				</tr>

				<tr>
					<td><spring:message code="y_0047" />:</td>
					<td >

						<select id="editRserverDlg_web_rtype" class="editRserverDlg_cell" style="width: 180px;">
							<option value="1" >
							   https
							</option>
							<option value="0" selected="selected">
								http
							</option>
						</select>
					</td>
			 
					<td><spring:message code="z_0470" />:</td>
					<td >
						<input style="width: 287px;" type="text"
						id="editRserverDlg_web_rip" name="editRserverDlg_web_rip" placeholder="<spring:message code='0000_required'/>&nbsp;&nbsp;<spring:message code="z_0910" />0.0.0.0~255.255.255.255" class="editRserverDlg_needcheck editRserverDlg_cell required"  />
					</td>
				 
					<td><spring:message code="z_0471" />:</td>
					<td >
						<input style="width: 100%" type="text"
						id="editRserverDlg_web_rport" name="editRserverDlg_web_rport" placeholder="<spring:message code='0000_required'/>&nbsp;&nbsp;<spring:message code="z_0911" />0~65535" class="editRserverDlg_cell editRserverDlg_needcheck required"  />
					</td>
				</tr>
					 

				<tr>
					<td><spring:message code="2000_remark" /></td>
					<td colspan="5"><textarea style="width: 100%" name="editRserverDlg_remark"  maxlength="50" rows="3"
							id="editRserverDlg_remark" class="editRserverDlg_cell editRserverDlg_needcheck " ></textarea>
					</td>
				</tr>
			</table>
		</div>
		
	</form>
	<script type="text/javascript">
		$(function() {
			// 清除下表单的验证信息
			function resetRserverValidator() {
				validateInit.resetForm();
				var errorDomArr = $(".has-error");
				errorDomArr.each(function () {
					$(this).removeClass("has-error");
				})
			}

			$.validator.addMethod("checkip",
				function (value, element) {
					return checkIPAddress(value);
				},
				""+getLanguage('y_0048')
			);

			$.validator.addMethod("checknumber", function (value, element) {
				var score = $('#editRserverDlg_rport').val();

				if (IsNull(score)) {
					return true;
				}

				var regnum = "^\\d+(\\.\\d+)?$";
				return new RegExp(regnum).test(score);
			},""+getLanguage('y_0049'));

			$.validator.addMethod("checkNumScale", function (value, element) {
				var rport = $('#editRserverDlg_rport').val();
				if(!isNaN(rport) && rport>=0 && rport<=65535){
					return true
				}

			},""+getLanguage('y_0053'));


			$.validator.addMethod("checkWebIp",
				function (value, element) {
					return checkIPAddress(value);
				},
				""+getLanguage('y_0050')
			);

			$.validator.addMethod("checkWebNumber", function (value, element) {
				var score = $('#editRserverDlg_web_rport').val();

				if (IsNull(score)) {
					return true;
				}

				var regnum = "^\\d+(\\.\\d+)?$";
				return new RegExp(regnum).test(score);
			},""+getLanguage('y_0051'));

			$.validator.addMethod("checkWebNumScale", function (value, element) {
				var rport = $('#editRserverDlg_web_rport').val();
				if(!isNaN(rport) && rport>=0 && rport<=65535){
					return true
				}

			},""+getLanguage('y_0052'));
			


			checkTextLen(50)//校验输入长度为50
			checkTextIsEmpty();

			$('#editRserverDlg_rip').rules("add", {
				checkip: true
			});

			$('#editRserverDlg_rport').rules("add", {
				checknumber: true,
				checkNumScale:true,
			});

			$('#editRserverDlg_web_rip').rules("add", {
				checkWebIp: true
			});

			$('#editRserverDlg_web_rport').rules("add", {
				checkWebNumber: true,
				checkWebNumScale:true,
			});
			
			$('#editRserverDlg_remark').rules("add", {
				checklength: true
			});
			$('#editRserverDlg_name').rules("add", {
				checklength: true
			});

			$('#editRserverDlg_name').rules("add", {
				checklength: true,
				checkEmpty:true,
			});

			  
			$("#rserver_query").click(function() {
				var param = {
					"code" : $("#filter_rserver_code").val(),
					"name" : $("#filter_rserver_name").val()
				};
				$('#grid-rserver-table').jqGrid("clearGridData");
				$("#grid-rserver-table").jqGrid('appendPostData', param);
				$("#grid-rserver-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
			});
			$("#rserver_clear").click(function() {
				$(".filter_rserver_cell").val("");
			});	
		
			$("#editRserverDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 1050,
								height:385,
								modal : true,
								appendTo : "form",
								resizable : true,
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : ""+getLanguage("0000_ok")+"",
											"class" : "btn btn-primary btn-minier",
											click : function() {
												if(!$(".editRserverDlg_needcheck").valid()){
													return;
												}
												 
												var param = {};
												param["code"] = $("#editRserverDlg_code").val();
												param["name"] = $("#editRserverDlg_name").val();
												param["rip"] = $("#editRserverDlg_rip").val();
												param["rport"] = $("#editRserverDlg_rport").val();
												param["remark"] = $("#editRserverDlg_remark").val();
												param["rtype"] = $("#editRserverDlg_rtype").val();

												param["wrip"] = $("#editRserverDlg_web_rip").val();
												param["wrport"] = $("#editRserverDlg_web_rport").val();
												param["wrtype"] = $("#editRserverDlg_web_rtype").val();

																					 
												if ($("#editRserverDlg").dialog(
														"option", "title") == g_edit) {
													param["id"] = $("#grid-rserver-table")
															.jqGrid(
																	'getGridParam',
																	'selarrrow')[0];
												}
												PostRequest(
														"/mainFrame/Remote/addOrEditJumpServerNode",
														function(data) {
																														
															if (data["result"] == 'Failed') {
																 OpenMsgDlg(data["param"]); 
																return;
															}
															reloadRserverJqgrid();
															resetRserverValidator();
															$("#editRserverDlg").dialog("close");
														}, param);
											}
										},
										{
											text : ""+getLanguage("0000_cancle")+"",
											"class" : "btn btn-default btn-minier",
											click : function() {
												resetRserverValidator();
												$(this).dialog("close");
											}
										}
								]
								,
								close : function() {
									resetRserverValidator();
								}
							});
			$("#grid-rserver-table").cacheGrid(
					{
						url : '/mainFrame/Remote/queryJumpServerNode',
						datatype : 'local',
						mtype : 'post',
						height : 250,
						width : getContentWidth() - 30,
						postData : {
							"querycolumn" : JSON.stringify([ 'id', 'name','code', 'rtype','rip','rport','wrtype','wrip','wrport', 'raddress','waddress','remark']),
							"idcolumn" : "id"
						},
						colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_43')+'', 'rtype','rip','rport','wrtype','wrip','wrport',''+getLanguage('y_0054'),''+getLanguage('y_0055'),getLanguage('4000_44')],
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
							width : 100
						},{
                            name: 'rtype',
                            width: 100,
                            formatter: 'select',
							editoptions: { value: "1:https;0:http" },
							hidden:true,
                        },{
							name : 'rip',
							width : 100,
							classes: "tomit",
							hidden:true,
						}, {
							name : 'rport',
							width : 100,
							classes: "tomit",
							hidden:true,
						},{
                            name: 'wrtype',
                            width: 100,
                            formatter: 'select',
							editoptions: { value: "1:https;0:http" },
							hidden:true,
                        },{
							name : 'wrip',
							width : 100,
							classes: "tomit",
							hidden:true,
						}, {
							name : 'wrport',
							width : 100,
							classes: "tomit",
							hidden:true,
						}, {
							name : 'raddress',
							width : 200,
							classes: "tomit",
							hidden:false,
						}, {
							name : 'waddress',
							width : 200,
							classes: "tomit",
							hidden:false,
						},{
							name : 'remark',
							width : 100,
							classes: "tomit"
						} ],
						toolbar : [ true, "top" ],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],			
						pager : $("#grid-rserver-pager"),
						multiselect : true,
						sortname:"code",
						sortorder:'desc',
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
					}, "tran_manger_cache");
			$("#grid-rserver-table").jqGrid(
					'navGrid',
					"#grid-rserver-pager",
					{ //navbar options
						edit : hasRight("EditRemoteServerNode")        ,
						editicon : 'ace-icon fa fa-pencil blue',
						add : hasRight("AddRemoteServerNode")    ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-rserver-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}

							$(".editRserverDlg_cell").val("");
							$('#editRserverDlg_rtype').val('0');
							$('#editRserverDlg_web_rtype').val('0');

							

							var rowData = $jqgried.jqGrid('getRowData',
									selectid[0]);
							$("#editRserverDlg_code").val(rowData["code"]);
							$("#editRserverDlg_name").val(rowData["name"]);
							$("#editRserverDlg_rtype").val(rowData["rtype"]);
							$("#editRserverDlg_rip").val(rowData["rip"]);
							$("#editRserverDlg_rport").val(rowData["rport"]);

							$("#editRserverDlg_web_rtype").val(rowData["wrtype"]);
							$("#editRserverDlg_web_rip").val(rowData["wrip"]);
							$("#editRserverDlg_web_rport").val(rowData["wrport"]);

							$("#editRserverDlg_remark").val(rowData["remark"]);
							$("#editRserverDlg").dialog("option", "title",g_edit);
							$("#editRserverDlg").dialog("open");
						},
						addfunc : function() {
							$(".editRserverDlg_cell").val("");
							$('#editRserverDlg_rtype').val('0');
							$('#editRserverDlg_web_rtype').val('0');

							$("#editRserverDlg")
									.dialog("option", "title", g_add);
							$("#editRserverDlg").dialog("open");
						},
						del : hasRight("DelRemoteServerNode"),
						delfunc : function() {
							var $jqgried = $("#grid-rserver-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							formatJqGridPage($jqgried);
							var names=[];
							for(i=0;i<selectid.length;i++){
								var rowName=$("#grid-rserver-table").jqGrid('getRowData',selectid[i]).name;

								names.push(rowName);
							}
							var colNames= $jqgried.jqGrid('getGridParam','colModel');
							var param = {
								"ids" : JSON.stringify(selectid)
							};

							OpenConfirmDlg(""+getLanguage("auto_1630")+""+JSON.stringify(names)+""+getLanguage("auto_1631")+"?", function(data) {
								
								PostRequest("/mainFrame/Remote/delJumpServerNode", function(
										data) {
									reloadRserverJqgrid();
								}, param);
								
							}, param);
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					}
			);
			setJqgridWidthAutoAttr("grid-rserver-table", "grid-rserver-pager");
			resizeGirdHeight("grid-rserver-table");
			reloadRserverJqgrid();
		});
		function reloadRserverJqgrid() {
			$("#grid-rserver-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		} 
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-rserver-table").setGridWidth(getContentWidth() - 30)
			setJqgridWidthAutoAttr("grid-rserver-table", "grid-rserver-pager");
			resizeGirdHeight("grid-rserver-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}


	</script>
	<script type="text/javascript" language="javascript">
		$(function () {
					let domNode = $(".TranMangerPage")[0]
					// this.$nextTick(() => {
					window.frameTour = new Shepherd.Tour({
						defaultStepOptions: {
							cancelIcon: {
								enabled: true
							},
							// modalOverlayOpeningPadding: 5,
							// 空白像素的圆角
							// modalOverlayOpeningRadius: 3,    
							// scrollTo: true,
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
