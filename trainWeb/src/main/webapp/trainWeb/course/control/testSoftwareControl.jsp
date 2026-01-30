<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .downBtn{
        width: 100%;
        background: #647efd;
        border: none;
        height: 35px;
        border-radius: 4px;
        color: #fff;
        font-weight: 500;
        margin-bottom: 10px;
    }
    button[disabled]{
        cursor: not-allowed !important;
        background: #abbac3 !important;
    }
    .test_nav{
        width:50%; 
        display: flex;
        flex-direction: column;
        align-items: center;
    }
    .tips{
        font-size: 16px;
        margin-bottom: 50px;
        margin-top: -25px;
    }
    .el-form-item {
        margin-bottom: 0 !important;
    }
    .el-form-item__content{
        line-height: 38px !important;
        margin-left: 150px !important;
        color: #999999 !important;
        font-size: 15px !important;
    }
    .el-form-item__label{
        font-size: 15px !important;
        color: #767676 !important;
        line-height: 38px !important;
        font-weight: 600;
    }
    /* jq对话框样式修改 */
    .ui-dialog, .ui-jqdialog{
        border: none !important;
        border-radius: 12px !important;
    }
    .ui-dialog .ui-dialog-titlebar {
        background: #e6e6e6 !important;
        color: #777777 !important;
        padding: 10px 10px 10px 20px !important;
    }
    .ui-dialog .ui-dialog-buttonpane{
        border-top: none !important;
        background-color: #fff !important;
    }
    .main_tip{
        color: #474747;
        font-size: 20px;
        font-family: '微软雅黑';
        text-align: center;
    }
    .sub_tip{
        margin-top: 10px;
        color: #909090;
    }
</style>
<form >
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

    <div id="testSoftwareInner" style="display: none;">
        <div id="main_container" style="display: flex;justify-content: center;">
            <div v-show="showTest" class="test_nav">
                <img src="/mainFrame/trainWeb/img/download.png" alt="<spring:message code='Environment not detected'/>" 
                    style="width: 140px;margin-bottom:35px;cursor: pointer;"
                    @click="hanlderDownLoad">
                <!-- <div class="tips" v-if="!isotsenviroment && isLocalEnviroment">
                    <spring:message code="z_0541" />
                </div>
                <div class="tips" v-if="!isotsconfiguration && isotsenviroment  && isLocalEnviroment">
                    <spring:message code="z_0542" />
                </div> -->

                <div v-if="!isLocalEnviroment" @click="downLocalEnviroment" style="cursor: pointer;">
                    <div class="main_tip"><spring:message code="z_0537" /></div>
                    <div class="sub_tip"><spring:message code='x_0364'/></div>
                </div>

                <div class="main_tip"
                    v-if="!isotsenviroment && isLocalEnviroment"
                    @click="downOTSsoftware"
                ><spring:message code="z_0538" /></div>

                <div class="main_tip"
                    v-if="!isotsconfiguration && isotsenviroment  && isLocalEnviroment" 
                    @click="downOTSConfigFile" 
                ><spring:message code="z_0539" /></div>

                <div style="height: 50px;"></div>
                
            </div>
            <div v-show="!showTest" class="test_nav" style="width: 93%;margin-top: 15px;">
                <el-form ref="form" label-width="120px">
                    <el-form-item label="<spring:message code='2001_29'/>："> {{detail?.project || '-'}}</el-form-item>
                    <el-form-item label="<spring:message code='2001_30'/>："> {{detail?.km || '-'}}</el-form-item>
                    <el-form-item label="HMI<spring:message code='2001_26'/>："> {{detail?.hmi || '-'}}</el-form-item>
                    <el-form-item label="<spring:message code='y_0028'/>：">{{detail?.subProcess || '-'}} </el-form-item>
			        <el-form-item label="<spring:message code='y_0029'/>：">{{detail?.dataConmmu || '-'}} </el-form-item>
                    <el-form-item label="<spring:message code='0000_starttime'/>："> {{detail?.start|| '-' }}</el-form-item>
                    <el-form-item label="<spring:message code='0000_endtime'/>："> {{detail?.end || '-'}}</el-form-item>
                    <el-form-item label="<spring:message code='auto_2308'/>："> {{detail?.minviewTime || '-'}}分钟</el-form-item>
                </el-form>
                <div style="display: flex;justify-content: flex-end;margin: 20px auto 10px auto;width: 100%;">
                    <el-button size="medium" type="primary" plain round  @click="intoExam">
                        {{type == 'otstraintask' ? "<spring:message code='auto_2486'/>":"<spring:message code='z_0540'/>"}}
                    </el-button>
                </div>
                
            </div>
        </div>
    </div>
</form>



<script type="text/javascript" language="javascript">

	var testEnvironCallBack = null;
	var testEnvironParam = null;
    var g_testEnvironInner = false;
    var g_testEnvironDlg = null;
    var titleDlg = null
    var navVue = null

    function openSoftwareInner(callBack,param) {
        console.log('param==>',param);
		testEnvironCallBack = callBack;
        testEnvironParam = param;
       
        if (!g_testEnvironInner) {
            g_testEnvironInner = true;
        
            navVue = new Vue({
                el: "#main_container",
                data() {
                    return {
                        showTest:true,
                        isLocalEnviroment:testEnvironParam.islocalenviroment,
                        isotsenviroment:testEnvironParam.isotsenviroment,
                        isotsconfiguration:testEnvironParam.constent!==-1?testEnvironParam.isotsconfiguration:false,
                        detail:testEnvironParam.data,
                        type:'',
                    }
                },
                methods: {
                    hanlderDownLoad(){
                        debugger;
                        if(!this.isotsconfiguration && this.isotsenviroment && this.isLocalEnviroment){
                            this.downOTSConfigFile()
                        }else if(!this.isotsenviroment && this.isLocalEnviroment){
                            this.downOTSsoftware()
                        }else if(!this.isLocalEnviroment){
                            this.downLocalEnviroment()
                        }
                    },
                    downLocalEnviroment(){
                        console.log('下载本地服务');
                        let _this = this
                        formatAjaxToPromise({
                            url:'/mainFrame/downLocalEnviroment',
                            type:'get',
                            data: {},
                            processData: true
                        }).then(res=>{
                            if(res.path){
                                window.open(res.path, "_blank"); 
                            }
                            g_testEnvironDlg.dialog("close");
                        }).catch(err=>{
                            _this.$message.error(getLanguage('x_0365'))
                        })
                    },
                    downOTSsoftware(){
                        console.log('下载OTS软件检测');

                        testEnvironCallBack('OTSsoftware')
                        g_testEnvironDlg.dialog("close");
                    },
                    downOTSConfigFile(){
                        console.log('下载组态');

                        testEnvironCallBack('OTSConfigFile')
                        if(testEnvironParam?.websocket?.readyState !== WebSocket.OPEN){
                            g_testEnvironDlg.dialog("close");
                        }
                    },
                    intoExam(){
                        testEnvironCallBack('intoExam')
                        if(testEnvironParam?.websocket?.readyState !== WebSocket.OPEN){
                            g_testEnvironDlg.dialog("close");
                        }
                    },
                    wsOnMessage(){
                        let ws = testEnvironParam.websocket
                        let _this = this
                        ws.onmessage = function(e){
                            let res = JSON.parse(e.data)
                            switch (res.type) {
                                case 'downloadOTSConfiguration':
                                    _this.$message({
                                        type:res.state==0?'error':res.mes == getLanguage('x_0366') ? 'warning':res.mes == getLanguage('x_0367') ?'success' :null,
                                        message: res.mes == getLanguage('x_0366') ? getLanguage('x_0368') : res.mes == getLanguage('x_0367') ? getLanguage('x_0369') : getLanguage('x_0370'),
                                        duration:5000,
                                    })
                                    break;
                                case 'downloadOTS':

                                    _this.$message({
                                        type:res.state==0?'error':'success',
                                        message: res.mes == getLanguage('x_0366') ? getLanguage('x_0371') : res.mes,
                                        duration:5000,
                                    })
                                    break;
                                case 'openClient':
                                    _this.$message({
                                        type:res.state == 1 ? 'success' : 'error',
                                        message: res.state == 1 ? getLanguage('x_0372') : getLanguage('x_0373'),
                                        duration:5000,
                                    })
                                    break;
                                case 'detectHmiConfiguration':
                                    console.log('detectHmiConfiguration',res);

                                    _this.$message({
                                        type:res.state == 1 ? 'success' : 'error',
                                        message: res.state == 1 ? res.mes : getLanguage('x_0374'),
                                        duration:5000,
                                    })
                                    break;
                                default:
                                    break;
                            }
                                
                        }

                    }
                },

            });			
                        
            
            g_testEnvironDlg = $("#testSoftwareInner").dialog({
                autoOpen: false,
                width:getClientWidth()/3.2,
                height:'auto',
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                close: function () {

                }
            });

        } 
        

        if(testEnvironParam.websocket){
            //新注册onmessge回调使得父组件回调失效
            //navVue.wsOnMessage()
        }
        if(param.type === 'test'){
            titleDlg = '软件环境检测' 
            navVue.isLocalEnviroment = testEnvironParam?.islocalenviroment,
            navVue.isotsenviroment = testEnvironParam?.isotsenviroment 
            navVue.isotsconfiguration = testEnvironParam.constent!==-1?testEnvironParam.isotsconfiguration:false,
            navVue.showTest = true
        }else{
            if(param.type_Dlg === 'otstraintask'){
                titleDlg = '<spring:message code="otstraintask"/>'
                navVue.showTest = false
                navVue.detail = testEnvironParam?.data
                
            }else if(param.type_Dlg === 'otstraintaskpractice'){
                titleDlg = '<spring:message code="otstraintaskpractice"/>'
                navVue.showTest = false
                navVue.detail = testEnvironParam?.data
            }
        } 
        navVue.type = testEnvironParam.type_Dlg
        g_testEnvironDlg.dialog("option","title",titleDlg).dialog("open");

        return false;
    }
    
</script>
