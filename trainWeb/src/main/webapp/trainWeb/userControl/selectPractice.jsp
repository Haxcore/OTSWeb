<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectPracticeDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectPracticeTable_filter_name" class="col-md-12 filter_cell selectPractice_filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectPractice">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectPractice">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectPracticeTable"></table>
    		<div id="selectPracticeTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectPracticeDlgCallBack = null;
	var selectPracticeInner = false;
	var selectPractice_param = {};
	var selectedRows =[]
	var selectPractice_Dlg = null

    function openSelectePracticeInner(callBack,param) {
 
        selectPracticeDlgCallBack = callBack;
        selectPractice_param = param;
		selectedRows =param?.IDs;


        if (!selectPracticeInner) {
        	selectPracticeInner = true;
        	
        	$("#selectPracticeTable").jqGrid({
        		url : '/mainFrame/practice/queryQuestionTreeList',
				datatype: 'local',
				mtype: 'post',		 
				height: getContentHeight()/1.5,
				width:  getClientWidth() * 0.53,
                jsonReader: {
                    root: function (obj) {  
                        return obj.data;
                    },
                    id: 'id'  
                },
				postData : {
					"authcode" : "_Train_PRACTICE_MGR",
					"showSizeChanger": true,
					"rootid":800
				},
				colNames : ['ID', ''+getLanguage('4000_16')+'', ''+getLanguage('auto_2185')+'',"isCollected"],
				colModel : [
						{
							name : 'id',
							width : 60,
							hidden : true,
							editable : true,
							sortable: false,
						},
						{
							name : 'name',
							width : 200,
							editable : true,
							sortable: false,
						},
						{
							name : 'number',
							width : 120,
							editable : true,
							sortable: false,
						},{
                            name:'isCollected',
                            width : 60,
							hidden : true,
							editable : true,
							sortable: false,
                        }], 

                viewrecords : true,
                sortname: "createTime",
                sortorder: "desc", 
				rowNum:30,
				rowList:[30,50,100],
				ondblClickRow: function (rowid, irow, iCol, e) {
				},
				gridComplete: function () {
					if(selectedRows && selectedRows.length){
						$.each(selectedRows, function (index, value) {
							$('#selectPracticeTable').jqGrid('setSelection', value,false);
						});
					}
				},
					
				pager : $("#selectPracticeTable_nav"),
				multiselect: false, 
				loadComplete : function() {
					var table = this;
					setTimeout(function(){	 
					updatePagerIcons(table); 
					}, 0); 
				} 
			});
        	$("#selectPracticeTable").jqGrid('navGrid',"#selectPracticeTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            selectPractice_Dlg = $("#selectPracticeDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()*0.56,
                title: "选择题库",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                	[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
								selectPracticeOK();  
								reset()
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								selectPractice_Dlg.dialog("close");
								reset()
                            }
                        }
                    ],/* 按钮 */
                close: function () {
					selectPractice_Dlg.dialog("close");
					reset()

                }
            });
        } 
        selectPracticeDlg_select();
        selectPractice_Dlg.dialog("open");
        return false;
    }
	$("#query_selectPractice").click(function(){
		selectPracticeDlg_select();
	})
	$("#clear_selectPractice").click(function(){
		
		$(".selectPractice_filter_cell").val("");
	 
	})
	function reset(params) {
		$(".selectPractice_filter_cell").val("");
		selectPracticeDlg_select()
	}
    function selectPracticeOK() {  //将选择的行打包json数组输出		
		
        var ids=$("#selectPracticeTable").jqGrid('getGridParam', 'selrow');
        if (ids != null ) {
            var rowData = $("#selectPracticeTable").jqGrid('getRowData', ids);
            selectPracticeDlgCallBack(rowData);
        }
	
		selectPractice_Dlg.dialog("close");
    }
    function selectPracticeDlg_select(){
    	var param = {
    			"name" : $("#selectPracticeTable_filter_name").val(),
    		};
			param=Object.assign({},param,selectPractice_param);
    		$('#selectPracticeTable').jqGrid("clearGridData");
    		$("#selectPracticeTable").jqGrid('appendPostData', param);
    		$("#selectPracticeTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
