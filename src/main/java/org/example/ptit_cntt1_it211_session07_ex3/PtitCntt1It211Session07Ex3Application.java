package org.example.ptit_cntt1_it211_session07_ex3;

import org.example.ptit_cntt1_it211_session07_ex3.service.TransactionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PtitCntt1It211Session07Ex3Application {

    public static void main(String[] args) {
        SpringApplication.run(PtitCntt1It211Session07Ex3Application.class, args);
    }

    @Bean
    public CommandLineRunner runner(TransactionService transactionService){
        return args -> {
            transactionService.withdraw(1000000, "123456");
            transactionService.transfer("Nguyễn Văn A", 500000, "123456");
            transactionService.payBill("123456", 1000000, "123456");
            transactionService.getBalance("123456");
            transactionService.getTransactionHistory("123456");
        };
    }
}
