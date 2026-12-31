-- Emails are compared in lowercase, so existing rows must be lowercase too.
-- This fails if two accounts differ only by case (a@x.com / A@x.com): remove one of them first.
UPDATE users SET email = LOWER(email);
ALTER TABLE users ADD CONSTRAINT users_email_lowercase CHECK (email = LOWER(email));
