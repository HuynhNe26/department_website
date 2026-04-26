INSERT INTO users (
    id,
    created_at,
    updated_at,
    email,
    password_hash,
    full_name,
    phone,
    role,
    status,
    failed_login_attempts
)
VALUES (
    gen_random_uuid(),
    NOW(),
    NOW(),
    'admin@department.local',
    '$2a$10$ZWan8zxGrN7kwq/Wb6A8p.RhW7Oan5Jo7zTh3SOkOws7kTJYUz07C',
    'System Administrator',
    '0900000000',
    'ADMIN',
    'ACTIVE',
    0
)
ON CONFLICT (email) DO NOTHING;
