ALTER TABLE profiles
    ADD COLUMN profile_image_storage_key VARCHAR(500),
    ADD COLUMN profile_image_content_type VARCHAR(100),
    ADD COLUMN profile_image_file_size BIGINT;
