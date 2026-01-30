<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0012" /></title>
    <style>
        #studyProject_page{
            padding: 20px;
        }
        .filter-fluid{
            display: flex;
            justify-content: space-between;
        }
        .colItem{
            width: 25%;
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
    </style>
</head>
<body>
<form >
    <%@ include file="../../commonResource/jsp/head.jsp"%>
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    
    
    <div id="studyProject_page">
        <div class="filter-fluid">
            <div class="colItem">
                <span class="col_label"><spring:message code="z_0576" />：</span>
                <input class="col_main" type="text" v-model="filter.name">
            </div>
            <div class="colItem">
                <span class="col_label"><spring:message code="4000_02" />：</span>
                <input type="text" class="col_main" v-model="filter.type" readonly @click="openTypeTree">
                <input type="hidden" class="col_main" v-model="filter.typeid" >
            </div>
            <div class="colItem">
                <span class="col_label"><spring:message code="4000_06" />：</span>
                <select name="pulishState" class="col_main" v-model="filter.state">
                    <option value="-1" ><spring:message code="x_0004" /></option>
                    <option value="1"><spring:message code="4000_09" /></option>
                    <option value="0"><spring:message code="4000_10" /></option>
                </select>
            </div>
            <div class="colItem">
                <span class="col_label"><spring:message code="auto_2165" />：</span>
                <select name="isClose" class="col_main" v-model="filter.isClose">
                    <option value="-1" ><spring:message code="x_0004" /></option>
                    <option value="1"><spring:message code="auto_1998" /></option>
                    <option value="0"><spring:message code="auto_1725" /></option>
                </select>
            </div>
    
        </div>
        <div class="btns">
            <div class="colItem">
                <span class="col_label"><spring:message code="z_0574" />：</span>
                <input type="text" class="col_main" v-model="filter.code" >
            </div>
            <div>
                <button type='button' class="newBtn btn-search " @click="handleQuery">
                    <spring:message code="0000_query" />
                </button>
                <button type='button' class="newBtn btn-search " @click="handleClear">
                    <spring:message code="0000_clear" />
                </button>
            </div>
            
        </div>
        <div class="btnss">
            <button type='button' class="newBtn btn-search btn-sm" id="stydyP_Add" @click="handleAdd">
                <spring:message code="z_0575" />
            </button>
            <button type='button' class="newBtn btn-search btn-sm" id="cancleClose">
                <spring:message code="auto_2167" />
            </button>
            <button type='button' class="newBtn btn-search btn-sm" id="closed_btn">
                <spring:message code="auto_2168" />
            </button>
            <button type='button' class="newBtn btn-search btn-sm" id="turnTemplate">
                <spring:message code="auto_2169" />
            </button>
            <button type='button' class="newBtn btn-search btn-sm" id="selectFromTemplate">
                <spring:message code='x_0306'/>
            </button>
        </div>
    
        <table id="studyProjectTable"></table>
        <div id="studyProjectTable_nav"></div>
    </div>
   
    

</form>


<script type="text/javascript">

    var vuePage = null


    $(function () {

        vuePage = new Vue({
            el: "#studyProject_page",
            data() {
                return {
                    filter:{
                        name:'',
                        type:'',
                        typeid:'',
                        state: '-1',
                        isClose: '-1',
                        code:''
                    },
                    selectRowId:'',
                    formAdd:{
                        form:[
                            {
                                label:''+getLanguage('auto_2414')+'',
                                key:'name',
                                type:'text',
                                required:true,
                                requiredMsg:''+getLanguage('auto_700')+'',
                            },{
                                label:''+getLanguage('z_0578')+'',
                                key:'typename',
                                keyid:'typeid',
                                type:'openselect',
                                opentype:'commonTree',
                                commonTree:{
                                    url:'/mainFrame/trainWeb/queryTypeTree',
                                    rootid:'sgCommonTree'
                                },
                                required:true,
                                requiredMsg:''+getLanguage('auto_700')+'',
                                readonly:true,
                            },{
                                label:''+getLanguage('0000_starttime')+'',
                                key:'startTime',
                                type:'datetime', 
                            },{
                                label:''+getLanguage('0000_endtime')+'',
                                key:'endTime',
                                type:'datetime', 
                            },{
                                label:''+getLanguage('z_0579')+'',
                                key:'visible',
                                type:'radio', 
                                defaultValue:1,
                                list:[
                                    { label:''+getLanguage('z_0580')+'',value:0},
                                    { label:''+getLanguage('z_0581')+'',value:1},
                                ]
                            },{
                                label:''+getLanguage('z_0583')+'',
                                key:'intruction',
                                type:'textarea',
                                maxlength:200,
                            },{
                                label:''+getLanguage('z_0582')+'',
                                key:'fromFile',
                                keyName:'fileName',
                                type:'uploadPicture', 
                            },{
                                label:''+getLanguage('auto_1663')+'',
                                key:'isOpen',
                                type:'switch',
                                defaultValue:0,
                                on:1,
                                off:0,
                            },{
                                label:''+getLanguage('auto_1664')+'',
                                key:'wfName',
                                keyid:'wfid',
                                wfType:'ApplyAddSGroupTable',
                                type:'openselect',
                                hidden:true,
                                opentype:'selectworkFlow',
                                required:true,
                                requiredMsg:''+getLanguage('auto_700')+'',
                                readonly:true,
                            },{
                                label:getLanguage('x_0623'),
                                key:'isNeedCert',
                                type:'switch',
                                defaultValue:0,
                                on:1,
                                off:0,
                            },{
                                label:getLanguage('x_0638'),
                                key:'certName',
                                keyid:'certId',
                                type:'openselect',
                                hidden:true,
                                opentype:'commonselectTable',
                                param:{
                                    url:'/mainFrame/Organize/cert/queryTrainingCert',
                                    postData:{
                                        "querycolumn" : JSON.stringify(['id', 'code','name', 'type', 'certOrg',  'effectType', 'effectEndTime',  'profile','typeid',]),
                                        "idcolumn" : "id",
                                        "sidx": "createtime",
                                        "sord": "desc",
                                        "selectType": "forStudyGroup"
                                    },
                                    type:'StudyProjectMgr',
                                    labelList:[
                                        {label:getLanguage('auto_638'),width:180},
                                        {label:getLanguage('x_0054'),width:180},
                                        {label:getLanguage('z_0802'),width:180},
                                        {label:getLanguage('z_0806'),width:180},
                                        {label:getLanguage('z_0807'),width:200},
                                        {label:getLanguage('x_0058'),width:180},
                                    ],
			                        filterLbale :[{label:getLanguage('x_0054'),key:'name'}]
                                },
                                required:true,
                                readonly:true,
                            },
                        ],
                        dialogTitle:''+getLanguage('z_0575')+'',
                        rowNumber:2,
                        labelWidth:'150px',
                        fromType:'studyProject'
                    }
                }
            },
            mounted() {
            },
            methods: {
                handleAdd() {

                    if (!hasRight("_OTSmgr_StudyProject_Create_MGR")){
                        OpenMsgDlg(''+getLanguage('0000_permission'))
                        return
                    }
                    let _this = this
                    let form = {...this.formAdd}
                    form.edit = false
                    form.dialogTitle = ''+getLanguage('z_0575')+''
                    
                    openCreateFormControl(form, function(params) {

                        let formData = new FormData()
                        formData.append("token", sGet("token"));						        
                        formData.append("endTime",''+timeNumberToDate(params.endTime,true));
                        formData.append("intruction",''+params.intruction);
                        formData.append("isOpen",''+params.isOpen);
                        formData.append("visible", '' + params.visible);
                        formData.append("name",''+params.name);
                        formData.append("startTime",''+timeNumberToDate(params.startTime,true));
                        formData.append("typeid",''+params.typeid); 
                        formData.append("wfid",params.wfid);
                        formData.append("isNeedCert",params.isNeedCert); 
                        formData.append("certId",params.certId); 
                        formData.append("fromFile",params.fromFile); 
                        

                        var postParm={
                            src:"/mainFrame/trainWeb/studyGroup/addOrEditStudyGroup",
                            data:formData,
                            processData: false,
                            contentType: false,
                            needshowloading: true,
                            callback: function(data) {
                                if (data["result"] == "success") {
                                    reloadjqgrid();
                                    $("#openCreateFormControl").dialog("close");
                                } else {
                                    OpenMsgDlg(data["param"]);
                                }
                            },
                        };
                        PostRequestPlugin(postParm);
                    })
                },

                handleCopy(_p) {
                    let _this = this
                    openCreateFormControl(_p, function(params) {

                        console.log('params',params);
                        let formData = new FormData()
                        formData.append("token", sGet("token"));
                        formData.append("id",vuePage.selectRowId); 
                        formData.append("endTime",''+timeNumberToDate(params.endTime,true));
                        formData.append("intruction",''+params.intruction);
                        formData.append("isOpen",''+params.isOpen);
                        formData.append("visible", '' + params.visible);
                        formData.append("name",''+params.name);
                        formData.append("startTime",''+timeNumberToDate(params.startTime,true));
                        formData.append("typeid",''+params.typeid); 
                        formData.append("copyMember",''+params.copyMember); 
                        formData.append("wfid",params.wfid);
                        formData.append("fromFile",params.fromFile); 
                        formData.append("isNeedCert",params.isNeedCert); 
                        formData.append("certId",params.certId);

                        var postParm={
                            src:"/mainFrame/trainWeb/studyGroup/copyStudyGroup",
                            data:formData,
                            processData: false,
                            contentType: false,
                            needshowloading: true,
                            callback: function(data) {
                                if (data["result"] == "success") {
                                    reloadjqgrid();
                                    $("#openCreateFormControl").dialog("close");
                                } else {
                                    OpenMsgDlg(data["param"]);
                                }
                                vuePage.selectRowId = ''
                            },
                        };
                        PostRequestPlugin(postParm);
                    })
                },

                openTypeTree(){
                    let _this = this
                    OpenselectCommonTree(function(data) {
                        _this.filter.type = data.name
                        _this.filter.typeid = data.id
                    }, {
                        "url" : "/mainFrame/trainWeb/queryTypeTree",
                        "rootid" : 'sgCommonTree'
                    });
                },
                handleQuery(){
                    reloadjqgrid()
                },
                handleClear(){
                    this.filter = { 
                        name:'',
                        type:'',
                        typeid:'',
                        state: '-1',
                        isClose: '-1',
                        code:''
                    }
                },
            },
            
        })
        

        $("#studyProjectTable").jqGrid({
            url : '/mainFrame/trainWeb/studyGroup/queryStudyGroup',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify(['id', 'code', 'name', 'type', 'typeid', 'startTime', 'endTime', 'createBy', 'createTime', 'state', 'isClose', 'intruction', 'wfid', 'visible', 'isOpen', 'oper','fromFile','hasin','hasapply']),
                "idcolumn" : "id",
            },
            colNames: [ 'ID',
                '' + getLanguage('auto_638') + '',
                '' + getLanguage('z_0573') + '',
                '<spring:message code="4000_02"/>',
                "typeid",
                '' + getLanguage('0000_starttime') + '',
                '' + getLanguage('0000_endtime') + '',
                '' + getLanguage('4000_04') + '',
                '' + getLanguage('4000_05') + '',
                '' + getLanguage('4000_06') + '',
                '' + getLanguage('auto_2083') + '',
                "intruction",
                "wfid",
                "visible",
                "isOpen",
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
                },{
                    name : 'typeid',
                    width : 50,
                    hidden: true,
                },{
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
                    name : 'state',
                    width : 100,
                    label:''+getLanguage('4000_06')+'',
                },{
                    name : 'isClose',
                    width : 100,
                    sortable: false,
                    label:''+getLanguage('auto_2083')+'',
                },{
                    name : 'intruction',
                    width : 50,
                    hidden: true,
                },{
                    name : 'wfid',
                    width : 50,
                    hidden: true,
                },{
                    name : 'visible',
                    width : 50,
                    hidden: true,
                },{
                    name : 'isOpen',
                    width : 50,
                    hidden: true,
                },{
                    name : 'oper',
                    width : 100,
                    sortable: false,
                    classes: "toolTipCell",
                    title:false,
                    label:''+getLanguage('4000_07')+'',
                    formatter : function(cellvalue, options, rowObject) {

                        let Fun = "onclick=openProjectPage(this)";
                        let publishOrStop = "onclick=publishOrStop(this)";
                        let copyFun = "onclick=copyStudyGroup(this)";
                        let paramObject={};
                        for(let i=0;i<rowObject.length-1;i++){
                            paramObject[i]=rowObject[i];
                        }
                        paramObject=JSON.stringify(paramObject).replace(/"/g, '&quot;');

                        let cellParam=rowObject[9] ===''+getLanguage('4000_10') ? 0 : 1;
                        
                        return	'<div class="btn-group table-btns" >' 
                        + "<Button type='button' class='iconBtn btn-manage'  " + Fun + " public= '" + cellParam + "' rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2086")+"</span></Button>"

                        +(rowObject[9] == getLanguage('4000_10') ? 
                            "<Button type='button'  class='iconBtn btn-publish'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("z_0054")  +"</span></button>"
                            :"<Button type='button'  class='iconBtn btn-pause'' " + publishOrStop +" rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_2100")  +"</span></button>")
                        
                        + "<Button type='button' class='iconBtn btn-copy'  " + copyFun +  " rowid= '" + options.rowId + "' ><span class='toolTip-top'>"+getLanguage("auto_699")+"</span></Button>"
                                                                    
                        +"</div>"
                        ;
                    }
                }], 
            viewrecords : true,
            sortname:"createTime",
			sortorder:'desc',
            rowNum : 30,
            multiselect: true,
            rowList : [ 30, 50, 100 ],			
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
            del : hasRight("_OTSmgr_StudyProject_Delete_MGR"),
            delfunc : function() {
                var $jqgried = $("#studyProjectTable");
                var selectid = $jqgried.jqGrid('getGridParam','selarrrow');
                        if (selectid.length == 0) {
                            OpenMsgDlg(""+getLanguage("auto_2671")+"");
                            return;
                        }
                        
                OpenConfirmDlg(
                        ""+getLanguage("auto_1994")+"",
                        function() {
                            var $jqgried = $("#studyProjectTable");
                            var selectid = $jqgried.jqGrid(
                                    'getGridParam',
                                    'selarrrow');
                            if (selectid.length == 0) {
                                return;
                            }
                            // 判断是否存在发布学习项目
                            // for (var i = 0; i < selectid.length; i++) {
                            //     var e_Done = $("#studyProjectTable").jqGrid("getRowData", selectid[i]);
                            //     if (e_Done['state'] == ""+getLanguage("auto_1670")+"") {
                            //         OpenMsgDlg(""+getLanguage("auto_1995")+"");
                            //         return;
                            //     }
                            // }

                            var param = {"ids" : JSON.stringify(selectid)};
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
        setJqgridWidthAutoAttr("studyProjectTable", "studyProjectTable_nav");
        resizeGirdHeight("studyProjectTable");
        reloadjqgrid();

        $("#cancleClose").click(function(){openOrCloseTrain(1);});    // 取消结案
        $("#closed_btn").click(function(){openOrCloseTrain(0);});    // 结案

        $("#turnTemplate").click(function() {
            if (hasRight("3001_001_add")) {
                var $jqgried = $("#studyProjectTable");
                var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
                if (selectid.length == 0) {
                    OpenMsgDlg(""+getLanguage("auto_2175")+"");
                    return;
                }
                var param = {
                    "ids": JSON.stringify(selectid)
                };
                OpenConfirmDlg(""+getLanguage("auto_2178")+"", function(param) {
                    PostRequest("/mainFrame/trainWeb/studyGroup/changeToTemplate", function(data) {
                    	OpenMsgDlg(data["param"]);
                    }, param);
                }, param);
            } else {
                OpenMsgDlg("<spring:message code='0000_permission'/>");
            }
        });

        $('#selectFromTemplate').click(function() {
            OpenselecteStudyProjectTemplate(function (ret) {
                if(!ret.id){
					return;
				}
                PostRequest("/mainFrame/trainWeb/studyGroup/basicInfo", function(res) {
                    HidenLoading();
                    if(res) {
                       
                        copyOpen([res.id])
                    }
                        
                    },{id :ret.id} 
                );
        
            },{"isMult":"0"})
        })
    })

    function openOrCloseTrainInner(param) {
		var msg = "";
		if(param == 1) {
			msg = ""+getLanguage("auto_2173")+"?";
		} else {
			//"<input type='checkBox' name='course_canReview' id='course_canReview' style='width: 20px; height: 20px;'>"+
 			msg="<div>"+getLanguage("auto_2174")+"?"+				
				"<div style='display: flex;flex-direction: column;padding-top: 5px;border-top: 1px solid #ddd;margin-top: 10px;'>"+
					"<div class='inputLabel' style='height: 30px;line-height: 30px;'>"+
						getLanguage('x_0639') + ":"+
					"</div>"+
					"<div class='inputCont'>"+
						"<select id='course_canReview'>"+
							"<option value='-1' selected='selected'>" + getLanguage('z_0835') + "</option>"+
							"<option value='0'>" + getLanguage('x_0640') + "</option>"+
							"<option value='1'>" + getLanguage('x_0641') + "</option>"+
						"</select>"+
					"</div>"+
				"</div></div>";
		}	
		OpenConfirmDlg(msg, function(param) {
			var $jqgried = $("#studyProjectTable");
			var selectid = $jqgried.jqGrid('getGridParam', 'selarrrow');
            if (selectid.length == 0) {
                OpenMsgDlg(getLanguage("auto_1288"));
                return;
            }
            PostRequest("/mainFrame/trainWeb/OpenOrClose", function(data) {
                if (data["result"] == "success") { 
                    $("#studyProjectTable").jqGrid('setGridParam', {
                        datatype : 'json'
                    }).trigger('reloadGrid');
                } else {
                    OpenBigMsgDlg(data["param"]);
                }
            }, {"ids": JSON.stringify(selectid), "state": param, "canReview": $("#confirmDlgcontent #course_canReview").val()});
		},param);	
    }
    
    function openOrCloseTrain(param) {
        var ids = $("#studyProjectTable").jqGrid('getGridParam', 'selarrrow');
        if(ids.length == 0) {
            OpenMsgDlg(""+getLanguage("auto_2175")+"");
            return ;
        }
		if ( ( param == 0 && !hasRight("_OTSmgr_StudyProject_Close_MGR") ) || ( param == 1 && !hasRight("_OTSmgr_StudyProject_Open_MGR") )  ) {
			
			var error = "";
			$.each(ids, function(i, id) {SendRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                    if(data["right"] != "true"){
                        error +=  "<p>"+ $("#studyProjectTable").jqGrid('getRowData', id)["name"]+"</p>"; 
                    }
			    },{"id": id, "type": "forStudyGroup"}); 
			});
			if(error != "") {
				OpenMsgDlg("<p>"+getLanguage("auto_2176")+":</p>" + error);
				return;
			}
			else {
				openOrCloseTrainInner(param);
			}
		} else {
            openOrCloseTrainInner(param);
		}
    }

    function publishOrStop(target) {
        if (!hasRight("_OTSmgr_StudyProject_Detail_MGR") ) {
            //是否被设为管理员
            SendRequest( "/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                if (data["right"] != "true") {
                    OpenMsgDlg("<spring:message code='0000_permission'/>");
                    return false;
                } else {
                    publishCallBack(target)
                    return false;
                }
            },{"id": $(target).attr("rowid"), "type": "forStudyGroup"});
        }else{
            publishCallBack(target)
            return false;
        }
    }

    function publishCallBack(target) {
        SendRequest("/mainFrame/trainWeb/studyGroup/publishOrStop",
            function(data) {
                if (data["result"] == "success") {
                    if(data["param"]=="publish") {
                        //修改列表值
                        $("#studyProjectTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10'));
                        $("#studyProjectTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('4000_10')).trigger('reloadGrid');
                    }else{
                        $("#studyProjectTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054'));
                        $("#studyProjectTable").jqGrid("setCell",$(target).attr("rowid"),"state",""+getLanguage('z_0054')).trigger('reloadGrid');
                    }
                }else{
                    OpenMsgDlg(data["param"]);
                 }
            }, {"id": $(target).attr("rowid")  });
    }

    function copyOpen(strs){
        vuePage.selectRowId = strs[0]
        let tempParam = []
        tempParam = JSON.parse(JSON.stringify(vuePage.formAdd)) 
        tempParam.dialogTitle = '' + getLanguage("auto_699") + '';
        tempParam.edit = true;
        let obj = {
            label:''+getLanguage('auto_2171')+'',
            key:'copyMember',
            type:'switch',
            defaultValue:'false',
            on:'true',
            off:'false',
            required:true,
            requiredMsg:''+getLanguage('auto_700')+'', 
        }
        ShowLoading()
        PostRequest("/mainFrame/trainWeb/studyGroup/basicInfo", 
            function(res) {
			    HidenLoading();
                if(res) {
                    tempParam.form.forEach(el=>{
                        if(el.key==='fromFile'){
                            el.value = !IsNull(res.imgServerPath) ? window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+res.imgServerPath :''
                        }else if(el.key==='typename'){
                            el.value = res.type
                            el.valueid = res.typeid
                        }else if(el.key==='wfName'){
                            el.value = res.wfName
                            el.valueid = res.wfid
                            el.hidden = !res.isOpen
                        }else if(el.key==='isOpen'){
                            el.value = res[el.key] == true ? 1 : 0
                            el.defaultValue = res[el.key] == true ? 1 : 0 
                        }else if(el.key==='isNeedCert'){
                            el.value = res[el.key] === "1" ? 1 : 0
                            el.defaultValue = res[el.key] == res[el.key] === "1" ? 1 : 0 
                        }else if(el.key==='certName'){
                            el.value = res.certName
                            el.valueid = res.certId
                            el.hidden = !(res.isNeedCert === "1") 
                        }else{
                            el.value = res[el.key]
                        }
                    })
                    tempParam.form.push(obj)
                    vuePage.handleCopy(tempParam);
                }
                
            }, 
            {id :strs[0]} 
        );
        
    }
    
    function copyStudyGroup(target){

        let rowid = $(target).attr("rowid")

        if (!hasRight("_OTSmgr_StudyProject_Detail_MGR")) {
            //是否被设为管理员
            PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                if (data["right"] != "true") {
                    OpenMsgDlg("<spring:message code='0000_permission'/>");
                    return false;
                } else {
                    copyOpen(strs);
                    return false;
                }
            }, {"id": strs[0], "type": "forStudyGroup"});
        } else {
            copyOpen([rowid]);
        }
    }

    function openProjectPage(target) {
        if (!hasRight("_OTSmgr_StudyProject_Detail_MGR")  ) {
            //如果为创建人或者拥有管理员权限则可以设置管理员
            PostRequest("/mainFrame/trainWeb/queryTrainAdminRight", function (data) {
                
                if(data["right"] != "true"){
                        OpenMsgDlg("<spring:message code='0000_permission'/>");
                        return false;
                }else{
                    //打开权限设置页面
                    var row=$("#studyProjectTable").jqGrid("getRowData",$(target).attr("rowid"));

                    parent.AddItem("trainWeb/studyProject/studyProject.jsp?id="
                            + $(target).attr("rowid") + "",  row.name ,false );
                    return false;
                }
            },{"id":$(target).attr("rowid"),"type":"forStudyGroup"});
        }else{
            var row=$("#studyProjectTable").jqGrid("getRowData",$(target).attr("rowid"));
            parent.AddItem("trainWeb/studyProject/studyProject.jsp?id="
                    + $(target).attr("rowid") + "", row.name ,false );
            return false;
        }
    }
  
    function reloadjqgrid(params) {
        let param = {
            name: vuePage?.filter?.name,
            code: vuePage?.filter?.code,
            isClose: vuePage?.filter?.isClose,
            state: vuePage?.filter?.state,
            typeid: vuePage?.filter?.typeid,
            auth_range:'_OTSmgr_StudyProject_MGR'
        };
        $('#studyProjectTable').jqGrid("clearGridData");
        $("#studyProjectTable").jqGrid('appendPostData', param);
        $("#studyProjectTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
                                
    }
</script>
</body>
</html>
