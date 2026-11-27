package com.larogramatika.account;

import com.larogramatika.account.AccountDtos.*;
import com.larogramatika.security.CurrentLearner;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/email/resend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resendVerification() {
        accountService.resendVerification(CurrentLearner.id());
    }

    @DeleteMapping("/email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeEmail() {
        accountService.removeEmail(CurrentLearner.id());
    }

    /** Public: opened by the parent from the verification email. */
    @PostMapping("/email/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@Valid @RequestBody TokenRequest req) {
        accountService.verifyEmail(req.token());
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        accountService.changePassword(CurrentLearner.id(), req);
    }

    @PutMapping("/avatar")
    public AccountResponse changeAvatar(@Valid @RequestBody AvatarRequest req) {
        return accountService.changeAvatar(CurrentLearner.id(), req.avatarCode());
    }
}
