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

	<form>
		<%@ include file="../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
		  <div class="container-fluid  form-horizontal "   id="pagesWrap">
		  <two-layout v-on:resize-func = "resize">
		  	<template  v-slot:left>
					<div class="fd-wrap">
						<div id="fd" style="height: 95%; width: 100%; display: flex; flex-direction: column">
							  <legend style="padding-top: 10px"><spring:message code="2001_10"/></legend>
							<div  style="width: 100%; flex: 1;overflow: auto" class="treeWrap">
								<div id="DepTree" style="margin-left: 10px"></div>
							</div>
						</div>
					</div>
				</template>
				
					<template  v-slot:right>
						<fieldset id="Iteminfo" style="margin-top: 10px;">
						 	<legend><spring:message code="auto_1541"/></legend>
			                <div id="info_basic2" style="width: 100%;">
			                	<button class="btn btn-primary btn-sm" id="batchSet" type='button'>
									<spring:message code="z_0790"/>
										 
									</button>
									
			                    <table id="itemgrid">
			                    </table>
			                    <div id="itemgrid_nav">
			                    </div>
			                </div>
	                	</fieldset>
					</template>
		  </two-layout>
 
      </div>
		<div id="batchSetDlg" style="display: none">
		  <table style="width: 100%">
		  		  	 <tr>
                <td>
                    <spring:message code="2001_10"/>:<span class="required_prompt">*</span>
                </td>
                <td colspan="3">
                    <textarea   type="text" style="cursor: pointer; width: 100%" id="batchSetDlg_Dep" name="batchSetDlg_Dep" placeholder="<spring:message code='0000_clickselect'/>"
                        readonly="readonly" class="need_check TextBoxStyle needbrow required batchSetDlg_cell" ></textarea>
                        
                    <input type="hidden" id="batchSetDlg_Depid" class="batchSetDlg_cell" />
                </td>
            </tr>
		        <tr>  <td>
                    <spring:message code="auto_1543"/><span class="required_prompt">*</span>
                </td>
                <td colspan="3">
                    <textarea type="text" style="cursor: pointer; width: 100%" id="batchSetDlg_quarters" name="batchSetDlg_quarters" placeholder="<spring:message code='0000_clickselect'/>"
                        readonly="readonly" class="need_check TextBoxStyle needbrow required batchSetDlg_cell" ></textarea>
                    <input type="hidden" id="batchSetDlg_quartersid" class="batchSetDlg_cell" />
                </td>
            </tr>

            
		
         
            <tr>
                <td>
                    <spring:message code="auto_1544"/><span class="required_prompt">*</span>
                </td>
                <td>
                    <input type="text" id="batchSetDlg_number" name="batchSetDlg_number" class="need_check TextBoxStyle required batchSetDlg_cell" />
                </td>
                <td>
                    <spring:message code="auto_1545"/><input type="checkbox" id="batchSetDlg_isPrimary" />
                </td>
            </tr>
            
             </table>
		</div>
		
		    <div id="newDlg" style="display: none">
			<p style="color: red" id="info"> <spring:message code="0000_okdlg"/>:<spring:message code="auto_1542"/></p>
			<div style="display: flex;">
				<div style="width: 165px;text-align: right;">
					<spring:message code="auto_1543"/><span class="required_prompt">*</span>
				</div>
				<div style="margin-left: 10px;flex: 1;">
					<input type="text" style="cursor: pointer; width: 100%" id="quarters" name="quarters" placeholder="<spring:message code='0000_clickselect'/>"
						readonly="readonly" class="need_check TextBoxStyle needbrow required" />
					<input type="hidden" id="quartersID" />
				</div>
				
			</div>
			<div style="display: flex;margin-top: 20px;">
				<div style="width: 165px;text-align: right;">
					<spring:message code="auto_1544"/><span class="required_prompt">*</span>
				</div>
				<div style="margin-left: 10px;flex: 1;">
					<input type="text" id="number" name="number" class="need_check TextBoxStyle required" style="width: 100%"/>
				</div>
			</div>
			<div style="display: flex;align-items: center; margin-top: 20px;">
				<div style="width: 165px;text-align: right;margin-right: 10px;">
					<spring:message code="auto_1545"/>
				</div>
				<input type="checkbox" id="isPrimary" />
			</div>
    </div>
		<div id="DepModify" style="display: none">
			<table>
				<tr>
					<td><span><spring:message code="auto_638"/>: </span> </td>
					<td class="form-group"><input type="text" id="DepartmentCode"
						name="DepartmentCode" placeholder="<spring:message code='auto_1546'/>" class="     " /></td>
					<td><span><spring:message code="2001_10"/>: </span><span class="required_prompt"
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
	<script type="text/javascript" language="javascript">
    var title_add = ""+getLanguage("3000_170")+"";
	var title_edit = ""+getLanguage("3000_171")+"";
	
		function resetValidator() {
			validateInit.resetForm();
			var errorDomArr = $(".has-error");
			errorDomArr.each(function() {
				$(this).removeClass("has-error");
			})
		}

		$(function() {
			 
			
			 $.validator.addMethod(
			            "Dep_position_number",
			            function (value, element) {
			            	 
			            var numebr=  value;
			        	var regnum=/^[0-9]\d*$/;
			             return new RegExp(regnum).test(numebr);
			            },
			            "<spring:message code='z_0022'/>"
			    );
			  $('#number').rules("add",{
				  Dep_position_number:true
			  });	
			  $('#batchSetDlg_number').rules("add",{
				  Dep_position_number:true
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
			 $("#batchSetDlg_Dep").on("click",function () {
			
			OpenSelecteMulDep(function(data) { 
				/* 				$("#DepartMentCode").val(data["ID"]) ;
				 $("#DepartMentName").val(data["Name"]) ; */
				console.log(data);
				$("#batchSetDlg_Dep").val("");
				$("#batchSetDlg_Depid").val("");
				$.each(data, function(i,v){
					
					var name = v["value"];
					
					if($("#batchSetDlg_Dep").val()=="")
						{
						$("#batchSetDlg_Dep").val(name);
						$("#batchSetDlg_Depid").val(v["id"]);
						}
					else
						{
						$("#batchSetDlg_Dep").val($("#batchSetDlg_Dep").val()+","+name);
						$("#batchSetDlg_Depid").val($("#batchSetDlg_Depid").val()+","+v["id"]);
						
						}
				});
				
				
			},$("#batchSetDlg_Depid").val() );
			 });
			
			 $("#batchSetDlg_quarters").on("click",function () {

				//   if($("#newDlg").dialog("option", "title") == title_edit)
				// 	  {
				// 	  return;
				// 	  }		  
				  
				  
            	  OpenselecteQuarters(function (datas) {
            		$("#batchSetDlg_quarters").val("");
                  $("#batchSetDlg_quartersid").val("");
            		  $.each(datas, function(i,v){
            			  
            			if($("#batchSetDlg_quarters").val() == "")
            				{
            				$("#batchSetDlg_quarters").val(v["quartersname"]);	
            				$("#batchSetDlg_quartersid").val(v["id"] );	
            				}
            			else
            				{
            				$("#batchSetDlg_quarters").val($("#batchSetDlg_quarters").val()+","+v["quartersname"]);	
            				$("#batchSetDlg_quartersid").val($("#batchSetDlg_quartersid").val()+","+v["id"] );
            				}
                    

            		  })
            		  
                      



                  }, {"isMult":"1", "selectData":{  "ids":  $("#batchSetDlg_quartersid").val(), "names":$("#batchSetDlg_quarters").val()  }  });

              });
			
			 $("#quarters").on("click",function () {

				  if($("#newDlg").dialog("option", "title") == title_edit)
					  {
					  return;
					  }
				  
				  
				  
             	  OpenselecteQuarters(function (datas) {
             		$("#quarters").val("");
                   $("#quartersID").val("");
             		  $.each(datas, function(i,v){
             			  
             			if($("#quarters").val() == "")
             				{
             				$("#quarters").val(v["quartersname"]);	
             				$("#quartersID").val(v["id"] );	
             				}
             			else
             				{
             				$("#quarters").val($("#quarters").val()+","+v["quartersname"]);	
             				$("#quartersID").val($("#quartersID").val()+","+v["id"] );
             				}
                     
 
             		  })
             		  
                       



                   }, {"isMult":"1", "selectData":{  "ids":  $("#quartersID").val(), "names":$("#quarters").val()  }  });

               });
			
			
			  $("#itemgrid").cacheGrid({ loadError: function () { parent.reload(); },

	                width: $("#Iteminfo").width(),
	                height: getClientHeight() - 160,
	                url:   '/mainFrame/Organize/queryworkitem',
	                datatype: 'json',
	                mtype: 'post',
	                postData: { "querycolumn": JSON.stringify(['quartersCode','quartersName', 'quartersID', 'number', 'isPrimary','isPrimarytext','depname']), "idcolumn": "id" },
	                colNames: [ getLanguage('auto_1549'),''+getLanguage('auto_1543')+'', ''+getLanguage('auto_1549')+'',''+getLanguage('auto_1544')+'', 'isPrimary', ''+getLanguage('auto_1545')+'',''+getLanguage('2001_10')+''],
	                colModel: [

						{ name: 'quartersCode',     editable: true },
						{ name: 'quartersName',     editable: true },
						{ name: 'quartersID',   hidden: true, hidedlg: true, align: 'center', editable: true },
						{ name: 'number',    editable: true },
						{ name: 'isPrimary',   editable: true , hidden: true},
						{ name: 'isPrimarytext',   editable: true,sortable:false },
						{ name: 'depname',   editable: true }

	                ],
	                //  prmNames: { addoper: "addworkoutItem", deloper: "delworkoutItem", editoper: "editworkoutItem" },
	                pager: "#itemgrid_nav",
	                rowNum: 30,
	                rowList: [30, 50, 80],
	                viewrecords: true,
	                rownumbers: true,
	                sortname: "depname",
	                sortorder: "asc",
					multiselect : true,
	                ondblClickRow: function (rowid, irow, iCol, e) {

	                    editworkitem();
	                },
					loadComplete: function() {
						$("#pagesWrap").css("height","100%");
	                }

	            }, "dep_mgr_cache");
	            $("#itemgrid").jqGrid('navGrid', "#itemgrid_nav", {
	                edit:   hasRight("2000EditDepPosition")  ,
	                add: hasRight("2000AddDepPosition")   ,
	                del:hasRight("2000DelDepPosition")     ,
	                search:false,
	               
					search:false,
	                editfunc:function(){
	                	editworkitem() ;
	                },
	                delfunc:function(){

						var $jqgried = $("#itemgrid");
						var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg( ""+getLanguage("auto_1550")+"");
	                        return;
						}
						var _param = {
							"ids" : JSON.stringify(selectid),

						};

	                	var oSelectNode = $("#DepTree").jstree("get_selected");

	                	  
	                    OpenConfirmDlg(""+getLanguage("auto_1538")+"?", function (param) {
	                        PostRequest( "/mainFrame/Organize/delworkoutItem", function (data) {

								if(data["result"] !== "success" && data["param"]){
									OpenMsgDlg( data["param"])
								}
	                            relaodworkitem();

	                        },_param);

	                    }, oSelectNode);
	                },
	                addfunc: function () {
	                	  
	                      $("#info").hide();
	                      $("#quarters").val("");
	                      $("#quartersID").val("");
	                      $("#number").val("");
	                   
	                     
	                     
	                      
	                      var oSelectNode = $("#DepTree").jstree("get_selected");

	                      if (oSelectNode.length == 0) {
	                          OpenMsgDlg( ""+getLanguage("auto_1220")+"");
	                          return;
	                      }
	                      $("#newDlg").dialog("option", "title", title_add);

						  resetValidator()
	                      $("#newDlg").dialog("open");
	                }
	            });
	           
			 $("#newDlg").dialog({ closeText: ""+getLanguage("0000_close")+"",
	                modal: true,
	                appendTo: "form",
	                draggable: true,
	                resizeable: true,
					width: 630,
					height:300,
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
	     	                        data["quartersID"] = $("#quartersID").val();
	     	                        data["number"] = $("#number").val();

	     	                        var oSelectNode = $("#DepTree").jstree("get_selected");

	     	                        data["parentdepid"] = $(oSelectNode).data("id");

	     	                        var operName = "";
	     	                        if ($("#newDlg").dialog("option", "title") == title_add) {
	     	                            operName = "addworkoutItem";
	     	                        }
	     	                        else {
	     	                            data["id"] = $('#itemgrid').jqGrid('getGridParam', 'selrow');

	     	                           
	     	                            operName = "editworkoutItem";
	     	                        }

	     	                        data["oper"] = operName;
	     	                        data["isPrimary"] = $("#isPrimary").is(":checked");
	     	                        PostRequest(  "/mainFrame/Organize/"+operName, function (data) {

	     	                        	 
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

	                                
	                            }
	                        }



	                    ]
		 
	 
	            });
			 
			 $("#batchSet").click(function(){
					
				 
				 $("#batchSetDlg .batchSetDlg_cell").val("");
				 $("#batchSetDlg #batchSetDlg_isPrimary").prop("checked",false);
				 resetValidator()
				 $("#batchSetDlg").dialog("open");
				 
			});
			
			$("#batchSetDlg").dialog(
					{ //成员管理窗口
						 
						autoOpen : false,
						title:getLanguage("z_0791"),
						width : 600,
						modal : true,
						appendTo : "form",
						resizable: false,
						//show: 'fade',
						////hide: 'fade',
						buttons : [
								{
									text : "<spring:message code='3000_26'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										 if (!$(".need_check").valid()) {

			     	                            return;
			     	                        }

										 
										if($("#batchSetSelectDep_depid").val() == "")
										{
										OpenMsgDlg(getLanguage("z_0634"));
										return;
										}  
										if($("#batchSetDlg_quartersid").val() == "")
											{
											OpenMsgDlg(getLanguage("z_0635"));
											return;
											}
										 var data = {};
										  
										 
										 
											 
											 
											 
											 
											  
												 
											 data["depids"]=$("#batchSetDlg_Depid").val();
											 data["quartersids"]=$("#batchSetDlg_quartersid").val();
												 data["number"]=$("#batchSetDlg_number").val();
													 data["isPrimary"]=$("#batchSetDlg_isPrimary").is(":checked");
											 
												
											 
										 
										
											PostRequestPlugin({
												src: "/mainFrame/Organize/batchUpdateDepQuarters",
												needshowloading: true,
												data: data,
												callback: function(data){
													 
													relaodworkitem();
												}
											});
										
											
											
										$(this).dialog("close");
									}
								}, {
									text : "<spring:message code='3000_27'/>",
									"class" : "btn btn-primary btn-minier",
									click : function() {
										$(this).dialog("close");
									}
								} ],
						close : function() {
							
						}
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
			 	 
			$("#inputDepsDlg")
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
	"class" : "btn btn-primary btn-minier btn-dep-ok",
	click : function() {
		//console.log($('#chooseFile').val());
		$(".btn-dep-ok").attr("disabled",true);
		if(IsNull($('#chooseFile').val())){
			OpenMsgDlg(""+getLanguage("auto_1539")+"");
			$(".btn-dep-ok").removeAttr("disabled");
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
				$(".btn-dep-ok").removeAttr("disabled");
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
									}
								} ],
						close : function() {
						}
					});
		});

		function getExporDepartmentsFileData() {
			//console.log("exportDepartmentsDataFile");
			var oSelectNode = $("#DepTree").jstree("get_selected");

			var alink = document.createElement('a');
			alink.href = "/mainFrame/Organize/exportDepartmentsDataFile";
			var filter_DepID = $(oSelectNode).data("id");
			if(!IsNull(filter_DepID)){
				alink.href += "?id="+filter_DepID;
			}
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);

		}
		function relaodworkitem()
		{   var oSelectNode = $("#DepTree").jstree("get_selected");
			 $("#itemgrid").jqGrid("clearGridData");
             $("#itemgrid").jqGrid('appendPostData', { "Filter_DepID":$(oSelectNode).data("id") });
             $("#itemgrid").jqGrid('setGridParam', { datatype: 'json' }).trigger('reloadGrid');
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

            $("#quarters").val(rowdata["quartersName"]);
            $("#quartersID").val(rowdata["quartersID"]);
            $("#number").val(rowdata["number"]);
            $("#isPrimary").prop({ checked: rowdata["isPrimary"] == "1" });


          
            $("#newDlg").dialog("option", "title", title_edit);

			resetValidator()
            $("#newDlg").dialog("open");

        }
		function InitTree() {
			$("#DepModify")
					.dialog(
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

						                    	if (!$(".DepModify_needcheck")
														.valid()) {
													return;
												}
						                    			                    	
						                    	if(containsIllegalChar($("#DepartmentName").val())){//判断部门名称是否包含非负字符
					                                OpenMsgDlg(getLanguage("2001_10")+getLanguage("z_0011"));
					                             	return;
					                             }

												var Title = $("#DepModify")
														.dialog("option",
																"title");
												if (Title == g_add) {
													var selectedNode = ($("#DepTree")
															.jstree("get_selected"));
													PostRequest(
															"/mainFrame/Organize/addOrEditDepartment",
															function(data) {
																if (data["result"] == "Failed") {
																	OpenMsgDlg(data["param"]);
																	return;
																}
																var selectedNode = ($("#DepTree")
																		.jstree("get_selected"));
																var js = {
																	data : data["code"]
																			+ ":"
																			+ $(
																					"#DepartmentName")
																					.val()
																};
																var NewNode = $(
																		"#DepTree")
																		.jstree(
																				"create_node",
																				selectedNode,
																				"last",
																				js,
																				null,
																				true);
																$(NewNode).attr("id", data["id"]);
																$(NewNode)
																		.data(
																				"id",
																				data["id"]);
																$("#DepTree")
																		.jstree(
																				"open_node",
																				selectedNode);

																$("#DepModify")
																		.dialog(
																				"close");
															},
															{
																"parentid" : $(
																		selectedNode)
																		.data(
																				"id"),
																"name" : $(
																		"#DepartmentName")
																		.val(),
																"code" : $(
																"#DepartmentCode")
																.val()
															});
												} else if (Title == g_edit) {
													var selectedNode = ($("#DepTree")
															.jstree("get_selected"));
													PostRequest(
															"/mainFrame/Organize/addOrEditDepartment",
															function(data) {

																if (data["result"] == "Failed") {
																	OpenMsgDlg(data["param"]);
																	return;
																}

																var selectedNode = ($("#DepTree")
																		.jstree("get_selected"));
																var jsondata = $(
																		"#DepTree")
																		.jstree(
																				"rename_node",
																				selectedNode,
																			 
																						data["code"]
																						+ ":"
																						+ $(
																								"#DepartmentName")
																								.val()) ;

																$("#DepModify")
																		.dialog(
																				"close");
															},
															{
																"id" : $(
																		selectedNode)
																		.data(
																				"id"),
																"name" : $(
																		"#DepartmentName")
																		.val(),
																"code" : $(
																		"#DepartmentCode")
																		.val()
															});
												}

											}

						                        
						                   
						                },
						 {
						                    text: ""+getLanguage("0000_cancle")+"",
						                    "class": "btn btn-default btn-minier",
						                    click: function () {
						                        $(this).dialog("close");

						                        
						                    }
						                }



						            ]
						 ,
								close : function() {
									$(this).dialog("close");
								}
							});
			var menuitems = {};

			if (hasRight("200015")       ) {
				menuitems["create"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("auto_1552")+"",
					"icon" : "../commonResource/js/jstree/jstreeicon/page_white_add.png",
					"action" : function(obj) {
						$("#DepModify").dialog("option", "title", g_add);
						$("#DepartmentCode").val("");
						$("#DepartmentName").val("");
						$("#DepModify").dialog("open");
					}
				};
			} else {
				menuitems["create"] = null;
			}
		    if (hasRight("200016")      ) {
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
						var Code = text.substring(0, text.lastIndexOf(":"));
						var Name = text.substring(text.lastIndexOf(":") + 1);
						$("#DepartmentCode").val(Code);
						$("#DepartmentName").val(Name);
						$("#DepModify").dialog("open");
					}
				};
			} else {
				menuitems["rename"] = null;
			}
		    if (hasRight("200017")    ) {
				menuitems["remove"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("0000_title_del")+"",
					"icon" : "images/jstreeicon/cut.png",
					"action" : function(obj) {
						OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(res){
            
							var selectedNode = ($("#DepTree").jstree("get_selected"));
							PostRequest("/mainFrame/Organize/delDepartment",function(data) {
								if (data["result"] == "success") {
									var selectedNode = ($("#DepTree")
											.jstree("get_selected"));
									var jsondata = $("#DepTree").jstree(
											"delete_node", selectedNode);
								} else {
									OpenMsgDlg(data["param"]);
								}
							}, { "id" : $(selectedNode).data("id")  });
						});
					}
				};
			} else {
				menuitems["remove"] = null;
			}
		    if (hasRight("200028")      ) {
				menuitems["import"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("auto_1525")+"",
					"icon" : "images/jstreeicon/page_white_import.png",
					"action" : function(obj) {
						$('#chooseFile').val('');
						$("#uploadList").empty();
						$("#inputDepsDlg").dialog("open");
					}
				};
			} else {
				menuitems["import"] = null;
			}
		    if (hasRight("200029")       ) {
				menuitems["export"] = {
					"separator_before" : false,
					"separator_after" : true,
					"label" : ""+getLanguage("auto_1532")+"",
					"icon" : "images/jstreeicon/page_white_export.png",
					"action" : function(obj) {
						getExporDepartmentsFileData();
					}
				};
			} else {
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
								"url" : "/mainFrame/Organize/queryDepartment",
								"dataType" : "json",
								"data" : {
									"filter" : "all",
									"needcode" : true,"token":sGet("token")
									
								}
							}
						},
						"contextmenu" : {
							select_node : true,
							items : menuitems
						},
						"themes" : {
							"theme" : "apple"
						},
						"plugins" :hasRight("200016")       ?  [ "themes", "json_data", "ui","contextmenu", "dnd" ] : [ "themes", "json_data", "ui","contextmenu" ]
					}).bind("move_node.jstree", function(e, data) {
				
						data["needCancleBack"] = "1";
						
						OpenConfirmDlg(  ""+getLanguage("auto_1553")+"?", function (data) {

							if(typeof(data) == "string" && data == g_cancle)
								{
								reflashtree();
								return;
								}
					         
				            data.rslt.o.each(function (i) {

				                SendRequest("/mainFrame/Organize/movedepot", function (ret) {

				                    if (ret["result"] != "success") {
				                    	
				                    	
				                        $.jstree.rollback(data.rlbk);
				                        OpenMsgDlg(ret["param"]);
				                    }
				                    else
				                    	{
				                    	reflashtree();
				                    	}
				                },{
				                    "id": $(this).attr("id"),

				                    "ref": data.rslt.cr === -1 ? 1 : data.rslt.np.attr("id"),

				                    "position": data.rslt.cp + i

				                });
				            });

				        },data);
				        
				        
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
		});
		function reflashtree() {
		    $("#DepTree").jstree("refresh", -1);
		}
	</script>
</body>
</html>
