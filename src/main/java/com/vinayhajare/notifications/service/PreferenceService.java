package com.vinayhajare.notifications.service;

import java.time.Duration;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.vinayhajare.notifications.entity.Preference;
import com.vinayhajare.notifications.repository.PreferenceRepository;

@Service
public class PreferenceService {
	
	@Autowired
	private PreferenceRepository repository;
	
	@Autowired
	private RedisTemplate<String, Preference> redisTemplate;
	
	private static final String CACHE_PREFIX = "pref:";
	
	public Preference getPreference(String userId) {
		String cacheKey = CACHE_PREFIX + userId;
		Preference cached = redisTemplate.opsForValue().get(cacheKey);
		
		if (cached != null) {
			return cached;
		}
		
		Optional<Preference> pref = repository.findById(userId);
		Preference result = pref.orElse(new Preference(userId)); // Default if not found;
		redisTemplate.opsForValue().set(cacheKey, result, Duration.ofMinutes(10)); // TTL of 10min
		
		return result;
	}
	
	public Preference savePreference(Preference pref) {
		Preference saved = repository.save(pref);
		redisTemplate.opsForValue().set(CACHE_PREFIX + pref.getUserId(), saved, Duration.ofMinutes(10));
		
		return saved;
	}
}
