package com.wwy.handler;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.apache.ibatis.type.MappedTypes;

import java.util.Map;
import java.util.HashMap;

@MappedTypes(Map.class)
public class MapJsonTypeHandler extends JsonTypeHandler<Map<String, Double>> {
    private static final ObjectMapper mapper = new ObjectMapper();
    
    public MapJsonTypeHandler() {
        super();
    }

    @Override
    protected JavaType getJavaType() {
        return TypeFactory.defaultInstance()
            .constructMapType(HashMap.class, String.class, Double.class);
    }
} 