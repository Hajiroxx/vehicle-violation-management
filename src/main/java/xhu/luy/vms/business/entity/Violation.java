package xhu.luy.vms.business.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 车辆违章记录。 */
public class Violation {

    /** 处理状态：未处理 */
    public static final int STATUS_OPEN = 0;
    /** 处理状态：已处理 */
    public static final int STATUS_DONE = 1;

    private Long id;

    @NotBlank(message = "车牌号不能为空")
    private String plateNo;

    /** 关联的车辆信息 id，车辆未登记时可为空 */
    private Long vehicleId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate violationDate;

    /** 违章地点 */
    private String location;

    /** 违章类型：超限运输、超载运输、遮挡号牌、冲卡逃逸、其它 */
    private String violationType;

    /** 交警扣分 */
    @PositiveOrZero(message = "扣分不能为负数")
    private Integer deduction;

    /** 交警罚款（元） */
    @PositiveOrZero(message = "交警罚款不能为负数")
    private Double fineByPolice;

    /** 运管罚款（元） */
    @PositiveOrZero(message = "运管罚款不能为负数")
    private Double fineByTm;

    /** 0 未处理，1 已处理 */
    private Integer status = STATUS_OPEN;

    /** 执法人员 */
    private String officer;

    private String remark;

    private Long createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    /** 交警罚款 + 运管罚款；两项都为空时返回 null。 */
    public Double getTotalFine() {
        return fineByPolice == null && fineByTm == null ? null
                : (fineByPolice == null ? 0 : fineByPolice) + (fineByTm == null ? 0 : fineByTm);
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

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public LocalDate getViolationDate() {
        return violationDate;
    }

    public void setViolationDate(LocalDate violationDate) {
        this.violationDate = violationDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getViolationType() {
        return violationType;
    }

    public void setViolationType(String violationType) {
        this.violationType = violationType;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getOfficer() {
        return officer;
    }

    public void setOfficer(String officer) {
        this.officer = officer;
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
