<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
</head>
<style>
	body{
		overflow-x: hidden;
	}
</style>
<body>
	<form enctype="multipart/form-data">
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div class="container-fluid  form-horizontal diF filter-form-group-com "  id="filterWrap" style="padding-top: 10px;display: flex;flex-direction:row;">
			<div>
			<div class="row-fluid diF">
				<input-wrap >
					<template  v-slot:input-label >
						<spring:message code="3000_35"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_name" class="col-md-12 filter_cell" />
					</template>
				</input-wrap>
				<input-wrap >
					<template  v-slot:input-label >
							<spring:message code="4000_43"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_code" class="col-md-12  filter_cell" />
					</template>
				</input-wrap>

				<input-wrap >
					<template  v-slot:input-label >
							<spring:message code="2001_10"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_dep" class="col-md-12  filter_cell" />
					</template>
				</input-wrap>
			
				<input-wrap >
					<template  v-slot:input-label >
							<spring:message code="3000_38"/>:
					</template>
					<template  v-slot:input-info >
						<input type="text" id="filter_quarters" class="col-md-12  filter_cell" />
					</template>
				</input-wrap>
			
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code="z_0253" />:
					</template>
					<template v-slot:input-info>
						<input type="text" id="filter_start_time"  placeholder="yyyy-MM-dd" class="col-md-12 filter_cell date-picker"
							readonly="readonly" />
					</template>
				</input-wrap>
			</div>
			<div class="row-fluid diF">
				<input-wrap>
					<template v-slot:input-label>
						<spring:message code="z_0254" />:
					</template>
					<template v-slot:input-info>
						<input type="text" id="filter_end_time"  placeholder="yyyy-MM-dd"
							class="col-md-12 filter_cell date-picker" readonly="readonly" />
					</template>
				</input-wrap>
			</div>
			</div>
			<div class="btn-group filter-botton-wrap" style=" margin-right: 65px;">
				<button class="btn btn-primary "  type='button' id="querySign"><spring:message code="0000_query"/></button>
				<button class="btn btn-default "  type='button' id="clearSign"><spring:message code="0000_clear"/></button>
			</div>
		</div>
			 
		</div>
		<div class="btn-group" style="width: 100%">
		<button class="btn btn-primary btn-sm"  type='button' id="inputSig"><spring:message code="auto_1525"/></button>
		<button class="btn btn-primary btn-sm"  type='button' id="outputSig"><spring:message code="auto_1532"/></button>
	    </div>
		<table id="grid-sig-table"></table>
		<div id="grid-sig-pager"></div>
		<div id="editSigDlg" style="display: none">
		
		
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;border-color: rgba(255, 255, 255, 0.15);text-align: center;"
				border="1" cellspacing="10">
				<tr>
					<td  >
						<spring:message code="3000_35" />
					</td>
					<td >
						<div class="form-group form-div" style="display: flex;">
							<input id="editSigDlg_temp" name="editSigDlg_temp" hidden />
							<input id="editSigDlg_name" name="editSigDlg_name" class="input_cell editSigDlg_cell" readonly="readonly" 
							placeholder="<spring:message code='z_0032' />" style="height: 35px;"/>
							<!-- <span class="input-group-addon "  id="editSigDlg_name_btn"  style="cursor: pointer; width: auto;" ><i class=" fa fa-search"></i></span> -->
							<input id="editSigDlg_id" name="editSigDlg_id" class="input_cell editSigDlg_cell" readonly="readonly" hidden/>
						</div>
						 
					</td>
				</tr>
				<tr>
					<td rowspan="3">
						<spring:message code="z_0245" />
					</td>
					
					<td rowspan="3">
						<div style="width: 159px;height: 159px;background-color: #dddddd;float:left;" id=><img src="#"
								style="width: 159px;height: 159px; display: none;" id="sign-pic-img"></div>
						<div class="form-group" style="float:left; margin-top: 67px;margin-left:5px;width: 192px;">
							<label for="editSigDlg_photo" style="cursor: pointer;"><spring:message code="y_0164"/></label>
							<input type="file" id="editSigDlg_photo" accept=".jpg,.png,.gif,.bmp"
								style="opacity: 0;"
								class="input_cell editSigDlg_cell" onchange="showPic(this.value)">
						</div>
						
					</td>
		
				</tr>
			</table>
		
		</div>
	</div>
		<div id="inputSigsDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
				cellspacing="10">
				<tr>					
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 772px;height:250px;">
							<div class="el-dialog__body">
								<section data-v-cbc705a8="" style="height: 210px;">
									<div data-v-cbc705a8=""
										class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
										<div data-v-cbc705a8=""
											class="el-steps el-step-groups el-steps--vertical">
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="margin-right: 0px;">
															<i class="el-step__line-inner"
																style="transition-delay: 0ms; border-width: 1px; height: 100%;"></i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="z_0255"/> </p>
												    <a  href="/mainFrame/Organize/downloadSignModule" class="mt-10 inlineBlock"  >											
														<button  type="button"  id="down"
															class="el-button el-button--primary el-button--mini">
															<!---->
															<!---->
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													 </a> 
													
												</div>
											</div>
											<div data-v-cbc705a8="" class="el-step-group">
												<div data-v-cbc705a8="" class="el-step is-vertical is-flex"
													style="flex-basis: 100%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="z_0256"/> </p>
													<div data-v-cbc705a8="" class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data" id="eform">
																<button data-v-cbc705a8="" type="button" id="choose"
																	class="el-button el-button--primary el-button--small">
																	<!---->
																	<!---->
																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"  accept=".xls,.xlsx" class="el-upload__input">
															</form>
														</div>
														<ul class="el-upload-list el-upload-list--text" id="uploadList">															 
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
	</form>
	<script type="text/javascript">
	var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
	
		$(function() {			
			var filterWrapVue = new Vue({
				el:"#filterWrap",
				data: function() {
					return {}
				}
			})
	 
 			
			$("#choose").click(function() {
				$("#chooseFile").trigger("click");
			});
			
			 $("#chooseFile").on('change',function() {
				 var file=$("#chooseFile").val();
				var fileName=getFileName(file);
					function getFileName(o){
						var pos=o.lastIndexOf("\\");
						return o.substring(pos+1);
					}			
					$("#uploadList").empty();
					$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"+												 
							"<a class='el-upload-list__item-name'>"+
					      "<i class='el-icon-document'></i>"+
					      "<span >"+fileName+"</span> </a>"+													
					     "</li> ").appendTo($("#uploadList"));	
			 });
			 
			$("#querySign").click(function() {

				var param =getfilterdata();
				 reloadSigJqgrid(param);
				
 			});
			$("#inputSig").click(function() {	
				 if (!hasRight("2000ImportSign")) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputSigsDlg").dialog("open");
			});
			$("#outputSig").click(function() {	
				 if (!hasRight("2000ExportSign") ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				getExportSignFileData();
			});
			
			
			
			$("#clearSign").click(function() {
				$(".filter_cell").val("");
			});
			 
			
			
			 
			$('.date-picker').datepicker({
				language: getDatepickerLanguageType(),
				autoclose : true,
				todayHighlight : true,
				format: "yyyy-mm-dd"
			})	
			
			$("#editSigDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 800,
								height : 420,
								modal : true,
								appendTo : "form",
								resizable : true,
								open:function(event,ui){//解决自动获取焦点的问题
									$(this).parent().focus();
								},
								//show: 'fade',
								////hide: 'fade',
								title : "",
								buttons : [
										{
											text : "<spring:message code='0000_ok'/>",
											"class" : "btn btn-primary btn-minier",
											click : function() {
												
												debugger
																	
												if (!$("#editSigDlg_id").val()) {
													OpenMsgDlg(getLanguage("auto_2676")); 
													return;
												}
												
												var val = $('#sign-pic-img').attr("src");	

												if(IsNull(val) || val == "#"){
													OpenMsgDlg(getLanguage("z_0243")); 
													return;
												} 
																
												var file = document.querySelector('#editSigDlg_photo');
												var formData = new FormData();
										        formData.append("fromFile",file.files[0]);
												formData.append("token", sGet("token"));
																        
												 formData.append("userID" ,$("#editSigDlg_id").val());
												 
												 var operType = $("#editSigDlg").dialog("option","title") == g_add ? "add" :"edit";
												 
												 formData.append("operType" ,operType);
										        
										        
												
												// if ($("#editSigDlg").dialog("option","title") == g_edit) {
													
											    // formData.append("id",editId);	
												// }
												
												PostRequestPlugin({
													src:"/mainFrame/Organize/addOrEditEmployeeSignature",
													processData:false,
													contentType:false,
													needshowloading: true,
													data:formData,
													callback: function(data) {
														HidenLoading();
														if (data["result"] == 'Failed') {
															

															if(data["param"] == 'needConfirm'){

																OpenConfirmDlg(getLanguage("z_0290"), function () {
																	formData.append("canOver" ,"canOver");
																	PostRequestPlugin({
																			src:"/mainFrame/Organize/addOrEditEmployeeSignature",
																			processData:false,
																			contentType:false,
																			needshowloading: true,
																			data:formData,
																			callback: function(odata) {
																				HidenLoading();
																				if (odata["result"] == 'Failed') {
																					
																					OpenMsgDlg(odata["param"]); 
																				 																					
																					return;
																				}else if(odata["result"] == 'success'){
																					reloadSigJqgrid();
																					$("#editSigDlg").dialog("close");
																				}			
																	
																			$('.editSigDlg_cell').val('');																							  
																			$("#editSigDlg_photo").val("");
																			$("#sign-pic-img").hide();
																			}
																		})
																	});


															}else{
																OpenMsgDlg(data["param"]); 
															}
															 
															return;
														}else if(data["result"] == 'success'){
															reloadSigJqgrid();
															$("#editSigDlg").dialog("close");
														}			
											
													  $('.editSigDlg_cell').val('');																							  
													  $("#editSigDlg_photo").val("");
													  $("#sign-pic-img").hide();
													}
												})                           		                                  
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
			$("#inputSigsDlg")
			.dialog(
					{
						closeText : ""+getLanguage("0000_close")+"",
						autoOpen : false,
						width : 800,
						modal : true,
						appendTo : "form",
						resizable : true,
						//show: 'fade',
						////hide: 'fade',
						title : ""+getLanguage("auto_1525")+"",
						buttons : [
									{
									text : "<spring:message code='0000_ok'/>",
									"class" : "btn btn-primary btn-minier btn-SigMsg-ok",
									click : function() {
										console.log($('#chooseFile').val());
										$(".btn-SigMsg-ok").attr("disabled",true);
										if(IsNull($('#chooseFile').val())){
											OpenMsgDlg(""+getLanguage("auto_1539")+"");
											$(".btn-SigMsg-ok").removeAttr("disabled");
											return;
										}
										//ShowLoading();
										var file = document.querySelector('#chooseFile');
										var formData = new FormData();
										formData.append("token", sGet("token"));
								        formData.append("fromFile",file.files[0]);
								        console.log(formData);
								        PostRequestPlugin({
											src:"/mainFrame/Organize/importSignsDataFile",
											processData:false,
											contentType:false,
											needshowloading: true,
											data:formData,
											callback: function(data) {
												/* 	callback(data,"#addModal"); */
												$(".btn-SigMsg-ok").removeAttr("disabled");
												HidenLoading();
												if (data["result"] == 'Failed') {
													 OpenBigMsgDlg(data["param"]); 
									 
												}else if(data["result"] == 'success'){
													reloadSigJqgrid();//刷新表格
													OpenMsgDlg(""+getLanguage("auto_1474")+"");
												}			
												$('#chooseFile').val('');
												$("#uploadList").empty();
											},
										})  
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
			$("#grid-sig-table").cacheGrid(
					{
						url : '/mainFrame/Organize/queryAllEmployeSignatrue',
						datatype : 'local',
						mtype : 'post',
						height : 250,
						width : getContentWidth() - 30,
						shrinkToFit: false,
						postData : {
							"querycolumn" : JSON.stringify([ 'id','photo','name','code', 'dep','quarters','updatetime']),
							"idcolumn" : "id",
							"fromSig" : 'isSig'
						},
					colNames : [ 'ID', getLanguage('z_0245'),getLanguage('2001_16'),getLanguage('4000_43'), getLanguage('3000_36'),getLanguage('3000_38'), getLanguage('auto_2352')],
						colModel : [ {
							name : 'id',
							width : 150,
							hidden : true,
							sorttype : "int",
							editable : true
						}, {
							name : 'photo',
							width : 120,
							formatter:imageFormat,
							sortable: false
						},{
							name : 'name',
							width : 150
						}, {
							name : 'code',
							width : 160
						}, {
							name : 'dep',
							width : 160
						},	{
							name : 'quarters',
							width : 160
						},	{
							name : 'updatetime',
							width : 250
						},					 
						],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],				
						sortname:"updatetime",
						sortorder:'desc',
						pager : $("#grid-sig-pager"),
						multiselect : true,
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
				            $(".head-pic").each(function (index, value) {      	
				                $(value).qtip({
				                    content: {
				                        text: $("<img width=200 height=200 src=" + $(value).attr("src") + "  ></img>")
				                    }, style: {
				                        classes: 'qtip-light'
				                    }
				                });

				            });
				        }
					}, "Sig_mgr_grid_cache");

			var editId="";
			$("#grid-sig-table").jqGrid(
					'navGrid',
					"#grid-sig-pager",
					{ //navbar options
						edit :hasRight("2000EditSign")      ,
						editicon : 'ace-icon fa fa-pencil blue',
						add : hasRight("2000AddSign")        ,
						addicon : 'ace-icon fa fa-plus-circle purple',
						search : false,
						editfunc : function() {
							var $jqgried = $("#grid-sig-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}
							$('.editSigDlg_cell').val('');										  
							$("#editSigDlg_photo").val("");
							$('#sign-pic-img').removeAttr("src");

							$("#sign-pic-img").hide();

							$("#editSigDlg_name").unbind();
							$("#editSigDlg_name").attr("disabled","disabled");
							
							var rowData = $jqgried.jqGrid('getRowData',
									selectid[0]);
							$("#editSigDlg_name").val(rowData["name"]);
							$("#editSigDlg_id").val(rowData["id"]);
				 							    
							 $("#sign-pic-img").attr("src",  $(rowData["photo"]).attr('src'));
							 $("#sign-pic-img").show();
												
							
							$("#editSigDlg").dialog("option", "title",
									g_edit);
							$("#editSigDlg").dialog("open");
						},
						addfunc : function() {
						 
							  $('.editSigDlg_cell').val('');										  
							  $("#editSigDlg_photo").val("");
							  $('#sign-pic-img').removeAttr("src");
							  $("#sign-pic-img").hide();
							  $("#editSigDlg_name").click(function() {
								OpenselecteEmployee(function(data) { //打开成员选择窗口
									if(data.id){
										$("#editSigDlg_name").val(data.name);
										$("#editSigDlg_id").val(data.id);
									}	
								
								},null, false);
							  });
							  $("#editSigDlg_name").removeAttr("disabled");
							  								
							
							$("#editSigDlg").dialog("option", "title",
									g_add);
							$("#editSigDlg").dialog("open");
					
						},
						del : hasRight("2000DeleteSign")      ,
						delfunc : function() {
							var $jqgried = $("#grid-sig-table");
							var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
							if (selectid.length == 0) {
								return;
							}							
							
							var param = {
								"ids" : JSON.stringify(selectid)
							};
	                        OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
							PostRequest("/mainFrame/Organize/delEmployeeSignature",
									function(data) {
										if (data["result"] == 'Failed') {
											OpenMsgDlg(data["param"]);
										}
										reloadSigJqgrid();
									}, param);
	                        });
						},
						delicon : 'ace-icon fa fa-trash-o red',
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			setJqgridWidthAutoAttr("grid-sig-table", "grid-sig-pager");
			resizeGirdHeight("grid-sig-table");
			reloadSigJqgrid();

		});
	 
		function reloadSigJqgrid(data={}) {

  			var param = data;
			param.authType="2000ManageSign";

			$('#grid-sig-table').jqGrid("clearGridData");
			$("#grid-sig-table").jqGrid('appendPostData', param);
			$("#grid-sig-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

		}
		
		function getExportSignFileData() {
 
			//根据表格筛选导出
			OpenExportDlg(function(param){
			  var filter = getfilterdata();
			  filter["fromSig"]="isSig";//标识访客
              filter["sord"] = g_sortorder;
			  filter["sidx"] = g_sortname;
			  filter["authType"] = "2000ManageSign"; 
              if (param["type"] != "all") { 
            	  filter["rows"] =g_rows;
                 filter["start"] =  param["start"] ;
                 filter["end"] =  param["end"] ;
              }
              turnpage('/mainFrame/Organize/exportSignsDataFile', filter);
			});
			
		}
		
		 function imageFormat(cellvalue, options, rowObject) {
			if(!IsNull(cellvalue)){
				  return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
			}else
				 return '<img src="/mainFrame/commonResource/images/default_photo.png"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
		}
		
		 function showPic(filename) {
			var file = document.getElementById("editSigDlg_photo").files[0];
			if (IsNull(file)) {
				//$("#sign-pic-img").hide();
				return;
			}
			var flag = false; //状态
			var arr = [ "jpg", "png", "gif" ,"bmp"];
			//取出上传文件的扩展名
			var index = filename.lastIndexOf(".");
			var ext = filename.substr(index + 1);
			console.log("ext:" + ext + ",filename:" + filename);
			//循环比较
			for (var i = 0; i < arr.length; i++) {
				if (ext.toLowerCase() == arr[i].toLowerCase()) {
					flag = true; //一旦找到合适的，立即退出循环
					break;
				}
			}
			//条件判断
			if (!flag) {//文件名不合法，不做显示处理
				$("#sign-pic-img").hide();
			    return;
			}
			var re = new FileReader();
			re.readAsDataURL(file);
			re.onload = function(re) {
				$("#sign-pic-img").show();
				$("#sign-pic-img").attr("src", re.target.result);
			}
		}

		function resizePageSignPageframe()
		{
			$("#panel-1").css("height", (($("#panel-2").height())+"px"));
 		}
		
		 function getfilterdata()
		{
			return {
				"code" : $("#filter_code").val(),
				"name" : $("#filter_name").val(),
				"departName" : $("#filter_dep").val(),
				"quarters" : $("#filter_quarters").val(),
				"startTime":$("#filter_start_time").val(),
				"endTime":$("#filter_end_time").val()
			};
		}
		
	</script>
	
	<style type="text/css">
.form-div {
	margin: 15px 0;
	width: max-content;
}

.sec-td {
	min-width: 211px;
}
</style>
</body>
</html>
