<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    #gview_studentStatistic-table.ui-jqgrid-view{
        font-size: 13px !important;
    }
</style>
<div id="examReportDeatilDom" class="row-fluid">
	<div id="filterStudent" class="row-fluid" style="height: 30px;margin-bottom: 20px;">
        <div class="col-md-3">
            <div class="row-fluid ">
                <label class="col-md-3 control-label no-padding-right" style="height:100%;line-height: 30px;">
                    <spring:message code="4000_42"/>: 
                </label>
                <div class="col-md-8" style="margin-bottom:5px">
                    <input type="text" id="filter_name" class="col-md-12 filter_cell" />
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="row-fluid">
                <label class="col-md-3 control-label no-padding-right" style="height:100%;line-height: 30px;"> 
                    <spring:message code="0000_root"/>: 
                </label>
                <div class="col-md-8">
                    <select id="filter_type" style="margin-bottom:5px;width: 100%;">
                        <option value="-1"><spring:message code="4000_08" /></option>
                        <option value="emp"><spring:message code="auto_1763"/></option>
                        <option value="dep"><spring:message code="2001_10"/></option>
                    </select>
                </div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="row-fluid">
                <label class="col-md-4 control-label no-padding-right" style="height:100%;line-height: 30px;"> 
                    <spring:message code='y_0016'/>: 
                </label>
                <div class="col-md-8">
                    <select id="filter_state" style="margin-bottom:5px;width: 100%;">
                        <option value="-1"><spring:message code="4000_08" /></option>
                        <option value="0"><spring:message code='4000_38'/></option>
                        <option value="1"><spring:message code='4000_39'/></option>
                    </select>
                </div>
            </div>
        </div>

        <div class="col-md-3">
            <div class="btn-group pull-right">
                <button class="btn btn-primary btn-sm"  type='button' id="query">
                    <spring:message code="0000_query" />
                </button>
                <button class="btn btn-default btn-sm" type='button'  id="clear">
                    <spring:message code="0000_clear" />
                </button>
            </div>
        </div>
    </div>
    <table id="studentStatistic-table"></table>
    <div id="studentStatistic-pager"></div>


</div>

<script type="text/javascript" language="javascript">
    var examReportDeatilFlag = false
    var examReportDeatilCallBack = null;
	var examReportDeatilParam = false;
	var examReportDeatilDlg = false;

    function openExamReportDeatilDlgInne(callBack,param) {

        examReportDeatilCallBack = callBack;
        examReportDeatilParam = param;

        if (!examReportDeatilFlag) {
        	examReportDeatilFlag = true;

            examReportDeatilDlg = $("#examReportDeatilDom").dialog({
                autoOpen: false,
            	width:parent.getContentWidth()*0.7,
                title: ""+getLanguage("auto_1996")+"",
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
                                examReportDeatilDlg.dialog("close")
                            }
                        }
                    ],
            });

            reloadTable()
        } 
        refreshTable()
        examReportDeatilDlg.dialog("open");
        return false;

    }


    function reloadTable(params) {
        $("#studentStatistic-table").jqGrid({ //学生统计表格
			url : "/mainFrame/trainWeb/ExaminationPageFolder/getStudentStatistic",
			datatype : 'local',
			mtype : 'post',
			width : parent.getContentWidth()*0.68,
			height:parent.getContentHeight()*0.6,
			postData : {
				"querycolumn" : JSON.stringify([ 'id','name','depart','time','score','state','examTime',"oper"]),
				"idcolumn" : "id",
				"id" : examReportDeatilParam.id
			},
			colNames : [ 'ID',""+getLanguage("auto_2280")+"",''+getLanguage('2001_10')+'',''+getLanguage('4000_27')+'',''+getLanguage('2001_38')+'',""+getLanguage("4000_28")+"",''+getLanguage('auto_2281')+'',''+getLanguage('auto_655')+''],
			colModel : [
					{
						name : 'id',
						index : "id",
						hidden : true,
						sortType : "int",
						width : 0
					},{
						name:'name'
					},{
						name:'depart'
					},{
						name:'time',hidden : true
					},{
						name:'score'
					},{
						name:'state',sortable:false,
						formatter : function(cellvalue,options, rowObject) {
							
							if(cellvalue=='0'){
								return ""+getLanguage("4000_39")+""
							}else if(cellvalue=="1"){
								return ""+getLanguage("4000_38")+""
							}else if(cellvalue=="-1"){
								return ""+getLanguage("auto_1765")+""
							}
							return "--";
						}
					},{
						name:"examTime"
					},{
						name:"oper",
						formatter : function(cellvalue,options, rowObject) {
							var paramObject={};
							for(var i=0;i<rowObject.length;i++){
								paramObject[i]=rowObject[i];
							}
							var paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');
							return	"<div type='button'  class='btn btn-primary btn-sm' onclick=\"openDetailFunc('"+paramObject+"')\" >"+getLanguage("auto_655")+"</div>";
							
							}
					}],
			viewrecords : true,
			 
			pager : $("#studentStatistic-pager"),
			rowNum : 30,
			rowList : [ 30, 50, 100 ] ,
			loadComplete : function() {
                var table = this;
                setTimeout(function(){	 
                    updatePagerIcons(table); 
                }, 0); 
			} 		
        });
        
        $("#studentStatistic-table").jqGrid('navGrid', "#studentStatistic-pager" ,{
            edit: false, 
            add: false, 
            search:false, 
            del: false,
            refresh: true,
            refreshicon : 'ace-icon fa fa-refresh green'  
        });

    }

    $('#query').click(function (params) {
        let param = {
            name:$('#filter_name').val(),
            type:$('#filter_type').val(),
            state:$('#filter_state').val()
        }
        refreshTable(param)
    })
    $('#clear').click(function (params) {
        $('#filter_name').val('')
        $('#filter_type').val('-1')
        $('#filter_state').val('-1')
    })

    function refreshTable(params) {
        
        $("#studentStatistic-table").jqGrid('appendPostData',{
            'id': examReportDeatilParam.id,
            param:JSON.stringify(params)
        });
        $("#studentStatistic-table").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

    function openDetailFunc(param){
		param=JSON.parse(param);
		param["id"]=param["0"];
		param["parentId"]=examReportDeatilParam.id
		param["url"]="/mainFrame/trainWeb/ExaminationPageFolder/selectExaminationMemberReport";
		//打开人员该任务的详情页面
		top.openExam_MemberDetail(param);
	}

	
</script>
