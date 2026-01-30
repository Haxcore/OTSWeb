// 登录、修改密码、注册
Vue.component('login-page', {
	template: `<div class="login-bg" >
	   <div class="main-container">
			<div class="title-container">
				<div class="main-title">{{data.systemTitle}}</div>
				<img class="sub-title" src="/mainFrame/commonResource/images/supcon_logo.png"/>
			</div>
			<div class="right-container jjsh_container" v-if="isJiujiang">
				<div class="logging_txt" v-if="hasJJcode">
					<img src="/mainFrame/commonResource/images/loading.gif" class="logging_img"/>
					{{data.logging}}
				</div>
				<div class="logging_nocode" v-else>
					<img src="/mainFrame/commonResource/images/attention.svg" class="logging_img"/>
					{{data.loggFailure}}
				</div>
			</div>
			<div class="right-container"  v-else>
				
				<div class="input-container">
				<!--登录框  -->
					<div id="login-box" v-if="data.state == 'loginState'">

						<div class="mobileScan">
							<img v-if="languageType == 'EN'" src="/mainFrame/commonResource/images/login_txt_en.svg" class="qrcode_text" @click="mobileScanFun()" />
							<img v-if="languageType !== 'EN'" src="/mainFrame/commonResource/images/login_text.png" class="qrcode_text" @click="mobileScanFun()" />
							<img src="/mainFrame/commonResource/images/icon_qrcode.png" class="qrcode_img" @click="mobileScanFun()" />
						</div>
						<div class="mobliescan_nav" v-if="qrcodelogin">
							<div class="scn_text">{{data.systemScan}}</div>
							<div class="qr_picture_container">
								<div class="invalid_pictiure" v-if="qrcodeInvaild" @click="mobileScanFun('refresh')">
									<div class="qrTxtInvalid">{{data.systemScanError}}</div>
									<img src="/mainFrame/commonResource/images/refresh.svg" class="qrImgInvalid" />
								</div>
								
								<img :src="qrobj.qrCodePath" class="qrcodeurl" />
							</div>
							
							<div class="scn_text_bottom">{{data.systemScanTip}}</div>

						</div>
						<div v-else>
							<div class="tabchange">
								<div class="input-title-tip" :class="{ activeTab: messagelogin == 'account'}"  style="margin-right:20px" @click="changeLoginFun">{{data.accountLogin}}</div>
								<div class="input-title-tip" :class="{ activeTab: messagelogin == 'message'}"  @click="changeLoginFun">{{data.verifyCodeLogin}}</div>
							</div>
							<div v-if="messagelogin == 'account'">
								<div class="input-main">
									<el-input 
										v-model="data.form.username" 
										prefix-icon="el-icon-user" 
										:placeholder="data.tip.username" 
										@keyup.enter.native="loginFunc"
									></el-input>
									<el-input 
										v-model="data.form.password" 
										prefix-icon="el-icon-lock" 
										:placeholder="data.pswdTitle" 
										type="password" 
										show-password
										@keyup.enter.native="loginFunc"
									>
									</el-input>
								</div>
								<div class="remember">
									<el-checkbox v-model="data.checked">{{data.ifRemember}}</el-checkbox>
									<span class="changePSWD" @click="data.state='changepswState'" >{{data.changePSWD}}</span>

								</div>
								<div class="submit-btn" >
									<el-button type="primary"  @click="loginFunc">{{data.signup}}</el-button>
								</div>
								<div class="remember" v-if="data.showRegister == 'true'"> 
									<span class="changePSWD" @click="data.state='registerState'" >{{data.noAccountRegist}}</span>
								</div>
							</div>
							<div v-if="messagelogin == 'message'">
								<div class="input-main">
									<el-input 
										v-model="message.phoneNumber" 
										prefix-icon="el-icon-phone" 
										:placeholder="data.enterPhone" 
										@keyup.enter.native="messageLoginFunc"
									></el-input>
									<div class="verifyCodeInput">
										<el-input 
											v-model="message.code" 
											prefix-icon="el-icon-lock" 
											:placeholder="data.enterVerifyCode" 
											@keyup.enter.native="messageLoginFunc"
										></el-input>
										<p v-if="showTimer" class="sendVerifyCodeTxt">{{ timer }}{{data.reSendAfterSeconds}}</p>
										<el-button v-if="!showTimer" class="sendVerifyCodeBtn" @click="sendVerifyCode" type="primary">{{data.accquireCode}}</el-button>
									</div>
									
								</div>
								<div class="submit-btn" >
									<el-button type="primary"  @click="messageLoginFunc">{{data.signup}}</el-button>
								</div>
							</div>
							
						</div>

						
					</div>
				<!--修改密码  -->
					<div v-if="data.state == 'changepswState'">
						<div class="input-title-tip">{{data.changePSWD}}</div>
						<div class="input-main">
							<el-input v-model="data.forgotParam.forgotName" prefix-icon="el-icon-user" :placeholder="data.tip.username" @keyup.enter.native="subChangePswd"></el-input>
							<el-input 
								v-model="data.forgotParam.oPass" 
								prefix-icon="el-icon-lock" 
								:placeholder="data.tip.prePswd" 
								type="password" 
								show-password
								@keyup.enter.native="subChangePswd" 
							></el-input>
							<el-input 
								v-model="data.forgotParam.nPass" 
								prefix-icon="el-icon-lock" 
								:placeholder="data.tip.nowPswd" 
								type="password" 
								show-password
								@keyup.enter.native="subChangePswd" 
							></el-input>
							<el-input 
								v-model="data.forgotParam.dPass"
								prefix-icon="el-icon-lock" 
								:placeholder="data.tip.againPswd"
								type="password" 
								show-password
								@keyup.enter.native="subChangePswd"
							></el-input>
						</div>
						<div class="psw_tip" v-if="data.ifneedCheckPWD == 'true'">{{data.attention}}</div>
						<div class="psw_tip" v-if="data.ifneedCheckPWD == 'true'">{{data.attention2}}</div>
						<div class="back-login" @click="data.state = 'loginState'">{{data.backLogin}}</div>
						<div class="submit-btn">
							<el-button type="primary" @click="subChangePswd">{{data.forgetBtn}}</el-button>
						</div>
							
					</div>
				<!-- 用户注册 -->
					<div v-if="data.state == 'registerState'">
						<div class="input-title-tip">{{data.registAccount}}</div>
						<div class="input-main">
							<el-input v-model="data.registerForm.userName" prefix-icon="el-icon-user" :placeholder="data.tip.username" ></el-input>
							<el-input v-model="data.registerForm.password" prefix-icon="el-icon-lock" :placeholder="data.pswdTitle" type="password" ></el-input>
							<el-input v-model="data.registerForm.department" readonly
								prefix-icon="el-icon-price-tag" 
								:placeholder="data.chooseDep">
								<el-button slot="append" @click="selectApartment">{{data.choose}}</el-button>
							</el-input>
							<el-input readonly v-model="data.registerForm.posts" 
								prefix-icon="el-icon-collection-tag" 
								:placeholder="data.chooseQuarter" >
								<el-button slot="append" @click="selectPosts">{{data.choose}}</el-button>
							</el-input>
							<span style="color:red;font-size:12px;" v-if="data.ifneedCheckPWD == 'true'">{{data.noticePwdNumber}}</span>
						</div>
						<div class="submit-btn">
							<el-button type="primary" @click="registAccount">{{data.regist}}</el-button>
						</div>
						<div class="back-login" style="margin-top:20px" @click="data.state = 'loginState'">{{data.hasAccountLogin}}</div>
					</div>
				</div>
				<div class="letter-version">
					<span>&copy; SUPCON -Version {{data.currentVersion}}</span>
					<span @click="openSelecteAppInner" style="cursor: pointer">{{data.downloadAPP}}</span>
				</div>

			</div>
	   </div>
	   <el-dialog :title="data.downloadAPP" :visible.sync="data.dialogVisible"
			width="19%" style="margin-top:17vh" :before-colse="handleClose">
			<div style="display: flex;flex-direction: column;">
				<div style="width: 165px;height: 165px;background-color: #dddddd;margin: 0 auto;">
					<img :src="data.imgUrl" class="loading-img" style="background-repeat: no-repeat;	background-position: center center;width:100%" >
				</div>
				<div style="text-align:center">Android</div>
			</div>
	   </el-dialog>

	   <el-dialog :title="data.empListDescTitle" :visible.sync="data.dialogVisibleEmployeeList"
			width="80%" style="margin-top:8vh;margin-bottom:5vh;overflow:hidden; max-height:500px;" :before-colse="handleCloseEmployeeList" :close-on-click-modal="false" :show-close="false">
			<div class="form-group" style="display: flex;flex-direction: column;width:100%;max-height:400px;overflow-y:scroll;margin: 0 auto;">
				<ul class="content" style="padding: 15px 36px;">
					<li style="position: relative; box-shadow: 0 5px 10px 0 hsla(210, 1%, 49%, .1); margin: 2px 0;"
					v-for="(item ,i) in data.employeeList" :key="i" >
						<div class="diF" style="display: flex;flex-direction: row; width: 100%;"> 

							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
									<span style="font-weight: bold;">{{data.SystemName}}</span>
									<span>{{item.name}}</span>
								</div>
							</div>
							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
								<span style="font-weight: bold;">{{data.SystemTip}}</span>
									<span>{{item.clerkcode}}</span>
								</div>
							</div>
							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
								    <span style="font-weight: bold;">{{data.userCode}}</span>
									<span>{{item.clerknumber}}</span>
								</div>
							</div>
							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
									<span style="font-weight: bold;">{{data.SystemCode}}</span>
									<span>{{item.code}}</span>
									 
								</div>
							</div>		
							
							<div  class="taskDescDom"  style="flex:1">
								<div class="aligncenter taskName">
									<button @click="intoLogin(item)"  type="button" class="el-button btn-primary text-button el-button--text el-button--medium"
									style="width:80px;">
										<span style="color: #f5f5f5;" >{{data.login}}</span>
									</button>
								</div>
							</div>	

						</div>
					</li>
				</ul>
			</div>
		</el-dialog>

    </div>`,
	
	props: {
	},
	data() {
		return {
			qrobj:{
				qrCodeId:'',
				qrCodePath:'',
			},
			isJiujiang:false,
			hasJJcode:false,
			loopTimer:0,
			intervalLoop:null,
			qrcodeInvaild:false,
			showTimer:false,
			timer: 60,
			qrcodelogin:false,
			messagelogin:'account',
			message:{
				phoneNumber:'',
				code:''
			},
			languageType:'CN',
			data:this.update(),
		}
	},
	mounted() {
		this.languageType = getLanguage('languageType')
		this.hasJJcode = (this.getQueryString('userCode') || this.getQueryString('token') ) ? true : false
		var _this=this;
		_this.checkFun(function(res){
			_this.isJiujiang = (res.isBblStation && _this.hasJJcode) ||  res.stationDesc =='JJSH'
			
			var newdata=_this.update();
			_this.data={..._this.data,...newdata};
			//单点登录适配,若cookie中存在token则加入缓存中
			_this.single_login(_this.callback_login,res);
		})
	},
	methods: {

		getVerificationCode() {
			this.showTimer = true;
			let intervalId = setInterval(() => {
			  this.timer--;
			  if (this.timer === 0) {
				clearInterval(intervalId);
				this.showTimer = false;
				this.timer = 60;
			  }
			}, 1000);
		},
		mobileScanFun(param){
			if(param !== 'refresh'){
				this.qrcodelogin = !this.qrcodelogin
			}
			this.qrcodeInvaild = false
			let _this = this
			if(this.qrcodelogin){
				$.ajax({
					url: "/mainFrame/getLoginQRcode",
					type: "post",
					data: {},
					dataType: "json", //无返回类型则不使用dataType
					success: function (res) {
						if(res.result == 'Failed' ){
							_this.$message.error(res.param)
						}else{
							_this.qrobj = {...res}
							_this.intervalLoop = setInterval(() => {
								_this.qrCodeLoginPC()
								_this.loopTimer += 3;
								if (_this.loopTimer > 300) {
								  clearInterval(_this.intervalLoop);
								  _this.loopTimer = 0;
								  _this.qrcodeInvaild = true
								}
							}, 3000);
						}
					
					},
					cache: false,
					async: false,
					error: function (e) {
						console.log(e);
					}
				});
			}
		},
		qrCodeLoginPC(){
			let _this = this
			$.ajax({
				url: "/mainFrame/qrCodeLoginPC",
				type: "post",
				data: {
					qrCodeId :_this.qrobj.qrCodeId
				},
				dataType: "json", //无返回类型则不使用dataType
				success: function (res) {
					if(res.result !== 'Failed'){
						clearInterval(_this.intervalLoop);
						_this.loopTimer = 0;
						let obj = JSON.parse(res.param)
						_this.callback_login(obj)
					}else{
						if(res.param == 'dog_auth_failed'){					
							OpenMsgDlg(getLanguage('z_1127'),function (params) {
								return;
							},{autoClose:true,seconds:3})
							return; 
						}
					}
				},
				cache: false,
				async: false,
				error: function (e) {
					console.log(e);
				}
			});
		},
		changeLoginFun(){
			if(this.messagelogin == 'message'){
				this.messagelogin = 'account'
			}else {
				this.messagelogin = 'message'
			}
		},
		sendVerifyCode(){
			let _this  = this
			if(IsNull(_this.message.phoneNumber)){
				_this.$message.warning(getLanguage("z_0722"))
				return
			}
			this.getVerificationCode()
			$.ajax({
				url: "/mainFrame/sendVerifyCode",
				type: "post",
				data: {
					phoneNumber:_this.message.phoneNumber
				},
				dataType: "json", //无返回类型则不使用dataType
				success: function (res) {
					if(res.result == 'Failed' && res.param){
						_this.$message.error(res.param)
					}else{
						_this.$message.success(getLanguage("z_0723"))

					}
				
				},
				cache: false,
				async: false,
				error: function (e) {
					console.log(e);
				}
			});
		},
		messageLoginFunc(){
			let _this  = this
			sRemove("token");
			$.ajax({
				url: "/mainFrame/inputVerifyCode",
				type: "post",
				data: _this.message,
				dataType: "json",
				success: function (res) {
					if(res.result == 'Failed' && res.param){
						if(res.param == 'dog_auth_failed'){					
							OpenMsgDlg(getLanguage('z_1127'),function (params) {
								return;
							},{autoClose:true,seconds:3})
							return; 
						}else{
							_this.$message.error(res.param)
						}
					}else{
						_this.callback_login(res);
					}
				},
				cache: false,
				async: false,
				error: function (e) {
					console.log(e);
				}
			});
		},
		getCookie(cookieKey) {
			var aCookie = document.cookie.split(";");
			for (var i = 0; i < aCookie.length; i++) {
				console.log(" aCookie[" + i + "]:" + aCookie[i]);
				var aSubCookie = aCookie[i].split("=");
				if (cookieKey == aSubCookie[0].trim()) {
					return unescape(aSubCookie[1].trim());
				}
			}
			return null;
		},
		//判断是否登录没有的话跳转到登录页面
		single_login(callback,res) {
			var _this=this;
			let token = window.localStorage.getItem('token');
			let single = this.getQueryString('single') || '';
			let sinopec_signal  = res.sinopec_single_signal;//海南单点登录标志
			let sinopec_empty_accout  = res.sinopec_signal_empty_accout;//海南单点登录账户是否存在标志
			let sinopec_accoutcode  = res.sinopec_signal_accoutcode;//海南单点登录账户编号标志
			let saas_single_signal  = res.saas_single_signal;//saas单点登录账户编号标志
			let saas_redirectUri  = res.saas_redirectUri;//saas单点登录页面的跳转到web的地址
			let is_bnlStation  = res.isBblStation;//是否为伯努利平台
			let saasSigleToken = this.getQueryString('token') || '';
			let saasLanguage = this.getQueryString('lang')== 'en-US' ?'EN':this.getQueryString('lang')== 'zh-CN'?'CN':'' ;
			let jjshUserCode = this.getQueryString('userCode') || '';//九江石化用户UID
			let bnlSigleToken = this.getQueryString('token') || '';



			// SUPOS单点登录
			let userInfo = getCookie("user_info")
			let platform = getCookie("platform")
			debugger
			if(platform === 'supos-saas' && !userInfo){
				window.location.href = '/sso.html?redirectUrl='+window.location.href
				return
			}
			if(platform === 'supos-saas' && userInfo){
				let _userInfo = JSON.parse(userInfo)
	
				$.get('/mainFrame/accessSinOpecToken', {
					"code":_userInfo.code
				}).then((res) => {
					if(res.result !== 'error'){
	
						//请求结束获取到数据
						callback(res);	
					}else{
						_this.$message.error('error')
					}
				})
			}
	
			console.log('判断是否登录')

			if(sinopec_signal){
				if(sinopec_empty_accout){
					location.href = "/mainFrame/sinopec/no_access.jsp";
				}else{
					//如果有code则调用接口换取token
					$.get('/mainFrame/accessSinOpecToken', {
						"ecode":sinopec_accoutcode
					}).then((res) => {
						if(res.result !== 'error'){
							if(res.result === 'hasMore'){//拥有多个应用账号
								console.log(res.data);
								//弹出对用户对话框列表
								_this.data.employeeList = JSON.parse( res.data);
								_this.data.dialogVisibleEmployeeList =true;

							}else{
								//请求结束获取到数据
								callback(res);
							}

						}else{
							location.href = "/mainFrame/sinopec/no_access.jsp";
						}
					})
				}

			}else if (saasSigleToken && saas_single_signal) {

				// Saas
				var pm={"stoken":saasSigleToken};
				$.ajax({
					url: "/mainFrame/Organize/saasVerifyCheckToken",
					type: "post",
					data: pm,
					dataType: "json", //无返回类型则不使用dataType
					success: function (data) {
						var dp = JSON.parse(data.param);
							var logOutUrl = dp.logOutUrl;
							if (data["result"] == "success") {
								console.log('saas 获取登录信息')
								var code = dp.code;
								sessionStorage.setItem("logOutUrl",logOutUrl);
								sessionStorage.setItem("saastoken",saasSigleToken);
								
								sAdd('languageType',saasLanguage)
								//如果有code则调用接口换取token
								$.get('/mainFrame/accessSinOpecToken', {
									"code":code
								}).then((res) => {
									//请求结束获取到数据
									
									callback(res,'Saas')
															
								})
							}else{
								if(logOutUrl){
									window.location.href=logOutUrl;
								}
							}	
					},
					cache: false,
					async: false,
					error: function (e) {
						//$("#gridEmployee-table").trigger('reloadGrid');
						console.log(e);
						//location.href="404"
					}
				});

		 	}else if(is_bnlStation && bnlSigleToken){
				  // 显示蒙层
				 // $('#loginPageloading').show();
					// Saas
					var pm={"stoken":bnlSigleToken};
					console.log(pm);					
					$.ajax({
						url: "/mainFrame/Organize/ysyVerifyCheckToken",
						type: "post",
						data: pm,
						dataType: "json", //无返回类型则不使用dataType
						success: function (data) {
							if (data["token"]) {
								//请求结束获取到数据
								data.isBblStation = true;
								callback(data);						
							}else{
								location.href = "/mainFrame/ysy/no_access.jsp";
								return;
							}
						},
						cache: false,
						async: false,
						error: function (e) {
							//$("#gridEmployee-table").trigger('reloadGrid');
							console.log(e);
							//location.href="404"
						}
					});
			 

			}else if(jjshUserCode){
				//九江石化现场免登录
					console.log('jjshUserCode获取登录信息：'+jjshUserCode);
					//如果有code则调用接口换取token
					$.get('/mainFrame/accessSinOpecToken', {
						uid:jjshUserCode
					}).then((res) => {
						//无对应编号的用户
						if(res?.result == 'error'){
							location.href = "/mainFrame/jjsh/no_access.jsp?jjshUserCode="+jjshUserCode;
							return;
						}
						//请求结束获取到数据
						callback(res)					
					})				
	
			}else if (!token||single) {
           
				if(res.single_signal&&res.single_signal==1){
					return;
				}
				let code = this.getQueryString('code') || ''
				let signout = this.getQueryString('signout') || ''
				if(signout){
					return;
				}
				if (code) {
					console.log('获取登录信息')
					//如果有code则调用接口换取token
					$.get('/mainFrame/accessToken', {
						code
					}).then((res) => {
						
						//请求结束获取到数据
						callback(res)
												
					})
				} else {
					//如果没有登录切url参数上没有code参数则302到supOS换取认证。SUPOS_URL本地调试时设置为沙箱地址，安装到supOS时设置为空
					window.location.href=res.supos_url+"/inter-api/auth/v1/oauth2/authorize?responseType=code&state=1&redirectUri=" + encodeURIComponent(window.location.href)
					return
				}
			} else {
				//先判断是否有效
				$.get('/mainFrame/checkLoginState', {
					token
				}).then((res) => {
					
					if(res.result==='success'){
						location.href = "/mainFrame/index";
					}else{
						return;
					}
				})
			}
		},
		getQueryString(key) {
			/*
			* 获取浏览器参数
			* key：参数名
			*/
			var reg = new RegExp('(^|&)' + key + '=([^&]*)(&|$)', 'i');
			var r = window.location.search.substring(1).match(reg);
			if (r != null) {
				return decodeURIComponent(r[2]);
			}
			return null;
		},
		checkFun(callack) {
			// sRemove("token");
			checkVersion(callack);
			var expire = new Date()
			//console.log(getCookie("isSave") + "1");
			if (getCookie('rememberUser')) {
				try {
					var rememberUser = unescape(getCookie('rememberUser'));
					rememberUser = JSON.parse(rememberUser);
					console.log('rememberUser===>',rememberUser);
					this.data.form.username = rememberUser.username || ''
					if (rememberUser.isSave == 'true') {
						this.data.checked = true
					} else {
						this.data.checked = false
					}
				} catch (e) {
					console.error("" + getLanguage("auto_1391") + "cookie" + getLanguage("4000_false") + "")
				}
			}
		},
		callback_login(data,type) {
			
			if(data.result === "error"){
				let logOutUrl = sGet("logOutUrl");
				if(logOutUrl){
					window.location.href=logOutUrl;
				}
				return;
			}
 
			if (data["error"] != null) {
				if (typeof (data["msg"]) != 'undefined') {
					this.$message.error(data["msg"])
					return;
				}
				else {
					this.$message.error(getLanguage("auto_1392"))
				}
				return;
			}

			if (data["locked"] === "1") {
				this.$message.error(getLanguage("z_0724"));
				return;
			}

			if(!data instanceof Object){
				return
			}
			sAdd("token", data["token"]);

			sAdd("ucode", data["ucode"]);

			sAdd("needMark", data["needMark"]);

			//登录账号
			sAdd("accountName", data["accountName"]);

			sAdd("UserName", data["UserName"]);
			
			sAdd("_employeename", data["UserName"]);

			sAdd("UserId", data["UserId"]);
			
			sAdd("_employeenameid", data["UserId"]);

			sAdd("_depmarent", data["_Department"]);

			sAdd("_Department", data["_Department"]);

			sAdd("_Quarters", data["_Quarters"]);

			sAdd("_Email", data["_Email"]);
			sAdd("_avator", data["headportraitUrlServerPath"]);
			sAdd("isBblStation", data["isBblStation"]);

			console.log("success");

			if(data.token){
				// 登录成功跳转首页
				if(type){
					location.href = "/mainFrame/indexSaas.jsp";
					sessionStorage.setItem('SaaS','TranList')
				}else{

					localStorage.setItem('inStudent',false)
					localStorage.setItem('isTPT', data["isTPT"])
					window.location.href = "/mainFrame/index";
				}
			} 
			setCookie('local',  sGet("languageType"));
		},
		loginFunc() {
			let _this = this
			var save = this.data.checked || false;
			// 是否记住用户名
			if (save) {
				var rememberUser = JSON.stringify({
					username: this.data.form.username,
					isSave: 'true'
				})
				setCookie('rememberUser', escape(rememberUser));
			} else {
				setCookie('rememberUser', null);
			}
			var param = {
				"UserName": encrypt(this.data.form.username),
				"Password": encrypt(this.data.form.password),
				"SaveName": encrypt("false")
			};

			if(param.UserName === "" || param.Password === ""){
				_this.$message.error(getLanguage("z_0495"));
				return;
			}

			sRemove("token");

			$.ajax({
				url: "/mainFrame/home",
				type: "post",
				data: param,
				dataType: "json", //无返回类型则不使用dataType
				success: function (data) {
					 
					if(data.param == 'dog_auth_failed'){					
						OpenMsgDlg(getLanguage('z_1127'),function (params) {
							return;
						},{autoClose:true,seconds:3})
						return; 
					}

					//密码复杂的限制
					if(!IsNull(data.token) && !_this.validatePassword(_this.data.form.password) && sGet("needCheckPWD") === "true" ){ 
						_this.$notify.warning(getLanguage('z_0729'))
						_this.data.state = 'changepswState'
						return
					}else{
						_this.callback_login(data);

					}
				},
				cache: false,
				async: false,
				error: function (e) {
					//$("#gridEmployee-table").trigger('reloadGrid');
					console.log(e);
					//location.href="404"
				}
			});


		},


		selectApartment(){
			let _this = this
			OpenSelecteDep(function(data){
				let oldDepid=_this.data.registerForm.depid;
				_this.data.registerForm.department = data.Name
				_this.data.registerForm.depid = data.ID
				if(oldDepid !== data.ID){
					_this.data.registerForm.quartersid =''
					_this.data.registerForm.posts =''
				}
				
	   		});
		},
		selectPosts(){
			let _this = this
			if(!_this.data.registerForm.department){
				_this.$message.warning(getLanguage('auto_1220'));
				return
			}
			OpenselecteQuarters(function(data) {
				_this.data.registerForm.quartersid =''
				_this.data.registerForm.posts =''

				if(data == null) return;
			 
				_this.data.registerForm.quartersid = data.id
				_this.data.registerForm.posts =  data.quartersname
			}, {"isMult":"0","depid": _this.data.registerForm.depid});
		},


		subChangePswd() {
			const {forgotName,oPass,nPass,dPass} = this.data.forgotParam

			if (forgotName == "" || oPass == "" || nPass == "" ||dPass == "") {
				this.$notify.warning(getLanguage("z_0495"))
				return;
			}

			if (nPass !== dPass) {
				this.$notify.warning(getLanguage("auto_1395"))
				return;
			};

			if(sGet("needCheckPWD") === "true" && (!this.validatePassword(nPass) || !this.validatePassword(dPass)) ){
				this.$notify.warning(getLanguage("z_0725"))
				return
			}
			let _this = this
			$.ajax({
				url: "/mainFrame/checkNameExist",
				type: "post",
				data: {
					forgotName:encrypt(forgotName),
					oPass:encrypt(oPass),
					nPass:encrypt(nPass),
					dPass:encrypt(dPass),
				},
				dataType: "json", //无返回类型则不使用dataType
				
				success: function (data) {
					if (data["result"] == "true") {
						
						//修改成功后返回登录界面
						_this.$message.success(getLanguage("auto_1396"))
						_this.data.forgotParam={}
						_this.data.state = 'loginState'
					}else if (data["result"] == "false") {
						if (!IsNull(data["msg"])) {
							_this.$message.error(''+data["msg"]+'')
						}
						else {
							_this.$message.error(getLanguage("auto_1397"))
						}
					} else if (data["error"] == "false") {
						_this.$message.error(getLanguage("auto_1398"))
					}
				},
				cache: false,
				async: false,
				error: function (err) {
					console.log(err);
					
				}
			});

		},

		registAccount(){
			const {userName,password,department,depid,posts,quartersid } = this.data.registerForm
			if (IsNull(userName) || IsNull(password)) {
				this.$message.warning(getLanguage("z_0495"))
				return;
			}
			else if(IsNull(depid) && !IsNull(department)){
				this.$message.warning(getLanguage("z_0726"))
				return;
			}else if(!IsNull(posts) && IsNull(quartersid)){
				this.$message.warning(getLanguage("z_0728"))
				return;
			}
			if(sGet("needCheckPWD") === "true" && !this.validatePassword(password) ){
				this.$notify.warning(getLanguage("z_0725"))
				return
			}

			let _this = this

			console.log('registerForm',_this.data.registerForm);
			$.ajax({
				url: "/mainFrame/Organize/registerEmployee",
				type: "post",
				data:{
					userName:encrypt(userName),
					password:encrypt(password),
					department:encrypt(department),
					depid:encrypt(depid),
					posts:encrypt(posts),
					quartersid:encrypt(quartersid),
				},
				dataType: "json", //无返回类型则不使用dataType
				
				success: function (data) {
					if (data["result"] == "success") {
						
						//修改成功后返回登录界面
						_this.$message.success(getLanguage("z_0516"))
						_this.data.registerForm={}
						_this.data.state = 'loginState'
					}else if (data["result"] == "Failed") {
						if (!IsNull(data["param"])) {
							_this.$message.error(''+data["param"]+'')
						}
						else {
							_this.$message.error(getLanguage("z_0727"))
						}
					} else if (data["error"] == "false") {
						_this.$message.error(getLanguage("auto_1398"))
					}
				},
				cache: false,
				async: false,
				error: function (err) {
					console.log(err);
					
				}
			});

		},
		openSelecteAppInner() {
			let _this = this
			$.ajax({
				url: "/mainFrame/getLoalApkCode",
				type: "post",
				dataType: "json", //无返回类型则不使用dataType
				success: function (res) {
					if (res["result"] == "success") {
						if (res.param && res.param.erCode) {
							_this.data.imgUrl = res.param.erCode
							console.log('success');
							_this.data.dialogVisible = true
						}
					}
				},
				cache: false,
				async: false,
				error: function (e) {
					if (e.param && e.param.param) {
						console.log('Failed', e.param.param);
						OpenMsgDlg(e.param.param);
					}
				}
			});



		},

		handleClose() {
			this.data.dialogVisible = false
		},

		handleCloseEmployeeList(){
			this.data.dialogVisibleEmployeeList=false;
		},
		intoLogin(target){
			let _this= this;
			if (target.code) {
 				//如果有code则调用接口换取token
				 $.get('/mainFrame/accessSinOpecToken', {
					"code":target.code
				}).then((res) => {
					if(res.result !== 'error'){
						if(res.result !== 'hasMore'){							
							//请求结束获取到数据
							_this.data.employeeList = [];
							_this.data.dialogVisibleEmployeeList =false;
							_this.callback_login(res);

						}

					}else{
						location.href = "/mainFrame/sinopec/no_access.jsp";
					}
				})
			}
		},
		validatePassword(password) {
			// 密码长度不低于6位，并且包含数字、字母大小写(之前的)
			// const regex = /^(?=.*\d)(?=.*[a-z])(?=.*[A-Z]).{6,}$/;
			
			// !内蒙现场要求
			// 1.长度至少8位，至多20位
			// 2.大写字母、小写字母、数字、其他字符(不含 ?!*~'&)四选三组合
			const minLength = sGet('loginRegstrMinLength'); // 自定义的最小长度
			const maxLength = sGet('loginRegstrMaxLength'); // 自定义的最大长度
			const regex1 = /[!?*~'&]/ //是否含有不被允许的特殊字符
			const result1 = !regex1.test(password)
	
			const regex2 = new RegExp(`^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)|(?=.*[A-Z])(?=.*[a-z])(?=.*[^\\w\\s])|(?=.*[A-Z])(?=.*\\d)(?=.*[^\\w\\s])|(?=.*[a-z])(?=.*\\d)(?=.*[^\\w\\s]))[A-Za-z\\d\\W]{${minLength},${maxLength}}$`);
			const result2 = regex2.test(password)
			
			return result1 && result2
		},

		update() {//只更新文字内容
			return {
				state: 'loginState',
				logging:getLanguage('y_0276'),
				loggFailure:getLanguage('y_0277'),
				downloadAPP: getLanguage("z_0230"),
				title: getLanguage("auto_1375") + getLanguage("auto_1376"),
				loginTip:getLanguage("auto_1458"),
				pswdTitle: getLanguage("auto_1377"),
				ifRemember: getLanguage("auto_1378"),
				changePSWD: getLanguage("auto_1379"),
				signup: getLanguage("auto_1358"),
				forgetBtn: getLanguage("auto_1387"),
				backLogin: getLanguage("auto_1381"),
				currentVersion:getLanguage("currentVersion"),
				empListDescTitle: getLanguage("z_0636"),
				attention: getLanguage("y_0228")+getLanguage('loginRegstrMinLength')+getLanguage("y_0229")+getLanguage("loginRegstrMaxLength")+getLanguage("y_0230"),
				attention2: getLanguage("y_0231"),
				ifneedCheckPWD:sGet('needCheckPWD'),
				showRegister:sessionStorage.getItem('showRegister'),
				systemTitle: getLanguage("z_0730"),
				systemScan: getLanguage("z_0731"),
				systemScanError: getLanguage("z_0732"),
				systemScanTip: getLanguage("z_0733"),
				accountLogin: getLanguage("z_0734"),
				verifyCodeLogin: getLanguage("z_0735"),
				noAccountRegist: getLanguage("z_0736"),
				enterPhone: getLanguage("z_0737"),
				enterVerifyCode: getLanguage("z_0738"),
				reSendAfterSeconds: getLanguage("z_0739"),
				accquireCode: getLanguage("z_0740"),
				registAccount: getLanguage("z_0741"),
				chooseDep: getLanguage("z_0634"),
				choose: getLanguage("z_0742"),
				chooseQuarter: getLanguage("z_0635"),
				noticePwdNumber: getLanguage("z_0637"),
				regist: getLanguage("auto_1185"),
				hasAccountLogin: getLanguage("z_0743"),
				SystemName: getLanguage("z_0744"),
				SystemTip: getLanguage("z_0745"),
				SystemCode: getLanguage("z_0746"),
				userCode: getLanguage("z_0747"),
				login: getLanguage("auto_1358"),
				tip: {
					username: getLanguage("auto_1383"),
					prePswd: getLanguage("auto_1384"),
					nowPswd: getLanguage("y_0059"),
					againPswd: getLanguage("y_0060"),
					department:getLanguage("z_0634"),
					posts:getLanguage("z_0635"),
				},
				form: {
					username: '',
					password: ''
				},
				forgotParam: {
					forgotName: '',
					oPass: '',
					nPass: '',
					dPass: ''
				},
				registerForm:{
					userName:'',
					password:'',
					department:'',
					depid:'',
					posts:'',
					quartersid:'',
					},
				checked: false,
				dialogVisible: false,
				dialogVisibleEmployeeList:false,
				employeeList:[],
				imgUrl: '/mainFrame/commonResource/js/showLoading/images/loading.gif'
			}
		}
	},

})
