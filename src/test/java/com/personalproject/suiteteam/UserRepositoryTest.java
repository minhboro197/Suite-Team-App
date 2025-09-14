
package com.personalproject.suiteteam;

import com.personalproject.suiteteam.Model.Users;
import com.personalproject.suiteteam.Repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    /*
    @Test
    void testSaveAndFindUser() {
        Users users = new Users();
        users.setName("MinhVu");
        userRepository.save(users);

        Users found = userRepository.findByName("MinhVu").orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("MinhVu");
    }
     */
}
