INSERT INTO events (name, venue, starts_at) VALUES
    ('Reactive Summit', 'Kochi', '2027-02-10 09:00:00+05:30'),
    ('Spring Night', 'Bengaluru', '2027-03-05 18:00:00+05:30');

INSERT INTO seats (event_id, label, status) VALUES
    (1, 'A1', 'AVAILABLE'),
    (1, 'A2', 'BOOKED'),
    (1, 'A3', 'AVAILABLE'),
    (2, 'B1', 'AVAILABLE');
