package com.test.demo;

import com.test.demo.dto.UserRequest;
import com.test.demo.dto.WalletBalanceResponse;
import com.test.demo.entity.Currency;
import com.test.demo.entity.Transaction;
import com.test.demo.entity.User;
import com.test.demo.entity.Wallet;
import com.test.demo.error.BadRequestException;
import com.test.demo.error.NotFoundException;
import com.test.demo.repository.CurrencyRepository;
import com.test.demo.repository.TransactionRepository;
import com.test.demo.repository.UserRepository;
import com.test.demo.repository.WalletRepository;
import com.test.demo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;


@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private CurrencyRepository currencyRepository;
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRequest request;
    @Mock
    private Currency currency;
    @Mock
    private User savedUser;
    @Mock
    private Transaction transaction;
    @Mock
    private Wallet wallet;
    @InjectMocks
    private UserServiceImpl userService;


    @Test
    void testCreateUser_EmailAlreadyExists(){
        Mockito.when(request.getEmailId()).thenReturn("joy@gmail.com");
        Mockito.when(userRepository.existsByEmailId("joy@gmail.com")).thenReturn(true);
        BadRequestException thrown = assertThrows(BadRequestException.class,()-> userService.createUser(request));
        assertEquals("Email already registered",thrown.getMessage());
    }
    @Test
    void testCreateUser_WithExistingCurrency() throws BadRequestException {
        Mockito.when(request.getEmailId()).thenReturn("joy@gmail.com");
        Mockito.when(userRepository.existsByEmailId("joy@gmail.com")).thenReturn(false);
        Mockito.when(currencyRepository.findByAbbrevation("Rs")).thenReturn(Optional.of(currency));
        Mockito.when(userRepository.save(any(User.class))).thenReturn(savedUser);
        User result = userService.createUser(request);
        assertNotNull(result);
    }
    @Test
    void testCreateUser_WithNewCurrency() throws BadRequestException {
        Mockito.when(request.getEmailId()).thenReturn("joy@gmail.com");
        Mockito.when(userRepository.existsByEmailId("joy@gmail.com")).thenReturn(false);
        Mockito.when(currencyRepository.findByAbbrevation("Rs")).thenReturn(Optional.empty());
        Mockito.when(currencyRepository.save(any(Currency.class))).thenReturn(currency);
        Mockito.when(userRepository.save(any(User.class))).thenReturn(savedUser);
        User result = userService.createUser(request);
        assertNotNull(result);
    }
    @Test
    void testGetUserBalance_Success() throws NotFoundException{
        Mockito.when(userRepository.findById(1)).thenReturn(Optional.of(savedUser));
        Mockito.when(savedUser.getId()).thenReturn(1);
        Mockito.when(savedUser.getWallet()).thenReturn(wallet);
        Mockito.when(wallet.getBalance()).thenReturn(200.0);
        Mockito.when(wallet.getCurrency()).thenReturn(currency);
        Mockito.when(currency.getAbbrevation()).thenReturn("Rs");
        WalletBalanceResponse response = userService.getUserBalance(1);
        assertNotNull(response);
    }
    @Test
    void testGetUserBalance_NotFound() throws NotFoundException{
        Mockito.when(userRepository.findById(100)).thenReturn(Optional.empty());
        NotFoundException thrown = assertThrows(NotFoundException.class,()-> userService.getUserBalance(100));
        assertEquals("User not found",thrown.getMessage());
    }
    @Test
    void testAddBalance_Success() throws BadRequestException, NotFoundException {
        Mockito.when(walletRepository.findByUserId(1)).thenReturn(Optional.of(wallet));
        Mockito.when(wallet.getBalance()).thenReturn(200.0);
        Mockito.when(walletRepository.save(wallet)).thenReturn(wallet);
        userService.addBalance(1,200.0);
        assertEquals(200.0,wallet.getBalance());
    }
    @Test
    void testAddBalance_InvalidAmount(){
        BadRequestException thrown = assertThrows(BadRequestException.class,()-> userService.addBalance(1,-10.0));
        assertEquals("Amount must be greater than 0",thrown.getMessage());
    }
    @Test
    void transferFunds_InsufficientFund(){
        Integer fromWalletId =1 ;
        Integer toWalletId =2;
        Double amount = 1000.0;
        Mockito.when(walletRepository.findById(1)).thenReturn(Optional.of(wallet));
        Mockito.when(walletRepository.findById(2)).thenReturn(Optional.of(wallet));
        Mockito.when(wallet.getBalance()).thenReturn(500.0);
        BadRequestException thrown = assertThrows(BadRequestException.class,()-> userService.transferFunds(fromWalletId,toWalletId,amount));
        assertEquals("Insufficient Balance",thrown.getMessage());
    }
    @Test
    void transferFunds_Success() throws BadRequestException, NotFoundException {
        Integer fromWalletId =1 ;
        Integer toWalletId =2;
        Double amount = 100.0;
        Mockito.when(walletRepository.findById(1)).thenReturn(Optional.of(wallet));
        Mockito.when(walletRepository.findById(2)).thenReturn(Optional.of(wallet));
        Mockito.when(wallet.getBalance()).thenReturn(500.0);
        Mockito.when(walletRepository.save(wallet)).thenReturn(wallet);
        Mockito.when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        userService.transferFunds(fromWalletId,toWalletId,amount);
        assertEquals(500.0, wallet.getBalance());
    }


}
