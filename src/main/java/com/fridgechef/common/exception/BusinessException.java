package com.fridgechef.common.exception;

/**
 * 서비스 로직에서 의도적으로 발생시키는 예외.
 * GlobalExceptionHandler가 ErrorCode에 맞는 상태 코드와 메시지로 응답한다.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
