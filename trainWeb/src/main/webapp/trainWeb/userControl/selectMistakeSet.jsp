<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
 
<div id="mistakedlg" class="row-fluid">
		<div class="row-fluid" style="margin-bottom:40px">
			<div  class="col-md-4 ">
				<label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
					<spring:message code="4000_42"/>: </label>
				<div class="col-md-8">
					<input type="text" id="mistakeTable_filter_name" class="col-md-12 filter_cell" />
				</div>
			</div>
		 
			<div  class="col-md-8 ">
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
		<table id="mistakeTable"></table>
		<div id="mistakeTable_nav"></div>
 
</div>

<script type="text/javascript" language="javascript">

    var mistakedlgCallBack = null;
	var g_OpenselecteMistakeInner = false;
	var params;
    function openMistakeSetDlgInner(callBack,param) {
        mistakedlgCallBack = callBack;
		this.params=param;
		
		let column = param.forCompetition 
			? ["id","examName","examId","name","dep","errorCode","operation"] 
			: ['id', 'name', 'dep','errorCode','operation' ]
		let colNames = param.forCompetition 
			? [ 'id', ''+getLanguage('auto_1808'),'examId',''+getLanguage('4000_42')+'', ''+getLanguage('2001_10')+'',''+getLanguage('auto_2601')+'',''+getLanguage('4000_07')+''] 
			: [ 'id', ''+getLanguage('4000_42')+'', ''+getLanguage('2001_10')+'',''+getLanguage('auto_2601')+'',''+getLanguage('4000_07')+'']
		let colModel = param.forCompetition 
			? [ { name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                { name:'examName',  width : 200, sorttype: "text", editable: true, editrules: { required: true} },
                { name:'examId', hidden:true, width : 100, sorttype: "text", editable: true, editrules: { required: true} },
                { name:'name',  width : 200, sorttype: "text", editable: true, editrules: { required: true} },
                { name:'dep',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } },
                { name:'errorCode',   width : 250,sorttype: "text",  editable: true },
                { name:'operation',   width : 250,sorttype: "text",  editable: false,	
					formatter : function(cellvalue,options, rowObject) {
					let examId = rowObject[2]
					var permission ="onclick=operationMistakeApply(this)";
					return cellvalue == 1 ? " <div class='btn-group'>"
							+"<button  type='button'  class='btn btn-primary btn-sm'" + permission + " examId='"+examId+ "' rowid= '" + options.rowId + "' >"+getLanguage("allowed")+"</button>"
							+"</div>": ''+getLanguage('y_0188')
					} 
				}]
			: [
                	
                	{ name:'id',  width:60,hidden:true, sorttype:"int", editable: true},
                    { name:'name',  width : 200, sorttype: "text", editable: true, editrules: { required: true} },
                    { name:'dep',   width : 200, sorttype: "text",   editable: true, editrules: { required: true } },
                    { name:'errorCode',   width : 250,sorttype: "text",  editable: true },
                    { name:'operation',   width : 250,sorttype: "text",  editable: false,	
                      formatter : function(cellvalue,options, rowObject) {
						
						var permission ="onclick=operationMistakeApply(this)";
						return cellvalue == 1 ? " <div class='btn-group'>"
								+"<button  type='button'  class='btn btn-primary btn-sm'" + permission + " rowid= '" + options.rowId + "' >"+getLanguage("allowed")+"</button>"
								+"</div>": ''+getLanguage('y_0188')
					} } 
                ]
		

		if (!g_OpenselecteMistakeInner) {
        	g_OpenselecteMistakeInner = true;
        	
            $("#mistakeTable").jqGrid({ 
                datatype: "local",
                url:   '/mainFrame/trainWeb/queryExamMistake',
                width: getClientWidth()*0.68,
                height: getClientHeight()*0.5,
                pager: '#mistakeTable_nav',
                mtype: 'post',
                postData: { 
					"querycolumn": JSON.stringify(column),
					"idcolumn": "id" 
				},
                colNames: colNames,
                colModel: colModel,
                multiselect: false,
                caption: null,
                viewrecords: true,
                rowNum: 30,
                rowList: [30, 50, 80],
                sortname: "quartersname",
                sortorder: "asc",

                gridComplete: function (pgButton) {
              
                }
            });
			//下方菜单栏
            $("#mistakeTable" ).jqGrid('navGrid', "#mistakeTable_nav"  , {
                edit: false,
                add:  false,
                del:  false,
                search: false,
                refresh:true
            });
            $("#mistakedlg").dialog({
            	closeText:""+getLanguage("0000_close")+"",
                autoOpen: false,
                title: ""+getLanguage("auto_2213")+"",
                width: getClientWidth()*0.7,
                modal: true,
                appendTo: "form",
                buttons:[
	                {
	                    text: ""+getLanguage("0000_ok")+"",
	                    "class": "btn btn-primary btn-minier",
	                    click: function () { 
	                    	  $(this).dialog("close");
	                    }
	                },
					{
	                    text: ""+getLanguage("0000_cancle")+"",
	                    "class": "btn btn-default btn-minier",
	                    click: function () {
	                        $(this).dialog("close");

	                    }
	                }
            	] ,
                close: function () {

                }
            });

            $("#gbox_mistakeTable").css("width", "100%");
            $("#gview_mistakeTable").css("width", "100%");
            $(".ui-jqgrid-hdiv", "#gview_mistakeTable").css("width", "100%");
            $(".ui-jqgrid-bdiv", "#gview_mistakeTable").css("width", "100%");
            $("#mistakeTable_nav").css("width", "100%");
          //权限管理####################################################################################
        }
        $("#mistakedlg .filter_cell").val("");
        reload_mistake();
        $("#mistakedlg").dialog("open");
        return false;
    }
	$("#query_selectMistake").click(function(){ 
		reload_mistake();
	})
	 
	$("#clear_selectMistake").click(function(){  	 
       $("#mistakedlg .filter_cell").val("");
    })
        	
    function operationMistakeApply(target){
		//设置操作错误解决方式
		let examId = params.forCompetition ? $(target).attr("examId") : params["id"]
    	PostRequest("/mainFrame/trainWeb/operationMistakeApply", function (data) {
			if(data.result !=='Failed'){
				reload_mistake();
			}else if(data.param){
				OpenMsgDlg(data["param"])
			}
			
		},{"id":$(target).attr("rowid"),"type":params["type"],"parentId":examId});

    }
    function reload_mistake()
    {
    	var param = {
    		 	"id":params["id"],
    		 	"type":params["type"],
    		 	"name":$("#mistakeTable_filter_name").val()
    		};
    		$('#mistakeTable').jqGrid("clearGridData");
    		$("#mistakeTable").jqGrid('appendPostData', param);
    		$("#mistakeTable").jqGrid('setGridParam', {
    			datatype : 'json'
    		}).trigger('reloadGrid');
    		
    	}
</script>
