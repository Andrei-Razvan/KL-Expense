package uk.lset.service;


import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uk.lset.entities.AppCurrency;
import uk.lset.exceptionHandler.ItemNotFoundException;
import uk.lset.repository.CurrencyRepository;
import uk.lset.request.NewCurrencyRequest;

import java.util.Currency; //name //symbol, is_default
import java.util.List;

@Service
public class CurrencyService {

    private final CurrencyRepository currencyRepository;

    @Autowired
    public CurrencyService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @Transactional
    public AppCurrency addNewCurrency(NewCurrencyRequest currencyRequest) {
        AppCurrency newCurrency = new AppCurrency();
        if(currencyRepository.existsByCode(currencyRequest.getCode())){
            throw new RuntimeException("Currency already exists");
        } else{
            newCurrency.setCode(currencyRequest.getCode());
            Currency currency  = Currency.getInstance(String.valueOf(currencyRequest.getCode()));
            newCurrency.setName(currency.getDisplayName());
            newCurrency.setSymbol(currency.getSymbol());
            newCurrency.setDefault(false);
        }
        return currencyRepository.save(newCurrency);
    }

    @Transactional
    public List<AppCurrency> getAllCurrencies() {
        return currencyRepository.findAll();
    }

    //get default currency
    public AppCurrency getDefaultCurrency() {
        return currencyRepository.findDefaultCurrency().orElseThrow(()-> new RuntimeException("Default currency not set"));
    }

    @Transactional
    public AppCurrency setDefaultCurrency(int id) {
    var currentDefaultCurrency = currencyRepository.findDefaultCurrency();
    if(currentDefaultCurrency.isPresent() && currentDefaultCurrency.get().getId() == id){
        return currentDefaultCurrency.get();
    }
    currencyRepository.clearDefaultCurrency();
    AppCurrency newNewDefaultCurrency = currencyRepository.findById(id).orElseThrow(()-> new ItemNotFoundException("Default currency not set"));
    newNewDefaultCurrency.setDefault(true);
    return currencyRepository.save(newNewDefaultCurrency);
    }

    @Transactional
    public void deleteCurrency(int id) {
        if(!currencyRepository.existsById(id)){
            throw new ItemNotFoundException("Currency with "+ id +" not found");
        }
        currencyRepository.deleteById(id);
    }
}
