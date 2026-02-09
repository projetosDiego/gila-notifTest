-- Insert Users
INSERT INTO users (id, name, email, phone_number) VALUES (1, 'Alice Smith', 'alice@example.com', '1234567890');
INSERT INTO users (id, name, email, phone_number) VALUES (2, 'Bob Jones', 'bob@example.com', '0987654321');
INSERT INTO users (id, name, email, phone_number) VALUES (3, 'Charlie Brown', 'charlie@example.com', '1122334455');

-- Insert Subscriptions (Category)
INSERT INTO user_subscriptions (user_id, category) VALUES (1, 'SPORTS');
INSERT INTO user_subscriptions (user_id, category) VALUES (1, 'MOVIES');
INSERT INTO user_subscriptions (user_id, category) VALUES (2, 'FINANCE');
INSERT INTO user_subscriptions (user_id, category) VALUES (3, 'SPORTS');
INSERT INTO user_subscriptions (user_id, category) VALUES (3, 'FINANCE');
INSERT INTO user_subscriptions (user_id, category) VALUES (3, 'MOVIES');

-- Insert Channels (ChannelType)
INSERT INTO user_channels (user_id, channel) VALUES (1, 'SMS');
INSERT INTO user_channels (user_id, channel) VALUES (1, 'EMAIL');
INSERT INTO user_channels (user_id, channel) VALUES (2, 'EMAIL');
INSERT INTO user_channels (user_id, channel) VALUES (2, 'PUSH_NOTIFICATION');
INSERT INTO user_channels (user_id, channel) VALUES (3, 'SMS');
INSERT INTO user_channels (user_id, channel) VALUES (3, 'EMAIL');
INSERT INTO user_channels (user_id, channel) VALUES (3, 'PUSH_NOTIFICATION');
