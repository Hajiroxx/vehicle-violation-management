package xhu.luy.vms.common;

/** 统一响应：code 为 0 表示成功，其余为失败，msg 为提示信息。 */
public class Result<T> {

    private int code;
    private String msg;
    private T data;

    public Result() {
    }

    public Result(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<>(0, "", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(0, "", data);
    }

    public static <T> Result<T> fail(String msg) {
        return new Result<>(1, msg == null || msg.isEmpty() ? "操作失败" : msg, null);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
