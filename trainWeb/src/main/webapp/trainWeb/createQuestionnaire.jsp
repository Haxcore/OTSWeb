<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/global.css" />
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
</head>
<style>
	html .ui-jqgrid .ui-jqgrid-bdiv{
       	overflow-x: hidden;
    }
    html, body, form, #pagesWrap{
    	height: 100%
    }
	 #pagesWrap{
    	background-color: #ecf0f5;
    }
    .ptype-wrap{
    	flex-direction: column;
    }
    .fd-wrap-filter-type{
   	    height: 100%;
	    width: 100%;
    	overflow: hidden;
    	padding-left: 15px;
    }
    .fd-wrap-filter-type .title{
    	display: block;
	    width: 100%;
	    padding: 0;
	    margin-bottom: 20px;
	    font-size: 21px;
	    line-height: inherit;
	    color: #333333;
	    border: 0;
	    border-bottom: 1px solid #e5e5e5;
	    padding-top: 15px;
    }
    .hideLeftSlot .two-layout-left{
    	display: none;
    }
    .ptype-wrap {
    	height: 100%;
    }
     .ptype-wrap .treeWrap::-webkit-scrollbar{
    	width: 6px;
    	height: 6px;
    }
</style>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
	<div id ="pagesWrap">
		<two-layout v-on:resize-func = "resize" :class="{'hideLeftSlot': type !== 'forCourse'}">
				<template  v-slot:left>
		      		<div class="fd-wrap fd-wrap-filter-type">
		   				<div class="diF ptype-wrap"  >
		   					 <div class="title"><spring:message code="auto_1667"/></div>
			                 <div style="width: 100%; height: 99%; overflow: auto; flex:1;" class="treeWrap">
			                    <div id="PositionTree" style="margin-top: 10px; margin-left: 10px;">
			                    </div>
			                 </div>
		   				</div> 
		    		</div>
		   		</template>
		       	<template  v-slot:right> 
		       		<div class="container-fluid  form-horizontal" style="padding-top: 10px;">
						<div class="row-fluid form-group" >
 						<div class="col-md-3" >
								<div class="row-fluid ">
									<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_964"/>:
									</label>
									<div class="col-md-8">
										<input type="text" id="filter_desc" class="col-md-12 filter_cell" />
									</div>
								</div>
							</div>
							<div class="col-md-3">
								<div class="row-fluid ">
									<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2539"/>:
									</label>
									<div class="col-md-8">
										<input type="text" id="filter_name" class="col-md-12 filter_cell" />
									</div>
								</div>
							</div>
							<div class="col-md-3">
								<div class="row-fluid ">
									<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_638"/>:
									</label>
									<div class="col-md-8">
										<input type="text" id="filter_code" class="col-md-12 filter_cell" />
									</div>
								</div>
							</div>
							
							<div class="col-md-3">
								<div class="row-fluid">
									<label class="col-md-4 control-label no-padding-right"> <spring:message
											code="auto_2776" />
									</label>
									<div class="col-md-8">
											<select id="filter_type" style="width: 100%">
												<option value=""><spring:message code="4000_08" /></option>
												<option value="SingleSelectQuestion"><spring:message code="4000_22"/></option>
												<option value="MultSelectQuestion"><spring:message code="4000_23"/></option>
												<option value="EssayQuestion"><spring:message code="4000_essayquestion"/></option>
												<!-- <option value="QuestionBlock"><spring:message code="4000_21"/></option> -->
														 
											</select>
									</div>
								</div>
							</div>
							</div>
							<div class="row-fluid form-group" >
							<div class="col-md-3" id="filter_questiontype_div">
								<div class="row-fluid">
									<label class="col-md-4 control-label no-padding-right">
									 <spring:message	code="auto_1667" />:
									</label>
									<div class="col-md-8">
											<input type="text" id="filter_questiontype" class="col-md-12 filter_cell"  readonly placeholder="<spring:message code='0000_clickselect' />"/>
										<input type="text" id="filter_questiontypeid" class="col-md-12 filter_cell"  hidden/>
									</div>
								</div>
							</div>	
							 
							<div class="col-md-3" style="float:right">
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
					</div>
					<div class="btn-group" id="operarea" style="margin-left: 10px">
			
						<button  type='button' style="display:none" class="btn btn-primary btn-sm" id="createBlock">
							<spring:message code="4000_12" />
						</button>
						<button  type='button' class="btn btn-primary btn-sm" id="addQuestion">
							<spring:message code="4000_13" />
						</button>
						<button  type='button' class="btn btn-primary btn-sm" id="addquestionFrom">
							<spring:message code="4000_14" />
						</button>
						
						<button  type='button' class="btn btn-primary btn-sm" id="create">
							<spring:message code="auto_2258"/>
						</button>
						
						 <button  type='button' class="btn btn-primary btn-sm move" id="up">
							<spring:message code="auto_617"/>
						</button>
						
						<button  type='button' class="btn btn-primary btn-sm move" id="down">
							<spring:message code="auto_618"/>
						</button>
						
						<button class="btn btn-primary btn-sm"  type='button' id="inputQuestion"><spring:message code="auto_1525"/></button>
					         <button class="btn btn-primary btn-sm"  type='button' id="outputQuestion"><spring:message code="auto_1532"/></button>
					</div>
			
					<table id="grid-table"></table>
					<div id="grid-pager"></div>
		   		</template>
		   	</two-layout>
		</div>
		
		
		<div id="editQuestionnaireDlg"
			title="<spring:message code="4000_00" />" style="display: none">
			<table
				style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
				cellspacing="10">
				<tr>

					<td><spring:message code="4000_19" /></td>
					<td class="form-group"><input type="text"
						id="editQuestionnaireDlg_name" name="editQuestionnaireDlg_name"
						style="width: 100%"
						class="editQuestionnaireDlg_cell  required editQuestionnaireDlg_needchck required"
						placeholder='<spring:message code="0000_required"/>' />
						
						<input type="hidden" id="editQuestionnaireDlg_id" class="editQuestionnaireDlg_cell"/>
						</td>
				</tr>

			</table>
		</div>
			<div id="inputQuestionsDlg" style="display: none">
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
															
															<div class="el-step__icon-inner">1</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_2259"/></p>
												  <a href="javascript:void(0)" id="alinkdownModule" class="mt-10 inlineBlock">									
														<button  type="button"  id="down"
															class="el-button el-button--primary el-button--mini">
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
															
															<div class="el-step__icon-inner">2</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div data-v-cbc705a8="" class="el-step-content ml-10">
													<p data-v-cbc705a8=""><spring:message code="auto_2260"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
													<div data-v-cbc705a8="" class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data" id="eform">
																<button data-v-cbc705a8="" type="button" id="choose"
																	class="el-button el-button--primary el-button--small">
																	
																	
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
	var LayoutCreateQuestion = null;
	function getfilterdata(){
		var oSelectNode = $("#PositionTree").jstree("get_selected");
		
		var type = gettypeforadd();
		return {
			"id" : g_questionnaireid,
			"type":type,
			"filter" : $("#filter_type").val(),
			"name": $("#filter_name").val(),
			"qttypeid": $(oSelectNode).data("id") || "",
			"code": $("#filter_code").val(),
			"questiondesc":$("#filter_desc").val(),
			"questiontypeids":$("#filter_questiontypeid").val()
			
			//"type":"forNaire"
			
		};
	}
	function getPageTag() {
		var paramType =  GetRequest()["type"];
		var pageTag = paramType === "forCourse" ? "question" : "exam";
		return pageTag;
	}
	
	var g_initselect = [];
	$(function() {
		var pageType = GetRequest()["type"];
		LayoutCreateQuestion = new Vue({
	       	el: "#pagesWrap",
	       	data: function() {
	       		return {
	       			configData: [
					],
					filterData: {},
					type: pageType
	       		}
	       	},
	       	created: function() {
	       	},
	       	methods: {
	       		filterSearch: function (data) {
	       			this.filterData = Object.assign({}, data);
	       			reload();
	       			
	       		},
	       		resize: function () {
	       		}
	       	},
	       	mounted: function() {
	       		if(pageType === "forCourse") {
	       			initTreeType();
	       		}
	       	}
	     });
		
		function initTreeType() {
			// type: forInquiryresource 调查题目 forresource 计分题库
			var rootId = "801";
			$("#PositionTree").jstree({
		        "json_data":{
		               "ajax": {
		               	 "type": "post",
		                   "url":  "/mainFrame/trainWeb/queryTypeTree",
		                   "dataType": "json" ,
		                   "data": {"rootid": rootId,"token":sGet("token")}
		               }
		           },
		           "themes":{
		               "theme": "apple"
		           },
		          "plugins": ["themes", "json_data", "ui"]
		     }).bind("select_node.jstree", function () {
		    	 reloadjqgrid();
		    }).bind("load_node.jstree", function (e, data) {
		       	 data.inst.open_all(-1); 
		    });
		}
			
		$("#alinkdownModule").click(
				function() {
					$("#alinkdownModule").attr(
							'href',
							"/mainFrame/trainWeb/downloadModule?type=forNaire");
					//	$("#alinkdownModule").click();
				});
		$("#choose").click(function() {
			$("#chooseFile").trigger("click");
		});
		$("#chooseFile")
				.on(
						'change',
						function() {
							var file = $("#chooseFile").val();
							var fileName = getFileName(file);
							function getFileName(o) {
								var pos = o.lastIndexOf("\\");
								return o.substring(pos + 1);
							}
							$("#uploadList").empty();
							$(
									"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>"
											+ "<a class='el-upload-list__item-name'>"
											+ "<i class='el-icon-document'></i>"
											+ "<span >" + fileName
											+ "</span> </a>" + "</li> ")
									.appendTo($("#uploadList"));
						});

		$("#inputQuestion").click(function() {

			if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" ||  */GetRequest()["type"] == "forCourseNaire")) {//来自于课程
				if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				}
			}else  if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
			}
			isPublicFunc(function(){
			$('#chooseFile').val('');
			$("#uploadList").empty();
			$("#inputQuestionsDlg").dialog("open");
			});
		});

		$("#outputQuestion").click(function() {
			getExportQuestionsFileData();
		});

		$("#inputQuestionsDlg")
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
											"class" : "btn btn-primary btn-minier btn-createquestionnaire-ok",
											click : function() {
												$(".btn-createquestionnaire-ok").attr("disabled",true);
												if (IsNull($('#chooseFile')
														.val())) {
													OpenMsgDlg(""+getLanguage("auto_1539")+"");
													$(".btn-createquestionnaire-ok").removeAttr("disabled");
													return;
												}

												var file = document
														.querySelector('#chooseFile');
												var formData = new FormData();
												formData.append("fromFile",
														file.files[0]);
												formData.append("id", g_questionnaireid);
												formData.append("token", sGet("token"));
												/* 	formData.append("type", IsNull(GetRequest()["type"]) ?"forNaire": ("forCourse" == GetRequest()["type"] ? "forCourseNaire":"")); */
												var type = "";
												if(IsNull(GetRequest()["type"])||"forCourseNaire" == GetRequest()["type"]||"undefined" == GetRequest()["type"])
													{
													type ="forNaire" ;
														
													
													}
												if("forCourse" == GetRequest()["type"])
													{
														type ="forCourseNaire" ;
													}
												
												var paramData = {

													"url" : "/mainFrame/trainWeb/selectRepositoryQuestion",
													"type" : "forInquiryresource",
													"currentType":IsNull(GetRequest()["type"]) ?"forNaire": ("forCourse" == GetRequest()["type"] ? "forCourseNaire":""),
													"currentId":g_questionnaireid
												};				
												formData.append("type", type);
												

												var postParm={
														src:"/mainFrame/trainWeb/importQuestionsDataFile",
														data:formData,
														callback: function(data) {
															$(".btn-createquestionnaire-ok").removeAttr("disabled");
															if (data["result"] == 'Failed') {
																OpenBigMsgDlg(data["param"]);

															} else if (data["result"] == 'success') {
																reloadjqgrid();//刷新表格
																if(data["param"].indexOf('警告信息') == -1) {
																	OpenMsgDlg(data["param"]);
																}else {
																	OpenBigMsgDlg(data["param"]);
																}
															}

															$('#chooseFile').val('');
															$("#uploadList").empty();
														},
														processData : false, // jQuery不要去处理发送的数据
														contentType : false, 
														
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
	});


		function getExportQuestionsFileData() {
			var alink = document.createElement('a');
			/* alink.href = "/mainFrame/trainWeb/exportQuestionsDataFile?id="
					+ g_questionnaireid + "&type=" + (IsNull(GetRequest()["type"]) ?"forNaire": ("forCourse" == GetRequest()["type"] ? "forCourseNaire":"")); */
			
			
			var type = "";
			if(IsNull(GetRequest()["type"])||"forCourseNaire" == GetRequest()["type"]||"undefined" == GetRequest()["type"])
				{
				type ="forNaire" ;
					
				
				}
			if("forCourse" == GetRequest()["type"])
				{
					type ="forCourseNaire" ;
				}
						
			/* alink.href = "/mainFrame/trainWeb/exportQuestionsDataFile?id="+ g_questionnaireid + "&type=" +type;
			
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink); */
			//根据表格筛选导出
			OpenExportDlg(function(param){
			  var filter = getfilterdata();
			  
	          filter["sord"] = g_sortorder;
	          filter["sidx"] = g_sortname;
	          var url = "";
	          if (param["type"] != "all") { 
	        	  filter["rows"] =g_rows;
	             filter["start"] =  param["start"] ;
	             filter["end"] =  param["end"] ;
			  }
			  filter["expQuestionType"]=param["expQuestionType"];
	          turnpage( "/mainFrame/trainWeb/exportQuestionsDataFile?id="+ g_questionnaireid + "&type=" +type, filter);
			
			},{showQuestionType:true,showScoreTypeDsc:false});
		}
		function OpenPerViewQuestionn(target) {

			OpenPerViewQuestionnDlg({
				"id" : $(target).attr("rowid"),
				"type":"questionnaire"
			});
		}

		function editQuestionForQuestionnarie(target) {
			
			if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
				if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				}
			}else if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
			}
			var param = {
				"id" : $(target).attr("rowid"),
				"ownerid" : g_questionnaireid,
				"fortype" : "forQuestionnaire",
			};
			isPublicFunc(function(){
			PostRequest(
					//"/mainFrame/trainWeb/getQuestionJsonData",
					"/mainFrame/trainWeb/selectQuestionJsonDataById",
					function(param) {
						param.pageTag = getPageTag();
						if (param["questiontype"] == 'mulselectquestionexam') {
							OpenmultSingleQuestionDlg(
									function(data) {

										var param = {
											"data" : JSON.stringify(data),
											"ownerid" : g_questionnaireid,
											"type":gettypeforadd(),
										};

										PostRequest(
												"/mainFrame/trainWeb/addOrEditQuestionMultSelectForQuestionnaire",
												function(data) {

													if (data["result"] == "success") {
														reloadjqgrid();

													} else {
														OpenMsgDlg(data["param"]);
													}
												}, param);

									}, param);

						}
						if (param["questiontype"] == 'selectquestionexam') {
							OpenSingleQuestionDlg(
									function(data) {
										var param = {
											"data" : JSON.stringify(data),
											"ownerid" : g_questionnaireid,
											"type":gettypeforadd(),
											
										};

										PostRequest(
												"/mainFrame/trainWeb/addOrEditQuestionSingleForQuestionnaire",
												function(data) {

													if (data["result"] == "success") {
														reloadjqgrid();

													} else {
														OpenMsgDlg(data["param"]);
													}
												}, param);

									}, param);
						}

						if (param["questiontype"] == 'essayquestionexam') {
							param["fortype"] = "forQuestionnaire";

							OpeneasyQuestionDlg(
									function(data) {
										var param = {
											"data" : JSON.stringify(data),
											"type":gettypeforadd(),
											"ownerid" : g_questionnaireid,
											"id" : g_questionnaireid 			
										};

										PostRequest(
												"/mainFrame/trainWeb/addOrEditEssayQuestionForQuestionnaire",
												function(data) {

													if (data["result"] == "success") {
														reloadjqgrid();

													} else {
														OpenMsgDlg(data["param"]);
													}
												}, param);

									}, param);
						}
						if (param["questiontype"] == 'questionblock') {

							$("#editQuestionnaireDlg_name").val(param["title"]);
							$("#editQuestionnaireDlg_id").val(param["id"]);
							$("#editQuestionnaireDlg").dialog("option",
									"title", g_edit);
							$("#editQuestionnaireDlg").dialog("open");
						}

					}, param);
			});

		}

		function deleteQuestionForQuestionnarie(target) {
			//debugger;
			/* if(!IsNull(publish)&&!!parseInt(publish)){
				
				OpenMsgDlg(""+getLanguage("auto_1807")+"");
				return;
			}; */
			if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
				if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
					OpenMsgDlg(""+getLanguage("auto_2031")+"");
					return;
				}
			}else  if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return false;
			}
			var ids = [];

			var param = {

				"ids" : "[" + JSON.stringify($(target).attr("rowid")) + "]",
				"type":gettypeforadd(),
				"ownerid" : g_questionnaireid
			};
			isPublicFunc(function(){
			OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param) {

				PostRequest(
						"/mainFrame/trainWeb/deleteQuestionForQuestionnaire",
						function(data) {

							if (data["result"] == "success") {
								reloadjqgrid();

							} else {
								OpenMsgDlg(data["param"]);
							}
						}, param);

			}, param);
			});
			return;
		}
		$(function() {
			 
			let _type = GetRequest()["type"];
			
			console.log('_type',_type);
		
			if(IsNull( _type) || _type == 'undefined' ||  _type == "forCourse" || _type=='forStudyProject'){
				$("#addquestionFrom").hide();
			}else{
				$("#addquestionFrom").show();
			}
			
			if(!IsNull( _type) &&  _type == "forCourse")//
			{
			    $(".move").hide();
			    $("#filter_questiontype_div").show();
			}
		    else
			{
			    $(".move").show();
			    $("#filter_questiontype_div").hide();

			}
			
			$("#filter_questiontype").click(
				function()	{
					OpenselectMulCommonTree(function (data) {
						
						$("#filter_questiontype").val(data.names || "");
						$("#filter_questiontypeid").val(data.ids || "");	
 
					}, {
						"url": "/mainFrame/trainWeb/queryTypeTree",
						"rootid": "801",
						"selectedids": $("#filter_questiontypeid").val(),
						"onlyGetName": true,
					});

				}
			);


			
			$("#addquestionFrom").click(
					function() {
						/* if(!IsNull(publish)&&!!parseInt(publish)){
							
							OpenMsgDlg(""+getLanguage("auto_1807")+"");
							return;
						}; */
						if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
							if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
								OpenMsgDlg(""+getLanguage("auto_2031")+"");
								return;
							}
						}else  if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
								OpenMsgDlg(""+getLanguage("auto_1807")+"");
								return false;
						}
						var paramData = {

							"url" : "/mainFrame/trainWeb/selectRepositoryQuestion",
							"type" : "forCourseInquiryresource",
							"id":GetRequest()["ownerid"]
						};
 
						openSelecteQuestion(
								function(param,dlg) {
									isPublicFunc(function(){
									var type = "";
								 
									debugger;
									
									if(IsNull(GetRequest()["type"])||"forCourseNaire" == GetRequest()["type"]||"undefined" == GetRequest()["type"])
										{
										type ="forNaire" ;
											
										
										}
									if("forCourse" == GetRequest()["type"])
										{
											type ="forCourseNaire" ;
										}
									 
									var json = {
										"id" : g_questionnaireid,
										"data" : JSON.stringify(param),
										"type" :  type
									};

									PostRequest(
											"/mainFrame/trainWeb/addQuestion_parentType",
											function(data) {

												if (data["result"] == 'Failed') {
													//提示重复的编号信息，弹出选择对话框，是否覆盖重复的编号
													coveredQuestionCodeFunc(data,"/mainFrame/trainWeb/addQuestion_parentType",json,function(){
														dlg.dialog("close");
														reloadjqgrid();	
													})	
												}
												else
													{
													dlg.dialog("close");
													reloadjqgrid();
													}
												

											}, json);
									});
									}, paramData)
					});

			
			$("#create")
					.click(
							function() {
								isPublicFunc(function(){
								/* if(!IsNull(publish)&&!!parseInt(publish)){
									
									OpenMsgDlg(""+getLanguage("auto_1807")+"");
									return;
								}; */
								if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
									if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
										OpenMsgDlg(""+getLanguage("auto_2031")+"");
										return;
									}
								}else if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
										OpenMsgDlg(""+getLanguage("auto_1807")+"");
										return false;
								}
								var type = "";
								 
								if(IsNull(GetRequest()["type"])||"forCourseNaire" == GetRequest()["type"]||"undefined" == GetRequest()["type"])
									{
									type ="forNaire" ;
										
									
									}
								if("forCourse" == GetRequest()["type"])
									{
										type ="forCourseNaire" ;
									}
								
								var paramData = {

									"url" : "/mainFrame/trainWeb/selectRepositoryQuestion",
									"type" : "forInquiryresource",
									"currentType":IsNull(GetRequest()["type"]) ?"forNaire": ("forCourse" == GetRequest()["type"] ? "forCourseNaire":""),
									"currentId":g_questionnaireid
								};

								openSelecteQuestion(
										function(param,dlg) {
											var type = "";
											 
											if(IsNull(GetRequest()["type"])||"forCourseNaire" == GetRequest()["type"]||"undefined" == GetRequest()["type"])
												{
												type ="forNaire" ;
													
												
												}
											if("forCourse" == GetRequest()["type"])
												{
													type ="forCourseNaire" ;
												}
											var json = {
												"id" : g_questionnaireid,
												"data" : JSON.stringify(param),
												"type" : type
											};

											PostRequest(
													"/mainFrame/trainWeb/addQuestion_parentType",
													function(data) {

														if (data["result"] == 'Failed') {
															 
															//提示重复的编号信息，弹出选择对话框，是否覆盖重复的编号
															coveredQuestionCodeFunc(data,"/mainFrame/trainWeb/addQuestion_parentType",json,function(){
																dlg.dialog("close");
																reloadjqgrid();	
															})	
															
														}
														else
															{
															dlg.dialog("close");
															reloadjqgrid();
															}
														

													}, json);
										}, paramData)
								});
							});

			$("#createBlock").click(function() {
				/* if(!IsNull(publish)&&!!parseInt(publish)){
					
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return;
				}; */
				if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" ||  */GetRequest()["type"] == "forCourseNaire")) {//来自于课程
					if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
						OpenMsgDlg(""+getLanguage("auto_2031")+"");
						return;
					}
				}else if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
						OpenMsgDlg(""+getLanguage("auto_1807")+"");
						return false;
				}
				isPublicFunc(function(){
					$(".editQuestionnaireDlg_cell").val("");
					$("#editQuestionnaireDlg").dialog("option", "title", g_add);
					$("#editQuestionnaireDlg").dialog("open");
				});		

			});
			$
					.contextMenu({
						trigger : 'left',

						selector : '#addQuestion',
						build : function($trigger, e) {
							
							var itemsAry = {};
							itemsAry["_1"] = {
								name : ""+getLanguage("4000_22")+"",
								icon : "sendemail"
							};
							itemsAry["_2"] = {
								name : ""+getLanguage("4000_23")+"",
								icon : "sendemail"
							};
							itemsAry["_3"] = {
								name : ""+getLanguage("4000_essayquestion")+"",
								icon : "sendemail"
							};
							/*
							itemsAry["_4"] = {
								name : ""+getLanguage("4000_scalequestion")+"",
								icon : "sendemail"
							};
							*/

							return {
								callback : function(key, options) {
									isPublicFunc(function(){
									/* if(!IsNull(publish)&&!!parseInt(publish)){
										
										OpenMsgDlg(""+getLanguage("auto_1807")+"");
										return;
									}; */
									if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
										if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
											OpenMsgDlg(""+getLanguage("auto_2031")+"");
											return;
										}
									}else if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
											OpenMsgDlg(""+getLanguage("auto_1807")+"");
											return false;
									}
									var oSelectNode = $("#PositionTree").jstree("get_selected");
									var pttypeValue = {
						        		qtype: $(oSelectNode).data("id") ?  $("#PositionTree").jstree("get_text", oSelectNode) : "",
						        		qtypeid: $(oSelectNode).data("id") || "",
						           	};
									if (key == "_3") {
										var param = {
											"fortype" : "forQuestionnaire",
 											"content" : "",
											"pageTag": getPageTag()
										};
										param = Object.assign(param,pttypeValue);
										OpeneasyQuestionDlg(
												function(param) {
													var json = {
														"data" : JSON
																.stringify(param),
																"type":gettypeforadd(),
																
														"id" : g_questionnaireid,														 
														"ownerid" : g_questionnaireid,
														"type":gettypeforadd()

													};
													PostRequest(
															"/mainFrame/trainWeb/addOrEditEssayQuestionForQuestionnaire",
															function(data) {

																if (data["result"] == "success") {
																	reloadjqgrid();

																} else {
																	OpenMsgDlg(data["param"]);
																}
															}, json);

												}, param);
									}
									if (key == "_2") {
										var p = {
											'title':'',  
											"fortype":"forQuestionnaire",
											"questiontype":"mulselectquestionexam",
							 				'pickAnswers':[],
							 				"items":[
							 					{"no":"A","title":"","id":guidGenerator()},
							 					{"no":"B","title":"","id":guidGenerator()}
							 					,
							 					{"no":"C","title":"","id":guidGenerator()}
							 					,
							 					{"no":"D","title":"","id":guidGenerator()}
						 					],
						 					"minitems":"1",
						 					"maxitems":"4",
						 					"pageTag": getPageTag()
								 		}
										p = Object.assign(p, pttypeValue);
										OpenmultSingleQuestionDlg(function(data) {

											var param = {
												"data" : JSON.stringify(data),
												"ownerid" : g_questionnaireid,
												"type":gettypeforadd()
											};
											PostRequest(
													"/mainFrame/trainWeb/addOrEditQuestionMultSelectForQuestionnaire",
													function(data) {

														if (data["result"] == "success") {
															reloadjqgrid();

														} else {
															OpenMsgDlg(data["param"]);
														}
													}, param);

										},p);
									}
									if (key == "_1") {
										var p = {
											'title':'', 
											'difficult':"0",
											"fortype":"forQuestionnaire",
											"questiontype":"selectquestionexam",
											/* "tag":{
												options: [],
										        values: []
										     },  */
							 				"items":[
							 					{"no":"A","title":"","id":guidGenerator()},
							 					{"no":"B","title":"","id":guidGenerator()}
							 					,
							 					{"no":"C","title":"","id":guidGenerator()}
							 					,
							 					{"no":"D","title":"","id":guidGenerator()}
							 					],
							 					"pageTag": getPageTag()
										}
										p = Object.assign(p, pttypeValue);
										debugger
										OpenSingleQuestionDlg(function(data) {
											console.log(JSON.stringify(data));
											var param = {
												"data" : JSON.stringify(data),
												"ownerid" : g_questionnaireid,
												"type":gettypeforadd()
											};
											PostRequest(
													"/mainFrame/trainWeb/addOrEditQuestionSingleForQuestionnaire",
													function(data) {

														if (data["result"] == "success") {
															reloadjqgrid();

														} else {
															OpenMsgDlg(data["param"]);
														}
													}, param);

										}, p);
									}
								});
								},
								items : itemsAry

							};
						
						}
					});

			$("#editQuestionnaireDlg_type").click(function() {
				if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" ||  */GetRequest()["type"] == "forCourseNaire")) {//来自于课程
					if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
						OpenMsgDlg(""+getLanguage("auto_2031")+"");
						return;
					}
				}else if(IsNull(GetRequest()["type"]) && !IsNull(publish)&&!!parseInt(publish)){
					
					OpenMsgDlg(""+getLanguage("auto_1807")+"");
					return;
				};
				OpenselectCommonTree(function(data) {

					$("#editQuestionnaireDlg_typeid").val(data["id"]);
					$("#editQuestionnaireDlg_type").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 4
				});

			});
			$('#editQuestionnaireDlg_starttime').datepicker({
				autoclose : true,
				todayHighlight : true
			})

			$('#editQuestionnaireDlg_endtime').datepicker({
				autoclose : true,
				todayHighlight : true
			})

			$("#query").click(function() {
				
				reloadjqgrid();
				
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
				$("#filter_type").val("");
			});

			$("#editQuestionnaireDlg")
					.dialog(
							{
								closeText : ""+getLanguage("0000_close")+"",
								autoOpen : false,
								width : 600,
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

												if (!$(
														".editQuestionnaireDlg_needchck")
														.valid()) {
													return;
												}
										 
												var param = {
													"name" : $(
															"#editQuestionnaireDlg_name")
															.val(),
															"type":GetRequest()["type"],

													"owner" : g_questionnaireid

												};
											 
												if ($("#editQuestionnaireDlg").dialog("option","title") == g_edit) {
												/* 	param["id"] = $(
															"#grid-table")
															.jqGrid(
																	'getGridParam',
																	'selrow'); */
													param["id"]=	$("#editQuestionnaireDlg_id").val(param["id"]);
												}

												PostRequest(
														"/mainFrame/trainWeb/addorEditQuestionBlock",
														function(data) {

															if (data["result"] == "success") {
																reloadjqgrid();
																$(
																		"#editQuestionnaireDlg")
																		.dialog(
																				"close");
															} else {
																OpenMsgDlg(data["param"]);
															}
														}, param);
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
			
			var reqUrl= GetRequest()["type"] == "forCourse" ? "/mainFrame/trainWeb/selectRepositoryQuestion" : "/mainFrame/trainWeb/queryQuestionnaire_question";

			$("#grid-table").jqGrid(
							{
								url : reqUrl,
								datatype : 'local',
								mtype : 'post',
								height :  getClientHeight()-250,
								width : getClientWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id',
											'no','code', 'type', 'classtype','remark' ,'name',
											'mustdo','qttype', 'oper' ]),
									"idcolumn" : "id",
									
								},
								colNames : [ 'id',
										'<spring:message code="4000_15"/>',''+getLanguage('auto_638')+'',
										'<spring:message code="4000_18"/>',
										'classtype','<spring:message code="auto_964"/>',
										'<spring:message code="auto_2539"/>',
										'<spring:message code="4000_17"/>',	''+getLanguage('auto_1667')+'',
										'<spring:message code="4000_07"/>' ],
								colModel : [
										{
											name : 'id',
											width : 60,
											editable : true,
											hidden : true
										},
										{
											name : 'no',
											width : 160,
											editable : true,
											hidden : true
										},{
											name : 'code',
											width :80
										},
										{
											name : 'type',
											width :300
										},
										{
											name : 'classtype',
											hidden : true,
											width : 300
										},{
											name : 'remark',
											width : 300
										},
										{
											name : 'name',
											formatter : trim,
											width : 300
										},
										{
											name : 'mustdo',
											width : 300,
											hidden : true
										},{
											name : 'qttype',
											width : 80,
											hidden : gettypeforadd() == "forNaire" ? true : false,
											sortable:false,

										},
										{
											name : 'oper',
											width : 300,
											title:false,
											sortable:false,
											formatter : function(cellvalue,
													options, rowObject) {
												var Fun = "onclick=OpenPerViewQuestionn(this)";
												var delFunc = "onclick=deleteQuestionForQuestionnarie(this)";
												var editFunc = "onclick=editQuestionForQuestionnarie(this)";
												return "	<div class='btn-group'><button  type='button'  class='btn btn-primary btn-sm'  " + Fun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_803")+"</button>"
														+ "<button  type='button'  class='btn btn-primary btn-sm'  _type='"+ rowObject[4]  +"'    " + editFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_edit")+"</button>"
														+ "<button  type='button'  class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button></div>";
											}
										}, ],
								viewrecords : true,
								rowNum : 30,
								 shrinkToFit: false,
								rowList : [ 30, 60, 100 ],
								pager : $("#grid-pager"),
								sortname: "",
					            sortorder: "desc",
								multiselect : true,
								loadComplete : function() {
									var table = this;
									setTimeout(function() {
										updatePagerIcons(table);
									}, 0);
									
									 
									if(g_initselect.length > 0)
									{ 
									$.each(g_initselect, function(i,v){
							 			$( "#grid-table" ).jqGrid("setSelection", v,true);	
							 			 
							 		});
									g_initselect = [];
									}
								},
								gridComplete: function () {
									 
									 g_rows = this.p.rowNum;
					                 g_sortname = this.p.sortname;
					                 g_sortorder = this.p.sortorder;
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

								},
								addfunc : function() {

								},
								del : true,
								delfunc : function() {
									var $jqgried = $("#grid-table");
									var selectid = $jqgried.jqGrid(
											'getGridParam', 'selarrrow');
									if (selectid.length == 0) {
										return;
									}
									formatJqGridPage($jqgried);
									var param = {
										"ids" : JSON.stringify(selectid),
										"ownerid" : g_questionnaireid,
										"type":gettypeforadd()
									};
									if (typeof (GetRequest()["type"]) != 'undefined' && (/* GetRequest()["type"] == "forCourse" || */ GetRequest()["type"] == "forCourseNaire")) {//来自于课程
										if(!!parseInt(sessionStorage.getItem("cPubState"))){//判断课程的发布状态
											OpenMsgDlg(""+getLanguage("auto_2031")+"");
											return;
										}
									}else  if(IsNull(GetRequest()["type"]) && !!parseInt(sessionStorage.getItem("questionnairePubState"))){			
											OpenMsgDlg(""+getLanguage("auto_1807")+"");
											return false;
									}
									OpenConfirmDlg(
											""+getLanguage("auto_1630")+"",
											function(param) {
												isPublicFunc(function(){
												PostRequest(
														"/mainFrame/trainWeb/deleteQuestionForQuestionnaire",
														function(data) {
															if (data["result"] == 'Failed') {
																alert(data["param"]);
															}
															reloadjqgrid();
														}, param);
												});
												}, param);
								},
								delicon : 'ace-icon fa fa-trash-o red',
								refresh : true,
								refreshicon : 'ace-icon fa fa-refresh green'
							});
			
			$("#up").click(function(){
	            var allIds= $("#grid-table").jqGrid('getDataIDs');
				var ids = $("#grid-table").jqGrid('getGridParam', 'selarrrow');
				ids=orderSelarrrow(allIds,ids);
				if(ids.length > 0)
					{
					var param = {"questionids":JSON.stringify(ids),
							"dir":"up",
							"id" : g_questionnaireid,
							"type":gettypeforadd(),
							};
					
					var postParm={
							src:"/mainFrame/trainWeb/moveQuestionnaire",
							data : param,
							callback:function(data) {
								
						 		reloadjqgrid();
						 		g_initselect = ids;
							},
							
					};
					PostRequestPlugin(postParm);	
					
					}
			});
			$("#down").click(function(){
				
				var allIds= $("#grid-table").jqGrid('getDataIDs');
				var ids = $("#grid-table").jqGrid('getGridParam', 'selarrrow');
				ids=orderSelarrrow(allIds,ids);
				if(ids.length > 0)
				{
					var param = { 
							"questionids":JSON.stringify(ids),
							"dir":"down",
							"id" : g_questionnaireid,
							"type":gettypeforadd(),	
							};
					var postParm={
							src:"/mainFrame/trainWeb/moveQuestionnaire",
							data : param,
							callback:function(data) {
								reloadjqgrid();
						 		g_initselect = ids;
							}
							
					};
					PostRequestPlugin(postParm);	
					
				}		 
			});
			
			
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			 
			reloadjqgrid();
			$(window).resize(function() {
				$(window).unbind("onresize");
				 
				$(window).bind("onresize", this);
			});
			
			if(typeof(parent.resizeQuestionnaireQuestionManagementframe) != 'undefined')
			{
			parent.resizeQuestionnaireQuestionManagementframe();	
			}
		});
		var g_questionnaireid = GetRequest()["id"];
		var publish=GetRequest()["public"];
		function reloadjqgrid() {
			
			$("#grid-table").jqGrid('clearGridData');
			$("#grid-table").jqGrid('appendPostData', getfilterdata());
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}
		function isPublicFunc(callbackFunc){
			
 			PostRequest("/mainFrame/trainWeb/checkQuesionnaireState",function(data){
 				
 				if(data["result"]=="success"){
 					
 					callbackFunc();
 				}else{
 	 				OpenMsgDlg(data["param"]);
 			    	return;
 				}
 			},{"id":g_questionnaireid,"type":GetRequest()["type"],"parentId":GetRequest()["ownerid"]});	
		}
		
		function gettypeforadd(){
			if("forCourse" == GetRequest()["type"]){
				return "forCourseNaire" ;
			}
			return "forNaire" ;
		}
	</script>
</body>
</html>
