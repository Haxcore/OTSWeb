<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<form>
    <!-- 打开学习项目进度页面 -->
    <div id="studyProjectProcessDlg" style="display: none;">
        <iframe id="iframeDom" frameborder="0" width="100%" height="100%"></iframe>
    </div>

    <!-- 人才库-学员管理详情 -->
    <div id="memberDetailDlg" style="display: none;">
        <table id="memberDetailTable"></table>
        <div id="memberDetailTable_nav"></div>
    </div>

        <!-- 人才库-人才鉴定结果详情 -->
        <div id="staticResultDetailDlg" style="display: none;">
        <table id="staticResultDetailTable"></table>
        <div id="staticResultDetailTable_nav"></div>
    </div>
</form>


<script type="text/javascript">

    var studyProProcessDlgDom = null
    var ProcessCallBack = null 
    var g_OpenProcessInner = null 

    function openStudyPctProcessInner(callBack,param) {
 
        selectCourseCallBack = callBack;
        if (!g_OpenProcessInner) {
            g_OpenProcessInner = true;

            studyProProcessDlgDom = $("#studyProjectProcessDlg").dialog({
                autoOpen: false,
                width:getClientWidth()*0.7,
                height:getClientHeight()*0.85,
                title: ""+getLanguage("auto_655")+"",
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
                                studyProProcessDlgDom.dialog("close");
                            }
                        },
                        {
                            text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                studyProProcessDlgDom.dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 
		$("#iframeDom").attr("src","/mainFrame/trainWeb/studyProject/progress.jsp?id="+param.id);

        studyProProcessDlgDom.dialog("open");
        return false;
    }


    var memberDetailDlgDom = null
    var memberDetailCallBack = null 
    var g_memberDetailInner = null

    function openTalentMemberDetaiInner(callBack,params) {

        memberDetailCallBack = callBack;

        if (!g_memberDetailInner) {
            g_memberDetailInner = true;


            $("#memberDetailTable").jqGrid({
                url : '/mainFrame/trainWeb/cert/getStudentProcess',
                datatype : 'local',
                mtype : 'post',
                autoWidth:true,
                height : getClientHeight()*0.6,
                width : getClientWidth()*0.62,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id', 'name', 'taskName', 'process' ]),
                    "idcolumn" : "id"
                },
                colNames : [ 'ID', ''+getLanguage('auto_1811'),''+getLanguage('auto_2071'),''+getLanguage('auto_2202')+'(%)',],
                colModel : [ {
                        name : 'id',
                        hidden : true,
                        editable : true,
                    },{
                        name : 'name',
                    }, {
                        name : 'taskName',
                    }, {
                        name : 'process',
                    },
                ],
                viewrecords : true,
                rowNum : 30,
                rowList : [ 30, 50, 100 ],			
                sortname:"createTime",
                sortorder:'desc',
                pager : $("#memberDetailTable_nav"),
                    
                loadComplete : function() {
                    var table = this;
                    setTimeout(function() {
                        updatePagerIcons(table);
                    }, 0);
                }
            });

            $("#memberDetailTable").jqGrid('navGrid',"#memberDetailTable_nav",{ 
                edit :false,
                editicon : 'ace-icon fa fa-pencil blue',
                add : false,
                addicon : 'ace-icon fa fa-plus-circle purple',
                search : false,
                del : false,
                delicon : 'ace-icon fa fa-trash-o red',
                refresh : true,
                refreshicon : 'ace-icon fa fa-refresh green'
            });
        
            memberDetailDlgDom = $("#memberDetailDlg").dialog({
                autoOpen: false,
                width:getClientWidth()*0.7,
                height:getClientHeight()*0.85,
                title: ""+getLanguage("auto_655")+"",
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
                                memberDetailDlgDom.dialog("close");
                            }
                        },
                        {
                            text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                memberDetailDlgDom.dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 

        setJqgridWidthAutoAttr("memberDetailTable", "memberDetailTable_nav");
        reloadTalentMember(params)

        memberDetailDlgDom.dialog("open");
        return false;
    }

    function reloadTalentMember(params) {
        let param = {
            id:params.id,
            memberId: params.memberId,
        };
        $('#memberDetailTable').jqGrid("clearGridData");
        $("#memberDetailTable").jqGrid('appendPostData', param);
        $("#memberDetailTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }





    // 人才鉴定结果
    var staticResultDetailDom = null
    var staticResultDetailCallBack = null 
    var g_staticResultDetailInner = null
    var g_staticResultParam = null

    function openTalentResultDetailInner(params,callBack) {
        console.log('params',params);
        staticResultDetailCallBack = callBack;
        g_staticResultParam = params

        if (!g_staticResultDetailInner) {
            g_staticResultDetailInner = true;


            $("#staticResultDetailTable").jqGrid({
                url : '/mainFrame/trainWeb/cert/queryTalentTrainingDetail',
                datatype : 'local',
                mtype : 'post',
                autoWidth:true,
                height : getClientHeight()*0.49,
                width : getClientWidth()*0.62,
                postData : {
                    "querycolumn" : JSON.stringify(['id', 'name', 'isComplete', 'talentCert','hasCert', 'acquiredTrainingCertNum', 'acquiredTrainingMedalNum', 'trainingCertNum','trainingMedalNum']),
                    "idcolumn" : "id"
                },
                colNames : [ 'ID', getLanguage('y_0038'),getLanguage('z_0592'),getLanguage('x_0081'),getLanguage('z_0894'),getLanguage('z_0895'),getLanguage('z_0896')],
                colModel : [ {
                        name : 'id',
                        hidden : true,
                        editable : true,
                    },{
                        name : 'name',
                    },{
                        name : 'isComplete',
                    },{
                        name : 'talentCert',
                    },{
                        name : 'hasCert',
                    },{
                        name : 'acquiredTrainingCertNum',
                        formatter : function(cellvalue, options, rowObject) {
                            let lookFunc = "onclick=openNumDetail(this)";
                            return '<span style="color:#2a54d1;cursor: pointer" '+ lookFunc + ' type="trainingCert" '+'rowid="' + rowObject[0] + '">' + cellvalue+'/'+rowObject[7] +"</span>";
                        }
                    },{
                        name : 'acquiredTrainingMedalNum',
                        formatter : function(cellvalue, options, rowObject) {
                            let lookFunc = "onclick=openNumDetail(this)";
                            return '<span style="color:#2a54d1;cursor: pointer" '+ lookFunc + ' type="medal" '+'rowid="' + rowObject[0] + '">' + cellvalue+'/'+rowObject[8] +"</span>";
                        }
                        
                    },
                ],
                viewrecords : true,
                rowNum : 30,
                rowList : [ 30, 50, 100 ],			
                sortname:"createTime",
                sortorder:'desc',
                pager : $("#staticResultDetailTable_nav"),
                    
                loadComplete : function() {
                    var table = this;
                    setTimeout(function() {
                        updatePagerIcons(table);
                    }, 0);
                }
            });
            $("#staticResultDetailTable").jqGrid('navGrid',"#staticResultDetailTable_nav",{ 
                edit :false,
                editicon : 'ace-icon fa fa-pencil blue',
                add : false,
                addicon : 'ace-icon fa fa-plus-circle purple',
                search : false,
                del : false,
                delicon : 'ace-icon fa fa-trash-o red',
                refresh : true,
                refreshicon : 'ace-icon fa fa-refresh green'
            });

            staticResultDetailDom = $("#staticResultDetailDlg").dialog({
                autoOpen: false,
                width:getClientWidth()*0.7,
                height:getClientHeight()*0.7,
                title: ""+getLanguage("auto_655")+"",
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
                                staticResultDetailDom.dialog("close");
                            }
                        },
                        {
                            text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                staticResultDetailDom.dialog("close");
                            }
                        }
                    ],/* 按钮 */
                close: function () {

                }
            });
        } 

        setJqgridWidthAutoAttr("staticResultDetailTable", "staticResultDetailTable_nav");
        reloadTalentResult(params)

        staticResultDetailDom.dialog("open");
        return false;
    }

    function openNumDetail(target) {
        openCerNumControlInnerDlg({
            type:$(target).attr('type'),
            id:$(target).attr('rowid'),
            employeeId:g_staticResultParam.id,
        })
    }
    function reloadTalentResult(params) {
        let param = {
            employeeId:params.id,
        };
        $('#staticResultDetailTable').jqGrid("clearGridData");
        $("#staticResultDetailTable").jqGrid('appendPostData', param);
        $("#staticResultDetailTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

</script>

