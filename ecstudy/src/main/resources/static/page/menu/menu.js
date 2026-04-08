/**
 * Created by admin
 */

var ModuleMgr = function () {
    var exports = {};
    exports.options = {};
    exports.options.parentId = "";

    //初始化数据
    exports.initGridPage = function () {
        //layout布局
        $('#layout').layout({
            applyDemoStyles: false,
            onresize: function () {
                $(window).resize();
            },
            height: $.fn.getLayoutHeight()
        });
        //初始化
        $(window).resize(function (e) {
            window.setTimeout(function () {
                $("#layout").css({ "height": $.fn.getLayoutHeight() });
                $('#gridTable').setGridWidth(($('.gridPanel').width()));
                $("#gridTable").setGridHeight($.fn.getGridHeight());
                $("#itemTree").setTreeHeight($.fn.getLayoutContentHeight());
            }, 100);
            e.stopPropagation();
        });

        //查询条件
        $("#queryCondition .dropdown-menu li").click(function () {
            var text = $(this).find('a').html();
            var value = $(this).find('a').attr('data-value');
            $("#queryCondition .dropdown-text").html(text).attr('data-value', value);
        });

        //查询回车
        $('#txt_Keyword').bind('keypress', function (event) {
            if (event.keyCode == "13") {
                $('.lr-search').trigger("click");
            }
        });
        //注册事件
        $(".titlePanel").on("click", ".lr-replace,.lr-add,.lr-edit,.lr-delete,.lr-search", function () {
            var $this = $(this);
            //添加地址
            if ($this.hasClass('lr-replace')) {
                reload();
            }
            else if ($this.hasClass('lr-add')) {
                exports.btnAdd();
            } else if ($this.hasClass('lr-edit')) {
                exports.btnEdit();
            } else if ($this.hasClass('lr-delete')) {
                exports.btnDelete();
            }  else if ($this.hasClass('lr-search')) {
                exports.btnSearch();
            }
        });

    };

    //加载树
    exports.loadTree = function () {

        var item = {
            height: $.fn.getLayoutContentHeight(),
            url: "/admin/menu/list",
            onnodeclick: function (item) {
                exports.options.parentId = item.id;
                $('.lr-search').trigger("click");
            }
        };
        //初始化
        $("#itemTree").treeview(item);

    };
    //加载Grid
    exports.loadGrid = function () {
        var selectedRowIndex = 0;
        exports.options.$gridTable = $("#gridTable");
        exports.options.$gridTable.jqGrid({
            datatype: "json",
            url: "/admin/menu/gridList",
            height: $.fn.getGridHeight(),
            autowidth: true,
            colModel: [
                { label: "主键", name: "id", index: "id", hidden: true },
                { label: "名称", name: "name", index: "name", width: 200, align: "left" },
                { label: "地址", name: "href", index: "href", width: 300, align: "left" },
                { label: "目标", name: "target", index: "target", width: 100, align: "left" },
                { label: "权限标识", name: "permission", index: "permission", width: 100, align: "center" },
                {
                    label: "是否显示", name: "isShow", index: "isShow", width: 100, align: "center",
                    formatter: function (cellvalue, options, rowObject) {
                        return cellvalue == 1 ? "<i class=\"fa fa-toggle-off\"></i>" : "<i class=\"fa fa-toggle-on\"></i>";
                    }
                },
                { label: "备注", name: "remarks", index: "remarks", width: 300, align: "left" }
            ],

            shrinkToFit: false,
            altclass: 'altRowsColour',
            rowNum: "10000",
            rownumbers: true,
            onSelectRow: function () {
                selectedRowIndex = $("#" + this.id).getGridParam('selrow');
            },
            gridComplete: function () {
                $("#" + this.id).setSelection(selectedRowIndex, false);
            }
        });
    }
    //搜索
    exports.btnSearch=function() {

        exports.options.$gridTable.jqGrid('setGridParam', {
            url: "/admin/menu/gridList",
            postData: {
                parentId: exports.options.parentId,
                searchFiled: $("#queryCondition").find('.dropdown-text').attr('data-value'),
                searchValue: $("#txt_Keyword").val()
            },
        }).trigger('reloadGrid');
    }
    //删除
    exports.btnDelete= function () {
        var keyValue = $("#gridTable").jqGridRowValue("id");
        if (keyValue) {
            $.fn.deleteForm({
                url: "/admin/menu/delete",
                param: { ids: keyValue },
                success: function(data) {
                    $("#gridTable").resetSelection();
                    $("#gridTable").trigger("reloadGrid");
                }
            });
        } else {
            $.fn.modalMsg('请选择需要删除的数据项！', "warning");
        }
    }


    //编辑
    exports.btnEdit=function() {
        var keyValue = $("#gridTable").jqGridRowValue("id");
        if (checkedRow(keyValue)) {
            $.fn.modalOpen({
                id: "menu",
                title: '添加菜单',
                url: "/admin/menu/form?id=" + keyValue,
                btn: null,
                width: "700px",
                height: "330px"

            });
        }
    }
    //添加
    exports.btnAdd = function() {
        if (!exports.options.parentId) {
            $.fn.modalMsg('请在左侧选择某一项！', "warning");
            return false;
        }
        // $.loadUrl("/admin/menu/form");

        $.fn.modalOpen({
            id: "menu",
            title: '添加菜单',
            url: '/admin/menu/form?parentId=' + exports.options.parentId,
            btn: null,
            width: "700px",
            height: "330px"

        });
    };

    return exports;
};
