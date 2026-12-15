-- Removes the login accounts that are not linked to any lab member, except the super administrators.
-- One-off cleanup for databases filled by an earlier seed (one account per ENSA professor).
-- A new database never needs it: the seed only creates lab member and super administrator accounts.
-- Run with: psql -d ensa_labs -f scripts/remove-accounts-without-lab.sql
BEGIN;

CREATE TEMP TABLE accounts_to_remove ON COMMIT DROP AS
SELECT u.id, u.username
FROM users u
WHERE NOT EXISTS (SELECT 1 FROM members m WHERE m.user_id = u.id)
  AND NOT EXISTS (SELECT 1 FROM user_roles ur JOIN roles r ON r.id = ur.role_id
                  WHERE ur.user_id = u.id AND r.name = 'ROLE_SUPER_ADMIN');

SELECT username AS removed_account FROM accounts_to_remove ORDER BY username;

-- Publications keep their content; only the link to the removed account is cleared.
UPDATE publications SET created_by_id = NULL WHERE created_by_id IN (SELECT id FROM accounts_to_remove);
UPDATE publications SET validated_by_id = NULL WHERE validated_by_id IN (SELECT id FROM accounts_to_remove);
DELETE FROM password_reset_tokens WHERE user_id IN (SELECT id FROM accounts_to_remove);
DELETE FROM user_roles WHERE user_id IN (SELECT id FROM accounts_to_remove);
DELETE FROM users WHERE id IN (SELECT id FROM accounts_to_remove);

COMMIT;
