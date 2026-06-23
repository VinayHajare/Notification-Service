package com.vinayhajare.notifications.service;

import java.time.Duration;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.repository.PreferenceRepository;


@Service
public class PreferenceService {

    private static final Logger log = LoggerFactory.getLogger(PreferenceService.class);
    private static final String CACHE_PREFIX = "pref:";

    @Autowired private PreferenceRepository repository;
    @Autowired private RedisTemplate<String, Preference> redisTemplate;

    public Preference getPreference(String userId) {
        String key = CACHE_PREFIX + userId;
        Preference cached = redisTemplate.opsForValue().get(key);
        if (cached != null) return cached;

        Optional<Preference> opt = repository.findById(userId);
        Preference pref = opt.orElseGet(() -> new Preference(userId));
        redisTemplate.opsForValue().set(key, pref, Duration.ofMinutes(15));
        return pref;
    }

    public Preference savePreference(Preference pref) {
        Preference saved = repository.save(pref);
        redisTemplate.opsForValue().set(CACHE_PREFIX + pref.getUserId(), saved, Duration.ofMinutes(15));
        log.info("Preferences updated for user: {}", pref.getUserId());
        return saved;
    }
}