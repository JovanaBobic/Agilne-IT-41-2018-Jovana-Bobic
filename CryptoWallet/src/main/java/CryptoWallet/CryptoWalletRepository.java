package CryptoWallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import CryptoWallet.model.CryptoWallet;

@Repository
public interface CryptoWalletRepository extends JpaRepository<CryptoWallet, Long> {
    boolean existsByEmail(String email);

    CryptoWallet getByEmail(String email);

    void deleteByEmail(String email);

}

