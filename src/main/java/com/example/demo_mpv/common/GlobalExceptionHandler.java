package com.example.demo_mpv.common;

/****
 * 你现在 Controller 里靠 if 返回错误，一旦数据库唯一索引冲突、参数类型错、空指针，前端会收到裸 500 堆栈。
 */


import com.example.demo_mpv.bean.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DuplicateKeyException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 捕获唯一索引重复异常（DuplicateKeyException）
     * 场景：数据库设置了唯一约束，比如箱号唯一，重复插入一样的箱号时，会抛出这个异常
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicate(DuplicateKeyException e) {
        // 返回统一失败结果，提示用户检查唯一字段
        return Result.fail(400, "数据重复，请检查箱号等唯一字段");
    }

    /**
     * 捕获参数校验异常（MethodArgumentNotValidException）
     * 场景：@RequestBody 传 JSON，配合 @NotBlank、@Size 这类校验注解校验不通过时触发
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        // 拿到校验出错信息：有字段错误就取提示消息，没有就给默认文案
        String msg = e.getBindingResult().getFieldError() != null
                ? e.getBindingResult().getFieldError().getDefaultMessage()
                : "参数校验失败";
        return Result.fail(400, msg);
    }

    /**
     * 兜底捕获所有其他异常
     * 上面两个异常没匹配上的，都会进到这里
     * 注意：顺序很重要，这个要写在最下面，不然会优先拦截所有异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleAll(Exception e) {
        // 规范：生产环境一定要记录异常日志，方便排查；不要把原始异常信息返回前端，不安全
        // log.error("系统异常", e);
        return Result.fail(500, "系统异常，请稍后重试");
    }

}
