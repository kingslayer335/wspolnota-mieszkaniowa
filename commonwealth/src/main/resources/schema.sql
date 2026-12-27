-- ddl-auto: update nie rozszerza checka po dodaniu nowych typów powiadomień
ALTER TABLE IF EXISTS notifications DROP CONSTRAINT IF EXISTS notifications_notification_type_check;

-- płatności są tylko przelewem, stara wymagana kolumna blokowałaby zapis
ALTER TABLE IF EXISTS payments DROP COLUMN IF EXISTS method;

-- pliki są teraz w bazie, ścieżka na dysku została tylko w starszych załącznikach
ALTER TABLE IF EXISTS attachments ALTER COLUMN file_path DROP NOT NULL;
