package com.example.demo_mpv.bean;



import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 款箱实体类
 * 学习点：
 * 1. @TableName("cash_box")：Java 类名 CashBox 映射数据库表 cash_box
 * 2. @TableId(type = IdType.AUTO)：主键自增，插入后 MP 会把生成的 id 回填到对象
 * 3. 字段驼峰命名 boxNo，MP 默认自动映射下划线 box_no
 * 4. Lombok @Data：自动生成 getter/setter/toString/equals/hashCode
 */


public class CashBox {

    /** 主键ID */

    private Long id;

    /** 箱号，对应 box_no */
    @NotBlank(message = "箱号不能为空")
    private String boxNo;

    /** 所属客户，对应 customer */
    @DecimalMin(value = "0", message = "金额不能为负数")
    private String customer;

    /** 金额(元)，对应 amount，必须用 BigDecimal 保证精度 */
    private BigDecimal amount;

    public CashBox() {
    }

    @Override
    public String toString() {
        return "CashBox{" +
                "id=" + id +
                ", boxNo='" + boxNo + '\'' +
                ", customer='" + customer + '\'' +
                ", amount=" + amount +
                ", location='" + location + '\'' +
                ", status='" + status + '\'' +
                ", updateTime=" + updateTime +
                ", createTime=" + createTime +
                '}';
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBoxNo() {
        return boxNo;
    }

    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }



    public CashBox(Long id, String boxNo, String customer, BigDecimal amount, String location, String status, LocalDateTime updateTime, LocalDateTime createTime) {
        this.id = id;
        this.boxNo = boxNo;
        this.customer = customer;
        this.amount = amount;
        this.location = location;
        this.status = status;
        this.updateTime = updateTime;
        this.createTime = createTime;
    }
    /** 当前位置，对应 location */
    private String location;
    /** 状态：in在库、transit押运中、out已出库，对应 status */
    private String status;

    /** 最近更新时间，对应 update_time */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 创建时间，对应 create_time（如果表里有就加，没有可删） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private Integer deleted;
    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }


}