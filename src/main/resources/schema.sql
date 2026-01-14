CREATE TABLE IF NOT EXISTS notifications (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	receiver_id VARCHAR(255) NOT NULL,
	actor_id VARCHAR(255),
	event_type VARCHAR(50) NOT NULL,
	object_id VARCHAR(255),
	message TEXT,
	read_status BOOLEAN DEFAULT FALSE,
	created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	INDEX idx_receiver_created (receiver_id, created_at DESC)
);

-- Sample data for testing
INSERT INTO notifications (receiver_id, actor_id, event_type, object_id, message) VALUES ('UserB', 'UserA', 'like', 'Post123', 'UserA liked your post');