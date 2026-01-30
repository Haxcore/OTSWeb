<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>

</head>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap-duallistbox.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/bootstrap-multiselect.css" />
<link rel="stylesheet" href="/mainFrame/commonResource/theme/assets/css/select2.css" />

<script type="text/javascript" src="/mainFrame/commonResource/js/common.js"></script>

<body class ="dataDictionaryPage">
<style>
	html, body, form{
	 	background-color: #ecf0f5;
	 	height: 100%;
	 	overflow: hidden;
	}
	#pagesWrap{
		height: 100%;
	}
	.form-group{
		display: flex;
	}
	.fd-wrap{
		height: 100%;
		overflow: hidden;
	}
	#pagesWrap legend{
		margin-bottom: 5px;
	}
	html .container-fluid .ui-jqgrid .ui-jqgrid-bdiv{
		overflow-x: auto;
	}
</style>
<style>
	#filter_table{
		display: flex;
	}
	.type-deal{
		display: flex;
	}
	.type-deal .inputCont{
		width: 300px;
	}
	#EditDecDlg .inputList{
		display: flex;
	}
	#EditDecDlg .inputList .inputWrapCom{
		flex: 1;
	}
	#EditDecDlg textarea {
		resize: none;
	}
	.btn-oper a{
		margin-right: 10px;
	}
	
</style>
	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		<div class="container-fluid  form-horizontal "   id="pagesWrap">
		   <two-layout v-on:resize-func = "resize">
		  	<template  v-slot:left>
					<div class="fd-wrap">
						<div id="fd" style="height: 95%; width: 100%; display: flex; flex-direction: column">
							  <legend style="padding-top: 10px"><spring:message code="trainsystemtask"/></legend>
							<div  style="width: 100%; flex: 1;overflow: auto" class="treeWrap">
								<div id="DepTree" style="margin-left: 10px"></div>
							</div>
						</div>
					</div>
				</template>
				<template  v-slot:right>
					<fieldset id="Iteminfo" style="margin-top: 10px;">
						<legend><spring:message code="auto_1987"/></legend>
						<div id="info_basic2" style="width: 100%;">
							<table id="itemgrid">
							</table>
							<div id="itemgrid_nav">
							</div>
						</div>
					</fieldset>
				</template>
		  </two-layout>
      	</div>
      	<div id="EditDecDlg" style="display: none">
			<div class="edittable"> 
				<div>
					<input-wrap label="<spring:message code='auto_2730'/>:"  :required="true">
						<template  v-slot:input-info >
							<textarea id="TrueRule" name="trueRule" class="EditDecDlg_needcheck" cols="70" rows="2"></textarea>
						</template>
					</input-wrap>
				</div>
			</div>
		</div>
		<div id="workflowDlg" style="display: none">
			<input-wrap label="<spring:message code='auto_2701'/>:" :required="true">
				<template  v-slot:input-info >
					<input type="text" id="workflowDlg_name" name="workflowDlg_name" placeholder="<spring:message code='0000_required'/>"  class="workflowDlg_needcheck required"/> 
				</template>
			</input-wrap>
		</div>
		<div id="editdlg" style="display: none; overflow: auto" title="<spring:message code='auto_2731'/>">
			<canvas id="mycanvas" style="border: 2px solid #D0D7E2"></canvas>
		</div>
		<div id="newDlg" style="display: none">
			<table style="width: 100%">
				<tr>
					<td>
						<spring:message code="4000_16"/><span class="required_prompt">*</span>
					</td>
					<td colspan="3">
						<input type="text" style="cursor: pointer; width: 100%" id="newDlg_name" name="newDlg_name"  
							class="need_check TextBoxStyle newDlg_cell needbrow required" />
						
					</td>
				</tr>
				<tr>
					<td>
						<spring:message code="remark"/> 
					</td>
				<td colspan="3">
						<input type="text" id="newDlg_remark" name="remark" style="cursor: pointer; width: 100%"  class="newDlg_cell need_check TextBoxStyle  " />
					</td>
					
				</tr>
				<tr>
				
				
				<td>
				<spring:message code='x_0658'/>
				</td>
				<td>
				<textarea id="newDlg_dep" class="newDlg_cell" rows=""  placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly"  cols="" style="width:100%"></textarea>
				<input id="newDlg_depid" type="hidden" class="newDlg_cell" />
				
				</td>
				</tr>
				
							<tr>
				
				
				<td>
				<spring:message code='x_0659'/>
				</td>
				<td>
				<textarea id="newDlg_quarters" rows="" cols=""   placeholder="<spring:message code='0000_clickselect'/>"  readonly="readonly" class="newDlg_cell"  style="width:100%"></textarea>
				
				<input id="newDlg_quartersid" type="hidden" class="newDlg_cell" />
				</td>
				</tr>
				<tr>
				
				
				<td>
				<spring:message code='x_0660'/>
				</td>
				<td>
				<textarea id="newDlg_employee" rows="" cols=""   placeholder="<spring:message code='0000_clickselect'/>" readonly="readonly" style="width:100%" class="newDlg_cell" ></textarea>
				<input id="newDlg_employeeid" type="hidden" class="newDlg_cell" />
			
				</td>
				</tr>
			</table>
		</div>
		<div id="editLineDlg" style="display: none"> 
			<table>
				<tr>
					<td>
					<spring:message code='auto_2687'/>
					</td>
					<td>
						<select>
							<option><spring:message code='x_0661'/></option>
							<option><spring:message code='x_0662'/></option>
							<option><spring:message code='x_0663'/></option>
							<option><spring:message code='x_0664'/></option>
							<option><spring:message code='x_0665'/></option>
						</select>
					</td>
				</tr>
			</table>
		</div>
		<div id="editActionDlg" style="display: none"> 
			<!-- 培训节点弹窗 -->
			<form class="form-horizontal" role="form">
				<div class="form-group">
					<label class="control-label col-xs-12 col-sm-3 no-padding-right"><spring:message code='auto_2349'/></label>
					<div class="col-xs-12 col-sm-9">
						<!-- #section:plugins/input.select2 -->
						<input readonly id="trainSystemContent" name="trainSystemContent"></input>
						<input type="hidden" readonly id="trainSystemContentID" name="trainSystemContentID"></input>
					</div>
				</div>
				<div class="form-group">
					<label class="control-label col-xs-12 col-sm-3 no-padding-right"><spring:message code='x_0666'/></label>
					<div class="col-xs-12 col-sm-9">
						<input id="reTrain" type="checkbox">
					</div>
				</div>
			</form>
		</div>
		<div id="DepModify" style="display: none">
			<table>
				<tr>
					<td><span><spring:message code="auto_638"/>: </span> </td>
					<td class="form-group"><input type="text" id="DepartmentCode"
						name="DepartmentCode" placeholder="<spring:message code='auto_1546'/>" class="     " /></td>
					<td><span><spring:message code='4000_16'/>: </span><span class="required_prompt"
						style="color: red">*</span></td>
					<td class="form-group"><input type="text" id="DepartmentName"
						name="DepartmentName" class="required    DepModify_needcheck" /></td>
				</tr>
			</table>
		</div>
		<div id="inputDepsDlg" style="display: none">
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
													<p data-v-cbc705a8=""><spring:message code="auto_1547"/></p>
												    <a  href="/mainFrame/Organize/downloadDepModule" class="mt-10 inlineBlock"  >											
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
													<p data-v-cbc705a8=""><spring:message code="auto_1548"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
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
	<script type="text/javascript" src="./js/draw.js"></script>
	<script type="text/javascript" src="./js/JSTrainSystem.js"></script>
	<script type="text/javascript" language="javascript">
	function resetValidator() {
			validateInit.resetForm();
			var errorDomArr = $(".has-error");
			errorDomArr.each(function() {
				$(this).removeClass("has-error");
			})
		}
		var title_add = getLanguage('0000_title_add');
		var title_edit = getLanguage('0000_title_edit');
		$(function() {
			$("#newDlg_dep").click(function(){
				OpenSelecteMulDep(function(data) { //打开成员选择窗口
					
					console.log(data);
					$("#newDlg_dep").val("");
					$("#newDlg_depid").val("");
					$.each(data, function (i, v) {

						var name = v.value;

						if ($("#newDlg_dep").val() == "") {
							$("#newDlg_dep").val(name);
							$("#newDlg_depid").val(v.id);
						}
						else {
							$("#newDlg_dep").val($("#newDlg_dep").val() + "," + name);
							$("#newDlg_depid").val($("#newDlg_depid").val() + "," + v.id);

						}
					});
					
				},$("#newDlg_depid").val());
			});			
			$("#newDlg_quarters").click(function(){
				OpenselecteQuarters(function(data) { //打开成员选择窗口
					
					console.log(data);
					$("#newDlg_quarters").val("");
					$("#newDlg_quartersid").val("");
					$.each(data, function (i, v) {

						if ($("#newDlg_quarters").val() == "") {
							$("#newDlg_quarters").val(v["name"]);
							$("#newDlg_quartersid").val(v["id"]);
						}
						else {
							$("#newDlg_quarters").val($("#newDlg_quarters").val() + "," + v["name"]);
							$("#newDlg_quartersid").val($("#newDlg_quartersid").val() + "," + v["id"]);

						}
					});
				
				},{"isMult":1});
			});
			$("#newDlg_employee").click(function(){
				OpenselecteEmployee(function(data) { //打开成员选择窗口
					
					$("#newDlg_employee").val("");
					$("#newDlg_employeeid").val("");
					$.each(data, function(i,v){
						
						if($("#newDlg_employee").val()=="")
							{
							$("#newDlg_employee").val(v["name"]);
							$("#newDlg_employeeid").val(v["id"]);
							}
						else
							{
							$("#newDlg_employee").val($("#newDlg_employee").val()+","+v["name"]);
							$("#newDlg_employeeid").val($("#newDlg_employeeid").val()+","+v["id"]);
							
							}
					});
					
			
				});
			});
			$.validator.addMethod(
			            "Dep_position_number",
			            function (value, element) {
			            	 
			            var numebr=  $("#number").val();
			        	var regnum=/^[0-9]\d*$/;
			             return new RegExp(regnum).test(numebr);
			            },
			            "<spring:message code='z_0022'/>"
			);
			checkTextLen(50)//校验输入长度为50

			$('#newDlg_name').rules("add", {
				checklength: true
			});
			$('#newDlg_remark').rules("add", {
				checklength: true
			});

			var Layout = new Vue({
					el: "#pagesWrap",
					data: function() {
						return {
							
						}
					},
					methods: {
						resize() {
							setTimeout(function() {
								$("#itemgrid").setGridWidth( $("#Iteminfo").width());
								resizectrl();
							}, 100)
						}
					}
			})
			$("#itemgrid").cacheGrid({ loadError: function () { parent.reload(); },

	                width: $("#Iteminfo").width(),
	                height: getClientHeight() - 160,
	                url:   '/mainFrame/trainWeb/queryTrainSystemItem?auth_range=_Train_SYSTEM_MGR',
	                datatype: 'json',
	                mtype: 'post',
	                postData: { "querycolumn": JSON.stringify(['oper','Name', 'Remark', 'version','Quartersid','Quarters','department','departmentid','employee','employeeid']), "idcolumn": "id" },
	                colNames: [''+getLanguage('s_completion_0005')+'', ''+getLanguage('4000_16')+'', ''+getLanguage('remark')+'', getLanguage('auto_2085')
	                	,'Quartersid', getLanguage('x_0667'), getLanguage('x_0658'), 'departmentid', getLanguage('x_0660'),'employeeid' ],
	                colModel: [
	                	   {
								name: 'oper', 
								index: "oper", 
								align: 'center', 
								title: false, 
								classes: "tomit",
								sorttype: "text"/* ''+getLanguage('auto_2658')+''*/, 
								formatter: function (cellvalue, options, rowObject) {
									
									if(!hasRight("_Train_SYSTEM_MGR_5"))
										{
										return "";
										}
									const delsign = "onclick=design(this)";
									const publish = "onclick=publicTrainSystem(this)";
									const execute = "onclick=executeTrainSystem(this)";
									const checkInfo="onclick=checkInfo(this)"
									let content='<div class="btn-group btn-oper" >' 
														+ "<a  rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
															+ publish + " >"+(cellvalue.publicState? getLanguage('auto_1184') : getLanguage('OK'))
														+"</a>"
														+ "<a  rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
															+ execute + " >"+getLanguage('auto_1670')
														+"</a>"
														+ "<a rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
															+ delsign + " >"+getLanguage("auto_2659")
														+"</a>"
														+ "<a rowid= '" + options.rowId + "' type= '"+rowObject[2]+ "' "
															+ checkInfo + " >"+ getLanguage('auto_1697')
														+"</a>"
												+"</div>";
									
									return content;
								}

		                    },
	                	
	                    { 	name: 'Name',     editable: true },
	                    { 	name: 'remark',     editable: true },  { name: 'version',     editable: true },
	                    
	                    { 	name: 'Quartersid',  hidden: true,   editable: true },
	                	{ 	name: 'Quarters',      editable: true },
	                	{ 	name: 'department',      editable: true },
	                	{ 	name: 'departmentid',  hidden: true,   editable: true },
	                	{ 	name: 'employee',   editable: true },
	                	{ 	name: 'employeeid',  hidden: true,   editable: true },
	                	
	                	
	                 
 

	                ],
	                //  prmNames: { addoper: "addworkoutItem", deloper: "delworkoutItem", editoper: "editworkoutItem" },
	                pager: "#itemgrid_nav",
	                rowNum: 30,
	                
	                rowList: [30, 50, 80],
	                viewrecords: true,
	                rownumbers: true,
	                sortname: "Name",
	                sortorder: "asc",

	                ondblClickRow: function (rowid, irow, iCol, e) {

	                    editworkitem();
	                },
					loadComplete: function() {
						$("#pagesWrap").css("height","100%");
	                }

	            }, "trainsystemtask_mgr_cache");
	        $("#itemgrid").jqGrid('navGrid', "#itemgrid_nav", {
	                edit: hasRight("_Train_SYSTEM_MGR_5"),
	                add: hasRight("_Train_SYSTEM_MGR_4"),
	                del: hasRight("_Train_SYSTEM_MGR_6"),
	                search:false,
			 
	                editfunc:function(){
	                	editworkitem() ;
	                },
	                delfunc:function(){
	                	 var oSelectNode = $("#DepTree").jstree("get_selected");
	                	 
	                	  if ($('#itemgrid').jqGrid('getGridParam', 'selrow')  == null) {
	                          OpenMsgDlg(getLanguage('auto_2671'));
	                          return;
	                      }
	                	  
	                	  
	                     OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function (param) {
	                         PostRequest( "/mainFrame/trainWeb/delTrainSystemItem", function (data) {

	                             if (data["result"] == "success") {


	                             }
	                             else {
	                                 OpenMsgDlg(  data["param"])
	                             }

	                             relaodworkitem();

	                         },{ "id": $('#itemgrid').jqGrid('getGridParam', 'selrow') });

	                     }, oSelectNode
	                     );
	                },
	                addfunc: function () {
	                	  
	                      $("#info").hide();
	                      $("#quarters").val("");
	                      $("#quartersID").val("");
	                      $("#number").val("");
	                   
	                     
	                     
	                      
	                      var oSelectNode = $("#DepTree").jstree("get_selected");

	                      if (oSelectNode.length == 0) {
	                          OpenMsgDlg( ""+getLanguage("auto_2791")+"");
	                          return;
	                      }
	                      $("#newDlg").dialog("option", "title", title_add);


						  $(".newDlg_cell").val("");
						  resetValidator()
	                      $("#newDlg").dialog("open");
	                }
	            });
			$("#newDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
	                modal: true,
	                appendTo: "form",
	                draggable: true,
	                resizeable: true,
	                width: 800,
	                modal: true,
	                autoOpen: false,
	                buttons: 
	                	[

	                        {
	                            text: ""+getLanguage("0000_ok")+"",
	                            "class": "btn btn-primary btn-minier",
	                            click: function () {
	                                
	                            	 if (!$(".need_check").valid()) {

	     	                            return;
									 }
									



	     	                        var data = {};
	     	                        data["name"] = $("#newDlg_name").val();
	     	                        data["remark"] = $("#newDlg_remark").val();

	     	                       	data["employeeids"] = $("#newDlg_employeeid").val();
	     	                      	data["depids"] = $("#newDlg_depid").val();
	     	                     	data["quartersids"] = $("#newDlg_quartersid").val();
	     	                     
	     	                        var oSelectNode = $("#DepTree").jstree("get_selected");

	     	                        data["parentid"] = $(oSelectNode).data("id");

	     	                        var operName = "";
	     	                        if ($("#newDlg").dialog("option", "title") == title_add) {
	     	                            operName = "addTrainSystemItem";
	     	                        }
	     	                        else {
	     	                            data["id"] = $('#itemgrid').jqGrid('getGridParam', 'selrow');

	     	                           
	     	                            operName = "editTrainSystemItem";
	     	                        }

	     	                        data["oper"] = operName;
	     	                        data["isPrimary"] = $("#isPrimary").is(":checked");
	     	                        PostRequest(  "/mainFrame/trainWeb/"+operName, function (data) {

	     	                        	 
	     	                            if (data["result"] == "success") {
	     	                            	relaodworkitem();

	     	                            }
	     	                            else {
	     	                                OpenMsgDlg(  data["param"])
	     	                            }

	     	                             
	     	                            $("#quarters").val("");
	     	                            $("#quartersID").val("");
	     	                            $("#number").val("");
	     	                            $("#isPrimary").prop({ checked: false });

	     	                          {
											 $("#newDlg").dialog("close");
											 resetValidator()
	     	                            }

	     	                        }, data);

	                                
	                            }
	                        },
	         {
	                            text: ""+getLanguage("0000_cancle")+"",
	                            "class": "btn btn-default btn-minier",
	                            click: function () {
									$(this).dialog("close");
									resetValidator()

	                                
	                            }
	                        }



	                    ]
		 
	 
    });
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
			$("#inputDepsDlg").dialog(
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
	"class" : "btn btn-primary btn-minier btn-trainsystem-ok",
	click : function() {
		//console.log($('#chooseFile').val());
		$(".btn-trainsystem-ok").attr("disabled",true);
		if(IsNull($('#chooseFile').val())){
			OpenMsgDlg(""+getLanguage("auto_1539")+"");
			$(".btn-trainsystem-ok").removeAttr("disabled");
			return;
		}

		var file = document.querySelector('#chooseFile');
		var formData = new FormData();
        formData.append("fromFile",file.files[0]);
        formData.append("token", sGet("token"));
        //console.log(formData);
        //$.ajax
         PostRequestPlugin({
			src:"/mainFrame/Organize/importDepartmentsDataFile",
			processData : false,
			contentType : false,
			needshowloading : true,
			data : formData,
			callback: function(data){
				$(".btn-trainsystem-ok").removeAttr("disabled");
				/* 	callback(data,"#addModal"); */
					if (data["result"] == 'Failed') {
						 OpenBigMsgDlg(data["param"]); 
		 
					}else if(data["result"] == 'success'){
						//$('#DepTree').jstree(true).refresh(); // 刷新树
						$('#DepTree').data('jstree',false).empty();
						InitTree();
						OpenMsgDlg(""+getLanguage("auto_1474")+"");
					}			
		
					$('#chooseFile').val('');
					$("#uploadList").empty();
			}
		}); 
	     }                                 
          },							
								{
									text : "<spring:message code='0000_cancle'/>",
									"class" : "btn btn-default btn-minier",
									click : function() {
										$(this).dialog("close");
										resetValidator()

									}
								} ],
						close : function() {
							resetValidator()
						}
					});
		});
		function publicTrainSystem(target){
			PostRequest( "/mainFrame/Induction/publicTrainSystem", function (data) {
					if (data.param) {
						OpenMsgDlg(data.param)
						return;
					}
					relaodworkitem();
			},{id:$(target).attr("rowid")});
		}
		function executeTrainSystem(target){
			
			OpenConfirmDlg(getLanguage('x_0668'), function (data) {
					PostRequest( "/mainFrame/Induction/executeTrainSystem", function (data) {
						if (data.param) {
							OpenMsgDlg(data.param)
							return;
						}
						OpenMsgDlg(getLanguage('x_0669'));
						relaodworkitem();
					},{id:$(target).attr("rowid")});
			});

		}
		function getExporDepartmentsFileData() {
			//console.log("exportDepartmentsDataFile");
			var alink = document.createElement('a');
			alink.href = "/mainFrame/Organize/exportDepartmentsDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);

		}
		function relaodworkitem(){   

			var oSelectNode = $("#DepTree").jstree("get_selected");
			 $("#itemgrid").jqGrid("clearGridData");
             $("#itemgrid").jqGrid('appendPostData', {"auth_range": "_Train_SYSTEM_MGR","id":$(oSelectNode).data("id") });
             $("#itemgrid").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
			 //
			//  PostRequest("/mainFrame/Induction/selTrainSystemContent", function (data) {

			// 		if (data.param) {
			// 			OpenMsgDlg(  data["param"])
			// 			return;
			// 		}
			// 		$("#trainSystemContent").find(".dynamic").remove();
			// 		//动态生成
			// 		data.forEach(e => {
			// 			$("#trainSystemContent").append(`<option class='dynamic' value=\${e.id}>\${e.name}</option>`);
			// 		});
					
			// }, {id:IsNull($(oSelectNode).data("id"))?"803":$(oSelectNode).data("id")});
		}
		function editworkitem() {
            
            $("#info").show();
           
            var id = $('#itemgrid').jqGrid('getGridParam', 'selrow');
            
            if(id == null)
            	{
            	OpenMsgDlg(""+getLanguage("auto_1551")+"");
            	return;
            	}
            var rowdata = $('#itemgrid').jqGrid('getRowData', id);

            $("#newDlg_quartersid").val(rowdata["Quartersid"]);
            $("#newDlg_quarters").val(rowdata["Quarters"]);
            $("#newDlg_dep").val(rowdata["department"]);
            $("#newDlg_depid").val(rowdata["departmentid"]);
            
            $("#newDlg_employee").val(rowdata["employee"]);
            $("#newDlg_employeeid").val(rowdata["employeeid"]);
            $("#newDlg_name").val(rowdata["Name"]);
            $("#newDlg_remark").val(rowdata["remark"]);
           
          
            $("#newDlg").dialog("option", "title", title_edit);

			resetValidator()
            $("#newDlg").dialog("open");

        }
		function InitTree() {
			$("#DepModify").dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 500,
								modal : true,
								appendTo : "form",
								//show: 'fade',
								////hide: 'fade',
								buttons : [
						                {
						                    text: ""+getLanguage("0000_ok")+"",
						                    "class": "btn btn-primary btn-minier",
						                    click: function () {

						                    	if (!$(".DepModify_needcheck").valid()) {
													return;
												}		                    	
						                    	if(containsIllegalChar($("#DepartmentName").val())){//判断部门名称是否包含非负字符
					                                OpenMsgDlg(getLanguage("2001_10")+getLanguage("z_0011"));
					                             	return;
					                            }
												var Title = $("#DepModify").dialog("option","title");
												if (Title == g_add) {
													var selectedNode = ($("#DepTree").jstree("get_selected"));
													PostRequest(
															"/mainFrame/trainWeb/addCommtree",
															function(data) {
																if (data["result"] == "Failed") {
																	OpenMsgDlg(data["param"]);
																	return;
																}
																data = eval("(" + data["param"] +")");
																
																var selectedNode = ($("#DepTree").jstree("get_selected"));
																var js = {
																	data : data["Code"]+ ":"+ $("#DepartmentName").val()
																};
																var NewNode = $("#DepTree").jstree(
																				"create_node",
																				selectedNode,
																				"last",
																				js,
																				null,
																				true);
																$(NewNode).attr("id", data["id"]);
																$(NewNode).data("id",data["id"]);
																$("#DepTree").jstree("open_node",selectedNode);
																$("#DepModify").dialog("close");
																resetValidator()

															},
															{
																"rootid":"803",
																"parentid" : $(selectedNode).data("id"),
																"Name" : $("#DepartmentName").val(),
																"Code" : $("#DepartmentCode").val()
															});
												} else if (Title == g_edit) {
													var selectedNode = ($("#DepTree").jstree("get_selected"));
													PostRequest(
															"/mainFrame/trainWeb/editCommtree",
															function(data) {

																 
																if (data["result"] == "Failed") {
																	OpenMsgDlg(data["param"]);
																	return;
																}
																data = eval("(" + data["param"] +")");
																var selectedNode = ($("#DepTree").jstree("get_selected"));
																var jsondata = $("#DepTree").jstree("rename_node",selectedNode,data["Code"]
																						+ ":"
																						+ $("#DepartmentName").val()) ;
																$("#DepModify").dialog("close");
																resetValidator()

															},
															{"rootid":"803",
																"id" : $(selectedNode).data("id"),
																"Name" : $("#DepartmentName").val(),
																"Code" : $("#DepartmentCode").val()
															});
												}

											}

						                        
						                   
						                },
						 				{
						                    text: ""+getLanguage("0000_cancle")+"",
						                    "class": "btn btn-default btn-minier",
						                    click: function () {
												$(this).dialog("close"); 
												resetValidator()
												
						                    }
						                }
						            ],
								close : function() {
									$(this).dialog("close");
									resetValidator()

								}
							});
			var menuitems = {};

			if (hasRight("_Train_SYSTEM_MGR_1")   ) {
				menuitems["create"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("auto_1552")+"",
					"icon" : "../commonResource/js/jstree/jstreeicon/page_white_add.png",
					"action" : function(obj) {
						$("#DepModify").dialog("option", "title", g_add);
						$("#DepartmentCode").val("");
						$("#DepartmentName").val("");
						resetValidator()
						$("#DepModify").dialog("open");
					}
				};
			} else {
				menuitems["create"] = null;
			}
		    if (hasRight("_Train_SYSTEM_MGR_2") ) {
				menuitems["rename"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("3000_45")+"",
					"icon" : "images/jstreeicon/page_white_edit.png",
					"action" : function(obj) {
						$("#DepModify").dialog("option", "title", g_edit);
						var SelectedNode = $("#DepTree").jstree("get_selected");
						var text = $("#DepTree").jstree("get_text",
								SelectedNode);
						var Code = text.substring(0, text.indexOf(":"));
						var Name = text.substring(text.indexOf(":") + 1);
						$("#DepartmentCode").val(Code);
						$("#DepartmentName").val(Name);
						resetValidator()
						$("#DepModify").dialog("open");
					}
				};
			} else {
				menuitems["rename"] = null;
			}
		    if (hasRight("_Train_SYSTEM_MGR_3")  ) {
				menuitems["remove"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("0000_title_del")+"",
					"icon" : "images/jstreeicon/cut.png",
					"action" : function(obj) {
						var selectedNode = ($("#DepTree")
								.jstree("get_selected"));
						PostRequest("/mainFrame/trainWeb/delCommtree",
								function(data) {
									if (data["result"] == "success") {
										var selectedNode = ($("#DepTree")
												.jstree("get_selected"));
										var jsondata = $("#DepTree").jstree(
												"delete_node", selectedNode);
									} else {
										OpenMsgDlg(data["param"]);
									}
								}, {
									"id" : $(selectedNode).data("id") 
									 
									
								});
					}
				};
			} else {
				menuitems["remove"] = null;
			}
		      {
				menuitems["import"] = null;
			}
		     {
				menuitems["export"] = null;
			}
			menuitems["ccp"] = null;
			menuitems["reflashtree"] = {
				"separator_before" : false,
				"separator_after" : true,
				"label" : ""+getLanguage("3000_47")+"",
				"icon" : "images/jstreeicon/door.png",
				"action" : function(obj) {
					reflashtree();
				}
			};
			
			
			
			$("#DepTree")
			// call `.jstree` with the options object
			.jstree(
					{
						// the `plugins` array allows you to configure the active plugins on this instance
						// it makes sense to configure a plugin only if overriding the defaults
						"json_data" : {
							"ajax" : {
								"type" : "post",
								"url" : "/mainFrame/trainWeb/queryTypeTree",
								"dataType" : "json",
								 "data": {   "rootid": 803 ,"token":sGet("token")}
							}
						},
						"contextmenu" : {
							select_node : true,
							items : menuitems
						},
						"themes" : {
							"theme" : "apple"
						},
						"plugins" :   [ "themes", "json_data", "ui","contextmenu" ]
					}) 
			.bind("select_node.jstree", function() {
				relaodworkitem();
			}).bind("load_node.jstree", function(e, data) {
				data.inst.open_all(-1);
			});
			
		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#itemgrid").setGridWidth( $("#Iteminfo").width());
			$("#itemgrid").setGridHeight(getClientHeight() - 160);
			resizectrl();
		}
		$(function() {
			InitTree();
			//初始化选择框
			$("#trainSystemContent").click(function(){
				parent.selecteInductInner((data)=>{
					$("#trainSystemContent").val(data.Code+":"+data.Name);
					$("#trainSystemContentID").val(data.ID);
				});
			})
		});
		function reflashtree() {
		    $("#DepTree").jstree("refresh", -1);
		}
		function checkInfo(target){
			//状态列表table
			parent.openSelecteInductSystem(()=>{
				console.log('关闭状态机查看');
			},{id:$(target).attr("rowid")})
		}
	</script>
</body>
</html>
