<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Insert title here</title>
    <style>
       [v-cloak] {/* vue自动忽略自定义属性选择器 */
           display: none;
       }
       .ui-jqgrid .ui-jqgrid-btable{
            border-left-width: 0px;
       }
       html .ui-jqgrid .ui-jqgrid-btable{
       	border-left: none;
       }
   </style>
</head>
<body>
<form>
 	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<table id="taskStatistic-table">
	
	</table>	
	
	<div id="taskStatistic-pager">
	
	</div>
</form>					
</body>

<script type="text/javascript">

function reload(){
	$("#taskStatistic-table").jqGrid('clearGridData');
	$("#taskStatistic-table").jqGrid('setGridParam', {
		datatype : 'json'
	}).trigger('reloadGrid');
}
$(function(){
		$("#taskStatistic-table").jqGrid({ //任务统计表格
			url : "/mainFrame/trainWeb/queryQuestionnaireCount?id="+GetRequest()["id"]+"&type="+GetRequest()["type"],
			datatype : 'json',/* local不加载数据 xml/json加载数据 */
			mtype : 'post',
			width : getClientWidth()-100,
			height:getClientHeight()/1.7,
			postData : {
				"querycolumn" : JSON.stringify([ 'id','title','item','process','aigo',"count"]),
				"idcolumn" : "id" 
			},
			 grouping: true,  
             groupingView:
             {
                 groupField: ['title'],
                 groupColumnShow: [false]
             },
             shrinkToFit: true,
             autowidth: false,
             forceFit: true,
			colNames : [ 'ID',''+getLanguage('auto_964')+'',''+getLanguage('4000_20')+'',""+getLanguage("auto_2378")+"",''+getLanguage('auto_2379')+'%',''+getLanguage('auto_2380')+'' ],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},{
						name:"title",
					},{
						name:"item",
					},{
						name:"process",
						formatter : function(cellvalue,options, rowObject) {
	
							var process=cellvalue+'%';
							
							return	'<div class="el-progress is-success el-popover__reference"><div class="el-progress-bar"><div class="el-progress-bar__outer" style="height: 12px;"><div class="el-progress-bar__inner el-progress-bar__third" style="width:'+process+'"></div></div></div></div>';
							
							}
						
					},{
						name:"aigo",
					},{
						name:"count",
					} ],
			viewrecords : true,
			 
			pager : $("#taskStatistic-pager"),
			rowNum : 30,
			rowList : [ 30, 50, 100 ],
			loadComplete : function() {
				console.error(""+getLanguage("auto_2381")+"-------");
				$("#taskStatistic-table").setGridWidth($("body").width())
			}
		});
		
		$("#taskStatistic-table").jqGrid(
				'navGrid',
				"#taskStatistic-pager",
				{ //navbar options
					edit :false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : false,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					editfunc : function() { 
					},
					addfunc : function() { 
				
					},
					del : false,
					delfunc : function() { 
					},
					delicon : 'ace-icon fa fa-trash-o red',
					refresh : true,
					refreshicon : 'ace-icon fa fa-refresh green'
				});
		
		parent.resizePage5frame();		
});
</script>
</html>
