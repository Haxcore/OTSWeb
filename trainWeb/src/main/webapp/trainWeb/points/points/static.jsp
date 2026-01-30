<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
<style>
.rownav{
	margin: 30px 10px 30px 10px;
    border: 1px solid #EBEEF5;
	display: flex;
    align-items: center;
    height: 100px;
}
.el-col-6{
	display: flex;
	flex-direction: column;
	align-items: center;
	width: 25%;
    border-right: 1px solid #EBEEF5;
}
.col_label{
	line-height: 18px;
    color: #606266;
    font-size: 14px;
    margin-bottom: 12px;
}
.el-col-6:hover{
	cursor: pointer;
	text-decoration: underline;
}
.col_num{
	font-weight: 500;
    font-size: 24px;
    color: #303133;
}
</style>
</head>
<body>
	<form class="baseInfoPage">
	<%@ include file="../../../commonResource/jsp/head.jsp"%>

        <div class="rownav">
			<div class="el-col el-col-6">
				<div class="col_label"><spring:message code="auto_2197"/></div>
				<div class="col_num" id="memberNum"></div>
			</div>
			<div class="el-col el-col-6">
				<div class="col_label"><spring:message code="y_0123"/></div>
				<div class="col_num" id="rulesNum"></div>
			</div>
			<div class="el-col el-col-6"></div>
			<div class="el-col el-col-6"></div>
		</div>
		<table id="memberStatic"></table>
		<div id="memberStatic_pager"></div>
	</form>

<script type="text/javascript">

	var parentId = ''
	$(function() {
		
		parentId = GetRequest()["id"];

		//初始化加载数据
		PostRequest("/mainFrame/trainWeb/creditPoint/getGeneral",function(data){

			$("#memberNum").html(data.studentNum);
			$("#rulesNum").html(data.creditPointNum);

			$("#memberStatic").jqGrid({ //学生统计表格
				url : "/mainFrame/trainWeb/creditPoint/getStudentStatistic",
				datatype : 'json',
				mtype : 'post',
				jsonReader: {
					root: function (obj) {  
						return obj.data;
					},
					id: 'id'  
				},
				postData : {
					"idcolumn" : "id",
					"id" : parentId
				},
				colNames : [ 'ID',""+getLanguage("auto_2201")+"",getLanguage("z_0555"),getLanguage("y_0148"),getLanguage("y_0149"),''+getLanguage('z_0477'),getLanguage('y_0150'),],
				colModel : [
						{
							name : 'id',
							index : "id",
							hidden : true,
							sortType : "int", 
							width : 0
						},{
							name:'name',
							editable:true,  
							sortable: false,
						},{
							name:'department',
							editable:true,  
							sortable: false,
						},{
							name:'acquireScore',
							editable:true,  
							sortable: false,
						},{
							name:'currentScore',
							editable:true,  
							sortable: false,
						},{
							name:'status',
							editable:true,  
							sortable: false,
						},{
							name:'completeNum',
							editable:true,  
							sortable: false,
						},
						// {
						// 	name:'oper',
						// 	formatter: function (cellvalue, options, rowObject) {

						// 		var Fun = "onclick=openStudentDetail(this)";
						// 		return '<div class="btn-group" >' 
						// 			+ "<button " 
						// 			+ "type='button' class='btn btn-primary btn-sm "  + "'  " 
						// 			+ Fun 
						// 			+ " rowid= '" 
						// 			+ options.rowId 
						// 			+ "' >"+getLanguage('auto_655')+"</button>"
						// 			+ "</div>"
						// 			;
						// 	}
						// }
					],
				viewrecords : true,
				pager : $("#memberStatic_pager"),
				rowNum : 30,
				rowList : [ 30, 50, 100 ],
				loadComplete: function() {
				}
			});
			$("#memberStatic").jqGrid('navGrid', "#memberStatic_pager",{
				edit :false,
				add : false,
				search : false,
				del : false,
				refresh : true,
				refreshicon : 'ace-icon fa fa-refresh green'
			});
			
			setJqgridWidthAutoAttr("memberStatic", "memberStatic_pager");
			resizeGirdHeight("memberStatic");
			reloadGrid()
		},{"id":parentId})
	
	})

	function reloadGrid(params) {
		let param  = {
            id:parentId
        }
        $('#memberStatic').jqGrid("clearGridData");
        $("#memberStatic").jqGrid('appendPostData', param);
        $("#memberStatic").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
	}
</script>
</body>
</html>
