CREATE TYPE file_type AS ENUM('ORDINARY','DIRECTORY');
CREATE TABLE file (
 id SERIAL PRIMARY KEY,
 type file_type NOT NULL,
 parent_id INTEGER,
 filename text NOT NULL,
 owner text NOT NULL,
 FOREIGN KEY (parent_id) REFERENCES file(id),
 UNIQUE(parent_id, filename));

CREATE TABLE groups (
id SERIAL PRIMARY KEY,
name TEXT NULL
);

CREATE TABLE group_user(
group_id INTEGER,
user_id TEXT,
FOREIGN KEY (group_id) REFERENCES groups(id),
PRIMARY KEY (group_id, user_id),
UNIQUE(group_id, user_id)
);

CREATE TABLE file_access(
file_id INTEGER,
group_id INTEGER,
FOREIGN KEY (group_id) REFERENCES groups(id),
FOREIGN KEY (file_id) REFERENCES file(id),
UNIQUE (file_id, group_id)
);