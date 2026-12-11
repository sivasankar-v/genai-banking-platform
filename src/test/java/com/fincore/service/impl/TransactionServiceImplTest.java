package com.fincore.service.impl;

import com.fincore.dto.TransactionResponse;
import com.fincore.dto.TransferRequest;
import com.fincore.dto.WithdrawRequest;
import com.fincore.entity.Account;
import com.fincore.entity.Transaction;
import com.fincore.enums.AccountStatus;
import com.fincore.exception.BusinessException;
import com.fincore.exception.ResourceNotFoundException;
import com.fincore.mapper.TransactionMapper;
import com.fincore.repository.AccountRepository;
import com.fincore.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private Account account(String number, String balance) {
        return Account.builder()
                .accountNumber(number)
                .balance(new BigDecimal(balance))
                .status(AccountStatus.ACTIVE)
                .build();
    }

    @Test
    void transfer_movesMoneyBetweenAccounts() {
        Account source = account("ACC001", "1000.00");
        Account destination = account("ACC002", "200.00");
        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(source));
        when(accountRepository.findByAccountNumber("ACC002")).thenReturn(Optional.of(destination));
        when(transactionRepository.existsByTransactionId(anyString())).thenReturn(false);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionMapper.toResponse(any(Transaction.class))).thenReturn(new TransactionResponse());

        TransferRequest request = new TransferRequest("ACC001", "ACC002", new BigDecimal("300.00"), "rent");
        transactionService.transfer(request);

        assertThat(source.getBalance()).isEqualByComparingTo("700.00");
        assertThat(destination.getBalance()).isEqualByComparingTo("500.00");
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transfer_failsWhenBalanceIsInsufficient() {
        Account source = account("ACC001", "100.00");
        Account destination = account("ACC002", "0.00");
        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(source));
        when(accountRepository.findByAccountNumber("ACC002")).thenReturn(Optional.of(destination));

        TransferRequest request = new TransferRequest("ACC001", "ACC002", new BigDecimal("500.00"), null);

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient");
        assertThat(source.getBalance()).isEqualByComparingTo("100.00");
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void transfer_failsWhenSourceAndDestinationAreTheSame() {
        TransferRequest request = new TransferRequest("ACC001", "ACC001", new BigDecimal("10.00"), null);

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(BusinessException.class);
        verify(accountRepository, never()).findByAccountNumber(anyString());
    }

    @Test
    void transfer_failsWhenSourceAccountDoesNotExist() {
        when(accountRepository.findByAccountNumber("MISSING")).thenReturn(Optional.empty());

        TransferRequest request = new TransferRequest("MISSING", "ACC002", new BigDecimal("10.00"), null);

        assertThatThrownBy(() -> transactionService.transfer(request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void withdraw_failsWhenBalanceIsInsufficient() {
        Account account = account("ACC001", "50.00");
        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(account));

        WithdrawRequest request = new WithdrawRequest();
        request.setAccountNumber("ACC001");
        request.setAmount(new BigDecimal("80.00"));

        assertThatThrownBy(() -> transactionService.withdraw(request))
                .isInstanceOf(BusinessException.class);
        assertThat(account.getBalance()).isEqualByComparingTo("50.00");
    }
}
