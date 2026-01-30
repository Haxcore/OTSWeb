<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .delete_nav {
        display: flex;
        align-items: center;
        width: 100%;
    }
    #competitionInfoVueDom .el-form-item{
        margin-bottom: 32px !important;
    }
    .competition-avatar-uploader input[type="file"] {
        display: none !important;
    }
    .competition-avatar-uploader .el-upload {
        border: 1px dashed #d9d9d9;
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
    }
    .competition-avatar-uploader .el-upload:hover {
        border-color: #409EFF;
    }
    .competition-avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 300px;
        height: 170px;
        line-height: 170px;
        position: relative;
    }
    .avatar {
        width: 300px;
        height: 170px;
        display: block;
    }
    #competitionInfoVueDom .el-icon-plus:before{
        position: absolute;
        top: 44%;
        left: 44%;
    }
    #competitionInfoVueDom .el-input__icon{
        line-height: 32px !important;
    }
    #competitionInfoVueDom .el-form-item__content{
        margin-top: 10px !important;
    }
    
</style>
<form>
    <%@ include file="../../commonResource/jsp/head.jsp"%>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="competitionInfoVueDom" style="padding: 20px;">
        <el-form :model="formData" label-width="120px" :rules="rules" ref="myForm">
            <el-row :gutter="20">
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='y_0165'/>：" prop="name">
                            <el-input v-model="formData.name"></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_root'/>：" prop="type">
                            <div class="delete_nav">
                                <div @click="handleButtonClick()" style="width:100% ;">
                                    <el-input readonly v-model="formData.type" placeholder="<spring:message code='y_0130'/>"
                                        style="width:98% ;"></el-input>
                                </div>
                                <span @click="clearSelect()" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_starttime'/>：">
                            <el-date-picker style="width: 100%;" v-model="formData.startTime"
                                placeholder="<spring:message code='0000_starttime'/>" value-format="yyyy-MM-dd HH:mm:ss" type="datetime">
                            </el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_endtime'/>：">
                            <el-date-picker style="width: 100%;" value-format="yyyy-MM-dd HH:mm:ss"
                                v-model="formData.endTime" placeholder="<spring:message code='0000_endtime'/>"
                                :picker-options="pickerOptions" type="datetime"></el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='z_0579'/>：">
                            <el-radio-group  v-model="formData.visible">
                                <el-radio :label="zero"><spring:message code='z_0580'/></el-radio>
                                <el-radio :label="one"><spring:message code='z_0581'/></el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item >
                            <el-button type="primary" size="small" @click="onSave"><spring:message code='auto_1217'/></el-button>
                        </el-form-item>
                    </div>
                </el-col>
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='auto_1663'/>：">
                            <el-switch v-model="formData.isOpen" 
                            :active-value="one"
                            :inactive-value="zero"></el-switch>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1664'/>：" v-if="formData.isOpen == 1">
                            <div class="delete_nav">
                                <div @click="handleButtonClick('wfName')" style="width:100% ;">
                                    <el-input readonly v-model="formData.wfName" placeholder="<spring:message code='y_0130'/>"
                                        style="width:98% ;"></el-input>
                                </div>
                                <span @click="clearSelect('wfName')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>
                        <el-form-item label="<spring:message code='4000_44'/>：">
                            <el-input type="textarea" v-model="formData.intruction" maxlength="50"
                                show-word-limit></el-input>
                        </el-form-item>
                        
                        <el-form-item label="<spring:message code='auto_2029'/>：">
                            <el-upload
                                class="competition-avatar-uploader"
                                action="dummy" 
                                accept="image/jpeg,image/png"
                                :show-file-list="false"
                                :before-upload="beforeAvatarUpload">
                                <img v-if="imgUrl" :src="imgUrl" class="avatar">
                                <i v-else class="el-icon-plus competition-avatar-uploader-icon"></i>
                            </el-upload>
                            <div class="el-upload__tip" slot="tip" style="margin-top: 0 !important;line-height: 1px;color: #D83C3C;">
                                只能上传jpg/png文件
                            </div>
                        </el-form-item>
                    </div>
                </el-col>
            </el-row>
            
        </el-form>
    </div>
</form>


<script type="text/javascript" language="javascript">


    var competitionInfoVue = false;
    var competitionId = GetRequest()["id"]

    $(function (params) {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        competitionInfoVue = new Vue({
            el: "#competitionInfoVueDom",
            data() {
                return {
                    one:1,
                    zero:0,
                    min: 1,
                    imgUrl:'',
                    formData: {
                        id:'',
                        startTime: '',
                        endTime: '',
                        fromFile: '',
                        isOpen : 0,
                        name: '',
                        intruction: '',
                        typeid: '',
                        type:'',
                        visible:0,
                        wfid:'',
                        wfName:'',
                        imgServerPath:'',
                    },
                    rules: {
                        name: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        type: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                    },
                    pickerOptions: {
                        disabledDate: (time) => {
                            return time.getTime() < new Date(this.formData.startTime).getTime();
                        }
                    }
                }
            },
            mounted(){
                this.getInfo()
            },
            methods: {
                getInfo(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/competition/basicInfo",function(data) {
                
                        if (data["result"] !== "Failed") {
                            _this.imgUrl = !IsNull(data.imgServerPath) ? window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+data.imgServerPath :''
                           _this.formData = {
                               ...data,
                               startTime: !IsNull(data.startTime) ? new Date(timeNumberToDate(data.startTime,true)) :'',
                               endTime: !IsNull(data.endTime) ? new Date(timeNumberToDate(data.endTime,true)) :'',
                               isOpen: data.isOpen==true ? 1 :0,
                               visible: data.visible==true ? 1 :0
                            }
                        }else if(data["result"] === "Failed" && data["param"]){
                            OpenMsgDlg(data["param"]);
                        }		
                    }, {id:competitionId})
            
                },
                onSave(type){
                    
                    let _this = this
                    if(sessionStorage.getItem('competitionPubState') == 1){
                        _this.$message.warning(''+getLanguage('auto_1728'))
                        return
                    }
                    const formData = new FormData();
                    formData.append("token", sGet('token'));

                    Object.keys(this.formData).forEach(key=>{
                        formData.append(key, _this.formData[key]);
                    })

                    PostRequestPlugin({
                        src: '/mainFrame/trainWeb/competition/addOrEditCompetition',
                        processData: false,
                        contentType: false,
                        needshowloading: true,
                        data: formData,
                        callback: function(data){
                            if(type !=='parent'){
                                if (data["result"] !== "Failed") {
                                    _this.$message.success(''+getLanguage('auto_1396'))
                                    _this.getInfo()
                                } else {
                                    OpenMsgDlg(data["param"]);
                                    return;
                                }
                            }else{
                                if(data["result"] == "Failed" && data["param"]){
                                    OpenMsgDlg(getLanguage('y_0205') +'：'+data["param"]);
                                }
                            }
                            														 
                        }
                    });
                },
                handleButtonClick(type) {
                    let _this = this
                    if(IsNull(type)){
                        window.top.OpenselectCommonTree(function (data) {
                            _this.formData.type = data.name
                            _this.formData.typeid = data.id
                            _this.$forceUpdate();

                        }, {
                            url: '/mainFrame/trainWeb/queryTypeTree',
                            rootid: 'competitionTree'
                        });
                    }else{
                        OpenselectWorkFlowDlg(function(res){
                            _this.formData.wfName = res.name+ " "+getLanguage("auto_1219")+":"+res.wfVersion
                            _this.formData.wfid = res.id
                            _this.$forceUpdate();
                        },{id:'ApplyAddCompetitionTable'});
                    }
                    

                },
                clearSelect(type) {
                    if(type){
                        this.formData.wfName = ''
                        this.formData.wfid = ''
                    }else{
                        this.formData.type = ''
                        this.formData.typeid = ''
                    }
                    this.$forceUpdate();
                },
                
                beforeAvatarUpload(file) {

                    console.log('beforeAvatarUpload',file);
                    this.formData.fromFile = file
                    const reader = new FileReader();
                    reader.onload = (event) => {
                        this.imgUrl = event.target.result;
                    };
                    reader.readAsDataURL(file);
                    this.$forceUpdate();

                    return false; // 阻止实际上传
                },
                
            }
        });

    })
    
</script>