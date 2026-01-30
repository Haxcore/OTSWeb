<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
    <table id="degreeTable"></table>
	<div id="degreeTable_nav"></div>
<script type="text/javascript">
	var g_degreeTableIsInit = false;
	function degreeTableIsInit() {
		
		$("#degreeTable").jqGrid(
						{
							//url : '/mainFrame/organizeWeb/queryDegreeAuthParam',
							datatype : 'local',
							mtype : 'post',
							height : 400,
							colNames : [ 'ID', ''+getLanguage('auto_1604')+''],
							colModel : [
							{
								name : 'id',
								width : 60,
								hidden : true,
								editable : true
							},
							{
								name : 'name',
								width : 200
							}],
							viewrecords : true,
							pgbuttons: false,
				            pginput: false,	
							pager : $("#degreeTable_nav"),
							shrinkToFit : false,
							multiselect : true,
							loadComplete : function() {
								var table = this;
								setTimeout(function() {
									updatePagerIcons(table);
								}, 0);
							}
						});
		
		$("#degreeTable").jqGrid('navGrid',"#degreeTable_nav",
				{
					edit : false,
					editicon : 'ace-icon fa fa-pencil blue',
					add : true,
					addicon : 'ace-icon fa fa-plus-circle purple',
					search : false,
					addfunc : function() {
						//打开人员选择窗口
						
						
						 
						
						OpenSelecteMulDep(function(data) {
							console.log("choice")
							
							var naddis=[];//选中的部门id
							 $.each(data, function(i,v){
								 naddis.push(v.id);
							 });
        					
							 var obj = $("#degreeTable").jqGrid('getDataIDs');//表格中已存在的id
							 var allIds=[];
							 $.each(obj, function(i,v){
								 allIds.push($("#degreeTable").getRowData(v).id);
							 });
							
							 
							 
							 for(var i=0; i<allIds.length; i++)
								 {
								 	 var bfind = false;
									 for(var j=0; j<naddis.length; j++)
									 {
										 if(allIds[i]  == naddis[j])
											{
											bfind = true;
											break;
											}
									 }
									 
									 if(!bfind)
										 {
											$("#degreeTable").jqGrid("delRowData",allIds[i]);
										 }
								 
								 }
							 
							 
							var ids=[];
							ids=orderSelarrrow(naddis,allIds);//检查待添加的数据与列表中的数据是否有重复
							if(ids.length>0){
								//OpenMsgDlg(""+getLanguage("auto_1634")+"");
								 //return;
							}
							
							//插入一行
							for(var i=0;i<data.length;i++){
								
								var bfind = false;
								for(var j=0; j<ids.length; ++j)
									{
									
									if(data[i].id == ids[j])
										{
										bfind = true;
										break;
										}
									}
								
								if(!bfind)
									{ 
								var row = {
										"id" : data[i].id,
										'name' : data[i].value
									};
								$("#degreeTable").jqGrid("addRowData", row["id"], row);
									}
							}
							
							
							
							
						},$("#degreeTable").jqGrid('getDataIDs').join(","));
					},
					del : true,
					delfunc : function() {
						var selectids = $("#degreeTable").jqGrid('getGridParam', 'selarrrow');
						if (selectids.length > 0) {
							var len=selectids.length;
							for(var i=0;i<len;i++){
								$("#degreeTable").jqGrid("delRowData",selectids[0]);
							}
						}
					},
					delicon : 'ace-icon fa fa-trash-o red'
				}
		);
		setJqgridWidthAutoAttr("degreeTable", "degreeTable_nav");
	}
	//初始化窗口
	function DialogInit(data) {
		if (!g_degreeTableIsInit) {
			g_degreeTableIsInit = true;
			degreeTableIsInit();
		}
		if (typeof (data) != 'undefined') {
			data = eval(data["data"]);
			var $jqgrid = $("#degreeTable");
			$jqgrid.jqGrid("clearGridData");
			$.each(data, function(i, v) {
				$jqgrid.jqGrid("addRowData", v["id"], v);
			});
		}
	};
	//构造参数传给上层保存到参数中
	function getParamData() {
		var rowdata = [];
		var $jqgrid = $("#degreeTable");
		var ids = $jqgrid.jqGrid('getDataIDs');
		$.each(ids, function(i, v) {
			rowdata.push($jqgrid.jqGrid('getRowData', v));
		});
		return {
			"data" : JSON.stringify(rowdata)
		};
	};
</script>
