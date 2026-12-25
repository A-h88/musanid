# How we work on Musanid

## Branches
- `main` – always runs; only updated through pull requests.
- `develop` – integration branch for the current sprint.
- `feature/US-xx-short-name` – one branch per user story, e.g. `feature/US-02-create-ticket`.

## Pull requests and code review
1. Push your feature branch and open a pull request into `develop`.
2. Fill in the pull request template.
3. **At least one other member must review and approve** before merging.
   The reviewer leaves at least one comment (question, suggestion or approval note).
4. The CI workflow must be green (all tests pass).

## Commit messages
`US-02: validate ticket title length` – story id, colon, what changed.

## Ownership
See the contribution table in the technical report. Each member commits the code they own,
so the Git history shows who did what.
