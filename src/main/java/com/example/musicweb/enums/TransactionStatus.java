package com.example.musicweb.enums;

import lombok.Getter;

@Getter
public enum TransactionStatus {
    INIT("Chưa thanh toán"),
    VERIFY("Đang xác minh"),
    PROCESS("Đang xử lý"),
    FINISH("Đã thanh toán"),
    CANCEL("Đã hủy"),
    DELETE("Đã xóa"),
    REFUND("Hoàn tiền");

    private final String msg;

    TransactionStatus(String msg) {
        this.msg = msg;
    }

}
