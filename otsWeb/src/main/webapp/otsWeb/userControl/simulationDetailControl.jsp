<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<style>
    .exam_info{
        display: flex;
        justify-content: center;
        flex-direction: column;
        align-items: center;
        margin-bottom: 12px;
    }
    .exam_subtitle{
        display: flex;
        align-items: center;
    }
    .exam_info_title{
        font-size: 16px;
        font-weight: 600;
        line-height: 30px;
        color: black;
    }
    .exam_info_subtitle{
        line-height: 24px;
        margin-left: 20px;
    }
    .exam_group{
        margin: 20px 0;
    }
    .exam_group_title{
        font-weight: 600;
        color: black;
        margin: 22px 0;
    }
    table {
        border-spacing: 0px !important;
    }
    .el-table td, .el-table th {
        padding: 6px 0 !important;
    }
</style> 
<body style="overflow: hidden;">
<form>
<%@ include file="../../commonResource/jsp/head.jsp"%>
<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />


    <div id="simulationDetailControl" style="display: none;">
        <div id="simulationDetailControl_Vue">
            <div class="exam_info">
                <div class="exam_info_title">{{info.name}}</div>
                <div class="exam_subtitle">
                    <div class="exam_info_subtitle">{{lang.score}}：{{info.score}}</div>
                    <div class="exam_info_subtitle">{{lang.startTime}}：{{info.start}}</div>
                    <div class="exam_info_subtitle">{{lang.endTime}}：{{info.end}}</div>
                </div>
                
            </div>
            <div class="exam_group" v-for="(item,index) in examList" :key="index">
                <div class="exam_group_title">{{lang.title}}：{{item.title}}</div>
                <div v-for="(exam,indey) in item.examDetailDesc" :key="indey+'_exam'" style="margin: 14px 40px;">
                    <el-table :data="exam" :header-cell-style="{backgroundColor:'#d5e6fc',color:'#6a6c6e'}">
                        <el-table-column prop="examTime" :label="lang.time" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="useTime" :label="lang.simTime"  show-overflow-tooltip></el-table-column>
                        <el-table-column prop="question" :label="lang.title"  show-overflow-tooltip></el-table-column>
                        <el-table-column prop="description" :label="lang.despscription" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="score" :label="lang.score" show-overflow-tooltip></el-table-column>
                    </el-table>
                </div>
                <div v-for="(rule,indez) in item.ruleDetailsDesc" :key="indez+'_rule'"  style="margin: 14px 40px;">
                    <el-table :data="rule" :header-cell-style="{backgroundColor:'#d5e6fc',color:'#6a6c6e'}">
                        <el-table-column prop="question" :label="lang.title" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="description" :label="lang.despscription"  show-overflow-tooltip></el-table-column>
                        <el-table-column prop="scoringDetails" :label="lang.detail"  show-overflow-tooltip></el-table-column>
                        <el-table-column prop="scoreDesc" :label="lang.score" show-overflow-tooltip></el-table-column>
                        <el-table-column prop="deduction" :label="lang.lose" show-overflow-tooltip></el-table-column>
                    </el-table>
                </div>
            </div>
        </div>
        
	</div>

</form>
</body>
	
<script type="text/javascript">

var SimulationDetail_CallBack = null
var SimulationDetail_Param = null
var SimulationDetail_Flag = null
var SimulationDetail_Dialog = null
var SimulationDetail_Vue = null

function OpenSimulationDetailInner(callBack,params) {

    SimulationDetail_CallBack = callBack;
    SimulationDetail_Param = params


    if (!SimulationDetail_Flag) {

        SimulationDetail_Flag = true;		

        SimulationDetail_Vue = new Vue({
			el:"#simulationDetailControl_Vue",
			data() {
				return {
                    lang:{
                        time:getLanguage('auto_1409'),
                        simTime:getLanguage('x_0347'),
                        title:getLanguage('z_1130'),
                        despscription:getLanguage('y_0278'),
                        score:getLanguage('auto_2024'),
                        detail:getLanguage('y_0279'),
                        lose:getLanguage('y_0280'),
                        startTime:getLanguage('0000_starttime'),
                        endTime:getLanguage('0000_endtime'),
                    },
                    info:{},
					examList:[]
				}
            },
        })
        
        SimulationDetail_Dialog = $("#simulationDetailControl").dialog({

            autoOpen : false,
            width : getClientWidth() * 0.7,
            title : getLanguage("auto_655")+"",
            height : getClientHeight() *0.8,
            modal : true,
            appendTo : "form",
            draggable : true,
            resizeable : true,
            close : function() {
                SimulationDetail_Dialog.dialog("close");
            }
        });
    } 
    
    
    let info = JSON.parse(params.details)
    let list = []
    Object.keys(info).forEach((key,index)=>{

        let tempObj = info[key]
        let obj = {
            title:info[key]['examDetailDesc_'+[index+1]]?.exam_1?.question,
            examDetailDesc:[],
            ruleDetailsDesc:[],
        }
        Object.keys(tempObj).forEach(key2=>{
            let type = key2.split('_')[0]
            let tempItem = tempObj[key2]
            let list2 = []
            Object.keys(tempItem).forEach(key3=>{
                list2.push(tempItem[key3])
            })
            if(type === 'examDetailDesc'){
                obj.examDetailDesc.push(list2)
            }else{
                obj.ruleDetailsDesc.push(list2)
            }
        })


        list.push(obj)
    })
    
    SimulationDetail_Vue.examList = list
    SimulationDetail_Vue.info = params
    SimulationDetail_Dialog.dialog("open");
    return false;
}

    
</script>
