<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
	#editQuestionnaireDlg_starttime-error, #editQuestionnaireDlg_endtime-error, #editQuestionnaireDlg_type-error{
		position: absolute;
	    left: 0px;
	    z-index: 2;
	    bottom: -16px;
	    width: 100%;
	}
	tbody > tr >td:last-child{
		overflow: visible !important;
	}
</style>
</head>

<body>
	<form>
	<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div class="container-fluid  form-horizontal " style="margin-top: 5px">
			<div class="row-fluid form-group">
				<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_01" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_name" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_02" />
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_type"
								class="col-md-12 needtime filter_cell" />
						</div>
					</div>
				</div>
				<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message
								code="4000_06" />
						</label>
						<div class="col-md-8">

							<select id="filter_state" style="width: 100%">

								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="4000_09" /></option>
								<option value="0"><spring:message code="4000_10" /></option>

							</select>
						</div>
					</div>
				</div>
	<div class="col-md-3">
					<div class="row-fluid">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2165"/>
						</label>
						<div class="col-md-8">

							<select id="filter_closestate" style="width: 100%">

								<option value="-1"><spring:message code="4000_08" /></option>
								<option value="1"><spring:message code="auto_676"/></option>
								<option value="0"><spring:message code="auto_677"/></option>

							</select>
						</div>
					</div>
				</div>
	</div>		<div class="row-fluid form-group">
	<div class="col-md-3">
					<div class="row-fluid ">
						<label class="col-md-4 control-label no-padding-right"> <spring:message code='x_0511'/>
						</label>
						<div class="col-md-8">
							<input type="text" id="filter_code" class="col-md-12 filter_cell" />
						</div>
					</div>
				</div>
				
				<div class="col-md-9">
					<div class="btn-group pull-right">
						<button  type='button' class="btn btn-primary " id="query">
							<spring:message code="0000_query" />
						</button>
						<button  type='button' class="btn btn-default " id="clear">
							<spring:message code="0000_clear" />
						</button>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" id="operarea" style="margin-left: 10px">

			<button  type='button' class="btn btn-primary btn-sm" id="create">
				<spring:message code="4000_11" />
			</button>
<button  type='button'  class="btn btn-primary btn-sm" id="openTrain">
				<spring:message code="auto_2167"/>
			</button>
				<button  type='button'  class="btn btn-primary btn-sm" id="closeTrain">
				<spring:message code="auto_2168"/>
			</button>
			
			
		</div>

		<table id="grid-table"></table>
		<div id="grid-pager"></div>
		<div id="editQuestionnaireDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>

					<td><spring:message code="4000_01" /></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_name" name="editQuestionnaireDlg_name"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  required editQuestionnaireDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' /></td>
				</tr>
				<tr>

					<td><spring:message code="auto_2029"/></td>
					<td class="form-group">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left; background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;"><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position:relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name"  class="tomit" style="padding-left: 5px:"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo" class="file-select-input" accept=".jpg,.png,.gif,.bmp" 
								class="editQuestionnaireDlg_cell editEmployeeDlg_cell"/>
							<input type="hidden" id="file_path" class=" editQuestionnaireDlg_cell" />
						</div>
					</td>
				</tr><tr>

					<td><spring:message code="auto_2192"/></td>
					<td class="form-group"> 
					
					<select id="editQuestionnaireDlg_isAnonymous" style="width:140px">
<option value="0"><spring:message code="auto_677"/></option>
<option value="1"><spring:message code="auto_676"/></option>
</select>
					</td>
				</tr>
					<tr>

					<td><spring:message code="4000_44"/></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_remark" name="editQuestionnaireDlg_remark"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  "
						  /></td>
				</tr>
				<tr>
					<td><spring:message code="4000_02" /></td>

					<td class="form-group">


						<div class=" input-group" id="editQuestionnaireDlg_typeInput">
							<input
								class="form-control required editQuestionnaireDlg_cell required editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_type" name="editQuestionnaireDlg_type"
								type="text" readonly="readonly"
								placeholder='<spring:message code="0000_required" />' /> <input
								type='hidden' id="editQuestionnaireDlg_typeid" /> <span
								class="input-group-addon"> <i
								class="fa fa-binoculars bigger-110"></i>
							</span>
						</div>



					</td>
				</tr>
				<tr>
					<td><spring:message code="0000_starttime" /></td>
					<td class="form-group">


						<div class="input-group">
							<input class="editQuestionnaireDlg_cell form-control date-picker editQuestionnaireDlg_needchck"  
								id="editQuestionnaireDlg_starttime"
								name="editQuestionnaireDlg_starttime" type="text"
								placeholder="yyyy-MM-dd HH:mm" /> <span
								id="editQuestionnaireDlg_starttimeIcon"
								class="input-group-addon "> <i
								class="fa fa-calendar bigger-110"></i>
							</span>
						</div>


					</td>
				</tr>
				<tr>
					<td><spring:message code="0000_endtime" /></td>
					<td class="form-group">


						<div class="input-group">
							<input class="editQuestionnaireDlg_cell form-control date-picker editQuestionnaireDlg_needchck"
								id="editQuestionnaireDlg_endtime" type="text" name="editQuestionnaireDlg_endtime"   
								placeholder="yyyy-MM-dd HH:mm" /> <span
								id="editQuestionnaireDlg_endtimeIcon"
								class="input-group-addon "> <i
								class="fa fa-calendar bigger-110"></i>
							</span>
						</div>

					</td>
				</tr>
			</table>
		</div>
	</form>
	<script type="text/javascript">
		function openQuestionnarie(target) {
			 if (!hasRight("2001_OTSmgr_71")    ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			 
			var rowData =	$("#grid-table").jqGrid('getRowData', $(target).attr("rowid"));
			let publicState = rowData["state"] == ""+getLanguage("4000_09") ? "1" : ""
			sessionStorage.setItem("questionnairePubState", publicState);
			parent.AddItem("trainWeb/questionnaire.jsp?id="
					+ $(target).attr("rowid") + "&public="  + publicState,   rowData.name ,false);
		}
		
		function openQuestionnarieViewFunc(target)
		{
			if (!hasRight("2001_OTSmgr_71")       ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			openQuestionnarieView({"id": $(target).attr("rowid")  });
		}
		
		function publishOrStop(target)
		{
			if (!hasRight("2001_OTSmgr_71")     ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			PostRequest(
					"/mainFrame/trainWeb/publishOrSteopQuestionnaire",
					function(data) {

						if (data["result"] == "success") {
							reloadjqgrid();
							 
						} else {
							OpenMsgDlg(data["param"]);
						}
					}, {"id": $(target).attr("rowid")  });
		}
		
		
		
		$(function() {
			var langStr = getLangCode();
			var datePickerLang = langStr == "en" ? "en-US" : "zh-CN";
			  $.validator.addMethod(
			            "editQuestionnaireDlg_compareDate",
			            function (value, element) {
			            	 
			            var startDate = $('#editQuestionnaireDlg_starttime').val();
			            var endDate = $('#editQuestionnaireDlg_endtime').val();
			            
			            if(!IsNull(startDate) && !IsNull(endDate)){
			            	return new Date(Date.parse(startDate.replace("-", "/"))) <= new Date(Date.parse(endDate.replace("-", "/")));            	
			            }
						return true;
			            },
			            ""+getLanguage("auto_2033")+""
				);
				
			checkTextLen(50)//校验输入长度为50

			$('#editQuestionnaireDlg_name').rules("add", {
				checklength: true
			});
			$('#editQuestionnaireDlg_remark').rules("add", {
				checklength: true
			});

			  $('#editQuestionnaireDlg_starttime').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  });
			  
			  $('#editQuestionnaireDlg_endtime').rules("add",{
				  editQuestionnaireDlg_compareDate:true
			  });  
			  
			$("#editQuestionnaireDlg_typeInput").click(function(e) {
				var nodeId = e.target.id || '';
				if(nodeId && nodeId === "editQuestionnaireDlg_type-error"){
					return false;
				}
				OpenselectCommonTree(function(data) {
					$("#editQuestionnaireDlg_typeid").val(data["id"]);
					$("#editQuestionnaireDlg_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 4
				});

			});
			$('#editQuestionnaireDlg_starttime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: datePickerLang
			});

			$('#editQuestionnaireDlg_endtime').datetimepicker({
				format: "YYYY-MM-DD HH:mm",
				locale: datePickerLang
			});
			
			$("#editQuestionnaireDlg_starttimeIcon").click(function() {
				$('#editQuestionnaireDlg_starttime').trigger("focus");
			})
			
			$("#editQuestionnaireDlg_endtimeIcon").click(function(){
				$('#editQuestionnaireDlg_endtime').trigger("focus");
			})
            $("#editEmployeeDlg_photo").change(function() {
            	if(this.files && this.files.length > 0){
            		$("#file-place-name").text(this.files[0].name)
            	}
            	showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img');
            })
			$("#create").click(function() {
				 if (!hasRight("2001_OTSmgr_70")      ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return;
				 }
				$(".editQuestionnaireDlg_cell").val("");
				$("#editQuestionnaireDlg").dialog("option", "title", g_add);
				$("#pic-img").hide();
				resetValidator();
				$("#editQuestionnaireDlg").dialog("open");
			});

			$("#query").click(function() {
				reloadjqgrid();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				
				$("#filter_state").val("-1");
				$("#filter_closestate").val("-1");
			});
			
			
			
			$("#editQuestionnaireDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								maxWidth : 800,
								minWidth: 700,
								modal : true,
								appendTo : "form",
								resizable : true,
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {

												if (!$(".editQuestionnaireDlg_needchck").valid()) {
													return;
												}
												
																												
												var file = document.querySelector('#editEmployeeDlg_photo');
												var formData = new FormData();
										        formData.append("fromFile",file.files[0]);
																					        
										        formData.append("name", $("#editQuestionnaireDlg_name").val());
										        formData.append("remark",$("#editQuestionnaireDlg_remark").val());
												formData.append("typeid",$("#editQuestionnaireDlg_typeid").val());
												formData.append("starttime",$("#editQuestionnaireDlg_starttime").val());
												formData.append("endtime",$("#editQuestionnaireDlg_endtime").val());
												formData.append("isAnonymous",$("#editQuestionnaireDlg_isAnonymous").val());
												formData.append("token", sGet("token"));
												
												
												if ($("#editQuestionnaireDlg").dialog("option","title") == g_edit) {
													//param["id"] = $("#grid-table").jqGrid('getGridParam','selrow');
													formData.append("id", $("#grid-table").jqGrid('getGridParam','selrow'));
												}
												
												
												var postParm={
														src:"/mainFrame/trainWeb/addQuestionnaire",
														data:formData,
														callback: function(data) {
															if (data["result"] == "success") {
																reloadjqgrid();
																$("#editQuestionnaireDlg").dialog("close");
															} else {
																OpenMsgDlg(data["param"]);
															}
															return;										
														},
														processData: false,                // jQuery不要去处理发送的数据
														contentType: false,  
														
												};
												PostRequestPlugin(postParm);	
												
												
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
								}
							});
			$("#grid-table")
					.cacheGrid(
							{
								url : '/mainFrame/trainWeb/selectQuestionnaire',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								shrinkToFit: false,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','code',
											'name', 'type', 'usernumber', 'IsAnonymous',
											'creater', 'creatertime', 'state','isClose','remark','filePath','fileUrl',
											'oper' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', getLanguage('auto_638'),
										'<spring:message code="4000_01"/>',
										'<spring:message code="4000_02"/>',
										'<spring:message code="4000_03"/>',	 ''+getLanguage('auto_2192')+'',
										
										'<spring:message code="4000_04"/>',
									
										
										
										'<spring:message code="4000_05"/>',
										'<spring:message code="4000_06"/>',''+getLanguage('auto_2083')+'',
										''+getLanguage('4000_44')+'','filePath','fileUrl',
										'<spring:message code="4000_07"/>' ],
								colModel : [
										{
											name : 'id',
											width : 60,
											hidden : true,
											editable : true
										},{
											name : 'code',
											width : 100,
											classes: "tomit"
										},
										{
											name : 'name',
											width : 100,
											classes: "tomit"
										},
										{
											name : 'type',
											width : 100,
											classes: "tomit"
										},
										{
											name : 'usernumber',
											width : 100,
											hidden : true,
											classes: "tomit"
										},{
											name : 'IsAnonymous',
											width : 80,
											formatter:'select',
											editoptions:{value:"1:"+getLanguage("auto_676")+";0:"+getLanguage("auto_677")+""},
										}, 
										{
											name : 'creater',
											width : 100
										},
										
										{
											name : 'creatertime',
											width : 100,
											formatter : function(cellvalue, options, rowObject) { 
												return timeNumberToDate(cellvalue,true);
											}
										},
										{
											name : 'state',
											width : 100
										},

										{
											name : 'isClose',
											width : 80,
											formatter:'select',
											editoptions:{value:"0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""},
										},
										
										{
											name : 'remark',
											width : 100,
											classes: "tomit"
										},{
											name : 'filePath',
											width : 150,	
											hidden : true
										},
										{
											name : 'fileUrl',
											width : 150,	
											hidden : true
										},
										{
											name : 'oper',
											width : 200,
											title:false,
											formatter : function(cellvalue,
													options, rowObject) {
												var Fun = "onclick=openQuestionnarie(this)";
												var ViewFun = "onclick=openQuestionnarieViewFunc(this)";
												var publishOrStop = "onclick=publishOrStop(this)";
												
												
												//  return '<button ' + Fun + " rowid= '" + options.rowId + '  class="btn btn-primary btn-sm"  >'+getLanguage('auto_2086')+'</button>';
												return		'<div class="btn-group  table-btns" >' 
													+"<button type='button' class='iconBtn btn-manage'  " + Fun + " rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></button>"
													+"<button  type='button'  class='iconBtn btn-examPreview'  " + ViewFun + " rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_803")+"</span></button>"
													+(rowObject[8] == ""+getLanguage("4000_10")+""?
													"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
													:"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")

												+"</div>"
												;
											}
										} ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],
								pager : $("#grid-pager"),
								sortname: "creatertime",
								sortorder: "desc",
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
								}
							}, "questionnaire_management");
			
			$("#openTrain").click(function( ){openOrCloseTrain(1);});
			$("#closeTrain").click(function( ){openOrCloseTrain(0);});
			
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
									resetValidator();
									$("#editQuestionnaireDlg").dialog("open");
								},
								addfunc : function() {
									$(".editQuestionnaireDlg_cell").val("");
									$("#editQuestionnaireDlg_isAnonymous").val("0");
									$("#editQuestionnaireDlg").dialog("option",
											"title", g_add);
									resetValidator();
									$("#editQuestionnaireDlg").dialog("open");
								},
								del : hasRight("2001_OTSmgr_74")      ,
								delfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										OpenMsgDlg( getLanguage("auto_2671")  );
										return;
									}
									OpenConfirmDlg(
											""+getLanguage("auto_1994")+"",
											function() {

												
												
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										OpenMsgDlg( getLanguage("auto_2671")  );
										return;
									}
									var param = {
										"ids" : JSON.stringify(selectid)
									};
									PostRequest(
											"/mainFrame/trainWeb/forceDelete",
											function(data) {
											 
												
												if (data["result"] == 'Failed') {
													OpenMsgDlg(data["param"]);
												}
												reloadjqgrid();
											}, param);
											})},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");

			reloadjqgrid();
		});
		
		function openOrCloseTrain (param){
			if ( ( param == 0 &&  !hasRight("Questionnaire_closed") ) || ( param == 1 && !hasRight("Questionnaire_open") )  ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			}
			var $jqgried = $("#grid-table");
			var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
			if (selectid.length == 0) {
				OpenMsgDlg( getLanguage("auto_1288")  );
				return;
			}


			var msg = "";
			
			if(param == 1){
				msg = ""+getLanguage("auto_2173")+"?";
			}else
				{
					msg="<div>"+getLanguage("auto_2174")+"?"+				
					"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
						"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
							getLanguage('x_0512') + ":"+
						"</div>"+
						"<div class='inputCont'>"+
							"<select id='questionnaire_canReview'>"+
								"<option value='-1' selected='selected'>" + getLanguage('x_0289') + "</option>"+
								"<option value='0'>" + getLanguage('x_0513') + "</option>"+
								"<option value='1'>" + getLanguage('x_0514') + "</option>"+
							"</select>"+
						"</div>"+
					"</div></div>";
				}
			OpenConfirmDlg(
					msg,
					function(param) {

						PostRequest("/mainFrame/trainWeb/OpenOrClose",
								function(data) {
									
			            				if (data["result"] == "success") { 
			            					$("#grid-table").jqGrid('setGridParam', {
			            						datatype : 'json'
			            					}).trigger('reloadGrid');
			    						} else {
			    							OpenBigMsgDlg(data["param"]);
			    						}

								}, {"ids": JSON.stringify(selectid)  , "state":param ,"canReview": $("#confirmDlgcontent #questionnaire_canReview").val()});
					},param);
			
		}
		
		
		function reloadjqgrid() {
			var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val(),
					"code" : $("#filter_code").val(),
					"state":$("#filter_state").val(),
					"closestate":$("#filter_closestate").val()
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
			resizeGirdHeight("grid-table");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
	</script>
</body>
</html>
