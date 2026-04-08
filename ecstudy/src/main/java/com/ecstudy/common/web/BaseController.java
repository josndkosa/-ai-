package com.ecstudy.common.web;

import com.alibaba.fastjson.JSONObject;
import com.ecstudy.common.core.Digests;
import com.ecstudy.common.core.HttpKit;
import com.ecstudy.common.service.Page;
import com.ecstudy.common.util.DateUtils;
import com.ecstudy.common.util.Encodes;
import com.ecstudy.common.util.StringUtils;
import com.ecstudy.common.result.Result;
import com.ecstudy.common.result.ResultCode;
import com.google.common.collect.Lists;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.util.Date;
import java.util.List;

/**
 * 控制器支持类
 *
 * Created by admin
 */
public abstract class BaseController {


	protected static String REDIRECT = "redirect:";
	protected static String FORWARD = "forward:";
	
	public static final int HASH_INTERATIONS = 1024;
	public static final int SALT_SIZE = 8;

	/**
	 * 日志对象
	 */
	protected Logger logger = LoggerFactory.getLogger(this.getClass());

	/**
	 * 初始化数据绑定
	 * 1. 将所有传递进来的String进行HTML编码，防止XSS攻击
	 * 2. 将字段中Date类型转换为String类型
	 */
	@InitBinder
	protected void initBinder(WebDataBinder binder) {
		// String类型转换，将所有传递进来的String进行HTML编码，防止XSS攻击
		binder.registerCustomEditor(String.class, new PropertyEditorSupport() {
			@Override
			public void setAsText(String text) {
				setValue(StringUtils.isEmpty(text) ? null : StringEscapeUtils.escapeHtml4(text.trim()));
			}
			@Override
			public String getAsText() {
				Object value = getValue();
				return value != null ? value.toString() : "";
			}
		});
		// Date 类型转换
		binder.registerCustomEditor(Date.class, new PropertyEditorSupport() {
			@Override
			public void setAsText(String text) {
				setValue(DateUtils.parseDate(text));
			}
			@Override
			public String getAsText() {
				Object value = getValue();
				return value != null ? DateUtils.formatDateTime((Date)value) : "";
			}
		});
	}


	/**
	 * Page对象兼容DataTable
	 *
	 * @param page
	 * @return
	 */
	public JSONObject renderJson(Page page) {
		JSONObject retJson = new JSONObject();

		retJson.put("iDisplayLength", page.getPageSize());//页面大小
		retJson.put("iTotalRecords", page.getCount());//总行数
		retJson.put("iDisplayStart", page.getPageNo());//当前页号
		retJson.put("data", page.getList());//页面数据
		retJson.put("iTotalDisplayRecords", page.getCount());//页面数量

		return retJson;
	}

	/**
	 *\
	 * @param resultCode
	 * @param data
	 * @return
	 */
	public Result renderJson(ResultCode resultCode, Object data) {
		Result result = new Result();
		result.setMsg(resultCode.getCode(), resultCode.getMsg(), data);
		return result;
	}

	/**
	 *
	 * @param resultCode
	 * @return
	 */
	public Result renderJson(ResultCode resultCode) {
		Result result = new Result();
		result.setMsg(resultCode.getCode(), resultCode.getMsg());
		return result;
	}


	protected List<Long> idsToList(String ids) {
		String[] idArr = StringUtils.split(ids, ",");
		List<Long> idList = Lists.newArrayList();

		for(String id : idArr) {
			idList.add(NumberUtils.toLong(id));
		}
		return idList;
	}

	protected HttpServletRequest getHttpServletRequest() {
		return HttpKit.getRequest();
	}

	protected HttpServletResponse getHttpServletResponse() {
		return HttpKit.getResponse();
	}

	protected HttpSession getSession() {
		return HttpKit.getRequest().getSession();
	}

	protected String getPara(String name) {
		return HttpKit.getRequest().getParameter(name);
	}

	protected void setAttr(String name, Object value) {
		HttpKit.getRequest().setAttribute(name, value);
	}

	protected Integer getSystemInvokCount() {
		return (Integer) this.getHttpServletRequest().getServletContext().getAttribute("systemCount");
	}

	/**
	 * 删除cookie
	 */
	protected void deleteCookieByName(String cookieName) {
		Cookie[] cookies = this.getHttpServletRequest().getCookies();
		for (Cookie cookie : cookies) {
			if (cookie.getName().equals(cookieName)) {
				Cookie temp = new Cookie(cookie.getName(), "");
				temp.setMaxAge(0);
				this.getHttpServletResponse().addCookie(temp);
			}
		}
	}
	
	/**
	 * 生成安全的密码，生成随机的16位salt并经过1024次 sha-1 hash
	 */
	public static String entryptPassword(String plainPassword) {
		byte[] salt = Digests.generateSalt(SALT_SIZE);
		byte[] hashPassword = Digests.sha1(plainPassword.getBytes(), salt, HASH_INTERATIONS);
		return Encodes.encodeHex(salt)+Encodes.encodeHex(hashPassword);
	}

	/**
	 * 验证密码
	 * @param plainPassword 明文密码
	 * @param password 密文密码
	 * @return 验证成功返回true
	 */
	public static boolean validatePassword(String plainPassword, String password) {
		byte[] salt = Encodes.decodeHex(password.substring(0,16));
		byte[] hashPassword = Digests.sha1(plainPassword.getBytes(), salt, HASH_INTERATIONS);
		return password.equals(Encodes.encodeHex(salt)+Encodes.encodeHex(hashPassword));
	}

}
