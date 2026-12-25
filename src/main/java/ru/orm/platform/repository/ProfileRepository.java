package ru.orm.platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.orm.platform.entity.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
}
