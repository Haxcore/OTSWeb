<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title><spring:message code="auto_1996"/></title>
<style>
	.detailWrap .el-button{
		width: auto;
	}
	.card-rate-dis{
		display:flex;
		flex-direction: row;
		box-shadow: -1px 2px 7px 1px hsla(210,1%,49%,.1);
		border-radius: 10px;
		padding: 10px 20px;
	}
	.rate-content-show{
		display: flex;
		flex-direction: row;
	}

	.row-title-display{
		flex:1;
		padding-top: 4px;
	}

	.row-rate-display{
		flex:1;
		/* padding: 2px 0; */
	}
	.el-rate__icon{
		font-size: 24px !important;
	}
	.aside-avatar{
		width: 50px;
		height: 50px;
		border-color: #4d5559;
		border-radius: 50%;
		margin-left: 5px;
	}
</style>
</head>
<body>

<form>
	<%@ include file="../../commonResource/jsp/head.jsp"%>
	<link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" />
	<script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>


	<template id="classcommentoveralltemplete">
		<div>
	
			<div  class="like-edit" style="padding: 0px;display: flex;justify-content: space-between;align-items: center;">
				<div v-if="!canedit" style="padding: 5px;display: flex; flex-direction: column;">
					<div style="padding: 5px 0;display: flex;align-items: center;margin-bottom: 10px;">
						<div class="el-col el-col-2" style="width: 40px;">
							<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar" style="width:30px;height: 30px;"></a>
						</div>
						<div style="float: left;padding: 7px 10px 0 10px;">
							 <span style="font-weight: bold;font-size: medium;">{{commentdata.creater}}</span>
						</div>
						<div style="float:left;font-size: small;padding:7px 10px 0 100px;">
							<spring:message code="auto_2108" />:
							<span style="font-weight: bold;font-size: medium;">{{commentdata.createtime}}</span>
						</div>
					</div>
					<div style="display: flex;flex-direction: column;">
					
						<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
							<span style="font-weight: bold;font-size: medium;padding-top: 4px;"><spring:message code='x_0646'/>:</span>
							 <span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="commentdata.avgOverRate" disabled :show-score="true" allow-half></el-rate></span>
						</div>
	
						<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
							<span style=" font-size: medium;padding-top: 4px;"><spring:message code='x_0647'/>:</span>
							 <span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="commentdata.avgTaskConentItems" disabled :show-score="true" allow-half></el-rate></span>
						</div>
	
						<div style="flex: 1; padding: 5px 0;display: flex;flex-direction: row;">
							<span style=" font-size: medium;padding-top: 4px;"><spring:message code="z_0336"/>:</span>
							 <span class="row-rate-display" style=" padding-left: 10px;" ><el-rate v-model="commentdata.avgManageRate" disabled :show-score="true" allow-half></el-rate></span>
						</div>
					</div>
				</div>
	
				<div v-if="!canedit && commentdata.editable" >
					<el-button round v-on:click="deleteComment(commentdata.id)">
						<span> <spring:message code="3000_44"/> </span>
					</el-button>
				</div>
	
			</div>
	
			<div v-if="canedit || commentdata.showDetail !== undefined &&  !commentdata.showDetail">
				<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
			
					<div style="padding: 5px 0;">
						<span style="font-weight: bold;font-size: 17px;"><spring:message code='x_0648'/></span>
						<span v-if="canedit">
							<el-button icon="el-icon-plus" size="mini" class="el_btn_add"
								v-on:click="addClassTaskEvu"><spring:message code="3000_43"/></el-button>
						</span>
						<span v-else role="slider" class="el-rate score-rate">
							<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2103"/>: </span>
							<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{commentdata.avgTaskConentItems}}</span>
						</span>
					</div>
					<div v-if="commentdata && commentdata.taskConentItems">
						<div v-for="(item, i) in commentdata.taskConentItems" :key="item.id" class="card-rate-dis" style="box-shadow: none;">
							<div style="flex:1">
								<div style="padding: 0 10px 20px 0;width:auto;">
									<span class="score-name"><spring:message code="auto_2071"/><span class="red">*</span>：<span v-if="!canedit">{{item.taskName}}
										</span></span>
									<div v-if="canedit" role="slider" class="el-rate score-rate">
			
			
										<el-select v-model="item.taskid" clearable placeholder="<spring:message code='auto_626'/>">
											<el-option v-for="(_e ,index) in taskList" :key="index"
												:label="_e.name" :value="_e.taskId" :disabled="disabledTaskChoose(_e)">
												<span style="color:#8492a6;font-size: 13px;">{{_e.name}}</span>
											</el-option>
										</el-select>
			
			
									</div>
									<span v-if="item.error && !item.taskid" style="color:#F00">{{item.error }}</span>
								</div>
								<div style="display: flex; flex-direction: column;">
									<div class="rate-content-show">
			
										<div class="score-name row-title-display"><spring:message code='x_0649'/></div>
										<div role="slider" class="row-rate-display">
											<el-rate v-model="item.necessityRate" :disabled="!canedit" allow-half></el-rate>
										</div>
									</div>
									<div class="rate-content-show">
										<div class="score-name row-title-display"><spring:message code="z_0295"/></div>
										<div role="slider" class="row-rate-display">
											<el-rate v-model="item.pertinenceRate" :disabled="!canedit" allow-half></el-rate>
										</div>
									</div>
									<div class="rate-content-show">
										<div class="score-name row-title-display"><spring:message code="z_0296"/></div>
										<div role="slider" class="row-rate-display">
											<el-rate v-model="item.processRate" :disabled="!canedit" allow-half></el-rate>
										</div>
									</div>
								</div>
							</div>
							<div style="padding-top:33.5px">
								<span v-if="canedit">
									<el-button type="primary" class="el_btn_del" icon="el-icon-delete" size="mini"
									 plain v-on:click="delClassTaskEvu(item.id)"><spring:message code="3000_44"/>
									</el-button>
								</span>
								<span v-else>
									<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2144"/> </span>
									<span
										style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{item.avgTaskContentRate}}</span>
								</span>
							</div>
			
						</div>
					</div>
				</div>
			
				<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
					<div>
						<span style="font-weight: bold;font-size: 17px;padding: 5px 0;"><spring:message code='x_0650'/></span>
					
						<span v-if="!canedit" role="slider" class="el-rate score-rate">
							<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2103"/>: </span>
							<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{commentdata.avgManageRate}}</span>
						</span>
					
					</div>
			
					<div style="display:flex;flex-direction: row;border-radius: 10px;padding: 10px 20px;">
						<div style="display: flex; flex-direction: column; flex:1;">
							<div class="rate-content-show">
			
								<div class="score-name row-title-display"><spring:message code='x_0651'/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.arrangeRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
							<div class="rate-content-show">
								<div class="score-name row-title-display"><spring:message code="z_0304"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.serviceRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
							<div class="rate-content-show">
								<div class="score-name row-title-display"><spring:message code="z_0305"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.materialsRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
			
							<div class="rate-content-show">
								<div class="score-name row-title-display"><spring:message code="z_0306"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.siteFacilityRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
			
							<div class="rate-content-show">
			
								<div class="score-name row-title-display"><spring:message code="z_0307"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.teachOrganizationRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
							<div class="rate-content-show">
								<div class="score-name row-title-display"><spring:message code="z_0308"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.helpfulnessRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
							<div class="rate-content-show">
								<div class="score-name row-title-display"><spring:message code="z_0309"/></div>
								<div  role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.strictRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
			
							<div class="rate-content-show">
			
								<div class="score-name row-title-display"><spring:message code="z_0310"/></div>
								<div role="slider" class="row-rate-display">
									<el-rate v-model="commentdata.recommendabilityRate" :disabled="!canedit" allow-half></el-rate>
								</div>
							</div>
						</div>
	
						<div >
							<span v-if="!canedit">
								<span style="padding-left: 100px;font-size: medium;"><spring:message code="auto_2144"/> </span>
								<span style=" padding-left: 10px;color: gold; font-weight: bold;font-size: 18px;">{{commentdata.avgManageRate}}</span>
							</span>
						
						</div>
			
					</div>
				</div>
			
				<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
					<div style="font-weight: bold;font-size: 17px;padding: 5px 0;">
						<spring:message code='x_0652'/>?
					</div>
					<div class="el-row"
						style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: row;">
						<div class="el-col el-col-2" style="padding-left: 20px; padding-right: 10px;width: 80px;">
							<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar"></a>
						</div>
						<div class="el-col el-col-22" style="padding-left: 10px; padding-right: 20px;flex: 1;">
							<div class="el-textarea el-input--medium">
								<textarea autocomplete="off" :disabled="!canedit" placeholder="<spring:message code='x_0653'/>" maxlength="500"
									class="el-textarea__inner" id="postTextarea_content" v-model="commentdata.impressionContent"
									style="min-height: 110px; height: 110px;"></textarea>
							</div>
						</div>
					</div>
				</div>
			
				<div class="el-row" style="margin-left: -10px; margin-right: -10px; min-height: 20px; padding: 10px;">
					<div style="font-weight: bold;font-size: 17px;padding: 5px 0;">
						<spring:message code='x_0654'/>？
					</div>
					<div class="el-row"
						style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: row;">
						<div class="el-col el-col-2" style="padding-left: 20px; padding-right: 10px;width: 80px;">
							<a href="javascript:void(0)"><img alt="" src="../img/people.png" class="aside-avatar"></a>
						</div>
						<div class="el-col el-col-22" style="padding-left: 10px; padding-right: 20px;flex: 1;">
							<div  class="el-textarea el-input--medium">
								<textarea :disabled="!canedit" autocomplete="off" placeholder="<spring:message code='z_0321'/>" maxlength="300" 
									v-model="commentdata.suggestionsContent" class="el-textarea__inner" id="postTextarea_content"
									style="min-height: 110px; height: 110px;"></textarea>
							</div>
						</div>
					</div>
				</div>
			
				<div style="margin-left: -10px; margin-right: -10px; margin-top: 10px;display: flex;flex-direction: column;">
			
			
					<div class="el-col">
			
						<div v-if="canedit" class="like-edit" style="padding: 0px; position: relative; float: right;">
							<el-button round v-on:click="postComment" style="padding: 0;">
								<spring:message code="auto_2146" />
							</el-button>
						</div>
					</div>
				</div>
			</div>
	
			<div v-if="!canedit" style="text-align: center;">
				<el-button  v-if="commentdata.showDetail == undefined ||  commentdata.showDetail" v-on:click="changeShow"> <spring:message code="z_0322" /> </el-button>
				<el-button  v-else v-on:click="changeShow"> <spring:message code="z_0323" /> </el-button>
				</el-button>
			</div>
		</div>
	</template>
</form>

<script type="text/javascript">
	
	
Vue.component('classoverallcomment', {
    template : $('#classcommentoveralltemplete').html(),
    props : {
        comments : {},
        canedit:true, 
    },
    data(){
        return{
            commentdata:{
				taskConentItems:[],//班级任务
                "items": [],
                "arrangeRate": 0,
                "serviceRate": 0,
                "materialsRate": 0,
                "siteFacilityRate": 0,
                "teachOrganizationRate": 0,
                "helpfulnessRate": 0,
                "strictRate": 0,
                "recommendabilityRate": 0,
                "impressionContent": "",
                "suggestionsContent": "",
			},
			taskList:[],
        }
	},
	watch:{
		comments(newVal, oldVal){
			if(newVal && oldVal && newVal !== oldVal){
				this.commentdata = newVal;
			}
		},
	},
    mounted() {
		this.commentdata = {...this.comments}
		if(this.canedit){
			this.taskList = [...this.commentdata.items]
		}
    },
    methods: {
        changeShow: function (e) {
            if(this.commentdata.showDetail === undefined ){
                Vue.set(this.commentdata, "showDetail", false); 
                }else if(this.commentdata.showDetail ){
                Vue.set(this.commentdata, "showDetail", false); 
                }else{
                Vue.set(this.commentdata, "showDetail", true); 
                }
                
        },


        addClassTaskEvu: function (evt) {
            if (IsNull(this.commentdata.taskConentItems)) {
                Vue.set(this.commentdata, "taskConentItems", []); //初始化[]
            }

            this.commentdata.taskConentItems.push({
                "id": guidGenerator(),
                "taskid": "",
                "necessityRate": 0,
                "pertinenceRate": 0,
                "processRate": 0,
            });


        },
        disabledTaskChoose: function (item) {

            for (var i = 0; i < this.commentdata.taskConentItems.length; i++) {
                if (this.commentdata.taskConentItems[i].taskid == item.taskId) {
                    return true;
                }
            }
            return false;

        },
		
		postComment:function(){

            var hasError=false;
            var hasSameTask=false;


            if(this.commentdata ){

                if (this.commentdata.taskConentItems) {
                    for (var i = 0; i < this.commentdata.taskConentItems.length; i++) {
						
                        if (!this.commentdata.taskConentItems[i].id) {
                            this.commentdata.taskConentItems.splice(i, 1, { ...this.commentdata.taskConentItems[i], error: getLanguage("auto_700") });//更新数据
                            hasError = true;
						}
                    }
                }
			}
			
			this.commentdata.items = []

            if(hasError){
                OpenMsgDlg(getLanguage("auto_1453"));
                return;
			}							
			
            var that=this;
            var param = {
                        "classid":this.commentdata.classId,
                        "userOverallComment":JSON.stringify(this.commentdata),
                    };
			var url="/mainFrame/trainWeb/trainClass/postClassOverallComment"; 	 	 
			PostRequest(url,function(data) {
                        
				if(data["result"]=="Failed"){
					OpenMsgDlg(data["param"]);
					return;
				}else{
					that.commentdata = {
						...data,
						taskConentItems:[],
						// "items": [],
						"arrangeRate": 0,
						"serviceRate": 0,
						"materialsRate": 0,
						"siteFacilityRate": 0,
						"teachOrganizationRate": 0,
						"helpfulnessRate": 0,
						"strictRate": 0,
						"recommendabilityRate": 0,
						"impressionContent": "",
						"suggestionsContent": "",
					}																
					reloadPage();																																			 
					OpenMsgDlg(getLanguage("auto_2152"));
				}
			}, param);
                    
        },
            

        delClassTaskEvu: function (rowId) {
            var itemLength = this.commentdata.taskConentItems.length;

            if (itemLength > 0) {
                for (var i = itemLength - 1; i >= 0; i--) {
                    if (this.commentdata.taskConentItems[i]["id"] == rowId) {
                        this.commentdata.taskConentItems.splice(i, 1);
                        break;
                    }
                }
            }


        },
        
        deleteComment: function (id) {

			deleteClassComment(id)
        }
    }

});

</script>
</body>
</html>
