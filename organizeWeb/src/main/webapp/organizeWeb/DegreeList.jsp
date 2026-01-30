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
		<script type="text/javascript" src="/mainFrame/commonResource/js/vueComponent/FilterFormGroup.js" ></script>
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
													<p data-v-cbc705a8=""><spring:message code="auto_1526"/></p>
												    <a  href="/mainFrame/Organize/downloadDegreeDataModule" class="mt-10 inlineBlock"  >											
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
													<p data-v-cbc705a8=""><spring:message code="auto_1528"/>xls<spring:message code="auto_1529"/>xlsx<spring:message code="auto_1530"/></p>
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
		
		
		<div id="filterWrap">
			<filter-form-gronp :config="configData" @search="search" @handleimport="handleimport"
			@handleexport="handleexport" :hasexport="true" :hasimport="true"></filter-form-gronp>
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
    
	 function reload(data){
		$('#grid-table').jqGrid("clearGridData");
		$("#grid-table").jqGrid('appendPostData', data?data:null);
		$("#grid-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	 }
		$(function() {
			var filterWrapVue = new Vue({
				el:"#filterWrap",
				data: function() {
					return {
						configData: [
							{
								type: "text",//名称
								label: ""+getLanguage("auto_2779")+"",
								key: "empName",
								placeholder: ""
							},{
								type: "department", // 部门
								label: ""+getLanguage("auto_1572")+"",
								key: "depName",
								id:'depID',
								unMulti:false,
								placeholder: ""+getLanguage("auto_626")+""
							},{
								type: "date", // 开始时间
								label: ""+getLanguage("auto_1403")+"",
								key: "startPage",
								placeholder: ""+getLanguage("auto_1404")+""
							},
							{
								type: "date", // 结束时间
								label: ""+getLanguage("auto_1405")+"",
								key: "endPage",
								placeholder: ""+getLanguage("auto_1406")+""
							}
						]
					}
				},
				methods: {
					search(data) {
						console.log('search',data);
						var message = "";
						if(data.startPage && data.endPage && new Date(data.startPage) > new Date(data.endPage)){
							message = ""+getLanguage("auto_1408")+"";
						}
						if(message){
							OpenMsgDlg(message);
							return;
						}
						reload(data);
					},
					handleimport(){
						importClick()
					},
					handleexport(data){
						exportClick(data)
					},
				}
			})
			
			function exportClick(data) {
				if (!hasRight("2000DegreeListExport")) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				}
				getExportEmplpyeesFileData(data);
			}
			function importClick() {
				if (
						 !hasRight("2000ImportDegreeList")
						 
						 ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return false;
				 }
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputEmployeesDlg").dialog("open");
			}
			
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
								url : '/mainFrame/Organize/queryActiveDegreeList',
								datatype : 'local',
								mtype : 'post',
								height : 250,
								width : getContentWidth() - 30,
								postData : {
									"querycolumn" : JSON.stringify([ 'id','name','userID', 'dep','depID','adminssionTime',
											'graduationTime', 'school', 'professionalType',
											'professionalTypeValue', 'major', 'education',
											'educationValue', 'isHigestEDU', 'EDUCNumber',
											'degree', 'degreeValue', 'isHighestACA',
											'ACACNumber', 'learningStyle', 'EDUFileID',
											'EDUFileName', 'EDUFiled', 'ACAFileID',
											'ACAFileName', 'ACAFiled' ]),
									"idcolumn" : "id"
								},
								colNames : [ 'ID', ''+getLanguage('2001_16')+'','userID',''+getLanguage('2001_10')+'','depID',""+getLanguage("auto_1487")+"", ""+getLanguage("auto_1489")+"", ""+getLanguage("auto_1492")+"",
										""+getLanguage("1000_professionalType")+"ID", ""+getLanguage("1000_professionalType")+"", ""+getLanguage("auto_1533")+"", ""+getLanguage("auto_1493")+"ID", ""+getLanguage("auto_1493")+"", ""+getLanguage("auto_1494")+"",
										""+getLanguage("auto_1534")+"", ""+getLanguage("auto_1498")+"ID", ""+getLanguage("auto_1498")+"", ""+getLanguage("auto_1497")+"", ""+getLanguage("auto_1535")+"", ""+getLanguage("auto_1499")+"",
										""+getLanguage("auto_1536")+"ID", "EDUFileName", ""+getLanguage("auto_1536")+"", ""+getLanguage("auto_1537")+"ID",
										"ACAFileName", ""+getLanguage("auto_1537")+"" ],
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
									name : 'adminssionTime',
									width : 100
								},{
									name : 'graduationTime',
									width : 100
								}, {
									name : 'school',
									width : 100
								}, {
									name : 'professionalType',
									hidden : true,
									width : 100
								}, {
									name : 'professionalTypeValue',
									width : 100
								}, {
									name : 'major',
									width : 100
								}, {
									name : 'education',
									hidden : true,
									width : 100
								}, {
									name : 'educationValue',
									width : 100
								}, {
									name : 'isHigestEDU',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
									}
								}, {
									name : 'EDUCNumber',
									width : 100
								}, {
									name : 'degree',
									hidden : true,
									width : 100
								}, {
									name : "degreeValue",
									width : 100
								}, {
									name : 'isHighestACA',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_677")+";1:"+getLanguage("auto_676")+""
									}
								}, {
									name : 'ACACNumber',
									width : 100
								}, {
									name : 'learningStyle',
									width : 100,
									formatter : 'select',
									editoptions : {
										value : "0:"+getLanguage("auto_1480")+";1:"+getLanguage("auto_1481")+";2:"+getLanguage("auto_1482")+";3:"+getLanguage("auto_1483")+";4:"+getLanguage("auto_1484")+";5:"+getLanguage("certificateType_10")+""
									}
								}, {
									name : "EDUFileID",
									hidden : true,
									width : 100
								}, {
									name : "EDUFileName",
									hidden : true,
									width : 100
								}, {
									name : 'EDUFiled',
									width : 200,
									sortable: false,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements(rowObject[0], rowObject[21], rowObject[20]);
									}
								}, {
									name : "ACAFileID",
									hidden : true,
									width : 100
								}, {
									name : "ACAFileName",
									hidden : true,
									width : 100
								}, {
									name : 'ACAFiled',
									width : 200,
									sortable: false,
									formatter :function(cellvalue,options, rowObject) { 
										return createFileElements2(rowObject[0], rowObject[24], rowObject[23]); 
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
							}, "degree_list_mgr_cache");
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
					 if (! hasRight("2000DeleteDegreeList")
							 
							 ) {
						 OpenMsgDlg("<spring:message code='0000_permission'/>");
						 return ;
					 }
					
					var param = {
						"ids" : JSON.stringify(selectid)
					};
                    OpenConfirmDlg(  ""+getLanguage("auto_1538")+"?", function () {
					PostRequest("/mainFrame/Organize/deleteDegree",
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
	"class" : "btn btn-primary btn-minier btn-degree-list-ok",
	click : function() {
		console.log($('#chooseFile').val());
		$(".btn-degree-list-ok").attr("disabled",true);
		
		if(IsNull($('#chooseFile').val())){
			OpenMsgDlg(""+getLanguage("auto_1539")+"");
			$(".btn-degree-list-ok").removeAttr("disabled");
			return;
		}

		var file = document.querySelector('#chooseFile');
		var formData = new FormData();
        formData.append("fromFile",file.files[0]);
        formData.append("token", sGet("token"));
        console.log(formData);
        PostRequestPlugin({
			src:"/mainFrame/Organize/importDegreeDataFile",
			processData:false,
			contentType:false,
			needshowloading: true,
			data:formData,
			callback: function(data){
				$(".btn-degree-list-ok").removeAttr("disabled");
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
		
		function addFile(target,type){
			
			var degreeID=$(target).attr("degreeID");
			if(type == '1'){
				 if (
						 !hasRight("2000UploadACACef")
						 
						 ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return ;
				 }
				
				$("#"+degreeID+"_p_fileupload").trigger("click");
			}else if(type == '2'){
				 if (
						! hasRight("2000UploadDegreeCef")
						 
					 ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return ;
				 }
				
				$("#"+degreeID+"_p_fileupload2").trigger("click");
			}			
		}
		
		function createFileElements(degreeID,fileName, fileID) {

			var fileclick="onclick=addFile(this,'1')";
			var uploadCefFile="onchange =uploadCefFile(this,'1')";
			if(!IsNull(fileID)){
				var down = "onclick=downCefFile(this)";
				var del = "onclick=delCefFile(this,'1')";
			
				var op = "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;display: none;' title='"+getLanguage("auto_909")+"'  id='"+degreeID+"_p_uploadfile'   degreeID='"+degreeID+"' "+fileclick+">"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+degreeID+"_p_fileupload' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   degreeID='"+degreeID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+degreeID+"_p_file'  class='editQuestionnaireDlg_cell'>"+
				"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
				"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   degreeID='"+degreeID+"' "+fileclick+"></i>"+
				"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
				"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' degreeID='"+degreeID+"'   fileID='"+fileID+"'  "+del+"></i></div>";
			}else{
				
				var op = "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'  id='"+degreeID+"_p_uploadfile'   degreeID='"+degreeID+"' "+fileclick+">"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+degreeID+"_p_fileupload' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   degreeID='"+degreeID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+degreeID+"_p_file'  class='editQuestionnaireDlg_cell'></div>";		 
			}	
			return	op;
	}
		function createFileElements2(degreeID,fileName, fileID) {
			//debugger;
			var fileclick="onclick=addFile(this,'2')";
			var uploadCefFile="onchange =uploadCefFile(this,'2')";
			if(!IsNull(fileID)){
				var down = "onclick=downCefFile(this)";
				var del = "onclick=delCefFile(this,'2')";	
				var op =  "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px; display: none;' title='"+getLanguage("auto_909")+"'  id='"+degreeID+"_p_uploadfile2'   degreeID='"+degreeID+"' "+fileclick+" >"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+degreeID+"_p_fileupload2' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   degreeID='"+degreeID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+degreeID+"_p_file2'  class='editQuestionnaireDlg_cell'>"+
				"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
				"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   degreeID='"+degreeID+"' "+fileclick+"></i>"+
				"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
				"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' degreeID='"+degreeID+"'   fileID='"+fileID+"'  "+del+"></i></div>";
			}else{
				
				var op =  "<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'  id='"+degreeID+"_p_uploadfile2'   degreeID='"+degreeID+"' "+fileclick+">"+getLanguage("auto_914")+"</i>"+
				"<input type='file' id='"+degreeID+"_p_fileupload2' name='p_fileupload' readonly= 'readonly' class=' required editQuestionnaireDlg_cell  editVideoDlg_needcheck' "+
				"style='display: none' "+uploadCefFile+"   degreeID='"+degreeID+"' />"+"<br/>"+
				"<div style='float: left;' class='file-item' id='"+degreeID+"_p_file2'  class='editQuestionnaireDlg_cell'></div>";		 
			}	
			return	op;
	}	
		
	 function delCefFile(target,type ) {
 
		/* if(IsNull($("#p_fileupload").attr("candelfile")) ||  $("#p_fileupload").attr("candelfile") != 'true'){
			return;
		} */
		
			if(type == "1"){
				 if (
						 !hasRight("2000DeleteACACef")
						 ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return ;
				 }
			}else if(type == "2"){
				 if (
						 !hasRight("2000DeleteDegreeCef")
						 
						 ) {
					 OpenMsgDlg("<spring:message code='0000_permission'/>");
					 return ;
				 }
			}
		
		
		var degreeID=$(target).attr("degreeID");
		var fileID=$(target).attr("FileID");
		 PostRequest( "/mainFrame/Organize/deleteDegreeCefFile", function (data) {
      		
				if (data["result"] == 'Failed') {
					 OpenMsgDlg(data["param"]); 
					return;
				}else if(data["result"] == 'success'){
					//reloadjqgrid();				
					if(type =='1'){			
					     var file = document.getElementById(degreeID+'_p_fileupload');
					     file.value = '';
						 $("#"+degreeID+"_p_file" ).empty();
						 $("#"+degreeID+"_p_uploadfile").show();
					}else if(type =='2'){			
					     var file = document.getElementById(degreeID+'_p_fileupload2');
					     file.value = '';
						 $("#"+degreeID+"_p_file2" ).empty();
						 $("#"+degreeID+"_p_uploadfile2").show();
					}
					
				
				}	
      	},{"degreeID":degreeID,"fileID":fileID});
	} 

		function uploadCefFile(target , type) {
						
			
			var degreeID=$(target).attr("degreeID");
			var file = (type == '1') ?  $("#"+degreeID+"_p_fileupload")[0]: $("#"+degreeID+"_p_fileupload2")[0];

			if (IsNull(file.files[0])) {//为空则不作处理
				return;
			}

			var fileitem;
			if (type == '1') {//学历文件
				fileitem = "EDUFile";
			} else {//学位文件
				fileitem = "ACAFile";
			}

			var formData = new FormData();
			formData.append("fromFile", file.files[0]);
			formData.append("type", fileitem);
			formData.append("degreeID",degreeID);
			formData.append("token", sGet("token"));
			 PostRequestPlugin({
					src:"/mainFrame/Organize/uploadDegreeCefFile",
					processData:false,
					contentType:false,
					needshowloading: true,
					data:formData,
					callback: function(data) {

						if(data["param"] != "Failed"){
							
							if (type == '1') {//学历文件 
							$("#"+degreeID+"_p_uploadfile").hide();
							} else {//学位文件					 
								$("#"+degreeID+"_p_uploadfile2").hide();
							}
							
											
						file.value = '';
						var pf="";
						if (type == '1') {//学历文件
						    $("#"+degreeID+"_p_file" ).empty();
						    pf="#"+degreeID+"_p_file";
						}else{
							$("#"+degreeID+"_p_file2" ).empty();
							pf="#"+degreeID+"_p_file2";
						}
						
						var fileID = data["fileID"];
						var fileName = data["fileName"];
						
						
						var down = "onclick=downCefFile(this)";
						var del = "onclick=delCefFile(this,"+type+")";
						var fileclick="onclick=addFile(this,"+type+")";

						$(	"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
								"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   degreeID='"+degreeID+"' "+fileclick+"></i>"+
								"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
								"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' degreeID='"+degreeID+"'   fileID='"+fileID+"'  "+del+"></i>")
								.appendTo($(pf)); //添加标签	
						}else{
							OpenMsgDlg(data["param"]);
						}
						
					},
				})  
				/* $.ajax({
						url : "/mainFrame/Organize/uploadDegreeCefFile",
						type : "post",
						data : formData,
						dataType : "json",

						success : function(data) {
							HidenLoading();
							if(data["param"] != "Failed"){
								
								if (type == '1') {//学历文件 
								$("#"+degreeID+"_p_uploadfile").hide();
								} else {//学位文件					 
									$("#"+degreeID+"_p_uploadfile2").hide();
								}
								
												
							file.value = '';
							var pf="";
							if (type == '1') {//学历文件
							    $("#"+degreeID+"_p_file" ).empty();
							    pf="#"+degreeID+"_p_file";
							}else{
								$("#"+degreeID+"_p_file2" ).empty();
								pf="#"+degreeID+"_p_file2";
							}
							
							var fileID = data["fileID"];
							var fileName = data["fileName"];
							
							
							var down = "onclick=downCefFile(this)";
							var del = "onclick=delCefFile(this,"+type+")";
							var fileclick="onclick=addFile(this,"+type+")";

							$(	"<a href='javascript:void(0)' style='color: #803232; cursor: auto;' title='"+ fileName+ "'>"+ fileName+ "</a><br/>"+
									"<i class='glyphicon glyphicon-open file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_909")+"'   degreeID='"+degreeID+"' "+fileclick+"></i>"+
									"<i class='glyphicon glyphicon-save file-download' style='cursor: pointer;padding:0 6px;' title='"+getLanguage("auto_1540")+"'  fileID='"+fileID+"'  " + down + "></i> "+ 
									"<i class='glyphicon glyphicon-remove file-delete' id='delUploadFile' style='cursor: pointer' title='"+getLanguage("0000_title_del")+"' degreeID='"+degreeID+"'   fileID='"+fileID+"'  "+del+"></i>")
									.appendTo($(pf)); //添加标签	
							}else{
								OpenMsgDlg(data["param"]);
							}
							
						},
						cache : false, // 不缓存
						processData : false, // jQuery不要去处理发送的数据
						contentType : false, // jQuery不要去设置Content-Type请求头
						cache : false,
						async : true,
						error : function(data) {
							HidenLoading();
							OpenMsgDlg(data["param"]);
						}
					}); */

		}
		
		
		
		
		function getExportEmplpyeesFileData(data) {
			/* var alink=document.createElement('a');
			alink.href="/mainFrame/Organize/exportDegreeDataFile";
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);	 */	
			OpenExportDlg(function(param){
			  var filter = data;
              filter["sord"] = g_sortorder;
              filter["sidx"] = g_sortname;
              if (param["type"] != "all") { 
            	  filter["rows"] =g_rows;
                 filter["start"] =  param["start"] ;
                 filter["end"] =  param["end"] ;
              }
              //else{
            	 // 	filter["page"] =  1;
               		//filter["rows"] =  10000;  
              //}
              turnpage('/mainFrame/Organize/exportDegreeDataFile', filter);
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
