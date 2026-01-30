import { Modal, Toast } from "antd-mobile";
import { SCFileManager} from 'sm-js-native';
import CryptoJS from 'crypto-js';
import { FormattedMessage,useIntl  } from 'react-intl';

/** 
 * 合并多个useReducer的方法
 *  @method combineReducers
 *  @param  {Object} reducers reducer的集合，对象的形式
 *  @return {function} 返回合并之后的reducer 
*/
 export function combineReducers(reducers) {
    return function(state={}, action) {
        return Object.keys(reducers).reduce((newState,  key) => {
            newState[key] = reducers[key](state[key], action);
            return newState;
        }, {})
    }
 }
/**
 * 封装一个Toast弹出的方法。 定义默认值和传参方式
 * @method  ToastFunc
 * @param {Object} 包含type， content， duration， onClose的key和默认值
*/
 export function ToastFunc({type="info",content="", duration=1.5, onClose=()=>{}, mask=false}){
     if(content){
        Toast[type](content, duration, onClose, mask);
     }
 }


export function Encrypt(plaintext){

    const key = CryptoJS.enc.Utf8.parse('SUPCONOTSWEB4DES');
    let encrypted = ''
    // 进行 DES 加密
    if(plaintext){
        encrypted = CryptoJS.DES.encrypt(plaintext, key, {
            mode: CryptoJS.mode.ECB,    // ECB模式
            padding: CryptoJS.pad.Pkcs7    // 填充模式
        }).toString();
        return encrypted
    }

}
export const IsNull=(str)=> {
	if(typeof (str) == 'boolean'){
		return false;
	}
	if (typeof (str) == 'undefined' || str == null || str == "" || str == "&nbsp;"  ||  str == "undefined") {
		return true;
	}
	return false;
}
export const formatSeconds = (value,need) =>{ 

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
      result = parseInt(theTime3)+'天' +
      parseInt(hours)+ '时' +
      parseInt(minutes)+ '分' +
      (needSecond ? parseInt(sencond)+ '秒' :''); 
    }
    return result; 
}

 export function formatTime(value) {
    if(value === undefined || value === null){
        return "";
    }
    let str = value / 1000
    //获取小时值
    let timeH = "";
    let H = parseInt(str / 3600);
    if (H >= 0 && H < 1) {
        timeH += "00:";
    } else if (H >= 1 && H < 10) {
        timeH += "0" + H + ":";
    } else {
        timeH += H + ":";
    }
    str= str- H*3600;
    //获取分值 
    let timeM = "";
    let M = parseInt(str / 60);
    if (M === 0) {
        timeM += "00:";
    } else if (M > 0 && M < 10) {
        timeM += "0" + M + ":";
    } else {
        timeM += M + ":";
    }

    var S = parseInt(str % 60);
    var timeS = "";
    if (S === 0) {
        timeS += "00";
    } else if (S > 0 && S < 10) {
        timeS += "0" + S;
    } else {
        timeS += S;
    }
    return timeH + timeM + timeS;
}

//获取时间yyyy-mm-dd hh:mm:ss前面的时间
export function getYearMonthDayFromStr(str){
    return str ? str.split(" ")[0] : "";
}
// 将时间格式转化为yyyy.mm.dd格式
export function ParseTime(str){
    return str ? str.split(" ")[0].replace(/\-/g,'.'): "";
}

//下载文件
/*
href:链接地址
callback：下载完成后的回调函数
pageExistfun：回调函数调用前的判断原始页面是否存在
*/
export  function FownloadfileFunc(href,callback,pageExistfun,thereIntl ) {
    let intl = null
    if(intl) {
        intl = thereIntl
    }
    let env = process.env.REACT_APP_ENV;
    console.log('FownloadfileFunc',href)
    console.log('env------',process)
     if (env === "dev") {
        window.open(`mainFrame/${href}`);
        // window.open(href);

     }else {
         let newHref = href
        if(newHref.includes("https")){
            newHref=newHref.replace(":80/",":443/");
        }
        const link = document.createElement('a');
        link.href = newHref;
        link.setAttribute('download', 'video.mp4');
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        // window.open(`mainFrame/${href}`);
     }
    // 屏蔽壳的下载方法，支持网页下载2024.06.28（166174 App_见附件服务器计算机网速环境下：1、手机开启4g进行知识库附件的预览（视频或pdf），界面空白无内容；2、下载一个140M的视频耗时2min（且提示下载成功后点击查看空白），其他软件下载同份内容耗时30s）
    //  else{
    //     try {//实体机，保存在根目录Downloads/下

    //       SCFileManager.fileDownload(
    //             {
    //             url: `${href}`,//"http://192.168.42.190:8080/mainFrame/Resource/resource/8/2c94800278902692017891126b56008b_1621329307164.docx.pdf",
    //             headers: {},
    //             destination: '/',
    //             isResume: false
    //             },
    //             function(progress){
    //                 console.log('======progress======');
    //                 console.log(progress); 
                    
    //             },
    //             function(res){
    //                 console.log('======success======');
    //                 //查看文件打开系统文件夹中查看
    //                 Modal.alert(intl.formatMessage({ id: 'tip.downloadSuc' }),intl.formatMessage({ id: 'tip.ifViewDownFile' }), [
    //                     { text: intl.formatMessage({ id: 'btn.cancle' }), onPress: () => console.log('cancel') },
    //                     { text: intl.formatMessage({ id: 'btn.ok' }), onPress: () => 
    //                         {
    //                         //查看文件目录
    //                         setTimeout(() => {
    //                             //'./Android/data/com.supcon.mobilebase/files/Download/',//''
                                
    //                             SCFileManager.openFileExplorer(
    //                                 {
    //                                     show: 'fullscreen',//'popover':'fullscreen',
    //                                     showDownloading: true,
    //                                     filePath: '',
    //                                     title: intl.formatMessage({ id: 'tip.fileCate' })
    //                                 },
    //                                 function (res) {
    //                                     console.log('success');
    //                                     console.log(res);
    //                                 },
    //                                 function (res) {
    //                                     console.log('fail');
    //                                     console.log(res);
    //                                 }
    //                             );
                                    
    //                         }, 50);
    //                         }   
    //                     },
    //                   ])

    //             },
    //             function(res){
    //                 console.log('======fail======');
    //                 console.log(res);
    //                 // if(!pageExistfun || !pageExistfun()){
    //                 //     return;
    //                 // }
    //                 // ToastFunc({content:"下载失败"});
                    
    //             },
    //         )
            
    //     } catch (ex) {
    //         if(!pageExistfun || !pageExistfun()){
    //             return;
    //         }
    //         console.log("SCFileManager.fileDownload 没有真机环境,返回仿真数据");
    //     }
    // }
    
  
}

export function pageInputScroll() {
    
    let initWindowHeight=window.innerHeight
    setTimeout(() => {
      let wrapDiv=document.getElementById("root");//('animated-router-forward-enter-done')[0]
      //console.log(wrapDiv.style)
      debugger;
      wrapDiv.style.minHeight =initWindowHeight+'px'
         
     }, 500);
     //由于我们不能直接知道软键盘什么时候出来，不过软键盘出来的时候窗口高度会缩小，所以我们可以通过监听窗口大小变化事件来判断软键盘是否弹出
    window.onresize=function(){ //如果浏览器窗口高度缩小25%以上，就认为是软键盘出来了
        if(initWindowHeight-window.innerHeight>initWindowHeight/4&&document.querySelectorAll(':focus').length>0){
           if(offset(document.querySelectorAll(':focus')[0]).top>initWindowHeight/4){
             document.body.scrollTop=offset(document.querySelectorAll(':focus')[0]).top-initWindowHeight/4
           }
        }else if(window.innerHeight-initWindowHeight<20){
            document.body.scrollTop=0
        }
        
    };
}
function offset(element) {
    var offest = {
        top: 0,
        left: 0
    };
 
    var _position;
 
    getOffset(element, true);
 
    return offest;
 
    // 递归获取 offset, 可以考虑使用 getBoundingClientRect
    function getOffset(node, init) {
        // 非Element 终止递归
        if (node.nodeType !== 1) {
            return;
        }
        _position = window.getComputedStyle(node)['position'];
 
        // position=static: 继续递归父节点
        if (typeof(init) === 'undefined' && _position === 'static') {
            getOffset(node.parentNode);
            return;
        }
        offest.top = node.offsetTop + offest.top - node.scrollTop;
        offest.left = node.offsetLeft + offest.left - node.scrollLeft;
 
        // position = fixed: 获取值后退出递归
        if (_position === 'fixed') {
            return;
        }
 
        getOffset(node.parentNode);
    }
}

//重置指定class的transform属性
export function resetClassTransform(seleter){
    const target= document.querySelector(seleter);
    if( target){
        target.style.transform="";
        if(target.jroll){
            target.jroll.y=0;
        }
     }
}
//获取url携带参数
export function getUrlParams(name,str){
    const reg = new RegExp(`(^|&)${ name}=([^&]*)(&|$)`);
      const r = str.substr(1).match(reg);
      if (r != null) return  decodeURIComponent(r[2]); return null;
}

export function isIos() {

    const u = navigator.userAgent;
    if (u.indexOf('Android') > -1 || u.indexOf('Linux') > -1) {
      return false;
    }
    return true;
}

//判断鼠标指针是否无效，来判断当前设备是否为移动设备
export function isMobile(){
    //  return window.matchMedia("(pointer:coarse)").matches;

    var sUserAgent = navigator.userAgent.toLowerCase();
    var bIsIpad = sUserAgent.match(/ipad/i) === "ipad";
    var bIsIphoneOs = sUserAgent.match(/iphone os/i) === "iphone os";
    var bIsMidp = sUserAgent.match(/midp/i) === "midp";
    var bIsUc7 = sUserAgent.match(/rv:1.2.3.4/i) === "rv:1.2.3.4";
    var bIsUc = sUserAgent.match(/ucweb/i) === "ucweb";
    var bIsAndroid = sUserAgent.match(/android/i) === "android";
    var bIsCE = sUserAgent.match(/windows ce/i) === "windows ce";
    var bIsWM = sUserAgent.match(/windows mobile/i) === "windows mobile";

    if (bIsIpad || bIsIphoneOs || bIsMidp || bIsUc7 || bIsUc || bIsAndroid || bIsCE || bIsWM) {
        //如果是上述设备就会以手机域名打开
        return true;
    } else {
        //否则就是电脑域名打开
        return false;
    }


}

export const FormatTableDta=(column,list)=>{

    let result = []
    list.map((el,index)=>{
      let obj = {}
      let cell = el.cell
      column.map((col,i)=>{
        obj[col] = cell[i]
      })
      result.push(obj)
    })
    return result
  
  }