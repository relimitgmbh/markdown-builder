#!/usr/bin/env bash
set -euo pipefail

tag=${1:?Pass the release tag as the first argument}
number='(0|[1-9][0-9]*)'
if [[ ! "$tag" =~ ^$number\.$number\.$number$ ]]; then
  echo "Expected a numeric release tag such as 0.9.0." >&2
  exit 1
fi

version=$(mvn -B -q -ntp org.apache.maven.plugins:maven-help-plugin:3.6.0:evaluate \
  -Dexpression=project.version -DforceStdout)
if [[ "$version" != "$tag" ]]; then
  echo "Maven version '$version' must match release tag '$tag' exactly." >&2
  exit 1
fi
