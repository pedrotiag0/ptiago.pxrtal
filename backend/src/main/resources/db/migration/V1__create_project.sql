CREATE TABLE project (
    id          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug        text        NOT NULL UNIQUE,
    title       text        NOT NULL,
    summary     text        NOT NULL,
    description text        NOT NULL DEFAULT '',
    stage       text        NOT NULL CHECK (stage IN ('IDEA', 'IN_PROGRESS', 'DONE', 'PAUSED')),
    published   boolean     NOT NULL DEFAULT false,
    repo_url    text,
    demo_url    text,
    image_url   text,
    created_at  timestamptz NOT NULL DEFAULT now(),
    updated_at  timestamptz NOT NULL DEFAULT now()
);

INSERT INTO project (slug, title, summary, stage, published, repo_url)
VALUES ('ptiago-pxrtal', 'ptiago.pxrtal', 'A web portal to showcase my projects.', 'IN_PROGRESS', true,
        'https://github.com/pedrotiag0/ptiago.pxrtal');
