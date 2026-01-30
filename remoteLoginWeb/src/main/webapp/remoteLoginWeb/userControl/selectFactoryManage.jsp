<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteFactoryManageDlg" style="display: none">
	<table id="selectFactoryManageTable"></table>
	<div id="selectFactoryManageTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectFactoryManageCallBack = null;
	var g_OpenselecteFactoryManageInner = false;
    function OpenselecteFactoryManageInner(callBack,param) {
        selectFactoryManageCallBack = callBack;
        if (!g_OpenselecteFactoryManageInner) {
        	g_OpenselecteFactoryManageInner = true;
        	$("#selectFactoryManageTable").jqGrid({		        		
        		url : '/mainFrame/Remote/queryRemoteNode?type=2',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 130,
				postData : {
					"querycolumn" : JSON.stringify([ 'id', 'name',
							'code', 'url', 'remark' ]),
					"idcolumn" : "id"
				},
				colNames : [ 'ID', ''+getLanguage('4000_42')+'', ''+getLanguage('4000_43')+'', 'url', ''+getLanguage('4000_44')+'' ],
				colModel : [
				{
					name : 'id',
					width : 60,
					hidden : true,
					sorttype : "int",
					editable : true
				}, {
					name : 'name',
					width : 100
				}, {
					name : 'code',
					width : 100
				}, {
					name : 'url',
					width : 100
				}, {
					name : 'remark',
					width : 100
				} ],
				toolbar : [ true, "top" ],
				viewrecords : true,
				rowNum : 30,
				rowList : [ 30, 50, 100 ],			
				pager : $("#selectFactoryManageTable_nav"),
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});
			$("#selectFactoryManageTable").jqGrid('navGrid',
					"#selectFactoryManageTable_nav", { //navbar options
				      edit :false,
			          del :false,
			          add :false,
			          search : false,			
				  	  refresh : true,
				      refreshicon : 'ace-icon fa fa-refresh green'
					});
			$("#selecteFactoryManageDlg").dialog({
				autoOpen : false,
				width : getContentWidth() - 100,
				title : '<spring:message code="2000_3"/>',
				modal : true,
				appendTo : "form",
				draggable : true,
				resizeable : true,
				using:function(pos){
					console.log(pos);
					var topOffset=$(this).css(pos).offset().top;
					if(topOffset<0){$(this).css("top",pos.top-pos.topOffset);}
				},
				//show: 'fade',
				////hide: 'fade',\
				buttons : [ {
					text : "<spring:message code='0000_ok'/>",
					"class" : "btn btn-primary btn-minier",
					click : function() {
						selectFactoryManageOK();
					}
				}, {
					text : "<spring:message code='0000_cancle'/>",
					"class" : "btn btn-default btn-minier",
					click : function() {
						$(this).dialog("close");
					}
				} ],
				close : function() {
				}
			});
		}
        //$("#selecteFactoryManageDlg").window("center");
		$("#selectFactoryManageTable").jqGrid("clearGridData");
		if (!IsNull(param)) {
			console.log("param"+getLanguage("auto_1636")+"");
			$("#selectFactoryManageTable").jqGrid('appendPostData', param);
		}
		$("#selectFactoryManageTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
		$("#selecteFactoryManageDlg").dialog("open");
		return false;
	}
	function selectFactoryManageOK() {
		var $jqgrid = $("#selectFactoryManageTable");
		
		var ids = $jqgrid.jqGrid('getGridParam', 'selarrrow');//支持多选
		var select=[];
		$.each(ids, function(i,v){		
			select.push(	$jqgrid.jqGrid('getRowData', v));	
		});
		
		if(select.length> 0)
		{
			selectFactoryManageCallBack(select);
		}	
		
		$("#selecteFactoryManageDlg").dialog("close");
	}
</script>
