package uk.lset.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.entities.Account;
import uk.lset.request.NewAccountRequest;
import uk.lset.request.UpdateFieldAccount;
import uk.lset.service.AccountService;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rest")
public class AccountController {

    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService accountService){
        this.accountService = accountService;
    }


    @PostMapping(path = "/account_type", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addNewAccount(@Valid @RequestBody NewAccountRequest accountRequest) {
            return ResponseEntity.status(HttpStatus.CREATED).body(accountService.addNewAccount(accountRequest));
    }


    @GetMapping(path = "/account_type", produces = "application/json")
    public ResponseEntity<List<Account>> getAllAccounts(){
        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(Optional.ofNullable(accounts).orElse(Collections.emptyList()));
    }

    @GetMapping(path = "/account_type/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable int id){
        Account accountType = accountService.getAccountById(id);
        return ResponseEntity.ok(accountType);
    }

    @DeleteMapping(path = "/account_type/{id}")
    public ResponseEntity<String> deleteAccountById(@PathVariable int id){
        accountService.deleteAccountById(id);
        return ResponseEntity.ok("Account with id: " + id + " deleted successfully");
    }

    /*
    - Partially update an existing Account
    - Only non-null fields in the request will be updated
 */
    @PatchMapping(path = "/account_type/non_null_fields/{id}")
    public ResponseEntity<Account> updateNonNullFields(@PathVariable int id, @Valid @RequestBody UpdateFieldAccount updateFieldAccount){
        Account account = accountService.updateNonNullFieldsAccount(id, updateFieldAccount);
        return ResponseEntity.ok(account);
    }


    /*
        - Fully updates the account entity by replacing its fields with the values from the provided updateFieldAccount
        - All updatable fields are expected to pe present in the request body.
        - Null field it will overwrite the existing value with null in the database.
     */
    @PutMapping(path = "/account_type/{id}")
    public ResponseEntity<Account> updateAccountById(@Valid @PathVariable int id, @Valid @RequestBody UpdateFieldAccount updateFieldAccount){
        Account account = accountService.updateAccount(id, updateFieldAccount);
        return ResponseEntity.ok(account);
    }


}
