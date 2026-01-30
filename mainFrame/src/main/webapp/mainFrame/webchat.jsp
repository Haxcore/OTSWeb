<%@ page language="java" contentType="text/html; charset=utf-8"
	pageEncoding="utf-8"%>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags"%>
<!DOCTYPE html>
<html lang="en" style="display: flex;flex: 1;">
<head>
    <meta charset="UTF-8">
    <meta name="description" content="User login page" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
    <title>webchat</title>
    <!-- chat -->
    <link rel="stylesheet"  type="text/css" media="screen" href="/mainFrame/webchat/dist/converse.min.css" />
	<script type="text/javascript" charset="utf-8" src="/mainFrame/webchat/dist/converse.min.js"></script>
	<script src="/mainFrame/commonResource/js/common.js?v=<spring:message code='jsVersion'/>""></script>
    <style>
        .login-container{
            margin: 0 auto;
        }
    </style>
</head>
<body  style="display: flex;flex: 1;">
    <!-- <div class="web-container" style="display: flex;flex: 1;">
        <converse-root></converse-root>
	</div> -->
</body>

<script type="text/javascript">
 
	/* converse.initialize({
		muc_subscribe_to_rai: true,
		theme: 'dracula',
		show_send_button: true,
		auto_away: 300,
		message_limit: 300,
		// singleton: true,
		// auto_join_rooms: ['ttt@conference.chat.example.org'],
		auto_register_muc_nickname: true,
		loglevel: 'debug',
		// modtools_disable_assign: ['owner', 'moderator', 'participant', 'visitor'],
		// modtools_disable_query: ['moderator', 'participant', 'visitor'],
		enable_smacks: true,
		// connection_options: { 'worker': '/dist/shared-connection-worker.js' },
		// persistent_store: 'IndexedDB',
		message_archiving: 'always',
		// muc_domain: 'conference.chat.example.org',
		muc_respect_autojoin: true,
        // view_mode: 'fullscreen',
        // view_mode: 'embedded',
		//websocket_url: 'ws://chat.example.org:5380/xmpp-websocket',
		// websocket_url: 'wss://conversejs.org/xmpp-websocket',
        bosh_service_url: 'http://192.168.7.80:7070/http-bind/',//'http://192.168.7.80:7443/http-bind/',
		assets_path:'/mainFrame/webchat/dist/',//资源路径
		allow_user_defined_connection_url: true,
		muc_show_logs_before_join: true,
		whitelisted_plugins: ['converse-debug', 'converse-batched-probe'],
		blacklisted_plugins: [],
	});*/

	var server_url=sGet("chatServerUrl");
	var serverstr = server_url.substring(server_url.indexOf(":")+3);
    serverstr = serverstr.substring(0,serverstr.indexOf(":"));

	converse.initialize({
		// theme: 'concord',//'dracula',
		theme: 'dracula',
		bosh_service_url: server_url,//'http://192.168.7.80:7070/http-bind/',//'http://192.168.7.80:7443/http-bind/',
		assets_path:'/mainFrame/webchat/dist/',//资源路径
        i18n:'zh_CN',
        auto_list_rooms:true,
        default_domain:serverstr,
		show_client_info:false,
		view_mode: 'fullscreen',
		allow_logout:true,
		// view_mode: 'overlayed',
        // view_mode: 'embedded',
        // auto_login:true,
        // jid:"admin@192.168.7.80",
        // password:'123456',
        
	});
 
</script> 
</html>