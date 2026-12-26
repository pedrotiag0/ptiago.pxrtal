CREATE TABLE tag (
    id   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name text   NOT NULL UNIQUE
);

CREATE TABLE project_tag (
    project_id bigint NOT NULL REFERENCES project ON DELETE CASCADE,
    tag_id     bigint NOT NULL REFERENCES tag ON DELETE CASCADE,
    PRIMARY KEY (project_id, tag_id)
);

CREATE INDEX project_tag_tag_id ON project_tag (tag_id);

INSERT INTO tag (name)
VALUES ('java'), ('spring'), ('react'), ('python');

INSERT INTO project_tag (project_id, tag_id)
SELECT project.id, tag.id
FROM project
JOIN tag ON (project.slug = 'ptiago-pxrtal' AND tag.name IN ('java', 'spring', 'react'))
         OR (project.slug = 'ptiago-pxthon' AND tag.name = 'python');
