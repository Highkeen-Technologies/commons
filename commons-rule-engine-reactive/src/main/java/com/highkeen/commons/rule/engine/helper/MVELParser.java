package com.highkeen.commons.rule.engine.helper;

import java.util.Map;

import org.mvel2.MVEL;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class MVELParser {
															
    public boolean parseMvelExpression( String expression, Map<String, Map<String,Object>> inputObject){
        try {
            return MVEL.evalToBoolean(expression,inputObject,inputObject.get("input"));
        }catch (Exception e){
            log.error("Can not parse Mvel Expression : {} Error: {}", expression, e.getMessage());
        }
        
        return false;
    }
    
    public boolean parseMvelExpression( String expression, Object inputObject){
        try {
            return MVEL.evalToBoolean(expression,inputObject);
        }catch (Exception e){
            log.error("Can not parse Mvel Expression : {} Error: {}", expression, e.getMessage());
        }
        return false;
    }
}

