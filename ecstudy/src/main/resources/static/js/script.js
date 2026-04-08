/**
 * Created by liujun
 */

var config = {
	ctx: '/static',
	ctxStatic: '/static',
	imageUrl : 'http://192.168.0.6:8282/images',
	uploadfile:'http://192.168.0.6:8999/v2/upload/file',
	uploadImage : 'http://192.168.0.6:8999/v2/upload/fullImageNw'};

jQuery.fn.extend({
    fileUpload:function(type){

        var optionsList = {
            image:{
                title:'图片',
                extensions: 'gif,jpg,jpeg,bmp,png',
                mimeTypes: 'image/*',
                def_src: config.ctxStatic+'/images/1px.gif',
                thumbnail: '<img class="thumbnail" style="width:80px;max-height:80px;margin-bottom:0px;padding:0px;border-radius:0px;margin-right: 3px;">'
            },
            video:{
                title: '视频',
                extensions: 'mp4',
                mimeTypes: 'video/*',
                def_src: '',
                thumbnail: '<video controls="controls" style=" width: 100%;background: black;">您的浏览器不支持播放视频</video>'
            },
            voice:{
                title: '语音',
                extensions: 'amr,mp3',
                mimeTypes: 'audio/*',
                def_src: '',
                thumbnail: '<audio controls="controls" style=" width: 100%;">您的浏览器不支持播放语音</audio>'
            },
            music: {
                title: '音乐',
                extensions: 'amr,mp3',
                mimeTypes: 'audio/*',
                def_src: '',
                thumbnail: '<audio controls="controls" style=" width: 100%;">您的浏览器不支持播放音乐</audio>'
            }
        };

        var options = eval('optionsList.' + type);
        if (!options) {
            $.alert('上传文件类型错误！type:' + type);
            return;
        }

        var input = $(this);
        input.wrap('<div class="col-xs-10 col-sm-5 no-padding"/>');
        var wrap = input.parent();
        var upload_picker = $('<div class="upload-picker">点击上传</div>');
        var upload_progressBar = $('<div class="progress progress-mini progress-striped active no-margin">'+
            '<div class="progress-bar progress-info" style="width: 35%;"></div>'+
            '</div>').hide();
        var upload_thumbnail = $(options.thumbnail).attr('src',input.val()?config.imageUrl + input.val():options.def_src).attr('onclick', 'openImg(\'' + input.val() + '\');');
        input.val()?'':upload_thumbnail.hide();
        wrap.append(upload_picker,upload_progressBar,upload_thumbnail);
        
        var uploader = '';
    	uploader = WebUploader.create({
            auto: true,
            resize: true,
            swf: config.ctx + '/plugins/webuploader-0.1.5/Uploader.swf',
            server:  config.uploadImage,
            pick: upload_picker,
            fileVal: 'file',
            accept: {
	            title: 'Images',
	            extensions: 'gif,jpg,jpeg,bmp,png',
	            mimeTypes: 'image/jpg,image/jpeg,image/png,image/gif,image/jpeg'
	        }
        });

        uploader.on('uploadStart', function (file) {
        	
            upload_progressBar.children().width('0%');
            upload_progressBar.show();
            upload_thumbnail.attr('src', config.ctxStatic+'/images/loading/loading_200x200.gif').show();
        });

        uploader.on('uploadProgress', function (file, percentage) {
            upload_progressBar.children().width(percentage * 100+'%');
        });

        uploader.on('uploadComplete', function (file) {
            upload_progressBar.children().width('0%');
            upload_progressBar.hide();
        });

        uploader.on('uploadSuccess', function (file, response) {
        	var data = response.files;
            input.val(data[0].name);
            upload_thumbnail.attr('src', config.imageUrl + data[0].name);
            upload_thumbnail.attr('onclick', 'openImg(\'' + data[0].name + '\');');
        });

        uploader.on('uploadError', function (file, reason) {
            input.val('');
            upload_thumbnail.attr('src', config.ctxStatic+'/images/1px.gif');
            top.layer.msg(reason, {
                icon: 2
            });
        });

        uploader.on('error', function (type) {
            input.val('');
            upload_thumbnail.attr('src', config.ctxStatic+'/images/1px.gif');
            top.layer.msg(type, {
                icon: 2
            });
        });

    },
    initCityS:function(){
    	var id = $(this).val();
    	var pId = '';
    	if (id == null || id == '' || id == 'null') {
    		id = '0';
    	} else {
    		pId = id.substring(0, 2) + '0000'
    	}
    	var CL = $(this).prev().children("select");
    	var PL = $(this).prev().prev().children("select");
    	var inObj = $(this);
		$.get("/admin/address/PCList", 
		{id : id},
		function(response,status,xhr){
			var listP = eval(response.data.listP);
			var listC = eval(response.data.listC);
			
			if (listC != null) {
				var lenght = listC.length;
				var htmlC = "";
				for (var i=0; i < lenght; i++) {
					if (id != null && id != '' && id != 'null') {
						if (id == listC[i].cityId) {
							htmlC += '<option value="' + listC[i].cityId + '" selected="selected">' + listC[i].cityName + '</option>';
						} else {
							htmlC += '<option value="' + listC[i].cityId + '">' + listC[i].cityName + '</option>';
						}
					} else {
						if (i == 0) {
							htmlC += '<option value="' + listC[i].cityId + '" selected="selected">' + listC[i].cityName + '</option>';
						} else {
							htmlC += '<option value="' + listC[i].cityId + '">' + listC[i].cityName + '</option>';
						}
					}
					
				}
				CL.empty().append(htmlC);
				if (id == '0') {
					inObj.val(listC[0].cityId);
				}
			}
			if (listP != null) {
				var lenght = listP.length;
				var htmlP = "";
				for (var i=0; i < lenght; i++) {
					if (pId != null && pId != '' && pId != 'null') {
						if (pId == listP[i].cityId) {
							htmlP += '<option value="' + listP[i].cityId + '" selected="selected">' + listP[i].cityName + '</option>';
						} else {
							htmlP += '<option value="' + listP[i].cityId + '">' + listP[i].cityName + '</option>';
						}
					} else {
						if (i == 0) {
							htmlP += '<option value="' + listP[i].cityId + '" selected="selected">' + listP[i].cityName + '</option>';
						} else {
							htmlP += '<option value="' + listP[i].cityId + '">' + listP[i].cityName + '</option>';
						}
					}
				}
				PL.empty().append(htmlP);
			}
		})
    }
});