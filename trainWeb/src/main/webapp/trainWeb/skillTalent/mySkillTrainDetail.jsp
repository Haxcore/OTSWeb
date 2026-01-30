<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="utf-8">
	<title>Insert title here</title>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
    <link rel="stylesheet" href="./index.css" type="text/css" />
<style>
    body{
        background: #f3f5f7 !important;
    }
</style>
</head>

<body>
	<form>
		<%@ include file="../../commonResource/jsp/head.jsp" %>
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>
        

		<div  id="mySkillTrainDetail">
            <div class="Detail_header">
                <div class="Detail_header_nav">
                    <h1 class="Detail_header_name">
                        {{infoDetail.name}}
                        <span style="color: red;font-size: 17px;line-height: 20px;">{{infoDetail.isclose ? "<spring:message code='auto_1997'/>" :''}}</span>
                    </h1>
                    <div class="Detail_header_num">
                        <!-- <span class="info"><spring:message code='auto_1667'/>：{{infoDetail.type}}</span> -->
                        <span class="info">{{infoDetail.startTime}}{{infoDetail.startTime && infoDetail.endTime ? '~' :''}}{{infoDetail.endTime}}</span>
                    </div>
                </div>
                
            </div>
            <div class="Detail_header_nav">
                <div class="Detail_profile">
                    <spring:message code='0000_5'/>：{{infoDetail.induction}}
                </div>
                <div class="Detail_profile">
                    <div v-for="(task,index) in infoDetail.taskList" :key="task.id" class="detail_item">
                        <div>
                            <div class="taskname">{{task.name}}</div>
                            <div class="tasktype">
                                <span style="padding-right: 40px;"><spring:message code='auto_1667'/>：{{task.type}}</span>
                                <span>{{task.startTime}}{{task.startTime && task.endTime ? '~' :''}}{{task.endTime}}</span>
                                
                            </div>
                        </div>
                        <div>
                            <el-tag type="info" v-if="task.isEnd"><spring:message code='auto_2115'/></el-tag>
                            <el-tag type="info" v-if="task.nostart"><spring:message code='auto_1202'/></el-tag>
                            <el-button type="primary" v-if="!task.isEnd && !task.nostart" plain @click="intoProject(task.id,task.name)"><spring:message code='x_0619'/></el-button>
                        </div>
                    </div>
                </div>
            </div>

            

        </div>


	</form>


<script type="text/javascript">

	var vueDom = null;
	var parentId = null;
    
	$(function () {

        parentId = GetRequest()["id"];
		vueDom = new Vue({
			el: "#mySkillTrainDetail",
			data() {
				return { 
                    infoDetail:{},
                };
            },
            mounted() {
                this.getDetail()
            },
			methods: {
               getDetail(){
                   let _this = this
                    PostRequest( "/mainFrame/trainWeb/cert/queryMyTalentTrainList?fromType=forDetail",
                        function (res) {
                            console.log('res',res);
                            if(res.records > 0){
                                _this.infoDetail = res.data[0];
                            }
                            
                    }, {  planid:parentId });
               },
               intoProject(id,name){
                let memid= localStorage.getItem('UserId')
                parent.AddItem("trainWeb/studyProject/myStudyProjectDetail.jsp?id=" + id + "&memid=" + memid + "&back=skillTalent/mySkillTrainDetail",
                    name, false
                );
               }
            }
				
			
		});

	});
</script>
</body>

</html>