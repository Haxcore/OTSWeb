<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectExamDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:20px;display: flex;justify-content: space-between;">
			<div style="display: flex;align-items: center;">
				<div style="display: flex;align-items: center;">
					<label class=" control-label no-padding-right" style="margin-top:5px">
						<spring:message code="4000_42"/>: 
					</label>
					
					<input type="text" id="selectExamTable_filter_name" style="padding-left: 8px;" class="filter_cell selectExam_filter_cell" />
					
				</div>
				<div style="display: flex;align-items: center;margin-left: 15px;">
					<label class="control-label no-padding-right" style="margin-top:5px">
						<spring:message code="y_0022"/>: 
					</label>
					<select name="selectExamTable_filter_etype" id="selectExamTable_filter_etype" style="padding-left: 8px;width: 200px;">
						<option value="-1"><spring:message code='4000_08'/></option>
						<option value="0"><spring:message code='x_0704'/></option>
						<option value="1"><spring:message code='x_0705'/></option>
					</select>
					
				</div>
			</div>
			
		 
			<div>
				<button  type='button' class="btn btn-sm btn-primary " id="query_selectForExam">
					<spring:message code="0000_query" />
				</button>
				<button  type='button' class="btn btn-sm btn-default " id="clear_selectForExam">
					<spring:message code="0000_clear" />
				</button>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectExamTable"></table>
    		<div id="selectExamTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectExamDlgCallBack = null;
	var g_OpenselecteExamInner = false;
	var g_OpenselecteExamInner_param = false;
	var selectedRows =[]
	var examControlDlg = null

    function openSelecteExamInner(callBack,param) {
 
        selectExamDlgCallBack = callBack;
        g_OpenselecteExamInner_param=param;
		selectedRows =param?.IDs;

        if (!g_OpenselecteExamInner) {
			g_OpenselecteExamInner = true;
			
			
        	$("#selectExamTable").jqGrid({
        		url : '/mainFrame/trainWeb/ExaminationPageFolder/selectExamination',
					datatype: 'json',
					mtype: 'post',		 
					height: getContentHeight()/1.5,
					width: getClientWidth()/2.05,
					postData : {
						"querycolumn" : JSON.stringify([ 'id', 'code',"name","isLevelBank", "type", "number", "profile","creator","createtime",  "paperId","typeId" ]),
						"idcolumn" : "id",
					},
				    sortname: "createtime",
		            sortorder: "desc",
					colNames : [ 'ID', getLanguage('auto_638'), ""+getLanguage("auto_1808")+"",""+getLanguage('y_0022'), ""+getLanguage("4000_02")+"", ""+getLanguage("auto_2287")+"", ""+getLanguage("4000_44")+"",""+getLanguage("4000_04")+"",''+getLanguage('4000_05')+'',
							  ""+getLanguage("auto_1769")+"" ,""+getLanguage("4000_02")+"id"],
					colModel : [
							{
								name : 'id',
								 
								hidden : true,
								 
								width : 0
							},{
								name : 'code',
							},	
							{
                                name : 'name',
                                sortable: false
							},{
								name : 'isLevelBank',
								formatter : function(cellvalue, options, rowObject) {
									let value = cellvalue == true ? getLanguage('auto_676') : getLanguage('auto_677')
									return value
    							}
							},
							{
								name : 'type',width:80
							},
							{
								name : 'number', sortable:false,width:50
							},
							{
								name : 'profile',
                                width:135,
                                sortable: false
							},
							{
								name : 'creator',sortable:false,width:60
							},
							{
								name : 'createtime'
							},
							
							 
							  {
								name : 'paperId',
								hidden:true,
							},{
								name : 'typeId',
								hidden:true,
							} ],
					viewrecords : true,
					rowNum:30,
					rowList:[30,50,100],
					pager : $("#selectExamTable_nav"),
					multiselect: true,
					beforeSelectRow: function (rowid, irow, iCol, e) {
					
						if(g_OpenselecteExamInner_param && g_OpenselecteExamInner_param.multiselect == true){
							return true
						}else{
							$(this).jqGrid('resetSelection');
							return true; // 允许选择行
						}
						
					},
					ondblClickRow: function (rowid, irow, iCol, e) {
					},
					gridComplete: function () {

						if(selectedRows && selectedRows.length){
							$.each(selectedRows, function (index, value) {
								$('#selectExamTable').jqGrid('setSelection', value,false);
							});
						}
					},
					loadComplete : function() {

						var table = this;

						setTimeout(function(){	 
							updatePagerIcons(table); 
						}, 0); 
					} 
				});
        	$("#selectExamTable").jqGrid('navGrid',"#selectExamTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            examControlDlg = $("#selectExamDlg").dialog({
                autoOpen: false,
            	width:'fit-content',
                title: ""+getLanguage("auto_2597")+"",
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
								selectExamOK();  
								reset()
                            }
                        },/*button确定  */
         				{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
								examControlDlg.dialog("close");
								reset()
                            }
                        }
                    ],/* 按钮 */
                close: function () {
					examControlDlg.dialog("close");
					reset()
                }
            });
        } 
    	setJqgridSelection("selectExamDlg","selectExamTable",param);	
		selectExamDlg_select();	
				
        examControlDlg.dialog("open");
        return false;
    }
	
	
	$("#query_selectForExam").click(function(){
		
		selectExamDlg_select();
	})
	
	$("#clear_selectForExam").click(function(){
		
		$("#selectExamTable_filter_name").val("");
		$("#selectExamTable_filter_etype").val("-1");
	
	})

	function reset(params) {
		$("#selectExamTable_filter_name").val("");
		$("#selectExamTable_filter_etype").val("-1");
		selectExamDlg_select()
	}

    function selectExamOK() {  //将选择的行打包json数组输出
		if(g_OpenselecteExamInner_param&&g_OpenselecteExamInner_param.multiselect  == true){

			var ids=$("#selectExamTable").jqGrid('getGridParam', 'selarrrow');

			var rows=[];
			if(ids!= null&&ids.length>0){

				for(var i=ids.length-1;i>=0;i--){		
					var v=ids[i];
					var rowData = $("#selectExamTable").jqGrid('getRowData',v);
					rows.push(rowData);
				};	
			}
			selectExamDlgCallBack(rows);

			if(selectedRows && selectedRows.length){
				$.each(selectedRows, function (index, value) {
					$('#selectExamTable').jqGrid('setSelection', value,false);
				});
			}	 

		}else{
			var $jqgrid = $("#selectExamTable");
			var id  = $jqgrid.jqGrid('getGridParam', 'selrow');
			
			if(id != null){
				selectExamDlgCallBack($jqgrid.jqGrid('getRowData', id));
			}	 
		}
		examControlDlg.dialog("close");
    }
    function selectExamDlg_select(){
    	var param = {
    		 
				"name" : $("#selectExamTable_filter_name").val(),
				"etype": $("#selectExamTable_filter_etype").val()
    		 
    		};
    		$('#selectExamTable').jqGrid("clearGridData");
    		$("#selectExamTable").jqGrid('appendPostData', param);
    		$("#selectExamTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
