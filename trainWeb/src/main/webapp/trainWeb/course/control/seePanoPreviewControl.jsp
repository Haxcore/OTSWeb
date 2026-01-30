<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>

<script type="text/javascript" src="/mainFrame/commonResource/js/element-ui/locale/en.js"></script>
<div id="previewFromPano">
    <div id="previewElement">
        <div class="scorll" style="width: 100%;margin-bottom: 20px;">
            <el-carousel height="270px">
                <el-carousel-item v-for="item in logoShowUrlArr" :key="item.key">
                    <img  :src="'/mainFrame/Resource'+item.url"  alt="" width="100%" height="100%">
                </el-carousel-item>
            </el-carousel>
        </div>
    </div>
</div>
<script type="text/javascript" language="javascript">
    var langStr = getLangCode();
    if(langStr === "EN"){
        ELEMENT.locale(ELEMENT.lang.en);
    }
    var OTSTrainCallBack = null;
    var previewPanoVue = new Vue({
        el: "#previewElement",
        data:function(){
            return{
                logoShowUrlArr: []
            }
        },
        methods: {
            initImage(param){
                let me = this
                PostRequest("/mainFrame/trainPano/panoPractice/checkPanoPractice", function (data) {
                    me.logoShowUrlArr = []
                    JSON.parse(data?.data?.panoScenes).forEach((item, index)=>{
                        let obj = {"key": 'p'+index,"url":item.imgServerPath}
                        me.logoShowUrlArr.push(obj)
                    })
                }, {
                    id:  param.id
                });
            }
        },
    })
    function OpenPreviewImageDlgInner(callBack, param) {
        previewPanoVue.initImage(param)
        $("#previewFromPano").dialog({
            autoOpen : false,
            width : 600,
            title : ""+getLanguage("auto_803")+"", 
            modal : true,
            appendTo : "form",
            draggable : true,
            resizeable : false,
            buttons : [],
            close : function() {
                
            },
            loadComplete : function(e) { 
            }	
        });
        $("#previewFromPano").dialog("open")
        return false;
    }
    
</script>
