package com.test.demo;

import com.test.demo.controller.UserController;
import com.test.demo.dto.UserRequest;
import com.test.demo.dto.UserRequestResponse;
import com.test.demo.dto.WalletBalanceResponse;
import com.test.demo.entity.User;
import com.test.demo.error.BadRequestException;
import com.test.demo.error.NotFoundException;
import com.test.demo.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {
    @Mock
    private UserService userService;
    @InjectMocks
    private UserController userController;
    @Mock
    private UserRequest request;
    @Mock
    private User mockUser;
    @Mock
    private WalletBalanceResponse walletBalanceResponse;
    @Test
    void testCreateUser_Success() throws BadRequestException, NotFoundException {
        Mockito.when(userService.createUser(any(UserRequest.class))).thenReturn(mockUser);
        ResponseEntity<EntityModel<UserRequestResponse>> response =
                userController.createUser(request);
        assertEquals(HttpStatus.CREATED,response.getStatusCode());
        assertNotNull(response.getBody());
    }
    @Test
    void testCreateUser_InvalidRequest()throws BadRequestException{
        Mockito.when(userService.createUser(any(UserRequest.class))).thenThrow(new BadRequestException("Email id is not in required format"));
        BadRequestException thrown = assertThrows(BadRequestException.class,()-> userController.createUser(request));
        assertEquals("Email id is not in required format",thrown.getMessage());
    }
    @Test
    void testGetUser_Success() throws NotFoundException {
        Integer userId=1;
        Mockito.when(userService.getUserBalance(userId)).thenReturn(walletBalanceResponse);
        ResponseEntity<WalletBalanceResponse> response =  userController.getUser(userId);
        assertEquals(HttpStatus.OK,response.getStatusCode());
        assertNotNull(response.getBody());
    }
    @Test
    void testGetUser_NotFound() throws NotFoundException {
        Integer userId=999;
        Mockito.when(userService.getUserBalance(userId)).thenThrow(new NotFoundException("User not found"));
        NotFoundException thrown = assertThrows(NotFoundException.class,()-> userController.getUser(userId));
        assertEquals("User not found",thrown.getMessage());
    }
    @Test
    void testAddBalance_Success() throws BadRequestException, NotFoundException {
        Integer userId=1;
        Double amount = 100.0;
        doNothing().when(userService).addBalance(userId,amount);
        ResponseEntity<EntityModel<UserRequestResponse>> response =
                userController.addBalance(userId,amount);
        assertNotNull(response);
    }
    @Test
    void testAddBalance_UserNotFound() throws BadRequestException, NotFoundException {
        Integer userId=999;
        Double amount = 100.0;
        doThrow(new NotFoundException("User not found")).when(userService).addBalance(userId,amount);
        NotFoundException thrown = assertThrows(NotFoundException.class,()-> userController.addBalance(userId,amount));
        assertEquals("User not found",thrown.getMessage());
    }
    @Test
    void testTransferFunds_Success() throws BadRequestException, NotFoundException {
        Integer fromWalletId =1 ;
        Integer toWalletId =2;
        Double amount = 100.0;
        Integer txnId = 3;
        Mockito.when(userService.transferFunds(fromWalletId,toWalletId,amount)).thenReturn(txnId);
        ResponseEntity<EntityModel<UserRequestResponse>> response = userController.transferFunds(fromWalletId,toWalletId,amount);
        assertNotNull(response);
    }
    @Test
    void testTransferFunds_InsufficientBalance() throws BadRequestException, NotFoundException {
        Integer fromWalletId =1 ;
        Integer toWalletId =2;
        Double amount = 5100.0;
        Mockito.when(userService.transferFunds(fromWalletId,toWalletId,amount)).thenThrow(new BadRequestException("Insufficient Balance"));
        BadRequestException thrown = assertThrows(BadRequestException.class,()->userController.transferFunds(fromWalletId,toWalletId,amount));
        assertEquals("Insufficient Balance", thrown.getMessage());
    }

}
