<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .el-input__icon{
        line-height: 31px !important;
    }
    .el-select{
        max-width: none !important;
    }
    .delete_nav {
        display: flex;
        align-items: center;
        width: 100%;
    }
    #goodsInfoVueDom .el-form-item{
        margin-bottom: 32px !important;
    }
    #goodsInfoVueDom .el-form-item__label{
        line-height: 22px !important;
    }
    .upload-demo {
        display: inline-block;
        margin-right: 15px;
    }

    .el-input-number {
        line-height: 26px !important;
    }
    .goodsInfoPage input[type="file"] {
        display: none !important;
    }
    .goodsInfoPage [class^=el-icon-plus]{
        line-height: 5 !important;
    }
    .goodsInputNumber [class^=el-icon-minus]{
        line-height: 2 !important;
    }
    .goodsInputNumber [class^=el-icon-plus]{
        line-height: 2 !important;
    }
    .el-upload__tip {
        color: red !important;
        margin-top: -5px !important;
    }

    .el-upload-list__item {
        margin-top: 0 !important;
    }
</style>
<form>
    <%@ include file="../../../commonResource/jsp/head.jsp"%>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="goodsInfoVueDom" style="padding: 20px;">
        <el-form :model="formData" label-width="150px" :rules="rules" ref="myForm">
            <el-row :gutter="20">
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='y_0118'/>：" prop="name">
                            <el-input v-model="formData.name"></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='4000_02'/>：" prop="type">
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
                        <el-form-item label="<spring:message code='y_0119'/>：" prop="creditPointNum">
                            <el-input-number class="goodsInputNumber" @keydown.native="checkIntegerInput($event)" v-model="formData.creditPointNum" :min="min" style="width: 100%;"></el-input-number>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0120'/>：" prop="stock">
                            <el-input-number class="goodsInputNumber" @keydown.native="checkIntegerInput($event)" v-model="formData.stock" :min="min" style="width: 100%;"> </el-input-number>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0131'/>：">
                            <el-input v-model="formData.style" placeholder="<spring:message code='y_0132'/>">
                            </el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0133'/>：">
                            <el-input v-model="formData.specification"
                                placeholder="<spring:message code='y_0134'/>"></el-input>
                        </el-form-item>
                        <el-form-item label="<spring:message code='0000_5'/>：">
                            <el-input type="textarea" v-model="formData.remark" maxlength="50"
                                show-word-limit></el-input>
                        </el-form-item>
                        <el-form-item >
                            <el-button type="primary" size="small" @click="onSave"><spring:message code='auto_1217'/></el-button>
                        </el-form-item>
                    </div>
                </el-col>
                <el-col :span="12">
                    <div>
                        <el-form-item label="<spring:message code='y_0121'/>：">
                            <el-switch v-model="formData.isPublic" ></el-switch>
                        </el-form-item>
                        <el-form-item label="<spring:message code='y_0136'/>：">
                            <el-date-picker style="width: 100%;" v-model="formData.startTime"
                                placeholder="<spring:message code='y_0135'/>" 
                                :picker-options="startPickerOptions" value-format="yyyy-MM-dd" type="date">
                            </el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_1989'/>：">
                            <el-date-picker style="width: 100%;" value-format="yyyy-MM-dd"
                                v-model="formData.endTime" placeholder="<spring:message code='y_0137'/>"
                                :picker-options="endPickerOptions" type="date"></el-date-picker>
                        </el-form-item>
                        <el-form-item label="<spring:message code='auto_830'/>：">
                            <el-upload
                                class="goodsInfoPage"
                                action="dummy"
                                accept="image/jpeg,image/png"
                                list-type="picture-card"
                                :before-upload="beforeUpload" 
                                :limit="5"
                                :file-list="fileList" 
                                >
                                <i slot="default" class="el-icon-plus"></i>
                                <div slot="tip" class="el-upload__tip"><spring:message code='y_0138'/></div>
                                <div slot="file" slot-scope="{file}">
                                    <img
                                        class="el-upload-list__item-thumbnail"
                                        :src="file.url" alt=""
                                    >
                                    <span class="el-upload-list__item-actions">
                                        <span
                                        v-if="!disabled"
                                        class="el-upload-list__item-delete"
                                            @click="handleRemove(file)"
                                        >
                                        <i class="el-icon-delete"></i>
                                        </span>
                                    </span>
                                </div>
                            </el-upload>
                        </el-form-item>
                    </div>
                </el-col>
            </el-row>

        </el-form>
    </div>
</form>


<script type="text/javascript" language="javascript">


    var goodsInfoVue = false;
    var parentId = GetRequest()["id"]

    $(function (params) {
        var langStr = getLangCode();
        if (langStr === "EN") {
            ELEMENT.locale(ELEMENT.lang.en);
        }

        goodsInfoVue = new Vue({
            el: "#goodsInfoVueDom",
            data() {
                return {
                    disabled: false,
                    min: 1,
                    fileList:[],
                    formData: {
                        startTime: '',
                        endTime: '',
                        fromFile: [],
                        creditPointNum: 1,
                        name: '',
                        remark: '',
                        specification: '',
                        stock: 0,
                        style: '',
                        type: '',
                        typeid: '',
                        isPublic:false
                    },
                    rules: {
                        name: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        creditPointNum: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        stock: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'blur' }],
                        type: [{ required: true, message: ''+getLanguage('auto_700'), trigger: 'change' }],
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
            mounted(){
                this.getInfo()
            },
            methods: {
                getInfo(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/creditMall/queryCreditGoodsBasicInfo",function(data) {
                
                        if (data["result"] !== "Failed") {
                            _this.convertForm(data)
                            if(data.isPublic){
                                parent.$("#page3").hide();
                                parent.$("#page3Tab").hide();
                                
                            }else{
                                parent.$("#page3Tab").show();
                                parent.$("#page3").show();
                            }
                        } else {
                            OpenMsgDlg(data["param"]);
                        }		
                    }, {id:parentId})
            
                },
                onSave(){
                    
                    let _this = this
                    if(sessionStorage.getItem('pointStorePubState') == 1){
                        _this.$message.warning(''+getLanguage('auto_1728'))
                        return
                    }
                    const formData = new FormData();
                    formData.append("token", sGet('token'));

                    Object.keys(this.formData).forEach(key=>{
                        if(key === 'fromFile' && _this.formData.fromFile.length>0){
                            _this.formData.fromFile.map(el=>{
                                formData.append('fromFile', el);
                            })

                        }else if(key == 'startTime' || key == 'endTime'){
                            formData.append(key, timeNumberToDate(_this.formData[key]));
                        }else{
                            formData.append(key, _this.formData[key]);
                        }
                    })

                    PostRequestPlugin({
                        src: '/mainFrame/trainWeb/creditMall/addOrEditCreditGoods',
                        processData: false,
                        contentType: false,
                        needshowloading: true,
                        data: formData,
                        callback: function(data){

                            if (data["result"] !== "Failed") {
                                _this.$message.success(''+getLanguage('auto_1396'))
                                _this.getInfo()
                            } else {
                                OpenMsgDlg(data["param"]);
                                return;
                            }														 
                        }
                    });
                },
                convertForm(form) {
                    let _this = this
                    let list = []
                    let temp = []
                    let blobList = []

                    if (form.img) {
                        temp = JSON.parse(form.img)
                        _this.formData.fromFile = []
                        temp.map(el => {
                            let url = window.location.origin + '/mainFrame/CommonResource/downTrainHeadFile?imgUrl=' + el
                            list.push({
                                url,
                                name:el
                            })

                            fetch(url)
                            .then(response => response.blob())
                            .then(blob => {
                                const newfile = new File([blob], el, { type: 'image/jpeg' });
                                _this.formData.fromFile.push(newfile)
                            })
                            .catch(error => {
                                console.error('Error fetching image:', error);
                            });
                        })
                    }
                    this.fileList = form.img ? list : []
                    this.formData = {
                        ...form,
                        fromFile: blobList ? blobList : [],
                        startTime: form.startTime ? new Date(form.startTime) : '',
                        endTime: form.endTime ? new Date(form.endTime) : '',
                    }
                },
                handleButtonClick() {
                    let _this = this
                    window.top.OpenselectCommonTree(function (data) {
                        _this.formData.type = data.name
                        _this.formData.typeid = data.id
                        _this.$forceUpdate();

                    }, {
                        url: '/mainFrame/trainWeb/queryTypeTree',
                        rootid: 'creditGoodsTree'
                    });

                },
                clearSelect() {
                    this.formData.type = ''
                    this.formData.typeid = ''
                    this.$forceUpdate();
                },
                checkIntegerInput(e){
                    let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
                    if (!a || e.shiftKey ) { e.preventDefault(); }
                },
                beforeUpload(file) {

                    this.formData.fromFile.push(file);

                    const reader = new FileReader();
                    reader.onload = (event) => {
                        this.fileList.push({
                            name: file.name,
                            url: event.target.result,
                            uid: file.uid,
                            lastModified:file.lastModified,
                        });
                    };
                    reader.readAsDataURL(file);
                    this.$forceUpdate(); 
                    return false; // 阻止实际上传
                },
                handleRemove(file) {

                    let index = 0
                    if(file.name.indexOf('creditGoodsFilePath') > -1){
                        index = this.formData.fromFile.findIndex(el => el.name == file.name);
                    }else{
                        index = this.formData.fromFile.findIndex(el => el.uid == file.uid);
                    }
                     
                    const indey = this.fileList.indexOf(file);
                   
                    if (indey > -1) {
                        this.fileList.splice(indey, 1);
                    }
                    if (index > -1) {
                        this.formData.fromFile.splice(index, 1);
                    }
                },
            }
        });

    })
    
</script>