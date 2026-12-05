package xhu.luy.vms.common;

import com.github.pagehelper.PageInfo;
import java.util.List;

/**
 * 分页结果，字段名与 Layui table 组件默认约定一致：code / msg / count / data。
 * 传入的 list 应是 PageHelper.startPage 之后查询得到的列表。
 */
public class PageResult<T> {

    private int code = 0;
    private String msg = "";
    private long count;
    private List<T> data;

    public static <T> PageResult<T> of(List<T> list) {
        PageInfo<T> info = new PageInfo<>(list);
        PageResult<T> result = new PageResult<>();
        result.count = info.getTotal();
        result.data = info.getList();
        return result;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public long getCount() {
        return count;
    }

    public List<T> getData() {
        return data;
    }
}
