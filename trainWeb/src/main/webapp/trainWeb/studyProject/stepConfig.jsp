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
    body{
        background: #f1f3f8 !important;
    }
    html::-webkit-scrollbar {
        width: 6px;
    }
    html::-webkit-scrollbar-track {
        background-color: #f1f1f1;
    }
    html::-webkit-scrollbar-thumb {
        background-color: rgb(204, 202, 202);
        border-radius: 6px;
    }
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

    <div id="stepConfigPage">

        <div style="position: relative;">
            <div class="workflow">
                <div class="flowStart"> <spring:message code="z_0590" /> </div>
                <img class="flow_add" @click="handleFlowAdd('-1')" src="/mainFrame/trainWeb/img/flowAdd.svg" alt="">
                <div>
                    <div v-for="(item,index) in workflowModal" :key="index">
                        <div class="flowPort" >
                            <div class="port_header">
                                <div style="display: flex;align-items: center;width: 25%;">
                                    <div><spring:message code="z_0591" />：</div>
                                    <el-input type="text" v-model="item.name" style="width: 70%;" @blur="changeStepName($event,index)" maxlength="20" show-word-limit></el-input>
                                </div>
                                <span style="display: flex;align-items: center;">
                                   
                                    <el-popover
                                        placement="top"
                                        width="250"
                                        ref="myPopover"
                                        trigger="click">                                   
                                        <div slot="reference">
                                            <span class="el-icon-delete" style="color: #eb1010;font-size: 18px;padding-left: 8px;" ></span>
                                        </div>
                                        <p slot="content">
                                            <div>
                                                <i class="el-icon-question" style="color: #ff9900"></i>
                                                <span><spring:message code='x_0635'/></span>
                                            </div>
                                            <div style="display: flex;justify-content: flex-end;align-items: center;margin-top: 10px;">
                                                <el-button size="mini" @click="closePopover"><spring:message code='0000_cancle'/></el-button>
                                                <el-button size="mini" type="primary" @click="handleFlowDelete(index)"><spring:message code='0000_ok'/></el-button>
                                            </div>
                                        </p>
                                    </el-popover>
                                    
                                </span>
                            </div>
                            <div class="el-row" style="display: flex;flex-wrap: wrap;">
                                <div class="el-col el-col-6" style="padding-left: 10px; padding-right: 10px;" 
                                    v-for="(port,indey) in item.tasks" :key="indey" @click="selectCurrent(index,indey)">

                                    <div class="port_main" :style="{ height: !port.name ? '90%' :'' }">
                                        <el-popover
                                            placement="top"
                                            width="250"
                                            ref="myPopover2"
                                            trigger="click">                                   
                                            <div slot="reference">
                                                <span v-if="port.name && port.active" class="el-icon-close" ></span>
                                            </div>
                                            <p slot="content">
                                                <div>
                                                    <i class="el-icon-question" style="color: #ff9900"></i>
                                                    <span><spring:message code='x_0635'/></span>
                                                </div>
                                                <div style="display: flex;justify-content: flex-end;align-items: center;margin-top: 10px;">
                                                    <el-button size="mini" @click="closePopover"><spring:message code='0000_cancle'/></el-button>
                                                    <el-button size="mini" type="primary" @click="deleteChild(index,indey,port)"><spring:message code='0000_ok'/></el-button>
                                                </div>
                                            </p>
                                        </el-popover>
                                    
                                        <div v-if="port.name">
                                            <div class="port_main_header" >
                                                <span class="type_tag type_course" v-show="port.type == 0">
                                                    <spring:message code="4000_30" />
                                                </span>
                                                <span class="type_tag type_exam" v-show="port.type == 1">
                                                    <spring:message code="c_0007" />
                                                </span>
                                                <span class="type_tag type_questionaire" v-show="port.type == 2">
                                                    <spring:message code="Questionnairetask" />
                                                </span>
                                                <span>{{port.name}}</span>
                                            </div>
                                            <div class="port_item" style="margin-top: 20px;">
                                                <span><spring:message code="z_0592"/>:</span>
                                                <el-radio-group  v-model="port.required" @change="submitFlow(workflowModal)">
                                                    <el-radio :label="true"><spring:message code="auto_676"/></el-radio>
                                                    <el-radio :label="false"><spring:message code="auto_677"/></el-radio>
                                                </el-radio-group>
                                            </div>
                                            <div class="port_item" v-if="port.required">
                                                <span><spring:message code="auto_2043"/>：</span>
                                                <span v-if="port.type == 1">
                                                    <el-radio-group  v-model="port.finish" @change="submitFlow(workflowModal)">
                                                        <el-radio :label="finish"><spring:message code="auto_1796"/></el-radio> 
                                                        <el-radio :label="undo"><spring:message code="z_0593"/></el-radio>
                                                    </el-radio-group>
                                                </span>
                                                <span v-else>
                                                    <el-radio :label="finish" v-model="port.finish">
                                                        {{port.type == 0 ? "<spring:message code='z_0594'/>" :"<spring:message code='z_0595'/>"}}
                                                    </el-radio> 
                                                </span>
                                            </div>
                                            <div class="port_item" style="text-align: right">
                                                <el-tag type="success" size="mini" @click="intoManage(port.type,port.trainId,port.name)" style="cursor: pointer;height:24px;padding: 3px 5px !important;"><spring:message code='auto_2086'/></el-tag>
                                            </div>
                                        </div>
                                        <div v-else style="text-align:center;margin-top: 8%;">
                                            <el-popover
                                                placement="top"
                                                title="<spring:message code='z_0596'/>"
                                                width="330"
                                                v-model="item.popoverVisible"
                                                trigger="manual">                     
                                                <div slot="reference" @click="openPop($event,index)">
                                                    <div class="el-icon-circle-plus" style="font-size: 30px;color:#dcdfe6"></div>
                                                    <div style="margin-top: 10px;"><spring:message code='z_0597'/></div>
                                                </div>
                                                <p slot="content">
                                                    <div style="display: flex;justify-content:space-between;margin-top: 20px;">
                                                        <span class="type_tags" @click="openTrainTypeDlg('0',index)">
                                                            <spring:message code="4000_30" />
                                                        </span>
                                                        <span class="type_tags" @click="openTrainTypeDlg('1',index)">
                                                            <spring:message code="c_0007" />
                                                        </span>
                                                        <span class="type_tags" @click="openTrainTypeDlg('2',index)">
                                                            <spring:message code="Questionnairetask" />
                                                        </span>
                                                    </div>
                                                </p>
                                            </el-popover>
                                        </div>
                                    </div>
                                    
                                </div>
                            </div>
                        </div>
                        <img class="flow_add" @click="handleFlowAdd(index)" src="/mainFrame/trainWeb/img/flowAdd.svg" alt="">
                    </div>
                </div>
                <div class="flowStart"><spring:message code="z_0598" /></div>
            </div>
    
        </div>
        
    </div>

</form>


<script type="text/javascript">
    var stepVue = null
    var g_trainClassId = null 
    let formPage = GetRequest()["from"]

    $(function(params) {
        g_trainClassId = GetRequest()["id"]
        stepVue = new Vue({
			el: "#stepConfigPage",
			data() {
				return { 
                    finish:'1',
                    undo:'2',
                    imageUrl:'',
                    workflowModal:[
                        {
                            name: '',
                            popoverVisible:false,
                            tasks:[{type:'',name:'',required:true,finish:'1'}]
                        },
                    ],
                };
			},
            mounted() {
                this.getInfoDate()
            },
			methods: {
                openPop(event,indey){
                    console.log(event,indey);

                    let list = JSON.parse(JSON.stringify(this.workflowModal))
                    let nameList = [...new Set(list.map(el=>{return el.name}))]

                    if(IsNull(this.workflowModal[indey].name)){
                        this.workflowModal[indey].popoverVisible = false
                        this.$message.warning(''+getLanguage('y_0272'))
                    }else if(nameList.length < list.length){
                        this.workflowModal[indey].popoverVisible = false
                        this.$message.warning(''+getLanguage('y_0275'))
                    }else{
                        this.workflowModal[indey].popoverVisible = true
                    }
                },
                intoManage(type,id,title){
                    console.log('intoManage',type,id);
                    let state = sessionStorage.getItem('studyProjectPubState')
                    if(type ==0){
                        sessionStorage.setItem('cPubState',state)
                        parent.AddItem("trainWeb/course/course.jsp?id="+ id+ "&iclass=" + true + "&type="+"forStudyProject"+"&time="+new Date().getTime(),
                          title,false );//添加时间戳，使得src变化重新加载iframe

                    }else if(type ==1){
                        sessionStorage.setItem("examinationId",id)
                        sessionStorage.setItem('examPubState',state)
                        parent.AddItem("trainWeb/ExaminationPageFolder/exminationManagementPage.jsp?id="+ id+ "&iclass=" + true +"&pState="+state+ "&type="+"forStudyProject"+"&time="+new Date().getTime(),
                          title,false );
                    }else{
                        sessionStorage.setItem('questionnairePubState',state)
                        parent.AddItem("trainWeb/questionnaire.jsp?id="+ id+"&ownerid="+g_trainClassId+ "&iclass=" + true +"&pState="+state+ "&type="+"forStudyProject"+"&time="+new Date().getTime(),
                          title,false );
                    }
                },
                getInfoDate(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/studyGroup/basicInfo", 
                        function(res) {
                            if( res.workflows  && res.workflows.length) { 
                                res.workflows.map(el=>{
                                    el.tasks?.push({type:'',name:'',id:'',required:true,finish:'1'})
                                })
                                _this.workflowModal = res.workflows
                            }
                        },{id:g_trainClassId} 
                    );
            
                },
                submitFlow(_paramList){
                    if(formPage !=='srudyProjectTemp' && sessionStorage.getItem("studyProjectPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }

                    let list = JSON.parse(JSON.stringify( _paramList ))
                    list.map(el=>{
                        el.tasks.pop()
                    })
                    list = list.filter(el=>{return el.tasks.length >=1})
                   
                    if(list.length <= 1 && !list[0].tasks.length){
                        this.$message.warning(''+getLanguage('y_0023'))
                        return
                    }

                    console.log('提交',list);

                    let param = { workflow:[...list] }
                    let _this  = this 
                    PostRequest( "/mainFrame/trainWeb/studyGroup/updateBasicInfo", function(res) {
                        if(res.result == 'Failed'){
                            _this.$message.warning(getLanguage('auto_2638') + res.param)
                            _this.getInfoDate()
                            return
                        }else{
                            _this.getInfoDate()
                            _this.$message.success(getLanguage('x_0293'))
                        }
                    }, {
                        id:g_trainClassId,
                        data:JSON.stringify(param)
                    });
												
                },
                handleFlowAdd(index){
                    let temp = {
                        name: '',
                        popoverVisible:false,
                        tasks:[ {type:'',name:'',required:true,finish:'1'}]
                    }
                    if(index == '-1'){
                        this.workflowModal.unshift(temp)
                    }else{
                        this.workflowModal.splice(index+1, 0, temp);
                    }

                },
                handleFlowDelete(index){
                    if(this.workflowModal.length>1){
                        let list = JSON.parse(JSON.stringify(this.workflowModal))
                        list.splice(index, 1);
                        
                        this.submitFlow(list)
                        this.closePopover()
                    }else{
                        OpenMsgDlg(''+getLanguage('z_0601')+'')
                    }
                },
                deleteChild(index,indey,item){

                    let list = JSON.parse(JSON.stringify(this.workflowModal))
                    list[index].tasks.splice(indey, 1);

                    if(list.length ==1 && list[0].tasks.length <=1){
                        this.$message.warning(getLanguage('x_0636'))
                        return
                    }
                    
                    this.submitFlow(list)
                    this.closePopover()
                },
                selectCurrent(index,indey){
                    this.workflowModal.map((el,i)=>{
                        if(index === i){
                            el.tasks.map((vl,y)=>{
                                if(y === indey){
                                    vl.active = true
                                }else{
                                    vl.active = false
                                }
                            })
                        }else{
                            el.tasks.map((vl,y)=>{
                                vl.active = false
                            })
                        }
                    })
                    this.$forceUpdate()
                },
                
                changeStepName(event,index){
                    console.log('修改环节名称',event,index);
                    if(IsNull(event.target.value)){
                        this.$message.warning(''+getLanguage('y_0273'))
                        this.getInfoDate()
                        return
                    }
                    let list = JSON.parse(JSON.stringify(this.workflowModal))
                    let nameList = [...new Set(list.map(el=>{return el.name}))]
                    if(nameList.length < list.length){
                        if(list[index].tasks.length >1){
                            this.submitFlow(list)
                        }else{
                            this.$message.warning(''+getLanguage('y_0274'))
                        }
                        return
                    }
                    
                    if(list[index].tasks.length >1){
                        list[index].name = event.target.value
                        this.submitFlow(list)
                    }
                },
                openTrainTypeDlg(type,index){
                    let _this = this
                    let copyList = JSON.parse(JSON.stringify(this.workflowModal))

                    let currentTask = JSON.parse(JSON.stringify(copyList[index].tasks))
                    currentTask.pop()
                    let IDs = []
                    IDs = currentTask.filter(el=>{return el.type == type}).map(el=>{return el.sourceId || el.id})
                    console.log('当前环节任务：',currentTask);
                    console.log('ids',IDs);


                    if(type === '0'){
                        openSelecteCourse(function(res){
                            if(res){
                                console.log('res',res);
                                const result = res.filter(el => !IDs.includes(el.id));
                                addlist(result,0)
                            }
                        },{multiselect:true,IDs});
                    }else if(type === '1'){
                        openSelecteExam (function(res){
                            if(res){
                                console.log('res',res);

                                const result = res.filter(el => !IDs.includes(el.id));
                                addlist(result,1)
                            }
                        },{multiselect:true,IDs});
                    }else{
                        openSelecteQuestionnaire(function(res){
                            if(res){
                                console.log('res',res);

                                const result = res.filter(el => !IDs.includes(el.id));
                                addlist(result,2)
                            }
                        },{"isMult":"1",type:'forStudyProject',IDs});
                    }
                    function addlist(data,type) {
                        let list = []
                        let temp = type == 0 ? 'courseId' : type == 1 ? 'examId' :'questionnaireId'
                        data.forEach((el)=>{
                            let obj = {
                                type,
                                name:el.name,
                                required:true,
                                finish:'1'
                            }
                            obj[temp] = el.id,
                            list.push(obj)
                        })
                        let _copyList = JSON.parse(JSON.stringify(_this.workflowModal))
                        let length = _copyList[index].tasks.length
                        _copyList[index].tasks.splice(length-1,0,...list)
                        _this.submitFlow(_copyList)
                    }
                },
                closePopover(){
                    const clickEvent = new MouseEvent('click', {
                        bubbles: true, // 是否冒泡
                        cancelable: true, // 是否可取消
                        view: window, // 相关的窗口对象
                    });
                    document.dispatchEvent(clickEvent);
                },
               
			}

        });
    
		
    })
</script>
</body>
</html>
