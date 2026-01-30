<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title></title>
</head>
<body>
  	<form>
		<%@ include file="../../commonResource/jsp/head.jsp"%>
		<div id="competitionErrorMgr" class="row-fluid" style="margin-top:20px" >
			<div class="row-fluid" style="padding-bottom: 30px;margin-bottom:20px">
				<div  class="col-md-4 ">
					<label class="col-md-2 control-label no-padding-right" style="margin-top:5px">
						<spring:message code="auto_1811"/>: </label>
					<div class="col-md-10">
						<input type="text" id="mistakeTable_filter_name" class="col-md-12 filter_cell" />
					</div>
				</div>
				 <div class="col-md-3" style="margin-top: 5px;margin-bottom: 5px;">
						<div class="btn-group pull-right">
							<button  type='button' class="btn btn-sm btn-primary " id="query_selectMistake">
								<spring:message code="0000_query" />
							</button>
							<button  type='button' class="btn btn-sm btn-default " id="clear_selectMistake">
								<spring:message code="0000_clear" />
							</button>
						</div>
				</div>
			</div>
			<div class="row-fluid">
				<table id="mistakeTable"></table>
				<div id="mistakeTable_nav"></div>
			</div>
		</div>
	</form>	
</body>

<script type="text/javascript" language="javascript">
    $(function(){
		$("#mistakeTable").jqGrid({ 
			datatype: "local",
			url:'/mainFrame/trainWeb/queryExamMistake',
        	width: getClientWidth() - 30,
			mtype: 'post',
			postData: { "querycolumn": JSON.stringify(['id', 'examName','examId','name', 'dep','errorCode','operation' ]), "idcolumn": "id" },
			colNames: [ 'id', ''+getLanguage('auto_1808'),'examId',''+getLanguage('auto_1811')+'', ''+getLanguage('2001_10')+'',''+getLanguage('auto_2601')+'',''+getLanguage('4000_07')+''],
			colModel: [
				{ 
                    name:'id', 
                    width:60,hidden:true, sorttype:"int", editable: true,
                },
                { 
                    name:'examName', 
                    width:200, 
                    editable: false,
                    sortable: false,
                    // cellattr: function(rowId, tv, rawObject, cm, rdata){
                    //     return 'id=\'examName' + rowId + "\'"
                    // }
                },
                { 
                    name:'examId',
                    hidden:true, 
                    width:60,
                    // cellattr: function(rowId, tv, rawObject, cm, rdata){
                    //     return 'id=\'examId' +  rowId + "\'"
                    // }
                },
                { 
                    name:'name', 
                    width : 200, 
                    editable: false,
                    sortable: false,
                },
				{ 
                    name:'dep',   
                    width : 200, 
                    editable: false,
                    sortable: false,
                },
				{ 
                    name:'errorCode',  
                    width : 250, 
                    editable: false,
                    sortable: false,
                },
				{ 
                    name:'operation',  
                    width : 250,
                    sortable: false,
                    editable: false,
					formatter : function(cellvalue,options, rowObject) {
                    let examId = rowObject[2]
					var permission ="onclick=operationMistakeApply(this)";
					return cellvalue == 1 ? " <div class='btn-group'>"
							+"<button  type='button'  class='btn btn-primary btn-sm'" + permission + " examId='"+examId+"' rowid= '" + options.rowId + "' >"+getLanguage("allowed")+"</button>"
							+"</div>": ''+getLanguage('y_0188')
                    } 
                } 
			],
			multiselect: false,
			viewrecords: true,
			rowNum: 30,
			rowList: [30, 50, 100],
			pager:'#mistakeTable_nav',
			sortname: "quartersname",
            sortorder: "asc",
			gridComplete: function (pgButton) {
                // Merger("mistakeTable", 'examId');
			},
			loadComplete : function() {
				window.parent.resizeErrorManagementframe && window.parent.resizeErrorManagementframe();
			} 
		});
		$("#mistakeTable" ).jqGrid('navGrid', "#mistakeTable_nav", {
			edit: false,
			add:  false,
			del:  false,
			search: false,
			refresh:true
		});
		resizeGirdHeight("mistakeTable", 40);
		reload_mistake();
		$("#query_selectMistake").click(function(){ 
			reload_mistake();
		})
		$("#clear_selectMistake").click(function(){  	 
			$(".filter_cell").val("");
		})
    });  	
    //合并单元格
    function Merger(gridName, CellName) {
        //得到显示到界面的id集合
        var showIds = $("#" + gridName + "").getDataIDs();
        //当前显示多少条
        var length = showIds.length;
        for (var i = 0; i < length;) {
            //从上到下获取一条信息
            var before = $("#" + gridName + "").jqGrid('getRowData', showIds[i]);
            //定义合并行数
            var rowSpanTaxCount = 1;
            for (j = i + 1; j <= length; j++) {
            //和上边的信息对比 如果值一样就合并行数+1 然后设置rowspan 让当前单元格隐藏
                var end = $("#" + gridName + "").jqGrid('getRowData', showIds[j]);
                if (before[CellName] == end[CellName] && !IsNull(end[CellName]) && !IsNull(before[CellName])) {
                    rowSpanTaxCount++;
                    $("#" + gridName + "").setCell(showIds[j], 'examName', '', { display: 'none' });
                    $("#" + gridName + "").setCell(showIds[j], 'examId', '', { display: 'none' });
                } else {
                    break;
                } 
                $("#examName" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
                $("#examId" + showIds[i] + "").attr("rowspan", rowSpanTaxCount);
            }					

            i+=rowSpanTaxCount;
        }
    }

    function operationMistakeApply(target){
    	//设置操作错误解决方式
    	PostRequest("/mainFrame/trainWeb/operationMistakeApply", function (data) {
            if(data.result !=='Failed'){
				reload_mistake();
			}else if(data.param){
				OpenMsgDlg(data["param"])
			}
        },{
            "id":$(target).attr("rowid"),
            "type":GetRequest()["type"],
            "parentId":$(target).attr("examId")
        });

    }
    function reload_mistake(){
    	var param = {
            "id":GetRequest()["id"],
            "type":GetRequest()["type"],
            "name":$("#mistakeTable_filter_name").val()
        };
        $('#mistakeTable').jqGrid("clearGridData");
        $("#mistakeTable").jqGrid('appendPostData', param);
        $("#mistakeTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
	}
</script>
