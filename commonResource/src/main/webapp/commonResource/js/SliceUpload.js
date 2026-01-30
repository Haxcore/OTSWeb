/** 分片上传, 内部封装一份上传处理的逻辑
 *  options参数信息： 
 *  mode: 上传的方式 默认"async"  async: 异步上传  sync 同步上传
 *  autoUpload：是否立即上传，如果配置false，可以调用begin方法进行上传 
 *  baseHash: 默认的hash，会在此基础上进行拼接
 *  url: 上传的地址
 *  niticeUrl： 上传成功之后通知的url
 *  size: 分片的大小
 *  errorFunc: 出错的方法回调
 *  upLoadFunc: 上传成功的回调
 *  progressFunc: 上传进度的回调 （上传了几个切片）
 * */

var SliceUpload= (function(window){
	var Upload = function(options){
		return new Upload.fn.init(options);
	}
	Upload.fn = Upload.prototype = {
		constructor: Upload,
		init: function(options) {
			this._options = {
				mode: "async",
				autoUpload: true, // 是否立即上传，如果配置false, 可调用
				syncNum: 4, // 同步每次上传的数量默认为4， 必须大于等于1；
				size: this.formatSize(options.file),
				baseHash: "", 
				file: "",
				url: "/sliceupload",
				noticeUrl: "/notice",
				noticeParams: {},
				formatParams: void 0, // 格式化参数的代码，需要return最后格式化的参数信息
				progressFunc: function(process) {					
					console.error("当前的进度为：", process);
				},
				upLoadFunc: function(status, info){}, // status表明上传的结果， info表示上传的结果参数
			}
			// 合并options参数
			this.options =Object.assign(this._options, options);
			if(!this.options.file){
				this._status = "error";
				this._error =  getLanguage("z_0705");				
			}
			if(this.options.autoUpload){
				this.begin();
			}
			this.error= ""; // 错误信息，包含配置错误和上传错误的信息
			this._status="load";  // 默认上传状态  "error": 处于失败状态 "success" 上传成功 "uploading" 上传中 
			this._hash= null;  //文件的唯一标识
			this._file= null; // 文件
			this._chunks= [];  // 分割的文件块
			this._uploadedList=[]; //已上传的文件列表, 如果是异步上传，此特性无用
			this._upLoadedErrorList=[];  //上传失败的文件列表
		},	
		// 格式化进度 
		formatProcess: function() {
			var process = (this._uploadedList.length + this._upLoadedErrorList.length) / this._chunks.length;
			process = parseInt(process*100) || 0;
			this.options.progressFunc(process);
		},
		
		// 处理文件，进行分割
		createFileChunks: function(file) {
			var chunks =[];
			var sliceSize = this.options.size;
			let cur = 0;
			while(cur<file.size){
				
				if(cur +  sliceSize +  sliceSize > file.size)
					{
					chunks.push({file: file.slice(cur, cur + sliceSize + sliceSize)});
					
					cur=cur + sliceSize + sliceSize;
					}
				else
					{ 
				chunks.push({file: file.slice(cur, cur+sliceSize)});
				
				cur+=sliceSize;
					}
			}
			return chunks;
		},
		
		// 处理上传的逻辑
		ajaxPromise: function(data) {
			var _this = this;
			var config = this.options;
			return new Promise(function(resolve, reject){
				var pData = data;
				pData["token"] = sGet("token");
				$.ajax({
					url : config.url,
					type : 'post',
					data : pData,
					dataType : "json",
					success : function(data) {
						if(data && data.result && data.result === "Failed"){
							_this._upLoadedErrorList.push(pData);
							_this.formatProcess();
							resolve("error", data)
						}else{
							_this._uploadedList.push(pData);
							_this.formatProcess();
							resolve("success", data)
						}
					},
					cache: false, 
					processData: false, 
					contentType: false,  
					cache : false,
					async : true,
					error : function(e) {
						_this._upLoadedErrorList.push(pData);
						_this.formatProcess();
						resolve("error", e)
					}
				});
			})
		},
		//上传完成调用的方法
		uploadComplate: function() {
			var _this = this;
			// 判断是否全部上传成功
			if(_this._upLoadedErrorList.length > 0){
				_this.options.upLoadFunc("error", {
					msg:  getLanguage("auto_935")
				})
				return;
			}
			// 配置参数：
			var paramsData = {
				name: _this.options.file.name,
				flag: _this._hash,	
			}
			paramsData = Object.assign(paramsData, _this.options.noticeParams );
			paramsData["token"] = sGet("token");
			$.ajax({
				url : _this._options.noticeUrl,
				type : 'post',
				data : paramsData,
				dataType : "json",
				success : function(data) {
					_this.options.upLoadFunc("success", data)
				},
				cache: false, 
				async : true,
				error : function(e) {
					_this.options.upLoadFunc("error", {
						msg: getLanguage("z_0706")
					})
				}
			});
		},
		
		//处理文件的hash值，拼接方式
		calculateHashSample: function() {
			var baseHash = this.options.baseHash || window.localStorage.getItem("_employeenameid");
			var timeTemp = new Date().getTime();
			return baseHash+ "_" + timeTemp;
		},
		
		//开始上传
		begin: function() {
			var _this = this;
			// 假设是失败的情景
			if(this._status === "error"){
				this.options.upLoadFunc(this._status, this._error);
			}else if(this._status === "load"){
				var chunks = this.createFileChunks(this.options.file);
				this._chunks = chunks;
				this._hash = this.calculateHashSample();
				this._status = "uploading";
				this.options.progressFunc();
				if(this.options.mode === "async"){
					this.asyncUpload(chunks);
				}else{
					this.syncUpload(chunks);
				}
			}
		},
		// 格式化参数的方法
		formatParams(name, id, _i, chunk, timeTemp) {
			var _this = this;
			var formData;
			if(_this.options.formatParams){
				formData = _this.options.formatParams(_i, chunk);
			}else{
				var formData = new FormData();
				formData.append("file",chunk.file);	
			}
			//以下参数为必须携带的参数
			formData.append("userName", name);
			formData.append("userId", id);
			formData.append("size", chunk.file.size);
			formData.append("chunkSize", _this.options.size);
			formData.append("fileSize", _this.options.file.size);
			formData.append("flag", _this._hash);
			formData.append("index",_i);	
			return formData;
		},
		// 异步上传的方法（会导致并发请求过多）
		asyncUpload: function(chunks) {
			var _this = this;
			var userName = window.localStorage.getItem("_employeename");
			var userId = window.localStorage.getItem("_employeenameid");
			var timeTemp = new Date().getTime();
			var uploadList =[];
			$.each(chunks, function(_i, _b){
				var formData = _this.formatParams(userName, userId, _i, _b, timeTemp);
				uploadList.push(_this.ajaxPromise(formData));
			})
			//开始上传
			Promise.all(uploadList).then((resList)=>{
				_this.uploadComplate();
			})
		},
		// 用于同步上传的方法
		syncUpload: function(chunks) {
			var userName = window.localStorage.getItem("_employeename");
			var userId = window.localStorage.getItem("_employeenameid");
			this.next(userName, userId, 0, chunks);
		},
		// 下一步操作 
		next: function(name, id, index, chunks){
			var _this = this;
			if(index > chunks.length){
				_this.uploadComplate();
				return;
			}
			var syncPromiseArr = [];
			var chunksArr = chunks.slice(index, index+_this.options.syncNum);
			for(var i=0; i< chunksArr.length; i++){
				var formData = _this.formatParams(name, id, i, chunksArr[i]);
				syncPromiseArr.push(_this.ajaxPromise(formData));
			}
			console.error("开始")
			Promise.all(syncPromiseArr).then(()=>{
				_this.next(name, id, index+_this.options.syncNum, chunks);
			})
		},
		//重新上传, 可以对错误的块进行重新上传
		again: function() {
			// 如果处于错误状态的话，则进行错误部分重新上传
			if(this_status === "error"){
				
			}
		},
		// 处理下拼接
		formatSize(file) {
			var size = 10*1024*1024;
			/*if(file.size >= 500*1024*1024){
				size = 10*1024*1024;
			}else if(file.size >= 200*1024*1024  && file.size < 500*1024*1024) {
				size = 5*1024*1024;
			}else if(file.size >= 50*1024*1024  && file.size < 200*1024*1024) {
				size = 2*1024*1024;
			}*/
			return size;
		},
		
	}
	Upload.fn.init.prototype = Upload.fn;
	return Upload;
})(window)