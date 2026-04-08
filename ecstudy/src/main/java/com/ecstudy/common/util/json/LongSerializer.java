package com.ecstudy.common.util.json;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.ecstudy.common.util.StringUtils;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * Created by admin
 */
public class LongSerializer implements ObjectSerializer {

    public static LongSerializer instance = new LongSerializer();

    public LongSerializer() {
    }

    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        SerializeWriter out = serializer.out;
        if(object == null) {
            out.writeNull(SerializerFeature.WriteNullNumberAsZero);
        } else {
            long value = ((Long)object).longValue();
            out.writeString(StringUtils.defaultString(value));
            if(out.isEnabled(SerializerFeature.WriteClassName) && value <= 2147483647L && value >= -2147483648L && fieldType != Long.class) {
                out.write(76);
            }
        }
    }
}
