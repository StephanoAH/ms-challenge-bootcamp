package com.pragma.bootcamp.domain.exceptions;

import com.pragma.bootcamp.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {
    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }

    public TechnicalException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage(), technicalMessage);
    }
}
