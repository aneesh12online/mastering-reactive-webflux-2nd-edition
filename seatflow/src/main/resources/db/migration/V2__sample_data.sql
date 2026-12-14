INSERT INTO events (name, venue, starts_at) VALUES
    ('Reactive Summit', 'Kochi', '2027-02-10 09:00:00+05:30');

INSERT INTO seats (event_id, label, price, status, version) VALUES
    (1, 'A1', 900, 'AVAILABLE', 0),
    (1, 'A2', 900, 'AVAILABLE', 0),
    (1, 'B1', 600, 'AVAILABLE', 0),
    (1, 'VIP', 9000, 'AVAILABLE', 0);
