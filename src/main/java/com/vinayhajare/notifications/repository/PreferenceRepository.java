package com.vinayhajare.notifications.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vinayhajare.notifications.entity.Preference;

public interface PreferenceRepository extends JpaRepository<Preference, String> {

}
