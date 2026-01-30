/** 
 * jqGrid的封装，可以记录调整位置之后的宽度值
 * @version 2020/10/26
 */
$(function(options) {
	var _self;
	var _selfFlag;
	var cacheColModel = {};
	var colModels  = [];
	function resizeStart(func) {
		return function() {
			func && func(arguments);
		}
	}
	// 需要缓存下resize之后的宽度值
	function resizeStop(func) {
		return function() {
			var w = arguments[0];
			var i = arguments[1]+"";
			cacheColModel[i] = w;
			window.localStorage.setItem(_selfFlag, JSON.stringify(cacheColModel));
			$('#gview_'+_self.attr("id") + ' .ui-jqgrid-htable').css("minWidth", "100%")
			func && func(arguments);
		}
	}
	
	/** 格式化options参数
	 * 1. 格式化resizeStart， resizeStop
	 * 2. 根据缓存的resize的宽度，重置options的参数值
	 * */
	function formatOptions(options) {
		options.resizeStart = resizeStart(options.resizeStart);
		options.resizeStop = resizeStop(options.resizeStop);
		cacheColModel = window.localStorage.getItem(_selfFlag);
		if(cacheColModel){
			cacheColModel = JSON.parse(cacheColModel) || {};
			$.each(options.colModel, function(i, val){
				var index = options.multiselect ? i+2 : i+1;
				if(cacheColModel[index+""]){
					options.colModel[i].width = cacheColModel[index+""];
				}
			})
		}else{
			cacheColModel = {};
		}
		colModels = options.colModel;
		return options;
	}
	/** 扩展jqgrid 可以支持记忆调整的宽度值
	 *  @param  options {Object} jqgrid的一些配置；
	 *  @param  flag   {string} 唯一标识；最好是唯一的，不传的话，取表格的id作为唯一标识。存在风险； 
	 * */
	$.fn.setGridWidthFormat = function(){
		this.setGridWidth(arguments[0]);
	}
	$.fn.cacheGrid = function(options, flag) {
		_self = this;
		_selfFlag = flag ||_self.attr("id");
		var forOptions = formatOptions(options);
		_self.jqGrid(forOptions);
	}
	return _self;
})