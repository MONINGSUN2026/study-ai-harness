#!/bin/sh
set -eu

if [ -z "${POSTGRES_DB:-}" ] || [ -z "${POSTGRES_USER:-}" ]; then
  echo "Required seed data environment variables are missing." >&2
  exit 1
fi

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-'SQL'
INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE)
VALUES
  ('admin', '$2b$12$C6UzMDM.H6dfI/f/IKcEeO6H0W4BjTn4R7u1VJQ8R8WvVq9x8vYbK', 'Administrator', 'ADMIN'),
  ('user', '$2b$12$C6UzMDM.H6dfI/f/IKcEeO6H0W4BjTn4R7u1VJQ8R8WvVq9x8vYbK', 'User', 'USER'),
  ('tester', '$2a$10$TawJl5916Xs6/LnwWjPdXOdwLwsQqMWv38XDLELNpP.W.RL5zV2sK', 'Test User', 'USER')
ON CONFLICT (USERNAME) DO UPDATE
SET
  PASSWORD_HASH = EXCLUDED.PASSWORD_HASH,
  DISPLAY_NAME = EXCLUDED.DISPLAY_NAME,
  ROLE = EXCLUDED.ROLE,
  UPDATED_AT = now();

INSERT INTO TB_POST (TITLE, CONTENT, USER_KEY)
SELECT seed.TITLE, seed.CONTENT, u.USER_KEY
FROM (
  VALUES
    ('Welcome notice', 'This is the default administrator post.', 'admin'),
    ('First user post', 'This is the default user post.', 'user')
) AS seed(TITLE, CONTENT, USERNAME)
JOIN TB_USER u ON u.USERNAME = seed.USERNAME
WHERE NOT EXISTS (
  SELECT 1
  FROM TB_POST p
  WHERE p.TITLE = seed.TITLE
    AND p.USER_KEY = u.USER_KEY
);
SQL