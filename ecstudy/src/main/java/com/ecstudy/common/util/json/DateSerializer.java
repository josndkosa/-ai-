package com.ecstudy.common.util.json;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.ecstudy.common.util.DateUtils;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Date;

/**
 * Created by admin
 */
public class DateSerializer implements ObjectSerializer {

    public static DateSerializer instance = new DateSerializer();

    public DateSerializer() {
    }

    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        SerializeWriter out = serializer.out;
        if(object == null) {
            out.writeNull(SerializerFeature.WriteNullNumberAsZero);
        } else {
            String objectStr = DateUtils.formatDateTime((Date)object);
            out.writeString(objectStr);
        }
    }
}
