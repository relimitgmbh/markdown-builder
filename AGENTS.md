# Markdown Builder

## Language and workflow

- **Use English throughout.** This project overrides any Relimit or DevKit
  convention that calls for German. Use English for conversations, code,
  comments, documentation, examples, commit messages, issues, pull requests,
  reviews and release notes.
- GitHub is the source of truth. Target `master` and update the existing
  pull request branch when continuing work on a PR.
- If the DevKit handbook is available, consult `handbook/org/relimit/INDEX.md`
  for the relevant shared conventions. These project rules take precedence.

## Build and examples

- Keep the library compatible with Java 21 and free of runtime dependencies.
  Run `mvn -B clean test` with JDK 21 from the repository root.
- Check changes to Markdown output against the samples. Whitespace, including
  trailing spaces used for line breaks, can affect rendering.
- `README.md` is generated. Edit `Samples.java` and `Readme.java` under
  `src/test/java/de/relimit/commons/markdown/` or the text in
  `src/main/resources/samples.properties`. After compiling the tests, run
  `java -cp "target/test-classes:target/classes" de.relimit.commons.markdown.Readme`
  from the root (use `;` between paths on Windows). Review the generated diff.

## Relimit formatting

Use the DevKit Prettify CLI ZIP at the version in [the version pin](.mvn/prettify.version).
With JDK 21 and Maven on the path, set `PRETTIFY_HOME` to the extracted
distribution. Run from the repository root:

```sh
java -cp "$PRETTIFY_HOME/lib/*" de.relimit.prettify.all.cli.PrettifyAllCli --repo . --assert
```

Omitting paths checks the whole repository. For routine changes, append the
affected Java paths before committing and check all outgoing Java files before
pushing. Use `--apply` in place of `--assert` to fix discrepancies. Review
the clean-ups, repeat the check and run the Java 21 tests before publishing.
