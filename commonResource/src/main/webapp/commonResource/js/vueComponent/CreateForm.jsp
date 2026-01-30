<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Create Table Form</title>


<style>
.delete_nav{
    display: flex;
    align-items: center;
    width: 100%;
}
.el-form-item{
    margin-bottom: 19px !important;
}
.avatar-uploader .el-upload {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
  }
  .avatar-uploader .el-upload:hover {
    border-color: #409EFF;
  }
  .avatar-uploader-icon {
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
  .el-icon-plus:before{
    position: absolute;
    top: 44%;
    left: 44%;
  }
  .colItems{
    display: inline-block;
    vertical-align: top;
    user-select: none;
  }
  .el-input-number{
      line-height: 28px !important;
      width: 100% !important;
  }
  .el-input-number .el-icon-plus:before {
        top: 33% !important;
    }

</style>
</head>
<body>

<form id="commonCreateFormPage">
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <template id="createFormtemplete">
       
        <el-form ref="form" :model="form"  :rules="rules" :label-width="labelWidth">
            <el-row :gutter="20" >
                <el-col class="colItems" :span="rowspan" v-for="(item,index) in formdata" :key="index">
                    
                    <el-form-item :label="item.label" :prop="item.required ? item.key :''" v-if="!item.hidden">
                        <el-input v-if="item.type === 'text'"
                            v-model.trim="form[item.key]"
                            :readonly="item?.readonly"
                            :placeholder="item?.placeholder"
                            @input="handleKeyDown($event,item.key)"
                            ></el-input>

                        <el-input v-if="item.type === 'password'" v-model="form[item.key]" type="password" :show-password="true"></el-input>
                        <el-switch v-if="item.type === 'switch'" 
                            v-model="form[item.key]"
                            :active-value="item?.on"
                            :inactive-value="item?.off"
                            @change="changeSwtich($event,item.key)"
                        ></el-switch>

                        <el-input-number 
                            v-if="item.type === 'number'"
                            v-model="form[item.key]"
                            :min="item.min"
                            :max="item.max"
                            :step="item.step"
                            @keydown.native="checkIntegerInput($event)"
                            ></el-input-number>
                        <el-select style="width:100% !important;max-width: none !important;"
                            v-if="item.type === 'select'" 
                            v-model="form[item.key]"
                            :placeholder='auto_626' @change="selectChange"> 
                            <el-option 
                                v-for="option in item.list" 
                                :key="option.value" 
                                :label="option.label" 
                                :value="option.value"
                            ></el-option>
                        </el-select>
                        <div class="delete_nav" v-if="item.type === 'openselect'" >
                            <div @click="handleButtonClick(item)" style="width:100% ;">
                                <el-input readonly v-model="form[item.key]" :placeholder="y_0130"  style="width:98% ;"></el-input>
                            </div>
                            <span @click="clearSelect(item)" style="margin-left: 5px;cursor: pointer;">
                                <img src="/mainFrame/trainWeb/img/course_delete.png" alt="">
                            </span>
                        </div>
                        
                        <el-radio-group 
                            v-if="item.type === 'radio'"
                            v-model="form[item.key]">
                            <el-radio v-for="(_r,_ry) in item.list" :key="_ry"
                                :label="_r.value">{{_r.label}}</el-radio>
                        </el-radio-group>
                        <el-checkbox-group 
                            v-if="item.type === 'checkbox'"
                            v-model="checkbox">
                            <el-checkbox v-for="(c,_cy) in item.list" :key="_cy" 
                                :label="c.value">{{ c.label }}</el-checkbox>
                        </el-checkbox-group>
                        <el-input
                            type="textarea"
                            v-if="item.type === 'textarea'" 
                            v-model="form[item.key]"
                            :maxlength="item?.maxlength"
                            :show-word-limit="item?.maxlength ? true :false"
                        ></el-input>
                        <el-date-picker
                            v-if="item.type === 'datetime'" 
                            v-model="form[item.key]"
                            type="datetime"
                            style="width: 100%;"
                            :placeholder='auto_626'
                        ></el-date-picker>
                        <el-date-picker
                            v-if="item.type === 'date'" 
                            v-model="form[item.key]"
                            type="date"
                            style="width: 100%;"
                            :placeholder='auto_626'
                        ></el-date-picker>
                        <el-upload
                            style="height: 75px;"
                            ref="upload"
                            v-if="item.type === 'upload'" 
                            :action=item.url
                            :on-success="handleSuccess"
                            :on-error="handleError"
                            :on-remove="handleRemove"
                            :limit="1"
                            :name="item.paramName"
                            :file-list="fileList"
                            :before-upload="beforeUpload"
                            :data="item.uploadData"
                            
                        >
                            <el-button type="primary" size="mini">{{auto_1531}}</el-button>
                        </el-upload>
                        <div v-if="item.type === 'uploadPicture'">
                            <el-upload
                                class="avatar-uploader"
                                action="dummy" 
                                :show-file-list="false"
                                :before-upload="beforeAvatarUpload">
                                <img v-if="imgUrl" :src="imgUrl" class="avatar">
                                <i v-else class="el-icon-plus avatar-uploader-icon"></i>
                            </el-upload>
                            <div class="el-upload__tip" slot="tip" style="margin-top: 0 !important;line-height: 1px;color: #D83C3C;">{{z_0707}}</div>
                        </div>
                        <div v-if="item.tip" style="font-size: 12px;line-height: 1;">{{item.tip}}</div>

                    </el-form-item>

                </el-col>
            </el-row>
            
            <el-form-item style="display:flex;justify-content: center;margin-top: 30px;">
                <div >
                    <el-button type="primary" @click="submitForm" size="medium">{{submit}}</el-button>
                    <el-button @click="handleCancle" size="medium">{{cancel}}</el-button>
                </div>
            </el-form-item>
            
        </el-form>   
        
    </template>


    <div id="createForm_dialog" >
        <div id="createForm_main">
            <create-form ></create-form>
        </div>
        
    </div>
</form>

<script type="text/javascript">
	

var dialogDom=null;
var dialogVue=null;

function openCreateFormInner(params,callBack) {

    console.log('打开对话框',params);
    renderTemplate(params,callBack)

    var langStr = getLangCode();
    if (langStr === "EN") {
        ELEMENT.locale(ELEMENT.lang.en);
    }

    dialogVue = new Vue({
        el: "#createForm_main",
        data() {
            return {
                
            }
        },

    });	
    dialogDom = $("#createForm_dialog").dialog({
        autoOpen: false,
        title: getLanguage("z_0708"),
        modal: true,
        appendTo: "form",
        resizeable: true,
        draggable: true,
        close: function () {
            dialogDom.dialog("close")
        }
    });
    
    if(params.rowNumber ==1){
        dialogDom.dialog("option",'width','40vw')
        dialogDom.dialog("option",'position',{ 
            my: "center",
			at: "center",
			of: top,
			collision: "fit",
			using: function( pos ) {
                var topOffset = $( this ).css( pos ).offset().top;
				$( this ).css( "top", topOffset -150);
                
				if ( topOffset < 0 ) {
					$( this ).css( "top", pos.top - topOffset );
				}
			}
        })

    }else{
        if((params.fromType == 'competitionManagement' || params.fromType =='studyProject') && langStr === "EN"){
            dialogDom.dialog("option",'width','80vw')
        }else{
            dialogDom.dialog("option",'width','67vw')

        }
       
        dialogDom.dialog("option",'position',{ 
            my: "center",
			at: "center",
			of: top,
			collision: "fit",
			using: function( pos ) {
                var topOffset = $( this ).css( pos ).offset().top;
				$( this ).css( "top", topOffset -150);
                
				if ( topOffset < 0 ) {
					$( this ).css( "top", pos.top - topOffset );
				}
			}
        })

    }  

    dialogDom.dialog("option",'title',params.dialogTitle)
    dialogDom.dialog("open")
}



var template = null;
var g_renderTemplate = false;

function renderTemplate(params,callBack) {

    Vue.component('create-form', {
        template : $('#createFormtemplete').html(),
        name: 'create-form',
        data(){
            return{
                row:2,
                rowspan:0,
                labelWidth:'120px',
                fileList:[],
                checkbox:[],
                form:{},
                rules: {},
                dialogDom:null,
                watchName:'',
                formdata:[],
                dialogSelect:[], 
                dialogTitle :'',
                imgUrl:'',
                isEdit:false,
                auto_626:getLanguage("auto_626"),
                y_0130:getLanguage("y_0130"),
                auto_1531:getLanguage("auto_1531"),
                z_0707:getLanguage("z_0707"),
                submit:getLanguage("submit"),
                cancel:getLanguage("0000_cancle"),
            }
        }, 
        mounted() {
            this.row = params.rowNumber
            this.formdata = params.form
            this.labelWidth = params.labelWidth
            this.dialogTitle = params.dialogTitle
            this.rowspan = 24/this.row 
            this.isEdit = params.edit == true
            let obj ={}
            this.form = {}
            this.formdata.map(el=>{
                if(el.type === 'checkbox'){
                    obj[el.key] = []
                }else if(el.type === 'openselect'){
                    obj[el.key]
                    if(el.keyid){
                        obj[el.keyid] = el.valueid
                    }
                    if(el.relateid){
                        obj[el.relateid] = el?.relateValueid ||''
                    }
                }else{
                    obj[el.key] 
                }

                if(!IsNull(el.defaultValue) ){
                    obj[el.key] = el.defaultValue
                }
                if(!IsNull(el.defaultValueId) ){
                    obj[el.keyid] = el.defaultValueId
                }
                if(!params.edit && el.key ==='wfName'){
                    SendRequest("/mainFrame/workflow/queryWfByType",
                        function(data) { 
                            obj[el.key] = data["name"]+ " "+getLanguage("auto_1219")+":" + data["wfVersion"]
                            obj[el.keyid] = data["id"]
                            el.hidden = true
                    }, {"type":el.wfType });
                }
                if(params.edit){
                    if(el.type ==='radio'){
                        if(params.fromType ==='studyProject' ||params.fromType ==='competitionManagement'){
                            obj[el.key] = el.value===true ? 1 : 0
                        }else{
                            obj[el.key] = el.value===true ? getLanguage("auto_676") : getLanguage("auto_677")
                        }
                    }else{
                        obj[el.key] =el.value
                    }
                    if(el.type === 'upload' && el.value){
                        this.fileList.push({
                            name:el.keyName,
                            url:el.value,
                        })
                    }else if(el.type ==='uploadPicture' && el.value){
                        this.imgUrl = el.value 
                    }
                }
                if(el.required){
                    this.rules[el.key] = []
                    if(el.type ==='openselect' || el.type === 'upload'){ 
                        this.rules[el.key].push({ required: true,validator: (rule, value, callback)=>this.customValidator(rule, value, callback,el.key), trigger: 'change' })
                    }else if(el.type === 'text'){
                        this.rules[el.key].push({ required: true, validator: this.validateText, trigger: 'blur' })
                    }else{
                        this.rules[el.key].push({ required: true, message: el.requiredMsg || ''+getLanguage('auto_700'), trigger: 'change' })
                    }
                    
                }
            })
            this.form = obj
            console.log('初始化form',this.form);
        },
        methods: {
            validateText(rule, value, callback) {
                if (value && value.length > 50) {
                    callback(new Error(getLanguage("z_0709")));
                }else if(!value){
                    callback(new Error(getLanguage('auto_700')));
                } else {
                    callback();
                }
            },
            customValidator(rule, value, callback,label) {
                if(!this.form[label]){
                    callback(new Error(''+getLanguage('auto_700')));
                }else{
                    callback();
                }
            },
            handleButtonClick(item){
                console.log('this.dialogSelect',this.dialogSelect,item);
                
                let _this = this
                if(item.opentype === 'dicitionary'){
                    let ids = this.dialogSelect?.map(el=>{return el.id})
                    let names = this.dialogSelect?.map(el=>{return el.name})
                    OpenselecteDictionary(function (params) {
                        console.log('params',params);
                        _this.dialogSelect.push(params)
                        _this.form[item.key] = params.nodeName
                        _this.form[item.keyid] = params.nodeId
                        _this.form[item.relate] = params.parentName
                        _this.form[item.relateid] = params.parentid
                        _this.$forceUpdate();

                    },null,false,ids,names,_this.dialogTitle,{parentId:item.param,needAll:true})
                }else if(item.opentype === 'commonTree'){

                    const {url, rootid} = item.commonTree
                    OpenselectCommonTree(function(data) {
                        _this.form[item.key] = data.name
                        _this.form[item.keyid] = data.id
                        _this.$forceUpdate();

                    }, {url,rootid});
                }else if(item.opentype === 'selectworkFlow'){

                    OpenselectWorkFlowDlg(function(res){
                        _this.form[item.key] = res.name+ " "+getLanguage("auto_1219")+":"+res.wfVersion
                        _this.form[item.keyid] = res.id
                        _this.$forceUpdate();
                    },{id:item.wfType});
                }else if(item.opentype === 'commonselectTable'){
                    const {url, postData,type,labelList,filterLbale} = item.param
                    InitselectTableControl(function (res) {
                        console.log('res',res);
                        _this.form[item.key] = res[0].cell[1] +":"+res[0].cell[2]
                        _this.form[item.keyid] = res[0].id
                        _this.$forceUpdate();
                    },url, type , postData, labelList,filterLbale,getLanguage("auto_626"),'single',{})
                }else if(item.opentype ==='practice'){
                    if(item.value && this.isEdit){
                        _this.$message.warning(getLanguage('z_0710'))
                        return
                    }
                    window.top.openSelectePractice((res)=>{

                        _this.form[item.key] = res.name,
                        _this.form[item.keyid] = res.id
                        _this.$forceUpdate();
                    },{multi:false});
                }

                
            },
            clearSelect(item){
                if(item.key === 'questionRepositoryName' && this.isEdit){
                    this.$message.warning(getLanguage('z_0711'))
                    return
                }
                this.form[item.key] = ''
                this.form[item.keyid] = ''
                this.form[item.relate+'Id'] = ''
                this.form[item.relate] = ''
                this.$forceUpdate();
            },

            submitForm() {

                this.$refs.form.validate(valid => {
                    if (valid) { 
                        const {issuanceDate,expirationDate,startTime,endTime} = this.form
                        if( params.fromType==='ProfessionalQualify' && issuanceDate && expirationDate && expirationDate <issuanceDate){
                            this.$message.error(''+getLanguage('y_0003'))
                            return
                        }
                        if(startTime && endTime && startTime >endTime){
                            this.$message.error(''+getLanguage('auto_2037'))
                            return
                        }
                        console.log('params.fromType',params);
                        if(params.fromType==='practiceChllenge'){
                            const {correctNumber,challengeTime } = this.form
                            let _correctNumber = ''+correctNumber
                            let _challengeTime = ''+challengeTime
                            if(_correctNumber && _correctNumber.includes('.')){
                                this.$message.warning(''+getLanguage('y_0193'))
                                return
                            }
                            if(_challengeTime && _challengeTime.includes('.')){
                                this.$message.warning(''+getLanguage('y_0194'))
                                return
                            }

                        }

                        let obj={}
                        this.formdata.map(el=>{
                            if(el.type === 'checkbox'){
                                obj[el.key] = this.checkbox
                            }else if(el.type === 'radio'){
                                obj[el.key] = this.form[el.key]
                            }else if(el.type === 'date'){
                                obj[el.key] = timeNumberToDate(this.form[el.key] )
                            }else if(el.type === 'datetime'){
                                obj[el.key] = timeNumberToDate(this.form[el.key],true )
                            }else if(el.keyid){
                                obj[el.keyid] = !IsNull(this.form[el.keyid]) ? this.form[el.keyid] : ''
                            }else{
                                obj[el.key] = (el.type ==='number' && this.form[el.key]==0) ? this.form[el.key] :
                                !IsNull(this.form[el.key]) ? this.form[el.key] :''
                            }
                        })

                        this.form = obj
                        callBack(this.form)
                        dialogDom.dialog("close")
                    } else { 
                        console.error('表单验证失败', this.form);
                    }
                });
            },
            changeSwtich(event,val){
                if(val == 'isOpen' && (params.fromType === 'studyProject' ||params.fromType === 'talentPool' ||params.fromType === 'competitionManagement')){
                    this.formdata.map(el=>{
                        if(el.key === 'wfName'){
                            el.hidden = event==0 ? true :false
                        }
                    })
                }else if(val == 'isNeedCert' && params.fromType === 'studyProject' ){
                    this.formdata.map(el=>{
                        if(el.key === 'certName'){
                            el.hidden = event==0 ? true :false
                        }
                    })
                }
                this.$forceUpdate();
            },
            checkIntegerInput(e){
                let a = e.key.replace(/[+\-^e]/g, '').replace('.',''); //限制输入+-符号和小数点
                if (!a || e.shiftKey ) { e.preventDefault(); }
            },
            selectChange(val){
                if(params.fromType === 'skillCertificate'){
                    this.formdata.map(el=>{
                        if(el.key === 'effectEndTime'){
                            el.hidden = val==0 ? true :false
                        }
                    })
                }
                this.$forceUpdate();
            },
            handleCancle(){
                this.form = {}
                dialogDom.dialog("close")
            },
            handleSuccess(response, file, fileList){
                // 上传成功的处理逻辑
                console.log(response,file, fileList);
                this.formdata.map(el=>{
                    if(el.type === 'upload'){
                        this.form[el.key] = response.fileID
                    }
                })
                this.$forceUpdate();
                
            },
            handleError(e){
                console.error('上传失败',e);
            },
            handleRemove(){
                this.fileList=[]
                this.formdata.map(el=>{
                    if(el.type === 'upload'){
                        this.form[el.key] = ''
                    }
                })
            },
            beforeUpload(){
                this.formdata.map(el=>{
                    if(el.type === 'upload'){
                        this.$refs.form.clearValidate(el.key); 
                        return true; 
                    }
                })
                
            },
            beforeAvatarUpload(file) {
                const isJPG = file.type === 'image/jpeg'; 
                const isPNG = file.type === 'image/png'; 
                const isSVG = file.type === 'image/svg+xml'; 
                
                if (!isJPG && !isPNG && !isSVG) {
                    this.$message.error(getLanguage('z_0712'));
                    return 
                }

                console.log('beforeAvatarUpload',file);
                this.formdata.map(el=>{
                    if(el.type === 'uploadPicture'){
                        this.form[el.key] = file
                        el.value = event.target.result;
                    }
                })
                const reader = new FileReader();
                reader.onload = (event) => {
                    this.imgUrl = event.target.result;
                };
                reader.readAsDataURL(file);
                this.$forceUpdate();

                return false; // 阻止实际上传
            },
            handleKeyDown(event,key) {
                this.form[key] = event.replace(/\s/g, '');
            },

        }

    });

}
</script>
</body>
</html>