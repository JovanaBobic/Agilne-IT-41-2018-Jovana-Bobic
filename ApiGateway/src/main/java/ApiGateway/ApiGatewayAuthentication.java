package ApiGateway;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.client.RestTemplate;

@Configuration
@EnableWebFluxSecurity
public class ApiGatewayAuthentication {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public MapReactiveUserDetailsService userDetailsService(BCryptPasswordEncoder encoder) {
        List<UserDetails> users = new ArrayList<>();

        ResponseEntity<CustomUserDto[]> response = new RestTemplate()
                .getForEntity("http://localhost:8770/users-service/users", CustomUserDto[].class);

        CustomUserDto[] usersFromDatabase = response.getBody();
        if (usersFromDatabase != null) {
            for (CustomUserDto cud : usersFromDatabase) {
                if (cud.getEmail() != null && cud.getPassword() != null && cud.getRole() != null) {
                    users.add(User.withUsername(cud.getEmail())
                            .password(encoder.encode(cud.getPassword()))
                            .roles(cud.getRole().replace("ROLE_", ""))
                            .build());
                }
            }
        }

        return new MapReactiveUserDetailsService(users);
    }

    @Bean
    public SecurityWebFilterChain filterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(HttpMethod.DELETE).hasRole("OWNER")
                        .pathMatchers("/currency-exchange/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.GET, "/users-service/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.PUT, "/users-service/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.POST, "/users-service/**").hasAnyRole("ADMIN", "OWNER")
                        .pathMatchers("/currency-conversion/**", "/currency-conversion-feign/**").hasRole("USER")
                        .pathMatchers(HttpMethod.GET, "/bank-account/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.PUT, "/bank-account/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.POST, "/bank-account/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.GET, "/crypto-wallet/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.PUT, "/crypto-wallet/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers(HttpMethod.POST, "/crypto-wallet/**").hasRole("ADMIN")
                        .pathMatchers("/crypto-conversion/**", "/crypto-conversion-feign/**").hasRole("USER")
                        .pathMatchers("/crypto-exchange/**").hasAnyRole("ADMIN", "OWNER", "USER")
                        .pathMatchers("/trade-service/**", "/trade-service-feign/**").hasRole("USER")
                        .pathMatchers("/transfer-service/**", "/transfer-service-feign/**").hasRole("USER")
                        .anyExchange().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}