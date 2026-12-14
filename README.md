# ImageN

The Eclipse ImageN project provides an extensible, on-demand image processing library with no artificial
restrictions on raster size or number of bands.

![](logo/imagen-horizontal-logo-small.png)

ImageN provides:

* High performance Pure Java Image Processing
* Clear image processing operations, allowing installations to use native libs to accelerate processing if available
* On demand processing of large raster content staging tiles in memory for parallel processing
* No artificial limitation on raster size or number of bands to support multi-spectral imagery

Long term continuation of JAI and JAI-Ext:

* Migration refactoring
* Modernize Java API

This is a [Eclipse Foundation](https://www.eclipse.org) open source project using the [Apache License v 2.0](LICENSE.md).

For more information:

* [ImageN](https://eclipse-imagen.github.io/imagen/) - website generated from [docs](docs) GitHub pages folder
  
   * [Eclipse ImageN Programming Guide](https://eclipse-imagen.github.io/imagen/guide/)
   * [JAI Migration](https://eclipse-imagen.github.io/imagen/migration/) - including JPMS allow-list configuration
   
* [ImageN Project](https://projects.eclipse.org/projects/technology.imagen) - Eclipse Project Page
* [Replace JAI](https://github.com/geotools/geotools/wiki/Replace-JAI) - GeoTools Wiki

## Maven Build

Use maven to build on the command line:

    mvn install

The build uses the `javac` compiler argument `-XDignore.symbol.file` to reference JDK codecs directly. This functionality is only available from the `javac` command line and requires maven (or your IDE) to fork each call to `javac`.

Maven build QA modules (both are applied transparently during the normal build, use manually if needed):

    mvn sortpom:sort
    mvn spotless:apply

Building with Jacoco aggregate code coverage:

    mvn clean install -Pjacoco
    <your_browser> modules/all/target/site/jacoco-aggregate/index.html

## Supported Java Environment

The *ImageN* codebase has been migrated from the original Java Plugin to a jar compatible with Java jigsaw module system. It no longer uses the namespace `javax` and is able to be used as a normal Java library.

| module       | OpenJDK 17 | OpenJDK 21 | OpenJDK 25 |
|--------------|------------|------------|------------|
| modules      | compiles   | compiles   | compiles   |
| unsupported  | compiles   | compiles   | compiles   |
| legacy       | compiles   | compiles   | compiles   |
| legacy/codec | compiles   | compiles   | compiles   |

If using an unsupported environment:

```
COMPILATION ERROR : 
TIFFImage.java:[59,31] error: package com.sun.image.codec.jpeg does not exist
```

## Release

Prep:

1. Locate [Release Milestone](https://github.com/eclipse-imagen/imagen/milestones) for the release
2. Apply this milestones to Issues and PRs included in the release.
3. Prepare Release Notes:
   
   * Record significant changes
   * Enter date of release

3. For minor release we are okay to proceed without formal review.

  * Email imagen-dev@eclipse.org that release is stated
  * Use text from release notes to describe the release

3. For major release start eclipse release process
   
   Example [JTS 1.17.0-release-review](https://projects.eclipse.org/projects/locationtech.jts/reviews/1.17.0-release-review) page.
   
   * Use text from release notes to describe the release
   * Email review page to imagen-dev@eclipse.org for aproval
   * Email review page emo@eclipse.org when ready, to save time link to the imagen-dev email approval thread
   * EMO opens a [bug ticket like this](https://bugs.eclipse.org/bugs/show_bug.cgi?id=564358) to track progress
    
   This takes about 2 weeks, schuedled for 1st and 15th each month.

ImageN 0.x releases are [pre-release milestone builds](https://www.eclipse.org/projects/handbook/#release-milestones):
no release record or review is required, but they must be clearly described as pre-release software.

Release artifacts are built, signed and published to Maven Central by the
[Publish release to Maven Central](.github/workflows/central.yml) workflow from a release tag, using the
Eclipse Foundation managed signing key and Central credentials (see [Publish to Maven Central](#publish-to-maven-central)).
This cannot be done locally.

### Update Version

1. Check the Maven build executes with no errors using JDK 17:

   ```
   sdk use java 17.0.17-tem
   mvn clean install
   ```

2. On a release branch update the `revision` property in the root `pom.xml`, and `imagen_version` in `docs/_config.yml`:

   ```
   git fetch upstream
   git switch -c release-0.9.5 --no-track upstream/main
   sed -i '' 's|<revision>.*</revision>|<revision>0.9.5</revision>|' pom.xml
   sed -i '' 's/^imagen_version: .*/imagen_version: "0.9.5"/' docs/_config.yml
   ```

   Use `--no-track` so the branch is not pushed to `upstream/main` by mistake.

3. Commit this change, and push the branch to your fork:

   ```
   git add -u
   git commit -m "Release version 0.9.5"
   git push -u origin release-0.9.5
   ```

   Open a pull request against `eclipse-imagen/imagen` `main`, merge once the build passes.

   For reference, to merge manually from the command line:

   ```
   git switch main
   git pull
   git merge --ff-only release-0.9.5
   git push upstream main
   ```

   The `--ff-only` merge lands the exact commit from the pull request, and refuses if `main` has moved on
   (rebase `release-0.9.5` onto `upstream/main` and let the build run again). GitHub marks the pull request as merged.

4. Find the release commit on `upstream/main` (example `e518f3740 Release version 0.9.4`), and check its version:

   ```
   git fetch upstream
   git log --oneline -3 upstream/main
   git show <sha>:pom.xml | grep -m1 "<revision>"
   ```

   Then tag that commit, and push the tag to `eclipse-imagen/imagen`:

   ```
   git tag -a 0.9.5 -m "Release version 0.9.5" <sha>
   git push upstream 0.9.5
   ```

   The tag must match the `revision` property exactly, the Maven Central workflow checks this before publishing.

### Publish to Maven Central

1. Create a [GitHub release](https://github.com/eclipse-imagen/imagen/releases):

   1. Use "Draft a new release" and choose your tag.
   2. Copy the release notes (example: [0.9.4](https://github.com/eclipse-imagen/imagen/releases/tag/0.9.4)),
      you may also wish to hit "Generate release notes".
   3. Check "Set as a pre-release".

2. Publish the release, this starts the
   [Publish release to Maven Central](https://github.com/eclipse-imagen/imagen/actions/workflows/central.yml) workflow.

3. Check the workflow completes (publishing takes around 20 minutes), and the artifacts appear on
   [Maven Central](https://central.sonatype.com/namespace/org.eclipse.imagen).
   If Maven Central rejects the deployment, the validation errors are shown in the workflow log.

   To try again after a fix is merged, use "Run workflow" on `main` and enter the tag. Re-running the failed job
   uses the workflow file from the tag, without the fix.

4. Attach the `*-all` jars and their javadocs from Maven Central to the GitHub release:

   ```
   for a in imagen-all imagen-legacy-all imagen-unsupported-all; do
     for c in "" "-javadoc"; do
       curl -fsSO https://repo1.maven.org/maven2/org/eclipse/imagen/$a/0.9.5/$a-0.9.5$c.jar
     done
   done
   gh release upload 0.9.5 --repo eclipse-imagen/imagen *.jar
   ```

References:

* [Eclipse CBI: Publishing to Maven Central with GitHub Actions](https://eclipse.dev/cbi/best-practices/github-actions/central-portal/) - Eclipse Foundation guidance followed by the workflow
* [Eclipse Project Handbook: Releases](https://www.eclipse.org/projects/handbook/#release) - release reviews and process
* [Eclipse Foundation Helpdesk](https://gitlab.eclipse.org/eclipsefdn/helpdesk) - ask for help with Maven Central credentials or signing keys

### Post release

Update main to the next release version:

1. On a branch update the `revision` property in the root `pom.xml`, and `imagen_version` in `docs/_config.yml`:

   ```
   git switch -c version-0.9.6-SNAPSHOT --no-track upstream/main
   sed -i '' 's|<revision>.*</revision>|<revision>0.9.6-SNAPSHOT</revision>|' pom.xml
   sed -i '' 's/^imagen_version: .*/imagen_version: "0.9.6-SNAPSHOT"/' docs/_config.yml
   ```

2. Compile to test, commit this change, and push the branch to your fork:

   ```
   mvn clean install
   git add -u
   git commit -m "Version 0.9.6-SNAPSHOT"
   git push -u origin version-0.9.6-SNAPSHOT
   ```

   Open a pull request against `eclipse-imagen/imagen` `main`, merge once the build passes.

3. Close the release milestone, moving any open issues to the next milestone.

### Announcing

* Message to [imagen-dev@eclipse.org](https://accounts.eclipse.org/mailing-list/imagen-dev)
* Comment on [Matrix channel](https://matrix.to/#/#technology.imagen-dev:matrix.eclipse.org)
* Social media?
* Others?

   
  
