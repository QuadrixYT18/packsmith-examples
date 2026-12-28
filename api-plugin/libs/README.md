# libs

Put the Packsmith API jar here, named `packsmith-api-<version>.jar` (default version `0.1.0-SNAPSHOT`, so
`packsmith-api-0.1.0-SNAPSHOT.jar`). The build reads it with `compileOnly(files(...))`.
The jar is not part of this repository (`libs/*.jar` is git-ignored).

Use another version with `./gradlew build -PpacksmithApiVersion=<version>` and name the file to match.

The plugin does not bundle the API or Kotlin: at runtime both come from the Packsmith plugin (`depend: [Packsmith]`).
