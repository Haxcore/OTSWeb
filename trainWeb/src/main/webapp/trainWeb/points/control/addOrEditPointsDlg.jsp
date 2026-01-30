<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .el-date-editor .el-range-separator,.el-date-editor .el-range__icon{
        line-height: 24px !important;
    }
    #pointsControlVueDom{
        padding: 20px;
    }
    .el-select{
        max-width: 100% !important;
    }
    .setting{
        display: flex;
        align-items: center;
    }
    .copytips{
        line-height: 0;
        color: red;
        margin-top: 0px;
        font-size: 12px;
    }
</style>
<form>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="pointsControlDom" >
        <div id="pointsControlVueDom">
            <el-form :model="formData" ref="myForm" label-width="130px" :rules="rules">
                
                <el-form-item label="<spring:message code='0000_root'/>：" prop="type">
                    <div style="height: 48px;">
                        <el-select v-model="formData.type" style="width: 100%;" :disabled="showcopy">
                            <el-option v-for="(op,index) in options" :key="index"
                                :value="op.value"
                                :label="op.label"
                            ></el-option>
                        </el-select>
                        <span v-if="showcopy" class="copytips">
                            <spring:message code='y_0215'/>
                        </span>
                    </div>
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
                <el-form-item label="<spring:message code='y_0163'/>：" v-if="showcopy">
                    <el-switch v-model="formData.copyMember" active-value="checked"
                        @change="changeSwtich($event)"></el-switch>
                </el-form-item>
            </el-form>
        </div>
    
    </div>
</form>


<script type="text/javascript" language="javascript">
    var langStr = getLangCode();
    if (langStr === "EN") {
        ELEMENT.locale(ELEMENT.lang.en);
    }
    var pointsControlFlag = false
    var pointsControlCallBack = null;
	var pointsControlParam = false;
	var pointsControlDlg = false;
	var pointsControlVue = false;

    function openPointsControlInner(callBack,param) {

        pointsControlCallBack = callBack;
        pointsControlParam = param;

        if (!pointsControlFlag) {
        	pointsControlFlag = true;

            pointsControlDlg = $("#pointsControlDom").dialog({
                autoOpen: false,
            	width:parent.getContentWidth()*0.46,
                title: "",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                close: function () {
                    pointsControlDlg.dialog("close")
                    pointsControlVue.$refs.myForm.resetFields();
                },
                buttons:[
                        {
                        	text:"<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () { 

                                pointsControlVue.$refs.myForm.validate((valid) => {
                                    if (valid) {
                                        pointsControlCallBack(pointsControlVue.formData)
                                        pointsControlDlg.dialog("close")
                                        pointsControlVue.$refs.myForm.resetFields();
                                    } else {
                                        console.log('表单验证不通过');
                                    }
                                });
                            }
                        },{
                        	text:"<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () { 
                                pointsControlDlg.dialog("close")
                                pointsControlVue.$refs.myForm.resetFields();
                            }
                        }
                    ],
            });
            
            pointsControlVue = new Vue({
                el: "#pointsControlVueDom",
                data() {
                    return {
                        showcopy:false,
                        dateRange:[],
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
                            remark:''
                        },
                        rules: {
                            name: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                            type: [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
                            isPublic: [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }]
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

                methods: {
                    changeSwtich(param) {
                        this.formData.copyMember = param === 'checked' ? 'checked' : ''
                        console.log('changeSwtich', param);
                    },
                }
            });
	
        } 
        const { typeDlg,form } = pointsControlParam
        if(typeDlg == 'add'){
            pointsControlDlg.dialog('option','title',getLanguage('y_0031'))
            pointsControlVue.showcopy = false
            pointsControlVue.formData = {
                name:'',
                type:'',
                isPublic:'',
                remark:''
            }
        }else{
            pointsControlVue.formData = { 
                ...form,
                type:form.typeIndex,
                startTime:form.startTime ? new Date(timeNumberToDate(form.startTime)) : '' ,
                endTime:form.endTime ? new Date(timeNumberToDate(form.endTime)): '',
            }
            pointsControlVue.showcopy = true
            pointsControlDlg.dialog('option','title',getLanguage('auto_699'))
        }
        pointsControlVue.$refs.myForm.resetFields();
        pointsControlDlg.dialog("open");
        return false;

    }

	
</script>
