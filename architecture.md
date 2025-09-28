# Architecture Decisions (Temporary Document)

This temporary document tracks architecture choices for the file storage service.

## Use Cases

### 1. Unstructured File Storage

In this use case, a simple `id <-> file` mapping is sufficient.  
The user uploads a file, which can later be downloaded either by themselves or by another authorized user.  
On upload, the API returns a unique serial ID. The caller can persist this ID for later retrieval.

**Example**: A job portal where applicants upload their CVs and cover letters.
Files are stored as blobs, identified only by their unique ID.
The application service stores that ID alongside the job application entity.
No browsing or folder structure is required since files are only retrieved by ID.

Files uploaded in an unstructured fashion are considered "contained" (see below) and bound to a specific user's root
directory since
the root directory actually does not matter.

---

### 2. Structured Contained File Storage

In this use case, users can browse uploaded files in a structured, tree-like manner (similar to an operating system
filesystem).  
A file is uploaded at a specific path within the user’s root directory. The file can then be accessed from this path by
any authorized user.

Users may share individual files, but the directory tree itself belongs to a specific user.  
Files should be discoverable by navigating through the directory structure.

**Example**: A note-taking or personal productivity app.

Each user has their own root directory.
They can organize files into folders (for example `/projects/personal/fitness_plan.pdf`).
Files may be shared individually with other users, but the root directory belongs only to the owner.

---

### 3. Structured Shared File Storage

In this use case, users can browse and upload files within a shared tree-like structure.  
Files uploaded at a specific location in this structure are accessible to any authorized users of that shared space.

**Example**:  A construction company’s project management system.

Each department (e.g., “Engineering”, “Finance”, “Procurement”) has a shared root.
Files are uploaded in a structured hierarchy, for example `/engineering/blueprints/bridge_project/phase1.pdf`.

All members of the department automatically have access to browse and manage files in their shared root.

---

## Database and Filesystem Structure

### Database Tables

**`files` table**

- `id`: int, primary key, not null — unique identifier for this file
- `type`: enum("ORDINARY", "DIRECTORY"), not null — file type
- `parent_id`: int, not null — ID of the parent directory
- `filename`: string, not null — filename without path
- `owner`: string, nullable — identifier of the file’s owner (provided by OAuth2)

**`groups` table**

- `id`: int, primary key, not null — unique identifier for the group
- `name`: string, nullable — human-readable group name

**`group_user` table**

- `group_id`: int, not null — ID of the group
- `user_id`: string, not null — ID of the user

A group is automatically created for each user on their first upload.  
Additional groups containing multiple users may be created via the API.

**`file_access` table**

- `file_id`: int, not null — ID of the file
- `group_id`: int, not null — ID of the group

Any user belonging to a group listed in `file_access` for a given file has access to that file.

---

### Filesystem Layout

#### Filesystem <-> database mapping
When a user uploads a file:

1. The file is stored on the filesystem.
2. Corresponding entries are inserted into the database:
    - One entry for the uploaded file.
    - Entries for any missing parent directories.

The root storage directory is organized as follows:

- For unstructured storage, each user has a dedicated root directory (named after their identifier). Missing directories
  are created automatically.
- For structured storage, shared or per-user subdirectories are created according to the upload path.

**Examples**:

- **Unstructured file storage**
    - User `john_doe` uploads `CV.pdf` (accessible by `john_doe` and the HR group).
    - Filesystem: `/path/to/storage/contained/john_doe/CV.pdf`
    - Database: entry for `john_doe` directory (if missing) + entry for `CV.pdf` (child of `john_doe`).
    - Ownership: `john_doe` is the owner of both the directory and the file.
    - Access : `john_doe` and any other user which group has access to the file.
- **Structured contained file storage**
  - User `jerry_doe` uploads `fitness_plan.pdf` under `/projects/personal` in their personal storage space.
  - Filesystem : `/path/to/storage/jerry_doe/projects/personal/fitness_plan.pdf`
  - Database : entries created for `jerry_doe` and `projects/personal` if missing.
  - Ownership : ` jerry_doe` owns the file and (if newly created) the `projects/personal` directories.
  - Access: `jerry_doe` and any other user which group has access to the file.
- **Structured shared file storage**
    - User `jane_doe` uploads `phase1.pdf` under `/engineering/blueprints/bridge_project/` in the engineering department
      shared space.
    - Filesystem: `/path/to/storage/shared/engineering/blueprints/bridge_project/phase_1.pdf`
    - Database: entries created for `plastic` and `contracts` directories if missing.
    - Ownership: `jane_doe` owns the file and (if newly created) the `blueprints/bridge_project` directories. The `engineering` group
      collectively owns the `engineering/` directory.
    - Access :  `jane_doe` and any other member of the `engineering` group.

#### File access and authorities

As a temporary mechanism, only owners are allowed to delete or rename a file. All members of groups authorized to access a file may download it.
