package uk.lset.service;



import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.lset.entities.Account;
import uk.lset.exceptionHandler.ItemNotFoundException;
import uk.lset.repository.AccountRepository;
import uk.lset.request.NewAccountRequest;
import uk.lset.request.UpdateFieldAccount;

import java.util.List;

@Service
public class AccountService {


    private final AccountRepository accountRepository;

    @Autowired
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }


    @Transactional
    public Account addNewAccount(NewAccountRequest newAccountRequest) {
        Account account = new Account();
        if(accountRepository.existsByName(newAccountRequest.getName())){
            throw new RuntimeException("Account already exists");
        } else {

            account.setName(newAccountRequest.getName());
            account.setCurrency(newAccountRequest.getCurrency());
            account.setSold(newAccountRequest.getSold());

        }
        return accountRepository.save(account);
    }

    @Transactional
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    @Transactional
    public Account getAccountById(int id) {
        return accountRepository.findById(id).orElseThrow(() ->
                new ItemNotFoundException("Account with id: " + id + " not found "));
    }

    @Transactional
    public void deleteAccountById(int id) {
        if(!accountRepository.existsById(id)){
            throw new ItemNotFoundException("Error while trying to delete: Account with id: " + id + " not found !");
        }
        accountRepository.deleteById(id);
    }


/*
    - Partially update an existing Account
    - Only non-null fields in the request will be updated

 */
    @Transactional
    public Account updateNonNullFieldsAccount(int accountId, UpdateFieldAccount updateFieldAccount) {
        if (updateFieldAccount.getUpdateName() == null &&
                updateFieldAccount.getUpdateCurrency() == null &&
                updateFieldAccount.getUpdateSold() == null) {
            throw new RuntimeException("Account with id: " + accountId + " has no updates ! For update at least one field must be provided");
        }
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new ItemNotFoundException("Account with id: " + accountId + " not found !"));
        if (updateFieldAccount.getUpdateName() != null) {
            account.setName(updateFieldAccount.getUpdateName());
        }
        if(updateFieldAccount.getUpdateCurrency() != null) {
            account.setCurrency(updateFieldAccount.getUpdateCurrency());
        }
        if(updateFieldAccount.getUpdateSold() != null){
            account.setSold(updateFieldAccount.getUpdateSold());
        }



        return accountRepository.save(account);
    }



    /*
        -Fully updates the account entity by replacing its fields with the values from the provided updateFieldAccount
        -All updatable fields are expected to pe present in the request body.
        -Null field it will overwrite the existing value with null in the database
     */
    @Transactional
    public Account updateAccount(int accountId, UpdateFieldAccount updateFieldAccount) {
        Account account = accountRepository.findById(accountId).orElseThrow(() -> new ItemNotFoundException("Account with id: " + accountId + " not found !"));
        account.setName(updateFieldAccount.getUpdateName());
        account.setCurrency(updateFieldAccount.getUpdateCurrency());
        account.setSold(updateFieldAccount.getUpdateSold());
        return accountRepository.save(account);
    }
}
