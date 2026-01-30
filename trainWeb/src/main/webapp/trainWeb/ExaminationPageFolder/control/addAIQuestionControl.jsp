<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <style>
    #AIQuestionTemplate{
        padding: 10px 10px 10px 0;
    }
    .ai_header{
        background: #dddddd;
        color: #1b1b1b;
    }
    .ai_row{
        display: flex;
        align-items: center;
        border-bottom: 1px solid #dddddd;
    }
    .ai_row_column{
        width: 33%;
        text-align: center;
    }
    .ai_upload .el-upload{
        width: 100%;
    } 
    .ai_upload .el-upload-dragger{
        width: 98%;
        height: 120px;
    }
    .ai_upload .el-icon-upload {
        margin: 10px 0 0px !important;
    }
    .el-upload-dragger .el-icon-upload{
        font-size: 60px;
    }
    </style>
</head>
<body>
<form >

    <div id="AIQuestionDlg" style="display: none;">
        <div id="AIQuestionTemplate">    
            <el-form ref="myForm" :model="AIForm" label-width="120px" :rules="rules" >

                <el-form-item label="<spring:message code='auto_1845'/>" prop="questionTypes">
                   
                    <div class="ai_row ai_header">
                        <div class="ai_row_column"><spring:message code="auto_1845"/></div>
                        <div class="ai_row_column"><spring:message code="y_0251"/></div>
                        <div class="ai_row_column"><spring:message code="auto_992"/></div>
                    </div>
                    <div class="ai_row" v-for="(item,index) in AIForm.questionTypes" :key="index">
                        <div class="ai_row_column">{{item.title}}</div>
                        <div class="ai_row_column">
                            <el-input v-model="item.num" style="width: 96%;" @keydown.native="checkIntegerInput($event)"/>
                        </div>
                        <div class="ai_row_column">
                            <el-input v-model="item.score" style="width: 96%;" @keydown.native="checkIntegerInput($event)"/>
                        </div>
                    </div>
                  
                </el-form-item>
                <el-form-item label="<spring:message code='y_0252'/>" prop="fileList">
                    <el-upload
                        class="ai_upload"
                        drag
                        action="dummy"
                        multiple
                        :limit="limit"
                        class="AI_Upload"
                        :file-list="AIForm.fileList"
                        accept=".docx,.txt,.pdf"
                        :on-remove="handleRemove"
                        :before-upload="beforeUpload"
                    >
                        <i class="el-icon-upload"></i>
                        <div class="el-upload__text" style="margin-top: -22px;">
                            <spring:message code="y_0164"/>
                        </div>
                        <div class="el-upload__tip" style="margin-top: -10px;">
                            <spring:message code="y_0253"/>
                        </div>
                        <template #tip>
                            <el-button type="danger" size="mini" style="display: block;" @click="onClearFile"><spring:message code="y_0260"/></el-button>
                        </template>
                  </el-upload>
                </el-form-item>
            </el-form>
        </template>
    </div>
    
</form>


<script type="text/javascript">

    var AIQuestion_CallBack = null;
    var AIQuestion_Param = null;
    var AIQuestion_Inner = false;
	var g_AIQuestionDlg = null;
    var AIQuestionVue = null

    function openAIQuestionInner(callBack, param) {
		 
        AIQuestion_CallBack = callBack;
        AIQuestion_Param = param
		
        if (!AIQuestion_Inner) {

            AIQuestion_Inner = true;
            AIQuestionVue = new Vue({
                el: "#AIQuestionTemplate",
                data() {
                    return {
                        limit:5,
                        AIForm:{
                            questionTypes:[
                                {num:'',score:'',title:getLanguage('selectquestionexam')},
                                {num:'',score:'',title:getLanguage('judgequestionexam')},
                                {num:'',score:'',title:getLanguage('fillquestionexam')},
                                {num:'',score:'',title:getLanguage('essayquestionexam')}
                            ],
                            fileList:[],
                        },
                        rules: {
                            fileList: [{ required: true,validator: (rule, value, callback)=>this.validFile(rule, value, callback),trigger: 'change'}],
                            questionTypes: [{ required: true,validator: (rule, value, callback)=>this.validQuestion(rule, value, callback), trigger: 'change' }]
                        },
                    }
                },
                methods: {
                    checkIntegerInput(e){
                        const value = e.target.value

                        const regex = /^[0-9]*\$/;
                        if (!regex.test(value)) {
                            e.preventDefault(); 
                        }
                        let a = e.key.replace(/[^0-9]/g, '')
                        if ((!a || e.shiftKey) && e.key !== 'Backspace' ) {
                            e.preventDefault(); 
                        }
                       
                    },
                    validFile(rule, value, callback){

                        if(this.AIForm.fileList.length <= 0 ){
                            callback(new Error(''+getLanguage('auto_2069')));
                        }else{
                            callback();
                        }
                    },
                    validQuestion(rule, value, callback){
                        const { questionTypes }  = this.AIForm
                        let num = 0
                        questionTypes.map(el=>{
                            if(el.num && !el.score){
                                callback(new Error(''+getLanguage('y_0255')));
                            }
                            if(el.score && !el.num){
                                callback(new Error(''+getLanguage('y_0256')));
                            }
                            num += Number(el.num)
                        })
                        if( num>100 || num <= 0 ){
                            callback(new Error(''+getLanguage('y_0257')));
                        }else{
                            callback()
                        }
                    },
                    onClearForm(){
                        this.AIForm = {
                            name:'',
                            profile:'',
                            questionTypes:[
                                {num:'',score:'',title:getLanguage('selectquestionexam')},
                                {num:'',score:'',title:getLanguage('judgequestionexam')},
                                {num:'',score:'',title:getLanguage('fillquestionexam')},
                                {num:'',score:'',title:getLanguage('essayquestionexam')}
                            ],
                            fileList:[],
                        }
                    },
                    onSubmit(){
                        console.log('提交',this.AIForm,AIQuestion_Param);
                        ShowLoading()
                        let _this = this
                        let formData = new FormData();
                         
						formData.append("parentId",AIQuestion_Param?.parentId || '');
						formData.append("parentType",AIQuestion_Param.parentType);
						formData.append("typeId",AIQuestion_Param?.typeId || '');
						formData.append("selectQuestionScore",this.AIForm.questionTypes[0].score);
						formData.append("selectQuestionNum",this.AIForm.questionTypes[0].num);
						formData.append("judgeQuestionScore",this.AIForm.questionTypes[1].score);
						formData.append("judgeQuestionNum",this.AIForm.questionTypes[1].num);
						formData.append("fillQuestionScore",this.AIForm.questionTypes[2].score);
						formData.append("fillQuestionNum",this.AIForm.questionTypes[2].num);
						formData.append("essayQuestionScore",this.AIForm.questionTypes[3].score);
                        formData.append("essayQuestionNum",this.AIForm.questionTypes[3].num);
                        formData.append("token", sGet("token"));
                        _this.AIForm.fileList.map(el=>{
                            formData.append("fromFile",el);
                        })

                        _this.$refs.myForm.validate(valid => {
                            if (valid) {
                                PostRequestPlugin({
                                    src: '/mainFrame/trainWeb/createAIQuestion',
                                    processData: false,
                                    contentType: false,
                                    needshowloading: false,
                                    data: formData,
                                    callback: function(data){

                                        if (data["result"] == "success") {
                                            _this.$message.success(''+getLanguage('x_0435'))
                                            g_AIQuestionDlg.dialog("close");
                                            _this.onClearForm()
                                        } else {
                                            OpenMsgDlg(data["param"]);
                                        }	
                                        AIQuestion_CallBack('txt')
                                        HidenLoading();		
                                        return											 
                                    }
                                });
                            }else{
                                HidenLoading();
                                console.error('验证不通过');
                            }
                        })
                    },
                    handleRemove(file, fileList) {
                        const index = this.AIForm.fileList.indexOf(file);
                        if (index > -1) {
                            this.AIForm.fileList.splice(index, 1);
                        }
                    },
                    beforeUpload(file){
                        console.log('beforeUpload',file);
                        const isLt100M = file.size / 1024 / 1024 < 100;
                        if (!isLt100M) {
                            this.$message.error(''+getLanguage('y_0258'));
                            return false
                        }
                        this.AIForm.fileList.push(file)
                        return false; // 阻止自动上传
                    },
                    onClearFile(){
                        this.AIForm.fileList = []
                    }

                }

            });			
			g_AIQuestionDlg = $("#AIQuestionDlg").dialog({
                autoOpen: false,
            	width:"650px",
                title: ''+getLanguage('y_0259'),
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:[{
                    text:"<spring:message code='0000_ok'/>",
                    "class": "btn btn-primary btn-minier",
                    click: function () {
                        AIQuestionVue.onSubmit()
                    }
                },{
                    text:"<spring:message code='0000_cancle'/>",
                    "class": "btn btn-minier",
                    click: function () {
                        g_AIQuestionDlg.dialog("close");
                        AIQuestionVue.onClearForm()
                        AIQuestionVue.$refs.myForm.clearValidate();
                    }
                }],
                close: function () {
                    g_AIQuestionDlg.dialog("close");
                    AIQuestionVue.onClearForm()
                    AIQuestionVue.$refs.myForm.clearValidate();
                }
			});
        }
        
        AIQuestionVue.$refs.myForm.clearValidate();
        g_AIQuestionDlg.dialog("open");
        return false;
    }
</script>
</body>
</html>
