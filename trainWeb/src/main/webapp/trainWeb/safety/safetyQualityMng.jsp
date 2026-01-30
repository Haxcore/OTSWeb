<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0012" /></title>
    <style>
        .safetyPerson_container{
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
        .colItemd{
            display: flex;
            width: 100%;
            margin: 16px auto;
        }
        .colItemd,textarea{
            width: 100%;
        }
        .cold_label{
            display: inline-block;
            margin-right: 8px;
            min-width: 110px;
            text-align: right;
        }
       .divided{
            margin-left: 30px;
        }
        .divided>span{
            padding-left: 8px;
            border-left: 4px solid #4984cf;
        }
        #auditDialog {
            overflow: visible !important;
        }
        .ui-dialog {
            overflow: unset !important;
        }
        .timepicker-picker .btn {
           padding: 0 !important;
        }
        #ceteficateDialog{
            padding: 20px 30px !important;
        }
        .record_item{
            min-height: 90px;
            position: relative;
        }
        .record_row{
            margin: 8px 10px;
            color: #b0b0b0;
        }
        .record_item::before {
            content: "";
            position: absolute;
            left: 0px;
            top: 61%;
            transform: translate(-50%, -50%);
            height: 100%;
            border: 1px solid #d6d8dd;
        }

        #record_list{
            height: 100%;
            padding: 20px 50px;
        }
        .record_green{
            color: #0bbd87;
            position: relative;
            display: inline-block;
            width: 80px;
            padding-left: 10px;
        }
        .record_green::before {
            content: "";
            position: absolute;
            left: 0px;
            top: 50%;
            transform: translate(-50%, -50%);
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: #0bbd87;
        }
        .record_red{
            color: red;
            display: inline-block;
            width: 80px;
            position: relative;
            padding-left: 10px;
        }
        .record_red::before {
            content: "";
            position: absolute;
            left: 0px;
            top: 50%;
            transform: translate(-50%, -50%);
            width: 8px;
            height: 8px;
            border-radius: 50%;
            background-color: red;
        }
        .record_person{
            display: inline-block;
            width: 140px;
        }
        .record_menthod{
            display: inline-block;
            width: 212px;
        }
        .record_time_vertify{
            padding-left: 30px;
        }
        .record_itemislast{
            padding-bottom: 50px;
        }
        .passed{
            color: #67c23a;
            font-size: 12px;
            display: inline-block;
            padding: 3px 18px;
            border: 1px solid #c2e7b0;
            border-radius: 26px;
            background: rgba(194, 231, 176,0.2);
        }
        .unpassed{
            color: #f56c96;
            font-size: 12px;
            display: inline-block;
            padding: 3px 18px;
            border: 1px solid #fbc4c4;
            border-radius: 26px;
            background: rgba(251, 196, 196,0.2);

        }
        .openFile{
            color:#409eff ;
            cursor: pointer;
        }
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>

    <div class="filter-fluid">
        <div class="colItem">
            <span class="col_label"><spring:message code="3000_35" />：</span>
            <input class="col_main" type="text" id="filter_name">
        </div>
        <div class="colItem">
            <span class="col_label"><spring:message code="x_0023" />：</span>
            <select name="filter_staffType" id="filter_staffType" class="col_main" >
                <option value="<spring:message code='x_0004' />"><spring:message code="x_0004" /></option>
                <option value="<spring:message code='x_0016' />"><spring:message code="x_0016" /></option>
                <option value="<spring:message code='x_0017' />"><spring:message code="x_0017" /></option>
                <option value="<spring:message code='x_0018' />"><spring:message code="x_0018" /></option>
            </select>
        </div>
        <div class="colItem">
            <span class="col_label"><spring:message code='x_0600'/>：</span>
            <select name="fil_credential" id="fil_credential" class="col_main">
                <option value="<spring:message code='x_0004'/>" ><spring:message code="x_0004" /></option>
                <option value="<spring:message code='x_0046'/>"><spring:message code='x_0046'/></option>
                <option value="<spring:message code='x_0047'/>"><spring:message code='x_0047'/></option>
            </select>
        </div>
        <div class="colItem">
            <span class="col_label"><spring:message code="x_0028" />：</span>
            <select name="fil_credentype" id="fil_credentype" class="col_main">
                <option value="<spring:message code='x_0004' />" ><spring:message code="x_0004" /></option>
                <option value="<spring:message code='x_0048'/>"><spring:message code='x_0048'/></option>
                <option value="<spring:message code='x_0049'/>"><spring:message code='x_0049'/></option>
            </select>
        </div>

    </div>
    <div class="btns">
        <div class="colItem">
            <span class="col_label"><spring:message code="auto_2386" />：</span>
            <input type="text" class="col_main" id="classType" readonly>
            <input type="hidden" class="col_main" id="classTypeId">
        </div>
        <div>
            <button type='button' class="newBtn btn-search " id="safetyR_query">
                <spring:message code="0000_query" />
            </button>
            <button type='button' class="newBtn btn-search " id="safetyR_clear">
                <spring:message code="0000_clear" />
            </button>
            </button>
        </div>
        
    </div>

    <table id="safetyReportTable"></table>
    <div id="safetyReportTable_nav"></div>
    

    <!--审核表单  -->
    <div id="auditDialog" style="display:none;padding: 0 30px;">
        <div id="auditDialogVue">
            <div class="colItemd" >
                <span class="cold_label"><span style="color:red;">*</span> <spring:message code='x_0600'/>：</span>
                <select name="form_status" id="form_status" class="col_main" style="width: 100%;" >
                    <option value="<spring:message code='auto_676'/>"><spring:message code='auto_1773'/></option>
                    <option value="<spring:message code='auto_677'/>"><spring:message code='auto_1774'/></option>
                </select>
            </div>
            <div id="editMethod" style="visibility:hidden ;">
                <div class="colItemd">
                    <span class="cold_label"><span style="color:red;">*</span><spring:message code='x_0025'/></span>
                    <select name="form_action" id="form_action" class="col_main" style="width: 100%;" >
                        <option value="<spring:message code='x_0043'/>"><spring:message code='x_0043'/></option>
                        <option value="<spring:message code='x_0044'/>"><spring:message code='x_0044'/></option>
                        <option value="<spring:message code='x_0045'/>"><spring:message code='x_0045'/></option>
                    </select>
                </div>
               
                <div class="colItemd">
                    <span class="cold_label"><span style="color:red;">*</span><spring:message code='x_0601'/>：</span>
                    <div class="search-sonItem" id="datapicker" style="width: 100%;">
                        <input type="text" class="filter_cell date-picker" id="form_time" data-clearbtn="true" style="width: 98%;"/>
                        <span class="input-group-addon input-group-addon-end" style="cursor: pointer">
                            <i class=" fa fa-clock-o"></i>
                        </span>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!--安全资质材料 -->
    <div id="ceteficateDialog" style="display:none;padding: 0 30px;">
        <div id="ceteficateDialogVue">
            <ul class="nav nav-tabs" id="myTab" >
                <li class="active" rootid="0">
                    <a data-toggle="tab" href="#page1" type="0"><spring:message code='3000_151'/></a>
                </li>
                <li rootid="1">
                    <a data-toggle="tab" href="#page2" type="1"><spring:message code='x_0602'/></a>
                </li>
                <li rootid="2">
                    <a data-toggle="tab" href="#page3" type="2"><spring:message code='x_0603'/></a>
                </li>
            </ul>
            <div class="tab-content" id="tab-content" style="border: #ffffff;">
				<div id="page1" class="tab-pane fade in active">
                    <table id="educationTbale"></table>
                    <div id="educationTbale_nav"></div>
				</div>
                <div id="page2" class="tab-pane fade">
                    <table id="jobTbale"></table>
                    <div id="jobTbale_nav"></div>
				</div>
                <div id="page3" class="tab-pane fade">
                    <table id="professionTbale"></table>
                    <div id="professionTbale_nav"></div>
				</div>
            </div>
        </div>
    </div>

    <!-- 审核记录 -->
    <div id="auditRecordDialog" style="display:none;padding: 0 30px;overflow-y: scroll !important;">
        <ul id="record_list"></ul>
    </div>

</form>


<script type="text/javascript">

    var auditDialogDom = null
    var ceteficateDialogDom = null
    var auditRecordDialogDom = null
    var flag = null
    var currentId = null
    var educationList = []
    var jobList = []
    var professionList = []
    var educationCol =[
        {name:'school',label:getLanguage('auto_1492')},
        {name:'adminssionTime',label:getLanguage('auto_1487')},
        {name:'graduationTime',label:getLanguage('auto_1489')},
        {name:'professionalTypeValue',label:getLanguage('1000_professionalType')},
        {name:'major',label:getLanguage('auto_1533')},
        {name:'educationValue',label:getLanguage('auto_1493')},
        {name:'isHigestEDU',label:getLanguage('x_0604'),
            formatter : function(cellvalue, options, rowObject) {
            let text = cellvalue ==1 ? getLanguage('auto_676') : getLanguage('auto_677');
            return text
        }},
        {name:'EDUCNumber',label:getLanguage('x_0605')},
        {name:'degreeValue',label:getLanguage('auto_1498')},
        {name:'isHighestACA',label:getLanguage('x_0606'),
        formatter : function(cellvalue, options, rowObject) {
            let text = cellvalue ==1 ? getLanguage('auto_676') : getLanguage('auto_676');
            return text
        }},
        {name:'ACACNumber',label:getLanguage('x_0607')},
        {name:'learningStyle',label:getLanguage('auto_1499'),
        formatter : function(cellvalue, options, rowObject) {
            let text = ''
            if(cellvalue ==0) text = getLanguage('auto_1480')
            if(cellvalue ==1) text = getLanguage('auto_1481')
            if(cellvalue ==2) text = getLanguage('auto_1482')
            if(cellvalue ==3) text = getLanguage('auto_1483')
            if(cellvalue ==4) text = getLanguage('auto_1484')
            if(cellvalue ==5) text = getLanguage('x_0037')
            return text
        }},
                                    
        {name:'EDUFileName',label:getLanguage('auto_1536'),
            formatter : function(cellvalue, options, rowObject) {
                var Fun = "onclick=createFileElements(this)"; 
                return '<span class="openFile" filename="'+cellvalue+'" fileId="'+rowObject.EDUFileID+'"'+Fun+'>'+cellvalue+'</span>';
                
            }},
        {name:'ACAFileName',label:getLanguage('auto_1537'),
            formatter : function(cellvalue, options, rowObject) {
                var Fun = "onclick=createFileElements(this)"; 
                return '<span class="openFile" filename="'+cellvalue+'" fileId="'+rowObject.ACAFileID+'"'+Fun+'>'+cellvalue+'</span>';
                
            }},
    ]
    var jobCol =[
        {name:'name',label:getLanguage('z_0850')},
        {name:'grade',label:getLanguage('z_0852')},
        {name:'category',label:getLanguage('z_0856')},
        {name:'major',label:getLanguage('z_0857')},
        {name:'highestLevel',label:getLanguage('z_0859')},
        {name:'reviewMethod',label:getLanguage('z_0860')},
        {name:'issuanceUnit',label:getLanguage('z_0861')},
        {name:'issuanceDate',label:getLanguage('x_0055'),
            formatter : function(cellvalue, options, rowObject) {
            return timeNumberToDate(cellvalue)
        }},
        {name:'issuanceDate',label:getLanguage('z_0863'),
            formatter : function(cellvalue, options, rowObject) {
            return timeNumberToDate(cellvalue)
        }},
        {name:'evaluationDate',label:getLanguage('z_0864'),
        formatter : function(cellvalue, options, rowObject) {
            return timeNumberToDate(cellvalue)
        }},
        {name:'evaluationUnit',label:getLanguage('z_0865')},
        {name:'certificateNumber',label:getLanguage('x_0057')},

        {name:'fileName',label:getLanguage('auto_2227'),
            formatter : function(cellvalue, options, rowObject) {
                var Fun = "onclick=createFileElements(this)"; 
                return '<span class="openFile" filename="'+cellvalue+'" fileId="'+rowObject.fileId+'"'+Fun+'>'+cellvalue+'</span>';
                
        }},
    ]
    var professionCol =[
        {name:'category',label:getLanguage('z_0873')},
        {name:'name',label:getLanguage('z_0872')},
        {name:'certificateName',label:getLanguage('x_0054')},
        {name:'grade',label:getLanguage('z_0876')},
        {name:'theoryScore',label:getLanguage('z_0883')},
        {name:'operationScore',label:getLanguage('z_0884')},
        {name:'highestLevel',label:getLanguage('z_0885')},
        {name:'issuanceDate',label:getLanguage('x_0055'),
        formatter : function(cellvalue, options, rowObject) {
            return timeNumberToDate(cellvalue)
        }},
        {name:'issuanceUnit',label:getLanguage('x_0056')},
        {name:'evaluationScore',label:getLanguage('z_0888')},
        {name:'certificateNumber',label:getLanguage('x_0057')},
        {name:'expirationDate',label:getLanguage('x_0058'),
        formatter : function(cellvalue, options, rowObject) {
            return timeNumberToDate(cellvalue)
        }},
        {name:'fileName',label:getLanguage('auto_2227'),
            formatter : function(cellvalue, options, rowObject) {
                var Fun = "onclick=createFileElements(this)"; 
                return '<span class="openFile" filename="'+cellvalue+'" fileId="'+rowObject.fileId+'"'+Fun+'>'+cellvalue+'</span>';
                
        }},
    ]

    

    $(function () {
        $("#safetyReportTable").jqGrid({
            url : '/mainFrame/safetyQuality/safetyQualityManagement',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify(['id', 'code', 'name', 'certificateNumber', 'memberType', 'reviewStatus', 'compliant','improveMethod', 
                'planCompliantTime','totalScore','score', 'totalCourseTime',  'useTime', 'safetyQualityCef', 'reviewRecord','reviewRecord']),
                "idcolumn" : "id"
            },
            colNames : [ 'ID', ''+getLanguage('x_0021')+'', ''+getLanguage('3000_35')+'', ''+getLanguage('x_0022')+'',
                        ''+getLanguage('x_0023')+'',getLanguage('x_0600'),''+getLanguage('x_0024')+'',''+getLanguage('x_0025')+'',''+getLanguage('x_0026')+'',
                        getLanguage('auto_2406'),getLanguage('auto_2407'),getLanguage('auto_2780'),getLanguage('auto_2409'),getLanguage('x_0608'),getLanguage('x_0609'),getLanguage('4000_07'),
                    ],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        hidden : true,
                    },{
                        name : 'code',
                        width : 50
                    },
                    {
                        name : 'name',
                        width : 100
                    },
                    {
                        name : 'certificateNumber',
                        width : 100
                    },{
                        name : 'memberType',
                        width : 100,
                        sortable: false
                    },{
                        name : 'reviewStatus',
                        width : 100,
                        formatter : function(cellvalue, options, rowObject) {
                            let type = cellvalue === getLanguage('x_0046') ? 'passed' : 'unpassed'
                            return '<span class="'+type+'">'+cellvalue+'</span>'
  						}
                    },{
                        name : 'compliant',
                        width : 100
                    },{
                        name : 'improveMethod',
                        width : 100
                    },{
                        name : 'planCompliantTime',
                        width : 100,
                        formatter : function(cellvalue, options, rowObject) {
                            return timeNumberToDate(cellvalue)
  						}
                    },{
                        name : 'totalScore',
                        width : 100,
                        sortable: false
                    },{
                        name : 'score',
                        width : 100,
                        sortable: false
                    },{
                        name : 'totalCourseTime',
                        width : 100,
                        sortable: false,
                        formatter : function(cellvalue, options, rowObject) {
                            return Math.floor(cellvalue * 100) / 100;
  						}
                    },{
                        name : 'useTime',
                        width : 100,
                        sortable: false,
                        formatter : function(cellvalue,options, rowObject) {
                            return  formatSeconds(cellvalue);
                        },
                    },{
                        name : 'reviewRecord',
                        width : 100,
                        sortable: false,
                        formatter : function(cellvalue, options, rowObject) {
                            var Fun = "onclick=openCefDialog(this)"; 
                            return'<div class="btn-group table-btns" >' 
                                + "<button type='button' class='btn btn-primary btn-sm'  row='"+cellvalue+"'" + Fun + " rowid= '" + options.rowId + "' >" + getLanguage('auto_1697') + "</button>"
                            
                            +"</div>"
                            ;
  						}
                    },{
                        name : 'verifyRecord',
                        width : 100,
                        sortable: false,
                        formatter : function(cellvalue, options, rowObject) {
                            var Fun = "onclick=openRecordDialog(this)";
                            return'<div class="btn-group table-btns" >' 
                                + "<button type='button' class='btn btn-primary btn-sm' row='"+cellvalue+"'" + Fun + " rowid= '" + options.rowId + "' >" + getLanguage('auto_1697') + "</button>"
                            
                            +"</div>"
                            ;
  						}
                    },{
                        name : 'verifyRecord',
                        width : 100,
                        sortable: false,
                        formatter : function(cellvalue, options, rowObject) {
                            var Fun = "onclick=openAudit(this)";

                            return'<div class="btn-group table-btns" >' 
                                + "<button type='button' class='btn btn-primary btn-sm' record='"+cellvalue+"' " + Fun + " rowid= '" + options.rowId + "' >" + getLanguage('x_0610') + "</button>"
                            
                            +"</div>"
                            ;
  						}
                    }], 
            viewrecords : true,
            sortname:"code",
			sortorder:'desc',
            rowNum : 30,
            rowList : [ 30, 50, 100 ],			
            pager : $("#safetyReportTable_nav"),
            multiselect : false,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });

        $("#safetyReportTable").jqGrid('navGrid', "#safetyReportTable_nav", { //navbar options
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });
        setJqgridWidthAutoAttr("safetyReportTable", "safetyReportTable_nav");
        resizeGirdHeight("safetyReportTable");
        reloadjqgrid();

        auditDialogDom = $("#auditDialog").dialog({
            autoOpen: false,
            width: getClientWidth()*0.4,
            height: getClientHeight()*0.5,
            title: getLanguage('x_0610'),
            modal: true,
            appendTo: "form",
            resizable: false,
            buttons: [ {
                        text: ""+getLanguage("0000_ok")+"",
                        "class": "btn btn-primary btn-minier",
                        click: function () { 
                            handleAuditOK()
                            if(!flag){
                                auditDialogDom.dialog("close");
                                
                            }
                        }
                    },{
                        text: ""+getLanguage("0000_cancle")+"",
                        "class": "btn btn-default btn-minier",
                        click: function () {
                            auditDialogDom.dialog("close");
                            clearForm()
                        }
                    }
                ],
            close: function () {
                clearForm()
            }
        });
        
        ceteficateDialogDom = $("#ceteficateDialog").dialog({
            autoOpen: false,
            width: getClientWidth()*0.9,
            height: getClientHeight()*0.8,
            title: getLanguage('x_0608'),
            modal: true,
            appendTo: "form",
            resizable: false,
            rownumbers:true,
			rownumWidth:50,
            close: function () {
                educationList = []
                jobList = []
                professionList = []
                $('#educationTbale').jqGrid("clearGridData");
                $('#jobTbale').jqGrid("clearGridData");
                $('#professionTbale').jqGrid("clearGridData");
                $("li").removeClass("active");
                $("#page1").removeClass("in active");
                $("#page2").removeClass("in active");
                $("#page3").removeClass("in active");
            }
        });
        
        auditRecordDialogDom = $("#auditRecordDialog").dialog({
            autoOpen: false,
            width: getClientWidth()*0.4,
            height: getClientHeight()*0.7,
            title: getLanguage('x_0609'),
            modal: true,
            appendTo: "form",
            resizable: false,
            close: function () {
            }
        });
        
    })

    function clearForm(params) {
        $('#form_status').val(getLanguage('auto_676'))
        $('#form_time').val('')
        currentId = null
        $('#editMethod').css('visibility','hidden')
    }

    function handleAuditOK(params) {
        let type  = $('#form_status').val()
        let _p={
            compliant:type,
            employeeId :currentId,
            improveMethod:type ==getLanguage('auto_677') ? $('#form_action').val() : '',
            planCompliantTime:type ==getLanguage('auto_677') ? $('#form_time').val() : '',
        }
        if(!_p.compliant){
            OpenMsgDlg(getLanguage('x_0611'));
            flag = true
            return
        }else if(_p.compliant == getLanguage('auto_677') &&(!_p.improveMethod || !_p.planCompliantTime)){
            OpenMsgDlg(getLanguage('auto_1453'));
            flag = true
            return
        }else{
            flag = false
        }
        PostRequest("/mainFrame/safetyQuality/safetyQualityReview",
            function(res) {
                if (res["result"] == 'Failed') {
                    OpenMsgDlg(res["param"]);
                } else {
                    reloadjqgrid();
                }
        }, _p);
    }

    function openCefDialog(target) {
        let id  = $(target).attr("rowid")
        if(!$(target).attr("row")){
            OpenMsgDlg(getLanguage('x_0612'))
            return
        }
        let row = JSON.parse($(target).attr("row")) 
        console.log(getLanguage('x_0608'), row);
        educationList = row.degreeCef
        jobList = row.professionalCef
        professionList = row.professionalQualifyCef

        let tableid = 'educationTbale'
        renderCommonTable(tableid,educationList,educationCol)

        $("li[rootid='0']").addClass("active");
        $("#page1").addClass("in active");

        ceteficateDialogDom.dialog("open");
    }

    function openAudit(target) {

        // const param = $(target).attr("record")
        // const record = param ? JSON.parse(param) :[]
        // const canOper = record.length ? record[record.length-1].reviewResult.compliant :false
        // if(canOper){
        //     OpenMsgDlg('该学员已达标，无需再审核')
        //     return
        // }
        auditDialogDom.dialog("open");
        currentId = $(target).attr("rowid")

    }

    function openRecordDialog(target) {
        let id  = $(target).attr("rowid")
        let row = $(target).attr("row") 
        if(IsNull(row)){
            OpenMsgDlg(getLanguage('x_0613'))
            return
        }
        let list = []
        $("#record_list").empty();
        list =  JSON.parse(row)
        console.log(getLanguage('x_0609'),list);
        
        $.each(list, function(index, item) {
            const {improveMethod,compliant,planCompliantTime} = item.reviewResult
            let type = compliant? 'green':'red'
            let status = compliant ? getLanguage('auto_1773') : getLanguage('auto_1774')
            let method = improveMethod ? (getLanguage('x_0025') + "："+improveMethod) : ''
            let time = planCompliantTime ? (getLanguage('x_0026') + '：'+timeNumberToDate(planCompliantTime)) : ''
            let isLast =index ==list.length-1 ? 'islast' :''
            $('#record_list').append('<li class="record_item' +isLast+'">' + 
                '<span class="record_'+type+'">'+status+'</span>'+
                '<span class="record_person">' + getLanguage('x_0614') + '：'+item.reviewer+'</span>'+
                '<span class="record_time_vertify">' + getLanguage('x_0615')) + ':'+item.reviewTime+'</span>'+
                '<div class="record_row">'+
                    '<span class="record_menthod">'+method+'</span>'+
                    '<span class="record_time_vertify">'+time+'</span>'
                    +'</div>'
            + '</li>';
        });
        auditRecordDialogDom.dialog("open");
    }

    $('a[data-toggle="tab"]').on("shown.bs.tab",function(e) {

        let target = $(this).attr("type");
        let tableid=''

        if(target == 0){
            tableid = 'educationTbale'
            renderCommonTable(tableid,educationList,educationCol)

        }else if(target == 1){
            tableid = 'jobTbale'
            renderCommonTable(tableid,jobList,jobCol)

        }else if(target == 2){
            tableid = 'professionTbale'
            renderCommonTable(tableid,professionList,professionCol)

        }
    });

    function renderCommonTable(tableid,_data,_colModel) {

        $('#'+tableid).jqGrid({ 
            datatype: 'local', 
            data:_data,
            colModel: _colModel,
            rowNum: 10,
            rowList: [10, 20, 30],
            pager: "#"+tableid+"_nav",
            viewrecords: true,
            width: 500,
            height: getClientHeight()*0.47,
            rownumbers:true,//显示序号
			rownumWidth:20,//设置序号列的宽度
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            }
        });
        $('#'+tableid).jqGrid('navGrid', "#"+tableid+"_nav", {
            edit : false,
            editicon : 'ace-icon fa fa-pencil blue',
            add : false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search : false,
            del : false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh : true,
            refreshicon : 'ace-icon fa fa-refresh green'
        });

        $('#'+tableid).jqGrid('setGridParam', { data: _data });
        $('#'+tableid).trigger('reloadGrid');

        setJqgridWidthAutoAttr(tableid, tableid+"_nav");

    }


    $('#form_status').change(function(params) {
        let type  = $('#form_status').val()
        if(type==getLanguage('auto_677')){
            $('#editMethod').css('visibility','visible')
            $('#form_time').val('')
            $('#form_action').val('')
        }else if(type==getLanguage('auto_676')){
            $('#editMethod').css('visibility','hidden')

        }
    })
    $('#safetyR_query').click(function (params) {
        reloadjqgrid()
    })
    $('#safetyR_clear').click(function (params) {
        $('#filter_name').val('')
        $('#fil_credential').val(''+getLanguage('x_0004')+'')
        $('#filter_staffType').val(''+getLanguage('x_0004')+'')
        $('#fil_credentype').val(''+getLanguage('x_0004')+'')
        $('#classType').val('')
        $('#classTypeId').val('')

    })

    $('#classType').click(function(params) {
        OpenselectCommonTree(function(data) {
            
            $('#classType').val(data.name)
            $('#classTypeId').val(data.id)
            console.log('data',data);
        }, {
            "url" : "/mainFrame/trainWeb/queryTypeTree",
            "rootid" : 2,
            "dialogTitle":''+getLanguage('x_0027')+''
        });
    })

    $('#form_time').datetimepicker({
        minDate: new Date(),
        format: "YYYY-MM-DD",
        locale: getDatepickerLanguageType(),
    })
    $(".input-group-addon-end").click(function() {
        $('#form_time').trigger("focus");
    })

    function createFileElements(target) {
        let fileName = $(target).attr("filename")
        let fileID = $(target).attr("fileId")
        if(!IsNull(fileID)){
            window.open('/mainFrame/Organize/downloadCefFile?fileID='+fileID)
        }else{
            return;
        }		
    }
    function reloadjqgrid(params) {
        let param = {
            name:$('#filter_name').val(),
            type:$('#filter_staffType').val() === ''+getLanguage('x_0004') ? '' :$('#filter_staffType').val(),
            reviewStatus:$('#fil_credential').val(),
            compliant:$('#fil_credentype').val(),
            courseType:$('#classTypeId').val(),
            
        };
        $('#safetyReportTable').jqGrid("clearGridData");
        $("#safetyReportTable").jqGrid('appendPostData', param);
        $("#safetyReportTable").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
                                
    }
</script>
</body>
</html>
