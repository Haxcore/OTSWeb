<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
<style>
    .subMembers{
        overflow: scroll;
    }
    .subMembers::-webkit-scrollbar{ /*滚动条优化*/
        width:0px;
        height:5px;
    }
    .subMembers::-webkit-scrollbar-track-piece {
        background: none !important;
    }
</style>
<form >
    <div id="faultManageIdDlg" style="display: none;">
        <div id="seniorFault_Nav">

            <el-tabs v-model="activeName" type="card" @tab-click="handleClick">
                <el-tab-pane label="<spring:message code='z_0521'/>" name="standard">
                    <el-button type="primary" plain icon="el-icon-magic-stick" size="mini" style="margin-bottom: 20px;"
                        @click="loadingFalut" >
                        <spring:message code='x_0327'/>
                    </el-button>
                    <div class="tab-pane active" id="panel-1">
                        <table id="standardFalutTable"></table>
                        <div id="standardFalutTable_nav"></div>
                    </div>
                </el-tab-pane>
                <el-tab-pane label="<spring:message code='x_0328'/>" name="senior">
                    <el-tabs v-model="panel2" @tab-click="handleClickPanel2">
                        <el-tab-pane label="<spring:message code='x_0329'/>" name="first">
                            <el-button type="primary" plain icon="el-icon-magic-stick" size="mini" style="margin-bottom: 20px;"
                                @click="loadingFalut" 
                            ><spring:message code='x_0327'/></el-button>
                           
                            <table id="commonFalutTable"></table>
                            <div id="commonFalutTable_nav"></div>
                        </el-tab-pane>
                        <el-tab-pane label="<spring:message code='x_0330'/>" name="second">
                            <el-button type="primary" plain icon="el-icon-magic-stick" size="mini" style="margin-bottom: 20px;"
                                @click="loadingFalut" >
                                <spring:message code='x_0327'/>
                            </el-button>
                            <table id="comboFalutTable"></table>
                            <div id="comboFalutTable_nav"></div>
                        </el-tab-pane>
                    </el-tabs>
                </el-tab-pane>

              </el-tabs>
        </div>

    </div>
</form>



<script type="text/javascript" language="javascript">

	var faultMgrCallBack = null;
	var faultMgrParam = null;
    var g_faultMgrInner = false;
    var g_falutMgrDlg = null;
    var seniorFaultVue = null

    function OpenFaultManageInner(callBack,param) {
        // console.log('故障管理Inner====>',param);
		faultMgrCallBack = callBack;
		faultMgrParam = param;

        if (!g_faultMgrInner) {
            g_faultMgrInner = true;
            
            seniorFaultVue = new Vue({
                el: "#seniorFault_Nav",
                data() {
                    return {
                        activeName:'standard',
                        panel2: 'first',
                        ptype:1,
                        tableName:'standardFalutTable',
                    }
                },
                methods: {
                    loadingFalut(){
                        let _this = this
                        let list= [...faultMgrParam.userList]
                        let list2 = list.map(val=>{return val.id})
                        let selList = GetSelectRowsList(this.tableName)

                        if(!selList || selList.length <=0){
                            this.$message.error(getLanguage('x_0331'));
                            return
                        }
                        let postParam = {
                            eids:JSON.stringify(list2),
                            groups :JSON.stringify(selList),
                            projectname:faultMgrParam.projectName,
                            ptype :this.ptype,
                            taskid :faultMgrParam.taskid
                        }

                        PostRequest("/mainFrame/trainWeb/Course/publishOTSConfig",   function(data){
                            if(data.result == 'success'){
                                _this.$message.success(getLanguage('x_0332'))
                                reloadTaskjqgrid(_this.tableName);
                            }else{
                                let msg = data.param ?  data.param : getLanguage('x_0333');
                                _this.$message.error(msg)
                                
                            }
                            $("#"+_this.tableName).jqGrid('resetSelection')
                        },postParam);
                    },
                    handleClick(tab, event){

                        if(tab.name === "standard"){
                            this.tableName = 'standardFalutTable'
                            this.ptype = 1
                            renderStandarTable()
                        }else if(tab.name === "senior"){
                            setTimeout(()=>{
                                this.panel2 = 'first'
                                this.tableName = 'commonFalutTable'
                                this.ptype = 2
                                renderCommonTable()
                            },100)
                            
                          
                        }

                    },
                    handleClickPanel2(tab, event) {

                        if(tab.name === "second"){
                            this.tableName = 'comboFalutTable'
                            this.ptype = 3
                            renderComboTable()

                        }else if(tab.name === "first"){
                            this.tableName = 'commonFalutTable'
                            this.ptype = 2
                            renderCommonTable()

                        }

                    },
                    initState(){
                        this.activeName ='standard'
                        this.ptype = 1
                        this.tableName = 'standardFalutTable'
     
                    },
                }

            });			
			
            g_falutMgrDlg = $("#faultManageIdDlg").dialog({
                autoOpen: false,
                width:getClientWidth()/1.65,
                title: getLanguage('x_0334'),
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
                                faultMgrCallBack()
                                g_falutMgrDlg.dialog("close");
                                seniorFaultVue.initState()
                            }
                        },{
                            text:"<spring:message code='0000_cancle'/>",
                            "class": "btn  btn-minier",
                            click: function () {
                                faultMgrCallBack()
                                g_falutMgrDlg.dialog("close");
                                seniorFaultVue.initState()

                            }
                        },
                        
                    ],/* 按钮 */
                close: function () {
                    faultMgrCallBack()
                    seniorFaultVue.initState()
                }
            });

        }

		renderStandarTable()

        g_falutMgrDlg.dialog("open");

        return false;
    }
    
    
    
    // 标准故障
    function renderStandarTable(params) {
        
        $("#standardFalutTable").jqGrid({
            url: '/mainFrame/trainWeb/Course/queryOTSStandardFault',
            datatype: 'local',
            mtype: 'post',
            height: getContentHeight() / 1.7,
            width: getClientWidth()/1.75,
            postData: {
                "querycolumn": JSON.stringify([ 'id', 'name', 'desc', 'content', 'type','members','oper']),
                "idcolumn": "id",
                "projectName":faultMgrParam.projectName,
                "taskid" :faultMgrParam.taskid,
            },
            colNames: ['ID',
                getLanguage('x_0335'),
                getLanguage('x_0336'),
                getLanguage('auto_2188'),
                getLanguage('x_0337'),
                getLanguage('x_0338'),
                '<spring:message code="4000_07" />',
            ],
            colModel: [
                {
                    name: 'id',
                    width: 60,
                    hidden: true,
                    editable: true
                },{
                    name: 'name',
                    width: 100
                },{
                    name: 'desc',
                    width: 100
                }, {
                    name: 'content',
                    width: 100
                },{
                    name: 'type',
                    width: 70
                },{
                    name: 'members',
                    width: 280,
                    formatter : function(cellvalue) { 
                        return '<div class="subMembers">' + cellvalue + "</div>";
                    }
                },
                {
                    name : 'oper',
                    title: false,
                    formatter : function(cellvalue, options, rowObject) {
                        
                        var clickLoad = "onclick=handleLoading(this,0)";
                        var clickCancel = "onclick=handleLoading(this,1)";
                        return '<div class="btn-group" >' + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickLoad + " rowid= '" + options.rowId + "' >"+getLanguage('x_0339')+"</button>"
                                + "</div><div class='btn-group' >" + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickCancel + " rowid= '" + options.rowId + "' >"+getLanguage('0000_cancle')+"</button>"
                                + "</div>";
                    }
                }, 

            ],
            viewrecords: true,
            rowNum: 30,
            rowList: [30, 50, 100],
            sortname: "ename",
            sortorder: 'desc',

            pager: $("#standardFalutTable_nav"),
            multiselect: true,
            loadComplete: function () {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#standardFalutTable").jqGrid('navGrid',"#standardFalutTable_nav",{
            add : false,
            edit : false,
            del : false,
            search : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
        reloadTaskjqgrid('standardFalutTable')
    }
   
    // 通用故障
    function renderCommonTable(params) {
        $("#commonFalutTable").jqGrid({
            url: '/mainFrame/trainWeb/Course/queryOTSAdvancedGeneralFault',
            datatype: 'local',
            mtype: 'post',
            height: getContentHeight() / 1.7,
            width: getClientWidth()/1.75,
            postData: {
                "querycolumn": JSON.stringify([ 'id', 'name', 'desc', 'type', 'members','oper']),
                "idcolumn": "id",
                "projectName":faultMgrParam.projectName,
                "taskid" :faultMgrParam.taskid,
            },
            colNames: ['ID',
                getLanguage('x_0335'),
                getLanguage('x_0336'),
                getLanguage('x_0337'),
                getLanguage('x_0338'),
                '<spring:message code="4000_07" />',
            ],
            colModel: [
                {
                    name: 'id',
                    width: 60,
                    hidden: true,
                    editable: true
                },{
                    name: 'name',
                    width: 100
                },{
                    name: 'desc',
                    width: 100
                }, {
                    name: 'type',
                    width: 70
                },{
                    name: 'members',
                    width: 280,
                    formatter : function(cellvalue) { 
                        return '<div class="subMembers">' + cellvalue + "</div>";
                    }
                },
                {
                    name : 'oper',
                    title: false,
                    formatter : function(cellvalue, options, rowObject) {
                        
                        var clickLoad = "onclick=handleLoading(this,0)";
                        var clickCancel = "onclick=handleLoading(this,1)";
                        return '<div class="btn-group" >' + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickLoad + " rowid= '" + options.rowId + "' >"+getLanguage('x_0339')+"</button>"
                                + "</div><div class='btn-group' >" + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickCancel + " rowid= '" + options.rowId + "' >"+getLanguage('0000_cancle')+"</button>"
                                + "</div>";
                    }
                }, 

            ],
            viewrecords: true,
            rowNum: 30,
            rowList: [30, 50, 100],
            sortname: "ename",
            sortorder: 'desc',

            pager: $("#commonFalutTable_nav"),
            multiselect: true,
            loadComplete: function (e) {
                console.log('加载完成',e);
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#commonFalutTable").jqGrid('navGrid',"#commonFalutTable_nav",{
            add : false,
            edit : false,
            del : false,
            search : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
        reloadTaskjqgrid('commonFalutTable')
    }

    // 程度故障
    function renderComboTable(params) {
        $("#comboFalutTable").jqGrid({
            url: '/mainFrame/trainWeb/Course/queryOTSAdvancedDegreeFault',
            datatype: 'local',
            mtype: 'post',
            height: getContentHeight() / 1.7,
            width: getClientWidth()/1.75,
            postData: {
                "querycolumn": JSON.stringify([ 'id', 'name', 'desc', 'type', 'members','oper']),
                "idcolumn": "id",
                "projectName":faultMgrParam.projectName,
                "taskid" :faultMgrParam.taskid,
            },
            colNames: ['ID',
                getLanguage('x_0335'),
                getLanguage('x_0336'),
                getLanguage('x_0337'),
                getLanguage('x_0338'),
                '<spring:message code="4000_07" />',
            ],
            colModel: [
                {
                    name: 'id',
                    width: 60,
                    hidden: true,
                    editable: true
                },{
                    name: 'name',
                    width: 100
                },{
                    name: 'desc',
                    width: 100
                }, {
                    name: 'type',
                    width: 70
                },{
                    name: 'members',
                    width: 280,
                    formatter : function(cellvalue) { 
                        return '<div class="subMembers" >' + cellvalue + "</div>";
                    }
                },
                {
                    name : 'oper',
                    title: false,
                    formatter : function(cellvalue, options, rowObject) {
                        
                        var clickLoad = "onclick=handleLoading(this,0)";
                        var clickCancel = "onclick=handleLoading(this,1)";
                        return '<div class="btn-group" >' + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickLoad + " rowid= '" + options.rowId + "' >"+getLanguage('x_0339')+"</button>"
                                + "</div><div class='btn-group' >" + 
                                "<button  type='button' class='btn btn-primary btn-sm' " + clickCancel + " rowid= '" + options.rowId + "' >"+getLanguage('0000_cancle')+"</button>"
                                + "</div>";
                    }
                }, 

            ],
            viewrecords: true,
            rowNum: 30,
            rowList: [30, 50, 100],
            sortname: "ename",
            sortorder: 'desc',

            pager: $("#comboFalutTable_nav"),
            multiselect: true,
            loadComplete: function () {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $("#comboFalutTable").jqGrid('navGrid',"#comboFalutTable_nav",{
            add : false,
            edit : false,
            del : false,
            search : false,
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        
        reloadTaskjqgrid('comboFalutTable')
    }

    function handleLoading(target,type) {
        let list= [...faultMgrParam.userList]
        let list2 = list.map(val=>{return val.id})
        let id = $(target).attr("rowid")
        let table = seniorFaultVue.tableName
        let rowId2=$("#"+table).jqGrid("getRowData", id);

        if(type == 1){
            let user = []
            list.forEach(el=>{
                if(rowId2.members.indexOf(el.ecode) == -1){
                    user.push(el.ename)
                }
            })
            console.log('user',user);

            if(user.length){
                OpenMsgDlg(getLanguage('x_0340') + '：'+user.join());
                return
            }
        }
        let postParam = {
            eids:JSON.stringify(list2),
            groups :JSON.stringify([rowId2]),
            projectname:faultMgrParam.projectName,
            ptype :seniorFaultVue.ptype,
            taskid :faultMgrParam.taskid
        }

        let url="";
        let successDesc="";
        let failDesc="";
        if(type === 0){
            url="/mainFrame/trainWeb/Course/publishOTSConfig";
            successDesc=getLanguage('x_0332');
            failDesc=getLanguage('x_0333');
        }else{
            url="/mainFrame/trainWeb/Course/cancelOTSConfig";
            successDesc=getLanguage('x_0341');
            failDesc=getLanguage('x_0342');
        }

        PostRequest(url, function(data){
            if(data.result == 'success'){
                OpenMsgDlg(successDesc);
                reloadTaskjqgrid(table);

            }else{
                let msg = data.param ?  data.param : failDesc;
                OpenMsgDlg(msg);
            }
            $("#"+seniorFaultVue.tableName).jqGrid('resetSelection')
        },postParam);
    }
    
    //获取选中行数据
	function GetSelectRowsList(gridID){
		var rowIds = $("#"+gridID).jqGrid("getGridParam", "selarrrow");
		var selectRowData=[];
		for (var k = 0; k < rowIds?.length; k++) {
			var rowData=$("#"+gridID).jqGrid('getRowData', rowIds[k]); 
			selectRowData.push(rowData);
		}
		return selectRowData;
    }
    
    function reloadTaskjqgrid(table,param) {
        $("#"+table).jqGrid('clearGridData');
        $("#"+table).jqGrid('appendPostData', {
            "taskid" :faultMgrParam.taskid,
            ...param
        });
        $("#"+table).jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

</script>
