package com.vinayhajare.notifications.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.vinayhajare.notifications.entity.Preference;

@Configuration
public class RedisConfig {
	@Bean
	public RedisTemplate<String, Preference> redisTemplate(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, Preference> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new JacksonJsonRedisSerializer<>(Preference.class));
        return template;
	}
}
