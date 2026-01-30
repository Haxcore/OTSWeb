<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style type="text/css">
	input[type="file"] {
		position: absolute;font-size: 100px;left:0;right: 0;top: 0;opacity: 0;width:48px;heigth:29px;display:none;
	}
	.ui-jqgrid .ui-jqgrid-bdiv{
		overflow-x: hidden;
	}
	#pg_vitualTablenav #vitualTablenav_left{
		width: auto !important;
	}
</style>
</head>
<body>
	<form >
		<div id="TrainRecord_formId">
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
							<button  type='button' class="btn btn-primary " id="queryTrainRecord">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-default " id="clearTrainRecord">
								<spring:message code="0000_clear" />
							</button>
							<button  type='button' class="btn btn-default " id="printf">
								<spring:message code='x_0437'/>
							</button>
						</div>
					</div>
				</div>
			</div>
			<table id="TrainRecordTable"></table>
			<div id="TrainRecordTablenav"></div>
		</div>
		

		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	</form>


	<div id="evaluateDlg" style="display:none;padding-bottom: 30px !important;">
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
						<button  type='button' class="btn btn-primary btn-sm" id="ouputModel">
							<spring:message code="auto_1532"/>
						</button>
					</div>
				</div>
			</div>
		</div>
		<table id="evaluateTable"></table>
		<div id="evaluateTableNav"></div>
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
				<input id="useTime" v-model="data.learningTime"  min="0" type="number"  style="fix:1"></input>
		</div>
			<el-upload
					style="padding-top: 2em;"
					class="upload-demo"
					action="/mainFrame/trainWeb/Course/uploadTrainRecordAttach"
					ref="upload"
					accept=".jpg,.png"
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

	<div id="inputTrainRecordDlg" style="display: none">
		<table class=""
			style="border-collapse: separate; border-spacing: 0px 0px; width: 100%"
			cellspacing="10">
			<tr>					
				<td>
					<div role="dialog" aria-modal="true" aria-label="<spring:message code='auto_1525'/>"
						class="el-dialog el-dialog-pt-0"
						style="width: 772px;height:300px;">
						<div class="el-dialog__body">
							<section  style="height: 210px;">
								<div class="h-100 mt-10 el-col el-col-23 el-col-offset-1">
									<div class="el-steps el-step-groups el-steps--vertical">
										<div  class="el-step-group">
											<div  class="el-step is-vertical"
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
										<div class="el-step-group" style="padding-top: 2em;">
											<div  class="el-step is-vertical is-flex"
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
											<div  class="el-step-content ml-10">
												<p ><spring:message code="auto_2224"/>xlsx<spring:message code="auto_1530"/></p>
												<div  class="mt-10">
													<div tabindex="0" class="el-upload el-upload--text">
														<form method="post" enctype="multipart/form-data" id="eform">
															<button data-v-cbc705a8="" type="button" id="choose"
																class="btn btn-primary btn-sm">
																<!---->
																<!---->
																<span><spring:message code="auto_1531"/></span>
															</button>
															<input type="file" name="fileData" id="chooseFile"  accept=".xlsx" class="el-upload__input" style="display: none">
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
	
<script type="text/javascript">
	var parentId = GetRequest()["id"];
	var taskId;
	var memberId;
	var g_sortname = "";
	var g_sortorder = "";
	var g_rows = 10;
	var parentType = '';
	console.error("width:", $("html").width())
	$(function(){

		parentType = GetRequest()["fromtype"];
		if(parentType){
			$('#TrainRecord_formId').css('width','80%')
			$('#TrainRecord_formId').css('margin','auto')
		}
		$("#TrainRecordTable").jqGrid(
			{
				url : '/mainFrame/trainWeb/Course/queryTrainRecords',
				datatype : 'local',
				mtype : 'post',
				width : $("html").width() - 10,
				postData : {
					"querycolumn" : JSON.stringify([ 'id', "name",'depart',"operation"]),
					"idcolumn" : "id"
				},
				colNames : ['id',
						''+getLanguage('auto_2071')+'',
						getLanguage('x_0355'),
						getLanguage('4000_07')
						],
				colModel : [
						{
							name : 'id',
							editable : true,
							hidden:true
						},
						{
							name : 'name',
							classes: "tomit"
						},
						{
							name : 'depart',
							classes: "tomit"
						},
						{
							name : 'operation',
							width : 400,
							title:false,
							formatter : function(cellvalue,
									options, rowObject) {

								var evaluate = "onclick=evaluateOpen(this)";
								var printf = "onclick=printfOpen(this)";
								return  '<div class="btn-group" >' 
									+"<button  type='button'   class='btn btn-primary btn-sm'  " + evaluate + " rowid= '" + options.rowId + "' >"+ getLanguage('auto_1281') +"</button>"
									+"<button  type='button'   class='btn btn-primary btn-sm'  " + printf + " rowid= '" + options.rowId + "' >"+ getLanguage('auto_803') +"</button>"
									+"</div>"
								;
							}
						} ],
				viewrecords : true, 
				rowNum : 30,
				//loadonce:true, //一次加载全部数据到客户端，由客户端进行排序。
				sortable: true,
				sortname: 'createtime', //设置默认的排序列
				sortorder: 'asc',
				rowList : [ 30, 60,100 ],
				pager : $("#TrainRecordTablenav"),
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						resizeTabelPageStyle("TrainRecordTablenav");
						updatePagerIcons(table);
					}, 0);
				}
			});
		$("#TrainRecordTable").jqGrid('navGrid',"#TrainRecordTablenav",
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
		})
		$("#queryTrainRecord").click(function(){
			reloadTrainRecordjqgrid();
		})
		$("#clearTrainRecord").click(function(){
			$(".filter_cell").val("");
		})
		$("#printf").click(function(){
			window.open("./control/recordsPreview.jsp?parentId="+parentId);
		})
		reloadTrainRecordjqgrid();
		if(parentType){
			let clientHeight = document.documentElement.clientHeight
			let clientWidth = document.documentElement.clientWidth

			$("#TrainRecordTable").setGridHeight(clientHeight-170);
			$("#TrainRecordTable").setGridWidth(clientWidth*0.8);
		}
	});
	function reloadTrainRecordjqgrid() {
		$("#TrainRecordTable").jqGrid('appendPostData', {
			"id" : parentId,
			"name":$("#filter_name").val()
		});
		$("#TrainRecordTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid')
	}
	var evaluateInit;
	var dlgScore;
	function printfOpen(target){
		taskId=$(target).attr("rowid");
		window.open("./control/recordsPreview.jsp?taskId="+taskId+"&parentId="+parentId);
	}
	function evaluateOpen(target) {
		
		taskId=$(target).attr("rowid");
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
					}
				},
				methods: {
						submitUpload:function() {
						//文件以及表单数据上传
						this.data.taskId=taskId;
						if(this.fileList.length>0&&this.fileList[0].status!="success"){
							
							this.$refs.upload.submit();
						}else{
							debugger;
							var formData = new FormData();
							var file=null;
							if(this.fileList.length>0){
								
								if(this.fileList[0].status!="success"){
									file=this.fileList[0];
								}else{
									hasAttach=true;
									formData.append("hasAttach",hasAttach)
								}
								
							}
							formData.append("token", sGet("token"));
							formData.append("file",file);
							formData.append("taskId",taskId);
							formData.append("memberId",memberId);
							formData.append("parentId",parentId);
							formData.append("score",this.data.score);
							formData.append("rankScore",this.data.rankScore);
							formData.append("qRankScore",this.data.qRankScore);
							formData.append("learningTime",this.data.learningTime);
							
							var postParm={
									src:"/mainFrame/trainWeb/Course/uploadTrainRecordAttach",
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
							evaluateReload();
							$("#evaluateScoreDlg").dialog("close");
						},
						handleChange:function(file, fileList) {
							if(file.raw.type!='image/jpeg'&& file.raw.type!='image/png'){
								alert(""+getLanguage("auto_2226")+"");
								if (fileList.length > 1) {
									this.fileList = [fileList[0]];
								}else{
									this.fileList=[];
								}
								return;
							}
							if (fileList.length > 0) {
								this.fileList = [fileList[fileList.length - 1]]
							}
						},
						handleError:function(err, file, fileList){
							debugger;
							if (fileList.length > 0) {
								this.fileList = [fileList[fileList.length - 1]]
							}
						},
						handleRemove:function(file, fileList) {
							debugger;
							var _tmp = this.fileList;
								for (var i = 0, len = _tmp.length; i < len; i++) {
								if (_tmp[i].name = file.name) {
									_tmp.splice(i, 1);
									break;
								}
								}
								this.fileList = _tmp;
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
			//初始化人员列表
			evaluateInit=$("#evaluateTable").jqGrid(
					{
						url : '/mainFrame/trainWeb/Course/queryTrainRecordsMember',
						datatype : 'local',
						mtype : 'post',
						height: getContentHeight()/2,
						width : getContentWidth()/1.5,
						//shrinkToFit:true,
						postData : {
							"querycolumn" : JSON.stringify([ 'id','depart','name','sign',"state",'oper']),
							"idcolumn" : "id"
						},
						colNames : [
								'id',
								getLanguage('z_0555'),
								getLanguage('2001_16'),
								getLanguage('x_0357'),
								getLanguage('2001_21'),
								''
								],
						colModel : [
								{
									name : 'id',
									editable : true,
									hidden:true
								}, {
									name : 'depart',
									width : 120,
									sortable: false
								},{
									name : 'name',
									width : 70,
								},{
									name : 'sign',
									width : 70,
									formatter:function(cellvalue, options, rowObject) {
											if(cellvalue){
												return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
											}else
												return "";
									}
								},
								{
									name : 'state',
									width : 70,
								},{
									name : 'oper',
									width : 100,
									formatter:function(cellvalue, options, rowObject) {
										return ''
									}
								},],
						viewrecords : true, 
						shrinkToFit: false,
						rowNum : 30, 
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
										text: $("<img width=200 height=200 src=" + $(value).attr("src") + "  ></img>")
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
						width:getContentWidth()/3,
						height:getContentHeight()/2+150,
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
				width:getContentWidth()/1.45,
				title: ""+getLanguage("auto_2230")+"",
				modal: true,
				appendTo: "form",
				draggable: true,
				resizeable: true,
				close: function () {

				}
			});
				
			$("#inputTrainRecordDlg").dialog({
							
					closeText : ""+getLanguage("0000_close")+"",
					autoOpen : false,
					width : 800,
					modal : true,
					appendTo : "form",
					resizable : true,
					//show: 'fade',
					////hide: 'fade',
					title : ""+getLanguage("auto_1525")+"",
					buttons : [{
							text : "<spring:message code='0000_ok'/>",
							"class" : "btn btn-primary btn-minier btn-TrainRecord-ok",
							click : function() {
								console.log($('#chooseFile').val());
								$(".btn-TrainRecord-ok").attr("disabled",true);
								if(IsNull($('#chooseFile').val())){
									OpenMsgDlg(""+getLanguage("auto_1539")+"");
									$(".btn-TrainRecord-ok").removeAttr("disabled");
									return;
								}
								
								var file = document.querySelector('#chooseFile');
								uploadFile(file,function(data){
									$(".btn-TrainRecord-ok").removeAttr("disabled");
									if (data["result"] == 'Failed') {
											OpenBigMsgDlg(data["param"]); 
											//清空内存中的文件，防止安全异常导致退出 清空上传文件
											$("#uploadList").empty();
											$('#chooseFile').val('');
									}else if(data["result"] == 'success'){
										evaluateReload();
										$("#inputTrainRecordDlg").dialog("close");
										OpenMsgDlg(""+getLanguage("auto_1474")+"");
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
								console.log('close');
							}
						});
			$("#choose").click(function() {
				$("#chooseFile").trigger("click");			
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
			$("#importModel").click(function() {		
				$('#chooseFile').val('');
				$("#uploadList").empty();
				$("#inputTrainRecordDlg").dialog("open");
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
		let clientHeight = document.documentElement.clientHeight
		let clientWidth = document.documentElement.clientWidth
		if(parentType){
			console.log('clientHeight',clientHeight);
			$("#evaluateTable").setGridHeight(clientHeight/2);
			$("#evaluateTable").setGridWidth(clientWidth/2);
			$("#evaluateDlg").dialog("option", "width", clientWidth/1.9);

		}

		$("#evaluateDlg").dialog("open");
		
	}
	function evaluateCommitOpen(target){
		
		memberId=$(target).attr("rowid");
		dlgScore.data.memberId=$(target).attr("rowid");
		PostRequest("/mainFrame/trainWeb/Course/getTrainRecordMemberInfo",function(data){
			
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
		debugger;
		var url=$(target).attr("rowid");
		url=url.replace(/\\/g,'/');
		if(IsNull(url)){
			return;
		}
		var url = escape(url);    
		window.open("/mainFrame/trainWeb/userControl/preViewCommonFile.jsp?type="+"6"+"&file="+url , "_blank"); 
	}
	function evaluateDown(target){
			
			//附件下载
			if(IsNull($(target).attr("rowid"))){
				return;
			}
			var url=$(target).attr("rowid").replace(/\\/g,'/');
			var alink = document.createElement('a');
			alink.href = "/mainFrame/trainWeb/Course/downloadAttachFile?fileID="
					+ url;
			document.body.appendChild(alink);
			alink.click();
			document.body.removeChild(alink);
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
	function evaluateReload(){
		$("#evaluateTable").jqGrid('clearGridData');
		$("#evaluateTable").jqGrid('appendPostData', getfilterdata());
		$("#evaluateTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
	}
	function uploadFile(obj, callbackFunc) {
		
		//传入taskid
		var formData = new FormData(); 
		formData.append("file",obj.files[0]);
		formData.append("taskId",taskId);
		formData.append("courseId",parentId);
		formData.append("token", sGet("token"));
		var postParm={
				src:"/mainFrame/trainWeb/Course/uploadTrainRecordModel",
				async: false,
				data: formData,
				processData : false, // 使数据不做处理
				contentType : false, // 不要设置Content-Type请求头
				callback:function(data){
					
					callbackFunc(data);
					console.log(data);
				},
				
		};
		PostRequestPlugin(postParm);	
		
		return false;
	}
	function imageFormat(cellvalue, options, rowObject) {
			if(!IsNull(cellvalue)){
					return '<img src="'+cellvalue+ '"  class="head-pic" style="width:30px;height:30px;border-radius: 50%;" />';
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
				turnpage("/mainFrame/trainWeb/Course/exportTrainRecordsForm?taskId="+taskId+"&courseId="+parentId, filter);
			});
				
	}
	function resizeGirdPageHeight(w) {
		$("#TrainRecordTable").setGridWidth(w - 45);
		resizeGirdHeight("TrainRecordTable", 0);
	}
	function refreshData(){
		reloadTrainRecordjqgrid();
	}
</script>
</body>
</html>
