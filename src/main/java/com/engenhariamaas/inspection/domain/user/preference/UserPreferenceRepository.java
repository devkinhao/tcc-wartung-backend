package com.engenhariamaas.inspection.domain.user.preference;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserPreferenceRepository extends JpaRepository<UserPreference, UserPreferenceId> {

    List<UserPreference> findByUserId(Long userId);

    Optional<UserPreference> findByUserIdAndName(Long userId, String name);
}

