/**
 * 纯数字限制
 * numberFormat($("#phone"));
 */
function numberFormat(obj){
	$(obj).keyup(function() {
        $(this).val($(this).val().replace(/[^0-9]/g,''));
    }).change(function() {
        $(this).val($(this).val().replace(/[^0-9]/g,''));
    }).focus(function(){
		var v = $(this).val();
		if (parseFloat(v) == 0) {
			$(this).val("");
		}
	});
}

/**
* 用于限制金额、2位小数数字
* 	amountFormat($("#cost"));
**/
function amountFormat(obj) {
	$(obj).keyup(function(){
		var v = damountFormatReg($(this).val());
		if (isNaN(v)) {
			$(this).val("0.00");
		} else {
			$(this).val(v);
		}
	}).change(function(){
		var v = damountFormatReg($(this).val());
		if (isNaN(v)) {
			$(this).val("0.00");
		} else {
			$(this).val(v);
		}
	}).blur(function(){
		var v = $(this).val();
		if (isNaN(v)) {
			$(this).val("0.00");
		} else {
			if(v){
				v = Number(v).toFixed(2);
				$(this).val(v);
			}
		}
	}).focus(function(){
		var v = $(this).val();
		if (isNaN(v)) {
			$(this).val("0.00");
		} else {
			if (parseFloat(v) == 0) {
				$(this).val("");
			}
		}
	});
}
function damountFormatReg(v){
	 var regStrs = [
	        ['^0(\\d+)$', '$1'], //禁止录入整数部分两位以上，但首位为0
	        ['[^\\d\\.]+$', ''], //禁止录入任何非数字和点
	        ['\\.(\\d?)\\.+', '.$1'], //禁止录入两个以上的点
	        ['^(\\d+\\.\\d{2}).+', '$1'] //禁止录入小数点后两位以上
	       ];
	for (i = 0; i < regStrs.length; i++) {
        var reg = new RegExp(regStrs[i][0]);
        v = v.replace(reg, regStrs[i][1]);
    }
	return v;
}

/**
* 用于限制金额、3位小数数字
* 	amountFormatThree($("#cost"));
**/
function amountFormatThree(obj) {
	$(obj).keyup(function(){
		var v = damountFormatRegThree($(this).val());
        $(this).val(v);
	}).change(function(){
		var v = damountFormatRegThree($(this).val());
        $(this).val(v);
	}).blur(function(){
		var v = $(this).val();
		if(v){
			v = Number(v).toFixed(3);
			$(this).val(v);
		}
	}).focus(function(){
		var v = $(this).val();
		if (parseFloat(v) == 0) {
			$(this).val("");
		}
	});
}
function damountFormatRegThree(v){
	 var regStrs = [
	        ['^0(\\d+)$', '$1'], //禁止录入整数部分两位以上，但首位为0
	        ['[^\\d\\.]+$', ''], //禁止录入任何非数字和点
	        ['\\.(\\d?)\\.+', '.$1'], //禁止录入两个以上的点
	        ['^(\\d+\\.\\d{3}).+', '$1'] //禁止录入小数点后三位以上
	       ];
	for (i = 0; i < regStrs.length; i++) {
        var reg = new RegExp(regStrs[i][0]);
        v = v.replace(reg, regStrs[i][1]);
    }	
	return v;
}

/**
* 用于千分比 数字  小于1000
* 	amountFormat($("#cost"));
**/
function thousandFormat(obj) {
	$(obj).keyup(function(){
		var v = damountFormatReg($(this).val());
		if(v>100)v=100;
        $(this).val(v);
	}).change(function(){
		var v = damountFormatReg($(this).val());
		if(v>100)v=100;
        $(this).val(v);
	}).blur(function(){
		var v = $(this).val();
		if(v){
			v = Number(v).toFixed(2);
			if(v>100)v=100;
			$(this).val(v);
		}
	}).focus(function(){
		var v = $(this).val();
		if (parseFloat(v) == 0) {
			$(this).val("");
		}
	});
}
/**
* 用1位小数数字
* 	amountFormatOne($("#cost"));
**/
function amountFormatOne(obj) {
	$(obj).keyup(function(){
		var v = damountFormatRegOne($(this).val());
        $(this).val(v);
	}).change(function(){
		var v = damountFormatRegOne($(this).val());
        $(this).val(v);
	}).blur(function(){
		var v = $(this).val();
		if(v){
			v = Number(v).toFixed(1);
			$(this).val(v);
		}
	}).focus(function(){
		var v = $(this).val();
		if (parseFloat(v) == 0) {
			$(this).val("");
		}
	});
}
function damountFormatRegOne(v){
	 var regStrs = [
	        ['^0(\\d+)$', '$1'], //禁止录入整数部分两位以上，但首位为0
	        ['[^\\d\\.]+$', ''], //禁止录入任何非数字和点
	        ['\\.(\\d?)\\.+', '.$1'], //禁止录入两个以上的点
	        ['^(\\d+\\.\\d{1}).+', '$1'] //禁止录入小数点后1位以上
	       ];
	for (i = 0; i < regStrs.length; i++) {
       var reg = new RegExp(regStrs[i][0]);
       v = v.replace(reg, regStrs[i][1]);
   }	
	return v;
}