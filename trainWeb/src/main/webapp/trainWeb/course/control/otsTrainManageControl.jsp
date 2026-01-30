<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
<style>
	.el-form-item__label {
		font-size: 16px !important;
	}
	.el-tag:hover{
		cursor: pointer;
	}
	.username{
		padding-right: 10px;
	}
	#sendTemplate{
		padding: 10px;
	}
</style>
<form >
    <div id="OTSTrainManageDlg" style="display: none;">
        <div class="row-fluid" style="margin-bottom:60px">
            <div  class="col-md-4 ">
                <label class="col-md-4 control-label no-padding-right" style="margin-top:5px">
                    <spring:message code="auto_1811"/>: </label>
                <div class="col-md-8">
                    <input type="text" id="train_filter_name" class="col-md-12 train_filter_cell" />
                </div>
            </div>
            
            <div  class="col-md-8 ">
                <div class="btn-group pull-right">
                    <button  type='button' class="btn btn-primary btn-sm" id="query_selOTSTrain">
                        <spring:message code="0000_query" />
                    </button>
                    <button  type='button' class="btn btn-primary btn-sm" id="clear_selOTSTrain">
                        <spring:message code="0000_clear" />
					</button>
                </div>
            </div>
		</div>
		<div class="row-fluid" style="margin-bottom:30px">
			<!-- <button  type='button' class="btn btn-primary btn-sm" id="configManage">
				工况管理
			</button> -->
			<button  type='button' class="btn btn-primary btn-sm" id="faultManage">
				<spring:message code='x_0334'/>
			</button>
			<button  type='button' class="btn btn-primary btn-sm" id="activityFaultManage">
				<spring:message code='x_0343'/>
			</button>
		</div>
        <div class="row-fluid">
            <table id="selOTSTrainMgrTable"></table>
            <div id="selOTSTrainMgrTable_nav"></div>
        </div>
	</div>

</form>



<script type="text/javascript" language="javascript">

	var selTrainMgrCallBack = null;
	var selTrainMgrParam = null;
    var g_OpenOTSTrainMgrInner = false;
	var g_OTSTrainMgrDlg=null;
	var g_sendFaultDlg=null;

    
    function OpenOTSTrainMgrInner(callBack,param) {
		// console.log('培训管理Inner',param);
		selTrainMgrCallBack = callBack;
		selTrainMgrParam=param;
        
        if (!g_OpenOTSTrainMgrInner) {
        	g_OpenOTSTrainMgrInner = true;
        	
        	$("#selOTSTrainMgrTable").jqGrid({
        		url: '/mainFrame/trainWeb/Course/queryCourseOTSTrainList',
				datatype: 'local',
				mtype: 'post',
				height: getContentHeight() / 1.7,
				width: getClientWidth()/1.65,
				postData: {
					"querycolumn": JSON.stringify(['id','ename','ecode','project','km','hmi','mulfuctions' ,'examstate','ip','isonline','score']),
					"idcolumn": "id",
				},
				colNames: ['ID',
					'<spring:message code="auto_1811" />',
					'<spring:message code="2001_17" />',
					'<spring:message code="2001_29" />',
					'<spring:message code="2001_30" />',
					'HMI',
					getLanguage('x_0344'),
					'<spring:message code="2001_35" />',
					'IP<spring:message code="auto_960" />',
					getLanguage('x_0345'),
					'<spring:message code="2001_38" />',
					'<spring:message code="2001_37" />',
				],
				colModel: [
					{
						name: 'id',
						width: 60,
						hidden: true,
						editable: true
					},{
						name: 'ename',
						width: 100
					},{
						name: 'ecode',
						hidden: true,
					},{
						name: 'project',
						width: 100
					}, {
						name: 'km',
						width: 100
					},{
						name: 'hmi',
						width: 100
					},{
						name: 'mulfuctions',
						width: 100
					},{
						name: 'examstate',
						width: 100,
						formatter : function(cellvalue) {
							switch (cellvalue) {
								case "nostart":
									return "<spring:message code='auto_1202'/>"
									break;
								case "starting":
									return "<spring:message code='auto_2077'/>"
									break;
								case "overcome":
									return "<spring:message code='z_0056'/>"
									break;
								case "eaxmerror":
									return "<spring:message code='auto_2213'/>"
									break;
								default:
									return ""
									break;
							}
					   }
					},{
						name: 'ip',
						width: 100
					},{
						name: 'isonline',
						width: 100,
						formatter : function(cellvalue) {
							return cellvalue ? "<spring:message code='auto_676'/>" : "<spring:message code='auto_677'/>"
					   }
					},{
						name: 'score',
						width: 100
					},{
						name : 'oper',
						title: false,
                        formatter : function(cellvalue, options, rowObject) {
                           
                            var detailFunc = "onclick=clickDetail(this)";
							return '<div class="btn-group" >' + 
									"<button  type='button'  class='btn btn-primary btn-sm' " + detailFunc + " rowid= '" + options.rowId + "' >"+getLanguage("auto_2008")+"</button>"
                                    + "</div>";
                        }
                    }, 

				],
				viewrecords: true,
				rowNum: 30,
				rowList: [30, 50, 100],
				sortname: "ename",
				sortorder: 'desc',
				multiselect: true,
				pager: $("#selOTSTrainMgrTable_nav"),
				loadComplete: function () {
					var table = this;
					setTimeout(function () {
						updatePagerIcons(table);
					}, 0);
				}
			});
			var lec_coment_editId="";
        	$("#selOTSTrainMgrTable").jqGrid('navGrid',"#selOTSTrainMgrTable_nav",{
				add : false,
        		edit : false,
                del : false,
                search : false,
        		refresh : true,
        		refreshicon : 'ace-icon fa fa-refresh green'
        	});
        	g_OTSTrainMgrDlg = $("#OTSTrainManageDlg").dialog({
                autoOpen: false,
            	width:getClientWidth()/1.6,
                title: getLanguage("2001_3"),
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
								selTrainMgrCallBack();  
								g_OTSTrainMgrDlg.dialog("close");
                            }
                        },{
                        	text:"<spring:message code='0000_cancle'/>",
                            "class": "btn  btn-minier",
                            click: function () {
								g_OTSTrainMgrDlg.dialog("close");
                            }
                        },
         				 
                    ],/* 按钮 */
                close: function () {

                }
			});
		} 
		

		$(".train_filter_cell").val("");
		$("#selOTSTrainMgrTable").jqGrid("clearGridData");
 
		reload_trainManage();
		initTrainMangerTimer();
        g_OTSTrainMgrDlg.dialog("open");

        return false;
	}

	var gtrainManage_interval = null; 

	//定时刷新培训管理页面
	function initTrainMangerTimer() {

		//一分钟自动刷新一次
		gtrainManage_interval=setInterval(function () {


		$iframe = $("#OTSTrainManageDlg");

		var isShow= $("#OTSTrainManageDlg",window.parent.document).is(":visible"); //IsNull($iframe.css("display")) || $iframe.css("display") != 'none';//$iframe ? $iframe.eq(1).css('display') !== "none" : false;
		         	 

		if(isShow){
			reload_trainManage();
		}else{
			clearInterval(gtrainManage_interval);
		}

		}, 60 * 1000)
	}


	// 查看详情
	function clickDetail(target) {
		let url = '/mainFrame/trainWeb/Course/queryTargetOTSEffectFault'
		let	type = 'type_faultManageDetail'
		let	postData = {
			querycolumn: JSON.stringify([ 'id','name','desc','type','oper','ptype']),//'delay','targetvalue','period',
			idcolumn: "id",
			eid:$(target).attr("rowid"),
			sidx: "id",
			sord: 'desc',
			taskid:selTrainMgrParam.taskid,
		}
		let	labelList=[
			{label: getLanguage('x_0335')}, 
			{label: getLanguage('x_0336'), width: 150}, 
			{label: getLanguage('x_0337')}, 
			// {label:'延迟时间（s）',width:150}, 
			// {label:'目标值'}, 
			// {label:'渐变周期'}, 
			// {label:'下发成员'}, 
			{label:'<spring:message code="4000_07" />'},
		]
		
		InitselectTableControl(function (data) {
			reload_trainManage();
		},url, type , postData, labelList,null,'<spring:message code="auto_655" />',false,{project:selTrainMgrParam.project})
	}
	
	$("#configManage").click(function(){
		if(GetSelectRowData().length<=0 || !GetSelectRowData()){
			OpenMsgDlg(getLanguage('x_0346'));
			return
		}
		let url = '/mainFrame/trainWeb/Course/queryOTSStandardSnapList'
		let	type = 'type_condition'
		let	postData = {
			projectName :selTrainMgrParam.project,
			querycolumn: JSON.stringify(['id','sname','type','simultime','members','createtime','desc','oper']),
			idcolumn: "id",
			sidx: "ename",
			sord: 'desc',
			taskid:selTrainMgrParam.taskid,
		}
		let	labelList=[
			{label:'<spring:message code="2001_31" />'},
			{label:'<spring:message code="0000_root" />'},
			{label: getLanguage('x_0347')},
			{label: getLanguage('x_0338')},
			{label: getLanguage('x_0348')},
			{label: getLanguage('auto_1209')},
			{label:'<spring:message code="4000_07" />'},
		]
		let filterLbale = [{label:getLanguage('4000_16'),key:'hmi'}]
		
		InitselectTableControl(function (data) {

		},url, type, postData, labelList,filterLbale,getLanguage('x_0349'),false)
	})
	$("#faultManage").click(function(){

		let userList = GetSelectRowData()
		let publishState = sessionStorage.getItem("cPubState")
		let offline = []
		
		if(!parseInt(publishState)){
			OpenMsgDlg(getLanguage('x_0350'))
			return false;
		}
		if(userList.length<=0 || !userList){
			OpenMsgDlg(getLanguage('x_0346'));
			return
		}
		offline = userList.filter(val=>{return val.isonline !== getLanguage("auto_676") }).map(el=>{return el.ename})
		if(offline.length >0){
			OpenMsgDlg(getLanguage('auto_2201')+offline.join()+getLanguage('x_0351'));
			return
		}
		
		OpenFaultManageDlg(function (list,type) { 
			reload_trainManage();
		},{ 
			courseid: selTrainMgrParam.courseid,
			taskid:selTrainMgrParam.taskid,
			projectName:selTrainMgrParam.project,
			userList:GetSelectRowData(),
		})
	})

	// 活动故障
	$("#activityFaultManage").click(function(){

		let url = '/mainFrame/trainWeb/Course/queryOTSEffectFault'
		let	type = 'type_activityFaultManage'
		let	postData = {
			querycolumn: JSON.stringify(["id","name","desc","type","members","oper",'ptype']),//"delay","targetvalue","period",
			idcolumn: "id",
			sidx: "ename",
			sord: 'desc',
			taskid:selTrainMgrParam.taskid,
		}
		let	labelList=[
			{label: getLanguage('x_0335')}, 
			{label: getLanguage('x_0336'), width: 150}, 
			{label: getLanguage('x_0337')}, 
			// {label:'延迟时间（s）',width:150}, 
			// {label:'目标值'}, 
			// {label:'渐变周期'}, 
			{label: getLanguage('x_0338')}, 
			{label:'<spring:message code="4000_07" />'},
		]
		let p={
			courseid: selTrainMgrParam.courseid,
			taskid:selTrainMgrParam.taskid,
			projectName:selTrainMgrParam.project,
			userList:GetSelectRowData(),
		}
		
		InitselectTableControl(function (data) {
			reload_trainManage();
		},url, type , postData, labelList,null,getLanguage('x_0343'),false,p)
	})

	$("#query_selOTSTrain").click(function(){
		reload_trainManage();
    })
    
	$("#clear_selOTSTrain").click(function(){  
		$(".train_filter_cell").val(""); 
    })

    function reload_trainManage() {
		
		var param = {
			...selTrainMgrParam,
			"ename": $("#train_filter_name").val()

		};
		$('#selOTSTrainMgrTable').jqGrid("clearGridData");
		$("#selOTSTrainMgrTable").jqGrid('appendPostData', param);
		$("#selOTSTrainMgrTable").jqGrid('setGridParam', {
			datatype: 'json'
		}).trigger('reloadGrid');
	}

	//获取选中行数据
	function GetSelectRowData(){
		var rowIds = $("#selOTSTrainMgrTable").jqGrid("getGridParam", "selarrrow");
		var selectRowData=[];
		for (var k = 0; k < rowIds?.length; k++) {
			var rowData=$("#selOTSTrainMgrTable").jqGrid('getRowData', rowIds[k]); 
			selectRowData.push(rowData);
		}
		return selectRowData;
	}
</script>
