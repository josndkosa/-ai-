/**
 * Created by admin
 */

jQuery(document).ready(function () {
	//显示图标
	$(".tb-last-icon").show();
	//滚动条
	//$(".center-Panel").perfectScrollbar && $(".center-Panel").perfectScrollbar();
	// 所有表单
	$("form").each(function(){
		$(this).bind("keydown",function(event){
			if(event.keyCode==13){return false;}
		})
	});
    $(".ui-filter-text").click(function () {
        if ($(this).next(".ui-filter-list").is(":hidden")) {
            $(this).css("border-bottom-color", "#fff");
            $(".ui-filter-list").slideDown(10);
            $(this).addClass("active");
        } else {
            $(this).css("border-bottom-color", "#ccc");
            $(".ui-filter-list").slideUp(10);
            $(this).removeClass("active");
        }
    });
    $(".profile-nav li").click(function () {
        $(".profile-nav li").removeClass("active");
        $(".profile-nav li").removeClass("hover");
        $(this).addClass("active");
    }).hover(function () {
        if (!$(this).hasClass("active")) {
            $(this).addClass("hover");
        }
    }, function () {
        $(this).removeClass("hover");
    });


    //设置dataTable默认值
    if ($.fn.dataTable) {
        $.extend($.fn.dataTable.defaults, {
            "dom": 'tip',
            "processing": true,
            "searching": false,
            "serverSide": true,   //启用服务器端分页
            "bInfo": false,
            "ordering": false,
            "scrollX": true,
            "autoWidth": false,
            "language": {
                "url": "/static/plugins/datatables/language.json"
            }
        });
    }
});

//获取layout内容页高度
$.fn.getLayoutHeight = function () {
    if ($(".content").length > 0) { //如果有.content元素，则从content元素开始计算
        return $(window).height() - $(".content").offset().top;
    } else {
        return $(window).height();
    }
}
//获取layout bottom底部距离
$.fn.getLayoutBottomHeight=function() {
    return 52;  //底部距离预设52
}
//获取layout中grid刨除顶部高度（包括上下内边距）
$.fn.getGridTopHeight = function () {
    if ($(".gridPanel").length > 0) {
        return $(".gridPanel").offset().top;
    } else {
        return 0;
    }
}
//获取layout内容区域高度
$.fn.getLayoutContentHeight=function() {
    return $.fn.getLayoutHeight() - $.fn.getLayoutBottomHeight();
}
//获取列表grid自适应高度
$.fn.getGridHeight = function (hasPage) {
    var pageHeight = -18;//一种奇怪的bug，临时解决方案-18px
    if (hasPage) {
        pageHeight = 28;//28代表分页高度
    }
    return $(window).height() - $.fn.getGridTopHeight() - $.fn.getLayoutBottomHeight() - pageHeight;
}
$.loading = function (bool, text) {
    if (bool) {
        App.blockUI({
            target: 'body',
            boxed: true,
            message: '加载中' | text//,
            // animate: true
        });
    } else {
        App.unblockUI();
    }
}
//兼容各种插件中loading
loading = function (bool, text) {
    if (bool) {
        App.blockUI({
            target: 'body',
            boxed: true,
            message: '加载中' | text//,
            // animate: true
        });
    } else {
        App.unblockUI();
    }
}
tabiframeId = function () {
    var iframeId = top.$(".tab_iframe:visible").attr("id");
    return iframeId;
};
$.fn.ComboBox = function (options) {
    //options参数：description,height,width,allowSearch,url,param,data
    var $select = $(this);
    if (!$select.attr("id")) {
        return false;
    }
    if (options) {
        if ($select.find(".ui-select-text").length == 0) {
            var $select_html = "";
            $select_html += "<div class=\"ui-select-text\" style='color:#999;'>" + options.description + "</div>";
            $select_html += "<div class=\"ui-select-option\">";
            $select_html += "<div class=\"ui-select-option-content\" style=\"max-height: " + options.height + "\">" + $select.html() + "</div>";
            if (options.allowSearch) {
                $select_html += "<div class=\"ui-select-option-search\"><input type=\"text\" class=\"form-control\" placeholder=\"搜索关键字\" /><span class=\"input-query\" title=\"Search\"><i class=\"fa fa-search\"></i></span></div>";
            }
            $select_html += "</div>";
            $select.html("");
            $select.append($select_html);
        }
    }
    var $option_html = $($("<p>").append($select.find(".ui-select-option").clone()).html());
    $option_html.attr("id", $select.attr("id") + "-option");
    $select.find(".ui-select-option").remove();
    if ($option_html.length > 0) {
        $("body").find("#" + $select.attr("id") + "-option").remove();
    }
    $("body").prepend($option_html);
    var $option = $("#" + $select.attr("id") + "-option");
    if (options.url != undefined) {
        $option.find(".ui-select-option-content").html("");
        $.ajax({
            url: options.url,
            data: options.param,
            type: "GET",
            dataType: "json",
            async: false,
            success: function (data) {
                options.data = data;
                var json = data;
                loadComboBoxView(json);
            },
            error: function (XMLHttpRequest, textStatus, errorThrown) {
                $.fn.modalMsg(errorThrown, "warning");
            }
        });
    } else if (options.data != undefined) {
        var json = options.data;
        loadComboBoxView(json);
    } else {
        $option.find("li").css("padding", "0 5px");
        $option.find("li").click(function (e) {
            var data_text = $(this).text();
            var data_value = $(this).attr("data-value");
            $select.attr("data-value", data_value).attr("data-text", data_text);
            $select.find(".ui-select-text").html(data_text).css("color", "#000");
            $option.slideUp(150);
            $select.trigger("change");
            e.stopPropagation();
        }).hover(function (e) {
            if (!$(this).hasClass("liactive")) {
                $(this).toggleClass("on");
            }
            e.stopPropagation();
        });
    }

    function loadComboBoxView(json, searchValue, m) {
        if (json.length > 0) {
            var $_html = $("<ul></ul>");
            if (options.description) {
                $_html.append("<li data-value=\"\">" + options.description + "</li>");
            }
            $.each(json, function (i) {
                var row = json[i];
                var title = row[options.title];
                if (title == undefined) {
                    title = "";
                }
                if (searchValue != undefined) {
                    if (row[m.text].indexOf(searchValue) != -1) {
                        $_html.append("<li data-value=\"" + row[options.id] + "\" title=\"" + title + "\">" + row[options.text] + "</li>");
                    }
                } else {
                    $_html.append("<li data-value=\"" + row[options.id] + "\" title=\"" + title + "\">" + row[options.text] + "</li>");
                }
            });
            $option.find(".ui-select-option-content").html($_html);
            $option.find("li").css("padding", "0 5px");
            $option.find("li").click(function (e) {
                var data_text = $(this).text();
                var data_value = $(this).attr("data-value");
                $select.attr("data-value", data_value).attr("data-text", data_text);
                $select.find(".ui-select-text").html(data_text).css("color", "#000");
                $option.slideUp(150);
                $select.trigger("change");
                e.stopPropagation();
            }).hover(function (e) {
                if (!$(this).hasClass("liactive")) {
                    $(this).toggleClass("on");
                }
                e.stopPropagation();
            });
        }
    }

    //操作搜索事件
    if (options.allowSearch) {
        $option.find(".ui-select-option-search").find("input").bind("keypress", function (e) {
            if (event.keyCode == "13") {
                var value = $(this).val();
                loadComboBoxView($(this)[0].options.data, value, $(this)[0].options);
            }
        }).focus(function () {
            $(this).select();
        })[0]["options"] = options;
    }

    $select.unbind("click");
    $select.bind("click", function (e) {
        if ($select.attr("readonly") == "readonly" || $select.attr("disabled") == "disabled") {
            return false;
        }
        $(this).addClass("ui-select-focus");
        if ($option.is(":hidden")) {
            $select.find(".ui-select-option").hide();
            $(".ui-select-option").hide();
            var left = $select.offset().left;
            var top = $select.offset().top + 29;
            var width = $select.width();
            if (options.width) {
                width = options.width;
            }
            if (($option.height() + top) < $(window).height()) {
                $option.slideDown(150).css({ top: top, left: left, width: width });
            } else {
                var _top = (top - $option.height() - 32);
                $option.show().css({ top: _top, left: left, width: width });
                $option.attr("data-show", true);
            }
            $option.css("border-top", "1px solid #ccc");
            $option.find("li").removeClass("liactive");
            $option.find("[data-value=" + $select.attr("data-value") + "]").addClass("liactive");
            $option.find(".ui-select-option-search").find("input").select();
        } else {
            if ($option.attr("data-show")) {
                $option.hide();
            } else {
                $option.slideUp(150);
            }
        }
        e.stopPropagation();
    });
    $(document).click(function (e) {
        var e = e ? e : window.event;
        var tar = e.srcElement || e.target;
        if (!$(tar).hasClass("form-control")) {
            if ($option.attr("data-show")) {
                $option.hide();
            } else {
                $option.slideUp(150);
            }
            $select.removeClass("ui-select-focus");
            e.stopPropagation();
        }
    });
    return $select;
};
$.fn.ComboBoxSetValue = function (value) {
    if ($.isNullOrEmpty(value)) {
        return;
    }
    var $select = $(this);
    var $option = $("#" + $select.attr("id") + "-option");
    $select.attr("data-value", value);
    var data_text = $option.find("ul").find("[data-value=" + value + "]").html();
    if (data_text) {
        $select.attr("data-text", data_text);
        $select.find(".ui-select-text").html(data_text).css("color", "#000");
        $option.find("ul").find("[data-value=" + value + "]").addClass("liactive");
    }
    return $select;
};
$.fn.ComboBoxTree = function (options) {
    //options参数：description,height,allowSearch,appendTo,click,url,param,method,icon
    var $select = $(this);
    if (!$select.attr("id")) {
        return false;
    }
    if ($select.find(".ui-select-text").length == 0) {
        var $select_html = "";
        $select_html += "<div class=\"ui-select-text\"  style='color:#999;'>" + options.description + "</div>";
        $select_html += "<div class=\"ui-select-option\">";
        $select_html += "<div class=\"ui-select-option-content\" style=\"max-height: " + options.height + "\"></div>";
        if (options.allowSearch) {
            $select_html += "<div class=\"ui-select-option-search\"><input type=\"text\" class=\"form-control\" placeholder=\"搜索关键字\" /><span class=\"input-query\" title=\"Search\"><i class=\"fa fa-search\" title=\"按回车查询\"></i></span></div>";
        }
        $select_html += "</div>";
        $select.append($select_html);
    }


    var $option_html = $($("<p>").append($select.find(".ui-select-option").clone()).html());
    $option_html.attr("id", $select.attr("id") + "-option");
    $select.find(".ui-select-option").remove();
    if (options.appendTo) {
        $(options.appendTo).prepend($option_html);
    } else {
        $("body").prepend($option_html);
    }
    var $option = $("#" + $select.attr("id") + "-option");
    var $option_content = $("#" + $select.attr("id") + "-option").find(".ui-select-option-content");
    loadtreeview(options.url);

    function loadtreeview(url) {
        $option_content.treeview({
            onnodeclick: function (item) {
                $select.attr("data-value", item.id).attr("data-text", item.text);
                $select.find(".ui-select-text").html(item.text).css("color", "#000");
                $select.trigger("change");
                if (options.click) {
                    options.click(item);
                }
            },
            height: options.height,
            url: url,
            param: options.param,
            method: options.method,
            description: options.description
        });
    }

    if (options.allowSearch) {
        $option.find(".ui-select-option-search").find("input").attr("data-url", options.url);
        $option.find(".ui-select-option-search").find("input").bind("keypress", function (e) {
            if (event.keyCode == "13") {
                var value = $(this).val();
                var url = changeUrlParam($option.find(".ui-select-option-search").find("input").attr("data-url"), "keyword", escape(value));
                loadtreeview(url);
            }
        }).focus(function () {
            $(this).select();
        });
    }
    if (options.icon) {
        $option.find("i").remove();
        $option.find("img").remove();
    }
    $select.find(".ui-select-text").unbind("click");
    $select.find(".ui-select-text").bind("click", function (e) {
        if ($select.attr("readonly") == "readonly" || $select.attr("disabled") == "disabled") {
            return false;
        }
        $(this).parent().addClass("ui-select-focus");
        if ($option.is(":hidden")) {
            $select.find(".ui-select-option").hide();
            $(".ui-select-option").hide();
            var left = $select.offset().left;
            var top = $select.offset().top + 29;
            var width = $select.width();
            if (options.width) {
                width = options.width;
            }
            if (($option.height() + top) < $(window).height()) {
                $option.slideDown(150).css({ top: top, left: left, width: width });
            } else {
                var _top = (top - $option.height() - 32);
                $option.show().css({ top: _top, left: left, width: width });
                $option.attr("data-show", true);
            }
            $option.css("border-top", "1px solid #ccc");
            if (options.appendTo) {
                $option.css("position", "inherit");
            }
            $option.find(".ui-select-option-search").find("input").select();
        } else {
            if ($option.attr("data-show")) {
                $option.hide();
            } else {
                $option.slideUp(150);
            }
        }
        e.stopPropagation();
    });
    $select.find("li div").click(function (e) {
        var e = e ? e : window.event;
        var tar = e.srcElement || e.target;
        if (!$(tar).hasClass("bbit-tree-ec-icon")) {
            $option.slideUp(150);
            e.stopPropagation();
        }
    });
    $(document).click(function (e) {
        var e = e ? e : window.event;
        var tar = e.srcElement || e.target;
        if (!$(tar).hasClass("bbit-tree-ec-icon") && !$(tar).hasClass("form-control")) {
            if ($option.attr("data-show")) {
                $option.hide();
            } else {
                $option.slideUp(150);
            }
            $select.removeClass("ui-select-focus");
            e.stopPropagation();
        }
    });
    return $select;
};
$.fn.ComboBoxTreeSetValue = function (value) {
    if (value == "") {
        return;
    }
    var $select = $(this);
    var $option = $("#" + $select.attr("id") + "-option");
    $select.attr("data-value", value);
    var data_text = $option.find("ul").find("[data-value=" + value + "]").html();
    if (data_text) {
        $select.attr("data-text", data_text);
        $select.find(".ui-select-text").html(data_text).css("color", "#000");
        $option.find("ul").find("[data-value=" + value + "]").parent().parent().addClass("bbit-tree-selected");
    }
    return $select;
};
$.fn.GetWebControls = function (keyValue,ignore) {
    var reVal = "";
    $(this).find("input,select,textarea,.ui-select").not(ignore).each(function (r) {
        var id = $(this).attr("id");
        var type = $(this).attr("type");
        switch (type) {
            case "checkbox":
                if ($("#" + id).is(":checked")) {
                    reVal += "\"" + id + "\"" + ":" + "\"1\",";
                } else {
                    reVal += "\"" + id + "\"" + ":" + "\"0\",";
                }
                break;
            case "select":
                var value = $("#" + id).attr("data-value");
                if (value == "") {
                    value = "&nbsp;";
                }
                reVal += "\"" + id + "\"" + ":" + "\"" + $.trim(value) + "\",";
                break;
            case "selectTree":
                var value = $("#" + id).attr("data-value");
                if (value == "") {
                    value = "&nbsp;";
                }
                reVal += "\"" + id + "\"" + ":" + "\"" + $.trim(value) + "\",";
                break;
            default:
                var value = $("#" + id).val();
                if (value == "") {
                    value = "&nbsp;";
                }
                reVal += "\"" + id + "\"" + ":" + "\"" + $.trim(value) + "\",";
                break;
        }
    });
    reVal = reVal.substr(0, reVal.length - 1);
    if (!keyValue) {
        reVal = reVal.replace(/&nbsp;/g, "");
    }
    reVal = reVal.replace(/\\/g, "\\\\");
    reVal = reVal.replace(/\n/g, "\\n");
    var postdata = jQuery.parseJSON("{" + reVal + "}");
    //阻止伪造请求
    //if ($('[name=__RequestVerificationToken]').length > 0) {
    //    postdata["__RequestVerificationToken"] = $('[name=__RequestVerificationToken]').val();
    //}
    return postdata;
};
$.fn.SetWebControls = function (data) {
    var $id = $(this);
    for (var key in data) {
        var id = $id.find("#" + key);
        if (id.attr("id")) {
            var type = id.attr("type");

            if (id.hasClass("input-datepicker")) {
                type = "datepicker";
            }
            if (!type && id[0] && (id[0].nodeName === "DIV" || id[0].nodeName === "SPAN")) {
                type = id[0].nodeName;
            }
            var value = $.trim(data[key]).replace(/&nbsp;/g, "");
            switch (type) {
                case "checkbox":
                    if (value === 1||value === true) {
                        id.attr("checked", "checked");
                        id.parent().addClass("checked");
                    } else {
                        id.removeAttr("checked");
                    }
                    break;
                case "select":
                    id.ComboBoxSetValue(value);
                    break;
                case "selectTree":
                    id.ComboBoxTreeSetValue(value);
                    break;
                case "datepicker":
                    id.val(formatDate(value, "yyyy-MM-dd"));
                    break;
                case "DIV":
                case "SPAN":
                    id.html(value);
                    break;
                default:
                    id.val(value);
                    break;
            }
        }
    }
};
$.fn.Contextmenu = function () {
    var element = $(this);
    var oMenu = $(".contextmenu");
    $(document).click(function () {
        oMenu.hide();
    });
    $(document).mousedown(function (e) {
        if (3 == e.which) {
            oMenu.hide();
        }
    });
    var aUl = oMenu.find("ul");
    var aLi = oMenu.find("li");
    var showTimer = hideTimer = null;
    var i = 0;
    var maxWidth = maxHeight = 0;
    var aDoc = [document.documentElement.offsetWidth, document.documentElement.offsetHeight];
    oMenu.hide();
    for (i = 0; i < aLi.length; i++) {
        //为含有子菜单的li加上箭头
        aLi[i].getElementsByTagName("ul")[0] && (aLi[i].className = "sub");
        //鼠标移入
        aLi[i].onmouseover = function () {
            var oThis = this;
            var oUl = oThis.getElementsByTagName("ul");
            //鼠标移入样式
            oThis.className += " active";
            //显示子菜单
            if (oUl[0]) {
                clearTimeout(hideTimer);
                showTimer = setTimeout(function () {
                    for (i = 0; i < oThis.parentNode.children.length; i++) {
                        oThis.parentNode.children[i].getElementsByTagName("ul")[0] &&
                        (oThis.parentNode.children[i].getElementsByTagName("ul")[0].style.display = "none");
                    }
                    oUl[0].style.display = "block";
                    oUl[0].style.top = oThis.offsetTop + "px";
                    oUl[0].style.left = oThis.offsetWidth + "px";

                    //最大显示范围
                    maxWidth = aDoc[0] - oUl[0].offsetWidth;
                    maxHeight = aDoc[1] - oUl[0].offsetHeight;

                    //防止溢出
                    maxWidth < getOffset.left(oUl[0]) && (oUl[0].style.left = -oUl[0].clientWidth + "px");
                    maxHeight < getOffset.top(oUl[0]) && (oUl[0].style.top = -oUl[0].clientHeight + oThis.offsetTop + oThis.clientHeight + "px");
                }, 300);
            }
        };
        //鼠标移出
        aLi[i].onmouseout = function () {
            var oThis = this;
            var oUl = oThis.getElementsByTagName("ul");
            //鼠标移出样式
            oThis.className = oThis.className.replace(/\s?active/, "");

            clearTimeout(showTimer);
            hideTimer = setTimeout(function () {
                for (i = 0; i < oThis.parentNode.children.length; i++) {
                    oThis.parentNode.children[i].getElementsByTagName("ul")[0] &&
                    (oThis.parentNode.children[i].getElementsByTagName("ul")[0].style.display = "none");
                }
            }, 300);
        };
    }
    //自定义右键菜单
    $(element).bind("contextmenu", function () {
        var event = event || window.event;
        oMenu.show();
        oMenu.css("top", event.clientY + "px");
        oMenu.css("left", event.clientX + "px");
        //最大显示范围
        maxWidth = aDoc[0] - oMenu.width();
        maxHeight = aDoc[1] - oMenu.height();
        //防止菜单溢出
        if (oMenu.offset().top > maxHeight) {
            oMenu.css("top", maxHeight + "px");
        }
        if (oMenu.offset().left > maxWidth) {
            oMenu.css("left", maxWidth + "px");
        }
        return false;
    }).bind("click", function () {
        oMenu.hide();
    });
};
$.fn.panginationEx = function (options) {
    var $pager = $(this);
    if (!$pager.attr("id")) {
        return false;
    }
    var defaults = {
        firstBtnText: "首页",
        lastBtnText: "尾页",
        prevBtnText: "上一页",
        nextBtnText: "下一页",
        showInfo: true,
        showJump: true,
        jumpBtnText: "跳转",
        showPageSizes: true,
        infoFormat: "{start} ~ {end}条，共{total}条",
        sortname: "",
        url: "",
        success: null,
        beforeSend: null,
        complete: null
    };
    var options = $.extend(defaults, options);
    var params = $.extend({ sidx: options.sortname, sord: "asc" }, options.params);
    options.remote = {
        url: options.url, //请求地址
        params: params, //自定义请求参数
        beforeSend: function (XMLHttpRequest) {
            if (options.beforeSend != null) {
                options.beforeSend(XMLHttpRequest);
            }
        },
        success: function (result, pageIndex) {
            //回调函数
            //result 为 请求返回的数据，呈现数据
            if (options.success != null) {
                options.success(result.rows, pageIndex);
            }
        },
        complete: function (XMLHttpRequest, textStatu) {
            if (options.complete != null) {
                options.complete(XMLHttpRequest, textStatu);
            }
            //...
        },
        pageIndexName: "page", //请求参数，当前页数，索引从0开始
        pageSizeName: "rows", //请求参数，每页数量
        totalName: "records" //指定返回数据的总数据量的字段名
    };
    $pager.page(options);
};
$.fn.LeftListShowOfemail = function (options) {
    var $list = $(this);
    if (!$list.attr("id")) {
        return false;
    }
    $list.append("<ul  style=\"padding-top: 10px;\"></ul>");
    var defaults = {
        id: "id",
        name: "text",
        img: "fa fa-file-o",

    };
    var options = $.extend(defaults, options);
    $list.height(options.height);
    $.ajax({
        url: options.url,
        data: options.param,
        type: "GET",
        dataType: "json",
        async: false,
        success: function (data) {
            $.each(data, function (i, item) {
                var $_li = $("<li class=\"\" data-value=\"" + item[options.id] + "\"  data-text=\"" + item[options.name] + "\" ><i class=\"" + options.img + "\" style=\"vertical-align: middle; margin-top: -2px; margin-right: 8px; font-size: 14px; color: #666666; opacity: 0.9;\"></i>" + item[options.name] + "</li>");
                if (i == 0) {
                    $_li.addClass("active");
                }
                $list.find("ul").append($_li);
            });
            $list.find("li").click(function () {
                var key = $(this).attr("data-value");
                var value = $(this).attr("data-text");
                $list.find("li").removeClass("active");
                $(this).addClass("active");
                options.onnodeclick({ id: key, name: value });
            });
        },
        error: function (XMLHttpRequest, textStatus, errorThrown) {
            $.fn.modalMsg(errorThrown, "warning");
        }
    });
};
$.fn.authorizeButton = function () {
    var $element = $(this);
    $element.find("a.btn").attr("authorize", "no");
    $element.find("ul.dropdown-menu").find("li").attr("authorize", "no");
    var moduleId = tabiframeId().substring(11);

    $.getJSON("/SysMgr/PermissionUserMgr/GetUserPermissionButtonsByModuleId", { moduleId: moduleId }, function (data) {
        if (data) {
            $.each(data, function(i) {
                $element.find("." + data[i].EnCode).attr("authorize", "yes");
            });
        }
        $element.find("[authorize=no]").remove();

    });
};
$.fn.authorizeColModel = function () {
    var $element = $(this);
    var columnModel = $element.jqGrid("getGridParam", "colModel");
    $.each(columnModel, function (i) {
        if (columnModel[i].name != "rn") {
            $element.hideCol(columnModel[i].name);
        }
    });
    var moduleId = tabiframeId().substr(6);
    var data = top.authorizeColumnData[moduleId];
    if (data != undefined) {
        $.each(data, function (i) {
            $element.showCol(data[i].F_EnCode);
        });
    }
};
$.fn.jqGridEx = function (options) {
    var $jqGrid = $(this);
    var _selectedRowIndex;
    if (!$jqGrid.attr("id")) {
        return false;
    }
    var defaults = {
        url: "",
        datatype: "json",
        height: $(window).height() - 139.5,
        autowidth: true,
        colModel: [],
        viewrecords: true,
        rowNum: 30,
        rowList: [30, 50, 100],
        pager: "#gridPager",
        sortname: "CreationTime desc",
        rownumbers: true,
        shrinkToFit: false,
        gridview: true,
        onSelectRow: function () {
            _selectedRowIndex = $("#" + this.id).getGridParam("selrow");
        },
        gridComplete: function () {
            $("#" + this.id).setSelection(_selectedRowIndex, false);
        }
    };
    var options = $.extend(defaults, options);
    $jqGrid.jqGrid(options);
};
$.fn.jqGridRowValue = function (code) {
    var $jgrid = $(this);
    var json = [];
    var selectedRowIds = $jgrid.jqGrid("getGridParam", "selarrrow");
    if (selectedRowIds != undefined && selectedRowIds != "") {
        var len = selectedRowIds.length;
        for (var i = 0; i < len; i++) {
            var rowData = $jgrid.jqGrid("getRowData", selectedRowIds[i]);
            json.push(rowData[code]);
        }
    } else {
        var rowData = $jgrid.jqGrid("getRowData", $jgrid.jqGrid("getGridParam", "selrow"));
        json.push(rowData[code]);
    }
    return String(json);
};
$.fn.jqGridRow = function () {
    var $jgrid = $(this);
    var json = [];
    var selectedRowIds = $jgrid.jqGrid("getGridParam", "selarrrow");
    if (selectedRowIds != "") {
        var len = selectedRowIds.length;
        for (var i = 0; i < len; i++) {
            var rowData = $jgrid.jqGrid("getRowData", selectedRowIds[i]);
            json.push(rowData);
        }
    } else {
        var rowData = $jgrid.jqGrid("getRowData", $jgrid.jqGrid("getGridParam", "selrow"));
        json.push(rowData);
    }
    return json;
};

$.fn.modalOpen = function (options) {
    var defaults = {
        id: null,
        title: '系统窗口',
        width: "100px",
        height: "100px",
        url: '',
        shade: 0.3,
        btn: ['确认', '关闭'],
        // btnclass: ['btn btn-primary', 'btn btn-danger'],
        callBack: null,
        allowOverParent: false
    };
    var options = $.extend(defaults, options);
    var _width = options.width, _height = options.height;

    top.layer.open({
        id: options.id,
        type: 2,
        shade: options.shade,
        title: options.title,
        fix: false,
        area: [_width, _height],
        content: options.url,
        btn: options.btn,
        btnclass: options.btnclass,
        yes: function (index) {
            options.callBack("layui-layer-iframe" + index)
        }, cancel: function (index) {
            if (options.cancelCallBack) {
                options.cancelCallBack("layui-layer-iframe" + index);
            }
            return true;
        }
    });
}
$.fn.modalConfirm = function (content, callBack) {
    top.layer.confirm(content, {
        icon: 3,
        title: "系统提示",
        btn: ['确认', '取消'],
        //  btnclass: ['btn btn-primary', 'btn btn-danger'],
    }, function () {
        callBack(true);
    }, function () {
        callBack(false)
    });
}

$.fn.modalAlert = function (content, type) {
    var icon = "";
    var iconType = 0;
    if (type == 'success') {
        icon = "fa-check-circle";
        iconType = 1;
    }
    if (type == 'error') {
        icon = "fa-times-circle";
        iconType = 2;
    }
    if (type == 'warning') {
        icon = "fa-exclamation-circle";
        iconType = 3;
    }
    top.layer.alert(content, {
        icon: iconType,
        title: "系统提示",
        btn: ['确认'],
        //  btnclass: ['btn btn-primary'],
    });
}
$.fn.modalMsg = function (content, type) {
    var iconType = 0;
    if (type != undefined) {
        var icon = "";
        if (type == 'success') {
            icon = "fa-check-circle";
            iconType = 1;
        }
        if (type == 'error') {
            icon = "fa-times-circle";
            iconType = 2;
        }
        if (type == 'warning') {
            icon = "fa-exclamation-circle";
            iconType = 3;
        }
        top.layer.msg(content, { icon: iconType, time: 2000, shift: 5 });
        top.$(".layui-layer-msg").find('i.' + iconType).parents('.layui-layer-msg').addClass('layui-layer-msg-' + type);
    } else {
        top.layer.msg(content);
    }
}
$.fn.modalClose = function () {
    var index = top.layer.getFrameIndex(window.name); //先得到当前iframe层的索引
    var $IsdialogClose = top.$("#layui-layer" + index).find('.layui-layer-btn').find("#IsdialogClose");
    var IsClose = $IsdialogClose.is(":checked");
    if ($IsdialogClose.length == 0) {
        IsClose = true;
    }
    if (IsClose) {
        top.layer.close(index);
    } else {
        location.reload();
    }
}
$.fn.submitForm = function (options) {
    var defaults = {
        url: "",
        param: [],
        loading: "正在提交数据...",
        success: null,
        close: true
    };
    var options = $.extend(defaults, options);
    $.loading(true, options.loading);
    window.setTimeout(function () {

        $.ajax({
            url: options.url,
            data: options.param,
            type: "post",
            dataType: "json",
            success: function (data) {
                if (data.IsSucceeded==true) {
                    options.success(data);
                    $.fn.modalMsg(data.Message, "success");
                    if (options.close == true) {
                        $.fn.modalClose();
                    }
                } else {
                    $.fn.modalAlert(data.Message, "danger");
                }
            },
            error: function (XMLHttpRequest, textStatus, errorThrown) {
                $.loading(false);
                $.fn.modalMsg(errorThrown, "error");
            },
            beforeSend: function () {
                $.loading(true, options.loading);
            },
            complete: function () {
                $.loading(false);
            }
        });
    }, 500);
}
//提交ajax请求
$.fn.submitAjax = function (options) {

    App.blockUI({
        target: options.target,
        boxed: true,
        message: '加载中'//,
        // animate: true
    });
    window.setTimeout(function () {
        $.ajax({
            url: options.url,
            data: options.param,
            type: "post",
            dataType: "json",
            success: function (data) {
                if (data.IsSucceeded == true) {
                    options.success(data);
                } else {
                    $.fn.modalAlert(data.Message, "danger");
                }
            },
            error: function (xmlHttpRequest, textStatus, errorThrown) {
                App.unblockUI(options.target);
                $.fn.modalMsg(errorThrown, "error");
            },
            beforeSend: function () {
                App.unblockUI(options.target);
            },
            complete: function () {
                App.unblockUI(options.target);
            }
        });
    }, 500);
}
$.fn.deleteForm = function (options) {
    var defaults = {
        prompt: "注：您确定要删除该项数据吗？",
        url: "",
        param: [],
        loading: "正在删除数据...",
        success: null,
        close: true
    };
    var options = $.extend(defaults, options);
    $.fn.modalConfirm(options.prompt, function (r) {
        if (r) {
            $.loading(true, options.loading);
            window.setTimeout(function () {
                $.ajax({
                    url: options.url,
                    data: options.param,
                    type: "post",
                    dataType: "json",
                    success: function (data) {
                        if (data.code==0) {
                            options.success(data);
                            $.fn.modalMsg(data.message, "success");
                        } else {
                            $.fn.modalAlert(data.message, "danger");
                        }
                    },
                    error: function (XMLHttpRequest, textStatus, errorThrown) {
                        $.loading(false);
                        $.fn.modalMsg(errorThrown, "error");
                    },
                    beforeSend: function () {
                        $.loading(true, options.loading);
                    },
                    complete: function () {
                        $.loading(false);
                    }
                });
            }, 500);
        }
    });

}
$.fn.request = function (name) {
    var search = location.search.slice(1);
    var arr = search.split("&");
    for (var i = 0; i < arr.length; i++) {
        var ar = arr[i].split("=");
        if (ar[0] == name) {
            if (unescape(ar[1]) == 'undefined') {
                return "";
            } else {
                return unescape(ar[1]);
            }
        }
    }
    return "";
}
$.fn.setForm = function (options) {
    var defaults = {
        url: "",
        param: [],
        type: "get",
        dataType: "json",
        success: null,
        async: false
    };
    var options = $.extend(defaults, options);
    $.ajax({
        url: options.url,
        data: options.param,
        type: options.type,
        dataType: options.dataType,
        async: options.async,
        success: function (data) {
            if (data != null && data.type == "3") {

                $.fn.modalAlert(data.meesage, "danger");
            } else {
                options.success(data);
            }
        },
        error: function (XMLHttpRequest, textStatus, errorThrown) {
            $.fn.modalAlert(errorThrown, "danger");
        }, beforeSend: function () {
            $.loading(true);
        },
        complete: function () {
            $.loading(false);
        }
    });
}
$.fn.existField = function (controlId, url, param) {
    var $control = $("#" + controlId);
    if (!$control.val()) {
        return false;
    }
    var data = {
        keyValue: $.fn.request('keyValue')
    };
    data[controlId] = $control.val();
    var options = $.extend(data, param);
    $.ajax({
        url: url,
        data: options,
        type: "get",
        dataType: "text",
        async: false,
        success: function (data) {
            if (data.toLocaleLowerCase() == 'false') {
                ValidationMessage($control, '已存在,请重新输入');
                $control.attr('fieldexist', 'yes');
            } else {
                $control.attr('fieldexist', 'no');
            }
        },
        error: function (XMLHttpRequest, textStatus, errorThrown) {
            $.fn.modalMsg(errorThrown, "warning");
        }
    });
}
$.fn.confirmAjax = function (options) {
    var defaults = {
        msg: "提示信息",
        loading: "正在处理数据...",
        url: "",
        param: [],
        type: "post",
        dataType: "json",
        success: null
    };
    var options = $.extend(defaults, options);
    $.fn.modalConfirm(options.msg, function (r) {
        if (r) {
            $.loading(true, options.loading);
            window.setTimeout(function () {
                var postdata = options.param;

                $.ajax({
                    url: options.url,
                    data: postdata,
                    type: options.type,
                    dataType: options.dataType,
                    success: function (data) {
                        $.loading(false);
                        if (data.type == "3") {
                            $.fn.modalAlert(data.Message, "warning");
                        } else {
                            $.fn.modalMsg(data.Message, "warning");
                            options.success(data);
                        }
                    },
                    error: function (XMLHttpRequest, textStatus, errorThrown) {
                        $.loading(false);
                        $.fn.modalMsg(errorThrown, "warning");
                    },
                    beforeSend: function () {
                        $.loading(true, options.loading);
                    },
                    complete: function () {
                        $.loading(false);
                    }
                });
            }, 200);
        }
    });
}

reload = function () {
    location.reload();
    return false;
};
newGuid = function () {
    var guid = "";
    for (var i = 1; i <= 32; i++) {
        var n = Math.floor(Math.random() * 16.0).toString(16);
        guid += n;
        if ((i == 8) || (i == 12) || (i == 16) || (i == 20)) guid += "-";
    }
    return guid;
};
formatDate = function (v, format) {
    if (!v) return "";
    var d = v;
    if (typeof v === "string") {
        if (v.indexOf("/Date(") > -1)
            d = new Date(parseInt(v.replace("/Date(", "").replace(")/", ""), 10));
        else
            d = new Date(Date.parse(v.replace(/-/g, "/").replace("T", " ").split(".")[0])); //.split(".")[0] 用来处理出现毫秒的情况，截取掉.xxx，否则会出错
    }
    var o = {
        "M+": d.getMonth() + 1, //month
        "d+": d.getDate(), //day
        "h+": d.getHours(), //hour
        "m+": d.getMinutes(), //minute
        "s+": d.getSeconds(), //second
        "q+": Math.floor((d.getMonth() + 3) / 3), //quarter
        "S": d.getMilliseconds() //millisecond
    };
    if (/(y+)/.test(format)) {
        format = format.replace(RegExp.$1, (d.getFullYear() + "").substr(4 - RegExp.$1.length));
    }
    for (var k in o) {
        if (new RegExp("(" + k + ")").test(format)) {
            format = format.replace(RegExp.$1, RegExp.$1.length == 1 ? o[k] : ("00" + o[k]).substr(("" + o[k]).length));
        }
    }
    return format;
};
toDecimal = function (num) {
    if (num == null) {
        num = "0";
    }
    num = num.toString().replace(/\$|\,/g, "");
    if (isNaN(num))
        num = "0";
    sign = (num == (num = Math.abs(num)));
    num = Math.floor(num * 100 + 0.50000000001);
    cents = num % 100;
    num = Math.floor(num / 100).toString();
    if (cents < 10)
        cents = "0" + cents;
    for (var i = 0; i < Math.floor((num.length - (1 + i)) / 3) ; i++)
        num = num.substring(0, num.length - (4 * i + 3)) + "" +
            num.substring(num.length - (4 * i + 3));
    return (((sign) ? "" : "-") + num + "." + cents);
};
Date.prototype.DateAdd = function (strInterval, Number) {
    //y年 q季度 m月 d日 w周 h小时 n分钟 s秒 ms毫秒
    var dtTmp = this;
    switch (strInterval) {
        case "s":
            return new Date(Date.parse(dtTmp) + (1000 * Number));
        case "n":
            return new Date(Date.parse(dtTmp) + (60000 * Number));
        case "h":
            return new Date(Date.parse(dtTmp) + (3600000 * Number));
        case "d":
            return new Date(Date.parse(dtTmp) + (86400000 * Number));
        case "w":
            return new Date(Date.parse(dtTmp) + ((86400000 * 7) * Number));
        case "q":
            return new Date(dtTmp.getFullYear(), (dtTmp.getMonth()) + Number * 3, dtTmp.getDate(), dtTmp.getHours(), dtTmp.getMinutes(), dtTmp.getSeconds());
        case "m":
            return new Date(dtTmp.getFullYear(), (dtTmp.getMonth()) + Number, dtTmp.getDate(), dtTmp.getHours(), dtTmp.getMinutes(), dtTmp.getSeconds());
        case "y":
            return new Date((dtTmp.getFullYear() + Number), dtTmp.getMonth(), dtTmp.getDate(), dtTmp.getHours(), dtTmp.getMinutes(), dtTmp.getSeconds());
    }
};
request = function (keyValue) {
    var search = location.search.slice(1);
    var arr = search.split("&");
    for (var i = 0; i < arr.length; i++) {
        var ar = arr[i].split("=");
        if (ar[0] == keyValue) {
            if (unescape(ar[1]) == "undefined") {
                return "";
            } else {
                return unescape(ar[1]);
            }
        }
    }
    return "";
};
changeUrlParam = function (url, key, value) {
    var newUrl = "";
    var reg = new RegExp("(^|)" + key + "=([^&]*)(|$)");
    var tmp = key + "=" + value;
    if (url.match(reg) != null) {
        newUrl = url.replace(eval(reg), tmp);
    } else {
        if (url.match("[\?]")) {
            newUrl = url + "&" + tmp;
        } else {
            newUrl = url + "?" + tmp;
        }
    }
    return newUrl;
};
$.currentIframe = function () {
    if ($.isbrowsername() == "Chrome" || $.isbrowsername() == "FF") {
        return top.frames[tabiframeId()].contentWindow;
    } else {
        return top.frames[tabiframeId()];
    }
};

$.isbrowsername = function () {
    var userAgent = navigator.userAgent; //取得浏览器的userAgent字符串
    var isOpera = userAgent.indexOf("Opera") > -1;
    if (isOpera) {
        return "Opera";
    }; //判断是否Opera浏览器
    if (userAgent.indexOf("Firefox") > -1) {
        return "FF";
    } //判断是否Firefox浏览器
    if (userAgent.indexOf("Chrome") > -1) {
        if (window.navigator.webkitPersistentStorage.toString().indexOf("DeprecatedStorageQuota") > -1) {
            return "Chrome";
        } else {
            return "360";
        }
    } //判断是否Chrome浏览器//360浏览器
    if (userAgent.indexOf("Safari") > -1) {
        return "Safari";
    } //判断是否Safari浏览器
    if (userAgent.indexOf("compatible") > -1 && userAgent.indexOf("MSIE") > -1 && !isOpera) {
        return "IE";
    }; //判断是否IE浏览器
};
$.download = function (url, data, method) {
    if (url && data) {
        data = typeof data == "string" ? data : jQuery.param(data);
        var inputs = "";
        $.each(data.split("&"), function () {
            var pair = this.split("=");
            inputs += "<input type=\"hidden\" name=\"" + pair[0] + "\" value=\"" + pair[1] + "\" />";
        });
        $("<form action=\"" + url + "\" method=\"" + (method || "post") + "\">" + inputs + "</form>").appendTo("body").submit().remove();
    };
};
$.standTabchange = function (object, forid) {
    $(".standtabactived").removeClass("standtabactived");
    $(object).addClass("standtabactived");
    $(".standtab-pane").css("display", "none");
    $("#" + forid).css("display", "block");
};
$.isNullOrEmpty = function (obj) {
    if ((typeof (obj) == "string" && obj == "") || obj == null || obj == undefined) {
        return true;
    } else {
        return false;
    }
};
$.arrayClone = function (data) {
    return $.map(data, function (obj) {
        return $.extend(true, {}, obj);
    });
};
$.windowWidth = function () {
    return $(window).width();
};
$.windowHeight = function () {
    return $(window).height();
};
IsNumber = function (obj) {
    $("#" + obj).bind("contextmenu", function () {
        return false;
    });
    $("#" + obj).css("ime-mode", "disabled");
    $("#" + obj).keypress(function (e) {
        if (e.which != 8 && e.which != 0 && (e.which < 48 || e.which > 57)) {
            return false;
        }
    });
};
IsMoney = function (obj) {
    $("#" + obj).bind("contextmenu", function () {
        return false;
    });
    $("#" + obj).css("ime-mode", "disabled");
    $("#" + obj).bind("keydown", function (e) {
        var key = window.event ? e.keyCode : e.which;
        if (isFullStop(key)) {
            return $(this).val().indexOf(".") < 0;
        }
        return (isSpecialKey(key)) || ((isNumber(key) && !e.shiftKey));
    });

    function isNumber(key) {
        return key >= 48 && key <= 57;
    }

    function isSpecialKey(key) {
        return key == 8 || key == 46 || (key >= 37 && key <= 40) || key == 35 || key == 36 || key == 9 || key == 13;
    }

    function isFullStop(key) {
        return key == 190 || key == 110;
    }
};
checkedArray = function (id) {
    var isOK = true;
    if (id == undefined || id == "" || id == "null" || id == "undefined") {
        isOK = false;
        $.fn.modalMsg("您没有选中任何项,请您选中后再操作。", "warning");
    }
    return isOK;
};
checkedRow = function (id) {
    var isOK = true;
    if (id == undefined || id == "" || id == "null" || id == "undefined") {
        isOK = false;
        $.fn.modalMsg("您没有选中任何项,请您选中后再操作。", "warning");
    } else if (id.split(",").length > 1) {
        isOK = false;

        $.fn.modalMsg("很抱歉,一次只能选择一条记录！", "warning");
    }
    return isOK;
};


getQueryString=function(name) {
    var reg = new RegExp("(^|&)" + name + "=([^&]*)(&|$)", "i");
    var r = window.location.search.substr(1).match(reg);
    if (r != null) return unescape(r[2]); return null;
}

jQuery.extend({
    loadUrl: function (path) {
        location.href = path;
    },
    back: function () {
        history.go(-1);
    },
    reloadTable: function(oTable,params) {
        oTable.settings()[0].ajax.data = params;
        oTable.ajax.reload();
    },
    reloadTableBack: function(oTable,params,back) {
        oTable.settings()[0].ajax.data = params;
        oTable.ajax.reload(back);
    },
    getChecked:function() {
        var gids = [];
        $.each($('input:checked'), function(i, n){
            if($(n).val() != 0 && $(n).val() != "on") gids.push( $(n).val() );
        });
        return gids;
    },
    msgSuccess: function(message, okCallback) {
        top.layer.msg(message, {
            icon: 1
        }, function(){
            try {
                okCallback();
            } catch (e) {
                console.log(e);
            }
        });
    },
    msgFail: function(message, okCallback) {
        top.layer.msg(message, {
            icon: 2
        }, function(){
            try {
                okCallback();
            } catch (e) {
                console.log(e);
            }
        });
    },
    alertInfo : function(message, okCallback){
        top.layer.alert(message, {
            icon:1,
            title : "提示",
            btn: ['确定'],
            closeBtn : false
        }, function(i){
            try { okCallback(); } catch (e) { console.log(e);}finally{top.layer.close(i);}
        });
    },
    alertSuccess : function(message, okCallback){
        top.layer.alert(message, {
            icon:1,
            title : "成功",
            btn: ['确定'],
            closeBtn : false
        }, function(i){
            try { okCallback(); } catch (e) { console.log(e);}finally{top.layer.close(i);}
        });
    },
    alertFail : function(message, okCallback){
        top.layer.alert(message, {
            icon:2,
            title : "错误",
            btn: ['确定'],
            closeBtn : false
        }, function(i){
            try { okCallback(); } catch (e) { console.log(e);}finally{top.layer.close(i);}
        });
    },
    confirm:function(msg,okCallback,cancelCallback) {
        top.layer.confirm(msg, {
            btn: ['确定','取消'],
            closeBtn : false,
            title : "确认"
        }, function(i){
            try { okCallback(); } catch (e) { console.log(e);}finally{top.layer.close(i);}
        }, function(i){
            try { cancelCallback(); } catch (e) { console.log(e);}finally{top.layer.close(i);}
        });
    },
});


$.fn.serializeObject = function() {
    var o = {};
    var a = this.serializeArray();
    $.each(a, function() {
        if (o[this.name] !== undefined) {
            if (!o[this.name].push) {
                o[this.name] = [o[this.name]];
            }
            o[this.name].push(this.value || '');
        } else {
            o[this.name] = this.value || '';
        }
    });
    return o;
};



function del(id) {
    var baseUrl = $("#searchForm").attr("action");
    var _url = baseUrl + "/delete?ids=" + id;
    $.confirm("确定要删除该记录吗？", function(){
        $.ajax({
            url: _url,
            dataType: "json",
            success: function (result) {
                if (result.code == 0) {
                    $.msgSuccess("删除成功。", function() {
                        $.loadUrl(baseUrl);
                    });
                } else {
                    $.msgFail(result.message);
                }
            },
            error: function (err) {
                top.layer.msg(result.message, {
                    icon: 2
                });
            }
        });
    });
}


function edit() {
    var baseUrl = $("#searchForm").attr("action");

    var aid = $.getChecked();
    if(aid.length == 0) {
        $.alertFail("至少选择一行才能进行修改！");
        return false;
    } else if (aid.length > 1) {
        $.alertFail("只能选择一行才能进行修改！");
        return false;
    }
    var ids = aid.toString();
    var _url = baseUrl + "/form?id=" + ids;
    $.loadUrl(_url);
}



function editForm(id, title,url,width,height) {
    var aid = $.getChecked();
    if(aid.length == 0) {
        $.alertFail("至少选择一行才能进行修改！");
        return false;
    } else if (aid.length > 1) {
        $.alertFail("只能选择一行才能进行修改！");
        return false;
    }
    var ids = aid.toString();
    var _url = url + "?id=" + ids;
    openForm(id, title, _url, width, height);
}


function delSelected(){
    var baseUrl = $("#searchForm").attr("action");

    var aid = $.getChecked();
    var ids = aid.toString();
    if(ids == '') {
        $.alertFail("至少选择一列才能进行删除！");
        return false;
    }
    var _url = baseUrl + "/delete?ids=" + ids;
    $.confirm("确定要删除选中的记录吗？", function(){
        $.ajax({
            url: _url,
            dataType: "json",
            success: function (result) {
                if (result.code == 0) {
                    $.msgSuccess("删除成功。", function() {
                        $.loadUrl(baseUrl);
                    });
                } else {
                    $.msgFail(result.message);
                }
            },
            error: function (err) {
                $.msgFail(result.message);
            }
        });
    });
}



//打开表单
function openForm(id, title,url,width,height){

    if (!width) {
        width = "700px"
    }
    if (!height) {
        height = "330px"
    }

    $.fn.modalOpen({
        id: id,
        title: title,
        url: url,
        btn: null,
        width:  width,
        height: height

    });
}


//打开对话框(添加修改)
function openDialog(title,url,width,height,target){

    if(navigator.userAgent.match(/(iPhone|iPod|Android|ios)/i)){//如果是移动端，就使用自适应大小弹窗
        width='auto';
        height='auto';
    }else{//如果是PC端，根据用户设置的width和height显示。

    }

    top.layer.open({
        type: 2,
        area: [width, height],
        title: title,
        maxmin: true, //开启最大化最小化按钮
        content: url ,
        btn: ['确定', '关闭'],
        yes: function(index, layero){
            var body = top.layer.getChildFrame('body', index);
            var iframeWin = layero.find('iframe')[0]; //得到iframe页的窗口对象，执行iframe页的方法：iframeWin.method();
            var inputForm = body.find('#inputForm');
            iframeWin.contentWindow.doSubmit()

        },
        cancel: function(index){
        }
    });

}

//打开对话框(查看)
function openDialogView(title,url,width,height){


    if(navigator.userAgent.match(/(iPhone|iPod|Android|ios)/i)){//如果是移动端，就使用自适应大小弹窗
        width='auto';
        height='auto';
    }else{//如果是PC端，根据用户设置的width和height显示。

    }
    top.layer.open({
        type: 2,
        area: [width, height],
        title: title,
        maxmin: true, //开启最大化最小化按钮
        content: url ,
        btn: ['关闭'],
        cancel: function(index){
        }
    });

}


jQuery.fn.extend({
    loadOptions: function (url, data, callBack) {
        if (typeof data == 'function' && !callBack) callBack = data, data = null;
        var target = $(this);

        $.getJSON(url, data, function (result) {
            if (result && result.statusCode == 200) {
                target.html('');
                if (!target.hasClass("required")) {
                    target.html($('<option/>').attr('value', '').text('--请选择--'));
                }
                $.each(result.data, function (i, item) {
                    if (item.value == target.data('value')) {
                        target.append($('<option/>').attr('value', item.value).text(item.label).attr("selected", true));
                    } else {
                        target.append($('<option/>').attr('value', item.value).text(item.label));
                    }
                });

                // 回调处理
                if (!callBack) return;
                if (target.val()) {
                    try {
                        callBack(target.val());
                    } catch (e) {
                        console.log(e);
                    }
                }

                // 绑定 on change 事件 : 两个是 配合 地区选择插件
                target.off('change');
                target.on('change', function () {
                    try {
                        callBack($(target).val(), true);
                    } catch (e) {
                        console.log(e);
                    }
                });
            } else {
                alert('获取远程数据失败，请稍后再试！');
            }
        });
    }
});
function getBeforeDate(n) {
    var date = new Date(); //结束时间
    var itemDate = date.getTime() - n; //时间差的毫秒数
    //计算出相差天数
    var days = Math.floor(itemDate / (24 * 3600 * 1000));
    if(days > 0) {
        return '超时' + days + '天';
    }
    //计算出小时数
    var leave1 = itemDate % (24 * 3600 * 1000); //计算天数后剩余的毫秒数
    var hours = Math.floor(leave1 / (3600 * 1000));
    if(hours > 0) {
        return '超时' + hours + '小时';
    }
    return 0;
}
// long型时间转为字符串
function longToDateTimeString(longDate){
    if(longDate != null && longDate != 0){
        var objDate = new Date(longDate);
        var sDateStr = objDate.getFullYear()+ "-";

        if ((objDate.getMonth() + 1 ) < 10) {
            sDateStr += "0" + (objDate.getMonth() + 1) + "-";
        } else {
            sDateStr += objDate.getMonth() + 1 + "-";
        }

        if (objDate.getDate() < 10) {
            sDateStr += "0" + objDate.getDate();
        } else {
            sDateStr += objDate.getDate();
        }
        if(objDate.getHours() < 10){
            sDateStr += " 0" + objDate.getHours();
        } else {
            sDateStr += " " + objDate.getHours();
        }
        if(objDate.getMinutes() < 10){
            sDateStr += ":0" + objDate.getMinutes();
        } else {
            sDateStr += ":" + objDate.getMinutes();
        }
        return sDateStr;
    }else{
        return "";
    }

}
// 将一个Date型数据格式化为：月-日 时:分
function dateFormat(date){
    var month = date.getMonth() + 1 ;
    if(month < 10){
        month = "0" + month;
    }
    var day = date.getDate();
    if(day < 10){
        day = "0" + day; 
    }
    return date.getFullYear()+ "-" + month+ "-" + day;
}
// long型时间转为字符串
function longToDateTimeStringNoYear(longDate){
    if(longDate != null && longDate != 0){
        var objDate = new Date(longDate);
        var sDateStr = '';

        if ((objDate.getMonth() + 1 ) < 10) {
            sDateStr += "0" + (objDate.getMonth() + 1) + "-";
        } else {
            sDateStr += objDate.getMonth() + 1 + "-";
        }

        if (objDate.getDate() < 10) {
            sDateStr += "0" + objDate.getDate();
        } else {
            sDateStr += objDate.getDate();
        }
        if(objDate.getHours() < 10){
            sDateStr += " 0" + objDate.getHours();
        } else {
            sDateStr += " " + objDate.getHours();
        }
        if(objDate.getMinutes() < 10){
            sDateStr += ":0" + objDate.getMinutes();
        } else {
            sDateStr += ":" + objDate.getMinutes();
        }
        return sDateStr;
    }else{
        return "";
    }

}
//long型时间转为字符串
function DateToString(objDate){
	var sDateStr = objDate.getFullYear() + "-";
	
	if ((objDate.getMonth() + 1 ) < 10) {
	    sDateStr += "0" + (objDate.getMonth() + 1) + "-";
	} else {
	    sDateStr += objDate.getMonth() + 1 + "-";
	}
	
	if (objDate.getDate() < 10) {
	    sDateStr += "0" + objDate.getDate();
	} else {
	    sDateStr += objDate.getDate();
	}
	if(objDate.getHours() < 10){
	    sDateStr += " 0" + objDate.getHours();
	} else {
	    sDateStr += " " + objDate.getHours();
	}
	if(objDate.getMinutes() < 10){
	    sDateStr += ":0" + objDate.getMinutes();
	} else {
	    sDateStr += ":" + objDate.getMinutes();
	}
	return sDateStr;

}
function refreshIframe(id){
	var iframe = window.parent.$("#"+id).find("iframe");
	var url = iframe.attr('src');
	iframe.attr('src', url);
}

/* 弹框提示 */
function topTag(msg){
	var _msg =  msg || "网络异常，请稍后再试";
	
	var appendHtml = '<div class="msg_toptag">'+_msg+'</div>';
	$(".msg_toptag").each(function(i,v){
		if($(v).css('opacity') == 0){
			$(v).remove();
		}
	})
	$("body").append(appendHtml);
}
/**
 * 表单验证
 */
var formValidatorObj = {
		
	digits: [/^\d+$/, "请填写数字"]
	,letters: [/^[a-z]+$/i, "请填写字母"]
	,date: [/^\d{4}-\d{2}-\d{2}$/, "请填写有效的日期，格式:yyyy-mm-dd"]
	,time: [/^([01]\d|2[0-3])(:[0-5]\d){1,2}$/, "请填写有效的时间，00:00到23:59之间"]
	,email: [/^[\w\+\-]+(\.[\w\+\-]+)*@[a-z\d\-]+(\.[a-z\d\-]+)*\.([a-z]{2,4})$/i, "请填写有效的邮箱"]
	,url: [/^(https?|s?ftp):\/\/\S+$/i, "请填写有效的网址"]
	,qq: [/^[1-9]\d{4,}$/, "请填写有效的QQ号"]
	,IDcard: [/^\d{6}(19|2\d)?\d{2}(0[1-9]|1[012])(0[1-9]|[12]\d|3[01])\d{3}(\d|X)?$/, "请填写正确的身份证号码"]
	,tel: [/^(?:(?:0\d{2,3}[\- ]?[1-9]\d{6,7})|(?:[48]00[\- ]?[1-9]\d{6}))$/, "请填写有效的电话号码"]
	,mobile: [/^1[3-9]\d{9}$/, "请填写有效的手机号"]
	,zipcode: [/^\d{6}$/, "请检查邮政编码格式"]
	,chinese: [/^[\u0391-\uFFE5]+$/, "请填写中文字符"]
	,username: [/^\w{3,12}$/, "请填写3-12位数字、字母、下划线"]
	,password: [/^[\S]{6,16}$/, "请填写6-16位字符，不能包含空格"]
	,phone: [/^0\d{2,3}-\d{7,8}(-\d{1,6})?$/, "请填写有效的座机号"]
	
	,iptPrice:[/^(0|[1-9][0-9]{0,9})(\.[0-9]{1,2})?$/,"请输入正确的价格"]

}
function validChart(type,val){
	var obj = {
			flag:false,
			msg:""
	}
	if(!tyep || !val){
		obj.msg = "请填写必填项";
		return obj;
	}
	var reg = formValidatorObj[type][0];
	if(!reg){
		obj.msg = "验证项错误";
		return obj;
	}
	if(reg.test(val) == true){//成功
		
	}else{
		
	}
}
function getStartBeforeEndDate(s,e) {
	var reslut = '';
    var itemDate = e - s; //时间差的毫秒数
    //计算出相差天数
    var days = Math.floor(itemDate / (24 * 3600 * 1000));
    if(days > 0) {
    	reslut = days + '天';
    }
    //计算出小时数
    var leave1 = itemDate % (24 * 3600 * 1000); //计算天数后剩余的毫秒数
   
    var hours = Math.floor(leave1 / (3600 * 1000));
    if(hours > 0) {
    	reslut += hours + '小时';
    }
    return reslut;
}

/*IFRAME 高度设置*/
function initIframeHeight(otherH){
	
	var h = Cookies.get('iframeHeight') - $(".content-title").outerHeight() - 20 - 10;
	if(otherH){
		h -= otherH;
	}
	//console.log(Cookies.get('iframeHeight')  + "  :  " + $(".content-title").outerHeight() + "  :  " + h)'
	//$(".center-Panel").css("height",h + 'px');
	$(".center-Panel").css("min-height",h + 'px');
	
}

/*IFRAME 高度设置*/
function initIframeHeight2(otherH){
	
	var h = Cookies.get('iframeHeight') - $(".content-title").outerHeight() - 20 - 10;
	if(otherH){
		h -= otherH;
	}
	$(".center-Panel").css("height",h + 'px');
	$(".center-Panel").css("min-height",h + 'px');
	
}

/*IFRAME 高度设置*/
function initIframeHeightTwoRow(){
	var h = Cookies.get('iframeHeight') - 20 - 10;
	//console.log(Cookies.get('iframeHeight')  + "  :  " + $(".content-title").outerHeight() + "  :  " + h)
	$(".center-Panel").css("height",h + 'px');
}

/* 全选操作 */
function tableCheckBoxAll(s,element){
	if(s.checked){   
        $("."+ element +" :checkbox").prop("checked", true);  
    }else{
    		$("."+ element +" :checkbox").prop("checked", false);
    }
}
/* imgs 为用;分割的字符串 */
function openImg(imgs){
	if(!imgs){
		showWarningDialog({msg:"没有可查看的图片"});
		return false;
	}
	openForm('imgs', '图片预览',
			'common/img?imgs='+imgs, '500px', '550px');
}

/** 漂浮提示框 **/
function showMessage(msg){
	var html = '<div class="self-topic"><div class="topic-div"><i class="iconfont icon-zhuyi"></i>'+
				msg + '</div></div>';
}
/**
 * 显示弹出删除框
 */
function showDelDialog(dialog){
	var new_dalog = {
		type:"config",
		clazz:"del",
		title:"确定删除?",
		msg:dialog.msg,
		back:dialog.back
	}
	showDialog(new_dalog);
}
/**
 * 显示弹出确认框
 */
function showSureDialog(dialog){
	var new_dalog = {
		type:"config",
		clazz:"sure",
		title:"确定操作?",
		msg:dialog.msg,
		back:dialog.back
	}
	showDialog(new_dalog);
}
/**
 * 显示失败弹框
 */
function showFailDialog(dialog){
	var new_dalog = {
			type:"log",
			clazz:"fail",
			title:dialog.title,
			msg:dialog.msg,
			back:dialog.back
		}
		showDialog(new_dalog);
}
/**
 * 提示框
* type => config      || log
* clazz => sure | del || success | fail
* 
* demo:
* 
* showDialog({type:"config",clazz:"sure",title:"是否确认",msg:"来不来?",back:function(){
* 	alert(1);
* }}); 
* showDialog({type:"config",clazz:"del",title:"是否删除",msg:"确定删除?"});
* showDialog({type:"log",clazz:"fail",title:"删除失败",msg:"删除失败请稍后再试"});
**/
function showDialog(dialog){
	var _type = dialog.type || "config";
	var _clazz = dialog.clazz || "sure";
	var _title = dialog.title || "确定操作?";
	var _msg = dialog.msg || "";
	var log_close_time = 3000;
	var _fn = dialog.back || null;
	var model_class,logo_img;
	if(_type == "config"){
		model_class = "operate_"+_clazz+"_modal";
		logo_img = "dialog_logo";
	}else if(_type == "log"){
		model_class = "info_"+_clazz+"_modal";
		logo_img = "dialog_"+_clazz+"_log";
	}
	var headMsg = "";
	var iconName = "";
	if(_clazz == 'del'){
		headMsg = '删除提示';
		iconName = 'icon-gantanhao';
	}else{
		headMsg = '确认提示';
		iconName = 'icon-gou';
	}
	var content_class = "";
	if(window.top && (window.top.length == 1)){
		content_class += 'first';
	}
	$(".self-modal").remove();
	var dialogHtml = '<div class="modal fade self-modal '+model_class+'"  tabindex="-1" role="dialog"  aria-hidden="true">' +
		'<div class="modal-dialog">'+
		'<div class="modal-content '+content_class+'">'+
		'<div class="modal-header newdel">'+
		'<button type="button" class="close" data-dismiss="modal" aria-hidden="true">&times;</button>'+
		'<h5 class="modal-title" >'+headMsg+'</h5>'+
		'</div>'+            
		'<div class="modal-logo-div newdel">'+
		'<div class="modal-logo">'+
		'<i class="iconfont '+iconName+'"></i>'+
		'</div></div>'+
		'<div class="modal-body">'+
		'<div class="modal-body-desc">'+_msg+'</div>'+            
		'</div>';
	if(_type == "config"){
		dialogHtml += '<div class="modal-footer"><div class="newdel"><button type="button" class="btn btn-primary sure-btn" >确定</button>';
		dialogHtml += '<button type="button" data-dismiss="modal" class="btn cancel-btn" >取消</button></div></div>';
	}	
	dialogHtml += '</div></div></div>'; 	
	$("body").append(dialogHtml);			            		
	if(_type == "config"){
		$("."+model_class + " .sure-btn").click(function(){
			$(this).attr("disabled",true);
			$("."+model_class).modal('hide');
			if(_fn)_fn();
		})
	}
	$("."+model_class).modal('show');
	$(".modal-backdrop.fade.in").css("opacity",0);
	if(_type == "log"){//自动关闭
		if(_fn){
			var lastStr = _msg.substring(1,_msg.length);
			var num = 3;
			var timer = self.setInterval(function(){
				if(num == 0){
					window.clearInterval(timer)//结束 
				}else{
					num--;
					$(".modal-body-desc").text(num + lastStr);
				}
			}, 1000);
		}
		setTimeout(function(){
			$("."+model_class).modal('hide');
			if(_fn)_fn();
		},log_close_time);
	}
}
/**
 * 成功提示
 * obj msg 提示信息
 * obj fn 回调方法
 * @param obj
 * @returns
 */
function showSuccessDialog(obj){
	var msg = obj.msg?obj.msg:"操作成功";
	var fn = obj.fn;
	var closeAll = obj.closeAll;
	if(closeAll){
		top.layer.closeAll()
	}
	top.layer.open({
        id: "top-title-tip",
        type: 1,
        title: '',
        closeBtn:0,
        fix: true,
        shade:0,
        content:"<div class='self-tip-msg'><i class='iconfont icon-chenggong'></i>&nbsp;&nbsp;"+msg+"<div>",
        skin:'demo-class',
        offset:'rb',
        time:3000,
        success:function(){
        		if(fn){
        			fn();
        		}
        }
    });
	
}
/**
 * obj msg 警告提示信息
 * obj fn 回调方法
 * @param obj
 * @returns
 */
function showWarningDialog(obj){
	var msg = obj.msg?obj.msg:"操作错误";
	var fn = obj.fn;
	top.layer.open({
        id: "top-title-tip-warn",
        type: 1,
        title: '',
        closeBtn:0,
        fix: true,
        shade:0,
        content:"<div class='self-tip-msg'><i class='iconfont icon-zhuyi'></i>&nbsp;&nbsp;"+msg+"<div>",
        skin:'demo-class',
        offset:'rb',
        time:3000,
        success:function(){
        		if(fn){
        			fn();
        		}
        }
    });
}
/**
 * 弹出菜单，无数据时清楚分页脚标 	
 */
function modalPageFooter(data){
	if(!data || data.length == 0){
		showWarningDialog({msg:"没有相关数据"});
		$(".dataTables_paginate").hide();
		$(".dataTables_info").hide();
	}else{
		$(".dataTables_paginate").show();
		$(".dataTables_info").show();
	}
}

// 添加加载框
function addLoading () {
	var index = layer.load(1, {
		  shade: [0.3,'#fff'] //0.1透明度的白色背景
	});
}

//关闭加载框
function closeLoading () {
	layer.closeAll('loading');
}

//提示框，用于客户、承运商是否继续操作，提示覆盖数据或者新增数据
function showDialogByCS(dialog){
	var _type = dialog.type || "config";
	var _clazz = dialog.clazz || "sure";
	var _title = dialog.title || "确定操作?";
	var _msg = dialog.msg || "";
	var butn = dialog.butn || "";
	var log_close_time = 3000;
	var _fn = dialog.back || null;
	var model_class,logo_img;
	if(_type == "config"){
		model_class = "operate_"+_clazz+"_modal";
		logo_img = "dialog_logo";
	}else if(_type == "log"){
		model_class = "info_"+_clazz+"_modal";
		logo_img = "dialog_"+_clazz+"_log";
	}
	var headMsg = "";
	var iconName = "";
	if(_clazz == 'del'){
		headMsg = '删除提示';
		iconName = 'icon-gantanhao';
	}else{
		headMsg = '确认提示';
		iconName = 'icon-gou';
	}
	
	var content_class = "";
	if(window.top && (window.top.length == 1)){
		content_class += 'first';
	}
	$(".self-modal").remove();
	var dialogHtml = '<div class="modal fade self-modal '+model_class+'"  tabindex="-1" role="dialog"  aria-hidden="true">' +
		'<div class="modal-dialog">'+
		'<div class="modal-content '+content_class+'">'+
		'<div class="modal-header newdel">'+
		'<button type="button" class="close" aria-hidden="true">&times;</button>'+
		'<h5 class="modal-title" >'+headMsg+'</h5>'+
		'</div>'+            
		'<div class="modal-logo-div newdel">'+
		'<div class="modal-logo">'+
		'<i class="iconfont '+iconName+'"></i>'+
		'</div></div>'+
		'<div class="modal-body">'+
//		'<div class="modal-body-title">'+_title+'</div>'+        
		'<div class="modal-body-desc">'+_msg+'</div>'+            
		'</div>';
	if (butn) {
		dialogHtml += '<div class="modal-footer"><div class="newdel"><button type="button" class="btn btn-primary sure-btn" >是</button>';
		dialogHtml += '<button class="btn btn-primary cancel-btn" type="button" >否</button></div></div>';
	} else {
		if(_type == "config"){
			dialogHtml += '<div class="modal-footer"><div class="newdel"><button type="button" class="btn btn-primary sure-btn" >替代</button>';
			dialogHtml += '<button class="btn btn-primary cancel-btn" type="button"  >继续新增</button></div></div>';
		}
	}
	dialogHtml += '</div></div></div>'; 	
	$("body").append(dialogHtml);
	if(_type == "config"){
		$("."+model_class + " .sure-btn").click(function(){
			$(this).attr("disabled",true);
			$("."+model_class).modal('hide');
			if(_fn[0])_fn[0]();
		});
		$("."+model_class + " .cancel-btn").click(function(){
			$(this).attr("disabled",true);
			$("."+model_class).modal('hide');
			if(_fn[1])_fn[1]();
		})
		$("."+model_class + " .close").click(function(){
			$("."+model_class).modal('hide');
			if(_fn[2])_fn[2]();
		})
	}
	$("."+model_class).modal('show');
	$(".modal-backdrop.fade.in").css("opacity",0);
	if(_type == "log"){//自动关闭
		if(_fn){
			var lastStr = _msg.substring(1,_msg.length);
			var num = 3;
			var timer = self.setInterval(function(){
				if(num == 0){
					window.clearInterval(timer)//结束 
				}else{
					num--;
					$(".modal-body-desc").text(num + lastStr);
				}
			}, 1000);
		}
		setTimeout(function(){
			$("."+model_class).modal('hide');
			if(_fn)_fn();
		},log_close_time);
	}
}
//点击index页面LOGO
function toDashboard(){
	var logo = window.parent.$(".logo");
	if(logo[0]){
		logo[0].click()
	}
}
function closeCurrentIf(){
	$.fn.modalClose();
}
//验证数字是否合法
function format_number (obj, type) { // type:1匹配整数，2匹配两位小数，3匹配三位小数
	var reg1 = /^[0-9]+([.]{1}[0-9]+){0,3}$/;  // 匹配只能输入整数或小数并且不能输入负数
	
	var reg2 = /^\d{0,8}\.{0,1}(\d{1,2})?$/;   // 匹配数量只能输入最多两位小数
	var reg3 = /^([1-9]\d{0,}|0)$/;             // 只能输入整数
	var reg4 = /^((?:-?0)|(?:-?[1-9]\d*))(?:\.\d{1,3})?$/; //  最多只能输入三位小数
	var val = $(obj).val();
	if (!reg1.test(val))　{
		val = 0;
	} else {
		if (type == '1') {
			if (!reg3.test(val)) {
				val = 0;
			}
		} else if (type == '2') {
			if (!reg2.test(val)) {
				val = parseFloat(val).toFixed(2);
			}
		} else {
			if (!reg4.test(val)) {
				val = parseFloat(val).toFixed(3);
			}
		}
	}
	$(obj).val(val);
}