<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	.ui-jqgrid .ui-jqgrid-btable td {
		white-space: nowrap;
		overflow: hidden;
		text-overflow: ellipsis;
	}
</style>
</head>
<body>
	<form>

		<div id="editADIDlg" style="display: none">
			<!--解决第一个编辑被默认选中的问题，这里添加一个隐藏的框 -->
			<input type="text" id="editHonorDlg_texthiden"
				name="editHonorDlg_texthiden" class="editHonorDlg_cell"
				style="width: 1px; height: 0px; border: 0; padding: 0;" />
			<div class="tab-content" id="tab-content">
				<table class=""
					style="border-collapse: separate; border-spacing: 0px 0px; width: 100%; border-color: rgba(255, 255, 255, 0.15); text-align: center;"
					border="1" cellspacing="10">
					<tr>
						<td><spring:message code="auto_1501"/><span class="red1">*</span></td>
						<td class="sec-td">
							<div class="form-group form-div">
								<input type="text" id="editHonorDlg_name"
									name="editHonorDlg_name"
									class="editHonorDlg_cell required editHonorDlg_needcheck" />

							</div>
						</td>

						<td><spring:message code="auto_1502"/><span class="red1">*</span></td>
						<td class="sec-td">
							<div class="form-group form-div">
								<input type="text" id="editHonorDlg_time"
									readonly="readonly" name="editHonorDlg_time"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="editHonorDlg_cell  date-picker  required editHonorDlg_needcheck" />
							</div>
						</td>


						<td><spring:message code="1000_HonorLevel"/><span class="red1">*</span></td>
						<td class="sec-td">
							<div class="form-group form-div">
								<select id="editHonorDlg_level" name="editHonorDlg_level"
									class="required editHonorDlg_needcheck editHonorDlg_cell" style="width: 159px">
								</select>
							</div>
						</td>

					</tr>

					<tr>
						<td><spring:message code="auto_1504"/><span class="red1">*</span></td>
						<td class="sec-td">
							<div class="form-group form-div">
								<input type="text" id="editHonorDlg_issuer"
									name="editHonorDlg_issuer"
									class="editHonorDlg_cell required editHonorDlg_needcheck" />
							</div>
						</td>

						<td><spring:message code="auto_1505"/><span class="red1">*</span></td>
						<td class="sec-td">
							<div class="form-group form-div">
								<input type="text" id="editHonorDlg_doc_number"
									name="editHonorDlg_doc_number"
									class="editHonorDlg_cell required editHonorDlg_needcheck" />
							</div>
						</td>


						<td><spring:message code="auto_1579"/></td>
						<td class="sec-td">
							<div class="form-group form-div">
									<input type="text" id="editHonorDlg_year"
									readonly="readonly" name="editHonorDlg_year"
									placeholder="<spring:message code='0000_clickselect'/>"
									class="editHonorDlg_cell  date-picker" />
							</div>
						</td>
					</tr>

					<tr>
				

						<td><spring:message code="auto_1580"/></td>
						<td colspan="5"><input class="up_file" id="addHonorCef" type="file"
							style="width: 0; height: 0" onchange="uploadCefFile()" /> <!--设置标签不可见  -->
							<div style="text-align: left;">
								<a style="font-size: 12px; color: #333"
									href="javascript:void(0)" id="addHonorCefElemet"><span
									class="glyphicon glyphicon-paperclip"></span><spring:message code="auto_1581"/></a>
								<div class="file-item" id="CEF_fileitem" fileID="" fileName="">
								</div>
							</div>
							</td>

					</tr>

				</table>
			</div>
		</div>

		<table id="grid-honor-table"></table>
		<div id="grid-honor-pager"></div>

		<%@ include file="../../commonResource/jsp/asynhead.jsp"%>
	</form>
	<script type="text/javascript">
		// 清空校验
	function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}
		g_docReady = (function() {
											
			getModelDropDownList('editHonorDlg_level', 'OrgHonorLevelID');//学位类型下拉框数据
			
			$("#addHonorCefElemet").click(function() {
				$("#addHonorCef").trigger("click");
			});
			
			$('#editHonorDlg_time').datepicker({
				language : getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format : "yyyy-mm-dd"
			})
			
			
			$('#editHonorDlg_year').datepicker({
				language : getDatepickerLanguageType(),
				autoclose : true,
			    startView: 2, maxViewMode: 2,minViewMode:2,
				format : "yyyy"
			})
			
			
			$("#editADIDlg")
			.dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : getClientWidth() - 400,
						height : getClientHeight() - 200,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : ""+getLanguage("auto_1582")+"",
						buttons : [
								{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										if (!$(".editHonorDlg_needcheck")
												.valid()) {
											return;
										}
										//debugger;

										var param = {
											"id":GetRequest()["id"],
											"name" : $("#editHonorDlg_name").val(),
											"time" : $("#editHonorDlg_time").val(),
											"level" : $("#editHonorDlg_level").val(),
											"levelValue" : IsNull($("#editHonorDlg_level").val()) ? "" : $("#editHonorDlg_level").find("option:selected").text(),//获取选项内容
											"issuer" : $("#editHonorDlg_issuer").val(),
											"number" : $("#editHonorDlg_doc_number").val(),
											"year" : $("#editHonorDlg_year").val(),
											"fileID" : $("#CEF_fileitem").attr("fileID"),
											"fileName" : $("#CEF_fileitem").attr("fileName"),
											//"filed" : IsNull($("#CEF_fileitem").attr("fileID")) ? "": createFileOper($("#CEF_fileitem").attr("fileName"),$("#CEF_fileitem").attr("fileID"))
										}


										if ($("#editADIDlg").dialog(
												"option", "title") == g_edit) {//编辑
											//获取当前表格中选中行的ID
											var $jqgried = $("#grid-honor-table");
											var selectid = $jqgried.jqGrid(
													'getGridParam',
													'selarrrow');
											//setRowData(selectid[0], param);
											param.honorid=selectid[0]

										} 


										var json = {
											"data" : JSON.stringify(param)
										}
										
										PostRequest("/mainFrame/Organize/addOrEditHonor", function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]); 
												return;
											}else if(data["result"] == 'success'){
												reloadHonorjqgrid();
												$("#editADIDlg").dialog("close");
											}	
										}, json);

									}
								},
								{
									text : "<spring:message code='0000_cancle'/>",
									"class" : "btn btn-default btn-minier",
									click : function() {
										$(this).dialog("close");
									}
								} ],
						close : function() {
							resetValidator()
						}
					});

			
			$("#grid-honor-table")
					.jqGrid(
							{
							 	url : '/mainFrame/Organize/queryActivHonorList',
								datatype : 'local',
								mtype : 'post',
								width : getClientWidth() - 30,
								height : getClientHeight() -271,
								
							/* 	shrinkToFit : false,	 */						
								postData : {
									"querycolumn" : JSON.stringify([ 'id', 'honorName','time', 'level','levelValue', 'issuer',
											'number', 'year','fileID', 'fileName','filed' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', ""+getLanguage("auto_1501")+"", ""+getLanguage("auto_1502")+"",'level',""+getLanguage("1000_HonorLevel")+"",
										""+getLanguage("auto_1504")+"", ""+getLanguage("auto_1505")+"", ""+getLanguage("auto_1579")+"", 'fileID', 'fileName',""+getLanguage("auto_1580")+"" ],
								colModel : [ {
									name : 'id',
									width : 60,
									hidden : true,
									sorttype : "int",
									editable : true
								}, {
									name : 'honorName',
									width : 100
								}, {
									name : 'time',
									width : 100
								}, {
									name : 'level',
									width : 100,
									hidden : true
								}, {
									name : 'levelValue',
									width : 100
								}, {
									name : 'issuer',
									width : 100
								}, {
									name : 'number',
									width : 100
								}, {
									name : 'year',
									width : 100
								}, {
									name : 'fileID',
									hidden : true,
									width : 100
								}, {
									name : 'fileName',
									hidden : true,
									width : 100
								}, {
									name : 'filed',
									width : 300
									/* ,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements( rowObject[8], rowObject[7]); 
									}	 */							
								} ],
								viewrecords : true,
								rowNum : 10,
								rowList : [ 10, 20, 30 ],
								pager : $("#grid-honor-pager"),
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							});
			$("#grid-honor-table")
					.jqGrid(
							'navGrid',
							"#grid-honor-pager",
							{ //navbar options
								edit :hasRight("2000EditHonor")   ,
								editicon : 'ace-icon fa fa-pencil blue',
								add : hasRight("2000AddHonor")   ,
								addicon : 'ace-icon fa fa-plus-circle purple',
								search : false,
								editfunc : function() {
									var $jqgried = $("#grid-honor-table");
									var selectid = $jqgried.jqGrid('getGridParam',
											'selarrrow');
									if (selectid.length == 0) {
										return;
									}

									$(".editHonorDlg_cell").val("");
									$(".file-item").val("");
									$(".file-item").attr("fileID", "");
									$(".file-item").attr("fileName", "");
									$(".file-item").empty();
									$(".up_file").val("");//置空文件标签的值

									var rowData = $jqgried.jqGrid('getRowData',
											selectid[0]);

									$("#editHonorDlg_name").val(rowData["honorName"]);
									$("#editHonorDlg_time").val(rowData["time"]);
									$("#editHonorDlg_level").val(rowData["level"]);
									$("#editHonorDlg_issuer").val(rowData["issuer"]);
									$("#editHonorDlg_doc_number").val(rowData["number"]);
									$("#editHonorDlg_year").val(rowData["year"]);
									
									//构造上传文件标签
									createFileElements("CEF_fileitem",rowData["fileID"],rowData["fileName"]);															
									$(".up_file").val("");//置空文件标签的值

									$("#editADIDlg").dialog("option", "title",g_edit);
									$("#editADIDlg").dialog("open");
								},
								addfunc : function() {
									
									$(".editHonorDlg_cell").val("");
									$(".file-item").val("");
									$(".file-item").attr("fileID", "");
									$(".file-item").attr("fileName", "");
									$(".file-item").empty();
									$(".up_file").val("");//置空文件标签的值
									$("#editADIDlg").dialog("option", "title",
											g_add);
									$("#editADIDlg").dialog("open");
								},
								del : hasRight("2000DelHonor")    ,
								delfunc : function() {
									var $jqgried = $("#grid-honor-table");
									var selectid = $jqgried.jqGrid('getGridParam',
												'selarrrow');
									if (selectid.length == 0) {
											return;
										} 
								
										
									OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function() {
										var param = {
											"ids" : JSON.stringify(selectid)
										};
										PostRequest("/mainFrame/Organize/deleteHonor",
										function(data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											}
											reloadHonorjqgrid();
										}, param);
							});
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-honor-table", "grid-honor-pager");
			//resizeGirdHeight("grid-honor-table", 100);
			reloadHonorjqgrid();
			
           //手动设置警告对话框的位置，解决对话框偏移的问题
			var w = 200;
			var h = 74;
			$("#alertmod_grid-honor-table").css("width",w).css("height",h);
			var x = (getClientWidth()-w)/2-113;
			var y = (getClientHeight()-h)/2-86.5;
			$("#alertmod_grid-honor-table").css("position","absolute");
			$("#alertmod_grid-honor-table").css("top",y).css("left",x);
		});
			$(window).resize(function() {
				$(window).unbind("onresize");
				//resizeGirdHeight("grid-honor-table", 100);
				$(window).bind("onresize", this);
			});
					 
		

		function reloadHonorjqgrid() {

			var g_empId = GetRequest()["id"];
			if(IsNull(g_empId)){
				return;
			}
			$('#grid-honor-table').jqGrid("clearGridData");

			$("#grid-honor-table").jqGrid('appendPostData', {
				"eid" : g_empId
			});
 			$("#grid-honor-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

		}

		function delCefFile(target) {
		   console.log("$(target).attr('FileID'):" + $(target).attr("FileID"));
			$("#" + $(target).attr("parentID")).empty();
			$("#" + $(target).attr("parentID")).attr("FileID", "");

		}
		
		// 能够弹出保存文件对话框
		function downCefFile(target) {
			var alink = document.createElement('a');
			alink.href = "/mainFrame/Organize/downloadCefFile?fileID="
					+ $(target).attr("FileID");
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);
		}
		
		
		function uploadCefFile() {

			var file =  document.querySelector('#addHonorCef');

			if (IsNull(file.files[0])) {//为空则不作处理
				return;
			}

			var fileitem='CEF_fileitem';

			var formData = new FormData();
			formData.append("fromFile", file.files[0]);
			formData.append("type", '2');
			formData.append("prevfileID", $("#" + fileitem).attr("fileID"));
			formData.append("token", sGet("token"));
            PostRequestPlugin({
    			src: "/mainFrame/Organize/uploadCefFile",
    			processData: false,
    			contentType: false,
    			needshowloading: true,
    			data: formData,
    			callback: function(data){

					$(".up_file").val("");//置空文件标签的值

					var fileID = data["fileID"];
					var fileName = data["fileName"];
					console.log("fileID:" + fileID);

					$("#" + fileitem).empty();//置空原来的信息

					var down = "onclick=downCefFile(this)";
					var del = "onclick=delCefFile(this)";

					$("<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
									+ fileName
									+ "'>"
									+ fileName
									+ "</a>"
									+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "
									+ "<i class='glyphicon glyphicon-remove file-delete' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' fileID='"+fileID+"'   parentID='"+fileitem+"' "+del+"></i>")
							.appendTo($("#" + fileitem)); //添加标签			
					$("#" + fileitem).attr("fileID", fileID);
					$("#" + fileitem).attr("fileName", fileName);
    			}
    		});
		}
		
		function createFileOper(fileName, fileID) {
			var down = "onclick=downCefFile(this)";
			var op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
					+ fileName
					+ "' fileID='"
					+ fileID
					+ "'  "
					+ down
					+ ">"
					+ fileName + "</a>";
			return op;
		}
	 
		
		function createFileElements(fileitem, fileID, fileName) {
			if (!IsNull(fileID)) {
				$("#" + fileitem).empty();//置空原来的信息			
				var down = "onclick=downCefFile(this)";
				var del = "onclick=delCefFile(this)";

				$(
						"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"
								+ fileName
								+ "'>"
								+ fileName
								+ "</a>"
								+ "<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "
								+ "<i class='glyphicon glyphicon-remove file-delete' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' fileID='"+fileID+"'   parentID='"+fileitem+"' "+del+"></i>")
						.appendTo($("#" + fileitem)); //添加标签			
				$("#" + fileitem).attr("fileID", fileID);
				$("#" + fileitem).attr("fileName", fileName);
			}

		}
		
	//  function getTabledata() {
	// 		var $jqgrid = $("#grid-honor-table")
	// 		var rows = [];
	// 		var ids = $jqgrid.jqGrid('getDataIDs');
	// 		$.each(ids, function(index, value) {
	// 			var rowdata = $jqgrid.jqGrid('getRowData', value);
	// 		  	if (!IsNull(rowdata["name"])) { 			
	// 				rows.push(rowdata);
	// 			}
	// 		});
	// 		var data = {
	// 			"items" : JSON.stringify(rows)
	// 		};
	// 		return data;
	// 	}

		
	</script>
	<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}

.sec-td {
	min-width: 211px;
}

.red1 {
	color: #F00;
	font-size: 15px;
	font-family: tahoma, arial, "Hiragino Sans GB", "Hiragino Sans GB W3",
		"Microsoft Yahei";
	margin-left: 2px;
}
</style>
</body>
</html>
