package CryptoExchange;

import CryptoExchange.model.CryptoExchange;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CryptoExchangeRepository extends JpaRepository<CryptoExchange, Long> {
    CryptoExchange findByFromAndToIgnoreCase(String from, String to);
}