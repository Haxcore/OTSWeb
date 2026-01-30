<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<%@ include file="../commonResource/jsp/head.jsp"%>
<style>
	.btnBox .btn{
		margin-right: 5px;
	}
</style>
</head>
<body style="overflow-x: hidden">
    <div id="filter" class="container-fluid  form-horizontal" >
		<form >
			<div class="row-fluid form-group" style="padding:10px 0">
				<div class="row-fluid ">
					<div class="col-md-12">
						<div class="input-group pull-left" style="width: 100%">
							<label class="control-label no-padding-right"><spring:message code="4000_16"/>: </label> 
							<input id="selectFilterText" type="text" class="filter" />
							<button  type='button' class="btn btn-primary" id="select" style="margin-left:10px"><spring:message code="0000_query"/></button>
							<button type='button' class="btn btn-default " id="clear">
								<spring:message code="0000_clear" />
							</button>
						</div>
					</div>
				</div>
			</div>
		</form>
	</div>
	<div class="btn-group" style="width: 100%">
		<button  type='button'  id="addBtn" class="btn btn-primary btn-sm"><spring:message code="3000_107"/></button>
	</div>
	<div>
		<table id="trainInstitution-table"></table>
		<div id="trainInstitution-pager"></div>
	</div>
	<!-- 删除模态框（Modal） -->
	<div id="deleteModal" style="display: none">
		<div id="deleteRowId" ><spring:message code="auto_2249"/>(ESC<spring:message code="auto_2250"/>)</div>
	</div>
</body>
<script type="text/javascript">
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
						PostRequest("deleteTrainInstitution", function(data){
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

</script>
<script type="text/javascript">
	$("#trainInstitution-table").jqGrid({
		url : "selectTrainInstitution",
		datatype : 'json',/* local不加载数据 xml/json加载数据 */
		mtype : 'post',
		autowidth : true,
	
		height : $(window).height() - $("#filter").height()
				- 118,
		postData : {
			"querycolumn" : JSON.stringify([ 'id', "name",
					"remark"]),
			"idcolumn" : "id",
		},
		colNames : [ 'ID',""+getLanguage("4000_16")+"",""+getLanguage("4000_44")+"" ,""+getLanguage("4000_07")+""],
		colModel : [
				{
					name : 'id',
					index : "id",
					hidden : true,
					sortType : "int",
					width : 0
				},
				{
					name : 'name',width:400
				},
				{
					name : 'remark', width:400
				},{
					name:"operation",width:200,title:false
				}],
		beforeSelectRow : function(rowid, e) {
			
		},
		onSelectRow : function(rowID) {
			console.log(rowID);
		},
		//rownumbers:true,
		viewrecords : true,
		rowNum : 30,
		rowList : [ 30, 50, 100 ],			
		pager : $("#trainInstitution-pager"),
		multiselect : false,
		gridComplete : function() { // 第二步：数据加载完成后 添加操作按钮  
	            var ids = jQuery("#trainInstitution-table").jqGrid('getDataIDs'); //获取表格的所有列
	            for (var i = 0; i < ids.length; i++) {
	                var id = ids[i];
	                var nameText=$("#trainInstitution-table").jqGrid("getRowData",ids[i])["name"];
	                var remarkText=$("#trainInstitution-table").jqGrid("getRowData",ids[i])["remark"];
	                var editBtn = "<div class='btnBox'> "
	                                + "<button type='button' class='btn btn-primary'  onclick=\"setUpdateValue('" + id + "','" + nameText + "','" + remarkText + "')\" data-target='#updateModal'>"+getLanguage("3000_45")+"</button>"  //\后面双引号与单引号要分开
	                                + "<button type='button' class='btn btn-normal'  onclick=\"setDeleteValue('" + id + "')\" data-target='#deleteModal'>"+getLanguage("0000_title_del")+"</button></div>"

	                jQuery("#trainInstitution-table").jqGrid('setRowData',ids[i], {operation : editBtn}); //给每一列添加操作按钮
	                }//end for (var i = 0; i < ids.length; i++)
	        }
	});

	$("#trainInstitution-table").jqGrid('navGrid',"#trainInstitution-pager",{
			edit : false,
			del :false,
			add : false,
			search : false,
			delicon : 'ace-icon fa fa-trash-o red',
			refresh : true,
			refreshicon : 'ace-icon fa fa-refresh green'
		});
		
	setJqgridWidthAutoAttr("trainInstitution-table", "trainInstitution-pager");
	resizeGirdHeight("trainInstitution-table",140);

		//返回处理函数
		function callback(data,target){
			if(data["result"]=="success")
			{
				$(target).dialog("close");
				$("#trainInstitution-table").jqGrid('setGridParam', {
					datatype : 'json',
					'page':1
				}).trigger('reloadGrid');
				/* $("#trainInstitution-table").trigger("reloadGrid"); */
				$(".input_cell").val(null);
			}else{
				OpenMsgDlg(data["result"]);
			}
		}
		//向模态框传值
		function setDeleteValue(id){
			 if (!hasRight("2001_OTSmgr_56") ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			$("#deleteRowId").val(id);
		    OpenConfirmDlg(""+getLanguage("auto_1994")+"", function(){
				 
		    	var selectid = $("#deleteRowId").val();
				var param = {
						"id" : selectid,
				};
				//删除
				PostRequest("deleteTrainInstitution", function(data){
							callback(data,"#deleteModal");	
				}, param);
			});
			//$("#deleteModal").dialog("open");
		}
		//向修改模态框传值
		function setUpdateValue(id,text,remark){
			 if (!hasRight("2001_OTSmgr_55")    ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			OpenAddOrEditTrainInstu(function () {
				$("#select").click()
			}, {id,text,remark,type:'trainInstitution'});
		}
		$("#addBtn").click(function(){
			 if (!hasRight("2001_OTSmgr_54")     ) {
				 OpenMsgDlg("<spring:message code='0000_permission'/>");
				 return;
			 }
			//弹出机构选择窗口
			OpenAddOrEditTrainInstu(function () {
				$("#select").click()
			}, {type:'trainInstitution'});
		})
		$("#select").click(function(){
			//模糊搜索
			$("#trainInstitution-table").jqGrid('setGridParam', {
				datatype : 'json',
				postData:{"name":$("#selectFilterText").val()}
			}).trigger('reloadGrid');
		})
		$("#clear").click(function(){
			//清空
			$(".filter").val("");
		})
</script>
</html>
