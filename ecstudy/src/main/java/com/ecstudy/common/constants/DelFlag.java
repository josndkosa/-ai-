package com.ecstudy.common.constants;


import com.ecstudy.common.util.ConstUtils;
import com.ecstudy.common.annotation.ConstName;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * 删除标识符
 */
public interface DelFlag {

    @ConstName(cnName = "未删除")
    int NORMAL = 0;

    @ConstName(cnName = "删除")
    int DELETE = 1;

    class serializer extends JsonSerializer<Integer> {
        @Override
        public void serialize(Integer value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
            jgen.writeString(ConstUtils.getName(DelFlag.class, value));
        }
    }
}
