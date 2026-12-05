package xhu.luy.vms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 车辆违章信息管理系统 启动类。
 */
@SpringBootApplication
@MapperScan({"xhu.luy.vms.business.mapper", "xhu.luy.vms.system.mapper"})
public class VmsApplication {

    public static final String VERSION = "2.0.0";

    public static void main(String[] args) {
        SpringApplication.run(VmsApplication.class, args);
    }
}
