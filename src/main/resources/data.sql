INSERT INTO games (title, game_description, genre)
SELECT 'Hades', 'Fight through the Underworld in this action roguelike.', 'Action, Roguelike'
    WHERE NOT EXISTS (
    SELECT 1 FROM games WHERE title = 'Hades'
);

INSERT INTO games (title, game_description, genre)
SELECT 'Stardew Valley', 'Build a farm and get to know the people of Pelican Town.', 'Simulation, RPG'
    WHERE NOT EXISTS (
    SELECT 1 FROM games WHERE title = 'Stardew Valley'
);