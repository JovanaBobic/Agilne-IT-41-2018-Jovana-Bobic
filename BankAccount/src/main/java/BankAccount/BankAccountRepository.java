package BankAccount;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import BankAccount.model.BankAccount;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    boolean existsByEmail(String email);

    BankAccount getByEmail(String email);

    void deleteByEmail(String email);

}

