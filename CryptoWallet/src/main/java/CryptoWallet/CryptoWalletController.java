package CryptoWallet;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import CryptoWallet.model.CryptoWallet;
import jakarta.transaction.Transactional;

@RestController
public class CryptoWalletController {

    @Autowired
    private CryptoWalletRepository repo;

    @Autowired
    private UsersServiceProxy userServiceProxy;

    @Autowired
    private BankAccountProxy bankAccountProxy;

    @GetMapping("/crypto-wallet/accounts")
    public List<CryptoWallet> getAllCryptoWallets(){
        return repo.findAll();
    }

    @GetMapping("/crypto-wallet/wallets/{email}")
    public ResponseEntity<?> getCryptoWalletByEmail(@PathVariable String email) {
        CryptoWallet CryptoWallet = repo.getByEmail(email);
        if (CryptoWallet != null) {
            return ResponseEntity.status(HttpStatus.OK).body("Crypto Wallet found successfully.");
        }
        else
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Crypto Wallet is NOT found.");
    }

    @GetMapping("/crypto-wallet/wallets/exists/{email}")
    public Boolean getCryptoWalletExists(@PathVariable String email) {
        CryptoWallet CryptoWallet = repo.getByEmail(email);
        if (CryptoWallet == null) {
            return false;
        }
        else
            return true;
    }

    @PostMapping("/crypto-wallet/wallets")
    public ResponseEntity<?> createWallet(@RequestBody CryptoWallet cryptoWallet, @RequestHeader("Authorization") String authorizationHeader) {
        String role = userServiceProxy.extractRole(authorizationHeader);
        if("ADMIN".equals(role)) {
            if(repo.existsByEmail(cryptoWallet.getEmail())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body("Wallet already exist.");
            }else {
                if(userServiceProxy.getUsersRoleByEmail(cryptoWallet.getEmail()).equals("USER")) {
                    if(bankAccountProxy.getBankAccountExists(cryptoWallet.getEmail())) {
                        CryptoWallet createdCryptoWallet = repo.save(cryptoWallet);
                        return new ResponseEntity<CryptoWallet>(createdCryptoWallet, HttpStatus.CREATED);
                    } else {
                        return ResponseEntity.status(HttpStatus.CONFLICT).body("User needs to have account to create wallet.");
                    }

                } else {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body("Only 'USER' can have wallet. ");
                }
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Only 'ADMIN' can create wallet.");
        }
    }

    @PutMapping("/crypto-wallet/wallets/{email}")
    public ResponseEntity<?> updateCryptoWallet (@PathVariable String email, @RequestBody CryptoWallet cryptoWallet,
                                                 @RequestHeader("Authorization") String authorizationHeader){
        String role = userServiceProxy.extractRole(authorizationHeader);
        if("ADMIN".equals(role)) {
            CryptoWallet existingAccount = repo.getByEmail(email);
            if(repo.existsByEmail(email)) {
                String newEmail = cryptoWallet.getEmail();
                if(!newEmail.equals(existingAccount.getEmail())) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body("Error occured while modifing email.");
                } else {
                    repo.save(cryptoWallet);
                    return ResponseEntity.status(HttpStatus.OK).body("Wallet successfullly modified.");
                }
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Wallet does not exist.");
            }
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Only 'ADMIN' can modify wallet.");
        }
    }

    @PutMapping("/crypto-wallet/wallets/email/{email}/new/{newEmail}")
    public ResponseEntity<String> updateEmailForCryptoWallet(@PathVariable String email, @PathVariable String newEmail ){
        CryptoWallet CryptoWallet = repo.getByEmail(email);
        if(CryptoWallet != null) {
            CryptoWallet.setEmail(newEmail);
            repo.save(CryptoWallet);
            return ResponseEntity.status(HttpStatus.OK).body("Email updated successfullly.");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User does not exist.");
        }
    }

    @GetMapping("/crypto-wallet/wallets/update-amount/user/{email}/amount/{amount}/from/{currencyOne}")
    public Boolean getposibilityOfConversion(@PathVariable String email, @PathVariable BigDecimal amount, @PathVariable String currencyOne) {
        CryptoWallet CryptoWallet = repo.getByEmail(email);

        BigDecimal current = BigDecimal.ZERO;
        BigDecimal newAmount = BigDecimal.ZERO;

        switch (currencyOne) {
            case "BTC":
                current = CryptoWallet.getBtc_amount();
                newAmount = current.subtract(amount);
                CryptoWallet.setBtc_amount(newAmount);
                break;
            case "ETH":
                current = CryptoWallet.getEth_amount();
                newAmount = current.subtract(amount);
                CryptoWallet.setEth_amount(newAmount);
                break;
            case "USDT":
                current = CryptoWallet.getUsdt_amount();
                newAmount = current.subtract(amount);
                CryptoWallet.setUsdt_amount(newAmount);
                break;
            case "XRP":
                current = CryptoWallet.getXrp_amount();
                newAmount = current.subtract(amount);
                CryptoWallet.setXrp_amount(newAmount);
                break;
        }
        if (current == null || amount.compareTo(current) > 0) //current amount SMALER than amount
        {
            return false;
        } else {
            repo.save(CryptoWallet);
            return true;
        }
    }

    @PutMapping("/crypto-wallet/wallets/{email}/update/currency/{currencyTo}/for/{amount}")
    public  ResponseEntity<String> updateAmount(@PathVariable String email, @PathVariable String currencyTo,@PathVariable BigDecimal amount) {
        CryptoWallet cryptoWallet = repo.getByEmail(email);

        if (cryptoWallet!=null) {
            BigDecimal current = BigDecimal.ZERO;
            BigDecimal newAmount = BigDecimal.ZERO;

            switch (currencyTo) {
                case "BTC":
                    current = cryptoWallet.getBtc_amount() != null ? cryptoWallet.getBtc_amount() : BigDecimal.ZERO;
                    newAmount=current.add(amount);
                    cryptoWallet.setBtc_amount(newAmount);
                    break;
                case "ETH":
                    current = cryptoWallet.getEth_amount() != null ? cryptoWallet.getEth_amount() : BigDecimal.ZERO;
                    newAmount=current.add(amount);
                    cryptoWallet.setEth_amount(newAmount);
                    break;
                case "USDT":
                    current = cryptoWallet.getUsdt_amount() != null ? cryptoWallet.getUsdt_amount() : BigDecimal.ZERO;;
                    newAmount=current.add(amount);
                    cryptoWallet.setUsdt_amount(newAmount);
                    break;
                case "XRP":
                    current = cryptoWallet.getXrp_amount() != null ? cryptoWallet.getXrp_amount() : BigDecimal.ZERO;;
                    newAmount=current.add(amount);
                    cryptoWallet.setXrp_amount(newAmount);
                    break;
            }
            repo.save(cryptoWallet);
            return ResponseEntity.status(HttpStatus.OK).body("Wallet updated successfullly.");
        } else {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Wallet does not exist.");
        }
    }

    @DeleteMapping("/crypto-wallet/wallets/{email}")
    @Transactional
    public ResponseEntity<String> deleteCryptoWallet(@PathVariable String email) {
        if (repo.existsByEmail(email)) {
            repo.deleteByEmail(email);
            return ResponseEntity.ok("User deleted successfullly");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User does not exist.");
        }
    }
}
