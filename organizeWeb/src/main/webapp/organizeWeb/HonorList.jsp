<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<link rel="stylesheet"   href="/mainFrame/commonResource/css/inputFile.css">
<style>
	body{
		overflow-x: hidden;
	}
</style>
</head>
<body>
	<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>
	<div id="inputEmployeesDlg" style="display: none">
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
													<p data-v-cbc705a8=""><spring:message code="auto_1577"/></p>
												    <a  href="/mainFrame/Organize/downloadHonorDataModule" class="mt-10 inlineBlock"  >											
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
													<p data-v-cbc705a8=""><spring:message code="auto_1578"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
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
	
		<div>
			<div class="container-fluid  form-horizontal "
				style="padding-top: 5px">
				<div class="row-fluid">
				<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_1501"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_honername"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
				
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2001_16" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name"
									class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid">
							<label class="col-md-4 control-label no-padding-right"> <spring:message
									code="2001_10" />
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_dep_name" readOnly
									placeholder="<spring:message code='0000_clickselect'/>"
									class="col-md-12 needtime filter_cell" /> <input type="hidden"
									id="filter_dep_id" class="col-md-12 needtime filter_cell" />

							</div>
						</div>
					</div>
					
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"><spring:message code="1000_HonorLevel"/>
							</label>
							<div class="col-md-8">
							<select id="editHonorDlg_level" name="editHonorDlg_level"
									class="filter_cell col-md-12" style="">
								</select>
							</div>
						</div>
					</div>
					
					<div class="col-md-3" style="margin-top: 10px">
						<div class="btn-group pull-right">
							<button class="btn btn-primary " type='button' id="query"><spring:message code="0000_query"/></button>
							<button class="btn btn-default " type='button' id="clear"><spring:message code="0000_clear"/></button>
						</div>
					</div>
				</div>
			</div>
		</div>
		<div class="btn-group" style="width: 100%">
		<button class="btn btn-primary btn-sm" type='button'
				id="importHonor"><spring:message code="auto_1525"/></button>
			<button class="btn btn-primary btn-sm" type='button'
				id="outputHonor"><spring:message code="auto_1532"/></button>
		</div>
			
	</form>
	<div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>


	<div id="editRemoteDlg" style="display: none">
		<table
			style="border-collapse: separate; border-spacing: 0px 10px; width: 100%"
			cellspacing="10">
			<tr>
				<td><spring:message code="2000_code" /></td>
				<td><input type="text" id="editRemoteDlg_code"
					class="editRemoteDlg_cell" /></td>
				<td><spring:message code="2000_name" /></td>
				<td><input type="text" id="editRemoteDlg_name"
					class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_url" /></td>
				<td colspan="3"><input style="width: 100%" type="text"
					id="editRemoteDlg_url" class="editRemoteDlg_cell" /></td>
			</tr>
			<tr>
				<td><spring:message code="2000_remark" /></td>
				<td colspan="3"><textarea style="width: 100%"
						id="editRemoteDlg_remark" class="editRemoteDlg_cell"></textarea></td>
			</tr>
		</table>
	</div>
	<script type="text/javascript">
	var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    
    function getfilterdata(){
    	return {
				"empName" : $("#filter_name").val(),
				"depIDs" : $("#filter_dep_id").val(),
				"honorLevel":$("#editHonorDlg_level").val(),
				"honername" : $("#filter_honername").val()			
			};
    }
	
	 function reload()
	 {
		 var param =getfilterdata();
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
	 }
		$(function() {
			getModelDropDownList('editHonorDlg_level', 'OrgHonorLevelID');
			
			$("#query").click(function() {
				reload();
			});
			$("#clear").click(function() {
				$(".filter_cell").val("");
			});
			
			$("#filter_dep_name").click(function() {
				OpenSelecteMulDep(function(data) {
					$("#filter_dep_name").val("");
					$("#filter_dep_id").val("");

					if(IsNull(data)){
						return;
					}
					var depstr="";
					var depIds="";
					for(var i=0;i<data.length;i++){
						depstr+=data[i]["value"]+";";
						depIds+=data[i]["id"]+";";
					}

					$("#filter_dep_name").val(depstr);
					$("#filter_dep_id").val(depIds);
				});


			});
			
			$("#outputHonor").click(function() {
				if (!hasRight("2000HonorListExport") ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				getExportEmplpyeesFileData();
			});
			
			$("#importHonor").click(function() {	
				 if (!hasRight("2000ImportHonorList")  ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputEmployeesDlg").dialog("open");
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
			
			 		
			$("#grid-table")
					.cacheGrid(
							{
								url : '/mainFrame/Organize/queryActivHonorList',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','name','userID', 'dep','depID','honorName', 'time', 'level','levelValue', 'issuer','number', 'year','fileID', 'fileName','filed' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', ''+getLanguage('2001_16')+'','userID',''+getLanguage('2001_10')+'','depID', ""+getLanguage("auto_1501")+"", ""+getLanguage("auto_1502")+"",'level',""+getLanguage("1000_HonorLevel")+"",""+getLanguage("auto_1504")+"", ""+getLanguage("auto_1505")+"", ""+getLanguage("auto_1579")+"", 'fileID', 'fileName',""+getLanguage("auto_1580")+"" ],
								colModel : [ {
									name : 'id',
									width : 60,
									hidden : true,
									sorttype : "int",
									editable : true
								}, {
									name : 'name',
									width : 100
								},{
									name : 'userID',
									width : 100,
									hidden: true
								}, {
									name : 'dep',
									width : 100
								},{
									name : 'depID',
									width : 100,
									hidden: true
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
									width : 300 ,
									sortable:false,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements(rowObject[0], rowObject[13], rowObject[12]);
									}		
								} ],
								toolbar : [ false, "top" ],
								viewrecords : true,
								rowNum : 30,
								rowList : [ 30, 50, 100 ],		
								sortname:"name",
								sortorder:'asc',
								pager : $("#grid-pager"),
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
					            }
							}, "honor_list_grid_cache");
			
			$("#inputEmployeesDlg")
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
	"class" : "btn btn-primary btn-minier btn-honor-ok",
	click : function() {
		console.log($('#chooseFile').val());
		$(".btn-honor-ok").attr("disabled",true);
		if(IsNull($('#chooseFile').val())){
			OpenMsgDlg(""+getLanguage("auto_1539")+"");
			$(".btn-honor-ok").removeAttr("disabled");
			return;
		}

		var file = document.querySelector('#chooseFile');
		var formData = new FormData();
        formData.append("fromFile",file.files[0]);
        formData.append("token", sGet("token"));
        console.log(formData);
        PostRequestPlugin({
			src: "/mainFrame/Organize/importHonorDataFile",
			processData: false,
			contentType: false,
			needshowloading: true,
			data: formData,
			callback: function(data){
				$(".btn-honor-ok").removeAttr("disabled");
				if (data["result"] == 'Failed') {
					 OpenBigMsgDlg(data["param"]); 
	 
				}else if(data["result"] == 'success'){
					reload();//刷新表格
					OpenMsgDlg(""+getLanguage("auto_1474")+"");
				}			
	
				$('#chooseFile').val('');
				$("#uploadList").empty();
			}
		})  
        // $.ajax({	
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
			
			
			$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
				edit : false,
				editicon : 'ace-icon fa fa-pencil blue',
				add : false,
				addicon : 'ace-icon fa fa-plus-circle purple',
				search : false,
				del : true,
				delfunc : function() {
					var $jqgried = $("#grid-table");
					var selectid = $jqgried.jqGrid('getGridParam',
							'selarrrow');
					if (selectid.length == 0) {
						return;
					}					
					
					 if (!hasRight("2000DeleteHonorList")  ) {
						 OpenMsgDlg("<spring:message code='0000_permission'/>");
						 return false;
					 }
					
					var param = {
						"ids" : JSON.stringify(selectid)
					};
                    OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
					PostRequest("/mainFrame/Organize/deleteHonor",
							function(data) {
								if (data["result"] == 'Failed') {
									OpenMsgDlg(data["param"]);
								}
								reload();
							}, param);
                    });
				},
				delicon : 'ace-icon fa fa-trash-o red',
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		 
			reload();
		});
		// 能够弹出保存文件对话框
		function downCefFile(target) {
			var alink = document.createElement('a');
			alink.href = "/mainFrame/Organize/downloadCefFile?fileID="
					+ $(target).attr("FileID");
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);
		}
		
		
		function createFileElements(honorID,fileName, fileID) {
			//debugger;
			var fileclick="onclick=addFile(this,'1')";
			var uploadCefFile="onchange =uploadCefFile(this)";
			if(!IsNull(fileID)){
				var down = "onclick=downCefFile(this)";
				var del = "onclick=delCefFile(this)";
			
				var op = "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;display: none;' title='"+getLanguage("auto_909")+"'  id='"+honorID+"_p_uploadfile'   honorID='"+honorID+"' "+fileclick+">"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+honorID+"_p_fileupload' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   honorID='"+honorID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+honorID+"_p_file'  class='editQuestionnaireDlg_cell'>"+
				"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
				"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   honorID='"+honorID+"' "+fileclick+"></i>"+
				"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
				"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' honorID='"+honorID+"'   fileID='"+fileID+"'  "+del+"></i></div>";
			}else{
				
				var op = "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'  id='"+honorID+"_p_uploadfile'   honorID='"+honorID+"' "+fileclick+">"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+honorID+"_p_fileupload' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   honorID='"+honorID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+honorID+"_p_file'  class='editQuestionnaireDlg_cell'></div>";		 
			}	
			return	op;
	}
		
		function addFile(target){
			if (!hasRight("2000UploadHonorCef") ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return false;
			 }
			
			var honorID=$(target).attr("honorID");
			$("#"+honorID+"_p_fileupload").trigger("click");	
		}
		
		 function delCefFile(target ) {
			 if (!hasRight("2000DeleteHonorCef")  ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return false;
			 }
				
				var honorID=$(target).attr("honorID");
				var fileID=$(target).attr("FileID");
				 PostRequest( "/mainFrame/Organize/deleteHonorCefFile", function (data) {
		      		
						if (data["result"] == 'Failed') {
							 OpenMsgDlg(data["param"]); 
							return;
						}else if(data["result"] == 'success'){
							//reloadjqgrid();								 
							     var file = document.getElementById(honorID+'_p_fileupload');
							     file.value = '';
								 $("#"+honorID+"_p_file" ).empty();
								 $("#"+honorID+"_p_uploadfile").show();
						}	
		      	},{"honorID":honorID,"fileID":fileID});
			} 
		
	function uploadCefFile(target) {
		
			
			var honorID=$(target).attr("honorID");
			var file =  $("#"+honorID+"_p_fileupload")[0];

			if (IsNull(file.files[0])) {//为空则不作处理
				return;
			}

			var formData = new FormData();
			formData.append("fromFile", file.files[0]);
			formData.append("honorID",honorID);
			formData.append("token", sGet("token"));
			ShowLoading();
			PostRequestPlugin({
					src: "/mainFrame/Organize/uploadHonorCefFile",
					processData: false,
					contentType: false,
					needshowloading: true,
					data: formData,
					callback: function(data){
						HidenLoading();
						if(data["param"] != "Failed"){
					
							$("#"+honorID+"_p_uploadfile").hide();
							 				
						file.value = '';
						var pf="";
						 
					    $("#"+honorID+"_p_file" ).empty();
					    pf="#"+honorID+"_p_file";
					 
						
						var fileID = data["fileID"];
						var fileName = data["fileName"];
						
						
						var down = "onclick=downCefFile(this)";
						var del = "onclick=delCefFile(this)";
						var fileclick="onclick=addFile(this)";

						$(	"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
								"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   honorID='"+honorID+"' "+fileclick+"></i>"+
								"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
								"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' honorID='"+honorID+"'   fileID='"+fileID+"'  "+del+"></i>")
								.appendTo($(pf)); //添加标签	
						}else{
							OpenMsgDlg(data["param"]);
						}
					}
				})  
		}
		
		
		/* function createFileElements(fileName, fileID) {
			//debugger;
			if(!IsNull(fileID)){
				var down = "onclick=downCefFile(this)";
				var op = "<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "' fileID='"+ fileID+ "'  "+ down+ ">"+ fileName + "</a>";
				return	op;
			}else{
				return "";
			}		
		} */
		
		function getExportEmplpyeesFileData() {
			
			/* var alink=document.createElement('a');
			alink.href="/mainFrame/Organize/exportHonorDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);	 */
			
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
              }//else{
            	 // 	filter["page"] =  1;
               	//	filter["rows"] =  10000;  
              //}
              turnpage('/mainFrame/Organize/exportHonorDataFile', filter);
			
			});
		}
		 // 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			resizeGirdHeight("grid-table");
		} 
		
	</script>
</body>
</html>
