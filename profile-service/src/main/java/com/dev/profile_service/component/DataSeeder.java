package com.dev.profile_service.component;

import com.dev.profile_service.entity.UserProfile;
import com.dev.profile_service.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;


@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserProfileRepository userProfileRepository;

    @Override
    public void run(String... args) {
        if (userProfileRepository.count() == 0) {
            java.util.List<UserProfile> profiles = List.of(
                    UserProfile.builder()
                            .userId("8b923263-0030-4af2-9d7a-30d86907ad73")
                            .avatar(null)
                            .username("admin")
                            .email("admin@admin.com")
                            .firstName("Admin")
                            .lastName("Administrator")
                            .dob(LocalDate.of(1990, 1, 1))
                            .city("HCM")
                            .build(),

                    UserProfile.builder()
                            .userId("af39a3e6-9349-4ea4-ac92-a519270c729e")
                            .avatar(null)
                            .username("user01")
                            .email("user01@gmail.com")
                            .firstName("user01")
                            .lastName("user01")
                            .dob(LocalDate.of(1995, 5, 10))
                            .city("Hồ Chí Minh")
                            .build(),

                    UserProfile.builder()
                            .userId("c40142ac-03a8-4fba-b19b-95df11b47dc9")
                            .avatar(null)
                            .username("user02")
                            .email("user02@gmail.com")
                            .firstName("user02")
                            .lastName("user02")
                            .dob(LocalDate.of(1996, 8, 20))
                            .city("Đà Nẵng")
                            .build(),

                    UserProfile.builder()
                            .userId("cedd6689-d486-45df-9165-74f5bc5c6a15")
                            .avatar(null)
                            .username("user03")
                            .email("user03@gmail.com")
                            .firstName("user03")
                            .lastName("user03")
                            .dob(LocalDate.of(1998, 12, 5))
                            .city("Cần Thơ")
                            .build()
            );

            userProfileRepository.saveAll(profiles);
        }
    }
}

