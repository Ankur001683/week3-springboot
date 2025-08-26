package com.test.demo.service;

import com.test.demo.dto.UserRequest;
import com.test.demo.dto.WalletBalanceResponse;
import com.test.demo.entity.User;
import com.test.demo.error.BadRequestException;
import com.test.demo.error.NotFoundException;



public interface UserService {
    public User createUser(UserRequest request) throws BadRequestException;
    public WalletBalanceResponse getUserBalance(Integer userId) throws NotFoundException;
    public void addBalance(Integer userId, Double amount) throws BadRequestException, NotFoundException;
    public Integer transferFunds(Integer fromWalletId, Integer toWalletId , Double amount) throws BadRequestException, NotFoundException;
}
