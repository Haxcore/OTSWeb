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
	#trainDetailVue .cell{
		display: contents;
	}
	#trainDetailVue .state-desc{
		width: fit-content;
		height: 35px;
		padding: 4px 10px 0 0;
	}
	#trainDetailVue .state-div{
		display: flex;
	}
	.state{
		display: inline-block;
		width: 22px;
		height: 22px;
		border-radius: 50%;
		margin-left: 5px;
	}
	.unStart{
		background:#d1be1e ;
	}
	.canStart{
		background:#42bbe8 ;
	}
	.noScore{
		background:#cf2b2b ;
	}
	.Score{
		background:#79df79 ;
	}
	.cellCenter{
		display: flex;
		align-items: center;
		width: 150px;
	}
	.stateExplain{
		border-left: 3px solid #42bbe8;
		padding-left: 5px;
        font-size: 16px;
	}
    table{
        border-spacing: 0px !important
    }
    .el-table th.is-leaf{
        padding-left: 10px !important;
    }
 
</style> 

<body style="overflow: hidden;">
<form>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
    <!-- 成绩下的步骤详情对话框 -->
	<div id="trainDetailsDlg" style="display: none">
		<div id="trainDetailVue">
			<div style="display: flex;justify-content: space-between;margin-bottom: 20px;">
				<table class="state-div">
					<th><span class="stateExplain"><spring:message code='x_0680'/></span> </th>
					<tr style="display: flex;margin-top: 18px;">
						<td > <spring:message code='auto_2480'/></td>
						<td class="cellCenter" ><span><spring:message code='z_0482'/></span>  <span class="state unStart"></span> </td>
						<td class="cellCenter" ><span><spring:message code='z_0483'/></span> <span class="state canStart"></span> </td>
						<td class="cellCenter" ><span><spring:message code='z_0484'/></span> <span class="state Score"></span> </td>
						<td class="cellCenter" ><span><spring:message code='z_0485'/></span> <span class="state noScore"></span> </td>
					</tr>
					<tr style="display: flex;margin-top: 12px;">
						<td><spring:message code='auto_2482'/></td>
						<td class="cellCenter" ><span><spring:message code='z_0486'/></span> <img src="/mainFrame/otsWeb/icon/general.svg" style="transform: scaleY(-1);padding-left: 5px;" alt=""> </td>
						<td class="cellCenter" ><span><spring:message code='z_0487'/></span> <img src="/mainFrame/otsWeb/icon/quality.svg" style="padding-left: 5px;" alt=""> </td>
						<td class="cellCenter" style="width: 370px;" colspan="2"><span><spring:message code='z_0488'/>、<spring:message code='z_0489'/>、<spring:message code='z_0490'/><img src="/mainFrame/otsWeb/icon/mix.svg" style="padding-left: 5px;" alt=""> </span></td>
					</tr>
				</table>
				<button class="btn btn-primary " type='button' style="height: 40px !important;" @click="onExportDetail">
					<spring:message code='auto_1532'/>
				</button>
			</div>

			

			<el-table border :data="data.detailList" row-key="stepid" :header-cell-style="{background:'#f5f7fa',fontWeight:'bold',marginTop:'15px'}"
			:tree-props="{children:'stepData',}" :span-method="arraySpanMethod"  default-expand-all>

				<el-table-column prop="_no" label="<spring:message code='4000_28'/>" min-width="60"></el-table-column>
				<el-table-column prop="State" align="center" label="<spring:message code='x_0681'/>" min-width="50">
					<template slot-scope="scope">
						<el-image style="width:25px;height:25px;" :src='scope.row.State' :title="scope.row.Type"></el-image>
					</template>
				</el-table-column>
				<el-table-column prop="stepName" label="<spring:message code='z_0476'/>" min-width="60"></el-table-column>
				<el-table-column prop="ConStr" label="<spring:message code='auto_2687'/>" min-width="150"></el-table-column>
				<el-table-column prop="Desc" label="<spring:message code='auto_1209'/>" min-width="150"></el-table-column>
				<!-- <el-table-column prop="TooBig" label="<spring:message code='x_0682'/>" min-width="130"></el-table-column>
				<el-table-column prop="TooSmall" label="<spring:message code='x_0683'/>" min-width="130"></el-table-column> -->
				<el-table-column prop="DeviationUp" label="<spring:message code='x_0684'/>" min-width="100"></el-table-column>
				<el-table-column prop="DeviationDown" label="<spring:message code='x_0685'/>" min-width="100"></el-table-column>
				<el-table-column prop="finish" label="<spring:message code='x_0686'/>" min-width="60"></el-table-column>
				<el-table-column prop="Score" label="<spring:message code='x_0687'/>" min-width="60"></el-table-column>
				<el-table-column prop="Getsocre" label="<spring:message code='z_0479'/>" min-width="130"></el-table-column>
				<el-table-column prop="TimerStr" label="<spring:message code='z_0480'/>" min-width="130"></el-table-column>
				
				
			</el-table>
		</div>
	</div>
</form>
</body>
	
<script type="text/javascript">

	var dlgDetailVue;
    var step_callBack = false;
    var step_Inner = false;
    var step_param = null;
    var g_stepDlg = null;
	var langStr = getLangCode();
	if (langStr === "EN") {
		ELEMENT.locale(ELEMENT.lang.en);
	}
    function openCourseScoreStepInner(callBack,param) {

		step_callBack = callBack;
		step_param = param;
        
        if (!step_Inner) {
            step_Inner = true;

            dlgDetailVue = new Vue({
                el:"#trainDetailVue",
                data(){
                    return{
                        rowId:'',
                        detailUrl:'',
                        exportUrl:'',
                        type:'',
                        data:{
                            detailList:[],
                        },
                    }
                },
                methods: {					 
                    arraySpanMethod({row,column,rowIndex,columnIndex}){
                        if( row.stepData ){
                            return [1,13]
                        }
                    },
                    headerStyle(){
                        return 'background:#f2f2f2'
                    },
                    onExportDetail() {
                        // 教师站成绩---'rid'
                        // ots培训报表--'answerid'
                        let param1 = {"answerid":this.rowId}
                        let param2 = {"rid":this.rowId}
                        let param = this.type === 'teacher' ? param2 : param1
                        turnpage(this.exportUrl,param ); 
                    }
                }					 
            });

            //初始化线下任务预览附件窗口
            g_stepDlg = $("#trainDetailsDlg").dialog({
                autoOpen: false,
                width:getClientWidth()/1.2,
                height:getClientHeight()/1.2,
                title: getLanguage('z_0716'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons: [{
                            text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                g_stepDlg.dialog("close");
                            }
                        }],
                close: function () { 

                }
            });

        }
        
        dlgDetailVue.rowId = step_param.rowId
        dlgDetailVue.detailUrl = step_param.detailUrl
        dlgDetailVue.exportUrl = step_param.exportUrl
        dlgDetailVue.type = step_param?.type
		openScoreDetailFunc()
        

        return false;
    }
    
    

	function getProDate(element){

		var param = {
			'stepid': element.ID,
			'stepName': element.ProName,
			'stepScore': 0,
		};
		var children = element.Children;
		var childrenArray = [];
		var total = 0;
		if (!IsNull(children)) {
			children.forEach(element => {

				if(element.IsPro){
					childrenArray.push(getProDate(element));
					return true;//类似于continue
				}


				total += parseFloat(element.Getsocre);
				var stepParam = {
					'stepid': element.ID,
					'stepName': element.Name,
					'stepScore': parseFloat(element.Getsocre).toFixed(2),
					'ConStr': element.ConStr,
					'Desc': element.Desc,
					'DeviationDown': element.DeviationDown,
					'DeviationMaxDown': element.DeviationMaxDown,
					'DeviationMaxUp': element.DeviationMaxUp,
					'DeviationUp': element.DeviationUp,
					'GetValue': element.GetValue,
					'Getsocre': parseFloat(element.Getsocre).toFixed(2),
					'ID': element.ID,
					'Level': element.Level,
					'Name': element.Name,
					'OpName': element.OpName,
					'ProID': element.ProID,
					'ProName': element.ProName,
					'Score': element.Score,
					'SetValue': element.SetValue,
					'State': getStateDesc(element.State,element.Type),
					'TimerStr': element.TimerStr == "UnFinished" ? getLanguage("4000_39"): element.TimerStr,
					'TooBig': element.TooBig,
					'TooSmall': element.TooSmall,
					'Type': element.Type,
					"finish":element.finish || "#",
					'Type': getTypeDesc(element.Type),
				};

				childrenArray.push(stepParam);
			});
			param.stepScore = total.toFixed(2);
			param.stepData = childrenArray;
		}

		return param;	 
	}


	function getStateDesc(state, type) {
			switch (state) {// '/mainFrame/otsWeb/icon/CurveCorrect.png',
				
				case 1: {//"满足起始条件"
					switch (type) {
						case "Generalstep": {
							return '/mainFrame/otsWeb/icon/GenStart.png';
						}
						case "Qualitystep": {
							return '/mainFrame/otsWeb/icon/QuaStart.png';
						}
						case "Curvetrackstep": {

						}
						case "PointFittingTrajectoryStep": {

						}
						case "PolylineittingStep": {
							return '/mainFrame/otsWeb/icon/CurveStart.png';
						}
						default: {
							return "";
						}
					}
				}

				case 3: {//"步骤结束且得分"
					switch (type) {
						case "Generalstep": {
							return '/mainFrame/otsWeb/icon/GenCorrect.png';
						}
						case "Qualitystep": {
							return '/mainFrame/otsWeb/icon/QuaCorrect.png';
						}
						case "Curvetrackstep": {

						}
						case "PointFittingTrajectoryStep": {

						}
						case "PolylineittingStep": {
							return '/mainFrame/otsWeb/icon/CurveCorrect.png';
						}
						default: {
							return "";
						}
					}
				}
				case 4: {//"步骤结束且未得分"
					switch (type) {
						case "Generalstep": {
							return '/mainFrame/otsWeb/icon/GenError.png';
						}
						case "Qualitystep": {
							return '/mainFrame/otsWeb/icon/QuaError.png';
						}
						case "Curvetrackstep": {

						}
						case "PointFittingTrajectoryStep": {

						}
						case "PolylineittingStep": {
							return '/mainFrame/otsWeb/icon/CurveError.png';
						}
						default: {
							return "";
						}
					}
				}
				default: {
						

					switch (type) {
						case "Generalstep": {
							return '/mainFrame/otsWeb/icon/GenWait.png';
						}
						case "Qualitystep": {
							return '/mainFrame/otsWeb/icon/QuaWait.png';
						}
						case "Curvetrackstep": {

						}
						case "PointFittingTrajectoryStep": {

						}
						case "PolylineittingStep": {
							return '/mainFrame/otsWeb/icon/CurveWait.png';
						}
						default: {
							return "";
						}

					}

					
				}

			}

		}

	function getTypeDesc(type){
		switch(type){
			case "Generalstep":{
				return getLanguage('z_0486');
			}
			case "Qualitystep":{
				return getLanguage('z_0487');
			}
			case "Curvetrackstep":{
				return getLanguage('z_0488');
			}
			case "PointFittingTrajectoryStep":{
				return getLanguage('z_0489');
			}
			case "PolylineittingStep":{
				return getLanguage('z_0490');
			}
			default :{
				return "";
			}

		}
	}


	function openScoreDetailFunc() {
        let param1 = {"answerid":step_param.rowId}
        let param2 = {"rid":step_param.rowId}
        let param = step_param.type === 'teacher' ? param2 : param1

		PostRequest(step_param.detailUrl,
			function (data) {
				dlgDetailVue.data=[];
				if (!IsNull(data)) {

					var dataArray=[];
					data.data.forEach(element => {

						var detailDataArray=element.detail;

						detailDataArray.forEach(element => {							 

							dataArray.push(getProDate(element));
						});
						
					});
					let list = dlgDetailVue.data.detailList = dataArray;

					list.map((val) => {
						if (val.stepData && val.stepData.length > 0) {
							DG(val)
						}
					})

					function DG(temp) {
						if (!temp.stepData) return
						if (temp.stepData && temp.stepData.length > 0) {
							temp._no = temp.stepName + '   ' + getLanguage('z_0751') + temp.stepScore

							temp.stepData.map((_e, index) => {
								_e._no = index + 1
								DG(_e)

							})
						}

					}

                    g_stepDlg.dialog("open");
				}


			}, param);
	}

</script>
