<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
	<link rel="stylesheet" href="./index.css" type="text/css" />
	<style>
        body{
            background-color: #f5f7fa !important;
        }
	</style>
</head>

<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp" %>
		<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
		<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
		<div class="active-content" id="myStudyProDetail">
            <div class="outlinee">
                <div class="between">
                    <div class="title">
                        <span>{{info.name}}</span>
                        <span v-if="info.isclose" style="color: red;font-size: 17px;"><spring:message code="auto_1997" /></span>
                        <span v-if="info.isEnd" style="color: red;font-size: 17px;">(<spring:message code="auto_2115" />)</span>
                        <span v-if="info.nostart" style="color: red;font-size: 17px;">(<spring:message code="auto_1202" />)</span>
                    </div>
                    <div class="timeRange">
                        {{info.startTime}} {{info.startTime ? '~' :''}} {{info.endTime}}
                    </div>
                </div>
                <div class="stufy_profile">
                    <span class="stufy_profile_span"><spring:message code='4000_28'/>：
                        <el-tag type="primary" size="mini" v-if="info.isComplete == '<spring:message code='auto_2077'/>' "><spring:message code="auto_2077" /></el-tag>
                        <el-tag type="success" size="mini" v-if="info.isComplete == '<spring:message code='4000_38'/>' "><spring:message code="4000_38" /></el-tag>
                        <el-tag size="mini" v-if="info.isComplete == '<spring:message code='auto_1202'/>' "><spring:message code="auto_1202" /></el-tag>
                    </span>
                    <span v-for="(item,index) in info.roundProcessArray" :key="item.id">
                        <span class="stufy_profile_span" style="display: flex;align-items: center;">
                            <span>{{item.name}}：</span>
                            <el-progress style="width: 25%;display: flex;align-items: center;" :percentage="Number(item.process)" :stroke-width="strokeWidth"></el-progress>

                        </span>
                    </span>
                    <span class="stufy_profile_span"><spring:message code='z_0583'/>：{{info.intruction}}</span>
                    
                </div>
            </div>
            


            <el-collapse style="margin-top: 30px;"  v-model="activeNames">
                <el-collapse-item  :name="'collapse'+index" v-for="(item,index) in info.workflows" :key="item.id">
                    <template #title>
                        <div class="custom-title">
                            <span class="status" :class="[item.isComplete === <spring:message code='4000_38'/> ? 'status_finished' : 'status_underway']">{{item.isComplete}}</span>
                            <span style="padding-left: 8px;">{{item.name}}</span>
                        </div>
                      </template>
                    <el-row :gutter="20">
                        <el-col :span="6" v-for="(card,indey) in item.tasks" :key="card.id" >
                            <div class="main_card" @click="intoTask(card,index)" style="height: 130px;">
                                <div style="display: flex;align-items: center;">
                                    <span class="type_tag type_course" v-if="card.type==0"><spring:message code="4000_30" /></span>
                                    <span class="type_tag type_exam" v-if="card.type==1"><spring:message code="c_0007" /></span>
                                    <span class="type_tag type_questionaire" v-if="card.type==2"><spring:message code="Questionnairetask" /></span>
                                    <span class="children_name">{{card.name}}</span>
                                    <span  class="required" >
                                        <el-tag v-if="card.required" type="danger" size="mini"><spring:message code='auto_2047'/></el-tag>
                                        <el-tag v-if="!card.required" type="success" size="mini"><spring:message code='x_0624'/></el-tag>
                                    </span>
                                </div>
                                <div style="display: flex;justify-content: space-between;">
                                    <div style="margin-top: 15px;">
                                        <div class="card_item"> <spring:message code="0000_starttime" />：{{card.jsonObj.startTime}} </div>
                                        <div class="card_item"> <spring:message code="0000_endtime" />：{{card.jsonObj.endTime}} </div>
                                    </div>
                                    <img v-if="card.jsonObj.isComplete == <spring:message code='4000_39'/>" class="imgtag" src="/mainFrame/trainWeb/img/studyP_unfinished.svg" alt="">
                                    <img v-if="card.jsonObj.isComplete == <spring:message code='4000_38'/>" class="imgtag" src="/mainFrame/trainWeb/img/studyP_finised.svg" alt="">
                                    <img v-if="card.jsonObj.isComplete == <spring:message code='auto_2077'/>" class="imgtag" src="/mainFrame/trainWeb/img/studyP_ing.svg" alt="">
                                    <img v-if="card.jsonObj.isComplete == <spring:message code='auto_1775'/>" class="imgtag" src="/mainFrame/trainWeb/img/studyP_pending.svg" alt="">
                                    <img v-if="card.jsonObj.isComplete == <spring:message code='auto_1774'/>" class="imgtag" src="/mainFrame/trainWeb/img/studyP_failed.svg" alt="">

                                </div>
                                
                                
                            </div>
                        </el-col>
                    </el-row>
                    
                </el-collapse-item>

            </el-collapse>
            
        </div>
			
	</form>


<script type="text/javascript">
	var vueDom = null;
    var parentId = null

	$(function () {
        parentId = GetRequest()["id"];
		vueDom = new Vue({
			el: "#myStudyProDetail",
			data() {
				return { 
                    activeNames:['collapse0'],
                    info:{
                        workflows:[]
                    },
                    strokeWidth:8,
                };
            },
            mounted() {
                this.getInfo()
            },
			methods: {
                getInfo(){
                    let _this = this
                    ShowLoading() ;
                    PostRequest("/mainFrame/trainWeb/studyGroup/querySGroupInfo",function(res){
                        HidenLoading() ;
                        _this.info = res
                        _this.info.startTime = timeNumberToDate(res.startTime,true)
                        _this.info.endTime = timeNumberToDate(res.endTime,true)
                    },{"id":parentId})
                },
                intoTask(task,index){
                    console.log('task',task);
                    const {isClose:parentClose,isEnd:parentEnd,nostart:parentStart} = this.info
                    const {id,isclose,nostart:childStart,isEnd,paperId,parentId,memberid,isComplete} = task.jsonObj
                    const {name,type} = task

                    if(parentClose){
                        this.$message.warning(getLanguage('x_0625'))
                        return
                    }else if(parentEnd){
                        this.$message.warning(getLanguage('x_0626'))
                        return
                    }else if(parentStart){
                        this.$message.warning(getLanguage('x_0627'))
                        return
                    }
                   
                    if(isclose){
                        this.$message.warning(getLanguage('x_0628'))
                        return
                    }else if(isEnd){
                        this.$message.warning(getLanguage('x_0629'))
                        return
                    }else if(childStart){
                        this.$message.warning(getLanguage('x_0630'))
                        return
                    }
                    
                    if(index > 0 ){
                        let undo = false
                        let workflows = JSON.parse(JSON.stringify(this.info.workflows))
                        
                        workflows.map((el,_indey)=>{
                            if(_indey < index && el.isComplete !=='' + getLanguage('z_0056')){
                                undo = true
                                return
                            }
                        })

                        if(undo){
                            this.$message.warning(getLanguage('x_0631'));
                            return;
                        }
                    }

                    if(type == 0){
                        parent.AddItem("trainWeb/course/CourseDetail.jsp?id=" + id + "&back=trainWeb/myStudyProjectPage",
                            name, false
                        );
                    }else if(type ==1){
                        var routeid = guidGenerator();
                        parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="+id 
                            +"&paperId="+paperId
                            +"&routeid="+ routeid
                            +"&rootId="+id 
                            +"&back=trainWeb/myStudyProjectPage",
                            name,false
                        );
                    }else{
						if(isclose){
                            this.$message.warning(""+getLanguage('auto_2027'));
							return;
						}
						if(childStart) {
                            this.$message.warning(""+getLanguage('auto_725'));
							return;
						}
						if(isEnd) {
                            this.$message.warning(""+getLanguage('auto_726'));
						    return;
                        }
                        if(isComplete ==''+getLanguage('z_0056')){
                            this.$message.warning(""+getLanguage('auto_1756'));
						    return;
                        }
						parent.AddItem("trainWeb/class/questionnaireExam.jsp?id="+id +"&memid="+memberid +"&fromType=fromStudyGroup"+"&back=trainWeb/myStudyProjectPage",
							name,false
						);
                    }
                   
                }
            }
				
			
		});

	});
</script>
</body>

</html>