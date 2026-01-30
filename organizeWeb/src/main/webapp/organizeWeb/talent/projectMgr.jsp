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
    <%@ include file="../../commonResource/jsp/asynhead.jsp"%>

    <div class="container-fluid  form-horizontal " style="margin-top: 5px;">
        <div class="row-fluid form-group">
            <div class="col-md-3">
                <div class="row-fluid ">
                    <label class="col-md-2 control-label no-padding-right"> 
                        <spring:message code="4000_42"/>:
                    </label>
                    <div class="col-md-10">
                        <input type="text" id="filter_name" class="col-md-12 filter_cell" />
                    </div>
                </div>
            </div> 
            <div class="col-md-3">
                    <button class="newBtn btn-search btn-sm"  type='button' id="query">
                        <spring:message code="0000_query" />
                    </button>
                    <button class="newBtn btn-reset btn-sm"  type='button' id="clear">
                        <spring:message code="0000_clear" />
                    </button>
                    <button class="newBtn btn-add btn-sm"  type='button' id="addPro">
                        <spring:message code="3000_43" />
                    </button>
            </div>
        </div>
    </div>


    <table id="projectTable"></table>
    <div id="projectTable_nav"></div>

    
</form>


<script type="text/javascript">

    var parentId = null;

    g_docReady = (function() {

        parentId = GetRequest()["id"];

        
        $("#projectTable").jqGrid( {
            url : '/mainFrame/trainWeb/cert/queryTrainPlanTask',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify([ 'id','name', 'typeid', 'type','startTime','endTime','createBy','createTime', 'studyGroupId']),
                "idcolumn" : "id"
            },
            shrinkToFit: false,
            colNames : ['id','<spring:message code="4000_16"/>', 'typeid','<spring:message code="auto_1667"/>','<spring:message code="0000_starttime"/>','<spring:message code="0000_endtime"/>','<spring:message code="4000_04"/>','<spring:message code="4000_05"/>', '<spring:message code="4000_07"/>',],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        editable : true,hidden:true
                    },
                    {
                        name : 'name',
                        width : 200,
                    },
                    {
                        name : 'typeid',
                        width :200,
                        hidden:true
                    },
                    {
                        name : 'type',
                        width : 200
                    },{
                        name : 'startTime',
                        width : 200,
                        formatter : function(cellvalue, options, rowObject) {
                            return  timeNumberToDate(cellvalue,true)
                        }
                    },{
                        name : 'endTime',
                        width : 200,
                        formatter : function(cellvalue, options, rowObject) {
                            return  timeNumberToDate(cellvalue,true)
                        }
                    },{
                        name : 'createBy',
                        width : 200
                    },{
                        name : 'createTime',
                        width : 200,
                        formatter : function(cellvalue, options, rowObject) {
                            return  timeNumberToDate(cellvalue,true)
                        }
                    },{
                        name : 'oper',
                        width : 200,
                        title:false,
                        formatter : function(cellvalue, options, rowObject) {
                        
                            var delFunc = "onclick=deleteMember(this)";
                            var lookFunc = "onclick=openProjectFunc(this)";
                            return  '<div class="btn-group" >' +
                                "<button   type='button' class='btn btn-primary btn-sm'  " + lookFunc +" rowid= '" + options.rowId+"'taskid='" + rowObject[8]+"'title= '" + rowObject[1] + "'>"+getLanguage("auto_2086")+"</button>"+
                                "<button   type='button' class='btn btn-primary btn-sm'  " + delFunc + " rowid= '" + options.rowId + "' >"+getLanguage("0000_title_del")+"</button>"
                                +"</div>"
                            ;
                        }
                    }],
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50,100 ],
            pager : $("#projectTable_nav"),
            multiselect : true,
            sortname:"name",
			sortorder:'desc',
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    resizeTabelPageStyle("projectTable_nav");
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#projectTable") .jqGrid( 'navGrid', "#projectTable_nav", { 
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : true,
            delfunc : function() {
                var $jqgried = $("#projectTable");
                var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    return;
                }
                var param = {
                    "ids" : JSON.stringify(selectid),
                    "id" : parentId
                };
                getPublish(
                    function () {
                        OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(param){
                            
                            PostRequest( "/mainFrame/trainWeb/cert/deleteTrainPlanTask",
                                    function(data) {

                                        if (data["result"] == "success") {
                                            reloadjqgrid();

                                        } else {
                                            OpenMsgDlg(data["param"]);
                                        }
                                    }, param);
                            
                        }, param);
                        
                    }
                )
                
            },
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

        setJqgridWidthAutoAttr("projectTable", "projectTable_nav");
            
        reloadjqgrid();

        $(window).resize(function() {
            $(window).unbind("onresize");
                
            $(window).bind("onresize", this);
        });
       

        if(!IsNull(parent.resizePage4Pageframe)) {
            parent.resizePage4Pageframe();
        }
    });

    function openProjectFunc(target) {

        PostRequest("/mainFrame/trainWeb/cert/queryTalentTrainInfo",function(res) {	

            let publish = res.state == 'publish' ? 1 : 0
            let backid = guidGenerator();
            sAdd(backid, "/mainFrame/organizeWeb/talent/talent.jsp?id="+parentId);
            sessionStorage.setItem('studyProjectPubState',publish)

            parent.AddItem("trainWeb/studyProject/studyProject.jsp?id="+$(target).attr("taskid")+ "&iskill=" + true+ "&pubState=" + publish + "&backid=" + backid + "&type=forTalent",
                getTopTitle()+"/"+  $(target).attr("title"),false );//添加时间戳，使得src变化重新加载iframe
            
        }, {"id": parentId  })
        
    }
    function getPublish(callBack) {
        if (!hasRight("_OTSmgr_TalentTrain_Detail_MGR") ) {
            OpenMsgDlg("<spring:message code='0000_permission'/>");
            return;
        }
        PostRequest("/mainFrame/trainWeb/cert/queryTalentTrainInfo",function(res) {	
            let publish = res.state == 'publish' ? true :false
            if(publish){
                OpenMsgDlg(getLanguage('z_0827'))
                return
            }else{
                callBack()
            }
        }, {"id": parentId  })
    }

    $("#addPro").click(function(){
        getPublish(function (params) {
            let url = '/mainFrame/trainWeb/studyGroup/queryStudyGroup'
            let	type = 'type_skill_addTask'
            let	postData = {
                querycolumn: JSON.stringify(['id','code','name','type','startTime','endTime','createBy','createTime','isClose']),
                idcolumn: "id",
                sidx: "createTime",
                sord: 'desc',
                state:1,
            }
            let	labelList=[
                {label:'<spring:message code="auto_638" />'}, 
                {label:'<spring:message code="z_0573" />',width:150}, 
                {label:'<spring:message code="4000_02" />',width:150}, 
                {label:'<spring:message code="0000_starttime" />'}, 
                {label:'<spring:message code="0000_endtime" />'}, 
                {label:'<spring:message code="4000_04" />'}, 
                {label:'<spring:message code="4000_05" />'}, 
                {label:'<spring:message code="auto_2083" />'}
                                
            ]
            let filterLbale = [{label:'<spring:message code="auto_638" />',key:'code'},{label:'<spring:message code="z_0573" />',key:'name'}]
            
            InitselectTableControl(function (data) {
                console.log('data',data);
                let _param = {
                    id:parentId,
                    ids:JSON.stringify(data.map(el=>{ return el.id}))
                }

                PostRequest( "/mainFrame/trainWeb/cert/addTrainPlanTask",
                    function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        } else {
                            reloadjqgrid();
                        }
                    }, _param);

            },url, type, postData, labelList,filterLbale,'<spring:message code="z_0572" />','multi',{})
        })
        
    });

    $("#query").click(function(){
        reloadjqgrid();
    });

    $("#clear").click(function(){
        $(".filter_cell").val("");
    });
    

    function reloadjqgrid() {

        $("#projectTable").jqGrid('appendPostData', {
            "name" :$("#filter_name").val(),
            "id" :parentId
        });

        $("#projectTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }
    
    
    function deleteMember(target) {
        var array = [];
        array.push($( target).attr("rowid"));
        if (array.length == 0) {
            return;
        }
        let param = { 
            "ids": JSON.stringify(array),
            "id": parentId
        };
        getPublish(function () {
            OpenConfirmDlg(""+getLanguage("auto_1630")+"", function(res){
            
                PostRequest( "/mainFrame/trainWeb/cert/deleteTrainPlanTask",
                        function(data) { 
                            if (data["result"] == "success") {
                                reloadjqgrid(); 
                            } else {
                                OpenMsgDlg(data.param);
                            }
                        }, res);
                
            }, param);
        })
        
    };

    
    
</script>
</body>
</html>
