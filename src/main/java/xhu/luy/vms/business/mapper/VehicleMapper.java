package xhu.luy.vms.business.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import xhu.luy.vms.business.entity.Vehicle;

public interface VehicleMapper {

    List<Vehicle> selectList(@Param("plateNo") String plateNo, @Param("driver") String driver);

    Vehicle selectById(Long id);

    List<Vehicle> selectByPlateNo(String plateNo);

    int insert(Vehicle vehicle);

    int update(Vehicle vehicle);

    int deleteByIds(@Param("ids") List<Long> ids);

    long countAll();

    /** 实际载重大于额定载重的车辆数 */
    long countOverloaded();
}
