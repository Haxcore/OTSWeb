/**
 * 
 */
/*function IsNull(str) {
	if (typeof (str) == 'undefined' || str == null || str == "" || str == "&nbsp;" ||  str == "undefined") {
		return true;
	}
	return false;
}*/
// 通用的配置项
var CONFIG = {
	"cachePageNum": 9, // 缓存的界面数量
}

function formatDataEx(data, mask) {

    var d = data;

    var zeroize = function (value, length) {

        if (!length) length = 2;

        value = String(value);

        for (var i = 0, zeros = ''; i < (length - value.length); i++) {

            zeros += '0';

        }

        return zeros + value;

    };

    return mask.replace(/"[^"]*"|'[^']*'|\b(?:d{1,4}|m{1,4}|yy(?:yy)?|([hHMstT])\1?|[lLZ])\b/g, function ($0) {

        switch ($0) {

            case 'd': return d.getDate();

            case 'dd': return zeroize(d.getDate());

            case 'ddd': return ['Sun', 'Mon', 'Tue', 'Wed', 'Thr', 'Fri', 'Sat'][d.getDay()];

            case 'dddd': return ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'][d.getDay()];

            case 'M': return d.getMonth() + 1;

            case 'MM': return zeroize(d.getMonth() + 1);

            case 'MMM': return ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'][d.getMonth()];

            case 'MMMM': return ['January', 'February', 'March', 'April', 'May', 'June', 'July', 'August', 'September', 'October', 'November', 'December'][d.getMonth()];

            case 'yy': return String(d.getFullYear()).substr(2);

            case 'yyyy': return d.getFullYear();

            case 'h': return d.getHours() % 12 || 12;

            case 'hh': return zeroize(d.getHours() % 12 || 12);

            case 'H': return d.getHours();

            case 'HH': return zeroize(d.getHours());

            case 'm': return d.getMinutes();

            case 'mm': return zeroize(d.getMinutes());

            case 's': return d.getSeconds();

            case 'ss': return zeroize(d.getSeconds());

            case 'l': return zeroize(d.getMilliseconds(), 3);

            case 'L': var m = d.getMilliseconds();

                if (m > 99) m = Math.round(m / 10);

                return zeroize(m);

            case 'tt': return d.getHours() < 12 ? 'am' : 'pm';

            case 'TT': return d.getHours() < 12 ? 'AM' : 'PM';

            case 'Z': return d.toUTCString().match(/[A-Z]+$/);



            default: return $0.substr(1, $0.length - 2);

        }

    });

};
function setSelectIndexByIndex(id, index) {
    if (IsNull(id)) {
        return;
    }

    var obj = document.getElementById(id);
    if (IsNull(obj)) {
        return;
    }
    //console.log(id);
    //console.log(obj.options);
    if (index >= 0 &&
        obj.options.length > index) {
        obj.selectedIndex = index;
        $(obj).attr("selected", "selected");

    }

    
}
function getSelectValue(id) {
    var obj = document.getElementById(id);
    var index = obj.selectedIndex;
    if (index < 0) {
        return "";
    }
    return obj.options[index].value;
}

function getSelectText(id) {
    var obj = document.getElementById(id);
    var index = obj.selectedIndex;
    if (index < 0) {
        return "";
    }
    return obj.options[index].text;
}

function setSelectIndexByValue(id, value) {

    var obj = document.getElementById(id);
    if (obj.options == null) {
        return;
    }

    for (var i = 0; i < obj.options.length; ++i) {

        if (typeof (value) == 'undefined') {
            obj.selectedIndex = 0;
            return;
        }
        if (obj.options[i].value == value) {
            obj.selectedIndex = i;
                         return;
        }
    }



}

function getSelectTextByValue(id, value) {

    var obj = document.getElementById(id);
    if (obj.options == null) {
        return;
    }
    for (var i = 0; i < obj.options.length; ++i) {

        if (obj.options[i].value == value) {
            return obj.options[i].innerText;  
        }
    }
    


}
function setSelectIndexByText(id, value) {

    var obj = document.getElementById(id);
    if (obj.options == null) {
        return;
    }
    for (var i = 0; i < obj.options.length; ++i) {

        if (obj.options[i].innerText == value) {
            obj.selectedIndex = i;
            return;
        }
    }
     }

function loopQueryResult(param, callback)
{
	
	}
// 校验输入文字长度为
function checkTextLen(max){
	$.validator.addMethod("checklength", function (value, element) {
		if (value.length <= max) {
			return true;
		}
	},getLanguage("z_0694")+max+getLanguage("z_0695"));
}

// 校验输入文字长度为
function checkTextIsEmpty(){
	$.validator.addMethod("checkEmpty", function (value, element) {

		if ( value.trim().length !== 0) {
			return true;
		}
	},getLanguage("z_0696"));
}

function tologin() {
  
	 
 
	if (window.location.href != top.location.href) {
		window.parent.tologin ( );
		return;
	} 
	
        var wind = null;
        if (parent != null) {
            wind = parent.window;
        }
        else {
            wind = window;
		}
		sRemove("token");
		sessionStorage.removeItem('helpNum')
        wind.location.href = "/mainFrame/login";
     
}

var defaultRequestTime=5;
/**默认参数 src必填
 * @param param
 * @returns
 */
function PostRequestPlugin(param) {
	var defaultParams = {
		requestTime: 0, 
		processDataP: true,
		contentTypeP: "application/x-www-form-urlencoded; charset=UTF-8",
		needshowloading: true,
		async:true,
		dataType:"json"
	}
	param = {...defaultParams, ...param};
	PostRequest(param.src,param.callback,param.data,param.needshowloading,param.requestTime,param.processData,param.contentType,param.async,param.dataType,param.errorCallBack)
	
}

function SendRequestPlugin(param) {
	var defaultParams = {
		requestTime: 0, 
		processDataP: true,
		contentTypeP: "application/x-www-form-urlencoded; charset=UTF-8",
		needshowloading: true,
		async:false,
		dataType:"json"
	}
	param = {...defaultParams, ...param};
	SendRequest(param.src,param.callback,param.data,param.needshowloading,param.requestTime,param.processData,param.contentType,param.async,param.dataType)
	
}

function hasRight(code)
{
	var ret = true;
	  SendRequest( "/mainFrame/authorityWeb/hasRight" , function(data){
		  ret = (data == 1 ) ;
		  }, {"code":code,"fromPage":true},true)  ;
	 
	  return ret;
}

function hasCloudRight(code,id)
{
	var ret = true;
		SendRequest( "/mainFrame/authorityWeb/hasCloudRight" , function(data){
			ret = (data == 1 ) ;
			}, {"code":code,"fromPage":true,"id":id},true)  ;
		
		return ret;
}

var maxRetries = 3;//最大重连次数

function PostRequest(src, callback, param,needshowloading,requestTime,processDataP,contentTypeP,asyncP,dataTypeP,errorCallBack,retryCount=0) {
	/*-
	 * if (g_runmode== g_runInPhone) { $.ajax({ type: "get", url: g_serverurl +
	 * src, dataType: "jsonp", jsonp: "callback", data: param, cache: false,
	 * async: true, success: function (msg) {
	 * 
	 * callback(msg); }, error: function (e) {
	 * 
	 * tologin(); } });
	 * 
	 * 
	 *  } else
	 */
	var processData1=IsNull(processDataP)? true:processDataP;// jQuery不要去处理发送的数据

	var contentType1= IsNull(contentTypeP)? 'application/x-www-form-urlencoded; charset=UTF-8':false;         

	if (IsNull(param)) {
		param = {};
	}
	if(IsNull(requestTime)){
		requestTime=0;
	}
	if(IsNull(asyncP)){
		asyncP=true;
	}
	if(IsNull(dataTypeP)){
		dataTypeP="json";
	}
	var need = true;
	if(!IsNull(needshowloading)){
		if(!needshowloading ){
			need = false;
		}
	}
	if (sGet("token") != null) {
		param["token"] = sGet("token");
	}
	else {

	}
	if (need) {
		ShowLoading();
	}
	{
		$.ajax({
			url : src,
			type : "post",
			data : param,
			dataType : dataTypeP,
			success : function(data) {
			 
				if(need)
				{
						HidenLoading();
				}
				//存在错误码,递归调用知道到达重试次数
				if(!IsNull(data.result__code)){
					HidenLoading();
					if(data.result__code=="601"||data.result__code=="602"){
						if(requestTime<=defaultRequestTime){
							requestTime++;
							PostRequest(src, callback, param,needshowloading,requestTime);
						}else{
							if(need)
							{
								HidenLoading();
							}
							OpenMsgDlg(data.message);
						}
					}else if(data.result__code=="701"){



						if( retryCount < maxRetries){
							setTimeout(() => {
								PostRequest(src, callback, param,needshowloading,requestTime,processDataP,contentTypeP,asyncP,dataTypeP,errorCallBack,retryCount+1);
							}, 2*1000);

							return;
						}else{
							console.error("request error, src is ",src);
							if(errorCallBack){
								errorCallBack();
							}
							// 376315 【web】见附件，打开网址，存在空白提示框，几秒后自动关闭回到登录页面
							if(!IsNull(getLanguage("y_0210")) ){
								OpenMsgDlg(getLanguage("y_0210"),function (params) {
									tologin();
		
								},{autoClose:true,seconds:3})
							}else{
								checkVersion(()=>{
									OpenMsgDlg(getLanguage("y_0210"),function (params) {
										tologin();
			
									},{autoClose:true,seconds:3})
								})
							}

							return;
						}
						

					}else{
						//重新发送次数到达上限
						OpenMsgDlg(data.message);

						if(errorCallBack){
							errorCallBack();
						}

					}
				}else if( data.error =="701"){

					
					if( retryCount < maxRetries){
						setTimeout(() => {
							PostRequest(src, callback, param,needshowloading,requestTime,processDataP,contentTypeP,asyncP,dataTypeP,errorCallBack,retryCount+1);
						}, 2*1000);

						return;
					}else{

						if( src !== '/mainFrame/trainWeb/Course/autoAddMember' && sessionStorage.getItem("hsgySingle_pass") === "1"){
							return;
						}

						if(errorCallBack){
							errorCallBack();
						}
						// 376315 【web】见附件，打开网址，存在空白提示框，几秒后自动关闭回到登录页面
						if(!IsNull(getLanguage("y_0210")) ){
							OpenMsgDlg(getLanguage("y_0210"),function (params) {
								tologin();

							},{autoClose:true,seconds:3})
						}else{
							checkVersion(()=>{
								OpenMsgDlg(getLanguage("y_0210"),function (params) {
									tologin();
		
								},{autoClose:true,seconds:3})
							})
						}
						return;
				}

				}else{
					
					callback(data);
				}	  
			},
			cache : false,
			processData: processData1,                // jQuery不要去处理发送的数据
			contentType: contentType1,                // jQuery不要去设置Content-Type请求头
			async : asyncP,
			error : function(e) {

				//调用离线服务，如果失败直接返回
				if(src.indexOf("127.0.0.1:12581")>-1){
					callback()
					return;
				}
				if(need)
				{
					HidenLoading();
				}
				if(errorCallBack){
					errorCallBack();
				}

				if(e.status === 0){
					if( retryCount < maxRetries){
						setTimeout(() => {
							PostRequest(src, callback, param,needshowloading,requestTime,processDataP,contentTypeP,asyncP,dataTypeP,errorCallBack,retryCount+1);
						}, 2*1000);

						return;
					}else{
						console.error("ajax error status is 0, not send or network error");
						return;
					}
				}
				
				tologin();
			}
		});
	}
}
function guidGenerator() {
	var s4 = function() {
		return (((1 + Math.random()) * 0x10000) | 0).toString(16).substring(1);
	}
	return (s4() + s4() + s4() + s4() + s4() + s4() + s4() + s4());
}
function SendRequest(  src, callback, param,needshowloading) {
	 
	
	
	if (IsNull(param)) {
		param = {};
	}
	if(sGet("token") != null)
		{ 
	param[  "token"]=sGet("token");
	
		}
	var need = true;
	if(!IsNull(needshowloading))
		{
			if(!needshowloading )
				{
				need = false;
				}
		}
	
	if(need)
		{
		ShowLoading();
		}
	{
		$.ajax({
			url : src,
			type : "post",
			data : param,
			cache : false,
			async : false,
			
			dataType : "json",
			success : function(data) {
			 
				
				if(need)
				{
				 
					
						HidenLoading();
						 
				}
				
				
				
				
				callback(data);
				
				
				
					  
			},
			 
			error : function(e) {
				if(need)
				{
				 
						HidenLoading() ;
						 
				}
				tologin();
			}
		});
	}
	
	
	
}
 

 

function updateActive(target, title, param) {
	$(".contentframe").hide();
	
	$("#" + target).show();
	$("#" + target).attr("src",$("#" + target).attr("src"));
	
	resizectrl();
	setTime("");
	setTitle(title);
	
}
function resizeGirdHeight(id) { 
	if (typeof (id) == 'undefined') {
		return;
	}
  var topSize =$(".ui-jqgrid-bdiv", "#gview_" + id).offset() &&  $(".ui-jqgrid-bdiv", "#gview_" + id).offset().top ? $(".ui-jqgrid-bdiv", "#gview_" + id).offset().top : 0;
	$(".ui-jqgrid-bdiv", "#gview_" + id).css(
			"height",
			getClientHeight()
					- topSize
					- $(".main-header").height() - 60);
	return getClientHeight();
}

function resizeFrameGirdHeight(id) {  
	if (typeof (id) == 'undefined') {
		return;
	}
 
	$(".ui-jqgrid-bdiv", "#gview_" + id).css(
			"height",
			document.body.clientHeight
					- $(".ui-jqgrid-bdiv", "#gview_" + id).offset().top)
					;
	
}


function resizeGirdHeight(id, height) {
	if (typeof (id) == 'undefined') {
		return;
	}
	if (typeof (height) == 'undefined') {
		height = 60;
	}
	var ClientHeight = getClientHeight();
	if(IsNull(window.parent.getContentHeight)) {
		ClientHeight  = window.parent.getContentHeight();
	 }
	  var topSize =$(".ui-jqgrid-bdiv", "#gview_" + id).offset() &&  $(".ui-jqgrid-bdiv", "#gview_" + id).offset().top ? $(".ui-jqgrid-bdiv", "#gview_" + id).offset().top : 0;
	$(".ui-jqgrid-bdiv", "#gview_" + id).css(
			"height",
			ClientHeight
					- topSize
					- $(".main-header").height() - height);
	 
}

function setOTime(data){
	if (window.location.href == top.location.href) {
		return setTimeInner(data);
	}
	return (window.parent.setOTime(data));
}

function setTime(data) {
	
	var location=window.location.href;
	if(location.indexOf("trainWeb/course/taskDetail.jsp?courseid") == -1){//当前页面不是课程的任务页面，则不能调用时间，设置data为""
		data="";
	}
	return setOTime(data);
}

//设置顶级title
function setTopTitle(data){
	if (window.location.href == top.location.href) {
		return setTitle(data);
	}
	return (window.parent.setTopTitle(data));
}

//获取顶级title
function getTopTitle(){
	if (window.location.href == top.location.href) {
		return getTitle();
	}
	return (window.parent.getTopTitle());
}

function getClientHeight() {
	if (window.location.href == top.location.href) {
		return document.body.clientHeight;
	}
	return (window.parent.getContentHeight());
	// return document.documentElement.clientHeight;
}
function setJqgridWidthAutoAttr(id, navid, rate) {
	if (typeof rate == 'undefined') {
		rate = "100%"
	}
	$("#gbox_" + id).css("width", rate);
	$("#gview_" + id).css("width", rate);
	$(".ui-jqgrid-sdiv", "#gview_" + id).css("width", rate);
	$("#t_" + id).css("width", rate);
	$(".ui-jqgrid-hdiv", "#gview_" + id).css("width", rate);
	$(".ui-jqgrid-bdiv", "#gview_" + id).css("width", rate);
	$("#" + navid).css("width", rate);
}
function getClientHeight() {
	if (window.location.href == top.location.href) {//top.location.href获取主页的地址
		return document.body.clientHeight;
	}
	return (window.parent.getContentHeight());
	// return document.documentElement.clientHeight;
}
function getIframeHeight() {
	return document.body.clientHeight;
}
function getIframeWidth() {
	return $(document.body).width()
}
function getClientWidth() {
	// if (window.parent == null) {
	if (window.location.href == top.location.href) {
		return getContentWidth();
	}
	return (window.parent.getContentWidth());
	// return document.documentElement.clientWidth;
}
function getContentWidth() {
	return $(document.body).width();// - $(".ui-layout-center").offset().left -
									// 10;
}//
function getContentHeight() { // $("#workcenter").offset().top
	// 相对于html的上偏移（不指定其余元素高度，偏移量会变化）+新建的标题栏高度
	if(window.location.href === top.location.href){
		return $(document.body).height() - $("#workcenter",top.document).offset().top - $("#footer-tools").height() - 38;// -
		// $(".main-footer").outerHeight();
	}else{
		return $(document.body).height() - 124;
	}
	
}
function getIndexPageHeight() {
	if(window.location.href === top.location.href){
		return $(document.body).height() - $("#indexPage",top.document).offset().top - $("#footer-tools").height() - 38;// -
	}else{
		return $(document.body).height() - 124;
	}
	
}
function resizectrl() {
	$(".contentframe").each(
			function(index, value) {
				$(value).attr("height", (getIndexPageHeight()) + "px");
			});
	// $("#contentloadding").height(/*$(".ui-layout-west").innerHeight()*/getContentHeight()-30);
	// $("#accordion").height(/*$(".ui-layout-west").innerHeight()*/getContentHeight());
	// $("#menucontent").height($("#accordion").innerHeight() -
	// $("#MenuInfoDiv").outerHeight());
}
function hasTasbs(target) {
	if(target.indexOf('addItem')>-1 || target.indexOf('panoSet')>-1 || target.indexOf('panoTrain')>-1  || target.indexOf('myTrain')>-1 || target.indexOf('trainCenter')>-1 || target.indexOf('preview')>-1 || target.indexOf('seeTrain')>-1){
		$("#"+target).remove()
		return false
	}
	var bexist = false;
	var $frame = $("iframe[id='" + target + "']");
	return $frame.length > 0;
}

function AddItem(target,title, clear,param/*{cache: 0:1, stopChange:提示信息}*/, cb,needReload=false,) {
	console.log('AddItem',target,title, clear,param);
	if (window.location.href != top.location.href) {//top.location.href获取主页的地址
		return parent.AddItem(target,title, clear,param)
	}
	// beforeRoutercallback = param?.beforeRoutercallback || function(){}
	cb = cb || function() {};
	if(target === "/mainFrame/workCenter"){
		 $(".clearLocal").css("display",  "block")
	}else{
		 $(".clearLocal").css("display",  "none")
	}
	
	setTime("");
	var old = target;
	var id = null;
	id=target.substring(target.lastIndexOf('/')+1)
	if(target.indexOf(".")>=0){
		id = id.split(".")[0];
	}
	if (id.indexOf("/") >= 0) {
		id = id.substring(id.indexOf("/") + 1);
	}
	if (target.indexOf("?") >= 0) {
		id += target.split("?")[1].replace("=", "_");
	}
	id = id.replace(/\//g, "_"); 
	id=id.replace(/&/g, "_");
	id=id.replace(/=/g,"_");
	var change = true;
	var bnote = false;
	var iframeDom =  $("iframe.contentframe[stopChange]");
	function outPano(query){
        console.log('离开学习');
        // if(!query?.param?.taskid){
        if(!IsNull(iframeDom.eq(0).attr("cache")) && iframeDom.eq(0).attr("cache") == "0"){		            	
            iframeDom.eq(0).attr("src","javascript:false"); //设置页面javascript无效
            iframeDom.eq(0).attr('src', 'about:blank');    	    
            try{ //清除iframe缓存
                var iframe = iframeDom.eq(0).prop('contentWindow');  	    
                iframe.document.write(''); 
                iframe.document.clear(); 
            }catch(e){    	
            }    		 
            iframeDom.eq(0).remove(); 
        }
        confirmBack();
            return;
        // }
        // let param = {
        //     taskid: query?.param?.taskid,
		// 	useTime: query?.param?.useTime
        // }
		// PostRequestPlugin({
		// 	src: "/mainFrame/trainWeb/Course/synCoursePanoTask",
		// 	needshowloading: true,
		// 	data:param,
		// 	callback: function(data){
        //         if(data.param.hasOvered && data.param.needSign){
        //             OpenSignDlg(function (signUrl) {

        //                 var param = {
        //                     "signUrl": signUrl,
        //                     "answerid": data.param.answerId
        //                 };
                        
        //                 PostRequest("/mainFrame/trainWeb/Course/signCourseTask", function (res) {
        //                     if (res["result"] == "success") {
        //                         OpenMsgDlg(getLanguage("z_0277"));
        //                     } else {
        //                         OpenMsgDlg(getLanguage("z_0278"));
        //                     }
        //                 }, param);
		// 				if(!IsNull(iframeDom.eq(0).attr("cache")) && iframeDom.eq(0).attr("cache") == "0"){		            	
		// 					iframeDom.eq(0).attr("src","javascript:false"); //设置页面javascript无效
		// 					iframeDom.eq(0).attr('src', 'about:blank');    	    
		// 					try{ //清除iframe缓存
		// 						var iframe = iframeDom.eq(0).prop('contentWindow');  	    
		// 						iframe.document.write(''); 
		// 						iframe.document.clear(); 
		// 					}catch(e){    	
		// 					}    		 
		// 					iframeDom.eq(0).remove(); 
		// 				}
		// 				confirmBack();
        //             }, function(){
		// 				if(!IsNull(iframeDom.eq(0).attr("cache")) && iframeDom.eq(0).attr("cache") == "0"){		            	
		// 					iframeDom.eq(0).attr("src","javascript:false"); //设置页面javascript无效
		// 					iframeDom.eq(0).attr('src', 'about:blank');    	    
		// 					try{ //清除iframe缓存
		// 						var iframe = iframeDom.eq(0).prop('contentWindow');  	    
		// 						iframe.document.write(''); 
		// 						iframe.document.clear(); 
		// 					}catch(e){    	
		// 					}    		 
		// 					iframeDom.eq(0).remove(); 
		// 				}
		// 				confirmBack();
		// 			}, { title: data.param.name });
        //         }else{
		// 			if(!IsNull(iframeDom.eq(0).attr("cache")) && iframeDom.eq(0).attr("cache") == "0"){		            	
		// 				iframeDom.eq(0).attr("src","javascript:false"); //设置页面javascript无效
		// 				iframeDom.eq(0).attr('src', 'about:blank');    	    
		// 				try{ //清除iframe缓存
		// 					var iframe = iframeDom.eq(0).prop('contentWindow');  	    
		// 					iframe.document.write(''); 
		// 					iframe.document.clear(); 
		// 				}catch(e){    	
		// 				}    		 
		// 				iframeDom.eq(0).remove(); 
		// 			}
		// 			confirmBack();
		// 		}
		// 	}
		// });
	}
	 async function confirmBack() {
		
			if(!IsNull(param)){
				if(!IsNull(param["poplast"])){
					g_Route.splice(g_Route.length- parseInt( param["poplast"]),parseInt( param["poplast"]));
					delete param["poplast"];
				}
			} 
			if(needReload){
				deleteElement(id);
			}
			addRoutePath({"url":target,"title":title, "param": param},   clear);
			if (hasTasbs(id)) {
				updateActive(id,title,old);
				$("#"+id)[0].contentWindow.removeEventListener("keydown", refreshKeyDown)
				$("#"+id)[0].contentWindow.addEventListener("keydown", refreshKeyDown, false)
				cb(true);
				return true;
			}
			var otherAttr = "";
			// 查找所有的iframe
			var cacheIframeArr = $(".contentframePage").not("#mainFrame_workCenter");
			// 	超出范围了
			if(cacheIframeArr.length >= CONFIG.cachePageNum){
				cacheIframeArr.eq(0).remove();
			}
			if(!IsNull(param)){
				if(!IsNull(param["cache"])){
					otherAttr = " cache = "+param["cache"];
				}
				if(!IsNull(param["stopChange"])){
					otherAttr += " stopChange = '"+param["stopChange"]+"'";
				}
			}
			var $newiframe = $('<iframe '+otherAttr+' class="contentframe contentframePage" allowtransparency="true"  style="margin:0px;padding-bottom:0px;display:none" scrolling="auto"  width="100%" height="100%"  frameborder="0" src="' + target + '" id="' + id + '" > </iframe>');
			$newiframe[0].onload = function() {
				$newiframe[0].contentWindow.removeEventListener("keydown", refreshKeyDown);
				$newiframe[0].contentWindow.addEventListener("keydown", refreshKeyDown, false);
			}
			$newiframe.appendTo("#workcenter");
		
			updateActive(id,title,old);
			cb(true);
	 }
	 // 存在含有提示的iframe.退出提示
	 if(iframeDom.length > 0 && !bnote && !IsNull(iframeDom.eq(0).attr("stopChange"))){
		 bnote = true;
		 debugger
		 if(IsNull(param)||IsNull(param["check"])){		 
			 OpenConfirmDlg(iframeDom.eq(0).attr("stopChange"), function(data) {
				 if(typeof(data) == 'string' &&data == g_cancle){//取消
					 change = false;
					 cb(false);
				 }else{
					let ownRouter = ''
					ownRouter = JSON.parse(JSON.stringify(g_Route[g_Route.length-1]))
					if(ownRouter && ownRouter.url.indexOf('trainPractice/index.html#/pano')>-1 && ownRouter.title == getLanguage("h_scenarioDetail")){
						let panoId = ownRouter.url.split('/')[4]
						if(window.localStorage.getItem("trainDetail"+panoId)){
							let time = new Date().getTime() - Number(window.localStorage.getItem("trainDetail"+panoId))
							ownRouter.param.useTime = Math.floor(time/1000)
							window.localStorage.removeItem("trainDetail"+panoId)
						}
						outPano(ownRouter)
					}else{
						if(!IsNull(iframeDom.eq(0).attr("cache")) && iframeDom.eq(0).attr("cache") == "0"){		            	
							iframeDom.eq(0).attr("src","javascript:false"); //设置页面javascript无效
							iframeDom.eq(0).attr('src', 'about:blank');    	    
							try{ //清除iframe缓存
								var iframe = iframeDom.eq(0).prop('contentWindow');  	    
								iframe.document.write(''); 
								iframe.document.clear(); 
							}catch(e){    	
							}    		 
							iframeDom.eq(0).remove(); 
						}
						confirmBack();
					}
					
					
					
				 }
						
			 }, {}, true)
		 }else{
			confirmBack();
		 }
		
		 
	 }else{
		 confirmBack();
	 }
}

function updateActionIcons(table) {
	/**
	 * var replacement = { 'ui-ace-icon fa fa-pencil' : 'ace-icon fa fa-pencil
	 * blue', 'ui-ace-icon fa fa-trash-o' : 'ace-icon fa fa-trash-o red',
	 * 'ui-icon-disk' : 'ace-icon fa fa-check green', 'ui-icon-cancel' :
	 * 'ace-icon fa fa-times red' }; $(table).find('.ui-pg-div
	 * span.ui-icon').each(function(){ var icon = $(this); var $class =
	 * $.trim(icon.attr('class').replace('ui-icon', '')); if($class in
	 * replacement) icon.attr('class', 'ui-icon '+replacement[$class]); })
	 */
}
// replace icons with FontAwesome icons like above
function updatePagerIcons(table) {
	var replacement = {
		'ui-icon-seek-first' : 'ace-icon fa fa-angle-double-left bigger-140',
		'ui-icon-seek-prev' : 'ace-icon fa fa-angle-left bigger-140',
		'ui-icon-seek-next' : 'ace-icon fa fa-angle-right bigger-140',
		'ui-icon-seek-end' : 'ace-icon fa fa-angle-double-right bigger-140'
	};
	$('.ui-pg-table:not(.navtable) > tbody > tr > .ui-pg-button > .ui-icon')
			.each(function() {
				var icon = $(this);
				var $class = $.trim(icon.attr('class').replace('ui-icon', ''));
				if ($class in replacement)
					icon.attr('class', 'ui-icon ' + replacement[$class]);
			})
}
// 底部状态栏会出现不居中的情景
function resizeTabelPageStyle(tablePagerId){
	$("#"+tablePagerId+"_left").css("width", "auto");
}
function updateActionIcons(table) {
	/**
	 * var replacement = { 'ui-ace-icon fa fa-pencil' : 'ace-icon fa fa-pencil
	 * blue', 'ui-ace-icon fa fa-trash-o' : 'ace-icon fa fa-trash-o red',
	 * 'ui-icon-disk' : 'ace-icon fa fa-check green', 'ui-icon-cancel' :
	 * 'ace-icon fa fa-times red' }; $(table).find('.ui-pg-div
	 * span.ui-icon').each(function(){ var icon = $(this); var $class =
	 * $.trim(icon.attr('class').replace('ui-icon', '')); if($class in
	 * replacement) icon.attr('class', 'ui-icon '+replacement[$class]); })
	 */
}
function enableTooltips(table) {
	$('.navtable .ui-pg-button').tooltip({
		container : 'body'
	});
	$(table).find('.ui-pg-div').tooltip({
		container : 'body'
	});
}
var g_add = getLanguage("0000_title_add");//"添加";
var g_edit = getLanguage("0000_title_edit");//"编辑";
var g_copy =getLanguage("auto_699");// "复制";
 
function OpenSelecteDep(callback ) {
	if (window.location.href != top.location.href) {
		window.parent.OpenSelecteDep ( callback);
		return;
	}

	if (typeof (OpenSelecteDepInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectDepartment.jsp",
				function(ret) {
					
					$("<div id='OpenSelecteDepInner'></div>").appendTo($("form")[0]);
					$("#OpenSelecteDepInner").html(ret);
					console.log('ret.OpenSelecteDepInner',ret.OpenSelecteDepInner);
					OpenSelecteDepInner(callback );
				});
	} else {
		OpenSelecteDepInner(callback );
	}
}

function OpenSelecteMulDep(callback,param ) {

	if (window.location.href != top.location.href) {
		window.parent.OpenSelecteMulDep ( callback,param);
		return;
	}
	
	if (typeof (OpenSelecteMulDepInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectMulDepartment.jsp",
				function(ret) {
					$("<div id='OpenSelecteMulDepInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteMulDepInner").html(ret);
					OpenSelecteMulDepInner(callback ,param);
				});
	} else {
		OpenSelecteMulDepInner(callback,param );
	}
}

function OpenSelecteMulCompanys(callback,param ) {

	if (window.location.href != top.location.href) {
		window.parent.OpenSelecteMulCompanys ( callback,param);
		return;
	}
	
	if (typeof (OpenSelecteMulCmpInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectMulCompany.jsp",
				function(ret) {
					$("<div id='OpenSelecteMulCmpInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteMulCmpInner").html(ret);
					OpenSelecteMulCmpInner(callback ,param);
				});
	} else {
		OpenSelecteMulCmpInner(callback,param );
	}
}

function OpenSelecteMulVisitorCompany(callback,param ) {
	if (window.location.href != top.location.href) {
		window.parent.OpenSelecteMulVisitorCompany ( callback,param);
		return;
	}
	
	if (typeof (OpenSelecteMulVisitorCompanyInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectMulVisitorCompany.jsp",
				function(ret) {
					$("<div id='OpenSelecteMulVisitorCompanyInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteMulVisitorCompanyInner").html(ret);
					OpenSelecteMulVisitorCompanyInner(callback,param);
				});
	} else {
		OpenSelecteMulVisitorCompanyInner(callback,param);
	}
}

//人才库多选
function OpenSelecteMulTalent(callback,param ) {
	if (typeof (OpenSelecteMulTalentInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectMulTalentPool.jsp",
				function(ret) {
					$("<div id='OpenSelecteMulTalentInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteMulTalentInner").html(ret);
					OpenSelecteMulTalentInner(callback,param );
				});
	} else {
		OpenSelecteMulTalentInner(callback,param );
	}
}

function OpenselectCommonTree (callback,param) {
	if (typeof (OpenselectCommonTreeInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/selectCommonTree.jsp",
				function(ret) {
					$("<div id='OpenselectCommonTreeInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenselectCommonTreeInner").html(ret);
					OpenselectCommonTreeInner(callback,param);
				});
	} else {
		OpenselectCommonTreeInner(callback,param);
	}
}

function OpenselectMulCommonTree (callback,param) {
	if (typeof (OpenselectMulCommonTreeInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/selectMulCommonTree.jsp",
				function(ret) {
					$("<div id='OpenselectMulCommonTreeInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenselectMulCommonTreeInner").html(ret);
					OpenselectMulCommonTreeInner(callback,param);
				});
	} else {
		OpenselectMulCommonTreeInner(callback,param);
	}
}
function OpenSelectProcessTypeLevel(callback, param) {
	
	if (typeof (OpenSelectProcessTypeLevelInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/SelectLectureLevelMgr.jsp",
				function(ret) {
					$("<div id='OpenSelectProcessTypeLevelInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelectProcessTypeLevelInner").html(ret);
					OpenSelectProcessTypeLevelInner(callback,param);
				});
	} else {
		OpenSelectProcessTypeLevelInner(callback,param);
	}
}



function OpenselecteOTSNode(callback, param) {
	if (typeof (OpenselecteOTSNodeInner) == 'undefined') {
		$.get("/mainFrame/otsWeb/userControl/selectOtsNode.jsp", function(ret) {
			$("<div id='OpenselecteOTSNodeInner'></div>").appendTo($("form")[0]);
			$("#OpenselecteOTSNodeInner").html(ret);
			OpenselecteOTSNodeInner(callback, param);
		});
	} else {
		OpenselecteOTSNodeInner(callback, param);
	}
}
function OpenselecteCloudTrain(callback, param) {
	if (typeof (OpenselecteCloudTrainInner) == 'undefined') {
		$.get("/mainFrame/remoteLoginWeb/userControl/selectCloudTrain.jsp",
				function(ret) {
					$("<div id='OpenselecteCloudTrainInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenselecteCloudTrainInner").html(ret);
					OpenselecteCloudTrainInner(callback, param);
				});
	} else {
		OpenselecteCloudTrainInner(callback, param);
	}
}
function OpenselecteFactoryManage(callback, param) {
	if (typeof (OpenselecteFactoryManageInner) == 'undefined') {
		$.get("/mainFrame/remoteLoginWeb/userControl/selectFactoryManage.jsp",
				function(ret) {
					$("<div id='OpenselecteFactoryManageInner'></div>")
							.appendTo($("form")[0]);
					$("#OpenselecteFactoryManageInner").html(ret);
					OpenselecteFactoryManageInner(callback, param);
				});
	} else {
		OpenselecteFactoryManageInner(callback, param);
	}
}
function IsNull(str) {
	if(typeof (str) == 'boolean'){
		return false;
	}
	if (typeof (str) == 'undefined' || str == null || str == "" || str == "&nbsp;"  ||  str == "undefined") {
		return true;
	}
	return false;
}

function OpenselecteOTSProject(callback, param) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteOTSProject ( callback,param);
		return;
	}
	if (typeof (OpenselectOTSProjectInner) == 'undefined') {
		$.get("/mainFrame/otsWeb/userControl/selectOTSProject.jsp", function(
				ret) {
			$("<div id='OpenselectOTSProjectNodeInner'></div>").appendTo($("form")[0]);
			$("#OpenselectOTSProjectNodeInner").html(ret);
			OpenselecteOTSProjectInner(callback, param);
		});
	} else {
		OpenselecteOTSProjectInner(callback, param);
	}
}
function OpenMsgDlg(msg, callback, param) {
	
 
	if (window.location.href != top.location.href) {
		window.parent.OpenMsgDlg (msg,callback, param);
		return;
	} 
	
	
	if (typeof (OpenMsgDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/mssagebox.jsp",
				function(ret) {
					$("<div id='OpenMsgDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenMsgDlgInner").html(ret);
					OpenMsgDlgInner(msg, callback, param);
				});
	} else {
		OpenMsgDlgInner(msg, callback, param);
	}
}


function openrefAnswer (callBack,param,model)
 {
	if (window.location.href != top.location.href) {
		window.parent.openrefAnswer (callBack,param,model);
		return;
	} 
	
	
	if (typeof (openrefAnswerInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/refAnswerUserControl.jsp",
				function(ret) {
					$("<div id='openrefAnswerInner'></div>").appendTo($("form")[0]);
					$("#openrefAnswerInner").html(ret);
					openrefAnswerInner(callBack,param,model);
				});
	} else {
		openrefAnswerInner(callBack,param,model);
	}
 }

function openCompletionOptionSetting(params, callBack) {
	if (window.location.href != top.location.href) {
		window.parent.openrefAnswer (callBack,param,model);
		return;
	} 
	if (typeof (openCompletionOptionSettingInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/CompletionOptionSetting.jsp",
			function(ret) {
				$("<div id='openCompletionOptionSettingInner'></div>").appendTo($("form")[0]);
				$("#openCompletionOptionSettingInner").html(ret);
				openCompletionOptionSettingInner(params, callBack);
			});
	} else {
		openCompletionOptionSettingInner(params, callBack);
	}
}


/** 弹出填空题设置的弹窗 
 * 三种类型： 填空spaces ， 列表 list ， 复选框 check；
 */
 function OpenSpacesSet(callback, params){
	 if (window.location.href != top.location.href) {
		 window.parent.OpenSpacesSet(callback, params);
		 return;
	 }
	 if(typeof (OpenSpaceSetInner) == "undefined"){
		 $.get("/mainFrame/commonResource/jsp/usercontrol/SpaceSetBox.jsp",
			function(ret) {
				$("<div id='OpenSpacesSetInner'></div>").appendTo($("form")[0]);
				$("#OpenSpacesSetInner").html(ret);
				OpenSpaceSetInner(callback, params);
			}
		 );
	 }else{
		 OpenSpaceSetInner(callback, params);
	 }
 }

 /** 弹出重置分数的弹框
  *  
  * */
function OpenEditSpacesScore(params, callback){
//	 if(window.location.href != top.location.href){
//		 window.parent.OpenEditSpacesScore(params, callback);
//	 }
	 if(typeof (OpenEditSpacesScoreInner) === "undefined"){
		 $.get("/mainFrame/commonResource/jsp/usercontrol/EditSpacesScore.jsp",
			function(ret) {
				$("<div id='OpenEditSpacesScoreInner'></div>").appendTo($("form")[0]);
				$("#OpenEditSpacesScoreInner").html(ret);
				OpenEditSpacesScoreInner(params, callback);
			}
		 );
	 }else{
		 OpenEditSpacesScoreInner(params, callback)
	 }
}

/**
 * flag 标识是否是互斥弹窗。如果是互斥弹窗，则统一在最外层的html弹出
 */
function OpenConfirmDlg(msg, callback, param, flag) {
	if (window.location.href != top.location.href && flag) {
		window.parent.OpenConfirmDlg (msg,callback , param, flag);
		return;
	} 
	if (typeof (OpenConfirmDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/mssagebox.jsp",
				function(ret) {
					$("<div id='OpenMsgDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenMsgDlgInner").html(ret);
					OpenConfirmDlgInner(msg, callback, param);
				});
	} else {
		OpenConfirmDlgInner(msg, callback, param);
	}
}

function OpenBigMsgDlg(msg, callback, option) {
	if (window.location.href != top.location.href) {
		window.parent.OpenBigMsgDlg (msg,callback , option);
		return;
	} 
	if (typeof (OpenBigMsgDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/mssagebox.jsp",
				function(ret) {
					$("<div id='OpenMsgDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenMsgDlgInner").html(ret);
					OpenBigMsgDlgInner(msg, callback, option);
				});
	} else {
		OpenBigMsgDlgInner(msg, callback, option);
	}
}

function OpenWorkWaitingMsgDlg(msg, callback) {
	if (window.location.href != top.location.href) {
		window.parent.OpenWorkWaitingMsgDlg (msg,callback);
		return;
	} 
	if (typeof (OpenWorkWaitingMsgDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/waitingMsgDlg.jsp",
				function(ret) {
					$("<div id='OpenWorkWaitingMsgDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenWorkWaitingMsgDlgInner").html(ret);
					OpenWorkWaitingMsgDlgInner(msg, callback);
				});
	} else {
		OpenWorkWaitingMsgDlgInner(msg, callback);
	}
}

function OpenStudyWaitingMsgDlg(msg, callback) {
	if (window.location.href != top.location.href) {
		window.parent.OpenStudyWaitingMsgDlg (msg,callback);
		return;
	} 
	if (typeof (OpenWorkWaitingMsgDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/jsp/usercontrol/waitingMsgDlg.jsp",
				function(ret) {
					$("<div id='OpenWorkWaitingMsgDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenWorkWaitingMsgDlgInner").html(ret);
					OpenStudyWaitingMsgDlgInner(msg, callback);
				});
	} else {
		OpenStudyWaitingMsgDlgInner(msg, callback);
	}
}


function OpenselecteOTSSubject(callback, param) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteOTSSubject ( callback,param);
		return;
	}
	if (typeof (OpenselecteOTSSubjectInner) == 'undefined') {
		$.get("/mainFrame/otsWeb/userControl/selectOTSSubject.jsp",
				function(ret) {
					$("<div id='OpenselectOTSSubjectInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenselectOTSSubjectInner").html(ret);
					OpenselectOTSSubjectInner(callback, param);
				});
	} else {
		OpenselectOTSSubjectInner(callback, param);
	}
}


//获取url参数  

/*
var Request = new Object(); 
Request = GetRequest(); 
var 参数1,参数2,参数3,参数N; 
参数1 = Request['参数1']; 
参数2 = Request['参数2']; 
参数3 = Request['参数3']; 
参数N = Request['参数N']; 

*/

function GetRequest(search) {
    var url = search || location.search; //获取url中"?"符后的字串 
    var theRequest = new Object();
    if (url.indexOf("?") != -1) {
        var str = url.substr(1);
        strs = str.split("&");
        for (var i = 0; i < strs.length; i++) {
            theRequest[strs[i].split("=")[0]] = unescape(strs[i].split("=")[1]);
        }
    }
    return theRequest;
}
//中文参数乱码
function GetRequestDecode() {
    var url = location.search; //获取url中"?"符后的字串 
    var theRequest = new Object();
    if (url.indexOf("?") != -1) {
        var str = url.substr(1);
        strs = str.split("&");
        for (var i = 0; i < strs.length; i++) {
            theRequest[strs[i].split("=")[0]] = decodeURIComponent(strs[i].split("=")[1]);
        }
    }
    return theRequest;
}
 

function trim(value,option,rowObject)
{  
	 
 	 var tempvalue =  beautySub($("<span>"+value+"</span>").html(), 20);
 	 
 	tempvalue = (tempvalue.replace("\r\n", "  "));
 	 
 	
 return	$("<span  value='"+ value +"' ></span>").html(tempvalue).html();
}
function trimvalue (elem, operation, value) {
	  if (operation == "get") {

	        var data = $(elem).find("span").attr("value"); 		                            	       
	        return data;


	    }
} 
/* * 
用途：js中字符串超长作固定长度加省略号（...）处理
参数说明：
   str:需要进行处理的字符串，可含汉字
   len:需要显示多少个汉字，两个英文字母相当于一个汉字。
*/
function beautySub(str, len) {
   var reg = /[\u4e00-\u9fa5]/g,    //专业匹配中文
       slice = str.substring(0, len),
       chineseCharNum = (~~(slice.match(reg) && slice.match(reg).length)),
       realen = slice.length*2 - chineseCharNum;
   return str.substr(0, realen) + (realen < str.length ? "..." : "");
}


 
function OpenSingleQuestionDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenSingleQuestionDlg (callBack,param);
		return;
	} 
 
	if (typeof (OpenSingleQuestionDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/singleQuestion.jsp",
				function(ret) {
					$("<div id='OpenSingleQuestionDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenSingleQuestionDlgInner").html(ret);
					OpenSingleQuestionDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		OpenSingleQuestionDlgInner(callBack,param);
	}
}

function OpenFillQuestionDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenFillQuestionDlg (callBack,param);
		return;
	} 
	
	
	if (typeof (OpenFillQuestionDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/fillQuestion.jsp",
				function(ret) {
					$("<div id='OpenFillQuestionDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenFillQuestionDlgInner").html(ret);
					OpenFillQuestionDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		OpenFillQuestionDlgInner(callBack,param);
	}
}
 
function sleep(d){
	  for(var t = Date.now();Date.now() - t <= d;);
	}
 
// 声明一个变量，用来储存validate实例
var validateInit;
function initrule()
{
    $.ajaxSetup({ cache: false });
	validateInit = $("form").validate({
	    success: function (e) {
	        $(e).closest('.form-group').removeClass('has-error'); //.addClass('has-info');
	        $(e).remove();
	    },
	    highlight: function (e) {
	        $(e).closest('.form-group').removeClass('has-info').addClass('has-error');
	    }
	});
	$.extend($.validator.messages, {
	    required: getLanguage("auto_700"),
	    remote: getLanguage("auto_701"),
	    email: getLanguage("auto_702"),
	    url: getLanguage("auto_703"),
	    date: getLanguage("auto_704"),
	    dateISO: getLanguage("auto_704") + "(ISO).",
	    number: getLanguage("auto_705"),
	    digits:getLanguage("auto_706"),
	    creditcard: getLanguage("auto_707"),
	    equalTo: getLanguage("auto_708"),
	    accept: getLanguage("auto_709"),
	    maxlength: $.validator.format(getLanguage("s_validator_001")),
	    minlength: $.validator.format(getLanguage("s_validator_002")),
	    rangelength: $.validator.format(getLanguage("s_validator_003")),
	    range: $.validator.format(getLanguage("s_validator_004")),
	    max: $.validator.format(getLanguage("s_validator_005")),
	    min: $.validator.format(getLanguage("s_validator_006"))
	});
	}
 
function OpeneasyQuestionDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpeneasyQuestionDlg (callBack,param);
		return;
	} 
	
	if (typeof (OpeneasyQuestionDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/essayQuestion.jsp",
				function(ret) {
					$("<div id='OpeneasyQuestionDlgInner'></div>").appendTo($("form")[0]);
					$("#OpeneasyQuestionDlgInner").html(ret);
					OpeneasyQuestionDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		OpeneasyQuestionDlgInner(callBack,param);
	}
}

function OpenjudgeQuestionDlg(callBack,param)   {

	if (window.location.href != top.location.href) {
		window.parent.OpenjudgeQuestionDlg (callBack,param);
		return;
	} 
	
	
	
	if (typeof (OpenjudgeQuestionDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/judgeQuestion.jsp",
				function(ret) {
					$("<div id='OpenjudgeQuestionDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenjudgeQuestionDlgInner").html(ret);
					OpenjudgeQuestionDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		OpenjudgeQuestionDlgInner(callBack,param);
	}
}




function InitSelectquestion()   {
	if (typeof (InitSelectquestionInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/selectquestionCompent.jsp",
				function(ret) {
					$("<div id='InitSelectquestionInner'></div>").appendTo($("form")[0]);
					$("#InitSelectquestionInner").html(ret);
					InitSelectquestionInner( );
				});
		$.ajaxSettings.async=true;
	} else {
		InitSelectquestionInner( );
	}
}

 

function InitQuestionExam()   {
 
	if (typeof (InitQuestionExamInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/examComponent.jsp",
				function(ret) {
			
		 
					$("<div id='InitQuestionExamInner'></div>").appendTo($("form")[0]);
					$("#InitQuestionExamInner").html(ret);
					InitQuestionExamInner( );
				});
		$.ajaxSettings.async=true;
	} else {
		InitQuestionExamInner( );
	}
	
	 
}

function InitCourseCompent()   {
	 
	if (typeof (InitCourseCompentInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/course/courseCompent.jsp",
				function(ret) {
			 
		 
					$("<div id='InitCourseCompentInner'></div>").appendTo($("form")[0]);
					$("#InitCourseCompentInner").html(ret);
					 
				});
		$.ajaxSettings.async=true;
	} else {
		 
	}
	
	 
}
function InitClassComment()   {
	 
	if (typeof (InitClassCommentInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/TrainClass/trainClassComment.jsp",
				function(ret) {
			 
		 
					$("<div id='InitClassCommentInner'></div>").appendTo($("form")[0]);
					$("#InitClassCommentInner").html(ret);
					 
				});
		$.ajaxSettings.async=true;
	} else {
		 
	}
	
	 
}

function InitmultSelectquestion()
{
	if (typeof (InitmultSelectquestionInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/multselectquestiongCompent.jsp",
				function(ret) {
					$("<div id='InitmultSelectquestionInner'></div>").appendTo($("form")[0]);
					$("#InitmultSelectquestionInner").html(ret);
					InitmultSelectquestionInner( );
				});
		$.ajaxSettings.async=true;
	} else {
		InitmultSelectquestionInner( );
	}
}


function OpenmultSingleQuestionDlg(callBack,param)   {
	
	if (window.location.href != top.location.href) {
		window.parent.OpenmultSingleQuestionDlg (callBack,param);
		return;
	} 
	
	
	if (typeof (OpenmultSingleQuestionDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/multSelectQuestion.jsp",
				function(ret) {
					$("<div id='OpenmultSingleQuestionDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenmultSingleQuestionDlgInner").html(ret);
					OpenmultSingleQuestionDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		OpenmultSingleQuestionDlgInner(callBack,param);
	}
}

function isJSON(str)
{
	 
	
	if(typeof( str) == 'string')
		{
		try
		{
			
			if(IsNull(str))
				{
				return false;
				}
			if(str.length  == 0 )
				{
				return true;
				}
			
			
			if(!(str[0] == '[' && str[str.length -1] ==']'))
				{
				return false;
				}
			
		  	JSON.parse(str) ;
			return true;
			 
			
		}
		catch(err)
		{
			return false;
		}
		}
	return false;
}
function openQuestionnarieView( param)   {
	
	if (window.location.href != top.location.href) {
        window.parent.openQuestionnarieView(param);
        return;
    }
	
	if (typeof (openQuestionnarieViewInner) == 'undefined') {
		
		 
		$.get("/mainFrame/trainWeb/qunestionnairePage/questionnaireView.jsp",
				function(ret) {
					$("<div id='openQuestionnarieViewInner'></div>").appendTo($("form")[0]);
					$("#openQuestionnarieViewInner").html(ret);
					openQuestionnarieViewInner( param);
				});
		
		 
	} else {
		openQuestionnarieViewInner( param);
	}
}

function openClassCommentDlg( callBack,param)   {
	
	if (window.location.href != top.location.href) {
        window.parent.openClassCommentDlg(callBack,param);
        return;
    }
	
	if (typeof (openClassCommentInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/TrainClass/TrainClassCommentMgr.jsp",
			function(ret) {
				$("<div id='openClassCommentInner'></div>").appendTo($("form")[0]);
				$("#openClassCommentInner").html(ret);
				openClassCommentInner( callBack,param);
			});
				 
	} else {
		openClassCommentInner( callBack,param);
	}
}

function openCourseCommentDlg( callBack,param)   {
	
	if (window.location.href != top.location.href) {
        window.parent.openCourseCommentDlg(callBack,param);
        return;
    }
	
	if (typeof (openCourseCommentInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/course/courseOverallCommentMgr.jsp",
			function(ret) {
				$("<div id='openCourseCommentInner'></div>").appendTo($("form")[0]);
				$("#openCourseCommentInner").html(ret);
				openCourseCommentInner( callBack,param);
			});
				 
	} else {
		openCourseCommentInner( callBack,param);
	}
}


function Initpagenav()
{
	if (typeof (InitpagenavInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/pagenavCompent.jsp",
				function(ret) {
					$("<div id='InitpagenavInner'></div>").appendTo($("form")[0]);
					$("#InitpagenavInner").html(ret);
					InitpagenavInner( );
				});
		$.ajaxSettings.async=true;
	} else {
		InitpagenavInner( );
	}
}

function OpenTaskDocDlg(callback, param)   {

	if (window.location.href != top.location.href) {
        window.parent.OpenTaskDocDlg(callback, param);
        return;
    }
	
	if (typeof (OpenTaskDocDlgInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/course/control/addDocTaskUserControl.jsp",
			function(ret) {
				$("<div id='OpenTaskDocDlgInner'></div>").appendTo($("form")[0]);
				$("#OpenTaskDocDlgInner").html(ret);
				OpenTaskDocDlgInner(callback, param);
			});
	} else {
		OpenTaskDocDlgInner( callback,param);
	}
}
function OpenTaskWordDlg(callback, param)   {

	if (window.location.href != top.location.href) {
        window.parent.OpenTaskWordDlg(callback, param);
        return;
    }
	
	if (typeof (OpenTaskWordDlgInner) == 'undefined') {
		
		 
		$.get("/mainFrame/trainWeb/course/control/addWordTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskWrodDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenTaskWrodDlgInner").html(ret);
					OpenTaskWordDlgInner(callback, param);
				});
		
		 
	} else {
		OpenTaskWordDlgInner( callback,param);
	}
}


var showLoadingTimeout = void 0;
var hideLoadingTimeout = void 0;
var g_showLoaddingCount = 0;

 
function HideState(mgr ) {
	 
	this.hasShow = 0;
	
	this.execute = function ()
	{ 
		// console.log("hiddenstate");
		HidenLoadingInner();
		mgr.hasShow = 0;
	    mgr.state = new onIdleState(mgr);
	    // console.log("HideState to onIdleState" );
		
		 
	}
}

function HideStateOnIdle(mgr ) {
 
	
	this.startTimeCount = 0;
	
	this.execute = function ()
	{
	 
		if(mgr.showloadCount > 0)
			{
				mgr.state = new ShowState(mgr);
				// console.log("HideStateOnIdle to ShowState" );
			}
		else
			{ 
				this.startTimeCount++;
		
				if(this.startTimeCount > 5) //
				{
					mgr.state = new HideState(mgr);
					// console.log("HideStateOnIdle to HideState" );
				}
			}
		
		
	}
}
 

function ShowState(mgr ) {
 
	//this.hasShow = 0;
	 
	
	this.execute = function ()
	{
		if(mgr.showloadCount == 0)
		{
			mgr.state = new HideStateOnIdle(mgr);
			// console.log("ShowState to HideStateOnIdle" );
		}
		else
			{
			 
			if(mgr.hasShow == 0)
				{ 

				ShowLoadingInner();
				 
				mgr.hasShow = 1;
				// console.log("ShowState to ShowLoadingInner" );
				}
			}
		
		 
	}
}
function waitShowState(mgr ) {
 
	
	this.startTimeCount = 0;
	
	this.execute = function ()
	{
		if(mgr.showloadCount == 0)
		{
			mgr.state = new onIdleState(mgr);
			// console.log("waitShowState to onIdleState" );
		}
		else
			{  
				this.startTimeCount++;
		
				if(this.startTimeCount > 5) //
				{
					mgr.state = new ShowState(mgr); 
					// console.log("waitShowState to ShowState" );
				}
			}
		
		
	}
}

function onIdleState( mgr) {
	 
	 
	
 
	this.execute = function ()
	{
		if(mgr.showloadCount > 0)
			{
			
			mgr.state = new waitShowState(mgr);
			// console.log(" to waitShowState" );
			}
	}
	
	
}
function LoadingMager()
{
	this.state = new onIdleState(this);
	
	this.hasShow = 0;
	 
	
	this.execute = function ()
	{ 
		this.state.execute(); 
	}
	this.showloadCount = 0;
	
	 
	this.ShowLoading= function()
	{
	 
		if(this.showloadCount < 0)
			{
			this.showloadCount 
			}
		this.showloadCount++;
		
		// console.log("ShowLoading" );
		// console.log(this.showloadCount );
		
	}
	this.HidenLoading= function()
	{
		if(this.showloadCount == 0)
			{
			return;
			}
		this.showloadCount--;
		// console.log("HidenLoading" );
		// console.log(this.showloadCount );
	 
	}
}
function ShowLoading() {
 	if (window.location.href != top.location.href) {
		window.top.ShowLoading ( );
		return;
	}
	loadingMager.ShowLoading();
	
}


function HidenLoading() {
	if (window.location.href != top.location.href) {
		window.top.HidenLoading ( );
		return;
	} 	
	loadingMager.HidenLoading();

}

function ShowLoadingInner() {
	
	if (window.location.href != top.location.href) {
		window.parent.ShowLoadingInner ( );
		return;
	}
    var $showloading = $('#showloading');
    if ($showloading.length > 0) {
 
    			 $showloading.showLoading();
    	 
	 
    }
}


function HidenLoadingInner() {
	if (window.location.href != top.location.href) {
		window.parent.HidenLoadingInner ( );
		return;
	} 
    var $showloading = $('#showloading');
    if ($showloading.length > 0) {
     
    			$showloading.hideLoading(); 
    }
}




function OpenselecteTrainArea (callback )   {
	 
	
	if (typeof (OpenselecteTrainAreaInner) == 'undefined') {
		
		 
		$.get("/mainFrame/trainWeb/userControl/selectTrainArea.jsp",
				function(ret) {
					$("<div id='OpenselecteTrainAreaInner'></div>").appendTo($("form")[0]);
					$("#OpenselecteTrainAreaInner").html(ret);
					OpenselecteTrainAreaInner(callback );
				});
	} else {
		 
 
		OpenselecteTrainAreaInner( callback );
	}
}



function openSelecteExamAnalyze  (callback,param={})   {
	 
	
	if (typeof (openSelecteExamAnalyzeInner) == 'undefined') {
		
		 
		$.get("/mainFrame/trainWeb/userControl/selectExamForAnalyze.jsp",
				function(ret) {
					$("<div id='openSelecteExamAnalyzeInner'></div>").appendTo($("form")[0]);
					$("#openSelecteExamAnalyzeInner").html(ret);
					openSelecteExamAnalyzeInner(callback,param );
				});
	} else {
		 
 
		openSelecteExamAnalyzeInner( callback,param);
	}
}

function OpenTaskVideoDlg(callback, param)   {
	 
	if (window.location.href != top.location.href) { 
		window.parent.OpenTaskVideoDlg (callback,param); 
		return;
	} 

	if (typeof (OpenTaskVideoDlgInner) != 'function') {  
		$.get("/mainFrame/trainWeb/course/control/addVideoTaskUserControl.jsp",
			function(ret) {
				$("<div id='OpenTaskVideoDlgInner'></div>").appendTo($("form")[0]);
				$("#OpenTaskVideoDlgInner").html(ret);
				OpenTaskVideoDlgInner(callback, param);
			});  
	} else {
		OpenTaskVideoDlgInner( callback,param);
	}
}
// OTS培训提交表单
function OpenOTSTrainDlg(callback, param){
	 
	if (window.location.href != top.location.href) {
		window.parent.OpenOTSTrainDlg (callback,param);
		return;
	} 

	if (typeof (OpenOTSTrainDlgInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/addOTSTrainingControl.jsp",
				function(ret) {
					$("<div id='OpenOTSTrainDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenOTSTrainDlgInner").html(ret);
					OpenOTSTrainDlgInner(callback, param);
				});
	} else {
		OpenOTSTrainDlgInner( callback,param);
	}
}
// 360全景培训提交表单
function OpenPanoTrainDlg(callback, param){
	if (window.location.href != top.location.href) {
		window.parent.OpenPanoTrainDlg (callback,param);
		return;
	} 

	if (typeof (OpenPanoTrainDlgInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/addPanoTrainControl.jsp",
				function(ret) {
					$("<div id='OpenPanoTrainDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenPanoTrainDlgInner").html(ret);
					OpenPanoTrainDlgInner(callback, param);
				});
	} else {
		OpenPanoTrainDlgInner( callback,param);
	}
}
//从全局培训列表中选择
function OpenSelectByPanoDlg(callback, param){
	if (window.location.href != top.location.href) {
		window.parent.OpenSelectByPanoDlg (callback,param);
		return;
	} 

	if (typeof (OpenSelectByPanoDlgInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/addManageByPanoControl.jsp",
				function(ret) {
					$("<div id='OpenSelectByPanoDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenSelectByPanoDlgInner").html(ret);
					OpenSelectByPanoDlgInner(callback, param);
				});
	} else {
		OpenSelectByPanoDlgInner( callback,param);
	}
}
//打开预览全景轮播图的界面
function OpenPreviewImageDlg(callback, param){
	if (window.location.href != top.location.href) {
		window.parent.OpenPreviewImageDlg (callback,param);
		return;
	} 

	if (typeof (OpenPreviewImageDlgInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/seePanoPreviewControl.jsp",
				function(ret) {
					$("<div id='OpenPreviewImageDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenPreviewImageDlgInner").html(ret);
					OpenPreviewImageDlgInner(callback, param);
				});
	} else {
		OpenPreviewImageDlgInner( callback,param);
	}
}
function goPanoTrain(){
	if (window.location.href != top.location.href) {
		window.parent.goPanoTrain ();
		return;
	} 
	window.history.go('/mainFrame/trainPractice/index.html#/panoSet/panoTrain')
}
// 课程管理--OTS培训--培训管理
function OpenOTSTrainMgrDlg(callback, param){
	 
	if (window.location.href != top.location.href) {
		window.top.OpenOTSTrainMgrDlg (callback,param);
		return;
	} 

	if (typeof (OpenOTSTrainMgrInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/otsTrainManageControl.jsp",
				function(ret) {
					$("<div id='OpenOTSTrainMgrInner'></div>").appendTo($("form")[0]);
					$("#OpenOTSTrainMgrInner").html(ret);
					OpenOTSTrainMgrInner(callback, param);
				});
	} else {
		OpenOTSTrainMgrInner( callback,param);
	}
}

// 课程管理--OTS培训--培训管理--故障管理
function OpenFaultManageDlg(callback, param){
	if (window.location.href != top.location.href) {
		window.parent.OpenFaultManageDlg (callback,param);
		return;
	} 

	if (typeof (OpenFaultManageInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/faultManageControl.jsp",
				function(ret) {
					$("<div id='OpenFaultManageInner'></div>").appendTo($("form")[0]);
					$("#OpenFaultManageInner").html(ret);
					OpenFaultManageInner(callback, param);
				});
	} else {
		OpenFaultManageInner( callback,param);
	}
}

// 软件环境检测
function openSoftwareDlg(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSoftwareDlg (callback,param);
		return;
	} 

	if (typeof (openSoftwareInner) != 'function') {
		$.get("/mainFrame/trainWeb/course/control/testSoftwareControl.jsp",
				function(ret) {
					$("<div id='openSoftwareInner'></div>").appendTo($("form")[0]);
					$("#openSoftwareInner").html(ret);
					openSoftwareInner(callback, param);
				});
	} else {
		openSoftwareInner( callback,param);
	}
}

// 成绩下的步骤详情
function openCourseScoreStepDlg(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openCourseScoreStepDlg (callback,param);
		return;
	} 
	if (typeof (openCourseScoreStepInner) != 'function') {
		$.get("/mainFrame/trainWeb/userControl/courseScoreStepControl.jsp",
				function(ret) {
					$("<div id='openCourseScoreStepInner'></div>").appendTo($("form")[0]);
					$("#openCourseScoreStepInner").html(ret);
					openCourseScoreStepInner(callback, param);
				});
	} else {
		openCourseScoreStepInner( callback,param);
	}
}


function OpenTaskOTSExamDlg(callback, param)   {
	 
	if (window.location.href != top.location.href) {
		 
		window.parent.OpenTaskOTSExamDlg (callback,param);
		
		return;
	} 

	if (typeof (OpenTaskOTSExamInner) != 'function') {
		
		$.get("/mainFrame/trainWeb/course/control/addOTSExamTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskOTSExamDlg'></div>").appendTo($("form")[0]);
					$("#OpenTaskOTSExamDlg").html(ret);
					OpenTaskOTSExamInner(callback, param);
				});
		
		 
	} else {
		OpenTaskOTSExamInner( callback,param);
	}
}
/**课程中考试任务提交表单
 * @param callback
 * @param param
 * @returns
 */
function OpenTaskExaminationDlg(callback, param)   {

	if (window.location.href != top.location.href) {
		 
		window.parent.OpenTaskExaminationDlg (callback,param);
		
		return;
	} 
	 
	if (typeof (OpenTaskExaminationDlgInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/course/control/addExaminationTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskExaminationDlgInner'></div>").appendTo($("form")[0]);
					
					$("#OpenTaskExaminationDlgInner").html(ret);
					
					OpenTaskExaminationDlgInner(callback, param);
				});
		
	} else {
		OpenTaskExaminationDlgInner( callback,param);
	}
}
/**考试练习提交表单
 * @param callback
 * @param param
 * @returns
 */
function OpenTaskExeciseDlg(callback, param)   {

	if (window.location.href != top.location.href) {
		 
		window.parent.OpenTaskExeciseDlg (callback,param);
		
		return;
	}
	 
	if (typeof (OpenTaskExeciseDlgInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/course/control/addExeciseTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskExeciseDlgInner'></div>").appendTo($("form")[0]);
					
					$("#OpenTaskExeciseDlgInner").html(ret);
					
					OpenTaskExeciseDlgInner(callback, param);
				});
		
	} else {
		OpenTaskExeciseDlgInner( callback,param);
	}
}
/**仿真实训
 * @param callback
 * @param param
 * @returns
 */
function OpenSimTrainTaskDlg(callback, param)   {

	if (window.location.href != top.location.href) {
		 
		window.parent.OpenSimTrainTaskDlg (callback,param);
		
		return;
	} 
	 
	if (typeof (OpenTaskSimTrainDlgInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/course/control/addSimTrainTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskSimTrainDlgInner'></div>").appendTo($("form")[0]);
					
					$("#OpenTaskSimTrainDlgInner").html(ret);
					
					OpenTaskSimTrainDlgInner(callback, param);
				});
		
	} else {
		OpenTaskSimTrainDlgInner( callback,param);
	}
}
function OpenTaskQuestinnaireDlg(callback, param)   {

	if (window.location.href != top.location.href) {
		 
		window.parent.OpenTaskQuestinnaireDlg (callback,param);
		
		return;
	} 
	 
	if (typeof (OpenTaskQuestinnaireDlgInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/userControl/addQuestinnaireTaskUserControl.jsp",
				function(ret) {
					$("<div id='OpenTaskQuestinnaireDlgInner'></div>").appendTo($("form")[0]);
					
					$("#OpenTaskQuestinnaireDlgInner").html(ret);
					
					OpenTaskQuestinnaireDlgInner(callback, param);
				});
		
	} else {
		OpenTaskQuestinnaireDlgInner( callback,param);
	}
}


/**考试预览页面
 * @param param 考试id
 * @returns
 */
function openExaminationView(param){
	PostRequestPlugin({
		src: "/mainFrame/trainWeb/checkPaperSetState",
		needshowloading: true,
		data:param,
		callback: function(data){
			if (window.location.href != top.location.href) {
		        window.parent.openExaminationView(param);
		        return;
		    }
			if (typeof (openExaminationViewInnerFunc) == 'undefined') {
				
				$.get("/mainFrame/trainWeb/ExaminationPageFolder/examinationView.jsp",
						function(ret) {
							$("<div id='openExaminationViewInnerFunc'></div>").appendTo($("form")[0]);
							$("#openExaminationViewInnerFunc" ).html(ret);
							openExaminationViewInnerFunc(param);//examinationView页面中定义
						});
			} else {
				openExaminationViewInnerFunc(param);
			}
		}
	});

}
/**考试报表界面
 * @param param 考试id
 * @returns
 */
function openExaminationReport(param, callback)   {
	if (typeof (openExaminationReportInner) == 'undefined') {
		 
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/examinationReport.jsp",
				function(ret) {
					$("<div id='openExaminationReportInner'></div>").appendTo( $("form")[0]);
					$("#openExaminationReportInner" ).html(ret);
					openExaminationReportInnerFunc(param, callback);
				});
	} else {
		 openExaminationReportInnerFunc(param, callback);
	}
}
/**考试批阅界面
 * @param param 考试id
 * @returns
 */
function openExaminationMarkingReport(param,callback)   {
	if (typeof (openExaminationMarkingReportInner) == 'undefined') {
		 
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/examinationMarkingReport.jsp",
				function(ret) {
					$("<div id='openExaminationMarkingReportInner'></div>").appendTo($("form" ));
					$("#openExaminationMarkingReportInner" ).html(ret);
					openExaminationMarkingReportInnerFunc(param,callback);
				});
	} else {
		openExaminationMarkingReportInnerFunc(param,callback);
	}
}
/**考试界面
 * @param param 考试id
 * @returns
 */
function openExamination(param)   {
	
	$.get("/mainFrame/trainWeb/ExaminationPageFolder/examination.jsp",
				function(ret) {
					$("<div id='openExaminationInner'></div>").appendTo($("form",top.document));
					$("#openExaminationInner",top.document).html(ret);
					top.openExaminationInnerFunc(param);
				});	

}
/**
 * @param callback 回调函数
 * @param questionURL 问题查询url，查询不同的题库
 * @param parentID 题目所在的对象id，问卷、考试、课程等
 * @param type 父类型 课程或者考试
 * @returns
 */
function openSelecteQuestion(callback,param) {
	if (window.location.href != top.location.href) {
		 
		window.parent.openSelecteQuestion (callback,param);
		
		return;
	} 
	if (typeof (openSelecteQuestionInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectQuestion.jsp",
				function(ret) {
					$("<div id='openSelecteQuestionInner'></div>").appendTo($("form")[0]);
					$("#openSelecteQuestionInner").html(ret);
					openSelecteQuestionInner(callback,param);
				});
	} else {
		openSelecteQuestionInner(callback,param);
	}
}
function openSelecteQuestionTitle (callback,param) {
	if (window.location.href != top.location.href) {
		 
		window.parent.openSelecteQuestionTitle (callback,param);
		
		return;
	} 
	
	if (typeof (openSelecteQuestionTitleInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectQuestionTitle.jsp",
				function(ret) {
					$("<div id='openSelecteQuestionTitleInner'></div>").appendTo($("form")[0]);
					$("#openSelecteQuestionTitleInner").html(ret);
					openSelecteQuestionTitleInner(callback,param);
				});
	} else {
		openSelecteQuestionTitleInner(callback,param);
	}
}



/**生成唯一标识
 * @returns 唯一标识
 * author liyiwei
 */
function generateUUID() {
	var d = new Date().getTime();
	var uuid = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
	  var r = (d + Math.random()*16)%16 | 0;
	  d = Math.floor(d/16);
	  return (c=='x' ? r : (r&0x3|0x8)).toString(16);
	});
	return uuid;
	}
/**
 * @returns 关闭子iframe页面
 * author liyiwei
 */
function closeIFrame(id){
    console.log("关闭子页面");
    var ifameID="#"+id
    $(ifameID).remove();
}
/**
 * @returns 删除元素
 */
function deleteElement(id){
    console.log("关闭子页面");
    var ifameID="#"+id
    $(ifameID).remove();
}
/**打开考试人员 详情页面,显示成员所拥有的report
 * @returns
 */
function openExam_MemberDetail(param){
	//打开人员该任务的详情页面
	if (typeof (openExam_memberDetail) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectExam_MemberDetail.jsp",
				function(ret) {
					$("<div id='openExam_memberDetail'></div>").appendTo( $("form")[0]);
					$("#openExam_memberDetail").html(ret);
					openExam_memberDetail(param);
				});
	} else {
		openExam_memberDetail(param);
	}
}


function OpenselecteQuarters(callback ,param) {
	
	if (window.location.href != top.location.href) {
        window.parent.OpenselecteQuarters(callback ,param);
        return;
    }
	if (typeof (OpenselecteQuartersInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectQuarters.jsp",
				function(ret) {
					$("<div id='OpenselecteQuartersInner'></div>").appendTo($("form")[0]);
					$("#OpenselecteQuartersInner").html(ret);
					OpenselecteQuartersInner(callback,param);
				});
	} else {
		OpenselecteQuartersInner(callback,param);
	}
}

function OpenselecteCourseTemplate (callback ,param) {
	
	if (window.location.href != top.location.href) {
        window.parent.OpenselecteCourseTemplate(callback ,param);
        return;
    }
	
	if (typeof (OpenselecteCourseTemplateInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/course/control/selectCourseTemplate.jsp",
				function(ret) {
					$("<div id='OpenselecteCourseTemplateInner'></div>").appendTo($("form")[0]);
					$("#OpenselecteCourseTemplateInner").html(ret);
					OpenselecteCourseTemplateInner(callback,param);
				});
	} else {
		OpenselecteCourseTemplateInner(callback,param);
	}
}
// 从学习项目模板选择
function OpenselecteStudyProjectTemplate (callback ,param) {
	
	if (window.location.href != top.location.href) {
        window.parent.OpenselecteStudyProjectTemplate(callback ,param);
        return;
    }
	
	if (typeof (OpenselecteStudyProjectTemplateInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/course/control/selecteStudyProjectTemplate.jsp",
				function(ret) {
					$("<div id='OpenselecteStudyProjectTemplateInner'></div>").appendTo($("form")[0]);
					$("#OpenselecteStudyProjectTemplateInner").html(ret);
					OpenselecteStudyProjectTemplateInner(callback,param);
				});
	} else {
		OpenselecteStudyProjectTemplateInner(callback,param);
	}
}
function OpenSelectPaperTemplate (callback ,param) {
	
	if (window.location.href != top.location.href) {
        window.parent.OpenSelectPaperTemplate(callback ,param);
        return;
    }
	
	
	
	if (typeof (OpenSelectPaperTemplateInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/paper/selectPaperTemplate.jsp",
				function(ret) {
					$("<div id='OpenSelectPaperTemplateInner'></div>").appendTo($("form")[0]);
					$("#OpenSelectPaperTemplateInner").html(ret);
					OpenSelectPaperTemplateInner(callback,param);
				});
	} else {
		OpenSelectPaperTemplateInner(callback,param);
	}
}
function isURL(url) {

var strRegex = '^((https|http|ftp)://)?'//(https或http或ftp):// 可有可无
+ '(([\\w_!~*\'()\\.&=+$%-]+: )?[\\w_!~*\'()\\.&=+$%-]+@)?' //ftp的user@ 可有可无
+ '(([0-9]{1,3}\\.){3}[0-9]{1,3}' // IP形式的URL- 3位数字.3位数字.3位数字.3位数字
+ '|' // 允许IP和DOMAIN（域名）
+ '(localhost)|'    //匹配localhost
+ '([\\w_!~*\'()-]+\\.)*' // 域名- 至少一个[英文或数字_!~*\'()-]加上.
+ '\\w+\\.' // 一级域名 -英文或数字 加上.
+ '[a-zA-Z]{1,6})' // 顶级域名- 1-6位英文
+ '(:[0-9]{1,5})?' // 端口- :80 ,1-5位数字
+ '((/?)|' // url无参数结尾 - 斜杆或这没有
+ '(/[\\w_!~*\'()\\.;?:@&=+$,%#-]+)+/?)$';//请求参数结尾- 英文或数字和[]内的各种字符
var re = new RegExp(strRegex, 'i'); // 大小写不敏感
if (re.test(encodeURI(url))) {
return true;
}
return false;
}

function OpenPerViewQuestionnDlg( param) {
	if (typeof (OpenPerViewQuestionnDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/preViewQuestion.jsp",
				function(ret) {
					$("<div id='OpenPerViewQuestionnDlgInner'></div>").appendTo($("form")[0]);
					$("#OpenPerViewQuestionnDlgInner").html(ret);
					OpenPerViewQuestionnDlgInner( param);
				});
	} else {
		OpenPerViewQuestionnDlgInner( param);
	}
}



function isValidIP(ip) { 
	var reg = /^(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])$/ 
	return reg.test(ip);
} 


function openNextSetDlg(callback) {
	if (window.location.href != top.location.href) {
 
		window.parent.openNextSetDlg (callback);
		
		return;
	} 
	if (typeof (openNextSetDlgInner) == 'undefined') {
		$.get("/mainFrame/workflow/userControl/NextDealEmployee.jsp",
				function(ret) {
					$("<div id='openNextSetDlgInner'></div>").appendTo(
							$("form")[0]);
					$("#openNextSetDlgInner").html(ret);
					openNextSetDlgInner(callback);
				});
	} else {
		openNextSetDlgInner(callback);
	}
}



function OpenSelectNextEmployeeDlg(callback,param) {
	if (window.location.href != top.location.href) {
 
		window.parent.OpenSelectNextEmployeeDlg (callback,param);
		
		return;
	} 
	if (typeof (OpenSelectNextEmployeeDlgInner) == 'undefined') {
		$.get("/mainFrame/workflow/userControl/selectNextDealEmployee.jsp",
				function(ret) {
					$("<div id='OpenSelectNextEmployeeDlgInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelectNextEmployeeDlgInner").html(ret);
					OpenSelectNextEmployeeDlgInner(callback,param);
				});
	} else {
		OpenSelectNextEmployeeDlgInner(callback,param);
	}
}






function OpenselectWorkFlowDlg (callback,param) {
	if (window.location.href != top.location.href) {
 
		window.parent.OpenselectWorkFlowDlg (callback,param);
		
		return;
	} 
	if (typeof (OpenselectWorkFlowDlgInner) == 'undefined') {
		$.get("/mainFrame/workflow/userControl/selectWorkFlow.jsp",
				function(ret) {
					$("<div id='OpenselectWorkFlowDlgInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenselectWorkFlowDlgInner").html(ret);
					OpenselectWorkFlowDlgInner(callback,param);
				});
	} else {
		OpenselectWorkFlowDlgInner(callback,param);
	}
}


function sAdd(key, value) {

    if (window.localStorage) {
        window.localStorage.setItem(key, value);
    }
    else {

        addCookie(key, value);
    }
}
function getCKEY(cookieKey) {
	var aCookie = document.cookie.split(";");
	for (var i = 0; i < aCookie.length; i++) {
		console.log(" aCookie["+i+"]:"+ aCookie[i]);
		var aSubCookie = aCookie[i].split("=");
		if (cookieKey == aSubCookie[0].trim()) {
			return unescape(aSubCookie[1].trim());
		}
	}
	return null;
}
function sGet(key) {
    if (window.localStorage) {
        return window.localStorage.getItem(key);
    }
    else {
	   return getCKEY(key);
 	   
    }
}
function sRemove(key) {

	
    window.localStorage.removeItem(key);
}

function sClear(key) {
 
    window.localStorage.clear();
}

function getEmployeeName()
{
	return sGet("_employeename");
}
function getEmployeeId()
{
	return sGet("_employeenameid");
}
function getdepmarent()
{
	return  sGet("_depmarent");
}
function OpenselecteTableColumn(callback,params,type) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteTableColumn ( callback,params,type);
		return;
	} 
	

	if (typeof (OpenselecteTableColumnInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTableColumn.jsp",
				function(ret) {
					$("<div id='OpenselecteTableColumnInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteTableColumnInner").html(ret);
					OpenselecteTableColumnInner(callback,params,type);
				});
	} else {
		OpenselecteTableColumnInner(callback,params,type);
	}
}
function OpenselecteEmployee(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData,InitAuthType) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteEmployee ( callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData,InitAuthType);
		return;
	} 
	
	
	if (typeof (OpenselecteEmployeeInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectEmployee.jsp",
				function(ret) {
					$("<div id='OpenselecteEmployeeInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteEmployeeInner").html(ret);
					OpenselecteEmployeeInner(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData,InitAuthType);
				});
	} else {
		OpenselecteEmployeeInner(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData,InitAuthType);
	}
}

function OpenselecteDictionary(callback,rightdata, multiSelect, initIdData, initNameData,_title,_p) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteDictionary (callback,rightdata, multiSelect, initIdData, initNameData,_title,_p);
		return;
	} 
	
	
	if (typeof (OpenselecteDictionaryInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectDictionary.jsp",
				function(ret) {
					$("<div id='OpenselecteDictionaryInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteDictionaryInner").html(ret);
					OpenselecteDictionaryInner(callback,rightdata, multiSelect, initIdData, initNameData,_title,_p);
				});
	} else {
		OpenselecteDictionaryInner(callback,rightdata, multiSelect, initIdData, initNameData,_title,_p);
	}
}


function OpenselecteVisitor(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteVisitor ( callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData);
		return;
	} 
	
	
	if (typeof (OpenselecteVisitorInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectVisitor.jsp",
				function(ret) {
					$("<div id='OpenselecteVisitorInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteVisitorInner").html(ret);
					OpenselecteVisitorInner(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData);
				});
	} else {
		OpenselecteVisitorInner(callback,rightfilterdata, bmultiselect, InitIDData, InitNameData, InitCodeData);
	}
}
//判断是否为浮点数
function checkFloat(data){
	var parm="^\\d+(\\.\\d+)?$";
	return new RegExp(parm).test(data);	
}


//处理工作流提交结果返回值
function dealworkflowSubResult(url/*重新提交后的URL*/, param/*参数*/,callback/*提交成功后的回调*/)
{
	OpenSelectNextEmployeeDlg(function(ret){
		
		param["nextdeal"] = ret;
		
		PostRequest(url,function(ret) {
		
			 
			if(ret["result"] != "success")
				{
				OpenMsgDlg(  ret["param"]);
				}
			else
				{
				ret = eval("("+ret["param" ] +")");
				
				openNextSetDlg(ret["pending"]);
				if(!IsNull(callback))
					{
					callback(ret,param);	
					}
				
				
				
				}
			
		},param);		
	},param);
}
function loopPostRequest(url, callback, param,errorCallBack){
	ShowLoading();
	PostRequestPlugin({
		src: url,
		needshowloading: true,
		data:param,
		callback: function(ret){

			var max_request_count=60;//请求一分钟没有相应结果则提示请求超时异常，请稍后重试
			var current_count=0;
			var handle = setInterval(function () {

				current_count++;

				if(current_count > max_request_count){
							
					OpenMsgDlg("请求超时异常，请稍后重试", function(data){
						HidenLoading();
						if(errorCallBack){
							errorCallBack();
						}
						
					},true);

					clearInterval(handle);
					return;
				}

				var hasResult = false;
				PostRequestPlugin({
					src: "/mainFrame/CommonResource/queryResult",
					needshowloading: true,
					data: { "taskid":  ret.param?.taskid},
					callback: function (data) {

						if (typeof (data["__error"]) != 'undefined' && data["__error"] == "noResult") {

						} else {
							HidenLoading();//执行成功隐藏加载框
							clearInterval(handle);
							callback(data);
						}

					},
					errorCallBack: function () {//请求异常的处理
						HidenLoading();
					}
				});

			}, 1000); 
		},
		errorCallBack:function(){//请求异常的处理
			HidenLoading();
		}
	});

}

function loopDealworkflowSubResult(url/*重新提交后的URL*/, param/*参数*/,callback/*提交成功后的回调*/)
{
	OpenSelectNextEmployeeDlg(function(ret){
		
		param["nextdeal"] = ret;
		
		loopPostRequest(url, function(ret) {
		
			 
			if(ret["result"] != "success")
				{
				OpenMsgDlg(  ret["param"]);
				}
			else
				{
				ret = eval("("+ret["param" ] +")");
				
				if(!IsNull(callback))
					{
						var cpxparam = { ...param };
						if (param.needShowSign) {
							cpxparam = { ...cpxparam, needShowSign: param.needShowSign };
						}else {
							openNextSetDlg(ret["pending"]);
						}
						callback(ret, cpxparam);

					}else {
						openNextSetDlg(ret["pending"]);
					}
				
				}
			
		}, param)
		
		 
	},param);
}

function openwfRuleEditDlg(callback, initdata, wfid, historyVal) {


    if (typeof (openwfRuleEditDlgInner) == 'undefined') {
 


        $.get(  "/mainFrame/workflow/userControl/DecRulEditDlg.jsp", function (ret) {
            
            $("<div id='openwfRuleEditDlgInner'></div>").appendTo( $("form")[0]);

            $("#openwfRuleEditDlgInner").html(ret);

            openwfRuleEditDlgInner(callback, initdata, wfid, historyVal);

        });
    } else {

        openwfRuleEditDlgInner(callback, initdata, wfid, historyVal);
    }

}



function openwfTrainSystemRuleEditDlg(callback, initdata, wfid) {


    if (typeof (openwfTrainSystemRuleEditDlgInner) == 'undefined') {
 


        $.get(  "/mainFrame/trainWeb/js/DecRulEditDlg.jsp", function (ret) {
            
            $("<div id='openwfTrainSystemRuleEditDlgInner'></div>").appendTo( $("form")[0]);

            $("#openwfTrainSystemRuleEditDlgInner").html(ret);

            openwfTrainSystemRuleEditDlgInner(callback, initdata, wfid);

        });
    } else {

    	openwfTrainSystemRuleEditDlgInner(callback, initdata, wfid);
    }

}


var g_cancle = 'cancle';

function openApplyAddCourseDlg (option) {
	 
	if (typeof (openApplyAddCourseDlgInner) == 'undefined') {
	$.get("/mainFrame/trainWeb/userControl/ApplyAddCourseTableUserControl.jsp",
			function(ret) {
				$("<div id='openApplyAddCourseDlgInner'></div>").appendTo( $("form")[0]);
				$("#openApplyAddCourseDlgInner").html(ret);
				openApplyAddCourseDlgInner(option);
			});
	} else {
	openApplyAddCourseDlgInner(option);
	}
}


function openApplyAddTrainClassDlg  (option) {
	 
	if (typeof (openApplyAddTrainClassDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyAddTrainClassTableUserControl.jsp",
				function(ret) {
					$("<div id='openApplyAddTrainClassDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyAddTrainClassDlgInner").html(ret);
					openApplyAddTrainClassDlgInner(option);
				});
	} else {
		openApplyAddTrainClassDlgInner(option);
	}
}



function openApplyTrainPlanDlg (option) {
 
	if (typeof (openApplyTrainPlanDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyTrainPlanUserControl.jsp",
				function(ret) {
					$("<div id='openApplyTrainPlanDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyTrainPlanDlgInner").html(ret);
					openApplyTrainPlanDlgInner(option);
				});
	} else {
		openApplyTrainPlanDlgInner(option);
	}
}

function openCheckExamDlg (option) {
	 if (window.location.href != top.location.href) {//top.location.href获取主页的地址
		 window.parent.openCheckExamDlg(option)
		   return;
 	}
	
	if (typeof (openCheckExamDlgInner) == 'undefined') {
	 	ShowLoading() ;
		$.get("/mainFrame/trainWeb/userControl/checkExamUserControl.jsp",
				function(ret) {
		 	HidenLoading() ;
					$("<div id='openCheckExamDlgInner'></div>").appendTo( $("form")[0]);
					$("#openCheckExamDlgInner").html(ret);
					openCheckExamDlgInner(option);
				});
	} else {
		openCheckExamDlgInner(option);
	}
}
function openApplyTrainPlanActiveDlg (option) {
	 
	if (typeof (openApplyTrainPlanActiveDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyTrainPlanActiveControl.jsp",
				function(ret) {
					$("<div id='openApplyTrainPlanActiveDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyTrainPlanActiveDlgInner").html(ret);
					openApplyTrainPlanActiveDlgInner(option);
				});
	} else {
		openApplyTrainPlanActiveDlgInner(option);
	}
}

function openSelecteTeacher  (callback) {
	if (typeof (openSelecteTeacherInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTeacher.jsp",
				function(ret) {
					$("<div id='openSelecteTeacherInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteTeacherInner").html(ret);
					openSelecteTeacherInner(callback, {"isMul":"0"});
				});
	} else {
		openSelecteTeacherInner(callback, {"isMul":"0"});
	}
}

function openMulSelecteTeacher  (callback) {
	 if (window.location.href != top.location.href) {//top.location.href获取主页的地址
		 window.parent.openMulSelecteTeacher(callback)
		   return;
 	}
	if (typeof (openSelecteTeacherInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTeacher.jsp",
				function(ret) {
					$("<div id='openSelecteTeacherInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteTeacherInner").html(ret);
					openSelecteTeacherInner(callback, {"isMul":"1"});
				});
	} else {
		openSelecteTeacherInner(callback, {"isMul":"1"});
	}
}


//尝试新增行,并新增空白行
function TryAddRow(jqgridid, columnid, rowid, rowdata) {
    
    var $jqgrid = $("#" + jqgridid);

    var ids = $jqgrid.jqGrid('getDataIDs');

    if (ids.length > 0) {
        var data = $jqgrid.jqGrid('getRowData', ids[ids.length - 1]);
        
        if (IsNull(data[columnid] )) {
            $jqgrid.jqGrid("delRowData", ids[ids.length - 1]);

          

        }
    }

   
    $jqgrid.jqGrid("addRowData", rowid, rowdata);

    TryAddNewRow(jqgridid, columnid);

}
function TryDeleteNewRow(jqgridid, columnid) {
    var $jqgrid = $("#" + jqgridid);
    var ids = $jqgrid.jqGrid('getDataIDs');

    if (ids.length > 0) {
        var rowdata = $jqgrid.jqGrid('getRowData', ids[ids.length - 1]);

        if (IsNull(rowdata[columnid])) {
            $jqgrid.jqGrid("delRowData", ids[ids.length - 1]);
        }

    }


}
//尝试新增空白行
function TryAddNewRow(jqgridid, columnid) {

    var $jqgrid = $("#" + jqgridid);

    var ids = $jqgrid.jqGrid('getDataIDs');
    if (ids.length === 0) {
        var id = guidGenerator();
        $jqgrid.jqGrid("addRowData", id, {
            "id": id
        });
        return;
    }

    var rowdata = $jqgrid.jqGrid('getRowData', ids[ids.length - 1]);

    if (rowdata[columnid] != "" &&
        typeof (rowdata[columnid]) != 'undefined'
    ) {
        var id = guidGenerator();
        $jqgrid.jqGrid("addRowData", id, {
            "id": id
        });
    }
}

 
function openTable(target,callback){
 	
	var type = $(target).attr("type");
	if(type == "ApplyAddCourseTable")
	{
	    openApplyAddCourseDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
	}else if(type == "ApplyCheckExaminationTable"){
		//打开考试批阅界面				
		openCheckExamDlg({"mode": 1,  "tableid": $(target).attr("tableid"),"type":type,"callback":callback });		
	}else if(type == "ApplyTrainPlanTable")
	{
		openApplyTrainPlanDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
		
	}else if(type == "ApplyAddTrainClass")
    {
	    openApplyAddTrainClassDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
   	
    }else if(type == "ApplyADITable")
    {
	    openApplyADIDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
   	
    }else if(type == "ApplyLECTable")
    {
	    openApplyLECDlg({ "mode": 1, "tableid": $(target).attr("tableid") ,"callback":callback});
   	
    }else if(type == "ApplyLecturerLevelPromoteTable") {
        openApplyLECLevelDlg({"mode": 1, "tableid": $(target).attr("tableid") ,"callback":callback});
    }else if(type == "ApplyVideoTable")
    {
	    openApplyVideoDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
   	
    }else if(type == "ApplyTrainPlanActiveTable")
    {
	    openApplyTrainPlanActiveDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
   	
    }else if(type == "ApplyImplementPlanTable")
    {
	    openApplyImplementPlanDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
	 
    }else if(type == 'ApplyChangePlanTable')
    {
	    openApplyChangePlanDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
    }else if(type == 'ApplyChangeImpPlanTable')
    {
		openApplyChangeImpPlanDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
    }else if(type == 'ApplyTrainRequestTable')
    {
		openApplyTrainRequestDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback });
    }else if(type == "ApplyAddSGroupTable")
    {
       openApplyAddSgroupDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
    }else if(type == "ApplyAddTalentTrainTable")
    {
		openApplyAddSkillTalentDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
	}
	else if(type == "ApplyTalentTrainCertTable")
    {
		openTalentTableReviewDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback});
	}
	else if(type == 'ApplyAddCompetitionTable'){
		openApplyAddCompetitionDlg({ "mode": 1, "tableid": $(target).attr("tableid"),"callback":callback})
	}
}

function appendTableFilterRangeUserControl(parentid, callback)
{
	$.get("/mainFrame/commonResource/jsp/usercontrol/FilterRangeUserControl.jsp",
			function(ret) {
				 
				$("#"+parentid).html(ret);
				callback();
				 
			});
	}
/**打开考试单据流程批阅界面
 * @param param json类型
 * @returns
 */
function openWorkCentReport(param,callbackFunc){
	var type = param["type"];
	if(type == "ApplyCheckExaminationTable"){
		PostRequest("/mainFrame/trainWeb/ExaminationPageFolder/selectApplyTable_id",function(data) {
			
			openExaminationMarkingReport({"id":data["referid"], "tableid": data["tableid"] ,"wfid":data["wfid"]},callbackFunc);
			
		},param);	
	}
}

function OpenselecteTrainGoal   (callback) {
	 
	if (typeof (OpenselecteTrainGoalInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainGoal.jsp",
				function(ret) {
					$("<div id='OpenselecteTrainGoalInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteTrainGoalInner").html(ret);
					OpenselecteTrainGoalInner(callback);
				});
	} else {
		OpenselecteTrainGoalInner(callback);
	}
}

function OpenselecteTrainPaln(callback,param={}) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteTrainPaln (callback,param);
		return;
	}
	if (typeof (OpenselecteTrainPlanInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainPlan.jsp",
				function(ret) {
					$("<div id='OpenselecteTrainPlanInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteTrainPlanInner").html(ret);
					OpenselecteTrainPlanInner(callback,param);
				});
	} else {
		OpenselecteTrainPlanInner(callback,param);
	}
}

function openSelecteCourse(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteCourse (callback ,param);
		return;
	}
	if (typeof (openSelecteCourseInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectCourse.jsp",
				function(ret) {
					$("<div id='openSelecteCourseInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteCourseInner").html(ret);
					openSelecteCourseInner(callback,param);
				});
	} else {
		openSelecteCourseInner(callback,param);
	}
}

function openSelecteQuestionnaire(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteQuestionnaire (callback ,param);
		return;
	}
	if (typeof (openSelecteQuestionnaireInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectQuestionnaireTemplate.jsp",
				function(ret) {
					$("<div id='openSelecteQuestionnaireInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteQuestionnaireInner").html(ret);
					openSelecteQuestionnaireInner(callback,param);
				});
	} else {
		openSelecteQuestionnaireInner(callback,param);
	}
}

function openSelecteExam(callback,param) {

	if (window.location.href != top.location.href) {
		window.parent.openSelecteExam (callback ,param);
		return;
	}
	 
	if (typeof (openSelecteExamInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectExam.jsp",
				function(ret) {
					$("<div id='openSelecteExamInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteExamInner").html(ret);
					openSelecteExamInner(callback,param);
				});
	} else {
		openSelecteExamInner(callback,param);
	}
}

function openTaskProcessDetail(callback,param) {

	if (window.location.href != top.location.href) {
		window.top.openTaskProcessDetail (callback ,param);
		return;
	}
	 
	if (typeof (openTaskProcessDetailInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTaskProcessDetail.jsp",
				function(ret) {
					$("<div id='openTaskProcessDetailInner'></div>").appendTo( $("form")[0]);
					$("#openTaskProcessDetailInner").html(ret);
					openTaskProcessDetailInner(callback,param);
				});
	} else {
		openTaskProcessDetailInner(callback,param);
	}
}

function openSelecteTaskVession(callback,param) {

	if (window.location.href != top.location.href) {
		window.parent.openSelecteTaskVession (callback,param );
		return;
	}
	 
	if (typeof (openSelecteTaskInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectFileVession.jsp",
				function(ret) {
					$("<div id='openSelecteTaskVessionInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteTaskVessionInner").html(ret);
					openSelecteTaskVessionInner(callback,param);
				});
	} else {
		openSelecteTaskVessionInner(callback);
	}
}

//选择班级
function openSelecteTrainClass(callback,params) {

	if (window.location.href != top.location.href) {
		window.parent.openSelecteTrainClass (callback,params);
		return;
	}
	 
	if (typeof (openSelecteTrainClassInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainClass.jsp",
				function(ret) {
					$("<div id='openSelecteTrainClassInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteTrainClassInner").html(ret);
					openSelecteTrainClassInner(callback,params);
				});
	} else {
		openSelecteTrainClassInner(callback,params);
	}
}

//*导航路径*//
var g_Route = g_Route|| [];
var g_RouteVue= g_RouteVue || [];

function clearRoute()
{
	g_Route = [];
	g_Route.push({
		url:"/mainFrame/workCenter",
		title:getLanguage('0000_9'),
		param:{code:'0000_9'}
	});
	g_RouteVue.data = g_Route ;
}

function  addRoutePath(path, bclear){
	if(bclear || typeof(bclear) =='undefined')
		{
		clearRoute();
		}
	g_Route.push(path);
	
}



function  backRoutePath( number,check,param)
{
	if (window.location.href != top.location.href) {//top.location.href获取主页的地址
		  parent.backRoutePath(number,check,param)
		  return;
	}

	AddItem(param ? g_Route[g_Route.length-number-1]["url"]+param : g_Route[g_Route.length-number-1]["url"],
			g_Route[g_Route.length-number-1]["title"],
			false,
			{
			 "poplast":number+1,
			 "check":check
			}
	);
	
}
/*'yyyy-MM-dd'格式的字符串转日期*/
function stringToDate(str){

    var tempStrs = str.split(" ");

    var dateStrs = tempStrs[0].split("-");

    var year = parseInt(dateStrs[0], 10);

    var month = parseInt(dateStrs[1], 10) - 1;

    var day = parseInt(dateStrs[2], 10);

    

    var date = new Date(year, month, day );

    return date;

}

/** 时间戳转日期
 * @param type 是否精确到时分秒
 */
function timeNumberToDate(timestamp,type){

	if(IsNull(timestamp)) return ''

	const date = new Date(timestamp);
	const year = date.getFullYear();
	const month = date.getMonth() + 1; 
	const day = date.getDate();
	const hour = date.getHours().toString().padStart(2, '0') ||'';
	const minute = date.getMinutes().toString().padStart(2, '0') ||'';
	const second = date.getSeconds().toString().padStart(2, '0')||'';
	let hms = type ? (hour+':'+minute+':'+second) : ''
	let formattedDate = year+'-'+(month < 10 ? '0' : '')+month+'-'+(day < 10 ? '0' : '')+day+' '+hms

    return formattedDate;

}

function getRoutePath()
{
 var routeParam =  sGet( ( GetRequest()["routeid"]));
	 
	 var route = [];
	 
	 if(!IsNull(routeParam))
		 {
		 	$.each(eval(routeParam), function(i,v){
			 	route.push(v);			 
				 });
		 }
	 
	 return route;
	}
	
function initSelcetTableColumn()   {
	$.ajaxSettings.async=false;
	if (typeof (initTableColInner) != 'function') {
		$.get("/mainFrame/trainWeb/userControl/selectTableColumn.jsp",
				function(ret) {
					$("<div id='initTableColInner'></div>").appendTo($("form")[0]);
					$("#initTableColInner").html(ret);
					initTableColInner();
				});
	} else {
		initTableColInner();
	}
	$.ajaxSettings.async=true;
	
		
}
function InitFileform()   {
	$.ajaxSettings.async=false;
	if (typeof (InitFileSourseInner) != 'function') {
		$.get("/mainFrame/trainWeb/userControl/fileSourseComponent.jsp",
				function(ret) {
			
					$("<div id='InitFileSourseInner'></div>").appendTo($("form")[0]);
					$("#InitFileSourseInner").html(ret);
					InitFileSourseInner();
				});
	} else {
		InitFileSourseInner();
	}
	$.ajaxSettings.async=true;
}
// 可复用创建表单
function InitCreateForm(param,callback)   {
	if (typeof (InitCreateFormInner) == 'undefined') {
		$.ajaxSettings.async=false;
		$.get("/mainFrame/commonResource/js/vueComponent/CreateForm.jsp",
				function(ret) {
					$("<div id='InitCreateFormInner'></div>").appendTo($("form")[0]);
					$("#InitCreateFormInner").html(ret);
					renderTemplate(param,callback)
				});
		$.ajaxSettings.async=true;
	} else {
		renderTemplate(param,callback) 
	}
}

function openCreateFormControl(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openCreateFormControl (param,callback);
		return;
	} 
	if (typeof (InitCreateFormInner) == 'undefined') {
		$.get("/mainFrame/commonResource/js/vueComponent/CreateForm.jsp",
				function(ret) {
					$("<div id='openCreateFormInner'></div>").appendTo($("form")[0]);
					$("#openCreateFormInner").html(ret);
					openCreateFormInner(param,callback)
				});
	} else { 
		openCreateFormInner(param,callback)
	}
}

// 学习项目中的进度页面
function openStudyPctProcess(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openStudyPctProcess (param,callback);
		return;
	} 
	if (typeof (openStudyPctProcessInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/studyProjectProcessDlg.jsp",
				function(ret) {
					$("<div id='openStudyPctProcessInner'></div>").appendTo($("form")[0]);
					$("#openStudyPctProcessInner").html(ret);
					openStudyPctProcessInner(param,callback)
				});
	} else { 
		openStudyPctProcessInner(param,callback)
	}
}
// 人才库-学员管理-详情
function openTalentMemberDetail(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openTalentMemberDetail (param,callback);
		return;
	} 
	if (typeof (openTalentMemberDetaiInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/studyProjectProcessDlg.jsp",
				function(ret) {
					$("<div id='openTalentMemberDetaiInner'></div>").appendTo($("form")[0]);
					$("#openTalentMemberDetaiInner").html(ret);
					openTalentMemberDetaiInner(param,callback)
				});
	} else { 
		openTalentMemberDetaiInner(param,callback)
	}
}
// 人才库-人才鉴定结果-详情
function openTalentResultDetail(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openTalentResultDetail (param,callback);
		return;
	} 
	if (typeof (openTalentResultDetailInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/studyProjectProcessDlg.jsp",
				function(ret) {
					$("<div id='openTalentResultDetailInner'></div>").appendTo($("form")[0]);
					$("#openTalentResultDetailInner").html(ret);
					openTalentResultDetailInner(param,callback)
				});
	} else { 
		openTalentResultDetailInner(param,callback)
	}
}

/**可复用表格选择对话框
 * @param url 接口api
 * @param type 对话框类型
 * @param postData 接口传参
 * @param labelList 表格对应的label名及字段 例：[{label:'名称'},{label:'类型'}]
 * @param filterLbale 筛选表单字段 例：[{label:'名称',key:'projectName'}]
 * @param titleDlg 对话框名称
 * @param isMulti false:不展示多选框 'single':单选 'multi':多选
 * @param p 其他额外参数
 * @returns
 */ 
function InitselectTableControl(callBack,url, type , postData, labelList,filterLbale,titleDlg,isMulti,p)   {
	let Multi = isMulti ? isMulti : false
	if (window.location.href != top.location.href) {
		window.parent.InitselectTableControl (callBack,url, type , postData, labelList,filterLbale,titleDlg,Multi,p);
		return;
	} 
	if (typeof (InitselectTableInner) != 'function') {
		$.get("/mainFrame/trainWeb/userControl/selectTableControl.jsp",
				function(ret) {
					$("<div id='InitselectTableInner'></div>").appendTo($("form")[0]);
					$("#InitselectTableInner").html(ret);
					InitselectTableInner(callBack,url, type , postData, labelList,filterLbale,titleDlg,Multi,p);
				});
	} else {
		InitselectTableInner(callBack,url, type , postData, labelList,filterLbale,titleDlg,Multi,p);
	}
}

//打开学历学位申请单对话框
function openApplyADIDlg (option) {
	if (typeof (openApplyADIDlgInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/ApplyADIControl.jsp",
				function(ret) {
					$("<div id='openApplyADIDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyADIDlgInner").html(ret);
					openApplyADIDlgInner(option);
				});
	} else {
		openApplyADIDlgInner(option);
	}
}

//根据目标下拉框ID:targetID,数据类型:IDbrandNode,添加下拉框数据源
function getModelDropDownList(targetID,brandNode){      

	$("#"+targetID).empty();      //清空   
    $.ajax({
    	url: "/mainFrame/CommonResource/queryDataDictionnaryItemsByNodeID",  
		type : "post",
		data : { 'brandNodeID' : brandNode,"token":sGet("token")},
		dataType : "json",
		success : function(data) {	
			  var modelList = data["oList"];   		  
			  if(modelList && modelList.length != 0){   		
					var defaultOpt="<option value=''  selected='selected'>"+getLanguage('auto_626')+"</option>";
					$("#"+targetID).append(defaultOpt);  
				  for(var i=0;i<modelList.length;i++){
                     for(var i=0; i<modelList.length; i++){  
                        var option="<option value="+modelList[i].id+">"+modelList[i].name+"</option>";  //动态添加数据  
                        $("#"+targetID).append(option);  
                    }  
			    } 
			  }
		},
		cache : false,
		async : true,
		error : function(e) {
			
		}
	});
}
/**来自其他课程课件
 * @param param json数组
 * @returns
 */
function openCourseTask_otherCourse (callback,param) {
	if (typeof (openCourseTaskDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/courseSourseDlg.jsp",
				function(ret) {
					$("<div id='openCourseTaskDlgInner'></div>").appendTo( $("form")[0]);
					$("#openCourseTaskDlgInner").html(ret);
					openCourseTaskDlgInner(callback,param);
				});
	} else {
		openCourseTaskDlgInner(callback,param);
	}
}
/**更多成绩排行
 * @param param json数组
 * @returns
 */
function openMoreScoreRank (callback,param) {
	if (typeof (openScoreRankInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/scoreRankComponent.jsp",
				function(ret) {
					$("<div id='openScoreRankInner'></div>").appendTo( $("form")[0]);
					$("#openScoreRankInner").html(ret);
					openScoreRankInner(callback,param);
				});
	} else {
		openScoreRankInner(callback,param);
	}
}

/**更多成绩排行
 * @param param json数组
 * @returns
 */
function openAdminSetDlg (callback,param) {
	if (typeof (AdminSetDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectAdminSet.jsp",
				function(ret) {
					$("<div id='AdminSetDlgInner'></div>").appendTo( $("form")[0]);
					$("#AdminSetDlgInner").html(ret);
					openAdminSetDlgInner(callback,param);
				});
	} else {
		openAdminSetDlgInner(callback,param);
	}
}
/**打开考试操作错误列表
 * @param param json数组
 * @returns
 */
function openMistakeSetDlg (callback,param) {
	if (typeof (MistakeSetDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectMistakeSet.jsp",
				function(ret) {
					$("<div id='MistakeSetDlgInner'></div>").appendTo( $("form")[0]);
					$("#MistakeSetDlgInner").html(ret);
					openMistakeSetDlgInner(callback,param);
				});
	} else {
		openMistakeSetDlgInner(callback,param);
	}
}


function OpenCoursecourseTaskList (  param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenCoursecourseTaskList (param);
		return;
	} 
	
	if (typeof (OpenCoursecourseTaskListInner) == 'undefined') {
		
		 
		$.get("/mainFrame/trainWeb/course/control/courseTaskListUserControl.jsp",
				function(ret) {
					$("<div id='OpenCoursecourseTaskListInner'></div>").appendTo($("form")[0]);
					$("#OpenCoursecourseTaskListInner").html(ret);
					OpenCoursecourseTaskListInner(  param);
				});
		
		 
	} else {
		OpenCoursecourseTaskListInner(  param);
	}
}
function openTaskModalDlg(callback, param)   {
	if (window.location.href != top.location.href) {
		window.parent.openTaskModalDlg (callback, param );
		return;
	} 
	
	if (typeof (openTaskDlg) == 'undefined') {
		 
		$.get("/mainFrame/trainWeb/course/control/addOfflineTask.jsp",
				function(ret) {
					$("<div id='openTaskDlg'></div>").appendTo($("form")[0]);
					$("#openTaskDlg").html(ret);
					openTaskDlgFunc(callback, param);
				});
	} else {
		//document.getElementById("openTaskDlg").remove();
		openTaskDlgFunc(callback, param)
	}
}
function openVirtualTask(callback, param)   {

	if (window.location.href != top.location.href) {
		window.parent.openVirtualTask (callback, param );
		return;
	} 
	
	
	if (typeof (openVirtualTaskDlg) == 'undefined') {
		 
		$.get("/mainFrame/trainWeb/course/control/addHalfVirtualTaskUserControl.jsp",
				function(ret) {
					$("<div id='openVirtualTaskDlg'></div>").appendTo($("form")[0]);
					$("#openVirtualTaskDlg").html(ret);
					openVirtualTaskDlgFunc(callback, param);
				});
	} else {
		//document.getElementById("openTaskDlg").remove();
		openVirtualTaskDlgFunc(callback, param)
	}
}
//上传文件并显示在前端
function showPic(filename,fileitem,filePathObj,picImg) {
	var file = document.getElementById(fileitem).files[0];
	if (IsNull(file)) {
		//$("#"+picImg).hide();//上传为空，不必隐藏
		return;
	}
	var flag = false; //状态
	var arr = [ "jpg", "png", "gif","bmp" ];
	//取出上传文件的扩展名
	var index = filename.lastIndexOf(".");
	var ext = filename.substr(index + 1);
	//循环比较
	for (var i = 0; i < arr.length; i++) {
		if (ext.toLowerCase() == arr[i].toLowerCase()) {
			flag = true; //一旦找到合适的，立即退出循环
			break;
		}
	}
	//条件判断
	if (!flag) {//文件名不合法，不做显示处理
		$("#"+picImg).hide();
		$("#"+fileitem).val("");//清空文件内容
	    return;
	}
	var re = new FileReader();
	re.readAsDataURL(file);
	re.onload = function(re) {
		$("#"+picImg).show();
		$("#"+picImg).attr("src", re.target.result);
	}
	
	
/*	
  var formData = new FormData();
	
  formData.append("fromFile", file);
	$.ajax({
		url : "/mainFrame/CommonResource/uploadTrainHeadFile",
		type : "post",
		data : formData,
		dataType : "json",

		success : function(data) {
			$("#pic-img").show();
			$("#pic-img").attr("src", data["fileUrl"]);
			
			//$("#" + fileitem).val("");//置空文件标签的值
			$("#" + filePathObj).val(data["filePath"]);//保存文件的路径

		},
		cache : false, // 不缓存
		processData : false, // jQuery不要去处理发送的数据
		contentType : false, // jQuery不要去设置Content-Type请求头
		cache : false,
		async : true,
		error : function(data) {
			OpenMsgDlg(data["param"]);
		}
	});*/
}

function enterStudyWaiting(parm) {
	/*console.log("id:" + parm.id + "menid:" + parm.memid + "title:"
			+ parm.title + ",style:" + parm.style);*/
	$("#showStudyWaitingDlg").dialog("close");
	switch (parseInt($(parm).attr("style"))) {
	case 0:
		 
		var route = [{"url":"/mainFrame/trainWeb/TrainClass/myclass.jsp", "title":""+getLanguage('3000_78')+""}];		
		var routeid = guidGenerator();
		sAdd(routeid, JSON.stringify(route));
		clearRoute();
		parent.AddItem("trainWeb/TrainClass/TrainClassDetail.jsp?parentId="+$(parm).attr("parentId") 
				+"&memid="+$(parm).attr("memid")
				+"&routeid="+ routeid
				+"&back=myClass",	 $(parm).attr("title"),true);
		break;
	case 1:
		/* parent.AddItem("trainWeb/course/CourseDetail.jsp?id=" + parm.id
				+ "&memid=" + parm.memid + "&back=course/mycourse"); */
		clearRoute();
		/*parent.AddItem("trainWeb/course/CourseDetail.jsp?id=" + parm.id
				+ "&memid=" + parm.memid + "&back=course/mycourse",
				parm.title, false);*/
		parent.AddItem("trainWeb/course/CourseDetail.jsp?id=" + $(parm).attr("id")
				+ "&memid=" + $(parm).attr("memid") + "&back=course/mycourse",
				$(parm).attr("title"), true);
		break;
	case 2:
		/* 	parent.AddItem("trainWeb/class/questionnaireExam.jsp?id=" + parm.id
					+ "&memid=" + parm.memid + "&back=myquestionnaire"); */

		if ( $(parm).attr("isNotStart") == "1") {
			OpenMsgDlg(getLanguage('auto_725'));
			break;
		}
		if ($(parm).attr("isEnd")  == "1") {
			OpenMsgDlg(getLanguage('auto_726'));
			return;
		}
		clearRoute();
		parent.AddItem("trainWeb/class/questionnaireExam.jsp?id=" + $(parm).attr("id")
				+ "&memid=" + $(parm).attr("memid") + "&back=myquestionnaire",
				$(parm).attr("title"), true);

		break;
	case 3:

		/* if (parm.examinated == true) {
			OpenMsgDlg("禁止补考");
			return;
		}
		var memid = parm.memid;
		var paperId = parm.paperId;
		var parentId = parm.id;
		console.log(memid);
		parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="
				+ parentId + "&memid=" + memid + "&paperId=" + paperId
				+ "&rootId=" + parentId + "&back=myExamination"); */
		var route = [ {
			"url" : "/mainFrame/trainWeb/class/myExamination.jsp",
			"title" : ""+getLanguage('3000_79')+""
		} ];
		var routeid = guidGenerator();
		sAdd(routeid, JSON.stringify(route));
		clearRoute();
		parent.AddItem("trainWeb/class/examinationDetail.jsp?parentId="
				+ 	$(parm).attr("parentId") + "&memid=" + 	$(parm).attr("memid") + "&paperId="
				+ 	$(parm).attr("paperId") + "&routeid=" + routeid + "&rootId="
				+ 	$(parm).attr("parentId") + "&back=myExamination", 	$(parm).attr("title"), true);

		break;

	}
			
}

//课程统计对话框
function openCourseTaskStatistic(param) {
	if (typeof (OpenCourseTaskStatisticInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/course/control/courseTaskStatisticControl.jsp",
				function(ret) {
					$("<div id='OpenCourseTaskStatisticInner'></div>").appendTo( $("form")[0]);
					$("#OpenCourseTaskStatisticInner").html(ret);
					OpenCourseTaskStatisticInner(param);
				});
	} else {
		OpenCourseTaskStatisticInner(param);
	}
}

function turnpage(to, p) {


    var postForm = document.createElement("form"); //表单对象 
    postForm.method = "post";
	postForm.action = to;

	p={...p,"token":sGet("token")};

    for (var k in p) {
        var myInput = document.createElement("input");
        myInput.setAttribute("name", k);
        myInput.setAttribute("value", p[k]);
        postForm.appendChild(myInput);
	}
	
	postForm.setAttribute("enctype","multipart/form-data");//采用二进制的形式发送请求

	document.body.appendChild(postForm);
	 
    
    postForm.submit();
	document.body.removeChild(postForm);


    
}


//班级统计对话框
function openTrainClassTaskStatistic(param) {
	if (typeof (OpenTrainClassTaskStatisticInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/TrainClass/control/trainClassTaskStatisticControl.jsp",
				function(ret) {
					$("<div id='OpenTrainClassTaskStatisticInner'></div>").appendTo( $("form")[0]);
					$("#OpenTrainClassTaskStatisticInner").html(ret);
					OpenTrainClassTaskStatisticInner(param);
				});
	} else {
		OpenTrainClassTaskStatisticInner(param);
	}
}
function OpenExportDlg (param, setConfig) {
	if (typeof (OpenExportDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/userControl/exportUserControl.jsp",
				function(ret) {
					$("<div id='OpenExportDlgInner'></div>").appendTo( $("form")[0]);
					$("#OpenExportDlgInner").html(ret);
					OpenExportDlgInner(param, setConfig);
				});
	} else {
		OpenExportDlgInner(param, setConfig);
	}
}

function OpenexportlevelDlg (callback, param  ) {
	if (typeof (OpenexportlevelDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/userControl/exportUserControlHasDetailLevel.jsp",
				function(ret) {
					$("<div id='OpenexportlevelDlgInner'></div>").appendTo( $("form")[0]);
					$("#OpenexportlevelDlgInner").html(ret);
					OpenexportlevelDlgInner(callback, param );
				});
	} else {
		OpenexportlevelDlgInner(callback, param );
	}
}

 
//打开授课申请单对话框
function openApplyLECDlg (option) {
	if (typeof (openApplyLECDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyLECControl.jsp",
				function(ret) {
					$("<div id='openApplyLECDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyLECDlgInner").html(ret);
					openApplyLECDlgInner(option);
				});
	} else {
		openApplyLECDlgInner(option);
	}
}

// 打开讲师级别晋升申请单对话框
function openApplyLECLevelDlg (option) {
	if (typeof (openApplyLECLevelDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyLECLevelControl.jsp",
				function(ret) {
					$("<div id='openApplyLECLevelDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyLECLevelDlgInner").html(ret);
					openApplyLECLevelDlgInner(option);
				});
	} else {
		openApplyLECLevelDlgInner(option);
	}
}

//打开案例视频申请单对话框
function openApplyVideoDlg (option) {
	if (typeof (openApplyVideoDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyVideoControl.jsp",
				function(ret) {
					$("<div id='openApplyVideoDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyVideoDlgInner").html(ret);
					openApplyVideoDlgInner(option);
				});
	} else {
		openApplyVideoDlgInner(option);
	}
}
//打开培训需求申请
function openApplyTrainRequestDlg (option) {
	if (typeof (openApplyTrainRequestDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyTrainRequestControl.jsp",
				function(ret) {
					$("<div id='openApplyTrainRequestDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyTrainRequestDlgInner").html(ret);
					openApplyTrainRequestDlgInner(option);
				});
	} else {
		openApplyTrainRequestDlgInner(option);
	}
}

//打开视频类别对话框
function OpenSelecteVideo(callback ) {
	if (typeof (OpenSelecteVideoInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectVideoResourcesType.jsp",
				function(ret) {
					$("<div id='OpenSelecteVideoInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteVideoInner").html(ret);
					OpenSelecteVideoInner(callback );
				});
	} else {
		OpenSelecteVideoInner(callback );
	}
}
//获取下一天
function getNextDate(dayStr){
    var dd = new Date(dayStr);
    dd.setDate(dd.getDate()+1);
    var y = dd.getFullYear(); 
    var m = dd.getMonth()+1;//获取当前月份的日期 
    var d = dd.getDate(); 
    return y+"-"+m+"-"+d; 
}

//定时器 删除隐藏的课程任务页面
var g_interval;
function removeCourseTaskPageTimmer() {
	
	g_interval =setInterval(function(){
		
		$("iframe.contentframe").each(function(i,v){
			/* if(!IsNull($(v).attr("cache")) && $(v).attr("cache") != "0")
			{
				$(v).remove(); 	 						
			}*/
            var src= $(v).attr("src");
            if(!IsNull(src) && src.indexOf("trainWeb/course/taskDetail.jsp?courseid") != -1 && !IsNull($(v).css("display")) && $(v).css("display") == 'none'){//删除已经隐藏的课程任务页
            	
            	
            	$(v).attr("src","javascript:false"); //设置页面javascript无效
            	$(v).attr('src', 'about:blank');    	    
            	try{ //清除iframe缓存
                	var iframe = $(v).prop('contentWindow');  	    
            	    iframe.document.write(''); 
            	    iframe.document.clear(); 
                }catch(e){    	
                }           	             	
            	
            	$(v).remove();
            	setTime("");
            }
		})
	}, 2000);
	
}

//返回allIds数组中包含在ids数组中的元素数组
function orderSelarrrow(allIds,ids){
	var orderIds=[];
	 $.each(allIds, function(i,v){
	     if($.inArray(v,ids) != -1){//包含该元素v
	    	 orderIds.push(v);
	     }	 
     });
	 return orderIds;
}
function setTitle(param)
{
	if (window.location.href != top.location.href) {//top.location.href获取主页的地址
		  parent.setTitle(param)
		  return;
	}
}

//打开管理课程对话框
function openCourseMgrDlg(params,callback) {
	if (window.location.href != top.location.href) {
        window.parent.openCourseMgrDlg(params,callback);
        return;
    }
	if (typeof (openCourseMgrDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/courseMgrDlg.jsp",
				function(ret) {
					$("<div id='openCourseMgrDlgInner'></div>").appendTo( $("form")[0]);
					$("#openCourseMgrDlgInner").html(ret);
					openCourseMgrDlgInner(params,callback);
				});
	} else {
		openCourseMgrDlgInner(params,callback);
	}
}

//打开管理班级对话框
function openTrainClassMgrDlg(params,callback) {
	if (window.location.href != top.location.href) {
        window.parent.openTrainClassMgrDlg(params,callback);
        return;
    }
	if (typeof (openTrainClassMgrDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/trainClassMgrDlg.jsp",
				function(ret) {
					$("<div id='openTrainClassMgrDlgInner'></div>").appendTo( $("form")[0]);
					$("#openTrainClassMgrDlgInner").html(ret);
					openTrainClassMgrDlgInner(params,callback);
				});
	} else {
		openTrainClassMgrDlgInner(params,callback);
	}
}

//打开管理考试对话框
function openExaminationMgrDlg(params,callback) {
	if (window.location.href != top.location.href) {
        window.parent.openExaminationMgrDlg(params,callback);
        return;
    }
	if (typeof (openExaminationMgrDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/examinationMgrDlg.jsp",
				function(ret) {
					$("<div id='openExaminationMgrDlgInner'></div>").appendTo( $("form")[0]);
					$("#openExaminationMgrDlgInner").html(ret);
					openExaminationMgrDlgInner(params,callback);
				});
	} else {
		openExaminationMgrDlgInner(params,callback);
	}
}

//打开课程问卷管理对话框
function openCourseQuestionnaireMgrDlg(src,callback) {
	if (window.location.href != top.location.href) {
        window.parent.openCourseQuestionnaireMgrDlg(src,callback);
        return;
    }
	if (typeof (openCourseQuestionnaireMgrDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/courseQuestionnaireMgrDlg.jsp",
				function(ret) {
					$("<div id='openCourseQuestionnaireMgrDlgInner'></div>").appendTo( $("form")[0]);
					$("#openCourseQuestionnaireMgrDlgInner").html(ret);
					openCourseQuestionnaireMgrDlgInner(src,callback);
				});
	} else {
		openCourseQuestionnaireMgrDlgInner(src,callback);
	}
}

// 打开打印预览界面的时候，需要传递一些配置项
function openPrintPage(params, time){
	window.sessionStorage.setItem("print_config_set"+time, JSON.stringify(params, function(key, val) {
		if(typeof val === "function"){
			return val+''
		};
		return val;
	}));
}
function openKnowledgeSelect(callback,param) {
	if (typeof (openSelecteknowledgeInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectFile_Knowledge.jsp",
				function(ret) {
					$("<div id='openSelecteknowledgeInner'></div>").appendTo($("form")[0]);
					$("#openSelecteknowledgeInner").html(ret);
					openSelecteknowledgeInner(callback,param);
				});
	} else {
		openSelecteknowledgeInner(callback,param);
	}
}
/**打开其他任务成绩列表
 * @param callback
 * @param param
 * @returns
 */
function openOtherScoreDlg (callback,param) {
	if (typeof (openScoreRankInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectScore_OtherTask.jsp",
				function(ret) {
					$("<div id='openOtherScoreInner'></div>").appendTo( $("form")[0]);
					$("#openOtherScoreInner").html(ret);
					openOtherScoreInner(callback,param);
				});
	} else {
		openOtherScoreInner(callback,param);
	}
}
/** 格式化时间
 * @param time 时间戳
 * @param fmt 时间格式 默认： yyyy-MM-dd 
 * */
function formatTime(time, fmt) {
	if(time === null){
		return;
	}
	var fmt = fmt ? fmt : 'yyyy-MM-dd';
	var z= {
		M: time.getMonth() +1,
		d: time.getDate(),
		h: time.getHours(),
		m: time.getMinutes(),
		s: time.getSeconds()
	};
	fmt = fmt.replace(/(M+|d+|h+|m+|s+)/g, function(v) {
		return ((v.length > 1? '0' : "") + eval('z.'+v.slice(-1))).slice(-2);
	});
	return fmt.replace(/(y+)/g, function(v){
		return time.getFullYear().toString().slice(-v.length);
	});
}

/**过滤HTML标签
 *  @param msg 含有html标签的字符串
 *  @return 去掉html标签的字符串
 * */
function filterHtmlTag(msg) {
	if(!msg){
		return msg;
	}
	var msg = msg.replace(/<\/?[^>]*>/g,"");
	msg = msg.replace(/[\r\n]/g, "");
	msg = msg.replace(/[ ]/g, "");
	msg = msg.replace(/\ +/g, "");
	msg = msg.replace(/\s+/g, "");
	msg = msg.replace(/\n[\s| | ]*\r/g, "");
	return msg;
}

//打开访客公司
function OpenSelecteVisitorCompany(callback ) {
	if (typeof (OpenSelecteVisitorCompanyInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectVisitorCompany.jsp",
				function(ret) {
					$("<div id='OpenSelecteVisitorCompanyInner'></div>").appendTo(
							$("form")[0]);
					$("#OpenSelecteVisitorCompanyInner").html(ret);
					OpenSelecteVisitorCompanyInner(callback );
				});
	} else {
		OpenSelecteVisitorCompanyInner(callback );
	}
}

//打开培训计划详情对话框
function openTrainPlanStatistic(params) {
		
	if (typeof (OpenTrainPlanStatisticInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/trainPlanStatisticControl.jsp",
				function(ret) {
					$("<div id='OpenTrainPlanStatisticInner'></div>").appendTo( $("form")[0]);
					$("#OpenTrainPlanStatisticInner").html(ret);
					OpenTrainPlanStatisticInner(params);
				});
	} else {
		OpenTrainPlanStatisticInner(params);
	}
}
function preventCourseExamRefreshFunc() {
	//弹出一个提示框
	OpenConfirmDlg(getLanguage("l_0002"), function(data) {
		g_Route.pop();
		var newg_route = g_Route;
		g_RouteVue.data = [];
		g_RouteVue.data = newg_route;
		window.location.reload();
	})
}
function preventExamRefreshFunc() {
	OpenConfirmDlg(getLanguage("l_0002"), function(data) {
		window.location.reload();
	})
}
// keyDown的refresh事件 因为子界面和主界面都要监听keydown事件才可以， 所以这里做统一处理
// 参数：e keydon的时间
// 参数： flag 附件标志位
function refreshKeyDown(e, flag) {
	//考试过程：填空题回车时会刷新报错，因此要禁用填空题enter键的监听 
	if($(e.target).attr('class')?.indexOf('answerplugin') !=-1 && e.keyCode ==13){
		e.preventDefault();
		return
	}
	var showRoute = g_Route[g_Route.length-1];
	if (window.location.href == top.location.href) {

		var k = e.keyCode;
		// 禁止掉ctrl+R； F5； Ctrl+F5；
		if((e.ctrlKey === true && k === 82) || k === 116 || (e.ctrlKey === true && k === 116)){
			var urlArr = showRoute.url.split("?");
			//第一步：判断是否是课程详情
			if(urlArr[0] === "trainWeb/course/taskDetail.jsp"){
				var params = urlArr[1] ? GetRequest("?"+urlArr[1]) : {};
				// 第二步： 查一下是什么任务类型
				if(params.tasktype && params.tasktype === "examinationtask"){
					preventCourseExamRefreshFunc();
					e.returnValue = false;
					e.cancelBubble = true;
					return false;
				}
			// 考试里面的处理  班级考试任务
			}else if(urlArr[0] === "trainWeb/class/examinationDetail.jsp" || urlArr[0] === "/mainFrame/trainWeb/class/examinationDetail.jsp"){
				//第一步: 判断弹窗是否出现了
				if($("#examinationDlg") && $("#examinationDlg").length > 0 && $("#examinationDlg").parent().css("display") === "block"){
					// 第二步： 判断打开的弹窗类型
					var urlArr = $("#examinationDlg_iframe").attr("src").split("?");
					var params = urlArr[1] ? GetRequest("?"+urlArr[1]) : {};
					if(!params.isExercise && params.type && params.type === "forexam"){
						preventExamRefreshFunc();
						e.returnValue = false;
						e.cancelBubble = true;
						return false;
					}
				}
			}
		}
	}else{
		window.top.refreshKeyDown(e);
	}
}

//根据语言项的序号查询获取语言
function queryLanguageByID(targetID){      
	/*PostRequest("/mainFrame/CommonResource/queryLanguageByID",function(data) {
	cback(data["target"]);
    },{ 'targetID' : targetID});	*/	
	
	var target='';
    $.ajax({
    	url: "/mainFrame/CommonResource/queryLanguageByID",  
		type : "post",
		data : { 'targetID' : targetID,"token":sGet("token")},
		dataType : "json",
		success : function(data) {	
			target= data["target"];
		},
		cache : false,
		async : false,//同步加载
		error : function(e) {
		}
	});
    
    return target;
}

var onlyKlgDialog = null //当前是否有最小化的弹框，是否上传完成
// 保证弹窗唯一的方法
function openOnlyDialog (url, params, cb) {
	if(onlyKlgDialog) {
		OpenMsgDlg(getLanguage("z_0698"))
		return;
	}
	if (window.location.href !== top.location.href) {
		window.parent.openOnlyDialog(url, params, cb);
		return;
	}
	// 如果不存在承载元素，则进行创建
	if($("#onlyDialogInner").length < 1){
		$("<div id='openOnlyDepInner'></div>").appendTo($("form")[0]);
	}
	$.get(url, function(ret) {	
		$('#openOnlyDepInner').css('visibility','visible')
		$("#openOnlyDepInner").html(ret);
		initDialog && initDialog(params, cb);
	})


}
/**
 * 打开批量添加资源的弹窗 
 * */
function openBatchAddDlg(params, cb){
	openOnlyDialog("/mainFrame/trainWeb/userControl/BatchAddFile.jsp", params, cb)
}
//转换成
function formatToPromise(param) {
	 
	return new Promise(function(resolve, reject){
		 $.ajax({
			url : param.url,
			type : param.type || 'post',
			data : param.data,
			dataType : "json",
			success : function(data) {
				if(data.result === "Failed"){
					resolve({
						status: "error",
						data: data
					})
				}else{
					resolve({
						status: "success",
						data: data
					})
				}
			},
			cache: false, 
			processData: param.processData || false, 
			contentType: false,  
			async : true,
			error : function(e) {
				resolve({
					status: "error",
					data: e
				})
			}
		});
	})
}
function formatAjaxToPromise(params) {
	params.data["token"] = sGet('token');
	return new Promise(function(resolve, reject){
		 $.ajax({
			url : params.url,
			type : params.type || 'post',
			data : params.data,
			contentType: "application/x-www-form-urlencoded; charset=UTF-8",
			dataType : "json",
			success : function(data) {
				resolve(data)
			},
			cache: false, 
			processData: params.processData || false, 
			async : true,
			error : function(e) {
				reject(e)
			}
		});
	})
}


//根据语言项的序号查询获取语言
function getLanguage(targetID){     
	return sGet(targetID);
}

function getLangCode() {
	var supportLang = ["CN", "EN"];
	// var lang = navigator.language.split("-")[0].toLocaleLowerCase();

	var local = getCookie("local");
	// if(!(supportLang.indexOf(lang) > -1)){
	// 	lang = "EN";
	// }
	// return lang;

	return local == null ? "CN": local;
}
 
function checkVersion(callback){

	var currentVersion=sGet("currentVersion");
	var languageType=sGet("languageType");
	
	var target='';
    $.ajax({
    	url: "/mainFrame/CommonResource/checkWebVersion",  
		type : "post",
		data : { 
			
			"token":sGet("token"),
			'currentVersion' : currentVersion,
			'languageType':languageType
		},
		dataType : "json",
		success : function(data) {	
			
			if(!IsNull(data) && !IsNull(data.languageType)){
				 
				sAdd("currentVersion",data.currentVersion);
				sAdd("languageType",data.languageType);
				sAdd("maxUploadSize",data.maxUploadSize);
				localStorage.setItem("openReserve", data.openReserve)
 				$.each(data.Languages,function(n,v){
					sAdd(v.key,v.value);
				});
				
			}

			sAdd("needCheckPWD",data.needCheckPWD);
			sAdd("loginRegstrMaxLength",data.loginRegstrMaxLength);
			sAdd("loginRegstrMinLength",data.loginRegstrMinLength);
			sAdd("useOneAuth",data.useOneAuth);
			sessionStorage.setItem('showRegister',data.showRegister)

			if(callback){
				callback(data);
			}
		},
		cache : false,
		async : true,//同步加载
		error : function(e) {
		}
	});
 }

//返回时间组件对应的的语言类型
function getDatepickerLanguageType() {
	var lang = getLangCode()
    if(lang && lang.toLocaleLowerCase() === "en"){//英文环境
	   return "en";
    }else{//中文环境
	   return "zh-CN";
    }
}

//加载目标js对应的语言，cnPlg中文后缀，enPlg英文后缀
function loadJSMatchLang (jsUrl,cnPlg,enPlg) {
	var lan= getLangCode();
	var plg="";
	if(lan == 'zh'){
		plg=cnPlg;
	}else{
		plg=enPlg;
	}
	var script = document.createElement('script');
    script.type = "text/javascript";
    script.src = jsUrl+plg;
    document.getElementsByTagName("head")[0].appendChild(script);
}
function asyncLoadJS (url){
	var script = document.createElement('script');
    script.type = "text/javascript";
    script.src = url;
    document.getElementsByTagName("head")[0].appendChild(script);
}

//判断字符是否包含特殊的字符
function containsIllegalChar(tar){
	var illegalArray=[">",">=","=","!=","<","<=","(",")","&&","||","+","-","*","/","#like"];
	var exist=false;
	 $.each(illegalArray, function(i,v){
		 if(tar.indexOf(v)>=0){
				exist= true;
				return false;//结束循环
			}
     });
	return exist;
	
}

// 格式化表格的显示。删除数据导致页面显示错乱的问题
 function formatJqGridPage(table){
	var page = table.jqGrid('getGridParam', 'page');
	var lastPage = table.jqGrid('getGridParam', 'lastpage');
	var showRows = table.jqGrid('getRowData');
	var showRowNum = showRows.length ? showRows.length +1 : 0;
	var selectid = table.jqGrid('getGridParam', 'selarrrow');
	if(page > 1 && page === page && selectid.length >= showRowNum ){
		page = page-1;
		table.jqGrid('setGridParam', {
			page : page
		})
	}
}
 
// compareArray 比较两个数组是否相等（不比较顺序）
 function compareArray(arr, brr) {
	 var flag = true;
	 if(arr.length !== brr.length){
		 flag = false;
	 }else{
		 arr.forEach(function(item){
			 if(brr.indexOf(item) < 0){
				 flag = false
			 }
		 })
	 }
	 return flag;
 }
 
 function resetValidator() {
		validateInit.resetForm();
		var errorDomArr = $(".has-error");
		errorDomArr.each(function() {
			$(this).removeClass("has-error");
		})
	}

 function downloadfileFunc(href) {
	 var alink = document.getElementById("downloadIframe");
	 if(alink){
		 alink.src = href;
	 }else{
		 alink = document.createElement("iframe");
		 alink.id = "downloadIframe";
		 alink.src = href;
		 document.body.appendChild(alink);
	 }
 }
 
 /**
  * 格式化秒
  * @param int  value 总秒数
  * @return string result 格式化后的字符串
  */
 function formatSeconds(value,need) {
	 if(IsNull(value)){
		 return "";
	 }


	 var array=(''+(parseFloat(value).toFixed(2))).split(".");
	 var theTime =parseInt(value);// 需要转换的时间秒 

	 if(theTime < 0){
		 return "";
	 }

	 let needSecond = true
	 if(need !== undefined){
		needSecond = need
	 }

	 var sugx =array.length >1 ?  parseInt(array[1]) : 0;// 获取小数部分
	 
	 var theTime1 = 0;// 分 
	 var theTime2 = 0;// 小时 
	 var theTime3 = 0;// 天
	 if(theTime >= 60) { 
		 theTime1 = parseInt(theTime/60); 
		 theTime = parseInt(theTime%60); 
		 if(theTime1 >= 60) { 
			 theTime2 = parseInt(theTime1/60); 
			 theTime1 = parseInt(theTime1%60); 
			 if(theTime2 >= 24){
				 //大于24小时
				 theTime3 = parseInt(theTime2/24);
				 theTime2 = parseInt(theTime2%24);
			 }
		 } 
	 } 
	 var result = '';
	 if(sugx  !== 0 && !IsNull(sugx)){
		 result ="."+sugx;
 	 } 
	 
	 var sencond = parseInt(theTime);
	 sencond= sencond > 9 ? sencond : "0"+sencond;
	 result =  sencond +result;

	 var minutes= parseInt(theTime1);
	 minutes = minutes > 9 ? minutes : "0"+minutes;
	 result = minutes+":"+result; 

	 var hours= parseInt(theTime2);
	 hours = hours > 9 ? hours : "0"+hours;
	 result =hours+":"+result; 
	
	 if(theTime3 > 0) { 
		 result = parseInt(theTime3)+getLanguage("auto_2706") +
		 parseInt(hours)+getLanguage("auto_2365") +
		 parseInt(minutes)+getLanguage("auto_2792") +
		 (needSecond ? parseInt(sencond)+getLanguage("z_0074") :''); 
	 }
	 return result; 
 }
 
/*
 * 提示重复的编号信息，弹出选择对话框，用户是否覆盖重复的编号
 * lastData:上一次post请求的data,
 * postUrl：post的url,
 * postParam:post请求参数
 * parentDlgCallback：post成功后的回调函数
 * 
 * */
 function coveredQuestionCodeFunc(lastData,postUrl,postParam,parentDlgCallback){
	
		if(lastData["param"].indexOf( getLanguage("auto_1441") ) != -1){							
			OpenConfirmDlg("<p style='color: #f90606;'>"+getLanguage("z_0075")+"<p>"+lastData["param"], function(ret){

				var  canCovered = "1";
				  if(ret != g_cancle){//覆盖
					  canCovered="1";
				  }else{//不覆盖
					  canCovered="0";
				  }
				  postParam={...postParam , canCovered:canCovered};
				  
				  PostRequest(postUrl,
							function(data) {

								if (data["result"] == 'Failed') {
								
									OpenMsgDlg(data["param"]);		
								}else{
									/*parentDlg.dialog("close");
									reload();*/	
									if(parentDlgCallback != null){
										parentDlgCallback();
									}
								}											

							}, postParam);
				  
			 }, {"needCancleBack":true}, true);
		}else{
			OpenMsgDlg(lastData["param"]);
		}
 }
 
 //打开资源文件版本对话框
 function openSelecteResourceVession(callback,param) {
	 
		if (typeof (openSelecteResourceVessionInner) == 'undefined') {
			$.get("/mainFrame/trainWeb/userControl/selectResourceVession.jsp",
					function(ret) {
						$("<div id='openSelecteResourceVessionInner'></div>").appendTo( $("form")[0]);
						$("#openSelecteResourceVessionInner").html(ret);
						openSelecteResourceVessionInner(callback,param);
					});
		} else {
			openSelecteResourceVessionInner(callback,param);
		}
	}
//打开培训体系详细状态
function openSelecteInductSystem(callback,param) {
	 
	if (typeof (openSelecteInductSystemInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/inductionTrain/trainSystemDetail.jsp",
				function(ret) {
					$("<div id='openSelecteInductSystemInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteInductSystemInner").html(ret);
					openSelecteInductSystemInner(callback,param);
				});
	} else {
		openSelecteInductSystemInner(callback,param);
	}
}
//选择课程体系
function selecteInductInner(callback ) {
	if (typeof (OpenSelecteInductInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/inductionTrain/inductSelect.jsp",
				function(ret) {
					$("<div id='OpenSelecteInductInner'></div>").appendTo($("form")[0]);
					$("#OpenSelecteInductInner").html(ret);
					OpenSelecteInductInner(callback );
				});
	} else {
		OpenSelecteInductInner(callback );
	}
}
//选择题库
function selecteRepoInner(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.selecteRepoInner (callback,param);
		return;
	} 
	if (typeof (OpenSelecteRepoInner) == 'undefined') {
		
		$.get("/mainFrame/trainWeb/authority/repoSelect.jsp",
				function(ret) {
					$("<div id='OpenSelecteRepoInner'></div>").appendTo($("form")[0]);
					$("#OpenSelecteRepoInner").html(ret);
					OpenSelecteRepoInner(callback );
				});
	} else {
		OpenSelecteRepoInner(callback );
	}
}

//打开调度方式对话框
function openSelecteCronsTask(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteCronsTask (callback,param );
		return;
	}
	if (typeof (openCronsTaskMgrDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/cronb/selectCronTask.jsp",
				function(ret) {
					$("<div id='openCronsTaskMgrDlgInner'></div>").appendTo( $("form")[0]);
					$("#openCronsTaskMgrDlgInner").html(ret);
					openCronsTaskMgrDlgInner(callback,param);
				});
	} else {
		openCronsTaskMgrDlgInner(callback,param);
	}
}
 
//打开培训实施计划申请单
function openApplyImplementPlanDlg (option) {
 
	if (typeof (openApplyImplementPlanDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyImplementPlanUserControl.jsp",
				function(ret) {
					$("<div id='openApplyImplementPlanDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyImplementPlanDlgInner").html(ret);
					openApplyImplementPlanDlgInner(option);
				});
	} else {
		openApplyImplementPlanDlgInner(option);
	}
}

//打开培训计划申请表中的培训计划列表对话框
function openSelecteTrainPlanInTableDlg (option,params) {
 
	if (typeof (openselectTrainPlanInTableInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainPlanInTabe.jsp",
				function(ret) {
					$("<div id='openselectTrainPlanInTableInner'></div>").appendTo( $("form")[0]);
					$("#openselectTrainPlanInTableInner").html(ret);
					openselectTrainPlanInTableInner(option,params);
				});
	} else {
		openselectTrainPlanInTableInner(option,params);
	}
}

//打开培训实施计划表对话框
function OpenselecteTrainImpPaln(callback,param={}) {
	if (window.location.href != top.location.href) {
		window.parent.OpenselecteTrainImpPaln (callback,param);
		return;
	}
	if (typeof (OpenselecteTrainImpPlanInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainImplementPlan.jsp",
				function(ret) {
					$("<div id='OpenselecteTrainImpPlanInner'></div>").appendTo( $("form")[0]);
					$("#OpenselecteTrainImpPlanInner").html(ret);
					OpenselecteTrainImpPlanInner(callback,param);
				});
	} else {
		OpenselecteTrainImpPlanInner(callback,param);
	}
}


 
//打开培训计划更改申请单
function openApplyChangePlanDlg (option) {
 
	if (typeof (openApplyChangePlanDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyChangePlanUserControl.jsp",
				function(ret) {
					$("<div id='openApplyChangePlanDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyChangePlanDlgInner").html(ret);
					openApplyChangePlanDlgInner(option);
				});
	} else {
		openApplyChangePlanDlgInner(option);
	}
}

//打开培训实施计划更改申请单
function openApplyChangeImpPlanDlg (option) {
 
	if (typeof (openApplyChangeImpPlanDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyChangeImpPlanUserControl.jsp",
				function(ret) {
					$("<div id='openApplyChangeImpPlanDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyChangeImpPlanDlgInner").html(ret);
					openApplyChangeImpPlanDlgInner(option);
				});
	} else {
		openApplyChangeImpPlanDlgInner(option);
	}
}

//打开培训计划中的班级对话框
function openSelecteClassInTrainPlan(callback,target) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteClassInTrainPlan (callback,{"planId": $(target).attr("planId"),"type":"class"} );
		return;
	}
	if (typeof (openSelecteClassInTrainPlanInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectClassInTrainPlan.jsp",
				function(ret) {
					$("<div id='openSelecteClassInTrainPlanInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteClassInTrainPlanInner").html(ret);
					openSelecteClassInTrainPlanInner(callback,{"planId": $(target).attr("planId"),"type":"class"});
				});
	} else {
		openSelecteClassInTrainPlanInner(callback,{"planId": $(target).attr("planId"),"type":"class"});
	}
}

//打开培训计划中的课程对话框
function openSelecteCourseInTrainPlan(callback,target) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteCourseInTrainPlan (callback,{"planId": $(target).attr("planId"),"type":"course"} );
		return;
	}
	if (typeof (openSelecteCourseInTrainPlanInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectCourseInTrainPlan.jsp",
				function(ret) {
					$("<div id='openSelecteCourseInTrainPlanInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteCourseInTrainPlanInner").html(ret);
					openSelecteCourseInTrainPlanInner(callback,{"planId": $(target).attr("planId"),"type":"course"});
				});
	} else {
		openSelecteCourseInTrainPlanInner(callback,{"planId": $(target).attr("planId"),"type":"course"});
	}
}

//打开培训计划中的培训实施计划二级表格对话框
function openSelectTrainPlanActiveTable(callback,target) {
	if (window.location.href != top.location.href) {
		window.parent.openSelectTrainPlanActiveTable (callback,{"planId": $(target).attr("planId")} );
		return;
	}
	if (typeof (openSelectTrainPlanActiveTableInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTrainPlanActiveTable.jsp",
				function(ret) {
					$("<div id='openSelectTrainPlanActiveTableInner'></div>").appendTo( $("form")[0]);
					$("#openSelectTrainPlanActiveTableInner").html(ret);
					openSelectTrainPlanActiveTableInner(callback,{"planId": $(target).attr("planId")});
				});
	} else {
		openSelectTrainPlanActiveTableInner(callback,{"planId": $(target).attr("planId")});
	}
}

//打开培训计划中的培训拆解计划项目三级表格对话框
function openSelectImpPlanDetailTable(callback,target) {
	if (window.location.href != top.location.href) {
		window.parent.openSelectImpPlanDetailTable (callback,{"planId": $(target).attr("planId")} );
		return;
	}
	if (typeof (openSelectImpPlanDetailTableInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectImpPlanDetailTable.jsp",
				function(ret) {
					$("<div id='openSelectImpPlanDetailTableInner'></div>").appendTo( $("form")[0]);
					$("#openSelectImpPlanDetailTableInner").html(ret);
					openSelectImpPlanDetailTableInner(callback,{"planId": $(target).attr("planId")});
				});
	} else {
		openSelectImpPlanDetailTableInner(callback,{"planId": $(target).attr("planId")});
	}
}

//打开二维码下载对话框
// function OpenOrCodeDlg(callBack)   {
// 	if (window.location.href != top.location.href) {
// 		window.parent.OpenOrCodeDlg(callBack);
// 		return;
// 	} 
 
// 	if (typeof (openSelecteAppInner) == 'undefined') {
		
//  		$.get("/mainFrame/mainFrame/userControl/showAppDlg.jsp",
// 				function(ret) {
// 					$("<div id='openSelecteAppInner'></div>").appendTo($("form")[0]);
// 					$("#openSelecteAppInner").html(ret);
// 					openSelecteAppInner(callBack);
// 				});
//  	} else {
// 		openSelecteAppInner(callBack);
// 	}
// }


//打开电子签名对话框
function OpenSignDlg(callBack,closecallBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenSignDlg(callBack,closecallBack,param);
		return;
	} 
 
	if (typeof (openSelecteSignInner) == 'undefined') {
		
 		$.get("/mainFrame/trainWeb/userControl/showSignDlg.jsp",
				function(ret) {
					$("<div id='openSelecteSignInner'></div>").appendTo($("form")[0]);
					$("#openSelecteSignInner").html(ret);
					openSelecteSignInner(callBack,closecallBack,param);
				});
 	} else {
		openSelecteSignInner(callBack,closecallBack,param);
	}
}

//打开讲师课程任务点评详情对话框
function OpenLectCommentsDetailsDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenLectCommentsDetailsDlg(callBack,param);
		return;
	} 
	if (typeof (OpenLectDetailsInner) == 'undefined') {
		
 		$.get("/mainFrame/trainWeb/course/control/courseLecCommentsDetail.jsp",
				function(ret) {
					$("<div id='OpenLectDetailsInner'></div>").appendTo($("form")[0]);
					$("#OpenLectDetailsInner").html(ret);
					OpenLectDetailsInner(callBack,param);
				});
 	} else {
		OpenLectDetailsInner(callBack,param);
	}
}

//查看任务版本详情
function OpenSelectTaskFileVessionDetail(callback,param={}) {
	if (window.location.href != top.location.href) {
		window.parent.OpenSelectTaskFileVessionDetail (callback,param);
		return;
	}
	if (typeof (OpenSelectTaskFileVessionDetailInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectTaskFileVessionDetail.jsp",
				function(ret) {
					$("<div id='OpenSelectTaskFileVessionDetailInner'></div>").appendTo( $("form")[0]);
					$("#OpenSelectTaskFileVessionDetailInner").html(ret);
					OpenSelectTaskFileVessionDetailInner(callback,param);
				});
	} else {
		OpenSelectTaskFileVessionDetailInner(callback,param);
	}
}


//打开教师对话框
function OpenAddOrEditTeacherSelecte(callback, param = {}) {
	if (window.location.href != top.location.href) {
		window.parent.OpenAddOrEditTeacherSelecte(callback, param);
		return;
	}
	if (typeof (addOrEditSelecteTeacherInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/addOrEditTeacherDlg.jsp",
			function (ret) {
				$("<div id='addOrEditSelecteTeacherInner'></div>").appendTo($("form")[0]);
				$("#addOrEditSelecteTeacherInner").html(ret);
				addOrEditSelecteTeacherInner(callback, param);
			});
	} else {
		addOrEditSelecteTeacherInner(callback, param);
	}
}

//打开添加培训机构/培训场地对话框
function OpenAddOrEditTrainInstu(callback, param = {}) {
	if (window.location.href != top.location.href) {
		window.parent.OpenAddOrEditTrainInstu(callback, param);
		return;
	}
	if (typeof (addOrEditTrainInstuInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/addOrEditTrainInstuDlg.jsp",
			function (ret) {
				$("<div id='addOrEditTrainInstuInner'></div>").appendTo($("form")[0]);
				$("#addOrEditTrainInstuInner").html(ret);
				addOrEditTrainInstuInner(callback, param);
			});
	} else {
		addOrEditTrainInstuInner(callback, param);
	}
}


//打开导入模板对话框
function openImportModuleDlg (callback, param = {}) {
 
	if (typeof (OpenImportDlgInner) == 'undefined') {
		$.get("/mainFrame/commonResource/userControl/importModuleControl.jsp",
				function(ret) {
					$("<div id='OpenImportDlgInner'></div>").appendTo( $("form")[0]);
					$("#OpenImportDlgInner").html(ret);
					OpenImportDlgInner(callback, param);
				});
	} else {
		OpenImportDlgInner(callback, param);
	}
}

//打开课程任务评价对话框
function  openCourseTaskCommentDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.openCourseTaskCommentDlg (callBack,param);
		return;
	} 
	
	if (typeof (openselecteCourseTaskComInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/selectCourseTaskComment.jsp",
				function(ret) {
					$("<div id='openselecteCourseTaskComInner'></div>").appendTo($("form")[0]);
					$("#openselecteCourseTaskComInner").html(ret);
					openselecteCourseTaskComInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		openselecteCourseTaskComInner(callBack,param);
	}
}
function  openSelecteCourseTask(callBack,param)   {

	if (window.location.href != top.location.href) {
		window.parent.openSelecteCourseTask (callBack,param);
		return;
	} 
	
	if (typeof (openSelecteCourseTaskInner) == 'undefined') {

		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/course/control/selCourseTasks.jsp",
				function(ret) {
					$("<div id='openSelecteCourseTaskInner'></div>").appendTo($("form")[0]);
					$("#openSelecteCourseTaskInner").html(ret);
					openSelecteCourseTaskInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		openSelecteCourseTaskInner(callBack,param);
	}
}

//打开课程讲师评价对话框
function  openCourseTeacherCommentDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.openCourseTeacherCommentDlg (callBack,param);
		return;
	} 
	
	if (typeof (openselectecourseTeacherComInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/selectCourseTeacherComment.jsp",
				function(ret) {
					$("<div id='openselectecourseTeacherComInner'></div>").appendTo($("form")[0]);
					$("#openselectecourseTeacherComInner").html(ret);
					openselectecourseTeacherComInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		openselectecourseTeacherComInner(callBack,param);
	}
}
//打开课程讲师评价--详情对话框
function  openTeacherCommentDetailDlg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.openTeacherCommentDetailDlg (callBack,param);
		return;
	} 
	
	if (typeof (openCourseTeacherComDetailInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/teacherCommentDetail.jsp",
				function(ret) {
					$("<div id='openCourseTeacherComDetailInner'></div>").appendTo($("form")[0]);
					$("#openCourseTeacherComDetailInner").html(ret);
					openCourseTeacherComDetailInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		openCourseTeacherComDetailInner(callBack,param);
	}
}

//动态设置表格多选和单选状态
function setJqgridSelection(dialogid,tableid, param) {
	
	$("#" + tableid).jqGrid({ "multiselect": param ? param.multiselect == true : false });

	var gv_table = "gview_" + tableid;
	var dlg_select = dialogid + "_selectInfoWrap";

	if (param && param.multiselect == true) {
		$('#' + tableid).jqGrid('showCol', 'cb');
		$("#" + gv_table + " .cbox").removeAttr("disabled");
		var infowidth = (getClientWidth()/1.1 - 600 - 20);
		$('#' + tableid).setGridWidth(infowidth * 0.98);
		$("#" + dlg_select).show();
	} else {
		$('#' + tableid).jqGrid('hideCol', 'cb');
		var infowidth = (getClientWidth()/1.1 - 20);
		$('#' + tableid).setGridWidth(infowidth*0.98);
		$("#" + dlg_select).hide();

	}

}


//全部替换字符串
function replaceAllTarget(val,p1,p2){
	var reg=new RegExp(p1,"g");//g表示全部替换
	return val.replace(reg,p2);
}


//返回特定格式的编码字符串
function getShowTargetCode(ideStr) {

	//var datetime = new Date();

	// var tm = datetime.getMonth() + 1 < 10 ? "0" + (datetime.getMonth() + 1) : datetime.getMonth() + 1;
	// var day = datetime.getDate() < 10 ? "0" + datetime.getDate() : datetime.getDate();
	// var hour = datetime.getHours()< 10 ? "0" + datetime.getHours() : datetime.getHours();
	// var minute = datetime.getMinutes()< 10 ? "0" + datetime.getMinutes() : datetime.getMinutes();
	// var second = datetime.getSeconds()< 10 ? "0" + datetime.getSeconds() : datetime.getSeconds();
	/*
	%tY 4位数的年份
	%ty 2位数的年份
	%tm 月份
	%td 一个月的某一天(01~31)
	%tj 一年中的第几天
	%tH 24制小时(00~23)
	%tl 12制小时(01~12)
	%tM 分钟(00~59)
	%tS 秒(00~59)
	%tF 年-月-日
	%tD 月/日/年
	%tR 时:分
	%tT 时:分:秒
	%dno 表单日编号
	%no 编号
	*/

	var tY = "2022";//""+datetime.getFullYear();
	var ty = tY.substring(tY.length-2);
	var tm = "01";
	var td = "02";
	var tj = "2";
	var tH = "13";
	var tl = "01";
	var tM = "30";
	var tS = "45";
	var tF = tY + "-" + tm + "-" + td;
	var tD = tm + "/" + td + "/" + ty;
	var tR = tH + ":" + tM;
	var tT = tH + ":" + tM + ":" + tS;

	var dateParams = {
		tY: tY,
		ty: ty,
		tm: tm,
		td: td,
		tj: tj,
		tH: tH,
		tl: tl,
		tM: tM,
		tS: tS,
		tF: tF,
		tD: tD,
		tR: tR,
		tT: tT,
		dno: 1,
		no: 1,
	};

	if(ideStr.indexOf("%no") == -1 ){//字符串不包含编码的位置，则默认在最后添加编号
		ideStr =ideStr+ dateParams.no;
	}


	
	var str = replaceAllTarget(ideStr,"%tY", dateParams.tY);
	str = replaceAllTarget(str,"%ty", dateParams.ty);
	str = replaceAllTarget(str,"%tm", dateParams.tm);
	str = replaceAllTarget(str,"%td", dateParams.td);
	str = replaceAllTarget(str,"%tj", dateParams.tj);
	str = replaceAllTarget(str,"%tH", dateParams.tH);
	str = replaceAllTarget(str,"%tl", dateParams.tl);
	str = replaceAllTarget(str,"%tM", dateParams.tM);
	str = replaceAllTarget(str,"%tS", dateParams.tS);
	str = replaceAllTarget(str,"%tD", dateParams.tD);
	str = replaceAllTarget(str,"%tF", dateParams.tF);
	str = replaceAllTarget(str,"%tR", dateParams.tR);
	str = replaceAllTarget(str,"%tT", dateParams.tT);
	str = replaceAllTarget(str,"%dno", dateParams.dno);
	str = replaceAllTarget(str,"%no", dateParams.no);

	return str;
}

//打开考试抓拍图片对话框
function  openExamSnapDetaillg(callBack,param)   {
	if (window.location.href != top.location.href) {
		window.parent.openExamSnapDetaillg (callBack,param);
		return;
	} 
	
	if (typeof (showSnapDetailDlgInner) == 'undefined') {
		
		$.ajaxSettings.async=false;
		$.get("/mainFrame/trainWeb/userControl/showSnapDetailDlg.jsp",
				function(ret) {
					$("<div id='showSnapDetailDlgInner'></div>").appendTo($("form")[0]);
					$("#showSnapDetailDlgInner").html(ret);
					showSnapDetailDlgInner(callBack,param);
				});
		
		$.ajaxSettings.async=true;
	} else {
		showSnapDetailDlgInner(callBack,param);
	}
}

//判断ip地址的合法性
function checkIPAddress(value){
    var exp=/^(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])\.(\d{1,2}|1\d\d|2[0-4]\d|25[0-5])$/;
    var reg = value.match(exp);
    if(reg==null){
     return false;
	}
	return true;
}

// 打开聊天室对话框
function OpenWebchatDlg(params,callBack)   {
	if (window.location.href != top.location.href) {
		window.parent.OpenWebchatDlg(params,callBack);
		return;
	} 
 
	if (typeof (openSelecteWebchatInner) == 'undefined') {
		
 		$.get("/mainFrame/mainFrame/userControl/showWebchatDlg.jsp",
				function(ret) {
					$("<div id='openSelecteWebchatInner'></div>").appendTo($("form")[0]);
					$("#openSelecteWebchatInner").html(ret);
					openSelecteWebchatInner(params,callBack);
				});
 	} else {
		openSelecteWebchatInner(params,callBack);
	}
}

//获取webchat地址
function getChatServerUrl(callBack){
	 
	PostRequest("CommonResource/GetWebchatDetails",   function(data){
		if(data.xmppServer !== undefined){
			sAdd("chatServerUrl",data.xmppServer);
		}
		if(data.activeOpenfireServer !== undefined){
			sAdd("activeOpenfireServer",data.activeOpenfireServer);
		}
		if(callBack){
			callBack();
		}
	});
 
}


//打开聊天室页面
function enterChartCerterPagefun(params={}){
	
	PostRequest("/mainFrame/trainWeb/Course/getUserWebChatDetail",   function(data){
		if(data.result == "success"){

		var detailObj=JSON.parse(data.param);

		var openUrl=detailObj.inverseServerUrl;
		var parmEnCode=window.btoa("domain="+detailObj.domain+"&ucode="+escape(detailObj.pwd)+"&bSHttpType=https&bSHttpIP="+detailObj.domain+"&bSHttpPort="+detailObj.inversePort+"&jid="+escape(detailObj.jid)+"&roomids="+escape(detailObj.rooms));
		window.open(openUrl+"?"+parmEnCode, "_blank"); 	
		}
	   
   },params);
}
//问卷列表
//需求上报列表

//video初始化监听事件
function initVideo(){
	var videos = document.getElementsByTagName('video');//获取所有video
		//循环给所有video添加监听事件 当前的video开始播时  调用pauseAll 将当前播放的video的索引传值过去
		for (var i = videos.length - 1; i >= 0; i--) {
			(function(n){
				videos[n].addEventListener('play',function(){
					pauseAll(n);
				})
			})(i)
		}
		//接收调用传来的索引 循环所有video 索引与传来的索引不相同的 暂停 重载
		function pauseAll(index){
			for (var j = videos.length - 1; j >= 0; j--) {
				if (j!=index){
					videos[j].pause();
					//videos[j].load();
				}
			}
		};
 }

 //学习项目申请单
 function openApplyAddSgroupDlg  (option) {
	 
	if (typeof (openApplyAddSgroupDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyAddSgroupTableUserControl.jsp",
				function(ret) {
					$("<div id='openApplyAddSgroupDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyAddSgroupDlgInner").html(ret);
					openApplyAddSgroupDlgInner(option);
				});
	} else {
		openApplyAddSgroupDlgInner(option);
	}
}

//技能人才培训申请
function openApplyAddSkillTalentDlg  (option) {
	 
	if (typeof (openApplyAddSkillTalentDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyAddSkillTableUserControl.jsp",
				function(ret) {
					$("<div id='openApplyAddSkillTalentDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyAddSkillTalentDlgInner").html(ret);
					openApplyAddSkillTalentDlgInner(option);
				});
	} else {
		openApplyAddSkillTalentDlgInner(option);
	}
}

//人才库证书申请(批阅单)
function openTalentTableReviewDlg  (option) {
	 
	if (typeof (openTalentTableReviewDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/checkTalentControl.jsp",
				function(ret) {
					$("<div id='openTalentTableReviewDlgInner'></div>").appendTo( $("form")[0]);
					$("#openTalentTableReviewDlgInner").html(ret);
					openTalentTableReviewDlgInner(option);
				});
	} else {
		openTalentTableReviewDlgInner(option);
	}
}


function setTimeInner(data)
{
	
	if(IsNull(data)){
		$("#time").css("left","8px");
	    $("#time").css("top","53px");
		$("#time").hide();
	}else{
	  
	    $("#time").show();
		$("#time").html(data);
	}
}

//修改密码对话框
function openEditPswDlg  (option) {
	 
	if (typeof (openEditPswDlgInner) == 'undefined') {
		$.get("/mainFrame/mainFrame/userControl/editPassWordDlg.jsp",
				function(ret) {
					$("<div id='openEditPswDlgInner'></div>").appendTo( $("form")[0]);
					$("#openEditPswDlgInner").html(ret);
					openEditPswDlgInner(option);
				});
	} else {
		openEditPswDlgInner(option);
	}
}

// DES加密
function encrypt(plaintext){
	const key = CryptoJS.enc.Utf8.parse('SUPCONOTSWEB4DES'); // 密钥，必须为 8 字符的字符串或字节数组

	// 进行 DES 加密
	const encrypted = CryptoJS.DES.encrypt(plaintext, key, {
		mode: CryptoJS.mode.ECB, // ECB 模式
		padding: CryptoJS.pad.Pkcs7 // 使用 Pkcs7 填充
	});
	
	return encrypted.toString()
}

// 人才鉴定结果-证书数量
function openCerNumControlDlg(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openCerNumControlDlg (param,callback);
		return;
	} 
	if (typeof (openCerNumControlInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/talent/certNumControl.jsp",
				function(ret) {
					$("<div id='openCerNumControlInner'></div>").appendTo($("form")[0]);
					$("#openCerNumControlInner").html(ret);
					openCerNumControlInner(param,callback)
				});
	} else { 
		openCerNumControlInner(param,callback)
	}
}

function openCerNumControlInnerDlg(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openCerNumControlInnerDlg (param,callback);
		return;
	} 
	if (typeof (openCerNumControlDialogInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/talent/certNumControl.jsp",
				function(ret) {
					$("<div id='openCerNumControlDialogInner'></div>").appendTo($("form")[0]);
					$("#openCerNumControlDialogInner").html(ret);
					openCerNumControlDialogInner(param,callback)
				});
	} else { 
		openCerNumControlDialogInner(param,callback)
	}
}

// 武汉石化使用帮助
function openWuHanHelp(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openWuHanHelp (param,callback);
		return;
	} 
	if (typeof (openWuHanHelpInner) == 'undefined') {
		$.get("/mainFrame/mainFrame/userControl/operHelp.jsp",
				function(ret) {
					$("<div id='openWuHanHelpInner'></div>").appendTo($("form")[0]);
					$("#openWuHanHelpInner").html(ret);
					openWuHanHelpInner(param,callback)
				});
	} else { 
		openWuHanHelpInner(param,callback)
	}
}

// 简易版考试--考生录入
function openStudentMgrSimpleDlg(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openStudentMgrSimpleDlg (param,callback);
		return;
	}
	if (typeof (openStudentMgrSimpleDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/control/studentMgrControl.jsp",
				function(ret) {
					$("<div id='openStudentMgrSimpleDlgInner'></div>").appendTo($("form")[0]);
					$("#openStudentMgrSimpleDlgInner").html(ret);
					openStudentMgrSimpleDlgInner(param,callback)
				});
	} else { 
		openStudentMgrSimpleDlgInner(param,callback)
	}
}

// 考生在线验证--填写验证码
function openCaptchaControlDlg(param,callback)   {

	if (window.location.href != top.location.href) {
		window.parent.openCaptchaControlDlg (param,callback);
		return;
	}
	if (typeof (openCaptchaControlDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/captchaControl.jsp",
				function(ret) {
					$("<div id='openCaptchaControlDlgInner'></div>").appendTo($("form")[0]);
					$("#openCaptchaControlDlgInner").html(ret);
					openCaptchaControlDlgInner(param,callback)
				});
	} else { 
		openCaptchaControlDlgInner(param,callback)
	}
}

// 考试成绩报表详情（考试考生详情）
function openExamReportDeatilDlg(callback,param)   {

	if (window.location.href != top.location.href) {
		window.parent.openExamReportDeatilDlg (callback,param);
		return;
	}
	if (typeof (openExamReportDeatilDlgInne) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/examReportDeatilControl.jsp",
				function(ret) {
					$("<div id='openExamReportDeatilDlgInne'></div>").appendTo($("form")[0]);
					$("#openExamReportDeatilDlgInne").html(ret);
					openExamReportDeatilDlgInne(callback,param)
				});
	} else { 
		openExamReportDeatilDlgInne(callback,param)
	}
}

// 新增或编辑积分
function openPointsControl(callback,param)   {

	if (window.location.href != top.location.href) {
		window.parent.openPointsControl (callback,param);
		return;
	}
	if (typeof (openPointsControlInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/points/control/addOrEditPointsDlg.jsp",
				function(ret) {
					$("<div id='openPointsControlInner'></div>").appendTo($("form")[0]);
					$("#openPointsControlInner").html(ret);
					openPointsControlInner(callback,param)
				});
	} else { 
		openPointsControlInner(callback,param)
	}
}

// 新增或编辑商品（积分商品）
function openAddGoodsControl(callback,param)   {

	if (window.location.href != top.location.href) {
		window.parent.openAddGoodsControl (callback,param);
		return;
	}
	if (typeof (openAddGoodsControlInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/points/control/addOrEditGoodsDlg.jsp",
				function(ret) {
					$("<div id='openAddGoodsControlInner'></div>").appendTo($("form")[0]);
					$("#openAddGoodsControlInner").html(ret);
					openAddGoodsControlInner(callback,param)
				});
	} else { 
		openAddGoodsControlInner(callback,param)
	}
}

// 新增或编辑积分规则
function openPointsRulesControl(callback,param)   {

	if (window.location.href != top.location.href) {
		window.parent.openPointsRulesControl (callback,param);
		return;
	}
	if (typeof (openPointsRulesControlInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/points/control/addPointsRulesDlg.jsp",
				function(ret) {
					$("<div id='openPointsRulesControlInner'></div>").appendTo($("form")[0]);
					$("#openPointsRulesControlInner").html(ret);
					openPointsRulesControlInner(callback,param)
				});
	} else { 
		openPointsRulesControlInner(callback,param)
	}
}

// 选择学习项目
function openSelecteStudyGroup(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteStudyGroup (callback ,param);
		return;
	}
	if (typeof (openSelecteStudyGroupInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectStudyGroup.jsp",
				function(ret) {
					$("<div id='openSelecteStudyGroupInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteStudyGroupInner").html(ret);
					openSelecteStudyGroupInner(callback,param);
				});
	} else {
		openSelecteStudyGroupInner(callback,param);
	}
}

// 选择技能人才培训
function openSelecteSKill(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelecteSKill (callback ,param);
		return;
	}
	if (typeof (openSelecteSkillInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectSkillControl.jsp",
				function(ret) {
					$("<div id='openSelecteSkillInner'></div>").appendTo( $("form")[0]);
					$("#openSelecteSkillInner").html(ret);
					openSelecteSkillInner(callback,param);
				});
	} else {
		openSelecteSkillInner(callback,param);
	}
}

function openSelectePractice(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openSelectePractice (callback ,param);
		return;
	}
	if (typeof (openSelectePracticeInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/selectPractice.jsp",
				function(ret) {
					$("<div id='openSelectePracticeInner'></div>").appendTo( $("form")[0]);
					$("#openSelectePracticeInner").html(ret);
					openSelectePracticeInner(callback,param);
				});
	} else {
		openSelectePracticeInner(callback,param);
	}
}


//竞赛申请
function openApplyAddCompetitionDlg  (option) {
	 
	if (typeof (openApplyAddCompetitionDlgInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/userControl/ApplyAddCompetitionUserControl.jsp",
				function(ret) {
					$("<div id='openApplyAddCompetitionDlgInner'></div>").appendTo( $("form")[0]);
					$("#openApplyAddCompetitionDlgInner").html(ret);
					openApplyAddCompetitionDlgInner(option);
				});
	} else {
		openApplyAddCompetitionDlgInner(option);
	}
}


function setCookie(name, value, days=1) {
	var expires = "";
    if (days) {
        var date = new Date();
        date.setTime(date.getTime() + (days * 24 * 60 * 60 * 1000));
        expires = "; expires=" + date.toUTCString();
    }
	document.cookie = name + "=" + value + expires + "; path=/";
}

// 获取指定名称的cookie的值
function getCookie(cookieName) {
    var name = cookieName + "=";
    var decodedCookie = decodeURIComponent(document.cookie);
    var cookieArray = decodedCookie.split(';');
    
    for (var i = 0; i < cookieArray.length; i++) {
        var cookie = cookieArray[i];
        
        // 去除cookie值之前的空格
        while (cookie.charAt(0) == ' ') {
            cookie = cookie.substring(1);
        }
        
        // 检查cookie是否以指定名称开头
        if (cookie.indexOf(name) == 0) {
            return cookie.substring(name.length, cookie.length);
        }
    }
    
    return "";
}

function openOTSTrainControl(callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openOTSTrainControl (callback ,param);
		return;
	}
	if (typeof (openOTSTrainControlInner) == 'undefined') {
		$.get("/mainFrame/otsWeb/userControl/otsTrainDetailControl.jsp",
				function(ret) {
					$("<div id='openOTSTrainControlInner'></div>").appendTo( $("form")[0]);
					$("#openOTSTrainControlInner").html(ret);
					openOTSTrainControlInner(callback,param);
				});
	} else {
		openOTSTrainControlInner(callback,param);
	}
}
// AI创建题目
function openAIQuestionDlg (callback,param) {
	if (window.location.href != top.location.href) {
		window.parent.openAIQuestionDlg ( callback,param);
		return;
	}
	if (typeof (openAIQuestionInner) == 'undefined') {
		$.get("/mainFrame/trainWeb/ExaminationPageFolder/control/addAIQuestionControl.jsp",
				function(ret) {
					$("<div id='openAIQuestionInner'></div>").appendTo( $("form")[0]);
					$("#openAIQuestionInner").html(ret);
					openAIQuestionInner(callback,param);
				});
	} else {
		openAIQuestionInner(callback,param);
	}
}
// 操作导航分类
function OpenSelecteMulType(callback,param ) {

	if (window.location.href != top.location.href) {
		window.parent.OpenSelecteMulType ( callback,param);
		return;
	}

	if (typeof (OpenSelecteMulTypeInner) == 'undefined') {
		$.get("/mainFrame/organizeWeb/userControl/selectMulType.jsp",
				function(ret) {
					$("<div id='OpenSelecteMulTypeInner'></div>").appendTo( $("form")[0]);
					$("#OpenSelecteMulTypeInner").html(ret);
					OpenSelecteMulTypeInner(callback ,param);
				});
	} else {
		OpenSelecteMulTypeInner(callback,param );
	}
}
// 仿真成绩查询详情
function OpenSimulationDetail(callback,param ) {

	if (window.location.href != top.location.href) {
		window.parent.OpenSimulationDetail ( callback,param);
		return;
	}

	if (typeof (OpenSimulationDetailInner) == 'undefined') {
		$.get("/mainFrame/otsWeb/userControl/simulationDetailControl.jsp",
				function(ret) {
					$("<div id='OpenSimulationDetailInner'></div>").appendTo( $("form")[0]);
					$("#OpenSimulationDetailInner").html(ret);
					OpenSimulationDetailInner(callback ,param);
				});
	} else {
		OpenSimulationDetailInner(callback,param );
	}
}