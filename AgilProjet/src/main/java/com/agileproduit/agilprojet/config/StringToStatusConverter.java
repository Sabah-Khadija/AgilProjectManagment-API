package com.agileproduit.agilprojet.config;

import com.agileproduit.agilprojet.model.Status;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToStatusConverter implements Converter<String, Status> {
    @Override
    public Status convert(String source) {
        try {
            return Status.fromDisplayName(source);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}