package CryptoExchange;

import CryptoExchange.model.CryptoExchange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CryptoExchangeController {
    @Autowired
    private CryptoExchangeRepository repo;

    @Autowired
    private Environment environment;

    @GetMapping("/crypto-exchange/from/{from}/to/{to}")
    public ResponseEntity<?> getExchange(@PathVariable String from, @PathVariable String to) {
        //return new CryptoExchange(10000, from, to, BigDecimal.valueOf(117),"");
        String port = environment.getProperty("local.server.port");
        CryptoExchange exchangeRate = repo.findByFromAndToIgnoreCase(from, to);

        if(exchangeRate!=null) {
            exchangeRate.setEnvironment(port);
            return ResponseEntity.ok(exchangeRate);
        }else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Requested crypto exchange could not be found!");
        }

    }
}
