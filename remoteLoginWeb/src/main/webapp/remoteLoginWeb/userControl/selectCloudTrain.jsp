<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<div id="selecteCloudTrainDlg" style="display: none">
	<table id="selectCloudTrainTable"></table>
	<div id="selectCloudTrainTable_nav"></div>
</div>
<script type="text/javascript" language="javascript">
    var selectCloudTrainCallBack = null;
	var g_OpenselecteCloudTrainInner = false;
    function OpenselecteCloudTrainInner(callBack,param) {
        selectCloudTrainCallBack = callBack;
        if (!g_OpenselecteCloudTrainInner) {
        	g_OpenselecteCloudTrainInner = true;
        	$("#selectCloudTrainTable").jqGrid({		        		
        		url : '/mainFrame/Remote/queryRemoteNode?type=1',
				datatype : 'local',
				mtype : 'post',
				height : 250,
				width : getContentWidth() - 30,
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
				pager : $("#selectCloudTrainTable_nav"),// grid-pager
				multiselect : true,
				loadComplete : function() {
					var table = this;
					setTimeout(function() {
						updatePagerIcons(table);
					}, 0);
				}
			});
        	/* $("#selectCloudTrainTable").jqGrid(//似乎不在这里设置的
					'navGrid',
				"#selectCloudTrainTable",//	"#grid-pager",
					{ //navbar options
						edit :false,
						del :false,
						add :false,
						search : false,
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					}
					); */
			$("#selectCloudTrainTable").jqGrid('navGrid',
					"#selectCloudTrainTable_nav", { //navbar options
				        edit :false,
				        del :false,
				        add :false,
				        search : false,			
						refresh : true,
						refreshicon : 'ace-icon fa fa-refresh green'
					});
			$("#selecteCloudTrainDlg").dialog({
				autoOpen : false,
				width : 800,
				title : '<spring:message code="2000_1"/>',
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
						selectCloudTrainOK();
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
        //$("#selecteCloudTrainDlg").window("center");
		$("#selectCloudTrainTable").jqGrid("clearGridData");
		if (!IsNull(param)) {
			console.log("param"+getLanguage("auto_1636")+"");
			$("#selectCloudTrainTable").jqGrid('appendPostData', param);
		}
		$("#selectCloudTrainTable").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');
		$("#selecteCloudTrainDlg").dialog("open");
		return false;
	}
	function selectCloudTrainOK() {
		var $jqgrid = $("#selectCloudTrainTable");
		var ids = $jqgrid.jqGrid('getGridParam', 'selarrrow');//支持多选
		var select=[];
		$.each(ids, function(i,v){		
			select.push(	$jqgrid.jqGrid('getRowData', v));	
		});
		
		if(select.length> 0)
		{
			selectCloudTrainCallBack(select);
		}
		
		$("#selecteCloudTrainDlg").dialog("close");
	}
</script>
