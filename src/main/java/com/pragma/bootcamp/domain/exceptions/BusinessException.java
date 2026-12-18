package com.pragma.bootcamp.domain.exceptions;

import com.pragma.bootcamp.domain.enums.TechnicalMessage;

public class BusinessException extends ProcessorException {
    public BusinessException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage(), technicalMessage);
    }
}
