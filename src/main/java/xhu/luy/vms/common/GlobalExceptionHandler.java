package xhu.luy.vms.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/** 把 REST 接口抛出的异常统一转成 {@link Result}。 */
@RestControllerAdvice(basePackages = "xhu.luy.vms.web.api")
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<Void> business(BusinessException e) {
        return Result.fail(e.getMessage());
    }

    /** 同时覆盖 @Valid 校验失败（MethodArgumentNotValidException 是 BindException 的子类）。 */
    @ExceptionHandler(BindException.class)
    public Result<Void> bind(BindException e) {
        if (e.getBindingResult().hasFieldErrors()) {
            return Result.fail(e.getBindingResult().getFieldErrors().get(0).getDefaultMessage());
        }
        return Result.fail("参数校验失败");
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> duplicate(DuplicateKeyException e) {
        return Result.fail("数据重复：名称、编码或账号已存在");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<Void> tooLarge(MaxUploadSizeExceededException e) {
        return Result.fail("上传的文件过大");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> other(Exception e) {
        log.error("接口出现未处理的异常", e);
        return Result.fail("服务器内部错误，请查看后台日志");
    }
}
