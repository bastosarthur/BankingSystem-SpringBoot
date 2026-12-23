package org.example.services;

import org.example.dto.responses.TransactionResponse;
import org.example.exceptions.ResourceNotFoundException;
import org.example.exceptions.TransactionNotFoundException;
import org.example.exceptions.UnauthorizedAccessException;
import org.example.repositories.AccountRepository;
import org.example.repositories.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionQueryService {

    private final TransactionRepository txRep;

    public TransactionQueryService(TransactionRepository txRep) {
        this.txRep = txRep;
    }

    public TransactionResponse findTransaction(Long accountNumber, Long transactionId) {

        TransactionResponse response = txRep.findTransactionById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found."));

        if (!accountNumber.equals(response.senderAccount()) && !accountNumber.equals(response.recipientAccount())) {
            throw new UnauthorizedAccessException();
        }

        return response;
    }

    public List<TransactionResponse> accountTxHistory(Long accountNumber) {

        List<TransactionResponse> responseList = txRep.accountTxHistory(accountNumber)
                .orElse(null);

        return responseList;
    }
}
