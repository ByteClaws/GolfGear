-- GolfGear - Initial Equipment Categories

INSERT INTO equipment_category (name, description)
VALUES
    ('Golf Clubs', 'Golf clubs and golf club sets.'),
    ('Golf Bags', 'Golf bags and equipment carrying accessories.'),
    ('Golf Accessories', 'Golf accessories and rangefinders.'),
    ('Golf Balls', 'Golf balls and related playing equipment.'),
    ('Training Equipment', 'Golf practice and training equipment.')
    ON CONFLICT (name) DO NOTHING;