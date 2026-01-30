<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0012" /></title>
    <style>
    .filter-fluid{
        display: flex;
        justify-content: space-between;
    }
    .colItem{
        width: 50%;
    }
    .col_label{
        display: inline-block;
        min-width: 70px;
    }
    select,input[type="text"]{
        width: 55%;
    }
    .btns{
        margin: 14px auto;
        display: flex;
        justify-content: space-between;
    }
    .btn-search{
        padding: 5px 19px;
    }
    .newBtn{
        font-size: 13px;
    }
    #pagesWrap{
    	background-color: #ecf0f5;
    }
    .ptype-wrap{
    	flex-direction: column;
    	height: 98%;
    }
    .ptype-wrap .treeWrap::-webkit-scrollbar{
    	width: 6px;
    	height: 6px;
        background: #f1f1f1;
    }
    .ptype-wrap .treeWrap::-webkit-scrollbar-thumb {
        background-color: #c1bcbc;
        border-radius: 4px;
    }
    .fd-wrap-filter-type{
   	    height: 100%;
	    width: 100%;
    	overflow: hidden;
    	padding-left: 15px;
    }
    .fd-wrap-filter-type .title{
    	display: block;
	    width: 100%;
	    padding: 0;
	    margin-bottom: 20px;
	    font-size: 21px;
	    line-height: inherit;
	    color: #333333;
	    border: 0;
	    border-bottom: 1px solid #e5e5e5;
	    padding-top: 15px;
    }
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
    <div id="pagesWrap">
		<two-layout v-on:resize-func = "resize">
			<template  v-slot:left>
	      		<div class="fd-wrap fd-wrap-filter-type">
	   				<div class="diF ptype-wrap">
	   					 <div class="title"><spring:message code="z_0577"/></div>
		                 <div style="width: 100%; height: 99%; overflow: auto; flex:1;" class="treeWrap">
		                    <div id="studyProjectTree">
		                    </div>
		                 </div>
	   				</div> 
	    		</div>
	   		</template>
	       	<template  v-slot:right> 
                <div class="btns">
                    <div style="display: flex;width:70%">
                        <div class="colItem">
                            <span class="col_label"><spring:message code="z_0576" />：</span>
                            <input class="col_main" type="text" id="filter_name">
                        </div>
                        <div class="colItem">
                            <span class="col_label"><spring:message code="auto_638" />：</span>
                            <input type="text" class="col_main" id="filter_code" >
                        </div>
                    </div>
                    <div>
                        <button type='button' class="newBtn btn-search " id="stydyP_query">
                            <spring:message code="0000_query" />
                        </button>
                        <button type='button' class="newBtn btn-search " id="stydyP_clear">
                            <spring:message code="0000_clear" />
                        </button>
                    </div>
                </div>
            
                <table id="studyProjectTable"></table>
                <div id="studyProjectTable_nav"></div>

	   		</template>
	   	</two-layout>
	</div>
   
    

</form>


<script type="text/javascript">

    var LayoutQuestion = null

    $(function () {
        // 初始化两侧兰栏
        LayoutQuestion = new Vue({
            el: "#pagesWrap",
            data: function() {
                return {
                    treeId: "",
                }
            },
            mounted: function() {
                initTreeType();
            },
            methods: {
                resize() {
                    setTimeout(function() {
                        iframeResizeLoad();
                    }, 0);
                }
            },
            
        })
        
        $("#studyProjectTable").jqGrid({
            url : '/mainFrame/trainWeb/studyGroup/queryStudyGroup?selecttype=forTemplate',
            datatype : 'local',
            mtype : 'post',
            height : '72vh',
            width : getContentWidth()*0.75,
            postData : {
                "querycolumn" : JSON.stringify(['id', 'code', 'name', 'type', "typeid", 'startTime', 'endTime', 'createBy', 'createTime', 'oper']),
                "idcolumn" : "id"
            },
            colNames: [ 'ID',
                '' + getLanguage('auto_638') + '',
                '' + getLanguage('z_0573') + '',
                '<spring:message code="4000_02"/>',
                'typeid',
                '' + getLanguage('0000_starttime') + '',
                '' + getLanguage('0000_endtime') + '',
                '' + getLanguage('4000_04') + '',
                '' + getLanguage('4000_05') + '',
                '<spring:message code="4000_07"/>',
            ],
            colModel : [
                    {
                        name : 'id',
                        label:'id',
                        width : 60,
                        hidden : true,
                    },{
                        name : 'code',
                        width : 50,
                        label:''+getLanguage('auto_638')+'',
                    },
                    {
                        name : 'name',
                        width : 100,
                        label:''+getLanguage('z_0573')+'',
                    },
                    {
                        name : 'type',
                        width : 100,
                        label:''+getLanguage('4000_02')+'',
                    },
                    {
                        name: 'typeid',
                        hidden: true,
                    },
                    {
                        name : 'startTime',
                        width : 100,
                        label:''+getLanguage('0000_starttime')+'',
                        sortable: false
                    },{
                        name : 'endTime',
                        width : 100,
                        label:''+getLanguage('0000_endtime')+'',
                    },{
                        name : 'createBy',
                        width : 100,
                        label:''+getLanguage('4000_04')+'',
                    },{
                        name : 'createTime',
                        width : 100,
                        label:''+getLanguage('4000_05')+'',
                    },{
                        name : 'oper',
                        width : 100,
                        sortable: false, 
                        title:false,
                        label:''+getLanguage('4000_07')+'',
                        formatter : function(cellvalue, options, rowObject) {
							if(!hasRight("3001_001_edit")){
								return "";
							}
                            var Fun = "onclick=openManagePage(this)";
                            return	'<div class="btn-group table-btns" >' 
                                + "<button  title='"+rowObject[2]+"' type='button' class='btn btn-primary btn-sm'  " + Fun + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2086")+"</button>"
                                +"</div>"
                            ;
						}
                    }], 
            viewrecords : true,
            sortname:"createTime",
			sortorder:'desc',
            rowNum : 30,
            multiselect: true,
            rowList : [30, 50, 100],			
            pager : $("#studyProjectTable_nav"),
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#studyProjectTable").jqGrid('navGrid', "#studyProjectTable_nav", { //navbar options
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : hasRight("3001_001_dell"),
            delfunc: function () {
                OpenConfirmDlg(""+getLanguage("auto_1994")+"", function() {
                    var $jqgried = $("#studyProjectTable");
                    var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                    if (selectid.length == 0) {
                        return;
                    }
                    // 判断是否存在发布学习项目
                    var param = {
                        "ids" : JSON.stringify(selectid)
                    };
                    PostRequest("/mainFrame/trainWeb/forceDelete", function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }
                        reloadjqgrid();
                    }, param);
                });
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        $('#stydyP_query').click(function () {
            reloadjqgrid();
            return false;
        });
        $('#stydyP_clear').click(function () {
            $('#filter_name').val('');
            $('#filter_code').val('');
            return false;
        });
        setJqgridWidthAutoAttr("studyProjectTable", "studyProjectTable_nav");
        reloadjqgrid();

    })
    function openManagePage(target){
        let rowId = $(target).attr("rowid")
        if (!hasRight("_OTSmgr_StudyProject_Detail_MGR")  ) {
            //如果为创建人或者拥有管理员权限则可以设置管理员
            PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                
                if(data["right"] != "true"){
                        OpenMsgDlg("<spring:message code='0000_permission'/>");
                        return false;
                }else{
                    //打开权限设置页面
                    var row=$("#studyProjectTable").jqGrid("getRowData",rowId);

                    parent.AddItem("trainWeb/studyProject/studyProject.jsp?id=" + rowId+"&from=srudyProjectTemp",  row.name ,false );
                    return false;
                }
            },{"id":rowId,"type":"forClass"});
        }else{
            var row=$("#studyProjectTable").jqGrid("getRowData",rowId);

            parent.AddItem("trainWeb/studyProject/studyProject.jsp?id=" + rowId+"&from=srudyProjectTemp", row.name ,false );
            return false;
        }
    }
    // 生成类别树
    function initTreeType() {
		$("#studyProjectTree").jstree({
	        "json_data":{
                "ajax": {
                    "type": "post",
                    "url":  "/mainFrame/trainWeb/queryTypeTree",
                    "dataType": "json" ,
                    "data": {"rootid": 'sgCommonTree', "token": sGet("token")}
                }
            },
            "themes":{
                "theme": "apple"
            },
            "plugins": ["themes", "json_data", "ui"]
	    }).bind("select_node.jstree", function () {
               var oSelectNode = $("#studyProjectTree").jstree("get_selected").data("id");
               LayoutQuestion.treeId = oSelectNode;
            reloadjqgrid();
	    }).bind("load_node.jstree", function (e, data) {
	       	data.inst.open_all(-1); 
	    });
	}

    function reloadjqgrid() {
        let param = {
            "name": $('#filter_name').val(),
            "code": $('#filter_code').val(),
            "typeid": LayoutQuestion.treeId
        };
        $('#studyProjectTable').jqGrid("clearGridData");
        $("#studyProjectTable").jqGrid('appendPostData', param);
        $("#studyProjectTable").jqGrid('setGridParam', {
            datatype: 'json'
        }).trigger('reloadGrid');                         
    }

    // 增加iframeResizeLoad事件， resize的时候调用
    function iframeResizeLoad() {
        $("#studyProjectTable").setGridWidth($(".two-layout-right").width() - 30)
        setJqgridWidthAutoAttr("studyProjectTable", "studyProjectTable_nav");
        resizeGirdHeight("studyProjectTable");
        $(".ui-jqgrid-hbox table").css("width", "100%");
    }
</script>
</body>
</html>
