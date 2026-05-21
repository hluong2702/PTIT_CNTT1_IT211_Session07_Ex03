package org.example.ptit_cntt1_it211_session07_ex3.service;

import org.example.ptit_cntt1_it211_session07_ex3.annotation.RequiresOTP;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @RequiresOTP
    public String withdraw(double amount, String otp) {
        return String.format("Rút tiền thành công: %.0f VNĐ", amount);
    }

    @RequiresOTP
    public String transfer(String toUser, double amount, String otp) {
        return String.format("Chuyển khoản thành công: %.0f VNĐ → %s", amount, toUser);
    }

    @RequiresOTP
    public String payBill(String billCode, double amount, String otp) {
        return String.format("Thanh toán hóa đơn %s thành công: %.0f VNĐ", billCode, amount);
    }

    public String getBalance(String accountId) {
        // Không có @RequiresOTP — Aspect không can thiệp
        return String.format("Số dư tài khoản %s: 10,500,000 VNĐ", accountId);
    }

    public String getTransactionHistory(String accountId) {
        return String.format("Lịch sử 5 giao dịch gần nhất của tài khoản %s", accountId);
    }
}