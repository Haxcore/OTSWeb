<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<script type="text/javascript" src="/mainFrame/commonResource/js/shepherd/js/shepherd.js"></script>
<link rel="stylesheet" href="/mainFrame/commonResource/js/shepherd/css/shepherd.css">
<style>
	#addExaminationType-error{
	    position: absolute;
	    left: 0px;
	    z-index: 2;
	    bottom: -20px;
	}
</style>
</head>
<body class="examinationHomePageBadyDom" style="overflow-x: hidden"><form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/commonResource/js/CacheGrid.js"></script>

		<div id="filter" class="container-fluid  form-horizontal" style="margin-top: 5px;display: none">
		
			<div class="row-fluid form-group">
			<div class="col-md-3">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code="auto_1808"/>: </label>

					<div class="col-md-8">
						<input type="text" id="filter_name" class="col-md-12 filter_cell" />
					</div>

				</div>

			</div>
	

		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right">
					<spring:message code="4000_02"/>: </label>

				<div class="col-md-8">
					<input type="text" id="filter_type" class="col-md-12   filter_cell" />
				</div>

			</div>

		</div>
		<div class="col-md-3">
			<div class="row-fluid">
				<label class="col-md-4 control-label no-padding-right"> <spring:message code="4000_06"/>:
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
						<label class="col-md-4 control-label no-padding-right"> <spring:message code="auto_2165"/>:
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
			 </div>	
			 <div class="row-fluid form-group">
			 <div class="col-md-3">
				<div class="row-fluid ">
					<label class="col-md-4 control-label no-padding-right">
						<spring:message code='x_0448'/>: </label>

					<div class="col-md-8">
						<input type="text" id="filter_code" class="col-md-12 filter_cell" />
					</div>

				</div>

			</div>
			
		<div class="col-md-9">
			<div class="btn-group pull-right">
				<button class="btn btn-primary "  type='button' id="query">
					<spring:message code="0000_query" />
				</button>
				<button class="btn btn-default " type='button'  id="clear">
					<spring:message code="0000_clear" />
				</button>
			</div>

	   </div>
	</div>
	 </div>
	<div class="btn-group" style="width: 100%">
		<button id="addFullExamBtn" type='button'  class="btn btn-primary btn-sm">
			<spring:message code="y_0099"/>
		</button>
		<button id="addSimpleExamBtn" type='button'  class="btn btn-primary btn-sm">
			<spring:message code="y_0100"/>
		</button>
		<button  type='button'  class="btn btn-primary btn-sm" id="openTrain">
			<spring:message code="auto_2167"/>
		</button>
			<button  type='button'  class="btn btn-primary btn-sm" id="closeTrain">
			<spring:message code="auto_2168"/>
		</button>
			
		<button id="back" type='button'  class="btn btn-primary btn-sm" style="display:none"><spring:message code="auto_2099"/></button>
	</div>

	<table id="examination-table"></table>
	<div id="examination-pager"></div>
	<!-- 创建考试窗口 -->
		<div id="addModal" class="form-group" style="display: none">
			<table style="width: 100%">
				<tr style="height: 50px;">
					<td><spring:message code="auto_1808"/>:</td>
					<td>
					<input style="width: 100%" type="text" id="addText" class="addModal_cell required filter_needcheck"></input>
					</td>
				</tr>
				<tr >
					<td><spring:message code="auto_2029"/></td>
						<td class="form-group">
							<div style="width: 231px;height: 130px;background-color: #dddddd;float:left;background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;" ><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img"></div>
							<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
								<div>
									<button class="file-place-btn"><spring:message code="auto_1531"/></button>
									<div id="file-place-name-baseInfo"  class="tomit" style="padding-left: 5px;"></div>
								</div>
								<input type="file" id="editEmployeeDlg_photo"  accept=".jpg,.png,.gif,.bmp" class="addModal_cell file-select-input" />
								<input type="hidden" id="file_path" class=" addModal_cell" />
							</div>
					</td>
				</tr>
				
				<tr style="height: 50px;">
					<td><spring:message code="auto_2285"/></td>
					<td>
						<div class="input-group" id="addExaminationTypeInput" style="width: 100%;">
							<input type="text" readonly="readonly"
								class="form-control  addModal_cell filter_cell required filter_needcheck"
								placeholder='<spring:message code="0000_clickselect"/>'
								id="addExaminationType" name="addExaminationType" data-clearbtn="true" /> 
								<input type="hidden"id="addExaminationTypeId" /> 
									<span class="input-group-addon addModal_cell " style="cursor: pointer">
									 <i class=" fa fa-binoculars"> </i>
									</span>
						</div>
					</td>
				</tr>
				<!-- <tr>
					<td><spring:message code="auto_2286"/></td>
					<td><input type="text" id="addSituation" class="addModal_cell"
						style="width: 100%"></input></td>
				</tr> -->
				<tr style="height: 50px;">
					<td><spring:message code="y_0022"/></td>
					<td>
						<select id="isLevelBank" style="width: 100%;">
							<option value="false"><spring:message code='auto_677'/></option>
							<option value="true"><spring:message code='auto_676'/></option>
						</select>
					</td>
				</tr>
				<tr style="height: 50px;">
					<td><spring:message code="auto_1600"/></td>
					<td><input type="text" id="addRemark" class="addModal_cell"
						style="width: 100%"></input></td>
				</tr>
			</table>
		</div>
		<!-- 复制考试窗口 -->
		<div id="copyModal" class="form-group" style="display: none">
			<table style="width: 100%">
				<tr>
					<td><spring:message code="auto_1808"/>:</td>
					<td>
					<input style="width: 100%" type="text" id="copyText" class="copyModal_cell required filter_needcheck"></input>
					<input type="hidden" id="copyId" class="copyModal_cell required"></input>
					</td>
				</tr>
				<td><spring:message code="auto_2029"/></td>
					<td class="form-group">
						<div style="width: 231px;height: 130px;background-color: #dddddd;float:left;background: url('/mainFrame/trainWeb/img/default.jpg'); background-size: 100% 100%;" ><img src="#" style="width: 231px;height: 130px; display: none;" id="pic-img-copy"></div>
						<div class="form-group" style="float:left; margin-top:52.5px;margin-left:5px;width: 192px;position: relative">
							<div>
								<button class="file-place-btn"><spring:message code="auto_1531"/></button>
								<div id="file-place-name-baseInfo-copy"  class="tomit" style="padding-left: 5px;"></div>
							</div>
							<input type="file" id="editEmployeeDlg_photo_copy"  accept=".jpg,.png,.gif,.bmp" class="copyModal_cell file-select-input"  />
							<input type="hidden" id="file_path_copy" class=" copyModal_cell" />
						</div>
					</td>
				<tr>
					<td><spring:message code="auto_2285"/></td>
					<td>
						<div class="input-group" id="copyExaminationTypeInputWrap" style="width: 100%">
							<input type="text" readonly="readonly" class="form-control copyModal_cell required"
								placeholder='<spring:message code="0000_clickselect"/>'
								id="copyExaminationType" name="copyExaminationType" data-clearbtn="true" /> 
								<input type="hidden" id="copyExaminationTypeId" /> 
								<span class="input-group-addon copyModal_cell " style="cursor: pointer">
									 <i class=" fa fa-binoculars"> </i>
								</span>
						</div>
					</td>
				</tr>
				<!-- <tr>
		       	 <td><spring:message code="auto_2286"/></td>
					<td>
					<input type="text" id="copySituation" class="copyModal_cell"
						style="width: 100%"></input></td>
				</tr> -->
				<tr>
					<td><spring:message code="auto_1600"/></td>
					<td><input type="text" id="copyRemark" class="copyModal_cell"
						style="width: 100%"></input></td>
				</tr> 
			</table>
			<div class="radio">
				<label class="pull-right inline">
							<small class="muted smaller-90"><spring:message code="auto_2171"/>:</small>
	
							<input id="readCheck" type="checkbox" name="copy" class="ace ace-switch ace-switch-5">
							
							<span class="lbl middle"></span>
				</label>
			</div>
			<div class="radio" style="display:none">
				<label class="pull-right inline">
							<small class="muted smaller-90"><spring:message code="auto_2172"/>:</small>
	
							<input id="vessionCheck" type="checkbox"  name="copy"  class="ace ace-switch ace-switch-5">
							
							<span class="lbl middle"></span>
				</label>
			</div>
		</div>
	</form>
</body>

<script type="text/javascript">

function openOrCloseTrainInner(param)
{

	var msg = "";
	
	if(param == 1)
		{
		msg = ""+getLanguage("auto_2173")+"?";
		}
	else
		{

		msg="<div>"+getLanguage("auto_2174")+"?"+				
					"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
						"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
							getLanguage('x_0449') +
						"</div>"+
						"<div class='inputCont'>"+
							"<select id='exam_canReview'>"+
								"<option value='-1' selected='selected'>" + getLanguage('x_0289') + "</option>"+
								"<option value='0'>" + getLanguage('x_0450') + "</option>"+
								"<option value='1'>" + getLanguage('x_0451') + "</option>"+
							"</select>"+
						"</div>"+
					"</div></div>";



		}
	OpenConfirmDlg(
			msg,
			function(param) {

				var $jqgried = $("#examination-table");
				var selectid = $jqgried.jqGrid(
						'getGridParam',
						'selarrrow');
				if (selectid.length == 0) {
					OpenMsgDlg(getLanguage("auto_1288"))
					return;
				}
				 

				PostRequest("/mainFrame/trainWeb/OpenOrClose",
						function(data) {
							
	            				if (data["result"] == "success") { 
	            					$("#examination-table").jqGrid('setGridParam', {
	            						datatype : 'json'
	            					}).trigger('reloadGrid');
	    						} else {
	    							OpenBigMsgDlg(data["param"]);
	    						}

						}, {"ids": JSON.stringify(selectid)  , "state":param,"canReview": $("#confirmDlgcontent #exam_canReview").val()});
			},param);
	
}


function openOrCloseTrain(param){
	var ids = $("#examination-table").jqGrid('getGridParam', 'selarrrow');
	if(ids.length == 0){
		OpenMsgDlg(""+getLanguage("auto_2175")+"");
		return ;
	}

	if ( ( param == 0 &&  !hasRight("Examination_closed") ) || ( param == 1 && !hasRight("Examination_open") )  ) {

		 //是否被设为管理员
		 var error = "";
		 $.each(ids, function(i, id){
			 SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
					if(data["right"] != "true"){
						error +=  "<p>"+ $("#examination-table").jqGrid('getRowData', id)["name"]+"</p>"; 
					}
				 
			 },{"id":id ,"type":"forExam"}); 
		 });
		 
		if(error != ""){
			OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
		 	return;
		}else{
		 openOrCloseTrainInner(param);
		}
		  
	 }else{
		 
		 openOrCloseTrainInner(param);
	 }
}

	function examReload() {
		var param = {
				"name" : $("#filter_name").val(),
				"type" : $("#filter_type").val(),
				"state" : $("#filter_state").val(),	
				"code":$("#filter_code").val(),
				"closestate":$("#filter_closestate").val(),
				'authcode':'2001_OTSmgr_30'
			};
		if(!IsNull(GetRequest()["verssionId"])){
			$("#addFullExamBtn").hide();
			$("#addSimpleExamBtn").hide();
			$("#back").show();
			param["verssionId"]=GetRequest()["verssionId"];
		}else{
			$("#addFullExamBtn").show();
			$("#addSimpleExamBtn").show();
			$("#back").hide();
		}
		$('#examination-table').jqGrid("clearGridData");
		$("#examination-table").jqGrid('appendPostData', param);

		$("#examination-table").jqGrid('setGridParam', {url:"selectExamination",datatype: 'json' }).trigger("reloadGrid");

	}
	$(function() {
		//阻止input keydown向下传播触发表格内的按钮
		//考试表格初始化
		initExamTable()
		$("#examination-table").jqGrid('navGrid',"#examination-pager",{
			edit : false,
			del : hasRight("2001_OTSmgr_34")   ,
			add : false,
			search : false,
			delfunc : function() {
				 var $jqgried = $("#examination-table");
					var selectid = $jqgried.jqGrid(
							'getGridParam', 'selarrrow');
					if (selectid.length == 0) {
						OpenMsgDlg( getLanguage("auto_2671")  );
						return;
					}
				 OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
					 
					 var $jqgried = $("#examination-table");
						var selectid = $jqgried.jqGrid(
								'getGridParam', 'selarrrow');
						if (selectid.length == 0) {
							OpenMsgDlg( getLanguage("auto_2671")  );
							return;
						}
						var param = {
							"ids" : JSON.stringify(selectid)
						};
						PostRequest("/mainFrame/trainWeb/forceDelete",function(data) {
									if (data["result"] == 'Failed') {
										OpenMsgDlg(data["param"]);
									}
									examReload();
								}, param);
				 });
			},
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
		$("#examination-table").jqGrid('navButtonAdd','#examination-pager',{
				caption: getLanguage('x_0408'),
				title: getLanguage('x_0408'),
				onClickButton : function (){
					let allcol= [
							{ label: getLanguage('auto_638'),key:'code',disabled:true  },
							{ label: getLanguage('auto_1808'),key:'name',disabled:true  },
							{ label: getLanguage('4000_02'),key:'type' },
							{ label: getLanguage('auto_2287'),key:'number' },
							{ label: getLanguage('4000_04'),key:'creator' },
							{ label: getLanguage('4000_05'),key:'createtime' },
							{ label: getLanguage('4000_44'),key:'profile' },
							{ label: getLanguage('4000_06'),key:'state',disabled:true  },
							{ label: getLanguage('auto_2083'),key:'isClose' },
						]
						
					OpenselecteTableColumn(function (params) {

						if(params.length<=0) return

						let hideCol=[]
						allcol.filter(itemA => {
							if(params.every(itemB => itemB !== itemA.key)){
								hideCol.push(itemA.key)
							}
						})
						localStorage.setItem('examTableHideColumn',hideCol)
						localStorage.setItem('examTableShowColumn',params)
						initExamTable()
						
					},allcol,'examMgr')
					
				}
			});
		
		$("#addFullExamBtn").click(function() {
			if (!hasRight("2001_OTSmgr_31")   ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				return;
			}
			$(".addModal_cell").val("");
			$("#file-place-name-baseInfo").text("");
			$("#pic-img").hide();
			resetValidator();
			$("#addModal").dialog("open");
		})
		$("#addSimpleExamBtn").click(function() {
			if (!hasRight("2001_OTSmgr_31")   ) {
				OpenMsgDlg("<spring:message code='0000_permission'/>");
				return;
			}
			if(sessionStorage.getItem('examSimpleSession')){
				sessionStorage.removeItem('examSimpleSession')
			}
			sessionStorage.setItem('newexamSimple',1)
			parent.AddItem("trainWeb/ExaminationPageFolder/examinationSimple.jsp",''+getLanguage('y_0100'),false);
		})

		$("#back").click(function() {
			backRoutePath(1);
			
		})
		$("#addExaminationTypeInput").click(function(e) {
			var nodeId = e.target.id || '';
			if(nodeId && nodeId === "addExaminationType-error"){
				return false;
			}
			OpenselectCommonTree(function(data) {
				$("#addExaminationTypeId").val(data["id"]);
				$("#addExaminationType").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 3
			});
		});
		$("#copyExaminationTypeInputWrap").click(function() {
			if (!hasRight("2001_OTSmgr_32")    ) {
			   PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {	           		
	           		if(data["right"] != "true"){
	      					OpenMsgDlg("<spring:message code='0000_permission'/>");
	      					 return false;
	           		}else{
	           			//打开权限设置页面
						OpenselectCommonTree(function(data) {
							$("#copyExaminationTypeId").val(data["id"]);
							$("#copyExaminationType").val(data["name"]);
						}, {
							"url" : "/mainFrame/trainWeb/queryTypeTree",
							"rootid" : 3
						});
	                    return false;
	           		}
	           	},{"id":$(target).attr("rowid"),"type":"forExam"});
			}else{
				OpenselectCommonTree(function(data) {
					$("#copyExaminationTypeId").val(data["id"]);
					$("#copyExaminationType").val(data["name"]);
				}, {
					"url" : "/mainFrame/trainWeb/queryTypeTree",
					"rootid" : 3
				});
			}
		});
		// 图片上传
		$("#editEmployeeDlg_photo").change(function() {
			if(this.files && this.files.length > 0){
        		$("#file-place-name-baseInfo").text(this.files[0].name)
        	}
			showPic(this.value,'editEmployeeDlg_photo','file_path','pic-img')
		})
		
		// 复制考试--图片上传
		$("#editEmployeeDlg_photo_copy").change(function() {
			if(this.files && this.files.length > 0){
        		$("#file-place-name-baseInfo-copy").text(this.files[0].name)
        	}
			showPic(this.value,'editEmployeeDlg_photo_copy','file_path_copy','pic-img-copy')
		})
		
		setJqgridWidthAutoAttr("examination-table", "examination-pager");
		$("#filter").show();
		resizeGirdHeight("examination-table");
		$("#clear").click(function() {
			$(".filter_cell").val("");

			$("#filter_state").val("-1");
			$("#filter_closestate").val("-1");
		});

		$("#query").click(function() {
		 
			examReload();
			 
			 
		});
		examReload();

	})

	function initExamTable() {
		$("#examination-table")
				.cacheGrid(
						{
							url : "selectExamination",
							datatype : 'local',/* local不加载数据 xml/json加载数据 */
							mtype : 'post',
							height : 690 - $("#filter").height()- $("#addFullExamBtn").height(),
							width : getContentWidth() - 100,

							postData : {
								"querycolumn" : JSON.stringify([ 'id','code', "name",
										"type", "number", "creator","createtime", "profile","state",'isClose',"operation","paperId","typeId" ,'filePath','fileUrl',"verssion"]),
								"idcolumn" : "id",
							},
							  sortname: "createtime",
				                sortorder: "desc",
				                
							colNames : [ 'ID', getLanguage('auto_638'), ""+getLanguage("auto_1808")+"", ""+getLanguage("4000_02")+"", ""+getLanguage("auto_2287")+"", ""+getLanguage("4000_04")+"",''+getLanguage('4000_05')+'',""+getLanguage("4000_44")+"",
									""+getLanguage("4000_06")+"",''+getLanguage('auto_2083')+'', ""+getLanguage("4000_07")+"",""+getLanguage("auto_1769")+"" ,""+getLanguage("4000_02")+"id",'filePath','fileUrl',""+getLanguage("auto_2085")+""],
							colModel : [
									{
										name : 'id',
										 
										hidden : true,
										 
										width : 0
									},{
										name : 'code',
										classes: "tomit",width:60
									},
									{
										name : 'name',
										classes: "tomit",
									},
									{
										name : 'type',width:150
									},
									{
										name : 'number',hidden : true, sortable:false,width:60
									},
									{
										name : 'creator',
										sortable:false,
										width:80,
									},
									{
										name : 'createtime',
										formatter : function(cellvalue, options, rowObject) { 
											return timeNumberToDate(cellvalue,true);
										}
									},
									{
										name : 'profile',
										width: 80,
										classes: "tomit"
									},
									{
										name : 'state',sortable:false,width:80
									},	{
										name : 'isClose',
										width : 80
									},
									{
										name : 'operation', 
										title:false, 
										sortable:false,
										width:160,
										classes: "toolTipCell",
										formatter : function(cellvalue, options, rowObject) {
											
											var id = rowObject[0];
 											var adminFunc="onclick=openAdminSet(this)";
											var vessionUp="onclick=vessionOpen(this)";
											var errorFunc="onclick=openMistakeSet(this)";
											var publishOrStop = "onclick=publishOrStop(this)";
											var verssionButton=IsNull(GetRequest()["verssionId"]) ? "<button   type='button' class='btn btn-primary btn-sm '" + vessionUp + " rowName= '" + rowObject[1] + "' rowid= '" + options.rowId + "'>"+getLanguage("auto_2085")+"</button>":"";
											var editBtn = "<div class='btn-group table-btns'> "
													+ "<Button type='button' onclick=\"hrefExminationManagement( '" + id+ "' ) \"" +"class='iconBtn btn-examMgr'><span class='toolTip-top'>"+getLanguage('3000_83')+"</span></Button>"
													+ "<Button type='button' onclick=\"openExaminationViewDlg( '"+id+"')\"" +"class='iconBtn btn-examPreview'><span class='toolTip-top'>"+getLanguage('auto_803')+"</span></Button>"
													
													+ "<button type='button' onclick=\"deleteExmination('" + id + "')\" class='btn btn-primary btn-sm hide'>"+getLanguage('0000_title_del')+"</button>"
													
													// + "<Button  class='iconBtn btn-primary btn-sm' type='button' " + publishOrStop + " rowid= '" + options.rowId + "' >"+ (rowObject[8] == ""+getLanguage("4000_10")+""?""+getLanguage("z_0054")+"":""+getLanguage("auto_2100")+"")+"</Button>"
													+(rowObject[8] == ""+getLanguage("4000_10")+""?"<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
													:"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
												
													+ "<Button type='button' onclick=\"copyExamination('" + id+ "')\" class='iconBtn btn-copy'><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
													+ "<Button type='button' class='iconBtn btn-settings'" + adminFunc + " rowid= '" + options.rowId + "'><span class='toolTip-top'>"+getLanguage("auto_2179")+"</span></Button>"
													+ "<Button type='button' class='iconBtn btn-errorMgr'" + errorFunc + " rowid= '" + options.rowId + "'><span class='toolTip-top'>"+getLanguage("auto_2288")+"</span></Button>"+"</div>"

											return editBtn;
										}
									},{
										name : 'paperId',
										hidden:true
									},{
										name : 'typeId',
										hidden:true
									} ,{
										name : 'filePath',
										width : 150,	
										hidden : true
									},
									{
										name : 'fileUrl',
										width : 150,	
										hidden : true
									},	{
										name : 'verssion',
										width : 150,	
										hidden :true
									}],

							viewrecords : true,
							rowNum : 30,
							rowList : [ 30, 50, 100 ],
							
							sortname : "createtime",
							sortorder : 'desc',
							shrinkToFit: false,
							
							pager : $("#examination-pager"),
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						}, "examination_home_page_management");
		$("#examination-table").jqGrid("hideCol",localStorage.getItem('examTableHideColumn')?.split(','));
		$("#examination-table").jqGrid("showCol",localStorage.getItem('examTableShowColumn')?.split(','));
		setJqgridWidthAutoAttr("examination-table", "examination-pager");
	
	}

	function openAdminSet(target){
		
		if (!hasRight("2001_OTSmgr_32")   ) {
			  PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
	           		
	           		if(data["right"] != "true"){
	      					OpenMsgDlg("<spring:message code='0000_permission'/>");
	      					 return false;
	           		}else{
	           			//打开权限设置页面
	           			openAdminSetDlg(function(data){
	           				
	           			},{"id":$(target).attr("rowid"),"type":"forExam"});
	                    return false;
	           		}
	           	},{"id":$(target).attr("rowid"),"type":"forExam"});
		}

		else
			{
			openAdminSetDlg(function(data){
   				
   			},{"id":$(target).attr("rowid"),"type":"forExam"});
			}
		 
			 
      }
	function openMistakeSet(target){
		 //打开异常设置窗口
		 	if (!hasRight("2001_OTSmgr_32")    ) {
		 		  PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
		 	      		
		 	      		if(data["right"] != "true"){
		 	 					OpenMsgDlg("<spring:message code='0000_permission'/>");
		 	 					 return false;
		 	      		}else{
		 	      			//打开权限设置页面
		 	      			window.top.openMistakeSetDlg(function(data){
		 	      				
		 	      			},{"id":$(target).attr("rowid"),"type":"forExam"});
		 	               return false;
		 	      		}
		 	      	},{"id":$(target).attr("rowid"),"type":"forExam"});
		 	}else{
				window.top.openMistakeSetDlg(function(data){
					
				},{"id":$(target).attr("rowid"),"type":"forExam"});
			}
	 
		 
 }
	function hrefExminationManagement(rowid) {
	    var row=$("#examination-table").jqGrid("getRowData",rowid);
 		var id =row.id;
		var name =row.name;
 		 if (!hasRight("2001_OTSmgr_32")   ) {
			 //是否被设为管理员
			 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
              		
              		if(data["right"] != "true"){
         					 OpenMsgDlg("<spring:message code='0000_permission'/>");
         					 return false;
              		}else{
            			//后端获取考试对象，返回前端作为缓存储存
            			var row=$("#examination-table").jqGrid("getRowData",id);
	           			 var publishState=(row.state == ""+getLanguage("auto_1670")+"" ? 1: 0);
            			
	           			//将考试管理界面iframe加入当前页面并切换
	           			sessionStorage.setItem("examinationId", id);
	
	           			parent.AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id="+id+"&type="+"forexam"+"&pState="+publishState,
	           					name,false);//添加时间戳，使得src变化重新加载iframe
	           			return false;
              		}
              	},{"id":id,"type":"forExam"});
		 }else{
			//后端获取考试对象，返回前端作为缓存储存
			var row=$("#examination-table").jqGrid("getRowData",id);
	        var publishState=(row.state == ""+getLanguage("auto_1670")+"" ? 1: 0);
			//将考试管理界面iframe加入当前页面并切换
			sessionStorage.setItem("examinationId", id);

			parent.AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id="+id+"&type="+"forexam"+"&pState="+publishState,
					name,false);//添加时间戳，使得src变化重新加载iframe
		 }
	}
	function callback(data) {
		if (data["result"] == "success") {
			$("#examination-table").trigger("reloadGrid");
		} else {
			OpenMsgDlg(data["param"]);
		}
	}
	function deleteExmination(id) {
		 if (!hasRight("2001_OTSmgr_34")   ) {
			//是否被设为管理员
			 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
               			var datas=[];
               			datas.push(id);//数组
               			OpenConfirmDlg(""+getLanguage("auto_2289")+"?", function(data) {
               				PostRequest("/mainFrame/trainWeb/forceDelete", callback, {
               					"ids" : JSON.stringify(datas)
               				});
               			}, id);

               		}
               	},{"id":id,"type":"forExam"});
		 }else{
				var datas=[];
				datas.push(id);//数组
				OpenConfirmDlg(""+getLanguage("auto_2289")+"?", function(data) {
					PostRequest("/mainFrame/trainWeb/forceDelete", callback, {
						"ids" : JSON.stringify(datas)
					});
				}, id);
		}
	}
	function publishOrStop(target) {
	 
		 if (!hasRight("2001_OTSmgr_32")   ) {
			 //是否被设为管理员
			 SendRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
               			SendRequest("publishOrStopExamination", function(data) {
               				if (data["result"] == "success") {
               					if(data["param"]=="publish"){
        							target.textContent=""+getLanguage("auto_2100")+"";
        							//修改列表值
        							 $("#examination-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
        						}else{
        							target.textContent=""+getLanguage("z_0054")+""
        							$("#examination-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
        						}
                    			return false;
               				} else {
               					OpenMsgDlg(data["param"]);
               				}
               			}, {
               				"id" : $(target).attr("rowid")
               			});

               		}
               	},{"id":$(target).attr("rowid"),"type":"forExam"});
		 }else{
			 SendRequest("publishOrStopExamination", function(data) {
    				if (data["result"] == "success") {
    					if(data["param"]=="publish"){
							// target.textContent=""+getLanguage("auto_2100")+"";
							//修改列表值
							 $("#examination-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("auto_1670")+"");
							 $("#examination-table").jqGrid('setGridParam', { datatype : 'json' }).trigger('reloadGrid');
							
							}else{
							// target.textContent=""+getLanguage("z_0054")+""
							$("#examination-table").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage("4000_10")+"");
							$("#examination-table").jqGrid('setGridParam', { datatype : 'json' }).trigger('reloadGrid');
								
						}
         			return false;
    				} else {
    					OpenMsgDlg(data["param"]);
    				}
    			}, {
    				"id" : $(target).attr("rowid")
    			});
		 }
	}
	function openExaminationViewDlg(rowid) {
	   var row=$("#examination-table").jqGrid("getRowData",rowid);
		var id=row.id;
		var paperId=row.paperId;
				
		if (!hasRight("2001_OTSmgr_32")   ) {
		 
			 //是否被设为管理员
			 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
			 
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
               			if(IsNull(paperId)){
               				OpenMsgDlg(""+getLanguage("auto_2290")+"");
               				return;
               			}
               			var param = {
               				"id" : paperId,
               				"parentId" :id,
               				"rootId":id,
               				"type":"forexam"
               			};
               			window.top.openExaminationView(param);
            			return false;
               		}
               	},{"id":id,"type":"forExam"});
		 }else{
			 if(IsNull(paperId)){
					OpenMsgDlg(""+getLanguage("auto_2290")+"");
					return;
				}
				var param = {
					"id" : paperId,
					"parentId" :id,
					"rootId":id,
					"type":"forexam"
				};
				window.top.openExaminationView(param);
		 }
		
		
		
		
		
	 
		 
		
	};
	function copyExamination(rowid) {
		
	 var row=$("#examination-table").jqGrid("getRowData",rowid);
	   
		if (!hasRight("2001_OTSmgr_32")   ) {
		 
			 //是否被设为管理员
			 PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
               		
			 
               		if(data["right"] != "true"){
          					 OpenMsgDlg("<spring:message code='0000_permission'/>");
          					 return false;
               		}else{
               			copyOpen(row);
            			return false;
               		}
               	},{"id":row.id,"type":"forExam"});
		 }else{
			 copyOpen(row);
		 }
	};
	function copyOpen(row){
		$(".copyModal_cell").val("");
		$("#pic-img-copy").hide();

		var eId= row.id//考试id
		var eName=row.name;//考试名称
		var eTypeId=row.typeId;//类型id
		var eProfile=row.profile;//备注
		var eTypeName=row.type;//类型名称
		$("#copyId").val(eId);
		$("#copyText").val(eName);
		$("#copyExaminationTypeId").val(eTypeId);
		$("#copyExaminationType").val(eTypeName);
		$("#copyRemark").val(eProfile);
		
		if( !IsNull(row.filePath) && !IsNull(row.fileUrl)){
			$("#pic-img-copy").attr("src",(row.fileUrl));
			$("#pic-img-copy").show();
			$("#file_path_copy").val((row.filePath));
		}else{
			$("#pic-img-copy").hide();
			$("#file_path_copy").val('');
		}
		$("#file-place-name-baseInfo-copy").text("");
		$('#readCheck').attr('checked',false)
		resetValidator();
		$("#copyModal").dialog("open");
	}
	function vessionOpen(target){
		//reload表格，显示版本考试
		AddItem("trainWeb/ExaminationPageFolder/examinationHomePage.jsp?verssionId="+$(target).attr("rowid"),""+getLanguage("auto_2177")+"/"+$(target).attr("rowName"),false);
	}
</script>
<script type="text/javascript">
	//add
	$("#addModal").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 620,
		appendTo : "form",
		title : ""+getLanguage("examinationtask")+"",
		modal : true,
		resizable : true,
		buttons : [ {
			text : "<spring:message code='0000_ok'/>",
			"class" : "btn btn-primary btn-minier",
			click : function() {
				if ($(".filter_needcheck").valid()) {
					
					/* var param = {
						"name" : $("#addText").val(),
						"typeId" : $("#addExaminationTypeId").val(),
						"profile" : $("#addRemark").val(),
					};
					PostRequest("addExamination", function(data) {
						callback(data);
						$("#addModal").dialog("close");
					}, param); */
					
					var file = document.querySelector('#editEmployeeDlg_photo');
					var formData = new FormData();
			        formData.append("fromFile",file.files[0]);
														        
			        formData.append("name",$("#addText").val());
			        formData.append("typeId" , $("#addExaminationTypeId").val());
					formData.append("profile", $("#addRemark").val());
					formData.append("isLevelBank", $("#isLevelBank").val());
					
			        formData.append("token", sGet("token"));
			    	var postParm={
							src:"addExamination",
							data : formData,
							callback:function(data) {
								callback(data);
								$("#addModal").dialog("close");								
							},
							processData: false,                // jQuery不要去处理发送的数据
							contentType: false,                // jQuery不要去设置Content-Type请求头
							
					};
					PostRequestPlugin(postParm);	
				}
			}
		}, {
			text : "<spring:message code='0000_cancle'/>",
			"class" : "btn btn-default btn-minier",
			click : function() {
				$(this).dialog("close");
			}
		} ],
	});
	
	$("#openTrain").click(function( ){openOrCloseTrain(1);});
	$("#closeTrain").click(function( ){openOrCloseTrain(0);});
	
	//copy
	$("#copyModal").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 600,
		appendTo : "form",
		title : ""+getLanguage("examinationtask")+"",
		modal : true,
		resizable : true,
		buttons : [ {
			text : "<spring:message code='0000_ok'/>",
			"class" : "btn btn-primary btn-minier exam_copyBtn",
			click : function() {
				if ($(".filter_needcheck").valid()) {
					ShowLoading()
					$('.exam_copyBtn').attr('disabled',true)
					var file = document.querySelector('#editEmployeeDlg_photo_copy');
					var formData = new FormData();
			        formData.append("fromFile",file.files[0]);
			        formData.append("token", sGet("token"));						        
			        formData.append("id",$("#copyId").val());
			        formData.append("name",$("#copyText").val());
			        formData.append("typeId",$("#copyExaminationTypeId").val());
				    formData.append("profile",$("#copyRemark").val());
					
					if(document.getElementById("readCheck").checked){
						//param["copyMember"]="checked";
						 formData.append("copyMember","checked");
					}
					var url="copyExamination";
					if(document.getElementById("vessionCheck").checked){
						//param["copyMember"]="checked";
						 formData.append("vessionCheck","checked");
					}
					
					var postParm={
						src:"copyExamination",
						data : formData,
						callback: function(data) {
							$('.exam_copyBtn').attr('disabled',false)
							HidenLoading()
							callback(data);
							$("#copyModal").dialog("close");
							
						},
						processData: false,                // jQuery不要去处理发送的数据
						contentType: false,                // jQuery不要去设置Content-Type请求头
							
					};
					PostRequestPlugin(postParm);		
				
					
				}
			}
		}, {
			text : "<spring:message code='0000_cancle'/>",
			"class" : "btn btn-default btn-minier",
			click : function() {
				$(this).dialog("close");
			}
		} ],
	});
	
	 // 增加iframeResizeLoad事件， resize的时候调用
	function iframeResizeLoad() {
		$("#examination-table").setGridWidth(getContentWidth() - 100)
		setJqgridWidthAutoAttr("examination-table", "examination-pager");
		resizeGirdHeight("examination-table");
		$(".ui-jqgrid-hbox table").css("width", "100%")
	}
</script>

<script type="text/javascript" language="javascript">
	$(function () {
		let domNode = $(".examinationHomePageBadyDom")[0]

		window.frameTour = new Shepherd.Tour({
			defaultStepOptions: {
				cancelIcon: {
					enabled: true
				},
				scrollTo: { behavior: 'smooth', block: 'center' },
				popperOptions: { modifiers: [{ name: 'offset', options: { offset: [26, 20] } }] },
			},
			useModalOverlay: true,
			classes: 'shadow-md bg-purple-dark',
			modalContainer: domNode,
			stepsContainer: domNode
		})
	})
</script>
</html>
