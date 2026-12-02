INSERT INTO plants (id, name, description, growth_difficulty, max_stages, stages_config)
VALUES (
    1,
    'Sunflower',
    'A cheerful starter sunflower that grows with your daily focus.',
    1.00,
    4,
    '{
      "sprites": [
        "/sprites/plants/sunflower/stage-1.png",
        "/sprites/plants/sunflower/stage-2.png",
        "/sprites/plants/sunflower/stage-3.png",
        "/sprites/plants/sunflower/stage-4.png"
      ],
      "sad_sprite": "/sprites/plants/sunflower/sad.png",
      "withered_sprite": "/sprites/plants/sunflower/withered.png"
    }'::jsonb
)
ON CONFLICT (id) DO NOTHING;

SELECT setval(
    pg_get_serial_sequence('plants', 'id'),
    COALESCE((SELECT MAX(id) FROM plants), 1)
);

INSERT INTO shop_items (id, name, type, price_points, plant_id, image_url)
VALUES (
    1,
    'Sunflower Seed',
    'SEED',
    100,
    1,
    '/sprites/seeds/sunflower.png'
)
ON CONFLICT (id) DO NOTHING;

SELECT setval(
    pg_get_serial_sequence('shop_items', 'id'),
    COALESCE((SELECT MAX(id) FROM shop_items), 1)
);