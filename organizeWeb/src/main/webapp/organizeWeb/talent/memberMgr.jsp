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
            "ownerid": g_talentId
        };
        OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(res){
            
            PostRequest( "/mainFrame/trainWeb/cert/deleteMember",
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
        console.log('target',target);
        openTalentMemberDetail(function () {
            
        },{memberId:$(target).attr('memid'),id:$(target).attr('rowid')})
    }


    var g_talentId = null;
    g_docReady = (function() {

        g_talentId = GetRequest()["id"];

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
                                
                                let param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : g_talentId
                                };
                                PostRequest("/mainFrame/trainWeb/cert/addMember", function(data) {
                                    if (data["result"] !== 'Failed') {
                                        reloadmemberjqgrid();
                                    }else if(data.result == 'Failed' && data.param){
                                        OpenMsgDlg(data.param)
                                    }else{
                                        OpenMsgDlg(getLanguage('auto_1440'))
                                    }
                                }, param);
                            }); 
                        }
                        if (key == "_2") {
                            OpenSelecteMulDep(function(data) {
                                
                                let param = {
                                        "datas" :JSON.stringify(data),//多选添加，数组后台解析
                                        "id" : g_talentId
                                    };
                                PostRequest( "/mainFrame/trainWeb/cert/addMember_Department", function(data) {
                                    if (data["result"] !== 'Failed') {
                                        reloadmemberjqgrid();
                                    }else if(data.result == 'Failed' && data.param){
                                        OpenMsgDlg(data.param)
                                    }else{
                                        OpenMsgDlg(getLanguage('auto_1440'))
                                    }
                                }, param);
                            });
                            
                        }
                        if (key == "_3") {

                            OpenselecteQuarters(function(data) {
                                
                                if(data.length == 0) return;
                                
                                let param = {
                                    "datas" : JSON.stringify(data),
                                    "id" : g_talentId
                                }; 
                                PostRequest( "/mainFrame/trainWeb/cert/addMember_Quarters",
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
            url : '/mainFrame/trainWeb/cert/queryMember',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify([ 'id','ownerid', 'type', 'name', 'createtime','oper']),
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
                                "<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc +" rowid= '" + rowObject[1]+" 'user= '" + rowObject[3]+" 'rowtype= '" + rowObject[2] + "' memid= '" + rowObject[0] + "'>"+getLanguage("auto_2008")+"</button>"+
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
                    "ownerid" : g_talentId
                };
                OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
                    
                    PostRequest( "/mainFrame/trainWeb/cert/deleteMember",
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
                formData.append("importType", "fromTalentTrain");
                formData.append("id", g_talentId);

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




       
        if(!IsNull(parent.resizePage3Pageframe)) {
            parent.resizePage3Pageframe();
        }
    });

    $("#meber_clear").click(function(){
        $(".filter_cell").val("");
    });

    function reloadmemberjqgrid() {
        
        $("#MemberTable").jqGrid('appendPostData', {
            "id" : g_talentId,
            "filter_name":$("#filter_name").val()
        });

        $("#MemberTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
</script>
</body>
</html>
