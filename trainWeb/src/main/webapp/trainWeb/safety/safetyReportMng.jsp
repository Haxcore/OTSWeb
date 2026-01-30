<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><spring:message code="x_0014" /></title>
    <style>
        .safetyPerson_container{
            padding: 20px;
        }
        .filter-fluid{
            margin-bottom: 20px;
            display: flex;
            justify-content: space-between;
        }
        .colItem{
            width: 32%;
            display: flex;
            align-items: center;
        }
        .col_main{
            width: 70%;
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
                <option value="<spring:message code='x_0004'/>"><spring:message code="x_0004" /></option>
                <option value="<spring:message code='x_0016'/>"><spring:message code="x_0016" /></option>
                <option value="<spring:message code='x_0017'/>"><spring:message code="x_0017" /></option>
                <option value="<spring:message code='x_0018'/>"><spring:message code="x_0018" /></option>
            </select>
        </div>
        <!-- <div class="colItem">
            <span class="col_label"><spring:message code="auto_2386" />：</span>
            <input type="text" class="col_main" id="classType" readonly>
            <input type="hidden" class="col_main" id="classTypeId">
        </div> -->
        <div class="colItem">
            <span class="col_label"><spring:message code="x_0028" />：</span>
            <select name="fil_credential" id="fil_credential" class="col_main">
                <option value="<spring:message code='x_0004' />" selected><spring:message code="x_0004" /></option>
                <option value="<spring:message code='x_0048'/>"><spring:message code='x_0048'/></option>
                <option value="<spring:message code='x_0049'/>"><spring:message code='x_0049'/></option>
            </select>
        </div>
    </div>
    <div style="display: flex;justify-content: flex-end;">
        <button type='button' class="newBtn btn-search " id="safetyR_query">
            <spring:message code="0000_query" />
        </button>
        <button type='button' class="newBtn btn-search " id="safetyR_clear">
            <spring:message code="0000_clear" />
        </button>
        <button type='button' class="newBtn btn-search " id="safetyR_pie">
            <spring:message code='x_0616'/>
        </button>
        <button type='button' class="newBtn btn-search " id="safetyR_export">
            <spring:message code="auto_1532" />
        </button>
    </div>
    

    <table id="safetyReportTable"></table>
    <div id="safetyReportTable_nav"></div>
    
    <div id="safetyReport_pie" style="display:flex;">
        <div style="width:28%;height:80%;margin-top:50px;">
            <canvas id="pieDom4"></canvas>
        </div>
        <div style="width:24%;height:80%;display:flex;margin-top:50px;">
            <canvas id="pieDom1"></canvas>
            <canvas id="pieDom2"></canvas>
            <canvas id="pieDom3"></canvas>
        </div>
    </div>
</form>


<script type="text/javascript">

    var pieDialogDom = null
    var config = null;
    var config1 = null;
    var label2 = null;
    var g_sortname = "";
    var g_sortorder = "";
    var g_rows = 10;
    var label1= [getLanguage('x_0617'), getLanguage('x_0049') ];
    var label2= [''+getLanguage('x_0016')+'(' + getLanguage('x_0617') + ')',''+getLanguage('x_0017')+'(' + getLanguage('x_0617') + ')',''+getLanguage('x_0018')+'(' + getLanguage('x_0617') + ')',getLanguage('x_0049')];
    var data1=[ 100,0];
    var data2=[ 100,0];
    var data3=[ 100,0];
    var data4=[ 100,0,0, 0];

    var personal1=[]
    var personal2=[]
    var personal3=[]
    var personal4=[]

    $(function () {
        $("#safetyReportTable").jqGrid({
            url : '/mainFrame/safetyQuality/safetyQualityReport',
            datatype : 'local',
            mtype : 'post',
            height : 250,
            width : getContentWidth() - 30,
            postData : {
                "querycolumn" : JSON.stringify(['id', 'code', 'name', 'certificateNumber', 'memberType', 'compliant','improveMethod', 'planCompliantTime']),
                "idcolumn" : "id"
            },
            colNames : [ 'ID', ''+getLanguage('x_0021')+'', ''+getLanguage('3000_35')+'', ''+getLanguage('x_0022')+'',''+getLanguage('x_0023')+'',''+getLanguage('x_0024')+'',''+getLanguage('x_0025')+'',''+getLanguage('x_0026')+'',],
            colModel : [
                    {
                        name : 'id',
                        width : 60,
                        hidden : true,
                    },
                    {
                        name : 'code',
                        width : 100, 
                    },{
                        name : 'name',
                        width : 100
                    },{
                        name : 'certificateNumber',
                        width : 100
                    },
                    {
                        name : 'memberType',
                        width : 100,
                        sortable:false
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
            },
            gridComplete: function () {
                g_rows = this.p.rowNum;
                g_sortname = this.p.sortname;
                g_sortorder = this.p.sortorder;			 													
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

        pieDialogDom = $("#safetyReport_pie").dialog({
            autoOpen: false,
            width: getClientWidth()*0.8,
            height: getClientHeight()*0.8,
            title: getLanguage('x_0616'),
            modal: true,
            appendTo: "form",
            resizable: false,
            close: function () {
            }
        });

        config = {
            type : 'pie',
            options : {
                responsive : true,
                devicePixelRatio: 4 ,
                aspectRatio: 1.2, // 设置宽高比为1.5
                title: {
                    display: true,
                    text: 'Pie Chart Title',
                    fontSize: 18,
                    padding:15,
                },
                legend: {
                    position: 'bottom',
                    align: 'end',
                    fullWidth: false,
                    labels: {
                        padding: 20,
                        boxWidth: 10
                    },
                },
                tooltips: {
                    callbacks: {
                        label: function (tooltipItem, data) {
                            let index = tooltipItem.index
                            return data.labels[index]+":"+data.datasets[0].data[index]+"%("+data.datasets[0].nums[index]+getLanguage('auto_1763') + ")";
                        }
                    }
                }
            }
        };
        config1 = {
            ...config,
            data : {
                datasets : [ {
                    data : data1,
                    backgroundColor : [ "rgb(54, 162, 235)", "rgb(75, 192, 192)", "rgb(201, 203, 207)", "rgb(255, 159, 64)"],
                }],
                labels : label1
            }}
        config2 = {...config,
            data : {
                datasets : [ {
                    data : data2,
                    backgroundColor : [ "rgb(54, 162, 235)", "rgb(75, 192, 192)", "rgb(201, 203, 207)", "rgb(255, 159, 64)"],
                }],
                labels : label1
            }}
        config3 = {...config,
            data : {
                datasets : [ {
                    data : data3,
                    backgroundColor : [ "rgb(54, 162, 235)", "rgb(75, 192, 192)", "rgb(201, 203, 207)", "rgb(255, 159, 64)"],
                }],
                labels : label1
            }}
        config4 = {...config,
            
            data : {
                datasets : [ {
                    data : data4,
                    backgroundColor : [ "rgb(54, 162, 235)", "rgb(75, 192, 192)", "rgb(201, 203, 207)", "rgb(255, 159, 64)"],
                }],
                labels : label2
            },
        }
        
        
        window.onload = function() {
            var ctx1 = document.getElementById('pieDom1').getContext('2d');
            window.myPie1 = new Chart(ctx1, config1);

            var ctx2 = document.getElementById('pieDom2').getContext('2d');
            window.myPie2 = new Chart(ctx2, config2);

            var ctx3 = document.getElementById('pieDom3').getContext('2d');
            window.myPie3 = new Chart(ctx3, config3);

            var ctx4 = document.getElementById('pieDom4').getContext('2d');
            window.myPie4 = new Chart(ctx4, config4);
        };
        
     
    })

    $('#safetyR_pie').click(function() {

        PostRequest('/mainFrame/safetyQuality/safetyQualityReportDistribution', function(res) {
            if(res.data){
                config1.data.datasets.forEach(function(dataset) {
                    dataset.data = res.data.memberItem1.rateList
                    dataset.nums = res.data.memberItem1.numList
                });
                config2.data.datasets.forEach(function(dataset) {
                    dataset.data = res.data.memberItem2.rateList
                    dataset.nums = res.data.memberItem2.numList

                });
                config3.data.datasets.forEach(function(dataset) {
                    dataset.data = res.data.memberItem3.rateList
                    dataset.nums = res.data.memberItem3.numList

                });
                config4.data.datasets.forEach(function(dataset) {
                    dataset.data = res.data.memberItem4.rateList
                    dataset.nums = res.data.memberItem4.numList

                });

            }

            config4.options.title.text = getLanguage('x_0618')
            // config4.options.tooltips = {
            //     label: function (tooltipItem, data) {
            //         console.log('tooltips',tooltipItem,data);
            //         return 'Value: ';
            //     }
            // }
            config1.options.title.text = getLanguage('x_0016')
            config2.options.title.text = getLanguage('x_0017')
            config3.options.title.text = getLanguage('x_0018')
            window.myPie1.update();
            window.myPie2.update();
            window.myPie3.update();
            window.myPie4.update();
        });

        pieDialogDom.dialog('open')
    })

    $('#safetyR_export').click(function() {
        OpenExportDlg(function (param) {
            debugger
            console.log('param',param);
            var filter = {};
            filter["sord"] = g_sortorder;
            filter["sidx"] = g_sortname;
            filter["compliant"] = $('#fil_credential').val();
            filter["name"] = $('#filter_name').val();
            filter["type"] = $('#filter_staffType').val();
            if (param["type"] != "all") {
                filter["rows"] = g_rows;
                filter["page"] = param["start"];
                filter["end"] = param["end"];
            }
            console.log('filter',filter);
            turnpage('/mainFrame/safetyQuality/exportSafetyQualityReport', filter);
        });
    })
    

    $('#classType').click(function(params) {
        OpenselectCommonTree(function(data) {

            console.log('data',data);
        }, {
            "url" : "/mainFrame/trainWeb/queryTypeTree",
            "rootid" : 2,
            "dialogTitle":''+getLanguage('x_0027')+''
        });
    })

    $('#safetyR_query').click(function(params) {
        reloadjqgrid()
    })
    $('#safetyR_clear').click(function(params) {
        $('#filter_name').val('')
        $('#fil_credential').val('<spring:message code="x_0004" />')
        $('#filter_staffType').val('<spring:message code="x_0004" />')
    })
    function reloadjqgrid(params) {
        let param = { 
            name:$('#filter_name').val(),
            compliant:$('#fil_credential').val(),
            type:$('#filter_staffType').val() === ''+getLanguage('x_0004') ? '' :$('#filter_staffType').val(),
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
