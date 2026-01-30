<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<body>
<form>
    <div class="container-fluid  form-horizontal " style="margin-top: 5px;">
        <div class="row-fluid form-group">
            <div class="col-md-9">
                <div class="col-md-3">
                    <div class="row-fluid ">
                        <label class="col-md-4 control-label no-padding-right"> 
                            <spring:message code="4000_42"/>
                        </label>
                        <div class="col-md-8">
                            <input type="text" id="filter_name" class="col-md-12 filter_cell" />
                        </div>
                    </div>
                </div>       
            </div>
            <div class="col-md-3">
                <div class="btn-group pull-right">
                    <button class="btn btn-primary "  type='button' id="meber_query">
                        <spring:message code="0000_query" />
                    </button>
                    <button class="btn btn-default "  type='button' id="meber_clear">
                        <spring:message code="0000_clear" />
                    </button>
                </div>
            </div>
        </div>
    </div>
    <div class="btn-group" id="operarea" style="margin-left: 10px">

        <button class="btn btn-primary btn-sm" type='button' id="importMember_class">
            <spring:message code="auto_1525" />
        </button>	

        <button class="btn btn-primary btn-sm"  type='button' id="addMember">
            <spring:message code="4000_24" />
        </button>
    </div>

    <table id="MemberTable"></table>
    <div id="MemberTablenav"></div>


    <!-- 成员任务进度查看窗口 -->
    <div id="taskListDlg" title="<spring:message code='auto_2075'/>" style="display: none">
        <table id="taskDlg-table"></table>
        <div id="taskDlg-table-pager"></div>
    </div>

    <!-- 部门人员进度查看窗口 -->
    <div id="taskDepListDlg" style="display: none">
        <table id="taskDepDlg-table"></table>
        <div id="taskDepDlg-table-pager"></div>
    </div>
        
    
    <%@ include file="../../commonResource/jsp/asynhead.jsp"%>
</form>


<script type="text/javascript">

    
    
    function deleteMember(target) {
        var array = [];
        array.push($( target).attr("rowid"));
        if (array.length == 0) {
            return;
        }
        let param = { 
            "ids": JSON.stringify(array),
            "ownerid": g_trainClassId
        };
        OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(res){
            
            PostRequest( "/mainFrame/trainWeb/studyGroup/deleteMember",
                    function(data) { 
                        if (data["result"] == "success") {
                            reloadmemberjqgrid(); 
                        } else {
                            OpenMsgDlg(data.param);
                        }
                    }, res);
            
        }, param);
    };

    //打开任务进度窗口
    function openMemberTaskFunc(target){
        let userid=$(target).attr("rowid");
        let user=encodeURIComponent($(target).attr("user"));
        let type=$(target).attr("rowtype") == getLanguage('2001_11') ? 0 : $(target).attr("rowtype") == getLanguage('2001_10') ? 1 : 2;
        let taskid=$(target).attr("taskid");

        parent.configData["#page5"].render('member',taskid,userid,user,type);
		parent.$('#myTab a[href="#page5"]',parent.document).tab("show");
        parent.trigger = true
        
		let iframe = parent.document.getElementById("page5Page"); // 获取 iframe 元素
		let childWindow = iframe.contentWindow; // 获取子页面的 window 对象
		if(childWindow.LayoutQuestion){
            childWindow.fromPage = 'member'
            childWindow.fromRound = taskid
            childWindow.fromUserId = userid
            childWindow.fromUser = $(target).attr("user")
            childWindow.fromType = type

			childWindow.LayoutQuestion.getInfoDate(function(params) {
				
				childWindow.LayoutQuestion.changeTab('secondLine','main')
			})
		}
    }
    function openDetailReport(target){
            
        //打开详细报告
        var rowdata =	$("#taskDepDlg-table").jqGrid('getRowData', $(target).attr("rowid"));
            
        if(rowdata["type"] == "1") {  
            var param={"id":rowdata["reportId"],"memberId":""};
            window.top.openExaminationReport(param);
        }
        if(rowdata["type"] == "0") { 
            OpenCoursecourseTaskList({	"id" : rowdata[ "employeeid"] ,
                "courseId" : rowdata[ "courseId"] 
                
            })
        }
    }


    function openQuestionnarieViewFunc(target) {
        openQuestionnarieView({"id": $(target).attr("questionnaireid") ,"memid":  $(target).attr("memid")});
    }	
    
    var g_trainClassId = null;
    g_docReady = (function() {
        $("#meber_clear").click(function(){
            $(".filter_cell").val("");
        }
        ); 
        g_trainClassId = GetRequest()["id"];
        $.contextMenu({
            trigger : 'left',
            selector : '#addMember',
            build : function($trigger, e) {

                var itemsAry = {};
                itemsAry["_1"] = {
                    name :"<spring:message code='4000_25'/>",
                };
                itemsAry["_2"] = {
                    name :"<spring:message code='4000_26'/>",
                };
                itemsAry["_3"] = {
                    name : ""+getLanguage("auto_1588")+"",
                };
                    

                return {
                    callback : function(key, options) {
                        if (key == "_1") {

                            OpenselecteEmployee(function(data){
                                
                                var param = {
                                        "datas" : JSON.stringify(data),
                                        "id" : g_trainClassId
                                    };
                                    PostRequest("/mainFrame/trainWeb/studyGroup/addMember", function(data) {
                                        if (data["result"] == 'Failed') {
                                                
                                        } else { 
                                            reloadmemberjqgrid();
                                        }
                                    }, param);
                            }); 
                        }
                        if (key == "_2") {
                            OpenSelecteMulDep(function(data) {
                                
                                var param = {
                                        "datas" :JSON.stringify(data),//多选添加，数组后台解析
                                        "id" : g_trainClassId
                                    };
                                PostRequest( "/mainFrame/trainWeb/studyGroup/addMember_Department", function(data) {
                                    if (data["result"] == 'Failed') {
                                            
                                    }else{ 
                                        reloadmemberjqgrid();
                                    }
                                }, param);
                            });
                            
                        }
                        if (key == "_3") {

                            OpenselecteQuarters(function(data) {
                                
                                if(data.length == 0) return;
                                
                                var param = {
                                        "datas" : JSON.stringify(data),
                                        "id" : g_trainClassId
                                    }; 
                                PostRequest( "/mainFrame/trainWeb/studyGroup/addMember_Quarters",
                                    function(data) {
                                        if (data["result"] == 'Failed') {
                                            OpenMsgDlg(data["param"]);

                                        } else {
                                            reloadmemberjqgrid();
                                        }
                                    }, param);
                                                                            
                            }, {"isMult":"1" });

                        }
                    },
                    items : itemsAry

                };
            }
        });

        
        $("#MemberTable").jqGrid( {
            url : '/mainFrame/trainWeb/studyGroup/queryMember',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify([ 'id','ownerid', 'type', 'name', 'createtime','oper', 'eid']),
                "idcolumn" : "id"
            },
                shrinkToFit: false,
            colNames : ['id','ownerid',
                    '<spring:message code="x_0019"/>', 
                    '<spring:message code="4000_16"/>',
                    '<spring:message code="4000_27"/>',
                    '<spring:message code="4000_07"/>',],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        editable : true,hidden:true
                    },
                    {
                        name : 'ownerid',
                        width : 200,
                        editable : true,hidden:true
                    },
                    {
                        name : 'type',
                        width :200
                    },
                    {
                        name : 'name',
                        width : 200
                    },	{
                        name : 'createtime',
                        width : 200,
                    },
                    {
                        name : 'oper',
                        width : 200,
                        title:false,
                        formatter : function(cellvalue, options, rowObject) {
                        
                            var delFunc = "onclick=deleteMember(this)";
                            var lookFunc = "onclick=openMemberTaskFunc(this)";
                            return  '<div class="btn-group" >' +
                                "<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc +" rowid= '" + rowObject[6]+" 'user= '" + rowObject[3]+" 'rowtype= '" + rowObject[2] + "' taskid= '" + rowObject[1] + "'>"+getLanguage("auto_2008")+"</button>"+
                                "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
                                +"</div>"
                            ;
                        }
                    }],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50,100 ],
            pager : $("#MemberTablenav"),
            multiselect : true,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    resizeTabelPageStyle("MemberTablenav");
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#MemberTable") .jqGrid( 'navGrid', "#MemberTablenav", { 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            editfunc : function() {
                    
            },
            addfunc : function() {
                    
            },
            del : true,
            delfunc : function() {
                var $jqgried = $("#MemberTable");
                var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                var param = {
                    "ids" : JSON.stringify(selectid),
                    "ownerid" : g_trainClassId
                };
                OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
                    
                    PostRequest(
                            "/mainFrame/trainWeb/studyGroup/deleteMember",
                            function(data) {

                                if (data["result"] == "success") {
                                    reloadmemberjqgrid();

                                } else {
                                    OpenMsgDlg(data["param"]);
                                }
                            }, param);
                    
                }, param);
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

        setJqgridWidthAutoAttr("MemberTable", "MemberTablenav");
            
        reloadmemberjqgrid();
        
        $(window).resize(function() {
            $(window).unbind("onresize");
                
            $(window).bind("onresize", this);
        });
        $("#meber_query").click(function(){
            reloadmemberjqgrid();
        });


        $("#importMember_class").click(function () {

            window.top.openImportModuleDlg(function (file, moduleCallBack) {

                var formData = new FormData();
                formData.append("fromFile", file);
                formData.append("token", sGet("token"));
                formData.append("importType", "fromStudyGroup");
                formData.append("id", g_trainClassId);

                PostRequestPlugin({
                    src: "/mainFrame/trainWeb/importStudentsDataFile ",
                    processData: false,
                    contentType: false,
                    needshowloading: true,
                    data: formData,
                    callback: function (data = {}) {

                        if (data["result"] == 'Failed') {
                            OpenBigMsgDlg(data["param"]);

                        } else if (data["result"] == 'success') {
                            reloadmemberjqgrid();//刷新表格
                            OpenMsgDlg(getLanguage("auto_1474"));
                        }

                        if (moduleCallBack) {
                            moduleCallBack();
                        }

                    }
                })

            }, {
                "downloadModuleDesc": getLanguage("z_0291"),
                "downloadModuleLink": "/mainFrame/trainWeb/downloadStuModule",
                "chooseFileModuleDesc": getLanguage("z_0292"),
            })
        });




        //任务进度详情查看窗口
        $("#taskDlg-table").jqGrid({
            url : '/mainFrame/trainWeb/Course/queryTask_Member',
            datatype : 'local',
            mtype : 'post',
            autoWidth:true,
            height : 500,
            width : getContentWidth()-200,
            postData : {
                "querycolumn" : JSON.stringify([ 'id',
                    'type', 'name',"process", 'oper' ,'typecode' ]),
                "idcolumn" : "id"
            },
            colNames : [ 'ID', ''+getLanguage('0000_root')+'', ''+getLanguage('4000_42')+'',''+getLanguage('auto_2072')+'%', ''+getLanguage('4000_07')+'' 
                    ,'typecode' ],
            colModel : [ {
                name : 'id',
                hidden : true,
                sorttype : "int",
                editable : true,
            },{
                name : 'type',
            }, {
                name : 'name',
            }, {
                name : 'process',
            },{
                name : 'oper',
                title:false,
                formatter : function(cellvalue,
                        options, rowObject) {
                
                    if(rowObject[1]!=""+getLanguage("examinationtask")+""){
                        return '--';
                    }
                    //打开详细报告
                    var detailFunc = "onclick=openDetailReport(this)";
                    return  '<div class="btn-group" >' +
                    
                    "<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " reportId= '"+ options.rowId + "'  >"+getLanguage("auto_2008")+"</button></div>"
                        +"</div>";
                }
            } ,{
                name : 'typecode',
            }
            ],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],			
            sortname:"code",
            sortorder:'asc',
            pager : $("#taskDlg-table-pager"),
                
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#taskDlg-table").jqGrid('navGrid',"#taskDlg-table-pager",
                { //navbar options
                    edit :false,
                    editicon : 'ace-icon fa fa-pencil blue',
                    add : false,
                    addicon : 'ace-icon fa fa-plus-circle purple',
                    search : false,
                    editfunc : function() { 
                    },
                    addfunc : function() { 
                
                    },
                    del : false,
                    delfunc : function() { 
                    },
                    delicon : 'ace-icon fa fa-trash-o red',
                    refresh : true,
                    refreshicon : 'ace-icon fa fa-refresh green'
                });
        $("#taskListDlg").dialog(
                {
                    closeText : ""+getLanguage("0000_close")+"",
                    autoOpen : false,
                    width :getContentWidth()-100,
                    modal : true,
                    appendTo:"form",
                    resizable : true,
                    title : ""+getLanguage("auto_2075")+"",
                    buttons : [
                            {
                                text : "<spring:message code='0000_ok'/>",
                                "class" : "btn btn-primary btn-minier",
                                click : function() { 
                                }
                            },
                            {
                                text : "<spring:message code='0000_cancle'/>",
                                "class" : "btn btn-default btn-minier",
                                click : function() {
                                    $(this).dialog("close");
                                }
                            } ],
                    close : function() {
                    }
                });
        //部门类型成员 人员列表
        $("#taskDepDlg-table").jqGrid(
                        {
                            url : '/mainFrame/trainWeb/trainClass/queryTaskProcess',
                            datatype : 'local',
                            mtype : 'post',
                            autoWidth:true,
                            height : parent.innerHeight - 325,
                            width : parent.getContentWidth()-230,
                            postData : {
                                "querycolumn" : JSON.stringify([ 'id','employeeid','taskid','employee',
                                        'name','type',"typetext", 'process','reportId','courseId','oper'  ]),
                                "idcolumn" : "id"
                            },
                            colNames : [ 'ID','employeeid','taskid',''+getLanguage('2001_11')+'', ''+getLanguage('auto_2071')+'', ''+getLanguage('0000_root')+'id',''+getLanguage('0000_root')+'',''+getLanguage('auto_2072')+'%' ,'reportId','courseId',''+getLanguage('4000_07')+''
                                        ],
                            colModel : [ {
                                name : 'id',
                                hidden : true,
                                
                                editable : true,
                            },
                            {
                                name : 'employeeid',	hidden : true
                            },
                            {
                                name : 'taskid',	hidden : true
                            },
                            
                            {
                                name : 'employee',
                            },
                            {
                                name : 'name',
                            },
                            {
                                name : 'type',	hidden : true
                            },
                            {
                                name : 'typetext',
                            },
                            {
                                name : 'process',
                            },
                            {
                                name : 'reportId',hidden : true
                            },
                            {
                                name : 'courseId',hidden : true
                            },
                            
                            {
                                name : 'oper',
                                title:false,
                                formatter : function(cellvalue,
                                        options, rowObject) {
                                
                                    if(IsNull(rowObject[8] ) && IsNull(rowObject[9]) || rowObject[7] == "0")
                                        {
                                        return "";
                                        }
                                    //打开详细报告
                                    var detailFunc = "onclick=openDetailReport(this)";
                                    //如果为考试类型则添加详细报告按钮
                                    return  '<div class="btn-group" >' +
                                    
                                    "<button  type='button'  class='btn btn-primary btn-sm'  " + detailFunc + " rowid= '"+ options.rowId + "'  >"+getLanguage("auto_2008")+"</button></div>"
                                        +"</div>"
                                    ;
                                }
                            } 
                            ],
                            viewrecords : true,
                            rowNum : 30,
                            rowList : [ 30, 50, 100 ],
                            sortname:"code",
                            sortorder:'asc',
                            pager : $("#taskDepDlg-table-pager"),
                                
                            loadComplete : function() {
                                var table = this;
                                setTimeout(function() {
                                    updatePagerIcons(table);
                                }, 0);
                            }
                        });

        $("#taskDepDlg-table").jqGrid('navGrid',"#taskDepDlg-table-pager",
                { //navbar options
                    edit :false,
                    editicon : 'ace-icon fa fa-pencil blue',
                    add : false,
                    addicon : 'ace-icon fa fa-plus-circle purple',
                    search : false,
                    editfunc : function() { 
                    },
                    addfunc : function() { 
                
                    },
                    del : false,
                    delfunc : function() { 
                    },
                    delicon : 'ace-icon fa fa-trash-o red',
                    refresh : true,
                    refreshicon : 'ace-icon fa fa-refresh green'
                });
        $("#taskDepListDlg").dialog(
                {
                    closeText : ""+getLanguage("0000_close")+"",
                    autoOpen : false,
                    width :parent.getContentWidth()-200,
                    height: parent.innerHeight - 100,
                    modal : true,
                    appendTo:"form",
                    resizable : true,
                    title : getLanguage("auto_1697"),
                    buttons : [
                            {
                                text : "<spring:message code='0000_cancle'/>",
                                "class" : "btn btn-default btn-minier",
                                click : function() {
                                    $(this).dialog("close");
                                }
                            } ],
                    close : function() {
                    }
                });
        
        
        if(!IsNull(parent.resizePage3Pageframe)) {
            parent.resizePage3Pageframe();
        }
    });

    function reloadmemberjqgrid() {
        
        $("#MemberTable").jqGrid('appendPostData', {
            "id" : g_trainClassId,
            "filter_name":$("#filter_name").val()
        });

        $("#MemberTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
</script>
</body>
</html>
