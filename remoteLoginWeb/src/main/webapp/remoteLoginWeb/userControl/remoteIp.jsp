<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Remote</title>
</head>
<body style="height: 100vh;margin: 0px !important;display: flex;">    
    <%@ include file="../../commonResource/jsp/head.jsp"%>
    
    <iframe id="myRemote" src="" frameborder="0" width="100%" height="100%"></iframe>
    <!-- <script src="/mainFrame/commonResource/js/JqueryUI/js/jquery-1.11.2.js"></script>
    <script type="text/javascript" src="/mainFrame/commonResource/js/jquery.qtip.min.js"></script>
    <script src="/mainFrame/commonResource/js/JqueryUI/development-bundle/ui/jquery.ui.dialog.js"></script>
    <script src="/mainFrame/commonResource/js/common.js"></script> -->
    <script>

        let newSrc = sessionStorage.getItem('remoteIp')
        let newCode = sessionStorage.getItem('remoteCode')
        var iframe = document.getElementById('myRemote'); 
        let targetUrl = ''
        PostRequest( "/mainFrame/Remote/selRemoteAdvSetting", function(data) {												
            if (data["result"] !== 'Failed' ) {
                const res = JSON.parse(data.param)
                if(res){
                    const {openOnlineCheck,maxReminderTime,maxNoResponseTime} = res
                    let _param = '&openOnlineCheck='+openOnlineCheck+'&maxReminderTime='+maxReminderTime+'&maxNoResponseTime='+maxNoResponseTime
                    iframe.src = newSrc +_param;
                  
                    const regex = /^http:\/\/([^/:]+)(?::(\d+))?/i;
                    const result = regex.exec(newSrc);
                    const ip = result[1];
                    const port = result[2];
                    const port2 = !IsNull(port) ? (':'+port) : ''
                    targetUrl = 'http://'+ip+port2
                    console.log("targetUrl: " + targetUrl); 
                }else{
                    iframe.src = newSrc +'&openOnlineCheck=false';
                }
            }
        },{},false);
                

        window.addEventListener('message', receiveMessageFromChild, false);

        function receiveMessageFromChild(event) {
            if (event.origin === targetUrl) {

                if(event.data.data =='CLOSEWIN'){
                    window.close()

                }
            }
        }

        window.addEventListener('resize', function() {
            location.reload()
        });

        let RemoteRecordId = '';
        let param={};
        if(newCode){
            console.log(location);
            param={"Codes":newCode,"Activity":true, RemoteRecordId:RemoteRecordId, code:location.search.split('=')[1] || newCode};
            //定时发送心跳服务
            PostRequest("/mainFrame/Remote/acceptRemoteHeartPackage",   function(data){
                if(data.result == 'Failed'){
                    return;
                }
                RemoteRecordId = data.param;
                if(RemoteRecordId){
                    param.RemoteRecordId = RemoteRecordId;
                    var vmHeartIntervalId =setInterval(function() {
                        PostRequest("/mainFrame/Remote/acceptRemoteHeartPackage",   function(data){
                        },param,false);
                    }, 10*1000)
                }
               
            },param,false)
        }     

        window.addEventListener('beforeunload', function (event) {
                PostRequest("/mainFrame/Remote/removeRemoteStation",   function(data){        
            },param,false)
        });
           
        
        
        
    </script>
</body>
</html>