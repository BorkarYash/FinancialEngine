package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Validation Rules applied directly to the DTO
    public record TransferRequest(
        @NotBlank(message = "Sender ID cannot be blank") String fromAccount,
        @NotBlank(message = "Receiver ID cannot be blank") String toAccount,
        @Min(value = 1, message = "Amount must be greater than zero") double amount
    ) {}

    @PostMapping("/transfer")
    public String processTransfer(@Valid @RequestBody TransferRequest request) {
        return transactionService.transfer(
            request.fromAccount(), 
            request.toAccount(), 
            request.amount()
        );
    }
}