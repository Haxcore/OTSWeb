<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectTrainClassDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTrainClassTable_filter_name" class="col-md-12 filter_cell selectTrainClass_filter_cell" />
				</div>
			</div>
		 	<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="auto_638"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectTrainClassTable_filter_code" class="col-md-12 filter_cell selectTrainClass_filter_cell" />
				</div>
			</div>
			<div  class="col-md-4 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectTrainClass">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectTrainClass">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectTrainClassTable"></table>
    		<div id="selectTrainClassTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectTrainClassDlgCallBack = null;
	var g_OpenselecteTrainClassInner = false;
	var g_OpenselecteTrainClass_param = {};
	var selectedRows =[]
	var TrainClassDlg = null

    function openSelecteTrainClassInner(callBack,param) {
 
		selectTrainClassDlgCallBack = callBack;
		g_OpenselecteTrainClass_param =param;
		selectedRows =param?.IDs;
		
        if (!g_OpenselecteTrainClassInner) {
        	g_OpenselecteTrainClassInner = true;
        		
        	$("#selectTrainClassTable").jqGrid({
			            url : '/mainFrame/trainWeb/queryTrainClass',
						datatype : 'local',
						mtype : 'post',
					    height: getContentHeight()/1.5,
		        		width: getClientWidth()-220,
						postData : {
							"querycolumn" : JSON.stringify([ 'id','code',
									'name', 'type',   'isopen','isopentext','wf',
									'creater', 'creatertime', 'state',"start","end",'remark','goal','filePath','fileUrl',"planName","planId","typeid","wfid"
									 ]),
							"idcolumn" : "id"
						},
						colNames : [ 'ID','<spring:message code="auto_638"/>',
								''+getLanguage('auto_2467')+'',
								'<spring:message code="4000_02"/>',
						 
						 ''+getLanguage('auto_2082')+'', ''+getLanguage('auto_2082')+'',''+getLanguage('auto_1664')+'',
								'<spring:message code="4000_04"/>',
								'<spring:message code="4000_05"/>',
								'<spring:message code="4000_06"/>',
								'<spring:message code="0000_starttime"/>',
								'<spring:message code="0000_endtime"/>',
								''+getLanguage('4000_44')+'',
								//''+getLanguage('auto_2084')+'',
								''+getLanguage('0000_5')+'','filePath','fileUrl',""+getLanguage("auto_652")+"","planId","typeid","wfid"
								 ],
						colModel : [
								{
									name : 'id',
									width : 60,
									hidden : true,
									editable : true
								},	{
									name : 'code',
									width : 60
								},
								{
									name : 'name',
                                    width : 100,
                                    sortable: false
								},
								{
									name : 'type',
									width : 100
								},
							 					 
								{name:'isopen',
								width:100	,hidden:true
								} 
								, 
								{name:'isopentext',
								width:100	
								},
								{
                                    name:'wf',
                                    width:100,
                                    sortable: false
								},
								{
									name : 'creater',
                                    width : 100,
                                    sortable: false
								},
								{
									name : 'creatertime',
									width : 150
								},
								{
									name : 'state',
									width : 100
								},{
									name : 'start',
									width : 150
								},{
									name : 'end',
									width : 150
								},{
									name : 'remark',
                                    width : 100,
                                    sortable: false
								},{
									name : 'goal',
                                    width : 100,
                                    sortable: false
								},{
									name : 'filePath',
									width : 150,	
									hidden : true
								},
								{
									name : 'fileUrl',
									width : 150,	
									hidden : true
								},{
									name : 'planName',
                                    width : 150,
                                    sortable: false
								},{
									name : 'planId',
									width : 150,	
									hidden : true
								},
								{
									name : 'typeid',
 									hidden : true
								},
								{
									name : 'wfid',
 									hidden : true
								} ],
						viewrecords : true,
						rowNum : 30,
						rowList : [ 30, 50, 100 ],
						pager : $("#selectTrainClassTable_nav"),
					    sortname: "creatertime",
						sortorder: "desc", 
						ondblClickRow: function (rowid, irow, iCol, e) {
							selectTrainClassOK();  
						
						},
						multiselect: param?param.multiselect == true:false,
						gridComplete: function () {

							if(selectedRows && selectedRows.length){
								$.each(selectedRows, function (index, value) {
									$('#selectTrainClassTable').jqGrid('setSelection', value,false);
								});
							}
						},
						loadComplete : function() {
							var table = this;
							setTimeout(function() {
								updatePagerIcons(table);
							}, 0);
						}
			            
			            
				});
        	$("#selectTrainClassTable").jqGrid('navGrid',"#selectTrainClassTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            TrainClassDlg = $("#selectTrainClassDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()-200,
                title: ""+getLanguage("auto_2606")+"",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                //show: 'fade',
                ////hide: 'fade',
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                selectTrainClassOK();  
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                TrainClassDlg.dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {
					TrainClassDlg.dialog("close");

                }
            });
        } 
        selectTrainClassDlg_select();
        TrainClassDlg.dialog("open");
        return false;
    }
	$("#query_selectTrainClass").click(function(){
		selectTrainClassDlg_select();
	})
	$("#clear_selectTrainClass").click(function(){
		
		$(".selectTrainClass_filter_cell").val("");
	 
	})
    function selectTrainClassOK() {  //将选择的行打包json数组输出
    
		if (g_OpenselecteTrainClass_param && g_OpenselecteTrainClass_param.multiselect  == true) {//多选
			var rows = [];
			var ids=$("#selectTrainClassTable").jqGrid('getGridParam', 'selarrrow');
			if (ids != null && ids.length > 0) {

				for (var i = ids.length - 1; i >= 0; i--) {
 					var v = ids[i];
					var rowData = $("#selectTrainClassTable").jqGrid('getRowData', v);
					rows.push(rowData);
				};
				selectTrainClassDlgCallBack(rows);

				if(selectedRows && selectedRows.length){
					$.each(selectedRows, function (index, value) {
						$('#selectTrainClassTable').jqGrid('setSelection', value,false);
					});
				}	
			}
		}
		else {//单选
			var ids=$("#selectTrainClassTable").jqGrid('getGridParam', 'selrow');
			if (ids != null ) {
				var rowData = $("#selectTrainClassTable").jqGrid('getRowData', ids);
				selectTrainClassDlgCallBack(rowData);
			}
			
		}


		TrainClassDlg.dialog("close");




    }
    function selectTrainClassDlg_select()
    {
    	var param = {
    		 
    			"name" : $("#selectTrainClassTable_filter_name").val(),
    			"code":$("#selectTrainClassTable_filter_code").val()
    		 
    		};
    		$('#selectTrainClassTable').jqGrid("clearGridData");
    		$("#selectTrainClassTable").jqGrid('appendPostData', param);
    		$("#selectTrainClassTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
