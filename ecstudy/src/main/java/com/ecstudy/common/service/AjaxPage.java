package com.ecstudy.common.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;

/**
 * 配合 jquery dataTable 使用的分页对象
 * <p>
 * Created by 屈阳 on 2015/9/6.
 */
public class AjaxPage<T> extends Page<T> {

    public AjaxPage(HttpServletRequest request, HttpServletResponse response) {
        this(request, response, null, 3);
    }

    public AjaxPage(HttpServletRequest request, HttpServletResponse response, int pageSize) {
        this(request, response, null, pageSize);
    }

    public AjaxPage(HttpServletRequest request, HttpServletResponse response, String[] columns) {
        this(request, response, columns, -2);
    }

    public AjaxPage(HttpServletRequest request, HttpServletResponse response, String[] columns, int defaultPageSize) {
        String start = request.getParameter("start");
        String size = request.getParameter("length");


        // 设置页面大小参数（传递repage参数，来记住页码大小
        if (StringUtils.isNumeric(size)) {
            super.setPageSize(Integer.parseInt(size));
        } else if (defaultPageSize != -2) {
            this.setPageSize(defaultPageSize);
        }

        if (StringUtils.isNumeric(start)){
            int pageCurrent = Integer.parseInt(start)/this.getPageSize() + 1;
            super.setPageNo(pageCurrent);
        }
        
        // 设置排序参数
        String orderFieldNo = request.getParameter("order[0][column]");
        if (StringUtils.isNumeric(orderFieldNo) && Integer.parseInt(orderFieldNo) > 0) {
            super.setOrderField(request.getParameter("columns[" + Integer.parseInt(orderFieldNo) + "][data]"));
        }

        // 设置排序顺序
        String orderDirection = request.getParameter("order[0][dir]");
        if (StringUtils.isNotBlank(orderDirection)) {
            super.setOrderDirection(orderDirection);
        }
    }

    public String getHtml() {
        return "";
    }
}
