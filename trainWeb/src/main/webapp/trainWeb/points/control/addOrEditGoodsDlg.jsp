<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    #goodsControlVueDom {
        padding: 20px;
    }

    .delete_nav {
        display: flex;
        align-items: center;
        width: 100%;
    }

    .upload-demo {
        display: inline-block;
        margin-right: 15px;
    }

    .el-input-number {
        line-height: 26px !important;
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
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>

    <div id="goodsControlDom">
        <div id="goodsControlVueDom">
            <el-form :model="formData" label-width="140px" :rules="rules" ref="myForm">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <div>
                            <el-form-item label="<spring:message code='y_0118'/>：" prop="name">
                                <el-input v-model="formData.name"></el-input>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0119'/>：" prop="creditPointNum">
                                <el-input-number v-model="formData.creditPointNum" :min="min"
                                    @keydown.native="checkIntegerInput($event)"
                                    style="width: 100%;"></el-input-number>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0136'/>：">
                                <el-date-picker style="width: 100%;" v-model="formData.startTime"
                                    placeholder="<spring:message code='y_0135'/>" 
                                    :picker-options="startPickerOptions" 
                                    value-format="yyyy-MM-dd" type="date">
                                </el-date-picker>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0131'/>：">
                                <el-input v-model="formData.style" placeholder="<spring:message code='y_0132'/>">
                                </el-input>
                            </el-form-item>
                            <el-form-item label="<spring:message code='0000_5'/>：">
                                <el-input type="textarea" v-model="formData.remark" maxlength="50"
                                    show-word-limit></el-input>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0121'/>：">
                                <el-switch v-model="formData.isPublic" ></el-switch>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0163'/>：" v-if="showcopy">
                                <el-switch v-model="formData.copyMember" active-value="checked"
                                    @change="changeSwtich($event)"></el-switch>
                            </el-form-item>
                        </div>
                    </el-col>
                    <el-col :span="12">
                        <div>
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
                            <el-form-item label="<spring:message code='y_0120'/>：" prop="stock">
                                <el-input-number v-model="formData.stock" :min="min" style="width: 100%;"  @keydown.native="checkIntegerInput($event)">
                                </el-input-number>
                            </el-form-item>
                            <el-form-item label="<spring:message code='auto_1989'/>：">
                                <el-date-picker style="width: 100%;" value-format="yyyy-MM-dd"
                                    v-model="formData.endTime" placeholder="<spring:message code='y_0137'/>"
                                    :picker-options="endPickerOptions" type="date"></el-date-picker>
                            </el-form-item>
                            <el-form-item label="<spring:message code='y_0133'/>：">
                                <el-input v-model="formData.specification"
                                    placeholder="<spring:message code='y_0134'/>"></el-input>
                            </el-form-item>
                            <el-form-item label="<spring:message code='auto_830'/>：">
                                <el-upload class="upload-demo" 
                                    action="dummy" 
                                    :multiple="true" 
                                    :limit="5"
                                    :file-list="formData.fromFile" 
                                    :on-exceed="handleExceed"
                                    :before-upload="beforeUpload" 
                                    :on-remove="handleFileRemove"
                                    accept="image/jpeg,image/png">
                                    <el-button size="mini" type="primary"><spring:message code='y_0164'/></el-button>
                                    <div slot="tip" class="el-upload__tip"><spring:message code='y_0138'/></div>
                                </el-upload>
                            </el-form-item>
                        </div>
                    </el-col>
                </el-row>

            </el-form>
        </div>

    </div>
</form>


<script type="text/javascript" language="javascript">
    var langStr = getLangCode();
    if (langStr === "EN") {
        ELEMENT.locale(ELEMENT.lang.en);
    }
    var goodsControlFlag = false
    var goodsControlCallBack = null;
    var goodsControlParam = false;
    var goodsControlDlg = false;
    var goodsControlVue = false;

    function openAddGoodsControlInner(callBack, param) {

        goodsControlCallBack = callBack;
        goodsControlParam = param;

        if (!goodsControlFlag) {
            goodsControlFlag = true;

            goodsControlDlg = $("#goodsControlDom").dialog({
                autoOpen: false,
                width: parent.getContentWidth() * 0.7,
                height: parent.getClientHeight() * 0.65,
                title: "",
                modal: true,
                appendTo: "form",
                draggable: true,
                resizeable: true,
                buttons:
                    [
                        {
                            text: "<spring:message code='0000_ok'/>",
                            "class": "btn btn-primary btn-minier",
                            click: function () {
                                goodsControlVue.$refs.myForm.validate((valid) => {
                                    if (valid) {
                                        const { creditPointNum,stock } = goodsControlVue.formData
                                        let _creditPointNum = ''+creditPointNum
                                        let _stock = ''+stock
                                        if(_creditPointNum && _creditPointNum.includes('.')){
                                            goodsControlVue.$message.warning(''+getLanguage('y_0191'))
                                            return
                                        }
                                        if(_stock && _stock.includes('.')){
                                            goodsControlVue.$message.warning(''+getLanguage('y_0192'))
                                            return
                                        }
                                        goodsControlCallBack(goodsControlVue.formData)
                                        goodsControlDlg.dialog("close")

                                    } else {
                                        console.log('表单验证不通过');
                                    }
                                });
                            }
                        }, {
                            text: "<spring:message code='0000_cancle'/>",
                            "class": "btn btn-default btn-minier",
                            click: function () {
                                goodsControlDlg.dialog("close")
                            }
                        }
                    ],
            });

            goodsControlVue = new Vue({
                el: "#goodsControlVueDom",
                data() {
                    return {
                        showcopy: false,
                        min: 1,
                        formData: {
                            isPublic:'',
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
                        },
                        rules: {
                            name: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                            creditPointNum: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                            stock: [{ required: true, message: getLanguage('auto_700'), trigger: 'blur' }],
                            type: [{ required: true, message: getLanguage('auto_700'), trigger: 'change' }],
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
                    },
                    handleButtonClick() {
                        let _this = this
                        OpenselectCommonTree(function (data) {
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
                    handleExceed(files, fileList) {
                        this.$message.warning(getLanguage('x_0503'));
                    },
                    beforeUpload(file) {
                        this.formData.fromFile.push(file);
                        return false; // 阻止实际上传
                    },
                    handleFileRemove(file, fileList) {
                        const index = this.formData.fromFile.indexOf(file);
                        if (index > -1) {
                            this.formData.fromFile.splice(index, 1);
                        }
                    },
                }
            });

        }
        const { typeDlg, form } = goodsControlParam
        if (typeDlg == 'add') {
            goodsControlDlg.dialog('option', 'title', getLanguage('y_0031'))
            goodsControlVue.formData = {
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
            }
            goodsControlVue.showcopy = false
        } else {
            goodsControlDlg.dialog('option', 'title', getLanguage('auto_699'))

            convertForm(form)
            goodsControlVue.showcopy = true

        }
        goodsControlDlg.dialog("open");
        return false;

    }

    function convertForm(form) {
        let list = []
        let temp = []

        if (form.img) {
            temp = JSON.parse(form.img)
            temp.map(el => {
                let url = window.location.origin + '/mainFrame/CommonResource/downTrainHeadFile?imgUrl=' + el
                fetch(url)
                .then(response => response.blob())
                .then(blob => {
                    let type = el.split('.')[1]
                    let name = el.slice(21)
                    const file = new File([blob], name, { type: 'image/'+type });
                    list.push(file)
                })
                .catch(error => {
                    console.error('转换失败:', error);
                });
            })
        }

        goodsControlVue.formData = {
            ...form,
            fromFile: form.img ? list : [],
            startTime: form.startTime ? new Date(form.startTime) : '',
            endTime: form.endTime ? new Date(form.endTime) : '',
        }
    }


</script>