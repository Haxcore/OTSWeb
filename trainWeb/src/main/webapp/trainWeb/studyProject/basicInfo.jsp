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
    <style>
    .delete_nav{
        display: flex;
        align-items: center;
        width: 100%;
    }
    .el-date-editor .el-range__icon{
        padding-left: 10px;
    }
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="studyBasicPage">
        <el-form ref="myForm" :model="form" :rules="formRules" label-width="140px" class="formarea">
            <el-row :gutter="20">
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='auto_2414' />" prop="name">
                            <el-input v-model="form.name"></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0004' />" >
                            <div style="display: flex;align-items: center;justify-content: space-between;">
                                <el-date-picker
                                    style="width: 47%;"
                                    v-model="form.startTime"
                                    type="datetime"
                                    value-format="yyyy-MM-dd HH:mm:ss"
                                    placeholder="<spring:message code='0000_starttime'/>"
                                ></el-date-picker>
                                <div><spring:message code='auto_1800' /></div>
                                <el-date-picker
                                    style="width: 47%;"
                                    v-model="form.endTime"
                                    type="datetime"
                                    value-format="yyyy-MM-dd HH:mm:ss"
                                    placeholder="<spring:message code='0000_endtime'/>"
                                ></el-date-picker>
                            </div>
                        </el-form-item>
                        <el-form-item label="<spring:message code='z_0578' />" prop="type">
                            <div class="delete_nav" >
                                <div @click="handleButtonClick('type')" style="width:100% ;">
                                    <el-input readonly v-model="form.type" placeholder="<spring:message code='y_0130'/>" style="width:98% ;"></el-input>
                                    <el-input style="display: none;" v-model="form.typeid"></el-input>
                                </div>
                                <span @click="clearSelect('type','typeid')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                            
                        </el-form-item>
                        <el-form-item label="<spring:message code='z_0579' />">
                            <el-radio-group  v-model="form.visible">
                                <el-radio :label="false"><spring:message code="z_0580" /> </el-radio>
                                <el-radio :label="true"><spring:message code="z_0581" /> </el-radio>
                            </el-radio-group>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1663' />" prop="isOpen">
                            <el-switch 
                                v-model="form.isOpen"
                                :active-value="true"
                                :inactive-value="false"
                            ></el-switch>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1664' />" prop="wfName" v-if="form.isOpen ==1">
                            <div class="delete_nav" >
                                <div @click="handleButtonClick('wf')" style="width:100% ;">
                                    <el-input readonly v-model="form.wfName" placeholder="<spring:message code='y_0130'/>" style="width:98% ;"></el-input>
                                    <el-input style="display: none;" v-model="form.wfid"></el-input>
                                </div>
                                <span @click="clearSelect('wfName','wfid')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>
                        
                    </div>
                </el-col>
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='z_0582' />" >
                            <el-upload
                                class="avatar-uploader" 
                                action=""
                                :show-file-list="false"
                                :on-success="handleAvatarSuccess"
                                :before-upload="beforeAvatarUpload">
                                <img v-if="imageUrl" :src="imageUrl" class="avatar">
                                <i v-else class="el-icon-plus avatar-uploader-icon"></i>
                            </el-upload> 
                        </el-form-item>
                        <el-form-item label="<spring:message code='x_0623'/>" prop="isNeedCert">
                            <el-switch 
                                v-model="form.isNeedCert"
                                :active-value="1"
                                :inactive-value="0"
                            ></el-switch>
                        </el-form-item>
                        <el-form-item label="<spring:message code='x_0054' />" prop="certName" v-if="form.isNeedCert ==1">
                            <div class="delete_nav" >
                                <div @click="handleButtonClick('certName')" style="width:100% ;">
                                    <el-input readonly v-model="form.certName" placeholder="<spring:message code='y_0130'/>" style="width:98% ;"></el-input>
                                    <el-input style="display: none;" v-model="form.certId"></el-input>
                                </div>
                                <span @click="clearSelect('certName','certId')" style="margin-left: 5px;cursor: pointer;">
                                    <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                                </span>
                            </div>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0005' />">
                            <el-input
                                type="textarea" 
                                v-model="form.intruction"
                                :maxlength="200"
                                :rows="4"
                                show-word-limit
                            ></el-input>
                        </el-form-item>
                        
                    </div>
                </el-col>
            </el-row>
        </el-form>
        <div style="margin-top: 35px;display: flex;justify-content: center;">
            <el-button size="medium" type="primary" plain @click="submitForm" size="small"><spring:message code="auto_1217" />  </el-button>
        </div>
    </div>

</form>


<script type="text/javascript">
    var basicVue = null
    var g_trainClassId = null 
    let formPage = GetRequest()["from"]

    $(function(params) {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }
        g_trainClassId = GetRequest()["id"]

        basicVue = new Vue({
			el: "#studyBasicPage",
			data() {
				return { 
                    imageUrl:'',
                    form: {
                        intruction:'',
                        visible:'',
                        wfName:'',
                        type:'',
                        isOpen:'',
                        imgServerPath:'',
                        name:'',
                        id:'',
                        endTime:'',
                        startTime:'',
                        wfid:'',
                        isNeedCert:'',
                        certName:'',
                        certId :''
                    },
                    formRules: {
                        name: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        isOpen: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        type: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        wfName: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        isNeedCert: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        certName: [ { required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
                        
                    }
                };
			},
            mounted() {
                this.getInfoDate()
            },
			methods: {
                getInfoDate(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/studyGroup/basicInfo", 
                        function(res) {
                            if(res) {
                                _this.form = {...res}
                                _this.form.startTime = timeNumberToDate(res.startTime,true)
                                _this.form.endTime = timeNumberToDate(res.endTime,true)
                                _this.form.isNeedCert = Number(_this.form.isNeedCert)
                                _this.imageUrl = IsNull(res.imgServerPath) ? null :window.location.origin+'/mainFrame/CommonResource/downTrainHeadFile?imgUrl='+res.imgServerPath
                                
                            }
                        },{id:g_trainClassId} 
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
                            rootid:'sgCommonTree'
                        });
                    }else if(target === 'wf'){
                        OpenselectWorkFlowDlg(function(res){
                            _this.form.wfName = res.name+ " "+getLanguage("auto_1219")+":"+res.wfVersion
                            _this.form.wfid = res.id
                        },{id:'ApplyAddSGroupTable'});
                    }else if(target =='certName'){
                        let url='/mainFrame/Organize/cert/queryTrainingCert'
                        let postData={
                            "querycolumn" : JSON.stringify(['id', 'name', 'type', 'certOrg',  'effectType', 'effectEndTime',  'profile','typeid',]),
                            "idcolumn" : "id",
                            "sidx": "createtime",
                            "sord": "desc",
                            "selectType":'forStudyGroup'
                        }
                        let type='StudyProjectMgr'
                        let labelList=[
                            {label:getLanguage('x_0054'),width:150},
                            {label:getLanguage('z_0802'),width:150},
                            {label:getLanguage('z_0806'),width:150},
                            {label:getLanguage('z_0807')},
                            {label:getLanguage('z_0804')},
                        ]
                        let filterLbale =[{label:getLanguage('x_0054'),key:'name'}]
                        InitselectTableControl(function (res) {
                            _this.form.certName = res[0]?.cell[1]
                            _this.form.certId  =  res[0]?.id
                            _this.$forceUpdate();
                        },url, type , postData, labelList,filterLbale,'<spring:message code="auto_626" />','single',{})
                    }
                },
                submitForm(type) {
                    let _this = this
                    if(formPage !=='srudyProjectTemp' && sessionStorage.getItem("studyProjectPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    this.$refs.myForm.validate((valid) => {
                        if (valid) {
                            let _p = {
                                ...this.form,
                                isOpen :this.form.isOpen == true,
                                visible :this.form.visible== true,
                                fromFile:this.form.imgServerPath,
                                startTime:this.form.startTime || '',
                                endTime:this.form.endTime || '',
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
                                src:"/mainFrame/trainWeb/studyGroup/addOrEditStudyGroup",
                                data:formData,
                                processData: false,
                                contentType: false,
                                needshowloading: true,
                                callback: function(data) {
                                    if(type !== 'parent'){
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
                        this.$message.error(getLanguage('z_0712'));
                        return 
                    }

                    console.log('beforeAvatarUpload',file);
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
