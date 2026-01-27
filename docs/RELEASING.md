# Releasing

This document describes how to publish a new release on GitHub.

## 1) Update the version

- Ensure `pom.xml` and documentation reference the correct version.
- Update `CHANGELOG.md`.

## 2) Create a tag

```bash
git tag -a v1.0.0 -m "J-Vault v1.0.0"
git push origin v1.0.0
```

## 3) Create a GitHub Release

- Open the repository on GitHub.
- Go to **Releases** and create a new release for the tag.
- Use the corresponding section from `CHANGELOG.md` as release notes.

## 4) Verify

- CI should run on the tag.
- Download the release artifact (source or jar) and verify it works.
