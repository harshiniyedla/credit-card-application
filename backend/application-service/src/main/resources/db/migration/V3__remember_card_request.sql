-- When the message "create a card" safely reached Kafka. Empty means it must still be sent.
ALTER TABLE applications ADD COLUMN card_requested_at TIMESTAMPTZ;
