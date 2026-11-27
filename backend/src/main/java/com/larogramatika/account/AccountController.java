package com.larogramatika.account;

import com.larogramatika.account.AccountDtos.*;
import com.larogramatika.security.CurrentLearner;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Account settings (MVP): view the account and add a parent email, verified by an emailed link. */
@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public AccountResponse getAccount() {
        return accountService.getAccount(CurrentLearner.id());
    }

    @PutMapping("/email")
    public AccountResponse updateEmail(@Valid @RequestBody EmailRequest req) {
        return accountService.updateEmail(CurrentLearner.id(), req.email());
    }

    /** Public: opened by the parent from the verification email. */
    @PostMapping("/email/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@Valid @RequestBody TokenRequest req) {
        accountService.verifyEmail(req.token());
    }
}
