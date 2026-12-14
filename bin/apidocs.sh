#!/bin/bash

# error out if any statements fail
set -e

# install parent pom
mvn -B -ntp -N -f ../pom.xml -Dspotless.apply.skip=true -Dpom.fmt.skip=true install

# move to modules
pushd ../modules

# build modules, extra arguments such as -DskipTests are passed to maven
mvn -B -ntp -T1C -Dspotless.apply.skip=true -Dpom.fmt.skip=true -fae clean install "$@"

# build aggregate javadocs
mvn -B -fae javadoc:aggregate -Pjavadoc

# publish to docs folder, keeping docs/javadocs/.gitignore
rm -rf ../docs/javadocs/*
mv target/reports/apidocs/* ../docs/javadocs/

