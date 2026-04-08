package com.ecstudy.common.constants;

import com.ecstudy.common.annotation.ConstName;
import com.ecstudy.common.util.ConstUtils;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * Created by admin
 */
public interface DisabledStatus {

    @ConstName(cnName = "启用")
    int ENABLED = 0;

    @ConstName(cnName = "禁用")
    int DISABLED = 1;

    class serializer extends JsonSerializer<Integer> {
        @Override
        public void serialize(Integer value, JsonGenerator jgen, SerializerProvider provider) throws IOException {
            jgen.writeString(ConstUtils.getName(DisabledStatus.class, value));
        }
    }

}
