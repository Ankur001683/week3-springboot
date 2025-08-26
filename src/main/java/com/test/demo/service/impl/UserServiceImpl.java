package com.test.demo.service.impl;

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
import com.test.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private CurrencyRepository currencyRepository;
    @Autowired
    private TransactionRepository transcationRepository;
    @Override
    public User createUser(UserRequest request) throws BadRequestException {
        if(userRepository.existsByEmailId(request.getEmailId())){
            throw new BadRequestException("Email already registered");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setEmailId(request.getEmailId());

        Currency currency =
                currencyRepository.findByAbbrevation("Rs")
                        .orElseGet(() -> {
                            Currency newCurrency = new Currency();
                            newCurrency.setName("Indian Rupee");
                            newCurrency.setAbbrevation("Rs");
                            return currencyRepository.save(newCurrency);
                                }

                        );
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(0.0);
        wallet.setCurrency(currency);
         user.setWallet(wallet);
         return userRepository.save(user);

    }

    @Override
    public WalletBalanceResponse getUserBalance(Integer userId) throws NotFoundException {
        User user = userRepository.findById(userId).orElseThrow(()->
                new NotFoundException("User not found"));
        return new WalletBalanceResponse(
                user.getId(),
                user.getWallet().getBalance(),
                user.getWallet().getCurrency().getAbbrevation()
        );
    }

    @Override
    public void addBalance(Integer userId, Double amount) throws BadRequestException, NotFoundException {
        if(amount <= 0) throw new BadRequestException("Amount must be greater than 0");
        Wallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(()-> new
                        NotFoundException("Wallet not Found"));
        wallet.setBalance(wallet.getBalance()+amount);
        Transaction txn = new Transaction();
        txn.setWallet(wallet);
        txn.setAmount(amount);
        txn.setStatus("CREDIT");
        txn.setDate(LocalDate.now());
        txn.setTime(LocalTime.now());
        wallet.getTransactions().add(txn);
        walletRepository.save(wallet);
    }

    @Override
    public Integer transferFunds(Integer fromWalletId, Integer toWalletId, Double amount) throws BadRequestException, NotFoundException {
        if(amount <= 0) throw new BadRequestException("Amount must be greater than 0");
        Wallet fromWallet = walletRepository.findById(fromWalletId)
                .orElseThrow(()-> new
                        NotFoundException("Sender wallet not found"));
        Wallet toWallet = walletRepository.findById(toWalletId)
                .orElseThrow(()-> new
                        NotFoundException("Reciever wallet not found"));
        if(fromWallet.getBalance() < amount){
            throw new
                    BadRequestException("Insufficient Balance");
        }
        fromWallet.setBalance(fromWallet.getBalance()-amount);
        toWallet.setBalance(toWallet.getBalance()+amount);

        Transaction txn = new Transaction();
        txn.setWallet(fromWallet);
        txn.setAmount(amount);
        txn.setStatus("DEBIT");
        txn.setDate(LocalDate.now());
        txn.setTime(LocalTime.now());

        Transaction txn2 = new Transaction();
        txn2.setWallet(fromWallet);
        txn2.setAmount(amount);
        txn2.setStatus("CREDIT");
        txn2.setDate(LocalDate.now());
        txn2.setTime(LocalTime.now());

        fromWallet.getTransactions().add(txn);
        toWallet.getTransactions().add(txn2);

        walletRepository.save(fromWallet);
        walletRepository.save(toWallet);
       transcationRepository.save(txn);
      transcationRepository.save(txn2);
        return txn.getId();
    }

}
