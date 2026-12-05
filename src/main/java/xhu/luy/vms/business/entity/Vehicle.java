package xhu.luy.vms.business.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 车辆信息（说明书 表 3-1）。载重单位吨，罚款单位元。 */
public class Vehicle {

    private Long id;

    @NotBlank(message = "车牌号不能为空")
    private String plateNo;

    /** 登记日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate recordDate;

    /** 查扣地点 */
    private String detainAddress;

    /** 驾驶员姓名 */
    private String driver;

    /** 额定载重（吨） */
    @PositiveOrZero(message = "额定载重不能为负数")
    private Double carryingInLaw;

    /** 实际载重（吨） */
    @PositiveOrZero(message = "实际载重不能为负数")
    private Double carryingReality;

    /** 交警扣分 */
    @PositiveOrZero(message = "扣分不能为负数")
    private Integer deduction;

    /** 交警罚款（元） */
    @PositiveOrZero(message = "交警罚款不能为负数")
    private Double fineByPolice;

    /** 运管罚款（元） */
    @PositiveOrZero(message = "运管罚款不能为负数")
    private Double fineByTm;

    /** 出发地 */
    private String startingPoint;

    /** 目的地 */
    private String destination;

    private String remark;

    private Long createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /** 超限量 = 实际载重 − 额定载重，任一为空时返回 null。 */
    public Double getOverload() {
        return carryingReality == null || carryingInLaw == null ? null : carryingReality - carryingInLaw;
    }

    /** 超限率 = 超限量 ÷ 额定载重。 */
    public Double getOverloadRate() {
        Double overload = getOverload();
        return overload == null || carryingInLaw <= 0 ? null : overload / carryingInLaw;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlateNo() {
        return plateNo;
    }

    public void setPlateNo(String plateNo) {
        this.plateNo = plateNo;
    }

    public LocalDate getRecordDate() {
        return recordDate;
    }

    public void setRecordDate(LocalDate recordDate) {
        this.recordDate = recordDate;
    }

    public String getDetainAddress() {
        return detainAddress;
    }

    public void setDetainAddress(String detainAddress) {
        this.detainAddress = detainAddress;
    }

    public String getDriver() {
        return driver;
    }

    public void setDriver(String driver) {
        this.driver = driver;
    }

    public Double getCarryingInLaw() {
        return carryingInLaw;
    }

    public void setCarryingInLaw(Double carryingInLaw) {
        this.carryingInLaw = carryingInLaw;
    }

    public Double getCarryingReality() {
        return carryingReality;
    }

    public void setCarryingReality(Double carryingReality) {
        this.carryingReality = carryingReality;
    }

    public Integer getDeduction() {
        return deduction;
    }

    public void setDeduction(Integer deduction) {
        this.deduction = deduction;
    }

    public Double getFineByPolice() {
        return fineByPolice;
    }

    public void setFineByPolice(Double fineByPolice) {
        this.fineByPolice = fineByPolice;
    }

    public Double getFineByTm() {
        return fineByTm;
    }

    public void setFineByTm(Double fineByTm) {
        this.fineByTm = fineByTm;
    }

    public String getStartingPoint() {
        return startingPoint;
    }

    public void setStartingPoint(String startingPoint) {
        this.startingPoint = startingPoint;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
