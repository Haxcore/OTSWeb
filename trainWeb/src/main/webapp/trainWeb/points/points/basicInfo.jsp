<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    #pointsInfoDom {
        padding: 20px;
    }
    .el-input__icon{
        line-height: 31px !important;
    }
    .el-select{
        max-width: none !important;
    }
</style>
<form>
    <%@ include file="../../../commonResource/jsp/head.jsp"%>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="pointsBasicInfoDom">
        <div id="pointsInfoDom">
            <el-form :model="formData" label-width="120px" :rules="rules" ref="myForm" style="width: 50%;">

                <el-form-item label="<spring:message code='0000_root'/>：" prop="type">
                    <el-select v-model="formData.type" style="width: 100%;">
                        <el-option v-for="(op,index) in options" :key="index"
                            :value="op.value"
                            :label="op.label"
                        ></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="<spring:message code='4000_16'/>：" prop="name">
                    <el-input v-model="formData.name"></el-input>
                </el-form-item>
                <el-form-item label="<spring:message code='y_0121'/>：" prop="isPublic">
                    <el-select v-model="formData.isPublic" style="width: 100%;">
                        <el-option label="<spring:message code='auto_676'/>" :value="true"></el-option>
                        <el-option label="<spring:message code='auto_677'/>" :value="false"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="<spring:message code='0000_starttime'/>：" >
                    <el-date-picker style="width: 100%;" v-model="formData.startTime"
                        placeholder="<spring:message code='auto_1404'/>"
                        :picker-options="startPickerOptions" value-format="yyyy-MM-dd HH:mm:ss" type="date">
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="<spring:message code='0000_endtime'/>：" >
                    <el-date-picker style="width: 100%;" value-format="yyyy-MM-dd HH:mm:ss"
                        v-model="formData.endTime" placeholder="<spring:message code='auto_1406'/>"
                        :picker-options="endPickerOptions" type="date"
                    ></el-date-picker>
                </el-form-item>
                <el-form-item label="<spring:message code='0000_5'/>：">
                    <el-input v-model="formData.remark" type="textarea" maxlength="50" show-word-limit></el-input>
                </el-form-item>
                <el-form-item >
                    <el-button type="primary" @click="handlerSave"><spring:message code='auto_1217'/></el-button>
                </el-form-item>

            </el-form>
        </div>

    </div>
</form>


<script type="text/javascript" language="javascript">


    var pointsInfoVue = false;

    $(function (params) {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        pointsInfoVue = new Vue({
            el: "#pointsInfoDom",
            data() {
                return {
                    options:[
                        {label:getLanguage('auto_1358'),value:0},
                        {label:getLanguage('y_0082'),value:1},
                        {label:getLanguage('y_0083'),value:2},
                        {label:getLanguage('x_0132'),value:3},
                        {label:getLanguage('x_0133'),value:4},
                        // {label:getLanguage('x_0134'),value:5},
                        {label:getLanguage('x_0135'),value:6},
                        // {label:getLanguage('x_0504'),value:7},
                        // {label:getLanguage('z_0646'),value:8},
                        // {label:getLanguage('z_0647'),value:9},
                    ],
                    formData:{
                        name:'',
                        type:'',
                        isPublic:'',
                        startTime:'',
                        endTime:'',
                        remark:''
                    },
                    rules: {
                        name: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        type: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        isPublic: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }]
                    },
                    startPickerOptions: {
                        disabledDate: (time) => {
                            const {startTime,endTime} = this.formData
                            if(IsNull(startTime) && IsNull(endTime)){
                                return null
                            }else{
                                return time.getTime() > new Date(this.formData.endTime).getTime();
                            }
                        }
                    },
                    endPickerOptions: {
                        disabledDate: (time) => {
                            const {startTime,endTime} = this.formData
                            if(IsNull(startTime) && IsNull(endTime)){
                                return null
                            }else{
                                return time.getTime() < new Date(this.formData.startTime).getTime();
                            }
                        }
                    }
                }
            },
            mounted() {
                this.getForm()
            },
            methods: {
                getForm(){
                    let _this  = this

                    PostRequest('/mainFrame/trainWeb/creditPoint/basicInfo',function(data) {
                        if (data["result"] == 'Failed') {
                            OpenMsgDlg(data["param"]);
                        }else{
                            _this.formData = {
                                ...data,
                                type:data.typeIndex,
                                startTime:new Date(timeNumberToDate(data.startTime,true)),
                                endTime:new Date(timeNumberToDate(data.endTime,true)),
                            }
                            let public = data.isPublic == true ? 1 : 0
                            sessionStorage.setItem('currentPointIsPublic',public)
                        }
                    }, {id:GetRequest()["id"]});
                },
                handlerSave(){
                    let _this  = this
                    if(sessionStorage.getItem('pointsPubState')==1){
                        this.$message.warning(''+getLanguage('auto_1807'))
                        return
                    }
                    this.$refs.myForm.validate((valid) => {
                        if (valid) {
                            let _param = {
                                ..._this.formData,
                                startTime:timeNumberToDate(_this.formData.startTime,true),
                                endTime:timeNumberToDate(_this.formData.endTime,true),
                            }
                            PostRequest('/mainFrame/trainWeb/creditPoint/addOrEditCreditPoint',function(data) {
                                if (data["result"] == 'Failed') {
                                    OpenMsgDlg(data["param"]);
                                }else{
                                    _this.$message.success(''+getLanguage('auto_1761'))
                                }
                                _this.getForm()
                            }, _param);
                        } else {
                            console.log('表单验证不通过');
                        }
                    });
                }
              
            }
        });

    })
    
</script>