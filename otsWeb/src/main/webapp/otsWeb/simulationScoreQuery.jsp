<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<style>
	html .form-group {
    	margin-bottom: 20px;
	}
	html .form-group .error{
	    position: absolute;
    	left: 0px;
    	top: 100%;
	}
    .simulation-search{
        display: flex;
        align-items: center;
        padding: 20px;
    }
    .simulation-formItem{
        display: flex;
        align-items: center;
        width: 15%;
        margin-right: 30px;
    }
    .search-sonItem{
        flex: 1;
    }
    .ui-jqgrid tr.jqgrow td{
        font-size: 14px;
    }
</style> 
<body style="overflow: hidden;">
<form>
<%@ include file="../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />


	<div class="simulation-container" id="simulationDom">
        <score-search 
			type="type_06"
            :self="self"
            :hiddenvisitor="true"
			:filterparam="filterparam"
			@resizeheight="resizeheight" 
			@onsearch="onsearch" 
			@onexport="onexport" 
			@onupdate="onupdate"
			ref="childComponentRef"
		></score-search>
	
		<table id="simulation-table"></table>
		<div id="simulation-pager"></div>
	</div>

</form>
</body>
	
<script type="text/javascript">

    var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    var authType="2001_OTSmgr_4";
    var userid_param = GetRequest()["userid"]
    var username_param = GetRequestDecode()["username"]
    var showSelf = GetRequest()["self"]
    var filterStart = GetRequest()["start"]
	var filterEnd = GetRequest()["end"]
    var BarVue = null


    function getFilterData() {
        let starttime = ''
        let endtime = thisDate()

        if(userid_param && (!IsNull(filterEnd) || !IsNull(filterStart))){
            $('#filter_timeFrame').val('custom')
            $('#filter_start').val(filterStart || '')
            $('#filter_end').val(filterEnd || '')
        }else if(userid_param && IsNull(filterEnd) && IsNull(filterStart)){
            $('#filter_timeFrame').val('all')
        }
        let filter_timeFrame = $('#filter_timeFrame').val()
        if(filter_timeFrame=='custom'){
            starttime = $("#filter_start").val()	
            endtime = $("#filter_end").val()
        }else if(filter_timeFrame == 'thisWeek'){
            starttime = formattedMonday()
        }else if(filter_timeFrame == 'thisMonth'){
            const now = new Date();
            const year = now.getFullYear();
            const month = now.getMonth() + 1
            starttime = year+"-"+month.toString().padStart(2, '0')+"-01"
        }else if(filter_timeFrame == 'thisYear'){
            const now = new Date();
            const year = now.getFullYear();
            starttime = year+"-01-01"
        }else{
            endtime = ''
        }
        return { 
            "employeeids": showSelf ==1 ? userid_param : $("#filter_employee_ids").val(),
            "depids": $("#filter_dep_ids").val() || '',
            "visitorids": $("#filter_visitor_ids").val() || '',
            "companyids": $("#filter_company_ids").val() || '',
            "km": $("#filter_km").val() || '',
            "starttime": starttime || '',
            "endtime": endtime || '',
            "project": $("#filter_project").val() || '',
            "authType":authType || '',
            "examno":$("#filter_examno").val() || '',
            "examQuestion":$("#filter_examQuestion").val() || '',
        };
    }
    function thisDate(){
        const now = new Date();
        const year = now.getFullYear();
        const month = now.getMonth() + 1; // 月份从0开始，需要加1
        const day = now.getDate();
        return year+'-'+month.toString().padStart(2, '0')+'-'+day.toString().padStart(2, '0')
    }
    function formattedMonday() {
        const today = new Date();
        const dayOfTheWeek = today.getDay();
        const dayDifference = dayOfTheWeek === 0 ? 6 : dayOfTheWeek - 1;
        const monday = new Date(today);
        monday.setDate(today.getDate() - dayDifference);
        
        const year = monday.getFullYear();
        const month = (monday.getMonth() + 1).toString().padStart(2, '0');
        const day = monday.getDate().toString().padStart(2, '0');
        
        return year+'-'+month+'-'+day
    }
    function reload(needupdate=false) { 
        var param = getFilterData();
        $('#simulation-table').jqGrid("clearGridData");
        $("#simulation-table").jqGrid('appendPostData', param);
        $("#simulation-table").jqGrid('setGridParam', {
            datatype : 'json'
        }).trigger('reloadGrid');
    }

    function openDetail(target) {

        var type = $(target).attr('fromtype')
        var rowId = $(target).attr('rowid')
        var rowData = $('#simulation-table').jqGrid('getRowData', rowId);
        if(type === 'BNL'){
            openCourseScoreStepDlg(function(params) {
				
			},{
				rowId,
				detailUrl:'/mainFrame/OtsWeb/queryOtsScoreDetail',
				exportUrl:'/mainFrame/OtsWeb/exportTrainNodeScoreDetail',
				type:'teacher'
			})
        }else{
            OpenSimulationDetail(function (params) {
            
            },{...rowData})
        }
    }


    $(function() {
        BarVue = new Vue({
            el: "#simulationDom",
            data() {
                return {
                    self:false,
                    filterparam : {
                        employee_ids:'',
                        employee_names:'',
                        start:'',
                        end:''
                    }
                }
            },
            created() {
                if(!IsNull(showSelf)){
                    this.self = showSelf ==1
                }
                // if(!IsNull(filterStart)){
                //     this.filterparam.start = filterStart
                // }
                // if(!IsNull(filterEnd)){
                //     this.filterparam.end = filterEnd
                // }
                if(showSelf==1 && !IsNull(userid_param)){
                    this.filterparam.employee_ids = userid_param
                    this.filterparam.employee_names = username_param
                }
            },
            methods: {
                resizeheight(msg){
                    setJqgridWidthAutoAttr("simulation-table", "simulation-pager");
                    resizeGirdHeight("simulation-table",msg);
                },
                onsearch(){
                    reload();
                },
                onupdate(){
                    reload(true);
                },
                onexport(){
					window.top.OpenExportDlg(function (param) {
						debugger
						var filter = getFilterData();
						filter["sord"] = g_sortorder;
						filter["sidx"] = g_sortname;
						if (param["type"] != "all") {
							filter["rows"] = g_rows;
							filter["page"] = param["start"];
							filter["end"] = param["end"];
						}
						turnpage('/mainFrame/OtsWeb/exportBnlOtsScore', filter);
					});
                }

            }
        });
            

        var postJGridData = { //"stationNo","examQuestion","totalScore","score"
            "querycolumn" : JSON .stringify(["id","node","oper","start","end","useTime","name","code","km","project","examno","pecent","details","fromType"]),
            "idcolumn" : "id"
        };

        var exportTableParames = JSON.stringify({
            records: JSON.stringify(postJGridData),
        });//导出、打印时可供选择的表数组

        $('#export').click(function() {
            window.top.OpenExportDlg(function (param) {
                var filter = getFilterData();
                filter["sord"] = g_sortorder;
                filter["sidx"] = g_sortname;
                if (param["type"] != "all") {
                    filter["rows"] = g_rows;
                    filter["page"] = param["start"];
                    filter["end"] = param["end"];
                }
                turnpage('/mainFrame/OtsWeb/exportTrainNodeScore', filter);
            });
        })

        $('.date-picker').datepicker({
            language: getDatepickerLanguageType(),
            autoclose : true,
            todayHighlight : true,
            format: "yyyy-mm-dd"
        })	
        $(".input-group-addon-end").click(function() {
            $("#filter_endtime").trigger("focus");
        })
        $(".input-group-addon-start").click(function() {
            $("#filter_starttime").trigger("focus");
        })

        $('#employeeCell').click(function() {

            const ids =  $('#filter_employee_ids').val()?.split(",") 
            const names =  $('#filter_employee').val()?.split(",") 

            window.top.OpenselecteEmployee(function(data) { 
                let resId = data.map(el=>{return el.id}).join(',')
                let resName = data.map(el=>{return el.name}).join(',')
                $('#filter_employee_ids').val(resId)
                $('#filter_employee').val(resName)
            },'',true,ids,names);

        })
        $('#filter_timeFrame').change(function(e) {
            let value =e.target.value
            if(value=='custom'){
                $('.TimeCell').show()
            }else{
                $('.TimeCell').hide()
            }
        })
        $('#query').click(function(e) {
            const start = $('#filter_starttime').val()
            const end = $('#filter_endtime').val()
            const time = $('#filter_timeFrame').val()
            if(time == 'custom' && start && end && start>end){
                OpenMsgDlg(''+getLanguage('auto_2059'))
                return
            }
            reload();
        })
        $('#clear').click(function(e) {
            $('#filter_employee_ids').val('')
            $('#filter_employee').val('')
            $('#filter_timeFrame').val('thisweek')
            $('#filter_starttime').val('')
            $('#filter_endtime').val('')
        })

        $("#simulation-table").jqGrid({
            url : '/mainFrame/OtsWeb/queryBnlOtsScore',
            datatype : 'local',
            mtype : 'post',
            autowidth : true,
            postData :postJGridData,
            colNames : ['ID', 
                        '<spring:message code="2001_9"/>',
						'<spring:message code="4000_07"/>',
						'<spring:message code="2001_15"/>',
                        '<spring:message code="2001_23"/>',
                        '<spring:message code="auto_2739"/>(<spring:message code="z_0394"/>)',
                        '<spring:message code="2001_16"/>',								
                        '<spring:message code="2001_17"/>',
                        <%--'<spring:message code="2001_18"/>',--%>
                        <%--'<spring:message code="z_1130"/>',--%>
                        '<spring:message code="2001_19"/>',
                        '<spring:message code="2001_20"/>',
                        '<spring:message code="2001_22"/>',
                        <%--'<spring:message code="auto_1170"/>',--%>
                        <%--'<spring:message code="2001_21"/>',--%>
                        '<spring:message code="auto_2759"/>',
                        'details'
                    ],
            colModel : [
						{
                            name : 'id',
                            width : 60,
                            hidden : true,
                            editable : true
                        },{
							name : 'node',
                            hidden : true,
							width : 100
						},{
                            name:"oper", 
                            width:100,
                            sortable:false,
                            formatter : function(cellvalue,options, rowObject) {
                                var operFun = "onclick=openDetail(this)";
                                return	"<div type='button'  class='btn btn-primary btn-sm' fromtype='"+rowObject[17]+"' rowid='"+ options.rowId+"'"+operFun+" >"+getLanguage("auto_655")+"</div>";
                            }
                        },{
							name : 'start',
							width : 150
						}, {
							name : 'end',
							width : 150
						}, {
							name : 'useTime',
							width : 150,
							formatter : function(cellvalue,options, rowObject) {
								return  formatSeconds(cellvalue);
							},
						},{
							name : 'name',
							width : 100,
							sortable:false,
						}, {
							name : 'code',
							width : 100,
							sortable:false
						},
						/*{
							name : 'stationNo',
							width : 100,
							sortable:false
						},{
							name : 'examQuestion',
							width : 100,
							sortable:false
						},*/
						{
							name : 'km',
							width : 100
						}, {
							name : 'project',
							width : 100
						}, {
							name : 'examno',
							width : 100
						} ,
						/*{
							name : 'totalScore',
							width : 100
						}, {
							name : 'score',
							width : 100
						},*/
						{
							name : 'pecent',
							width : 100,
							sortable:false
						},{
							name : 'details',
							hidden : true,
						}
			],
            sortname:"start",
            sortorder:'desc',
            viewrecords : true,
            rowNum : 30,
            rowList : [ 30, 50, 100 ],			
            pager : $("#simulation-pager"),
            multiselect : false,
            loadComplete : function() {
                var table = this;
                setTimeout(function() {
                    updatePagerIcons(table);
                }, 0);
            },
            gridComplete: function () {
                g_rows = this.p.rowNum;
                g_sortname = this.p.sortname;
                g_sortorder = this.p.sortorder;			 													
            }
        });
        $("#simulation-table").jqGrid('navGrid', "#simulation-pager", { //navbar options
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
        
        $("#socre_filter").show();
        
        setJqgridWidthAutoAttr("simulation-table", "simulation-pager");
        resizeGirdHeight("simulation-table");
        reload();
    });
</script>
