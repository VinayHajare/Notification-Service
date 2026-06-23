CREATE TABLE IF NOT EXISTS notifications (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	receiver_id VARCHAR(255) NOT NULL,
	actor_id VARCHAR(255),
	event_type VARCHAR(50) NOT NULL,
	object_id VARCHAR(255),
	message TEXT,
	read_status BOOLEAN DEFAULT FALSE,
	created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	delivery_status VARCHAR(20) NOT NULL DEFAULT "PENDING",
	INDEX idx_receiver_created (receiver_id, created_at DESC)
);

CREATE TABLE IF NOT EXISTS preferences (
    user_id VARCHAR(255) PRIMARY KEY,
    channel_in_app BOOLEAN DEFAULT TRUE,
    channel_push BOOLEAN DEFAULT FALSE,
    channel_email BOOLEAN DEFAULT FALSE,
    digest_frequency ENUM('IMMEDIATE', 'DAILY', 'WEEKLY') DEFAULT 'IMMEDIATE'
);

CREATE TABLE IF NOT EXISTS batch_events (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	receiver_id VARCHAR(255) NOT NULL,
	event_type VARCHAR(50) NOT NULL,
	actor_id VARCHAR(255),
	object_id VARCHAR(255),
	message TEXT,
	digest_window TIMESTAMP NOT NULL,
	processed BOOLEAN DEFAULT FALSE,
	INDEX idx_receiver_window (receiver_id, digest_window)
);

-- Sample data for testing
INSERT INTO notifications (receiver_id, actor_id, event_type, object_id, message) VALUES ('UserB', 'UserA', 'like', 'Post123', 'UserA liked your post');
INSERT INTO preferences (user_id, channel_in_app, channel_push, channel_email) VALUES ('UserB', TRUE, FALSE, TRUE);