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
    </style>
</head>
<body>
<form class="safetyPerson_container">
    <%@ include file="../../commonResource/jsp/head.jsp"%>
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

    <div id="comp_StepConfigPage">

        <div style="position: relative;">
            <div class="workflow">
                <div class="flowStart"> <spring:message code="y_0170" /> </div>
                <img class="flow_add" @click="handleFlowAdd('-1')" src="/mainFrame/trainWeb/img/flowAdd.svg" alt="">
                <div>
                    <div v-for="(item,index) in workflowModal" :key="index">
                        <div class="flowPort" >
                            <div class="port_header">
                                <span>
                                    <spring:message code="y_0172" />：
                                    <el-input style="width: 260px;" v-model="item.name" :placeholder='auto_2531' @keydown.enter.native="editNameConfirm(index,$event)" @blur="editNameConfirm(index)"></el-input>
                                </span>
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
                                                <span><spring:message code="y_0173" /></span>
                                            </div>
                                            <div style="display: flex;justify-content: flex-end;align-items: center;margin-top: 10px;">
                                                <el-button size="mini" @click="closePopover"><spring:message code="0000_cancle" /></el-button>
                                                <el-button size="mini" type="primary" @click="handleFlowDelete(index)"><spring:message code="0000_ok" /></el-button>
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
                                                <span v-if="port.examId && port.active" class="el-icon-close" ></span>
                                            </div>
                                            <p slot="content">
                                                <div>
                                                    <i class="el-icon-question" style="color: #ff9900"></i>
                                                    <span><spring:message code="y_0174" /></span>
                                                </div>
                                                <div style="display: flex;justify-content: flex-end;align-items: center;margin-top: 10px;">
                                                    <el-button size="mini" @click="closePopover"><spring:message code="0000_cancle" /></el-button>
                                                    <el-button size="mini" type="primary" @click="deleteChild(index,indey,port)"><spring:message code="0000_ok" /></el-button>
                                                </div>
                                            </p>
                                        </el-popover>
                                    
                                        <div v-if="port.examId">
                                            <div class="port_main_header" style="display: flex;align-items: center;justify-content: space-between;">
                                                <span class="card_examName">
                                                    {{port.name}}
                                                </span>
                                                <el-tooltip :content='editExamBasic'>
                                                    <el-button type="primary" icon="el-icon-edit" size="mini" circle @click="handlerEditExam(index,indey,port)" ></el-button>
                                                </el-tooltip>
                                                
                                            </div>
                                            <div class="port_item" style="margin: 20px 0 10px 0 ;display: flex;align-items: center;">
                                                <span ><spring:message code="y_0179"/>：</span>
                                                <el-input style="width: 60px;" v-model="port.weight" @keydown.enter.native="changeWeight(port,$event)" @blur="changeWeight(port,$event)" type="number"></el-input>
                                                <span style="padding-left:10px">%</span>
                                            </div>
                                            <div class="port_item" >
                                                <span><spring:message code="auto_2043"/>：</span>
                                                <span>
                                                    <el-radio-group  v-model="port.finish" @change="handleEditFinishType(index,indey,port)">
                                                        <el-radio :label="finish"><spring:message code="auto_2044"/></el-radio> 
                                                        <el-radio :label="undo"><spring:message code="auto_2045"/></el-radio>
                                                    </el-radio-group>
                                                </span>
                                            </div>
                                        </div>
                                        <div v-else style="text-align:center;margin-top: 8%;" @click="addExamFuc(index)">
                                            <div class="el-icon-circle-plus" style="font-size: 30px;color:#dcdfe6"></div>
                                            <div style="margin-top: 10px;"><spring:message code='auto_2494'/></div>
                                        </div>
                                    </div>
                                    
                                </div>
                            </div>
                        </div>
                        <img class="flow_add" @click="handleFlowAdd(index)" src="/mainFrame/trainWeb/img/flowAdd.svg" alt="">
                    </div>
                </div>
                <div class="flowStart"><spring:message code="y_0171" /></div>
            </div>
    
        </div>
        
    </div>

</form>


<script type="text/javascript">
    var stepVue = null
    var g_competitionId = null 
    let formPage = GetRequest()["from"]

    $(function(params) {
        g_competitionId = GetRequest()["id"]
        stepVue = new Vue({
			el: "#comp_StepConfigPage",
			data() {
				return { 
                    finish:'1',
                    undo:'2',
                    imageUrl:'',
                    workflowModal:[
                        {
                            name:'',
                            tasks:[{name:'',finish:'1',weight:'',}]
                        },
                    ],
                    auto_2531: getLanguage('auto_2531'),
                    editExamBasic: getLanguage('editExamBasic')
                };
			},
            mounted() {
                this.getInfoDate()
            },
			methods: {

                getInfoDate(){
                    let _this = this
                    PostRequest("/mainFrame/trainWeb/competition/basicInfo", 
                        function(res) {
                            if( res.workflows  && res.workflows.length) { 
                                res.workflows.map(el=>{
                                    el.tasks?.push({weight:'',name:'',id:'',finish:'1'})
                                })
                                _this.workflowModal = res.workflows
                            }
                        },{id:g_competitionId} 
                    );
            
                },
                submitFlow(_paramList){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    debugger
                    let list = JSON.parse(JSON.stringify(_paramList))
                    let result =[]
                    list.map((el,i)=>{
                        el.tasks.pop()
                        if(el.tasks.length){
                            result.push(el)
                        }
                    })
                    

                    let param = { workflow:[...result] }
                    let _this  = this 
                    PostRequest( "/mainFrame/trainWeb/competition/updateBasicInfo", function(res) {
                        console.log('res',res);
                        if(res.result == 'Failed'){
                            _this.$message.warning(getLanguage('auto_2638') + res.param)
                            _this.getInfoDate()
                            return
                        }else{
                            _this.getInfoDate()
                            _this.$message.success(getLanguage('x_0293'))
                        }
                    }, {
                        id:g_competitionId,
                        data:JSON.stringify(param)
                    });
												
                },
                // 修改
                handleEditFinishType(index,indey,item){
                    let _this  = this 
                    console.log('编辑考试完成条件',item);
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        this.getInfoDate()
                        return
                    }
                    let _copyList = JSON.parse(JSON.stringify(this.workflowModal))
                    let length = _copyList[index].tasks.length
                    _copyList[index].tasks.splice(indey,0,item)
                    this.submitFlow(_copyList)
                },
                changeWeight(item,key){
                    if(key && key.keyCode==13){
                        key.preventDefault();
                    }
                    let _this  = this 
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        this.getInfoDate()
                        return
                    }
                    if(key && key.target.value.indexOf('-') >= 0){
                        this.$message.error(''+getLanguage('y_0190'))
                        this.getInfoDate()
                        return
                    }
                    let examObj = {
                        ...item,
                        name:item.title,
                        id:item.examId,
                        taskId:item.id,
                        competitionId:g_competitionId,
                        paperId:item.paperSourceId,
                        state:item.answerState == 'all' ? '0' :'1',
                        needsign:item.needsign ? '1' :'0',
                        examinationTime:item.examinationTime/60/1000
                    }
                    
                    PostRequest("/mainFrame/trainWeb/competition/updateExamination", function(res) {
                        if(res.result ==='Failed' && res.param){
                            _this.$message.warning(res.param)
                        }else if(res.result ==='success'){
                            _this.$message.success(getLanguage('x_0293'))
                            _this.getInfoDate()
                            return
                        }
                        
                    },examObj);

                },
                //编辑考试
                handlerEditExam(index,indey,item){
                    let _this  = this 
                    console.log('编辑考试',item);
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    let req ={
                        ...item,
                        title:item.name,
                        fromPage:'competition',
                        competitionId:g_competitionId,
                        paperId:item.paperSourceId,
                        state:item.answerState == 'all' ? '0' :'1',
                        needsign:item.needsign ? '1' :'0',
                        canlookscoreSet:item.canlookscoreSet ? '1' :'0',
                        canReCheck:item.canReCheck ? '1' :'0',
                        canSwitch:item.canSwitch ? '1' :'0',
                        canlookanswer:item.canlookanswer ? '1' :'0',
                        startTime:timeNumberToDate(item.startTime),
                        endTime:timeNumberToDate(item.endTime),
                        passType:item.finish==1 ? 'PASSEXAM':'SUBMITED'
                    }
                    window.top.OpenTaskExaminationDlg(function(res2) {
                        
                        let examObj = {
                            ...res2,
                            name:res2.title,
                            id:item.examId,
                            taskId:item.id,
                            competitionId:g_competitionId,
                            starttime:timeNumberToDate(res2.starttime,true),
                            endtime:timeNumberToDate(res2.endtime,true),
                            canlookscoreDate:timeNumberToDate(res2.canlookscoreDate,true),
                            finish:res2.passType == 'PASSEXAM' ? '1' :'2',
                            passType:res2.passType == 'PASSEXAM' ? '1' :'2',
                        }
                        
                        PostRequest("/mainFrame/trainWeb/competition/updateExamination", function(res) {
                            if(res.result ==='Failed' && res.param){
                                _this.$message.warning(res.param)
                            }else if(res.result ==='success'){
                                _this.$message.success(getLanguage('x_0293'))
                                _this.getInfoDate()
                            }
                            
                        },examObj);
                    },req);
                },
                handleFlowAdd(index){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    let temp = {
                        name:'',
                        tasks:[ {name:'',finish:'1',weight:'',}]
                    }
                    if(index == '-1'){
                        this.workflowModal.unshift(temp)
                    }else{
                        this.workflowModal.splice(index+1, 0, temp);
                    }
                },
                handleFlowDelete(index){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                                        
                    if(this.workflowModal.length>1){
                        let _list = JSON.parse(JSON.stringify(this.workflowModal))
                        _list.map((el,i)=>{
                            el.tasks.pop()
                        }) 
                        let current = _list[index]

                        // 若当前环节为空环节直接删除
                        if(current.tasks.length<=0){
                            this.workflowModal.splice(index, 1);
                            this.$message.success(''+getLanguage('y_0187'))
                            this.closePopover()
                            return
                        }else{
                            console.log('this.workflowModal',_list);
                            _list.map((temp,i)=>{
                                if(!temp.tasks.length){
                                    _list.splice(i,1)
                                }
                            })
                            if(_list.length <=1 && _list[0].tasks.length){
                                this.closePopover()
                                this.$message.warning(''+getLanguage('y_0195'))
                                return
                            }else{
                                this.workflowModal.splice(index, 1);
                                this.submitFlow(this.workflowModal)
                                this.closePopover()
                                return
                            }
                            
                        }
                        
                    }else{
                        // 若只有一个环节，不让删除
                        this.$message.warning(''+getLanguage('y_0176')+'')
                        this.closePopover()
                    }
                },
                deleteChild(index,indey,item){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    debugger
                    let list = JSON.parse(JSON.stringify(this.workflowModal))
                    let list2 = JSON.parse(JSON.stringify(this.workflowModal))
                    let round = 0
                    list.map((temp,i)=>{
                        temp.tasks.pop()
                        if(temp.tasks.length){
                            round++
                        }
                    })
                    list2[index].tasks.splice(indey, 1);

                    if(round ==1 && list2[0].tasks.length <=1){
                        this.closePopover()
                        this.$message.warning(''+getLanguage('y_0177'))
                        return
                    }

                    this.submitFlow(list2)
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
                editNameConfirm(index,key){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        this.getInfoDate()
                        return
                    }
                    if(key && key.keyCode==13){
                        key.preventDefault();
                    }
                    let list = JSON.parse(JSON.stringify(this.workflowModal))
                    if(this.workflowModal[index].tasks.length >1&& !IsNull(this.workflowModal[index].tasks[0].name)){
                        this.submitFlow(list)
                    }
                    
                },
                addExamFuc(index){
                    if(sessionStorage.getItem("competitionPubState") === '1'){
                        this.$message.error(''+getLanguage('auto_1807'))
                        return
                    }
                    let param ={
                        competitionId:g_competitionId,
                        fromPage:'competition'
                    }
                    let _this = this
                    let copyList = JSON.parse(JSON.stringify(this.workflowModal))
                    let currentTask = JSON.parse(JSON.stringify(copyList[index].tasks))
                    currentTask.pop()
                    let IDs = []
                    IDs = currentTask.map(el=>{return el.paperId})
                    
                    window.top.OpenTaskExaminationDlg(function(res) {
                        console.log('添加的考试',res);
                        const repet = IDs.includes(res.paperId)
                        if(repet){
                            _this.$message.warning(getLanguage('x_0294'))
                            return
                        }else{
                            _this.addlist(res,index)
                        }
                    
                    },param);
                },
                addlist(obj,index) {
                    let newObj = {
                        ...obj,
                        name:obj.title,
                        finish:obj.passType == 'PASSEXAM' ? '1' :'2',
                        answerState:obj.state,
                        canlookscoreDate:timeNumberToDate(obj.canlookscoreDate,true)
                    }

                    let _copyList = JSON.parse(JSON.stringify(this.workflowModal))
                    let length = _copyList[index].tasks.length
                    _copyList[index].tasks.splice(length-1,0,newObj)
                    this.submitFlow(_copyList)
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
