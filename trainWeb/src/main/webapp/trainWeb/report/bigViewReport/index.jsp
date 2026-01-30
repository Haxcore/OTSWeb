<%@ page language="java" contentType="text/html; charset=utf-8" pageEncoding="utf-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title><spring:message code='x_0745'/></title>

    <link rel="stylesheet" href="css/index.css">
    <script src="js/jquery.js"></script>
    <script>
        $(function () {
            $('.myscroll').myScroll({
                speed: 60, //数值越大，速度越慢
                rowHeight: 38 //li的高度
            });
        });

        $(document).ready(function () {
            var whei = $(window).width()
            $("html").css({ fontSize: whei / 22 });
            $(window).resize(function () {
                var whei = $(window).width();
                $("html").css({ fontSize: whei / 22 })
            });
        });
    </script>
</head>
<body>

<div class="main">
    <div class="header">
        <div class="header-left fl" id="time"></div>
        <div class="header-center fl">
            <div class="header-title">
                <spring:message code='x_0746'/>
            </div>
            <div class="header-img"></div>
        </div>
        <div class="header-right fl"></div>
        <div class="header-bottom fl"></div>

    </div>

    <div class="center">
        <div class="center-left fl">
            <div class="left-top">
                <!--<h1 id="ceshi"><spring:message code='x_0745'/></h1>-->
                <div class="title"><spring:message code='x_0747'/></div>
                <div class="top-list">
                    <ul id="trainOverView">
                    </ul>
                </div>

            </div>
            <!-- <div class="left-cen">
                <div class="title"><spring:message code='0000_5'/></div>
                <ul class="company">
                    <li><spring:message code='auto_2352'/>：<span style="color: #ffffff;" id="updatetime"></span></li>
                    <li><spring:message code='x_0748'/>：0</li>
                    <li><spring:message code='x_0525'/>：0</li>
                </ul>

            </div> -->
            <div class="left-cen">
                <div class="title">
                    <spring:message code='x_0749'/>&nbsp; (<spring:message code='y_0213'/>)
                </div>

                <div class="echart wenzi">
                    <div class="gun">
                        <span><spring:message code='auto_1811'/></span>
                        <span><spring:message code='x_0526'/></span>
                        <span><spring:message code='x_0574'/></span>
                        <span><spring:message code='x_0575'/></span>
                        <span><spring:message code='auto_2407'/></span>
                        <span><spring:message code='auto_2409'/></span>
                    </div>
                    <div id="FontScroll" class="myscroll">
                        <ul id="trainLeftCenter">
                        </ul>
                        <div class="loadingText" id="trainLeftCenterLoad">
                            <spring:message code='auto_898'/>
                        </div>
                    </div>
                </div>

            </div>
            <div class="left-bottom">
                <div class="title"><spring:message code='x_0750'/></div>
                <div class="bottom-b">
                    <div id="chart3" class="allnav"></div>
                </div>

            </div>
        </div>
        <div class="center-cen fl">
            <div class="cen-top">
                <div class="title"><spring:message code='x_0551'/></div>
                <div class="top-title">
                    <ul id="usageTongji">
                        <li>
                            <p><spring:message code='x_0520'/>：</p>
                            <span id="realOnline"></span>
                        </li>
                        <li>
                            <p><spring:message code='x_0521'/>：</p>
                            <span id="monthPeople"></span>
                            <b id="monthNum"></b>
                        </li>
                        <li>
                            <p><spring:message code='x_0522'/>：</p>
                            <span id="weekPeople"></span>
                            <b id="weekNum"></b>
                        </li>
                    </ul>
                </div>

                <div class="top-bottom">
                    <div id="chart1" class="allnav"></div>
                </div>


            </div>
            <div class="cen-bottom">
                <div class="title"><spring:message code='4000_50_page'/></div>
                <div class="bottom-b">
                    <div id="chart4" class="allnav"></div>
                </div>

            </div>
        </div>
        <div class="center-right fr">
            <div class="right-top">
                <div class="title"><spring:message code='x_0752'/></div>

                <div class="echart wenzi">
                    <div class="gun">
                        <span><spring:message code='4000_15'/></span>
                        <span><spring:message code='z_0683'/></span>
                        <span><spring:message code='auto_2197'/></span>
                        <span><spring:message code='x_0523'/>/h</span>
                        <span><spring:message code='x_0524'/>/h</span>
                        <span><spring:message code='x_0525'/></span>

                    </div>
                    <div id="FontScroll" class="myscroll">
                        <ul id="trainRightTop">
                        </ul>
                        <div class="loadingText" id="trainRightTopLoad">
                            <spring:message code='auto_898'/>
                        </div>
                    </div>
                </div>

            </div>
            <div class="right-cen">
                <div class="title"><spring:message code='x_0753'/></div>
                <div id="chart2" class="allnav">
                    <div class="loadingText" id="chart5Load">
                        <spring:message code='auto_898'/>
                    </div>
                </div>
            </div>
            <div class="right-bottom">
                <div class="title"><spring:message code='x_0754'/></div>
                <div class="chat">
                    <div id="chart5" class="allnav"></div>
                </div>

            </div>
        </div>
    </div>


</div>


<script src="js/jquery.min.js"></script>
<script src="js/echarts.min.js"></script>
<script src="js/wodry.min.js"></script>
<script src="js/fontscroll.js"></script>
<script src="js/echarts.js"></script>

<script>
    function getLanguage(targetID){     
        return sGet(targetID);
    }
    function sGet(key) {
        if (window.localStorage) {
            return window.localStorage.getItem(key);
        }
        else {
           return getCKEY(key);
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
    /*$('#ceshi').wodry({

        animation: 'rotateX',

        delay: 1000,

        animationDuration: 800

    });*/
    /*window.onload = function () {
        setInterval(function () {
            var hs=document.getElementById("ceshi");
            var hstyle=hs.style.transform;
            if(hstyle=='rotateX(-360deg)'){
                //console.log(1)
                hs.style.transform='rotateX(0deg)';
                hs.style.transform='transform 500ms cubic-bezier(0.55, 0.18, 0.92, 0.46) 0s;'
            }else {
                hs.style.transform='rotateX(-360deg)';
                hs.style.transition="all 2s";
            }
        }, 5000);
    };*/
    //创建vue对象

    //顶部时间
    function getTime(){
        var myDate = new Date();
        var myYear = myDate.getFullYear(); //获取完整的年份(4位,1970-????)
        var myMonth = myDate.getMonth()+1; //获取当前月份(0-11,0代表1月)
        var myToday = myDate.getDate(); //获取当前日(1-31)
        var myDay = myDate.getDay(); //获取当前星期X(0-6,0代表星期天)
        var myHour = myDate.getHours(); //获取当前小时数(0-23)
        var myMinute = myDate.getMinutes(); //获取当前分钟数(0-59)
        var mySecond = myDate.getSeconds(); //获取当前秒数(0-59)
        var week = [getLanguage('auto_779'), getLanguage('auto_780'), getLanguage('auto_781'), getLanguage('auto_782'), getLanguage('auto_783'), getLanguage('auto_784'), getLanguage('auto_785')];
        var nowTime;

        nowTime = myYear+'-'+fillZero(myMonth)+'-'+fillZero(myToday)+'&nbsp;&nbsp;'+fillZero(myHour)+':'+fillZero(myMinute)+':'+fillZero(mySecond)+'&nbsp;&nbsp;'+week[myDay]+'&nbsp;&nbsp;';
        //console.log(nowTime);
        $('#time').html(nowTime);
        $('#updatetime').html(nowTime);
    };
    function fillZero(str){
        var realNum;
        if(str<10){
            realNum	= '0'+str;
        }else{
            realNum	= str;
        }
        return realNum;
    }
    setInterval(getTime,1000);

</script>

</body>
</html>