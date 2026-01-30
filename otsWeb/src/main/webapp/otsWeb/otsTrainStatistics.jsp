<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
<style>
.filterrow{
    display: flex;
    align-items: center;
    padding: 10px;
    margin-bottom: 15px;
}
.filteritem{
    width: 25%;
    display: flex;
    align-items: center;
}
.filterbtn{
    justify-content: flex-end;
}
.filterinput{
    flex: 1;
}
.filtercell{
    width: 66%;
}
.detailtxt{
    cursor: pointer;
    text-decoration: underline;
    color: #2a54d1;
}
.fa-question{
    background: #ff9900;
    color: #fff;
    width: 14px;
    height: 14px;
    border-radius: 50%;
    text-align: center;
}
.fa-question:hover{
    color: #fff;
    text-decoration: none;
}
</style>
</head>

<body>
	<form>
        <%@ include file="../commonResource/jsp/head.jsp"%>
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
		<div class="filterrow">
            <div class="filteritem" id="platorid">
                <div class="filterlabel"><spring:message code="2001_10"/> ：</div>
                <div class="filterinput">
                    <input class="filtercell" id="filter_plator" type="text" readonly placeholder="<spring:message code='z_0032'/>">
                    <input class="filtercell" id="filter_platorid" type="hidden">
                </div>
            </div>
            <div class="filteritem" id="user_row">
                <div class="filterlabel"><spring:message code="2001_11"/> ：</div>
                <div class="filterinput">
                    <input class="filtercell" id="filter_user" type="text" readonly placeholder="<spring:message code='z_0032'/>">
                    <input class="filtercell" id="filter_userid" type="hidden">
                </div>
            </div>
            <div class="filteritem">
                <div class="filterlabel"><spring:message code="0000_starttime"/> ：</div>
                <div class="filterinput">
                    <input class="filtercell date-picker" id="filter_starttime" type="text" placeholder="yyyy-MM-dd" readonly>
                </div>
            </div>
            <div class="filteritem">
                <div class="filterlabel"><spring:message code="0000_endtime"/> ：</div>
                <div class="filterinput">
                    <input class="filtercell date-picker" id="filter_endtime" type="text"  placeholder="yyyy-MM-dd" readonly>
                </div>
            </div>
            <div class="filteritem filterbtn">
                <button class="btn btn-primary " type='button'  id="query">
                    <spring:message code='0000_query' />
                </button>
                <button class="newBtn btn-reset "  type='button' id="clear" style="margin-left: 15px;">
                    <spring:message code='0000_clear' />
                </button>

                <button class="newBtn btn-export" type='button'  id="report_export" >
                    <spring:message code='z_0026' />
                </button>

            </div>
        </div>
        <table id="otsstatictable"></table>
        <div id="otsstatictable_pager"></div>
	</form>
	
<script type="text/javascript">
    var userid_param = GetRequest()["userid"]
    var username_param = GetRequestDecode()["username"]

    function getFilterData() {
        return { 
            "employeeids": $("#filter_userid").val() || userid_param,
            "depids": $("#filter_platorid").val(),
            "starttime": $("#filter_starttime").val(),
            "endtime": $("#filter_endtime").val(), 
            isSelf:userid_param ? 1 :''
        };
    }

    function reload(type){
        if(!$("#filter_platorid").val()){
            if(!type){
                OpenMsgDlg(getLanguage('z_0634'))
            }
            return;
        }
        var param = getFilterData();
        $('#otsstatictable').jqGrid("clearGridData");
        $("#otsstatictable").jqGrid('appendPostData', param);
        $("#otsstatictable").jqGrid('setGridParam', {
            datatype: 'json', 
            postData:param
        }).trigger('reloadGrid');
    } 

    function openScoreDetailFunc(target) {
        let userid = $(target).attr('rowid')
        let username =$(target).attr('username')
        let start = $("#filter_starttime").val()
        let end = $("#filter_endtime").val()
        const isBblStation = sGet('isBblStation')
        if(isBblStation == "true"){
            parent.AddItem("otsWeb/simulationScoreQuery.jsp?userid=" + userid +"&username="+username+"&self=1", getLanguage('x_0827'), false,{code:'x_0827'});
        }else{
            parent.AddItem("otsWeb/ScoreQuery.jsp?userid=" + userid +"&username="+username+"&start="+start+"&end="+end, getLanguage('2001_5'), false,{code:'2001_5'});
        }
    }

    $(function () {

        //选择部门的弹窗
        $("#filter_plator").click(function (){
            OpenselectMulCommonTree(function(data) {
                $("#filter_plator").val(data.names)
                $("#filter_platorid").val(data.ids)
            }, {
                "url" : "/mainFrame/Organize/queryDepartment",
            });
        })

        var g_sortname = "";
		var g_sortorder = "";
        var g_rows = 10;
        
        if(!IsNull(username_param)){
            $('#user_row').hide()
        }
        $('#filter_user').click(function () {
        
            const ids =  $("#filter_userid").val()?.split(",") 
            const names = $("#filter_user").val()?.split(",") 

            window.top.OpenselecteEmployee(function(data) { 
                console.log('data',data);
                let resName = data.map(el=>{return el.name}).join(',')
                let resId = data.map(el=>{return el.id}).join(',')
                $("#filter_user").val(resName)
                $("#filter_userid").val(resId)					
            },'',true,ids,names);
        })

        $('#query').click(function () {
            let start = $("#filter_starttime").val()
            let end = $("#filter_endtime").val()
            if(start && end && start > end){
                OpenMsgDlg(''+getLanguage('auto_2059'))
                return
            }
            reload()
        })
        $('#clear').click(function () {
            $("#filter_user").val('')
            $("#filter_userid").val('')
            $("#filter_plator").val('')
            $("#filter_platorid").val('')
            $("#filter_starttime").val('')
            $("#filter_endtime").val('')
        })

        $('#report_export').click(function () {
            OpenExportDlg(function (param) {
                var filter = getFilterData();
                filter["sord"] = g_sortorder;
                filter["sidx"] = g_sortname;
                if (param["type"] != "all") {
                    filter["rows"] = g_rows;
                    filter["page"] = param["start"];
                    filter["end"] = param["end"];
                }
                turnpage('/mainFrame/OtsWeb/exportOTSTrainStatics', filter);
            });
        })

        $('.date-picker').datepicker({
            language: getDatepickerLanguageType(),
            autoclose : true,
            todayHighlight : true,
            format: "yyyy-mm-dd"
        })

        $("#otsstatictable").jqGrid({
            url : '/mainFrame/OtsWeb/queryOTSTrainStatics',
            datatype: 'local',
            mtype: 'post',
            autowidth:true,
            height:$(window).height()-$("form:first").height()-108,
            postData: {
                "querycolumn": JSON.stringify(['id','name', 'code','trainTimes','studyTimes','totalTimes', 'totalUseTime', 'totalBrowseTime', 'totalTrainTime', 'avgScore' , 'avgPecent', 'maxScore']),
                "idcolumn": "id"
            },
            colNames:[ 'ID',
                '<spring:message code="3000_35"/>',
                '<spring:message code="h_code"/>',
                '<spring:message code="y_0222"/>',//仿真练习次数
                '<spring:message code="y_0223"/>',//仿真考试次数
                getLanguage('y_0196')+ "<a class='fa fa-question' data-toggle='tooltip' data-placement='top' title='"+getLanguage('y_0241')+"'></a>",
                '<spring:message code="y_0197"/>',//总学习时长(时:分:秒)
                '<spring:message code="x_0821"/>',//总浏览时长(时:分:秒)
                getLanguage('x_0822')+ "<a class='fa fa-question' data-toggle='tooltip' data-placement='top' title='"+getLanguage('y_0242')+"'></a>",
                getLanguage('y_0198')+ "<a class='fa fa-question' data-toggle='tooltip' data-placement='top' title='"+getLanguage('y_0247')+"'></a>",
                getLanguage('y_0199')+ "<a class='fa fa-question' data-toggle='tooltip' data-placement='top' title='"+getLanguage('y_0248')+"'></a>",
                getLanguage('highhestScore')
               ],
            colModel:[
                {name:'id',index:"id",width:60,hidden:true,sortType:"int"  ,editable: true},
                {name:'name',width:100,sortable:false },
                {name:'code',width:100,sortable:false  },
                {name:'practiceNum',hidden:true,width:100,sortable:true } ,
                {name:'examTimes',hidden:true,width:100,sortable:true } ,
                {name:'studyTimes',  width:220,sortable:true,
                    formatter : function(cellvalue,options, rowObject) {
                        let practiceNum = getLanguage('y_0222')+"：<span class='detailtxt'  onclick=\"openTimeDetail(this)\" rowid='"+options.rowId+"'>"+rowObject[3]+"</span>, "
                        let examTimes = getLanguage('y_0223')+"：<span class='detailtxt' onclick=\"openScoreDetailFunc(this)\" rowid='"+options.rowId+"' username="+rowObject[1]+">"+rowObject[4] +"</span> "
                        return	cellvalue +" ( "+ practiceNum+examTimes+" )";
                    },
                } ,
                {name:'totalUseTime',hidden:true,  width:100,sortable:true},
                {name:'totalBrowseTime',hidden:true,  width:100,sortable:false},
                {name:'totalTrainTime',  width:260,sortable:false,
                    formatter : function(cellvalue,options, rowObject) {
                        let totalUseTime = getLanguage('y_0224') +"：<span class='detailtxt' onclick=\"openScoreDetailFunc(this)\" rowid='"+options.rowId+"' username="+rowObject[1]+">"+(formatSeconds(rowObject[6]) || "00:00:00")+"</span>"
                        let totalBrowseTime =  getLanguage('y_0225') +"：<span class='detailtxt' onclick=\"openTimeDetail(this)\" rowid='"+options.rowId+"' username="+rowObject[2]+">"+(formatSeconds(rowObject[7]) || "00:00:00")+"</span>";
                        return  (formatSeconds(cellvalue) || "00:00:00") +" ( "+totalBrowseTime+", "+ totalUseTime+" ) ";
                    },
                },
                {name:'avgScore',  width:100,sortable:true },
                {name:'avgPecent',  width:100,sortable:true },
                {name: 'maxScore', width: 100, sortable: true}
            ], 
            beforeSelectRow: function (rowid, e) {
                var $myGrid = $(this),
                i = $.jgrid.getCellIndex($(e.target).closest('td')[0]),
                cm = $myGrid.jqGrid('getGridParam', 'colModel');
                return (cm[i].name === 'cb');
            },
            onSelectRow:function(rowID){
                console.log(rowID);
            },
            viewrecords : true,
            rowNum:30,
            rowList:[30,50,80],
            pager : $("#otsstatictable_pager"),
            multiselect: false,
            sortname:"name",
			sortorder:'desc',
            loadComplete : function() {
                var table = this;
                setTimeout(function(){	 
                updatePagerIcons(table); 
                }, 0); 
            },
            gridComplete: function () {
                var table = this;
                g_rows = table.p.rowNum;
                g_sortname = table.p.sortname;
                g_sortorder = table.p.sortorder;			 													
            }
        });
        $("#otsstatictable").jqGrid('navGrid', "#otsstatictable_pager" ,{
            edit: false,
            editicon : 'ace-icon fa fa-pencil blue',
            add: false,
            addicon : 'ace-icon fa fa-plus-circle purple',
            search:false,
            del: false,
            delicon : 'ace-icon fa fa-trash-o red',
            refresh: true,
            refreshicon : 'ace-icon fa fa-refresh green' 
        });

        setJqgridWidthAutoAttr("otsstatictable", "otsstatictable_pager");
        resizeGirdHeight("otsstatictable");
        $("[data-toggle='tooltip']").tooltip();
        reload("init");

    })

    function openTimeDetail(target) {
        console.log('target',target);
        const rowid = $(target).attr('rowid')
        window.top.openOTSTrainControl(function () {
        },{
            userid:rowid,
            startTime:getFilterData().starttime,
            endTime:getFilterData().endtime,
        })
    }

	</script>
</body>
</html>
