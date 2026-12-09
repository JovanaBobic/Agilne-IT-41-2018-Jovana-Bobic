package UsersService;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import UsersService.model.CustomUser;

@Repository
public interface CustomUserRepository extends JpaRepository<CustomUser, Long> {
    CustomUser findByEmail(String email);

    CustomUser findById(long id);

    boolean existsByRole(String string);

    CustomUser findByRole(String role);
}