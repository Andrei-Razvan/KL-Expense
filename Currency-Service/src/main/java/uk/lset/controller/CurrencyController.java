package uk.lset.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.entities.AppCurrency;
import uk.lset.request.NewCurrencyRequest;
import uk.lset.service.CurrencyService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rest")
public class CurrencyController {

    private final CurrencyService currencyService;

    @Autowired
    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @PostMapping(path = "/currency" , consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addCurrency(@Valid @RequestBody NewCurrencyRequest newCurrency) {
        return ResponseEntity.status(HttpStatus.CREATED).body(currencyService.addNewCurrency(newCurrency));
    }

    @GetMapping(path = "/currencies", consumes = "application/json", produces = "application/json")
    public ResponseEntity<List<AppCurrency>> getAllCurrencies() {
        List<AppCurrency> currencies = currencyService.getAllCurrencies();
        return ResponseEntity.ok(Optional.ofNullable(currencies).orElse(Collections.emptyList()));
    }

    @GetMapping(path = "/defaultCurrency", consumes = "application/json", produces = "application/json" )
    public ResponseEntity<AppCurrency> getDefaultCurrency() {
        AppCurrency defaultCurrency = currencyService.getDefaultCurrency();
        return ResponseEntity.status(HttpStatus.OK).body(defaultCurrency);
    }

    @PutMapping(path = "/setDefaultCurrency/{id}")
    public ResponseEntity<AppCurrency> setDefaultCurrency(@PathVariable int id) {
        AppCurrency currency = currencyService.setDefaultCurrency(id);
        return ResponseEntity.status(HttpStatus.OK).body(currency);
    }

    @DeleteMapping(path = "/currency/{id}")
    public ResponseEntity<String> deleteCurrency(@PathVariable int id) {
        currencyService.deleteCurrency(id);
        return ResponseEntity.ok("Currency with id "+ id + " deleted successfully");
    }

}
