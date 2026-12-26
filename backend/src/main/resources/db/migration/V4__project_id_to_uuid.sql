ALTER TABLE project ADD COLUMN new_id uuid NOT NULL DEFAULT gen_random_uuid();

-- Point the tag links at the new ids before the old ones go
ALTER TABLE project_tag ADD COLUMN new_project_id uuid;
UPDATE project_tag SET new_project_id = project.new_id FROM project WHERE project.id = project_tag.project_id;

-- Dropping a column also drops the keys that use it
ALTER TABLE project_tag DROP COLUMN project_id;
ALTER TABLE project DROP COLUMN id;

ALTER TABLE project RENAME COLUMN new_id TO id;
ALTER TABLE project ADD PRIMARY KEY (id);

ALTER TABLE project_tag RENAME COLUMN new_project_id TO project_id;
ALTER TABLE project_tag ADD PRIMARY KEY (project_id, tag_id);
ALTER TABLE project_tag ADD FOREIGN KEY (project_id) REFERENCES project ON DELETE CASCADE;
