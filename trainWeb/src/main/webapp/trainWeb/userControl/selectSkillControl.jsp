<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="selectSkillControlDlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="h_code"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectSkill_filter_name" class="col-md-12 filter_cell selectSkill_filter_cell" />
				</div>
			</div>
		 	<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="y_0038"/>: </label>
				<div class="col-md-8">
					<input type="text" id="selectSkill_filter_code" class="col-md-12 filter_cell selectSkill_filter_cell" />
				</div>
			</div>
			<div  class="col-md-4 ">
				<div class="btn-group pull-right">
					<button  type='button' class="btn btn-sm btn-primary " id="query_selectSkill">
						<spring:message code="0000_query" />
					</button>
					<button  type='button' class="btn btn-sm btn-default " id="clear_selectSkill">
						<spring:message code="0000_clear" />
					</button>
				</div>
			</div>
		</div>
		<div class="row-fluid">
		   	<table id="selectSkillTable"></table>
    		<div id="selectSkillTable_nav"></div>
		</div>
 
</div>

<script type="text/javascript" language="javascript">

    var selectSkillDlgCallBack = null;
	var g_OpenselecteSkillInner = false;
	var g_OpenselecteSkill_param = {};
	var selectedRows =[]
	var SkillDlg =null

    function openSelecteSkillInner(callBack,param) {
 
		selectSkillDlgCallBack = callBack;
		g_OpenselecteSkill_param =param;
		selectedRows =param?.IDs;
		
        if (!g_OpenselecteSkillInner) {
        	g_OpenselecteSkillInner = true;
        		
        	$("#selectSkillTable").jqGrid({
                url : '/mainFrame/trainWeb/cert/selectTalentTrainList',
                datatype : 'local',
                mtype : 'post',
                height: getContentHeight()/1.5,
                width: getClientWidth()*0.67,
                postData : {
                    "querycolumn" : JSON.stringify(["id","code","name","type","startTime","endTime","createBy","createTime","state"]),
                    "idcolumn" : "id"
                },
                colNames : [ 'ID','<spring:message code="z_0574"/>',
                        ''+getLanguage('z_0573')+'',
                        '<spring:message code="4000_02"/>',
                        ''+getLanguage('0000_starttime')+'', 
                        ''+getLanguage('0000_endtime')+'',
                        ''+getLanguage('4000_04')+'',
                        ''+getLanguage('4000_05')+'',
                        ''+getLanguage('4000_06')+'',
                        ],
                colModel : [
                        {
                            name : 'id',
                            width : 60,
                            hidden : true,
                            editable : true
                        },{
                            name : 'code',
                            width : 120
                        },{
                            name : 'name',
                            width : 120,
                            sortable: false
                        },{
                            name : 'type',
                            width : 100,
                            sortable: false
                        },{
                            name : 'startTime',
                            width : 100
                        },{
                            name : 'endTime',
                            width : 150
                        },{
                            name : 'createBy',
                            width : 100
                        },{
                            name : 'createTime',
                            width : 150
                        },{
                            name : 'state',
                            width : 100
                        }],
                viewrecords : true,
                rowNum : 30,
                rowList : [ 30, 50, 100 ],
                pager : $("#selectSkillTable_nav"),
                sortname: "createTime",
                sortorder: "desc", 
                ondblClickRow: function (rowid, irow, iCol, e) {
                    selectSkillOK();  
                
                },
                multiselect: param?param.multiselect == true:false,
                gridComplete: function () {

                    if(selectedRows && selectedRows.length){
                        $.each(selectedRows, function (index, value) {
                            $('#selectSkillTable').jqGrid('setSelection', value,false);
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
        	$("#selectSkillTable").jqGrid('navGrid',"#selectSkillTable_nav",{
        		edit : false,
        		del : false,
        		add : false,
        		search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
            SkillDlg = $("#selectSkillControlDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()*0.7,
                title: ""+getLanguage("z_0625")+"",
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
                                selectSkillOK();  
                            }
                        },{
                        	  text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                SkillDlg.dialog("close");
                            }
                        }
                    ],
                close: function () {
                    SkillDlg.dialog("close");
                }
            });
        } 
        selectSkillDlg_select();
        SkillDlg.dialog("open");
        return false;
    }
	$("#query_selectSkill").click(function(){
		selectSkillDlg_select();
	})
	$("#clear_selectSkill").click(function(){
		
		$(".selectSkill_filter_cell").val("");
	 
	})
    function selectSkillOK() {  //将选择的行打包json数组输出
    
		if (g_OpenselecteSkill_param && g_OpenselecteSkill_param.multiselect  == true) {//多选
			var rows = [];
			var ids=$("#selectSkillTable").jqGrid('getGridParam', 'selarrrow');
			if (ids != null && ids.length > 0) {

				for (var i = ids.length - 1; i >= 0; i--) {
 					var v = ids[i];
					var rowData = $("#selectSkillTable").jqGrid('getRowData', v);
					rows.push(rowData);
				};
				selectSkillDlgCallBack(rows);
				
				if(selectedRows && selectedRows.length){
					$.each(selectedRows, function (index, value) {
						$('#selectSkillTable').jqGrid('setSelection', value,false);
					});
				}	
			}
		}else {//单选
			var ids=$("#selectSkillTable").jqGrid('getGridParam', 'selrow');
			if (ids != null ) {
				var rowData = $("#selectSkillTable").jqGrid('getRowData', ids);
				selectSkillDlgCallBack(rowData);
			}
			
		}
		SkillDlg.dialog("close");

    }

    function selectSkillDlg_select(){
    	var param = {
            "name" : $("#selectSkill_filter_name").val(),
            "code":$("#selectSkill_filter_code").val()
        };
        $('#selectSkillTable').jqGrid("clearGridData");
        $("#selectSkillTable").jqGrid('appendPostData', param);
        $("#selectSkillTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    		
    }
</script>
