package com.test.demo.controller;

import com.test.demo.dto.UserRequest;
import com.test.demo.dto.UserRequestResponse;
import com.test.demo.dto.WalletBalanceResponse;
import com.test.demo.entity.User;
import com.test.demo.error.BadRequestException;
import com.test.demo.error.NotFoundException;
import com.test.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping("/")
    public ResponseEntity<EntityModel<UserRequestResponse>> createUser(@Valid @RequestBody UserRequest request) throws BadRequestException, NotFoundException {
        User user = userService.createUser(request);
        EntityModel<UserRequestResponse> resource =
                EntityModel.of(new UserRequestResponse("Wallet account created successfully" ));
        resource.add(WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UserController.class).getUser(user.getId())).withSelfRel());
        return ResponseEntity.status(HttpStatus.CREATED).body(resource);
    }
    @PatchMapping("/wallet")
    public ResponseEntity<EntityModel<UserRequestResponse>> addBalance(@RequestParam Integer userId, @RequestParam Double amount) throws NotFoundException, BadRequestException {
        userService.addBalance(userId,amount);
        EntityModel<UserRequestResponse> resource =
                EntityModel.of(new UserRequestResponse("Balance added successfully" ));
        resource.add(WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(UserController.class).getUser(userId)).withRel("view-balance"));
        return ResponseEntity.ok(resource);
    }
    @GetMapping("/{userId}")
    public ResponseEntity<WalletBalanceResponse> getUser(@PathVariable Integer userId) throws NotFoundException {
        WalletBalanceResponse response = userService.getUserBalance(userId);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/wallet/transfer")
    public ResponseEntity<EntityModel<UserRequestResponse>> transferFunds(
            @RequestParam Integer fromWalletId,
            @RequestParam Integer toWalletId,
            @RequestParam Double amount) throws BadRequestException, NotFoundException {
        Integer txnId = userService.transferFunds(fromWalletId,toWalletId,amount);
        EntityModel<UserRequestResponse> resource =
                EntityModel.of(new UserRequestResponse("Transfer done successfully.Use transfer id"+txnId+"for refreance." ));
        return ResponseEntity.ok(resource);
    }

}
