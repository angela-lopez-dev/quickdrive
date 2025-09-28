CREATE TABLE file (
 id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
 type TEXT CHECK(type IN ('ORDINARY','DIRECTORY')) NOT NULL,
 parent_id INTEGER,
 filename text NOT NULL,
 owner text NOT NULL,
 FOREIGN KEY (parent_id) REFERENCES file(id),
 UNIQUE(parent_id, filename));

CREATE TABLE groups (
id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
name TEXT NULL
);

CREATE TABLE group_user(
group_id INTEGER NOT NULL,
user_id TEXT NOT NULL,
FOREIGN KEY (group_id) REFERENCES groups(id),
PRIMARY KEY (group_id, user_id),
UNIQUE(group_id, user_id)
);

CREATE TABLE file_access(
file_id INTEGER NOT NULL,
group_id INTEGER NOT NULL,
FOREIGN KEY (group_id) REFERENCES groups(id),
FOREIGN KEY (file_id) REFERENCES file(id),
UNIQUE (file_id, group_id)
);