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
	html #search-bar table{
		font-size: 13px;
	}
 
</style> 

<body style="overflow: hidden;">
<form>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
	<div id="search-bar">
        <score-search 
            type="type_05" 
            @resizeheight="resizeheight" 
            @onsearch="onsearch"
            @ondistribution="ondistribution"
            @oncompare="oncompare"
            @onexport="onexport"
            @onupdate="onupdate"
        ></score-search>
        <div id="distributionDlg" style="display: hidden;">
            <div id="canvas-holder" style="width: 60%; margin: auto">
                <canvas id="chart-area" style="margin: auto"></canvas>
            </div>
        </div>
        <div id="comparisonDlg" style="display: hidden;">
            <div style="width: 80%;">
                <canvas id="line-area"></canvas>
            </div>
        </div>
		<table id="grid-table"></table>
		<div id="grid-pager"></div>
	</div>
	
</form>
</body>
	
<script type="text/javascript">

	var g_sortname = "";
	var g_sortorder = "";
	var g_rows = 10;

	var authType="2001_OTSmgr_4";
	function getFilterData() {
		return {
			"employeeids": $("#filter_employee_ids").val(),
			"depids": $("#filter_dep_ids").val(),
			"visitorids": $("#filter_visitor_ids").val(),
			"companyids": $("#filter_company_ids").val(),
			"km": $("#filter_km").val(),
			"starttime": $("#filter_start").val(),
			"endtime": $("#filter_end").val(),
            "project": $("#filter_project").val(),
			"examno":$("#filter_examno").val(),
			"courseIds":$("#filter_courseId").val(),
			"authType":authType,
		};
	}

	function reload(needupdate=false) {

		var param = getFilterData();
		param.needupdate=needupdate;
		$('#grid-table').jqGrid("clearGridData");
		$("#grid-table").jqGrid('appendPostData', param);
		$("#grid-table").jqGrid('setGridParam', {
			datatype : 'json'
		}).trigger('reloadGrid');

		console.log('param',param);
    }

    // 成绩分布弹框
    $("#distributionDlg").dialog({
        closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 800,
		modal : true,
		appendTo : "form",
		resizable : true,
		//show: 'fade',
        ////hide: 'fade',
        title : ""+getLanguage("2001_7")+"",
        buttons : [
            {
                text : "<spring:message code='0000_cancle'/>",
                "class" : "btn btn-default btn-minier",
                click : function() {
                    $(this).dialog("close");
                }
            }
        ],
        close : function() {}
    });
    
    function scoreDistribution() {
        $("#distributionDlg").dialog("open");
		var param = getFilterData();

        PostRequest('/mainFrame/trainWeb/otsTrainReportDistribute', function(res) {
            chart_config.data.datasets.forEach(function(dataset) {
                dataset.data = res["data"];
            });
            window.myPie.update();
        }, param);
    };

    // 成绩对比弹框
    $("#comparisonDlg").dialog({
        closeText : ""+getLanguage("0000_close")+"",
		autoOpen : false,
		width : 800,
		modal : true,
		appendTo : "form",
		resizable : true,
		//show: 'fade',
        ////hide: 'fade',
        title : ""+getLanguage("2001_8")+"",
        buttons : [
            {
                text : "<spring:message code='0000_cancle'/>",
                "class" : "btn btn-default btn-minier",
                click : function() {
                    $(this).dialog("close");
                }
            }
        ],
        close : function() {}
    });

    function scoreCompare() {
        $("#comparisonDlg").dialog("open");
        var param = getFilterData();
        param.sidx = g_sortname;
        param.sord = g_sortorder;
        PostRequestPlugin({
            src: "/mainFrame/trainWeb/otsTrainReportComparison",
            data: param,
            needshowloading: false,
            callback: function(res) {
                myLine.data.labels = res["labels"];
                myLine.data.datasets[0].data = [];
                myLine.data.datasets[1].data = [];
                myLine.data.datasets[2].data = [];
                res["scoreList"].forEach(function(ele, index, self) {
                    // 数据源赋值
                    myLine.data.datasets[0].data[index] = ele.average;
                    myLine.data.datasets[1].data[index] = ele.max;
                    myLine.data.datasets[2].data[index] = ele.min;
                    myLine.data.labels[index] = ele.time;
                });
                myLine.update();
            }
        });
    };

	function openScoreDetailFunc(target) {
		openCourseScoreStepDlg(function(params) {
			
		},{
			rowId:$(target).attr("rowid"),
			detailUrl:'/mainFrame/trainWeb/queryOTSTrainStepDetail',
			exportUrl:'/mainFrame/trainWeb/exportOTSTrainStepDetail',
			type:'otsReport'
		})
	
	}

    var chart_config = null;
    var chart_labels= ['0~79', '80~89', '90~94', '95~100' ];//动态配置的数组
    var chart_data=[ 100, 0, 0, 0];
    var myLine;
    var line_config = null;
    var MONTHS = ['', '', ''];
	$(function() {

		sraech_BarVue = new Vue({
		el: "#search-bar",
		data() {
			return {}
		},
		methods: {
			resizeheight(msg){
				setJqgridWidthAutoAttr("grid-table", "grid-pager");
				resizeGirdHeight("grid-table",msg);
			},
			onsearch(){
				reload();
            },
            ondistribution() {
                scoreDistribution();
            },
            oncompare() {
                scoreCompare();
            },
			onupdate(){
				reload(true);
			},
			onexport(){
				exportData();
			}

		}
	});

        chart_config = {
            type : 'pie',
            data : {
                datasets : [ {
                    data : chart_data,
                    backgroundColor : [ "rgb(54, 162, 235)",
                            "rgb(75, 192, 192)", "rgb(201, 203, 207)",
                            "rgb(255, 159, 64)"],
                    label : 'Dataset 1'
                } ],
                labels : chart_labels
            },
            options : {
				responsive : true,
				devicePixelRatio: 4 ,
				tooltips: {
					callbacks: {
						label: function (tooltipItem, data) {
							let index = tooltipItem.index
							return data.labels[index]+":"+data.datasets[0].data[index]+"%";
						}
					}
				}
			},
			
        };

        line_config = {
            type: 'line',
            data: {
                labels: MONTHS,
                datasets: [{
                    label: ''+getLanguage('auto_1913')+'',
                    backgroundColor: window.chartColors.red,
                    borderColor: window.chartColors.red,
                    data: [
                    ],
                    fill: false,
                }, {
                    label: ''+getLanguage('auto_2754')+'',
                    fill: false,
                    backgroundColor: window.chartColors.blue,
                    borderColor: window.chartColors.blue,
                    data: [
                    ],
                },{
                    label: ''+getLanguage('auto_2755')+'',
                    fill: false,
                    backgroundColor: window.chartColors.yellow,
                    borderColor: window.chartColors.yellow,
                    data: [
                    ],
                }
                ]
            },
            options: {
                responsive: true,
                bezierCurve:false,//是否为曲线，无效未解决
                title: {
                    display: true,
                    text: ''+getLanguage('auto_2756')+''
                },
                tooltips: {
                    mode: 'index',
                    intersect: false,
                },
                hover: {
                    mode: 'nearest',
                    intersect: true
                },
                scales: {
                    xAxes: [{
                        display: true,
                        scaleLabel: {
                            display: true,
                            labelString: ''+getLanguage('auto_1409')+''
                        }
                    }],
                    yAxes: [{
                        display: true,
                        scaleLabel: {
                            display: true,
                            labelString: ''+getLanguage('auto_1743')+''
                        }
                    }]
                }
            }
        };
        window.onload = function() {
            var ctx = document.getElementById('chart-area').getContext('2d');
            window.myPie = new Chart(ctx, chart_config);
            var ctx2 = document.getElementById('line-area').getContext('2d');
            myLine = new Chart(ctx2, line_config);
        };

		var postJGridData = {
						"querycolumn" : JSON .stringify([ 'id', 'node','oper','courseCode','courseName','taskName','start', 'end', 'name', 'code',
										'stationNo', 'km', 'project','examno','totalScore', 'score','pecent']),
						"idcolumn" : "id"
					};
		var exportTableParames = JSON.stringify({
			records: JSON.stringify(postJGridData),//培训计划表
			//recordsDetail: JSON.stringify(postData),//培训项目表
		});//导出、打印时可供选择的表数组

		function exportData(){


			OpenExportDlg(function (param) {
				var filter = getFilterData();
				filter["sord"] = g_sortorder;
				filter["sidx"] = g_sortname;
				if (param["type"] != "all") {
					filter["rows"] = g_rows;
					filter["page"] = param["start"];
					filter["end"] = param["end"];
				}
				turnpage('/mainFrame/trainWeb/exportOTSTrainTaskReport', filter);
			});
		};
		
		$("#grid-table").jqGrid(
				{
					url : '/mainFrame/trainWeb/otsTrainTaskReport',
					datatype : 'local',
					mtype : 'post',
					autowidth : true,
					postData :postJGridData,
					colNames : [ 'ID', '<spring:message code="2001_9"/>',
							'<spring:message code="4000_07"/>',
							'<spring:message code="auto_638"/>',
							'<spring:message code="auto_2028"/>',
							'<spring:message code="auto_2071"/>',
							'<spring:message code="2001_15"/>',
							'<spring:message code="2001_23"/>',
							'<spring:message code="2001_16"/>',
							'<spring:message code="2001_17"/>',
							'<spring:message code="2001_18"/>',
							'<spring:message code="2001_19"/>',
							'<spring:message code="2001_20"/>',
							'<spring:message code="2001_22"/>',
							'<spring:message code="auto_1170"/>',
							'<spring:message code="2001_21"/>',
							'<spring:message code="auto_2759"/>'],
					colModel : [ {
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
								
							return	"<div type='button'  class='btn btn-primary btn-sm' onclick=\"openScoreDetailFunc(this)\" rowid='"+options.rowId+"' >"+getLanguage("auto_655")+"</div>";
							
						}
					},{
						name : 'courseCode',
						width : 100
					},{
						name : 'courseName',
						width : 100
					},{
						name : 'taskName',
						width : 100
					},{
						name : 'start',
						width : 150
					}, {
						name : 'end',
						width : 150
					}, {
						name : 'name',
						width : 100,
						sortable:false,
					}, {
						name : 'code',
						width : 100,
						sortable:false
					}, {
						name : 'stationNo',
						width : 100,
						sortable:false
					}, {
						name : 'km',
						width : 100
					}, {
						name : 'project',
						width : 100
					}, 
					{
						name : 'examno',
						width : 100
					} ,
					{
						name : 'totalScore',
						width : 100
					}, {
						name : 'score',
						width : 100
					}, {
						name : 'pecent',
						width : 100,
						sortable:false
					} ],
					sortname:"start",
					sortorder:'desc',
					viewrecords : true,
					rowNum : 30,
					rowList : [ 30, 50, 100 ],
					pager : $("#grid-pager"),
					multiselect : true,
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
		$("#grid-table").jqGrid('navGrid', "#grid-pager", { //navbar options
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
		setJqgridWidthAutoAttr("grid-table", "grid-pager");
		resizeGirdHeight("grid-table");
		reload();
	});
</script>
