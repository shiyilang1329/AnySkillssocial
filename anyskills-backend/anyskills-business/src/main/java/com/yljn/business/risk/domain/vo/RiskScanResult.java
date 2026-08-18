package com.yljn.business.risk.domain.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 风控扫描结果
 */
@Data
public class RiskScanResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 扫描的规则数量 */
    private Integer scannedRules;

    /** 本次新增命中记录数 */
    private Integer newRecords;

    /** 提示信息 */
    private String message;
}
