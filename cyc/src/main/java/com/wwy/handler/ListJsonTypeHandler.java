package com.wwy.handler;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.apache.ibatis.type.MappedTypes;

import java.util.List;
import java.util.ArrayList;

@MappedTypes(List.class)
public class ListJsonTypeHandler extends JsonTypeHandler<List<String>> {
    private static final ObjectMapper mapper = new ObjectMapper();
    
    public ListJsonTypeHandler() {
        super();
    }

    @Override
    protected JavaType getJavaType() {
        return TypeFactory.defaultInstance()
            .constructCollectionType(ArrayList.class, String.class);
    }
} 