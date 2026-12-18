# Releasing Markdown Builder

Keep `master` on a `-SNAPSHOT` version. Make a version-only commit on a
short-lived local branch and push its annotated tag. **Publishing the GitHub
Release starts deployment.** Pushing the tag and saving a draft are safe
preparation steps.

The examples use `0.9.0`. Substitute the version you are releasing throughout.
Use a clean checkout, JDK 21, Maven and the GitHub CLI signed in with write
access to [Markdown Builder](https://github.com/relimitgmbh/markdown-builder).

## 1. Prepare the version commit

Merge the changes intended for release through the usual PRs. Check that the
required Java 21 build, tests and README check passed. Start from that revision.

```sh
git fetch origin master --tags
git switch --no-track -c versions/0.9.0 origin/master
git log -1 --oneline
```

In [pom.xml](pom.xml), change only the project's version from
`0.9.0-SNAPSHOT` to `0.9.0`. Review the diff and run the same version check
and release build used by Actions.

```sh
git diff -- pom.xml
bash .github/scripts/check-release-version.sh 0.9.0
mvn -B -ntp -Prelease clean verify
git commit -m "Release 0.9.0" -- pom.xml
git diff origin/master HEAD
```

Stop on any failure. The [version check](.github/scripts/check-release-version.sh)
requires a numeric `MAJOR.MINOR.PATCH` tag matching the effective Maven
version exactly. A `v` prefix, a suffix or a snapshot POM fails the check.

## 2. Push the tag and rehearse

Confirm that the version is unused in both [Releases](https://github.com/relimitgmbh/markdown-builder/releases)
and [GitHub Packages](https://github.com/relimitgmbh/markdown-builder/packages/2035921).
Push only the tag. It keeps the release commit reachable without a remote version branch.

```sh
git tag -a 0.9.0 -m "Release 0.9.0"
git push origin refs/tags/0.9.0
gh workflow run maven-publish.yml --ref 0.9.0
```

Check the manual [Maven Package run](https://github.com/relimitgmbh/markdown-builder/actions/workflows/maven-publish.yml).
For tags containing [this workflow](.github/workflows/maven-publish.yml),
a manual run checks the tag and builds and tests all three JARs without
publishing. Older tags can contain a workflow that deploys on manual runs.

## 3. Publish the release

Open [Draft a new release](https://github.com/relimitgmbh/markdown-builder/releases/new)
and select the **existing** `0.9.0` tag. Creating a tag from `master` here
would select a snapshot. Use `0.9.0` as the title and select the previous
tag (for example `0.8.2`) when generating notes. Edit the notes in English
and highlight compatibility changes, including the minimum Java version.

Choose **Publish release** when ready. Both regular releases and releases
marked as pre-releases trigger deployment. The pre-release checkbox leaves
the Maven version unchanged.

The workflow checks the tagged POM, runs `mvn -B -ntp -Prelease clean deploy`
with the built-in GitHub token and attaches the same JARs to the release.
No local deploy or personal publishing token is needed.

## 4. Verify and resume development

- Check that the release-triggered **Maven Package** run succeeded.
- Check GitHub Packages for `de.relimit.commons.markdown:markdown-builder:0.9.0`.
- Check the release assets for `markdown-builder-0.9.0.jar`,
  `markdown-builder-0.9.0-sources.jar` and `markdown-builder-0.9.0-javadoc.jar`.

Switch back with `git switch master`. Leave the version-only commit on its
tag. Open a separate PR from `master` for the next development version, for
example `0.9.1-SNAPSHOT`.

## If a release fails

Check the failed step and GitHub Packages before retrying. A published
release page alone does not confirm that Maven deployment succeeded.

- If nothing was deployed and the failure was transient, re-run the failed
  release job in Actions. A manual workflow dispatch only rehearses the build.
- If Maven deployment succeeded and only asset upload failed, download the
  missing JARs for that exact version from GitHub Packages and attach them
  to the existing release. Avoid deploying the same version again.
- If a fix requires a code or POM change, prepare a fresh version and tag.
  Leave published tags and artefacts unchanged.
