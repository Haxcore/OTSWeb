<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>

<!-- <script src="https://unpkg.com/axios/dist/axios.min.js"></script> -->
<style type="text/css">
.dialogCenter {
	margin: auto;
	top: 0;
	left: 0;
	right: 0;
	bottom: 0
}
</style>
</head>
<body><form>
	<div id="filter" class="container-fluid  form-horizontal"
		style="margin-top: 10px">
	 
			<div class="row-fluid form-group">
				<div class="row-fluid ">
					<div class="col-md-12">
						<div class="input-group pull-left" style="width: 100%">
							<label class="control-label no-padding-right"><spring:message code="auto_2248"/>: </label>  <input id="selectFilterText"
								type="text" />
							<button  type='button'  class="btn btn-primary" id="select" style="margin-left:10px"><spring:message code="0000_query"/></button>
						</div>
					</div>
				</div>
			</div>
		 
	</div>
	<div class="btn-group" style="width: 100%">
		<button  type='button'  id="addBtn" class="btn btn-primary btn-sm"><spring:message code="3000_101"/></button>
	</div>
	<table id="grid-table"></table>
	<div id="grid-pager"></div>
		<!-- 删除模态框（Modal） -->
		<div id="deleteModal" style="display: none">
			<div id="deleteRowId" ><spring:message code="auto_2249"/>(ESC<spring:message code="auto_2250"/>)</div>
		</div>
		<!-- 修改模态框（Modal） -->
		<div id="updateModal" style="display: none">
			<div id="updateRowId" class="modal-body">
				<form method="post" enctype="multipart/form-data" id="form2">
					<div class="form-group">
						<label><spring:message code="auto_2251"/></label> <input type="text" id="updateText" class="form-control input_cell update-need-check required" />
					</div>
					<div class="form-group">
						<label><spring:message code="auto_2252"/> </label>
						<input type="text" class="form-control input_cell update-need-check required" id="updateCoursewareType"></input>
						<input type="hidden" class="form-control input_cell update-need-check required" id="updateCoursewareTypeId"></input>	
					</div>
					<div class="form-group">
						<label><spring:message code="auto_2253"/></label> 
						<div class="col-md-12">
								<input disabled="disabled" type="file" id="updateFile" class="input_cell col-md-8" for="form-input-readonly">	
								<span class="help-inline col-md-4">
									<label class="middle">
										<input class="ace" type="checkbox" id="id-disable-check" />
										<span class="lbl"> <spring:message code="auto_2254"/>!</span>
									</label>
								</span>
						</div>
					</div>
					
					<br>
				</form>
			</div>
		</div>
		<!-- /.modal -->
		<!-- 上传文件模态框（Modal） -->
		<div id="addModal" style="display: none">
			<div id="addRowId" class="modal-body">	
				<form method="post" enctype="multipart/form-data" id="form1">
					<div class="form-group">
						<label><spring:message code="auto_2251"/></label> <input type="text" id="filter_name" class="form-control input_cell input-need-check required" />
					</div>
					<div class="form-group">
						<label><spring:message code="auto_2252"/> </label>
						<input placeholder="<spring:message code='0000_clickselect'/>" readonly type="text" class="form-control input_cell input-need-check required" id="addCoursewareType"></input>
						<input type="hidden" class="form-control" id="addCoursewareTypeId"></input>	
					</div>
					<label><spring:message code="auto_2253"/></label> <input type="file" id="addFile" class="input_cell">
					<br>
				</form>
			</div>
		</div>
		<!-- /.modal -->
		
		<%@ include file="../commonResource/jsp/head.jsp"%>
	</form>
	<script type="text/javascript">
	//update
	$("#updateModal").dialog({
		closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 600,
		appendTo:"form",
		modal : true,
		resizable : true,
		buttons : [
				{
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						if (!$(".update-need-check").valid()) {
							return;
						}
						var selectid = $("#updateRowId").val();
						//保存
						var file = document.querySelector('#updateFile');
						var formData = new FormData();
						if(file.hasAttribute('disabled')){
							 formData.append("fromFile",null);
						}else{
							 formData.append("fromFile",file.files[0]);
						}
						formData.append("token", sGet("token"));
				        formData.append("name",$("#updateText").val());
				        formData.append("id",selectid);
				        formData.append("typeId",$("#updateCoursewareTypeId").val());
				        console.log(formData);
				        
				    	var postParm={
								src:"/mainFrame/trainWeb/updateCourseware",
								data: formData,
								callback:function(data) {
									callback(data,"#updateModal");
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
	});
	//add
	$("#addModal").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			appendTo:"form",
			title:""+getLanguage("auto_1681")+"",
			resizable : true,
			buttons : [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							if (!$(".input-need-check").valid()) {
								return;
							}
							var file = document.querySelector('#addFile');
							var formData = new FormData();
					        formData.append("fromFile",file.files[0]);
					        formData.append("name",$("#filter_name").val());
					        formData.append("typeId",$("#addCoursewareTypeId").val());
					        console.log(formData);
					        formData.append("token", sGet("token"));
					    	var postParm={
									src:"/mainFrame/trainWeb/addCourseware",
									data : formData,
									callback:function(data) {
										callback(data,"#addModal");
									},
									processData: false,                // jQuery不要去处理发送的数据
									contentType: false,  
									
							};
							PostRequestPlugin(postParm);	
					        
					
					     /*    PostRequest("addCourseware", function(data){
								callback(data,"#addModal");	
							}, formData); */
						}
					},
					{
						text : "<spring:message code='0000_cancle'/>",
						"class" : "btn btn-default btn-minier",
						click : function() {
							$(this).dialog("close");
						}
					} ],
		});

		$("#deleteModal").dialog({
			closeText : ""+getLanguage("0000_close")+"",
			autoOpen : false,
			width : 600,
			modal : true,
			appendTo:"form",
			resizable : true,
			buttons : [
					{
						text : "<spring:message code='0000_ok'/>",
						"class" : "btn btn-primary btn-minier",
						click : function() {
							var selectid = $("#deleteRowId").val();
							var param = {
									"id" : selectid,
							};
							//删除
							PostRequest("/mainFrame/trainWeb/deleteCourseware", function(data){
										callback(data,"#deleteModal");	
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
		});
		$("#addCoursewareType").click(function(){
			OpenselectCommonTree(function(data){
				$("#addCoursewareTypeId").val(data["id"]);
				$("#addCoursewareType").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 6
			});
			return false;
		})
		$("#updateCoursewareType").click(function(){
			OpenselectCommonTree(function(data){
				$("#updateCoursewareTypeId").val(data["id"]);
				$("#updateCoursewareType").val(data["name"]);
			}, {
				"url" : "/mainFrame/trainWeb/queryTypeTree",
				"rootid" : 6
			});return false;
		})
	</script>
	<script type="text/javascript">
		$("#grid-table").jqGrid(
						{
							url : "selectCourseware",
							datatype : 'json',/* local不加载数据 xml/json加载数据 */
							mtype : 'post',
							width : getClientWidth()-100,
						 
							postData : {
								"querycolumn" : JSON.stringify([ 'id', "name",
										"type","typeId","uploader", "uploadTime" ]),
								"idcolumn" : "id",
							},
							colNames : [ 'ID',""+getLanguage("auto_2248")+"",""+getLanguage("auto_2255")+"",""+getLanguage("auto_1681")+"ID"," "+getLanguage("auto_2256")+"",""+getLanguage("auto_2257")+"",""+getLanguage("4000_07")+"" ],
							colModel : [
									{
										name : 'id',
										index : "id",
										hidden : true,
										sortType : "int",
										width : 0
									},
									{
										name : 'name',
									},
									{
										name : 'type',
									},
									{
										name : 'typeId',
										hidden : true,
									},
									{
										name : 'uploader',
									},
									{
										name : 'uploadTime',
									},
									{
										name:"operation"}],
						 
							viewrecords : true,
							rowNum : 30,
							rowList : [ 30, 50, 100 ],			
							pager : $("#grid-pager"),
							multiselect : false,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							},
							gridComplete : function() { // 第二步：数据加载完成后 添加操作按钮  
						            var ids = jQuery("#grid-table").jqGrid('getDataIDs'); //获取表格的所有列
						            for (var i = 0; i < ids.length; i++) {
						                var id = ids[i];
						                var nameText=$("#grid-table").jqGrid("getRowData",ids[i])["name"];
						                var type=$("#grid-table").jqGrid("getRowData",ids[i])["type"];
						                var typeId=$("#grid-table").jqGrid("getRowData",ids[i])["typeId"];
						                var editBtn = "<div class='btnBox'> "
						                                + "<button type='button' class='btn btn-primary btn-sm'  onclick=\"setUpdateValue('" + id + "','" + nameText + "','" + type +"','" + typeId + "')\" data-target='#updateModal'>"+getLanguage("3000_45")+"</button>"  //\后面双引号与单引号要分开
						                                + "<button type='button' class='btn btn-normal btn-sm'   onclick=\"setDeleteValue('" + id + "')\" data-target='#deleteModal'>"+getLanguage("0000_title_del")+"</button></div>"

						                jQuery("#grid-table").jqGrid('setRowData',ids[i], {operation : editBtn}); //给每一列添加操作按钮
						                }//end for (var i = 0; i < ids.length; i++)
								 
						        }
						});
		setJqgridWidthAutoAttr("grid-table", "grid-pager");
		resizeGirdHeight("grid-table",140);
		
		//返回处理函数
		function callback(data,target){
			if(data["result"]=="success")
			{
				$("#grid-table").trigger("reloadGrid");
				$(".input_cell").val(null);
				$(target).dialog("close");
			}else{
				OpenMsgDlg(data["result"]);
			}
		}
		//向模态框传值
		function setDeleteValue(id){
			 if (!hasRight("2001_OTSmgr_50")    ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			$("#deleteRowId").val(id);
			$("#deleteModal").dialog("open");
		}
		//向修改模态框传值
		function setUpdateValue(id,name,type,typeId){
			 if (!hasRight("2001_OTSmgr_49")     ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			
			$("#updateRowId").val(id);
			$("#updateText").val(name);
			$("#updateCoursewareType").val(type);
			$("#updateCoursewareTypeId").val(typeId);
			$("#updateModal").dialog("open");
		}
		$("#addBtn").click(function(){
			 if (!hasRight("2001_OTSmgr_48")     ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			//添加窗口
			$("#addModal").dialog("open");
			return false;
		})
		$("#select").click(function(){
			//模糊搜索
			$("#grid-table").jqGrid('setGridParam', {
				datatype : 'json',
				postData:{"name":$("#selectFilterText").val()}
			}).trigger('reloadGrid');
			return false;
		});
		$('#id-disable-check').on('click', function() {
			var inp = $('#updateFile').get(0);
			if(inp.hasAttribute('disabled')) {
				inp.setAttribute('readonly' , 'true');
				inp.removeAttribute('disabled');
			}
			else {
				inp.setAttribute('disabled' , 'disabled');
				inp.removeAttribute('readonly');
			}
			return true;
		});
		$(window).resize(function() {
			$(window).unbind("onresize");
			 
			$(window).bind("onresize", this);
		});
	</script>
	<script type="text/javascript">
		function uplodeReport() {
			$("#form1").ajaxSubmit(function(message) {
				filePath = message["filePath"];
			})
			console.log("submitIMG");
			return false;
		};
	</script>
	
</body>
</html>
