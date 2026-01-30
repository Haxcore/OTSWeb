<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
	<body>
		<form>
			<div class="container-fluid  form-horizontal " style="margin-top: 5px">
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filter_name" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-9">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="queryOffline">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearOffline">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<table id="offlineTable"></table>
			<div id="offlineTablenav"></div>
          <%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		<!-- <link rel="stylesheet" href="/mainFrame/commonResource/css/inputFile.css"> -->
		</form>
		<div id="evaluateDlg" style="display:none">
			<div class="container-fluid  form-horizontal " style="margin-top: 5px">
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_42"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filterEvaluate_name" class="col-md-12 filter_cell" />
							</div>
						</div>
					</div>
					<div class="col-md-9">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="queryEvalueate">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearScore">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<div class="btn-group">
				<button  type='button' class="btn btn-primary btn-sm" id="ouputModel">
					<spring:message code="auto_1532"/>
				</button>
				<button  type='button' class="btn btn-primary btn-sm" id="importModel">
					<spring:message code="auto_1525"/>
				</button>		
			</div>
			<table id="evaluateTable"></table>
			<div id="evaluateTableNav"></div>
		</div>

		<div id="resourceDlg" style="display:none">
			<div class="container-fluid  form-horizontal " style="margin-top: 5px">
				<div class="row-fluid form-group">
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_964"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filterResource_name" class="col-md-12 filter_cell_resource" />
							</div>
						</div>
					</div>
					<div class="col-md-3">
						<div class="row-fluid ">
							<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_04"/>
							</label>
							<div class="col-md-8">
								<input type="text" id="filterResource_creator" class="col-md-12 filter_cell_resource" />
							</div>
						</div>
					</div>
					<div class="col-md-6">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-primary " id="queryCourseResource">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearCourseResource">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
			<table id="resourceTable"></table>
			<div id="resourceTableNav"></div>
		</div>


		<div id="evaluateScoreDlg" style="display:none"><!-- action="https://jsonplaceholder.typicode.com/posts/" -->
			<div id="answer">
			
			<div style="display:flex;line-height:34px;height:34px;margin-top: 5px;"  v-if="data.rank == 0">
			  <label class="col-md-4 control-label no-padding-right" style="width: 135px;"> <spring:message code='auto_1743'/>:</label>
			  	 <input id="score" v-model="data.score" placeholder="<spring:message code='auto_2220'/>" min="0" type="number"  style="fix:1"></input>
			</div>
			
			<div style="display:flex;line-height:34px;height:34px;" v-if="data.rank == 1">
			      <label class="col-md-4 control-label no-padding-right" style="width: 135px;"> <spring:message code='z_0058'/>:</label>
			      <select class="form-control filter_cell " v-model="data.rankScore" style=" width: 159px;">
						<option value="A">A</option>
						<option value="B">B</option>
						<option value="C">C</option>
						<option value="D">D</option>
					</select>
			</div>
			
			<div style="display:flex;line-height:34px;height:34px;"  v-if="data.rank == 2">
			      <label class="col-md-4 control-label no-padding-right" style="width: 135px;"> <spring:message code='z_0058'/>:</label>
			      <select class="form-control filter_cell " v-model="data.qRankScore" style=" width: 159px;">
						<option value="0"><spring:message code='auto_1773'/></option>
						<option value="1"><spring:message code='auto_1774'/></option>
					</select>
			</div>
			<div style="display:flex;line-height:34px;height:34px;margin-top: 5px;" >
			  <label class="col-md-4 control-label no-padding-right" style="width: 135px;"> <spring:message code='z_0067'/>:</label>
			  	 <input id="useTime" v-model="data.learningTime"  min="0" max="99999" type="number"  style="fix:1"></input>
			</div>
				<el-upload
					  style="padding-top: 2em;"
					  class="upload-demo"
					  action="/mainFrame/trainWeb/Course/uploadOfflineAttach"
					  ref="upload"
					  multiple
					  accept="image/jpeg,image/png"
  					  :data="data"
  					  list-type="picture"
  					  :on-error="handleError"
  					  :on-change="handleChange"
  					  :on-success="handle_success"
					  :on-preview="handlePreview"
					  :on-remove="handleRemove"
					  :file-list="fileList"
					  :auto-upload="false">
					  <el-button slot="trigger" size="small" type="primary"><spring:message code="auto_2221"/></el-button>
					  <el-button style="margin-left: 10px;display:none" size="small" type="success" @click="submitUpload"><spring:message code="auto_2222"/></el-button>
					  <div slot="tip" class="el-upload__tip"><spring:message code="auto_2223"/> jpg<spring:message code="auto_714"/> png<spring:message code="z_0027"/></div>
				</el-upload>
			</div>
		</div>
		<div id="inputOfflineDlg" style="display: none">
			<table class=""
				style="border-collapse: separate; border-spacing: 0px 0px; width: 100%;height: 100%; overflow: hidden;"
				cellspacing="10">
				<tr>					
					<td>
						<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
							class="el-dialog el-dialog-pt-0"
							style="width: 100%;height:100%;">
							<div class="el-dialog__body" style="width: 100%;height:100%;">
								<section  style="width: 100%;height:100%;">
									<div class="h-100 mt-10 el-col el-col-23 el-col-offset-1" style="width: 100%;height:100%;">
										<div class="el-steps el-step-groups el-steps--vertical" style=" display: flex;flex-direction: column;">
											<div  class="el-step-group" style="display: flex;    flex: 1;">
												<div  class="el-step is-vertical"
													style="flex-basis: 1%;">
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
												<div class="el-step-content ml-10">
													<p ><spring:message code="auto_1570"/></p>
												    <a  id="downModule"  class="mt-10 inlineBlock"  >											
														<button  type="button"  id="down"
															class="el-button el-button--primary el-button--mini">
															<!---->
															<!---->
															<span> <spring:message code="auto_1527"/> </span>
														</button>
													 </a> 
													
												</div>
											</div>
											<div class="el-step-group" style="display: flex; flex: 1;">
												<div  class="el-step is-vertical is-flex"
													style="flex-basis: 1%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="background-color: #409eff;">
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
												<div  class="el-step-content ml-10">
													<p><spring:message code='x_0426'/></p>
													<div  class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text">
															<form method="post" enctype="multipart/form-data" id="img_eform">
																<button data-v-cbc705a8="" type="button" id="img_choose" onclick="img_choose_materails()"
																	class="el-button el-button--primary el-button--mini">
																	<!---->
																	<!---->
																	<span><spring:message code='x_0427'/></span>
																</button>
																<!-- <input type="file" name="img_chooseFile" id="img_chooseFile"  accept="image/jpeg,image/png" class="el-upload__input" multiple style="display: none"> -->
															</form>
														</div>
														<!-- <ul class="el-upload-list el-upload-list--text" id="img_uploadList" style="max-height: 300px;	overflow-y: scroll;">															 
														</ul> -->
													</div>
												</div>
											</div>
											<div class="el-step-group" style="display: flex; flex:1;">
												<div  class="el-step is-vertical is-flex"
													style="flex-basis: 1%;">
													<div class="el-step__head is-finish">
														<div class="el-step__line" style="background-color: #409eff;">
															<i class="el-step__line-inner"> </i>
														</div>
														<div class="el-step__icon is-text">
															<!---->
															<div class="el-step__icon-inner">3</div>
														</div>
													</div>
													<div class="el-step__main">
														<div class="el-step__title is-finish"></div>
														<div class="el-step__description is-finish"></div>
													</div>
												</div>
												<div  class="el-step-content ml-10">
													<p ><spring:message code="auto_2224"/>xlsx<spring:message code="auto_1530"/></p>
													<div  class="mt-10">
														<div tabindex="0" class="el-upload el-upload--text" style="display: inline-flex;">
															<form method="post" enctype="multipart/form-data" id="eform" >
																<button data-v-cbc705a8="" type="button" id="choose"
																	class="el-button el-button--primary el-button--mini">
																	<!---->
																	<!---->
																	<span><spring:message code="auto_1531"/></span>
																</button>
																<input type="file" name="fileData" id="chooseFile"  accept=".xlsx" class="el-upload__input" style="display: none">
															</form>

															<ul class="el-upload-list el-upload-list--text" id="uploadList" style="padding-left: 50px;">															 
															</ul>
														
														</div>
														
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

		<div id="offlineResourceSetDlg" style="display: none">
		<div id="resourcemms">
			<table style="width: 100%">
		
				<tr>
		
					<td><span>
							<spring:message code="auto_964" />:
						</span></td>
					<td><span class="required_prompt" style="color: red">*</span></td>
					<td><input type="text" id="offlineResourceDlg_title" name="offlineResourceDlg_title"
							class="TextBoxStyle  resourceSetDlg_cell" v-model="data.title" /></td>
		
					<td><span>
							<spring:message code="0000_root" />:
						</span></td>
					<td><span class="required_prompt" style="color: red">*</span></td>
					<td>
		
						<select id="offlineResourceDlg_type" style="width:159px" v-model="data.resourceType" @change="resourceTypeChange">
		
							<option value="1">scorm<spring:message code="z_0002" />
							</option>
							<option value="2">word </option>
							<option value="3">excel </option>
							<option value="7">ppt </option>
							<option value="4">pdf </option>
							<option value="5"><spring:message code="videotask" />
							</option>
							<option value="6"><spring:message code="auto_830" />
							</option>
						</select>
		
					</td>
		
		
				</tr>
				<tr>
		
					<td><span>
							<spring:message code="auto_2553" />:
						</span></td>
					<td><span class="required_prompt" style="color: red">*</span></td>
					<td>
		
						<select id="offlineResourceDlg_fromtype" style="width:159px" v-model="data.fromSourceType" @change="fromTypeChange">
		
							<option value="1">
								<spring:message code="auto_912" />
							</option>
							<option value="2">
								<spring:message code="auto_2554" />
							</option>
						</select>
		
					</td>
		
		
					<td colspan="4">
		
						<div class="forin" style=" display: flex;">
		
		
							<a v-if="data.fromSourceType=='1'"  v-on:click="selecct_fromLocal" class="file">
								<span class="showVideoName">{{ data.uploadFileName ? data.uploadFileName: '<spring:message code="auto_626" />'}}
								</span>
								<input ref="localUpload" type="file" v-bind:accept='fileAccept' style="display: none;"
									class="form-group needcheck required" v-on:change="fileChange" />
							</a>
							<a v-if="data.fromSourceType=='2'" v-on:click="selecct_fromOther" class="file"> <span
									class="showVideoName">{{ data.otherName ? data.otherName:'<spring:message code="auto_626" />'}}
								</span>
							</a>
		
		
						</div>
		
		
					</td>
				</tr>
		
				<tr>
					<td><span>
							<spring:message code="4000_44" />:
						</span></td>
		
					<td></td>
					<td colspan="4">
						<textarea rows="3" id="offlineResourceDlg_remark" class="resourceSetDlg_cell" maxlength="300"
							v-model="data.profile" style="width: 100%">
							</textarea>
					</td>
				</tr>
				<tr>
		
				</tr>
		
			</table>
		</div>
		</div>
		<div id="OfflineScromFiledlg" style="display: none">
			<table id="offlineResourceFileTable">
			</table>
			<div id="offlineResourceFileTablenav"></div>
		</div>

		<!-- 线下任务学员附件预览与下载对话框 -->
		<div id="OfflinePreDownDlg" style="display: none">
			<div id="OfflinePreDownDlgDetail">
				<div style="display:flex;line-height:34px;height:34px;margin-top: 5px;">
					<table style="width: 100%">
						<tr>
							<td><spring:message code='x_0428'/></td>
							<td><spring:message code='4000_07'/></td>						
						</tr>
						<tr v-for="(item ,i) in data.data" :key="i">
							<td>{{item.name}}</td>
							<td>
								<span v-if="data.showPreview">
									
									<el-button  slot="trigger" size="small" type="primary" plain
									   v-on:click="previewAttach(item.sourceUrl)" ><spring:message code='auto_803'/></el-button>
								</span>
								<span v-if="data.showDownload">
									<el-button slot="trigger" size="small" type="primary" plain	
									  v-on:click="downloadAttach(item.sourceUrl)"><spring:message code='auto_1540'/></el-button>
								</span>

							</td>	
						</tr>


					</table>
				</div>
			</div>
		</div>

		<!--管理导入线下任务的导入附件  -->
		<div id="inputOfflineMaterialsDlg" style="display: none">
			<div id="offlineMaterials">
					<el-upload  class="upload-demo" action=""
						ref="offlineUpload" accept="image/jpeg,image/png" :data="data" list-type="picture" :on-change="handleChange"
						 :on-remove="handleRemove" :file-list="fileList"
						:auto-upload="false" multiple>
						<el-button slot="trigger" size="small" type="primary">
							<spring:message code="auto_2221" />
						</el-button>
						<div slot="tip" class="el-upload__tip" style="display: flex;flex-direction: column;">
							<span><spring:message code='x_0429'/></span>
							<span><spring:message code="auto_2223" /> jpg<spring:message code="auto_714" /> png<spring:message code="z_0027" /></span>
														
						</div>
					</el-upload>
				</div>
		</div>

		<style type="text/css">
			input[type="file"] {
			   position: absolute;font-size: 100px;left:0;right: 0;top: 0;opacity: 0;width:48px;heigth:29px;display:none
			}
			.ui-jqgrid .ui-jqgrid-bdiv{
				overflow-x: hidden;
			}
			#pg_vitualTablenav #vitualTablenav_left{
				width: auto !important;
			}
			.file input {
				position: absolute;
				font-size: 100px;
				right: 0;
				top: 0;
				opacity: 0;
			}
		</style>
		<script type="text/javascript">
		var parentId = GetRequest()["id"];
		var taskId;
		var memberId;
		
		var g_sortname = "";
	    var g_sortorder = "";
	    var g_rows = 10;
		console.error("width:", $("html").width())
		
		var btn_lock=false;//按钮的锁，防止重复点击
 
		$(function(){
			$("#offlineTable").jqGrid(
				{
					url : '/mainFrame/trainWeb/Course/queryOffline',
					datatype : 'local',
					mtype : 'post',
					width : $("html").width() - 10,
					postData : {
						"querycolumn" : JSON.stringify([ 'id', 
								"title","rateTypeText","rateType","studyTime","allScore","passRate","profile","operation"]),
						"idcolumn" : "id"
					},
					colNames : ['id',
							''+getLanguage('auto_964')+'',
							''+getLanguage('z_0059')+'', 
							''+getLanguage('z_0059')+'', 
							''+getLanguage('z_0062')+'', 
							''+getLanguage('auto_1170')+'',
							''+getLanguage('auto_2046')+'%',
							''+getLanguage('auto_2052')+'',
							''+getLanguage('4000_07')+' ', 
							],
					colModel : [
							{
								name : 'id',
								editable : true,
								hidden:true
							},
							{
								name : 'title',
								classes: "tomit"
							},
							{
								name:'rateTypeText'
							},
							{
								name : 'rateType',
								hidden:true
 							},
							{
								name : 'studyTime',
 							},
							{
								name : 'allScore',
								width: 100,
							},
							{
								name : 'passRate',
								width: 100
							},
							{
								name : 'profile',
								classes: "tomit"
							},
							{
								name : 'operation',
								width : 400,
								title:false,
								formatter : function(cellvalue,
										options, rowObject) {
							 
									if(GetRequest()["type"] == "template")
										{
										return "";
										}
									var evaluate = "onclick=evaluateOpen(this)";
									var resourcesOpen = "onclick=resourcesOpen(this)";
									return  '<div class="btn-group" >' +
									"<button  type='button' class='btn btn-primary btn-sm'  " + resourcesOpen + " rowid= '" + options.rowId + "' >" + getLanguage('x_0430') + "</button>"+
									"<button  type='button' class='btn btn-primary btn-sm'  " + evaluate + " rateType= '" + rowObject[3] + "' rowid= '" + options.rowId + "' >"+getLanguage("auto_2225")+"</button>"+
									"</div></div>";
								}
							} ],
					viewrecords : true, 
					rowNum : 30,
					//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
					sortable: true,
					sortname: 'createtime', //设置默认的排序列
					sortorder: 'asc',
					rowList : [ 30, 60,100 ],
					pager : $("#offlineTablenav"),
					multiselect : true,
					loadComplete : function() {
						var table = this;
						setTimeout(function() {
							resizeTabelPageStyle("offlineTablenav");
							updatePagerIcons(table);
						}, 0);
					}
				});
		$("#offlineTable").jqGrid('navGrid',"#offlineTablenav",
				{ //navbar options
					edit : false,
					add : false,
					search : false,
					del : false,
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
		$("#ouputModel").click(function(){
			getExportEmplpyeesFileData();
			//window.location.href="/mainFrame/trainWeb/Course/exportOfflineModel?taskId="+taskId+"&courseId="+parentId;
			
		})
		$("#queryOffline").click(function(){
			reloadofflinejqgrid();
		})
		$("#clearOffline").click(function(){
			$(".filter_cell").val("");
		})
		

		dlgOffineMaterials=new Vue({
			el:"#offlineMaterials",
			data:function(e){
				return{
						data:{
							parentId:parentId,
							taskId:taskId,
						},
						fileList:[],
				}
			},
			methods: {
					
					handleChange:function(file, fileList) {
						debugger;
					
						if(file.raw.type!='image/jpeg'&& file.raw.type!='image/png'){
							OpenMsgDlg(getLanguage("auto_2226"));

							//上传文件错误需要删除上传的这个文件
							var _tmp = fileList;
							for (var i = 0, len = _tmp.length; i < len; i++) {
							if (_tmp[i].name == file.name) {
								_tmp.splice(i, 1);
								break;
							}
							}
							this.fileList = _tmp;
						}else{
						//还需要检测文件是否重名，重名的文件会覆盖重名的文件
						var temp=fileList;

						var isTrue=this.fileList.some((f)=>f.name== file.name);

						if(isTrue){
							fileList.pop();
							return;
						}							 
							this.fileList.push(file);
							
					}						
					},
					
					handleRemove:function(file, fileList) {
						this.fileList=fileList;
					},
				},
		});
				

		dlgPreviewDown=new Vue({
					el:"#OfflinePreDownDlgDetail",
					data:function(e){
						return{
							 data:{
								 data:[],
								 showPreview:true,
								 showDownload:true,
							 },
  						}
					},
					methods: {
					    previewAttach:function(target) { 
							var url = escape(target);    
			                window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
						
						},
						downloadAttach:function(target) {	
							var url = target;    
							var alink = document.createElement('a');
							alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="+ url;
							document.body.appendChild(alink);
							alink.click();
							document.body.removeChild(alink); 

					    },
						 
					 
					 }					 
				});
				

		reloadofflinejqgrid();
		});
		function reloadofflinejqgrid() {
			$("#offlineTable").jqGrid('appendPostData', {
				"id" : parentId,
				"name":$("#filter_name").val()
			});
			$("#offlineTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid')
		}
		var evaluateInit,resourceInit;
		var dlgScore,dlgResource,dlgOffineMaterials,dlgPreviewDown;
		var rateType;//当前打开线下任务的类型
	
		//打开线下任务评分
		function evaluateOpen(target) {
			
			taskId=$(target).attr("rowid");
			rateType=$(target).attr("rateType");
			clearResourcefilterdata();
			if(IsNull(evaluateInit)){
				
				dlgScore=new Vue({
					el:"#answer",
					data:function(e){
						return{
							 data:{
								 score:"",
								 rankScore:"",
								 qRankScore:"",
								 rank:0,
								 parentId:parentId,
								 taskId:taskId,
								 memberId:memberId,
								 allScore:0,
								 learningTime:"",
							 },
							 fileList:[],
							 removeFileList:[],//后端待删除文件
						}
					},
					methods: {
					    submitUpload:function() {
					    	//文件以及表单数据上传
							this.data.taskId=taskId;
							if(this.data.learningTime>99999){
								OpenMsgDlg(getLanguage("h_timeFiveNine"));
								return;
							}
							// var need=false;

							// for(var i=0;i<this.fileList.length;i++){ 

							// 	if(this.fileList[i].status !="success"){
							// 		need=true;
							// 		break;
							// 	}

							// }


					    	// if(this.fileList.length>0 && need){//需要上传图片
					    		
					    	//  	this.$refs.upload.submit();
							//  }else
							 {
							
 						        var formData = new FormData();
						        var file=null;
						        // if(this.fileList.length>0){
						        	
								// 	if(this.fileList[0].status!="success"){
								// 		file=this.fileList[0];
						        // 	}else{
						        // 		hasAttach=true;
						        // 		formData.append("hasAttach",hasAttach)
						        // 	}
						        	
						        // }
								formData.append("token", sGet("token"));
										
								//把多个文件放在同一个请求里，这样只会请求一次接口
								this.fileList.forEach(el=>{
									if(el.status!="success"){//待上传的文件
										formData.append("file",el.raw);
						        	}	
								});

								formData.append("removeFileList",JSON.stringify(this.removeFileList));

						       // formData.append("file",file);
						        formData.append("taskId",taskId);
						        formData.append("memberId",memberId);
						        formData.append("parentId",parentId);
						        formData.append("score",this.data.score);
						        formData.append("rankScore",this.data.rankScore);
						        formData.append("qRankScore",this.data.qRankScore);
						        formData.append("learningTime",this.data.learningTime);
						        
						    	var postParm={
										src:"/mainFrame/trainWeb/Course/uploadOfflineAttach",
										data:formData,
										callback:function(data){
							        	if(data["result"] == "Failed")
							        		{
							        		OpenMsgDlg(data["param"]);
							        		return;
							        		}
							        	 evaluateReload();
								         $("#evaluateScoreDlg").dialog("close");
							            console.log(data);
							        },
										processData : false, // 使数据不做处理
									    contentType : false, // 不要设置Content-Type请求头
										async: false,
										
								};
								PostRequestPlugin(postParm);	
					
					    	}
					        

					      },
						 
						handle_success:function(response, file, fileList) {
					          debugger;

							  if(response["result"] == "Failed")
							  {
							    OpenMsgDlg(response["param"]);
								return;
							  }
					          evaluateReload();
					          $("#evaluateScoreDlg").dialog("close");
					    },
			            handleChange:function(file, fileList) {



							if(file.raw.type!='image/jpeg'&& file.raw.type!='image/png'){
							OpenMsgDlg(getLanguage("auto_2226"));

							//上传文件错误需要删除上传的这个文件
							var _tmp = fileList;
							for (var i = 0, len = _tmp.length; i < len; i++) {
							if (_tmp[i].name == file.name) {
								_tmp.splice(i, 1);
								break;
							}
							}
							this.fileList = _tmp;
							}else{
								this.fileList.push(file);
							}
 
			             },
			            handleError:function(err, file, fileList){
			            	// debugger;
				        	//    if (fileList.length > 0) {
				        	//         this.fileList = [fileList[fileList.length - 1]]
				        	//    }
			             },
					    handleRemove:function(file, fileList) {
								debugger;
								if(file.status =="success"){//待删除的文件									
									 this.removeFileList.push({name:file.name,url:file.url});
								}	


								// var _tmp = this.fileList;
							    //   for (var i = 0, len = _tmp.length; i < len; i++) {
							    //     if (_tmp[i].name = file.name) {
							    //       _tmp.splice(i, 1);
							    //       break;
							    //     }
							    //   }
								//  this.fileList = _tmp;
								this.fileList=fileList;
					     },
					    handlePreview:function(file) {
					       console.log(file);
					    }
					 },
					 computed: {
						        calcscore:function(){
						          return this.data.score;
						        },
						      },
						 	watch:{
							 		 calcscore:function(val) {
							 	         if(parseFloat(val)>parseFloat(this.data.allScore)){
							 	        	
							 	        	 this.data.score=this.data.allScore;
							 	         	}
							 	         if(parseFloat(val)<=0){
							 	        	 this.data.score=0;
							 	         }
							 							 	         
						 	        }
					 	       
					 	       },
				});
	
				//导入时的文件管理vue
				
				//初始化人员列表
				evaluateInit=$("#evaluateTable").jqGrid(
						{
							url : '/mainFrame/trainWeb/Course/queryOfflineMember',
							datatype : 'local',
							mtype : 'post',
							height: getClientHeight()/2,
							width : getClientWidth()/1.2 -50,
							//shrinkToFit:true,
							postData : {
								"querycolumn" : JSON.stringify([ 'id','attach','url','empType',
										"name",'score','learningTime',"state","operation"]),
								"idcolumn" : "id"
							},
							colNames : ['id',getLanguage('auto_2227'),
							        'url',getLanguage('0000_root'),
									getLanguage('4000_42'),
									getLanguage('z_0058')+'/'+getLanguage('auto_1743'), 
									getLanguage('auto_2739'),
									getLanguage('4000_28'),
									getLanguage('4000_07'), 
									],
							colModel : [
									{
										name : 'id',
										editable : true,
										hidden:true
									}, {
										name : 'attach',
										width : 200,
										formatter:imageFormat,
										sortable: false
									},{
										name : 'url',
										hidden:true
									},{
										name : 'empType',
										width : 100,
									},
									{
										name : 'name',
										width : 200,
									},
									{
										name : 'score',
										width : 150,
									},
									{
										name : 'learningTime',
										width : 200,
										formatter : function(cellvalue,options, rowObject) {
											return  formatSeconds(cellvalue*60);
										},
									},
									{
										name : 'state',
										formatter : function(cellvalue,
												options, rowObject) {

											if(cellvalue==0){
												return ""+getLanguage("auto_1202")+"";
											}else if(cellvalue==1){
												return ""+getLanguage("auto_1746")+"";
											}else if(cellvalue==-1){
												return ""+getLanguage("auto_1747")+"";
											}
										}
									},
									{
										name : 'operation',
										sortable: false,
										width : 400,
										title:false,
										formatter : function(cellvalue,
												options, rowObject) {
									 		
											var evaluateCommitOpen = "onclick=evaluateCommitOpen(this)";
											var evaluateView = "onclick=evaluateView(this)";
											var evaluateDown = "onclick=evaluateDown(this)";
											return  '<div class="btn-group" >' +
											"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluateCommitOpen + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2139")+"</button>"
											+"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluateView + " rowid= '" + rowObject[2] + "' >"+getLanguage("auto_803")+"</button>"
											+"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluateDown + " rowid= '" + rowObject[2] + "' >"+getLanguage("auto_1540")+"</button>"
											+"</div>"
											;
										}
									} ],
							viewrecords : true, shrinkToFit: false,
							rowNum : 30,
							//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
							sortable: true,
							sortname: 'name', //设置默认的排序列
							sortorder: 'asc',
							rowList : [ 30, 60,100 ],
							pager : $("#evaluateTableNav"),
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
					                        text: ()=>{
 												return $("<img width=200 height=200 src=" + $(value).attr("src") + "   ></img>")
											}
					                    }, style: {
					                        classes: 'qtip-light'
					                    }
					                });

					            });
					        }
						});		
				$("#evaluateTable").jqGrid('navGrid',"#evaluateTableNav",
						{ //navbar options
							edit : false,
							add : false,
							search : false,
							del : false,
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green'
						});
				//初始化评分窗口
				$("#evaluateScoreDlg").dialog({
			                autoOpen: false,
			            	width:getClientWidth()/3,
			            	height:getClientHeight()/2+150,
			                title: ""+getLanguage("auto_2139")+"",
			                modal: false,
			                appendTo: "form",
			                draggable: true,
			                resizeable: true,
			                buttons:
			                	[
			                        {
			                        	text:"<spring:message code='0000_ok'/>",
			                            "class": "btn btn-primary btn-minier",
			                            click: function () {
			                            	if(dlgScore.data.rank == 0){
			                            	
			                            	if( !dlgScore.data.score && dlgScore.data.score !== 0){
			                            		OpenMsgDlg(""+getLanguage("auto_2228")+"");
			                            		return;
			                            	}
			                            	if(parseInt(dlgScore.data.allScore) <parseInt(dlgScore.data.score)){
			                            		OpenMsgDlg(""+getLanguage("auto_2229")+"");
			                            		return;
			                            	}
			                            	}
			                            	if(dlgScore.data.rank == 1){
				                             
				                            	if( IsNull(dlgScore.data.rankScore)){
				                            		OpenMsgDlg(""+getLanguage("z_0066")+"");
				                            		return;
				                            	}
				                             
				                            }
			                            	
			                            	if(dlgScore.data.rank == 2){
					                             
				                            	if( IsNull(dlgScore.data.qRankScore)){
				                            		OpenMsgDlg(""+getLanguage("z_0066")+"");
				                            		return;
				                            	}
				                             
				                            }
			                            	
			                            	dlgScore.submitUpload();
			                            }
			                        },/*button确定  */
			         				{
			                        	  text:"<spring:message code='0000_cancle'/>",
			                            "class": "btn btn-default btn-minier",
			                            click: function () {
			                                $(this).dialog("close");
			                            }
			                        }
			                    ],/* 按钮 */
			                close: function () {

			                }
			            });
				   //初始化人员列表窗口
				   $("#evaluateDlg").dialog({
		                autoOpen: false,
		            	width:getClientWidth()/1.2,
		                title: ""+getLanguage("auto_2230")+"",
		                modal: true,
		                appendTo: "form",
		                draggable: true,
		                resizeable: true,
		                //show: 'fade',
		                ////hide: 'fade',
		                buttons:
		                	[
		                        {
		                        	text:"<spring:message code='0000_ok'/>",
		                            "class": "btn btn-primary btn-minier",
		                            click: function () {
		                            	 $(this).dialog("close");
		                            	//evaluateCommitOpen();
		                            }
		                        },/*button确定  */
		         				{
		                        	  text:"<spring:message code='0000_cancle'/>",
		                            "class": "btn btn-default btn-minier",
		                            click: function () {
		                                $(this).dialog("close");
		                            }
		                        }
		                    ],/* 按钮 */
		                close: function () {

		                }
					});
					
				$("#inputOfflineDlg").dialog({
							
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					width: 800,
					height:getClientHeight()/1.5,
					modal : true,
					appendTo : "form",
					resizable : true,
					//show: 'fade',
					////hide: 'fade',
					title : ""+getLanguage("auto_1525")+"",
					buttons : [{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier btn-offline-ok",
							click : function() {
								console.log($('#chooseFile').val());
								$(".btn-offline-ok").attr("disabled",true);
								if(IsNull($('#chooseFile').val())){
									OpenMsgDlg(""+getLanguage("auto_1539")+"");
									$(".btn-offline-ok").removeAttr("disabled");
									return;
								}							
								
								var file = document.querySelector('#chooseFile');


								//判断文件类型
								
 								var arrt=file.files[0].name.split('.');
								var uploadFileType=arrt[arrt.length -1];
								 
								if( IsNull(uploadFileType) || "xlsx" != uploadFileType){
									OpenMsgDlg(getLanguage("z_0454"));
									$(".btn-offline-ok").removeAttr("disabled");
									return;
								}
								 

								uploadFile(file,function(data){
									$(".btn-offline-ok").removeAttr("disabled");
									if (data["result"] == 'Failed') {
											OpenBigMsgDlg(data["param"]); 
											//清空内存中的文件，防止安全异常导致退出 清空上传文件
											$("#uploadList").empty();
											$('#chooseFile').val('');
									}else if(data["result"] == 'success'){
										evaluateReload();
										$("#inputOfflineDlg").dialog("close");
										OpenMsgDlg(""+getLanguage("auto_1474")+"");
									}		
								},function(){
									$(".btn-offline-ok").removeAttr("disabled");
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
								dlgOffineMaterials.fileList=[];
							},
							open:function(){//解决对话框打开时第一个元素获取焦点的问题
								$(this).parent().focus();
							}
						});

				//初始化评分窗口
				$("#inputOfflineMaterialsDlg").dialog({
						autoOpen: false,
						width:getClientWidth()/2,
						height:getClientHeight()/1.2,
						title: getLanguage('x_0431'),
						modal: false,
						appendTo: "form",
						draggable: true,
						resizeable: true,
						buttons:
							[
								{
									text:"<spring:message code='0000_ok'/>",
									"class": "btn btn-primary btn-minier",
									click: function () {
										//dlgOffineMaterials.submitUpload();
										$("#inputOfflineMaterialsDlg").dialog("close");
									}
								},/*button确定  */
								//{
								// text:"<spring:message code='0000_cancle'/>",
								// 	"class": "btn btn-default btn-minier",
								// 	click: function () {
								// 		$(this).dialog("close");
								// 	}
								// }
							],/* 按钮 */
						close: function () {

						}
				});

				//初始化线下任务预览附件窗口
				$("#OfflinePreDownDlg").dialog({
						autoOpen: false,
						width:800,
						height:getClientHeight()/1.2,
						title: getLanguage('x_0432'),
						modal: false,
						appendTo: "form",
						draggable: true,
						resizeable: true,
						buttons:
							[
								{
									text:"<spring:message code='0000_ok'/>",
									"class": "btn btn-primary btn-minier",
									click: function () {
 										$("#OfflinePreDownDlg").dialog("close");
									}
								}
							],/* 按钮 */
						close: function () {

						}
				});

					$("#choose").click(function() {
						
						if(!btn_lock){
							btn_lock=true;
							$("#chooseFile").trigger("click");
							setTimeout(function(){
								btn_lock=false;
							},500);
						}
						 
							
						 
					});
					$("#img_choose").click(function() {
						$("#img_chooseFile").trigger("click");			
					});
					$("#queryEvalueate").click(function() {
						evaluateReload();
					});
					$("#clearScore").click(function(){
						$(".filter_cell").val("");
					})
					$("#downModule").click(function(){
						window.open("/mainFrame/trainWeb/Course/downloadModule?taskId="+taskId+"&courseId="+parentId);
					})
					 $("#chooseFile").on('change',function() {
						
						var file=$("#chooseFile").val();
						
						if(file == ""){
							return;
						}
						var fileName=getFileName(file);
							function getFileName(o){
								var pos=o.lastIndexOf("\\");
								return o.substring(pos+1);
							}			
							$("#uploadList").empty();
							$(	"<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName' style='margin-top:0px'>"+												 
									"<a class='el-upload-list__item-name'>"+
							      "<i class='el-icon-document'></i>"+
							      "<span >"+fileName+"</span> </a>"+													
							     "</li> ").appendTo($("#uploadList"));	
					 });
					 $("#img_chooseFile").on('change',function() {
						debugger
						var files=this.files;
						var length=files.length;
						$.each(files,function(key,value){
					 

							var fr=new FileReader();
							fr.onload=function(){
							 
								debugger

								$("<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName_'+"+key+">" +
									"<a class='el-upload-list__item-name'>" +
									"<img src="+this.result+" style='width:80px;height:80px;'></img>" +
									"<span >" + files[key].name + "</span> </a>" +
									"</li> ").appendTo($("#img_uploadList"))


							}
							fr.readAsDataURL(value);

						})
						


						// var file=$("#img_chooseFile").val();
						// var fileName = getFileName(file);
						//  function getFileName(o) {
						// 	 var pos = o.lastIndexOf("\\");
						// 	 return o.substring(pos + 1);
						//  }
						//  $("#img_uploadList").empty();
						//  $("<li tabindex='0' class='el-upload-list__item is-ready' id='showFileName'>" +
						// 	 "<a class='el-upload-list__item-name'>" +
						// 	 "<i class='el-icon-document'></i>" +
						// 	 "<span >" + fileName + "</span> </a>" +
						// 	 "</li> ").appendTo($("#img_uploadList"));	
					 });
					$("#importModel").click(function() {		
						$('#chooseFile').val('');
						$("#uploadList").empty();

						$('#img_chooseFile').val('');
						$("#img_uploadList").empty();
						$("#inputOfflineDlg").dialog("open");
					});
				   
			}else{
				dlgScore.data.taskId=taskId;
			}
			
		   	$("#evaluateTable").jqGrid('clearGridData');
			$("#evaluateTable").jqGrid('appendPostData', {
				"id" : parentId,
				"taskId":taskId
			});
			$("#evaluateTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');

			dlgOffineMaterials.fileList=[];
			$("#evaluateDlg").dialog("open");
			
		}
		
		//打开培训资源对话框
		function resourcesOpen(target) {
			 taskId=$(target).attr("rowid");
			if(dlgResource){
				dlgResource.clearfilter();
			}
			
 			if(IsNull(resourceInit)){	
			
				dlgResource=new Vue({
					el:"#resourcemms",
					data:function(e){
						return{
							 data:{
								title: "",
								resourceType: "1",
								fromSourceType: "1",
								uploadFileName: "",
								otherId: "",
								otherName: "",
								profile: "",
 							 },
							 fileList:[],
							 fileAccept:"",
						}
					},
					methods: {
						clearfilter:function(){
							clearResourcefilterdata();
						},
						resourceTypeChange:function(){

							this.fileAccept="";//修改fileAccept,触发变动fileAccept
							this.data.file = null;
							this.data.uploadFileName = "";
							this.data.otherId = "";
							this.data.otherName = "";


						},
						
						fromTypeChange:function(){
							this.data.file = null;
							this.data.uploadFileName = "";
							this.data.otherId = "";
							this.data.otherName = "";
						},
						fileChange: function(e) {
							this.data.file = e.target.files[0];
							this.data.uploadFileName = this.data.file ?  this.data.file.name : "";
						},
						selecct_fromLocal:function(){

							this.$refs.localUpload.dispatchEvent(new MouseEvent('click'));
						},
						selecct_fromOther:function(e){
						var _this=this;

						var openType="";//打开知识库的类型
						var rtype=_this.data.resourceType;


						switch(rtype){
							case "1": {
								openType="forscorm";
								break;
							}
							case "2": {
								openType="forword";
								break;
							}
							case "3": {
								openType="forexcel";
								break;
							}
							case "4": {
								openType="forpdf";
								break;
							}
							case "5": {
								openType="forvideo";
								break;
							}
							case "6": {
								openType="forimage";
								break;
							}
							case "7": {
								openType="forppt";
								break;
							}
						}

						var paramData = {
							"url" : "/mainFrame/trainWeb/selectKnowledgeFile",
							"type":openType,
							"multiselect":false
						};
						top.openKnowledgeSelect(function(param) {
							_this.data.otherName=param[0]["filename"];
							_this.data.otherId=param[0]["id"];
							
						}, paramData)
						 
					},
				
					},
					watch: {

						data:function(value) {
												
						  this.$nextTick(function(){ //数据渲染完成后的回调
							  if(IsNull(this.data.uploadFileName)){
								  this.$refs.localUpload.value ='';
							  }
				    	   });

						},
						
						
						
						fileAccept:function(value) {
							value=this.data.resourceType;
							
							if(value =='1'){
								this.fileAccept= "application/x-zip-compressed,application/x-rar-compressed";
							}else if(value=='2'){
								
								this.fileAccept= "application/msword,application/vnd.ms-word,application/vnd.openxmlformats-officedocument.wordprocessingml.document";
								
							}else if(value=='3'){
								
								this.fileAccept= "application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
							}else if(value =='4'){

								this.fileAccept= "application/pdf";
							}else if(value=='5'){
								
								this.fileAccept= "video/mp4,video/x-msvideo,video/x-m4v,video/quicktime";
								
							}else if(value=='6'){
								
								this.fileAccept= "image/jpeg,image/png";
							}else if(value=='7'){
								
								this.fileAccept= "application/vnd.ms-powerpoint,application/vnd.openxmlformats-officedocument.presentationml.presentation";
							}

				        }

					},
					mounted: function () {
					// `this` 指向 vm 实例
 					this.fileAccept=this.data.resourceType;
					}
				});
				
				//初始化人员列表
				resourceInit=$("#resourceTable").jqGrid(
						{
							url : '/mainFrame/trainWeb/Course/queryOffineTaskResourceList',
							datatype : 'local',
							mtype : 'post',
							height: getClientHeight()/2,
							width:getClientWidth()/1.2 -50,
							shrinkToFit:true,
							postData : {
								"querycolumn" : JSON.stringify([ 'id','title','resourceType','fromSourceType',
										"uploadFileName",'creator','createTime',"profile","previewPath"]),
								"idcolumn" : "id"
							},
							colNames : ['id',getLanguage("auto_964"),/*标题*/		
									getLanguage("0000_root"), /*资料类型*/
									getLanguage("auto_1991"),	/*资料来源*/
									getLanguage("4000_42"),	/*名称*/							
									getLanguage("4000_04"),/*创建人*/
									getLanguage("4000_05"),/*创建时间*/
									getLanguage("4000_44"),/*备注*/
									'previewPath',
									getLanguage("4000_07"),/*操作*/
								],
							colModel : [
									{
										name : 'id',
 										hidden:true
									},{
										name : 'title',
										width : 100,
									},{
										name : 'resourceType',
										width : 100,
 										formatter: "select",
				                        editoptions: {
											value: 	"1:"+getLanguage("z_0002") +";2:word;3:excel;4:pdf;5:"+getLanguage("videotask")+";6:"+getLanguage("auto_830")+";7:ppt" 
										},

			
									},
									{
										name : 'fromSourceType',
										width : 100,									
 										formatter: "select",
				                        editoptions: {
											value: "1:"+getLanguage("auto_912") +";2:"+getLanguage("auto_2554")	 
										},
										
									},
									{
										name : 'uploadFileName',
										width : 250,
									},
									{
										name : 'creator',
										width : 100,
									},
									{
										name : 'createTime',
										width : 150,
									},
									{
										name : 'profile',
										width : 250,
									},
									{
										name : 'previewPath',
										width: 100,
										hidden:true,
									},
								 
									{
										name : 'operation',
										sortable: false,
										width : 350,
										title:false,
										formatter : function(cellvalue,
												options, rowObject) {
									 		
											var previewResource = "onclick=previewResourceFunc(this)";
											var downloadResource = "onclick=downloadResourceFunc(this)";
											return  '<div class="btn-group" >' +
											"<button  type='button'   class='btn btn-primary btn-sm'  " + previewResource + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1697")+"</button>"
											+"<button  type='button'   class='btn btn-primary btn-sm'  " + downloadResource + " rowid= '" + options.rowId + "' >"+getLanguage("auto_1540")+"</button>"
 											+"</div>"
											;
										}
									} ],
							viewrecords : true, 
							shrinkToFit: false,
							rowNum : 30,
							//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
							sortable: true,
							sortname: 'createTime', //设置默认的排序列
							sortorder: 'desc',
							rowList : [ 30, 60,100 ],
							pager : $("#resourceTableNav"),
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
						});		
				$("#resourceTable").jqGrid('navGrid',"#resourceTableNav",
						{ //navbar options
							edit : true,
							add : true,
							search : false,
							del : true,
							refresh : true,
							refreshicon : 'ace-icon fa fa-refresh green',
							addfunc : function() {
 
								dlgResource.data = {
									title: "",
									resourceType: "1",
									fromSourceType: "1",
									uploadFileName: "",
									otherId: "",
									otherName: "",
									profile: "",
									file:null,
								}
								dlgResource.fileAccept="";
								dlgResource.fileList = [];
								$("#offlineResourceSetDlg").dialog("option", "title", ""+getLanguage("0000_title_add")+"");
								$("#offlineResourceSetDlg").dialog("open");

							},
							editfunc : function() {

								var id = $("#resourceTable").jqGrid('getGridParam', 'selarrrow');
								if(id.length == 0)
								{
									return;
								}
 								var rowdata = $("#resourceTable").jqGrid('getRowData', id[0]);
								  
								dlgResource.data = {
									title: rowdata.title,
									resourceType: rowdata.resourceType,
									fromSourceType: rowdata.fromSourceType,
									uploadFileName: rowdata.uploadFileName,
 									otherName: rowdata.uploadFileName,
									profile: rowdata.profile,
									file:null,
								}
								dlgResource.fileAccept="";
								dlgResource.fileList = [];

								$("#offlineResourceSetDlg").dialog("option", "title", ""+getLanguage("0000_title_edit")+"");
								$("#offlineResourceSetDlg").dialog("open");
								
							},
							delfunc : function() {
								var $jqgried = $("#resourceTable");
								var selectid = $jqgried.jqGrid('getGridParam',
									'selarrrow');
								if (selectid.length == 0) {
									return;
								}

								var param = {
									"ids": JSON.stringify(selectid)
								};
								OpenConfirmDlg("" + getLanguage("auto_1538") + "?", function () {
									PostRequest("/mainFrame/trainWeb/Course/deleteOffineResources",
										function (data) {
											if (data["result"] == 'Failed') {
												OpenMsgDlg(data["param"]);
											}
											resourceReload();
										}, param);
								});
							}
						});
				   //初始化人员列表窗口
				$("#resourceDlg").dialog({
					autoOpen: false,
					width:getClientWidth()/1.2,
					title: getLanguage("z_0430"),
					modal: true,
					appendTo: "form",
					draggable: true,
					resizeable: true,
					//show: 'fade',
					////hide: 'fade',
					buttons:
						[
							{
								text:"<spring:message code='0000_ok'/>",
								"class": "btn btn-primary btn-minier",
								click: function () {
										$(this).dialog("close");
 								}
							}
						],/* 按钮 */
					close: function () {

					}
				});
					
				$("#queryCourseResource").click(function() {
					resourceReload();
				});
				$("#clearCourseResource").click(function(){
					$(".filter_cell_resource").val("");
				})
				
				$("#offlineResourceSetDlg").dialog({closeText:""+getLanguage("0000_close")+"",
					autoOpen: false,
					width: 700,
					modal: true,
					appendTo: "form",
					buttons: [{
						text: "" + getLanguage("0000_ok") + "",
						"class": "btn btn-primary btn-minier",
						click: function () {
							

					if(IsNull(dlgResource.data.title)) {
						OpenMsgDlg(getLanguage("auto_2034"));
						return;
					}

					if(IsNull(dlgResource.data.resourceType)) {
						OpenMsgDlg(getLanguage("z_0431"));
						return;
					}

					if(IsNull(dlgResource.data.fromSourceType)) {
						OpenMsgDlg(getLanguage("z_0432"));
						return;
					}else { 

						if(!dlgResource.data.uploadFileName && dlgResource.data.fromSourceType == "1" && !dlgResource.data.file){
							OpenMsgDlg(getLanguage("z_0433"));
							return;
						}


						if(!IsNull(dlgResource.data.resourceType) && dlgResource.data.fromSourceType == "1" && dlgResource.data.file){
							 
							//判断文件格式是否正确

							var value=dlgResource.data.resourceType;
							var fileAccept="";

							if(value =='1'){
								fileAccept= "application/x-zip-compressed,application/x-rar-compressed";
							}else if(value=='2'){
								fileAccept= "application/vnd.ms-word,application/msword,application/vnd.openxmlformats-officedocument.wordprocessingml.document";
								
							}else if(value=='3'){
								
								fileAccept= "application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
							}else if(value =='4'){

								fileAccept= "application/pdf";
							}else if(value=='5'){
								
								fileAccept= "video/mp4,video/x-msvideo,video/x-m4v,video/quicktime";
								
							}else if(value=='6'){
								
								fileAccept= "image/jpeg,image/png";
							}else if(value=='7'){
								
								fileAccept= "application/vnd.ms-powerpoint,application/vnd.openxmlformats-officedocument.presentationml.presentation";
							}

							//上传文件类型
							var uploadFileType=dlgResource.data.file.type;
							if( IsNull(uploadFileType) || fileAccept.indexOf(uploadFileType) == "-1"){
								OpenMsgDlg(getLanguage("z_0454"));
								return;
							}
							


						}



						if(!dlgResource.data.otherName && dlgResource.data.fromSourceType == "2" && !dlgResource.data.otherId){
							OpenMsgDlg(getLanguage("z_0434"));
							return;
						}
					}

					var formData = new FormData();
					
					if ($("#offlineResourceSetDlg").dialog("option", "title") != getLanguage("0000_title_add")) {//编辑
						var id = $("#resourceTable" ).jqGrid('getGridParam', 'selarrrow');
						var rowdata = $("#resourceTable").jqGrid('getRowData', id[0] );
						formData.append("rid",id[0]);
					
					}
					formData.append("taskid",taskId);
					formData.append("file", dlgResource.data.file);
					formData.append("title", dlgResource.data.title);
					formData.append("resourceType", dlgResource.data.resourceType);
					formData.append("fromSourceType", dlgResource.data.fromSourceType);
					formData.append("otherId", IsNull(dlgResource.data.otherId)? "" :dlgResource.data.otherId);
					formData.append("profile",  IsNull(dlgResource.data.profile)? "" :dlgResource.data.profile);
					formData.append("token", sGet("token"));
					
					ShowLoading();
					formatToPromise({
						url: "/mainFrame/trainWeb/Course/addOrEditOffineResource", 
						type:"post",
						data: formData
					}).then( function(res){
						HidenLoading() ;
						var status = res.status;
						var data = res.data;
								if(status === "success" && !(data && data.result__code)){
									$("#offlineResourceSetDlg").dialog("close");
									resourceReload();
								}else{
									// 500M为判断是不是文件过大
									var flagFileSize = 500*1024*1024; 
									var errorMsg = data && data.param || (data && data.message) || "";
									if(!errorMsg && dlgResource.data.file){
										var fileSize = dlgResource.data.file.size;
										if( fileSize > flagFileSize){
											errorMsg = getLanguage("auto_930");
										}
									}
									if(!errorMsg){
										errorMsg = getLanguage("z_0049");
									}
										OpenMsgDlg(errorMsg);
									}
							}).catch(()=>{
								HidenLoading();
							})
						}

					},
					{
						text: "" + getLanguage("0000_cancle") + "",
						"class": "btn btn-default btn-minier",
						click: function () {
							$(this).dialog("close");


						}
					}
					],
					close: function () {

					}
				});	   
			
			
				$("#offlineResourceFileTable" ).jqGrid({ 
						datatype: "local",
						width: 800,
						height: getClientHeight()/2,
						pager: '#offlineResourceFileTablenav',
						mtype: 'post',
						rownumbers: true,
						colNames: ['' + getLanguage('4000_07') + '', '' + getLanguage('auto_698') + '', '' + getLanguage('auto_698') + '', 'srcid'],
						colModel: [
							{
								name: 'oper', width: 100,
								formatter: function (cellvalue,
									options, rowObject) {

									var ViewFun = "onclick=openOfflineResourceviewEx(this)";
									return "<div class='btn-group' > <button     type='button' class='btn btn-primary btn-sm'  " + ViewFun + " rowid= '" + options.rowId + "' >" + getLanguage("auto_1697") + "</button> </div>";
								}
							}
							,
							{ name: 'name', width: 100, sorttype: "text", editable: true, editrules: { required: true } },

							{ name: 'file', hidden: true, width: 100, sorttype: "text", editable: true, editrules: { required: true } },

							{ name: 'srcid', hidden: true, width: 100, sorttype: "text", editable: true, editrules: { required: true } }
						],

						multiselect: false,
						caption: null,
						viewrecords: true,
						shrinkToFit: false,
						rownumbers: true,
						rowList: [],
						pgbuttons: false,
						pginput: false,
						gridComplete: function (pgButton) {

						}
            });

				$("#offlineResourceFileTable"  ).jqGrid('navGrid', "#offlineResourceFileTablenav" , {
					edit: false,
					add:  false,
					del:  false,
					search: false 
				});

				$("#OfflineScromFiledlg").dialog({
					closeText: "" + getLanguage("0000_close") + "",
					autoOpen: false,
					width: 830,
					title: "" + getLanguage("auto_803") + "",
					modal: true,
					appendTo: "form",
					buttons: [
						{
							text: "" + getLanguage("0000_close") + "",
							"class": "btn btn-default btn-minier",
							click: function () {
								$(this).dialog("close");


							}
						}

					],
					close: function () {

					}
			});

            
			
			} 
			
		   	$("#resourceTable").jqGrid('clearGridData');
			$("#resourceTable").jqGrid('appendPostData', {
 				"taskid":taskId
			});
			$("#resourceTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
			$("#resourceDlg").dialog("open");
			
		}
		
		function evaluateCommitOpen(target){
			
 			memberId=$(target).attr("rowid");
			dlgScore.data.memberId=$(target).attr("rowid");
			PostRequest("/mainFrame/trainWeb/Course/getOfflineMemberInfo",function(data){
				
					dlgScore.removeFileList=[];
					dlgScore.fileList=data.fileList;
					dlgScore.data.score=data.score;
					dlgScore.data.rankScore=data.rankScore;
					dlgScore.data.qRankScore=data.qRankScore;
					dlgScore.data.rank=data.rank;
					dlgScore.data.allScore=data.allScore;
					dlgScore.data.learningTime=!IsNull(data.learningTime) ? data.learningTime :"" ;
					
					$("#evaluateScoreDlg").dialog("open");
				
			},{"memberId":memberId,"parentId":parentId,"taskId":taskId});
			

		}
		function evaluateView(target){
			//附件预览图片
			var url=$(target).attr("rowid");
			url=url.replace(/\\/g,'/');
			if(IsNull(url)){
				return;
			}

			var data=JSON.parse(url);

			if(data && data.length == 1){
				var url = escape(data[0].sourceUrl);    
			    window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
				return;
			}
			
			dlgPreviewDown.data.data=data;
			dlgPreviewDown.data.showPreview=true;
			dlgPreviewDown.data.showDownload=false;
			$("#OfflinePreDownDlg").dialog("option", "title", getLanguage('x_0433'));
			$("#OfflinePreDownDlg").dialog("open");


		}
		function evaluateDown(target){
			//附件下载
			if(IsNull($(target).attr("rowid"))){
				return;
			}
			var url=$(target).attr("rowid").replace(/\\/g,'/');
			
			var data=JSON.parse(url);
			if(data && data.length == 1){
				var alink = document.createElement('a');
				alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="+ data[0].sourceUrl;
				document.body.appendChild(alink);
				alink.click();
				document.body.removeChild(alink); 
				return;
			}

			dlgPreviewDown.data.data=data;
			dlgPreviewDown.data.showPreview=false;
			dlgPreviewDown.data.showDownload=true;
			$("#OfflinePreDownDlg").dialog("option", "title", getLanguage('x_0434'));
			$("#OfflinePreDownDlg").dialog("open");

				
		}
		function evaluateCommite(){
			
		}
		function getfilterdata()
		{
				return {
					"id" : parentId,
					"taskId":taskId,
					"name":$("#filterEvaluate_name").val()
				};
		}
		function getResourcefilterdata()
		{
				return {
 					"taskId":taskId,
					"title":$("#filterResource_name").val(),
					"creator":$("#filterResource_creator").val()
				};
		}
		function clearResourcefilterdata()
		{
				
			$("#filterResource_name").val(""),
			$("#filterResource_creator").val("")
			$("#filterEvaluate_name").val("")
		}
		
		function evaluateReload(){
		   	$("#evaluateTable").jqGrid('clearGridData');
			$("#evaluateTable").jqGrid('appendPostData', getfilterdata());
			$("#evaluateTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}

		function resourceReload(){
		   	$("#resourceTable").jqGrid('clearGridData');
			$("#resourceTable").jqGrid('appendPostData', getResourcefilterdata());
			$("#resourceTable").jqGrid('setGridParam', {
				datatype : 'json'
			}).trigger('reloadGrid');
		}

		function uploadFile(obj, callbackFunc,errorCallbackFunc) {
			debugger;
			//传入taskid
			var formData = new FormData(); 
			formData.append("file",obj.files[0]);

			dlgOffineMaterials.fileList.forEach((el)=>{
				formData.append("picFile",el.raw);
			});			
			
			formData.append("taskId",taskId);
			formData.append("courseId",parentId);
			formData.append("token", sGet("token"));
			
			var postParm={
					src:"/mainFrame/trainWeb/Course/uploadOfflineModel",
					async: false,
				    data: formData,
				    processData : false, // 使数据不做处理
			        contentType : false, // 不要设置Content-Type请求头
					callback:function(data){
						
			        	callbackFunc(data);
			            console.log(data);
					},
					errorCallBack:function(){
						errorCallbackFunc();
					}
					
			};
			PostRequestPlugin(postParm);	
			
			return false;
		}
		function imageFormat(cellvalue, options, rowObject) {
				if(!IsNull(cellvalue)){
					var valueObj=JSON.parse(cellvalue);
					var imgHtml=""; 
					valueObj.forEach((v,i)=>{
						imgHtml+='<img src="'+v.url+ '" class="head-pic" style="width:30px;height:30px;border-radius: 0%;" />'
					});
					return "<div style='display:flex;flex-direction:column;max-height:90px;overflow-y:scroll;'>"+imgHtml+"</div>";
				}else
					 return "";//'<img src="/mainFrame/commonResource/images/default_photo.png"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
		}
		function getExportEmplpyeesFileData() {
			//根据表格筛选导出
			OpenExportDlg(function(param){
				  var filter = getfilterdata();
	              filter["sord"] = g_sortorder;
	              filter["sidx"] = g_sortname;
	              if (param["type"] != "all") { 
	            	  filter["rows"] =g_rows;
	                 filter["start"] =  param["start"] ;
	                 filter["end"] =  param["end"] ;
	              }//else{
	            	 // 	filter["page"] =  1;
	               	//	filter["rows"] =  10000;  
	             // }
	              turnpage("/mainFrame/trainWeb/Course/exportOfflineModel?taskId="+taskId+"&courseId="+parentId, filter);
				});
					
		}
		 
		function resizeGirdPageHeight(w) {
			$("#offlineTable").setGridWidth(w - 45);
			resizeGirdHeight("offlineTable", 0);
		}
				
		function downloadResourceFunc(target)
        {
         	downloadfileFunc("/mainFrame/trainWeb/Course/downloadOfflineResourceFile?rid="+$(target).attr("rowid"))
        }
        
        function previewResourceFunc(target)
        {
			var rowdata = $("#resourceTable").jqGrid('getRowData', $(target).attr("rowid"));
 
			if (rowdata["resourceType"] == "1") {//课件
				var files = rowdata["previewPath"].split(",")

				$('#offlineResourceFileTable').jqGrid("clearGridData");


				for (var i = 0; i < files.length; ++i) {

					var tempList = files[i].split("/");

					var name = tempList[tempList.length - 1];

					$("#offlineResourceFileTable").jqGrid("addRowData", i, {
						"file": files[i],
						"name": name,
						"srcid": $(target).attr("rowid")
					});

				}

				$("#OfflineScromFiledlg").dialog("open");
			}
			else if (rowdata["resourceType"] == "8") {
				window.open(rowdata["previewPath"], "_blank");
			}
			else {

				window.open("/mainFrame//trainWeb/userControl/preViewCommonFile.jsp?type=" + rowdata["resourceType"] + "&file=" + escape(rowdata["previewPath"]), "_blank");
			}
		}

		function openOfflineResourceviewEx(target)
        {
        	var rowdata = $("#offlineResourceFileTable").jqGrid('getRowData', $(target).attr("rowid"));        	
        	window.open("/mainFrame//trainWeb/userControl/preViewCommonFile.jsp?type=1&file=" +rowdata["file"]  , "_blank");  
		}
		
		function img_choose_materails(){
			$("#inputOfflineMaterialsDlg").dialog("open");
		}
       		
		</script>
	</body>
</html>
