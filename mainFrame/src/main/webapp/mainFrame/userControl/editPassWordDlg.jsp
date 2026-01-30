<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Insert title here</title>
</head>
<style>
.el-input__inner{
    height: 34px !important;
    line-height: 34px !important;
}
.el-form-item{
    margin-bottom: 14px !important;
}
.tipword{
    padding-left:130px ;
    font-size: 12px;
    line-height: 22px;
    color: red;
    font-weight: 600;
}
</style>
<body>

<form>
	<script type="text/javascript" src="/mainFrame/commonResource/js/crypto-js.min.js" ></script>

    <div id="editPassWordDlg" style="display: none;">
        <div  id="editPassWordDom" style="padding: 0 70px 0 50px;">
            <el-form ref="myForm" :model="formData" :rules="formRules" label-width="130px" style="margin-bottom: 30px;">
               
                <el-form-item label="<spring:message code='2001_16' />" >
                    {{formData.forgotName}}
                </el-form-item>
                <el-form-item label="<spring:message code='auto_1574' />" >
                    {{formData.accountName}}
                </el-form-item>
                
                <el-form-item label="<spring:message code='y_0058' />" prop="oPass">
                    <el-input type="password" show-password v-model="formData.oPass"></el-input>
                </el-form-item>
                <el-form-item label="<spring:message code='y_0059' />" prop="nPass">
                    <el-input type="password" show-password v-model="formData.nPass" ></el-input>
                </el-form-item>
                <el-form-item label="<spring:message code='y_0060' />" prop="dPass">
                    <el-input type="password" show-password v-model="formData.dPass"></el-input>
                </el-form-item>
            </el-form>
            <div v-if="ifneedCheckPWD" class="tipword">{{attention}}</div>
            <div v-if="ifneedCheckPWD" class="tipword">{{attention2}}</div>
        </div>
        
    </div>
</form>
    

<script type="text/javascript">

var editPswVue = null
var editPswDlg = null
var editPswCallBack = null
var editPswParam = null
var editPswInner = false


function openEditPswDlgInner (callBack,param) {
        
    editPswCallBack = callBack;
    editPswParam=param;

    if(!editPswInner){

        editPswInner =true
        
        editPswVue = new Vue({
            el : '#editPassWordDom',
            data(){
                return{
                    formData:{
                        forgotName:'',
                        accountName:'',
                        oPass:'',
                        nPass:'',
                        dPass:'',
                    },
                    tip:'',
                    attention: getLanguage("y_0228")+getLanguage('loginRegstrMinLength')+getLanguage("y_0229")+getLanguage("loginRegstrMaxLength")+getLanguage("y_0230"),
                    attention2: getLanguage("y_0231"),
                    ifneedCheckPWD:sGet('needCheckPWD'),
                    formRules: {
                        oPass: [
                            { required: true, message: ''+getLanguage('y_0061'), trigger: 'blur' }
                        ],
                        nPass: [
                            { required: true, validator: this.validatePsw, trigger: 'blur' },
                        ],
                        dPass: [
                            { required: true, validator: this.validatePsw, trigger: 'blur' },
                        ]
                    }
                }
            },
            methods: {
                validatePsw(rule, value, callback){
                    // 密码长度不低于6位，并且包含数字、字母大小写
                    // const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;

                    // !内蒙现场要求
                    // 1.长度至少8位，至多20位
                    // 2.大写字母、小写字母、数字、其他字符(不含 ?!*~'&)四选三组合
                    const minLength = sGet('loginRegstrMinLength'); // 自定义的最小长度
                    const maxLength = sGet('loginRegstrMaxLength'); // 自定义的最大长度
                    const regex1 = /[!?*~'&]/ //是否含有不被允许的特殊字符
                    const result1 = !regex1.test(value)

                    const regex = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)|(?=.*[A-Z])(?=.*[a-z])(?=.*[^\\w\\s])|(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s])|(?=.*[a-z])(?=.*\\d)(?=.*[^\\w\\s]))[A-Za-z\\d\\W]{" + minLength + "," + maxLength + "}$";
                    const regex2 = new RegExp(regex);
                    const result2 = regex2.test(value)
                    const result = result1 && result2
                    if(!result && sGet('needCheckPWD') === 'true'){
                        callback(new Error(''+getLanguage('z_0725')));
                    }else if(IsNull(value)){
                        callback(new Error(''+getLanguage('y_0062')));
                    }else{
                        callback();
                    }
                },
                submitForm(){
                    this.$refs.myForm.validate((valid) => {
                        if (valid) {
                            const {forgotName,accountName,oPass,nPass,dPass} = this.formData

                            if (nPass !== dPass) {
                                this.$message.warning(getLanguage("auto_1395"))
                                return;
                            };

                            let _this = this
                            $.ajax({
                                url: "/mainFrame/checkNameExist",
                                type: "post",
                                data: {
                                    forgotName:encrypt(accountName),
                                    oPass:encrypt(oPass),
                                    nPass:encrypt(nPass),
                                    dPass:encrypt(dPass),
                                    
                                },
                                dataType: "json", //无返回类型则不使用dataType
                                
                                success: function (data) {
                                    if (data["result"] == "true") {
                                        
                                        //修改成功后返回登录界面
                                        _this.$message.success(getLanguage("auto_1396"))
                                        _this.formData={}
                                        editPswDlg.dialog("close");

                                    }else if (data["result"] == "false") {
                                        if (!IsNull(data["msg"])) {
                                            _this.$message.error(''+data["msg"]+'')
                                        }
                                        else {
                                            _this.$message.error(getLanguage("auto_1397"))
                                        }
                                    } else if (data["error"] == "false") {
                                        _this.$message.error(getLanguage("auto_1398"))
                                    }
                                },
                                cache: false,
                                async: false,
                                error: function (err) {
                                    console.log(err);
                                    
                                }
                            });
                        } else {
                            // 在验证失败时执行的逻辑，如显示错误信息
                            console.log('表单验证失败');
                        }
                    });
                },
            },
        })

        editPswDlg = $("#editPassWordDlg").dialog({
            autoOpen : false,
            width : '40vw',
            height:getClientHeight()*0.56,
            title : ""+getLanguage("auto_1379")+"", 
            modal : true,
            appendTo : "form",
            draggable : true,
            resizeable : false,
            buttons : [{
                    text : "<spring:message code='0000_ok'/>",
                    "class" : "btn btn-primary btn-minier",
                    click : function() {
                        editPswVue.submitForm()
                    }
                },
                {
                    text : "<spring:message code='0000_cancle'/>",
                    "class" : "btn btn-default btn-minier",
                    click : function() {
                        editPswDlg.dialog("close");
                    }
                }
            ],
            close : function() {
                editPswDlg.dialog("close");
            },
        });
        
    }
    
    editPswVue.formData.forgotName=sGet('UserName')
    editPswVue.formData.accountName=sGet('accountName')
    editPswVue.ifneedCheckPWD = sGet('needCheckPWD')== 'true'
    editPswDlg.dialog("open");

	return false;
}

</script>
</body>
</html>
