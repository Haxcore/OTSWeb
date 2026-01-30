<%@ page language="java" contentType="text/html; charset=utf-8"
    pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<style>
    .el-transfer-panel {
        width: 220px !important;
    }
</style>

<form>
    <link rel="stylesheet" href="/mainFrame/trainWeb/css/eui.css" />
    <script type="text/javascript" language="javascript" src="/mainFrame/trainWeb/css/eui.js"></script>


    <div id="selectcol" style="display:none">
            <div id="selectcolVueTemp" style="display: flex;justify-content: center;margin-top: 30px;">

                <el-transfer v-model="value" :data="allcol"  :titles="['<spring:message code='x_0719'/>', '<spring:message code='auto_1158'/>']" @change="handleChange"></el-transfer>
            </div>
    </div>
</form>


<script type="text/javascript" language="javascript">

var selectTableColumnDlgCallBack = null;
var g_OpenselecteTableColInner = false;
var g_OpenselecteTableColInner_param=null;
    
    function OpenselecteTableColumnInner(Callback, param,type) {

        g_OpenselecteTableColInner_param = param;
        selectTableColumnDlgCallBack = Callback;

        if (!g_OpenselecteTableColInner) {
            g_OpenselecteTableColInner = true;   

            selectColVue = new Vue({
				el: "#selectcolVueTemp",
				data() {
					return {
                        value:[],
                        allcol:[],
                        selected:[]
					}
				},
				methods: {
                    handleChange(value, direction, movedKeys) {
                        this.selected = value
                    },
                    clearData(){
                        this.value = []
                        this.allcol = []
                        this.selected = []
                    }
				},
			});
			
            $("#selectcol").dialog({
				autoOpen: false,
				width:800,
				height:500,
				title: getLanguage('x_0720'),
				modal: true,
				appendTo: "form",
				draggable: true,
				resizeable: true,
				buttons:[
					{
						text:"<spring:message code='0000_ok'/>",
						"class": "btn btn-primary btn-minier",
						click: function () {
							selectTableColumnDlgCallBack(selectColVue.selected)
							
                            $(this).dialog("close");
                            selectColVue.clearData()
						}
					},{
                        text:"<spring:message code='0000_cancle'/>",
						"class": "btn btn-default btn-minier",
						click: function () {
                            $(this).dialog("close");
                            selectColVue.clearData()

						}
                    }
				]  ,
				close: function () {
                    selectColVue.clearData()

				}
			});
        
        }

        let arr = []
        g_OpenselecteTableColInner_param?.map(el=>{
            arr.push(el.key)
        })
        if(type === 'courseMgr'){
            selectColVue.value = localStorage.getItem('courseTableShowColumn')?.split(',') || arr
        }else if(type === 'classMgr'){
            selectColVue.value = localStorage.getItem('classTableShowColumn')?.split(',') || arr
        }else if(type === 'examMgr'){
            selectColVue.value = localStorage.getItem('examTableShowColumn')?.split(',') || arr
        }
        selectColVue.allcol = g_OpenselecteTableColInner_param


        $("#selectcol").dialog('open')
    }




</script>


