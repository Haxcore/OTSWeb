<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<link rel="stylesheet" href="./index.css" type="text/css" />
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="talentBasicPage">
        <el-form ref="myForm" :model="form" :rules="formRules" label-width="120px" class="formarea">
            <el-row :gutter="20" style="width: 98%;">
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='y_0038' />" prop="name">
                            <el-input v-model="form.name"></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_starttime' />" >
                            <el-date-picker
                                v-model="form.startTime"
                                type="datetime"
                                value-format="yyyy-MM-dd HH:mm:ss"
                                placeholder="<spring:message code='0000_starttime' />"
                                style="width: 100% !important;"
                            ></el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_11' />" prop="certType">
                            <el-select style="width:100% !important;max-width: none !important;" 
                                v-model="form.certType"
                                placeholder="<spring:message code='auto_626' />" > 
                                <el-option label="<spring:message code='y_0035' />" :value="0"></el-option>
                                <el-option label="<spring:message code='y_0036' />" :value="1"></el-option>
                            </el-select>
                        </el-form-item>
                        <el-form-item label="<spring:message code='z_0808' />" >
                            <el-upload
                                class="avatar-uploader" 
                                action=""
                                :show-file-list="false"
                                :on-success="handleAvatarSuccess"
                                :before-upload="beforeAvatarUpload">
                                <img v-if="imageUrl" :src="imageUrl" class="avatar">
                                <i v-else class="el-icon-plus avatar-uploader-icon"></i>
                                <div class="el-upload__tip" slot="tip" style="margin-top: 0 !important;line-height: 1px;color: #D83C3C;"><spring:message code='z_0809' /></div>

                            </el-upload> 
                            
                        </el-form-item>
                       
                        
                    </div>
                </el-col>
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='auto_1667' />" prop="type">
                            <div class="delete_nav" >
                                <div @click="handleButtonClick('type')" style="width:100% ;">
                                    <el-input readonly v-model="form.type" placeholder="<spring:message code='y_0130' />" style="width:98% ;"></el-input>
                                    <el-input style="display: none;" v-model="form.typeid"></el-input>
                                </div>
                                <span @click="clearSelect('type','typeid')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>

                        <el-form-item label="<spring:message code='0000_endtime' />">
                            <el-date-picker
                                style="width: 100% !important;"
                                v-model="form.endTime"
                                type="datetime"
                                value-format="yyyy-MM-dd HH:mm:ss"
                                placeholder="<spring:message code='0000_endtime' />"
                            ></el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_5' />">
                            <el-input
                                type="textarea" 
                                v-model="form.intruction"
                                :maxlength="100"
                                :rows="3"
                                show-word-limit
                            ></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1663' />" prop="isOpen">
                            <el-switch 
                                v-model="form.isOpen"
                                :active-value="1"
                                :inactive-value="0"
                            ></el-switch>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1664' />" prop="wfName" v-if="form.isOpen ==1">
                            <div class="delete_nav" >
                                <div @click="handleButtonClick('wf')" style="width:100% ;">
                                    <el-input readonly v-model="form.wfName" placeholder="<spring:message code='y_0130' />" style="width:98% ;"></el-input>
                                    <el-input style="display: none;" v-model="form.wfid"></el-input>
                                </div>
                                <span @click="clearSelect('wfName','wfid')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>
                        
                        
                    </div>
                </el-col>
            </el-row>
        </el-form>
        <div style="margin-top: 40px;text-align: center;">
            <el-button size="small" type="primary" plain @click="getPublish"><spring:message code='auto_1217' /></el-button>
        </div>
    </div>

</form>


<script type="text/javascript">

    var basicVue = null
    var g_talentId = null 
    var langStr = getLangCode();
    if (langStr === "EN") {
        ELEMENT.locale(ELEMENT.lang.en);
    }
    $(function(params) {
        g_talentId = GetRequest()["id"]

        basicVue = new Vue({
			el: "#talentBasicPage",
			data() {
				return { 
                    imageUrl:'',
                    form: {
                        intruction:'',
                        wfName:'',
                        type:'',
                        isOpen:'',
                        imgServerPath:'',
                        name:'',
                        certType:'',
                        id:'',
                        endTime:'',
                        startTime:'',
                        wfid:'', 
                        pid:'',
                    },
                    formRules: {
                        name: [ { required: true, validator: this.validateText, trigger: 'blur' }],
                        isOpen: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        type: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        wfName: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        
                    }
                };
			},
            mounted() {
                this.getInfoDate()
            },
			methods: {
                validateText(rule, value, callback) {
                    if (value && value.length > 50) {
                        callback(new Error(getLanguage('z_0810')));
                    }else if(!value){
                        callback(new Error(''+getLanguage('auto_700')));
                    } else {
                        callback();
                    }
                },
            
                getInfoDate(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/cert/queryTalentTrainInfo", 
                        function(res) {
                            if(res) {
                                Object.keys(_this.form).forEach(key => {
                                    _this.form[key] = res[key]
                                    if(key == 'startTime' || key == 'endTime'){
                                        _this.form[key] = res[key] ? new Date(res[key]) :''
                                    }else if(key == 'isOpen'){
                                        _this.form[key] = res.isOpen ? 1 : 0 
                                    }else if(key == 'certType'){
                                        _this.form[key] = res.certType ? Number(res.certType) :''
                                    }else if(key =='imgServerPath'){
                                        _this.imageUrl = res.imgServerPath ? window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+res.imgServerPath :''
                                    }else if(key =='pid'){
                                        _this.form[key] = res.id
                                    }
                                });	
                                console.log('_this.form',_this.form);
                            }
                        },{id:g_talentId} 
                    );
            
                },
                handleButtonClick(target){
                    let _this = this
                    if(target === 'type'){
                        window.top.OpenselectCommonTree(function(data) {
                            _this.form.type = data.name
                            _this.form.typeid = data.id
                        }, {
                            url:'/mainFrame/trainWeb/queryTypeTree',
                            rootid:'TalentTreeRoot'
                        });
                    }else if(target === 'wf'){
                        OpenselectWorkFlowDlg(function(res){
                            _this.form.wfName = res.name+ " "+getLanguage("auto_1219")+":"+res.wfVersion
                            _this.form.wfid = res.id
                        },{id:'ApplyAddTalentTrainTable'});
                    }
                },
                getPublish(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/cert/queryTalentTrainInfo",function(res) {	
                        let publish = res.state == 'publish' ? true :false
                        if(publish){
                            _this.$message.error(''+getLanguage('auto_1807'))
                            return
                        }else{
                            _this.submitForm()
                        }
                    }, {"id": g_talentId  })
                },
                submitForm(type) {
                    let _this = this
                    this.$refs.myForm.validate((valid) => {
                        if (valid) {
                            let _p = {
                                ...this.form,
                                startTime:timeNumberToDate(this.form.startTime,true),
                                endTime:timeNumberToDate(this.form.endTime,true),
                                fromFile:this.form.imgServerPath
                            }
                            if(_p.startTime && _p.endTime && _p.startTime >_p.endTime){
                                this.$message.warning(''+getLanguage('auto_2032'))
                                return
                            }
                            let formData = new FormData()
                            formData.append("token", sGet("token"));
                            Object.keys(_p).forEach(key => {
                              
                                formData.append(key,_p[key]);
                                
                            });			        

                            var postParm={
                                src:"/mainFrame/trainWeb/cert/addOrEditTalentTrain",
                                data:formData,
                                processData: false,
                                contentType: false,
                                needshowloading: true,
                                callback: function(data) {
                                    if(type !=='parent'){
                                        if (data["result"] == "success") {
                                            _this.$message.success(''+getLanguage('auto_1761'))
                                            _this.getInfoDate()

                                        } else {
                                            OpenMsgDlg(data["param"]);
                                        }
                                    }else{
                                        if(data["result"] !== "success" && data["param"]){
                                            OpenMsgDlg(getLanguage('y_0205') +'：'+data["param"]);
                                        }
                                    }
                                    
                                },
                            };
                            PostRequestPlugin(postParm);
                        } 
                    });
                },
                clearSelect(key,keyid){
                    this.form[key] = ''
                    this.form[keyid] = ''
                },
                handleAvatarSuccess(){

                },
                beforeAvatarUpload(file){
                    const isJPG = file.type === 'image/jpeg'; 
                    const isPNG = file.type === 'image/png'; 
                    const isSVG = file.type === 'image/svg+xml'; 
                    
                    if (!isJPG && !isPNG && !isSVG) {
                        this.$message.error(getLanguage('z_0811'));
                        return 
                    }
                    this.form.imgServerPath = file
                    const reader = new FileReader();
                    reader.onload = (event) => {
                        this.imageUrl = event.target.result;
                    };
                    reader.readAsDataURL(file);

                    return false; // 阻止实际上传
                },
			}

		});
		
    })
</script>
</body>
</html>
