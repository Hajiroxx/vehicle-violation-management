package xhu.luy.vms.common;

/** 业务异常：消息会直接显示给用户。 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
