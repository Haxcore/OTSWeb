<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../../commonResource/jsp/head.jsp"%>
</head>
<body>
    <div id="filter" class="container-fluid  form-horizontal"
		style="margin-top: 10px">
		<div class="row-fluid form-group">
			<div class="row-fluid ">
				<div class="col-md-10">
					<div class="input-group pull-left" style="width: 100%">
						<label class="control-label no-padding-right"><spring:message code="auto_2339"/>: </label> <input id="selectFilterText"
							type="text" />
						<button  type='button' class="btn btn-primary" id="select" style="margin-left:10px"><spring:message code="0000_query"/></button>
						<div>
							<add-Courseware-dialog></add-Courseware-dialog>
						</div>
					</div>
				</div>
				<div class="col-md-2">
					<div class="pull-right" style="width: 100%">
						<button  type='button' data-toggle="modal" data-target="#addModal" class="btn btn-primary"><spring:message code="auto_2340"/></button>
					</div>
				</div>
			</div>
		</div>
	</div>
	<div>
		<table id="trainSpace-table"></table>
		<div id="trainSpace-pager"></div>
	</div>
				<!-- 删除模态框（Modal） -->
		<div  class="modal fade" id="deleteModal" tabindex="-1" role="dialog"
			aria-labelledby="deleteModalLabel" aria-hidden="true">
			<div class="modal-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="close" data-dismiss="modal"
							aria-hidden="true">×</button>
						<h4 class="modal-title" id="deleteModalLabel"><spring:message code="auto_2341"/></h4>
					</div>
					<div id="deleteRowId" class="modal-body"><spring:message code="auto_2249"/>(ESC<spring:message code="auto_2250"/>)</div>
					<div class="modal-footer">
						<button type="button" class="btn btn-default"
							data-dismiss="modal"><spring:message code="0000_close"/></button>
						<button type="button" id="delete" class="btn btn-primary"><spring:message code="0000_ok"/></button>
					</div>
				</div>
				<!-- /.modal-content -->
			</div>
			<!-- /.modal-dialog -->
		</div>
		<!-- /.modal -->
		<!-- 增加模态框（Modal） -->
		<div class="modal fade" id="addModal" tabindex="-1" role="dialog"
			aria-labelledby="addModalLabel" aria-hidden="true">
			<div class="modal-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="close" data-dismiss="modal"
							aria-hidden="true">×</button>
						<h4 class="modal-title" id="addModalLabel"><spring:message code="3000_110"/></h4>
					</div>
						<div class="modal-body">
							<div class="form-group">
								<label><spring:message code="auto_2340"/>: </label>
								<input id="addText" class="form-control"></input>
							</div>
							<div class="form-group">
								<label><spring:message code="auto_2338"/>: </label>
								<input id="addRemark" class="form-control"></input>
							</div>
						</div>
					<div class="modal-footer">
						<button type="button" class="btn btn-default"
							data-dismiss="modal"><spring:message code="0000_close"/></button>
						<button type="button" id="add" class="btn btn-primary"><spring:message code="0000_ok"/></button>
					</div>
				</div>
				<!-- /.modal-content -->
			</div>
			<!-- /.modal-dialog -->
		</div>
		<!-- /.modal -->
		<!-- 修改模态框（Modal） -->
		<div class="modal fade" id="updateModal" tabindex="-1" role="dialog"
			aria-labelledby="updateModalLabel" aria-hidden="true">
			<div class="modal-dialog">
				<div class="modal-content">
					<div class="modal-header">
						<button type="button" class="close" data-dismiss="modal"
							aria-hidden="true">×</button>
						<h4 class="modal-title" id="updateModalLabel"><spring:message code="auto_2342"/></h4>
					</div>
					<div id="updateRowId" class="modal-body">
						<form class="">
							<div class="form-group">
								<label><spring:message code="auto_2343"/> </label>
								<input type="text" class="form-control" id="updateText"></input>	
							</div>
							<div class="form-group">
								<label><spring:message code="auto_1600"/> </label>
								<input type="text" class="form-control" id="updateRemark"></input>	
							</div>
						
						</form>	
					</div>
					<div class="modal-footer">
						<button type="button" class="btn btn-default"
							data-dismiss="modal"><spring:message code="0000_close"/></button>
						<button type="button" id="update" class="btn btn-primary"><spring:message code="0000_ok"/></button>
					</div>
				</div>
				<!-- /.modal-content -->
			</div>
			<!-- /.modal-dialog -->
		</div>
		<!-- /.modal -->
</body>
<script type="text/javascript">
$("#trainSpace-table").jqGrid(
		{
			url : "selectTrainSpace",
			datatype : 'json',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			autowidth : true,
			loadui : "Disable",//禁止loading
			height : $(window).height() - $("#filter").height()
					- 118,
			postData : {
				"querycolumn" : JSON.stringify([ 'id', "name",
						 "remark" ]),
				"idcolumn" : "id",
			},
			colNames : [ 'ID',""+getLanguage("auto_2344")+"",""+getLanguage("4000_44")+"",""+getLanguage("4000_07")+""],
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
						name : 'remark',
					},{
						name: 'operation'
					}],
			beforeSelectRow : function(rowid, e) {
				var $myGrid = $(this), i = $.jgrid
						.getCellIndex($(e.target).closest('td')[0]), cm = $myGrid
						.jqGrid('getGridParam', 'colModel');
				return (cm[i].name === 'cb');
			},
			viewrecords : true,
			rowNum : 30,
			rowList : [ 30, 50, 100 ],			
			pager : $("#trainSpace-pager"),
			multiselect : false,
			loadComplete : function() {
				var table = this;
				setTimeout(function() {
					updatePagerIcons(table);
				}, 0);
			},
			gridComplete : function() { // 第二步：数据加载完成后 添加操作按钮  
	            var ids = $("#trainSpace-table").jqGrid('getDataIDs'); //获取表格的所有列
	           
	            for (var i = 0; i < ids.length; i++) {
	                var id = ids[i];
	                var nameText=$("#trainSpace-table").jqGrid("getRowData",ids[i])["name"];
	                var remarkText=$("#trainSpace-table").jqGrid("getRowData",ids[i])["remark"];
	                var editBtn = "<div class='btnBox'> "
	                                + "<button type='button' class='btn btn-link'  data-toggle='modal' onclick=\"setUpdateValue('" + id + "','" + nameText + "','" + remarkText + "')\" data-target='#updateModal'>"+getLanguage("3000_45")+"</button>"  //\后面双引号与单引号要分开
	                                + "<button type='button' class='btn btn-link' data-toggle='modal' onclick=\"setDeleteValue('" + id + "')\" data-target='#deleteModal'>"+getLanguage("0000_title_del")+"</button></div>"

	                $("#trainSpace-table").jqGrid('setRowData',ids[i], {operation : editBtn}); //给每一列添加操作按钮
	                }//end for (var i = 0; i < ids.length; i++)
	        }
		});
		//返回处理函数
		function callback(data){
			$("#trainSpace-table").trigger("reloadGrid");
			alert(data["result"]);
		}
		//向模态框传值
		function setDeleteValue(id){
			$("#deleteRowId").val(id);
		}
		//向修改模态框传值
		function setUpdateValue(id,text,remark){
			$("#updateRowId").val(id);
			$("#updateText").val(text);
			$("#updateRemark").val(remark);
		}
		$("#delete").click(function(){
			var selectid =$("#deleteRowId").val();
			console.log(selectid);
			PostRequest("deleteTrainSpace", callback, {"id":selectid}); 
			$("#deleteModal").modal("hide");
		})
		$("#update").click(function(){
			var selectid =$("#updateRowId").val();
			PostRequest("updateTrainSpace", callback, {"id":selectid,"name":$("#updateText").val(),"remarks":$("#updateRemark").val()}); 
			$("#updateModal").modal("hide");
		})
		$("#add").click(function(){
			//保存
			PostRequest("addTrainSpace",  callback, {"name":$("#addText").val(),"remarks":$("#addRemark").val()}); 
			$("#addModal").modal("hide");
		})
		$("#select").click(function(){
			//模糊搜索
			//PostRequest("selectTrainSpace",  callback, {"name":$("#selectFilterText").val()}); 
			$("#trainSpace-table").jqGrid('setGridParam', {
				datatype : 'json',
				postData:{"name":$("#selectFilterText").val()}
			}).trigger('reloadGrid');
		})
</script>
<script>//vue
		new Vue({
			el : '#addBtn',
			data : {
			save : function() {
				//添加培训机构
				PostRequest("addTrainSpace", function(){
					$("#addModal").modal("hide");
				}, {"name":""+getLanguage("auto_2345")+""}); 
			},
			},
		})
</script>
</html>
