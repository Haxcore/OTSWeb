<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>vue<spring:message code="auto_2346"/></title>
 <style>
   	html, body, form, #trainClassCenterPage,  #pagesWrap{
   		min-height: 100%;
   		overflow: hidden;
   		background-color: #ecf0f5;
   	}
   	.fd-wrap{
    	width: 100%;
	    padding-left: 12px;
	    overflow-x: hidden;
   	}
   	.entryDisable{
   		opacity: 0.5;
    }
    .list-card{
        margin-bottom: 20px;
        padding: 5px;
		transition: all 0.08s;

    }
    .list-card:hover{
		transform: scale(1.05);
        border-radius: 4px;
        box-shadow: 0 2px 12px 0 rgba(0,0,0,0.25);
    }
    .list-title{
        font-size: 16px;
        line-height: 26px;
        font-weight: 600;
        color: #000;
        margin-top: 7px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    .list-time{
        font-size: 14px;
        line-height: 23px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    .allin{
        color: #34bc41;
    }
    .twolayoutCom .two-layout-right{
        overflow-y: hidden;
    }
   </style>
</head>
<body>
	<form>
        <%@ include file="../../commonResource/jsp/head.jsp"%>
        <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" type="text/css" /> 
        <script type="text/javascript" src="/mainFrame/trainWeb/css/eui.js"></script>

        <div id="trainClassCenterPage">
            <div id="pagesWrap">
                <two-layout v-on:resize-func = "resize">
	                 <template  v-slot:left>
                        <div class="fd-wrap" style="height: 96%">
                            <div id="fd" class="diF" style="margin: 0px;flex-direction: column;height: 80%">	
	                            <legend style="padding-top: 10px;margin-bottom: 0px;"><spring:message code="auto_2475"/></legend>
	                            <div class="tree-container" style="overflow: auto; flex:1">
	                                <div id="PositionTree" style="margin-top: 10px; margin-left: 10px">
	                                </div>
	                            </div>
                            </div>
	                    </div>
	                 </template>
	                <template  v-slot:right> 
                        <div id="rightcontent" style="width: 100%;margin-top: 10px;   ">
                        	<div class="row-fluid diF" style="justify-content: space-between;">
                                <div style="display: flex;">
                                    
                                    <input-wrap>
                                        <template  v-slot:input-label >
                                            <span>  <spring:message code='auto_638' /></span>
                                        </template>
                                        <template  v-slot:input-info >
                                            <input type="text" v-model="code" id="filter_code" class="col-md-12 filter_cell" style="width: 300px"/>
                                        </template>
                                    </input-wrap>

                                    <input-wrap>
                                        <template  v-slot:input-label >
                                            <span><spring:message code="auto_2467"/></span>
                                        </template>
                                        <template  v-slot:input-info >
                                            <input type="text" v-model="courseName" id="filter_name" class="col-md-12 filter_cell" style="width: 300px"/>
                                        </template>
                                    </input-wrap>
                                </div>
                                
								
				                <div style="display: flex;align-items: center;">
			                        <button type='button' class="newBtn btn-search " id="query" @click="onSearch">
			                            <spring:message code="0000_query" />
			                        </button>
			                        <button type='button' class="newBtn btn-reset " id="clear">
			                            <spring:message code="0000_clear" />
                                    </button>
                                    <button type='button' class="newBtn btn-changeList" @click="changePanel"></button>
			                    </div>
				            </div>
                            <div id="tabs"  style="height:100%">
                                <ul v-show="ifshowList" v-infinite-scroll="load" class="tabList" style="overflow:auto;overflow-x: hidden; height:calc(100vh - 125px);">
                                    
                                    <el-row :gutter="20" v-if="showList.length>0">
                                        <el-col :span="3" v-for="(item,i) in showList" :key="item.id" >
                                            <div class="list-card" >
                                                <img :src="JSON.parse(item.cell[14]).imgUrl ? JSON.parse(item.cell[14]).imgUrl: '../../trainWeb/img/default.jpg'" width="100%" height="100" style="border-radius: 4px;" alt="">
                                                <div class="list-title">{{item.cell[3]}}</div>
                                                <div class="list-time"><spring:message code="4000_06"/>：{{item.cell[6]}}</div>
                                                <div class="list-time"><spring:message code="auto_2082"/>：{{item.cell[10]}}</div>
                                                <div class="list-time"><spring:message code="4000_02"/>：{{item.cell[8]}}</div>
                                                <div class="list-time" style="display: flex;"><spring:message code="z_0477"/>：
                                                    <span :class="[item.cell[13] ? 'allin' :'']">{{item.cell[13]==1 ? z_0408 : (item.cell[15]==1 ? applying : z_0409)}}</span>
                                                    <span v-if="!item.cell[13] && !item.cell[15] "  style="flex: 1;text-align: end;color: #0077be;">
                                                        <i class='glyphicon  glyphicon-plus ' style='cursor: pointer;padding:0 6px;' title="<spring:message code='auto_2245'/>"  v-on:click="apply(item.cell[0],item.cell[3],item.cell[2])"></i>
                                                    </span>
                                                </div>
                                            </div>
                                        </el-col>
                                    </el-row>
                                    <div  v-else style="display: flex;justify-content: center;margin-top: 50px;">
                                        <div>
                                            <img src="/mainFrame/commonResource/images/kong.svg" alt="">
                                            <div style="text-align: center; font-size: 16px;"><spring:message code='x_0438'/></div>
                                        </div>
                                        
                                    </div>
                                    
                                </ul>
	                            <div id="info_basic2" style="width: 100%;" v-show="!ifshowList">
	                                <table id="grid-table"></table>
	                                <div id="grid-pager"></div>
	                            </div>
	                        </div>
	                    </div>
	                </template>
                </two-layou>
            </div>
            <div id="applyDlg" style="display:none">
                <table style="width:100%">
                    <tr>
                        <td><spring:message code="3000_78"/></td>
                        <td>
                            <input type ="text" id="applyDlg_name" readonly />
                            <input type ="hidden" id="applyDlg_id" />
                        </td>
                    </tr>
                    <tr>
                        <td><spring:message code="4000_44"/></td>
                        <td>
                            <textarea  style="width:100%" rows="5" id="applyDlg_remark"></textarea>
                        </td>
                    </tr>
                </table>
            </div>
        </div>
	</form>
	<script type="text/javascript">
		var trainClassCenterPageVue;
		function apply(target){
            console.error('apply',target);
		    var id = $(target).attr("rowid");
		    if($("#grid-table").jqGrid('getRowData', id)["hasin"] && $("#grid-table").jqGrid('getRowData', id)["hasin"] !== "false"){
        		OpenMsgDlg(""+getLanguage("auto_2476")+"")
        		return;
            }
            
            if($("#grid-table").jqGrid('getRowData', id)["hasapply"] && $("#grid-table").jqGrid('getRowData', id)["hasapply"] !== "false"){
        		OpenMsgDlg(getLanguage('x_0439'))
        		return;
            } 

		    openApplyAddTrainClassDlg({
                "actionStartId": $(target).attr("wfid") ,   
                "mode": 0, 
                "tableid": null, 
                "tabletype": "ApplyAddTrainClass", 
                "initdata": {
                    "ApplyClassEmployee": getEmployeeName(),
                    "ApplyClassEmployeeid":getEmployeeId(),
                    "ApplyClass":  $("#grid-table").jqGrid('getRowData', id)["name"],
                    "ApplyClassid":id
                },
                "callback":reloadjqgrid

            });
            return;
		}
        // 初始化表格的内容
        function initTable() {
            $("#grid-table").jqGrid({
                url : '/mainFrame/trainWeb/queryTrainClass?selecttype=forcenter',
                datatype : 'local',
                mtype : 'post',
                height : getClientHeight() - 160,
                width : $(".two-layout-right").width() - 30,
                postData : {
                    "querycolumn" : JSON.stringify([ 'id','code','wfid',
                            'name', 'remark','goal', 'state', 'typeid', 'type',  'isopen','isopentext',
                            'creater', 'creatertime', 'hasin','hasapply',
                            'oper' ]),
                    "idcolumn" : "id"
                },
                colNames : [ 
                    'ID','<spring:message code="auto_638" />',
                    'wfid',
                    ''+getLanguage('auto_2467')+'',
                    ''+getLanguage('4000_44')+'',
                    //''+getLanguage('auto_2084')+'',
                    ''+getLanguage('0000_5')+'',
                    '<spring:message code="4000_06"/>',
                    ''+getLanguage('0000_root')+'ID',
                    '<spring:message code="4000_02"/>',
                    ''+getLanguage('auto_2082')+'', 
                    ''+getLanguage('auto_2082')+'',
                    '<spring:message code="4000_04"/>',
                    '<spring:message code="4000_05"/>',
                    ''+getLanguage('auto_2246')+'',
                    'hasapply',
                    '<spring:message code="4000_07"/>' 
                ],
                colModel : [
                    {
                        name: 'id', width : 60, editable : true,hidden:true
                    }, {
                        name : 'code', width : 60, classes: "tomit",
                    },
                    {
                        name : 'wfid', hidden:true,width : 100
                    },
                    {
                        name : 'name', width : 100, classes: "tomit",
                    },
                    {
                        name : 'remark',  width : 100, classes: "tomit",
                    },
                    {
                        name : 'goal', width : 100, classes: "tomit",
                    },
                    {
                        name : 'state', width : 100
                    },
                    {
                        name : 'typeid', width : 100, hidden: true
                    },
                    {
                        name : 'type', width : 100
                    },
                    {
                        name:'isopen', width:100, hidden:true 
                    }, 
                    { 
                        name:'isopentext',width:100	 
                    },
                    {
                        name : 'creater',width : 100
                    },
                    {
                        name : 'creatertime', width : 150
                    },
                    {
                        name : 'hasin', width : 150, hidden: true
                    },
                    {
                        name : 'hasapply', width : 150, hidden: true
                    },
                    {
                        name : 'oper',
                        width : 100,
                        formatter : function(cellvalue, options, rowObject) {
                            var hasin = rowObject[13] || false;
                            var hasapply = rowObject[14] || false;
                            var disabelClass = hasin  || hasapply ? "entryDisable" : ""; 

                            var descText= hasin ? getLanguage("z_0408"): (hasapply ? getLanguage("applying") :getLanguage("auto_2247"));

                            var Fun = "onclick=apply(this)";
                            return	'<div class="btn-group" >' 
                                + "<button  wfid='"+rowObject[2]
                                +"' type='button' class='btn btn-primary btn-sm " + disabelClass +"'  " 
                                + Fun 
                                + " rowid= '" 
                                + options.rowId 
                                + "' >"+descText+"</button>"
                            +"</div>";
                        }
                    }  
                ],
                viewrecords : true,
                rowNum : 30,
                rowList : [ 30, 50, 100 ],
                pager : $("#grid-pager"),
                    sortname: "creatertime",
                    sortorder: "desc",
                    
                multiselect : true,
                loadComplete : function() {
                    var table = this;
                    setTimeout(function() {
                        updatePagerIcons(table);
                    }, 0);
                }
            });
           
			$("#grid-table").jqGrid(
                'navGrid',
                "#grid-pager",
                { //navbar options
                    edit : false,
                    editicon : 'ace-icon fa fa-pencil blue',
                    add : false,
                    addicon : 'ace-icon fa fa-plus-circle purple',
                    search : false,
                    editfunc : function() {
                            
                    },
                    addfunc : function() {
                            
                    },
                    del : false,
                    delfunc : function() {
                            
                    },
                    delicon : 'ace-icon fa fa-trash-o red',
                    refresh : true,
                    refreshicon : 'ace-icon fa fa-refresh green'
                }
            );
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			reloadjqgrid();;
        }
        // 加载班级分类的树结构
        function initTree() {
            $("#PositionTree").jstree(
                {
                    "json_data":{
                    "ajax": {
                        "type" : "post",
                        "url": "/mainFrame/trainWeb/queryTypeTree",
                        "dataType": "json",
                        "data": {   "rootid": "1" ,"token":sGet("token")}
                    }
                },
                "themes": {
                    "theme": "apple"
                },
                "plugins": ["themes", "json_data", "ui"]
            }).bind("select_node.jstree", function (node) {
            	var id = $("#PositionTree").jstree("get_selected").data("id");
                trainClassCenterPageVue.treeId = id;
                trainClassCenterPageVue.onSearch();
            	// reloadjqgrid();
            }).bind("load_node.jstree", function (e, data) { 
                data.inst.open_all(-1); 
            });
        }
		function reloadjqgrid() {
			var param = {
					"type" : $("#filter_type").val(),
					"name" : $("#filter_name").val(),
					"code":$("#filter_code").val(),
					"state":$("#filter_state").val(),
					"typeid": trainClassCenterPageVue.treeId
				};
				$('#grid-table').jqGrid("clearGridData");
				$("#grid-table").jqGrid('appendPostData', param);
				$("#grid-table").jqGrid('setGridParam', {
					datatype : 'json'
				}).trigger('reloadGrid');
		}
		// 增加iframeResizeLoad事件， resize的时候调用
		function iframeResizeLoad() {
			$("#grid-table").setGridWidth($(".two-layout-right").width() - 30)
			setJqgridWidthAutoAttr("grid-table", "grid-pager");
			$(".ui-jqgrid-hbox table").css("width", "100%")
		}
		$(function() {
			trainClassCenterPageVue = new Vue({
                el: "#pagesWrap",
                data: function() {
                    return {
                        treeId: "",
                        ifshowList:true,
                        showList:[],
                        total:0,
                        pageIndex:1,
                        pageSize:24,
                        code:'',
                        courseName:'',
                        z_0408: getLanguage('z_0408'),
                        applying: getLanguage('applying'),
                        z_0409: getLanguage('z_0409')
                    }
                },
                created() {
                    this.getListData()
                },
                methods: {
                    getListData(){
                        let _this = this
                        var postParm={
                            src: "/mainFrame/trainWeb/queryTrainClass?selecttype=forcenter",
                            data:{"querycolumn": JSON.stringify(["id","code","wfid","name","remark","goal","state","typeid","type","isopen","isopentext","creater","creatertime","hasin","oper","hasapply"]),
                                "idcolumn": "id",
                                "page":_this.pageIndex,
                                "rows":_this.pageSize,
                                "code":_this.code,
                                "name":_this.courseName,
                                "sidx": "creatertime",
                                "typeid":_this.treeId,
                                "sord": "desc"} ,
                            callback:function(data) {
                                if (data && data.rows) {
                                    _this.showList =  _this.showList.concat(data.rows)                                 
                                    _this.total =data.records
                                }
                                return;
                            },
                        };
                        PostRequestPlugin(postParm)
                    },
                    changePanel(){
                        this.ifshowList = !this.ifshowList
                        this.onSearch()
                    },
                    onSearch(){
                        if(this.ifshowList){
                            this.pageIndex=1
                            this.showList=[]
                            this.getListData()
                        }else{
                            reloadjqgrid()
                        }
                    },
                    load(){
                        this.pageIndex++
                        this.getListData()
                    },
                    resize() {
                        setTimeout(function() {
                        	iframeResizeLoad();
                        }, 0)
                    },
                    apply(id,name,wfid){
                       var that =this;

                       openApplyAddTrainClassDlg({
                            "actionStartId": wfid ,   
                            "mode": 0, 
                            "tableid": null, 
                            "tabletype": "ApplyAddTrainClass", 
                            "initdata": {
                                "ApplyClassEmployee": getEmployeeName(),
                                "ApplyClassEmployeeid":getEmployeeId(),
                                "ApplyClass": name,
                                "ApplyClassid":id
                            },
                            "callback":that.onSearch

                        });
                    }
                }
            })
			// $("#query").click(function() {
			// 	 reloadjqgrid();
			// 	return false;
			// });
			$("#clear").click(function() {
				$(".filter_cell").val("");
                $("#filter_state").val("-1");
                trainClassCenterPageVue.code=''
                trainClassCenterPageVue.courseName=''
                trainClassCenterPageVue.onSearch()
				return false;
			});	 
            initTable();
            initTree();
		});
	</script>
</body>
</html>
