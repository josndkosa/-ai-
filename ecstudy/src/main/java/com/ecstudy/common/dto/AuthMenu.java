package com.ecstudy.common.dto;

import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Created by amdin
 */
public class AuthMenu implements Serializable {

    private String id;
    private String text;
    private String isOpen;
    private String targetType;
    private String icon;
    private String url;
    private List<AuthMenu> children = Lists.newArrayList();


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getIsOpen() {
        return isOpen;
    }

    public void setIsOpen(String isOpen) {
        this.isOpen = isOpen;
    }

    public String getTargetType() {
        return targetType;
    }

    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<AuthMenu> getChildren() {
        return children;
    }

    public void setChildren(List<AuthMenu> children) {
        this.children = children;
    }
}
