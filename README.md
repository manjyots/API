GitHub API Tests
=================

Java tests using JUnit 5 and REST-assured to validate key GitHub API endpoints:

- Validate `GET /users/{username}` returns expected user details
- Validate `GET /users/{username}/followers` response shape and status
- Validate authenticated `GET /user` returns accurate information

Prerequisites
-------------

- Java 17+
- Maven 3.9+

If Maven/Java aren't installed in your environment, install them or use the provided setup in the automated steps.

Configure authentication
------------------------

Set a GitHub Personal Access Token (classic or fine-grained) in the environment variable `GITHUB_TOKEN` for the authenticated test:

```bash
export GITHUB_TOKEN=ghp_xxx_your_token_here
```

The authenticated test is automatically skipped if `GITHUB_TOKEN` is not set.

Run tests
---------

```bash
mvn test
```

Notes
-----

- Tests use `Accept: application/vnd.github.v3+json` and `Authorization: token <PAT>` when `GITHUB_TOKEN` is present.
- Public endpoint tests target `octocat` and `manjyots` usernames.

