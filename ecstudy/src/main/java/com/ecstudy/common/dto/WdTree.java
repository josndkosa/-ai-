package com.ecstudy.common.dto;


import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Created by admin
 */
public class WdTree implements Serializable {

    private String id;
    private String text;
    private String value;
    private String img;
    private String parentnodes;
    private boolean showcheck;
    private boolean isexpand;
    private boolean complete;
    private boolean hasChildren;
    List<WdTree> ChildNodes = Lists.newArrayList();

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

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getParentnodes() {
        return parentnodes;
    }

    public void setParentnodes(String parentnodes) {
        this.parentnodes = parentnodes;
    }

    public boolean isShowcheck() {
        return showcheck;
    }

    public void setShowcheck(boolean showcheck) {
        this.showcheck = showcheck;
    }

    public boolean isIsexpand() {
        return isexpand;
    }

    public void setIsexpand(boolean isexpand) {
        this.isexpand = isexpand;
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete(boolean complete) {
        this.complete = complete;
    }

    public boolean isHasChildren() {
        return hasChildren;
    }

    public void setHasChildren(boolean hasChildren) {
        this.hasChildren = hasChildren;
    }


    public List<WdTree> getChildNodes() {
        return ChildNodes;
    }

    public void setChildNodes(List<WdTree> childNodes) {
        ChildNodes = childNodes;
    }
}
